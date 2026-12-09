#!/usr/bin/env python3
"""Assemble the pinned, previously built app patches into one Morphe source."""
import argparse
from datetime import datetime, timezone
import hashlib
import json
import os
from pathlib import Path
import shutil
import subprocess
import tempfile
import urllib.request
import zipfile

ROOT = Path(__file__).resolve().parents[1]
INPUTS = {
    'belanje-0.2.0-beta.5.mpp': '86d9f5816eae126ed8f4bfa640c67007ecef45a308aaf3d9be9a5cfc0951630e',
}
INPUT_URLS = {
    'belanje-0.2.0-beta.5.mpp': 'https://github.com/nityanantan23/nity-mods/releases/download/v0.2.0-beta.5/patches-0.2.0-beta.5.mpp',
}
DESKTOP_SHA = '21f8c7a3f92a809d1d0f1927e6cd132eb3c0b5cc044341f55a3892ae90254628'


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--version', default='0.4.0-beta.2')
    parser.add_argument('--shopee-bundle', type=Path, required=True)
    parser.add_argument('--d8', type=Path)
    parser.add_argument('--desktop-jar', type=Path)
    args = parser.parse_args()
    sdk = Path(os.environ.get('ANDROID_HOME', os.environ.get('ANDROID_SDK_ROOT', str(Path.home() / 'Library/Android/sdk'))))
    d8 = args.d8 or sdk / 'build-tools/37.0.0/d8'
    if not d8.is_file():
        parser.error('Install Android build-tools 37.0.0 or pass --d8 /path/to/d8')
    dist = ROOT / 'dist'
    dist.mkdir(exist_ok=True)
    desktop = args.desktop_jar or ROOT / '.local/morphe-desktop-2.6.3-all.jar'
    if not desktop.exists():
        desktop.parent.mkdir(parents=True, exist_ok=True)
        urllib.request.urlretrieve('https://github.com/MorpheApp/morphe-desktop/releases/download/v2.6.3/morphe-desktop-2.6.3-all.jar', desktop)
    if hashlib.sha256(desktop.read_bytes()).hexdigest() != DESKTOP_SHA:
        raise ValueError('Morphe Desktop checksum mismatch')
    entries = {}
    with tempfile.TemporaryDirectory() as temp:
        temp = Path(temp)
        sources = []
        for name, expected in INPUTS.items():
            source = ROOT / 'bundles' / name
            if not source.exists():
                source.parent.mkdir(parents=True, exist_ok=True)
                urllib.request.urlretrieve(INPUT_URLS[name], source)
            if hashlib.sha256(source.read_bytes()).hexdigest() != expected:
                raise ValueError(f'Input checksum mismatch: {name}')
            sources.append(source)
        sources.append(args.shopee_bundle.resolve())
        for index, source in enumerate(sources):
            data = source.read_bytes()
            with zipfile.ZipFile(source) as bundle:
                for entry in bundle.namelist():
                    if entry.endswith('/') or entry == 'META-INF/MANIFEST.MF':
                        continue
                    value = bundle.read(entry)
                    if entry.startswith('classes') and entry.endswith('.dex') and '/' not in entry:
                        continue
                    if entry.endswith('.kotlin_module'):
                        entry = f'META-INF/nity-app-{index}.kotlin_module'
                    if entry in entries:
                        raise ValueError(f'Conflicting bundle resource: {entry}')
                    entries[entry] = value
        merged = temp / 'merged.zip'
        # Recompile the desktop classes together: merging input DEX directly
        # duplicates the synthetic annotations generated independently by D8.
        classes = temp / 'patches.jar'
        with zipfile.ZipFile(classes, 'w') as jar:
            for name, data in entries.items():
                if name.endswith('.class'):
                    jar.writestr(name, data)
        subprocess.run([str(d8), '--min-api', '26', '--classpath', str(desktop.resolve()), '--output', str(merged), str(classes)], check=True)
        with zipfile.ZipFile(merged) as dex:
            for name in dex.namelist():
                entries[name] = dex.read(name)
        entries['META-INF/MANIFEST.MF'] = (
            'Manifest-Version: 1.0\r\nName: Nity Mods\r\n'
            f'Version: {args.version}\r\n'
            'Description: Selectable Belanje and Shopee MY patches\r\n'
            'Author: Nity Mods\r\nLicense: AGPL-3.0-or-later\r\n'
            'Patcher-Version: 2.8.2\r\n\r\n'
        ).encode()
        out = dist / f'nity-mods-{args.version}.mpp'
        with zipfile.ZipFile(out, 'w', zipfile.ZIP_DEFLATED) as bundle:
            for name, data in sorted(entries.items()):
                info = zipfile.ZipInfo(name, (2026, 12, 8, 0, 0, 0))
                info.compress_type = zipfile.ZIP_DEFLATED
                bundle.writestr(info, data)
    metadata = {
        'created_at': datetime.now(timezone.utc).isoformat().replace('+00:00', 'Z'),
        'description': 'Nity Mods: Belanje 5.7.0 and Shopee MY 3.87.12; twenty-one selectable patches. Experimental.',
        'download_url': f'https://github.com/nityanantan23/nity-mods/releases/download/v{args.version}/{out.name}',
        'signature_download_url': '',
        'version': args.version,
    }
    patch_list = {'version': args.version, 'patches': []}
    for app in ['belanje', 'shopee']:
        patch_list['patches'].extend(json.loads((ROOT / f'apps/{app}/patches-list.json').read_text())['patches'])
    names = [p['name'] for p in patch_list['patches']]
    if len(names) != 21 or len(set(names)) != len(names):
        raise ValueError('Expected twenty-one distinct patches')
    for filename, value in [('patches-bundle.json', metadata), ('patches-list.json', patch_list)]:
        (ROOT / filename).write_text(json.dumps(value, indent=2) + '\n')
        shutil.copy2(ROOT / filename, dist / filename)
    checksums = {source.name: hashlib.sha256(source.read_bytes()).hexdigest() for source in sources}
    checksums[out.name] = hashlib.sha256(out.read_bytes()).hexdigest()
    (dist / 'SHA256SUMS').write_text(''.join(f'{value}  {name}\n' for name, value in checksums.items()))
    print(f'{out}: {len(names)} patches, SHA256 {checksums[out.name]}')


if __name__ == '__main__':
    main()
