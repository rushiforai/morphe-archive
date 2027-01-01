"""Re-run the accepted UI/storage/entry contracts on the assembled candidate, not source.
The old revision remains immutable; only the now-indirect ownership edge and retired
whole-button rotation are expanded into their actual dispatch/state chains.
Every other historical assertion runs.
"""
from pathlib import Path
import hashlib
import sys

HISTORICAL_SHA256 = '7cb768fff145e7f65bff2c17e27c6bc5b67a011f85aac7e3a9d06c59d478f98c'

def run(rev, helper, native):
    old = rev / 'v2.6.8-dev.15'
    f = old / 'feature_contract.py'
    data = f.read_bytes()
    if hashlib.sha256(data).hexdigest() != HISTORICAL_SHA256:
        raise AssertionError('review changed historical feature coverage')
    src = data.decode()
    anchor = '    contains("ControlChrome270","nativeIcon","IconMotion265;->wrap(","ControlChrome270;->circle(")'
    replacement = '''
    contains("ControlChrome270","nativeIcon","IconMotion265;->adopt(","ControlChrome270;->circle(","->setImageDrawable(","->genericBoundTo(")
    contains("IconMotion265","adopt","IconMotion265;->wrap(","->genericBinding:Z","->stopDelegate(","->boundRole(")
    contains("IconMotion265","genericBoundTo","->genericBinding:Z","Ljava/lang/ref/WeakReference;->get(")
    contains("IconMotion265","wrap","->track(","->replace(","Animatable")
    contains("PressFeedback","force","ControlChrome270;->nativeIcon(")
    contains("ControlChrome270","bindImage","IconMotion265;->adopt(","Animatable","RippleDrawable","->setImageDrawable(","->setCallback(")
    contains("ControlChrome270","bindStart","IconMotion265;->adopt(","CompoundButton","->getCompoundDrawablesRelative(","->setCompoundDrawablesRelative(","->setCallback(")
    for m in ("bindImage","bindStart"):
        forbidden=("->setOnClickListener(","->setOnTouchListener(","->setOnLongClickListener(","->setContentDescription(","->setText(","->setPadding(","->setLayoutParams(")
        need(not any(s in "".join(methods("ControlChrome270",m)) for s in forbidden),"no interactive owner replacement: "+m)
    contains("IconMotion265$Track","start","ExpressiveMotion264;->startEnabled(","->getGlobalVisibleRect(")
    contains("IconMotion265$Track","onAnimationUpdate","ValueAnimator;->areAnimatorsEnabled(","ExpressiveMotion264;->visible(","->stop(")
    contains("IconMotion265","setVisible","->stopDelegate(","->stop(")
    contains("IconMotion265","stop","->stopDelegate(","->stop(")
    contains("IconMotion265","onStateChange","->start(","->setState(")
    contains("IconMotion265","invalidateDrawable","->invalidateSelf(")
    contains("IconMotion265","wrap","-><init>(", "IconMotion265;->track(")
'''
    if src.count(anchor) != 1:
        raise AssertionError('accepted native glyph contract not unique')
    book_anchor = '    contains("BookmarkUi268$Pane$Cell","bindRow","->rotation(","->glyph(")'
    book_motion = '''
    contains("BookmarkUi268$Pane$Cell","bindRow","ControlChrome270;->glyph(","IconMotion265;->EXPAND:I","IconMotion265;->state(","IconMotion265;->baseline(","->setContentDescription(","->setVisibility(")
    bm="".join(methods("BookmarkUi268$Pane$Cell","bindRow"))
    need("ViewPropertyAnimator;->rotation(" not in bm and "->setRotation(" not in bm, "bookmark disclosure animates the icon, never rotates the button/target")
    contains("ControlChrome270$Glyph","drawParts", "up","down","Canvas;->draw","Glyph;->line(")
    contains("CommentSearchUi268$State","onViewAttachedToWindow","->icon:Landroid/widget/ImageButton;","IconMotion265;->SEARCH:I","->open:Z","IconMotion265;->baseline(")
    for operation in ("open","close"):
        contains("CommentSearchUi268$State",operation,"IconMotion265;->SEARCH:I","IconMotion265;->state(")

'''
    if src.count(book_anchor)!=1:raise AssertionError('accepted disclosure edge not unique')
    src=src.replace(book_anchor,book_motion)
    ns = {'__name__': 'accepted_feature_invariants', '__file__': str(f)}
    exec(compile(src.replace(anchor, replacement), str(f), 'exec'), ns)
    ns['audit_features'](helper,native)
    ui_file = old / 'ui_contract.py'
    data = ui_file.read_bytes()
    if hashlib.sha256(data).hexdigest()!='1fe35f170a1ef162edd36f5681a2d83f0241e6aaf888350c2155442df7f9b077':
        raise AssertionError('review changed historical UI coverage')
    src=data.decode();anchor="and '->rotation(F)' in book,"
    if src.count(anchor)!=1:raise AssertionError('accepted geometry/rotation edge not unique')
    src=src.replace(anchor,"and 'IconMotion265;->state(' in book and 'IconMotion265;->baseline(' in book,")
    ui={'__name__':'accepted_ui_contract','__file__':str(ui_file)}
    exec(compile(src,str(ui_file),'exec'),ui)
    ui['audit'](helper);ui['geometry']()
    print('PASS inherited UI/storage/entry regressions, actual new generic binding/callback and motion gates')
if __name__ == '__main__':
    parent, candidate, cache, helper, material, native = map(Path,sys.argv[1:])
    run(Path(__file__).resolve().parents[2],helper,native)
