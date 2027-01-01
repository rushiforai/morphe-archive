"""Inspect the real generated DEX. Press motion must not dispatch or replace actions."""
from pathlib import Path
import re,sys
from zipfile import ZipFile
HERE=Path(__file__).resolve().parents[1]
sys.path.insert(0,str(HERE))
import reproduce as rev

def calls(body):
    return re.findall(r'(?m)^    invoke-[^ ]+ \{[^}]*\}, (L[^\n]+)$',body)
def handlers(body):
    return [x for x in calls(body) if not any(x.startswith('Le/e/a/'+s) for s in
            ('ControlChrome270;->bindImage(', 'IconMotion265;->adopt('))]
def properties(body):
    return re.findall(r'(?m)^    (?:i|s)(?:get|put)[^\n]*, (L[^\n]+)$',body)
def check(before,after):
    expected={
        ('CatalogReorder98','enter'):(1,0),('v0','a'):(1,0),('SelectionD4','startIcon'):(1,0),('SelectionD4','action'):(0,1),
        ('SelectionD4$Header','<init>'):(1,0),('MyPageLayout298','addService'):(0,1),
        ('PlaylistCatalogD2','<init>'):(2,0),('PlaylistCatalogD2','row'):(1,0)}
    for row in rev.reviewed()['patches']:
        owner,key=row['owner'],row['member'];rel=owner[1:-1]+'.smali';short=owner.split('/')[-1][:-1]
        old=rev.base4.methods((before[key]/rel).read_text());new=rev.base4.methods((after[key]/rel).read_text())
        assert old.keys()==new.keys()
        for sig in row['methods']:
            a,b=old[sig],new[sig];method=sig.split('(')[0].split()[-1];image,compound=expected.pop((short,method))
            assert handlers(a)==handlers(b) and properties(a)==properties(b),sig
            assert b.count('Le/e/a/ControlChrome270;->bindImage(')==image
            assert b.count('Le/e/a/IconMotion265;->adopt(')==compound
            if short=='v0':assert b.index('0x7f0700c8')<b.index('->bindImage(')<b.index('Le/e/a/v0$j;-><init>')
            if short=='CatalogReorder98':
                assert b.index('ReorderMotion98;->glyph(')<b.index('->bindImage(')<b.index('Finish reordering')<b.index('PlaylistVisualD2;->grip(')
            if short=='MyPageLayout298':
                assert b.index('->setBounds(')<b.index('->adopt(')<b.index('->setCompoundDrawables(')
                assert b.count('->setCompoundDrawables(')==2 and b.count('->setCompoundDrawablesRelative(')==1
            if short=='PlaylistCatalogD2' and method=='row':
                assert b.index('Landroid/widget/ImageView;->setImageDrawable(')<b.index('Landroid/widget/ImageButton;->setImageDrawable(')<b.index('->bindImage(')
    assert not expected
    print('PASS 8 actual methods, existing dispatch/field accesses untouched, interactive glyph assignments only')
if __name__=='__main__':
    parent,candidate,cache,h,m,n=map(Path,sys.argv[1:])
    root=h.parent.parent/'before'
    check({k:root/('before-'+k) for k in ('helper','material','native')},dict(helper=h,material=m,native=n))
