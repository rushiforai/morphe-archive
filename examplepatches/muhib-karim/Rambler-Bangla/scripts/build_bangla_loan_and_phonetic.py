#!/usr/bin/env python3
"""Builds Rambler Bangla's offline English->Bengali Loanword Table and Shift-Free Banglish Dictionary.

Sources (credited in ATTRIBUTION.md & THIRD-PARTY-NOTICES.md):
  - AI4Bharat Aksharantar Bengali (ben.zip, CC-BY-4.0)
  - HermitDave FrequencyWords en_50k & bn_50k (MIT / CC-BY-SA)
  - OpenBangla (GPL-3.0) + LibreOffice bn_BD valid lexicon + cleaned CMUdict fallback
"""
from __future__ import annotations

import collections
import json
import os
import pathlib
import sys
import urllib.request
import zipfile

_HERE = str(pathlib.Path(__file__).resolve().parent)
if _HERE not in sys.path:
    sys.path.insert(0, _HERE)

from ml_java_emit import (  # noqa: E402
    JAVA_DIR,
    LEXICON_JAVA,
    REPO,
    b64_chunks,
    emit_java_data_class,
    gzip_bytes,
    is_clean_bn_word,
    levenshtein as _levenshtein,
    load_english_words_java,
    load_tier1_banglish_java,
    load_valid_lexicon,
    nfc,
)

WORK = pathlib.Path("/tmp/xlit_work")

_ED_FIXES = (
    ("শট", "শড"), ("চট", "চড"), ("ফট", "ফড"), ("সট", "সড"),
    ("পট", "পড"), ("কট", "কড"), ("ক্সট", "ক্সড"), ("ষ্ট", "শড"),
    ("শ্ট", "শড"), ("চ্ট", "চড"), ("ফ্ট", "ফড"), ("স্ট", "সড"),
)
_ACADEMY_Y_WORDS = frozenset({
    "february", "january", "dictionary", "company", "battery", "gallery", "memory", "factory",
    "category", "history", "industry", "security", "quality", "community", "university", "library",
    "diary", "story", "energy", "technology", "policy", "country", "party", "copy", "referee",
})
_PRONOUNCED_E_ALLOW = frozenset({
    "cafe", "resume", "recipe", "karate", "finale", "apache", "forte", "adobe", "sesame", "maybe",
    "nike", "acne", "chile", "hyperbole", "catastrophe", "apostrophe", "epitome", "karaoke",
    "guacamole", "coyote",
})
_VCHARS = frozenset("ািীুূৃেৈোৌঅআইঈউঊএঐওঔ\u09df")
_INIT_MAP = {
    **dict.fromkeys("কখগঘ", "K"), **dict.fromkeys("চছজঝয", "C"), **dict.fromkeys("টঠডঢতথদধ", "T"),
    **dict.fromkeys("পফবভ", "P"), **dict.fromkeys("নণ", "N"), "ম": "M", **dict.fromkeys("রড়ঢ়", "R"),
    "ল": "L", **dict.fromkeys("শষস", "S"), "হ": "H", **dict.fromkeys("অআইঈউঊএঐওঔ\u09df", "V"),
}
_CONS_MAP = {
    **dict.fromkeys("কখ", "K"), **dict.fromkeys("গঘ", "G"), **dict.fromkeys("চছ", "C"),
    **dict.fromkeys("জঝয", "J"), **dict.fromkeys("টঠতথৎ", "T"), **dict.fromkeys("ডঢদধ", "D"),
    **dict.fromkeys("পফ", "P"), **dict.fromkeys("বভ", "B"), **dict.fromkeys("নণঙং", "N"),
    "ম": "M", "র": "R", "ল": "L", **dict.fromkeys("শষস", "S"), "হ": "H",
}
_NATIVE_BN_HIJACK_BLOCK = frozenset({
    "গত", "মত", "এটি", "এসে", "ফেলে", "গেল", "কাজ", "জানেন", "ব্যবহার", "আগ্রহী",
    "গণ", "ভায়া", "বহির্গত", "সাইফ", "নেড", "রউফ", "লগিং", "আমার", "তোমার",
    "করে", "হবে", "আছে", "ছিল", "থেকে", "জন্য", "কিছু", "কিন্তু", "তাই", "এখন",
    "বারি", "জর্জ", "ডিন", "সাব", "নেম",
})
_BN_BLOCK = frozenset({
    "ami", "tumi", "apni", "kintu", "ekhon", "tokhon", "amar", "tomar", "taka", "bhalo", "valo",
    "kotha", "kaj", "din", "rat", "bar", "ek", "dui", "tin", "char", "pach", "na", "ha", "ki",
    "ke", "se", "je", "ta", "te", "to", "ar", "ba", "o", "e", "i", "ma", "baba", "dada", "mama",
    "chacha", "kaka", "bhai", "bon", "desh", "gram", "bangla", "dhaka", "kolkata", "shob", "sob",
    "mon", "gan", "dan", "jan", "man", "kan", "pan", "tan", "van", "ban", "ran", "san", "kal",
    "bal", "gal", "jal", "mal", "pal", "sal", "tal", "hal", "lal", "chal", "dal", "bhat", "hat",
    "sat", "mat", "pat", "bat", "kat", "gat", "nat", "tat", "kom", "dom", "jom", "nom", "rom",
    "som", "tom", "bor", "cor", "dor", "gor", "hor", "jor", "kor", "mor", "nor", "por", "sor",
    "tor", "age", "ore", "hobe", "ache", "mas", "doi", "dei", "kara", "nie", "ei", "oi", "ni",
    "koto", "asa", "jana", "mara", "bos", "hao", "qi", "amor", "neu", "chilo", "koro", "bolo",
    "cholo", "dekho", "shono", "khao", "jao", "dao", "nao",
})
_ROM_INIT_GROUPS = {
    **dict.fromkeys("aeiou", {"V"}), "y": {"V", "C"}, **dict.fromkeys("kqg", {"K"}),
    "c": {"K", "C", "S"}, "j": {"C"}, "z": {"C"}, "t": {"T"}, "d": {"T"},
    **dict.fromkeys("pfbv", {"P"}), "m": {"M"}, "n": {"N"}, "r": {"R"}, "l": {"L"},
    "s": {"S"}, "h": {"H"}, "w": {"V", "P", "H"}, "x": {"V", "K", "C", "S"},
}

