from sqlalchemy import String, ForeignKey
from sqlalchemy.orm import Mapped, mapped_column, relationship
from database import Base
from tables.users import User

class GroupUsers(Base):
    __tablename__ = "group_users"

    group_id: Mapped[int] = mapped_column(ForeignKey("groups.id"), primary_key = True)
    user_id: Mapped[int] = mapped_column(ForeignKey("users.id"), primary_key = True)

class Group(Base):
    __tablename__ = "groups"

    id: Mapped[int] = mapped_column(primary_key = True)
    name: Mapped[str] = mapped_column(String(50), nullable = False)

    users: Mapped[list["User"]] = relationship(secondary = "group_users", back_populates = "groups")
