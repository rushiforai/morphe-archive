.class public final Ltpt;
.super Landroid/graphics/drawable/Drawable;
.source "PG"


# instance fields
.field public final a:Ltps;

.field public b:F

.field public c:F

.field private final d:Landroid/graphics/Path;

.field private final e:Landroid/graphics/Paint;

.field private final f:Landroid/graphics/Paint;

.field private final g:Landroid/graphics/Path;

.field private h:Z


# direct methods
.method public constructor <init>(Ltps;)V
    .locals 18

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    invoke-direct {v0}, Landroid/graphics/drawable/Drawable;-><init>()V

    .line 6
    .line 7
    .line 8
    const/high16 v2, 0x7fc00000    # Float.NaN

    .line 9
    .line 10
    iput v2, v0, Ltpt;->b:F

    .line 11
    .line 12
    iput v2, v0, Ltpt;->c:F

    .line 13
    .line 14
    const/4 v2, 0x0

    .line 15
    iput-boolean v2, v0, Ltpt;->h:Z

    .line 16
    .line 17
    iput-object v1, v0, Ltpt;->a:Ltps;

    .line 18
    .line 19
    new-instance v2, Landroid/graphics/Path;

    .line 20
    .line 21
    invoke-direct {v2}, Landroid/graphics/Path;-><init>()V

    .line 22
    .line 23
    .line 24
    iput-object v2, v0, Ltpt;->d:Landroid/graphics/Path;

    .line 25
    .line 26
    iget v3, v1, Ltps;->a:I

    .line 27
    .line 28
    int-to-float v3, v3

    .line 29
    iget v4, v1, Ltps;->b:I

    .line 30
    .line 31
    int-to-float v4, v4

    .line 32
    iget v5, v1, Ltps;->c:I

    .line 33
    .line 34
    int-to-float v5, v5

    .line 35
    add-float v6, v4, v4

    .line 36
    .line 37
    div-float v6, v3, v6

    .line 38
    .line 39
    float-to-double v7, v6

    .line 40
    invoke-static {v7, v8}, Ljava/lang/Math;->atan(D)D

    .line 41
    .line 42
    .line 43
    move-result-wide v7

    .line 44
    double-to-float v7, v7

    .line 45
    float-to-double v7, v7

    .line 46
    float-to-double v9, v5

    .line 47
    invoke-static {v7, v8}, Ljava/lang/Math;->sin(D)D

    .line 48
    .line 49
    .line 50
    move-result-wide v11

    .line 51
    div-double/2addr v9, v11

    .line 52
    div-float v6, v5, v6

    .line 53
    .line 54
    float-to-double v11, v6

    .line 55
    invoke-static {v7, v8}, Ljava/lang/Math;->sin(D)D

    .line 56
    .line 57
    .line 58
    move-result-wide v13

    .line 59
    mul-double/2addr v13, v11

    .line 60
    invoke-static {v7, v8}, Ljava/lang/Math;->cos(D)D

    .line 61
    .line 62
    .line 63
    move-result-wide v15

    .line 64
    mul-double/2addr v11, v15

    .line 65
    invoke-static {v7, v8}, Ljava/lang/Math;->toDegrees(D)D

    .line 66
    .line 67
    .line 68
    move-result-wide v6

    .line 69
    double-to-float v7, v6

    .line 70
    invoke-virtual {v2}, Landroid/graphics/Path;->reset()V

    .line 71
    .line 72
    .line 73
    const/4 v15, 0x0

    .line 74
    invoke-virtual {v2, v15, v15}, Landroid/graphics/Path;->moveTo(FF)V

    .line 75
    .line 76
    .line 77
    invoke-virtual {v2, v3, v15}, Landroid/graphics/Path;->lineTo(FF)V

    .line 78
    .line 79
    .line 80
    const/high16 v6, 0x40000000    # 2.0f

    .line 81
    .line 82
    div-float/2addr v3, v6

    .line 83
    double-to-float v6, v13

    .line 84
    add-float/2addr v6, v3

    .line 85
    float-to-double v13, v4

    .line 86
    sub-double v11, v13, v11

    .line 87
    .line 88
    double-to-float v4, v11

    .line 89
    invoke-virtual {v2, v6, v4}, Landroid/graphics/Path;->lineTo(FF)V

    .line 90
    .line 91
    .line 92
    const/high16 v4, 0x43340000    # 180.0f

    .line 93
    .line 94
    add-float v6, v7, v7

    .line 95
    .line 96
    sub-float v8, v4, v6

    .line 97
    .line 98
    sub-double/2addr v13, v9

    .line 99
    double-to-float v4, v13

    .line 100
    move v6, v3

    .line 101
    sub-float v3, v6, v5

    .line 102
    .line 103
    move v9, v4

    .line 104
    sub-float v4, v9, v5

    .line 105
    .line 106
    add-float/2addr v6, v5

    .line 107
    add-float/2addr v5, v9

    .line 108
    const/4 v9, 0x0

    .line 109
    move/from16 v17, v6

    .line 110
    .line 111
    move v6, v5

    .line 112
    move/from16 v5, v17

    .line 113
    .line 114
    invoke-virtual/range {v2 .. v9}, Landroid/graphics/Path;->arcTo(FFFFFFZ)V

    .line 115
    .line 116
    .line 117
    invoke-virtual {v2, v15, v15}, Landroid/graphics/Path;->lineTo(FF)V

    .line 118
    .line 119
    .line 120
    invoke-virtual {v2}, Landroid/graphics/Path;->close()V

    .line 121
    .line 122
    .line 123
    new-instance v2, Landroid/graphics/Paint;

    .line 124
    .line 125
    invoke-direct {v2}, Landroid/graphics/Paint;-><init>()V

    .line 126
    .line 127
    .line 128
    iput-object v2, v0, Ltpt;->e:Landroid/graphics/Paint;

    .line 129
    .line 130
    iget v3, v1, Ltps;->g:I

    .line 131
    .line 132
    invoke-virtual {v2, v3}, Landroid/graphics/Paint;->setColor(I)V

    .line 133
    .line 134
    .line 135
    sget-object v3, Landroid/graphics/Paint$Style;->FILL:Landroid/graphics/Paint$Style;

    .line 136
    .line 137
    invoke-virtual {v2, v3}, Landroid/graphics/Paint;->setStyle(Landroid/graphics/Paint$Style;)V

    .line 138
    .line 139
    .line 140
    const/4 v3, 0x1

    .line 141
    invoke-virtual {v2, v3}, Landroid/graphics/Paint;->setAntiAlias(Z)V

    .line 142
    .line 143
    .line 144
    iget v2, v1, Ltps;->h:I

    .line 145
    .line 146
    if-eqz v2, :cond_0

    .line 147
    .line 148
    iget v4, v1, Ltps;->i:I

    .line 149
    .line 150
    if-lez v4, :cond_0

    .line 151
    .line 152
    iget v4, v1, Ltps;->g:I

    .line 153
    .line 154
    if-eq v4, v2, :cond_0

    .line 155
    .line 156
    new-instance v2, Landroid/graphics/Paint;

    .line 157
    .line 158
    invoke-direct {v2}, Landroid/graphics/Paint;-><init>()V

    .line 159
    .line 160
    .line 161
    iput-object v2, v0, Ltpt;->f:Landroid/graphics/Paint;

    .line 162
    .line 163
    iget v1, v1, Ltps;->i:I

    .line 164
    .line 165
    int-to-float v1, v1

    .line 166
    invoke-virtual {v2, v1}, Landroid/graphics/Paint;->setStrokeWidth(F)V

    .line 167
    .line 168
    .line 169
    sget-object v1, Landroid/graphics/Paint$Style;->STROKE:Landroid/graphics/Paint$Style;

    .line 170
    .line 171
    invoke-virtual {v2, v1}, Landroid/graphics/Paint;->setStyle(Landroid/graphics/Paint$Style;)V

    .line 172
    .line 173
    .line 174
    invoke-virtual {v2, v3}, Landroid/graphics/Paint;->setAntiAlias(Z)V

    .line 175
    .line 176
    .line 177
    sget-object v1, Landroid/graphics/Paint$Cap;->ROUND:Landroid/graphics/Paint$Cap;

    .line 178
    .line 179
    invoke-virtual {v2, v1}, Landroid/graphics/Paint;->setStrokeCap(Landroid/graphics/Paint$Cap;)V

    .line 180
    .line 181
    .line 182
    sget-object v1, Landroid/graphics/Paint$Join;->ROUND:Landroid/graphics/Paint$Join;

    .line 183
    .line 184
    invoke-virtual {v2, v1}, Landroid/graphics/Paint;->setStrokeJoin(Landroid/graphics/Paint$Join;)V

    .line 185
    .line 186
    .line 187
    goto :goto_0

    .line 188
    :cond_0
    const/4 v1, 0x0

    .line 189
    iput-object v1, v0, Ltpt;->f:Landroid/graphics/Paint;

    .line 190
    .line 191
    :goto_0
    new-instance v1, Landroid/graphics/Path;

    .line 192
    .line 193
    invoke-direct {v1}, Landroid/graphics/Path;-><init>()V

    .line 194
    .line 195
    .line 196
    iput-object v1, v0, Ltpt;->g:Landroid/graphics/Path;

    .line 197
    .line 198
    return-void
