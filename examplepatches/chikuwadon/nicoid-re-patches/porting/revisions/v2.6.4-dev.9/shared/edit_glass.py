"""Explicit gesture/commit dirtiness for the existing list Glass drawable, without a new capture path."""
from pathlib import Path
import sys, hashlib
base,out=map(Path,sys.argv[1:])
s=base.read_text()
def once(a,b):
 global s
 if s.count(a)!=1:raise ValueError("unexpected source: "+a[:70])
 s=s.replace(a,b)
once(".field private src:Landroid/view/View;", ".field private src:Landroid/view/View;\n\n.field private swipeSource:Landroid/view/View;")
# During a translated static preview the list source is incorrect even when it remains
# visible beneath the preview. source() chooses the displayed preview, only if valid.
a="""    .line 69
    iget-object v0, p0, Le/e/a/SelectionSurface263;->row:Landroid/view/View;"""
# Match inside source(), not unrelated line numbers.
start=s.index('.method private source()Landroid/view/View;');end=s.index('.end method',start)
src=s[start:end]
prefix="""    iget-object v0, p0, Le/e/a/SelectionSurface263;->swipeSource:Landroid/view/View;

    if-eqz v0, :normal_source

    invoke-virtual {v0}, Landroid/view/View;->isAttachedToWindow()Z

    move-result v1

    if-eqz v1, :clear_swipe

    invoke-virtual {v0}, Landroid/view/View;->isShown()Z

    move-result v1

    if-eqz v1, :clear_swipe

    return-object v0

    :clear_swipe
    const/4 v1, 0x0

    iput-object v1, p0, Le/e/a/SelectionSurface263;->swipeSource:Landroid/view/View;

    :normal_source
"""
if src.count(a)!=1:raise ValueError("source hook")
s=s[:start]+src.replace(a,prefix+a)+s[end:]
once("    iput-object v0, p0, Le/e/a/SelectionSurface263;->src:Landroid/view/View;\n\n    iput-object v0, p0, Le/e/a/SelectionSurface263;->pixels", "    iput-object v0, p0, Le/e/a/SelectionSurface263;->src:Landroid/view/View;\n\n    iput-object v0, p0, Le/e/a/SelectionSurface263;->swipeSource:Landroid/view/View;\n\n    iput-object v0, p0, Le/e/a/SelectionSurface263;->pixels")
# Reuse change()'s coalesced invalidation. No new bitmap, layout or network work.
s+="""

.method static refresh(Landroid/view/View;)V
    .registers 3

    if-eqz p0, :finish

    invoke-virtual {p0}, Landroid/view/View;->getBackground()Landroid/graphics/drawable/Drawable;

    move-result-object v0

    instance-of v1, v0, Le/e/a/SelectionSurface263;

    if-eqz v1, :finish

    check-cast v0, Le/e/a/SelectionSurface263;

    const/4 v1, 0x0

    iput-object v1, v0, Le/e/a/SelectionSurface263;->swipeSource:Landroid/view/View;

    const/4 v1, 0x1

    invoke-direct {v0, v1}, Le/e/a/SelectionSurface263;->change(Z)V

    :finish
    return-void
.end method

.method static swipe(Landroid/view/View;Landroid/view/View;)V
    .registers 7

    if-eqz p0, :finish

    invoke-virtual {p0}, Landroid/view/View;->getBackground()Landroid/graphics/drawable/Drawable;

    move-result-object v0

    instance-of v1, v0, Le/e/a/SelectionSurface263;

    if-eqz v1, :finish

    check-cast v0, Le/e/a/SelectionSurface263;

    iget-object v1, v0, Le/e/a/SelectionSurface263;->swipeSource:Landroid/view/View;

    if-eqz p1, :ready

    # Only the existing TabPager static preview overlay is eligible. The normal
    # list() verifier still rejects secure/other-window/live media/WebView sources.
    instance-of v2, p1, Landroid/widget/FrameLayout;

    if-eqz v2, :invalid

    invoke-virtual {p1}, Landroid/view/View;->getTag()Ljava/lang/Object;

    move-result-object v2

    const-string v3, "nicoid-media-overlay"

    invoke-virtual {v3, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v2

    if-eqz v2, :invalid

    invoke-virtual {p1}, Landroid/view/View;->getRootView()Landroid/view/View;

    move-result-object v2

    invoke-virtual {p0}, Landroid/view/View;->getRootView()Landroid/view/View;

    move-result-object v3

    if-ne v2, v3, :invalid

    if-ne p0, p1, :ready

    :invalid
    const/4 p1, 0x0

    :ready
    const/4 v2, 0x0

    if-ne v1, p1, :new_source

    if-eqz p1, :finish

    goto :notify

    :new_source
    iput-object p1, v0, Le/e/a/SelectionSurface263;->swipeSource:Landroid/view/View;

    const/4 v2, 0x1

    :notify
    invoke-direct {v0, v2}, Le/e/a/SelectionSurface263;->change(Z)V

    :finish
    return-void
.end method
"""
out.parent.mkdir(parents=True,exist_ok=True);out.write_text(s)
print("parent",hashlib.sha256(base.read_bytes()).hexdigest())
