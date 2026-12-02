#!/usr/bin/env python3
"""Generate GboardRamblerBanglaLexiconData.java from OpenBangla + LibreOffice bn_BD + FrequencyWords.

Sources (all GPL-3.0 compatible; see ATTRIBUTION.md and THIRD-PARTY-NOTICES.md):
- OpenBangla/OpenBangla-Keyboard dictionary.json (GPL-3.0, ~159k Bengali words)
- LibreOffice/dictionaries bn_BD.dic (GPL-2.0+/LGPL/MPL, ~79k Bangladesh Bangla Academy roots)
- HermitDave/FrequencyWords bn_full.txt (MIT / CC-BY-SA OpenSubtitles spoken frequency ranks)
"""
import base64
import gzip
import json
import os
import re
import sys
import unicodedata

BUILD_DIR = "/tmp/bn_lexicon_build"
REPO_ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT_JAVA = os.path.join(
    REPO_ROOT,
    "extensions", "rambler-enhancements", "src", "main", "java",
    "com", "akshaykadam", "pixelboard", "extension", "rambler",
    "GboardRamblerBanglaLexiconData.java",
)
BN_RE = re.compile(r"^[\u0980-\u09ff\u200c\u200d]+$")
CHUNK_SIZE = 48000  # Safely under Java's 65,535-byte constant-pool UTF-8 limit

# Words explicitly excluded from the valid set because they are common ASR/LLM typos
# or deprecated spellings that should always normalize to modern Bangla Academy forms.
EXCLUDED_TYPOS = {
    "শবকিছু", "শবকিছুই", "বুযে", "বুজে", "ভালে", "শুন্দর", "শময়", "শমস্যা",
    "পোষাক", "খুশী", "খাছি", "পাছি", "কিসু", "কিচু", "বাঙ্গলা", "বাংগ্লা",
    "ইংগলিশ", "ইংলীশ", "ওয়টেভার", "ওয়াটেভার", "ফনেটিকস", "ফনেটিক",
}

# High-frequency modern colloquial & loanword forms that are always valid in spoken Bangla
EXTRA_VALID_SPOKEN = [
    "সবকিছুই", "বুঝে", "বুঝি", "বুঝতে", "বুঝলাম", "বুঝবে", "বুঝছে", "বুঝছি",
    "বুঝতেছে", "বুঝতেছি", "বুঝেছে", "বুঝেছি", "ভালো", "ভালোই", "ভালোভাবে",
    "ভালোবাসা", "ভালোবাসি", "সুন্দরভাবে", "সঠিকভাবে", "সহজভাবে", "সম্পূর্ণভাবে",
    "স্বাভাবিকভাবে", "সাধারণভাবে", "ইংলিশ", "ইংলিশে", "বাংলা", "বাংলাতে",
    "হোয়াটেভার", "ফোনেটিকস", "ফোনেটিক", "ক্লিয়ারলি", "আন্ডারস্ট্যান্ড",
    "আন্ডারস্ট্যান্ডস", "আন্ডারস্ট্যান্ডিং", "কোম্পানি", "অফিস", "মিটিং",
    "ক্লিপবোর্ড", "সেটিংস", "ফিচার", "আপডেট", "রিলিজ", "ডিক্টেশন", "স্পেলিং",
    "পুরা", "পুরাটা", "আসতেছে", "আসতেছি", "করতেছে", "করতেছি", "বলতেছে",
    "বলতেছি", "লিখতেছে", "লিখতেছি", "দেখতেছে", "দেখতেছি", "খুশি", "পোশাক",
    "রাইট", "নাও", "সেয়িং", "রিটেন", "শুড", "অ্যাজ", "ওয়েল", "সাপোজড",
    # "জোরে" (loudly / forcefully) is everyday spoken Bangla, yet neither OpenBangla nor
    # bn_BD lists it, while the name "জর্জ" (George) IS listed. Without the adverb the
    # recogniser's out-of-vocabulary repair snaps "জোরে" to the higher-frequency name, so
    # dictation writes "জর্জ" for "জোরে". The root "জোর" is already in the sources; only
    # the locative/adverbial form is missing.
    "জোরে",
]


