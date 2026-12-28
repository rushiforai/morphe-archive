"""Exact dev.5 helper transformations; no dependency or public ABI changes."""
from pathlib import Path
import re
OWNED={'PageGlass257','PageGlass257$Band','PageGlass257$Frame','PlaylistMenu262','PlaylistMenu262$Glyph','PatchVersion237'}

def once(s,a,b):
    if s.count(a)!=1: raise ValueError('anchor mismatch: '+a)
    return s.replace(a,b,1)

def method(s,name,fn):
    m=re.search(r'(?ms)^\.method [^\n]*'+re.escape(name)+r'\n.*?^\.end method$',s)
    if not m: raise ValueError('method anchor '+name)
    return s[:m.start()]+fn(m.group())+s[m.end():]

def rect_field(s, owner, typ, field, anchor):
    s=once(s,'# instance fields\n','# instance fields\n.field final '+field+':Landroid/graphics/'+typ+';\n\n')
    init=f'    new-instance v0, Landroid/graphics/{typ};\n\n    invoke-direct {{v0}}, Landroid/graphics/{typ};-><init>()V\n\n    iput-object v0, p0, Le/e/a/{owner};->{field}:Landroid/graphics/{typ};\n\n'
    return once(s,anchor,init+anchor)

def change(root):
    def edit(n,fn):
        p=root/(n+'.smali');p.write_text(fn(p.read_text()))
    edit('PageGlass257$Band',lambda s:rect_field(s,'PageGlass257$Band','RectF','probeRect','    .line 235\n'))
    edit('PageGlass257$Frame',lambda s:rect_field(s,'PageGlass257$Frame','Rect','drawRect','    .line 158\n'))
    def glass(s):
        s=once(s,'    new-instance v10, Landroid/graphics/RectF;','    iget-object v10, v5, Le/e/a/PageGlass257$Band;->probeRect:Landroid/graphics/RectF;')
        s=once(s,'invoke-direct {v10, v12, v13, v14, v7}, Landroid/graphics/RectF;-><init>(FFFF)V','invoke-virtual {v10, v12, v13, v14, v7}, Landroid/graphics/RectF;->set(FFFF)V')
        s=once(s,'    new-instance v7, Landroid/graphics/Rect;','    iget-object v7, v5, Le/e/a/PageGlass257$Frame;->drawRect:Landroid/graphics/Rect;')
        return once(s,'invoke-direct {v7, v0, v0, v8, v3}, Landroid/graphics/Rect;-><init>(IIII)V','invoke-virtual {v7, v0, v0, v8, v3}, Landroid/graphics/Rect;->set(IIII)V')
    edit('PageGlass257',glass)
    def glyph(s):
        a='    iget-object v1, p0, Le/e/a/PlaylistMenu262$Glyph;->path:Landroid/graphics/Path;\n\n    invoke-virtual {v1}, Landroid/graphics/Path;->reset()V\n\n'
        b='    invoke-virtual {v1}, Landroid/graphics/Path;->close()V\n\n'
        start=s.index(a);end=s.index(b,start)+len(b)
        geometry=s[start+len(a):end]
        s=s[:start]+s[end:]
        anchor='    return-void\n.end method\n\n\n# virtual methods'
        s=once(s,anchor,'    iget-boolean v0, p0, Le/e/a/PlaylistMenu262$Glyph;->folder:Z\n\n    if-eqz v0, :skip_folder_path\n\n    invoke-direct {p0}, Le/e/a/PlaylistMenu262$Glyph;->initFolderPath()V\n\n    :skip_folder_path\n    return-void\n.end method\n\n.method private initFolderPath()V\n    .registers 6\n\n'+geometry+'    return-void\n.end method\n\n\n# virtual methods')
        return s
    edit('PlaylistMenu262$Glyph',glyph)
    def menu(s):
        old='    const/16 v7, 0x10\n\n    invoke-static {v2, v5, v7, v3}, Le/e/a/PlaylistMenu262;->surface(Landroid/content/Context;IIZ)Landroid/graphics/drawable/Drawable;'
        new='    invoke-static {v2, v5, v3, v13}, Le/e/a/PlaylistMenu262;->menuSurface(Landroid/content/Context;IZZ)Landroid/graphics/drawable/Drawable;'
        s=once(s,old,new)
        # Maintain existing RippleDrawable, ink, action behavior and hit area.
        return s+'''
.method private static menuSurface(Landroid/content/Context;IZZ)Landroid/graphics/drawable/Drawable;
    .registers 13

    const/16 v0, 0x10
    invoke-static {p0, p1, v0, p2}, Le/e/a/PlaylistMenu262;->surface(Landroid/content/Context;IIZ)Landroid/graphics/drawable/Drawable;
    move-result-object v8

    # surface always constructs this ripple around a GradientDrawable.
    move-object v0, v8
    check-cast v0, Landroid/graphics/drawable/RippleDrawable;
    const/4 v1, 0x0
    invoke-virtual {v0, v1}, Landroid/graphics/drawable/RippleDrawable;->getDrawable(I)Landroid/graphics/drawable/Drawable;
    move-result-object p1
    check-cast p1, Landroid/graphics/drawable/GradientDrawable;

    const/16 v0, 0x14
    invoke-static {p0, v0}, Le/e/a/PlaylistMenu262;->dp(Landroid/content/Context;I)I
    move-result v0
    int-to-float v0, v0
    const/16 v4, 0x8
    invoke-static {p0, v4}, Le/e/a/PlaylistMenu262;->dp(Landroid/content/Context;I)I
    move-result v4
    int-to-float v4, v4

    # First row: outer top corners. Second row: outer bottom corners.
    if-eqz p3, :top_row
    move v1, v0
    move v0, v4
    move v4, v1
    :top_row
    move v1, v0
    move v2, v0
    move v3, v0
    move v5, v4
    move v6, v4
    move v7, v4
    filled-new-array/range {v0 .. v7}, [F
    move-result-object p0
    invoke-virtual {p1, p0}, Landroid/graphics/drawable/GradientDrawable;->setCornerRadii([F)V
    return-object v8
.end method
'''
    edit('PlaylistMenu262',menu)
    edit('PatchVersion237',lambda s:once(s,'"2.6.5-dev.5"','"2.6.5-dev.6"'))
