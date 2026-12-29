"""Apply the cache, display and host compatibility changes to the public parent."""
import argparse
import copy
import importlib.util
import json
from pathlib import Path
import sys
import tempfile
from zipfile import ZipFile

HERE = Path(__file__).resolve().parent
REV = HERE.parent
VERSION = '2.6.6-dev.3'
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


prior = module('cache266', REV/'v2.6.6-dev.2/reproduce.py')
tools = prior.tools
prior.VERSION = VERSION
compat = module('views266', HERE/'compat.py')


def raw(cache, base, work, out):
    intermediate = work/'cache.mpp'
    prior.raw(cache, base, work, intermediate)
    cp = tools(cache)
    with ZipFile(intermediate) as src:
        dex = work/'host.dex'
        dex.write_bytes(src.read('classes.dex'))
        before, after = work/'host', work/'checked'
        def decode(folder):
            run('java', '-Xmx450m', '-cp', cp, engine.BAK, 'd', '--sequential-labels', '-a', '26', '-j', '3', dex, '-o', folder)
        decode(before)
        path = before/(compat.OWNER+'.smali')
        path.write_text(compat.android(path.read_text()))
        dex.unlink()
        run('java', '-Xmx450m', '-cp', cp, engine.SM, 'a', '-a', '26', '-j', '3', before, '-o', dex)
        decode(after)
        need(engine.census(before) == engine.census(after), 'host DEX roundtrip drift')
        changes = {'classes.dex': dex.read_bytes(), compat.CLASS: compat.jvm(src.read(compat.CLASS))}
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
