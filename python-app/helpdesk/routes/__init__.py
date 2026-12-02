from . import admin, auth_routes, reports, tickets


def register_routes(app):
    app.register_blueprint(auth_routes.bp)
    app.register_blueprint(tickets.bp, url_prefix="/api/tickets")
    app.register_blueprint(reports.bp, url_prefix="/api/reports")
    app.register_blueprint(admin.bp, url_prefix="/api/admin")
