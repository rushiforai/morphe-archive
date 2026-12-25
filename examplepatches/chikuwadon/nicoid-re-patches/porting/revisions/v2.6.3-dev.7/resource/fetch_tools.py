"""Acquire the fixed, official AAPT2, SDK and Morphe Desktop release inputs."""
import hashlib, io, json, pathlib as P, sys, urllib.request, zipfile
root=P.Path(sys.argv[1]);root.mkdir(exist_ok=True,parents=True)
def check(b,r):return b is not None and len(b)==r['bytes'] and hashlib.sha256(b).hexdigest()==r['sha256']
for row in json.loads(P.Path(__file__).with_name('tools-lock.json').read_text()):
 dst=root/row['output'];b=dst.read_bytes() if dst.exists() else None
 expected=row.get('extracted',row)
 if not check(b,expected):
  with urllib.request.urlopen(row['url'],timeout=120) as stream:archive=stream.read(row['bytes']+1)
  print('Acquired',row['name'],len(archive),'bytes, SHA-256',hashlib.sha256(archive).hexdigest(),flush=True)
  if not check(archive,row):raise ValueError('official tool archive checksum mismatch '+row['name'])
  if 'publisher_sha1' in row and hashlib.sha1(archive).hexdigest()!=row['publisher_sha1']:raise ValueError('official publisher SHA1 mismatch')
  b=zipfile.ZipFile(io.BytesIO(archive)).read(row['entry']) if 'entry' in row else archive
  if not check(b,expected):raise ValueError('official tool extraction mismatch')
  dst.write_bytes(b)
 if row['output']=='aapt2':dst.chmod(0o755)
 print(row['name'],row['sha256'],flush=True)
