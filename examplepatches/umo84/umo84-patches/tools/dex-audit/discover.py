#!/usr/bin/env python3
"""
Find every patch hook of a Telegram release by WHAT THE CODE DOES (signature + field reads +
strings + called types), not by its obfuscated name. Prints the findings and, with --kotlin, a
ready-to-paste Kotlin fingerprint block.

    python3 tools/dex-audit/discover.py telegram.apkm                  # report
    python3 tools/dex-audit/discover.py telegram.apkm --kotlin 1344    # + Kotlin block "Telegram1344..."
    python3 tools/dex-audit/discover.py telegram.apkm --json out.json

Exit code 1 when a hook could not be found uniquely.
"""
import json, os, struct, sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
from check_update import Ctx, prepare, has_field  # noqa: E402
from dexlib import load_all  # noqa: E402

U = "Lorg/telegram/tgnet/TLRPC$"
AL = "Ljava/util/ArrayList;"


def main():
    args = [a for a in sys.argv[1:] if not a.startswith("--")]
    if not args:
        print(__doc__)
        sys.exit(2)
    kotlin = None
    jsonout = None
    if "--kotlin" in sys.argv:
        kotlin = sys.argv[sys.argv.index("--kotlin") + 1]
        args = [a for a in args if a != kotlin]
    if "--json" in sys.argv:
        jsonout = sys.argv[sys.argv.index("--json") + 1]
        args = [a for a in args if a != jsonout]
    dex_dir, meta = prepare(args[0])
    ctx = Ctx(load_all(dex_dir))
    everything = [m for ms in ctx.cls.values() for m in ms]
    found, errors, extra = {}, [], {}

    def pick(role, cands, why):
        if len(cands) == 1:
            found[role] = cands[0]
        else:
            errors.append(f"{role}: {len(cands)} candidates ({why}) " + ", ".join(f"{m.cls}.{m.name}" for m in cands[:5]))

    def facts(m):
        return ctx.facts(m) if m.code_off else None

    # ---- MessagesController: only class with processUpdateArray(ArrayList x3, boolean, int): boolean
    x3 = [m for m in everything if m.params == [AL, AL, AL, "Z", "I"] and m.ret == "Z"]
    pick("ProcessUpdateArrayNormalFingerprint", x3, "processUpdateArray signature")
    if "ProcessUpdateArrayNormalFingerprint" not in found:
        report(found, errors, extra, meta, kotlin, jsonout)
        return
    MC = found["ProcessUpdateArrayNormalFingerprint"].cls
    mc = [m for m in ctx.cls[MC] if m.code_off]

    def in_mc(params, ret, test):
        return [m for m in mc if m.params == params and m.ret == ret and test(facts(m))]

    pick("SendTypingNormalFingerprint", in_mc(["I", "I", "J", "J", "Ljava/lang/String;"], "Z", lambda f: any("TL_messages_setTyping" in t for t in f["types"])), "setTyping")
    pick("IsChatNoForwardsNormalFingerprint", in_mc([U + "Chat;"], "Z", lambda f: has_field(f, "noforwards") and has_field(f, "migrated_to")), "noforwards+migrated_to")
    pick("IsUserFullNoForwardsNormalFingerprint", in_mc([U + "UserFull;"], "Z", lambda f: has_field(f, "noforwards_peer_enabled")), "noforwards_peer_enabled")
    if "IsChatNoForwardsNormalFingerprint" in found and "IsUserFullNoForwardsNormalFingerprint" in found:
        a, b = found["IsChatNoForwardsNormalFingerprint"], found["IsUserFullNoForwardsNormalFingerprint"]
        pick("IsPeerNoForwardsNormalFingerprint", in_mc(["J"], "Z", lambda f: (MC, a.name) in f["calls"] and (MC, b.name) in f["calls"]), "calls both noforwards checks")
    pick("GetRestrictionReasonNormalFingerprint", in_mc([AL], "Ljava/lang/String;", lambda f: "sensitive" in f["strs"]), "'sensitive' string")
    pick("ShowSensitiveContentNormalFingerprint", in_mc([], "Z", lambda f: has_field(f, "sensitive_enabled")), "sensitive_enabled getter")
    pick("IsSponsoredDisabledNormalFingerprint", in_mc([], "Z", lambda f: has_field(f, "sponsored_enabled")), "sponsored_enabled")
    # isPremiumUser(User): reads User.premium, uses NO config strings (the translation-feature gates also read premium but use strings)
    pick("PremiumUserNormalFingerprint", in_mc([U + "User;"], "Z", lambda f: has_field(f, "premium", "TLRPC$User") and not f["strs"]), "User.premium, no strings")
    pick("CheckPromoInfoInternalNormalFingerprint", in_mc(["Z"], "V", lambda f: any("TL_help_getPromoData" in t for t in f["types"])), "getPromoData")

    # ---- deleteMessagesByPush: (long,long,ArrayList)V in MC, only called from the push handler
    cands = []
    for m in mc:
        if m.params == ["J", "J", AL] and m.ret == "V":
            key = (m.cls, m.name, tuple(m.params), m.ret)
            callers = [x for x in everything if x.code_off and key in ctx.facts(x)["callsig"]]
            if len(callers) == 1 and callers[0].cls == "Lorg/telegram/messenger/PushListenerController;":
                cands.append(m)
    pick("DeleteMessagesByPushNormalFingerprint", cands, "only caller = push handler")

    # ---- UserConfig.isPremium(): ()Z, tiny, reads this.<User field> then User.premium
    cands = []
    for m in everything:
        if m.cls != MC and m.params == [] and m.ret == "Z" and m.code_off and not m.flags & 8:
            f = ctx.facts(m)
            if f["n"] <= 8 and has_field(f, "premium", "TLRPC$User") and any(x[1] == m.cls and x[3] == U + "User;" for x in f["fields"]):
                cands.append(m)
    pick("UserConfigPremiumNormalFingerprint", cands, "tiny getter of User.premium")

    # ---- MessageObject: static isMusicDocument(Document) with "audio/flac"
    mus = [m for m in everything if m.params == [U + "Document;"] and m.ret == "Z" and m.code_off and m.flags & 8 and "audio/flac" in ctx.facts(m)["strs"]]
    pick("DocumentIsMusicNormalFingerprint", mus, "audio/flac")
    if "DocumentIsMusicNormalFingerprint" in found:
        MO = found["DocumentIsMusicNormalFingerprint"].cls
        extra["MessageObject"] = MO
        pick("MessageObjectIsSecretMediaNormalFingerprint",
             [m for m in ctx.cls[MO] if m.params == [] and m.ret == "Z" and m.code_off and not m.flags & 8 and
              has_field(facts(m), "ttl", "TLRPC$Message") and has_field(facts(m), "ttl_seconds") and ("Ljava/lang/Math;", "max") in facts(m)["calls"] and
              any("TL_message_secret" in t for t in facts(m)["types"])], "ttl+ttl_seconds+Math.max")
        pick("SendScreenshotNotificationNormalFingerprint",
             [m for m in everything if m.params == ["J", MO, "Z"] and m.ret == "Z" and m.code_off and any("TL_messageActionScreenshotTaken" in t for t in ctx.facts(m)["types"])],
             "(long, MessageObject, boolean)Z + screenshot action")

    pick("StoriesReadReceiptNormalFingerprint",
         [m for m in everything if m.params == ["Lorg/telegram/tgnet/tl/TL_stories$PeerStories;", "Lorg/telegram/tgnet/tl/TL_stories$StoryItem;", "Z"] and m.ret == "Z"
          and m.code_off and any("TL_stories_readStories" in t for t in ctx.facts(m)["types"])], "readStories")

    # ---- FileLoadOperation.updateParams(): ()V with 128K and 512K constants and byte fields
    cands = []
    for m in everything:
        if m.params == [] and m.ret == "V" and m.code_off and not m.flags & 8 and "/" not in m.cls:
            f = ctx.facts(m)
            if 0x20000 in f["lits"] and 0x80000 in f["lits"] and any(x[0] == 0x5d for x in f["fields"]):
                cands.append(m)
    pick("FileLoadOperationUpdateParamsFingerprint", cands, "128K/512K + iput-byte")
    if "FileLoadOperationUpdateParamsFingerprint" in found:
        f = ctx.facts(found["FileLoadOperationUpdateParamsFingerprint"])
        extra["FileLoadOperation fields written"] = sorted({f"{x[2]}:{x[3]}" for x in f["fields"] if x[1] == found["FileLoadOperationUpdateParamsFingerprint"].cls and x[0] in (0x59, 0x5c, 0x5d)})

    # ---- SecretMediaViewer close method: (Z,Z)Z with Runnable.run and a Runnable field + MessageObject field
    smv = "Lorg/telegram/ui/SecretMediaViewer;"
    if "DocumentIsMusicNormalFingerprint" in found and smv in ctx.cls:
        MO = extra["MessageObject"]
        c = [m for m in ctx.cls[smv] if m.params == ["Z", "Z"] and m.ret == "Z" and m.code_off and ("Ljava/lang/Runnable;", "run") in ctx.facts(m)["calls"]
             and any(x[3] == "Ljava/lang/Runnable;" for x in ctx.facts(m)["fields"]) and any(x[3] == MO for x in ctx.facts(m)["fields"])]
        pick("SecretMediaViewerCloseFingerprint", c, "(Z,Z)Z + Runnable.run + MessageObject field")
        if c:
            f = ctx.facts(c[0])
            extra["SecretMediaViewer message field"] = sorted({x[2] for x in f["fields"] if x[3] == MO})
            extra["SecretMediaViewer Runnable fields"] = sorted({x[2] for x in f["fields"] if x[3] == "Ljava/lang/Runnable;"})

    # ---- push handler + notification owner + delete map class
    pl = "Lorg/telegram/messenger/PushListenerController;"
    ph = [m for m in ctx.cls.get(pl, []) if m.code_off and m.params == ["Ljava/lang/String;", "Ljava/lang/String;", "J"] and m.ret == "V" and "MESSAGE_DELETED" in ctx.facts(m)["strs"]]
    if len(ph) == 1:
        extra["push handler"] = ph[0].name
        cnt = {}
        for c_, n_, p_, r_ in ctx.facts(ph[0])["callsig"]:
            if len(p_) == 2 and p_[1] == "Z" and r_ == "V" and n_ and not c_.startswith(("Ljava", "Landroid")):
                cnt[(c_, n_, p_[0])] = cnt.get((c_, n_, p_[0]), 0) + 1
        # count real call sites
        sites = {}
        for pc, op, u in ctx.owner[pl].insns(ph[0]):
            if 0x6e <= op <= 0x72:
                c_, n_, p_, r_ = ctx.owner[pl].method_ref(u[1])
                if len(p_) == 2 and p_[1] == "Z" and r_ == "V" and not c_.startswith(("Ljava", "Landroid", "Lorg/telegram/tgnet", "Lorg/telegram/ui")):
                    sites[(c_, n_, p_[0])] = sites.get((c_, n_, p_[0]), 0) + 1
        two = [k for k, v in sites.items() if v == 2 and ctx.cls.get(k[2]) is not None]
        if len(two) == 1:
            extra["notificationOwner"], extra["notificationMethod"], extra["deleteMapClass"] = two[0]
        else:
            errors.append(f"push handler: expected one (map, boolean)V method called twice, got {two}")
    else:
        errors.append(f"push handler: {len(ph)} candidates with MESSAGE_DELETED")

    # ---- cached app-update static field
    sp = {}
    for m in everything:
        if m.code_off:
            for x in ctx.facts(m)["fields"]:
                if x[0] == 0x69 and "TL_help_appUpdate" in x[3]:
                    sp[(x[1], x[2])] = sp.get((x[1], x[2]), 0) + 1
    best = [k for k, v in sp.items() if v >= 3]
    if len(best) == 1:
        extra["updateCacheClass"], extra["updateCacheField"] = best[0]
    else:
        errors.append(f"update cache field: candidates {sp}")

    report(found, errors, extra, meta, kotlin, jsonout)


