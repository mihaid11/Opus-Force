from fastapi import APIRouter, Depends, HTTPException
from sqlalchemy.orm import Session
from database import get_database
from tables.groups import Group
from tables.users import User
from api_types.groups import GroupCreate, GroupResponse
from auth import get_current_user

router = APIRouter(prefix = "/groups", tags = ["groups"])

@router.post("/", response_model = GroupResponse)
def create_group(group: GroupCreate, user: User = Depends(get_current_user), db: Session = Depends(get_database),):
    g = Group(name = group.name)
    g.users.append(user)

    db.add(g)
    db.commit()
    db.refresh(g)
    return g

@router.get("/", response_model = list[GroupResponse])
def get_my_groups(user: User = Depends(get_current_user)):
    return user.groups

@router.post("/{group_id}/members/{user_id}", response_model = GroupResponse)
def add_member(group_id: int, user_id: int, current_user: User = Depends(get_current_user), db: Session = Depends(get_database)):
    g = db.get(Group, group_id)
    if not g or current_user not in g.users:
        raise HTTPException(status_code = 404, detail="Group not found")

    target_user = db.get(User, user_id)
    if not target_user:
        raise HTTPException(status_code = 404, detail="User not found")

    if target_user not in g.users:
        g.users.append(target_user)

        db.commit()
        db.refresh(g)
    return g
