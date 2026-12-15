.class public final Lzyt;
.super Ljava/lang/Object;
.source "PG"


# direct methods
.method public static a(Ljava/util/List;)Landroid/graphics/Rect;
    .locals 6

    .line 1
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    const/high16 v0, -0x80000000

    .line 6
    .line 7
    const v1, 0x7fffffff

    .line 8
    .line 9
    .line 10
    move v2, v1

    .line 11
    move v3, v2

    .line 12
    move v1, v0

    .line 13
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 14
    .line 15
    .line 16
    move-result v4

    .line 17
    if-eqz v4, :cond_0

    .line 18
    .line 19
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 20
    .line 21
    .line 22
    move-result-object v4

    .line 23
    check-cast v4, Landroid/graphics/Point;

    .line 24
    .line 25
    iget v5, v4, Landroid/graphics/Point;->x:I

    .line 26
    .line 27
    invoke-static {v2, v5}, Ljava/lang/Math;->min(II)I

    .line 28
    .line 29
    .line 30
    move-result v2

    .line 31
    iget v5, v4, Landroid/graphics/Point;->x:I

    .line 32
    .line 33
    invoke-static {v0, v5}, Ljava/lang/Math;->max(II)I

    .line 34
    .line 35
    .line 36
    move-result v0

    .line 37
    iget v5, v4, Landroid/graphics/Point;->y:I

    .line 38
    .line 39
    invoke-static {v3, v5}, Ljava/lang/Math;->min(II)I

    .line 40
    .line 41
    .line 42
    move-result v3

    .line 43
    iget v4, v4, Landroid/graphics/Point;->y:I

    .line 44
    .line 45
    invoke-static {v1, v4}, Ljava/lang/Math;->max(II)I

    .line 46
    .line 47
    .line 48
    move-result v1

    .line 49
    goto :goto_0

    .line 50
    :cond_0
    new-instance p0, Landroid/graphics/Rect;

    .line 51
    .line 52
    invoke-direct {p0, v2, v3, v0, v1}, Landroid/graphics/Rect;-><init>(IIII)V

    .line 53
    .line 54
    .line 55
    return-object p0
.end method

