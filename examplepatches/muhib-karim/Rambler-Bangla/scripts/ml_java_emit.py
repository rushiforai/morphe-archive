"""Shared helpers for Rambler Bangla lexicon, loanword, LM, and ML Java emitters."""
from __future__ import annotations

import base64, gzip, pathlib, re, unicodedata

REPO = pathlib.Path(__file__).resolve().parent.parent
JAVA_PKG = "com.akshaykadam.pixelboard.extension.rambler"
JAVA_DIR = REPO / "extensions/rambler-enhancements/src/main/java/com/akshaykadam/pixelboard/extension/rambler"
ASSETS_DIR = REPO / "extensions/rambler-enhancements/src/main/resources/rambler_ml"
LEXICON_JAVA = JAVA_DIR / "GboardRamblerBanglaLexiconData.java"
_ANCHOR_TO_ASSET_FIELD = {"spokenGzipBase64Chunks": "SPOKEN_ASSET_NAME", "validDeltaGzipBase64Chunks": "VALID_ASSET_NAME"}
CHUNK_SIZE = 48000
BN_WORD_RE, BN_WORD_HYPHEN_RE, BN_TOKEN_RE = re.compile(r"^[\u0980-\u09ff\u200c\u200d]+$"), re.compile(r"^[\u0980-\u09ff\u200c\u200d-]+$"), re.compile(r"[\u0980-\u09ff\u200c\u200d]+")

def parse_kv(spec: str, sep: str = ":") -> dict[str, str]: return dict(pair.split(sep, 1) for pair in spec.split())

CANONICAL_SPELLING_MAP: dict[str, str] = parse_kv(
    "জরুরী:জরুরি সরকারী:সরকারি গাড়ী:গাড়ি বাড়ী:বাড়ি শাড়ী:শাড়ি কাহিনী:কাহিনি শ্রেণী:শ্রেণি ধরণ:ধরন ধারনা:ধারণা দুরে:দূরে উচিৎ:উচিত জিনিষ:জিনিস পুরষ্কার:পুরস্কার "
    "নিশ্চই:নিশ্চয়ই ষ্টেশন:স্টেশন মাষ্টার:মাস্টার পোষ্ট:পোস্ট ভুত:ভূত বেশী:বেশি দেরী:দেরি বাকী:বাকি নীচে:নিচে চাকরী:চাকরি দামী:দামি রাজী:রাজি বিদেশী:বিদেশি ডিগ্রী:ডিগ্রি "
    "আসামী:আসামি দাবী:দাবি গরীব:গরিব ডাইনী:ডাইনি মুরগী:মুরগি দাদী:দাদি ঠাণ্ডা:ঠান্ডা তৈরী:তৈরি ইংরেজী:ইংরেজি পাখী:পাখি পৃথিবি:পৃথিবী ইতিমধ্যে:ইতোমধ্যে মূহুর্ত:মুহূর্ত "
    "মুহুর্ত:মুহূর্ত অদ্ভূত:অদ্ভুত পরিস্কার:পরিষ্কার আবিস্কার:আবিষ্কার সাধারন:সাধারণ কারন:কারণ দূর্ঘটনা:দুর্ঘটনা দূর্নীতি:দুর্নীতি দূর্বল:দুর্বল ভূল:ভুল ব্যাক্তি:ব্যক্তি "
    "ব্যাক্তিগত:ব্যক্তিগত ব্যাবহার:ব্যবহার ব্যাবসা:ব্যবসা ব্যাবস্থা:ব্যবস্থা ব্যাথা:ব্যথা ব্যাতিক্রম:ব্যতিক্রম ব্যাবহৃত:ব্যবহৃত ব্যাস্ত:ব্যস্ত ব্যাবহারিক:ব্যবহারিক "
    "ব্যাবসায়ী:ব্যবসায়ী ব্যাবস্থাপনা:ব্যবস্থাপনা সনাক্ত:শনাক্ত জানুয়ারী:জানুয়ারি ফেব্রুয়ারী:ফেব্রুয়ারি লাইব্রেরী:লাইব্রেরি ডিকশনারী:ডিকশনারি কোম্পানী:কোম্পানি "
    "ফ্যাক্টরী:ফ্যাক্টরি সেক্রেটারী:সেক্রেটারি ডায়রী:ডায়রি ব্যাটারী:ব্যাটারি মেমোরী:মেমোরি গ্যালারী:গ্যালারি স্টোরী:স্টোরি ক্যাটাগরী:ক্যাটাগরি হিস্টরী:হিস্টরি "
    "ইন্ডাস্ট্রী:ইন্ডাস্ট্রি এনার্জী:এনার্জি টেকনোলজী:টেকনোলজি পলিসী:পলিসি সিকিউরিটী:সিকিউরিটি কোয়ালিটী:কোয়ালিটি কমিউনিটী:কমিউনিটি ইউনিভার্সিটী:ইউনিভার্সিটি "
    "পার্টী:পার্টি কপী:কপি গ্যারান্টী:গ্যারান্টি স্ক্রীন:স্ক্রিন ডেক্সটপ:ডেস্কটপ"
)
BN_INFLECT_SUFFIXES: tuple[str, ...] = tuple("গুলো গুলা গুলোর গুলোকে গুলোতে ভাবেই ভাবে টার টির টাকে টা\u09a4\u09c7 টায় টা টি তে এর র ে য় কে রা দের ও ই".split())
_SKEL1_TRANS = str.maketrans({"শ": "স", "ষ": "স", "ণ": "ন", "ী": "ি", "ঈ": "ই", "ূ": "ু", "ঊ": "উ", "য": "জ", "ৎ": "ত", "ঙ": "ং"})
_ASP_FOLD = str.maketrans({"ঝ": "জ", "ভ": "ব", "খ": "ক", "ঘ": "গ", "থ": "ত", "ধ": "দ", "ছ": "চ", "ফ": "প", "ঠ": "ট", "ঢ": "ড"})
_BAD_BN_SEQS = tuple("\u09cd" + c for c in "\u09df\u0985\u0986\u0987\u0988\u0989\u098a\u098f\u0990\u0993\u0994")
_BAD_BN_SEQS_LOOSE = tuple("\u09cd" + c for c in "\u09df\u0985\u0986\u0987\u0989\u098f\u0993") + ("\u09bc\u09bc",)

