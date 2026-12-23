#!/usr/bin/env python3
"""Execute the emitted Keep the chosen quality Hermes: which quality Kick's menu ticks.

Usage (hermes-dec Python): verify_quality_menu.py stock.bundle patched.apk
Or: verify_quality_menu.py stock.bundle patched.bundle manifest.json
The menu's selection is one function: the height of the pick Kick's player store keeps, or null for Auto. Edited, it
asks the store's player instead (KickQuality answers there, tests/kick/test_quality.py), and still gives null without a
store, a state, a player or a quality. The store and the player are doubles.
"""
import argparse
from io import BytesIO
import json
from pathlib import Path
import sys
from zipfile import is_zipfile, ZipFile

from hermes_dec.parsers.hbc_file_parser import HBCReader
sys.path.insert(0, str(Path(__file__).resolve().parent))  # Also under python -I.
from test_hermes import verify as structural  # noqa: E402
from verify_hosting import Env, U, VM  # noqa: E402

KEY = 'pin_quality'


def ticked(reader, data, fid, store):
    """What the menu ticks for this player store; the component keeps the hook at 4 and what it is called with at 0."""
    component = Env()
    component.update({0: 'context', 4: lambda this, context: store})
    return VM(reader, data).run(fid, [component])


def verify(stock, embedded, manifest):
    structural(stock, embedded, manifest)
    reader = HBCReader(); reader.read_whole_file(BytesIO(stock))
    edits = [e for e in manifest['edits'] if e['key'] == KEY]
    assert len(edits) == 1 and not edits[0]['default'], 'expected one edit, off by default'
    at, replacement = edits[0]['offset'], bytes.fromhex(edits[0]['replacement'])
    functions = [fid for fid, header in enumerate(reader.function_headers)
                 if header.offset <= at < header.offset + header.bytecodeSizeInBytes]
    assert len(functions) == 1, 'the edit is in one function'
    edited = stock[:at] + replacement + stock[at + len(replacement):]

    def store(state): return {'getState': lambda this: state}
    def state(kick, lurk): return {'userSelectedMaxResolution': kick and {'height': kick},
                                   'instance': {'maxResolution': lurk and {'height': lurk}}}
    for name, data, own in (('off', stock, True), ('on', edited, False)):
        def found(value): return ticked(reader, data, functions[0], value)
        assert found(store(state(720, 480))) == (720 if own else 480), f'{name}: the wrong quality is ticked'
        assert found(store(state(None, 480))) == (None if own else 480), f'{name}: a kept quality'
        assert found(store(state(720, None))) == (720 if own else None), f'{name}: Auto'
        assert found(store(state(None, None))) is None, f'{name}: nothing picked'
        for missing in (None, U):
            assert found(missing) is None and found(store(missing)) is None, f'{name}: no store or no state'
        assert found(store({'userSelectedMaxResolution': U, 'instance': None})) is None, f'{name}: no player'
        assert found(store({'userSelectedMaxResolution': U, 'instance': {'maxResolution': U}})) is None, name
    print("PASS: Kick's quality menu ticks its own pick with the switch off, and the player's answer with it on")


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('stock', type=Path); parser.add_argument('patched', type=Path)
    parser.add_argument('manifest', nargs='?', type=Path)
    args = parser.parse_args()
    if is_zipfile(args.patched):
        with ZipFile(args.patched) as apk:
            embedded = apk.read('assets/index.android.bundle')
            manifest = json.loads(apk.read('assets/lurk-hermes.json'))
    else:
        if args.manifest is None: parser.error('manifest required for raw bundle')
        embedded = args.patched.read_bytes(); manifest = json.loads(args.manifest.read_text())
    verify(args.stock.read_bytes(), embedded, manifest)
