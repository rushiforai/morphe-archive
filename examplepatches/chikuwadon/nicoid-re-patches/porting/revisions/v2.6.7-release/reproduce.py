"""Prepare the exact verified dev.4 display-version promotion, never publish.

Local promotion establishes an independent accepted-version comparison.
The ordinary release-source recipe directly builds the final stable version
from the public 2.6.6 parent; it does not need any private predecessor.
"""
from pathlib import Path
from zipfile import ZipFile
import argparse
import copy
import importlib.util
import sys
import json
import re
import tempfile

HERE=Path(__file__).resolve().parent
REV=HERE.parent
ROOT=REV.parents[1]
DEV='2.6.7-dev.4'
VERSION='2.6.7'
BASE='e16c11e0c0f24728af828e295d265ae5c584ddf6afe7d4ab9606f0035b9d2063'
APPROVED='492f61dbfc34b86d054884e24dcf2af7602a19322aa36243ee7c6e4af2bbc8ad'
H='nicoid/helpers.mpe';M='META-INF/MANIFEST.MF'
TYPE='Le/e/a/PatchVersion237;'
def load_dev():
    path=REV/('v'+DEV)/'reproduce.py';sp=importlib.util.spec_from_file_location('accepted_source2673',path)
    r=importlib.util.module_from_spec(sp)
    sys.path.insert(0,str(path.parent))
    try:sp.loader.exec_module(r)
    finally:sys.path.pop(0)
    return r
accepted=load_dev()
r=accepted.r
need,sha,run=r.need,r.sha,r.run
def raw_local(cache,approved,work,out):
    need(sha(approved)==APPROVED,'unverified accepted MPP')
    cp=r.ensure(cache);tool=work/'tool';tool.mkdir()
    run('java','-jar',cache/'deps/ecj.jar','-17','-nowarn','-proc:none','-cp',cp,'-d',tool,
        REV/'v2.6.3-dev.9/OverlayDex9.java')
    with ZipFile(approved) as z:
        need(len(z.namelist())==154==len(set(z.namelist())) and z.testzip() is None,'approved archive structure')
        h=work/'helper.dex';h.write_bytes(z.read(H))
        need(h.read_bytes()[:8]==b'dex\n039\0','helper format')
        old=work/'old'
        run('java','-Xmx600m','-cp',cp,r.BAK,'d','-a','28','-j','3',h,'-o',old)
        rel=Path(TYPE[1:-1]+'.smali');src=old/rel
        need(sha(src)==accepted.reviewed()['owners']['helper'][TYPE]['expected'],'accepted display type drift')
        text=src.read_text(encoding='utf-8')
        needle='"'+DEV+'"'
        need(text.count(needle)==1,'ambiguous display version')
        target=work/'donor'/rel;target.parent.mkdir(parents=True)
        target.write_text(text.replace(needle,'"'+VERSION+'"'),encoding='utf-8')
        expected=sha(target)
        area=work/'overlay';area.mkdir()
        helper=r.prior.engine.dex_set(h,old,area,work/'donor',{TYPE},set(),cp,tool)
        need(sha(area/'after'/rel)==expected,'promotion not literal-only')
        need(int.from_bytes(helper[88:92],'little')<=65536-8192,'helper method reserve')
        manifest=z.read(M);a=('\r\nVersion: '+DEV+'\r\n').encode()
        need(manifest.count(a)==1,'wrong accepted manifest version')
        changes={H:helper,M:manifest.replace(a,('\r\nVersion: '+VERSION+'\r\n').encode())}
        with ZipFile(out,'x') as result:
            result.comment=z.comment
            for i in z.infolist():
                result.writestr(copy.copy(i),changes[i.filename] if i.filename in changes else z.read(i),compresslevel=9)
        with ZipFile(out) as result:
            need(z.namelist()==result.namelist() and result.testzip() is None and
                 {n for n in z.namelist() if z.read(n)!=result.read(n)}=={H,M},'nonversion promotion change')
    print('STABLE DISPLAY SHA',expected,flush=True)
    return expected

def pack(cache,source,rawpin,out,*,parent=None,parent_sha=None,mpp=None):
    tool=REV/'v2.6.4-dev.19'
    kwargs={} if mpp is None else dict(parent=parent,parent_sha=parent_sha,output_sha=mpp)
    r.module('stable267_compress',tool/'reproduce.py').pack(tool,cache,source,rawpin,out,**kwargs)