# --- Productive nominal inflection -----------------------------------------------
# Every source above is a ROOT dictionary: it lists ঘর, রাস্তা, ফোন but not ঘরের,
# রাস্তায়, ফোনটা, দামও. The repair engine's first question is "is this a valid
# word?", so a missing everyday inflection both blocks repair and invites a
# mis-repair, and the spoken corpus cannot fill the gap on its own (most of these
# forms sit below the f >= 25 admission bar or lose the homophone-skeleton race).
# So the inflected surface forms are generated from stems that are already valid.
#
# Stem SELECTION is evidence-driven, never a hand-written word list. A stem is
# expanded only when the spoken corpus already attests an inflected form built on
# it with a NOMINAL-EXCLUSIVE suffix. Bengali spells the locative (-ে) and the
# emphatic (-ও) exactly like finite verb endings (করে, খেয়েছে, বলো), so those are
# deliberately kept OUT of the evidence test: the corpus word খেয়েছে then proves
# nothing about the verb stem খেয়েছ, while ঘরের proves ঘর is a nominal. This is
# what keeps finite verb forms out of the stem set and the generated forms clean.
INFLECTION_EVIDENCE_SUFFIXES = (
    "ের", "র", "টা", "টি", "টার", "টায়", "টির", "টিতে", "টাকে", "টাও", "টাই",
    "কে", "গুলো", "গুলোর", "গুলিতে", "রা", "দের", "েরও",
)

_VOWEL_SIGNS = frozenset(
    "\u09be\u09bf\u09c0\u09c1\u09c2\u09c3\u09c4\u09c7\u09c8\u09cb\u09cc"
)
_INDEPENDENT_VOWELS = frozenset(
    "\u0985\u0986\u0987\u0988\u0989\u098a\u098b\u098f\u0990\u0993\u0994"
)
_HASANTA = "\u09cd"
_ALL_FINALS = frozenset(
    ("cons", "aa", "i", "ii", "e", "o", "vowel", "indv")
)

# (suffix, stem-final classes it may attach to). The alternation is the real
# Bengali morphophonemics, not a blanket append: an া-final stem takes -র/-য়
# (রাস্তার, রাস্তায়), an ি-final stem takes -র/-তে (বাড়ির, বাড়িতে), and only a
# consonant-final stem takes the vowel-initial genitive -ের (ঘরের). Because every
# other suffix starts with a consonant, a generated form can never open with a bare
# vowel sign, stack two vowel signs, or append anything after a hasanta.
_NOMINAL_INFLECTIONS = (
    ("ের", ("cons",)),                       # ঘরের, শেষের, ফোনের
    ("র", ("aa", "i", "ii", "e", "o", "vowel")),  # রাস্তার, বাড়ির, মেয়ের
    ("ে", ("cons",)),                        # ঘরে, অফিসে, শেষে
    ("তে", ("i", "ii")),                     # বাড়িতে, নদীতে
    ("য়", ("aa",)),                         # রাস্তায়, সন্ধ্যায়
    ("টা", _ALL_FINALS),                     # ঘরটা, ফোনটা, রাস্তাটা
    ("ও", _ALL_FINALS),                      # দামও, দুধও, রাস্তাও
    ("কে", ("cons", "aa", "i", "ii", "vowel")),   # দিদিকে, ঘরকে
    ("গুলো", _ALL_FINALS),                   # কলগুলো, ফলগুলো
)
# Longest form worth keeping; the base lexicon itself caps roots at 14.
_MAX_INFLECTED_LEN = 18


def stem_final_class(word):
    """Morphophonemic class of a stem's final character."""
    last = word[-1]
    if last == "\u09be":
        return "aa"
    if last == "\u09bf":
        return "i"
    if last == "\u09c0":
        return "ii"
    if last == "\u09c7":
        return "e"
    if last == "\u09cb":
        return "o"
    if last in _VOWEL_SIGNS:
        return "vowel"
    if last in _INDEPENDENT_VOWELS:
        return "indv"
    return "cons"


