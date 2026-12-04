#!/usr/bin/env python3
"""Exact Yandex signature-permission coinstallation diagnosis on an emulator.

prepare and run are separate stages. Only the two allowlisted report JSON files
are CI artifacts; APKs, ephemeral keys and full command logs stay private.
"""
import argparse
import json
import os
from pathlib import Path
import re
import secrets
import shutil
import subprocess
import time
import xml.etree.ElementTree as ET

from android_smoke import MORPHE_SHA, MORPHE_URL, command, download, payload_sha, sha

ROOT = Path(__file__).resolve().parents[1]
WORK = ROOT / 'runtime-private/yandex'
REPORT = ROOT / 'runtime-report/yandex'
MUSIC = 'ru.yandex.music'
WEATHER = 'ru.yandex.weatherplugin'
PERMISSION = 'com.yandex.permission.READ_CREDENTIALS'
BUNDLE_SHA = '864b073d8ddc9a1c0b822eabe64b61318df4bc2cb97da60783b40e7090af710a'
BUNDLE_COMMIT = '2b0da15710a7f6a1b082ded15cc0f24466cee953'
BUNDLE_RUN = 46968823378
BUNDLE_URL = 'https://github.com/Basil-AS/ru-apps-patches/releases/download/v1.5.0-beta.3/patches-1.5.0-beta.3.mpp'
VENDOR_CERT = 'aca405ded8b25cb2e8c6da69425d2b4307d087c1276fc06ad5942731ccc51dba'
PATCHES = ['Disable AppsFlyer', 'Disable analytics libraries', 'Spoof VPN status',
           'Spoof VPN telemetry field', 'Disable Yandex Weather ads',
           'Fix Yandex credential permission conflict']
UI_LABEL_CATEGORIES = {
    'privacy_or_terms': r'политик[а-я]* конфиденциальности|пользовательск[а-я]* соглашени[а-я]*|privacy|terms|consent',
    'accept_or_agree': r'принять|согласен|согласна|соглашаюсь|accept|agree',
    'continue_or_start': r'продолжить|начать|далее|continue|get started|\bnext\b',
    'location_permission': r'геопозиц|местоположени|location|precise',
    'permission_choice': r'разрешить|не разрешать|только в этот раз|allow|deny|only this time',
    'loading': r'загрузк|загружа|подождите|loading|please wait',
    'connection_or_retry': r'нет интернета|нет соединения|не удалось|попробовать снова|повторить|try again|retry|no internet|network error',
    'forecast_content': r'прогноз|ощущается|осадки|влажность|forecast|feels like|precipitation|humidity',
}


def save(name, value):
    REPORT.mkdir(parents=True, exist_ok=True)
    target = REPORT / name
    temporary = target.with_suffix('.tmp')
    temporary.write_text(json.dumps(value, ensure_ascii=False, indent=2) + '\n')
    temporary.replace(target)


def sanitized(text, limit=4000):
    text = re.sub(r'https?://\S+', '<url>', text)
    text = re.sub(r'[\w.+-]+@[\w.-]+\.[A-Za-z]{2,}', '<email>', text)
    text = re.sub(r'eyJ[A-Za-z0-9_-]+\.[A-Za-z0-9_-]+(?:\.[A-Za-z0-9_-]+)?', '<token>', text)
    text = re.sub(r'(?i)\b(authorization|cookie|token|android_id|advertising_id|device_id)\s*[:=]\s*\S+', r'\1=<redacted>', text)
    text = text.replace(str(ROOT), '<workspace>')
    text = re.sub(r'/data/(?:app|user|local/tmp)/[^\s]+', '<device-path>', text)
    return text[:limit]


def inspect(*args, log):
    result = command(['java', '-Xmx2g', '-cp', f'{WORK / "classes"}:{WORK / "morphe.jar"}',
                      'ApkInspection', *args], log=WORK / log)
    records = [json.loads(line) for line in result.stdout.splitlines() if line.startswith('{')]
    if len(records) != 1 or not records[0]['verified']:
        raise ValueError('APK signature verification did not produce exactly one verified result')
    return records[0]


