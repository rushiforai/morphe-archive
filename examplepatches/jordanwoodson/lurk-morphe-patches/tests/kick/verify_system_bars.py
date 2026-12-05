#!/usr/bin/env python3
"""Check the emitted Kick System navigation bar hooks after apktool decode.

Usage: python3 -I tests/kick/verify_system_bars.py <apktool-dir>
Requires a Kick APK patched with System navigation bar. SystemBarsProbe.java runs the hook on a real window.

React Native sets a window up for edge to edge in WindowUtil.enableEdgeToEdge(Window): the activity's from
updateEdgeToEdgeFeatureFlag(Activity) in onCreate, and each modal's from ReactModalHostView.updateProperties(). The
patch calls KickSystemBars.navigationBar right after each of those two calls, with the same window, and nowhere
else, so a path that skips React Native's setup skips Lurk's too.
"""
from pathlib import Path
import re
import sys

WINDOW = 'Landroid/view/Window;'
SETUP = f'Lcom/facebook/react/views/view/WindowUtilKt;->enableEdgeToEdge({WINDOW})V'
HOOK = f'Lio/github/jordanwoodson/extension/shared/kick/KickSystemBars;->navigationBar({WINDOW})V'
SITES = {
    'com/facebook/react/views/view/WindowUtilKt.smali': 'updateEdgeToEdgeFeatureFlag(Landroid/app/Activity;)V',
    'com/facebook/react/views/modal/ReactModalHostView.smali': 'updateProperties()V',
}


def methods(text):
    return {m.split('\n', 1)[0].split(' ')[-1]: m for m in re.findall(r'\.method[^\n]*\n.*?\.end method', text, re.S)}


def code(body):
    """The method's instructions, without directives, labels and blank lines."""
    return [line.strip() for line in body.split('\n')[1:-1]
            if line.strip() and not line.strip().startswith(('.', ':', '#'))]


def main():
    if len(sys.argv) != 2:
        sys.exit(__doc__)
    root = Path(sys.argv[1])
    found = {}
    for file in root.glob('smali*/**/*.smali'):
        text = file.read_text()
        if SETUP not in text and HOOK not in text:
            continue
        relative = file.relative_to(root).as_posix().split('/', 1)[1]
        for signature, body in methods(text).items():
            lines = code(body)
            setups = [index for index, line in enumerate(lines) if line.endswith(SETUP)]
            hooks = [index for index, line in enumerate(lines) if line.endswith(HOOK)]
            if not setups and not hooks:
                continue
            assert len(setups) == 1 and hooks == [setups[0] + 1], \
                f'{relative} {signature}: the hook does not follow its one edge-to-edge setup'
            window = re.fullmatch(r'invoke-static \{(\w+)\}, ' + re.escape(SETUP), lines[setups[0]])
            assert window, f'{relative} {signature}: an unexpected call of the setup: {lines[setups[0]]}'
            assert lines[hooks[0]] == f'invoke-static {{{window.group(1)}}}, {HOOK}', \
                f'{relative} {signature}: the hook gets another register than the setup: {lines[hooks[0]]}'
            found[relative] = signature
    assert found == SITES, f'the setup is called and hooked in {found}, expected {SITES}'
    print('PASS Kick system navigation bar: the activity window\'s and the modal windows\' edge-to-edge setup each '
          'hand their window to KickSystemBars')


if __name__ == '__main__':
    main()
