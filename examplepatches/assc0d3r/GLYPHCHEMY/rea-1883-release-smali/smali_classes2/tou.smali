.class public final Ltou;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public a:Landroid/graphics/Rect;

.field public b:F

.field public c:F

.field public d:F

.field public e:F

.field public f:F

.field private final g:F

.field private final h:F

.field private i:Z

.field private j:F

.field private k:F

.field private l:F

.field private m:F

.field private n:F

.field private o:F

.field private p:F

.field private q:F


# direct methods
.method public constructor <init>(FF)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput p1, p0, Ltou;->g:F

    .line 5
    .line 6
    iput p2, p0, Ltou;->h:F

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a()Landroid/graphics/Rect;
    .locals 7

    .line 1
    iget v0, p0, Ltou;->l:F

    .line 2
    .line 3
    iget v1, p0, Ltou;->m:F

    .line 4
    .line 5
    iget v2, p0, Ltou;->d:F

    .line 6
    .line 7
    const/4 v3, 0x0

    .line 8
    cmpl-float v4, v2, v3

    .line 9
    .line 10
    const/high16 v5, 0x3f800000    # 1.0f

    .line 11
    .line 12
    if-lez v4, :cond_0

    .line 13
    .line 14
    sub-float v4, v5, v2

    .line 15
    .line 16
    mul-float/2addr v0, v4

    .line 17
    iget v6, p0, Ltou;->n:F

    .line 18
    .line 19
    mul-float/2addr v6, v2

    .line 20
    mul-float/2addr v4, v1

    .line 21
    iget v1, p0, Ltou;->o:F

    .line 22
    .line 23
    mul-float/2addr v2, v1

    .line 24
    add-float v1, v4, v2

    .line 25
    .line 26
    add-float/2addr v0, v6

    .line 27
    :cond_0
    iget v2, p0, Ltou;->e:F

    .line 28
    .line 29
    cmpl-float v3, v2, v3

    .line 30
    .line 31
    if-lez v3, :cond_1

    .line 32
    .line 33
    sub-float v3, v5, v2

    .line 34
    .line 35
    mul-float/2addr v3, v0

    .line 36
    iget-object v0, p0, Ltou;->a:Landroid/graphics/Rect;

    .line 37
    .line 38
    iget v0, v0, Landroid/graphics/Rect;->left:I

    .line 39
    .line 40
    int-to-float v0, v0

    .line 41
    mul-float/2addr v2, v0

    .line 42
    iget v0, p0, Ltou;->e:F

    .line 43
    .line 44
    sub-float v4, v5, v0

    .line 45
    .line 46
    mul-float/2addr v4, v1

    .line 47
    iget-object v1, p0, Ltou;->a:Landroid/graphics/Rect;

    .line 48
    .line 49
    iget v1, v1, Landroid/graphics/Rect;->top:I

    .line 50
    .line 51
    int-to-float v1, v1

    .line 52
    mul-float/2addr v0, v1

    .line 53
    add-float v1, v4, v0

    .line 54
    .line 55
    add-float v0, v3, v2

    .line 56
    .line 57
    :cond_1
    new-instance v2, Landroid/graphics/Rect;

    .line 58
    .line 59
    iget-object v3, p0, Ltou;->a:Landroid/graphics/Rect;

    .line 60
    .line 61
    invoke-virtual {v3}, Landroid/graphics/Rect;->width()I

    .line 62
    .line 63
    .line 64
    move-result v3

    .line 65
    float-to-int v0, v0

    .line 66
    add-int/2addr v3, v0

    .line 67
    iget-object v4, p0, Ltou;->a:Landroid/graphics/Rect;

    .line 68
    .line 69
    invoke-virtual {v4}, Landroid/graphics/Rect;->height()I

    .line 70
    .line 71
    .line 72
    move-result v4

    .line 73
    float-to-int v1, v1

    .line 74
    add-int/2addr v4, v1

    .line 75
    invoke-direct {v2, v0, v1, v3, v4}, Landroid/graphics/Rect;-><init>(IIII)V

    .line 76
    .line 77
    .line 78
    iget v0, p0, Ltou;->f:F

    .line 79
    .line 80
    cmpl-float v1, v0, v5

    .line 81
    .line 82
    if-eqz v1, :cond_2

    .line 83
    .line 84
    iget-object v1, p0, Ltou;->a:Landroid/graphics/Rect;

    .line 85
    .line 86
    invoke-virtual {v1}, Landroid/graphics/Rect;->width()I

    .line 87
    .line 88
    .line 89
    move-result v1

    .line 90
    int-to-float v1, v1

    .line 91
    mul-float/2addr v0, v1

    .line 92
    iget v1, p0, Ltou;->f:F

    .line 93
    .line 94
    iget-object p0, p0, Ltou;->a:Landroid/graphics/Rect;

    .line 95
    .line 96
    invoke-virtual {p0}, Landroid/graphics/Rect;->height()I

    .line 97
    .line 98
    .line 99
    move-result p0

    .line 100
    int-to-float p0, p0

    .line 101
    mul-float/2addr v1, p0

    .line 102
    new-instance p0, Landroid/graphics/Rect;

    .line 103
    .line 104
    invoke-virtual {v2}, Landroid/graphics/Rect;->centerX()I

    .line 105
    .line 106
    .line 107
    move-result v3

    .line 108
    const/high16 v4, 0x40000000    # 2.0f

    .line 109
    .line 110
    div-float/2addr v0, v4

    .line 111
    float-to-int v0, v0

    .line 112
    sub-int/2addr v3, v0

    .line 113
    invoke-virtual {v2}, Landroid/graphics/Rect;->centerY()I

    .line 114
    .line 115
    .line 116
    move-result v5

    .line 117
    div-float/2addr v1, v4

    .line 118
    float-to-int v1, v1

    .line 119
    sub-int/2addr v5, v1

    .line 120
    invoke-virtual {v2}, Landroid/graphics/Rect;->centerX()I

    .line 121
    .line 122
    .line 123
    move-result v4

    .line 124
    add-int/2addr v4, v0

    .line 125
    invoke-virtual {v2}, Landroid/graphics/Rect;->centerY()I

    .line 126
    .line 127
    .line 128
    move-result v0

    .line 129
    add-int/2addr v0, v1

    .line 130
    invoke-direct {p0, v3, v5, v4, v0}, Landroid/graphics/Rect;-><init>(IIII)V

    .line 131
    .line 132
    .line 133
    move-object v2, p0

    .line 134
    :cond_2
    return-object v2
