import hashlib,sys,zipfile,subprocess,tempfile,stat
from pathlib import Path,PurePosixPath
root=Path(__file__).resolve().parents[1]
version=sys.argv[3] if len(sys.argv)>3 else "2.3.0"
import re
if not re.fullmatch(r"[0-9]+[.][0-9]+[.][0-9]+(?:-[a-z]+[.][0-9]+)?",version): raise ValueError(version)
smali=Path(sys.argv[1]).resolve();out=Path(sys.argv[2]).resolve();out.mkdir(parents=True,exist_ok=False)
def extract(z,dest):
 seen=set()
 for i in z.infolist():
  n=i.filename;p=PurePosixPath(n)
  assert not p.is_absolute() and '..' not in p.parts and '\\' not in n and n not in seen and not stat.S_ISLNK(i.external_attr>>16),n
  seen.add(n);z.extract(i,dest)
with zipfile.ZipFile(root/'resource-input.zip') as z:
 for n in z.namelist():
  if n in ('nicoid/helpers.mpe','nicoid/method-delta.dex') or n.endswith('/'):continue
  if n.startswith('nicoid/') or n=='META-INF/java-lame-3.98.4-LGPL-3.0.txt':
   p=out/n;p.parent.mkdir(parents=True,exist_ok=True);p.write_bytes(z.read(n))
cp=':'.join(str(p) for p in sorted(smali.rglob('*.jar')));assert cp
with tempfile.TemporaryDirectory() as d:
 s=Path(d)
 with zipfile.ZipFile(root/'cumulative-smali.zip') as z:extract(z,s)
 for name in ('ModernShorts','PatchVersion237'):
  p=s/'helpers/e/e/a'/f'{name}.smali'
  p.write_text(p.read_text().replace('2.2.1-dev.27',version))
 for n,dest,count in [('helpers','helpers.mpe',8908),('method-delta','method-delta.dex',247)]:
  assert len(list((s/n).rglob('*.smali')))==count
  subprocess.run(['java','-Xmx1300m','-cp',cp,'org.jf.smali.Main','assemble','-j','1','-a','28','-o',str(out/'nicoid'/dest),str(s/n)],check=True)
  print(dest,hashlib.sha256((out/'nicoid'/dest).read_bytes()).hexdigest(),flush=True)

# These files are produced from the official SDK and the audited app boundaries.
# Resource and class input digests are checked before Gradle consumes them.
cast=root/'cast-payload'
for row in (cast/'SHA256SUMS').read_text().splitlines():
 digest,name=row.split()
 if name not in ('cast-sdk.zip','resources.zip'):
  raise ValueError(name)
 data=(cast/name).read_bytes()
 if hashlib.sha256(data).hexdigest()!=digest:
  raise ValueError('Cast input checksum differs: '+name)
 (out/'nicoid'/name).write_bytes(data)

# Keep v2.3.0 reconstruction immutable. Apply the reviewed hotfix only to the next series.
if version.startswith('2.3.1'):
 from repair_cast_entrypoints import repair_sdk
 repair_sdk(out/'nicoid/cast-sdk.zip',cp)

# Retain the upstream license/notice texts next to the distributed patch bundle.
notices=root/'cast-notices'
for file in sorted(notices.rglob('*')):
 if file.is_file():
  name=out/'META-INF'/'nicoid-cast'/file.relative_to(notices)
  name.parent.mkdir(parents=True,exist_ok=True)
  name.write_bytes(file.read_bytes())
