#!/usr/bin/env python3
"""Build the integrated candidate from the audited dev.8 bundle."""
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
previous = runpy.run_path(str(REV.parent / "v2.4.2-dev.8/build_candidate.py"))
host = runpy.run_path(str(REV.parent / "v2.4.2-dev.4/build_candidate.py"))
api, assemble, replace, edit_method, sha = (
    previous[key] for key in ("api", "assemble", "replace", "edit_method", "sha")
)
BASE = "60a39acc29af63f4ef6f2cbcfc5a0bdfcf23b0a2f70bcbb01ef4b5edecdd990a"
OLD = previous["VERSION"]
VERSION = "2.4.2-dev.9"
TASK = "Le/e/a/NetworkTask;"
TRANSFER = "Le/e/a/PlaybackTransfer221;"
STATE = "Le/e/a/PlaybackTransfer221$Transfer;"
OPTIONS = "Le/e/a/PlaybackHandoffOptions;"
PREFERENCES = "Le/e/a/PlaybackPreferences;"
BACK = "Le/e/a/PlatformBackRegistration;"
CAST_HOST = "app/nicoid/patches/LateCastIntegrationKt.class"
PRUNE_HOST = "app/nicoid/patches/LegacyOkHttpPrune262.class"
SENDER = "Lcom/sauzask/nicoid/NicoidChormecastSenderService;"
FRAGMENT = "Lcom/sauzask/nicoid/NicoidVideoFragment;"


def network_task(raw):
    def finish(body):
        start = body.index("    iget-boolean")
        return body[:start] + f"""    :try_start_work
    iget-boolean v0, p0, {TASK}->cancelled:Z
    if-nez v0, :finished
    invoke-interface {{p1}}, Ljava/lang/Runnable;->run()V
    :try_end_work
    .catchall {{:try_start_work .. :try_end_work}} :failed
    :finished
    invoke-direct {{p0}}, {TASK}->finishWork()V
    return-void

    :failed
    move-exception v0
    invoke-direct {{p0}}, {TASK}->finishWork()V
    throw v0"""
    raw = edit_method(raw, "lambda$start$1$e-e-a-NetworkTask(Ljava/lang/Runnable;)V", finish)
    return raw + f"""
.method private declared-synchronized finishWork()V
    .registers 2
    monitor-enter p0
    :try_start_finish
    const/4 v0, 0x0
    iput-object v0, p0, {TASK}->future:Ljava/util/concurrent/Future;
    iput-object v0, p0, {TASK}->executor:Ljava/util/concurrent/ExecutorService;
    :try_end_finish
    .catchall {{:try_start_finish .. :try_end_finish}} :finish_failed
    monitor-exit p0
    return-void

    :finish_failed
    move-exception v0
    monitor-exit p0
    throw v0
.end method
"""


