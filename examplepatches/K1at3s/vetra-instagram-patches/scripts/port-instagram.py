#!/usr/bin/env python3
"""Tries the patches on another Instagram version and lists what needs work. Runs on this PC only.

  python scripts/port-instagram.py <new .apkm>            check it, write build/port/<version>/report.md
  python scripts/port-instagram.py <new .apkm> --accept   once the report is clean: move the project to it

It reports the patches that no longer apply, the obfuscated classes named in the patches whose name now
belongs to another class, the feature flags Instagram dropped, and the calls in the patched app
that lead nowhere. It can't tell whether a feature really works: that still takes a phone.
"""
import argparse
import json
import re
import zipfile
from collections import Counter
from concurrent.futures import ThreadPoolExecutor
from pathlib import Path

import vetra
from dexinfo import Apk, open_base

BASELINE = vetra.ROOT / 'docs/mappings/hardcoded.json'
FLAG_FILES = vetra.ROOT / 'extensions/instagram/src/main/java/app/morphe/extension/instagram/patches/devFlags'


def without_comments(text):
    text = re.sub(r'/\*.*?\*/', lambda m: '\n' * m[0].count('\n'), text, flags=re.S)
    return re.sub(r'(?m)(?<![:"])//.*$', '', text)


def named_classes():
    """{obfuscated class named in the patches: [file:line, ...]}"""
    found = {}
    for path in sorted((vetra.ROOT / 'patches/src/main/kotlin').rglob('*.kt')):
        for number, line in enumerate(without_comments(vetra.read(path)).split('\n'), 1):
            for name in re.findall(r'LX/[0-9A-Za-z]{2,};', line):
                found.setdefault(name, []).append(f'{path.name}:{number}')
    return found


def named_flags():
    """{flag id: [file, ...]}. Numbers that aren't flags drop out later: no Instagram table has them."""
    found = {}
    for name in ('LocalPlus', 'HookFlags'):
        for flag in re.findall(r'"(\d{5,6}(?:::\d+)?)"', without_comments(vetra.read(FLAG_FILES / f'{name}.java'))):
            found.setdefault(flag, set()).add(name)
    for item in json.loads(vetra.read(vetra.ROOT / 'docs/mappings/piko_recommended_flags_v3.json')):
        for part in [item, *item.get('parameters', [])]:
            for flag in part['code'].split(','):
                found.setdefault(flag, set()).add('recommended flags')
    return found


def flag_ids(apk):
    """Every id and id::parameter in Instagram's own table."""
    ids, config = set(), None
    for line in apk.flags.splitlines():
        if match := re.match(r'\*_(\d+)', line):
            config = match[1]
            ids.add(config)
        elif config and (match := re.match(r'_(\d+)', line)):
            ids.add(f'{config}::{match[1]}')
    return ids


def baseline(apk, version):
    ids = flag_ids(apk)
    return {'version': version,
            'classes': {name: apk.shape(name) for name in sorted(named_classes()) if name in apk.classes},
            'flags': sorted(ids & named_flags().keys())}


def likeness(a, b):
    a, b = Counter(a), Counter(b)
    return 2 * sum((a & b).values()) / max(1, sum(a.values()) + sum(b.values()))


