"""Compare host invoke sites, never string-pool matches or extension self-calls."""
import argparse
import hashlib
import json
import re
import subprocess
import tempfile
import zipfile
from collections import Counter
from pathlib import Path
from repo_paths import ROOT

CONTRACTS = ROOT / 'docs/compatibility/anchor-coverage.json'
METHOD = re.compile(rb'\|\[[0-9a-fA-F]+\] (\S+)')
CALL = re.compile(rb'\|[0-9a-fA-F]+: invoke-[\w/-]+\s+\{[^}]*\}, (Lapp/zaxor/[^ ]+;\.\S+)')


def sites(lines):
    caller = None
    for line in lines:
        if b'Class descriptor  :' in line:
            caller = None
        elif b'|[' in line:
            match = METHOD.search(line)
            caller = match[1] if match else None
        elif b'Lapp/zaxor/' in line and caller and not caller.startswith(b'app.zaxor.'):
            match = CALL.search(line)
            if match:
                yield (caller + b' -> ' + match[1]).decode('utf-8', 'backslashreplace')


def scan(apk, dexdump):
    counts = Counter()
    with zipfile.ZipFile(apk) as archive, tempfile.TemporaryDirectory() as tmp:
        dex = Path(tmp) / 'input.dex'
        members = [n for n in archive.namelist() if re.fullmatch(r'classes(?:[2-9]|[1-9]\d+)?\.dex', n)]
        if not members or len(set(members)) != len(members):
            raise ValueError(f'{apk}: missing or duplicate DEX')
        for name in members:
            data = archive.read(name)
            if b'Lapp/zaxor/' not in data:
                continue
            dex.write_bytes(data)
            del data
            with subprocess.Popen([dexdump, '-d', str(dex)], stdout=subprocess.PIPE) as proc:
                counts.update(sites(proc.stdout))
                if proc.wait():
                    raise ValueError(f'dexdump failed for {name}')
    return counts


def digest(path):
    with path.open('rb') as stream:
        return hashlib.file_digest(stream, 'sha256').hexdigest()


def compare(expected, actual):
    if not expected or any(type(n) is not int or n < 1 for n in expected.values()):
        raise ValueError('Empty or invalid anchor contract')
    return [f'{key}: expected >= {n}, found {actual.get(key, 0)}'
            for key, n in expected.items() if actual.get(key, 0) < n]


def probe_errors(log):
    # Accept the existing CLI instrumentation and aggregated probes.txt format.
    misses = []
    for line in log.splitlines():
        match = re.search(r'(?:^|\s)(MISS \S+|PROBE (?:if|methodOrNull|returnVoid|matchAll) .+?(?:present=false|found=false|n=0)\b)', line)
        if match:
            misses.append(match[1])
    return sorted(set(misses))


def check(app, apk, report, dexdump, contracts=CONTRACTS, log='', required=()):
    pkg = app['packageName']
    if (not isinstance(report, dict) or report.get('success') is not True
            or report.get('failedPatches') or report.get('errors')
            or any(step.get('success') is False for step in report.get('stepResults', []))):
        raise ValueError('Invalid or unsuccessful Morphe report')
    if (report.get('packageName'), report.get('packageVersion')) != (pkg, app['activeBaseline']['versionName']):
        raise ValueError('Morphe package/version mismatch')
    contract = json.loads(contracts.read_bytes())[pkg]
    contract = contract.get('versions', {}).get(report['packageVersion'], contract)
    applied = report.get('appliedPatches')
    if not isinstance(applied, list) or not applied or not all(isinstance(p, str) for p in applied):
        raise ValueError('Missing Morphe appliedPatches')
    if len(set(applied)) != len(applied):
        raise ValueError('Duplicate applied patches')
    if not contract['requiredPatches']:
        raise ValueError('No required patches in contract')
    missing = sorted((set(contract['requiredPatches']) | set(required)) - set(applied))
    expected = contract['sites']
    if not dexdump:
        raise ValueError('dexdump not found')
    actual = scan(apk, dexdump)
    errors = [f'Missing patch: {p}' for p in missing] + compare(expected, actual) + probe_errors(log)
    if contract['referenceVersion'] != report['packageVersion']:
        errors.append(f"Unreviewed APK version: {report['packageVersion']} (reference {contract['referenceVersion']})")
    return {'status': 'FAIL' if errors else 'PASS', 'errors': errors, 'referenceVersion': contract['referenceVersion'], 'expectedSites': len(expected),
            'observedSites': len(actual), 'unreviewedSites': sorted(actual.keys() - expected.keys()),
            'contractSha256': digest(contracts), 'outputSha256': digest(apk)}


