#!/usr/bin/env python3
"""Ephemeral HTTP/SSE preview server for the in-APK Web Clipboard React SPA.

Implements the ClipboardSyncWebPortal HTTP/SSE contract (/, /assets/*, /status,
/state, /events, /clipboard, /clear, /clients, /clients/kick) using Python stdlib
only so cloud Playwright runners can exercise real user pairing, SSE sync,
language/theme switching, error states, and recovery without an Android emulator.
"""

import argparse
from http.cookies import SimpleCookie
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
import json
import mimetypes
import os
import queue
import re
import threading
import time
import urllib.parse
import uuid

SESSION_COOKIE = "rambler_preview_sid"


class PortalState:
    """In-memory portal state partitioned by session cookie for parallel test isolation."""

    def __init__(self, assets_dir: str, pairing_code: str, port: int) -> None:
        self.assets_dir = os.path.abspath(assets_dir)
        self.pairing_code = pairing_code
        self.port = port
        self.lock = threading.Lock()
        self.sessions: dict[str, dict] = {}
        self.portal_instance_id = f"preview-{int(time.time() * 1000)}"

    def get_session_id(self, headers) -> str:
        """Extract validated rambler_preview_sid cookie or fall back to 'default'."""
        if headers is not None:
            raw = headers.get("Cookie") or ""
            if raw:
                jar = SimpleCookie()
                try:
                    jar.load(raw)
                    morsel = jar.get(SESSION_COOKIE)
                    if morsel and re.fullmatch(r"[A-Za-z0-9_-]{8,64}", morsel.value or ""):
                        return morsel.value
                except Exception:
                    pass
        return "default"

    def _get_bucket_locked(self, sid: str) -> dict:
        bucket = self.sessions.get(sid)
        if bucket is None:
            bucket = {
                "latest_text": "",
                "updated_at_ms": 0,
                "last_desktop_text": "",
                "desktop_updated_at_ms": 0,
                "next_client_seq": 1,
                "sse_clients": [],
            }
            self.sessions[sid] = bucket
        return bucket

    def is_authorized(self, query: dict[str, list[str]], headers, body_text: str = "") -> bool:
        if not self.pairing_code:
            return True
        supplied = ""
        for key in ("code", "pairingCode"):
            vals = query.get(key)
            if vals and vals[0].strip():
                supplied = vals[0].strip()
                break
        if not supplied and headers is not None:
            supplied = (headers.get("X-Pairing-Code") or "").strip()
        if not supplied and body_text:
            try:
                parsed = json.loads(body_text)
                if isinstance(parsed, dict):
                    supplied = str(parsed.get("code") or parsed.get("pairingCode") or "").strip()
            except Exception:
                supplied = ""
        return supplied == self.pairing_code

    def build_clients_payload(self, sid: str) -> dict:
        with self.lock:
            bucket = self._get_bucket_locked(sid)
            items = [
                {
                    "id": c["id"],
                    "ip": "127.0.0.1",
                    "browser": c["browser"],
                    "connectedAtMs": c["connectedAtMs"],
                }
                for c in bucket["sse_clients"]
            ]
        return {"clients": items}

    def build_status_json(self, authorized: bool, sid: str) -> bytes:
        clients = self.build_clients_payload(sid)["clients"] if authorized else []
        payload = {
            "ok": True,
            "pairingRequired": bool(self.pairing_code),
            "pairingVerified": authorized,
            "codeLength": len(self.pairing_code),
            "httpPort": self.port,
            "httpsPort": 0,
            "clients": clients,
        }
        return json.dumps(payload).encode("utf-8")

    def build_state_json(self, sid: str) -> bytes:
        with self.lock:
            bucket = self._get_bucket_locked(sid)
            payload: dict[str, object] = {
                "text": bucket["latest_text"],
                "updatedAtMs": bucket["updated_at_ms"],
            }
            if bucket["latest_text"]:
                payload["kind"] = "text"
        return json.dumps(payload).encode("utf-8")

    def register_sse_client(self, sid: str, requested_id: str, user_agent: str) -> dict:
        with self.lock:
            bucket = self._get_bucket_locked(sid)
            cid = requested_id.strip() if requested_id.strip() else f"web-{bucket['next_client_seq']}"
            bucket["next_client_seq"] += 1
            bucket["sse_clients"] = [c for c in bucket["sse_clients"] if c["id"] != cid]
            entry = {
                "id": cid,
                "browser": "PreviewBrowser" if not user_agent else user_agent[:40],
                "connectedAtMs": int(time.time() * 1000),
                "queue": queue.Queue(),
            }
            bucket["sse_clients"].append(entry)
            return entry

    def unregister_sse_client(self, sid: str, entry: dict) -> None:
        with self.lock:
            bucket = self._get_bucket_locked(sid)
            bucket["sse_clients"] = [c for c in bucket["sse_clients"] if c is not entry]
        self.broadcast(sid, "clients", json.dumps(self.build_clients_payload(sid)))

    def broadcast(self, sid: str, event_name: str, data_json: str) -> None:
        frame = f"event: {event_name}\ndata: {data_json}\n\n".encode("utf-8")
        with self.lock:
            bucket = self._get_bucket_locked(sid)
            targets = list(bucket["sse_clients"])
        for c in targets:
            try:
                c["queue"].put_nowait(frame)
            except Exception:
                pass


