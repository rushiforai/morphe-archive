"""Build the private dev.6 MPP from the byte-pinned dev.5 source replay.
No original APK, signing key, credential or release workflow is an input."""
import argparse, concurrent.futures, hashlib, json, subprocess, sys, tempfile, urllib.error, urllib.request
from pathlib import Path
HERE=Path(__file__).resolve().parent
PREVIOUS=HERE.parent/'v2.6.3-dev.5'
BASE='a740b684544ae3952b006d40e7a5ccf987b3e38fc180187b4704655f8d96165c'
NETWORK='6ac14566e5889cec54a9b18d928bfd91e28f8bb0f21703829ab19dd35f38700b'
def digest(path):
 with path.open('rb') as f:return hashlib.file_digest(f,'sha256').hexdigest()
def check(p,sha):
 if digest(p)!=sha:raise ValueError('unexpected pinned SHA: '+p.name)
def run(*args):subprocess.run([str(x) for x in args],check=True)
def fetch(row,cache):
 url=row['artifact'];sha=row['sha256'];dest=cache/(sha+'.'+url.rsplit('.',1)[-1])
 if dest.exists():check(dest,sha);return
 urls=list(dict.fromkeys([url,url.replace('repo1.maven.org','repo.maven.apache.org'),url.replace('repo1.maven.org/maven2','maven-central.storage-download.googleapis.com/maven2'),url.replace('dl.google.com/dl/android/maven2','dl.google.com/android/maven2')]))
 err=[]
 for u in urls:
  try:
   with urllib.request.urlopen(u,timeout=90) as r:b=r.read(int(row['bytes'])+1)
  except OSError as e:err.append(str(e));continue
  if len(b)!=row['bytes'] or hashlib.sha256(b).hexdigest()!=sha:raise ValueError('official artifact checksum mismatch: '+u)
  dest.write_bytes(b);return
 raise OSError('official artifact unavailable: '+url+' '+'; '.join(err))
def main():
 p=argparse.ArgumentParser(description=__doc__)
 p.add_argument('--cache',type=Path,required=True)
 p.add_argument('--output',type=Path,required=True)
 p.add_argument('--base-dev5',type=Path,help='Optional already byte-pinned dev.5 local build; CI uses full public chain by default')
 a=p.parse_args();cache=a.cache.resolve();output=a.output.resolve();output.parent.mkdir(parents=True,exist_ok=True)
 with tempfile.TemporaryDirectory(dir=output.parent) as d:
  t=Path(d);previous=t/'dev5.mpp';network=t/'network.mpp'
  if a.base_dev5 is None:run(sys.executable,PREVIOUS/'reproduce.py','--cache',cache,'--output',previous)
  else:previous=a.base_dev5.resolve()
  check(previous,BASE)
  donor=cache/'network-dev6';donor.mkdir(parents=True,exist_ok=True)
  rows=json.loads((HERE/'network/inputs.json').read_text())
  with concurrent.futures.ThreadPoolExecutor(2) as pool:list(pool.map(lambda row:fetch(row,donor),rows))
  run(sys.executable,HERE/'network/update.py',previous,cache,donor,network);check(network,NETWORK)
  # Subsequent Cast and resource stages added by integration.
  run(sys.executable,HERE/'integrate_cast.py',network,cache,output)
  run(sys.executable,HERE/'verify_candidate.py',previous,output)
  check(output,(HERE/'candidate.sha256').read_text().split()[0])
  print('PASS byte-pinned private dev.6',digest(output),flush=True)
if __name__=='__main__':main()
