"""Copy license and notice files verbatim from the pinned Cast runtime inputs."""
from hashlib import sha256
from io import BytesIO
import json
from pathlib import Path, PurePosixPath
import re
import sys
from zipfile import ZipFile

artifacts, coords, pins, pom, output = map(Path, sys.argv[1:])
checksums = {Path(name).name: digest for digest, name in
             (row.split(maxsplit=1) for row in pins.read_text().splitlines())}
docs = re.compile(r'(^|[_\-.])(?:license[s]?|notice[s]?|copying|copyright)(?=$|[_\-.])', re.I)
rows = []
catalog = {}


def collect(archive, context):
    for entry in archive.infolist():
        name = PurePosixPath(entry.filename)
        if entry.is_dir():
            continue
        if name.is_absolute() or '..' in name.parts or '\\' in entry.filename:
            raise ValueError(f'Unexpected archive path: {entry.filename}')
        if name.suffix == '.jar':
            with ZipFile(BytesIO(archive.read(entry))) as inner:
                yield from collect(inner, (*context, *name.parts))
        elif name.suffix != '.class' and docs.search(name.name):
            yield (*context, *name.parts), archive.read(entry)


output.mkdir(parents=True, exist_ok=False)
for coord, name in sorted({tuple(row.split('\t')) for row in coords.read_text().splitlines()}):
    source = artifacts / name
    contents = source.read_bytes()
    digest = sha256(contents).hexdigest()
    if digest != checksums[name]:
        raise ValueError(f'Runtime dependency SHA-256 mismatch: {coord}')
    with ZipFile(BytesIO(contents)) as archive:
        catalog[coord] = []
        for parts, content in collect(archive, ()):
            path = output.joinpath(name, *parts)
            path.parent.mkdir(parents=True, exist_ok=True)
            with path.open('xb') as file:
                file.write(content)
            rows.append((coord, path.relative_to(output).as_posix(), sha256(content).hexdigest()))
            catalog[coord].append(path)
        if 'third_party_licenses.json' in archive.namelist():
            entries = json.loads(archive.read('third_party_licenses.json'))
            text = archive.read('third_party_licenses.txt')
            for key, location in entries.items():
                start, length = location['start'], location['length']
                if start < 0 or length < 0 or start + length > len(text):
                    raise ValueError(f'Invalid license text range: {coord}, {key}')
(output / 'notice-file-index.tsv').write_text(
    'coordinate\tartifact-and-entry\tsha256\n' + ''.join('\t'.join(row) + '\n' for row in rows))
(output / 'pom-licenses.tsv').write_bytes(pom.read_bytes())
(output / 'NOTICE.txt').write_text(
    'nicoid Re — Cast Framework runtime notices\n'
    'The archive paths below preserve license and notice texts supplied by the upstream runtime dependencies.\n'
    'Coordinates and license declarations are recorded in pom-licenses.tsv.\n'
    'AndroidX/Kotlin classes used by Cast are repackaged under app.nicoid.castvendor.\n'
    'The shipped app reuses its existing ListenableFuture interface.\n\n'
    + ''.join(f'{coord}\t{len(paths)} embedded files\n' for coord, paths in catalog.items()))
print(f'{len(catalog)} SHA-256 pinned artifacts checked, {len(rows)} embedded license/notice files copied')
