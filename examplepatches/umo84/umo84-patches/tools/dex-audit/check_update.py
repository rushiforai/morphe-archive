#!/usr/bin/env python3
"""
Check which Morphe Telegram patches still work on a NEW Telegram release.

    python3 tools/dex-audit/check_update.py  telegram.apkm      # APKMirror bundle
    python3 tools/dex-audit/check_update.py  base.apk           # plain APK
    python3 tools/dex-audit/check_update.py  some_dex_dir/      # folder with classes*.dex

For every hook of the 13.4.3 fingerprint block ("Telegram1343...") it checks that
  1. the method still exists, exactly once, with the same class / name / signature, AND
  2. its body still looks like the original method (field reads, strings, called types) -
     R8 renames things each release, so the same name can end up on a different method.
Hard-coded names inside the patches (delete map class, notification owner, field names ...)
are checked too. The result is a per-patch verdict.

OK    -> the patch needs no code change; only add the new version to Constants.kt.
BROKEN -> that patch needs new fingerprints for this release (send the .apkm for an update).
No dependencies (pure Python 3). Does NOT prove the patch works at runtime - always test.
"""
import glob, json, os, re, struct, sys, tempfile, zipfile

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
from dexlib import load_all  # noqa: E402

KT = os.path.join(HERE, "../../patches/src/main/kotlin/app/template/patches/telegram")
PREFIX = "Telegram1343"
SHORT = lambda t: t.split("/")[-1].rstrip(";")


# ───────────────────────── input handling ─────────────────────────
def prepare(path):
    tmp = tempfile.mkdtemp(prefix="tgdex_")
    meta = {}
    if os.path.isdir(path):
        return path, meta
    z = zipfile.ZipFile(path)
    names = z.namelist()
    if "info.json" in names:
        try:
            meta = json.loads(z.read("info.json"))
        except Exception:
            pass
    apk = path
    if "base.apk" in names:  # .apkm / .xapk bundle
        apk = os.path.join(tmp, "base.apk")
        open(apk, "wb").write(z.read("base.apk"))
        z = zipfile.ZipFile(apk)
    for n in z.namelist():
        if re.fullmatch(r"classes\d*\.dex", n):
            z.extract(n, tmp)
    return tmp, meta


# ───────────────────────── fingerprint parsing ─────────────────────────
def read_fingerprints():
    """-> {role: [(prefix, (cls, name, params, ret)), ...]} newest version first"""
    src = open(os.path.join(KT, "TelegramFingerprints.kt"), encoding="utf-8").read()
    out = {}
    for b in re.split(r"\n(?=(?:private )?val \w+ = Fingerprint\()", src):
        m = re.match(r"(?:private )?val Telegram(\d{4})(\w+) = Fingerprint\(", b)
        if not m or int(m.group(1)) < 1343 or "definingClass" not in b:
            continue
        body = b.split("\n\n")[0]
        cls = re.search(r'definingClass = "([^"]+)"', body).group(1).replace("\\$", "$")
        name = re.search(r'\bname = "([^"]+)"', body).group(1)
        ret = re.search(r'returnType = "([^"]+)"', body).group(1).replace("\\$", "$")
        pm = re.search(r"parameters = (?:listOf\(([^)]*)\)|emptyList\(\))", body, re.S)
        params = [p.replace("\\$", "$") for p in re.findall(r'"([^"]+)"', (pm.group(1) or "") if pm else "")]
        out.setdefault(m.group(2), []).append((m.group(1), (cls, name, params, ret)))
    for v in out.values():
        v.sort(key=lambda x: x[0], reverse=True)
    return out


def patch_const(file, var):
    s = open(os.path.join(KT, file), encoding="utf-8").read()
    return re.search(r'val %s = "([^"]+)"' % var, s).group(1)


# ───────────────────────── dex helpers ─────────────────────────
class Ctx:
    def __init__(self, dexes):
        self.dexes = dexes
        self.cls = {}
        self.owner = {}
        for d in dexes:
            for c, ms in d.classes.items():
                self.cls[c] = ms
                self.owner[c] = d
        self._cache = {}

    def find(self, cls, name, params, ret):
        return [m for m in self.cls.get(cls, []) if m.name == name and m.params == params and m.ret == ret]

    def facts(self, m):
        k = (m.cls, m.name, tuple(m.params), m.ret)
        if k not in self._cache:
            d = self.owner[m.cls]
            strs, inv, fld = d.refs(m)
            types = set()
            lits = set()
            n = 0
            for pc, op, u in d.insns(m):
                n += 1
                if op in (0x22, 0x1f, 0x20, 0x23):
                    types.add(d.types[u[1]])
                elif op == 0x15:
                    lits.add(u[1] << 16)
                elif op == 0x14:
                    lits.add(u[1] | (u[2] << 16))
            self._cache[k] = dict(
                strs=set(strs),
                calls={(c, n_) for c, n_, p, r in inv},
                callsig={(c, n_, tuple(p), r) for c, n_, p, r in inv},
                fields={(o, f[0], f[1], f[2]) for o, f in fld},
                types=types, lits=lits, n=n,
            )
        return self._cache[k]