def target_digest(app, patches):
    """Pin baseline identity and per-patch compatibility independent of bundle version."""
    baseline = app['activeBaseline']
    rows = [(p['name'], p['default'], cp['targets']) for p in patches
            for cp in p['compatiblePackages'] or [] if cp['packageName'] == app['packageName']]
    identity = [app['packageName'], baseline['versionName'], baseline['versionCode'], baseline['baseApkSha256'],
                baseline.get('splitSha256'), baseline.get('executorchSha256'), sorted(rows, key=lambda r: r[0])]
    return hashlib.sha256(json.dumps(identity, sort_keys=True, separators=(',', ':')).encode()).hexdigest()


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--apk', required=True, type=Path)
    parser.add_argument('--report', required=True, type=Path)
    parser.add_argument('--log', type=Path)
    parser.add_argument('--dexdump')
    parser.add_argument('--candidate', type=Path, help='Write a separate candidate for manual review')
    args = parser.parse_args()
    from rea_verify_apks import find_sdk_tool, run_aapt2_badging
    from repo_paths import BASELINE
    try:
        report = json.loads(args.report.read_bytes())
        tool = args.dexdump or find_sdk_tool('dexdump')
        info = run_aapt2_badging(find_sdk_tool('aapt2'), args.apk)
        if not info['aapt2Ok'] or not info['versionName'] or info['versionName'] != report['packageVersion']:
            raise ValueError('Output version differs from Morphe report')
        pkg = report['packageName']
        if not info['packageName'] or (info['packageName'] != pkg and not info['packageName'].startswith(pkg + '.')):
            raise ValueError('Unexpected output package. Use the Omega pipeline for custom clone IDs.')
        log = args.log.read_text(encoding='utf8', errors='replace') if args.log else ''
        app = {'packageName': pkg, 'activeBaseline': {'versionName': info['versionName']}}
        if args.candidate:
            if args.candidate.exists() or args.candidate.resolve() == CONTRACTS.resolve():
                raise ValueError('Use a new candidate file')
            if report.get('success') is not True or report.get('failedPatches') or report.get('errors') or probe_errors(log):
                raise ValueError('Failed patch run or probe misses')
            calls = scan(args.apk, tool)
            if not calls or not isinstance(report.get('appliedPatches'), list) or not report['appliedPatches']:
                raise ValueError('Empty candidate')
            baseline = next(a for a in json.loads(BASELINE.read_bytes())['apps'] if a['packageName'] == pkg)
            patches = json.loads((ROOT / 'patches-list.json').read_bytes())['patches']
            candidate = {'targetSha256': target_digest(baseline, patches), 'referenceVersion': info['versionName'],
                         'referenceSha256': digest(args.apk), 'requiredPatches': sorted(report['appliedPatches']),
                         'sites': dict(sorted(calls.items()))}
            with args.candidate.open('x', encoding='utf8') as out:
                json.dump({pkg: candidate}, out, ensure_ascii=False, indent=2)
            print(f'REVIEW_REQUIRED: {len(calls)} sites in {args.candidate}')
            return 0
        result = check(app, args.apk, report, tool, log=log)
        print(json.dumps(result, ensure_ascii=False))
        return int(result['status'] != 'PASS')
    except (ValueError, KeyError, TypeError, OSError, StopIteration, zipfile.BadZipFile) as exc:
        parser.error(str(exc))


if __name__ == '__main__':
    raise SystemExit(main())
