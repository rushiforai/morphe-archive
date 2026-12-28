"""Audited app-payload repairs; exact parent method anchors."""
OWNED={'SelectionSurface263','PatchVersion237'}

def once(s,a,b):
    if s.count(a)!=1: raise ValueError('anchor mismatch: '+a)
    return s.replace(a,b,1)

def change(root):
    def edit(n,fn):
        p=root/(n+'.smali');p.write_text(fn(p.read_text()))
    def surface(s):
        # Ignore and release a swipe-source that belongs to a different root.
        anchor='    if-eqz v1, :cond_11\n\n    return-object v0\n'
        return once(s,anchor,'    if-eqz v1, :cond_11\n\n    invoke-virtual {v0}, Landroid/view/View;->getRootView()Landroid/view/View;\n\n    move-result-object v1\n\n    iget-object v2, p0, Le/e/a/SelectionSurface263;->row:Landroid/view/View;\n\n    invoke-virtual {v2}, Landroid/view/View;->getRootView()Landroid/view/View;\n\n    move-result-object v2\n\n    if-ne v1, v2, :cond_11\n\n    return-object v0\n')
    edit('SelectionSurface263',surface)
    edit('PatchVersion237',lambda s:once(s,'"2.6.5-dev.6"','"2.6.5-dev.7"'))
