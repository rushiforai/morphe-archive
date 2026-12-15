.class public final Lpzl;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Ljava/util/Comparator;

.field private static final d:Ljava/util/Comparator;

.field private static final e:Ljava/util/Comparator;


# instance fields
.field public final b:Lpzh;

.field public c:F

.field private final f:Landroid/graphics/Point;

.field private g:F

.field private h:F

.field private i:F

.field private j:Landroid/graphics/Rect;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Lix;

    .line 2
    .line 3
    const/16 v1, 0x9

    .line 4
    .line 5
    invoke-direct {v0, v1}, Lix;-><init>(I)V

    .line 6
    .line 7
    .line 8
    sput-object v0, Lpzl;->d:Ljava/util/Comparator;

    .line 9
    .line 10
    new-instance v0, Lix;

    .line 11
    .line 12
    const/16 v1, 0xa

    .line 13
    .line 14
    invoke-direct {v0, v1}, Lix;-><init>(I)V

    .line 15
    .line 16
    .line 17
    sput-object v0, Lpzl;->e:Ljava/util/Comparator;

    .line 18
    .line 19
    new-instance v0, Lix;

    .line 20
    .line 21
    const/16 v1, 0xb

    .line 22
    .line 23
    invoke-direct {v0, v1}, Lix;-><init>(I)V

    .line 24
    .line 25
    .line 26
    sput-object v0, Lpzl;->a:Ljava/util/Comparator;

    .line 27
    .line 28
    return-void
.end method

