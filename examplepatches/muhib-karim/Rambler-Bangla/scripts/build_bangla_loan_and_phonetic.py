#!/usr/bin/env python3
"""
Builds Rambler Bangla's offline, high-accuracy:
  1. 25,000+ English -> Natural Bangladeshi Bengali Loanword Table
     (GboardRamblerLoanTableData.java, gzip+base64, ~240 KB)
  2. 25,000+ Shift-Free Colloquial Banglish -> Bangla Academy Bengali Dictionary
     (GboardRamblerBanglishData.java, gzip+base64, ~200 KB)

Data sources (all open-source, credited in ATTRIBUTION.md & THIRD-PARTY-NOTICES.md):
  - AI4Bharat Aksharantar Bengali (ben.zip, CC-BY-4.0, 1.25M human-verified pairs)
  - HermitDave FrequencyWords en_50k & bn_50k (MIT / CC-BY-SA)
  - OpenBangla Keyboard (GPL-3.0) + LibreOffice bn_BD (GPL-2.0+/LGPL/MPL) valid lexicon
  - Existing Rambler Bangla curated overrides, Avro Tier-1 (2,265), & cleaned CMUdict fallback
"""
import base64
import collections
import gzip
import json
import os
import pathlib
import re
import unicodedata
import urllib.request
import zipfile

REPO = pathlib.Path(__file__).resolve().parent.parent
JAVA_DIR = REPO / "extensions/rambler-enhancements/src/main/java/com/akshaykadam/pixelboard/extension/rambler"
WORK = pathlib.Path("/tmp/xlit_work")
WORK.mkdir(parents=True, exist_ok=True)


def fetch(url: str, dest: pathlib.Path) -> pathlib.Path:
    if dest.exists() and dest.stat().st_size > 1000:
        return dest
    req = urllib.request.Request(url, headers={"User-Agent": "RamblerBangla/32.2.0"})
    with urllib.request.urlopen(req, timeout=120) as r, open(dest, "wb") as f:
        while True:
            chunk = r.read(262144)
            if not chunk:
                break
            f.write(chunk)
    return dest


def decode_lexicon_valid() -> set[str]:
    src = (JAVA_DIR / "GboardRamblerBanglaLexiconData.java").read_text(encoding="utf-8")
    idx = src.index("validDeltaGzipBase64Chunks()")
    end = src.index("};", idx)
    b64 = "".join(re.findall(r'"([^"]+)"', src[idx:end]))
    raw = gzip.decompress(base64.b64decode(b64)).decode("utf-8")
    valid = set()
    prev = ""
    for line in raw.splitlines():
        if not line:
            continue
        c = ord(line[0]) - 33
        w = prev[:c] + line[1:]
        valid.add(w)
        prev = w
    return valid


def is_clean_bn(w: str) -> bool:
    if not w or len(w) < 2:
        return False
    # Reject illegal jofola (্য়), hasanta before independent vowel, trailing hasanta, double nukta
    if any(bad in w for bad in ("\u09cd\u09df", "\u09cd\u0985", "\u09cd\u0986", "\u09cd\u0987",
                                "\u09cd\u0989", "\u09cd\u098f", "\u09cd\u0993", "\u09bc\u09bc")):
        return False
    if w.endswith("\u09cd"):
        return False
    for k, ch in enumerate(w):
        if ("\u09be" <= ch <= "\u09cc") or ch == "\u09d7":
            if k == 0 or not (("\u0995" <= w[k - 1] <= "\u09b9")
                              or ("\u09dc" <= w[k - 1] <= "\u09df")
                              or w[k - 1] == "\u09bc"):
                return False
        if not (("\u0980" <= ch <= "\u09ff") or ch in "\u200c\u200d-"):
            return False
    return True


def clean_cmu(lo: str, bn: str) -> str:
    s = unicodedata.normalize("NFC", bn)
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
    if lo.endswith("ed") and len(s) >= 3:
        for bad_ed, good_ed in (
            ("শট", "শড"), ("চট", "চড"), ("ফট", "ফড"), ("সট", "সড"),
            ("পট", "পড"), ("কট", "কড"), ("ক্সট", "ক্সড"), ("ষ্ট", "শড"),
            ("শ্ট", "শড"), ("চ্ট", "চড"), ("ফ্ট", "ফড"), ("স্ট", "সড"),
        ):
            if s.endswith(bad_ed) and not lo.endswith(("sted", "fted", "cted", "pted")):
                s = s[:-len(bad_ed)] + good_ed
                break
    if lo.endswith("body") and s.endswith("বোডি"):
        s = s[:-4] + "বডি"
    if lo.endswith("one") and s.endswith("ওয়ন"):
        s = s[:-4] + "ওয়ান"
    if lo.endswith("ted") and s.endswith("টিড"):
        s = s[:-3] + "টেড"
    elif lo.endswith("ted") and s.endswith("্টড"):
        s = s[:-1] + "েড"
    elif lo.endswith("ded") and s.endswith("ডিড"):
        s = s[:-3] + "ডেড"
    elif lo.endswith("ded") and s.endswith("্ডড"):
        s = s[:-1] + "েড"
    if (lo.endswith(("tion", "tions", "sion", "sions")) and "শান" in s):
        s = s.replace("শান", "শন")
    if lo.endswith("y") and s.endswith("ী") and lo in {
        "february", "january", "dictionary", "company", "battery", "gallery",
        "memory", "factory", "category", "history", "industry", "security",
        "quality", "community", "university", "library", "diary", "story",
        "energy", "technology", "policy", "country", "party", "copy", "referee",
    }:
        s = s[:-1] + "ি"
    if lo.endswith(("nce", "nse")) and s.endswith("নস"):
        s = s[:-2] + "ন্স"
    if lo.endswith(("ear", "eer")) and s.endswith("ির"):
        s = s[:-2] + "িয়ার"
    if lo.endswith("board") and s.endswith("বর্ড"):
        s = s[:-4] + "বোর্ড"
    if "oi" in lo or "oy" in lo:
        s = s.replace("য়স", "য়েস").replace("য়ন্ট", "য়েন্ট")
    s = s.replace("ক্স্চ", "ক্সচ").replace("ক্স্ট", "ক্সট").replace("ম্প্লি", "ম্পলি").replace("ন্জ", "ঞ্জ")
    if s.endswith("জজ"):
        s = s[:-2] + "জেস"
    elif s.endswith("সজ") and lo.endswith("ses"):
        s = s[:-2] + "সেস"
    if (lo.endswith("s") and not lo.endswith(("ss", "se", "ze", "ge", "ges", "ays", "eys", "oys"))
            and s.endswith("র্জ") and len(s) >= 3):
        s = s[:-1] + "স"
    if (lo.endswith("s") and not lo.endswith(("ss", "se", "ze", "ge", "ges", "zes", "ses", "ays", "eys", "oys", "ies"))
            and s.endswith("জ") and len(s) >= 2 and s[-2] in "ডংনমলবগরভদটকপ"):
        s = s[:-1] + "স"
    if lo.startswith("number") and "নামবার" in s:
        s = s.replace("নামবার", "নাম্বার")
    if (lo.endswith("ped") and s.endswith("প্ট")):
        s = s[:-1] + "ড"
    elif (lo.endswith("ked") and s.endswith("ক্ট")):
        s = s[:-1] + "ড"
    if "আউআ" in s:
        s = s.replace("আউআ", "আওয়া")
    if lo.endswith(("ire", "ires", "ired")):
        s = s.replace("াইআর", "ায়ার").replace("াইর", "ায়ার")
    _vchars = "ািীুূৃেৈোৌঅআইঈউঊএঐওঔয়"
    if lo.endswith(("ore", "oor")) and s.endswith("র") and len(s) >= 2 and s[-2] not in _vchars:
        s = s[:-1] + "োর"
    elif lo.endswith(("ores", "oors")) and (s.endswith("র্জ") or s.endswith("র্স")) and len(s) >= 4 and s[-4] not in _vchars:
        s = s[:-3] + "োরস"
    return s


