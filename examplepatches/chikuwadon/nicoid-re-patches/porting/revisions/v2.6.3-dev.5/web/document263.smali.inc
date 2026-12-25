
# These methods classify presentation ONLY; none authorizes navigation.
.method private static rawPath263(Ljava/net/URI;)Ljava/lang/String;
    .locals 1
    invoke-virtual {p0}, Ljava/net/URI;->getRawPath()Ljava/lang/String;
    move-result-object v0
    if-eqz v0, :root
    invoke-virtual {v0}, Ljava/lang/String;->isEmpty()Z
    move-result p0
    if-nez p0, :root
    return-object v0
    :root
    const-string v0, "/"
    return-object v0
.end method

.method static sameDocument263(Ljava/lang/String;Ljava/lang/String;)Z
    .locals 3
    invoke-static {p0}, Le/e/a/MyPageWebPolicy299;->strict(Ljava/lang/String;)Ljava/net/URI;
    move-result-object p0
    invoke-static {p1}, Le/e/a/MyPageWebPolicy299;->strict(Ljava/lang/String;)Ljava/net/URI;
    move-result-object p1
    const/4 v0, 0x0
    if-eqz p0, :end
    if-eqz p1, :end
    invoke-virtual {p0}, Ljava/net/URI;->getHost()Ljava/lang/String;
    move-result-object v1
    invoke-virtual {p1}, Ljava/net/URI;->getHost()Ljava/lang/String;
    move-result-object v2
    invoke-virtual {v1, v2}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z
    move-result v1
    if-eqz v1, :end
    invoke-static {p0}, Le/e/a/MyPageWebPolicy299;->rawPath263(Ljava/net/URI;)Ljava/lang/String;
    move-result-object v1
    invoke-static {p1}, Le/e/a/MyPageWebPolicy299;->rawPath263(Ljava/net/URI;)Ljava/lang/String;
    move-result-object v2
    invoke-virtual {v1, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v1
    if-eqz v1, :end
    invoke-virtual {p0}, Ljava/net/URI;->getRawQuery()Ljava/lang/String;
    move-result-object p0
    invoke-virtual {p1}, Ljava/net/URI;->getRawQuery()Ljava/lang/String;
    move-result-object p1
    if-eq p0, p1, :same
    if-eqz p0, :end
    invoke-virtual {p0, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v0
    return v0
    :same
    const/4 v0, 0x1
    :end
    return v0
.end method

.method static trackDocument263(Landroid/webkit/WebView;Ljava/lang/String;)V
    .locals 1
    const v0, 0x7e026347
    invoke-virtual {p0, v0, p1}, Landroid/webkit/WebView;->setTag(ILjava/lang/Object;)V
    return-void
.end method

.method static isDocument263(Landroid/webkit/WebView;Ljava/lang/String;)Z
    .locals 2
    const v0, 0x7e026347
    invoke-virtual {p0, v0}, Landroid/webkit/WebView;->getTag(I)Ljava/lang/Object;
    move-result-object v0
    instance-of v1, v0, Ljava/lang/String;
    if-eqz v1, :fallback
    check-cast v0, Ljava/lang/String;
    goto :test
    :fallback
    invoke-virtual {p0}, Landroid/webkit/WebView;->getUrl()Ljava/lang/String;
    move-result-object v0
    :test
    invoke-static {p1, v0}, Le/e/a/MyPageWebPolicy299;->sameDocument263(Ljava/lang/String;Ljava/lang/String;)Z
    move-result v1
    return v1
.end method
