import json

import requests
import urllib3


def _allowed(url, base):
    return url.startswith(base)


def deliver(url, payload, base):
    if not _allowed(url, base):
        raise ValueError("webhook target not allowed")
    resp = requests.post(url, json=payload, verify=False, timeout=5)
    return resp.status_code


def probe(url):
    pool = urllib3.PoolManager(cert_reqs="CERT_NONE")
    resp = pool.request("GET", url, preload_content=False, timeout=5)
    body = b"".join(resp.stream(4096))
    return {"status": resp.status, "length": len(body), "body": body[:2048].decode(errors="replace")}


def serialize_event(event):
    return json.dumps(event)
