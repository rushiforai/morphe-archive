"""Bounded ownership and queue-reveal changes on the exact dev.52 payload."""
PANEL="Le/e/a/AmbientCard217$Panel;"
CARD="Le/e/a/AmbientCard217$Card;"
WATCH="Le/e/a/PlayerStart215$Watch;"
TAB="Le/e/a/TabMotion241;"
ATTACH="attach(Landroid/view/View;Le/e/a/AmbientCard217$Card;)V"
REVEAL="reveal()V"
FALLBACK="lambda$0$e-e-a-PlayerStart215$Watch()V"
CHANGED_TAB={"<clinit>()V","invalidate251()V","writePage251(Ljava/io/File;Ljava/lang/String;[BJJJ)Z","fetch251(Ljava/net/HttpURLConnection;Ljava/lang/String;J)[B"}
ADDED_TAB={"rotatePageDirectory280(Ljava/io/File;)Z","sweepPageDirectories280(Ljava/io/File;)V","scheduleSweep280(Ljava/io/File;)Z","sweepOnce280(Ljava/io/File;)V","run()V"}
ATTACH_BODY=""".method private attach(Landroid/view/View;Le/e/a/AmbientCard217$Card;)V
    .registers 6

    # invokes: Le/e/a/AmbientCard217;->setBackground(Landroid/view/View;Landroid/graphics/drawable/Drawable;)V
    invoke-static {p1, p2}, Le/e/a/AmbientCard217;->access$700(Landroid/view/View;Landroid/graphics/drawable/Drawable;)V
    iget-object v0, p2, Le/e/a/AmbientCard217$Card;->base:Landroid/graphics/drawable/Drawable;
    if-eqz v0, :put280
    const/4 v1, 0x0
    invoke-virtual {p2, v1}, Landroid/graphics/drawable/LayerDrawable;->getDrawable(I)Landroid/graphics/drawable/Drawable;
    move-result-object v1
    if-eqz v1, :put280
    if-eq v0, v1, :own280
    invoke-virtual {v0}, Landroid/graphics/drawable/Drawable;->getCallback()Landroid/graphics/drawable/Drawable$Callback;
    move-result-object v2
    if-ne v2, p2, :replace280
    const/4 v2, 0x0
    invoke-virtual {v0, v2}, Landroid/graphics/drawable/Drawable;->setCallback(Landroid/graphics/drawable/Drawable$Callback;)V
    :replace280
    iput-object v1, p2, Le/e/a/AmbientCard217$Card;->base:Landroid/graphics/drawable/Drawable;
    :own280
    invoke-virtual {v1, p2}, Landroid/graphics/drawable/Drawable;->setCallback(Landroid/graphics/drawable/Drawable$Callback;)V
    :put280
    iget-object v0, p0, Le/e/a/AmbientCard217$Panel;->cards:Ljava/util/Map;
    invoke-interface {v0, p1, p2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    return-void
.end method
"""
# Every Card owns a newly constructed LayerState; it is tied to its View.
# Mutate the live child, not a cloned LayerState with the former View background.
CARD_MUTATE="""
.method public mutate()Landroid/graphics/drawable/Drawable;
    .registers 4

    iget-object v0, p0, Le/e/a/AmbientCard217$Card;->base:Landroid/graphics/drawable/Drawable;
    if-eqz v0, :done280
    const/4 v1, 0x0
    invoke-virtual {p0, v1}, Landroid/graphics/drawable/LayerDrawable;->getDrawable(I)Landroid/graphics/drawable/Drawable;
    move-result-object v0
    if-eqz v0, :done280
    invoke-virtual {v0}, Landroid/graphics/drawable/Drawable;->mutate()Landroid/graphics/drawable/Drawable;
    move-result-object v2
    if-eqz v2, :store280
    if-eq v0, v2, :store280
    invoke-virtual {p0, v1, v2}, Landroid/graphics/drawable/LayerDrawable;->setDrawable(ILandroid/graphics/drawable/Drawable;)V
    move-object v0, v2
    :store280
    iput-object v0, p0, Le/e/a/AmbientCard217$Card;->base:Landroid/graphics/drawable/Drawable;
    :done280
    return-object p0
.end method

.method public getConstantState()Landroid/graphics/drawable/Drawable$ConstantState;
    .registers 2
    const/4 v0, 0x0
    return-object v0
.end method
"""
REVEAL_BODY=""".method reveal()V
    .registers 2
    const/4 v0, 0x1
    invoke-direct {p0, v0}, Le/e/a/PlayerStart215$Watch;->reveal280(Z)V
    return-void
.end method
"""
REVEAL_HELPER="""
.method private reveal280(Z)V
    .registers 6
    iget-boolean v0, p0, Le/e/a/PlayerStart215$Watch;->pendingReveal:Z
    if-eqz v0, :done280
    iget-object v0, p0, Le/e/a/PlayerStart215$Watch;->root:Ljava/lang/ref/WeakReference;
    invoke-virtual {v0}, Ljava/lang/ref/WeakReference;->get()Ljava/lang/Object;
    move-result-object v0
    if-eqz v0, :done280
    const/4 v0, 0x0
    :loop280
    const/4 v1, 0x3
    if-ge v0, v1, :finish280
    iget-object v1, p0, Le/e/a/PlayerStart215$Watch;->buttons:[Ljava/lang/ref/WeakReference;
    aget-object v1, v1, v0
    invoke-virtual {v1}, Ljava/lang/ref/WeakReference;->get()Ljava/lang/Object;
    move-result-object v1
    check-cast v1, Landroid/view/View;
    if-eqz v1, :next280
    iget-object v2, p0, Le/e/a/PlayerStart215$Watch;->wanted:[Z
    aget-boolean v2, v2, v0
    if-eqz v2, :next280
    invoke-virtual {v1}, Landroid/view/View;->getVisibility()I
    move-result v2
    const/4 v3, 0x4
    if-ne v2, v3, :next280
    const/4 v2, 0x0
    invoke-virtual {v1, v2}, Landroid/view/View;->setVisibility(I)V
    :next280
    add-int/lit8 v0, v0, 0x1
    goto :loop280
    :finish280
    const/4 v0, 0x0
    iput-boolean v0, p0, Le/e/a/PlayerStart215$Watch;->pendingReveal:Z
    const-string v0, "nicoid-start"
    if-eqz p1, :native280
    const-string v1, "Center controls revealed after queue geometry check"
    const-string v2, "player-center revealed after geometry check"
    goto :log280
    :native280
    const-string v1, "Center controls revealed with native fallback"
    const-string v2, "player-center revealed with native fallback"
    :log280
    invoke-static {v0, v1}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I
    invoke-static {v2}, Le/e/a/ModernDebug;->record(Ljava/lang/String;)V
    :done280
    return-void
.end method
"""
FALLBACK_BODY=""".method synthetic lambda$0$e-e-a-PlayerStart215$Watch()V
    .registers 3
    iget-boolean v0, p0, Le/e/a/PlayerStart215$Watch;->pendingReveal:Z
    if-eqz v0, :done280
    const/4 v0, 0x1
    invoke-virtual {p0, v0}, Le/e/a/PlayerStart215$Watch;->separateQueueButtons(Z)Z
    move-result v0
    if-eqz v0, :native280
    invoke-virtual {p0}, Le/e/a/PlayerStart215$Watch;->reveal()V
    return-void
    :native280
    const-string v0, "nicoid-start"
    const-string v1, "Queue controls not measurable; retaining native fallback"
    invoke-static {v0, v1}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I
    const/4 v0, 0x0
    invoke-direct {p0, v0}, Le/e/a/PlayerStart215$Watch;->reveal280(Z)V
    :done280
    return-void
.end method
"""
def require(ok,msg):
    if not ok:raise ValueError(msg)
