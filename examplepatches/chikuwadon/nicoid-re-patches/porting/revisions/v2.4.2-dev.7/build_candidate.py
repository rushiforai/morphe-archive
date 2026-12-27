#!/usr/bin/env python3
"""Build the audited playback preferences, async delivery and login Back changes."""
import argparse
from concurrent.futures import ThreadPoolExecutor
from copy import copy
from io import BytesIO
from pathlib import Path
import re
import runpy
import subprocess
import sys
from tempfile import TemporaryDirectory
from zipfile import ZipFile

REV = Path(__file__).resolve().parent
ROOT = REV.parents[2]
tools = runpy.run_path(str(REV.parent / "v2.4.2-dev.6/build_candidate.py"))
api, assemble, replace, edit_method = (tools[key] for key in ("api", "assemble", "replace", "edit_method"))
BASE = "12842c45ce28e2ba37d80cac6cd1035d2d9e8927df9acb2d9360ca0ec180a44e"
PREVIOUS = "2.4.2-dev.6"
VERSION = "2.4.2-dev.7"
PREFS = "Le/e/a/PlaybackPreferences;"
DELIVERY = "Le/e/a/AsyncDelivery;"
LOGIN = "Lcom/sauzask/nicoid/ModernLoginActivity;"
LOGIN_CLIENT = LOGIN[:-1] + "$Client;"
BOOLEAN = "Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z"
STRING = "Landroid/content/SharedPreferences;->getString(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;"


def read_preference(raw, key, owner_method):
    def edit(body):
        marker = re.compile(r'    const-string ([vp]\d+), "' + re.escape(key) + r'"\n(?:(?!    const-string ).*?\n)*?'
                            r'    invoke-interface \{([vp]\d+), \1, ([vp]\d+)\}, ' +
                            re.escape(BOOLEAN if key == "comment_hide" else STRING))
        # The quality fallback can itself be a literal set after the selected key.
        if key != "comment_hide":
            marker = re.compile(r'    const-string ([vp]\d+), "' + re.escape(key) + r'"\n.{0,1100}?'
                                r'    invoke-interface \{([vp]\d+), \1, ([vp]\d+)\}, ' + re.escape(STRING), re.S)
        matches = list(marker.finditer(body))
        api.require(len(matches) == 1, f"Unexpected preference call: {key} in {owner_method}")
        match = matches[0]
        register, prefs, fallback = match.groups()
        first = body.index("    invoke-interface {", match.start())
        last = body.rindex("    invoke-interface {", match.start(), match.end())
        if key == "comment_hide":
            api.require(first == last, "Unexpected comment preference instructions")
            call = f"    invoke-static {{{prefs}, {fallback}}}, {PREFS}->commentsHidden(Landroid/content/SharedPreferences;Z)Z"
            return body[:match.start()] + call + body[match.end():]
        call = f"    invoke-static {{{prefs}, {register}, {fallback}}}, {PREFS}->selectedQuality(Landroid/content/SharedPreferences;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;"
        return body[:last] + call + body[match.end():]
    return edit_method(raw, owner_method, edit)


