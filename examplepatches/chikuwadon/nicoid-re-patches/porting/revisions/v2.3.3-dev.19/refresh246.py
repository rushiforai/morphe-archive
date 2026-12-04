"""Bounded network refresh identity and cache-manager commit restoration."""
import re
OWNER="Le/e/a/TabMotion241;"
REFRESH="Le/e/a/Refresh192;"
FINISH="finish(Ljava/lang/Object;Le/e/a/Refresh192$Session;Z)V"
JOB="Le/e/a/LocalReload244$Job;"
SESSION="Le/e/a/Refresh192$Session;"
LIST="Landroid/widget/ListView;"
ARRAY="Ljava/util/ArrayList;"
CACHE="Lcom/sauzask/nicoid/NicoidCacheManagerActivity;"
TOP="Le/e/a/LocalReload244;->top(Ljava/lang/Object;Landroid/widget/ListView;)V"

def once(body,before,after):
    if body.count(before)!=1:raise ValueError("Unexpected refresh hook anchor: "+before)
    return body.replace(before,after,1)

def refresh(body):
    if ".registers 7\n" not in body or body.count("->sameRefreshAnchor(")!=1 or body.count(TOP)!=1:
        raise ValueError("Unexpected remote refresh ABI")
    # Preserve the explicit SearchSwipe top path and the original catch ranges.
    pattern=r"(?ms)^    :cond_4\n    const/4 p0, 0x0\n.*?^    :goto_3\n"
    m=re.search(pattern,body)
    if not m or m[0].count("->sameRefreshAnchor(")!=1 or m[0].count("->anchor:Ljava/lang/String;")!=1:
        raise ValueError("Unexpected remote anchor loop")
    replacement=("    :cond_4\n"
        "    iget-object v1, p1, "+SESSION+"->anchor:Ljava/lang/String;\n\n"
        "    iget v2, p1, "+SESSION+"->position:I\n\n"
        "    invoke-static {v0, v1, v2}, "+OWNER+"->findRow246("+ARRAY+"Ljava/lang/String;I)I\n\n"
        "    move-result p0\n\n")
    body=body[:m.start()]+replacement+body[m.end():]
    # No branch to the old success label remains after replacing the loop.
    # Do not leave an unreferenced label that baksmali necessarily discards.
    if re.search(r"\b(?:goto(?:/16|/32)?|if-[^\s]+)[^\n]*:goto_3\b",body):
        raise ValueError("Unexpected remaining branch to removed anchor")
    body=once(body,"    :cond_7\n    add-int/lit8 p0, p0, 0x1\n\n    goto :goto_2\n\n","")
    return once(body,"    invoke-virtual {v1, p0, p2}, "+LIST+"->setSelectionFromTop(II)V",
                     "    invoke-static {v1, p0, p2}, "+OWNER+"->restorePosition246("+LIST+"II)V")

def cache(body):
    if ".registers 10\n" not in body or re.search(r"\bv9\b",body) or body.count(TOP)!=2:
        raise ValueError("Unexpected local cache ABI")
    body=once(body,".registers 10\n",".registers 11\n")
    # v3 is the old row copy, v2 the cache Activity. Preserve both and the
    # v4/v5 long rollback value. v9 is a new local; p0 shifts to v10.
    anchor="    iget-wide v4, v2, "+CACHE+"->M:J"
    capture=("    iget-object v9, p0, "+JOB+"->list:"+LIST+"\n\n"
             "    invoke-static {v9, v3}, "+OWNER+"->snapshotCache246("+LIST+ARRAY+")[Ljava/lang/Object;\n\n"
             "    move-result-object v9\n\n")
    body=once(body,anchor,capture+anchor)
    old=("    iget-object v2, p0, "+JOB+"->list:"+LIST+"\n\n"
         "    const/4 v3, 0x0\n\n"
         "    invoke-static {v3, v2}, "+TOP)
    new=("    iget-object v4, v2, "+CACHE+"->z:"+ARRAY+"\n\n"
         "    iget-object v2, p0, "+JOB+"->list:"+LIST+"\n\n"
         "    if-eqz v9, :cache_fallback246\n\n"
         "    invoke-static {v2}, Le/e/a/SmoothTabRestore204;->cancel244("+LIST+")V\n\n"
         "    invoke-static {v2, v4, v9}, "+OWNER+"->restoreCache246("+LIST+ARRAY+"[Ljava/lang/Object;)Z\n\n"
         "    move-result v4\n\n"
         "    if-nez v4, :cache_restored246\n\n"
         "    :cache_fallback246\n"
         "    const/4 v3, 0x0\n\n"
         "    invoke-static {v3, v2}, "+TOP+"\n\n"
         "    :cache_restored246")
    return once(body,old,new)
