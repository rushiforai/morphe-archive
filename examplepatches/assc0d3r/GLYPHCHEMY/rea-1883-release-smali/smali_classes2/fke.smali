.class public final Lfke;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lktd;


# virtual methods
.method public final a(Landroid/content/Context;Lktt;)Lkth;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return-object p0
.end method

.method public final b(Landroid/content/Context;Lktt;Lsmi;)Lkth;
    .locals 0

    .line 1
    invoke-virtual {p0, p1, p2}, Lfke;->c(Landroid/content/Context;Lktt;)Z

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    if-nez p0, :cond_0

    .line 6
    .line 7
    const/4 p0, 0x0

    .line 8
    goto :goto_0

    .line 9
    :cond_0
    new-instance p0, Lfkk;

    .line 10
    .line 11
    invoke-direct {p0, p1, p3}, Lfkk;-><init>(Landroid/content/Context;Lsmi;)V

    .line 12
    .line 13
    .line 14
    :goto_0
    return-object p0
.end method

.method public final c(Landroid/content/Context;Lktt;)Z
    .locals 4

    .line 1
    iget-boolean p0, p2, Lktt;->n:Z

    .line 2
    .line 3
    const/4 p1, 0x0

    .line 4
    if-eqz p0, :cond_0

    .line 5
    .line 6
    sget-object p0, Lndf;->M:Lomh;

    .line 7
    .line 8
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    check-cast p0, Ljava/lang/Long;

    .line 13
    .line 14
    invoke-virtual {p0}, Ljava/lang/Long;->longValue()J

    .line 15
    .line 16
    .line 17
    move-result-wide v0

    .line 18
    const/4 p0, 0x3

    .line 19
    invoke-static {p0}, La;->ap(I)I

    .line 20
    .line 21
    .line 22
    move-result p0

    .line 23
    int-to-long v2, p0

    .line 24
    cmp-long p0, v0, v2

    .line 25
    .line 26
    if-nez p0, :cond_0

    .line 27
    .line 28
    const/4 p1, 0x1

    .line 29
    :cond_0
    return p1
.end method