def modify_login(raw):
    def move(body, original, method):
        saved = body.replace(f".method protected {original}()V", f".method private {method}()V", 1)
        saved = saved.replace(f"    invoke-super {{p0}}, Landroid/app/Activity;->{original}()V\n", "")
        if original == "onStart":
            value, code = "0x1", "syncBackHistory"
        else:
            value, code = "0x0", "unregisterHistoryBack"
        framework = f"    invoke-super {{p0}}, Landroid/app/Activity;->{original}()V\n"
        update = f"""    const/4 v0, {value}
    iput-boolean v0, p0, {LOGIN}->backHistoryStarted:Z
    invoke-direct {{p0}}, {LOGIN}->{code}()V
"""
        if original == "onStart":
            wrapper = framework + update + "    return-void"
        else:
            wrapper = ("    :try_start_stop\n" + update + "    :try_end_stop\n"
                "    .catchall {:try_start_stop .. :try_end_stop} :stop_failed\n"
                + framework + "    return-void\n"
                "    :stop_failed\n    move-exception v0\n" + framework + "    throw v0")
        return f".method protected {original}()V\n    .registers 2\n" + wrapper + "\n.end method\n\n" + saved
    raw = edit_method(raw, "onStart()V", lambda body: move(body, "onStart", "registerHistoryBack"))
    raw = edit_method(raw, "onStop()V", lambda body: move(body, "onStop", "unregisterHistoryBack"))
    raw = replace(raw, ".field private backRegistration267:[Ljava/lang/Object;",
                  ".field private backHistoryStarted:Z\n\n.field private backRegistration267:[Ljava/lang/Object;")
    clear = f"    iput-object v0, p0, {LOGIN}->browser:Landroid/webkit/WebView;"
    raw = edit_method(raw, "releaseLoginBrowser(Landroid/webkit/WebView;Z)V", lambda body:
        replace(body, clear, clear + f"\n    invoke-direct {{p0}}, {LOGIN}->unregisterHistoryBack()V"))
    return raw + f"""
.method private syncBackHistory()V
    .registers 2
    iget-boolean v0, p0, {LOGIN}->backHistoryStarted:Z
    if-eqz v0, :clear
    iget-object v0, p0, {LOGIN}->browser:Landroid/webkit/WebView;
    if-eqz v0, :clear
    invoke-virtual {{v0}}, Landroid/webkit/WebView;->canGoBack()Z
    move-result v0
    if-eqz v0, :clear
    invoke-direct {{p0}}, {LOGIN}->registerHistoryBack()V
    return-void

    :clear
    invoke-direct {{p0}}, {LOGIN}->unregisterHistoryBack()V
    return-void
.end method

.method final onLoginHistoryChanged(Landroid/webkit/WebView;)V
    .registers 3
    iget-object v0, p0, {LOGIN}->browser:Landroid/webkit/WebView;
    if-ne v0, p1, :done
    invoke-direct {{p0}}, {LOGIN}->syncBackHistory()V
    :done
    return-void
.end method
"""


