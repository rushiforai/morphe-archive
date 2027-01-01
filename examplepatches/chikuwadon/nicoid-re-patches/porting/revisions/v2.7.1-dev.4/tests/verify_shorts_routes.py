"""Check the actual emitted Shorts owner routes, not historical sample Java."""
import hashlib,re,sys
from pathlib import Path
parent,candidate,cache,helper,material,native=map(Path,sys.argv[1:])

def require(ok,msg):
    if not ok: raise AssertionError(msg)
def read(owner):return (helper/'e/e/a'/(owner+'.smali')).read_text()
def methods(owner):return re.findall(r'(?ms)^\.method [^\n]+\n.*?^\.end method',read(owner))
def body(owner,name):
    result=[m for m in methods(owner) if (' '+name+'(') in m.splitlines()[0]]
    require(len(result)==1,'method not unique '+owner+'.'+name)
    return result[0]
def has(owner,name,*tokens):
    m=body(owner,name)
    for token in tokens:require(token in m,'missing '+owner+'.'+name+' -> '+token)
def same(owner,sha):
    d=hashlib.sha256((helper/'e/e/a'/(owner+'.smali')).read_bytes()).hexdigest()
    require(d==sha,'unchanged runtime owner diverged '+owner)

# Reachable UI pathway begins in live Activity bootstrap. Grid, adapter and card
# identity are explicit; no historical ShortsHomeUi fallback is asserted.
has('ModernShorts','bootstrap','->buildHome(','ShortsBrowser;->attach(')
has('ModernShorts','renderHome','ShortsBrowser;->render(')
has('ShortsBrowser','attach','ShortsCard274$Grid;','ShortsChrome274;->search(','ShortsChrome274;->status(','ShortsChrome274;->finish(')
has('ShortsBrowser','render','ShortsBrowser$Cards;','ShortsChrome274;->sortLabel(')
has('ShortsBrowser$Cards','getView','instance-of','ShortsBrowser$Card;','ShortsBrowser$Card;->bind(')
has('ShortsBrowser$Card','<init>','ShortsCard274$Thumbnail;','ShortsCard274;->info(','ShortsCard274;->title(','ShortsCard274;->dateStyle(','ShortsCard274;->menu(','->setClipToOutline(Z)V','->setOnClickListener(','->setOnLongClickListener(')
has('ShortsBrowser$Card','bind','ShortsCard274;->bindDate(','ShortsBrowser;->access$400(','ShortsBrowser;->access$500(')
has('ShortsBrowser$Card','onMeasure','ShortsCard274;->cardHeight(')
has('ShortsBrowser$Card','lambda$new$0$e-e-a-ShortsBrowser$Card','ShortsVideoMenu;->onLongClick(Landroid/view/View;)Z')
has('ShortsBrowser','date','ShortsCard274;->posted(')
has('ShortsBrowser','showCounts','ShortsCard274;->counts(')
has('ShortsCard274','info','ShortsCard274$BottomInk;')
has('ShortsCard274','title','->setMaxLines(I)V','->setEllipsize(')
has('ShortsCard274','dateStyle','->setMaxLines(I)V','->setEllipsize(','->setHorizontallyScrolling(Z)V')
has('ShortsCard274','menu','IconMotion265;->wrap(','->setForeground(','RippleDrawable;','GradientDrawable;->setShape(I)V')
has('ShortsCard274','parse','Ljava/time/OffsetDateTime;->parse(','Ljava/time/LocalDateTime;->parse(','Ljava/time/Instant;->ofEpochSecond(','Ljava/time/Instant;->ofEpochMilli(')
has('ShortsCard274$BottomInk','onBoundsChange','LinearGradient;')
require('LinearGradient;' not in body('ShortsCard274$BottomInk','draw'),'gradient recreated during draw')
has('ShortsCard274$Grid','onMeasure','TextPaint;','->setNumColumns(I)V')
for name in ('ShortsCard274','ShortsCard274$BottomInk','ShortsCard274$Grid','ShortsCard274$Thumbnail','ShortsBrowser$Card'):
    contents=read(name)
    require('SelectionSurface263;' not in contents and 'PageGlass257;' not in contents and 'Bitmap;->createBitmap(' not in contents,'per-card blur/bitmap copy '+name)
has('ShortsChrome274','finish','SelectionSurface263;->wrapSource(','ShortsChrome274$Overlay;','->setClipToPadding(Z)V')
has('ModernShorts','search','ShortsChrome274;->capture(','ModernShorts;->clearSearch(','ModernShorts;->requestSearch(')
has('ModernShorts','clearSearch','->cancelRequest(','->recommendations:','->renderHome(','ShortsChrome274;->restore(','ModernShorts;->loadFeed(')
has('ModernShorts','lambda$28','NetworkTask;->cancelled()Z','->request:Le/e/a/NetworkTask;','->done(')
has('ShortsChrome274$Clear','onClick','->setText(','->performClick()Z')
require(body('ShortsChrome274','finish').count('SelectionSurface263;->wrapSource(')==2,'shared glass only two chrome bands')
has('SelectionSurface263','wrapSource','->setTag(ILjava/lang/Object;)V','0x7e026345','SelectionSurface263;-><init>')
has('ShortsChrome274','search','NgWidgets269;->searchField(','ControlChrome270;->iconButton(')
has('ShortsChrome274','sortLabel','ControlChrome270;->bindStart(','IconMotion265;')
has('ShortsChrome274','image','ControlChrome270;->bindImage(','ControlChrome270;->circle(')
has('ShortsChrome274','button','ControlChrome270;->iconButton(')
has('ShortsBrowser','showOrder','ShortsChrome274;->orderList(','ShortsChrome274;->sortStyle(')
# These complete emitted owners still preserve the image loader user interaction
# and shared existing menu; not rewritten to an independent set of controls.
for name,digest in {
'ShortsBrowser$Cards': 'd2bd68df731e282963d1be7f1ba54b1f6c496395b08bd2875d79daefb04d4da5',
'ShortsVideoMenu': '872c7372c7f748e7086f9a508f843eca49b3a905f64678fff839e9a03812a6a2',
'ShortsBrowser$Card$$ExternalSyntheticLambda0': '10b7bec504bb1734fbce3f46bac46894f7d4f8e48ae5b1b900d8e7bd14e29a2a',
'ShortsBrowser$Card$$ExternalSyntheticLambda1': '68938eed2bb9bc0b0d07ee93f720fdb9ce86a2e0c1ebc03d630679dc5f3f33f2',
'ShortsBrowser$Card$$ExternalSyntheticLambda2': 'af2ee0af70c48b81569effe9285680bcf45a2b9f2d1f16a972d00cbace8e409e',
}.items():same(name,digest)
print('PASS actual Shorts bootstrap/render/GridView/card/date/individual controls/shared glass; retained adapter, menu and callback owners')
