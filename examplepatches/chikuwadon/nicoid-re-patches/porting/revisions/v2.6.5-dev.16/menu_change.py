"""Method-granular actual dev15 menu bindings. No result/registration/player action changes."""
from pathlib import Path
import re,sys
OWNED=('PlayerPanel310','PlayerPanel310$CenteredSend','PlayerPanel311$State','CommandPanel311')
def unique(txt,sig):
 m=list(re.finditer(r'^\.method (?:[^\n]* )?'+re.escape(sig)+r'\n[\s\S]*?^\.end method$',txt,re.M));assert len(m)==1,(sig,len(m));return m[0]
def once(s,a,b):
 assert s.count(a)==1,(a,s.count(a));return s.replace(a,b)
def edit(t,sig,fn):
 m=unique(t,sig);return t[:m.start()]+fn(m[0])+t[m.end():]
def plus(t,a,b):
 return once(t,a,a+'\n\n'+b)
def apply(root,tls_root=None):
 r=Path(tls_root or root);p=r if (r/'PlayerPanel310.smali').exists() else r/'e/e/a'
 f=p/'PlayerPanel310.smali';s=f.read_text()
 def style(t):
  t=once(t,'    invoke-static {p0}, Le/e/a/PlayerPanel310;->feedback(Landroid/view/View;)V','    const/16 v3, 0x8\n    invoke-static {p0, v3, p1}, Le/e/a/NeutralHighlight265;->player(Landroid/view/View;II)V')
  t=plus(t,'    invoke-direct {v2, v0, p1, v3, v4}, Le/e/a/PlayerPanel310$Glyph;-><init>(Landroid/content/Context;III)V','    invoke-static {p0, v2, p1}, Le/e/a/IconMotion265;->wrap(Landroid/view/View;Landroid/graphics/drawable/Drawable;I)Landroid/graphics/drawable/Drawable;\n    move-result-object v2')
  t=plus(t,'    invoke-direct {p1, v0, p2, v1, v4}, Le/e/a/PlayerPanel310$Glyph;-><init>(Landroid/content/Context;III)V','    invoke-static {p0, p1, p2}, Le/e/a/IconMotion265;->wrap(Landroid/view/View;Landroid/graphics/drawable/Drawable;I)Landroid/graphics/drawable/Drawable;\n    move-result-object p1')
  return t
 s=edit(s,'style(Landroid/widget/Button;IZ)V',style)
 def composer(t):
  t=plus(t,'    invoke-direct {v3, v0, v4, v1, v5}, Le/e/a/PlayerPanel310$Glyph;-><init>(Landroid/content/Context;III)V','    const/16 v4, 0x16\n    invoke-static {p2, v3, v4}, Le/e/a/IconMotion265;->wrap(Landroid/view/View;Landroid/graphics/drawable/Drawable;I)Landroid/graphics/drawable/Drawable;\n    move-result-object v3')
  return plus(t,'    invoke-direct {v4, v0, v2}, Le/e/a/PlayerPanel310$CenteredSend;-><init>(Landroid/content/Context;I)V','    invoke-virtual {v4, p3}, Le/e/a/PlayerPanel310$CenteredSend;->bindMotion265(Landroid/view/View;)V')
 s=edit(s,'composer(Landroid/widget/LinearLayout;Landroid/widget/EditText;Landroid/widget/EditText;Landroid/widget/Button;)V',composer)
 def bind(t):
  # Original root and actual fragment parameters are never reassigned. Both high parameters
  # remain consecutive and invoke-range works without shifting existing registers.
  assert 'move-object/from16 v0, p0' in t and 'move-object/from16 v1, p1' in t
  return t.replace('    return-void','    invoke-static/range {p0 .. p1}, Le/e/a/MenuOutcome265;->bind(Landroid/view/View;Ljava/lang/Object;)V\n    return-void')
 s=edit(s,'bind(Landroid/view/View;Ljava/lang/Object;)V',bind);f.write_text(s)
 f=p/'PlayerPanel310$CenteredSend.smali';s=f.read_text()
 s=once(s,'.field final size:I','.field final size:I\n.field motion265:Landroid/graphics/drawable/Drawable;')
 method='''

.method bindMotion265(Landroid/view/View;)V
    .locals 2
    iget-object v0, p0, Le/e/a/PlayerPanel310$CenteredSend;->glyph:Le/e/a/PlayerPanel310$Glyph;
    const/16 v1, 0xc
    invoke-static {p1, v0, v1}, Le/e/a/IconMotion265;->wrap(Landroid/view/View;Landroid/graphics/drawable/Drawable;I)Landroid/graphics/drawable/Drawable;
    move-result-object v0
    iput-object v0, p0, Le/e/a/PlayerPanel310$CenteredSend;->motion265:Landroid/graphics/drawable/Drawable;
    return-void
.end method

.method private glyph265()Landroid/graphics/drawable/Drawable;
    .locals 1
    iget-object v0, p0, Le/e/a/PlayerPanel310$CenteredSend;->motion265:Landroid/graphics/drawable/Drawable;
    if-nez v0, :done
    iget-object v0, p0, Le/e/a/PlayerPanel310$CenteredSend;->glyph:Le/e/a/PlayerPanel310$Glyph;
    :done
    return-object v0
.end method

.method public isStateful()Z
    .locals 1
    const/4 v0, 0x1
    return v0
.end method

.method protected onStateChange([I)Z
    .locals 1
    invoke-direct {p0}, Le/e/a/PlayerPanel310$CenteredSend;->glyph265()Landroid/graphics/drawable/Drawable;
    move-result-object v0
    invoke-virtual {v0, p1}, Landroid/graphics/drawable/Drawable;->setState([I)Z
    move-result v0
    return v0
.end method
'''
 s+=method
 def senddraw(t):
  a='    iget-object v0, p0, Le/e/a/PlayerPanel310$CenteredSend;->glyph:Le/e/a/PlayerPanel310$Glyph;'
  assert t.count(a)==2
  return t.replace(a,'    invoke-direct {p0}, Le/e/a/PlayerPanel310$CenteredSend;->glyph265()Landroid/graphics/drawable/Drawable;\n    move-result-object v0').replace('Le/e/a/PlayerPanel310$Glyph;->setBounds(','Landroid/graphics/drawable/Drawable;->setBounds(').replace('Le/e/a/PlayerPanel310$Glyph;->draw(','Landroid/graphics/drawable/Drawable;->draw(')
 s=edit(s,'draw(Landroid/graphics/Canvas;)V',senddraw);f.write_text(s)
 f=p/'PlayerPanel311$State.smali';s=f.read_text()
 def refresh(t):
  t=plus(t,'    invoke-direct {v1, v2, v5, v3, v6}, Le/e/a/PlayerPanel310$Glyph;-><init>(Landroid/content/Context;III)V','    invoke-static {v0, v1, v5}, Le/e/a/IconMotion265;->wrap(Landroid/view/View;Landroid/graphics/drawable/Drawable;I)Landroid/graphics/drawable/Drawable;\n    move-result-object v1')
  return once(t,'    :cond_20c\n    return-void','    :cond_20c\n    iget-object v0, p0, Le/e/a/PlayerPanel311$State;->b:Landroid/widget/Button;\n    iget v1, p0, Le/e/a/PlayerPanel311$State;->id:I\n    invoke-static {v0, v1}, Le/e/a/IconMotion265;->menuState(Landroid/widget/TextView;I)V\n    return-void')
 s=edit(s,'refresh()V',refresh)
 def click(t):
  return once(t,'    :try_start_0\n    iget v0, p0, Le/e/a/PlayerPanel311$State;->id:I', '''    :try_start_0
    iget-object v0, p0, Le/e/a/PlayerPanel311$State;->b:Landroid/widget/Button;
    iget v1, p0, Le/e/a/PlayerPanel311$State;->id:I
    const/4 v2, 0x0
    invoke-static {v0,v1,v2}, Le/e/a/IconMotion265;->pulse(Landroid/view/View;II)V
    iget v0, p0, Le/e/a/PlayerPanel311$State;->id:I''')
 s=edit(s,'click()V',click);f.write_text(s)
 f=p/'CommandPanel311.smali';s=f.read_text()
 def command(t):
  t=once(t,'    .registers 7','    .registers 8\n    move-object v5, p0')
  return plus(t,'    invoke-static {p0}, Le/e/a/UiDialogs;->glassDialog18(Landroid/app/Dialog;)V','    invoke-static {v5, p0}, Le/e/a/MenuOutcome265;->commandOpen(Landroid/view/View;Landroid/app/AlertDialog;)V')
 s=edit(s,'show(Landroid/widget/EditText;Landroid/widget/EditText;)V',command);f.write_text(s)
 return [n+'.smali' for n in OWNED]
if __name__=='__main__':print(', '.join(apply(*sys.argv[1:])))
