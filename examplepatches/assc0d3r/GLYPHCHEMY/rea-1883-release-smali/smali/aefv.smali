.class final Laefv;
.super Laefx;
.source "PG"


# instance fields
.field private final f:[B

.field private final g:I

.field private final h:Z

.field private i:I

.field private j:I

.field private final k:I

.field private l:I

.field private m:I


# direct methods
.method public constructor <init>([BIIZ)V
    .locals 1

    .line 1
    invoke-direct {p0}, Laefx;-><init>()V

    .line 2
    .line 3
    .line 4
    const v0, 0x7fffffff

    .line 5
    .line 6
    .line 7
    iput v0, p0, Laefv;->m:I

    .line 8
    .line 9
    iput-object p1, p0, Laefv;->f:[B

    .line 10
    .line 11
    add-int/2addr p3, p2

    .line 12
    iput p3, p0, Laefv;->g:I

    .line 13
    .line 14
    iput p3, p0, Laefv;->i:I

    .line 15
    .line 16
    iput p2, p0, Laefv;->j:I

    .line 17
    .line 18
    iput p2, p0, Laefv;->k:I

    .line 19
    .line 20
    iput-boolean p4, p0, Laefv;->h:Z

    .line 21
    .line 22
    return-void
.end method

.method private final C(I)V
    .locals 1

    .line 1
    iput p1, p0, Laefv;->m:I

    .line 2
    .line 3
    iget v0, p0, Laefv;->g:I

    .line 4
    .line 5
    if-le p1, v0, :cond_0

    .line 6
    .line 7
    move p1, v0

    .line 8
    :cond_0
    iput p1, p0, Laefv;->i:I

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final A()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final B(I)Z
    .locals 6

    .line 1
    and-int/lit8 v0, p1, 0x7

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/4 v2, 0x1

    .line 5
    if-eqz v0, :cond_5

    .line 6
    .line 7
    if-eq v0, v2, :cond_4

    .line 8
    .line 9
    const/4 v3, 0x2

    .line 10
    if-eq v0, v3, :cond_3

    .line 11
    .line 12
    const/4 v3, 0x4

    .line 13
    const/4 v4, 0x3

    .line 14
    if-eq v0, v4, :cond_2

    .line 15
    .line 16
    if-eq v0, v3, :cond_1

    .line 17
    .line 18
    const/4 p1, 0x5

    .line 19
    if-ne v0, p1, :cond_0

    .line 20
    .line 21
    invoke-virtual {p0, v3}, Laefv;->y(I)V

    .line 22
    .line 23
    .line 24
    goto :goto_2

    .line 25
    :cond_0
    new-instance p0, Laegr;

    .line 26
    .line 27
    invoke-direct {p0}, Laegr;-><init>()V

    .line 28
    .line 29
    .line 30
    throw p0

    .line 31
    :cond_1
    invoke-virtual {p0}, Laefx;->I()V

    .line 32
    .line 33
    .line 34
    goto :goto_3

    .line 35
    :cond_2
    invoke-virtual {p0}, Laefx;->J()V

    .line 36
    .line 37
    .line 38
    ushr-int/2addr p1, v4

    .line 39
    shl-int/2addr p1, v4

    .line 40
    or-int/2addr p1, v3

    .line 41
    invoke-virtual {p0, p1}, Laefv;->w(I)V

    .line 42
    .line 43
    .line 44
    goto :goto_2

    .line 45
    :cond_3
    invoke-virtual {p0}, Laefv;->j()I

    .line 46
    .line 47
    .line 48
    move-result p1

    .line 49
    invoke-virtual {p0, p1}, Laefv;->y(I)V

    .line 50
    .line 51
    .line 52
    goto :goto_2

    .line 53
    :cond_4
    const/16 p1, 0x8

    .line 54
    .line 55
    invoke-virtual {p0, p1}, Laefv;->y(I)V

    .line 56
    .line 57
    .line 58
    goto :goto_2

    .line 59
    :cond_5
    iget p1, p0, Laefv;->i:I

    .line 60
    .line 61
    iget v0, p0, Laefv;->j:I

    .line 62
    .line 63
    sub-int/2addr p1, v0

    .line 64
    const-string v0, "CodedInputStream encountered a malformed varint."

    .line 65
    .line 66
    const/16 v3, 0xa

    .line 67
    .line 68
    if-lt p1, v3, :cond_7

    .line 69
    .line 70
    :goto_0
    if-ge v1, v3, :cond_6

    .line 71
    .line 72
    iget-object p1, p0, Laefv;->f:[B

    .line 73
    .line 74
    iget v4, p0, Laefv;->j:I

    .line 75
    .line 76
    add-int/lit8 v5, v4, 0x1

    .line 77
    .line 78
    iput v5, p0, Laefv;->j:I

    .line 79
    .line 80
    aget-byte p1, p1, v4

    .line 81
    .line 82
    if-gez p1, :cond_8

    .line 83
    .line 84
    add-int/lit8 v1, v1, 0x1

    .line 85
    .line 86
    goto :goto_0

    .line 87
    :cond_6
    new-instance p0, Laegs;

    .line 88
    .line 89
    invoke-direct {p0, v0}, Laegs;-><init>(Ljava/lang/String;)V

    .line 90
    .line 91
    .line 92
    throw p0

    .line 93
    :cond_7
    :goto_1
    if-ge v1, v3, :cond_9

    .line 94
    .line 95
    invoke-virtual {p0}, Laefv;->a()B

    .line 96
    .line 97
    .line 98
    move-result p1

    .line 99
    if-gez p1, :cond_8

    .line 100
    .line 101
    add-int/lit8 v1, v1, 0x1

    .line 102
    .line 103
    goto :goto_1

    .line 104
    :cond_8
    :goto_2
    move v1, v2

    .line 105
    :goto_3
    return v1

    .line 106
    :cond_9
    new-instance p0, Laegs;

    .line 107
    .line 108
    invoke-direct {p0, v0}, Laegs;-><init>(Ljava/lang/String;)V

    .line 109
    .line 110
    .line 111
    throw p0
.end method

.method public final a()B
    .locals 3

    .line 1
    iget v0, p0, Laefv;->j:I

    .line 2
    .line 3
    iget v1, p0, Laefv;->i:I

    .line 4
    .line 5
    if-eq v0, v1, :cond_0

    .line 6
    .line 7
    iget-object v1, p0, Laefv;->f:[B

    .line 8
    .line 9
    add-int/lit8 v2, v0, 0x1

    .line 10
    .line 11
    iput v2, p0, Laefv;->j:I

    .line 12
    .line 13
    aget-byte p0, v1, v0

    .line 14
    .line 15
    return p0

    .line 16
    :cond_0
    new-instance p0, Laegs;

    .line 17
    .line 18
    const-string v0, "While parsing a protocol message, the input ended unexpectedly in the middle of a field.  This could mean either that the input has been truncated or that an embedded message misreported its own length."

    .line 19
    .line 20
    invoke-direct {p0, v0}, Laegs;-><init>(Ljava/lang/String;)V

    .line 21
    .line 22
    .line 23
    throw p0
.end method

.method public final b()D
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final c()F
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final d()I
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final e()I
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final f(I)I
    .locals 2

    .line 1
    if-ltz p1, :cond_2

    .line 2
    .line 3
    iget v0, p0, Laefv;->j:I

    .line 4
    .line 5
    add-int v1, v0, p1

    .line 6
    .line 7
    if-gez v1, :cond_0

    .line 8
    .line 9
    iget v1, p0, Laefv;->k:I

    .line 10
    .line 11
    sub-int/2addr v0, v1

    .line 12
    const v1, 0x7fffffff

    .line 13
    .line 14
    .line 15
    sub-int v0, v1, v0

    .line 16
    .line 17
    if-le p1, v0, :cond_0

    .line 18
    .line 19
    new-instance p0, Laegs;

    .line 20
    .line 21
    const-string p1, "Protocol message was too large.  May be malicious.  Use CodedInputStream.setSizeLimit() to increase the size limit. If reading multiple messages, consider resetting the counter between each message using CodedInputStream.resetSizeCounter()."

    .line 22
    .line 23
    invoke-direct {p0, p1}, Laegs;-><init>(Ljava/lang/String;)V

    .line 24
    .line 25
    .line 26
    throw p0

    .line 27
    :cond_0
    iget p1, p0, Laefv;->m:I

    .line 28
    .line 29
    if-gt v1, p1, :cond_1

    .line 30
    .line 31
    invoke-direct {p0, v1}, Laefv;->C(I)V

    .line 32
    .line 33
    .line 34
    return p1

    .line 35
    :cond_1
    new-instance p0, Laegs;

    .line 36
    .line 37
    const-string p1, "While parsing a protocol message, the input ended unexpectedly in the middle of a field.  This could mean either that the input has been truncated or that an embedded message misreported its own length."

    .line 38
    .line 39
    invoke-direct {p0, p1}, Laegs;-><init>(Ljava/lang/String;)V

    .line 40
    .line 41
    .line 42
    throw p0

    .line 43
    :cond_2
    new-instance p0, Laegs;

    .line 44
    .line 45
    const-string p1, "CodedInputStream encountered an embedded string or message which claimed to have negative size."

    .line 46
    .line 47
    invoke-direct {p0, p1}, Laegs;-><init>(Ljava/lang/String;)V

    .line 48
    .line 49
    .line 50
    throw p0
.end method

.method public final g()I
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final h()I
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final i()I
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final j()I
    .locals 7

    .line 1
    const-string v0, "While parsing a protocol message, the input ended unexpectedly in the middle of a field.  This could mean either that the input has been truncated or that an embedded message misreported its own length."

    .line 2
    .line 3
    :try_start_0
    iget v1, p0, Laefv;->j:I

    .line 4
    .line 5
    iget-object v2, p0, Laefv;->f:[B

    .line 6
    .line 7
    add-int/lit8 v3, v1, 0x1

    .line 8
    .line 9
    aget-byte v4, v2, v1

    .line 10
    .line 11
    if-gez v4, :cond_5

    .line 12
    .line 13
    add-int/lit8 v5, v1, 0x2

    .line 14
    .line 15
    aget-byte v3, v2, v3

    .line 16
    .line 17
    shl-int/lit8 v3, v3, 0x7

    .line 18
    .line 19
    xor-int/2addr v4, v3

    .line 20
    if-gez v4, :cond_0

    .line 21
    .line 22
    xor-int/lit8 v4, v4, -0x80

    .line 23
    .line 24
    goto :goto_0

    .line 25
    :cond_0
    add-int/lit8 v3, v1, 0x3

    .line 26
    .line 27
    aget-byte v5, v2, v5

    .line 28
    .line 29
    shl-int/lit8 v5, v5, 0xe

    .line 30
    .line 31
    xor-int/2addr v4, v5

    .line 32
    if-ltz v4, :cond_1

    .line 33
    .line 34
    xor-int/lit16 v4, v4, 0x3f80

    .line 35
    .line 36
    goto :goto_1

    .line 37
    :cond_1
    add-int/lit8 v5, v1, 0x4

    .line 38
    .line 39
    aget-byte v3, v2, v3

    .line 40
    .line 41
    shl-int/lit8 v3, v3, 0x15

    .line 42
    .line 43
    xor-int/2addr v4, v3

    .line 44
    if-gez v4, :cond_2

    .line 45
    .line 46
    const v1, -0x1fc080

    .line 47
    .line 48
    .line 49
    xor-int/2addr v4, v1

    .line 50
    goto :goto_0

    .line 51
    :cond_2
    add-int/lit8 v3, v1, 0x5

    .line 52
    .line 53
    aget-byte v5, v2, v5

    .line 54
    .line 55
    shl-int/lit8 v6, v5, 0x1c

    .line 56
    .line 57
    xor-int/2addr v4, v6

    .line 58
    const v6, 0xfe03f80

    .line 59
    .line 60
    .line 61
    xor-int/2addr v4, v6

    .line 62
    if-gez v5, :cond_5

    .line 63
    .line 64
    add-int/lit8 v5, v1, 0x6

    .line 65
    .line 66
    aget-byte v3, v2, v3

    .line 67
    .line 68
    if-gez v3, :cond_4

    .line 69
    .line 70
    add-int/lit8 v3, v1, 0x7

    .line 71
    .line 72
    aget-byte v5, v2, v5

    .line 73
    .line 74
    if-gez v5, :cond_5

    .line 75
    .line 76
    add-int/lit8 v5, v1, 0x8

    .line 77
    .line 78
    aget-byte v3, v2, v3

    .line 79
    .line 80
    if-gez v3, :cond_4

    .line 81
    .line 82
    add-int/lit8 v3, v1, 0x9

    .line 83
    .line 84
    aget-byte v5, v2, v5

    .line 85
    .line 86
    if-gez v5, :cond_5

    .line 87
    .line 88
    add-int/lit8 v1, v1, 0xa

    .line 89
    .line 90
    aget-byte v2, v2, v3

    .line 91
    .line 92
    if-ltz v2, :cond_3

    .line 93
    .line 94
    move v3, v1

    .line 95
    goto :goto_1

    .line 96
    :cond_3
    new-instance v1, Laegs;

    .line 97
    .line 98
    const-string v2, "CodedInputStream encountered a malformed varint."

    .line 99
    .line 100
    invoke-direct {v1, v2}, Laegs;-><init>(Ljava/lang/String;)V

    .line 101
    .line 102
    .line 103
    throw v1

    .line 104
    :cond_4
    :goto_0
    move v3, v5

    .line 105
    :cond_5
    :goto_1
    iput v3, p0, Laefv;->j:I

    .line 106
    .line 107
    iget v1, p0, Laefv;->i:I

    .line 108
    .line 109
    if-gt v3, v1, :cond_6

    .line 110
    .line 111
    return v4

    .line 112
    :cond_6
    new-instance v1, Laegs;

    .line 113
    .line 114
    invoke-direct {v1, v0}, Laegs;-><init>(Ljava/lang/String;)V

    .line 115
    .line 116
    .line 117
    throw v1
    :try_end_0
    .catch Ljava/lang/IndexOutOfBoundsException; {:try_start_0 .. :try_end_0} :catch_1
    .catch Laegs; {:try_start_0 .. :try_end_0} :catch_0

    .line 118
    :catch_0
    move-exception v1

    .line 119
    iget v2, p0, Laefv;->j:I

    .line 120
    .line 121
    iget p0, p0, Laefv;->i:I

    .line 122
    .line 123
    if-le v2, p0, :cond_7

    .line 124
    .line 125
    new-instance p0, Laegs;

    .line 126
    .line 127
    invoke-direct {p0, v0}, Laegs;-><init>(Ljava/lang/String;)V

    .line 128
    .line 129
    .line 130
    throw p0

    .line 131
    :cond_7
    throw v1

    .line 132
    :catch_1
    new-instance p0, Laegs;

    .line 133
    .line 134
    invoke-direct {p0, v0}, Laegs;-><init>(Ljava/lang/String;)V

    .line 135
    .line 136
    .line 137
    throw p0
.end method

.method public final k()I
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final l()I
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final m()I
    .locals 1

    .line 1
    invoke-virtual {p0}, Laefv;->z()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    const/4 v0, 0x0

    .line 8
    iput v0, p0, Laefv;->l:I

    .line 9
    .line 10
    goto :goto_0

    .line 11
    :cond_0
    invoke-virtual {p0}, Laefv;->j()I

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    iput v0, p0, Laefv;->l:I

    .line 16
    .line 17
    ushr-int/lit8 p0, v0, 0x3

    .line 18
    .line 19
    if-eqz p0, :cond_1

    .line 20
    .line 21
    :goto_0
    return v0

    .line 22
    :cond_1
    new-instance p0, Laegs;

    .line 23
    .line 24
    const-string v0, "Protocol message contained an invalid tag (zero)."

    .line 25
    .line 26
    invoke-direct {p0, v0}, Laegs;-><init>(Ljava/lang/String;)V

    .line 27
    .line 28
    .line 29
    throw p0
.end method

.method public final n()I
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final o()J
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final p()J
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final q()J
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final r()J
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final s()J
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final t()Ljava/lang/String;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final u()Ljava/lang/String;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final v()Laefu;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final w(I)V
    .locals 0

    .line 1
    iget p0, p0, Laefv;->l:I

    .line 2
    .line 3
    if-ne p0, p1, :cond_0

    .line 4
    .line 5
    return-void

    .line 6
    :cond_0
    new-instance p0, Laegs;

    .line 7
    .line 8
    const-string p1, "Protocol message end-group tag did not match expected tag."

    .line 9
    .line 10
    invoke-direct {p0, p1}, Laegs;-><init>(Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    throw p0
.end method

.method public final x(I)V
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final y(I)V
    .locals 2

    .line 1
    if-ltz p1, :cond_1

    .line 2
    .line 3
    iget v0, p0, Laefv;->i:I

    .line 4
    .line 5
    iget v1, p0, Laefv;->j:I

    .line 6
    .line 7
    sub-int/2addr v0, v1

    .line 8
    if-gt p1, v0, :cond_0

    .line 9
    .line 10
    add-int/2addr v1, p1

    .line 11
    iput v1, p0, Laefv;->j:I

    .line 12
    .line 13
    return-void

    .line 14
    :cond_0
    new-instance p0, Laegs;

    .line 15
    .line 16
    const-string p1, "While parsing a protocol message, the input ended unexpectedly in the middle of a field.  This could mean either that the input has been truncated or that an embedded message misreported its own length."

    .line 17
    .line 18
    invoke-direct {p0, p1}, Laegs;-><init>(Ljava/lang/String;)V

    .line 19
    .line 20
    .line 21
    throw p0

    .line 22
    :cond_1
    new-instance p0, Laegs;

    .line 23
    .line 24
    const-string p1, "CodedInputStream encountered an embedded string or message which claimed to have negative size."

    .line 25
    .line 26
    invoke-direct {p0, p1}, Laegs;-><init>(Ljava/lang/String;)V

    .line 27
    .line 28
    .line 29
    throw p0
.end method

.method public final z()Z
    .locals 1

    .line 1
    iget v0, p0, Laefv;->j:I

    .line 2
    .line 3
    iget p0, p0, Laefv;->i:I

    .line 4
    .line 5
    if-ne v0, p0, :cond_0

    .line 6
    .line 7
    const/4 p0, 0x1

    .line 8
    goto :goto_0

    .line 9
    :cond_0
    const/4 p0, 0x0

    .line 10
    :goto_0
    return p0
.end method
