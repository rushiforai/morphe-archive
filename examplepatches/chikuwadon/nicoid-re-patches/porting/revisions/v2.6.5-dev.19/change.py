"""Fixed version plus separately reviewed cache and quality presentation owner anchors."""
from pathlib import Path
def apply(old,working):
    rel='e/e/a/PatchVersion237.smali';a=old['helper']/rel;b=working['helper']/rel
    text=a.read_text();key='    const-string v0, "2.6.5-dev.18"'
    if text.count(key)!=1:raise ValueError('unexpected parent version')
    b.parent.mkdir(parents=True,exist_ok=True);b.write_text(text.replace(key,key.replace('dev.18','dev.19')))
    import shutil
    from quality_change import HELPER,TLS,apply as quality
    for part,names in (('helper',HELPER),('tls',TLS)):
        for name in names:
            rel=Path('e/e/a')/(name+'.smali');dest=working[part]/rel
            dest.parent.mkdir(parents=True,exist_ok=True);shutil.copyfile(old[part]/rel,dest)
    quality(working['helper'],working['tls'])
    from cache_change import OWNED,NATIVE,apply as cache,change_native
    for part,names,prefix in (('helper',OWNED,Path('e/e/a')),('native',NATIVE,Path('com/sauzask/nicoid'))):
        for name in names:
            rel=prefix/(name+'.smali');dest=working[part]/rel
            if dest.exists():raise ValueError('conflicting owner '+str(rel))
            dest.parent.mkdir(parents=True,exist_ok=True);shutil.copyfile(old[part]/rel,dest)
    cache(working['helper']);change_native(working['native'])
