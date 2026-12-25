"""Acquire exact previously reviewed Cast inputs. No mutable versions or private APK required."""
import argparse,concurrent.futures as F,hashlib,json,pathlib as P,urllib.request as U,urllib.parse as Q
p=argparse.ArgumentParser();p.add_argument('lock',type=P.Path);p.add_argument('cache',type=P.Path);a=p.parse_args();a.cache.mkdir(exist_ok=True,parents=True)
def fetch(x):
 url=x['artifact'];dig=x['sha256'];parsed=Q.urlparse(url)
 if parsed.scheme!='https' or parsed.hostname not in ('dl.google.com','maven.google.com','repo1.maven.org','repo.maven.apache.org','maven-central.storage-download.googleapis.com') or x['artifact'].rsplit('.',1)[-1] not in ('jar','aar') or len(dig)!=64:raise ValueError(url)
 file=a.cache/(dig+'.'+url.rsplit('.',1)[1])
 if file.exists():
  if hashlib.sha256(file.read_bytes()).hexdigest()!=dig:raise ValueError('cache SHA mismatch '+url)
  return
 err=None
 for u in dict.fromkeys([url,url.replace('dl.google.com/dl/android/maven2','dl.google.com/android/maven2').replace('repo1.maven.org/maven2','maven-central.storage-download.googleapis.com/maven2'),url.replace('repo1.maven.org','repo.maven.apache.org')]):
  try:
   with U.urlopen(u,timeout=60) as resp:b=resp.read()
  except OSError as e:err=e;continue
  if len(b)!=x['bytes'] or hashlib.sha256(b).hexdigest()!=dig:raise ValueError('upstream SHA mismatch '+u)
  file.write_bytes(b);return
 raise RuntimeError(url) from err
rows=json.loads(a.lock.read_bytes());locks={c['sha256']:c for r in rows for c in [r.get('embedded_baseline'),r['candidate']]+([r['supplement']] if 'supplement' in r else []) if c}
with F.ThreadPoolExecutor(8) as ex:list(ex.map(fetch,locks.values()))
print('Verified',len(locks),'locked artifacts')