def nfc(text: str) -> str: return unicodedata.normalize("NFC", text)
def open_text_maybe_gz(path: pathlib.Path | str): return (gzip.open if str(path).endswith(".gz") else open)(path, "rt", encoding="utf-8", errors="ignore")
def gzip_bytes(raw: bytes) -> bytes: return gzip.compress(raw, compresslevel=9, mtime=0)
def b64_chunks(data: bytes, chunk_size: int = CHUNK_SIZE) -> list[str]:
    b64 = base64.b64encode(data).decode("ascii"); return [b64[i : i + chunk_size] for i in range(0, len(b64), chunk_size)]

def emit_java_data_class(out_path: pathlib.Path | str, *, class_name: str, doc_lines: list[str], constants: list[str], chunk_blocks: list[tuple[str, list[str], bool]]) -> None:
    lines = [f"package {JAVA_PKG};", "", "/**"] + [f" * {d}" if d else " *" for d in doc_lines]
    lines += [" */", f"final class {class_name} {{", f"    private {class_name}() {{}}", ""] + [f"    {c}" for c in constants]
    for header, chunks, is_field in chunk_blocks:
        ind = "        " if is_field else "            "
        lines += ["", f"    {header}"] + ([] if is_field else ["        return new String[] {"])
        lines += [f'{ind}"{ch}"{"," if i + 1 < len(chunks) else ""}' for i, ch in enumerate(chunks)]
        lines += ["    };"] if is_field else ["        };", "    }"]
    pathlib.Path(out_path).write_text("\n".join(lines + ["}", ""]), encoding="utf-8")

def decode_java_gzip_chunks(java_path: pathlib.Path | str, anchor: str) -> bytes:
    src = pathlib.Path(java_path).read_text(encoding="utf-8")
    if (m_arr := re.search(rf"static\s+(?:final\s+)?String\[\]\s+{re.escape(anchor)}\b", src)):
        idx = m_arr.start(); return gzip.decompress(base64.b64decode("".join(re.findall(r'"([A-Za-z0-9+/=]+)"', src[idx : src.index("};", idx)]))))
    asset_field = _ANCHOR_TO_ASSET_FIELD.get(anchor, "ASSET_NAME")
    if (m_asset := re.search(rf'\b{re.escape(asset_field)}\s*=\s*"([^"]+)"', src)):
        ap = ASSETS_DIR / pathlib.PurePosixPath(m_asset.group(1)).name
        if not ap.is_file(): raise FileNotFoundError(f"Missing rambler_ml asset {ap} referenced by {java_path}")
        return gzip.decompress(ap.read_bytes())
    raise ValueError(f"Could not find {anchor} or {asset_field} in {java_path}")

