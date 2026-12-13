"""Compare entire disassembled APKs, not only the overlay inputs."""
from collections import Counter
from hashlib import sha256
from pathlib import Path
import sys
import re

sys.path.insert(0, str(Path(__file__).resolve().parents[2] / 'tests'))
from VerifyManifest import elements, verify

CHANGES = set("""
AccountLists AccountRemoval227 BulkVideoActions215 CacheComments CacheHls
ChannelVideoMetadata ContentFilterId193 CrashDiagnostics CreatorPage DetailData
FilterEditor110 FilterUi110 HlsBlankSegmentPolicy HlsFullSegmentPolicy ModernShorts
MylistFollow190 Nicoad190 NicoliveCommentsView NicoliveNg NicoliveService PatchVersion237
PopupNetwork212 ScrollingTimeline267 SearchBounds110 SearchSnapshot110 SeriesMetadata215
SnapshotOwners110 TabFolderNav214 VideoCountRules VideoDetails WatchLater245
""".split())
SIGNALS = ('->setAllowUniversalAccessFromFileURLs(', '->setAllowFileAccessFromFileURLs(',
           '->setHostnameVerifier(', '->setSSLSocketFactory(', '->addJavascriptInterface(',
           '->getStringExtra(', '->printStackTrace()', '->getCookie(', '->setCookie(',
           '->requestPermissions(', '->openFileOutput(', '->newFixedThreadPool(',
           '->postDelayed(', '->onDraw(', '->asciiDigits(', '->warnType(',
           'Ljava/lang/String;->matches(', 'Ljava/lang/Thread;->start(')


def inventory(root):
    files = {}
    counts = Counter()
    for path in root.glob('*.dex.src/**/*.smali'):
        raw = path.read_text()
        key = path.relative_to(root).as_posix().split('/', 1)[1]
        if key in files:
            raise ValueError(key)
        files[key] = sha256(raw.encode()).digest()
        counts['methods'] += raw.count('\n.method ')
        for signal in SIGNALS:
            counts[signal] += raw.count(signal)
    print(len(files), dict(counts))
    return files


def verify_apks(base, candidate, *, extra=frozenset()):
    manifest = (base/'AndroidManifest.xml').read_bytes()
    if manifest != (candidate/'AndroidManifest.xml').read_bytes() or not verify(manifest):
        raise ValueError('Manifest changed')
    print(Counter(t for t, _ in elements(manifest)))
    old, new = inventory(base), inventory(candidate)
    if old.keys()!=new.keys() or len(old)!=18228:
        raise ValueError('Unexpected class inventory')
    changed = {p for p in old if old[p]!=new[p]}
    if changed != {f'e/e/a/{name}.smali' for name in CHANGES} | extra:
        raise ValueError(changed)
    def read(name):
        key = name if '/' in name else 'e/e/a/' + name
        path, = candidate.glob('*.dex.src/' + key + '.smali')
        return path.read_text()
    cache = read('CacheHls')
    if not re.search(r'move-object v0, p0\s+invoke-static \{v0\}, Le/e/a/CacheSupport;->failed\(Ljava/lang/Throwable;\)V\s+invoke-static \{v0\}, Le/e/a/CrashDiagnostics;->printStackTrace', cache):
        raise ValueError('Cache failure handoff')
    diag = read('CrashDiagnostics').split('.method static trace(')[1].split('.end method')[0]
    if '->getMessage(' in diag or '->getStackTrace(' not in diag:
        raise ValueError('Unexpected exception policy')
    if sum(read(name).count('->asciiDigits(') for name in CHANGES)!=27:
        raise ValueError('Digit guards')
    for name, token in [('Nicoad190','->setAllowUniversalAccessFromFileURLs('),
                        ('HlsBlankSegmentPolicy','->indexOf(I)I'),
                        ('HlsFullSegmentPolicy','->contains('),
                        ('LandscapeDivider','->postOnAnimation('),
                        ('AmbientLight$Glow','LandscapeDivider;->ambientBase('),
                        ('r','LandscapeDivider;->commentLine('),
                        ('com/sauzask/nicoid/NicoidVideoFragment','LandscapeDivider;->install(Landroid/view/View;II)V')]:
        if token not in read(name):
            raise ValueError(name)
    if read('AmbientLight$Layer').count('LandscapeDivider;->split(')!=3:
        raise ValueError('v2.4.5 ambient wiring')
    print('PASS: full class set, expected changes, manifest, cache, WebView and divider wiring')


if __name__ == '__main__':
    verify_apks(*map(Path,sys.argv[1:]))
