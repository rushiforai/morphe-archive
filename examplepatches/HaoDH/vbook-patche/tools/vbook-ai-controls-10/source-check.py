"""Structural integration checks, distinct from Android runtime tests."""
from pathlib import Path
import re,json,sys,tempfile,subprocess,hashlib
S=Path(__file__).resolve().parent;root=Path(sys.argv[1]);n=0
def check(value,message):
 global n
 assert value,message
 n+=1
def read(p):return (root/p).read_text(encoding='utf-8')
def method(text,name):return next(m[0] for m in re.finditer(r'\.method .*?\.end method',text,re.S) if name in m[0].splitlines()[0])
bridge=method(read('smali_classes3/pyf.smali'),' a(')
check('const-string p1, "10"' in bridge,'capability')
check(bridge.index('__native_ai_controls_version') < bridge.index('new-instance v5, Lap4;'),'capability before database read')
check('if-eqz v8, :ai_read_extension_setting' in bridge and 'goto :ai_lookup_native_setting' in bridge,'reserved model bypass')
check('const-string p2, "translate_model"' in bridge,'native key rewrite')
check(bridge.index(':ai_lookup_native_setting') < bridge.index('sget-object v1, Lpyf;->f:'),'native fallback lookup')
check('"model_id"' in read('smali_classes3/pyf.smali'),'native model mapping')
check(not any(x in bridge for x in ['->z0(','LocalDatabase_clear','DELETE FROM']),'getter never writes credentials')
preview=read('smali/haodh/ReaderPreview.smali');eti=read('smali_classes3/eti.smali')
check(preview.index('if-ne p1, v0, :done') < preview.index('->remember('),'only current preview')
check(preview.index('ReaderCold;->position') < preview.index('iput-boolean v0, p0, Lbui;->p1:Z'),'saved offset before layout gate')
check('ReaderAnchor;->pending' in preview,'first layout has initial position')
check(eti.index('->O0(') < eti.index('ReaderCold;->arm') < eti.index('.line 497'),'cold prerequisites before raw jobs')
check('ReaderViewport;->restore' in eti,'final loader preserves live position')
viewport=read('smali/haodh/ReaderViewport.smali');current=method(viewport,' current(')
check('BoundedAiQueue;->allowed' in current and 'Lbui;->t1:I' in current,'stale-navigation guard survives eight-entry eviction')
check('ReaderCold;->shown' in method(viewport,' restore(') and '->E0()' in method(viewport,' restore('),'loader keeps live viewport')
check('if-nez p1, :explicit' in method(viewport,' choose('),'explicit navigation preserves pending anchor')
bui=read('smali/bui.smali');navigation=method(bui,' N0(')
guard=navigation.index('ReaderViewport;->current')
check(navigation.index('->Q0(') < guard < navigation.index('->h1(',guard),'late completion rejected after Q0 before resumed refresh')
check('return-object' in navigation[guard:navigation.index('invoke-interface {v2}',guard)],'stale branch returns before navigation callback')
check('ReaderFailure;->preserve' in bui,'error handling retains preview')
check('ReaderViewport;->prepare' in read('smali/haodh/ReaderFailure.smali'),'error handling retains viewport')
watch=read('smali/haodh/QueueWatch.smali')
check('.implements Ldwe;' in watch,'Compose lifecycle observer')
check('QueueUi;->watch' in method(watch,' d('),'attach on remembered')
check('QueueUi;->unwatch' in method(watch,' b('),'detach on forgotten')
check('->b()V' in method(watch,' a('),'detach on abandoned')
menu=read('smali/haodh/QueueMenu.smali')
check('Lyc;->c(' in menu and 'Len2;->i(' in menu,'native theme components')
check('AlertDialog' not in menu and 'setBackgroundColor' not in menu,'no independent theme')
f1=method(bui,' F1(')
check('NativeAiForeground;->begin' in f1,'capture profile before suspending')
check('NativeAiForeground;->lookup' not in f1 and 'Lcji;->p0(' in f1,'native saved-content coroutine restored')
check('ReaderReady;->publish' in preview,'ready preview opens native cover')
check('ReaderReady;->keepTitle' in f1 and 'ReaderReady;->savedTitle' in f1,'AI cannot overwrite TOC title from prose')
check('NativeAiForeground;->loaded' in f1,'positive saved result marked before generation checks')
callback=read('smali/haodh/NativeDbCallback.smali')
check('.super Lnnh;' in callback and '.implements Llq7;' in callback,'SQL callback is a native suspend lambda')
check('NativeAiStorage;->performOperation' in callback,'SQL operation delegated without Java proxy')
check(f1.index('NativeAiForeground;->stage') < f1.index('Lcji;->V(') < f1.index('NativeAiForeground;->commit'),'save only after native cache invalidation')
check('NativeAiStorage;->remove' in read('smali_classes3/t77.smali'),'native removal clears saved variants')
check('QueueUi;->screen' in menu and '->chapterRow' in menu,'native confirmation/result panels')
check('SavedReader;->shown' in preview,'duplicate raw preview cannot replace displayed saved text')
check('SavedReader.schedule' in (S/'java/haodh/ReaderReady.java').read_text(encoding='utf-8'),'saved read independent of cover state')
check('readSaved' in (S/'java/haodh/SavedReader.java').read_text(encoding='utf-8') and 'await(engine' not in (S/'java/haodh/SavedReader.java').read_text(encoding='utf-8'),'saved renderer never invokes AI provider')
# Replay all native edits on the exact original fragments; reject wrong input before any write.
plans=json.loads((S/'native-patches.json').read_text(encoding='utf-8'))
with tempfile.TemporaryDirectory() as folder:
 base=Path(folder)
 for plan in plans:
  result=read(plan['path']).splitlines(keepends=True)
  # Reconstruct the old full file from the known resulting file using reverse offsets.
  delta=0
  for edit in plan['edits']:
   start=edit['start']+delta
   assert result[start:start+len(edit['new'])]==edit['new']
   result[start:start+len(edit['new'])]=edit['old']
   # Reconstruction removes each delta immediately; later starts remain original offsets.
  p=base/plan['path'];p.parent.mkdir(parents=True,exist_ok=True);p.write_text(''.join(result),encoding='utf-8')
  check(hashlib.sha256(p.read_text(encoding='utf-8').encode()).hexdigest()==plan['baseSha256'],'base reconstruction')
 subprocess.run([sys.executable,str(S/'apply.py'),str(base)],check=True)
 for plan in plans:check((base/plan['path']).read_text(encoding='utf-8')==read(plan['path']),'exact delta replay')
 before={plan['path']:(base/plan['path']).read_bytes() for plan in plans}
 result=subprocess.run([sys.executable,str(S/'apply.py'),str(base)],capture_output=True)
 check(result.returncode!=0,'reject already patched input')
 check(all((base/k).read_bytes()==v for k,v in before.items()),'failed preflight writes nothing')
print(str(n)+' structural integration checks passed (not phone tests)')
