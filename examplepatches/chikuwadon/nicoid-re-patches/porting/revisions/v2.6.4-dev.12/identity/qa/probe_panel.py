"""Extract and execute the actual candidate InfoPending312 DEX on host doubles; APK/MPP or dex accepted."""
from pathlib import Path
import argparse,re,subprocess,sys,tempfile,zipfile
p=argparse.ArgumentParser()
p.add_argument('input',type=Path);p.add_argument('--enjarify',type=Path,required=True);p.add_argument('--ecj',type=Path,required=True);a=p.parse_args()
sys.path.insert(0,str(a.enjarify))
from enjarify.parsedex import DexFile
from enjarify.mutf8 import decode
from enjarify.jvm import writeclass
from enjarify.jvm.optimization import options
wanted='e/e/a/InfoPending312'
if zipfile.is_zipfile(a.input):
    with zipfile.ZipFile(a.input) as z: data=[z.read(k) for k in z.namelist() if k=='nicoid/helpers.mpe' or re.fullmatch(r'classes\d*\.dex',k)]
else:data=[a.input.read_bytes()]
with tempfile.TemporaryDirectory() as t:
    out=Path(t)
    count=0
    for d in data:
        if wanted.encode() not in d:continue
        for c in DexFile(d).classes:
            if decode(c.name)!=wanted:continue
            c.parseData();f=out/(wanted+'.class');f.parent.mkdir(parents=True,exist_ok=True)
            f.write_bytes(writeclass.toClassFile(c,options.NONE));count+=1
    if count!=1:raise RuntimeError('not one pending panel type')
    subprocess.run(['java','-jar',str(a.ecj),'-8','-nowarn','-proc:none','-cp',str(out),'-d',str(out),*[str(x) for x in sorted(Path(__file__).with_name('src').rglob('*.java'))]],check=True)
    subprocess.run(['java','-Xverify:all','-cp',str(out),'e.e.a.PanelProbe'],check=True)
