from pathlib import Path
import zipfile,sys,hashlib
legacy,native,merged,out=map(Path,sys.argv[1:])
assert hashlib.sha256(legacy.read_bytes()).hexdigest()=="b022931ea5756fa2f94569ff019983258ea221ed8d973ec6f912176ef761b045",'Expected unchanged published 1.11.1 bundle'
with zipfile.ZipFile(out,'w',zipfile.ZIP_DEFLATED) as result:
 seen=set()
 for src in [legacy,native]:
  with zipfile.ZipFile(src) as archive:
   for name in archive.namelist():
    if name.endswith('/') or name in ['META-INF/MANIFEST.MF','classes.dex']:continue
    assert name not in seen,name
    seen.add(name);result.writestr(name,archive.read(name))
 result.writestr('classes.dex',merged.read_bytes())
 result.writestr('META-INF/MANIFEST.MF','Manifest-Version: 1.0\r\nName: HaoDH vBook Patches\r\nDescription: vBook local patches and native reader AI\r\nVersion: 1.12.0\r\nSource: https://github.com/HaoDH/vbook-patche\r\nAuthor: HaoDH\r\nLicense: GPLv3\r\nPatcher-Version: 2.4.0\r\n\r\n')
print('Combined unchanged legacy patches and guarded native AI7:',out)
