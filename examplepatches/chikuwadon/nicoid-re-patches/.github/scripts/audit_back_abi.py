#!/usr/bin/env python3
"""Read-only ABI inventory for Back migration; no eligibility or runtime claims."""
import argparse
import hashlib
import json
import re
import sys
import unittest
from pathlib import Path
from zipfile import ZipFile

from audit_predictive_back import Dex, require

# Reuse the binary AXML reader used for the first manifest opt-in audit.
sys.path.insert(0, str(Path(__file__).resolve().parents[2] / "porting/revisions/v2.3.3-dev.25"))
import back252 as ax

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


def activity_scope(manifest, classes):
    chunks = ax.chunks(manifest)
    names, _, _ = ax.strings(next(data for kind, data in chunks if kind == 1))
    rows = []
    for kind, data in chunks:
        if kind != 0x102:
            continue
        tag, attributes, _ = ax.element(data, names)
        if tag in ("manifest", "application", "activity", "activity-alias"):
            rows.append((tag, attributes))
    def attr(attributes, key, namespace):
        hits = [a for a in attributes if names[a[1]] == key
                and (names[a[0]] if a[0] < len(names) else None) == namespace]
        require(len(hits) <= 1, "Duplicate manifest attribute: " + key)
        if not hits:
            return None
        value = hits[0]
        if key == ax.ATTR:
            require(value[5] == 0x12, "Back flag is not boolean")
            return bool(value[6])
        require(value[5] == 3, "Expected manifest string: " + key)
        return names[value[6]]

    package = attr(next(attrs for tag, attrs in rows if tag == "manifest"), "package", None)
    app_flag = attr(next(attrs for tag, attrs in rows if tag == "application"), ax.ATTR, ax.ANDROID)

    def qualify(name):
        require(name is not None, "Missing activity class name")
        if name.startswith("."):
            return package + name
        return name if "." in name else package + "." + name

    result = {}
    inherited = inherited_key_hooks(classes)
    for tag, attributes in rows:
        if tag not in ("activity", "activity-alias"):
            continue
        name = qualify(attr(attributes, "name", ax.ANDROID))
        flag = attr(attributes, ax.ATTR, ax.ANDROID)
        target = name
        if tag == "activity-alias":
            target = qualify(attr(attributes, "targetActivity", ax.ANDROID))
            require(target in result, "Alias target missing from manifest: " + target)
            if flag is None:
                flag = result[target]["manifest_opt_in"]
        owner = "L" + target.replace(".", "/") + ";"
        active = owner
        seen = set()
        framework = None
        while active in classes:
            require(active not in seen, "Superclass cycle: " + owner)
            seen.add(active)
            if active in OWNERS:
                framework = active
            active = classes[active]["super"]
        require(name not in result, "Duplicate activity: " + name)
        key_hooks = inherited.get(owner, {})
        result[name] = {"target": target, "manifest_opt_in": app_flag if flag is None else flag,
                        "androidx_back_base": framework,
                        "legacy_key_hooks": key_hooks,
                        "has_long_press_hook": any(h["name"] == "onKeyLongPress"
                                                   for hooks in key_hooks.values() for h in hooks)}
    return result


def audit(path):
    classes, abi = {}, {}
    with ZipFile(path) as archive:
        names = archive.namelist()
        require(len(names) == len(set(names)), 'Duplicate archive entries')
        dexes = sorted(n for n in names if re.fullmatch(r'classes(?:[2-9]|[1-9][0-9]+)?\.dex', n))
        require('classes.dex' in dexes, 'APK missing primary DEX')
        manifest = archive.read('AndroidManifest.xml')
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
            'manifest_activity_scope': activity_scope(manifest, classes),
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
