"""Structural checks over the exact Morphe-applied or overlay Smali (not Android)."""
from pathlib import Path
import re,sys
base=Path(sys.argv[1])
def method(owner,name):
 s=(base/'e/e/a'/f'{owner}.smali').read_text()
 m=re.search(r'(?ms)^\.method [^\n]*\b'+re.escape(name)+r'\([^\n]*\n(.*?)^\.end method$',s)
 assert m,(owner,name)
 return m.group()
def ordered(s,*needles):
 n=0
 for part in needles:n=s.index(part,n)+len(part)
apply=method('CommentUi','apply')
ordered(apply,'Dev121;->ticket','Dev121;->valid','CommentContinuity118;->merge','PostEcho123;->keep','CommentNg255;->filter','CommentUi;->publish')
publish=method('CommentUi','publish')
ordered(publish,'Dev121;->valid','CommentNg255;->applicable','CastControls218;->publish','CastComments213;->publish','CommentGraph215;->publish','Dev121;->update','Handler;->post')
ordered(method('CommentUi','lambda$1'),'CommentNg255;->applicable','NicoidVideoFragment','Popup comments applied to overlay')
refresh=method('CommentNg255$2','run')
assert 'CommentUi;->apply' not in refresh,'settings refresh re-enters raw merge'
ordered(refresh,'WeakHashMap;->get','monitor-exit','CommentNg255$Batch;->ticket','Dev121;->valid','CommentNg255;->access$2','CommentNg255$Batch;->visible','CommentNg255$Batch;->ticket','CommentUi;->publish')
r=method('CommentNg255','refilter')
ordered(r,'synchronized','monitor-enter','WeakHashMap;->get','if-','CommentNg255;->prefs','CommentNg255$Batch;->raw','CommentNg255$Rules;->visible','CommentNg255$Batch;->visible','if-','CommentNg255$Batch;->ticket','CommentNg255$Batch;-><init>','WeakHashMap;->put','monitor-exit')
assert all(x not in r for x in ('Dev121;->ticket','CommentUi;->','CastComments213;->','CommentContinuity118;->','PostEcho123;->','getApplicationContext'))
for name in ('blocked','reload'):
 # On the final APK, the existing live block API (which uses the same settings)
 # still calls its preserved helper.
 p=base/'e/e/a/NicoliveNg.smali'
 if p.is_file():assert f'CommentNg255;->{"live" if name=="blocked" else "reload"}' in method('NicoliveNg',name)
print('PASS actual Smali: raw merge only in loader, latest-only refilter and originally captured ticket; prepared publishing and live hooks intact')
