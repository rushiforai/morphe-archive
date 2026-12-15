.class public final Lhxp;
.super Lhxt;
.source "PG"


# static fields
.field public static final a:Landroid/graphics/Rect;


# instance fields
.field public final b:Landroid/graphics/Rect;

.field public final c:Landroid/graphics/Rect;

.field public final d:Landroid/graphics/Rect;

.field public final e:Landroid/graphics/Rect;

.field public final f:Lhxn;

.field public g:I

.field private final v:I

.field private final w:Landroid/graphics/drawable/Drawable;

.field private final x:Landroid/graphics/drawable/Drawable;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    new-instance v0, Landroid/graphics/Rect;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/4 v2, 0x1

    .line 5
    invoke-direct {v0, v1, v1, v2, v2}, Landroid/graphics/Rect;-><init>(IIII)V

    .line 6
    .line 7
    .line 8
    sput-object v0, Lhxp;->a:Landroid/graphics/Rect;

    .line 9
    .line 10
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Landroid/support/v7/widget/RecyclerView;I)V
    .locals 3

    .line 1
    const/4 v0, 0x1

    .line 2
    invoke-direct {p0, p1, p2, v0, p3}, Lhxt;-><init>(Landroid/content/Context;Landroid/support/v7/widget/RecyclerView;ZI)V

    .line 3
    .line 4
    .line 5
    new-instance p3, Landroid/graphics/Rect;

    .line 6
    .line 7
    invoke-direct {p3}, Landroid/graphics/Rect;-><init>()V

    .line 8
    .line 9
    .line 10
    iput-object p3, p0, Lhxp;->b:Landroid/graphics/Rect;

    .line 11
    .line 12
    new-instance p3, Landroid/graphics/Rect;

    .line 13
    .line 14
    invoke-direct {p3}, Landroid/graphics/Rect;-><init>()V

    .line 15
    .line 16
    .line 17
    iput-object p3, p0, Lhxp;->c:Landroid/graphics/Rect;

    .line 18
    .line 19
    new-instance p3, Landroid/graphics/Rect;

    .line 20
    .line 21
    invoke-direct {p3}, Landroid/graphics/Rect;-><init>()V

    .line 22
    .line 23
    .line 24
    iput-object p3, p0, Lhxp;->d:Landroid/graphics/Rect;

    .line 25
    .line 26
    new-instance p3, Landroid/graphics/Rect;

    .line 27
    .line 28
    invoke-direct {p3}, Landroid/graphics/Rect;-><init>()V

    .line 29
    .line 30
    .line 31
    iput-object p3, p0, Lhxp;->e:Landroid/graphics/Rect;

    .line 32
    .line 33
    const p3, 0x7fffffff

    .line 34
    .line 35
    .line 36
    iput p3, p0, Lhxp;->g:I

    .line 37
    .line 38
    invoke-virtual {p1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 39
    .line 40
    .line 41
    move-result-object p3

    .line 42
    const v1, 0x7f070a44

    .line 43
    .line 44
    .line 45
    invoke-virtual {p3, v1}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 46
    .line 47
    .line 48
    move-result p3

    .line 49
    iput p3, p0, Lhxp;->v:I

    .line 50
    .line 51
    const p3, 0x7f08047c

    .line 52
    .line 53
    .line 54
    invoke-virtual {p1, p3}, Landroid/content/Context;->getDrawable(I)Landroid/graphics/drawable/Drawable;

    .line 55
    .line 56
    .line 57
    move-result-object p3

    .line 58
    iput-object p3, p0, Lhxp;->w:Landroid/graphics/drawable/Drawable;

    .line 59
    .line 60
    const p3, 0x7f08047d

    .line 61
    .line 62
    .line 63
    invoke-virtual {p1, p3}, Landroid/content/Context;->getDrawable(I)Landroid/graphics/drawable/Drawable;

    .line 64
    .line 65
    .line 66
    move-result-object p1

    .line 67
    iput-object p1, p0, Lhxp;->x:Landroid/graphics/drawable/Drawable;

    .line 68
    .line 69
    new-instance p1, Lhxn;

    .line 70
    .line 71
    iget-object p3, p0, Lhxp;->q:Landroid/support/v7/widget/RecyclerView;

    .line 72
    .line 73
    invoke-direct {p1, p0, p3}, Lhxn;-><init>(Lhxp;Landroid/view/View;)V

    .line 74
    .line 75
    .line 76
    iput-object p1, p0, Lhxp;->f:Lhxn;

    .line 77
    .line 78
    iget-object p3, p0, Lhxp;->q:Landroid/support/v7/widget/RecyclerView;

    .line 79
    .line 80
    new-instance v1, Lhxo;

    .line 81
    .line 82
    iget-object v2, p0, Lhxp;->q:Landroid/support/v7/widget/RecyclerView;

    .line 83
    .line 84
    invoke-direct {v1, v2, p1}, Lhxo;-><init>(Landroid/support/v7/widget/RecyclerView;Lbsa;)V

    .line 85
    .line 86
    .line 87
    invoke-static {p3, v1}, Lboz;->q(Landroid/view/View;Lbnb;)V

    .line 88
    .line 89
    .line 90
    iget-object p1, p0, Lhxp;->q:Landroid/support/v7/widget/RecyclerView;

    .line 91
    .line 92
    new-instance p3, Lprs;

    .line 93
    .line 94
    invoke-direct {p3, p0, v0}, Lprs;-><init>(Ljava/lang/Object;I)V

    .line 95
    .line 96
    .line 97
    invoke-virtual {p1, p3}, Landroid/support/v7/widget/RecyclerView;->setOnHoverListener(Landroid/view/View$OnHoverListener;)V

    .line 98
    .line 99
    .line 100
    iget-object p1, p0, Lhxp;->q:Landroid/support/v7/widget/RecyclerView;

    .line 101
    .line 102
    new-instance p3, Lhxm;

    .line 103
    .line 104
    invoke-direct {p3, p0, p2}, Lhxm;-><init>(Lhxp;Landroid/support/v7/widget/RecyclerView;)V

    .line 105
    .line 106
    .line 107
    invoke-virtual {p1, p3}, Landroid/support/v7/widget/RecyclerView;->is(Lkh;)V

    .line 108
    .line 109
    .line 110
    return-void
.end method

.method private final ag(I)I
    .locals 6

    .line 1
    const/4 v0, 0x0

    .line 2
    const/4 v1, 0x1

    .line 3
    if-le p1, v1, :cond_0

    .line 4
    .line 5
    iget v2, p0, Lhxp;->g:I

    .line 6
    .line 7
    if-lez v2, :cond_0

    .line 8
    .line 9
    const v3, 0x7fffffff

    .line 10
    .line 11
    .line 12
    if-eq v2, v3, :cond_1

    .line 13
    .line 14
    iget v3, p0, Lhxp;->v:I

    .line 15
    .line 16
    iget v4, p0, Lhxp;->o:F

    .line 17
    .line 18
    iget v5, p0, Lhxp;->k:I

    .line 19
    .line 20
    int-to-float v2, v2

    .line 21
    shl-int/2addr v3, v1

    .line 22
    int-to-float v1, v3

    .line 23
    add-float v3, v4, v4

    .line 24
    .line 25
    add-float/2addr v1, v3

    .line 26
    sub-float/2addr v2, v1

    .line 27
    int-to-float v1, v5

    .line 28
    cmpg-float v3, v2, v1

    .line 29
    .line 30
    if-ltz v3, :cond_0

    .line 31
    .line 32
    sub-float/2addr v2, v1

    .line 33
    iget p0, p0, Lhxp;->j:I

    .line 34
    .line 35
    int-to-float p0, p0

    .line 36
    add-float/2addr p0, v4

    .line 37
    div-float/2addr v2, p0

    .line 38
    const/high16 p0, 0x3f800000    # 1.0f

    .line 39
    .line 40
    add-float/2addr v2, p0

    .line 41
    float-to-int p0, v2

    .line 42
    invoke-static {p1, p0}, Ljava/lang/Math;->min(II)I

    .line 43
    .line 44
    .line 45
    move-result p1

    .line 46
    goto :goto_0

    .line 47
    :cond_0
    move p1, v0

    .line 48
    :cond_1
    :goto_0
    return p1
.end method


# virtual methods
.method public final d()V
    .locals 1

    .line 1
    iget-object v0, p0, Lhxp;->b:Landroid/graphics/Rect;

    .line 2
    .line 3
    invoke-virtual {v0}, Landroid/graphics/Rect;->setEmpty()V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Lhxp;->c:Landroid/graphics/Rect;

    .line 7
    .line 8
    invoke-virtual {v0}, Landroid/graphics/Rect;->setEmpty()V

    .line 9
    .line 10
    .line 11
    iget-object v0, p0, Lhxp;->d:Landroid/graphics/Rect;

    .line 12
    .line 13
    invoke-virtual {v0}, Landroid/graphics/Rect;->setEmpty()V

    .line 14
    .line 15
    .line 16
    iget-object p0, p0, Lhxp;->e:Landroid/graphics/Rect;

    .line 17
    .line 18
    invoke-virtual {p0}, Landroid/graphics/Rect;->setEmpty()V

    .line 19
    .line 20
    .line 21
    return-void
.end method

.method public final e(I)V
    .locals 1

    .line 1
    iput p1, p0, Lhxt;->s:I

    .line 2
    .line 3
    iget-object p0, p0, Lhxp;->f:Lhxn;

    .line 4
    .line 5
    const/4 p1, -0x1

    .line 6
    const/4 v0, 0x1

    .line 7
    invoke-virtual {p0, p1, v0}, Lbsa;->n(II)V

    .line 8
    .line 9
    .line 10
    return-void
.end method

.method public final f()Z
    .locals 1

    .line 1
    iget-object v0, p0, Lhxp;->q:Landroid/support/v7/widget/RecyclerView;

    .line 2
    .line 3
    iget-object v0, v0, Landroid/support/v7/widget/RecyclerView;->k:Ljx;

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {v0}, Ljx;->gJ()I

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    invoke-direct {p0, v0}, Lhxp;->ag(I)I

    .line 12
    .line 13
    .line 14
    move-result p0

    .line 15
    if-lez p0, :cond_0

    .line 16
    .line 17
    const/4 p0, 0x1

    .line 18
    goto :goto_0

    .line 19
    :cond_0
    const/4 p0, 0x0

    .line 20
    :goto_0
    return p0
.end method

.method public final g()Z
    .locals 1

    .line 1
    iget-object v0, p0, Lhxp;->q:Landroid/support/v7/widget/RecyclerView;

    .line 2
    .line 3
    iget-object v0, v0, Landroid/support/v7/widget/RecyclerView;->k:Ljx;

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    iget p0, p0, Lhxp;->s:I

    .line 8
    .line 9
    invoke-virtual {v0}, Ljx;->gJ()I

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    add-int/lit8 v0, v0, -0x1

    .line 14
    .line 15
    if-ge p0, v0, :cond_0

    .line 16
    .line 17
    const/4 p0, 0x1

    .line 18
    goto :goto_0

    .line 19
    :cond_0
    const/4 p0, 0x0

    .line 20
    :goto_0
    return p0
.end method

.method public final h()Z
    .locals 0

    .line 1
    iget p0, p0, Lhxp;->s:I

    .line 2
    .line 3
    if-lez p0, :cond_0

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

.method public final i()Z
    .locals 3

    .line 1
    invoke-virtual {p0}, Lhxp;->g()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    const/4 p0, 0x0

    .line 8
    goto :goto_0

    .line 9
    :cond_0
    iget-object v0, p0, Lhxp;->f:Lhxn;

    .line 10
    .line 11
    const/4 v1, 0x2

    .line 12
    const/4 v2, 0x1

    .line 13
    invoke-virtual {v0, v1, v2}, Lbsa;->y(II)V

    .line 14
    .line 15
    .line 16
    iget-object v0, p0, Lhxp;->q:Landroid/support/v7/widget/RecyclerView;

    .line 17
    .line 18
    iget p0, p0, Lhxp;->s:I

    .line 19
    .line 20
    add-int/2addr p0, v2

    .line 21
    invoke-virtual {v0, p0}, Landroid/support/v7/widget/RecyclerView;->ak(I)V

    .line 22
    .line 23
    .line 24
    move p0, v2

    .line 25
    :goto_0
    return p0
.end method

.method public final j(Landroid/graphics/Canvas;Landroid/support/v7/widget/RecyclerView;)V
    .locals 20

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    move-object/from16 v2, p2

    .line 6
    .line 7
    iget-object v3, v2, Landroid/support/v7/widget/RecyclerView;->k:Ljx;

    .line 8
    .line 9
    if-nez v3, :cond_0

    .line 10
    .line 11
    invoke-virtual {v0}, Lhxp;->d()V

    .line 12
    .line 13
    .line 14
    return-void

    .line 15
    :cond_0
    invoke-virtual {v3}, Ljx;->gJ()I

    .line 16
    .line 17
    .line 18
    move-result v12

    .line 19
    invoke-direct {v0, v12}, Lhxp;->ag(I)I

    .line 20
    .line 21
    .line 22
    move-result v4

    .line 23
    if-gtz v4, :cond_1

    .line 24
    .line 25
    invoke-virtual {v0}, Lhxp;->d()V

    .line 26
    .line 27
    .line 28
    return-void

    .line 29
    :cond_1
    iget-object v3, v2, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 30
    .line 31
    check-cast v3, Landroid/support/v7/widget/LinearLayoutManager;

    .line 32
    .line 33
    if-nez v3, :cond_2

    .line 34
    .line 35
    invoke-virtual {v0}, Lhxp;->d()V

    .line 36
    .line 37
    .line 38
    return-void

    .line 39
    :cond_2
    iget v5, v0, Lhxp;->s:I

    .line 40
    .line 41
    invoke-virtual {v3, v5}, Lkd;->Z(I)Landroid/view/View;

    .line 42
    .line 43
    .line 44
    move-result-object v5

    .line 45
    const/4 v13, -0x1

    .line 46
    if-nez v5, :cond_4

    .line 47
    .line 48
    invoke-virtual {v3}, Landroid/support/v7/widget/LinearLayoutManager;->P()I

    .line 49
    .line 50
    .line 51
    move-result v5

    .line 52
    iput v5, v0, Lhxp;->s:I

    .line 53
    .line 54
    if-ne v5, v13, :cond_3

    .line 55
    .line 56
    invoke-virtual {v0}, Lhxp;->d()V

    .line 57
    .line 58
    .line 59
    return-void

    .line 60
    :cond_3
    invoke-virtual {v3, v5}, Lkd;->Z(I)Landroid/view/View;

    .line 61
    .line 62
    .line 63
    move-result-object v5

    .line 64
    if-nez v5, :cond_4

    .line 65
    .line 66
    invoke-virtual {v0}, Lhxp;->d()V

    .line 67
    .line 68
    .line 69
    return-void

    .line 70
    :cond_4
    iget v3, v0, Lhxp;->s:I

    .line 71
    .line 72
    if-gt v3, v4, :cond_5

    .line 73
    .line 74
    const/4 v3, 0x0

    .line 75
    goto :goto_0

    .line 76
    :cond_5
    sub-int/2addr v3, v4

    .line 77
    :goto_0
    add-int/lit8 v6, v4, -0x1

    .line 78
    .line 79
    iget v7, v0, Lhxp;->j:I

    .line 80
    .line 81
    iget v14, v0, Lhxp;->o:F

    .line 82
    .line 83
    iget v8, v0, Lhxp;->k:I

    .line 84
    .line 85
    iget v9, v0, Lhxp;->v:I

    .line 86
    .line 87
    invoke-virtual {v2}, Landroid/support/v7/widget/RecyclerView;->getWidth()I

    .line 88
    .line 89
    .line 90
    move-result v10

    .line 91
    int-to-float v10, v10

    .line 92
    invoke-virtual {v0, v2, v5}, Lhxt;->l(Landroid/support/v7/widget/RecyclerView;Landroid/view/View;)F

    .line 93
    .line 94
    .line 95
    move-result v2

    .line 96
    invoke-virtual {v5}, Landroid/view/View;->getLeft()I

    .line 97
    .line 98
    .line 99
    move-result v11

    .line 100
    invoke-virtual {v5}, Landroid/view/View;->getWidth()I

    .line 101
    .line 102
    .line 103
    move-result v5

    .line 104
    iget-object v15, v0, Lhxp;->p:Landroid/view/animation/Interpolator;

    .line 105
    .line 106
    invoke-static {v11}, Ljava/lang/Math;->abs(I)I

    .line 107
    .line 108
    .line 109
    move-result v11

    .line 110
    int-to-float v11, v11

    .line 111
    int-to-float v5, v5

    .line 112
    move/from16 v16, v13

    .line 113
    .line 114
    iget-object v13, v0, Lhxp;->w:Landroid/graphics/drawable/Drawable;

    .line 115
    .line 116
    move/from16 p2, v2

    .line 117
    .line 118
    shl-int/lit8 v2, v9, 0x1

    .line 119
    .line 120
    int-to-float v2, v2

    .line 121
    add-float v17, v14, v14

    .line 122
    .line 123
    add-float v2, v2, v17

    .line 124
    .line 125
    int-to-float v7, v7

    .line 126
    move/from16 v17, v2

    .line 127
    .line 128
    int-to-float v2, v6

    .line 129
    add-float/2addr v7, v14

    .line 130
    mul-float/2addr v2, v7

    .line 131
    int-to-float v7, v8

    .line 132
    add-float v18, v2, v7

    .line 133
    .line 134
    add-float v2, v17, v18

    .line 135
    .line 136
    sub-float/2addr v10, v2

    .line 137
    const/high16 v17, 0x40000000    # 2.0f

    .line 138
    .line 139
    div-float v10, v10, v17

    .line 140
    .line 141
    int-to-float v2, v9

    .line 142
    add-float v7, v10, v2

    .line 143
    .line 144
    div-float/2addr v11, v5

    .line 145
    invoke-interface {v15, v11}, Landroid/view/animation/Interpolator;->getInterpolation(F)F

    .line 146
    .line 147
    .line 148
    move-result v5

    .line 149
    if-eqz v13, :cond_7

    .line 150
    .line 151
    div-float v8, v2, v17

    .line 152
    .line 153
    sub-float v9, p2, v8

    .line 154
    .line 155
    add-float v8, p2, v8

    .line 156
    .line 157
    invoke-virtual {v13}, Landroid/graphics/drawable/Drawable;->mutate()Landroid/graphics/drawable/Drawable;

    .line 158
    .line 159
    .line 160
    move-result-object v11

    .line 161
    iget v15, v0, Lhxp;->s:I

    .line 162
    .line 163
    if-nez v15, :cond_6

    .line 164
    .line 165
    iget v15, v0, Lhxp;->i:I

    .line 166
    .line 167
    goto :goto_1

    .line 168
    :cond_6
    iget v15, v0, Lhxp;->h:I

    .line 169
    .line 170
    :goto_1
    float-to-int v8, v8

    .line 171
    float-to-int v9, v9

    .line 172
    move/from16 v19, v2

    .line 173
    .line 174
    sget-object v2, Landroid/graphics/PorterDuff$Mode;->SRC_IN:Landroid/graphics/PorterDuff$Mode;

    .line 175
    .line 176
    invoke-virtual {v11, v15, v2}, Landroid/graphics/drawable/Drawable;->setColorFilter(ILandroid/graphics/PorterDuff$Mode;)V

    .line 177
    .line 178
    .line 179
    float-to-int v2, v10

    .line 180
    float-to-int v10, v7

    .line 181
    invoke-virtual {v13, v2, v9, v10, v8}, Landroid/graphics/drawable/Drawable;->setBounds(IIII)V

    .line 182
    .line 183
    .line 184
    invoke-virtual {v13, v1}, Landroid/graphics/drawable/Drawable;->draw(Landroid/graphics/Canvas;)V

    .line 185
    .line 186
    .line 187
    iget-object v2, v0, Lhxp;->b:Landroid/graphics/Rect;

    .line 188
    .line 189
    invoke-virtual {v13}, Landroid/graphics/drawable/Drawable;->getBounds()Landroid/graphics/Rect;

    .line 190
    .line 191
    .line 192
    move-result-object v8

    .line 193
    invoke-virtual {v2, v8}, Landroid/graphics/Rect;->set(Landroid/graphics/Rect;)V

    .line 194
    .line 195
    .line 196
    iget-object v8, v0, Lhxp;->d:Landroid/graphics/Rect;

    .line 197
    .line 198
    invoke-virtual {v8, v2}, Landroid/graphics/Rect;->set(Landroid/graphics/Rect;)V

    .line 199
    .line 200
    .line 201
    invoke-virtual {v8}, Landroid/graphics/Rect;->isEmpty()Z

    .line 202
    .line 203
    .line 204
    move-result v2

    .line 205
    if-nez v2, :cond_8

    .line 206
    .line 207
    const/16 v2, -0x1e

    .line 208
    .line 209
    invoke-virtual {v8, v2, v2}, Landroid/graphics/Rect;->inset(II)V

    .line 210
    .line 211
    .line 212
    goto :goto_2

    .line 213
    :cond_7
    move/from16 v19, v2

    .line 214
    .line 215
    :cond_8
    :goto_2
    add-float v2, v7, v14

    .line 216
    .line 217
    iget v13, v0, Lhxp;->s:I

    .line 218
    .line 219
    sub-int v3, v13, v3

    .line 220
    .line 221
    invoke-static {v3, v6}, Ljava/lang/Math;->min(II)I

    .line 222
    .line 223
    .line 224
    move-result v3

    .line 225
    iput v3, v0, Lhxp;->s:I

    .line 226
    .line 227
    const/4 v9, 0x0

    .line 228
    iget-boolean v10, v0, Lhxt;->r:Z

    .line 229
    .line 230
    const/4 v7, 0x0

    .line 231
    const/4 v8, 0x0

    .line 232
    move v11, v10

    .line 233
    move v6, v5

    .line 234
    move v5, v3

    .line 235
    move/from16 v3, p2

    .line 236
    .line 237
    invoke-virtual/range {v0 .. v11}, Lhxt;->ac(Landroid/graphics/Canvas;FFIIFIZZZZ)V

    .line 238
    .line 239
    .line 240
    iput v13, v0, Lhxp;->s:I

    .line 241
    .line 242
    iget-object v4, v0, Lhxp;->x:Landroid/graphics/drawable/Drawable;

    .line 243
    .line 244
    if-eqz v4, :cond_a

    .line 245
    .line 246
    add-float v2, v2, v18

    .line 247
    .line 248
    add-float/2addr v2, v14

    .line 249
    div-float v5, v19, v17

    .line 250
    .line 251
    sub-float v6, v3, v5

    .line 252
    .line 253
    add-float/2addr v3, v5

    .line 254
    invoke-virtual {v4}, Landroid/graphics/drawable/Drawable;->mutate()Landroid/graphics/drawable/Drawable;

    .line 255
    .line 256
    .line 257
    move-result-object v5

    .line 258
    iget v7, v0, Lhxp;->s:I

    .line 259
    .line 260
    add-int/lit8 v12, v12, -0x1

    .line 261
    .line 262
    if-ne v7, v12, :cond_9

    .line 263
    .line 264
    iget v7, v0, Lhxp;->i:I

    .line 265
    .line 266
    goto :goto_3

    .line 267
    :cond_9
    iget v7, v0, Lhxp;->h:I

    .line 268
    .line 269
    :goto_3
    float-to-int v3, v3

    .line 270
    float-to-int v6, v6

    .line 271
    sget-object v8, Landroid/graphics/PorterDuff$Mode;->SRC_IN:Landroid/graphics/PorterDuff$Mode;

    .line 272
    .line 273
    invoke-virtual {v5, v7, v8}, Landroid/graphics/drawable/Drawable;->setColorFilter(ILandroid/graphics/PorterDuff$Mode;)V

    .line 274
    .line 275
    .line 276
    float-to-int v5, v2

    .line 277
    add-float v2, v2, v19

    .line 278
    .line 279
    float-to-int v2, v2

    .line 280
    invoke-virtual {v4, v5, v6, v2, v3}, Landroid/graphics/drawable/Drawable;->setBounds(IIII)V

    .line 281
    .line 282
    .line 283
    invoke-virtual {v4, v1}, Landroid/graphics/drawable/Drawable;->draw(Landroid/graphics/Canvas;)V

    .line 284
    .line 285
    .line 286
    iget-object v1, v0, Lhxp;->c:Landroid/graphics/Rect;

    .line 287
    .line 288
    invoke-virtual {v4}, Landroid/graphics/drawable/Drawable;->getBounds()Landroid/graphics/Rect;

    .line 289
    .line 290
    .line 291
    move-result-object v2

    .line 292
    invoke-virtual {v1, v2}, Landroid/graphics/Rect;->set(Landroid/graphics/Rect;)V

    .line 293
    .line 294
    .line 295
    iget-object v0, v0, Lhxp;->e:Landroid/graphics/Rect;

    .line 296
    .line 297
    invoke-virtual {v0, v1}, Landroid/graphics/Rect;->set(Landroid/graphics/Rect;)V

    .line 298
    .line 299
    .line 300
    invoke-virtual {v0}, Landroid/graphics/Rect;->isEmpty()Z

    .line 301
    .line 302
    .line 303
    move-result v1

    .line 304
    if-nez v1, :cond_a

    .line 305
    .line 306
    const/16 v2, -0x1e

    .line 307
    .line 308
    invoke-virtual {v0, v2, v2}, Landroid/graphics/Rect;->inset(II)V

    .line 309
    .line 310
    .line 311
    :cond_a
    return-void
.end method

.method public final k()Z
    .locals 2

    .line 1
    invoke-virtual {p0}, Lhxp;->h()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    const/4 p0, 0x0

    .line 8
    goto :goto_0

    .line 9
    :cond_0
    iget-object v0, p0, Lhxp;->f:Lhxn;

    .line 10
    .line 11
    const/4 v1, 0x1

    .line 12
    invoke-virtual {v0, v1, v1}, Lbsa;->y(II)V

    .line 13
    .line 14
    .line 15
    iget-object v0, p0, Lhxp;->q:Landroid/support/v7/widget/RecyclerView;

    .line 16
    .line 17
    iget p0, p0, Lhxp;->s:I

    .line 18
    .line 19
    add-int/lit8 p0, p0, -0x1

    .line 20
    .line 21
    invoke-virtual {v0, p0}, Landroid/support/v7/widget/RecyclerView;->ak(I)V

    .line 22
    .line 23
    .line 24
    move p0, v1

    .line 25
    :goto_0
    return p0
.end method
