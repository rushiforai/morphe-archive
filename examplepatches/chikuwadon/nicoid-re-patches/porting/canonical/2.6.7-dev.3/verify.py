"""Independent final candidate checks, using the final owners and selected actual types."""
from pathlib import Path
from zipfile import ZipFile
import json
import re
import sys
import tempfile
import time
ROOT=Path(__file__).resolve().parents[3]
owner=(Path(__file__).resolve().parent/'source-owner.txt').read_text().strip()
REV=ROOT/'porting/revisions'/('v'+owner)
sys.path.insert(0,str(REV))
import reproduce as r
sys.path.insert(0,str(ROOT/'porting/tests'))
from current_runtime_regression import test_inputs,CACHE_MANIFEST

def main(base,cache,candidate,*,expected_version=owner,contract=None,reviewed=None,tls_dir=None):
    start=time.monotonic()
    family=owner.split('-')[0]
    if expected_version==owner:
        r.need(tls_dir is None,'unexpected accepted TLS owner override')
        tls_dir=REV/'tls'
    elif expected_version==family:
        r.need(tls_dir==REV.parent/'v2.6.7-dev.4'/'tls' and tls_dir.resolve()==tls_dir and tls_dir.is_dir(),
               'wrong stable approved TLS owner')
    else:
        match=re.fullmatch(re.escape(family)+r'-dev\.([1-9][0-9]*)',expected_version)
        r.need(match is not None and int(match.group(1))>int(owner.split('.')[-1]) and
               tls_dir==REV.parent/('v'+expected_version)/'tls' and tls_dir.resolve()==tls_dir and tls_dir.is_dir(),
               'wrong same-family successor TLS owner')
    contract=contract if contract is not None else json.loads((REV/'candidate.json').read_text(),object_pairs_hook=r.prior.unique)
    reviewed=reviewed if reviewed is not None else r.lock()
    r.need(r.sha(base)==r.BASE and r.sha(candidate)==contract['mpp'],'candidate identity')
    with ZipFile(base) as a,ZipFile(candidate) as b:
        r.need(a.namelist()==b.namelist() and b.testzip() is None,'archive structure or CRC')
        r.need({n for n in a.namelist() if a.read(n)!=b.read(n)}==set(contract['changed_members']),'unexpected cumulative member delta')
        old=a.read(r.M)
        r.need(old.count(b'\r\nVersion: 2.6.6\r\n')==1 and
               b.read(r.M)==old.replace(b'\r\nVersion: 2.6.6\r\n',('\r\nVersion: '+expected_version+'\r\n').encode()),'manifest candidate version')
        tls=r.module('tls_verify2673',tls_dir/'change.py')
        for n,digest in reviewed['immutable_members'].items():
            if n==tls.MEMBER:
                r.need(r.digest(a.read(n))==digest==tls.OLD and r.digest(b.read(n))==tls.NEW,
                       'TLS resource digest differs from independent contract')
                tls.verify_archive(a.read(n),b.read(n))
            else:r.need(r.digest(b.read(n))==digest,'approved nonversion member differs '+n)
        for key in r.KEYS:
            old,new=(r.prior.class_types(z.read(r.KEYS[key])) for z in (a,b))
            expected={t for t,row in reviewed['owners'][key].items() if row['op']=='add'}
            r.need(new-old==expected and not (old-new),'cumulative class inventory drift')
    cp=r.ensure(cache)
    projector=test_inputs(cache,json.loads(CACHE_MANIFEST.read_text()))
    py=[sys.executable,'-B']
    with tempfile.TemporaryDirectory() as t:
        work=Path(t);roots={}
        with ZipFile(candidate) as z:
            r.module('material_verify2673',r.PREV/'material/pins.py').verify_candidate(z,work,cp,r.run)
            for key,owners in reviewed['owners'].items():
                d=work/(key+'.dex');d.write_bytes(z.read(r.KEYS[key]));tree=work/key
                # Every effective changed owner is independently decoded from
                # the exact final MPP. Native menu reads one unchanged owner.
                selected=set(owners)
                if key=='native':selected.add('Lcom/sauzask/nicoid/NicoidVideoInfoActivity;')
                api={'035':'23','037':'24','038':'26','039':'28'}[d.read_bytes()[4:7].decode()]
                r.run('java','-Xmx600m','-cp',cp,r.BAK,'d','-a',api,'-j','3',
                      '--classes',','.join(sorted(selected)),d,'-o',tree);roots[key]=tree
                actual=r.census(tree)
                r.need(set(actual)==selected,'final selected owner definition mismatch')
                for typ,row in owners.items():r.need(actual[typ]==row['expected'],'final approved owner differs '+typ)
        r.run(*py,r.FIRST/'series/test_series.py','--smali',roots['helper'],'--mpp',candidate,'--cache',cache)
        r.run(*py,r.FIRST/'menu/test_menu.py','--ecj',cache/'deps/ecj.jar','--candidate-helper',roots['helper'],
              '--candidate-native',roots['native'],'--tool-cache',cache,'--enjarify',projector)
    r.run(*py,r.FIRST/'tls/verify.py',base,candidate,cache)
    r.run(*py,tls_dir/'verify.py',base,candidate,cache)
    # This verifier retains the accepted clock, scheduler and backward
    # compatibility assertions using the identical public baseline Entry.
    r.run(*py,REV/'comment/verify.py',base,candidate,cache)
    print(f'CURRENT OWNER REGRESSIONS {time.monotonic()-start:.3f}s',flush=True)
    print('PASS exact public-parent cumulative candidate, actual owner regressions, independent loader pins')

if __name__=='__main__':main(*map(Path,sys.argv[1:]))
