"""Extract just the two actual product class families from an MPP or DEX, using
the same pinned enjarify already supplied by the project's existing verifier.
Usage: project.py <enjarify source root> <mpp-or-dex> <class output dir>
"""
from pathlib import Path
from zipfile import ZipFile,is_zipfile
import sys,hashlib
projector,src,out=map(Path,sys.argv[1:]);sys.path.insert(0,str(projector.resolve()))
from enjarify.parsedex import DexFile
from enjarify.jvm import writeclass
from enjarify.jvm.optimization import options
if is_zipfile(src):
 with ZipFile(src) as z:data=z.read('nicoid/helpers.mpe')
else:data=src.read_bytes()
families={'e/e/a/IconMotion265','e/e/a/ControlChrome270'};seen=set()
for c in DexFile(data).classes:
 n=c.name.decode('ascii','replace');base=n.split('$')[0]
 if base not in families:continue
 c.parseData();f=out/(n+'.class');f.parent.mkdir(parents=True,exist_ok=True);f.write_bytes(writeclass.toClassFile(c,options.NONE));seen.add(n)
assert families.issubset(seen)
print(src.name,'DEX SHA-256',hashlib.sha256(data).hexdigest(),'packaged motion owners',len(seen))
