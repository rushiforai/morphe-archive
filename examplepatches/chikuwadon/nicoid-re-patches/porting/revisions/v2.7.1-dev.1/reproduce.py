"""Build the comment-only search correction from the verified public stable."""
import argparse, copy, json, os, shutil, sys, tempfile
from pathlib import Path
from zipfile import ZipFile
HERE=Path(__file__).resolve().parent
REV=HERE.parent
ROOT=REV.parents[1]
sys.path.insert(0,str(REV/'v2.6.7-dev.1'))
import importlib.util
def module(name,path):
    spec=importlib.util.spec_from_file_location(name,path)
    result=importlib.util.module_from_spec(spec);spec.loader.exec_module(result)
    return result
prior=module('prior267',REV/'v2.6.7-dev.1/reproduce.py')
need,sha,run,census=prior.need,prior.sha,prior.run,prior.census
BASE='50c7e03741af8ee0f913411c3b568aa4e8e040c969a681be8ca60a278a9410e7'
BYTES=11681223
VERSION='2.7.1-dev.1'
H='nicoid/helpers.mpe';M='META-INF/MANIFEST.MF'
OLD='2.7.0'
OWNER='Le/e/a/CommentSearch268;'
NESTED='Le/e/a/CommentSearch268$TextOf;'
UI='Le/e/a/CommentSearchUi268;'
VER='Le/e/a/PatchVersion237;'
OWNERS={OWNER,UI,VER}
MEMBERS={H,M}
BAK=prior.BAK
def read_helper(path,area,cp):
    with ZipFile(path) as z:
        need(z.testzip() is None and len(z.namelist())==len(set(z.namelist())),'bad archive')
        dex=area/'helper.dex';dex.write_bytes(z.read(H))
    root=area/'before'
    api={'035':'23','037':'24','038':'26','039':'28'}[dex.read_bytes()[4:7].decode()]
    run('java','-Xmx600m','-cp',cp,BAK,'d','-a',api,'-j','3',dex,'-o',root)
    return root,dex
def compile_sources(cache,work,javac=None):
    out=work/'compiled';out.mkdir();abi=work/'compiler-only';abi.mkdir()
    prefix=[javac,'-source','8','-target','8'] if javac else ['java','-jar',cache/'deps/ecj.jar','-8','-nowarn']
    run(*prefix,'-g:none','-encoding','UTF-8','-proc:none','-d',abi,HERE/'compile-only/e/e/a/FeedLocalSearch259.java')
    run(*prefix,'-g:none','-encoding','UTF-8','-proc:none','-cp',os.pathsep.join(map(str,(abi,cache/'deps/api28.jar'))),'-d',out,HERE/'java/e/e/a/CommentSearch268.java')
    return out,abi
