from pydantic import BaseModel, ConfigDict, Field
from api_types.users import UserResponse

class GroupCreate(BaseModel):
    name: str = Field(min_length = 2, max_length = 50)

class GroupResponse(BaseModel):
    id: int
    name: str
    users: list[UserResponse] = []

    model_config = ConfigDict(from_attributes = True)

class GroupAddMember(BaseModel):
    email: str
