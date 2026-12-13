from pathlib import Path
import tempfile
import sys
import unittest

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import login_security


class LoginSecurityWiringTest(unittest.TestCase):
    def setUp(self):
        self.temp = tempfile.TemporaryDirectory()
        self.root = Path(self.temp.name)
        self.target = self.root / 'helpers.mpe.src/com/sauzask/nicoid/ModernLoginActivity.smali'
        self.target.parent.mkdir(parents=True)

    def tearDown(self):
        self.temp.cleanup()

    def test_replaces_existing_hardening_before_navigation(self):
        self.target.write_text('''.method protected onCreate(Landroid/os/Bundle;)V
    .registers 6
    invoke-static {v0}, Le/e/a/LoginWeb240;->harden(Landroid/webkit/WebView;)V
    invoke-virtual {v0, v1}, Landroid/webkit/WebView;->loadUrl(Ljava/lang/String;)V
.end method
''')
        login_security.apply(self.root)
        text = self.target.read_text()
        self.assertEqual(text.count(login_security.POLICY), 1)
        self.assertNotIn('LoginWeb240;->harden(', text)
        self.assertLess(text.index(login_security.POLICY), text.index('->loadUrl('))
        with self.assertRaisesRegex(ValueError, 'already applied'):
            login_security.apply(self.root)

    def test_rejects_hardening_after_navigation(self):
        self.target.write_text('''.method protected onCreate(Landroid/os/Bundle;)V
    invoke-virtual {v0, v1}, Landroid/webkit/WebView;->loadUrl(Ljava/lang/String;)V
    invoke-static {v0}, Le/e/a/LoginWeb240;->harden(Landroid/webkit/WebView;)V
.end method
''')
        with self.assertRaisesRegex(ValueError, 'policy order'):
            login_security.apply(self.root)

    def test_extends_exact_audited_class_inventory_once(self):
        source = '  "Le/e/a/SettingsValueStyle246;",\n'
        changed = login_security.allow_audited_classes(source)
        self.assertEqual(changed.count('Le/e/a/WebViewSecurityPolicy;'), 1)
        with self.assertRaisesRegex(ValueError, 'already audited'):
            login_security.allow_audited_classes(changed)


if __name__ == '__main__':
    unittest.main()
