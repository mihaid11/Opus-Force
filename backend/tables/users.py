from typing import TYPE_CHECKING
from database import Base
from sqlalchemy import String
from sqlalchemy.orm import Mapped, mapped_column, relationship

if TYPE_CHECKING:
    from tables.tasks import Task
    from tables.groups import Group

class User(Base):
    __tablename__ = "users"

    id: Mapped[int] = mapped_column(primary_key = True)
    email: Mapped[str] = mapped_column(String(50), unique = True, nullable = False)
    password_hash: Mapped[str] = mapped_column(String(255), nullable = False)

    tasks: Mapped[list["Task"]] = relationship(secondary = "task_users", back_populates = "users")
    groups: Mapped[list["Group"]] = relationship(secondary = "group_users", back_populates = "users")
