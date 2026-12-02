from concurrent.futures import ThreadPoolExecutor
from hashlib import sha1,file_digest
from pathlib import Path, PurePosixPath
import shutil
import urllib.request
import xml.etree.ElementTree as ET
from zipfile import ZipFile

base="https://dl.google.com/android/repository/"
jobs=[
 ("repository2-3.xml", "emulator", "sdk/emulator", "",'linux'),
 ("repository2-3.xml", "platform-tools", "sdk/platform-tools", "",'linux'),
 ("repository2-3.xml", "platforms;android-36", "sdk/platforms/android-36", "",None),
 ("repository2-3.xml", "build-tools;36.0.0", "sdk/build-tools/36.0.0", "",'linux'),
 ("sys-img/android/sys-img2-3.xml", "system-images;android-36;default;x86_64","sdk/system-images/android-36/default/x86_64","sys-img/android/",None),
]
def install(job):
 manifest,path,target,prefix,os=job
 with urllib.request.urlopen(base+manifest,timeout=40) as f: root=ET.fromstring(f.read())
 entries=[p for p in root.findall('remotePackage') if p.get('path')==path]
 candidates=[]
 for p in entries:
  for a in p.findall('archives/archive'):
   url=a.findtext('complete/url')
   if a.findtext('host-os')!=os or not url or not url.endswith('.zip') or 'aarch' in url or 'arm64' in url: continue
   if path=='platforms;android-36' and 'ext' in url: continue
   candidates.append((url,a.findtext('complete/checksum')))
 if not candidates: raise ValueError((path,'archive absent'))
 url,expected=candidates[0]
 archive=Path('tmp-sdk')/Path(url).name
 archive.parent.mkdir(exist_ok=True)
 print(path, url,flush=True)
 with urllib.request.urlopen(base+prefix+url,timeout=60) as f, archive.open('wb') as dst: shutil.copyfileobj(f,dst)
 with archive.open('rb') as f:
  assert file_digest(f, 'sha1' if len(expected)==40 else 'sha256').hexdigest()==expected
 with ZipFile(archive) as z:
  for info in z.infolist():
   if info.is_dir(): continue
   path_parts=PurePosixPath(info.filename).parts
   assert '..' not in path_parts
   dest=Path(target).joinpath(*path_parts[1:])
   dest.parent.mkdir(parents=True,exist_ok=True)
   with z.open(info) as src, dest.open('wb') as dst: shutil.copyfileobj(src,dst)
   dest.chmod(((info.external_attr>>16)&0o777) or 0o644)
 archive.unlink()
 print('installed',target,flush=True)
with ThreadPoolExecutor(max_workers=4) as pool:
 list(pool.map(install,jobs))
