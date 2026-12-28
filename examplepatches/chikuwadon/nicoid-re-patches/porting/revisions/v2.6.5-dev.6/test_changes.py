"""Verify unchanged behavior and new ownership/shape on emitted helper code."""
from pathlib import Path
import re, sys

def body(s,name):
    m=re.search(r'(?ms)^\.method [^\n]*'+re.escape(name)+r'\n(.*?)^\.end method$',s)
    assert m,name
    return m.group(1)

def geometry(s):
    # Extract ordered path commands and literal operands, independent of labels.
    return [l.strip() for l in s.splitlines() if l.strip().startswith('const/high16') or 'Landroid/graphics/Path;->' in l and not any(x in l for x in ('reset()','<init>()'))]

def verify(root):
    read=lambda name:(root/(name+'.smali')).read_text()
    g=read('PageGlass257')
    b=body(g,'band(Landroid/view/View;Landroid/graphics/Canvas;Landroid/graphics/RectF;FI)V')
    t=body(g,'staticTree(Landroid/view/View;Landroid/graphics/Canvas;I[I)V')
    for s,field,typ,owner in ((b,'probeRect','RectF','PageGlass257$Band'),(t,'drawRect','Rect','PageGlass257$Frame')):
        assert f'->{field}:Landroid/graphics/{typ};' in s
        assert f'Landroid/graphics/{typ};->set(' in s
        assert f'new-instance v7, Landroid/graphics/{typ};' not in s
        assert f'new-instance v10, Landroid/graphics/{typ};' not in s
        o=read(owner)
        assert '.field final '+field+':Landroid/graphics/'+typ+';' in o
        assert body(o,'<init>()V').count('->'+field+':')==1
    assert '->matchesRoot(' in b and '->matchesRoot(' in t
    glyph=read('PlaylistMenu262$Glyph')
    init=body(glyph,'initFolderPath()V')
    assert geometry(init)==[
        'const/high16 v2, 0x40400000    # 3.0f',
        'const/high16 v3, 0x40c00000    # 6.0f',
        'invoke-virtual {v1, v2, v3}, Landroid/graphics/Path;->moveTo(FF)V',
        'const/high16 v4, 0x41100000    # 9.0f',
        'invoke-virtual {v1, v4, v3}, Landroid/graphics/Path;->lineTo(FF)V',
        'const/high16 v3, 0x41300000    # 11.0f',
        'const/high16 v4, 0x41000000    # 8.0f',
        'invoke-virtual {v1, v3, v4}, Landroid/graphics/Path;->lineTo(FF)V',
        'const/high16 v3, 0x41a80000    # 21.0f',
        'invoke-virtual {v1, v3, v4}, Landroid/graphics/Path;->lineTo(FF)V',
        'const/high16 v4, 0x41980000    # 19.0f',
        'invoke-virtual {v1, v3, v4}, Landroid/graphics/Path;->lineTo(FF)V',
        'invoke-virtual {v1, v2, v4}, Landroid/graphics/Path;->lineTo(FF)V',
        'invoke-virtual {v1}, Landroid/graphics/Path;->close()V']
    draw=body(glyph,'draw(Landroid/graphics/Canvas;)V')
    assert all(x not in draw for x in ('->reset()','->moveTo(','->lineTo(','->close()'))
    assert '->drawPath(' in draw and '->scale(' in draw
    assert '->initFolderPath()V' in body(glyph,'<init>(Landroid/content/Context;ZI)V')
    menu=read('PlaylistMenu262')
    show=body(menu,'show(Le/e/a/LocalPlaylists$Page;Landroid/view/View;)V')
    assert '->menuSurface(Landroid/content/Context;IZZ)' in show
    assert '->setMinHeight(I)V' in show and '->setOnClickListener(' in show
    # Interpret just the emitted radius ordering, exercising both rows/densities.
    shape=body(menu,'menuSurface(Landroid/content/Context;IZZ)Landroid/graphics/drawable/Drawable;')
    assert '->surface(' in shape and '->setCornerRadii([F)V' in shape
    ops=shape[shape.index('    if-eqz p3,'):shape.index('    move-result-object p0')]
    for outer,inner in ((20,8),(40,16),(60,24)):
        for folder in (0,1):
            r={'v0':outer,'v4':inner}
            for ln in ops.splitlines():
                ln=ln.strip()
                if ln.startswith('if-eqz'): skip=not folder
                elif ln==':top_row': skip=False
                elif skip: continue
                elif ln.startswith('move '):
                    _,dst,src=ln.replace(',','').split();r[dst]=r[src]
                elif ln.startswith('filled-new-array'):
                    assert [r[f'v{i}'] for i in range(8)]==([outer]*4+[inner]*4 if not folder else [inner]*4+[outer]*4)
    print('PASS: reusable owner rectangles, identical cached folder geometry, ordered grouped corners, unchanged menu interaction anchors')

if __name__=='__main__':verify(Path(sys.argv[1]))
