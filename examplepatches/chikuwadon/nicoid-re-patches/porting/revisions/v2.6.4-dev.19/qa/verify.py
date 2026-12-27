"""Validate private dev.19: one version literal, lossless storage changes, no Android dependency change."""
import argparse,copy,importlib.util,io,json,os,subprocess,tempfile,zipfile
from pathlib import Path
HERE=Path(__file__).resolve().parent;REPO=HERE.parents[3]
def load(path):
 s=importlib.util.spec_from_file_location(path.stem,path);m=importlib.util.module_from_spec(s);s.loader.exec_module(m);return m
v16=load(HERE.parents[1]/'v2.6.4-dev.16/qa/verify.py');v14=v16.v14;q=v16.q;need=q.need
repack=load(HERE.parent/'compression/verify_repack.py')
H='nicoid/helpers.mpe';C='nicoid/cast-sdk.zip';V='Le/e/a/PatchVersion237;'
v14.BASE_MPP='dbad3b7f135ae666c597022e312b0b7141863d66ebf0482e6e3c719bc23cf342';v14.BASE_APK='cd1e7d6749b1076508719ddf2ba4652e5b0a7534608341f64b5c6716dbc08170'
old=b'\r\nVersion: 2.6.4-dev.18\r\n';new=b'\r\nVersion: 2.6.4-dev.19\r\n'
v14.manifest=lambda a,b,n:n(a.count(old)==1 and a.replace(old,new)==b,'manifest')
def headers(a,b):
 z0,before=repack.readzip(a.read_bytes());z1,after=repack.readzip(b.read_bytes())
 need(z0.namelist()==z1.namelist() and len(before)==len(after)==140,'header inventory')
 for (i,x,h,c),(j,y,jh,jc) in zip(before,after):
  need(repack.normalized_local(h)==repack.normalized_local(jh) and repack.normalized_central(c)==repack.normalized_central(jc),'changed non-size ZIP header')
  if i.filename==C:repack.compare(x,y,C)
  elif i.filename not in (H,v14.M):need(i.CRC==j.CRC and q.sha(x)==q.sha(y),'changed unaffected entry')
def inspect_archive(a,lock):
 # Reconstruct the independently pinned, ordinary engine output. Only the
 # already verified inner Cast container encoding is replaced by its parent.
 # The historical gate can then run unmodified; its mandatory raw nested-Dex
 # checks are not weakened to allow a general nested archive rewrite.
 need(q.file_sha(a.baseline)==v14.BASE_MPP and q.file_sha(a.candidate)==lock['mpp'],'archive pin')
 with zipfile.ZipFile(a.baseline) as before,zipfile.ZipFile(a.candidate) as final:
  need(q.sha(final.read(C))==lock['changed_entries'][C] and final.testzip() is None,'stored candidate Cast/CRC')
  with tempfile.TemporaryDirectory() as t:
   normal=Path(t)/'normal.mpp'
   with zipfile.ZipFile(normal,'w') as out:
    for info in final.infolist():
     data=before.read(C) if info.filename==C else final.read(info)
     out.writestr(copy.copy(info),data,compresslevel=9)
   expected=(HERE.parent/'uncompressed-source.sha256').read_text().split()[0]
   need(q.file_sha(normal)==expected,'pinned uncompressed-recipe intermediate')
   intermediate=dict(lock,mpp=expected,changed_entries={H:lock['changed_entries'][H]})
   aa=copy.copy(a);aa.candidate=normal;v14.verify_archive(aa,intermediate,q)
 headers(a.baseline,a.candidate)
def main():
 p=argparse.ArgumentParser(description=__doc__);p.add_argument('baseline',type=Path);p.add_argument('candidate',type=Path);p.add_argument('--cache',type=Path);p.add_argument('--applied',nargs=2,type=Path);a=p.parse_args();a.repo=REPO;a.cache=(a.cache or a.baseline.parent).resolve()
 lock=json.loads((HERE/'reviewed.json').read_text());need(set(lock)=={'mpp','apk','payloads','changed_entries','apk_scope','encoding'} and not lock['encoding'],'review shape')
 need(lock['mpp']==(HERE.parent/'candidate.sha256').read_text().split()[0] and set(lock['payloads'])=={H} and set(lock['changed_entries'])=={H,C},'lock entries')
 for scope in (lock['payloads'][H],lock['apk_scope']):v16.v9.scope(scope);need(not scope['added'] and set(scope['changed'])=={V},'only version allowed')
 inspect_archive(a,lock)
 cp=v16.v15.pin_tools(a.cache);v16.gates(a,cp)
 before=v14.canonical(a.baseline,'mpp',REPO,a.cache);after=v14.canonical(a.candidate,'mpp',REPO,a.cache);v14.same_scope(before,after,lock['payloads'][H],need)
 if a.applied:v14.verify_apk(a,lock,q)
 # The previous candidate's exact immutable digest plus this one-class diff
 # preserves all cache/session/Cast gates; run Watch/outline above once more.
 v16.v9.negatives();print('PASS unchanged Android application bytecode apart from version; strict container metadata and Cast closure')
if __name__=='__main__':main()
