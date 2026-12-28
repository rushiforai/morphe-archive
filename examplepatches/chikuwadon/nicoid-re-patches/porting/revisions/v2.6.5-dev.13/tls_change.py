"""Guarded localized overlay onto the exact dev.12 material-slider WebView classes.
No trust configuration or HTTP/resource allowlist is changed.
"""
from pathlib import Path
import hashlib,re
OWNED=('e/e/a/MyPageSite299','e/e/a/MyPageSite299$Guard','e/e/a/MyPageWebPolicy299')
BASE={'e/e/a/MyPageSite299': '0a664e6ca3656a765cc01790b41ea7f1c6a572eadd052b14bf462ff11d9a9b2a', 'e/e/a/MyPageSite299$Guard': '148ec54e202aaff2f13e20b658e00cbce903789f84e2f6fae70d72d0a1bdd9c7', 'e/e/a/MyPageWebPolicy299': 'ae8412fc1bd4f78e1b907c173941ce40150c5995acf969ff15601bfbe5a048cc'}
TLS='Le/e/a/WebTls265;'

def need(ok,why):
    if not ok:raise ValueError(why)
def replace(s,a,b):
    need(s.count(a)==1,'missing/ambiguous WebView anchor: '+a[:150]);return s.replace(a,b,1)
def method(s,name,fn):
    pat=r'(?ms)^\.method [^\n]*'+re.escape(name)+r'\n.*?^\.end method$';m=list(re.finditer(pat,s));need(len(m)==1,'unknown WebView method '+name)
    a=m[0];return s[:a.start()]+fn(a[0])+s[a.end():]
def after(s,a,code):return replace(s,a,a+'\n'+code)
def before(s,a,code):return replace(s,a,code+'\n'+a)

def guard(s):
    def started(x):
        a='    if-eqz v0, :cond_35\n\n    iget-object v0, p0, Le/e/a/MyPageSite299$Guard;->initial:Ljava/net/URI;'
        return replace(x,a,'    if-eqz v0, :cond_35\n\n    invoke-static {p1, p2}, '+TLS+'->started(Landroid/webkit/WebView;Ljava/lang/String;)Z\n\n    move-result v0\n\n    if-eqz v0, :cond_35\n\n    iget-object v0, p0, Le/e/a/MyPageSite299$Guard;->initial:Ljava/net/URI;')
    s=method(s,'onPageStarted(Landroid/webkit/WebView;Ljava/lang/String;Landroid/graphics/Bitmap;)V',started)
    s=method(s,'onPageCommitVisible(Landroid/webkit/WebView;Ljava/lang/String;)V',lambda x:before(x,'    invoke-direct {p0, p2}, Le/e/a/MyPageSite299$Guard;->allowed(Ljava/lang/String;)Z','    invoke-static {p1, p2}, '+TLS+'->candidate(Landroid/webkit/WebView;Ljava/lang/String;)Z\n\n    move-result v0\n\n    if-eqz v0, :cond_2b\n'))
    def intercept(x):
        a='    .local v4, "main":Z';return after(x,a,'    invoke-static {p1, v3, v4}, '+TLS+'->request(Landroid/webkit/WebView;Ljava/net/URI;Z)V\n')
    s=method(s,'shouldInterceptRequest(Landroid/webkit/WebView;Landroid/webkit/WebResourceRequest;)Landroid/webkit/WebResourceResponse;',intercept)
    # The explicit main navigation begins loading before the asynchronous start
    # callback. Never let the prior visible document satisfy the new epoch.
    def override(x):
        return after(x,'    invoke-static {p1, v0}, Le/e/a/MyPageWebPolicy299;->trackDocument263(Landroid/webkit/WebView;Ljava/lang/String;)V','    invoke-static {p1}, '+TLS+'->awaiting(Landroid/webkit/WebView;)Z\n\n    move-result v2\n\n    if-eqz v2, :tls265_override_ready\n\n    iget-object v2, p0, Le/e/a/MyPageSite299$Guard;->owner:Le/e/a/MyPageSite299;\n\n    invoke-virtual {v2, p1}, Le/e/a/MyPageSite299;->beginDocument(Landroid/webkit/WebView;)V\n\n    :tls265_override_ready\n')
    s=method(s,'shouldOverrideUrlLoading(Landroid/webkit/WebView;Landroid/webkit/WebResourceRequest;)Z',override)
    for name,dest in [('onReceivedError(Landroid/webkit/WebView;Landroid/webkit/WebResourceRequest;Landroid/webkit/WebResourceError;)V',':cond_9c'),('onReceivedHttpError(Landroid/webkit/WebView;Landroid/webkit/WebResourceRequest;Landroid/webkit/WebResourceResponse;)V',':cond_8a')]:
        s=method(s,name,lambda x,dest=dest:after(x,'    :cond_13','    invoke-static {p1, p2}, '+TLS+'->currentError(Landroid/webkit/WebView;Landroid/webkit/WebResourceRequest;)Z\n\n    move-result v0\n\n    if-eqz v0, '+dest+'\n'))
    def ssl(x):
        # Existing cancel() executes before any classified outcome or diagnostic.
        need(x.index('SslErrorHandler;->cancel()V')<x.index('isDocument263('),'TLS refusal not first')
        a='    invoke-static {p1, v0}, Le/e/a/MyPageWebPolicy299;->isDocument263(Landroid/webkit/WebView;Ljava/lang/String;)Z\n\n    move-result v6'
        b='    invoke-static {p1, p3}, '+TLS+'->cert(Landroid/webkit/WebView;Landroid/net/http/SslError;)I\n\n    move-result v6\n\n    const/4 v2, 0x4\n\n    if-ne v6, v2, :tls265_active\n\n    return-void\n\n    :tls265_active\n    invoke-static {v6}, '+TLS+'->fatal(I)Z\n\n    move-result v6'
        return replace(x,a,b)
    return method(s,'onReceivedSslError(Landroid/webkit/WebView;Landroid/webkit/SslErrorHandler;Landroid/net/http/SslError;)V',ssl)

