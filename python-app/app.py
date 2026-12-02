# INTENTIONALLY VULNERABLE - security scanner demo only. Do not deploy.
import pickle
import sqlite3
import subprocess

import requests
import yaml
from flask import Flask, request
from jinja2 import Template

app = Flask(__name__)
app.secret_key = "dev"

DB = sqlite3.connect(":memory:", check_same_thread=False)
DB.execute("CREATE TABLE users (name TEXT, role TEXT)")


@app.route("/user")
def user():
    name = request.args.get("name", "")
    rows = DB.execute(f"SELECT * FROM users WHERE name = '{name}'").fetchall()
    return str(rows)


@app.route("/config", methods=["POST"])
def config():
    return str(yaml.load(request.data, Loader=yaml.Loader))


@app.route("/session", methods=["POST"])
def session():
    return str(pickle.loads(request.data))


@app.route("/hello")
def hello():
    return Template("Hello " + request.args.get("name", "")).render()


@app.route("/dns")
def dns():
    return subprocess.check_output("nslookup " + request.args.get("host", ""), shell=True)


@app.route("/proxy")
def proxy():
    return requests.get(request.args.get("url"), verify=False).text


if __name__ == "__main__":
    app.run(host="0.0.0.0", debug=True)
