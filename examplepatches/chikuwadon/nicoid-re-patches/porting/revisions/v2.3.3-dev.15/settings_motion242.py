"""Bounded initial settings entry hook; preserve navigation and early exits."""
import re

ACTIVITY="Lcom/sauzask/nicoid/NicoidSetting;"
OWNER="Le/e/a/TabMotion241;"
SUPER=r"(?m)^    invoke-super \{(?:p0, p1|v8, v9)\}, Landroid/preference/PreferenceActivity;->onCreate\(Landroid/os/Bundle;\)V$"
FINISH=r"(?m)^    invoke-static \{(?:p0|v8)\}, Le/e/a/SettingsPlacement233;->finish\(Landroid/preference/PreferenceActivity;\)V$"

def on_create(body):
    if ".registers 10\n" not in body or "->prepareSettings242(" in body or "->enterSettings242(" in body:
        raise ValueError("Unexpected settings Activity ABI")
    for pattern, hook in [
        (SUPER, "    invoke-static/range {p0 .. p1}, "+OWNER+"->prepareSettings242(Landroid/app/Activity;Landroid/os/Bundle;)V"),
        (FINISH, "    invoke-static/range {p0 .. p0}, "+OWNER+"->enterSettings242(Landroid/app/Activity;)V"),
    ]:
        body,count=re.subn(pattern,lambda match:match[0]+"\n\n"+hook,body)
        if count!=1:raise ValueError("Unexpected settings hook count")
    return body
