.class public final Lbao;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public a:[J

.field public b:[Ljava/lang/Object;

.field public c:[Ljava/lang/Object;

.field public d:I

.field public e:I

.field public f:Ljava/util/Map;

.field private g:I


# direct methods
.method public constructor <init>()V
    .locals 1

    .line 18
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    sget-object v0, Lbap;->a:[J

    iput-object v0, p0, Lbao;->a:[J

    sget-object v0, Lbav;->c:[Ljava/lang/Object;

    iput-object v0, p0, Lbao;->b:[Ljava/lang/Object;

    iput-object v0, p0, Lbao;->c:[Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(I)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    sget-object v0, Lbap;->a:[J

    .line 5
    .line 6
    iput-object v0, p0, Lbao;->a:[J

    .line 7
    .line 8
    sget-object v0, Lbav;->c:[Ljava/lang/Object;

    .line 9
    .line 10
    iput-object v0, p0, Lbao;->b:[Ljava/lang/Object;

    .line 11
    .line 12
    iput-object v0, p0, Lbao;->c:[Ljava/lang/Object;

    .line 13
    .line 14
    invoke-direct {p0, p1}, Lbao;->h(I)V

    .line 15
    .line 16
    .line 17
    return-void
.end method

.method private final g()V
    .locals 2

    .line 1
    iget v0, p0, Lbao;->d:I

    .line 2
    .line 3
    invoke-static {v0}, Lbap;->a(I)I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    iget v1, p0, Lbao;->e:I

    .line 8
    .line 9
    sub-int/2addr v0, v1

    .line 10
    iput v0, p0, Lbao;->g:I

    .line 11
    .line 12
    return-void
.end method

.method private final h(I)V
    .locals 11

    .line 1
    const/4 v0, 0x0

    .line 2
    if-lez p1, :cond_0

    .line 3
    .line 4
    sget-object v1, Lbap;->a:[J

    .line 5
    .line 6
    const/4 v1, -0x1

    .line 7
    invoke-static {p1}, Ljava/lang/Integer;->numberOfLeadingZeros(I)I

    .line 8
    .line 9
    .line 10
    move-result p1

    .line 11
    ushr-int/2addr v1, p1

    .line 12
    const/4 p1, 0x7

    .line 13
    invoke-static {p1, v1}, Ljava/lang/Math;->max(II)I

    .line 14
    .line 15
    .line 16
    move-result p1

    .line 17
    goto :goto_0

    .line 18
    :cond_0
    move p1, v0

    .line 19
    :goto_0
    iput p1, p0, Lbao;->d:I

    .line 20
    .line 21
    if-nez p1, :cond_1

    .line 22
    .line 23
    sget-object v1, Lbap;->a:[J

    .line 24
    .line 25
    goto :goto_1

    .line 26
    :cond_1
    add-int/lit8 v1, p1, 0xf

    .line 27
    .line 28
    shr-int/lit8 v1, v1, 0x3

    .line 29
    .line 30
    new-array v2, v1, [J

    .line 31
    .line 32
    const-wide v3, -0x7f7f7f7f7f7f7f80L    # -2.937446524422997E-306

    .line 33
    .line 34
    .line 35
    .line 36
    .line 37
    invoke-static {v2, v0, v1, v3, v4}, Ljava/util/Arrays;->fill([JIIJ)V

    .line 38
    .line 39
    .line 40
    ushr-int/lit8 v1, p1, 0x3

    .line 41
    .line 42
    and-int/lit8 v3, p1, 0x7

    .line 43
    .line 44
    aget-wide v4, v2, v1

    .line 45
    .line 46
    const-wide/16 v6, 0xff

    .line 47
    .line 48
    shl-int/lit8 v3, v3, 0x3

    .line 49
    .line 50
    shl-long/2addr v6, v3

    .line 51
    not-long v8, v6

    .line 52
    and-long/2addr v4, v8

    .line 53
    or-long/2addr v4, v6

    .line 54
    aput-wide v4, v2, v1

    .line 55
    .line 56
    move-object v1, v2

    .line 57
    :goto_1
    iput-object v1, p0, Lbao;->a:[J

    .line 58
    .line 59
    invoke-direct {p0}, Lbao;->g()V

    .line 60
    .line 61
    .line 62
    if-nez p1, :cond_2

    .line 63
    .line 64
    sget-object p1, Lbav;->c:[Ljava/lang/Object;

    .line 65
    .line 66
    goto :goto_2

    .line 67
    :cond_2
    new-array v0, p1, [Ljava/lang/Object;

    .line 68
    .line 69
    move-object v10, v0

    .line 70
    move v0, p1

    .line 71
    move-object p1, v10

    .line 72
    :goto_2
    iput-object p1, p0, Lbao;->b:[Ljava/lang/Object;

    .line 73
    .line 74
    if-nez v0, :cond_3

    .line 75
    .line 76
    sget-object p1, Lbav;->c:[Ljava/lang/Object;

    .line 77
    .line 78
    goto :goto_3

    .line 79
    :cond_3
    new-array p1, v0, [Ljava/lang/Object;

    .line 80
    .line 81
    :goto_3
    iput-object p1, p0, Lbao;->c:[Ljava/lang/Object;

    .line 82
    .line 83
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 13

    .line 1
    const/4 v0, 0x0

    .line 2
    if-eqz p1, :cond_0

    .line 3
    .line 4
    invoke-virtual {p1}, Ljava/lang/Object;->hashCode()I

    .line 5
    .line 6
    .line 7
    move-result v1

    .line 8
    goto :goto_0

    .line 9
    :cond_0
    move v1, v0

    .line 10
    :goto_0
    iget v2, p0, Lbao;->d:I

    .line 11
    .line 12
    ushr-int/lit8 v3, v1, 0x10

    .line 13
    .line 14
    xor-int/2addr v1, v3

    .line 15
    const v3, -0x3361d2af    # -8.293031E7f

    .line 16
    .line 17
    .line 18
    mul-int/2addr v1, v3

    .line 19
    ushr-int/lit8 v3, v1, 0x10

    .line 20
    .line 21
    xor-int/2addr v1, v3

    .line 22
    ushr-int/lit8 v3, v1, 0x7

    .line 23
    .line 24
    and-int/2addr v3, v2

    .line 25
    :goto_1
    and-int/lit8 v4, v1, 0x7f

    .line 26
    .line 27
    iget-object v5, p0, Lbao;->a:[J

    .line 28
    .line 29
    and-int/lit8 v6, v3, 0x7

    .line 30
    .line 31
    ushr-int/lit8 v7, v3, 0x3

    .line 32
    .line 33
    aget-wide v8, v5, v7

    .line 34
    .line 35
    shl-int/lit8 v6, v6, 0x3

    .line 36
    .line 37
    ushr-long/2addr v8, v6

    .line 38
    const/4 v10, 0x1

    .line 39
    add-int/2addr v7, v10

    .line 40
    aget-wide v11, v5, v7

    .line 41
    .line 42
    shl-long/2addr v11, v10

    .line 43
    int-to-long v4, v4

    .line 44
    not-int v6, v6

    .line 45
    shl-long/2addr v11, v6

    .line 46
    or-long/2addr v8, v11

    .line 47
    const-wide v6, 0x101010101010101L

    .line 48
    .line 49
    .line 50
    .line 51
    .line 52
    mul-long/2addr v4, v6

    .line 53
    xor-long/2addr v4, v8

    .line 54
    const-wide v6, -0x101010101010101L

    .line 55
    .line 56
    .line 57
    .line 58
    .line 59
    add-long/2addr v6, v4

    .line 60
    not-long v4, v4

    .line 61
    and-long/2addr v6, v4

    .line 62
    const-wide v4, -0x7f7f7f7f7f7f7f80L    # -2.937446524422997E-306

    .line 63
    .line 64
    .line 65
    .line 66
    .line 67
    and-long/2addr v6, v4

    .line 68
    :goto_2
    const-wide/16 v10, 0x0

    .line 69
    .line 70
    cmp-long v12, v6, v10

    .line 71
    .line 72
    if-eqz v12, :cond_1

    .line 73
    .line 74
    invoke-static {v6, v7}, Ljava/lang/Long;->numberOfTrailingZeros(J)I

    .line 75
    .line 76
    .line 77
    move-result v10

    .line 78
    ushr-int/lit8 v10, v10, 0x3

    .line 79
    .line 80
    add-int/2addr v10, v3

    .line 81
    and-int/2addr v10, v2

    .line 82
    iget-object v11, p0, Lbao;->b:[Ljava/lang/Object;

    .line 83
    .line 84
    aget-object v11, v11, v10

    .line 85
    .line 86
    invoke-static {v11, p1}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 87
    .line 88
    .line 89
    move-result v11

    .line 90
    if-nez v11, :cond_2

    .line 91
    .line 92
    const-wide/16 v10, -0x1

    .line 93
    .line 94
    add-long/2addr v10, v6

    .line 95
    and-long/2addr v6, v10

    .line 96
    goto :goto_2

    .line 97
    :cond_1
    not-long v6, v8

    .line 98
    const/4 v12, 0x6

    .line 99
    shl-long/2addr v6, v12

    .line 100
    and-long/2addr v8, v6

    .line 101
    and-long/2addr v8, v4

    .line 102
    cmp-long v4, v8, v10

    .line 103
    .line 104
    if-eqz v4, :cond_4

    .line 105
    .line 106
    const/4 v10, -0x1

    .line 107
    :cond_2
    if-ltz v10, :cond_3

    .line 108
    .line 109
    iget-object p0, p0, Lbao;->c:[Ljava/lang/Object;

    .line 110
    .line 111
    aget-object p0, p0, v10

    .line 112
    .line 113
    goto :goto_3

    .line 114
    :cond_3
    const/4 p0, 0x0

    .line 115
    :goto_3
    return-object p0

    .line 116
    :cond_4
    add-int/lit8 v0, v0, 0x8

    .line 117
    .line 118
    add-int/2addr v3, v0

    .line 119
    and-int/2addr v3, v2

    .line 120
    goto :goto_1
.end method

.method public final b(Ljava/lang/Object;)Z
    .locals 17

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    if-eqz v1, :cond_0

    .line 7
    .line 8
    invoke-virtual {v1}, Ljava/lang/Object;->hashCode()I

    .line 9
    .line 10
    .line 11
    move-result v3

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    move v3, v2

    .line 14
    :goto_0
    iget v4, v0, Lbao;->d:I

    .line 15
    .line 16
    ushr-int/lit8 v5, v3, 0x10

    .line 17
    .line 18
    xor-int/2addr v3, v5

    .line 19
    const v5, -0x3361d2af    # -8.293031E7f

    .line 20
    .line 21
    .line 22
    mul-int/2addr v3, v5

    .line 23
    ushr-int/lit8 v5, v3, 0x10

    .line 24
    .line 25
    xor-int/2addr v3, v5

    .line 26
    ushr-int/lit8 v5, v3, 0x7

    .line 27
    .line 28
    and-int/2addr v5, v4

    .line 29
    move v6, v2

    .line 30
    :goto_1
    and-int/lit8 v7, v3, 0x7f

    .line 31
    .line 32
    iget-object v8, v0, Lbao;->a:[J

    .line 33
    .line 34
    and-int/lit8 v9, v5, 0x7

    .line 35
    .line 36
    ushr-int/lit8 v10, v5, 0x3

    .line 37
    .line 38
    aget-wide v11, v8, v10

    .line 39
    .line 40
    shl-int/lit8 v9, v9, 0x3

    .line 41
    .line 42
    ushr-long/2addr v11, v9

    .line 43
    const/4 v13, 0x1

    .line 44
    add-int/2addr v10, v13

    .line 45
    aget-wide v14, v8, v10

    .line 46
    .line 47
    shl-long/2addr v14, v13

    .line 48
    int-to-long v7, v7

    .line 49
    not-int v9, v9

    .line 50
    shl-long/2addr v14, v9

    .line 51
    or-long/2addr v11, v14

    .line 52
    const-wide v9, 0x101010101010101L

    .line 53
    .line 54
    .line 55
    .line 56
    .line 57
    mul-long/2addr v7, v9

    .line 58
    xor-long/2addr v7, v11

    .line 59
    const-wide v9, -0x101010101010101L

    .line 60
    .line 61
    .line 62
    .line 63
    .line 64
    add-long/2addr v9, v7

    .line 65
    not-long v7, v7

    .line 66
    and-long/2addr v9, v7

    .line 67
    const-wide v7, -0x7f7f7f7f7f7f7f80L    # -2.937446524422997E-306

    .line 68
    .line 69
    .line 70
    .line 71
    .line 72
    and-long/2addr v9, v7

    .line 73
    :goto_2
    const-wide/16 v14, 0x0

    .line 74
    .line 75
    cmp-long v16, v9, v14

    .line 76
    .line 77
    if-eqz v16, :cond_2

    .line 78
    .line 79
    invoke-static {v9, v10}, Ljava/lang/Long;->numberOfTrailingZeros(J)I

    .line 80
    .line 81
    .line 82
    move-result v14

    .line 83
    ushr-int/lit8 v14, v14, 0x3

    .line 84
    .line 85
    add-int/2addr v14, v5

    .line 86
    and-int/2addr v14, v4

    .line 87
    iget-object v15, v0, Lbao;->b:[Ljava/lang/Object;

    .line 88
    .line 89
    aget-object v15, v15, v14

    .line 90
    .line 91
    invoke-static {v15, v1}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 92
    .line 93
    .line 94
    move-result v15

    .line 95
    if-eqz v15, :cond_1

    .line 96
    .line 97
    if-ltz v14, :cond_3

    .line 98
    .line 99
    move v2, v13

    .line 100
    goto :goto_3

    .line 101
    :cond_1
    const-wide/16 v14, -0x1

    .line 102
    .line 103
    add-long/2addr v14, v9

    .line 104
    and-long/2addr v9, v14

    .line 105
    goto :goto_2

    .line 106
    :cond_2
    not-long v9, v11

    .line 107
    const/4 v13, 0x6

    .line 108
    shl-long/2addr v9, v13

    .line 109
    and-long/2addr v11, v9

    .line 110
    and-long/2addr v11, v7

    .line 111
    cmp-long v7, v11, v14

    .line 112
    .line 113
    if-nez v7, :cond_3

    .line 114
    .line 115
    add-int/lit8 v6, v6, 0x8

    .line 116
    .line 117
    add-int/2addr v5, v6

    .line 118
    and-int/2addr v5, v4

    .line 119
    goto :goto_1

    .line 120
    :cond_3
    :goto_3
    return v2
.end method

.method public final c(Ljava/lang/Object;)Z
    .locals 8

    .line 1
    iget-object v0, p0, Lbao;->c:[Ljava/lang/Object;

    .line 2
    .line 3
    iget-object p0, p0, Lbao;->a:[J

    .line 4
    .line 5
    array-length v1, p0

    .line 6
    add-int/lit8 v1, v1, -0x2

    .line 7
    .line 8
    const/4 v2, 0x0

    .line 9
    move v3, v2

    .line 10
    :goto_0
    if-gt v3, v1, :cond_2

    .line 11
    .line 12
    aget-wide v4, p0, v3

    .line 13
    .line 14
    not-long v4, v4

    .line 15
    const-wide v6, -0x7f7f7f7f7f7f7f80L    # -2.937446524422997E-306

    .line 16
    .line 17
    .line 18
    .line 19
    .line 20
    and-long/2addr v4, v6

    .line 21
    :goto_1
    const-wide/16 v6, 0x0

    .line 22
    .line 23
    cmp-long v6, v4, v6

    .line 24
    .line 25
    if-eqz v6, :cond_1

    .line 26
    .line 27
    shl-int/lit8 v6, v3, 0x3

    .line 28
    .line 29
    invoke-static {v4, v5}, Ljava/lang/Long;->numberOfTrailingZeros(J)I

    .line 30
    .line 31
    .line 32
    move-result v7

    .line 33
    ushr-int/lit8 v7, v7, 0x3

    .line 34
    .line 35
    add-int/2addr v6, v7

    .line 36
    aget-object v6, v0, v6

    .line 37
    .line 38
    invoke-static {p1, v6}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 39
    .line 40
    .line 41
    move-result v6

    .line 42
    if-eqz v6, :cond_0

    .line 43
    .line 44
    const/4 v2, 0x1

    .line 45
    goto :goto_2

    .line 46
    :cond_0
    const-wide/16 v6, -0x1

    .line 47
    .line 48
    add-long/2addr v6, v4

    .line 49
    and-long/2addr v4, v6

    .line 50
    goto :goto_1

    .line 51
    :cond_1
    add-int/lit8 v3, v3, 0x1

    .line 52
    .line 53
    goto :goto_0

    .line 54
    :cond_2
    :goto_2
    return v2
.end method

.method public final d()Z
    .locals 0

    .line 1
    iget p0, p0, Lbao;->e:I

    .line 2
    .line 3
    if-nez p0, :cond_0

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

.method public final e(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 26

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    if-eqz v1, :cond_0

    .line 6
    .line 7
    invoke-virtual {v1}, Ljava/lang/Object;->hashCode()I

    .line 8
    .line 9
    .line 10
    move-result v3

    .line 11
    goto :goto_0

    .line 12
    :cond_0
    const/4 v3, 0x0

    .line 13
    :goto_0
    iget v4, v0, Lbao;->d:I

    .line 14
    .line 15
    ushr-int/lit8 v5, v3, 0x10

    .line 16
    .line 17
    xor-int/2addr v3, v5

    .line 18
    const v5, -0x3361d2af    # -8.293031E7f

    .line 19
    .line 20
    .line 21
    mul-int/2addr v3, v5

    .line 22
    ushr-int/lit8 v5, v3, 0x10

    .line 23
    .line 24
    xor-int/2addr v3, v5

    .line 25
    ushr-int/lit8 v5, v3, 0x7

    .line 26
    .line 27
    and-int/2addr v5, v4

    .line 28
    const/4 v6, 0x0

    .line 29
    :goto_1
    and-int/lit8 v7, v3, 0x7f

    .line 30
    .line 31
    iget-object v8, v0, Lbao;->a:[J

    .line 32
    .line 33
    and-int/lit8 v9, v5, 0x7

    .line 34
    .line 35
    ushr-int/lit8 v10, v5, 0x3

    .line 36
    .line 37
    aget-wide v11, v8, v10

    .line 38
    .line 39
    shl-int/lit8 v9, v9, 0x3

    .line 40
    .line 41
    ushr-long/2addr v11, v9

    .line 42
    const/4 v13, 0x1

    .line 43
    add-int/2addr v10, v13

    .line 44
    aget-wide v14, v8, v10

    .line 45
    .line 46
    shl-long/2addr v14, v13

    .line 47
    int-to-long v7, v7

    .line 48
    not-int v9, v9

    .line 49
    shl-long/2addr v14, v9

    .line 50
    or-long/2addr v11, v14

    .line 51
    const-wide v9, 0x101010101010101L

    .line 52
    .line 53
    .line 54
    .line 55
    .line 56
    mul-long/2addr v7, v9

    .line 57
    xor-long/2addr v7, v11

    .line 58
    const-wide v9, -0x101010101010101L

    .line 59
    .line 60
    .line 61
    .line 62
    .line 63
    add-long/2addr v9, v7

    .line 64
    not-long v7, v7

    .line 65
    and-long/2addr v9, v7

    .line 66
    const-wide v7, -0x7f7f7f7f7f7f7f80L    # -2.937446524422997E-306

    .line 67
    .line 68
    .line 69
    .line 70
    .line 71
    and-long/2addr v9, v7

    .line 72
    :goto_2
    const-wide/16 v14, 0x0

    .line 73
    .line 74
    cmp-long v16, v9, v14

    .line 75
    .line 76
    const/16 v17, -0x1

    .line 77
    .line 78
    const/16 v2, 0x8

    .line 79
    .line 80
    const/16 v19, 0x6

    .line 81
    .line 82
    if-eqz v16, :cond_1

    .line 83
    .line 84
    invoke-static {v9, v10}, Ljava/lang/Long;->numberOfTrailingZeros(J)I

    .line 85
    .line 86
    .line 87
    move-result v16

    .line 88
    ushr-int/lit8 v16, v16, 0x3

    .line 89
    .line 90
    add-int v16, v5, v16

    .line 91
    .line 92
    and-int v16, v16, v4

    .line 93
    .line 94
    move-wide/from16 v20, v7

    .line 95
    .line 96
    iget-object v7, v0, Lbao;->b:[Ljava/lang/Object;

    .line 97
    .line 98
    aget-object v7, v7, v16

    .line 99
    .line 100
    invoke-static {v7, v1}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 101
    .line 102
    .line 103
    move-result v7

    .line 104
    if-nez v7, :cond_2

    .line 105
    .line 106
    const-wide/16 v7, -0x1

    .line 107
    .line 108
    add-long/2addr v7, v9

    .line 109
    and-long/2addr v9, v7

    .line 110
    move-wide/from16 v7, v20

    .line 111
    .line 112
    goto :goto_2

    .line 113
    :cond_1
    move-wide/from16 v20, v7

    .line 114
    .line 115
    not-long v7, v11

    .line 116
    shl-long v7, v7, v19

    .line 117
    .line 118
    and-long/2addr v11, v7

    .line 119
    and-long v11, v11, v20

    .line 120
    .line 121
    cmp-long v7, v11, v14

    .line 122
    .line 123
    if-eqz v7, :cond_8

    .line 124
    .line 125
    move/from16 v16, v17

    .line 126
    .line 127
    :cond_2
    const/4 v1, 0x0

    .line 128
    if-ltz v16, :cond_7

    .line 129
    .line 130
    iget v3, v0, Lbao;->e:I

    .line 131
    .line 132
    add-int/lit8 v3, v3, -0x1

    .line 133
    .line 134
    iput v3, v0, Lbao;->e:I

    .line 135
    .line 136
    iget-object v3, v0, Lbao;->a:[J

    .line 137
    .line 138
    iget v4, v0, Lbao;->d:I

    .line 139
    .line 140
    ushr-int/lit8 v5, v16, 0x3

    .line 141
    .line 142
    aget-wide v6, v3, v5

    .line 143
    .line 144
    and-int/lit8 v8, v16, 0x7

    .line 145
    .line 146
    shl-int/lit8 v8, v8, 0x3

    .line 147
    .line 148
    ushr-long/2addr v6, v8

    .line 149
    add-int/lit8 v9, v5, 0x1

    .line 150
    .line 151
    aget-wide v9, v3, v9

    .line 152
    .line 153
    shl-long/2addr v9, v13

    .line 154
    add-int/lit8 v11, v16, -0x8

    .line 155
    .line 156
    and-int/2addr v11, v4

    .line 157
    ushr-int/lit8 v12, v11, 0x3

    .line 158
    .line 159
    aget-wide v22, v3, v12

    .line 160
    .line 161
    and-int/lit8 v11, v11, 0x7

    .line 162
    .line 163
    shl-int/lit8 v11, v11, 0x3

    .line 164
    .line 165
    ushr-long v22, v22, v11

    .line 166
    .line 167
    add-int/2addr v12, v13

    .line 168
    aget-wide v24, v3, v12

    .line 169
    .line 170
    shl-long v24, v24, v13

    .line 171
    .line 172
    not-int v12, v8

    .line 173
    shl-long/2addr v9, v12

    .line 174
    or-long/2addr v6, v9

    .line 175
    not-long v9, v6

    .line 176
    shl-long v9, v9, v19

    .line 177
    .line 178
    and-long/2addr v6, v9

    .line 179
    and-long v6, v6, v20

    .line 180
    .line 181
    not-int v9, v11

    .line 182
    shl-long v24, v24, v9

    .line 183
    .line 184
    or-long v9, v22, v24

    .line 185
    .line 186
    not-long v11, v9

    .line 187
    shl-long v11, v11, v19

    .line 188
    .line 189
    and-long/2addr v9, v11

    .line 190
    and-long v9, v9, v20

    .line 191
    .line 192
    invoke-static {v6, v7}, Ljava/lang/Long;->numberOfTrailingZeros(J)I

    .line 193
    .line 194
    .line 195
    move-result v11

    .line 196
    invoke-static {v9, v10}, Ljava/lang/Long;->numberOfLeadingZeros(J)I

    .line 197
    .line 198
    .line 199
    move-result v12

    .line 200
    add-int/2addr v11, v12

    .line 201
    aget-wide v19, v3, v5

    .line 202
    .line 203
    const-wide/16 v21, 0xff

    .line 204
    .line 205
    move-wide/from16 v23, v14

    .line 206
    .line 207
    shl-long v14, v21, v8

    .line 208
    .line 209
    not-long v14, v14

    .line 210
    and-long v19, v19, v14

    .line 211
    .line 212
    ushr-int/lit8 v11, v11, 0x3

    .line 213
    .line 214
    if-ge v11, v2, :cond_3

    .line 215
    .line 216
    move v2, v13

    .line 217
    goto :goto_3

    .line 218
    :cond_3
    const/4 v2, 0x0

    .line 219
    :goto_3
    cmp-long v9, v9, v23

    .line 220
    .line 221
    if-eqz v9, :cond_4

    .line 222
    .line 223
    move v9, v13

    .line 224
    goto :goto_4

    .line 225
    :cond_4
    const/4 v9, 0x0

    .line 226
    :goto_4
    cmp-long v6, v6, v23

    .line 227
    .line 228
    if-eqz v6, :cond_5

    .line 229
    .line 230
    move/from16 v18, v13

    .line 231
    .line 232
    goto :goto_5

    .line 233
    :cond_5
    const/16 v18, 0x0

    .line 234
    .line 235
    :goto_5
    and-int v18, v18, v9

    .line 236
    .line 237
    and-int v2, v18, v2

    .line 238
    .line 239
    if-eq v13, v2, :cond_6

    .line 240
    .line 241
    const-wide/16 v6, 0xfe

    .line 242
    .line 243
    goto :goto_6

    .line 244
    :cond_6
    const-wide/16 v6, 0x80

    .line 245
    .line 246
    :goto_6
    shl-long/2addr v6, v8

    .line 247
    or-long v19, v19, v6

    .line 248
    .line 249
    aput-wide v19, v3, v5

    .line 250
    .line 251
    add-int/lit8 v5, v16, -0x7

    .line 252
    .line 253
    and-int/2addr v5, v4

    .line 254
    add-int/lit8 v5, v5, 0x7

    .line 255
    .line 256
    shr-int/lit8 v5, v5, 0x3

    .line 257
    .line 258
    aput-wide v19, v3, v5

    .line 259
    .line 260
    iget v3, v0, Lbao;->g:I

    .line 261
    .line 262
    add-int/2addr v3, v2

    .line 263
    iput v3, v0, Lbao;->g:I

    .line 264
    .line 265
    iget-object v2, v0, Lbao;->b:[Ljava/lang/Object;

    .line 266
    .line 267
    aput-object v1, v2, v16

    .line 268
    .line 269
    iget-object v0, v0, Lbao;->c:[Ljava/lang/Object;

    .line 270
    .line 271
    aget-object v2, v0, v16

    .line 272
    .line 273
    aput-object v1, v0, v16

    .line 274
    .line 275
    move-object v1, v2

    .line 276
    :cond_7
    return-object v1

    .line 277
    :cond_8
    add-int/2addr v6, v2

    .line 278
    add-int/2addr v5, v6

    .line 279
    and-int/2addr v5, v4

    .line 280
    goto/16 :goto_1
.end method

.method public final equals(Ljava/lang/Object;)Z
    .locals 27

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    if-ne v1, v0, :cond_0

    .line 6
    .line 7
    const/4 v2, 0x1

    .line 8
    return v2

    .line 9
    :cond_0
    instance-of v3, v1, Lbao;

    .line 10
    .line 11
    if-eqz v3, :cond_4

    .line 12
    .line 13
    check-cast v1, Lbao;

    .line 14
    .line 15
    iget v3, v1, Lbao;->e:I

    .line 16
    .line 17
    iget v5, v0, Lbao;->e:I

    .line 18
    .line 19
    if-ne v3, v5, :cond_4

    .line 20
    .line 21
    iget-object v3, v0, Lbao;->b:[Ljava/lang/Object;

    .line 22
    .line 23
    iget-object v5, v0, Lbao;->c:[Ljava/lang/Object;

    .line 24
    .line 25
    iget-object v0, v0, Lbao;->a:[J

    .line 26
    .line 27
    array-length v6, v0

    .line 28
    add-int/lit8 v6, v6, -0x2

    .line 29
    .line 30
    const/4 v7, 0x0

    .line 31
    :goto_0
    if-gt v7, v6, :cond_7

    .line 32
    .line 33
    aget-wide v8, v0, v7

    .line 34
    .line 35
    not-long v8, v8

    .line 36
    const-wide v10, -0x7f7f7f7f7f7f7f80L    # -2.937446524422997E-306

    .line 37
    .line 38
    .line 39
    .line 40
    .line 41
    and-long/2addr v8, v10

    .line 42
    :goto_1
    const-wide/16 v12, 0x0

    .line 43
    .line 44
    cmp-long v14, v8, v12

    .line 45
    .line 46
    if-eqz v14, :cond_6

    .line 47
    .line 48
    shl-int/lit8 v14, v7, 0x3

    .line 49
    .line 50
    invoke-static {v8, v9}, Ljava/lang/Long;->numberOfTrailingZeros(J)I

    .line 51
    .line 52
    .line 53
    move-result v15

    .line 54
    ushr-int/lit8 v15, v15, 0x3

    .line 55
    .line 56
    add-int/2addr v14, v15

    .line 57
    aget-object v15, v3, v14

    .line 58
    .line 59
    aget-object v14, v5, v14

    .line 60
    .line 61
    if-eqz v15, :cond_1

    .line 62
    .line 63
    invoke-virtual {v15}, Ljava/lang/Object;->hashCode()I

    .line 64
    .line 65
    .line 66
    move-result v16

    .line 67
    goto :goto_2

    .line 68
    :cond_1
    const/16 v16, 0x0

    .line 69
    .line 70
    :goto_2
    const/16 v17, 0x1

    .line 71
    .line 72
    iget v2, v1, Lbao;->d:I

    .line 73
    .line 74
    ushr-int/lit8 v18, v16, 0x10

    .line 75
    .line 76
    xor-int v16, v16, v18

    .line 77
    .line 78
    const v18, -0x3361d2af    # -8.293031E7f

    .line 79
    .line 80
    .line 81
    mul-int v16, v16, v18

    .line 82
    .line 83
    ushr-int/lit8 v18, v16, 0x10

    .line 84
    .line 85
    xor-int v16, v16, v18

    .line 86
    .line 87
    ushr-int/lit8 v18, v16, 0x7

    .line 88
    .line 89
    and-int v18, v18, v2

    .line 90
    .line 91
    const/16 v19, 0x0

    .line 92
    .line 93
    :goto_3
    and-int/lit8 v4, v16, 0x7f

    .line 94
    .line 95
    move-wide/from16 p0, v10

    .line 96
    .line 97
    iget-object v10, v1, Lbao;->a:[J

    .line 98
    .line 99
    ushr-int/lit8 v11, v18, 0x3

    .line 100
    .line 101
    and-int/lit8 v20, v18, 0x7

    .line 102
    .line 103
    move-wide/from16 v21, v12

    .line 104
    .line 105
    shl-int/lit8 v12, v20, 0x3

    .line 106
    .line 107
    aget-wide v23, v10, v11

    .line 108
    .line 109
    ushr-long v23, v23, v12

    .line 110
    .line 111
    add-int/lit8 v11, v11, 0x1

    .line 112
    .line 113
    aget-wide v25, v10, v11

    .line 114
    .line 115
    shl-long v25, v25, v17

    .line 116
    .line 117
    int-to-long v10, v4

    .line 118
    not-int v4, v12

    .line 119
    shl-long v25, v25, v4

    .line 120
    .line 121
    or-long v12, v23, v25

    .line 122
    .line 123
    const-wide v23, 0x101010101010101L

    .line 124
    .line 125
    .line 126
    .line 127
    .line 128
    mul-long v10, v10, v23

    .line 129
    .line 130
    xor-long/2addr v10, v12

    .line 131
    const-wide v23, -0x101010101010101L

    .line 132
    .line 133
    .line 134
    .line 135
    .line 136
    add-long v23, v10, v23

    .line 137
    .line 138
    not-long v10, v10

    .line 139
    and-long v23, v23, v10

    .line 140
    .line 141
    and-long v23, v23, p0

    .line 142
    .line 143
    :goto_4
    cmp-long v4, v23, v21

    .line 144
    .line 145
    if-eqz v4, :cond_2

    .line 146
    .line 147
    invoke-static/range {v23 .. v24}, Ljava/lang/Long;->numberOfTrailingZeros(J)I

    .line 148
    .line 149
    .line 150
    move-result v4

    .line 151
    ushr-int/lit8 v4, v4, 0x3

    .line 152
    .line 153
    add-int v4, v18, v4

    .line 154
    .line 155
    and-int/2addr v4, v2

    .line 156
    const-wide/16 v25, -0x1

    .line 157
    .line 158
    iget-object v10, v1, Lbao;->b:[Ljava/lang/Object;

    .line 159
    .line 160
    aget-object v10, v10, v4

    .line 161
    .line 162
    invoke-static {v10, v15}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 163
    .line 164
    .line 165
    move-result v10

    .line 166
    if-nez v10, :cond_3

    .line 167
    .line 168
    add-long v10, v23, v25

    .line 169
    .line 170
    and-long v23, v23, v10

    .line 171
    .line 172
    goto :goto_4

    .line 173
    :cond_2
    const-wide/16 v25, -0x1

    .line 174
    .line 175
    not-long v10, v12

    .line 176
    const/4 v4, 0x6

    .line 177
    shl-long/2addr v10, v4

    .line 178
    and-long/2addr v12, v10

    .line 179
    and-long v12, v12, p0

    .line 180
    .line 181
    cmp-long v4, v12, v21

    .line 182
    .line 183
    if-eqz v4, :cond_5

    .line 184
    .line 185
    const/4 v4, -0x1

    .line 186
    :cond_3
    if-ltz v4, :cond_4

    .line 187
    .line 188
    iget-object v2, v1, Lbao;->c:[Ljava/lang/Object;

    .line 189
    .line 190
    aget-object v2, v2, v4

    .line 191
    .line 192
    invoke-static {v14, v2}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 193
    .line 194
    .line 195
    move-result v2

    .line 196
    if-eqz v2, :cond_4

    .line 197
    .line 198
    add-long v10, v8, v25

    .line 199
    .line 200
    and-long/2addr v8, v10

    .line 201
    move-wide/from16 v10, p0

    .line 202
    .line 203
    goto/16 :goto_1

    .line 204
    .line 205
    :cond_4
    const/4 v2, 0x0

    .line 206
    goto :goto_5

    .line 207
    :cond_5
    add-int/lit8 v19, v19, 0x8

    .line 208
    .line 209
    add-int v18, v18, v19

    .line 210
    .line 211
    and-int v18, v18, v2

    .line 212
    .line 213
    move-wide/from16 v10, p0

    .line 214
    .line 215
    move-wide/from16 v12, v21

    .line 216
    .line 217
    goto :goto_3

    .line 218
    :cond_6
    add-int/lit8 v7, v7, 0x1

    .line 219
    .line 220
    goto/16 :goto_0

    .line 221
    .line 222
    :cond_7
    const/16 v17, 0x1

    .line 223
    .line 224
    move/from16 v2, v17

    .line 225
    .line 226
    :goto_5
    return v2
.end method

.method public final f(Ljava/lang/Object;Ljava/lang/Object;)V
    .locals 40

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    if-eqz v1, :cond_0

    .line 7
    .line 8
    invoke-virtual {v1}, Ljava/lang/Object;->hashCode()I

    .line 9
    .line 10
    .line 11
    move-result v3

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    move v3, v2

    .line 14
    :goto_0
    ushr-int/lit8 v4, v3, 0x10

    .line 15
    .line 16
    xor-int/2addr v3, v4

    .line 17
    const v4, -0x3361d2af    # -8.293031E7f

    .line 18
    .line 19
    .line 20
    mul-int/2addr v3, v4

    .line 21
    ushr-int/lit8 v5, v3, 0x10

    .line 22
    .line 23
    xor-int/2addr v3, v5

    .line 24
    ushr-int/lit8 v5, v3, 0x7

    .line 25
    .line 26
    iget v6, v0, Lbao;->d:I

    .line 27
    .line 28
    and-int/2addr v5, v6

    .line 29
    and-int/lit8 v3, v3, 0x7f

    .line 30
    .line 31
    int-to-long v7, v3

    .line 32
    const/4 v3, -0x1

    .line 33
    move v10, v2

    .line 34
    move v9, v3

    .line 35
    :goto_1
    const-wide v11, 0x101010101010101L

    .line 36
    .line 37
    .line 38
    .line 39
    .line 40
    mul-long/2addr v11, v7

    .line 41
    iget-object v13, v0, Lbao;->a:[J

    .line 42
    .line 43
    and-int/lit8 v14, v5, 0x7

    .line 44
    .line 45
    ushr-int/lit8 v15, v5, 0x3

    .line 46
    .line 47
    aget-wide v16, v13, v15

    .line 48
    .line 49
    shl-int/lit8 v14, v14, 0x3

    .line 50
    .line 51
    ushr-long v16, v16, v14

    .line 52
    .line 53
    const/16 v18, 0x1

    .line 54
    .line 55
    add-int/lit8 v15, v15, 0x1

    .line 56
    .line 57
    aget-wide v19, v13, v15

    .line 58
    .line 59
    shl-long v19, v19, v18

    .line 60
    .line 61
    not-int v13, v14

    .line 62
    shl-long v19, v19, v13

    .line 63
    .line 64
    or-long v13, v16, v19

    .line 65
    .line 66
    move v15, v4

    .line 67
    move/from16 v16, v5

    .line 68
    .line 69
    xor-long v4, v13, v11

    .line 70
    .line 71
    const-wide v19, -0x101010101010101L

    .line 72
    .line 73
    .line 74
    .line 75
    .line 76
    add-long v19, v4, v19

    .line 77
    .line 78
    not-long v4, v4

    .line 79
    and-long v19, v19, v4

    .line 80
    .line 81
    const-wide v4, -0x7f7f7f7f7f7f7f80L    # -2.937446524422997E-306

    .line 82
    .line 83
    .line 84
    .line 85
    .line 86
    and-long v19, v19, v4

    .line 87
    .line 88
    :goto_2
    const-wide/16 v21, 0x0

    .line 89
    .line 90
    cmp-long v17, v19, v21

    .line 91
    .line 92
    const-wide/16 v23, -0x1

    .line 93
    .line 94
    if-eqz v17, :cond_2

    .line 95
    .line 96
    invoke-static/range {v19 .. v20}, Ljava/lang/Long;->numberOfTrailingZeros(J)I

    .line 97
    .line 98
    .line 99
    move-result v17

    .line 100
    ushr-int/lit8 v17, v17, 0x3

    .line 101
    .line 102
    add-int v17, v16, v17

    .line 103
    .line 104
    and-int v17, v17, v6

    .line 105
    .line 106
    move/from16 v25, v15

    .line 107
    .line 108
    iget-object v15, v0, Lbao;->b:[Ljava/lang/Object;

    .line 109
    .line 110
    aget-object v15, v15, v17

    .line 111
    .line 112
    invoke-static {v15, v1}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 113
    .line 114
    .line 115
    move-result v15

    .line 116
    if-eqz v15, :cond_1

    .line 117
    .line 118
    move/from16 v1, v17

    .line 119
    .line 120
    goto/16 :goto_13

    .line 121
    .line 122
    :cond_1
    add-long v23, v19, v23

    .line 123
    .line 124
    and-long v19, v19, v23

    .line 125
    .line 126
    move/from16 v15, v25

    .line 127
    .line 128
    goto :goto_2

    .line 129
    :cond_2
    move-wide/from16 v19, v4

    .line 130
    .line 131
    move/from16 v25, v15

    .line 132
    .line 133
    not-long v4, v13

    .line 134
    const/4 v15, 0x7

    .line 135
    shl-long v26, v4, v15

    .line 136
    .line 137
    and-long v26, v13, v26

    .line 138
    .line 139
    and-long v26, v26, v19

    .line 140
    .line 141
    cmp-long v17, v26, v21

    .line 142
    .line 143
    move/from16 v28, v15

    .line 144
    .line 145
    const/16 v15, 0x8

    .line 146
    .line 147
    if-eqz v17, :cond_1a

    .line 148
    .line 149
    if-ne v9, v3, :cond_3

    .line 150
    .line 151
    invoke-static/range {v26 .. v27}, Ljava/lang/Long;->numberOfTrailingZeros(J)I

    .line 152
    .line 153
    .line 154
    move-result v9

    .line 155
    ushr-int/lit8 v9, v9, 0x3

    .line 156
    .line 157
    add-int v9, v16, v9

    .line 158
    .line 159
    and-int/2addr v9, v6

    .line 160
    :cond_3
    const/16 v17, 0x6

    .line 161
    .line 162
    shl-long v4, v4, v17

    .line 163
    .line 164
    and-long/2addr v13, v4

    .line 165
    and-long v13, v13, v19

    .line 166
    .line 167
    cmp-long v4, v13, v21

    .line 168
    .line 169
    if-eqz v4, :cond_1a

    .line 170
    .line 171
    iget v3, v0, Lbao;->g:I

    .line 172
    .line 173
    iget-object v4, v0, Lbao;->a:[J

    .line 174
    .line 175
    shr-int/lit8 v5, v9, 0x3

    .line 176
    .line 177
    aget-wide v5, v4, v5

    .line 178
    .line 179
    and-int/lit8 v7, v9, 0x7

    .line 180
    .line 181
    shl-int/lit8 v7, v7, 0x3

    .line 182
    .line 183
    shr-long/2addr v5, v7

    .line 184
    const-wide/16 v13, 0xff

    .line 185
    .line 186
    and-long/2addr v5, v13

    .line 187
    const-wide/16 v16, 0xfe

    .line 188
    .line 189
    cmp-long v5, v5, v16

    .line 190
    .line 191
    if-nez v5, :cond_4

    .line 192
    .line 193
    move/from16 v5, v18

    .line 194
    .line 195
    goto :goto_3

    .line 196
    :cond_4
    move v5, v2

    .line 197
    :goto_3
    if-nez v3, :cond_18

    .line 198
    .line 199
    if-nez v5, :cond_17

    .line 200
    .line 201
    if-eqz v1, :cond_5

    .line 202
    .line 203
    invoke-virtual {v1}, Ljava/lang/Object;->hashCode()I

    .line 204
    .line 205
    .line 206
    move-result v3

    .line 207
    goto :goto_4

    .line 208
    :cond_5
    move v3, v2

    .line 209
    :goto_4
    ushr-int/lit8 v4, v3, 0x10

    .line 210
    .line 211
    xor-int/2addr v3, v4

    .line 212
    mul-int v3, v3, v25

    .line 213
    .line 214
    ushr-int/lit8 v4, v3, 0x10

    .line 215
    .line 216
    iget v5, v0, Lbao;->d:I

    .line 217
    .line 218
    if-le v5, v15, :cond_10

    .line 219
    .line 220
    iget v6, v0, Lbao;->e:I

    .line 221
    .line 222
    int-to-long v7, v6

    .line 223
    int-to-long v9, v5

    .line 224
    const/4 v11, 0x5

    .line 225
    shl-long/2addr v7, v11

    .line 226
    const-wide/16 v11, 0x19

    .line 227
    .line 228
    mul-long/2addr v9, v11

    .line 229
    cmp-long v7, v7, v9

    .line 230
    .line 231
    if-gtz v7, :cond_10

    .line 232
    .line 233
    iget-object v7, v0, Lbao;->a:[J

    .line 234
    .line 235
    if-nez v6, :cond_7

    .line 236
    .line 237
    array-length v5, v7

    .line 238
    if-nez v7, :cond_6

    .line 239
    .line 240
    const-string v6, "<this>"

    .line 241
    .line 242
    invoke-static {v6}, Lacyo;->i(Ljava/lang/String;)V

    .line 243
    .line 244
    .line 245
    :cond_6
    move-wide/from16 v8, v19

    .line 246
    .line 247
    invoke-static {v7, v2, v5, v8, v9}, Ljava/util/Arrays;->fill([JIIJ)V

    .line 248
    .line 249
    .line 250
    iget-object v5, v0, Lbao;->a:[J

    .line 251
    .line 252
    iget v6, v0, Lbao;->d:I

    .line 253
    .line 254
    ushr-int/lit8 v7, v6, 0x3

    .line 255
    .line 256
    and-int/lit8 v6, v6, 0x7

    .line 257
    .line 258
    shl-int/lit8 v6, v6, 0x3

    .line 259
    .line 260
    aget-wide v8, v5, v7

    .line 261
    .line 262
    shl-long v10, v13, v6

    .line 263
    .line 264
    move/from16 v26, v2

    .line 265
    .line 266
    move v6, v3

    .line 267
    not-long v2, v10

    .line 268
    and-long/2addr v8, v2

    .line 269
    or-long/2addr v8, v10

    .line 270
    aput-wide v8, v5, v7

    .line 271
    .line 272
    invoke-direct {v0}, Lbao;->g()V

    .line 273
    .line 274
    .line 275
    move/from16 v34, v4

    .line 276
    .line 277
    move-wide/from16 v29, v13

    .line 278
    .line 279
    goto/16 :goto_10

    .line 280
    .line 281
    :cond_7
    move/from16 v26, v2

    .line 282
    .line 283
    move v6, v3

    .line 284
    iget-object v2, v0, Lbao;->b:[Ljava/lang/Object;

    .line 285
    .line 286
    iget-object v3, v0, Lbao;->c:[Ljava/lang/Object;

    .line 287
    .line 288
    add-int/lit8 v8, v5, 0x7

    .line 289
    .line 290
    move/from16 v9, v26

    .line 291
    .line 292
    :goto_5
    shr-int/lit8 v10, v8, 0x3

    .line 293
    .line 294
    if-ge v9, v10, :cond_8

    .line 295
    .line 296
    aget-wide v10, v7, v9

    .line 297
    .line 298
    const-wide v19, -0x7f7f7f7f7f7f7f80L    # -2.937446524422997E-306

    .line 299
    .line 300
    .line 301
    .line 302
    .line 303
    and-long v10, v10, v19

    .line 304
    .line 305
    move-wide/from16 v29, v13

    .line 306
    .line 307
    not-long v13, v10

    .line 308
    ushr-long v10, v10, v28

    .line 309
    .line 310
    add-long/2addr v13, v10

    .line 311
    const-wide v10, -0x101010101010102L

    .line 312
    .line 313
    .line 314
    .line 315
    .line 316
    and-long/2addr v13, v10

    .line 317
    aput-wide v13, v7, v9

    .line 318
    .line 319
    add-int/lit8 v9, v9, 0x1

    .line 320
    .line 321
    move-wide/from16 v13, v29

    .line 322
    .line 323
    goto :goto_5

    .line 324
    :cond_8
    move-wide/from16 v29, v13

    .line 325
    .line 326
    invoke-static {v7}, Lacsp;->k([J)I

    .line 327
    .line 328
    .line 329
    move-result v8

    .line 330
    add-int/lit8 v9, v8, -0x1

    .line 331
    .line 332
    aget-wide v10, v7, v9

    .line 333
    .line 334
    const-wide v12, 0xffffffffffffffL

    .line 335
    .line 336
    .line 337
    .line 338
    .line 339
    and-long/2addr v10, v12

    .line 340
    const-wide/high16 v12, -0x100000000000000L

    .line 341
    .line 342
    or-long/2addr v10, v12

    .line 343
    aput-wide v10, v7, v9

    .line 344
    .line 345
    aget-wide v9, v7, v26

    .line 346
    .line 347
    aput-wide v9, v7, v8

    .line 348
    .line 349
    iget v8, v0, Lbao;->e:I

    .line 350
    .line 351
    move/from16 v9, v26

    .line 352
    .line 353
    :goto_6
    if-eq v9, v5, :cond_f

    .line 354
    .line 355
    shr-int/lit8 v10, v9, 0x3

    .line 356
    .line 357
    aget-wide v10, v7, v10

    .line 358
    .line 359
    and-int/lit8 v12, v9, 0x7

    .line 360
    .line 361
    shl-int/lit8 v12, v12, 0x3

    .line 362
    .line 363
    shr-long/2addr v10, v12

    .line 364
    and-long v10, v10, v29

    .line 365
    .line 366
    const-wide/16 v13, 0x80

    .line 367
    .line 368
    cmp-long v23, v10, v13

    .line 369
    .line 370
    if-eqz v23, :cond_9

    .line 371
    .line 372
    cmp-long v10, v10, v16

    .line 373
    .line 374
    if-eqz v10, :cond_a

    .line 375
    .line 376
    :cond_9
    add-int/lit8 v9, v9, 0x1

    .line 377
    .line 378
    move-object/from16 v27, v2

    .line 379
    .line 380
    goto/16 :goto_a

    .line 381
    .line 382
    :cond_a
    add-int/lit8 v8, v8, -0x1

    .line 383
    .line 384
    aget-object v10, v2, v9

    .line 385
    .line 386
    if-eqz v10, :cond_b

    .line 387
    .line 388
    invoke-virtual {v10}, Ljava/lang/Object;->hashCode()I

    .line 389
    .line 390
    .line 391
    move-result v10

    .line 392
    goto :goto_7

    .line 393
    :cond_b
    move/from16 v10, v26

    .line 394
    .line 395
    :goto_7
    ushr-int/lit8 v11, v10, 0x10

    .line 396
    .line 397
    xor-int/2addr v10, v11

    .line 398
    mul-int v10, v10, v25

    .line 399
    .line 400
    ushr-int/lit8 v11, v10, 0x10

    .line 401
    .line 402
    xor-int/2addr v10, v11

    .line 403
    and-int/lit8 v11, v10, 0x7f

    .line 404
    .line 405
    ushr-int/lit8 v10, v10, 0x7

    .line 406
    .line 407
    and-int/2addr v10, v5

    .line 408
    move/from16 v23, v10

    .line 409
    .line 410
    move/from16 v24, v26

    .line 411
    .line 412
    :goto_8
    ushr-int/lit8 v27, v23, 0x3

    .line 413
    .line 414
    and-int/lit8 v31, v23, 0x7

    .line 415
    .line 416
    move-wide/from16 v32, v13

    .line 417
    .line 418
    shl-int/lit8 v13, v31, 0x3

    .line 419
    .line 420
    aget-wide v34, v7, v27

    .line 421
    .line 422
    ushr-long v34, v34, v13

    .line 423
    .line 424
    add-int/lit8 v27, v27, 0x1

    .line 425
    .line 426
    aget-wide v36, v7, v27

    .line 427
    .line 428
    shl-long v36, v36, v18

    .line 429
    .line 430
    not-int v13, v13

    .line 431
    shl-long v36, v36, v13

    .line 432
    .line 433
    or-long v13, v34, v36

    .line 434
    .line 435
    move-object/from16 v27, v2

    .line 436
    .line 437
    not-long v1, v13

    .line 438
    shl-long v1, v1, v28

    .line 439
    .line 440
    and-long/2addr v13, v1

    .line 441
    const-wide v19, -0x7f7f7f7f7f7f7f80L    # -2.937446524422997E-306

    .line 442
    .line 443
    .line 444
    .line 445
    .line 446
    and-long v13, v13, v19

    .line 447
    .line 448
    cmp-long v1, v13, v21

    .line 449
    .line 450
    if-eqz v1, :cond_e

    .line 451
    .line 452
    int-to-long v1, v11

    .line 453
    invoke-static {v13, v14}, Ljava/lang/Long;->numberOfTrailingZeros(J)I

    .line 454
    .line 455
    .line 456
    move-result v11

    .line 457
    ushr-int/lit8 v11, v11, 0x3

    .line 458
    .line 459
    add-int v23, v23, v11

    .line 460
    .line 461
    and-int v23, v23, v5

    .line 462
    .line 463
    sub-int v11, v23, v10

    .line 464
    .line 465
    and-int/2addr v11, v5

    .line 466
    shr-int/lit8 v11, v11, 0x3

    .line 467
    .line 468
    sub-int v10, v9, v10

    .line 469
    .line 470
    and-int/2addr v10, v5

    .line 471
    shr-int/lit8 v10, v10, 0x3

    .line 472
    .line 473
    if-ne v11, v10, :cond_c

    .line 474
    .line 475
    shl-long v13, v29, v12

    .line 476
    .line 477
    ushr-int/lit8 v10, v9, 0x3

    .line 478
    .line 479
    not-long v13, v13

    .line 480
    aget-wide v23, v7, v10

    .line 481
    .line 482
    and-long v23, v23, v13

    .line 483
    .line 484
    shl-long/2addr v1, v12

    .line 485
    or-long v23, v23, v1

    .line 486
    .line 487
    aput-wide v23, v7, v10

    .line 488
    .line 489
    invoke-static {v7}, Lacsp;->k([J)I

    .line 490
    .line 491
    .line 492
    move-result v1

    .line 493
    aget-wide v10, v7, v26

    .line 494
    .line 495
    aput-wide v10, v7, v1

    .line 496
    .line 497
    if-eqz v8, :cond_f

    .line 498
    .line 499
    add-int/lit8 v9, v9, 0x1

    .line 500
    .line 501
    goto :goto_a

    .line 502
    :cond_c
    ushr-int/lit8 v10, v23, 0x3

    .line 503
    .line 504
    shr-int/lit8 v11, v23, 0x3

    .line 505
    .line 506
    aget-wide v13, v7, v11

    .line 507
    .line 508
    and-int/lit8 v11, v23, 0x7

    .line 509
    .line 510
    shl-int/lit8 v11, v11, 0x3

    .line 511
    .line 512
    shl-long/2addr v1, v11

    .line 513
    move-wide/from16 v34, v1

    .line 514
    .line 515
    shl-long v1, v29, v11

    .line 516
    .line 517
    not-long v1, v1

    .line 518
    shr-long/2addr v13, v11

    .line 519
    and-long v13, v13, v29

    .line 520
    .line 521
    cmp-long v11, v13, v32

    .line 522
    .line 523
    if-nez v11, :cond_d

    .line 524
    .line 525
    shl-long v13, v29, v12

    .line 526
    .line 527
    ushr-int/lit8 v11, v9, 0x3

    .line 528
    .line 529
    not-long v13, v13

    .line 530
    aget-wide v36, v7, v10

    .line 531
    .line 532
    and-long v36, v36, v1

    .line 533
    .line 534
    or-long v36, v36, v34

    .line 535
    .line 536
    aput-wide v36, v7, v10

    .line 537
    .line 538
    aget-wide v1, v7, v11

    .line 539
    .line 540
    and-long/2addr v1, v13

    .line 541
    shl-long v13, v32, v12

    .line 542
    .line 543
    or-long/2addr v1, v13

    .line 544
    aput-wide v1, v7, v11

    .line 545
    .line 546
    aget-object v1, v27, v9

    .line 547
    .line 548
    aput-object v1, v27, v23

    .line 549
    .line 550
    const/4 v1, 0x0

    .line 551
    aput-object v1, v27, v9

    .line 552
    .line 553
    aget-object v2, v3, v9

    .line 554
    .line 555
    aput-object v2, v3, v23

    .line 556
    .line 557
    aput-object v1, v3, v9

    .line 558
    .line 559
    goto :goto_9

    .line 560
    :cond_d
    aget-wide v11, v7, v10

    .line 561
    .line 562
    and-long/2addr v11, v1

    .line 563
    or-long v11, v11, v34

    .line 564
    .line 565
    aput-wide v11, v7, v10

    .line 566
    .line 567
    aget-object v1, v27, v23

    .line 568
    .line 569
    aget-object v2, v27, v9

    .line 570
    .line 571
    aput-object v2, v27, v23

    .line 572
    .line 573
    aput-object v1, v27, v9

    .line 574
    .line 575
    aget-object v1, v3, v23

    .line 576
    .line 577
    aget-object v2, v3, v9

    .line 578
    .line 579
    aput-object v2, v3, v23

    .line 580
    .line 581
    aput-object v1, v3, v9

    .line 582
    .line 583
    add-int/lit8 v9, v9, -0x1

    .line 584
    .line 585
    :goto_9
    invoke-static {v7}, Lacsp;->k([J)I

    .line 586
    .line 587
    .line 588
    move-result v1

    .line 589
    aget-wide v10, v7, v26

    .line 590
    .line 591
    aput-wide v10, v7, v1

    .line 592
    .line 593
    if-eqz v8, :cond_f

    .line 594
    .line 595
    add-int/lit8 v9, v9, 0x1

    .line 596
    .line 597
    :goto_a
    move-object/from16 v2, v27

    .line 598
    .line 599
    goto/16 :goto_6

    .line 600
    .line 601
    :cond_e
    add-int/lit8 v24, v24, 0x8

    .line 602
    .line 603
    add-int v23, v23, v24

    .line 604
    .line 605
    and-int v23, v23, v5

    .line 606
    .line 607
    move-object/from16 v2, v27

    .line 608
    .line 609
    move-wide/from16 v13, v32

    .line 610
    .line 611
    goto/16 :goto_8

    .line 612
    .line 613
    :cond_f
    invoke-direct {v0}, Lbao;->g()V

    .line 614
    .line 615
    .line 616
    goto/16 :goto_f

    .line 617
    .line 618
    :cond_10
    move/from16 v26, v2

    .line 619
    .line 620
    move v6, v3

    .line 621
    move-wide/from16 v29, v13

    .line 622
    .line 623
    sget-object v1, Lbap;->a:[J

    .line 624
    .line 625
    iget-object v1, v0, Lbao;->a:[J

    .line 626
    .line 627
    iget-object v2, v0, Lbao;->b:[Ljava/lang/Object;

    .line 628
    .line 629
    iget-object v3, v0, Lbao;->c:[Ljava/lang/Object;

    .line 630
    .line 631
    invoke-static {v5}, Lbap;->b(I)I

    .line 632
    .line 633
    .line 634
    move-result v5

    .line 635
    invoke-direct {v0, v5}, Lbao;->h(I)V

    .line 636
    .line 637
    .line 638
    iget-object v5, v0, Lbao;->a:[J

    .line 639
    .line 640
    iget-object v7, v0, Lbao;->b:[Ljava/lang/Object;

    .line 641
    .line 642
    iget-object v8, v0, Lbao;->c:[Ljava/lang/Object;

    .line 643
    .line 644
    iget v9, v0, Lbao;->d:I

    .line 645
    .line 646
    array-length v10, v1

    .line 647
    add-int/lit8 v10, v10, -0x2

    .line 648
    .line 649
    move/from16 v11, v26

    .line 650
    .line 651
    :goto_b
    if-gt v11, v10, :cond_14

    .line 652
    .line 653
    aget-wide v12, v1, v11

    .line 654
    .line 655
    not-long v12, v12

    .line 656
    const-wide v19, -0x7f7f7f7f7f7f7f80L    # -2.937446524422997E-306

    .line 657
    .line 658
    .line 659
    .line 660
    .line 661
    and-long v12, v12, v19

    .line 662
    .line 663
    :goto_c
    cmp-long v14, v12, v21

    .line 664
    .line 665
    if-eqz v14, :cond_13

    .line 666
    .line 667
    shl-int/lit8 v14, v11, 0x3

    .line 668
    .line 669
    invoke-static {v12, v13}, Ljava/lang/Long;->numberOfTrailingZeros(J)I

    .line 670
    .line 671
    .line 672
    move-result v27

    .line 673
    ushr-int/lit8 v27, v27, 0x3

    .line 674
    .line 675
    add-int v14, v14, v27

    .line 676
    .line 677
    aget-object v27, v2, v14

    .line 678
    .line 679
    if-eqz v27, :cond_11

    .line 680
    .line 681
    invoke-virtual/range {v27 .. v27}, Ljava/lang/Object;->hashCode()I

    .line 682
    .line 683
    .line 684
    move-result v31

    .line 685
    goto :goto_d

    .line 686
    :cond_11
    move/from16 v31, v26

    .line 687
    .line 688
    :goto_d
    ushr-int/lit8 v32, v31, 0x10

    .line 689
    .line 690
    xor-int v31, v31, v32

    .line 691
    .line 692
    mul-int v31, v31, v25

    .line 693
    .line 694
    ushr-int/lit8 v32, v31, 0x10

    .line 695
    .line 696
    xor-int v31, v31, v32

    .line 697
    .line 698
    ushr-int/lit8 v32, v31, 0x7

    .line 699
    .line 700
    and-int v32, v32, v9

    .line 701
    .line 702
    move/from16 v33, v26

    .line 703
    .line 704
    :goto_e
    ushr-int/lit8 v34, v32, 0x3

    .line 705
    .line 706
    and-int/lit8 v35, v32, 0x7

    .line 707
    .line 708
    move/from16 v36, v15

    .line 709
    .line 710
    shl-int/lit8 v15, v35, 0x3

    .line 711
    .line 712
    aget-wide v37, v5, v34

    .line 713
    .line 714
    ushr-long v37, v37, v15

    .line 715
    .line 716
    add-int/lit8 v34, v34, 0x1

    .line 717
    .line 718
    aget-wide v34, v5, v34

    .line 719
    .line 720
    shl-long v34, v34, v18

    .line 721
    .line 722
    not-int v15, v15

    .line 723
    shl-long v34, v34, v15

    .line 724
    .line 725
    move-object v15, v1

    .line 726
    move-object/from16 v39, v2

    .line 727
    .line 728
    or-long v1, v37, v34

    .line 729
    .line 730
    move-object/from16 v35, v3

    .line 731
    .line 732
    move/from16 v34, v4

    .line 733
    .line 734
    not-long v3, v1

    .line 735
    shl-long v3, v3, v28

    .line 736
    .line 737
    and-long/2addr v1, v3

    .line 738
    const-wide v19, -0x7f7f7f7f7f7f7f80L    # -2.937446524422997E-306

    .line 739
    .line 740
    .line 741
    .line 742
    .line 743
    and-long v1, v1, v19

    .line 744
    .line 745
    cmp-long v3, v1, v21

    .line 746
    .line 747
    if-eqz v3, :cond_12

    .line 748
    .line 749
    invoke-static {v1, v2}, Ljava/lang/Long;->numberOfTrailingZeros(J)I

    .line 750
    .line 751
    .line 752
    move-result v1

    .line 753
    ushr-int/lit8 v1, v1, 0x3

    .line 754
    .line 755
    add-int v32, v32, v1

    .line 756
    .line 757
    and-int v32, v32, v9

    .line 758
    .line 759
    and-int/lit8 v1, v31, 0x7f

    .line 760
    .line 761
    ushr-int/lit8 v2, v32, 0x3

    .line 762
    .line 763
    and-int/lit8 v3, v32, 0x7

    .line 764
    .line 765
    shl-int/lit8 v3, v3, 0x3

    .line 766
    .line 767
    aget-wide v37, v5, v2

    .line 768
    .line 769
    move v4, v2

    .line 770
    move/from16 v31, v3

    .line 771
    .line 772
    shl-long v2, v29, v31

    .line 773
    .line 774
    not-long v2, v2

    .line 775
    and-long v37, v37, v2

    .line 776
    .line 777
    int-to-long v1, v1

    .line 778
    shl-long v1, v1, v31

    .line 779
    .line 780
    or-long v37, v37, v1

    .line 781
    .line 782
    aput-wide v37, v5, v4

    .line 783
    .line 784
    add-int/lit8 v1, v32, -0x7

    .line 785
    .line 786
    and-int/2addr v1, v9

    .line 787
    add-int/lit8 v1, v1, 0x7

    .line 788
    .line 789
    shr-int/lit8 v1, v1, 0x3

    .line 790
    .line 791
    aput-wide v37, v5, v1

    .line 792
    .line 793
    aput-object v27, v7, v32

    .line 794
    .line 795
    aget-object v1, v35, v14

    .line 796
    .line 797
    aput-object v1, v8, v32

    .line 798
    .line 799
    add-long v1, v12, v23

    .line 800
    .line 801
    and-long/2addr v12, v1

    .line 802
    move-object v1, v15

    .line 803
    move/from16 v4, v34

    .line 804
    .line 805
    move-object/from16 v3, v35

    .line 806
    .line 807
    move/from16 v15, v36

    .line 808
    .line 809
    move-object/from16 v2, v39

    .line 810
    .line 811
    goto/16 :goto_c

    .line 812
    .line 813
    :cond_12
    add-int/lit8 v33, v33, 0x8

    .line 814
    .line 815
    add-int v32, v32, v33

    .line 816
    .line 817
    and-int v32, v32, v9

    .line 818
    .line 819
    move-object v1, v15

    .line 820
    move/from16 v4, v34

    .line 821
    .line 822
    move-object/from16 v3, v35

    .line 823
    .line 824
    move/from16 v15, v36

    .line 825
    .line 826
    move-object/from16 v2, v39

    .line 827
    .line 828
    goto :goto_e

    .line 829
    :cond_13
    move/from16 v36, v15

    .line 830
    .line 831
    add-int/lit8 v11, v11, 0x1

    .line 832
    .line 833
    move/from16 v15, v36

    .line 834
    .line 835
    goto/16 :goto_b

    .line 836
    .line 837
    :cond_14
    :goto_f
    move/from16 v34, v4

    .line 838
    .line 839
    :goto_10
    move/from16 v36, v15

    .line 840
    .line 841
    xor-int v3, v6, v34

    .line 842
    .line 843
    iget-object v1, v0, Lbao;->a:[J

    .line 844
    .line 845
    iget v2, v0, Lbao;->d:I

    .line 846
    .line 847
    ushr-int/lit8 v4, v3, 0x7

    .line 848
    .line 849
    and-int/2addr v4, v2

    .line 850
    move/from16 v5, v26

    .line 851
    .line 852
    :goto_11
    ushr-int/lit8 v6, v4, 0x3

    .line 853
    .line 854
    and-int/lit8 v7, v4, 0x7

    .line 855
    .line 856
    shl-int/lit8 v7, v7, 0x3

    .line 857
    .line 858
    aget-wide v8, v1, v6

    .line 859
    .line 860
    ushr-long/2addr v8, v7

    .line 861
    add-int/lit8 v6, v6, 0x1

    .line 862
    .line 863
    aget-wide v10, v1, v6

    .line 864
    .line 865
    shl-long v10, v10, v18

    .line 866
    .line 867
    not-int v6, v7

    .line 868
    shl-long/2addr v10, v6

    .line 869
    or-long/2addr v8, v10

    .line 870
    not-long v6, v8

    .line 871
    shl-long v6, v6, v28

    .line 872
    .line 873
    and-long/2addr v8, v6

    .line 874
    const-wide v19, -0x7f7f7f7f7f7f7f80L    # -2.937446524422997E-306

    .line 875
    .line 876
    .line 877
    .line 878
    .line 879
    and-long v8, v8, v19

    .line 880
    .line 881
    cmp-long v6, v8, v21

    .line 882
    .line 883
    if-eqz v6, :cond_16

    .line 884
    .line 885
    invoke-static {v8, v9}, Ljava/lang/Long;->numberOfTrailingZeros(J)I

    .line 886
    .line 887
    .line 888
    move-result v5

    .line 889
    ushr-int/lit8 v5, v5, 0x3

    .line 890
    .line 891
    add-int/2addr v4, v5

    .line 892
    and-int/2addr v4, v2

    .line 893
    shr-int/lit8 v5, v4, 0x3

    .line 894
    .line 895
    aget-wide v5, v1, v5

    .line 896
    .line 897
    and-int/lit8 v7, v4, 0x7

    .line 898
    .line 899
    shl-int/lit8 v7, v7, 0x3

    .line 900
    .line 901
    shr-long/2addr v5, v7

    .line 902
    and-long v5, v5, v29

    .line 903
    .line 904
    cmp-long v5, v5, v16

    .line 905
    .line 906
    if-eqz v5, :cond_15

    .line 907
    .line 908
    move/from16 v26, v18

    .line 909
    .line 910
    :cond_15
    and-int/lit8 v3, v3, 0x7f

    .line 911
    .line 912
    ushr-int/lit8 v5, v4, 0x3

    .line 913
    .line 914
    aget-wide v8, v1, v5

    .line 915
    .line 916
    shl-long v13, v29, v7

    .line 917
    .line 918
    not-long v10, v13

    .line 919
    and-long/2addr v8, v10

    .line 920
    int-to-long v10, v3

    .line 921
    shl-long/2addr v10, v7

    .line 922
    or-long/2addr v8, v10

    .line 923
    aput-wide v8, v1, v5

    .line 924
    .line 925
    add-int/lit8 v3, v4, -0x7

    .line 926
    .line 927
    and-int/2addr v3, v2

    .line 928
    add-int/lit8 v3, v3, 0x7

    .line 929
    .line 930
    shr-int/lit8 v3, v3, 0x3

    .line 931
    .line 932
    aput-wide v8, v1, v3

    .line 933
    .line 934
    iget v1, v0, Lbao;->e:I

    .line 935
    .line 936
    add-int/lit8 v1, v1, 0x1

    .line 937
    .line 938
    iput v1, v0, Lbao;->e:I

    .line 939
    .line 940
    iget v1, v0, Lbao;->g:I

    .line 941
    .line 942
    sub-int v1, v1, v26

    .line 943
    .line 944
    iput v1, v0, Lbao;->g:I

    .line 945
    .line 946
    not-int v1, v4

    .line 947
    goto :goto_13

    .line 948
    :cond_16
    add-int/lit8 v5, v5, 0x8

    .line 949
    .line 950
    add-int/2addr v4, v5

    .line 951
    and-int/2addr v4, v2

    .line 952
    goto :goto_11

    .line 953
    :cond_17
    move/from16 v5, v18

    .line 954
    .line 955
    goto :goto_12

    .line 956
    :cond_18
    move v2, v3

    .line 957
    :goto_12
    move-wide/from16 v29, v13

    .line 958
    .line 959
    iget v1, v0, Lbao;->d:I

    .line 960
    .line 961
    const-wide/16 v13, 0x7f

    .line 962
    .line 963
    and-long/2addr v11, v13

    .line 964
    ushr-int/lit8 v3, v9, 0x3

    .line 965
    .line 966
    aget-wide v13, v4, v3

    .line 967
    .line 968
    move v8, v1

    .line 969
    move v6, v2

    .line 970
    shl-long v1, v29, v7

    .line 971
    .line 972
    not-long v1, v1

    .line 973
    and-long/2addr v13, v1

    .line 974
    shl-long/2addr v11, v7

    .line 975
    or-long/2addr v13, v11

    .line 976
    aput-wide v13, v4, v3

    .line 977
    .line 978
    add-int/lit8 v1, v9, -0x7

    .line 979
    .line 980
    and-int/2addr v1, v8

    .line 981
    add-int/lit8 v1, v1, 0x7

    .line 982
    .line 983
    shr-int/lit8 v1, v1, 0x3

    .line 984
    .line 985
    aput-wide v13, v4, v1

    .line 986
    .line 987
    iget v1, v0, Lbao;->e:I

    .line 988
    .line 989
    add-int/lit8 v1, v1, 0x1

    .line 990
    .line 991
    iput v1, v0, Lbao;->e:I

    .line 992
    .line 993
    xor-int/lit8 v5, v5, 0x1

    .line 994
    .line 995
    sub-int v2, v6, v5

    .line 996
    .line 997
    iput v2, v0, Lbao;->g:I

    .line 998
    .line 999
    not-int v1, v9

    .line 1000
    :goto_13
    if-gez v1, :cond_19

    .line 1001
    .line 1002
    not-int v1, v1

    .line 1003
    :cond_19
    iget-object v2, v0, Lbao;->b:[Ljava/lang/Object;

    .line 1004
    .line 1005
    aput-object p1, v2, v1

    .line 1006
    .line 1007
    iget-object v0, v0, Lbao;->c:[Ljava/lang/Object;

    .line 1008
    .line 1009
    aput-object p2, v0, v1

    .line 1010
    .line 1011
    return-void

    .line 1012
    :cond_1a
    move/from16 v26, v2

    .line 1013
    .line 1014
    move/from16 v36, v15

    .line 1015
    .line 1016
    add-int/lit8 v10, v10, 0x8

    .line 1017
    .line 1018
    add-int v5, v16, v10

    .line 1019
    .line 1020
    and-int/2addr v5, v6

    .line 1021
    move-object/from16 v1, p1

    .line 1022
    .line 1023
    move/from16 v4, v25

    .line 1024
    .line 1025
    move/from16 v2, v26

    .line 1026
    .line 1027
    goto/16 :goto_1
.end method

.method public final hashCode()I
    .locals 10

    .line 1
    iget-object v0, p0, Lbao;->b:[Ljava/lang/Object;

    .line 2
    .line 3
    iget-object v1, p0, Lbao;->c:[Ljava/lang/Object;

    .line 4
    .line 5
    iget-object p0, p0, Lbao;->a:[J

    .line 6
    .line 7
    array-length v2, p0

    .line 8
    add-int/lit8 v2, v2, -0x2

    .line 9
    .line 10
    const/4 v3, 0x0

    .line 11
    move v4, v3

    .line 12
    move v5, v4

    .line 13
    :goto_0
    if-gt v4, v2, :cond_3

    .line 14
    .line 15
    aget-wide v6, p0, v4

    .line 16
    .line 17
    not-long v6, v6

    .line 18
    const-wide v8, -0x7f7f7f7f7f7f7f80L    # -2.937446524422997E-306

    .line 19
    .line 20
    .line 21
    .line 22
    .line 23
    and-long/2addr v6, v8

    .line 24
    :goto_1
    const-wide/16 v8, 0x0

    .line 25
    .line 26
    cmp-long v8, v6, v8

    .line 27
    .line 28
    if-eqz v8, :cond_2

    .line 29
    .line 30
    shl-int/lit8 v8, v4, 0x3

    .line 31
    .line 32
    invoke-static {v6, v7}, Ljava/lang/Long;->numberOfTrailingZeros(J)I

    .line 33
    .line 34
    .line 35
    move-result v9

    .line 36
    ushr-int/lit8 v9, v9, 0x3

    .line 37
    .line 38
    add-int/2addr v8, v9

    .line 39
    aget-object v9, v0, v8

    .line 40
    .line 41
    aget-object v8, v1, v8

    .line 42
    .line 43
    if-eqz v9, :cond_0

    .line 44
    .line 45
    invoke-virtual {v9}, Ljava/lang/Object;->hashCode()I

    .line 46
    .line 47
    .line 48
    move-result v9

    .line 49
    goto :goto_2

    .line 50
    :cond_0
    move v9, v3

    .line 51
    :goto_2
    if-eqz v8, :cond_1

    .line 52
    .line 53
    invoke-virtual {v8}, Ljava/lang/Object;->hashCode()I

    .line 54
    .line 55
    .line 56
    move-result v8

    .line 57
    goto :goto_3

    .line 58
    :cond_1
    move v8, v3

    .line 59
    :goto_3
    xor-int/2addr v9, v8

    .line 60
    add-int/2addr v5, v9

    .line 61
    const-wide/16 v8, -0x1

    .line 62
    .line 63
    add-long/2addr v8, v6

    .line 64
    and-long/2addr v6, v8

    .line 65
    goto :goto_1

    .line 66
    :cond_2
    add-int/lit8 v4, v4, 0x1

    .line 67
    .line 68
    goto :goto_0

    .line 69
    :cond_3
    return v5
.end method

.method public final toString()Ljava/lang/String;
    .locals 12

    .line 1
    invoke-virtual {p0}, Lbao;->d()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    const-string p0, "{}"

    .line 8
    .line 9
    goto :goto_2

    .line 10
    :cond_0
    new-instance v0, Ljava/lang/StringBuilder;

    .line 11
    .line 12
    const-string v1, "{"

    .line 13
    .line 14
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 15
    .line 16
    .line 17
    iget-object v1, p0, Lbao;->b:[Ljava/lang/Object;

    .line 18
    .line 19
    iget-object v2, p0, Lbao;->c:[Ljava/lang/Object;

    .line 20
    .line 21
    iget-object v3, p0, Lbao;->a:[J

    .line 22
    .line 23
    array-length v4, v3

    .line 24
    add-int/lit8 v4, v4, -0x2

    .line 25
    .line 26
    const/4 v5, 0x0

    .line 27
    move v6, v5

    .line 28
    :goto_0
    if-gt v5, v4, :cond_5

    .line 29
    .line 30
    aget-wide v7, v3, v5

    .line 31
    .line 32
    not-long v7, v7

    .line 33
    const-wide v9, -0x7f7f7f7f7f7f7f80L    # -2.937446524422997E-306

    .line 34
    .line 35
    .line 36
    .line 37
    .line 38
    and-long/2addr v7, v9

    .line 39
    :goto_1
    const-wide/16 v9, 0x0

    .line 40
    .line 41
    cmp-long v9, v7, v9

    .line 42
    .line 43
    if-eqz v9, :cond_4

    .line 44
    .line 45
    shl-int/lit8 v9, v5, 0x3

    .line 46
    .line 47
    invoke-static {v7, v8}, Ljava/lang/Long;->numberOfTrailingZeros(J)I

    .line 48
    .line 49
    .line 50
    move-result v10

    .line 51
    ushr-int/lit8 v10, v10, 0x3

    .line 52
    .line 53
    add-int/2addr v9, v10

    .line 54
    aget-object v10, v1, v9

    .line 55
    .line 56
    aget-object v9, v2, v9

    .line 57
    .line 58
    const-string v11, "(this)"

    .line 59
    .line 60
    if-ne v10, p0, :cond_1

    .line 61
    .line 62
    move-object v10, v11

    .line 63
    :cond_1
    invoke-virtual {v0, v10}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 64
    .line 65
    .line 66
    const/16 v10, 0x3d

    .line 67
    .line 68
    invoke-virtual {v0, v10}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 69
    .line 70
    .line 71
    if-ne v9, p0, :cond_2

    .line 72
    .line 73
    move-object v9, v11

    .line 74
    :cond_2
    invoke-virtual {v0, v9}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 75
    .line 76
    .line 77
    add-int/lit8 v6, v6, 0x1

    .line 78
    .line 79
    iget v9, p0, Lbao;->e:I

    .line 80
    .line 81
    if-ge v6, v9, :cond_3

    .line 82
    .line 83
    const-string v9, ", "

    .line 84
    .line 85
    invoke-virtual {v0, v9}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 86
    .line 87
    .line 88
    :cond_3
    const-wide/16 v9, -0x1

    .line 89
    .line 90
    add-long/2addr v9, v7

    .line 91
    and-long/2addr v7, v9

    .line 92
    goto :goto_1

    .line 93
    :cond_4
    add-int/lit8 v5, v5, 0x1

    .line 94
    .line 95
    goto :goto_0

    .line 96
    :cond_5
    const/16 p0, 0x7d

    .line 97
    .line 98
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 99
    .line 100
    .line 101
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 102
    .line 103
    .line 104
    move-result-object p0

    .line 105
    :goto_2
    return-object p0
.end method