.method public static b(Lmjr;)Ljava/util/List;
    .locals 17

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    const/4 v1, 0x4

    .line 4
    new-array v1, v1, [Landroid/graphics/Point;

    .line 5
    .line 6
    iget v2, v0, Lmjr;->e:F

    .line 7
    .line 8
    float-to-double v2, v2

    .line 9
    invoke-static {v2, v3}, Ljava/lang/Math;->toRadians(D)D

    .line 10
    .line 11
    .line 12
    move-result-wide v4

    .line 13
    invoke-static {v4, v5}, Ljava/lang/Math;->sin(D)D

    .line 14
    .line 15
    .line 16
    move-result-wide v4

    .line 17
    invoke-static {v2, v3}, Ljava/lang/Math;->toRadians(D)D

    .line 18
    .line 19
    .line 20
    move-result-wide v2

    .line 21
    invoke-static {v2, v3}, Ljava/lang/Math;->cos(D)D

    .line 22
    .line 23
    .line 24
    move-result-wide v2

    .line 25
    new-instance v6, Landroid/graphics/Point;

    .line 26
    .line 27
    iget v7, v0, Lmjr;->a:I

    .line 28
    .line 29
    iget v8, v0, Lmjr;->b:I

    .line 30
    .line 31
    invoke-direct {v6, v7, v8}, Landroid/graphics/Point;-><init>(II)V

    .line 32
    .line 33
    .line 34
    const/4 v9, 0x0

    .line 35
    aput-object v6, v1, v9

    .line 36
    .line 37
    int-to-double v6, v7

    .line 38
    new-instance v10, Landroid/graphics/Point;

    .line 39
    .line 40
    iget v11, v0, Lmjr;->c:I

    .line 41
    .line 42
    int-to-double v11, v11

    .line 43
    mul-double v13, v11, v2

    .line 44
    .line 45
    move v15, v9

    .line 46
    move-object/from16 v16, v10

    .line 47
    .line 48
    int-to-double v9, v8

    .line 49
    mul-double/2addr v11, v4

    .line 50
    add-double/2addr v9, v11

    .line 51
    add-double/2addr v6, v13

    .line 52
    double-to-int v6, v6

    .line 53
    double-to-int v7, v9

    .line 54
    move-object/from16 v8, v16

    .line 55
    .line 56
    invoke-direct {v8, v6, v7}, Landroid/graphics/Point;-><init>(II)V

    .line 57
    .line 58
    .line 59
    const/4 v6, 0x1

    .line 60
    aput-object v8, v1, v6

    .line 61
    .line 62
    new-instance v7, Landroid/graphics/Point;

    .line 63
    .line 64
    iget v8, v8, Landroid/graphics/Point;->x:I

    .line 65
    .line 66
    int-to-double v8, v8

    .line 67
    iget v0, v0, Lmjr;->d:I

    .line 68
    .line 69
    int-to-double v10, v0

    .line 70
    mul-double/2addr v4, v10

    .line 71
    aget-object v0, v1, v6

    .line 72
    .line 73
    iget v0, v0, Landroid/graphics/Point;->y:I

    .line 74
    .line 75
    int-to-double v12, v0

    .line 76
    mul-double/2addr v10, v2

    .line 77
    add-double/2addr v12, v10

    .line 78
    sub-double/2addr v8, v4

    .line 79
    double-to-int v0, v8

    .line 80
    double-to-int v2, v12

    .line 81
    invoke-direct {v7, v0, v2}, Landroid/graphics/Point;-><init>(II)V

    .line 82
    .line 83
    .line 84
    const/4 v0, 0x2

    .line 85
    aput-object v7, v1, v0

    .line 86
    .line 87
    new-instance v2, Landroid/graphics/Point;

    .line 88
    .line 89
    aget-object v3, v1, v15

    .line 90
    .line 91
    iget v3, v3, Landroid/graphics/Point;->x:I

    .line 92
    .line 93
    aget-object v4, v1, v0

    .line 94
    .line 95
    iget v4, v4, Landroid/graphics/Point;->x:I

    .line 96
    .line 97
    aget-object v5, v1, v6

    .line 98
    .line 99
    iget v5, v5, Landroid/graphics/Point;->x:I

    .line 100
    .line 101
    sub-int/2addr v4, v5

    .line 102
    add-int/2addr v3, v4

    .line 103
    aget-object v4, v1, v15

    .line 104
    .line 105
    iget v4, v4, Landroid/graphics/Point;->y:I

    .line 106
    .line 107
    aget-object v0, v1, v0

    .line 108
    .line 109
    iget v0, v0, Landroid/graphics/Point;->y:I

    .line 110
    .line 111
    aget-object v5, v1, v6

    .line 112
    .line 113
    iget v5, v5, Landroid/graphics/Point;->y:I

    .line 114
    .line 115
    sub-int/2addr v0, v5

    .line 116
    add-int/2addr v4, v0

    .line 117
    invoke-direct {v2, v3, v4}, Landroid/graphics/Point;-><init>(II)V

    .line 118
    .line 119
    .line 120
    const/4 v0, 0x3

    .line 121
    aput-object v2, v1, v0

    .line 122
    .line 123
    invoke-static {v1}, Ljava/util/Arrays;->asList([Ljava/lang/Object;)Ljava/util/List;

    .line 124
    .line 125
    .line 126
    move-result-object v0

    .line 127
    return-object v0
.end method

.method public static final c(Ljava/lang/String;Ljava/lang/Throwable;)Ljava/util/concurrent/CancellationException;
    .locals 1

    .line 1
    new-instance v0, Ljava/util/concurrent/CancellationException;

    .line 2
    .line 3
    invoke-direct {v0, p0}, Ljava/util/concurrent/CancellationException;-><init>(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-virtual {v0, p1}, Ljava/util/concurrent/CancellationException;->initCause(Ljava/lang/Throwable;)Ljava/lang/Throwable;

    .line 7
    .line 8
    .line 9
    return-object v0
.end method

.method public static final d(Ljava/util/Collection;Lacvx;)Ljava/lang/Object;
    .locals 8

    .line 1
    invoke-interface {p0}, Ljava/util/Collection;->isEmpty()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    sget-object p0, Lacuo;->a:Lacuo;

    .line 8
    .line 9
    goto :goto_3

    .line 10
    :cond_0
    new-instance v0, Laaqj;

    .line 11
    .line 12
    const/4 v1, 0x0

    .line 13
    new-array v2, v1, [Ladco;

    .line 14
    .line 15
    invoke-interface {p0, v2}, Ljava/util/Collection;->toArray([Ljava/lang/Object;)[Ljava/lang/Object;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    check-cast p0, [Ladco;

    .line 20
    .line 21
    invoke-direct {v0, p0}, Laaqj;-><init>([Ladco;)V

    .line 22
    .line 23
    .line 24
    new-instance p0, Ladbs;

    .line 25
    .line 26
    invoke-static {p1}, Lzws;->D(Lacvx;)Lacvx;

    .line 27
    .line 28
    .line 29
    move-result-object p1

    .line 30
    const/4 v2, 0x1

    .line 31
    invoke-direct {p0, p1, v2}, Ladbs;-><init>(Lacvx;I)V

    .line 32
    .line 33
    .line 34
    invoke-virtual {p0}, Ladbs;->A()V

    .line 35
    .line 36
    .line 37
    iget-object p1, v0, Laaqj;->a:Ljava/lang/Object;

    .line 38
    .line 39
    check-cast p1, [Ladco;

    .line 40
    .line 41
    array-length v3, p1

    .line 42
    new-array v4, v3, [Ladbk;

    .line 43
    .line 44
    move v5, v1

    .line 45
    :goto_0
    if-ge v5, v3, :cond_1

    .line 46
    .line 47
    aget-object v6, p1, v5

    .line 48
    .line 49
    invoke-interface {v6}, Ladco;->jP()V

    .line 50
    .line 51
    .line 52
    new-instance v7, Ladbk;

    .line 53
    .line 54
    invoke-direct {v7, v0, p0}, Ladbk;-><init>(Laaqj;Ladbr;)V

    .line 55
    .line 56
    .line 57
    invoke-static {v6, v2, v7}, Lacyz;->A(Ladds;ZLaddv;)Ladcz;

    .line 58
    .line 59
    .line 60
    move-result-object v6

    .line 61
    iput-object v6, v7, Ladbk;->a:Ladcz;

    .line 62
    .line 63
    aput-object v7, v4, v5

    .line 64
    .line 65
    add-int/lit8 v5, v5, 0x1

    .line 66
    .line 67
    goto :goto_0

    .line 68
    :cond_1
    new-instance p1, Ladbl;

    .line 69
    .line 70
    invoke-direct {p1, v4}, Ladbl;-><init>([Ladbk;)V

    .line 71
    .line 72
    .line 73
    :goto_1
    if-ge v1, v3, :cond_2

    .line 74
    .line 75
    aget-object v0, v4, v1

    .line 76
    .line 77
    iget-object v0, v0, Ladbk;->b:Ladbg;

    .line 78
    .line 79
    invoke-virtual {v0, p1}, Ladbg;->c(Ljava/lang/Object;)V

    .line 80
    .line 81
    .line 82
    add-int/lit8 v1, v1, 0x1

    .line 83
    .line 84
    goto :goto_1

    .line 85
    :cond_2
    invoke-interface {p0}, Ladbr;->k()Z

    .line 86
    .line 87
    .line 88
    move-result v0

    .line 89
    if-eqz v0, :cond_3

    .line 90
    .line 91
    invoke-virtual {p1}, Ladbl;->a()V

    .line 92
    .line 93
    .line 94
    goto :goto_2

    .line 95
    :cond_3
    invoke-virtual {p0, p1}, Ladbs;->B(Ljava/lang/Object;)V

    .line 96
    .line 97
    .line 98
    :goto_2
    invoke-virtual {p0}, Ladbs;->n()Ljava/lang/Object;

    .line 99
    .line 100
    .line 101
    move-result-object p0

    .line 102
    :goto_3
    return-object p0
.end method

.method public static final e(Ljava/util/Collection;Lacvx;)Ljava/lang/Object;
    .locals 4

    .line 1
    instance-of v0, p1, Ladbm;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p1

    .line 6
    check-cast v0, Ladbm;

    .line 7
    .line 8
    iget v1, v0, Ladbm;->c:I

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
    iput v1, v0, Ladbm;->c:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Ladbm;

    .line 21
    .line 22
    invoke-direct {v0, p1}, Lacwo;-><init>(Lacvx;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    iget-object p1, v0, Ladbm;->b:Ljava/lang/Object;

    .line 26
    .line 27
    sget-object v1, Lacwf;->a:Lacwf;

    .line 28
    .line 29
    iget v2, v0, Ladbm;->c:I

    .line 30
    .line 31
    const/4 v3, 0x1

    .line 32
    if-eqz v2, :cond_2

    .line 33
    .line 34
    if-ne v2, v3, :cond_1

    .line 35
    .line 36
    iget-object p0, v0, Ladbm;->a:Ljava/lang/Object;

    .line 37
    .line 38
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 39
    .line 40
    .line 41
    goto :goto_1

    .line 42
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 43
    .line 44
    const-string p1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 45
    .line 46
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 47
    .line 48
    .line 49
    throw p0

    .line 50
    :cond_2
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 51
    .line 52
    .line 53
    invoke-interface {p0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 54
    .line 55
    .line 56
    move-result-object p0

    .line 57
    :goto_1
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 58
    .line 59
    .line 60
    move-result p1

    .line 61
    if-eqz p1, :cond_3

    .line 62
    .line 63
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 64
    .line 65
    .line 66
    move-result-object p1

    .line 67
    check-cast p1, Ladds;

    .line 68
    .line 69
    iput-object p0, v0, Ladbm;->a:Ljava/lang/Object;

    .line 70
    .line 71
    iput v3, v0, Ladbm;->c:I

    .line 72
    .line 73
    invoke-interface {p1, v0}, Ladds;->o(Lacvx;)Ljava/lang/Object;

    .line 74
    .line 75
    .line 76
    move-result-object p1

    .line 77
    if-eq p1, v1, :cond_4

    .line 78
    .line 79
    goto :goto_1

    .line 80
    :cond_3
    sget-object v1, Lactx;->a:Lactx;

    .line 81
    .line 82
    :cond_4
    return-object v1
.end method
