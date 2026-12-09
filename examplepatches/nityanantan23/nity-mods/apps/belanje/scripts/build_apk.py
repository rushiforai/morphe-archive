#!/usr/bin/env python3
"""Reproducible, hash-guarded local APK build for the supplied Belanje 5.7.0 APK."""
import argparse
import hashlib
import json
import os
from pathlib import Path
import shutil
import struct
import subprocess
import zipfile

ROOT = Path(__file__).resolve().parents[1]
SPEC = json.loads((ROOT / 'scripts/patch-spec.json').read_text())
HOOK = 'Lapp/belanje/qr/ReminderQr;'


def sha256(data):
    return hashlib.sha256(data).hexdigest()


def disable_ota_manifest(data):
    """Change just the existing Expo enabled boolean in compiled Android XML."""
    result = bytearray(data)
    strings = None
    changed = 0
    position = struct.unpack_from('<H', result, 2)[0]
    while position < len(result):
        kind, header_size, size = struct.unpack_from('<HHI', result, position)
        if size < 8 or position + size > len(result):
            raise ValueError('Invalid compiled manifest chunk.')
        if kind == 1:
            count, _, flags, start = struct.unpack_from('<IIII', result, position + 8)
            strings = []
            def length8(at):
                value = result[at]
                return (((value & 127) << 8) | result[at + 1], at + 2) if value & 128 else (value, at + 1)
            def length16(at):
                value = struct.unpack_from('<H', result, at)[0]
                return (((value & 32767) << 16) | struct.unpack_from('<H', result, at + 2)[0], at + 4) if value & 32768 else (value, at + 2)
            for index in range(count):
                relative = struct.unpack_from('<I', result, position + header_size + index * 4)[0]
                at = position + start + relative
                if flags & 256:
                    _, at = length8(at)
                    length, at = length8(at)
                    strings.append(bytes(result[at:at + length]).decode('utf-8'))
                else:
                    length, at = length16(at)
                    strings.append(bytes(result[at:at + length * 2]).decode('utf-16le'))
        elif kind == 0x102 and strings is not None:
            tag = strings[struct.unpack_from('<I', result, position + 20)[0]]
            attr_start, attr_size, attr_count = struct.unpack_from('<HHH', result, position + 24)
            attrs = {}
            for index in range(attr_count):
                at = position + 16 + attr_start + index * attr_size
                name = strings[struct.unpack_from('<I', result, at + 4)[0]]
                value_type = result[at + 15]
                value = struct.unpack_from('<I', result, at + 16)[0]
                attrs[name] = (at, strings[value] if value_type == 3 else value)
            if tag == 'meta-data' and attrs.get('name', (None, None))[1] == 'expo.modules.updates.ENABLED':
                at = attrs['value'][0]
                if result[at + 15] != 0x12:
                    raise ValueError('Expected Expo updates boolean attribute.')
                struct.pack_into('<I', result, at + 8, 0xffffffff)
                struct.pack_into('<I', result, at + 16, 0)
                changed += 1
        position += size
    if changed != 1:
        raise ValueError('Expected exactly one Expo updates enabled setting.')
    return bytes(result)


