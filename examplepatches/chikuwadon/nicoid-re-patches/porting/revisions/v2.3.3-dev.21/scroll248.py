"""Preserve unresolved native positions; cancel on actual list input; durable pause save."""
import re
OWNER="Le/e/a/TabMotion241;"
LIST="Landroid/widget/ListView;"
SMOOTH="Le/e/a/SmoothTabRestore204;"
PENDING="Le/e/a/SmoothTabRestore204$Pending;"
MULTI="Le/e/a/MultiTabs227;"
CALLBACK="Le/e/a/MultiTabs227$1;"
GESTURE="Le/e/a/TabGestures228;"
RESTORE="restore(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V"
APPLY="apply(Landroid/widget/ListView;II)V"
CANCEL="cancel244(Landroid/widget/ListView;)V"
TOUCH="touch(Landroid/app/Activity;Landroid/view/MotionEvent;)Z"
PAUSE="onActivityPaused(Landroid/app/Activity;)V"

def once(body,old,new):
    if body.count(old)!=1:raise ValueError("Unexpected anchor "+old)
    return body.replace(old,new,1)

def restore(body):
    old="    invoke-static {p0, p1, p2}, "+SMOOTH+"->restoreList("+LIST+"II)V"
    if ".registers 4\n" not in body:raise ValueError("Unexpected native restore ABI")
    return once(body,old,"    invoke-static {p0, p1, p2}, "+OWNER+"->markNative248("+LIST+"II)V\n\n"+old)

def apply(body):
    old="    invoke-virtual {p0, p1, p2}, "+LIST+"->setSelectionFromTop(II)V"
    if ".registers 5\n" not in body:raise ValueError("Unexpected apply ABI")
    return once(body,old,old+"\n\n    invoke-static {p0, p1, p2}, "+OWNER+"->applied248("+LIST+"II)V")

def cancel(body):
    old="    sget-object v0, "+SMOOTH+"->PENDING:Ljava/util/Map;"
    if ".registers 3\n" not in body:raise ValueError("Unexpected cancel ABI")
    return once(body,old,"    invoke-static {p0}, "+OWNER+"->clearNative248("+LIST+")V\n\n"+old)

def pending(body):
    if ".registers 9\n" not in body or "->layoutMoved248(" in body:raise ValueError("Unexpected pending ABI")
    pattern=r"(?m)^    invoke-static \{v1, v5, v6, v7, v2\}, Le/e/a/ScrollRestorePolicy205;->userMoved\(IIIIZ\)Z\n\n    move-result v1\n"
    body,n=re.subn(pattern,lambda m:m[0]+"\n    invoke-static {v0, v1}, "+OWNER+"->layoutMoved248("+LIST+"Z)Z\n\n    move-result v1\n",body)
    if n!=1:raise ValueError("Unexpected pending movement guard")
    # Last cancellation is the deadline branch. Other cancellation paths unchanged.
    pattern=r"(?m)^    invoke-direct \{(?:p0|v8)\}, "+re.escape(PENDING)+r"->cancel\(\)V$"
    calls=list(re.finditer(pattern,body))
    if len(calls)!=4 or "->postDelayed(" not in body[calls[-1].end():]:raise ValueError("Unexpected pending cancellation paths")
    m=calls[-1]
    return body[:m.start()]+("    iget v0, p0, "+PENDING+"->position:I\n\n"
        "    iget v1, p0, "+PENDING+"->top:I\n\n"
        "    invoke-static {v0, v1}, "+OWNER+"->timeout248(II)V\n\n")+body[m.start():]

def touch(body):
    old="    invoke-static {p0, p1}, Le/e/a/AppBarPlacement202;->touch(Landroid/app/Activity;Landroid/view/MotionEvent;)Z"
    if ".registers 3\n" not in body:raise ValueError("Unexpected touch ABI")
    return once(body,old,
        "    invoke-static {p0, p1}, "+OWNER+"->touch248(Landroid/app/Activity;Landroid/view/MotionEvent;)"+LIST+"\n\n"
        "    move-result-object v0\n\n"
        "    if-eqz v0, :scroll_touch248\n\n"
        "    invoke-static {v0}, "+SMOOTH+"->"+CANCEL+"\n\n"
        "    :scroll_touch248\n"+old)

def pause(body):
    return once(body,"    invoke-static {}, "+MULTI+"->save()V","    invoke-static {}, "+MULTI+"->saveExit248()V")

def durable_save(raw):
    if "saveExit248()V" in raw or raw.count("->lastSaved:Ljava/lang/String;")<2:
        raise ValueError("Unexpected tab storage ABI")
    return raw.rstrip()+"""

.method static saveExit248()V
    .registers 3

    invoke-static {}, Le/e/a/MultiTabs227;->data()Le/e/a/SavedTabs227;

    move-result-object v0

    invoke-virtual {v0}, Le/e/a/SavedTabs227;->save()Ljava/lang/String;

    move-result-object v0

    sget-object v1, Le/e/a/MultiTabs227;->prefs:Landroid/content/SharedPreferences;

    invoke-static {v1, v0}, Le/e/a/TabMotion241;->persistExit248(Landroid/content/SharedPreferences;Ljava/lang/String;)Z

    move-result v1

    if-eqz v1, :cond_0

    sput-object v0, Le/e/a/MultiTabs227;->lastSaved:Ljava/lang/String;

    :cond_0
    return-void
.end method
"""

HOOKS={SMOOTH:{RESTORE:restore,APPLY:apply,CANCEL:cancel},PENDING:{"run()V":pending},GESTURE:{TOUCH:touch},CALLBACK:{PAUSE:pause}}
MARKERS=[(SMOOTH,RESTORE,"->markNative248("),(SMOOTH,APPLY,"->applied248("),(SMOOTH,CANCEL,"->clearNative248("),(PENDING,"run()V","->layoutMoved248("),(PENDING,"run()V","->timeout248("),(GESTURE,TOUCH,"->touch248("),(CALLBACK,PAUSE,"->saveExit248("),(MULTI,"saveExit248()V","->persistExit248(")]
