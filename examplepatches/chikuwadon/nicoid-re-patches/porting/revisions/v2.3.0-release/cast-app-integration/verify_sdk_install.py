"""Check SDK provenance and ownership on the APK emitted by Morphe."""
from collections import Counter
import json
from pathlib import Path
import re
import sys
from zipfile import ZipFile

apk, disassembly, staged, plan_file, donor = map(Path, sys.argv[1:])
plan = json.loads(plan_file.read_text())
expected = {}
for files, dest in [(staged, expected)]:
    for path in files.rglob('*.smali'):
        owner = 'L' + '/'.join(path.relative_to(files).with_suffix('').parts[1:]) + ';'
        if owner in dest:
            raise ValueError(f'Duplicate class: {owner}')
        dest[owner] = path.read_text()
found = {}
for path in disassembly.rglob('*.smali'):
    owner = 'L' + '/'.join(path.relative_to(disassembly).with_suffix('').parts[1:]) + ';'
    if owner in found:
        raise ValueError(f'Duplicate output class: {owner}')
    found[owner] = path.read_text()
assert found.keys() == expected.keys()
assert not any(owner.startswith('Le/d/b/b/') for owner in found)
assert not set(plan['removed_legacy_callbacks']) & found.keys()

tokens = {
    'Lapp/nicoid/castmigration/NicoidCastPickerConnection;': ('selectedRow', 'startForegroundService'),
    'Lapp/nicoid/castmigration/NicoidCastServiceConnection;': ('CastSession', 'getSessionManager', 'getVolume'),
    'Lapp/nicoid/castmigration/NicoidCastSession;': ('setMessageReceivedCallbacks', 'addSessionManagerListener', 'endCurrentSession'),
    'Lcom/sauzask/nicoid/NicoidChromecastReceiverSelect;': ('NicoidCastPickerConnection;->start',),
    'Lcom/sauzask/nicoid/NicoidChormecastSenderService;': ('NicoidCastServiceConnection;->send', 'onReceiverMessage', 'NicoidCastServiceConnection;->volume'),
}
for cls, required in tokens.items():
    for token in required:
        assert token in found[cls], (cls, token)
assert 'getItemAtPosition' not in found['Lapp/nicoid/castmigration/NicoidCastPickerConnection;']
versions = dict(base='18.11.1', basement='18.12.1', cast='23.0.0',
                **{'cast-framework': '23.0.0', 'flags': '18.1.0', 'tasks': '18.4.1'})
with ZipFile(apk) as app, ZipFile(donor) as sdk:
    for component, version in versions.items():
        name = f'play-services-{component}.properties'
        data = app.read(name)
        assert data == sdk.read(name) and ('version=' + version) in data.decode().splitlines(), name
    assert not any(name.startswith('play-services-measurement-') for name in app.namelist())
    assert not any(re.match('play-services-ads', name) for name in app.namelist())
print(f'PASS exact class inventory matches the staged app+SDK: {len(found)} definitions')
print('PASS the installed chooser, service, protocol and volume are linked to the official APIs')
print('PASS archived GMS version markers match the donor, legacy measurement markers absent')