def site(s):
    s=method(s,'onBackPressed()V',lambda x:before(x,'    invoke-virtual {v0}, Landroid/webkit/WebView;->goBack()V','    invoke-virtual {v4}, Ljava/net/URI;->toString()Ljava/lang/String;\n\n    move-result-object v3\n\n    invoke-static {v0, v3}, '+TLS+'->expect(Landroid/webkit/WebView;Ljava/lang/String;)V\n\n    invoke-static {v0}, '+TLS+'->awaiting(Landroid/webkit/WebView;)Z\n\n    move-result v3\n\n    if-eqz v3, :tls265_back_ready\n\n    invoke-virtual {p0, v0}, Le/e/a/MyPageSite299;->beginDocument(Landroid/webkit/WebView;)V\n\n    :tls265_back_ready\n'))
    s=method(s,'dispose(Z)V',lambda x:after(x,'    :cond_1c','    invoke-static {v1}, '+TLS+'->close(Landroid/webkit/WebView;)V\n'))
    s=method(s,'recordProbe(Landroid/webkit/WebView;Ljava/net/URI;ZLjava/lang/String;II)V',lambda x:before(x,'    iget-object v0, p0, Le/e/a/MyPageSite299;->probe:Le/e/a/MyPageWebProbe302;','    invoke-static {p1, p3, p5, p6}, '+TLS+'->note(Landroid/webkit/WebView;ZII)V\n'))
    s=method(s,'pageFinished(Landroid/webkit/WebView;Ljava/lang/String;)V',lambda x:after(x,'    :cond_27','    invoke-static {p1, p2}, '+TLS+'->candidate(Landroid/webkit/WebView;Ljava/lang/String;)Z\n\n    move-result v0\n\n    if-eqz v0, :cond_4d\n'))
    s=method(s,'rendered(Landroid/webkit/WebView;Ljava/lang/String;J)V',lambda x:before(x,'    invoke-direct {p0}, Le/e/a/MyPageSite299;->cancelDeadline()V','    invoke-static {p1, p2}, '+TLS+'->commit(Landroid/webkit/WebView;Ljava/lang/String;)Z\n\n    move-result v0\n\n    if-eqz v0, :cond_45\n'))
    def diagnostic(x):
        x=replace(x,'    new-instance v3, Landroid/app/AlertDialog$Builder;\n\n    invoke-direct {v3, p0}, Landroid/app/AlertDialog$Builder;-><init>(Landroid/content/Context;)V','    invoke-static {p0}, Le/e/a/UiDialogs;->builder(Landroid/content/Context;)Landroid/app/AlertDialog$Builder;\n\n    move-result-object v3')
        # Short buttons; existing command IDs/callback are unchanged.
        x=replace(x,'"Retry with diagnostics"','"Retry + diag"');x=replace(x,'"End diagnostics"','"End diag"')
        for a,b in [('\\u8a3a\\u65ad\\u3057\\u3066\\u518d\\u8aad\\u307f\\u8fbc\\u307f','\\u8a3a\\u65ad\\u518d\\u8aad\\u8fbc'),('\\u8a3a\\u65ad\\u3092\\u7d42\\u4e86','\\u8a3a\\u65ad\\u7d42\\u4e86')]:x=replace(x,a,b)
        a='    invoke-virtual {v3}, Landroid/app/AlertDialog$Builder;->show()Landroid/app/AlertDialog;'
        b='''    iget-object v5, p0, Le/e/a/MyPageSite299;->web:Landroid/webkit/WebView;

    iget-object v6, p0, Le/e/a/MyPageSite299;->probe:Le/e/a/MyPageWebProbe302;

    const/4 v4, 0x0

    if-eqz v6, :tls265_normal_report

    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    move-result-wide v7

    invoke-virtual {v6, v7, v8}, Le/e/a/MyPageWebProbe302;->accepts(J)Z

    move-result v4

    :tls265_normal_report
    invoke-static {v5, v4}, Le/e/a/WebTls265;->details(Landroid/webkit/WebView;Z)Ljava/lang/String;

    move-result-object v4

    invoke-virtual {v1, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v4

    invoke-static {p0, v3, v4}, Le/e/a/WebTls265;->showDiagnostic(Landroid/app/Activity;Landroid/app/AlertDialog$Builder;Ljava/lang/String;)V'''
        return replace(x,a,b)
    return method(s,'onLongClick(Landroid/view/View;)Z',diagnostic)

def policy(s):
    return method(s,'trackDocument263(Landroid/webkit/WebView;Ljava/lang/String;)V',lambda x:after(x,'    invoke-virtual {p0, v0, p1}, Landroid/webkit/WebView;->setTag(ILjava/lang/Object;)V','    invoke-static {p0, p1}, '+TLS+'->expect(Landroid/webkit/WebView;Ljava/lang/String;)V\n'))

def apply(root):
    transforms=(site,guard,policy)
    for owner,fn in zip(OWNED,transforms):
        p=Path(root)/(owner+'.smali');raw=p.read_bytes();need(hashlib.sha256(raw).hexdigest()==BASE[owner],'wrong effective WebView owner '+owner);s=raw.decode();out=fn(s);need(out!=s,'no WebView change '+owner);p.write_text(out)

if __name__=='__main__':
    import sys
    apply(Path(sys.argv[1]))
