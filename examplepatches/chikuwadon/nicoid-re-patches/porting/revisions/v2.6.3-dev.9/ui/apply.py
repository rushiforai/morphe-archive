#!/usr/bin/env python3
"""Prevent live selection's two weak-key caches retaining their own keys.
Input: disassembled helpers.mpe from audited dev.8. No additional type.
"""
import sys
from pathlib import Path
def apply(root):
    p=Path(root)/'e/e/a/BulkSelection.smali'
    s=p.read_text()
    def rep(old,new):
        nonlocal s
        assert s.count(old)==1, f'old anchor missing or ambiguous: {old}'
        s=s.replace(old,new)
    rep('"Landroid/app/Activity;",\n            "Ljava/lang/Object;",\n            ">;"',
        '"Landroid/app/Activity;",\n            "Ljava/lang/ref/WeakReference<",\n            "Ljava/lang/Object;",\n            ">;>;"')
    rep('"Ljava/lang/Object;",\n            "Landroid/widget/LinearLayout;",\n            ">;"',
        '"Ljava/lang/Object;",\n            "Ljava/lang/ref/WeakReference<",\n            "Landroid/widget/LinearLayout;",\n            ">;>;"')
    rep('invoke-interface {v2, p0, v1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;\n\n    sget-object v1, Le/e/a/BulkSelection;->ACTIVE:',
        'invoke-static {v2, p0, v1}, Le/e/a/BulkSelection;->weakPut9(Ljava/util/Map;Ljava/lang/Object;Ljava/lang/Object;)V\n\n    sget-object v1, Le/e/a/BulkSelection;->ACTIVE:')
    rep('invoke-interface {v1, v0, p0}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;\n\n    invoke-virtual {v0}, Landroid/app/Activity;->invalidateOptionsMenu()V',
        'invoke-static {v1, v0, p0}, Le/e/a/BulkSelection;->weakPut9(Ljava/util/Map;Ljava/lang/Object;Ljava/lang/Object;)V\n\n    invoke-virtual {v0}, Landroid/app/Activity;->invalidateOptionsMenu()V')
    rep('invoke-interface {v0, v1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;\n\n    move-result-object v2\n\n    if-ne v2, p0, :cond_3a',
        'invoke-static {v0, v1}, Le/e/a/BulkSelection;->weakGet9(Ljava/util/Map;Ljava/lang/Object;)Ljava/lang/Object;\n\n    move-result-object v2\n\n    if-ne v2, p0, :cond_3a')
    rep('invoke-interface {v0, p0}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;\n\n    move-result-object p0\n\n    check-cast p0, Landroid/widget/LinearLayout;',
        'invoke-static {v0, p0}, Le/e/a/BulkSelection;->weakGet9(Ljava/util/Map;Ljava/lang/Object;)Ljava/lang/Object;\n\n    move-result-object p0\n\n    check-cast p0, Landroid/widget/LinearLayout;')
    s+='''\n\n.method private static weakPut9(Ljava/util/Map;Ljava/lang/Object;Ljava/lang/Object;)V
    .registers 4
    new-instance v0, Ljava/lang/ref/WeakReference;
    invoke-direct {v0, p2}, Ljava/lang/ref/WeakReference;-><init>(Ljava/lang/Object;)V
    invoke-interface {p0, p1, v0}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    return-void
.end method

.method private static weakGet9(Ljava/util/Map;Ljava/lang/Object;)Ljava/lang/Object;
    .registers 3
    invoke-interface {p0, p1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;
    move-result-object v0
    check-cast v0, Ljava/lang/ref/WeakReference;
    if-eqz v0, :missing9
    invoke-virtual {v0}, Ljava/lang/ref/WeakReference;->get()Ljava/lang/Object;
    move-result-object v0
    :missing9
    return-object v0
.end method
'''
    p.write_text(s)
if __name__=='__main__': apply(sys.argv[1])
