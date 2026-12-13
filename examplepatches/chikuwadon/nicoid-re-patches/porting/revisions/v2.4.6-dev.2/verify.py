"""Check both the cumulative contract and the exact changes since dev.1."""
from pathlib import Path
import sys
sys.path.insert(0, str(Path(__file__).resolve().parent.parent / 'v2.4.6-dev.1'))
import audit


def verify(base, previous, candidate):
    login = 'com/sauzask/nicoid/ModernLoginActivity.smali'
    audit.verify_apks(base, candidate, extra={login})
    old = audit.inventory(previous)
    new = audit.inventory(candidate)
    if old.keys()!=new.keys() or {k for k in old if new[k]!=old[k]} != {
            login,'e/e/a/ModernShorts.smali','e/e/a/PatchVersion237.smali'}:
        raise ValueError('Unexpected incremental delta')

    def code(key):
        path, = candidate.glob('*.dex.src/' + key)
        return path.read_text()
    text = code(login)
    for level in ('w','e'):
        if f'Landroid/util/Log;->{level}(Ljava/lang/String;Ljava/lang/String;)I' not in text:
            raise ValueError('Login log severity changed')
    if any(marker in text for marker in ('Ljava/lang/Throwable;)I','->getMessage()', '->printStackTrace(')):
        raise ValueError('Raw login exception')
    callback = code('e/e/a/ThemeChoice$1.smali').split(' onActivityResumed(')[1].split('.end method')[0]
    if ('ThemeChoice;->access$1(' not in callback or 'ThemeChoice$Refresh;-><init>' not in callback
            or 'Activity;->recreate()V' not in code('e/e/a/ThemeChoice$Refresh.smali')):
        raise ValueError('Theme refresh wiring')
    print('PASS: login, theme callbacks and dev.1 delta')


if __name__ == '__main__':
    verify(*map(Path, sys.argv[1:]))
