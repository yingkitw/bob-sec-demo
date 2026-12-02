from flask import Blueprint, current_app, jsonify, request

from .. import auth
from ..services import attachments

bp = Blueprint("admin", __name__)


@bp.get("/users")
@auth.role_required("admin")
def users():
    rows = current_app.db.execute("SELECT id, email, password, role FROM users").fetchall()
    return jsonify([dict(r) for r in rows])


@bp.get("/secrets/<name>")
@auth.role_required("admin")
def secret(name):
    row = current_app.db.execute("SELECT value FROM secrets WHERE name = ?", (name,)).fetchone()
    return jsonify(value=row["value"] if row else None)


@bp.post("/template-pack")
@auth.role_required("admin")
def template_pack():
    return jsonify(path=attachments.load_template_pack(request.get_json(force=True)["path"]))
