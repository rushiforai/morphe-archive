#!/usr/bin/env python3
"""Bounded Weather startup attribution; no permission grants or APK artifacts.

All APK candidates are prepared before the emulator starts. The runtime tree
stops on an invalid original baseline and performs at most six observations.
"""
import argparse
import hashlib
import json
from pathlib import Path
import shutil
import zipfile

import yandex_install_smoke as common
from audit_apk_payloads import exclusion

ROOT = Path(__file__).resolve().parents[1]
WORK = ROOT / 'runtime-private/yandex-startup'
REPORT = ROOT / 'runtime-report/yandex-startup'
PERMISSION_PATCH = 'Fix Yandex credential permission conflict'
ADS_PATCH = 'Disable Yandex Weather ads'
ANALYTICS_PATCH = 'Disable analytics libraries'
VPN_PATCHES = ['Spoof VPN status', 'Spoof VPN telemetry field']
CONTAINER = common.WEATHER + '/.newui.container.ContainerActivity'
SPLASH = common.WEATHER + '/.ui.common.activity.SplashActivity'
VARIANT_PATCHES = {
    'permission_only': [PERMISSION_PATCH],
    'rebuild_only': ['Disable AppsFlyer'],
    'without_analytics': [p for p in common.PATCHES if p != ANALYTICS_PATCH],
    'ads_permission': [ADS_PATCH, PERMISSION_PATCH],
    'vpn_permission': [*VPN_PATCHES, PERMISSION_PATCH],
}
CASES = {
    'original_no_music': {'variant': 'original', 'music_owner': False},
    'resigned_no_music': {'variant': 'resigned', 'music_owner': False},
    'permission_with_music': {'variant': 'permission_only', 'music_owner': True},
    'rebuild_no_music': {'variant': 'rebuild_only', 'music_owner': False},
    'without_analytics_with_music': {'variant': 'without_analytics', 'music_owner': True},
    'full_profile_with_music': {'variant': 'full_profile', 'music_owner': True},
    'ads_with_music': {'variant': 'ads_permission', 'music_owner': True},
    'vpn_with_music': {'variant': 'vpn_permission', 'music_owner': True},
}
BLOCKED = {'splash_persisted', 'crash_observed', 'launch_failed_or_process_exited'}
INCOMPLETE = {'measurement_incomplete', 'install_failed', 'environment_changed'}


def configure():
    common.WORK, common.REPORT = WORK, REPORT


def zip_fingerprints(path):
    """Public byte fingerprints bind local DEX audits to the actual CI files."""
    with zipfile.ZipFile(path) as archive:
        names = [name for name in archive.namelist()
                 if name in ['AndroidManifest.xml', 'resources.arsc'] or
                 (name.startswith('classes') and name.endswith('.dex') and '/' not in name)]
        return {name: hashlib.sha256(archive.read(name)).hexdigest() for name in sorted(names)}


def strict_resigning_payload(path):
    """Include SDK META-INF resources; exclude only exact JAR signatures."""
    with zipfile.ZipFile(path) as archive:
        entries = archive.infolist()
        if len(entries) != len({item.filename for item in entries}):
            raise ValueError('Duplicate ZIP entry names in signing control')
        rows = [(item.filename, hashlib.sha256(archive.read(item)).hexdigest())
                for item in entries if not item.is_dir()
                and exclusion(item.filename) != 'exact_jar_signature_entry']
    encoded = json.dumps(sorted(rows), ensure_ascii=False, separators=(',', ':')).encode()
    return {'sha256': hashlib.sha256(encoded).hexdigest(), 'entries': len(rows),
            'sdk_meta_inf_entries': sum(name.startswith('META-INF/') for name, _ in rows)}


