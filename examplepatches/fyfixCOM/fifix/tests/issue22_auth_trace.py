#!/usr/bin/env python3
"""Static triage of Discord 355.10 Hermes auth/background paths, not a device reproduction.
Requires work/new/assets/index.android.bundle; see scripts/hbc/README.md for setup.
"""
import pathlib, sys
root = pathlib.Path(__file__).resolve().parent.parent
sys.path.insert(0, str(root / 'scripts/hbc'))
from hbc import Bundle
b = Bundle(str(root / 'work/new/assets/index.android.bundle'))
def method(mid, name):
    ids = [i for i in b.tree(mid) if b.h.fname(i) == name]
    assert len(ids) == 1, (mid, name, ids)
    return '\n'.join(b.h.dis(b.h.func(ids[0])))
assert b.path(502) == 'stores/AuthenticationStore.tsx'
assert b.path(20908) == 'modules/core/native/handleAppStateChanged.tsx'
closed = method(502, 'handleConnectionClosed')
assert "[0, 4004]" in closed and "'APP_USER_DEAUTHENTICATED'" in closed
assert 'LoadFromEnvironment [7, 4, 39]' in closed and 'Call1 [2, 7, 1]' in closed
logout = method(502, 'handleLogout')
assert "'removeToken'" in logout and "'clearAll'" in logout
lifecycle = method(20908, 'handleAppStateChanged')
assert "'BACKGROUND'" in lifecycle and "'isAuthenticated'" in lifecycle and "'dispatch'" in lifecycle
assert "'logout'" not in lifecycle and "'removeToken'" not in lifecycle
print('PASS #22 static: 4004 auth-close path invokes logout handling; lifecycle dispatch is separate')
print('LIMIT: static 355.10 bundle trace; no proof of an actual 4004 or of the reporter\'s cause.')
