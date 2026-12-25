"""Recreate the reviewed 18-component Cast closure and linked resource plan.
No user APK, credential or signing key is part of the build inputs."""
import hashlib,json,pathlib as P,shutil,subprocess,sys,tempfile,zipfile
HERE=P.Path(__file__).resolve().parent;REPO=HERE.parents[2];CAST=HERE/'cast';RES=HERE/'resource'
PLAN='ea5b82caae154dbfb8f6913e65622d9282b763136d81165fc21088fe925873b6'
RESOURCE='71f57a3a77d5c8f449931f9109c79e0dbf37e59952654b49781b22712f5b0c83'
R_DEX='1d54af7b4c5081a9e1810e23b5db8d10548222b9871b01c0f6f499870b6ddfa4'
INNER='5d5924a10f0e2bac3df7d9b09b3a62359e731a6bdf55601b42f6cb389d57b21f'
def sha(p):return hashlib.sha256(p.read_bytes()).hexdigest()
def verify(p,h):
 if sha(p)!=h:raise ValueError('unexpected digest '+p.name)
def run(*args):subprocess.run([str(a) for a in args],check=True)
def inner(p):
 with zipfile.ZipFile(p) as z:return hashlib.sha256(z.read('nicoid/cast-sdk.zip')).hexdigest()
def main():
 d6,ui,cache,out=map(lambda p:P.Path(p).resolve(),sys.argv[1:]);vendor=cache/'cast-dev7';vendor.mkdir(parents=True,exist_ok=True)
 # Reuse only public artifact bytes that satisfy each pinned digest.
 locks=[CAST/'final-lock.json',RES/'resource-lock.json',RES/'extra-lock.json']
 for lock in locks:
  for row in json.loads(lock.read_text()):
   for x in [row.get('embedded_baseline'),row['candidate'],row.get('supplement')]:
    if x is None:continue
    fname=x['sha256']+'.'+x['artifact'].rsplit('.',1)[-1]
    if (vendor/fname).exists():continue
    old=next((d/fname for d in [cache/'cast-dev6',cache/'cast'] if (d/fname).is_file()),None)
    if old is not None:verify(old,x['sha256']);shutil.copyfile(old,vendor/fname)
  run(sys.executable,CAST/'fetch_locked.py',lock,vendor)
 tools=cache/'resource-dev6-tools'
 run(sys.executable,RES/'fetch_tools.py',tools)
 with tempfile.TemporaryDirectory(dir=out.parent) as w:
  t=P.Path(w);plan=t/'final-plan';locked=t/'final-lock.json'
  run(sys.executable,RES/'build.py',d6,'-',RES/'resource-lock.json',tools,cache/'new',tools/'desktop.jar',REPO,plan,'--cache',vendor,'--extra',RES/'extra-lock.json','--drift',RES/'drift.json')
  run(sys.executable,RES/'gen_r.py',d6,REPO,cache/'new',plan)
  verify(plan/'resource-plan.json',PLAN);verify(plan/'resources.zip',RESOURCE);verify(plan/'linked-r.dex',R_DEX)
  shutil.copyfile(CAST/'final-lock.json',locked)
  run(sys.executable,CAST/'build_overlay.py',ui,REPO,cache,locked,vendor,'--out',out)
  if inner(out)!=INNER:raise ValueError('unexpected final Cast payload digest')
if __name__=='__main__':main()