.end method

.method public static d(Landroid/content/Context;Landroid/util/AttributeSet;)Ltps;
    .locals 7

    .line 1
    sget-object v0, Ltpq;->k:[I

    .line 2
    .line 3
    invoke-virtual {p0, p1, v0}, Landroid/content/Context;->obtainStyledAttributes(Landroid/util/AttributeSet;[I)Landroid/content/res/TypedArray;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    :try_start_0
    invoke-static {}, Ltps;->a()Ltpr;

    .line 8
    .line 9
    .line 10
    move-result-object p1

    .line 11
    const/4 v0, 0x2

    .line 12
    invoke-virtual {p0, v0}, Landroid/content/res/TypedArray;->getString(I)Ljava/lang/String;

    .line 13
    .line 14
    .line 15
    move-result-object v1

    .line 16
    const/4 v2, 0x3

    .line 17
    const/4 v3, 0x4

    .line 18
    const/4 v4, 0x1

    .line 19
    if-eqz v1, :cond_2

    .line 20
    .line 21
    sget-object v5, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 22
    .line 23
    invoke-virtual {v1, v5}, Ljava/lang/String;->toUpperCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 24
    .line 25
    .line 26
    move-result-object v1

    .line 27
    invoke-virtual {v1}, Ljava/lang/String;->hashCode()I

    .line 28
    .line 29
    .line 30
    move-result v5
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 31
    const/16 v6, 0xa9b

    .line 32
    .line 33
    if-eq v5, v6, :cond_1

    .line 34
    .line 35
    const v0, 0x239807

    .line 36
    .line 37
    .line 38
    if-eq v5, v0, :cond_0

    .line 39
    .line 40
    const v0, 0x4a5c9fc

    .line 41
    .line 42
    .line 43
    if-ne v5, v0, :cond_2

    .line 44
    .line 45
    const-string v0, "RIGHT"

    .line 46
    .line 47
    invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 48
    .line 49
    .line 50
    move-result v0

    .line 51
    if-eqz v0, :cond_2

    .line 52
    .line 53
    move v0, v3

    .line 54
    goto :goto_0

    .line 55
    :cond_0
    const-string v0, "LEFT"

    .line 56
    .line 57
    invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 58
    .line 59
    .line 60
    move-result v0

    .line 61
    if-eqz v0, :cond_2

    .line 62
    .line 63
    move v0, v2

    .line 64
    goto :goto_0

    .line 65
    :cond_1
    const-string v5, "UP"

    .line 66
    .line 67
    invoke-virtual {v1, v5}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 68
    .line 69
    .line 70
    move-result v1

    .line 71
    if-nez v1, :cond_3

    .line 72
    .line 73
    :cond_2
    move v0, v4

    .line 74
    :cond_3
    :goto_0
    :try_start_1
    invoke-virtual {p1, v0}, Ltpr;->j(I)V

    .line 75
    .line 76
    .line 77
    const/4 v0, 0x0

    .line 78
    invoke-virtual {p0, v3, v0}, Landroid/content/res/TypedArray;->getDimensionPixelSize(II)I

    .line 79
    .line 80
    .line 81
    move-result v1

    .line 82
    invoke-virtual {p1, v1}, Ltpr;->k(I)V

    .line 83
    .line 84
    .line 85
    invoke-virtual {p0, v0, v0}, Landroid/content/res/TypedArray;->getDimensionPixelSize(II)I

    .line 86
    .line 87
    .line 88
    move-result v1

    .line 89
    invoke-virtual {p1, v1}, Ltpr;->b(I)V

    .line 90
    .line 91
    .line 92
    invoke-virtual {p0, v2, v0}, Landroid/content/res/TypedArray;->getDimensionPixelSize(II)I

    .line 93
    .line 94
    .line 95
    move-result v1

    .line 96
    invoke-virtual {p1, v1}, Ltpr;->d(I)V

    .line 97
    .line 98
    .line 99
    invoke-virtual {p0, v4, v0}, Landroid/content/res/TypedArray;->getDimensionPixelSize(II)I

    .line 100
    .line 101
    .line 102
    move-result v1

    .line 103
    invoke-virtual {p1, v1}, Ltpr;->c(I)V

    .line 104
    .line 105
    .line 106
    const/4 v1, 0x6

    .line 107
    invoke-virtual {p0, v1, v0}, Landroid/content/res/TypedArray;->getDimensionPixelSize(II)I

    .line 108
    .line 109
    .line 110
    move-result v2

    .line 111
    invoke-virtual {p1, v2}, Ltpr;->g(I)V

    .line 112
    .line 113
    .line 114
    invoke-virtual {p0, v1, v0}, Landroid/content/res/TypedArray;->getDimensionPixelSize(II)I

    .line 115
    .line 116
    .line 117
    move-result v1

    .line 118
    invoke-virtual {p1, v1}, Ltpr;->f(I)V

    .line 119
    .line 120
    .line 121
    const/4 v1, 0x5

    .line 122
    invoke-virtual {p0, v1, v0}, Landroid/content/res/TypedArray;->getColor(II)I

    .line 123
    .line 124
    .line 125
    move-result v1

    .line 126
    invoke-virtual {p1, v1}, Ltpr;->e(I)V

    .line 127
    .line 128
    .line 129
    sget v1, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 130
    .line 131
    const/16 v2, 0x1c

    .line 132
    .line 133
    if-gt v1, v2, :cond_4

    .line 134
    .line 135
    const/4 v1, 0x7

    .line 136
    invoke-virtual {p0, v1, v0}, Landroid/content/res/TypedArray;->getColor(II)I

    .line 137
    .line 138
    .line 139
    move-result v0

    .line 140
    invoke-virtual {p1, v0}, Ltpr;->h(I)V

    .line 141
    .line 142
    .line 143
    invoke-virtual {p1, v4}, Ltpr;->i(I)V

    .line 144
    .line 145
    .line 146
    :cond_4
    invoke-virtual {p1}, Ltpr;->a()Ltps;

    .line 147
    .line 148
    .line 149
    move-result-object p1
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 150
    invoke-virtual {p0}, Landroid/content/res/TypedArray;->recycle()V

    .line 151
    .line 152
    .line 153
    return-object p1

    .line 154
    :catchall_0
    move-exception p1

    .line 155
    invoke-virtual {p0}, Landroid/content/res/TypedArray;->recycle()V

    .line 156
    .line 157
    .line 158
    throw p1
.end method

.method public static i(Ltpt;I)Ltpt;
    .locals 2

    .line 1
    iget-object v0, p0, Ltpt;->a:Ltps;

    .line 2
    .line 3
    iget v1, v0, Ltps;->j:I

    .line 4
    .line 5
    if-eq v1, p1, :cond_0

    .line 6
    .line 7
    new-instance v1, Ltpt;

    .line 8
    .line 9
    invoke-virtual {v0}, Ltps;->b()Ltpr;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    invoke-virtual {v0, p1}, Ltpr;->j(I)V

    .line 14
    .line 15
    .line 16
    invoke-virtual {v0}, Ltpr;->a()Ltps;

    .line 17
    .line 18
    .line 19
    move-result-object p1

    .line 20
    invoke-direct {v1, p1}, Ltpt;-><init>(Ltps;)V

    .line 21
    .line 22
    .line 23
    invoke-virtual {p0}, Ltpt;->a()F

    .line 24
    .line 25
    .line 26
    move-result p1

    .line 27
    invoke-virtual {v1, p1}, Ltpt;->e(F)V

    .line 28
    .line 29
    .line 30
    iget-boolean p0, p0, Ltpt;->h:Z

    .line 31
    .line 32
    invoke-virtual {v1, p0}, Ltpt;->g(Z)V

    .line 33
    .line 34
    .line 35
    move-object p0, v1

    .line 36
    :cond_0
    return-object p0
.end method


# virtual methods
.method public final a()F
    .locals 4

    .line 1
    iget v0, p0, Ltpt;->b:F

    .line 2
    .line 3
    invoke-static {v0}, Ljava/lang/Float;->isNaN(F)Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-nez v0, :cond_0

    .line 8
    .line 9
    iget p0, p0, Ltpt;->b:F

    .line 10
    .line 11
    goto :goto_1

    .line 12
    :cond_0
    iget v0, p0, Ltpt;->c:F

    .line 13
    .line 14
    invoke-static {v0}, Ljava/lang/Float;->isNaN(F)Z

    .line 15
    .line 16
    .line 17
    move-result v0

    .line 18
    if-eqz v0, :cond_4

    .line 19
    .line 20
    invoke-virtual {p0}, Ltpt;->getBounds()Landroid/graphics/Rect;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    iget-object p0, p0, Ltpt;->a:Ltps;

    .line 25
    .line 26
    iget p0, p0, Ltps;->j:I

    .line 27
    .line 28
    add-int/lit8 v1, p0, -0x1

    .line 29
    .line 30
    const/4 v2, 0x0

    .line 31
    if-eqz p0, :cond_3

    .line 32
    .line 33
    const/high16 p0, 0x3f000000    # 0.5f

    .line 34
    .line 35
    if-eqz v1, :cond_2

    .line 36
    .line 37
    const/4 v3, 0x1

    .line 38
    if-eq v1, v3, :cond_2

    .line 39
    .line 40
    const/4 v3, 0x2

    .line 41
    if-eq v1, v3, :cond_1

    .line 42
    .line 43
    const/4 v3, 0x3

    .line 44
    if-eq v1, v3, :cond_1

    .line 45
    .line 46
    new-instance p0, Ljava/lang/RuntimeException;

    .line 47
    .line 48
    invoke-direct {p0, v2, v2}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 49
    .line 50
    .line 51
    throw p0

    .line 52
    :cond_1
    invoke-virtual {v0}, Landroid/graphics/Rect;->height()I

    .line 53
    .line 54
    .line 55
    move-result v0

    .line 56
    goto :goto_0

    .line 57
    :cond_2
    invoke-virtual {v0}, Landroid/graphics/Rect;->width()I

    .line 58
    .line 59
    .line 60
    move-result v0

    .line 61
    :goto_0
    int-to-float v0, v0

    .line 62
    mul-float/2addr p0, v0

    .line 63
    goto :goto_1

    .line 64
    :cond_3
    throw v2

    .line 65
    :cond_4
    invoke-virtual {p0}, Ltpt;->getBounds()Landroid/graphics/Rect;

    .line 66
    .line 67
    .line 68
    move-result-object v0

    .line 69
    invoke-virtual {v0}, Landroid/graphics/Rect;->width()I

    .line 70
    .line 71
    .line 72
    move-result v0

    .line 73
    int-to-float v0, v0

    .line 74
    iget p0, p0, Ltpt;->c:F

    .line 75
    .line 76
    sub-float p0, v0, p0

    .line 77
    .line 78
    :goto_1
    return p0
.end method

.method public final b()I
    .locals 1

    .line 1
    iget-object p0, p0, Ltpt;->a:Ltps;

    .line 2
    .line 3
    iget v0, p0, Ltps;->b:I

    .line 4
    .line 5
    iget p0, p0, Ltps;->f:I

    .line 6
    .line 7
    sub-int/2addr v0, p0

    .line 8
    return v0
.end method

.method public final c()Landroid/graphics/Path;
    .locals 15

    .line 1
    iget-object v0, p0, Ltpt;->g:Landroid/graphics/Path;

    .line 2
    .line 3
    invoke-virtual {v0}, Landroid/graphics/Path;->isEmpty()Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    if-eqz v1, :cond_a

    .line 8
    .line 9
    iget-boolean v1, p0, Ltpt;->h:Z

    .line 10
    .line 11
    if-nez v1, :cond_0

    .line 12
    .line 13
    iget-object v1, p0, Ltpt;->d:Landroid/graphics/Path;

    .line 14
    .line 15
    invoke-virtual {v0, v1}, Landroid/graphics/Path;->set(Landroid/graphics/Path;)V

    .line 16
    .line 17
    .line 18
    :cond_0
    iget-object v1, p0, Ltpt;->a:Ltps;

    .line 19
    .line 20
    iget v2, v1, Ltps;->a:I

    .line 21
    .line 22
    int-to-float v2, v2

    .line 23
    iget v3, v1, Ltps;->b:I

    .line 24
    .line 25
    int-to-float v4, v3

    .line 26
    new-instance v5, Landroid/graphics/Matrix;

    .line 27
    .line 28
    invoke-direct {v5}, Landroid/graphics/Matrix;-><init>()V

    .line 29
    .line 30
    .line 31
    iget v6, v1, Ltps;->j:I

    .line 32
    .line 33
    add-int/lit8 v7, v6, -0x1

    .line 34
    .line 35
    if-eqz v6, :cond_b

    .line 36
    .line 37
    const/4 v6, 0x3

    .line 38
    const/4 v8, 0x2

    .line 39
    const/4 v9, 0x1

    .line 40
    const/high16 v10, 0x40000000    # 2.0f

    .line 41
    .line 42
    if-eq v7, v9, :cond_2

    .line 43
    .line 44
    if-eq v7, v8, :cond_1

    .line 45
    .line 46
    if-ne v7, v6, :cond_3

    .line 47
    .line 48
    const/high16 v4, 0x43870000    # 270.0f

    .line 49
    .line 50
    div-float v11, v2, v10

    .line 51
    .line 52
    invoke-virtual {v5, v4, v11, v11}, Landroid/graphics/Matrix;->setRotate(FFF)V

    .line 53
    .line 54
    .line 55
    goto :goto_0

    .line 56
    :cond_1
    const/high16 v11, 0x42b40000    # 90.0f

    .line 57
    .line 58
    div-float/2addr v4, v10

    .line 59
    invoke-virtual {v5, v11, v4, v4}, Landroid/graphics/Matrix;->setRotate(FFF)V

    .line 60
    .line 61
    .line 62
    goto :goto_0

    .line 63
    :cond_2
    div-float v11, v2, v10

    .line 64
    .line 65
    div-float/2addr v4, v10

    .line 66
    const/high16 v12, 0x43340000    # 180.0f

    .line 67
    .line 68
    invoke-virtual {v5, v12, v11, v4}, Landroid/graphics/Matrix;->setRotate(FFF)V

    .line 69
    .line 70
    .line 71
    :cond_3
    :goto_0
    invoke-virtual {v0, v5}, Landroid/graphics/Path;->transform(Landroid/graphics/Matrix;)V

    .line 72
    .line 73
    .line 74
    invoke-virtual {p0}, Ltpt;->getBounds()Landroid/graphics/Rect;

    .line 75
    .line 76
    .line 77
    move-result-object v4

    .line 78
    const/4 v5, 0x0

    .line 79
    if-eqz v7, :cond_5

    .line 80
    .line 81
    if-eq v7, v9, :cond_5

    .line 82
    .line 83
    if-eq v7, v8, :cond_4

    .line 84
    .line 85
    if-eq v7, v6, :cond_4

    .line 86
    .line 87
    move v4, v5

    .line 88
    move v11, v4

    .line 89
    goto :goto_1

    .line 90
    :cond_4
    invoke-virtual {v4}, Landroid/graphics/Rect;->height()I

    .line 91
    .line 92
    .line 93
    move-result v11

    .line 94
    invoke-virtual {v4}, Landroid/graphics/Rect;->width()I

    .line 95
    .line 96
    .line 97
    move-result v4

    .line 98
    invoke-virtual {p0}, Ltpt;->b()I

    .line 99
    .line 100
    .line 101
    move-result v12

    .line 102
    sub-int/2addr v4, v12

    .line 103
    goto :goto_1

    .line 104
    :cond_5
    invoke-virtual {v4}, Landroid/graphics/Rect;->height()I

    .line 105
    .line 106
    .line 107
    move-result v11

    .line 108
    invoke-virtual {p0}, Ltpt;->b()I

    .line 109
    .line 110
    .line 111
    move-result v12

    .line 112
    sub-int/2addr v11, v12

    .line 113
    invoke-virtual {v4}, Landroid/graphics/Rect;->width()I

    .line 114
    .line 115
    .line 116
    move-result v4

    .line 117
    :goto_1
    invoke-virtual {p0}, Ltpt;->a()F

    .line 118
    .line 119
    .line 120
    move-result p0

    .line 121
    div-float/2addr v2, v10

    .line 122
    sub-float/2addr p0, v2

    .line 123
    new-instance v2, Landroid/graphics/Path;

    .line 124
    .line 125
    invoke-direct {v2}, Landroid/graphics/Path;-><init>()V

    .line 126
    .line 127
    .line 128
    iget v10, v1, Ltps;->d:I

    .line 129
    .line 130
    int-to-float v10, v10

    .line 131
    iget v12, v1, Ltps;->e:I

    .line 132
    .line 133
    int-to-float v12, v12

    .line 134
    const/16 v13, 0x8

    .line 135
    .line 136
    new-array v13, v13, [F

    .line 137
    .line 138
    aput v10, v13, v5

    .line 139
    .line 140
    aput v10, v13, v9

    .line 141
    .line 142
    aput v10, v13, v8

    .line 143
    .line 144
    aput v10, v13, v6

    .line 145
    .line 146
    const/4 v5, 0x4

    .line 147
    aput v12, v13, v5

    .line 148
    .line 149
    const/4 v5, 0x5

    .line 150
    aput v12, v13, v5

    .line 151
    .line 152
    const/4 v5, 0x6

    .line 153
    aput v12, v13, v5

    .line 154
    .line 155
    const/4 v5, 0x7

    .line 156
    aput v12, v13, v5

    .line 157
    .line 158
    new-instance v5, Landroid/graphics/RectF;

    .line 159
    .line 160
    int-to-float v10, v4

    .line 161
    int-to-float v12, v11

    .line 162
    const/4 v14, 0x0

    .line 163
    invoke-direct {v5, v14, v14, v10, v12}, Landroid/graphics/RectF;-><init>(FFFF)V

    .line 164
    .line 165
    .line 166
    sget-object v10, Landroid/graphics/Path$Direction;->CW:Landroid/graphics/Path$Direction;

    .line 167
    .line 168
    invoke-virtual {v2, v5, v13, v10}, Landroid/graphics/Path;->addRoundRect(Landroid/graphics/RectF;[FLandroid/graphics/Path$Direction;)V

    .line 169
    .line 170
    .line 171
    const/high16 v5, 0x3f000000    # 0.5f

    .line 172
    .line 173
    if-eqz v7, :cond_8

    .line 174
    .line 175
    if-eq v7, v9, :cond_7

    .line 176
    .line 177
    if-eq v7, v8, :cond_6

    .line 178
    .line 179
    if-ne v7, v6, :cond_9

    .line 180
    .line 181
    iget v1, v1, Ltps;->f:I

    .line 182
    .line 183
    sub-int/2addr v4, v1

    .line 184
    int-to-float v1, v4

    .line 185
    add-float/2addr v1, v5

    .line 186
    invoke-virtual {v0, v1, p0}, Landroid/graphics/Path;->offset(FF)V

    .line 187
    .line 188
    .line 189
    goto :goto_2

    .line 190
    :cond_6
    invoke-virtual {v0, v14, p0}, Landroid/graphics/Path;->offset(FF)V

    .line 191
    .line 192
    .line 193
    iget p0, v1, Ltps;->f:I

    .line 194
    .line 195
    sub-int/2addr v3, p0

    .line 196
    int-to-float p0, v3

    .line 197
    add-float/2addr p0, v5

    .line 198
    invoke-virtual {v2, p0, v14}, Landroid/graphics/Path;->offset(FF)V

    .line 199
    .line 200
    .line 201
    goto :goto_2

    .line 202
    :cond_7
    invoke-virtual {v0, p0, v14}, Landroid/graphics/Path;->offset(FF)V

    .line 203
    .line 204
    .line 205
    iget p0, v1, Ltps;->f:I

    .line 206
    .line 207
    sub-int/2addr v3, p0

    .line 208
    int-to-float p0, v3

    .line 209
    add-float/2addr p0, v5

    .line 210
    invoke-virtual {v2, v14, p0}, Landroid/graphics/Path;->offset(FF)V

    .line 211
    .line 212
    .line 213
    goto :goto_2

    .line 214
    :cond_8
    iget v1, v1, Ltps;->f:I

    .line 215
    .line 216
    sub-int/2addr v11, v1

    .line 217
    int-to-float v1, v11

    .line 218
    add-float/2addr v1, v5

    .line 219
    invoke-virtual {v0, p0, v1}, Landroid/graphics/Path;->offset(FF)V

    .line 220
    .line 221
    .line 222
    :cond_9
    :goto_2
    sget-object p0, Landroid/graphics/Path$Op;->UNION:Landroid/graphics/Path$Op;

    .line 223
    .line 224
    invoke-virtual {v0, v2, p0}, Landroid/graphics/Path;->op(Landroid/graphics/Path;Landroid/graphics/Path$Op;)Z

    .line 225
    .line 226
    .line 227
    :cond_a
    return-object v0

    .line 228
    :cond_b
    const/4 p0, 0x0

    .line 229
    throw p0
.end method

.method public final draw(Landroid/graphics/Canvas;)V
    .locals 2

    .line 1
    invoke-virtual {p0}, Ltpt;->c()Landroid/graphics/Path;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    iget-object v1, p0, Ltpt;->e:Landroid/graphics/Paint;

    .line 6
    .line 7
    invoke-virtual {p1, v0, v1}, Landroid/graphics/Canvas;->drawPath(Landroid/graphics/Path;Landroid/graphics/Paint;)V

    .line 8
    .line 9
    .line 10
    iget-object p0, p0, Ltpt;->f:Landroid/graphics/Paint;

    .line 11
    .line 12
    if-eqz p0, :cond_0

    .line 13
    .line 14
    invoke-virtual {p1, v0, p0}, Landroid/graphics/Canvas;->drawPath(Landroid/graphics/Path;Landroid/graphics/Paint;)V

    .line 15
    .line 16
    .line 17
    :cond_0
    return-void
.end method

.method public final e(F)V
    .locals 1

    .line 1
    iget v0, p0, Ltpt;->b:F

    .line 2
    .line 3
    cmpl-float v0, v0, p1

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    iput p1, p0, Ltpt;->b:F

    .line 8
    .line 9
    iget-object p1, p0, Ltpt;->g:Landroid/graphics/Path;

    .line 10
    .line 11
    invoke-virtual {p1}, Landroid/graphics/Path;->reset()V

    .line 12
    .line 13
    .line 14
    invoke-virtual {p0}, Ltpt;->invalidateSelf()V

    .line 15
    .line 16
    .line 17
    :cond_0
    return-void
.end method

.method public final f(F)V
    .locals 1

    .line 1
    iget v0, p0, Ltpt;->c:F

    .line 2
    .line 3
    cmpl-float v0, v0, p1

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    iput p1, p0, Ltpt;->c:F

    .line 8
    .line 9
    iget-object p1, p0, Ltpt;->g:Landroid/graphics/Path;

    .line 10
    .line 11
    invoke-virtual {p1}, Landroid/graphics/Path;->reset()V

    .line 12
    .line 13
    .line 14
    invoke-virtual {p0}, Ltpt;->invalidateSelf()V

    .line 15
    .line 16
    .line 17
    :cond_0
    return-void
.end method

.method public final g(Z)V
    .locals 1

    .line 1
    iget-boolean v0, p0, Ltpt;->h:Z

    .line 2
    .line 3
    if-eq v0, p1, :cond_0

    .line 4
    .line 5
    iput-boolean p1, p0, Ltpt;->h:Z

    .line 6
    .line 7
    iget-object p1, p0, Ltpt;->g:Landroid/graphics/Path;

    .line 8
    .line 9
    invoke-virtual {p1}, Landroid/graphics/Path;->reset()V

    .line 10
    .line 11
    .line 12
    invoke-virtual {p0}, Ltpt;->invalidateSelf()V

    .line 13
    .line 14
    .line 15
    :cond_0
    return-void
.end method

.method public final getOpacity()I
    .locals 0

    .line 1
    const/4 p0, -0x3

    .line 2
    return p0
.end method

.method public final getOutline(Landroid/graphics/Outline;)V
    .locals 2

    .line 1
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 2
    .line 3
    const/16 v1, 0x1e

    .line 4
    .line 5
    if-lt v0, v1, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0}, Ltpt;->c()Landroid/graphics/Path;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    invoke-static {p1, p0}, Lqy$$ExternalSyntheticApiModelOutline0;->m(Landroid/graphics/Outline;Landroid/graphics/Path;)V

    .line 12
    .line 13
    .line 14
    goto :goto_0

    .line 15
    :cond_0
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 16
    .line 17
    const/16 v1, 0x1d

    .line 18
    .line 19
    if-ne v0, v1, :cond_1

    .line 20
    .line 21
    invoke-virtual {p0}, Ltpt;->c()Landroid/graphics/Path;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    invoke-virtual {p1, p0}, Landroid/graphics/Outline;->setConvexPath(Landroid/graphics/Path;)V

    .line 26
    .line 27
    .line 28
    goto :goto_0

    .line 29
    :cond_1
    invoke-super {p0, p1}, Landroid/graphics/drawable/Drawable;->getOutline(Landroid/graphics/Outline;)V

    .line 30
    .line 31
    .line 32
    :goto_0
    return-void
.end method

.method public final getPadding(Landroid/graphics/Rect;)Z
    .locals 3

    .line 1
    invoke-super {p0, p1}, Landroid/graphics/drawable/Drawable;->getPadding(Landroid/graphics/Rect;)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    invoke-virtual {p0}, Ltpt;->b()I

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    if-eqz v1, :cond_4

    .line 10
    .line 11
    iget-object p0, p0, Ltpt;->a:Ltps;

    .line 12
    .line 13
    iget p0, p0, Ltps;->j:I

    .line 14
    .line 15
    add-int/lit8 v0, p0, -0x1

    .line 16
    .line 17
    if-eqz p0, :cond_5

    .line 18
    .line 19
    const/4 p0, 0x1

    .line 20
    if-eqz v0, :cond_2

    .line 21
    .line 22
    if-eq v0, p0, :cond_1

    .line 23
    .line 24
    const/4 v2, 0x2

    .line 25
    if-eq v0, v2, :cond_0

    .line 26
    .line 27
    const/4 v2, 0x3

    .line 28
    if-ne v0, v2, :cond_3

    .line 29
    .line 30
    iget v0, p1, Landroid/graphics/Rect;->right:I

    .line 31
    .line 32
    add-int/2addr v0, v1

    .line 33
    iput v0, p1, Landroid/graphics/Rect;->right:I

    .line 34
    .line 35
    goto :goto_0

    .line 36
    :cond_0
    iget v0, p1, Landroid/graphics/Rect;->left:I

    .line 37
    .line 38
    add-int/2addr v0, v1

    .line 39
    iput v0, p1, Landroid/graphics/Rect;->left:I

    .line 40
    .line 41
    goto :goto_0

    .line 42
    :cond_1
    iget v0, p1, Landroid/graphics/Rect;->top:I

    .line 43
    .line 44
    add-int/2addr v0, v1

    .line 45
    iput v0, p1, Landroid/graphics/Rect;->top:I

    .line 46
    .line 47
    goto :goto_0

    .line 48
    :cond_2
    iget v0, p1, Landroid/graphics/Rect;->bottom:I

    .line 49
    .line 50
    add-int/2addr v0, v1

    .line 51
    iput v0, p1, Landroid/graphics/Rect;->bottom:I

    .line 52
    .line 53
    :cond_3
    :goto_0
    move v0, p0

    .line 54
    :cond_4
    return v0

    .line 55
    :cond_5
    const/4 p0, 0x0

    .line 56
    throw p0
.end method

.method public final h()I
    .locals 0

    .line 1
    iget-object p0, p0, Ltpt;->a:Ltps;

    .line 2
    .line 3
    iget p0, p0, Ltps;->j:I

    .line 4
    .line 5
    return p0
.end method

.method protected final onBoundsChange(Landroid/graphics/Rect;)V
    .locals 1

    .line 1
    iget-object v0, p0, Ltpt;->g:Landroid/graphics/Path;

    .line 2
    .line 3
    invoke-virtual {v0}, Landroid/graphics/Path;->reset()V

    .line 4
    .line 5
    .line 6
    invoke-super {p0, p1}, Landroid/graphics/drawable/Drawable;->onBoundsChange(Landroid/graphics/Rect;)V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public final setAlpha(I)V
    .locals 0

    .line 1
    iget-object p0, p0, Ltpt;->e:Landroid/graphics/Paint;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Landroid/graphics/Paint;->setAlpha(I)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final setColorFilter(Landroid/graphics/ColorFilter;)V
    .locals 0

    .line 1
    iget-object p0, p0, Ltpt;->e:Landroid/graphics/Paint;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Landroid/graphics/Paint;->setColorFilter(Landroid/graphics/ColorFilter;)Landroid/graphics/ColorFilter;

    .line 4
    .line 5
    .line 6
    return-void
.end method
