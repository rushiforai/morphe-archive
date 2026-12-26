#!/usr/bin/env python3
"""Makes emoji-kitchen.bin, the Emoji Kitchen mixes the keyboard knows, from the list behind emoji.supply/kitchen
(by Nicholas Jitkoff, MIT license, see emoji-supply-LICENSE.txt):
https://raw.githubusercontent.com/arfct/emoji-supply/960b5627bb9d6bcae40e342bcb5feeaddd39df4f/docs/kitchen/emojidata.js

    python3 make.py emojidata.js gone.txt ../../patches/src/main/resources/nogoogle-kitchen/emoji-kitchen.bin

gone.txt names the mixes whose pictures Google has taken down since that list was made (checked on 22 December 2026).

Line 1: the emojis, as Google names them in the pictures' addresses. Line 2: the dates in the addresses. Then one byte for
every two emojis (and every emoji with itself), those of emoji 0 first, then 1 with 0 and 1, then 2 with 0 to 2...:
0 if they don't mix, else the date's number from 1, plus 128 if the later emoji comes first in the address."""
import re
import sys

DIGITS = "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ+/"


def number(digits):
    n = 0
    for d in digits:
        n = n * 64 + DIGITS.index(d)
    return n


# window.points = ['2764-fe0f',...]  window.revisions = [20240530,...]  window.pairs = `(revision).(left emoji).(right emoji).
source = open(sys.argv[1]).read()
emojis = re.findall(r"'([^']+)'", re.search(r"window\.points = (.*?)]", source, re.S)[1])
revisions = re.findall(r"\d+", re.search(r"window\.revisions = (.*?)]", source, re.S)[1])
pairs = re.search(r"window\.pairs = `(.*?)`", source, re.S)[1].split()
dates = sorted(revisions)
gone = set(open(sys.argv[2]).read().split())
assert len(dates) < 128
table = bytearray(len(emojis) * (len(emojis) + 1) // 2)
for pair in pairs:
    revision, left, right = map(number, pair.split(".")[:3])
    if f"{emojis[left]}_{emojis[right]}" in gone:
        continue
    first, second = sorted((left, right))
    at = second * (second + 1) // 2 + first
    assert table[at] == 0, pair
    table[at] = dates.index(revisions[revision]) + 1 + (128 if left > right else 0)
names = ["-".join("u" + c for c in e.split("-")) for e in emojis]
with open(sys.argv[3], "wb") as out:
    out.write(" ".join(names).encode() + b"\n" + " ".join(dates).encode() + b"\n" + table)
print(f"{len(emojis)} emojis, {len(table) - table.count(0)} mixes, newest {dates[-1]}")
