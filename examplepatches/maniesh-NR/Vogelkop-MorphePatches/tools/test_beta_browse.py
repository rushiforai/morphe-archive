import http.client
from http.server import ThreadingHTTPServer
import threading
import unittest
from unittest.mock import Mock

from beta_browse import BETA, Page, check_installed, foreground


class BrowseTest(unittest.TestCase):
    def test_reject_incompatible_device_and_wrong_version(self):
        for abi, abi32, info in [('x86_64', 'x86,armeabi-v7a', ''),
                                 ('arm64-v8a', '', ''),
                                 ('arm64-v8a', 'armeabi-v7a', 'versionCode=1910506306')]:
            with self.assertRaises(RuntimeError):
                check_installed(Mock(side_effect=[abi, abi32, '30', info]))

    def test_foreground_requires_same_process_and_package(self):
        resumed = 'mResumedActivity: ActivityRecord{ ' + BETA + '/.MainActivity }'
        foreground(Mock(side_effect=['42', resumed]), '42')
        for pid, window in [('41', resumed), ('42', 'mResumedActivity: other/.Tab')]:
            with self.assertRaises(RuntimeError):
                foreground(Mock(side_effect=[pid, window]), '42')

    def test_old_page_or_plain_request_cannot_complete_restart(self):
        with ThreadingHTTPServer(('127.0.0.1', 0), Page) as server:
            server.challenge = 'second', threading.Event()
            thread = threading.Thread(target=server.serve_forever, args=(0.02,))
            thread.start()
            try:
                for path, expected in [('/second', 200), ('/rendered/first', 404),
                                       ('/rendered/second', 204)]:
                    client = http.client.HTTPConnection(*server.server_address, timeout=3)
                    try:
                        client.request('GET', path)
                        reply = client.getresponse()
                        self.assertEqual(reply.status, expected)
                        reply.read()
                        self.assertEqual(server.challenge[1].is_set(), expected == 204)
                    finally:
                        client.close()
            finally:
                server.shutdown()
                thread.join()
