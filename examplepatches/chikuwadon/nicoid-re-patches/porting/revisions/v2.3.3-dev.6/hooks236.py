"""Only known visual call sites in the exact CI-successful dev.5 DEX."""
import re
OWNER="Le/e/a/FlatUi191;"
PRESS="Le/e/a/PressFeedback;->apply(Landroid/view/View;)V"
BG="Landroid/view/View;->setBackground(Landroid/graphics/drawable/Drawable;)V"
LINE="Landroid/view/View;->setBackgroundColor(I)V"
def replace_calls(body,callee,replacement,n,kind="virtual",registers=None):
    pat=re.compile(r"(?m)^([ \t]+)invoke-"+kind+r"(/range)? (\{[^}]+\}), "+re.escape(callee)+r"$")
    count=0
    def change(match):
        nonlocal count
        if registers is not None and match[3] not in registers:return match[0]
        count+=1
        return match[1]+"invoke-static"+(match[2] or "")+" "+match[3]+", "+replacement
    new=pat.sub(change,body)
    if count!=n:raise ValueError("Unexpected call inventory "+callee+": "+str(count))
    return new
def player(body):
    if body.count("->iconState235(Landroid/view/View;Ljava/lang/String;)V")!=1:raise ValueError("Missing symbol state hook")
    return replace_calls(body,BG,OWNER+"->playerBackground236(Landroid/view/View;Landroid/graphics/drawable/Drawable;)V",2)
def main_bar(body):
    if body.count(PRESS)!=3 or ".registers 17\n" not in body:raise ValueError("Unexpected main tab ABI")
    # Exact dev.5 registers: v12 is the tab cell; v1/v5 are add/close buttons.
    body=replace_calls(body,PRESS,OWNER+"->tabPress236(Landroid/view/View;)V",1,"static",{"{v12 .. v12}","{v12}"})
    return replace_calls(body,LINE,OWNER+"->indicator233(Landroid/view/View;I)V",1)
def settings_tabs(body):
    return replace_calls(body,PRESS,OWNER+"->tabPress236(Landroid/view/View;)V",1,"static")
