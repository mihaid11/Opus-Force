from enum import Enum as enum
from sqlalchemy import String, Enum
from sqlalchemy.orm import Mapped, mapped_column, relationship
from database import Base
from tables.users import User

class TaskStatus(str, enum):
    TODO = "todo"
    IN_PROGRESS = "in_progress"
    DONE = "done"

class Task(Base):
    __tablename__ = "tasks"

    id: Mapped[int] = mapped_column(primary_key = True)
    title: Mapped[str] = mapped_column(String(50), nullable = False)
    description: Mapped[str | None] = mapped_column(String(200), nullable = True)
    status: Mapped[TaskStatus] = mapped_column(Enum(TaskStatus), default = TaskStatus.TODO, nullable = False)
    delegation_count: Mapped[int] = mapped_column(default=0, nullable=False)

    users: Mapped[list["User"]] = relationship(secondary = "task_users", back_populates = "tasks")
