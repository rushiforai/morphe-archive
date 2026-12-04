#!/usr/bin/env python3
"""Differential Android launch diagnosis. APKs/keystores never become CI artifacts."""
import argparse
import hashlib
import json
import os
from pathlib import Path
import re
import secrets
import subprocess
import time
import urllib.request
import zipfile

ROOT = Path(__file__).resolve().parents[1]
WORK = ROOT / 'runtime-private'
REPORT = ROOT / 'runtime-report'
MORPHE_URL = 'https://github.com/MorpheApp/morphe-desktop/releases/download/v2.6.0/morphe-desktop-2.6.0-all.jar'
MORPHE_SHA = '273abfc788ea82aaab682827c9c7d79de9366d7b9dff5d57b2bcaf94c574b8b4'
BUNDLE_URL = 'https://github.com/Basil-AS/ru-apps-patches/releases/download/v1.5.0-beta.2/patches-1.5.0-beta.2.mpp'
BUNDLE_SHA = '4819995d57f73128e3fab83b0b3f68b6addffb1c3c3a3a5a25f96082046d4ebb'
PACKAGE = 'ru.aliexpress.buyer'
PATCHES = ['Disable AppsFlyer', 'Disable analytics libraries', 'Spoof VPN status', 'Spoof VPN telemetry field']


def sha(path):
    with path.open('rb') as stream:
        return hashlib.file_digest(stream, 'sha256').hexdigest()


def payload_sha(path):
    digest = hashlib.sha256()
    with zipfile.ZipFile(path) as archive:
        for name in sorted(archive.namelist()):
            if name.upper().startswith('META-INF/') or name.endswith('/'):
                continue
            data = archive.read(name)
            digest.update(name.encode() + b'\0' + hashlib.sha256(data).digest())
    return digest.hexdigest()


def download(url, target, expected):
    if target.exists() and sha(target) == expected:
        return
    temp = target.with_suffix(target.suffix + '.download')
    with urllib.request.urlopen(url, timeout=90) as response, temp.open('wb') as stream:
        while chunk := response.read(1024 * 1024):
            stream.write(chunk)
    if sha(temp) != expected:
        raise ValueError(f'Original/tool SHA mismatch: {target.name}')
    temp.replace(target)


def command(args, *, check=True, timeout=180, log=None):
    result = subprocess.run([str(x) for x in args], cwd=ROOT, text=True, stdout=subprocess.PIPE,
                            stderr=subprocess.STDOUT, timeout=timeout)
    if log is not None:
        log.write_text(result.stdout)
    if check and result.returncode:
        raise RuntimeError(f'{Path(str(args[0])).name} failed ({result.returncode}); see private work log')
    return result


def inspect(*args, log=None):
    return command(['java', '-Xmx2g', '-cp', f'{WORK / "classes"}:{WORK / "morphe.jar"}',
                    'ApkInspection', *args], log=log)


