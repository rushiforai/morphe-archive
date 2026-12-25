"""Exact, source-derived final-audit overlay of the private dev.8 candidate.
No stock APK, raw user data, or release credentials are build inputs.
"""
import argparse,copy,hashlib,io,json,os,shutil,subprocess,sys,tempfile,zipfile
from pathlib import Path as P
from core_overlay import patch as reviewed_core,BASE,NAMES,must,sha,run
from registry import apply as registry
HERE=P(__file__).resolve().parent
D8=HERE.parent/'v2.6.3-dev.8'
REG='app/nicoid/patches/LegacyOkHttpPrune262'
HELP='nicoid/helpers.mpe';DELTA='nicoid/method-delta.dex';CAST='nicoid/cast-sdk.zip'
H_SEC=('CastRelay','PlaybackUrls','VideoDetails')
NEW=('LegacyRelay9','LegacyRelay9$State')
D_SEC=('e/e/a/o2','e/e/a/o2$b','e/e/a/a3','com/sauzask/nicoid/NicoidVideoFragment','com/sauzask/nicoid/NicoidPopupViewService')
H_API=('DownloadUi115','Mp3Audio214','Mp4Transfer115')
C_API=('PlayerActions281$OpenPicker',)
D_ADDED=('Le/e/a/h;',) # existing stock type, newly included in the method-delta
C_SHARD='sdk-3.dex'
def desc(n):return 'L'+n+';'
def helper(n):return desc('e/e/a/'+n)
def path(n):return n[1:-1]+'.smali'
def read_pin(tools):
 pins=json.loads((HERE.parent/'v2.6.3-dev.4/inputs.json').read_text())
 for k,v in pins.items():must(sha((tools/k).read_bytes())==v['sha256'],'wrong fixed tool '+k)
 return ':'.join(str(tools/k) for k in pins if k.startswith('new/'))
def apache(tools,out):
 p=tools/'material-sdk37/platform-37.2_r02.zip'
 lock=json.loads((D8/'sdk-lock.json').read_text())
 from hashlib import file_digest
 must(p.stat().st_size==lock['bytes'],'platform archive size')
 with p.open('rb') as f:must(file_digest(f,'sha256').hexdigest()==lock['sha256'],'platform archive SHA')
 with p.open('rb') as f:must(file_digest(f,'sha1').hexdigest()==lock['publisher_sha1'],'platform publisher SHA')
 with zipfile.ZipFile(p) as z:b=z.read('android-37.2/optional/org.apache.http.legacy.jar')
 must(len(b)==304659 and sha(b)=='778c2174e5b734900d096da3609b7eefe688e45e9748afa05c4158ee5f6b6e58','Apache SDK API stub SHA')
 f=out/'apache-legacy.jar';f.write_bytes(b);return f
def files(tree):return {x.relative_to(tree).as_posix():sha(x.read_bytes()) for x in tree.rglob('*.smali')}
def zip_update(source,mods):
 target=io.BytesIO()
 with zipfile.ZipFile(io.BytesIO(source)) as z,zipfile.ZipFile(target,'w') as w:
  must(not set(mods)-set(z.namelist()),'unexpected new zip member')
  for e in z.infolist():w.writestr(copy.copy(e),mods.get(e.filename,z.read(e)),compresslevel=9)
 return target.getvalue()
def compile_security(tools,cp,t,sm):
 jar=apache(tools,t)
 cls=t/'relay-classes';cls.mkdir();dex=t/'relay-dex';dex.mkdir()
 java=P(shutil.which('java')).resolve();jdk=java.parent.parent
 run(java,'-XX:ActiveProcessorCount=1','-Xmx180m','-jar',tools/'deps/ecj.jar','-8','-nowarn','-proc:none','-cp',jar,'-d',cls,HERE/'security/LegacyRelay9.java')
 cs=sorted(cls.rglob('*.class'));must({x.relative_to(cls).as_posix() for x in cs}=={'e/e/a/'+n+'.class' for n in NEW},'relay Java class inventory')
 run(java,'-XX:ActiveProcessorCount=1','-Xmx220m','-cp',tools/'deps/r8.jar','com.android.tools.r8.D8','--release','--min-api','26','--thread-count','1','--lib',jdk,'--lib',tools/'deps/api28.jar','--lib',jar,'--output',dex,*cs)
 sm('baksmali','d','-a','26','-j','1',dex/'classes.dex','-o',t/'relay-smali')
 must(set(files(t/'relay-smali'))=={path(helper(n)) for n in NEW},'relay DEX class inventory')
 return t/'relay-smali'
