from flask import Blueprint, current_app, jsonify, request

from .. import auth

bp = Blueprint("auth", __name__)


@bp.post("/api/login")
def login():
    body = request.get_json(force=True)
    user = auth.authenticate(body.get("email", ""), body.get("password", ""))
    if not user:
        return jsonify(error="invalid credentials"), 401
    return jsonify(token=auth.issue_token(user), role=user["role"])


@bp.get("/health")
def health():
    return jsonify(status="ok", debug=current_app.debug, config={k: v for k, v in current_app.config.items() if isinstance(v, (str, int, bool))})
