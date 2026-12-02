from concurrent.futures import ThreadPoolExecutor
from pathlib import Path
from subprocess import run, PIPE, STDOUT
import json
import sys

out, apk, bundle_helper, native, work, stock, compiled = map(Path, sys.argv[1:8])
out.mkdir(parents=True, exist_ok=True)
desk = work / 'build/desktop/morphe-desktop-2.5.0-all.jar'
android = work / 'build/libs/android.jar'
old = ':'.join(map(str, sorted((work/'smali').rglob('*.jar'))))
old += ':' + str(next((work/'runtime25/runtimeClasspath').rglob('failureaccess-*.jar')))
files = [p for p in sorted(Path(__file__).with_name('regression').glob('Verify*.java'))
         if p.stem not in {'VerifyInjectedArguments','VerifyBulkSelectionContracts','VerifyFolderFirstLifecycle'}]

def test(p):
    name = p.stem
    engine = old if 'org.jf.dexlib2' in p.read_text() or name=='VerifyFolderFirstLifecycle223' else desk
    if name == 'VerifyInvocationContracts':
        from zipfile import ZipFile
        with ZipFile(apk) as archive:
            args = []
            import re
            for n in archive.namelist():
                if re.fullmatch(r'classes(?:\d+)?\.dex', n):
                    dest = out / n
                    dest.write_bytes(archive.read(n))
                    args.append(str(dest))
    elif name in ('VerifyCachedArtwork','VerifyMaintenancePayload','VerifyPopupCallbacks'):
        args = [bundle_helper]
    elif name in ('VerifyIssueSettingsPayload','VerifySelectionLifecycle'):
        args = [native]
    elif name == 'VerifyHistoryMenu':
        args = [stock, android]
    elif name == 'VerifyDialogArguments':
        args = [apk, android]
    else:
        args = [apk]
    res = run(['java','-XX:ActiveProcessorCount=2','-Xmx750m','-cp',f'{compiled}:{engine}:{android}',name,*map(str,args)], stdout=PIPE,stderr=STDOUT,text=True)
    (out / f'{name}.log').write_text(res.stdout)
    print(name, res.returncode, res.stdout.strip().splitlines()[0] if res.stdout.strip() else '(empty)', flush=True)
    return [name, res.returncode, res.stdout[-2000:]]

with ThreadPoolExecutor(max_workers=3) as pool:
    rows = list(pool.map(test, files))
(out / 'results.json').write_text(json.dumps(rows,indent=2)+'\n')
print(f"PASS {sum(r[1]==0 for r in rows)}/{len(rows)}")
raise SystemExit(int(any(r[1] for r in rows)))
