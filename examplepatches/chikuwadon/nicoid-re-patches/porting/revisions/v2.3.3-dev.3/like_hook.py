"""Install feedback after the unique, existing Button background assignment."""
import re

BACKGROUND = re.compile(r"(?m)^([ \t]+)invoke-virtual(?:/range)? \{([vp]\d+)(?:,\s*[vp]\d+|\s*\.\.\s*[vp]\d+)\}, Landroid/widget/Button;->setBackground\(Landroid/graphics/drawable/Drawable;\)V$")
HOOK = "Le/e/a/FlatUi191;->like233(Landroid/view/View;)V"

def add_like_feedback(body):
    if HOOK in body:
        raise ValueError("Like feedback already installed")
    def insert(match):
        indent,reg=match.groups()
        return match.group(0)+"\n\n"+indent+"invoke-static/range {"+reg+" .. "+reg+"}, "+HOOK
    result,count=BACKGROUND.subn(insert,body)
    if count!=1:
        raise ValueError("Unexpected like background assignment count: "+str(count))
    return result
