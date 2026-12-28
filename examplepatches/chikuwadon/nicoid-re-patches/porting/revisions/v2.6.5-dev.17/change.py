"""Keep all existing runtime owners; update only the fixed version label before exact Java overlays."""
from pathlib import Path
def apply(old,working):
    rel='e/e/a/PatchVersion237.smali';a=old['helper']/rel;b=working['helper']/rel
    text=a.read_text();key='    const-string v0, "2.6.5-dev.16"'
    if text.count(key)!=1:raise ValueError('unexpected parent version')
    b.parent.mkdir(parents=True,exist_ok=True);b.write_text(text.replace(key,key.replace('dev.16','dev.17')))
