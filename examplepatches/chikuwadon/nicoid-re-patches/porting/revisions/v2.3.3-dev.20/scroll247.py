"""Preserve stable tab snapshots; extend the existing bounded restoration window."""
import re

HOST="Le/e/a/MultiTabs227$Host;"
PENDING="Le/e/a/SmoothTabRestore204$Pending;"
POLICY="Le/e/a/ScrollRestorePolicy205;"
INIT="<init>(Landroid/widget/ListView;IIILandroid/view/View;)V"
OWNER="Le/e/a/TabMotion241;"
LIST="Landroid/widget/ListView;"

def capture(body):
    if ".registers 4\n" not in body or "->captureReady247(" in body:
        raise ValueError("Unexpected tab capture ABI")
    pattern=(r"(?m)^    invoke-static \{v1\}, Le/e/a/SmoothTabRestore204;->restoring\(Landroid/widget/ListView;\)Z\n\n"
             r"    move-result v2\n\n    if-nez v2, (:[a-z0-9_]+)\n")
    matches=list(re.finditer(pattern,body))
    if len(matches)!=1 or body.count("->getFirstVisiblePosition()I")!=1 or body.count("->position:I")!=1 or body.count("->top:I")!=1:
        raise ValueError("Unexpected capture control flow")
    m=matches[0]
    insertion=("\n    invoke-static {v1}, "+OWNER+"->captureReady247("+LIST+")Z\n\n"
               "    move-result v2\n\n"
               "    if-eqz v2, "+m[1]+"\n")
    return body[:m.end()]+insertion+body[m.end():]

def deadline(body):
    old="    const-wide/16 v2, 0x44c"
    if ".registers 10\n" not in body or body.count(old)!=1 or body.count("->uptimeMillis()J")!=1 or "->deadline:J" not in body:
        raise ValueError("Unexpected pending deadline ABI")
    return body.replace(old,"    const-wide/16 v2, 0xfa0",1)

def policy(raw):
    pattern=r"(?m)^(\.field [^\n]* MAX_WAIT_MS:J = )0x44cL$"
    raw,n=re.subn(pattern,lambda m:m[1]+"0xfa0L",raw)
    if n!=1:raise ValueError("Unexpected scroll policy constant")
    return raw
