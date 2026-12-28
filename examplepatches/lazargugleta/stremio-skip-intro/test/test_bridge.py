from argparse import ArgumentTypeError
from http.client import HTTPConnection
import json
from pathlib import Path
from socket import socket
import sqlite3
from tempfile import TemporaryDirectory
from threading import Thread
import unittest

from tools.jellyfin_bridge import Bridge, EPISODE, MOVIE, ORIGIN, mac, private_address


class BridgeTests(unittest.TestCase):
    def setUp(self):
        temp = TemporaryDirectory()
        self.addCleanup(temp.cleanup)
        self.path = Path(temp.name) / "jellyfin.db"
        self.db = sqlite3.connect(self.path)
        self.addCleanup(self.db.close)
        self.db.executescript("""
            PRAGMA journal_mode=WAL;
            CREATE TABLE BaseItems (Id TEXT, Type TEXT, ParentIndexNumber INT, IndexNumber INT,
                                     RunTimeTicks INT, SeriesId TEXT, IsVirtualItem INT);
            CREATE TABLE BaseItemProviders (ItemId TEXT, ProviderId TEXT, ProviderValue TEXT);
            CREATE TABLE MediaSegments (ItemId TEXT, Type INT, StartTicks INT, EndTicks INT);
            INSERT INTO BaseItemProviders VALUES ('private-show','Imdb','tt12345'),
                ('private-show','Tmdb','789'), ('private-movie','Imdb','tt999');
            INSERT INTO MediaSegments VALUES ('private-ep',5,10000000,200000000),
                ('private-ep',3,0,20000000), ('private-ep',0,0,500000000),
                ('private-movie',4,800000000,1200000000);
        """)
        self.db.executemany("INSERT INTO BaseItems VALUES (?,?,?,?,?,?,0)", [
            ("private-ep", EPISODE, 2, 3, 1000000000, "private-show"),
            ("private-movie", MOVIE, None, None, 1000000000, None),
        ])
        self.db.commit()
        self.key = b"a" * 64
        self.server = Bridge(("127.0.0.1", 0), self.path, self.key, ["127.0.0.1"])
        self.addCleanup(self.server.server_close)

    def test_only_committed_changes_are_visible(self):
        token = mac(self.key, "id:tt12345:2:3")
        self.assertEqual(self.server.lookup(token), [dict(duration=100, segments=[dict(type="intro", start=1, end=20)])])
        self.assertEqual(self.server.lookup(mac(self.key, "id:tmdb:789:2:3")), self.server.lookup(token))
        self.assertEqual(self.server.lookup(mac(self.key, "id:tt12345:2:4")), [])
        self.db.execute("UPDATE MediaSegments SET EndTicks = 250000000 WHERE Type = 5")
        self.assertEqual(self.server.lookup(token)[0]["segments"][0]["end"], 20)
        self.db.commit()
        self.assertEqual(self.server.lookup(token)[0]["segments"][0]["end"], 25)
        self.db.execute("DELETE FROM MediaSegments")
        self.db.commit()
        self.assertEqual(self.server.lookup(token), [])

    def test_http_response_is_bound_to_request_and_contains_only_the_cut(self):
        thread = Thread(target=self.server.serve_forever, args=(0.01,), daemon=True)
        thread.start()
        self.addCleanup(self.server.shutdown)
        client = HTTPConnection(*self.server.server_address, timeout=3)
        self.addCleanup(client.close)
        token = mac(self.key, "id:tt999")
        nonce = "b" * 32
        path = f"/v1/{token}/{nonce}"
        client.request("OPTIONS", path, headers={"Origin": ORIGIN, "Access-Control-Request-Private-Network": "true"})
        preflight = client.getresponse()
        self.assertEqual(preflight.status, 204)
        self.assertEqual(preflight.getheader("Access-Control-Allow-Private-Network"), "true")
        preflight.read()
        client.request("GET", path, headers={"Origin": ORIGIN})
        response = client.getresponse()
        self.assertEqual(response.status, 200)
        self.assertEqual(response.getheader("Cache-Control"), "no-store")
        self.assertEqual(response.getheader("Access-Control-Allow-Origin"), ORIGIN)
        obj = json.load(response)
        self.assertEqual(json.loads(obj["payload"]), [dict(duration=100, segments=[dict(type="outro", start=80, end=100)])])
        self.assertEqual(obj["proof"], mac(self.key, f"reply:{token}:{nonce}:" + obj["payload"]))
        self.assertNotIn("private-", str(obj))
        self.assertNotIn("tt999", str(obj))
        for url, origin, status in [(path, "https://other.example", 403), ("/", ORIGIN, 404), ("/v1/tt999", ORIGIN, 404)]:
            client.request("GET", url, headers={"Origin": origin})
            response = client.getresponse()
            self.assertEqual(response.status, status)
            response.read()

    def test_only_configured_clients_can_reach_the_bridge(self):
        with socket() as request:
            self.assertFalse(self.server.verify_request(request, ("192.168.1.30", 1111)))
            self.assertTrue(self.server.verify_request(request, ("127.0.0.1", 2222)))

    def test_missing_database_is_never_created_and_public_addresses_are_refused(self):
        self.server.database = self.path.with_name("missing.db")
        with self.assertRaises(FileNotFoundError):
            self.server.lookup("a" * 64)
        self.assertFalse(self.server.database.exists())
        for value in ["0.0.0.0", "198.51.100.1", "169.254.169.254"]:
            with self.assertRaises(ArgumentTypeError):
                private_address(value)
        self.assertEqual(private_address("192.168.1.20"), "192.168.1.20")
