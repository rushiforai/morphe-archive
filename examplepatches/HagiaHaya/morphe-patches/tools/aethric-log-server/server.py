#!/usr/bin/env python3
"""Aethric Battle Log receiver: phones running the Quick Hacks mod post their new Battle Log rows
here (Filters > Battle Log > Send To Server), one JSON row per line, one file per hero; a fight is stored once (matched by its start time `ts` and Battle Log `id`).

    server.py serve [--host 0.0.0.0] [--port 8791]   run the receiver
    server.py pair [minutes]                          let new phones register (default 60 min)
    server.py status                                  phones, heroes and row counts

Data: $AETHRIC_LOG_DIR (default ~/.local/share/aethric-logs)/<hero>-<uuid8>/rows.jsonl, which
tools/aethric-fight-model/train.py reads as it is.

Requests (the /aethric-log prefix is optional, so a reverse-proxy location can pass it or not):
    POST /aethric-log/upload  body (text/plain, no CORS preflight) JSON:
        {"v": 1, "key": "<phone key>", "hero": {"uuid": ..., "name": ...}, "rows": [...]}
        or "rows_gz": base64(gzip(JSON rows)) instead of "rows".
        -> {"ok": true, "saved": n, "dupes": m, "last": <latest fight time (ms)>}
    GET  /aethric-log/status  -> {"ok": true}

Security: meant for the home network only. Each phone sends a random key it made itself; the
receiver keeps only its SHA-256. A new key is accepted only while pairing is open (`pair`), and
at most MAX_DEVICES phones; rows are only ever appended (no reads, no deletes over HTTP).
"""
import argparse
import base64
import gzip
import hashlib
import json
import os
import re
import sys
import threading
import time
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from pathlib import Path

DEFAULT_DIR = Path(os.environ.get('AETHRIC_LOG_DIR', str(Path.home() / '.local/share/aethric-logs')))
MAX_BODY = 8 * 1024 * 1024      # bytes per request (500 rows gzip+base64 are ~60 KB)
MAX_ROWS = 2000                 # rows per request
MAX_DEVICES = 3
MAX_TOTAL = 2 * 1024 ** 3       # refuse uploads once the folder holds 2 GB
KEY_RE = re.compile(r'^[A-Za-z0-9_-]{16,128}$')
LOCK = threading.Lock()


def _read_json(path, default):
    try:
        return json.loads(Path(path).read_text())
    except (OSError, ValueError):
        return default


def _write_json(path, value):
    tmp = Path(str(path) + '.tmp')
    tmp.write_text(json.dumps(value, indent=1, sort_keys=True))
    os.replace(tmp, path)


def open_pairing(root, minutes):
    Path(root).mkdir(parents=True, exist_ok=True)
    _write_json(Path(root) / 'pairing.json', {'until': time.time() + minutes * 60})


def close_pairing(root):
    try:
        (Path(root) / 'pairing.json').unlink()
    except FileNotFoundError:
        pass


def pairing_open(root):
    return float(_read_json(Path(root) / 'pairing.json', {}).get('until') or 0) > time.time()


def row_key(r):
    """A fight's identity within one hero's file: (start time, Battle Log id). The id alone is not
    enough: every browser profile or phone numbers its fights from 1, so a hero moved to another
    device (the player's mage onto the test bed) repeats ids the file already holds. The time alone
    is not enough either: rewards claimed together share one time ('World Raid Complete' #1-#7).
    A resent row keeps both, so it is still stored once."""
    try:
        ts = float(r.get('ts'))
    except (TypeError, ValueError):
        return None
    rid = r.get('id')
    try:
        rid = float(rid) if rid is not None else None
    except (TypeError, ValueError):
        rid = str(rid)
    return (ts, rid)


def hero_folder(hero, digest):
    hero = hero if isinstance(hero, dict) else {}
    name = re.sub(r'[^A-Za-z0-9_-]', '_', str(hero.get('name') or ''))[:40].strip('_')
    uuid = re.sub(r'[^A-Za-z0-9]', '', str(hero.get('uuid') or ''))[:8]
    if name and uuid:
        return name + '-' + uuid
    return 'phone-' + digest[:8]


class Store:
    """Appends rows per hero folder, skipping rows already stored (by row_key: time + id)."""

    def __init__(self, root):
        self.root = Path(root)
        self.root.mkdir(parents=True, exist_ok=True)
        self.seen = {}

    def _seen(self, folder):
        if folder not in self.seen:
            keys = set()
            p = self.root / folder / 'rows.jsonl'
            if p.exists():
                with p.open() as f:
                    for line in f:
                        try:
                            k = row_key(json.loads(line))
                        except ValueError:
                            continue
                        if k is not None:
                            keys.add(k)
            self.seen[folder] = keys
        return self.seen[folder]

    def total_bytes(self):
        return sum(p.stat().st_size for p in self.root.rglob('*') if p.is_file())

    def accept_device(self, digest):
        devices = _read_json(self.root / 'devices.json', {})
        if digest in devices:
            devices[digest]['last'] = time.time()
            _write_json(self.root / 'devices.json', devices)
            return True
        if not pairing_open(self.root) or len(devices) >= MAX_DEVICES:
            return False
        devices[digest] = {'first': time.time(), 'last': time.time()}
        _write_json(self.root / 'devices.json', devices)
        return True

    def add(self, folder, hero, rows):
        seen = self._seen(folder)
        d = self.root / folder
        d.mkdir(exist_ok=True)
        saved = dupes = 0
        last = None
        with (d / 'rows.jsonl').open('a') as f:
            for r in rows:
                k = row_key(r)
                last = k[0] if last is None or k[0] > last else last
                if k in seen:
                    dupes += 1
                    continue
                seen.add(k)
                f.write(json.dumps(r, ensure_ascii=False, separators=(',', ':')) + '\n')
                saved += 1
        meta = _read_json(d / 'meta.json', {})
        meta.update({'hero': hero if isinstance(hero, dict) else {}, 'rows': len(seen), 'updated': time.time()})
        _write_json(d / 'meta.json', meta)
        return saved, dupes, last


