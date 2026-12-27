"""Narrow, pinned MyPage WebView compatibility and local diagnostics delta."""
from pathlib import Path
import sys,re

TYPES=("MyPageSite299","MyPageSite299$Install","MyPageSite299$Guard","MyPageWebPolicy299","MyPageWebTrace300","MyPageWebProbe302")
def require(x,msg):
    if not x:raise ValueError(msg)
def once(s,a,b):
    require(s.count(a)==1,"unexpected anchor: "+a[:110]);return s.replace(a,b)
def method(s,name,x):
    m=re.search(r"(?ms)^\.method[^\n]* "+re.escape(name)+r"\([^\n]*\n.*?^\.end method",s)
    require(m is not None,"missing method "+name)
    return s[:m.start()]+x(m[0])+s[m.end():]
def literal(s):
    # smali format is ASCII in original files.
    import json
    return json.dumps(s,ensure_ascii=True)
def apply(root):
    root=Path(root)
    paths={n:root/(n+".smali") for n in TYPES}
    old={n:p.read_text() for n,p in paths.items()}
    news=dict(old)
    # Same document identity, not same literal URL. This retains the already guarded
    # scheme, host, path/query, session and traversal boundaries. No request is retried.
    for name in ("pageFinished","rendered"):
        news["MyPageSite299"]=method(news["MyPageSite299"],name,lambda s:once(s,
          "invoke-virtual {p2, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z",
          "invoke-static {p2, v0}, Le/e/a/MyPageWebPolicy299;->sameDocument263(Ljava/lang/String;Ljava/lang/String;)Z"))

    # The first load should not race WebView's asynchronous page-start callback.
    # Apply the exact existing campaign cookie decision to the verified URL before
    # requesting it. No broadening of scope or copying of any new cookie.
    a="    invoke-static {v1, v3}, Le/e/a/MyPageWebPolicy299;->trackDocument263(Landroid/webkit/WebView;Ljava/lang/String;)V"
    added="""    iget-object v4, p0, Le/e/a/MyPageSite299$Install;->owner:Le/e/a/MyPageSite299;

    invoke-static {v4}, Le/e/a/MyPageSite299;->access$5(Le/e/a/MyPageSite299;)Ljava/net/URI;

    move-result-object v4

    invoke-static {v4, v3}, Le/e/a/MyPageBrowse266;->campaignCookies(Ljava/net/URI;Ljava/lang/String;)Z

    move-result v4

    iget-object v5, p0, Le/e/a/MyPageSite299$Install;->manager:Landroid/webkit/CookieManager;

    invoke-virtual {v5, v1, v4}, Landroid/webkit/CookieManager;->setAcceptThirdPartyCookies(Landroid/webkit/WebView;Z)V

"""
    news["MyPageSite299$Install"]=method(news["MyPageSite299$Install"],"step",lambda s:once(s,a,added+a))

    # Main TLS status only: no URL, certificate content, headers, cookies or IDs.
    s=once(news["MyPageWebTrace300"],".field private status:I",".field private status:I\n\n.field private tlsReason264:I")
    s += """
.method tlsReason264(I)V
    .registers 2

    iput p1, p0, Le/e/a/MyPageWebTrace300;->tlsReason264:I

    return-void
.end method

.method tlsReason264()I
    .registers 2

    iget v0, p0, Le/e/a/MyPageWebTrace300;->tlsReason264:I

    return v0
.end method
"""
    news["MyPageWebTrace300"]=s
    s=news["MyPageSite299$Guard"]
    def ssl(m):
        a="    const/4 v9, 0x0\n"
        insert="""    const/4 v9, 0x0

    if-eqz p3, :tls_code_ready264

    invoke-virtual {p3}, Landroid/net/http/SslError;->getPrimaryError()I

    move-result v9

    if-ltz v9, :tls_unknown264

    const/4 v2, 0x5

    if-gt v9, v2, :tls_unknown264

    add-int/lit8 v9, v9, 0x1

    goto :tls_code_ready264

    :tls_unknown264
    const/4 v9, 0x0

    :tls_code_ready264
"""
        m=once(m,a,insert)
        a="    :cond_37\n"
        # Only error URL previously classified as the current document sets main TLS reason.
        i=m.index(a)
        tail=m[i:];anchor="    iget-object p1, p0, Le/e/a/MyPageSite299$Guard;->trace:Le/e/a/MyPageWebTrace300;\n"
        require(tail.count(anchor)==1,"main TLS trace anchor")
        tail=once(tail,anchor,anchor+"\n    invoke-virtual {p1, v9}, Le/e/a/MyPageWebTrace300;->tlsReason264(I)V\n")
        return m[:i]+tail
    s=method(s,"onReceivedSslError",ssl)
    def handshake(m):
        a="    const/4 v0, 0x7\n"
        ins="""    const/16 v0, -0xb

    invoke-virtual {p1, v0}, Le/e/a/MyPageWebTrace300;->tlsReason264(I)V

"""
        return once(m,a,ins+a)
    s=method(s,"onReceivedError",handshake)
    messages=[
      ("Unable to verify the secure connection","Unable to verify the secure connection. Check device date/time and WebView updates. Long-press the status for details."),
      ("安全な接続を確認できませんでした","安全な接続を確認できませんでした。端末の日時とWebViewの更新を確認してください。状態を長押しすると詳細を表示します。"),
      ("無法確認安全連線","無法確認安全連線。請檢查裝置時間及 WebView 更新。長按狀態可查看詳細資訊。")]
    for a,b in messages:
        require(s.count(literal(a))==2,"TLS message anchor "+a)
        s=s.replace(literal(a),literal(b))
    news["MyPageSite299$Guard"]=s

    # Opt-in, bounded TLS error reason (Android public SslError codes 0..5
    # encoded as 1..6, with 0 unknown). Existing privacy-preserving host template,
    # no request/URL changes.
    def event(m):
        a="    :cond_13c\n"
        insert="""    const/4 v3, 0x4

    if-ne v0, v3, :cond_13c

    if-lez v2, :cond_13c

    const/4 v3, 0x6

    if-gt v2, v3, :cond_13c

    move v4, v2

"""
        # All earlier branches go directly to cond_13c. TLS falls through here.
        return once(m,a,insert+a).replace("    if-ne v0, v3, :cond_13c", "    if-ne v0, v3, :tls_detail264",1).replace(insert,"    :tls_detail264\n"+insert)
    news["MyPageWebProbe302"]=method(news["MyPageWebProbe302"],"event",event)
    def report(m):
        return once(m,'    const-string v6, "TLS"\n',
          '    invoke-static {v9}, Le/e/a/MyPageWebPolicy299;->tlsStatus264(I)Ljava/lang/String;\n\n    move-result-object v6\n')
    news["MyPageWebProbe302"]=method(news["MyPageWebProbe302"],"report",report)

    # Show local provider + OS API and main TLS category on existing status dialog.
    # Keep the existing diagnostic opt-in, redaction, branch labels, retries and UI.
    def dialog(m):
        a="    :goto_f9\n"
        ins="""    const-string v2, "\\n"

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-static {}, Le/e/a/MyPageWebPolicy299;->providerStatus264()Ljava/lang/String;

    move-result-object v2

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v0}, Le/e/a/MyPageWebTrace300;->phase()I

    move-result v2

    const/4 v3, 0x7

    if-ne v2, v3, :status_ready264

    const-string v2, "\\n"

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v0}, Le/e/a/MyPageWebTrace300;->tlsReason264()I

    move-result v2

    invoke-static {v2}, Le/e/a/MyPageWebPolicy299;->tlsStatus264(I)Ljava/lang/String;

    move-result-object v2

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    :status_ready264
"""
        return once(m,a,a+ins)
    news["MyPageSite299"]=method(news["MyPageSite299"],"onLongClick",dialog)

    news["MyPageWebPolicy299"]+="""
.method static tlsStatus264(I)Ljava/lang/String;
    .registers 2

    const/16 v0, -0xb

    if-ne p0, v0, :tls_certificate264

    const-string v0, "TLS: ERROR_FAILED_SSL_HANDSHAKE (-11)"

    return-object v0

    :tls_certificate264
    packed-switch p0, :tls_table264

    const-string v0, "TLS: unknown certificate error"

    return-object v0

    :tls_0
    const-string v0, "TLS: SSL_NOTYETVALID (0)"
    return-object v0

    :tls_1
    const-string v0, "TLS: SSL_EXPIRED (1)"
    return-object v0

    :tls_2
    const-string v0, "TLS: SSL_IDMISMATCH (2)"
    return-object v0

    :tls_3
    const-string v0, "TLS: SSL_UNTRUSTED (3)"
    return-object v0

    :tls_4
    const-string v0, "TLS: SSL_DATE_INVALID (4)"
    return-object v0

    :tls_5
    const-string v0, "TLS: SSL_INVALID (5)"
    return-object v0

    :tls_table264
    .packed-switch 0x1
        :tls_0
        :tls_1
        :tls_2
        :tls_3
        :tls_4
        :tls_5
    .end packed-switch
.end method

.method static providerStatus264()Ljava/lang/String;
    .registers 5

    new-instance v0, Ljava/lang/StringBuilder;

    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    const-string v1, "Android API "

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    sget v2, Landroid/os/Build$VERSION;->SDK_INT:I

    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    const-string v1, " / WebView "

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    const-string v1, "unknown"

    const/16 v3, 0x1a

    if-lt v2, v3, :provider_ready264

    :try_start_provider
    invoke-static {}, Landroid/webkit/WebView;->getCurrentWebViewPackage()Landroid/content/pm/PackageInfo;

    move-result-object v2

    if-eqz v2, :provider_ready264

    iget-object v2, v2, Landroid/content/pm/PackageInfo;->versionName:Ljava/lang/String;

    if-eqz v2, :provider_ready264

    invoke-virtual {v2}, Ljava/lang/String;->length()I

    move-result v3

    const/16 v4, 0x40

    if-gt v3, v4, :provider_ready264

    const-string v3, "[0-9]+(?:[.][0-9]+){0,7}"

    invoke-virtual {v2, v3}, Ljava/lang/String;->matches(Ljava/lang/String;)Z

    move-result v3

    if-eqz v3, :provider_ready264

    move-object v1, v2
    :try_end_provider
    .catch Ljava/lang/RuntimeException; {:try_start_provider .. :try_end_provider} :provider_error264
    .catch Ljava/lang/LinkageError; {:try_start_provider .. :try_end_provider} :provider_error264

    goto :provider_ready264

    :provider_error264
    move-exception v2

    :provider_ready264
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    return-object v0
.end method
"""
    for n,p in paths.items():
        require(news[n]!=old[n],"unchanged scope "+n)
        p.write_text(news[n])

if __name__=="__main__":apply(sys.argv[1])
