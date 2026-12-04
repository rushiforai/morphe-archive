#!/usr/bin/env python3
"""Read-only ABI inventory for Back migration; no eligibility or runtime claims."""
import argparse
import hashlib
import json
import re
import unittest
from pathlib import Path
from zipfile import ZipFile

from audit_predictive_back import Dex, require

OWNERS = (
    'Landroidx/activity/ComponentActivity;',
    'Landroidx/activity/OnBackPressedDispatcher;',
    'Landroidx/activity/OnBackPressedCallback;',
)
KEY_HOOKS = {
    ('onKeyDown', '(ILandroid/view/KeyEvent;)Z'),
    ('onKeyUp', '(ILandroid/view/KeyEvent;)Z'),
    ('onKeyLongPress', '(ILandroid/view/KeyEvent;)Z'),
    ('onKeyMultiple', '(IILandroid/view/KeyEvent;)Z'),
    ('dispatchKeyEvent', '(Landroid/view/KeyEvent;)Z'),
    ('dispatchKeyEventPreIme', '(Landroid/view/KeyEvent;)Z'),
}


def androidx_owner(owner):
    return any(owner == base or owner.startswith(base[:-1]+'$') for base in OWNERS)


def inventory(dex):
    types = (dex.typ(i) for i in range(dex.nt))
    platform = sorted({t for t in types if t.startswith('Landroid/window/OnBack')
                       or t == 'Landroid/window/BackEvent;'})
    refs = set()
    for i in range(dex.nm):
        owner, name, sig = dex.method(i)
        if androidx_owner(owner):
            refs.add(owner+'->'+name+sig)
    return {'platform_type_references': platform, 'androidx_method_references': sorted(refs)}


def inherited_key_hooks(classes):
    result = {}
    for owner in sorted(classes):
        if not owner.startswith('Lcom/sauzask/nicoid/'):
            continue
        current, seen, hits = owner, set(), {}
        while current in classes:
            require(current not in seen, 'Superclass cycle: '+owner)
            seen.add(current)
            entry = classes[current]
            hooks = [h for h in entry['hooks'] if (h['name'], h['signature']) in KEY_HOOKS]
            if hooks:
                hits[current] = hooks
            current = entry['super']
        if hits:
            result[owner] = hits
    return result


def audit(path):
    classes, abi = {}, {}
    with ZipFile(path) as archive:
        names = archive.namelist()
        require(len(names) == len(set(names)), 'Duplicate archive entries')
        dexes = sorted(n for n in names if re.fullmatch(r'classes(?:[2-9]|[1-9][0-9]+)?\.dex', n))
        require('classes.dex' in dexes, 'APK missing primary DEX')
        for name in dexes:
            dex = Dex(archive.read(name))
            abi[name] = inventory(dex)
            for owner, entry in dex.classes():
                require(owner not in classes, 'Duplicate class: '+owner)
                classes[owner] = entry
    with path.open('rb') as f:
        digest = hashlib.file_digest(f, 'sha256').hexdigest()
    return {'apk_sha256': digest, 'class_count': len(classes), 'dex_abi': abi,
            'app_inherited_key_hooks': inherited_key_hooks(classes),
            'limitations': ['References do not prove definitions or registration',
                            'Key hook declarations do not prove KEYCODE_BACK handling',
                            'Manifest opt-in and runtime behavior require separate validation']}


class Tests(unittest.TestCase):
    def test_inventory(self):
        class FakeDex:
            nt = 3
            nm = 3
            def typ(self, i):
                return ['Landroid/window/OnBackInvokedCallback;', 'Landroid/window/BackEvent;',
                        'Landroid/window/WindowMetrics;'][i]
            def method(self, i):
                return [('Landroidx/activity/OnBackPressedDispatcher;', 'a', '()V'),
                        ('Landroidx/activity/OnBackPressedDispatcher$Inner;', 'cancel', '()V'),
                        ('Landroidx/activity/OnBackPressedDispatcherFake;', 'a', '()V')][i]
        self.assertEqual(inventory(FakeDex()), {
            'platform_type_references': ['Landroid/window/BackEvent;', 'Landroid/window/OnBackInvokedCallback;'],
            'androidx_method_references': ['Landroidx/activity/OnBackPressedDispatcher$Inner;->cancel()V',
                                          'Landroidx/activity/OnBackPressedDispatcher;->a()V']})

    def test_inherited(self):
        base = 'Lx/Base;'
        app = 'Lcom/sauzask/nicoid/Screen;'
        hook = {'name': 'onKeyLongPress', 'signature': '(ILandroid/view/KeyEvent;)Z'}
        classes = {base: {'super': 'Landroid/app/Activity;', 'hooks': [hook]},
                   app: {'super': base, 'hooks': []}}
        self.assertEqual(inherited_key_hooks(classes), {app: {base: [hook]}})

    def test_cycle(self):
        app = 'Lcom/sauzask/nicoid/Screen;'
        with self.assertRaises(ValueError):
            inherited_key_hooks({app: {'super': app, 'hooks': []}})


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('apk', nargs='?', type=Path)
    parser.add_argument('--self-test', action='store_true')
    args = parser.parse_args()
    if args.self_test:
        unittest.main(argv=['audit_back_abi.py'])
    elif args.apk:
        print(json.dumps(audit(args.apk), indent=2, ensure_ascii=True))
    else:
        parser.error('Supply a complete APK or --self-test')
