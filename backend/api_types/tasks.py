from pydantic import BaseModel, Field
from api_types.users import UserResponse

class TaskCreate(BaseModel):
    title: str = Field(min_length = 3, max_length = 50)
    description: str | None = Field(default = None)

class TaskResponse(BaseModel):
    id: int
    title: str
    description: str | None
    users: list[UserResponse] = []
