"""Exact dev18 UI-only quality label seams; preserve all original quality/model/IO logic."""
from pathlib import Path
import re,sys
HELPER=('ModernControls','ModernEnhancements','Quality195$1$1','Quality195$1$2')
TLS=('PlayerPanel311$State',)
def root(p,first):
    p=Path(p)
    return p if (p/(first+'.smali')).is_file() else p/'e/e/a'
def edit(text,sig,fn):
    m=list(re.finditer(r'^\.method (?:[^\n]* )?'+re.escape(sig)+r'\n[\s\S]*?^\.end method$',text,re.M))
    assert len(m)==1,(sig,len(m))
    m=m[0];return text[:m.start()]+fn(m[0])+text[m.end():]
def once(s,a,b):
    assert s.count(a)==1,(a,s.count(a));return s.replace(a,b)
def apply(helper,tls):
    h=root(helper,HELPER[0]);t=root(tls,TLS[0])
    f=h/'ModernControls.smali';s=f.read_text()
    s=edit(s,'add(Landroid/widget/LinearLayout;Lcom/sauzask/nicoid/NicoidVideoFragment;Ljava/lang/String;Ljava/lang/String;I)V',
            lambda m:once(m,'    invoke-virtual {v0, v2}, Landroid/widget/Button;->setText(Ljava/lang/CharSequence;)V',
            '    invoke-static {v0, v2, p1, p4}, Le/e/a/QualityLabel265;->top(Landroid/widget/Button;Ljava/lang/String;Ljava/lang/Object;I)V'))
    def top(m):
        a='    invoke-virtual {v2, v3}, Landroid/widget/Button;->setText(Ljava/lang/CharSequence;)V'
        assert m.count(a)==2
        return m.replace(a,'    const/4 v1, 0x0\n    invoke-static {v2, v3, p0, v1}, Le/e/a/QualityLabel265;->top(Landroid/widget/Button;Ljava/lang/String;Ljava/lang/Object;I)V',1)
    s=edit(s,'update(Lcom/sauzask/nicoid/NicoidVideoFragment;)V',top);f.write_text(s)
    f=h/'ModernEnhancements.smali';s=f.read_text()
    s=edit(s,'update(Ljava/lang/Object;)V',lambda m:once(m,
            '    invoke-virtual {v4, v1}, Landroid/widget/Button;->setText(Ljava/lang/CharSequence;)V',
            '    invoke-static {v4, v1, p0}, Le/e/a/QualityLabel265;->popup(Landroid/widget/Button;Ljava/lang/String;Ljava/lang/Object;)V'));f.write_text(s)
    f=h/'Quality195$1$1.smali';s=f.read_text()
    def rollback(m):
        marker='    :cond_116\n    :goto_116'
        a='    invoke-static {v1, v2}, Le/e/a/Quality195;->access$4(Ljava/lang/Object;Z)V'
        assert m.count(marker)==1 and m.count(a)==2
        old,new=m.split(marker,1)
        assert 'Quality: session acquisition failed' in new
        return old+marker+once(new,a,
            '    invoke-static {v1}, Le/e/a/QualityLabel265;->failed(Ljava/lang/Object;)V\n\n'+a)
    s=edit(s,'run()V',rollback);f.write_text(s)
    f=h/'Quality195$1$2.smali';s=f.read_text()
    s=edit(s,'run()V',lambda m:once(m,
            '    invoke-static {v0, v1}, Le/e/a/Quality195;->access$4(Ljava/lang/Object;Z)V',
            '    invoke-static {v0}, Le/e/a/QualityLabel265;->failed(Ljava/lang/Object;)V\n\n    invoke-static {v0, v1}, Le/e/a/Quality195;->access$4(Ljava/lang/Object;Z)V'));f.write_text(s)
    f=t/'PlayerPanel311$State.smali';s=f.read_text()
    s=edit(s,'refresh()V',lambda m:once(m,'    :cond_161\n    iget-object v0, p0, Le/e/a/PlayerPanel311$State;->b:Landroid/widget/Button;', '''    :cond_161
    iget v8, p0, Le/e/a/PlayerPanel311$State;->id:I

    const/16 v9, 0xf

    if-ne v8, v9, :quality_not_265

    iget-object v8, p0, Le/e/a/PlayerPanel311$State;->b:Landroid/widget/Button;

    iget-object v9, p0, Le/e/a/PlayerPanel311$State;->p:Lcom/sauzask/nicoid/NicoidVideoFragment;

    iget-object v10, p0, Le/e/a/PlayerPanel311$State;->title:Ljava/lang/String;

    invoke-static {v8, v1, v9, v10, v6}, Le/e/a/QualityLabel265;->menu(Landroid/widget/Button;Ljava/lang/String;Ljava/lang/Object;Ljava/lang/String;Z)V

    goto :cond_177

    :quality_not_265
    iget-object v0, p0, Le/e/a/PlayerPanel311$State;->b:Landroid/widget/Button;'''));f.write_text(s)
    return [x+'.smali' for x in HELPER+TLS]
if __name__=='__main__':print(', '.join(apply(*sys.argv[1:])))
