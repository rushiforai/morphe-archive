"""The public source contains only its supported app modules."""
import json
from pathlib import Path
import unittest

class PublicScopeTests(unittest.TestCase):
    def test_public_modules_and_catalog(self):
        root = Path(__file__).resolve().parents[1]
        modules = root / 'patches/src/main/kotlin/app/badfella/patches'
        self.assertEqual({p.name for p in modules.iterdir() if p.is_dir()},
                         {'tickbase', 'ticktick', 'emby', 'remoteatv', 'wanderlog', 'linkedin',
                          'util', 'revolution', 'ultimea', 'tvbrowser', 'brams', 'wisprflow'})
        catalog = json.loads((root / 'patches-list.json').read_text())
        self.assertEqual({c['packageName'] for p in catalog['patches'] for c in p['compatiblePackages']},
                         {'app.tickbase.mobile', 'com.ticktick.task', 'com.mb.android', 'tech.simha.androidtvremote',
                          'com.wanderlog.android', 'com.linkedin.android',
                          'torrent.search.revolutionv2',
                          'com.dynanic.ultimea', 'com.internet.tvbrowser',
                          'com.adrienmaciel.bramskeyboard', 'com.wispr.flowapp'})