def emit_chunked_java(out_path: pathlib.Path, cls_name: str, doc: str, payload: str, count: int) -> tuple[int, int]:
    gz = gzip.compress(payload.encode("utf-8"), compresslevel=9)
    b64 = base64.b64encode(gz).decode("ascii")
    chunk_size = 48000
    chunks = [b64[i:i + chunk_size] for i in range(0, len(b64), chunk_size)]
    lines = [
        "package com.akshaykadam.pixelboard.extension.rambler;",
        "",
        "/**",
        f" * {doc}",
        f" * Entries: {count} ({len(gz)} bytes gzip, {len(chunks)} chunks).",
        " * Generated by scripts/build_bangla_loan_and_phonetic.py.",
        " */",
        f"final class {cls_name} {{",
        f"    private {cls_name}() {{}}",
        "",
        f"    static final int ENTRY_COUNT = {count};",
        "",
        "    static String[] gzipBase64Chunks() {",
        "        return new String[] {",
    ]
    for i, c in enumerate(chunks):
        comma = "," if i + 1 < len(chunks) else ""
        lines.append(f'            "{c}"{comma}')
    lines += ["        };", "    }", "}", ""]
    out_path.write_text("\n".join(lines), encoding="utf-8")
    return len(gz), len(chunks)


def main():
    ak_zip = fetch("https://huggingface.co/datasets/ai4bharat/Aksharantar/resolve/main/ben.zip", WORK / "ben.zip")
    en_freq_path = fetch("https://raw.githubusercontent.com/hermitdave/FrequencyWords/master/content/2018/en/en_50k.txt", WORK / "en_50k.txt")
    bn_freq_path = fetch("https://raw.githubusercontent.com/hermitdave/FrequencyWords/master/content/2018/bn/bn_50k.txt", WORK / "bn_50k.txt")

    valid_bn = decode_lexicon_valid()
    print(f"Loaded authoritative valid_bn: {len(valid_bn)}", flush=True)

    bn_rank = {}
    with open(bn_freq_path, encoding="utf-8") as f:
        for idx, line in enumerate(f, 1):
            parts = line.strip().split()
            if parts:
                w = unicodedata.normalize("NFC", parts[0])
                if w not in bn_rank:
                    bn_rank[w] = idx

    en_rank = {}
    with open(en_freq_path, encoding="utf-8") as f:
        for idx, line in enumerate(f, 1):
            parts = line.strip().split()
            if parts and parts[0].isalpha() and parts[0].isascii():
                w = parts[0].lower()
                if w not in en_rank:
                    en_rank[w] = idx

    en_java = (JAVA_DIR / "GboardRamblerEnglishWords.java").read_text(encoding="utf-8")
    en_gz = re.search(r"GZIP_BASE64_CHUNKS\s*=\s*new\s+String\[\]\s*\{(.*?)\};", en_java, re.S)
    if en_gz:
        en_raw = gzip.decompress(base64.b64decode("".join(re.findall(r'"([A-Za-z0-9+/=]+)"', en_gz.group(1))))).decode("ascii")
        en_dict = {w.lower() for w in en_raw.split() if w.isalpha() and w.isascii()}
    else:
        en_dict = {w.lower() for s in re.findall(r'"([^"]+)"', en_java) for w in s.split() if w.isalpha() and w.isascii()}

    cmu_tsv = REPO / "data/loanspell/loan-table.tsv"
    cmu_table = {}
    for line in cmu_tsv.read_text(encoding="utf-8").splitlines():
        parts = line.split("\t")
        if len(parts) == 2 and parts[0].isascii() and parts[0].isalpha():
            cmu_table[parts[0].lower()] = unicodedata.normalize("NFC", parts[1].strip())

    t1_java = (JAVA_DIR / "GboardRamblerTier1.java").read_text(encoding="utf-8")
    t1_gz = re.search(r"GZIP_BASE64_CHUNKS\s*=\s*new\s+String\[\]\s*\{(.*?)\};", t1_java, re.S)
    if t1_gz:
        t1_raw = gzip.decompress(base64.b64decode("".join(re.findall(r'"([A-Za-z0-9+/=]+)"', t1_gz.group(1))))).decode("utf-8")
        tier1 = {}
        for line in t1_raw.splitlines():
            if "\t" in line:
                k, v = line.split("\t", 1)
                if k:
                    tier1[k] = unicodedata.normalize("NFC", v)
    else:
        tier1 = {m.group(1): unicodedata.normalize("NFC", m.group(2))
                 for m in re.finditer(r'(?:\\n|")([a-z]+)\\t([^\\n"]+)', t1_java)}

    # Load all Aksharantar ben pairs
    ak_raw = collections.defaultdict(collections.Counter)
    with zipfile.ZipFile(ak_zip) as z:
        for name in z.namelist():
            if not name.endswith(".json"):
                continue
            with z.open(name) as f:
                for line in f:
                    row = json.loads(line)
                    rom = row.get("english word", "").strip().lower()
                    nat = unicodedata.normalize("NFC", row.get("native word", "").strip())
                    src = row.get("source", "")
                    if not rom or not rom.isascii() or not rom.isalpha() or len(rom) < 2:
                        continue
                    if not is_clean_bn(nat) or "-" in nat:
                        continue
                    wt = 5 if src in ("Dakshina", "Aksharantar", "Human") else (3 if "Wiki" in src else 1)
                    ak_raw[rom][nat] += wt

    def bn_init_group(s: str) -> str:
        if not s:
            return ""
        if s.startswith(("\u09a1\u09bc", "\u09a2\u09bc")):
            return "R"
        if s.startswith("\u09af\u09bc"):
            return "V"
        c = s[0]
        if c in "কখগঘ":
            return "K"
        if c in "চছজঝয":
            return "C"
        if c in "টঠডঢতথদধ":
            return "T"
        if c in "পফবভ":
            return "P"
        if c in "নণ":
            return "N"
        if c in "ম":
            return "M"
        if c in "রড়ঢ়":
            return "R"
        if c in "ল":
            return "L"
        if c in "শষস":
            return "S"
        if c in "হ":
            return "H"
        if c in "অআইঈউঊএঐওঔয়":
            return "V"
        return c

    def bn_consonant_skeleton(s: str) -> str:
        s = unicodedata.normalize("NFC", s)
        s = s.replace("\u09a1\u09bc", "র").replace("\u09dc", "র").replace("\u09a2\u09bc", "র").replace("\u09dd", "র")
        s = s.replace("\u09af\u09bc", "")
        out = []
        for ch in s:
            if ch in "কখ":
                out.append("K")
            elif ch in "গঘ":
                out.append("G")
            elif ch in "চছ":
                out.append("C")
            elif ch in "জঝয":
                out.append("J")
            elif ch in "টঠতথৎ":
                out.append("T")
            elif ch in "ডঢদধ":
                out.append("D")
            elif ch in "পফ":
                out.append("P")
            elif ch in "বভ":
                out.append("B")
            elif ch in "নণঙং":
                out.append("N")
            elif ch == "ম":
                out.append("M")
            elif ch == "র":
                out.append("R")
            elif ch == "ল":
                out.append("L")
            elif ch in "শষস":
                out.append("S")
            elif ch == "হ":
                out.append("H")
        return "".join(out)

    def _levenshtein(a: str, b: str) -> int:
        if a == b:
            return 0
        if not a:
            return len(b)
        if not b:
            return len(a)
        prev = list(range(len(b) + 1))
        for i, ca in enumerate(a, 1):
            curr = [i] + [0] * len(b)
            for j, cb in enumerate(b, 1):
                curr[j] = min(prev[j] + 1, curr[j - 1] + 1, prev[j - 1] + (0 if ca == cb else 1))
            prev = curr
        return prev[-1]

    # Top native Bengali words that Aksharantar frequently substitutes semantically for English inputs
    _NATIVE_BN_HIJACK_BLOCK = frozenset({
        "গত", "মত", "এটি", "এসে", "ফেলে", "গেল", "কাজ", "জানেন", "ব্যবহার", "আগ্রহী",
        "গণ", "ভায়া", "বহির্গত", "সাইফ", "নেড", "রউফ", "লগিং", "আমার", "তোমার",
        "করে", "হবে", "আছে", "ছিল", "থেকে", "জন্য", "কিছু", "কিন্তু", "তাই", "এখন",
        "বারি", "জর্জ", "ডিন", "সাব", "নেম",
    })

    def score_en(en: str, nat: str, raw_wt: int, cmu_cand: str | None) -> int:
        s = raw_wt * 10
        # Small tie-breaker only (large bonuses caused Bengali homographs like ঠেসে/বলল/বেশী/একই to hijack English words!)
        if nat in valid_bn and bn_rank.get(nat, 999999) > 5000:
            s += 5
        # Strict phonetic sanity against English spelling & CMUdict pronunciation
        if en.startswith("th") and nat[0] in ("ট", "ঠ", "ড", "ঢ"):
            if en not in ("thakur", "thames", "thom", "thomson", "thomas", "thailand", "thai"):
                s -= 140
        if en.startswith("sh") and nat[0] not in ("শ", "স", "ষ"):
            s -= 120
        if en.startswith(("ph", "f")) and nat[0] not in ("ফ", "প", "ভ", "এ"):
            s -= 120
        if en.startswith("v") and nat[0] not in ("ভ", "ব"):
            s -= 120
        if en.startswith("wh") and nat[0] not in ("হ", "ও", "উ"):
            s -= 120
        if en.startswith("z") and nat[0] not in ("জ", "য", "ঝ"):
            s -= 120
        # Reject Bengali chandrabindu (ঁ) in English loanwords (e.g. সূঁচ, হাঁফ, তাঁর)
        if "\u0981" in nat:
            s -= 100
        # Cross-check initial consonant group AND full consonant skeleton against CMUdict
        # (kills Aksharantar translations/garbles like get->গত, said->সাইফ, agree->আগ্রহী, genuine->জানেন, brought->বহির্গত)
        if cmu_cand:
            g_nat = bn_init_group(nat)
            g_cmu = bn_init_group(cmu_cand)
            if g_nat != g_cmu:
                allowed = ({g_nat, g_cmu} in ({"H", "V"}, {"C", "S"}))
                if not allowed:
                    s -= 150
            sk_nat = bn_consonant_skeleton(nat)
            sk_cmu = bn_consonant_skeleton(cmu_cand)
            sk_dist = _levenshtein(sk_nat, sk_cmu)
            if sk_dist == 0:
                s += 15
            elif sk_dist == 1 and len(sk_cmu) >= 3:
                s -= 15
            else:
                s -= 220
            # Systemic dental-vs-retroflex guard: English /t/,/d/ are retroflex ট/ড in Bengali loanwords,
            # never dental ত/দ (except English "th"). Kills tools->তুলস, goods->গুদস, donors->দোনরস, rafting->রাফতিং, etc.
            if "th" not in en:
                nat_dental = sum(1 for ch in nat if ch in "তদৎ")
                cmu_dental = sum(1 for ch in cmu_cand if ch in "তদৎ")
                if nat_dental > cmu_dental:
                    s -= 200
            # Systemic -er Bengali genitive hijack guard (kills deeper->দ্বীপের, parser->পার্শ্বের, sober->শবের, shorter->শর্তের, chaser->চাষের)
            if en.endswith("er") and nat.endswith("ের") and not cmu_cand.endswith("ের"):
                s -= 220
            # Reject top-500 native Bengali words diverging from CMUdict (kills key->কে, teen->তিন, aka->একা, gunn->জন, hao->হও)
            if nat != cmu_cand and bn_rank.get(nat, 999999) <= 500 and (sk_dist >= 1 or _levenshtein(nat, cmu_cand) >= 2):
                s -= 220
            # Reject top-5000 native Bengali words hijacking English loanwords when diverging from CMUdict
            elif nat != cmu_cand and (nat in _NATIVE_BN_HIJACK_BLOCK or bn_rank.get(nat, 999999) <= 5000):
                if _levenshtein(nat, cmu_cand) >= 2 or sk_dist >= 1:
                    s -= 220
        elif nat in _NATIVE_BN_HIJACK_BLOCK:
            s -= 220
        # Morphological integrity: reject dropped/extra suffixes
        if not en.endswith("s") and (nat.endswith("স") or nat.endswith("সেস") or nat.endswith("গুলো")):
            if not en.endswith(("ce", "se", "ss", "x", "sh", "ch", "us", "is", "as", "os")):
                s -= 45
        if not en.endswith(("e", "a", "y", "i")) and nat.endswith("ে"):
            s -= 25
        pronounced_e_allow = {
            "cafe", "resume", "recipe", "karate", "finale", "apache", "forte",
            "adobe", "sesame", "maybe", "nike", "acne", "chile", "hyperbole",
            "catastrophe", "apostrophe", "epitome", "karaoke", "guacamole", "coyote",
        }
        if (nat.endswith("ে")
                and not en.endswith(("a", "i", "y", "ee", "ie", "ye", "oe", "ue"))
                and en not in pronounced_e_allow
                and cmu_cand and not cmu_cand.endswith("ে")):
            s -= 120
        if (cmu_cand and "জ" in nat and "জ" not in cmu_cand
                and "j" not in en and "z" not in en and not en.endswith("s")
                and not any(g in en for g in ("ge", "gi", "gy"))):
            s -= 120
        if en.endswith("s") and cmu_cand and cmu_cand.endswith("স") and nat.endswith("জ"):
            s -= 120
        if en.endswith("ed") and not nat.endswith(("ড", "ট", "দ", "ত")):
            s -= 60
        if en.endswith("ing") and not nat.endswith(("ং", "ঙ")):
            s -= 60
        if en.endswith("ly") and not nat.endswith(("লি", "লী")):
            s -= 60
        if en.endswith("s") and not en.endswith(("ss", "us", "is")) and not nat.endswith(("স", "জ", "শ", "ক্স")):
            s -= 40
        # Bangla Academy preferences for English loanwords
        if en.endswith("y") and nat.endswith("ি"):
            s += 12
        if en.endswith(("nce", "nse")) and nat.endswith("ন্স"):
            s += 15
        if "st" in en and "স্ট" in nat:
            s += 8
        if "nt" in en and "ন্ট" in nat:
            s += 6
        if en.startswith(("ac", "an", "ap", "ad")) and nat.startswith("অ্যা"):
            s += 10
        # Reject suspiciously short/long mappings (length ratio sanity)
        if len(nat) < max(2, len(en) // 3) or len(nat) > len(en) * 2 + 3:
            s -= 80
        return s

    # 1. Build 25,000+ English -> Natural Bengali Loanword Table
    # Priority for each English word:
    #   (a) High-confidence Aksharantar human-verified pair passing CMU phonetic sanity (score >= 15)
    #   (b) Systematically cleaned CMUdict (17,841 words)
    all_en_targets = set(cmu_table.keys())
    top_en_25k = [w for w, _ in sorted(en_rank.items(), key=lambda kv: kv[1]) if len(w) >= 2][:25000]
    all_en_targets.update(top_en_25k)

    # Known short/ambiguous Bangla words we never want to overwrite as English loanwords
    bn_block = {"ami", "tumi", "apni", "kintu", "ekhon", "tokhon", "amar", "tomar", "taka", "bhalo",
                "valo", "kotha", "kaj", "din", "rat", "bar", "ek", "dui", "tin", "char", "pach",
                "na", "ha", "ki", "ke", "se", "je", "ta", "te", "to", "ar", "ba", "o", "e", "i",
                "ma", "baba", "dada", "mama", "chacha", "kaka", "bhai", "bon", "desh", "gram",
                "bangla", "dhaka", "kolkata", "shob", "sob", "mon", "gan", "dan", "jan", "man",
                "kan", "pan", "tan", "van", "ban", "ran", "san", "kal", "bal", "gal", "jal",
                "mal", "pal", "sal", "tal", "hal", "lal", "chal", "dal", "bhat", "hat", "sat",
                "mat", "pat", "bat", "kat", "gat", "nat", "tat", "rat", "kom", "dom", "jom",
                "nom", "rom", "som", "tom", "bor", "cor", "dor", "gor", "hor", "jor", "kor",
                "mor", "nor", "por", "sor", "tor", "age", "ore", "hobe", "ache",
                "mas", "doi", "dei", "kara", "nie",
                "ei", "oi", "ni", "koto", "asa", "jana", "mara", "bos", "hao", "qi", "amor", "neu",
                "chilo", "koro", "bolo", "cholo", "dekho", "shono", "khao", "jao", "dao", "nao"}

    loan_final = {}
    ak_used = 0
    cmu_used = 0
    for w in sorted(all_en_targets):
        if w in bn_block or len(w) < 2:
            continue
        cmu_cand = None
        if w in cmu_table:
            cand = clean_cmu(w, cmu_table[w])
            if is_clean_bn(cand):
                cmu_cand = cand
        chosen = None
        if w in ak_raw:
            best_nat, best_sc = max(
                ((n, score_en(w, n, wt, cmu_cand)) for n, wt in ak_raw[w].items()),
                key=lambda kv: kv[1],
            )
            if best_sc >= 15:
                chosen = best_nat
                ak_used += 1
        if chosen is None and cmu_cand is not None:
            chosen = cmu_cand
            cmu_used += 1
        if chosen is not None:
            loan_final[w] = chosen

    LOAN_OVERRIDES = {
        "allah": "আল্লাহ",
        "not": "নট",
        "are": "আর",
        "hundred": "হান্ড্রেড",
        "thousand": "থাউজ্যান্ড",
        "million": "মিলিয়ন",
        "typed": "টাইপড",
        "numbers": "নাম্বারস",
        "number": "নাম্বার",
        "accurately": "অ্যাকিউরেটলি",
        "accurate": "অ্যাকিউরেট",
        "fluency": "ফ্লুয়েন্সি",
        "more": "মোর",
        "four": "ফোর",
        "even": "ইভেন",
        "support": "সাপোর্ট",
        "supports": "সাপোর্টস",
        "supported": "সাপোর্টেড",
        "onto": "অনটু",
        "output": "আউটপুট",
        "outputs": "আউটপুটস",
        "use": "ইউজ",
        "rambler": "রাম্বলার",
        "ramblers": "রাম্বলারস",
        "keyboard": "কিবোর্ড",
        "keyboards": "কিবোর্ডস",
        "profile": "প্রোফাইল",
        "career": "ক্যারিয়ার",
        "target": "টার্গেট",
        "star": "স্টার",
        "stars": "স্টারস",
        "block": "ব্লক",
        "mix": "মিক্স",
        "pronunciation": "প্রোনাউন্সিয়েশন",
        "interesting": "ইন্টারেস্টিং",
        "interestingly": "ইন্টারেস্টিংলি",
        "proper": "প্রপার",
        "properly": "প্রপারলি",
        "percent": "পার্সেন্ট",
        "percentage": "পার্সেন্টেজ",
        "solution": "সল্যুশন",
        "solutions": "সল্যুশনস",
        "appropriate": "অ্যাপ্রোপ্রিয়েট",
        "excellent": "এক্সিলেন্ট",
        "age": "এজ",
        "door": "ডোর",
        "core": "কোর",
        "gate": "গেট",
        "fire": "ফায়ার",
        "ago": "অ্যাগো",
        "before": "বিফোর",
        "here": "হিয়ার",
        "there": "দেয়ার",
        "where": "হোয়ার",
        "hour": "আওয়ার",
        "hours": "আওয়ার্স",
        "year": "ইয়ার",
        "years": "ইয়ার্স",
        "foolproof": "ফুলপ্রুফ",
        "colab": "কোল্যাব",
        "openai": "ওপেনএআই",
        "chatgpt": "চ্যাটজিপিটি",
        "whatsapp": "হোয়াটসঅ্যাপ",
        "release": "রিলিজ",
        "released": "রিলিজড",
        "touchscreen": "টাচস্ক্রিন",
        "touchpad": "টাচপ্যাড",
        "notepad": "নোটপ্যাড",
        "wordpad": "ওয়ার্ডপ্যাড",
        "scrollbar": "স্ক্রলবার",
        "backspace": "ব্যাকস্পেস",
        "harddisk": "হার্ডডিস্ক",
        "postpaid": "পোস্টপেইড",
        "taskbar": "টাস্কবার",
        "textbox": "টেক্সটবক্স",
        "unicode": "ইউনিকোড",
        "resize": "রিসাইজ",
        "flyover": "ফ্লাইওভার",
        "photocopy": "ফটোকপি",
        "letterhead": "লেটারহেড",
        "frontpage": "ফ্রন্টপেজ",
        "windscreen": "উইন্ডস্ক্রিন",
        "heatsink": "হিটসিংক",
        "firewire": "ফায়ারওয়্যার",
        "directx": "ডাইরেক্টএক্স",
        # Verified fixes for previously polluted Aksharantar / CMUdict entries
        "get": "গেট",
        "said": "সেইড",
        "need": "নিড",
        "needs": "নিডস",
        "push": "পুশ",
        "pushed": "পুশড",
        "agree": "অ্যাগ্রি",
        "agreed": "অ্যাগ্রিড",
        "buy": "বাই",
        "brought": "ব্রট",
        "genuine": "জেনুইন",
        "gone": "গন",
        "rough": "রাফ",
        "eighty": "এইটি",
        "met": "মেট",
        "meta": "মেটা",
        "login": "লগইন",
        "logout": "লগআউট",
        "signin": "সাইনইন",
        "signup": "সাইনআপ",
        "cause": "কজ",
        "essay": "এসেই",
        "flee": "ফ্লি",
        "gale": "গেইল",
        "behaviour": "বিহেভিয়ার",
        "behavior": "বিহেভিয়ার",
        "appears": "অ্যাপিয়ারস",
        "appear": "অ্যাপিয়ার",
        "cleared": "ক্লিয়ার্ড",
        "crashed": "ক্র্যাশড",
        "cached": "ক্যাশড",
        "gboard": "জিবোর্ড",
        "ready": "রেডি",
        "neural": "নিউরাল",
        "draw": "ড্র",
        "launch": "লঞ্চ",
        "bundle": "বান্ডল",
        "active": "অ্যাক্টিভ",
        "service": "সার্ভিস",
        "widget": "উইজেট",
        "quick": "কুইক",
        "unique": "ইউনিক",
        "embed": "এমবেড",
        "align": "অ্যালাইন",
        "codes": "কোডস",
        "bytes": "বাইটস",
        "files": "ফাইলস",
        "coder": "কোডার",
        "careful": "কেয়ারফুল",
        "pagination": "প্যাজিনেশন",
        # Verified fixes for top-500 Bengali collisions & voiced vowel+/z/ words
        "was": "ওয়াজ",
        "has": "হ্যাজ",
        "does": "ডাজ",
        "goes": "গোজ",
        "says": "সেজ",
        "days": "ডেজ",
        "ways": "ওয়েজ",
        "pays": "পেজ",
        "shows": "শোজ",
        "knows": "নোজ",
        "shoes": "শুজ",
        "key": "কি",
        "array": "অ্যারে",
        "arrays": "অ্যারেস",
        "pour": "পোর",
        "teen": "টিন",
        "cain": "কেইন",
        "cane": "কেইন",
        "kane": "কেইন",
        "corps": "কোর",
        "cory": "কোরি",
        "gunn": "গান",
        "niche": "নিশ",
        "aka": "একেএ",
        "mane": "মেইন",
        "hobo": "হোবো",
        # Audited Aksharantar/CMUdict hijacks & vowel/dental corruptions (#22)
        "seeks": "সিক্স",
        "treaty": "ট্রিটি",
        "cynical": "সিনিক্যাল",
        "defeat": "ডিফিট",
        "deeper": "ডিপার",
        "barber": "বার্বার",
        "parser": "পার্সার",
        "sober": "সোবার",
        "shit": "শিট",
        "shorter": "শর্টার",
        "toil": "টয়েল",
        "chaser": "চেসার",
        "sake": "সেক",
        "omit": "ওমিট",
        "pet": "পেট",
        "bed": "বেড",
        "hit": "হিট",
        "id": "আইডি",
        "ditto": "ডিটো",
        "deep": "ডিপ",
        "dip": "ডিপ",
        "storey": "স্টোরি",
        "moto": "মোটো",
        "seo": "এসইও",
        "uk": "ইউকে",
        "messiah": "মেসায়া",
        "fife": "ফাইফ",
        "mana": "মানা",
        "cross": "ক্রস",
        "tree": "ট্রি",
        "spree": "স্প্রি",
        "tools": "টুলস",
        "trash": "ট্র্যাশ",
        "trio": "ট্রিও",
        "past": "পাস্ট",
        "pasta": "পাস্তা",
        "stack": "স্ট্যাক",
        "grass": "গ্রাস",
        "sort": "সর্ট",
        "sock": "সক",
        "suit": "সুট",
        "farm": "ফার্ম",
        "pharma": "ফার্মা",
        "held": "হেল্ড",
        "flute": "ফ্লুট",
        "lane": "লেইন",
        "scare": "স্কেয়ার",
        "scared": "স্কেয়ার্ড",
        "tame": "টেইম",
        "tome": "টোম",
        "feast": "ফিস্ট",
        "lease": "লিজ",
        "crap": "ক্র্যাপ",
        "rookie": "রুকি",
        "spook": "স্পুক",
        "jeez": "জিজ",
        "redeem": "রিডিম",
        "misty": "মিস্টি",
        "rot": "রট",
        "goods": "গুডস",
        "material": "মেটিরিয়াল",
        "subscribed": "সাবস্ক্রাইবড",
        "tariffs": "ট্যারিফস",
        "donors": "ডোনারস",
        "elevated": "এলিভেটেড",
        "grinding": "গ্রাইন্ডিং",
        "affordable": "অ্যাফোর্ডেবল",
        "rafting": "রাফটিং",
        "ruined": "রুইন্ড",
        "shady": "শেডি",
        "licensee": "লাইসেন্সি",
        "perfect": "পারফেক্ট",
        "if": "ইফ",
        "save": "সেভ",
        "saved": "সেভড",
        "saving": "সেভিং",
        "git": "গিট",
        "repo": "রেপো",
        "standup": "স্ট্যান্ডআপ",
        "append": "অ্যাপেন্ড",
        "mobile": "মোবাইল",
        "bake": "বেক",
        "bits": "বিটস",
        "bets": "বেটস",
        "aims": "এইমস",
        "pea": "পি",
        "ions": "আয়নস",
        "ifs": "ইফস",
        "unable": "আনএবল",
        "equation": "ইকুয়েশন",
    }
    gpu_tsv = REPO / "data/loanspell/gpu_audited_loans.tsv"
    if gpu_tsv.is_file():
        gpu_applied = 0
        for line in gpu_tsv.read_text(encoding="utf-8").splitlines():
            parts = line.split("\t")
            if len(parts) == 2:
                ek = parts[0].strip().lower()
                bv = unicodedata.normalize("NFC", parts[1].strip())
                if ek and ek.isascii() and ek.isalpha() and ek not in bn_block and is_clean_bn(bv) and "-" not in bv:
                    loan_final[ek] = bv
                    gpu_applied += 1
        print(f"Applied GPU-audited loanword overrides: {gpu_applied}", flush=True)
    loan_final.update(LOAN_OVERRIDES)

    print(f"Loanword table built: total={len(loan_final)} (Aksharantar={ak_used}, CleanedCMU={cmu_used})", flush=True)

    # 2. Build 25,000+ Shift-Free Colloquial Banglish -> Bangla Academy Bengali Dictionary
    # Strictly targets valid_bn words, excludes all top-18k English words and GboardRamblerEnglishWords!
    ROM_INIT_GROUPS = {
        "a": {"V"}, "e": {"V"}, "i": {"V"}, "o": {"V"}, "u": {"V"}, "y": {"V", "C"},
        "k": {"K"}, "q": {"K"}, "g": {"K"},
        "c": {"K", "C", "S"},
        "j": {"C"}, "z": {"C"},
        "t": {"T"}, "d": {"T"},
        "p": {"P"}, "f": {"P"}, "b": {"P"}, "v": {"P"},
        "m": {"M"}, "n": {"N"}, "r": {"R"}, "l": {"L"},
        "s": {"S"}, "h": {"H"},
        "w": {"V", "P", "H"},
        "x": {"V", "K", "C", "S"},
    }

    banglish_scored = []
    for rom, cnt in ak_raw.items():
        if len(rom) < 2 or rom in en_dict or rom in LOAN_OVERRIDES or (rom in en_rank and en_rank[rom] <= 18000):
            continue
        expected_init = ROM_INIT_GROUPS.get(rom[0])
        has_plain_r = "r" in rom and "rh" not in rom and "d" not in rom
        valid_cands = []
        for n, wt in cnt.items():
            if n not in valid_bn:
                continue
            if len(rom) >= 5 and len(n) < len(rom) * 0.45:
                continue
            if len(rom) <= 5 and len(n) > len(rom) + 3:
                continue
            if expected_init and bn_init_group(n) not in expected_init:
                continue
            # Morphological final-segment consistency guards (kills onek->অনেকের, ashepashe->আশেপাশের, ajk->আজকাল, etc.)
            if n.endswith(("ের", "দের", "টার", "টির", "গুলোর", "গুলার")) and not rom.endswith("r"):
                continue
            if n.endswith("\u09a1\u09bc") and "r" not in rom and "d" not in rom:
                continue
            if n.endswith("র") and not rom.endswith(("r", "ro", "re", "ri", "ra", "ru")):
                continue
            if n.endswith(("টা", "টি")) and not rom.endswith(("ta", "ti", "t", "to", "te")):
                continue
            if n.endswith(("গুলো", "গুলা")) and not rom.endswith(("gulo", "gula", "lo", "la")):
                continue
            if n.endswith("কে") and not rom.endswith(("ke", "k", "ka", "ki", "ko")):
                continue
            if n.endswith("তে") and not rom.endswith(("te", "t", "ta", "ti", "to")):
                continue
            if n.endswith("কাল") and not rom.endswith(("kal", "kaal")):
                continue
            # Verbal person/tense consistency guards (kills diyechi->দিয়েছে, korechi->করেছে, korbo->করবে, etc.)
            if rom.endswith(("chi", "chhi", "si", "shi")) and n.endswith(("ছে", "ছেন", "ছো", "চে", "চেন", "চো")):
                continue
            if rom.endswith(("che", "chhe", "se", "she")) and n.endswith(("ছি", "ছো", "ছেন", "চি", "চো")):
                continue
            if rom.endswith(("cho", "chho", "so", "sho")) and n.endswith(("ছি", "ছে", "ছেন")):
                continue
            if rom.endswith(("lam", "ilam")) and not n.endswith("লাম"):
                continue
            if rom.endswith("bo") and len(rom) >= 4 and n.endswith(("বে", "বেন", "বি", "বা")):
                continue
            if rom.endswith("be") and len(rom) >= 4 and n.endswith(("ব", "বো", "বা", "বি", "বেন")):
                continue
            r = bn_rank.get(n, 999999)
            sc = wt * 20 + (max(1, 50 - r // 1000) if r < 50000 else 0)
            if len(rom) >= 4 and rom.endswith("a") and n.endswith(("া", "আ", "য়া")):
                sc += 45
            if rom.endswith("o") and n.endswith("\u09cb"):
                sc += 35
            if has_plain_r and "\u09a1\u09bc" not in n and "র" in n:
                sc += 30
            valid_cands.append((n, sc, r))
        if not valid_cands:
            continue
        best_nat, best_sc, best_r = max(valid_cands, key=lambda t: t[1])
        # Keep top spoken/verified Banglish pairs (either human-verified wt>=5 or target in top 35k spoken Bengali)
        if best_sc >= 25 or best_r <= 35000:
            banglish_scored.append((best_r, -best_sc, rom, best_nat))

    banglish_scored.sort()
    # Cap at top 25,000 most useful spoken Shift-free Banglish words so APK stays tiny & load is <20ms!
    banglish_final = {rom: nat for _, _, rom, nat in banglish_scored[:25000]}
    BANGLISH_OVERRIDES = {
        "pare": "পারে",
        "paare": "পারে",
        "lekha": "লেখা",
        "lekhar": "লেখার",
        "lekhe": "লেখে",
        "sobsomoy": "সবসময়",
        "sabsamoy": "সবসময়",
        "sabsamai": "সবসময়",
        "sabsamoi": "সবসময়",
        "sabsomai": "সবসময়",
        "shobsomoy": "সবসময়",
        "sab": "সব",
        "sob": "সব",
        "shob": "সব",
        "lokjon": "লোকজন",
        "lokzon": "লোকজন",
        "likhchilam": "লিখছিলাম",
        "likhechilam": "লিখেছিলাম",
        "likhtesi": "লিখতেছি",
        "likhtechi": "লিখতেছি",
        "likhchi": "লিখছি",
        "likhsi": "লিখছি",
        "likhlam": "লিখলাম",
        "jono": "জন্য",
        "jonno": "জন্য",
        "jonne": "জন্যে",
        "banan": "বানান",
        "bananta": "বানানটা",
        "paishi": "পাইছি",
        "paisi": "পাইছি",
        "peyechi": "পেয়েছি",
        "asha": "আসা",
        "ashbe": "আসবে",
        "asbe": "আসবে",
        "ante": "আনতে",
        "mishaye": "মিশায়ে",
        "mishay": "মিশায়",
        "bujhos": "বুঝস",
        "allahr": "আল্লাহর",
        "ramlar": "রাম্বলার",
        "ramlarer": "রাম্বলারের",
        "chagol": "ছাগল",
        "boroboro": "বড়বড়",
        "armodhe": "এরমধ্যে",
        "bollybud": "বলিউড",
        "bollywood": "বলিউড",
        "etate": "এটাতে",
        "otate": "ওটাতে",
        "setate": "সেটাতে",
        "shetate": "সেটাতে",
        "naam": "নাম",
        "naame": "নামে",
        "namey": "নামে",
        "onek": "অনেক",
        "ajk": "আজকে",
        "koro": "করো",
        "bolo": "বলো",
        "boso": "বসো",
        "acho": "আছো",
        "eshecho": "এসেছো",
        "korecho": "করেছো",
        "bolecho": "বলেছো",
        "gecho": "গেছো",
        "pathaiyechi": "পাঠিয়েছি",
        "pathaichi": "পাঠাইছি",
        "shono": "শোনো",
        "dekho": "দেখো",
        "rakho": "রাখো",
        "thako": "থাকো",
        "jano": "জানো",
        "cheno": "চেনো",
        "ashepashe": "আশেপাশে",
        "kholo": "খোলো",
        "mash": "মাস",
        "poush": "পৌষ",
        "falgun": "ফাল্গুন",
        "falgoon": "ফাল্গুন",
        "choitro": "চৈত্র",
        "choitra": "চৈত্র",
        "boisakh": "বৈশাখ",
        "boishakh": "বৈশাখ",
        "jyoisth": "জ্যৈষ্ঠ",
        "joistho": "জ্যৈষ্ঠ",
        "jyoishtho": "জ্যৈষ্ঠ",
        "asar": "আষাঢ়",
        "ashar": "আষাঢ়",
        "shrabon": "শ্রাবণ",
        "srabon": "শ্রাবণ",
        "bhadro": "ভাদ্র",
        "bhodro": "ভদ্র",
        "aswin": "আশ্বিন",
        "ashwin": "আশ্বিন",
        "kartik": "কার্তিক",
        "agrohayan": "অগ্রহায়ণ",
        "ogrohayon": "অগ্রহায়ণ",
        "magh": "মাঘ",
        "diyechi": "দিয়েছি",
        "diyecho": "দিয়েছো",
        "diyeche": "দিয়েছে",
        "korechi": "করেছি",
        "koreche": "করেছে",
        "bolechi": "বলেছি",
        "boleche": "বলেছে",
        "niyechi": "নিয়েছি",
        "niyeche": "নিয়েছে",
        "giyechi": "গিয়েছি",
        "giyeche": "গিয়েছে",
        "kheyechi": "খেয়েছি",
        "kheyeche": "খেয়েছে",
        "dekhechi": "দেখেছি",
        "dekheche": "দেখেছে",
        "shunechi": "শুনেছি",
        "shuneche": "শুনেছে",
        "mota": "মোটা",
    }
    banglish_final.update(BANGLISH_OVERRIDES)
    print(f"Banglish table built: total={len(banglish_final)} (from {len(banglish_scored)} valid candidates)", flush=True)

    # Emit compact Java data files
    loan_payload = "\n".join(f"{k}\t{v}" for k, v in sorted(loan_final.items()))
    lgz, lch = emit_chunked_java(
        JAVA_DIR / "GboardRamblerLoanTableData.java",
        "GboardRamblerLoanTableData",
        "AI4Bharat Aksharantar (CC-BY-4.0) + cleaned CMUdict English->Bengali loanword table.",
        loan_payload,
        len(loan_final),
    )
    bn_payload = "\n".join(f"{k}\t{v}" for k, v in sorted(banglish_final.items()))
    bgz, bch = emit_chunked_java(
        JAVA_DIR / "GboardRamblerBanglishData.java",
        "GboardRamblerBanglishData",
        "AI4Bharat Aksharantar (CC-BY-4.0) Shift-free Banglish->Bengali dictionary filtered against OpenBangla+bn_BD.",
        bn_payload,
        len(banglish_final),
    )
    print(f"WRITTEN GboardRamblerLoanTableData.java: {len(loan_final)} entries, {lgz}B gz ({lch} chunks)", flush=True)
    print(f"WRITTEN GboardRamblerBanglishData.java:  {len(banglish_final)} entries, {bgz}B gz ({bch} chunks)", flush=True)

    # Audit against 50 hard English loanwords + 30 Banglish words
    print("\n=== FINAL LOANWORD AUDIT (LoanTableData only, before Curated/Override) ===")
    for w in ["client","clients","everything","everyone","everybody","everyday","anything","something","nothing",
              "actually","clearly","pretty","accurate","accuracy","fluent","updated","updating","installed",
              "downloaded","sentence","schedule","deadline","browser","mobile","samsung","perfect","normal",
              "natural","management","experience","difference","decision","discussion","popup","automatically",
              "basically","implement","feedback","delivery","presentation","notification","phonetics","understand",
              "multilingual","business","software","network","technology","environment","international"]:
        print(f"  {w:16s} -> {loan_final.get(w, '<CURATED/MISSING>')}")

    print("\n=== FINAL BANGLISH AUDIT (BanglishData) ===")
    for w in ["fatafati","thikmoto","byapar","kalke","ajke","soboi","ekdom","beshirbhag","valo","taratari",
              "motamuti","purota","purata","mishti","bolbo","temne","bhalobasha","bujhte","likhte","korte",
              "bolte","somoy","shomoy","somossa","shomoshya","amader","tomader","apnader","kemon","ekhon"]:
        print(f"  {w:14s} -> {banglish_final.get(w, '-')}")


if __name__ == "__main__":
    main()
