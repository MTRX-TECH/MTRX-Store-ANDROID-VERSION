#!/usr/bin/env python3
"""
MTRX Store Catalog & Endpoint Signer (ECDSA P-256 / SHA256withECDSA)
Builds catalog.json, computes sha256/sizeBytes, signs {payload, signature},
and uploads to both the MTRX Mobile Server and GitHub.
"""
import base64
import hashlib
import json
import os
import subprocess
import time
import urllib.request
from pathlib import Path

from cryptography.hazmat.primitives import hashes, serialization
from cryptography.hazmat.primitives.asymmetric import ec

ROOT = Path(__file__).resolve().parent
PRIV_KEY_PATH = ROOT / "keys" / "mtrx_catalog_private.pem"
CATALOG_PATH = ROOT / "catalog.json"
ASSETS_CATALOG_PATH = ROOT / "app" / "src" / "main" / "assets" / "catalog.json"
ENDPOINT_PATH = ROOT / "endpoint.json"


def sign_payload(payload_str: str) -> str:
    with open(PRIV_KEY_PATH, "rb") as f:
        priv = serialization.load_pem_private_key(f.read(), password=None)
    sig = priv.sign(payload_str.encode("utf-8"), ec.ECDSA(hashes.SHA256()))
    return base64.b64encode(sig).decode("ascii")


def main():
    if not PRIV_KEY_PATH.exists():
        raise FileNotFoundError(f"Private key not found at {PRIV_KEY_PATH}")

    now = int(time.time())
    exp = now + 30 * 24 * 3600  # 30 days

    with open(CATALOG_PATH, "r", encoding="utf-8") as f:
        apps = json.load(f)

    # Refresh APK hashes if local APK exists
    store_apk = ROOT / "MTRX-Store-v2.0.0.apk"
    if store_apk.exists():
        h = hashlib.sha256(store_apk.read_bytes()).hexdigest()
        s = store_apk.stat().st_size
        for app in apps:
            if app.get("packageName") == "com.mtrx.store":
                app["sha256"] = h
                app["sizeBytes"] = s

    payload_obj = {"issuedAt": now, "expiresAt": exp, "apps": apps}
    payload_str = json.dumps(payload_obj, separators=(",", ":"))
    envelope = {"payload": payload_str, "signature": sign_payload(payload_str)}

    # Save signed envelope to catalog.signed.json (and keep catalog.json for backwards compatibility)
    with open(ROOT / "catalog.signed.json", "w", encoding="utf-8") as f:
        json.dump(envelope, f, indent=2)
    with open(ASSETS_CATALOG_PATH, "w", encoding="utf-8") as f:
        json.dump(apps, f, indent=2)

    # Sign endpoint.json if present
    if ENDPOINT_PATH.exists():
        ep = json.loads(ENDPOINT_PATH.read_text(encoding="utf-8"))
        ep_payload = ep.get("payload", "")
        if ep_payload:
            ep["signature"] = sign_payload(ep_payload)
            ENDPOINT_PATH.write_text(json.dumps(ep, indent=2), encoding="utf-8")

    print(f"Signed catalog.signed.json & endpoint.json (issuedAt={now})")

    # Optional upload to local/forwarded MTRX-Server
    api_key = os.environ.get("MTRX_CATALOG_WRITE_KEY", "MTRX-SEC-2026-KEY")
    server_url = os.environ.get("MTRX_SERVER_URL", "http://127.0.0.1:8080")
    for app in apps:
        req = urllib.request.Request(
            f"{server_url}/api/db/MTRX-STORE_catalog",
            data=json.dumps(app).encode("utf-8"),
            headers={"Content-Type": "application/json", "X-MTRX-API-KEY": api_key},
            method="POST",
        )
        try:
            with urllib.request.urlopen(req, timeout=3):
                pass
        except Exception as e:
            print(f"Server upload skipped/failed for {app.get('packageName')}: {e}")
            break

    # Push to GitHub
    subprocess.run(["git", "-C", str(ROOT), "add", "catalog.json", "catalog.signed.json", "endpoint.json"], check=False)
    subprocess.run(["git", "-C", str(ROOT), "commit", "-m", f"chore: signed catalog ({now})"], check=False)
    subprocess.run(["git", "-C", str(ROOT), "push", "origin", "main"], check=False)


if __name__ == "__main__":
    main()
