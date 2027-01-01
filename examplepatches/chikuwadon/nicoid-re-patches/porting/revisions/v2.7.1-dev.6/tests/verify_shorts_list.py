"""Check candidate emitted list-chrome/card DEX paths (dev.6 L01-L10).
Receives the established cumulative verification arguments. Geometry, pixel
rendering, real accessibility interaction and scroll still require host/device.
"""
from pathlib import Path
import re,sys
parent,candidate,cache,helper,material,native=map(Path,sys.argv[1:])
def require(ok,msg):
    if not ok: raise AssertionError(msg)
def read(owner):
    return (helper/'e/e/a'/(owner+'.smali')).read_text()
def body(owner,name):
    found=[m for m in re.findall(r'(?ms)^\.method [^\n]+\n.*?^\.end method',read(owner)) if (' '+name+'(') in m.splitlines()[0]]
    require(len(found)==1,owner+'.'+name+' ambiguous')
    return found[0]
def has(owner,name,*parts):
    m=body(owner,name)
    for token in parts:require(token in m,owner+'.'+name+' missing '+token)
    return m
# L01 real submit moved into actual shared input; passive glyph suppressed only
# for this field, via explicit keyed tag. Clear path still calls original action.
s=has('ShortsChrome274','search','NgWidgets269;->searchField(','->removeView(','->addView(','0x7e027402','Boolean;->TRUE','IconMotion265;->wrap(','->setPaddingRelative(','->setContentDescription(')
require(s.count('->removeView(')==2,'search must remove both original independent children')
has('NgWidgets269$FieldRow','onDraw','0x7e027402','Boolean;->TRUE','Boolean;->equals(')
has('ShortsChrome274$Clear','onClick','->setText(','->performClick()Z')
# L02 compact visual filter chip; full touch target remains.
has('ShortsChrome274','sortStyle','InsetDrawable;','RippleDrawable;','0x30','->setMinHeight(','->setIncludeFontPadding(Z)V')
has('ShortsChrome274','status','->setGravity(I)V','->setIncludeFontPadding(Z)V','DialogColors;->muted(Z)I','->setTextColor(I)V')
has('ShortsChrome274','sortLabel','ControlChrome270;->bindStart(','IconMotion265;')
# L03,L06 single metadata block and separate real, circular overflow target.
s=has('ShortsCard274','menu','0x30','->removeView(','->addView(','->setMinWidth(','->setMinHeight(','IconMotion265;->wrap(','RippleDrawable;','->setForeground(')
require(s.count('->removeView(')==2,'expected count and precise date reparenting')
has('ShortsCard274','dateStyle','->setMaxLines(','->setEllipsize(','->setHorizontallyScrolling(')
# L04 no per-frame gradient construction.
has('ShortsCard274$BottomInk','onBoundsChange','LinearGradient;')
require('LinearGradient;' not in body('ShortsCard274$BottomInk','draw'),'gradient allocation during draw')
# L05 parent remains rounded and child-only preference uses same original cache.
has('ShortsBrowser$Card','<init>','0x10','->setClipToOutline(Z)V')
s=has('ShortsBrowser','bindThumbnail','ThumbnailCorners;->apply(Landroid/view/View;)V','ShortImages;->load(')
require('ThumbnailCorners;->applyWithParent(' not in s and 'ModernShorts;->loadThumbnail(' not in s,'parent outline may be overridden by generic thumbnail corner code')
# L07,L08,L10 one shared blur per band and dynamic measured reserve, preserved
# stationary grid and original first/restored position path. No per-card blur.
s=has('ShortsChrome274','finish','SelectionSurface263;->wrapSource(','ShortsChrome274$Overlay;','->setClipToPadding(Z)V','->setMargins(IIII)V')
require(s.count('SelectionSurface263;->wrapSource(')==2,'exactly two stationary chrome glass surfaces')
has('ShortsChrome274$Overlay','onMeasure','->getMeasuredHeight()I','->setPadding(IIII)V','->setVisibility(I)V')
has('ShortsChrome274','capture','->getFirstVisiblePosition()I','->getPaddingTop()I')
has('ShortsChrome274','restore','->setSelectionFromTop(II)V')
require('dispatchDraw(' not in read('ShortsCard274$Grid'),'do not disable real glass source sampling by clipping grid draw')
# L09 existing common neutral static footer roles and motion owners, no custom
# gesture/listener replacing native callbacks.
has('ShortsChrome274','image','ControlChrome270;->circle(','ControlChrome270;->bindImage(','PanelUi;->ink(')
has('ShortsChrome274','button','ControlChrome270;->iconButton(')
for owner in ('ShortsCard274','ShortsCard274$Grid','ShortsCard274$BottomInk','ShortsBrowser$Card'):
    s=read(owner)
    require('SelectionSurface263;' not in s and 'PageGlass257;' not in s and 'Bitmap;->createBitmap(' not in s,'per-card backdrop or bitmap allocation '+owner)
print('PASS dev.6 emitted list L01-L10 route invariants; native host/device geometry separate')