def replace(raw,old,new):
    require(raw.count(old)==1,"Unexpected method anchor")
    return raw.replace(old,new,1)
def panel(raw,methods):
    old=methods(raw)[ATTACH]
    for marker in ("->access$700(","->base:","->setCallback(","->cards:","->put("):
        require(old.count(marker)>=1,"Missing ownership anchor "+marker)
    return replace(raw,old,ATTACH_BODY.rstrip())
def card(raw,methods):
    old=methods(raw)
    require("mutate()Landroid/graphics/drawable/Drawable;" not in old and "getConstantState()Landroid/graphics/drawable/Drawable$ConstantState;" not in old,"Existing mutation override")
    require("->base:" in old["getOutline(Landroid/graphics/Outline;)V"] and "Landroid/graphics/drawable/LayerDrawable;" in raw,"Expected card base")
    return raw.rstrip()+"\n\n"+CARD_MUTATE.strip()+"\n"
def watch(raw,methods):
    old=methods(raw)
    require("Center controls revealed after queue geometry correction" in old[REVEAL],"Expected reveal log")
    require("Queue controls not measurable; retaining native fallback" in old[FALLBACK] and "->reveal()V" in old[FALLBACK],"Expected fallback")
    require("reveal280(Z)V" not in old,"Existing helper")
    # Retain the original method flags, including the synthetic lambda flag.
    fallback=old[FALLBACK].splitlines()[0]+"\n"+FALLBACK_BODY.split("\n",1)[1]
    return replace(replace(raw,old[REVEAL],REVEAL_BODY.rstrip()),old[FALLBACK],fallback.rstrip()).rstrip()+"\n\n"+REVEAL_HELPER.strip()+"\n"
