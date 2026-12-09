#!/usr/bin/env python3
"""Build the Morphe bundle with the public Desktop JAR; no GitHub Packages login needed."""
import argparse
from datetime import datetime, timezone
import hashlib
import json
from pathlib import Path
import os
import shutil
import subprocess
import urllib.request
import zipfile
from build_apk import ROOT, android_tools, run

DESKTOP_URL = 'https://github.com/MorpheApp/morphe-desktop/releases/download/v2.6.3/morphe-desktop-2.6.3-all.jar'
DESKTOP_SHA = '21f8c7a3f92a809d1d0f1927e6cd132eb3c0b5cc044341f55a3892ae90254628'


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--out', required=True, type=Path)
    parser.add_argument('--desktop-jar', type=Path)
    parser.add_argument('--java', default=os.environ.get('JAVA_HOME', '') + '/bin/java' if os.environ.get('JAVA_HOME') else shutil.which('java'))
    parser.add_argument('--kotlin-lib-dir', type=Path)
    parser.add_argument('--version', default='0.2.0-beta.5')
    parser.add_argument('--repository', default='nityanantan23/belanje-morphe-patches')
    args = parser.parse_args()
    manifest_path=ROOT/'patches/src/main/resources/belanje/nity-ui.manifest.json'
    ui_manifest=json.loads(manifest_path.read_text())
    for source,key in [(ROOT/'ui/nity-mods.js','uiSha256'),(manifest_path.parent/'nity-ui.delta.gz','deltaSha256')]:
        if hashlib.sha256(source.read_bytes()).hexdigest()!=ui_manifest[key]:
            raise SystemExit('UI source or delta changed. Regenerate using scripts/prepare_ui_delta.py and the original APK.')
    build = ROOT / '.local/mpp-build'
    build.mkdir(parents=True, exist_ok=True)
    log = build / 'build.log'
    log.write_text('')
    desktop = args.desktop_jar
    if desktop is None:
        desktop = ROOT / '.local/tools/morphe-desktop-2.6.3-all.jar'
        if not desktop.exists():
            desktop.parent.mkdir(parents=True, exist_ok=True)
            print('Downloading official Morphe Desktop 2.6.3', flush=True)
            urllib.request.urlretrieve(DESKTOP_URL, desktop)
    desktop = desktop.resolve()
    if hashlib.sha256(desktop.read_bytes()).hexdigest() != DESKTOP_SHA:
        raise SystemExit('Unexpected Desktop JAR checksum; use the official v2.6.3 download.')
    compiler = args.kotlin_lib_dir
    if compiler is None:
        matches = list((Path.home() / '.gradle/wrapper/dists/gradle-9.9.3-bin').glob('*/gradle-9.9.3/lib'))
        if not matches:
            run(['sh', ROOT / 'gradlew', '--version'], log)
            matches = list((Path.home() / '.gradle/wrapper/dists/gradle-9.9.3-bin').glob('*/gradle-9.9.3/lib'))
        if not matches:
            raise SystemExit('Use --kotlin-lib-dir to specify the Gradle 9.9.3 lib directory.')
        compiler = matches[0]
    tools, android_jar = android_tools()
    patch_classes = build / 'patch-classes'
    helper_classes = build / 'helper-classes'
    for folder in [patch_classes, helper_classes]:
        if folder.exists():
            shutil.rmtree(folder)
        folder.mkdir()
    spec = json.loads((ROOT / 'scripts/patch-spec.json').read_text())
    values = {key: str(spec[key]) for key in ['bundleSha256', 'originalHex', 'insertHex', 'codeOffset', 'insertOffset', 'headerOffset']}
    values['branches'] = ','.join(f"{b['offset']}:{b['width']}:{b['target']}" for b in spec['branches'])
    values['exceptionHandlers'] = ','.join(f"{h['start']}:{h['end']}:{h['target']}" for h in spec['exceptionHandlers'])
    properties = ''.join(key + '=' + value + '\n' for key, value in values.items())
    kotlin = ROOT / 'patches/src/main/kotlin/app/belanje/patches/ReminderQrPatch.kt'
    java = ROOT / 'extensions/extension/src/main/java/app/belanje/qr/ReminderQr.java'
    run([args.java, '--enable-native-access=ALL-UNNAMED', '-cp', str(compiler / '*'),
         'org.jetbrains.kotlin.cli.jvm.K2JVMCompiler', '-no-stdlib', '-no-reflect',
         '-jvm-target', '17', '-classpath', desktop, '-d', patch_classes, *sorted(kotlin.parent.glob('*.kt'))], log)
    run(['javac', '-source', '8', '-target', '8', '-encoding', 'UTF-8', '-classpath', android_jar,
         '-d', helper_classes, java], log)
    helper_jar = build / 'helper.jar'
    patch_jar = build / 'patches.jar'
    run(['jar', 'cf', helper_jar, '-C', helper_classes, '.'], log)
    run(['jar', 'cf', patch_jar, '-C', patch_classes, '.'], log)
    helper_dex = build / 'helper-dex.zip'
    patch_dex = build / 'patches-dex.zip'
    run([tools / 'd8', '--min-api', '24', '--lib', android_jar, '--output', helper_dex, helper_jar], log)
    run([tools / 'd8', '--min-api', '26', '--lib', android_jar, '--classpath', desktop,
         '--output', patch_dex, patch_jar], log)
    output = args.out.resolve()
    output.parent.mkdir(parents=True, exist_ok=True)
    manifest = (f'Manifest-Version: 1.0\r\nName: Nity Mods\r\nVersion: {args.version}\r\n'
                'Description: Integrated Nity Mods UI, saved QR and local feature flags\r\n'
                f'Source: https://github.com/{args.repository}\r\n'
                'Author: nityanantan23\r\nLicense: GPLv3\r\nPatcher-Version: 2.8.2\r\n\r\n')
    with zipfile.ZipFile(output, 'w', zipfile.ZIP_DEFLATED) as out:
        out.writestr('META-INF/MANIFEST.MF', manifest)
        for item in patch_classes.rglob('*'):
            if item.is_file():
                out.write(item, item.relative_to(patch_classes).as_posix())
        out.writestr('belanje/patch-spec.properties', properties)
        out.write(ROOT / 'patches/src/main/resources/belanje/nity-ui.delta.gz', 'belanje/nity-ui.delta.gz')
        with zipfile.ZipFile(helper_dex) as z:
            out.writestr('extensions/extension.mpe', z.read('classes.dex'))
        with zipfile.ZipFile(patch_dex) as z:
            for name in z.namelist():
                out.writestr(name, z.read(name))
    run([args.java, '-jar', desktop, 'list-patches', '--patches', output], log)
    # Reuse the upstream template's metadata generator rather than hand-maintaining the schema.
    gson = ROOT / '.local/tools/gson-2.15.0.jar'
    gson.parent.mkdir(parents=True, exist_ok=True)
    if not gson.exists():
        urllib.request.urlretrieve('https://repo.maven.apache.org/maven2/com/google/code/gson/gson/2.15.0/gson-2.15.0.jar', gson)
    if hashlib.sha256(gson.read_bytes()).hexdigest() != '96d3dd843dc2911de01cdabcd50064cb9e860353102a0a78c96fd833d396fc7d':
        raise SystemExit('Unexpected Gson checksum.')
    generator = build / 'metadata-classes'
    if generator.exists():
        shutil.rmtree(generator)
    generator.mkdir()
    classpath = os.pathsep.join([str(desktop), str(gson)])
    run([args.java, '--enable-native-access=ALL-UNNAMED', '-cp', str(compiler / '*'),
         'org.jetbrains.kotlin.cli.jvm.K2JVMCompiler', '-no-stdlib', '-no-reflect',
         '-jvm-target', '17', '-classpath', classpath, '-d', generator,
         ROOT / 'patches/src/main/kotlin/util/PatchListGenerator.kt'], log)
    run([args.java, '-cp', os.pathsep.join([str(generator), classpath]),
         'util.PatchListGeneratorKt', output], log, cwd=ROOT / 'patches')
    metadata = {
        'created_at': datetime.now(timezone.utc).isoformat().replace('+00:00', 'Z'),
        'description': 'Nity Mods: integrated QR controls, saved QR menus and local premium feature flags. Experimental; phone testing pending.',
        'download_url': f'https://github.com/{args.repository}/releases/download/v{args.version}/{output.name}',
        'signature_download_url': '',
        'version': args.version,
    }
    (ROOT / 'patches-bundle.json').write_text(json.dumps(metadata, indent=2) + '\n')
    print(f'Built: {output}\nSHA256: {hashlib.sha256(output.read_bytes()).hexdigest()}\nLog: {log}')


if __name__ == '__main__':
    main()
