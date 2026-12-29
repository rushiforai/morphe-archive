import json
from pathlib import Path
import unittest

ROOT = Path(__file__).resolve().parents[1]


class Way2NewsCatalogTests(unittest.TestCase):
    def test_patch_cards_and_independent_option_defaults(self):
        catalog = json.loads((ROOT / 'patches-list.json').read_text(encoding='utf-8'))
        entries = [p for p in catalog['patches'] if any(
            c['packageName'] == 'sun.way2sms.hyd.com'
            for c in (p['compatiblePackages'] or [])
        )]
        cards = {p['name']: p for p in entries}
        self.assertEqual(len(entries), 3)
        self.assertEqual(set(cards), {
            'Clean the feed', 'Copy news text', 'Suppress third-party feed ad requests'
        })
        self.assertTrue(all(p['default'] for p in entries))
        options = cards['Clean the feed']['options']
        self.assertEqual([o['key'] for o in options], [
            'hideFeedLogo', 'hideVideoLogo', 'hideImageCardLogo',
            'stopScreenshotSharePrompt', 'hideShareBranding',
        ])
        self.assertTrue(all(o['default'] is True for o in options))
        self.assertEqual(cards['Copy news text']['options'], [])
        self.assertEqual(len(cards['Suppress third-party feed ad requests']['options']), 3)
        for p in entries:
            target = p['compatiblePackages'][0]['targets'][0]
            self.assertEqual(target['version'], '9.7')
            self.assertEqual(set(target['versionCodes'].values()), {415})

    def test_copy_scope_is_described_in_source_and_readme(self):
        source = (ROOT / 'patches/src/main/kotlin/app/template/patches/way2news/Way2NewsCopyTextPatch.kt').read_text(encoding='utf-8')
        readme = (ROOT / 'README.md').read_text(encoding='utf-8')
        self.assertIn('name = "Copy news text"', source)
        self.assertIn('#### Copy news text', readme)
        self.assertIn('normal news card', readme)
        self.assertIn('text embedded in images are not covered', readme)


if __name__ == '__main__':
    unittest.main()
