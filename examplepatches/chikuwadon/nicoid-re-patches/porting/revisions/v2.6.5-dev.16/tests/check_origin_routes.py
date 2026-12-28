"""The native result owner is acquired from each real original click, not a touch heuristic."""
from pathlib import Path
from types import SimpleNamespace
import re,sys
old,work=map(Path,sys.argv[1:3])
target='Le/e/a/MenuOrigin265;->install(Landroid/view/View;Landroid/view/View$OnClickListener;)V'
def methods(p):return dict((m[1].split()[-1],m[0]) for m in re.finditer(r'^\.method ([^\n]+)\n[\s\S]*?^\.end method$',p.read_text(),re.M))
scope={
 'native/com/sauzask/nicoid/NicoidVideoPlayerMenuFragment':('a(Landroid/view/LayoutInflater;Landroid/view/ViewGroup;Landroid/os/Bundle;)Landroid/view/View;',4),
 'helper/e/e/a/LocalPlaylists':('addPlayerButton256(Lcom/sauzask/nicoid/NicoidVideoPlayerMenuFragment;Landroid/widget/LinearLayout;)V',1),
 'helper/e/e/a/PlayerDownloads116':('install(Ljava/lang/Object;Landroid/app/Activity;Landroid/view/View;)V',1),
}
for owner,(sig,count) in scope.items():
 part,rel=owner.split('/',1)
 a=methods(old/part/(rel+'.smali'));b=methods(work/(part+'-work')/'after'/(rel+'.smali'))
 assert a.keys()==b.keys() and {k for k in a if a[k]!=b[k]}=={sig},owner
 body=b[sig];assert body.count(target)==count,owner
 # Restore just the six expected listener calls; all original listeners, role
 # invocations, layout, switch/register declarations, & debug labels remain.
 body=re.sub(r'^    invoke-static (\{[^}]+\}), '+re.escape(target)+r'$',r'    invoke-virtual \1, L'+('android/widget/Button' if part=='native' else 'android/view/View')+';->setOnClickListener(Landroid/view/View$OnClickListener;)V',body,flags=re.M)
 assert body==a[sig],owner
print('PASS exact real origin install scopes: 6 original click listeners; no other method change')