def helpers(classes):
    result = {}
    for name in tools["tools"]["base_tools"]["previous"].VERSIONS:
        raw = classes[name][1]
        api.require(PREVIOUS in raw, f"Missing version in {name}")
        result[name] = raw.replace(PREVIOUS, VERSION)
    raw = classes[LOGIN][1]
    result[LOGIN] = modify_login(raw)
    raw = classes[LOGIN_CLIENT][1]
    api.require("doUpdateVisitedHistory(" not in raw, "Login history hook already exists")
    result[LOGIN_CLIENT] = raw + f"""
.method public doUpdateVisitedHistory(Landroid/webkit/WebView;Ljava/lang/String;Z)V
    .registers 5
    invoke-super {{p0, p1, p2, p3}}, Landroid/webkit/WebViewClient;->doUpdateVisitedHistory(Landroid/webkit/WebView;Ljava/lang/String;Z)V
    iget-object v0, p0, {LOGIN_CLIENT}->owner:{LOGIN}
    invoke-virtual {{v0, p1}}, {LOGIN}->onLoginHistoryChanged(Landroid/webkit/WebView;)V
    return-void
.end method
"""

    owner = "Le/e/a/SettingsBackupData;"
    raw = classes[owner][1]
    def add_entry_hook(body, line):
        marker = body.index("    .line") if "    .line" in body else body.index("    new-instance")
        return body[:marker] + line + "\n\n" + body[marker:]
    raw = edit_method(raw, "encode(Ljava/util/Map;)Lorg/json/JSONObject;", lambda body:
        add_entry_hook(body, f"""    sget-object v0, {owner}->TYPES:Ljava/util/Map;
    invoke-static {{p0, v0}}, {PREFS}->normalizeExport(Ljava/util/Map;Ljava/util/Map;)Ljava/util/Map;
    move-result-object p0"""))
    result[owner] = edit_method(raw, "decode(Lorg/json/JSONObject;)Ljava/util/Map;", lambda body:
        add_entry_hook(body, f"""    sget-object v0, {owner}->TYPES:Ljava/util/Map;
    invoke-static {{p0, v0}}, {PREFS}->normalizeLegacyValues(Lorg/json/JSONObject;Ljava/util/Map;)V
    nop"""))

    owner = "Le/e/a/SearchSuggestions$Candidates;"
    result[owner] = edit_method(classes[owner][1],
        "lambda$2$e-e-a-SearchSuggestions$Candidates(Le/e/a/NetworkTask;ILjava/lang/String;Ljava/util/List;)V",
        lambda body: replace(body.replace("    :cond_0\n", ""), "    if-ne v0, p1, :cond_0",
            f"""    invoke-static {{v0, p1}}, {DELIVERY}->ownedBy(Ljava/lang/Object;Ljava/lang/Object;)Z
    move-result v0
    if-nez v0, :current_delivery
    return-void

    :current_delivery"""))
    owner = "Le/e/a/ShortImages$Job;"
    result[owner] = edit_method(classes[owner][1], "lambda$0$e-e-a-ShortImages$Job(Landroid/graphics/Bitmap;)V",
        lambda body: replace(replace(body.replace("    :cond_3\n", ""), "    if-eqz v4, :cond_3", "    if-eqz v4, :cond_1"),
            "    if-ne v5, v1, :cond_3",
            f"""    invoke-static {{v5, v1}}, {DELIVERY}->ownedBy(Ljava/lang/Object;Ljava/lang/Object;)Z
    move-result v5
    if-eqz v5, :cond_1"""))
    owner = "Le/e/a/Refresh192;"
    def refresh_owner(body):
        anchors = re.findall(r"^    if-eq v0, p1, (:cond_[a-f0-9]+)$", body, re.M)
        api.require(len(anchors) == 1, "Unexpected list refresh ownership check")
        label = anchors[0]
        return replace(body, f"    if-eq v0, p1, {label}",
            f"    invoke-static {{v0, p1}}, {DELIVERY}->ownedBy(Ljava/lang/Object;Ljava/lang/Object;)Z\n    move-result v0\n    if-nez v0, {label}")
    result[owner] = edit_method(classes[owner][1],
        "lambda$1(Ljava/lang/Object;Le/e/a/Refresh192$Session;Ljava/util/concurrent/atomic/AtomicInteger;Ljava/util/concurrent/atomic/AtomicInteger;Lorg/json/JSONObject;Ljava/lang/Object;)V",
        refresh_owner)
    for owner, key, method in (
        ("Le/e/a/Playback214;", "mobile_quality_mode", "mobileQuality(Landroid/content/Context;I)I"),
        ("Le/e/a/CastControls218;", "cast_fixed_quality", "fixed(Ljava/lang/Object;)I"),
    ):
        result[owner] = read_preference(classes[owner][1], key, method)
    return result


def patch_first_cast(raw):
    return read_preference(raw, "comment_hide", "e()V")


def patch_delta(classes):
    for owner, (_, raw) in classes.items():
        if owner in {"Le/e/a/t;", "Le/e/a/u;"}:
            location = raw.index('    const-string p2, "comment_hide"')
            header = raw[raw.rfind(".method ", 0, location):location].splitlines()[0]
            signature = header.rsplit(" ", 1)[-1]
            yield owner, read_preference(raw, "comment_hide", signature)
        if owner == "Le/e/a/d0;":
            location = raw.index('    const-string v2, "quality_mode"')
            header = raw[raw.rfind(".method ", 0, location):location].splitlines()[0]
            yield owner, read_preference(raw, "quality_mode", header.rsplit(" ", 1)[-1])


