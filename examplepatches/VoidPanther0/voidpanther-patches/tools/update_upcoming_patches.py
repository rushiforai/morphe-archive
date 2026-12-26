#!/usr/bin/env python3
\"\"\"Update UPCOMING_PATCHES.md from patches-list.json (patched apps).\"\"\"
from __future__ import annotations

import json
import re
from datetime import datetime, timezone
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent


def load_patched() -> tuple[str, dict[str, dict[str, str]]]:
    data = json.loads((ROOT / 'patches-list.json').read_text(encoding='utf-8'))
    bundle_version = str(data.get('version', ''))
    patched: dict[str, dict[str, str]] = {}
    for patch in data.get('patches', []):
        for pkg in patch.get('compatiblePackages', []) or []:
            name = (pkg.get('packageName') or '').strip()
            if not name:
                continue
            targets = pkg.get('targets') or []
            version = ''
            if targets:
                version = str(targets[0].get('version') or '')
            patched.setdefault(name, {
                'name': str(pkg.get('name') or ''),
                'version': version,
            })
    return bundle_version, patched


def main() -> None:
    bundle_version, patched = load_patched()
    p = ROOT / 'UPCOMING_PATCHES.md'
    text = p.read_text(encoding='utf-8')
    today = datetime.now(timezone.utc).strftime('%Y-%m-%d')

    lines = text.splitlines()
    out = []
    patched_count = 0
    total_count = 0
    for line in lines:
        m = re.match(r'^\| (\d+) \| (.*?) \| (.*?) \| (.*?) \| (.*?) \| (.*?) \| (.*?) \|$', line)
        if m and m.group(1) != 'S/N':
            total_count += 1
            sn, name, pkg, app_ver, is_patched, patch_ver, date = m.groups()
            info = patched.get(pkg.strip())
            if info:
                app_ver = info['version'] or app_ver
                is_patched = 'Yes'
                patch_ver = bundle_version or patch_ver
                # keep existing date if same state/version, else today
                if date.strip() in ('-', '') or patch_ver != m.group(6).strip() or m.group(5).strip() != 'Yes':
                    date = today
                patched_count += 1
            else:
                if is_patched.strip().lower() == 'yes':
                    patched_count += 1
            line = f'| {sn} | {name} | {pkg} | {app_ver} | {is_patched} | {patch_ver} | {date} |'
        out.append(line)

    text = '\n'.join(out) + ('\n' if text.endswith('\n') else '')
    text = re.sub(r'- \*\*Currently Patched\*\*: \d+ / \d+', f'- **Currently Patched**: {patched_count} / {total_count or 100}', text)
    text = re.sub(r'- \*\*Last Updated\*\*: .*', f'- **Last Updated**: {today}', text)
    if text != p.read_text(encoding='utf-8'):
        p.write_text(text, encoding='utf-8')
        print(f'updated UPCOMING_PATCHES.md ({patched_count}/{total_count})')
    else:
        print('UPCOMING_PATCHES.md already up to date')


if __name__ == '__main__':
    main()
