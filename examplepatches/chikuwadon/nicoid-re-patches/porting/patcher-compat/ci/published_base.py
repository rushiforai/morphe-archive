"""Use the immutable public v2.6.5 release as an input, never as proof of a source rebuild."""
import argparse
import hashlib
import json
import os
from pathlib import Path
import re
import subprocess
import sys
import tempfile
import time

from candidate_pin import pin

ROOT = Path(__file__).resolve().parents[3]
VERSION = '2.6.5'
SIZE = 11512798
SHA = 'bf34b496fe0f1ec6c98193ee6c1981686404df3b32a404c0b1c19502d7263233'
NAME = f'patches-{VERSION}.mpp'
URL = f'https://github.com/chikuwadon/nicoid-re-patches/releases/download/v{VERSION}/{NAME}'
NEXT = re.compile(r'2\.6\.6-dev\.[1-9][0-9]{0,2}')
SCRIPTS = ('reproduce.py', 'verify_aggregate.py', 'test_current.sh', 'trace_current.py')


def need(condition, message):
    if not condition:
        raise ValueError(message)


def digest(path):
    with path.open('rb') as stream:
        return hashlib.file_digest(stream, 'sha256').hexdigest()


def check_base(path):
    need(not path.is_symlink() and path.is_file() and path.stat().st_size == SIZE
         and digest(path) == SHA, 'unreviewed v2.6.5 baseline size/digest')


def get_base(cache):
    # A job-local copy of the public release is the only optional warm input.
    cache.mkdir(parents=True, exist_ok=True)
    result = cache / NAME
    started = time.monotonic()
    if result.exists() or result.is_symlink():
        check_base(result)
    else:
        with tempfile.TemporaryDirectory(dir=cache) as folder:
            tmp = Path(folder) / NAME
            subprocess.run(['curl', '--disable', '--fail', '--silent', '--show-error',
                            '--location', '--proto', '=https', '--proto-redir', '=https',
                            '--max-filesize', str(SIZE), '--connect-timeout', '10',
                            '--max-time', '120', '--retry', '2', '-o', str(tmp), URL], check=True)
            check_base(tmp)
            os.replace(tmp, result)
    print(f'Verified public parent {VERSION} {SIZE} B SHA-256 {SHA} in '
          f'{time.monotonic() - started:.3f}s; not a source reproduction', flush=True)
    return result


def recipe(root, version):
    need(NEXT.fullmatch(version), 'unsupported post-release family')
    props = (root / 'gradle.properties').read_text()
    need(re.findall(r'(?m)^version[ \t]*=[ \t]*([^\s]+)[ \t]*$', props) == [version],
         'working tree version does not match the requested candidate')
    rev = root / 'porting/revisions' / ('v' + version)
    need(all(not (rev / s).is_symlink() and (rev / s).is_file() for s in SCRIPTS),
         'missing reviewed cumulative recipe, regression suite or CodeQL trace')
    meta = json.loads((rev / 'candidate.json').read_text())
    need(meta['public_parent'] == {'version': VERSION, 'sha256': SHA},
         'wrong public parent declaration')
    wanted = pin(rev, version)
    need(wanted and wanted != SHA, 'private candidate must have its own exact digest')
    return rev, wanted


def build(root, cache, version, output):
    rev, wanted = recipe(root, version)
    need(not output.exists() and not output.is_symlink(), 'refusing to trust or overwrite prior output')
    base = get_base(cache)
    output.parent.mkdir(parents=True, exist_ok=True)
    py = [sys.executable, '-B']
    # Only the new cumulative delta runs. It owns a source-based recipe containing
    # ALL changes since the public parent, not only the latest private increment.
    with tempfile.TemporaryDirectory(dir=output.parent) as folder:
        candidate = Path(folder) / ('patches-' + version + '.mpp')
        args = ['--base', str(base), '--cache', str(cache)]
        def run(*cmd):
            subprocess.run(cmd, cwd=root, check=True)
        run(*py, rev / SCRIPTS[0], *args, '--output', candidate)
        need(candidate.is_file() and not candidate.is_symlink() and digest(candidate) == wanted,
             'cumulative recipe output differs from reviewed pin')
        run(*py, root / '.github/scripts/verify_android_mpp.py', candidate, version)
        run(*py, root / 'porting/tests/test_mpp_archive_checks.py', candidate, version)
        run(*py, rev / SCRIPTS[1], *args, '--candidate', candidate)
        run('bash', rev / SCRIPTS[2], cache)
        for test in ('test_canary.py', 'test_maven_runtime.py', 'test_current_eligible.py'):
            run(*py, root / 'porting/patcher-compat/ci' / test)
        check_base(base)
        need(not candidate.is_symlink() and candidate.is_file() and digest(candidate) == wanted,
             'candidate changed during verification')
        os.replace(candidate, output)


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--cache', required=True, type=Path)
    group = parser.add_mutually_exclusive_group(required=True)
    group.add_argument('--check-base', action='store_true')
    group.add_argument('--candidate', metavar='VERSION')
    args = parser.parse_args()
    if args.check_base:
        base = get_base(args.cache.resolve())
        subprocess.run([sys.executable, '-B', ROOT / '.github/scripts/verify_android_mpp.py',
                        base, VERSION], check=True)
    else:
        build(ROOT, args.cache.resolve(), args.candidate,
              ROOT / 'patches/build/libs' / ('patches-' + args.candidate + '.mpp'))
