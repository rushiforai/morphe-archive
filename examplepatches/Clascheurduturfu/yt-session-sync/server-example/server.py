#!/usr/bin/env python3
"""Minimal zero-dependency HTTP GET/PUT/DELETE session sync server for yt-session-sync.

Environment variables:
    SYNC_TOKEN   Required shared bearer token (Authorization: Bearer <token>).
    SYNC_HOST    Bind address (default: 127.0.0.1 — put behind TLS reverse proxy for public use).
    SYNC_PORT    Bind port (default: 8799).
    SYNC_DATA    Path to session JSON file (default: ~/.local/share/yt-session-sync/session.json).
    CORS_ORIGIN  Access-Control-Allow-Origin header value (default: *).
"""

import hmac
import json
import math
import os
import stat
import sys
import tempfile
import threading
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from pathlib import Path
from urllib.parse import urlparse

MAX_BODY_BYTES = 128 * 1024
TOKEN = os.environ.get("SYNC_TOKEN", "").strip()
HOST = os.environ.get("SYNC_HOST", "127.0.0.1").strip() or "127.0.0.1"
PORT = int(os.environ.get("SYNC_PORT", "8799"))
DATA_PATH = Path(
    os.environ.get(
        "SYNC_DATA",
        str(Path.home() / ".local" / "share" / "yt-session-sync" / "session.json"),
    )
).expanduser()
CORS_ORIGIN = os.environ.get("CORS_ORIGIN", "*").strip() or "*"

_LOCK = threading.Lock()


def _authorized(headers) -> bool:
    if not TOKEN:
        return False
    auth = (headers.get("Authorization") or "").strip()
    if auth.lower().startswith("bearer "):
        candidate = auth[7:].strip()
    else:
        candidate = auth
    return bool(candidate) and hmac.compare_digest(candidate, TOKEN)


def _read_session():
    try:
        return json.loads(DATA_PATH.read_text(encoding="utf-8"))
    except FileNotFoundError:
        return None
    except Exception:
        return None


def _write_session_atomic(payload: dict) -> None:
    DATA_PATH.parent.mkdir(parents=True, exist_ok=True)
    try:
        os.chmod(DATA_PATH.parent, stat.S_IRWXU)
    except OSError:
        pass
    encoded = json.dumps(payload, separators=(",", ":")).encode("utf-8")
    fd, tmp_name = tempfile.mkstemp(prefix=".session.", dir=str(DATA_PATH.parent))
    try:
        with os.fdopen(fd, "wb") as fh:
            fh.write(encoded)
            fh.flush()
            os.fsync(fh.fileno())
        try:
            os.chmod(tmp_name, stat.S_IRUSR | stat.S_IWUSR)
        except OSError:
            pass
        os.replace(tmp_name, DATA_PATH)
    except Exception:
        try:
            os.unlink(tmp_name)
        except OSError:
            pass
        raise


class SessionHandler(BaseHTTPRequestHandler):
    server_version = "yt-session-sync/0.1.4"

    def log_message(self, fmt, *args):
        path_only = urlparse(self.path).path
        sys.stderr.write(f"[sync] {self.address_string()} {self.command} {path_only}\n")

    def _send_cors(self):
        self.send_header("Access-Control-Allow-Origin", CORS_ORIGIN)
        self.send_header("Access-Control-Allow-Methods", "GET, PUT, POST, DELETE, OPTIONS")
        self.send_header("Access-Control-Allow-Headers", "Authorization, Content-Type")
        self.send_header("Cache-Control", "no-store")

    def _send_json(self, code: int, body: dict, extra_headers=None):
        raw = json.dumps(body, separators=(",", ":")).encode("utf-8")
        self.send_response(code)
        self._send_cors()
        self.send_header("Content-Type", "application/json; charset=utf-8")
        self.send_header("Content-Length", str(len(raw)))
        if extra_headers:
            for k, v in extra_headers.items():
                self.send_header(k, v)
        self.end_headers()
        self.wfile.write(raw)

    def _send_empty(self, code: int):
        self.send_response(code)
        self._send_cors()
        self.send_header("Content-Length", "0")
        self.end_headers()

    def do_OPTIONS(self):
        self._send_empty(204)

    def do_GET(self):
        parsed = urlparse(self.path)
        if parsed.path == "/health":
            self._send_json(200, {"ok": True, "sync_enabled": bool(TOKEN)})
            return
        if parsed.path != "/api/session":
            self._send_json(404, {"error": "not found"})
            return
        if not _authorized(self.headers):
            self._send_json(401, {"error": "unauthorized"})
            return
        with _LOCK:
            data = _read_session()
        if data is None:
            self._send_empty(204)
            return
        self._send_json(200, data)

    def do_PUT(self):
        self._handle_write()

    def do_POST(self):
        self._handle_write()

    def _handle_write(self):
        parsed = urlparse(self.path)
        if parsed.path != "/api/session":
            self._send_json(404, {"error": "not found"})
            return
        if not _authorized(self.headers):
            self._send_json(401, {"error": "unauthorized"})
            return
        try:
            length = int(self.headers.get("Content-Length") or "0")
        except ValueError:
            self._send_json(400, {"error": "invalid content-length"})
            return
        if length <= 0 or length > MAX_BODY_BYTES:
            self._send_json(413, {"error": "payload too large or empty"})
            return
        try:
            def _reject_nonfinite(val):
                raise ValueError(f"non-finite JSON constant: {val}")
            incoming = json.loads(self.rfile.read(length).decode("utf-8"), parse_constant=_reject_nonfinite)
        except Exception:
            self._send_json(400, {"error": "invalid json"})
            return
        if not isinstance(incoming, dict):
            self._send_json(400, {"error": "json object required"})
            return

        raw_ts = incoming.get("updatedAt")
        if (
            isinstance(raw_ts, bool)
            or not isinstance(raw_ts, (int, float))
            or (isinstance(raw_ts, float) and not math.isfinite(raw_ts))
            or raw_ts < 1
        ):
            self._send_json(400, {"error": "positive finite updatedAt timestamp required"})
            return
        new_ts = int(raw_ts)
        incoming["updatedAt"] = new_ts

        with _LOCK:
            current = _read_session()
            cur_ts = int(current.get("updatedAt", 0)) if isinstance(current, dict) else 0
            if current is not None and cur_ts > new_ts:
                self._send_json(200, current, extra_headers={"X-Sync-Stale": "1"})
                return
            _write_session_atomic(incoming)
        self._send_json(200, incoming)

    def do_DELETE(self):
        parsed = urlparse(self.path)
        if parsed.path != "/api/session":
            self._send_json(404, {"error": "not found"})
            return
        if not _authorized(self.headers):
            self._send_json(401, {"error": "unauthorized"})
            return
        with _LOCK:
            try:
                DATA_PATH.unlink()
            except FileNotFoundError:
                pass
        self._send_empty(204)


def main():
    if not TOKEN:
        sys.stderr.write("Error: set SYNC_TOKEN environment variable before starting.\n")
        sys.exit(2)
    server = ThreadingHTTPServer((HOST, PORT), SessionHandler)
    sys.stderr.write(f"[sync] listening on http://{HOST}:{PORT}/api/session (data: {DATA_PATH})\n")
    try:
        server.serve_forever()
    except KeyboardInterrupt:
        pass


if __name__ == "__main__":
    main()
