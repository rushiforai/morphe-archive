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
    "জেটা", "জেগুলো", "পসন্দ", "আজবে", "আসকে", "বলেস", "রিলিস", "শেজ",
}

# Deprecated / non-standard Bangla Academy spellings (often present only in legacy OpenBangla
# or high-frequency older texts) that must be purged so the LM & repair engine never corrupt
# modern standard Bengali back into deprecated forms (e.g. জরুরি -> জরুরী, দাদির -> দাদীর).
DEPRECATED_BANGLA_ACADEMY = {
    "জরুরী", "সরকারী", "গাড়ী", "বাড়ী", "শাড়ী", "কাহিনী", "শ্রেণী", "ধরণ", "ধারনা",
    "দুরে", "উচিৎ", "জিনিষ", "পুরষ্কার", "নিশ্চই", "ষ্টেশন", "মাষ্টার", "পোষ্ট", "ভুত",
    "বেশী", "দেরী", "বাকী", "নীচে", "চাকরী", "দামী", "রাজী", "বিদেশী", "ডিগ্রী",
    "আসামী", "দাবী", "গরীব", "ডাইনী", "মুরগী", "দাদী", "ঠাণ্ডা", "প্লীজ", "সাক্ষাত",
    "সনাক্ত", "যাবত", "মূহুর্ত", "মুহুর্ত", "অদ্ভূত", "পরিস্কার", "আবিস্কার", "সাধারন",
    "কারন", "দূর্ঘটনা", "দূর্নীতি", "দূর্বল", "ভূল", "তৈরী", "ইংরেজী", "পাখী", "পৃথিবি",
    "ইতিমধ্যে", "জানুয়ারী", "ফেব্রুয়ারী", "লাইব্রেরী", "ডিকশনারী", "কোম্পানী", "ফ্যাক্টরী",
    "সেক্রেটারী", "ডায়রী", "ব্যাটারী", "মেমোরী", "গ্যালারী", "স্টোরী", "ক্যাটাগরী",
    "হিস্টরী", "ইন্ডাস্ট্রী", "এনার্জী", "টেকনোলজী", "পলিসী", "সিকিউরিটী", "কোয়ালিটী",
    "কমিউনিটী", "ইউনিভার্সিটী", "পার্টী", "কপী", "গ্যারান্টী", "স্ক্রীন", "ডেক্সটপ",
    "ব্যাক্তি", "ব্যাক্তিগত", "ব্যাবহার", "ব্যাবহারিক", "ব্যাবসা", "ব্যাবসায়ী",
    "ব্যাবস্থা", "ব্যাবস্থাপনা", "ব্যাথা", "ব্যাতিক্রম", "ব্যাবহৃত", "ব্যাস্ত",
}

_DEPRECATED_SUFFIXES = (
    "গুলো", "গুলা", "গুলোর", "গুলোকে", "গুলোতে", "ভাবেই", "ভাবে",
    "টার", "টির", "টাকে", "টাতে", "টায়", "টা", "টি",
    "তে", "ের", "র", "ে", "য়", "কে", "রা", "দের", "ও", "ই",
)