def raw(base,cache,work,out):
    need(base.stat().st_size==BYTES and sha(base)==BASE,'wrong public parent')
    cp=prior.ensure(cache)
    root,dex=read_helper(base,work,cp)
    tool=work/'tool';tool.mkdir()
    run('java','-jar',cache/'deps/ecj.jar','-17','-nowarn','-proc:none','-cp',cp,'-d',tool,REV/'v2.6.3-dev.9/OverlayDex9.java')
    compiled,abi=compile_sources(cache,work)
    jar=work/'real-source.jar';prior.engine.jar_folder(compiled,jar)
    d8=work/'d8';d8.mkdir()
    run('java','-Xmx640m','-cp',cache/'deps/r8.jar','com.android.tools.r8.D8','--release','--min-api','26','--lib',cache/'deps/api28.jar','--lib',Path(shutil.which('java')).resolve().parents[1],'--classpath',abi,'--output',d8,jar)
    donor=work/'donor';run('java','-Xmx300m','-cp',cp,BAK,'d','-a','26','-j','1',d8/'classes.dex','-o',donor)
    compiled=census(donor);need(set(compiled)=={OWNER,NESTED},'unexpected source types')
    # Retain the public nested interface byte-for-byte; assert compiler ABI is unchanged.
    nested=donor/(NESTED[1:-1]+'.smali')
    need(nested.read_bytes()==(root/nested.relative_to(donor)).read_bytes(),'nested interface drift')
    nested.unlink()
    for owner,old,new in [(UI,'CommentSearch268;->ranges(', 'CommentSearch268;->commentRanges('),
                          (VER,'"'+OLD+'"','"'+VERSION+'"')]:
        rel=owner[1:-1]+'.smali';src=(root/rel).read_text()
        need(src.count(old)==1,'unexpected call/version anchor '+owner)
        (donor/rel).write_text(src.replace(old,new))
    need(set(census(donor))==OWNERS,'unexpected overlay owner')
    area=work/'overlay';area.mkdir()
    data=prior.engine.dex_set(dex,root,area,donor,OWNERS,set(),cp,tool)
    need(int.from_bytes(data[88:92],'little')<=65536-8192,'method capacity')
    before,after=census(root),census(area/'after')
    pins={owner:{'before':before[owner],'after':after[owner]} for owner in sorted(OWNERS)}
    with ZipFile(base) as src, ZipFile(out,'x') as dest:
        mf=src.read(M);needle=('\r\nVersion: '+OLD+'\r\n').encode()
        need(mf.count(needle)==1,'manifest anchor')
        changes={H:data,M:mf.replace(needle,('\r\nVersion: '+VERSION+'\r\n').encode())}
        dest.comment=src.comment
        for i in src.infolist():dest.writestr(copy.copy(i),changes.get(i.filename,src.read(i)),compresslevel=9)
    return pins
def verify_members(base,candidate):
    with ZipFile(base) as src,ZipFile(candidate) as dst:
        need(src.namelist()==dst.namelist() and dst.testzip() is None,'archive shape')
        need({n for n in src.namelist() if src.read(n)!=dst.read(n)}==MEMBERS,'archive scope drift')
        need(dst.read(M)==src.read(M).replace(('\r\nVersion: '+OLD+'\r\n').encode(),('\r\nVersion: '+VERSION+'\r\n').encode()),'manifest must change version only')
        need(list(prior.bundle_definitions(src))==list(prior.bundle_definitions(dst)),'definition registry drift')
def build(base,cache,out,initial=False):
    need(out.resolve()==out and not out.exists() and not out.is_relative_to(cache),'unsafe output')
    with tempfile.TemporaryDirectory(dir=out.parent) as tmp:
        work=Path(tmp);source=work/'raw.mpp'
        owners=raw(base,cache,work,source);digest=sha(source)
        lock={} if initial else json.loads((HERE/'candidate.json').read_text())
        need(initial or (lock['owners']==owners and lock['raw']==digest),'unreviewed definition / raw mismatch')
        pack=module('pack',REV/'v2.6.4-dev.19/reproduce.py')
        if initial:pack.pack(REV/'v2.6.4-dev.19',cache,source,digest,out)
        else:pack.pack(REV/'v2.6.4-dev.19',cache,source,digest,out,parent=base,parent_sha=BASE,output_sha=lock['mpp'])
        verify_members(base,out)
        with ZipFile(source) as a,ZipFile(out) as b:need(a.namelist()==b.namelist() and all(a.read(n)==b.read(n) for n in a.namelist()),'compression drift')
        result={'owners':owners,'raw':digest,'mpp':sha(out)}
        need(initial or result==lock,'candidate digest mismatch')
        print(json.dumps(result,sort_keys=True),flush=True)
if __name__=='__main__':
    p=argparse.ArgumentParser()
    for arg in ('base','cache','output'):p.add_argument('--'+arg,type=Path,required=True)
    p.add_argument('--initialize',action='store_true')
    a=p.parse_args();build(a.base.resolve(),a.cache.resolve(),a.output.absolute(),a.initialize)
