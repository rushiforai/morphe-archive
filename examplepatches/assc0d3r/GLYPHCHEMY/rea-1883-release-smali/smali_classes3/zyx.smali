.class public final Lzyx;
.super Ljava/lang/Object;
.source "PG"


# direct methods
.method public static a(Ljava/lang/String;I)I
    .locals 2

    .line 1
    :goto_0
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-ge p1, v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0, p1}, Ljava/lang/String;->charAt(I)C

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    const/16 v1, 0x2d

    .line 12
    .line 13
    if-eq v0, v1, :cond_0

    .line 14
    .line 15
    add-int/lit8 p1, p1, 0x1

    .line 16
    .line 17
    goto :goto_0

    .line 18
    :cond_0
    return p1
.end method

.method public static b(Laave;)I
    .locals 1

    .line 1
    iget v0, p0, Laave;->c:I

    .line 2
    .line 3
    iget p0, p0, Laave;->b:I

    .line 4
    .line 5
    sub-int/2addr v0, p0

    .line 6
    return v0
.end method

.method public static c(Ljava/lang/String;Laave;)Ljava/lang/String;
    .locals 2

    .line 1
    iget v0, p1, Laave;->a:I

    .line 2
    .line 3
    iget v1, p1, Laave;->b:I

    .line 4
    .line 5
    add-int/2addr v1, v0

    .line 6
    iget p1, p1, Laave;->c:I

    .line 7
    .line 8
    add-int/2addr v0, p1

    .line 9
    invoke-virtual {p0, v1, v0}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    return-object p0
.end method

