from pydantic import BaseModel, Field
from api_types.users import UserResponse
from tables.tasks import TaskStatus

class TaskCreate(BaseModel):
    title: str = Field(min_length = 3, max_length = 50)
    description: str | None = Field(default = None)

class TaskResponse(BaseModel):
    id: int
    title: str
    description: str | None
    status: TaskStatus

    users: list[UserResponse] = []

class TaskDelegate(BaseModel):
    user_id: int | None = None
    group_id: int | None = None