# Valid minimal semantic pairs where both spellings represent genuinely distinct words
# despite collapsing on strict spelling-variant normalization (ি/ী, ু/ূ, শ/স/ষ, ন/ণ, ৎ/ত, ষ্ট/স্ট, ণ্ড/ন্ড).
DISTINCT_SEMANTIC_ALLOWLIST = {
    "করুন", "করুণ", "আসি", "আশি", "আস", "আশ", "মানি", "মানী", "করবি", "করবী",
    "ভাবিনি", "ভাবিনী", "চাস", "চাষ", "শিট", "সিট", "নিচ", "নীচ", "নিলো", "নীলো",
    "আনব", "আণব", "শেখান", "সেখান", "কিভাবে", "কীভাবে", "কিরকম", "কীরকম",
    "কিসে", "কীসে", "আসিস", "আশিস", "রোস", "রোষ", "সো", "শো", "বেস", "বেশ",
    "বন্দি", "বন্দী", "মুসা", "মূসা", "বানি", "বাণী", "কুল", "কূল", "দিন", "দীন",
    "সুর", "শূর", "সত্য", "সত্ত", "নির", "নীর", "তরি", "তরী", "বিনা", "বীণা",
    "বিষে", "বিশে", "শব", "সব", "শাপ", "সাপ", "শর", "সর", "সাল", "শাল",
    "সোনা", "শোনা", "শোভা", "সোভা", "পাশ", "পাস", "সাড়া", "সারা", "বাড়ি", "বারি",
    "পাড়", "পার", "পড়া", "পরা", "পড়ে", "পরে", "পড়তে", "পরতে", "পাড়ে", "পারে",
    "গড়া", "গরা", "ছাড়া", "জোড়", "জোর", "নাড়া", "নারা", "তাড়া", "তারা",
    "ঘোড়া", "ঘোরা", "ধরা", "ধড়া", "ভরা", "ভড়া", "সরা", "সড়া", "কড়া", "করা",
}

_STRICT_VARIANT_TRANS = str.maketrans({
    "ী": "ি", "ঈ": "ই", "ূ": "ু", "ঊ": "উ",
    "ণ": "ন", "শ": "স", "ষ": "স", "ৎ": "ত",
})


def _strict_spelling_key(word):
    w = unicodedata.normalize("NFC", word)
    w = w.replace("ষ্ট", "স্ট").replace("ণ্ড", "ন্ড")
    return w.translate(_STRICT_VARIANT_TRANS)


