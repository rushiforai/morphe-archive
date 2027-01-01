"""Tests for the Battle Log receiver. Run: python3 -m unittest tools/aethric-log-server/test_server.py"""
import base64
import gzip
import json
import os
import sys
import tempfile
import threading
import time
import unittest
import urllib.error
import urllib.request
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import server  # noqa: E402

KEY = 'k' * 32
OTHER = 'o' * 32


def row(i, **extra):
    r = {'id': i, 'ts': 1798000000000 + i * 1000, 'type': 'world:monster', 'outcome': 'won', 'foes': [{'name': 'Orc'}]}
    r.update(extra)
    return r


class ReceiverTest(unittest.TestCase):
    def setUp(self):
        self.dir = tempfile.TemporaryDirectory()
        self.root = Path(self.dir.name)
        self.httpd = server.make_server(self.root, '127.0.0.1', 0)
        self.base = 'http://127.0.0.1:%d' % self.httpd.server_address[1]
        threading.Thread(target=self.httpd.serve_forever, daemon=True).start()

    def tearDown(self):
        self.httpd.shutdown()
        self.httpd.server_close()
        self.dir.cleanup()

    def post(self, body, path='/aethric-log/upload', ctype='text/plain'):
        data = body if isinstance(body, bytes) else json.dumps(body).encode()
        req = urllib.request.Request(self.base + path, data=data, method='POST', headers={'Content-Type': ctype, 'Origin': 'null'})
        try:
            with urllib.request.urlopen(req, timeout=5) as res:
                return res.status, json.loads(res.read()), res.headers
        except urllib.error.HTTPError as e:
            return e.code, json.loads(e.read() or b'{}'), e.headers

    def upload(self, rows, key=KEY, gz=False, hero=None, path='/aethric-log/upload'):
        body = {'v': 1, 'key': key, 'hero': hero or {'uuid': 'a1b2c3d4-0000', 'name': 'Mage One'}}
        if gz:
            body['rows_gz'] = base64.b64encode(gzip.compress(json.dumps(rows).encode())).decode()
        else:
            body['rows'] = rows
        return self.post(body, path)

    def stored(self, folder='Mage_One-a1b2c3d4'):
        p = self.root / folder / 'rows.jsonl'
        return [json.loads(line) for line in p.read_text().splitlines()] if p.exists() else []

    def test_unknown_phone_refused_while_pairing_is_closed(self):
        status, body, _ = self.upload([row(1)])
        self.assertEqual(status, 403)
        self.assertFalse(body['ok'])
        self.assertEqual(self.stored(), [])

    def test_paired_phone_rows_are_stored_once_per_hero(self):
        server.open_pairing(self.root, 30)
        status, body, headers = self.upload([row(1), row(2)])
        self.assertEqual((status, body['ok'], body['saved'], body['last']), (200, True, 2, row(2)['ts']))
        self.assertEqual(headers.get('Access-Control-Allow-Origin'), '*')
        status, body, _ = self.upload([row(2), row(3)], gz=True)
        self.assertEqual((body['saved'], body['dupes'], body['last']), (1, 1, row(3)['ts']))
        self.assertEqual([r['id'] for r in self.stored()], [1, 2, 3])

    def test_a_paired_phone_keeps_working_after_pairing_closes_and_restarts(self):
        server.open_pairing(self.root, 30)
        self.upload([row(1)])
        server.close_pairing(self.root)
        status, body, _ = self.upload([row(2)])
        self.assertEqual((status, body['saved']), (200, 1))
        status, body, _ = self.upload([row(1)], key=OTHER)
        self.assertEqual(status, 403)

    def test_the_key_is_never_written_in_clear(self):
        server.open_pairing(self.root, 30)
        self.upload([row(1)])
        for p in self.root.rglob('*'):
            if p.is_file():
                self.assertNotIn(KEY, p.read_text())

    def test_bad_requests(self):
        server.open_pairing(self.root, 30)
        self.assertEqual(self.post(b'not json')[0], 400)
        self.assertEqual(self.upload([row(1)], key='short')[0], 400)
        self.assertEqual(self.upload([{'id': 7}])[0], 400)  # no ts
        self.assertEqual(self.upload([row(i) for i in range(server.MAX_ROWS + 1)])[0], 413)

    def test_without_the_path_prefix_and_cors_preflight(self):
        server.open_pairing(self.root, 30)
        self.assertEqual(self.upload([row(1)], path='/upload')[0], 200)
        req = urllib.request.Request(self.base + '/aethric-log/upload', method='OPTIONS', headers={'Origin': 'null'})
        with urllib.request.urlopen(req, timeout=5) as res:
            self.assertEqual(res.status, 204)
            self.assertEqual(res.headers.get('Access-Control-Allow-Origin'), '*')
        with urllib.request.urlopen(self.base + '/aethric-log/status', timeout=5) as res:
            self.assertEqual(json.loads(res.read())['ok'], True)

    def test_at_most_three_phones_pair(self):
        server.open_pairing(self.root, 30)
        for k in ('a', 'b', 'c'):
            self.assertEqual(self.upload([row(1)], key=k * 32)[0], 200)
        self.assertEqual(self.upload([row(1)], key='d' * 32)[0], 403)

    def test_rows_without_an_id_are_deduplicated_by_time(self):
        server.open_pairing(self.root, 30)
        r = row(1)
        del r['id']
        self.upload([r])
        status, body, _ = self.upload([r])
        self.assertEqual(body['dupes'], 1)
        self.assertEqual(len(self.stored()), 1)

    def test_a_second_device_for_the_same_hero_starts_its_numbers_at_1_and_nothing_is_lost(self):
        # The hero moved from the phone (fights numbered up to 3) to a fresh browser profile, whose
        # Battle Log numbers fights from 1 again: same ids, other times. All are new fights.
        server.open_pairing(self.root, 30)
        self.upload([row(1), row(2), row(3)])
        fresh = [dict(row(i), ts=1798100000000 + i * 1000) for i in (1, 2)]
        status, body, _ = self.upload(fresh, key=OTHER)
        self.assertEqual((status, body['saved'], body['dupes']), (200, 2, 0))
        self.assertEqual(len(self.stored()), 5)
        # The same fight sent twice (a reset send marker) is still stored once.
        status, body, _ = self.upload(fresh, key=OTHER)
        self.assertEqual((body['saved'], body['dupes']), (0, 2))

    def test_rewards_claimed_together_share_a_time_and_are_all_kept(self):
        server.open_pairing(self.root, 30)
        rewards = [{'id': 10 + i, 'ts': 1798000000000, 'type': 'reward', 'title': 'World Raid Complete #%d' % i} for i in range(1, 6)]
        status, body, _ = self.upload(rewards)
        self.assertEqual((body['saved'], body['dupes']), (5, 0))
        status, body, _ = self.upload(rewards)
        self.assertEqual((body['saved'], body['dupes']), (0, 5))

    def test_rows_already_stored_are_recognised_after_a_restart(self):
        server.open_pairing(self.root, 30)
        self.upload([row(1), row(2)])
        # A new receiver process (restart) must still recognise those rows.
        self.httpd.shutdown()
        self.httpd.server_close()
        self.httpd = server.make_server(self.root, '127.0.0.1', 0)
        self.base = 'http://127.0.0.1:%d' % self.httpd.server_address[1]
        threading.Thread(target=self.httpd.serve_forever, daemon=True).start()
        status, body, _ = self.upload([row(2), row(3)])
        self.assertEqual((body['saved'], body['dupes']), (1, 1))


if __name__ == '__main__':
    unittest.main()
