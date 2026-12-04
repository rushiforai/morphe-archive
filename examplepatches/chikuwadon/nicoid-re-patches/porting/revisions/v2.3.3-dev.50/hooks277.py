"""Final scoped refinements against exact dev.49."""
import re
ICON="Le/e/a/PlayerIcons$Icon;"
GRAPH="Le/e/a/CommentGraph215$Overlay;"
PAGE="Le/e/a/PageCache;"
REFRESH="Le/e/a/Refresh192;"
SESSION="Le/e/a/Refresh192$Session;"
TAB="Le/e/a/TabMotion241;"
def require(ok,msg):
    if not ok:raise ValueError(msg)
def once(s,a,b):
    require(s.count(a)==1,"Unexpected hook "+a)
    return s.replace(a,b,1)
def scale(s):
    require(s.count("->fullscreenIcon(Landroid/view/View;)Z")==2 and s.count("->iconOwner()Landroid/view/View;")==2 and ".registers 3" in s,"Glyph scale ABI")
    require(all(x in s for x in ('"prev"','"next"','0x3f1eb852','0x3f51eb85')),"Glyph scale constants")
    return s.splitlines()[0]+"""
    .registers 3
    invoke-virtual {p0}, Le/e/a/PlayerIcons$Icon;->iconOwner()Landroid/view/View;
    move-result-object v0
    invoke-static {v0}, Le/e/a/PlayerIcons;->fullscreenIcon(Landroid/view/View;)Z
    move-result v0
    if-eqz v0, :normal277
    iget-object v0, p0, Le/e/a/PlayerIcons$Icon;->name:Ljava/lang/String;
    const-string v1, "prev"
    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v0
    if-nez v0, :full277
    iget-object v0, p0, Le/e/a/PlayerIcons$Icon;->name:Ljava/lang/String;
    const-string v1, "next"
    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v0
    if-nez v0, :full277
    const v0, 0x3f1eb852    # 0.62f
    return v0
    :full277
    const/high16 v0, 0x3f800000    # 1.0f
    return v0
    :normal277
    const v0, 0x3f51eb85    # 0.82f
    return v0
.end method
"""
def graph(s):
    require(".registers 15" in s and s.count("->controlsAlpha()F")==2,"Comment graph ABI")
    first="    invoke-virtual {v1}, Le/e/a/CommentGraph215$Binding;->controlsAlpha()F\n\n    move-result v1"
    second="    iget-object v9, p0, "+GRAPH+"->b:Le/e/a/CommentGraph215$Binding;\n\n    invoke-virtual {v9}, Le/e/a/CommentGraph215$Binding;->controlsAlpha()F\n\n    move-result v9"
    require(s.count(first)==s.count(second)==1 and not re.search(r"\bv12\b",s[s.index(first):s.index(second)]),"Graph scratch register live")
    return once(once(s,first,first+"\n\n    move v12, v1"),second,"    move v9, v12")
def marker(s):
    require(s.count("->MARKER:[B")==4 and ".registers 7" in s and "aget-byte" in s,"Marker search ABI")
    return s.splitlines()[0]+"""
    .registers 8
    sget-object v0, Le/e/a/PageCache;->MARKER:[B
    array-length v1, v0
    array-length v2, p0
    sub-int/2addr v2, v1
    const/4 v3, 0x0
    :scan277
    if-gt v3, v2, :miss277
    const/4 v4, 0x0
    aget-byte v5, p0, v3
    aget-byte v6, v0, v4
    if-ne v5, v6, :next277
    const/4 v4, 0x1
    :match277
    if-ge v4, v1, :hit277
    add-int v5, v3, v4
    aget-byte v5, p0, v5
    aget-byte v6, v0, v4
    if-ne v5, v6, :next277
    add-int/lit8 v4, v4, 0x1
    goto :match277
    :next277
    add-int/lit8 v3, v3, 0x1
    goto :scan277
    :hit277
    const/4 v0, 0x1
    return v0
    :miss277
    const/4 v0, 0x0
    return v0
.end method
"""
def verify_marker(raw,methods):
    s=methods(raw)["<clinit>()V"]
    require("->MARKER:[B" in s and 'Ljava/lang/String;->getBytes(' in s,"Marker initializer ABI")
