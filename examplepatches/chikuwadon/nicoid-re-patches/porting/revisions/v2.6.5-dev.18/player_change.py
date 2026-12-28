"""Actual dev17 native central playback morph lifecycle delta (no transport or view layout edits)."""
from pathlib import Path
import re
OWNED=("PlayerMotion308","PlayerIcons")
def once(s,old,new):
    n=s.count(old)
    if n!=1:raise ValueError((n,old[:150]))
    return s.replace(old,new)
def method(s,name,fn):
    m=list(re.finditer(r"(?ms)^\.method "+re.escape(name)+r"\n.*?^\.end method$",s))
    if len(m)!=1:raise ValueError((name,len(m)))
    p=m[0];return s[:p.start()]+fn(p.group())+s[p.end():]
def bind(s):
    start=s.index('    .line 49\n')
    end=s.index('    .line 56\n',start)
    if 'LayerDrawable;->getDrawable(I)' not in s[start:end]:raise ValueError("old one-layer bind")
    s=s[:start]+'''    .line 49
    iget-object v0, p2, Le/e/a/PlayerIcons$Icon;->name:Ljava/lang/String;

    invoke-static {v0}, Le/e/a/PlayerMotion308;->glyph(Ljava/lang/String;)Z

    move-result v0

    if-eqz v0, :motion18_no_previous

    invoke-static {p0, p1, p2}, Le/e/a/PlaybackMorphOwner265;->previous(Landroid/view/View;Landroid/graphics/drawable/Drawable;Le/e/a/PlayerIcons$Icon;)Le/e/a/PlayerIcons$Icon;

    move-result-object p1

    if-nez p1, :motion18_previous

    :motion18_no_previous
    return-void

    :motion18_previous
    const/4 v1, 0x0

'''+s[end:]
    return s
def tick(s):
    start=s.index('    .line 37\n')
    end=s.index('    .line 43\n',start)
    old=s[start:end]
    if 'Drawable;->getCallback()' not in old or 'ExpressiveMotion264;->enabled' not in old:raise ValueError("old tick owner")
    s=s[:start]+'''    .line 37
    iget-object v0, p0, Le/e/a/PlayerMotion308;->target:Landroid/graphics/drawable/Drawable;

    invoke-static {v0}, Le/e/a/PlaybackMorphOwner265;->activeOwner(Landroid/graphics/drawable/Drawable;)Landroid/view/View;

    move-result-object v2

    if-eqz v2, :cond_38

'''+s[end:]
    s=once(s,'    .line 44\n    iget-object p1, p0, Le/e/a/PlayerMotion308;->target:Landroid/graphics/drawable/Drawable;\n\n    invoke-virtual {p1}, Landroid/graphics/drawable/Drawable;->invalidateSelf()V',
              '    .line 44\n    iget-object v0, p0, Le/e/a/PlayerMotion308;->target:Landroid/graphics/drawable/Drawable;\n\n    invoke-static {v2, v0}, Le/e/a/PlaybackMorphOwner265;->redraw(Landroid/view/View;Landroid/graphics/drawable/Drawable;)V')
    # v2 was previously p0 alias for .registers 4 (p0=v2,p1=v3).
    # Allocate one extra local; all named p aliases still refer to proper parameters.
    return once(s,'    .registers 4','    .registers 5')
def modify(root):
    base=Path(root)
    if (base/'e/e/a').is_dir():base=base/'e/e/a'
    p=base/'PlayerMotion308.smali';s=p.read_text()
    s=method(s,'constructor <init>(Landroid/graphics/drawable/Drawable;F)V',lambda x:once(once(x,'Le/e/a/ExpressiveMotion264;->fastEffects()Landroid/view/animation/Interpolator;','Le/e/a/PlaybackMorphOwner265;->curve()Landroid/animation/TimeInterpolator;'),'const-wide/16 p1, 0xb9','const-wide/16 p1, 0x154'))
    s=method(s,'static bind(Landroid/view/View;Landroid/graphics/drawable/Drawable;Le/e/a/PlayerIcons$Icon;)V',bind)
    s=method(s,'public onAnimationUpdate(Landroid/animation/ValueAnimator;)V',tick);p.write_text(s)
    p=base/'PlayerIcons.smali';s=p.read_text()
    s=method(s,'private static apply(Landroid/view/View;Ljava/lang/String;)V',lambda x:once(x,
       '    invoke-static/range {p0 .. p1}, Le/e/a/PlayerOverlayMotion265;->legacyFeedback(Landroid/view/View;Ljava/lang/String;)V',
       '''    invoke-static/range {p0 .. p1}, Le/e/a/PlayerOverlayMotion265;->legacyFeedback(Landroid/view/View;Ljava/lang/String;)V

    invoke-static {p0, p1}, Le/e/a/PlaybackMorphOwner265;->samePlayback(Landroid/view/View;Ljava/lang/String;)Z

    move-result v0

    if-eqz v0, :motion18_bind

    return-void

    :motion18_bind'''))
    def attach(x):
        m=re.search(r"    if-eqz v5, (:\w+)\n\n    invoke-virtual \{v5\}, Landroid/view/View;->getBackground\(\)Landroid/graphics/drawable/Drawable;",x)
        if m is None:raise ValueError("owned prior root before feedback")
        old=m.group(0);lbl=m.group(1)
        return once(x,old,old.replace('    invoke-virtual {v5}',f'''    invoke-static {{v5}}, Le/e/a/PlaybackMorphOwner265;->owned(Landroid/view/View;)Z

    move-result v6

    if-nez v6, {lbl}

    invoke-virtual {{v5}}'''))
    s=method(s,'public static attach(Landroid/view/View;)V',attach);p.write_text(s)
apply=modify
change_native=modify
