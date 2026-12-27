"""Private dev.17 compiled archive and (optionally) stock-applied APK fail-closed parity gate."""
import argparse,hashlib,importlib.util,io,json,os,re,subprocess,sys,tempfile,zipfile
from pathlib import Path
HERE=Path(__file__).resolve().parent;REPO=HERE.parents[3];PREV=HERE.parents[1]
def load(p):
 spec=importlib.util.spec_from_file_location(p.stem,p);m=importlib.util.module_from_spec(spec);spec.loader.exec_module(m);return m
v16=load(PREV/'v2.6.4-dev.16/qa/verify.py');v14=v16.v14;q=v16.q;need=q.need
H='nicoid/helpers.mpe';C='nicoid/cast-sdk.zip';S='sdk-1.dex';N=C+'!'+S
CHANGED={H:{'Le/e/a/'+x+';' for x in ('PageCache','PatchVersion237','PredictiveBack264','SessionCookies194','VideoTabInlineController248')},N:{'Lapp/nicoid/castmigration/NicoidCastSession;'}}
v14.BASE_MPP='4759574630220abcb852c22ad6b46596ec3c063bfda27a1f128074712e551257'
v14.BASE_APK='f701ef46f7ac7983b7993721e262da93fbf846d8ef928f8158f7cfa040f1ef36'
old=b'\r\nVersion: 2.6.4-dev.16\r\n';new=b'\r\nVersion: 2.6.4-dev.17\r\n'
v14.manifest=lambda a,b,n:n(a.count(old)==1 and a.replace(old,new)==b,'unreviewed manifest change')
def descriptors(asset,key,cache):
 if key==H:return v14.canonical(asset,'mpp',REPO,cache)
 with tempfile.TemporaryDirectory() as t,zipfile.ZipFile(asset) as z,zipfile.ZipFile(io.BytesIO(z.read(C))) as inner:
  wrap=Path(t)/'wrap.zip'
  with zipfile.ZipFile(wrap,'w') as out:out.writestr(H,inner.read(S))
  return v14.canonical(wrap,'mpp',REPO,cache)
def main():
 p=argparse.ArgumentParser(description=__doc__);p.add_argument('baseline',type=Path);p.add_argument('candidate',type=Path);p.add_argument('--cache',type=Path);p.add_argument('--applied',nargs=2,type=Path);a=p.parse_args();a.repo=REPO;a.cache=(a.cache or a.baseline.parent).resolve()
 d=json.loads((HERE/'reviewed.json').read_text());need(set(d)=={'mpp','apk','payloads','changed_entries','apk_scope','encoding'},'review lock shape')
 need(set(d['payloads'])==set(CHANGED) and set(d['changed_entries'])=={H,C,N},'changed archive scope')
 for k,types in CHANGED.items():
  scope=d['payloads'][k];v16.v9.scope(scope);need(not scope['added'] and set(scope['changed'])==types,'unexpected classes')
 ap=d['apk_scope'];v16.v9.scope(ap);need(not ap['added'] and set(ap['changed'])==set.union(*CHANGED.values()) and not d['encoding'],'unexpected applied classes')
 need(d['mpp']==(HERE.parent/'candidate.sha256').read_text().split()[0],'pins differ')
 cp=v16.v15.pin_tools(a.cache);v14.verify_archive(a,d,q)
 for key in CHANGED:
  v14.same_scope(descriptors(a.baseline,key,a.cache),descriptors(a.candidate,key,a.cache),d['payloads'][key],need)
 # Reuse the real dev.15 transport register gate and dev.16 outline/PTR wiring assertions.
 v16.gates(a,cp)
 if a.applied:v14.verify_apk(a,d,q)
 v16.v9.negatives();print('PASS dev.17 scoped cache/session/Cast/motion edits; all unchanged definitions verified')
if __name__=='__main__':main()
