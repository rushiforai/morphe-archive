"""Copy the exact activated owners before changing only reviewed methods."""
from pathlib import Path
import shutil,importlib.util
HERE=Path(__file__).resolve().parent
def apply(old,working):
    name='e/e/a/PatchVersion237.smali';src=old['helper']/name;dst=working['helper']/name
    s=src.read_text();a='    const-string v0, "2.6.5-dev.13"'
    if s.count(a)!=1:raise ValueError('unexpected version method')
    dst.parent.mkdir(parents=True,exist_ok=True);dst.write_text(s.replace(a,a.replace('dev.13','dev.14')))
    for module,part in (('queue_change','helper'),('web_change','tls')):
        spec=importlib.util.spec_from_file_location(module,HERE/(module+'.py'));m=importlib.util.module_from_spec(spec);spec.loader.exec_module(m)
        for owner in m.OWNED:
            owner=owner if '/' in owner else 'e/e/a/'+owner
            p=old[part]/(owner+'.smali');q=working[part]/(owner+'.smali')
            if q.exists():raise ValueError('duplicate transform '+owner)
            q.parent.mkdir(parents=True,exist_ok=True);shutil.copyfile(p,q)
        m.apply(working[part])
