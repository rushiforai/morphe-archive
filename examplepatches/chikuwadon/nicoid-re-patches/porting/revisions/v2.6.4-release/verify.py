#!/usr/bin/env python3
"""Independent exact v2.6.4 promotion proof. This verifies; it never publishes.

  python -B verify_promotion.py --repo REPO --cache CACHE DEV21.mpp STABLE.mpp
  [--applied DEV21_UNSIGNED.apk STABLE_UNSIGNED.apk]
The APK inputs are optional, remain local and are never uploaded. Use the exact
reproduced MPPs, verified public tools and the same stock APK/Patcher.
"""
from pathlib import Path
import argparse, hashlib, importlib.util, json, os, re, subprocess, sys, tempfile, zipfile, zlib
DEV='b7c7514c408e79ccd9916838dcf347ec03eb3afc76dc08930e0bbbafd8e3f461'
STABLE='d4d7e799cda55788c8fd52a1340c7db7e59939d7911f6ef9951ef3eec555e1c9'
VERSION_CLASS='Le/e/a/PatchVersion237;'
OLD=b'2.6.4-dev.21'; NEW=b'2.6.4'
MANIFEST='META-INF/MANIFEST.MF'; HELPER='nicoid/helpers.mpe'
FIELDS=('filename','date_time','compress_type','extra','comment','create_system','create_version','extract_version','reserved','volume','internal_attr','external_attr')
VM=['java','-XX:-UsePerfData','-XX:ActiveProcessorCount=1','-XX:+UseSerialGC']
def need(cond, why):
    if not cond: raise ValueError(why)
def sha(path):
    with path.open('rb') as f:return hashlib.file_digest(f,'sha256').hexdigest()
def run(cmd):
    return subprocess.run([str(x) for x in cmd],check=True,stdout=subprocess.PIPE,stderr=subprocess.PIPE,text=True).stdout
def dex_info(d):
    need(d[:8] in (b'dex\n035\0',b'dex\n037\0',b'dex\n038\0',b'dex\n039\0') and len(d)==int.from_bytes(d[32:36],'little'),'DEX header')
    need(hashlib.sha1(d[32:]).digest()==d[12:32] and zlib.adler32(d[12:])==int.from_bytes(d[8:12],'little'),'DEX signature or checksum')
    methods=int.from_bytes(d[88:92],'little');fields=int.from_bytes(d[80:84],'little')
    types=int.from_bytes(d[64:68],'little');protos=int.from_bytes(d[72:76],'little')
    need(methods<=65536 and fields<=65536 and types<=65535 and protos<=65535,'DEX reference limits')
    return {'methods':methods,'fields':fields,'types':types,'protos':protos,'class_defs':int.from_bytes(d[96:100],'little')}
def inventory(path):
    resources={};dex={}
    with zipfile.ZipFile(path) as z:
        names=z.namelist();need(len(names)==len(set(names)) and z.testzip() is None,'APK ZIP integrity')
        for name in names:
            data=z.read(name)
            if re.fullmatch(r'classes(?:[2-9]|[1-9]\d+)?\.dex',name):dex[name]=dex_info(data)
            else:resources[name]=hashlib.sha256(data).hexdigest()
    return dex,resources
def inventory_per_class(asset,mode,cp,td):
    s=run(VM+['-Xmx512m','-cp',str(td)+os.pathsep+cp,'DexParity',asset,mode])
    rows=dict(x.split('\t') for x in s.splitlines())
    need(len(rows)==len(s.splitlines()),'duplicate DEX class')
    return rows
