"""Check the theme overlay against the unmodified SwiftKey APK."""
import json
import sys
from pathlib import Path
from zipfile import ZipFile


def references(value):
    if isinstance(value, dict):
        for key, item in value.items():
            if key == 'path' and isinstance(item, str):
                yield item
            else:
                yield from references(item)
    elif isinstance(value, list):
        for item in value:
            yield from references(item)


def check(stock, bundle):
    entries = json.loads(bundle.read('themes/themelist.json'))['themes']
    originals = json.loads(stock.read('assets/themes/themelist.json'))['themes']
    files = set(bundle.namelist())
    if bundle.testzip() or len({p.casefold() for p in files}) != len(bundle.namelist()):
        raise ValueError('Damaged archive or duplicate file path')
    ids = [entry['id'] for entry in entries]
    if len(set(i.casefold() for i in ids)) != len(ids):
        raise ValueError('Duplicate theme IDs')
    folders = {p.split('/')[1] for p in files if p.startswith('themes/') and p.count('/') >= 2}
    native = {item['id'] for item in originals}
    if native & folders or set(ids) != native | folders or any(item not in entries for item in originals):
        raise ValueError('Theme index differs from stock entries plus bundled folders')
    for theme in ids:
        archive, prefix = (stock, 'assets/') if theme in native else (bundle, '')
        base = f'{prefix}themes/{theme}/'
        style = json.loads(archive.read(base + 'style.json').decode('utf-8-sig'))
        for path in references(style):
            archive.getinfo(base + path)
    print(f'{len(ids)} unique IDs: {len(native)} stock, {len(folders)} bundled. All style paths resolved.')


if __name__ == '__main__':
    resource = Path(__file__).resolve().parents[1] / 'patches/src/main/resources/swiftkey/themes.zip'
    with ZipFile(sys.argv[1]) as apk, ZipFile(resource) as themes:
        check(apk, themes)
