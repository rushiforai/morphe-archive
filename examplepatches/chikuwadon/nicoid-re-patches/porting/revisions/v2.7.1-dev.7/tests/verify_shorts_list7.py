"""Check effective dev.7 listing comment counts and inline loading routes.
Use the standard six cumulative regression arguments, not source-only tests.
"""
from pathlib import Path
import sys,re
parent,candidate,cache,helper,material,native=map(Path,sys.argv[1:])
def require(ok,msg):
    if not ok:raise AssertionError(msg)
def read(owner): return (helper/'e/e/a'/(owner+'.smali')).read_text()
def body(owner,name):
    found=[m for m in re.findall(r'(?ms)^\.method [^\n]+\n.*?^\.end method',read(owner)) if (' '+name+'(') in m.splitlines()[0]]
    require(len(found)==1,owner+'.'+name+' ambiguous');return found[0]
def has(owner,name,*tokens):
    m=body(owner,name)
    for t in tokens:require(t in m,owner+'.'+name+' missing '+t)
    return m
# Real same-response metadata reaches actual card owner, not a new request.
has('ShortsBrowser','showCounts','ModernShorts$Item;->views:I','ModernShorts$Item;->comments:I','ModernShorts$Item;->likes:I','ShortsCard274;->counts(Landroid/widget/TextView;III)V')
has('ShortsBrowser$Card','bind','->access$400(','->bindDate(')
has('ShortsCard274','counts','UiDialogs;->accent(Landroid/content/Context;)I','->setContentDescription(','->setVisibility(I)V')
require(body('ShortsCard274','counts').count('ShortsCard274;->appendCount(')==3,'three known count roles')
has('ShortsCard274','appendCount','VideoCounts$CountIcon;-><init>(II)V','VideoCountRules;->format(')
require('if-ltz' in body('ShortsCard274','appendCount') or 'if-gez' in body('ShortsCard274','appendCount'),'unknown value guard')
# Same actual progress widget, no added progress driver or new callback.
has('ShortsBrowser','attach','ModernShorts$Home;->progress:Landroid/widget/ProgressBar;','ShortsChrome274;->status(Landroid/widget/TextView;Landroid/widget/TextView;Landroid/widget/ProgressBar;)V')
has('ShortsChrome274','status','->getParent()','->removeView(','->addView(','->setLayoutParams(','0x16','->setMarginStart(I)V')
require('->setVisibility(I)V' not in body('ShortsChrome274','status'),'must preserve native loading visibility')
loading=has('ShortsChrome274','loading','PanelUi;->tr(','->setText(',
    r'Searching\u2026',r'Loading\u2026',
    r'\u691c\u7d22\u4e2d\u2026',r'\u8aad\u307f\u8fbc\u307f\u4e2d\u2026',
    r'\u641c\u5c0b\u4e2d\u2026',r'\u6b63\u5728\u8f09\u5165\u2026')
# Compiler may merge the localized branch call; verify exact literals, not count.
for name in ['buildHome','loadFeed','search']:
    has('ModernShorts',name,'ShortsChrome274;->loading(Landroid/widget/TextView;Z)V')
print('PASS actual dev.7 accent glyphs/three known counts, reused inline progress and concise localized state paths')