def prepare():
    WORK.mkdir(mode=0o700, exist_ok=True)
    REPORT.mkdir(exist_ok=True)
    originals = WORK / 'originals'
    originals.mkdir(exist_ok=True)
    inventory = json.loads((ROOT / 'docs/ru/beta-apk-inputs.json').read_text())
    app = next(a for a in inventory['applications'] if a['package'] == PACKAGE)
    for part in app['parts']:
        download(part['source_url'], originals / part['file'], part['sha256'])
    download(MORPHE_URL, WORK / 'morphe.jar', MORPHE_SHA)
    download(BUNDLE_URL, WORK / 'patches.mpp', BUNDLE_SHA)
    (WORK / 'classes').mkdir(exist_ok=True)
    command(['javac', '-cp', WORK / 'morphe.jar', '-d', WORK / 'classes', ROOT / 'scripts/java/ApkInspection.java'])
    verified = inspect('verify', *sorted(originals.glob('*.apk')), log=WORK / 'original-signatures.jsonl')
    signatures = [json.loads(line) for line in verified.stdout.splitlines() if line.startswith('{')]
    assert len(signatures) == len(app['parts']) and all(s['verified'] for s in signatures)
    assert len({tuple(s['certificates']) for s in signatures}) == 1, 'Split signers differ'
    password = WORK / 'password'
    if not password.exists():
        password.write_text(secrets.token_hex(24)); password.chmod(0o600)
    key = WORK / 'ephemeral.p12'
    if not key.exists():
        command(['keytool', '-genkeypair', '-keystore', key, '-storetype', 'PKCS12',
                 '-storepass:file', password, '-keypass:file', password, '-alias', 'ru-apps-beta',
                 '-keyalg', 'RSA', '-keysize', '3072', '-validity', '7', '-dname', 'CN=Ephemeral APK launch diagnosis'])
    resigned = WORK / 'resigned-splits'; resigned.mkdir(exist_ok=True)
    for part in sorted(originals.glob('*.apk')):
        inspect('sign', part, resigned / part.name, key, password, log=WORK / (part.stem + '-signature.json'))
    inspect('merge', originals, WORK / 'merged-unsigned.apk', 'false', log=WORK / 'merge.log')
    inspect('sign', WORK / 'merged-unsigned.apk', WORK / 'merged-signed.apk', key, password,
            log=WORK / 'merged-signature.json')
    patch_args = ['java', '-Xmx4g', '-jar', WORK / 'morphe.jar', 'patch', '--exclusive', '--unsigned',
                  '--validate', '--save-original', 'OFF', '-p', WORK / 'patches.mpp',
                  '-o', WORK / 'patched-unsigned.apk', '-r', WORK / 'patch-result.json', '-t', WORK / 'patch-work']
    for patch in PATCHES:
        patch_args += ['-e', patch]
    patch_args.append(WORK / 'merged-unsigned.apk')
    result = command(patch_args, log=WORK / 'patch.log', timeout=360)
    patched = json.loads((WORK / 'patch-result.json').read_text())
    assert patched['success'] and set(patched['appliedPatches']) == set(PATCHES) and not patched['failedPatches']
    assert 'ERROR:' not in result.stdout
    inspect('sign', WORK / 'patched-unsigned.apk', WORK / 'patched-signed.apk', key, password,
            log=WORK / 'patched-signature.json')
    metadata = {'package': PACKAGE, 'version_name': app['version_name'], 'version_code': app['version_code'],
                'source_commit': os.environ.get('GITHUB_SHA'), 'morphe_sha256': MORPHE_SHA,
                'bundle_sha256': BUNDLE_SHA, 'originals': [{k: p[k] for k in ['file', 'sha256', 'split']} for p in app['parts']],
                'original_signatures': signatures,
                'merged_input_sha256': sha(WORK / 'merged-unsigned.apk'),
                'merged_payload_sha256': payload_sha(WORK / 'merged-signed.apk'),
                'patched_payload_sha256': payload_sha(WORK / 'patched-signed.apk'),
                'signing': 'Ephemeral CI certificate, shared between resigned/merged/patched cases. No user key uploaded.',
                'selected_patches': PATCHES, 'forced_version': False}
    (REPORT / 'preparation.json').write_text(json.dumps(metadata, indent=2) + '\n')
    print(json.dumps({'prepared': PACKAGE, 'version': app['version_name'], 'bundle_sha256': BUNDLE_SHA}), flush=True)


def adb(*args, check=True, timeout=120):
    return command(['adb', *args], check=check, timeout=timeout)


def observe_adb(*args, timeout=120):
    """Keep a failed observation distinct from an absent app process."""
    try:
        result = adb(*args, check=False, timeout=timeout)
        return {'exit_code': result.returncode, 'timeout': False, 'output': result.stdout}
    except subprocess.TimeoutExpired as error:
        partial = error.stdout or ''
        if isinstance(partial, bytes):
            partial = partial.decode(errors='replace')
        return {'exit_code': 124, 'timeout': True, 'output': partial}


def observed_ok(result):
    return result['exit_code'] == 0 and not result['timeout']


def process_sample(result):
    text = result['output'].strip()
    present = observed_ok(result) and bool(re.fullmatch(r'[1-9]\d*(?:\s+[1-9]\d*)*', text))
    absent = result['exit_code'] == 1 and not result['timeout'] and not text
    return {'probe_succeeded': present or absent, 'process_present': present,
            'process_ids': sorted(int(pid) for pid in text.split()) if present else [],
            'exit_code': result['exit_code'], 'timeout': result['timeout']}


def launch_observation(result):
    status = re.search(r'^Status:\s*(ok|timeout)\s*$', result['output'], re.MULTILINE)
    app_error = re.search(r'^(?:Error type \d+\s*$|Error: (?:Activity|Intent|Permission Denial|Not allowed)\b)',
                          result['output'], re.MULTILINE)
    # A transport error or subprocess timeout is not evidence that the app's
    # launch failed. Only a recognized ActivityManager response is conclusive.
    complete = not result['timeout'] and bool((observed_ok(result) and status) or app_error)
    return {'launch_observation_complete': complete,
            'launch_succeeded': observed_ok(result) and bool(status and status.group(1) == 'ok')}


