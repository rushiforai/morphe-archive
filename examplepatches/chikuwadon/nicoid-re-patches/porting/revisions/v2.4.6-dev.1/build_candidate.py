"""Build only the development overlay. The reviewed 2.4.5 input stays immutable."""
from copy import copy
from hashlib import sha256
import json
from pathlib import Path
from subprocess import run
import sys
from tempfile import TemporaryDirectory
from zipfile import ZipFile
import draw, rows, runtime

HERE = Path(__file__).resolve().parent
sys.path.insert(0,str(HERE.parents[1]/'history'))
from archive import archived_file
BASE = 'porting/revisions/v2.4.5-release/inputs/patches-2.4.5.mpp'
VERSION = '2.4.6-dev.1'
HELPERS = 'nicoid/helpers.mpe'
MANIFEST = 'META-INF/MANIFEST.MF'


def classpath(tools):
    jars = []
    for item in json.loads((HERE.parent / 'v2.0.0-dev.1/tool-dependencies.lock.json').read_text()):
        rel = item['path']
        if rel.startswith('tools/assemble/') or rel in ('tools/guava.jar', 'tools/dexlib2.jar'):
            jar = tools / rel.removeprefix('tools/')
            if sha256(jar.read_bytes()).hexdigest() != item['sha256']:
                raise ValueError(rel)
            jars.append(str(jar.resolve()))
    if len(jars) != 9:
        raise ValueError('Tool inventory changed')
    return ':'.join(jars)


def build(tools, output, *, version=VERSION, extra=(), bundle_step=None, additions=frozenset(), equivalent=None):
    java = ['java', '-Xmx1500m', '-cp', classpath(tools)]
    with archived_file(BASE) as base, TemporaryDirectory() as tmp, ZipFile(base) as old:
        if sha256(base.read_bytes()).hexdigest() != 'de797b43c5bf5d5b15a71e4df3bdf11577925e194bc4f68556d44a4edb3cf37d':
            raise ValueError('Unexpected 2.4.5 input')
        root = Path(tmp)
        dex = root / 'helpers.mpe'
        dex.write_bytes(old.read(HELPERS))
        src = root / 'helpers.mpe.src'
        run(java + ['org.jf.baksmali.Main','d','-a','28','-j','3','-o',str(src),str(dex)],check=True)
        def inventory(folder):
            return {p.relative_to(folder): sha256(p.read_bytes()).digest() for p in folder.rglob('*.smali')}
        before = inventory(src)
        for step in (draw, rows, runtime, *extra):
            step.apply(root)
        for name in ('PatchVersion237', 'ModernShorts'):
            path = src / f'e/e/a/{name}.smali'
            raw = path.read_text()
            if '2.4.5' not in raw:
                raise ValueError(name)
            path.write_text(raw.replace('2.4.5', version))
        after = inventory(src)
        changed = sorted(str(p) for p in before if before[p] != after[p])
        print('Changed', len(changed), changed, flush=True)
        if after.keys() != before.keys() | additions:
            raise ValueError('Class inventory changed')
        result = root / 'new.dex'
        run(java + ['org.jf.smali.Main','a','-a','28','-j','1','-o',str(result),str(src)],check=True)
        decoded = root / 'check'
        run(java + ['org.jf.baksmali.Main','d','-a','28','-j','3','-o',str(decoded),str(result)],check=True)
        final = inventory(decoded)
        if final.keys() != after.keys():
            raise ValueError('Unexpected round-trip inventory')
        for p in after:
            if equivalent is None:
                if p in before and ((before[p] != final[p]) != (before[p] != after[p])):
                    raise ValueError(f'Unexpected round-trip changes: {p}')
            elif before.get(p) == after[p] and after[p] != final[p] and not equivalent((src/p).read_text(), (decoded/p).read_text()):
                raise ValueError(f'Unexpected round-trip changes: {p}')
        manifest = draw.once(old.read(MANIFEST).decode(), 'Version: 2.4.5\r\n', f'Version: {version}\r\n')
        updates = {MANIFEST:manifest.encode(), HELPERS:result.read_bytes()}
        if bundle_step is not None:
            updates.update(bundle_step(old, root, java))
        with ZipFile(output,'x') as out:
            for item in old.infolist():
                out.writestr(copy(item), updates.get(item.filename,old.read(item)), compresslevel=9)
        with ZipFile(output) as out:
            if out.testzip() or out.namelist()!=old.namelist() or any(out.read(n)!=old.read(n) for n in old.namelist() if n not in updates):
                raise ValueError('Packaging failed')
        print(version, len(final), sha256(output.read_bytes()).hexdigest())


if __name__ == '__main__':
    build(*map(Path, sys.argv[1:]))
