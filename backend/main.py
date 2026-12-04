from fastapi import FastAPI
from database import Base, engine
from tables.tasks import Task
from tables.users import User
from tables.task_users import TaskUsers
from tables.groups import Group
from routes.tasks import router as tasks_router
from routes.users import router as users_router
from routes.groups import router as groups_router

Base.metadata.create_all(bind = engine)
app = FastAPI()

app.include_router(tasks_router)
app.include_router(users_router)
app.include_router(groups_router)

@app.get("/")
def root():
    return {"message": "Server running!"}