def has_field(f, name, cls_sub=None, ops=None):
    return any(x[2] == name and (cls_sub is None or cls_sub in x[1]) and (ops is None or x[0] in ops) for x in f["fields"])


def callers_of(ctx, cls, name, params, ret):
    key = (cls, name, tuple(params), ret)
    res = []
    for c, ms in ctx.cls.items():
        for m in ms:
            if m.code_off and key in ctx.facts(m)["callsig"]:
                res.append(m)
    return res


# ───────────────────────── semantic anchors ─────────────────────────
# fingerprint name -> (patch, predicate(facts, ctx, resolved) -> str|None  (None = OK, else reason))
def A_field(name, cls_sub=None):
    return lambda f, c, r: None if has_field(f, name, cls_sub) else f"no read of field '{name}'"


def A_type(sub):
    return lambda f, c, r: None if any(sub in t for t in f["types"]) else f"no use of type '{sub}'"


def A_str(s):
    return lambda f, c, r: None if s in f["strs"] else f"missing string '{s}'"


def a_peer_nofwd(f, c, r):
    need = [r.get("IsChatNoForwardsNormalFingerprint"), r.get("IsUserFullNoForwardsNormalFingerprint")]
    names = {(m.cls, m.name) for m in need if m}
    return None if names and names <= f["calls"] else "does not call the chat/userfull noforwards methods"


def a_update_array(f, c, r):
    m = r["ProcessUpdateArrayNormalFingerprint"]
    d = c.owner[m.cls]
    ins = list(d.insns(m))
    want = {"TL_update$TL_updateDeleteMessages", "TL_update$TL_updateDeleteChannelMessages"}
    got = set()
    for i in range(1, len(ins) - 1):
        pc, op, u = ins[i]
        if 0x6e <= op <= 0x72:
            cc, n, p, rt = d.method_ref(u[1])
            if cc == "Ljava/util/ArrayList;" and n == "addAll" and rt == "Z":
                prev = ins[i - 1]
                if 0x52 <= prev[1] <= 0x5f:
                    fr = d.field_ref(prev[2][1])
                    if fr[1] == "messages" and SHORT(fr[0]) in want:
                        if ins[i + 1][1] == 0x0a:
                            return "addAll result is consumed (move-result follows) - nop hook unsafe"
                        got.add(SHORT(fr[0]))
    return None if got == want else f"expected 2 remote-delete addAll sites, found {sorted(got)}"


def a_push_only(f, c, r):
    m = r["DeleteMessagesByPushNormalFingerprint"]
    cs = callers_of(c, m.cls, m.name, m.params, m.ret)
    ok = len(cs) == 1 and cs[0].cls == "Lorg/telegram/messenger/PushListenerController;"
    return None if ok else f"callers are {[x.cls + '.' + x.name for x in cs]} (expected only the push handler)"


def a_download(f, c, r):
    m = r["FileLoadOperationUpdateParamsFingerprint"]
    need = {("n", "I"), ("o", "B"), ("p", "B"), ("q", "I")}
    wrote = {(x[2], x[3][-1] if x[3].startswith("L") is False else x[3]) for x in f["fields"] if x[1] == m.cls and x[0] in (0x59, 0x5b, 0x5c, 0x5d, 0x5e, 0x5f)}
    ok_lits = 0x20000 in f["lits"] and 0x80000 in f["lits"]
    if not ok_lits:
        return "chunk-size constants 128K/512K not found"
    return None if need <= wrote else f"patch writes n:I o:B p:B q:I but method writes {sorted(wrote)}"


def a_secret_close(f, c, r):
    m = r["SecretMediaViewerCloseFingerprint"]
    mo = r["MessageObjectIsSecretMediaNormalFingerprint"].cls
    fld = {(x[2], x[3]) for x in f["fields"] if x[1] == m.cls}
    ok = ("o1", "Ljava/lang/Runnable;") in fld and ("g0", mo) in fld
    run = ("Ljava/lang/Runnable;", "run") in f["calls"]
    return None if ok and run else "close method no longer has fields o1:Runnable + g0:<MessageObject> and Runnable.run()"


