from pathlib import Path
import hashlib,re

def change(root):
    p=root/'PlayerGestures219.smali'
    s=p.read_text()
    m=re.search(r'(?ms)^\.method public static inlineTouch\(Landroid/app/Activity;Landroid/view/MotionEvent;\)Z\n.*?^\.end method$',s)
    if not m: raise ValueError('inline route absent')
    # Preserve the old method's exact anchor and reject unexpected parent input.
    if hashlib.sha256(m.group().encode()).hexdigest()!=OLD: raise ValueError('inline route anchor')
    b=m.group()
    b=b.replace('if-eqz v2, :cond_35','if-eqz v2, :stop_native')
    b=b.replace('    invoke-virtual {p1}, Landroid/view/MotionEvent;->getActionMasked()I', '''    invoke-static {p0}, Le/e/a/HoldSpeed;->cancelling(Landroid/app/Activity;)Z

    move-result v1

    if-nez v1, :cond_35

    invoke-virtual {p1}, Landroid/view/MotionEvent;->getActionMasked()I''',1)
    b=b.replace('if-nez v1, :cond_32','if-nez v1, :stop_tap')
    b=b.replace('if-nez v1, :cond_36','if-nez v1, :stop_claimed',1)
    b=b.replace('    :cond_26\n', '''    :cond_26
    invoke-static {p0, p1}, Le/e/a/TabDrawerLayer266;->blockGesture(Landroid/app/Activity;Landroid/view/MotionEvent;)Z

    move-result v1

    if-nez v1, :stop_skip

    invoke-static {p0, p1}, Le/e/a/UndoNotice271;->blocks(Landroid/app/Activity;Landroid/view/MotionEvent;)Z

    move-result v1

    if-nez v1, :stop_skip

    invoke-static {p0}, Le/e/a/PlaybackTransfer221;->retaining(Landroid/app/Activity;)Z

    move-result v1

    if-nez v1, :stop_skip

    invoke-static {p0}, Le/e/a/ModernShorts;->active(Landroid/app/Activity;)Z

    move-result v1

    if-nez v1, :stop_skip

    invoke-static {p0, p1}, Le/e/a/HoldSpeed;->touch(Landroid/app/Activity;Landroid/view/MotionEvent;)Z

    move-result v1

    if-nez v1, :claimed_hold

    goto :other_gestures

    :stop_skip
    invoke-static {p0}, Le/e/a/HoldSpeed;->stop(Landroid/app/Activity;)V

    :other_gestures
''')
    b=b.replace('if-nez v1, :cond_36','if-nez v1, :other_claimed')
    b=b.replace('    :cond_36\n    return v1', '''    :stop_native
    invoke-static {p0}, Le/e/a/HoldSpeed;->stop(Landroid/app/Activity;)V

    return v0

    :stop_tap
    invoke-static {p0}, Le/e/a/HoldSpeed;->stop(Landroid/app/Activity;)V

    goto :cond_32

    :stop_claimed
    invoke-static {p0}, Le/e/a/HoldSpeed;->stop(Landroid/app/Activity;)V

    return v1

    :other_claimed
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getActionMasked()I

    move-result v2

    if-nez v2, :claimed_hold

    invoke-static {p0}, Le/e/a/HoldSpeed;->stop(Landroid/app/Activity;)V

    :claimed_hold
    return v1''')
    p.write_text(s[:m.start()]+b+s[m.end():])
    p=root/'PatchVersion237.smali'
    s=p.read_text()
    if s.count('const-string v0, "2.6.5-dev.2"')!=1: raise ValueError('version anchor')
    p.write_text(s.replace('const-string v0, "2.6.5-dev.2"','const-string v0, "2.6.5-dev.3"'))

OLD = '8b299719cfe67af6af806be7051b7a50fd77607e9cbda5f617f0ede0f16f0559'
