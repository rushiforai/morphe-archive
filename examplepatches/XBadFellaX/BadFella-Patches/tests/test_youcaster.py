"""Check YouCaster catalog contract."""
import json
from pathlib import Path
import unittest


class YouCasterTests(unittest.TestCase):
    def test_catalog_lists_youcaster_unlock_pro(self):
        root = Path(__file__).resolve().parents[1]
        catalog = json.loads((root / 'patches-list.json').read_text())
        patches = [p for p in catalog['patches'] if any(
            c['packageName'] == 'com.plusw.youcaster' for c in p['compatiblePackages'])]
        self.assertEqual(len(patches), 1)
        patch = patches[0]
        self.assertEqual(patch['name'], 'YouCaster unlock Pro')
        self.assertTrue(patch['default'])
        self.assertEqual(patch['compatiblePackages'][0]['apkFileType'], 'XAPK')


if __name__ == '__main__':
    unittest.main()