def inflectable_stems(valid, freq):
    """Stems already valid AND proven to inflect nominally by the spoken corpus."""
    stems = set()
    for word in freq:
        for suffix in INFLECTION_EVIDENCE_SUFFIXES:
            if len(word) > len(suffix) and word.endswith(suffix):
                stem = word[: -len(suffix)]
                if stem in valid:
                    stems.add(stem)
    return stems


def expand_inflections(valid, freq):
    """Add productive inflected forms of nominally-attested valid stems.

    Deterministic and purely additive: nothing is ever removed or rewritten, and
    the caller unions the result into the valid set.
    """
    added = set()
    for stem in inflectable_stems(valid, freq):
        cls = stem_final_class(stem)
        if stem.endswith(_HASANTA):
            continue  # an appended suffix would strand the hasanta
        for suffix, allowed in _NOMINAL_INFLECTIONS:
            if cls not in allowed:
                continue
            form = stem + suffix
            if len(form) <= _MAX_INFLECTED_LEN:
                added.add(form)
    return added - valid


def load_sources():
    ob_path = os.path.join(BUILD_DIR, "openbangla_dict.json")
    bd_path = os.path.join(BUILD_DIR, "bn_BD.dic")
    fq_path = os.path.join(BUILD_DIR, "bn_freq_full.txt")

    ob = json.load(open(ob_path, encoding="utf-8"))
    ob_words = set()
    for v in ob.values():
        if isinstance(v, list):
            for w in v:
                w = unicodedata.normalize("NFC", w.strip())
                if len(w) >= 2 and BN_RE.match(w):
                    ob_words.add(w)

    bd_words = set()
    deprecated = set()
    for line in open(bd_path, encoding="utf-8", errors="ignore").read().splitlines()[1:]:
        w = line.split("/", 1)[0].strip()
        if not w:
            continue
        if w.startswith("*"):
            deprecated.add(unicodedata.normalize("NFC", w[1:]))
            continue
        w = unicodedata.normalize("NFC", w)
        if len(w) >= 2 and BN_RE.match(w):
            bd_words.add(w)

    freq = {}
    for line in open(fq_path, encoding="utf-8").read().splitlines():
        parts = line.strip().split()
        if len(parts) == 2 and parts[1].isdigit():
            w = unicodedata.normalize("NFC", parts[0])
            if len(w) >= 2 and BN_RE.match(w):
                freq[w] = int(parts[1])

    excluded = {unicodedata.normalize("NFC", x) for x in EXCLUDED_TYPOS} | deprecated
    valid = (ob_words | bd_words) - excluded
    for w in EXTRA_VALID_SPOKEN:
        w = unicodedata.normalize("NFC", w)
        valid.add(w)
        if freq.get(w, 0) < 500:
            freq[w] = 500

    # Also protect genuine high-frequency spoken inflected Bengali words from OpenSubtitles
    # (e.g. "ভাবে", "লিখতে", "বলতেছে") ONLY if they do NOT collide on Level-1 homophone skeleton
    # with any higher-frequency authoritative word (so subtitle typos never enter valid).
    l1_trans = str.maketrans({
        "শ": "স", "ষ": "স", "ণ": "ন", "ী": "ি", "ঈ": "ই",
        "ূ": "ু", "ঊ": "উ", "য": "জ", "ৎ": "ত", "ঙ": "ং",
    })
    def skel1_py(word):
        s = word.replace("\u09a1\u09bc", "র").replace("\u09dc", "র").replace("\u09a2\u09bc", "র").replace("\u09dd", "র")
        s = s.replace("\u09af\u09bc", "\u09df")
        return s.translate(l1_trans).replace("\u0981", "")

    auth_l1_best = {}
    for w in valid:
        k = skel1_py(w)
        f = freq.get(w, 0)
        if k not in auth_l1_best or f > auth_l1_best[k]:
            auth_l1_best[k] = f
    for w, f in freq.items():
        if f >= 25 and w not in excluded and w not in valid:
            k = skel1_py(w)
            if k not in auth_l1_best:
                valid.add(w)

    # Ranked spoken words: authoritative valid words that appear in OpenSubtitles spoken corpus
    spoken_ranked = sorted(
        [w for w in valid if freq.get(w, 0) >= 1],
        key=lambda w: (-freq[w], len(w), w),
    )

    # Lean high-coverage valid set (~55,000 words: all spoken words + core bn_BD roots length <= 14)
    # Loads in <60ms on mobile devices and keeps APK overhead minimal (~180KB gzip).
    lean_valid = set(spoken_ranked)
    for w in bd_words:
        if w not in excluded and 2 <= len(w) <= 14:
            lean_valid.add(w)
    stem_count = len(lean_valid)

    # Everyday inflected forms generated from those roots (see _NOMINAL_INFLECTIONS).
    # Purely additive: lean_valid is a subset of the result by construction.
    inflected = expand_inflections(lean_valid, freq)
    lean_valid |= inflected
    all_sorted = sorted(lean_valid)

    # Prefix-delta encode all_sorted
    prev = ""
    pdelta = []
    for w in all_sorted:
        lcp = 0
        m = min(len(prev), len(w), 60)
        while lcp < m and prev[lcp] == w[lcp]:
            lcp += 1
        pdelta.append(chr(33 + lcp) + w[lcp:])
        prev = w

    spoken_gz = gzip.compress("\n".join(spoken_ranked).encode("utf-8"), compresslevel=9, mtime=0)
    valid_gz = gzip.compress("\n".join(pdelta).encode("utf-8"), compresslevel=9, mtime=0)

    return (
        spoken_ranked,
        all_sorted,
        spoken_gz,
        valid_gz,
        stem_count,
        len(inflected),
    )


