"""Build the local watch history fix on the exact verified dev.3 bundle."""
from copy import copy
from pathlib import Path
import re
import runpy
import sys
from tempfile import TemporaryDirectory
from zipfile import ZipFile

HERE = Path(__file__).resolve().parent
PREVIOUS = runpy.run_path(str(HERE.parent / "v2.4.4-dev.3/build_candidate.py"))
api, assemble, replace = (PREVIOUS[key] for key in ("api", "assemble", "replace"))
OLD, NEW = "2.4.4-dev.3", "2.4.4-dev.4"
BASE_SHA = "a74476c6cd29a9ea03b80115cf32de5f1a068e2a0f1d91dfea94d0dd700c5a68"
HISTORY = "Le/e/a/HistoryLimit120;"
FILTER = "Le/e/a/ContentFilter;"
STORE = "Le/e/a/v0;"
MERGE = "merge(Lorg/json/JSONArray;Lorg/json/JSONObject;I)Lorg/json/JSONArray;"

CONFIGURED_LIMIT = """.method public static configuredLimit(Landroid/content/Context;)I
    .registers 3

    invoke-static {p0}, Le/e/a/HistoryLimit120;->preferences(Landroid/content/Context;)Landroid/content/SharedPreferences;
    move-result-object p0
    const-string v0, "local_watch_history_limit"
    const/4 v1, -0x1
    invoke-interface {p0, v0, v1}, Landroid/content/SharedPreferences;->getInt(Ljava/lang/String;I)I
    move-result p0
    return p0
.end method
"""


def method(raw, signature):
    matches = re.findall(
        rf"(?m)^\.method [^\n]*\s{re.escape(signature)}\n[\s\S]*?^\.end method\n",
        raw,
    )
    api.require(len(matches) == 1, "Expected one method: " + signature)
    return matches[0]


def patch_history(raw, merge):
    for signature in (
        "<clinit>()V",
        "adjust(ILorg/json/JSONArray;Landroid/content/Context;)Lorg/json/JSONArray;",
        "id(Lorg/json/JSONObject;)Ljava/lang/String;",
        "remember(Lorg/json/JSONObject;)V",
    ):
        raw = replace(raw, method(raw, signature), "")
    start = raw.index(".field private static final pending:")
    end = raw.index(".end field", start) + len(".end field")
    raw = replace(raw, raw[start:end], "")
    merge = replace(merge, f".method static {MERGE}", f".method public static {MERGE}")
    return raw.rstrip() + "\n\n" + CONFIGURED_LIMIT + "\n" + merge


def patch_store(raw):
    old = f"""    invoke-static {{p0, p1, p2}}, {HISTORY}->adjust(ILorg/json/JSONArray;Landroid/content/Context;)Lorg/json/JSONArray;

    move-result-object p1

"""
    raw = replace(raw, old, "")
    return raw.rstrip() + "\n\n" + (HERE / "history_record.smali").read_text()


def build(base, smali, history_dex, output):
    api.require(api.sha(base.read_bytes()) == BASE_SHA, "Expected verified dev.3")
    cp = ":".join(str(p.resolve()) for p in sorted(smali.rglob("*.jar")))
    api.require(bool(cp), "Missing pinned smali")
    helpers, delta, manifest = "nicoid/helpers.mpe", "nicoid/method-delta.dex", "META-INF/MANIFEST.MF"
    with TemporaryDirectory() as tmp, ZipFile(base) as original:
        work = Path(tmp)
        h, d = work / "helpers", work / "delta"
        helper_classes = api.disassemble(original.read(helpers), h, cp)
        delta_classes = api.disassemble(original.read(delta), d, cp)
        compiled = api.disassemble(history_dex.read_bytes(), work / "history", cp)
        api.require(set(compiled) == {"Le/e/a/HistoryRecord;"}, "Unexpected history class list")
        merge = method(compiled["Le/e/a/HistoryRecord;"][1], MERGE)
        api.require("Le/e/a/HistoryRecord;" not in merge, "Merge depends on the compiler input class")
        versions = PREVIOUS["PREVIOUS"]["PREVIOUS"]["PREVIOUS"]["DEV1"]["base"]["base_tools"]["previous"].VERSIONS
        changes = {}
        for owner in versions:
            raw = helper_classes[owner][1]
            api.require(OLD in raw, "Missing version in " + owner)
            changes[owner] = raw.replace(OLD, NEW)
        changes[HISTORY] = patch_history(helper_classes[HISTORY][1], merge)
        changes[FILTER] = replace(helper_classes[FILTER][1],
                                  f"    invoke-static {{p0}}, {HISTORY}->remember(Lorg/json/JSONObject;)V\n\n",
                                  "")
        updates = {
            helpers: assemble(helper_classes, h, cp, changes),
            delta: assemble(delta_classes, d, cp, {STORE: patch_store(delta_classes[STORE][1])}),
            manifest: replace(original.read(manifest), f"Version: {OLD}\r\n".encode(),
                              f"Version: {NEW}\r\n".encode()),
        }
        with ZipFile(output, "x") as candidate:
            for info in original.infolist():
                candidate.writestr(copy(info), updates.get(info.filename, original.read(info.filename)), compresslevel=9)
        with ZipFile(output) as candidate:
            api.require(candidate.testzip() is None and candidate.namelist() == original.namelist(),
                        "Invalid candidate layout")
            for name in candidate.namelist():
                api.require(candidate.read(name) == updates.get(name, original.read(name)), "MPP member " + name)
    print(NEW, api.sha(output.read_bytes()))


if __name__ == "__main__":
    build(*map(Path, sys.argv[1:]))
