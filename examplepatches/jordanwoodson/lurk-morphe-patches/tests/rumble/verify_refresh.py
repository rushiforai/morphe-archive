#!/usr/bin/env python3
"""Inspect Rumble's emitted fatal-panel branch and reload helper.

Usage: python3 tests/rumble/verify_refresh.py <patched-apktool-directory>
Companion to RefreshProbe, which executes the panel prefix, click, bridge and
quality switch. Neither test demonstrates live failed-stream recovery.
"""
import json
from pathlib import Path
import re
import sys


def read(root, descriptor):
    paths = list(root.glob('smali*/' + descriptor[1:-1] + '.smali'))
    assert len(paths) == 1, f'Expected one class for {descriptor}'
    return paths[0].read_text()


def verify(root):
    locators = json.loads((root / 'assets/lurk/locators.json').read_text())

    def locate(name):
        return locators['rumble.refresh_stream.' + name]

    # Locate the caller by Compose's trace label. The error branch must contain both the patched
    # mobile view and the stock TV view, regardless of the names assigned to them by the obfuscator.
    label = '"com.rumble.videoplayer.presentation.RumbleVideoView (RumbleVideoView.kt:'
    tv = '"com.rumble.videoplayer.presentation.internal.controlViews.TvErrorView ('
    views = []
    tv_methods = []
    errors = set()
    for path in root.glob('smali*/**/*.smali'):
        text = path.read_text()
        if label in text:
            views.extend(method for method in text.split('.end method') if label in method)
        if tv in text or '"Error(isBuffering="' in text:
            owner = re.search(r'^\.class .* (L\S+;)$', text, re.M)[1]
            if '"Error(isBuffering="' in text:
                errors.add(owner)
            for method in text.split('.end method'):
                if tv in method:
                    tv_methods.append(owner + '->' + re.search(r'^\.method .* (\S+)$', method, re.M)[1])
    assert len(views) == 1, f'Expected one RumbleVideoView, got {len(views)}'
    assert len(tv_methods) == 1, f'Expected one TvErrorView, got {len(tv_methods)}'
    ui = views[0]
    guards = re.finditer(r'instance-of (\w+), \w+, (L[^;]+;)\s+if-eqz \1, (:\w+)', ui)
    gates = [g for g in guards if g[2] in errors]
    assert len(gates) == 1, f'Expected one fatal-state guard, got {len(gates)}'
    gate = gates[0]
    target = re.search(r'^\s*' + re.escape(gate[3]) + r'\s*$', ui[gate.end():], re.M)
    assert target, 'Missing fatal branch end'
    fatal = ui[gate.end():gate.end() + target.start()]
    calls = re.findall(r'invoke-static(?:/range)? \{[^}]*\}, (L[^;]+;->\S+)', fatal)
    assert locate('error_view') in calls, 'Fatal branch no longer reaches mobile error panel'
    assert tv_methods[0] in calls, 'Missing alternate TV panel'

    player = read(root, locate('player'))
    reload = re.search(r'\.method public static lurkReload\(Ljava/lang/Object;\)Z(.*?)\.end method', player, re.S)
    assert reload, 'Missing generated reload'
    body = reload[1]
    source = re.escape(locate('current_source'))
    switch = re.escape(locate('quality_switch'))
    assert re.search(r'iget-object v0, p0, ' + source + r'\s+if-eqz v0, (:\w+)\s+'
                     r'invoke-virtual \{p0, v0\}, ' + switch + r'\s+const/4 v0, 0x1\s+return v0\s+\1\s+const/4 v0, 0x0\s+return v0',
                     body), \
        'Reload must replay the current source through the quality switch, and say whether there was one'
    assert '.catch' not in body, 'The quality switch saves nothing, so the reload needs no handler'
    print('PASS: emitted fatal mobile-panel branch and reload through the quality switch')


if __name__ == '__main__':
    assert len(sys.argv) == 2, __doc__
    verify(Path(sys.argv[1]))
