#!/usr/bin/env python3
"""Execute the emitted Force landscape Hermes: Kick's player screen handler and its real orientation store.

Usage (hermes-dec Python): verify_orientation.py stock.bundle patched.apk
Or: verify_orientation.py stock.bundle patched.bundle manifest.json
OrientationLockHandlerContent (part of the stream, video and clip screens) and the store it works with run as they are;
React's hooks, the focus effect, AppState, the preferences and expo-screen-orientation are doubles. Checks that a
screen opens in landscape and closes upright, that the next one opens in landscape again, that Kick's rotate button,
the sensor and chat-only mode keep working, and that all of it is Kick's own while the switch is off. This does not
run React Native.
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
from verify_hosting import Env, Hooks, U, VM, function_named, instructions  # noqa: E402

KEY = 'force_landscape'
LOCK = {'DEFAULT': 0, 'ALL': 1, 'PORTRAIT': 2, 'PORTRAIT_UP': 3, 'PORTRAIT_DOWN': 4, 'LANDSCAPE': 5, 'LANDSCAPE_LEFT': 6,
        'LANDSCAPE_RIGHT': 7}
UPRIGHT, LEFT = LOCK['PORTRAIT_UP'], LOCK['LANDSCAPE_LEFT']


class Machine(VM):
    def closure(self, fid, env):
        # A selector that uses nothing around it is made with undefined for its environment.
        return super().closure(fid, Env() if env is U else env)

    def get(self, obj, key):
        if isinstance(obj, list) and key == 'includes':
            return lambda this, value: value in this
        return super().get(obj, key)


class Store(dict):
    """A zustand hook: called with a selector, and with getState."""
    def __init__(self, state):
        super().__init__(getState=lambda this: state)
        self.state = state

    def __call__(self, this, selector):
        return selector(U, self.state)


class Shared(dict):
    def __init__(self, value):
        super().__init__(get=lambda this: self.value, set=lambda this, new: setattr(self, 'value', new))
        self.value = value


class Phone:
    def __init__(self, reader, data):
        self.vm = Machine(reader, data)
        self.locks, self.chat_only, self.listeners = [], {'chatOnly': False}, []
        orientation = {'OrientationLock': LOCK,
                       'lockAsync': lambda this, lock: self.locks.append(lock),
                       'unlockAsync': lambda this: self.locks.append(None)}
        # The store's own module: 0 expo-screen-orientation, 1 to 8 what it starts with.
        press = function_named(reader, 'onFullscreenButtonPress')
        makers = [fid for fid in range(len(reader.function_headers)) if self.creates(reader, data, fid, press)]
        assert len(makers) == 1, 'expected one orientation store'
        module = Env()
        module.update({0: orientation, 1: False, 2: UPRIGHT, 3: Shared(UPRIGHT), 9: lambda this, value=U: U})
        module.update({slot: Shared(None) for slot in (4, 5, 6, 7, 8)})
        state = {}
        state.update(self.vm.run(makers[0], [module], (lambda this, new: state.update(new), lambda this: state)))
        self.state = state
        self.screen = function_named(reader, 'OrientationLockHandlerContent')
        self.hooks = None
        react = {'useCallback': lambda this, fn, deps: self.hooks.callback(this, fn, deps),
                 'useEffect': lambda this, fn, deps: self.hooks.effect(this, fn, deps)}
        self.module = {
            0: react,
            1: {'useFocusEffect': lambda this, fn: self.hooks.effect(this, fn, [fn])},
            2: {'AppState': {'addEventListener': self.listen}},
            3: orientation,
            5: {'useOrientationStore': Store(state)},
            6: {'usePreferencesStore': Store(self.chat_only)},
        }

    @staticmethod
    def creates(reader, data, fid, closure):
        header = reader.function_headers[fid]
        if not header.bytecodeSizeInBytes or closure.to_bytes(2, 'little') not in \
                data[header.offset:header.offset + header.bytecodeSizeInBytes]:
            return False
        return any(i.inst.name == 'CreateClosure' and i.arg3 == closure for i in instructions(reader, data, fid))

    def listen(self, this, event, callback):
        assert event == 'change'
        self.listeners.append(callback)
        return {'remove': lambda this: self.listeners.remove(callback)}

    def open(self):
        self.hooks = Hooks()
        self.vm.run(self.screen, [self.module])
        self.hooks.commit()

    def close(self):
        self.hooks.unmount()
        self.hooks = None
        assert not self.listeners, 'the closed screen still listens'

    def back_to_app(self):
        for callback in list(self.listeners): callback(U, 'active')

    def turned(self, orientation):
        """Kick's sensor or Android reports how the phone is held."""
        self.state['setOrientation'](self.state, orientation, U)

    def button(self):
        self.state['onFullscreenButtonPress'](U, U)

    @property
    def lock(self):
        """The lock in force, None for none. Kick corrects a landscape for how its sensor names it, so either is LEFT."""
        lock = self.locks[-1] if self.locks else None
        return LEFT if lock in (LEFT, LOCK['LANDSCAPE_RIGHT']) else lock


