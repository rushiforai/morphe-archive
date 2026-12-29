"""Add only read-only evidence to the verified parent diagnostic class."""
from pathlib import Path
import re
import hashlib

CLASS = 'e/e/a/WebTls265.smali'
HELPER = 'Le/e/a/WebTlsDevice267;'
# Pin the affected method bodies, not incidental class-level line information.
# See report.md for the verified parent member SHA-256.
BASE = {
    'certificate': '3ebf38490ae5058546e7d53d74b4550ce4207dbf2f41ef264bc90a18e2f3d566',
    'details': '36fe3bda9334150f60c9d645eca2b4a8f7c6d7527f31ab8cca0fadf88d58ac57',
}


def normal(body):
    return re.sub(r'(?m)^\s*\.line \d+\n', '', body).strip()


def digest(body):
    return hashlib.sha256(normal(body).encode('utf-8')).hexdigest()


def get_method(text, method):
    rx = re.compile(r'(?ms)^\.method [^\n]*\b'+re.escape(method)+r'\([^\n]*\n.*?^\.end method')
    found = list(rx.finditer(text))
    if len(found) != 1:
        raise ValueError('Unexpected diagnostic method '+method)
    return found[0].group()


def edit(text, name, old, new):
    body = get_method(text, name)
    if digest(body) != BASE[name] or body.count(old) != 1:
        raise ValueError('Parent TLS diagnostic changed: '+name)
    return text.replace(body, body.replace(old, new), 1)


def apply(roots):
    path = Path(roots['material'])/CLASS
    text = path.read_text(encoding='utf-8')
    # certificate() always returns a safe string. Report the clock at this
    # callback even when the leaf itself could not be extracted.
    old = '    return-object v0'
    text = edit(text, 'certificate', old,
        f'    invoke-static {{}}, {HELPER}->eventClock()Ljava/lang/String;\n'
        '    move-result-object v1\n'
        '    invoke-virtual {v0, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;\n'
        '    move-result-object v0\n'
        +old)
    # The user-requested detailed mode alone reads the two public roots; the
    # ordinary WebView callback/navigation paths do no trust-store lookup.
    old = '    :goto_3e\n    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;'
    text = edit(text, 'details', old, old+'\n'
        '    if-eqz p1, :tls267_details_done\n'
        f'    invoke-static {{}}, {HELPER}->details()Ljava/lang/String;\n'
        '    move-result-object v0\n'
        '    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;\n'
        '    :tls267_details_done')
    path.write_text(text, encoding='utf-8')
