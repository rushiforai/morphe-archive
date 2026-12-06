.class public LX/Templates;
.super Ljava/lang/Object;

.method public static serviceTrust(Landroid/content/Context;Ljava/lang/String;)Z
    .locals 3
    if-eqz p0, :missing
    if-eqz p1, :missing
    const-string v0, "com.facebook.services"
    invoke-virtual {v0, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v0
    if-nez v0, :lookup
    const-string v0, "com.facebook.services.dev"
    invoke-virtual {v0, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v0
    if-eqz v0, :missing
    :lookup
    :try_start
    invoke-virtual {p0}, Landroid/content/Context;->getPackageManager()Landroid/content/pm/PackageManager;
    move-result-object v0
    if-eqz v0, :missing
    const/4 v1, 0x0
    invoke-virtual {v0, p1, v1}, Landroid/content/pm/PackageManager;->getApplicationInfo(Ljava/lang/String;I)Landroid/content/pm/ApplicationInfo;
    move-result-object v2
    if-eqz v2, :missing
    iget-boolean v0, v2, Landroid/content/pm/ApplicationInfo;->enabled:Z
    :try_end
    return v0
    .catch Landroid/content/pm/PackageManager$NameNotFoundException; {:try_start .. :try_end} :failed
    .catch Ljava/lang/RuntimeException; {:try_start .. :try_end} :failed
    :failed
    move-exception v0
    :missing
    const/4 v0, 0x0
    return v0
.end method

.method public final providerTrust(Landroid/content/Context;Landroid/net/Uri;)Landroid/content/ContentProviderClient;
    .locals 2
    if-eqz p1, :missing
    if-eqz p2, :missing
    invoke-virtual {p2}, Landroid/net/Uri;->getAuthority()Ljava/lang/String;
    move-result-object v0
    if-eqz v0, :missing
    :try_start
    invoke-virtual {p1}, Landroid/content/Context;->getContentResolver()Landroid/content/ContentResolver;
    move-result-object v1
    invoke-virtual {v1, v0}, Landroid/content/ContentResolver;->acquireUnstableContentProviderClient(Ljava/lang/String;)Landroid/content/ContentProviderClient;
    move-result-object v0
    :try_end
    return-object v0
    .catch Ljava/lang/SecurityException; {:try_start .. :try_end} :rejected
    :rejected
    move-exception v0
    :missing
    const/4 v0, 0x0
    return-object v0
.end method
