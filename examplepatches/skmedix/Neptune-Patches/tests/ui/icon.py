#!/usr/bin/env python3
"""Finds the Metro module that exports a Discord icon, for venusIcon(M.Name, name) and rowIcon(M.Name, name).
    python3 tests/ui/icon.py NewUserIcon [MoreIcon ...]     # first run indexes the bundle (~1 min), then instant
    python3 tests/ui/icon.py --list user                     # every icon name containing "user"
Needs work/new/assets/index.android.bundle (tests/ui/setup.sh extracts it). Prints each icon's MODULES line: paste it
into scripts/hbc/pin_build.py and run that to give bootstrap.js its M.<name>."""
import json, os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
sys.path.insert(0, os.path.join(ROOT, 'scripts/hbc'))
cache = os.path.join(ROOT, 'work/icon_index.json')
if os.path.exists(cache): index = json.load(open(cache))
else:
    from hbc import Bundle
    bundle = Bundle(os.path.join(ROOT, 'work/new/assets/index.android.bundle')); index = {}
    for mid in (bundle.modules if isinstance(bundle.modules, dict) else range(len(bundle.modules))):
        try: names = bundle.exports(mid) or []
        except Exception: continue
        for name in names:
            if isinstance(name, str) and name.endswith('Icon'): index.setdefault(name, []).append(mid)
    json.dump(index, open(cache, 'w'))
if sys.argv[1:2] == ['--list']:
    print('\n'.join(sorted(n for n in index if sys.argv[2].lower() in n.lower())))
else:
    from hbc import Bundle
    paths = Bundle(os.path.join(ROOT, 'work/new/assets/index.android.bundle')).paths()
    for name in sys.argv[1:]:
        found = index.get(name, [])
        if len(found) == 1: print(f"    ({name!r}, {paths.get(found[0])!r}, [{name!r}], ''),")
        else: print(name, found or 'not found')