def load_valid_lexicon(lexicon_java: pathlib.Path = LEXICON_JAVA, min_count: int = 0) -> set[str]:
    valid, prev = set(), ""
    for line in decode_java_gzip_chunks(lexicon_java, "validDeltaGzipBase64Chunks").decode("utf-8").splitlines():
        if not line: continue
        lcp = ord(line[0]) - 33
        prev = nfc((prev[: lcp if 0 <= lcp <= len(prev) else 0]) + line[1:]); valid.add(prev)
    if min_count and len(valid) < min_count: raise RuntimeError(f"Unexpectedly small lexicon: {len(valid)}")
    return valid

def load_spoken_lexicon(lexicon_java: pathlib.Path = LEXICON_JAVA) -> list[str]:
    return [nfc(line) for line in decode_java_gzip_chunks(lexicon_java, "spokenGzipBase64Chunks").decode("utf-8").splitlines() if line]

def load_english_words_java(java_path: pathlib.Path) -> set[str]:
    src = java_path.read_text(encoding="utf-8")
    for key in ("ASSET_NAME", "GZIP_BASE64_CHUNKS"):
        if key in src: return {w.lower() for w in decode_java_gzip_chunks(java_path, key).decode("ascii").split() if w}
    return {w.lower() for m in re.finditer(r'"([a-z][a-z \']*)"', src) for w in m.group(1).split() if w}

def load_tier1_banglish_java(java_path: pathlib.Path, *, min_len: int = 1, max_len: int = 99) -> dict[str, str]:
    if not java_path.is_file(): return {}
    src = java_path.read_text(encoding="utf-8")
    key = next((k for k in ("ASSET_NAME", "GZIP_BASE64_CHUNKS") if k in src), None)
    pairs = ([l.split("\t", 1) for l in decode_java_gzip_chunks(java_path, key).decode("utf-8").splitlines() if "\t" in l]
             if key else [(m.group(1), m.group(2)) for m in re.finditer(r'(?:\\n|")([a-z]+)\\t([^\\n"]+)', src)])
    return {rom: bn for r, b in pairs if (rom := r.strip().lower()).isalpha() and min_len <= len(rom) <= max_len and (bn := nfc(b.strip()))}

def load_tsv_java_chunks(java_path: pathlib.Path, anchor: str = "gzipBase64Chunks") -> list[tuple[str, str]]:
    return [tuple(l.split("\t", 1)) for l in decode_java_gzip_chunks(java_path, anchor).decode("utf-8").splitlines() if "\t" in l] if java_path.is_file() else []

def skeleton1(word: str) -> str:
    return nfc(word).replace("\u09a1\u09bc", "র").replace("\u09a2\u09bc", "র").replace("\u09dc", "র").replace("\u09dd", "র").replace("\u09af\u09bc", "\u09df").translate(_SKEL1_TRANS).replace("\u0981", "")

def skeleton2(word: str) -> str:
    w, pre, i = nfc(word), [], 0
    while i < len(w):
        if i + 2 < len(w) and w[i + 1] == "\u09cd" and w[i + 2] == "\u09af" and (i + 3 >= len(w) or w[i + 3] != "\u09bc"):
            pre.append(w[i]); i += 3
            if i >= len(w) or w[i] != "\u09be": pre.append("\u09c7")
        else: pre.append(w[i]); i += 1
    s1, out, i = skeleton1("".join(pre)), [], 0
    while i < len(s1):
        c = s1[i].translate(_ASP_FOLD); out.append(c)
        i += 3 if (i + 2 < len(s1) and s1[i + 1] == "\u09cd" and c == s1[i + 2].translate(_ASP_FOLD)) else 1
    return "".join(out)

