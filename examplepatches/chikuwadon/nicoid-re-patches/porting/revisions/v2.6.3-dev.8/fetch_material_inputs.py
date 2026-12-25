"""Fetch only hash-verified official Material compiler inputs and Android SDK."""
import concurrent.futures,hashlib,json,os,shutil,sys,tempfile,urllib.request,zipfile
from pathlib import Path as P
HERE=P(__file__).resolve().parent
def sha(p,algo='sha256'):
 with p.open('rb') as f:return hashlib.file_digest(f,algo).hexdigest()
def valid(p,row):return p.is_file() and p.stat().st_size==row['bytes'] and sha(p)==row['sha256']
def acquire(dst,row):
 if dst.exists():
  if not valid(dst,row):raise ValueError('cached input mismatch '+dst.name)
  return
 dst.parent.mkdir(exist_ok=True,parents=True)
 urls=[row.get('artifact',row.get('url'))]
 old='https://repo.maven.apache.org/maven2/'
 if urls[0].startswith(old):urls.append('https://maven-central.storage-download.googleapis.com/maven2/'+urls[0][len(old):])
 old='https://dl.google.com/dl/android/maven2/'
 if urls[0].startswith(old):urls.append('https://dl.google.com/android/maven2/'+urls[0][len(old):])
 err=[]
 for url in urls:
  tmp=None
  try:
   with tempfile.NamedTemporaryFile(dir=dst.parent,delete=False) as f:
    tmp=P(f.name)
    req=urllib.request.Request(url,headers={'Accept-Encoding':'identity'})
    with urllib.request.urlopen(req,timeout=120) as resp:
     size=0
     while (b:=resp.read(1024*1024)):
      size+=len(b)
      if size>row['bytes']:raise ValueError('official input too large')
      f.write(b)
   if not valid(tmp,row):raise ValueError('official input SHA-256/size mismatch '+dst.name)
   os.replace(tmp,dst);return
  except OSError as e:err.append(type(e).__name__+': '+str(e)[:200])
  finally:
   if tmp is not None:tmp.unlink(missing_ok=True)
 raise RuntimeError('official input unavailable '+dst.name+': '+str(err))
def main():
 cache=P(sys.argv[1]).resolve();vendor=cache/'material-dev8';vendor.mkdir(exist_ok=True,parents=True)
 rows=json.loads((HERE/'material/inputs.lock.json').read_text())
 seen={}
 for row in rows:
  n=row['sha256']+'.'+row['artifact'].rsplit('.',1)[-1];seen[n]=row
 def one(pair):
  n,row=pair;d=vendor/n
  if not d.exists():
   p=next((cache/k/n for k in ('cast-dev7','cast-dev6','cast') if (cache/k/n).is_file()),None)
   if p:
    if not valid(p,row):raise ValueError('reused official artifact mismatch '+n)
    shutil.copyfile(p,d)
  acquire(d,row)
 with concurrent.futures.ThreadPoolExecutor(4) as pool:list(pool.map(one,seen.items()))
 lock=json.loads((HERE/'sdk-lock.json').read_text());sdk=cache/'material-sdk37';sdk.mkdir(exist_ok=True)
 dst=sdk/'android.jar';archive=sdk/'platform-37.2_r02.zip'
 if not dst.exists():
  acquire(archive,lock)
  if sha(archive,'sha1')!=lock['publisher_sha1']:raise ValueError('publisher Android SDK SHA1 mismatch')
  with zipfile.ZipFile(archive) as z:
   data=z.read(lock['entry']);api=z.read(lock['api_index_entry'])
   if hashlib.sha256(api).hexdigest()!=lock['api_index_sha256']:raise ValueError('official API version table mismatch')
   if len(data)!=lock['extracted_bytes'] or hashlib.sha256(data).hexdigest()!=lock['extracted_sha256']:raise ValueError('SDK extraction mismatch')
   dst.write_bytes(data);(sdk/'api-versions.xml').write_bytes(api)
 if not dst.is_file() or dst.stat().st_size!=lock['extracted_bytes'] or sha(dst)!=lock['extracted_sha256']:raise ValueError('wrong SDK jar')
 if not (sdk/'api-versions.xml').is_file() or sha(sdk/'api-versions.xml')!=lock['api_index_sha256']:raise ValueError('wrong API versions index')
 print('PASS',len(seen),'hash-verified official Material inputs and SDK 37.2',flush=True)
if __name__=='__main__':main()
