import json
import os
from pathlib import Path
import subprocess
import sys
import tempfile
import unittest

ROOT = Path(__file__).resolve().parents[1]

class SourceCatalogTests(unittest.TestCase):
    def test_readme_is_reproducible_and_does_not_claim_an_unpublished_asset(self):
        with tempfile.TemporaryDirectory() as tmp:
            readme = Path(tmp) / 'README.md'
            before = (ROOT / 'README.md').read_text(encoding='utf-8')
            readme.write_text(before, encoding='utf-8')
            for console_encoding in ('cp1252', 'ascii'):
                env = os.environ.copy()
                env['PYTHONIOENCODING'] = console_encoding
                result = subprocess.run([sys.executable, str(ROOT / 'tools/generate_patches_readme.py'),
                                         'ginDoki19/gin-patches', 'source', str(ROOT / 'patches-list.json'),
                                         str(readme)], cwd=ROOT, env=env, capture_output=True,
                                        text=True, encoding='utf-8', errors='replace')
                self.assertEqual(result.returncode, 0, msg=result.stderr)
            after = readme.read_text(encoding='utf-8')
            self.assertEqual(before, after)
            self.assertIn('Source catalog', after)
            self.assertIn('https://gitlab.com/ginDoki19/gin-patches/-/releases', after)
            self.assertNotIn('github.com/ginDoki19/GinArena-patch', after)
            self.assertNotIn('add-source?github=ginDoki19/GinArena-patch', after)

    def test_catalog_version_matches_project(self):
        catalog = json.loads((ROOT / 'patches-list.json').read_text(encoding='utf-8'))
        props = (ROOT / 'gradle.properties').read_text(encoding='utf-8')
        self.assertIn('version = ' + catalog['version'], props.splitlines())
        self.assertTrue(catalog['patches'])

if __name__ == '__main__':
    unittest.main()