LOAN_OVERRIDES = {
    "allah": "আল্লাহ", "not": "নট", "are": "আর", "hundred": "হান্ড্রেড", "thousand": "থাউজ্যান্ড",
    "million": "মিলিয়ন", "typed": "টাইপড", "numbers": "নাম্বারস", "number": "নাম্বার",
    "accurately": "অ্যাকিউরেটলি", "accurate": "অ্যাকিউরেট", "fluency": "ফ্লুয়েন্সি", "more": "মোর",
    "four": "ফোর", "even": "ইভেন", "support": "সাপোর্ট", "supports": "সাপোর্টস", "supported": "সাপোর্টেড",
    "onto": "অনটু", "output": "আউটপুট", "outputs": "আউটপুটস", "use": "ইউজ", "rambler": "রাম্বলার",
    "ramblers": "রাম্বলারস", "keyboard": "কিবোর্ড", "keyboards": "কিবোর্ডস", "profile": "প্রোফাইল",
    "career": "ক্যারিয়ার", "target": "টার্গেট", "star": "স্টার", "stars": "স্টারস", "block": "ব্লক",
    "mix": "মিক্স", "pronunciation": "প্রোনাউন্সিয়েশন", "interesting": "ইন্টারেস্টিং",
    "interestingly": "ইন্টারেস্টিংলি", "proper": "প্রপার", "properly": "প্রপারলি", "percent": "পার্সেন্ট",
    "percentage": "পার্সেন্টেজ", "solution": "সল্যুশন", "solutions": "সল্যুশনস",
    "appropriate": "অ্যাপ্রোপ্রিয়েট", "excellent": "এক্সিলেন্ট", "age": "এজ", "door": "ডোর", "core": "কোর",
    "gate": "গেট", "fire": "ফায়ার", "ago": "অ্যাগো", "before": "বিফোর", "here": "হিয়ার", "there": "দেয়ার",
    "where": "হোয়ার", "hour": "আওয়ার", "hours": "আওয়ার্স", "year": "ইয়ার", "years": "ইয়ার্স",
    "foolproof": "ফুলপ্রুফ", "colab": "কোল্যাব", "openai": "ওপেনএআই", "chatgpt": "চ্যাটজিপিটি",
    "whatsapp": "হোয়াটসঅ্যাপ", "release": "রিলিজ", "released": "রিলিজড", "touchscreen": "টাচস্ক্রিন",
    "touchpad": "টাচপ্যাড", "notepad": "নোটপ্যাড", "wordpad": "ওয়ার্ডপ্যাড", "scrollbar": "স্ক্রলবার",
    "backspace": "ব্যাকস্পেস", "harddisk": "হার্ডডিস্ক", "postpaid": "পোস্টপেইড", "taskbar": "টাস্কবার",
    "textbox": "টেক্সটবক্স", "unicode": "ইউনিকোড", "resize": "রিসাইজ", "flyover": "ফ্লাইওভার",
    "photocopy": "ফটোকপি", "letterhead": "লেটারহেড", "frontpage": "ফ্রন্টপেজ", "windscreen": "উইন্ডস্ক্রিন",
    "heatsink": "হিটসিংক", "firewire": "ফায়ারওয়্যার", "directx": "ডাইরেক্টএক্স",
    "get": "গেট", "said": "সেইড", "need": "নিড", "needs": "নিডস", "push": "পুশ", "pushed": "পুশড",
    "agree": "অ্যাগ্রি", "agreed": "অ্যাগ্রিড", "buy": "বাই", "brought": "ব্রট", "genuine": "জেনুইন",
    "gone": "গন", "rough": "রাফ", "eighty": "এইটি", "met": "মেট", "meta": "মেটা", "login": "লগইন",
    "logout": "লগআউট", "signin": "সাইনইন", "signup": "সাইনআপ", "cause": "কজ", "essay": "এসেই",
    "flee": "ফ্লি", "gale": "গেইল", "behaviour": "বিহেভিয়ার", "behavior": "বিহেভিয়ার",
    "appears": "অ্যাপিয়ারস", "appear": "অ্যাপিয়ার", "cleared": "ক্লিয়ার্ড", "crashed": "ক্র্যাশড",
    "cached": "ক্যাশড", "gboard": "জিবোর্ড", "ready": "রেডি", "neural": "নিউরাল", "draw": "ড্র",
    "launch": "লঞ্চ", "bundle": "বান্ডল", "active": "অ্যাক্টিভ", "service": "সার্ভিস", "widget": "উইজেট",
    "quick": "কুইক", "unique": "ইউনিক", "embed": "এমবেড", "align": "অ্যালাইন", "codes": "কোডস",
    "bytes": "বাইটস", "files": "ফাইলস", "coder": "কোডার", "careful": "কেয়ারফুল", "pagination": "প্যাজিনেশন",
    "was": "ওয়াজ", "has": "হ্যাজ", "does": "ডাজ", "goes": "গোজ", "says": "সেজ", "days": "ডেজ",
    "ways": "ওয়েজ", "pays": "পেজ", "shows": "শোজ", "knows": "নোজ", "shoes": "শুজ", "key": "কি",
    "array": "অ্যারে", "arrays": "অ্যারেস", "pour": "পোর", "teen": "টিন", "cain": "কেইন", "cane": "কেইন",
    "kane": "কেইন", "corps": "কোর", "cory": "কোরি", "gunn": "গান", "niche": "নিশ", "aka": "একেএ",
    "mane": "মেইন", "hobo": "হোবো", "seeks": "সিক্স", "treaty": "ট্রিটি", "cynical": "সিনিক্যাল",
    "defeat": "ডিফিট", "deeper": "ডিপার", "barber": "বার্বার", "parser": "পার্সার", "sober": "সোবার",
    "shit": "শিট", "shorter": "শর্টার", "toil": "টয়েল", "chaser": "চেসার", "sake": "সেক", "omit": "ওমিট",
    "pet": "পেট", "bed": "বেড", "hit": "হিট", "id": "আইডি", "ditto": "ডিটো", "deep": "ডিপ", "dip": "ডিপ",
    "storey": "স্টোরি", "moto": "মোটো", "seo": "এসইও", "uk": "ইউকে", "messiah": "মেসায়া", "fife": "ফাইফ",
    "mana": "মানা", "cross": "ক্রস", "tree": "ট্রি", "spree": "স্প্রি", "tools": "টুলস", "trash": "ট্র্যাশ",
    "trio": "ট্রিও", "past": "পাস্ট", "pasta": "পাস্তা", "stack": "স্ট্যাক", "grass": "গ্রাস", "sort": "সর্ট",
    "sock": "সক", "suit": "সুট", "farm": "ফার্ম", "pharma": "ফার্মা", "held": "হেল্ড", "flute": "ফ্লুট",
    "lane": "লেইন", "scare": "স্কেয়ার", "scared": "স্কেয়ার্ড", "tame": "টেইম", "tome": "টোম",
    "feast": "ফিস্ট", "lease": "লিজ", "crap": "ক্র্যাপ", "rookie": "রুকি", "spook": "স্পুক", "jeez": "জিজ",
    "redeem": "রিডিম", "misty": "মিস্টি", "rot": "রট", "goods": "গুডস", "material": "মেটিরিয়াল",
    "subscribed": "সাবস্ক্রাইবড", "tariffs": "ট্যারিফস", "donors": "ডোনারস", "elevated": "এলিভেটেড",
    "grinding": "গ্রাইন্ডিং", "affordable": "অ্যাফোর্ডেবল", "rafting": "রাফটিং", "ruined": "রুইন্ড",
    "shady": "শেডি", "licensee": "লাইসেন্সি", "perfect": "পারফেক্ট", "if": "ইফ", "save": "সেভ",
    "saved": "সেভড", "saving": "সেভিং", "git": "গিট", "repo": "রেপো", "standup": "স্ট্যান্ডআপ",
    "append": "অ্যাপেন্ড", "mobile": "মোবাইল", "bake": "বেক", "bits": "বিটস", "bets": "বেটস",
    "aims": "এইমস", "pea": "পি", "ions": "আয়নস", "ifs": "ইফস", "unable": "আনএবল", "equation": "ইকুয়েশন",
}

