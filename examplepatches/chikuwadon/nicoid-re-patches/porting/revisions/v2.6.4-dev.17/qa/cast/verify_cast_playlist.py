"""Run manifest mapping/cleanup through the effective CastHls DEX. No network."""
from pathlib import Path
import sys,re,subprocess,tempfile
from zipfile import ZipFile
artifact,enjarify,ecj=map(Path,sys.argv[1:4])
sys.path.insert(0,str(enjarify))
from enjarify.parsedex import DexFile
from enjarify.jvm import writeclass
from enjarify.jvm.optimization import options
def java(*args):subprocess.run(['java','-XX:-UsePerfData',*map(str,args)],check=True)
with ZipFile(artifact) as z:
    names=['nicoid/helpers.mpe'] if 'nicoid/helpers.mpe' in z.namelist() else [n for n in z.namelist() if re.fullmatch(r'classes\d*\.dex',n)]
    classes=[c for n in names for c in DexFile(z.read(n)).classes if c.name==b'e/e/a/CastHls']
assert len(classes)==1
with tempfile.TemporaryDirectory() as tmp:
    root=Path(tmp);folder=root/'e/e/a';folder.mkdir(parents=True)
    (folder/'CastHls.class').write_bytes(writeclass.toClassFile(classes[0],options.NONE))
    java('-jar',ecj,'-17','-proc:none','-nowarn','-cp',root,'-d',root,Path(__file__).with_name('CastPlaylistFixture.java'))
    java('-Xverify:all','-cp',root,'e.e.a.CastPlaylistFixture')