def patch_bundle(data):
    if sha256(data) != SPEC['bundleSha256']:
        raise ValueError('Unsupported app bundle. Use the exact original Belanje 5.7.0 APK.')
    if struct.unpack_from('<I', data, 8)[0] != 96:
        raise ValueError('Expected Hermes bytecode version 96.')
    original = bytes.fromhex(SPEC['originalHex'])
    start = SPEC['codeOffset']
    if data[start:start + len(original)] != original:
        raise ValueError('Payment reminder bytecode fingerprint did not match.')
    insert = bytes.fromhex(SPEC['insertHex'])
    split = SPEC['insertOffset']
    code = bytearray(original[:split] + insert + original[split:])
    def relocated(pos):
        return pos + (len(insert) if pos >= split else 0)
    for branch in SPEC['branches']:
        pos = relocated(branch['offset'])
        delta = relocated(branch['target']) - pos
        size = branch['width']
        code[pos + 1:pos + 1 + size] = delta.to_bytes(size, 'little', signed=True)
    result = bytearray(data[:-20])
    result.extend(bytes(-len(result) % 4))
    new_offset = len(result)
    result.extend(code)
    result.extend(bytes(-len(result) % 4))
    info_offset = len(result)
    result.extend(struct.pack('<I', len(SPEC['exceptionHandlers'])))
    for handler in SPEC['exceptionHandlers']:
        result.extend(struct.pack('<III', *(relocated(handler[k]) for k in ['start', 'end', 'target'])))
    header = SPEC['headerOffset']
    first, second, third = struct.unpack_from('<III', result, header)
    if first & 0x1ffffff != start or second & 0x7fff != len(original):
        raise ValueError('Unexpected function header.')
    if new_offset >= 1 << 25 or info_offset >= 1 << 25:
        raise ValueError('Relocated bytecode exceeds Hermes small-header limits.')
    struct.pack_into('<III', result, header,
                     (first & ~0x1ffffff) | new_offset,
                     (second & ~0x7fff) | len(code),
                     (third & ~0x1ffffff) | info_offset)
    struct.pack_into('<I', result, 32, len(result) + 20)
    result.extend(hashlib.sha1(result).digest())
    return bytes(result)


def patch_smali(decoded):
    shares = list(decoded.glob('smali*/com/facebook/react/modules/share/ShareModule.smali'))
    if len(shares) != 1:
        raise ValueError('Expected exactly one React Native ShareModule.')
    path = shares[0]
    text = path.read_text()
    signature = '.method public share(Lcom/facebook/react/bridge/ReadableMap;Ljava/lang/String;Lcom/facebook/react/bridge/Promise;)V\n    .locals 4'
    if text.count(signature) != 1:
        raise ValueError('Unexpected ShareModule.share implementation.')
    text = text.replace(signature, signature + '\n\n' + f'''    invoke-static {{p0, p1, p3}}, {HOOK}->intercept(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Z
    move-result v0
    if-eqz v0, :belanje_qr_original
    return-void
    :belanje_qr_original
''', 1)
    path.write_text(text)
    activities = list(decoded.glob('smali*/com/aizztech/belanje/MainActivity.smali'))
    if len(activities) != 1:
        raise ValueError('MainActivity was not found.')
    path = activities[0]
    text = path.read_text()
    if 'onActivityResult(IILandroid/content/Intent;)V' in text:
        raise ValueError('Unexpected existing MainActivity result handler.')
    import re
    parent = re.search(r'^\.super (\S+)', text, re.M).group(1)
    path.write_text(text + f'''
.method public onActivityResult(IILandroid/content/Intent;)V
    .locals 1
    invoke-static {{p0, p1, p2, p3}}, {HOOK}->onActivityResult(Landroid/app/Activity;IILandroid/content/Intent;)Z
    move-result v0
    if-eqz v0, :belanje_qr_result_original
    return-void
    :belanje_qr_result_original
    invoke-super {{p0, p1, p2, p3}}, {parent}->onActivityResult(IILandroid/content/Intent;)V
    return-void
.end method
''')


def run(args, log, cwd=None):
    print('Running', Path(str(args[0])).name, flush=True)
    with log.open('a') as out:
        completed = subprocess.run([str(a) for a in args], stdout=out, stderr=subprocess.STDOUT, cwd=cwd)
    if completed.returncode:
        raise RuntimeError(f'{args[0]} failed. See {log}')


