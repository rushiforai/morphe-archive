.class public final Laawh;
.super Laawj;
.source "PG"


# instance fields
.field private final a:[B

.field private final b:I

.field private final c:Z

.field private d:I

.field private e:I

.field private final f:I

.field private m:I

.field private n:Z

.field private o:I


# direct methods
.method public constructor <init>([BIIZ)V
    .locals 1

    .line 1
    invoke-direct {p0}, Laawj;-><init>()V

    .line 2
    .line 3
    .line 4
    const v0, 0x7fffffff

    .line 5
    .line 6
    .line 7
    iput v0, p0, Laawh;->o:I

    .line 8
    .line 9
    iput-object p1, p0, Laawh;->a:[B

    .line 10
    .line 11
    add-int/2addr p3, p2

    .line 12
    iput p3, p0, Laawh;->b:I

    .line 13
    .line 14
    iput p3, p0, Laawh;->d:I

    .line 15
    .line 16
    iput p2, p0, Laawh;->e:I

    .line 17
    .line 18
    iput p2, p0, Laawh;->f:I

    .line 19
    .line 20
    iput-boolean p4, p0, Laawh;->c:Z

    .line 21
    .line 22
    return-void
.end method

.method private final G(I)V
    .locals 1

    .line 1
    iput p1, p0, Laawh;->o:I

    .line 2
    .line 3
    iget v0, p0, Laawh;->b:I

    .line 4
    .line 5
    if-le p1, v0, :cond_0

    .line 6
    .line 7
    move p1, v0

    .line 8
    :cond_0
    iput p1, p0, Laawh;->d:I

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final A(I)V
    .locals 0

    .line 1
    invoke-direct {p0, p1}, Laawh;->G(I)V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public final B(I)V
    .locals 2

    .line 1
    if-ltz p1, :cond_1

    .line 2
    .line 3
    iget v0, p0, Laawh;->d:I

    .line 4
    .line 5
    iget v1, p0, Laawh;->e:I

    .line 6
    .line 7
    sub-int/2addr v0, v1

    .line 8
    if-gt p1, v0, :cond_0

    .line 9
    .line 10
    add-int/2addr v1, p1

    .line 11
    iput v1, p0, Laawh;->e:I

    .line 12
    .line 13
    return-void

    .line 14
    :cond_0
    new-instance p0, Laaya;

    .line 15
    .line 16
    const-string p1, "While parsing a protocol message, the input ended unexpectedly in the middle of a field.  This could mean either that the input has been truncated or that an embedded message misreported its own length."

    .line 17
    .line 18
    invoke-direct {p0, p1}, Laaya;-><init>(Ljava/lang/String;)V

    .line 19
    .line 20
    .line 21
    throw p0

    .line 22
    :cond_1
    new-instance p0, Laaya;

    .line 23
    .line 24
    const-string p1, "CodedInputStream encountered an embedded string or message which claimed to have negative size."

    .line 25
    .line 26
    invoke-direct {p0, p1}, Laaya;-><init>(Ljava/lang/String;)V

    .line 27
    .line 28
    .line 29
    throw p0
.end method

.method public final C()Z
    .locals 1

    .line 1
    iget v0, p0, Laawh;->e:I

    .line 2
    .line 3
    iget p0, p0, Laawh;->d:I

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

.method public final D()Z
    .locals 4

    .line 1
    invoke-virtual {p0}, Laawh;->s()J

    .line 2
    .line 3
    .line 4
    move-result-wide v0

    .line 5
    const-wide/16 v2, 0x0

    .line 6
    .line 7
    cmp-long p0, v0, v2

    .line 8
    .line 9
    if-eqz p0, :cond_0

    .line 10
    .line 11
    const/4 p0, 0x1

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    const/4 p0, 0x0

    .line 14
    :goto_0
    return p0
.end method

.method public final E(I)Z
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
    invoke-virtual {p0, v3}, Laawh;->B(I)V

    .line 22
    .line 23
    .line 24
    goto :goto_2

    .line 25
    :cond_0
    new-instance p0, Laaxz;

    .line 26
    .line 27
    invoke-direct {p0}, Laaxz;-><init>()V

    .line 28
    .line 29
    .line 30
    throw p0

    .line 31
    :cond_1
    invoke-virtual {p0}, Laawj;->N()V

    .line 32
    .line 33
    .line 34
    goto :goto_3

    .line 35
    :cond_2
    invoke-virtual {p0}, Laawj;->O()V

    .line 36
    .line 37
    .line 38
    ushr-int/2addr p1, v4

    .line 39
    shl-int/2addr p1, v4

    .line 40
    or-int/2addr p1, v3

    .line 41
    invoke-virtual {p0, p1}, Laawh;->z(I)V

    .line 42
    .line 43
    .line 44
    goto :goto_2

    .line 45
    :cond_3
    invoke-virtual {p0}, Laawh;->k()I

    .line 46
    .line 47
    .line 48
    move-result p1

    .line 49
    invoke-virtual {p0, p1}, Laawh;->B(I)V

    .line 50
    .line 51
    .line 52
    goto :goto_2

    .line 53
    :cond_4
    const/16 p1, 0x8

    .line 54
    .line 55
    invoke-virtual {p0, p1}, Laawh;->B(I)V

    .line 56
    .line 57
    .line 58
    goto :goto_2

    .line 59
    :cond_5
    iget p1, p0, Laawh;->d:I

    .line 60
    .line 61
    iget v0, p0, Laawh;->e:I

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
    iget-object p1, p0, Laawh;->a:[B

    .line 73
    .line 74
    iget v4, p0, Laawh;->e:I

    .line 75
    .line 76
    add-int/lit8 v5, v4, 0x1

    .line 77
    .line 78
    iput v5, p0, Laawh;->e:I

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
    new-instance p0, Laaya;

    .line 88
    .line 89
    invoke-direct {p0, v0}, Laaya;-><init>(Ljava/lang/String;)V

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
    invoke-virtual {p0}, Laawh;->a()B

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
    new-instance p0, Laaya;

    .line 107
    .line 108
    invoke-direct {p0, v0}, Laaya;-><init>(Ljava/lang/String;)V

    .line 109
    .line 110
    .line 111
    throw p0
.end method

.method public final F()V
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    iput-boolean v0, p0, Laawh;->n:Z

    .line 3
    .line 4
    return-void
.end method

.method public final a()B
    .locals 3

    .line 1
    iget v0, p0, Laawh;->e:I

    .line 2
    .line 3
    iget v1, p0, Laawh;->d:I

    .line 4
    .line 5
    if-eq v0, v1, :cond_0

    .line 6
    .line 7
    iget-object v1, p0, Laawh;->a:[B

    .line 8
    .line 9
    add-int/lit8 v2, v0, 0x1

    .line 10
    .line 11
    iput v2, p0, Laawh;->e:I

    .line 12
    .line 13
    aget-byte p0, v1, v0

    .line 14
    .line 15
    return p0

    .line 16
    :cond_0
    new-instance p0, Laaya;

    .line 17
    .line 18
    const-string v0, "While parsing a protocol message, the input ended unexpectedly in the middle of a field.  This could mean either that the input has been truncated or that an embedded message misreported its own length."

    .line 19
    .line 20
    invoke-direct {p0, v0}, Laaya;-><init>(Ljava/lang/String;)V

    .line 21
    .line 22
    .line 23
    throw p0
.end method

.method public final b()D
    .locals 2

    .line 1
    invoke-virtual {p0}, Laawh;->r()J

    .line 2
    .line 3
    .line 4
    move-result-wide v0

    .line 5
    invoke-static {v0, v1}, Ljava/lang/Double;->longBitsToDouble(J)D

    .line 6
    .line 7
    .line 8
    move-result-wide v0

    .line 9
    return-wide v0
.end method

.method public final c()F
    .locals 0

    .line 1
    invoke-virtual {p0}, Laawh;->j()I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    invoke-static {p0}, Ljava/lang/Float;->intBitsToFloat(I)F

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    return p0
.end method

.method public final d()I
    .locals 2

    .line 1
    iget v0, p0, Laawh;->o:I

    .line 2
    .line 3
    const v1, 0x7fffffff

    .line 4
    .line 5
    .line 6
    if-ne v0, v1, :cond_0

    .line 7
    .line 8
    const/4 p0, -0x1

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    iget p0, p0, Laawh;->e:I

    .line 11
    .line 12
    sub-int p0, v0, p0

    .line 13
    .line 14
    :goto_0
    return p0
.end method

.method public final e()I
    .locals 1

    .line 1
    iget v0, p0, Laawh;->e:I

    .line 2
    .line 3
    iget p0, p0, Laawh;->f:I

    .line 4
    .line 5
    sub-int/2addr v0, p0

    .line 6
    return v0
.end method

.method public final f(I)I
    .locals 2

    .line 1
    if-ltz p1, :cond_2

    .line 2
    .line 3
    iget v0, p0, Laawh;->e:I

    .line 4
    .line 5
    add-int v1, v0, p1

    .line 6
    .line 7
    if-gez v1, :cond_0

    .line 8
    .line 9
    iget v1, p0, Laawh;->f:I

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
    new-instance p0, Laaya;

    .line 20
    .line 21
    const-string p1, "Protocol message was too large.  May be malicious.  Use CodedInputStream.setSizeLimit() to increase the size limit. If reading multiple messages, consider resetting the counter between each message using CodedInputStream.resetSizeCounter()."

    .line 22
    .line 23
    invoke-direct {p0, p1}, Laaya;-><init>(Ljava/lang/String;)V

    .line 24
    .line 25
    .line 26
    throw p0

    .line 27
    :cond_0
    iget p1, p0, Laawh;->o:I

    .line 28
    .line 29
    if-gt v1, p1, :cond_1

    .line 30
    .line 31
    invoke-direct {p0, v1}, Laawh;->G(I)V

    .line 32
    .line 33
    .line 34
    return p1

    .line 35
    :cond_1
    new-instance p0, Laaya;

    .line 36
    .line 37
    const-string p1, "While parsing a protocol message, the input ended unexpectedly in the middle of a field.  This could mean either that the input has been truncated or that an embedded message misreported its own length."

    .line 38
    .line 39
    invoke-direct {p0, p1}, Laaya;-><init>(Ljava/lang/String;)V

    .line 40
    .line 41
    .line 42
    throw p0

    .line 43
    :cond_2
    new-instance p0, Laaya;

    .line 44
    .line 45
    const-string p1, "CodedInputStream encountered an embedded string or message which claimed to have negative size."

    .line 46
    .line 47
    invoke-direct {p0, p1}, Laaya;-><init>(Ljava/lang/String;)V

    .line 48
    .line 49
    .line 50
    throw p0
.end method

.method public final g()I
    .locals 0

    .line 1
    invoke-virtual {p0}, Laawh;->k()I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    return p0
.end method

.method public final h()I
    .locals 0

    .line 1
    invoke-virtual {p0}, Laawh;->j()I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    return p0
.end method

.method public final i()I
    .locals 0

    .line 1
    invoke-virtual {p0}, Laawh;->k()I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    return p0
.end method

.method public final j()I
    .locals 4

    .line 1
    iget v0, p0, Laawh;->e:I

    .line 2
    .line 3
    iget v1, p0, Laawh;->d:I

    .line 4
    .line 5
    sub-int/2addr v1, v0

    .line 6
    const/4 v2, 0x4

    .line 7
    if-lt v1, v2, :cond_0

    .line 8
    .line 9
    iget-object v1, p0, Laawh;->a:[B

    .line 10
    .line 11
    add-int/lit8 v2, v0, 0x4

    .line 12
    .line 13
    iput v2, p0, Laawh;->e:I

    .line 14
    .line 15
    aget-byte p0, v1, v0

    .line 16
    .line 17
    and-int/lit16 p0, p0, 0xff

    .line 18
    .line 19
    add-int/lit8 v2, v0, 0x1

    .line 20
    .line 21
    aget-byte v2, v1, v2

    .line 22
    .line 23
    and-int/lit16 v2, v2, 0xff

    .line 24
    .line 25
    add-int/lit8 v3, v0, 0x2

    .line 26
    .line 27
    aget-byte v3, v1, v3

    .line 28
    .line 29
    and-int/lit16 v3, v3, 0xff

    .line 30
    .line 31
    add-int/lit8 v0, v0, 0x3

    .line 32
    .line 33
    aget-byte v0, v1, v0

    .line 34
    .line 35
    and-int/lit16 v0, v0, 0xff

    .line 36
    .line 37
    shl-int/lit8 v2, v2, 0x8

    .line 38
    .line 39
    or-int/2addr p0, v2

    .line 40
    shl-int/lit8 v3, v3, 0x10

    .line 41
    .line 42
    or-int/2addr p0, v3

    .line 43
    shl-int/lit8 v0, v0, 0x18

    .line 44
    .line 45
    or-int/2addr p0, v0

    .line 46
    return p0

    .line 47
    :cond_0
    new-instance p0, Laaya;

    .line 48
    .line 49
    const-string v0, "While parsing a protocol message, the input ended unexpectedly in the middle of a field.  This could mean either that the input has been truncated or that an embedded message misreported its own length."

    .line 50
    .line 51
    invoke-direct {p0, v0}, Laaya;-><init>(Ljava/lang/String;)V

    .line 52
    .line 53
    .line 54
    throw p0
.end method

.method public final k()I
    .locals 7

    .line 1
    const-string v0, "While parsing a protocol message, the input ended unexpectedly in the middle of a field.  This could mean either that the input has been truncated or that an embedded message misreported its own length."

    .line 2
    .line 3
    :try_start_0
    iget v1, p0, Laawh;->e:I

    .line 4
    .line 5
    iget-object v2, p0, Laawh;->a:[B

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
    new-instance v1, Laaya;

    .line 97
    .line 98
    const-string v2, "CodedInputStream encountered a malformed varint."

    .line 99
    .line 100
    invoke-direct {v1, v2}, Laaya;-><init>(Ljava/lang/String;)V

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
    iput v3, p0, Laawh;->e:I

    .line 106
    .line 107
    iget v1, p0, Laawh;->d:I

    .line 108
    .line 109
    if-gt v3, v1, :cond_6

    .line 110
    .line 111
    return v4

    .line 112
    :cond_6
    new-instance v1, Laaya;

    .line 113
    .line 114
    invoke-direct {v1, v0}, Laaya;-><init>(Ljava/lang/String;)V

    .line 115
    .line 116
    .line 117
    throw v1
    :try_end_0
    .catch Ljava/lang/IndexOutOfBoundsException; {:try_start_0 .. :try_end_0} :catch_1
    .catch Laaya; {:try_start_0 .. :try_end_0} :catch_0

    .line 118
    :catch_0
    move-exception v1

    .line 119
    iget v2, p0, Laawh;->e:I

    .line 120
    .line 121
    iget p0, p0, Laawh;->d:I

    .line 122
    .line 123
    if-le v2, p0, :cond_7

    .line 124
    .line 125
    new-instance p0, Laaya;

    .line 126
    .line 127
    invoke-direct {p0, v0}, Laaya;-><init>(Ljava/lang/String;)V

    .line 128
    .line 129
    .line 130
    throw p0

    .line 131
    :cond_7
    throw v1

    .line 132
    :catch_1
    new-instance p0, Laaya;

    .line 133
    .line 134
    invoke-direct {p0, v0}, Laaya;-><init>(Ljava/lang/String;)V

    .line 135
    .line 136
    .line 137
    throw p0
.end method

.method public final l()I
    .locals 0

    .line 1
    invoke-virtual {p0}, Laawh;->j()I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    return p0
.end method

.method public final m()I
    .locals 1

    .line 1
    invoke-virtual {p0}, Laawh;->k()I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    ushr-int/lit8 v0, p0, 0x1

    .line 6
    .line 7
    and-int/lit8 p0, p0, 0x1

    .line 8
    .line 9
    neg-int p0, p0

    .line 10
    xor-int/2addr v0, p0

    .line 11
    return v0
.end method

.method public final n()I
    .locals 1

    .line 1
    invoke-virtual {p0}, Laawh;->C()Z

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
    iput v0, p0, Laawh;->m:I

    .line 9
    .line 10
    goto :goto_0

    .line 11
    :cond_0
    invoke-virtual {p0}, Laawh;->k()I

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    iput v0, p0, Laawh;->m:I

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
    new-instance p0, Laaya;

    .line 23
    .line 24
    const-string v0, "Protocol message contained an invalid tag (zero)."

    .line 25
    .line 26
    invoke-direct {p0, v0}, Laaya;-><init>(Ljava/lang/String;)V

    .line 27
    .line 28
    .line 29
    throw p0
.end method

.method public final o()I
    .locals 0

    .line 1
    invoke-virtual {p0}, Laawh;->k()I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    return p0
.end method

.method public final p()J
    .locals 2

    .line 1
    invoke-virtual {p0}, Laawh;->r()J

    .line 2
    .line 3
    .line 4
    move-result-wide v0

    .line 5
    return-wide v0
.end method

.method public final q()J
    .locals 2

    .line 1
    invoke-virtual {p0}, Laawh;->s()J

    .line 2
    .line 3
    .line 4
    move-result-wide v0

    .line 5
    return-wide v0
.end method

.method public final r()J
    .locals 18

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget v1, v0, Laawh;->e:I

    .line 4
    .line 5
    iget v2, v0, Laawh;->d:I

    .line 6
    .line 7
    sub-int/2addr v2, v1

    .line 8
    const/16 v3, 0x8

    .line 9
    .line 10
    if-lt v2, v3, :cond_0

    .line 11
    .line 12
    iget-object v2, v0, Laawh;->a:[B

    .line 13
    .line 14
    add-int/lit8 v4, v1, 0x8

    .line 15
    .line 16
    iput v4, v0, Laawh;->e:I

    .line 17
    .line 18
    aget-byte v0, v2, v1

    .line 19
    .line 20
    int-to-long v4, v0

    .line 21
    add-int/lit8 v0, v1, 0x1

    .line 22
    .line 23
    aget-byte v0, v2, v0

    .line 24
    .line 25
    int-to-long v6, v0

    .line 26
    const-wide/16 v8, 0xff

    .line 27
    .line 28
    and-long/2addr v6, v8

    .line 29
    and-long/2addr v4, v8

    .line 30
    shl-long/2addr v6, v3

    .line 31
    add-int/lit8 v0, v1, 0x2

    .line 32
    .line 33
    aget-byte v0, v2, v0

    .line 34
    .line 35
    int-to-long v10, v0

    .line 36
    add-int/lit8 v0, v1, 0x3

    .line 37
    .line 38
    aget-byte v0, v2, v0

    .line 39
    .line 40
    int-to-long v12, v0

    .line 41
    add-int/lit8 v0, v1, 0x4

    .line 42
    .line 43
    aget-byte v0, v2, v0

    .line 44
    .line 45
    int-to-long v14, v0

    .line 46
    add-int/lit8 v0, v1, 0x5

    .line 47
    .line 48
    aget-byte v0, v2, v0

    .line 49
    .line 50
    move-wide/from16 v16, v8

    .line 51
    .line 52
    int-to-long v8, v0

    .line 53
    add-int/lit8 v0, v1, 0x6

    .line 54
    .line 55
    aget-byte v0, v2, v0

    .line 56
    .line 57
    move v3, v1

    .line 58
    int-to-long v0, v0

    .line 59
    add-int/lit8 v3, v3, 0x7

    .line 60
    .line 61
    aget-byte v2, v2, v3

    .line 62
    .line 63
    int-to-long v2, v2

    .line 64
    and-long v10, v10, v16

    .line 65
    .line 66
    or-long/2addr v4, v6

    .line 67
    and-long v12, v12, v16

    .line 68
    .line 69
    const/16 v6, 0x10

    .line 70
    .line 71
    shl-long/2addr v10, v6

    .line 72
    or-long/2addr v4, v10

    .line 73
    and-long v14, v14, v16

    .line 74
    .line 75
    const/16 v6, 0x18

    .line 76
    .line 77
    shl-long/2addr v12, v6

    .line 78
    or-long/2addr v4, v12

    .line 79
    and-long v8, v8, v16

    .line 80
    .line 81
    const/16 v6, 0x20

    .line 82
    .line 83
    shl-long/2addr v14, v6

    .line 84
    or-long/2addr v4, v14

    .line 85
    and-long v0, v0, v16

    .line 86
    .line 87
    const/16 v6, 0x28

    .line 88
    .line 89
    shl-long/2addr v8, v6

    .line 90
    or-long/2addr v4, v8

    .line 91
    and-long v2, v2, v16

    .line 92
    .line 93
    const/16 v6, 0x30

    .line 94
    .line 95
    shl-long/2addr v0, v6

    .line 96
    or-long/2addr v4, v0

    .line 97
    const/16 v0, 0x38

    .line 98
    .line 99
    shl-long/2addr v2, v0

    .line 100
    or-long/2addr v4, v2

    .line 101
    return-wide v4

    .line 102
    :cond_0
    new-instance v0, Laaya;

    .line 103
    .line 104
    const-string v1, "While parsing a protocol message, the input ended unexpectedly in the middle of a field.  This could mean either that the input has been truncated or that an embedded message misreported its own length."

    .line 105
    .line 106
    invoke-direct {v0, v1}, Laaya;-><init>(Ljava/lang/String;)V

    .line 107
    .line 108
    .line 109
    throw v0
.end method

.method public final s()J
    .locals 11

    .line 1
    iget v0, p0, Laawh;->e:I

    .line 2
    .line 3
    iget v1, p0, Laawh;->d:I

    .line 4
    .line 5
    const-wide/16 v2, 0x0

    .line 6
    .line 7
    if-eq v1, v0, :cond_9

    .line 8
    .line 9
    iget-object v4, p0, Laawh;->a:[B

    .line 10
    .line 11
    add-int/lit8 v5, v0, 0x1

    .line 12
    .line 13
    aget-byte v6, v4, v0

    .line 14
    .line 15
    if-ltz v6, :cond_0

    .line 16
    .line 17
    iput v5, p0, Laawh;->e:I

    .line 18
    .line 19
    int-to-long v0, v6

    .line 20
    return-wide v0

    .line 21
    :cond_0
    sub-int/2addr v1, v5

    .line 22
    const/16 v7, 0x9

    .line 23
    .line 24
    if-lt v1, v7, :cond_9

    .line 25
    .line 26
    add-int/lit8 v1, v0, 0x2

    .line 27
    .line 28
    aget-byte v5, v4, v5

    .line 29
    .line 30
    shl-int/lit8 v5, v5, 0x7

    .line 31
    .line 32
    xor-int/2addr v6, v5

    .line 33
    if-gez v6, :cond_1

    .line 34
    .line 35
    xor-int/lit8 v6, v6, -0x80

    .line 36
    .line 37
    goto :goto_0

    .line 38
    :cond_1
    add-int/lit8 v5, v0, 0x3

    .line 39
    .line 40
    aget-byte v1, v4, v1

    .line 41
    .line 42
    shl-int/lit8 v1, v1, 0xe

    .line 43
    .line 44
    xor-int/2addr v6, v1

    .line 45
    if-ltz v6, :cond_2

    .line 46
    .line 47
    xor-int/lit16 v6, v6, 0x3f80

    .line 48
    .line 49
    int-to-long v0, v6

    .line 50
    goto/16 :goto_4

    .line 51
    .line 52
    :cond_2
    add-int/lit8 v1, v0, 0x4

    .line 53
    .line 54
    aget-byte v5, v4, v5

    .line 55
    .line 56
    shl-int/lit8 v5, v5, 0x15

    .line 57
    .line 58
    xor-int/2addr v6, v5

    .line 59
    if-gez v6, :cond_3

    .line 60
    .line 61
    const v0, -0x1fc080

    .line 62
    .line 63
    .line 64
    xor-int/2addr v6, v0

    .line 65
    :goto_0
    int-to-long v2, v6

    .line 66
    move v5, v1

    .line 67
    move-wide v0, v2

    .line 68
    goto/16 :goto_4

    .line 69
    .line 70
    :cond_3
    add-int/lit8 v5, v0, 0x5

    .line 71
    .line 72
    aget-byte v1, v4, v1

    .line 73
    .line 74
    int-to-long v7, v1

    .line 75
    int-to-long v9, v6

    .line 76
    const/16 v1, 0x1c

    .line 77
    .line 78
    shl-long/2addr v7, v1

    .line 79
    xor-long/2addr v9, v7

    .line 80
    cmp-long v1, v9, v2

    .line 81
    .line 82
    if-ltz v1, :cond_4

    .line 83
    .line 84
    const-wide/32 v0, 0xfe03f80

    .line 85
    .line 86
    .line 87
    goto :goto_2

    .line 88
    :cond_4
    add-int/lit8 v1, v0, 0x6

    .line 89
    .line 90
    aget-byte v5, v4, v5

    .line 91
    .line 92
    int-to-long v5, v5

    .line 93
    const/16 v7, 0x23

    .line 94
    .line 95
    shl-long/2addr v5, v7

    .line 96
    xor-long/2addr v9, v5

    .line 97
    cmp-long v5, v9, v2

    .line 98
    .line 99
    if-gez v5, :cond_5

    .line 100
    .line 101
    const-wide v2, -0x7f01fc080L

    .line 102
    .line 103
    .line 104
    .line 105
    .line 106
    goto :goto_1

    .line 107
    :cond_5
    add-int/lit8 v5, v0, 0x7

    .line 108
    .line 109
    aget-byte v1, v4, v1

    .line 110
    .line 111
    int-to-long v6, v1

    .line 112
    const/16 v1, 0x2a

    .line 113
    .line 114
    shl-long/2addr v6, v1

    .line 115
    xor-long/2addr v9, v6

    .line 116
    cmp-long v1, v9, v2

    .line 117
    .line 118
    if-ltz v1, :cond_6

    .line 119
    .line 120
    const-wide v0, 0x3f80fe03f80L

    .line 121
    .line 122
    .line 123
    .line 124
    .line 125
    goto :goto_2

    .line 126
    :cond_6
    add-int/lit8 v1, v0, 0x8

    .line 127
    .line 128
    aget-byte v5, v4, v5

    .line 129
    .line 130
    int-to-long v5, v5

    .line 131
    const/16 v7, 0x31

    .line 132
    .line 133
    shl-long/2addr v5, v7

    .line 134
    xor-long/2addr v9, v5

    .line 135
    cmp-long v5, v9, v2

    .line 136
    .line 137
    if-gez v5, :cond_7

    .line 138
    .line 139
    const-wide v2, -0x1fc07f01fc080L

    .line 140
    .line 141
    .line 142
    .line 143
    .line 144
    :goto_1
    xor-long/2addr v9, v2

    .line 145
    move v5, v1

    .line 146
    goto :goto_3

    .line 147
    :cond_7
    add-int/lit8 v5, v0, 0x9

    .line 148
    .line 149
    aget-byte v1, v4, v1

    .line 150
    .line 151
    int-to-long v6, v1

    .line 152
    const/16 v1, 0x38

    .line 153
    .line 154
    shl-long/2addr v6, v1

    .line 155
    xor-long/2addr v9, v6

    .line 156
    cmp-long v1, v9, v2

    .line 157
    .line 158
    if-ltz v1, :cond_8

    .line 159
    .line 160
    const-wide v0, 0xfe03f80fe03f80L

    .line 161
    .line 162
    .line 163
    .line 164
    .line 165
    :goto_2
    xor-long/2addr v9, v0

    .line 166
    goto :goto_3

    .line 167
    :cond_8
    aget-byte v1, v4, v5

    .line 168
    .line 169
    int-to-long v4, v1

    .line 170
    const/16 v6, 0x3f

    .line 171
    .line 172
    shl-long/2addr v4, v6

    .line 173
    xor-long/2addr v9, v4

    .line 174
    cmp-long v4, v9, v2

    .line 175
    .line 176
    if-ltz v4, :cond_9

    .line 177
    .line 178
    add-int/lit8 v0, v0, 0xa

    .line 179
    .line 180
    if-ltz v1, :cond_9

    .line 181
    .line 182
    const-wide v1, -0x7f01fc07f01fc080L    # -6.838959413692434E-304

    .line 183
    .line 184
    .line 185
    .line 186
    .line 187
    xor-long/2addr v9, v1

    .line 188
    move v5, v0

    .line 189
    :goto_3
    move-wide v0, v9

    .line 190
    :goto_4
    iput v5, p0, Laawh;->e:I

    .line 191
    .line 192
    goto :goto_6

    .line 193
    :cond_9
    const/4 v0, 0x0

    .line 194
    :goto_5
    const/16 v1, 0x40

    .line 195
    .line 196
    if-ge v0, v1, :cond_b

    .line 197
    .line 198
    invoke-virtual {p0}, Laawh;->a()B

    .line 199
    .line 200
    .line 201
    move-result v1

    .line 202
    and-int/lit8 v4, v1, 0x7f

    .line 203
    .line 204
    int-to-long v4, v4

    .line 205
    shl-long/2addr v4, v0

    .line 206
    or-long/2addr v2, v4

    .line 207
    and-int/lit16 v1, v1, 0x80

    .line 208
    .line 209
    if-nez v1, :cond_a

    .line 210
    .line 211
    move-wide v0, v2

    .line 212
    :goto_6
    return-wide v0

    .line 213
    :cond_a
    add-int/lit8 v0, v0, 0x7

    .line 214
    .line 215
    goto :goto_5

    .line 216
    :cond_b
    new-instance p0, Laaya;

    .line 217
    .line 218
    const-string v0, "CodedInputStream encountered a malformed varint."

    .line 219
    .line 220
    invoke-direct {p0, v0}, Laaya;-><init>(Ljava/lang/String;)V

    .line 221
    .line 222
    .line 223
    throw p0
.end method

.method public final t()J
    .locals 2

    .line 1
    invoke-virtual {p0}, Laawh;->r()J

    .line 2
    .line 3
    .line 4
    move-result-wide v0

    .line 5
    return-wide v0
.end method

.method public final u()J
    .locals 6

    .line 1
    invoke-virtual {p0}, Laawh;->s()J

    .line 2
    .line 3
    .line 4
    move-result-wide v0

    .line 5
    const/4 p0, 0x1

    .line 6
    ushr-long v2, v0, p0

    .line 7
    .line 8
    const-wide/16 v4, 0x1

    .line 9
    .line 10
    and-long/2addr v0, v4

    .line 11
    neg-long v0, v0

    .line 12
    xor-long/2addr v2, v0

    .line 13
    return-wide v2
.end method

.method public final v()J
    .locals 2

    .line 1
    invoke-virtual {p0}, Laawh;->s()J

    .line 2
    .line 3
    .line 4
    move-result-wide v0

    .line 5
    return-wide v0
.end method

.method public final w()Laawg;
    .locals 4

    .line 1
    invoke-virtual {p0}, Laawh;->k()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-lez v0, :cond_1

    .line 6
    .line 7
    iget v1, p0, Laawh;->d:I

    .line 8
    .line 9
    iget v2, p0, Laawh;->e:I

    .line 10
    .line 11
    sub-int/2addr v1, v2

    .line 12
    if-gt v0, v1, :cond_1

    .line 13
    .line 14
    iget-boolean v1, p0, Laawh;->c:Z

    .line 15
    .line 16
    if-eqz v1, :cond_0

    .line 17
    .line 18
    iget-boolean v1, p0, Laawh;->n:Z

    .line 19
    .line 20
    if-eqz v1, :cond_0

    .line 21
    .line 22
    iget-object v1, p0, Laawh;->a:[B

    .line 23
    .line 24
    sget-object v3, Laawg;->d:Laawg;

    .line 25
    .line 26
    new-instance v3, Laawb;

    .line 27
    .line 28
    invoke-direct {v3, v1, v2, v0}, Laawb;-><init>([BII)V

    .line 29
    .line 30
    .line 31
    goto :goto_0

    .line 32
    :cond_0
    iget-object v1, p0, Laawh;->a:[B

    .line 33
    .line 34
    invoke-static {v1, v2, v0}, Laawg;->B([BII)Laawg;

    .line 35
    .line 36
    .line 37
    move-result-object v3

    .line 38
    :goto_0
    iget v1, p0, Laawh;->e:I

    .line 39
    .line 40
    add-int/2addr v1, v0

    .line 41
    iput v1, p0, Laawh;->e:I

    .line 42
    .line 43
    goto :goto_2

    .line 44
    :cond_1
    if-nez v0, :cond_2

    .line 45
    .line 46
    sget-object v3, Laawg;->d:Laawg;

    .line 47
    .line 48
    goto :goto_2

    .line 49
    :cond_2
    if-lez v0, :cond_4

    .line 50
    .line 51
    iget v1, p0, Laawh;->d:I

    .line 52
    .line 53
    iget v2, p0, Laawh;->e:I

    .line 54
    .line 55
    sub-int/2addr v1, v2

    .line 56
    if-gt v0, v1, :cond_3

    .line 57
    .line 58
    add-int/2addr v0, v2

    .line 59
    iput v0, p0, Laawh;->e:I

    .line 60
    .line 61
    iget-object p0, p0, Laawh;->a:[B

    .line 62
    .line 63
    invoke-static {p0, v2, v0}, Ljava/util/Arrays;->copyOfRange([BII)[B

    .line 64
    .line 65
    .line 66
    move-result-object p0

    .line 67
    goto :goto_1

    .line 68
    :cond_3
    new-instance p0, Laaya;

    .line 69
    .line 70
    const-string v0, "While parsing a protocol message, the input ended unexpectedly in the middle of a field.  This could mean either that the input has been truncated or that an embedded message misreported its own length."

    .line 71
    .line 72
    invoke-direct {p0, v0}, Laaya;-><init>(Ljava/lang/String;)V

    .line 73
    .line 74
    .line 75
    throw p0

    .line 76
    :cond_4
    if-nez v0, :cond_5

    .line 77
    .line 78
    sget-object p0, Laaxv;->a:[B

    .line 79
    .line 80
    :goto_1
    invoke-static {p0}, Laawg;->D([B)Laawg;

    .line 81
    .line 82
    .line 83
    move-result-object v3

    .line 84
    :goto_2
    return-object v3

    .line 85
    :cond_5
    new-instance p0, Laaya;

    .line 86
    .line 87
    const-string v0, "CodedInputStream encountered an embedded string or message which claimed to have negative size."

    .line 88
    .line 89
    invoke-direct {p0, v0}, Laaya;-><init>(Ljava/lang/String;)V

    .line 90
    .line 91
    .line 92
    throw p0
.end method

.method public final x()Ljava/lang/String;
    .locals 5

    .line 1
    invoke-virtual {p0}, Laawh;->k()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-lez v0, :cond_0

    .line 6
    .line 7
    iget v1, p0, Laawh;->d:I

    .line 8
    .line 9
    iget v2, p0, Laawh;->e:I

    .line 10
    .line 11
    sub-int/2addr v1, v2

    .line 12
    if-gt v0, v1, :cond_0

    .line 13
    .line 14
    iget-object v1, p0, Laawh;->a:[B

    .line 15
    .line 16
    new-instance v3, Ljava/lang/String;

    .line 17
    .line 18
    sget-object v4, Ljava/nio/charset/StandardCharsets;->UTF_8:Ljava/nio/charset/Charset;

    .line 19
    .line 20
    invoke-direct {v3, v1, v2, v0, v4}, Ljava/lang/String;-><init>([BIILjava/nio/charset/Charset;)V

    .line 21
    .line 22
    .line 23
    iget v1, p0, Laawh;->e:I

    .line 24
    .line 25
    add-int/2addr v1, v0

    .line 26
    iput v1, p0, Laawh;->e:I

    .line 27
    .line 28
    goto :goto_0

    .line 29
    :cond_0
    if-nez v0, :cond_1

    .line 30
    .line 31
    const-string v3, ""

    .line 32
    .line 33
    :goto_0
    return-object v3

    .line 34
    :cond_1
    if-gez v0, :cond_2

    .line 35
    .line 36
    new-instance p0, Laaya;

    .line 37
    .line 38
    const-string v0, "CodedInputStream encountered an embedded string or message which claimed to have negative size."

    .line 39
    .line 40
    invoke-direct {p0, v0}, Laaya;-><init>(Ljava/lang/String;)V

    .line 41
    .line 42
    .line 43
    throw p0

    .line 44
    :cond_2
    new-instance p0, Laaya;

    .line 45
    .line 46
    const-string v0, "While parsing a protocol message, the input ended unexpectedly in the middle of a field.  This could mean either that the input has been truncated or that an embedded message misreported its own length."

    .line 47
    .line 48
    invoke-direct {p0, v0}, Laaya;-><init>(Ljava/lang/String;)V

    .line 49
    .line 50
    .line 51
    throw p0
.end method

.method public final y()Ljava/lang/String;
    .locals 3

    .line 1
    invoke-virtual {p0}, Laawh;->k()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-lez v0, :cond_0

    .line 6
    .line 7
    iget v1, p0, Laawh;->d:I

    .line 8
    .line 9
    iget v2, p0, Laawh;->e:I

    .line 10
    .line 11
    sub-int/2addr v1, v2

    .line 12
    if-gt v0, v1, :cond_0

    .line 13
    .line 14
    iget-object v1, p0, Laawh;->a:[B

    .line 15
    .line 16
    invoke-static {v1, v2, v0}, Lzwz;->o([BII)Ljava/lang/String;

    .line 17
    .line 18
    .line 19
    move-result-object v1

    .line 20
    iget v2, p0, Laawh;->e:I

    .line 21
    .line 22
    add-int/2addr v2, v0

    .line 23
    iput v2, p0, Laawh;->e:I

    .line 24
    .line 25
    goto :goto_0

    .line 26
    :cond_0
    if-nez v0, :cond_1

    .line 27
    .line 28
    const-string v1, ""

    .line 29
    .line 30
    :goto_0
    return-object v1

    .line 31
    :cond_1
    if-gtz v0, :cond_2

    .line 32
    .line 33
    new-instance p0, Laaya;

    .line 34
    .line 35
    const-string v0, "CodedInputStream encountered an embedded string or message which claimed to have negative size."

    .line 36
    .line 37
    invoke-direct {p0, v0}, Laaya;-><init>(Ljava/lang/String;)V

    .line 38
    .line 39
    .line 40
    throw p0

    .line 41
    :cond_2
    new-instance p0, Laaya;

    .line 42
    .line 43
    const-string v0, "While parsing a protocol message, the input ended unexpectedly in the middle of a field.  This could mean either that the input has been truncated or that an embedded message misreported its own length."

    .line 44
    .line 45
    invoke-direct {p0, v0}, Laaya;-><init>(Ljava/lang/String;)V

    .line 46
    .line 47
    .line 48
    throw p0
.end method

.method public final z(I)V
    .locals 0

    .line 1
    iget p0, p0, Laawh;->m:I

    .line 2
    .line 3
    if-ne p0, p1, :cond_0

    .line 4
    .line 5
    return-void

    .line 6
    :cond_0
    new-instance p0, Laaya;

    .line 7
    .line 8
    const-string p1, "Protocol message end-group tag did not match expected tag."

    .line 9
    .line 10
    invoke-direct {p0, p1}, Laaya;-><init>(Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    throw p0
.end method
