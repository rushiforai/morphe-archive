"""Check the precise dev.20 executable scope, stock application and retained guards."""
import argparse,importlib.util,json,os,re,subprocess,sys,tempfile,zipfile
from pathlib import Path
HERE=Path(__file__).resolve().parent; REPO=HERE.parents[3]
def load(path):
 s=importlib.util.spec_from_file_location(path.stem,path);m=importlib.util.module_from_spec(s);s.loader.exec_module(m);return m
v16=load(HERE.parents[1]/'v2.6.4-dev.16/qa/verify.py');v14=v16.v14;q=v16.q;need=q.need
v14.BASE_MPP='2576648095b3849f4e97b74fedd5b6b2b23dc8bd95ac06e5d1e2c16c4e9aaffa'
v14.BASE_APK='e09b3f2ddcdd792618c5b5d0e78bf418433cd2a1a21b0752011bfa75fcf9b35c'
M='nicoid/method-delta.dex';H='nicoid/helpers.mpe'
REG='app/nicoid/patches/LegacyOkHttpPrune262'
BASE='Lcom/sauzask/nicoid/NicoidVideoInfoFragment'
F=BASE+';';K=BASE+'$k;';S='Le/e/a/SharedThumbnail319;'
P={'Le/e/a/'+n+';' for n in ('PatchVersion237','VideoTabInlineController248','CommentListExtras$Follow')}
SCOPE={H:(P,{S}),M:({F},{K}),'classes.dex':({'L'+REG+';'},set())}
APK=(P|{F,K},{S})
old=b'\r\nVersion: 2.6.4-dev.19\r\n';new=b'\r\nVersion: 2.6.4-dev.20\r\n'
v14.manifest=lambda a,b,n:n(a.count(old)==1 and a.replace(old,new)==b,'wrong manifest')
ENC={'Le/e/a/MyPageRoutes298;','Le/e/a/PlayerPanel311$State;'}
def apk_encoding(a,cp):
 with tempfile.TemporaryDirectory() as t:
  tmp=Path(t);trees=[]
  for i,apk in enumerate(a.applied):
   tree=tmp/str(i);tree.mkdir();trees.append(tree);found=set()
   with zipfile.ZipFile(apk) as z:
    for name in z.namelist():
     if not re.fullmatch(r'classes\d*\.dex',name):continue
     data=z.read(name);types,_=q.dex_stats(data,b'dex\n035\0');present=ENC&types
     if not present:continue
     need(not (present&found),'duplicate encoding-only type');found|=present
     dex=tmp/name;dex.write_bytes(data)
     subprocess.run(['java','-XX:-UsePerfData','-XX:ActiveProcessorCount=1','-Xmx300m','-cp',cp,'com.android.tools.smali.baksmali.Main','d','-a','28','-j','1','--classes',','.join(sorted(present)),str(dex),'-o',str(tree)],check=True)
   need(found==ENC,'encoding-only type missing')
  subprocess.run([sys.executable,'-I','-B',str(HERE/'encoding20.py'),*map(str,trees)],check=True)
def lock_checks(d):
 need(set(d)=={'mpp','apk','changed_entries','payloads','apk_scope','encoding'} and set(d['encoding'])==ENC,'invalid aggregate lock')
 need(d['mpp']==(HERE.parent/'candidate.sha256').read_text().split()[0],'MPP pin')
 need(set(d['payloads'])==set(SCOPE) and set(d['changed_entries'])==set(SCOPE)|{REG+'.class'},'outer/DEX scope')
 for sc,(changed,added) in [(d['payloads'][n],x) for n,x in SCOPE.items()]+[(d['apk_scope'],APK)]:
  v16.v9.scope(sc);need(set(sc['changed'])==changed and set(sc['added'])==added,'executable scope')
def main():
 p=argparse.ArgumentParser(description=__doc__);p.add_argument('baseline',type=Path);p.add_argument('candidate',type=Path);p.add_argument('--cache',type=Path);p.add_argument('--applied',nargs=2,type=Path);a=p.parse_args()
 a.repo=REPO;a.cache=(a.cache or a.baseline.parent).resolve()
 d=json.loads((HERE/'reviewed.json').read_text());lock_checks(d)
 v14.verify_archive(a,d,q);cp=v16.v15.pin_tools(a.cache);v16.gates(a,cp)
 prev=HERE.parents[1]/'v2.6.4-dev.9/qa'
 load(HERE/'root_review20.py').review_root(a.baseline,a.candidate,a.cache,{'added':{S}},prev)
 for name,scope in d['payloads'].items():
  mode=v14.PAYLOADS[name];x=v14.canonical(a.baseline,mode,REPO,a.cache);y=v14.canonical(a.candidate,mode,REPO,a.cache);v14.same_scope(x,y,scope,need)
 if a.applied:
  apk_encoding(a,cp);v14.verify_apk(a,d,q)
 v16.v9.negatives()
 print('PASS reviewed real classes, exact host+Android helper registry delta, common Watch and loading contracts')
if __name__=='__main__':main()