def edit_helpers(classes):
    changes = {}
    for owner in previous["tools"]["tools"]["base_tools"]["previous"].VERSIONS:
        raw = classes[owner][1]
        api.require(OLD in raw, f"Missing version in {owner}")
        changes[owner] = raw.replace(OLD, VERSION)

    changes[TASK] = network_task(classes[TASK][1])
    owner = "Le/e/a/Playback214;"
    def quality_at_start(body):
        body = replace(body,
            "    invoke-interface {v0, v1, v2}, Landroid/content/SharedPreferences;->getString(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;",
            f"    invoke-static {{v0, v1, v2}}, {PREFERENCES}->selectedQuality(Landroid/content/SharedPreferences;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;")
        mark = ("    invoke-static {p1, v0}, Le/e/a/Playback214;->mobileQuality(Landroid/content/Context;I)I"
                "\n\n    move-result v0")
        return replace(body, mark, f"""{mark}

    invoke-static {{p1, v0}}, {OPTIONS}->castQuality(Ljava/lang/Object;I)I
    move-result v0""")
    changes[owner] = edit_method(classes[owner][1], "begin(Ljava/lang/Object;Ljava/lang/String;)V",
                                 quality_at_start)

    def handoff(body):
        body = replace(body, ".registers 3", ".registers 4")
        mark = f"    iget-boolean v0, p0, {STATE}->toPopup:Z"
        return replace(body, mark, f"""    iget-object v0, p0, {STATE}->source:Ljava/lang/Object;
    iget-object v1, p0, {STATE}->target:Ljava/lang/Object;
    iget-boolean v2, p0, {STATE}->toPopup:Z
    invoke-static {{v0, v1, v2}}, {OPTIONS}->apply(Ljava/lang/Object;Ljava/lang/Object;Z)V

{mark}""")
    changes[TRANSFER] = edit_method(classes[TRANSFER][1], f"complete({STATE})V", handoff)

    owner = "Le/e/a/SearchSuggestions$Candidates;"
    def search_delivery(body):
        anchor = "    const/4 p1, 0x0"
        done = re.search(r"    if-eqz p1, (:cond_\w+)", body).group(1)
        return replace(body, anchor, f"""    invoke-virtual {{p1}}, {TASK}->cancelled()Z
    move-result v0
    if-nez v0, {done}

    const/4 p1, 0x0""")
    changes[owner] = edit_method(classes[owner][1],
        "lambda$2$e-e-a-SearchSuggestions$Candidates(Le/e/a/NetworkTask;ILjava/lang/String;Ljava/util/List;)V",
        search_delivery)

    owner = "Le/e/a/ShortImages$Job;"
    def thumbnail(body):
        first = body.index("    iget-object v3, v1, Le/e/a/ShortImages$Subscription;->placeholder")
        end = body.index("    .line 120", first)
        body = body[:first] + body[end:]
        mark = "    iput-object v1, v4, Le/e/a/ShortImages$Binding;->subscription:Le/e/a/ShortImages$Subscription;"
        return replace(body, mark, mark + """
    iget-object v3, v4, Le/e/a/ShortImages$Binding;->placeholder:Ljava/lang/ref/WeakReference;
    invoke-virtual {v3}, Ljava/lang/ref/WeakReference;->get()Ljava/lang/Object;
    move-result-object v3
    check-cast v3, Landroid/widget/TextView;
""")
    changes[owner] = edit_method(classes[owner][1],
        "lambda$0$e-e-a-ShortImages$Job(Landroid/graphics/Bitmap;)V", thumbnail)
    owner = "Le/e/a/Refresh192;"
    def refresh_delivery(body):
        mark = '    const-string v0, "\\u4e00'
        start = body.index(mark)
        return body[:start] + f"""    iget-object v0, p1, Le/e/a/Refresh192$Session;->list:Landroid/widget/ListView;
    invoke-virtual {{v0}}, Landroid/widget/ListView;->isAttachedToWindow()Z
    move-result v0
    if-nez v0, :attached
    invoke-static {{p0}}, {owner}->detach(Ljava/lang/Object;)V
    return-void

    :attached
""" + body[start:]
    changes[owner] = edit_method(classes[owner][1],
        "lambda$1(Ljava/lang/Object;Le/e/a/Refresh192$Session;Ljava/util/concurrent/atomic/AtomicInteger;Ljava/util/concurrent/atomic/AtomicInteger;Lorg/json/JSONObject;Ljava/lang/Object;)V",
        refresh_delivery)
    for owner, register, unregister in (
        ("Lcom/sauzask/nicoid/ModernLoginActivity;", "registerHistoryBack", "unregisterHistoryBack"),
        ("Le/e/a/NicoliveActivity;", "registerBack275", "unregisterBack275"),
    ):
        changes[owner] = back_registration(classes[owner][1], owner, register, unregister)
    return changes


def back_registration(raw, owner, register, unregister):
    api.require(".implements Ljava/lang/reflect/InvocationHandler;" in raw, "Missing Back callback handler")
    slot = f"{owner}->backRegistration267:[Ljava/lang/Object;"
    raw = edit_method(raw, f"{register}()V", lambda body: f""".method private {register}()V
    .registers 2
    iget-object v0, p0, {slot}
    invoke-static {{p0, p0, v0}}, {BACK}->register(Landroid/app/Activity;Ljava/lang/reflect/InvocationHandler;[Ljava/lang/Object;)[Ljava/lang/Object;
    move-result-object v0
    iput-object v0, p0, {slot}
    return-void""")
    return edit_method(raw, f"{unregister}()V", lambda body: f""".method private {unregister}()V
    .registers 3
    iget-object v0, p0, {slot}
    const/4 v1, 0x0
    iput-object v1, p0, {slot}
    invoke-static {{v0}}, {BACK}->unregister([Ljava/lang/Object;)V
    return-void""")


