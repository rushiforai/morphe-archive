"""Check the actual disassembled registration owner and shared mask/paint route.
Arguments: <effective e/e/a containing new Registration owner> <effective e/e/a common ABI>.
The second argument is the complete effective ABI, not old source.
"""
import re,sys
from pathlib import Path
def method(file,name):
    s=Path(file).read_text()
    m=re.search(r'^\.method (?:[^\n]* )?'+re.escape(name)+r'\n[\s\S]*?^\.end method$',s,re.M)
    if not m:raise AssertionError((str(file),name))
    return m[0]
def verify(reg,shared):
    reg,shared=Path(reg),Path(shared);n=0
    def ck(value):
        nonlocal n
        n+=1
        assert value,n
    main=reg/'Registration265.smali'
    styles=method(main,'styleCreateButton(Landroid/widget/Button;)V')
    order=['UiDialogs;->actionButton(Landroid/widget/Button;Z)V','Button;->setForeground(Landroid/graphics/drawable/Drawable;)V']
    ck(styles.index(order[0])<styles.index(order[1]));ck('const/4 v0, 0x0' in styles)
    for p in reg.glob('Registration265*.smali'):
        ck('PressFeedback;->force(' not in p.read_text())
    show=method(main,'show()V')
    ck(show.index('->styleCreateButton(')<show.index('PlaybackSession;->showForm('))
    ck(show.index('PlaybackSession;->showForm(')<show.index('->setForeground('))
    # Read the constants passed to the actual list child, not other FrameLayout children.
    m=re.search(r'new-instance (v\d+), Landroid/widget/FrameLayout\$LayoutParams;\s+invoke-direct \{v\d+, (v\d+), (v\d+)\}, Landroid/widget/FrameLayout\$LayoutParams;-><init>\(II\)V\s+invoke-virtual',show)
    ck(m is not None)
    for register,value in [(m[2],'-0x1'),(m[3],'-0x2')]:
        writes=list(re.finditer(r'\bconst(?:/\w+)? '+register+r', ([^\n]+)',show[:m.start()]))
        ck(bool(writes) and writes[-1][1].strip()==value)
    # ListView super receives the exact-mode branch or the bounded AT_MOST mode.
    measure_file=next(p for p in reg.glob('Registration265$*.smali') if '.super Landroid/widget/ListView;' in p.read_text())
    measure=method(measure_file,'onMeasure(II)V')
    ck('0x40000000' in measure and '-0x80000000' in measure)
    ck('Math;->min(II)I' in measure and 'ListView;->onMeasure(II)V' in measure)
    ck('MeasureSpec;->makeMeasureSpec(II)I' in measure)
    tile=(reg/'Registration265$Tile.smali').read_text();ck(tile.count('->compactLabel(Landroid/widget/TextView;I)V')==2)
    compact=method(main,'compactLabel(Landroid/widget/TextView;I)V');ck('->setPaddingRelative(IIII)V' in compact and '->setIncludeFontPadding(Z)V' in compact)
    # Shared code must still furnish the rounded mask and must not layer a rect on this control.
    ui=shared/'UiDialogs.smali'
    action=method(ui,'actionButton(Landroid/widget/Button;Z)V')
    ck('nicoid-dialog-action' in action and '->ripple233(' in action)
    ripple=method(ui,'ripple233(Landroid/content/Context;Landroid/graphics/drawable/Drawable;Landroid/content/res/ColorStateList;)Landroid/graphics/drawable/RippleDrawable;')
    ck('ColorDrawable;->getColor()I' in ripple and '0x16' in ripple and 'PanelUi;->round(' in ripple)
    ck('RippleDrawable;-><init>' in ripple)
    apply=method(shared/'PressFeedback.smali','apply(Landroid/view/View;)V')
    ck('instance-of v0, v0, Landroid/graphics/drawable/RippleDrawable;' in apply)
    dialog=method(shared/'PressFeedback.smali','dialog(Landroid/app/AlertDialog;)V');ck('AlertDialog;->getButton' in dialog and '->force(' in dialog)
    pres=method(ui,'preserveColors(Landroid/view/View;)Z');ck('nicoid-dialog-action' in pres)
    print(f'Registration effective DEX measure/mask/entry: {n} assertions passed')
if __name__=='__main__':verify(*sys.argv[1:])