def crash_indicators(crash, events):
    package = re.escape(PACKAGE)
    named = bool(re.search(r'(?:Process:|>>>|Cmdline:)\s*' + package + r'(?=[:,\s]|$)', crash))
    tags = set()
    for line in events.splitlines():
        # These ActivityManager records start with [user, pid, process, ...].
        # A package mentioned only in another app's error message is not ours.
        match = re.search(r'\bam_(anr|crash|proc_died)\s*(?:\([^)]*\))?\s*:\s*'
                          r'\[\s*[^,]+,\s*[^,]+,\s*([^,\]]+)', line)
        if match:
            tag, process = match.group(1), match.group(2).strip()
            if process == PACKAGE or (tag != 'proc_died' and process.startswith(PACKAGE + ':')):
                tags.add(tag)
    return {'app_crash': named or 'crash' in tags, 'app_anr': 'anr' in tags,
            'app_process_died': 'proc_died' in tags}


def classify_attempt(check):
    """Process survival is a limited observation, never a functional pass."""
    if (not check['buffers_complete'] or not check['activity_probe_succeeded'] or not check['reset_succeeded']
            or not check['launch_observation_complete'] or not check['system_server_unchanged']
            or not check['samples'] or not all(s['probe_succeeded'] for s in check['samples'])):
        return 'measurement_incomplete'
    indicators = check['crash_indicators']
    if indicators['app_anr']:
        return 'anr'
    if indicators['app_crash']:
        return 'crash'
    if not check['launch_succeeded']:
        return 'launch_failed'
    if not all(s['process_present'] for s in check['samples']):
        return 'process_exited'
    if (indicators['app_process_died']
            or len({tuple(s['process_ids']) for s in check['samples']}) != 1):
        return 'process_restarted'
    return 'process_survived'


def require_emulator(serial, hardware):
    if not re.fullmatch(r'emulator-\d+', serial) or hardware not in {'ranchu', 'ranchu64', 'goldfish'}:
        raise ValueError('Refusing to uninstall applications outside an Android emulator')


def sanitize(text):
    text = re.sub(r'https?://\S+', '<url>', text)
    text = re.sub(r'[\w.+-]+@[\w.-]+\.[A-Za-z]{2,}', '<email>', text)
    text = re.sub(r'eyJ[A-Za-z0-9_-]+\.[A-Za-z0-9_-]+(?:\.[A-Za-z0-9_-]+)?', '<token>', text)
    return text[:24000]


def launch_case(name, files):
    adb('shell', 'am', 'force-stop', PACKAGE, check=False)
    adb('uninstall', PACKAGE, check=False)
    remaining = observe_adb('shell', 'pm', 'list', 'packages', PACKAGE)
    output = {'name': name, 'file_sha256': {Path(p).name: sha(Path(p)) for p in files}, 'checks': [],
              'functional_tested': False}
    if not observed_ok(remaining) or 'package:' + PACKAGE in [line.strip() for line in remaining['output'].splitlines()]:
        output['classification'] = 'measurement_incomplete'
        output['setup_error'] = 'fresh_installation_state_not_established'
        return output
    install = observe_adb('install-multiple' if len(files) > 1 else 'install', *files)
    output.update(install_exit_code=install['exit_code'], install_result=sanitize(install['output']))
    if not observed_ok(install) or 'Success' not in [line.strip() for line in install['output'].splitlines()]:
        output['classification'] = ('install_failed' if not install['timeout'] and
                                    re.search(r'INSTALL_FAILED_|Failure\s*\[', install['output'])
                                    else 'measurement_incomplete')
        return output
    resolved = observe_adb('shell', 'cmd', 'package', 'resolve-activity', '--brief', '-a', 'android.intent.action.MAIN',
                          '-c', 'android.intent.category.LAUNCHER', PACKAGE)
    if not observed_ok(resolved):
        output['classification'] = 'measurement_incomplete'
        output['setup_error'] = 'launcher_query_failed'
        return output
    activities = [line.strip() for line in resolved['output'].splitlines() if line.strip().startswith(PACKAGE + '/')]
    if not activities:
        output.update(classification='no_launcher', resolve_activity=sanitize(resolved['output']))
        return output
    component = activities[-1]
    output['component'] = component
    for attempt in range(2):
        server_before = process_sample(observe_adb('shell', 'pidof', 'system_server', timeout=20))
        cleared_crash = observe_adb('logcat', '-b', 'crash', '-c')
        cleared_events = observe_adb('logcat', '-b', 'events', '-c')
        started = observe_adb('shell', 'am', 'start', '-W', '-n', component)
        samples = []
        observation_started = time.monotonic()
        # The reported native SIGSEGV starts around 25 seconds after installation.
        # A 20-second check could falsely call that variant a surviving launch.
        for delay in (10, 20, 30):
            time.sleep(delay)
            pid = observe_adb('shell', 'pidof', PACKAGE, timeout=20)
            samples.append({'after_wait_seconds': delay,
                            'elapsed_observation_seconds': round(time.monotonic() - observation_started, 2),
                            **process_sample(pid)})
        crash = observe_adb('logcat', '-b', 'crash', '-d', '-v', 'brief', timeout=30)
        events = observe_adb('logcat', '-b', 'events', '-d', '-v', 'brief', timeout=30)
        activity = observe_adb('shell', 'dumpsys', 'activity', 'activities', timeout=45)
        server_after = process_sample(observe_adb('shell', 'pidof', 'system_server', timeout=20))
        resumed = [line.strip() for line in activity['output'].splitlines() if PACKAGE in line and ('ResumedActivity' in line or 'topResumedActivity' in line)]
        check = {'attempt': attempt + 1, 'launch_exit_code': started['exit_code'],
                 'launch_result': sanitize(started['output']), 'samples': samples,
                 **launch_observation(started),
                 'activity_probe_succeeded': observed_ok(activity),
                 'system_server_observations': [server_before, server_after],
                 'system_server_unchanged': (server_before['process_present'] and server_after['process_present']
                                             and len(server_before['process_ids']) == 1
                                             and server_before['process_ids'] == server_after['process_ids']),
                 'buffers_complete': all(observed_ok(result) for result in [cleared_crash, cleared_events, crash, events]),
                 'crash_indicators': crash_indicators(crash['output'], events['output']),
                 'resumed_activity': [sanitize(line) for line in resumed], 'crash_excerpt': sanitize(crash['output'])}
        check['reset_succeeded'] = observed_ok(observe_adb('shell', 'am', 'force-stop', PACKAGE))
        check['classification'] = classify_attempt(check)
        output['checks'].append(check)
    states = {check['classification'] for check in output['checks']}
    output['classification'] = next(state for state in [
        'measurement_incomplete', 'anr', 'crash', 'launch_failed', 'process_exited', 'process_restarted', 'process_survived'
    ] if state in states)
    return output