RULES = {
    "IsSponsoredDisabledNormalFingerprint": ("Remove ads", A_field("sponsored_enabled")),
    "PremiumUserNormalFingerprint": ("Unlock Premium", A_field("premium", "TLRPC$User")),
    "UserConfigPremiumNormalFingerprint": ("Unlock Premium", A_field("premium", "TLRPC$User")),
    "SendTypingNormalFingerprint": ("Hide typing indicator", A_type("TL_messages_setTyping")),
    "SendScreenshotNotificationNormalFingerprint": ("Anti-screenshot notification", A_type("TL_messageActionScreenshotTaken")),
    "IsChatNoForwardsNormalFingerprint": ("Bypass content restrictions", A_field("noforwards", "TLRPC$Chat")),
    "IsUserFullNoForwardsNormalFingerprint": ("Bypass content restrictions", A_field("noforwards_peer_enabled")),
    "IsPeerNoForwardsNormalFingerprint": ("Bypass content restrictions", a_peer_nofwd),
    "GetRestrictionReasonNormalFingerprint": ("Bypass channel restrictions", A_str("sensitive")),
    "ShowSensitiveContentNormalFingerprint": ("Bypass channel restrictions", A_field("sensitive_enabled")),
    "DocumentIsMusicNormalFingerprint": ("Voice to music", A_str("audio/flac")),
    "StoriesReadReceiptNormalFingerprint": ("Hide Stories read status", A_type("TL_stories_readStories")),
    "FileLoadOperationUpdateParamsFingerprint": ("Download speed boost", a_download),
    "ProcessUpdateArrayNormalFingerprint": ("Anti-delete messages", a_update_array),
    "DeleteMessagesByPushNormalFingerprint": ("Anti-delete messages", a_push_only),
    "MessageObjectIsSecretMediaNormalFingerprint": ("Anti-disappearing media", lambda f, c, r: None if has_field(f, "ttl") and has_field(f, "ttl_seconds") and ("Ljava/lang/Math;", "max") in f["calls"] else "no ttl/ttl_seconds/Math.max logic"),
    "SecretMediaViewerCloseFingerprint": ("Anti-disappearing media", a_secret_close),
    "CheckPromoInfoInternalNormalFingerprint": ("Disable auto-update", A_type("TL_help_getPromoData")),
}


# ───────────────────────── extra (non-fingerprint) checks ─────────────────────────
def extra_checks(ctx, resolved, used):
    res = []  # (patch, label, reason|None)
    # Anti-delete: hard-coded map class / notification owner in the push handler
    ad = open(os.path.join(KT, "content/TelegramAntiDeletePatch.kt"), encoding="utf-8").read()
    builds = re.findall(r'AntiDeleteBuild\(\s*Telegram(\d+)ProcessUpdateArrayNormalFingerprint,\s*Telegram\d+DeleteMessagesByPushNormalFingerprint,\s*"([^"]+)",\s*"([^"]+)"', ad)
    want = used.get("ProcessUpdateArrayNormalFingerprint")
    sel = [b for b in builds if b[0] == want]
    if resolved.get("ProcessUpdateArrayNormalFingerprint") is None or not sel:
        res.append(("Anti-delete messages", "AntiDeleteBuild entry for this release", "no matching build entry (mapClass / notificationOwner unknown)"))
        mapc = notif = ""
    else:
        mapc, notif = sel[0][1], sel[0][2]
    push = [m for m in ctx.cls.get("Lorg/telegram/messenger/PushListenerController;", [])
            if m.name == "lambda$processRemoteMessage$6" and m.params == ["Ljava/lang/String;", "Ljava/lang/String;", "J"] and m.ret == "V"]
    if not push:
        res.append(("Anti-delete messages", "push handler lambda$processRemoteMessage$6", "method not found"))
    else:
        f = ctx.facts(push[0])
        calls = [x for x in f["callsig"] if x[0] == notif and x[1] == "M" and x[2] == (mapc, "Z") and x[3] == "V"]
        why = None
        if "MESSAGE_DELETED" not in f["strs"]:
            why = "string MESSAGE_DELETED missing"
        elif not calls:
            why = f"no call to {notif}->M({mapc}Z)V (patch constants mapClass1343/notificationOwner1343 are stale)"
        res.append(("Anti-delete messages", f"push handler uses {notif}.M({mapc}, Z)", why))
    # delete map class must still have get(J)Object and remove(J)V
    mm = ctx.cls.get(mapc, [])
    ok = any(m.name == "f" and m.params == ["J"] and m.ret == "Ljava/lang/Object;" for m in mm)
    res.append(("Anti-delete messages", f"map class {mapc} still exists", None if ok else "class or its get(J) method missing"))
    # Disable auto-update: cached update field
    au = open(os.path.join(KT, "ads/TelegramDisableAutoUpdatePatch.kt"), encoding="utf-8").read()
    caches = re.findall(r'private val telegram\d+UpdateObjectStoreFingerprint = Fingerprint\(.*?definingClass = "([^"]+)",\s*name = "([^"]+)"', au, re.S)
    best = ("", "", 0)
    for ucls, ufld in caches:
        n = 0
        for c, ms in ctx.cls.items():
            for m in ms:
                if m.code_off:
                    for x in ctx.facts(m)["fields"]:
                        if x[0] == 0x69 and x[1] == ucls and x[2] == ufld and "TL_help_appUpdate" in x[3]:
                            n += 1
        if n > best[2]:
            best = (ucls, ufld, n)
    res.append(("Disable auto-update", f"update cache {best[0] or '?'}.{best[1]} (sput-object sites={best[2]})", None if best[2] >= 3 else "no known update-cache field is written from enough places - class/field renamed?"))
    # Bypass integrity: SafetyNet keys + ConnectionsManager certificate call
    sn = [m for c, ms in ctx.cls.items() for m in ms if m.code_off and {"basicIntegrity", "ctsProfileMatch"} <= ctx.facts(m)["strs"]]
    res.append(("Bypass integrity check", "SafetyNet response parser", None if len(sn) == 1 else f"found {len(sn)} candidates"))
    cm = ctx.find("Lorg/telegram/tgnet/ConnectionsManager;", "<init>", ["I"], "V")
    ok = bool(cm) and ("Lorg/telegram/messenger/Utilities;", "f", ("[B",), "Ljava/lang/String;") in ctx.facts(cm[0])["callsig"]
    res.append(("Bypass integrity check", "ConnectionsManager certificate hash call", None if ok else "Utilities.f([B) call missing"))
    return res


