.class public final Laeal;
.super Ladzj;
.source "PG"


# instance fields
.field public final transient e:[[B

.field public final transient f:[I


# direct methods
.method public constructor <init>([[B[I)V
    .locals 1

    .line 1
    const-string v0, "segments"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    sget-object v0, Ladzj;->a:Ladzj;

    .line 7
    .line 8
    iget-object v0, v0, Ladzj;->b:[B

    .line 9
    .line 10
    invoke-direct {p0, v0}, Ladzj;-><init>([B)V

    .line 11
    .line 12
    .line 13
    iput-object p1, p0, Laeal;->e:[[B

    .line 14
    .line 15
    iput-object p2, p0, Laeal;->f:[I

    .line 16
    .line 17
    return-void
.end method

.method private final v()Ladzj;
    .locals 1

    .line 1
    new-instance v0, Ladzj;

    .line 2
    .line 3
    invoke-virtual {p0}, Ladzj;->p()[B

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    invoke-direct {v0, p0}, Ladzj;-><init>([B)V

    .line 8
    .line 9
    .line 10
    return-object v0
.end method

.method private final writeReplace()Ljava/lang/Object;
    .locals 0

    .line 1
    invoke-direct {p0}, Laeal;->v()Ladzj;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method


# virtual methods
.method public final a(I)B
    .locals 10

    .line 1
    iget-object v0, p0, Laeal;->e:[[B

    .line 2
    .line 3
    array-length v1, v0

    .line 4
    add-int/lit8 v2, v1, -0x1

    .line 5
    .line 6
    iget-object v3, p0, Laeal;->f:[I

    .line 7
    .line 8
    aget v2, v3, v2

    .line 9
    .line 10
    int-to-long v4, v2

    .line 11
    int-to-long v6, p1

    .line 12
    const-wide/16 v8, 0x1

    .line 13
    .line 14
    invoke-static/range {v4 .. v9}, Ladzx;->k(JJJ)V

    .line 15
    .line 16
    .line 17
    invoke-static {p0, p1}, Lzzn;->b(Laeal;I)I

    .line 18
    .line 19
    .line 20
    move-result p0

    .line 21
    if-nez p0, :cond_0

    .line 22
    .line 23
    const/4 v2, 0x0

    .line 24
    goto :goto_0

    .line 25
    :cond_0
    add-int/lit8 v2, p0, -0x1

    .line 26
    .line 27
    aget v2, v3, v2

    .line 28
    .line 29
    :goto_0
    add-int/2addr v1, p0

    .line 30
    sub-int/2addr p1, v2

    .line 31
    aget v1, v3, v1

    .line 32
    .line 33
    add-int/2addr p1, v1

    .line 34
    aget-object p0, v0, p0

    .line 35
    .line 36
    aget-byte p0, p0, p1

    .line 37
    .line 38
    return p0
.end method

.method public final c()I
    .locals 1

    .line 1
    iget-object v0, p0, Laeal;->e:[[B

    .line 2
    .line 3
    array-length v0, v0

    .line 4
    add-int/lit8 v0, v0, -0x1

    .line 5
    .line 6
    iget-object p0, p0, Laeal;->f:[I

    .line 7
    .line 8
    aget p0, p0, v0

    .line 9
    .line 10
    return p0
.end method

.method public final e([BI)I
    .locals 1

    .line 1
    const-string v0, "other"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-direct {p0}, Laeal;->v()Ladzj;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    invoke-virtual {p0, p1, p2}, Ladzj;->e([BI)I

    .line 11
    .line 12
    .line 13
    move-result p0

    .line 14
    return p0
.end method

.method public final equals(Ljava/lang/Object;)Z
    .locals 4

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eq p1, p0, :cond_1

    .line 3
    .line 4
    instance-of v1, p1, Ladzj;

    .line 5
    .line 6
    const/4 v2, 0x0

    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    check-cast p1, Ladzj;

    .line 10
    .line 11
    invoke-virtual {p1}, Ladzj;->c()I

    .line 12
    .line 13
    .line 14
    move-result v1

    .line 15
    invoke-virtual {p0}, Ladzj;->c()I

    .line 16
    .line 17
    .line 18
    move-result v3

    .line 19
    if-ne v1, v3, :cond_0

    .line 20
    .line 21
    invoke-virtual {p0}, Ladzj;->c()I

    .line 22
    .line 23
    .line 24
    move-result v1

    .line 25
    invoke-virtual {p0, v2, p1, v1}, Ladzj;->s(ILadzj;I)Z

    .line 26
    .line 27
    .line 28
    move-result p0

    .line 29
    if-nez p0, :cond_1

    .line 30
    .line 31
    :cond_0
    move v0, v2

    .line 32
    :cond_1
    return v0
.end method

.method public final f([BI)I
    .locals 1

    .line 1
    const-string v0, "other"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-direct {p0}, Laeal;->v()Ladzj;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    invoke-virtual {p0, p1, p2}, Ladzj;->f([BI)I

    .line 11
    .line 12
    .line 13
    move-result p0

    .line 14
    return p0
.end method

.method public final g()Ljava/lang/String;
    .locals 0

    .line 1
    invoke-direct {p0}, Laeal;->v()Ladzj;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-virtual {p0}, Ladzj;->g()Ljava/lang/String;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    return-object p0
.end method

.method public final h(Ljava/nio/charset/Charset;)Ljava/lang/String;
    .locals 1

    .line 1
    const-string v0, "charset"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-direct {p0}, Laeal;->v()Ladzj;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    invoke-virtual {p0, p1}, Ladzj;->h(Ljava/nio/charset/Charset;)Ljava/lang/String;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    return-object p0
.end method

.method public final hashCode()I
    .locals 9

    .line 1
    iget v0, p0, Ladzj;->c:I

    .line 2
    .line 3
    if-nez v0, :cond_2

    .line 4
    .line 5
    iget-object v0, p0, Laeal;->e:[[B

    .line 6
    .line 7
    array-length v1, v0

    .line 8
    const/4 v2, 0x0

    .line 9
    const/4 v3, 0x1

    .line 10
    move v4, v2

    .line 11
    :goto_0
    if-ge v2, v1, :cond_1

    .line 12
    .line 13
    iget-object v5, p0, Laeal;->f:[I

    .line 14
    .line 15
    add-int v6, v1, v2

    .line 16
    .line 17
    aget v6, v5, v6

    .line 18
    .line 19
    aget v5, v5, v2

    .line 20
    .line 21
    aget-object v7, v0, v2

    .line 22
    .line 23
    sub-int v4, v5, v4

    .line 24
    .line 25
    add-int/2addr v4, v6

    .line 26
    :goto_1
    if-ge v6, v4, :cond_0

    .line 27
    .line 28
    mul-int/lit8 v3, v3, 0x1f

    .line 29
    .line 30
    aget-byte v8, v7, v6

    .line 31
    .line 32
    add-int/2addr v3, v8

    .line 33
    add-int/lit8 v6, v6, 0x1

    .line 34
    .line 35
    goto :goto_1

    .line 36
    :cond_0
    add-int/lit8 v2, v2, 0x1

    .line 37
    .line 38
    move v4, v5

    .line 39
    goto :goto_0

    .line 40
    :cond_1
    iput v3, p0, Ladzj;->c:I

    .line 41
    .line 42
    move v0, v3

    .line 43
    :cond_2
    return v0
.end method

.method public final k(II)Ladzj;
    .locals 12

    .line 1
    if-ltz p1, :cond_7

    .line 2
    .line 3
    invoke-virtual {p0}, Ladzj;->c()I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    const-string v1, "endIndex="

    .line 8
    .line 9
    if-gt p2, v0, :cond_6

    .line 10
    .line 11
    sub-int v0, p2, p1

    .line 12
    .line 13
    if-ltz v0, :cond_5

    .line 14
    .line 15
    if-nez p1, :cond_0

    .line 16
    .line 17
    invoke-virtual {p0}, Ladzj;->c()I

    .line 18
    .line 19
    .line 20
    move-result v1

    .line 21
    if-eq p2, v1, :cond_4

    .line 22
    .line 23
    :cond_0
    if-ne p1, p2, :cond_1

    .line 24
    .line 25
    sget-object p0, Ladzj;->a:Ladzj;

    .line 26
    .line 27
    goto :goto_1

    .line 28
    :cond_1
    invoke-static {p0, p1}, Lzzn;->b(Laeal;I)I

    .line 29
    .line 30
    .line 31
    move-result v1

    .line 32
    add-int/lit8 p2, p2, -0x1

    .line 33
    .line 34
    invoke-static {p0, p2}, Lzzn;->b(Laeal;I)I

    .line 35
    .line 36
    .line 37
    move-result p2

    .line 38
    iget-object v2, p0, Laeal;->e:[[B

    .line 39
    .line 40
    add-int/lit8 v3, p2, 0x1

    .line 41
    .line 42
    invoke-static {v2, v1, v3}, Lacsp;->j([Ljava/lang/Object;II)[Ljava/lang/Object;

    .line 43
    .line 44
    .line 45
    move-result-object v3

    .line 46
    check-cast v3, [[B

    .line 47
    .line 48
    array-length v4, v3

    .line 49
    shl-int/lit8 v5, v4, 0x1

    .line 50
    .line 51
    new-array v5, v5, [I

    .line 52
    .line 53
    const/4 v6, 0x0

    .line 54
    if-gt v1, p2, :cond_2

    .line 55
    .line 56
    move v8, v1

    .line 57
    move v7, v6

    .line 58
    :goto_0
    iget-object v9, p0, Laeal;->f:[I

    .line 59
    .line 60
    aget v10, v9, v8

    .line 61
    .line 62
    sub-int/2addr v10, p1

    .line 63
    invoke-static {v10, v0}, Ljava/lang/Math;->min(II)I

    .line 64
    .line 65
    .line 66
    move-result v10

    .line 67
    aput v10, v5, v7

    .line 68
    .line 69
    add-int/lit8 v10, v7, 0x1

    .line 70
    .line 71
    add-int/2addr v7, v4

    .line 72
    array-length v11, v2

    .line 73
    add-int/2addr v11, v8

    .line 74
    aget v9, v9, v11

    .line 75
    .line 76
    aput v9, v5, v7

    .line 77
    .line 78
    if-eq v8, p2, :cond_2

    .line 79
    .line 80
    add-int/lit8 v8, v8, 0x1

    .line 81
    .line 82
    move v7, v10

    .line 83
    goto :goto_0

    .line 84
    :cond_2
    if-eqz v1, :cond_3

    .line 85
    .line 86
    iget-object p0, p0, Laeal;->f:[I

    .line 87
    .line 88
    add-int/lit8 v1, v1, -0x1

    .line 89
    .line 90
    aget v6, p0, v1

    .line 91
    .line 92
    :cond_3
    aget p0, v5, v4

    .line 93
    .line 94
    sub-int/2addr p1, v6

    .line 95
    add-int/2addr p0, p1

    .line 96
    aput p0, v5, v4

    .line 97
    .line 98
    new-instance p0, Laeal;

    .line 99
    .line 100
    invoke-direct {p0, v3, v5}, Laeal;-><init>([[B[I)V

    .line 101
    .line 102
    .line 103
    :cond_4
    :goto_1
    return-object p0

    .line 104
    :cond_5
    const-string p0, " < beginIndex="

    .line 105
    .line 106
    invoke-static {p1, p2, v1, p0}, La;->cc(IILjava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 107
    .line 108
    .line 109
    move-result-object p0

    .line 110
    new-instance p1, Ljava/lang/IllegalArgumentException;

    .line 111
    .line 112
    invoke-direct {p1, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 113
    .line 114
    .line 115
    throw p1

    .line 116
    :cond_6
    invoke-virtual {p0}, Ladzj;->c()I

    .line 117
    .line 118
    .line 119
    move-result p0

    .line 120
    new-instance p1, Ljava/lang/StringBuilder;

    .line 121
    .line 122
    invoke-direct {p1, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 123
    .line 124
    .line 125
    invoke-virtual {p1, p2}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 126
    .line 127
    .line 128
    const-string p2, " > length("

    .line 129
    .line 130
    invoke-virtual {p1, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 131
    .line 132
    .line 133
    invoke-virtual {p1, p0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 134
    .line 135
    .line 136
    const/16 p0, 0x29

    .line 137
    .line 138
    invoke-virtual {p1, p0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 139
    .line 140
    .line 141
    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 142
    .line 143
    .line 144
    move-result-object p0

    .line 145
    new-instance p1, Ljava/lang/IllegalArgumentException;

    .line 146
    .line 147
    invoke-direct {p1, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 148
    .line 149
    .line 150
    throw p1

    .line 151
    :cond_7
    const-string p0, "beginIndex="

    .line 152
    .line 153
    const-string p2, " < 0"

    .line 154
    .line 155
    invoke-static {p1, p0, p2}, La;->cb(ILjava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 156
    .line 157
    .line 158
    move-result-object p0

    .line 159
    new-instance p1, Ljava/lang/IllegalArgumentException;

    .line 160
    .line 161
    invoke-direct {p1, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 162
    .line 163
    .line 164
    throw p1
.end method

.method public final l()Ladzj;
    .locals 0

    .line 1
    invoke-direct {p0}, Laeal;->v()Ladzj;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-virtual {p0}, Ladzj;->l()Ladzj;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    return-object p0
.end method

.method public final m(I[BII)Z
    .locals 7

    .line 1
    const-string v0, "other"

    .line 2
    .line 3
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const/4 v0, 0x0

    .line 7
    if-ltz p1, :cond_2

    .line 8
    .line 9
    invoke-virtual {p0}, Ladzj;->c()I

    .line 10
    .line 11
    .line 12
    move-result v1

    .line 13
    sub-int/2addr v1, p4

    .line 14
    if-gt p1, v1, :cond_2

    .line 15
    .line 16
    if-ltz p3, :cond_2

    .line 17
    .line 18
    array-length v1, p2

    .line 19
    sub-int/2addr v1, p4

    .line 20
    if-gt p3, v1, :cond_2

    .line 21
    .line 22
    add-int/2addr p4, p1

    .line 23
    invoke-static {p0, p1}, Lzzn;->b(Laeal;I)I

    .line 24
    .line 25
    .line 26
    move-result v1

    .line 27
    :goto_0
    if-ge p1, p4, :cond_1

    .line 28
    .line 29
    if-nez v1, :cond_0

    .line 30
    .line 31
    move v1, v0

    .line 32
    move v2, v1

    .line 33
    goto :goto_1

    .line 34
    :cond_0
    iget-object v2, p0, Laeal;->f:[I

    .line 35
    .line 36
    add-int/lit8 v3, v1, -0x1

    .line 37
    .line 38
    aget v2, v2, v3

    .line 39
    .line 40
    :goto_1
    iget-object v3, p0, Laeal;->f:[I

    .line 41
    .line 42
    aget v4, v3, v1

    .line 43
    .line 44
    sub-int/2addr v4, v2

    .line 45
    iget-object v5, p0, Laeal;->e:[[B

    .line 46
    .line 47
    array-length v6, v5

    .line 48
    add-int/2addr v6, v1

    .line 49
    add-int/2addr v4, v2

    .line 50
    aget v3, v3, v6

    .line 51
    .line 52
    invoke-static {p4, v4}, Ljava/lang/Math;->min(II)I

    .line 53
    .line 54
    .line 55
    move-result v4

    .line 56
    sub-int/2addr v4, p1

    .line 57
    sub-int v2, p1, v2

    .line 58
    .line 59
    add-int/2addr v3, v2

    .line 60
    aget-object v2, v5, v1

    .line 61
    .line 62
    invoke-static {v2, v3, p2, p3, v4}, Ladzx;->l([BI[BII)Z

    .line 63
    .line 64
    .line 65
    move-result v2

    .line 66
    if-eqz v2, :cond_2

    .line 67
    .line 68
    add-int/2addr p3, v4

    .line 69
    add-int/2addr p1, v4

    .line 70
    add-int/lit8 v1, v1, 0x1

    .line 71
    .line 72
    goto :goto_0

    .line 73
    :cond_1
    const/4 v0, 0x1

    .line 74
    :cond_2
    return v0
.end method

.method public final o()[B
    .locals 0

    .line 1
    invoke-virtual {p0}, Ladzj;->p()[B

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final p()[B
    .locals 10

    .line 1
    invoke-virtual {p0}, Ladzj;->c()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    new-array v0, v0, [B

    .line 6
    .line 7
    iget-object v1, p0, Laeal;->e:[[B

    .line 8
    .line 9
    array-length v2, v1

    .line 10
    const/4 v3, 0x0

    .line 11
    move v4, v3

    .line 12
    move v5, v4

    .line 13
    :goto_0
    if-ge v3, v2, :cond_0

    .line 14
    .line 15
    iget-object v6, p0, Laeal;->f:[I

    .line 16
    .line 17
    add-int v7, v2, v3

    .line 18
    .line 19
    aget v7, v6, v7

    .line 20
    .line 21
    aget v6, v6, v3

    .line 22
    .line 23
    aget-object v8, v1, v3

    .line 24
    .line 25
    sub-int v4, v6, v4

    .line 26
    .line 27
    add-int v9, v7, v4

    .line 28
    .line 29
    invoke-static {v8, v0, v5, v7, v9}, Lacsp;->x([B[BIII)V

    .line 30
    .line 31
    .line 32
    add-int/2addr v5, v4

    .line 33
    add-int/lit8 v3, v3, 0x1

    .line 34
    .line 35
    move v4, v6

    .line 36
    goto :goto_0

    .line 37
    :cond_0
    return-object v0
.end method

.method public final s(ILadzj;I)Z
    .locals 8

    .line 1
    const-string v0, "other"

    .line 2
    .line 3
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const/4 v0, 0x0

    .line 7
    if-ltz p1, :cond_2

    .line 8
    .line 9
    invoke-virtual {p0}, Ladzj;->c()I

    .line 10
    .line 11
    .line 12
    move-result v1

    .line 13
    sub-int/2addr v1, p3

    .line 14
    if-gt p1, v1, :cond_2

    .line 15
    .line 16
    add-int/2addr p3, p1

    .line 17
    invoke-static {p0, p1}, Lzzn;->b(Laeal;I)I

    .line 18
    .line 19
    .line 20
    move-result v1

    .line 21
    move v2, v0

    .line 22
    :goto_0
    if-ge p1, p3, :cond_1

    .line 23
    .line 24
    if-nez v1, :cond_0

    .line 25
    .line 26
    move v1, v0

    .line 27
    move v3, v1

    .line 28
    goto :goto_1

    .line 29
    :cond_0
    iget-object v3, p0, Laeal;->f:[I

    .line 30
    .line 31
    add-int/lit8 v4, v1, -0x1

    .line 32
    .line 33
    aget v3, v3, v4

    .line 34
    .line 35
    :goto_1
    iget-object v4, p0, Laeal;->f:[I

    .line 36
    .line 37
    aget v5, v4, v1

    .line 38
    .line 39
    sub-int/2addr v5, v3

    .line 40
    iget-object v6, p0, Laeal;->e:[[B

    .line 41
    .line 42
    array-length v7, v6

    .line 43
    add-int/2addr v7, v1

    .line 44
    add-int/2addr v5, v3

    .line 45
    aget v4, v4, v7

    .line 46
    .line 47
    invoke-static {p3, v5}, Ljava/lang/Math;->min(II)I

    .line 48
    .line 49
    .line 50
    move-result v5

    .line 51
    sub-int/2addr v5, p1

    .line 52
    sub-int v3, p1, v3

    .line 53
    .line 54
    add-int/2addr v4, v3

    .line 55
    aget-object v3, v6, v1

    .line 56
    .line 57
    invoke-virtual {p2, v2, v3, v4, v5}, Ladzj;->m(I[BII)Z

    .line 58
    .line 59
    .line 60
    move-result v3

    .line 61
    if-eqz v3, :cond_2

    .line 62
    .line 63
    add-int/2addr v2, v5

    .line 64
    add-int/2addr p1, v5

    .line 65
    add-int/lit8 v1, v1, 0x1

    .line 66
    .line 67
    goto :goto_0

    .line 68
    :cond_1
    const/4 v0, 0x1

    .line 69
    :cond_2
    return v0
.end method

.method public final toString()Ljava/lang/String;
    .locals 0

    .line 1
    invoke-direct {p0}, Laeal;->v()Ladzj;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-virtual {p0}, Ladzj;->toString()Ljava/lang/String;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    return-object p0
.end method

.method public final u(Ladzg;I)V
    .locals 9

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-static {p0, v0}, Lzzn;->b(Laeal;I)I

    .line 3
    .line 4
    .line 5
    move-result v1

    .line 6
    move v2, v0

    .line 7
    :goto_0
    if-ge v2, p2, :cond_2

    .line 8
    .line 9
    if-nez v1, :cond_0

    .line 10
    .line 11
    move v1, v0

    .line 12
    move v3, v1

    .line 13
    goto :goto_1

    .line 14
    :cond_0
    iget-object v3, p0, Laeal;->f:[I

    .line 15
    .line 16
    add-int/lit8 v4, v1, -0x1

    .line 17
    .line 18
    aget v3, v3, v4

    .line 19
    .line 20
    :goto_1
    iget-object v4, p0, Laeal;->f:[I

    .line 21
    .line 22
    aget v5, v4, v1

    .line 23
    .line 24
    sub-int/2addr v5, v3

    .line 25
    iget-object v6, p0, Laeal;->e:[[B

    .line 26
    .line 27
    array-length v7, v6

    .line 28
    add-int/2addr v7, v1

    .line 29
    add-int/2addr v5, v3

    .line 30
    aget v4, v4, v7

    .line 31
    .line 32
    invoke-static {p2, v5}, Ljava/lang/Math;->min(II)I

    .line 33
    .line 34
    .line 35
    move-result v5

    .line 36
    sub-int/2addr v5, v2

    .line 37
    sub-int v3, v2, v3

    .line 38
    .line 39
    add-int/2addr v4, v3

    .line 40
    add-int v3, v4, v5

    .line 41
    .line 42
    aget-object v6, v6, v1

    .line 43
    .line 44
    new-instance v7, Laeaj;

    .line 45
    .line 46
    const/4 v8, 0x1

    .line 47
    invoke-direct {v7, v6, v4, v3, v8}, Laeaj;-><init>([BIIZ)V

    .line 48
    .line 49
    .line 50
    iget-object v3, p1, Ladzg;->a:Laeaj;

    .line 51
    .line 52
    if-nez v3, :cond_1

    .line 53
    .line 54
    iput-object v7, v7, Laeaj;->g:Laeaj;

    .line 55
    .line 56
    iget-object v3, v7, Laeaj;->g:Laeaj;

    .line 57
    .line 58
    iput-object v3, v7, Laeaj;->f:Laeaj;

    .line 59
    .line 60
    iget-object v3, v7, Laeaj;->f:Laeaj;

    .line 61
    .line 62
    iput-object v3, p1, Ladzg;->a:Laeaj;

    .line 63
    .line 64
    goto :goto_2

    .line 65
    :cond_1
    iget-object v3, v3, Laeaj;->g:Laeaj;

    .line 66
    .line 67
    invoke-static {v3}, Lacyo;->c(Ljava/lang/Object;)V

    .line 68
    .line 69
    .line 70
    invoke-virtual {v3, v7}, Laeaj;->d(Laeaj;)V

    .line 71
    .line 72
    .line 73
    :goto_2
    add-int/2addr v2, v5

    .line 74
    add-int/lit8 v1, v1, 0x1

    .line 75
    .line 76
    goto :goto_0

    .line 77
    :cond_2
    iget-wide v0, p1, Ladzg;->b:J

    .line 78
    .line 79
    int-to-long v2, p2

    .line 80
    add-long/2addr v0, v2

    .line 81
    iput-wide v0, p1, Ladzg;->b:J

    .line 82
    .line 83
    return-void
.end method