def promote_local(cache,approved,out,initial=False):
    need(out.resolve()==out and not out.exists() and not out.is_relative_to(cache),'unsafe local output')
    with tempfile.TemporaryDirectory(dir=out.parent) as tmp:
        work=Path(tmp);source=work/'promotion.raw.mpp'
        display=raw_local(cache,approved,work,source);rawpin=sha(source)
        if initial:pack(cache,source,rawpin,out)
        else:
            c=lock();need(display==c['display_sha256'] and rawpin==c['raw'],'local promotion pin drift')
            pack(cache,source,rawpin,out,parent=approved,parent_sha=APPROVED,mpp=c['mpp'])
            need(sha(out)==c['mpp'],'stable MPP pin drift')
        print('STABLE RAW SHA',rawpin,'STABLE MPP SHA',sha(out),'BYTES',out.stat().st_size,flush=True)

def lock():
    c=json.loads((HERE/'candidate.json').read_text(),object_pairs_hook=r.prior.unique)
    need(set(c)=={'schema','version','approved_parent','public_parent','display_sha256','raw','mpp','bytes','changed_members'} and
         type(c['schema']) is int and c['schema']==1 and c['approved_parent']==APPROVED and
         c['version']==VERSION and c['public_parent']==BASE and
         all(isinstance(c[k],str) and re.fullmatch('[0-9a-f]{64}',c[k]) for k in ('display_sha256','raw','mpp')) and
         type(c['bytes']) is int and 0<c['bytes']<=128*1024*1024,'stable contract identity')
    prior=json.loads((REV/('v'+DEV)/'candidate.json').read_text(),object_pairs_hook=r.prior.unique)
    need(c['changed_members']==prior['changed_members'],'release changed-member scope differs')
    need((HERE/'stable.sha256').read_text()==c['mpp']+'  patches-'+VERSION+'.mpp\n' and
         (HERE/'raw.sha256').read_text()==c['raw']+'  patches-'+VERSION+'.raw.mpp\n','independent release pin mismatch')
    return c

def reviewed():
    c=lock();data=accepted.reviewed()
    # All non-display owners retain their independently reviewed dev.4
    # effective definition; the sole different expected digest is the
    # literal-only promotion result independently measured above.
    data['owners']['helper'][TYPE]['expected']=c['display_sha256']
    return data

def build(base,cache,out):
    c=lock()
    need(out.resolve()==out and not out.exists() and not out.is_relative_to(cache),'unsafe stable output')
    with tempfile.TemporaryDirectory(dir=out.parent) as tmp:
        work=Path(tmp);source=work/'current.raw.mpp'
        changes=r.raw(base,cache,work,source,reviewed(),version=VERSION,display_patch=HERE/'display.patch',tls_change=REV/('v'+DEV)/'tls/change.py')
        need(sha(source)==c['raw'] and changes==c['changed_members'],'direct source differs from independent version promotion')
        pack(cache,source,c['raw'],out,parent=base,parent_sha=BASE,mpp=c['mpp'])
        need(sha(out)==c['mpp'] and out.stat().st_size==c['bytes'],'stable candidate differs from independent promotion')
        with ZipFile(source) as a,ZipFile(out) as b:
            need(a.namelist()==b.namelist() and all(a.read(n)==b.read(n) for n in a.namelist()),'stable encoding changed payload')
    print('PASS one-pass public-source stable bytes match independent approved-version promotion',sha(out),flush=True)

if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument('--cache',required=True,type=Path)
    p.add_argument('--output',required=True,type=Path)
    g=p.add_mutually_exclusive_group(required=True);g.add_argument('--base-dev4',type=Path);g.add_argument('--public-base',type=Path)
    p.add_argument('--initialize',action='store_true',help='local exact approved-candidate promotion only')
    a=p.parse_args()
    if a.base_dev4:promote_local(a.cache.resolve(),a.base_dev4.resolve(),a.output.absolute(),a.initialize)
    else:
        need(not a.initialize,'initial digest must come from independent approved-candidate promotion')
        build(a.public_base.resolve(),a.cache.resolve(),a.output.absolute())
