.class public final Lhaodh/EditingGate;
.super Ljava/lang/Object;

.method public static allow(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Z
    .locals 2
    if-eqz p0, :denied
    const-string v1, "197de470c37763badfff4eac96dd2e1b"
    invoke-virtual {v1, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v1
    if-nez v1, :check_languages
    const-string v1, "6910cba463b7d84ec5281da0045facb2"
    invoke-virtual {v1, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v1
    if-eqz v1, :denied
    :check_languages
    invoke-static {p1}, Lhaodh/EditingGate;->isVietnamese(Ljava/lang/String;)Z
    move-result v1
    if-eqz v1, :denied
    invoke-static {p2}, Lhaodh/EditingGate;->isVietnamese(Ljava/lang/String;)Z
    move-result v0
    return v0
    :denied
    const/4 v0, 0x0
    return v0
.end method

.method public static isVietnamese(Ljava/lang/String;)Z
    .locals 1
    if-eqz p0, :not_vietnamese
    const-string v0, "(?i)vi(?:[-_][a-z0-9]+)*"
    invoke-virtual {p0, v0}, Ljava/lang/String;->matches(Ljava/lang/String;)Z
    move-result v0
    return v0
    :not_vietnamese
    const/4 v0, 0x0
    return v0
.end method
