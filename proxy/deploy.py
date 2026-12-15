#!/usr/bin/env python3
"""Deploy the Seeker Scout proxy as a Cloudflare Worker via the REST API.

Reads the API token from ~/cf-token.txt and the CoinGecko key from
~/seeker-key.txt. Neither is printed.

Usage: python3 deploy.py [account_id]
"""
import json
import os
import sys
import urllib.request
import uuid
from pathlib import Path

ACCOUNT = sys.argv[1] if len(sys.argv) > 1 else "93fa21488eae7a4b2882848f92463b21"
SCRIPT_NAME = "seeker-scout-proxy"
API = "https://api.cloudflare.com/client/v4"

tok = Path.home().joinpath("cf-token.txt").read_text().strip()
cg = Path.home().joinpath("seeker-key.txt").read_text().strip()

HERE = Path(__file__).resolve().parent
src = (HERE / "src" / "index.js").read_bytes()


def multipart(fields, files):
    """Build a multipart/form-data body. fields: {name: str}, files: {name: (filename, bytes, ctype)}"""
    boundary = "----scout" + uuid.uuid4().hex
    out = bytearray()
    for k, v in fields.items():
        out += f"--{boundary}\r\n".encode()
        out += f'Content-Disposition: form-data; name="{k}"\r\n\r\n'.encode()
        out += str(v).encode() + b"\r\n"
    for k, (fn, data, ctype) in files.items():
        out += f"--{boundary}\r\n".encode()
        out += f'Content-Disposition: form-data; name="{k}"; filename="{fn}"\r\n'.encode()
        out += f"Content-Type: {ctype}\r\n\r\n".encode()
        out += data + b"\r\n"
    out += f"--{boundary}--\r\n".encode()
    return bytes(out), f"multipart/form-data; boundary={boundary}"


def call(method, path, data=None, ctype="application/json"):
    req = urllib.request.Request(
        API + path,
        data=data,
        method=method,
        headers={"Authorization": f"Bearer {tok}", "Content-Type": ctype},
    )
    try:
        with urllib.request.urlopen(req, timeout=60) as r:
            body = r.read().decode()
            return r.status, json.loads(body) if body else {}
    except urllib.error.HTTPError as e:
        body = e.read().decode()
        return e.code, json.loads(body) if body else {}


# 1. Upload the script. ES modules need metadata.main_module.
metadata = json.dumps({"main_module": "index.js", "compatibility_date": "2026-12-01"})
body, ctype = multipart(
    {"metadata": metadata},
    {"index.js": ("index.js", src, "application/javascript+module")},
)
status, res = call(
    "PUT",
    f"/accounts/{ACCOUNT}/workers/scripts/{SCRIPT_NAME}",
    data=body,
    ctype=ctype,
)
print("upload:", status, "success:", res.get("success"))
if not res.get("success"):
    print(json.dumps(res.get("errors", []), indent=2))
    sys.exit(1)

# 2. Set secrets: CoinGecko Analyst key + the pro flag.
status, res = call(
    "PUT",
    f"/accounts/{ACCOUNT}/workers/scripts/{SCRIPT_NAME}/secrets",
    data=json.dumps({"name": "COINGECKO_KEY", "text": cg, "type": "secret_text"}).encode(),
)
print("secret COINGECKO_KEY:", status, "success:", res.get("success"))
if not res.get("success"):
    print(json.dumps(res.get("errors", []), indent=2))

status, res = call(
    "PUT",
    f"/accounts/{ACCOUNT}/workers/scripts/{SCRIPT_NAME}/secrets",
    data=json.dumps({"name": "COINGECKO_PRO", "text": "1", "type": "secret_text"}).encode(),
)
print("secret COINGECKO_PRO:", status, "success:", res.get("success"))

# 3. Enable workers.dev subdomain for the script.
status, res = call(
    "POST",
    f"/accounts/{ACCOUNT}/workers/scripts/{SCRIPT_NAME}/subdomain",
    data=json.dumps({"enabled": True}).encode(),
)
print("subdomain:", status, "success:", res.get("success"))
if not res.get("success"):
    print(json.dumps(res.get("errors", []), indent=2))

# 4. Find the workers.dev URL.
status, res = call("GET", f"/accounts/{ACCOUNT}/workers/subdomain")
sub = (res.get("result") or {}).get("subdomain")
print("workers.dev subdomain:", sub)
if sub:
    print(f"URL: https://{SCRIPT_NAME}.{sub}.workers.dev")
