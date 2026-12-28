"""Check the executable DEX definitions and native files of a cleaned Balatro APK."""
import argparse
from pathlib import Path
import re
import subprocess
from tempfile import TemporaryDirectory
from zipfile import ZipFile


def require(condition, message):
    if not condition:
        raise ValueError(message)


def verify(apk, variant, offline):
    prefixes = ('np/dcc/', 'com/android/support/', 'androidx/loader/app/services/')
    bodies = {}
    injected = 0
    with ZipFile(apk) as archive, TemporaryDirectory() as temp:
        names = archive.namelist()
        libs = {f'lib/arm64-v8a/lib{name}.so' for name in ('love', 'mpg123', 'openal')}
        require({n for n in names if n.endswith('.so')} == libs, 'Unexpected native libraries')
        require('assets/AVConfig.json' not in names, 'APKVision asset remains')
        for name in names:
            if not re.fullmatch(r'classes[0-9]*\.dex', name):
                continue
            dex = archive.extract(name, temp)
            out = Path(temp) / (name + '-smali')
            subprocess.run(['baksmali', 'disassemble', dex, '-o', out], check=True)
            for path in out.rglob('*.smali'):
                key = path.relative_to(out).as_posix()
                code = path.read_text()
                require('La1/b2/c3;->d4(' not in code, f'String lookup remains in {key}')
                require('Lnp/dcc/protect/EntryPoint;->stub(' not in code, f'Loader call remains in {key}')
                if key.startswith(prefixes):
                    injected += 1
                    require(not re.search(r'^\.(method|field) ', code, re.M), f'Injected members in {key}')
                if key.endswith(('/PlatformActivity.smali', '/Event.smali', '/UnityPIayerNativeActivity.smali')):
                    require(key not in bodies, f'Duplicate class {key}')
                    bodies[key] = code

    activity = bodies['org/love2d/android/PlatformActivity.smali']
    if variant == 'apkvision':
        require(injected == 71, 'Unexpected APKVision class count')
        require('native onCreate(' not in activity, 'Native startup remains')
        require('PlatformActivity$c2020060320;->onCreate(' in activity, 'Missing activity startup')
    else:
        require(injected == 0, 'Unexpected APKVision classes')
        for key, method in [('org/libsdl/app/services/Event.smali', 'runOn'),
                            ('com/android/unityengine/UnityPIayerNativeActivity.smali', 'Init')]:
            code = bodies[key].split(' ' + method + '(', 1)[1]
            first = next(line.strip() for line in code.splitlines()[1:]
                         if line.strip() and not line.strip().startswith(('.', '#', ':')))
            require(first == 'return-void', f'{method} still active')
    if offline:
        permissions = subprocess.check_output(['aapt', 'dump', 'permissions', apk], text=True)
        require('android.permission.INTERNET' not in permissions, 'Internet permission remains')


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('variant', choices=['apkvision', 'an1'])
    parser.add_argument('apk', type=Path)
    parser.add_argument('--offline', action='store_true', help='Also verify that Offline sandbox removed INTERNET')
    args = parser.parse_args()
    verify(args.apk, args.variant, args.offline)
    print(f'{args.apk} passed the {args.variant} cleanup checks')
