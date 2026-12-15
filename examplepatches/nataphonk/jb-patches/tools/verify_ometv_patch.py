#!/usr/bin/env python3
"""Check original/patched baksmali trees containing every DEX."""
import re
import sys
from pathlib import Path


def classes(root):
    result = {}
    for file in Path(root).rglob('*.smali'):
        text = file.read_text()
        name = re.search(r'^\.class (?:.* )?(L[^;]+;)$', text, re.M).group(1)
        assert name not in result, f'Duplicate class {name}'
        result[name] = text
    return result


original, patched = map(classes, sys.argv[1:])
for name in ('Ldn2;', 'Lz77;'):
    assert original[name] == patched[name], f'Target signature stub leaked: {name}'
assert 'Lcc/jb/ometv/Filter;' not in original
assert 'Lcc/jb/ometv/Filter;' in patched
assert 'LSettingsClick;' in patched
assert 'Ldn2;' in patched['LSettingsClick;']
assert 'Lz77;->a:Lz77;' in patched['LSettingsClick;']
assert 'Lcc/jb/ometv/Filter;->showCurrent()V' in patched['LSettingsClick;']
for name in ('Lcom/omegle/tv/VideoChatActivity;',
             'Lcom/ometv/shared/features/settings/SettingsActivity;'):
    assert patched[name].count('Filter;->initialize(Landroid/content/Context;)V') == 1
assert patched['Lm66;'].count('"Client-side filters"') == 1
assert patched['Lz00;'].count('Filter;->decide(IJ)I') == 1
assert 'Lis1;->b()V' in patched['Lz00;']
assert 'Lis1;->d()V' in patched['Lz00;']
for name, text in original.items():
    if name not in {'Lz00;', 'Lm66;', 'Lcom/omegle/tv/VideoChatActivity;',
                    'Lcom/ometv/shared/features/settings/SettingsActivity;'}:
        assert patched[name] == text, f'Unexpected change: {name}'
print('PASS: hooks, callback, unique classes, original signatures and unrelated classes')
