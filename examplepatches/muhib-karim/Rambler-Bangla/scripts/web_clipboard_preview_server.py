#!/usr/bin/env python3
"""Ephemeral HTTP/SSE preview server for the in-APK Web Clipboard React SPA."""
import argparse, json, mimetypes, os, pathlib, queue, re, threading, time, urllib.parse, uuid
from http.cookies import SimpleCookie
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer

SESSION_COOKIE = "rambler_preview_sid"
_CTYPES = {".js": "application/javascript; charset=utf-8", ".css": "text/css; charset=utf-8", ".svg": "image/svg+xml", ".html": "text/html; charset=utf-8"}

class PortalState:
    def __init__(self, assets_dir: str, pairing_code: str, port: int) -> None:
        self.assets_dir, self.pairing_code, self.port = os.path.abspath(assets_dir), pairing_code, port
        self.lock, self.sessions, self.portal_instance_id = threading.Lock(), {}, f"preview-{int(time.time() * 1000)}"

    def get_session_id(self, headers) -> str:
        if headers and (raw := headers.get("Cookie") or ""):
            try:
                jar = SimpleCookie(); jar.load(raw)
                if (m := jar.get(SESSION_COOKIE)) and re.fullmatch(r"[A-Za-z0-9_-]{8,64}", m.value or ""): return m.value
            except Exception: pass
        return "default"

    def _bucket(self, sid: str) -> dict:
        return self.sessions.setdefault(sid, {"latest_text": "", "updated_at_ms": 0, "last_desktop_text": "", "desktop_updated_at_ms": 0, "next_client_seq": 1, "sse_clients": []})

    def is_authorized(self, query: dict[str, list[str]], headers, body_text: str = "") -> bool:
        if not self.pairing_code: return True
        supplied = next((v[0].strip() for k in ("code", "pairingCode") if (v := query.get(k)) and v[0].strip()), "")
        if not supplied and headers is not None: supplied = (headers.get("X-Pairing-Code") or "").strip()
        if not supplied and body_text:
            try:
                if isinstance(parsed := json.loads(body_text), dict): supplied = str(parsed.get("code") or parsed.get("pairingCode") or "").strip()
            except Exception: supplied = ""
        return supplied == self.pairing_code

    def build_clients_payload(self, sid: str) -> dict:
        with self.lock: return {"clients": [{"id": c["id"], "ip": "127.0.0.1", "browser": c["browser"], "connectedAtMs": c["connectedAtMs"]} for c in self._bucket(sid)["sse_clients"]]}

    def build_status_json(self, authorized: bool, sid: str) -> bytes:
        clients = self.build_clients_payload(sid)["clients"] if authorized else []
        return json.dumps({"ok": True, "pairingRequired": bool(self.pairing_code), "pairingVerified": authorized, "codeLength": len(self.pairing_code), "httpPort": self.port, "httpsPort": 0, "clients": clients}).encode("utf-8")

    def build_state_json(self, sid: str) -> bytes:
        with self.lock:
            b = self._bucket(sid); p: dict[str, object] = {"text": b["latest_text"], "updatedAtMs": b["updated_at_ms"]}
            if b["latest_text"]: p["kind"] = "text"
        return json.dumps(p).encode("utf-8")

    def register_sse_client(self, sid: str, requested_id: str, user_agent: str) -> dict:
        with self.lock:
            b = self._bucket(sid); cid = requested_id.strip() or f"web-{b['next_client_seq']}"; b["next_client_seq"] += 1
            b["sse_clients"] = [c for c in b["sse_clients"] if c["id"] != cid]
            entry = {"id": cid, "browser": user_agent[:40] if user_agent else "PreviewBrowser", "connectedAtMs": int(time.time() * 1000), "queue": queue.Queue()}
            b["sse_clients"].append(entry); return entry

    def unregister_sse_client(self, sid: str, entry: dict) -> None:
        with self.lock: b = self._bucket(sid); b["sse_clients"] = [c for c in b["sse_clients"] if c is not entry]
        self.broadcast(sid, "clients", json.dumps(self.build_clients_payload(sid)))

    def broadcast(self, sid: str, event_name: str, data_json: str) -> None:
        frame = f"event: {event_name}\ndata: {data_json}\n\n".encode("utf-8")
        with self.lock: targets = list(self._bucket(sid)["sse_clients"])
        for c in targets:
            try: c["queue"].put_nowait(frame)
            except Exception: pass

