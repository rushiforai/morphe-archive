.class public Lcql;
.super Landroid/view/ViewGroup;
.source "PG"


# static fields
.field static final a:[I

.field private static final h:Ljava/util/Comparator;

.field private static final i:Landroid/view/animation/Interpolator;


# instance fields
.field private A:I

.field private final B:Z

.field private C:F

.field private D:F

.field private E:F

.field private F:F

.field private G:I

.field private H:Landroid/view/VelocityTracker;

.field private I:I

.field private J:I

.field private K:I

.field private L:I

.field private M:Z

.field private N:Z

.field private O:I

.field private final P:Ljava/lang/Runnable;

.field private Q:I

.field public b:Lcqb;

.field public c:I

.field public d:I

.field public e:Landroid/widget/EdgeEffect;

.field public f:Landroid/widget/EdgeEffect;

.field public g:Ljava/util/List;

.field private j:I

.field private final k:Ljava/util/ArrayList;

.field private final l:Lcqe;

.field private final m:Landroid/graphics/Rect;

.field private n:I

.field private o:Landroid/widget/Scroller;

.field private p:Z

.field private q:Lcqi;

.field private r:F

.field private s:F

.field private t:Z

.field private u:Z

.field private v:Z

.field private w:Z

.field private x:Z

.field private y:I

.field private z:I


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const v0, 0x10100b3

    .line 2
    .line 3
    .line 4
    filled-new-array {v0}, [I

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    sput-object v0, Lcql;->a:[I

    .line 9
    .line 10
    new-instance v0, Lix;

    .line 11
    .line 12
    const/4 v1, 0x5

    .line 13
    invoke-direct {v0, v1}, Lix;-><init>(I)V

    .line 14
    .line 15
    .line 16
    sput-object v0, Lcql;->h:Ljava/util/Comparator;

    .line 17
    .line 18
    new-instance v0, Lbsb;

    .line 19
    .line 20
    const/4 v1, 0x3

    .line 21
    invoke-direct {v0, v1}, Lbsb;-><init>(I)V

    .line 22
    .line 23
    .line 24
    sput-object v0, Lcql;->i:Landroid/view/animation/Interpolator;

    .line 25
    .line 26
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;)V
    .locals 3

    .line 1
    invoke-direct {p0, p1}, Landroid/view/ViewGroup;-><init>(Landroid/content/Context;)V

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
    iput-object v0, p0, Lcql;->k:Ljava/util/ArrayList;

    .line 10
    .line 11
    new-instance v0, Lcqe;

    .line 12
    .line 13
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 14
    .line 15
    .line 16
    iput-object v0, p0, Lcql;->l:Lcqe;

    .line 17
    .line 18
    new-instance v0, Landroid/graphics/Rect;

    .line 19
    .line 20
    invoke-direct {v0}, Landroid/graphics/Rect;-><init>()V

    .line 21
    .line 22
    .line 23
    iput-object v0, p0, Lcql;->m:Landroid/graphics/Rect;

    .line 24
    .line 25
    const/4 v0, -0x1

    .line 26
    iput v0, p0, Lcql;->n:I

    .line 27
    .line 28
    const v1, -0x800001

    .line 29
    .line 30
    .line 31
    iput v1, p0, Lcql;->r:F

    .line 32
    .line 33
    const v1, 0x7f7fffff    # Float.MAX_VALUE

    .line 34
    .line 35
    .line 36
    iput v1, p0, Lcql;->s:F

    .line 37
    .line 38
    const/4 v1, 0x1

    .line 39
    iput v1, p0, Lcql;->d:I

    .line 40
    .line 41
    iput-boolean v1, p0, Lcql;->B:Z

    .line 42
    .line 43
    iput v0, p0, Lcql;->G:I

    .line 44
    .line 45
    iput-boolean v1, p0, Lcql;->M:Z

    .line 46
    .line 47
    new-instance v0, Lbzi;

    .line 48
    .line 49
    const/16 v1, 0xa

    .line 50
    .line 51
    const/4 v2, 0x0

    .line 52
    invoke-direct {v0, p0, v1, v2}, Lbzi;-><init>(Ljava/lang/Object;I[B)V

    .line 53
    .line 54
    .line 55
    iput-object v0, p0, Lcql;->P:Ljava/lang/Runnable;

    .line 56
    .line 57
    const/4 v0, 0x0

    .line 58
    iput v0, p0, Lcql;->Q:I

    .line 59
    .line 60
    invoke-virtual {p0, p1}, Lcql;->hL(Landroid/content/Context;)V

    .line 61
    .line 62
    .line 63
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Landroid/util/AttributeSet;)V
    .locals 2

    .line 64
    invoke-direct {p0, p1, p2}, Landroid/view/ViewGroup;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;)V

    new-instance p2, Ljava/util/ArrayList;

    .line 65
    invoke-direct {p2}, Ljava/util/ArrayList;-><init>()V

    iput-object p2, p0, Lcql;->k:Ljava/util/ArrayList;

    new-instance p2, Lcqe;

    invoke-direct {p2}, Ljava/lang/Object;-><init>()V

    iput-object p2, p0, Lcql;->l:Lcqe;

    new-instance p2, Landroid/graphics/Rect;

    .line 66
    invoke-direct {p2}, Landroid/graphics/Rect;-><init>()V

    iput-object p2, p0, Lcql;->m:Landroid/graphics/Rect;

    const/4 p2, -0x1

    iput p2, p0, Lcql;->n:I

    const v0, -0x800001

    iput v0, p0, Lcql;->r:F

    const v0, 0x7f7fffff    # Float.MAX_VALUE

    iput v0, p0, Lcql;->s:F

    const/4 v0, 0x1

    iput v0, p0, Lcql;->d:I

    iput-boolean v0, p0, Lcql;->B:Z

    iput p2, p0, Lcql;->G:I

    iput-boolean v0, p0, Lcql;->M:Z

    new-instance p2, Lbzi;

    const/16 v0, 0xa

    const/4 v1, 0x0

    invoke-direct {p2, p0, v0, v1}, Lbzi;-><init>(Ljava/lang/Object;I[B)V

    iput-object p2, p0, Lcql;->P:Ljava/lang/Runnable;

    const/4 p2, 0x0

    iput p2, p0, Lcql;->Q:I

    .line 67
    invoke-virtual {p0, p1}, Lcql;->hL(Landroid/content/Context;)V

    return-void
.end method

.method private final A(IZIZ)V
    .locals 11

    .line 1
    invoke-virtual {p0, p1}, Lcql;->d(I)Lcqe;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const/4 v1, 0x0

    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    invoke-direct {p0}, Lcql;->u()I

    .line 9
    .line 10
    .line 11
    move-result v2

    .line 12
    int-to-float v2, v2

    .line 13
    iget v3, p0, Lcql;->r:F

    .line 14
    .line 15
    iget v0, v0, Lcqe;->e:F

    .line 16
    .line 17
    iget v4, p0, Lcql;->s:F

    .line 18
    .line 19
    invoke-static {v0, v4}, Ljava/lang/Math;->min(FF)F

    .line 20
    .line 21
    .line 22
    move-result v0

    .line 23
    invoke-static {v3, v0}, Ljava/lang/Math;->max(FF)F

    .line 24
    .line 25
    .line 26
    move-result v0

    .line 27
    mul-float/2addr v2, v0

    .line 28
    float-to-int v0, v2

    .line 29
    goto :goto_0

    .line 30
    :cond_0
    move v0, v1

    .line 31
    :goto_0
    if-eqz p2, :cond_7

    .line 32
    .line 33
    invoke-virtual {p0}, Lcql;->getChildCount()I

    .line 34
    .line 35
    .line 36
    move-result p2

    .line 37
    if-nez p2, :cond_1

    .line 38
    .line 39
    invoke-direct {p0, v1}, Lcql;->B(Z)V

    .line 40
    .line 41
    .line 42
    goto/16 :goto_5

    .line 43
    .line 44
    :cond_1
    iget-object p2, p0, Lcql;->o:Landroid/widget/Scroller;

    .line 45
    .line 46
    if-eqz p2, :cond_3

    .line 47
    .line 48
    invoke-virtual {p2}, Landroid/widget/Scroller;->isFinished()Z

    .line 49
    .line 50
    .line 51
    move-result p2

    .line 52
    if-nez p2, :cond_3

    .line 53
    .line 54
    iget-boolean p2, p0, Lcql;->p:Z

    .line 55
    .line 56
    iget-object v2, p0, Lcql;->o:Landroid/widget/Scroller;

    .line 57
    .line 58
    if-eqz p2, :cond_2

    .line 59
    .line 60
    invoke-virtual {v2}, Landroid/widget/Scroller;->getCurrX()I

    .line 61
    .line 62
    .line 63
    move-result p2

    .line 64
    goto :goto_1

    .line 65
    :cond_2
    invoke-virtual {v2}, Landroid/widget/Scroller;->getStartX()I

    .line 66
    .line 67
    .line 68
    move-result p2

    .line 69
    :goto_1
    iget-object v2, p0, Lcql;->o:Landroid/widget/Scroller;

    .line 70
    .line 71
    invoke-virtual {v2}, Landroid/widget/Scroller;->abortAnimation()V

    .line 72
    .line 73
    .line 74
    invoke-direct {p0, v1}, Lcql;->B(Z)V

    .line 75
    .line 76
    .line 77
    goto :goto_2

    .line 78
    :cond_3
    invoke-virtual {p0}, Lcql;->getScrollX()I

    .line 79
    .line 80
    .line 81
    move-result p2

    .line 82
    :goto_2
    move v3, p2

    .line 83
    invoke-virtual {p0}, Lcql;->getScrollY()I

    .line 84
    .line 85
    .line 86
    move-result v4

    .line 87
    sub-int/2addr v0, v3

    .line 88
    neg-int v6, v4

    .line 89
    if-nez v0, :cond_5

    .line 90
    .line 91
    if-nez v6, :cond_4

    .line 92
    .line 93
    invoke-direct {p0, v1}, Lcql;->x(Z)V

    .line 94
    .line 95
    .line 96
    invoke-virtual {p0}, Lcql;->i()V

    .line 97
    .line 98
    .line 99
    invoke-virtual {p0, v1}, Lcql;->hJ(I)V

    .line 100
    .line 101
    .line 102
    goto :goto_5

    .line 103
    :cond_4
    move v5, v1

    .line 104
    goto :goto_3

    .line 105
    :cond_5
    move v5, v0

    .line 106
    :goto_3
    const/4 p2, 0x1

    .line 107
    invoke-direct {p0, p2}, Lcql;->B(Z)V

    .line 108
    .line 109
    .line 110
    const/4 p2, 0x2

    .line 111
    invoke-virtual {p0, p2}, Lcql;->hJ(I)V

    .line 112
    .line 113
    .line 114
    invoke-direct {p0}, Lcql;->u()I

    .line 115
    .line 116
    .line 117
    move-result v0

    .line 118
    div-int/lit8 v2, v0, 0x2

    .line 119
    .line 120
    invoke-static {v5}, Ljava/lang/Math;->abs(I)I

    .line 121
    .line 122
    .line 123
    move-result v7

    .line 124
    int-to-float v7, v7

    .line 125
    int-to-float v0, v0

    .line 126
    div-float/2addr v7, v0

    .line 127
    const/high16 v8, 0x3f800000    # 1.0f

    .line 128
    .line 129
    invoke-static {v8, v7}, Ljava/lang/Math;->min(FF)F

    .line 130
    .line 131
    .line 132
    move-result v7

    .line 133
    const/high16 v9, -0x41000000    # -0.5f

    .line 134
    .line 135
    add-float/2addr v7, v9

    .line 136
    const v9, 0x3ef1463b

    .line 137
    .line 138
    .line 139
    mul-float/2addr v7, v9

    .line 140
    float-to-double v9, v7

    .line 141
    invoke-static {v9, v10}, Ljava/lang/Math;->sin(D)D

    .line 142
    .line 143
    .line 144
    move-result-wide v9

    .line 145
    double-to-float v7, v9

    .line 146
    invoke-static {p3}, Ljava/lang/Math;->abs(I)I

    .line 147
    .line 148
    .line 149
    move-result p3

    .line 150
    if-lez p3, :cond_6

    .line 151
    .line 152
    int-to-float v0, v2

    .line 153
    mul-float/2addr v7, v0

    .line 154
    add-float/2addr v0, v7

    .line 155
    int-to-float p3, p3

    .line 156
    div-float/2addr v0, p3

    .line 157
    invoke-static {v0}, Ljava/lang/Math;->abs(F)F

    .line 158
    .line 159
    .line 160
    move-result p3

    .line 161
    const/high16 v0, 0x447a0000    # 1000.0f

    .line 162
    .line 163
    mul-float/2addr p3, v0

    .line 164
    invoke-static {p3}, Ljava/lang/Math;->round(F)I

    .line 165
    .line 166
    .line 167
    move-result p3

    .line 168
    shl-int/2addr p3, p2

    .line 169
    goto :goto_4

    .line 170
    :cond_6
    invoke-static {v5}, Ljava/lang/Math;->abs(I)I

    .line 171
    .line 172
    .line 173
    move-result p2

    .line 174
    int-to-float p2, p2

    .line 175
    const/4 p3, 0x0

    .line 176
    add-float/2addr v0, p3

    .line 177
    div-float/2addr p2, v0

    .line 178
    add-float/2addr p2, v8

    .line 179
    const/high16 p3, 0x42c80000    # 100.0f

    .line 180
    .line 181
    mul-float/2addr p2, p3

    .line 182
    float-to-int p3, p2

    .line 183
    :goto_4
    const/16 p2, 0x258

    .line 184
    .line 185
    invoke-static {p3, p2}, Ljava/lang/Math;->min(II)I

    .line 186
    .line 187
    .line 188
    move-result v7

    .line 189
    iput-boolean v1, p0, Lcql;->p:Z

    .line 190
    .line 191
    iget-object v2, p0, Lcql;->o:Landroid/widget/Scroller;

    .line 192
    .line 193
    invoke-virtual/range {v2 .. v7}, Landroid/widget/Scroller;->startScroll(IIIII)V

    .line 194
    .line 195
    .line 196
    invoke-virtual {p0}, Lcql;->postInvalidateOnAnimation()V

    .line 197
    .line 198
    .line 199
    :goto_5
    if-eqz p4, :cond_9

    .line 200
    .line 201
    invoke-direct {p0, p1}, Lcql;->y(I)V

    .line 202
    .line 203
    .line 204
    goto :goto_6

    .line 205
    :cond_7
    if-eqz p4, :cond_8

    .line 206
    .line 207
    invoke-direct {p0, p1}, Lcql;->y(I)V

    .line 208
    .line 209
    .line 210
    :cond_8
    invoke-direct {p0, v1}, Lcql;->x(Z)V

    .line 211
    .line 212
    .line 213
    invoke-virtual {p0, v0, v1}, Lcql;->scrollTo(II)V

    .line 214
    .line 215
    .line 216
    invoke-direct {p0, v0}, Lcql;->C(I)Z

    .line 217
    .line 218
    .line 219
    :cond_9
    :goto_6
    return-void
.end method

.method private final B(Z)V
    .locals 1

    .line 1
    iget-boolean v0, p0, Lcql;->u:Z

    .line 2
    .line 3
    if-eq v0, p1, :cond_0

    .line 4
    .line 5
    iput-boolean p1, p0, Lcql;->u:Z

    .line 6
    .line 7
    :cond_0
    return-void
.end method

.method private final C(I)Z
    .locals 7

    .line 1
    iget-object v0, p0, Lcql;->k:Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/util/ArrayList;->size()I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    const-string v1, "onPageScrolled did not call superclass implementation"

    .line 8
    .line 9
    const/4 v2, 0x0

    .line 10
    const/4 v3, 0x0

    .line 11
    if-nez v0, :cond_0

    .line 12
    .line 13
    iget-boolean p1, p0, Lcql;->M:Z

    .line 14
    .line 15
    if-nez p1, :cond_1

    .line 16
    .line 17
    iput-boolean v3, p0, Lcql;->N:Z

    .line 18
    .line 19
    invoke-virtual {p0, v3, v2, v3}, Lcql;->h(IFI)V

    .line 20
    .line 21
    .line 22
    iget-boolean p0, p0, Lcql;->N:Z

    .line 23
    .line 24
    if-nez p0, :cond_1

    .line 25
    .line 26
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 27
    .line 28
    invoke-direct {p0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 29
    .line 30
    .line 31
    throw p0

    .line 32
    :cond_0
    invoke-direct {p0}, Lcql;->w()Lcqe;

    .line 33
    .line 34
    .line 35
    move-result-object v0

    .line 36
    invoke-direct {p0}, Lcql;->u()I

    .line 37
    .line 38
    .line 39
    move-result v4

    .line 40
    int-to-float v4, v4

    .line 41
    div-float/2addr v2, v4

    .line 42
    iget v5, v0, Lcqe;->b:I

    .line 43
    .line 44
    int-to-float p1, p1

    .line 45
    iget v6, v0, Lcqe;->e:F

    .line 46
    .line 47
    div-float/2addr p1, v4

    .line 48
    sub-float/2addr p1, v6

    .line 49
    iget v0, v0, Lcqe;->d:F

    .line 50
    .line 51
    add-float/2addr v0, v2

    .line 52
    iput-boolean v3, p0, Lcql;->N:Z

    .line 53
    .line 54
    div-float/2addr p1, v0

    .line 55
    mul-float/2addr v4, p1

    .line 56
    float-to-int v0, v4

    .line 57
    invoke-virtual {p0, v5, p1, v0}, Lcql;->h(IFI)V

    .line 58
    .line 59
    .line 60
    iget-boolean p0, p0, Lcql;->N:Z

    .line 61
    .line 62
    if-eqz p0, :cond_2

    .line 63
    .line 64
    const/4 v3, 0x1

    .line 65
    :cond_1
    return v3

    .line 66
    :cond_2
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 67
    .line 68
    invoke-direct {p0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 69
    .line 70
    .line 71
    throw p0
.end method

.method private final D(FF)Z
    .locals 11

    .line 1
    iget v0, p0, Lcql;->C:F

    .line 2
    .line 3
    sub-float/2addr v0, p1

    .line 4
    iput p1, p0, Lcql;->C:F

    .line 5
    .line 6
    invoke-virtual {p0}, Lcql;->getHeight()I

    .line 7
    .line 8
    .line 9
    move-result p1

    .line 10
    int-to-float p1, p1

    .line 11
    invoke-virtual {p0}, Lcql;->getWidth()I

    .line 12
    .line 13
    .line 14
    move-result v1

    .line 15
    int-to-float v1, v1

    .line 16
    iget-object v2, p0, Lcql;->e:Landroid/widget/EdgeEffect;

    .line 17
    .line 18
    invoke-static {v2}, Lbqh;->b(Landroid/widget/EdgeEffect;)F

    .line 19
    .line 20
    .line 21
    move-result v2

    .line 22
    const/4 v3, 0x0

    .line 23
    cmpl-float v2, v2, v3

    .line 24
    .line 25
    div-float v1, v0, v1

    .line 26
    .line 27
    div-float p1, p2, p1

    .line 28
    .line 29
    const/high16 v4, 0x3f800000    # 1.0f

    .line 30
    .line 31
    if-eqz v2, :cond_0

    .line 32
    .line 33
    iget-object v2, p0, Lcql;->e:Landroid/widget/EdgeEffect;

    .line 34
    .line 35
    neg-float v1, v1

    .line 36
    sub-float p1, v4, p1

    .line 37
    .line 38
    invoke-static {v2, v1, p1}, Lbqh;->c(Landroid/widget/EdgeEffect;FF)F

    .line 39
    .line 40
    .line 41
    move-result p1

    .line 42
    neg-float p1, p1

    .line 43
    goto :goto_0

    .line 44
    :cond_0
    iget-object v2, p0, Lcql;->f:Landroid/widget/EdgeEffect;

    .line 45
    .line 46
    invoke-static {v2}, Lbqh;->b(Landroid/widget/EdgeEffect;)F

    .line 47
    .line 48
    .line 49
    move-result v2

    .line 50
    cmpl-float v2, v2, v3

    .line 51
    .line 52
    if-eqz v2, :cond_1

    .line 53
    .line 54
    iget-object v2, p0, Lcql;->f:Landroid/widget/EdgeEffect;

    .line 55
    .line 56
    invoke-static {v2, v1, p1}, Lbqh;->c(Landroid/widget/EdgeEffect;FF)F

    .line 57
    .line 58
    .line 59
    move-result p1

    .line 60
    goto :goto_0

    .line 61
    :cond_1
    move p1, v3

    .line 62
    :goto_0
    invoke-virtual {p0}, Lcql;->getWidth()I

    .line 63
    .line 64
    .line 65
    move-result v1

    .line 66
    int-to-float v1, v1

    .line 67
    mul-float/2addr p1, v1

    .line 68
    sub-float/2addr v0, p1

    .line 69
    cmpl-float p1, p1, v3

    .line 70
    .line 71
    const/4 v1, 0x0

    .line 72
    const/4 v2, 0x1

    .line 73
    if-eqz p1, :cond_2

    .line 74
    .line 75
    move p1, v2

    .line 76
    goto :goto_1

    .line 77
    :cond_2
    move p1, v1

    .line 78
    :goto_1
    invoke-static {v0}, Ljava/lang/Math;->abs(F)F

    .line 79
    .line 80
    .line 81
    move-result v3

    .line 82
    const v5, 0x38d1b717    # 1.0E-4f

    .line 83
    .line 84
    .line 85
    cmpg-float v3, v3, v5

    .line 86
    .line 87
    if-ltz v3, :cond_9

    .line 88
    .line 89
    invoke-virtual {p0}, Lcql;->getScrollX()I

    .line 90
    .line 91
    .line 92
    move-result v3

    .line 93
    int-to-float v3, v3

    .line 94
    add-float/2addr v3, v0

    .line 95
    invoke-direct {p0}, Lcql;->u()I

    .line 96
    .line 97
    .line 98
    move-result v0

    .line 99
    int-to-float v0, v0

    .line 100
    iget v5, p0, Lcql;->r:F

    .line 101
    .line 102
    mul-float/2addr v5, v0

    .line 103
    iget v6, p0, Lcql;->s:F

    .line 104
    .line 105
    mul-float/2addr v6, v0

    .line 106
    iget-object v7, p0, Lcql;->k:Ljava/util/ArrayList;

    .line 107
    .line 108
    invoke-virtual {v7, v1}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 109
    .line 110
    .line 111
    move-result-object v8

    .line 112
    check-cast v8, Lcqe;

    .line 113
    .line 114
    invoke-virtual {v7}, Ljava/util/ArrayList;->size()I

    .line 115
    .line 116
    .line 117
    move-result v9

    .line 118
    add-int/lit8 v9, v9, -0x1

    .line 119
    .line 120
    invoke-virtual {v7, v9}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 121
    .line 122
    .line 123
    move-result-object v7

    .line 124
    check-cast v7, Lcqe;

    .line 125
    .line 126
    iget v9, v8, Lcqe;->b:I

    .line 127
    .line 128
    if-eqz v9, :cond_3

    .line 129
    .line 130
    iget v5, v8, Lcqe;->e:F

    .line 131
    .line 132
    mul-float/2addr v5, v0

    .line 133
    move v8, v1

    .line 134
    goto :goto_2

    .line 135
    :cond_3
    move v8, v2

    .line 136
    :goto_2
    iget v9, v7, Lcqe;->b:I

    .line 137
    .line 138
    iget-object v10, p0, Lcql;->b:Lcqb;

    .line 139
    .line 140
    invoke-virtual {v10}, Lcqb;->i()I

    .line 141
    .line 142
    .line 143
    move-result v10

    .line 144
    add-int/lit8 v10, v10, -0x1

    .line 145
    .line 146
    if-eq v9, v10, :cond_4

    .line 147
    .line 148
    iget v6, v7, Lcqe;->e:F

    .line 149
    .line 150
    mul-float/2addr v6, v0

    .line 151
    goto :goto_3

    .line 152
    :cond_4
    move v1, v2

    .line 153
    :goto_3
    cmpg-float v7, v3, v5

    .line 154
    .line 155
    if-gez v7, :cond_6

    .line 156
    .line 157
    if-eqz v8, :cond_5

    .line 158
    .line 159
    sub-float p1, v5, v3

    .line 160
    .line 161
    iget-object v1, p0, Lcql;->e:Landroid/widget/EdgeEffect;

    .line 162
    .line 163
    invoke-virtual {p0}, Lcql;->getHeight()I

    .line 164
    .line 165
    .line 166
    move-result v3

    .line 167
    int-to-float v3, v3

    .line 168
    div-float/2addr p2, v3

    .line 169
    sub-float/2addr v4, p2

    .line 170
    div-float/2addr p1, v0

    .line 171
    invoke-static {v1, p1, v4}, Lbqh;->c(Landroid/widget/EdgeEffect;FF)F

    .line 172
    .line 173
    .line 174
    goto :goto_4

    .line 175
    :cond_5
    move v2, p1

    .line 176
    :goto_4
    move v3, v5

    .line 177
    goto :goto_6

    .line 178
    :cond_6
    cmpl-float v4, v3, v6

    .line 179
    .line 180
    if-lez v4, :cond_8

    .line 181
    .line 182
    if-eqz v1, :cond_7

    .line 183
    .line 184
    sub-float/2addr v3, v6

    .line 185
    iget-object p1, p0, Lcql;->f:Landroid/widget/EdgeEffect;

    .line 186
    .line 187
    invoke-virtual {p0}, Lcql;->getHeight()I

    .line 188
    .line 189
    .line 190
    move-result v1

    .line 191
    int-to-float v1, v1

    .line 192
    div-float/2addr p2, v1

    .line 193
    div-float/2addr v3, v0

    .line 194
    invoke-static {p1, v3, p2}, Lbqh;->c(Landroid/widget/EdgeEffect;FF)F

    .line 195
    .line 196
    .line 197
    goto :goto_5

    .line 198
    :cond_7
    move v2, p1

    .line 199
    :goto_5
    move v3, v6

    .line 200
    goto :goto_6

    .line 201
    :cond_8
    move v2, p1

    .line 202
    :goto_6
    iget p1, p0, Lcql;->C:F

    .line 203
    .line 204
    float-to-int p2, v3

    .line 205
    int-to-float v0, p2

    .line 206
    sub-float/2addr v3, v0

    .line 207
    add-float/2addr p1, v3

    .line 208
    iput p1, p0, Lcql;->C:F

    .line 209
    .line 210
    invoke-virtual {p0}, Lcql;->getScrollY()I

    .line 211
    .line 212
    .line 213
    move-result p1

    .line 214
    invoke-virtual {p0, p2, p1}, Lcql;->scrollTo(II)V

    .line 215
    .line 216
    .line 217
    invoke-direct {p0, p2}, Lcql;->C(I)Z

    .line 218
    .line 219
    .line 220
    move p1, v2

    .line 221
    :cond_9
    return p1
.end method

.method private final E()Z
    .locals 2

    .line 1
    const/4 v0, -0x1

    .line 2
    iput v0, p0, Lcql;->G:I

    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput-boolean v0, p0, Lcql;->w:Z

    .line 6
    .line 7
    iput-boolean v0, p0, Lcql;->x:Z

    .line 8
    .line 9
    iget-object v1, p0, Lcql;->H:Landroid/view/VelocityTracker;

    .line 10
    .line 11
    if-eqz v1, :cond_0

    .line 12
    .line 13
    invoke-virtual {v1}, Landroid/view/VelocityTracker;->recycle()V

    .line 14
    .line 15
    .line 16
    const/4 v1, 0x0

    .line 17
    iput-object v1, p0, Lcql;->H:Landroid/view/VelocityTracker;

    .line 18
    .line 19
    :cond_0
    iget-object v1, p0, Lcql;->e:Landroid/widget/EdgeEffect;

    .line 20
    .line 21
    invoke-virtual {v1}, Landroid/widget/EdgeEffect;->onRelease()V

    .line 22
    .line 23
    .line 24
    iget-object v1, p0, Lcql;->f:Landroid/widget/EdgeEffect;

    .line 25
    .line 26
    invoke-virtual {v1}, Landroid/widget/EdgeEffect;->onRelease()V

    .line 27
    .line 28
    .line 29
    iget-object v1, p0, Lcql;->e:Landroid/widget/EdgeEffect;

    .line 30
    .line 31
    invoke-virtual {v1}, Landroid/widget/EdgeEffect;->isFinished()Z

    .line 32
    .line 33
    .line 34
    move-result v1

    .line 35
    if-eqz v1, :cond_1

    .line 36
    .line 37
    iget-object p0, p0, Lcql;->f:Landroid/widget/EdgeEffect;

    .line 38
    .line 39
    invoke-virtual {p0}, Landroid/widget/EdgeEffect;->isFinished()Z

    .line 40
    .line 41
    .line 42
    move-result p0

    .line 43
    if-nez p0, :cond_2

    .line 44
    .line 45
    :cond_1
    const/4 v0, 0x1

    .line 46
    :cond_2
    return v0
.end method

.method private final F()V
    .locals 1

    .line 1
    invoke-virtual {p0}, Lcql;->getParent()Landroid/view/ViewParent;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    const/4 v0, 0x1

    .line 8
    invoke-interface {p0, v0}, Landroid/view/ViewParent;->requestDisallowInterceptTouchEvent(Z)V

    .line 9
    .line 10
    .line 11
    :cond_0
    return-void
.end method

.method private final u()I
    .locals 2

    .line 1
    invoke-virtual {p0}, Lcql;->getMeasuredWidth()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    invoke-virtual {p0}, Lcql;->getPaddingLeft()I

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    sub-int/2addr v0, v1

    .line 10
    invoke-virtual {p0}, Lcql;->getPaddingRight()I

    .line 11
    .line 12
    .line 13
    move-result p0

    .line 14
    sub-int/2addr v0, p0

    .line 15
    return v0
.end method

.method private final v(Landroid/graphics/Rect;Landroid/view/View;)Landroid/graphics/Rect;
    .locals 2

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    new-instance p1, Landroid/graphics/Rect;

    .line 4
    .line 5
    invoke-direct {p1}, Landroid/graphics/Rect;-><init>()V

    .line 6
    .line 7
    .line 8
    :cond_0
    if-nez p2, :cond_1

    .line 9
    .line 10
    const/4 p0, 0x0

    .line 11
    invoke-virtual {p1, p0, p0, p0, p0}, Landroid/graphics/Rect;->set(IIII)V

    .line 12
    .line 13
    .line 14
    goto :goto_1

    .line 15
    :cond_1
    invoke-virtual {p2}, Landroid/view/View;->getLeft()I

    .line 16
    .line 17
    .line 18
    move-result v0

    .line 19
    iput v0, p1, Landroid/graphics/Rect;->left:I

    .line 20
    .line 21
    invoke-virtual {p2}, Landroid/view/View;->getRight()I

    .line 22
    .line 23
    .line 24
    move-result v0

    .line 25
    iput v0, p1, Landroid/graphics/Rect;->right:I

    .line 26
    .line 27
    invoke-virtual {p2}, Landroid/view/View;->getTop()I

    .line 28
    .line 29
    .line 30
    move-result v0

    .line 31
    iput v0, p1, Landroid/graphics/Rect;->top:I

    .line 32
    .line 33
    invoke-virtual {p2}, Landroid/view/View;->getBottom()I

    .line 34
    .line 35
    .line 36
    move-result v0

    .line 37
    iput v0, p1, Landroid/graphics/Rect;->bottom:I

    .line 38
    .line 39
    invoke-virtual {p2}, Landroid/view/View;->getParent()Landroid/view/ViewParent;

    .line 40
    .line 41
    .line 42
    move-result-object p2

    .line 43
    :goto_0
    instance-of v0, p2, Landroid/view/ViewGroup;

    .line 44
    .line 45
    if-eqz v0, :cond_2

    .line 46
    .line 47
    if-eq p2, p0, :cond_2

    .line 48
    .line 49
    check-cast p2, Landroid/view/ViewGroup;

    .line 50
    .line 51
    iget v0, p1, Landroid/graphics/Rect;->left:I

    .line 52
    .line 53
    invoke-virtual {p2}, Landroid/view/ViewGroup;->getLeft()I

    .line 54
    .line 55
    .line 56
    move-result v1

    .line 57
    add-int/2addr v0, v1

    .line 58
    iput v0, p1, Landroid/graphics/Rect;->left:I

    .line 59
    .line 60
    iget v0, p1, Landroid/graphics/Rect;->right:I

    .line 61
    .line 62
    invoke-virtual {p2}, Landroid/view/ViewGroup;->getRight()I

    .line 63
    .line 64
    .line 65
    move-result v1

    .line 66
    add-int/2addr v0, v1

    .line 67
    iput v0, p1, Landroid/graphics/Rect;->right:I

    .line 68
    .line 69
    iget v0, p1, Landroid/graphics/Rect;->top:I

    .line 70
    .line 71
    invoke-virtual {p2}, Landroid/view/ViewGroup;->getTop()I

    .line 72
    .line 73
    .line 74
    move-result v1

    .line 75
    add-int/2addr v0, v1

    .line 76
    iput v0, p1, Landroid/graphics/Rect;->top:I

    .line 77
    .line 78
    iget v0, p1, Landroid/graphics/Rect;->bottom:I

    .line 79
    .line 80
    invoke-virtual {p2}, Landroid/view/ViewGroup;->getBottom()I

    .line 81
    .line 82
    .line 83
    move-result v1

    .line 84
    add-int/2addr v0, v1

    .line 85
    iput v0, p1, Landroid/graphics/Rect;->bottom:I

    .line 86
    .line 87
    invoke-virtual {p2}, Landroid/view/ViewGroup;->getParent()Landroid/view/ViewParent;

    .line 88
    .line 89
    .line 90
    move-result-object p2

    .line 91
    goto :goto_0

    .line 92
    :cond_2
    :goto_1
    return-object p1
.end method

.method private final w()Lcqe;
    .locals 14

    .line 1
    invoke-direct {p0}, Lcql;->u()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x0

    .line 6
    if-lez v0, :cond_0

    .line 7
    .line 8
    invoke-virtual {p0}, Lcql;->getScrollX()I

    .line 9
    .line 10
    .line 11
    move-result v2

    .line 12
    int-to-float v2, v2

    .line 13
    int-to-float v3, v0

    .line 14
    div-float/2addr v2, v3

    .line 15
    int-to-float v0, v0

    .line 16
    div-float v0, v1, v0

    .line 17
    .line 18
    goto :goto_0

    .line 19
    :cond_0
    move v0, v1

    .line 20
    move v2, v0

    .line 21
    :goto_0
    const/4 v3, 0x0

    .line 22
    const/4 v4, -0x1

    .line 23
    const/4 v5, 0x1

    .line 24
    const/4 v6, 0x0

    .line 25
    move v8, v3

    .line 26
    move v10, v4

    .line 27
    move v9, v5

    .line 28
    move-object v7, v6

    .line 29
    move v6, v1

    .line 30
    :goto_1
    iget-object v11, p0, Lcql;->k:Ljava/util/ArrayList;

    .line 31
    .line 32
    invoke-virtual {v11}, Ljava/util/ArrayList;->size()I

    .line 33
    .line 34
    .line 35
    move-result v12

    .line 36
    if-ge v8, v12, :cond_4

    .line 37
    .line 38
    invoke-virtual {v11, v8}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 39
    .line 40
    .line 41
    move-result-object v12

    .line 42
    check-cast v12, Lcqe;

    .line 43
    .line 44
    if-nez v9, :cond_1

    .line 45
    .line 46
    iget v13, v12, Lcqe;->b:I

    .line 47
    .line 48
    add-int/2addr v10, v5

    .line 49
    if-eq v13, v10, :cond_1

    .line 50
    .line 51
    iget-object v12, p0, Lcql;->l:Lcqe;

    .line 52
    .line 53
    add-float/2addr v1, v6

    .line 54
    add-float/2addr v1, v0

    .line 55
    iput v1, v12, Lcqe;->e:F

    .line 56
    .line 57
    iput v10, v12, Lcqe;->b:I

    .line 58
    .line 59
    const/high16 v1, 0x3f800000    # 1.0f

    .line 60
    .line 61
    iput v1, v12, Lcqe;->d:F

    .line 62
    .line 63
    add-int/lit8 v8, v8, -0x1

    .line 64
    .line 65
    :cond_1
    move-object v6, v12

    .line 66
    iget v1, v6, Lcqe;->e:F

    .line 67
    .line 68
    iget v10, v6, Lcqe;->d:F

    .line 69
    .line 70
    add-float/2addr v10, v1

    .line 71
    add-float/2addr v10, v0

    .line 72
    if-nez v9, :cond_2

    .line 73
    .line 74
    cmpl-float v9, v2, v1

    .line 75
    .line 76
    if-ltz v9, :cond_4

    .line 77
    .line 78
    :cond_2
    cmpg-float v7, v2, v10

    .line 79
    .line 80
    if-ltz v7, :cond_3

    .line 81
    .line 82
    invoke-virtual {v11}, Ljava/util/ArrayList;->size()I

    .line 83
    .line 84
    .line 85
    move-result v7

    .line 86
    add-int/2addr v7, v4

    .line 87
    if-eq v8, v7, :cond_3

    .line 88
    .line 89
    iget v10, v6, Lcqe;->b:I

    .line 90
    .line 91
    iget v7, v6, Lcqe;->d:F

    .line 92
    .line 93
    add-int/lit8 v8, v8, 0x1

    .line 94
    .line 95
    move v9, v7

    .line 96
    move-object v7, v6

    .line 97
    move v6, v9

    .line 98
    move v9, v3

    .line 99
    goto :goto_1

    .line 100
    :cond_3
    move-object v7, v6

    .line 101
    :cond_4
    return-object v7
.end method

.method private final x(Z)V
    .locals 7

    .line 1
    iget v0, p0, Lcql;->Q:I

    .line 2
    .line 3
    const/4 v1, 0x2

    .line 4
    const/4 v2, 0x1

    .line 5
    const/4 v3, 0x0

    .line 6
    if-ne v0, v1, :cond_0

    .line 7
    .line 8
    move v0, v2

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    move v0, v3

    .line 11
    :goto_0
    if-eqz v0, :cond_2

    .line 12
    .line 13
    invoke-direct {p0, v3}, Lcql;->B(Z)V

    .line 14
    .line 15
    .line 16
    iget-object v1, p0, Lcql;->o:Landroid/widget/Scroller;

    .line 17
    .line 18
    invoke-virtual {v1}, Landroid/widget/Scroller;->isFinished()Z

    .line 19
    .line 20
    .line 21
    move-result v1

    .line 22
    if-nez v1, :cond_2

    .line 23
    .line 24
    iget-object v1, p0, Lcql;->o:Landroid/widget/Scroller;

    .line 25
    .line 26
    invoke-virtual {v1}, Landroid/widget/Scroller;->abortAnimation()V

    .line 27
    .line 28
    .line 29
    invoke-virtual {p0}, Lcql;->getScrollX()I

    .line 30
    .line 31
    .line 32
    move-result v1

    .line 33
    invoke-virtual {p0}, Lcql;->getScrollY()I

    .line 34
    .line 35
    .line 36
    move-result v4

    .line 37
    iget-object v5, p0, Lcql;->o:Landroid/widget/Scroller;

    .line 38
    .line 39
    invoke-virtual {v5}, Landroid/widget/Scroller;->getCurrX()I

    .line 40
    .line 41
    .line 42
    move-result v5

    .line 43
    iget-object v6, p0, Lcql;->o:Landroid/widget/Scroller;

    .line 44
    .line 45
    invoke-virtual {v6}, Landroid/widget/Scroller;->getCurrY()I

    .line 46
    .line 47
    .line 48
    move-result v6

    .line 49
    if-ne v1, v5, :cond_1

    .line 50
    .line 51
    if-eq v4, v6, :cond_2

    .line 52
    .line 53
    :cond_1
    invoke-virtual {p0, v5, v6}, Lcql;->scrollTo(II)V

    .line 54
    .line 55
    .line 56
    if-eq v5, v1, :cond_2

    .line 57
    .line 58
    invoke-direct {p0, v5}, Lcql;->C(I)Z

    .line 59
    .line 60
    .line 61
    :cond_2
    iput-boolean v3, p0, Lcql;->v:Z

    .line 62
    .line 63
    move v1, v3

    .line 64
    :goto_1
    iget-object v4, p0, Lcql;->k:Ljava/util/ArrayList;

    .line 65
    .line 66
    invoke-virtual {v4}, Ljava/util/ArrayList;->size()I

    .line 67
    .line 68
    .line 69
    move-result v5

    .line 70
    if-ge v1, v5, :cond_4

    .line 71
    .line 72
    invoke-virtual {v4, v1}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 73
    .line 74
    .line 75
    move-result-object v4

    .line 76
    check-cast v4, Lcqe;

    .line 77
    .line 78
    iget-boolean v5, v4, Lcqe;->c:Z

    .line 79
    .line 80
    if-eqz v5, :cond_3

    .line 81
    .line 82
    iput-boolean v3, v4, Lcqe;->c:Z

    .line 83
    .line 84
    move v0, v2

    .line 85
    :cond_3
    add-int/lit8 v1, v1, 0x1

    .line 86
    .line 87
    goto :goto_1

    .line 88
    :cond_4
    if-eqz v0, :cond_6

    .line 89
    .line 90
    iget-object v0, p0, Lcql;->P:Ljava/lang/Runnable;

    .line 91
    .line 92
    if-eqz p1, :cond_5

    .line 93
    .line 94
    sget-object p1, Lboz;->a:[I

    .line 95
    .line 96
    invoke-virtual {p0, v0}, Landroid/view/View;->postOnAnimation(Ljava/lang/Runnable;)V

    .line 97
    .line 98
    .line 99
    goto :goto_2

    .line 100
    :cond_5
    invoke-interface {v0}, Ljava/lang/Runnable;->run()V

    .line 101
    .line 102
    .line 103
    :cond_6
    :goto_2
    return-void
.end method

.method private final y(I)V
    .locals 3

    .line 1
    iget-object v0, p0, Lcql;->g:Ljava/util/List;

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    const/4 v1, 0x0

    .line 10
    :goto_0
    if-ge v1, v0, :cond_1

    .line 11
    .line 12
    iget-object v2, p0, Lcql;->g:Ljava/util/List;

    .line 13
    .line 14
    invoke-interface {v2, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 15
    .line 16
    .line 17
    move-result-object v2

    .line 18
    check-cast v2, Lcqh;

    .line 19
    .line 20
    if-eqz v2, :cond_0

    .line 21
    .line 22
    invoke-interface {v2, p1}, Lcqh;->c(I)V

    .line 23
    .line 24
    .line 25
    :cond_0
    add-int/lit8 v1, v1, 0x1

    .line 26
    .line 27
    goto :goto_0

    .line 28
    :cond_1
    return-void
.end method

.method private final z(Landroid/view/MotionEvent;)V
    .locals 3

    .line 1
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getActionIndex()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    invoke-virtual {p1, v0}, Landroid/view/MotionEvent;->getPointerId(I)I

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    iget v2, p0, Lcql;->G:I

    .line 10
    .line 11
    if-ne v1, v2, :cond_1

    .line 12
    .line 13
    if-nez v0, :cond_0

    .line 14
    .line 15
    const/4 v0, 0x1

    .line 16
    goto :goto_0

    .line 17
    :cond_0
    const/4 v0, 0x0

    .line 18
    :goto_0
    invoke-virtual {p1, v0}, Landroid/view/MotionEvent;->getX(I)F

    .line 19
    .line 20
    .line 21
    move-result v1

    .line 22
    iput v1, p0, Lcql;->C:F

    .line 23
    .line 24
    invoke-virtual {p1, v0}, Landroid/view/MotionEvent;->getPointerId(I)I

    .line 25
    .line 26
    .line 27
    move-result p1

    .line 28
    iput p1, p0, Lcql;->G:I

    .line 29
    .line 30
    iget-object p0, p0, Lcql;->H:Landroid/view/VelocityTracker;

    .line 31
    .line 32
    if-eqz p0, :cond_1

    .line 33
    .line 34
    invoke-virtual {p0}, Landroid/view/VelocityTracker;->clear()V

    .line 35
    .line 36
    .line 37
    :cond_1
    return-void
.end method


# virtual methods
.method public a()I
    .locals 0

    .line 1
    iget p0, p0, Lcql;->c:I

    .line 2
    .line 3
    return p0
.end method

.method public final addFocusables(Ljava/util/ArrayList;II)V
    .locals 6

    .line 1
    invoke-virtual {p1}, Ljava/util/ArrayList;->size()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    invoke-virtual {p0}, Lcql;->getDescendantFocusability()I

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    const/high16 v2, 0x60000

    .line 10
    .line 11
    if-eq v1, v2, :cond_2

    .line 12
    .line 13
    const/4 v2, 0x0

    .line 14
    :goto_0
    invoke-virtual {p0}, Lcql;->getChildCount()I

    .line 15
    .line 16
    .line 17
    move-result v3

    .line 18
    if-ge v2, v3, :cond_1

    .line 19
    .line 20
    invoke-virtual {p0, v2}, Lcql;->getChildAt(I)Landroid/view/View;

    .line 21
    .line 22
    .line 23
    move-result-object v3

    .line 24
    invoke-virtual {v3}, Landroid/view/View;->getVisibility()I

    .line 25
    .line 26
    .line 27
    move-result v4

    .line 28
    if-nez v4, :cond_0

    .line 29
    .line 30
    invoke-virtual {p0, v3}, Lcql;->c(Landroid/view/View;)Lcqe;

    .line 31
    .line 32
    .line 33
    move-result-object v4

    .line 34
    if-eqz v4, :cond_0

    .line 35
    .line 36
    iget v4, v4, Lcqe;->b:I

    .line 37
    .line 38
    iget v5, p0, Lcql;->c:I

    .line 39
    .line 40
    if-ne v4, v5, :cond_0

    .line 41
    .line 42
    invoke-virtual {v3, p1, p2, p3}, Landroid/view/View;->addFocusables(Ljava/util/ArrayList;II)V

    .line 43
    .line 44
    .line 45
    :cond_0
    add-int/lit8 v2, v2, 0x1

    .line 46
    .line 47
    goto :goto_0

    .line 48
    :cond_1
    const/high16 p2, 0x40000

    .line 49
    .line 50
    if-ne v1, p2, :cond_2

    .line 51
    .line 52
    invoke-virtual {p1}, Ljava/util/ArrayList;->size()I

    .line 53
    .line 54
    .line 55
    move-result p2

    .line 56
    if-ne v0, p2, :cond_4

    .line 57
    .line 58
    :cond_2
    invoke-virtual {p0}, Lcql;->isFocusable()Z

    .line 59
    .line 60
    .line 61
    move-result p2

    .line 62
    if-eqz p2, :cond_4

    .line 63
    .line 64
    const/4 p2, 0x1

    .line 65
    and-int/2addr p3, p2

    .line 66
    if-ne p3, p2, :cond_3

    .line 67
    .line 68
    invoke-virtual {p0}, Lcql;->isInTouchMode()Z

    .line 69
    .line 70
    .line 71
    move-result p2

    .line 72
    if-eqz p2, :cond_3

    .line 73
    .line 74
    invoke-virtual {p0}, Lcql;->isFocusableInTouchMode()Z

    .line 75
    .line 76
    .line 77
    move-result p2

    .line 78
    if-eqz p2, :cond_4

    .line 79
    .line 80
    :cond_3
    if-eqz p1, :cond_4

    .line 81
    .line 82
    invoke-virtual {p1, p0}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 83
    .line 84
    .line 85
    :cond_4
    return-void
.end method

.method public final addTouchables(Ljava/util/ArrayList;)V
    .locals 4

    .line 1
    const/4 v0, 0x0

    .line 2
    :goto_0
    invoke-virtual {p0}, Lcql;->getChildCount()I

    .line 3
    .line 4
    .line 5
    move-result v1

    .line 6
    if-ge v0, v1, :cond_1

    .line 7
    .line 8
    invoke-virtual {p0, v0}, Lcql;->getChildAt(I)Landroid/view/View;

    .line 9
    .line 10
    .line 11
    move-result-object v1

    .line 12
    invoke-virtual {v1}, Landroid/view/View;->getVisibility()I

    .line 13
    .line 14
    .line 15
    move-result v2

    .line 16
    if-nez v2, :cond_0

    .line 17
    .line 18
    invoke-virtual {p0, v1}, Lcql;->c(Landroid/view/View;)Lcqe;

    .line 19
    .line 20
    .line 21
    move-result-object v2

    .line 22
    if-eqz v2, :cond_0

    .line 23
    .line 24
    iget v2, v2, Lcqe;->b:I

    .line 25
    .line 26
    iget v3, p0, Lcql;->c:I

    .line 27
    .line 28
    if-ne v2, v3, :cond_0

    .line 29
    .line 30
    invoke-virtual {v1, p1}, Landroid/view/View;->addTouchables(Ljava/util/ArrayList;)V

    .line 31
    .line 32
    .line 33
    :cond_0
    add-int/lit8 v0, v0, 0x1

    .line 34
    .line 35
    goto :goto_0

    .line 36
    :cond_1
    return-void
.end method

.method public final addView(Landroid/view/View;ILandroid/view/ViewGroup$LayoutParams;)V
    .locals 4

    .line 1
    invoke-virtual {p0, p3}, Lcql;->checkLayoutParams(Landroid/view/ViewGroup$LayoutParams;)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    new-instance p3, Lcqf;

    .line 8
    .line 9
    invoke-direct {p3}, Lcqf;-><init>()V

    .line 10
    .line 11
    .line 12
    :cond_0
    move-object v0, p3

    .line 13
    check-cast v0, Lcqf;

    .line 14
    .line 15
    iget-boolean v1, v0, Lcqf;->a:Z

    .line 16
    .line 17
    invoke-virtual {p1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 18
    .line 19
    .line 20
    move-result-object v2

    .line 21
    const-class v3, Lcqd;

    .line 22
    .line 23
    invoke-virtual {v2, v3}, Ljava/lang/Class;->getAnnotation(Ljava/lang/Class;)Ljava/lang/annotation/Annotation;

    .line 24
    .line 25
    .line 26
    move-result-object v2

    .line 27
    const/4 v3, 0x1

    .line 28
    if-eqz v2, :cond_1

    .line 29
    .line 30
    move v2, v3

    .line 31
    goto :goto_0

    .line 32
    :cond_1
    const/4 v2, 0x0

    .line 33
    :goto_0
    or-int/2addr v1, v2

    .line 34
    iput-boolean v1, v0, Lcqf;->a:Z

    .line 35
    .line 36
    iget-boolean v2, p0, Lcql;->t:Z

    .line 37
    .line 38
    if-eqz v2, :cond_3

    .line 39
    .line 40
    if-eqz v0, :cond_2

    .line 41
    .line 42
    if-eqz v1, :cond_2

    .line 43
    .line 44
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 45
    .line 46
    const-string p1, "Cannot add pager decor view during layout"

    .line 47
    .line 48
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 49
    .line 50
    .line 51
    throw p0

    .line 52
    :cond_2
    iput-boolean v3, v0, Lcqf;->d:Z

    .line 53
    .line 54
    invoke-virtual {p0, p1, p2, p3}, Lcql;->addViewInLayout(Landroid/view/View;ILandroid/view/ViewGroup$LayoutParams;)Z

    .line 55
    .line 56
    .line 57
    goto :goto_1

    .line 58
    :cond_3
    invoke-super {p0, p1, p2, p3}, Landroid/view/ViewGroup;->addView(Landroid/view/View;ILandroid/view/ViewGroup$LayoutParams;)V

    .line 59
    .line 60
    .line 61
    :goto_1
    return-void
.end method

.method final b(II)Lcqe;
    .locals 2

    .line 1
    new-instance v0, Lcqe;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput p1, v0, Lcqe;->b:I

    .line 7
    .line 8
    iget-object v1, p0, Lcql;->b:Lcqb;

    .line 9
    .line 10
    invoke-virtual {v1, p0, p1}, Lcqb;->b(Landroid/view/ViewGroup;I)Ljava/lang/Object;

    .line 11
    .line 12
    .line 13
    move-result-object p1

    .line 14
    iput-object p1, v0, Lcqe;->a:Ljava/lang/Object;

    .line 15
    .line 16
    const/high16 p1, 0x3f800000    # 1.0f

    .line 17
    .line 18
    iput p1, v0, Lcqe;->d:F

    .line 19
    .line 20
    if-ltz p2, :cond_0

    .line 21
    .line 22
    iget-object p1, p0, Lcql;->k:Ljava/util/ArrayList;

    .line 23
    .line 24
    invoke-virtual {p1}, Ljava/util/ArrayList;->size()I

    .line 25
    .line 26
    .line 27
    move-result v1

    .line 28
    if-ge p2, v1, :cond_0

    .line 29
    .line 30
    invoke-virtual {p1, p2, v0}, Ljava/util/ArrayList;->add(ILjava/lang/Object;)V

    .line 31
    .line 32
    .line 33
    goto :goto_0

    .line 34
    :cond_0
    iget-object p0, p0, Lcql;->k:Ljava/util/ArrayList;

    .line 35
    .line 36
    invoke-virtual {p0, v0}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 37
    .line 38
    .line 39
    :goto_0
    return-object v0
.end method

.method final c(Landroid/view/View;)Lcqe;
    .locals 4

    .line 1
    const/4 v0, 0x0

    .line 2
    :goto_0
    iget-object v1, p0, Lcql;->k:Ljava/util/ArrayList;

    .line 3
    .line 4
    invoke-virtual {v1}, Ljava/util/ArrayList;->size()I

    .line 5
    .line 6
    .line 7
    move-result v2

    .line 8
    if-ge v0, v2, :cond_0

    .line 9
    .line 10
    invoke-virtual {v1, v0}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 11
    .line 12
    .line 13
    move-result-object v1

    .line 14
    check-cast v1, Lcqe;

    .line 15
    .line 16
    iget-object v2, p0, Lcql;->b:Lcqb;

    .line 17
    .line 18
    iget-object v3, v1, Lcqe;->a:Ljava/lang/Object;

    .line 19
    .line 20
    invoke-virtual {v2, p1, v3}, Lcqb;->f(Landroid/view/View;Ljava/lang/Object;)Z

    .line 21
    .line 22
    .line 23
    move-result v2

    .line 24
    if-nez v2, :cond_1

    .line 25
    .line 26
    add-int/lit8 v0, v0, 0x1

    .line 27
    .line 28
    goto :goto_0

    .line 29
    :cond_0
    const/4 v1, 0x0

    .line 30
    :cond_1
    return-object v1
.end method

.method public final canScrollHorizontally(I)Z
    .locals 4

    .line 1
    iget-object v0, p0, Lcql;->b:Lcqb;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_1

    .line 5
    .line 6
    invoke-direct {p0}, Lcql;->u()I

    .line 7
    .line 8
    .line 9
    move-result v0

    .line 10
    invoke-virtual {p0}, Lcql;->getScrollX()I

    .line 11
    .line 12
    .line 13
    move-result v2

    .line 14
    const/4 v3, 0x1

    .line 15
    if-gez p1, :cond_0

    .line 16
    .line 17
    int-to-float p1, v0

    .line 18
    iget p0, p0, Lcql;->r:F

    .line 19
    .line 20
    mul-float/2addr p1, p0

    .line 21
    float-to-int p0, p1

    .line 22
    if-le v2, p0, :cond_1

    .line 23
    .line 24
    goto :goto_0

    .line 25
    :cond_0
    if-lez p1, :cond_1

    .line 26
    .line 27
    int-to-float p1, v0

    .line 28
    iget p0, p0, Lcql;->s:F

    .line 29
    .line 30
    mul-float/2addr p1, p0

    .line 31
    float-to-int p0, p1

    .line 32
    if-ge v2, p0, :cond_1

    .line 33
    .line 34
    :goto_0
    move v1, v3

    .line 35
    :cond_1
    return v1
.end method

.method protected final checkLayoutParams(Landroid/view/ViewGroup$LayoutParams;)Z
    .locals 1

    .line 1
    instance-of v0, p1, Lcqf;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-super {p0, p1}, Landroid/view/ViewGroup;->checkLayoutParams(Landroid/view/ViewGroup$LayoutParams;)Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    if-eqz p0, :cond_0

    .line 10
    .line 11
    const/4 p0, 0x1

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    const/4 p0, 0x0

    .line 14
    :goto_0
    return p0
.end method

.method public final computeScroll()V
    .locals 4

    .line 1
    const/4 v0, 0x1

    .line 2
    iput-boolean v0, p0, Lcql;->p:Z

    .line 3
    .line 4
    iget-object v1, p0, Lcql;->o:Landroid/widget/Scroller;

    .line 5
    .line 6
    invoke-virtual {v1}, Landroid/widget/Scroller;->isFinished()Z

    .line 7
    .line 8
    .line 9
    move-result v1

    .line 10
    if-nez v1, :cond_2

    .line 11
    .line 12
    iget-object v1, p0, Lcql;->o:Landroid/widget/Scroller;

    .line 13
    .line 14
    invoke-virtual {v1}, Landroid/widget/Scroller;->computeScrollOffset()Z

    .line 15
    .line 16
    .line 17
    move-result v1

    .line 18
    if-eqz v1, :cond_2

    .line 19
    .line 20
    invoke-virtual {p0}, Lcql;->getScrollX()I

    .line 21
    .line 22
    .line 23
    move-result v0

    .line 24
    invoke-virtual {p0}, Lcql;->getScrollY()I

    .line 25
    .line 26
    .line 27
    move-result v1

    .line 28
    iget-object v2, p0, Lcql;->o:Landroid/widget/Scroller;

    .line 29
    .line 30
    invoke-virtual {v2}, Landroid/widget/Scroller;->getCurrX()I

    .line 31
    .line 32
    .line 33
    move-result v2

    .line 34
    iget-object v3, p0, Lcql;->o:Landroid/widget/Scroller;

    .line 35
    .line 36
    invoke-virtual {v3}, Landroid/widget/Scroller;->getCurrY()I

    .line 37
    .line 38
    .line 39
    move-result v3

    .line 40
    if-ne v0, v2, :cond_0

    .line 41
    .line 42
    if-eq v1, v3, :cond_1

    .line 43
    .line 44
    :cond_0
    invoke-virtual {p0, v2, v3}, Lcql;->scrollTo(II)V

    .line 45
    .line 46
    .line 47
    invoke-direct {p0, v2}, Lcql;->C(I)Z

    .line 48
    .line 49
    .line 50
    move-result v0

    .line 51
    if-nez v0, :cond_1

    .line 52
    .line 53
    iget-object v0, p0, Lcql;->o:Landroid/widget/Scroller;

    .line 54
    .line 55
    invoke-virtual {v0}, Landroid/widget/Scroller;->abortAnimation()V

    .line 56
    .line 57
    .line 58
    const/4 v0, 0x0

    .line 59
    invoke-virtual {p0, v0, v3}, Lcql;->scrollTo(II)V

    .line 60
    .line 61
    .line 62
    :cond_1
    invoke-virtual {p0}, Lcql;->postInvalidateOnAnimation()V

    .line 63
    .line 64
    .line 65
    goto :goto_0

    .line 66
    :cond_2
    invoke-direct {p0, v0}, Lcql;->x(Z)V

    .line 67
    .line 68
    .line 69
    :goto_0
    return-void
.end method

.method final d(I)Lcqe;
    .locals 3

    .line 1
    const/4 v0, 0x0

    .line 2
    :goto_0
    iget-object v1, p0, Lcql;->k:Ljava/util/ArrayList;

    .line 3
    .line 4
    invoke-virtual {v1}, Ljava/util/ArrayList;->size()I

    .line 5
    .line 6
    .line 7
    move-result v2

    .line 8
    if-ge v0, v2, :cond_0

    .line 9
    .line 10
    invoke-virtual {v1, v0}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 11
    .line 12
    .line 13
    move-result-object v1

    .line 14
    check-cast v1, Lcqe;

    .line 15
    .line 16
    iget v2, v1, Lcqe;->b:I

    .line 17
    .line 18
    if-eq v2, p1, :cond_1

    .line 19
    .line 20
    add-int/lit8 v0, v0, 0x1

    .line 21
    .line 22
    goto :goto_0

    .line 23
    :cond_0
    const/4 v1, 0x0

    .line 24
    :cond_1
    return-object v1
.end method

.method public dispatchKeyEvent(Landroid/view/KeyEvent;)Z
    .locals 5

    .line 1
    invoke-super {p0, p1}, Landroid/view/ViewGroup;->dispatchKeyEvent(Landroid/view/KeyEvent;)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x1

    .line 6
    if-nez v0, :cond_6

    .line 7
    .line 8
    invoke-virtual {p1}, Landroid/view/KeyEvent;->getAction()I

    .line 9
    .line 10
    .line 11
    move-result v0

    .line 12
    const/4 v2, 0x0

    .line 13
    if-nez v0, :cond_5

    .line 14
    .line 15
    invoke-virtual {p1}, Landroid/view/KeyEvent;->getKeyCode()I

    .line 16
    .line 17
    .line 18
    move-result v0

    .line 19
    const/16 v3, 0x15

    .line 20
    .line 21
    const/4 v4, 0x2

    .line 22
    if-eq v0, v3, :cond_3

    .line 23
    .line 24
    const/16 v3, 0x16

    .line 25
    .line 26
    if-eq v0, v3, :cond_1

    .line 27
    .line 28
    const/16 v3, 0x3d

    .line 29
    .line 30
    if-ne v0, v3, :cond_5

    .line 31
    .line 32
    invoke-virtual {p1}, Landroid/view/KeyEvent;->hasNoModifiers()Z

    .line 33
    .line 34
    .line 35
    move-result v0

    .line 36
    if-eqz v0, :cond_0

    .line 37
    .line 38
    invoke-virtual {p0, v4}, Lcql;->p(I)Z

    .line 39
    .line 40
    .line 41
    move-result p0

    .line 42
    goto :goto_0

    .line 43
    :cond_0
    invoke-virtual {p1, v1}, Landroid/view/KeyEvent;->hasModifiers(I)Z

    .line 44
    .line 45
    .line 46
    move-result p1

    .line 47
    if-eqz p1, :cond_5

    .line 48
    .line 49
    invoke-virtual {p0, v1}, Lcql;->p(I)Z

    .line 50
    .line 51
    .line 52
    move-result p0

    .line 53
    goto :goto_0

    .line 54
    :cond_1
    invoke-virtual {p1, v4}, Landroid/view/KeyEvent;->hasModifiers(I)Z

    .line 55
    .line 56
    .line 57
    move-result p1

    .line 58
    if-eqz p1, :cond_2

    .line 59
    .line 60
    invoke-virtual {p0}, Lcql;->s()Z

    .line 61
    .line 62
    .line 63
    move-result p0

    .line 64
    goto :goto_0

    .line 65
    :cond_2
    const/16 p1, 0x42

    .line 66
    .line 67
    invoke-virtual {p0, p1}, Lcql;->p(I)Z

    .line 68
    .line 69
    .line 70
    move-result p0

    .line 71
    goto :goto_0

    .line 72
    :cond_3
    invoke-virtual {p1, v4}, Landroid/view/KeyEvent;->hasModifiers(I)Z

    .line 73
    .line 74
    .line 75
    move-result p1

    .line 76
    if-eqz p1, :cond_4

    .line 77
    .line 78
    invoke-virtual {p0}, Lcql;->hK()Z

    .line 79
    .line 80
    .line 81
    move-result p0

    .line 82
    goto :goto_0

    .line 83
    :cond_4
    const/16 p1, 0x11

    .line 84
    .line 85
    invoke-virtual {p0, p1}, Lcql;->p(I)Z

    .line 86
    .line 87
    .line 88
    move-result p0

    .line 89
    goto :goto_0

    .line 90
    :cond_5
    move p0, v2

    .line 91
    :goto_0
    if-nez p0, :cond_6

    .line 92
    .line 93
    move v1, v2

    .line 94
    :cond_6
    return v1
.end method

.method public final dispatchPopulateAccessibilityEvent(Landroid/view/accessibility/AccessibilityEvent;)Z
    .locals 6

    .line 1
    invoke-virtual {p1}, Landroid/view/accessibility/AccessibilityEvent;->getEventType()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/16 v1, 0x1000

    .line 6
    .line 7
    if-ne v0, v1, :cond_0

    .line 8
    .line 9
    invoke-super {p0, p1}, Landroid/view/ViewGroup;->dispatchPopulateAccessibilityEvent(Landroid/view/accessibility/AccessibilityEvent;)Z

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
    goto :goto_1

    .line 14
    :cond_0
    invoke-virtual {p0}, Lcql;->getChildCount()I

    .line 15
    .line 16
    .line 17
    move-result v0

    .line 18
    const/4 v1, 0x0

    .line 19
    move v2, v1

    .line 20
    :goto_0
    if-ge v2, v0, :cond_2

    .line 21
    .line 22
    invoke-virtual {p0, v2}, Lcql;->getChildAt(I)Landroid/view/View;

    .line 23
    .line 24
    .line 25
    move-result-object v3

    .line 26
    invoke-virtual {v3}, Landroid/view/View;->getVisibility()I

    .line 27
    .line 28
    .line 29
    move-result v4

    .line 30
    if-nez v4, :cond_1

    .line 31
    .line 32
    invoke-virtual {p0, v3}, Lcql;->c(Landroid/view/View;)Lcqe;

    .line 33
    .line 34
    .line 35
    move-result-object v4

    .line 36
    if-eqz v4, :cond_1

    .line 37
    .line 38
    iget v4, v4, Lcqe;->b:I

    .line 39
    .line 40
    iget v5, p0, Lcql;->c:I

    .line 41
    .line 42
    if-ne v4, v5, :cond_1

    .line 43
    .line 44
    invoke-virtual {v3, p1}, Landroid/view/View;->dispatchPopulateAccessibilityEvent(Landroid/view/accessibility/AccessibilityEvent;)Z

    .line 45
    .line 46
    .line 47
    move-result v3

    .line 48
    if-eqz v3, :cond_1

    .line 49
    .line 50
    const/4 p0, 0x1

    .line 51
    goto :goto_1

    .line 52
    :cond_1
    add-int/lit8 v2, v2, 0x1

    .line 53
    .line 54
    goto :goto_0

    .line 55
    :cond_2
    move p0, v1

    .line 56
    :goto_1
    return p0
.end method

.method public final draw(Landroid/graphics/Canvas;)V
    .locals 7

    .line 1
    invoke-super {p0, p1}, Landroid/view/ViewGroup;->draw(Landroid/graphics/Canvas;)V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0}, Lcql;->getOverScrollMode()I

    .line 5
    .line 6
    .line 7
    move-result v0

    .line 8
    if-eqz v0, :cond_1

    .line 9
    .line 10
    const/4 v1, 0x1

    .line 11
    if-ne v0, v1, :cond_0

    .line 12
    .line 13
    iget-object v0, p0, Lcql;->b:Lcqb;

    .line 14
    .line 15
    if-eqz v0, :cond_0

    .line 16
    .line 17
    invoke-virtual {v0}, Lcqb;->i()I

    .line 18
    .line 19
    .line 20
    move-result v0

    .line 21
    if-gt v0, v1, :cond_1

    .line 22
    .line 23
    :cond_0
    iget-object p1, p0, Lcql;->e:Landroid/widget/EdgeEffect;

    .line 24
    .line 25
    invoke-virtual {p1}, Landroid/widget/EdgeEffect;->finish()V

    .line 26
    .line 27
    .line 28
    iget-object p0, p0, Lcql;->f:Landroid/widget/EdgeEffect;

    .line 29
    .line 30
    invoke-virtual {p0}, Landroid/widget/EdgeEffect;->finish()V

    .line 31
    .line 32
    .line 33
    return-void

    .line 34
    :cond_1
    iget-object v0, p0, Lcql;->e:Landroid/widget/EdgeEffect;

    .line 35
    .line 36
    invoke-virtual {v0}, Landroid/widget/EdgeEffect;->isFinished()Z

    .line 37
    .line 38
    .line 39
    move-result v0

    .line 40
    if-nez v0, :cond_2

    .line 41
    .line 42
    invoke-virtual {p1}, Landroid/graphics/Canvas;->save()I

    .line 43
    .line 44
    .line 45
    move-result v0

    .line 46
    invoke-virtual {p0}, Lcql;->getHeight()I

    .line 47
    .line 48
    .line 49
    move-result v1

    .line 50
    invoke-virtual {p0}, Lcql;->getPaddingTop()I

    .line 51
    .line 52
    .line 53
    move-result v2

    .line 54
    sub-int/2addr v1, v2

    .line 55
    invoke-virtual {p0}, Lcql;->getPaddingBottom()I

    .line 56
    .line 57
    .line 58
    move-result v2

    .line 59
    sub-int/2addr v1, v2

    .line 60
    invoke-virtual {p0}, Lcql;->getWidth()I

    .line 61
    .line 62
    .line 63
    move-result v2

    .line 64
    const/high16 v3, 0x43870000    # 270.0f

    .line 65
    .line 66
    invoke-virtual {p1, v3}, Landroid/graphics/Canvas;->rotate(F)V

    .line 67
    .line 68
    .line 69
    neg-int v3, v1

    .line 70
    invoke-virtual {p0}, Lcql;->getPaddingTop()I

    .line 71
    .line 72
    .line 73
    move-result v4

    .line 74
    add-int/2addr v3, v4

    .line 75
    iget v4, p0, Lcql;->r:F

    .line 76
    .line 77
    int-to-float v5, v2

    .line 78
    mul-float/2addr v4, v5

    .line 79
    int-to-float v3, v3

    .line 80
    invoke-virtual {p1, v3, v4}, Landroid/graphics/Canvas;->translate(FF)V

    .line 81
    .line 82
    .line 83
    iget-object v3, p0, Lcql;->e:Landroid/widget/EdgeEffect;

    .line 84
    .line 85
    invoke-virtual {v3, v1, v2}, Landroid/widget/EdgeEffect;->setSize(II)V

    .line 86
    .line 87
    .line 88
    iget-object v1, p0, Lcql;->e:Landroid/widget/EdgeEffect;

    .line 89
    .line 90
    invoke-virtual {v1, p1}, Landroid/widget/EdgeEffect;->draw(Landroid/graphics/Canvas;)Z

    .line 91
    .line 92
    .line 93
    move-result v1

    .line 94
    invoke-virtual {p1, v0}, Landroid/graphics/Canvas;->restoreToCount(I)V

    .line 95
    .line 96
    .line 97
    goto :goto_0

    .line 98
    :cond_2
    const/4 v1, 0x0

    .line 99
    :goto_0
    iget-object v0, p0, Lcql;->f:Landroid/widget/EdgeEffect;

    .line 100
    .line 101
    invoke-virtual {v0}, Landroid/widget/EdgeEffect;->isFinished()Z

    .line 102
    .line 103
    .line 104
    move-result v0

    .line 105
    if-nez v0, :cond_3

    .line 106
    .line 107
    invoke-virtual {p1}, Landroid/graphics/Canvas;->save()I

    .line 108
    .line 109
    .line 110
    move-result v0

    .line 111
    invoke-virtual {p0}, Lcql;->getWidth()I

    .line 112
    .line 113
    .line 114
    move-result v2

    .line 115
    invoke-virtual {p0}, Lcql;->getHeight()I

    .line 116
    .line 117
    .line 118
    move-result v3

    .line 119
    invoke-virtual {p0}, Lcql;->getPaddingTop()I

    .line 120
    .line 121
    .line 122
    move-result v4

    .line 123
    sub-int/2addr v3, v4

    .line 124
    invoke-virtual {p0}, Lcql;->getPaddingBottom()I

    .line 125
    .line 126
    .line 127
    move-result v4

    .line 128
    sub-int/2addr v3, v4

    .line 129
    const/high16 v4, 0x42b40000    # 90.0f

    .line 130
    .line 131
    invoke-virtual {p1, v4}, Landroid/graphics/Canvas;->rotate(F)V

    .line 132
    .line 133
    .line 134
    invoke-virtual {p0}, Lcql;->getPaddingTop()I

    .line 135
    .line 136
    .line 137
    move-result v4

    .line 138
    neg-int v4, v4

    .line 139
    iget v5, p0, Lcql;->s:F

    .line 140
    .line 141
    const/high16 v6, 0x3f800000    # 1.0f

    .line 142
    .line 143
    add-float/2addr v5, v6

    .line 144
    neg-float v5, v5

    .line 145
    int-to-float v6, v2

    .line 146
    int-to-float v4, v4

    .line 147
    mul-float/2addr v5, v6

    .line 148
    invoke-virtual {p1, v4, v5}, Landroid/graphics/Canvas;->translate(FF)V

    .line 149
    .line 150
    .line 151
    iget-object v4, p0, Lcql;->f:Landroid/widget/EdgeEffect;

    .line 152
    .line 153
    invoke-virtual {v4, v3, v2}, Landroid/widget/EdgeEffect;->setSize(II)V

    .line 154
    .line 155
    .line 156
    iget-object v2, p0, Lcql;->f:Landroid/widget/EdgeEffect;

    .line 157
    .line 158
    invoke-virtual {v2, p1}, Landroid/widget/EdgeEffect;->draw(Landroid/graphics/Canvas;)Z

    .line 159
    .line 160
    .line 161
    move-result v2

    .line 162
    or-int/2addr v1, v2

    .line 163
    invoke-virtual {p1, v0}, Landroid/graphics/Canvas;->restoreToCount(I)V

    .line 164
    .line 165
    .line 166
    :cond_3
    if-eqz v1, :cond_4

    .line 167
    .line 168
    invoke-virtual {p0}, Lcql;->postInvalidateOnAnimation()V

    .line 169
    .line 170
    .line 171
    :cond_4
    return-void
.end method

.method public e(Lcqh;)V
    .locals 1

    .line 1
    iget-object v0, p0, Lcql;->g:Ljava/util/List;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    new-instance v0, Ljava/util/ArrayList;

    .line 6
    .line 7
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 8
    .line 9
    .line 10
    iput-object v0, p0, Lcql;->g:Ljava/util/List;

    .line 11
    .line 12
    :cond_0
    iget-object p0, p0, Lcql;->g:Ljava/util/List;

    .line 13
    .line 14
    invoke-interface {p0, p1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 15
    .line 16
    .line 17
    return-void
.end method

.method public final f()V
    .locals 0

    .line 1
    iget-object p0, p0, Lcql;->g:Ljava/util/List;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-interface {p0}, Ljava/util/List;->clear()V

    .line 6
    .line 7
    .line 8
    :cond_0
    return-void
.end method

.method final g()V
    .locals 11

    .line 1
    iget-object v0, p0, Lcql;->b:Lcqb;

    .line 2
    .line 3
    invoke-virtual {v0}, Lcqb;->i()I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    iput v0, p0, Lcql;->j:I

    .line 8
    .line 9
    iget-object v1, p0, Lcql;->k:Ljava/util/ArrayList;

    .line 10
    .line 11
    invoke-virtual {v1}, Ljava/util/ArrayList;->size()I

    .line 12
    .line 13
    .line 14
    move-result v2

    .line 15
    iget v3, p0, Lcql;->d:I

    .line 16
    .line 17
    const/4 v4, 0x1

    .line 18
    shl-int/2addr v3, v4

    .line 19
    add-int/2addr v3, v4

    .line 20
    const/4 v5, 0x0

    .line 21
    if-ge v2, v3, :cond_0

    .line 22
    .line 23
    invoke-virtual {v1}, Ljava/util/ArrayList;->size()I

    .line 24
    .line 25
    .line 26
    move-result v2

    .line 27
    if-ge v2, v0, :cond_0

    .line 28
    .line 29
    move v2, v4

    .line 30
    goto :goto_0

    .line 31
    :cond_0
    move v2, v5

    .line 32
    :goto_0
    iget v3, p0, Lcql;->c:I

    .line 33
    .line 34
    move v6, v5

    .line 35
    move v7, v6

    .line 36
    :goto_1
    invoke-virtual {v1}, Ljava/util/ArrayList;->size()I

    .line 37
    .line 38
    .line 39
    move-result v8

    .line 40
    if-ge v6, v8, :cond_4

    .line 41
    .line 42
    invoke-virtual {v1, v6}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 43
    .line 44
    .line 45
    move-result-object v8

    .line 46
    check-cast v8, Lcqe;

    .line 47
    .line 48
    iget-object v9, p0, Lcql;->b:Lcqb;

    .line 49
    .line 50
    iget-object v10, v8, Lcqe;->a:Ljava/lang/Object;

    .line 51
    .line 52
    invoke-virtual {v9, v10}, Lcqb;->j(Ljava/lang/Object;)I

    .line 53
    .line 54
    .line 55
    move-result v9

    .line 56
    const/4 v10, -0x1

    .line 57
    if-eq v9, v10, :cond_3

    .line 58
    .line 59
    invoke-virtual {v1, v6}, Ljava/util/ArrayList;->remove(I)Ljava/lang/Object;

    .line 60
    .line 61
    .line 62
    add-int/lit8 v6, v6, -0x1

    .line 63
    .line 64
    if-nez v7, :cond_1

    .line 65
    .line 66
    iget-object v2, p0, Lcql;->b:Lcqb;

    .line 67
    .line 68
    invoke-virtual {v2, p0}, Lcqb;->e(Landroid/view/ViewGroup;)V

    .line 69
    .line 70
    .line 71
    :cond_1
    iget-object v2, p0, Lcql;->b:Lcqb;

    .line 72
    .line 73
    iget v7, v8, Lcqe;->b:I

    .line 74
    .line 75
    iget-object v9, v8, Lcqe;->a:Ljava/lang/Object;

    .line 76
    .line 77
    invoke-virtual {v2, p0, v7, v9}, Lcqb;->c(Landroid/view/ViewGroup;ILjava/lang/Object;)V

    .line 78
    .line 79
    .line 80
    iget v2, p0, Lcql;->c:I

    .line 81
    .line 82
    iget v7, v8, Lcqe;->b:I

    .line 83
    .line 84
    if-ne v2, v7, :cond_2

    .line 85
    .line 86
    add-int/2addr v10, v0

    .line 87
    invoke-static {v2, v10}, Ljava/lang/Math;->min(II)I

    .line 88
    .line 89
    .line 90
    move-result v2

    .line 91
    invoke-static {v5, v2}, Ljava/lang/Math;->max(II)I

    .line 92
    .line 93
    .line 94
    move-result v2

    .line 95
    move v3, v2

    .line 96
    :cond_2
    move v2, v4

    .line 97
    move v7, v2

    .line 98
    :cond_3
    add-int/2addr v6, v4

    .line 99
    goto :goto_1

    .line 100
    :cond_4
    if-eqz v7, :cond_5

    .line 101
    .line 102
    iget-object v0, p0, Lcql;->b:Lcqb;

    .line 103
    .line 104
    invoke-virtual {v0}, Lcqb;->g()V

    .line 105
    .line 106
    .line 107
    :cond_5
    sget-object v0, Lcql;->h:Ljava/util/Comparator;

    .line 108
    .line 109
    invoke-static {v1, v0}, Ljava/util/Collections;->sort(Ljava/util/List;Ljava/util/Comparator;)V

    .line 110
    .line 111
    .line 112
    if-eqz v2, :cond_8

    .line 113
    .line 114
    invoke-virtual {p0}, Lcql;->getChildCount()I

    .line 115
    .line 116
    .line 117
    move-result v0

    .line 118
    move v1, v5

    .line 119
    :goto_2
    if-ge v1, v0, :cond_7

    .line 120
    .line 121
    invoke-virtual {p0, v1}, Lcql;->getChildAt(I)Landroid/view/View;

    .line 122
    .line 123
    .line 124
    move-result-object v2

    .line 125
    invoke-virtual {v2}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 126
    .line 127
    .line 128
    move-result-object v2

    .line 129
    check-cast v2, Lcqf;

    .line 130
    .line 131
    iget-boolean v6, v2, Lcqf;->a:Z

    .line 132
    .line 133
    if-nez v6, :cond_6

    .line 134
    .line 135
    const/4 v6, 0x0

    .line 136
    iput v6, v2, Lcqf;->c:F

    .line 137
    .line 138
    :cond_6
    add-int/lit8 v1, v1, 0x1

    .line 139
    .line 140
    goto :goto_2

    .line 141
    :cond_7
    invoke-virtual {p0, v3, v5, v4, v5}, Lcql;->hI(IZZI)V

    .line 142
    .line 143
    .line 144
    invoke-virtual {p0}, Lcql;->requestLayout()V

    .line 145
    .line 146
    .line 147
    :cond_8
    return-void
.end method

.method protected final generateDefaultLayoutParams()Landroid/view/ViewGroup$LayoutParams;
    .locals 0

    .line 1
    new-instance p0, Lcqf;

    .line 2
    .line 3
    invoke-direct {p0}, Lcqf;-><init>()V

    .line 4
    .line 5
    .line 6
    return-object p0
.end method

.method public final generateLayoutParams(Landroid/util/AttributeSet;)Landroid/view/ViewGroup$LayoutParams;
    .locals 1

    .line 1
    new-instance v0, Lcqf;

    .line 2
    .line 3
    invoke-virtual {p0}, Lcql;->getContext()Landroid/content/Context;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    invoke-direct {v0, p0, p1}, Lcqf;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;)V

    .line 8
    .line 9
    .line 10
    return-object v0
.end method

.method protected final generateLayoutParams(Landroid/view/ViewGroup$LayoutParams;)Landroid/view/ViewGroup$LayoutParams;
    .locals 0

    .line 11
    new-instance p0, Lcqf;

    invoke-direct {p0}, Lcqf;-><init>()V

    return-object p0
.end method

.method protected final getChildDrawingOrder(II)I
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method protected h(IFI)V
    .locals 12

    .line 1
    iget v0, p0, Lcql;->O:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/4 v2, 0x1

    .line 5
    if-lez v0, :cond_5

    .line 6
    .line 7
    invoke-virtual {p0}, Lcql;->getScrollX()I

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    invoke-virtual {p0}, Lcql;->getPaddingLeft()I

    .line 12
    .line 13
    .line 14
    move-result v3

    .line 15
    invoke-virtual {p0}, Lcql;->getPaddingRight()I

    .line 16
    .line 17
    .line 18
    move-result v4

    .line 19
    invoke-virtual {p0}, Lcql;->getWidth()I

    .line 20
    .line 21
    .line 22
    move-result v5

    .line 23
    invoke-virtual {p0}, Lcql;->getChildCount()I

    .line 24
    .line 25
    .line 26
    move-result v6

    .line 27
    move v7, v1

    .line 28
    :goto_0
    if-ge v7, v6, :cond_5

    .line 29
    .line 30
    invoke-virtual {p0, v7}, Lcql;->getChildAt(I)Landroid/view/View;

    .line 31
    .line 32
    .line 33
    move-result-object v8

    .line 34
    invoke-virtual {v8}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 35
    .line 36
    .line 37
    move-result-object v9

    .line 38
    check-cast v9, Lcqf;

    .line 39
    .line 40
    iget-boolean v10, v9, Lcqf;->a:Z

    .line 41
    .line 42
    if-eqz v10, :cond_4

    .line 43
    .line 44
    iget v9, v9, Lcqf;->b:I

    .line 45
    .line 46
    and-int/lit8 v9, v9, 0x7

    .line 47
    .line 48
    if-eq v9, v2, :cond_2

    .line 49
    .line 50
    const/4 v10, 0x3

    .line 51
    if-eq v9, v10, :cond_1

    .line 52
    .line 53
    const/4 v10, 0x5

    .line 54
    if-eq v9, v10, :cond_0

    .line 55
    .line 56
    move v9, v3

    .line 57
    goto :goto_2

    .line 58
    :cond_0
    sub-int v9, v5, v4

    .line 59
    .line 60
    invoke-virtual {v8}, Landroid/view/View;->getMeasuredWidth()I

    .line 61
    .line 62
    .line 63
    move-result v10

    .line 64
    sub-int/2addr v9, v10

    .line 65
    invoke-virtual {v8}, Landroid/view/View;->getMeasuredWidth()I

    .line 66
    .line 67
    .line 68
    move-result v10

    .line 69
    add-int/2addr v4, v10

    .line 70
    goto :goto_1

    .line 71
    :cond_1
    invoke-virtual {v8}, Landroid/view/View;->getWidth()I

    .line 72
    .line 73
    .line 74
    move-result v9

    .line 75
    add-int/2addr v9, v3

    .line 76
    goto :goto_2

    .line 77
    :cond_2
    invoke-virtual {v8}, Landroid/view/View;->getMeasuredWidth()I

    .line 78
    .line 79
    .line 80
    move-result v9

    .line 81
    sub-int v9, v5, v9

    .line 82
    .line 83
    div-int/lit8 v9, v9, 0x2

    .line 84
    .line 85
    invoke-static {v9, v3}, Ljava/lang/Math;->max(II)I

    .line 86
    .line 87
    .line 88
    move-result v9

    .line 89
    :goto_1
    move v11, v9

    .line 90
    move v9, v3

    .line 91
    move v3, v11

    .line 92
    :goto_2
    add-int/2addr v3, v0

    .line 93
    invoke-virtual {v8}, Landroid/view/View;->getLeft()I

    .line 94
    .line 95
    .line 96
    move-result v10

    .line 97
    sub-int/2addr v3, v10

    .line 98
    if-eqz v3, :cond_3

    .line 99
    .line 100
    invoke-virtual {v8, v3}, Landroid/view/View;->offsetLeftAndRight(I)V

    .line 101
    .line 102
    .line 103
    :cond_3
    move v3, v9

    .line 104
    :cond_4
    add-int/lit8 v7, v7, 0x1

    .line 105
    .line 106
    goto :goto_0

    .line 107
    :cond_5
    iget-object v0, p0, Lcql;->g:Ljava/util/List;

    .line 108
    .line 109
    if-eqz v0, :cond_7

    .line 110
    .line 111
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 112
    .line 113
    .line 114
    move-result v0

    .line 115
    :goto_3
    if-ge v1, v0, :cond_7

    .line 116
    .line 117
    iget-object v3, p0, Lcql;->g:Ljava/util/List;

    .line 118
    .line 119
    invoke-interface {v3, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 120
    .line 121
    .line 122
    move-result-object v3

    .line 123
    check-cast v3, Lcqh;

    .line 124
    .line 125
    if-eqz v3, :cond_6

    .line 126
    .line 127
    invoke-interface {v3, p1, p2, p3}, Lcqh;->b(IFI)V

    .line 128
    .line 129
    .line 130
    :cond_6
    add-int/lit8 v1, v1, 0x1

    .line 131
    .line 132
    goto :goto_3

    .line 133
    :cond_7
    iput-boolean v2, p0, Lcql;->N:Z

    .line 134
    .line 135
    return-void
.end method

.method final hI(IZZI)V
    .locals 4

    .line 1
    iget-object v0, p0, Lcql;->b:Lcqb;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_8

    .line 5
    .line 6
    invoke-virtual {v0}, Lcqb;->i()I

    .line 7
    .line 8
    .line 9
    move-result v0

    .line 10
    if-lez v0, :cond_8

    .line 11
    .line 12
    if-nez p3, :cond_0

    .line 13
    .line 14
    iget p3, p0, Lcql;->c:I

    .line 15
    .line 16
    if-ne p3, p1, :cond_0

    .line 17
    .line 18
    iget-object p3, p0, Lcql;->k:Ljava/util/ArrayList;

    .line 19
    .line 20
    invoke-virtual {p3}, Ljava/util/ArrayList;->size()I

    .line 21
    .line 22
    .line 23
    move-result p3

    .line 24
    if-eqz p3, :cond_0

    .line 25
    .line 26
    invoke-direct {p0, v1}, Lcql;->B(Z)V

    .line 27
    .line 28
    .line 29
    goto :goto_2

    .line 30
    :cond_0
    if-gez p1, :cond_1

    .line 31
    .line 32
    move p1, v1

    .line 33
    goto :goto_0

    .line 34
    :cond_1
    iget-object p3, p0, Lcql;->b:Lcqb;

    .line 35
    .line 36
    invoke-virtual {p3}, Lcqb;->i()I

    .line 37
    .line 38
    .line 39
    move-result p3

    .line 40
    if-lt p1, p3, :cond_2

    .line 41
    .line 42
    iget-object p1, p0, Lcql;->b:Lcqb;

    .line 43
    .line 44
    invoke-virtual {p1}, Lcqb;->i()I

    .line 45
    .line 46
    .line 47
    move-result p1

    .line 48
    add-int/lit8 p1, p1, -0x1

    .line 49
    .line 50
    :cond_2
    :goto_0
    iget p3, p0, Lcql;->d:I

    .line 51
    .line 52
    iget v0, p0, Lcql;->c:I

    .line 53
    .line 54
    add-int v2, v0, p3

    .line 55
    .line 56
    const/4 v3, 0x1

    .line 57
    if-gt p1, v2, :cond_3

    .line 58
    .line 59
    sub-int/2addr v0, p3

    .line 60
    if-ge p1, v0, :cond_4

    .line 61
    .line 62
    :cond_3
    move p3, v1

    .line 63
    :goto_1
    iget-object v0, p0, Lcql;->k:Ljava/util/ArrayList;

    .line 64
    .line 65
    invoke-virtual {v0}, Ljava/util/ArrayList;->size()I

    .line 66
    .line 67
    .line 68
    move-result v2

    .line 69
    if-ge p3, v2, :cond_4

    .line 70
    .line 71
    invoke-virtual {v0, p3}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 72
    .line 73
    .line 74
    move-result-object v0

    .line 75
    check-cast v0, Lcqe;

    .line 76
    .line 77
    iput-boolean v3, v0, Lcqe;->c:Z

    .line 78
    .line 79
    add-int/lit8 p3, p3, 0x1

    .line 80
    .line 81
    goto :goto_1

    .line 82
    :cond_4
    iget p3, p0, Lcql;->c:I

    .line 83
    .line 84
    if-eq p3, p1, :cond_5

    .line 85
    .line 86
    move v1, v3

    .line 87
    :cond_5
    iget-boolean p3, p0, Lcql;->M:Z

    .line 88
    .line 89
    if-eqz p3, :cond_7

    .line 90
    .line 91
    iput p1, p0, Lcql;->c:I

    .line 92
    .line 93
    if-eqz v1, :cond_6

    .line 94
    .line 95
    invoke-direct {p0, p1}, Lcql;->y(I)V

    .line 96
    .line 97
    .line 98
    :cond_6
    invoke-virtual {p0}, Lcql;->requestLayout()V

    .line 99
    .line 100
    .line 101
    goto :goto_2

    .line 102
    :cond_7
    invoke-virtual {p0, p1}, Lcql;->j(I)V

    .line 103
    .line 104
    .line 105
    invoke-direct {p0, p1, p2, p4, v1}, Lcql;->A(IZIZ)V

    .line 106
    .line 107
    .line 108
    goto :goto_2

    .line 109
    :cond_8
    invoke-direct {p0, v1}, Lcql;->B(Z)V

    .line 110
    .line 111
    .line 112
    :goto_2
    return-void
.end method

.method public final hJ(I)V
    .locals 3

    .line 1
    iget v0, p0, Lcql;->Q:I

    .line 2
    .line 3
    if-eq v0, p1, :cond_1

    .line 4
    .line 5
    iput p1, p0, Lcql;->Q:I

    .line 6
    .line 7
    iget-object v0, p0, Lcql;->g:Ljava/util/List;

    .line 8
    .line 9
    if-eqz v0, :cond_1

    .line 10
    .line 11
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    const/4 v1, 0x0

    .line 16
    :goto_0
    if-ge v1, v0, :cond_1

    .line 17
    .line 18
    iget-object v2, p0, Lcql;->g:Ljava/util/List;

    .line 19
    .line 20
    invoke-interface {v2, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    move-result-object v2

    .line 24
    check-cast v2, Lcqh;

    .line 25
    .line 26
    if-eqz v2, :cond_0

    .line 27
    .line 28
    invoke-interface {v2, p1}, Lcqh;->a(I)V

    .line 29
    .line 30
    .line 31
    :cond_0
    add-int/lit8 v1, v1, 0x1

    .line 32
    .line 33
    goto :goto_0

    .line 34
    :cond_1
    return-void
.end method

.method final hK()Z
    .locals 2

    .line 1
    iget v0, p0, Lcql;->c:I

    .line 2
    .line 3
    if-lez v0, :cond_0

    .line 4
    .line 5
    add-int/lit8 v0, v0, -0x1

    .line 6
    .line 7
    const/4 v1, 0x1

    .line 8
    invoke-virtual {p0, v0, v1}, Lcql;->m(IZ)V

    .line 9
    .line 10
    .line 11
    goto :goto_0

    .line 12
    :cond_0
    const/4 v1, 0x0

    .line 13
    :goto_0
    return v1
.end method

.method final hL(Landroid/content/Context;)V
    .locals 4

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-virtual {p0, v0}, Lcql;->setWillNotDraw(Z)V

    .line 3
    .line 4
    .line 5
    const/high16 v0, 0x40000

    .line 6
    .line 7
    invoke-virtual {p0, v0}, Lcql;->setDescendantFocusability(I)V

    .line 8
    .line 9
    .line 10
    const/4 v0, 0x1

    .line 11
    invoke-virtual {p0, v0}, Lcql;->setFocusable(Z)V

    .line 12
    .line 13
    .line 14
    new-instance v1, Landroid/widget/Scroller;

    .line 15
    .line 16
    sget-object v2, Lcql;->i:Landroid/view/animation/Interpolator;

    .line 17
    .line 18
    invoke-direct {v1, p1, v2}, Landroid/widget/Scroller;-><init>(Landroid/content/Context;Landroid/view/animation/Interpolator;)V

    .line 19
    .line 20
    .line 21
    iput-object v1, p0, Lcql;->o:Landroid/widget/Scroller;

    .line 22
    .line 23
    invoke-static {p1}, Landroid/view/ViewConfiguration;->get(Landroid/content/Context;)Landroid/view/ViewConfiguration;

    .line 24
    .line 25
    .line 26
    move-result-object v1

    .line 27
    invoke-virtual {p1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 28
    .line 29
    .line 30
    move-result-object v2

    .line 31
    invoke-virtual {v2}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 32
    .line 33
    .line 34
    move-result-object v2

    .line 35
    iget v2, v2, Landroid/util/DisplayMetrics;->density:F

    .line 36
    .line 37
    invoke-virtual {v1}, Landroid/view/ViewConfiguration;->getScaledPagingTouchSlop()I

    .line 38
    .line 39
    .line 40
    move-result v3

    .line 41
    iput v3, p0, Lcql;->A:I

    .line 42
    .line 43
    const/high16 v3, 0x43c80000    # 400.0f

    .line 44
    .line 45
    mul-float/2addr v3, v2

    .line 46
    float-to-int v3, v3

    .line 47
    iput v3, p0, Lcql;->I:I

    .line 48
    .line 49
    invoke-virtual {v1}, Landroid/view/ViewConfiguration;->getScaledMaximumFlingVelocity()I

    .line 50
    .line 51
    .line 52
    move-result v1

    .line 53
    iput v1, p0, Lcql;->J:I

    .line 54
    .line 55
    new-instance v1, Landroid/widget/EdgeEffect;

    .line 56
    .line 57
    invoke-direct {v1, p1}, Landroid/widget/EdgeEffect;-><init>(Landroid/content/Context;)V

    .line 58
    .line 59
    .line 60
    iput-object v1, p0, Lcql;->e:Landroid/widget/EdgeEffect;

    .line 61
    .line 62
    new-instance v1, Landroid/widget/EdgeEffect;

    .line 63
    .line 64
    invoke-direct {v1, p1}, Landroid/widget/EdgeEffect;-><init>(Landroid/content/Context;)V

    .line 65
    .line 66
    .line 67
    iput-object v1, p0, Lcql;->f:Landroid/widget/EdgeEffect;

    .line 68
    .line 69
    const/high16 p1, 0x41c80000    # 25.0f

    .line 70
    .line 71
    mul-float/2addr p1, v2

    .line 72
    float-to-int p1, p1

    .line 73
    iput p1, p0, Lcql;->K:I

    .line 74
    .line 75
    add-float p1, v2, v2

    .line 76
    .line 77
    float-to-int p1, p1

    .line 78
    iput p1, p0, Lcql;->L:I

    .line 79
    .line 80
    const/high16 p1, 0x41800000    # 16.0f

    .line 81
    .line 82
    mul-float/2addr v2, p1

    .line 83
    float-to-int p1, v2

    .line 84
    iput p1, p0, Lcql;->y:I

    .line 85
    .line 86
    new-instance p1, Lcqg;

    .line 87
    .line 88
    invoke-direct {p1, p0}, Lcqg;-><init>(Lcql;)V

    .line 89
    .line 90
    .line 91
    invoke-static {p0, p1}, Lboz;->q(Landroid/view/View;Lbnb;)V

    .line 92
    .line 93
    .line 94
    invoke-virtual {p0}, Lcql;->getImportantForAccessibility()I

    .line 95
    .line 96
    .line 97
    move-result p1

    .line 98
    if-nez p1, :cond_0

    .line 99
    .line 100
    invoke-virtual {p0, v0}, Lcql;->setImportantForAccessibility(I)V

    .line 101
    .line 102
    .line 103
    :cond_0
    new-instance p1, Lcqc;

    .line 104
    .line 105
    invoke-direct {p1, p0}, Lcqc;-><init>(Lcql;)V

    .line 106
    .line 107
    .line 108
    invoke-static {p0, p1}, Lbop;->c(Landroid/view/View;Lbnw;)V

    .line 109
    .line 110
    .line 111
    return-void
.end method

.method public final i()V
    .locals 1

    .line 1
    iget v0, p0, Lcql;->c:I

    .line 2
    .line 3
    invoke-virtual {p0, v0}, Lcql;->j(I)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method final j(I)V
    .locals 17

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move/from16 v1, p1

    .line 4
    .line 5
    iget v2, v0, Lcql;->c:I

    .line 6
    .line 7
    if-eq v2, v1, :cond_0

    .line 8
    .line 9
    invoke-virtual {v0, v2}, Lcql;->d(I)Lcqe;

    .line 10
    .line 11
    .line 12
    move-result-object v2

    .line 13
    iput v1, v0, Lcql;->c:I

    .line 14
    .line 15
    goto :goto_0

    .line 16
    :cond_0
    const/4 v2, 0x0

    .line 17
    :goto_0
    iget-object v1, v0, Lcql;->b:Lcqb;

    .line 18
    .line 19
    if-eqz v1, :cond_2c

    .line 20
    .line 21
    iget-boolean v1, v0, Lcql;->v:Z

    .line 22
    .line 23
    if-nez v1, :cond_2c

    .line 24
    .line 25
    invoke-virtual {v0}, Lcql;->getWindowToken()Landroid/os/IBinder;

    .line 26
    .line 27
    .line 28
    move-result-object v1

    .line 29
    if-eqz v1, :cond_2c

    .line 30
    .line 31
    iget-object v1, v0, Lcql;->b:Lcqb;

    .line 32
    .line 33
    invoke-virtual {v1, v0}, Lcqb;->e(Landroid/view/ViewGroup;)V

    .line 34
    .line 35
    .line 36
    iget v1, v0, Lcql;->d:I

    .line 37
    .line 38
    iget v4, v0, Lcql;->c:I

    .line 39
    .line 40
    sub-int/2addr v4, v1

    .line 41
    const/4 v5, 0x0

    .line 42
    invoke-static {v5, v4}, Ljava/lang/Math;->max(II)I

    .line 43
    .line 44
    .line 45
    move-result v4

    .line 46
    iget-object v6, v0, Lcql;->b:Lcqb;

    .line 47
    .line 48
    invoke-virtual {v6}, Lcqb;->i()I

    .line 49
    .line 50
    .line 51
    move-result v6

    .line 52
    add-int/lit8 v7, v6, -0x1

    .line 53
    .line 54
    iget v8, v0, Lcql;->c:I

    .line 55
    .line 56
    add-int/2addr v8, v1

    .line 57
    invoke-static {v7, v8}, Ljava/lang/Math;->min(II)I

    .line 58
    .line 59
    .line 60
    move-result v1

    .line 61
    iget v7, v0, Lcql;->j:I

    .line 62
    .line 63
    if-ne v6, v7, :cond_2b

    .line 64
    .line 65
    move v7, v5

    .line 66
    :goto_1
    iget-object v8, v0, Lcql;->k:Ljava/util/ArrayList;

    .line 67
    .line 68
    invoke-virtual {v8}, Ljava/util/ArrayList;->size()I

    .line 69
    .line 70
    .line 71
    move-result v9

    .line 72
    if-ge v7, v9, :cond_2

    .line 73
    .line 74
    invoke-virtual {v8, v7}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 75
    .line 76
    .line 77
    move-result-object v9

    .line 78
    check-cast v9, Lcqe;

    .line 79
    .line 80
    iget v10, v9, Lcqe;->b:I

    .line 81
    .line 82
    iget v11, v0, Lcql;->c:I

    .line 83
    .line 84
    if-lt v10, v11, :cond_1

    .line 85
    .line 86
    if-eq v10, v11, :cond_3

    .line 87
    .line 88
    goto :goto_2

    .line 89
    :cond_1
    add-int/lit8 v7, v7, 0x1

    .line 90
    .line 91
    goto :goto_1

    .line 92
    :cond_2
    :goto_2
    const/4 v9, 0x0

    .line 93
    :cond_3
    if-nez v9, :cond_4

    .line 94
    .line 95
    if-lez v6, :cond_4

    .line 96
    .line 97
    iget v9, v0, Lcql;->c:I

    .line 98
    .line 99
    invoke-virtual {v0, v9, v7}, Lcql;->b(II)Lcqe;

    .line 100
    .line 101
    .line 102
    move-result-object v9

    .line 103
    :cond_4
    if-eqz v9, :cond_24

    .line 104
    .line 105
    add-int/lit8 v11, v7, -0x1

    .line 106
    .line 107
    if-ltz v11, :cond_5

    .line 108
    .line 109
    invoke-virtual {v8, v11}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 110
    .line 111
    .line 112
    move-result-object v12

    .line 113
    check-cast v12, Lcqe;

    .line 114
    .line 115
    goto :goto_3

    .line 116
    :cond_5
    const/4 v12, 0x0

    .line 117
    :goto_3
    invoke-direct {v0}, Lcql;->u()I

    .line 118
    .line 119
    .line 120
    move-result v13

    .line 121
    const/high16 v14, 0x40000000    # 2.0f

    .line 122
    .line 123
    if-gtz v13, :cond_6

    .line 124
    .line 125
    const/4 v15, 0x0

    .line 126
    goto :goto_4

    .line 127
    :cond_6
    iget v15, v9, Lcqe;->d:F

    .line 128
    .line 129
    sub-float v15, v14, v15

    .line 130
    .line 131
    invoke-virtual {v0}, Lcql;->getPaddingLeft()I

    .line 132
    .line 133
    .line 134
    move-result v3

    .line 135
    int-to-float v3, v3

    .line 136
    int-to-float v5, v13

    .line 137
    div-float/2addr v3, v5

    .line 138
    add-float/2addr v15, v3

    .line 139
    :goto_4
    iget v3, v0, Lcql;->c:I

    .line 140
    .line 141
    add-int/lit8 v3, v3, -0x1

    .line 142
    .line 143
    const/4 v5, 0x0

    .line 144
    :goto_5
    if-ltz v3, :cond_c

    .line 145
    .line 146
    cmpl-float v16, v5, v15

    .line 147
    .line 148
    if-ltz v16, :cond_8

    .line 149
    .line 150
    if-ge v3, v4, :cond_8

    .line 151
    .line 152
    if-eqz v12, :cond_c

    .line 153
    .line 154
    iget v10, v12, Lcqe;->b:I

    .line 155
    .line 156
    if-ne v3, v10, :cond_b

    .line 157
    .line 158
    iget-boolean v10, v12, Lcqe;->c:Z

    .line 159
    .line 160
    if-nez v10, :cond_b

    .line 161
    .line 162
    add-int/lit8 v10, v11, -0x1

    .line 163
    .line 164
    add-int/lit8 v7, v7, -0x1

    .line 165
    .line 166
    invoke-virtual {v8, v11}, Ljava/util/ArrayList;->remove(I)Ljava/lang/Object;

    .line 167
    .line 168
    .line 169
    iget-object v11, v0, Lcql;->b:Lcqb;

    .line 170
    .line 171
    iget-object v12, v12, Lcqe;->a:Ljava/lang/Object;

    .line 172
    .line 173
    invoke-virtual {v11, v0, v3, v12}, Lcqb;->c(Landroid/view/ViewGroup;ILjava/lang/Object;)V

    .line 174
    .line 175
    .line 176
    if-ltz v10, :cond_7

    .line 177
    .line 178
    invoke-virtual {v8, v10}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 179
    .line 180
    .line 181
    move-result-object v11

    .line 182
    check-cast v11, Lcqe;

    .line 183
    .line 184
    goto :goto_6

    .line 185
    :cond_7
    const/4 v11, 0x0

    .line 186
    :goto_6
    move-object v12, v11

    .line 187
    move v11, v10

    .line 188
    goto :goto_8

    .line 189
    :cond_8
    if-eqz v12, :cond_9

    .line 190
    .line 191
    iget v10, v12, Lcqe;->b:I

    .line 192
    .line 193
    if-ne v3, v10, :cond_9

    .line 194
    .line 195
    add-int/lit8 v11, v11, -0x1

    .line 196
    .line 197
    iget v10, v12, Lcqe;->d:F

    .line 198
    .line 199
    add-float/2addr v5, v10

    .line 200
    if-ltz v11, :cond_a

    .line 201
    .line 202
    invoke-virtual {v8, v11}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 203
    .line 204
    .line 205
    move-result-object v10

    .line 206
    check-cast v10, Lcqe;

    .line 207
    .line 208
    goto :goto_7

    .line 209
    :cond_9
    add-int/lit8 v7, v7, 0x1

    .line 210
    .line 211
    add-int/lit8 v10, v11, 0x1

    .line 212
    .line 213
    invoke-virtual {v0, v3, v10}, Lcql;->b(II)Lcqe;

    .line 214
    .line 215
    .line 216
    move-result-object v10

    .line 217
    iget v10, v10, Lcqe;->d:F

    .line 218
    .line 219
    add-float/2addr v5, v10

    .line 220
    if-ltz v11, :cond_a

    .line 221
    .line 222
    invoke-virtual {v8, v11}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 223
    .line 224
    .line 225
    move-result-object v10

    .line 226
    check-cast v10, Lcqe;

    .line 227
    .line 228
    :goto_7
    move-object v12, v10

    .line 229
    goto :goto_8

    .line 230
    :cond_a
    const/4 v12, 0x0

    .line 231
    :cond_b
    :goto_8
    add-int/lit8 v3, v3, -0x1

    .line 232
    .line 233
    goto :goto_5

    .line 234
    :cond_c
    const/16 v16, 0x0

    .line 235
    .line 236
    add-int/lit8 v3, v7, 0x1

    .line 237
    .line 238
    add-int/lit8 v7, v7, -0x1

    .line 239
    .line 240
    iget v4, v9, Lcqe;->d:F

    .line 241
    .line 242
    cmpg-float v5, v4, v14

    .line 243
    .line 244
    if-gez v5, :cond_14

    .line 245
    .line 246
    invoke-virtual {v8}, Ljava/util/ArrayList;->size()I

    .line 247
    .line 248
    .line 249
    move-result v5

    .line 250
    if-ge v3, v5, :cond_d

    .line 251
    .line 252
    invoke-virtual {v8, v3}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 253
    .line 254
    .line 255
    move-result-object v5

    .line 256
    check-cast v5, Lcqe;

    .line 257
    .line 258
    goto :goto_9

    .line 259
    :cond_d
    const/4 v5, 0x0

    .line 260
    :goto_9
    if-gtz v13, :cond_e

    .line 261
    .line 262
    move/from16 v10, v16

    .line 263
    .line 264
    goto :goto_a

    .line 265
    :cond_e
    invoke-virtual {v0}, Lcql;->getPaddingRight()I

    .line 266
    .line 267
    .line 268
    move-result v10

    .line 269
    int-to-float v10, v10

    .line 270
    int-to-float v11, v13

    .line 271
    div-float/2addr v10, v11

    .line 272
    add-float/2addr v10, v14

    .line 273
    :goto_a
    iget v11, v0, Lcql;->c:I

    .line 274
    .line 275
    add-int/lit8 v11, v11, 0x1

    .line 276
    .line 277
    move v12, v3

    .line 278
    :goto_b
    if-ge v11, v6, :cond_14

    .line 279
    .line 280
    cmpl-float v13, v4, v10

    .line 281
    .line 282
    if-ltz v13, :cond_10

    .line 283
    .line 284
    if-le v11, v1, :cond_10

    .line 285
    .line 286
    if-eqz v5, :cond_14

    .line 287
    .line 288
    iget v13, v5, Lcqe;->b:I

    .line 289
    .line 290
    if-ne v11, v13, :cond_13

    .line 291
    .line 292
    iget-boolean v13, v5, Lcqe;->c:Z

    .line 293
    .line 294
    if-nez v13, :cond_13

    .line 295
    .line 296
    invoke-virtual {v8, v12}, Ljava/util/ArrayList;->remove(I)Ljava/lang/Object;

    .line 297
    .line 298
    .line 299
    iget-object v13, v0, Lcql;->b:Lcqb;

    .line 300
    .line 301
    iget-object v5, v5, Lcqe;->a:Ljava/lang/Object;

    .line 302
    .line 303
    invoke-virtual {v13, v0, v11, v5}, Lcqb;->c(Landroid/view/ViewGroup;ILjava/lang/Object;)V

    .line 304
    .line 305
    .line 306
    invoke-virtual {v8}, Ljava/util/ArrayList;->size()I

    .line 307
    .line 308
    .line 309
    move-result v5

    .line 310
    if-ge v12, v5, :cond_f

    .line 311
    .line 312
    invoke-virtual {v8, v12}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 313
    .line 314
    .line 315
    move-result-object v5

    .line 316
    check-cast v5, Lcqe;

    .line 317
    .line 318
    goto :goto_d

    .line 319
    :cond_f
    const/4 v5, 0x0

    .line 320
    goto :goto_d

    .line 321
    :cond_10
    add-int/lit8 v13, v12, 0x1

    .line 322
    .line 323
    if-eqz v5, :cond_11

    .line 324
    .line 325
    iget v14, v5, Lcqe;->b:I

    .line 326
    .line 327
    if-ne v11, v14, :cond_11

    .line 328
    .line 329
    iget v5, v5, Lcqe;->d:F

    .line 330
    .line 331
    add-float/2addr v4, v5

    .line 332
    invoke-virtual {v8}, Ljava/util/ArrayList;->size()I

    .line 333
    .line 334
    .line 335
    move-result v5

    .line 336
    if-ge v13, v5, :cond_12

    .line 337
    .line 338
    invoke-virtual {v8, v13}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 339
    .line 340
    .line 341
    move-result-object v5

    .line 342
    check-cast v5, Lcqe;

    .line 343
    .line 344
    goto :goto_c

    .line 345
    :cond_11
    invoke-virtual {v0, v11, v12}, Lcql;->b(II)Lcqe;

    .line 346
    .line 347
    .line 348
    move-result-object v5

    .line 349
    iget v5, v5, Lcqe;->d:F

    .line 350
    .line 351
    add-float/2addr v4, v5

    .line 352
    invoke-virtual {v8}, Ljava/util/ArrayList;->size()I

    .line 353
    .line 354
    .line 355
    move-result v5

    .line 356
    if-ge v13, v5, :cond_12

    .line 357
    .line 358
    invoke-virtual {v8, v13}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 359
    .line 360
    .line 361
    move-result-object v5

    .line 362
    check-cast v5, Lcqe;

    .line 363
    .line 364
    goto :goto_c

    .line 365
    :cond_12
    const/4 v5, 0x0

    .line 366
    :goto_c
    move v12, v13

    .line 367
    :cond_13
    :goto_d
    add-int/lit8 v11, v11, 0x1

    .line 368
    .line 369
    goto :goto_b

    .line 370
    :cond_14
    iget-object v1, v0, Lcql;->b:Lcqb;

    .line 371
    .line 372
    invoke-virtual {v1}, Lcqb;->i()I

    .line 373
    .line 374
    .line 375
    move-result v1

    .line 376
    invoke-direct {v0}, Lcql;->u()I

    .line 377
    .line 378
    .line 379
    move-result v4

    .line 380
    if-lez v4, :cond_15

    .line 381
    .line 382
    int-to-float v4, v4

    .line 383
    div-float v10, v16, v4

    .line 384
    .line 385
    goto :goto_e

    .line 386
    :cond_15
    move/from16 v10, v16

    .line 387
    .line 388
    :goto_e
    const/high16 v4, 0x3f800000    # 1.0f

    .line 389
    .line 390
    if-eqz v2, :cond_1b

    .line 391
    .line 392
    iget v5, v2, Lcqe;->b:I

    .line 393
    .line 394
    iget v6, v9, Lcqe;->b:I

    .line 395
    .line 396
    if-ge v5, v6, :cond_18

    .line 397
    .line 398
    iget v6, v2, Lcqe;->e:F

    .line 399
    .line 400
    iget v2, v2, Lcqe;->d:F

    .line 401
    .line 402
    add-float/2addr v6, v2

    .line 403
    add-float/2addr v6, v10

    .line 404
    add-int/lit8 v5, v5, 0x1

    .line 405
    .line 406
    const/4 v2, 0x0

    .line 407
    :goto_f
    iget v11, v9, Lcqe;->b:I

    .line 408
    .line 409
    if-gt v5, v11, :cond_1b

    .line 410
    .line 411
    invoke-virtual {v8}, Ljava/util/ArrayList;->size()I

    .line 412
    .line 413
    .line 414
    move-result v11

    .line 415
    if-ge v2, v11, :cond_1b

    .line 416
    .line 417
    invoke-virtual {v8, v2}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 418
    .line 419
    .line 420
    move-result-object v11

    .line 421
    check-cast v11, Lcqe;

    .line 422
    .line 423
    :goto_10
    iget v12, v11, Lcqe;->b:I

    .line 424
    .line 425
    if-le v5, v12, :cond_16

    .line 426
    .line 427
    invoke-virtual {v8}, Ljava/util/ArrayList;->size()I

    .line 428
    .line 429
    .line 430
    move-result v12

    .line 431
    add-int/lit8 v12, v12, -0x1

    .line 432
    .line 433
    if-ge v2, v12, :cond_16

    .line 434
    .line 435
    add-int/lit8 v2, v2, 0x1

    .line 436
    .line 437
    invoke-virtual {v8, v2}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 438
    .line 439
    .line 440
    move-result-object v11

    .line 441
    check-cast v11, Lcqe;

    .line 442
    .line 443
    goto :goto_10

    .line 444
    :cond_16
    :goto_11
    iget v12, v11, Lcqe;->b:I

    .line 445
    .line 446
    if-ge v5, v12, :cond_17

    .line 447
    .line 448
    add-float v12, v10, v4

    .line 449
    .line 450
    add-float/2addr v6, v12

    .line 451
    add-int/lit8 v5, v5, 0x1

    .line 452
    .line 453
    goto :goto_11

    .line 454
    :cond_17
    iput v6, v11, Lcqe;->e:F

    .line 455
    .line 456
    iget v11, v11, Lcqe;->d:F

    .line 457
    .line 458
    add-float/2addr v11, v10

    .line 459
    add-float/2addr v6, v11

    .line 460
    add-int/lit8 v5, v5, 0x1

    .line 461
    .line 462
    goto :goto_f

    .line 463
    :cond_18
    if-le v5, v6, :cond_1b

    .line 464
    .line 465
    invoke-virtual {v8}, Ljava/util/ArrayList;->size()I

    .line 466
    .line 467
    .line 468
    move-result v6

    .line 469
    add-int/lit8 v6, v6, -0x1

    .line 470
    .line 471
    iget v2, v2, Lcqe;->e:F

    .line 472
    .line 473
    add-int/lit8 v5, v5, -0x1

    .line 474
    .line 475
    :goto_12
    iget v11, v9, Lcqe;->b:I

    .line 476
    .line 477
    if-lt v5, v11, :cond_1b

    .line 478
    .line 479
    if-ltz v6, :cond_1b

    .line 480
    .line 481
    invoke-virtual {v8, v6}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 482
    .line 483
    .line 484
    move-result-object v11

    .line 485
    check-cast v11, Lcqe;

    .line 486
    .line 487
    :goto_13
    iget v12, v11, Lcqe;->b:I

    .line 488
    .line 489
    if-ge v5, v12, :cond_19

    .line 490
    .line 491
    if-lez v6, :cond_19

    .line 492
    .line 493
    add-int/lit8 v6, v6, -0x1

    .line 494
    .line 495
    invoke-virtual {v8, v6}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 496
    .line 497
    .line 498
    move-result-object v11

    .line 499
    check-cast v11, Lcqe;

    .line 500
    .line 501
    goto :goto_13

    .line 502
    :cond_19
    :goto_14
    iget v12, v11, Lcqe;->b:I

    .line 503
    .line 504
    if-le v5, v12, :cond_1a

    .line 505
    .line 506
    add-float v12, v10, v4

    .line 507
    .line 508
    sub-float/2addr v2, v12

    .line 509
    add-int/lit8 v5, v5, -0x1

    .line 510
    .line 511
    goto :goto_14

    .line 512
    :cond_1a
    iget v12, v11, Lcqe;->d:F

    .line 513
    .line 514
    add-float/2addr v12, v10

    .line 515
    sub-float/2addr v2, v12

    .line 516
    iput v2, v11, Lcqe;->e:F

    .line 517
    .line 518
    add-int/lit8 v5, v5, -0x1

    .line 519
    .line 520
    goto :goto_12

    .line 521
    :cond_1b
    invoke-virtual {v8}, Ljava/util/ArrayList;->size()I

    .line 522
    .line 523
    .line 524
    move-result v2

    .line 525
    iget v5, v9, Lcqe;->e:F

    .line 526
    .line 527
    iget v6, v9, Lcqe;->b:I

    .line 528
    .line 529
    add-int/lit8 v11, v6, -0x1

    .line 530
    .line 531
    if-nez v6, :cond_1c

    .line 532
    .line 533
    move v12, v5

    .line 534
    goto :goto_15

    .line 535
    :cond_1c
    const v12, -0x800001

    .line 536
    .line 537
    .line 538
    :goto_15
    iput v12, v0, Lcql;->r:F

    .line 539
    .line 540
    add-int/lit8 v1, v1, -0x1

    .line 541
    .line 542
    const/high16 v12, -0x40800000    # -1.0f

    .line 543
    .line 544
    if-ne v6, v1, :cond_1d

    .line 545
    .line 546
    iget v6, v9, Lcqe;->d:F

    .line 547
    .line 548
    add-float/2addr v6, v5

    .line 549
    add-float/2addr v6, v12

    .line 550
    goto :goto_16

    .line 551
    :cond_1d
    const v6, 0x7f7fffff    # Float.MAX_VALUE

    .line 552
    .line 553
    .line 554
    :goto_16
    iput v6, v0, Lcql;->s:F

    .line 555
    .line 556
    :goto_17
    if-ltz v7, :cond_20

    .line 557
    .line 558
    invoke-virtual {v8, v7}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 559
    .line 560
    .line 561
    move-result-object v6

    .line 562
    check-cast v6, Lcqe;

    .line 563
    .line 564
    :goto_18
    iget v13, v6, Lcqe;->b:I

    .line 565
    .line 566
    if-le v11, v13, :cond_1e

    .line 567
    .line 568
    add-float v13, v10, v4

    .line 569
    .line 570
    sub-float/2addr v5, v13

    .line 571
    add-int/lit8 v11, v11, -0x1

    .line 572
    .line 573
    goto :goto_18

    .line 574
    :cond_1e
    iget v14, v6, Lcqe;->d:F

    .line 575
    .line 576
    add-float/2addr v14, v10

    .line 577
    sub-float/2addr v5, v14

    .line 578
    iput v5, v6, Lcqe;->e:F

    .line 579
    .line 580
    if-nez v13, :cond_1f

    .line 581
    .line 582
    iput v5, v0, Lcql;->r:F

    .line 583
    .line 584
    :cond_1f
    add-int/lit8 v11, v11, -0x1

    .line 585
    .line 586
    add-int/lit8 v7, v7, -0x1

    .line 587
    .line 588
    goto :goto_17

    .line 589
    :cond_20
    iget v5, v9, Lcqe;->e:F

    .line 590
    .line 591
    iget v6, v9, Lcqe;->d:F

    .line 592
    .line 593
    add-float/2addr v5, v6

    .line 594
    add-float/2addr v5, v10

    .line 595
    iget v6, v9, Lcqe;->b:I

    .line 596
    .line 597
    add-int/lit8 v6, v6, 0x1

    .line 598
    .line 599
    :goto_19
    if-ge v3, v2, :cond_23

    .line 600
    .line 601
    invoke-virtual {v8, v3}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 602
    .line 603
    .line 604
    move-result-object v7

    .line 605
    check-cast v7, Lcqe;

    .line 606
    .line 607
    :goto_1a
    iget v11, v7, Lcqe;->b:I

    .line 608
    .line 609
    if-ge v6, v11, :cond_21

    .line 610
    .line 611
    add-float v11, v10, v4

    .line 612
    .line 613
    add-float/2addr v5, v11

    .line 614
    add-int/lit8 v6, v6, 0x1

    .line 615
    .line 616
    goto :goto_1a

    .line 617
    :cond_21
    if-ne v11, v1, :cond_22

    .line 618
    .line 619
    iget v11, v7, Lcqe;->d:F

    .line 620
    .line 621
    add-float/2addr v11, v5

    .line 622
    add-float/2addr v11, v12

    .line 623
    iput v11, v0, Lcql;->s:F

    .line 624
    .line 625
    :cond_22
    iput v5, v7, Lcqe;->e:F

    .line 626
    .line 627
    iget v7, v7, Lcqe;->d:F

    .line 628
    .line 629
    add-float/2addr v7, v10

    .line 630
    add-float/2addr v5, v7

    .line 631
    add-int/lit8 v6, v6, 0x1

    .line 632
    .line 633
    add-int/lit8 v3, v3, 0x1

    .line 634
    .line 635
    goto :goto_19

    .line 636
    :cond_23
    iget-object v1, v0, Lcql;->b:Lcqb;

    .line 637
    .line 638
    iget v2, v0, Lcql;->c:I

    .line 639
    .line 640
    iget-object v3, v9, Lcqe;->a:Ljava/lang/Object;

    .line 641
    .line 642
    invoke-virtual {v1, v0, v2, v3}, Lcqb;->d(Landroid/view/ViewGroup;ILjava/lang/Object;)V

    .line 643
    .line 644
    .line 645
    goto :goto_1b

    .line 646
    :cond_24
    const/16 v16, 0x0

    .line 647
    .line 648
    :goto_1b
    iget-object v1, v0, Lcql;->b:Lcqb;

    .line 649
    .line 650
    invoke-virtual {v1}, Lcqb;->g()V

    .line 651
    .line 652
    .line 653
    invoke-virtual {v0}, Lcql;->getChildCount()I

    .line 654
    .line 655
    .line 656
    move-result v1

    .line 657
    const/4 v2, 0x0

    .line 658
    :goto_1c
    if-ge v2, v1, :cond_26

    .line 659
    .line 660
    invoke-virtual {v0, v2}, Lcql;->getChildAt(I)Landroid/view/View;

    .line 661
    .line 662
    .line 663
    move-result-object v3

    .line 664
    invoke-virtual {v3}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 665
    .line 666
    .line 667
    move-result-object v4

    .line 668
    check-cast v4, Lcqf;

    .line 669
    .line 670
    iput v2, v4, Lcqf;->f:I

    .line 671
    .line 672
    iget-boolean v5, v4, Lcqf;->a:Z

    .line 673
    .line 674
    if-nez v5, :cond_25

    .line 675
    .line 676
    iget v5, v4, Lcqf;->c:F

    .line 677
    .line 678
    cmpl-float v5, v5, v16

    .line 679
    .line 680
    if-nez v5, :cond_25

    .line 681
    .line 682
    invoke-virtual {v0, v3}, Lcql;->c(Landroid/view/View;)Lcqe;

    .line 683
    .line 684
    .line 685
    move-result-object v3

    .line 686
    if-eqz v3, :cond_25

    .line 687
    .line 688
    iget v5, v3, Lcqe;->d:F

    .line 689
    .line 690
    iput v5, v4, Lcqf;->c:F

    .line 691
    .line 692
    iget v3, v3, Lcqe;->b:I

    .line 693
    .line 694
    iput v3, v4, Lcqf;->e:I

    .line 695
    .line 696
    :cond_25
    add-int/lit8 v2, v2, 0x1

    .line 697
    .line 698
    goto :goto_1c

    .line 699
    :cond_26
    invoke-virtual {v0}, Lcql;->hasFocus()Z

    .line 700
    .line 701
    .line 702
    move-result v1

    .line 703
    if-eqz v1, :cond_2c

    .line 704
    .line 705
    invoke-virtual {v0}, Lcql;->findFocus()Landroid/view/View;

    .line 706
    .line 707
    .line 708
    move-result-object v1

    .line 709
    if-eqz v1, :cond_28

    .line 710
    .line 711
    :goto_1d
    invoke-virtual {v1}, Landroid/view/View;->getParent()Landroid/view/ViewParent;

    .line 712
    .line 713
    .line 714
    move-result-object v2

    .line 715
    if-eq v2, v0, :cond_27

    .line 716
    .line 717
    instance-of v1, v2, Landroid/view/View;

    .line 718
    .line 719
    if-eqz v1, :cond_28

    .line 720
    .line 721
    move-object v1, v2

    .line 722
    check-cast v1, Landroid/view/View;

    .line 723
    .line 724
    goto :goto_1d

    .line 725
    :cond_27
    invoke-virtual {v0, v1}, Lcql;->c(Landroid/view/View;)Lcqe;

    .line 726
    .line 727
    .line 728
    move-result-object v3

    .line 729
    goto :goto_1e

    .line 730
    :cond_28
    const/4 v3, 0x0

    .line 731
    :goto_1e
    if-eqz v3, :cond_29

    .line 732
    .line 733
    iget v1, v3, Lcqe;->b:I

    .line 734
    .line 735
    iget v2, v0, Lcql;->c:I

    .line 736
    .line 737
    if-eq v1, v2, :cond_2c

    .line 738
    .line 739
    :cond_29
    const/4 v5, 0x0

    .line 740
    :goto_1f
    invoke-virtual {v0}, Lcql;->getChildCount()I

    .line 741
    .line 742
    .line 743
    move-result v1

    .line 744
    if-ge v5, v1, :cond_2c

    .line 745
    .line 746
    invoke-virtual {v0, v5}, Lcql;->getChildAt(I)Landroid/view/View;

    .line 747
    .line 748
    .line 749
    move-result-object v1

    .line 750
    invoke-virtual {v0, v1}, Lcql;->c(Landroid/view/View;)Lcqe;

    .line 751
    .line 752
    .line 753
    move-result-object v2

    .line 754
    if-eqz v2, :cond_2a

    .line 755
    .line 756
    iget v2, v2, Lcqe;->b:I

    .line 757
    .line 758
    iget v3, v0, Lcql;->c:I

    .line 759
    .line 760
    if-ne v2, v3, :cond_2a

    .line 761
    .line 762
    const/4 v2, 0x2

    .line 763
    invoke-virtual {v1, v2}, Landroid/view/View;->requestFocus(I)Z

    .line 764
    .line 765
    .line 766
    move-result v1

    .line 767
    if-nez v1, :cond_2c

    .line 768
    .line 769
    :cond_2a
    add-int/lit8 v5, v5, 0x1

    .line 770
    .line 771
    goto :goto_1f

    .line 772
    :cond_2b
    :try_start_0
    invoke-virtual {v0}, Lcql;->getResources()Landroid/content/res/Resources;

    .line 773
    .line 774
    .line 775
    move-result-object v1

    .line 776
    invoke-virtual {v0}, Lcql;->getId()I

    .line 777
    .line 778
    .line 779
    move-result v2

    .line 780
    invoke-virtual {v1, v2}, Landroid/content/res/Resources;->getResourceName(I)Ljava/lang/String;

    .line 781
    .line 782
    .line 783
    move-result-object v1
    :try_end_0
    .catch Landroid/content/res/Resources$NotFoundException; {:try_start_0 .. :try_end_0} :catch_0

    .line 784
    goto :goto_20

    .line 785
    :catch_0
    invoke-virtual {v0}, Lcql;->getId()I

    .line 786
    .line 787
    .line 788
    move-result v1

    .line 789
    invoke-static {v1}, Ljava/lang/Integer;->toHexString(I)Ljava/lang/String;

    .line 790
    .line 791
    .line 792
    move-result-object v1

    .line 793
    :goto_20
    new-instance v2, Ljava/lang/IllegalStateException;

    .line 794
    .line 795
    new-instance v3, Ljava/lang/StringBuilder;

    .line 796
    .line 797
    const-string v4, "The application\'s PagerAdapter changed the adapter\'s contents without calling PagerAdapter#notifyDataSetChanged! Expected adapter item count: "

    .line 798
    .line 799
    invoke-direct {v3, v4}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 800
    .line 801
    .line 802
    iget v4, v0, Lcql;->j:I

    .line 803
    .line 804
    invoke-virtual {v3, v4}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 805
    .line 806
    .line 807
    const-string v4, ", found: "

    .line 808
    .line 809
    invoke-virtual {v3, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 810
    .line 811
    .line 812
    invoke-virtual {v3, v6}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 813
    .line 814
    .line 815
    const-string v4, " Pager id: "

    .line 816
    .line 817
    invoke-virtual {v3, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 818
    .line 819
    .line 820
    invoke-virtual {v3, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 821
    .line 822
    .line 823
    const-string v1, " Pager class: "

    .line 824
    .line 825
    invoke-virtual {v3, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 826
    .line 827
    .line 828
    invoke-virtual {v0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 829
    .line 830
    .line 831
    move-result-object v1

    .line 832
    invoke-virtual {v3, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 833
    .line 834
    .line 835
    const-string v1, " Problematic adapter: "

    .line 836
    .line 837
    invoke-virtual {v3, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 838
    .line 839
    .line 840
    iget-object v0, v0, Lcql;->b:Lcqb;

    .line 841
    .line 842
    invoke-virtual {v0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 843
    .line 844
    .line 845
    move-result-object v0

    .line 846
    invoke-virtual {v3, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 847
    .line 848
    .line 849
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 850
    .line 851
    .line 852
    move-result-object v0

    .line 853
    invoke-direct {v2, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 854
    .line 855
    .line 856
    throw v2

    .line 857
    :cond_2c
    return-void
.end method

.method public k(Lcqb;)V
    .locals 6

    .line 1
    iget-object v0, p0, Lcql;->b:Lcqb;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    const/4 v2, 0x0

    .line 5
    if-eqz v0, :cond_3

    .line 6
    .line 7
    const/4 v3, 0x0

    .line 8
    invoke-virtual {v0, v3}, Lcqb;->l(Landroid/database/DataSetObserver;)V

    .line 9
    .line 10
    .line 11
    iget-object v0, p0, Lcql;->b:Lcqb;

    .line 12
    .line 13
    invoke-virtual {v0, p0}, Lcqb;->e(Landroid/view/ViewGroup;)V

    .line 14
    .line 15
    .line 16
    move v0, v2

    .line 17
    :goto_0
    iget-object v3, p0, Lcql;->k:Ljava/util/ArrayList;

    .line 18
    .line 19
    invoke-virtual {v3}, Ljava/util/ArrayList;->size()I

    .line 20
    .line 21
    .line 22
    move-result v4

    .line 23
    if-ge v0, v4, :cond_0

    .line 24
    .line 25
    invoke-virtual {v3, v0}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 26
    .line 27
    .line 28
    move-result-object v3

    .line 29
    check-cast v3, Lcqe;

    .line 30
    .line 31
    iget-object v4, p0, Lcql;->b:Lcqb;

    .line 32
    .line 33
    iget v5, v3, Lcqe;->b:I

    .line 34
    .line 35
    iget-object v3, v3, Lcqe;->a:Ljava/lang/Object;

    .line 36
    .line 37
    invoke-virtual {v4, p0, v5, v3}, Lcqb;->c(Landroid/view/ViewGroup;ILjava/lang/Object;)V

    .line 38
    .line 39
    .line 40
    add-int/lit8 v0, v0, 0x1

    .line 41
    .line 42
    goto :goto_0

    .line 43
    :cond_0
    iget-object v0, p0, Lcql;->b:Lcqb;

    .line 44
    .line 45
    invoke-virtual {v0}, Lcqb;->g()V

    .line 46
    .line 47
    .line 48
    invoke-virtual {v3}, Ljava/util/ArrayList;->clear()V

    .line 49
    .line 50
    .line 51
    move v0, v2

    .line 52
    :goto_1
    invoke-virtual {p0}, Lcql;->getChildCount()I

    .line 53
    .line 54
    .line 55
    move-result v3

    .line 56
    if-ge v0, v3, :cond_2

    .line 57
    .line 58
    invoke-virtual {p0, v0}, Lcql;->getChildAt(I)Landroid/view/View;

    .line 59
    .line 60
    .line 61
    move-result-object v3

    .line 62
    invoke-virtual {v3}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 63
    .line 64
    .line 65
    move-result-object v3

    .line 66
    check-cast v3, Lcqf;

    .line 67
    .line 68
    iget-boolean v3, v3, Lcqf;->a:Z

    .line 69
    .line 70
    if-nez v3, :cond_1

    .line 71
    .line 72
    invoke-virtual {p0, v0}, Lcql;->removeViewAt(I)V

    .line 73
    .line 74
    .line 75
    add-int/lit8 v0, v0, -0x1

    .line 76
    .line 77
    :cond_1
    add-int/2addr v0, v1

    .line 78
    goto :goto_1

    .line 79
    :cond_2
    iput v2, p0, Lcql;->c:I

    .line 80
    .line 81
    invoke-virtual {p0, v2, v2}, Lcql;->scrollTo(II)V

    .line 82
    .line 83
    .line 84
    :cond_3
    iput-object p1, p0, Lcql;->b:Lcqb;

    .line 85
    .line 86
    iput v2, p0, Lcql;->j:I

    .line 87
    .line 88
    if-eqz p1, :cond_7

    .line 89
    .line 90
    iget-object p1, p0, Lcql;->q:Lcqi;

    .line 91
    .line 92
    if-nez p1, :cond_4

    .line 93
    .line 94
    new-instance p1, Lcqi;

    .line 95
    .line 96
    invoke-direct {p1, p0}, Lcqi;-><init>(Lcql;)V

    .line 97
    .line 98
    .line 99
    iput-object p1, p0, Lcql;->q:Lcqi;

    .line 100
    .line 101
    :cond_4
    iget-object v0, p0, Lcql;->b:Lcqb;

    .line 102
    .line 103
    invoke-virtual {v0, p1}, Lcqb;->l(Landroid/database/DataSetObserver;)V

    .line 104
    .line 105
    .line 106
    iput-boolean v2, p0, Lcql;->v:Z

    .line 107
    .line 108
    iget-boolean p1, p0, Lcql;->M:Z

    .line 109
    .line 110
    iput-boolean v1, p0, Lcql;->M:Z

    .line 111
    .line 112
    iget-object v0, p0, Lcql;->b:Lcqb;

    .line 113
    .line 114
    invoke-virtual {v0}, Lcqb;->i()I

    .line 115
    .line 116
    .line 117
    move-result v0

    .line 118
    iput v0, p0, Lcql;->j:I

    .line 119
    .line 120
    iget v0, p0, Lcql;->n:I

    .line 121
    .line 122
    if-ltz v0, :cond_5

    .line 123
    .line 124
    iget-object p1, p0, Lcql;->b:Lcqb;

    .line 125
    .line 126
    invoke-virtual {p1}, Lcqb;->h()V

    .line 127
    .line 128
    .line 129
    iget p1, p0, Lcql;->n:I

    .line 130
    .line 131
    invoke-virtual {p0, p1, v2, v1, v2}, Lcql;->hI(IZZI)V

    .line 132
    .line 133
    .line 134
    const/4 p1, -0x1

    .line 135
    iput p1, p0, Lcql;->n:I

    .line 136
    .line 137
    goto :goto_2

    .line 138
    :cond_5
    if-nez p1, :cond_6

    .line 139
    .line 140
    invoke-virtual {p0}, Lcql;->i()V

    .line 141
    .line 142
    .line 143
    goto :goto_2

    .line 144
    :cond_6
    invoke-virtual {p0}, Lcql;->requestLayout()V

    .line 145
    .line 146
    .line 147
    :cond_7
    :goto_2
    return-void
.end method

.method public l(I)V
    .locals 2

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-boolean v0, p0, Lcql;->v:Z

    .line 3
    .line 4
    iget-boolean v1, p0, Lcql;->M:Z

    .line 5
    .line 6
    xor-int/lit8 v1, v1, 0x1

    .line 7
    .line 8
    invoke-virtual {p0, p1, v1, v0, v0}, Lcql;->hI(IZZI)V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public m(IZ)V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-boolean v0, p0, Lcql;->v:Z

    .line 3
    .line 4
    invoke-virtual {p0, p1, p2, v0, v0}, Lcql;->hI(IZZI)V

    .line 5
    .line 6
    .line 7
    return-void
.end method

.method protected final onAttachedToWindow()V
    .locals 1

    .line 1
    invoke-super {p0}, Landroid/view/ViewGroup;->onAttachedToWindow()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x1

    .line 5
    iput-boolean v0, p0, Lcql;->M:Z

    .line 6
    .line 7
    return-void
.end method

.method protected final onDetachedFromWindow()V
    .locals 1

    .line 1
    iget-object v0, p0, Lcql;->P:Ljava/lang/Runnable;

    .line 2
    .line 3
    invoke-virtual {p0, v0}, Lcql;->removeCallbacks(Ljava/lang/Runnable;)Z

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Lcql;->o:Landroid/widget/Scroller;

    .line 7
    .line 8
    if-eqz v0, :cond_0

    .line 9
    .line 10
    invoke-virtual {v0}, Landroid/widget/Scroller;->isFinished()Z

    .line 11
    .line 12
    .line 13
    move-result v0

    .line 14
    if-nez v0, :cond_0

    .line 15
    .line 16
    iget-object v0, p0, Lcql;->o:Landroid/widget/Scroller;

    .line 17
    .line 18
    invoke-virtual {v0}, Landroid/widget/Scroller;->abortAnimation()V

    .line 19
    .line 20
    .line 21
    :cond_0
    invoke-super {p0}, Landroid/view/ViewGroup;->onDetachedFromWindow()V

    .line 22
    .line 23
    .line 24
    return-void
.end method

.method public onInterceptTouchEvent(Landroid/view/MotionEvent;)Z
    .locals 13

    .line 1
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getAction()I

    .line 2
    .line 3
    .line 4
    move-result v1

    .line 5
    and-int/lit16 v1, v1, 0xff

    .line 6
    .line 7
    const/4 v2, 0x3

    .line 8
    const/4 v6, 0x0

    .line 9
    if-eq v1, v2, :cond_e

    .line 10
    .line 11
    const/4 v7, 0x1

    .line 12
    if-eq v1, v7, :cond_e

    .line 13
    .line 14
    const/4 v2, 0x2

    .line 15
    const/4 v3, 0x0

    .line 16
    if-eqz v1, :cond_8

    .line 17
    .line 18
    iget-boolean v4, p0, Lcql;->w:Z

    .line 19
    .line 20
    if-eqz v4, :cond_0

    .line 21
    .line 22
    move v6, v7

    .line 23
    return v6

    .line 24
    :cond_0
    iget-boolean v4, p0, Lcql;->x:Z

    .line 25
    .line 26
    if-nez v4, :cond_f

    .line 27
    .line 28
    if-eq v1, v2, :cond_1

    .line 29
    .line 30
    const/4 v2, 0x6

    .line 31
    if-ne v1, v2, :cond_c

    .line 32
    .line 33
    invoke-direct/range {p0 .. p1}, Lcql;->z(Landroid/view/MotionEvent;)V

    .line 34
    .line 35
    .line 36
    goto/16 :goto_2

    .line 37
    .line 38
    :cond_1
    iget v1, p0, Lcql;->G:I

    .line 39
    .line 40
    const/4 v2, -0x1

    .line 41
    if-eq v1, v2, :cond_c

    .line 42
    .line 43
    invoke-virtual {p1, v1}, Landroid/view/MotionEvent;->findPointerIndex(I)I

    .line 44
    .line 45
    .line 46
    move-result v1

    .line 47
    invoke-virtual {p1, v1}, Landroid/view/MotionEvent;->getX(I)F

    .line 48
    .line 49
    .line 50
    move-result v8

    .line 51
    iget v2, p0, Lcql;->C:F

    .line 52
    .line 53
    sub-float v2, v8, v2

    .line 54
    .line 55
    invoke-static {v2}, Ljava/lang/Math;->abs(F)F

    .line 56
    .line 57
    .line 58
    move-result v9

    .line 59
    invoke-virtual {p1, v1}, Landroid/view/MotionEvent;->getY(I)F

    .line 60
    .line 61
    .line 62
    move-result v10

    .line 63
    iget v1, p0, Lcql;->F:F

    .line 64
    .line 65
    sub-float v1, v10, v1

    .line 66
    .line 67
    cmpl-float v11, v2, v3

    .line 68
    .line 69
    invoke-static {v1}, Ljava/lang/Math;->abs(F)F

    .line 70
    .line 71
    .line 72
    move-result v12

    .line 73
    if-eqz v11, :cond_4

    .line 74
    .line 75
    iget v1, p0, Lcql;->C:F

    .line 76
    .line 77
    iget-boolean v4, p0, Lcql;->B:Z

    .line 78
    .line 79
    if-nez v4, :cond_3

    .line 80
    .line 81
    iget v4, p0, Lcql;->z:I

    .line 82
    .line 83
    int-to-float v4, v4

    .line 84
    cmpg-float v4, v1, v4

    .line 85
    .line 86
    if-gez v4, :cond_2

    .line 87
    .line 88
    if-gtz v11, :cond_4

    .line 89
    .line 90
    :cond_2
    invoke-virtual {p0}, Lcql;->getWidth()I

    .line 91
    .line 92
    .line 93
    move-result v4

    .line 94
    iget v5, p0, Lcql;->z:I

    .line 95
    .line 96
    sub-int/2addr v4, v5

    .line 97
    int-to-float v4, v4

    .line 98
    cmpl-float v1, v1, v4

    .line 99
    .line 100
    if-lez v1, :cond_3

    .line 101
    .line 102
    cmpg-float v1, v2, v3

    .line 103
    .line 104
    if-ltz v1, :cond_4

    .line 105
    .line 106
    :cond_3
    float-to-int v3, v2

    .line 107
    float-to-int v4, v8

    .line 108
    float-to-int v5, v10

    .line 109
    const/4 v2, 0x0

    .line 110
    move-object v1, p0

    .line 111
    move-object v0, p0

    .line 112
    invoke-virtual/range {v0 .. v5}, Lcql;->q(Landroid/view/View;ZIII)Z

    .line 113
    .line 114
    .line 115
    move-result v1

    .line 116
    if-eqz v1, :cond_4

    .line 117
    .line 118
    iput v8, p0, Lcql;->C:F

    .line 119
    .line 120
    iput v10, p0, Lcql;->D:F

    .line 121
    .line 122
    iput-boolean v7, p0, Lcql;->x:Z

    .line 123
    .line 124
    return v6

    .line 125
    :cond_4
    iget v1, p0, Lcql;->A:I

    .line 126
    .line 127
    int-to-float v1, v1

    .line 128
    cmpl-float v2, v9, v1

    .line 129
    .line 130
    if-lez v2, :cond_6

    .line 131
    .line 132
    const/high16 v2, 0x3f000000    # 0.5f

    .line 133
    .line 134
    mul-float/2addr v9, v2

    .line 135
    cmpl-float v2, v9, v12

    .line 136
    .line 137
    if-lez v2, :cond_6

    .line 138
    .line 139
    iput-boolean v7, p0, Lcql;->w:Z

    .line 140
    .line 141
    invoke-direct {p0}, Lcql;->F()V

    .line 142
    .line 143
    .line 144
    invoke-virtual {p0, v7}, Lcql;->hJ(I)V

    .line 145
    .line 146
    .line 147
    iget v1, p0, Lcql;->E:F

    .line 148
    .line 149
    if-lez v11, :cond_5

    .line 150
    .line 151
    iget v2, p0, Lcql;->A:I

    .line 152
    .line 153
    int-to-float v2, v2

    .line 154
    add-float/2addr v1, v2

    .line 155
    goto :goto_0

    .line 156
    :cond_5
    iget v2, p0, Lcql;->A:I

    .line 157
    .line 158
    int-to-float v2, v2

    .line 159
    sub-float/2addr v1, v2

    .line 160
    :goto_0
    iput v1, p0, Lcql;->C:F

    .line 161
    .line 162
    iput v10, p0, Lcql;->D:F

    .line 163
    .line 164
    invoke-direct {p0, v7}, Lcql;->B(Z)V

    .line 165
    .line 166
    .line 167
    goto :goto_1

    .line 168
    :cond_6
    cmpl-float v1, v12, v1

    .line 169
    .line 170
    if-lez v1, :cond_7

    .line 171
    .line 172
    iput-boolean v7, p0, Lcql;->x:Z

    .line 173
    .line 174
    :cond_7
    :goto_1
    iget-boolean v1, p0, Lcql;->w:Z

    .line 175
    .line 176
    if-eqz v1, :cond_c

    .line 177
    .line 178
    invoke-direct {p0, v8, v10}, Lcql;->D(FF)Z

    .line 179
    .line 180
    .line 181
    move-result v1

    .line 182
    if-eqz v1, :cond_c

    .line 183
    .line 184
    invoke-virtual {p0}, Lcql;->postInvalidateOnAnimation()V

    .line 185
    .line 186
    .line 187
    goto/16 :goto_2

    .line 188
    .line 189
    :cond_8
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getX()F

    .line 190
    .line 191
    .line 192
    move-result v1

    .line 193
    iput v1, p0, Lcql;->E:F

    .line 194
    .line 195
    iput v1, p0, Lcql;->C:F

    .line 196
    .line 197
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getY()F

    .line 198
    .line 199
    .line 200
    move-result v1

    .line 201
    iput v1, p0, Lcql;->F:F

    .line 202
    .line 203
    iput v1, p0, Lcql;->D:F

    .line 204
    .line 205
    invoke-virtual {p1, v6}, Landroid/view/MotionEvent;->getPointerId(I)I

    .line 206
    .line 207
    .line 208
    move-result v1

    .line 209
    iput v1, p0, Lcql;->G:I

    .line 210
    .line 211
    iput-boolean v6, p0, Lcql;->x:Z

    .line 212
    .line 213
    iput-boolean v7, p0, Lcql;->p:Z

    .line 214
    .line 215
    iget-object v1, p0, Lcql;->o:Landroid/widget/Scroller;

    .line 216
    .line 217
    invoke-virtual {v1}, Landroid/widget/Scroller;->computeScrollOffset()Z

    .line 218
    .line 219
    .line 220
    iget v1, p0, Lcql;->Q:I

    .line 221
    .line 222
    if-ne v1, v2, :cond_9

    .line 223
    .line 224
    iget-object v1, p0, Lcql;->o:Landroid/widget/Scroller;

    .line 225
    .line 226
    invoke-virtual {v1}, Landroid/widget/Scroller;->getFinalX()I

    .line 227
    .line 228
    .line 229
    move-result v1

    .line 230
    iget-object v2, p0, Lcql;->o:Landroid/widget/Scroller;

    .line 231
    .line 232
    invoke-virtual {v2}, Landroid/widget/Scroller;->getCurrX()I

    .line 233
    .line 234
    .line 235
    move-result v2

    .line 236
    sub-int/2addr v1, v2

    .line 237
    invoke-static {v1}, Ljava/lang/Math;->abs(I)I

    .line 238
    .line 239
    .line 240
    move-result v1

    .line 241
    iget v2, p0, Lcql;->L:I

    .line 242
    .line 243
    if-le v1, v2, :cond_9

    .line 244
    .line 245
    iget-object v1, p0, Lcql;->o:Landroid/widget/Scroller;

    .line 246
    .line 247
    invoke-virtual {v1}, Landroid/widget/Scroller;->abortAnimation()V

    .line 248
    .line 249
    .line 250
    iput-boolean v6, p0, Lcql;->v:Z

    .line 251
    .line 252
    invoke-virtual {p0}, Lcql;->i()V

    .line 253
    .line 254
    .line 255
    iput-boolean v7, p0, Lcql;->w:Z

    .line 256
    .line 257
    invoke-direct {p0}, Lcql;->F()V

    .line 258
    .line 259
    .line 260
    invoke-virtual {p0, v7}, Lcql;->hJ(I)V

    .line 261
    .line 262
    .line 263
    goto :goto_2

    .line 264
    :cond_9
    iget-object v1, p0, Lcql;->e:Landroid/widget/EdgeEffect;

    .line 265
    .line 266
    invoke-static {v1}, Lbqh;->b(Landroid/widget/EdgeEffect;)F

    .line 267
    .line 268
    .line 269
    move-result v1

    .line 270
    cmpl-float v1, v1, v3

    .line 271
    .line 272
    if-nez v1, :cond_a

    .line 273
    .line 274
    iget-object v1, p0, Lcql;->f:Landroid/widget/EdgeEffect;

    .line 275
    .line 276
    invoke-static {v1}, Lbqh;->b(Landroid/widget/EdgeEffect;)F

    .line 277
    .line 278
    .line 279
    move-result v1

    .line 280
    cmpl-float v1, v1, v3

    .line 281
    .line 282
    if-nez v1, :cond_a

    .line 283
    .line 284
    invoke-direct {p0, v6}, Lcql;->x(Z)V

    .line 285
    .line 286
    .line 287
    iput-boolean v6, p0, Lcql;->w:Z

    .line 288
    .line 289
    goto :goto_2

    .line 290
    :cond_a
    iput-boolean v7, p0, Lcql;->w:Z

    .line 291
    .line 292
    invoke-virtual {p0, v7}, Lcql;->hJ(I)V

    .line 293
    .line 294
    .line 295
    iget-object v1, p0, Lcql;->e:Landroid/widget/EdgeEffect;

    .line 296
    .line 297
    invoke-static {v1}, Lbqh;->b(Landroid/widget/EdgeEffect;)F

    .line 298
    .line 299
    .line 300
    move-result v1

    .line 301
    cmpl-float v1, v1, v3

    .line 302
    .line 303
    if-eqz v1, :cond_b

    .line 304
    .line 305
    iget-object v1, p0, Lcql;->e:Landroid/widget/EdgeEffect;

    .line 306
    .line 307
    iget v2, p0, Lcql;->D:F

    .line 308
    .line 309
    invoke-virtual {p0}, Lcql;->getHeight()I

    .line 310
    .line 311
    .line 312
    move-result v4

    .line 313
    int-to-float v4, v4

    .line 314
    div-float/2addr v2, v4

    .line 315
    const/high16 v4, 0x3f800000    # 1.0f

    .line 316
    .line 317
    sub-float/2addr v4, v2

    .line 318
    invoke-static {v1, v3, v4}, Lbqh;->c(Landroid/widget/EdgeEffect;FF)F

    .line 319
    .line 320
    .line 321
    :cond_b
    iget-object v1, p0, Lcql;->f:Landroid/widget/EdgeEffect;

    .line 322
    .line 323
    invoke-static {v1}, Lbqh;->b(Landroid/widget/EdgeEffect;)F

    .line 324
    .line 325
    .line 326
    move-result v1

    .line 327
    cmpl-float v1, v1, v3

    .line 328
    .line 329
    if-eqz v1, :cond_c

    .line 330
    .line 331
    iget-object v1, p0, Lcql;->f:Landroid/widget/EdgeEffect;

    .line 332
    .line 333
    iget v2, p0, Lcql;->D:F

    .line 334
    .line 335
    invoke-virtual {p0}, Lcql;->getHeight()I

    .line 336
    .line 337
    .line 338
    move-result v4

    .line 339
    int-to-float v4, v4

    .line 340
    div-float/2addr v2, v4

    .line 341
    invoke-static {v1, v3, v2}, Lbqh;->c(Landroid/widget/EdgeEffect;FF)F

    .line 342
    .line 343
    .line 344
    :cond_c
    :goto_2
    iget-object v1, p0, Lcql;->H:Landroid/view/VelocityTracker;

    .line 345
    .line 346
    if-nez v1, :cond_d

    .line 347
    .line 348
    invoke-static {}, Landroid/view/VelocityTracker;->obtain()Landroid/view/VelocityTracker;

    .line 349
    .line 350
    .line 351
    move-result-object v1

    .line 352
    iput-object v1, p0, Lcql;->H:Landroid/view/VelocityTracker;

    .line 353
    .line 354
    :cond_d
    invoke-virtual {v1, p1}, Landroid/view/VelocityTracker;->addMovement(Landroid/view/MotionEvent;)V

    .line 355
    .line 356
    .line 357
    iget-boolean v6, p0, Lcql;->w:Z

    .line 358
    .line 359
    goto :goto_3

    .line 360
    :cond_e
    invoke-direct {p0}, Lcql;->E()Z

    .line 361
    .line 362
    .line 363
    :cond_f
    :goto_3
    return v6
.end method

.method protected final onLayout(ZIIII)V
    .locals 17

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    invoke-virtual {v0}, Lcql;->getChildCount()I

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    invoke-virtual {v0}, Lcql;->getPaddingLeft()I

    .line 8
    .line 9
    .line 10
    move-result v2

    .line 11
    invoke-virtual {v0}, Lcql;->getPaddingTop()I

    .line 12
    .line 13
    .line 14
    move-result v3

    .line 15
    invoke-virtual {v0}, Lcql;->getPaddingRight()I

    .line 16
    .line 17
    .line 18
    move-result v4

    .line 19
    invoke-virtual {v0}, Lcql;->getPaddingBottom()I

    .line 20
    .line 21
    .line 22
    move-result v5

    .line 23
    invoke-virtual {v0}, Lcql;->getScrollX()I

    .line 24
    .line 25
    .line 26
    move-result v6

    .line 27
    const/4 v7, 0x0

    .line 28
    move v8, v7

    .line 29
    move v9, v8

    .line 30
    :goto_0
    sub-int v10, p5, p3

    .line 31
    .line 32
    sub-int v11, p4, p2

    .line 33
    .line 34
    const/16 v12, 0x8

    .line 35
    .line 36
    if-ge v8, v1, :cond_7

    .line 37
    .line 38
    invoke-virtual {v0, v8}, Lcql;->getChildAt(I)Landroid/view/View;

    .line 39
    .line 40
    .line 41
    move-result-object v13

    .line 42
    invoke-virtual {v13}, Landroid/view/View;->getVisibility()I

    .line 43
    .line 44
    .line 45
    move-result v14

    .line 46
    if-eq v14, v12, :cond_6

    .line 47
    .line 48
    invoke-virtual {v13}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 49
    .line 50
    .line 51
    move-result-object v12

    .line 52
    check-cast v12, Lcqf;

    .line 53
    .line 54
    iget-boolean v14, v12, Lcqf;->a:Z

    .line 55
    .line 56
    if-eqz v14, :cond_6

    .line 57
    .line 58
    iget v12, v12, Lcqf;->b:I

    .line 59
    .line 60
    and-int/lit8 v14, v12, 0x7

    .line 61
    .line 62
    and-int/lit8 v12, v12, 0x70

    .line 63
    .line 64
    const/4 v15, 0x1

    .line 65
    if-eq v14, v15, :cond_2

    .line 66
    .line 67
    const/4 v15, 0x3

    .line 68
    if-eq v14, v15, :cond_1

    .line 69
    .line 70
    const/4 v15, 0x5

    .line 71
    if-eq v14, v15, :cond_0

    .line 72
    .line 73
    move v11, v2

    .line 74
    goto :goto_2

    .line 75
    :cond_0
    sub-int/2addr v11, v4

    .line 76
    invoke-virtual {v13}, Landroid/view/View;->getMeasuredWidth()I

    .line 77
    .line 78
    .line 79
    move-result v14

    .line 80
    sub-int/2addr v11, v14

    .line 81
    invoke-virtual {v13}, Landroid/view/View;->getMeasuredWidth()I

    .line 82
    .line 83
    .line 84
    move-result v14

    .line 85
    add-int/2addr v4, v14

    .line 86
    goto :goto_1

    .line 87
    :cond_1
    invoke-virtual {v13}, Landroid/view/View;->getMeasuredWidth()I

    .line 88
    .line 89
    .line 90
    move-result v11

    .line 91
    add-int/2addr v11, v2

    .line 92
    goto :goto_2

    .line 93
    :cond_2
    invoke-virtual {v13}, Landroid/view/View;->getMeasuredWidth()I

    .line 94
    .line 95
    .line 96
    move-result v14

    .line 97
    sub-int/2addr v11, v14

    .line 98
    div-int/lit8 v11, v11, 0x2

    .line 99
    .line 100
    invoke-static {v11, v2}, Ljava/lang/Math;->max(II)I

    .line 101
    .line 102
    .line 103
    move-result v11

    .line 104
    :goto_1
    move/from16 v16, v11

    .line 105
    .line 106
    move v11, v2

    .line 107
    move/from16 v2, v16

    .line 108
    .line 109
    :goto_2
    const/16 v14, 0x10

    .line 110
    .line 111
    if-eq v12, v14, :cond_5

    .line 112
    .line 113
    const/16 v14, 0x30

    .line 114
    .line 115
    if-eq v12, v14, :cond_4

    .line 116
    .line 117
    const/16 v14, 0x50

    .line 118
    .line 119
    if-eq v12, v14, :cond_3

    .line 120
    .line 121
    move v10, v3

    .line 122
    goto :goto_4

    .line 123
    :cond_3
    sub-int/2addr v10, v5

    .line 124
    invoke-virtual {v13}, Landroid/view/View;->getMeasuredHeight()I

    .line 125
    .line 126
    .line 127
    move-result v12

    .line 128
    sub-int/2addr v10, v12

    .line 129
    invoke-virtual {v13}, Landroid/view/View;->getMeasuredHeight()I

    .line 130
    .line 131
    .line 132
    move-result v12

    .line 133
    add-int/2addr v5, v12

    .line 134
    goto :goto_3

    .line 135
    :cond_4
    invoke-virtual {v13}, Landroid/view/View;->getMeasuredHeight()I

    .line 136
    .line 137
    .line 138
    move-result v10

    .line 139
    add-int/2addr v10, v3

    .line 140
    goto :goto_4

    .line 141
    :cond_5
    invoke-virtual {v13}, Landroid/view/View;->getMeasuredHeight()I

    .line 142
    .line 143
    .line 144
    move-result v12

    .line 145
    sub-int/2addr v10, v12

    .line 146
    div-int/lit8 v10, v10, 0x2

    .line 147
    .line 148
    invoke-static {v10, v3}, Ljava/lang/Math;->max(II)I

    .line 149
    .line 150
    .line 151
    move-result v10

    .line 152
    :goto_3
    move/from16 v16, v10

    .line 153
    .line 154
    move v10, v3

    .line 155
    move/from16 v3, v16

    .line 156
    .line 157
    :goto_4
    add-int/2addr v2, v6

    .line 158
    invoke-virtual {v13}, Landroid/view/View;->getMeasuredWidth()I

    .line 159
    .line 160
    .line 161
    move-result v12

    .line 162
    add-int/2addr v12, v2

    .line 163
    invoke-virtual {v13}, Landroid/view/View;->getMeasuredHeight()I

    .line 164
    .line 165
    .line 166
    move-result v14

    .line 167
    add-int/2addr v14, v3

    .line 168
    invoke-virtual {v13, v2, v3, v12, v14}, Landroid/view/View;->layout(IIII)V

    .line 169
    .line 170
    .line 171
    add-int/lit8 v9, v9, 0x1

    .line 172
    .line 173
    move v3, v10

    .line 174
    move v2, v11

    .line 175
    :cond_6
    add-int/lit8 v8, v8, 0x1

    .line 176
    .line 177
    goto/16 :goto_0

    .line 178
    .line 179
    :cond_7
    sub-int/2addr v11, v2

    .line 180
    sub-int/2addr v11, v4

    .line 181
    move v4, v7

    .line 182
    :goto_5
    if-ge v4, v1, :cond_a

    .line 183
    .line 184
    invoke-virtual {v0, v4}, Lcql;->getChildAt(I)Landroid/view/View;

    .line 185
    .line 186
    .line 187
    move-result-object v6

    .line 188
    invoke-virtual {v6}, Landroid/view/View;->getVisibility()I

    .line 189
    .line 190
    .line 191
    move-result v8

    .line 192
    if-eq v8, v12, :cond_9

    .line 193
    .line 194
    invoke-virtual {v6}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 195
    .line 196
    .line 197
    move-result-object v8

    .line 198
    check-cast v8, Lcqf;

    .line 199
    .line 200
    iget-boolean v13, v8, Lcqf;->a:Z

    .line 201
    .line 202
    if-nez v13, :cond_9

    .line 203
    .line 204
    invoke-virtual {v0, v6}, Lcql;->c(Landroid/view/View;)Lcqe;

    .line 205
    .line 206
    .line 207
    move-result-object v13

    .line 208
    if-eqz v13, :cond_9

    .line 209
    .line 210
    int-to-float v14, v11

    .line 211
    iget v13, v13, Lcqe;->e:F

    .line 212
    .line 213
    mul-float/2addr v13, v14

    .line 214
    float-to-int v13, v13

    .line 215
    add-int/2addr v13, v2

    .line 216
    iget-boolean v15, v8, Lcqf;->d:Z

    .line 217
    .line 218
    if-eqz v15, :cond_8

    .line 219
    .line 220
    iput-boolean v7, v8, Lcqf;->d:Z

    .line 221
    .line 222
    iget v8, v8, Lcqf;->c:F

    .line 223
    .line 224
    mul-float/2addr v14, v8

    .line 225
    sub-int v8, v10, v3

    .line 226
    .line 227
    sub-int/2addr v8, v5

    .line 228
    float-to-int v14, v14

    .line 229
    const/high16 v15, 0x40000000    # 2.0f

    .line 230
    .line 231
    invoke-static {v14, v15}, Landroid/view/View$MeasureSpec;->makeMeasureSpec(II)I

    .line 232
    .line 233
    .line 234
    move-result v14

    .line 235
    invoke-static {v8, v15}, Landroid/view/View$MeasureSpec;->makeMeasureSpec(II)I

    .line 236
    .line 237
    .line 238
    move-result v8

    .line 239
    invoke-virtual {v6, v14, v8}, Landroid/view/View;->measure(II)V

    .line 240
    .line 241
    .line 242
    :cond_8
    invoke-virtual {v6}, Landroid/view/View;->getMeasuredWidth()I

    .line 243
    .line 244
    .line 245
    move-result v8

    .line 246
    add-int/2addr v8, v13

    .line 247
    invoke-virtual {v6}, Landroid/view/View;->getMeasuredHeight()I

    .line 248
    .line 249
    .line 250
    move-result v14

    .line 251
    add-int/2addr v14, v3

    .line 252
    invoke-virtual {v6, v13, v3, v8, v14}, Landroid/view/View;->layout(IIII)V

    .line 253
    .line 254
    .line 255
    :cond_9
    add-int/lit8 v4, v4, 0x1

    .line 256
    .line 257
    goto :goto_5

    .line 258
    :cond_a
    iput v9, v0, Lcql;->O:I

    .line 259
    .line 260
    iget-boolean v1, v0, Lcql;->M:Z

    .line 261
    .line 262
    if-eqz v1, :cond_b

    .line 263
    .line 264
    iget v1, v0, Lcql;->c:I

    .line 265
    .line 266
    invoke-direct {v0, v1, v7, v7, v7}, Lcql;->A(IZIZ)V

    .line 267
    .line 268
    .line 269
    :cond_b
    iput-boolean v7, v0, Lcql;->M:Z

    .line 270
    .line 271
    return-void
.end method

.method protected onMeasure(II)V
    .locals 16

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    move/from16 v2, p1

    .line 5
    .line 6
    invoke-static {v1, v2}, Lcql;->getDefaultSize(II)I

    .line 7
    .line 8
    .line 9
    move-result v2

    .line 10
    move/from16 v3, p2

    .line 11
    .line 12
    invoke-static {v1, v3}, Lcql;->getDefaultSize(II)I

    .line 13
    .line 14
    .line 15
    move-result v3

    .line 16
    invoke-virtual {v0, v2, v3}, Lcql;->setMeasuredDimension(II)V

    .line 17
    .line 18
    .line 19
    invoke-virtual {v0}, Lcql;->getMeasuredWidth()I

    .line 20
    .line 21
    .line 22
    move-result v2

    .line 23
    div-int/lit8 v3, v2, 0xa

    .line 24
    .line 25
    iget v4, v0, Lcql;->y:I

    .line 26
    .line 27
    invoke-static {v3, v4}, Ljava/lang/Math;->min(II)I

    .line 28
    .line 29
    .line 30
    move-result v3

    .line 31
    iput v3, v0, Lcql;->z:I

    .line 32
    .line 33
    invoke-virtual {v0}, Lcql;->getPaddingLeft()I

    .line 34
    .line 35
    .line 36
    move-result v3

    .line 37
    sub-int/2addr v2, v3

    .line 38
    invoke-virtual {v0}, Lcql;->getPaddingRight()I

    .line 39
    .line 40
    .line 41
    move-result v3

    .line 42
    sub-int/2addr v2, v3

    .line 43
    invoke-virtual {v0}, Lcql;->getMeasuredHeight()I

    .line 44
    .line 45
    .line 46
    move-result v3

    .line 47
    invoke-virtual {v0}, Lcql;->getPaddingTop()I

    .line 48
    .line 49
    .line 50
    move-result v4

    .line 51
    sub-int/2addr v3, v4

    .line 52
    invoke-virtual {v0}, Lcql;->getPaddingBottom()I

    .line 53
    .line 54
    .line 55
    move-result v4

    .line 56
    sub-int/2addr v3, v4

    .line 57
    invoke-virtual {v0}, Lcql;->getChildCount()I

    .line 58
    .line 59
    .line 60
    move-result v4

    .line 61
    move v5, v1

    .line 62
    :goto_0
    const/16 v6, 0x8

    .line 63
    .line 64
    const/4 v7, 0x1

    .line 65
    const/high16 v8, 0x40000000    # 2.0f

    .line 66
    .line 67
    if-ge v5, v4, :cond_a

    .line 68
    .line 69
    invoke-virtual {v0, v5}, Lcql;->getChildAt(I)Landroid/view/View;

    .line 70
    .line 71
    .line 72
    move-result-object v9

    .line 73
    invoke-virtual {v9}, Landroid/view/View;->getVisibility()I

    .line 74
    .line 75
    .line 76
    move-result v10

    .line 77
    if-eq v10, v6, :cond_9

    .line 78
    .line 79
    invoke-virtual {v9}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 80
    .line 81
    .line 82
    move-result-object v6

    .line 83
    check-cast v6, Lcqf;

    .line 84
    .line 85
    if-eqz v6, :cond_9

    .line 86
    .line 87
    iget-boolean v10, v6, Lcqf;->a:Z

    .line 88
    .line 89
    if-eqz v10, :cond_9

    .line 90
    .line 91
    iget v10, v6, Lcqf;->b:I

    .line 92
    .line 93
    and-int/lit8 v11, v10, 0x7

    .line 94
    .line 95
    and-int/lit8 v10, v10, 0x70

    .line 96
    .line 97
    const/16 v12, 0x30

    .line 98
    .line 99
    if-eq v10, v12, :cond_0

    .line 100
    .line 101
    const/16 v12, 0x50

    .line 102
    .line 103
    if-eq v10, v12, :cond_0

    .line 104
    .line 105
    move v10, v1

    .line 106
    goto :goto_1

    .line 107
    :cond_0
    move v10, v7

    .line 108
    :goto_1
    const/4 v12, 0x3

    .line 109
    if-eq v11, v12, :cond_1

    .line 110
    .line 111
    const/4 v12, 0x5

    .line 112
    if-eq v11, v12, :cond_1

    .line 113
    .line 114
    move v7, v1

    .line 115
    :cond_1
    const/high16 v11, -0x80000000

    .line 116
    .line 117
    if-eqz v10, :cond_2

    .line 118
    .line 119
    move v12, v11

    .line 120
    move v11, v8

    .line 121
    goto :goto_2

    .line 122
    :cond_2
    if-eqz v7, :cond_3

    .line 123
    .line 124
    move v12, v8

    .line 125
    goto :goto_2

    .line 126
    :cond_3
    move v12, v11

    .line 127
    :goto_2
    iget v13, v6, Lcqf;->width:I

    .line 128
    .line 129
    const/4 v14, -0x1

    .line 130
    const/4 v15, -0x2

    .line 131
    if-eq v13, v15, :cond_5

    .line 132
    .line 133
    iget v11, v6, Lcqf;->width:I

    .line 134
    .line 135
    if-eq v11, v14, :cond_4

    .line 136
    .line 137
    iget v11, v6, Lcqf;->width:I

    .line 138
    .line 139
    move v13, v11

    .line 140
    goto :goto_3

    .line 141
    :cond_4
    move v13, v2

    .line 142
    :goto_3
    move v11, v8

    .line 143
    goto :goto_4

    .line 144
    :cond_5
    move v13, v2

    .line 145
    :goto_4
    iget v1, v6, Lcqf;->height:I

    .line 146
    .line 147
    if-eq v1, v15, :cond_7

    .line 148
    .line 149
    iget v1, v6, Lcqf;->height:I

    .line 150
    .line 151
    if-eq v1, v14, :cond_6

    .line 152
    .line 153
    iget v1, v6, Lcqf;->height:I

    .line 154
    .line 155
    goto :goto_5

    .line 156
    :cond_6
    move v1, v3

    .line 157
    goto :goto_5

    .line 158
    :cond_7
    move v1, v3

    .line 159
    move v8, v12

    .line 160
    :goto_5
    invoke-static {v13, v11}, Landroid/view/View$MeasureSpec;->makeMeasureSpec(II)I

    .line 161
    .line 162
    .line 163
    move-result v6

    .line 164
    invoke-static {v1, v8}, Landroid/view/View$MeasureSpec;->makeMeasureSpec(II)I

    .line 165
    .line 166
    .line 167
    move-result v1

    .line 168
    invoke-virtual {v9, v6, v1}, Landroid/view/View;->measure(II)V

    .line 169
    .line 170
    .line 171
    if-eqz v10, :cond_8

    .line 172
    .line 173
    invoke-virtual {v9}, Landroid/view/View;->getMeasuredHeight()I

    .line 174
    .line 175
    .line 176
    move-result v1

    .line 177
    sub-int/2addr v3, v1

    .line 178
    goto :goto_6

    .line 179
    :cond_8
    if-eqz v7, :cond_9

    .line 180
    .line 181
    invoke-virtual {v9}, Landroid/view/View;->getMeasuredWidth()I

    .line 182
    .line 183
    .line 184
    move-result v1

    .line 185
    sub-int/2addr v2, v1

    .line 186
    :cond_9
    :goto_6
    add-int/lit8 v5, v5, 0x1

    .line 187
    .line 188
    const/4 v1, 0x0

    .line 189
    goto :goto_0

    .line 190
    :cond_a
    invoke-static {v3, v8}, Landroid/view/View$MeasureSpec;->makeMeasureSpec(II)I

    .line 191
    .line 192
    .line 193
    move-result v1

    .line 194
    iput-boolean v7, v0, Lcql;->t:Z

    .line 195
    .line 196
    invoke-virtual {v0}, Lcql;->i()V

    .line 197
    .line 198
    .line 199
    const/4 v3, 0x0

    .line 200
    iput-boolean v3, v0, Lcql;->t:Z

    .line 201
    .line 202
    invoke-virtual {v0}, Lcql;->getChildCount()I

    .line 203
    .line 204
    .line 205
    move-result v4

    .line 206
    :goto_7
    if-ge v3, v4, :cond_d

    .line 207
    .line 208
    invoke-virtual {v0, v3}, Lcql;->getChildAt(I)Landroid/view/View;

    .line 209
    .line 210
    .line 211
    move-result-object v5

    .line 212
    invoke-virtual {v5}, Landroid/view/View;->getVisibility()I

    .line 213
    .line 214
    .line 215
    move-result v7

    .line 216
    if-eq v7, v6, :cond_c

    .line 217
    .line 218
    invoke-virtual {v5}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 219
    .line 220
    .line 221
    move-result-object v7

    .line 222
    check-cast v7, Lcqf;

    .line 223
    .line 224
    if-eqz v7, :cond_b

    .line 225
    .line 226
    iget-boolean v9, v7, Lcqf;->a:Z

    .line 227
    .line 228
    if-nez v9, :cond_c

    .line 229
    .line 230
    :cond_b
    int-to-float v9, v2

    .line 231
    iget v7, v7, Lcqf;->c:F

    .line 232
    .line 233
    mul-float/2addr v9, v7

    .line 234
    float-to-int v7, v9

    .line 235
    invoke-static {v7, v8}, Landroid/view/View$MeasureSpec;->makeMeasureSpec(II)I

    .line 236
    .line 237
    .line 238
    move-result v7

    .line 239
    invoke-virtual {v5, v7, v1}, Landroid/view/View;->measure(II)V

    .line 240
    .line 241
    .line 242
    :cond_c
    add-int/lit8 v3, v3, 0x1

    .line 243
    .line 244
    goto :goto_7

    .line 245
    :cond_d
    return-void
.end method

.method protected final onRequestFocusInDescendants(ILandroid/graphics/Rect;)Z
    .locals 8

    .line 1
    and-int/lit8 v0, p1, 0x2

    .line 2
    .line 3
    invoke-virtual {p0}, Lcql;->getChildCount()I

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    const/4 v2, 0x0

    .line 8
    const/4 v3, 0x1

    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    move v4, v1

    .line 12
    move v1, v2

    .line 13
    move v0, v3

    .line 14
    goto :goto_0

    .line 15
    :cond_0
    add-int/lit8 v1, v1, -0x1

    .line 16
    .line 17
    const/4 v0, -0x1

    .line 18
    move v4, v0

    .line 19
    :goto_0
    if-eq v1, v4, :cond_2

    .line 20
    .line 21
    invoke-virtual {p0, v1}, Lcql;->getChildAt(I)Landroid/view/View;

    .line 22
    .line 23
    .line 24
    move-result-object v5

    .line 25
    invoke-virtual {v5}, Landroid/view/View;->getVisibility()I

    .line 26
    .line 27
    .line 28
    move-result v6

    .line 29
    if-nez v6, :cond_1

    .line 30
    .line 31
    invoke-virtual {p0, v5}, Lcql;->c(Landroid/view/View;)Lcqe;

    .line 32
    .line 33
    .line 34
    move-result-object v6

    .line 35
    if-eqz v6, :cond_1

    .line 36
    .line 37
    iget v6, v6, Lcqe;->b:I

    .line 38
    .line 39
    iget v7, p0, Lcql;->c:I

    .line 40
    .line 41
    if-ne v6, v7, :cond_1

    .line 42
    .line 43
    invoke-virtual {v5, p1, p2}, Landroid/view/View;->requestFocus(ILandroid/graphics/Rect;)Z

    .line 44
    .line 45
    .line 46
    move-result v5

    .line 47
    if-eqz v5, :cond_1

    .line 48
    .line 49
    move v2, v3

    .line 50
    goto :goto_1

    .line 51
    :cond_1
    add-int/2addr v1, v0

    .line 52
    goto :goto_0

    .line 53
    :cond_2
    :goto_1
    return v2
.end method

.method public final onRestoreInstanceState(Landroid/os/Parcelable;)V
    .locals 2

    .line 1
    instance-of v0, p1, Lcqj;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    invoke-super {p0, p1}, Landroid/view/ViewGroup;->onRestoreInstanceState(Landroid/os/Parcelable;)V

    .line 6
    .line 7
    .line 8
    goto :goto_0

    .line 9
    :cond_0
    check-cast p1, Lcqj;

    .line 10
    .line 11
    iget-object v0, p1, Lbry;->d:Landroid/os/Parcelable;

    .line 12
    .line 13
    invoke-super {p0, v0}, Landroid/view/ViewGroup;->onRestoreInstanceState(Landroid/os/Parcelable;)V

    .line 14
    .line 15
    .line 16
    iget-object v0, p0, Lcql;->b:Lcqb;

    .line 17
    .line 18
    if-eqz v0, :cond_1

    .line 19
    .line 20
    iget-object v0, p1, Lcqj;->b:Landroid/os/Parcelable;

    .line 21
    .line 22
    iget-object v0, p1, Lcqj;->e:Ljava/lang/ClassLoader;

    .line 23
    .line 24
    iget p1, p1, Lcqj;->a:I

    .line 25
    .line 26
    const/4 v0, 0x1

    .line 27
    const/4 v1, 0x0

    .line 28
    invoke-virtual {p0, p1, v1, v0, v1}, Lcql;->hI(IZZI)V

    .line 29
    .line 30
    .line 31
    goto :goto_0

    .line 32
    :cond_1
    iget v0, p1, Lcqj;->a:I

    .line 33
    .line 34
    iput v0, p0, Lcql;->n:I

    .line 35
    .line 36
    iget-object p0, p1, Lcqj;->b:Landroid/os/Parcelable;

    .line 37
    .line 38
    iget-object p0, p1, Lcqj;->e:Ljava/lang/ClassLoader;

    .line 39
    .line 40
    :goto_0
    return-void
.end method

.method public final onSaveInstanceState()Landroid/os/Parcelable;
    .locals 2

    .line 1
    invoke-super {p0}, Landroid/view/ViewGroup;->onSaveInstanceState()Landroid/os/Parcelable;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    new-instance v1, Lcqj;

    .line 6
    .line 7
    invoke-direct {v1, v0}, Lcqj;-><init>(Landroid/os/Parcelable;)V

    .line 8
    .line 9
    .line 10
    iget v0, p0, Lcql;->c:I

    .line 11
    .line 12
    iput v0, v1, Lcqj;->a:I

    .line 13
    .line 14
    iget-object p0, p0, Lcql;->b:Lcqb;

    .line 15
    .line 16
    if-eqz p0, :cond_0

    .line 17
    .line 18
    const/4 p0, 0x0

    .line 19
    iput-object p0, v1, Lcqj;->b:Landroid/os/Parcelable;

    .line 20
    .line 21
    :cond_0
    return-object v1
.end method

.method protected final onSizeChanged(IIII)V
    .locals 0

    .line 1
    invoke-super {p0, p1, p2, p3, p4}, Landroid/view/ViewGroup;->onSizeChanged(IIII)V

    .line 2
    .line 3
    .line 4
    if-eq p1, p3, :cond_3

    .line 5
    .line 6
    if-lez p3, :cond_1

    .line 7
    .line 8
    iget-object p2, p0, Lcql;->k:Ljava/util/ArrayList;

    .line 9
    .line 10
    invoke-virtual {p2}, Ljava/util/ArrayList;->isEmpty()Z

    .line 11
    .line 12
    .line 13
    move-result p2

    .line 14
    if-nez p2, :cond_1

    .line 15
    .line 16
    iget-object p2, p0, Lcql;->o:Landroid/widget/Scroller;

    .line 17
    .line 18
    invoke-virtual {p2}, Landroid/widget/Scroller;->isFinished()Z

    .line 19
    .line 20
    .line 21
    move-result p2

    .line 22
    if-nez p2, :cond_0

    .line 23
    .line 24
    iget-object p1, p0, Lcql;->o:Landroid/widget/Scroller;

    .line 25
    .line 26
    invoke-virtual {p0}, Lcql;->a()I

    .line 27
    .line 28
    .line 29
    move-result p2

    .line 30
    invoke-direct {p0}, Lcql;->u()I

    .line 31
    .line 32
    .line 33
    move-result p0

    .line 34
    mul-int/2addr p2, p0

    .line 35
    invoke-virtual {p1, p2}, Landroid/widget/Scroller;->setFinalX(I)V

    .line 36
    .line 37
    .line 38
    goto :goto_1

    .line 39
    :cond_0
    invoke-virtual {p0}, Lcql;->getPaddingLeft()I

    .line 40
    .line 41
    .line 42
    move-result p2

    .line 43
    sub-int/2addr p1, p2

    .line 44
    invoke-virtual {p0}, Lcql;->getPaddingRight()I

    .line 45
    .line 46
    .line 47
    move-result p2

    .line 48
    sub-int/2addr p1, p2

    .line 49
    invoke-virtual {p0}, Lcql;->getPaddingLeft()I

    .line 50
    .line 51
    .line 52
    move-result p2

    .line 53
    sub-int/2addr p3, p2

    .line 54
    invoke-virtual {p0}, Lcql;->getPaddingRight()I

    .line 55
    .line 56
    .line 57
    move-result p2

    .line 58
    sub-int/2addr p3, p2

    .line 59
    invoke-virtual {p0}, Lcql;->getScrollX()I

    .line 60
    .line 61
    .line 62
    move-result p2

    .line 63
    int-to-float p2, p2

    .line 64
    invoke-virtual {p0}, Lcql;->getScrollY()I

    .line 65
    .line 66
    .line 67
    move-result p4

    .line 68
    int-to-float p3, p3

    .line 69
    div-float/2addr p2, p3

    .line 70
    int-to-float p1, p1

    .line 71
    mul-float/2addr p2, p1

    .line 72
    float-to-int p1, p2

    .line 73
    invoke-virtual {p0, p1, p4}, Lcql;->scrollTo(II)V

    .line 74
    .line 75
    .line 76
    goto :goto_1

    .line 77
    :cond_1
    iget p2, p0, Lcql;->c:I

    .line 78
    .line 79
    invoke-virtual {p0, p2}, Lcql;->d(I)Lcqe;

    .line 80
    .line 81
    .line 82
    move-result-object p2

    .line 83
    if-eqz p2, :cond_2

    .line 84
    .line 85
    iget p2, p2, Lcqe;->e:F

    .line 86
    .line 87
    iget p3, p0, Lcql;->s:F

    .line 88
    .line 89
    invoke-static {p2, p3}, Ljava/lang/Math;->min(FF)F

    .line 90
    .line 91
    .line 92
    move-result p2

    .line 93
    goto :goto_0

    .line 94
    :cond_2
    const/4 p2, 0x0

    .line 95
    :goto_0
    invoke-virtual {p0}, Lcql;->getPaddingLeft()I

    .line 96
    .line 97
    .line 98
    move-result p3

    .line 99
    sub-int/2addr p1, p3

    .line 100
    invoke-virtual {p0}, Lcql;->getPaddingRight()I

    .line 101
    .line 102
    .line 103
    move-result p3

    .line 104
    sub-int/2addr p1, p3

    .line 105
    invoke-virtual {p0}, Lcql;->getScrollX()I

    .line 106
    .line 107
    .line 108
    move-result p3

    .line 109
    int-to-float p1, p1

    .line 110
    mul-float/2addr p2, p1

    .line 111
    float-to-int p1, p2

    .line 112
    if-eq p1, p3, :cond_3

    .line 113
    .line 114
    const/4 p2, 0x0

    .line 115
    invoke-direct {p0, p2}, Lcql;->x(Z)V

    .line 116
    .line 117
    .line 118
    invoke-virtual {p0}, Lcql;->getScrollY()I

    .line 119
    .line 120
    .line 121
    move-result p2

    .line 122
    invoke-virtual {p0, p1, p2}, Lcql;->scrollTo(II)V

    .line 123
    .line 124
    .line 125
    :cond_3
    :goto_1
    return-void
.end method

.method public onTouchEvent(Landroid/view/MotionEvent;)Z
    .locals 11

    .line 1
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getAction()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x0

    .line 6
    if-nez v0, :cond_0

    .line 7
    .line 8
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getEdgeFlags()I

    .line 9
    .line 10
    .line 11
    move-result v0

    .line 12
    if-nez v0, :cond_11

    .line 13
    .line 14
    :cond_0
    iget-object v0, p0, Lcql;->b:Lcqb;

    .line 15
    .line 16
    if-eqz v0, :cond_11

    .line 17
    .line 18
    invoke-virtual {v0}, Lcqb;->i()I

    .line 19
    .line 20
    .line 21
    move-result v0

    .line 22
    if-eqz v0, :cond_11

    .line 23
    .line 24
    iget-object v0, p0, Lcql;->H:Landroid/view/VelocityTracker;

    .line 25
    .line 26
    if-nez v0, :cond_1

    .line 27
    .line 28
    invoke-static {}, Landroid/view/VelocityTracker;->obtain()Landroid/view/VelocityTracker;

    .line 29
    .line 30
    .line 31
    move-result-object v0

    .line 32
    iput-object v0, p0, Lcql;->H:Landroid/view/VelocityTracker;

    .line 33
    .line 34
    :cond_1
    invoke-virtual {v0, p1}, Landroid/view/VelocityTracker;->addMovement(Landroid/view/MotionEvent;)V

    .line 35
    .line 36
    .line 37
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getAction()I

    .line 38
    .line 39
    .line 40
    move-result v0

    .line 41
    and-int/lit16 v0, v0, 0xff

    .line 42
    .line 43
    const/4 v2, 0x1

    .line 44
    if-eqz v0, :cond_f

    .line 45
    .line 46
    const/4 v3, -0x1

    .line 47
    const/4 v4, 0x0

    .line 48
    if-eq v0, v2, :cond_8

    .line 49
    .line 50
    const/4 v5, 0x2

    .line 51
    if-eq v0, v5, :cond_4

    .line 52
    .line 53
    const/4 v3, 0x3

    .line 54
    if-eq v0, v3, :cond_3

    .line 55
    .line 56
    const/4 v1, 0x5

    .line 57
    if-eq v0, v1, :cond_2

    .line 58
    .line 59
    const/4 v1, 0x6

    .line 60
    if-ne v0, v1, :cond_10

    .line 61
    .line 62
    invoke-direct {p0, p1}, Lcql;->z(Landroid/view/MotionEvent;)V

    .line 63
    .line 64
    .line 65
    iget v0, p0, Lcql;->G:I

    .line 66
    .line 67
    invoke-virtual {p1, v0}, Landroid/view/MotionEvent;->findPointerIndex(I)I

    .line 68
    .line 69
    .line 70
    move-result v0

    .line 71
    invoke-virtual {p1, v0}, Landroid/view/MotionEvent;->getX(I)F

    .line 72
    .line 73
    .line 74
    move-result p1

    .line 75
    iput p1, p0, Lcql;->C:F

    .line 76
    .line 77
    goto/16 :goto_5

    .line 78
    .line 79
    :cond_2
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getActionIndex()I

    .line 80
    .line 81
    .line 82
    move-result v0

    .line 83
    invoke-virtual {p1, v0}, Landroid/view/MotionEvent;->getX(I)F

    .line 84
    .line 85
    .line 86
    move-result v1

    .line 87
    iput v1, p0, Lcql;->C:F

    .line 88
    .line 89
    invoke-virtual {p1, v0}, Landroid/view/MotionEvent;->getPointerId(I)I

    .line 90
    .line 91
    .line 92
    move-result p1

    .line 93
    iput p1, p0, Lcql;->G:I

    .line 94
    .line 95
    goto/16 :goto_5

    .line 96
    .line 97
    :cond_3
    iget-boolean p1, p0, Lcql;->w:Z

    .line 98
    .line 99
    if-eqz p1, :cond_10

    .line 100
    .line 101
    iget p1, p0, Lcql;->c:I

    .line 102
    .line 103
    invoke-direct {p0, p1, v2, v1, v1}, Lcql;->A(IZIZ)V

    .line 104
    .line 105
    .line 106
    invoke-direct {p0}, Lcql;->E()Z

    .line 107
    .line 108
    .line 109
    move-result p1

    .line 110
    goto/16 :goto_4

    .line 111
    .line 112
    :cond_4
    iget-boolean v0, p0, Lcql;->w:Z

    .line 113
    .line 114
    if-nez v0, :cond_7

    .line 115
    .line 116
    iget v0, p0, Lcql;->G:I

    .line 117
    .line 118
    invoke-virtual {p1, v0}, Landroid/view/MotionEvent;->findPointerIndex(I)I

    .line 119
    .line 120
    .line 121
    move-result v0

    .line 122
    if-ne v0, v3, :cond_5

    .line 123
    .line 124
    invoke-direct {p0}, Lcql;->E()Z

    .line 125
    .line 126
    .line 127
    move-result p1

    .line 128
    goto/16 :goto_4

    .line 129
    .line 130
    :cond_5
    invoke-virtual {p1, v0}, Landroid/view/MotionEvent;->getX(I)F

    .line 131
    .line 132
    .line 133
    move-result v1

    .line 134
    iget v3, p0, Lcql;->C:F

    .line 135
    .line 136
    sub-float v3, v1, v3

    .line 137
    .line 138
    invoke-static {v3}, Ljava/lang/Math;->abs(F)F

    .line 139
    .line 140
    .line 141
    move-result v3

    .line 142
    invoke-virtual {p1, v0}, Landroid/view/MotionEvent;->getY(I)F

    .line 143
    .line 144
    .line 145
    move-result v0

    .line 146
    iget v5, p0, Lcql;->D:F

    .line 147
    .line 148
    sub-float v5, v0, v5

    .line 149
    .line 150
    invoke-static {v5}, Ljava/lang/Math;->abs(F)F

    .line 151
    .line 152
    .line 153
    move-result v5

    .line 154
    iget v6, p0, Lcql;->A:I

    .line 155
    .line 156
    int-to-float v6, v6

    .line 157
    cmpl-float v6, v3, v6

    .line 158
    .line 159
    if-lez v6, :cond_7

    .line 160
    .line 161
    cmpl-float v3, v3, v5

    .line 162
    .line 163
    if-lez v3, :cond_7

    .line 164
    .line 165
    iput-boolean v2, p0, Lcql;->w:Z

    .line 166
    .line 167
    invoke-direct {p0}, Lcql;->F()V

    .line 168
    .line 169
    .line 170
    iget v3, p0, Lcql;->E:F

    .line 171
    .line 172
    sub-float/2addr v1, v3

    .line 173
    cmpl-float v1, v1, v4

    .line 174
    .line 175
    iget v4, p0, Lcql;->A:I

    .line 176
    .line 177
    if-lez v1, :cond_6

    .line 178
    .line 179
    int-to-float v1, v4

    .line 180
    add-float/2addr v3, v1

    .line 181
    goto :goto_0

    .line 182
    :cond_6
    int-to-float v1, v4

    .line 183
    sub-float/2addr v3, v1

    .line 184
    :goto_0
    iput v3, p0, Lcql;->C:F

    .line 185
    .line 186
    iput v0, p0, Lcql;->D:F

    .line 187
    .line 188
    invoke-virtual {p0, v2}, Lcql;->hJ(I)V

    .line 189
    .line 190
    .line 191
    invoke-direct {p0, v2}, Lcql;->B(Z)V

    .line 192
    .line 193
    .line 194
    invoke-virtual {p0}, Lcql;->getParent()Landroid/view/ViewParent;

    .line 195
    .line 196
    .line 197
    move-result-object v0

    .line 198
    if-eqz v0, :cond_7

    .line 199
    .line 200
    invoke-interface {v0, v2}, Landroid/view/ViewParent;->requestDisallowInterceptTouchEvent(Z)V

    .line 201
    .line 202
    .line 203
    :cond_7
    iget-boolean v0, p0, Lcql;->w:Z

    .line 204
    .line 205
    if-eqz v0, :cond_10

    .line 206
    .line 207
    iget v0, p0, Lcql;->G:I

    .line 208
    .line 209
    invoke-virtual {p1, v0}, Landroid/view/MotionEvent;->findPointerIndex(I)I

    .line 210
    .line 211
    .line 212
    move-result v0

    .line 213
    invoke-virtual {p1, v0}, Landroid/view/MotionEvent;->getX(I)F

    .line 214
    .line 215
    .line 216
    move-result v1

    .line 217
    invoke-virtual {p1, v0}, Landroid/view/MotionEvent;->getY(I)F

    .line 218
    .line 219
    .line 220
    move-result p1

    .line 221
    invoke-direct {p0, v1, p1}, Lcql;->D(FF)Z

    .line 222
    .line 223
    .line 224
    move-result p1

    .line 225
    goto/16 :goto_4

    .line 226
    .line 227
    :cond_8
    iget-boolean v0, p0, Lcql;->w:Z

    .line 228
    .line 229
    if-eqz v0, :cond_10

    .line 230
    .line 231
    iget-object v0, p0, Lcql;->H:Landroid/view/VelocityTracker;

    .line 232
    .line 233
    iget v5, p0, Lcql;->J:I

    .line 234
    .line 235
    int-to-float v5, v5

    .line 236
    const/16 v6, 0x3e8

    .line 237
    .line 238
    invoke-virtual {v0, v6, v5}, Landroid/view/VelocityTracker;->computeCurrentVelocity(IF)V

    .line 239
    .line 240
    .line 241
    iget v5, p0, Lcql;->G:I

    .line 242
    .line 243
    invoke-virtual {v0, v5}, Landroid/view/VelocityTracker;->getXVelocity(I)F

    .line 244
    .line 245
    .line 246
    move-result v0

    .line 247
    float-to-int v0, v0

    .line 248
    iput-boolean v2, p0, Lcql;->v:Z

    .line 249
    .line 250
    invoke-direct {p0}, Lcql;->u()I

    .line 251
    .line 252
    .line 253
    move-result v5

    .line 254
    invoke-virtual {p0}, Lcql;->getScrollX()I

    .line 255
    .line 256
    .line 257
    move-result v6

    .line 258
    invoke-direct {p0}, Lcql;->w()Lcqe;

    .line 259
    .line 260
    .line 261
    move-result-object v7

    .line 262
    int-to-float v5, v5

    .line 263
    div-float v8, v4, v5

    .line 264
    .line 265
    iget v9, v7, Lcqe;->b:I

    .line 266
    .line 267
    int-to-float v6, v6

    .line 268
    iget v10, v7, Lcqe;->e:F

    .line 269
    .line 270
    div-float/2addr v6, v5

    .line 271
    sub-float/2addr v6, v10

    .line 272
    iget v5, v7, Lcqe;->d:F

    .line 273
    .line 274
    add-float/2addr v5, v8

    .line 275
    iget v7, p0, Lcql;->G:I

    .line 276
    .line 277
    invoke-virtual {p1, v7}, Landroid/view/MotionEvent;->findPointerIndex(I)I

    .line 278
    .line 279
    .line 280
    move-result v7

    .line 281
    invoke-virtual {p1, v7}, Landroid/view/MotionEvent;->getX(I)F

    .line 282
    .line 283
    .line 284
    move-result p1

    .line 285
    iget v7, p0, Lcql;->E:F

    .line 286
    .line 287
    sub-float/2addr p1, v7

    .line 288
    float-to-int p1, p1

    .line 289
    invoke-static {p1}, Ljava/lang/Math;->abs(I)I

    .line 290
    .line 291
    .line 292
    move-result p1

    .line 293
    iget v7, p0, Lcql;->K:I

    .line 294
    .line 295
    if-le p1, v7, :cond_a

    .line 296
    .line 297
    invoke-static {v0}, Ljava/lang/Math;->abs(I)I

    .line 298
    .line 299
    .line 300
    move-result p1

    .line 301
    iget v7, p0, Lcql;->I:I

    .line 302
    .line 303
    if-le p1, v7, :cond_a

    .line 304
    .line 305
    iget-object p1, p0, Lcql;->e:Landroid/widget/EdgeEffect;

    .line 306
    .line 307
    invoke-static {p1}, Lbqh;->b(Landroid/widget/EdgeEffect;)F

    .line 308
    .line 309
    .line 310
    move-result p1

    .line 311
    cmpl-float p1, p1, v4

    .line 312
    .line 313
    if-nez p1, :cond_a

    .line 314
    .line 315
    iget-object p1, p0, Lcql;->f:Landroid/widget/EdgeEffect;

    .line 316
    .line 317
    invoke-static {p1}, Lbqh;->b(Landroid/widget/EdgeEffect;)F

    .line 318
    .line 319
    .line 320
    move-result p1

    .line 321
    cmpl-float p1, p1, v4

    .line 322
    .line 323
    if-nez p1, :cond_a

    .line 324
    .line 325
    if-lez v0, :cond_9

    .line 326
    .line 327
    move p1, v9

    .line 328
    goto :goto_2

    .line 329
    :cond_9
    add-int/lit8 p1, v9, 0x1

    .line 330
    .line 331
    goto :goto_2

    .line 332
    :cond_a
    div-float/2addr v6, v5

    .line 333
    iget p1, p0, Lcql;->c:I

    .line 334
    .line 335
    if-lt v9, p1, :cond_b

    .line 336
    .line 337
    const p1, 0x3ecccccd    # 0.4f

    .line 338
    .line 339
    .line 340
    goto :goto_1

    .line 341
    :cond_b
    const p1, 0x3f19999a    # 0.6f

    .line 342
    .line 343
    .line 344
    :goto_1
    add-float/2addr v6, p1

    .line 345
    float-to-int p1, v6

    .line 346
    add-int/2addr p1, v9

    .line 347
    :goto_2
    iget-object v5, p0, Lcql;->k:Ljava/util/ArrayList;

    .line 348
    .line 349
    invoke-virtual {v5}, Ljava/util/ArrayList;->size()I

    .line 350
    .line 351
    .line 352
    move-result v6

    .line 353
    if-lez v6, :cond_c

    .line 354
    .line 355
    invoke-virtual {v5, v1}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 356
    .line 357
    .line 358
    move-result-object v1

    .line 359
    check-cast v1, Lcqe;

    .line 360
    .line 361
    invoke-virtual {v5}, Ljava/util/ArrayList;->size()I

    .line 362
    .line 363
    .line 364
    move-result v6

    .line 365
    add-int/2addr v6, v3

    .line 366
    invoke-virtual {v5, v6}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 367
    .line 368
    .line 369
    move-result-object v3

    .line 370
    check-cast v3, Lcqe;

    .line 371
    .line 372
    iget v1, v1, Lcqe;->b:I

    .line 373
    .line 374
    iget v3, v3, Lcqe;->b:I

    .line 375
    .line 376
    invoke-static {p1, v3}, Ljava/lang/Math;->min(II)I

    .line 377
    .line 378
    .line 379
    move-result p1

    .line 380
    invoke-static {v1, p1}, Ljava/lang/Math;->max(II)I

    .line 381
    .line 382
    .line 383
    move-result p1

    .line 384
    :cond_c
    invoke-virtual {p0, p1, v2, v2, v0}, Lcql;->hI(IZZI)V

    .line 385
    .line 386
    .line 387
    invoke-direct {p0}, Lcql;->E()Z

    .line 388
    .line 389
    .line 390
    move-result v1

    .line 391
    if-ne p1, v9, :cond_e

    .line 392
    .line 393
    if-eqz v1, :cond_e

    .line 394
    .line 395
    iget-object p1, p0, Lcql;->f:Landroid/widget/EdgeEffect;

    .line 396
    .line 397
    invoke-static {p1}, Lbqh;->b(Landroid/widget/EdgeEffect;)F

    .line 398
    .line 399
    .line 400
    move-result p1

    .line 401
    cmpl-float p1, p1, v4

    .line 402
    .line 403
    if-eqz p1, :cond_d

    .line 404
    .line 405
    iget-object p1, p0, Lcql;->f:Landroid/widget/EdgeEffect;

    .line 406
    .line 407
    neg-int v0, v0

    .line 408
    invoke-virtual {p1, v0}, Landroid/widget/EdgeEffect;->onAbsorb(I)V

    .line 409
    .line 410
    .line 411
    goto :goto_3

    .line 412
    :cond_d
    iget-object p1, p0, Lcql;->e:Landroid/widget/EdgeEffect;

    .line 413
    .line 414
    invoke-static {p1}, Lbqh;->b(Landroid/widget/EdgeEffect;)F

    .line 415
    .line 416
    .line 417
    move-result p1

    .line 418
    cmpl-float p1, p1, v4

    .line 419
    .line 420
    if-eqz p1, :cond_e

    .line 421
    .line 422
    iget-object p1, p0, Lcql;->e:Landroid/widget/EdgeEffect;

    .line 423
    .line 424
    invoke-virtual {p1, v0}, Landroid/widget/EdgeEffect;->onAbsorb(I)V

    .line 425
    .line 426
    .line 427
    :cond_e
    :goto_3
    move p1, v1

    .line 428
    :goto_4
    if-eqz p1, :cond_10

    .line 429
    .line 430
    invoke-virtual {p0}, Lcql;->postInvalidateOnAnimation()V

    .line 431
    .line 432
    .line 433
    goto :goto_5

    .line 434
    :cond_f
    iget-object v0, p0, Lcql;->o:Landroid/widget/Scroller;

    .line 435
    .line 436
    invoke-virtual {v0}, Landroid/widget/Scroller;->abortAnimation()V

    .line 437
    .line 438
    .line 439
    iput-boolean v1, p0, Lcql;->v:Z

    .line 440
    .line 441
    invoke-virtual {p0}, Lcql;->i()V

    .line 442
    .line 443
    .line 444
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getX()F

    .line 445
    .line 446
    .line 447
    move-result v0

    .line 448
    iput v0, p0, Lcql;->E:F

    .line 449
    .line 450
    iput v0, p0, Lcql;->C:F

    .line 451
    .line 452
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getY()F

    .line 453
    .line 454
    .line 455
    move-result v0

    .line 456
    iput v0, p0, Lcql;->F:F

    .line 457
    .line 458
    iput v0, p0, Lcql;->D:F

    .line 459
    .line 460
    invoke-virtual {p1, v1}, Landroid/view/MotionEvent;->getPointerId(I)I

    .line 461
    .line 462
    .line 463
    move-result p1

    .line 464
    iput p1, p0, Lcql;->G:I

    .line 465
    .line 466
    :cond_10
    :goto_5
    move v1, v2

    .line 467
    :cond_11
    return v1
.end method

.method public final p(I)Z
    .locals 5

    .line 1
    invoke-virtual {p0}, Lcql;->findFocus()Landroid/view/View;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const/4 v1, 0x0

    .line 6
    if-eq v0, p0, :cond_2

    .line 7
    .line 8
    if-eqz v0, :cond_3

    .line 9
    .line 10
    invoke-virtual {v0}, Landroid/view/View;->getParent()Landroid/view/ViewParent;

    .line 11
    .line 12
    .line 13
    move-result-object v2

    .line 14
    :goto_0
    instance-of v3, v2, Landroid/view/ViewGroup;

    .line 15
    .line 16
    if-eqz v3, :cond_0

    .line 17
    .line 18
    if-eq v2, p0, :cond_3

    .line 19
    .line 20
    invoke-interface {v2}, Landroid/view/ViewParent;->getParent()Landroid/view/ViewParent;

    .line 21
    .line 22
    .line 23
    move-result-object v2

    .line 24
    goto :goto_0

    .line 25
    :cond_0
    new-instance v2, Ljava/lang/StringBuilder;

    .line 26
    .line 27
    invoke-direct {v2}, Ljava/lang/StringBuilder;-><init>()V

    .line 28
    .line 29
    .line 30
    invoke-virtual {v0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 31
    .line 32
    .line 33
    move-result-object v3

    .line 34
    invoke-virtual {v3}, Ljava/lang/Class;->getSimpleName()Ljava/lang/String;

    .line 35
    .line 36
    .line 37
    move-result-object v3

    .line 38
    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 39
    .line 40
    .line 41
    invoke-virtual {v0}, Landroid/view/View;->getParent()Landroid/view/ViewParent;

    .line 42
    .line 43
    .line 44
    move-result-object v0

    .line 45
    :goto_1
    instance-of v3, v0, Landroid/view/ViewGroup;

    .line 46
    .line 47
    if-eqz v3, :cond_1

    .line 48
    .line 49
    const-string v3, " => "

    .line 50
    .line 51
    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 52
    .line 53
    .line 54
    invoke-virtual {v0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 55
    .line 56
    .line 57
    move-result-object v3

    .line 58
    invoke-virtual {v3}, Ljava/lang/Class;->getSimpleName()Ljava/lang/String;

    .line 59
    .line 60
    .line 61
    move-result-object v3

    .line 62
    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 63
    .line 64
    .line 65
    invoke-interface {v0}, Landroid/view/ViewParent;->getParent()Landroid/view/ViewParent;

    .line 66
    .line 67
    .line 68
    move-result-object v0

    .line 69
    goto :goto_1

    .line 70
    :cond_1
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 71
    .line 72
    .line 73
    move-result-object v0

    .line 74
    const-string v2, "arrowScroll tried to find focus based on non-child current focused view "

    .line 75
    .line 76
    invoke-virtual {v2, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 77
    .line 78
    .line 79
    move-result-object v0

    .line 80
    const-string v2, "ViewPager"

    .line 81
    .line 82
    invoke-static {v2, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 83
    .line 84
    .line 85
    :cond_2
    move-object v0, v1

    .line 86
    :cond_3
    invoke-static {}, Landroid/view/FocusFinder;->getInstance()Landroid/view/FocusFinder;

    .line 87
    .line 88
    .line 89
    move-result-object v1

    .line 90
    invoke-virtual {v1, p0, v0, p1}, Landroid/view/FocusFinder;->findNextFocus(Landroid/view/ViewGroup;Landroid/view/View;I)Landroid/view/View;

    .line 91
    .line 92
    .line 93
    move-result-object v1

    .line 94
    const/4 v2, 0x0

    .line 95
    const/16 v3, 0x42

    .line 96
    .line 97
    const/16 v4, 0x11

    .line 98
    .line 99
    if-eqz v1, :cond_7

    .line 100
    .line 101
    if-eq v1, v0, :cond_7

    .line 102
    .line 103
    if-ne p1, v4, :cond_5

    .line 104
    .line 105
    iget-object v2, p0, Lcql;->m:Landroid/graphics/Rect;

    .line 106
    .line 107
    invoke-direct {p0, v2, v1}, Lcql;->v(Landroid/graphics/Rect;Landroid/view/View;)Landroid/graphics/Rect;

    .line 108
    .line 109
    .line 110
    move-result-object v3

    .line 111
    iget v3, v3, Landroid/graphics/Rect;->left:I

    .line 112
    .line 113
    invoke-direct {p0, v2, v0}, Lcql;->v(Landroid/graphics/Rect;Landroid/view/View;)Landroid/graphics/Rect;

    .line 114
    .line 115
    .line 116
    move-result-object v2

    .line 117
    iget v2, v2, Landroid/graphics/Rect;->left:I

    .line 118
    .line 119
    if-eqz v0, :cond_4

    .line 120
    .line 121
    if-lt v3, v2, :cond_4

    .line 122
    .line 123
    invoke-virtual {p0}, Lcql;->hK()Z

    .line 124
    .line 125
    .line 126
    move-result v2

    .line 127
    goto :goto_2

    .line 128
    :cond_4
    invoke-virtual {v1}, Landroid/view/View;->requestFocus()Z

    .line 129
    .line 130
    .line 131
    move-result v2

    .line 132
    goto :goto_2

    .line 133
    :cond_5
    if-ne p1, v3, :cond_a

    .line 134
    .line 135
    iget-object v2, p0, Lcql;->m:Landroid/graphics/Rect;

    .line 136
    .line 137
    invoke-direct {p0, v2, v1}, Lcql;->v(Landroid/graphics/Rect;Landroid/view/View;)Landroid/graphics/Rect;

    .line 138
    .line 139
    .line 140
    move-result-object v3

    .line 141
    iget v3, v3, Landroid/graphics/Rect;->left:I

    .line 142
    .line 143
    invoke-direct {p0, v2, v0}, Lcql;->v(Landroid/graphics/Rect;Landroid/view/View;)Landroid/graphics/Rect;

    .line 144
    .line 145
    .line 146
    move-result-object v2

    .line 147
    iget v2, v2, Landroid/graphics/Rect;->left:I

    .line 148
    .line 149
    if-eqz v0, :cond_6

    .line 150
    .line 151
    if-gt v3, v2, :cond_6

    .line 152
    .line 153
    invoke-virtual {p0}, Lcql;->s()Z

    .line 154
    .line 155
    .line 156
    move-result v2

    .line 157
    goto :goto_2

    .line 158
    :cond_6
    invoke-virtual {v1}, Landroid/view/View;->requestFocus()Z

    .line 159
    .line 160
    .line 161
    move-result v2

    .line 162
    goto :goto_2

    .line 163
    :cond_7
    if-eq p1, v4, :cond_9

    .line 164
    .line 165
    const/4 v0, 0x1

    .line 166
    if-eq p1, v0, :cond_9

    .line 167
    .line 168
    if-eq p1, v3, :cond_8

    .line 169
    .line 170
    const/4 v0, 0x2

    .line 171
    if-ne p1, v0, :cond_a

    .line 172
    .line 173
    :cond_8
    invoke-virtual {p0}, Lcql;->s()Z

    .line 174
    .line 175
    .line 176
    move-result v2

    .line 177
    goto :goto_2

    .line 178
    :cond_9
    invoke-virtual {p0}, Lcql;->hK()Z

    .line 179
    .line 180
    .line 181
    move-result v2

    .line 182
    :cond_a
    :goto_2
    if-eqz v2, :cond_b

    .line 183
    .line 184
    invoke-static {p1}, Landroid/view/SoundEffectConstants;->getContantForFocusDirection(I)I

    .line 185
    .line 186
    .line 187
    move-result p1

    .line 188
    invoke-virtual {p0, p1}, Lcql;->playSoundEffect(I)V

    .line 189
    .line 190
    .line 191
    :cond_b
    return v2
.end method

.method protected final q(Landroid/view/View;ZIII)Z
    .locals 11

    .line 1
    instance-of v0, p1, Landroid/view/ViewGroup;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    if-eqz v0, :cond_1

    .line 5
    .line 6
    move-object v0, p1

    .line 7
    check-cast v0, Landroid/view/ViewGroup;

    .line 8
    .line 9
    invoke-virtual {p1}, Landroid/view/View;->getScrollX()I

    .line 10
    .line 11
    .line 12
    move-result v2

    .line 13
    invoke-virtual {p1}, Landroid/view/View;->getScrollY()I

    .line 14
    .line 15
    .line 16
    move-result v3

    .line 17
    invoke-virtual {v0}, Landroid/view/ViewGroup;->getChildCount()I

    .line 18
    .line 19
    .line 20
    move-result v4

    .line 21
    add-int/lit8 v4, v4, -0x1

    .line 22
    .line 23
    :goto_0
    if-ltz v4, :cond_1

    .line 24
    .line 25
    invoke-virtual {v0, v4}, Landroid/view/ViewGroup;->getChildAt(I)Landroid/view/View;

    .line 26
    .line 27
    .line 28
    move-result-object v6

    .line 29
    add-int v5, p4, v2

    .line 30
    .line 31
    invoke-virtual {v6}, Landroid/view/View;->getLeft()I

    .line 32
    .line 33
    .line 34
    move-result v7

    .line 35
    if-lt v5, v7, :cond_0

    .line 36
    .line 37
    invoke-virtual {v6}, Landroid/view/View;->getRight()I

    .line 38
    .line 39
    .line 40
    move-result v7

    .line 41
    if-ge v5, v7, :cond_0

    .line 42
    .line 43
    add-int v7, p5, v3

    .line 44
    .line 45
    invoke-virtual {v6}, Landroid/view/View;->getTop()I

    .line 46
    .line 47
    .line 48
    move-result v8

    .line 49
    if-lt v7, v8, :cond_0

    .line 50
    .line 51
    invoke-virtual {v6}, Landroid/view/View;->getBottom()I

    .line 52
    .line 53
    .line 54
    move-result v8

    .line 55
    if-ge v7, v8, :cond_0

    .line 56
    .line 57
    invoke-virtual {v6}, Landroid/view/View;->getLeft()I

    .line 58
    .line 59
    .line 60
    move-result v8

    .line 61
    sub-int v9, v5, v8

    .line 62
    .line 63
    invoke-virtual {v6}, Landroid/view/View;->getTop()I

    .line 64
    .line 65
    .line 66
    move-result v5

    .line 67
    sub-int v10, v7, v5

    .line 68
    .line 69
    const/4 v7, 0x1

    .line 70
    move-object v5, p0

    .line 71
    move v8, p3

    .line 72
    invoke-virtual/range {v5 .. v10}, Lcql;->q(Landroid/view/View;ZIII)Z

    .line 73
    .line 74
    .line 75
    move-result v6

    .line 76
    if-nez v6, :cond_3

    .line 77
    .line 78
    :cond_0
    add-int/lit8 v4, v4, -0x1

    .line 79
    .line 80
    goto :goto_0

    .line 81
    :cond_1
    if-eqz p2, :cond_2

    .line 82
    .line 83
    neg-int p0, p3

    .line 84
    invoke-virtual {p1, p0}, Landroid/view/View;->canScrollHorizontally(I)Z

    .line 85
    .line 86
    .line 87
    move-result p0

    .line 88
    if-nez p0, :cond_3

    .line 89
    .line 90
    :cond_2
    const/4 v1, 0x0

    .line 91
    :cond_3
    return v1
.end method

.method public final removeView(Landroid/view/View;)V
    .locals 1

    .line 1
    iget-boolean v0, p0, Lcql;->t:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0, p1}, Lcql;->removeViewInLayout(Landroid/view/View;)V

    .line 6
    .line 7
    .line 8
    goto :goto_0

    .line 9
    :cond_0
    invoke-super {p0, p1}, Landroid/view/ViewGroup;->removeView(Landroid/view/View;)V

    .line 10
    .line 11
    .line 12
    :goto_0
    return-void
.end method

.method final s()Z
    .locals 2

    .line 1
    iget-object v0, p0, Lcql;->b:Lcqb;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget v1, p0, Lcql;->c:I

    .line 6
    .line 7
    invoke-virtual {v0}, Lcqb;->i()I

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    add-int/lit8 v0, v0, -0x1

    .line 12
    .line 13
    if-ge v1, v0, :cond_0

    .line 14
    .line 15
    iget v0, p0, Lcql;->c:I

    .line 16
    .line 17
    const/4 v1, 0x1

    .line 18
    add-int/2addr v0, v1

    .line 19
    invoke-virtual {p0, v0, v1}, Lcql;->m(IZ)V

    .line 20
    .line 21
    .line 22
    goto :goto_0

    .line 23
    :cond_0
    const/4 v1, 0x0

    .line 24
    :goto_0
    return v1
.end method

.method protected final verifyDrawable(Landroid/graphics/drawable/Drawable;)Z
    .locals 0

    .line 1
    invoke-super {p0, p1}, Landroid/view/ViewGroup;->verifyDrawable(Landroid/graphics/drawable/Drawable;)Z

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    if-nez p0, :cond_0

    .line 6
    .line 7
    if-eqz p1, :cond_0

    .line 8
    .line 9
    const/4 p0, 0x0

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    const/4 p0, 0x1

    .line 12
    :goto_0
    return p0
.end method
