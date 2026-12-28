"""Fixed version plus exact central playback controller changes only."""
from pathlib import Path
def apply(old,working):
    rel='e/e/a/PatchVersion237.smali';a=old['helper']/rel;b=working['helper']/rel
    text=a.read_text();key='    const-string v0, "2.6.5-dev.17"'
    if text.count(key)!=1:raise ValueError('unexpected parent version')
    b.parent.mkdir(parents=True,exist_ok=True);b.write_text(text.replace(key,key.replace('dev.17','dev.18')))
    from player_change import OWNED, modify
    import shutil
    for name in OWNED:
        f=Path('e/e/a')/(name+'.smali');dest=working['helper']/f
        dest.parent.mkdir(parents=True,exist_ok=True);shutil.copyfile(old['helper']/f,dest)
    modify(working['helper'])