def is_clean_bn_word(word: str, min_len: int = 3, max_len: int = 48, *, allow_hyphen: bool = False, strict_hasanta: bool = True) -> bool:
    if not word or len(word) < min_len or (max_len > 0 and len(word) > max_len) or not (BN_WORD_HYPHEN_RE if allow_hyphen else BN_WORD_RE).match(word): return False
    if word.endswith("\u09cd") or "\u09bc\u09bc" in word or any(b in word for b in (_BAD_BN_SEQS if strict_hasanta else _BAD_BN_SEQS_LOOSE)): return False
    n = len(word)
    for i, ch in enumerate(word):
        if strict_hasanta and ch == "\u09cd":
            if i == 0 or i + 1 >= n: return False
            prev, nxt = word[i - 1], word[i + 1]
            is_ae = prev in ("\u0985", "\u098f") and nxt == "\u09af" and i + 2 < n and word[i + 2] == "\u09be"
            prev_c, nxt_c = ("\u0995" <= prev <= "\u09b9") or ("\u09dc" <= prev <= "\u09df"), ("\u0995" <= nxt <= "\u09b9") or ("\u09dc" <= nxt <= "\u09de")
            if (not is_ae and not (prev_c and nxt_c)) or (nxt == "\u09af" and i + 2 < n and word[i + 2] == "\u09bc"): return False
        if (("\u09be" <= ch <= "\u09cc") or ch == "\u09d7") and (i == 0 or not (("\u0995" <= word[i - 1] <= "\u09b9") or ("\u09dc" <= word[i - 1] <= "\u09df") or word[i - 1] == "\u09bc")):
            return False
    return True

def levenshtein(a: str, b: str, max_dist: int | None = None) -> int:
    if a == b: return 0
    la, lb = len(a), len(b)
    if max_dist is not None and abs(la - lb) > max_dist: return max_dist + 1
    if not la or not lb: return la or lb
    prev = list(range(lb + 1))
    for i, ca in enumerate(a, 1):
        curr, row_min = [i] + [0] * lb, i
        for j, cb in enumerate(b, 1):
            curr[j] = v = min(prev[j] + 1, curr[j - 1] + 1, prev[j - 1] + (ca != cb))
            if v < row_min: row_min = v
        if max_dist is not None and row_min > max_dist: return max_dist + 1
        prev = curr
    return prev[lb]

def fnv1a_32_bytes(data: bytes) -> int:
    h = 0x811C9DC5
    for b in data: h = ((h ^ b) * 0x01000193) & 0xFFFFFFFF
    return h

def q8_quantize(arr) -> tuple[float, bytes]:
    import numpy as np
    sc = float(max(1e-6, np.max(np.abs(arr)) / 127.0)) if len(arr) else 1.0
    return sc, (np.clip(np.round(arr / sc), -127, 127).astype(np.int8) if len(arr) else np.zeros(0, dtype=np.int8)).tobytes()

def build_crf_dataset(seqs, feat_fn, num_classes: int, n_feats: int, *, weighted: bool = False, min_crf_len: int = 1):
    import numpy as np
    from scipy.sparse import csr_matrix
    rows, cols, vals, y_list, sw_list, by_len, row_id = [], [], [], [], [], {}, 0
    trans_c, start_c, end_c = np.ones((num_classes, num_classes)), np.ones(num_classes), np.ones(num_classes)
    for item in seqs:
        toks, labs, wgt = item if weighted else (item[0], item[1], 1.0)
        if len(toks) >= min_crf_len: by_len.setdefault(len(toks), []).append((row_id, float(wgt)) if weighted else row_id)
        start_c[labs[0]] += 1.0; end_c[labs[-1]] += 1.0
        for i in range(len(toks)):
            for c, v in feat_fn(toks, i).items(): rows.append(row_id); cols.append(c); vals.append(v)
            y_list.append(labs[i]); sw_list.append(wgt)
            if i > 0: trans_c[labs[i - 1], labs[i]] += 1.0
            row_id += 1
    X = csr_matrix((vals, (rows, cols)), shape=(row_id, n_feats), dtype=np.float32)
    y = np.array(y_list, dtype=np.int32)
    sw = np.array(sw_list, dtype=np.float32) if weighted else None
    return X, y, sw, by_len, trans_c, start_c, end_c

