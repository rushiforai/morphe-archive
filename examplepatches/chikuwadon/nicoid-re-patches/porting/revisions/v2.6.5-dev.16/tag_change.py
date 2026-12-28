"""Actual chip and vertical tag style entry points. No click/size methods altered."""
from pathlib import Path
import re
OWNED=('VideoTags224','PlayerTheme')
def edit(root,n,sig,fn):
    f=root/(n+'.smali');s=f.read_text();m=list(re.finditer(r'^\.method (?:[^\n]* )?'+re.escape(sig)+r'\n[\s\S]*?^\.end method$',s,re.M))
    if len(m)!=1:raise ValueError('tag method anchor '+n+' '+sig)
    q=m[0];f.write_text(s[:q.start()]+fn(q.group())+s[q.end():])
def section(s,a,b,replacement):
    if s.count(a)!=1 or s.count(b)!=1:raise ValueError('tag visual anchor drift')
    i=s.index(a);j=s.index(b,i);return s[:i]+replacement+s[j:]
def change(root):
    # Reuse the target View's original fill, 100dp pill radius and every existing
    # tint/padding/minHeight/text/layout instruction after the old background.
    def chip(s):
        return section(s,'    const/16 v2, 0x64\n\n    invoke-static {v0, v2}, Le/e/a/VideoTags224;->dp', '    sget v1, Landroid/os/Build$VERSION;->SDK_INT:I', '''    const/16 v2, 0x64
    invoke-static {p0, v1, v2}, Le/e/a/TagPress265;->create(Landroid/view/View;II)Landroid/graphics/drawable/Drawable;
    move-result-object v3
    const/4 v4, 0x0

''')
    def row(s):
        return section(s,'    new-instance v4, Landroid/graphics/drawable/RippleDrawable;', '    invoke-static {p0, v4}, Le/e/a/FlatUi191;->replaceBackground', '''    const/4 v5, 0x0
    invoke-static {p0, v3, v5}, Le/e/a/TagPress265;->create(Landroid/view/View;II)Landroid/graphics/drawable/Drawable;
    move-result-object v4

''')
    edit(root,'VideoTags224','chip(Landroid/widget/Button;)V',chip)
    edit(root,'PlayerTheme','tagItem(Landroid/view/View;Z)V',row)
