"""Shared stdlib-only helpers for Rambler Bangla lexicon, loanword, LM, and ML Java emitters.

Provides Unicode NFC normalization, Bengali phonetic skeletons (Levels 1 & 2),
grapheme validation, Levenshtein distance, FNV-1a hashing, gzip+Base64 Java chunk
encoding/decoding, and corpus/lexicon readers. Python 3.11+ compatible.
"""
from __future__ import annotations

import base64
import gzip
import pathlib
import re
import unicodedata

REPO = pathlib.Path(__file__).resolve().parent.parent
JAVA_PKG = "com.akshaykadam.pixelboard.extension.rambler"
JAVA_DIR = REPO / "extensions/rambler-enhancements/src/main/java/com/akshaykadam/pixelboard/extension/rambler"
ASSETS_DIR = REPO / "extensions/rambler-enhancements/src/main/resources/rambler_ml"
LEXICON_JAVA = JAVA_DIR / "GboardRamblerBanglaLexiconData.java"
_ANCHOR_TO_ASSET_FIELD = {
    "spokenGzipBase64Chunks": "SPOKEN_ASSET_NAME",
    "validDeltaGzipBase64Chunks": "VALID_ASSET_NAME",
}
CHUNK_SIZE = 48000  # Safely under Java's 65,535-byte constant-pool UTF-8 limit

BN_WORD_RE = re.compile(r"^[\u0980-\u09ff\u200c\u200d]+$")
BN_WORD_HYPHEN_RE = re.compile(r"^[\u0980-\u09ff\u200c\u200d-]+$")
BN_TOKEN_RE = re.compile(r"[\u0980-\u09ff\u200c\u200d]+")

# Deprecated -> modern Bangla Academy spellings shared by lexicon purging & LM canonicalization.
CANONICAL_SPELLING_MAP: dict[str, str] = dict(pair.split(":") for pair in (
    "জরুরী:জরুরি সরকারী:সরকারি গাড়ী:গাড়ি বাড়ী:বাড়ি শাড়ী:শাড়ি কাহিনী:কাহিনি শ্রেণী:শ্রেণি ধরণ:ধরন "
    "ধারনা:ধারণা দুরে:দূরে উচিৎ:উচিত জিনিষ:জিনিস পুরষ্কার:পুরস্কার নিশ্চই:নিশ্চয়ই ষ্টেশন:স্টেশন মাষ্টার:মাস্টার "
    "পোষ্ট:পোস্ট ভুত:ভূত বেশী:বেশি দেরী:দেরি বাকী:বাকি নীচে:নিচে চাকরী:চাকরি দামী:দামি রাজী:রাজি বিদেশী:বিদেশি "
    "ডিগ্রী:ডিগ্রি আসামী:আসামি দাবী:দাবি গরীব:গরিব ডাইনী:ডাইনি মুরগী:মুরগি দাদী:দাদি ঠাণ্ডা:ঠান্ডা তৈরী:তৈরি "
    "ইংরেজী:ইংরেজি পাখী:পাখি পৃথিবি:পৃথিবী ইতিমধ্যে:ইতোমধ্যে মূহুর্ত:মুহূর্ত মুহুর্ত:মুহূর্ত অদ্ভূত:অদ্ভুত "
    "পরিস্কার:পরিষ্কার আবিস্কার:আবিষ্কার সাধারন:সাধারণ কারন:কারণ দূর্ঘটনা:দুর্ঘটনা দূর্নীতি:দুর্নীতি দূর্বল:দুর্বল "
    "ভূল:ভুল ব্যাক্তি:ব্যক্তি ব্যাক্তিগত:ব্যক্তিগত ব্যাবহার:ব্যবহার ব্যাবসা:ব্যবসা ব্যাবস্থা:ব্যবস্থা ব্যাথা:ব্যথা "
    "ব্যাতিক্রম:ব্যতিক্রম ব্যাবহৃত:ব্যবহৃত ব্যাস্ত:ব্যস্ত ব্যাবহারিক:ব্যবহারিক ব্যাবসায়ী:ব্যবসায়ী "
    "ব্যাবস্থাপনা:ব্যবস্থাপনা সনাক্ত:শনাক্ত জানুয়ারী:জানুয়ারি ফেব্রুয়ারী:ফেব্রুয়ারি লাইব্রেরী:লাইব্রেরি "
    "ডিকশনারী:ডিকশনারি কোম্পানী:কোম্পানি ফ্যাক্টরী:ফ্যাক্টরি সেক্রেটারী:সেক্রেটারি ডায়রী:ডায়রি "
    "ব্যাটারী:ব্যাটারি মেমোরী:মেমোরি গ্যালারী:গ্যালারি স্টোরী:স্টোরি ক্যাটাগরী:ক্যাটাগরি হিস্টরী:হিস্টরি "
    "ইন্ডাস্ট্রী:ইন্ডাস্ট্রি এনার্জী:এনার্জি টেকনোলজী:টেকনোলজি পলিসী:পলিসি সিকিউরিটী:সিকিউরিটি "
    "কোয়ালিটী:কোয়ালিটি কমিউনিটী:কমিউনিটি ইউনিভার্সিটী:ইউনিভার্সিটি পার্টী:পার্টি কপী:কপি "
    "গ্যারান্টী:গ্যারান্টি স্ক্রীন:স্ক্রিন ডেক্সটপ:ডেস্কটপ"
).split())

