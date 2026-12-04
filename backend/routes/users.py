from fastapi import APIRouter, Depends, HTTPException, status
from sqlalchemy.orm import Session
from database import get_database
from tables.users import User
from api_types.users import UserCreate, UserResponse
from auth import create_access_token, verify_password, hash_password

router = APIRouter(prefix = "/users", tags = ["users"])

@router.post("/", response_model = UserResponse)
def add_user(user: UserCreate, db: Session = Depends(get_database)):
    if db.query(User).filter(User.email == user.email).first():
        raise HTTPException(status_code = 400, detail = "User already exists")

    u = User(email = user.email, password_hash = hash_password(user.password))
    db.add(u)
    db.commit()
    db.refresh(u)
    return u

@router.post("/login")
def login(credentials: UserCreate, db: Session = Depends(get_database)):
    user = db.query(User).filter(User.email == credentials.email).first()

    if not user or not verify_password(credentials.password, user.password_hash):
        raise HTTPException(status_code = status.HTTP_401_UNAUTHORIZED, detail = "Invalid email or password")
    return {"access_token": create_access_token(user.id), "token_type": "bearer"}
