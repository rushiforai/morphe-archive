.class public Lwla;
.super Lwkt;
.source "PG"


# direct methods
.method public constructor <init>(Ljava/lang/Integer;Lwmj;Lwkn;)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2, p3}, Lwkt;-><init>(Ljava/lang/Integer;Lwmj;Lwkn;)V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method private final k(Lwjn;)Lwjn;
    .locals 2

    .line 1
    new-instance v0, Lwks;

    .line 2
    .line 3
    const/4 v1, 0x6

    .line 4
    invoke-direct {v0, p0, v1}, Lwks;-><init>(Ljava/lang/Object;I)V

    .line 5
    .line 6
    .line 7
    invoke-static {p1, v0}, Lswn;->t(Lwjn;Lacxs;)Lwjn;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    return-object p0
.end method


# virtual methods
.method public a()Lwjn;
    .locals 1

    .line 1
    invoke-super {p0}, Lwkt;->a()Lwjn;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-direct {p0, v0}, Lwla;->k(Lwjn;)Lwjn;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    return-object p0
.end method

.method public final b()Lwjn;
    .locals 2

    .line 1
    invoke-super {p0}, Lwkt;->b()Lwjn;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-direct {p0, v0}, Lwla;->k(Lwjn;)Lwjn;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    new-instance v0, Lwkz;

    .line 10
    .line 11
    const/4 v1, 0x1

    .line 12
    invoke-direct {v0, v1}, Lwkz;-><init>(I)V

    .line 13
    .line 14
    .line 15
    invoke-static {p0, v0}, Lswn;->t(Lwjn;Lacxs;)Lwjn;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    return-object p0
.end method

.method public final c()Lwjn;
    .locals 2

    .line 1
    invoke-super {p0}, Lwkt;->c()Lwjn;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    new-instance v0, Lwkz;

    .line 6
    .line 7
    const/16 v1, 0x9

    .line 8
    .line 9
    invoke-direct {v0, v1}, Lwkz;-><init>(I)V

    .line 10
    .line 11
    .line 12
    invoke-static {p0, v0}, Lswn;->t(Lwjn;Lacxs;)Lwjn;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    return-object p0
.end method

.method public final f()Lylb;
    .locals 5

    .line 1
    invoke-super {p0}, Lwkt;->f()Lylb;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    iget-object v1, v0, Lylb;->b:Ljava/lang/Object;

    .line 6
    .line 7
    sget-object v2, Lwjm;->b:Lwjm;

    .line 8
    .line 9
    new-instance v3, Lwks;

    .line 10
    .line 11
    const/4 v4, 0x5

    .line 12
    invoke-direct {v3, p0, v4}, Lwks;-><init>(Ljava/lang/Object;I)V

    .line 13
    .line 14
    .line 15
    invoke-static {v3}, Lswn;->G(Lacxs;)Lwkh;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    invoke-interface {v1, v2, p0}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 20
    .line 21
    .line 22
    return-object v0
.end method

.method public final g()Lwjn;
    .locals 2

    .line 1
    invoke-super {p0}, Lwkt;->g()Lwjn;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-direct {p0, v0}, Lwla;->k(Lwjn;)Lwjn;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    new-instance v0, Lwkz;

    .line 10
    .line 11
    const/4 v1, 0x3

    .line 12
    invoke-direct {v0, v1}, Lwkz;-><init>(I)V

    .line 13
    .line 14
    .line 15
    invoke-static {p0, v0}, Lswn;->t(Lwjn;Lacxs;)Lwjn;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    return-object p0
.end method

.method public final h()Lwjn;
    .locals 2

    .line 1
    invoke-super {p0}, Lwkt;->h()Lwjn;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-direct {p0, v0}, Lwla;->k(Lwjn;)Lwjn;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    new-instance v0, Lwkz;

    .line 10
    .line 11
    const/4 v1, 0x6

    .line 12
    invoke-direct {v0, v1}, Lwkz;-><init>(I)V

    .line 13
    .line 14
    .line 15
    invoke-static {p0, v0}, Lswn;->t(Lwjn;Lacxs;)Lwjn;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    return-object p0
.end method