def run():
    preparation = json.loads((REPORT / 'preparation.json').read_text())
    environment = {key: adb('shell', 'getprop', key).stdout.strip() for key in [
        'ro.build.version.release', 'ro.build.version.sdk', 'ro.product.cpu.abilist', 'ro.dalvik.vm.native.bridge', 'ro.hardware']}
    require_emulator(adb('get-serialno').stdout.strip(), environment['ro.hardware'])
    cases = [('official_splits', sorted((WORK / 'originals').glob('*.apk'))),
             ('resigned_splits', sorted((WORK / 'resigned-splits').glob('*.apk'))),
             ('merged_unpatched', [WORK / 'merged-signed.apk']),
             ('beta2_patched', [WORK / 'patched-signed.apk'])]
    report = {'preparation': preparation, 'environment': environment, 'cases': [],
              'diagnostic_completion_is_not_runtime_success': True, 'functional_tested': False,
              'scope': 'Installation, first launch and repeat launch, each observed for at least 60 seconds in a clean emulator; no login, payment, VPN traffic or device-stability proof.'}
    for name, files in cases:
        print('LAUNCH', name, flush=True)
        result = launch_case(name, files);report['cases'].append(result)
        (REPORT / 'launches.json').write_text(json.dumps(report, indent=2) + '\n')
        print(json.dumps({'case': name, 'classification': result['classification']}), flush=True)
    states = {c['name']: c['classification'] for c in report['cases']}
    incomplete = any(state in {'measurement_incomplete', 'no_launcher'} for state in states.values())
    if incomplete:
        verdict = 'environment_or_measurement_incomplete; patched regression not isolated'
    elif states['official_splits'] != 'process_survived':
        verdict = 'original_did_not_survive; emulator/backend/environment limitation, patched regression not isolated'
    elif states['resigned_splits'] != 'process_survived':
        verdict = 'failure_starts_after_resigning_before_merging_or_patching'
    elif states['merged_unpatched'] != 'process_survived':
        verdict = 'failure_starts_after_split_merge_before_patching'
    elif states['beta2_patched'] != 'process_survived':
        verdict = 'failure_starts_after_beta2_patches'
    else:
        verdict = 'all_four_variants_survived_emulator_launch; user_device_failure_not_reproduced'
    report['verdict'] = verdict
    (REPORT / 'launches.json').write_text(json.dumps(report, indent=2) + '\n')
    print('DIAGNOSIS', verdict, flush=True)
    # A conclusively observed crash completes this diagnostic job. A broken
    # measurement does not. Neither exit status certifies functional readiness.
    return 1 if incomplete else 0


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('stage', choices=['prepare', 'run'])
    arguments = parser.parse_args()
    raise SystemExit(prepare() if arguments.stage == 'prepare' else run())
