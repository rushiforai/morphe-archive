"""Regression checks on baksmali output from either helpers.mpe or the applied APK."""
from pathlib import Path
import re
import sys


def method(owner, name):
    text = (Path(sys.argv[1]) / 'e/e/a' / (owner + '.smali')).read_text()
    return re.search(r'(?ms)^\.method[^\n]*? ' + re.escape(name) + r'\(.*?^\.end method$', text)[0]


def ordered(body, *tokens):
    pos = 0
    for token in tokens:
        pos = body.index(token, pos) + len(token)


def target(body, op):
    label = re.search(re.escape(op) + r' (:\w+)', body)[1]
    return body.split('\n    ' + label + '\n', 1)[1]


host = 'MultiTabs227$Host'
restore = method(host, 'lambda$3$e-e-a-MultiTabs227$Host')
ordered(restore, '->tabScroll:', 'if-ne v0, p1,', '->stripX:', '->scrollTo(', '->revealSelected(')
assert target(restore, 'if-ne v0, p1,').strip().startswith('return-void')
remove = method(host, 'removeBar')
ordered(remove, '->getWidth()', 'if-lez v1,', '->getScrollX()', '->stripX:')
assert '->stripX:' not in target(remove, 'if-lez v1,')
reveal = method(host, 'revealSelected')
ordered(reveal, '->data()', '->selected:', 'if-eqz v5,', '->getChildCount()', ':goto_0',
        '->getChildAt(', '->equals(', '->reveal(', '->reveal235(', 'goto :goto_0')
assert '->data()' not in reveal.split(':goto_0', 1)[1]

bars = method('UiDialogs', 'glassBars27')
fast = target(bars, 'goto/16')
ordered(bars, '->glassPref27(', 'if-nez v1,', 'goto/16', '->isNight(', '->choiceReadable(')
ordered(fast, '->glassBar27(', '->glassAmbientClear37(', '->glassUnderlines34(', '->glassInfoButton35(')
assert '->isNight(' not in fast and bars.count('->infoGlassButton35(') == 1
ambient = method('UiDialogs', 'glassAmbient37')
ordered(ambient, '->ambientTab37(', 'if-eqz p1,', 'array-length', '->isShown()', '->getOrientation(',
        'if-eq v3, v2,', '->setOrientation(', '->setColors(')
assert '->glassAmbientClear37(' in target(ambient, 'if-eqz p1,')
assert '->setOrientation(' not in target(ambient, 'if-eq v3, v2,')

wait = method('Media3VideoPlayer', 'awaitPopupOutput')
ordered(wait, '->released:', 'return-void', 'if-eqz p1,', '->popupReady:', '->removeCallbacks(',
        '->run()', 'iput-object p2', '->completePopupOutput(', '->postDelayed(')
assert '->removeCallbacks(' not in target(wait, 'if-eqz p1,')
frame = method('CommentFrames', 'doFrame')
ordered(frame, '->isCurrent(', '->getWindowVisibility(', '->isShown(', '->drawAndMeasure(',
        '->nextDeadline279(', 'monitor-enter', '->get(', 'if-ne p2, p0,', '->postFrameCallback(', 'monitor-exit')
assert frame.count('->isCurrent(') == 1
assert '->postFrameCallback(' not in target(frame, 'if-ne p2, p0,')
print('PASS tab restore, glass state, popup timeout ownership and frame scheduling')