def input_profile(package, version_code):
    profiles = json.loads((ROOT / 'research/2026-12-02/patch-profiles.json').read_text())['sets']
    matches = [p for p in profiles if p['package'] == package and int(p['version_code']) == version_code]
    if len(matches) != 1 or len(matches[0]['inputs']) != 1 or matches[0]['requires_merge']:
        raise ValueError('Expected exactly one pinned standalone APK profile')
    profile = matches[0]
    original = profile['inputs'][0]
    sources = json.loads((ROOT / 'research/2026-12-02/official-sources.json').read_text())['applications']
    sources = [s for s in sources if s['package'] == package and int(s['version_code']) == version_code]
    if len(sources) != 1:
        raise ValueError('Exact official source metadata is missing or ambiguous')
    candidates = [s for s in sources[0]['download_urls']
                  if s['size'] == original['size_bytes'] and original['file'] in s['candidate_input_by_size']]
    if len(candidates) != 1 or not candidates[0]['url'].startswith('https://static.rustore.ru/'):
        raise ValueError('Expected one exact official RuStore APK URL')
    return profile, original, candidates[0]['url']


def prepare(bundle_dir):
    WORK.mkdir(parents=True, exist_ok=True)
    WORK.chmod(0o700)
    REPORT.mkdir(parents=True, exist_ok=True)
    bundles = list(bundle_dir.rglob('*.mpp'))
    if len(bundles) != 1 or sha(bundles[0]) != BUNDLE_SHA:
        raise ValueError('Pinned beta bundle missing, ambiguous or SHA-256 mismatch')
    shutil.copyfile(bundles[0], WORK / 'patches.mpp')
    sources = []
    signatures = {}
    for package, version_code, target in [(MUSIC, 24026582, 'music-original.apk'),
                                         (WEATHER, 260110032, 'weather-original.apk')]:
        profile, original, url = input_profile(package, version_code)
        if package == WEATHER and profile['selected_patches'] != PATCHES:
            raise ValueError('Weather main six-patch profile changed; review this diagnosis')
        download(url, WORK / target, original['sha256'])
        if (WORK / target).stat().st_size != original['size_bytes']:
            raise ValueError('Original APK length mismatch')
        sources.append({'package': package, 'version_name': profile['version_name'],
                        'version_code': version_code, 'file': target, 'source_url': url,
                        'sha256': original['sha256'], 'size_bytes': original['size_bytes']})
    download(MORPHE_URL, WORK / 'morphe.jar', MORPHE_SHA)
    (WORK / 'classes').mkdir(exist_ok=True)
    command(['java', '-m', 'jdk.compiler/com.sun.tools.javac.Main', '-cp', WORK / 'morphe.jar', '-d', WORK / 'classes',
             ROOT / 'scripts/java/ApkInspection.java'], log=WORK / 'helper-compile.log')
    for name in ['music-original', 'weather-original']:
        verified = inspect('verify', WORK / (name + '.apk'), log=name + '-signature.jsonl')
        if verified['certificates'] != [VENDOR_CERT]:
            raise ValueError('Original APK signer differs from the verified Yandex certificate')
        signatures[name] = verified
    password, key = WORK / 'ephemeral-password', WORK / 'ephemeral.p12'
    if key.exists() or password.exists():
        raise ValueError('Refusing to reuse signing material; use a fresh private preparation directory')
    password.write_text(secrets.token_hex(24))
    password.chmod(0o600)
    command(['java', '-m', 'java.base/sun.security.tools.keytool.Main', '-genkeypair', '-keystore', key, '-storetype', 'PKCS12',
             '-storepass:file', password, '-keypass:file', password, '-alias', 'ru-apps-beta',
             '-keyalg', 'RSA', '-keysize', '3072', '-validity', '7',
             '-dname', 'CN=Ephemeral Yandex coinstallation diagnosis'], log=WORK / 'key-generation.log')
    signatures['weather-resigned'] = inspect('sign', WORK / 'weather-original.apk',
        WORK / 'weather-resigned.apk', key, password, log='weather-resigned-signature.jsonl')
    if payload_sha(WORK / 'weather-original.apk') != payload_sha(WORK / 'weather-resigned.apk'):
        raise ValueError('Resigning changed the non-META-INF APK payload')
    args = ['java', '-Xmx4g', '-jar', WORK / 'morphe.jar', 'patch', '--exclusive', '--unsigned',
            '--validate', '--save-original', 'OFF', '-p', WORK / 'patches.mpp',
            '-o', WORK / 'weather-patched-unsigned.apk', '-r', WORK / 'patch-result.json',
            '-t', WORK / 'patch-work']
    for patch in PATCHES:
        args += ['-e', patch]
    args.append(WORK / 'weather-original.apk')
    command(args, timeout=600, log=WORK / 'patch.log')
    patched = json.loads((WORK / 'patch-result.json').read_text())
    if not patched['success'] or set(patched['appliedPatches']) != set(PATCHES) or patched['failedPatches']:
        raise ValueError('Exact Weather patch profile did not apply completely')
    signatures['weather-patched'] = inspect('sign', WORK / 'weather-patched-unsigned.apk',
        WORK / 'weather-patched.apk', key, password, log='weather-patched-signature.jsonl')
    test_certificate = signatures['weather-resigned']['certificates']
    if test_certificate != signatures['weather-patched']['certificates'] or test_certificate == [VENDOR_CERT]:
        raise ValueError('Test signing identities do not isolate the expected signature difference')
    report = {'schema_version': 1, 'prepared': True, 'source_commit': os.environ.get('GITHUB_SHA'),
              'bundle_source_commit': BUNDLE_COMMIT, 'bundle_run_id': BUNDLE_RUN,
              'bundle_sha256': BUNDLE_SHA, 'morphe_sha256': MORPHE_SHA, 'sources': sources,
              'selected_patches': PATCHES, 'signatures': signatures,
              'files': {name: sha(WORK / name) for name in ['music-original.apk', 'weather-original.apk',
                                                           'weather-resigned.apk', 'weather-patched.apk']},
              'resigned_non_META_INF_payload_identical': True,
              'signing': 'Fresh ephemeral CI key shared only by the two modified Weather variants; no user key.',
              'runtime_tested': False}
    save('preparation.json', report)
    print(json.dumps({'prepared': 'Yandex coinstallation', 'bundle_sha256': BUNDLE_SHA}), flush=True)