def build(base,tools,out):
 must(sha(base.read_bytes())==BASE,'wrong private dev.8 base')
 cp=read_pin(tools)
 out.parent.mkdir(parents=True,exist_ok=True)
 with tempfile.TemporaryDirectory(dir=out.parent) as tmp,zipfile.ZipFile(base) as z:
  t=P(tmp); java=P(shutil.which('java')).resolve()
  def sm(w,*a):run(java,'-XX:ActiveProcessorCount=1','-XX:+UseSerialGC','-Xmx200m','-cp',cp,'com.android.tools.smali.'+w+'.Main',*a)
  def unpack(key,bs,targets,api=28,debug=True):
   orig=t/(key+'-old.dex');orig.write_bytes(bs);tree=t/(key+'-smali')
   sm('baksmali','d','-a',str(api),'-j','1',*(() if debug else ('--debug-info','false')),'--classes',','.join(targets),orig,'-o',tree)
   before=files(tree);must(set(before)=={path(x) for x in targets},'incomplete '+key+' class extraction')
   return orig,tree,before
  cls=t/'overlay-classes';cls.mkdir()
  run(java,'-XX:ActiveProcessorCount=1','-Xmx170m','-jar',tools/'deps/ecj.jar','-17','-nowarn','-proc:none','-cp',cp,'-d',cls,HERE/'OverlayDex9.java')
  def merge(key,orig,tree,before,added=(),api=28):
   actual=files(tree);added=set(added)
   must(set(actual)==set(before)|{path(x) for x in added},'class inventory mismatch '+key)
   must(all(actual[n]!=before[n] for n in before),'unchanged listed definition '+key)
   donor=t/(key+'-donor.dex');sm('smali','a','-a',str(api),'-j','1',tree,'-o',donor)
   plan=t/(key+'-plan.tsv')
   plan.write_text(''.join('L'+n[:-6]+';\treplace\n' for n in sorted(before))+''.join(x+'\tadd\n' for x in sorted(added)))
   dest=t/(key+'-new.dex');run(java,'-XX:ActiveProcessorCount=1','-XX:+UseSerialGC','-Xmx450m','-cp',str(cls)+':'+cp,'OverlayDex9',api,orig,donor,plan,dest)
   result=dest.read_bytes();must(result[:8]==orig.read_bytes()[:8],'DEX format drift '+key)
   return result
  h,ht,h0=unpack('helpers',z.read(HELP),[helper(x) for x in (*NAMES,*H_SEC,*H_API)])
  d,dt,d0=unpack('delta',z.read(DELTA),[desc(n) for n in D_SEC],api=26,debug=False)
  cb=z.read(CAST)
  with zipfile.ZipFile(io.BytesIO(cb)) as c:shard=c.read(C_SHARD)
  c,ct,c0=unpack('cast',shard,[helper(n) for n in C_API])
  r,rt,r0=unpack('root',z.read('classes.dex'),[desc(REG)],api=26)
  reviewed_core(ht)
  new=compile_security(tools,cp,t,sm)
  run(sys.executable,HERE/'security/apply.py',dt,ht,new)
  run(sys.executable,HERE/'security/legacy_webview.py',dt)
  # The API audit edits each definition once, with no cross-provider movement.
  for n in C_API:
   name=path(helper(n));f=ht/name;must(not f.exists(),'Cast helper relocation collision');shutil.move(ct/name,f)
  run(sys.executable,HERE/'api/apply.py',ht)
  for n in C_API:
   name=path(helper(n));shutil.move(ht/name,ct/name)
  adds=[helper(n) for n in NEW]
  desktop=registry(base,rt,tools,t,adds)
  # The new types must not already exist anywhere else.
  from importlib import import_module
  sys.path.insert(0,str(HERE.parent/'v2.3.2-dependency-audit'));from audit_dependencies import Dex
  old_types=set()
  for name in z.namelist():
   if name.endswith(('.mpe','.dex')):old_types.update(Dex(z.read(name)).classes)
   elif name.endswith('.zip'):
    with zipfile.ZipFile(io.BytesIO(z.read(name))) as inner:
     for n in inner.namelist():
      if n.endswith(('.mpe','.dex')):old_types.update(Dex(inner.read(n)).classes)
  must(not old_types&set(adds),'new helper collides with original payload')
  hb=merge('helpers',h,ht,h0,adds)
  db=merge('delta',d,dt,d0,D_ADDED)
  cs=merge('cast',c,ct,c0)
  rb=merge('root',r,rt,r0,api=26)
  must(rb[:8]==b'dex\n038\0' and hb[:8]==b'dex\n039\0','outer/inner DEX envelope')
  must(int.from_bytes(hb[88:92],'little')<=65536-8192,'helper method reference reserve')
  manifest=z.read('META-INF/MANIFEST.MF');old=b'Version: 2.6.3-dev.8\r\n';must(manifest.count(old)==1,'manifest release anchor')
  mods={HELP:hb,DELTA:db,CAST:zip_update(cb,{C_SHARD:cs}),'classes.dex':rb,REG+'.class':desktop,'META-INF/MANIFEST.MF':manifest.replace(old,b'Version: 2.6.3-dev.9\r\n')}
  # Preserve the original package member order, metadata, and every other byte.
  with zipfile.ZipFile(out,'w') as w:
   for e in z.infolist():w.writestr(copy.copy(e),mods.get(e.filename,z.read(e)),compresslevel=9)
  print('Final audit overlay',sha(out.read_bytes()),'helper free method refs',65536-int.from_bytes(hb[88:92],'little'),flush=True)
if __name__=='__main__':
 p=argparse.ArgumentParser(description=__doc__)
 for n in ('base','tools','output'):p.add_argument(n,type=P)
 build(*[x.resolve() for x in vars(p.parse_args()).values()])