def split_b64(raw_bytes):
    b64 = base64.b64encode(raw_bytes).decode("ascii")
    return [b64[i : i + CHUNK_SIZE] for i in range(0, len(b64), CHUNK_SIZE)]


def main():
    spoken_ranked, all_sorted, spoken_gz, valid_gz, stem_count, inflected_count = load_sources()
    spoken_chunks = split_b64(spoken_gz)
    valid_chunks = split_b64(valid_gz)

    lines = [
        "package com.akshaykadam.pixelboard.extension.rambler;",
        "",
        "/**",
        " * Generated compressed Bengali orthography lexicon data.",
        " *",
        f" * <p>Spoken frequency-ranked words: {len(spoken_ranked)} ({len(spoken_gz)} B gzip).</p>",
        f" * <p>All authoritative valid Bengali words: {len(all_sorted)} ({len(valid_gz)} B gzip, prefix-delta),",
        f" * of which {inflected_count} are productive inflected forms generated from {stem_count} stems.</p>",
        " *",
        " * <p>Sources: OpenBangla Keyboard dictionary (GPL-3.0), LibreOffice bn_BD Hunspell dictionary",
        " * (GPL-2.0+/LGPL/MPL), and HermitDave FrequencyWords bn_full (MIT / CC-BY-SA). Generated by",
        " * {@code scripts/build_bangla_lexicon.py}.</p>",
        " */",
        "final class GboardRamblerBanglaLexiconData {",
        "    private GboardRamblerBanglaLexiconData() {}",
        "",
        f"    static final int SPOKEN_COUNT = {len(spoken_ranked)};",
        f"    static final int VALID_COUNT = {len(all_sorted)};",
        "",
        "    static String[] spokenGzipBase64Chunks() {",
        "        return new String[] {",
    ]
    for c in spoken_chunks:
        lines.append(f'            "{c}",')
    lines.append("        };")
    lines.append("    }")
    lines.append("")
    lines.append("    static String[] validDeltaGzipBase64Chunks() {")
    lines.append("        return new String[] {")
    for c in valid_chunks:
        lines.append(f'            "{c}",')
    lines.append("        };")
    lines.append("    }")
    lines.append("}")
    lines.append("")

    with open(OUT_JAVA, "w", encoding="utf-8") as f:
        f.write("\n".join(lines))

    print(
        f"GENERATED {OUT_JAVA}: spoken={len(spoken_ranked)} ({len(spoken_gz)}B gz, {len(spoken_chunks)} chunks), "
        f"valid={len(all_sorted)} ({len(valid_gz)}B gz, {len(valid_chunks)} chunks), "
        f"stems={stem_count} inflected_added={inflected_count} java_size={os.path.getsize(OUT_JAVA)}B"
    )


if __name__ == "__main__":
    main()
