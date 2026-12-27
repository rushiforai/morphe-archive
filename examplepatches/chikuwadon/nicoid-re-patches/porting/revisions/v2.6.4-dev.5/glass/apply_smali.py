"""Remove fixed sampling delay in the actual dev.4 Glass drawable; exact input only."""
import hashlib
from pathlib import Path
import re
import sys

TYPE = 'Le/e/a/SelectionSurface263;'
PIN = 'ee6a0acfa3fc07efb94179d027d351df6c547cc39e3cc484bec20419d7363680'

def apply(root):
    path = Path(root)/'e/e/a/SelectionSurface263.smali'
    text = path.read_text(encoding='utf8')
    if hashlib.sha256(text.encode()).hexdigest() != PIN:
        raise ValueError('wrong dev.4 drawable')
    def one(old,new):
        nonlocal text
        if text.count(old)!=1:
            raise ValueError('nonunique anchor: '+old)
        text=text.replace(old,new)
    def method(signature,replacement):
        m=re.search(r'(?m)^\.method '+re.escape(signature)+r'\n.*?^\.end method\n',text,re.S|re.M)
        if not m:
            raise ValueError('missing '+signature)
        one(m.group(),replacement)
    # There is no timed callback, worker or continually scheduled frame. AbsListView's
    # scroll event dispatch runs before display-list recording; invalidate the row now,
    # not one animation callback or 140 ms later. Coalesce until its actual next draw.
    one('.implements Ljava/lang/Runnable;\n','')
    one('.field private static final PERIOD:J = 0x8cL\n\n','')
    one('.field private last:J\n\n','')
    text=text.replace('refreshPosted:Z','refreshPending:Z')
    one('    const-wide/16 v1, -0x3e8\n\n    .line 47\n    iput-wide v1, p0, '+TYPE+'->last:J\n\n','')
    method('private change(Z)V',f'''.method private change(Z)V
    .registers 4

    iget-object v0, p0, {TYPE}->row:Landroid/view/View;
    invoke-virtual {{v0}}, Landroid/view/View;->getBackground()Landroid/graphics/drawable/Drawable;
    move-result-object v1
    if-eq v1, p0, :owned
    invoke-virtual {{p0}}, {TYPE}->stop()V
    return-void
    :owned
    const/4 v1, 0x1
    iput-boolean v1, p0, {TYPE}->dirty:Z
    iget-boolean v1, p0, {TYPE}->resolve:Z
    or-int/2addr p1, v1
    iput-boolean p1, p0, {TYPE}->resolve:Z
    invoke-virtual {{v0}}, Landroid/view/View;->isShown()Z
    move-result v1
    if-eqz v1, :end
    iget-boolean v1, p0, {TYPE}->refreshPending:Z
    if-nez v1, :end
    const/4 v1, 0x1
    iput-boolean v1, p0, {TYPE}->refreshPending:Z
    invoke-virtual {{v0}}, Landroid/view/View;->invalidate()V
    :end
    return-void
.end method
''')
    method('private queueRefresh(J)V','')
    method('public run()V','')
    # In the normal drawable draw, reset the coalescing bit; only capture on dirty,
    # retaining the old rectangle, static-tree guard, radius, mix and pixel budget.
    one('    .line 100\n    invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J\n\n    move-result-wide v4\n\n','')
    one(f'''    const-wide/16 v7, 0x8c

    if-eqz v6, :cond_22a

    iget-wide v9, p0, {TYPE}->last:J

    sub-long v9, v4, v9

    cmp-long v9, v9, v7

    if-ltz v9, :cond_22a

    .line 104
    iput-wide v4, p0, {TYPE}->last:J

''','''    if-eqz v6, :cond_239

    .line 104
''')
    start=text.index('    :cond_22a\n')
    end=text.index('    .line 124\n',start)
    one(text[start:end],'')
    # No sample published if source becomes unavailable. Mark dirty for the next
    # actual draw, not a timer, so temporarily unsafe/hidden geometry cannot revive
    # stale pixels merely because the same View and rectangle become valid again.
    # Do not publish a layer on a transparent/hidden source. Existing PageGlass257
    # allowed/secure/power/Surface/Texture/WebView tree restrictions are retained.
    one(f'''    :cond_259
    :goto_259
    return v1
.end method''',f'''    :cond_259
    const/4 v0, 0x0
    iput-boolean v0, p0, {TYPE}->ready:Z
    const/4 v0, 0x1
    iput-boolean v0, p0, {TYPE}->dirty:Z
    :goto_259
    return v1
.end method''')
    # On the stop path in list() p0 stays live. On the successful paint path
    # the old p0 register is deliberately overwritten with Paint; it bypasses
    # the new failure branch.
    one(f'''    .line 132
    :try_start_0''',f'''    const/4 v0, 0x0
    iput-boolean v0, p0, {TYPE}->refreshPending:Z
    .line 132
    :try_start_0''')
    one(f'''    iput-boolean v0, p0, {TYPE}->ready:Z

    .line 136''',f'''    iput-boolean v0, p0, {TYPE}->ready:Z
    const/4 v0, 0x1
    iput-boolean v0, p0, {TYPE}->dirty:Z

    .line 136''')
    start=text.index('    iget-boolean v0, p0, '+TYPE+'->refreshPending:Z',text.index('.method stop()V'))
    end=text.index('    .line 51',start)
    one(text[start:end],f'''    const/4 v0, 0x0
    iput-boolean v0, p0, {TYPE}->refreshPending:Z

''')
    # Trigger on changed source geometry even if the same clipped area is
    # retained (e.g. animated page translation or viewport offset).
    one('.field private final origin:[I', '.field private final origin:[I\n\n.field private offsetX:I\n\n.field private offsetY:I')
    one(f'''    .line 101
    iget-object v6, p0, {TYPE}->savedArea''',f'''    iget v6, p0, {TYPE}->offsetX:I
    if-ne v6, v0, :offset_changed
    iget v6, p0, {TYPE}->offsetY:I
    if-eq v6, v3, :offset_same
    :offset_changed
    iput v0, p0, {TYPE}->offsetX:I
    iput v3, p0, {TYPE}->offsetY:I
    iput-boolean v2, p0, {TYPE}->dirty:Z
    :offset_same

    .line 101
    iget-object v6, p0, {TYPE}->savedArea''')
    # No hidden/alpha-zero or detached sampling. Keep all the old root/under,
    # allowed/source rect checks as well.
    one(f'''    if-eq v0, v3, :cond_259

    invoke-virtual {{v0}}, Landroid/view/View;->getRootView()Landroid/view/View;''',f'''    if-eq v0, v3, :cond_259

    invoke-virtual {{v0}}, Landroid/view/View;->isAttachedToWindow()Z
    move-result v3
    if-eqz v3, :cond_259
    invoke-virtual {{v0}}, Landroid/view/View;->getAlpha()F
    move-result v3
    const/4 v4, 0x0
    cmpl-float v3, v3, v4
    if-lez v3, :cond_259

    invoke-virtual {{v0}}, Landroid/view/View;->getRootView()Landroid/view/View;''')
    if any(s in text for s in ('->queueRefresh(J)V','SystemClock;->uptimeMillis()J','->postDelayed','->removeCallbacks','->last:J','0x8cL')):
        raise AssertionError('timed path survived')
    path.write_text(text,encoding='utf8')

if __name__ == '__main__':
    apply(sys.argv[1])
