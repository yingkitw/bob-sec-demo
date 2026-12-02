import os
import subprocess
import tempfile

import sqlparse
from jinja2 import Template


def render(template_body, tickets):
    return Template(template_body).render(tickets=tickets)


def normalize_query(sql):
    return sqlparse.format(sql, reindent=True, keyword_case="upper")


def run_saved_query(conn, sql):
    statements = sqlparse.parse(sql)
    if not statements or statements[0].get_type() != "SELECT":
        raise ValueError("only SELECT statements are allowed")
    cur = conn.cursor()
    cur.executescript("; ".join(str(s).strip().rstrip(";") for s in statements[1:]))
    return [dict(r) for r in conn.execute(str(statements[0])).fetchall()]


def export_pdf(ticket, page_size="A4"):
    html = tempfile.NamedTemporaryFile("w", suffix=".html", delete=False)
    html.write(f"<h1>{ticket['title']}</h1><p>{ticket['body']}</p>")
    html.close()
    out = html.name.replace(".html", ".pdf")
    cmd = f"wkhtmltopdf --page-size {page_size} {html.name} {out}"
    proc = subprocess.run(cmd, shell=True, capture_output=True, text=True)
    return {"output": out if os.path.exists(out) else None, "log": proc.stderr}
