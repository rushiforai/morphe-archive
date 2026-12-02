import resource
import subprocess
import sys
import time
from pathlib import Path
output, log, *command = sys.argv[1:]
start = time.monotonic()
with Path(log).open('w') as handle:
    status = subprocess.run(command, stdout=handle, stderr=subprocess.STDOUT).returncode
usage = resource.getrusage(resource.RUSAGE_CHILDREN)
Path(output).write_text(f'elapsed={time.monotonic() - start:.3f} user={usage.ru_utime:.3f} system={usage.ru_stime:.3f} rss_kib={usage.ru_maxrss} exit={status}\n')
raise SystemExit(status)
