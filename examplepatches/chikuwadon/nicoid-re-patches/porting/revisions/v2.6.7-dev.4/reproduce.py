"""Direct one-pass public-parent successor: unchanged accepted types + TLS scope."""
from pathlib import Path
from zipfile import ZipFile
import argparse
import importlib.util
import json
import sys
import tempfile

HERE=Path(__file__).resolve().parent
REV=HERE.parent
ROOT=REV.parents[1]
VERSION='2.6.7-dev.4'
APPROVED='b375fdb3010ef9040e85f4c5bb114d6cf6ea13291e7c1fa8ff23a6d786da096c'
BASE='e16c11e0c0f24728af828e295d265ae5c584ddf6afe7d4ab9606f0035b9d2063'
PREV=REV/'v2.6.7-dev.3'
def load_previous():
    spec=importlib.util.spec_from_file_location('accepted2673_source',PREV/'reproduce.py')
    m=importlib.util.module_from_spec(spec)
    sys.path.insert(0,str(PREV))
    try:spec.loader.exec_module(m)
    finally:sys.path.pop(0)
    return m
r=load_previous()
need,sha,run=r.need,r.sha,r.run

def reviewed():
    import re
    c=json.loads((HERE/'display-contract.json').read_text(),object_pairs_hook=r.prior.unique)
    need(set(c)=={'schema','version','public_parent','approved_parent','display_sha256'} and
         type(c['schema']) is int and c['schema']==1 and c['version']==VERSION and
         c['public_parent']==BASE and c['approved_parent']==APPROVED and
         re.fullmatch('[0-9a-f]{64}',c['display_sha256']),'wrong reviewed successor display')
    data=r.lock()
    data['owners']['helper'][r.TAG]['expected']=c['display_sha256']
    return data

def lock():
    import re
    c=json.loads((HERE/'candidate.json').read_text(),object_pairs_hook=r.prior.unique)
    need(set(c)=={'schema','version','approved_parent','public_parent','raw','mpp','bytes','changed_members'} and
         type(c['schema']) is int and c['schema']==1 and c['version']==VERSION and
         c['approved_parent']==APPROVED and c['public_parent']==BASE and
         all(re.fullmatch('[0-9a-f]{64}',c[n]) for n in ('raw','mpp')) and
         type(c['bytes']) is int and 0<c['bytes']<=128*1024*1024,'bad successor output lock')
    previous=json.loads((PREV/'candidate.json').read_text(),object_pairs_hook=r.prior.unique)
    need(c['changed_members']==previous['changed_members'],'unexpected cumulative archive scope')
    return c

def build(base,cache,out,initial=False):
    need(out.resolve()==out and not out.exists() and not out.is_relative_to(cache),'unsafe successor output')
    with tempfile.TemporaryDirectory(dir=out.parent) as t:
        w=Path(t);raw=w/'current.raw.mpp'
        changed=r.raw(base,cache,w,raw,reviewed(),version=VERSION,display_patch=HERE/'display.patch',
                      tls_change=HERE/'tls/change.py')
        rawpin=sha(raw);c={} if initial else lock()
        need(initial or (rawpin==c['raw'] and changed==c['changed_members']),'unexpected successor raw/scope')
        pack=REV/'v2.6.4-dev.19'
        kwargs={} if initial else dict(parent=base,parent_sha=BASE,output_sha=c['mpp'])
        r.module('pack2674',pack/'reproduce.py').pack(pack,cache,raw,rawpin,out,**kwargs)
        need(initial or (sha(out)==c['mpp'] and out.stat().st_size==c['bytes']),'unexpected successor bytes')
        with ZipFile(raw) as a,ZipFile(out) as b:
            need(a.namelist()==b.namelist() and all(a.read(n)==b.read(n) for n in a.namelist()),'final encoding changed payload')
        print('raw',rawpin,'mpp',sha(out),out.stat().st_size,'changed',json.dumps(changed),flush=True)

if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__)
    for n in ('base','cache','output'):p.add_argument('--'+n,type=Path,required=True)
    p.add_argument('--initialize',action='store_true',help='local reviewed digest establishment only')
    a=p.parse_args();build(a.base.resolve(),a.cache.resolve(),a.output.absolute(),a.initialize)
