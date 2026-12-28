"""Run the exact source's owner and preserved overlay fixtures once per reconstruction."""
from pathlib import Path
import sys,subprocess
HERE=Path(__file__).resolve().parent
work,cache=map(Path,sys.argv[1:]);ecj=cache/'deps/ecj.jar';src=HERE/'java/e/e/a'
def run(*args):subprocess.run([str(x) for x in args],check=True)
run(sys.executable,'-B',HERE/'tests/test_morph_owner.py',ecj,src/'PlaybackMorphOwner265.java')
run(sys.executable,'-B',HERE/'tests/test_playback_icons18.py',ecj,HERE.parent/'v2.6.5-dev.16/java/e/e/a/PlaybackIconShadow265.java',src/'PlayerOverlayMotion265.java')

run(sys.executable,'-B', HERE/'tests/test_morph_route.py',work/'original/helper',work/'helper-donor')
