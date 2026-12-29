"""All inherited runtime Java is traced by the preceding workflow stages.
Only smali changed at runtime. Trace the new JVM verifier and overlay tool.
"""
import sys
from pathlib import Path
from reproduce import HERE, REV, run, tools

work, android, previous, cache, javac = map(Path, sys.argv[1:])
work.mkdir(parents=True, exist_ok=False)
run(javac, '--release', '17', '-proc:none', '-cp', tools(cache.resolve()/'wide266'),
    '-d', work, HERE/'WideGuard.java', REV/'v2.6.3-dev.9/OverlayDex9.java')
