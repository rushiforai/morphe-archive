"""Inspect actual owner/transition gates without assuming presentation succeeded in Android."""
import sys,tempfile,subprocess,os,zipfile,re
from pathlib import Path
p,cache,enj=map(Path,sys.argv[1:4]);sys.path.insert(0,str(enj))
from enjarify.parsedex import DexFile
from enjarify.mutf8 import decode
cp=os.pathsep.join(str(x) for x in sorted((cache/'new').glob('*.jar')))
types={'e/e/a/VideoTabInlineController248','e/e/a/VideoTabInlineController248$3','e/e/a/InfoPending312','e/e/a/SelectionSurface263'}
def method(s,name):
 m=re.search(r'^\.method (?:[^\n]* )?'+re.escape(name)+r'\([^\n]*\n.*?^\.end method$',s,re.M|re.S)
 assert m,name
 return m[0]
def ordered(s,*tokens):
 q=-1
 for t in tokens:
  m=s.index(t,q+1);assert m>q,t;q=m
with tempfile.TemporaryDirectory() as tmp,zipfile.ZipFile(p) as z:
 w=Path(tmp);out=w/'src';hits=set()
 for i,n in enumerate(z.namelist()):
  if n!='nicoid/helpers.mpe' and not re.fullmatch(r'classes\d*\.dex',n):continue
  d=z.read(n);found={decode(c.name) for c in DexFile(d).classes}&types
  if not found:continue
  assert not (found&hits);hits|=found;f=w/('%d.dex'%i);f.write_bytes(d)
  subprocess.run(['java','-XX:-UsePerfData','-XX:ActiveProcessorCount=1','-Xmx320m','-cp',cp,'com.android.tools.smali.baksmali.Main','d','-a','28','-j','1','--classes',','.join('L'+s+';' for s in sorted(found)),str(f),'-o',str(out)],check=True)
 assert hits==types
 def read(t):return (out/f'{t}.smali').read_text()
 v=read('e/e/a/VideoTabInlineController248');req=read('e/e/a/VideoTabInlineController248$3');helper=read('e/e/a/InfoPending312');glass=read('e/e/a/SelectionSurface263')
 i=method(v,'install');f=method(v,'finishInfo313')
 ordered(i,'->mount(Ljava/lang/Object;)V','->getParent()', '->current(', '->showVideo()V','->finishInfo313(', '->pending:','->hasInfoFade313(', '->information311(')
 # Exactly one success/handoff site and failure cleanup; on stale entry no handoff.
 assert i.count('->finishInfo313(')==1 and i.count('->clearInfoFade313()')>=2
 ordered(f,'->clearInfoFade313()','->infoLoading266:','->hideInfoLoading266()','if-ne','instance-of','->handoff313(','-><init>(Ljava/lang/Object;)','->infoFade313:')
 assert 'WeakReference' in f
 ordered(method(v,'cancel'),'->clearInfoFade313()','->hideInfoLoading266()','->pending:','->removeCallbacks(')
 a=method(v,'pendingAnchor313')
 ordered(a,'->active:','->slot()','->getParent()','->parent:','->isShown()','->isAttachedToWindow()')
 ordered(a,'->current:','->frame:','->findViewById(','"V"','->invoke(','->getParent()','->isShown()','->isAttachedToWindow()','->body:','->parent:')
 l=method(v,'loadInfo')
 ordered(l,'->showLoading311()','->dispatchInfo311(')
 q=method(v,'queueRequest248')
 ordered(q,'->cancel()','->pending:','->post(','->cancel()','->showLoading311()')
 s=method(helper,'handoff313');pd=method(helper,'onPreDraw');end=method(helper,'endFade313')
 ordered(s,'->presented:','->getParent()','->isAttachedToWindow()','->isShown()','->getWindowToken()','->motionAllowed(','->getViewTreeObserver()','->addOnPreDrawListener(','->addOnAttachStateChangeListener(','->postDelayed(')
 ordered(pd,'->getWidth()','->getHeight()','->belongsTo(','->motionAllowed(','->isInfoFadeCurrent313(','->staticContent(','->setImportantForAccessibility(','->setAccessibilityLiveRegion(','->setAlpha(','->measure(','->layout(','->fadeAdded:','->getOverlay()','->add(Landroid/view/View;)','->animate()','->alpha(','->setDuration(','->withEndAction(','->start()')
 mo=method(helper,'motionAllowed')
 assert '->getWindow()Landroid/view/Window;' in mo and 'tab_swipe_animation' in mo
 owner=method(v,'infoFadeOwner313')
 ordered(owner,'->states:','->containsKey(','->of(','->getParent()','->content:','->active:','->videoHistory248:','->current()','->page:','->currentId:','->selected:','->equals(','->find(','->active:')
 assert '->refreshInfoFade313(' in method(helper,'endFade313')
 ordered(end,'->unwatchFade()','->fadeTarget:','->fadeAdded:','->removeOnAttachStateChangeListener(','->removeOnLayoutChangeListener(','->removeCallbacks(','->withEndAction(','->cancel()', '->getOverlay()','->remove(Landroid/view/View;)')
 # New transition surface-free, no snapshots or player manipulation.
 for m in ['handoff313','onPreDraw','endFade313']:
  t=method(helper,m)
  assert not any(x in t for x in ['PixelCopy','Bitmap','getBitmap','MediaCodec','Player;','setSurface','setVideoSurface','SurfaceTexture'])
 ordered(method(glass,'source'),'->swipeSource:','->pendingInfo312(')
 print('PASS: actual selected view owner/parent/frame and slot checks, request-before-load and commit ordering, no double entrance, failure/cancel cleanup, no Surface manipulation, Glass priority static gate')
