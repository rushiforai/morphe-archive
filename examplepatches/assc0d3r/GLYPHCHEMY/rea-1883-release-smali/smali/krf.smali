.class public final Lkrf;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lktd;


# virtual methods
.method public final a(Landroid/content/Context;Lktt;)Lkth;
    .locals 0

    .line 1
    iget-object p0, p2, Lktt;->a:Ljava/io/InputStream;

    .line 2
    .line 3
    new-instance p0, Lkrg;

    .line 4
    .line 5
    invoke-direct {p0, p1}, Lkrg;-><init>(Landroid/content/Context;)V

    .line 6
    .line 7
    .line 8
    return-object p0
.end method

.method public final synthetic b(Landroid/content/Context;Lktt;Lsmi;)Lkth;
    .locals 0

    .line 1
    invoke-interface {p0, p1, p2}, Lktd;->a(Landroid/content/Context;Lktt;)Lkth;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final c(Landroid/content/Context;Lktt;)Z
    .locals 0

    .line 1
    invoke-static {p1}, Lpjw;->b(Landroid/content/Context;)Z

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    return p0
.end method
