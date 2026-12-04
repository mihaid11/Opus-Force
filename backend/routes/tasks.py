from fastapi import APIRouter, Depends, HTTPException
from sqlalchemy.orm import Session, aliased
from database import get_database
from tables.tasks import Task, TaskStatus
from tables.users import User
from tables.groups import Group
from tables.task_assigments import TaskAssignments
from tables.task_users import TaskUsers
from api_types.tasks import TaskResponse, TaskCreate, TaskAssign, TaskChainItem
from auth import get_current_user

router = APIRouter(prefix = "/tasks", tags = ["tasks"])

def get_depth(task_id: int, user_id: int, db: Session) -> int:
    assignment = db.get(TaskAssignments, (task_id, user_id))
    return assignment.depth if assignment else 0

def get_task_permissions(task_id: int, user: User, db: Session) -> tuple[Task, bool, bool]:
    direct = db.get(TaskUsers, (task_id, user.id))
    if not direct:
        raise HTTPException(status_code=404, detail="Task not found")

    task = db.get(Task, task_id)
    return task, direct.can_change_status, direct.can_assign

@router.get("/", response_model=list[TaskResponse])
def get_tasks(user: User = Depends(get_current_user)):
    return user.tasks

@router.get("/{task_id}", response_model = TaskResponse)
@router.get("/{task_id}/chain", response_model=list[TaskChainItem])
def get_task_chain(
    task_id: int,
    user: User = Depends(get_current_user),
    db: Session = Depends(get_database),
):
    # Verifică dacă user-ul curent are acces la task
    get_task_permissions(task_id, user, db)

    FromUser = aliased(User)
    ToUser = aliased(User)

    rows = (
        db.query(
            TaskAssignments.from_id,
            FromUser.email.label("from_email"),
            TaskAssignments.to_id,
            ToUser.email.label("to_email"),
            TaskAssignments.depth,
        )
        .join(FromUser, TaskAssignments.from_id == FromUser.id)
        .join(ToUser, TaskAssignments.to_id == ToUser.id)
        .filter(TaskAssignments.task_id == task_id)
        .order_by(TaskAssignments.depth.asc())
        .all()
    )

    return [
        TaskChainItem(
            from_id=r.from_id,
            from_email=r.from_email,
            to_id=r.to_id,
            to_email=r.to_email,
            depth=r.depth,
        )
        for r in rows
    ]
def get_task(task_id: int, user: User = Depends(get_current_user), db: Session = Depends(get_database)):
    t, _, _ = get_task_permissions(task_id, user, db)
    return t

@router.post("/", response_model = TaskResponse)
def add_task(task: TaskCreate, user: User = Depends(get_current_user), db: Session = Depends(get_database)):
    t = Task(title = task.title, description = task.description)
    db.add(t)
    db.flush()

    db.add(
        TaskUsers(
            task_id=t.id,
            user_id=user.id,
            can_change_status=True,
            can_assign=True,
        )
    )
    db.commit()
    db.refresh(t)
    return t

@router.patch("/{task_id}/status", response_model = TaskResponse)
def advance_status(task_id: int, user: User = Depends(get_current_user), db: Session = Depends(get_database)):
    t, can_change_status, _ = get_task_permissions(task_id, user, db)
    if not can_change_status:
        raise HTTPException(status_code = 403, detail = "Permissions denied")

    if not t:
        raise HTTPException(status_code = 404, detail = "Task not found")

    if t.status == TaskStatus.DONE:
        raise HTTPException(status_code = 400, detail = "Task is already done")

    if t.status == TaskStatus.TODO:
        t.status = TaskStatus.IN_PROGRESS
    elif t.status == TaskStatus.IN_PROGRESS:
        t.status = TaskStatus.DONE

    db.commit()
    db.refresh(t)
    return t

@router.post("/{task_id}/assign", response_model=TaskResponse)
def assign_task(task_id: int, data: TaskAssign, user: User = Depends(get_current_user), db: Session = Depends(get_database)):
    t, can_change_status, can_assign = get_task_permissions(task_id, user, db)

    if not can_assign:
        raise HTTPException(status_code=403, detail="Permissions denied")

    if data.can_change_status and not can_change_status:
        raise HTTPException(
            status_code=403,
            detail="Cannot grant can_change_status without having it",
        )

    current_depth = get_depth(task_id, user.id, db)
    if current_depth >= 3:
        raise HTTPException(
            status_code = 400,
            detail = f"Maximum delegation depth ({3}) reached",
        )

    if bool(data.email) == bool(data.group_id):
        raise HTTPException(
            status_code = 400,
            detail="Provide either email or group_id",
        )

    if data.email is not None:
        target_user = db.query(User).filter(User.email == data.email).first()
        if not target_user:
            raise HTTPException(status_code=404, detail="Target user not found")
        targets = [target_user]
    else:
        target_group = db.get(Group, data.group_id)
        if not target_group:
            raise HTTPException(status_code=404, detail="Target group not found")
        if not target_group.users:
            raise HTTPException(status_code=400, detail="Target group has no members")
        targets = target_group.users

    next_depth = current_depth + 1
    added_any = False

    for member in targets:
        if member.id == user.id:
            continue
        if db.get(TaskUsers, (task_id, member.id)):
            continue

        db.add(
            TaskUsers(
                task_id=task_id,
                user_id=member.id,
                can_change_status=data.can_change_status,
                can_assign=data.can_assign,
            )
        )
        db.add(
            TaskAssignments(
                task_id=task_id,
                from_id=user.id,
                to_id=member.id,
                depth=next_depth,
            )
        )
        added_any = True

    if not added_any:
        raise HTTPException(
            status_code=400,
            detail="Target user(s) already assigned to this task",
        )

    db.commit()
    db.refresh(t)
    return t

@router.get("/{task_id}/chain", response_model=list[TaskChainItem])
def get_task_chain(task_id: int, user: User = Depends(get_current_user), db: Session = Depends(get_database)):
    get_task_permissions(task_id, user, db)

    FromUser = aliased(User)
    ToUser = aliased(User)

    rows = (
        db.query(
            TaskAssignments.from_id,
            FromUser.email.label("from_email"),
            TaskAssignments.to_id,
            ToUser.email.label("to_email"),
            TaskAssignments.depth,
        )
        .join(FromUser, TaskAssignments.from_id == FromUser.id)
        .join(ToUser, TaskAssignments.to_id == ToUser.id)
        .filter(TaskAssignments.task_id == task_id)
        .order_by(TaskAssignments.depth.asc())
        .all()
    )

    return [
        TaskChainItem(
            from_id=r.from_id,
            from_email=r.from_email,
            to_id=r.to_id,
            to_email=r.to_email,
            depth=r.depth,
        )
        for r in rows
    ]
