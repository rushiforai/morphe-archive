"""Check the essential public linkage and video-menu entry points in the assembled release inputs."""
from pathlib import Path
import re, sys
root=Path(sys.argv[1])
def read(layer,name):
    return (root/layer/(name+'.smali')).read_text()
def contains(text,key,n=1):
    if text.count(key)!=n:
        raise SystemExit(f'Expected {n} occurrence(s) of {key}')
a=read('helpers','e/e/a/ListActions')
v=read('helpers','e/e/a/VideoMenu274')
p=read('helpers','e/e/a/LocalPlaylists')
lf=read('delta','com/sauzask/nicoid/NicoidVideoListFragment')
pm=read('delta','com/sauzask/nicoid/NicoidVideoPlayerMenuFragment')
sig='bindHistoryMylist257(Le/e/a/b0;Le/e/a/b1;)V'
contains(a,'.class public final Le/e/a/ListActions;')
contains(a,'.method public static '+sig)
contains(a,'Le/e/a/VideoMenu274;->'+sig)
contains(lf,'Le/e/a/ListActions;->'+sig)
contains(lf,'Le/e/a/VideoMenu274;->'+sig,0)
contains(v,'.class final Le/e/a/VideoMenu274;')
contains(v,'Le/e/a/b1;->a(Ljava/lang/String;)V')
contains(v,'Le/e/a/b1;->b(Ljava/lang/String;)V')
contains(p,'.class public final Le/e/a/LocalPlaylists;')
contains(pm,'Le/e/a/LocalPlaylists;->addPlayerButton256')
assert pm.index('NicoidVideoPlayerMenuFragment$j;-><init>') < pm.index('LocalPlaylists;->addPlayerButton256') < pm.index('NicoidVideoPlayerMenuFragment$k;-><init>'), 'Wrong playback menu action placement'
contains(read('helpers','e/e/a/ModernShorts'),'"v2.5.6 @chikuwadon"',2)
contains(read('helpers','e/e/a/PatchVersion237'),'"2.5.6"')
print('Verified patch version, public startup bridge, and existing history/playback routes')
