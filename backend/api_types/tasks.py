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

class TaskAssign(BaseModel):
    email: str | None = None
    group_id: int | None = None
    can_change_status: bool = False
    can_assign: bool = False

class TaskChainItem(BaseModel):
    from_id: int
    from_email: str
    to_id: int
    to_email: str
    depth: int
