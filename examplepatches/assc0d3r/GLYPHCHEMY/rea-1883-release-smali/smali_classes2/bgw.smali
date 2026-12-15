.class public final Lbgw;
.super Lbeq;
.source "PG"


# instance fields
.field final k:Ljava/lang/String;

.field public final l:Landroid/util/SparseArray;

.field public final m:Landroid/util/SparseArray;

.field n:[F


# direct methods
.method public constructor <init>(Ljava/lang/String;Landroid/util/SparseArray;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Lbeq;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Landroid/util/SparseArray;

    .line 5
    .line 6
    invoke-direct {v0}, Landroid/util/SparseArray;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lbgw;->m:Landroid/util/SparseArray;

    .line 10
    .line 11
    const-string v0, ","

    .line 12
    .line 13
    invoke-virtual {p1, v0}, Ljava/lang/String;->split(Ljava/lang/String;)[Ljava/lang/String;

    .line 14
    .line 15
    .line 16
    move-result-object p1

    .line 17
    const/4 v0, 0x1

    .line 18
    aget-object p1, p1, v0

    .line 19
    .line 20
    iput-object p1, p0, Lbgw;->k:Ljava/lang/String;

    .line 21
    .line 22
    iput-object p2, p0, Lbgw;->l:Landroid/util/SparseArray;

    .line 23
    .line 24
    return-void
.end method


# virtual methods
.method public final b(IFFIF)V
    .locals 0

    .line 1
    new-instance p0, Ljava/lang/RuntimeException;

    .line 2
    .line 3
    const-string p1, "Wrong call for custom attribute"

    .line 4
    .line 5
    invoke-direct {p0, p1}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    throw p0
.end method

.method public final c(I)V
    .locals 16

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget-object v1, v0, Lbgw;->l:Landroid/util/SparseArray;

    .line 4
    .line 5
    invoke-virtual {v1}, Landroid/util/SparseArray;->size()I

    .line 6
    .line 7
    .line 8
    move-result v2

    .line 9
    const/4 v3, 0x0

    .line 10
    invoke-virtual {v1, v3}, Landroid/util/SparseArray;->valueAt(I)Ljava/lang/Object;

    .line 11
    .line 12
    .line 13
    move-result-object v4

    .line 14
    check-cast v4, Lbiq;

    .line 15
    .line 16
    invoke-virtual {v4}, Lbiq;->b()I

    .line 17
    .line 18
    .line 19
    move-result v4

    .line 20
    new-array v5, v2, [D

    .line 21
    .line 22
    add-int/lit8 v6, v4, 0x2

    .line 23
    .line 24
    new-array v7, v6, [F

    .line 25
    .line 26
    iput-object v7, v0, Lbgw;->n:[F

    .line 27
    .line 28
    new-array v7, v4, [F

    .line 29
    .line 30
    iput-object v7, v0, Lbgw;->g:[F

    .line 31
    .line 32
    const/4 v7, 0x2

    .line 33
    new-array v7, v7, [I

    .line 34
    .line 35
    const/4 v8, 0x1

    .line 36
    aput v6, v7, v8

    .line 37
    .line 38
    aput v2, v7, v3

    .line 39
    .line 40
    sget-object v6, Ljava/lang/Double;->TYPE:Ljava/lang/Class;

    .line 41
    .line 42
    invoke-static {v6, v7}, Ljava/lang/reflect/Array;->newInstance(Ljava/lang/Class;[I)Ljava/lang/Object;

    .line 43
    .line 44
    .line 45
    move-result-object v6

    .line 46
    check-cast v6, [[D

    .line 47
    .line 48
    move v7, v3

    .line 49
    :goto_0
    if-ge v7, v2, :cond_1

    .line 50
    .line 51
    invoke-virtual {v1, v7}, Landroid/util/SparseArray;->keyAt(I)I

    .line 52
    .line 53
    .line 54
    move-result v9

    .line 55
    invoke-virtual {v1, v7}, Landroid/util/SparseArray;->valueAt(I)Ljava/lang/Object;

    .line 56
    .line 57
    .line 58
    move-result-object v10

    .line 59
    check-cast v10, Lbiq;

    .line 60
    .line 61
    iget-object v11, v0, Lbgw;->m:Landroid/util/SparseArray;

    .line 62
    .line 63
    invoke-virtual {v11, v7}, Landroid/util/SparseArray;->valueAt(I)Ljava/lang/Object;

    .line 64
    .line 65
    .line 66
    move-result-object v11

    .line 67
    check-cast v11, [F

    .line 68
    .line 69
    int-to-double v12, v9

    .line 70
    const-wide v14, 0x3f847ae147ae147bL    # 0.01

    .line 71
    .line 72
    .line 73
    .line 74
    .line 75
    mul-double/2addr v12, v14

    .line 76
    aput-wide v12, v5, v7

    .line 77
    .line 78
    iget-object v9, v0, Lbgw;->n:[F

    .line 79
    .line 80
    invoke-virtual {v10, v9}, Lbiq;->c([F)V

    .line 81
    .line 82
    .line 83
    move v9, v3

    .line 84
    :goto_1
    iget-object v10, v0, Lbgw;->n:[F

    .line 85
    .line 86
    array-length v12, v10

    .line 87
    if-ge v9, v12, :cond_0

    .line 88
    .line 89
    aget-object v12, v6, v7

    .line 90
    .line 91
    aget v10, v10, v9

    .line 92
    .line 93
    float-to-double v13, v10

    .line 94
    aput-wide v13, v12, v9

    .line 95
    .line 96
    add-int/lit8 v9, v9, 0x1

    .line 97
    .line 98
    goto :goto_1

    .line 99
    :cond_0
    aget-object v9, v6, v7

    .line 100
    .line 101
    aget v10, v11, v3

    .line 102
    .line 103
    float-to-double v12, v10

    .line 104
    aput-wide v12, v9, v4

    .line 105
    .line 106
    add-int/lit8 v10, v4, 0x1

    .line 107
    .line 108
    aget v11, v11, v8

    .line 109
    .line 110
    float-to-double v11, v11

    .line 111
    aput-wide v11, v9, v10

    .line 112
    .line 113
    add-int/lit8 v7, v7, 0x1

    .line 114
    .line 115
    goto :goto_0

    .line 116
    :cond_1
    move/from16 v7, p1

    .line 117
    .line 118
    invoke-static {v7, v5, v6}, Lbeb;->f(I[D[[D)Lbeb;

    .line 119
    .line 120
    .line 121
    move-result-object v1

    .line 122
    iput-object v1, v0, Lbgw;->a:Lbeb;

    .line 123
    .line 124
    return-void
.end method

.method public final e(Landroid/view/View;FJLcdy;)Z
    .locals 10

    .line 1
    iget-object v0, p0, Lbgw;->a:Lbeb;

    .line 2
    .line 3
    float-to-double v1, p2

    .line 4
    iget-object p2, p0, Lbgw;->n:[F

    .line 5
    .line 6
    invoke-virtual {v0, v1, v2, p2}, Lbeb;->b(D[F)V

    .line 7
    .line 8
    .line 9
    iget-object p2, p0, Lbgw;->n:[F

    .line 10
    .line 11
    array-length v0, p2

    .line 12
    add-int/lit8 v1, v0, -0x2

    .line 13
    .line 14
    aget v1, p2, v1

    .line 15
    .line 16
    add-int/lit8 v0, v0, -0x1

    .line 17
    .line 18
    aget p2, p2, v0

    .line 19
    .line 20
    iget-wide v2, p0, Lbgw;->i:J

    .line 21
    .line 22
    sub-long v2, p3, v2

    .line 23
    .line 24
    iget v0, p0, Lbgw;->j:F

    .line 25
    .line 26
    invoke-static {v0}, Ljava/lang/Float;->isNaN(F)Z

    .line 27
    .line 28
    .line 29
    move-result v0

    .line 30
    const/4 v4, 0x0

    .line 31
    if-eqz v0, :cond_0

    .line 32
    .line 33
    iget-object v0, p0, Lbgw;->k:Ljava/lang/String;

    .line 34
    .line 35
    invoke-virtual {p5, p1, v0}, Lcdy;->r(Ljava/lang/Object;Ljava/lang/String;)F

    .line 36
    .line 37
    .line 38
    move-result p5

    .line 39
    iput p5, p0, Lbgw;->j:F

    .line 40
    .line 41
    invoke-static {p5}, Ljava/lang/Float;->isNaN(F)Z

    .line 42
    .line 43
    .line 44
    move-result p5

    .line 45
    if-eqz p5, :cond_0

    .line 46
    .line 47
    iput v4, p0, Lbgw;->j:F

    .line 48
    .line 49
    :cond_0
    iget p5, p0, Lbgw;->j:F

    .line 50
    .line 51
    float-to-double v5, p5

    .line 52
    long-to-double v2, v2

    .line 53
    const-wide v7, 0x3e112e0be826d695L    # 1.0E-9

    .line 54
    .line 55
    .line 56
    .line 57
    .line 58
    mul-double/2addr v2, v7

    .line 59
    float-to-double v7, v1

    .line 60
    mul-double/2addr v2, v7

    .line 61
    add-double/2addr v5, v2

    .line 62
    const-wide/high16 v2, 0x3ff0000000000000L    # 1.0

    .line 63
    .line 64
    rem-double/2addr v5, v2

    .line 65
    double-to-float p5, v5

    .line 66
    iput p5, p0, Lbgw;->j:F

    .line 67
    .line 68
    iput-wide p3, p0, Lbgw;->i:J

    .line 69
    .line 70
    invoke-virtual {p0, p5}, Lbeq;->a(F)F

    .line 71
    .line 72
    .line 73
    move-result p3

    .line 74
    const/4 p4, 0x0

    .line 75
    iput-boolean p4, p0, Lbgw;->h:Z

    .line 76
    .line 77
    move p5, p4

    .line 78
    :goto_0
    iget-object v0, p0, Lbgw;->g:[F

    .line 79
    .line 80
    array-length v2, v0

    .line 81
    const/4 v3, 0x1

    .line 82
    if-ge p5, v2, :cond_2

    .line 83
    .line 84
    iget-boolean v2, p0, Lbgw;->h:Z

    .line 85
    .line 86
    iget-object v5, p0, Lbgw;->n:[F

    .line 87
    .line 88
    aget v5, v5, p5

    .line 89
    .line 90
    float-to-double v6, v5

    .line 91
    const-wide/16 v8, 0x0

    .line 92
    .line 93
    cmpl-double v6, v6, v8

    .line 94
    .line 95
    if-nez v6, :cond_1

    .line 96
    .line 97
    move v3, p4

    .line 98
    :cond_1
    or-int/2addr v2, v3

    .line 99
    iput-boolean v2, p0, Lbgw;->h:Z

    .line 100
    .line 101
    mul-float/2addr v5, p3

    .line 102
    add-float/2addr v5, p2

    .line 103
    aput v5, v0, p5

    .line 104
    .line 105
    add-int/lit8 p5, p5, 0x1

    .line 106
    .line 107
    goto :goto_0

    .line 108
    :cond_2
    iget-object p2, p0, Lbgw;->l:Landroid/util/SparseArray;

    .line 109
    .line 110
    invoke-virtual {p2, p4}, Landroid/util/SparseArray;->valueAt(I)Ljava/lang/Object;

    .line 111
    .line 112
    .line 113
    move-result-object p2

    .line 114
    check-cast p2, Lbiq;

    .line 115
    .line 116
    iget-object p3, p0, Lbgw;->g:[F

    .line 117
    .line 118
    invoke-static {p2, p1, p3}, Lbjl;->s(Lbiq;Landroid/view/View;[F)V

    .line 119
    .line 120
    .line 121
    cmpl-float p1, v1, v4

    .line 122
    .line 123
    if-eqz p1, :cond_3

    .line 124
    .line 125
    iput-boolean v3, p0, Lbgw;->h:Z

    .line 126
    .line 127
    :cond_3
    iget-boolean p0, p0, Lbgw;->h:Z

    .line 128
    .line 129
    return p0
.end method
