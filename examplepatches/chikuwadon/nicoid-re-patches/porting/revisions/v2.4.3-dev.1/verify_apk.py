#!/usr/bin/env python3
"""Check the swipe and Cast changes in the APK emitted by Morphe Patcher."""
import re
import runpy
import subprocess
import sys
from pathlib import Path
from tempfile import TemporaryDirectory
from zipfile import ZipFile

if len(sys.argv) != 4:
    raise SystemExit("Usage: verify_apk.py <baseline.apk> <candidate.apk> <smali tools>")
base, candidate, tools = map(Path, sys.argv[1:])
revisions = Path(__file__).resolve().parents[1]
inventory = runpy.run_path(str(revisions / "v2.4.2-dev.4/verify_rebuild.py"))["inventory"]
assert inventory(base) == inventory(candidate), 'Class inventory, manifest or resource table changed'
cp = ':'.join(str(jar.resolve()) for jar in sorted(tools.rglob('*.jar')))
owners = ['Le/e/a/d1;', 'Le/e/a/PlayerGestures219;', 'Le/e/a/l1;',
          'Lapp/nicoid/castmigration/NicoidCastOptionsProvider;',
          'Lapp/nicoid/castmigration/NicoidCastSession;',
          'Lapp/nicoid/castmigration/NicoidCastRoutes;',
          'Lcom/google/android/gms/internal/cast/zzba;']

def extract(apk, root):
    output = root / 'smali'
    with ZipFile(apk) as archive:
        for name in archive.namelist():
            if not re.fullmatch(r'classes\d*\.dex', name):
                continue
            dex = root / name
            dex.write_bytes(archive.read(name))
            subprocess.run(['java', '-cp', cp, 'org.jf.baksmali.Main', 'd', '--sequential-labels',
                            '-a', '28', '--classes', ','.join(owners), '-o', str(output), str(dex)],
                           check=True)
    return [(output / (owner[1:-1] + '.smali')).read_text() for owner in owners]

with TemporaryDirectory() as directory:
    root = Path(directory)
    (root / 'base').mkdir()
    (root / 'new').mkdir()
    old = extract(base, root / 'base')
    new = extract(candidate, root / 'new')
    touch, gestures, seek_bar, cast_options, cast_session, routes, session_provider = new
    touch = touch[touch.index('.method public onTouch('):]
    assert old[0].count('->seekTo(J)V') == touch.count('->seekTo(J)V') == 3
    assert 'gesture_horizontal_seek' not in old[0]
    guard = r'const-string v7, "gesture_horizontal_seek"\s+invoke-interface[^\n]*->getBoolean\(Ljava/lang/String;Z\)Z\s+move-result v1\s+if-eqz v1, (:\w+)'
    blocked = re.search(guard, touch)
    assert blocked and re.search(re.escape(blocked[1]) + r'\s+(?::\w+\s+)*return p1', touch)
    assert blocked.end() < touch.index('iput-boolean p1, p0, Le/e/a/d1;->g:Z') < touch.index('->seekTo(J)V')
    assert 'HorizontalSeek233;->touch' in old[1] and 'HorizontalSeek233;->touch' not in gestures
    assert 'TapControls141;->nativeDown' in touch
    assert seek_bar == old[2] and '->seekTo(J)V' in seek_bar
    assert '->seekEnabled(' in gestures and '->seek(' in gestures
    assert '->setSupportedNamespaces(' in old[3] and '->setSupportedNamespaces(' not in cast_options
    assert 'FAB5A9D8' in cast_options and '->setReceiverApplicationId(' in cast_options
    assert cast_session == old[4] and '->setMessageReceivedCallbacks(' in cast_session
    assert routes == old[5] and 'const/4 v3, 0x5' in routes
    assert session_provider == old[6] and '->categoryForCast(Ljava/lang/String;)' in session_provider
print('PASS APK classes, manifest, resources, swipe gate, tap/seek-bar paths, Cast discovery/session separation')