def make_handler(state: PortalState):
    class PortalHandler(BaseHTTPRequestHandler):
        protocol_version = "HTTP/1.1"
        def log_message(self, fmt: str, *args) -> None: return
        def _send(self, status: int, ctype: str, body: bytes, headers: dict[str, str] | None = None) -> None:
            self.send_response(status); self.send_header("Content-Type", ctype); self.send_header("Content-Length", str(len(body)))
            for k, v in (headers or {}).items(): self.send_header(k, v)
            self.end_headers(); self.wfile.write(body)
        def _send_json(self, status: int, body: bytes | dict) -> None:
            raw = body if isinstance(body, (bytes, bytearray)) else json.dumps(body).encode("utf-8")
            self._send(status, "application/json; charset=utf-8", raw, {"Cache-Control": "no-store", "X-Content-Type-Options": "nosniff"})
        def _serve_asset(self, rel_path: str, assign_sid: str | None = None) -> None:
            clean = "index.html" if (c := os.path.normpath(rel_path.lstrip("/"))) in (".", "") else c
            full = os.path.abspath(os.path.join(state.assets_dir, clean))
            if clean.startswith("..") or not full.startswith(state.assets_dir) or not os.path.isfile(full): self._send_json(404, b'{"ok":false,"error":"not_found"}'); return
            ctype = next((v for ext, v in _CTYPES.items() if full.endswith(ext)), None) or mimetypes.guess_type(full)[0] or "application/octet-stream"
            hdrs = {"Cache-Control": "no-store", **({"Set-Cookie": f"{SESSION_COOKIE}={assign_sid}; Path=/; SameSite=Lax"} if assign_sid else {})}
            self._send(200, ctype, pathlib.Path(full).read_bytes(), hdrs)

        def do_GET(self) -> None:
            parsed = urllib.parse.urlparse(self.path); path, query = parsed.path, urllib.parse.parse_qs(parsed.query)
            if path == "/__health": self._send(200, "text/plain; charset=utf-8", b"ok\n"); return
            sid = state.get_session_id(self.headers)
            if path in ("/", "/index.html"): self._serve_asset(path, assign_sid=(uuid.uuid4().hex if sid == "default" else None)); return
            if path == "/favicon.svg" or path.startswith("/assets/"): self._serve_asset(path); return
            if path == "/status": self._send_json(200, state.build_status_json(state.is_authorized(query, self.headers), sid)); return
            if not state.is_authorized(query, self.headers): self._send_json(401, b'{"ok":false,"error":"pairing_required"}'); return
            if path == "/state": self._send_json(200, state.build_state_json(sid))
            elif path == "/clients": self._send_json(200, state.build_clients_payload(sid))
            elif path == "/events":
                entry = state.register_sse_client(sid, (query.get("clientId") or [""])[0], self.headers.get("User-Agent") or "")
                try:
                    self.send_response(200)
                    for k, v in (("Content-Type", "text/event-stream; charset=utf-8"), ("Cache-Control", "no-cache, no-transform"), ("Connection", "keep-alive")): self.send_header(k, v)
                    self.end_headers(); clients_json = json.dumps(state.build_clients_payload(sid))
                    meta = {"portalInstanceId": state.portal_instance_id, "clientId": entry["id"], "connectedAtMs": entry["connectedAtMs"], "httpPort": state.port}
                    self.wfile.write(f": connected\r\nretry: 1500\r\n\r\nevent: meta\ndata: {json.dumps(meta)}\n\nevent: clients\ndata: {clients_json}\n\n".encode("utf-8"))
                    self.wfile.flush(); state.broadcast(sid, "clients", clients_json)
                    while True:
                        try: self.wfile.write(entry["queue"].get(timeout=5.0))
                        except queue.Empty: self.wfile.write(b": keepalive\r\n\r\n")
                        self.wfile.flush()
                except (BrokenPipeError, ConnectionResetError, OSError): pass
                finally: state.unregister_sse_client(sid, entry)
            else: self._send_json(404, b'{"ok":false,"error":"not_found"}')

        def do_POST(self) -> None:
            parsed = urllib.parse.urlparse(self.path); path, query = parsed.path, urllib.parse.parse_qs(parsed.query)
            body_text = self.rfile.read(max(0, min(int(self.headers.get("Content-Length") or "0"), 2 * 1024 * 1024))).decode("utf-8", "replace")
            sid = state.get_session_id(self.headers)
            if not state.is_authorized(query, self.headers, body_text): self._send_json(401, b'{"ok":false,"error":"pairing_required"}'); return
            try: data = json.loads(body_text or "{}")
            except Exception: data = {}
            if path == "/clipboard":
                if not (text := str(data.get("text") or "")).strip(): self._send_json(400, b'{"ok":false,"error":"empty_text"}'); return
                now_ms = int(time.time() * 1000)
                with state.lock: b = state._bucket(sid); b["last_desktop_text"], b["desktop_updated_at_ms"] = text, now_ms
                ack = {"ok": True, "status": "applied", "appliedAtMs": now_ms}
                for key in ("messageId", "clientId"):
                    if (val := str(data.get(key) or (query.get(key) or [""])[0] or "")): ack[key] = val
                state.broadcast(sid, "ack", ack_json := json.dumps(ack)); self._send_json(200, ack_json.encode("utf-8"))
            elif path == "/clear":
                with state.lock: b = state._bucket(sid); b["latest_text"] = b["last_desktop_text"] = ""; b["updated_at_ms"] = b["desktop_updated_at_ms"] = 0
                self._send_json(200, b'{"ok":true}')
            elif path == "/clients/kick": cid = str(data.get("id") or ""); self._send_json(200, {"ok": True, "kicked": bool(cid), "id": cid})
            else: self._send_json(404, b'{"ok":false,"error":"not_found"}')
    return PortalHandler

def main() -> int:
    ap = argparse.ArgumentParser(description="Serve Web Clipboard SPA preview for cloud E2E tests.")
    for f, k in (("--port", {"type": int, "default": 4174}), ("--bind", {"default": "127.0.0.1"}),
                 ("--assets", {"default": "patches/src/main/resources/web-clipboard-assets"}), ("--pairing-code", {"default": "4242"})):
        ap.add_argument(f, **k)
    args = ap.parse_args(); ThreadingHTTPServer.allow_reuse_address = ThreadingHTTPServer.daemon_threads = True
    server = ThreadingHTTPServer((args.bind, args.port), make_handler(PortalState(args.assets, args.pairing_code, args.port)))
    print(f"Web Clipboard preview server listening on http://{args.bind}:{args.port}", flush=True)
    try: server.serve_forever()
    except KeyboardInterrupt: pass
    finally: server.server_close()
    return 0

if __name__ == "__main__":
    raise SystemExit(main())