def forced(reader, data):
    phone = Phone(reader, data)
    phone.open()
    assert phone.lock == LEFT and phone.state['isLandscape'] is True, f'a screen must open in landscape: {phone.locks}'
    phone.turned(UPRIGHT)
    assert phone.lock == LEFT, 'an upright phone must not turn it back'
    phone.close()
    assert phone.lock == UPRIGHT and phone.state['isLandscape'] is False, 'closing must turn back'
    phone.open()
    assert phone.lock == LEFT, 'the next screen must open in landscape too'
    phone.button()
    assert phone.lock == UPRIGHT, "Kick's rotate button must turn it"
    phone.back_to_app()
    assert phone.lock == UPRIGHT, 'returning to the app must keep what the button chose'
    phone.close(); phone.open()
    assert phone.lock == LEFT, 'the button must not outlast its screen'
    phone.turned(LEFT); phone.turned(UPRIGHT)
    assert phone.lock == UPRIGHT, 'once held in landscape, turning the phone upright must turn the screen'
    phone.close()
    phone.chat_only['chatOnly'] = True
    phone.open()
    assert phone.lock == UPRIGHT, 'chat-only mode stays upright'
    return phone


def stock_like(reader, data):
    phone = Phone(reader, data)
    phone.open()
    assert phone.lock is None and phone.locks and not phone.state['isLockedFromControlsButton'], 'off must only unlock'
    phone.button()
    assert phone.lock == LEFT
    phone.close()
    assert phone.lock == UPRIGHT and phone.state['isLockedFromControlsButton'], "off must keep Kick's own cleanup"


def verify(stock, embedded, manifest):
    structural(stock, embedded, manifest)
    reader = HBCReader(); reader.read_whole_file(BytesIO(stock))
    edits = [e for e in manifest['edits'] if e['key'] == KEY]
    assert len(edits) == 2 and not any(e['default'] for e in edits), 'expected two edits, off by default'

    def bundle(chosen):
        data = bytearray(stock)
        for edit in chosen:
            replacement = bytes.fromhex(edit['replacement'])
            data[edit['offset']:edit['offset'] + len(replacement)] = replacement
        return bytes(data)

    forced(reader, bundle(edits))
    stock_like(reader, stock)
    # Each edit is needed: without either of them a check above fails.
    for left_out in range(2):
        try: forced(reader, bundle(edits[:left_out] + edits[left_out + 1:]))
        except AssertionError as e:
            assert 'Unsupported' not in str(e), str(e)
            print(f'CONTROL rejected without edit {left_out + 1}: {e}')
        else: raise AssertionError(f'Edit {left_out + 1} does nothing')
    print('PASS: emitted Force landscape opens in landscape, closes upright, keeps the rotate button, the sensor and '
          'chat-only mode; off is stock')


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
