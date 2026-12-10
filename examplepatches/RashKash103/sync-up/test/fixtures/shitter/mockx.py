#!/usr/bin/env python3
"""A stand-in for X's API, so a real Shitter can be made to render without an account.

Shitter's `apiProxy` rewrites every GraphQL call from `https://x.com/i/api/...` to
`http://<this host>/x.com/i/api/...`, so nothing here has to deal with TLS, cookies or
tokens -- the session in `sessions.jsonl` only has to parse. Every request is logged so the
payloads can be grown against the parser rather than guessed at.
"""
import json, os, sys
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from urllib.parse import urlparse, parse_qs

HERE = os.path.dirname(os.path.abspath(__file__))
PAYLOADS = os.path.join(HERE, "payloads")

class Handler(BaseHTTPRequestHandler):
    def log_message(self, *a):
        pass

    def do_GET(self):
        self.answer()

    def do_POST(self):
        self.answer()

    def answer(self):
        path = urlparse(self.path).path
        name = path.rstrip("/").split("/")[-1]
        with open(os.path.join(HERE, "asked.log"), "a") as log:
            log.write(f"{self.command} {self.path}\n")
        body = None
        for candidate in (name, name.split("?")[0]):
            at = os.path.join(PAYLOADS, candidate + ".json")
            if os.path.exists(at):
                body = open(at, "rb").read()
                break
        if body is None:
            body = b'{"data":{}}'
            with open(os.path.join(HERE, "missing.log"), "a") as log:
                log.write(f"{name}  <- {self.path}\n")
        self.send_response(200)
        self.send_header("Content-Type", "application/json")
        self.send_header("Content-Length", str(len(body)))
        self.end_headers()
        self.wfile.write(body)

if __name__ == "__main__":
    os.makedirs(PAYLOADS, exist_ok=True)
    port = int(sys.argv[1]) if len(sys.argv) > 1 else 7000
    ThreadingHTTPServer(("0.0.0.0", port), Handler).serve_forever()