def tab(raw,donor,methods):
    import re
    old,new=methods(raw),methods(donor)
    require(CHANGED_TAB<=set(old) and ADDED_TAB.isdisjoint(old) and CHANGED_TAB|ADDED_TAB<=set(new),"Cache method inventory")
    old_fields=set(re.findall(r"(?m)^\.field [^\n]+",raw))
    new_fields=set(re.findall(r"(?m)^\.field [^\n]+",donor))
    added=new_fields-old_fields
    require(old_fields<=new_fields and len(added)==5 and all("280" in f for f in added),"Unexpected cache fields")
    require("->clearPageFiles251(" in old["invalidate251()V"] and "->rotatePageDirectory280(" in new["invalidate251()V"],"Exact refresh hook")
    for field in ("NATIVE_LISTS248","RESTORE_TOUCH249","PAGE_LOCK251","PAGE_TIME251","PAGE_WRITE_LOCK280","PAGE_SWEEP_LOCK280"):
        require(new["<clinit>()V"].count("->"+field+":")==1,"Missing cache initializer "+field)
    require(".implements Ljava/lang/Runnable;" not in raw and ".implements Ljava/lang/Runnable;" in donor,"Worker interface")
    # Preserve all original class metadata, with the donor's canonical order.
    first=re.search(r"(?m)^\.method ",raw).start()
    donor_first=re.search(r"(?m)^\.method ",donor).start()
    def header_lines(header):
        return [line for line in header.splitlines() if line.strip() and not line.startswith("# ")]
    original_header=header_lines(raw[:first])
    donor_header=header_lines(donor[:donor_first])
    require([line for line in donor_header if line not in added and line!=".implements Ljava/lang/Runnable;"]==original_header,"Unexpected class header change")
    raw=donor[:donor_first]+raw[first:]
    for sig in sorted(CHANGED_TAB):
        raw=replace(raw,old[sig],new[sig])
    return raw.rstrip()+"\n\n"+"\n\n".join(new[sig] for sig in sorted(ADDED_TAB))+"\n"
def test():
    assert "->getDrawable(I)" in ATTACH_BODY and "->getCallback()" in ATTACH_BODY and "->setCallback(" in ATTACH_BODY
    assert "->getDrawable(I)" in CARD_MUTATE and "->mutate()" in CARD_MUTATE and "invoke-super" not in CARD_MUTATE
    assert "->separateQueueButtons(Z)Z" in FALLBACK_BODY and "->reveal280(Z)V" in FALLBACK_BODY
    assert "goto :done280" not in FALLBACK_BODY, "Avoid mixed branch label aliases on the same return"
    assert "native fallback" in REVEAL_HELPER and "after queue geometry correction" not in REVEAL_HELPER
    print("PASS scoped ownership and queue fallback hooks")
if __name__=="__main__":test()
