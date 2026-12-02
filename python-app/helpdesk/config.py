import os


class Config:
    SECRET_KEY = "helpdesk-dev-secret"
    DATABASE = os.environ.get("HELPDESK_DB", ":memory:")
    UPLOAD_DIR = os.environ.get("HELPDESK_UPLOADS", "/tmp/helpdesk/uploads")
    DRAFT_DIR = os.environ.get("HELPDESK_DRAFTS", "/tmp/helpdesk/drafts")
    ADMIN_API_KEY = "hd-admin-7f3a9c1e5b"
    WEBHOOK_BASE = "https://hooks.example.com"
    DEBUG = True
