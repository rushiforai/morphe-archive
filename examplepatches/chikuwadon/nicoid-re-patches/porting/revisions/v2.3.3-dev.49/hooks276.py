"""Bounded dev.48 refinements; leave host compiler/Cast untouched."""
import re
QUALITY="Le/e/a/Playback214;"
TAB="Le/e/a/TabMotion241;"
UI="Le/e/a/FlatUi191;"
PAGE="Le/e/a/PageCache;"
GLYPHS={"Le/e/a/UiGlyph190;":"draw(Landroid/graphics/Canvas;)V","Le/e/a/Ui110$Glyph;":"onDraw(Landroid/graphics/Canvas;)V"}
def require(ok,msg):
    if not ok:raise ValueError(msg)
def once(s,a,b):
    require(s.count(a)==1,"Unexpected exact hook "+a)
    return s.replace(a,b,1)
def quality(s):
    require(s.count("Pair;->second:Ljava/lang/Object;")==2 and s.count("Pair;->first:Ljava/lang/Object;")==1,"Pair ABI")
    s=s.replace("Pair;->second:","Pair;->first:")
    s=once(s,"iget-object p0, p0, Landroid/util/Pair;->first:","iget-object p0, p0, Landroid/util/Pair;->second:")
    return once(s,"invoke-static {p0, p1}, Landroid/util/Pair;->create","invoke-static {p1, p0}, Landroid/util/Pair;->create")
def row(s):
    a="    invoke-virtual {v8}, Ljava/lang/Object;->getClass()Ljava/lang/Class;"
    require(".registers 16" in s and "videourl" in s,"Row ABI")
    s=once(s,a,"    instance-of v9, v8, Le/e/a/x1;\n\n    if-eqz v9, :reflect276\n\n    check-cast v8, Le/e/a/x1;\n\n    const-string v9, \"videourl\"\n\n    invoke-virtual {v8, v9}, Le/e/a/x1;->a(Ljava/lang/String;)Ljava/lang/Object;\n\n    move-result-object v8\n\n    goto :value276\n\n    :reflect276\n"+a)
    a="    invoke-virtual {v6, v8, v9}, Ljava/lang/reflect/Method;->invoke(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;\n\n    move-result-object v8"
    return once(s,a,a+"\n\n    :value276")
def clear(s):
    require(s.count("->setTag(ILjava/lang/Object;)V")==1 and s.count("->clearAnimation()V")==1,"Tag ABI")
    s=once(s,"    move-result-object v1","    move-result-object v1\n\n    if-eqz v1, :noTag276")
    return once(s,"    return-void","    :noTag276\n    return-void")
def stock(s):
    a="    move-result-object v1\n\n    instance-of v1, v1, Landroid/graphics/drawable/BitmapDrawable;"
    require(s.count("->getDrawable()Landroid/graphics/drawable/Drawable;")==2,"Bitmap ABI")
    s=once(s,a,a.replace("instance-of v1, v1","instance-of v5, v1"))
    pat=r"(?m)^    if-eqz v1, (:[^\n]+)\n\n    invoke-virtual \{p0\}, Landroid/widget/ImageView;->getDrawable\(\)Landroid/graphics/drawable/Drawable;\n\n    move-result-object v1\n\n    check-cast v1, Landroid/graphics/drawable/BitmapDrawable;"
    s,n=re.subn(pat,r"    if-eqz v5, \1\n\n    check-cast v1, Landroid/graphics/drawable/BitmapDrawable;",s)
    require(n==1,"Duplicate drawable lookup")
    return s
def fetch(s):
    # In the original method, labels/directives may mark try boundaries between
    # allocation and buffer size initialization. Keep every existing directive.
    a="    invoke-direct {v4}, Ljava/io/ByteArrayOutputStream;-><init>()V"
    require("Oversized list page" in s and "->disconnect()V" in s and s.count("const/16 v5, 0x2000")==1,"Page ABI")
    return once(s,a,"    const/16 v5, 0x2000\n\n    invoke-direct {v4, v5}, Ljava/io/ByteArrayOutputStream;-><init>(I)V")
