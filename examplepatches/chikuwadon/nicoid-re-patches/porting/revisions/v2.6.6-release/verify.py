#!/usr/bin/env python3
"""Independent exact version-only v2.6.6 promotion/optional applied APK proof."""
from pathlib import Path
import argparse,hashlib,json,os,re,subprocess,sys,tempfile,zipfile,zlib
HERE=Path(__file__).resolve().parent;ROOT=HERE.parents[2]
DEV='1221f4ada7b8e222f89f9aedf71a23b8162b185c58eb92921f146b1fecd20fbd'
STABLE='e16c11e0c0f24728af828e295d265ae5c584ddf6afe7d4ab9606f0035b9d2063'
OLD=b'2.6.6-dev.3';NEW=b'2.6.6'
VERSION_CLASS='Le/e/a/PatchVersion237;'
M='META-INF/MANIFEST.MF';H='nicoid/helpers.mpe'
FIELDS=('filename','date_time','compress_type','extra','comment','create_system','create_version','extract_version','reserved','volume','internal_attr','external_attr','flag_bits')
VM=['java','-XX:-UsePerfData','-XX:ActiveProcessorCount=2','-XX:+UseSerialGC']
def need(ok,why):
    if not ok:raise ValueError(why)
def sha(path):
    with path.open('rb') as f:return hashlib.file_digest(f,'sha256').hexdigest()
def run(cmd):
    return subprocess.run(list(map(str,cmd)),check=True,text=True,stdout=subprocess.PIPE,stderr=subprocess.PIPE).stdout
def dex_info(d):
    need(len(d)>=112 and d[:8] in (b'dex\n035\0',b'dex\n037\0',b'dex\n038\0',b'dex\n039\0'),'DEX header')
    get=lambda k:int.from_bytes(d[k:k+4],'little')
    need(get(32)==len(d) and get(36)==112 and get(40)==0x12345678 and
         get(104)+get(108)==len(d),'DEX size/endianness')
    need(hashlib.sha1(d[32:]).digest()==d[12:32] and zlib.adler32(d[12:])==get(8),'DEX checksums')
    need(get(88)<=65536 and get(80)<=65536 and get(64)<=65535 and get(72)<=65535,'DEX reference limits')
    return dict(methods=get(88),fields=get(80),types=get(64),protos=get(72),class_defs=get(96))
def inventory_apk(path):
    dex={};resources={}
    with zipfile.ZipFile(path) as z:
        need(len(z.namelist())==len(set(z.namelist())) and z.testzip() is None,'APK ZIP integrity')
        for n in z.namelist():
            d=z.read(n)
            if re.fullmatch(r'classes(?:[2-9]|[1-9]\d+)?\.dex',n):
                need(d[:8]==b'dex\n035\0','applied DEX035 required');dex[n]=dex_info(d)
            else:resources[n]=hashlib.sha256(d).hexdigest()
    return dex,resources
def main():
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument('--repo',type=Path,default=ROOT);p.add_argument('--cache',type=Path,required=True)
    p.add_argument('dev',type=Path);p.add_argument('stable',type=Path);p.add_argument('--applied',nargs=2,type=Path)
    a=p.parse_args();repo=a.repo.resolve();cache=a.cache.resolve()
    need(sha(a.dev)==DEV and sha(a.stable)==STABLE and a.stable.stat().st_size==11512850,'wrong locked MPP')
    pins=json.loads((repo/'porting/revisions/v2.6.3-dev.4/inputs.json').read_text())
    keys=[k for k in sorted(pins) if k.startswith('new/')]
    for k in keys+['deps/ecj.jar']:need(sha(cache/k)==pins[k]['sha256'],'unreviewed tool '+k)
    cp=os.pathsep.join(str(cache/k) for k in keys)
    sys.path.insert(0,str(repo/'.github/scripts'))
    from verify_android_mpp import validate_mpp
    for path,version in ((a.dev,OLD.decode()),(a.stable,NEW.decode())):
        info=validate_mpp(path,version)
        need(info['test_class_audit_dex_count']==11 and info['class_defs']==43,'unexpected Manager or payload inventory')
    with tempfile.TemporaryDirectory() as tmp,zipfile.ZipFile(a.dev) as x,zipfile.ZipFile(a.stable) as y:
        t=Path(tmp);names=x.namelist()
        need(len(names)==154==len(set(names)) and names==y.namelist() and x.comment==y.comment,'archive member/order/comment')
        need(all(all(getattr(i,k)==getattr(j,k) for k in FIELDS) for i,j in zip(x.infolist(),y.infolist())),'archive metadata mutation')
        need({n for n in names if x.read(n)!=y.read(n)}=={M,H},'unauthorized MPP member change')
        manifest=x.read(M);anchor=b'\r\nVersion: '+OLD+b'\r\n'
        need(manifest.count(anchor)==1 and manifest.replace(anchor,b'\r\nVersion: '+NEW+b'\r\n')==y.read(M),'manifest changed outside version')
        need(all(OLD not in y.read(n) for n in names),'development literal remains')
        need(y.read('classes.dex')[:8]==b'dex\n038\0','Manager DEX038')
        for n in names:
            data=y.read(n)
            if data.startswith(b'dex\n'):dex_info(data)
        oldh,newh=[dex_info(z.read(H)) for z in (x,y)]
        need(oldh['class_defs']==newh['class_defs']==3920 and newh['methods']<=65536-8192,'helper inventory/headroom')
        smali=[]
        for i,z in enumerate((x,y)):
            dex=t/f'{i}.dex';dex.write_bytes(z.read(H));out=t/f'v{i}'
            run(VM+['-Xmx220m','-cp',cp,'com.android.tools.smali.baksmali.Main','d','-a','28','-j','1','--classes',VERSION_CLASS,dex,'-o',out])
            files=list(out.rglob('*.smali'));need(len(files)==1 and files[0].name=='PatchVersion237.smali','version class')
            smali.append(files[0].read_bytes())
        literal=b'"'+OLD+b'"'
        need(smali[0].count(literal)==1 and smali[0].replace(literal,b'"'+NEW+b'"')==smali[1],'nonliteral version type change')
        run(VM+['-Xmx512m','-jar',cache/'deps/ecj.jar','-17','-proc:none','-nowarn','-cp',cp,'-d',t,HERE.parent/'v2.6.5-release/ReleaseParity265.java'])
        modes=[('helper',3920,(a.dev,a.stable))]
        if a.applied:modes.append(('apk',21363,a.applied))
        for mode,count,assets in modes:
            def canonical(path):
                text=run(VM+['-Xmx640m','-cp',str(t)+os.pathsep+cp,'ReleaseParity265',path,mode])
                rows=dict(line.split('\t') for line in text.splitlines())
                need(len(rows)==len(text.splitlines()),'duplicate canonical type')
                return rows
            old,new=map(canonical,assets)
            need(old.keys()==new.keys() and len(old)==count,'type set mismatch')
            need({k for k in old if old[k]!=new[k]}=={VERSION_CLASS},'non-version class mutation')
            print('PASS canonical',mode,count,'types: version class only')
    if a.applied:
        old,new=map(inventory_apk,a.applied)
        need(old[1]==new[1] and len(old[1])==2866,'APK resources differ')
        print('PASS APK nonDEX',len(new[1]),'DEX partitions',len(old[0]),'->',len(new[0]))
    print('PASS 154 ZIP members, 11 audited delivery DEX, root/registry/material/Cast and all other bytes preserved',newh)
if __name__=='__main__':main()
