"""Eliminate repeated Android Paint JNI calls within one video comment pass."""
from hashlib import sha256
from itertools import product

ENTRY = 'Le/e/a/ScrollingTimeline267$Entry;'
PAINT = 'Landroid/graphics/Paint;'
SIG = 'drawEntry(Le/e/a/ScrollingComments267$State;Landroid/graphics/Canvas;' + ENTRY + 'FIZ'
OWNER = 'Le/e/a/ScrollingComments267;'


def once(text, anchor, replacement):
    if text.count(anchor) != 1:
        raise ValueError('Unexpected frame instruction ' + anchor)
    return text.replace(anchor, replacement)


def apply(root):
    path = root / 'helpers.mpe.src/e/e/a/ScrollingComments267.smali'
    text = path.read_text()
    if sha256(text.encode()).hexdigest() != 'fa5de8ebf64cf10bd21c329c5cfc4d5f981332ce608feb482f8ec2a2fd1847f3':
        raise ValueError('Unexpected video comment baseline')
    # v14 is dead after the shadow mode selection. Keep the last rendered entry
    # exclusively on this stack frame. Interleaved channels and clipped entries
    # never become the previous Paint state.
    anchor = '    const/4 v6, 0x0\n\n    :goto_3ab'
    result = once(text, anchor, '    const/4 v14, 0x0\n' + anchor)
    left = f'''    invoke-virtual {{v10, v15}}, {ENTRY}->left(F)F

    move-result v11'''
    channel = f'''    iget-object v9, v10, {ENTRY}->channel:Ljava/lang/Object;

    if-ne v9, v2, :cond_3d0'''
    result = once(result, left + '\n\n    .line 215\n' + channel,
                  channel + '\n\n    .line 215\n' + left)
    call = '    invoke-static/range {v8 .. v13}, ' + OWNER + '->' + SIG + ')V'
    result = once(result, call, '    invoke-static/range {v8 .. v14}, ' + OWNER + '->' +
                  SIG + ENTRY + ')V\n    move-object v14, v10')
    method = '.method private static ' + SIG
    result = once(result, method + ')V\n    .registers 14',
                  method + ENTRY + ')V\n    .registers 15')
    # p6 is the previous entry. p4 (opacity) and p5 (outline) are invariant
    # over the loop. Always set alpha again after changing color.
    start = result.index('    .line 390\n', result.index(method))
    end = result.index('    .line 395\n', start)
    result = result[:start] + f'''    iget-object v5, p0, Le/e/a/ScrollingComments267$State;->outline:{PAINT}
    iget v7, p2, {ENTRY}->size:F
    if-eqz p6, :set_size
    iget v1, p6, {ENTRY}->size:F
    cmpl-float v1, v7, v1
    if-eqz v1, :color
    :set_size
    invoke-virtual {{v6, v7}}, {PAINT}->setTextSize(F)V
    if-eqz p5, :color
    invoke-virtual {{v5, v7}}, {PAINT}->setTextSize(F)V
    :color
    iget v1, p2, {ENTRY}->color:I
    if-eqz p6, :set_color
    iget v2, p6, {ENTRY}->color:I
    if-eq v1, v2, :cond_1a
    :set_color
    invoke-virtual {{v6, v1}}, {PAINT}->setColor(I)V
    invoke-virtual {{v6, p4}}, {PAINT}->setAlpha(I)V

''' + result[end:]
    result = once(result, '    :cond_1a\n    iget v7, p2, ' + ENTRY + '->size:F',
                  '    :cond_1a')
    if text[text.index('    .line 396\n'):] != result[result.index('    .line 396\n'):]:
        raise ValueError('Drawing loop changed')
    path.write_text(result)


def test():
    # All pairs of style dimensions, hidden and unrelated entries, crossed
    # with both outline modes and several distinct frame-wide alpha values.
    options = [(0, False, 12, 1), (1, True, 24, 2)] + [
        (0, True, size, color) for size, color in product((12, 24), (0xFFFFFFFF, 0x40123456))]
    cases = 0
    for stroke, opacity, entries in product((False, True), (0, 100, 255), product(options, repeat=5)):
        size = color = alpha = outline = None
        actual = []
        for i, (channel, visible, s, c) in enumerate(entries):
            if channel or not visible:
                continue
            if size != s:
                size = s
                if stroke:
                    outline = s
            if color != c:
                color = c
                alpha = opacity
            actual.append((i, size, color, alpha, outline))
        expected = [(i, s, c, opacity, s if stroke else None)
                    for i, (channel, visible, s, c) in enumerate(entries) if not channel and visible]
        if actual != expected:
            raise AssertionError(entries)
        cases += 1
    print('Video Paint state model passed:', cases)


if __name__ == '__main__':
    test()