def adb(*args, timeout=90):
    try:
        result = command(['adb', *args], check=False, timeout=timeout)
        return {'exit_code': result.returncode, 'timeout': False, 'output': result.stdout}
    except subprocess.TimeoutExpired as error:
        partial = error.stdout or b''
        if isinstance(partial, bytes):
            partial = partial.decode(errors='replace')
        return {'exit_code': 124, 'timeout': True, 'output': partial}


def success(result):
    return result['exit_code'] == 0 and not result['timeout'] and any(
        line.strip() == 'Success' for line in result['output'].splitlines())


def duplicate_permission(result):
    return (result['exit_code'] != 0 and not result['timeout'] and
            'INSTALL_FAILED_DUPLICATE_PERMISSION' in result['output'] and
            PERMISSION in result['output'] and MUSIC in result['output'])


def public_result(result):
    return {'exit_code': result['exit_code'], 'timeout': result['timeout'],
            'output': sanitized(result['output'])}


def crash_indicators(text):
    own = bool(re.search(r'(?:Process:|>>>|Cmdline:)\s*' + re.escape(WEATHER) + r'(?=[:,\s]|$)', text))
    return {'weather_named': own,
            'signals': sorted(set(re.findall(r'\bSIG(?:SEGV|ABRT|BUS|ILL|FPE)\b', text))) if own else [],
            'exception_types': sorted(set(re.findall(r'\b(?:[a-zA-Z_$][\w$]*\.)+[A-Za-z_$][\w$]*(?:Exception|Error)\b', text)))[:20] if own else [],
            'native_modules': sorted(set(re.findall(r'\b(lib[A-Za-z0-9_.+-]+\.so)\b', text)))[:30] if own else [],
            'system_died': 'DeadSystemException' in text or 'Process: system_server' in text}