def _is_deprecated_surface(word, deprecated_roots):
    if word in deprecated_roots:
        return True
    for suf in _DEPRECATED_SUFFIXES:
        if len(word) > len(suf) + 1 and word.endswith(suf):
            if word[: -len(suf)] in deprecated_roots:
                return True
    return False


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
    # Everyday Bangladeshi spoken pronouns, inflections, verbs & modern Bangla Academy words
    "এগুলো", "এগুলোর", "এগুলোকে", "এগুলোতে", "ওগুলা", "সেগুলা", "সবগুলা", "ভুলগুলা",
    "মেয়েকে", "মেয়েদের", "মেয়েটার", "মেয়েটাকে", "লোকদের", "লোকটি",
    "সরে", "পরতে", "শুকাতে", "বিয়েতে", "ঘুমাই", "ঘুমাব", "ঘুমাবো", "নানু",
    "আত্মীয়রা", "ধরনি", "ঘুরলে", "ঘুরলেই", "রিকশায়", "প্ল্যাটফর্মে", "এগোবে",
    "হেঁটেই", "ডেস্কটপে", "ছাড়াই", "সবসময়ই", "মতোই", "দিয়েই", "নিয়েই",
    "তারাই", "তোমাকেও", "আমাকেও", "রাম্বলার", "রাম্বলারের", "থাকছিলাম", "পাঠাইছি",
    "ইতোমধ্যে", "স্টেশন", "স্টেশনে", "স্টেশনটা", "জরুরি", "সরকারি", "গাড়ি",
    "বাড়ি", "শাড়ি", "কাহিনি", "শ্রেণি", "ধরন", "ধারণা", "দূরে", "উচিত",
    "জিনিস", "পুরস্কার", "নিশ্চয়ই", "ভূত", "বেশি", "দেরি", "বাকি", "নিচে",
    "চাকরি", "দামি", "রাজি", "বিদেশি", "ডিগ্রি", "আসামি", "দাবি", "গরিব",
    "ডাইনি", "মুরগি", "দাদি", "ঠান্ডা", "মুহূর্ত", "অদ্ভুত", "পরিষ্কার",
    "আবিষ্কার", "সাধারণ", "কারণ", "দুর্ঘটনা", "দুর্নীতি", "দুর্বল", "ভুল",
    "তৈরি", "ইংরেজি", "পাখি", "পৃথিবী", "মেঝে", "বলো", "বসো", "করছো",
    "বসি", "দুর্গাপুজো", "পুজোয়", "সবজিওয়ালা", "দইটা",
    "খোলো", "ব্যক্তি", "ব্যক্তিগত", "ব্যবহার", "ব্যবসা", "ব্যবস্থা", "ব্যথা", "ব্যতিক্রম", "ব্যবহৃত", "ব্যস্ত",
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

    deprecated_ba_roots = {unicodedata.normalize("NFC", x) for x in DEPRECATED_BANGLA_ACADEMY}
    allowlist_nfc = {unicodedata.normalize("NFC", x) for x in DISTINCT_SEMANTIC_ALLOWLIST}
    bd_strict_best = {}
    for w in bd_words:
        k = _strict_spelling_key(w)
        f = freq.get(w, 0)
        if k not in bd_strict_best or f > bd_strict_best[k]:
            bd_strict_best[k] = f

    # Systemically purge deprecated Bangla Academy spellings (+ inflections) and
    # OpenBangla-only strict spelling variants when LibreOffice bn_BD already has a
    # matching canonical form at equal or higher spoken frequency (preventing subtitle/dict
    # typos from outranking modern words while keeping distinct high-freq spoken words like বসি/পিন/শেভ).
    clean_ob_words = set()
    ob_variant_rejected = set()
    for w in ob_words:
        if _is_deprecated_surface(w, deprecated_ba_roots):
            ob_variant_rejected.add(w)
            continue
        if w not in bd_words and w not in allowlist_nfc:
            k = _strict_spelling_key(w)
            if k in bd_strict_best and freq.get(w, 0) <= bd_strict_best[k]:
                ob_variant_rejected.add(w)
                continue
        clean_ob_words.add(w)

    clean_bd_words = {w for w in bd_words if not _is_deprecated_surface(w, deprecated_ba_roots)}

    excluded = (
        {unicodedata.normalize("NFC", x) for x in EXCLUDED_TYPOS}
        | deprecated
        | deprecated_ba_roots
        | ob_variant_rejected
    )
    for w in freq:
        if _is_deprecated_surface(w, deprecated_ba_roots):
            excluded.add(w)

    valid = (clean_ob_words | clean_bd_words) - excluded
    for w in EXTRA_VALID_SPOKEN:
        w = unicodedata.normalize("NFC", w)
        if w not in excluded:
            valid.add(w)
            if freq.get(w, 0) < 500:
                freq[w] = 500

    # Systemically admit attested modern -ো colloquial verb forms (e.g. বলো, বসো, করছো, বললো, করবো)
    # when the base consonant-final verb stem (and its -ে form) are already valid, never admitting -্রো.
    for w, f in list(freq.items()):
        if (
            f >= 1
            and len(w) >= 3
            and w.endswith("\u09cb")
            and w not in excluded
            and w not in valid
        ):
            stem = w[:-1]
            if stem.endswith("\u09cd\u09b0"):
                continue
            if stem in valid and ("\u0995" <= stem[-1] <= "\u09b9") and (
                (stem + "\u09c7") in valid
                or stem.endswith(("ছ", "ল", "ব"))
            ):
                valid.add(w)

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

    # Lean high-coverage valid set (~145,000 words: all spoken words + core bn_BD roots length <= 14 + inflections)
    lean_valid = set(spoken_ranked)
    for w in clean_bd_words:
        if w not in excluded and 2 <= len(w) <= 14:
            lean_valid.add(w)
    stem_count = len(lean_valid)

    # Everyday inflected forms generated from those roots (see _NOMINAL_INFLECTIONS).
    # Purely additive: lean_valid is a subset of the result by construction.
    inflected = expand_inflections(lean_valid, freq) - excluded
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