def patch_delta(raw, work, cp):
    def attach_cast_options(body):
        start = body.index(f"    const-class v6, {SENDER}")
        marker = "    invoke-static {v1, v2}, Le/e/a/v0;->a(Landroid/content/Context;Landroid/content/Intent;)V"
        end = body.index(marker, start)
        return body[:end] + f"""    invoke-static {{v0, v2}}, {OPTIONS}->writeCastOptions(Ljava/lang/Object;Landroid/content/Intent;)V
    nop

""" + body[end:]
    directory = work / "delta"
    classes = api.disassemble(raw, directory, cp)
    updated = edit_method(classes[FRAGMENT][1],
        "a(Landroid/view/LayoutInflater;Landroid/view/ViewGroup;Landroid/os/Bundle;)Landroid/view/View;",
        attach_cast_options)
    return assemble(classes, directory, cp, {FRAGMENT: updated})


def edit_sender(raw):
    mark = ".field public c:Lapp/nicoid/castmigration/NicoidCastServiceConnection;"
    raw = replace(raw, mark, mark + """

.field private castTransferComments:I

.field private volatile castTransferId:Ljava/lang/String;

.field private castTransferQuality:I""")
    def accept(body):
        mark = '    const-string p3, "title"'
        return replace(body, mark, f"""    invoke-static {{p0, p1}}, {OPTIONS}->readCastOptions(Ljava/lang/Object;Landroid/content/Intent;)V
    nop

{mark}""")
    raw = edit_method(raw, "onStartCommand(Landroid/content/Intent;II)I", accept)
    def display(body):
        mark = "    invoke-virtual {v0, v4, v5}, Lorg/json/JSONObject;->put(Ljava/lang/String;Z)Lorg/json/JSONObject;"
        start = body.index('    const-string v4, "comhide"')
        position = body.index(mark, start)
        return body[:position] + f"""    invoke-static {{p0, v5}}, {OPTIONS}->castCommentsHidden(Ljava/lang/Object;Z)Z
    move-result v5

""" + body[position:]
    return edit_method(raw, "e()V", display)


def patch_sdk(raw, work, cp, compiled):
    data = BytesIO()
    with ZipFile(BytesIO(raw)) as source, ZipFile(data, "w") as target:
        for entry in source.infolist():
            part = source.read(entry)
            if entry.filename == "entrypoints.dex":
                directory = work / "entrypoints"
                classes = api.disassemble(part, directory, cp)
                part = assemble(classes, directory, cp, {SENDER: edit_sender(classes[SENDER][1])})
            elif entry.filename == "sdk-3.dex":
                directory = work / "sdk3"
                classes = api.disassemble(part, directory, cp)
                part = assemble(classes, directory, cp, {PREFERENCES: compiled[PREFERENCES][1]},
                                {owner: compiled[owner] for owner in (OPTIONS, BACK)})
            target.writestr(copy(entry), part, compresslevel=9)
    return data.getvalue()


def compile_runtime(work, inputs, cp):
    java = work / "java"
    android = inputs / "android.jar"
    subprocess.run(["java", "-jar", str(inputs / "ecj.jar"), "-8", "-proc:none", "-g:none",
                    "-cp", str(android), "-d", str(java), *map(str, sorted(REV.glob("*.java")))], check=True)
    tests = sorted((REV / "tests").rglob("*.java"))
    subprocess.run(["java", "-jar", str(inputs / "ecj.jar"), "-8", "-proc:none",
                    "-cp", f"{android}:{java}", "-d", str(work / "test"), *map(str, tests)], check=True)
    subprocess.run(["java", "-cp", f"{android}:{java}:{work / 'test'}", "e.e.a.IntegrationTest"], check=True)
    dex = work / "dex"
    dex.mkdir()
    subprocess.run(["java", "-cp", str(inputs / "r8.jar"), "com.android.tools.r8.D8", "--release",
                    "--min-api", "28", "--lib", str(android), "--output", str(dex),
                    *map(str, sorted(java.rglob("*.class")))], check=True)
    compiled = api.disassemble((dex / "classes.dex").read_bytes(), work / "new-helpers", cp)
    api.require(set(compiled) == {PREFERENCES, OPTIONS, BACK}, "Unexpected Java class inventory")
    return compiled