def row(s):
    require(".registers 16" in s and 'Le/e/a/x1;->a(Ljava/lang/String;)Ljava/lang/Object;' in s and s.count("->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;")==1,"Direct row ABI")
    p=r'(?m)^    const-string v12, "videourl"\s+filled-new-array \{v12\}, \[Ljava/lang/Object;\s+move-result-object v12\s+const/4 v6, 0x1\s+new-array v10, v6, \[Ljava/lang/Class;\s+const-class v6, Ljava/lang/String;\s+aput-object v6, v10, v0$'
    s,n=re.subn(p,"    const/4 v12, 0x0\n\n    const/4 v10, 0x0",s)
    require(n==1,"Reflection allocation anchor")
    a="    invoke-virtual {v8}, Ljava/lang/Object;->getClass()Ljava/lang/Class;"
    return once(s,a,"    if-nez v12, :args277\n\n    const-string v12, \"videourl\"\n\n    filled-new-array {v12}, [Ljava/lang/Object;\n\n    move-result-object v12\n\n    const/4 v6, 0x1\n\n    new-array v10, v6, [Ljava/lang/Class;\n\n    const-class v6, Ljava/lang/String;\n\n    aput-object v6, v10, v0\n\n    const/4 v6, 0x0\n\n    :args277\n"+a)
def refresh_start(s):
    require(".registers 11" in s and s.count("->getFirstVisiblePosition()I")==1 and s.count("->getListPaddingTop()I")==1,"Refresh snapshot ABI")
    a="    iget v2, v0, "+SESSION+"->position:I"
    pat=r"(?m)^    if-ge v2, v3, (:[a-zA-Z0-9_]+)$"
    hits=re.findall(pat,s)
    require(len(hits)==1,"Anchor bounds")
    s=once(s,a,a+"\n\n    iget-object v3, v0, "+SESSION+"->list:Landroid/widget/ListView;\n\n    invoke-virtual {v3}, Landroid/widget/ListView;->getHeaderViewsCount()I\n\n    move-result v3\n\n    sub-int v4, v2, v3\n\n    move v2, v4\n\n    if-ltz v2, "+hits[0])
    return once(s,"    iget v3, v0, "+SESSION+"->position:I","    move v3, v4")
def refresh_finish(s):
    require(".registers 7" in s and s.count("->findRow246(")==1 and s.count("->restorePosition246(")==1,"Refresh restore ABI")
    a="    iget-object v1, p1, "+SESSION+"->anchor:Ljava/lang/String;"
    p=r"(?m)^    invoke-static \{v1, p0, p2\}, "+re.escape(TAB)+r"->restorePosition246\(Landroid/widget/ListView;II\)V$"
    matches=list(re.finditer(p,s))
    require(len(matches)==1 and s.count(a)==1,"Refresh call anchor")
    lo=s.index(a);hi=matches[0].end();segment=s[lo:hi]
    require("->findRow246(" in segment and "->size()I" in segment and ".catch" not in segment and ":try_" not in segment,"Refresh local control flow")
    return s[:lo]+"""    iget-object v1, p1, Le/e/a/Refresh192$Session;->list:Landroid/widget/ListView;
    iget-object v2, p1, Le/e/a/Refresh192$Session;->anchor:Ljava/lang/String;
    iget v3, p1, Le/e/a/Refresh192$Session;->position:I
    iget p2, p1, Le/e/a/Refresh192$Session;->top:I
    invoke-static {v1, v0, v2, v3, p2}, Le/e/a/Refresh192;->restore277(Landroid/widget/ListView;Ljava/util/ArrayList;Ljava/lang/String;II)V"""+s[hi:]
RESTORE="""
.method private static restore277(Landroid/widget/ListView;Ljava/util/ArrayList;Ljava/lang/String;II)V
    .registers 9
    if-eqz p0, :done277
    invoke-virtual {p0}, Landroid/widget/ListView;->getHeaderViewsCount()I
    move-result v0
    if-lt p3, v0, :absolute277
    sub-int v1, p3, v0
    invoke-static {p1, p2, v1}, Le/e/a/TabMotion241;->findRow246(Ljava/util/ArrayList;Ljava/lang/String;I)I
    move-result v2
    if-ltz v2, :absolute277
    add-int p3, v2, v0
    :absolute277
    invoke-static {p0, p3, p4}, Le/e/a/TabMotion241;->restorePosition246(Landroid/widget/ListView;II)V
    :done277
    return-void
.end method
"""
def test():
    assert "getHeaderViewsCount" in RESTORE and "if-lt p3, v0" in RESTORE
    def position(header,absolute,found):
        return found+header if absolute>=header and found>=0 else absolute
    assert [position(2,a,f) for a,f in [(0,3),(1,3),(2,4),(9,-1),(9,1)]]==[0,1,6,9,3]
    print("PASS header-aware refresh boundary fixtures")
if __name__=="__main__":test()