def summarize_ui(xml):
    """Export only fixed categories/counts, never arbitrary screen text or IDs."""
    nodes = list(ET.fromstring(xml).iter('node'))
    labels = [node.get(key, '') for node in nodes for key in ['text', 'content-desc'] if node.get(key)]
    text = '\n'.join(labels).casefold()
    packages = {node.get('package') for node in nodes}
    return {'classification': 'captured', 'node_count': len(nodes), 'label_count': len(labels),
            'label_categories': sorted(name for name, pattern in UI_LABEL_CATEGORIES.items()
                                       if re.search(pattern, text)),
            'weather_nodes_present': WEATHER in packages,
            'system_permission_nodes_present': bool(packages & {
                'com.android.permissioncontroller', 'com.google.android.permissioncontroller'}),
            'arbitrary_text_exported': False}


def visible_ui():
    path = '/data/local/tmp/yandex-diagnosis-window.xml'
    adb('shell', 'rm', '-f', path, timeout=10)
    try:
        dumped = adb('shell', 'uiautomator', 'dump', '--compressed', path, timeout=30)
        if dumped['exit_code'] or dumped['timeout']:
            return {'classification': 'dump_unavailable', 'timeout': dumped['timeout']}
        content = adb('shell', 'cat', path, timeout=10)
        if content['exit_code'] or content['timeout']:
            return {'classification': 'dump_unreadable', 'timeout': content['timeout']}
        try:
            return summarize_ui(content['output'])
        except ET.ParseError:
            return {'classification': 'dump_invalid_xml'}
    finally:
        adb('shell', 'rm', '-f', path, timeout=10)


def launch_weather():
    resolved = adb('shell', 'cmd', 'package', 'resolve-activity', '--brief', '-a', 'android.intent.action.MAIN',
                   '-c', 'android.intent.category.LAUNCHER', WEATHER)
    components = [line.strip() for line in resolved['output'].splitlines() if line.strip().startswith(WEATHER + '/')]
    if not components:
        return {'classification': 'launcher_unresolved', 'functional_tested': False}
    cleared = adb('logcat', '-b', 'crash', '-c')
    started = adb('shell', 'am', 'start', '-W', '-n', components[-1], timeout=120)
    samples = []
    observation_started = time.monotonic()
    for delay in (10, 20, 30):
        time.sleep(delay)
        pid = adb('shell', 'pidof', WEATHER, timeout=20)
        samples.append({'elapsed_observation_seconds': round(time.monotonic() - observation_started, 2),
                        'process_present': pid['exit_code'] == 0 and bool(pid['output'].strip())})
    crash = adb('logcat', '-b', 'crash', '-d', '-v', 'brief', timeout=30)
    activity = adb('shell', 'dumpsys', 'activity', 'activities', timeout=45)
    crash_buffer = {'cleared': cleared['exit_code'] == 0 and not cleared['timeout'],
                    'clear_exit_code': cleared['exit_code'], 'clear_timeout': cleared['timeout'],
                    'read_succeeded': crash['exit_code'] == 0 and not crash['timeout'],
                    'read_exit_code': crash['exit_code'], 'read_timeout': crash['timeout']}
    indicators = crash_indicators(crash['output'])
    resumed = [line.strip() for line in activity['output'].splitlines()
               if WEATHER in line and ('ResumedActivity' in line or 'topResumedActivity' in line)]
    # The same package is launched twice. A failed reset could leave an earlier
    # variant's crash in the buffer, so it must not establish a new crash verdict.
    if not crash_buffer['cleared'] or not crash_buffer['read_succeeded']:
        state = 'environment_or_observation_incomplete'
    elif indicators['weather_named']:
        state = 'crash_observed'
    elif indicators['system_died'] or activity['timeout'] or activity['exit_code'] != 0:
        state = 'environment_or_observation_incomplete'
    elif started['exit_code'] == 0 and not started['timeout'] and all(s['process_present'] for s in samples):
        state = 'process_survived_60_seconds'
    else:
        state = 'launch_failed_or_process_exited'
    ui = visible_ui()
    adb('shell', 'am', 'force-stop', WEATHER)
    return {'classification': state, 'launch': public_result(started), 'samples': samples,
            'resumed_activity': [sanitized(line, 1000) for line in resumed],
            'foreground_components': sorted(set(re.findall(re.escape(WEATHER) + r'/[A-Za-z0-9_.$]+', '\n'.join(resumed)))),
            'visible_ui': ui,
            'crash_buffer': crash_buffer,
            'crash_indicators': indicators, 'functional_tested': False,
            'ads_visual_check': False, 'sso_tested': False}


