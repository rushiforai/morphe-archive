"""Execute production controllers and exact assembled routes before sealing."""
from pathlib import Path
import sys,subprocess
HERE=Path(__file__).resolve().parent
work,cache=map(Path,sys.argv[1:]);dep=cache/'deps'
def run(*args):subprocess.run([str(x) for x in args],check=True)
run(sys.executable,'-B',HERE/'tests/motion_menu.py',work/'compiled',dep/'ecj.jar')
run(sys.executable,'-B',HERE/'tests/check_tag_routes.py',work/'original/helper/e/e/a',work/'helper-work/after/e/e/a')
run(sys.executable,'-B',HERE/'tests/check_info_routes.py',work/'original/helper/e/e/a',work/'helper-work/after/e/e/a')
run(sys.executable,'-B',HERE/'tests/menu_bindings.py',work/'tls-work/after/e/e/a')
run(sys.executable,'-B',HERE/'tests/check_origin_routes.py',work/'original',work)
run(sys.executable,'-B',HERE/'tests/motion_origin.py',work/'compiled',dep/'ecj.jar')