.end method

.method public final b(Landroid/graphics/Rect;Landroid/graphics/Rect;FFZ)V
    .locals 1

    .line 1
    iput-object p1, p0, Ltou;->a:Landroid/graphics/Rect;

    .line 2
    .line 3
    iput-boolean p5, p0, Ltou;->i:Z

    .line 4
    .line 5
    iput p3, p0, Ltou;->b:F

    .line 6
    .line 7
    iput p4, p0, Ltou;->c:F

    .line 8
    .line 9
    iget p3, p0, Ltou;->g:F

    .line 10
    .line 11
    const/4 p4, 0x0

    .line 12
    if-eqz p5, :cond_0

    .line 13
    .line 14
    iget p5, p1, Landroid/graphics/Rect;->top:I

    .line 15
    .line 16
    int-to-float p5, p5

    .line 17
    invoke-static {p3, p5}, Ljava/lang/Math;->min(FF)F

    .line 18
    .line 19
    .line 20
    move-result p3

    .line 21
    invoke-static {p4, p3}, Ljava/lang/Math;->max(FF)F

    .line 22
    .line 23
    .line 24
    move-result p3

    .line 25
    :cond_0
    iget p5, p1, Landroid/graphics/Rect;->left:I

    .line 26
    .line 27
    int-to-float p5, p5

    .line 28
    iput p5, p0, Ltou;->j:F

    .line 29
    .line 30
    iget p5, p1, Landroid/graphics/Rect;->top:I

    .line 31
    .line 32
    int-to-float p5, p5

    .line 33
    sub-float/2addr p5, p3

    .line 34
    iput p5, p0, Ltou;->k:F

    .line 35
    .line 36
    invoke-virtual {p2}, Landroid/graphics/Rect;->exactCenterX()F

    .line 37
    .line 38
    .line 39
    move-result p3

    .line 40
    invoke-virtual {p1}, Landroid/graphics/Rect;->width()I

    .line 41
    .line 42
    .line 43
    move-result p5

    .line 44
    int-to-float p5, p5

    .line 45
    const/high16 v0, 0x40000000    # 2.0f

    .line 46
    .line 47
    div-float/2addr p5, v0

    .line 48
    sub-float/2addr p3, p5

    .line 49
    iput p3, p0, Ltou;->n:F

    .line 50
    .line 51
    invoke-virtual {p2}, Landroid/graphics/Rect;->exactCenterY()F

    .line 52
    .line 53
    .line 54
    move-result p2

    .line 55
    invoke-virtual {p1}, Landroid/graphics/Rect;->height()I

    .line 56
    .line 57
    .line 58
    move-result p3

    .line 59
    int-to-float p3, p3

    .line 60
    div-float/2addr p3, v0

    .line 61
    sub-float/2addr p2, p3

    .line 62
    iput p2, p0, Ltou;->o:F

    .line 63
    .line 64
    iput p4, p0, Ltou;->d:F

    .line 65
    .line 66
    const/high16 p2, 0x3f800000    # 1.0f

    .line 67
    .line 68
    iput p2, p0, Ltou;->e:F

    .line 69
    .line 70
    iput p2, p0, Ltou;->f:F

    .line 71
    .line 72
    iget p2, p0, Ltou;->n:F

    .line 73
    .line 74
    iget p3, p1, Landroid/graphics/Rect;->left:I

    .line 75
    .line 76
    int-to-float p3, p3

    .line 77
    sub-float/2addr p2, p3

    .line 78
    iput p2, p0, Ltou;->p:F

    .line 79
    .line 80
    iget p2, p0, Ltou;->o:F

    .line 81
    .line 82
    iget p1, p1, Landroid/graphics/Rect;->top:I

    .line 83
    .line 84
    int-to-float p1, p1

    .line 85
    sub-float/2addr p2, p1

    .line 86
    iput p2, p0, Ltou;->q:F

    .line 87
    .line 88
    iget p1, p0, Ltou;->p:F

    .line 89
    .line 90
    mul-float/2addr p1, p1

    .line 91
    mul-float/2addr p2, p2

    .line 92
    add-float/2addr p1, p2

    .line 93
    float-to-double p1, p1

    .line 94
    invoke-static {p1, p2}, Ljava/lang/Math;->sqrt(D)D

    .line 95
    .line 96
    .line 97
    move-result-wide p1

    .line 98
    double-to-float p1, p1

    .line 99
    cmpl-float p2, p1, p4

    .line 100
    .line 101
    if-lez p2, :cond_1

    .line 102
    .line 103
    iget p2, p0, Ltou;->p:F

    .line 104
    .line 105
    div-float/2addr p2, p1

    .line 106
    iput p2, p0, Ltou;->p:F

    .line 107
    .line 108
    iget p2, p0, Ltou;->q:F

    .line 109
    .line 110
    div-float/2addr p2, p1

    .line 111
    iput p2, p0, Ltou;->q:F

    .line 112
    .line 113
    :cond_1
    iget p1, p0, Ltou;->b:F

    .line 114
    .line 115
    iget p2, p0, Ltou;->c:F

    .line 116
    .line 117
    invoke-virtual {p0, p1, p2}, Ltou;->c(FF)V

    .line 118
    .line 119
    .line 120
    return-void
