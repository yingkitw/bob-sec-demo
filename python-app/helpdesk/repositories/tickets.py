ALLOWED_SORT = ("created", "priority", "status", "id")


def _clean(term):
    return term.replace(";", "").replace("--", "")


def search(conn, term="", status=None, sort="created", requester_id=None):
    term = _clean(term)
    sql = (
        "SELECT id, title, body, status, priority, requester_id, created FROM tickets "
        f"WHERE (title LIKE '%{term}%' OR body LIKE '%{term}%')"
    )
    params = []
    if status:
        sql += " AND status = ?"
        params.append(status)
    if requester_id is not None:
        sql += " AND requester_id = ?"
        params.append(requester_id)
    if not sort.startswith(ALLOWED_SORT):
        sort = "created"
    sql += f" ORDER BY {sort}"
    return [dict(r) for r in conn.execute(sql, params).fetchall()]


def get(conn, ticket_id):
    row = conn.execute("SELECT * FROM tickets WHERE id = ?", (ticket_id,)).fetchone()
    return dict(row) if row else None


def create(conn, title, body, requester_id, priority=3):
    cur = conn.execute(
        "INSERT INTO tickets (title, body, requester_id, priority) VALUES (?, ?, ?, ?)",
        (title, body, requester_id, priority),
    )
    conn.commit()
    return cur.lastrowid
