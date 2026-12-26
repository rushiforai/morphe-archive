# Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
# SPDX-License-Identifier: GPL-3.0-or-later
"""Map static Morphe declarations to dependencies without claiming runtime success."""
import json
import re
from pathlib import Path
from verify import verify_catalog

ROOT = Path(__file__).resolve().parents[2]
SRC = ROOT / 'patches/src/main/kotlin/app/zaxor/patches/zalo'
DECL = re.compile(r'^(?:(?:internal|private|public) )?val (\w+)\s*=\s*patch\s*[(\{]', re.M)


def patch_bodies():
    for path in sorted(SRC.rglob('*.kt')):
        text = path.read_text(encoding='utf-8')
        for match in DECL.finditer(text):
            end = re.search(r'^}', text[match.end():], re.M)
            if end is None:
                raise ValueError(match.group(1))
            yield path, match.group(1), text[match.start():match.end() + end.start()]


def declarations(*, targets=None):
    nodes = {}
    for path, symbol, body in patch_bodies():
        header = DECL.match(body)
        name = None
        if body[header.end() - 1] == '(':
            end = re.search(r'^\)\s*\{', body, re.M)
            if end is None:
                raise ValueError('Missing patch header terminator: ' + symbol)
            name = re.search(r'^[ \t]*name\s*=\s*"([^"]+)"', body[:end.start()], re.M)
        dependencies = []
        for group in re.findall(r'\bdependsOn\(([^)]*)\)', body):
            dependencies.extend(re.findall(r'\b\w+\b', re.sub(r'//[^\n]*', '', group)))
        if symbol in nodes:
            raise ValueError('Duplicate declaration ' + symbol)
        nodes[symbol] = (name[1] if name else None, dependencies,
                         re.findall(r'registerApplied\(\s*PatchId\.(\w+)', body), path.name)
        if targets is not None:
            targets[symbol] = re.findall(r'^\s*compatibleWith\(\s*(\w+)\s*\)', body, re.M)
    return nodes


def registrations(nodes, symbol):
    pending = [symbol]
    seen, ids = set(), set()
    while pending:
        dep = pending.pop()
        if dep in seen:
            continue
        seen.add(dep)
        if dep not in nodes:
            ids.add('unresolved/' + dep)
            continue
        pending.extend(nodes[dep][1])
        ids.update(nodes[dep][2])
    return ids


def main():
    catalog = json.loads((ROOT / 'patches-list.json').read_bytes())
    verify_catalog(catalog)
    nodes = declarations()
    by_name = {value[0]: symbol for symbol, value in nodes.items() if value[0]}
    rows = ['# Zalo 26.12.01 selection audit', '',
            'Static source inspection only. Each row is a Morphe selection. Shared dependencies can install the same internal components. An empty registration list may indicate a resource-only or dynamically registered patch. No row establishes device behavior.', '',
            '| Selection | Default | Direct dependencies | Transitive registration constants | Device |',
            '|---|---|---|---|---|']
    for item in catalog['patches']:
        if not any(p['packageName'] == 'com.zing.zalo' for p in item['compatiblePackages']):
            continue
        name = item['name']
        symbol = by_name[name]
        ids = registrations(nodes, symbol)
        direct = ', '.join(nodes[symbol][1]) or 'inline'
        labels = ', '.join(sorted(ids)) or '—'
        rows.append(f"| {name} | {'on' if item['default'] else 'off'} | {direct} | {labels} | NOT_RUN |")
    assert len(rows) == 85
    Path(__file__).with_name('runtime-audit.md').write_text('\n'.join(rows) + '\n', encoding='utf-8')


if __name__ == '__main__':
    main()
