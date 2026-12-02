"""The public source contains only its supported app modules."""
import json
from pathlib import Path
import unittest

class PublicScopeTests(unittest.TestCase):
    def test_public_modules_and_catalog(self):
        root = Path(__file__).resolve().parents[1]
        modules = root / 'patches/src/main/kotlin/app/badfella/patches'
        self.assertEqual({p.name for p in modules.iterdir() if p.is_dir()},
                         {'ticktick', 'emby', 'remoteatv', 'peptalk', 'wanderlog', 'linkedin',
                          'util', 'revolution', 'chatgpt', 'sciencenews', 'boldvoice', 'ultimea', 'tvbrowser', 'youcaster', 'quinn'})
        catalog = json.loads((root / 'patches-list.json').read_text())
        self.assertEqual({c['packageName'] for p in catalog['patches'] for c in p['compatiblePackages']},
                         {'com.ticktick.task', 'com.mb.android', 'tech.simha.androidtvremote',
                          'com.peptalk.app', 'com.wanderlog.android', 'com.linkedin.android',
                          'torrent.search.revolutionv2', 'com.openai.chatgpt',
                          'com.appsfornexus.dailysciencenews', 'com.wellocution.androidapp',
                          'com.dynanic.ultimea', 'com.internet.tvbrowser', 'com.plusw.youcaster', 'com.quinn.android'})