def patch_cast(data, work, cp, injected):
    result = BytesIO()
    with ZipFile(BytesIO(data)) as source, ZipFile(result, "w") as target:
        for entry in source.infolist():
            dex = source.read(entry)
            if entry.filename in {"entrypoints.dex", "sdk-3.dex"}:
                directory = work / entry.filename.removesuffix(".dex")
                classes = api.disassemble(dex, directory, cp)
                if entry.filename == "entrypoints.dex":
                    owner = "Lcom/sauzask/nicoid/NicoidChormecastSenderService;"
                    dex = assemble(classes, directory, cp, {owner: patch_first_cast(classes[owner][1])})
                else:
                    dex = assemble(classes, directory, cp, {}, injected)
            target.writestr(copy(entry), dex, compresslevel=9)
    return result.getvalue()


def build(base, inputs, output):
    api.require(tools["sha"](base) == BASE, "Unexpected verified dev.6 MPP")
    cp = ":".join(str(p) for p in sorted((inputs / "smali").rglob("*.jar")))
    api.require(bool(cp), "Missing smali inputs")
    with TemporaryDirectory() as directory, ZipFile(base) as original:
        work = Path(directory)
        classes, dex = work / "java", work / "dex"
        android = inputs / "android.jar"
        dex.mkdir()
        java = sorted(REV.glob("*.java"))
        subprocess.run(["java", "-jar", str(inputs / "ecj.jar"), "-8", "-proc:none", "-g:none",
                        "-cp", str(android), "-d", str(classes), *map(str, java)], check=True)
        subprocess.run(["java", "-jar", str(inputs / "ecj.jar"), "-8", "-proc:none",
                        "-cp", f"{android}:{classes}", "-d", str(work / "tests"),
                        str(REV / "tests/RuntimeMigrationTest.java")], check=True)
        subprocess.run(["java", "-cp", f"{android}:{classes}:{work / 'tests'}", "e.e.a.RuntimeMigrationTest"],
                       check=True)
        subprocess.run(["java", "-cp", str(inputs / "r8.jar"), "com.android.tools.r8.D8", "--release",
                        "--min-api", "28", "--no-desugaring", "--lib", str(android), "--output", str(dex),
                        *map(str, sorted(classes.rglob("*.class")))], check=True)
        injected = api.disassemble((dex / "classes.dex").read_bytes(), work / "new-helpers", cp)
        api.require(set(injected) == {DELIVERY, PREFS}, "Unexpected current helper definitions")
        with ThreadPoolExecutor(max_workers=2) as pool:
            sdk = pool.submit(patch_cast, original.read("nicoid/cast-sdk.zip"), work, cp, injected)
            helper_dex = api.disassemble(original.read("nicoid/helpers.mpe"), work / "helpers", cp)
            helper_result = assemble(helper_dex, work / "helpers", cp, helpers(helper_dex))
            delta = api.disassemble(original.read("nicoid/method-delta.dex"), work / "delta", cp)
            delta_changes = dict(patch_delta(delta))
            api.require(set(delta_changes) == {"Le/e/a/t;", "Le/e/a/u;", "Le/e/a/d0;"}, "Missing playback call sites")
            delta_result = assemble(delta, work / "delta", cp, delta_changes)
            sdk_result = sdk.result()
        updates = {
            "nicoid/helpers.mpe": helper_result,
            "nicoid/method-delta.dex": delta_result,
            "nicoid/cast-sdk.zip": sdk_result,
            "META-INF/MANIFEST.MF": replace(original.read("META-INF/MANIFEST.MF"),
                f"Version: {PREVIOUS}\r\n".encode(), f"Version: {VERSION}\r\n".encode()),
        }
        with ZipFile(output, "x") as target:
            for entry in original.infolist():
                target.writestr(copy(entry), updates[entry.filename] if entry.filename in updates
                                else original.read(entry), compresslevel=9)
    subprocess.run([sys.executable, str(ROOT / ".github/scripts/verify_android_mpp.py"), str(output), VERSION], check=True)
    print(f"{output.name} {tools['sha'](output)}")


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    for arg in ("base", "inputs", "output"):
        parser.add_argument(arg, type=lambda value: Path(value).resolve())
    args = parser.parse_args()
    build(args.base, args.inputs, args.output)
