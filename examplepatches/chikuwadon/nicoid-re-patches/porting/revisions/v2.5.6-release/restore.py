"""Rebuild the exact approved v2.5.6 MPP from official v2.5.5 and the reviewed cumulative overlay."""
from argparse import ArgumentParser
from copy import copy
from hashlib import sha256
from pathlib import Path
from shutil import copyfile
from subprocess import run
from tempfile import TemporaryDirectory
from zipfile import ZipFile

BASE_SHA='5fc3770191cb39c9bd80e9753b17a0ca8bae1b47423a4426b9cd2d3b4b782ee0'
EXPECTED={'helpers': set(['e/e/a/ListActions.smali', 'e/e/a/LocalPlaylists.smali', 'e/e/a/MenuEditor120.smali', 'e/e/a/ModernShorts.smali', 'e/e/a/PatchVersion237.smali', 'e/e/a/SessionCookies194.smali', 'e/e/a/VideoMenu274.smali']), 'delta': set(['com/sauzask/nicoid/NicoidVideoListFragment.smali', 'com/sauzask/nicoid/NicoidVideoPlayerMenuFragment.smali', 'e/e/a/b0.smali'])}
FORMAL_SHA='e3dba2b36b6f605aaefaa5971e0325d13ec4fc16fd719f90ff220e3b46fa21b4'
NAMES={'helpers':'nicoid/helpers.mpe','delta':'nicoid/method-delta.dex'}
MF='META-INF/MANIFEST.MF'
def check(cond,msg):
    if not cond: raise RuntimeError(msg)
def main():
    parser=ArgumentParser(description=__doc__)
    parser.add_argument('baseline',type=Path)
    parser.add_argument('out',type=Path)
    parser.add_argument('--dex-tools',required=True,type=Path)
    parser.add_argument('--ready',type=Path)
    a=parser.parse_args()
    base_hash=sha256(a.baseline.read_bytes()).hexdigest()
    check(base_hash==BASE_SHA,'Expected exact 2.5.5 MPP')
    check(not a.out.exists() and not a.out.is_symlink(),'Refusing to overwrite MPP')
    overlay=Path(__file__).resolve().parent/'overlay'
    def java(tool,*args):
        run(['java','-Xmx1100m','-XX:ActiveProcessorCount=4','-cp',str(a.dex_tools.resolve()/'*'),f'org.jf.{tool}.Main',*map(str,args)],check=True)
    with TemporaryDirectory(prefix='nicoid256-',dir=a.out.resolve().parent) as d, ZipFile(a.baseline) as z:
        d=Path(d)
        patches={}
        for layer,name in NAMES.items():
            if not EXPECTED[layer]: continue
            files={p.relative_to(overlay/layer).as_posix():p for p in (overlay/layer).rglob('*.smali')}
            check(set(files)==EXPECTED[layer],f'Unexpected overlay classes for {layer}')
            data=z.read(name)
            check(data[:8]==b'dex\n039\0',f'Unexpected {name} format')
            raw=d/(layer+'.dex')
            raw.write_bytes(data)
            work=d/layer
            java('baksmali','d',raw,'-j','4','--sequential-labels','-o',work)
            for rel,p in files.items():
                dep=work/rel
                check(dep.exists(),f'Layer ownership mismatch: {rel}')
                dep.parent.mkdir(exist_ok=True,parents=True)
                copyfile(p,dep)
            target=d/(layer+'-candidate.dex')
            java('smali','a','-a','28','-j','1','-o',target,work)
            patches[name]=target.read_bytes()
            if a.ready:
                java('baksmali','d',target,'-j','4','--sequential-labels','-o',a.ready/layer)
        mf=z.read(MF)
        old=b'Version: 2.5.5\r\n'
        check(mf.count(old)==1,'Manifest version missing or ambiguous')
        patches[MF]=mf.replace(old,b'Version: 2.5.6\r\n',1)
        with ZipFile(a.out,'x') as out:
            for original in z.infolist():
                out.writestr(copy(original),patches.get(original.filename) if original.filename in patches else z.read(original))
        with ZipFile(a.out) as out:
            check(out.testzip() is None,'ZIP invalid')
            check(z.namelist()==out.namelist(),'Unexpected changed inventory')
            check({n for n in z.namelist() if z.read(n)!=out.read(n)}==set(patches),'Unexpected changed members')
    assert sha256(a.out.read_bytes()).hexdigest()==FORMAL_SHA, 'Unexpected rebuilt MPP digest'
    print(a.out.name,FORMAL_SHA)
if __name__=='__main__': main()
