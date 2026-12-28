"""Verify actual dev15 disassembly: strict method-scope changes and live state wiring.
Usage: baseline/e/e/a, candidate helper/e/e/a, candidate tls/e/e/a (or combined dir).
"""
from pathlib import Path
import re,sys
def methods(path):
    return {m[2]:m[0] for m in re.finditer(r"^\.method(?: ([^\n(]+))? ([^\s(]+\([^\n]+)\n[\s\S]*?^\.end method$",Path(path).read_text(),re.M)}
def read_method(path,sig):
    m=methods(path);assert sig in m,(path,sig);return m[sig]
def verify(before,helper,tls):
    before,helper,tls=map(Path,(before,helper,tls));n=0
    def ck(b):
        nonlocal n
        n+=1
        if not b:raise AssertionError(n)
    # Exact pre/post method scopes: all old behavior besides the neutral layer unchanged.
    pref='neutral(Landroid/content/Context;)I'
    a,b=(methods(p/'PressFeedback.smali') for p in (before,helper))
    ck(set(a)==set(b))
    for sig in a:ck(b[sig]==(a[sig].replace('.method private static neutral','.method static neutral') if sig==pref else a[sig]))
    face='face(Landroid/content/Context;IIZ)Landroid/graphics/drawable/Drawable;';feedback='feedback(Landroid/view/View;)V'
    old,new=(methods(p/'PlayerPanel310.smali') for p in (before,tls))
    ck(set(old)==set(new))
    for sig in old:
        if sig in (face,feedback):continue
        ck(old[sig]==new[sig])
    ck(new[face]==old[face].replace('UiDialogs;->accent(Landroid/content/Context;)I','PressFeedback;->neutral(Landroid/content/Context;)I'))
    ck('const/16 v0, 0x8' in new[feedback] and 'NeutralHighlight265;->player(Landroid/view/View;I)V' in new[feedback])
    # State owner still reads the player and updates selected flag + user icon accent. No
    # second ripple / layout update was added to each refresh or pre-draw callback.
    state0=(before/'PlayerPanel311$State.smali').read_text()
    state_path=tls/'PlayerPanel311$State.smali'
    if not state_path.exists():state_path=helper/'PlayerPanel311$State.smali'
    state1=state_path.read_text()
    ck(state0==state1)
    refresh=read_method(state_path,'refresh()V')
    ck('Button;->setSelected(Z)V' in refresh and 'UiDialogs;->accent(Landroid/content/Context;)I' in refresh)
    ck('NeutralHighlight265' not in refresh and '->setBackground(' not in refresh)
    # Morph new bool selects neutral only when opt-in; recover and compare full legacy constructor.
    ctor='<init>(Landroid/content/Context;II)V';newctor='<init>(Landroid/content/Context;IIZ)V'
    a,b=(methods(p/'MorphCommand264.smali') for p in (before,helper))
    ck(set(b)==set(a)|{newctor})
    for sig in a:
        if sig!=ctor:ck(a[sig]==b[sig])
    ck('const/4 v0, 0x0' in b[ctor] and 'invoke-direct {p0, p1, p2, p3, v0}' in b[ctor])
    body=b[newctor]
    ck('if-eqz p4, :highlight265_default' in body or 'PressFeedback;->neutral(Landroid/content/Context;)I' in body)
    # Canonical disassembly renames label targets; compare legacy method operations excluding
    # the new branch/label range, keeping the full original state and drawing/animation code.
    rep=re.sub(r'    if-eqz p4, [^\n]+\n[\s\S]*?    invoke-static \{p2\}, Le/e/a/PlaylistVisualD2;->ink\(I\)I',
               '    invoke-static {p2}, Le/e/a/PlaylistVisualD2;->ink(I)I',body,count=1)
    ck('PressFeedback;->neutral' not in rep and '->accent(Landroid/content/Context;I)I' in rep)
    # Live registered action and queue source entry; selected radio, glyph and badge remain.
    owner=helper/'Registration265.smali'
    reg=owner.read_text();ck('NeutralHighlight265;->secondary(Landroid/view/View;)V' in reg)
    row=read_method(owner,'rowRipple(I)Landroid/graphics/drawable/Drawable;');ck('NeutralHighlight265;->color(' in row and 'RippleDrawable;-><init>' in row)
    tile=(helper/'Registration265$Tile.smali').read_text();ck('NeutralHighlight265;->selected(Landroid/content/Context;Z)I' in tile and 'UiDialogs;->actionTextAccent' in tile)
    adapter=(helper/'Registration265$Adapter.smali').read_text();ck('RadioButton;->setChecked(Z)V' in adapter)
    queue=(helper/'QueueDialog265.smali').read_text()
    ck('NeutralHighlight265;->selected(Landroid/content/Context;Z)I' in queue)
    ck(queue.count('NeutralHighlight265;->action(Landroid/content/Context;II)Landroid/graphics/drawable/Drawable;')==3)
    ck('PlayingRows265;->bind' in queue and 'UiDialogs;->actionTextAccent' in queue)
    common=(helper/'NeutralHighlight265.smali').read_text()
    ck('PressFeedback;->neutral' in common and 'UiDialogs;->glassTabSelection36' in common and 'PlaylistVisualD2;->mix' in common)
    player=read_method(helper/'NeutralHighlight265.smali','player(Landroid/view/View;I)V')
    ck('StateListDrawable;->addState' in player and 'RippleDrawable;-><init>' in player)
    ck('View;->setBackground(' in player and 'View;->setForeground(' in player)
    ck('View;->setPaddingRelative' in player and 'View;->getPaddingStart' in player)
    print(f'Actual highlight method-scope/state entry: {n} assertions passed')
if __name__=='__main__':verify(*sys.argv[1:])
