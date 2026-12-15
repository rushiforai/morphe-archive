.class public final Lfgn;
.super Landroid/graphics/drawable/Drawable;
.source "PG"


# instance fields
.field public final a:Landroid/graphics/Paint;

.field final synthetic b:Lfgp;

.field private final c:F

.field private d:F

.field private final e:Landroid/graphics/Path;

.field private f:Landroid/graphics/PathMeasure;

.field private final g:Landroid/graphics/Path;


# direct methods
.method public constructor <init>(Lfgp;F)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lfgn;->b:Lfgp;

    .line 5
    .line 6
    invoke-direct {p0}, Landroid/graphics/drawable/Drawable;-><init>()V

    .line 7
    .line 8
    .line 9
    const/4 p1, 0x0

    .line 10
    iput p1, p0, Lfgn;->d:F

    .line 11
    .line 12
    new-instance p1, Landroid/graphics/Path;

    .line 13
    .line 14
    invoke-direct {p1}, Landroid/graphics/Path;-><init>()V

    .line 15
    .line 16
    .line 17
    iput-object p1, p0, Lfgn;->e:Landroid/graphics/Path;

    .line 18
    .line 19
    new-instance p1, Landroid/graphics/Path;

    .line 20
    .line 21
    invoke-direct {p1}, Landroid/graphics/Path;-><init>()V

    .line 22
    .line 23
    .line 24
    iput-object p1, p0, Lfgn;->g:Landroid/graphics/Path;

    .line 25
    .line 26
    new-instance p1, Landroid/graphics/Paint;

    .line 27
    .line 28
    invoke-direct {p1}, Landroid/graphics/Paint;-><init>()V

    .line 29
    .line 30
    .line 31
    iput-object p1, p0, Lfgn;->a:Landroid/graphics/Paint;

    .line 32
    .line 33
    iput p2, p0, Lfgn;->c:F

    .line 34
    .line 35
    const/4 p0, -0x1

    .line 36
    invoke-virtual {p1, p0}, Landroid/graphics/Paint;->setColor(I)V

    .line 37
    .line 38
    .line 39
    sget-object p0, Landroid/graphics/Paint$Style;->STROKE:Landroid/graphics/Paint$Style;

    .line 40
    .line 41
    invoke-virtual {p1, p0}, Landroid/graphics/Paint;->setStyle(Landroid/graphics/Paint$Style;)V

    .line 42
    .line 43
    .line 44
    const/high16 p0, 0x40a00000    # 5.0f

    .line 45
    .line 46
    invoke-virtual {p1, p0}, Landroid/graphics/Paint;->setStrokeWidth(F)V

    .line 47
    .line 48
    .line 49
    return-void
.end method


# virtual methods
.method public final a(F)V
    .locals 0

    .line 1
    iput p1, p0, Lfgn;->d:F

    .line 2
    .line 3
    invoke-virtual {p0}, Lfgn;->invalidateSelf()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final draw(Landroid/graphics/Canvas;)V
    .locals 5

    .line 1
    iget v0, p0, Lfgn;->d:F

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    cmpg-float v0, v0, v1

    .line 5
    .line 6
    if-lez v0, :cond_0

    .line 7
    .line 8
    iget-object v0, p0, Lfgn;->f:Landroid/graphics/PathMeasure;

    .line 9
    .line 10
    if-eqz v0, :cond_0

    .line 11
    .line 12
    iget-object v0, p0, Lfgn;->g:Landroid/graphics/Path;

    .line 13
    .line 14
    invoke-virtual {v0}, Landroid/graphics/Path;->reset()V

    .line 15
    .line 16
    .line 17
    iget-object v2, p0, Lfgn;->f:Landroid/graphics/PathMeasure;

    .line 18
    .line 19
    if-eqz v2, :cond_0

    .line 20
    .line 21
    invoke-virtual {v2}, Landroid/graphics/PathMeasure;->getLength()F

    .line 22
    .line 23
    .line 24
    move-result v2

    .line 25
    iget-object v3, p0, Lfgn;->f:Landroid/graphics/PathMeasure;

    .line 26
    .line 27
    iget v4, p0, Lfgn;->d:F

    .line 28
    .line 29
    mul-float/2addr v2, v4

    .line 30
    const/4 v4, 0x1

    .line 31
    invoke-virtual {v3, v1, v2, v0, v4}, Landroid/graphics/PathMeasure;->getSegment(FFLandroid/graphics/Path;Z)Z

    .line 32
    .line 33
    .line 34
    iget-object p0, p0, Lfgn;->a:Landroid/graphics/Paint;

    .line 35
    .line 36
    invoke-virtual {p1, v0, p0}, Landroid/graphics/Canvas;->drawPath(Landroid/graphics/Path;Landroid/graphics/Paint;)V

    .line 37
    .line 38
    .line 39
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

