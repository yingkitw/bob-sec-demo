# INTENTIONALLY VULNERABLE - security scanner demo only. Do not deploy.
import pickle
import sqlite3
import subprocess

import requests
import yaml
from flask import Flask, request
from jinja2 import Template

app = Flask(__name__)
app.secret_key = "dev"  # CWE-798: hardcoded secret

DB = sqlite3.connect(":memory:", check_same_thread=False)
DB.execute("CREATE TABLE users (name TEXT, role TEXT)")


# CWE-89: SQL injection
@app.route("/user")
def user():
    name = request.args.get("name", "")
    rows = DB.execute(f"SELECT * FROM users WHERE name = '{name}'").fetchall()
    return str(rows)


# CWE-502: unsafe YAML deserialization (PyYAML 5.3: CVE-2020-1747, CVE-2020-14343)
@app.route("/config", methods=["POST"])
def config():
    return str(yaml.load(request.data, Loader=yaml.Loader))


# CWE-502: pickle deserialization of untrusted data
@app.route("/session", methods=["POST"])
def session():
    return str(pickle.loads(request.data))


# CWE-1336: server-side template injection (Jinja2 2.11.2: CVE-2024-34064, CVE-2020-28493)
@app.route("/hello")
def hello():
    return Template("Hello " + request.args.get("name", "")).render()


# CWE-78: command injection
@app.route("/dns")
def dns():
    return subprocess.check_output("nslookup " + request.args.get("host", ""), shell=True)


# CWE-295 / CWE-918: TLS verification disabled + SSRF (requests 2.25.0: CVE-2023-32681, CVE-2024-35195)
@app.route("/proxy")
def proxy():
    return requests.get(request.args.get("url"), verify=False).text


if __name__ == "__main__":
    app.run(host="0.0.0.0", debug=True)  # CWE-489: debug console exposed
