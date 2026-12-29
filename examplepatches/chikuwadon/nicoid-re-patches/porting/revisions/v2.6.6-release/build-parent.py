"""Rebuild the exact development parent using its own version metadata."""
from pathlib import Path
import subprocess
import sys

root = Path(__file__).resolve().parents[3]
sys.path.insert(0, str(root/'porting/patcher-compat/ci'))
import published_base as pub

cache, output = map(lambda s: Path(s).resolve(), sys.argv[1:])
version = '2.6.6-dev.3'
rev = root/'porting/revisions'/('v'+version)
base = pub.get_base(cache)
args = ['--base', str(base), '--cache', str(cache)]
py = [sys.executable, '-B']
subprocess.run([*py, rev/'reproduce.py', *args, '--output', output], check=True)
subprocess.run([*py, root/'.github/scripts/verify_android_mpp.py', output, version], check=True)
subprocess.run([*py, root/'porting/tests/test_mpp_archive_checks.py', output, version], check=True)
subprocess.run([*py, rev/'verify_aggregate.py', *args, '--candidate', output], check=True)
subprocess.run(['bash', rev/'test_current.sh', cache], check=True)
for test in ('test_canary.py', 'test_maven_runtime.py', 'test_current_eligible.py'):
    subprocess.run([*py, root/'porting/patcher-compat/ci'/test], check=True)
pub.check_base(base)
pub.need(pub.digest(output) == pub.pin(rev, version), 'development input drift')