def observe_launch():
    try:
        return launch_weather()
    except Exception as error:
        return {'classification': 'observation_failed',
                'error': sanitized(str(error), 1500), 'functional_tested': False}


def compare_launches(original, patched):
    original_components = original.get('foreground_components', [])
    patched_components = patched.get('foreground_components', [])
    return {'original_classification': original['classification'],
            'patched_classification': patched['classification'],
            'same_launch_classification': original['classification'] == patched['classification'],
            'both_processes_survived_60_seconds': all(record['classification'] == 'process_survived_60_seconds'
                                                     for record in [original, patched]),
            'same_foreground_components': bool(original_components) and original_components == patched_components,
            'original_foreground_components': original_components,
            'patched_foreground_components': patched_components,
            'original_ui': original.get('visible_ui', {'classification': 'not_observed'}),
            'patched_ui': patched.get('visible_ui', {'classification': 'not_observed'}),
            'functional_readiness_established': False,
            'scope': 'Original and patched launch observations in the same emulator; UI categories are hints, not proof of working forecast screens or ad suppression.'}


def run():
    preparation = json.loads((REPORT / 'preparation.json').read_text())
    for name, expected in preparation['files'].items():
        if sha(WORK / name) != expected:
            raise ValueError('Prepared input changed before Android testing')
    properties = ['ro.build.version.release', 'ro.build.version.sdk', 'ro.build.fingerprint',
                  'ro.product.cpu.abilist', 'ro.dalvik.vm.native.bridge', 'ro.hardware', 'ro.kernel.qemu']
    environment = {key: sanitized(adb('shell', 'getprop', key)['output'].strip()) for key in properties}
    serial = adb('get-serialno')['output'].strip()
    if not serial.startswith('emulator-') or environment['ro.hardware'] not in ['ranchu', 'ranchu64', 'goldfish']:
        raise ValueError('Refusing to uninstall applications outside an Android emulator')
    report = {'schema_version': 1, 'preparation': preparation, 'environment': environment, 'cases': [],
              'coinstall_verdict': 'not_completed', 'original_launch': {'classification': 'not_attempted'},
              'launch': {'classification': 'not_attempted'},
              'scope': 'Installer permission ownership and separate original/patched 60-second Weather process observations; no login, SSO, payment or all-screen ad verification.'}
    save('coinstallation.json', report)
    original_server = adb('shell', 'pidof', 'system_server')['output'].strip()
    service = adb('shell', 'service', 'check', 'package')
    if not original_server or 'Service package: found' not in service['output']:
        report['coinstall_verdict'] = 'environment_package_service_unavailable'
        save('coinstallation.json', report)
        return 1
    for package in [WEATHER, MUSIC]:
        adb('shell', 'am', 'force-stop', package)
        adb('uninstall', package)

    def step(name, args, expected='success'):
        result = adb(*args, timeout=240)
        matched = success(result) if expected == 'success' else duplicate_permission(result)
        current_server = adb('shell', 'pidof', 'system_server', timeout=20)
        stable = current_server['exit_code'] == 0 and current_server['output'].strip() == original_server
        report['cases'].append({'name': name, 'expected': expected, 'expected_result_observed': matched,
                                'system_server_unchanged': stable, **public_result(result)})
        if not matched or not stable:
            report['coinstall_verdict'] = 'environment_restarted' if not stable else 'unexpected_' + name
        save('coinstallation.json', report)
        print(json.dumps({'case': name, 'expected_result_observed': matched, 'system_server_unchanged': stable}), flush=True)
        return matched and stable

    sequence = [
        ('install_original_music_owner', ['install', '-r', '-t', WORK / 'music-original.apk'], 'success'),
        ('install_original_weather_with_same_vendor_certificate', ['install', '-r', '-t', WORK / 'weather-original.apk'], 'success'),
        ('remove_original_weather_keep_music_owner', ['uninstall', WEATHER], 'success'),
        ('resigned_weather_conflict_control', ['install', '-r', '-t', WORK / 'weather-resigned.apk'], 'duplicate_permission'),
        ('install_patched_weather_with_music_owner', ['install', '-r', '-t', WORK / 'weather-patched.apk'], 'success'),
    ]
    for name, args, expected in sequence:
        if not step(name, args, expected):
            return 1
        if name == 'install_original_weather_with_same_vendor_certificate':
            report['original_launch'] = observe_launch()
            save('coinstallation.json', report)
            print(json.dumps({'original_launch_classification': report['original_launch']['classification']}), flush=True)
    report['coinstall_verdict'] = 'confirmed_conflict_and_patched_coinstallation'
    report['sso_restored'] = False
    for package in [MUSIC, WEATHER]:
        metadata = adb('shell', 'dumpsys', 'package', package)
        report.setdefault('installed_metadata', {})[package] = [sanitized(line.strip(), 1000)
            for line in metadata['output'].splitlines()
            if any(field in line for field in ['primaryCpuAbi=', 'secondaryCpuAbi=', 'versionCode=', 'versionName=', 'installed='])]
    save('coinstallation.json', report)
    report['launch'] = observe_launch()
    report['launch_comparison'] = compare_launches(report['original_launch'], report['launch'])
    save('coinstallation.json', report)
    print(json.dumps({'coinstall_verdict': report['coinstall_verdict'],
                      'separate_launch_classification': report['launch']['classification']}), flush=True)
    return 0


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('stage', choices=['prepare', 'run'])
    parser.add_argument('--bundle-dir', type=Path, default=WORK / 'ci-bundle')
    args = parser.parse_args()
    try:
        code = 0
        if args.stage == 'prepare':
            prepare(args.bundle_dir)
        else:
            code = run()
    except Exception as error:
        failure = {'stage': args.stage, 'classification': 'diagnostic_setup_or_environment_failure',
                   'error': sanitized(str(error), 1500), 'runtime_pass': False}
        filename = 'preparation.json' if args.stage == 'prepare' else 'coinstallation.json'
        previous = json.loads((REPORT / filename).read_text()) if (REPORT / filename).exists() else {}
        previous['diagnostic_error'] = failure
        if args.stage == 'prepare':
            previous['prepared'] = False
        save(filename, previous)
        print(json.dumps(failure), flush=True)
        code = 1
    raise SystemExit(code)
