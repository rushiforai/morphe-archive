"""Verify actual emitted Shorts recommendation, prefetch and metadata routes.
Runtime behavior is tested separately using projected DEX and synthetic HTTP;
physical app lifecycle and live account behavior still require device tests.
"""
from pathlib import Path
import sys,re
_parent,_candidate,cache,helper,_material,_native=map(Path,sys.argv[1:])
# CI structural guards run on exact final emitted owners.
def read(n): return (helper/'e/e/a'/(n+'.smali')).read_text()
def body(n,k):
 m=[m for m in re.findall(r'(?ms)^\.method [^\n]+\n.*?^\.end method',read(n)) if ' '+k+'(' in m.splitlines()[0]]
 assert len(m)==1,(n,k);return m[0]
def has(n,k,*t):
 m=body(n,k)
 for x in t:assert x in m,(n,k,x)
has('ModernShorts','lambda$9','->initialPages:I','->firstIndex277(','->fillInitialHome(')
initial=body('ModernShorts','lambda$9')
assert initial.index('->initialPages:I') < initial.index('->renderHome(') < initial.index('->launch(')
assert initial.count('->busy:Z')>=3 and body('ModernShorts','lambda$12').count('->busy:Z')>=3
has('ModernShorts','lambda$2','->scopeHome277(','->fillInitialHome(')
has('ModernShorts','loadMoreHome','->homeVisible:Z','->launching:Z','->busy:Z','->searching:Z','->nextAnchor(','->pendingInitial:Z','->prefetchDeadline:J','->request(')
has('ModernShorts','lambda$12','->append(','->capture(','->restore(','->fillInitialHome(','->cooldown277(')
has('ModernShorts','cancelPrefetch277','->cancelRequest(','->remove(Ljava/lang/Object;)Z','->pendingInitial:Z','->initialPages:I')
has('ModernShorts$2','onActivityPaused','->homeVisible:Z','->cancelPrefetch277(')
has('ModernShorts$2','onActivityResumed','->homeVisible:Z','->redraw:')
has('ModernShorts','request','->requestAccount:Ljava/lang/String;','->cookie(')
has('ModernShorts','lambda$28','->cancelled()Z','->dead:Z','->request:','->requestAccount:','Objects;->equals(','->done(')
has('ModernShorts','lambda$29','recipeId=video_short_watch_recommendation','&videoId=','&currentVideoId=','->setUseCaches(Z)V','->optJSONObject(I)','->getJSONArray(','->date(')
has('ModernShorts','lambda$30','->date(')
has('ShortsBrowser','commentCount277','"count"','"comment"','"commentCount"','->comments:I')
assert '.field comments:I' in read('ModernShorts$Item')
assert '->comments:I' in read('ModernShorts$Item') and 'const/4 p1, -0x1' in read('ModernShorts$Item')
has('ShortsBrowser$1','onScroll','-0xc','->loadMoreHome(')
has('ShortsBrowser','firstIndex277','->order:I','0x5','->indexOf(')
has('ShortsBrowser','lambda$render$5','Random;->nextLong()J')
has('ShortsBrowser','merge','ModernShorts;->append(','randomSeeds','LinkedHashSet;->clear(')
has('ShortsBrowser','nextAnchor','0xc8','LinkedHashSet;->add(')
print('PASS emitted Shorts recipe / prefetch / dedup / account / random / metadata routes')
