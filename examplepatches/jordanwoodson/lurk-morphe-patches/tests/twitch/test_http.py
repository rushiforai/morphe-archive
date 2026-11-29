#!/usr/bin/env python3
"""Lurk's own HTTP client and Twitch's request paths on it, against a local server (no APK).

cookies: a recording CookieHandler is the process default, as the one Twitch installs is. The emote list, image,
Twitch query, playlist and own-badge requests neither read nor write it and send no Cookie header, twice in a
row, while HttpURLConnection (what those requests used before) does both. framing and proxy check the client
itself: lengths, chunks, gzip, kept and dropped connections, redirects, timeouts, the cleartext rule, a proxy.

It also fails when extension code names HttpURLConnection or URL.openConnection again, since that is what puts
a request on the app's cookie jar.
"""
import re
import sys
from pathlib import Path
sys.dont_write_bytecode = True
sys.path.insert(0, str(Path(__file__).resolve().parents[1] / 'shared'))
sys.path.insert(0, str(Path(__file__).resolve().parent))
from host_java import run, ROOT
from json_double import JSON_DOUBLE
from test_providers import LOADING

# Rumble's Anonymous chat edits a connection Rumble itself made; it opens none.
ALLOWED = {'rumble/RumbleChat.java'}
PLATFORM_CLIENT = re.compile(r'\bHttpURLConnection\b|\bHttpsURLConnection\b(?!\.getDefaultHostnameVerifier)|\.openConnection\s*\(|\bopenStream\s*\(')


def no_platform_client():
    sources = ROOT / 'extensions'
    found = []
    for path in sorted(sources.rglob('*.java')):
        name = path.as_posix().split('/extension/shared/')[-1]
        if name in ALLOWED:
            continue
        for number, line in enumerate(path.read_text().splitlines(), 1):
            code = line.split('//')[0]
            if PLATFORM_CLIENT.search(code) and not code.lstrip().startswith(('*', '/*', 'import ')):
                found.append(f'{name}:{number}: {line.strip()}')
    assert not found, "extension code uses the platform's HTTP client (and with it the app's cookie jar):\n" + '\n'.join(found)
    print("PASS: no extension request goes through the platform's HTTP client")


if __name__ == '__main__':
    no_platform_client()
    run('TwitchHttpProbe', ['twitch/TwitchEmotes.java', 'LurkHttp.java', 'twitch/TwitchThirdParty.java', 'twitch/TwitchImageCache.java',
        'twitch/TwitchContext.java', 'twitch/TwitchEmoteFavorites.java', 'twitch/TwitchBadges.java', 'twitch/TwitchPronouns.java',
        'twitch/TwitchSevenTvBadges.java', 'twitch/TwitchRequest.java'],
        Path(__file__).with_name('TwitchHttpProbe.java').read_text(),
        sys.argv[1:] or ['cookies', 'framing', 'proxy'], extra=LOADING | JSON_DOUBLE)
