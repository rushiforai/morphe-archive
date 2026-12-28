"""Exercise the actual donor and exact baseline/assembled routes before packing."""
from pathlib import Path
import sys,subprocess
HERE=Path(__file__).resolve().parent
work,cache=map(Path,sys.argv[1:]);dep=cache/'deps'
def run(*args):subprocess.run([str(x) for x in args],check=True)
for suite in ('reg_epoch.py','reg_style.py','reg_retry.py','reg_layout.py','highlights.py'):
    run(sys.executable,'-B',HERE/'tests'/suite,work/'compiled',dep/'ecj.jar',dep/'api28.jar',work/'compile-only.jar')
run(sys.executable,'-B',HERE/'tests/reg_layout_dex.py',work/'helper-work/after/e/e/a',work/'helper-work/after/e/e/a')
run(sys.executable,'-B',HERE/'tests/check_feed_routes.py',work/'original/helper/e/e/a',work/'helper-work/after/e/e/a')

# Mixed baseline extension owners are resolved explicitly; no native/WebView modifications.
original=work/'highlight-check-original';original.mkdir()
for owner,part in [('PressFeedback','helper'),('MorphCommand264','helper'),('PlayerPanel310','tls'),('PlayerPanel311$State','tls')]:
    (original/(owner+'.smali')).symlink_to((work/'original'/part/'e/e/a'/(owner+'.smali')).resolve())
run(sys.executable,'-B',HERE/'tests/highlight_dex.py',original,work/'helper-work/after/e/e/a',work/'tls-work/after/e/e/a')
