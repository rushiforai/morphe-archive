#!/usr/bin/env python3
"""Apply a narrow edit to published/tested dev.1's existing UiDialogs descriptor."""
from pathlib import Path
import re,sys
base,out=map(Path,sys.argv[1:])
src=base/'helpers/e/e/a/UiDialogs.smali'
dest=out/'helpers/e/e/a/UiDialogs.smali'
s=src.read_text()
def once(s,a,b):
    assert s.count(a)==1,a
    return s.replace(a,b)
def modify(s,name,fn):
    r=rf'(?ms)^\.method [^\n]* {name}\(.*?^\.end method$'
    m=list(re.finditer(r,s));assert len(m)==1,name
    q=m[0];return s[:q.start()]+fn(q[0])+s[q.end():]

def source(m):
    start=m.index('    invoke-virtual {p1}, Landroid/view/View;->getPaddingLeft()I')
    finish=m.index('    :cond_0\n',start)
    return m[:start]+'''    # Strength-zero is explicitly face only, including when invoked from stale bindings.
    const/4 v0, 0x3

    aget v0, p7, v0

    if-lez v0, :cond_1

    invoke-static {p1, p2, p3, p4, p5}, Le/e/a/UiDialogs;->glassOverlap258(Landroid/view/View;IIII)Z

    move-result v0

    if-eqz v0, :cond_1

    invoke-static/range {p0 .. p8}, Le/e/a/UiDialogs;->glassModal258(Landroid/content/Context;Landroid/view/View;IIIII[ILandroid/graphics/Rect;)Landroid/graphics/drawable/Drawable;

    move-result-object v0

    return-object v0

'''+m[finish:]
s=modify(s,'glassBackdrop257',source)

