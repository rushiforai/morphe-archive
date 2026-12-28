from pathlib import Path
import re
def once(s,a,b):
    if s.count(a)!=1: raise ValueError('anchor mismatch: '+a)
    return s.replace(a,b,1)
def change(root):
    h=root/'HoldSpeed.smali'
    s=h.read_text()
    for reg,activity in [('v2','p0'),('v0','p1')]:
        s=once(s,f'    const-string {reg}, "v"\n\n    invoke-static {{{activity}, {reg}}}, Le/e/a/PlaybackSession;->get(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/Object;',f'    invoke-static {{{activity}}}, Le/e/a/PlayerGestures219;->owner(Landroid/app/Activity;)Ljava/lang/Object;')
    s=once(s,'    invoke-static {p0}, Le/e/a/PlayerGestures219;->owner(Landroid/app/Activity;)Ljava/lang/Object;\n\n    move-result-object v2\n\n    const-string v4, "a0"','    invoke-static {p0}, Le/e/a/PlayerGestures219;->owner(Landroid/app/Activity;)Ljava/lang/Object;\n\n    move-result-object v2\n\n    if-eqz v2, :cond_db\n\n    const-string v4, "a0"')
    h.write_text(s)
    p=root/'SettingsValueStyle246.smali'
    s=p.read_text(); m=re.search(r'(?ms)^\.method public static bind\(Landroid/preference/PreferenceActivity;\)V\n.*?^\.end method$',s)
    if not m:raise ValueError('bind method absent')
    b=m.group()
    b=once(b,'    .registers 6','    .registers 7')
    b=once(b,'    move-result-object v0\n\n    if-eqz v0, :cond_45','    move-result-object v5\n\n    if-eqz v5, :cond_45\n\n    invoke-virtual {p0}, Landroid/widget/ListView;->isLayoutRequested()Z\n\n    move-result v0\n\n    if-nez v0, :cond_45')
    b=once(b,'    add-int v2, v0, v1\n\n    invoke-virtual {p0, v2}, Landroid/widget/ListView;->getItemAtPosition(I)Ljava/lang/Object;\n\n    move-result-object v2','''    add-int v2, v0, v1

    if-ltz v2, :cond_45

    invoke-virtual {p0}, Landroid/widget/ListView;->getAdapter()Landroid/widget/ListAdapter;

    move-result-object v3

    if-ne v3, v5, :cond_45

    invoke-interface {v5}, Landroid/widget/ListAdapter;->getCount()I

    move-result v3

    if-ge v2, v3, :cond_45

    :try_start_bind_item
    invoke-virtual {p0, v2}, Landroid/widget/ListView;->getItemAtPosition(I)Ljava/lang/Object;

    move-result-object v2
    :try_end_bind_item
    .catch Ljava/lang/IndexOutOfBoundsException; {:try_start_bind_item .. :try_end_bind_item} :catch_bind_item''')
    b=once(b,'    move-result-object v3\n\n    .line 292','    move-result-object v3\n\n    if-eqz v3, :cond_45\n\n    .line 292')
    b=once(b,'    :cond_45\n    return-void\n.end method','    :cond_45\n    return-void\n\n    :catch_bind_item\n    move-exception v0\n\n    return-void\n.end method')
    p.write_text(s[:m.start()]+b+s[m.end():])
    p=root/'PatchVersion237.smali';p.write_text(once(p.read_text(),'const-string v0, "2.6.5-dev.1"','const-string v0, "2.6.5-dev.2"'))
if __name__=='__main__':
    import sys
    change(Path(sys.argv[1]))
