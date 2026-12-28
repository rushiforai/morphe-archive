"""Run behavior fixtures on the exact compiled dev.14 Java and ABI."""
from pathlib import Path
import os,sys,subprocess
HERE=Path(__file__).resolve().parent
work,cache=map(Path,sys.argv[1:]);dep=cache/'deps'
def run(*args):subprocess.run([str(x) for x in args],check=True)
for suite in ('reg_epoch.py','reg_style.py','reg_retry.py','reg_layout.py'):
    run(sys.executable,'-B',HERE/'tests'/suite,work/'compiled',dep/'ecj.jar',dep/'api28.jar',work/'compile-only.jar')
run(sys.executable,'-B',HERE/'tests/reg_layout_dex.py',work/'helper-work/after/e/e/a',work/'helper-work/after/e/e/a')
cp=os.pathsep.join(map(str,(work/'compiled',work/'compile-only.jar',dep/'api28.jar')))
web=work/'web-policy-fixture';web.mkdir()
run('java','-jar',dep/'ecj.jar','-8','-proc:none','-nowarn','-cp',cp,'-d',web,*sorted((HERE/'tests/web').rglob('*.java')))
run('java','-Xverify:all','-cp',str(web)+os.pathsep+cp,'e.e.a.IndependentWeb14')
# Revalidate the prior TLS state against the current effective ABI; its
# runtime class and first-operation cancellation remain unchanged.
prior=HERE.parent/'v2.6.5-dev.13'
tls=work/'tls-state-fixture';tls.mkdir()
run('java','-jar',dep/'ecj.jar','-8','-proc:none','-nowarn','-cp',cp,'-d',tls,prior/'java/e/e/a/WebTls265.java',*sorted((prior/'tests/tls').rglob('*.java')))
run('java','-Xverify:all','-cp',str(tls)+os.pathsep+cp,'e.e.a.IndependentTls265')
