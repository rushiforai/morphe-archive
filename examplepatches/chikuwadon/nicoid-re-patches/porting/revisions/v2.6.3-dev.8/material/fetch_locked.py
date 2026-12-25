"""Acquire only the officially published SHA-locked Material input artifacts."""
import argparse,concurrent.futures as F,hashlib,json,pathlib as P,urllib.request as U,urllib.parse as Q
a=argparse.ArgumentParser();a.add_argument('lock',type=P.Path);a.add_argument('cache',type=P.Path);p=a.parse_args();p.cache.mkdir(parents=True,exist_ok=True)
def fetch(c):
 url=c['artifact'];h=c['sha256'];u=Q.urlparse(url)
 assert u.scheme=='https' and u.hostname in ('dl.google.com','repo1.maven.org','repo.maven.apache.org','maven-central.storage-download.googleapis.com') and url.endswith(('.aar','.jar'))
 f=p.cache/(h+'.'+url.rsplit('.',1)[-1])
 def check(b):
  alg,pub=c['publisher_checksum'].split(':');assert len(b)==c['bytes'] and hashlib.sha256(b).hexdigest()==h and hashlib.new(alg,b).hexdigest()==pub
 if f.is_file():check(f.read_bytes());return
 for alt in dict.fromkeys([url,url.replace('repo1.maven.org','repo.maven.apache.org'),url.replace('repo1.maven.org/maven2','maven-central.storage-download.googleapis.com/maven2'),url.replace('dl.google.com/dl/android/maven2','dl.google.com/android/maven2')]):
  try:
   with U.urlopen(alt,timeout=60)as r:b=r.read()
  except OSError:continue
  check(b);f.write_bytes(b);return
 raise RuntimeError('official input download failed '+url)
rows=json.loads(p.lock.read_bytes())
with F.ThreadPoolExecutor(6)as ex:list(ex.map(fetch,rows))
print('verified',len(rows),'official publisher-digest and SHA256 artifacts')
