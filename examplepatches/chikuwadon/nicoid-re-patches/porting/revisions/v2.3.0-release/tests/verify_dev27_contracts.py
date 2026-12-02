from pathlib import Path
import re,sys
from zipfile import ZipFile
app=Path(sys.argv[1])
def get(name):
    files=list(app.rglob(name+'.smali'))
    assert len(files)==1,(name,files)
    return files[0].read_text()
def body(raw,name):
    return re.search(r'(?ms)^\.method [^\n]*\b'+name+r'\([^\n]*\n(.*?)^\.end method',raw)[1]
q=body(get('PlayerStart215$Watch'),'separateQueueButtons')
assert 'new-array' not in q and q.count('->getLocationOnScreen')==3 and '->coordinateScratch:[I' in q
assert q.index('aget v7, v5, v2') < q.index('invoke-virtual {v4, v5}') < q.index('aget v8, v5, v2')
portrait=get('PortraitTimeline213$State')
apply=body(portrait,'apply')
assert apply.index('->removeCallbacks') < apply.index('->isInLayout') < apply.index('->post(') < apply.index('->place()')
assert '->removeCallbacks' in body(portrait,'restore')
assert '->isAttachedToWindow' in body(portrait,'run')
login=get('ModernLoginActivity')
assert all(x in body(login,'isCurrentRetry') for x in ('->retry:', '->isDestroyed()', '->isFinishing()'))
page=body(login,'loginPageFinished')
assert page.index('->removeCallbacks') < page.index('->capture') < page.index('->postLoginRetry')
release=body(login,'releaseLoginBrowser')
assert release.index('->removeCallbacks') < release.index('->removeView') < release.index('->destroy')
assert '->releaseLoginBrowser' in body(login,'onDestroy')
retry=body(get('ModernLoginRetry'),'run')
assert retry.index('->isCurrentRetry') < retry.index('->capture') < retry.index('->postLoginRetry')
assert 'Landroid/os/Handler;' not in retry
baseline,candidate=map(Path,sys.argv[2:4])
with ZipFile(baseline) as a,ZipFile(candidate) as b:
    names=lambda z: {n for n in z.namelist() if not re.fullmatch(r'classes(?:\d+)?[.]dex',n)}
    assert names(a)==names(b)
    assert all(a.read(n)==b.read(n) for n in names(a))
    print(len(names(a)),'non-DEX entries are byte-identical')
print('PASS queue scratch, deferred portrait layout, single login retry and teardown contracts')
