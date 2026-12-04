"""Only two unprotected common Activity methods; do not edit audited subclasses."""
import re
BASE="Lcom/sauzask/nicoid/NicoidActivity;"
SUPER="Landroidx/appcompat/app/AppCompatActivity;"
OWNER="Le/e/a/TabMotion241;"
def insert(body,registers,anchor,hook):
    if f".registers {registers}\n" not in body or hook.split("->")[1].split("(")[0] in body:
        raise ValueError("Unexpected common Activity ABI")
    body,count=re.subn(anchor,lambda m:m[0]+"\n\n"+hook,body)
    if count!=1:raise ValueError("Unexpected common hook count")
    return body
def create(body):
    return insert(body,2,rf"(?m)^    invoke-super \{{(?:p0, p1|v0, v1)\}}, {re.escape(SUPER)}->onCreate\(Landroid/os/Bundle;\)V$",
        "    invoke-static/range {p0 .. p1}, "+OWNER+"->prepareCommon245(Landroid/app/Activity;Landroid/os/Bundle;)V")
def content(body):
    # At the sole super call p1/v7 still holds the caller's content view.
    return insert(body,8,rf"(?m)^    invoke-super \{{(?:p0|v6), v0\}}, {re.escape(SUPER)}->setContentView\(Landroid/view/View;\)V$",
        "    invoke-static/range {p0 .. p1}, "+OWNER+"->enterCommon245(Landroid/app/Activity;Landroid/view/View;)V")
HOOKS={"onCreate(Landroid/os/Bundle;)V":create,"setContentView(Landroid/view/View;)V":content}
MARKERS={"onCreate(Landroid/os/Bundle;)V":"->prepareCommon245(","setContentView(Landroid/view/View;)V":"->enterCommon245("}
