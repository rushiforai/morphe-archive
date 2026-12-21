#!/usr/bin/env python3
"""Modify only the successful nested backdrop paint originating in exact dev.2."""
from pathlib import Path
import re
import sys

base, out = map(Path, sys.argv[1:])
rel = Path('helpers/e/e/a/UiDialogs.smali')
src, dest = base / rel, out / rel
s = src.read_text()
def one(s, before, after):
    assert s.count(before) == 1, before
    return s.replace(before, after)
def modify(s, name, fn):
    matches = list(re.finditer(rf'(?ms)^\.method [^\n]* {name}\(.*?^\.end method$', s))
    assert len(matches) == 1, name
    m = matches[0]
    return s[:m.start()] + fn(m[0]) + s[m.end():]

def compose(m):
    m = one(m, '''    const/16 v11, 0x18

    shl-int/lit8 v12, p6, 0x18

    invoke-virtual {v9, v12}, Landroid/graphics/Canvas;->drawColor(I)V

    .line 441''', '''    const/16 v11, 0x18

    # A nested parent sample is precomposited beneath the child tint; avoid a second black veil.
    # The system window dim remains in effect outside the child as before.
    if-nez p10, :modal_tone259

    shl-int/lit8 v12, p6, 0x18

    invoke-virtual {v9, v12}, Landroid/graphics/Canvas;->drawColor(I)V

    :modal_tone259
    .line 441''')
    return one(m, '''    invoke-static {v0, v4, v5, v7, v8}, Le/e/a/UiDialogs;->glassFace17(Landroid/content/Context;IIILandroid/graphics/Rect;)Landroid/graphics/drawable/Drawable;

    move-result-object v0

    .line 461
    :goto_2''', '''    if-eqz p10, :normal_face259

    move-object/from16 v4, p7

    invoke-static {v0, v4, v8}, Le/e/a/UiDialogs;->glassModalFace259(Landroid/content/Context;[ILandroid/graphics/Rect;)Landroid/graphics/drawable/Drawable;

    move-result-object v0

    goto :goto_2

    :normal_face259
    invoke-static {v0, v4, v5, v7, v8}, Le/e/a/UiDialogs;->glassFace17(Landroid/content/Context;IIILandroid/graphics/Rect;)Landroid/graphics/drawable/Drawable;

    move-result-object v0

    .line 461
    :goto_2''')
s = modify(s,'glassCompose258',compose)

def radius(m):
    return one(m,'''    mul-float p0, p0, p1

    mul-float p0, p0, p1

    invoke-static {p0}, Ljava/lang/Math;->round(F)I''','''    # Apply one centered blur, with more restrained radii so small background marks remain visible.
    mul-float p0, p0, p1

    const v0, 0x3dcccccd    # 0.10f

    mul-float v0, v0, p1

    const p1, 0x3e8f5c29    # 0.28f

    add-float v0, v0, p1

    mul-float p0, p0, v0

    invoke-static {p0}, Ljava/lang/Math;->round(F)I''')
s = modify(s,'glassModalRadius258',radius)
s += '''

# Adjust the successful modal sample's tint only. A face that cannot guarantee
# the same contrast contract as ordinary dialogs keeps the verified original tint.
.method private static glassModalAlpha259(IIII)I
    .registers 10

    if-lez p3, :keep_alpha259

    div-int/lit8 v0, p3, 0x2

    const/16 v1, 0x1c

    invoke-static {v0, v1}, Ljava/lang/Math;->min(II)I

    move-result v0

    sub-int v0, p2, v0

    const/16 v1, 0xa0

    invoke-static {v0, v1}, Ljava/lang/Math;->max(II)I

    move-result v0

    const/high16 v3, -0x1000000

    const/4 v4, -0x1

    :check_alpha259
    if-ge v0, p2, :keep_alpha259

    invoke-static {p0, v3, v0}, Le/e/a/UiDialogs;->choiceMix(III)I

    move-result v1

    invoke-static {p0, v4, v0}, Le/e/a/UiDialogs;->choiceMix(III)I

    move-result v2

    invoke-static {p1, v1, v2}, Le/e/a/UiDialogs;->choiceReadable(III)Z

    move-result v5

    if-nez v5, :use_alpha259

    add-int/lit8 v0, v0, 0x8

    goto :check_alpha259

    :use_alpha259
    return v0

    :keep_alpha259
    return p2
.end method

.method private static glassModalFace259(Landroid/content/Context;[ILandroid/graphics/Rect;)Landroid/graphics/drawable/Drawable;
    .registers 8

    const/4 v4, 0x0

    aget v0, p1, v4

    const/4 v4, 0x1

    aget v1, p1, v4

    const/4 v4, 0x2

    aget v2, p1, v4

    const/4 v4, 0x3

    aget v3, p1, v4

    invoke-static {p0}, Le/e/a/ThemeChoice;->isNight(Landroid/content/Context;)Z

    move-result v4

    invoke-static {v4}, Le/e/a/DialogColors;->ink(Z)I

    move-result v4

    invoke-static {v0, v4, v1, v3}, Le/e/a/UiDialogs;->glassModalAlpha259(IIII)I

    move-result v1

    invoke-static {p0, v0, v1, v2, p2}, Le/e/a/UiDialogs;->glassFace17(Landroid/content/Context;IIILandroid/graphics/Rect;)Landroid/graphics/drawable/Drawable;

    move-result-object v0

    return-object v0
.end method
'''
dest.parent.mkdir(parents=True, exist_ok=True)
dest.write_text(s)
