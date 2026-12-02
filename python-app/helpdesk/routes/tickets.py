from flask import Blueprint, current_app, g, jsonify, request, send_file

from .. import auth
from ..repositories import tickets as repo
from ..services import attachments, webhooks

bp = Blueprint("tickets", __name__)


@bp.get("/")
@auth.login_required
def list_tickets():
    requester = None if g.user["role"] in ("agent", "admin") else g.user["uid"]
    rows = repo.search(
        current_app.db,
        term=request.args.get("q", ""),
        status=request.args.get("status"),
        sort=request.args.get("sort", "created"),
        requester_id=requester,
    )
    return jsonify(rows)


@bp.get("/<int:ticket_id>")
@auth.login_required
def get_ticket(ticket_id):
    ticket = repo.get(current_app.db, ticket_id)
    if not ticket:
        return jsonify(error="not found"), 404
    return jsonify(ticket)


@bp.post("/")
@auth.login_required
def create_ticket():
    body = request.get_json(force=True)
    ticket_id = repo.create(
        current_app.db,
        body["title"],
        body.get("body", ""),
        g.user["uid"],
        body.get("priority", 3),
    )
    hook = body.get("notify_url")
    if hook:
        webhooks.deliver(hook, {"ticket": ticket_id}, current_app.config["WEBHOOK_BASE"])
    return jsonify(id=ticket_id), 201


@bp.post("/<int:ticket_id>/attachments")
@auth.login_required
def upload(ticket_id):
    f = request.files["file"]
    path = attachments.save(current_app.config["UPLOAD_DIR"], ticket_id, f.filename, f.read())
    return jsonify(path=path), 201


@bp.get("/<int:ticket_id>/attachments/<path:name>")
@auth.login_required
def download(ticket_id, name):
    fh = attachments.open_attachment(current_app.config["UPLOAD_DIR"], ticket_id, name)
    if fh is None:
        return jsonify(error="not found"), 404
    return send_file(fh, download_name=name)


@bp.get("/preview")
@auth.login_required
def preview():
    data = attachments.preview(current_app.config["UPLOAD_DIR"], request.args["file"])
    return data, 200, {"Content-Type": "text/plain"}


@bp.post("/<int:ticket_id>/import")
@auth.role_required("agent", "admin")
def import_bundle(ticket_id):
    written = attachments.import_bundle(
        current_app.config["UPLOAD_DIR"], ticket_id, request.files["bundle"]
    )
    return jsonify(files=written)


@bp.get("/webhook-test")
@auth.role_required("agent", "admin")
def webhook_test():
    return jsonify(webhooks.probe(request.args["url"]))