.method public constructor <init>(Lpzh;Landroid/graphics/Point;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/high16 v0, -0x40800000    # -1.0f

    .line 5
    .line 6
    iput v0, p0, Lpzl;->g:F

    .line 7
    .line 8
    iput v0, p0, Lpzl;->h:F

    .line 9
    .line 10
    iput v0, p0, Lpzl;->i:F

    .line 11
    .line 12
    iput v0, p0, Lpzl;->c:F

    .line 13
    .line 14
    iput-object p1, p0, Lpzl;->b:Lpzh;

    .line 15
    .line 16
    iput-object p2, p0, Lpzl;->f:Landroid/graphics/Point;

    .line 17
    .line 18
    return-void
.end method

.method static d(Lpzh;II)Landroid/graphics/Point;
    .locals 2

    .line 1
    iget v0, p0, Lpzh;->e:F

    .line 2
    .line 3
    neg-float v0, v0

    .line 4
    iget-object p0, p0, Lpzh;->d:Landroid/graphics/Rect;

    .line 5
    .line 6
    invoke-virtual {p0}, Landroid/graphics/Rect;->exactCenterX()F

    .line 7
    .line 8
    .line 9
    move-result v1

    .line 10
    invoke-virtual {p0}, Landroid/graphics/Rect;->exactCenterY()F

    .line 11
    .line 12
    .line 13
    move-result p0

    .line 14
    invoke-static {v0, v1, p0, p1, p2}, Lpzl;->l(FFFII)Landroid/graphics/Point;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    return-object p0
.end method

.method public static f(Landroid/util/SparseArray;II)Lpzl;
    .locals 9

    .line 1
    invoke-virtual {p0}, Landroid/util/SparseArray;->size()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x0

    .line 6
    if-eqz v0, :cond_3

    .line 7
    .line 8
    new-instance v0, Ljava/util/ArrayList;

    .line 9
    .line 10
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 11
    .line 12
    .line 13
    const/4 v2, 0x0

    .line 14
    move v3, v2

    .line 15
    :goto_0
    invoke-virtual {p0}, Landroid/util/SparseArray;->size()I

    .line 16
    .line 17
    .line 18
    move-result v4

    .line 19
    if-ge v3, v4, :cond_2

    .line 20
    .line 21
    invoke-virtual {p0, v3}, Landroid/util/SparseArray;->valueAt(I)Ljava/lang/Object;

    .line 22
    .line 23
    .line 24
    move-result-object v4

    .line 25
    check-cast v4, Lpzh;

    .line 26
    .line 27
    invoke-static {v4, p1, p2}, Lpzl;->d(Lpzh;II)Landroid/graphics/Point;

    .line 28
    .line 29
    .line 30
    move-result-object v5

    .line 31
    new-instance v6, Landroid/graphics/Rect;

    .line 32
    .line 33
    invoke-direct {v6}, Landroid/graphics/Rect;-><init>()V

    .line 34
    .line 35
    .line 36
    invoke-static {v4, v6}, Lpzl;->g(Lpzh;Landroid/graphics/Rect;)V

    .line 37
    .line 38
    .line 39
    iget v7, v5, Landroid/graphics/Point;->x:I

    .line 40
    .line 41
    iget v8, v5, Landroid/graphics/Point;->y:I

    .line 42
    .line 43
    invoke-virtual {v6, v7, v8}, Landroid/graphics/Rect;->contains(II)Z

    .line 44
    .line 45
    .line 46
    move-result v6

    .line 47
    if-eqz v6, :cond_0

    .line 48
    .line 49
    new-instance v6, Lpzl;

    .line 50
    .line 51
    invoke-direct {v6, v4, v5}, Lpzl;-><init>(Lpzh;Landroid/graphics/Point;)V

    .line 52
    .line 53
    .line 54
    goto :goto_1

    .line 55
    :cond_0
    move-object v6, v1

    .line 56
    :goto_1
    if-eqz v6, :cond_1

    .line 57
    .line 58
    invoke-virtual {v0, v6}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 59
    .line 60
    .line 61
    :cond_1
    add-int/lit8 v3, v3, 0x1

    .line 62
    .line 63
    goto :goto_0

    .line 64
    :cond_2
    invoke-virtual {v0}, Ljava/util/ArrayList;->isEmpty()Z

    .line 65
    .line 66
    .line 67
    move-result p0

    .line 68
    if-nez p0, :cond_3

    .line 69
    .line 70
    invoke-static {v0}, Lpzl;->h(Ljava/util/ArrayList;)V

    .line 71
    .line 72
    .line 73
    invoke-virtual {v0, v2}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 74
    .line 75
    .line 76
    move-result-object p0

    .line 77
    move-object v1, p0

    .line 78
    check-cast v1, Lpzl;

    .line 79
    .line 80
    :cond_3
    return-object v1
.end method

.method public static g(Lpzh;Landroid/graphics/Rect;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lpzh;->d:Landroid/graphics/Rect;

    .line 2
    .line 3
    invoke-virtual {p1, p0}, Landroid/graphics/Rect;->set(Landroid/graphics/Rect;)V

    .line 4
    .line 5
    .line 6
    const/16 p0, -0xf

    .line 7
    .line 8
    invoke-virtual {p1, p0, p0}, Landroid/graphics/Rect;->inset(II)V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public static h(Ljava/util/ArrayList;)V
    .locals 6

    .line 1
    invoke-virtual {p0}, Ljava/util/ArrayList;->isEmpty()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_4

    .line 6
    .line 7
    sget-object v0, Lpzl;->d:Ljava/util/Comparator;

    .line 8
    .line 9
    invoke-static {p0, v0}, Ljava/util/Collections;->sort(Ljava/util/List;Ljava/util/Comparator;)V

    .line 10
    .line 11
    .line 12
    invoke-virtual {p0}, Ljava/util/ArrayList;->size()I

    .line 13
    .line 14
    .line 15
    move-result v0

    .line 16
    add-int/lit8 v0, v0, -0x1

    .line 17
    .line 18
    :goto_0
    if-ltz v0, :cond_3

    .line 19
    .line 20
    invoke-virtual {p0, v0}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    move-result-object v1

    .line 24
    check-cast v1, Lpzl;

    .line 25
    .line 26
    iget v2, v1, Lpzl;->c:F

    .line 27
    .line 28
    const/high16 v3, -0x40800000    # -1.0f

    .line 29
    .line 30
    cmpl-float v2, v2, v3

    .line 31
    .line 32
    if-nez v2, :cond_0

    .line 33
    .line 34
    const/4 v2, 0x0

    .line 35
    iput v2, v1, Lpzl;->c:F

    .line 36
    .line 37
    :cond_0
    add-int/lit8 v0, v0, -0x1

    .line 38
    .line 39
    move v2, v0

    .line 40
    :goto_1
    if-ltz v2, :cond_2

    .line 41
    .line 42
    invoke-virtual {p0, v2}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 43
    .line 44
    .line 45
    move-result-object v3

    .line 46
    check-cast v3, Lpzl;

    .line 47
    .line 48
    invoke-virtual {v1}, Lpzl;->e()Landroid/graphics/Rect;

    .line 49
    .line 50
    .line 51
    move-result-object v4

    .line 52
    invoke-virtual {v3}, Lpzl;->e()Landroid/graphics/Rect;

    .line 53
    .line 54
    .line 55
    move-result-object v5

    .line 56
    invoke-virtual {v4, v5}, Landroid/graphics/Rect;->contains(Landroid/graphics/Rect;)Z

    .line 57
    .line 58
    .line 59
    move-result v4

    .line 60
    if-eqz v4, :cond_1

    .line 61
    .line 62
    iget v4, v3, Lpzl;->c:F

    .line 63
    .line 64
    iget v5, v1, Lpzl;->c:F

    .line 65
    .line 66
    cmpg-float v4, v4, v5

    .line 67
    .line 68
    if-gtz v4, :cond_1

    .line 69
    .line 70
    const/high16 v4, 0x3f800000    # 1.0f

    .line 71
    .line 72
    add-float/2addr v5, v4

    .line 73
    iput v5, v3, Lpzl;->c:F

    .line 74
    .line 75
    :cond_1
    add-int/lit8 v2, v2, -0x1

    .line 76
    .line 77
    goto :goto_1

    .line 78
    :cond_2
    goto :goto_0

    .line 79
    :cond_3
    sget-object v0, Lpzl;->e:Ljava/util/Comparator;

    .line 80
    .line 81
    invoke-static {p0, v0}, Ljava/util/Collections;->sort(Ljava/util/List;Ljava/util/Comparator;)V

    .line 82
    .line 83
    .line 84
    :cond_4
    return-void
.end method

.method public static i(Lpzh;IILandroid/util/SparseArray;)Z
    .locals 16

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget-object v1, v0, Lpzh;->d:Landroid/graphics/Rect;

    .line 4
    .line 5
    invoke-static/range {p0 .. p2}, Lpzl;->d(Lpzh;II)Landroid/graphics/Point;

    .line 6
    .line 7
    .line 8
    move-result-object v2

    .line 9
    invoke-virtual {v1}, Landroid/graphics/Rect;->sort()V

    .line 10
    .line 11
    .line 12
    iget v3, v2, Landroid/graphics/Point;->x:I

    .line 13
    .line 14
    iget v4, v1, Landroid/graphics/Rect;->left:I

    .line 15
    .line 16
    iget v5, v1, Landroid/graphics/Rect;->right:I

    .line 17
    .line 18
    invoke-static {v3, v4, v5}, Lxku;->aA(III)I

    .line 19
    .line 20
    .line 21
    move-result v3

    .line 22
    iget v2, v2, Landroid/graphics/Point;->y:I

    .line 23
    .line 24
    iget v4, v1, Landroid/graphics/Rect;->top:I

    .line 25
    .line 26
    iget v5, v1, Landroid/graphics/Rect;->bottom:I

    .line 27
    .line 28
    invoke-static {v2, v4, v5}, Lxku;->aA(III)I

    .line 29
    .line 30
    .line 31
    move-result v2

    .line 32
    invoke-virtual {v1}, Landroid/graphics/Rect;->exactCenterX()F

    .line 33
    .line 34
    .line 35
    move-result v4

    .line 36
    invoke-virtual {v1}, Landroid/graphics/Rect;->exactCenterY()F

    .line 37
    .line 38
    .line 39
    move-result v1

    .line 40
    iget v5, v0, Lpzh;->e:F

    .line 41
    .line 42
    invoke-static {v5, v4, v1, v3, v2}, Lpzl;->l(FFFII)Landroid/graphics/Point;

    .line 43
    .line 44
    .line 45
    move-result-object v1

    .line 46
    const/4 v2, 0x0

    .line 47
    move v3, v2

    .line 48
    :goto_0
    invoke-virtual/range {p3 .. p3}, Landroid/util/SparseArray;->size()I

    .line 49
    .line 50
    .line 51
    move-result v4

    .line 52
    if-ge v3, v4, :cond_7

    .line 53
    .line 54
    move-object/from16 v4, p3

    .line 55
    .line 56
    invoke-virtual {v4, v3}, Landroid/util/SparseArray;->get(I)Ljava/lang/Object;

    .line 57
    .line 58
    .line 59
    move-result-object v5

    .line 60
    check-cast v5, Lpzh;

    .line 61
    .line 62
    if-eq v0, v5, :cond_6

    .line 63
    .line 64
    iget-object v6, v5, Lpzh;->d:Landroid/graphics/Rect;

    .line 65
    .line 66
    new-instance v7, Landroid/graphics/Rect;

    .line 67
    .line 68
    invoke-direct {v7, v6}, Landroid/graphics/Rect;-><init>(Landroid/graphics/Rect;)V

    .line 69
    .line 70
    .line 71
    const/4 v6, 0x1

    .line 72
    invoke-virtual {v7, v6, v6}, Landroid/graphics/Rect;->inset(II)V

    .line 73
    .line 74
    .line 75
    invoke-virtual {v7}, Landroid/graphics/Rect;->width()I

    .line 76
    .line 77
    .line 78
    move-result v8

    .line 79
    if-lez v8, :cond_6

    .line 80
    .line 81
    invoke-virtual {v7}, Landroid/graphics/Rect;->height()I

    .line 82
    .line 83
    .line 84
    move-result v8

    .line 85
    if-lez v8, :cond_6

    .line 86
    .line 87
    new-instance v8, Landroid/graphics/PointF;

    .line 88
    .line 89
    move/from16 v9, p1

    .line 90
    .line 91
    move/from16 v10, p2

    .line 92
    .line 93
    invoke-static {v5, v9, v10}, Lpzl;->d(Lpzh;II)Landroid/graphics/Point;

    .line 94
    .line 95
    .line 96
    move-result-object v11

    .line 97
    invoke-direct {v8, v11}, Landroid/graphics/PointF;-><init>(Landroid/graphics/Point;)V

    .line 98
    .line 99
    .line 100
    new-instance v11, Landroid/graphics/PointF;

    .line 101
    .line 102
    iget v12, v1, Landroid/graphics/Point;->x:I

    .line 103
    .line 104
    iget v13, v1, Landroid/graphics/Point;->y:I

    .line 105
    .line 106
    invoke-static {v5, v12, v13}, Lpzl;->d(Lpzh;II)Landroid/graphics/Point;

    .line 107
    .line 108
    .line 109
    move-result-object v5

    .line 110
    invoke-direct {v11, v5}, Landroid/graphics/PointF;-><init>(Landroid/graphics/Point;)V

    .line 111
    .line 112
    .line 113
    new-instance v5, Landroid/graphics/PointF;

    .line 114
    .line 115
    iget v12, v7, Landroid/graphics/Rect;->left:I

    .line 116
    .line 117
    int-to-float v12, v12

    .line 118
    iget v13, v7, Landroid/graphics/Rect;->top:I

    .line 119
    .line 120
    int-to-float v13, v13

    .line 121
    invoke-direct {v5, v12, v13}, Landroid/graphics/PointF;-><init>(FF)V

    .line 122
    .line 123
    .line 124
    const/4 v12, 0x4

    .line 125
    new-array v13, v12, [Landroid/graphics/PointF;

    .line 126
    .line 127
    aput-object v5, v13, v2

    .line 128
    .line 129
    new-instance v5, Landroid/graphics/PointF;

    .line 130
    .line 131
    iget v14, v7, Landroid/graphics/Rect;->right:I

    .line 132
    .line 133
    int-to-float v14, v14

    .line 134
    iget v15, v7, Landroid/graphics/Rect;->top:I

    .line 135
    .line 136
    int-to-float v15, v15

    .line 137
    invoke-direct {v5, v14, v15}, Landroid/graphics/PointF;-><init>(FF)V

    .line 138
    .line 139
    .line 140
    aput-object v5, v13, v6

    .line 141
    .line 142
    new-instance v5, Landroid/graphics/PointF;

    .line 143
    .line 144
    iget v14, v7, Landroid/graphics/Rect;->right:I

    .line 145
    .line 146
    int-to-float v14, v14

    .line 147
    iget v15, v7, Landroid/graphics/Rect;->bottom:I

    .line 148
    .line 149
    int-to-float v15, v15

    .line 150
    invoke-direct {v5, v14, v15}, Landroid/graphics/PointF;-><init>(FF)V

    .line 151
    .line 152
    .line 153
    const/4 v14, 0x2

    .line 154
    aput-object v5, v13, v14

    .line 155
    .line 156
    new-instance v5, Landroid/graphics/PointF;

    .line 157
    .line 158
    iget v14, v7, Landroid/graphics/Rect;->left:I

    .line 159
    .line 160
    int-to-float v14, v14

    .line 161
    iget v7, v7, Landroid/graphics/Rect;->bottom:I

    .line 162
    .line 163
    int-to-float v7, v7

    .line 164
    invoke-direct {v5, v14, v7}, Landroid/graphics/PointF;-><init>(FF)V

    .line 165
    .line 166
    .line 167
    const/4 v7, 0x3

    .line 168
    aput-object v5, v13, v7

    .line 169
    .line 170
    move v5, v2

    .line 171
    :goto_1
    if-ge v5, v12, :cond_6

    .line 172
    .line 173
    aget-object v7, v13, v5

    .line 174
    .line 175
    add-int/lit8 v5, v5, 0x1

    .line 176
    .line 177
    rem-int/lit8 v14, v5, 0x4

    .line 178
    .line 179
    aget-object v14, v13, v14

    .line 180
    .line 181
    invoke-static {v7, v14, v8}, Lnrp;->z(Landroid/graphics/PointF;Landroid/graphics/PointF;Landroid/graphics/PointF;)I

    .line 182
    .line 183
    .line 184
    move-result v15

    .line 185
    invoke-static {v7, v14, v11}, Lnrp;->z(Landroid/graphics/PointF;Landroid/graphics/PointF;Landroid/graphics/PointF;)I

    .line 186
    .line 187
    .line 188
    move-result v2

    .line 189
    invoke-static {v8, v11, v7}, Lnrp;->z(Landroid/graphics/PointF;Landroid/graphics/PointF;Landroid/graphics/PointF;)I

    .line 190
    .line 191
    .line 192
    move-result v12

    .line 193
    invoke-static {v8, v11, v14}, Lnrp;->z(Landroid/graphics/PointF;Landroid/graphics/PointF;Landroid/graphics/PointF;)I

    .line 194
    .line 195
    .line 196
    move-result v6

    .line 197
    if-eq v15, v2, :cond_0

    .line 198
    .line 199
    if-eq v12, v6, :cond_0

    .line 200
    .line 201
    const/4 v0, 0x1

    .line 202
    goto :goto_2

    .line 203
    :cond_0
    const/4 v0, 0x1

    .line 204
    if-ne v15, v0, :cond_1

    .line 205
    .line 206
    invoke-static {v7, v8, v14}, Lnrp;->y(Landroid/graphics/PointF;Landroid/graphics/PointF;Landroid/graphics/PointF;)Z

    .line 207
    .line 208
    .line 209
    move-result v15

    .line 210
    if-nez v15, :cond_4

    .line 211
    .line 212
    :cond_1
    if-ne v2, v0, :cond_2

    .line 213
    .line 214
    invoke-static {v7, v11, v14}, Lnrp;->y(Landroid/graphics/PointF;Landroid/graphics/PointF;Landroid/graphics/PointF;)Z

    .line 215
    .line 216
    .line 217
    move-result v2

    .line 218
    if-nez v2, :cond_4

    .line 219
    .line 220
    :cond_2
    if-ne v12, v0, :cond_3

    .line 221
    .line 222
    invoke-static {v8, v7, v11}, Lnrp;->y(Landroid/graphics/PointF;Landroid/graphics/PointF;Landroid/graphics/PointF;)Z

    .line 223
    .line 224
    .line 225
    move-result v2

    .line 226
    if-nez v2, :cond_4

    .line 227
    .line 228
    :cond_3
    if-ne v6, v0, :cond_5

    .line 229
    .line 230
    invoke-static {v8, v14, v11}, Lnrp;->y(Landroid/graphics/PointF;Landroid/graphics/PointF;Landroid/graphics/PointF;)Z

    .line 231
    .line 232
    .line 233
    move-result v2

    .line 234
    if-eqz v2, :cond_5

    .line 235
    .line 236
    :cond_4
    :goto_2
    move v2, v0

    .line 237
    goto :goto_3

    .line 238
    :cond_5
    const/4 v12, 0x4

    .line 239
    goto :goto_1

    .line 240
    :cond_6
    add-int/lit8 v3, v3, 0x1

    .line 241
    .line 242
    move-object/from16 v0, p0

    .line 243
    .line 244
    const/4 v2, 0x0

    .line 245
    goto/16 :goto_0

    .line 246
    .line 247
    :cond_7
    const/4 v2, 0x0

    .line 248
    :goto_3
    return v2
.end method

.method public static j(I)I
    .locals 2

    .line 1
    add-int/lit8 p0, p0, -0x1

    .line 2
    .line 3
    const/4 v0, 0x2

    .line 4
    if-eqz p0, :cond_2

    .line 5
    .line 6
    const/4 v1, 0x1

    .line 7
    if-eq p0, v1, :cond_1

    .line 8
    .line 9
    if-eq p0, v0, :cond_0

    .line 10
    .line 11
    const/4 v0, 0x3

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    const/4 v0, 0x4

    .line 14
    goto :goto_0

    .line 15
    :cond_1
    move v0, v1

    .line 16
    :cond_2
    :goto_0
    return v0
.end method

.method public static k(Landroid/graphics/Point;Landroid/graphics/Rect;I)Z
    .locals 2

    .line 1
    add-int/lit8 p2, p2, -0x1

    .line 2
    .line 3
    const/4 v0, 0x1

    .line 4
    if-eqz p2, :cond_2

    .line 5
    .line 6
    if-eq p2, v0, :cond_1

    .line 7
    .line 8
    const/4 v1, 0x2

    .line 9
    if-eq p2, v1, :cond_0

    .line 10
    .line 11
    iget p2, p0, Landroid/graphics/Point;->x:I

    .line 12
    .line 13
    iget v1, p1, Landroid/graphics/Rect;->left:I

    .line 14
    .line 15
    if-le p2, v1, :cond_3

    .line 16
    .line 17
    iget p2, p0, Landroid/graphics/Point;->x:I

    .line 18
    .line 19
    iget v1, p1, Landroid/graphics/Rect;->right:I

    .line 20
    .line 21
    if-ge p2, v1, :cond_3

    .line 22
    .line 23
    iget p0, p0, Landroid/graphics/Point;->y:I

    .line 24
    .line 25
    invoke-virtual {p1}, Landroid/graphics/Rect;->centerY()I

    .line 26
    .line 27
    .line 28
    move-result p1

    .line 29
    if-lt p0, p1, :cond_3

    .line 30
    .line 31
    goto :goto_0

    .line 32
    :cond_0
    iget p2, p0, Landroid/graphics/Point;->x:I

    .line 33
    .line 34
    iget v1, p1, Landroid/graphics/Rect;->left:I

    .line 35
    .line 36
    if-le p2, v1, :cond_3

    .line 37
    .line 38
    iget p2, p0, Landroid/graphics/Point;->x:I

    .line 39
    .line 40
    iget v1, p1, Landroid/graphics/Rect;->right:I

    .line 41
    .line 42
    if-ge p2, v1, :cond_3

    .line 43
    .line 44
    iget p0, p0, Landroid/graphics/Point;->y:I

    .line 45
    .line 46
    invoke-virtual {p1}, Landroid/graphics/Rect;->centerY()I

    .line 47
    .line 48
    .line 49
    move-result p1

    .line 50
    if-gt p0, p1, :cond_3

    .line 51
    .line 52
    goto :goto_0

    .line 53
    :cond_1
    iget p2, p0, Landroid/graphics/Point;->y:I

    .line 54
    .line 55
    iget v1, p1, Landroid/graphics/Rect;->top:I

    .line 56
    .line 57
    if-le p2, v1, :cond_3

    .line 58
    .line 59
    iget p2, p0, Landroid/graphics/Point;->y:I

    .line 60
    .line 61
    iget v1, p1, Landroid/graphics/Rect;->bottom:I

    .line 62
    .line 63
    if-ge p2, v1, :cond_3

    .line 64
    .line 65
    iget p0, p0, Landroid/graphics/Point;->x:I

    .line 66
    .line 67
    invoke-virtual {p1}, Landroid/graphics/Rect;->centerX()I

    .line 68
    .line 69
    .line 70
    move-result p1

    .line 71
    if-lt p0, p1, :cond_3

    .line 72
    .line 73
    goto :goto_0

    .line 74
    :cond_2
    iget p2, p0, Landroid/graphics/Point;->y:I

    .line 75
    .line 76
    iget v1, p1, Landroid/graphics/Rect;->top:I

    .line 77
    .line 78
    if-le p2, v1, :cond_3

    .line 79
    .line 80
    iget p2, p0, Landroid/graphics/Point;->y:I

    .line 81
    .line 82
    iget v1, p1, Landroid/graphics/Rect;->bottom:I

    .line 83
    .line 84
    if-ge p2, v1, :cond_3

    .line 85
    .line 86
    iget p0, p0, Landroid/graphics/Point;->x:I

    .line 87
    .line 88
    invoke-virtual {p1}, Landroid/graphics/Rect;->centerX()I

    .line 89
    .line 90
    .line 91
    move-result p1

    .line 92
    if-le p0, p1, :cond_4

    .line 93
    .line 94
    :cond_3
    const/4 v0, 0x0

    .line 95
    :cond_4
    :goto_0
    return v0
.end method

.method private static l(FFFII)Landroid/graphics/Point;
    .locals 3

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-static {p0, v0}, Lpzt;->b(FF)Z

    .line 3
    .line 4
    .line 5
    move-result v0

    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    new-instance p0, Landroid/graphics/Point;

    .line 9
    .line 10
    invoke-direct {p0, p3, p4}, Landroid/graphics/Point;-><init>(II)V

    .line 11
    .line 12
    .line 13
    goto :goto_0

    .line 14
    :cond_0
    new-instance v0, Landroid/graphics/Matrix;

    .line 15
    .line 16
    invoke-direct {v0}, Landroid/graphics/Matrix;-><init>()V

    .line 17
    .line 18
    .line 19
    neg-float v1, p1

    .line 20
    neg-float v2, p2

    .line 21
    invoke-virtual {v0, v1, v2}, Landroid/graphics/Matrix;->setTranslate(FF)V

    .line 22
    .line 23
    .line 24
    invoke-virtual {v0, p0}, Landroid/graphics/Matrix;->postRotate(F)Z

    .line 25
    .line 26
    .line 27
    invoke-virtual {v0, p1, p2}, Landroid/graphics/Matrix;->postTranslate(FF)Z

    .line 28
    .line 29
    .line 30
    int-to-float p0, p3

    .line 31
    int-to-float p1, p4

    .line 32
    const/4 p2, 0x2

    .line 33
    new-array p2, p2, [F

    .line 34
    .line 35
    const/4 p3, 0x0

    .line 36
    aput p0, p2, p3

    .line 37
    .line 38
    const/4 p0, 0x1

    .line 39
    aput p1, p2, p0

    .line 40
    .line 41
    invoke-virtual {v0, p2}, Landroid/graphics/Matrix;->mapPoints([F)V

    .line 42
    .line 43
    .line 44
    new-instance p1, Landroid/graphics/Point;

    .line 45
    .line 46
    aget p3, p2, p3

    .line 47
    .line 48
    invoke-static {p3}, Ljava/lang/Math;->round(F)I

    .line 49
    .line 50
    .line 51
    move-result p3

    .line 52
    aget p0, p2, p0

    .line 53
    .line 54
    invoke-static {p0}, Ljava/lang/Math;->round(F)I

    .line 55
    .line 56
    .line 57
    move-result p0

    .line 58
    invoke-direct {p1, p3, p0}, Landroid/graphics/Point;-><init>(II)V

    .line 59
    .line 60
    .line 61
    move-object p0, p1

    .line 62
    :goto_0
    return-object p0
.end method


# virtual methods
.method public final a()F
    .locals 2

    .line 1
    iget v0, p0, Lpzl;->i:F

    .line 2
    .line 3
    const/high16 v1, -0x40800000    # -1.0f

    .line 4
    .line 5
    cmpl-float v1, v0, v1

    .line 6
    .line 7
    if-nez v1, :cond_0

    .line 8
    .line 9
    invoke-virtual {p0}, Lpzl;->e()Landroid/graphics/Rect;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    invoke-virtual {v0}, Landroid/graphics/Rect;->width()I

    .line 14
    .line 15
    .line 16
    move-result v1

    .line 17
    invoke-virtual {v0}, Landroid/graphics/Rect;->height()I

    .line 18
    .line 19
    .line 20
    move-result v0

    .line 21
    mul-int/2addr v1, v0

    .line 22
    int-to-float v0, v1

    .line 23
    iput v0, p0, Lpzl;->i:F

    .line 24
    .line 25
    :cond_0
    return v0
.end method

.method public final b()F
    .locals 4

    .line 1
    iget v0, p0, Lpzl;->h:F

    .line 2
    .line 3
    const/high16 v1, -0x40800000    # -1.0f

    .line 4
    .line 5
    cmpl-float v1, v0, v1

    .line 6
    .line 7
    if-nez v1, :cond_0

    .line 8
    .line 9
    iget-object v0, p0, Lpzl;->b:Lpzh;

    .line 10
    .line 11
    iget-object v1, v0, Lpzh;->d:Landroid/graphics/Rect;

    .line 12
    .line 13
    invoke-virtual {v1}, Landroid/graphics/Rect;->exactCenterX()F

    .line 14
    .line 15
    .line 16
    iget-object v2, p0, Lpzl;->f:Landroid/graphics/Point;

    .line 17
    .line 18
    iget v3, v2, Landroid/graphics/Point;->x:I

    .line 19
    .line 20
    invoke-virtual {v1}, Landroid/graphics/Rect;->width()I

    .line 21
    .line 22
    .line 23
    invoke-virtual {v1}, Landroid/graphics/Rect;->exactCenterY()F

    .line 24
    .line 25
    .line 26
    move-result v3

    .line 27
    iget v2, v2, Landroid/graphics/Point;->y:I

    .line 28
    .line 29
    int-to-float v2, v2

    .line 30
    sub-float/2addr v3, v2

    .line 31
    invoke-static {v3}, Ljava/lang/Math;->abs(F)F

    .line 32
    .line 33
    .line 34
    move-result v2

    .line 35
    invoke-virtual {v1}, Landroid/graphics/Rect;->height()I

    .line 36
    .line 37
    .line 38
    move-result v1

    .line 39
    int-to-float v1, v1

    .line 40
    const/high16 v3, 0x40000000    # 2.0f

    .line 41
    .line 42
    div-float/2addr v1, v3

    .line 43
    sub-float/2addr v2, v1

    .line 44
    const/4 v1, 0x0

    .line 45
    invoke-static {v2, v1}, Ljava/lang/Math;->max(FF)F

    .line 46
    .line 47
    .line 48
    move-result v1

    .line 49
    iget v0, v0, Lpzh;->i:I

    .line 50
    .line 51
    iput v1, p0, Lpzl;->h:F

    .line 52
    .line 53
    move v0, v1

    .line 54
    :cond_0
    return v0
.end method

.method public final c()F
    .locals 6

    .line 1
    iget v0, p0, Lpzl;->g:F

    .line 2
    .line 3
    const/high16 v1, -0x40800000    # -1.0f

    .line 4
    .line 5
    cmpl-float v1, v0, v1

    .line 6
    .line 7
    if-nez v1, :cond_0

    .line 8
    .line 9
    iget-object v0, p0, Lpzl;->b:Lpzh;

    .line 10
    .line 11
    iget-object v0, v0, Lpzh;->d:Landroid/graphics/Rect;

    .line 12
    .line 13
    invoke-virtual {v0}, Landroid/graphics/Rect;->exactCenterX()F

    .line 14
    .line 15
    .line 16
    move-result v1

    .line 17
    iget-object v2, p0, Lpzl;->f:Landroid/graphics/Point;

    .line 18
    .line 19
    iget v3, v2, Landroid/graphics/Point;->x:I

    .line 20
    .line 21
    int-to-float v3, v3

    .line 22
    sub-float/2addr v1, v3

    .line 23
    invoke-static {v1}, Ljava/lang/Math;->abs(F)F

    .line 24
    .line 25
    .line 26
    move-result v1

    .line 27
    invoke-virtual {v0}, Landroid/graphics/Rect;->width()I

    .line 28
    .line 29
    .line 30
    move-result v3

    .line 31
    int-to-float v3, v3

    .line 32
    const/high16 v4, 0x40000000    # 2.0f

    .line 33
    .line 34
    div-float/2addr v3, v4

    .line 35
    sub-float/2addr v1, v3

    .line 36
    const/4 v3, 0x0

    .line 37
    invoke-static {v1, v3}, Ljava/lang/Math;->max(FF)F

    .line 38
    .line 39
    .line 40
    move-result v1

    .line 41
    invoke-virtual {v0}, Landroid/graphics/Rect;->exactCenterY()F

    .line 42
    .line 43
    .line 44
    move-result v5

    .line 45
    iget v2, v2, Landroid/graphics/Point;->y:I

    .line 46
    .line 47
    int-to-float v2, v2

    .line 48
    sub-float/2addr v5, v2

    .line 49
    invoke-static {v5}, Ljava/lang/Math;->abs(F)F

    .line 50
    .line 51
    .line 52
    move-result v2

    .line 53
    invoke-virtual {v0}, Landroid/graphics/Rect;->height()I

    .line 54
    .line 55
    .line 56
    move-result v0

    .line 57
    int-to-float v0, v0

    .line 58
    div-float/2addr v0, v4

    .line 59
    sub-float/2addr v2, v0

    .line 60
    mul-float/2addr v1, v1

    .line 61
    invoke-static {v2, v3}, Ljava/lang/Math;->max(FF)F

    .line 62
    .line 63
    .line 64
    move-result v0

    .line 65
    mul-float/2addr v0, v0

    .line 66
    add-float/2addr v0, v1

    .line 67
    iput v0, p0, Lpzl;->g:F

    .line 68
    .line 69
    :cond_0
    return v0
.end method

.method public final e()Landroid/graphics/Rect;
    .locals 2

    .line 1
    iget-object v0, p0, Lpzl;->j:Landroid/graphics/Rect;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    new-instance v0, Landroid/graphics/Rect;

    .line 6
    .line 7
    invoke-direct {v0}, Landroid/graphics/Rect;-><init>()V

    .line 8
    .line 9
    .line 10
    iput-object v0, p0, Lpzl;->j:Landroid/graphics/Rect;

    .line 11
    .line 12
    iget-object v1, p0, Lpzl;->b:Lpzh;

    .line 13
    .line 14
    invoke-static {v1, v0}, Lpzl;->g(Lpzh;Landroid/graphics/Rect;)V

    .line 15
    .line 16
    .line 17
    :cond_0
    iget-object p0, p0, Lpzl;->j:Landroid/graphics/Rect;

    .line 18
    .line 19
    return-object p0
.end method

.method public final toString()Ljava/lang/String;
    .locals 5

    .line 1
    invoke-virtual {p0}, Lpzl;->c()F

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    iget v1, p0, Lpzl;->c:F

    .line 6
    .line 7
    invoke-virtual {p0}, Lpzl;->a()F

    .line 8
    .line 9
    .line 10
    move-result v2

    .line 11
    new-instance v3, Ljava/lang/StringBuilder;

    .line 12
    .line 13
    const-string v4, "text: "

    .line 14
    .line 15
    invoke-direct {v3, v4}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 16
    .line 17
    .line 18
    iget-object p0, p0, Lpzl;->b:Lpzh;

    .line 19
    .line 20
    iget-object p0, p0, Lpzh;->b:Ljava/lang/String;

    .line 21
    .line 22
    invoke-virtual {v3, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 23
    .line 24
    .line 25
    const-string p0, ", distance squared: "

    .line 26
    .line 27
    invoke-virtual {v3, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 28
    .line 29
    .line 30
    invoke-virtual {v3, v0}, Ljava/lang/StringBuilder;->append(F)Ljava/lang/StringBuilder;

    .line 31
    .line 32
    .line 33
    const-string p0, ", z: "

    .line 34
    .line 35
    invoke-virtual {v3, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 36
    .line 37
    .line 38
    invoke-virtual {v3, v1}, Ljava/lang/StringBuilder;->append(F)Ljava/lang/StringBuilder;

    .line 39
    .line 40
    .line 41
    const-string p0, ", area: "

    .line 42
    .line 43
    invoke-virtual {v3, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 44
    .line 45
    .line 46
    invoke-virtual {v3, v2}, Ljava/lang/StringBuilder;->append(F)Ljava/lang/StringBuilder;

    .line 47
    .line 48
    .line 49
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 50
    .line 51
    .line 52
    move-result-object p0

    .line 53
    return-object p0
.end method
