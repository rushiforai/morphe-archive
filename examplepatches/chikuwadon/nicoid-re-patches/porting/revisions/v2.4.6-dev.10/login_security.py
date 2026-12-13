"""Harden the existing login WebView without changing its cookie or JS flow."""
from pathlib import Path


POLICY = 'Le/e/a/WebViewSecurityPolicy;->apply(Landroid/webkit/WebView;)V'


def once(text, old, new):
    if text.count(old) != 1:
        raise ValueError('Expected one login WebView insertion point')
    return text.replace(old, new, 1)


def apply(root):
    path = root / 'helpers.mpe.src/com/sauzask/nicoid/ModernLoginActivity.smali'
    text = path.read_text()
    start = '.method protected onCreate(Landroid/os/Bundle;)V'
    begin = text.index(start)
    end = text.index('.end method', begin)
    method = text[begin:end]
    old = 'Le/e/a/LoginWeb240;->harden(Landroid/webkit/WebView;)V'
    if POLICY in text:
        raise ValueError('Login WebView policy already applied')
    if method.index(old) >= method.index('->loadUrl('):
        raise ValueError('Unexpected login WebView policy order')
    path.write_text(text[:begin] + once(method, old, POLICY) + text[end:])


def allow_audited_classes(raw):
    anchor = '  "Le/e/a/SettingsValueStyle246;",'
    line = '  "Le/e/a/WebViewSecurityPolicy;",\n'
    if line in raw:
        raise ValueError('WebView security policy already audited')
    return once(raw, anchor, line + anchor)


def expected_classes():
    return {Path('e/e/a/WebViewSecurityPolicy.smali')}
