#!/usr/bin/env python3
"""
Verify the `TelegramXXXXNormalFingerprint` blocks of TelegramFingerprints.kt against an APK's DEX files.

    unzip -o base.apk 'classes*.dex' -d dex_dir
    python3 verify_fingerprints.py dex_dir [Telegram1343]

For every `val <Prefix>...Fingerprint = Fingerprint(definingClass=..., name=..., returnType=...,
parameters=...)` it checks that the owner class exists and EXACTLY ONE method matches. Pure Python,
no dependencies. Only plain (class/name/return/params) fingerprints are checked; filter/custom
fingerprints must be checked by running the patcher.
"""
import os, re, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from dexlib import load_all

here = os.path.dirname(os.path.abspath(__file__))
kt = os.path.join(here, "../../patches/src/main/kotlin/app/template/patches/telegram/TelegramFingerprints.kt")
dex_dir = sys.argv[1]
prefix = sys.argv[2] if len(sys.argv) > 2 else "Telegram134"

src = open(kt, encoding="utf-8").read()
blocks = re.split(r"\n(?=(?:private )?val \w+ = Fingerprint\()", src)
classes = {}
for d in load_all(dex_dir):
    classes.update(d.classes)

bad = 0
total = 0
for b in blocks:
    m = re.match(r"(?:private )?val (\w+) = Fingerprint\(", b)
    if not m or not m.group(1).startswith(prefix):
        continue
    total += 1
    body = b.split("\n\n")[0]
    cls = re.search(r'definingClass = "([^"]+)"', body).group(1).replace("\\$", "$")
    name = re.search(r'\bname = "([^"]+)"', body).group(1)
    ret = re.search(r'returnType = "([^"]+)"', body).group(1).replace("\\$", "$")
    pm = re.search(r"parameters = (?:listOf\(([^)]*)\)|emptyList\(\))", body, re.S)
    params = [p.replace("\\$", "$") for p in re.findall(r'"([^"]+)"', pm.group(1) or "")]
    hits = [x for x in classes.get(cls, []) if x.name == name and x.ret == ret and x.params == params]
    status = "OK " if len(hits) == 1 else "FAIL"
    if len(hits) != 1:
        bad += 1
    print(f"{status} {m.group(1)}: {cls}->{name}({''.join(params)}){ret}  matches={len(hits)}")
print(f"\n{total - bad}/{total} fingerprints resolve uniquely")
sys.exit(1 if bad else 0)
