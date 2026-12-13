"""Verify the applied 6.49 APK against the previously tested dev.2."""
from pathlib import Path
import re
import sys
from jumbo import PROMOTIONS

sys.path.insert(0, str(Path(__file__).resolve().parent.parent/'v2.4.6-dev.1'))
import audit


def normalized(raw):
    # Replace offset labels with their declaration index within each method.
    # Preserve every branch target, register, literal, try range and case.
    methods = raw.split('\n.method ')
    for i in range(1, len(methods)):
        labels = re.findall(r'^ +(:[a-z_]+_[0-9a-f]+)$', methods[i], re.M)
        ids = {label: ':'+str(n) for n,label in enumerate(labels)}
        methods[i] = re.sub(r'(?<!\S):[a-z_]+_[0-9a-f]+\b|(?<=\{):[a-z_]+_[0-9a-f]+\b',
                            lambda m: ids[m.group()], methods[i])
    return '\n.method '.join(methods)


def verify(previous, candidate):
    manifest = (previous/'AndroidManifest.xml').read_bytes()
    assert manifest == (candidate/'AndroidManifest.xml').read_bytes() and audit.verify(manifest)
    old, new = map(audit.inventory, (previous, candidate))
    assert old.keys()==new.keys() and len(new)==18228
    names = """NicoliveService NicoliveService$2 NicoliveService$5 NicoliveCommentsView
        LandscapeDivider ScrollingComments267 ThemeChoice ThemeChoice$1 ShortImages
        NicoliveBrowser CommentRate221 ModernShorts PatchVersion237""".split()
    changed = {k for k in old if old[k]!=new[k]}
    assert changed == set(PROMOTIONS) | {'e/e/a/'+name+'.smali' for name in names}, changed

    def read(folder, key):
        path, = folder.glob('*.dex.src/'+key)
        return path.read_text()

    for key, literals in PROMOTIONS.items():
        raw = read(previous,key)
        for literal in literals:
            assert literal in raw
            raw = raw.replace(literal,literal.replace('const-string ', 'const-string/jumbo ',1),1)
        assert normalized(raw)==normalized(read(candidate,key)), key

    def current(name):
        return read(candidate,'e/e/a/'+name+'.smali')

    for name, token in [('ThemeChoice','->registerComponentCallbacks('),
                        ('ThemeChoice$1','->onTrimMemory('),
                        ('NicoliveService$5','->requestCommentWake()V'),
                        ('NicoliveService$2','->historyDirty:Z'),
                        ('LandscapeDivider','->cancelResized246()V'),
                        ('AmbientLight$Glow','LandscapeDivider;->ambientBase('),
                        ('r','LandscapeDivider;->commentLine('),
                        ('ScrollingComments267','FIZLe/e/a/ScrollingTimeline267$Entry;)V')]:
        assert token in current(name), name
    assert current('ThemeChoice$1').count('->evictAll()V')==2
    assert current('AmbientLight$Layer').count('LandscapeDivider;->split(')==3
    assert 'if-lez p1,' in current('CommentRate221').split(' viewHint(')[1].split('.end method')[0]
    for name in ('NicoliveCommentsView','ScrollingComments267','LandscapeDivider'):
        for token in ('->drawText(', '->drawLive(', '->postInvalidateOnAnimation(',
                      '->postOnAnimation(', '->setLayoutParams(', '->requestLayout('):
            assert current(name).count(token)==read(previous,'e/e/a/'+name+'.smali').count(token)
    print('PASS: manifest, class set, incremental delta, jumbo, playback and UI wiring')


if __name__=='__main__':
    verify(*map(Path,sys.argv[1:]))
