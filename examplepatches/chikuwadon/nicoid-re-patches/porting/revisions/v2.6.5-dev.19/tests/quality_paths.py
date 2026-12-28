"""Inspect exact effective helper and TLS disassembly after patch application."""
import re,sys
from pathlib import Path
def root(p,first):
    p=Path(p);return p if (p/(first+'.smali')).is_file() else p/'e/e/a'
h=root(sys.argv[1],'ModernControls');t=root(sys.argv[2],'PlayerPanel311$State')
n=0
def yes(b):
    global n
    assert b,n+1;n+=1
def method(path,sig):
    x=path.read_text();s=re.findall(r'^\.method (?:[^\n]* )?'+re.escape(sig)+r'\n[\s\S]*?^\.end method$',x,re.M);assert len(s)==1
    return s[0]
add=method(h/'ModernControls.smali','add(Landroid/widget/LinearLayout;Lcom/sauzask/nicoid/NicoidVideoFragment;Ljava/lang/String;Ljava/lang/String;I)V')
yes('QualityLabel265;->top(' in add);yes('->setContentDescription(' in add);yes('->setOnClickListener(' in add)
top=method(h/'ModernControls.smali','update(Lcom/sauzask/nicoid/NicoidVideoFragment;)V')
yes(top.index('"modern-quality"')<top.index('QualityLabel265;->top(')<top.index('"modern-speed"')<top.index('Button;->setText('));yes(top.count('QualityLabel265;->top(')==1);yes(top.count('Button;->setText(')==1)
popup=method(h/'ModernEnhancements.smali','update(Ljava/lang/Object;)V')
yes('->quality:Landroid/widget/Button;' in popup);yes(popup.index('QualityLabel265;->popup(')<popup.index('->setContentDescription(')<popup.index('->speed:Landroid/widget/Button;'));yes(popup.count('QualityLabel265;->popup(')==1)
rollback=method(h/'Quality195$1$1.smali','run()V')
yes(rollback.count('QualityLabel265;->failed(')==1);yes(rollback.count('Quality195;->access$4(')==2);yes(rollback.index('Quality195;->access$4(')<rollback.index('QualityLabel265;->failed(')<rollback.rindex('Quality195;->access$4('));yes(rollback.index('->generation:I')<rollback.index('QualityLabel265;->failed('));yes(rollback.index('"Quality: replacing legacy single-variant source"')<rollback.index('QualityLabel265;->failed(')<rollback.index('"Quality: session acquisition failed"'))
rollback=method(h/'Quality195$1$2.smali','run()V')
yes(rollback.index('->generation:I')<rollback.index('QualityLabel265;->failed(')<rollback.index('Quality195;->access$4('));yes(rollback.count('QualityLabel265;->failed(')==1)
menu=method(t/'PlayerPanel311$State.smali','refresh()V')
yes(menu.index('->target()')<menu.index('TextView;->getText()')<menu.index('QualityLabel265;->menu('));yes(menu.count('QualityLabel265;->menu(')==1);yes('const/16 v9, 0xf' in menu);yes(menu.count('Button;->setText(')==1);yes(menu.count('Button;->setContentDescription(')==1);yes('IconMotion265;->menuState(' in menu)
print('Actual quality paths:',n,'checks')
