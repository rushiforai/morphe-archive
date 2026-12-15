.class public final Ladgn;
.super Ladgb;
.source "PG"


# instance fields
.field private final g:I

.field private final h:I


# direct methods
.method public constructor <init>(IILacxs;)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p3}, Ladgb;-><init>(ILacxs;)V

    .line 2
    .line 3
    .line 4
    iput p1, p0, Ladgn;->g:I

    .line 5
    .line 6
    iput p2, p0, Ladgn;->h:I

    .line 7
    .line 8
    const/4 p0, 0x1

    .line 9
    if-eq p2, p0, :cond_1

    .line 10
    .line 11
    if-lez p1, :cond_0

    .line 12
    .line 13
    return-void

    .line 14
    :cond_0
    const-string p0, "Buffered channel capacity must be at least 1, but "

    .line 15
    .line 16
    const-string p2, " was specified"

    .line 17
    .line 18
    invoke-static {p1, p0, p2}, La;->cb(ILjava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    new-instance p1, Ljava/lang/IllegalArgumentException;

    .line 23
    .line 24
    invoke-direct {p1, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 25
    .line 26
    .line 27
    throw p1

    .line 28
    :cond_1
    sget p0, Lacyy;->a:I

    .line 29
    .line 30
    new-instance p0, Lacyj;

    .line 31
    .line 32
    const-class p1, Ladgb;

    .line 33
    .line 34
    invoke-direct {p0, p1}, Lacyj;-><init>(Ljava/lang/Class;)V

    .line 35
    .line 36
    .line 37
    invoke-interface {p0}, Laczr;->c()Ljava/lang/String;

    .line 38
    .line 39
    .line 40
    move-result-object p0

    .line 41
    new-instance p1, Ljava/lang/StringBuilder;

    .line 42
    .line 43
    const-string p2, "This implementation does not support suspension for senders, use "

    .line 44
    .line 45
    invoke-direct {p1, p2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 46
    .line 47
    .line 48
    invoke-virtual {p1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 49
    .line 50
    .line 51
    const-string p0, " instead"

    .line 52
    .line 53
    invoke-virtual {p1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 54
    .line 55
    .line 56
    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 57
    .line 58
    .line 59
    move-result-object p0

    .line 60
    new-instance p1, Ljava/lang/IllegalArgumentException;

    .line 61
    .line 62
    invoke-direct {p1, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 63
    .line 64
    .line 65
    throw p1
.end method

.method private final C(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 12

    .line 1
    sget-object v6, Ladgd;->d:Ladme;

    .line 2
    .line 3
    iget-object v0, p0, Ladgb;->d:Ladbg;

    .line 4
    .line 5
    iget-object v0, v0, Ladbg;->a:Ljava/lang/Object;

    .line 6
    .line 7
    check-cast v0, Ladgk;

    .line 8
    .line 9
    :goto_0
    iget-object v1, p0, Ladgb;->b:Ladbf;

    .line 10
    .line 11
    invoke-virtual {v1}, Ladbf;->b()J

    .line 12
    .line 13
    .line 14
    move-result-wide v1

    .line 15
    const-wide v3, 0xfffffffffffffffL

    .line 16
    .line 17
    .line 18
    .line 19
    .line 20
    and-long/2addr v3, v1

    .line 21
    const/4 v5, 0x0

    .line 22
    invoke-super {p0, v1, v2, v5}, Ladgb;->w(JZ)Z

    .line 23
    .line 24
    .line 25
    move-result v7

    .line 26
    sget v1, Ladgd;->b:I

    .line 27
    .line 28
    int-to-long v8, v1

    .line 29
    div-long v1, v3, v8

    .line 30
    .line 31
    rem-long v10, v3, v8

    .line 32
    .line 33
    long-to-int v5, v10

    .line 34
    iget-wide v10, v0, Ladgk;->b:J

    .line 35
    .line 36
    cmp-long v10, v10, v1

    .line 37
    .line 38
    if-eqz v10, :cond_2

    .line 39
    .line 40
    invoke-super {p0, v1, v2, v0}, Ladgb;->p(JLadgk;)Ladgk;

    .line 41
    .line 42
    .line 43
    move-result-object v1

    .line 44
    if-nez v1, :cond_1

    .line 45
    .line 46
    if-eqz v7, :cond_0

    .line 47
    .line 48
    invoke-virtual {p0}, Ladgb;->n()Ljava/lang/Throwable;

    .line 49
    .line 50
    .line 51
    move-result-object p0

    .line 52
    new-instance p1, Ladgh;

    .line 53
    .line 54
    invoke-direct {p1, p0}, Ladgh;-><init>(Ljava/lang/Throwable;)V

    .line 55
    .line 56
    .line 57
    goto :goto_3

    .line 58
    :cond_0
    move-object v3, p1

    .line 59
    move-object v1, v0

    .line 60
    move-object v0, p0

    .line 61
    goto :goto_2

    .line 62
    :cond_1
    move-object v0, p0

    .line 63
    move v2, v5

    .line 64
    goto :goto_1

    .line 65
    :cond_2
    move-object v1, v0

    .line 66
    move v2, v5

    .line 67
    move-object v0, p0

    .line 68
    :goto_1
    move-wide v4, v3

    .line 69
    move-object v3, p1

    .line 70
    invoke-super/range {v0 .. v7}, Ladgb;->a(Ladgk;ILjava/lang/Object;JLjava/lang/Object;Z)I

    .line 71
    .line 72
    .line 73
    move-result p0

    .line 74
    if-eqz p0, :cond_9

    .line 75
    .line 76
    const/4 p1, 0x1

    .line 77
    if-eq p0, p1, :cond_8

    .line 78
    .line 79
    const/4 p1, 0x2

    .line 80
    if-eq p0, p1, :cond_6

    .line 81
    .line 82
    const/4 p1, 0x3

    .line 83
    if-eq p0, p1, :cond_5

    .line 84
    .line 85
    const/4 p1, 0x4

    .line 86
    if-eq p0, p1, :cond_3

    .line 87
    .line 88
    invoke-virtual {v1}, Ladla;->o()V

    .line 89
    .line 90
    .line 91
    :goto_2
    move-object p0, v0

    .line 92
    move-object v0, v1

    .line 93
    move-object p1, v3

    .line 94
    goto :goto_0

    .line 95
    :cond_3
    invoke-virtual {v0}, Ladgb;->b()J

    .line 96
    .line 97
    .line 98
    move-result-wide p0

    .line 99
    cmp-long p0, v4, p0

    .line 100
    .line 101
    if-gez p0, :cond_4

    .line 102
    .line 103
    invoke-virtual {v1}, Ladla;->o()V

    .line 104
    .line 105
    .line 106
    :cond_4
    invoke-virtual {v0}, Ladgb;->n()Ljava/lang/Throwable;

    .line 107
    .line 108
    .line 109
    move-result-object p0

    .line 110
    new-instance p1, Ladgh;

    .line 111
    .line 112
    invoke-direct {p1, p0}, Ladgh;-><init>(Ljava/lang/Throwable;)V

    .line 113
    .line 114
    .line 115
    goto :goto_3

    .line 116
    :cond_5
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 117
    .line 118
    const-string p1, "unexpected"

    .line 119
    .line 120
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 121
    .line 122
    .line 123
    throw p0

    .line 124
    :cond_6
    if-eqz v7, :cond_7

    .line 125
    .line 126
    invoke-virtual {v1}, Ladla;->r()V

    .line 127
    .line 128
    .line 129
    invoke-virtual {v0}, Ladgb;->n()Ljava/lang/Throwable;

    .line 130
    .line 131
    .line 132
    move-result-object p0

    .line 133
    new-instance p1, Ladgh;

    .line 134
    .line 135
    invoke-direct {p1, p0}, Ladgh;-><init>(Ljava/lang/Throwable;)V

    .line 136
    .line 137
    .line 138
    goto :goto_3

    .line 139
    :cond_7
    iget-wide p0, v1, Ladgk;->b:J

    .line 140
    .line 141
    mul-long/2addr p0, v8

    .line 142
    int-to-long v1, v2

    .line 143
    add-long/2addr p0, v1

    .line 144
    invoke-virtual {v0, p0, p1}, Ladgb;->q(J)V

    .line 145
    .line 146
    .line 147
    :cond_8
    sget-object p1, Lactx;->a:Lactx;

    .line 148
    .line 149
    goto :goto_3

    .line 150
    :cond_9
    invoke-virtual {v1}, Ladla;->o()V

    .line 151
    .line 152
    .line 153
    sget-object p1, Lactx;->a:Lactx;

    .line 154
    .line 155
    :goto_3
    return-object p1
.end method


# virtual methods
.method public final h(Ljava/lang/Object;Lacvx;)Ljava/lang/Object;
    .locals 1

    .line 1
    invoke-direct {p0, p1}, Ladgn;->C(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    move-result-object p2

    .line 5
    instance-of v0, p2, Ladgh;

    .line 6
    .line 7
    if-eqz v0, :cond_1

    .line 8
    .line 9
    invoke-static {p2}, Ladgj;->b(Ljava/lang/Object;)Ljava/lang/Throwable;

    .line 10
    .line 11
    .line 12
    iget-object p2, p0, Ladgn;->a:Lacxs;

    .line 13
    .line 14
    if-eqz p2, :cond_0

    .line 15
    .line 16
    const/4 v0, 0x0

    .line 17
    invoke-static {p2, p1, v0}, Lzzd;->b(Lacxs;Ljava/lang/Object;Ladmm;)Ladmm;

    .line 18
    .line 19
    .line 20
    move-result-object p1

    .line 21
    if-eqz p1, :cond_0

    .line 22
    .line 23
    invoke-virtual {p0}, Ladgb;->n()Ljava/lang/Throwable;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    invoke-static {p1, p0}, Lzyn;->d(Ljava/lang/Throwable;Ljava/lang/Throwable;)V

    .line 28
    .line 29
    .line 30
    throw p1

    .line 31
    :cond_0
    invoke-virtual {p0}, Ladgb;->n()Ljava/lang/Throwable;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    throw p0

    .line 36
    :cond_1
    sget-object p0, Lactx;->a:Lactx;

    .line 37
    .line 38
    return-object p0
.end method

.method public final j(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 0

    .line 1
    invoke-direct {p0, p1}, Ladgn;->C(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method protected final z()Z
    .locals 1

    .line 1
    iget p0, p0, Ladgn;->h:I

    .line 2
    .line 3
    const/4 v0, 0x2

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
