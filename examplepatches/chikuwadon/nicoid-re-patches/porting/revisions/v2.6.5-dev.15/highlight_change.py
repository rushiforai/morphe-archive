"""Minimal Smali deltas against actual dev14 effective helper owner types."""
from pathlib import Path
import re,sys
OWNED=("PressFeedback","PlayerPanel310","MorphCommand264")
def unique(txt,sig):
    found=list(re.finditer(r"^\.method (?:[^\n]* )?"+re.escape(sig)+r"\n[\s\S]*?^\.end method$",txt,re.M))
    assert len(found)==1,(sig,len(found))
    return found[0]
def once(s,old,new):
    assert s.count(old)==1,(old,s.count(old));return s.replace(old,new)
def change(txt,sig,ed):
    m=unique(txt,sig)
    return txt[:m.start()]+ed(m[0])+txt[m.end():]
def apply(tree,tls_tree=None):
    base=Path(tree);p=base if (base/'PressFeedback.smali').is_file() else base/'e/e/a'
    tls=Path(tls_tree) if tls_tree is not None else p
    if not (tls/'PlayerPanel310.smali').is_file():tls=tls/'e/e/a'
    f=p/'PressFeedback.smali';t=f.read_text()
    # Shared color policy is identical; permit same-package reuse by the new owners.
    t=once(t,'.method private static neutral(Landroid/content/Context;)I','.method static neutral(Landroid/content/Context;)I')
    f.write_text(t)
    f=tls/'PlayerPanel310.smali';t=f.read_text()
    t=change(t,'face(Landroid/content/Context;IIZ)Landroid/graphics/drawable/Drawable;',lambda body:once(body,'Le/e/a/UiDialogs;->accent(Landroid/content/Context;)I','Le/e/a/PressFeedback;->neutral(Landroid/content/Context;)I'))
    def feedback(body):
        assert "PlayerPanel310;->face(Landroid/content/Context;IIZ)Landroid/graphics/drawable/Drawable;" in body
        assert "View;->setForeground(" in body and "View;->setBackground(" in body
        return """.method static feedback(Landroid/view/View;)V
    .locals 1
    const/16 v0, 0x8
    invoke-static {p0, v0}, Le/e/a/NeutralHighlight265;->player(Landroid/view/View;I)V
    return-void
.end method"""
    t=change(t,'feedback(Landroid/view/View;)V',feedback)
    f.write_text(t)
    f=p/'MorphCommand264.smali';t=f.read_text()
    def ctor(body):
        new=once(body,'<init>(Landroid/content/Context;II)V\n    .registers 6','<init>(Landroid/content/Context;IIZ)V\n    .registers 7')
        a='    invoke-static {p2}, Le/e/a/PlaylistVisualD2;->ink(I)I'
        new=once(new,a,'''    if-eqz p4, :highlight265_default

    invoke-static {p1}, Le/e/a/PressFeedback;->neutral(Landroid/content/Context;)I
    move-result v0
    const/high16 p2, -0x1000000
    or-int/2addr v0, p2
    iput v0, p0, Le/e/a/MorphCommand264;->ink:I
    iput v0, p0, Le/e/a/MorphCommand264;->accent:I
    goto :highlight265_done

    :highlight265_default
'''+a)
        a='    iget p2, p0, Le/e/a/MorphCommand264;->ink:I'
        new=once(new,a,'    :highlight265_done\n'+a)
        return '''.method constructor <init>(Landroid/content/Context;II)V
    .locals 1
    const/4 v0, 0x0
    invoke-direct {p0, p1, p2, p3, v0}, Le/e/a/MorphCommand264;-><init>(Landroid/content/Context;IIZ)V
    return-void
.end method

'''+new
    t=change(t,'<init>(Landroid/content/Context;II)V',ctor);f.write_text(t)
    return [x+'.smali' for x in OWNED]
if __name__=='__main__':print(', '.join(apply(*sys.argv[1:])))