BANGLISH_OVERRIDES = {
    "pare": "পারে", "paare": "পারে", "lekha": "লেখা", "lekhar": "লেখার", "lekhe": "লেখে",
    "sobsomoy": "সবসময়", "sabsamoy": "সবসময়", "sabsamai": "সবসময়", "sabsamoi": "সবসময়",
    "sabsomai": "সবসময়", "shobsomoy": "সবসময়", "sab": "সব", "sob": "সব", "shob": "সব",
    "lokjon": "লোকজন", "lokzon": "লোকজন", "likhchilam": "লিখছিলাম", "likhechilam": "লিখেছিলাম",
    "likhtesi": "লিখতেছি", "likhtechi": "লিখতেছি", "likhchi": "লিখছি", "likhsi": "লিখছি",
    "likhlam": "লিখলাম", "jono": "জন্য", "jonno": "জন্য", "jonne": "জন্যে", "banan": "বানান",
    "bananta": "বানানটা", "paishi": "পাইছি", "paisi": "পাইছি", "peyechi": "পেয়েছি", "asha": "আসা",
    "ashbe": "আসবে", "asbe": "আসবে", "ante": "আনতে", "mishaye": "মিশায়ে", "mishay": "মিশায়",
    "bujhos": "বুঝস", "allahr": "আল্লাহর", "ramlar": "রাম্বলার", "ramlarer": "রাম্বলারের",
    "chagol": "ছাগল", "boroboro": "বড়বড়", "armodhe": "এরমধ্যে", "bollybud": "বলিউড",
    "bollywood": "বলিউড", "etate": "এটাতে", "otate": "ওটাতে", "setate": "সেটাতে", "shetate": "সেটাতে",
    "naam": "নাম", "naame": "নামে", "namey": "নামে", "onek": "অনেক", "ajk": "আজকে", "koro": "করো",
    "bolo": "বলো", "boso": "বসো", "acho": "আছো", "eshecho": "এসেছো", "korecho": "করেছো",
    "bolecho": "বলেছো", "gecho": "গেছো", "pathaiyechi": "পাঠিয়েছি", "pathaichi": "পাঠাইছি",
    "shono": "শোনো", "dekho": "দেখো", "rakho": "রাখো", "thako": "থাকো", "jano": "জানো",
    "cheno": "চেনো", "ashepashe": "আশেপাশে", "kholo": "খোলো", "mash": "মাস", "poush": "পৌষ",
    "falgun": "ফাল্গুন", "falgoon": "ফাল্গুন", "choitro": "চৈত্র", "choitra": "চৈত্র",
    "boisakh": "বৈশাখ", "boishakh": "বৈশাখ", "jyoisth": "জ্যৈষ্ঠ", "joistho": "জ্যৈষ্ঠ",
    "jyoishtho": "জ্যৈষ্ঠ", "asar": "আষাঢ়", "ashar": "আষাঢ়", "shrabon": "শ্রাবণ", "srabon": "শ্রাবণ",
    "bhadro": "ভাদ্র", "bhodro": "ভদ্র", "aswin": "আশ্বিন", "ashwin": "আশ্বিন", "kartik": "কার্তিক",
    "agrohayan": "অগ্রহায়ণ", "ogrohayon": "অগ্রহায়ণ", "magh": "মাঘ", "diyechi": "দিয়েছি",
    "diyecho": "দিয়েছো", "diyeche": "দিয়েছে", "korechi": "করেছি", "koreche": "করেছে",
    "bolechi": "বলেছি", "boleche": "বলেছে", "niyechi": "নিয়েছি", "niyeche": "নিয়েছে",
    "giyechi": "গিয়েছি", "giyeche": "গিয়েছে", "kheyechi": "খেয়েছি", "kheyeche": "খেয়েছে",
    "dekhechi": "দেখেছি", "dekheche": "দেখেছে", "shunechi": "শুনেছি", "shuneche": "শুনেছে",
    "mota": "মোটা",
}


