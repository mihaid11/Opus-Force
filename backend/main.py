from fastapi import FastAPI
from database import Base, engine
from tables.tasks import Task
from routes.tasks import router as tasks_router

Base.metadata.create_all(bind = engine)
app = FastAPI()
app.include_router(tasks_router)

@app.get("/")
def root():
    return {"message": "Server running!"}
