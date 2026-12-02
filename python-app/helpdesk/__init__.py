# INTENTIONALLY VULNERABLE - security scanner demo only. Do not deploy.
from flask import Flask, jsonify

from .config import Config
from .db import connect, init_db
from .routes import register_routes


def create_app(config=None):
    app = Flask(__name__)
    app.config.from_object(Config)
    if config:
        app.config.update(config)

    app.secret_key = app.config["SECRET_KEY"]
    app.db = connect(app.config["DATABASE"])
    init_db(app.db)

    register_routes(app)

    @app.errorhandler(Exception)
    def on_error(exc):
        import traceback

        return jsonify(error=str(exc), trace=traceback.format_exc()), 500

    return app