def glyph(raw,methods,owner,sig):
    s=methods(raw)[sig]
    require("path276:" not in raw and "->setFillType(" not in s,"Glyph ABI")
    pat=r"(?m)^    new-instance (v\d+), Landroid/graphics/Path;\n\s*\n?    invoke-direct \{\1\}, Landroid/graphics/Path;-><init>\(\)V$"
    s2,n=re.subn(pat,lambda m:"    invoke-direct/range {p0 .. p0}, "+owner+"->path276()Landroid/graphics/Path;\n\n    move-result-object "+m.group(1),s)
    require(n==2,"Glyph path inventory "+owner)
    fields=re.findall(r"(?m)^\.field [^\n]*\b(?:p|paint):Landroid/graphics/Paint;$",raw)
    require(len(fields)==1,"Glyph field")
    raw=once(raw,fields[0],fields[0]+"\n\n.field private path276:Landroid/graphics/Path;")
    method="""
.method private path276()Landroid/graphics/Path;
    .registers 2
    iget-object v0, p0, OWNER->path276:Landroid/graphics/Path;
    if-nez v0, :reuse276
    new-instance v0, Landroid/graphics/Path;
    invoke-direct {v0}, Landroid/graphics/Path;-><init>()V
    iput-object v0, p0, OWNER->path276:Landroid/graphics/Path;
    return-object v0
    :reuse276
    invoke-virtual {v0}, Landroid/graphics/Path;->rewind()V
    return-object v0
.end method
""".replace("OWNER",owner)
    return once(raw,s,s2).rstrip()+"\n\n"+method
def alpha(s):
    a="    iget-object v0, p0, Le/e/a/UiGlyph190;->paint:Landroid/graphics/Paint;"
    require(s.count("->setAlpha(I)V")==1 and s.count("->invalidateSelf()V")==1,"Alpha ABI")
    s=once(s,a,a+"\n\n    invoke-virtual {v0}, Landroid/graphics/Paint;->getAlpha()I\n\n    move-result v0\n\n    if-eq v0, p1, :unchanged276\n\n"+a)
    return once(s,"    return-void","    :unchanged276\n    return-void")
def verify_selector(raw,methods):
    s=methods(raw)["selectAllTracks([Landroidx/media3/exoplayer/trackselection/ExoTrackSelection$Definition;Landroidx/media3/exoplayer/trackselection/MappingTrackSelector$MappedTrackInfo;[[[I[ILandroidx/media3/exoplayer/trackselection/DefaultTrackSelector$Parameters;)V"]
    require("->selectVideoTrack(" in s and re.search(r"Pair;->second:Ljava/lang/Object;\s+check-cast [vp]\d+, Ljava/lang/Integer;",s) and re.search(r"Pair;->first:Ljava/lang/Object;\s+check-cast [vp]\d+, Landroidx/media3/exoplayer/trackselection/ExoTrackSelection\$Definition;",s),"Actual selector Pair ABI")
def test():
    s="iget-object v0, p0, Landroid/util/Pair;->second:Ljava/lang/Object;\niget-object v0, p0, Landroid/util/Pair;->second:Ljava/lang/Object;\niget-object p0, p0, Landroid/util/Pair;->first:Ljava/lang/Object;\ninvoke-static {p0, p1}, Landroid/util/Pair;->create"
    a=quality(s)
    assert a.count("Pair;->first:")==2 and "iget-object p0, p0, Landroid/util/Pair;->second:" in a and "{p1, p0}" in a
    for bad in (s+s,s.replace("Pair;->second:","Pair;->third:")):
        try:quality(bad)
        except ValueError:pass
        else:raise AssertionError("Unexpected Pair ABI accepted")
    print("PASS fixed-track Pair ABI and negative fixtures")
if __name__=="__main__":test()
