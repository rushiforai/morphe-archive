"""Apply the bounded selection/tab Glass refresh to one exact baseline ClassDef."""
import hashlib
from pathlib import Path
import sys
CLASS = 'Le/e/a/SelectionSurface263;'
PIN = '08957bc84d9a3852ae025dccec4ac91bc84da4c541144e176a62842e97337596'

def apply(root):
    path = Path(root) / 'e/e/a/SelectionSurface263.smali'
    src = path.read_text(encoding='utf8')
    if hashlib.sha256(src.encode()).hexdigest()!=PIN:
        raise ValueError('unexpected SelectionSurface263 disassembly; re-audit the real base')
    def one(old,new):
        nonlocal src
        if src.count(old)!=1: raise ValueError('anchor not unique: '+old)
        src=src.replace(old,new)
    one('# interfaces','# interfaces\n.implements Ljava/lang/Runnable;')
    one('.field private dirty:Z','.field private dirty:Z\n\n.field private refreshPosted:Z')
    # Keep all old dirty/resolve bookkeeping and the remaining time calculation.
    for row,lo,hi in [('p1','v0','v1'),('v0','v3','v4')]:
        one('invoke-virtual {'+row+', '+lo+', '+hi+'}, Landroid/view/View;->postInvalidateDelayed(J)V',
            'invoke-direct {p0, '+lo+', '+hi+'}, '+CLASS+'->queueRefresh(J)V')
    # Remove now-unused row loads without changing method register allocation.
    for row,following in [('p1','invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J'),
                          ('v0','iget-wide v9, p0, '+CLASS+'->last:J')]:
        one('iget-object '+row+', p0, '+CLASS+'->row:Landroid/view/View;\n\n    '+following,following)
    # An explicit binding never falls back to a different list in the other pane.
    # isShown includes ancestor visibility. The existing allowed() still enforces
    # attach/hardware/secure-window and the later stages enforce clipping/static-tree.
    one('check-cast v0, Landroid/view/View;\n\n    goto :goto_79',
        '''check-cast v0, Landroid/view/View;
    invoke-virtual {v0}, Landroid/view/View;->isShown()Z
    move-result v1
    if-nez v1, :goto_79
    const/4 v0, 0x0
    goto :goto_79''')
    one('.method stop()V\n    .registers 2',
        '''.method stop()V
    .registers 2
    iget-boolean v0, p0, Le/e/a/SelectionSurface263;->refreshPosted:Z
    if-eqz v0, :noQueuedRefresh
    iget-object v0, p0, Le/e/a/SelectionSurface263;->row:Landroid/view/View;
    invoke-virtual {v0, p0}, Landroid/view/View;->removeCallbacks(Ljava/lang/Runnable;)Z
    const/4 v0, 0x0
    iput-boolean v0, p0, Le/e/a/SelectionSurface263;->refreshPosted:Z
    :noQueuedRefresh''')
    src += '''
# UI-thread only: at most one trailing callback per visible drawable. No per-event object.
.method private queueRefresh(J)V
    .registers 5
    iget-boolean v0, p0, Le/e/a/SelectionSurface263;->refreshPosted:Z
    if-nez v0, :end
    iget-object v0, p0, Le/e/a/SelectionSurface263;->row:Landroid/view/View;
    invoke-virtual {v0}, Landroid/view/View;->isShown()Z
    move-result v1
    if-eqz v1, :end
    invoke-virtual {v0, p0, p1, p2}, Landroid/view/View;->postDelayed(Ljava/lang/Runnable;J)Z
    move-result v1
    iput-boolean v1, p0, Le/e/a/SelectionSurface263;->refreshPosted:Z
    :end
    return-void
.end method

.method public run()V
    .registers 3
    const/4 v0, 0x0
    iput-boolean v0, p0, Le/e/a/SelectionSurface263;->refreshPosted:Z
    iget-object v0, p0, Le/e/a/SelectionSurface263;->row:Landroid/view/View;
    invoke-virtual {v0}, Landroid/view/View;->getBackground()Landroid/graphics/drawable/Drawable;
    move-result-object v1
    if-eq v1, p0, :owned
    invoke-virtual {p0}, Le/e/a/SelectionSurface263;->stop()V
    return-void
    :owned
    iget-boolean v1, p0, Le/e/a/SelectionSurface263;->dirty:Z
    if-eqz v1, :end
    invoke-virtual {v0}, Landroid/view/View;->isShown()Z
    move-result v1
    if-eqz v1, :end
    invoke-virtual {v0}, Landroid/view/View;->invalidate()V
    :end
    return-void
.end method
'''
    path.write_text(src,encoding='utf8')

if __name__=='__main__': apply(sys.argv[1])