def fetch(url: str, dest: pathlib.Path) -> pathlib.Path:
    if dest.exists() and dest.stat().st_size > 1000:
        return dest
    dest.parent.mkdir(parents=True, exist_ok=True)
    part = dest.with_suffix(dest.suffix + ".part")
    req = urllib.request.Request(url, headers={"User-Agent": "RamblerBangla/40.17.0"})
    try:
        with urllib.request.urlopen(req, timeout=120) as r, open(part, "wb") as f:
            while chunk := r.read(262144):
                f.write(chunk)
        os.replace(part, dest)
    except BaseException:
        part.unlink(missing_ok=True)
        raise
    return dest


def decode_lexicon_valid() -> set[str]:
    return load_valid_lexicon(LEXICON_JAVA)


def is_clean_bn(w: str) -> bool:
    return is_clean_bn_word(w, min_len=2, max_len=0, allow_hyphen=True, strict_hasanta=False)


def clean_cmu(lo: str, bn: str) -> str:
    s = nfc(bn)
    if (lo.startswith("under") or (lo.startswith("un") and len(lo) >= 4)) and s.startswith("অ") and not s.startswith("অ্যা"):
        s = "আ" + s[1:]
    if lo.startswith("up") and len(lo) >= 4 and s.startswith("অপ"):
        s = "আপ" + s[2:]
    if lo.startswith("multi") and s.startswith("মল্টি"):
        s = "মাল্টি" + s[5:]
    if lo.startswith("exp") and s.startswith("ইক্স্প"):
        s = "এক্সপ" + s[6:]
    s = s.replace("ির্লি", "িয়ারলি").replace("াইঅন্ট", "ায়েন্ট").replace("ন্চওয়", "নচুয়া")
    if any(g in lo for g in ("ear", "eer", "ier")):
        s = s.replace("ির্স", "িয়ারস").replace("ির্ড", "িয়ার্ড").replace("ির্ল", "িয়ার্ল")
    if lo.endswith("ed") and len(s) >= 3 and not lo.endswith(("sted", "fted", "cted", "pted")):
        for bad_ed, good_ed in _ED_FIXES:
            if s.endswith(bad_ed):
                s = s[:-len(bad_ed)] + good_ed
                break
    for en_suf, bn_suf, repl in (
        ("body", "বোডি", "বডি"), ("one", "ওয়ন", "ওয়ান"),
        ("ted", "টিড", "টেড"), ("ted", "্টড", "্টেড"), ("ded", "ডিড", "ডেড"), ("ded", "্ডড", "্ডেড"),
        (("nce", "nse"), "নস", "ন্স"), (("ear", "eer"), "ির", "িয়ার"),
        ("board", "বর্ড", "বোর্ড"), ("ped", "প্ট", "প্ড"), ("ked", "ক্ট", "ক্ড"),
    ):
        if lo.endswith(en_suf) and s.endswith(bn_suf):
            s = s[:-len(bn_suf)] + repl
    if lo.endswith(("tion", "tions", "sion", "sions")) and "শান" in s:
        s = s.replace("শান", "শন")
    if lo.endswith("y") and s.endswith("ী") and lo in _ACADEMY_Y_WORDS:
        s = s[:-1] + "ি"
    if "oi" in lo or "oy" in lo:
        s = s.replace("য়স", "য়েস").replace("য়ন্ট", "য়েন্ট")
    s = s.replace("ক্স্চ", "ক্সচ").replace("ক্স্ট", "ক্সট").replace("ম্প্লি", "ম্পলি").replace("ন্জ", "ঞ্জ")
    if s.endswith("জজ"):
        s = s[:-2] + "জেস"
    elif s.endswith("সজ") and lo.endswith("ses"):
        s = s[:-2] + "সেস"
    if lo.endswith("s") and not lo.endswith(("ss", "se", "ze", "ge", "ges", "ays", "eys", "oys")) and s.endswith("র্জ") and len(s) >= 3:
        s = s[:-1] + "স"
    if (lo.endswith("s") and not lo.endswith(("ss", "se", "ze", "ge", "ges", "zes", "ses", "ays", "eys", "oys", "ies"))
            and s.endswith("জ") and len(s) >= 2 and s[-2] in "ডংনমলবগরভদটকপ"):
        s = s[:-1] + "স"
    if lo.startswith("number"):
        s = s.replace("নামবার", "নাম্বার")
    s = s.replace("আউআ", "আওয়া")
    if lo.endswith(("ire", "ires", "ired")):
        s = s.replace("াইআর", "ায়ার").replace("াইর", "ায়ার")

    def _is_vowel_at(idx: int) -> bool:
        return idx >= 0 and (s[idx] in _VCHARS or (idx >= 1 and s[idx - 1 : idx + 1] == "\u09af\u09bc"))

    if lo.endswith(("ore", "oor")) and s.endswith("র") and len(s) >= 2 and not _is_vowel_at(len(s) - 2):
        s = s[:-1] + "োর"
    elif lo.endswith(("ores", "oors")) and s.endswith(("র্জ", "র্স")) and len(s) >= 4 and not _is_vowel_at(len(s) - 4):
        s = s[:-3] + "োরস"
    return s