def train_linear_crf_torch(X_train, y_train, by_len, W, B, trans, start_trans, end_trans, *, epochs: int, batch_size: int, weighted: bool, end_mask_class: int | None, rng, log_prefix: str):
    import numpy as np, torch, torch.nn as nn
    device = torch.device("cuda" if torch.cuda.is_available() else "cpu")
    binary = (W.ndim == 1)
    w_p, b_p, t_p, st_p, en_p = (nn.Parameter(torch.tensor(a, dtype=torch.float32, device=device)) for a in (W if binary else W.T, B, trans, start_trans, end_trans))
    opt = torch.optim.AdamW([{"params": [w_p, b_p], "lr": 1.2e-2, "weight_decay": 2e-4}, {"params": [t_p, st_p, en_p], "lr": 2.5e-2, "weight_decay": 1e-3}])
    sched, n_feats = torch.optim.lr_scheduler.CosineAnnealingLR(opt, T_max=max(1, epochs)), X_train.shape[1]
    end_mask = None
    if end_mask_class is not None:
        end_mask = torch.zeros((1, 1, trans.shape[0]), dtype=torch.float32, device=device); end_mask[0, 0, end_mask_class] = -20.0
    for ep in range(epochs):
        tot_loss = tot_w = 0.0; lkeys = list(by_len); rng.shuffle(lkeys)
        for T in lkeys:
            items = by_len[T]; rng.shuffle(items)
            for b0 in range(0, len(items), batch_size):
                chunk = items[b0 : b0 + batch_size]; Bsz = len(chunk); offs = [it[0] if weighted else it for it in chunk]
                sub_X = X_train[np.concatenate([np.arange(o, o + T, dtype=np.int64) for o in offs])].tocoo()
                sp_mat = torch.sparse_coo_tensor(torch.tensor(np.vstack((sub_X.row, sub_X.col)), dtype=torch.long, device=device), torch.tensor(sub_X.data, dtype=torch.float32, device=device), size=(Bsz * T, n_feats), device=device)
                y_t = torch.tensor(np.stack([y_train[o : o + T] for o in offs]).astype(np.int64), dtype=torch.long, device=device)
                opt.zero_grad(set_to_none=True)
                if binary:
                    em = (torch.sparse.mm(sp_mat, w_p.unsqueeze(1)).squeeze(1) + b_p).view(Bsz, T); emit = torch.stack((-0.5 * em, 0.5 * em), dim=-1)
                else:
                    emit = (torch.sparse.mm(sp_mat, w_p) + b_p).view(Bsz, T, trans.shape[0]).clone()
                    if end_mask is not None: emit[:, -1:, :] = emit[:, -1:, :] + end_mask
                gold = emit.gather(2, y_t.unsqueeze(2)).squeeze(2).sum(dim=1) + st_p[y_t[:, 0]] + t_p[y_t[:, :-1], y_t[:, 1:]].sum(dim=1) + en_p[y_t[:, -1]]
                alpha = emit[:, 0, :] + st_p.unsqueeze(0)
                for step in range(1, T): alpha = torch.logsumexp(alpha.unsqueeze(2) + t_p.unsqueeze(0) + emit[:, step, :].unsqueeze(1), dim=1)
                nll = torch.logsumexp(alpha + en_p.unsqueeze(0), dim=1) - gold
                if weighted:
                    sw_t = torch.tensor([it[1] for it in chunk], dtype=torch.float32, device=device)
                    ((nll * sw_t).sum() / sw_t.sum().clamp_min(1.0)).backward(); tot_loss += float((nll * sw_t).sum().item()); tot_w += float(sw_t.sum().item())
                else:
                    nll.mean().backward(); tot_loss += float(nll.mean().item()) * Bsz; tot_w += Bsz
                torch.nn.utils.clip_grad_norm_([w_p, b_p, t_p, st_p, en_p], 5.0); opt.step()
        sched.step(); print(f"  {log_prefix} epoch {ep + 1}/{epochs}: avg_nll={tot_loss / max(1.0, tot_w):.4f}", flush=True)
    w_out = w_p.detach().cpu().numpy().astype(np.float32) if binary else w_p.detach().cpu().numpy().T.astype(np.float32)
    b_out = float(b_p.detach().cpu().item()) if binary else b_p.detach().cpu().numpy().astype(np.float32)
    return (w_out, b_out, *(p.detach().cpu().numpy().astype(np.float32) for p in (t_p, st_p, en_p)))
