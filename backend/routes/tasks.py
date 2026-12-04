from fastapi import APIRouter, Depends, HTTPException
from sqlalchemy.orm import Session
from database import get_database
from tables.tasks import Task, TaskStatus
from tables.users import User
from tables.groups import Group
from api_types.tasks import TaskResponse, TaskCreate, TaskDelegate
from auth import get_current_user

router = APIRouter(prefix = "/tasks", tags = ["tasks"])

@router.get("/", response_model = list[TaskResponse])
def get_tasks(user: User = Depends(get_current_user), db: Session = Depends(get_database)):
    return user.tasks

@router.get("/{task_id}", response_model = TaskResponse)
def get_task(task_id: int, user: User = Depends(get_current_user), db: Session = Depends(get_database)):
    t = (
        db.query(Task)
        .join(Task.users)
        .filter(Task.id == task_id, User.id == user.id)
        .first()
    )
    if not t:
        raise HTTPException(status_code=404, detail="Task not found")
    return t

@router.post("/", response_model = TaskResponse)
def add_task(task: TaskCreate, user: User = Depends(get_current_user), db: Session = Depends(get_database)):
    t = Task(title = task.title, description = task.description)
    t.users.append(user)

    db.add(t)
    db.commit()
    db.refresh(t)
    return t

@router.patch("/{task_id}/status", response_model = TaskResponse)
def advance_status(task_id: int, user: User = Depends(get_current_user), db: Session = Depends(get_database)):
    t = (
        db.query(Task)
        .join(Task.users)
        .filter(Task.id == task_id, User.id == user.id)
        .first()
    )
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

@router.post("/{task_id}/delegate", response_model = TaskResponse)
def delegate_task(
    task_id: int,
    data: TaskDelegate,
    user: User = Depends(get_current_user),
    db: Session = Depends(get_database),
):
    t = (
        db.query(Task)
        .join(Task.users)
        .filter(Task.id == task_id, User.id == user.id)
        .first()
    )
    if not t:
        raise HTTPException(status_code = 404, detail = "Task not found")

    if bool(data.user_id) == bool(data.group_id):
        raise HTTPException(
            status_code = 400,
            detail = "Provide either user_id or group_id",
        )

    if data.user_id is not None:
        target_user = db.get(User, data.user_id)
        if not target_user:
            raise HTTPException(status_code = 404, detail = "Target user not found")
        t.users = [target_user]
    else:
        target_group = db.get(Group, data.group_id)
        if not target_group:
            raise HTTPException(status_code = 404, detail = "Target group not found")
        if not target_group.users:
            raise HTTPException(status_code = 400, detail = "Target group has no members")
        t.users = list(target_group.users)

    t.delegation_count += 1
    db.commit()
    db.refresh(t)
    return t
