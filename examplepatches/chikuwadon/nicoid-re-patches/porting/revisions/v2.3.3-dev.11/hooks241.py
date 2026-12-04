"""Exact dev.10 hooks; no change to original navigation or list update instructions."""
import re
OWNER="Le/e/a/TabMotion241;"
HOST="Le/e/a/MultiTabs227$Host;"
def once(raw,old,new):
    if raw.count(old)!=1:raise ValueError("Unexpected anchor "+old)
    return raw.replace(old,new,1)
def bar(body):
    if ".registers 17\n" not in body or "move-object/from16 v0, p0" not in body:raise ValueError("Unexpected bar ABI")
    remove="    invoke-virtual/range {p0 .. p0}, "+HOST+"->removeBar()V"
    post="    invoke-virtual {v8, v2}, Landroid/widget/HorizontalScrollView;->post(Ljava/lang/Runnable;)Z"
    body=once(body,remove,"    iget-object v2, v0, "+HOST+"->bar:Landroid/view/View;\n\n    invoke-static {v2}, "+OWNER+"->capture(Landroid/view/View;)V\n\n"+remove)
    return once(body,post,post+"\n\n    iget-object v2, v0, "+HOST+"->bar:Landroid/view/View;\n\n    invoke-static {v2}, "+OWNER+"->schedule(Landroid/view/View;)V")
def refresh(body):
    if ".registers 7\n" not in body or "->anchor:Ljava/lang/String;" not in body or "->setSelectionFromTop(II)V" not in body or "Le/e/a/LocalReload244;->top" not in body:raise ValueError("Unexpected refresh ABI")
    before="    invoke-virtual {v1, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z"
    after="    invoke-static {v1, v2}, "+OWNER+"->sameRefreshAnchor(Ljava/lang/String;Ljava/lang/Object;)Z"
    return once(body,before,after)