def make_handler(state: PortalState):
    class PortalHandler(BaseHTTPRequestHandler):
        protocol_version = "HTTP/1.1"

        def log_message(self, fmt: str, *args) -> None:
            return

        def _send_json(self, status: int, body: bytes) -> None:
            self.send_response(status)
            self.send_header("Content-Type", "application/json; charset=utf-8")
            self.send_header("Content-Length", str(len(body)))
            self.send_header("Cache-Control", "no-store")
            self.send_header("X-Content-Type-Options", "nosniff")
            self.end_headers()
            self.wfile.write(body)

        def _serve_asset(self, rel_path: str, assign_sid: str | None = None) -> None:
            clean = os.path.normpath(rel_path.lstrip("/"))
            if clean in (".", ""):
                clean = "index.html"
            if clean.startswith(".."):
                self._send_json(404, b'{"ok":false,"error":"not_found"}')
                return
            full = os.path.abspath(os.path.join(state.assets_dir, clean))
            if not full.startswith(state.assets_dir) or not os.path.isfile(full):
                self._send_json(404, b'{"ok":false,"error":"not_found"}')
                return
            with open(full, "rb") as fh:
                data = fh.read()
            ctype, _ = mimetypes.guess_type(full)
            if full.endswith(".js"):
                ctype = "application/javascript; charset=utf-8"
            elif full.endswith(".css"):
                ctype = "text/css; charset=utf-8"
            elif full.endswith(".svg"):
                ctype = "image/svg+xml"
            elif full.endswith(".html"):
                ctype = "text/html; charset=utf-8"
            elif not ctype:
                ctype = "application/octet-stream"
            self.send_response(200)
            self.send_header("Content-Type", ctype)
            self.send_header("Content-Length", str(len(data)))
            self.send_header("Cache-Control", "no-store")
            if assign_sid:
                self.send_header("Set-Cookie", f"{SESSION_COOKIE}={assign_sid}; Path=/; SameSite=Lax")
            self.end_headers()
            self.wfile.write(data)

        def do_GET(self) -> None:
            parsed = urllib.parse.urlparse(self.path)
            path = parsed.path
            query = urllib.parse.parse_qs(parsed.query)

            if path == "/__health":
                body = b"ok\n"
                self.send_response(200)
                self.send_header("Content-Type", "text/plain; charset=utf-8")
                self.send_header("Content-Length", str(len(body)))
                self.end_headers()
                self.wfile.write(body)
                return

            sid = state.get_session_id(self.headers)
            if path in ("/", "/index.html"):
                assign_sid = uuid.uuid4().hex if sid == "default" else None
                self._serve_asset(path, assign_sid=assign_sid)
                return

            if path == "/favicon.svg" or path.startswith("/assets/"):
                self._serve_asset(path)
                return

            authorized = state.is_authorized(query, self.headers)
            if path == "/status":
                self._send_json(200, state.build_status_json(authorized, sid))
                return

            if not authorized:
                self._send_json(401, b'{"ok":false,"error":"pairing_required"}')
                return

            if path == "/state":
                self._send_json(200, state.build_state_json(sid))
                return

            if path == "/clients":
                self._send_json(200, json.dumps(state.build_clients_payload(sid)).encode("utf-8"))
                return

            if path == "/events":
                req_cid = (query.get("clientId") or [""])[0]
                ua = self.headers.get("User-Agent") or ""
                entry = state.register_sse_client(sid, req_cid, ua)
                try:
                    self.send_response(200)
                    self.send_header("Content-Type", "text/event-stream; charset=utf-8")
                    self.send_header("Cache-Control", "no-cache, no-transform")
                    self.send_header("Connection", "keep-alive")
                    self.end_headers()
                    self.wfile.write(b": connected\r\nretry: 1500\r\n\r\n")
                    meta = {
                        "portalInstanceId": state.portal_instance_id,
                        "clientId": entry["id"],
                        "connectedAtMs": entry["connectedAtMs"],
                        "httpPort": state.port,
                    }
                    self.wfile.write(f"event: meta\ndata: {json.dumps(meta)}\n\n".encode("utf-8"))
                    clients_json = json.dumps(state.build_clients_payload(sid))
                    self.wfile.write(f"event: clients\ndata: {clients_json}\n\n".encode("utf-8"))
                    self.wfile.flush()
                    state.broadcast(sid, "clients", clients_json)
                    while True:
                        try:
                            frame = entry["queue"].get(timeout=5.0)
                            self.wfile.write(frame)
                            self.wfile.flush()
                        except queue.Empty:
                            self.wfile.write(b": keepalive\r\n\r\n")
                            self.wfile.flush()
                except (BrokenPipeError, ConnectionResetError, OSError):
                    pass
                finally:
                    state.unregister_sse_client(sid, entry)
                return

            self._send_json(404, b'{"ok":false,"error":"not_found"}')

        def do_POST(self) -> None:
            parsed = urllib.parse.urlparse(self.path)
            path = parsed.path
            query = urllib.parse.parse_qs(parsed.query)
            length = int(self.headers.get("Content-Length") or "0")
            raw_body = self.rfile.read(max(0, min(length, 2 * 1024 * 1024)))
            body_text = raw_body.decode("utf-8", "replace")
            sid = state.get_session_id(self.headers)

            if not state.is_authorized(query, self.headers, body_text):
                self._send_json(401, b'{"ok":false,"error":"pairing_required"}')
                return

            if path == "/clipboard":
                try:
                    data = json.loads(body_text or "{}")
                except Exception:
                    data = {}
                text = str(data.get("text") or "")
                if not text.strip():
                    self._send_json(400, b'{"ok":false,"error":"empty_text"}')
                    return
                now_ms = int(time.time() * 1000)
                client_id = str(data.get("clientId") or (query.get("clientId") or [""])[0] or "")
                message_id = str(data.get("messageId") or (query.get("messageId") or [""])[0] or "")
                with state.lock:
                    bucket = state._get_bucket_locked(sid)
                    bucket["last_desktop_text"] = text
                    bucket["desktop_updated_at_ms"] = now_ms
                ack = {
                    "ok": True,
                    "status": "applied",
                    "appliedAtMs": now_ms,
                }
                if message_id:
                    ack["messageId"] = message_id
                if client_id:
                    ack["clientId"] = client_id
                ack_json = json.dumps(ack)
                state.broadcast(sid, "ack", ack_json)
                self._send_json(200, ack_json.encode("utf-8"))
                return

            if path == "/clear":
                with state.lock:
                    bucket = state._get_bucket_locked(sid)
                    bucket["latest_text"] = ""
                    bucket["updated_at_ms"] = 0
                    bucket["last_desktop_text"] = ""
                    bucket["desktop_updated_at_ms"] = 0
                self._send_json(200, b'{"ok":true}')
                return

            if path == "/clients/kick":
                try:
                    data = json.loads(body_text or "{}")
                except Exception:
                    data = {}
                cid = str(data.get("id") or "")
                self._send_json(200, json.dumps({"ok": True, "kicked": bool(cid), "id": cid}).encode("utf-8"))
                return

            self._send_json(404, b'{"ok":false,"error":"not_found"}')

    return PortalHandler


def main() -> int:
    parser = argparse.ArgumentParser(description="Serve Web Clipboard SPA preview for cloud E2E tests.")
    parser.add_argument("--port", type=int, default=4174)
    parser.add_argument("--bind", default="127.0.0.1")
    parser.add_argument("--assets", default="patches/src/main/resources/web-clipboard-assets")
    parser.add_argument("--pairing-code", default="4242")
    args = parser.parse_args()

    state = PortalState(args.assets, args.pairing_code, args.port)
    ThreadingHTTPServer.allow_reuse_address = True
    ThreadingHTTPServer.daemon_threads = True
    server = ThreadingHTTPServer((args.bind, args.port), make_handler(state))
    print(f"Web Clipboard preview server listening on http://{args.bind}:{args.port}", flush=True)
    try:
        server.serve_forever()
    except KeyboardInterrupt:
        pass
    finally:
        server.server_close()
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
