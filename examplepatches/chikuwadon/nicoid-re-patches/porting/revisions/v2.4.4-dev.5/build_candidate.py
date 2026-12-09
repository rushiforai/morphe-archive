"""Build the local history refresh fix on the exact verified dev.4 bundle."""
from copy import copy
from pathlib import Path
import re
import runpy
import sys
from tempfile import TemporaryDirectory
from zipfile import ZipFile

HERE = Path(__file__).resolve().parent
PREVIOUS = runpy.run_path(str(HERE.parent / "v2.4.4-dev.4/build_candidate.py"))
api, assemble, replace = (PREVIOUS[key] for key in ("api", "assemble", "replace"))
OLD, NEW = "2.4.4-dev.4", "2.4.4-dev.5"
BASE_SHA = "e511b4e2dc3b98a9a4e98c1afc771b7aaeb6164d67aa9dfddadbb44ad66fa517"
RELOAD = "Le/e/a/LocalReload244;"
RECOVERY = "Le/e/a/TabRecovery244;"
JOB = "Le/e/a/LocalReload244$Job;"
FRAGMENT = "Lcom/sauzask/nicoid/NicoidVideoListFragment;"



def method(raw, signature):
    matches = re.findall(
        rf"(?m)^\.method (?:\S+[ \t]+)*{re.escape(signature)}\n[\s\S]*?^\.end method\n",
        raw,
    )
    api.require(len(matches) == 1, "Expected one method: " + signature)
    return matches[0]


def patch_recovery(raw):
    before = "    :try_start_0\n    invoke-static {p0}, Le/e/a/TabPager233;->destroy(Landroid/app/Activity;)V"
    refresh = method(raw, "refresh(Landroid/app/Activity;)V")
    updated = replace(refresh, before, f"""    :try_start_0
    iget-object v2, v0, Le/e/a/MultiTabs227$Host;->current:Ljava/lang/Object;
    invoke-static {{v2}}, {RELOAD}->refreshHistory(Ljava/lang/Object;)Z
    move-result v2
    if-eqz v2, :recover_page
    return-void

    :recover_page
    invoke-static {{p0}}, Le/e/a/TabPager233;->destroy(Landroid/app/Activity;)V""")
    return replace(raw, refresh, updated)


def patch_reload(raw):
    raw = replace(raw, """    const/4 v1, -0x1

    invoke-virtual {v0, v1}, Landroid/widget/ListView;->canScrollVertically(I)Z

    move-result v1

    if-nez v1, :cond_1""", f"""    iget v1, p0, {JOB}->type:I
    const/16 v2, 0x8
    if-eq v1, v2, :allow_history_depth

    const/4 v1, -0x1
    invoke-virtual {{v0, v1}}, Landroid/widget/ListView;->canScrollVertically(I)Z
    move-result v1
    if-nez v1, :cond_1

    :allow_history_depth""")
    raw = replace(raw, f"""    invoke-static {{v1, v0}}, {RELOAD}->top(Ljava/lang/Object;Landroid/widget/ListView;)V

    new-instance v1, Ljava/lang/Thread;""", f"""    iget v2, p0, {JOB}->type:I
    const/16 v1, 0x8
    if-ne v2, v1, :reset_other_local_list

    iget-object v1, p0, {JOB}->fragment:{FRAGMENT}
    iget-object v1, v1, {FRAGMENT}->a0:Ljava/util/ArrayList;
    invoke-static {{v0, v1}}, Le/e/a/TabMotion241;->snapshotCache246(Landroid/widget/ListView;Ljava/util/ArrayList;)[Ljava/lang/Object;
    move-result-object v1
    iput-object v1, p0, {JOB}->historyAnchor:[Ljava/lang/Object;
    invoke-static {{v0}}, Le/e/a/SmoothTabRestore204;->cancel244(Landroid/widget/ListView;)V
    goto :launch_worker

    :reset_other_local_list
    iget-object v1, p0, {JOB}->fragment:{FRAGMENT}
    invoke-static {{v1, v0}}, {RELOAD}->top(Ljava/lang/Object;Landroid/widget/ListView;)V

    :launch_worker
    new-instance v1, Ljava/lang/Thread;""")
    raw = replace(raw, f"    :try_start_0\n    iget-object v1, p0, {JOB}->fragment:{FRAGMENT}\n\n    iget v2",
                  "    :try_start_0\n    iget v2")
    return raw.rstrip() + "\n\n" + (HERE / "refresh_history.smali").read_text()


def patch_job(raw):
    raw = replace(raw, ".field final list:Landroid/widget/ListView;",
                  ".field historyAnchor:[Ljava/lang/Object;\n\n.field final list:Landroid/widget/ListView;")
    raw = replace(raw, f"""    .line 112
    iget-object v2, p0, {JOB}->fragment:{FRAGMENT}

    iget-object v3, p0, {JOB}->list:Landroid/widget/ListView;

    invoke-static {{v2, v3}}, {RELOAD}->top(Ljava/lang/Object;Landroid/widget/ListView;)V""",
                  f"    .line 112\n    invoke-direct {{p0}}, {JOB}->restoreLocalSelection()V")
    raw = replace(raw, f"    iget-object v0, p0, {JOB}->cache:Le/e/a/LocalReload244$CachePull;\n\n    iget-object v0",
                  f"    iget-object v0, p0, {JOB}->cache:Le/e/a/LocalReload244$CachePull;\n\n    if-nez v0, :cache_wrapper\n    return-void\n\n    :cache_wrapper\n    iget-object v0")
    return raw.rstrip() + "\n\n" + (HERE / "history_selection.smali").read_text()


def build(base, smali, output):
    api.require(api.sha(base.read_bytes()) == BASE_SHA, "Expected verified dev.4")
    cp = ":".join(str(jar.resolve()) for jar in sorted(smali.rglob("*.jar")))
    api.require(bool(cp), "Missing pinned smali")
    helpers, manifest = "nicoid/helpers.mpe", "META-INF/MANIFEST.MF"
    with TemporaryDirectory() as tmp, ZipFile(base) as original:
        work = Path(tmp) / "helpers"
        classes = api.disassemble(original.read(helpers), work, cp)
        older = PREVIOUS["PREVIOUS"]["PREVIOUS"]["PREVIOUS"]["PREVIOUS"]
        versions = older["DEV1"]["base"]["base_tools"]["previous"].VERSIONS
        changes = {}
        for owner in versions:
            raw = classes[owner][1]
            api.require(OLD in raw, "Missing version in " + owner)
            changes[owner] = raw.replace(OLD, NEW)
        for owner, patch in ((RECOVERY, patch_recovery), (RELOAD, patch_reload), (JOB, patch_job)):
            changes[owner] = patch(classes[owner][1])
        updates = {
            helpers: assemble(classes, work, cp, changes),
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
