"""Read published Jellyfin 12 skip times on demand on a private network."""
import argparse
from collections import defaultdict
from contextlib import closing
import hmac
from http.server import BaseHTTPRequestHandler, HTTPServer
from ipaddress import IPv4Address, IPv4Network
import json
from pathlib import Path
import re
import sqlite3

if __package__:
    from .jellyfin_times import normalize_segments
else:
    from jellyfin_times import normalize_segments


# Jellyfin.Database.Implementations.Enums.MediaSegmentType
TYPES = {1: "Commercial", 2: "Preview", 3: "Recap", 4: "Outro", 5: "Intro"}
ORIGIN = "https://web.stremio.com"
NETWORKS = tuple(map(IPv4Network, ("127.0.0.0/8", "10.0.0.0/8", "172.16.0.0/12", "192.168.0.0/16")))
EPISODE = "MediaBrowser.Controller.Entities.TV.Episode"
MOVIE = "MediaBrowser.Controller.Entities.Movies.Movie"


def mac(key, text):
    return hmac.digest(key, text.encode(), "sha256").hex()


def read_library(database, key):
    """Read one consistent snapshot, including committed changes in the WAL."""
    result = defaultdict(list)
    with closing(sqlite3.connect(database.as_uri() + "?mode=ro", uri=True, timeout=0.5)) as db:
        db.execute("PRAGMA query_only = ON")
        db.execute("BEGIN")
        markers = defaultdict(list)
        for item, kind, start, end in db.execute("SELECT ItemId, Type, StartTicks, EndTicks FROM MediaSegments"):
            if kind in TYPES and isinstance(start, int) and isinstance(end, int):
                markers[item].append(dict(Type=TYPES[kind], StartTicks=start, EndTicks=end))
        rows = db.execute("""
            SELECT b.Id, b.Type, b.ParentIndexNumber, b.IndexNumber, b.RunTimeTicks,
                   p.ProviderId, p.ProviderValue
            FROM BaseItems b JOIN BaseItemProviders p
              ON p.ItemId = CASE WHEN b.Type = ? THEN b.SeriesId ELSE b.Id END
            WHERE b.Type IN (?, ?) AND b.IsVirtualItem = 0 AND b.RunTimeTicks > 0
              AND p.ProviderId IN ('Imdb', 'Tmdb')
        """, (EPISODE, EPISODE, MOVIE))
        for item, kind, season, episode, ticks, provider, value in rows:
            if item not in markers or not value:
                continue
            if not re.fullmatch(r"tt[0-9]+" if provider == "Imdb" else r"[0-9]+", value):
                continue
            video = value if provider == "Imdb" else "tmdb:" + value
            if kind == EPISODE:
                if season is None or episode is None:
                    continue
                video += f":{season}:{episode}"
            runtime = ticks / 1e7
            segments = normalize_segments(markers[item], runtime)
            if segments:
                result[mac(key, "id:" + video)].append(dict(duration=runtime, segments=segments))
    return result


class Bridge(HTTPServer):
    def __init__(self, address, database, key, clients):
        self.database = database.resolve()
        self.key = key
        self.clients = set(clients)
        self.stamp = None
        super().__init__(address, Handler)

    def verify_request(self, request, client_address):
        request.settimeout(3)
        return client_address[0] in self.clients

    def lookup(self, token):
        # Refresh only when the database or its write-ahead log changes.
        def version(path):
            try:
                stat = path.stat()
                return stat.st_ino, stat.st_size, stat.st_mtime_ns
            except FileNotFoundError:
                return None
        stamp = version(self.database), version(Path(str(self.database) + "-wal"))
        if not stamp[0]:
            raise FileNotFoundError
        if self.stamp != stamp:
            self.index = read_library(self.database, self.key)
            self.stamp = stamp
        return self.index.get(token, [])


class Handler(BaseHTTPRequestHandler):
    def log_message(self, *args):
        pass  # Do not log per-video lookup paths.

    def end_headers(self):
        self.send_header("Cache-Control", "no-store")
        self.send_header("Access-Control-Allow-Origin", ORIGIN)
        self.send_header("X-Content-Type-Options", "nosniff")
        super().end_headers()

    def do_OPTIONS(self):
        if self.headers.get("Origin") != ORIGIN:
            return self.send_error(403)
        self.send_response(204)
        self.send_header("Access-Control-Allow-Methods", "GET")
        self.send_header("Access-Control-Allow-Private-Network", "true")
        self.end_headers()

    def do_GET(self):
        if self.headers.get("Origin") not in (None, ORIGIN):
            return self.send_error(403)
        match = re.fullmatch(r"/v1/([a-f0-9]{64})/([a-f0-9]{32})", self.path)
        if not match:
            return self.send_error(404)
        token, nonce = match.groups()
        try:
            rows = self.server.lookup(token)
        except (sqlite3.Error, OSError, ValueError):
            return self.send_error(503, "Timing data unavailable")
        payload = json.dumps(rows, separators=(",", ":"), allow_nan=False)
        proof = mac(self.server.key, f"reply:{token}:{nonce}:{payload}")
        body = json.dumps(dict(payload=payload, proof=proof)).encode()
        if len(body) > 65536:
            return self.send_error(413)
        self.send_response(200)
        self.send_header("Content-Type", "application/json")
        self.send_header("Content-Length", str(len(body)))
        self.end_headers()
        self.wfile.write(body)


def private_address(value):
    ip = IPv4Address(value)
    if not any(ip in net for net in NETWORKS):
        raise argparse.ArgumentTypeError("Use a private or loopback IPv4 address.")
    return str(ip)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("database", type=Path, help="Path to Jellyfin 12's SQLite jellyfin.db")
    parser.add_argument("--key-file", type=Path, required=True, help="File with a random 64-character hex pairing code")
    parser.add_argument("--bind", type=private_address, default="127.0.0.1")
    parser.add_argument("--port", type=int, default=8796)
    parser.add_argument("--allow", type=private_address, action="append", default=[], help="Allowed client IPv4. Repeat for other clients.")
    args = parser.parse_args()
    if not 1 <= args.port <= 65535 or (not IPv4Address(args.bind).is_loopback and not args.allow):
        parser.error("Choose a valid port and specify --allow for LAN access.")
    try:
        key = args.key_file.read_bytes().strip()
        if not re.fullmatch(rb"[a-f0-9]{64}", key):
            parser.error("The pairing code must be 64 lowercase hex characters.")
        with Bridge((args.bind, args.port), args.database, key, ["127.0.0.1", *args.allow]) as server:
            server.serve_forever()
    except OSError as e:
        parser.error(str(e))


if __name__ == "__main__":
    main()
