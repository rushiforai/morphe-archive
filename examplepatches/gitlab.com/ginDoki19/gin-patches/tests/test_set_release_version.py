import importlib.util
from pathlib import Path
import unittest

ROOT = Path(__file__).resolve().parents[1]
spec = importlib.util.spec_from_file_location('set_release_version', ROOT / 'tools' / 'set_release_version.py')
m = importlib.util.module_from_spec(spec)
spec.loader.exec_module(m)


class SetReleaseVersionTests(unittest.TestCase):
    def test_preserves_other_values(self):
        source = 'org.gradle.parallel = true\nversion = 0.1.1\nother = example\n'
        self.assertEqual(m.replace_version(source, '0.1.2'),
                         'org.gradle.parallel = true\nversion = 0.1.2\nother = example\n')

    def test_preserves_crlf_and_comment(self):
        self.assertEqual(m.replace_version('version = 0.1.1 # comment\r\nother=x\r\n', '0.1.2'),
                         'version = 0.1.2 # comment\r\nother=x\r\n')

    def test_same_and_older_rejected(self):
        for target in ('0.1.0', '0.1.1'):
            with self.assertRaisesRegex(ValueError, 'newer'): m.replace_version('version=0.1.1\n', target)

    def test_duplicate_or_absent_rejected(self):
        for text in ('other=x\n', 'version=0.1.1\nversion=0.1.1\n'):
            with self.assertRaisesRegex(ValueError, 'exactly one'): m.replace_version(text, '0.1.2')

    def test_invalid_versions_rejected(self):
        for target in ('0.1.2-dev.1', '00.1.2', '1.2', 'v0.1.2'):
            with self.assertRaisesRegex(ValueError, 'stable'): m.replace_version('version=0.1.1\n', target)

    def test_invalid_current_rejected(self):
        with self.assertRaisesRegex(ValueError, 'stable'): m.replace_version('version=0.1.1-dev.1\n', '0.1.2')

    def test_commented_property_ignored(self):
        text = '# version=1.0.0\nversion = 0.1.1\n'
        self.assertEqual(m.replace_version(text, '0.1.2'), '# version=1.0.0\nversion = 0.1.2\n')


if __name__ == '__main__': unittest.main()
