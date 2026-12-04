"""Bounded changes to the exact device-reviewed dev.47 helper DEX."""
import re
LIVE="Le/e/a/NicoliveActivity;"
LOGIN="Lcom/sauzask/nicoid/ModernLoginActivity;"
UI="Le/e/a/FlatUi191;"
LUI="Le/e/a/NicoliveUi;"
GLYPH="Le/e/a/NicoliveUi$Glyph;"
TAB="Le/e/a/TabMotion241;"
BROWSER="Le/e/a/NicoliveBrowser;"
INVOKE="invoke(Ljava/lang/Object;Ljava/lang/reflect/Method;[Ljava/lang/Object;)Ljava/lang/Object;"
def require(ok,msg):
    if not ok:raise ValueError(msg)
def once(s,a,b):
    require(s.count(a)==1,"Unexpected hook "+a)
    return s.replace(a,b,1)
def live(raw,methods,login):
    lm=methods(raw);src=methods(login)
    require(".super Landroid/app/Activity;" in raw and "onBackPressed()V" in lm and "toggleFullscreen()V" in lm["onBackPressed()V"] and "->hub()V" in lm["onBackPressed()V"] and "->exitHub()V" in lm["onBackPressed()V"],"Live Back behavior drift")
    require(INVOKE not in lm and "backRegistration267" not in raw and "Ljava/lang/reflect/InvocationHandler;" not in raw,"Existing bridge")
    raw=once(raw,".implements Le/e/a/NicoliveService$Observer;",".implements Le/e/a/NicoliveService$Observer;\n.implements Ljava/lang/reflect/InvocationHandler;")
    field=re.findall(r"(?m)^\.field [^\n]*\bbody:Landroid/widget/LinearLayout;$",raw)
    require(len(field)==1,"Missing live field anchor")
    raw=once(raw,field[0],".field private backRegistration267:[Ljava/lang/Object;\n\n"+field[0])
    start="    invoke-super {p0}, Landroid/app/Activity;->onStart()V"
    stop="    invoke-super {p0}, Landroid/app/Activity;->onStop()V"
    reg=src["onStart()V"].replace(LOGIN,LIVE)
    reg=once(reg,".method protected onStart()V",".method private registerBack275()V")
    reg=once(reg,start,"")
    unreg=src["onStop()V"].replace(LOGIN,LIVE)
    unreg=once(unreg,".method protected onStop()V",".method private unregisterBack275()V")
    require(unreg.count(stop)==2,"Unexpected callback cleanup ABI")
    unreg=unreg.replace(stop,"")
    # Existing lifecycle methods stay in place, including all service and
    # draft cleanup. Unregister before any existing onStop work.
    raw=once(raw,lm["onStart()V"],once(lm["onStart()V"],start,start+"\n\n    invoke-direct {p0}, "+LIVE+"->registerBack275()V"))
    first="    iget-object v0, p0, "+LIVE+"->listGestures:Le/e/a/NicoliveListGestures;"
    raw=once(raw,lm["onStop()V"],once(lm["onStop()V"],first,"    invoke-direct {p0}, "+LIVE+"->unregisterBack275()V\n\n"+first))
    return raw.rstrip()+"\n\n"+reg+"\n\n"+unreg+"\n\n"+src[INVOKE].replace(LOGIN,LIVE)+"\n"
def lookup(body):
    require(".registers 16" in body and body.count("->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;")==1,"Row reflection ABI")
    pat=r"(?m)^    const/4 v6, 0x1\n\s*\n?    new-array v6, v6, \[Ljava/lang/Class;\n\s*\n?    const-class v10, Ljava/lang/String;\n\s*\n?    aput-object v10, v6, v0$"
    hit=list(re.finditer(pat,body))
    require(len(hit)==1 and len(re.findall(r"\bv10\b",body))==2,"Row signature array ABI")
    body=body[:hit[0].start()]+"    move-object v6, v10"+body[hit[0].end():]
    a="    move-result-object v12"
    return once(body,a,a+"\n\n    const/4 v6, 0x1\n\n    new-array v10, v6, [Ljava/lang/Class;\n\n    const-class v6, Ljava/lang/String;\n\n    aput-object v6, v10, v0")
