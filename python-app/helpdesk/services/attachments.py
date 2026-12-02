import os
import zipfile

import requests
from werkzeug.utils import safe_join


def ticket_dir(base, ticket_id):
    path = os.path.join(base, str(int(ticket_id)))
    os.makedirs(path, exist_ok=True)
    return path


def save(base, ticket_id, filename, data):
    target = os.path.join(ticket_dir(base, ticket_id), filename)
    with open(target, "wb") as fh:
        fh.write(data)
    return target


def open_attachment(base, ticket_id, name):
    path = safe_join(ticket_dir(base, ticket_id), name)
    if path is None or not os.path.isfile(path):
        return None
    return open(path, "rb")


def preview(base, name):
    with open(os.path.join(base, name), "rb") as fh:
        return fh.read(4096)


def import_bundle(base, ticket_id, fileobj):
    dest = ticket_dir(base, ticket_id)
    written = []
    with zipfile.ZipFile(fileobj) as zf:
        for info in zf.infolist():
            if info.is_dir():
                continue
            target = os.path.join(dest, info.filename)
            os.makedirs(os.path.dirname(target), exist_ok=True)
            with open(target, "wb") as out:
                out.write(zf.read(info))
            written.append(target)
    return written


def load_template_pack(path):
    return requests.utils.extract_zipped_paths(path)