def prepare(bundle_dir):
    configure()
    # Reuse the exact official URLs, SHA/signature checks, unchanged resign
    # control and fresh per-job key. This also prepares the full six-patch APK.
    common.prepare(bundle_dir)
    preparation = json.loads((REPORT / 'preparation.json').read_text())
    original_payload = strict_resigning_payload(WORK / 'weather-original.apk')
    resigned_payload = strict_resigning_payload(WORK / 'weather-resigned.apk')
    if original_payload != resigned_payload:
        raise ValueError('Resigning changed non-signature APK payload, including SDK META-INF data')
    preparation['strict_resigning_payload_validation'] = {
        'scope': 'Every non-directory ZIP entry except exact JAR signature filenames; manifest, ARSC, DEX and SDK META-INF included',
        'original': original_payload, 'resigned': resigned_payload, 'identical': True,
    }
    certificate = preparation['signatures']['weather-resigned']['certificates']
    variants = {
        'original': {'file': 'weather-original.apk', 'patches': [],
                     'signature': preparation['signatures']['weather-original']},
        'resigned': {'file': 'weather-resigned.apk', 'patches': [],
                     'signature': preparation['signatures']['weather-resigned']},
        'full_profile': {'file': 'weather-patched.apk', 'patches': common.PATCHES,
                         'signature': preparation['signatures']['weather-patched']},
    }
    for name, patches in VARIANT_PATCHES.items():
        unsigned = WORK / f'weather-{name}-unsigned.apk'
        output = WORK / f'weather-{name}.apk'
        result_path = WORK / f'{name}-patch-result.json'
        temporary = WORK / f'{name}-patch-work'
        args = ['java', '-Xmx4g', '-jar', WORK / 'morphe.jar', 'patch', '--exclusive', '--unsigned',
                '--validate', '--save-original', 'OFF', '-p', WORK / 'patches.mpp',
                '-o', unsigned, '-r', result_path, '-t', temporary]
        for patch in patches:
            args += ['-e', patch]
        args.append(WORK / 'weather-original.apk')
        common.command(args, timeout=600, log=WORK / f'{name}-patch.log')
        result = json.loads(result_path.read_text())
        if not result['success'] or set(result['appliedPatches']) != set(patches) or result['failedPatches']:
            raise ValueError(f'Exact diagnostic patch subset failed: {name}')
        signature = common.inspect('sign', unsigned, output, WORK / 'ephemeral.p12',
                                   WORK / 'ephemeral-password', log=f'{name}-signature.jsonl')
        if signature['certificates'] != certificate:
            raise ValueError('Diagnostic candidates do not share the same fresh signing identity')
        variants[name] = {'file': output.name, 'patches': patches, 'signature': signature}
        unsigned.unlink()
        shutil.rmtree(temporary, ignore_errors=True)
    for variant in variants.values():
        path = WORK / variant['file']
        variant['sha256'] = common.sha(path)
        variant['entry_sha256'] = zip_fingerprints(path)
        preparation['files'][variant['file']] = variant['sha256']
    preparation.update({
        'diagnostic_kind': 'conditional_weather_startup_attribution',
        'variants': variants,
        'maximum_runtime_observations': 6,
        'rebuild_only_patch_scope': 'Disable AppsFlyer is a verified no-op in this exact Weather APK; this control tests the general Morphe rebuild path, not every resource-patching path.',
        'rebuild_only_non_META_INF_payload_identical': common.payload_sha(WORK / variants['rebuild_only']['file']) == common.payload_sha(WORK / variants['original']['file']),
        'all_candidates_prepared_before_emulator': True,
        'runtime_tested': False,
    })
    common.save('preparation.json', preparation)
    print(json.dumps({'prepared': 'Weather conditional startup attribution',
                      'candidate_count': len(variants), 'maximum_runtime_observations': 6}), flush=True)


def startup_outcome(launch):
    """A live process on Splash is explicitly not successful startup."""
    buffer = launch.get('crash_buffer', {})
    if not buffer.get('cleared') or not buffer.get('read_succeeded'):
        return 'measurement_incomplete'
    state = launch.get('classification')
    if state in ['crash_observed', 'launch_failed_or_process_exited']:
        return state
    if state != 'process_survived_60_seconds':
        return 'measurement_incomplete'
    components = launch.get('foreground_components', [])
    if components == [CONTAINER]:
        return 'container_reached'
    if components == [SPLASH]:
        return 'splash_persisted'
    return 'measurement_incomplete'


