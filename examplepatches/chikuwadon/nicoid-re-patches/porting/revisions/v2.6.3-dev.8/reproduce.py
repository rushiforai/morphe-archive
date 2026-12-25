"""Source-only private dev.8 reconstruction, defaulting to the public v2.6.2 base."""
import argparse,hashlib,json,subprocess,sys,tempfile
from pathlib import Path
HERE=Path(__file__).resolve().parent;D7=HERE.parent/'v2.6.3-dev.7'
BASE='6c86b8dee0656030134743b9abd3438dca41f9ba844ba1d8182d087a3625743d'
def sha(p):return hashlib.sha256(p.read_bytes()).hexdigest()
def check(p,h):
 if sha(p)!=h:raise ValueError('fixed hash mismatch '+p.name)
def run(*a):subprocess.run([str(x) for x in a],check=True)
def main():
 p=argparse.ArgumentParser(description=__doc__);p.add_argument('--cache',required=True,type=Path);p.add_argument('--output',required=True,type=Path);p.add_argument('--base-dev7',type=Path,help='Local exact dev.7 replay only; CI omits this')
 a=p.parse_args();cache=a.cache.resolve();out=a.output.resolve();out.parent.mkdir(exist_ok=True,parents=True)
 with tempfile.TemporaryDirectory(dir=out.parent) as wd:
  t=Path(wd);base=t/'dev7.mpp'
  if a.base_dev7 is None:run(sys.executable,D7/'reproduce.py','--cache',cache,'--output',base)
  else:base=a.base_dev7.resolve()
  check(base,BASE)
  run(sys.executable,HERE/'fetch_material_inputs.py',cache)
  mat=t/'material';sdk=cache/'material-sdk37/android.jar';aapt=cache/'resource-dev6-tools/aapt2'
  run(sys.executable,HERE/'material/build.py',base,cache,sdk,aapt,mat,'--cache',cache/'material-dev8','--api-versions',cache/'material-sdk37/api-versions.xml')
  plan=HERE/'material-integration-lock.json';d=json.loads(plan.read_text())
  check(mat/'material-slider.mpe',d['new_sha256']);check(mat/'material-plan.json',d['material_plan_sha256'])
  run(sys.executable,HERE/'build.py',base,cache,out,mat/'material-slider.mpe',plan,mat/'notices')
  run(sys.executable,HERE/'verify_candidate.py',base,out,plan)
  check(out,(HERE/'candidate.sha256').read_text().split()[0])
 print('PASS byte-pinned private dev.8',sha(out),flush=True)
if __name__=='__main__':main()
