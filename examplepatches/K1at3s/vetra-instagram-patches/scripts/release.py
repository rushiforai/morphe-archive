#!/usr/bin/env python3
"""Builds, checks and publishes a Vetra release from this PC.

  python scripts/release.py 0.4.0 <Instagram .apkm>             asks once before it publishes
  python scripts/release.py 0.4.0 <Instagram .apkm> --dry-run   does the checks, then puts everything back

Run it on a clean feature branch that is ahead of main. The notes come from the "## Unreleased" or
"## v0.4.0" section of CHANGELOG.md. Nothing leaves the PC before you answer yes.
"""
import argparse
import datetime
import filecmp
import json
import re
import subprocess
import tempfile
from pathlib import Path

import vetra
from dexinfo import Apk

REPO = 'K1at3s/vetra-instagram-patches'
CHANGED = ['gradle.properties', 'CHANGELOG.md', 'patches-bundle.json', 'patches-list.json']


def release_notes(version):
    path = vetra.ROOT / 'CHANGELOG.md'
    text = re.sub(r'(?m)^## Unreleased[ \t]*(?=\r?$)', f'## v{version}', vetra.read(path), count=1)
    match = re.search(rf'(?ms)^## v{re.escape(version)}[ \t]*\r?\n(.*?)(?=^## |\Z)', text)
    if not match or not match[1].strip():
        vetra.fail(f'CHANGELOG.md has no "## Unreleased" or "## v{version}" section')
    vetra.write(path, text)
    return match[1].replace('\r', '').strip()


def write_bundle(version, notes):
    path = vetra.ROOT / 'patches-bundle.json'
    patcher = re.search(r'Morphe Patcher [\d.]+', vetra.read(path))[0]
    head = f'Vetra v{version} (Release) for Instagram {vetra.instagram()[0]} ({patcher})'
    vetra.write(path, json.dumps({
        'created_at': datetime.datetime.now(datetime.timezone.utc).strftime('%Y-%m-%dT%H:%M:%S'),
        'description': f'{head}\n\n{notes}',
        'download_url': f'https://github.com/{REPO}/releases/download/v{version}/patches-{version}.mpp',
        'signature_download_url': '',
        'version': version,
    }, indent=2) + '\n')
    path = vetra.ROOT / 'patches-list.json'
    listed = json.loads(vetra.read(path))
    listed['version'] = version
    vetra.write(path, json.dumps(listed, indent=2) + '\n')
    return (f'{head}.\n\n### What\'s New\n{notes}\n\n### Add directly in Morphe Manager\n'
            f'- **Source URL:** `https://github.com/{REPO}`\n- **Direct JSON URL (`main`):** '
            f'`https://raw.githubusercontent.com/{REPO}/main/patches-bundle.json`\n')


def main():
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument('version')
    parser.add_argument('apkm', type=Path)
    parser.add_argument('--dry-run', action='store_true')
    args = parser.parse_args()
    version, apkm = args.version.removeprefix('v'), args.apkm.resolve()
    if not re.fullmatch(r'\d+\.\d+\.\d+', version):
        vetra.fail('the version must look like 0.4.0')
    if vetra.git('status', '--porcelain'):
        vetra.fail('there are uncommitted changes')
    branch = vetra.git('rev-parse', '--abbrev-ref', 'HEAD')
    if branch == 'main':
        vetra.fail('switch to a feature branch first')
    vetra.git('fetch', 'origin', 'main', '--tags')
    if vetra.git('tag', '--list', f'v{version}'):
        vetra.fail(f'v{version} exists already')
    if vetra.git('rev-list', 'HEAD..origin/main'):
        vetra.fail('main has commits this branch lacks')

    out = vetra.ROOT / 'build/release' / version
    committed = False
    try:
        notes = release_notes(version)
        path = vetra.ROOT / 'gradle.properties'
        vetra.write(path, re.sub(r'(?m)^version\s*=\s*\S+', f'version = {version}', vetra.read(path)))
        print('Building from scratch and running every check')
        vetra.gradle(Path(tempfile.gettempdir()) / 'vetra-clean.log', 'clean')
        out.mkdir(parents=True, exist_ok=True)
        bundle = vetra.gradle(out / 'build.log', *vetra.CHECKS, 'buildAndroid', ':patches:generatePatchesList',
                              '--no-parallel', '--max-workers=1')
        body = write_bundle(version, notes)
        vetra.write(out / 'notes.md', body)

        print('Patching Instagram with the default choices')
        applied, failed = vetra.patch(bundle, apkm, out)
        if failed:
            vetra.fail(f'these patches failed: {failed}')
        broken = set(Apk(str(out / 'patched.apk')).dangling()) - set(Apk(str(apkm)).dangling())
        if broken:
            vetra.fail(f'calls that lead nowhere in the patched app: {sorted(broken)[:10]}')
        print(f'{len(applied)} patches applied, every call resolves.\n\n{body}\nApp for the phone: {out / "patched.apk"}')
        if args.dry_run:
            return print('Dry run: nothing was published')
        if input(f'Publish v{version} to {REPO}? Type yes: ').strip().lower() not in ('yes', 'evet'):
            return print('Not published')
        vetra.git('commit', '-m', f'chore: Release v{version}', '--', *CHANGED)
        committed = True
    finally:
        if not committed:
            vetra.git('checkout', '--', *CHANGED)

    vetra.git('checkout', 'main')
    vetra.git('merge', '--ff-only', 'origin/main')
    vetra.git('merge', '--ff-only', branch)
    vetra.git('push', 'origin', 'main')
    files = [bundle, vetra.ROOT / 'patches-bundle.json', vetra.ROOT / 'patches-list.json']
    subprocess.run(['gh', 'release', 'create', f'v{version}', '-R', REPO, '--target', vetra.git('rev-parse', 'HEAD'),
                    '--title', f'Vetra v{version}', '--notes-file', str(out / 'notes.md'), *map(str, files)], check=True)
    with tempfile.TemporaryDirectory() as folder:
        subprocess.run(['gh', 'release', 'download', f'v{version}', '-R', REPO, '-D', folder], check=True)
        different = [f.name for f in files if not filecmp.cmp(f, Path(folder) / f.name, shallow=False)]
    if different:
        vetra.fail(f'the published files differ from the local ones: {different}')
    print(f'Published and checked: https://github.com/{REPO}/releases/tag/v{version}')


if __name__ == '__main__':
    main()
