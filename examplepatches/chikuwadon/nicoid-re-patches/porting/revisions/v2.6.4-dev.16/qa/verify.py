"""Fail-closed scope, old-auth ART register flow, and exact APK parity gate."""
import argparse,importlib.util,json,os,re,subprocess,tempfile,zipfile
from pathlib import Path
HERE=Path(__file__).resolve().parent;REPO=HERE.parents[3]
def load(p):
 spec=importlib.util.spec_from_file_location(p.stem,p);m=importlib.util.module_from_spec(spec);spec.loader.exec_module(m);return m
v14=load(HERE.parents[1]/'v2.6.4-dev.14/qa/verify.py')
v15=load(HERE.parents[1]/'v2.6.4-dev.15/qa/verify.py')
q=load(HERE.parents[1]/'v2.6.4-dev.6/qa/verify.py');need=q.need
v9=load(HERE.parents[1]/'v2.6.4-dev.9/qa/verify.py')
H='nicoid/helpers.mpe';T='Le/e/a/LoadingMotion314;'
TYPES={T,'Le/e/a/PatchVersion237;'}
v14.BASE_MPP='f67545c6cf0a2da14bf0c0cdb7a55ef9bfdec796ee4cd1f21b3381bd8ea918e9'
v14.BASE_APK='7b01bf4fa679bdcee229227d1d124f7feeeddbebb27dc5f3c3f2e327080c5865'
def manifest(a,b,need):
 old=b'\r\nVersion: 2.6.4-dev.15\r\n';need(a.count(old)==1 and a.replace(old,b'\r\nVersion: 2.6.4-dev.16\r\n')==b,'manifest version mutation')
v14.manifest=manifest
def reviewed():
 d=json.loads((HERE/'reviewed.json').read_text());need(set(d)=={'mpp','apk','payloads','changed_entries','apk_scope','encoding'},'lock schema')
 need(set(d['payloads'])=={H} and set(d['changed_entries'])=={H},'archive scope')
 for scope in [d['payloads'][H],d['apk_scope']]:
  v9.scope(scope);need(not scope['added'] and set(scope['changed'])==TYPES,'class scope')
 need(not d['encoding'] and d['mpp']==(HERE.parent/'candidate.sha256').read_text().split()[0],'digest/encoding scope')
 return d
def gates(a,cp):
 with tempfile.TemporaryDirectory() as t:
  tmp=Path(t);java=['java','-XX:-UsePerfData','-XX:ActiveProcessorCount=1','-Xmx320m']
  # Preserve the original dev.15 Watch register gate on candidate MPP and APK.
  subprocess.run(java+['-jar',str(a.cache/'deps/ecj.jar'),'-17','-proc:none','-nowarn','-cp',cp,'-d',t,str(HERE.parents[1]/'v2.6.4-dev.15/qa/PlaybackRegisterGate.java')],check=True)
  for asset in [a.candidate,*([a.applied[1]] if a.applied else [])]:
   subprocess.run(java+['-cp',t+os.pathsep+cp,'PlaybackRegisterGate',str(asset)],check=True)
  for asset,label in [(a.baseline,'before'),(a.candidate,'after')]:
   with zipfile.ZipFile(asset) as z:
    dex=tmp/(label+'.dex');dex.write_bytes(z.read(H))
   subprocess.run(java+['-cp',cp,'com.android.tools.smali.baksmali.Main','d','-a','28','-j','1','--classes',T+',Le/e/a/RefreshMotion264;',str(dex),'-o',str(tmp/label)],check=True)
  dirs=[tmp/'before/e/e/a',tmp/'after/e/e/a']
  old,new=[(d/'LoadingMotion314.smali').read_text() for d in dirs]
  pat=r'(?ms)^\.method public static glyph\(.*?^\.end method$'
  need(len(re.findall(pat,old))==len(re.findall(pat,new))==1 and re.sub(pat,'',old)==re.sub(pat,'',new),'non-glyph method changed')
  g=re.search(pat,new).group();need(g.count('->drawRoundRect(')==1 and g.count('->drawCircle(')==1 and g.count('->setStrokeWidth(')==1 and 'Paint$Style;->STROKE' in g,'old outline contract')
  p=[(d/'RefreshMotion264.smali').read_text() for d in dirs];need(p[0]==p[1] and p[0].count('LoadingMotion314;->glyph(')==1,'PTR left common rendering path')
  print('PASS glyph-only mutation, identical PTR delegation and Watch flow')
def main():
 p=argparse.ArgumentParser(description=__doc__);p.add_argument('baseline',type=Path);p.add_argument('candidate',type=Path);p.add_argument('--cache',type=Path);p.add_argument('--applied',nargs=2,type=Path);a=p.parse_args();a.repo=REPO
 a.cache=(a.cache or a.baseline.parent).resolve();a.baseline=a.baseline.resolve();a.candidate=a.candidate.resolve()
 if a.applied:a.applied=[x.resolve() for x in a.applied]
 d=reviewed();cp=v15.pin_tools(a.cache);v14.verify_archive(a,d,q);gates(a,cp)
 x=v14.canonical(a.baseline,'mpp',REPO,a.cache);y=v14.canonical(a.candidate,'mpp',REPO,a.cache);v14.same_scope(x,y,d['payloads'][H],need);print('PASS canonical helper',len(x),len(y))
 if a.applied:
  v14.verify_apk(a,d,q)
  for path in a.applied:
   with zipfile.ZipFile(path) as z:need(len([n for n in z.namelist() if re.fullmatch(r'classes\d*\.dex',n)])==4,'expected four DEX')
 v9.negatives()
if __name__=='__main__':main()