PRESS="""
.method public static livePress275(Landroid/view/View;)V
    .registers 6

    const/4 v0, -0x1
    const/16 v1, 0xc
    invoke-static {p0, v0, v1}, Le/e/a/FlatUi191;->round233(Landroid/view/View;II)Landroid/graphics/drawable/GradientDrawable;
    move-result-object v0

    const/16 v1, 0x24
    const/16 v2, 0x18
    invoke-static {p0, v1, v2}, Le/e/a/FlatUi191;->ink237(Landroid/view/View;II)I
    move-result v1
    invoke-static {v1}, Landroid/content/res/ColorStateList;->valueOf(I)Landroid/content/res/ColorStateList;
    move-result-object v1

    new-instance v2, Landroid/graphics/drawable/RippleDrawable;
    const/4 v3, 0x0
    invoke-direct {v2, v1, v3, v0}, Landroid/graphics/drawable/RippleDrawable;-><init>(Landroid/content/res/ColorStateList;Landroid/graphics/drawable/Drawable;Landroid/graphics/drawable/Drawable;)V
    invoke-static {p0, v2}, Le/e/a/FlatUi191;->replaceBackground(Landroid/view/View;Landroid/graphics/drawable/Drawable;)V
    return-void
.end method
"""
def press(body):
    require(body.count("->setBackgroundColor(I)V")==1 and body.count("->setPadding(IIII)V")==1,"Live transparent control ABI")
    return once(body,"    return-object v0","    invoke-static {v0}, "+UI+"->livePress275(Landroid/view/View;)V\n\n    return-object v0")
PATH="""
.method private path275()Landroid/graphics/Path;
    .registers 2
    iget-object v0, p0, Le/e/a/NicoliveUi$Glyph;->path275:Landroid/graphics/Path;
    if-nez v0, :reuse275
    new-instance v0, Landroid/graphics/Path;
    invoke-direct {v0}, Landroid/graphics/Path;-><init>()V
    iput-object v0, p0, Le/e/a/NicoliveUi$Glyph;->path275:Landroid/graphics/Path;
    return-object v0
    :reuse275
    invoke-virtual {v0}, Landroid/graphics/Path;->rewind()V
    return-object v0
.end method
"""
def glyph(raw,methods):
    sig="draw(Landroid/graphics/Canvas;)V";body=methods(raw)[sig]
    require(".registers 24" in body and "path275:" not in raw and "->setFillType(" not in body,"Live glyph ABI")
    pat=r"(?m)^    new-instance (v\d+), Landroid/graphics/Path;\n\s*\n?    invoke-direct \{\1\}, Landroid/graphics/Path;-><init>\(\)V$"
    hits=list(re.finditer(pat,body))
    require(len(hits)==4 and body.count("->drawPath(")==4,"Unexpected live path inventory")
    body2,n=re.subn(pat,lambda m:"    invoke-direct/range {p0 .. p0}, "+GLYPH+"->path275()Landroid/graphics/Path;\n\n    move-result-object "+m.group(1),body)
    require(n==4,"Missing path hooks")
    f=re.findall(r"(?m)^\.field [^\n]*\bp:Landroid/graphics/Paint;$",raw)
    require(len(f)==1,"Missing glyph paint field")
    raw=once(raw,f[0],f[0]+"\n\n.field private path275:Landroid/graphics/Path;")
    return once(raw,body,body2).rstrip()+"\n\n"+PATH
def pause(body):
    require(body.count("->loading:Ljava/util/concurrent/Future;")==1 and body.count("->cancel(Z)Z")==1,"Live request cancellation ABI")
    a="    iget-object v0, p0, "+BROWSER+"->work:Ljava/util/concurrent/ThreadPoolExecutor;"
    return once(body,a,"    const/4 v1, 0x0\n\n    iput-object v1, p0, "+BROWSER+"->loading:Ljava/util/concurrent/Future;\n\n"+a)
def close(body):
    a="    iput-boolean v1, p0, "+BROWSER+"->closed:Z"
    require(".registers 4" in body and body.count("->shutdownNow()Ljava/util/List;")==2 and "->loading:" not in body,"Live close ABI")
    return once(body,a,a+"\n\n    iget-object v2, p0, "+BROWSER+"->loading:Ljava/util/concurrent/Future;\n\n    if-eqz v2, :noLoad275\n\n    invoke-interface {v2, v1}, Ljava/util/concurrent/Future;->cancel(Z)Z\n\n    :noLoad275\n    iput-object v0, p0, "+BROWSER+"->loading:Ljava/util/concurrent/Future;")
def test():
    s=".registers 16\n    move-result-object v12\n    const/4 v6, 0x1\n\n    new-array v6, v6, [Ljava/lang/Class;\n\n    const-class v10, Ljava/lang/String;\n\n    aput-object v10, v6, v0\n    invoke-virtual {v9, v5, v6}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;"
    out=lookup(s)
    assert out.count("new-array")==1 and "move-object v6, v10" in out
    for bad in (s+s,s+"\nv10"):
        try:lookup(bad)
        except ValueError:pass
        else:raise AssertionError("Accepted unreviewed signature array")
    assert "->replaceBackground(" in PRESS and "->rewind()V" in PATH
    assert "livePress275" in press("    invoke-virtual {v0,v1}, Landroid/view/View;->setBackgroundColor(I)V\n    invoke-virtual {v0,v1,v1,v1,v1}, Landroid/view/View;->setPadding(IIII)V\n    return-object v0")
    print("PASS exact live UI and list hook controls")
if __name__=="__main__":test()
