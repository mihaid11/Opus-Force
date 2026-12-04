from fastapi import FastAPI
from database import Base, engine
from routes.tasks import router as tasks_router
from routes.users import router as users_router

Base.metadata.create_all(bind = engine)
app = FastAPI()

app.include_router(tasks_router)
app.include_router(users_router)

@app.get("/")
def root():
    return {"message": "Server running!"}
