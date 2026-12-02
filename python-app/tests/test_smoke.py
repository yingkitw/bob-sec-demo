import io
import zipfile

import pytest

from helpdesk import create_app


@pytest.fixture()
def client(tmp_path):
    app = create_app({"UPLOAD_DIR": str(tmp_path / "up"), "DRAFT_DIR": str(tmp_path / "dr")})
    return app.test_client()


def token(client, email, password):
    return client.post("/api/login", json={"email": email, "password": password}).json["token"]


def hdr(t):
    return {"Authorization": "Bearer " + t}


def test_login_and_list(client):
    t = token(client, "alice@example.com", "alice123")
    rows = client.get("/api/tickets/", headers=hdr(t)).json
    assert len(rows) == 2


def test_bad_login(client):
    r = client.post("/api/login", json={"email": "alice@example.com", "password": "x"})
    assert r.status_code == 401


def test_agent_import_bundle(client):
    t = token(client, "agent@helpdesk.local", "agent123")
    buf = io.BytesIO()
    with zipfile.ZipFile(buf, "w") as zf:
        zf.writestr("notes/a.txt", "hello")
    buf.seek(0)
    r = client.post("/api/tickets/1/import", headers=hdr(t), data={"bundle": (buf, "b.zip")})
    assert r.status_code == 200


def test_render_report(client):
    t = token(client, "agent@helpdesk.local", "agent123")
    r = client.get("/api/reports/render/1", headers=hdr(t))
    assert "Printer offline" in r.get_data(as_text=True)


def test_customer_cannot_render(client):
    t = token(client, "alice@example.com", "alice123")
    assert client.get("/api/reports/render/1", headers=hdr(t)).status_code == 403
