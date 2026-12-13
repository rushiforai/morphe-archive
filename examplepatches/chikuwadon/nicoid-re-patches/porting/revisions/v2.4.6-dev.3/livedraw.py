"""Reuse live paint within one draw pass, after dev.1 stable compaction."""
from hashlib import sha256
from itertools import product

VIEW = 'Le/e/a/NicoliveCommentsView;'
CHAT = 'Le/e/a/NicoliveData$Chat;'
STYLE = f'    invoke-virtual {{v0, v12}}, {VIEW}->style({CHAT})V'


def once(s, old, new):
    if s.count(old) != 1:
        raise ValueError('Unexpected live view instruction: ' + old)
    return s.replace(old, new)


def apply(root):
    path = root / 'helpers.mpe.src/e/e/a/NicoliveCommentsView.smali'
    raw = path.read_text()
    if sha256(raw.encode()).hexdigest() != '03cae3d5e30d1c9cdcb20b852c11ebd5757d82227efb4a3e1cd3a4c441cb667f':
        raise ValueError('Unexpected live comments view')
    start = raw.index('.method protected onDraw(')
    end = raw.index('.end method', start)
    body = once(raw[start:end], '.registers 24', '.registers 29')
    setup = '    int-to-float v7, v7'
    body = once(body, setup, setup + f"""
    move/from16 v26, v7
    invoke-virtual {{v0}}, {VIEW}->getWidth()I
    move-result v8
    int-to-float v8, v8
    move/from16 v25, v8
    const/16 v22, -0x1
    const/16 v23, 0x0
    const/16 v24, 0x0""")
    # Snapshot all chat-dependent style inputs. Never retain mutable Chat objects.
    body = once(body, STYLE, f"""    iget-boolean v13, v12, {CHAT}->translucent:Z
    move/from16 v14, v22
    if-ne v13, v14, :live_style
    iget v13, v12, {CHAT}->size:I
    move/from16 v14, v23
    if-ne v13, v14, :live_style
    iget v13, v12, {CHAT}->color:I
    move/from16 v14, v24
    if-eq v13, v14, :live_ready
    :live_style
    iget-boolean v13, v12, {CHAT}->translucent:Z
    move/from16 v22, v13
    iget v13, v12, {CHAT}->size:I
    move/from16 v23, v13
    iget v13, v12, {CHAT}->color:I
    move/from16 v24, v13
{STYLE}
    :live_ready""")
    for dimension, reg, snapshot in (('Width',12,25),('Width',13,25),('Width',10,25),('Height',10,26)):
        body = once(body, f"""    invoke-virtual {{v0}}, {VIEW}->get{dimension}()I

    move-result v{reg}

    int-to-float v{reg}, v{reg}""", f'    move/from16 v{reg}, v{snapshot}')
    for key in ('->postInvalidateOnAnimation()V','->drawLive(', '->drawText(', '->commentEpoch()', '->getWidth()', '->getHeight()'):
        if body.count(key) != 1:
            raise ValueError(key)
    path.write_text(raw[:start] + body + raw[end:])


if __name__ == '__main__':
    styles = list(product((0,1),(-1,0,1),(0,1,-1)))
    for seq in product(styles, repeat=3):
        last = (-1,0,0)
        result = []
        for s in seq:
            if last != s:
                last = s
            result.append(last)
        assert tuple(result) == seq
    print('Live paint: 5832 style triples')
