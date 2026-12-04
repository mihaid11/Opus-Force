from sqlalchemy import ForeignKey
from sqlalchemy.orm import mapped_column, Mapped
from database import Base

class TaskAssignments(Base):
    __tablename__ = "task_assignments"

    task_id: Mapped[int] = mapped_column(ForeignKey("tasks.id"), primary_key = True)
    to_id: Mapped[int] = mapped_column(ForeignKey("users.id"), primary_key = True, nullable = False)
    from_id: Mapped[int] = mapped_column(ForeignKey("users.id"), nullable = False)
    depth: Mapped[int] = mapped_column(nullable = False)
