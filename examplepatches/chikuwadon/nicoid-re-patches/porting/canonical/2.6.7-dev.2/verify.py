"""Check final candidate and retain current and previously accepted host regressions."""
from pathlib import Path
from zipfile import ZipFile
import json
import sys
import tempfile
ROOT=Path(__file__).resolve().parents[3]
owner=(Path(__file__).resolve().parent/'source-owner.txt').read_text().strip()
REV=ROOT/'porting/revisions'/('v'+owner)
sys.path.insert(0,str(REV))
import reproduce as r
sys.path.insert(0,str(ROOT/'porting/tests'))
from current_runtime_regression import test_inputs,CACHE_MANIFEST

def main(base,cache,candidate):
    lock=json.loads((REV/'candidate.json').read_text())
    r.need(r.sha(base)==r.BASE and r.sha(candidate)==lock['mpp'],'candidate identity')
    prior_members={r.M,*r.KEYS.values(),'classes.dex',r.REG+'.class','app/nicoid/patches/MaterialPilotExtension.class'}
    expected=prior_members|set(lock['changed_members'])
    add={k:set() for k in r.KEYS}
    for plan in (r.prior.plan(),r.plan()):
        for scopes in plan.values():
            for key,items in scopes.items():add[key].update(items['add'])
    with ZipFile(base) as a,ZipFile(candidate) as b:
        r.need(a.namelist()==b.namelist() and b.testzip() is None,'archive structure or CRC')
        r.need({n for n in a.namelist() if a.read(n)!=b.read(n)}==expected,'unexpected cumulative member delta')
        old=a.read(r.M)
        r.need(old.count(b'\r\nVersion: 2.6.6\r\n')==1 and
               b.read(r.M)==old.replace(b'\r\nVersion: 2.6.6\r\n',('\r\nVersion: '+owner+'\r\n').encode()),'manifest candidate version')
        for key in r.KEYS:
            old,new=(r.prior.class_types(z.read(r.KEYS[key])) for z in (a,b))
            r.need(new-old==add[key] and not (old-new),'cumulative class inventory drift')
    cp=r.ensure(cache)
    projector=test_inputs(cache,json.loads(CACHE_MANIFEST.read_text()))
    py=[sys.executable,'-B']
    with tempfile.TemporaryDirectory() as t:
        work=Path(t);roots={}
        with ZipFile(candidate) as z:
            r.module('material_verify2672',REV/'material/pins.py').verify_candidate(z,work,cp,r.run)
            for key in ('helper','native'):
                d=work/(key+'.dex');d.write_bytes(z.read(r.KEYS[key]));tree=work/key
                r.run('java','-Xmx600m','-cp',cp,r.BAK,'d','-a','28','-j','3',d,'-o',tree);roots[key]=tree
        r.run(*py,r.PREV/'series/test_series.py','--smali',roots['helper'],'--mpp',candidate,'--cache',cache)
        r.run(*py,r.PREV/'menu/test_menu.py','--ecj',cache/'deps/ecj.jar','--candidate-helper',roots['helper'],
              '--candidate-native',roots['native'],'--tool-cache',cache,'--enjarify',projector)
    # The build-stage dev.2 verifier executes the same retained dev.1
    # ClockCases, FrameCases and BackupFpsCases against the actual candidate,
    # plus the precise new relative clock and live/Surface wiring checks.
    # The old standalone static anchor refers to the intentionally superseded
    # relativePosition() path; do not invoke it a second time here.
    r.run(*py,r.PREV/'tls/verify.py',base,candidate,cache)
    print('PASS actual final candidate, cumulative ownership, prior functionality and loader pins')

if __name__=='__main__':main(*map(Path,sys.argv[1:]))