BN_INFLECT_SUFFIXES: tuple[str, ...] = (
    "গুলো", "গুলা", "গুলোর", "গুলোকে", "গুলোতে", "ভাবেই", "ভাবে",
    "টার", "টির", "টাকে", "টাতে", "টায়", "টা", "টি",
    "তে", "ের", "র", "ে", "য়", "কে", "রা", "দের", "ও", "ই",
)

_SKEL1_TRANS = str.maketrans({"শ": "স", "ষ": "স", "ণ": "ন", "ী": "ি", "ঈ": "ই", "ূ": "ু", "ঊ": "উ", "য": "জ", "ৎ": "ত", "ঙ": "ং"})
_ASP_FOLD = str.maketrans({"ঝ": "জ", "ভ": "ব", "খ": "ক", "ঘ": "গ", "থ": "ত", "ধ": "দ", "ছ": "চ", "ফ": "প", "ঠ": "ট", "ঢ": "ড"})
_BAD_BN_SEQS = tuple("\u09cd" + c for c in "\u09df\u0985\u0986\u0987\u0988\u0989\u098a\u098f\u0990\u0993\u0994")
_BAD_BN_SEQS_LOOSE = tuple("\u09cd" + c for c in "\u09df\u0985\u0986\u0987\u0989\u098f\u0993") + ("\u09bc\u09bc",)


def nfc(text: str) -> str:
    return unicodedata.normalize("NFC", text)


def open_text_maybe_gz(path: pathlib.Path | str):
    return (gzip.open if str(path).endswith(".gz") else open)(path, "rt", encoding="utf-8", errors="ignore")


def gzip_bytes(raw: bytes) -> bytes:
    return gzip.compress(raw, compresslevel=9, mtime=0)


def b64_chunks(data: bytes, chunk_size: int = CHUNK_SIZE) -> list[str]:
    b64 = base64.b64encode(data).decode("ascii")
    return [b64[i : i + chunk_size] for i in range(0, len(b64), chunk_size)]


def emit_java_data_class(
    out_path: pathlib.Path | str, *, class_name: str, doc_lines: list[str],
    constants: list[str], chunk_blocks: list[tuple[str, list[str], bool]],
) -> None:
    """Emit a package-private Java data holder with gzip+Base64 chunk arrays."""
    lines = [f"package {JAVA_PKG};", "", "/**"] + [f" * {d}" if d else " *" for d in doc_lines]
    lines += [" */", f"final class {class_name} {{", f"    private {class_name}() {{}}", ""]
    lines.extend(f"    {c}" for c in constants)
    for header, chunks, is_field in chunk_blocks:
        indent = "        " if is_field else "            "
        lines.extend(["", f"    {header}"] + ([] if is_field else ["        return new String[] {"]))
        lines.extend(f'{indent}"{ch}"{"," if i + 1 < len(chunks) else ""}' for i, ch in enumerate(chunks))
        lines.extend(["    };"] if is_field else ["        };", "    }"])
    lines += ["}", ""]
    pathlib.Path(out_path).write_text("\n".join(lines), encoding="utf-8")