def emit_chunked_java(out_path: pathlib.Path, cls_name: str, doc: str, payload: str, count: int) -> tuple[int, int]:
    gz = gzip_bytes(payload.encode("utf-8"))
    chunks = b64_chunks(gz)
    emit_java_data_class(
        out_path,
        class_name=cls_name,
        doc_lines=[
            doc, f"Entries: {count} ({len(gz)} bytes gzip, {len(chunks)} chunks).",
            "Generated by scripts/build_bangla_loan_and_phonetic.py.",
        ],
        constants=[f"static final int ENTRY_COUNT = {count};"],
        chunk_blocks=[("static String[] gzipBase64Chunks() {", chunks, False)],
    )
    return len(gz), len(chunks)


def _bn_init_group(s: str) -> str:
    if not s:
        return ""
    if s.startswith(("\u09a1\u09bc", "\u09a2\u09bc")):
        return "R"
    if s.startswith("\u09af\u09bc"):
        return "V"
    return _INIT_MAP.get(s[0], s[0])


def _bn_consonant_skeleton(s: str) -> str:
    s = nfc(s).replace("\u09a1\u09bc", "র").replace("\u09dc", "র").replace("\u09a2\u09bc", "র").replace("\u09dd", "র").replace("\u09af\u09bc", "")
    return "".join(_CONS_MAP[ch] for ch in s if ch in _CONS_MAP)


