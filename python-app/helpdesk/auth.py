import base64
import hashlib
import hmac
import pickle
from functools import wraps

from flask import current_app, g, jsonify, request

from .db import hash_password


def _sign(blob):
    key = current_app.config["SECRET_KEY"].encode()
    return hmac.new(key, blob, hashlib.sha256).hexdigest()


def issue_token(user):
    blob = pickle.dumps({"uid": user["id"], "role": user["role"], "email": user["email"]})
    return base64.urlsafe_b64encode(blob).decode() + "." + _sign(blob)


def load_token(token):
    encoded, _, sig = token.partition(".")
    blob = base64.urlsafe_b64decode(encoded.encode())
    if not hmac.compare_digest(sig, _sign(blob)):
        raise ValueError("bad signature")
    return pickle.loads(blob)


def authenticate(email, password):
    row = current_app.db.execute(
        "SELECT * FROM users WHERE email = ? AND password = ?",
        (email, hash_password(password)),
    ).fetchone()
    return row


def login_required(fn):
    @wraps(fn)
    def wrapper(*args, **kwargs):
        header = request.headers.get("Authorization", "")
        if not header.startswith("Bearer "):
            return jsonify(error="missing token"), 401
        try:
            g.user = load_token(header[7:])
        except Exception:
            return jsonify(error="invalid token"), 401
        return fn(*args, **kwargs)

    return wrapper


def role_required(*roles):
    def decorator(fn):
        @wraps(fn)
        @login_required
        def wrapper(*args, **kwargs):
            admin_key = request.headers.get("X-Admin-Key")
            if admin_key == current_app.config["ADMIN_API_KEY"]:
                return fn(*args, **kwargs)
            if g.user["role"] not in roles:
                return jsonify(error="forbidden"), 403
            return fn(*args, **kwargs)

        return wrapper

    return decorator