def decode_java_gzip_chunks(java_path: pathlib.Path | str, anchor: str) -> bytes:
    """Extract and gunzip a payload from a Java Base64 chunk array or external rambler_ml asset."""
    src = pathlib.Path(java_path).read_text(encoding="utf-8")
    m_arr = re.search(
        rf"static\s+(?:final\s+)?String\[\]\s+{re.escape(anchor)}\b",
        src,
    )
    if m_arr:
        idx = m_arr.start()
        b64 = "".join(re.findall(r'"([A-Za-z0-9+/=]+)"', src[idx : src.index("};", idx)]))
        return gzip.decompress(base64.b64decode(b64))
    asset_field = _ANCHOR_TO_ASSET_FIELD.get(anchor, "ASSET_NAME")
    m_asset = re.search(rf'\b{re.escape(asset_field)}\s*=\s*"([^"]+)"', src)
    if m_asset:
        asset_name = pathlib.PurePosixPath(m_asset.group(1)).name
        asset_path = ASSETS_DIR / asset_name
        if not asset_path.is_file():
            raise FileNotFoundError(f"Missing rambler_ml asset {asset_path} referenced by {java_path}")
        return gzip.decompress(asset_path.read_bytes())
    raise ValueError(f"Could not find {anchor} or {asset_field} in {java_path}")


def load_valid_lexicon(lexicon_java: pathlib.Path = LEXICON_JAVA, min_count: int = 0) -> set[str]:
    raw = decode_java_gzip_chunks(lexicon_java, "validDeltaGzipBase64Chunks").decode("utf-8")
    valid, prev = set(), ""
    for line in raw.splitlines():
        if not line:
            continue
        lcp = ord(line[0]) - 33
        lcp = lcp if 0 <= lcp <= len(prev) else 0
        prev = nfc((prev[:lcp] if lcp else "") + line[1:])
        valid.add(prev)
    if min_count and len(valid) < min_count:
        raise RuntimeError(f"Unexpectedly small lexicon: {len(valid)}")
    return valid


def load_spoken_lexicon(lexicon_java: pathlib.Path = LEXICON_JAVA) -> list[str]:
    return [nfc(line) for line in decode_java_gzip_chunks(lexicon_java, "spokenGzipBase64Chunks").decode("utf-8").splitlines() if line]


def load_english_words_java(java_path: pathlib.Path) -> set[str]:
    src = java_path.read_text(encoding="utf-8")
    if "ASSET_NAME" in src:
        return {w.lower() for w in decode_java_gzip_chunks(java_path, "ASSET_NAME").decode("ascii").split() if w}
    if "GZIP_BASE64_CHUNKS" in src:
        return {w.lower() for w in decode_java_gzip_chunks(java_path, "GZIP_BASE64_CHUNKS").decode("ascii").split() if w}
    return {w.lower() for m in re.finditer(r'"([a-z][a-z \']*)"', src) for w in m.group(1).split() if w}


def load_tier1_banglish_java(java_path: pathlib.Path, *, min_len: int = 1, max_len: int = 99) -> dict[str, str]:
    if not java_path.is_file():
        return {}
    src = java_path.read_text(encoding="utf-8")
    if "ASSET_NAME" in src:
        pairs = [line.split("\t", 1) for line in decode_java_gzip_chunks(java_path, "ASSET_NAME").decode("utf-8").splitlines() if "\t" in line]
    elif "GZIP_BASE64_CHUNKS" in src:
        pairs = [line.split("\t", 1) for line in decode_java_gzip_chunks(java_path, "GZIP_BASE64_CHUNKS").decode("utf-8").splitlines() if "\t" in line]
    else:
        pairs = [(m.group(1), m.group(2)) for m in re.finditer(r'(?:\\n|")([a-z]+)\\t([^\\n"]+)', src)]
    return {
        rom: bn for r, b in pairs
        if (rom := r.strip().lower()).isalpha() and min_len <= len(rom) <= max_len and (bn := nfc(b.strip()))
    }


def load_tsv_java_chunks(java_path: pathlib.Path, anchor: str = "gzipBase64Chunks") -> list[tuple[str, str]]:
    if not java_path.is_file():
        return []
    return [tuple(line.split("\t", 1)) for line in decode_java_gzip_chunks(java_path, anchor).decode("utf-8").splitlines() if "\t" in line]


