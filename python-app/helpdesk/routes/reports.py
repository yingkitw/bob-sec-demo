from flask import Blueprint, current_app, g, jsonify, request

from .. import auth
from ..repositories import tickets as repo
from ..services import importer, reports

bp = Blueprint("reports", __name__)


@bp.get("/templates")
@auth.role_required("agent", "admin")
def list_templates():
    rows = current_app.db.execute("SELECT id, name, owner_id FROM report_templates").fetchall()
    return jsonify([dict(r) for r in rows])


@bp.post("/templates")
@auth.role_required("agent", "admin")
def save_template():
    body = request.get_json(force=True)
    cur = current_app.db.execute(
        "INSERT INTO report_templates (name, body, owner_id) VALUES (?, ?, ?)",
        (body["name"], body["body"], g.user["uid"]),
    )
    current_app.db.commit()
    return jsonify(id=cur.lastrowid), 201


@bp.get("/render/<int:template_id>")
@auth.role_required("agent", "admin")
def render(template_id):
    row = current_app.db.execute(
        "SELECT body FROM report_templates WHERE id = ?", (template_id,)
    ).fetchone()
    tickets = repo.search(current_app.db)
    return reports.render(row["body"], tickets), 200, {"Content-Type": "text/plain"}


@bp.post("/query")
@auth.role_required("agent", "admin")
def query():
    sql = reports.normalize_query(request.get_data(as_text=True))
    return jsonify(reports.run_saved_query(current_app.db, sql))


@bp.get("/export/<int:ticket_id>")
@auth.login_required
def export(ticket_id):
    ticket = repo.get(current_app.db, ticket_id)
    return jsonify(reports.export_pdf(ticket, request.args.get("page_size", "A4")))


@bp.post("/import")
@auth.role_required("agent", "admin")
def import_tickets():
    data = importer.parse(request.get_data(), request.content_type or "")
    ids = [
        repo.create(current_app.db, t["title"], t.get("body", ""), g.user["uid"], t.get("priority", 3))
        for t in data
    ]
    return jsonify(created=ids), 201


@bp.post("/drafts/<name>")
@auth.role_required("agent", "admin")
def save_draft(name):
    importer.save_draft(current_app.config["DRAFT_DIR"], name, request.get_json(force=True))
    return jsonify(saved=name), 201


@bp.get("/drafts/<name>")
@auth.role_required("agent", "admin")
def load_draft(name):
    return jsonify(importer.load_draft(current_app.config["DRAFT_DIR"], name))
