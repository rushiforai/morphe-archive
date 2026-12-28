"""Check a Beta 105 Manager export or compare a standalone Opera APK to stock, offline."""
import argparse
import json
from pathlib import Path
import re
import struct
import zipfile
import zlib

from audit_opera import PACKAGES, ROOT, select
from check_beta_startup import BETA, VERSION, REPATCH, check_apk, check_device
from check_manager_apk import manifest
from check_snapshot_catalog import index
from compare_stock import compare, read
from inspect_stock_apk import inspect

BROWSERS = {BETA: 'Opera Beta', 'com.opera.browser': 'Opera Stable',
            'com.opera.gx': 'Opera GX', 'com.opera.mini.native': 'Opera Mini'}


def selection(catalog, package, version, defaults, patches):
    kind = 'APKM' if package == BETA else 'APK'
    eligible = {}
    for (name, inputs), row in index(catalog).items():
        if (package, kind) not in inputs:
            continue
        source = next(p for p in row['compatiblePackages']
                      if (p['packageName'], p['apkFileType']) == (package, kind))
        if any(t['version'] == version for t in source['targets']):
            eligible[name] = row['default']
    enabled = [n for n, enabled in eligible.items() if enabled]
    requested = (enabled if defaults else []) + patches
    return dict(catalog_input=kind, defaults=enabled,
                optional=[n for n in eligible if not eligible[n]],
                requested=requested if defaults or patches else None,
                unavailable=sorted(set(requested) - eligible.keys()))


def check(path, catalog, defaults=False, patches=(), device=None):
    report = dict(status='blocked', artifact='unknown', packaging='unchecked',
                  device='untested', launch='untested', signature='unchecked',
                  catalog=catalog['version'], issues=[], actions=[])
    issues, actions = report['issues'], report['actions']
    try:
        with zipfile.ZipFile(path) as z:
            names = z.namelist()
            if 'base.apk' in names:
                report['artifact'] = 'split archive'
                issues.append('Expected one APK, received a split archive.')
                actions.append('Patch the complete archive in Manager and check the exported APK.')
                return report
            report['artifact'] = 'APK'
            if len(set(names)) != len(names) or sum(e.file_size for e in z.infolist()) > 1024**3:
                raise ValueError
            root = manifest(z)
            if root.tag != 'manifest' or len(root.findall('application')) != 1:
                raise ValueError
            package, version = root.get('package'), root.get('versionName', '')
            if package not in BROWSERS or not re.fullmatch(r'[0-9]+(?:[.][0-9]+)+', version):
                issues.append('Unknown Opera package or version.')
                actions.append('Choose an original supported Opera build or a Beta 105 export.')
                return report
            report.update(browser=BROWSERS[package], package=package, version=version)
            report.update(selection(catalog, package, version, defaults, list(patches)))
            if not report['defaults'] and not report['optional']:
                issues.append('No exact catalog target for this build.')
                actions.append('Choose a pinned version. Wildcards require manual review.')
            requested = report['requested'] or []
            if len(requested) != len(set(requested)):
                issues.append('Duplicate patch selection.')
                actions.append('Request each patch once, including any defaults.')
            if report['unavailable']:
                issues.append('Requested patches are unavailable for this input.')
                actions.append('Remove unavailable patches from the selection.')
            if root.get('split'):
                report['artifact'] = 'split APK'
                issues.append('A single split is incomplete.')
                actions.append(REPATCH if package == BETA else 'Use a standalone APK.')
                return report
            if package == BETA:
                if version != VERSION:
                    issues.append('Only the Beta 105.1.5290.91889 export is covered.')
                    actions.append('Check the exact browser version in Manager.')
                    return report
                try:
                    check_apk(path)
                    report['packaging'] = 'Beta engine, manifest and ZIP checks passed'
                except RuntimeError as exc:
                    report['packaging'] = 'failed'
                    issues.append(str(exc).removesuffix(REPATCH).strip())
                    actions.append(REPATCH)
                if device:
                    primary, abis32, sdk = (v.strip() for v in device)
                    if not primary or not sdk.isdecimal() or len(sdk) > 3 or not int(sdk):
                        issues.append('Incomplete device details.')
                        actions.append('Read the ABI and Android SDK properties from the device.')
                    else:
                        try:
                            check_device(primary, abis32, int(sdk))
                            report['device'] = 'ABI and SDK requirements met'
                        except RuntimeError as exc:
                            report['device'] = 'incompatible'
                            issues.append(str(exc))
                            actions.append('Use Android 10 or later with native 32-bit ARM support.')
                else:
                    actions.append('Check native 32-bit ARM support and Android 10 or later with --device.')
            else:
                if root.get('requiredSplitTypes') or root.find('application').get('isSplitRequired') == 'true':
                    issues.append('This APK requires additional splits.')
                    actions.append('Use the standalone distribution.')
                    return report
                if 'classes.dex' not in names or z.testzip() is not None:
                    raise ValueError
                baseline = read(ROOT / 'evidence/stock-1.5' / (PACKAGES[package] + '.json'))
                result = compare(baseline, inspect(path))
                report['stock_match'] = result['candidate'] == result['baseline']
                report['lost_markers'] = result['lost']
                report['wildcard_only'] = select(catalog, package, version)['wildcard_only']
                if not report['stock_match'] or result['lost'] or report['wildcard_only']:
                    report['packaging'] = 'standalone review required'
                    actions.append('Compare with a clean stock APK and review version-specific patch targets.')
                    if not issues:
                        report['status'] = 'review'
                    return report
                report['packaging'] = 'matches stock snapshot'
                actions.append('Check device compatibility separately before patching.')
    except (OSError, ValueError, IndexError, KeyError, struct.error, EOFError,
            RuntimeError, zipfile.BadZipFile, zlib.error, OverflowError):
        report['packaging'] = 'failed'
        issues.append('Unreadable APK, invalid manifest or failed integrity check.')
        actions.append('Obtain a complete, unmodified input and repeat the export.')
        return report
    if not issues:
        report['status'] = 'static_checks_passed'
        actions.append('Verify the signature and test launch, navigation and restart on an isolated device.')
    return report


def describe(report):
    for key, value in report.items():
        if key in ('issues', 'actions') and value:
            print(key.capitalize())
            for item in value:
                print('  -', item)
            continue
        if isinstance(value, list):
            value = ', '.join(value) or 'none'
        print(key.replace('_', ' ').capitalize(), '-', value if value is not None else 'unspecified')


def main(argv=None):
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('apk', type=Path)
    parser.add_argument('--json', action='store_true')
    parser.add_argument('--defaults', action='store_true', help='Include exact-version default patches')
    parser.add_argument('--patch', action='append', default=[], help='Requested patch name, repeatable')
    parser.add_argument('--device', nargs=3, metavar=('PRIMARY_ABI', 'ABIS32', 'SDK'),
                        help='Check Beta requirements only')
    args = parser.parse_args(argv)
    try:
        catalog = json.loads((ROOT / 'patches-list.json').read_bytes())
        if not catalog.get('version') or not index(catalog):
            raise ValueError
    except (OSError, ValueError, KeyError, AttributeError, TypeError):
        report = dict(status='blocked', launch='untested', issues=['Missing or invalid patch catalog.'],
                      actions=['Run from a complete checkout of the matching release.'])
    else:
        report = check(args.apk, catalog, args.defaults, args.patch, args.device)
    if args.json:
        print(json.dumps(report, indent=2))
    else:
        describe(report)
    return int(report['status'] != 'static_checks_passed')


if __name__ == '__main__':
    raise SystemExit(main())