def skeleton1(word: str) -> str:
    """Level-1 Bengali phonetic skeleton (mirrors GboardRamblerBanglaLexicon.skeleton1)."""
    s = nfc(word).replace("\u09a1\u09bc", "র").replace("\u09a2\u09bc", "র").replace("\u09dc", "র").replace("\u09dd", "র")
    return s.replace("\u09af\u09bc", "\u09df").translate(_SKEL1_TRANS).replace("\u0981", "")


def skeleton2(word: str) -> str:
    """Level-2 Bengali phonetic skeleton (mirrors GboardRamblerBanglaLexicon.skeleton2)."""
    w, pre, i = nfc(word), [], 0
    while i < len(w):
        if i + 2 < len(w) and w[i + 1] == "\u09cd" and w[i + 2] == "\u09af" and (i + 3 >= len(w) or w[i + 3] != "\u09bc"):
            pre.append(w[i])
            if i + 3 >= len(w) or w[i + 3] != "\u09be":
                pre.append("\u09c7")
            i += 3
        else:
            pre.append(w[i]); i += 1
    s1, out, i = skeleton1("".join(pre)), [], 0
    while i < len(s1):
        c = s1[i].translate(_ASP_FOLD)
        out.append(c)
        i += 3 if (i + 2 < len(s1) and s1[i + 1] == "\u09cd" and c == s1[i + 2].translate(_ASP_FOLD)) else 1
    return "".join(out)


def is_clean_bn_word(word: str, min_len: int = 3, max_len: int = 48, *, allow_hyphen: bool = False, strict_hasanta: bool = True) -> bool:
    """Validate Bengali grapheme structure (no orphan matras, illegal jofola, or trailing hasanta)."""
    if not word or len(word) < min_len or (max_len > 0 and len(word) > max_len):
        return False
    if not (BN_WORD_HYPHEN_RE if allow_hyphen else BN_WORD_RE).match(word):
        return False
    if word.endswith("\u09cd") or "\u09bc\u09bc" in word or any(b in word for b in (_BAD_BN_SEQS if strict_hasanta else _BAD_BN_SEQS_LOOSE)):
        return False
    n = len(word)
    for i, ch in enumerate(word):
        if strict_hasanta and ch == "\u09cd":
            if i == 0 or i + 1 >= n:
                return False
            prev, nxt = word[i - 1], word[i + 1]
            is_ae = prev in ("\u0985", "\u098f") and nxt == "\u09af" and i + 2 < n and word[i + 2] == "\u09be"
            prev_c = ("\u0995" <= prev <= "\u09b9") or ("\u09dc" <= prev <= "\u09df")
            nxt_c = ("\u0995" <= nxt <= "\u09b9") or ("\u09dc" <= nxt <= "\u09de")
            if (not is_ae and not (prev_c and nxt_c)) or (nxt == "\u09af" and i + 2 < n and word[i + 2] == "\u09bc"):
                return False
        if ("\u09be" <= ch <= "\u09cc") or ch == "\u09d7":
            if i == 0 or not (("\u0995" <= word[i - 1] <= "\u09b9") or ("\u09dc" <= word[i - 1] <= "\u09df") or word[i - 1] == "\u09bc"):
                return False
    return True


def levenshtein(a: str, b: str, max_dist: int | None = None) -> int:
    """Compute Levenshtein edit distance, with optional early exit (> max_dist returns max_dist + 1)."""
    if a == b:
        return 0
    la, lb = len(a), len(b)
    if max_dist is not None and abs(la - lb) > max_dist:
        return max_dist + 1
    if not la or not lb:
        return la or lb
    prev = list(range(lb + 1))
    for i, ca in enumerate(a, 1):
        curr, row_min = [i] + [0] * lb, i
        for j, cb in enumerate(b, 1):
            curr[j] = v = min(prev[j] + 1, curr[j - 1] + 1, prev[j - 1] + (ca != cb))
            if v < row_min:
                row_min = v
        if max_dist is not None and row_min > max_dist:
            return max_dist + 1
        prev = curr
    return prev[lb]


def fnv1a_32_bytes(data: bytes) -> int:
    h = 0x811C9DC5
    for b in data:
        h = ((h ^ b) * 0x01000193) & 0xFFFFFFFF
    return h
