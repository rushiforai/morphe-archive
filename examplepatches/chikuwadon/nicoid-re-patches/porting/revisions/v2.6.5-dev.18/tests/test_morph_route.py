#!/usr/bin/env python3
"""Exact before/after native source method gate. Usage: original root, transformed root."""
from pathlib import Path
import re,sys
old,new=map(Path,sys.argv[1:]);checks=0
def ck(c,msg):
 global checks
 checks+=1
 if not c:raise AssertionError(msg)
def methods(root,clazz):
 p=root/'e/e/a'/(clazz+'.smali') if (root/'e/e/a').is_dir() else root/(clazz+'.smali')
 return dict(re.findall(r'(?ms)^\.method ([^\n]+)\n(.*?)^\.end method$',p.read_text()))
a,b=methods(old,'PlayerMotion308'),methods(new,'PlayerMotion308')
ck(a.keys()==b.keys(),'native morph method inventory invariant')
want={'constructor <init>(Landroid/graphics/drawable/Drawable;F)V','static bind(Landroid/view/View;Landroid/graphics/drawable/Drawable;Le/e/a/PlayerIcons$Icon;)V','public onAnimationUpdate(Landroid/animation/ValueAnimator;)V'}
ck({k for k in a if a[k]!=b[k]}==want,'only constructor/bind/tick changed; exact native glyphFrame, to, settle preserved')
constructor=b[next(k for k in want if '<init>' in k)]
ck('PlaybackMorphOwner265;->curve()Landroid/animation/TimeInterpolator;' in constructor and 'const-wide/16 p1, 0x154' in constructor,'340ms curve')
bind=b[next(k for k in want if 'bind(' in k)]
ck(bind.index('PlayerMotion308;->glyph')<bind.index('PlaybackMorphOwner265;->previous'),'no registration unowned glyph')
ck('iget-object v3, p1, Le/e/a/PlayerIcons$Icon;->motion308:' in bind and 'iput-object p2, v3, Le/e/a/PlayerMotion308;->target:' in bind and 'iput-object v3, p2, Le/e/a/PlayerIcons$Icon;->motion308:' in bind,'existing actuator transferred, current phase preserved')
ck('ExpressiveMotion264;->startEnabled' in bind and 'PlayerMotion308;->settle(F)V' in bind,'reduced-motion start guard')
tick=b[next(k for k in want if 'onAnimationUpdate' in k)]
ck(tick.index('PlaybackMorphOwner265;->activeOwner')<tick.index('PlayerMotion308;->mix'),'validate live exact owner before progress')
ck('PlaybackMorphOwner265;->redraw' in tick and 'PlayerMotion308;->settle(F)V' in tick,'exact root invalidate and hidden cancellation')
ck('PlayerMotion308;->goal:F' in tick and 'if-eqz v2, :cond_38' in tick,'gate false settles requested endpoint')
a,b=methods(old,'PlayerIcons'),methods(new,'PlayerIcons')
ck(a.keys()==b.keys(),'all PlayerIcons methods preserved')
want={'private static apply(Landroid/view/View;Ljava/lang/String;)V','public static attach(Landroid/view/View;)V'}
ck({k for k in a if a[k]!=b[k]}==want,'only apply/attach modified; background, listener, watcher, native toggle unchanged')
apply=b[next(k for k in want if 'apply(' in k)]
ck(apply.index('PlayerOverlayMotion265;->legacyFeedback')<apply.index('PlaybackMorphOwner265;->samePlayback')<apply.index('new-instance v1, Le/e/a/PlayerIcons$Icon;'),'tag bookkeeping before same-state dedup before allocation')
ck('if-eqz v0, :motion18_bind\n\n    return-void' in apply,'unchanged current playback state does not rebind')
ck(apply.count('PlayerMotion308;->bind')==2,'both actual Button background and ImageView image enter owner-aware bind')
attach=b[next(k for k in want if 'attach(' in k)]
ck(re.search(r'PlaybackMorphOwner265;->owned.*?\n\n    move-result v6\n\n    if-nez v6, :\w+.*?PlayerActions281;->feedback',attach,re.S)!=None,'already-owned play/pause bypass stock feedback wrapper/misinitialization')
print('Actual native motion source route:',checks,'checks PASS; original transport and glyph path methods byte-for-byte unchanged')
