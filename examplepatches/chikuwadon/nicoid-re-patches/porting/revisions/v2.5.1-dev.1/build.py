"""Build the local gesture regression candidate from the pinned v2.5.0 MPP."""

import json
import os
from argparse import ArgumentParser
from copy import copy
from hashlib import sha256
from pathlib import Path
from subprocess import run
from tempfile import TemporaryDirectory
from zipfile import ZipFile

HERE = Path(__file__).resolve().parent
VERSION = '2.5.1-dev.1'
BASELINE_HASH = 'e5626378a0bc642f9579a0c3dde413ccb72f2d9918bda5f78f82125ecf2e97a8'
HELPERS = 'nicoid/helpers.mpe'
MANIFEST = 'META-INF/MANIFEST.MF'
VERSION_FILES = {
    'e/e/a/PatchVersion237.smali': 1,
    'e/e/a/ModernShorts.smali': 2,
}


def digest(data):
    return sha256(data).hexdigest()


def require(condition, message):
    if not condition:
        raise ValueError(message)


def inventory(tree):
    # Adding a string can widen an unrelated DEX string reference.
    return {path.relative_to(tree).as_posix():
            digest(path.read_bytes().replace(b'const-string/jumbo ', b'const-string '))
            for path in tree.rglob('*.smali')}


def build(*, base_version, baseline_hash, version, patch, changed_classes):
    parser = ArgumentParser(description=__doc__)
    parser.add_argument('--baseline', required=True, type=Path)
    parser.add_argument('--tools', required=True, type=Path)
    parser.add_argument('--out', required=True, type=Path)
    args = parser.parse_args()
    require(not args.out.exists() and not args.out.is_symlink(), 'Output already exists')
    require(digest(args.baseline.read_bytes()) == baseline_hash, f'Wrong {base_version} MPP')

    pins = json.loads((HERE.parent / 'v2.5.0-rc.1' / 'assemble-tools.json').read_text())
    jars = [args.tools / name for name in sorted(pins)]
    for jar in jars:
        require(digest(jar.read_bytes()) == pins[jar.name], f'Unexpected tool: {jar.name}')
    java = ['java', '-XX:-UsePerfData', '-Xmx1250m', '-cp', os.pathsep.join(map(str, jars))]

    with TemporaryDirectory() as directory, ZipFile(args.baseline) as baseline:
        work = Path(directory)
        base_dex = work / 'helpers.dex'
        base_dex.write_bytes(baseline.read(HELPERS))
        source = work / 'helpers'
        decode = java + ['org.jf.baksmali.Main', 'd', '-a', '28', '-j', '3', '--sequential-labels']
        run(decode + ['-o', source, base_dex], check=True)
        before = inventory(source)
        if patch is not None:
            run(['patch', '-d', source, '-p1', '--batch', '--forward', '--fuzz=0',
                 '-i', patch], check=True)
        for name, occurrences in VERSION_FILES.items():
            path = source / name
            content = path.read_text()
            require(content.count(base_version) == occurrences, f'Unexpected version in {name}')
            path.write_text(content.replace(base_version, version))

        expected = inventory(source)
        require(before.keys() == expected.keys(), 'Runtime class inventory changed')
        require({name for name in before if before[name] != expected[name]}
                == {*changed_classes, *VERSION_FILES}, 'Unexpected changed classes')

        new_dex = work / 'candidate.dex'
        run(java + ['org.jf.smali.Main', 'a', '-a', '28', '-j', '1',
                    '-o', new_dex, source], check=True)
        # Labels are generated from DEX offsets. Reassemble the round-trip source
        # to compare the executable and check untouched classes by disassembly.
        rebuilt = work / 'round-trip'
        run(decode + ['-o', rebuilt, new_dex], check=True)
        after = inventory(rebuilt)
        require(before.keys() == after.keys(), 'Assembled class inventory changed')
        changed = {name for name in before if before[name] != after[name]}
        require(changed == {*changed_classes, *VERSION_FILES}, f'Unexpected changes after assembly: {sorted(changed)}')
        roundtrip = work / 'round-trip.dex'
        run(java + ['org.jf.smali.Main', 'a', '-a', '28', '-j', '1',
                    '-o', roundtrip, rebuilt], check=True)
        require(roundtrip.read_bytes() == new_dex.read_bytes(), 'Helper DEX round-trip drift')

        manifest = baseline.read(MANIFEST)
        old_version = f'\r\nVersion: {base_version}\r\n'.encode()
        require(manifest.count(old_version) == 1, 'Unexpected manifest version')
        updates = {HELPERS: new_dex.read_bytes(),
                   MANIFEST: manifest.replace(old_version, f'\r\nVersion: {version}\r\n'.encode())}
        staged = work / 'candidate.mpp'
        with ZipFile(staged, 'x', compresslevel=9) as candidate:
            for member in baseline.infolist():
                data = updates[member.filename] if member.filename in updates else baseline.read(member)
                candidate.writestr(copy(member), data, compresslevel=9)
        with ZipFile(staged) as candidate:
            require(candidate.testzip() is None, 'Unreadable candidate MPP')
            require(candidate.namelist() == baseline.namelist(), 'MPP entries changed')
            require({name for name in candidate.namelist()
                     if candidate.read(name) != baseline.read(name)} == updates.keys(),
                    'Unexpected changes in candidate MPP')
        with args.out.open('xb') as output:
            output.write(staged.read_bytes())
    print(f'{digest(args.out.read_bytes())}  {args.out.name}')


if __name__ == '__main__':
    build(base_version='2.5.0', baseline_hash=BASELINE_HASH, version=VERSION,
          patch=HERE / 'player-gesture.patch', changed_classes={'e/e/a/TabPager233.smali'})
