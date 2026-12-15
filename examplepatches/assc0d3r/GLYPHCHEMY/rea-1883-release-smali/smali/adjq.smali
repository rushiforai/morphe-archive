.class public final Ladjq;
.super Ladjp;
.source "PG"


# direct methods
.method public synthetic constructor <init>(Ladhd;I)V
    .locals 2

    .line 1
    sget-object v0, Lacwd;->a:Lacwd;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-direct {p0, p1, v0, v1, p2}, Ladjp;-><init>(Ladhd;Lacwc;II)V

    .line 5
    .line 6
    .line 7
    return-void
.end method


# virtual methods
.method protected final c(Lacwc;II)Ladjo;
    .locals 1

    .line 1
    new-instance v0, Ladjq;

    .line 2
    .line 3
    iget-object p0, p0, Ladjq;->d:Ladhd;

    .line 4
    .line 5
    invoke-direct {v0, p0, p1, p2, p3}, Ladjp;-><init>(Ladhd;Lacwc;II)V

    .line 6
    .line 7
    .line 8
    return-object v0
.end method

.method public final f()Ladhd;
    .locals 0

    .line 1
    iget-object p0, p0, Ladjq;->d:Ladhd;

    .line 2
    .line 3
    return-object p0
.end method

.method public final g(Ladhe;Lacvx;)Ljava/lang/Object;
    .locals 0

    .line 1
    iget-object p0, p0, Ladjq;->d:Ladhd;

    .line 2
    .line 3
    invoke-interface {p0, p1, p2}, Ladhd;->jS(Ladhe;Lacvx;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    sget-object p1, Lacwf;->a:Lacwf;

    .line 8
    .line 9
    if-eq p0, p1, :cond_0

    .line 10
    .line 11
    sget-object p0, Lactx;->a:Lactx;

    .line 12
    .line 13
    :cond_0
    return-object p0
.end method
