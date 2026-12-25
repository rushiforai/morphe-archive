"""Reproduce the private dev.7 from public v2.6.2 through strict dev.6 hash."""
import argparse,hashlib,subprocess,sys,tempfile
from pathlib import Path
HERE=Path(__file__).resolve().parent
D6=HERE.parent/'v2.6.3-dev.6'
BASE='ed2380daca25a5e2bafd15de7d39e25764bfdfafbe5753ab1ca950b1431d2e45'
def sha(p):return hashlib.sha256(p.read_bytes()).hexdigest()
def check(p,h):
 if sha(p)!=h:raise ValueError('hash mismatch '+p.name)
def run(*a):subprocess.run([str(x) for x in a],check=True)
def main():
 p=argparse.ArgumentParser();p.add_argument('--cache',required=True,type=Path);p.add_argument('--output',required=True,type=Path);p.add_argument('--base-dev6',type=Path,help='Optional already verified byte-identical local dev.6; omitted in CI for full public chain')
 args=p.parse_args();out=args.output.resolve();cache=args.cache.resolve();out.parent.mkdir(parents=True,exist_ok=True)
 with tempfile.TemporaryDirectory(dir=out.parent) as work:
  t=Path(work);d6=t/'base.mpp';ui=t/'ui.mpp'
  if args.base_dev6 is None:run(sys.executable,D6/'reproduce.py','--cache',cache,'--output',d6)
  else:d6=args.base_dev6.resolve()
  check(d6,BASE);run(sys.executable,HERE/'ui/build.py',d6,cache,ui)
  check(ui,(HERE/'ui/candidate.sha256').read_text().split()[0])
  run(sys.executable,HERE/'integrate_cast.py',d6,ui,cache,out)
  run(sys.executable,HERE/'verify_candidate.py',d6,out)
  check(out,(HERE/'candidate.sha256').read_text().split()[0])
 print('PASS byte-pinned private dev.7',sha(out),flush=True)
if __name__=='__main__':main()