def _load_rank_map(path: pathlib.Path, *, ascii_alpha: bool = False) -> dict[str, int]:
    ranks: dict[str, int] = {}
    with open(path, encoding="utf-8") as f:
        for idx, line in enumerate(f, 1):
            parts = line.strip().split()
            if not parts:
                continue
            if ascii_alpha:
                if parts[0].isalpha() and parts[0].isascii():
                    ranks.setdefault(parts[0].lower(), idx)
            else:
                ranks.setdefault(nfc(parts[0]), idx)
    return ranks


def main():
    WORK.mkdir(parents=True, exist_ok=True)
    ak_zip = fetch("https://huggingface.co/datasets/ai4bharat/Aksharantar/resolve/main/ben.zip", WORK / "ben.zip")
    en_freq_path = fetch("https://raw.githubusercontent.com/hermitdave/FrequencyWords/master/content/2018/en/en_50k.txt", WORK / "en_50k.txt")
    bn_freq_path = fetch("https://raw.githubusercontent.com/hermitdave/FrequencyWords/master/content/2018/bn/bn_50k.txt", WORK / "bn_50k.txt")

    valid_bn = decode_lexicon_valid()
    print(f"Loaded authoritative valid_bn: {len(valid_bn)}", flush=True)
    bn_rank = _load_rank_map(bn_freq_path)
    en_rank = _load_rank_map(en_freq_path, ascii_alpha=True)
    en_dict = {w for w in load_english_words_java(JAVA_DIR / "GboardRamblerEnglishWords.java") if w.isalpha() and w.isascii()}
    _ = load_tier1_banglish_java(JAVA_DIR / "GboardRamblerTier1.java")

    cmu_table = {}
    for line in (REPO / "data/loanspell/loan-table.tsv").read_text(encoding="utf-8").splitlines():
        parts = line.split("\t")
        if len(parts) == 2 and parts[0].isascii() and parts[0].isalpha():
            cmu_table[parts[0].lower()] = nfc(parts[1].strip())

    ak_raw: dict[str, collections.Counter] = collections.defaultdict(collections.Counter)
    with zipfile.ZipFile(ak_zip) as z:
        for name in z.namelist():
            if not name.endswith(".json"):
                continue
            with z.open(name) as f:
                for line in f:
                    row = json.loads(line)
                    rom = row.get("english word", "").strip().lower()
                    nat = nfc(row.get("native word", "").strip())
                    src = row.get("source", "")
                    if rom and rom.isascii() and rom.isalpha() and len(rom) >= 2 and is_clean_bn(nat) and "-" not in nat:
                        ak_raw[rom][nat] += 5 if src in ("Dakshina", "Aksharantar", "Human") else (3 if "Wiki" in src else 1)

    def score_en(en: str, nat: str, raw_wt: int, cmu_cand: str | None) -> int:
        s = raw_wt * 10 + (5 if nat in valid_bn and bn_rank.get(nat, 999999) > 5000 else 0)
        if en.startswith("th") and nat[0] in "টঠডঢ" and en not in ("thakur", "thames", "thom", "thomson", "thomas", "thailand", "thai"):
            s -= 140
        for pref, allowed_init in (("sh", "শসষ"), (("ph", "f"), "ফপভএ"), ("v", "ভব"), ("wh", "হওউ"), ("z", "জযঝ")):
            if en.startswith(pref) and nat[0] not in allowed_init:
                s -= 120
        if "\u0981" in nat:
            s -= 100
        if cmu_cand:
            g_nat, g_cmu = _bn_init_group(nat), _bn_init_group(cmu_cand)
            if g_nat != g_cmu and {g_nat, g_cmu} not in ({"H", "V"}, {"C", "S"}):
                s -= 150
            sk_cmu = _bn_consonant_skeleton(cmu_cand)
            sk_dist = _levenshtein(_bn_consonant_skeleton(nat), sk_cmu)
            s += 15 if sk_dist == 0 else (-15 if sk_dist == 1 and len(sk_cmu) >= 3 else -220)
            if "th" not in en and sum(ch in "তদৎ" for ch in nat) > sum(ch in "তদৎ" for ch in cmu_cand):
                s -= 200
            if en.endswith("er") and nat.endswith("ের") and not cmu_cand.endswith("ের"):
                s -= 220
            if nat != cmu_cand and (nat in _NATIVE_BN_HIJACK_BLOCK or bn_rank.get(nat, 999999) <= 5000):
                if sk_dist >= 1 or _levenshtein(nat, cmu_cand) >= 2:
                    s -= 220
        elif nat in _NATIVE_BN_HIJACK_BLOCK:
            s -= 220

        if not en.endswith("s") and nat.endswith(("স", "সেস", "গুলো")) and not en.endswith(("ce", "se", "ss", "x", "sh", "ch", "us", "is", "as", "os")):
            s -= 45
        if not en.endswith(("e", "a", "y", "i")) and nat.endswith("ে"):
            s -= 25
        if nat.endswith("ে") and not en.endswith(("a", "i", "y", "ee", "ie", "ye", "oe", "ue")) and en not in _PRONOUNCED_E_ALLOW and cmu_cand and not cmu_cand.endswith("ে"):
            s -= 120
        if cmu_cand and "জ" in nat and "জ" not in cmu_cand and "j" not in en and "z" not in en and not en.endswith("s") and not any(g in en for g in ("ge", "gi", "gy")):
            s -= 120
        if en.endswith("s") and cmu_cand and cmu_cand.endswith("স") and nat.endswith("জ"):
            s -= 120
        for suf, bn_ends, pen in (("ed", ("ড", "ট", "দ", "ত"), 60), ("ing", ("ং", "ঙ"), 60), ("ly", ("লি", "লী"), 60)):
            if en.endswith(suf) and not nat.endswith(bn_ends):
                s -= pen
        if en.endswith("s") and not en.endswith(("ss", "us", "is")) and not nat.endswith(("স", "জ", "শ", "ক্স")):
            s -= 40
        s += (12 if en.endswith("y") and nat.endswith("ি") else 0) + (15 if en.endswith(("nce", "nse")) and nat.endswith("ন্স") else 0)
        s += (8 if "st" in en and "স্ট" in nat else 0) + (6 if "nt" in en and "ন্ট" in nat else 0)
        s += 10 if en.startswith(("ac", "an", "ap", "ad")) and nat.startswith("অ্যা") else 0
        if len(nat) < max(2, len(en) // 3) or len(nat) > len(en) * 2 + 3:
            s -= 80
        return s

    all_en_targets = set(cmu_table) | set([w for w, _ in sorted(en_rank.items(), key=lambda kv: kv[1]) if len(w) >= 2][:25000])
    loan_final, ak_used, cmu_used = {}, 0, 0
    for w in sorted(all_en_targets):
        if w in _BN_BLOCK or len(w) < 2:
            continue
        cmu_cand = cand if (w in cmu_table and is_clean_bn(cand := clean_cmu(w, cmu_table[w]))) else None
        chosen = None
        if w in ak_raw:
            best_nat, best_sc = max(((n, score_en(w, n, wt, cmu_cand)) for n, wt in ak_raw[w].items()), key=lambda kv: kv[1])
            if best_sc >= 15:
                chosen, ak_used = best_nat, ak_used + 1
        if chosen is None and cmu_cand is not None:
            chosen, cmu_used = cmu_cand, cmu_used + 1
        if chosen is not None:
            loan_final[w] = chosen

    gpu_tsv = REPO / "data/loanspell/gpu_audited_loans.tsv"
    if gpu_tsv.is_file():
        gpu_applied = 0
        for line in gpu_tsv.read_text(encoding="utf-8").splitlines():
            parts = line.split("\t")
            if len(parts) == 2:
                ek, bv = parts[0].strip().lower(), nfc(parts[1].strip())
                if ek and ek.isascii() and ek.isalpha() and ek not in _BN_BLOCK and is_clean_bn(bv) and "-" not in bv:
                    loan_final[ek] = bv
                    gpu_applied += 1
        print(f"Applied GPU-audited loanword overrides: {gpu_applied}", flush=True)
    loan_final.update(LOAN_OVERRIDES)
    print(f"Loanword table built: total={len(loan_final)} (Aksharantar={ak_used}, CleanedCMU={cmu_used})", flush=True)

    _BN_SUF_GUARDS = (
        (("ের", "দের", "টার", "টির", "গুলোর", "গুলার"), ("r",)),
        (("র",), ("r", "ro", "re", "ri", "ra", "ru")),
        (("টা", "টি"), ("ta", "ti", "t", "to", "te")),
        (("গুলো", "গুলা"), ("gulo", "gula", "lo", "la")),
        (("কে",), ("ke", "k", "ka", "ki", "ko")),
        (("তে",), ("te", "t", "ta", "ti", "to")),
        (("কাল",), ("kal", "kaal")),
    )
    _VERB_CONFLICTS = (
        (("chi", "chhi", "si", "shi"), ("ছে", "ছেন", "ছো", "চে", "চেন", "চো"), 0),
        (("che", "chhe", "se", "she"), ("ছি", "ছো", "ছেন", "চি", "চো"), 0),
        (("cho", "chho", "so", "sho"), ("ছি", "ছে", "ছেন"), 0),
        (("bo",), ("বে", "বেন", "বি", "বা"), 4),
        (("be",), ("ব", "বো", "বা", "বি", "বেন"), 4),
    )

    banglish_scored = []
    for rom, cnt in ak_raw.items():
        if len(rom) < 2 or rom in en_dict or rom in LOAN_OVERRIDES or en_rank.get(rom, 999999) <= 18000:
            continue
        expected_init = _ROM_INIT_GROUPS.get(rom[0])
        has_plain_r = "r" in rom and "rh" not in rom and "d" not in rom
        valid_cands = []
        for n, wt in cnt.items():
            if n not in valid_bn or (len(rom) >= 5 and len(n) < len(rom) * 0.45) or (len(rom) <= 5 and len(n) > len(rom) + 3):
                continue
            if expected_init and _bn_init_group(n) not in expected_init:
                continue
            if n.endswith("\u09a1\u09bc") and "r" not in rom and "d" not in rom:
                continue
            if any(n.endswith(bn_s) and not rom.endswith(rom_s) for bn_s, rom_s in _BN_SUF_GUARDS):
                continue
            if rom.endswith(("lam", "ilam")) and not n.endswith("লাম"):
                continue
            if any(len(rom) >= ml and rom.endswith(rs) and n.endswith(bs) for rs, bs, ml in _VERB_CONFLICTS):
                continue
            r = bn_rank.get(n, 999999)
            sc = wt * 20 + (max(1, 50 - r // 1000) if r < 50000 else 0)
            sc += (45 if len(rom) >= 4 and rom.endswith("a") and n.endswith(("া", "আ", "য়া")) else 0)
            sc += (35 if rom.endswith("o") and n.endswith("\u09cb") else 0)
            sc += (30 if has_plain_r and "\u09a1\u09bc" not in n and "র" in n else 0)
            valid_cands.append((n, sc, r))
        if valid_cands:
            best_nat, best_sc, best_r = max(valid_cands, key=lambda t: t[1])
            if best_sc >= 25 or best_r <= 35000:
                banglish_scored.append((best_r, -best_sc, rom, best_nat))

    banglish_scored.sort()
    banglish_final = {rom: nat for _, _, rom, nat in banglish_scored[:25000]}
    banglish_final.update(BANGLISH_OVERRIDES)
    print(f"Banglish table built: total={len(banglish_final)} (from {len(banglish_scored)} valid candidates)", flush=True)

    for fname, cls, doc, data in (
        ("GboardRamblerLoanTableData.java", "GboardRamblerLoanTableData",
         "AI4Bharat Aksharantar (CC-BY-4.0) + cleaned CMUdict English->Bengali loanword table.", loan_final),
        ("GboardRamblerBanglishData.java", "GboardRamblerBanglishData",
         "AI4Bharat Aksharantar (CC-BY-4.0) Shift-free Banglish->Bengali dictionary filtered against OpenBangla+bn_BD.", banglish_final),
    ):
        gz_n, ch_n = emit_chunked_java(JAVA_DIR / fname, cls, doc, "\n".join(f"{k}\t{v}" for k, v in sorted(data.items())), len(data))
        print(f"WRITTEN {fname}: {len(data)} entries, {gz_n}B gz ({ch_n} chunks)", flush=True)


if __name__ == "__main__":
    main()