def main():
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument('--repo',required=True,type=Path);p.add_argument('--cache',required=True,type=Path)
    p.add_argument('dev',type=Path);p.add_argument('stable',type=Path);p.add_argument('--applied',nargs=2,type=Path)
    a=p.parse_args();repo=a.repo.resolve();a.dev=a.dev.resolve();a.stable=a.stable.resolve()
    need(sha(a.dev)==DEV and sha(a.stable)==STABLE,'incorrect fixed candidates')
    pins=json.loads((repo/'porting/revisions/v2.6.3-dev.4/inputs.json').read_text())
    pin_names=sorted(k for k in pins if k.startswith('new/') or k=='deps/ecj.jar')
    for n in pin_names:need(sha(a.cache/n)==pins[n]['sha256'],'incorrect tool input '+n)
    cp=os.pathsep.join(str((a.cache/k).resolve()) for k in pin_names if k.startswith('new/'))
    sys.path.insert(0,str(repo/'.github/scripts'))
    from verify_android_mpp import validate_mpp
    for asset,version in ((a.dev,OLD.decode()),(a.stable,NEW.decode())):
        info=validate_mpp(asset,version);need(info['test_class_audit_dex_count']==9,'unexpected delivery DEX count')
    with tempfile.TemporaryDirectory() as t,zipfile.ZipFile(a.dev) as x,zipfile.ZipFile(a.stable) as y:
        t=Path(t);names=x.namelist()
        need(len(names)==140 and names==y.namelist() and len(names)==len(set(names)) and x.comment==y.comment,'invalid archive members/order/comment')
        need(all(all(getattr(i,k)==getattr(j,k) for k in FIELDS) for i,j in zip(x.infolist(),y.infolist())),'unexpected archive metadata')
        need({n for n in names if x.read(n)!=y.read(n)}=={MANIFEST,HELPER},'unexpected changed entry')
        old_manifest=x.read(MANIFEST);anchor=b'Version: '+OLD+b'\r\n'
        need(old_manifest.count(anchor)==1 and old_manifest.replace(anchor,b'Version: '+NEW+b'\r\n')==y.read(MANIFEST),'manifest change beyond version')
        need(all(OLD not in y.read(n) for n in names),'old development version in candidate')
        need(y.read('classes.dex')[:8]==b'dex\n038\0','Manager DEX 038 required')
        need(dex_info(y.read(HELPER))['methods']<=65536-8192,'helper reference headroom')
        smali=[]
        for i,z in enumerate((x,y)):
            dex=t/f'{i}.dex';dex.write_bytes(z.read(HELPER));out=t/f'v{i}'
            run(VM+['-Xmx220m','-cp',cp,'com.android.tools.smali.baksmali.Main','d','-a','28','-j','1','--classes',VERSION_CLASS,dex,'-o',out])
            files=list(out.rglob('*.smali'));need(len(files)==1 and files[0].name=='PatchVersion237.smali','version class')
            smali.append(files[0].read_bytes())
        literal=b'"'+OLD+b'"'
        need(smali[0].count(literal)==1 and smali[0].replace(literal,b'"'+NEW+b'"')==smali[1],'version class contains unrelated changes')
        src=repo/'porting/revisions/v2.6.4-dev.6/qa/DexParity.java'
        run(VM+['-Xmx512m','-jar',a.cache/'deps/ecj.jar','-17','-proc:none','-nowarn','-cp',cp,'-d',t,src])
        for mode,count,assets in [('mpp',6918,(a.dev,a.stable))]+([('apk',21251,a.applied)] if a.applied else []):
            prev,next_=[inventory_per_class(f,mode,cp,t) for f in assets]
            need(prev.keys()==next_.keys() and len(prev)==count,'type mismatch')
            need({k for k in prev if prev[k]!=next_[k]}=={VERSION_CLASS},'non-version class changes')
            print('PASS full canonical',mode,'type count',count,'version-only')
    if a.applied:
        prior,after=[inventory(f) for f in a.applied]
        need(prior[1]==after[1] and len(prior[1])==2866,'unexpected APK non-DEX content')
        need(prior[0].keys()==after[0].keys() and sorted(after[0])==['classes.dex','classes2.dex','classes3.dex','classes4.dex'],'APK partition inventory')
        print('PASS non-DEX APK records',len(after[1]),'DEX',after[0])
    print('PASS fixed stable MPP: Manager DEX038, 9 audited delivery DEX, 140 members, contents identical except version')
if __name__=='__main__':main()
