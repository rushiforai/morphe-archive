.class final Luc;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxw;


# instance fields
.field private final synthetic $cid:I

.field a:I

.field synthetic b:Ljava/lang/Object;

.field final synthetic c:Luj;

.field final synthetic d:I


# direct methods
.method public constructor <init>(Luj;ILacvx;I)V
    .locals 0

    .line 1
    iput p4, p0, Luc;->$cid:I

    .line 2
    .line 3
    iput-object p1, p0, Luc;->c:Luj;

    .line 4
    .line 5
    iput p2, p0, Luc;->d:I

    .line 6
    .line 7
    const/4 p1, 0x2

    .line 8
    invoke-direct {p0, p1, p3}, Lacws;-><init>(ILacvx;)V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public constructor <init>(Luj;ILacvx;I[B)V
    .locals 0

    .line 12
    iput p4, p0, Luc;->$cid:I

    iput-object p1, p0, Luc;->c:Luj;

    iput p2, p0, Luc;->d:I

    const/4 p1, 0x2

    invoke-direct {p0, p1, p3}, Lacws;-><init>(ILacvx;)V

    return-void
.end method


# virtual methods
.method public final synthetic a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 1

    .line 1
    iget v0, p0, Luc;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    check-cast p1, Lahe;

    .line 6
    .line 7
    check-cast p2, Lacvx;

    .line 8
    .line 9
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    sget-object p1, Lactx;->a:Lactx;

    .line 14
    .line 15
    check-cast p0, Luc;

    .line 16
    .line 17
    invoke-virtual {p0, p1}, Luc;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    goto :goto_0

    .line 22
    :cond_0
    check-cast p1, Lahe;

    .line 23
    .line 24
    check-cast p2, Lacvx;

    .line 25
    .line 26
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    sget-object p1, Lactx;->a:Lactx;

    .line 31
    .line 32
    check-cast p0, Luc;

    .line 33
    .line 34
    invoke-virtual {p0, p1}, Luc;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 35
    .line 36
    .line 37
    move-result-object p0

    .line 38
    :goto_0
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 11

    .line 1
    iget v0, p0, Luc;->$cid:I

    .line 2
    .line 3
    iget-object v1, p0, Luc;->b:Ljava/lang/Object;

    .line 4
    .line 5
    const/4 v2, 0x1

    .line 6
    const/4 v3, 0x0

    .line 7
    if-eqz v0, :cond_2

    .line 8
    .line 9
    check-cast v1, Lahe;

    .line 10
    .line 11
    sget-object v0, Lacwf;->a:Lacwf;

    .line 12
    .line 13
    iget v4, p0, Luc;->a:I

    .line 14
    .line 15
    const/4 v5, 0x3

    .line 16
    const-string v6, "CXCP"

    .line 17
    .line 18
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 19
    .line 20
    .line 21
    if-nez v4, :cond_0

    .line 22
    .line 23
    invoke-static {v6, v5}, Lamq;->f(Ljava/lang/String;I)Z

    .line 24
    .line 25
    .line 26
    iget p1, p0, Luc;->d:I

    .line 27
    .line 28
    sget-wide v7, Luk;->d:J

    .line 29
    .line 30
    sget-object v4, Ljava/util/concurrent/TimeUnit;->NANOSECONDS:Ljava/util/concurrent/TimeUnit;

    .line 31
    .line 32
    const-wide/32 v9, 0xf4240

    .line 33
    .line 34
    .line 35
    div-long/2addr v7, v9

    .line 36
    const-wide/16 v9, 0x1f4

    .line 37
    .line 38
    add-long/2addr v7, v9

    .line 39
    new-instance v4, Lus;

    .line 40
    .line 41
    invoke-direct {v4, v3, p1, v1, v2}, Lus;-><init>(Lacvx;ILahe;I)V

    .line 42
    .line 43
    .line 44
    iput-object v3, p0, Luc;->b:Ljava/lang/Object;

    .line 45
    .line 46
    iput v2, p0, Luc;->a:I

    .line 47
    .line 48
    invoke-static {v7, v8, v4, p0}, Lzyx;->g(JLacxw;Lacvx;)Ljava/lang/Object;

    .line 49
    .line 50
    .line 51
    move-result-object p1

    .line 52
    if-eq p1, v0, :cond_4

    .line 53
    .line 54
    :cond_0
    check-cast p1, Labj;

    .line 55
    .line 56
    invoke-static {v6, v5}, Lamq;->f(Ljava/lang/String;I)Z

    .line 57
    .line 58
    .line 59
    move-result p0

    .line 60
    if-eqz p0, :cond_1

    .line 61
    .line 62
    invoke-static {p1}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 63
    .line 64
    .line 65
    :cond_1
    sget-object v0, Lactx;->a:Lactx;

    .line 66
    .line 67
    goto :goto_0

    .line 68
    :cond_2
    check-cast v1, Lahe;

    .line 69
    .line 70
    sget-object v0, Lacwf;->a:Lacwf;

    .line 71
    .line 72
    iget v4, p0, Luc;->a:I

    .line 73
    .line 74
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 75
    .line 76
    .line 77
    if-nez v4, :cond_3

    .line 78
    .line 79
    iget-object p1, p0, Luc;->c:Luj;

    .line 80
    .line 81
    iget v4, p0, Luc;->d:I

    .line 82
    .line 83
    iput-object v3, p0, Luc;->b:Ljava/lang/Object;

    .line 84
    .line 85
    iput v2, p0, Luc;->a:I

    .line 86
    .line 87
    invoke-virtual {p1, v4, v1, p0}, Luj;->o(ILahe;Lacvx;)Ljava/lang/Object;

    .line 88
    .line 89
    .line 90
    move-result-object p0

    .line 91
    if-eq p0, v0, :cond_4

    .line 92
    .line 93
    :cond_3
    sget-object v0, Lactx;->a:Lactx;

    .line 94
    .line 95
    :cond_4
    :goto_0
    return-object v0
.end method

.method public final c(Ljava/lang/Object;Lacvx;)Lacvx;
    .locals 6

    .line 1
    iget v0, p0, Luc;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    new-instance v0, Luc;

    .line 6
    .line 7
    iget-object v1, p0, Luc;->c:Luj;

    .line 8
    .line 9
    iget v2, p0, Luc;->d:I

    .line 10
    .line 11
    const/4 v4, 0x1

    .line 12
    const/4 v5, 0x0

    .line 13
    move-object v3, p2

    .line 14
    invoke-direct/range {v0 .. v5}, Luc;-><init>(Luj;ILacvx;I[B)V

    .line 15
    .line 16
    .line 17
    iput-object p1, v0, Luc;->b:Ljava/lang/Object;

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    move-object v3, p2

    .line 21
    new-instance v0, Luc;

    .line 22
    .line 23
    iget-object p2, p0, Luc;->c:Luj;

    .line 24
    .line 25
    iget p0, p0, Luc;->d:I

    .line 26
    .line 27
    const/4 v1, 0x0

    .line 28
    invoke-direct {v0, p2, p0, v3, v1}, Luc;-><init>(Luj;ILacvx;I)V

    .line 29
    .line 30
    .line 31
    iput-object p1, v0, Luc;->b:Ljava/lang/Object;

    .line 32
    .line 33
    :goto_0
    return-object v0
.end method
