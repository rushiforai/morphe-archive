#!/usr/bin/env python3
"""Run the exact Manager 2.12.0 host against a caller-supplied Beta 105 APKM.
No private APKs are downloaded or committed. Requires Python 3.11+ and Java 25.
"""
import argparse
from collections import Counter
import hashlib
import json
import pathlib
import subprocess
import tempfile
import zipfile
import lzma

from check_beta_startup import ENGINE, ENGINE_SHA
from check_opera import ROOT, check

APKM_SHA = '139b3e522e76c5a78b7e125fa1206523bd2fbd8ad17100c799b08ed6dfb6bbb4'
HOST_SHA = '1b4f5abfb4e624478cbd536b7644f2be36090cf5e39c00455e7de490ff7d619c'


def digest(path):
    with open(path, 'rb') as f:
        return hashlib.file_digest(f, 'sha256').hexdigest()


def engine_digest(apk):
    with zipfile.ZipFile(apk) as z:
        with z.open(ENGINE) as f:
            return hashlib.file_digest(f, 'sha256').hexdigest()


def release_defaults(catalog):
    names = [
        patch['name'] for patch in catalog['patches']
        if patch['default'] and any(
            package['packageName'] == 'com.opera.browser.beta'
            and package['apkFileType'] == 'APKM'
            and any(target['version'] == '105.1.5290.91889' for target in package['targets'])
            for package in patch.get('compatiblePackages') or []
        )
    ]
    if not names or len(set(names)) != len(names):
        raise RuntimeError('Expected unique defaults for the exact Beta snapshot')
    return names


def check_selection(events, requested):
    # Manager filters bundle keys before executing. A successful output file
    # alone does not prove all requested patches were present and executed.
    if not requested or len(set(requested)) != len(requested):
        raise RuntimeError('Expected a non-empty list of unique patch names')
    if any(e.get('type') == 'log' and e.get('level') in ('ERROR', 'SEVERE') for e in events):
        raise RuntimeError('Manager logged an error')
    failed = [e.get('name') for e in events if e.get('type') == 'patch_failed']
    if failed:
        raise RuntimeError(f'Manager reported patch failures: {failed}')
    if 'Disable analytics & tracking' in requested:
        # This test pins the APKM hash, so a partial rewrite is a regression
        # even if the patch found enough strings to finish without an error.
        prefix = 'Opera analytics: neutralized '
        reports = [str(e.get('message', '')).removeprefix('[STDIO]: ') for e in events
                   if e.get('type') == 'log']
        counts = [message.split(' endpoint constant(s):', 1)[0].removeprefix(prefix)
                  for message in reports if message.startswith(prefix)]
        if counts != ['88']:
            raise RuntimeError(f'Expected 88 analytics endpoints on stock Beta, got {counts}')
    completed = [e.get('name') for e in events if e.get('type') == 'patch']
    counts = [e.get('count') for e in events if e.get('type') == 'patches_done']
    if Counter(completed) != Counter(requested) or counts != [len(requested)]:
        raise RuntimeError(f'Manager selection mismatch: expected {requested}, got {completed}, counts {counts}')


# The unsupported-version dialog permits old default patches in Expert mode.
STARTUP_GUARDS = {
    'Hide broken installation dialog': 'installation warning',
    'Ignore browser boot failures': 'boot failure callbacks',
}


def check_guards(events):
    messages = Counter(e.get('message') for e in events
                       if e.get('type') == 'log' and e.get('level') == 'INFO')
    for name, item in STARTUP_GUARDS.items():
        if messages[f'Opera: unsupported startup target, preserving stock {item}.'] != 1:
            raise RuntimeError(f'Missing or duplicate startup guard for {name}')


def dex_digests(apk):
    with zipfile.ZipFile(apk) as z:
        entries = {}
        for name in z.namelist():
            if name.endswith('.dex'):
                with z.open(name) as f:
                    entries[name] = hashlib.file_digest(f, 'sha256').hexdigest()
        if 'classes.dex' not in entries:
            raise RuntimeError('No primary DEX')
        return entries


def check_host(events, apk, expected):
    finished = [event for event in events if event.get('type') == 'finished']
    if len(finished) != 1 or 'failure' not in finished[0] or finished[0]['failure'] is not None:
        raise RuntimeError('Manager host did not finish successfully: ' + repr(finished))
    with zipfile.ZipFile(apk) as z:
        if z.testzip() is not None:
            raise RuntimeError('Patched APK failed ZIP CRC validation')
    try:
        if engine_digest(apk) != expected:
            raise RuntimeError('Patched APK changed the stock Opera engine')
    except KeyError as e:
        raise RuntimeError('Patched APK lost the required ARMv7 Opera engine; disable native library stripping') from e


