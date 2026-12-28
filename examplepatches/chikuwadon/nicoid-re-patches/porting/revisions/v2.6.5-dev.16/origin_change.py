"""Exact real listener registration for all six result-bearing menu rows."""
from pathlib import Path
import re
OWNED=('com/sauzask/nicoid/NicoidVideoPlayerMenuFragment','LocalPlaylists','PlayerDownloads116')
TARGET='Le/e/a/MenuOrigin265;->install(Landroid/view/View;Landroid/view/View$OnClickListener;)V'
def method(root,owner,sig,change):
    p=Path(root)/((owner if '/' in owner else 'e/e/a/'+owner)+'.smali');s=p.read_text()
    pat=re.compile(r'^\.method (?:[^\n]+ )?'+re.escape(sig)+r'\n[\s\S]*?^\.end method$',re.M);sites=list(pat.finditer(s))
    if len(sites)!=1:raise ValueError((owner,sig,len(sites)))
    match=sites[0];old=match.group(0);new=change(old)
    if old==new:raise ValueError('unchanged listener '+owner)
    p.write_text(s[:match.start()]+new+s[match.end():])
def once(s,a,b):
    if s.count(a)!=1:raise ValueError('wrong origin anchor '+a)
    return s.replace(a,b)
def replace(s,pre,registers,parent):
    old='    invoke-virtual '+registers+', L'+parent+';->setOnClickListener(Landroid/view/View$OnClickListener;)V'
    new='    invoke-static '+registers+', '+TARGET
    return once(s,pre+'\n\n'+old,pre+'\n\n'+new)
def native(s):
    # CACHE e, MYLIST i, WATCHLATER j, COPY b. Keep every other native listener.
    for n,listener,view in (('e','p2','v2'),('i','v0','p2'),('j','v0','p2'),('b','v0','p2')):
        owner='Lcom/sauzask/nicoid/NicoidVideoPlayerMenuFragment'
        pre='    invoke-direct {'+listener+', p0}, '+owner+'$'+n+';-><init>('+owner+';)V'
        s=replace(s,pre,'{'+view+', '+listener+'}','android/widget/Button')
    return s
def apply(root):
    method(root,OWNED[0],'a(Landroid/view/LayoutInflater;Landroid/view/ViewGroup;Landroid/os/Bundle;)Landroid/view/View;',native)
    method(root,OWNED[1],'addPlayerButton256(Lcom/sauzask/nicoid/NicoidVideoPlayerMenuFragment;Landroid/widget/LinearLayout;)V',
           lambda s:replace(s,'    iput-object v1, v2, Le/e/a/LocalPlaylists;->playerButton309:Landroid/view/View;','{v1, v2}','android/view/View'))
    method(root,OWNED[2],'install(Ljava/lang/Object;Landroid/app/Activity;Landroid/view/View;)V',
           lambda s:replace(s,'    invoke-direct {v4, p0, p1}, Le/e/a/PlayerDownloads116$0;-><init>(Ljava/lang/Object;Landroid/app/Activity;)V','{v3, v4}','android/view/View'))
