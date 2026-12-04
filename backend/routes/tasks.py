from fastapi import APIRouter, Depends, HTTPException
from sqlalchemy.orm import Session
from database import get_database
from tables.tasks import Task, TaskStatus
from tables.users import User
from api_types.tasks import TaskResponse, TaskCreate
from auth import get_current_user

router = APIRouter(prefix = "/tasks", tags=["tasks"])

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
        raise HTTPException(status_code=404, detail="Task not found")

    if t.status == TaskStatus.DONE:
        raise HTTPException(status_code=400, detail="Task is already done")

    if t.status == TaskStatus.TODO:
        t.status = TaskStatus.IN_PROGRESS
    elif t.status == TaskStatus.IN_PROGRESS:
        t.status = TaskStatus.DONE

    db.commit()
    db.refresh(t)
    return t