def compare_classes(old, apk):
    problems, shapes = [], None
    for name, where in named_classes().items():
        before = old['classes'].get(name)
        if before is None:
            problems.append(f'`{name}` ({", ".join(where)}): not in {old["version"]} either, check it by hand')
            continue
        now = apk.shape(name) if name in apk.classes else []
        if now == before:
            continue
        if shapes is None:
            shapes = [(k, apk.shape(k)) for k in apk.classes if k.startswith('LX/')]
        near = sorted(((likeness(before, s), k) for k, s in shapes if abs(len(s) - len(before)) <= 4 + len(before) // 4),
                      reverse=True)[:3]
        problems.append(f'`{name}` ({", ".join(where)}) is {"another class" if now else "gone"} now '
                        f'({likeness(before, now):.0%} alike). Closest: '
                        + ', '.join(f'`{k}` {score:.0%}' for score, k in near))
    return problems


def compare_flags(old, apk, version):
    ids, flags = flag_ids(apk), named_flags()
    if not ids:
        return ['assets/params_map.txt is gone: the flags could not be checked']
    problems = [f'`{flag}` ({", ".join(sorted(flags[flag]))}) is gone'
                for flag in old['flags'] if flag in flags and flag not in ids]
    if version not in vetra.read(FLAG_FILES / 'RecommendedFlags.java'):
        problems.append('`RecommendedFlags.unavailableFlags` does not know this version: list the flags that are gone')
    return problems


def read_info(path):
    bundle = zipfile.ZipFile(path)
    if 'info.json' not in bundle.namelist():
        vetra.fail('this file has no info.json: use the .apkm from APKMirror')
    info = json.loads(bundle.read('info.json'))
    if info['pname'] != 'com.instagram.android':
        vetra.fail(f'this is {info["pname"]}, not Instagram')
    if not any(n.startswith('lib/arm64-v8a/') for n in open_base(path).namelist()) and 'arm64' not in info['variant']:
        vetra.fail('this is not the arm64-v8a build')
    return info['release_version'], info['versioncode']


def accept(apk, version, code):
    old_version, old_code = vetra.instagram()
    for path in (vetra.CONSTANTS, vetra.ROOT / 'README.md'):
        text = vetra.read(path)
        vetra.write(path, text.replace(old_version, version).replace(old_code, code))
    vetra.write(BASELINE, json.dumps(baseline(apk, version), indent=1) + '\n')
    print(f'Moved from {old_version} to {version}. Add a CHANGELOG section, then run scripts/release.py')


def main():
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument('apkm', type=Path)
    parser.add_argument('--accept', action='store_true', help='move the project to this version')
    parser.add_argument('--bundle', type=Path, help='use this .mpp instead of building one')
    args = parser.parse_args()
    apkm = args.apkm.resolve()
    version, code = read_info(apkm)
    old = json.loads(vetra.read(BASELINE)) if BASELINE.exists() else None
    if args.accept:
        return accept(Apk(str(apkm)), version, code)
    if old is None:
        vetra.fail(f'{BASELINE} is missing: run this with --accept on the version the patches are for')

    out = vetra.ROOT / 'build/port' / version
    out.mkdir(parents=True, exist_ok=True)
    print(f'Instagram {version} ({code}), patches written for {old["version"]}')
    bundle = (args.bundle or vetra.gradle(out / 'build.log', 'buildAndroid')).resolve()
    with ThreadPoolExecutor() as pool:
        patching = pool.submit(vetra.patch, bundle, apkm, out, '-f', '--continue-on-error')
        stock = Apk(str(apkm))
        classes, flags = compare_classes(old, stock), compare_flags(old, stock, version)
        applied, failed = patching.result()
    patched = out / 'patched.apk'
    calls = sorted(set(Apk(str(patched)).dangling()) - set(stock.dangling())) if patched.exists() else \
        ['no APK was written']

    sections = {
        f'Patches that failed ({len(applied)} applied)': [f'**{name}**: {error}' for name, error in failed.items()],
        'Classes named in the patches': classes,
        'Feature flags': flags,
        'Calls that lead nowhere in the patched app': [f'`{c}`' if '->' in c else c for c in calls],
    }
    text = f'# Instagram {version} ({code})\n\nPatches written for {old["version"]}.\n'
    for title, items in sections.items():
        text += f'\n## {title}\n' + ('\n'.join(f'- {i}' for i in items) if items else 'Nothing to do.') + '\n'
        print(f'{len(items):4}  {title}')
    warnings = re.findall(r'(?m)^WARNING: (.+)$', vetra.read(out / 'patch.log'))
    text += '\n## Patches that went in with a part missing\n' + ('\n'.join(f'- {w}' for w in warnings) or 'None.') + '\n'
    print(f'{len(warnings):4}  Patches that went in with a part missing (not an error)')
    vetra.write(out / 'report.md', text)
    print(f'Report: {out / "report.md"}\nPatched app for the phone: {patched}')
    raise SystemExit(1 if any(sections.values()) else 0)


if __name__ == '__main__':
    main()