def main():
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument('--manager', type=pathlib.Path, required=True)
    p.add_argument('--apkm', type=pathlib.Path, required=True)
    p.add_argument('--bundle', type=pathlib.Path, required=True)
    p.add_argument('--strip', action='store_true', help='Negative control: Manager strips the real engine on a dual-ABI profile')
    p.add_argument('--force-startup', action='store_true',
                   help='Exercise both unsupported startup patches as in an Expert mode override')
    p.add_argument('--catalog', type=pathlib.Path,
                   help='Include exact Beta defaults from the matching release patches-list.json')
    p.add_argument('patches', nargs='*')
    args = p.parse_args()
    if args.catalog:
        args.patches = release_defaults(json.loads(args.catalog.read_text())) + args.patches
    if not args.patches or len(set(args.patches)) != len(args.patches):
        p.error('Select at least one patch and avoid duplicates with catalog defaults')
    requested = list(args.patches)
    if args.force_startup:
        if set(requested).intersection(STARTUP_GUARDS):
            p.error('Use a selection without startup overrides as the comparison baseline')
        requested.extend(STARTUP_GUARDS)
    if digest(args.apkm) != APKM_SHA:
        raise RuntimeError('Unexpected stock Beta APKM SHA-256')
    with tempfile.TemporaryDirectory(prefix='beta-manager-') as tmp:
        d = pathlib.Path(tmp)
        host = d / 'host.jar'
        with zipfile.ZipFile(args.manager) as z:
            host.write_bytes(lzma.decompress(z.read('assets/jvm/patcher-host.jar.xz')))
        if digest(host) != HOST_SHA:
            raise RuntimeError('Unexpected Manager 2.12.0 host SHA-256')
        with zipfile.ZipFile(args.apkm) as splits:
            if sum(n.endswith('.apk') for n in splits.namelist()) != 47:
                raise RuntimeError('Expected 47 APKs')
        for name in ('temp', 'workspace'):
            (d / name).mkdir()
        req = dict(packageName='com.opera.browser.beta', inputFile=str(args.apkm.resolve()), outputFile=str(d/'patched.apk'), mergedApkFile=str(d/'merged.apk'), temporaryDir=str(d/'temp'), workspaceDir=str(d/'workspace'), bundles=[dict(uid=1, patchesFile=str(args.bundle.resolve()), patches=requested, options={})], stripUnusedNativeLibs=args.strip, device=dict(supportedAbis=['arm64-v8a','armeabi-v7a'], localeTags=['en-US'], densityDpi=480))
        (d/'request.json').write_text(json.dumps(req))
        (d/'commands').write_text(json.dumps(dict(type='run',requestFile=str(d/'request.json'))) + '\n')
        # Frameworks are packaged in the APK, not in the extracted host JAR.
        subprocess.run(['java','-Xmx2g','-cp',str(host)+':'+str(args.manager.resolve()),'app.morphe.manager.patcher.host.HostMainKt',str(d/'commands'),str(d/'events')], check=True, timeout=360)
        events = [json.loads(line) for line in (d/'events').read_text().splitlines()]
        for event in events:
            if event.get('type') == 'log' and event.get('level') in ('WARN', 'WARNING', 'ERROR', 'SEVERE'):
                print(event['level'], event.get('message', ''))
        check_selection(events, requested)
        if args.force_startup:
            # The two extra patches must explicitly decline to edit this build.
            # The export preflight below still validates the original selection.
            check_guards(events)
        expected = engine_digest(d/'merged.apk')
        if expected != ENGINE_SHA:
            raise RuntimeError('Merged APK engine does not match the pinned stock engine')
        catalog = json.loads((args.catalog or ROOT / 'patches-list.json').read_bytes())
        report = check(d/'patched.apk', catalog, patches=args.patches,
                       device=('arm64-v8a', 'armeabi-v7a', '36'))
        if args.strip and not (report['status'] == 'blocked' and
                               any('Missing ARMv7 Opera engine' in issue for issue in report['issues'])):
            raise RuntimeError(f'Expected preflight to reject a stripped output: {report}')
        check_host(events, d/'patched.apk', expected)
        if report['status'] != 'static_checks_passed':
            raise RuntimeError(f'Output check failed: {report}')
        print('DEX', json.dumps(dex_digests(d/'patched.apk'), sort_keys=True))
        print('PASS: exact Manager host completed, ZIP valid, ARMv7 engine unchanged:', expected)


if __name__ == '__main__':
    main()
