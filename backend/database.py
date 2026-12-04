from sqlalchemy import create_engine
from sqlalchemy.orm import sessionmaker, DeclarativeBase

engine = create_engine("sqlite:///./app.db")
Session = sessionmaker(bind = engine)

class Base(DeclarativeBase):
    pass

def get_database():
    db = Session()

    try:
        yield db
    finally:
        db.close()