.method public static final d(Ladgs;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 3

    .line 1
    invoke-interface {p0, p1}, Ladgs;->j(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    instance-of v1, v0, Ladgi;

    .line 6
    .line 7
    if-nez v1, :cond_0

    .line 8
    .line 9
    check-cast v0, Lactx;

    .line 10
    .line 11
    sget-object p0, Lactx;->a:Lactx;

    .line 12
    .line 13
    goto :goto_0

    .line 14
    :cond_0
    new-instance v0, Lncb;

    .line 15
    .line 16
    const/4 v1, 0x0

    .line 17
    const/4 v2, 0x4

    .line 18
    invoke-direct {v0, p0, p1, v1, v2}, Lncb;-><init>(Ladgs;Ljava/lang/Object;Lacvx;I)V

    .line 19
    .line 20
    .line 21
    invoke-static {v0}, Lacyz;->i(Lacxw;)Ljava/lang/Object;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    check-cast p0, Ladgj;

    .line 26
    .line 27
    iget-object p0, p0, Ladgj;->b:Ljava/lang/Object;

    .line 28
    .line 29
    :goto_0
    return-object p0
.end method

.method public static final e(JLacxw;Lacvx;)Ljava/lang/Object;
    .locals 2

    .line 1
    const-wide/16 v0, 0x0

    .line 2
    .line 3
    cmp-long v0, p0, v0

    .line 4
    .line 5
    if-lez v0, :cond_0

    .line 6
    .line 7
    new-instance v0, Ladff;

    .line 8
    .line 9
    invoke-direct {v0, p0, p1, p3}, Ladff;-><init>(JLacvx;)V

    .line 10
    .line 11
    .line 12
    invoke-static {v0, p2}, Lzyx;->i(Ladff;Lacxw;)Ljava/lang/Object;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    return-object p0

    .line 17
    :cond_0
    new-instance p0, Ladfe;

    .line 18
    .line 19
    const-string p1, "Timed out immediately"

    .line 20
    .line 21
    const/4 p2, 0x0

    .line 22
    invoke-direct {p0, p1, p2}, Ladfe;-><init>(Ljava/lang/String;Ladds;)V

    .line 23
    .line 24
    .line 25
    throw p0
.end method

.method public static final f(JLacxw;Lacvx;)Ljava/lang/Object;
    .locals 0

    .line 1
    invoke-static {p0, p1}, Lacyo;->aR(J)J

    .line 2
    .line 3
    .line 4
    move-result-wide p0

    .line 5
    invoke-static {p0, p1, p2, p3}, Lzyx;->e(JLacxw;Lacvx;)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    return-object p0
.end method

.method public static final g(JLacxw;Lacvx;)Ljava/lang/Object;
    .locals 7

    .line 1
    instance-of v0, p3, Ladfg;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p3

    .line 6
    check-cast v0, Ladfg;

    .line 7
    .line 8
    iget v1, v0, Ladfg;->b:I

    .line 9
    .line 10
    const/high16 v2, -0x80000000

    .line 11
    .line 12
    and-int v3, v1, v2

    .line 13
    .line 14
    if-eqz v3, :cond_0

    .line 15
    .line 16
    sub-int/2addr v1, v2

    .line 17
    iput v1, v0, Ladfg;->b:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Ladfg;

    .line 21
    .line 22
    invoke-direct {v0, p3}, Lacwo;-><init>(Lacvx;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    iget-object p3, v0, Ladfg;->a:Ljava/lang/Object;

    .line 26
    .line 27
    sget-object v1, Lacwf;->a:Lacwf;

    .line 28
    .line 29
    iget v2, v0, Ladfg;->b:I

    .line 30
    .line 31
    const/4 v3, 0x0

    .line 32
    const/4 v4, 0x1

    .line 33
    if-eqz v2, :cond_2

    .line 34
    .line 35
    if-ne v2, v4, :cond_1

    .line 36
    .line 37
    iget-object p0, v0, Ladfg;->c:Lacyx;

    .line 38
    .line 39
    :try_start_0
    invoke-static {p3}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_0
    .catch Ladfe; {:try_start_0 .. :try_end_0} :catch_0

    .line 40
    .line 41
    .line 42
    goto :goto_2

    .line 43
    :catch_0
    move-exception p1

    .line 44
    goto :goto_1

    .line 45
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 46
    .line 47
    const-string p1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 48
    .line 49
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 50
    .line 51
    .line 52
    throw p0

    .line 53
    :cond_2
    invoke-static {p3}, Lacsp;->P(Ljava/lang/Object;)V

    .line 54
    .line 55
    .line 56
    const-wide/16 v5, 0x0

    .line 57
    .line 58
    cmp-long p3, p0, v5

    .line 59
    .line 60
    if-lez p3, :cond_3

    .line 61
    .line 62
    new-instance p3, Lacyx;

    .line 63
    .line 64
    invoke-direct {p3}, Ljava/lang/Object;-><init>()V

    .line 65
    .line 66
    .line 67
    :try_start_1
    iput-object p3, v0, Ladfg;->c:Lacyx;

    .line 68
    .line 69
    iput v4, v0, Ladfg;->b:I

    .line 70
    .line 71
    new-instance v2, Ladff;

    .line 72
    .line 73
    invoke-direct {v2, p0, p1, v0}, Ladff;-><init>(JLacvx;)V

    .line 74
    .line 75
    .line 76
    iput-object v2, p3, Lacyx;->a:Ljava/lang/Object;

    .line 77
    .line 78
    invoke-static {v2, p2}, Lzyx;->i(Ladff;Lacxw;)Ljava/lang/Object;

    .line 79
    .line 80
    .line 81
    move-result-object p3
    :try_end_1
    .catch Ladfe; {:try_start_1 .. :try_end_1} :catch_1

    .line 82
    if-ne p3, v1, :cond_4

    .line 83
    .line 84
    move-object p3, v1

    .line 85
    goto :goto_2

    .line 86
    :catch_1
    move-exception p0

    .line 87
    move-object p1, p0

    .line 88
    move-object p0, p3

    .line 89
    :goto_1
    iget-object p2, p1, Ladfe;->a:Ladds;

    .line 90
    .line 91
    iget-object p0, p0, Lacyx;->a:Ljava/lang/Object;

    .line 92
    .line 93
    if-ne p2, p0, :cond_5

    .line 94
    .line 95
    :cond_3
    move-object p3, v3

    .line 96
    :cond_4
    :goto_2
    return-object p3

    .line 97
    :cond_5
    throw p1
.end method

.method public static final h(JLacxw;Lacvx;)Ljava/lang/Object;
    .locals 0

    .line 1
    invoke-static {p0, p1}, Lacyo;->aR(J)J

    .line 2
    .line 3
    .line 4
    move-result-wide p0

    .line 5
    invoke-static {p0, p1, p2, p3}, Lzyx;->g(JLacxw;Lacvx;)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    return-object p0
.end method

.method private static final i(Ladff;Lacxw;)Ljava/lang/Object;
    .locals 4

    .line 1
    iget-object v0, p0, Ladff;->c:Lacvx;

    .line 2
    .line 3
    invoke-interface {v0}, Lacvx;->dm()Lacwc;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-static {v0}, Lacyo;->aV(Lacwc;)Ladcq;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    iget-object v1, p0, Ladbi;->a:Lacwc;

    .line 12
    .line 13
    iget-wide v2, p0, Ladff;->b:J

    .line 14
    .line 15
    invoke-interface {v0, v2, v3, p0, v1}, Ladcq;->f(JLjava/lang/Runnable;Lacwc;)Ladcz;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    new-instance v1, Laddb;

    .line 20
    .line 21
    invoke-direct {v1, v0}, Laddb;-><init>(Ladcz;)V

    .line 22
    .line 23
    .line 24
    const/4 v0, 0x1

    .line 25
    invoke-static {p0, v0, v1}, Lacyz;->A(Ladds;ZLaddv;)Ladcz;

    .line 26
    .line 27
    .line 28
    const/4 v0, 0x0

    .line 29
    invoke-static {p0, v0, p0, p1}, Ladzx;->r(Ladmb;ZLjava/lang/Object;Lacxw;)Ljava/lang/Object;

    .line 30
    .line 31
    .line 32
    move-result-object p0

    .line 33
    return-object p0
.end method