def android_tools():
    candidates = [os.environ.get('ANDROID_HOME'), os.environ.get('ANDROID_SDK_ROOT'),
                  str(Path.home() / 'Library/Android/sdk'), str(Path.home() / 'Android/Sdk')]
    for candidate in candidates:
        if not candidate:
            continue
        sdk = Path(candidate)
        builds = sorted((sdk / 'build-tools').glob('*'), reverse=True)
        platforms = sorted((sdk / 'platforms').glob('android-*/android.jar'), reverse=True)
        for build in builds:
            if (build / 'd8').exists() and (build / 'apksigner').exists() and platforms:
                return build, platforms[0]
    raise RuntimeError('Install Android SDK build-tools and a platform; set ANDROID_HOME.')


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('apk', type=Path)
    parser.add_argument('--out', required=True, type=Path)
    parser.add_argument('--allow-base-only', action='store_true', help='Developer build only: the supplied base APK requires missing split APKs.')
    args = parser.parse_args()
    apk = args.apk.resolve()
    output = args.out.resolve()
    if sha256(apk.read_bytes()) != SPEC['apkSha256']:
        raise SystemExit('APK hash does not match the supplied original Belanje 5.7.0 APK. Nothing was changed.')
    if not args.allow_base_only:
        raise SystemExit('This input is a split-install base APK. Supply the full APK set to Morphe. For a developer-only base build, add --allow-base-only.')
    if output == apk:
        raise SystemExit('Output must be a different file from the original APK.')
    build_tools, android_jar = android_tools()
    for tool in ['apktool', 'javac', 'jar', 'keytool']:
        if not shutil.which(tool):
            raise SystemExit(f'Missing required tool: {tool}')
    build = ROOT / '.local/build'
    if build.exists():
        shutil.rmtree(build)
    build.mkdir(parents=True)
    log = build / 'build.log'
    decoded = build / 'decoded'
    run(['apktool', 'd', '-r', '-f', apk, '-o', decoded], log)
    patch_smali(decoded)
    manifest = decoded / 'AndroidManifest.xml'
    manifest.write_bytes(disable_ota_manifest(manifest.read_bytes()))
    bundle = decoded / 'assets/index.android.bundle'
    bundle.write_bytes(patch_bundle(bundle.read_bytes()))
    classes = build / 'classes'
    classes.mkdir()
    source = ROOT / 'extensions/extension/src/main/java/app/belanje/qr/ReminderQr.java'
    run(['javac', '-source', '8', '-target', '8', '-encoding', 'UTF-8', '-classpath', android_jar,
         '-d', classes, source], log)
    helper_jar = build / 'reminder-qr.jar'
    run(['jar', 'cf', helper_jar, '-C', classes, '.'], log)
    helper_dex = build / 'reminder-qr-dex.zip'
    run([build_tools / 'd8', '--min-api', '24', '--lib', android_jar,
         '--output', helper_dex, helper_jar], log)
    rebuilt = build / 'rebuilt.apk'
    run(['apktool', 'b', decoded, '-o', rebuilt], log)
    unsigned = build / 'unsigned.apk'
    with zipfile.ZipFile(rebuilt) as original, zipfile.ZipFile(unsigned, 'w', zipfile.ZIP_DEFLATED) as target:
        names = original.namelist()
        import re
        dex_ids = [int(m.group(1) or '1') for n in names if (m := re.fullmatch(r'classes(\d*)\.dex', n))]
        dex_name = f'classes{max(dex_ids) + 1}.dex'
        for info in original.infolist():
            if info.filename.startswith('META-INF/'):
                continue
            target.writestr(info, original.read(info.filename))
        with zipfile.ZipFile(helper_dex) as helper:
            target.writestr(dex_name, helper.read('classes.dex'))
    aligned = build / 'aligned.apk'
    run([build_tools / 'zipalign', '-f', '-P', '16', '4', unsigned, aligned], log)
    key = ROOT / '.local/signing.jks'
    if not key.exists():
        run(['keytool', '-genkeypair', '-keystore', key, '-storepass', 'belanje-local',
             '-keypass', 'belanje-local', '-alias', 'belanje-qr', '-keyalg', 'RSA', '-keysize', '3072',
             '-validity', '10000', '-dname', 'CN=Belanje QR Local Patch'], log)
    output.parent.mkdir(parents=True, exist_ok=True)
    run([build_tools / 'apksigner', 'sign', '--ks', key, '--ks-key-alias', 'belanje-qr',
         '--ks-pass', 'pass:belanje-local', '--key-pass', 'pass:belanje-local', '--out', output, aligned], log)
    run([build_tools / 'apksigner', 'verify', '--verbose', output], log)
    print(f'Built: {output}\nSHA256: {sha256(output.read_bytes())}\nLog: {log}')


if __name__ == '__main__':
    main()
