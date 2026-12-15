.class public final Lpzo;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field private final a:Landroid/view/LayoutInflater;

.field private final b:Landroid/widget/FrameLayout;

.field private final c:Landroid/widget/FrameLayout$LayoutParams;

.field private final d:I

.field private final e:Landroid/graphics/Point;

.field private final f:Landroid/graphics/Point;

.field private g:F

.field private final h:Lpzn;

.field private i:Landroid/view/View;

.field private final j:Lni;

.field private final k:Lni;


# direct methods
.method public constructor <init>(Landroid/content/Context;Landroid/view/LayoutInflater;Landroid/widget/FrameLayout;Lni;Lni;Lpzn;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Landroid/graphics/Point;

    .line 5
    .line 6
    invoke-direct {v0}, Landroid/graphics/Point;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lpzo;->e:Landroid/graphics/Point;

    .line 10
    .line 11
    new-instance v0, Landroid/graphics/Point;

    .line 12
    .line 13
    invoke-direct {v0}, Landroid/graphics/Point;-><init>()V

    .line 14
    .line 15
    .line 16
    iput-object v0, p0, Lpzo;->f:Landroid/graphics/Point;

    .line 17
    .line 18
    iput-object p2, p0, Lpzo;->a:Landroid/view/LayoutInflater;

    .line 19
    .line 20
    iput-object p3, p0, Lpzo;->b:Landroid/widget/FrameLayout;

    .line 21
    .line 22
    iput-object p6, p0, Lpzo;->h:Lpzn;

    .line 23
    .line 24
    iput-object p4, p0, Lpzo;->j:Lni;

    .line 25
    .line 26
    iput-object p5, p0, Lpzo;->k:Lni;

    .line 27
    .line 28
    invoke-virtual {p1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 29
    .line 30
    .line 31
    move-result-object p1

    .line 32
    const p2, 0x7f070412

    .line 33
    .line 34
    .line 35
    invoke-virtual {p1, p2}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 36
    .line 37
    .line 38
    move-result p2

    .line 39
    new-instance p3, Landroid/widget/FrameLayout$LayoutParams;

    .line 40
    .line 41
    invoke-direct {p3, p2, p2}, Landroid/widget/FrameLayout$LayoutParams;-><init>(II)V

    .line 42
    .line 43
    .line 44
    iput-object p3, p0, Lpzo;->c:Landroid/widget/FrameLayout$LayoutParams;

    .line 45
    .line 46
    const p2, 0x7f07040f

    .line 47
    .line 48
    .line 49
    invoke-virtual {p1, p2}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 50
    .line 51
    .line 52
    move-result p1

    .line 53
    iget p2, p3, Landroid/widget/FrameLayout$LayoutParams;->width:I

    .line 54
    .line 55
    if-ge p2, p1, :cond_0

    .line 56
    .line 57
    iget p2, p3, Landroid/widget/FrameLayout$LayoutParams;->width:I

    .line 58
    .line 59
    sub-int/2addr p1, p2

    .line 60
    div-int/lit8 p1, p1, 0x2

    .line 61
    .line 62
    goto :goto_0

    .line 63
    :cond_0
    const/4 p1, 0x0

    .line 64
    :goto_0
    iput p1, p0, Lpzo;->d:I

    .line 65
    .line 66
    return-void
.end method

.method private final j()I
    .locals 1

    .line 1
    iget-object v0, p0, Lpzo;->h:Lpzn;

    .line 2
    .line 3
    iget-object p0, p0, Lpzo;->c:Landroid/widget/FrameLayout$LayoutParams;

    .line 4
    .line 5
    invoke-interface {v0, p0}, Lpzn;->b(Landroid/widget/FrameLayout$LayoutParams;)I

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    return p0
.end method

.method private final k(F)Landroid/graphics/Point;
    .locals 6

    .line 1
    iget-object v0, p0, Lpzo;->c:Landroid/widget/FrameLayout$LayoutParams;

    .line 2
    .line 3
    iget v1, v0, Landroid/widget/FrameLayout$LayoutParams;->width:I

    .line 4
    .line 5
    int-to-float v1, v1

    .line 6
    const/high16 v2, 0x40000000    # 2.0f

    .line 7
    .line 8
    div-float/2addr v1, v2

    .line 9
    iget v3, v0, Landroid/widget/FrameLayout$LayoutParams;->height:I

    .line 10
    .line 11
    int-to-float v3, v3

    .line 12
    div-float/2addr v3, v2

    .line 13
    const/4 v2, 0x2

    .line 14
    new-array v2, v2, [F

    .line 15
    .line 16
    const/4 v4, 0x0

    .line 17
    aput v1, v2, v4

    .line 18
    .line 19
    const/4 v1, 0x1

    .line 20
    aput v3, v2, v1

    .line 21
    .line 22
    new-instance v3, Landroid/graphics/Matrix;

    .line 23
    .line 24
    invoke-direct {v3}, Landroid/graphics/Matrix;-><init>()V

    .line 25
    .line 26
    .line 27
    invoke-direct {p0}, Lpzo;->j()I

    .line 28
    .line 29
    .line 30
    move-result v5

    .line 31
    int-to-float v5, v5

    .line 32
    invoke-direct {p0}, Lpzo;->m()V

    .line 33
    .line 34
    .line 35
    const/4 p0, 0x0

    .line 36
    invoke-virtual {v3, p1, v5, p0}, Landroid/graphics/Matrix;->setRotate(FFF)V

    .line 37
    .line 38
    .line 39
    invoke-virtual {v3, v2}, Landroid/graphics/Matrix;->mapPoints([F)V

    .line 40
    .line 41
    .line 42
    aget p0, v2, v4

    .line 43
    .line 44
    float-to-int p0, p0

    .line 45
    iget p1, v0, Landroid/widget/FrameLayout$LayoutParams;->leftMargin:I

    .line 46
    .line 47
    add-int/2addr p0, p1

    .line 48
    aget p1, v2, v1

    .line 49
    .line 50
    float-to-int p1, p1

    .line 51
    iget v0, v0, Landroid/widget/FrameLayout$LayoutParams;->topMargin:I

    .line 52
    .line 53
    add-int/2addr p1, v0

    .line 54
    new-instance v0, Landroid/graphics/Point;

    .line 55
    .line 56
    invoke-direct {v0, p0, p1}, Landroid/graphics/Point;-><init>(II)V

    .line 57
    .line 58
    .line 59
    return-object v0
.end method

.method private final l()V
    .locals 8

    .line 1
    iget-object v0, p0, Lpzo;->i:Landroid/view/View;

    .line 2
    .line 3
    iget v1, p0, Lpzo;->g:F

    .line 4
    .line 5
    invoke-virtual {v0, v1}, Landroid/view/View;->setRotation(F)V

    .line 6
    .line 7
    .line 8
    iget v0, p0, Lpzo;->g:F

    .line 9
    .line 10
    invoke-direct {p0, v0}, Lpzo;->k(F)Landroid/graphics/Point;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    iget v0, v0, Landroid/graphics/Point;->x:I

    .line 15
    .line 16
    iget-object v1, p0, Lpzo;->j:Lni;

    .line 17
    .line 18
    invoke-virtual {v1, v0}, Lni;->j(I)Z

    .line 19
    .line 20
    .line 21
    move-result v2

    .line 22
    const/4 v3, 0x0

    .line 23
    if-eqz v2, :cond_1

    .line 24
    .line 25
    iget-object v2, p0, Lpzo;->h:Lpzn;

    .line 26
    .line 27
    invoke-interface {v2}, Lpzn;->e()Lwyx;

    .line 28
    .line 29
    .line 30
    move-result-object v2

    .line 31
    move-object v4, v2

    .line 32
    check-cast v4, Lxed;

    .line 33
    .line 34
    iget v4, v4, Lxed;->d:I

    .line 35
    .line 36
    :goto_0
    if-ge v3, v4, :cond_3

    .line 37
    .line 38
    invoke-interface {v2, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 39
    .line 40
    .line 41
    move-result-object v5

    .line 42
    check-cast v5, Lpzm;

    .line 43
    .line 44
    iget v6, p0, Lpzo;->g:F

    .line 45
    .line 46
    iget v7, v5, Lpzm;->a:I

    .line 47
    .line 48
    int-to-float v7, v7

    .line 49
    cmpl-float v7, v6, v7

    .line 50
    .line 51
    if-ltz v7, :cond_0

    .line 52
    .line 53
    iget v7, v5, Lpzm;->b:I

    .line 54
    .line 55
    int-to-float v7, v7

    .line 56
    cmpg-float v7, v6, v7

    .line 57
    .line 58
    if-gtz v7, :cond_0

    .line 59
    .line 60
    iget-object p0, p0, Lpzo;->i:Landroid/view/View;

    .line 61
    .line 62
    iget v2, v5, Lpzm;->c:I

    .line 63
    .line 64
    int-to-float v2, v2

    .line 65
    invoke-virtual {v1, v0}, Lni;->b(I)F

    .line 66
    .line 67
    .line 68
    move-result v0

    .line 69
    sub-float/2addr v2, v6

    .line 70
    mul-float/2addr v2, v0

    .line 71
    add-float/2addr v6, v2

    .line 72
    invoke-virtual {p0, v6}, Landroid/view/View;->setRotation(F)V

    .line 73
    .line 74
    .line 75
    goto :goto_2

    .line 76
    :cond_0
    add-int/lit8 v3, v3, 0x1

    .line 77
    .line 78
    goto :goto_0

    .line 79
    :cond_1
    invoke-virtual {v1, v0}, Lni;->k(I)Z

    .line 80
    .line 81
    .line 82
    move-result v2

    .line 83
    if-eqz v2, :cond_3

    .line 84
    .line 85
    iget-object v2, p0, Lpzo;->h:Lpzn;

    .line 86
    .line 87
    invoke-interface {v2}, Lpzn;->f()Lwyx;

    .line 88
    .line 89
    .line 90
    move-result-object v2

    .line 91
    move-object v4, v2

    .line 92
    check-cast v4, Lxed;

    .line 93
    .line 94
    iget v4, v4, Lxed;->d:I

    .line 95
    .line 96
    :goto_1
    if-ge v3, v4, :cond_3

    .line 97
    .line 98
    invoke-interface {v2, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 99
    .line 100
    .line 101
    move-result-object v5

    .line 102
    check-cast v5, Lpzm;

    .line 103
    .line 104
    iget v6, p0, Lpzo;->g:F

    .line 105
    .line 106
    iget v7, v5, Lpzm;->a:I

    .line 107
    .line 108
    int-to-float v7, v7

    .line 109
    cmpl-float v7, v6, v7

    .line 110
    .line 111
    if-ltz v7, :cond_2

    .line 112
    .line 113
    iget v7, v5, Lpzm;->b:I

    .line 114
    .line 115
    int-to-float v7, v7

    .line 116
    cmpg-float v7, v6, v7

    .line 117
    .line 118
    if-gtz v7, :cond_2

    .line 119
    .line 120
    iget-object p0, p0, Lpzo;->i:Landroid/view/View;

    .line 121
    .line 122
    iget v2, v5, Lpzm;->c:I

    .line 123
    .line 124
    int-to-float v2, v2

    .line 125
    invoke-virtual {v1, v0}, Lni;->c(I)F

    .line 126
    .line 127
    .line 128
    move-result v0

    .line 129
    sub-float/2addr v2, v6

    .line 130
    mul-float/2addr v2, v0

    .line 131
    add-float/2addr v6, v2

    .line 132
    invoke-virtual {p0, v6}, Landroid/view/View;->setRotation(F)V

    .line 133
    .line 134
    .line 135
    goto :goto_2

    .line 136
    :cond_2
    add-int/lit8 v3, v3, 0x1

    .line 137
    .line 138
    goto :goto_1

    .line 139
    :cond_3
    :goto_2
    return-void
.end method

.method private final m()V
    .locals 0

    .line 1
    iget-object p0, p0, Lpzo;->h:Lpzn;

    .line 2
    .line 3
    invoke-interface {p0}, Lpzn;->g()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a(II)Landroid/graphics/Point;
    .locals 2

    .line 1
    new-instance v0, Landroid/graphics/Point;

    .line 2
    .line 3
    invoke-direct {v0}, Landroid/graphics/Point;-><init>()V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0, v0}, Lpzo;->d(Landroid/graphics/Point;)V

    .line 7
    .line 8
    .line 9
    new-instance p0, Landroid/graphics/Point;

    .line 10
    .line 11
    iget v1, v0, Landroid/graphics/Point;->x:I

    .line 12
    .line 13
    sub-int/2addr v1, p1

    .line 14
    iget p1, v0, Landroid/graphics/Point;->y:I

    .line 15
    .line 16
    sub-int/2addr p1, p2

    .line 17
    invoke-direct {p0, v1, p1}, Landroid/graphics/Point;-><init>(II)V

    .line 18
    .line 19
    .line 20
    return-object p0
.end method

.method public final b()Lwrk;
    .locals 6

    .line 1
    invoke-virtual {p0}, Lpzo;->h()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    sget-object p0, Lwpr;->a:Lwpr;

    .line 8
    .line 9
    goto :goto_0

    .line 10
    :cond_0
    iget-object v0, p0, Lpzo;->i:Landroid/view/View;

    .line 11
    .line 12
    invoke-virtual {v0}, Landroid/view/View;->getRotation()F

    .line 13
    .line 14
    .line 15
    move-result v0

    .line 16
    invoke-direct {p0, v0}, Lpzo;->k(F)Landroid/graphics/Point;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    iget-object v1, p0, Lpzo;->c:Landroid/widget/FrameLayout$LayoutParams;

    .line 21
    .line 22
    iget v2, v1, Landroid/widget/FrameLayout$LayoutParams;->width:I

    .line 23
    .line 24
    int-to-float v2, v2

    .line 25
    iget p0, p0, Lpzo;->d:I

    .line 26
    .line 27
    iget v1, v1, Landroid/widget/FrameLayout$LayoutParams;->height:I

    .line 28
    .line 29
    int-to-float v1, v1

    .line 30
    new-instance v3, Landroid/graphics/Rect;

    .line 31
    .line 32
    iget v4, v0, Landroid/graphics/Point;->x:I

    .line 33
    .line 34
    const/high16 v5, 0x40000000    # 2.0f

    .line 35
    .line 36
    div-float/2addr v1, v5

    .line 37
    div-float/2addr v2, v5

    .line 38
    int-to-float p0, p0

    .line 39
    add-float/2addr v2, p0

    .line 40
    float-to-int v2, v2

    .line 41
    sub-int/2addr v4, v2

    .line 42
    iget v5, v0, Landroid/graphics/Point;->y:I

    .line 43
    .line 44
    add-float/2addr v1, p0

    .line 45
    float-to-int p0, v1

    .line 46
    sub-int/2addr v5, p0

    .line 47
    iget v1, v0, Landroid/graphics/Point;->x:I

    .line 48
    .line 49
    add-int/2addr v1, v2

    .line 50
    iget v0, v0, Landroid/graphics/Point;->y:I

    .line 51
    .line 52
    add-int/2addr v0, p0

    .line 53
    invoke-direct {v3, v4, v5, v1, v0}, Landroid/graphics/Rect;-><init>(IIII)V

    .line 54
    .line 55
    .line 56
    invoke-static {v3}, Lwrk;->i(Ljava/lang/Object;)Lwrk;

    .line 57
    .line 58
    .line 59
    move-result-object p0

    .line 60
    :goto_0
    return-object p0
.end method

.method final c(Landroid/graphics/Point;II)V
    .locals 4

    .line 1
    iget-object v0, p0, Lpzo;->f:Landroid/graphics/Point;

    .line 2
    .line 3
    iget v1, v0, Landroid/graphics/Point;->x:I

    .line 4
    .line 5
    add-int/2addr v1, p2

    .line 6
    iget-object p0, p0, Lpzo;->k:Lni;

    .line 7
    .line 8
    const/4 v2, 0x0

    .line 9
    invoke-virtual {p0}, Lni;->e()I

    .line 10
    .line 11
    .line 12
    move-result v3

    .line 13
    invoke-static {v1, v2, v3}, Lxku;->aA(III)I

    .line 14
    .line 15
    .line 16
    move-result v1

    .line 17
    iput v1, p1, Landroid/graphics/Point;->x:I

    .line 18
    .line 19
    iget v1, v0, Landroid/graphics/Point;->y:I

    .line 20
    .line 21
    add-int/2addr p3, v1

    .line 22
    iput p3, p1, Landroid/graphics/Point;->y:I

    .line 23
    .line 24
    invoke-virtual {p0, p2}, Lni;->j(I)Z

    .line 25
    .line 26
    .line 27
    move-result p3

    .line 28
    if-eqz p3, :cond_0

    .line 29
    .line 30
    iget p3, v0, Landroid/graphics/Point;->x:I

    .line 31
    .line 32
    int-to-float p3, p3

    .line 33
    iget v1, p0, Lni;->a:I

    .line 34
    .line 35
    neg-int v1, v1

    .line 36
    iget v0, v0, Landroid/graphics/Point;->x:I

    .line 37
    .line 38
    invoke-static {v1, v0}, Ljava/lang/Math;->min(II)I

    .line 39
    .line 40
    .line 41
    move-result v0

    .line 42
    int-to-float v0, v0

    .line 43
    invoke-virtual {p0, p2}, Lni;->b(I)F

    .line 44
    .line 45
    .line 46
    move-result v1

    .line 47
    sub-float/2addr v0, p3

    .line 48
    mul-float/2addr v0, v1

    .line 49
    add-float/2addr p3, v0

    .line 50
    float-to-int p3, p3

    .line 51
    add-int/2addr p2, p3

    .line 52
    invoke-virtual {p0, p2}, Lni;->d(I)I

    .line 53
    .line 54
    .line 55
    move-result p0

    .line 56
    iput p0, p1, Landroid/graphics/Point;->x:I

    .line 57
    .line 58
    goto :goto_0

    .line 59
    :cond_0
    invoke-virtual {p0, p2}, Lni;->k(I)Z

    .line 60
    .line 61
    .line 62
    move-result p3

    .line 63
    if-eqz p3, :cond_1

    .line 64
    .line 65
    iget p3, v0, Landroid/graphics/Point;->x:I

    .line 66
    .line 67
    int-to-float p3, p3

    .line 68
    iget v1, p0, Lni;->a:I

    .line 69
    .line 70
    iget v0, v0, Landroid/graphics/Point;->x:I

    .line 71
    .line 72
    invoke-static {v1, v0}, Ljava/lang/Math;->max(II)I

    .line 73
    .line 74
    .line 75
    move-result v0

    .line 76
    int-to-float v0, v0

    .line 77
    invoke-virtual {p0, p2}, Lni;->c(I)F

    .line 78
    .line 79
    .line 80
    move-result v1

    .line 81
    sub-float/2addr v0, p3

    .line 82
    mul-float/2addr v0, v1

    .line 83
    add-float/2addr p3, v0

    .line 84
    float-to-int p3, p3

    .line 85
    add-int/2addr p2, p3

    .line 86
    invoke-virtual {p0, p2}, Lni;->d(I)I

    .line 87
    .line 88
    .line 89
    move-result p0

    .line 90
    iput p0, p1, Landroid/graphics/Point;->x:I

    .line 91
    .line 92
    :cond_1
    :goto_0
    return-void
.end method

.method public final d(Landroid/graphics/Point;)V
    .locals 4

    .line 1
    iget-object v0, p0, Lpzo;->c:Landroid/widget/FrameLayout$LayoutParams;

    .line 2
    .line 3
    iget v1, v0, Landroid/widget/FrameLayout$LayoutParams;->leftMargin:I

    .line 4
    .line 5
    invoke-direct {p0}, Lpzo;->j()I

    .line 6
    .line 7
    .line 8
    move-result v2

    .line 9
    add-int/2addr v1, v2

    .line 10
    iget-object v2, p0, Lpzo;->e:Landroid/graphics/Point;

    .line 11
    .line 12
    iget v3, v2, Landroid/graphics/Point;->x:I

    .line 13
    .line 14
    add-int/2addr v1, v3

    .line 15
    iput v1, p1, Landroid/graphics/Point;->x:I

    .line 16
    .line 17
    iget v0, v0, Landroid/widget/FrameLayout$LayoutParams;->topMargin:I

    .line 18
    .line 19
    invoke-direct {p0}, Lpzo;->m()V

    .line 20
    .line 21
    .line 22
    iget p0, v2, Landroid/graphics/Point;->y:I

    .line 23
    .line 24
    add-int/2addr v0, p0

    .line 25
    iput v0, p1, Landroid/graphics/Point;->y:I

    .line 26
    .line 27
    return-void
.end method

.method final e(Landroid/graphics/Point;)V
    .locals 1

    .line 1
    iget-object p0, p0, Lpzo;->f:Landroid/graphics/Point;

    .line 2
    .line 3
    iget v0, p1, Landroid/graphics/Point;->x:I

    .line 4
    .line 5
    iget p1, p1, Landroid/graphics/Point;->y:I

    .line 6
    .line 7
    invoke-virtual {p0, v0, p1}, Landroid/graphics/Point;->set(II)V

    .line 8
    .line 9
    .line 10
    return-void
.end method

.method public final f(Z)V
    .locals 2

    .line 1
    invoke-virtual {p0}, Lpzo;->h()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eq v0, p1, :cond_2

    .line 6
    .line 7
    iget-object v0, p0, Lpzo;->i:Landroid/view/View;

    .line 8
    .line 9
    if-eqz p1, :cond_1

    .line 10
    .line 11
    if-nez v0, :cond_0

    .line 12
    .line 13
    iget-object p1, p0, Lpzo;->a:Landroid/view/LayoutInflater;

    .line 14
    .line 15
    iget-object v0, p0, Lpzo;->h:Lpzn;

    .line 16
    .line 17
    invoke-interface {v0}, Lpzn;->a()I

    .line 18
    .line 19
    .line 20
    move-result v0

    .line 21
    const/4 v1, 0x0

    .line 22
    invoke-virtual {p1, v0, v1}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;)Landroid/view/View;

    .line 23
    .line 24
    .line 25
    move-result-object p1

    .line 26
    iput-object p1, p0, Lpzo;->i:Landroid/view/View;

    .line 27
    .line 28
    iget-object v0, p0, Lpzo;->c:Landroid/widget/FrameLayout$LayoutParams;

    .line 29
    .line 30
    invoke-virtual {p1, v0}, Landroid/view/View;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 31
    .line 32
    .line 33
    iget-object p1, p0, Lpzo;->i:Landroid/view/View;

    .line 34
    .line 35
    iget v0, p0, Lpzo;->g:F

    .line 36
    .line 37
    invoke-virtual {p1, v0}, Landroid/view/View;->setRotation(F)V

    .line 38
    .line 39
    .line 40
    iget-object p1, p0, Lpzo;->i:Landroid/view/View;

    .line 41
    .line 42
    invoke-direct {p0}, Lpzo;->j()I

    .line 43
    .line 44
    .line 45
    move-result v0

    .line 46
    int-to-float v0, v0

    .line 47
    invoke-virtual {p1, v0}, Landroid/view/View;->setPivotX(F)V

    .line 48
    .line 49
    .line 50
    iget-object p1, p0, Lpzo;->i:Landroid/view/View;

    .line 51
    .line 52
    invoke-direct {p0}, Lpzo;->m()V

    .line 53
    .line 54
    .line 55
    const/4 v0, 0x0

    .line 56
    invoke-virtual {p1, v0}, Landroid/view/View;->setPivotY(F)V

    .line 57
    .line 58
    .line 59
    invoke-direct {p0}, Lpzo;->l()V

    .line 60
    .line 61
    .line 62
    iget-object p1, p0, Lpzo;->b:Landroid/widget/FrameLayout;

    .line 63
    .line 64
    iget-object v0, p0, Lpzo;->i:Landroid/view/View;

    .line 65
    .line 66
    invoke-virtual {p1, v0}, Landroid/widget/FrameLayout;->addView(Landroid/view/View;)V

    .line 67
    .line 68
    .line 69
    :cond_0
    iget-object p0, p0, Lpzo;->i:Landroid/view/View;

    .line 70
    .line 71
    const/4 p1, 0x0

    .line 72
    invoke-virtual {p0, p1}, Landroid/view/View;->setVisibility(I)V

    .line 73
    .line 74
    .line 75
    goto :goto_0

    .line 76
    :cond_1
    if-eqz v0, :cond_2

    .line 77
    .line 78
    const/16 p0, 0x8

    .line 79
    .line 80
    invoke-virtual {v0, p0}, Landroid/view/View;->setVisibility(I)V

    .line 81
    .line 82
    .line 83
    :cond_2
    :goto_0
    return-void
.end method

.method public final g(II)Z
    .locals 9

    .line 1
    invoke-virtual {p0}, Lpzo;->h()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x0

    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    iget-object v0, p0, Lpzo;->i:Landroid/view/View;

    .line 9
    .line 10
    iget p0, p0, Lpzo;->d:I

    .line 11
    .line 12
    invoke-virtual {v0}, Landroid/view/View;->isShown()Z

    .line 13
    .line 14
    .line 15
    move-result v2

    .line 16
    if-eqz v2, :cond_0

    .line 17
    .line 18
    invoke-virtual {v0}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 19
    .line 20
    .line 21
    move-result-object v2

    .line 22
    check-cast v2, Landroid/widget/FrameLayout$LayoutParams;

    .line 23
    .line 24
    new-instance v3, Landroid/graphics/Rect;

    .line 25
    .line 26
    invoke-direct {v3}, Landroid/graphics/Rect;-><init>()V

    .line 27
    .line 28
    .line 29
    invoke-virtual {v0, v3}, Landroid/view/View;->getDrawingRect(Landroid/graphics/Rect;)V

    .line 30
    .line 31
    .line 32
    new-instance v4, Landroid/graphics/Rect;

    .line 33
    .line 34
    iget v5, v2, Landroid/widget/FrameLayout$LayoutParams;->leftMargin:I

    .line 35
    .line 36
    iget v6, v3, Landroid/graphics/Rect;->left:I

    .line 37
    .line 38
    add-int/2addr v5, v6

    .line 39
    sub-int/2addr v5, p0

    .line 40
    iget v6, v2, Landroid/widget/FrameLayout$LayoutParams;->topMargin:I

    .line 41
    .line 42
    iget v7, v3, Landroid/graphics/Rect;->top:I

    .line 43
    .line 44
    add-int/2addr v6, v7

    .line 45
    iget v7, v2, Landroid/widget/FrameLayout$LayoutParams;->leftMargin:I

    .line 46
    .line 47
    iget v8, v3, Landroid/graphics/Rect;->right:I

    .line 48
    .line 49
    add-int/2addr v7, v8

    .line 50
    add-int/2addr v7, p0

    .line 51
    iget v8, v2, Landroid/widget/FrameLayout$LayoutParams;->topMargin:I

    .line 52
    .line 53
    iget v3, v3, Landroid/graphics/Rect;->bottom:I

    .line 54
    .line 55
    add-int/2addr v8, v3

    .line 56
    add-int/2addr v8, p0

    .line 57
    invoke-direct {v4, v5, v6, v7, v8}, Landroid/graphics/Rect;-><init>(IIII)V

    .line 58
    .line 59
    .line 60
    new-instance p0, Landroid/graphics/Matrix;

    .line 61
    .line 62
    invoke-direct {p0}, Landroid/graphics/Matrix;-><init>()V

    .line 63
    .line 64
    .line 65
    invoke-virtual {v0}, Landroid/view/View;->getMatrix()Landroid/graphics/Matrix;

    .line 66
    .line 67
    .line 68
    move-result-object v0

    .line 69
    invoke-virtual {v0, p0}, Landroid/graphics/Matrix;->invert(Landroid/graphics/Matrix;)Z

    .line 70
    .line 71
    .line 72
    iget v0, v2, Landroid/widget/FrameLayout$LayoutParams;->leftMargin:I

    .line 73
    .line 74
    sub-int/2addr p1, v0

    .line 75
    int-to-float p1, p1

    .line 76
    iget v0, v2, Landroid/widget/FrameLayout$LayoutParams;->topMargin:I

    .line 77
    .line 78
    sub-int/2addr p2, v0

    .line 79
    int-to-float p2, p2

    .line 80
    const/4 v0, 0x2

    .line 81
    new-array v0, v0, [F

    .line 82
    .line 83
    aput p1, v0, v1

    .line 84
    .line 85
    const/4 p1, 0x1

    .line 86
    aput p2, v0, p1

    .line 87
    .line 88
    invoke-virtual {p0, v0}, Landroid/graphics/Matrix;->mapPoints([F)V

    .line 89
    .line 90
    .line 91
    aget p0, v0, v1

    .line 92
    .line 93
    iget p2, v2, Landroid/widget/FrameLayout$LayoutParams;->leftMargin:I

    .line 94
    .line 95
    int-to-float p2, p2

    .line 96
    add-float/2addr p0, p2

    .line 97
    aget p2, v0, p1

    .line 98
    .line 99
    iget v0, v2, Landroid/widget/FrameLayout$LayoutParams;->topMargin:I

    .line 100
    .line 101
    int-to-float v0, v0

    .line 102
    add-float/2addr p2, v0

    .line 103
    iget v0, v4, Landroid/graphics/Rect;->left:I

    .line 104
    .line 105
    float-to-int p0, p0

    .line 106
    if-lt p0, v0, :cond_0

    .line 107
    .line 108
    iget v0, v4, Landroid/graphics/Rect;->right:I

    .line 109
    .line 110
    if-gt p0, v0, :cond_0

    .line 111
    .line 112
    float-to-int p0, p2

    .line 113
    iget p2, v4, Landroid/graphics/Rect;->top:I

    .line 114
    .line 115
    if-lt p0, p2, :cond_0

    .line 116
    .line 117
    iget p2, v4, Landroid/graphics/Rect;->bottom:I

    .line 118
    .line 119
    if-gt p0, p2, :cond_0

    .line 120
    .line 121
    move v1, p1

    .line 122
    :cond_0
    return v1
.end method

.method final h()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lpzo;->i:Landroid/view/View;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Landroid/view/View;->getVisibility()I

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    if-nez p0, :cond_0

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

.method final i(Laekn;)V
    .locals 9

    .line 1
    iget-object p1, p1, Laekn;->b:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p1, Lpzt;

    .line 4
    .line 5
    iget-object v0, p1, Lpzt;->a:Landroid/graphics/Rect;

    .line 6
    .line 7
    iget p1, p1, Lpzt;->b:F

    .line 8
    .line 9
    iget-object v1, p0, Lpzo;->h:Lpzn;

    .line 10
    .line 11
    invoke-interface {v1, v0}, Lpzn;->c(Landroid/graphics/Rect;)Landroid/graphics/Point;

    .line 12
    .line 13
    .line 14
    move-result-object v2

    .line 15
    iget v3, v2, Landroid/graphics/Point;->x:I

    .line 16
    .line 17
    iget v2, v2, Landroid/graphics/Point;->y:I

    .line 18
    .line 19
    invoke-interface {v1, v0}, Lpzn;->d(Landroid/graphics/Rect;)Landroid/graphics/Point;

    .line 20
    .line 21
    .line 22
    move-result-object v1

    .line 23
    iget v4, v1, Landroid/graphics/Point;->x:I

    .line 24
    .line 25
    iget v1, v1, Landroid/graphics/Point;->y:I

    .line 26
    .line 27
    const/4 v5, 0x0

    .line 28
    invoke-static {p1, v5}, Lpzt;->b(FF)Z

    .line 29
    .line 30
    .line 31
    move-result v5

    .line 32
    if-nez v5, :cond_0

    .line 33
    .line 34
    new-instance v5, Landroid/graphics/Matrix;

    .line 35
    .line 36
    invoke-direct {v5}, Landroid/graphics/Matrix;-><init>()V

    .line 37
    .line 38
    .line 39
    invoke-virtual {v0}, Landroid/graphics/Rect;->exactCenterX()F

    .line 40
    .line 41
    .line 42
    move-result v6

    .line 43
    invoke-virtual {v0}, Landroid/graphics/Rect;->exactCenterY()F

    .line 44
    .line 45
    .line 46
    move-result v0

    .line 47
    invoke-virtual {v5, p1, v6, v0}, Landroid/graphics/Matrix;->setRotate(FFF)V

    .line 48
    .line 49
    .line 50
    int-to-float v0, v3

    .line 51
    const/4 v3, 0x2

    .line 52
    new-array v3, v3, [F

    .line 53
    .line 54
    const/4 v6, 0x0

    .line 55
    aput v0, v3, v6

    .line 56
    .line 57
    int-to-float v0, v2

    .line 58
    const/4 v2, 0x1

    .line 59
    aput v0, v3, v2

    .line 60
    .line 61
    invoke-virtual {v5, v3}, Landroid/graphics/Matrix;->mapPoints([F)V

    .line 62
    .line 63
    .line 64
    aget v0, v3, v6

    .line 65
    .line 66
    float-to-double v7, v0

    .line 67
    invoke-static {v7, v8}, Ljava/lang/Math;->rint(D)D

    .line 68
    .line 69
    .line 70
    move-result-wide v7

    .line 71
    double-to-int v0, v7

    .line 72
    aget v7, v3, v2

    .line 73
    .line 74
    float-to-double v7, v7

    .line 75
    invoke-static {v7, v8}, Ljava/lang/Math;->rint(D)D

    .line 76
    .line 77
    .line 78
    move-result-wide v7

    .line 79
    double-to-int v7, v7

    .line 80
    int-to-float v4, v4

    .line 81
    aput v4, v3, v6

    .line 82
    .line 83
    int-to-float v1, v1

    .line 84
    aput v1, v3, v2

    .line 85
    .line 86
    invoke-virtual {v5, v3}, Landroid/graphics/Matrix;->mapPoints([F)V

    .line 87
    .line 88
    .line 89
    aget v1, v3, v6

    .line 90
    .line 91
    float-to-double v4, v1

    .line 92
    invoke-static {v4, v5}, Ljava/lang/Math;->rint(D)D

    .line 93
    .line 94
    .line 95
    move-result-wide v4

    .line 96
    double-to-int v4, v4

    .line 97
    aget v1, v3, v2

    .line 98
    .line 99
    float-to-double v1, v1

    .line 100
    invoke-static {v1, v2}, Ljava/lang/Math;->rint(D)D

    .line 101
    .line 102
    .line 103
    move-result-wide v1

    .line 104
    double-to-int v1, v1

    .line 105
    move v3, v0

    .line 106
    move v2, v7

    .line 107
    :cond_0
    iget-object v0, p0, Lpzo;->e:Landroid/graphics/Point;

    .line 108
    .line 109
    sub-int/2addr v4, v3

    .line 110
    sub-int/2addr v1, v2

    .line 111
    invoke-virtual {v0, v4, v1}, Landroid/graphics/Point;->set(II)V

    .line 112
    .line 113
    .line 114
    iput p1, p0, Lpzo;->g:F

    .line 115
    .line 116
    iget-object v0, p0, Lpzo;->c:Landroid/widget/FrameLayout$LayoutParams;

    .line 117
    .line 118
    invoke-direct {p0}, Lpzo;->j()I

    .line 119
    .line 120
    .line 121
    move-result v1

    .line 122
    sub-int/2addr v3, v1

    .line 123
    iput v3, v0, Landroid/widget/FrameLayout$LayoutParams;->leftMargin:I

    .line 124
    .line 125
    invoke-direct {p0}, Lpzo;->m()V

    .line 126
    .line 127
    .line 128
    iput v2, v0, Landroid/widget/FrameLayout$LayoutParams;->topMargin:I

    .line 129
    .line 130
    iget-object v0, p0, Lpzo;->i:Landroid/view/View;

    .line 131
    .line 132
    if-eqz v0, :cond_1

    .line 133
    .line 134
    invoke-virtual {v0, p1}, Landroid/view/View;->setRotation(F)V

    .line 135
    .line 136
    .line 137
    iget-object p1, p0, Lpzo;->i:Landroid/view/View;

    .line 138
    .line 139
    invoke-virtual {p1}, Landroid/view/View;->requestLayout()V

    .line 140
    .line 141
    .line 142
    :cond_1
    iget-object p1, p0, Lpzo;->i:Landroid/view/View;

    .line 143
    .line 144
    if-eqz p1, :cond_2

    .line 145
    .line 146
    invoke-direct {p0}, Lpzo;->l()V

    .line 147
    .line 148
    .line 149
    :cond_2
    return-void
.end method