def next_step(history):
    """Pure bounded decision tree: one new observation or one final diagnosis."""
    names = [case['name'] for case in history]
    if len(set(names)) != len(names) or any(name not in CASES for name in names):
        raise ValueError('Unexpected or repeated diagnostic case')
    outcomes = {case['name']: case['startup_outcome'] for case in history}
    if any(value not in BLOCKED | INCOMPLETE | {'container_reached'} for value in outcomes.values()):
        raise ValueError('Unknown startup outcome')

    def observe(name):
        return {'next_case': name, 'classification': 'in_progress'}

    def finish(classification):
        return {'next_case': None, 'classification': classification}

    if 'original_no_music' not in outcomes:
        return observe('original_no_music')
    if outcomes['original_no_music'] != 'container_reached':
        return finish('original_baseline_inconclusive')
    if any(value in INCOMPLETE for value in outcomes.values()):
        return finish('environment_or_measurement_inconclusive')
    if 'resigned_no_music' not in outcomes:
        return observe('resigned_no_music')
    if outcomes['resigned_no_music'] in BLOCKED:
        return finish('resigning_alone_blocks_startup')
    if 'permission_with_music' not in outcomes:
        return observe('permission_with_music')
    if outcomes['permission_with_music'] in BLOCKED:
        if 'rebuild_no_music' not in outcomes:
            return observe('rebuild_no_music')
        if outcomes['rebuild_no_music'] in BLOCKED:
            return finish('morphe_noop_rebuild_control_blocks_startup')
        return finish('permission_coexistence_or_resource_rebuild_blocks_startup')
    if 'without_analytics_with_music' not in outcomes:
        return observe('without_analytics_with_music')
    if outcomes['without_analytics_with_music'] == 'container_reached':
        if 'full_profile_with_music' not in outcomes:
            return observe('full_profile_with_music')
        if outcomes['full_profile_with_music'] in BLOCKED:
            return finish('analytics_patch_inclusion_blocks_startup')
        return finish('previous_full_profile_blocker_not_reproduced')
    if 'ads_with_music' not in outcomes:
        return observe('ads_with_music')
    if 'vpn_with_music' not in outcomes:
        return observe('vpn_with_music')
    ads_blocked = outcomes['ads_with_music'] in BLOCKED
    vpn_blocked = outcomes['vpn_with_music'] in BLOCKED
    if ads_blocked and vpn_blocked:
        return finish('both_isolated_subsets_block_startup')
    if ads_blocked:
        return finish('ads_patch_subset_blocks_startup')
    if vpn_blocked:
        return finish('vpn_patch_subset_blocks_startup')
    return finish('nonanalytics_combination_blocks_startup')


def installed(package):
    result = common.adb('shell', 'pm', 'list', 'packages', package, timeout=30)
    if result['exit_code'] or result['timeout']:
        raise RuntimeError('Cannot establish installed package state')
    return ('package:' + package) in {line.strip() for line in result['output'].splitlines()}


def remove_if_present(package):
    if not installed(package):
        return {'present_before': False, 'absent_after': True}
    common.adb('shell', 'am', 'force-stop', package, timeout=30)
    removed = common.adb('uninstall', package, timeout=240)
    if not common.success(removed) or installed(package):
        raise RuntimeError('Cannot establish fresh application state after uninstall')
    return {'present_before': True, 'absent_after': True, 'uninstall': common.public_result(removed)}


