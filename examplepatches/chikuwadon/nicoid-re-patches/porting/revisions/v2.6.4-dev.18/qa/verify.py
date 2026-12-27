"""Check dev.18 class parity, memory/wide register flow and old Watch/outline contracts."""
import argparse,importlib.util,json,os,re,subprocess,tempfile,zipfile
from pathlib import Path
HERE=Path(__file__).resolve().parent;REPO=HERE.parents[3]
def load(p):
 spec=importlib.util.spec_from_file_location(p.stem,p);m=importlib.util.module_from_spec(spec);spec.loader.exec_module(m);return m
v16=load(HERE.parents[1]/'v2.6.4-dev.16/qa/verify.py');q=v16.q;v14=v16.v14;need=q.need
H='nicoid/helpers.mpe';CHANGED={'Le/e/a/'+s+';' for s in ('PageCache','PredictiveBack264','PatchVersion237')}
v14.BASE_MPP='1cdfc8d46ccbd6f10668bb1eb595ebd29a995f66a07682419015dc6595a4a8ba';v14.BASE_APK='603addb658492d4a018de7dac5992ade2593bd47b859d068e5f03d8f82257637'
old=b'\r\nVersion: 2.6.4-dev.17\r\n';new=b'\r\nVersion: 2.6.4-dev.18\r\n'
v14.manifest=lambda a,b,n:n(a.count(old)==1 and a.replace(old,new)==b,'unexpected manifest')
def gates(a,cp):
 vm=['java','-XX:ActiveProcessorCount=1','-XX:-UsePerfData','-Xmx400m']
 with tempfile.TemporaryDirectory() as t:
  t=Path(t);subprocess.run(vm+['-jar',str(a.cache/'deps/ecj.jar'),'-17','-proc:none','-nowarn','-cp',cp,'-d',str(t),str(HERE/'CacheReg.java'),str(HERE/'Callers.java')],check=True)
  java=vm+['-cp',str(t)+os.pathsep+cp]
  subprocess.run(java+['CacheReg',str(a.candidate)],check=True)
  if a.applied:
   subprocess.run(java+['CacheReg',str(a.applied[1])],check=True)
   for f,stage in zip(a.applied,('before','after')):subprocess.run(java+['Callers',str(f),stage],check=True)
def main():
 p=argparse.ArgumentParser(description=__doc__);p.add_argument('baseline',type=Path);p.add_argument('candidate',type=Path);p.add_argument('--cache',type=Path);p.add_argument('--applied',nargs=2,type=Path);a=p.parse_args();a.cache=(a.cache or a.baseline.parent).resolve();a.repo=REPO
 d=json.loads((HERE/'reviewed.json').read_text())
 need(set(d)=={'mpp','apk','encoding','apk_scope','payloads','changed_entries'} and not d['encoding'] and d['mpp']==(HERE.parent/'candidate.sha256').read_text().split()[0],'reviewed lock')
 need(set(d['changed_entries'])=={H} and set(d['payloads'])=={H},'payload edits')
 for s in [d['payloads'][H],d['apk_scope']]:v16.v9.scope(s);need(not s['added'] and set(s['changed'])==CHANGED,'type edits')
 cp=v16.v15.pin_tools(a.cache)
 v14.verify_archive(a,d,q);v16.gates(a,cp);gates(a,cp)
 x=v14.canonical(a.baseline,'mpp',REPO,a.cache);y=v14.canonical(a.candidate,'mpp',REPO,a.cache);v14.same_scope(x,y,d['payloads'][H],need)
 if a.applied:v14.verify_apk(a,d,q)
 v16.v9.negatives()
 print('PASS cache-only/gesture-allocation deltas and shared register/outline contracts')
if __name__=='__main__':main()
