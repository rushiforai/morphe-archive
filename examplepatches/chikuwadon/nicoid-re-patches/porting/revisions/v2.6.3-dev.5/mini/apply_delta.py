"""Use on the existing dev.4 method-delta smali tree (-a 28, DEX 039)."""
import sys
from pathlib import Path
ui=Path(sys.argv[1])/'com/sauzask/nicoid';cls='Lcom/sauzask/nicoid/NicoidPopupViewService;';pol='Le/e/a/MiniPolicy263;'
def mod(name,sig,old,new):
 f=ui/(name+'.smali');s=f.read_text();a=s.index('.method '+sig);b=s.index('.end method',a)
 part=s[a:b];assert part.count(old)==1,(name,old)
 f.write_text(s[:a]+part.replace(old,new)+s[b:])
sig='(Landroid/app/Service;Ljava/lang/String;Landroid/view/View;)V'
start='invoke-virtual {v0}, Lcom/devbrackets/android/exomedia/ui/widget/VideoView;->start()V'
mod('NicoidPopupViewService$c','public onPrepared()',start,'iget-object v1,p0,Lcom/sauzask/nicoid/NicoidPopupViewService$c;->a:'+cls+'\n    iget-object v2,v1,'+cls+'->f:Ljava/lang/String;\n    invoke-static {v1,v2,v0}, '+pol+'->auto'+sig)
start='invoke-static {v0}, Le/e/a/Media3PlaybackHandoff;->startPopup(Landroid/view/View;)V'
mod('NicoidPopupViewService','public static synthetic a('+cls+')V',start,'iget-object v2,p0,'+cls+'->f:Ljava/lang/String;\n    invoke-static {p0,v2,v0}, '+pol+'->auto'+sig)
anchor='if-eqz v1, :cond_35'
mod('NicoidVideoFragment','public p()V',anchor,'invoke-static {v0,v1}, '+pol+'->record(Landroid/content/Intent;Ljava/lang/Object;)V\n    '+anchor)
