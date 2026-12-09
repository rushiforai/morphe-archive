"""Verify the menu and pull-to-refresh paths use the local history anchor."""
from pathlib import Path
import re
import runpy
import subprocess
import sys
from tempfile import TemporaryDirectory
from zipfile import ZipFile

apk, tools = map(Path, sys.argv[1:])
method = runpy.run_path(str(Path(__file__).with_name("build_candidate.py")))["method"]
cp = ":".join(str(path.resolve()) for path in sorted(tools.rglob("*.jar")))
owners = ("TabRecovery244", "LocalReload244", "LocalReload244$Job", "SearchSwipe", "TabMotion241")

with TemporaryDirectory() as tmp, ZipFile(apk) as archive:
    work = Path(tmp)
    for name in archive.namelist():
        if not re.fullmatch(r"classes\d*\.dex", name):
            continue
        data = archive.read(name)
        types = [f"Le/e/a/{owner};" for owner in owners if f"Le/e/a/{owner};".encode() in data]
        if not types:
            continue
        dex = work / name
        dex.write_bytes(data)
        subprocess.run(
            ["java", "-cp", cp, "org.jf.baksmali.Main", "disassemble", "-j", "1",
             "-a", "28", "--classes", ",".join(types), "-o", str(work), str(dex)],
            check=True, timeout=60,
        )
    recovery, reload, job, swipe, motion = [
        (work / "e/e/a" / (owner + ".smali")).read_text() for owner in owners
    ]
    menu = method(recovery, "lambda$0(Landroid/app/Activity;Landroid/view/MenuItem;)Z")
    assert "TabRecovery244;->refresh(" in menu
    refresh = method(recovery, "refresh(Landroid/app/Activity;)V")
    assert refresh.index("LocalReload244;->refreshHistory(") < refresh.index("TabPager233;->destroy(")
    assert "->launch(" in method(reload, "refreshHistory(Ljava/lang/Object;)Z")
    assert "LocalReload244;->start(" in method(swipe, "begin()V")
    launch = method(reload, "launch(Le/e/a/LocalReload244$Job;)V")
    assert re.search(r"->type:I\s+const/16 v2, 0x8\s+if-eq v1, v2, (:\w+)", launch)
    assert launch.index("->snapshotCache246(") < launch.index("Ljava/lang/Thread;->start()V")
    assert "->historyAnchor:" in launch
    completion = method(job, "complete()V")
    assert completion.index("->historyLoaded(") < completion.index("->notifyDataSetChanged(")
    assert completion.index("->notifyDataSetChanged(") < completion.index("->restoreLocalSelection(")
    restore = method(job, "restoreLocalSelection()V")
    for instruction in ("->historyAnchor:", "->findRow246(", "->getHeaderViewsCount(",
                        "->intValue()I", "->setSelectionFromTop(II)V"):
        assert instruction in restore
    find = method(motion, "findRow246(Ljava/util/ArrayList;Ljava/lang/String;I)I")
    assert '"videourl"' in find and "->boundedRow246(" in find
    snapshot = method(motion, "snapshotCache246(Landroid/widget/ListView;Ljava/util/ArrayList;)[Ljava/lang/Object;")
    assert "->getListPaddingTop(" in snapshot and '"videourl"' in snapshot
print("PASS: history menu and pull refresh, pre-reload anchor and post-sort restoration")
