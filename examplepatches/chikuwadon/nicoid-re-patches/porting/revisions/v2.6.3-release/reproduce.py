"""Reproduce the approved stable MPP from the public v2.6.2 source chain."""
import argparse,hashlib,subprocess,sys,tempfile
from pathlib import Path as P
HERE=P(__file__).resolve().parent
DEV9=HERE.parent/'v2.6.3-dev.9'
BASE='4a74ce0b93d61b96dcf6fa0c0e83d507f1704e7fd645855e0adbc91907aec079'
STABLE='1483abb8db01e9bd3f6eb45b4a0722ecb2379659855be1d5312ed8dd5027ea69'
def sha(p):return hashlib.sha256(p.read_bytes()).hexdigest()
def call(*a):subprocess.run([str(x) for x in a],check=True)
def main():
 p=argparse.ArgumentParser(description=__doc__);p.add_argument('--cache',required=True,type=P);p.add_argument('--output',required=True,type=P);p.add_argument('--base-dev9',type=P)
 a=p.parse_args();out=a.output.resolve();cache=a.cache.resolve();out.parent.mkdir(parents=True,exist_ok=True)
 with tempfile.TemporaryDirectory(dir=out.parent) as wd:
  base=P(wd)/'reviewed-dev9.mpp'
  if a.base_dev9 is None:call(sys.executable,DEV9/'reproduce.py','--cache',cache,'--output',base)
  else:base=a.base_dev9.resolve()
  if sha(base)!=BASE:raise ValueError('incorrect reviewed dev.9 hash')
  call(sys.executable,HERE/'promote.py',base,cache,out)
  if sha(out)!=STABLE:raise ValueError('incorrect stable candidate hash')
 print('PASS exact stable v2.6.3',sha(out),flush=True)
if __name__=='__main__':main()