def make_server(root=DEFAULT_DIR, host='0.0.0.0', port=8791):
    store = Store(root)

    class Handler(BaseHTTPRequestHandler):
        server_version = 'aethric-log/1'

        def log_message(self, fmt, *args):  # one line per request, no bodies or keys
            sys.stderr.write('%s %s\n' % (self.address_string(), fmt % args))

        def _send(self, status, body):
            data = json.dumps(body).encode()
            self.send_response(status)
            self.send_header('Content-Type', 'application/json')
            self.send_header('Content-Length', str(len(data)))
            self.send_header('Access-Control-Allow-Origin', '*')
            self.send_header('Cache-Control', 'no-store')
            self.end_headers()
            self.wfile.write(data)

        def _path(self):
            p = self.path.split('?', 1)[0].rstrip('/')
            return p[len('/aethric-log'):] if p.startswith('/aethric-log') else p

        def do_OPTIONS(self):
            self.send_response(204)
            self.send_header('Access-Control-Allow-Origin', '*')
            self.send_header('Access-Control-Allow-Methods', 'POST, GET, OPTIONS')
            self.send_header('Access-Control-Allow-Headers', 'Content-Type')
            self.send_header('Access-Control-Max-Age', '86400')
            self.end_headers()

        def do_GET(self):
            if self._path() == '/status':
                return self._send(200, {'ok': True})
            self._send(404, {'ok': False, 'error': 'not found'})

        def do_POST(self):
            if self._path() != '/upload':
                return self._send(404, {'ok': False, 'error': 'not found'})
            try:
                length = int(self.headers.get('Content-Length') or 0)
            except ValueError:
                length = -1
            if length <= 0 or length > MAX_BODY:
                return self._send(413 if length > MAX_BODY else 400, {'ok': False, 'error': 'bad size'})
            try:
                body = json.loads(self.rfile.read(length))
                if not isinstance(body, dict):
                    raise ValueError('not an object')
                key = str(body.get('key') or '')
                if not KEY_RE.match(key):
                    return self._send(400, {'ok': False, 'error': 'bad key'})
                if 'rows_gz' in body:
                    rows = json.loads(gzip.decompress(base64.b64decode(body['rows_gz'])))
                else:
                    rows = body.get('rows')
            except (ValueError, OSError, TypeError):
                return self._send(400, {'ok': False, 'error': 'not JSON'})
            if not isinstance(rows, list):
                return self._send(400, {'ok': False, 'error': 'no rows'})
            if len(rows) > MAX_ROWS:
                return self._send(413, {'ok': False, 'error': 'too many rows'})
            if any(not isinstance(r, dict) or row_key(r) is None for r in rows):
                return self._send(400, {'ok': False, 'error': 'rows need a ts'})
            digest = hashlib.sha256(key.encode()).hexdigest()
            with LOCK:
                if not store.accept_device(digest):
                    return self._send(403, {'ok': False, 'error': 'not paired'})
                if store.total_bytes() > MAX_TOTAL:
                    return self._send(507, {'ok': False, 'error': 'receiver full'})
                hero = body.get('hero')
                saved, dupes, last = store.add(hero_folder(hero, digest), hero, rows)
            self._send(200, {'ok': True, 'saved': saved, 'dupes': dupes, 'last': last})

    return ThreadingHTTPServer((host, port), Handler)


def main():
    ap = argparse.ArgumentParser(description=__doc__.split('\n')[0])
    sub = ap.add_subparsers(dest='cmd', required=True)
    s = sub.add_parser('serve')
    s.add_argument('--host', default='0.0.0.0')
    s.add_argument('--port', type=int, default=8791)
    p = sub.add_parser('pair')
    p.add_argument('minutes', nargs='?', type=float, default=60)
    sub.add_parser('status')
    args = ap.parse_args()
    root = DEFAULT_DIR
    if args.cmd == 'serve':
        httpd = make_server(root, args.host, args.port)
        sys.stderr.write('aethric-log: %s on %s:%d\n' % (root, args.host, args.port))
        httpd.serve_forever()
    elif args.cmd == 'pair':
        open_pairing(root, args.minutes)
        print('pairing open for %g minutes (%d of %d phones paired)' % (args.minutes, len(_read_json(root / 'devices.json', {})), MAX_DEVICES))
    else:
        devices = _read_json(root / 'devices.json', {})
        print('phones paired: %d of %d; pairing %s' % (len(devices), MAX_DEVICES, 'open' if pairing_open(root) else 'closed'))
        for d in sorted(root.iterdir()) if root.exists() else []:
            meta = _read_json(d / 'meta.json', None) if d.is_dir() else None
            if meta:
                print('  %s: %d rows, updated %s' % (d.name, meta.get('rows', 0), time.strftime('%Y-%m-%d %H:%M', time.localtime(meta.get('updated', 0)))))


if __name__ == '__main__':
    main()
