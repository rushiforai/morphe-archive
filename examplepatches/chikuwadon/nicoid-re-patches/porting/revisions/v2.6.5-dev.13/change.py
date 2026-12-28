"""Only exact reviewed instructions in non-Java-owned application classes."""
from pathlib import Path
import shutil
def edit(root,owner,transform):
    p=root[0]/(owner+'.smali');q=root[1]/(owner+'.smali')
    if q.exists():raise ValueError('duplicate transformation owner '+owner)
    s=p.read_text();t=transform(s)
    if t==s:raise ValueError('no expected transformation '+owner)
    q.parent.mkdir(parents=True,exist_ok=True);q.write_text(t)
def version(s):
    a='    const-string v0, "2.6.5-dev.12"'
    if s.count(a)!=1:raise ValueError('unexpected version method')
    return s.replace(a,a.replace('dev.12','dev.13'))
def apply(old,working):
    edit((old['helper'],working['helper']),'e/e/a/PatchVersion237',version)
    # TLS hooks are applied only to copies of the exact activated member.
    import tls_change
    for owner in tls_change.OWNED:
        p=old['tls']/(owner+'.smali');q=working['tls']/(owner+'.smali')
        if q.exists():raise ValueError('duplicate TLS transformation '+owner)
        q.parent.mkdir(parents=True,exist_ok=True);shutil.copyfile(p,q)
    tls_change.apply(working['tls'])