# ───────────────────────── main ─────────────────────────
def main():
    if len(sys.argv) < 2:
        print(__doc__)
        sys.exit(2)
    dex_dir, meta = prepare(sys.argv[1])
    ctx = Ctx(load_all(dex_dir))
    fps_by_role = read_fingerprints()
    verdict = {}  # patch -> list of (label, reason|None)
    resolved, fps, used = {}, {}, {}
    for role, cands in fps_by_role.items():
        resolved[role], used[role] = None, cands[0][0]
        fps[role] = cands[0][1]
        fallback = None
        for prefix, fp in cands:
            hits = ctx.find(*fp)
            if len(hits) != 1:
                continue
            if fallback is None:
                fallback = (hits[0], prefix, fp)
            rule = RULES.get(role, (None, None))[1]
            ok = True
            if rule:
                try:  # a candidate from another release can be an unrelated method with the same name
                    ok = rule(ctx.facts(hits[0]), ctx, {}) is None
                except Exception:
                    ok = True  # rule needs other hooks; judged later
            if ok:
                resolved[role], used[role], fps[role] = hits[0], prefix, fp
                break
        else:
            if fallback:
                resolved[role], used[role], fps[role] = fallback
    for key, (patch, rule) in RULES.items():
        if key not in fps:
            continue
        cls, name, params, ret = fps[key]
        m = resolved[key]
        label = f"{cls}->{name}"
        if m is None:
            reason = "class/method not found" if not ctx.cls.get(cls) or not ctx.find(cls, name, params, ret) else "matches several methods"
        else:
            try:
                reason = rule(ctx.facts(m), ctx, resolved)
            except Exception as e:  # a dependency hook is itself missing
                reason = f"cannot verify ({type(e).__name__}: another hook this check depends on is missing)"
        verdict.setdefault(patch, []).append((label, reason))
    for patch, label, reason in extra_checks(ctx, resolved, used):
        verdict.setdefault(patch, []).append((label, reason))
    # patches with nothing to check in bytecode
    for patch in ("Disable telemetry and analytics", "Disable channel switching"):
        verdict.setdefault(patch, [("no bytecode hook (manifest / no-op)", None)])

    print("Telegram:", meta.get("pname", "?"), meta.get("versionname", meta.get("version_name", "")), meta.get("versioncode", meta.get("version_code", "")))
    print()
    broken = 0
    for patch in sorted(verdict):
        bad = [(l, r) for l, r in verdict[patch] if r]
        broken += bool(bad)
        print(("BROKEN " if bad else "OK     ") + patch)
        for l, r in bad:
            print(f"          - {l}: {r}")
    print()
    print(f"{len(verdict) - broken} of {len(verdict)} patches look unchanged.")
    print("Reminder: patches not listed above (Morphe Settings, Plus/Web variants) are not covered.")
    sys.exit(1 if broken else 0)


if __name__ == "__main__":
    main()