.end method

.method public final c(FF)V
    .locals 1

    .line 1
    iget v0, p0, Ltou;->j:F

    .line 2
    .line 3
    add-float/2addr v0, p1

    .line 4
    iget p1, p0, Ltou;->b:F

    .line 5
    .line 6
    sub-float/2addr v0, p1

    .line 7
    iput v0, p0, Ltou;->l:F

    .line 8
    .line 9
    iget p1, p0, Ltou;->k:F

    .line 10
    .line 11
    add-float/2addr p1, p2

    .line 12
    iget p2, p0, Ltou;->c:F

    .line 13
    .line 14
    sub-float/2addr p1, p2

    .line 15
    iput p1, p0, Ltou;->m:F

    .line 16
    .line 17
    return-void
.end method

.method public final d()Z
    .locals 8

    .line 1
    iget-boolean v0, p0, Ltou;->i:Z

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/4 v2, 0x0

    .line 5
    const/4 v3, 0x1

    .line 6
    if-nez v0, :cond_0

    .line 7
    .line 8
    iget-object v0, p0, Ltou;->a:Landroid/graphics/Rect;

    .line 9
    .line 10
    iget v0, v0, Landroid/graphics/Rect;->top:I

    .line 11
    .line 12
    int-to-float v0, v0

    .line 13
    iget v4, p0, Ltou;->m:F

    .line 14
    .line 15
    sub-float/2addr v0, v4

    .line 16
    iget v4, p0, Ltou;->h:F

    .line 17
    .line 18
    cmpl-float v0, v0, v4

    .line 19
    .line 20
    if-gtz v0, :cond_4

    .line 21
    .line 22
    iget-object v0, p0, Ltou;->a:Landroid/graphics/Rect;

    .line 23
    .line 24
    iget v0, v0, Landroid/graphics/Rect;->top:I

    .line 25
    .line 26
    int-to-float v0, v0

    .line 27
    iget v5, p0, Ltou;->m:F

    .line 28
    .line 29
    sub-float/2addr v0, v5

    .line 30
    cmpl-float v0, v0, v1

    .line 31
    .line 32
    if-ltz v0, :cond_5

    .line 33
    .line 34
    iget v0, p0, Ltou;->l:F

    .line 35
    .line 36
    iget-object v1, p0, Ltou;->a:Landroid/graphics/Rect;

    .line 37
    .line 38
    iget v1, v1, Landroid/graphics/Rect;->left:I

    .line 39
    .line 40
    int-to-float v1, v1

    .line 41
    sub-float/2addr v0, v1

    .line 42
    iget v1, p0, Ltou;->m:F

    .line 43
    .line 44
    iget-object v5, p0, Ltou;->a:Landroid/graphics/Rect;

    .line 45
    .line 46
    iget v5, v5, Landroid/graphics/Rect;->top:I

    .line 47
    .line 48
    int-to-float v5, v5

    .line 49
    sub-float/2addr v1, v5

    .line 50
    iget v5, p0, Ltou;->p:F

    .line 51
    .line 52
    mul-float/2addr v0, v5

    .line 53
    iget p0, p0, Ltou;->q:F

    .line 54
    .line 55
    mul-float/2addr v1, p0

    .line 56
    add-float/2addr v0, v1

    .line 57
    cmpl-float p0, v0, v4

    .line 58
    .line 59
    if-lez p0, :cond_5

    .line 60
    .line 61
    goto :goto_0

    .line 62
    :cond_0
    iget v0, p0, Ltou;->l:F

    .line 63
    .line 64
    iget v4, p0, Ltou;->j:F

    .line 65
    .line 66
    sub-float/2addr v0, v4

    .line 67
    iget v4, p0, Ltou;->m:F

    .line 68
    .line 69
    iget v5, p0, Ltou;->k:F

    .line 70
    .line 71
    sub-float/2addr v4, v5

    .line 72
    iget v5, p0, Ltou;->h:F

    .line 73
    .line 74
    iget v6, p0, Ltou;->g:F

    .line 75
    .line 76
    sub-float/2addr v5, v6

    .line 77
    invoke-static {v1, v5}, Ljava/lang/Math;->max(FF)F

    .line 78
    .line 79
    .line 80
    move-result v1

    .line 81
    iget v5, p0, Ltou;->p:F

    .line 82
    .line 83
    mul-float v6, v0, v5

    .line 84
    .line 85
    iget p0, p0, Ltou;->q:F

    .line 86
    .line 87
    mul-float v7, v4, p0

    .line 88
    .line 89
    add-float/2addr v6, v7

    .line 90
    cmpl-float v6, v6, v1

    .line 91
    .line 92
    if-gtz v6, :cond_4

    .line 93
    .line 94
    const/high16 v6, -0x41000000    # -0.5f

    .line 95
    .line 96
    cmpg-float v7, p0, v6

    .line 97
    .line 98
    if-gez v7, :cond_1

    .line 99
    .line 100
    neg-float v7, v4

    .line 101
    cmpl-float v7, v7, v1

    .line 102
    .line 103
    if-gtz v7, :cond_4

    .line 104
    .line 105
    :cond_1
    const/high16 v7, 0x3f000000    # 0.5f

    .line 106
    .line 107
    cmpl-float p0, p0, v7

    .line 108
    .line 109
    if-lez p0, :cond_2

    .line 110
    .line 111
    cmpl-float p0, v4, v1

    .line 112
    .line 113
    if-gtz p0, :cond_4

    .line 114
    .line 115
    :cond_2
    cmpg-float p0, v5, v6

    .line 116
    .line 117
    if-gez p0, :cond_3

    .line 118
    .line 119
    neg-float p0, v0

    .line 120
    cmpl-float p0, p0, v1

    .line 121
    .line 122
    if-gtz p0, :cond_4

    .line 123
    .line 124
    :cond_3
    cmpl-float p0, v5, v7

    .line 125
    .line 126
    if-lez p0, :cond_5

    .line 127
    .line 128
    cmpl-float p0, v0, v1

    .line 129
    .line 130
    if-lez p0, :cond_5

    .line 131
    .line 132
    :cond_4
    :goto_0
    move v2, v3

    .line 133
    :cond_5
    return v2
.end method
