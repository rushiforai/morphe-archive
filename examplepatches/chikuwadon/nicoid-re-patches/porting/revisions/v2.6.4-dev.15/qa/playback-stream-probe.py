"""Run the real translated request/session DEX with a multi-chunk/redirect transport."""
from pathlib import Path
import re, subprocess, sys, tempfile, zipfile
asset, ej, ecj=map(Path,sys.argv[1:4]);here=Path(__file__).resolve().parent
prev=here.parents[1]/'v2.6.4-dev.14/qa/host'
sys.path.insert(0,str(ej))
from enjarify.parsedex import DexFile
from enjarify.jvm import writeclass
from enjarify.jvm.optimization import options
wanted={b'e/e/a/SessionCookies194',b'e/e/a/PlaybackRequest217'}
with tempfile.TemporaryDirectory() as t, zipfile.ZipFile(asset) as z:
    root=Path(t);found=set()
    for name in z.namelist():
        if not (name=='nicoid/helpers.mpe' or re.fullmatch(r'classes\d*\.dex',name)):continue
        for c in DexFile(z.read(name)).classes:
            if c.name not in wanted:continue
            assert c.name not in found;found.add(c.name)
            out=root/(c.name.decode()+'.class');out.parent.mkdir(parents=True,exist_ok=True);out.write_bytes(writeclass.toClassFile(c,options.NONE))
    assert found==wanted
    inputs=list((prev/'session-fixture').rglob('*.java'))+list((here/'fixture').rglob('*.java'))+[prev/'transport-fixture/nicoid/network238/ApiConnection254.java']
    j=['java','-XX:-UsePerfData','-Xmx256m']
    subprocess.run(j+['-jar',str(ecj),'-17','-proc:none','-nowarn','-cp',t,'-d',t,*map(str,inputs)],check=True)
    subprocess.run(j+['-Xverify:all','-cp',t,'e.e.a.PlaybackStreamQA15'],check=True)
