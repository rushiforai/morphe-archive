.class public Lwkt;
.super Lwku;
.source "PG"


# instance fields
.field public final c:Lwkn;


# direct methods
.method public constructor <init>(Ljava/lang/Integer;Lwmj;Lwkn;)V
    .locals 1

    const-string v0, "animationDirection"

    invoke-static {p3, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 22
    invoke-direct {p0, p1, p2}, Lwku;-><init>(Ljava/lang/Integer;Lwmj;)V

    iput-object p3, p0, Lwkt;->c:Lwkn;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Integer;Lwmj;Lwkn;I)V
    .locals 3

    .line 1
    and-int/lit8 v0, p4, 0x4

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    sget-object p3, Lwkn;->a:Lwkn;

    .line 6
    .line 7
    :cond_0
    and-int/lit8 v0, p4, 0x2

    .line 8
    .line 9
    const/4 v1, 0x1

    .line 10
    and-int/2addr p4, v1

    .line 11
    const/4 v2, 0x0

    .line 12
    if-eqz v0, :cond_1

    .line 13
    .line 14
    move-object p2, v2

    .line 15
    :cond_1
    if-ne v1, p4, :cond_2

    .line 16
    .line 17
    move-object p1, v2

    .line 18
    :cond_2
    invoke-direct {p0, p1, p2, p3}, Lwkt;-><init>(Ljava/lang/Integer;Lwmj;Lwkn;)V

    .line 19
    .line 20
    .line 21
    return-void
.end method


# virtual methods
.method public a()Lwjn;
    .locals 2

    .line 1
    new-instance v0, Lwko;

    .line 2
    .line 3
    const/16 v1, 0xb

    .line 4
    .line 5
    invoke-direct {v0, p0, v1}, Lwko;-><init>(Ljava/lang/Object;I)V

    .line 6
    .line 7
    .line 8
    invoke-static {v0}, Lswn;->u(Lacxs;)Lwjn;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    return-object p0
.end method

.method public b()Lwjn;
    .locals 3

    .line 1
    invoke-virtual {p0}, Lwkt;->a()Lwjn;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    new-instance v1, Lwko;

    .line 6
    .line 7
    const/16 v2, 0xc

    .line 8
    .line 9
    invoke-direct {v1, p0, v2}, Lwko;-><init>(Ljava/lang/Object;I)V

    .line 10
    .line 11
    .line 12
    invoke-static {v0, v1}, Lswn;->t(Lwjn;Lacxs;)Lwjn;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    return-object p0
.end method

.method public c()Lwjn;
    .locals 2

    .line 1
    invoke-virtual {p0}, Lwkt;->a()Lwjn;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    new-instance v0, Lwkr;

    .line 6
    .line 7
    const/16 v1, 0x8

    .line 8
    .line 9
    invoke-direct {v0, v1}, Lwkr;-><init>(I)V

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

.method public d()Lwjn;
    .locals 2

    .line 1
    invoke-virtual {p0}, Lwkt;->a()Lwjn;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    new-instance v0, Lwkr;

    .line 6
    .line 7
    const/4 v1, 0x0

    .line 8
    invoke-direct {v0, v1}, Lwkr;-><init>(I)V

    .line 9
    .line 10
    .line 11
    invoke-static {p0, v0}, Lswn;->t(Lwjn;Lacxs;)Lwjn;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    return-object p0
.end method

