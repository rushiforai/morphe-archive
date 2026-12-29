"""Apply the complete cache fix and display change to the public parent."""
import argparse
import concurrent.futures
import copy
import hashlib
import importlib.util
import json
import os
from pathlib import Path
import subprocess
import sys
import tempfile
from zipfile import ZipFile

HERE = Path(__file__).resolve().parent
REV = HERE.parent
VERSION = '2.6.6-dev.2'
PARENT = 'bf34b496fe0f1ec6c98193ee6c1981686404df3b32a404c0b1c19502d7263233'
H = 'nicoid/helpers.mpe'
M = 'META-INF/MANIFEST.MF'


def module(name, path):
    spec = importlib.util.spec_from_file_location(name, path)
    result = importlib.util.module_from_spec(spec)
    sys.path.insert(0, str(path.parent))
    try:
        spec.loader.exec_module(result)
    finally:
        sys.path.pop(0)
    return result


engine = module('dex266', REV/'v2.6.5-dev.12/reproduce.py')
need, sha, run = engine.need, engine.sha, engine.run


def tools(cache):
    pins = json.loads((REV/'v2.6.3-dev.4/inputs.json').read_text())
    jars = sorted(k for k in pins if k.startswith('new/'))

    def fetch(key):
        dest = cache/key
        pin = pins[key]
        dest.parent.mkdir(parents=True, exist_ok=True)
        if not dest.exists():
            with tempfile.TemporaryDirectory(dir=dest.parent) as tmp:
                file = Path(tmp)/'download'
                run('curl', '--disable', '-fsSL', '--proto', '=https', '--retry', '2',
                    '--max-time', '120', '-o', file, pin['url'])
                need(sha(file) == pin['sha256'], key)
                os.replace(file, dest)
        need(not dest.is_symlink() and sha(dest) == pin['sha256'], key)

    with concurrent.futures.ThreadPoolExecutor(4) as pool:
        list(pool.map(fetch, jars + ['deps/ecj.jar']))
    return os.pathsep.join(str(cache/k) for k in jars)


def corrected(body):
    # p1 is the playlist File on the exceptional exit. Do not clobber it
    # with the upper half of mediaBytes before the throwing completion hook.
    start = body.index('    iget-wide p0, v0, Le/e/a/CacheHls;->mediaBytes:J')
    end = body.index('    return-wide p0', start) + len('    return-wide p0')
    old = body[start:end]
    need(old.count('->hlsWritten(') == 1 and old.count('p0') == 3 and
         old.count('p1') == 1 and 'v1' not in old and 'v2' not in old, 'unexpected HLS live range')
    return body[:start] + old.replace('p0', 'v1').replace('p1', 'v2') + body[end:]


def raw(cache, base, work, out):
    need(sha(base) == PARENT, 'wrong public baseline')
    cp = tools(cache)
    cls = work/'classes'
    cls.mkdir()
    run('java', '-jar', cache/'deps/ecj.jar', '-17', '-nowarn', '-proc:none',
        '-cp', cp, '-d', cls, REV/'v2.6.3-dev.9/OverlayDex9.java')
    with ZipFile(base) as src:
        dex = work/'helpers.dex'
        dex.write_bytes(src.read(H))
        old, donor, area = work/'before', work/'donor', work/'overlay'
        run('java', '-Xmx600m', '-cp', cp, engine.BAK, 'd', '-a', '28', '-j', '3', dex, '-o', old)
        (donor/'e/e/a').mkdir(parents=True)
        area.mkdir()
        path = Path('e/e/a/CacheHls.smali')
        (donor/path).write_text(corrected((old/path).read_text()))
        version = Path('e/e/a/PatchVersion237.smali')
        code = (old/version).read_text()
        need(code.count('"2.6.5"') == 1, 'display literal drift')
        (donor/version).write_text(code.replace('"2.6.5"', '"'+VERSION+'"'))
        helper = engine.dex_set(dex, old, area, donor, {'Le/e/a/CacheHls;', 'Le/e/a/PatchVersion237;'},
                                set(), cp, cls)
        for item in (path, version):
            need((area/'after'/item).read_bytes() == (donor/item).read_bytes(), 'donor mismatch')
        manifest = src.read(M)
        token = b'\r\nVersion: 2.6.5\r\n'
        need(manifest.count(token) == 1, 'manifest drift')
        changes = {H: helper, M: manifest.replace(token, ('\r\nVersion: '+VERSION+'\r\n').encode())}
        with ZipFile(out, 'x') as dst:
            dst.comment = src.comment
            for info in src.infolist():
                name = info.filename
                dst.writestr(copy.copy(info), changes[name] if name in changes else src.read(name),
                             compresslevel=9)


def build(cache, base, output):
    need(not output.exists(), 'refuse overwrite')
    pack = REV/'v2.6.4-dev.19'
    lock = json.loads((HERE/'candidate.json').read_text())
    with tempfile.TemporaryDirectory(dir=output.parent) as folder:
        work = Path(folder)
        source = work/'raw.mpp'
        raw(cache, base, work, source)
        module('zip266', pack/'reproduce.py').pack(pack, cache, source, sha(source), output,
            parent=base, parent_sha=PARENT, output_sha=lock['mpp'])
        need(sha(output) == lock['mpp'], 'canonical digest drift')


if __name__ == '__main__':
    parser = argparse.ArgumentParser()
    for flag in ('cache', 'base', 'output'):
        parser.add_argument('--'+flag, type=Path, required=True)
    a = parser.parse_args()
    build(a.cache.resolve(), a.base.resolve(), a.output.resolve())
