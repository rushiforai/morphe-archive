"""Promote only the exact verified v2.6.6-dev.3 to stable v2.6.6."""
from pathlib import Path
from zipfile import ZipFile
import argparse,copy,importlib.util,json,os,sys,tempfile
HERE=Path(__file__).resolve().parent;REV=HERE.parent;ROOT=REV.parents[1]
OLD='2.6.6-dev.3';VERSION='2.6.6'
PARENT='1221f4ada7b8e222f89f9aedf71a23b8162b185c58eb92921f146b1fecd20fbd'
DISPLAY='Le/e/a/PatchVersion237;'
H='nicoid/helpers.mpe';M='META-INF/MANIFEST.MF'
def load(name,p):
    s=importlib.util.spec_from_file_location(name,p);m=importlib.util.module_from_spec(s)
    old=list(sys.path);sys.path.insert(0,str(p.parent))
    try:s.loader.exec_module(m)
    finally:sys.path[:]=old
    return m
engine=load('release265_exact_toolchain',REV/'v2.6.5-dev.12/reproduce.py')
need,sha,run=engine.need,engine.sha,engine.run
def raw(cache,base,work,out):
    need(sha(base)==PARENT,'unreviewed input MPP')
    cp=load('dev266_build',REV/'v2.6.6-dev.3/reproduce.py').tools(cache);cls=work/'tool';cls.mkdir()
    run('java','-jar',cache/'deps/ecj.jar','-17','-nowarn','-proc:none','-cp',cp,'-d',cls,
        REV/'v2.6.3-dev.9/OverlayDex9.java')
    with ZipFile(base) as src:
        need(len(src.namelist())==154==len(set(src.namelist())) and src.testzip() is None,'invalid reviewed parent')
        helper=work/'helper.dex';helper.write_bytes(src.read(H))
        need(helper.read_bytes()[:8]==b'dex\n039\0','helper DEX format')
        old=work/'old';run('java','-Xmx600m','-cp',cp,engine.BAK,'d','-a','28','-j','3',helper,'-o',old)
        srcsmali=old/'e/e/a/PatchVersion237.smali';need(srcsmali.is_file(),'version type missing')
        donor=work/'donor';donor.mkdir()
        dest=donor/'e/e/a/PatchVersion237.smali';dest.parent.mkdir(parents=True)
        body=srcsmali.read_bytes();literal=('"'+OLD+'"').encode()
        need(body.count(literal)==1,'version literal ambiguous')
        dest.write_bytes(body.replace(literal,('"'+VERSION+'"').encode()))
        need(engine.census(donor).keys()=={DISPLAY},'version-only donor scope')
        area=work/'overlay';area.mkdir()
        newhelper=engine.dex_set(helper,old,area,donor,{DISPLAY},set(),cp,cls)
        need((area/'after/e/e/a/PatchVersion237.smali').read_bytes()==dest.read_bytes(),
             'nonliteral display class change')
        need(int.from_bytes(newhelper[88:92],'little')<=65536-8192,'helper DEX method reserve')
        manifest=src.read(M);a=('\r\nVersion: '+OLD+'\r\n').encode()
        need(manifest.count(a)==1,'parent manifest version')
        changes={M:manifest.replace(a,('\r\nVersion: '+VERSION+'\r\n').encode()),H:newhelper}
        with ZipFile(out,'x') as target:
            target.comment=src.comment
            for i in src.infolist():target.writestr(copy.copy(i),changes[i.filename] if i.filename in changes else src.read(i.filename),compresslevel=9)
        with ZipFile(out) as dest:
            need(dest.namelist()==src.namelist() and dest.testzip() is None and
                 {n for n in src.namelist() if src.read(n)!=dest.read(n)}=={M,H},'unreviewed promotion delta')
    print('Version-only helper class proof',len(engine.census(old)),sha(out),flush=True)
def compress(cache,base,source,out,*,reference=False):
    pack=REV/'v2.6.4-dev.19';comp=load('release265_compress',pack/'reproduce.py')
    pin=(HERE/'raw.sha256').read_text().split()[0]
    kwargs={} if reference else dict(parent=base,parent_sha=PARENT,output_sha=(HERE/'stable.sha256').read_text().split()[0])
    comp.pack(pack,cache,source,pin,out,**kwargs)
def reproduce(cache,base,out):
    need(base.is_file() and sha(base)==PARENT,'unreviewed input MPP')
    need(out!=base and not out.exists(),'refuse overwrite')
    with tempfile.TemporaryDirectory(dir=out.parent) as t:
        work=Path(t);source=work/'raw.mpp';target=work/'stable.mpp'
        raw(cache,base,work,source)
        need(sha(source)==(HERE/'raw.sha256').read_text().split()[0],'raw promotion lock')
        compress(cache,base,source,target)
        need(sha(target)==(HERE/'stable.sha256').read_text().split()[0],'stable promotion lock')
        os.replace(target,out)
    print('Verified stable',VERSION,sha(out),out.stat().st_size,flush=True)
def main():
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument('--repo',type=Path,default=ROOT)
    p.add_argument('--cache',required=True,type=Path);p.add_argument('--output',required=True,type=Path)
    p.add_argument('--base-dev3',type=Path)
    a=p.parse_args();need(a.repo.resolve()==ROOT,'use same checked-out source recipe')
    cache=a.cache.resolve();out=a.output.resolve();out.parent.mkdir(parents=True,exist_ok=True)
    base=a.base_dev3.resolve() if a.base_dev3 else cache/('verified-'+OLD+'.mpp')
    # A cold build must run the canonical contiguous source route first; never
    # download or rely on an unpublicized development MPP.
    need(base.is_file(),'run canonical published_base.py --candidate 2.6.6-dev.3 first and pass its verified --base-dev3')
    reproduce(cache,base,out)
if __name__=='__main__':main()
