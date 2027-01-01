"""Generate the small Android edit plan for a reviewed pair of game and mod versions.

Only maintainers run this. Each instruction either copies a range from the user's
game file or the downloaded Lovely manifests, or inserts literal patch text.
"""
import argparse
import csv
from gzip import GzipFile
from hashlib import sha256
from pathlib import Path
from struct import pack
from tempfile import TemporaryDirectory
from zipfile import ZipFile

from build import compile_rules, stage

WINDOW = 12


def index(data):
    # Keep the first occurrence so that unchanged game code is copied in long runs.
    result = {}
    for i in range(len(data) - WINDOW + 1):
        result.setdefault(data[i:i + WINDOW], i)
    return result


def instructions(source, manifests, manifest_index, result):
    """Positive length + offset copies from source || manifests. Negative length inserts bytes."""
    source_index = index(source)
    pos = pending = 0
    while pos < len(result):
        key = result[pos:pos + WINDOW]
        start = source_index.get(key)
        if start is None:
            start = manifest_index.get(key)
            if start is None:
                pos += 1
                continue
            start += len(source)
        if pending < pos:
            yield pack('>i', pending - pos) + result[pending:pos]
        data, offset = (source, start) if start < len(source) else (manifests, start - len(source))
        length = WINDOW
        while offset + length < len(data) and pos + length < len(result) and data[offset + length] == result[pos + length]:
            length += 1
        yield pack('>ii', length, start)
        pos += length
        pending = pos
    if pending < pos:
        yield pack('>i', pending - pos) + result[pending:pos]
    yield pack('>i', 0)


def generate(games, folder, output):
    with TemporaryDirectory() as tmp:
        tmp = Path(tmp)
        stage(folder, tmp / 'mods.zip')
        edits = {}
        with ZipFile(tmp / 'mods.zip') as mods:
            manifests = b''.join(mods.read(n) for n in sorted(mods.namelist())
                                 if ('/lovely/' in n and n.endswith('.toml'))
                                 or n in ('Mods/Steamodded/src/core.lua', 'Mods/Steamodded/src/crash_handler.lua'))
            manifest_index = index(manifests)
            for game_path in games:
                with ZipFile(game_path) as game, (tmp / 'rules.csv').open('w') as report:
                    if b'morphe-pokermon.enabled' not in game.read('assets/main.lua'):
                        raise ValueError('Apply In-game mods for the selected build before generating the plan')
                    with ZipFile(tmp / 'compiled.zip', 'w') as dest:
                        compile_rules(game, mods, dest, csv.writer(report), True)
                    with ZipFile(game_path) as original, ZipFile(tmp / 'compiled.zip') as compiled:
                        for path in sorted(compiled.namelist()):
                            if not path.startswith(('assets/Mods/', 'assets/morphe-poke/')) and path != 'assets/main.lua':
                                continue
                            target = path.removeprefix('assets/')
                            name = target.removeprefix('morphe-poke/')
                            source = mods.read(name) if name.startswith('Mods/') else original.read('assets/' + name)
                            result = compiled.read(path)
                            if target.startswith('morphe-poke/') and name != 'engine/load_manager.lua':
                                source = source.replace(b'\r\n', b'\n')
                            if source == result and name.startswith('Mods/'):
                                continue
                            key = (target, sha256(source).digest())
                            if key not in edits:
                                program = b''.join(instructions(source, manifests, manifest_index, result))
                                edits[key] = sha256(result).digest() + program

        with GzipFile(filename='', fileobj=output, mode='wb', mtime=0) as out:
            out.write(b'PKM1' + sha256(manifests).digest())
            for (target, digest), program in sorted(edits.items()):
                name = target.encode('ascii')
                out.write(pack('>H', len(name)) + name + digest + program)
            out.write(pack('>H', 0))


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('folder', type=Path, help='Directory with both upstream archives')
    parser.add_argument('output', type=Path)
    parser.add_argument('games', nargs='+', type=Path, help='Catalog APKs with and without Skip intro')
    args = parser.parse_args()
    with args.output.open('wb') as stream:
        generate(args.games, args.folder, stream)
