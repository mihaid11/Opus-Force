from fastapi import APIRouter, Depends
from sqlalchemy.orm import Session
from database import get_database
from tables.users import User
from api_types.users import UserCreate, UserResponse

router = APIRouter(prefix = "/users", tags = ["users"])

@router.post("/", response_model = UserResponse)
def add_user(user: UserCreate, db: Session = Depends(get_database)):
    u = User(email = user.email, password_hash = user.password_hash)

    db.add(u)
    db.commit()
    db.refresh(u)
    return u
