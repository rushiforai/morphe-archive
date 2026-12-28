"""Amend only reviewed effective dev.11 helper entrypoints; change(root) expects e/e/a directory."""
from pathlib import Path
import re
OWNED=('TabPlayback110','PlaylistQueueD6','TabQueueD7$Plan','TabQueueD7','Media3VideoPlayer','ManualQueue119','QueueUi120')
Q='Le/e/a/QueueSession265;->'
P='Le/e/a/TabQueueD7$Plan;'
def edit(p,sig,fn):
    b=p.read_text(); r=re.compile(r'^\.method (?:[^\n]* )?'+re.escape(sig)+r'\n[\s\S]*?^\.end method$',re.M)
    ms=list(r.finditer(b)); assert len(ms)==1,(p,sig,len(ms))
    m=ms[0]; n=fn(m.group());assert 'QueueSession265' in n or 'QueueDialog265' in n
    p.write_text(b[:m.start()]+n+b[m.end():])
def one(s,a,b):assert s.count(a)==1,a;return s.replace(a,b)
def entry(s,x):
    assert Q not in s and 'Le/e/a/QueueDialog265;->' not in s
    a=re.search(r'    (?:\.registers|\.locals) \d+\n',s);assert a
    return s[:a.end()]+'\n'+x+'\n'+s[a.end():]
def change(root):
    fp=lambda n:root/(n+'.smali')
    def decision(s,sig,regs):
        return entry(s,'    invoke-static {'+regs+'}, '+Q+sig+'\n    move-result v0\n    const/4 v1, -0x3\n    if-eq v0, v1, :q265_old\n    return v0\n    :q265_old')
    edit(fp('PlaylistQueueD6'),'nativeMove(Ljava/lang/Object;ZZ)I',lambda s:decision(s,'move(Ljava/lang/Object;ZZ)I','p0, p1, p2'))
    for m in ('choose','valid'):
        edit(fp('TabQueueD7$Plan'),m+'()Z',lambda s,m=m:decision(s,m+'('+P+')I','p0'))
    def abortMove(s):
        a="    if-nez p0, :cond_39\n\n    return v2"
        s=one(s,a,a.replace("    return","    invoke-static {v0}, "+Q+"finished("+P+")V\n    return"))
        a="    sput-object p0, Le/e/a/TabQueueD7;->pending:Le/e/a/TabQueueD7$Plan;\n\n    return v2"
        return one(s,a,a.replace("    return","    invoke-static {v0}, "+Q+"finished("+P+")V\n    return"))
    edit(fp('TabQueueD7'),'move(Lcom/sauzask/nicoid/NicoidVideoFragment;Z)I',abortMove)
    def run(s):
        a='    invoke-virtual {v0, v1}, Lcom/sauzask/nicoid/NicoidVideoFragment;->k(Z)Z'
        s=one(s,a,'    invoke-static {p0}, '+Q+'finished('+P+')V\n'+a)
        a='    invoke-virtual {p0, v4}, Le/e/a/TabQueueD7$Plan;->commit(Lcom/sauzask/nicoid/NicoidVideoFragment;)V'
        s=one(s,a,'    invoke-static {p0}, '+Q+'commitProjection('+P+')V\n'+a)
        assert s.count('    return-void')>=3
        s=s.replace('    return-void','    invoke-static {p0}, '+Q+'finished('+P+')V\n    return-void')
        return one(s,'    invoke-static {}, Le/e/a/TabQueueD7;->refresh()V','    invoke-static {p0}, '+Q+'success('+P+')V\n    invoke-static {}, Le/e/a/TabQueueD7;->refresh()V')
    edit(fp('TabQueueD7$Plan'),'run()V',run)
    def att(s):
        assert s.count('    return-void')==2
        return s.replace('    return-void','    invoke-static {p0, p1}, '+Q+'prepared(Ljava/lang/Object;Z)V\n    return-void')
    edit(fp('TabPlayback110'),'attach(Ljava/lang/Object;Z)V',att)
    def handled(s,sig,regs):
        return entry(s,'    invoke-static {'+regs+'}, '+sig+'\n    move-result v0\n    if-eqz v0, :q265_old\n    return-void\n    :q265_old')
    edit(fp('ManualQueue119'),'add(Landroid/app/Activity;Ljava/lang/Object;Z)V',lambda s:handled(s,Q+'add(Landroid/app/Activity;Ljava/lang/Object;Z)Z','p0, p1, p2'))
    edit(fp('QueueUi120'),'show(Landroid/app/Activity;)V',lambda s:handled(s,'Le/e/a/QueueDialog265;->show(Landroid/app/Activity;)Z','p0'))
    for method,regs,call in (
            ('carry(Ljava/lang/Object;Landroid/content/Intent;Z)V','p0, p1','carry(Ljava/lang/Object;Landroid/content/Intent;)V'),
            ('copy(Landroid/content/Intent;Landroid/os/Bundle;)V','p0, p1','copy(Landroid/content/Intent;Landroid/os/Bundle;)V'),
            ('fragment(Lcom/sauzask/nicoid/NicoidVideoFragment;Landroid/os/Bundle;)Z','p0, p1','arriving(Ljava/lang/Object;Landroid/os/Bundle;)V'),
            ('service(Lcom/sauzask/nicoid/NicoidPopupViewService;Landroid/content/Intent;)Z','p0, p1','arrivingService(Ljava/lang/Object;Landroid/content/Intent;)V')):
        edit(fp('PlaylistQueueD6'),method,lambda s:entry(s,'    invoke-static {'+regs+'}, '+Q+call))
    def event(s):
        a='    invoke-static {p0, p1, p2}, Le/e/a/Media3Diagnostics276;'
        return one(s,a,'    invoke-interface {p1}, Landroidx/media3/common/Player;->isPlaying()Z\n    move-result v0\n    invoke-interface {p1}, Landroidx/media3/common/Player;->getPlaybackState()I\n    move-result v1\n    invoke-static {p0, v0, v1}, '+Q+'state(Ljava/lang/Object;ZI)V\n'+a)
    edit(fp('Media3VideoPlayer'),'onEvents(Landroidx/media3/common/Player;Landroidx/media3/common/Player$Events;)V',event)
    edit(fp('Media3VideoPlayer'),'release()V',lambda s:entry(s,'    invoke-static {p0}, '+Q+'released(Ljava/lang/Object;)V'))
