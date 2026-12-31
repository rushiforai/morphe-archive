"""What port-instagram.py and release.py share: building the bundle and patching an APK on this PC."""
import json
import os
import re
import shutil
import subprocess
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
TOOLS = Path(os.environ.get('VETRA_TOOLS', 'D:/Projects/Android'))
MORPHE = Path(os.environ.get('MORPHE_JAR', TOOLS / 'morphe-desktop.jar'))
KEYSTORE = Path(os.environ.get('VETRA_KEYSTORE', Path.home() / '.vetra-signing/morphe.keystore'))
CONSTANTS = ROOT / 'patches/src/main/kotlin/app/crimera/patches/instagram/utils/Constants.kt'
CHECKS = [':extensions:instagram:test', ':patches:checkStringResources', ':patches:checkExtensionDescriptors',
          ':patches:test']


def fail(text):
    sys.exit(f'STOP: {text}')


def read(path):
    with open(path, encoding='utf8', errors='replace', newline='') as file:
        return file.read()


def write(path, text):
    with open(path, 'w', encoding='utf8', newline='') as file:
        file.write(text)


def git(*args):
    return subprocess.run(['git', *args], cwd=ROOT, check=True, capture_output=True, encoding='utf8').stdout.strip()


def version():
    return re.search(r'(?m)^version\s*=\s*(\S+)', read(ROOT / 'gradle.properties'))[1]


def instagram():
    """The Instagram version and version code the patches are written for."""
    text = read(CONSTANTS)
    return re.search(r'version = "([\d.]+)"', text)[1], re.search(r'ARM64_V8A to (\d+)', text)[1]


def gradle(log, *tasks):
    env = dict(os.environ, GITHUB_ACTOR='K1at3s')
    env.setdefault('ANDROID_HOME', str(TOOLS / 'sdk'))
    env.setdefault('GRADLE_USER_HOME', str(TOOLS / 'gradle'))
    env['GITHUB_TOKEN'] = subprocess.run(['gh', 'auth', 'token'], capture_output=True, encoding='utf8').stdout.strip()
    script = str(ROOT / ('gradlew.bat' if os.name == 'nt' else 'gradlew'))
    with open(log, 'w', encoding='utf8') as out:
        code = subprocess.run([script, *tasks, '--console=plain'], cwd=ROOT, env=env, stdout=out,
                              stderr=subprocess.STDOUT).returncode
    if code:
        lines = [l for l in read(log).splitlines() if re.search(r'error:|^e: |FAILED|went wrong', l)]
        fail('the build failed, see ' + str(log) + '\n' + '\n'.join(lines[:20]))
    return ROOT / f'patches/build/libs/patches-{version()}.mpp'


def patch(bundle, apk, out, *extra):
    """Patches apk and returns the names that applied and {name: first line of the error} for those that didn't."""
    for path in (MORPHE, KEYSTORE):
        if not path.exists():
            fail(f'{path} is missing')
    out.mkdir(parents=True, exist_ok=True)
    result = out / 'result.json'
    result.unlink(missing_ok=True)
    with open(out / 'patch.log', 'w', encoding='utf8') as log:
        subprocess.run([shutil.which('java') or 'java', '-jar', str(MORPHE), 'patch', '--keystore', str(KEYSTORE),
                        '-p', str(bundle), '-o', str(out / 'patched.apk'), '-r', str(result), '-t', str(out / 'tmp'),
                        '-e', 'Clone', *extra, str(apk)], cwd=out, stdout=log, stderr=subprocess.STDOUT)
    if not result.exists():
        fail(f'patching ended without a result, see {out / "patch.log"}')
    report = json.loads(read(result))
    failed = {p['name']: (p.get('error') or '').strip().split('\n')[0] for p in report['failedPatches']}
    return report['appliedPatches'], failed
