"""Read-only release audit. Never builds a bundle, patches an APK or publishes an issue."""
import argparse
import json
import os
import subprocess
import sys
from concurrent.futures import ThreadPoolExecutor
from pathlib import Path

from anchor_coverage import CONTRACTS, compare, target_digest
from repo_paths import BASELINE, ROOT, exclusions, filtered


def contracts_check(excluded):
    contracts = json.loads(CONTRACTS.read_bytes())
    patches = filtered(json.loads((ROOT / 'patches-list.json').read_bytes())['patches'], excluded)
    rows = []
    for app in json.loads(BASELINE.read_bytes())['apps']:
        pkg = app['packageName']
        if pkg in excluded:
            continue
        contract = contracts.get(pkg)
        if not contract:
            continue
        names = {p['name'] for p in patches for cp in p['compatiblePackages'] or [] if cp['packageName'] == pkg}
        stale = set(contract['requiredPatches']) - names
        if stale or not contract['requiredPatches'] or not contract['sites']:
            raise ValueError(f'{pkg}: empty or stale anchor contract {sorted(stale)}')
        if contract['targetSha256'] != target_digest(app, patches):
            raise ValueError(f'{pkg}: APK or catalog targets changed. Review coverage on the new APK.')
        for profile in [contract, *contract.get('versions', {}).values()]:
            compare(profile['sites'], profile['sites'])
            if not profile['requiredPatches'] or set(profile['requiredPatches']) - names:
                raise ValueError(f'{pkg}: invalid patch selection')
        contract = contract.get('versions', {}).get(app['activeBaseline']['versionName'], contract)
        rows.append({'package': pkg, 'sites': len(contract['sites']), 'reference': contract['referenceVersion'],
                     'active': app['activeBaseline']['versionName'], 'requiredPatches': len(contract['requiredPatches'])})
    if not rows:
        raise ValueError('Empty audit scope')
    return rows


def run_stage(item):
    name, cmd = item
    try:
        proc = subprocess.run(cmd, cwd=ROOT, capture_output=True, text=True, encoding='utf8', errors='replace',
                              timeout=600, env={**os.environ, 'PYTHONUTF8': '1'})
        return {'name': name, 'status': 'PASS' if not proc.returncode else 'FAIL', 'exitCode': proc.returncode,
                'details': (proc.stdout + proc.stderr).strip()[-4000:]}
    except (OSError, subprocess.TimeoutExpired) as exc:
        return {'name': name, 'status': 'BLOCKED', 'details': str(exc)}


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--static', action='store_true', help='Offline CI preflight only, without APK verification')
    parser.add_argument('--live', action='store_true', help='Query stores during static checks, reporting drift without claiming APK validation')
    parser.add_argument('--exclude-packages', type=exclusions, default=set())
    parser.add_argument('--pipeline', type=Path, default=ROOT / 'build/omega-pipeline')
    parser.add_argument('--stock-root', type=Path, default=ROOT)
    parser.add_argument('--mpp', type=Path)
    parser.add_argument('--mode', choices=['standard', 'clone'], default='standard')
    parser.add_argument('--out', type=Path, default=ROOT / 'build/release-audit')
    args = parser.parse_args()
    out = args.out.resolve()
    out.mkdir(parents=True, exist_ok=True)
    excluded = sorted(args.exclude_packages)
    unknown = set(excluded) - {a['packageName'] for a in json.loads(BASELINE.read_bytes())['apps']}
    if unknown:
        parser.error(f'Unknown excluded packages: {sorted(unknown)}')
    scope = ['--exclude-packages', ','.join(excluded)] if excluded else []
    watch = [] if args.live else ['--offline']
    if not args.static:
        watch = ['--strict']
    py = [sys.executable, '-X', 'utf8']
    stages = {
        'tests': py + ['-m', 'unittest', 'discover', '-s', 'scripts', '-p', 'test_*.py'],
        'ssot': py + ['scripts/sync_ssot.py', '--check', *scope],
        'provenance': py + ['scripts/provenance_attribution_gate.py', '--strict', *scope],
        'upstream': ['node', 'scripts/upstream_version_watch.mjs', '--output', str(out / 'upstream.json'),
                     *watch, *scope],
    }
    if not args.static:
        stages.update({
            'portfolio': py + ['scripts/portfolio_compatibility_report.py', '--root', '.'],
            'featureGap': py + ['scripts/feature_gap_gate.py', '--root', '.', '--strict'],
            'credits': py + ['scripts/generate_patch_credits.py', '--check'],
            'docs': py + ['.github/scripts/generate_patches_readme.py', '--check'],
            'bytecode': py + ['scripts/bytecode_safety_gate.py', '--strict'],
            'returnHooks': py + ['scripts/verify_return_hooks_audit.py', '--root', '.', '--strict'],
            'patches': py + ['scripts/omega_deep_patch_audit.py', '--strict'],
        })
        stages['apk'] = py + ['scripts/rea_verify_apks.py', '--pipeline', str(args.pipeline.resolve()),
                              '--stock-root', str(args.stock_root.resolve()), '--mode', args.mode, '--out', str(out / 'inventory.json'), *scope]
        if args.mpp:
            stages['apk'] += ['--mpp', str(args.mpp.resolve())]
    with ThreadPoolExecutor(max_workers=4) as pool:
        results = list(pool.map(run_stage, stages.items()))
    contracts = []
    try:
        contracts = contracts_check(args.exclude_packages)
        mismatches = [r['package'] for r in contracts if r['active'] != r['reference']]
        results.append({'name': 'contracts', 'status': ('REVIEW' if args.static else 'FAIL') if mismatches else 'PASS',
                        'apps': contracts, 'details': f'No matching reference for {mismatches}' if mismatches else ''})
    except (OSError, KeyError, ValueError, TypeError) as exc:
        results.append({'name': 'contracts', 'status': 'FAIL', 'details': str(exc)})
    if args.static:
        results.append({'name': 'apk', 'status': 'NOT_RUN'})
        for row in contracts:
            if row['active'] != row['reference']:
                print(f"REVIEW {row['package']}: active {row['active']}, reference {row['reference']}")
    for stage in results:
        if stage['name'] == 'upstream' and stage['status'] == 'PASS':
            listing = json.loads((out / 'upstream.json').read_bytes())
            stage['channels'] = {e['packageName']: e['status'] for e in listing['entries']}
            if any(s != 'covered' for s in stage['channels'].values()):
                stage['status'] = 'REVIEW' if args.static else 'FAIL'
    failed = any(r['status'] in ('FAIL', 'BLOCKED') for r in results)
    report = {'status': 'FAIL' if failed else ('STATIC_ONLY' if args.static else 'PASS'),
              'excludedPackages': excluded, 'stages': results}
    (out / 'report.json').write_text(json.dumps(report, indent=2, ensure_ascii=False) + '\n', encoding='utf8')
    for row in results:
        print(f"{row['name']}: {row['status']}")
        if row['name'] == 'upstream' or row['status'] in ('FAIL', 'BLOCKED'):
            print(row['details'][-1000:])
    print(f"{report['status']} -> {out / 'report.json'}")
    return int(failed)


if __name__ == '__main__':
    sys.exit(main())
