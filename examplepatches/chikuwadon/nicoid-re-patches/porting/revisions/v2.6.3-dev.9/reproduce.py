"""Build the private audit candidate from the fixed public v2.6.2 source chain."""
import argparse,hashlib,subprocess,sys,tempfile
from pathlib import Path as P
from core_overlay import BASE
from verify_candidate import run
HERE=P(__file__).resolve().parent
def sha(p):return hashlib.sha256(p.read_bytes()).hexdigest()
def call(*a):subprocess.run([str(x) for x in a],check=True)
def main():
 p=argparse.ArgumentParser(description=__doc__)
 p.add_argument('--cache',type=P,required=True);p.add_argument('--output',type=P,required=True);p.add_argument('--base-dev8',type=P)
 a=p.parse_args();cache=a.cache.resolve();out=a.output.resolve();out.parent.mkdir(parents=True,exist_ok=True)
 with tempfile.TemporaryDirectory(dir=out.parent) as wd:
  base=P(wd)/'dev8.mpp'
  if a.base_dev8 is None:call(sys.executable,HERE.parent/'v2.6.3-dev.8/reproduce.py','--cache',cache,'--output',base)
  else:base=a.base_dev8.resolve()
  if sha(base)!=BASE:raise ValueError('fixed base mismatch')
  call(sys.executable,HERE/'build.py',base,cache,out)
  run(base,out)
  if sha(out)!=(HERE/'candidate.sha256').read_text().split()[0]:raise ValueError('candidate byte hash mismatch')
 print('PASS byte-pinned private dev.9',sha(out),flush=True)
if __name__=='__main__':main()
