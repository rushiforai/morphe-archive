"""Promote the exact device-reviewed dev.9 MPP. Change only application/release version."""
import copy,hashlib,json,subprocess,sys,tempfile,zipfile
from pathlib import Path as P
HERE=P(__file__).resolve().parent
DEV9=HERE.parent/'v2.6.3-dev.9'
BASE='4a74ce0b93d61b96dcf6fa0c0e83d507f1704e7fd645855e0adbc91907aec079'
def sha(b):return hashlib.sha256(b).hexdigest()
def must(x,m):
 if not x:raise ValueError(m)
def run(*a):subprocess.run([str(x) for x in a],check=True)
def promote(base,tools,out):
 must(sha(base.read_bytes())==BASE,'wrong approved dev.9 source')
 pins=json.loads((HERE.parent/'v2.6.3-dev.4/inputs.json').read_text())
 for n,row in pins.items():must(sha((tools/n).read_bytes())==row['sha256'],'wrong official build input '+n)
 cp=':'.join(str(tools/k) for k in pins if k.startswith('new/'))
 out.parent.mkdir(parents=True,exist_ok=True)
 with tempfile.TemporaryDirectory(dir=out.parent) as wd,zipfile.ZipFile(base) as z:
  t=P(wd);orig=t/'old.dex';orig.write_bytes(z.read('nicoid/helpers.mpe'));s=t/'smali'
  run('java','-XX:ActiveProcessorCount=1','-XX:+UseSerialGC','-Xmx200m','-cp',cp,'com.android.tools.smali.baksmali.Main','d','-a','28','-j','1','--classes','Le/e/a/PatchVersion237;',orig,'-o',s)
  files=list(s.rglob('*.smali'));must(len(files)==1 and files[0].name=='PatchVersion237.smali','unexpected version class extract')
  p=files[0];text=p.read_text();must(text.count('"2.6.3-dev.9"')==1 and '"2.6.3"' not in text,'version anchor');p.write_text(text.replace('"2.6.3-dev.9"','"2.6.3"'))
  donor=t/'donor.dex';run('java','-XX:ActiveProcessorCount=1','-XX:+UseSerialGC','-Xmx200m','-cp',cp,'com.android.tools.smali.smali.Main','a','-a','28','-j','1',s,'-o',donor)
  classes=t/'classes';classes.mkdir()
  run('java','-XX:ActiveProcessorCount=1','-Xmx170m','-jar',tools/'deps/ecj.jar','-17','-nowarn','-proc:none','-cp',cp,'-d',classes,DEV9/'OverlayDex9.java')
  plan=t/'plan.tsv';plan.write_text('Le/e/a/PatchVersion237;\treplace\n');helper=t/'new.dex'
  run('java','-XX:ActiveProcessorCount=1','-XX:+UseSerialGC','-Xmx450m','-cp',str(classes)+':'+cp,'OverlayDex9','28',orig,donor,plan,helper)
  hb=helper.read_bytes();must(hb[:8]==b'dex\n039\0' and int.from_bytes(hb[88:92],'little')<=65536-8192,'preserve helper DEX envelope')
  mf=z.read('META-INF/MANIFEST.MF');old=b'Version: 2.6.3-dev.9\r\n';must(mf.count(old)==1,'manifest version anchor')
  mods={'nicoid/helpers.mpe':hb,'META-INF/MANIFEST.MF':mf.replace(old,b'Version: 2.6.3\r\n')}
  with zipfile.ZipFile(out,'w') as w:
   for e in z.infolist():w.writestr(copy.copy(e),mods.get(e.filename,z.read(e)),compresslevel=9)
 with zipfile.ZipFile(base) as a,zipfile.ZipFile(out) as b:
  must(a.namelist()==b.namelist() and len(b.namelist())==140 and b.testzip() is None,'stable archive integrity')
  must({n for n in a.namelist() if a.read(n)!=b.read(n)}==set(mods),'stable archive changes')
  must(all(b'2.6.3-dev.9' not in b.read(n) for n in b.namelist()),'development version leaked')
 print('STABLE v2.6.3',sha(out.read_bytes()),out.stat().st_size,'only version metadata + one helper class',flush=True)
if __name__=='__main__':promote(*[P(x).resolve() for x in sys.argv[1:]])
