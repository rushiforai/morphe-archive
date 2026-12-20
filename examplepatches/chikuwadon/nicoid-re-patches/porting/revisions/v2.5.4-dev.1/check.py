"""Check disassembled MPP helpers or the corresponding applied APK classes."""
from pathlib import Path
import re
import sys

root = Path(sys.argv[1]) / 'e/e/a'


def method(owner, name):
    text = (root / (owner + '.smali')).read_text()
    return re.search(r'(?ms)^\.method [^\n]*?\b' + name + r'\(.*?^\.end method$', text)[0]


def ordered(body, *tokens):
    pos = 0
    for token in tokens:
        pos = body.index(token, pos) + len(token)


player = 'Media3VideoPlayer'
ordered(method(player, 'release'), '->released:Z', '->removeListener(', '->release()V',
        '->releaseSurface(', '->surface:', '->renderedOutput:', '->completedFrameSurface:',
        '->handoffOutput:', '->listeners:')
ordered(method(player + '$3', 'onRenderedFirstFrame'), '->access$4(', 'if-nez p3,',
        '->access$9(', '->access$11(', 'if-ne p2, p1,', '->access$12(')

service = 'NicoliveService'
ordered(method(service, 'open'), '->serial:I', '->incoming:', 'monitor-enter', '->clear()',
        '->commentWake:', '->removeCallbacks(', 'const/4 v1, 0x0', '->wakePosted:', 'monitor-exit',
        '->start()V')
ordered(method(service, 'stopPlayback'), '->removeCallbacksAndMessages(', '->scheduled:',
        '->clear()V', '->release()V')
tick = method(service + '$2', 'run')
ordered(tick, '->serial:I', '->notifyObservers()', '->stopped:Z', 'if-nez v1,',
        '->serial:I', 'if-eq v1, v13,', 'return-void', '->postDelayed(')
# Follow the two actual branch targets after a synchronous observer callback.
guard = tick.split('->notifyObservers()V')[1]
stop = re.search(r'if-nez v1, (:\w+)', guard)[1]
resume = re.search(r'if-eq v1, v13, (:\w+)', guard)[1]
for stopped in (True, False):
    for changed in (True, False):
        path = guard.split('\n    ' + (stop if stopped else resume) + '\n')[1] if stopped or not changed else guard
        assert (path.index('return-void') < path.index('->postDelayed(')) == (stopped or changed)

ordered(method('NicoliveCommentsView', 'onDraw'), '->onDraw(', '->items:', '->isEmpty()Z',
        'if-nez v1,', '->commentPlaying()', '->commentEpoch()', '->postInvalidateOnAnimation()')
matrix = method('NicolivePlayerFrame', 'transform')
ordered(matrix, '->getWidth()', '->getHeight()', '->resizeMatrix254:', 'if-nez v3,',
        'new-instance v3, Landroid/graphics/Matrix;', '->resizeMatrix254:', '->setScale(',
        '->setScale(', '->setTransform(')
cache = method('ImageDiskCache', 'file')
assert 'StringBuilder' not in cache
ordered(cache, '"SHA-256"', '"UTF-8"', '"0123456789abcdef"', 'mul-int/lit8 v1, v1, 0x2',
        'add-int/lit8 v1, v1, 0x4', 'new-array v1, v1, [C', '".img"', 'array-length v5, v1',
        'sub-int/2addr v5, v4', '->getChars(II[CI)V', 'Ljava/lang/String;-><init>([C)V',
        'Ljava/io/File;-><init>(')
print('PASS playback, live session, draw, resize and cache DEX contracts')
