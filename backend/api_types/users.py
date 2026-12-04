from pydantic import BaseModel, ConfigDict, Field

class UserCreate(BaseModel):
    email: str = Field(min_length = 3, max_length = 50)
    password: str = Field(min_length = 6, max_length = 50)

class UserResponse(BaseModel):
    id: int
    email: str
    model_config = ConfigDict(from_attributes=True)
