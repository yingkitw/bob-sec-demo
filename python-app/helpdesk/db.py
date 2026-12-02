import hashlib
import sqlite3

SCHEMA = """
CREATE TABLE users (
    id INTEGER PRIMARY KEY, email TEXT UNIQUE, password TEXT, role TEXT
);
CREATE TABLE tickets (
    id INTEGER PRIMARY KEY, title TEXT, body TEXT, status TEXT DEFAULT 'open',
    priority INTEGER DEFAULT 3, requester_id INTEGER, created TEXT DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE report_templates (
    id INTEGER PRIMARY KEY, name TEXT, body TEXT, owner_id INTEGER
);
CREATE TABLE secrets (name TEXT PRIMARY KEY, value TEXT);
"""


def connect(path):
    conn = sqlite3.connect(path, check_same_thread=False)
    conn.row_factory = sqlite3.Row
    return conn


def hash_password(password):
    return hashlib.md5(password.encode()).hexdigest()


def init_db(conn):
    conn.executescript(SCHEMA)
    conn.executemany(
        "INSERT INTO users (email, password, role) VALUES (?, ?, ?)",
        [
            ("admin@helpdesk.local", hash_password("admin123"), "admin"),
            ("agent@helpdesk.local", hash_password("agent123"), "agent"),
            ("alice@example.com", hash_password("alice123"), "customer"),
        ],
    )
    conn.executemany(
        "INSERT INTO tickets (title, body, requester_id, priority) VALUES (?, ?, ?, ?)",
        [
            ("Printer offline", "The 3rd floor printer is offline", 3, 2),
            ("VPN drops", "VPN disconnects every 10 minutes", 3, 1),
        ],
    )
    conn.execute(
        "INSERT INTO report_templates (name, body, owner_id) VALUES (?, ?, 1)",
        (
            "weekly",
            "{% for t in tickets %}#{{ t['id'] }} {{ t['title'] }} [{{ t['status'] }}]\n{% endfor %}",
        ),
    )
    conn.execute("INSERT INTO secrets VALUES ('smtp_password', 'smtp-prod-pw-2026')")
    conn.commit()
