from sqlalchemy import Boolean, ForeignKey
from sqlalchemy.orm import Mapped, mapped_column
from database import Base

class TaskUsers(Base):
    __tablename__ = "task_users"

    task_id: Mapped[int] = mapped_column(ForeignKey("tasks.id"), primary_key = True)
    user_id: Mapped[int] = mapped_column(ForeignKey("users.id"), primary_key = True)

    can_change_status: Mapped[bool] = mapped_column(Boolean, default = False, nullable = False)
    can_assign: Mapped[bool] = mapped_column(Boolean, default = False, nullable = False)
