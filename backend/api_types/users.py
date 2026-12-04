from pydantic import BaseModel, Field

class UserCreate(BaseModel):
    email: str = Field(min_length = 3, max_length = 50)
    password_hash: str

class UserResponse(BaseModel):
    id: int
    email: str
