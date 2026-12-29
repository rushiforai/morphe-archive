"""All inherited runtime Java is traced by the preceding workflow stages.
Only smali changed at runtime. Trace the new JVM verifier and overlay tool.
"""
import json
import os
import sys
from pathlib import Path
from reproduce import REV, need, run, sha, tools

def classpath(cache):
    # The adjacent source-only trace already fetched these exact public jars.
    # Validate them independently at this entry point as it is callable alone.
    if not (cache/'new').exists():
        return tools(cache/'wide266')  # standalone mode: fetch verified original inputs
    pins = json.loads((REV/'v2.6.3-dev.4/inputs.json').read_text())
    names = sorted(k for k in pins if k.startswith('new/'))
    need(bool(names) and not (cache/'new').is_symlink(), 'invalid shared QA tool inventory')
    paths = []
    for name in names:
        artifact = cache/name
        need(not artifact.is_symlink() and artifact.is_file() and sha(artifact) == pins[name]['sha256'],
             'unverified current-trace dependency ' + name)
        paths.append(str(artifact))
    return os.pathsep.join(paths)


def main():
    work, android, previous, cache, javac = map(Path, sys.argv[1:])
    work.mkdir(parents=True, exist_ok=False)
    run(javac, '--release', '17', '-proc:none', '-cp', classpath(cache.resolve()),
        '-d', work, REV/'v2.6.6-dev.2/WideGuard.java', REV/'v2.6.3-dev.9/OverlayDex9.java')


if __name__ == '__main__':
    main()
