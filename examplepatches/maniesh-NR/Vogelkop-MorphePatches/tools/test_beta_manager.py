#!/usr/bin/env python3
"""Run the exact Manager 2.12.0 host against a caller-supplied Beta 105 APKM.
No private APKs are downloaded or committed. Requires Python 3.11+ and Java 25.
"""
import argparse
import hashlib
import json
import pathlib
import subprocess
import tempfile
import zipfile
import lzma

APKM_SHA = '139b3e522e76c5a78b7e125fa1206523bd2fbd8ad17100c799b08ed6dfb6bbb4'
HOST_SHA = '1b4f5abfb4e624478cbd536b7644f2be36090cf5e39c00455e7de490ff7d619c'
ENGINE = 'lib/armeabi-v7a/libopera.so'
ENGINE_SHA = 'bfb962542bf43bf234ccef1bc901712d3f26918a55dea26c75797656f9d189ff'


def digest(path):
    with open(path, 'rb') as f:
        return hashlib.file_digest(f, 'sha256').hexdigest()


def engine_digest(apk):
    with zipfile.ZipFile(apk) as z:
        with z.open(ENGINE) as f:
            return hashlib.file_digest(f, 'sha256').hexdigest()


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
    p.add_argument('patches', nargs='+')
    args = p.parse_args()
    if digest(args.apkm) != APKM_SHA:
        raise RuntimeError('Unexpected stock Beta APKM SHA-256')
    with tempfile.TemporaryDirectory(prefix='beta-manager-') as tmp:
        d = pathlib.Path(tmp)
        host = d / 'host.jar'
        with zipfile.ZipFile(args.manager) as z:
            host.write_bytes(lzma.decompress(z.read('assets/jvm/patcher-host.jar.xz')))
        if digest(host) != HOST_SHA:
            raise RuntimeError('Unexpected Manager 2.12.0 host SHA-256')
        for name in ('temp', 'workspace'):
            (d / name).mkdir()
        req = dict(packageName='com.opera.browser.beta', inputFile=str(args.apkm.resolve()), outputFile=str(d/'patched.apk'), mergedApkFile=str(d/'merged.apk'), temporaryDir=str(d/'temp'), workspaceDir=str(d/'workspace'), bundles=[dict(uid=1, patchesFile=str(args.bundle.resolve()), patches=args.patches, options={})], stripUnusedNativeLibs=args.strip, device=dict(supportedAbis=['arm64-v8a','armeabi-v7a'], localeTags=['en-US'], densityDpi=480))
        (d/'request.json').write_text(json.dumps(req))
        (d/'commands').write_text(json.dumps(dict(type='run',requestFile=str(d/'request.json'))) + '\n')
        # Frameworks are packaged in the APK, not in the extracted host JAR.
        subprocess.run(['java','-Xmx2g','-cp',str(host)+':'+str(args.manager.resolve()),'app.morphe.manager.patcher.host.HostMainKt',str(d/'commands'),str(d/'events')], check=True, timeout=360)
        events = [json.loads(line) for line in (d/'events').read_text().splitlines()]
        expected = engine_digest(d/'merged.apk')
        if expected != ENGINE_SHA:
            raise RuntimeError('Merged APK engine does not match the pinned stock engine')
        check_host(events, d/'patched.apk', expected)
        print('PASS: exact Manager host completed, ZIP valid, ARMv7 engine unchanged:', expected)


if __name__ == '__main__':
    main()
