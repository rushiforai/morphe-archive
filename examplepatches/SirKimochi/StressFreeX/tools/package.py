from pathlib import Path
from zipfile import ZipFile,ZIP_DEFLATED
import struct
import sys
root=Path(sys.argv[1]).resolve() if len(sys.argv)>1 else Path(__file__).resolve().parent.parent / "build"
classes=root/'classes'
version="1.0.2"
name='Stress Free X'
output=root/'StressFreeX-v1.0.2.mpp'
entries=sorted(classes.rglob('*.class'))
assert len(entries)>0
maxver=max(struct.unpack_from('>H',p.read_bytes(),6)[0] for p in entries)
manifest=f"Manifest-Version: 1.0\r\nName: {name}\r\nVersion: {version}\r\nDescription: Independent local social metric controls for NewX\r\nAuthor: Stress Free X contributors\r\nPatcher-Version: 2.9.1\r\n\r\n"
with ZipFile(output,'w',ZIP_DEFLATED) as z:
 z.writestr('META-INF/MANIFEST.MF',manifest)
 for p in sorted(classes.rglob('*')):
  if p.is_file():z.write(p,p.relative_to(classes).as_posix())
 z.writestr('META-INF/morphe/patch-classes',f'version=1\nmax-class-file-version={maxver}\nstressfreex.patches.StressFreeXPatchKt\n')
 z.write(root/'dex/classes.dex','classes.dex')
with ZipFile(output) as z:
 assert z.testzip() is None
 print(output,output.stat().st_size)
 print('\n'.join(z.namelist()))