def run():
    configure()
    preparation = json.loads((REPORT / 'preparation.json').read_text())
    for name, expected in preparation['files'].items():
        if common.sha(WORK / name) != expected:
            raise ValueError('Prepared input changed before startup diagnosis')
    properties = ['ro.build.version.release', 'ro.build.version.sdk', 'ro.build.fingerprint',
                  'ro.product.cpu.abilist', 'ro.dalvik.vm.native.bridge', 'ro.hardware', 'ro.kernel.qemu']
    environment = {key: common.sanitized(common.adb('shell', 'getprop', key)['output'].strip()) for key in properties}
    serial = common.adb('get-serialno')['output'].strip()
    if not serial.startswith('emulator-') or environment['ro.hardware'] not in ['ranchu', 'ranchu64', 'goldfish']:
        raise ValueError('Refusing to uninstall applications outside an Android emulator')
    report = {'schema_version': 1, 'preparation': preparation, 'environment': environment, 'cases': [],
              'diagnostic_result': {'classification': 'not_completed'},
              'diagnostic_completion_is_not_functional_success': True,
              'permission_grants_modified': False, 'functional_tested': False,
              'ads_visual_check': False, 'sso_tested': False}
    common.save('startup-attribution.json', report)
    server = common.adb('shell', 'pidof', 'system_server')['output'].strip()
    service = common.adb('shell', 'service', 'check', 'package')
    if not server or 'Service package: found' not in service['output']:
        report['diagnostic_result'] = {'classification': 'package_service_unavailable', 'next_case': None}
        common.save('startup-attribution.json', report)
        return 1
    remove_if_present(common.WEATHER)
    remove_if_present(common.MUSIC)
    while True:
        decision = next_step(report['cases'])
        report['diagnostic_result'] = decision
        common.save('startup-attribution.json', report)
        if decision['next_case'] is None:
            break
        if len(report['cases']) >= 6:
            raise RuntimeError('Refusing to exceed the bounded startup observation plan')
        name = decision['next_case']
        spec = CASES[name]
        variant = preparation['variants'][spec['variant']]
        case = {'name': name, 'variant': spec['variant'], 'music_owner_expected': spec['music_owner'],
                'apk_sha256': variant['sha256'], 'selected_patches': variant['patches'],
                'weather_cleanup': remove_if_present(common.WEATHER)}
        # A prior Weather launch may have contacted Music's credential provider.
        # Recreate the same clean owner state for every comparison case.
        case['music_cleanup'] = remove_if_present(common.MUSIC)
        if spec['music_owner']:
            owner = common.adb('install', '-r', '-t', WORK / 'music-original.apk', timeout=240)
            case['music_install'] = common.public_result(owner)
            if not common.success(owner) or not installed(common.MUSIC):
                case['startup_outcome'] = 'install_failed'
                report['cases'].append(case)
                continue
        case['music_owner_present'] = installed(common.MUSIC)
        if case['music_owner_present'] != spec['music_owner']:
            raise RuntimeError('Music ownership setup differs from the diagnostic case')
        installation = common.adb('install', '-r', '-t', WORK / variant['file'], timeout=240)
        case['install'] = common.public_result(installation)
        if not common.success(installation) or not installed(common.WEATHER):
            case['startup_outcome'] = 'install_failed'
        else:
            metadata = common.adb('shell', 'dumpsys', 'package', common.WEATHER, timeout=30)
            case['installed_metadata'] = [common.sanitized(line.strip(), 1000)
                for line in metadata['output'].splitlines()
                if any(field in line for field in ['primaryCpuAbi=', 'secondaryCpuAbi=', 'versionCode=', 'versionName='])]
            case['launch'] = common.observe_launch()
            case['startup_outcome'] = startup_outcome(case['launch'])
        current = common.adb('shell', 'pidof', 'system_server', timeout=20)
        case['system_server_unchanged'] = current['exit_code'] == 0 and not current['timeout'] and current['output'].strip() == server
        if not case['system_server_unchanged']:
            case['startup_outcome'] = 'environment_changed'
        report['cases'].append(case)
        common.save('startup-attribution.json', report)
        print(json.dumps({'case': name, 'startup_outcome': case['startup_outcome'],
                          'system_server_unchanged': case['system_server_unchanged']}), flush=True)
    report['container_reached_cases'] = [case['name'] for case in report['cases'] if case['startup_outcome'] == 'container_reached']
    report['startup_blocked_cases'] = [case['name'] for case in report['cases'] if case['startup_outcome'] in BLOCKED]
    common.save('startup-attribution.json', report)
    print(json.dumps(report['diagnostic_result']), flush=True)
    return 1 if 'inconclusive' in report['diagnostic_result']['classification'] else 0


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('stage', choices=['prepare', 'run'])
    parser.add_argument('--bundle-dir', type=Path, default=WORK / 'ci-bundle')
    args = parser.parse_args()
    configure()
    try:
        code = 0
        if args.stage == 'prepare':
            prepare(args.bundle_dir)
        else:
            code = run()
    except Exception as error:
        filename = 'preparation.json' if args.stage == 'prepare' else 'startup-attribution.json'
        previous = json.loads((REPORT / filename).read_text()) if (REPORT / filename).exists() else {}
        previous['diagnostic_error'] = {'stage': args.stage, 'classification': 'diagnostic_setup_or_environment_failure',
                                        'error': common.sanitized(str(error), 1500), 'runtime_pass': False}
        if args.stage == 'prepare':
            previous['prepared'] = False
        common.save(filename, previous)
        print(json.dumps(previous['diagnostic_error']), flush=True)
        code = 1
    raise SystemExit(code)
