from sqlalchemy import String
from sqlalchemy.orm import Mapped, mapped_column, relationship
from database import Base
from tables.users import User

class Task(Base):
    __tablename__ = "tasks"

    id: Mapped[int] = mapped_column(primary_key = True)
    title: Mapped[str] = mapped_column(String(50), nullable = False)
    description: Mapped[str | None] = mapped_column(String(200), nullable = True)

    users: Mapped[list["User"]] = relationship(secondary = "task_users", back_populates = "tasks")
