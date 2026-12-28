"""Copy the exact activated owners before changing only reviewed methods."""
from pathlib import Path
import shutil,importlib.util
HERE=Path(__file__).resolve().parent
def apply(old,working):
    name='e/e/a/PatchVersion237.smali';src=old['helper']/name;dst=working['helper']/name
    s=src.read_text();a='    const-string v0, "2.6.5-dev.14"'
    if s.count(a)!=1:raise ValueError('unexpected version method')
    dst.parent.mkdir(parents=True,exist_ok=True);dst.write_text(s.replace(a,a.replace('dev.14','dev.15')))
    # Both feed owners are in the helper extension; no WebView owner is changed.
    spec=importlib.util.spec_from_file_location('feed_change',HERE/'feed_change.py');m=importlib.util.module_from_spec(spec);spec.loader.exec_module(m)
    for owner in m.OWNED:
        rel='e/e/a/'+owner+'.smali';f=old['helper']/rel;q=working['helper']/rel
        if q.exists():raise ValueError('duplicate feed transform '+owner)
        shutil.copyfile(f,q)
    m.change(working['helper']/'e/e/a')
    spec=importlib.util.spec_from_file_location('highlight_change',HERE/'highlight_change.py');m=importlib.util.module_from_spec(spec);spec.loader.exec_module(m)
    parts={'PressFeedback':'helper','MorphCommand264':'helper','PlayerPanel310':'tls'}
    if set(m.OWNED)!=set(parts):raise ValueError('unexpected highlight owner set')
    area=working['helper'].parent/'highlight-owners';area.mkdir()
    for owner,part in parts.items():
        rel='e/e/a/'+owner+'.smali'
        shutil.copyfile(old[part]/rel,area/(owner+'.smali'))
    m.apply(area)
    if {f.name for f in area.iterdir()}!={name+'.smali' for name in parts}:raise ValueError('unexpected highlight transform inventory')
    for owner,part in parts.items():
        dst=working[part]/('e/e/a/'+owner+'.smali')
        if dst.exists():raise ValueError('duplicate highlight transform '+owner)
        dst.parent.mkdir(parents=True,exist_ok=True);shutil.copyfile(area/(owner+'.smali'),dst)