def compile_cast_host(source, work, inputs, cp):
    workspace = work / "host"
    workspace.mkdir()
    ecj = inputs / "ecj.jar"
    morphe = inputs / "morphe-desktop-2.6.3-all.jar"
    gradle = inputs / "gradle-9.9.3-bin.zip"
    for path, expected in ((ecj, host["ECJ_SHA"]), (morphe, host["MORPHE_SHA"]),
                           (gradle, host["GRADLE_SHA"])):
        api.require(sha(path) == expected, f"Unexpected host build input: {path.name}")
    java_source = host["SOURCE"] / "java" / host["PRUNER"]
    reviewed_before = "2d38109d28fb9642ffb84bbece6ac8d32a6154d0a9e34c8c1bf45738b4ac3629"
    reviewed_after = "378aee149550ce63928d1d228e096de27b64c7a7e23a59577bb154a229951409"
    revised = workspace / java_source.name
    revised.write_text(replace(java_source.read_text(), reviewed_before, f"{reviewed_before} {reviewed_after}"))
    compiled = host["compile_host"](workspace, ecj, morphe, gradle, revised,
                                    REV / "LateCastIntegration.kt")
    expected = {CAST_HOST, PRUNE_HOST}
    api.require(compiled.keys() == expected, "Unexpected host build classes")
    dex = workspace / "dex"
    dex.mkdir()
    subprocess.run(["java", "-cp", str(inputs / "r8.jar"), "com.android.tools.r8.D8", "--release",
                    "--min-api", "28", "--no-desugaring", "--lib", str(inputs / "android.jar"),
                    "--output", str(dex), *map(str, compiled.values())], check=True)
    donor = api.disassemble((dex / "classes.dex").read_bytes(), workspace / "android-cast", cp)
    owners = {"L" + name.removesuffix(".class") + ";" for name in expected}
    api.require(set(donor) == owners, "Unexpected Cast loader inventory")
    directory = workspace / "root"
    classes = api.disassemble(source.read("classes.dex"), directory, cp)
    result = {name: executable.read_bytes() for name, executable in compiled.items()}
    result["classes.dex"] = assemble(classes, directory, cp, {owner: donor[owner][1] for owner in owners})
    return result


def build(base, inputs, output):
    api.require(sha(base) == BASE, "Unexpected verified dev.8 MPP")
    cp = ":".join(str(p) for p in sorted((inputs / "smali").rglob("*.jar")))
    api.require(bool(cp), "Missing smali inputs")
    with TemporaryDirectory() as directory, ZipFile(base) as source:
        work = Path(directory)
        # Host compilation and Android runtime payloads have disjoint inputs/output
        # directories; retain both audits, but overlap the independent work.
        with ThreadPoolExecutor(max_workers=2) as pool:
            host_result = pool.submit(compile_cast_host, source, work, inputs, cp)
            compiled = compile_runtime(work, inputs, cp)
            helper_dir = work / "helpers"
            classes = api.disassemble(source.read("nicoid/helpers.mpe"), helper_dir, cp)
            helper_result = assemble(classes, helper_dir, cp, edit_helpers(classes))
            sdk_result = patch_sdk(source.read("nicoid/cast-sdk.zip"), work, cp, compiled)
            delta_result = patch_delta(source.read("nicoid/method-delta.dex"), work, cp)
            host_updates = host_result.result()
        updates = {
            "nicoid/helpers.mpe": helper_result,
            "nicoid/cast-sdk.zip": sdk_result,
            "nicoid/method-delta.dex": delta_result,
            "META-INF/MANIFEST.MF": replace(source.read("META-INF/MANIFEST.MF"),
                f"Version: {OLD}\r\n".encode(), f"Version: {VERSION}\r\n".encode()),
        }
        updates.update(host_updates)
        api.require(updates.keys() <= set(source.namelist()), "Missing baseline entries")
        with ZipFile(output, "x") as target:
            for entry in source.infolist():
                target.writestr(copy(entry), updates[entry.filename] if entry.filename in updates
                                else source.read(entry), compresslevel=9)
    subprocess.run([sys.executable, str(ROOT / ".github/scripts/verify_android_mpp.py"), str(output), VERSION],
                   check=True)
    print(f"{output.name} {sha(output)}")


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    for argument in ("base", "inputs", "output"):
        parser.add_argument(argument, type=lambda path: Path(path).resolve())
    args = parser.parse_args()
    build(args.base, args.inputs, args.output)
