"""Exercise the exact donor with unchanged, real predecessor presentation helpers."""
from pathlib import Path
import os,sys,subprocess,shutil
HERE=Path(__file__).resolve().parent
work,cache=map(Path,sys.argv[1:]);dep=cache/'deps'
def run(*args):subprocess.run([str(x) for x in args],check=True)
support=work/'motion-fixture-compiled'
shutil.copytree(work/'compiled',support)
# These support classes are not runtime donors; their unchanged actual
# production source is recompiled only to run the existing host boundary.
prior=HERE.parent/'v2.6.5-dev.16/java/e/e/a'
run('java','-jar',dep/'ecj.jar','-8','-g:none','-nowarn','-proc:none',
    '-cp',os.pathsep.join(map(str,(work/'compiled',work/'compile-only.jar',dep/'api28.jar'))),
    '-d',support,*[prior/(s+'.java') for s in ('MenuOutcome265','NeutralHighlight265','MenuOrigin265')])
run(sys.executable,'-B',HERE/'tests/motion_menu.py',support,dep/'ecj.jar')
run(sys.executable,'-B',HERE/'tests/motion_origin.py',support,dep/'ecj.jar')
run(sys.executable,'-B',HERE/'tests/geometry_gate.py',support,dep/'ecj.jar',work/'original/tls/e/e/a/PlayerPanel310$Glyph.smali',work/'geometry.csv')
