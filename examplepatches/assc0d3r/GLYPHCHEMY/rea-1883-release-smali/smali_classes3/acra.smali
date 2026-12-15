.class public final Lacra;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Ljava/util/List;

.field public final b:Ladzi;

.field public c:I

.field public d:I

.field e:[Lacqz;

.field f:I

.field g:I

.field h:I


# direct methods
.method public constructor <init>(Laeao;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/util/ArrayList;

    .line 5
    .line 6
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lacra;->a:Ljava/util/List;

    .line 10
    .line 11
    const/16 v0, 0x8

    .line 12
    .line 13
    new-array v0, v0, [Lacqz;

    .line 14
    .line 15
    iput-object v0, p0, Lacra;->e:[Lacqz;

    .line 16
    .line 17
    array-length v0, v0

    .line 18
    add-int/lit8 v0, v0, -0x1

    .line 19
    .line 20
    iput v0, p0, Lacra;->f:I

    .line 21
    .line 22
    const/4 v0, 0x0

    .line 23
    iput v0, p0, Lacra;->g:I

    .line 24
    .line 25
    iput v0, p0, Lacra;->h:I

    .line 26
    .line 27
    const/16 v0, 0x1000

    .line 28
    .line 29
    iput v0, p0, Lacra;->c:I

    .line 30
    .line 31
    iput v0, p0, Lacra;->d:I

    .line 32
    .line 33
    invoke-static {p1}, Laegz;->o(Laeao;)Ladzi;

    .line 34
    .line 35
    .line 36
    move-result-object p1

    .line 37
    iput-object p1, p0, Lacra;->b:Ladzi;

    .line 38
    .line 39
    return-void
.end method

.method public static final g(I)Z
    .locals 1

    .line 1
    if-ltz p0, :cond_0

    .line 2
    .line 3
    sget-object v0, Lacrc;->b:[Lacqz;

    .line 4
    .line 5
    array-length v0, v0

    .line 6
    const/16 v0, 0x3c

    .line 7
    .line 8
    if-gt p0, v0, :cond_0

    .line 9
    .line 10
    const/4 p0, 0x1

    .line 11
    goto :goto_0

    .line 12
    :cond_0
    const/4 p0, 0x0

    .line 13
    :goto_0
    return p0
.end method

.method private final h()I
    .locals 0

    .line 1
    iget-object p0, p0, Lacra;->b:Ladzi;

    .line 2
    .line 3
    invoke-interface {p0}, Ladzi;->d()B

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    and-int/lit16 p0, p0, 0xff

    .line 8
    .line 9
    return p0
.end method

.method private final i()V
    .locals 2

    .line 1
    iget-object v0, p0, Lacra;->e:[Lacqz;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-static {v0, v1}, Ljava/util/Arrays;->fill([Ljava/lang/Object;Ljava/lang/Object;)V

    .line 5
    .line 6
    .line 7
    iget-object v0, p0, Lacra;->e:[Lacqz;

    .line 8
    .line 9
    array-length v0, v0

    .line 10
    add-int/lit8 v0, v0, -0x1

    .line 11
    .line 12
    iput v0, p0, Lacra;->f:I

    .line 13
    .line 14
    const/4 v0, 0x0

    .line 15
    iput v0, p0, Lacra;->g:I

    .line 16
    .line 17
    iput v0, p0, Lacra;->h:I

    .line 18
    .line 19
    return-void
.end method

.method private final j(I)V
    .locals 4

    .line 1
    if-lez p1, :cond_1

    .line 2
    .line 3
    iget-object v0, p0, Lacra;->e:[Lacqz;

    .line 4
    .line 5
    array-length v0, v0

    .line 6
    add-int/lit8 v0, v0, -0x1

    .line 7
    .line 8
    const/4 v1, 0x0

    .line 9
    :goto_0
    iget v2, p0, Lacra;->f:I

    .line 10
    .line 11
    if-lt v0, v2, :cond_0

    .line 12
    .line 13
    if-lez p1, :cond_0

    .line 14
    .line 15
    iget-object v2, p0, Lacra;->e:[Lacqz;

    .line 16
    .line 17
    aget-object v2, v2, v0

    .line 18
    .line 19
    iget v2, v2, Lacqz;->h:I

    .line 20
    .line 21
    sub-int/2addr p1, v2

    .line 22
    iget v3, p0, Lacra;->h:I

    .line 23
    .line 24
    sub-int/2addr v3, v2

    .line 25
    iput v3, p0, Lacra;->h:I

    .line 26
    .line 27
    iget v2, p0, Lacra;->g:I

    .line 28
    .line 29
    add-int/lit8 v2, v2, -0x1

    .line 30
    .line 31
    iput v2, p0, Lacra;->g:I

    .line 32
    .line 33
    add-int/lit8 v1, v1, 0x1

    .line 34
    .line 35
    add-int/lit8 v0, v0, -0x1

    .line 36
    .line 37
    goto :goto_0

    .line 38
    :cond_0
    iget-object p1, p0, Lacra;->e:[Lacqz;

    .line 39
    .line 40
    add-int/lit8 v2, v2, 0x1

    .line 41
    .line 42
    add-int v0, v2, v1

    .line 43
    .line 44
    iget v3, p0, Lacra;->g:I

    .line 45
    .line 46
    invoke-static {p1, v2, p1, v0, v3}, Ljava/lang/System;->arraycopy(Ljava/lang/Object;ILjava/lang/Object;II)V

    .line 47
    .line 48
    .line 49
    iget p1, p0, Lacra;->f:I

    .line 50
    .line 51
    add-int/2addr p1, v1

    .line 52
    iput p1, p0, Lacra;->f:I

    .line 53
    .line 54
    :cond_1
    return-void
.end method


# virtual methods
.method public final a(I)I
    .locals 0

    .line 1
    iget p0, p0, Lacra;->f:I

    .line 2
    .line 3
    add-int/lit8 p0, p0, 0x1

    .line 4
    .line 5
    add-int/2addr p0, p1

    .line 6
    return p0
.end method

.method final b(II)I
    .locals 2

    .line 1
    and-int/2addr p1, p2

    .line 2
    if-lt p1, p2, :cond_2

    .line 3
    .line 4
    const/4 p1, 0x0

    .line 5
    :goto_0
    invoke-direct {p0}, Lacra;->h()I

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    and-int/lit16 v1, v0, 0x80

    .line 10
    .line 11
    if-eqz v1, :cond_1

    .line 12
    .line 13
    and-int/lit8 v0, v0, 0x7f

    .line 14
    .line 15
    shl-int/2addr v0, p1

    .line 16
    add-int/2addr p2, v0

    .line 17
    add-int/lit8 p1, p1, 0x7

    .line 18
    .line 19
    const/16 v0, 0x1c

    .line 20
    .line 21
    if-ge p1, v0, :cond_0

    .line 22
    .line 23
    goto :goto_0

    .line 24
    :cond_0
    new-instance p0, Ljava/io/IOException;

    .line 25
    .line 26
    const-string p1, "Varint overflowed"

    .line 27
    .line 28
    invoke-direct {p0, p1}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 29
    .line 30
    .line 31
    throw p0

    .line 32
    :cond_1
    shl-int/2addr v0, p1

    .line 33
    add-int p1, p2, v0

    .line 34
    .line 35
    :cond_2
    return p1
.end method

.method public final c(I)Ladzj;
    .locals 2

    .line 1
    invoke-static {p1}, Lacra;->g(I)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    sget-object p0, Lacrc;->b:[Lacqz;

    .line 8
    .line 9
    aget-object p0, p0, p1

    .line 10
    .line 11
    iget-object p0, p0, Lacqz;->f:Ladzj;

    .line 12
    .line 13
    goto :goto_0

    .line 14
    :cond_0
    sget-object v0, Lacrc;->b:[Lacqz;

    .line 15
    .line 16
    array-length v0, v0

    .line 17
    add-int/lit8 v0, p1, -0x3d

    .line 18
    .line 19
    invoke-virtual {p0, v0}, Lacra;->a(I)I

    .line 20
    .line 21
    .line 22
    move-result v0

    .line 23
    if-ltz v0, :cond_1

    .line 24
    .line 25
    iget-object p0, p0, Lacra;->e:[Lacqz;

    .line 26
    .line 27
    array-length v1, p0

    .line 28
    if-ge v0, v1, :cond_1

    .line 29
    .line 30
    aget-object p0, p0, v0

    .line 31
    .line 32
    iget-object p0, p0, Lacqz;->f:Ladzj;

    .line 33
    .line 34
    :goto_0
    return-object p0

    .line 35
    :cond_1
    add-int/lit8 p1, p1, 0x1

    .line 36
    .line 37
    new-instance p0, Ljava/io/IOException;

    .line 38
    .line 39
    new-instance v0, Ljava/lang/StringBuilder;

    .line 40
    .line 41
    const-string v1, "Header index too large "

    .line 42
    .line 43
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 44
    .line 45
    .line 46
    invoke-virtual {v0, p1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 47
    .line 48
    .line 49
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 50
    .line 51
    .line 52
    move-result-object p1

    .line 53
    invoke-direct {p0, p1}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 54
    .line 55
    .line 56
    throw p0
.end method

.method final d()Ladzj;
    .locals 9

    .line 1
    invoke-direct {p0}, Lacra;->h()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    and-int/lit16 v1, v0, 0x80

    .line 6
    .line 7
    const/16 v2, 0x7f

    .line 8
    .line 9
    invoke-virtual {p0, v0, v2}, Lacra;->b(II)I

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    int-to-long v2, v0

    .line 14
    iget-object p0, p0, Lacra;->b:Ladzi;

    .line 15
    .line 16
    const/16 v0, 0x80

    .line 17
    .line 18
    if-ne v1, v0, :cond_4

    .line 19
    .line 20
    sget-object v0, Lacri;->a:Lacri;

    .line 21
    .line 22
    check-cast p0, Laeai;

    .line 23
    .line 24
    invoke-virtual {p0, v2, v3}, Laeai;->A(J)V

    .line 25
    .line 26
    .line 27
    iget-object p0, p0, Laeai;->b:Ladzg;

    .line 28
    .line 29
    invoke-virtual {p0, v2, v3}, Ladzg;->F(J)[B

    .line 30
    .line 31
    .line 32
    move-result-object p0

    .line 33
    new-instance v1, Ljava/io/ByteArrayOutputStream;

    .line 34
    .line 35
    invoke-direct {v1}, Ljava/io/ByteArrayOutputStream;-><init>()V

    .line 36
    .line 37
    .line 38
    iget-object v0, v0, Lacri;->b:Lni;

    .line 39
    .line 40
    const/4 v2, 0x0

    .line 41
    move-object v5, v0

    .line 42
    move v3, v2

    .line 43
    move v4, v3

    .line 44
    :goto_0
    array-length v6, p0

    .line 45
    if-ge v2, v6, :cond_2

    .line 46
    .line 47
    aget-byte v6, p0, v2

    .line 48
    .line 49
    and-int/lit16 v6, v6, 0xff

    .line 50
    .line 51
    shl-int/lit8 v3, v3, 0x8

    .line 52
    .line 53
    add-int/lit8 v4, v4, 0x8

    .line 54
    .line 55
    :goto_1
    or-int v7, v3, v6

    .line 56
    .line 57
    const/16 v8, 0x8

    .line 58
    .line 59
    if-lt v4, v8, :cond_1

    .line 60
    .line 61
    add-int/lit8 v8, v4, -0x8

    .line 62
    .line 63
    ushr-int/2addr v7, v8

    .line 64
    and-int/lit16 v7, v7, 0xff

    .line 65
    .line 66
    iget-object v5, v5, Lni;->c:Ljava/lang/Object;

    .line 67
    .line 68
    check-cast v5, [Lni;

    .line 69
    .line 70
    aget-object v5, v5, v7

    .line 71
    .line 72
    iget-object v7, v5, Lni;->c:Ljava/lang/Object;

    .line 73
    .line 74
    if-nez v7, :cond_0

    .line 75
    .line 76
    iget v7, v5, Lni;->b:I

    .line 77
    .line 78
    invoke-virtual {v1, v7}, Ljava/io/ByteArrayOutputStream;->write(I)V

    .line 79
    .line 80
    .line 81
    iget v5, v5, Lni;->a:I

    .line 82
    .line 83
    sub-int/2addr v4, v5

    .line 84
    move-object v5, v0

    .line 85
    goto :goto_2

    .line 86
    :cond_0
    move v4, v8

    .line 87
    :goto_2
    goto :goto_1

    .line 88
    :cond_1
    add-int/lit8 v2, v2, 0x1

    .line 89
    .line 90
    move v3, v7

    .line 91
    goto :goto_0

    .line 92
    :cond_2
    :goto_3
    if-lez v4, :cond_3

    .line 93
    .line 94
    rsub-int/lit8 p0, v4, 0x8

    .line 95
    .line 96
    shl-int p0, v3, p0

    .line 97
    .line 98
    and-int/lit16 p0, p0, 0xff

    .line 99
    .line 100
    iget-object v2, v5, Lni;->c:Ljava/lang/Object;

    .line 101
    .line 102
    check-cast v2, [Lni;

    .line 103
    .line 104
    aget-object p0, v2, p0

    .line 105
    .line 106
    iget-object v2, p0, Lni;->c:Ljava/lang/Object;

    .line 107
    .line 108
    if-nez v2, :cond_3

    .line 109
    .line 110
    iget v2, p0, Lni;->a:I

    .line 111
    .line 112
    if-gt v2, v4, :cond_3

    .line 113
    .line 114
    iget p0, p0, Lni;->b:I

    .line 115
    .line 116
    invoke-virtual {v1, p0}, Ljava/io/ByteArrayOutputStream;->write(I)V

    .line 117
    .line 118
    .line 119
    sub-int/2addr v4, v2

    .line 120
    move-object v5, v0

    .line 121
    goto :goto_3

    .line 122
    :cond_3
    invoke-virtual {v1}, Ljava/io/ByteArrayOutputStream;->toByteArray()[B

    .line 123
    .line 124
    .line 125
    move-result-object p0

    .line 126
    sget-object v0, Ladzj;->a:Ladzj;

    .line 127
    .line 128
    invoke-static {p0}, Ladzx;->g([B)Ladzj;

    .line 129
    .line 130
    .line 131
    move-result-object p0

    .line 132
    goto :goto_4

    .line 133
    :cond_4
    invoke-interface {p0, v2, v3}, Ladzi;->t(J)Ladzj;

    .line 134
    .line 135
    .line 136
    move-result-object p0

    .line 137
    :goto_4
    return-object p0
.end method

.method public final e()V
    .locals 2

    .line 1
    iget v0, p0, Lacra;->d:I

    .line 2
    .line 3
    iget v1, p0, Lacra;->h:I

    .line 4
    .line 5
    if-ge v0, v1, :cond_1

    .line 6
    .line 7
    if-nez v0, :cond_0

    .line 8
    .line 9
    invoke-direct {p0}, Lacra;->i()V

    .line 10
    .line 11
    .line 12
    goto :goto_0

    .line 13
    :cond_0
    sub-int/2addr v1, v0

    .line 14
    invoke-direct {p0, v1}, Lacra;->j(I)V

    .line 15
    .line 16
    .line 17
    :cond_1
    :goto_0
    return-void
.end method

.method public final f(Lacqz;)V
    .locals 5

    .line 1
    iget-object v0, p0, Lacra;->a:Ljava/util/List;

    .line 2
    .line 3
    invoke-interface {v0, p1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 4
    .line 5
    .line 6
    iget v0, p1, Lacqz;->h:I

    .line 7
    .line 8
    iget v1, p0, Lacra;->d:I

    .line 9
    .line 10
    if-le v0, v1, :cond_0

    .line 11
    .line 12
    invoke-direct {p0}, Lacra;->i()V

    .line 13
    .line 14
    .line 15
    goto :goto_0

    .line 16
    :cond_0
    iget v2, p0, Lacra;->h:I

    .line 17
    .line 18
    add-int/2addr v2, v0

    .line 19
    sub-int/2addr v2, v1

    .line 20
    invoke-direct {p0, v2}, Lacra;->j(I)V

    .line 21
    .line 22
    .line 23
    iget v1, p0, Lacra;->g:I

    .line 24
    .line 25
    add-int/lit8 v1, v1, 0x1

    .line 26
    .line 27
    iget-object v2, p0, Lacra;->e:[Lacqz;

    .line 28
    .line 29
    array-length v3, v2

    .line 30
    if-le v1, v3, :cond_1

    .line 31
    .line 32
    shl-int/lit8 v1, v3, 0x1

    .line 33
    .line 34
    new-array v1, v1, [Lacqz;

    .line 35
    .line 36
    const/4 v4, 0x0

    .line 37
    invoke-static {v2, v4, v1, v3, v3}, Ljava/lang/System;->arraycopy(Ljava/lang/Object;ILjava/lang/Object;II)V

    .line 38
    .line 39
    .line 40
    iget-object v2, p0, Lacra;->e:[Lacqz;

    .line 41
    .line 42
    array-length v2, v2

    .line 43
    add-int/lit8 v2, v2, -0x1

    .line 44
    .line 45
    iput v2, p0, Lacra;->f:I

    .line 46
    .line 47
    iput-object v1, p0, Lacra;->e:[Lacqz;

    .line 48
    .line 49
    move-object v2, v1

    .line 50
    :cond_1
    iget v1, p0, Lacra;->f:I

    .line 51
    .line 52
    add-int/lit8 v3, v1, -0x1

    .line 53
    .line 54
    iput v3, p0, Lacra;->f:I

    .line 55
    .line 56
    aput-object p1, v2, v1

    .line 57
    .line 58
    iget p1, p0, Lacra;->g:I

    .line 59
    .line 60
    add-int/lit8 p1, p1, 0x1

    .line 61
    .line 62
    iput p1, p0, Lacra;->g:I

    .line 63
    .line 64
    iget p1, p0, Lacra;->h:I

    .line 65
    .line 66
    add-int/2addr p1, v0

    .line 67
    iput p1, p0, Lacra;->h:I

    .line 68
    .line 69
    :goto_0
    return-void
.end method
