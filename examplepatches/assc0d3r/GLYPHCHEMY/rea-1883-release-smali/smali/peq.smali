.class public Lpeq;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field private final a:Lper;

.field private b:I

.field private c:I


# direct methods
.method public constructor <init>(Lper;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x1

    .line 5
    iput v0, p0, Lpeq;->c:I

    .line 6
    .line 7
    iput-object p1, p0, Lpeq;->a:Lper;

    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public e()Z
    .locals 1

    .line 1
    iget p0, p0, Lpeq;->c:I

    .line 2
    .line 3
    const/4 v0, 0x3

    .line 4
    if-ne p0, v0, :cond_0

    .line 5
    .line 6
    const/4 p0, 0x1

    .line 7
    goto :goto_0

    .line 8
    :cond_0
    const/4 p0, 0x0

    .line 9
    :goto_0
    return p0
.end method

.method public g()J
    .locals 4

    .line 1
    iget v0, p0, Lpeq;->c:I

    .line 2
    .line 3
    add-int/lit8 v1, v0, -0x1

    .line 4
    .line 5
    if-eqz v0, :cond_3

    .line 6
    .line 7
    const/4 v0, 0x1

    .line 8
    if-eq v1, v0, :cond_2

    .line 9
    .line 10
    const/4 v0, 0x2

    .line 11
    if-eq v1, v0, :cond_1

    .line 12
    .line 13
    const/4 v0, 0x3

    .line 14
    if-eq v1, v0, :cond_2

    .line 15
    .line 16
    const/4 v0, 0x4

    .line 17
    if-eq v1, v0, :cond_0

    .line 18
    .line 19
    const-wide/16 v0, 0x0

    .line 20
    .line 21
    goto :goto_0

    .line 22
    :cond_0
    iget-object p0, p0, Lpeq;->a:Lper;

    .line 23
    .line 24
    iget-wide v0, p0, Lper;->i:J

    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_1
    iget-object p0, p0, Lpeq;->a:Lper;

    .line 28
    .line 29
    iget-wide v0, p0, Lper;->h:J

    .line 30
    .line 31
    const-wide/16 v2, 0x20

    .line 32
    .line 33
    or-long/2addr v0, v2

    .line 34
    goto :goto_0

    .line 35
    :cond_2
    iget-object p0, p0, Lpeq;->a:Lper;

    .line 36
    .line 37
    iget-wide v0, p0, Lper;->h:J

    .line 38
    .line 39
    :goto_0
    return-wide v0

    .line 40
    :cond_3
    const/4 p0, 0x0

    .line 41
    throw p0
.end method

.method public final h()J
    .locals 4

    .line 1
    iget-object p0, p0, Lpeq;->a:Lper;

    .line 2
    .line 3
    iget-wide v0, p0, Lper;->g:J

    .line 4
    .line 5
    const-wide/16 v2, 0x20

    .line 6
    .line 7
    or-long/2addr v0, v2

    .line 8
    return-wide v0
.end method

.method public i(Lojj;J)V
    .locals 0

    .line 1
    return-void
.end method

.method final j()V
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    iput v0, p0, Lpeq;->c:I

    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput v0, p0, Lpeq;->b:I

    .line 6
    .line 7
    return-void
.end method

.method public k(Lpnp;)V
    .locals 7

    .line 1
    if-eqz p1, :cond_2

    .line 2
    .line 3
    iget-object v0, p0, Lpeq;->a:Lper;

    .line 4
    .line 5
    invoke-interface {p1}, Lpnp;->ex()J

    .line 6
    .line 7
    .line 8
    move-result-wide v1

    .line 9
    iget-wide v3, v0, Lper;->i:J

    .line 10
    .line 11
    const-wide/16 v5, 0x0

    .line 12
    .line 13
    cmp-long p1, v3, v5

    .line 14
    .line 15
    if-eqz p1, :cond_0

    .line 16
    .line 17
    and-long v5, v1, v3

    .line 18
    .line 19
    cmp-long p1, v5, v3

    .line 20
    .line 21
    if-nez p1, :cond_0

    .line 22
    .line 23
    const/4 p1, 0x5

    .line 24
    goto :goto_0

    .line 25
    :cond_0
    iget-wide v3, v0, Lper;->h:J

    .line 26
    .line 27
    and-long/2addr v1, v3

    .line 28
    cmp-long p1, v1, v3

    .line 29
    .line 30
    if-nez p1, :cond_1

    .line 31
    .line 32
    const/4 p1, 0x4

    .line 33
    goto :goto_0

    .line 34
    :cond_1
    const/4 p1, 0x1

    .line 35
    :goto_0
    iput p1, p0, Lpeq;->c:I

    .line 36
    .line 37
    goto :goto_1

    .line 38
    :cond_2
    invoke-virtual {p0}, Lpeq;->j()V

    .line 39
    .line 40
    .line 41
    :goto_1
    return-void
.end method

.method final l()V
    .locals 2

    .line 1
    iget v0, p0, Lpeq;->c:I

    .line 2
    .line 3
    const/4 v1, 0x5

    .line 4
    if-ne v0, v1, :cond_0

    .line 5
    .line 6
    const/4 v1, 0x1

    .line 7
    :cond_0
    iput v1, p0, Lpeq;->c:I

    .line 8
    .line 9
    return-void
.end method

.method public m(Lojj;)Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public n()Z
    .locals 0

    .line 1
    iget p0, p0, Lpeq;->b:I

    .line 2
    .line 3
    if-lez p0, :cond_0

    .line 4
    .line 5
    const/4 p0, 0x1

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    const/4 p0, 0x0

    .line 8
    :goto_0
    return p0
.end method

.method public o(Lojj;)Z
    .locals 8

    .line 1
    invoke-virtual {p1}, Lojj;->a()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    iget-object v1, p0, Lpeq;->a:Lper;

    .line 10
    .line 11
    iget-object v1, v1, Lper;->f:Lwyx;

    .line 12
    .line 13
    invoke-virtual {v1, v0}, Lwyx;->contains(Ljava/lang/Object;)Z

    .line 14
    .line 15
    .line 16
    move-result v0

    .line 17
    iget v1, p0, Lpeq;->c:I

    .line 18
    .line 19
    const/4 v2, 0x3

    .line 20
    const/4 v3, 0x0

    .line 21
    const/4 v4, 0x2

    .line 22
    const/4 v5, 0x1

    .line 23
    if-eqz v0, :cond_a

    .line 24
    .line 25
    iget-object p1, p1, Lojj;->a:Lqdz;

    .line 26
    .line 27
    invoke-virtual {p1}, Lqdz;->ordinal()I

    .line 28
    .line 29
    .line 30
    move-result p1

    .line 31
    const/4 v0, 0x5

    .line 32
    const/4 v6, 0x4

    .line 33
    if-eqz p1, :cond_6

    .line 34
    .line 35
    if-eq p1, v5, :cond_4

    .line 36
    .line 37
    const/4 v7, 0x6

    .line 38
    if-eq p1, v7, :cond_2

    .line 39
    .line 40
    const/4 v0, 0x7

    .line 41
    if-eq p1, v0, :cond_1

    .line 42
    .line 43
    const/16 v0, 0x8

    .line 44
    .line 45
    if-ne p1, v0, :cond_b

    .line 46
    .line 47
    iget p1, p0, Lpeq;->b:I

    .line 48
    .line 49
    if-lez p1, :cond_9

    .line 50
    .line 51
    add-int/lit8 p1, p1, -0x1

    .line 52
    .line 53
    iput p1, p0, Lpeq;->b:I

    .line 54
    .line 55
    if-nez p1, :cond_9

    .line 56
    .line 57
    iget p1, p0, Lpeq;->c:I

    .line 58
    .line 59
    if-ne p1, v4, :cond_0

    .line 60
    .line 61
    iput v6, p0, Lpeq;->c:I

    .line 62
    .line 63
    goto :goto_1

    .line 64
    :cond_0
    if-ne p1, v2, :cond_9

    .line 65
    .line 66
    goto :goto_0

    .line 67
    :cond_1
    iget p1, p0, Lpeq;->b:I

    .line 68
    .line 69
    add-int/2addr p1, v5

    .line 70
    iput p1, p0, Lpeq;->b:I

    .line 71
    .line 72
    goto :goto_1

    .line 73
    :cond_2
    iget p1, p0, Lpeq;->c:I

    .line 74
    .line 75
    if-eq p1, v4, :cond_3

    .line 76
    .line 77
    if-eq p1, v6, :cond_3

    .line 78
    .line 79
    if-ne p1, v0, :cond_9

    .line 80
    .line 81
    :cond_3
    invoke-virtual {p0}, Lpeq;->l()V

    .line 82
    .line 83
    .line 84
    goto :goto_1

    .line 85
    :cond_4
    iget p1, p0, Lpeq;->c:I

    .line 86
    .line 87
    if-eq p1, v4, :cond_5

    .line 88
    .line 89
    if-ne p1, v0, :cond_9

    .line 90
    .line 91
    :cond_5
    invoke-virtual {p0}, Lpeq;->l()V

    .line 92
    .line 93
    .line 94
    goto :goto_1

    .line 95
    :cond_6
    iget p1, p0, Lpeq;->c:I

    .line 96
    .line 97
    if-eq p1, v0, :cond_8

    .line 98
    .line 99
    if-eq p1, v6, :cond_8

    .line 100
    .line 101
    if-ne p1, v5, :cond_9

    .line 102
    .line 103
    iget p1, p0, Lpeq;->b:I

    .line 104
    .line 105
    if-gtz p1, :cond_7

    .line 106
    .line 107
    move v4, v6

    .line 108
    :cond_7
    iput v4, p0, Lpeq;->c:I

    .line 109
    .line 110
    goto :goto_1

    .line 111
    :cond_8
    :goto_0
    iput v5, p0, Lpeq;->c:I

    .line 112
    .line 113
    :cond_9
    :goto_1
    iget p0, p0, Lpeq;->c:I

    .line 114
    .line 115
    if-eq p0, v1, :cond_b

    .line 116
    .line 117
    goto :goto_2

    .line 118
    :cond_a
    if-ne v1, v4, :cond_b

    .line 119
    .line 120
    iput v2, p0, Lpeq;->c:I

    .line 121
    .line 122
    :goto_2
    move v3, v5

    .line 123
    :cond_b
    return v3
.end method

.method public p()Z
    .locals 2

    .line 1
    iget v0, p0, Lpeq;->c:I

    .line 2
    .line 3
    const/4 v1, 0x2

    .line 4
    if-ne v0, v1, :cond_0

    .line 5
    .line 6
    const/4 v0, 0x3

    .line 7
    iput v0, p0, Lpeq;->c:I

    .line 8
    .line 9
    const/4 p0, 0x1

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    const/4 p0, 0x0

    .line 12
    :goto_0
    return p0
.end method

.method public q(Lojj;)Z
    .locals 3

    .line 1
    iget p1, p0, Lpeq;->c:I

    .line 2
    .line 3
    add-int/lit8 v0, p1, -0x1

    .line 4
    .line 5
    if-eqz p1, :cond_4

    .line 6
    .line 7
    const/4 v1, 0x1

    .line 8
    const/4 v2, 0x3

    .line 9
    if-eq v0, v1, :cond_1

    .line 10
    .line 11
    if-ne v0, v2, :cond_2

    .line 12
    .line 13
    iget v0, p0, Lpeq;->b:I

    .line 14
    .line 15
    if-lez v0, :cond_0

    .line 16
    .line 17
    iput v2, p0, Lpeq;->c:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    invoke-virtual {p0}, Lpeq;->j()V

    .line 21
    .line 22
    .line 23
    goto :goto_0

    .line 24
    :cond_1
    iput v2, p0, Lpeq;->c:I

    .line 25
    .line 26
    :cond_2
    :goto_0
    iget p0, p0, Lpeq;->c:I

    .line 27
    .line 28
    if-ne p0, p1, :cond_3

    .line 29
    .line 30
    const/4 v1, 0x0

    .line 31
    :cond_3
    return v1

    .line 32
    :cond_4
    const/4 p0, 0x0

    .line 33
    throw p0
.end method
