"""Extend the verified overlay without exposing login exceptions in Logcat."""
from pathlib import Path
import sys

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / 'v2.4.6-dev.1'))
from build_candidate import build
from draw import once


def apply(root):
    path = root / 'helpers.mpe.src/com/sauzask/nicoid/ModernLoginActivity.smali'
    text = path.read_text()
    for level, operation in [('w', 'Login cookie import failed'), ('e', 'Login WebView creation failed')]:
        original = f'''    const-string v2, "{operation}"

    invoke-static {{v1, v2, v0}}, Landroid/util/Log;->{level}(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I'''
        # v0 remains the caught exception. Preserve severity and existing UI recovery.
        replacement = f'''    invoke-virtual {{v0}}, Ljava/lang/Object;->getClass()Ljava/lang/Class;
    move-result-object v2
    invoke-virtual {{v2}}, Ljava/lang/Class;->getName()Ljava/lang/String;
    move-result-object v2
    const-string v1, "{operation}: "
    invoke-virtual {{v1, v2}}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;
    move-result-object v2
    const-string v1, "nicoid-modern"
    invoke-static {{v1, v2}}, Landroid/util/Log;->{level}(Ljava/lang/String;Ljava/lang/String;)I'''
        text = once(text, '    const-string v1, "nicoid-modern"\n\n' + original, replacement)
    if 'Ljava/lang/Throwable;)I' in text or '->getMessage()' in text:
        raise ValueError("Review unexpected exception logging")
    path.write_text(text)


if __name__ == '__main__':
    build(*map(Path, sys.argv[1:]), version='2.4.6-dev.2', extra=(sys.modules[__name__],))