args9='Landroid/content/Context;Landroid/view/View;IIIII[ILandroid/graphics/Rect;'
orig=f'glassBackdrop27({args9}Z)Landroid/graphics/drawable/Drawable;'
new=f'glassCompose258({args9}ZZ)Landroid/graphics/drawable/Drawable;'
def sampler(m):
    t=once(once(m,orig,new),'.registers 30','.registers 31')
    t=once(t,'''    invoke-static {v4, v6}, Le/e/a/UiDialogs;->glassRadius23(FI)I

    move-result v4

    const/4 v6, 0x1''','''    if-eqz p10, :regular_radius258

    invoke-static {v4, v6}, Le/e/a/UiDialogs;->glassModalRadius258(FI)I

    move-result v4

    goto :radius_done258

    :regular_radius258
    invoke-static {v4, v6}, Le/e/a/UiDialogs;->glassRadius23(FI)I

    move-result v4

    :radius_done258
    const/4 v6, 0x1''')
    t=once(t,'''    move-object/from16 v12, p1

    invoke-virtual {v12, v9}, Landroid/view/View;->draw(Landroid/graphics/Canvas;)V''','''    move-object/from16 v12, p1

    if-eqz p10, :draw_source258

    invoke-static {v9, v12}, Le/e/a/UiDialogs;->glassClip258(Landroid/graphics/Canvas;Landroid/view/View;)Z

    move-result v14

    if-eqz v14, :draw_done258

    :draw_source258
    invoke-virtual {v12, v9}, Landroid/view/View;->draw(Landroid/graphics/Canvas;)V

    :draw_done258''')
    t=once(t,'''    move-object/from16 v4, p2

    aget v11, p7, v5''','''    move-object/from16 v4, p2

    # A partially blurred modal must not restore sharp copies of the same text/lines.
    if-nez p10, :cond_1

    aget v11, p7, v5''')
    a='\n'.join(f'    move{"-object" if i in (0,1,7,8) else ""} v{i}, p{i}' for i in range(10))
    return f'''.method private static {orig}
    .registers 21

{a}

    const/4 v10, 0x0

    invoke-static/range {{v0 .. v10}}, Le/e/a/UiDialogs;->{new}

    move-result-object v0

    return-object v0
.end method

'''+t
s=modify(s,'glassBackdrop27',sampler)
a='\n'.join(f'    move{"-object" if i in (0,1,7,8) else ""} v{i}, p{i}' for i in range(9))
s+=f'''

.method private static glassModal258({args9})Landroid/graphics/drawable/Drawable;
    .registers 20

{a}

    const/4 v9, 0x0

    const/4 v10, 0x1

    invoke-static/range {{v0 .. v10}}, Le/e/a/UiDialogs;->{new}

    move-result-object v0

    return-object v0
.end method

# Intersect in parent-local coordinates; a small child overhang isn't a reason to lose blur.
.method private static glassOverlap258(Landroid/view/View;IIII)Z
    .registers 10

    if-lez p3, :none258

    if-lez p4, :none258

    invoke-virtual {{p0}}, Landroid/view/View;->getPaddingLeft()I

    move-result v0

    invoke-virtual {{p0}}, Landroid/view/View;->getPaddingTop()I

    move-result v1

    invoke-virtual {{p0}}, Landroid/view/View;->getWidth()I

    move-result v2

    invoke-virtual {{p0}}, Landroid/view/View;->getPaddingRight()I

    move-result v4

    sub-int/2addr v2, v4

    invoke-virtual {{p0}}, Landroid/view/View;->getHeight()I

    move-result v3

    invoke-virtual {{p0}}, Landroid/view/View;->getPaddingBottom()I

    move-result v4

    sub-int/2addr v3, v4

    if-ge v0, v2, :none258

    if-ge v1, v3, :none258

    if-ge p1, v2, :none258

    if-ge p2, v3, :none258

    sub-int/2addr v0, p3

    sub-int/2addr v1, p4

    if-le p1, v0, :none258

    if-le p2, v1, :none258

    const/4 v0, 0x1

    return v0

    :none258
    const/4 v0, 0x0

    return v0
.end method

# The Canvas is already translated/scaled to parent coordinates. No custom tint leaks
# outside the child; outside the intersection, the existing opaque theme-filled sample is kept.
.method private static glassClip258(Landroid/graphics/Canvas;Landroid/view/View;)Z
    .registers 7

    invoke-virtual {{p1}}, Landroid/view/View;->getPaddingLeft()I

    move-result v0

    invoke-virtual {{p1}}, Landroid/view/View;->getPaddingTop()I

    move-result v1

    invoke-virtual {{p1}}, Landroid/view/View;->getWidth()I

    move-result v2

    invoke-virtual {{p1}}, Landroid/view/View;->getPaddingRight()I

    move-result v4

    sub-int/2addr v2, v4

    invoke-virtual {{p1}}, Landroid/view/View;->getHeight()I

    move-result v3

    invoke-virtual {{p1}}, Landroid/view/View;->getPaddingBottom()I

    move-result v4

    sub-int/2addr v3, v4

    invoke-virtual {{p0, v0, v1, v2, v3}}, Landroid/graphics/Canvas;->clipRect(IIII)Z

    move-result v0

    return v0
.end method

# Quadratic radius preserves gentle strengths; don't blend the original sharp sample back.
.method private static glassModalRadius258(FI)I
    .registers 3

    const/16 v0, 0x64

    invoke-static {{v0, p1}}, Ljava/lang/Math;->min(II)I

    move-result p1

    const/4 v0, 0x0

    invoke-static {{v0, p1}}, Ljava/lang/Math;->max(II)I

    move-result p1

    int-to-float p1, p1

    const v0, 0x3c23d70a

    mul-float p1, p1, v0

    mul-float p0, p0, p1

    mul-float p0, p0, p1

    invoke-static {{p0}}, Ljava/lang/Math;->round(F)I

    move-result p0

    return p0
.end method
'''
# Only the two fresh wrappers move high parameter registers to contiguous call arguments.
for name in ('glassBackdrop27','glassModal258'):
    s=modify(s,name,lambda m: re.sub(r'(?m)^(    move(?:-object)?) (v\d+), (p\d+)$',r'\1/from16 \2, \3',m))
dest.parent.mkdir(parents=True,exist_ok=True)
dest.write_text(s)
