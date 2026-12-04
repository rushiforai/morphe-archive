"""Only native pending restore: drive normal ListView paging, with bounded requests."""
OWNER="Le/e/a/TabMotion241;"
LIST="Landroid/widget/ListView;"
PENDING="Le/e/a/SmoothTabRestore204$Pending;"
INIT="<init>(Landroid/widget/ListView;IIILandroid/view/View;)V"
READY="    invoke-static {v1, v2, v4, v3, v3}, Le/e/a/ScrollRestorePolicy205;->ready(IIIZZ)Z"

def once(body,old,new):
    if body.count(old)!=1:raise ValueError("Unexpected native paging anchor: "+old)
    return body.replace(old,new,1)

def deadline(body):
    if ".registers 10\n" not in body or "->deadline:J" not in body:
        raise ValueError("Unexpected pending deadline ABI")
    return once(body,"    const-wide/16 v2, 0xfa0",
        "    invoke-static {p1}, "+OWNER+"->waitMillis249("+LIST+")J\n\n    move-result-wide v2")

def paging(body):
    if ".registers 9\n" not in body or body.count("->layoutMoved248(")!=1 or body.count("->timeout248(")!=1:
        raise ValueError("Unexpected pending run ABI")
    return once(body,READY,"    invoke-static {v0, v1, v2}, "+OWNER+"->page249("+LIST+"II)I\n\n    move-result v1\n\n"+READY)
