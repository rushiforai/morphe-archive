"""Current-candidate source and host regression verification (not device QA)."""
from pathlib import Path
import hashlib
import json
import sys
import tempfile
from zipfile import ZipFile

ROOT=Path(__file__).resolve().parents[3]
owner=(Path(__file__).resolve().parent/'source-owner.txt').read_text().strip()
REV=ROOT/'porting/revisions'/('v'+owner)
sys.path.insert(0,str(REV))
import reproduce as r
sys.path.insert(0,str(ROOT/'porting/tests'))
from current_runtime_regression import test_inputs,CACHE_MANIFEST

def main(base,cache,candidate):
    r.need(r.sha(base)==r.BASE and r.sha(candidate)==json.loads((REV/'candidate.json').read_text())['mpp'],'candidate identity')
    plans=r.plan()
    expected={r.M,r.KEYS['helper']}
    known={k:set() for k in r.KEYS}
    for scopes in plans.values():
        for key,item in scopes.items():
            if item['add'] or item['replace']:expected.add(r.KEYS[key])
            known[key].update(item['add'])
    additions=set().union(*known.values())
    if additions:expected.update(('classes.dex',r.REG+'.class'))
    if r.KEYS['material'] in expected:
        expected.update(('classes.dex','app/nicoid/patches/MaterialPilotExtension.class'))
    with ZipFile(base) as a,ZipFile(candidate) as b:
        r.need(a.namelist()==b.namelist() and b.testzip() is None,'archive member structure drift')
        r.need({n for n in a.namelist() if a.read(n)!=b.read(n)}==expected,'unexpected payload delta')
        if r.KEYS['material'] in expected:
            from payload_pins import reviewed_material
            pin=reviewed_material();data=b.read(pin.TARGET)
            r.need(len(data)==pin.NEW_SIZE and hashlib.sha256(data).hexdigest()==pin.NEW_SHA,'material payload pin')
            name=pin.OWNER+'.class'
            r.need(b.read(name)==pin.host_patch(a.read(name)),'material host pin mismatch')
            r.need(a.read(pin.STABLE)==b.read(pin.STABLE),'stable material mutation')
        manifest=b.read(r.M)
        r.need(a.read(r.M).replace(b'\r\nVersion: 2.6.6\r\n',('\r\nVersion: '+owner+'\r\n').encode())==manifest,'manifest promotion mismatch')
        for key in r.KEYS:
            old,new=(r.class_types(z.read(r.KEYS[key])) for z in (a,b))
            r.need(new-old==known[key] and not (old-new),'candidate payload classes differ from owned additions')
    cp=r.ensure(cache)
    projector=test_inputs(cache,json.loads(CACHE_MANIFEST.read_text()))
    # All new tests must execute on the final candidate; no donor override.
    with tempfile.TemporaryDirectory() as d:
        work=Path(d);roots={}
        with ZipFile(candidate) as z:
            for key in ('helper','native'):
                dex=work/(key+'.dex');dex.write_bytes(z.read(r.KEYS[key]))
                directory=work/key;roots[key]=directory
                r.run('java','-Xmx600m','-cp',cp,r.BAK,'d','-a','28','-j','3',dex,'-o',directory)
        py=[sys.executable,'-B']
        r.run(*py,REV/'series/test_series.py','--smali',roots['helper'],'--mpp',candidate,'--cache',cache)
        r.run(*py,REV/'menu/test_menu.py','--ecj',cache/'deps/ecj.jar','--candidate-helper',roots['helper'],
              '--candidate-native',roots['native'],'--tool-cache',cache,'--enjarify',projector)
    r.run(sys.executable,'-B',REV/'comment/verify.py',base,candidate,cache)
    r.run(sys.executable,'-B',REV/'tls/verify.py',base,candidate,cache)
    print('PASS all independently named source ownership, baseline class inventories and current candidate regressions')

if __name__=='__main__':main(*map(Path,sys.argv[1:]))
