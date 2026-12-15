.class public final Laawl;
.super Laawo;
.source "PG"


# instance fields
.field private final b:[B

.field private final c:I

.field private d:I


# direct methods
.method public constructor <init>([BII)V
    .locals 4

    .line 1
    invoke-direct {p0}, Laawo;-><init>()V

    .line 2
    .line 3
    .line 4
    if-eqz p1, :cond_1

    .line 5
    .line 6
    or-int v0, p2, p3

    .line 7
    .line 8
    add-int v1, p2, p3

    .line 9
    .line 10
    array-length v2, p1

    .line 11
    sub-int v3, v2, v1

    .line 12
    .line 13
    or-int/2addr v0, v3

    .line 14
    if-ltz v0, :cond_0

    .line 15
    .line 16
    iput-object p1, p0, Laawl;->b:[B

    .line 17
    .line 18
    iput p2, p0, Laawl;->d:I

    .line 19
    .line 20
    iput v1, p0, Laawl;->c:I

    .line 21
    .line 22
    return-void

    .line 23
    :cond_0
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 24
    .line 25
    sget-object p1, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 26
    .line 27
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    const/4 v1, 0x3

    .line 32
    new-array v1, v1, [Ljava/lang/Object;

    .line 33
    .line 34
    const/4 v2, 0x0

    .line 35
    aput-object v0, v1, v2

    .line 36
    .line 37
    invoke-static {p2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 38
    .line 39
    .line 40
    move-result-object p2

    .line 41
    const/4 v0, 0x1

    .line 42
    aput-object p2, v1, v0

    .line 43
    .line 44
    invoke-static {p3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 45
    .line 46
    .line 47
    move-result-object p2

    .line 48
    const/4 p3, 0x2

    .line 49
    aput-object p2, v1, p3

    .line 50
    .line 51
    const-string p2, "Array range is invalid. Buffer.length=%d, offset=%d, length=%d"

    .line 52
    .line 53
    invoke-static {p1, p2, v1}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 54
    .line 55
    .line 56
    move-result-object p1

    .line 57
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 58
    .line 59
    .line 60
    throw p0

    .line 61
    :cond_1
    new-instance p0, Ljava/lang/NullPointerException;

    .line 62
    .line 63
    const-string p1, "buffer"

    .line 64
    .line 65
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 66
    .line 67
    .line 68
    throw p0
.end method


# virtual methods
.method public final a([BII)V
    .locals 0

    .line 1
    invoke-virtual {p0, p1, p2, p3}, Laawl;->e([BII)V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public final b()I
    .locals 1

    .line 1
    iget v0, p0, Laawl;->c:I

    .line 2
    .line 3
    iget p0, p0, Laawl;->d:I

    .line 4
    .line 5
    sub-int/2addr v0, p0

    .line 6
    return v0
.end method

.method public final c()V
    .locals 0

    .line 1
    return-void
.end method

.method public final d(B)V
    .locals 3

    .line 1
    iget v0, p0, Laawl;->d:I

    .line 2
    .line 3
    :try_start_0
    iget-object v1, p0, Laawl;->b:[B
    :try_end_0
    .catch Ljava/lang/IndexOutOfBoundsException; {:try_start_0 .. :try_end_0} :catch_1

    .line 4
    .line 5
    add-int/lit8 v2, v0, 0x1

    .line 6
    .line 7
    :try_start_1
    aput-byte p1, v1, v0
    :try_end_1
    .catch Ljava/lang/IndexOutOfBoundsException; {:try_start_1 .. :try_end_1} :catch_0

    .line 8
    .line 9
    iput v2, p0, Laawl;->d:I

    .line 10
    .line 11
    return-void

    .line 12
    :catch_0
    move-exception p1

    .line 13
    move v0, v2

    .line 14
    goto :goto_0

    .line 15
    :catch_1
    move-exception p1

    .line 16
    :goto_0
    iget p0, p0, Laawl;->c:I

    .line 17
    .line 18
    new-instance v1, Laawm;

    .line 19
    .line 20
    const/4 v2, 0x1

    .line 21
    invoke-direct {v1, v0, p0, v2, p1}, Laawm;-><init>(IIILjava/lang/Throwable;)V

    .line 22
    .line 23
    .line 24
    throw v1
.end method

.method public final e([BII)V
    .locals 2

    .line 1
    :try_start_0
    iget-object v0, p0, Laawl;->b:[B

    .line 2
    .line 3
    iget v1, p0, Laawl;->d:I

    .line 4
    .line 5
    invoke-static {p1, p2, v0, v1, p3}, Ljava/lang/System;->arraycopy(Ljava/lang/Object;ILjava/lang/Object;II)V
    :try_end_0
    .catch Ljava/lang/IndexOutOfBoundsException; {:try_start_0 .. :try_end_0} :catch_0

    .line 6
    .line 7
    .line 8
    iget p1, p0, Laawl;->d:I

    .line 9
    .line 10
    add-int/2addr p1, p3

    .line 11
    iput p1, p0, Laawl;->d:I

    .line 12
    .line 13
    return-void

    .line 14
    :catch_0
    move-exception p1

    .line 15
    new-instance p2, Laawm;

    .line 16
    .line 17
    iget v0, p0, Laawl;->d:I

    .line 18
    .line 19
    iget p0, p0, Laawl;->c:I

    .line 20
    .line 21
    invoke-direct {p2, v0, p0, p3, p1}, Laawm;-><init>(IIILjava/lang/Throwable;)V

    .line 22
    .line 23
    .line 24
    throw p2
.end method

.method public final f(IZ)V
    .locals 0

    .line 1
    shl-int/lit8 p1, p1, 0x3

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Laawl;->v(I)V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0, p2}, Laawl;->d(B)V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public final g(ILaawg;)V
    .locals 0

    .line 1
    shl-int/lit8 p1, p1, 0x3

    .line 2
    .line 3
    or-int/lit8 p1, p1, 0x2

    .line 4
    .line 5
    invoke-virtual {p0, p1}, Laawl;->v(I)V

    .line 6
    .line 7
    .line 8
    invoke-virtual {p0, p2}, Laawl;->h(Laawg;)V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public final h(Laawg;)V
    .locals 1

    .line 1
    invoke-virtual {p1}, Laawg;->c()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    invoke-virtual {p0, v0}, Laawl;->v(I)V

    .line 6
    .line 7
    .line 8
    invoke-virtual {p1, p0}, Laawg;->l(Laavy;)V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public final i(II)V
    .locals 0

    .line 1
    shl-int/lit8 p1, p1, 0x3

    .line 2
    .line 3
    or-int/lit8 p1, p1, 0x5

    .line 4
    .line 5
    invoke-virtual {p0, p1}, Laawl;->v(I)V

    .line 6
    .line 7
    .line 8
    invoke-virtual {p0, p2}, Laawl;->j(I)V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public final j(I)V
    .locals 5

    .line 1
    iget v0, p0, Laawl;->d:I

    .line 2
    .line 3
    const/4 v1, 0x4

    .line 4
    :try_start_0
    iget-object v2, p0, Laawl;->b:[B

    .line 5
    .line 6
    int-to-byte v3, p1

    .line 7
    aput-byte v3, v2, v0

    .line 8
    .line 9
    add-int/lit8 v3, v0, 0x1

    .line 10
    .line 11
    shr-int/lit8 v4, p1, 0x8

    .line 12
    .line 13
    int-to-byte v4, v4

    .line 14
    aput-byte v4, v2, v3

    .line 15
    .line 16
    add-int/lit8 v3, v0, 0x2

    .line 17
    .line 18
    shr-int/lit8 v4, p1, 0x10

    .line 19
    .line 20
    int-to-byte v4, v4

    .line 21
    aput-byte v4, v2, v3

    .line 22
    .line 23
    add-int/lit8 v3, v0, 0x3

    .line 24
    .line 25
    shr-int/lit8 p1, p1, 0x18

    .line 26
    .line 27
    int-to-byte p1, p1

    .line 28
    aput-byte p1, v2, v3
    :try_end_0
    .catch Ljava/lang/IndexOutOfBoundsException; {:try_start_0 .. :try_end_0} :catch_0

    .line 29
    .line 30
    add-int/2addr v0, v1

    .line 31
    iput v0, p0, Laawl;->d:I

    .line 32
    .line 33
    return-void

    .line 34
    :catch_0
    move-exception p1

    .line 35
    iget p0, p0, Laawl;->c:I

    .line 36
    .line 37
    new-instance v2, Laawm;

    .line 38
    .line 39
    invoke-direct {v2, v0, p0, v1, p1}, Laawm;-><init>(IIILjava/lang/Throwable;)V

    .line 40
    .line 41
    .line 42
    throw v2
.end method

.method public final k(IJ)V
    .locals 0

    .line 1
    shl-int/lit8 p1, p1, 0x3

    .line 2
    .line 3
    or-int/lit8 p1, p1, 0x1

    .line 4
    .line 5
    invoke-virtual {p0, p1}, Laawl;->v(I)V

    .line 6
    .line 7
    .line 8
    invoke-virtual {p0, p2, p3}, Laawl;->l(J)V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public final l(J)V
    .locals 6

    .line 1
    iget v0, p0, Laawl;->d:I

    .line 2
    .line 3
    const/16 v1, 0x8

    .line 4
    .line 5
    :try_start_0
    iget-object v2, p0, Laawl;->b:[B

    .line 6
    .line 7
    long-to-int v3, p1

    .line 8
    int-to-byte v3, v3

    .line 9
    aput-byte v3, v2, v0

    .line 10
    .line 11
    add-int/lit8 v3, v0, 0x1

    .line 12
    .line 13
    shr-long v4, p1, v1

    .line 14
    .line 15
    long-to-int v4, v4

    .line 16
    int-to-byte v4, v4

    .line 17
    aput-byte v4, v2, v3

    .line 18
    .line 19
    add-int/lit8 v3, v0, 0x2

    .line 20
    .line 21
    const/16 v4, 0x10

    .line 22
    .line 23
    shr-long v4, p1, v4

    .line 24
    .line 25
    long-to-int v4, v4

    .line 26
    int-to-byte v4, v4

    .line 27
    aput-byte v4, v2, v3

    .line 28
    .line 29
    add-int/lit8 v3, v0, 0x3

    .line 30
    .line 31
    const/16 v4, 0x18

    .line 32
    .line 33
    shr-long v4, p1, v4

    .line 34
    .line 35
    long-to-int v4, v4

    .line 36
    int-to-byte v4, v4

    .line 37
    aput-byte v4, v2, v3

    .line 38
    .line 39
    add-int/lit8 v3, v0, 0x4

    .line 40
    .line 41
    const/16 v4, 0x20

    .line 42
    .line 43
    shr-long v4, p1, v4

    .line 44
    .line 45
    long-to-int v4, v4

    .line 46
    int-to-byte v4, v4

    .line 47
    aput-byte v4, v2, v3

    .line 48
    .line 49
    add-int/lit8 v3, v0, 0x5

    .line 50
    .line 51
    const/16 v4, 0x28

    .line 52
    .line 53
    shr-long v4, p1, v4

    .line 54
    .line 55
    long-to-int v4, v4

    .line 56
    int-to-byte v4, v4

    .line 57
    aput-byte v4, v2, v3

    .line 58
    .line 59
    add-int/lit8 v3, v0, 0x6

    .line 60
    .line 61
    const/16 v4, 0x30

    .line 62
    .line 63
    shr-long v4, p1, v4

    .line 64
    .line 65
    long-to-int v4, v4

    .line 66
    int-to-byte v4, v4

    .line 67
    aput-byte v4, v2, v3

    .line 68
    .line 69
    add-int/lit8 v3, v0, 0x7

    .line 70
    .line 71
    const/16 v4, 0x38

    .line 72
    .line 73
    shr-long/2addr p1, v4

    .line 74
    long-to-int p1, p1

    .line 75
    int-to-byte p1, p1

    .line 76
    aput-byte p1, v2, v3
    :try_end_0
    .catch Ljava/lang/IndexOutOfBoundsException; {:try_start_0 .. :try_end_0} :catch_0

    .line 77
    .line 78
    add-int/2addr v0, v1

    .line 79
    iput v0, p0, Laawl;->d:I

    .line 80
    .line 81
    return-void

    .line 82
    :catch_0
    move-exception p1

    .line 83
    iget p0, p0, Laawl;->c:I

    .line 84
    .line 85
    new-instance p2, Laawm;

    .line 86
    .line 87
    invoke-direct {p2, v0, p0, v1, p1}, Laawm;-><init>(IIILjava/lang/Throwable;)V

    .line 88
    .line 89
    .line 90
    throw p2
.end method

.method public final m(II)V
    .locals 0

    .line 1
    shl-int/lit8 p1, p1, 0x3

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Laawl;->v(I)V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0, p2}, Laawl;->n(I)V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public final n(I)V
    .locals 8

    .line 1
    if-ltz p1, :cond_0

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Laawl;->v(I)V

    .line 4
    .line 5
    .line 6
    goto :goto_0

    .line 7
    :cond_0
    iget v0, p0, Laawl;->d:I

    .line 8
    .line 9
    :try_start_0
    iget-object v1, p0, Laawl;->b:[B
    :try_end_0
    .catch Ljava/lang/IndexOutOfBoundsException; {:try_start_0 .. :try_end_0} :catch_3

    .line 10
    .line 11
    int-to-long v2, p1

    .line 12
    add-int/lit8 p1, v0, 0x1

    .line 13
    .line 14
    long-to-int v4, v2

    .line 15
    or-int/lit16 v4, v4, 0x80

    .line 16
    .line 17
    int-to-byte v4, v4

    .line 18
    :try_start_1
    aput-byte v4, v1, v0
    :try_end_1
    .catch Ljava/lang/IndexOutOfBoundsException; {:try_start_1 .. :try_end_1} :catch_2

    .line 19
    .line 20
    add-int/lit8 v4, v0, 0x2

    .line 21
    .line 22
    const/4 v5, 0x7

    .line 23
    ushr-long v5, v2, v5

    .line 24
    .line 25
    long-to-int v5, v5

    .line 26
    or-int/lit16 v5, v5, 0x80

    .line 27
    .line 28
    int-to-byte v5, v5

    .line 29
    :try_start_2
    aput-byte v5, v1, p1
    :try_end_2
    .catch Ljava/lang/IndexOutOfBoundsException; {:try_start_2 .. :try_end_2} :catch_1

    .line 30
    .line 31
    add-int/lit8 p1, v0, 0x3

    .line 32
    .line 33
    const/16 v5, 0xe

    .line 34
    .line 35
    ushr-long v5, v2, v5

    .line 36
    .line 37
    long-to-int v5, v5

    .line 38
    or-int/lit16 v5, v5, 0x80

    .line 39
    .line 40
    int-to-byte v5, v5

    .line 41
    :try_start_3
    aput-byte v5, v1, v4
    :try_end_3
    .catch Ljava/lang/IndexOutOfBoundsException; {:try_start_3 .. :try_end_3} :catch_2

    .line 42
    .line 43
    add-int/lit8 v4, v0, 0x4

    .line 44
    .line 45
    const/16 v5, 0x15

    .line 46
    .line 47
    ushr-long v5, v2, v5

    .line 48
    .line 49
    long-to-int v5, v5

    .line 50
    or-int/lit16 v5, v5, 0x80

    .line 51
    .line 52
    int-to-byte v5, v5

    .line 53
    :try_start_4
    aput-byte v5, v1, p1
    :try_end_4
    .catch Ljava/lang/IndexOutOfBoundsException; {:try_start_4 .. :try_end_4} :catch_1

    .line 54
    .line 55
    add-int/lit8 p1, v0, 0x5

    .line 56
    .line 57
    const/16 v5, 0x1c

    .line 58
    .line 59
    ushr-long/2addr v2, v5

    .line 60
    long-to-int v2, v2

    .line 61
    or-int/lit16 v2, v2, 0x80

    .line 62
    .line 63
    int-to-byte v2, v2

    .line 64
    :try_start_5
    aput-byte v2, v1, v4
    :try_end_5
    .catch Ljava/lang/IndexOutOfBoundsException; {:try_start_5 .. :try_end_5} :catch_2

    .line 65
    .line 66
    add-int/lit8 v2, v0, 0x6

    .line 67
    .line 68
    const/4 v3, -0x1

    .line 69
    :try_start_6
    aput-byte v3, v1, p1
    :try_end_6
    .catch Ljava/lang/IndexOutOfBoundsException; {:try_start_6 .. :try_end_6} :catch_0

    .line 70
    .line 71
    add-int/lit8 p1, v0, 0x7

    .line 72
    .line 73
    :try_start_7
    aput-byte v3, v1, v2
    :try_end_7
    .catch Ljava/lang/IndexOutOfBoundsException; {:try_start_7 .. :try_end_7} :catch_2

    .line 74
    .line 75
    add-int/lit8 v2, v0, 0x8

    .line 76
    .line 77
    :try_start_8
    aput-byte v3, v1, p1
    :try_end_8
    .catch Ljava/lang/IndexOutOfBoundsException; {:try_start_8 .. :try_end_8} :catch_0

    .line 78
    .line 79
    add-int/lit8 p1, v0, 0x9

    .line 80
    .line 81
    :try_start_9
    aput-byte v3, v1, v2
    :try_end_9
    .catch Ljava/lang/IndexOutOfBoundsException; {:try_start_9 .. :try_end_9} :catch_2

    .line 82
    .line 83
    add-int/lit8 v0, v0, 0xa

    .line 84
    .line 85
    const/4 v2, 0x1

    .line 86
    :try_start_a
    aput-byte v2, v1, p1
    :try_end_a
    .catch Ljava/lang/IndexOutOfBoundsException; {:try_start_a .. :try_end_a} :catch_3

    .line 87
    .line 88
    iput v0, p0, Laawl;->d:I

    .line 89
    .line 90
    :goto_0
    return-void

    .line 91
    :catch_0
    move-exception p1

    .line 92
    move v0, v2

    .line 93
    goto :goto_1

    .line 94
    :catch_1
    move-exception p1

    .line 95
    move v0, v4

    .line 96
    goto :goto_1

    .line 97
    :catch_2
    move-exception v0

    .line 98
    move-object v7, v0

    .line 99
    move v0, p1

    .line 100
    move-object p1, v7

    .line 101
    goto :goto_1

    .line 102
    :catch_3
    move-exception p1

    .line 103
    :goto_1
    iget p0, p0, Laawl;->c:I

    .line 104
    .line 105
    new-instance v1, Laawm;

    .line 106
    .line 107
    const/16 v2, 0xa

    .line 108
    .line 109
    invoke-direct {v1, v0, p0, v2, p1}, Laawm;-><init>(IIILjava/lang/Throwable;)V

    .line 110
    .line 111
    .line 112
    throw v1
.end method

.method public final o(Laayi;)V
    .locals 1

    .line 1
    invoke-interface {p1}, Laayi;->m()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    invoke-virtual {p0, v0}, Laawl;->v(I)V

    .line 6
    .line 7
    .line 8
    invoke-interface {p1, p0}, Laayi;->O(Laawo;)V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public final p(ILaayi;)V
    .locals 1

    .line 1
    const/16 v0, 0xb

    .line 2
    .line 3
    invoke-virtual {p0, v0}, Laawl;->v(I)V

    .line 4
    .line 5
    .line 6
    const/4 v0, 0x2

    .line 7
    invoke-virtual {p0, v0, p1}, Laawl;->u(II)V

    .line 8
    .line 9
    .line 10
    const/16 p1, 0x1a

    .line 11
    .line 12
    invoke-virtual {p0, p1}, Laawl;->v(I)V

    .line 13
    .line 14
    .line 15
    invoke-virtual {p0, p2}, Laawl;->o(Laayi;)V

    .line 16
    .line 17
    .line 18
    const/16 p1, 0xc

    .line 19
    .line 20
    invoke-virtual {p0, p1}, Laawl;->v(I)V

    .line 21
    .line 22
    .line 23
    return-void
.end method

.method public final q(ILaawg;)V
    .locals 1

    .line 1
    const/16 v0, 0xb

    .line 2
    .line 3
    invoke-virtual {p0, v0}, Laawl;->v(I)V

    .line 4
    .line 5
    .line 6
    const/4 v0, 0x2

    .line 7
    invoke-virtual {p0, v0, p1}, Laawl;->u(II)V

    .line 8
    .line 9
    .line 10
    const/4 p1, 0x3

    .line 11
    invoke-virtual {p0, p1, p2}, Laawl;->g(ILaawg;)V

    .line 12
    .line 13
    .line 14
    const/16 p1, 0xc

    .line 15
    .line 16
    invoke-virtual {p0, p1}, Laawl;->v(I)V

    .line 17
    .line 18
    .line 19
    return-void
.end method

.method public final r(ILjava/lang/String;)V
    .locals 0

    .line 1
    shl-int/lit8 p1, p1, 0x3

    .line 2
    .line 3
    or-int/lit8 p1, p1, 0x2

    .line 4
    .line 5
    invoke-virtual {p0, p1}, Laawl;->v(I)V

    .line 6
    .line 7
    .line 8
    invoke-virtual {p0, p2}, Laawl;->s(Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public final s(Ljava/lang/String;)V
    .locals 5

    .line 1
    iget v0, p0, Laawl;->d:I

    .line 2
    .line 3
    :try_start_0
    invoke-virtual {p1}, Ljava/lang/String;->length()I

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    invoke-static {v1}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 8
    .line 9
    .line 10
    move-result v1

    .line 11
    mul-int/lit8 v1, v1, 0x9

    .line 12
    .line 13
    rsub-int v1, v1, 0x160

    .line 14
    .line 15
    ushr-int/lit8 v1, v1, 0x6

    .line 16
    .line 17
    add-int v2, v0, v1

    .line 18
    .line 19
    iput v2, p0, Laawl;->d:I

    .line 20
    .line 21
    iget-object v3, p0, Laawl;->b:[B

    .line 22
    .line 23
    array-length v4, v3

    .line 24
    sub-int/2addr v4, v2

    .line 25
    invoke-static {p1, v3, v2, v4}, Lzwz;->t(Ljava/lang/String;[BII)I

    .line 26
    .line 27
    .line 28
    move-result p1

    .line 29
    sub-int/2addr p1, v0

    .line 30
    sub-int/2addr p1, v1

    .line 31
    invoke-static {p1}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 32
    .line 33
    .line 34
    move-result v4

    .line 35
    mul-int/lit8 v4, v4, 0x9

    .line 36
    .line 37
    rsub-int v4, v4, 0x160

    .line 38
    .line 39
    ushr-int/lit8 v4, v4, 0x6

    .line 40
    .line 41
    if-eq v4, v1, :cond_0

    .line 42
    .line 43
    add-int v1, v0, v4

    .line 44
    .line 45
    invoke-static {v3, v2, v3, v1, p1}, Ljava/lang/System;->arraycopy(Ljava/lang/Object;ILjava/lang/Object;II)V

    .line 46
    .line 47
    .line 48
    :cond_0
    iput v0, p0, Laawl;->d:I

    .line 49
    .line 50
    invoke-virtual {p0, p1}, Laawl;->v(I)V

    .line 51
    .line 52
    .line 53
    add-int/2addr v0, v4

    .line 54
    add-int/2addr v0, p1

    .line 55
    iput v0, p0, Laawl;->d:I
    :try_end_0
    .catch Ljava/lang/IndexOutOfBoundsException; {:try_start_0 .. :try_end_0} :catch_0

    .line 56
    .line 57
    return-void

    .line 58
    :catch_0
    move-exception p0

    .line 59
    new-instance p1, Laawm;

    .line 60
    .line 61
    invoke-direct {p1, p0}, Laawm;-><init>(Ljava/lang/Throwable;)V

    .line 62
    .line 63
    .line 64
    throw p1
.end method

.method public final t(II)V
    .locals 0

    .line 1
    shl-int/lit8 p1, p1, 0x3

    .line 2
    .line 3
    or-int/2addr p1, p2

    .line 4
    invoke-virtual {p0, p1}, Laawl;->v(I)V

    .line 5
    .line 6
    .line 7
    return-void
.end method

.method public final u(II)V
    .locals 0

    .line 1
    shl-int/lit8 p1, p1, 0x3

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Laawl;->v(I)V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0, p2}, Laawl;->v(I)V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public final v(I)V
    .locals 5

    .line 1
    iget v0, p0, Laawl;->d:I

    .line 2
    .line 3
    and-int/lit8 v1, p1, -0x80

    .line 4
    .line 5
    :try_start_0
    iget-object v2, p0, Laawl;->b:[B
    :try_end_0
    .catch Ljava/lang/IndexOutOfBoundsException; {:try_start_0 .. :try_end_0} :catch_3

    .line 6
    .line 7
    if-nez v1, :cond_0

    .line 8
    .line 9
    add-int/lit8 v1, v0, 0x1

    .line 10
    .line 11
    int-to-byte p1, p1

    .line 12
    :try_start_1
    aput-byte p1, v2, v0

    .line 13
    .line 14
    iput v1, p0, Laawl;->d:I

    .line 15
    .line 16
    goto :goto_0

    .line 17
    :cond_0
    add-int/lit8 v1, v0, 0x1

    .line 18
    .line 19
    or-int/lit16 v3, p1, 0x80

    .line 20
    .line 21
    int-to-byte v3, v3

    .line 22
    aput-byte v3, v2, v0
    :try_end_1
    .catch Ljava/lang/IndexOutOfBoundsException; {:try_start_1 .. :try_end_1} :catch_2

    .line 23
    .line 24
    ushr-int/lit8 v3, p1, 0x7

    .line 25
    .line 26
    and-int/lit8 v4, v3, -0x80

    .line 27
    .line 28
    if-nez v4, :cond_1

    .line 29
    .line 30
    add-int/lit8 v0, v0, 0x2

    .line 31
    .line 32
    int-to-byte p1, v3

    .line 33
    :try_start_2
    aput-byte p1, v2, v1

    .line 34
    .line 35
    iput v0, p0, Laawl;->d:I
    :try_end_2
    .catch Ljava/lang/IndexOutOfBoundsException; {:try_start_2 .. :try_end_2} :catch_3

    .line 36
    .line 37
    goto :goto_0

    .line 38
    :cond_1
    add-int/lit8 v4, v0, 0x2

    .line 39
    .line 40
    or-int/lit16 v3, v3, 0x80

    .line 41
    .line 42
    int-to-byte v3, v3

    .line 43
    :try_start_3
    aput-byte v3, v2, v1
    :try_end_3
    .catch Ljava/lang/IndexOutOfBoundsException; {:try_start_3 .. :try_end_3} :catch_1

    .line 44
    .line 45
    ushr-int/lit8 v1, p1, 0xe

    .line 46
    .line 47
    and-int/lit8 v3, v1, -0x80

    .line 48
    .line 49
    if-nez v3, :cond_2

    .line 50
    .line 51
    add-int/lit8 v0, v0, 0x3

    .line 52
    .line 53
    int-to-byte p1, v1

    .line 54
    :try_start_4
    aput-byte p1, v2, v4

    .line 55
    .line 56
    iput v0, p0, Laawl;->d:I
    :try_end_4
    .catch Ljava/lang/IndexOutOfBoundsException; {:try_start_4 .. :try_end_4} :catch_3

    .line 57
    .line 58
    goto :goto_0

    .line 59
    :cond_2
    add-int/lit8 v3, v0, 0x3

    .line 60
    .line 61
    or-int/lit16 v1, v1, 0x80

    .line 62
    .line 63
    int-to-byte v1, v1

    .line 64
    :try_start_5
    aput-byte v1, v2, v4
    :try_end_5
    .catch Ljava/lang/IndexOutOfBoundsException; {:try_start_5 .. :try_end_5} :catch_0

    .line 65
    .line 66
    ushr-int/lit8 v1, p1, 0x15

    .line 67
    .line 68
    and-int/lit8 v4, v1, -0x80

    .line 69
    .line 70
    if-nez v4, :cond_3

    .line 71
    .line 72
    add-int/lit8 v0, v0, 0x4

    .line 73
    .line 74
    int-to-byte p1, v1

    .line 75
    :try_start_6
    aput-byte p1, v2, v3

    .line 76
    .line 77
    iput v0, p0, Laawl;->d:I
    :try_end_6
    .catch Ljava/lang/IndexOutOfBoundsException; {:try_start_6 .. :try_end_6} :catch_3

    .line 78
    .line 79
    goto :goto_0

    .line 80
    :cond_3
    add-int/lit8 v4, v0, 0x4

    .line 81
    .line 82
    or-int/lit16 v1, v1, 0x80

    .line 83
    .line 84
    int-to-byte v1, v1

    .line 85
    :try_start_7
    aput-byte v1, v2, v3
    :try_end_7
    .catch Ljava/lang/IndexOutOfBoundsException; {:try_start_7 .. :try_end_7} :catch_1

    .line 86
    .line 87
    ushr-int/lit8 p1, p1, 0x1c

    .line 88
    .line 89
    add-int/lit8 v0, v0, 0x5

    .line 90
    .line 91
    int-to-byte p1, p1

    .line 92
    :try_start_8
    aput-byte p1, v2, v4

    .line 93
    .line 94
    iput v0, p0, Laawl;->d:I
    :try_end_8
    .catch Ljava/lang/IndexOutOfBoundsException; {:try_start_8 .. :try_end_8} :catch_3

    .line 95
    .line 96
    :goto_0
    return-void

    .line 97
    :catch_0
    move-exception p1

    .line 98
    move v0, v3

    .line 99
    goto :goto_1

    .line 100
    :catch_1
    move-exception p1

    .line 101
    move v0, v4

    .line 102
    goto :goto_1

    .line 103
    :catch_2
    move-exception p1

    .line 104
    move v0, v1

    .line 105
    goto :goto_1

    .line 106
    :catch_3
    move-exception p1

    .line 107
    :goto_1
    iget p0, p0, Laawl;->c:I

    .line 108
    .line 109
    new-instance v1, Laawm;

    .line 110
    .line 111
    const/4 v2, 0x1

    .line 112
    invoke-direct {v1, v0, p0, v2, p1}, Laawm;-><init>(IIILjava/lang/Throwable;)V

    .line 113
    .line 114
    .line 115
    throw v1
.end method

.method public final w(IJ)V
    .locals 0

    .line 1
    shl-int/lit8 p1, p1, 0x3

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Laawl;->v(I)V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0, p2, p3}, Laawl;->x(J)V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public final x(J)V
    .locals 11

    .line 1
    const-wide/16 v0, -0x80

    .line 2
    .line 3
    and-long v2, p1, v0

    .line 4
    .line 5
    iget v4, p0, Laawl;->d:I

    .line 6
    .line 7
    const-wide/16 v5, 0x0

    .line 8
    .line 9
    cmp-long v2, v2, v5

    .line 10
    .line 11
    :try_start_0
    iget-object v3, p0, Laawl;->b:[B

    .line 12
    .line 13
    if-nez v2, :cond_0

    .line 14
    .line 15
    long-to-int p1, p1

    .line 16
    int-to-byte p1, p1

    .line 17
    aput-byte p1, v3, v4

    .line 18
    .line 19
    add-int/lit8 p1, v4, 0x1

    .line 20
    .line 21
    iput p1, p0, Laawl;->d:I

    .line 22
    .line 23
    return-void

    .line 24
    :cond_0
    long-to-int v2, p1

    .line 25
    or-int/lit16 v2, v2, 0x80

    .line 26
    .line 27
    int-to-byte v2, v2

    .line 28
    aput-byte v2, v3, v4

    .line 29
    .line 30
    add-int/lit8 v2, v4, 0x1

    .line 31
    .line 32
    const/4 v7, 0x7

    .line 33
    ushr-long v7, p1, v7

    .line 34
    .line 35
    and-long v9, v7, v0

    .line 36
    .line 37
    cmp-long v9, v9, v5

    .line 38
    .line 39
    long-to-int v7, v7

    .line 40
    if-nez v9, :cond_1

    .line 41
    .line 42
    int-to-byte p1, v7

    .line 43
    aput-byte p1, v3, v2

    .line 44
    .line 45
    add-int/lit8 p1, v4, 0x2

    .line 46
    .line 47
    iput p1, p0, Laawl;->d:I

    .line 48
    .line 49
    return-void

    .line 50
    :cond_1
    or-int/lit16 v7, v7, 0x80

    .line 51
    .line 52
    int-to-byte v7, v7

    .line 53
    aput-byte v7, v3, v2

    .line 54
    .line 55
    add-int/lit8 v2, v4, 0x2

    .line 56
    .line 57
    const/16 v7, 0xe

    .line 58
    .line 59
    ushr-long v7, p1, v7

    .line 60
    .line 61
    and-long v9, v7, v0

    .line 62
    .line 63
    cmp-long v9, v9, v5

    .line 64
    .line 65
    long-to-int v7, v7

    .line 66
    if-nez v9, :cond_2

    .line 67
    .line 68
    int-to-byte p1, v7

    .line 69
    aput-byte p1, v3, v2

    .line 70
    .line 71
    add-int/lit8 p1, v4, 0x3

    .line 72
    .line 73
    iput p1, p0, Laawl;->d:I

    .line 74
    .line 75
    return-void

    .line 76
    :cond_2
    or-int/lit16 v7, v7, 0x80

    .line 77
    .line 78
    int-to-byte v7, v7

    .line 79
    aput-byte v7, v3, v2

    .line 80
    .line 81
    add-int/lit8 v2, v4, 0x3

    .line 82
    .line 83
    const/16 v7, 0x15

    .line 84
    .line 85
    ushr-long v7, p1, v7

    .line 86
    .line 87
    and-long v9, v7, v0

    .line 88
    .line 89
    cmp-long v9, v9, v5

    .line 90
    .line 91
    long-to-int v7, v7

    .line 92
    if-nez v9, :cond_3

    .line 93
    .line 94
    int-to-byte p1, v7

    .line 95
    aput-byte p1, v3, v2

    .line 96
    .line 97
    add-int/lit8 p1, v4, 0x4

    .line 98
    .line 99
    iput p1, p0, Laawl;->d:I

    .line 100
    .line 101
    return-void

    .line 102
    :cond_3
    or-int/lit16 v7, v7, 0x80

    .line 103
    .line 104
    int-to-byte v7, v7

    .line 105
    aput-byte v7, v3, v2

    .line 106
    .line 107
    add-int/lit8 v2, v4, 0x4

    .line 108
    .line 109
    const/16 v7, 0x1c

    .line 110
    .line 111
    ushr-long v7, p1, v7

    .line 112
    .line 113
    and-long v9, v7, v0

    .line 114
    .line 115
    cmp-long v9, v9, v5

    .line 116
    .line 117
    long-to-int v7, v7

    .line 118
    if-nez v9, :cond_4

    .line 119
    .line 120
    int-to-byte p1, v7

    .line 121
    aput-byte p1, v3, v2

    .line 122
    .line 123
    add-int/lit8 p1, v4, 0x5

    .line 124
    .line 125
    iput p1, p0, Laawl;->d:I

    .line 126
    .line 127
    goto :goto_0

    .line 128
    :cond_4
    or-int/lit16 v7, v7, 0x80

    .line 129
    .line 130
    int-to-byte v7, v7

    .line 131
    aput-byte v7, v3, v2

    .line 132
    .line 133
    add-int/lit8 v2, v4, 0x5

    .line 134
    .line 135
    const/16 v7, 0x23

    .line 136
    .line 137
    ushr-long v7, p1, v7

    .line 138
    .line 139
    and-long v9, v7, v0

    .line 140
    .line 141
    cmp-long v9, v9, v5

    .line 142
    .line 143
    long-to-int v7, v7

    .line 144
    if-nez v9, :cond_5

    .line 145
    .line 146
    int-to-byte p1, v7

    .line 147
    aput-byte p1, v3, v2

    .line 148
    .line 149
    add-int/lit8 p1, v4, 0x6

    .line 150
    .line 151
    iput p1, p0, Laawl;->d:I

    .line 152
    .line 153
    goto :goto_0

    .line 154
    :cond_5
    or-int/lit16 v7, v7, 0x80

    .line 155
    .line 156
    int-to-byte v7, v7

    .line 157
    aput-byte v7, v3, v2

    .line 158
    .line 159
    add-int/lit8 v2, v4, 0x6

    .line 160
    .line 161
    const/16 v7, 0x2a

    .line 162
    .line 163
    ushr-long v7, p1, v7

    .line 164
    .line 165
    and-long v9, v7, v0

    .line 166
    .line 167
    cmp-long v9, v9, v5

    .line 168
    .line 169
    long-to-int v7, v7

    .line 170
    if-nez v9, :cond_6

    .line 171
    .line 172
    int-to-byte p1, v7

    .line 173
    aput-byte p1, v3, v2

    .line 174
    .line 175
    add-int/lit8 p1, v4, 0x7

    .line 176
    .line 177
    iput p1, p0, Laawl;->d:I

    .line 178
    .line 179
    goto :goto_0

    .line 180
    :cond_6
    or-int/lit16 v7, v7, 0x80

    .line 181
    .line 182
    int-to-byte v7, v7

    .line 183
    aput-byte v7, v3, v2

    .line 184
    .line 185
    add-int/lit8 v2, v4, 0x7

    .line 186
    .line 187
    const/16 v7, 0x31

    .line 188
    .line 189
    ushr-long v7, p1, v7

    .line 190
    .line 191
    and-long v9, v7, v0

    .line 192
    .line 193
    cmp-long v9, v9, v5

    .line 194
    .line 195
    long-to-int v7, v7

    .line 196
    if-nez v9, :cond_7

    .line 197
    .line 198
    int-to-byte p1, v7

    .line 199
    aput-byte p1, v3, v2

    .line 200
    .line 201
    add-int/lit8 p1, v4, 0x8

    .line 202
    .line 203
    iput p1, p0, Laawl;->d:I

    .line 204
    .line 205
    goto :goto_0

    .line 206
    :cond_7
    or-int/lit16 v7, v7, 0x80

    .line 207
    .line 208
    int-to-byte v7, v7

    .line 209
    aput-byte v7, v3, v2

    .line 210
    .line 211
    add-int/lit8 v2, v4, 0x8

    .line 212
    .line 213
    const/16 v7, 0x38

    .line 214
    .line 215
    ushr-long v7, p1, v7

    .line 216
    .line 217
    and-long/2addr v0, v7

    .line 218
    cmp-long v0, v0, v5

    .line 219
    .line 220
    long-to-int v1, v7

    .line 221
    if-nez v0, :cond_8

    .line 222
    .line 223
    int-to-byte p1, v1

    .line 224
    aput-byte p1, v3, v2

    .line 225
    .line 226
    add-int/lit8 p1, v4, 0x9

    .line 227
    .line 228
    iput p1, p0, Laawl;->d:I

    .line 229
    .line 230
    goto :goto_0

    .line 231
    :cond_8
    or-int/lit16 v1, v1, 0x80

    .line 232
    .line 233
    int-to-byte v0, v1

    .line 234
    aput-byte v0, v3, v2

    .line 235
    .line 236
    add-int/lit8 v0, v4, 0x9

    .line 237
    .line 238
    const/16 v1, 0x3f

    .line 239
    .line 240
    ushr-long/2addr p1, v1

    .line 241
    long-to-int p1, p1

    .line 242
    int-to-byte p1, p1

    .line 243
    aput-byte p1, v3, v0

    .line 244
    .line 245
    add-int/lit8 p1, v4, 0xa

    .line 246
    .line 247
    iput p1, p0, Laawl;->d:I
    :try_end_0
    .catch Ljava/lang/IndexOutOfBoundsException; {:try_start_0 .. :try_end_0} :catch_0

    .line 248
    .line 249
    :goto_0
    return-void

    .line 250
    :catch_0
    move-exception p1

    .line 251
    iget p0, p0, Laawl;->c:I

    .line 252
    .line 253
    new-instance p2, Laawm;

    .line 254
    .line 255
    const/4 v0, 0x1

    .line 256
    invoke-direct {p2, v4, p0, v0, p1}, Laawm;-><init>(IIILjava/lang/Throwable;)V

    .line 257
    .line 258
    .line 259
    throw p2
.end method

.method public final y([BI)V
    .locals 1

    .line 1
    invoke-virtual {p0, p2}, Laawl;->v(I)V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    invoke-virtual {p0, p1, v0, p2}, Laawl;->e([BII)V

    .line 6
    .line 7
    .line 8
    return-void
.end method
