"""Move immutable, normalized drawing data out of two existing UI hot paths."""
from pathlib import Path

OWNED=('Review181$Heart','Nicoad190$AdIcon')
P='Landroid/graphics/Path;'
BR='Landroid/graphics/Paint;'

def once(s,needle,repl):
    if s.count(needle)!=1: raise ValueError('unexpected draw baseline: '+needle[:80])
    return s.replace(needle,repl,1)

def newfield(name,typ):
    return '.field private final '+name+':'+typ+'\n'
def fieldop(op,reg,owner,name,typ):
    return f'    {op}-object {reg}, p0, Le/e/a/{owner};->{name}:{typ}\n'
def slice_between(s,a,b):
    i=s.index(a);return s[i:s.index(b,i)]

def heart(s):
    owner=OWNED[0]
    start='    new-instance v0, '+BR
    finish='    invoke-virtual {p1, v1, v0}, Landroid/graphics/Canvas;->drawPath'
    shape=slice_between(s,start,finish)
    # Exactly the original paint, style branches, width, path commands and coordinates.
    assert shape.count('->cubicTo(')==4 and shape.count('->close()V')==1
    s=once(s,shape,fieldop('iget','v0',owner,'ink265',BR)+fieldop('iget','v1',owner,'shape265',P)+'\n')
    s=once(s,'.registers 3\n','.registers 12\n')
    s=once(s,'# instance fields\n','# instance fields\n'+newfield('ink265',BR)+newfield('shape265',P))
    dst='    iput-boolean p2, p0, Le/e/a/'+owner+';->fill:Z\n'
    return once(s,dst,dst+'\n'+shape+fieldop('iput','v0',owner,'ink265',BR)+fieldop('iput','v1',owner,'shape265',P))

def ad(s):
    owner=OWNED[1]
    start='    new-instance v1, '+P
    first=slice_between(s,start,'    iget-object v4, p0,')
    s=once(s,first,fieldop('iget','v1',owner,'mouth265',P)+'\n')
    second=slice_between(s,start,'    iget-object v0, p0,')
    s=once(s,second,fieldop('iget','v1',owner,'handle265',P)+'\n')
    assert first.count('->lineTo(')==second.count('->lineTo(')==3
    s=once(s,'# instance fields\n','# instance fields\n'+newfield('mouth265',P)+newfield('handle265',P))
    # First path leaves v2=18 and v3=9; the second also uses v0=16 from the old Canvas scale code.
    pre=first+fieldop('iput','v1',owner,'mouth265',P)+'    const/high16 v0, 0x41800000\n\n'+second+fieldop('iput','v1',owner,'handle265',P)
    s=once(s,'.registers 3\n','.registers 7\n')
    return once(s,'    :cond_31\n    return-void','    :cond_31\n'+pre+'    return-void')

def change(root):
    for name,fn in zip(OWNED,(heart,ad)):
        f=Path(root)/(name+'.smali');f.write_text(fn(f.read_text()))
