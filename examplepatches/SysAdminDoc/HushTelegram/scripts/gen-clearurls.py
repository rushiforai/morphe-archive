"""Turn the bundled ClearURLs rule list into the Java class the extension carries.

usage: py -3.13 -I scripts/gen-clearurls.py

Reads extensions/telegram/src/main/clearurls/data.min.json, the ClearURLs project's rule list
(https://gitlab.com/ClearURLs/rules, LGPL-3.0), and writes it minified into ClearUrlsData.java as
pieces short enough for one Java string each. The list is never downloaded by the app; to update it,
replace data.min.json with a newer upstream copy, set COMMIT below to that upstream commit, run this
and the ClearUrls tests, and note the commit in provenance.json.

linksheet-instagram.json beside it goes in after the ClearURLs providers: what LinkSheet's fork
(https://github.com/LinkSheet/ClearURLs-Rules, LGPL-3.0) removes from Instagram links and ClearURLs'
own list doesn't, written in the same format. When that fork changes extensions/instagram.json,
bring the change over by hand and set LINKSHEET_COMMIT.
"""
import json
import os
import sys

COMMIT = "7c30a16c37c13526bd43eead3135459e79975585"
LINKSHEET_COMMIT = "771adb4d48491726488c80c2a8c50b71bb95b9cf"
PIECE = 16000

root = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
source = os.path.join(root, "extensions", "telegram", "src", "main", "clearurls", "data.min.json")
extra = os.path.join(os.path.dirname(source), "linksheet-instagram.json")
target = os.path.join(root, "extensions", "telegram", "src", "main", "java", "app", "hushtelegram", "extension",
                      "telegram", "misc", "ClearUrlsData.java")

data = json.load(open(source, encoding="utf-8"))
providers = data.get("providers")
if not isinstance(providers, dict) or not providers:
    sys.exit("data.min.json has no providers")
added = json.load(open(extra, encoding="utf-8")).get("providers")
if not added or any(name in providers for name in added):
    sys.exit("linksheet-instagram.json has no providers, or one data.min.json already has")
providers.update(added)
text = json.dumps(data, separators=(",", ":"), ensure_ascii=True)


def java(piece):
    return '"' + piece.replace("\\", "\\\\").replace('"', '\\"') + '"'


pieces = [text[i:i + PIECE] for i in range(0, len(text), PIECE)]
lines = [
    "/*",
    " * Copyright 2026 HushTelegram contributors",
    " * https://github.com/SysAdminDoc/HushTelegram",
    " *",
    " * Rule list from https://gitlab.com/ClearURLs/rules (LGPL-3.0, the ClearURLs project), data.min.json",
    " * at " + COMMIT + ", then the Instagram rules of",
    " * https://github.com/LinkSheet/ClearURLs-Rules (LGPL-3.0, the LinkSheet project), extensions/instagram.json",
    " * at " + LINKSHEET_COMMIT + ", rewritten in the same format.",
    " * Written by scripts/gen-clearurls.py; change the lists there, not here.",
    " */",
    "package app.hushtelegram.extension.telegram.misc;",
    "",
    "/**",
    " * The ClearURLs rule list (https://gitlab.com/ClearURLs/rules, LGPL-3.0): which sites' links carry",
    " * which tracking tags, and which links only redirect. LinkSheet's rules for Instagram's share tags",
    " * (https://github.com/LinkSheet/ClearURLs-Rules, LGPL-3.0) follow it as a provider of their own. It",
    " * ships inside the patched app and is never downloaded. Read by {@link ClearUrls}.",
    " */",
    "final class ClearUrlsData {",
    "    private ClearUrlsData() {}",
    "",
    "    /** The upstream commit the list was taken at. */",
    '    static final String COMMIT = "' + COMMIT + '";',
    "",
    "    /** The LinkSheet commit its Instagram rules were read at. */",
    '    static final String LINKSHEET_COMMIT = "' + LINKSHEET_COMMIT + '";',
    "",
    "    /** How many providers the list has. */",
    "    static final int PROVIDERS = " + str(len(providers)) + ";",
    "",
    "    /** The list as JSON, minified. */",
    "    static String json() {",
    "        StringBuilder json = new StringBuilder(" + str(len(text)) + ");",
    "        for (String piece : PIECES) json.append(piece);",
    "        return json.toString();",
    "    }",
    "",
    "    private static final String[] PIECES = {",
]
for i, piece in enumerate(pieces):
    lines.append("        " + java(piece) + ("," if i < len(pieces) - 1 else ""))
lines += ["    };", "}", ""]
open(target, "w", encoding="utf-8", newline="\n").write("\n".join(lines))
print(f"wrote {len(providers)} providers in {len(pieces)} pieces ({len(text)} characters)")
