"""Fail closed when planned UI hooks overlap audited prune methods."""
from pathlib import Path
import re

ROOT=Path(__file__).resolve().parents[3]
SOURCES=(
    ROOT/"patches/src/main/java/app/nicoid/patches/LegacyOkHttpPrune262.java",
    ROOT/"porting/revisions/v2.3.0-release/patch-implementation/java/app/nicoid/patches/LegacyOkHttpPrune262.java",
)
RANKING="Lcom/sauzask/nicoid/NicoidRankingActivity;"
ON_CREATE="->onCreate(Landroid/os/Bundle;)V"

def protected_methods():
    inventories=[]
    for path in SOURCES:
        raw=path.read_text(encoding="utf-8")
        # Include all literal method descriptors from the pruning implementation,
        # not just APP90_FPS. Conservative false positives must be reviewed.
        signatures=set(re.findall(r'"(L[^"\s;]+;->[^"\s\\]+?\([^"\s\\]*\)(?:\[*[VZBSCIJFD]|\[*L[^"\s\\;]+;))(?:"|\\t)',raw))
        if RANKING+ON_CREATE not in signatures or len(signatures)<40:
            raise ValueError("Incomplete protected-method inventory: "+str(path))
        inventories.append(signatures)
    if inventories[0]!=inventories[1]:
        raise ValueError("Prune source mirror method inventories differ")
    return inventories[0]

def require_unprotected(signatures):
    overlap=set(signatures)&protected_methods()
    if overlap:
        raise ValueError("UI hook overlaps audited prune method: "+", ".join(sorted(overlap)))

def checked_activities(activities):
    if len(activities)!=5 or RANKING not in activities:
        raise ValueError("Unexpected historical browse scope")
    result=[activity for activity in activities if activity!=RANKING]
    require_unprotected([activity+ON_CREATE for activity in result])
    return result
