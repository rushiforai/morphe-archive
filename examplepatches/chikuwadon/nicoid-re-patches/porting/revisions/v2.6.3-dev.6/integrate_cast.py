"""Compose only the locked, reviewed Cast DEX/resource groups in order."""
import hashlib,json,shutil,subprocess,sys,tempfile,zipfile
from pathlib import Path
HERE=Path(__file__).resolve().parent
REPO=HERE.parents[2]
CAST=HERE/'cast';RES=HERE/'resource'
def run(*a):subprocess.run([str(x) for x in a],check=True)
def sha(p):return hashlib.sha256(p.read_bytes()).hexdigest()
def inner(p):
 with zipfile.ZipFile(p) as z:return hashlib.sha256(z.read('nicoid/cast-sdk.zip')).hexdigest()
def main():
 network,cache,out=[Path(a).resolve() for a in sys.argv[1:]]
 vendor=cache/'cast-dev6';vendor.mkdir(parents=True,exist_ok=True)
 # Reuse public artifact cache from the already hash-gated dev.5 replay.
 previous=cache/'cast'
 for lock in sorted((CAST/'locks').glob('*.json')):
  for row in json.loads(lock.read_text()):
   for item in (row.get('embedded_baseline'),row['candidate'],row.get('supplement')):
    if item is None:continue
    f=item['sha256']+'.'+item['artifact'].rsplit('.',1)[1]
    if not (vendor/f).exists() and (previous/f).is_file():
     if sha(previous/f)!=item['sha256']:raise ValueError('prior cache mismatch')
     shutil.copyfile(previous/f,vendor/f)
  run(sys.executable,CAST/'fetch_locked.py',lock,vendor)
 tools=cache/'resource-dev6-tools'
 run(sys.executable,RES/'fetch_tools.py',tools)
 with tempfile.TemporaryDirectory(dir=out.parent) as d:
  t=Path(d);pure=t/'pure.mpp'
  run(sys.executable,CAST/'replay.py',network,REPO,cache,pure,vendor)
  if inner(pure)!='cd85580539c33052c1d41199378bb9145f430a9db9d86c483f1fa837327870fb':raise ValueError('unexpected pure Cast hash')
  # Plan the resource additions from the checked pure state before mutating
  # any resource-related R classes. Plans are derived from upstream AARs and
  # the already public baseline MPP payload, never from the user's stock APK.
  plans=[
   ('vector-plan',['vectordrawable','vectordrawable-animated'],'eb262d530396e2239c35154e7c1e0926119aa709aab39d404493cbef28035132'),
   ('small-plan',['loader','vectordrawable','vectordrawable-animated'],'42c476593481bc4368e9a5c0fc17ac6349749f913c4d840084cf51e68684c24e'),
   ('media-plan',['mediarouter','media'],'e6c0a485b7d4390ba7384df61dee7135e739628aa3e7be5177310bce243a4ddb')]
  for name,mods,expected in plans:
   dest=t/name
   run(sys.executable,RES/'extra_resources.py',pure,'-',vendor,vendor,tools,tools/'desktop.jar',REPO,dest,'--smali-tools',cache/'new','--modules',*mods)
   if sha(dest/'resource-plan.json')!=expected:raise ValueError('resource plan mismatch '+name)
  if sha(t/'media-plan/resources.zip')!='766b40d2e6f44d081298462e1fbd8592ade1984c827b2c642bc26c744afa97e9':raise ValueError('resource payload mismatch')
  state=pure
  for seq,name in [(5,'vector'),(6,'loader'),(7,'media')]:
   lock=t/f'{name}-lock.json';shutil.copyfile(CAST/f'locks/{seq:02}-{name}.json',lock)
   dest=t/(name+'.mpp')
   run(sys.executable,CAST/'build_overlay.py',state,REPO,cache,lock,vendor,'--out',dest)
   state=dest
  run(sys.executable,CAST/'markers.py',state,CAST/'locks/04-markers.json',out,vendor)
if __name__=='__main__':main()
