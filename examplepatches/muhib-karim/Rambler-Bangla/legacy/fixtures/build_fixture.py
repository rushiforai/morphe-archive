#!/usr/bin/env python3
"""Generate fixture smali + fixture profile from strings.json (single source)."""
import hashlib, json, os

HERE = os.path.dirname(os.path.abspath(__file__))
_ESC = str.maketrans({"\\": "\\\\", '"': '\\"', "\n": "\\n", "\r": "\\r", "\t": "\\t"})
KFD_TPL = (".class public Lkfd;\n.super Ljava/lang/Object;\n\n# Fixture stand-in for the stock cleanup builder:\n"
           "#   Lkfd;->d(Lhrl;Ljava/lang/String;ILqqi;Laebb;Ljava/lang/String;\n#            Laugd;Ljava/util/concurrent/atomic/AtomicBoolean;)V\n"
           "# p1 plays the role of the cleanup prompt assembled by the caller.\n"
           ".method public static d(Lhrl;Ljava/lang/String;ILqqi;Laebb;Ljava/lang/String;Laugd;Ljava/util/concurrent/atomic/AtomicBoolean;)V\n"
           '    .locals 3\n\n    const-string v1, "{ENABLED_LANGUAGES}"\n    const-string v2, "%s"\n'
           "    invoke-virtual {p1, v1, v2}, Ljava/lang/String;->replace(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Ljava/lang/String;\n"
           '    move-result-object v0\n\n    const-string v1, "{HINGLISH_OVERRIDE_RULE}"\n    const-string v2, "%s"\n'
           "    invoke-virtual {v0, v1, v2}, Ljava/lang/String;->replace(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Ljava/lang/String;\n"
           "    move-result-object v0\n\n    invoke-static {v0}, Lkew;->a(Ljava/lang/String;)V\n    return-void\n.end method\n")
KEW_TPL = (".class public Lkew;\n.super Ljava/lang/Object;\n\n# Fixture stand-in for the stock prompt owner: Lkew;->b(Ljava/lang/Object;)V\n"
           '.method public static b(Ljava/lang/Object;)V\n    .locals 1\n\n    const-string/jumbo v0, "%s"\n'
           "    invoke-static {v0}, Lkew;->a(Ljava/lang/String;)V\n    return-void\n.end method\n\n"
           ".method public static a(Ljava/lang/String;)V\n    .locals 0\n    return-void\n.end method\n")


def smali_escape(s):
    return s.translate(_ESC)


def sha(s):
    return hashlib.sha256(s.encode("utf-8")).hexdigest()


def main():
    with open(os.path.join(HERE, "strings.json"), encoding="utf-8") as fh: s = json.load(fh)
    prompt, rule, langs = s["fixture_big_prompt"], s["fixture_stock_rule"], s["fixture_enabled_languages"]
    src = os.path.join(HERE, "src")
    os.makedirs(src, exist_ok=True)
    files = {"kfd.smali": KFD_TPL % (smali_escape(langs), smali_escape(rule)), "kew.smali": KEW_TPL % smali_escape(prompt)}
    for cls, fn in {"Lhrl;": "hrl", "Lqqi;": "qqi", "Laebb;": "aebb", "Laugd;": "augd"}.items():
        files[fn + ".smali"] = ".class public %s\n.super Ljava/lang/Object;\n" % cls
    for fn, body in files.items():
        with open(os.path.join(src, fn), "w", encoding="utf-8") as fh: fh.write(body)
    profile = {
        "profile": "fixture-v1",
        "note": "Self-built synthetic fixture. Mirrors the documented 18.3.1 anchors with authored test strings; proves the patching pipeline end-to-end without any Google bytes.",
        "methods": {
            "cleanup_builder": {"class": "Lkfd;", "name": "d", "signature": "(Lhrl;Ljava/lang/String;ILqqi;Laebb;Ljava/lang/String;Laugd;Ljava/util/concurrent/atomic/AtomicBoolean;)V"},
            "prompt_owner": {"class": "Lkew;", "name": "b", "signature": "(Ljava/lang/Object;)V"},
        },
        "fingerprints": {
            "hinglish_override_rule": {"sha256": sha(rule), "bytes": len(rule.encode("utf-8"))},
            "lite_cleanup_prompt": {"sha256": sha(prompt), "bytes": len(prompt.encode("utf-8"))},
        },
        "anchors": {"enabled_languages_placeholder": "{ENABLED_LANGUAGES}", "hinglish_placeholder": "{HINGLISH_OVERRIDE_RULE}"},
        "extension_class": "Lcom/akshaykadam/pixelboard/extension/ramblerlite/GboardRamblerLiteScriptRuntime;",
    }
    with open(os.path.join(HERE, "fixture-profile.json"), "w", encoding="utf-8") as fh: json.dump(profile, fh, indent=2, ensure_ascii=False)
    print("fixture sources + profile generated\n  rule sha256:   %s\n  prompt sha256: %s" % (
        profile["fingerprints"]["hinglish_override_rule"]["sha256"], profile["fingerprints"]["lite_cleanup_prompt"]["sha256"]))


if __name__ == "__main__":
    main()
