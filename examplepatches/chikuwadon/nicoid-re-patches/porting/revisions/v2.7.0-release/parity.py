"""Independent exact approved-dev to stable promotion proof; no publication."""
from pathlib import Path
from zipfile import ZipFile
import argparse
import os
import re
import subprocess
import sys
import tempfile
from promote import r, REV, ROOT, DEV, VERSION, APPROVED, H, M, TYPE, need, sha, run
import json
def lock():return json.loads((r.RELEASE/'candidate.json').read_text())
FIELDS=('filename','date_time','compress_type','extra','comment','create_system','create_version',
        'extract_version','reserved','volume','internal_attr','external_attr','flag_bits')

def verify(dev,stable,cache,applied=None):
    c=lock()
    need(sha(dev)==APPROVED and sha(stable)==c['mpp'] and stable.stat().st_size==c['bytes'],'exact candidate scope')
    sys.path.insert(0,str(ROOT/'.github/scripts'))
    from verify_android_mpp import validate_mpp
    for p,v in ((dev,DEV),(stable,VERSION)):
        info=validate_mpp(p,v)
        need(info['test_class_audit_dex_count']==11 and info['class_defs']==43,'Manager/payload inventory')
    cp=r.ensure(cache)
    with tempfile.TemporaryDirectory() as t,ZipFile(dev) as a,ZipFile(stable) as b:
        w=Path(t);names=a.namelist()
        need(names==b.namelist() and len(names)==156==len(set(names)) and a.testzip() is None and b.testzip() is None,'archive inventory and CRC')
        need(a.comment==b.comment and all(all(getattr(a.getinfo(n),f)==getattr(b.getinfo(n),f) for f in FIELDS) for n in names),'archive metadata drift')
        need({n for n in names if a.read(n)!=b.read(n)}=={H,M},'nonversion member mutation')
        m=a.read(M);lit=('\r\nVersion: '+DEV+'\r\n').encode()
        need(m.count(lit)==1 and m.replace(lit,('\r\nVersion: '+VERSION+'\r\n').encode())==b.read(M),'manifest not literal-only')
        need(all(DEV.encode() not in b.read(n) for n in names),'development literal remains')
        owners=[]
        for label,z in (('dev',a),('stable',b)):
            dex=w/(label+'.dex');dex.write_bytes(z.read(H));tree=w/label
            run('java','-Xmx280m','-cp',cp,r.BAK,'d','-a','28','-j','1','--classes',TYPE,dex,'-o',tree)
            files=list(tree.rglob('*.smali'));need(len(files)==1 and files[0].name=='PatchVersion237.smali','version definition')
            owners.append(files[0].read_bytes())
        literal=('"'+DEV+'"').encode()
        need(owners[0].count(literal)==1 and owners[0].replace(literal,('"'+VERSION+'"').encode())==owners[1] and
             __import__('hashlib').sha256(owners[1]).hexdigest()==c['display_sha256'],'nonliteral class change')
        run('java','-Xmx512m','-jar',cache/'deps/ecj.jar','-17','-nowarn','-proc:none','-cp',cp,'-d',w,REV/'v2.6.5-release/ReleaseParity265.java')
        def census(p,mode):
            text=subprocess.check_output(['java','-Xmx640m','-cp',str(w)+os.pathsep+cp,'ReleaseParity265',str(p),mode],text=True)
            result=dict(line.split('\t') for line in text.splitlines())
            need(len(result)==len(text.splitlines()),'duplicate canonical type')
            return result
        for mode,count,files in [('helper',4268,(dev,stable))]+([('apk',21712,applied)] if applied else []):
            old,new=(census(p,mode) for p in files)
            need(old.keys()==new.keys() and len(old)==count and {k for k in old if old[k]!=new[k]}=={TYPE},'class parity drift')
            print('PASS independent normalized',mode,count,'types: exact version owner only')
    if applied:
        with ZipFile(applied[0]) as a,ZipFile(applied[1]) as b:
            def data(z):return {n:__import__('hashlib').sha256(z.read(n)).hexdigest() for n in z.namelist() if not re.fullmatch(r'classes(?:[2-9]|[1-9]\d+)?\.dex',n)}
            need(a.testzip() is None and b.testzip() is None and data(a)==data(b) and len(data(a))==2869,'APK nonDEX drift')
            print('PASS all 2869 nonDEX entries, legacy NSC and modern equivalents unchanged')
    print('PASS exact accepted dev.15 → stable version-only promotion, all other 154 MPP members preserved')

if __name__=='__main__':
    p=argparse.ArgumentParser();p.add_argument('dev',type=Path);p.add_argument('stable',type=Path)
    p.add_argument('--cache',type=Path,required=True);p.add_argument('--applied',nargs=2,type=Path);a=p.parse_args()
    verify(a.dev.resolve(),a.stable.resolve(),a.cache.resolve(),a.applied)
