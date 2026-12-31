from pathlib import Path
import sys,shutil
here=Path(__file__).resolve().parent;prod=Path(sys.argv[1]);out=Path(sys.argv[2]);out.mkdir(parents=True,exist_ok=True)
for n in ('WatchStatsUi268','WatchStatsReport270','WatchStatsPager270','NgWidgets269'):shutil.copy(prod/(n+'.java'),out/(n+'.java'))
(out/'RenderTest.java').write_text((here/'Test.txt').read_text()+'\n'+(here/'Stubs.txt').read_text())
