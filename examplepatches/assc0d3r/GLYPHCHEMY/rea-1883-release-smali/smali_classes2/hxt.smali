.class public Lhxt;
.super Ljz;
.source "PG"


# instance fields
.field private final a:I

.field private final b:Landroid/graphics/Paint;

.field private final c:Z

.field private final d:Lbwf;

.field private final e:Lbwb;

.field private f:I

.field private g:Lbwe;

.field final h:I

.field final i:I

.field final j:I

.field final k:I

.field final l:I

.field final m:I

.field protected final n:I

.field final o:F

.field final p:Landroid/view/animation/Interpolator;

.field public final q:Landroid/support/v7/widget/RecyclerView;

.field public r:Z

.field public s:I

.field public t:Z

.field u:F


# direct methods
.method public constructor <init>(Landroid/content/Context;Landroid/support/v7/widget/RecyclerView;ZI)V
    .locals 6

    .line 1
    invoke-direct {p0}, Ljz;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Landroid/view/animation/AccelerateDecelerateInterpolator;

    .line 5
    .line 6
    invoke-direct {v0}, Landroid/view/animation/AccelerateDecelerateInterpolator;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lhxt;->p:Landroid/view/animation/Interpolator;

    .line 10
    .line 11
    new-instance v0, Landroid/graphics/Paint;

    .line 12
    .line 13
    invoke-direct {v0}, Landroid/graphics/Paint;-><init>()V

    .line 14
    .line 15
    .line 16
    iput-object v0, p0, Lhxt;->b:Landroid/graphics/Paint;

    .line 17
    .line 18
    new-instance v1, Lbwf;

    .line 19
    .line 20
    const/high16 v2, 0x3f800000    # 1.0f

    .line 21
    .line 22
    invoke-direct {v1, v2}, Lbwf;-><init>(F)V

    .line 23
    .line 24
    .line 25
    const/high16 v3, 0x3f400000    # 0.75f

    .line 26
    .line 27
    invoke-virtual {v1, v3}, Lbwf;->c(F)V

    .line 28
    .line 29
    .line 30
    const/high16 v3, 0x41200000    # 10.0f

    .line 31
    .line 32
    invoke-virtual {v1, v3}, Lbwf;->e(F)V

    .line 33
    .line 34
    .line 35
    iput-object v1, p0, Lhxt;->d:Lbwf;

    .line 36
    .line 37
    new-instance v1, Lhxs;

    .line 38
    .line 39
    invoke-direct {v1, p0}, Lhxs;-><init>(Lhxt;)V

    .line 40
    .line 41
    .line 42
    iput-object v1, p0, Lhxt;->e:Lbwb;

    .line 43
    .line 44
    const/4 v1, 0x0

    .line 45
    iput v1, p0, Lhxt;->f:I

    .line 46
    .line 47
    const/4 v3, 0x1

    .line 48
    iput-boolean v3, p0, Lhxt;->r:Z

    .line 49
    .line 50
    iput v1, p0, Lhxt;->s:I

    .line 51
    .line 52
    const/4 v4, 0x0

    .line 53
    iput v4, p0, Lhxt;->u:F

    .line 54
    .line 55
    iput-object p2, p0, Lhxt;->q:Landroid/support/v7/widget/RecyclerView;

    .line 56
    .line 57
    iput-boolean p3, p0, Lhxt;->c:Z

    .line 58
    .line 59
    sget-object p2, Lnxq;->a:Lnxr;

    .line 60
    .line 61
    invoke-interface {p2, p1}, Lnxr;->a(Landroid/content/Context;)Landroid/content/Context;

    .line 62
    .line 63
    .line 64
    move-result-object p2

    .line 65
    sget-object v5, Lhwk;->ag:Lomh;

    .line 66
    .line 67
    invoke-interface {v5}, Lomh;->g()Ljava/lang/Object;

    .line 68
    .line 69
    .line 70
    move-result-object v5

    .line 71
    check-cast v5, Ljava/lang/Boolean;

    .line 72
    .line 73
    invoke-virtual {v5}, Ljava/lang/Boolean;->booleanValue()Z

    .line 74
    .line 75
    .line 76
    move-result v5

    .line 77
    if-ne v3, v5, :cond_0

    .line 78
    .line 79
    move v2, v4

    .line 80
    :cond_0
    invoke-virtual {p0, v2}, Lhxt;->ae(F)V

    .line 81
    .line 82
    .line 83
    if-eqz p3, :cond_1

    .line 84
    .line 85
    if-nez p4, :cond_2

    .line 86
    .line 87
    :cond_1
    const p4, 0x7f0404a7

    .line 88
    .line 89
    .line 90
    invoke-static {p2, p4, v1}, Lrrl;->a(Landroid/content/Context;II)I

    .line 91
    .line 92
    .line 93
    move-result p4

    .line 94
    :cond_2
    iput p4, p0, Lhxt;->h:I

    .line 95
    .line 96
    if-eqz p3, :cond_3

    .line 97
    .line 98
    const/16 p2, 0x61

    .line 99
    .line 100
    invoke-static {p4, p2}, Lbky;->d(II)I

    .line 101
    .line 102
    .line 103
    move-result p2

    .line 104
    goto :goto_0

    .line 105
    :cond_3
    const p4, 0x7f0404c7

    .line 106
    .line 107
    .line 108
    invoke-static {p2, p4, v1}, Lrrl;->a(Landroid/content/Context;II)I

    .line 109
    .line 110
    .line 111
    move-result p2

    .line 112
    :goto_0
    iput p2, p0, Lhxt;->i:I

    .line 113
    .line 114
    invoke-virtual {p0, p1}, Lhxt;->ab(Landroid/content/Context;)I

    .line 115
    .line 116
    .line 117
    move-result p2

    .line 118
    iput p2, p0, Lhxt;->n:I

    .line 119
    .line 120
    if-eqz p3, :cond_4

    .line 121
    .line 122
    invoke-virtual {p1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 123
    .line 124
    .line 125
    move-result-object p2

    .line 126
    const p3, 0x7f0703af

    .line 127
    .line 128
    .line 129
    invoke-virtual {p2, p3}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 130
    .line 131
    .line 132
    move-result v1

    .line 133
    :cond_4
    iput v1, p0, Lhxt;->a:I

    .line 134
    .line 135
    invoke-virtual {p1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 136
    .line 137
    .line 138
    move-result-object p2

    .line 139
    const p3, 0x7f070a4b

    .line 140
    .line 141
    .line 142
    invoke-virtual {p2, p3}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 143
    .line 144
    .line 145
    move-result p2

    .line 146
    int-to-float p2, p2

    .line 147
    iput p2, p0, Lhxt;->o:F

    .line 148
    .line 149
    invoke-virtual {p1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 150
    .line 151
    .line 152
    move-result-object p2

    .line 153
    const p3, 0x7f070a4a

    .line 154
    .line 155
    .line 156
    invoke-virtual {p2, p3}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 157
    .line 158
    .line 159
    move-result p2

    .line 160
    iput p2, p0, Lhxt;->j:I

    .line 161
    .line 162
    invoke-virtual {p1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 163
    .line 164
    .line 165
    move-result-object p2

    .line 166
    const p3, 0x7f070a45

    .line 167
    .line 168
    .line 169
    invoke-virtual {p2, p3}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 170
    .line 171
    .line 172
    move-result p2

    .line 173
    iput p2, p0, Lhxt;->k:I

    .line 174
    .line 175
    invoke-virtual {p1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 176
    .line 177
    .line 178
    move-result-object p2

    .line 179
    const p3, 0x7f070a48

    .line 180
    .line 181
    .line 182
    invoke-virtual {p2, p3}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 183
    .line 184
    .line 185
    move-result p2

    .line 186
    iput p2, p0, Lhxt;->l:I

    .line 187
    .line 188
    invoke-virtual {p1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 189
    .line 190
    .line 191
    move-result-object p1

    .line 192
    const p2, 0x7f070a49

    .line 193
    .line 194
    .line 195
    invoke-virtual {p1, p2}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 196
    .line 197
    .line 198
    move-result p1

    .line 199
    iput p1, p0, Lhxt;->m:I

    .line 200
    .line 201
    sget-object p0, Landroid/graphics/Paint$Style;->FILL:Landroid/graphics/Paint$Style;

    .line 202
    .line 203
    invoke-virtual {v0, p0}, Landroid/graphics/Paint;->setStyle(Landroid/graphics/Paint$Style;)V

    .line 204
    .line 205
    .line 206
    invoke-virtual {v0, v3}, Landroid/graphics/Paint;->setAntiAlias(Z)V

    .line 207
    .line 208
    .line 209
    return-void
.end method

.method private final d(IIZI)F
    .locals 3

    .line 1
    const/4 v0, 0x5

    .line 2
    if-le p4, v0, :cond_7

    .line 3
    .line 4
    const/4 p4, 0x2

    .line 5
    const/4 v0, 0x3

    .line 6
    const/4 v1, 0x1

    .line 7
    const/4 v2, 0x4

    .line 8
    if-eqz p3, :cond_2

    .line 9
    .line 10
    if-gt p2, p4, :cond_0

    .line 11
    .line 12
    if-eq p1, v0, :cond_5

    .line 13
    .line 14
    if-ne p1, v2, :cond_7

    .line 15
    .line 16
    goto :goto_1

    .line 17
    :cond_0
    if-ne p2, v0, :cond_1

    .line 18
    .line 19
    if-eqz p1, :cond_5

    .line 20
    .line 21
    if-ne p1, v2, :cond_7

    .line 22
    .line 23
    goto :goto_1

    .line 24
    :cond_1
    if-ne p2, v2, :cond_7

    .line 25
    .line 26
    if-eqz p1, :cond_6

    .line 27
    .line 28
    if-ne p1, v1, :cond_7

    .line 29
    .line 30
    goto :goto_0

    .line 31
    :cond_2
    if-nez p2, :cond_3

    .line 32
    .line 33
    if-eq p1, v0, :cond_5

    .line 34
    .line 35
    if-ne p1, v2, :cond_7

    .line 36
    .line 37
    goto :goto_1

    .line 38
    :cond_3
    if-ne p2, v1, :cond_4

    .line 39
    .line 40
    if-eqz p1, :cond_6

    .line 41
    .line 42
    if-ne p1, v2, :cond_7

    .line 43
    .line 44
    goto :goto_0

    .line 45
    :cond_4
    if-lt p2, p4, :cond_7

    .line 46
    .line 47
    if-eqz p1, :cond_6

    .line 48
    .line 49
    if-ne p1, v1, :cond_7

    .line 50
    .line 51
    :cond_5
    :goto_0
    iget p0, p0, Lhxt;->l:I

    .line 52
    .line 53
    goto :goto_2

    .line 54
    :cond_6
    :goto_1
    iget p0, p0, Lhxt;->m:I

    .line 55
    .line 56
    goto :goto_2

    .line 57
    :cond_7
    iget p0, p0, Lhxt;->j:I

    .line 58
    .line 59
    :goto_2
    int-to-float p0, p0

    .line 60
    return p0
.end method


# virtual methods
.method public final a(Landroid/graphics/Rect;Landroid/view/View;Landroid/support/v7/widget/RecyclerView;Lkr;)V
    .locals 0

    .line 1
    invoke-super {p0, p1, p2, p3, p4}, Ljz;->a(Landroid/graphics/Rect;Landroid/view/View;Landroid/support/v7/widget/RecyclerView;Lkr;)V

    .line 2
    .line 3
    .line 4
    iget p0, p0, Lhxt;->n:I

    .line 5
    .line 6
    iput p0, p1, Landroid/graphics/Rect;->bottom:I

    .line 7
    .line 8
    return-void
.end method

.method protected ab(Landroid/content/Context;)I
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    iget-boolean p0, p0, Lhxt;->c:Z

    .line 3
    .line 4
    if-eq v0, p0, :cond_0

    .line 5
    .line 6
    const p0, 0x7f070a46

    .line 7
    .line 8
    .line 9
    goto :goto_0

    .line 10
    :cond_0
    const p0, 0x7f070a47

    .line 11
    .line 12
    .line 13
    :goto_0
    invoke-virtual {p1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 14
    .line 15
    .line 16
    move-result-object p1

    .line 17
    invoke-virtual {p1, p0}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 18
    .line 19
    .line 20
    move-result p0

    .line 21
    return p0
.end method

.method final ac(Landroid/graphics/Canvas;FFIIFIZZZZ)V
    .locals 21

    move-object/from16 v0, p0

    move/from16 v1, p4

    move/from16 v2, p6

    move/from16 v3, p10

    move/from16 v4, p11

    .line 1
    iget-object v5, v0, Lhxt;->q:Landroid/support/v7/widget/RecyclerView;

    iget-object v5, v5, Landroid/support/v7/widget/RecyclerView;->k:Ljx;

    invoke-virtual {v5}, Ljx;->gJ()I

    move-result v5

    iget v6, v0, Lhxt;->f:I

    const/4 v7, 0x0

    const/4 v8, 0x5

    const/4 v9, -0x1

    const/4 v10, 0x1

    if-eqz p8, :cond_0

    add-int/lit8 v11, v6, 0x1

    goto :goto_2

    :cond_0
    if-eqz p9, :cond_1

    add-int/lit8 v11, v6, -0x1

    goto :goto_2

    .line 2
    :cond_1
    iget v11, v0, Lhxt;->s:I

    iget-boolean v12, v0, Lhxt;->t:Z

    if-eq v10, v12, :cond_2

    move v12, v9

    goto :goto_0

    :cond_2
    move v12, v10

    :goto_0
    add-int/2addr v11, v12

    if-le v5, v8, :cond_5

    add-int/lit8 v12, v6, 0x3

    if-le v11, v12, :cond_3

    add-int/lit8 v11, v11, -0x3

    goto :goto_1

    :cond_3
    add-int/lit8 v12, v6, 0x1

    if-ge v11, v12, :cond_4

    add-int/2addr v11, v9

    goto :goto_1

    :cond_4
    move v11, v6

    :goto_1
    add-int/lit8 v12, v5, -0x5

    .line 3
    invoke-static {v11, v12}, Ljava/lang/Math;->min(II)I

    move-result v11

    invoke-static {v7, v11}, Ljava/lang/Math;->max(II)I

    move-result v11

    goto :goto_2

    :cond_5
    move v11, v6

    .line 4
    :goto_2
    iget v12, v0, Lhxt;->s:I

    iget-boolean v13, v0, Lhxt;->t:Z

    if-ne v10, v13, :cond_6

    move v9, v10

    :cond_6
    add-int/2addr v9, v12

    move/from16 v14, p2

    :goto_3
    if-ge v7, v1, :cond_10

    add-int v10, v7, p7

    .line 5
    invoke-static {v5, v8}, Ljava/lang/Math;->min(II)I

    move-result v13

    sub-int v15, v10, v6

    sub-int v8, v10, v11

    if-ltz v15, :cond_7

    if-ge v15, v13, :cond_7

    sub-int v1, v12, v6

    invoke-direct {v0, v15, v1, v3, v5}, Lhxt;->d(IIZI)F

    move-result v1

    goto :goto_4

    :cond_7
    sub-int v1, v9, v11

    .line 6
    invoke-direct {v0, v8, v1, v4, v5}, Lhxt;->d(IIZI)F

    move-result v1

    :goto_4
    if-ltz v8, :cond_8

    if-ge v8, v13, :cond_8

    sub-int v13, v9, v11

    .line 7
    invoke-direct {v0, v8, v13, v4, v5}, Lhxt;->d(IIZI)F

    move-result v8

    goto :goto_5

    :cond_8
    sub-int v8, v12, v6

    .line 8
    invoke-direct {v0, v15, v8, v3, v5}, Lhxt;->d(IIZI)F

    move-result v8

    :goto_5
    sub-float/2addr v8, v1

    mul-float/2addr v8, v2

    add-float/2addr v1, v8

    .line 9
    iget v8, v0, Lhxt;->i:I

    move/from16 v13, p5

    if-ne v7, v13, :cond_9

    iget v10, v0, Lhxt;->k:I

    int-to-float v10, v10

    sub-float v1, v10, v1

    mul-float/2addr v1, v2

    iget v15, v0, Lhxt;->h:I

    .line 10
    invoke-static {v15, v8, v2}, Lrfl;->R(IIF)I

    move-result v8

    sub-float v1, v10, v1

    goto :goto_7

    .line 11
    :cond_9
    iget-boolean v15, v0, Lhxt;->t:Z

    move/from16 p2, v1

    .line 12
    iget v1, v0, Lhxt;->s:I

    if-eqz v15, :cond_a

    add-int/lit8 v1, v1, 0x1

    goto :goto_6

    :cond_a
    add-int/lit8 v1, v1, -0x1

    :goto_6
    if-ne v10, v1, :cond_b

    .line 13
    iget v1, v0, Lhxt;->k:I

    int-to-float v1, v1

    sub-float v1, v1, p2

    mul-float/2addr v1, v2

    add-float v1, p2, v1

    iget v10, v0, Lhxt;->h:I

    .line 14
    invoke-static {v8, v10, v2}, Lrfl;->R(IIF)I

    move-result v8

    goto :goto_7

    :cond_b
    move/from16 v1, p2

    :goto_7
    const/high16 v10, 0x3f800000    # 1.0f

    if-eqz p8, :cond_c

    if-eqz v7, :cond_e

    add-int/lit8 v15, p4, -0x1

    if-ne v7, v15, :cond_f

    goto :goto_8

    :cond_c
    if-eqz p9, :cond_f

    if-nez v7, :cond_d

    :goto_8
    move v10, v2

    goto :goto_9

    :cond_d
    add-int/lit8 v15, p4, -0x1

    if-ne v7, v15, :cond_f

    :cond_e
    sub-float/2addr v10, v2

    .line 15
    :cond_f
    :goto_9
    invoke-static {v8}, Landroid/graphics/Color;->alpha(I)I

    move-result v15

    int-to-float v15, v15

    move/from16 p2, v1

    iget v1, v0, Lhxt;->u:F

    mul-float/2addr v15, v1

    iget-object v1, v0, Lhxt;->b:Landroid/graphics/Paint;

    .line 16
    invoke-static {v8}, Landroid/graphics/Color;->red(I)I

    move-result v2

    invoke-static {v8}, Landroid/graphics/Color;->green(I)I

    move-result v3

    invoke-static {v8}, Landroid/graphics/Color;->blue(I)I

    move-result v8

    mul-float/2addr v15, v10

    float-to-int v10, v15

    invoke-static {v10, v2, v3, v8}, Landroid/graphics/Color;->argb(IIII)I

    move-result v2

    .line 17
    invoke-virtual {v1, v2}, Landroid/graphics/Paint;->setColor(I)V

    iget v2, v0, Lhxt;->j:I

    int-to-float v2, v2

    const/high16 v3, 0x40000000    # 2.0f

    div-float v18, v2, v3

    sub-float v15, p3, v18

    add-float v16, v14, p2

    add-float v17, p3, v18

    move/from16 v19, v18

    move-object/from16 v13, p1

    move-object/from16 v20, v1

    .line 18
    invoke-virtual/range {v13 .. v20}, Landroid/graphics/Canvas;->drawRoundRect(FFFFFFLandroid/graphics/Paint;)V

    iget v1, v0, Lhxt;->o:F

    add-float v1, p2, v1

    add-float/2addr v14, v1

    add-int/lit8 v7, v7, 0x1

    move/from16 v1, p4

    move/from16 v2, p6

    move/from16 v3, p10

    const/4 v8, 0x5

    goto/16 :goto_3

    :cond_10
    return-void
.end method

.method public final ad()V
    .locals 3

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-virtual {p0, v0}, Lhxt;->ae(F)V

    .line 3
    .line 4
    .line 5
    iget-object v1, p0, Lhxt;->g:Lbwe;

    .line 6
    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    iget-boolean v2, v1, Lbvz;->q:Z

    .line 10
    .line 11
    if-eqz v2, :cond_0

    .line 12
    .line 13
    invoke-virtual {v1}, Lbvz;->d()V

    .line 14
    .line 15
    .line 16
    :cond_0
    iget-object v1, p0, Lhxt;->q:Landroid/support/v7/widget/RecyclerView;

    .line 17
    .line 18
    if-eqz v1, :cond_2

    .line 19
    .line 20
    iget-object v1, p0, Lhxt;->g:Lbwe;

    .line 21
    .line 22
    if-nez v1, :cond_1

    .line 23
    .line 24
    iget-object v1, p0, Lhxt;->e:Lbwb;

    .line 25
    .line 26
    new-instance v2, Lbwe;

    .line 27
    .line 28
    invoke-direct {v2, p0, v1}, Lbwe;-><init>(Ljava/lang/Object;Lbwb;)V

    .line 29
    .line 30
    .line 31
    iget-object v1, p0, Lhxt;->d:Lbwf;

    .line 32
    .line 33
    iput-object v1, v2, Lbwe;->t:Lbwf;

    .line 34
    .line 35
    invoke-virtual {v2, v0}, Lbvz;->o(F)V

    .line 36
    .line 37
    .line 38
    iput-object v2, p0, Lhxt;->g:Lbwe;

    .line 39
    .line 40
    move-object v1, v2

    .line 41
    :cond_1
    invoke-virtual {v1}, Lbvz;->j()V

    .line 42
    .line 43
    .line 44
    :cond_2
    return-void
.end method

.method public final ae(F)V
    .locals 0

    .line 1
    iput p1, p0, Lhxt;->u:F

    .line 2
    .line 3
    iget-object p0, p0, Lhxt;->q:Landroid/support/v7/widget/RecyclerView;

    .line 4
    .line 5
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->invalidate()V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final af()V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-virtual {p0, v0}, Lhxt;->ae(F)V

    .line 3
    .line 4
    .line 5
    iget-object p0, p0, Lhxt;->g:Lbwe;

    .line 6
    .line 7
    if-eqz p0, :cond_0

    .line 8
    .line 9
    iget-boolean v0, p0, Lbvz;->q:Z

    .line 10
    .line 11
    if-eqz v0, :cond_0

    .line 12
    .line 13
    invoke-virtual {p0}, Lbvz;->d()V

    .line 14
    .line 15
    .line 16
    :cond_0
    return-void
.end method

.method public e(I)V
    .locals 0

    .line 1
    iput p1, p0, Lhxt;->s:I

    .line 2
    .line 3
    return-void
.end method

.method public j(Landroid/graphics/Canvas;Landroid/support/v7/widget/RecyclerView;)V
    .locals 18

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p2

    .line 4
    .line 5
    iget-object v2, v1, Landroid/support/v7/widget/RecyclerView;->k:Ljx;

    .line 6
    .line 7
    invoke-virtual {v2}, Ljx;->gJ()I

    .line 8
    .line 9
    .line 10
    move-result v2

    .line 11
    const/4 v3, 0x1

    .line 12
    if-le v2, v3, :cond_11

    .line 13
    .line 14
    const/4 v4, 0x5

    .line 15
    invoke-static {v2, v4}, Ljava/lang/Math;->min(II)I

    .line 16
    .line 17
    .line 18
    move-result v5

    .line 19
    iget v6, v0, Lhxt;->f:I

    .line 20
    .line 21
    add-int v7, v6, v5

    .line 22
    .line 23
    const/4 v8, 0x0

    .line 24
    if-le v7, v2, :cond_0

    .line 25
    .line 26
    sub-int v6, v2, v5

    .line 27
    .line 28
    invoke-static {v8, v6}, Ljava/lang/Math;->max(II)I

    .line 29
    .line 30
    .line 31
    move-result v6

    .line 32
    iput v6, v0, Lhxt;->f:I

    .line 33
    .line 34
    :cond_0
    iget v7, v0, Lhxt;->s:I

    .line 35
    .line 36
    add-int/lit8 v9, v6, 0x3

    .line 37
    .line 38
    const/4 v10, -0x1

    .line 39
    if-le v7, v9, :cond_1

    .line 40
    .line 41
    add-int/lit8 v6, v7, -0x3

    .line 42
    .line 43
    iput v6, v0, Lhxt;->f:I

    .line 44
    .line 45
    goto :goto_0

    .line 46
    :cond_1
    add-int/lit8 v9, v6, 0x1

    .line 47
    .line 48
    if-ge v7, v9, :cond_2

    .line 49
    .line 50
    add-int/lit8 v6, v7, -0x1

    .line 51
    .line 52
    iput v6, v0, Lhxt;->f:I

    .line 53
    .line 54
    :cond_2
    :goto_0
    sub-int v7, v2, v5

    .line 55
    .line 56
    invoke-static {v6, v7}, Ljava/lang/Math;->min(II)I

    .line 57
    .line 58
    .line 59
    move-result v6

    .line 60
    invoke-static {v8, v6}, Ljava/lang/Math;->max(II)I

    .line 61
    .line 62
    .line 63
    move-result v6

    .line 64
    iput v6, v0, Lhxt;->f:I

    .line 65
    .line 66
    iget v7, v0, Lhxt;->j:I

    .line 67
    .line 68
    iget v9, v0, Lhxt;->o:F

    .line 69
    .line 70
    iget v11, v0, Lhxt;->s:I

    .line 71
    .line 72
    iget-boolean v12, v0, Lhxt;->t:Z

    .line 73
    .line 74
    if-eq v3, v12, :cond_3

    .line 75
    .line 76
    move v12, v10

    .line 77
    goto :goto_1

    .line 78
    :cond_3
    move v12, v3

    .line 79
    :goto_1
    add-int/2addr v11, v12

    .line 80
    if-le v2, v4, :cond_6

    .line 81
    .line 82
    add-int/lit8 v4, v6, 0x3

    .line 83
    .line 84
    if-le v11, v4, :cond_4

    .line 85
    .line 86
    add-int/lit8 v6, v11, -0x3

    .line 87
    .line 88
    goto :goto_2

    .line 89
    :cond_4
    add-int/lit8 v4, v6, 0x1

    .line 90
    .line 91
    if-ge v11, v4, :cond_5

    .line 92
    .line 93
    add-int/lit8 v6, v11, -0x1

    .line 94
    .line 95
    :cond_5
    :goto_2
    add-int/lit8 v4, v2, -0x5

    .line 96
    .line 97
    invoke-static {v6, v4}, Ljava/lang/Math;->min(II)I

    .line 98
    .line 99
    .line 100
    move-result v4

    .line 101
    invoke-static {v8, v4}, Ljava/lang/Math;->max(II)I

    .line 102
    .line 103
    .line 104
    move-result v6

    .line 105
    :cond_6
    iget-boolean v4, v0, Lhxt;->t:Z

    .line 106
    .line 107
    if-eqz v4, :cond_7

    .line 108
    .line 109
    iget v12, v0, Lhxt;->f:I

    .line 110
    .line 111
    if-le v6, v12, :cond_7

    .line 112
    .line 113
    if-ge v11, v2, :cond_7

    .line 114
    .line 115
    move v12, v3

    .line 116
    goto :goto_3

    .line 117
    :cond_7
    move v12, v8

    .line 118
    :goto_3
    if-nez v4, :cond_8

    .line 119
    .line 120
    iget v4, v0, Lhxt;->f:I

    .line 121
    .line 122
    if-ge v6, v4, :cond_8

    .line 123
    .line 124
    if-ltz v11, :cond_8

    .line 125
    .line 126
    move v4, v9

    .line 127
    move v9, v3

    .line 128
    goto :goto_4

    .line 129
    :cond_8
    move v4, v9

    .line 130
    move v9, v8

    .line 131
    :goto_4
    iget-object v11, v1, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 132
    .line 133
    check-cast v11, Landroid/support/v7/widget/LinearLayoutManager;

    .line 134
    .line 135
    iget v13, v0, Lhxt;->s:I

    .line 136
    .line 137
    invoke-virtual {v11, v13}, Lkd;->Z(I)Landroid/view/View;

    .line 138
    .line 139
    .line 140
    move-result-object v13

    .line 141
    if-nez v13, :cond_9

    .line 142
    .line 143
    invoke-virtual {v11}, Landroid/support/v7/widget/LinearLayoutManager;->P()I

    .line 144
    .line 145
    .line 146
    move-result v13

    .line 147
    iput v13, v0, Lhxt;->s:I

    .line 148
    .line 149
    if-eq v13, v10, :cond_11

    .line 150
    .line 151
    add-int/lit8 v13, v5, -0x1

    .line 152
    .line 153
    invoke-virtual {v11}, Landroid/support/v7/widget/LinearLayoutManager;->P()I

    .line 154
    .line 155
    .line 156
    move-result v14

    .line 157
    invoke-virtual {v11, v14}, Lkd;->Z(I)Landroid/view/View;

    .line 158
    .line 159
    .line 160
    move-result-object v11

    .line 161
    move/from16 v17, v13

    .line 162
    .line 163
    move-object v13, v11

    .line 164
    move/from16 v11, v17

    .line 165
    .line 166
    goto :goto_5

    .line 167
    :cond_9
    add-int/lit8 v11, v5, -0x1

    .line 168
    .line 169
    :goto_5
    iget-object v14, v0, Lhxt;->p:Landroid/view/animation/Interpolator;

    .line 170
    .line 171
    invoke-virtual {v13}, Landroid/view/View;->getLeft()I

    .line 172
    .line 173
    .line 174
    move-result v15

    .line 175
    invoke-virtual {v13}, Landroid/view/View;->getWidth()I

    .line 176
    .line 177
    .line 178
    move-result v10

    .line 179
    invoke-static {v15}, Ljava/lang/Math;->abs(I)I

    .line 180
    .line 181
    .line 182
    move-result v15

    .line 183
    int-to-float v15, v15

    .line 184
    int-to-float v10, v10

    .line 185
    div-float/2addr v15, v10

    .line 186
    invoke-interface {v14, v15}, Landroid/view/animation/Interpolator;->getInterpolation(F)F

    .line 187
    .line 188
    .line 189
    move-result v10

    .line 190
    iget v14, v0, Lhxt;->s:I

    .line 191
    .line 192
    add-int/lit8 v15, v2, -0x1

    .line 193
    .line 194
    if-lt v14, v15, :cond_a

    .line 195
    .line 196
    iput-boolean v8, v0, Lhxt;->r:Z

    .line 197
    .line 198
    goto :goto_6

    .line 199
    :cond_a
    if-nez v14, :cond_b

    .line 200
    .line 201
    iput-boolean v3, v0, Lhxt;->r:Z

    .line 202
    .line 203
    move v14, v8

    .line 204
    :cond_b
    :goto_6
    iget-boolean v8, v0, Lhxt;->t:Z

    .line 205
    .line 206
    if-eq v3, v8, :cond_c

    .line 207
    .line 208
    const/16 v16, -0x1

    .line 209
    .line 210
    goto :goto_7

    .line 211
    :cond_c
    move/from16 v16, v3

    .line 212
    .line 213
    :goto_7
    move v8, v6

    .line 214
    move v6, v10

    .line 215
    iget-boolean v10, v0, Lhxt;->r:Z

    .line 216
    .line 217
    add-int v3, v14, v16

    .line 218
    .line 219
    if-lt v3, v15, :cond_d

    .line 220
    .line 221
    const/4 v15, 0x0

    .line 222
    goto :goto_8

    .line 223
    :cond_d
    if-gtz v3, :cond_e

    .line 224
    .line 225
    const/4 v15, 0x1

    .line 226
    goto :goto_8

    .line 227
    :cond_e
    move v15, v10

    .line 228
    :goto_8
    int-to-float v11, v11

    .line 229
    int-to-float v7, v7

    .line 230
    add-float/2addr v7, v4

    .line 231
    mul-float/2addr v11, v7

    .line 232
    if-eqz v12, :cond_f

    .line 233
    .line 234
    add-int/lit8 v5, v5, 0x1

    .line 235
    .line 236
    const/high16 v16, 0x40000000    # 2.0f

    .line 237
    .line 238
    iget v7, v0, Lhxt;->f:I

    .line 239
    .line 240
    sub-int/2addr v14, v7

    .line 241
    sub-int/2addr v3, v8

    .line 242
    const/4 v8, 0x0

    .line 243
    invoke-direct {v0, v8, v3, v15, v2}, Lhxt;->d(IIZI)F

    .line 244
    .line 245
    .line 246
    move-result v2

    .line 247
    add-float/2addr v2, v4

    .line 248
    iget v3, v0, Lhxt;->k:I

    .line 249
    .line 250
    invoke-virtual {v1}, Landroid/support/v7/widget/RecyclerView;->getWidth()I

    .line 251
    .line 252
    .line 253
    move-result v4

    .line 254
    int-to-float v4, v4

    .line 255
    int-to-float v3, v3

    .line 256
    add-float/2addr v11, v3

    .line 257
    sub-float/2addr v4, v11

    .line 258
    div-float v4, v4, v16

    .line 259
    .line 260
    mul-float/2addr v2, v6

    .line 261
    sub-float/2addr v4, v2

    .line 262
    goto :goto_9

    .line 263
    :cond_f
    const/high16 v16, 0x40000000    # 2.0f

    .line 264
    .line 265
    iget v7, v0, Lhxt;->f:I

    .line 266
    .line 267
    if-eqz v9, :cond_10

    .line 268
    .line 269
    add-int/lit8 v5, v5, 0x1

    .line 270
    .line 271
    add-int/lit8 v3, v7, -0x1

    .line 272
    .line 273
    sub-int v8, v14, v3

    .line 274
    .line 275
    sub-int/2addr v14, v7

    .line 276
    const/4 v7, 0x0

    .line 277
    invoke-direct {v0, v7, v14, v10, v2}, Lhxt;->d(IIZI)F

    .line 278
    .line 279
    .line 280
    move-result v2

    .line 281
    add-float/2addr v2, v4

    .line 282
    iget v4, v0, Lhxt;->k:I

    .line 283
    .line 284
    invoke-virtual {v1}, Landroid/support/v7/widget/RecyclerView;->getWidth()I

    .line 285
    .line 286
    .line 287
    move-result v7

    .line 288
    int-to-float v7, v7

    .line 289
    int-to-float v4, v4

    .line 290
    add-float/2addr v11, v4

    .line 291
    sub-float/2addr v7, v11

    .line 292
    div-float v7, v7, v16

    .line 293
    .line 294
    const/high16 v4, 0x3f800000    # 1.0f

    .line 295
    .line 296
    sub-float/2addr v4, v6

    .line 297
    mul-float/2addr v4, v2

    .line 298
    sub-float v4, v7, v4

    .line 299
    .line 300
    move v7, v3

    .line 301
    move v2, v4

    .line 302
    move v4, v5

    .line 303
    move v5, v8

    .line 304
    goto :goto_a

    .line 305
    :cond_10
    sub-int/2addr v14, v7

    .line 306
    iget v2, v0, Lhxt;->k:I

    .line 307
    .line 308
    invoke-virtual {v1}, Landroid/support/v7/widget/RecyclerView;->getWidth()I

    .line 309
    .line 310
    .line 311
    move-result v3

    .line 312
    int-to-float v3, v3

    .line 313
    int-to-float v2, v2

    .line 314
    add-float/2addr v11, v2

    .line 315
    sub-float/2addr v3, v11

    .line 316
    div-float v4, v3, v16

    .line 317
    .line 318
    :goto_9
    move v2, v4

    .line 319
    move v4, v5

    .line 320
    move v5, v14

    .line 321
    :goto_a
    invoke-virtual {v0, v1, v13}, Lhxt;->l(Landroid/support/v7/widget/RecyclerView;Landroid/view/View;)F

    .line 322
    .line 323
    .line 324
    move-result v3

    .line 325
    move-object/from16 v1, p1

    .line 326
    .line 327
    move v8, v12

    .line 328
    move v11, v15

    .line 329
    invoke-virtual/range {v0 .. v11}, Lhxt;->ac(Landroid/graphics/Canvas;FFIIFIZZZZ)V

    .line 330
    .line 331
    .line 332
    :cond_11
    return-void
.end method

.method protected l(Landroid/support/v7/widget/RecyclerView;Landroid/view/View;)F
    .locals 0

    .line 1
    invoke-virtual {p1}, Landroid/support/v7/widget/RecyclerView;->getHeight()I

    .line 2
    .line 3
    .line 4
    move-result p1

    .line 5
    invoke-virtual {p2}, Landroid/view/View;->getHeight()I

    .line 6
    .line 7
    .line 8
    move-result p2

    .line 9
    add-int/2addr p1, p2

    .line 10
    iget p0, p0, Lhxt;->a:I

    .line 11
    .line 12
    sub-int/2addr p1, p0

    .line 13
    int-to-float p0, p1

    .line 14
    const/high16 p1, 0x40000000    # 2.0f

    .line 15
    .line 16
    div-float/2addr p0, p1

    .line 17
    return p0
.end method
