import os
import secrets
from pathlib import Path
from dotenv import load_dotenv
from sqlalchemy import create_engine, event
from sqlalchemy.orm import sessionmaker, DeclarativeBase
from sqlcipher3 import dbapi2 as sqlcipher

ENV_PATH = Path(".env")
load_dotenv(ENV_PATH)

def get_db_key() -> str:
    key = os.getenv("DB_ENCRYPTION_KEY")
    if key:
        return key

    key = secrets.token_hex(32)
    with ENV_PATH.open("a", encoding="utf-8") as f:
        f.write(f"\nDB_ENCRYPTION_KEY={key}\n")
    os.environ["DB_ENCRYPTION_KEY"] = key
    return key

DB_KEY = get_db_key()
DATABASE_URL = "sqlite:///./app.db"

engine = create_engine(
    DATABASE_URL,
    module=sqlcipher,
    connect_args={"check_same_thread": False},
)

@event.listens_for(engine, "connect")
def set_sqlite_pragma(dbapi_connection, connection_record):
    cursor = dbapi_connection.cursor()
    cursor.execute(f"PRAGMA key = '{DB_KEY}'")
    cursor.execute("PRAGMA foreign_keys = ON")
    cursor.close()

Session = sessionmaker(bind = engine, autocommit=False, autoflush=False)

class Base(DeclarativeBase):
    pass

def get_database():
    db = Session()

    try:
        yield db
    finally:
        db.close()