.method protected final onBoundsChange(Landroid/graphics/Rect;)V
    .locals 12

    .line 1
    invoke-super {p0, p1}, Landroid/graphics/drawable/Drawable;->onBoundsChange(Landroid/graphics/Rect;)V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lfgn;->b:Lfgp;

    .line 5
    .line 6
    iget-object v0, v0, Lfgp;->e:Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;

    .line 7
    .line 8
    if-eqz v0, :cond_0

    .line 9
    .line 10
    iget-object v0, v0, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->r:Lywd;

    .line 11
    .line 12
    iget v0, v0, Lywd;->b:I

    .line 13
    .line 14
    int-to-float v0, v0

    .line 15
    iget v1, p0, Lfgn;->c:F

    .line 16
    .line 17
    new-instance v2, Landroid/graphics/RectF;

    .line 18
    .line 19
    invoke-direct {v2, p1}, Landroid/graphics/RectF;-><init>(Landroid/graphics/Rect;)V

    .line 20
    .line 21
    .line 22
    invoke-virtual {v2, v1, v1}, Landroid/graphics/RectF;->inset(FF)V

    .line 23
    .line 24
    .line 25
    iget-object v3, p0, Lfgn;->e:Landroid/graphics/Path;

    .line 26
    .line 27
    invoke-virtual {v3}, Landroid/graphics/Path;->reset()V

    .line 28
    .line 29
    .line 30
    invoke-virtual {v2}, Landroid/graphics/RectF;->centerX()F

    .line 31
    .line 32
    .line 33
    move-result p1

    .line 34
    iget v4, v2, Landroid/graphics/RectF;->top:F

    .line 35
    .line 36
    invoke-virtual {v3, p1, v4}, Landroid/graphics/Path;->moveTo(FF)V

    .line 37
    .line 38
    .line 39
    iget v4, v2, Landroid/graphics/RectF;->right:F

    .line 40
    .line 41
    sub-float/2addr v0, v1

    .line 42
    sub-float/2addr v4, v0

    .line 43
    iget v1, v2, Landroid/graphics/RectF;->top:F

    .line 44
    .line 45
    invoke-virtual {v3, v4, v1}, Landroid/graphics/Path;->lineTo(FF)V

    .line 46
    .line 47
    .line 48
    iget v1, v2, Landroid/graphics/RectF;->right:F

    .line 49
    .line 50
    add-float v11, v0, v0

    .line 51
    .line 52
    sub-float v4, v1, v11

    .line 53
    .line 54
    iget v5, v2, Landroid/graphics/RectF;->top:F

    .line 55
    .line 56
    iget v6, v2, Landroid/graphics/RectF;->right:F

    .line 57
    .line 58
    iget v1, v2, Landroid/graphics/RectF;->top:F

    .line 59
    .line 60
    add-float v7, v1, v11

    .line 61
    .line 62
    const/high16 v9, 0x42b40000    # 90.0f

    .line 63
    .line 64
    const/4 v10, 0x0

    .line 65
    const/high16 v8, 0x43870000    # 270.0f

    .line 66
    .line 67
    invoke-virtual/range {v3 .. v10}, Landroid/graphics/Path;->arcTo(FFFFFFZ)V

    .line 68
    .line 69
    .line 70
    iget v1, v2, Landroid/graphics/RectF;->right:F

    .line 71
    .line 72
    iget v4, v2, Landroid/graphics/RectF;->bottom:F

    .line 73
    .line 74
    sub-float/2addr v4, v0

    .line 75
    invoke-virtual {v3, v1, v4}, Landroid/graphics/Path;->lineTo(FF)V

    .line 76
    .line 77
    .line 78
    iget v1, v2, Landroid/graphics/RectF;->right:F

    .line 79
    .line 80
    sub-float v4, v1, v11

    .line 81
    .line 82
    iget v1, v2, Landroid/graphics/RectF;->bottom:F

    .line 83
    .line 84
    sub-float v5, v1, v11

    .line 85
    .line 86
    iget v6, v2, Landroid/graphics/RectF;->right:F

    .line 87
    .line 88
    iget v7, v2, Landroid/graphics/RectF;->bottom:F

    .line 89
    .line 90
    const/4 v8, 0x0

    .line 91
    invoke-virtual/range {v3 .. v10}, Landroid/graphics/Path;->arcTo(FFFFFFZ)V

    .line 92
    .line 93
    .line 94
    iget v1, v2, Landroid/graphics/RectF;->left:F

    .line 95
    .line 96
    add-float/2addr v1, v0

    .line 97
    iget v4, v2, Landroid/graphics/RectF;->bottom:F

    .line 98
    .line 99
    invoke-virtual {v3, v1, v4}, Landroid/graphics/Path;->lineTo(FF)V

    .line 100
    .line 101
    .line 102
    iget v4, v2, Landroid/graphics/RectF;->left:F

    .line 103
    .line 104
    iget v1, v2, Landroid/graphics/RectF;->bottom:F

    .line 105
    .line 106
    sub-float v5, v1, v11

    .line 107
    .line 108
    iget v1, v2, Landroid/graphics/RectF;->left:F

    .line 109
    .line 110
    add-float v6, v1, v11

    .line 111
    .line 112
    iget v7, v2, Landroid/graphics/RectF;->bottom:F

    .line 113
    .line 114
    const/high16 v8, 0x42b40000    # 90.0f

    .line 115
    .line 116
    move v9, v8

    .line 117
    invoke-virtual/range {v3 .. v10}, Landroid/graphics/Path;->arcTo(FFFFFFZ)V

    .line 118
    .line 119
    .line 120
    iget v1, v2, Landroid/graphics/RectF;->left:F

    .line 121
    .line 122
    iget v4, v2, Landroid/graphics/RectF;->top:F

    .line 123
    .line 124
    add-float/2addr v4, v0

    .line 125
    invoke-virtual {v3, v1, v4}, Landroid/graphics/Path;->lineTo(FF)V

    .line 126
    .line 127
    .line 128
    iget v4, v2, Landroid/graphics/RectF;->left:F

    .line 129
    .line 130
    iget v5, v2, Landroid/graphics/RectF;->top:F

    .line 131
    .line 132
    iget v0, v2, Landroid/graphics/RectF;->left:F

    .line 133
    .line 134
    add-float v6, v0, v11

    .line 135
    .line 136
    iget v0, v2, Landroid/graphics/RectF;->top:F

    .line 137
    .line 138
    add-float v7, v0, v11

    .line 139
    .line 140
    const/high16 v9, 0x42b40000    # 90.0f

    .line 141
    .line 142
    const/high16 v8, 0x43340000    # 180.0f

    .line 143
    .line 144
    invoke-virtual/range {v3 .. v10}, Landroid/graphics/Path;->arcTo(FFFFFFZ)V

    .line 145
    .line 146
    .line 147
    iget v0, v2, Landroid/graphics/RectF;->top:F

    .line 148
    .line 149
    invoke-virtual {v3, p1, v0}, Landroid/graphics/Path;->lineTo(FF)V

    .line 150
    .line 151
    .line 152
    new-instance p1, Landroid/graphics/PathMeasure;

    .line 153
    .line 154
    const/4 v0, 0x0

    .line 155
    invoke-direct {p1, v3, v0}, Landroid/graphics/PathMeasure;-><init>(Landroid/graphics/Path;Z)V

    .line 156
    .line 157
    .line 158
    iput-object p1, p0, Lfgn;->f:Landroid/graphics/PathMeasure;

    .line 159
    .line 160
    :cond_0
    return-void
.end method

.method public final setAlpha(I)V
    .locals 0

    .line 1
    iget-object p0, p0, Lfgn;->a:Landroid/graphics/Paint;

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
    iget-object p0, p0, Lfgn;->a:Landroid/graphics/Paint;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Landroid/graphics/Paint;->setColorFilter(Landroid/graphics/ColorFilter;)Landroid/graphics/ColorFilter;

    .line 4
    .line 5
    .line 6
    return-void
.end method
