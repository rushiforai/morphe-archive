from pathlib import Path
import sys
import unittest

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import webview_security


class NicoadSecurityWiringTest(unittest.TestCase):
    def test_shared_policy_and_api21_guard(self):
        method = '''.method static open(Landroid/content/Context;Ljava/lang/String;)V
    .registers 18
    new-instance v8, Landroid/webkit/WebView;
    invoke-virtual {v8}, Landroid/webkit/WebView;->getSettings()Landroid/webkit/WebSettings;
    move-result-object v9
    invoke-virtual {v9, v3}, Landroid/webkit/WebSettings;->setJavaScriptEnabled(Z)V
    invoke-virtual {v9, v3}, Landroid/webkit/WebSettings;->setDomStorageEnabled(Z)V
    invoke-virtual {v9, v5}, Landroid/webkit/WebSettings;->setAllowFileAccess(Z)V
    invoke-virtual {v9, v5}, Landroid/webkit/WebSettings;->setAllowContentAccess(Z)V
    invoke-virtual {v9, v3}, Landroid/webkit/WebSettings;->setMixedContentMode(I)V
    sget v12, Landroid/os/Build$VERSION;->SDK_INT:I
    const/16 v13, 0x1a
    if-lt v12, v13, :cond_safe
    invoke-virtual {v9, v3}, Landroid/webkit/WebSettings;->setSafeBrowsingEnabled(Z)V
    :cond_safe
.end method
'''
        result = webview_security.patch_nicoad(method)
        self.assertEqual(result.count(webview_security.POLICY), 1)
        self.assertLess(result.index(webview_security.POLICY), result.index('->setJavaScriptEnabled('))
        self.assertLess(result.index('const/16 v13, 0x15'), result.index(webview_security.MIXED_CALL))
        self.assertIn('if-lt v12, v13, :nicoid_webview_api21_skip', result)
        self.assertIn('\n    :nicoid_webview_api21_skip\n', result)
        self.assertIn('const/16 v13, 0x1a', result)
        with self.assertRaisesRegex(ValueError, 'already applied'):
            webview_security.patch_nicoad(result)

    def test_rejects_missing_sdk_scratch_registers(self):
        method = '''.method static open(Landroid/content/Context;Ljava/lang/String;)V
    invoke-virtual {v8}, Landroid/webkit/WebView;->getSettings()Landroid/webkit/WebSettings;
    move-result-object v9
    invoke-virtual {v9, v3}, Landroid/webkit/WebSettings;->setMixedContentMode(I)V
    invoke-virtual {v9, v3}, Landroid/webkit/WebSettings;->setSafeBrowsingEnabled(Z)V
.end method
'''
        with self.assertRaisesRegex(ValueError, 'API-26 scratch registers'):
            webview_security.patch_nicoad(method)


if __name__ == '__main__':
    unittest.main()
