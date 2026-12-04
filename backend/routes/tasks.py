from fastapi import APIRouter, Depends, HTTPException
from sqlalchemy.orm import Session
from database import get_database
from tables.tasks import Task
from api_types.tasks import TaskResponse, TaskCreate

router = APIRouter(prefix = "/tasks", tags=["tasks"])

@router.get("/", response_model = list[TaskResponse])
def get_tasks(db: Session = Depends(get_database)):
    return db.query(Task).all()

@router.get("/{task_id}", response_model = TaskResponse)
def get_task(task_id: int, db: Session = Depends(get_database)):
    t = db.get(Task,task_id)
    if not t:
        raise HTTPException(status_code = 404, detail = "Task not found")

@router.post("/", response_model = TaskResponse)
def add_task(task: TaskCreate, db: Session = Depends(get_database)):
    t = Task(title = task.title, description = task.description)
    
    db.add(t)
    db.commit()
    db.refresh(t)
    return t