def report(found, errors, extra, meta, kotlin, jsonout):
    print("Telegram", meta.get("release_version", "?"), "code", meta.get("versioncode", "?"))
    print()
    for role, m in sorted(found.items()):
        print(f"  {role[:-len('Fingerprint')]:<46} {m.cls}->{m.name}({''.join(m.params)}){m.ret}")
    print()
    for k, v in extra.items():
        print(f"  {k}: {v}")
    if errors:
        print("\nNOT FOUND / AMBIGUOUS:")
        for e in errors:
            print("  -", e)
    if jsonout:
        json.dump({"found": {k: [m.cls, m.name, m.params, m.ret] for k, m in found.items()}, "extra": extra, "errors": errors}, open(jsonout, "w"), indent=2)
    if kotlin:
        print("\n// ---- paste into TelegramFingerprints.kt ----")
        for role, m in sorted(found.items()):
            ps = ", ".join('"%s"' % p.replace("$", "\\$") for p in m.params)
            plist = f"listOf({ps})" if m.params else "emptyList()"
            print(f"val Telegram{kotlin}{role} = Fingerprint(\n    definingClass = \"{m.cls}\", name = \"{m.name}\", returnType = \"{m.ret}\",\n    parameters = {plist},\n)")
    sys.exit(1 if errors else 0)


if __name__ == "__main__":
    main()
