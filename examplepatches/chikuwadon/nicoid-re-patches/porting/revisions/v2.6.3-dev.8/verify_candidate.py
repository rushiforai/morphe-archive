"""Dev.8 exact archive/class scope, Manager API26 and DEX checksum gate."""
import hashlib,importlib.util,json,sys,zipfile
from pathlib import Path as P
HERE=P(__file__).resolve().parent
sys.path.insert(0,str(HERE.parents[2]/'.github/scripts'))
from verify_android_mpp import validate_mpp
spec=importlib.util.spec_from_file_location('previous',(HERE.parent/'v2.6.3-dev.7/verify_candidate.py'))
v=importlib.util.module_from_spec(spec);spec.loader.exec_module(v)
from rebind_material import Dex,BASE,ASSET as MAT,REG,KEY
from build import version_dex
H=hashlib.sha256
def must(x,m):
 if not x:raise ValueError(m)
def sha(b):return H(b).hexdigest()
base,out,plan=[P(p).resolve() for p in sys.argv[1:]]
must(sha(base.read_bytes())==BASE,'wrong baseline MPP')
lock=json.loads(plan.read_text())
validate_mpp(out,'2.6.3-dev.8')
with zipfile.ZipFile(base) as a,zipfile.ZipFile(out) as b:
 old=set(a.namelist());new=set(b.namelist());must(len(new)==len(b.namelist()) and not b.testzip(),'ZIP integrity')
 root='app/nicoid/patches/'
 expected_add={root+'LegacyCommonsClosure8.class'}|set(lock['notice_sha256'])
 expected_mod={'META-INF/MANIFEST.MF','nicoid/helpers.mpe','classes.dex',MAT}|{root+x+'.class' for x in ('LegacyOkHttpPrune262','MaterialPilotExtension','NicoidModPatchKt')}
 must(new-old==expected_add and not old-new,'archive member add/remove scope')
 must({n for n in old if a.read(n)!=b.read(n)}==expected_mod,'archive byte change scope')
 must(b.read('META-INF/MANIFEST.MF')==a.read('META-INF/MANIFEST.MF').replace(b'Version: 2.6.3-dev.7\r\n',b'Version: 2.6.3-dev.8\r\n'),'manifest version only')
 x=b.read(MAT);must(sha(x)==lock['new_sha256'] and x[:8]==a.read(MAT)[:8],'frozen Material DEX')
 da,db=set(Dex(a.read(MAT)).classes),set(Dex(x).classes)
 must(sorted(db-da)==lock['added_types'] and sorted(da-db)==lock['removed_types'],'exact Material type inventory')
 ma,mb=a.read('classes.dex'),b.read('classes.dex')
 must(mb[:8]==b'dex\n038\0' and set(Dex(mb).classes)==set(Dex(ma).classes)|{'L'+root+'LegacyCommonsClosure8;'},'Manager outer format/type scope')
 for n,digest in lock['notice_sha256'].items():must(sha(b.read(n))==digest,'notice digest')
 must(all(a.read(n)==b.read(n) for n in ('nicoid/cast-sdk.zip','nicoid/resources.zip','nicoid/method-delta.dex')),'unexpected Cast/resources/stock delta change')
 h=b.read('nicoid/helpers.mpe');must(set(Dex(h).classes)==set(Dex(a.read('nicoid/helpers.mpe')).classes),'helper class scope')
 must(h==version_dex(a.read('nicoid/helpers.mpe')),'helper version-only byte mutation')
 must(int.from_bytes(h[88:92],'little')<=65536-8192,'helper headroom')
 print('PASS dev.8',v.walk(b),'DEX; material types',len(da),'->',len(db),'outer DEX038; archive scope matches exact plan')