.method public e()Lwjn;
    .locals 3

    .line 1
    const/4 v0, 0x5

    .line 2
    new-array v0, v0, [Lwjn;

    .line 3
    .line 4
    const/4 v1, 0x0

    .line 5
    invoke-virtual {p0}, Lwkt;->a()Lwjn;

    .line 6
    .line 7
    .line 8
    move-result-object v2

    .line 9
    aput-object v2, v0, v1

    .line 10
    .line 11
    const/4 v1, 0x1

    .line 12
    invoke-virtual {p0}, Lwkt;->b()Lwjn;

    .line 13
    .line 14
    .line 15
    move-result-object v2

    .line 16
    aput-object v2, v0, v1

    .line 17
    .line 18
    const/4 v1, 0x2

    .line 19
    invoke-virtual {p0}, Lwkt;->g()Lwjn;

    .line 20
    .line 21
    .line 22
    move-result-object v2

    .line 23
    aput-object v2, v0, v1

    .line 24
    .line 25
    const/4 v1, 0x3

    .line 26
    invoke-virtual {p0}, Lwkt;->h()Lwjn;

    .line 27
    .line 28
    .line 29
    move-result-object v2

    .line 30
    aput-object v2, v0, v1

    .line 31
    .line 32
    const/4 v1, 0x4

    .line 33
    invoke-virtual {p0}, Lwkt;->i()Lwjn;

    .line 34
    .line 35
    .line 36
    move-result-object p0

    .line 37
    aput-object p0, v0, v1

    .line 38
    .line 39
    invoke-static {v0}, Lzws;->al([Ljava/lang/Object;)Ljava/util/List;

    .line 40
    .line 41
    .line 42
    move-result-object p0

    .line 43
    invoke-static {p0}, Lswn;->F(Ljava/util/List;)Lwjn;

    .line 44
    .line 45
    .line 46
    move-result-object p0

    .line 47
    return-object p0
.end method

.method public f()Lylb;
    .locals 5

    .line 1
    new-instance v0, Lylb;

    .line 2
    .line 3
    invoke-virtual {p0}, Lwkt;->e()Lwjn;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    invoke-direct {v0, v1}, Lylb;-><init>(Lwjn;)V

    .line 8
    .line 9
    .line 10
    iget-object v1, v0, Lylb;->b:Ljava/lang/Object;

    .line 11
    .line 12
    sget-object v2, Lwjm;->a:Lwjm;

    .line 13
    .line 14
    new-instance v3, Lwko;

    .line 15
    .line 16
    const/16 v4, 0xd

    .line 17
    .line 18
    invoke-direct {v3, p0, v4}, Lwko;-><init>(Ljava/lang/Object;I)V

    .line 19
    .line 20
    .line 21
    invoke-static {v3}, Lswn;->G(Lacxs;)Lwkh;

    .line 22
    .line 23
    .line 24
    move-result-object v3

    .line 25
    invoke-interface {v1, v2, v3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 26
    .line 27
    .line 28
    sget-object v2, Lwjm;->b:Lwjm;

    .line 29
    .line 30
    new-instance v3, Lwko;

    .line 31
    .line 32
    const/16 v4, 0xe

    .line 33
    .line 34
    invoke-direct {v3, p0, v4}, Lwko;-><init>(Ljava/lang/Object;I)V

    .line 35
    .line 36
    .line 37
    invoke-static {v3}, Lswn;->G(Lacxs;)Lwkh;

    .line 38
    .line 39
    .line 40
    move-result-object v3

    .line 41
    invoke-interface {v1, v2, v3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 42
    .line 43
    .line 44
    sget-object v2, Lwjm;->c:Lwjm;

    .line 45
    .line 46
    new-instance v3, Lwko;

    .line 47
    .line 48
    const/16 v4, 0xf

    .line 49
    .line 50
    invoke-direct {v3, p0, v4}, Lwko;-><init>(Ljava/lang/Object;I)V

    .line 51
    .line 52
    .line 53
    invoke-static {v3}, Lswn;->G(Lacxs;)Lwkh;

    .line 54
    .line 55
    .line 56
    move-result-object v3

    .line 57
    invoke-interface {v1, v2, v3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 58
    .line 59
    .line 60
    sget-object v2, Lwjm;->d:Lwjm;

    .line 61
    .line 62
    new-instance v3, Lwko;

    .line 63
    .line 64
    const/16 v4, 0x11

    .line 65
    .line 66
    invoke-direct {v3, p0, v4}, Lwko;-><init>(Ljava/lang/Object;I)V

    .line 67
    .line 68
    .line 69
    invoke-static {v3}, Lswn;->G(Lacxs;)Lwkh;

    .line 70
    .line 71
    .line 72
    move-result-object p0

    .line 73
    invoke-interface {v1, v2, p0}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 74
    .line 75
    .line 76
    return-object v0
.end method

.method public g()Lwjn;
    .locals 3

    .line 1
    invoke-virtual {p0}, Lwkt;->a()Lwjn;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    new-instance v1, Lwko;

    .line 6
    .line 7
    const/16 v2, 0x13

    .line 8
    .line 9
    invoke-direct {v1, p0, v2}, Lwko;-><init>(Ljava/lang/Object;I)V

    .line 10
    .line 11
    .line 12
    invoke-static {v0, v1}, Lswn;->t(Lwjn;Lacxs;)Lwjn;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    return-object p0
.end method

.method public h()Lwjn;
    .locals 3

    .line 1
    invoke-virtual {p0}, Lwkt;->a()Lwjn;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    new-instance v1, Lwks;

    .line 6
    .line 7
    const/4 v2, 0x4

    .line 8
    invoke-direct {v1, p0, v2}, Lwks;-><init>(Ljava/lang/Object;I)V

    .line 9
    .line 10
    .line 11
    invoke-static {v0, v1}, Lswn;->t(Lwjn;Lacxs;)Lwjn;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    return-object p0
.end method

.method public final i()Lwjn;
    .locals 2

    .line 1
    invoke-virtual {p0}, Lwkt;->c()Lwjn;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    new-instance v0, Lwkr;

    .line 6
    .line 7
    const/4 v1, 0x3

    .line 8
    invoke-direct {v0, v1}, Lwkr;-><init>(I)V

    .line 9
    .line 10
    .line 11
    invoke-static {p0, v0}, Lswn;->t(Lwjn;Lacxs;)Lwjn;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    return-object p0
.end method
