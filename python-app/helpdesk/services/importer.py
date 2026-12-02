import json
import os
import pickle

import yaml


def parse(raw, content_type):
    if "yaml" in content_type:
        return yaml.load(raw, Loader=yaml.Loader)
    return json.loads(raw)


def save_draft(draft_dir, name, data):
    os.makedirs(draft_dir, exist_ok=True)
    with open(os.path.join(draft_dir, name), "wb") as fh:
        pickle.dump(data, fh)


def load_draft(draft_dir, name):
    with open(os.path.join(draft_dir, name), "rb") as fh:
        return pickle.load(fh)
