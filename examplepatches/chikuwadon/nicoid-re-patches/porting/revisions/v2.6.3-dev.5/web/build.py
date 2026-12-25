"""Rebuild only the v2.6.3-dev.4 Material MPE with main-frame TLS error attribution."""
from pathlib import Path
import hashlib, subprocess, sys, tempfile, zipfile
def run(*a): subprocess.run([str(x) for x in a], check=True)
def one(s,a,b):
    if s.count(a)!=1: raise ValueError(('unexpected input',a,s.count(a)))
    return s.replace(a,b)
base,tools,out=map(lambda n:Path(n).resolve(),sys.argv[1:])
src=Path(__file__).parent; policy='Le/e/a/MyPageWebPolicy299;'
track=policy+'->trackDocument263(Landroid/webkit/WebView;Ljava/lang/String;)V'
with tempfile.TemporaryDirectory() as d:
    t=Path(d); orig=t/'material.dex'; tree=t/'smali'; cl=tree/'e/e/a'
    data=zipfile.ZipFile(base).read('nicoid/material-slider.mpe')
    assert hashlib.sha256(data).hexdigest()=='444e06c78bac5a71b2ccb77018d62eb3b130cebf913de20fdead5c62c761f7ce'
    orig.write_bytes(data)
    cp=tools/'new/*'
    run('java','-cp',cp,'com.android.tools.smali.baksmali.Main','d','-a','28','-j','1',orig,'-o',tree)
    f=cl/'MyPageWebPolicy299.smali'; f.write_text(f.read_text()+(src/'document263.smali.inc').read_text())
    f=cl/'MyPageSite299$Install.smali';s=f.read_text();a='    invoke-virtual {v1, v3}, Landroid/webkit/WebView;->loadUrl(Ljava/lang/String;)V'
    f.write_text(one(s,a,'    invoke-static {v1, v3}, '+track+'\n\n'+a))
    f=cl/'MyPageSite299$Guard.smali';s=f.read_text()
    a='    invoke-virtual {v0, p1}, Le/e/a/MyPageSite299;->beginDocument(Landroid/webkit/WebView;)V'
    s=one(s,a,'    invoke-static {p1, p2}, '+track+'\n\n'+a)
    a='    if-eqz v2, :cond_33\n\n    return v3'
    s=one(s,a,'    if-eqz v2, :cond_33\n\n    invoke-static {p1, v0}, '+track+'\n\n    return v3')
    z=s.index('.method public onReceivedSslError(');x=s.index('    if-eqz v0, :cond_28',z);y=s.index('    move v6, v2',x)+len('    move v6, v2')
    s=s[:x]+'    invoke-static {p1, v0}, '+policy+'->isDocument263(Landroid/webkit/WebView;Ljava/lang/String;)Z\n\n    move-result v6'+s[y:]
    # Chromium reports non-recoverable handshake failures through the
    # authoritative WebResourceRequest main-frame branch, not SslErrorHandler.
    # Use exactly the same 3 locale strings as the original SSL screen.
    z=s.index('.method public onReceivedSslError(');x=s.index('    const-string v3, "Unable to verify',z);y=s.index('    # invokes:',x)
    st=s[x:y].replace('const-string v3,','const-string v1,').replace('const-string v5,','const-string v4,').replace('const-string v7,','const-string v6,')
    z=s.index('.method public onReceivedError(');x=s.index('    :cond_65\n',z)+len('    :cond_65\n');y=s.index('    # invokes:',x)
    original=s[x:y]
    s=s[:x]+'''    if-eqz p3, :netD5
    invoke-virtual {p3}, Landroid/webkit/WebResourceError;->getErrorCode()I
    move-result v0
    const/16 v1, -0xb
    if-ne v0, v1, :netD5
    iget-object p1, p0, Le/e/a/MyPageSite299$Guard;->trace:Le/e/a/MyPageWebTrace300;
    const/4 v0, 0x7
    invoke-virtual {p1, v0}, Le/e/a/MyPageWebTrace300;->stage(I)V
    iget-object p1, p0, Le/e/a/MyPageSite299$Guard;->owner:Le/e/a/MyPageSite299;
    move-object v0, p1
'''+st+'    goto :renderErrorD5\n\n    :netD5\n'+original+'    :renderErrorD5\n'+s[y:]
    f.write_text(s)
    run('java','-cp',cp,'com.android.tools.smali.smali.Main','a','-a','28','-j','1',tree,'-o',out)
print('Material',out.stat().st_size,hashlib.sha256(out.read_bytes()).hexdigest())
