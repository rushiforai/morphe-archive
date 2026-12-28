"""Check actual baseline-to-final method routes; use disassembled effective TLS root."""
import re,sys
from pathlib import Path
r=Path(sys.argv[1])
if not (r/'PlayerPanel310.smali').is_file():r=r/'e/e/a'
def code(owner,signature):
    s=(r/(owner+'.smali')).read_text()
    m=re.findall(r'^\.method (?:[^\n]+ )?'+re.escape(signature)+r'\n[\s\S]*?^\.end method$',s,re.M)
    assert len(m)==1,(owner,signature,len(m))
    return m[0]
n=0
def yes(cond):
    global n
    assert cond,n+1
    n+=1
menu=code('PlayerPanel310','style(Landroid/widget/Button;IZ)V')
yes(menu.count('IconMotion265;->wrap(')==2)
yes('NeutralHighlight265;->player(Landroid/view/View;II)V' in menu)
yes('setCompoundDrawablesRelative(' in menu and 'setCompoundDrawables(' in menu)
yes('const/16 p2, 0xe' in menu)
bind=code('PlayerPanel310','bind(Landroid/view/View;Ljava/lang/Object;)V')
yes('MenuOutcome265;->bind(' in bind)
composer=code('PlayerPanel310','composer(Landroid/widget/LinearLayout;Landroid/widget/EditText;Landroid/widget/EditText;Landroid/widget/Button;)V')
yes('IconMotion265;->wrap(' in composer and 'CenteredSend;->bindMotion265(' in composer)
entry=code('CommandPanel311','show(Landroid/widget/EditText;Landroid/widget/EditText;)V')
yes(entry.index('UiDialogs;->show(Landroid/app/AlertDialog;)V') < entry.index('UiDialogs;->glassDialog18(') < entry.index('MenuOutcome265;->commandOpen('))
face=code('PlayerPanel310$CenteredSend','draw(Landroid/graphics/Canvas;)V')
yes(face.count('->glyph265()')==2 and 'Drawable;->draw(' in face)
yes('Drawable;->setState(' in code('PlayerPanel310$CenteredSend','onStateChange([I)Z'))
refresh=code('PlayerPanel311$State','refresh()V')
yes('IconMotion265;->wrap(' in refresh and 'IconMotion265;->menuState(' in refresh)
yes('->setSelected(Z)V' in refresh)
click=code('PlayerPanel311$State','click()V')
yes('IconMotion265;->pulse(' in click)
yes('PlaybackSession;->normalChoose(' in click)
yes('SeriesPlayback;->toggleRepeat(' in click)
yes('->performClick()Z' in click)
yes('->refresh()V' in click)
print('Actual menu bindings:',n,'checks')
