.class public Lbar;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field private a:[I

.field private b:[Ljava/lang/Object;

.field public d:I


# direct methods
.method public constructor <init>()V
    .locals 0

    .line 25
    const/4 p0, 0x0

    throw p0
.end method

.method public constructor <init>(I)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    if-nez p1, :cond_0

    .line 5
    .line 6
    sget-object v0, Lbav;->a:[I

    .line 7
    .line 8
    goto :goto_0

    .line 9
    :cond_0
    new-array v0, p1, [I

    .line 10
    .line 11
    :goto_0
    iput-object v0, p0, Lbar;->a:[I

    .line 12
    .line 13
    if-nez p1, :cond_1

    .line 14
    .line 15
    sget-object p1, Lbav;->c:[Ljava/lang/Object;

    .line 16
    .line 17
    goto :goto_1

    .line 18
    :cond_1
    shl-int/lit8 p1, p1, 0x1

    .line 19
    .line 20
    new-array p1, p1, [Ljava/lang/Object;

    .line 21
    .line 22
    :goto_1
    iput-object p1, p0, Lbar;->b:[Ljava/lang/Object;

    .line 23
    .line 24
    return-void
.end method

.method private final a(Ljava/lang/Object;I)I
    .locals 6

    .line 1
    iget v0, p0, Lbar;->d:I

    .line 2
    .line 3
    const/4 v1, -0x1

    .line 4
    if-eqz v0, :cond_5

    .line 5
    .line 6
    iget-object v2, p0, Lbar;->a:[I

    .line 7
    .line 8
    invoke-static {v2, v0, p2}, Lbav;->a([III)I

    .line 9
    .line 10
    .line 11
    move-result v2

    .line 12
    if-ltz v2, :cond_0

    .line 13
    .line 14
    iget-object v3, p0, Lbar;->b:[Ljava/lang/Object;

    .line 15
    .line 16
    shl-int/lit8 v4, v2, 0x1

    .line 17
    .line 18
    aget-object v3, v3, v4

    .line 19
    .line 20
    invoke-static {p1, v3}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 21
    .line 22
    .line 23
    move-result v3

    .line 24
    if-eqz v3, :cond_1

    .line 25
    .line 26
    :cond_0
    move v1, v2

    .line 27
    goto :goto_2

    .line 28
    :cond_1
    add-int/lit8 v3, v2, 0x1

    .line 29
    .line 30
    :goto_0
    if-ge v3, v0, :cond_3

    .line 31
    .line 32
    iget-object v4, p0, Lbar;->a:[I

    .line 33
    .line 34
    aget v4, v4, v3

    .line 35
    .line 36
    if-ne v4, p2, :cond_3

    .line 37
    .line 38
    iget-object v4, p0, Lbar;->b:[Ljava/lang/Object;

    .line 39
    .line 40
    shl-int/lit8 v5, v3, 0x1

    .line 41
    .line 42
    aget-object v4, v4, v5

    .line 43
    .line 44
    invoke-static {p1, v4}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 45
    .line 46
    .line 47
    move-result v4

    .line 48
    if-eqz v4, :cond_2

    .line 49
    .line 50
    move v1, v3

    .line 51
    goto :goto_2

    .line 52
    :cond_2
    add-int/lit8 v3, v3, 0x1

    .line 53
    .line 54
    goto :goto_0

    .line 55
    :cond_3
    add-int/2addr v2, v1

    .line 56
    move v1, v2

    .line 57
    :goto_1
    if-ltz v1, :cond_4

    .line 58
    .line 59
    iget-object v0, p0, Lbar;->a:[I

    .line 60
    .line 61
    aget v0, v0, v1

    .line 62
    .line 63
    if-ne v0, p2, :cond_4

    .line 64
    .line 65
    iget-object v0, p0, Lbar;->b:[Ljava/lang/Object;

    .line 66
    .line 67
    shl-int/lit8 v2, v1, 0x1

    .line 68
    .line 69
    aget-object v0, v0, v2

    .line 70
    .line 71
    invoke-static {p1, v0}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 72
    .line 73
    .line 74
    move-result v0

    .line 75
    if-nez v0, :cond_5

    .line 76
    .line 77
    add-int/lit8 v1, v1, -0x1

    .line 78
    .line 79
    goto :goto_1

    .line 80
    :cond_4
    not-int v1, v3

    .line 81
    :cond_5
    :goto_2
    return v1
.end method

.method private final j()I
    .locals 6

    .line 1
    iget v0, p0, Lbar;->d:I

    .line 2
    .line 3
    const/4 v1, -0x1

    .line 4
    if-eqz v0, :cond_5

    .line 5
    .line 6
    iget-object v2, p0, Lbar;->a:[I

    .line 7
    .line 8
    const/4 v3, 0x0

    .line 9
    invoke-static {v2, v0, v3}, Lbav;->a([III)I

    .line 10
    .line 11
    .line 12
    move-result v2

    .line 13
    if-ltz v2, :cond_0

    .line 14
    .line 15
    iget-object v3, p0, Lbar;->b:[Ljava/lang/Object;

    .line 16
    .line 17
    shl-int/lit8 v4, v2, 0x1

    .line 18
    .line 19
    aget-object v3, v3, v4

    .line 20
    .line 21
    if-nez v3, :cond_1

    .line 22
    .line 23
    :cond_0
    move v1, v2

    .line 24
    goto :goto_2

    .line 25
    :cond_1
    add-int/lit8 v3, v2, 0x1

    .line 26
    .line 27
    :goto_0
    if-ge v3, v0, :cond_3

    .line 28
    .line 29
    iget-object v4, p0, Lbar;->a:[I

    .line 30
    .line 31
    aget v4, v4, v3

    .line 32
    .line 33
    if-nez v4, :cond_3

    .line 34
    .line 35
    iget-object v4, p0, Lbar;->b:[Ljava/lang/Object;

    .line 36
    .line 37
    shl-int/lit8 v5, v3, 0x1

    .line 38
    .line 39
    aget-object v4, v4, v5

    .line 40
    .line 41
    if-nez v4, :cond_2

    .line 42
    .line 43
    move v1, v3

    .line 44
    goto :goto_2

    .line 45
    :cond_2
    add-int/lit8 v3, v3, 0x1

    .line 46
    .line 47
    goto :goto_0

    .line 48
    :cond_3
    add-int/2addr v2, v1

    .line 49
    move v1, v2

    .line 50
    :goto_1
    if-ltz v1, :cond_4

    .line 51
    .line 52
    iget-object v0, p0, Lbar;->a:[I

    .line 53
    .line 54
    aget v0, v0, v1

    .line 55
    .line 56
    if-nez v0, :cond_4

    .line 57
    .line 58
    iget-object v0, p0, Lbar;->b:[Ljava/lang/Object;

    .line 59
    .line 60
    shl-int/lit8 v2, v1, 0x1

    .line 61
    .line 62
    aget-object v0, v0, v2

    .line 63
    .line 64
    if-eqz v0, :cond_5

    .line 65
    .line 66
    add-int/lit8 v1, v1, -0x1

    .line 67
    .line 68
    goto :goto_1

    .line 69
    :cond_4
    not-int v1, v3

    .line 70
    :cond_5
    :goto_2
    return v1
.end method


# virtual methods
.method public final b(Ljava/lang/Object;)I
    .locals 4

    .line 1
    iget v0, p0, Lbar;->d:I

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    shl-int/2addr v0, v1

    .line 5
    iget-object p0, p0, Lbar;->b:[Ljava/lang/Object;

    .line 6
    .line 7
    if-nez p1, :cond_1

    .line 8
    .line 9
    move p1, v1

    .line 10
    :goto_0
    if-ge p1, v0, :cond_3

    .line 11
    .line 12
    aget-object v2, p0, p1

    .line 13
    .line 14
    if-nez v2, :cond_0

    .line 15
    .line 16
    shr-int/2addr p1, v1

    .line 17
    goto :goto_2

    .line 18
    :cond_0
    add-int/lit8 p1, p1, 0x2

    .line 19
    .line 20
    goto :goto_0

    .line 21
    :cond_1
    move v2, v1

    .line 22
    :goto_1
    if-ge v2, v0, :cond_3

    .line 23
    .line 24
    aget-object v3, p0, v2

    .line 25
    .line 26
    invoke-static {p1, v3}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 27
    .line 28
    .line 29
    move-result v3

    .line 30
    if-eqz v3, :cond_2

    .line 31
    .line 32
    shr-int/lit8 p1, v2, 0x1

    .line 33
    .line 34
    goto :goto_2

    .line 35
    :cond_2
    add-int/lit8 v2, v2, 0x2

    .line 36
    .line 37
    goto :goto_1

    .line 38
    :cond_3
    const/4 p1, -0x1

    .line 39
    :goto_2
    return p1
.end method

.method public final c(Ljava/lang/Object;)I
    .locals 1

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    invoke-direct {p0}, Lbar;->j()I

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    goto :goto_0

    .line 8
    :cond_0
    invoke-virtual {p1}, Ljava/lang/Object;->hashCode()I

    .line 9
    .line 10
    .line 11
    move-result v0

    .line 12
    invoke-direct {p0, p1, v0}, Lbar;->a(Ljava/lang/Object;I)I

    .line 13
    .line 14
    .line 15
    move-result p0

    .line 16
    :goto_0
    return p0
.end method

.method public clear()V
    .locals 1

    .line 1
    iget v0, p0, Lbar;->d:I

    .line 2
    .line 3
    if-lez v0, :cond_0

    .line 4
    .line 5
    sget-object v0, Lbav;->a:[I

    .line 6
    .line 7
    iput-object v0, p0, Lbar;->a:[I

    .line 8
    .line 9
    sget-object v0, Lbav;->c:[Ljava/lang/Object;

    .line 10
    .line 11
    iput-object v0, p0, Lbar;->b:[Ljava/lang/Object;

    .line 12
    .line 13
    const/4 v0, 0x0

    .line 14
    iput v0, p0, Lbar;->d:I

    .line 15
    .line 16
    :cond_0
    return-void
.end method

.method public final containsKey(Ljava/lang/Object;)Z
    .locals 0

    .line 1
    invoke-virtual {p0, p1}, Lbar;->c(Ljava/lang/Object;)I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    if-ltz p0, :cond_0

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

.method public final containsValue(Ljava/lang/Object;)Z
    .locals 0

    .line 1
    invoke-virtual {p0, p1}, Lbar;->b(Ljava/lang/Object;)I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    if-ltz p0, :cond_0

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

.method public final d(I)Ljava/lang/Object;
    .locals 1

    .line 1
    if-ltz p1, :cond_0

    .line 2
    .line 3
    iget v0, p0, Lbar;->d:I

    .line 4
    .line 5
    if-lt p1, v0, :cond_1

    .line 6
    .line 7
    :cond_0
    const-string v0, "Expected index to be within 0..size()-1, but was "

    .line 8
    .line 9
    invoke-static {p1, v0}, La;->cd(ILjava/lang/String;)Ljava/lang/String;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    invoke-static {v0}, Lbjl;->G(Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    :cond_1
    iget-object p0, p0, Lbar;->b:[Ljava/lang/Object;

    .line 17
    .line 18
    shl-int/lit8 p1, p1, 0x1

    .line 19
    .line 20
    aget-object p0, p0, p1

    .line 21
    .line 22
    return-object p0
.end method

.method public e(I)Ljava/lang/Object;
    .locals 9

    .line 1
    if-ltz p1, :cond_0

    .line 2
    .line 3
    iget v0, p0, Lbar;->d:I

    .line 4
    .line 5
    if-lt p1, v0, :cond_1

    .line 6
    .line 7
    :cond_0
    const-string v0, "Expected index to be within 0..size()-1, but was "

    .line 8
    .line 9
    invoke-static {p1, v0}, La;->cd(ILjava/lang/String;)Ljava/lang/String;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    invoke-static {v0}, Lbjl;->G(Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    :cond_1
    iget-object v0, p0, Lbar;->b:[Ljava/lang/Object;

    .line 17
    .line 18
    shl-int/lit8 v1, p1, 0x1

    .line 19
    .line 20
    add-int/lit8 v2, v1, 0x1

    .line 21
    .line 22
    aget-object v2, v0, v2

    .line 23
    .line 24
    iget v3, p0, Lbar;->d:I

    .line 25
    .line 26
    const/4 v4, 0x1

    .line 27
    if-gt v3, v4, :cond_2

    .line 28
    .line 29
    invoke-virtual {p0}, Lbar;->clear()V

    .line 30
    .line 31
    .line 32
    goto :goto_1

    .line 33
    :cond_2
    add-int/lit8 v5, v3, -0x1

    .line 34
    .line 35
    iget-object v6, p0, Lbar;->a:[I

    .line 36
    .line 37
    array-length v7, v6

    .line 38
    const/16 v8, 0x8

    .line 39
    .line 40
    if-le v7, v8, :cond_5

    .line 41
    .line 42
    div-int/lit8 v7, v7, 0x3

    .line 43
    .line 44
    if-ge v3, v7, :cond_5

    .line 45
    .line 46
    if-le v3, v8, :cond_3

    .line 47
    .line 48
    shr-int/lit8 v7, v3, 0x1

    .line 49
    .line 50
    add-int v8, v3, v7

    .line 51
    .line 52
    :cond_3
    new-array v7, v8, [I

    .line 53
    .line 54
    iput-object v7, p0, Lbar;->a:[I

    .line 55
    .line 56
    shl-int/2addr v8, v4

    .line 57
    new-array v8, v8, [Ljava/lang/Object;

    .line 58
    .line 59
    iput-object v8, p0, Lbar;->b:[Ljava/lang/Object;

    .line 60
    .line 61
    if-lez p1, :cond_4

    .line 62
    .line 63
    const/4 v8, 0x0

    .line 64
    invoke-static {v6, v7, v8, v8, p1}, Lacsp;->y([I[IIII)V

    .line 65
    .line 66
    .line 67
    iget-object v7, p0, Lbar;->b:[Ljava/lang/Object;

    .line 68
    .line 69
    invoke-static {v0, v7, v8, v8, v1}, Lacsp;->A([Ljava/lang/Object;[Ljava/lang/Object;III)V

    .line 70
    .line 71
    .line 72
    :cond_4
    if-ge p1, v5, :cond_7

    .line 73
    .line 74
    iget-object v7, p0, Lbar;->a:[I

    .line 75
    .line 76
    add-int/lit8 v8, p1, 0x1

    .line 77
    .line 78
    invoke-static {v6, v7, p1, v8, v3}, Lacsp;->y([I[IIII)V

    .line 79
    .line 80
    .line 81
    iget-object p1, p0, Lbar;->b:[Ljava/lang/Object;

    .line 82
    .line 83
    shl-int/2addr v8, v4

    .line 84
    shl-int/lit8 v4, v3, 0x1

    .line 85
    .line 86
    invoke-static {v0, p1, v1, v8, v4}, Lacsp;->A([Ljava/lang/Object;[Ljava/lang/Object;III)V

    .line 87
    .line 88
    .line 89
    goto :goto_0

    .line 90
    :cond_5
    if-ge p1, v5, :cond_6

    .line 91
    .line 92
    add-int/lit8 v0, p1, 0x1

    .line 93
    .line 94
    invoke-static {v6, v6, p1, v0, v3}, Lacsp;->y([I[IIII)V

    .line 95
    .line 96
    .line 97
    iget-object p1, p0, Lbar;->b:[Ljava/lang/Object;

    .line 98
    .line 99
    shl-int/2addr v0, v4

    .line 100
    shl-int/lit8 v6, v3, 0x1

    .line 101
    .line 102
    invoke-static {p1, p1, v1, v0, v6}, Lacsp;->A([Ljava/lang/Object;[Ljava/lang/Object;III)V

    .line 103
    .line 104
    .line 105
    :cond_6
    iget-object p1, p0, Lbar;->b:[Ljava/lang/Object;

    .line 106
    .line 107
    shl-int/lit8 v0, v5, 0x1

    .line 108
    .line 109
    const/4 v1, 0x0

    .line 110
    aput-object v1, p1, v0

    .line 111
    .line 112
    add-int/2addr v0, v4

    .line 113
    aput-object v1, p1, v0

    .line 114
    .line 115
    :cond_7
    :goto_0
    iget p1, p0, Lbar;->d:I

    .line 116
    .line 117
    if-ne v3, p1, :cond_8

    .line 118
    .line 119
    iput v5, p0, Lbar;->d:I

    .line 120
    .line 121
    :goto_1
    return-object v2

    .line 122
    :cond_8
    new-instance p0, Ljava/util/ConcurrentModificationException;

    .line 123
    .line 124
    invoke-direct {p0}, Ljava/util/ConcurrentModificationException;-><init>()V

    .line 125
    .line 126
    .line 127
    throw p0
.end method

.method public final equals(Ljava/lang/Object;)Z
    .locals 8

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eq p0, p1, :cond_6

    .line 3
    .line 4
    const/4 v1, 0x0

    .line 5
    :try_start_0
    instance-of v2, p1, Lbar;

    .line 6
    .line 7
    if-eqz v2, :cond_2

    .line 8
    .line 9
    iget v2, p0, Lbar;->d:I

    .line 10
    .line 11
    check-cast p1, Lbar;

    .line 12
    .line 13
    iget v3, p1, Lbar;->d:I

    .line 14
    .line 15
    if-ne v2, v3, :cond_5

    .line 16
    .line 17
    move v3, v1

    .line 18
    :goto_0
    if-ge v3, v2, :cond_6

    .line 19
    .line 20
    invoke-virtual {p0, v3}, Lbar;->d(I)Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    move-result-object v4

    .line 24
    invoke-virtual {p0, v3}, Lbar;->g(I)Ljava/lang/Object;

    .line 25
    .line 26
    .line 27
    move-result-object v5

    .line 28
    invoke-virtual {p1, v4}, Lbar;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 29
    .line 30
    .line 31
    move-result-object v6

    .line 32
    if-nez v5, :cond_0

    .line 33
    .line 34
    if-nez v6, :cond_5

    .line 35
    .line 36
    invoke-virtual {p1, v4}, Lbar;->containsKey(Ljava/lang/Object;)Z

    .line 37
    .line 38
    .line 39
    move-result v4

    .line 40
    if-nez v4, :cond_1

    .line 41
    .line 42
    goto :goto_2

    .line 43
    :cond_0
    invoke-static {v5, v6}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 44
    .line 45
    .line 46
    move-result v4

    .line 47
    if-eqz v4, :cond_5

    .line 48
    .line 49
    :cond_1
    add-int/lit8 v3, v3, 0x1

    .line 50
    .line 51
    goto :goto_0

    .line 52
    :cond_2
    instance-of v2, p1, Ljava/util/Map;

    .line 53
    .line 54
    if-eqz v2, :cond_5

    .line 55
    .line 56
    iget v2, p0, Lbar;->d:I

    .line 57
    .line 58
    move-object v3, p1

    .line 59
    check-cast v3, Ljava/util/Map;

    .line 60
    .line 61
    invoke-interface {v3}, Ljava/util/Map;->size()I

    .line 62
    .line 63
    .line 64
    move-result v3

    .line 65
    if-ne v2, v3, :cond_5

    .line 66
    .line 67
    iget v2, p0, Lbar;->d:I

    .line 68
    .line 69
    move v3, v1

    .line 70
    :goto_1
    if-ge v3, v2, :cond_6

    .line 71
    .line 72
    invoke-virtual {p0, v3}, Lbar;->d(I)Ljava/lang/Object;

    .line 73
    .line 74
    .line 75
    move-result-object v4

    .line 76
    invoke-virtual {p0, v3}, Lbar;->g(I)Ljava/lang/Object;

    .line 77
    .line 78
    .line 79
    move-result-object v5

    .line 80
    move-object v6, p1

    .line 81
    check-cast v6, Ljava/util/Map;

    .line 82
    .line 83
    invoke-interface {v6, v4}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 84
    .line 85
    .line 86
    move-result-object v7

    .line 87
    if-nez v5, :cond_3

    .line 88
    .line 89
    if-nez v7, :cond_5

    .line 90
    .line 91
    invoke-interface {v6, v4}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z

    .line 92
    .line 93
    .line 94
    move-result v4

    .line 95
    if-nez v4, :cond_4

    .line 96
    .line 97
    goto :goto_2

    .line 98
    :cond_3
    invoke-static {v5, v7}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 99
    .line 100
    .line 101
    move-result v4
    :try_end_0
    .catch Ljava/lang/NullPointerException; {:try_start_0 .. :try_end_0} :catch_0
    .catch Ljava/lang/ClassCastException; {:try_start_0 .. :try_end_0} :catch_0

    .line 102
    if-eqz v4, :cond_5

    .line 103
    .line 104
    :cond_4
    add-int/lit8 v3, v3, 0x1

    .line 105
    .line 106
    goto :goto_1

    .line 107
    :catch_0
    :cond_5
    :goto_2
    move v0, v1

    .line 108
    :cond_6
    return v0
.end method

.method public f(ILjava/lang/Object;)Ljava/lang/Object;
    .locals 1

    .line 1
    if-ltz p1, :cond_0

    .line 2
    .line 3
    iget v0, p0, Lbar;->d:I

    .line 4
    .line 5
    if-lt p1, v0, :cond_1

    .line 6
    .line 7
    :cond_0
    const-string v0, "Expected index to be within 0..size()-1, but was "

    .line 8
    .line 9
    invoke-static {p1, v0}, La;->cd(ILjava/lang/String;)Ljava/lang/String;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    invoke-static {v0}, Lbjl;->G(Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    :cond_1
    shl-int/lit8 p1, p1, 0x1

    .line 17
    .line 18
    iget-object p0, p0, Lbar;->b:[Ljava/lang/Object;

    .line 19
    .line 20
    add-int/lit8 p1, p1, 0x1

    .line 21
    .line 22
    aget-object v0, p0, p1

    .line 23
    .line 24
    aput-object p2, p0, p1

    .line 25
    .line 26
    return-object v0
.end method

.method public final g(I)Ljava/lang/Object;
    .locals 1

    .line 1
    if-ltz p1, :cond_0

    .line 2
    .line 3
    iget v0, p0, Lbar;->d:I

    .line 4
    .line 5
    if-lt p1, v0, :cond_1

    .line 6
    .line 7
    :cond_0
    const-string v0, "Expected index to be within 0..size()-1, but was "

    .line 8
    .line 9
    invoke-static {p1, v0}, La;->cd(ILjava/lang/String;)Ljava/lang/String;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    invoke-static {v0}, Lbjl;->G(Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    :cond_1
    iget-object p0, p0, Lbar;->b:[Ljava/lang/Object;

    .line 17
    .line 18
    shl-int/lit8 p1, p1, 0x1

    .line 19
    .line 20
    add-int/lit8 p1, p1, 0x1

    .line 21
    .line 22
    aget-object p0, p0, p1

    .line 23
    .line 24
    return-object p0
.end method

.method public final get(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 0

    .line 1
    invoke-virtual {p0, p1}, Lbar;->c(Ljava/lang/Object;)I

    .line 2
    .line 3
    .line 4
    move-result p1

    .line 5
    if-ltz p1, :cond_0

    .line 6
    .line 7
    iget-object p0, p0, Lbar;->b:[Ljava/lang/Object;

    .line 8
    .line 9
    shl-int/lit8 p1, p1, 0x1

    .line 10
    .line 11
    add-int/lit8 p1, p1, 0x1

    .line 12
    .line 13
    aget-object p0, p0, p1

    .line 14
    .line 15
    goto :goto_0

    .line 16
    :cond_0
    const/4 p0, 0x0

    .line 17
    :goto_0
    return-object p0
.end method

.method public final getOrDefault(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 0

    .line 1
    invoke-virtual {p0, p1}, Lbar;->c(Ljava/lang/Object;)I

    .line 2
    .line 3
    .line 4
    move-result p1

    .line 5
    if-ltz p1, :cond_0

    .line 6
    .line 7
    iget-object p0, p0, Lbar;->b:[Ljava/lang/Object;

    .line 8
    .line 9
    shl-int/lit8 p1, p1, 0x1

    .line 10
    .line 11
    add-int/lit8 p1, p1, 0x1

    .line 12
    .line 13
    aget-object p2, p0, p1

    .line 14
    .line 15
    :cond_0
    return-object p2
.end method

.method public final h(I)V
    .locals 3

    .line 1
    iget v0, p0, Lbar;->d:I

    .line 2
    .line 3
    iget-object v1, p0, Lbar;->a:[I

    .line 4
    .line 5
    array-length v2, v1

    .line 6
    if-ge v2, p1, :cond_0

    .line 7
    .line 8
    invoke-static {v1, p1}, Ljava/util/Arrays;->copyOf([II)[I

    .line 9
    .line 10
    .line 11
    move-result-object v1

    .line 12
    const-string v2, "copyOf(...)"

    .line 13
    .line 14
    invoke-static {v1, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 15
    .line 16
    .line 17
    iput-object v1, p0, Lbar;->a:[I

    .line 18
    .line 19
    iget-object v1, p0, Lbar;->b:[Ljava/lang/Object;

    .line 20
    .line 21
    shl-int/lit8 p1, p1, 0x1

    .line 22
    .line 23
    invoke-static {v1, p1}, Ljava/util/Arrays;->copyOf([Ljava/lang/Object;I)[Ljava/lang/Object;

    .line 24
    .line 25
    .line 26
    move-result-object p1

    .line 27
    invoke-static {p1, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 28
    .line 29
    .line 30
    iput-object p1, p0, Lbar;->b:[Ljava/lang/Object;

    .line 31
    .line 32
    :cond_0
    iget p0, p0, Lbar;->d:I

    .line 33
    .line 34
    if-ne p0, v0, :cond_1

    .line 35
    .line 36
    return-void

    .line 37
    :cond_1
    new-instance p0, Ljava/util/ConcurrentModificationException;

    .line 38
    .line 39
    invoke-direct {p0}, Ljava/util/ConcurrentModificationException;-><init>()V

    .line 40
    .line 41
    .line 42
    throw p0
.end method

.method public hashCode()I
    .locals 8

    .line 1
    iget-object v0, p0, Lbar;->a:[I

    .line 2
    .line 3
    iget-object v1, p0, Lbar;->b:[Ljava/lang/Object;

    .line 4
    .line 5
    iget p0, p0, Lbar;->d:I

    .line 6
    .line 7
    const/4 v2, 0x1

    .line 8
    const/4 v3, 0x0

    .line 9
    move v4, v3

    .line 10
    move v5, v4

    .line 11
    :goto_0
    if-ge v4, p0, :cond_1

    .line 12
    .line 13
    aget-object v6, v1, v2

    .line 14
    .line 15
    aget v7, v0, v4

    .line 16
    .line 17
    if-eqz v6, :cond_0

    .line 18
    .line 19
    invoke-virtual {v6}, Ljava/lang/Object;->hashCode()I

    .line 20
    .line 21
    .line 22
    move-result v6

    .line 23
    goto :goto_1

    .line 24
    :cond_0
    move v6, v3

    .line 25
    :goto_1
    xor-int/2addr v7, v6

    .line 26
    add-int/2addr v5, v7

    .line 27
    add-int/lit8 v4, v4, 0x1

    .line 28
    .line 29
    add-int/lit8 v2, v2, 0x2

    .line 30
    .line 31
    goto :goto_0

    .line 32
    :cond_1
    return v5
.end method

.method public i(Lbar;)V
    .locals 4

    .line 1
    iget v0, p1, Lbar;->d:I

    .line 2
    .line 3
    iget v1, p0, Lbar;->d:I

    .line 4
    .line 5
    add-int/2addr v1, v0

    .line 6
    invoke-virtual {p0, v1}, Lbar;->h(I)V

    .line 7
    .line 8
    .line 9
    iget v1, p0, Lbar;->d:I

    .line 10
    .line 11
    const/4 v2, 0x0

    .line 12
    if-nez v1, :cond_0

    .line 13
    .line 14
    if-lez v0, :cond_1

    .line 15
    .line 16
    iget-object v1, p1, Lbar;->a:[I

    .line 17
    .line 18
    iget-object v3, p0, Lbar;->a:[I

    .line 19
    .line 20
    invoke-static {v1, v3, v2, v2, v0}, Lacsp;->y([I[IIII)V

    .line 21
    .line 22
    .line 23
    iget-object p1, p1, Lbar;->b:[Ljava/lang/Object;

    .line 24
    .line 25
    iget-object v1, p0, Lbar;->b:[Ljava/lang/Object;

    .line 26
    .line 27
    shl-int/lit8 v3, v0, 0x1

    .line 28
    .line 29
    invoke-static {p1, v1, v2, v2, v3}, Lacsp;->A([Ljava/lang/Object;[Ljava/lang/Object;III)V

    .line 30
    .line 31
    .line 32
    iput v0, p0, Lbar;->d:I

    .line 33
    .line 34
    goto :goto_1

    .line 35
    :cond_0
    :goto_0
    if-ge v2, v0, :cond_1

    .line 36
    .line 37
    invoke-virtual {p1, v2}, Lbar;->d(I)Ljava/lang/Object;

    .line 38
    .line 39
    .line 40
    move-result-object v1

    .line 41
    invoke-virtual {p1, v2}, Lbar;->g(I)Ljava/lang/Object;

    .line 42
    .line 43
    .line 44
    move-result-object v3

    .line 45
    invoke-virtual {p0, v1, v3}, Lbar;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 46
    .line 47
    .line 48
    add-int/lit8 v2, v2, 0x1

    .line 49
    .line 50
    goto :goto_0

    .line 51
    :cond_1
    :goto_1
    return-void
.end method

.method public final isEmpty()Z
    .locals 0

    .line 1
    iget p0, p0, Lbar;->d:I

    .line 2
    .line 3
    if-gtz p0, :cond_0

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

.method public put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 7

    .line 1
    iget v0, p0, Lbar;->d:I

    .line 2
    .line 3
    if-eqz p1, :cond_0

    .line 4
    .line 5
    invoke-virtual {p1}, Ljava/lang/Object;->hashCode()I

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    invoke-direct {p0, p1, v1}, Lbar;->a(Ljava/lang/Object;I)I

    .line 10
    .line 11
    .line 12
    move-result v2

    .line 13
    goto :goto_0

    .line 14
    :cond_0
    invoke-direct {p0}, Lbar;->j()I

    .line 15
    .line 16
    .line 17
    move-result v2

    .line 18
    const/4 v1, 0x0

    .line 19
    :goto_0
    if-ltz v2, :cond_1

    .line 20
    .line 21
    shl-int/lit8 v2, v2, 0x1

    .line 22
    .line 23
    add-int/lit8 v2, v2, 0x1

    .line 24
    .line 25
    iget-object p0, p0, Lbar;->b:[Ljava/lang/Object;

    .line 26
    .line 27
    aget-object p1, p0, v2

    .line 28
    .line 29
    aput-object p2, p0, v2

    .line 30
    .line 31
    goto :goto_2

    .line 32
    :cond_1
    not-int v2, v2

    .line 33
    iget-object v3, p0, Lbar;->a:[I

    .line 34
    .line 35
    array-length v4, v3

    .line 36
    if-lt v0, v4, :cond_4

    .line 37
    .line 38
    const/16 v4, 0x8

    .line 39
    .line 40
    if-lt v0, v4, :cond_2

    .line 41
    .line 42
    shr-int/lit8 v4, v0, 0x1

    .line 43
    .line 44
    add-int/2addr v4, v0

    .line 45
    goto :goto_1

    .line 46
    :cond_2
    const/4 v5, 0x4

    .line 47
    if-ge v0, v5, :cond_3

    .line 48
    .line 49
    move v4, v5

    .line 50
    :cond_3
    :goto_1
    invoke-static {v3, v4}, Ljava/util/Arrays;->copyOf([II)[I

    .line 51
    .line 52
    .line 53
    move-result-object v3

    .line 54
    const-string v5, "copyOf(...)"

    .line 55
    .line 56
    invoke-static {v3, v5}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 57
    .line 58
    .line 59
    iput-object v3, p0, Lbar;->a:[I

    .line 60
    .line 61
    iget-object v3, p0, Lbar;->b:[Ljava/lang/Object;

    .line 62
    .line 63
    shl-int/lit8 v4, v4, 0x1

    .line 64
    .line 65
    invoke-static {v3, v4}, Ljava/util/Arrays;->copyOf([Ljava/lang/Object;I)[Ljava/lang/Object;

    .line 66
    .line 67
    .line 68
    move-result-object v3

    .line 69
    invoke-static {v3, v5}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 70
    .line 71
    .line 72
    iput-object v3, p0, Lbar;->b:[Ljava/lang/Object;

    .line 73
    .line 74
    iget v3, p0, Lbar;->d:I

    .line 75
    .line 76
    if-eq v0, v3, :cond_4

    .line 77
    .line 78
    new-instance p0, Ljava/util/ConcurrentModificationException;

    .line 79
    .line 80
    invoke-direct {p0}, Ljava/util/ConcurrentModificationException;-><init>()V

    .line 81
    .line 82
    .line 83
    throw p0

    .line 84
    :cond_4
    if-ge v2, v0, :cond_5

    .line 85
    .line 86
    iget-object v3, p0, Lbar;->a:[I

    .line 87
    .line 88
    add-int/lit8 v4, v2, 0x1

    .line 89
    .line 90
    invoke-static {v3, v3, v4, v2, v0}, Lacsp;->y([I[IIII)V

    .line 91
    .line 92
    .line 93
    iget-object v3, p0, Lbar;->b:[Ljava/lang/Object;

    .line 94
    .line 95
    iget v5, p0, Lbar;->d:I

    .line 96
    .line 97
    shl-int/lit8 v5, v5, 0x1

    .line 98
    .line 99
    shl-int/lit8 v4, v4, 0x1

    .line 100
    .line 101
    shl-int/lit8 v6, v2, 0x1

    .line 102
    .line 103
    invoke-static {v3, v3, v4, v6, v5}, Lacsp;->A([Ljava/lang/Object;[Ljava/lang/Object;III)V

    .line 104
    .line 105
    .line 106
    :cond_5
    iget v3, p0, Lbar;->d:I

    .line 107
    .line 108
    if-ne v0, v3, :cond_6

    .line 109
    .line 110
    iget-object v0, p0, Lbar;->a:[I

    .line 111
    .line 112
    array-length v4, v0

    .line 113
    if-ge v2, v4, :cond_6

    .line 114
    .line 115
    aput v1, v0, v2

    .line 116
    .line 117
    iget-object v0, p0, Lbar;->b:[Ljava/lang/Object;

    .line 118
    .line 119
    shl-int/lit8 v2, v2, 0x1

    .line 120
    .line 121
    aput-object p1, v0, v2

    .line 122
    .line 123
    add-int/lit8 v2, v2, 0x1

    .line 124
    .line 125
    aput-object p2, v0, v2

    .line 126
    .line 127
    add-int/lit8 v3, v3, 0x1

    .line 128
    .line 129
    iput v3, p0, Lbar;->d:I

    .line 130
    .line 131
    const/4 p1, 0x0

    .line 132
    :goto_2
    return-object p1

    .line 133
    :cond_6
    new-instance p0, Ljava/util/ConcurrentModificationException;

    .line 134
    .line 135
    invoke-direct {p0}, Ljava/util/ConcurrentModificationException;-><init>()V

    .line 136
    .line 137
    .line 138
    throw p0
.end method

.method public final putIfAbsent(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 1

    .line 1
    invoke-virtual {p0, p1}, Lbar;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0, p1, p2}, Lbar;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    :cond_0
    return-object v0
.end method

.method public final remove(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 0

    .line 24
    invoke-virtual {p0, p1}, Lbar;->c(Ljava/lang/Object;)I

    move-result p1

    if-ltz p1, :cond_0

    .line 25
    invoke-virtual {p0, p1}, Lbar;->e(I)Ljava/lang/Object;

    move-result-object p0

    goto :goto_0

    :cond_0
    const/4 p0, 0x0

    :goto_0
    return-object p0
.end method

.method public final remove(Ljava/lang/Object;Ljava/lang/Object;)Z
    .locals 1

    .line 1
    invoke-virtual {p0, p1}, Lbar;->c(Ljava/lang/Object;)I

    .line 2
    .line 3
    .line 4
    move-result p1

    .line 5
    if-ltz p1, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0, p1}, Lbar;->g(I)Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    invoke-static {p2, v0}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 12
    .line 13
    .line 14
    move-result p2

    .line 15
    if-eqz p2, :cond_0

    .line 16
    .line 17
    invoke-virtual {p0, p1}, Lbar;->e(I)Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    const/4 p0, 0x1

    .line 21
    goto :goto_0

    .line 22
    :cond_0
    const/4 p0, 0x0

    .line 23
    :goto_0
    return p0
.end method

.method public final replace(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 0

    .line 24
    invoke-virtual {p0, p1}, Lbar;->c(Ljava/lang/Object;)I

    move-result p1

    if-ltz p1, :cond_0

    .line 25
    invoke-virtual {p0, p1, p2}, Lbar;->f(ILjava/lang/Object;)Ljava/lang/Object;

    move-result-object p0

    goto :goto_0

    :cond_0
    const/4 p0, 0x0

    :goto_0
    return-object p0
.end method

.method public final replace(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Z
    .locals 1

    .line 1
    invoke-virtual {p0, p1}, Lbar;->c(Ljava/lang/Object;)I

    .line 2
    .line 3
    .line 4
    move-result p1

    .line 5
    if-ltz p1, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0, p1}, Lbar;->g(I)Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    invoke-static {p2, v0}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 12
    .line 13
    .line 14
    move-result p2

    .line 15
    if-eqz p2, :cond_0

    .line 16
    .line 17
    invoke-virtual {p0, p1, p3}, Lbar;->f(ILjava/lang/Object;)Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    const/4 p0, 0x1

    .line 21
    goto :goto_0

    .line 22
    :cond_0
    const/4 p0, 0x0

    .line 23
    :goto_0
    return p0
.end method

.method public final size()I
    .locals 0

    .line 1
    iget p0, p0, Lbar;->d:I

    .line 2
    .line 3
    return p0
.end method

.method public final toString()Ljava/lang/String;
    .locals 5

    .line 1
    invoke-virtual {p0}, Lbar;->isEmpty()Z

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
    goto :goto_3

    .line 10
    :cond_0
    iget v0, p0, Lbar;->d:I

    .line 11
    .line 12
    mul-int/lit8 v0, v0, 0x1c

    .line 13
    .line 14
    new-instance v1, Ljava/lang/StringBuilder;

    .line 15
    .line 16
    invoke-direct {v1, v0}, Ljava/lang/StringBuilder;-><init>(I)V

    .line 17
    .line 18
    .line 19
    const/16 v0, 0x7b

    .line 20
    .line 21
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 22
    .line 23
    .line 24
    iget v0, p0, Lbar;->d:I

    .line 25
    .line 26
    const/4 v2, 0x0

    .line 27
    :goto_0
    if-ge v2, v0, :cond_4

    .line 28
    .line 29
    if-lez v2, :cond_1

    .line 30
    .line 31
    const-string v3, ", "

    .line 32
    .line 33
    invoke-virtual {v1, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 34
    .line 35
    .line 36
    :cond_1
    invoke-virtual {p0, v2}, Lbar;->d(I)Ljava/lang/Object;

    .line 37
    .line 38
    .line 39
    move-result-object v3

    .line 40
    const-string v4, "(this Map)"

    .line 41
    .line 42
    if-eq v3, v1, :cond_2

    .line 43
    .line 44
    invoke-virtual {v1, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 45
    .line 46
    .line 47
    goto :goto_1

    .line 48
    :cond_2
    invoke-virtual {v1, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 49
    .line 50
    .line 51
    :goto_1
    const/16 v3, 0x3d

    .line 52
    .line 53
    invoke-virtual {v1, v3}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 54
    .line 55
    .line 56
    invoke-virtual {p0, v2}, Lbar;->g(I)Ljava/lang/Object;

    .line 57
    .line 58
    .line 59
    move-result-object v3

    .line 60
    if-eq v3, v1, :cond_3

    .line 61
    .line 62
    invoke-virtual {v1, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 63
    .line 64
    .line 65
    goto :goto_2

    .line 66
    :cond_3
    invoke-virtual {v1, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 67
    .line 68
    .line 69
    :goto_2
    add-int/lit8 v2, v2, 0x1

    .line 70
    .line 71
    goto :goto_0

    .line 72
    :cond_4
    const/16 p0, 0x7d

    .line 73
    .line 74
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 75
    .line 76
    .line 77
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 78
    .line 79
    .line 80
    move-result-object p0

    .line 81
    :goto_3
    return-object p0
.end method
