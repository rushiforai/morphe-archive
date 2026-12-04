"""Exact five initial-list activity hooks; no navigation or return changes."""
import re

PREFIX="Lcom/sauzask/nicoid/"
BASE=PREFIX+"NicoidActivity;"
OWNER="Le/e/a/TabMotion241;"
ACTIVITIES={PREFIX+name+";":registers for name,registers in (
    ("NicoidCacheManagerActivity",8),("NicoidFavUserActivity",6),
    ("NicoidMylistGroupActivity",6),("NicoidNicorepoActivity",7),
    ("NicoidRankingActivity",13),
)}

def on_create(activity,body):
    registers=ACTIVITIES[activity]
    if f".registers {registers}\n" not in body or "->prepareSettings242(" in body or "->enterBrowse243(" in body:
        raise ValueError("Unexpected browse Activity ABI: "+activity)
    args=rf"\{{(?:p0, p1|v{registers-2}, v{registers-1})\}}"
    super_call=rf"(?m)^    invoke-super {args}, {re.escape(BASE)}->onCreate\(Landroid/os/Bundle;\)V$"
    content_call=rf"(?m)^    invoke-virtual {args}, {re.escape(BASE)}->setContentView\(Landroid/view/View;\)V$"
    for pattern,hook in (
        (super_call,"    invoke-static/range {p0 .. p1}, "+OWNER+"->prepareSettings242(Landroid/app/Activity;Landroid/os/Bundle;)V"),
        (content_call,"    invoke-static/range {p0 .. p1}, "+OWNER+"->enterBrowse243(Landroid/app/Activity;Landroid/view/View;)V"),
    ):
        body,count=re.subn(pattern,lambda match:match[0]+"\n\n"+hook,body)
        if count!=1:raise ValueError("Unexpected browse hook count: "+activity)
    return body
