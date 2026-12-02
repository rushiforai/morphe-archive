"""Verify Browser (Android TV) stock split bundle against real Morphe output."""
import argparse
import io
import os
from pathlib import Path
import re
import subprocess
import tempfile
import zipfile


def run(*args):
    result = subprocess.run(list(map(str, args)), text=True, encoding='utf-8',
                            stdout=subprocess.PIPE, stderr=subprocess.STDOUT)
    if result.returncode:
        raise RuntimeError(result.stdout)
    return result.stdout


def manifest_nodes(tree):
    """Read aapt2's element/attribute dump without merging sibling attributes."""
    nodes = []
    for line in tree.splitlines():
        element = re.match(r'\s*E: ([^ ]+)', line)
        if element:
            nodes.append({'tag': element[1]})
        elif nodes:
            attr = re.search(r':(name|value|enabled)\(0x[0-9a-f]+\)=(.*)', line)
            if attr:
                nodes[-1][attr[1]] = attr[2].split(' (Raw:')[0].strip('"')
    return nodes


def verify(args):
    root = Path(__file__).resolve().parents[1]
    groups = set(args.groups.split(','))
    assert groups and groups <= {'premium', 'ads', 'tracking'}
    with zipfile.ZipFile(args.stock) as bundle, zipfile.ZipFile(args.output) as output:
        assert len(output.namelist()) == len(set(output.namelist())), 'Duplicate ZIP entries'
        apks = []
        for name in bundle.namelist():
            if name.endswith('.apk'):
                apks.append(zipfile.ZipFile(io.BytesIO(bundle.read(name))))
        bases = [apk for apk in apks if 'classes.dex' in apk.namelist()]
        assert len(bases) == 1, 'Ambiguous base APK'
        base = bases[0]
        dex = {n for n in base.namelist() if re.fullmatch(r'classes\d*\.dex', n)}
        assert dex == {n for n in output.namelist() if re.fullmatch(r'classes\d*\.dex', n)}
        payloads = 0
        for apk in apks:
            for name in apk.namelist():
                if name.startswith(('assets/', 'lib/')) and not name.endswith('/'):
                    assert apk.read(name) == output.read(name), 'Unrelated payload changed: ' + name
                    payloads += 1
        with tempfile.TemporaryDirectory(prefix='tvbrowser-check-') as directory:
            work = Path(directory)
            stock = work / 'stock.apk'
            # The selected base is the only split with DEX.
            stock.write_bytes(next(bundle.read(n) for n in bundle.namelist()
                                  if n.endswith('.apk') and 'classes.dex' in zipfile.ZipFile(io.BytesIO(bundle.read(n))).namelist()))
            javac = args.java.with_name('javac.exe' if args.java.suffix == '.exe' else 'javac')
            sources = [root / 'tools/DexInventory.java'] + [root / 'tests' / name for name in
                       ('RemoteAtvDexCheck.java', 'RevolutionDexCheck.java', 'TvBrowserDexCheck.java')]
            run(javac, '-cp', args.dexlib_jar, '-d', work, *sources)
            print(run(args.java, '-Xmx2g', '-cp', str(work) + os.pathsep + str(args.dexlib_jar),
                      'TvBrowserDexCheck', stock, args.output,
                      root / 'patches/src/main/resources/tvbrowser-methods.txt', args.groups).strip())
        for apk in apks:
            apk.close()
    badging = run(args.aapt2, 'dump', 'badging', args.output)
    assert "package: name='com.internet.tvbrowser'" in badging and "versionName='2.18.3'" in badging
    assert "versionCode='523'" in badging and 'leanback' in badging
    nodes = manifest_nodes(run(args.aapt2, 'dump', 'xmltree', args.output, '--file', 'AndroidManifest.xml'))
    by_name = {n['name']: n for n in nodes if 'name' in n}
    for name in ('com.common.services.RemoteServerService', 'com.common.components.downloads.DownloaderService',
                 'com.common.components.downloads.DownloadsBroadcastReceiver', 'androidx.core.content.FileProvider'):
        assert name in by_name and by_name[name].get('enabled') != 'false', 'Core component disabled: ' + name
    if 'tracking' in groups:
        flags = {'firebase_analytics_collection_deactivated': 'true',
                 'firebase_analytics_collection_enabled': 'false',
                 'google_analytics_adid_collection_enabled': 'false',
                 'firebase_crashlytics_collection_enabled': 'false',
                 'firebase_performance_collection_deactivated': 'true',
                 'firebase_data_collection_default_enabled': 'false'}
        for name, value in flags.items():
            assert by_name[name]['value'] == value, 'Telemetry flag wrong: ' + name
        components = ('com.google.android.gms.measurement.AppMeasurementReceiver',
                      'com.google.android.gms.measurement.AppMeasurementService',
                      'com.google.android.gms.measurement.AppMeasurementJobService',
                      'com.google.firebase.sessions.SessionLifecycleService',
                      'com.google.android.datatransport.runtime.backends.TransportBackendDiscovery',
                      'com.google.android.datatransport.runtime.scheduling.jobscheduling.JobInfoSchedulerService',
                      'com.google.android.datatransport.runtime.scheduling.jobscheduling.AlarmManagerSchedulerBroadcastReceiver')
        for name in components:
            assert by_name[name]['enabled'] == 'false', 'Telemetry component enabled: ' + name
        for name in ('com.google.android.gms.permission.AD_ID', 'android.permission.ACCESS_ADSERVICES_ATTRIBUTION',
                     'android.permission.ACCESS_ADSERVICES_AD_ID', 'android.permission.AD_SERVICES_CONFIG'):
            assert name not in by_name, 'Advertising permission retained: ' + name
    print(f'PASS: package/build, TV support, core components and {payloads} original assets/native libraries retained')


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('stock', type=Path)
    parser.add_argument('output', type=Path)
    parser.add_argument('--java', type=Path, required=True)
    parser.add_argument('--dexlib-jar', type=Path, required=True)
    parser.add_argument('--aapt2', type=Path, required=True)
    parser.add_argument('--groups', default='premium,ads,tracking')
    verify(parser.parse_args())
