.class public final Lqws;
.super Lqwj;
.source "PG"


# instance fields
.field public final g:Lqwp;

.field public h:Landroid/view/View;

.field private final i:Lqwr;

.field private final j:Lqwc;


# direct methods
.method public constructor <init>(Landroid/content/Context;Landroid/util/AttributeSet;)V
    .locals 2

    .line 1
    new-instance v0, Lqwn;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-direct {v0, v1}, Lqwn;-><init>(I)V

    .line 5
    .line 6
    .line 7
    invoke-direct {p0, p1, p2, v0}, Lqwj;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;Lqwi;)V

    .line 8
    .line 9
    .line 10
    new-instance p1, Lqwp;

    .line 11
    .line 12
    invoke-direct {p1, p0}, Lqwp;-><init>(Lqws;)V

    .line 13
    .line 14
    .line 15
    iput-object p1, p0, Lqws;->g:Lqwp;

    .line 16
    .line 17
    new-instance p2, Lqwr;

    .line 18
    .line 19
    invoke-direct {p2, p0}, Lqwr;-><init>(Lqws;)V

    .line 20
    .line 21
    .line 22
    iput-object p2, p0, Lqws;->i:Lqwr;

    .line 23
    .line 24
    new-instance v0, Lqwc;

    .line 25
    .line 26
    invoke-direct {v0, p1, p2}, Lqwc;-><init>(Lqwb;Lqwr;)V

    .line 27
    .line 28
    .line 29
    iput-object v0, p0, Lqws;->j:Lqwc;

    .line 30
    .line 31
    return-void
.end method

.method public static l(Landroid/view/View;)F
    .locals 8

    .line 1
    instance-of v0, p0, Lcom/google/android/libraries/inputmethod/widgets/text/AutoCenterScaleTextView;

    .line 2
    .line 3
    const v1, 0x3fa8f5c3    # 1.32f

    .line 4
    .line 5
    .line 6
    if-eqz v0, :cond_1

    .line 7
    .line 8
    check-cast p0, Lcom/google/android/libraries/inputmethod/widgets/text/AutoCenterScaleTextView;

    .line 9
    .line 10
    iget v0, p0, Lcom/google/android/libraries/inputmethod/widgets/text/AutoCenterScaleTextView;->a:F

    .line 11
    .line 12
    const/4 v2, 0x0

    .line 13
    cmpl-float v2, v0, v2

    .line 14
    .line 15
    if-nez v2, :cond_0

    .line 16
    .line 17
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/widgets/text/AutoCenterScaleTextView;->getMeasuredWidth()I

    .line 18
    .line 19
    .line 20
    move-result v0

    .line 21
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/widgets/text/AutoCenterScaleTextView;->getMeasuredHeight()I

    .line 22
    .line 23
    .line 24
    move-result v2

    .line 25
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/widgets/text/AutoCenterScaleTextView;->a()Landroid/graphics/Rect;

    .line 26
    .line 27
    .line 28
    move-result-object v3

    .line 29
    new-instance v4, Landroid/graphics/Rect;

    .line 30
    .line 31
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/widgets/text/AutoCenterScaleTextView;->getPaddingLeft()I

    .line 32
    .line 33
    .line 34
    move-result v5

    .line 35
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/widgets/text/AutoCenterScaleTextView;->getPaddingTop()I

    .line 36
    .line 37
    .line 38
    move-result v6

    .line 39
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/widgets/text/AutoCenterScaleTextView;->getPaddingRight()I

    .line 40
    .line 41
    .line 42
    move-result v7

    .line 43
    sub-int/2addr v0, v7

    .line 44
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/widgets/text/AutoCenterScaleTextView;->getPaddingBottom()I

    .line 45
    .line 46
    .line 47
    move-result v7

    .line 48
    sub-int/2addr v2, v7

    .line 49
    invoke-direct {v4, v5, v6, v0, v2}, Landroid/graphics/Rect;-><init>(IIII)V

    .line 50
    .line 51
    .line 52
    invoke-virtual {v4}, Landroid/graphics/Rect;->width()I

    .line 53
    .line 54
    .line 55
    move-result v0

    .line 56
    int-to-float v0, v0

    .line 57
    invoke-virtual {v3}, Landroid/graphics/Rect;->width()I

    .line 58
    .line 59
    .line 60
    move-result v2

    .line 61
    int-to-float v2, v2

    .line 62
    invoke-virtual {v4}, Landroid/graphics/Rect;->height()I

    .line 63
    .line 64
    .line 65
    move-result v4

    .line 66
    int-to-float v4, v4

    .line 67
    invoke-virtual {v3}, Landroid/graphics/Rect;->height()I

    .line 68
    .line 69
    .line 70
    move-result v3

    .line 71
    int-to-float v3, v3

    .line 72
    div-float/2addr v0, v2

    .line 73
    div-float/2addr v4, v3

    .line 74
    invoke-static {v0, v4}, Ljava/lang/Math;->min(FF)F

    .line 75
    .line 76
    .line 77
    move-result v0

    .line 78
    iput v0, p0, Lcom/google/android/libraries/inputmethod/widgets/text/AutoCenterScaleTextView;->a:F

    .line 79
    .line 80
    :cond_0
    const/high16 p0, 0x3f800000    # 1.0f

    .line 81
    .line 82
    invoke-static {v0, v1}, Ljava/lang/Math;->min(FF)F

    .line 83
    .line 84
    .line 85
    move-result v0

    .line 86
    invoke-static {p0, v0}, Ljava/lang/Math;->max(FF)F

    .line 87
    .line 88
    .line 89
    move-result v1

    .line 90
    :cond_1
    return v1
.end method

.method private final o(Lqwa;)V
    .locals 4

    .line 1
    iget-object v0, p0, Lqws;->h:Landroid/view/View;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object p1, p1, Lqwa;->a:Landroid/graphics/Point;

    .line 6
    .line 7
    iget-object v1, p0, Lqws;->g:Lqwp;

    .line 8
    .line 9
    iget v2, p1, Landroid/graphics/Point;->x:I

    .line 10
    .line 11
    invoke-virtual {v1}, Lqwp;->b()I

    .line 12
    .line 13
    .line 14
    move-result v3

    .line 15
    mul-int/2addr v2, v3

    .line 16
    int-to-float v2, v2

    .line 17
    invoke-virtual {v0, v2}, Landroid/view/View;->setTranslationX(F)V

    .line 18
    .line 19
    .line 20
    iget-object v0, p0, Lqws;->h:Landroid/view/View;

    .line 21
    .line 22
    iget p1, p1, Landroid/graphics/Point;->y:I

    .line 23
    .line 24
    invoke-virtual {v1}, Lqwp;->a()I

    .line 25
    .line 26
    .line 27
    move-result v1

    .line 28
    mul-int/2addr p1, v1

    .line 29
    int-to-float p1, p1

    .line 30
    invoke-virtual {v0, p1}, Landroid/view/View;->setTranslationY(F)V

    .line 31
    .line 32
    .line 33
    iget-object p1, p0, Lqws;->h:Landroid/view/View;

    .line 34
    .line 35
    const/high16 v0, 0x3f800000    # 1.0f

    .line 36
    .line 37
    invoke-virtual {p1, v0}, Landroid/view/View;->setScaleX(F)V

    .line 38
    .line 39
    .line 40
    iget-object p1, p0, Lqws;->h:Landroid/view/View;

    .line 41
    .line 42
    invoke-virtual {p1, v0}, Landroid/view/View;->setScaleY(F)V

    .line 43
    .line 44
    .line 45
    iget-object p0, p0, Lqws;->h:Landroid/view/View;

    .line 46
    .line 47
    invoke-virtual {p0, v0}, Landroid/view/View;->setAlpha(F)V

    .line 48
    .line 49
    .line 50
    :cond_0
    return-void
.end method

.method private final p()V
    .locals 2

    .line 1
    iget-object v0, p0, Lqws;->g:Lqwp;

    .line 2
    .line 3
    iget-object v1, v0, Lqwp;->b:Landroid/graphics/Point;

    .line 4
    .line 5
    invoke-static {v0, v1}, Lrfl;->o(Lqwb;Landroid/graphics/Point;)V

    .line 6
    .line 7
    .line 8
    invoke-static {v0, v1}, Lrfl;->l(Lqwb;Landroid/graphics/Point;)Lqwa;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    if-eqz v0, :cond_1

    .line 13
    .line 14
    invoke-virtual {p0, v0}, Lqws;->m(Lqwa;)V

    .line 15
    .line 16
    .line 17
    iget-boolean v1, p0, Lqws;->a:Z

    .line 18
    .line 19
    if-eqz v1, :cond_0

    .line 20
    .line 21
    invoke-direct {p0, v0}, Lqws;->o(Lqwa;)V

    .line 22
    .line 23
    .line 24
    iget-object p0, p0, Lqws;->h:Landroid/view/View;

    .line 25
    .line 26
    if-eqz p0, :cond_1

    .line 27
    .line 28
    const/4 v0, 0x0

    .line 29
    invoke-virtual {p0, v0}, Landroid/view/View;->setVisibility(I)V

    .line 30
    .line 31
    .line 32
    goto :goto_0

    .line 33
    :cond_0
    iget-object p0, p0, Lqws;->h:Landroid/view/View;

    .line 34
    .line 35
    if-eqz p0, :cond_1

    .line 36
    .line 37
    const/4 v0, 0x4

    .line 38
    invoke-virtual {p0, v0}, Landroid/view/View;->setVisibility(I)V

    .line 39
    .line 40
    .line 41
    :cond_1
    :goto_0
    return-void
.end method


# virtual methods
.method public final a()Lqey;
    .locals 2

    .line 1
    iget-object v0, p0, Lqws;->g:Lqwp;

    .line 2
    .line 3
    invoke-static {v0}, Lrfl;->n(Lqwb;)Lqwa;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    iget v0, v0, Lqwa;->b:I

    .line 10
    .line 11
    if-ltz v0, :cond_0

    .line 12
    .line 13
    iget-object v1, p0, Lqwj;->e:Ljava/util/List;

    .line 14
    .line 15
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 16
    .line 17
    .line 18
    move-result v1

    .line 19
    if-ge v0, v1, :cond_0

    .line 20
    .line 21
    iget-object p0, p0, Lqwj;->e:Ljava/util/List;

    .line 22
    .line 23
    invoke-interface {p0, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    check-cast p0, Lqey;

    .line 28
    .line 29
    goto :goto_0

    .line 30
    :cond_0
    const/4 p0, 0x0

    .line 31
    :goto_0
    return-object p0
.end method

.method public final b()V
    .locals 3

    .line 1
    invoke-super {p0}, Lqwj;->b()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lqws;->g:Lqwp;

    .line 5
    .line 6
    invoke-static {v0}, Lrfl;->n(Lqwb;)Lqwa;

    .line 7
    .line 8
    .line 9
    move-result-object v1

    .line 10
    sget-object v2, Lqwb;->a:Landroid/graphics/Point;

    .line 11
    .line 12
    invoke-static {v0, v2}, Lrfl;->o(Lqwb;Landroid/graphics/Point;)V

    .line 13
    .line 14
    .line 15
    invoke-virtual {p0, v1}, Lqws;->m(Lqwa;)V

    .line 16
    .line 17
    .line 18
    iget-object p0, p0, Lqws;->h:Landroid/view/View;

    .line 19
    .line 20
    if-eqz p0, :cond_0

    .line 21
    .line 22
    const/4 v0, 0x4

    .line 23
    invoke-virtual {p0, v0}, Landroid/view/View;->setVisibility(I)V

    .line 24
    .line 25
    .line 26
    :cond_0
    return-void
.end method

.method public final c(Landroid/widget/LinearLayout;Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;Landroid/view/View;FFLcom/google/android/libraries/inputmethod/metadata/ActionDef;[I)V
    .locals 6

    .line 1
    invoke-super/range {p0 .. p7}, Lqwj;->c(Landroid/widget/LinearLayout;Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;Landroid/view/View;FFLcom/google/android/libraries/inputmethod/metadata/ActionDef;[I)V

    .line 2
    .line 3
    .line 4
    iget-object p2, p0, Lqws;->f:Lqwm;

    .line 5
    .line 6
    iget-object p2, p2, Lqwm;->d:Lqwl;

    .line 7
    .line 8
    iget p3, p2, Lqwl;->f:I

    .line 9
    .line 10
    invoke-virtual {p2}, Lqwl;->d()Z

    .line 11
    .line 12
    .line 13
    move-result p4

    .line 14
    const/4 p5, -0x1

    .line 15
    const/4 p6, 0x0

    .line 16
    if-nez p4, :cond_0

    .line 17
    .line 18
    invoke-virtual {p2}, Lqwl;->c()Z

    .line 19
    .line 20
    .line 21
    move-result p4

    .line 22
    if-nez p4, :cond_0

    .line 23
    .line 24
    iget p2, p2, Lqwl;->d:I

    .line 25
    .line 26
    add-int/2addr p2, p5

    .line 27
    goto :goto_0

    .line 28
    :cond_0
    move p2, p6

    .line 29
    :goto_0
    iget-object p4, p0, Lqws;->g:Lqwp;

    .line 30
    .line 31
    iget-object p7, p4, Lqwp;->b:Landroid/graphics/Point;

    .line 32
    .line 33
    invoke-virtual {p7, p3, p2}, Landroid/graphics/Point;->set(II)V

    .line 34
    .line 35
    .line 36
    iget-object p7, p4, Lqwp;->c:Landroid/graphics/Point;

    .line 37
    .line 38
    invoke-virtual {p7, p3, p2}, Landroid/graphics/Point;->set(II)V

    .line 39
    .line 40
    .line 41
    iget-object p2, p4, Lqwp;->d:Ljava/util/List;

    .line 42
    .line 43
    invoke-interface {p2}, Ljava/util/List;->clear()V

    .line 44
    .line 45
    .line 46
    move p3, p6

    .line 47
    :goto_1
    invoke-virtual {p4}, Lqwp;->d()I

    .line 48
    .line 49
    .line 50
    move-result p7

    .line 51
    if-ge p3, p7, :cond_6

    .line 52
    .line 53
    invoke-virtual {p1, p3}, Landroid/widget/LinearLayout;->getChildAt(I)Landroid/view/View;

    .line 54
    .line 55
    .line 56
    move-result-object p7

    .line 57
    check-cast p7, Landroid/view/ViewGroup;

    .line 58
    .line 59
    move v0, p6

    .line 60
    :goto_2
    invoke-virtual {p4}, Lqwp;->c()I

    .line 61
    .line 62
    .line 63
    move-result v1

    .line 64
    if-ge v0, v1, :cond_5

    .line 65
    .line 66
    invoke-virtual {p7, v0}, Landroid/view/ViewGroup;->getChildAt(I)Landroid/view/View;

    .line 67
    .line 68
    .line 69
    move-result-object v1

    .line 70
    invoke-virtual {v1}, Landroid/view/View;->getId()I

    .line 71
    .line 72
    .line 73
    move-result v2

    .line 74
    if-eq v2, p5, :cond_4

    .line 75
    .line 76
    new-instance v2, Landroid/graphics/Point;

    .line 77
    .line 78
    invoke-direct {v2, v0, p3}, Landroid/graphics/Point;-><init>(II)V

    .line 79
    .line 80
    .line 81
    invoke-virtual {v1}, Landroid/view/View;->getId()I

    .line 82
    .line 83
    .line 84
    move-result v3

    .line 85
    if-eqz v1, :cond_3

    .line 86
    .line 87
    const v4, 0x7f0b070f

    .line 88
    .line 89
    .line 90
    invoke-virtual {v1, v4}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 91
    .line 92
    .line 93
    move-result-object v4

    .line 94
    if-nez v4, :cond_1

    .line 95
    .line 96
    const v4, 0x7f0b070e

    .line 97
    .line 98
    .line 99
    invoke-virtual {v1, v4}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 100
    .line 101
    .line 102
    move-result-object v4

    .line 103
    :cond_1
    if-eqz v4, :cond_2

    .line 104
    .line 105
    new-instance v5, Lqwa;

    .line 106
    .line 107
    invoke-direct {v5, v2, v3, v1, v4}, Lqwa;-><init>(Landroid/graphics/Point;ILandroid/view/View;Landroid/view/View;)V

    .line 108
    .line 109
    .line 110
    invoke-interface {p2, v5}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 111
    .line 112
    .line 113
    goto :goto_3

    .line 114
    :cond_2
    new-instance p0, Ljava/lang/NullPointerException;

    .line 115
    .line 116
    const-string p1, "Null labelView"

    .line 117
    .line 118
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 119
    .line 120
    .line 121
    throw p0

    .line 122
    :cond_3
    new-instance p0, Ljava/lang/NullPointerException;

    .line 123
    .line 124
    const-string p1, "Null view"

    .line 125
    .line 126
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 127
    .line 128
    .line 129
    throw p0

    .line 130
    :cond_4
    const/4 v1, 0x0

    .line 131
    invoke-interface {p2, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 132
    .line 133
    .line 134
    :goto_3
    add-int/lit8 v0, v0, 0x1

    .line 135
    .line 136
    goto :goto_2

    .line 137
    :cond_5
    add-int/lit8 p3, p3, 0x1

    .line 138
    .line 139
    goto :goto_1

    .line 140
    :cond_6
    invoke-direct {p0}, Lqws;->p()V

    .line 141
    .line 142
    .line 143
    return-void
.end method

.method public final d()V
    .locals 4

    .line 1
    invoke-super {p0}, Lqwj;->d()V

    .line 2
    .line 3
    .line 4
    sget-object v0, Lqwp;->a:Landroid/graphics/Point;

    .line 5
    .line 6
    iget v1, v0, Landroid/graphics/Point;->x:I

    .line 7
    .line 8
    iget v2, v0, Landroid/graphics/Point;->y:I

    .line 9
    .line 10
    iget-object p0, p0, Lqws;->g:Lqwp;

    .line 11
    .line 12
    iget-object v3, p0, Lqwp;->b:Landroid/graphics/Point;

    .line 13
    .line 14
    invoke-virtual {v3, v1, v2}, Landroid/graphics/Point;->set(II)V

    .line 15
    .line 16
    .line 17
    iget v1, v0, Landroid/graphics/Point;->x:I

    .line 18
    .line 19
    iget v0, v0, Landroid/graphics/Point;->y:I

    .line 20
    .line 21
    iget-object v2, p0, Lqwp;->c:Landroid/graphics/Point;

    .line 22
    .line 23
    invoke-virtual {v2, v1, v0}, Landroid/graphics/Point;->set(II)V

    .line 24
    .line 25
    .line 26
    iget-object p0, p0, Lqwp;->d:Ljava/util/List;

    .line 27
    .line 28
    invoke-interface {p0}, Ljava/util/List;->clear()V

    .line 29
    .line 30
    .line 31
    return-void
.end method

.method public final e()V
    .locals 0

    .line 1
    invoke-super {p0}, Lqwj;->e()V

    .line 2
    .line 3
    .line 4
    invoke-direct {p0}, Lqws;->p()V

    .line 5
    .line 6
    .line 7
    return-void
.end method

.method protected final i(II)V
    .locals 24

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move/from16 v1, p1

    .line 4
    .line 5
    move/from16 v2, p2

    .line 6
    .line 7
    iget-object v3, v0, Lqws;->g:Lqwp;

    .line 8
    .line 9
    invoke-static {v3}, Lrfl;->n(Lqwb;)Lqwa;

    .line 10
    .line 11
    .line 12
    move-result-object v4

    .line 13
    const/4 v5, 0x0

    .line 14
    move v9, v5

    .line 15
    const-wide/16 v10, 0x0

    .line 16
    .line 17
    const/4 v12, 0x0

    .line 18
    const/4 v13, 0x0

    .line 19
    :goto_0
    iget-object v14, v0, Lqws;->j:Lqwc;

    .line 20
    .line 21
    const-wide/16 v16, 0x0

    .line 22
    .line 23
    if-nez v9, :cond_d

    .line 24
    .line 25
    iget-object v7, v14, Lqwc;->c:Lqwb;

    .line 26
    .line 27
    invoke-static {v7}, Lrfl;->n(Lqwb;)Lqwa;

    .line 28
    .line 29
    .line 30
    move-result-object v12

    .line 31
    if-nez v12, :cond_0

    .line 32
    .line 33
    move v15, v5

    .line 34
    move-wide/from16 v10, v16

    .line 35
    .line 36
    const/4 v8, 0x0

    .line 37
    const/16 v19, 0x3

    .line 38
    .line 39
    const/16 v21, 0x1

    .line 40
    .line 41
    goto/16 :goto_7

    .line 42
    .line 43
    :cond_0
    invoke-static {v7}, Lrfl;->n(Lqwb;)Lqwa;

    .line 44
    .line 45
    .line 46
    move-result-object v10

    .line 47
    if-nez v10, :cond_1

    .line 48
    .line 49
    move v15, v5

    .line 50
    const/16 v18, -0x1

    .line 51
    .line 52
    const/16 v19, 0x3

    .line 53
    .line 54
    const/16 v21, 0x1

    .line 55
    .line 56
    goto/16 :goto_3

    .line 57
    .line 58
    :cond_1
    invoke-interface {v7}, Lqwb;->b()I

    .line 59
    .line 60
    .line 61
    move-result v13

    .line 62
    int-to-float v13, v13

    .line 63
    const/high16 v18, 0x3f000000    # 0.5f

    .line 64
    .line 65
    mul-float v13, v13, v18

    .line 66
    .line 67
    invoke-static {v13}, Ljava/lang/Math;->round(F)I

    .line 68
    .line 69
    .line 70
    move-result v13

    .line 71
    invoke-interface {v7}, Lqwb;->a()I

    .line 72
    .line 73
    .line 74
    move-result v8

    .line 75
    int-to-float v8, v8

    .line 76
    mul-float v8, v8, v18

    .line 77
    .line 78
    invoke-static {v8}, Ljava/lang/Math;->round(F)I

    .line 79
    .line 80
    .line 81
    move-result v8

    .line 82
    const/16 v18, -0x1

    .line 83
    .line 84
    invoke-interface {v7}, Lqwb;->c()I

    .line 85
    .line 86
    .line 87
    move-result v11

    .line 88
    int-to-float v11, v11

    .line 89
    const/16 v19, 0x3

    .line 90
    .line 91
    invoke-interface {v7}, Lqwb;->b()I

    .line 92
    .line 93
    .line 94
    move-result v15

    .line 95
    int-to-float v15, v15

    .line 96
    const/high16 v20, -0x41000000    # -0.5f

    .line 97
    .line 98
    add-float v11, v11, v20

    .line 99
    .line 100
    mul-float/2addr v11, v15

    .line 101
    invoke-static {v11}, Ljava/lang/Math;->round(F)I

    .line 102
    .line 103
    .line 104
    move-result v11

    .line 105
    invoke-interface {v7}, Lqwb;->d()I

    .line 106
    .line 107
    .line 108
    move-result v15

    .line 109
    int-to-float v15, v15

    .line 110
    const/16 v21, 0x1

    .line 111
    .line 112
    invoke-interface {v7}, Lqwb;->a()I

    .line 113
    .line 114
    .line 115
    move-result v6

    .line 116
    int-to-float v6, v6

    .line 117
    add-float v15, v15, v20

    .line 118
    .line 119
    mul-float/2addr v15, v6

    .line 120
    invoke-static {v15}, Ljava/lang/Math;->round(F)I

    .line 121
    .line 122
    .line 123
    move-result v6

    .line 124
    new-instance v15, Landroid/graphics/Point;

    .line 125
    .line 126
    invoke-static {v1, v13, v11}, Lslw;->e(III)I

    .line 127
    .line 128
    .line 129
    move-result v11

    .line 130
    invoke-static {v2, v8, v6}, Lslw;->e(III)I

    .line 131
    .line 132
    .line 133
    move-result v6

    .line 134
    invoke-direct {v15, v11, v6}, Landroid/graphics/Point;-><init>(II)V

    .line 135
    .line 136
    .line 137
    iget v6, v15, Landroid/graphics/Point;->x:I

    .line 138
    .line 139
    iget v8, v15, Landroid/graphics/Point;->y:I

    .line 140
    .line 141
    iget-object v10, v10, Lqwa;->a:Landroid/graphics/Point;

    .line 142
    .line 143
    invoke-virtual {v14, v6, v8, v10}, Lqwc;->a(IILandroid/graphics/Point;)Landroid/graphics/Point;

    .line 144
    .line 145
    .line 146
    move-result-object v6

    .line 147
    invoke-virtual {v6, v5, v5}, Landroid/graphics/Point;->equals(II)Z

    .line 148
    .line 149
    .line 150
    move-result v8

    .line 151
    if-eqz v8, :cond_2

    .line 152
    .line 153
    move v15, v5

    .line 154
    goto :goto_3

    .line 155
    :cond_2
    iget v8, v6, Landroid/graphics/Point;->y:I

    .line 156
    .line 157
    invoke-static {v8}, Ljava/lang/Math;->abs(I)I

    .line 158
    .line 159
    .line 160
    move-result v8

    .line 161
    int-to-double v10, v8

    .line 162
    iget v8, v6, Landroid/graphics/Point;->x:I

    .line 163
    .line 164
    invoke-static {v8}, Ljava/lang/Math;->abs(I)I

    .line 165
    .line 166
    .line 167
    move-result v8

    .line 168
    move v15, v5

    .line 169
    move-object v13, v6

    .line 170
    int-to-double v5, v8

    .line 171
    sget-wide v22, Lqwc;->b:D

    .line 172
    .line 173
    mul-double v5, v5, v22

    .line 174
    .line 175
    cmpg-double v5, v10, v5

    .line 176
    .line 177
    if-gez v5, :cond_4

    .line 178
    .line 179
    iget v5, v13, Landroid/graphics/Point;->x:I

    .line 180
    .line 181
    if-ltz v5, :cond_3

    .line 182
    .line 183
    move/from16 v5, v21

    .line 184
    .line 185
    goto :goto_1

    .line 186
    :cond_3
    move/from16 v5, v18

    .line 187
    .line 188
    goto :goto_1

    .line 189
    :cond_4
    move v5, v15

    .line 190
    :goto_1
    iget v6, v13, Landroid/graphics/Point;->y:I

    .line 191
    .line 192
    invoke-static {v6}, Ljava/lang/Math;->abs(I)I

    .line 193
    .line 194
    .line 195
    move-result v6

    .line 196
    int-to-double v10, v6

    .line 197
    iget v6, v13, Landroid/graphics/Point;->x:I

    .line 198
    .line 199
    invoke-static {v6}, Ljava/lang/Math;->abs(I)I

    .line 200
    .line 201
    .line 202
    move-result v6

    .line 203
    move v8, v5

    .line 204
    int-to-double v5, v6

    .line 205
    sget-wide v22, Lqwc;->a:D

    .line 206
    .line 207
    mul-double v5, v5, v22

    .line 208
    .line 209
    cmpl-double v5, v10, v5

    .line 210
    .line 211
    if-lez v5, :cond_6

    .line 212
    .line 213
    iget v5, v13, Landroid/graphics/Point;->y:I

    .line 214
    .line 215
    if-ltz v5, :cond_5

    .line 216
    .line 217
    move/from16 v5, v19

    .line 218
    .line 219
    goto :goto_2

    .line 220
    :cond_5
    const/4 v5, -0x3

    .line 221
    :goto_2
    add-int/2addr v5, v8

    .line 222
    goto :goto_3

    .line 223
    :cond_6
    move v5, v8

    .line 224
    :goto_3
    if-nez v5, :cond_7

    .line 225
    .line 226
    const/4 v13, 0x0

    .line 227
    goto :goto_4

    .line 228
    :cond_7
    iget-object v6, v12, Lqwa;->a:Landroid/graphics/Point;

    .line 229
    .line 230
    add-int/lit8 v8, v5, 0x4

    .line 231
    .line 232
    rem-int/lit8 v10, v8, 0x3

    .line 233
    .line 234
    add-int/lit8 v10, v10, -0x1

    .line 235
    .line 236
    iget v11, v6, Landroid/graphics/Point;->x:I

    .line 237
    .line 238
    add-int/2addr v11, v10

    .line 239
    div-int/lit8 v8, v8, 0x3

    .line 240
    .line 241
    add-int/lit8 v8, v8, -0x1

    .line 242
    .line 243
    iget v6, v6, Landroid/graphics/Point;->y:I

    .line 244
    .line 245
    add-int/2addr v6, v8

    .line 246
    invoke-static {v7, v11, v6}, Lrfl;->m(Lqwb;II)Lqwa;

    .line 247
    .line 248
    .line 249
    move-result-object v6

    .line 250
    move-object v13, v6

    .line 251
    :goto_4
    if-eqz v5, :cond_c

    .line 252
    .line 253
    if-eqz v13, :cond_c

    .line 254
    .line 255
    iget-object v5, v12, Lqwa;->a:Landroid/graphics/Point;

    .line 256
    .line 257
    iget-object v6, v13, Lqwa;->a:Landroid/graphics/Point;

    .line 258
    .line 259
    invoke-virtual {v5, v6}, Landroid/graphics/Point;->equals(Ljava/lang/Object;)Z

    .line 260
    .line 261
    .line 262
    move-result v8

    .line 263
    if-nez v8, :cond_8

    .line 264
    .line 265
    iget v8, v6, Landroid/graphics/Point;->x:I

    .line 266
    .line 267
    iget v10, v5, Landroid/graphics/Point;->x:I

    .line 268
    .line 269
    sub-int/2addr v8, v10

    .line 270
    invoke-interface {v7}, Lqwb;->b()I

    .line 271
    .line 272
    .line 273
    move-result v10

    .line 274
    mul-int/2addr v8, v10

    .line 275
    iget v10, v6, Landroid/graphics/Point;->y:I

    .line 276
    .line 277
    iget v11, v5, Landroid/graphics/Point;->y:I

    .line 278
    .line 279
    sub-int/2addr v10, v11

    .line 280
    invoke-interface {v7}, Lqwb;->a()I

    .line 281
    .line 282
    .line 283
    move-result v11

    .line 284
    mul-int/2addr v10, v11

    .line 285
    invoke-virtual {v14, v1, v2, v5}, Lqwc;->a(IILandroid/graphics/Point;)Landroid/graphics/Point;

    .line 286
    .line 287
    .line 288
    move-result-object v5

    .line 289
    iget v11, v5, Landroid/graphics/Point;->x:I

    .line 290
    .line 291
    mul-int/2addr v11, v8

    .line 292
    iget v5, v5, Landroid/graphics/Point;->y:I

    .line 293
    .line 294
    mul-int/2addr v5, v10

    .line 295
    sget v14, Lslw;->a:I

    .line 296
    .line 297
    mul-int/2addr v8, v8

    .line 298
    mul-int/2addr v10, v10

    .line 299
    add-int/2addr v8, v10

    .line 300
    add-int/2addr v11, v5

    .line 301
    int-to-double v10, v11

    .line 302
    int-to-double v1, v8

    .line 303
    div-double/2addr v10, v1

    .line 304
    cmpg-double v1, v10, v16

    .line 305
    .line 306
    if-gez v1, :cond_9

    .line 307
    .line 308
    :cond_8
    move-wide/from16 v10, v16

    .line 309
    .line 310
    goto :goto_5

    .line 311
    :cond_9
    const-wide/high16 v1, 0x3ff0000000000000L    # 1.0

    .line 312
    .line 313
    cmpl-double v5, v10, v1

    .line 314
    .line 315
    if-lez v5, :cond_a

    .line 316
    .line 317
    move-wide v10, v1

    .line 318
    :cond_a
    :goto_5
    const-wide/high16 v1, 0x3fe0000000000000L    # 0.5

    .line 319
    .line 320
    cmpl-double v1, v10, v1

    .line 321
    .line 322
    if-lez v1, :cond_b

    .line 323
    .line 324
    invoke-static {v7, v6}, Lrfl;->o(Lqwb;Landroid/graphics/Point;)V

    .line 325
    .line 326
    .line 327
    goto :goto_6

    .line 328
    :cond_b
    move/from16 v9, v21

    .line 329
    .line 330
    :goto_6
    move/from16 v1, p1

    .line 331
    .line 332
    move/from16 v2, p2

    .line 333
    .line 334
    move v5, v15

    .line 335
    goto/16 :goto_0

    .line 336
    .line 337
    :cond_c
    move-object v8, v13

    .line 338
    move-wide/from16 v10, v16

    .line 339
    .line 340
    goto :goto_7

    .line 341
    :cond_d
    move v15, v5

    .line 342
    const/16 v19, 0x3

    .line 343
    .line 344
    const/16 v21, 0x1

    .line 345
    .line 346
    move-object v8, v13

    .line 347
    :goto_7
    if-eqz v12, :cond_12

    .line 348
    .line 349
    if-eqz v8, :cond_12

    .line 350
    .line 351
    cmpg-double v1, v10, v16

    .line 352
    .line 353
    if-lez v1, :cond_12

    .line 354
    .line 355
    iget-object v1, v14, Lqwc;->d:Lqwr;

    .line 356
    .line 357
    iget-object v2, v1, Lqwr;->a:Lqwa;

    .line 358
    .line 359
    if-ne v2, v12, :cond_e

    .line 360
    .line 361
    iget-object v2, v1, Lqwr;->b:Lqwa;

    .line 362
    .line 363
    if-ne v2, v8, :cond_e

    .line 364
    .line 365
    iget-object v2, v1, Lqwr;->c:Landroid/animation/AnimatorSet;

    .line 366
    .line 367
    if-eqz v2, :cond_e

    .line 368
    .line 369
    invoke-virtual {v2}, Landroid/animation/AnimatorSet;->isPaused()Z

    .line 370
    .line 371
    .line 372
    move-result v2

    .line 373
    if-eqz v2, :cond_e

    .line 374
    .line 375
    move-object/from16 v17, v3

    .line 376
    .line 377
    goto/16 :goto_8

    .line 378
    .line 379
    :cond_e
    invoke-virtual {v14}, Lqwc;->b()V

    .line 380
    .line 381
    .line 382
    iput-object v12, v1, Lqwr;->a:Lqwa;

    .line 383
    .line 384
    iput-object v8, v1, Lqwr;->b:Lqwa;

    .line 385
    .line 386
    new-instance v2, Landroid/animation/AnimatorSet;

    .line 387
    .line 388
    invoke-direct {v2}, Landroid/animation/AnimatorSet;-><init>()V

    .line 389
    .line 390
    .line 391
    iget-object v5, v12, Lqwa;->d:Landroid/view/View;

    .line 392
    .line 393
    iget-object v6, v8, Lqwa;->d:Landroid/view/View;

    .line 394
    .line 395
    invoke-static {v5}, Lqws;->l(Landroid/view/View;)F

    .line 396
    .line 397
    .line 398
    move-result v7

    .line 399
    invoke-static {v6}, Lqws;->l(Landroid/view/View;)F

    .line 400
    .line 401
    .line 402
    move-result v9

    .line 403
    new-instance v13, Landroid/animation/AnimatorSet;

    .line 404
    .line 405
    invoke-direct {v13}, Landroid/animation/AnimatorSet;-><init>()V

    .line 406
    .line 407
    .line 408
    const/4 v14, 0x4

    .line 409
    new-array v14, v14, [Landroid/animation/Animator;

    .line 410
    .line 411
    move/from16 v16, v15

    .line 412
    .line 413
    sget-object v15, Landroid/view/View;->SCALE_X:Landroid/util/Property;

    .line 414
    .line 415
    move-object/from16 v17, v3

    .line 416
    .line 417
    const/4 v3, 0x2

    .line 418
    move/from16 p1, v7

    .line 419
    .line 420
    new-array v7, v3, [F

    .line 421
    .line 422
    aput p1, v7, v16

    .line 423
    .line 424
    move/from16 p2, v9

    .line 425
    .line 426
    new-array v9, v3, [F

    .line 427
    .line 428
    aput p1, v9, v16

    .line 429
    .line 430
    const/high16 v18, 0x3f800000    # 1.0f

    .line 431
    .line 432
    aput v18, v7, v21

    .line 433
    .line 434
    invoke-static {v5, v15, v7}, Landroid/animation/ObjectAnimator;->ofFloat(Ljava/lang/Object;Landroid/util/Property;[F)Landroid/animation/ObjectAnimator;

    .line 435
    .line 436
    .line 437
    move-result-object v7

    .line 438
    aput-object v7, v14, v16

    .line 439
    .line 440
    sget-object v7, Landroid/view/View;->SCALE_Y:Landroid/util/Property;

    .line 441
    .line 442
    aput v18, v9, v21

    .line 443
    .line 444
    invoke-static {v5, v7, v9}, Landroid/animation/ObjectAnimator;->ofFloat(Ljava/lang/Object;Landroid/util/Property;[F)Landroid/animation/ObjectAnimator;

    .line 445
    .line 446
    .line 447
    move-result-object v5

    .line 448
    aput-object v5, v14, v21

    .line 449
    .line 450
    sget-object v5, Landroid/view/View;->SCALE_X:Landroid/util/Property;

    .line 451
    .line 452
    new-array v7, v3, [F

    .line 453
    .line 454
    aput v18, v7, v16

    .line 455
    .line 456
    aput p2, v7, v21

    .line 457
    .line 458
    new-array v9, v3, [F

    .line 459
    .line 460
    aput p2, v9, v21

    .line 461
    .line 462
    invoke-static {v6, v5, v7}, Landroid/animation/ObjectAnimator;->ofFloat(Ljava/lang/Object;Landroid/util/Property;[F)Landroid/animation/ObjectAnimator;

    .line 463
    .line 464
    .line 465
    move-result-object v5

    .line 466
    aput-object v5, v14, v3

    .line 467
    .line 468
    sget-object v5, Landroid/view/View;->SCALE_Y:Landroid/util/Property;

    .line 469
    .line 470
    aput v18, v9, v16

    .line 471
    .line 472
    invoke-static {v6, v5, v9}, Landroid/animation/ObjectAnimator;->ofFloat(Ljava/lang/Object;Landroid/util/Property;[F)Landroid/animation/ObjectAnimator;

    .line 473
    .line 474
    .line 475
    move-result-object v5

    .line 476
    aput-object v5, v14, v19

    .line 477
    .line 478
    invoke-virtual {v13, v14}, Landroid/animation/AnimatorSet;->playTogether([Landroid/animation/Animator;)V

    .line 479
    .line 480
    .line 481
    iget-object v5, v1, Lqwr;->d:Landroid/animation/TimeInterpolator;

    .line 482
    .line 483
    invoke-virtual {v13, v5}, Landroid/animation/AnimatorSet;->setInterpolator(Landroid/animation/TimeInterpolator;)V

    .line 484
    .line 485
    .line 486
    move/from16 v5, v21

    .line 487
    .line 488
    new-array v6, v5, [Landroid/animation/Animator;

    .line 489
    .line 490
    aput-object v13, v6, v16

    .line 491
    .line 492
    invoke-virtual {v2, v6}, Landroid/animation/AnimatorSet;->playTogether([Landroid/animation/Animator;)V

    .line 493
    .line 494
    .line 495
    iget-object v5, v1, Lqwr;->g:Lqws;

    .line 496
    .line 497
    iget-object v6, v5, Lqws;->h:Landroid/view/View;

    .line 498
    .line 499
    if-eqz v6, :cond_f

    .line 500
    .line 501
    iget-object v6, v12, Lqwa;->a:Landroid/graphics/Point;

    .line 502
    .line 503
    iget-object v7, v8, Lqwa;->a:Landroid/graphics/Point;

    .line 504
    .line 505
    iget-object v8, v5, Lqws;->g:Lqwp;

    .line 506
    .line 507
    iget v9, v6, Landroid/graphics/Point;->x:I

    .line 508
    .line 509
    invoke-virtual {v8}, Lqwp;->b()I

    .line 510
    .line 511
    .line 512
    move-result v12

    .line 513
    mul-int/2addr v9, v12

    .line 514
    iget v12, v7, Landroid/graphics/Point;->x:I

    .line 515
    .line 516
    invoke-virtual {v8}, Lqwp;->b()I

    .line 517
    .line 518
    .line 519
    move-result v13

    .line 520
    mul-int/2addr v12, v13

    .line 521
    iget v6, v6, Landroid/graphics/Point;->y:I

    .line 522
    .line 523
    invoke-virtual {v8}, Lqwp;->a()I

    .line 524
    .line 525
    .line 526
    move-result v13

    .line 527
    mul-int/2addr v6, v13

    .line 528
    iget v7, v7, Landroid/graphics/Point;->y:I

    .line 529
    .line 530
    invoke-virtual {v8}, Lqwp;->a()I

    .line 531
    .line 532
    .line 533
    move-result v8

    .line 534
    mul-int/2addr v7, v8

    .line 535
    new-instance v8, Landroid/animation/AnimatorSet;

    .line 536
    .line 537
    invoke-direct {v8}, Landroid/animation/AnimatorSet;-><init>()V

    .line 538
    .line 539
    .line 540
    new-array v13, v3, [Landroid/animation/Animator;

    .line 541
    .line 542
    iget-object v14, v5, Lqws;->h:Landroid/view/View;

    .line 543
    .line 544
    sget-object v15, Landroid/view/View;->TRANSLATION_X:Landroid/util/Property;

    .line 545
    .line 546
    int-to-float v9, v9

    .line 547
    int-to-float v12, v12

    .line 548
    move/from16 v18, v9

    .line 549
    .line 550
    new-array v9, v3, [F

    .line 551
    .line 552
    aput v18, v9, v16

    .line 553
    .line 554
    const/4 v3, 0x1

    .line 555
    aput v12, v9, v3

    .line 556
    .line 557
    invoke-static {v14, v15, v9}, Landroid/animation/ObjectAnimator;->ofFloat(Ljava/lang/Object;Landroid/util/Property;[F)Landroid/animation/ObjectAnimator;

    .line 558
    .line 559
    .line 560
    move-result-object v9

    .line 561
    aput-object v9, v13, v16

    .line 562
    .line 563
    iget-object v5, v5, Lqws;->h:Landroid/view/View;

    .line 564
    .line 565
    sget-object v9, Landroid/view/View;->TRANSLATION_Y:Landroid/util/Property;

    .line 566
    .line 567
    int-to-float v6, v6

    .line 568
    int-to-float v7, v7

    .line 569
    const/4 v12, 0x2

    .line 570
    new-array v12, v12, [F

    .line 571
    .line 572
    aput v6, v12, v16

    .line 573
    .line 574
    aput v7, v12, v3

    .line 575
    .line 576
    invoke-static {v5, v9, v12}, Landroid/animation/ObjectAnimator;->ofFloat(Ljava/lang/Object;Landroid/util/Property;[F)Landroid/animation/ObjectAnimator;

    .line 577
    .line 578
    .line 579
    move-result-object v5

    .line 580
    aput-object v5, v13, v3

    .line 581
    .line 582
    invoke-virtual {v8, v13}, Landroid/animation/AnimatorSet;->playTogether([Landroid/animation/Animator;)V

    .line 583
    .line 584
    .line 585
    iget-object v5, v1, Lqwr;->e:Landroid/animation/TimeInterpolator;

    .line 586
    .line 587
    invoke-virtual {v8, v5}, Landroid/animation/AnimatorSet;->setInterpolator(Landroid/animation/TimeInterpolator;)V

    .line 588
    .line 589
    .line 590
    new-array v3, v3, [Landroid/animation/Animator;

    .line 591
    .line 592
    aput-object v8, v3, v16

    .line 593
    .line 594
    invoke-virtual {v2, v3}, Landroid/animation/AnimatorSet;->playTogether([Landroid/animation/Animator;)V

    .line 595
    .line 596
    .line 597
    :cond_f
    const-wide/16 v5, 0x12c

    .line 598
    .line 599
    invoke-virtual {v2, v5, v6}, Landroid/animation/AnimatorSet;->setDuration(J)Landroid/animation/AnimatorSet;

    .line 600
    .line 601
    .line 602
    iput-object v2, v1, Lqwr;->c:Landroid/animation/AnimatorSet;

    .line 603
    .line 604
    iget-object v2, v1, Lqwr;->f:Landroid/animation/AnimatorListenerAdapter;

    .line 605
    .line 606
    if-nez v2, :cond_10

    .line 607
    .line 608
    new-instance v2, Lqwq;

    .line 609
    .line 610
    invoke-direct {v2, v1}, Lqwq;-><init>(Lqwr;)V

    .line 611
    .line 612
    .line 613
    iput-object v2, v1, Lqwr;->f:Landroid/animation/AnimatorListenerAdapter;

    .line 614
    .line 615
    :cond_10
    iget-object v2, v1, Lqwr;->c:Landroid/animation/AnimatorSet;

    .line 616
    .line 617
    iget-object v3, v1, Lqwr;->f:Landroid/animation/AnimatorListenerAdapter;

    .line 618
    .line 619
    invoke-virtual {v2, v3}, Landroid/animation/AnimatorSet;->addListener(Landroid/animation/Animator$AnimatorListener;)V

    .line 620
    .line 621
    .line 622
    iget-object v2, v1, Lqwr;->c:Landroid/animation/AnimatorSet;

    .line 623
    .line 624
    invoke-virtual {v2}, Landroid/animation/AnimatorSet;->start()V

    .line 625
    .line 626
    .line 627
    :goto_8
    iget-object v2, v1, Lqwr;->c:Landroid/animation/AnimatorSet;

    .line 628
    .line 629
    if-eqz v2, :cond_13

    .line 630
    .line 631
    invoke-virtual {v2}, Landroid/animation/AnimatorSet;->isRunning()Z

    .line 632
    .line 633
    .line 634
    move-result v2

    .line 635
    if-eqz v2, :cond_13

    .line 636
    .line 637
    iget-object v2, v1, Lqwr;->c:Landroid/animation/AnimatorSet;

    .line 638
    .line 639
    invoke-virtual {v2}, Landroid/animation/AnimatorSet;->isPaused()Z

    .line 640
    .line 641
    .line 642
    move-result v2

    .line 643
    if-nez v2, :cond_11

    .line 644
    .line 645
    iget-object v2, v1, Lqwr;->c:Landroid/animation/AnimatorSet;

    .line 646
    .line 647
    invoke-virtual {v2}, Landroid/animation/AnimatorSet;->pause()V

    .line 648
    .line 649
    .line 650
    :cond_11
    iget-object v2, v1, Lqwr;->c:Landroid/animation/AnimatorSet;

    .line 651
    .line 652
    invoke-virtual {v2}, Landroid/animation/AnimatorSet;->getDuration()J

    .line 653
    .line 654
    .line 655
    move-result-wide v2

    .line 656
    long-to-double v2, v2

    .line 657
    mul-double/2addr v10, v2

    .line 658
    iget-object v1, v1, Lqwr;->c:Landroid/animation/AnimatorSet;

    .line 659
    .line 660
    double-to-long v2, v10

    .line 661
    invoke-static {v1, v2, v3}, Lk$$ExternalSyntheticApiModelOutline1;->m(Landroid/animation/AnimatorSet;J)V

    .line 662
    .line 663
    .line 664
    goto :goto_9

    .line 665
    :cond_12
    move-object/from16 v17, v3

    .line 666
    .line 667
    invoke-virtual {v14}, Lqwc;->b()V

    .line 668
    .line 669
    .line 670
    :cond_13
    :goto_9
    invoke-static/range {v17 .. v17}, Lrfl;->n(Lqwb;)Lqwa;

    .line 671
    .line 672
    .line 673
    move-result-object v1

    .line 674
    if-eq v1, v4, :cond_16

    .line 675
    .line 676
    if-nez v1, :cond_14

    .line 677
    .line 678
    invoke-virtual {v0}, Lqwj;->b()V

    .line 679
    .line 680
    .line 681
    goto :goto_a

    .line 682
    :cond_14
    iget-object v1, v1, Lqwa;->c:Landroid/view/View;

    .line 683
    .line 684
    invoke-virtual {v0, v1}, Lqwj;->h(Landroid/view/View;)V

    .line 685
    .line 686
    .line 687
    :goto_a
    iget-object v1, v0, Lqws;->i:Lqwr;

    .line 688
    .line 689
    invoke-virtual {v1}, Lqwr;->b()Z

    .line 690
    .line 691
    .line 692
    move-result v2

    .line 693
    if-eqz v2, :cond_15

    .line 694
    .line 695
    iget-object v1, v1, Lqwr;->b:Lqwa;

    .line 696
    .line 697
    if-eq v4, v1, :cond_16

    .line 698
    .line 699
    invoke-virtual {v0, v4}, Lqws;->m(Lqwa;)V

    .line 700
    .line 701
    .line 702
    goto :goto_b

    .line 703
    :cond_15
    invoke-virtual {v0, v4}, Lqws;->m(Lqwa;)V

    .line 704
    .line 705
    .line 706
    invoke-virtual {v0}, Lqws;->n()V

    .line 707
    .line 708
    .line 709
    :cond_16
    :goto_b
    return-void
.end method

.method public final m(Lqwa;)V
    .locals 3

    .line 1
    if-eqz p1, :cond_1

    .line 2
    .line 3
    iget-boolean v0, p0, Lqws;->a:Z

    .line 4
    .line 5
    iget-object v1, p1, Lqwa;->d:Landroid/view/View;

    .line 6
    .line 7
    const/high16 v2, 0x3f800000    # 1.0f

    .line 8
    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    iget-object p1, p1, Lqwa;->a:Landroid/graphics/Point;

    .line 12
    .line 13
    iget-object p0, p0, Lqws;->g:Lqwp;

    .line 14
    .line 15
    iget-object p0, p0, Lqwp;->c:Landroid/graphics/Point;

    .line 16
    .line 17
    invoke-virtual {p1, p0}, Landroid/graphics/Point;->equals(Ljava/lang/Object;)Z

    .line 18
    .line 19
    .line 20
    move-result p0

    .line 21
    if-eqz p0, :cond_0

    .line 22
    .line 23
    invoke-static {v1}, Lqws;->l(Landroid/view/View;)F

    .line 24
    .line 25
    .line 26
    move-result v2

    .line 27
    :cond_0
    invoke-virtual {v1, v2}, Landroid/view/View;->setScaleX(F)V

    .line 28
    .line 29
    .line 30
    invoke-virtual {v1, v2}, Landroid/view/View;->setScaleY(F)V

    .line 31
    .line 32
    .line 33
    :cond_1
    return-void
.end method

.method public final n()V
    .locals 1

    .line 1
    iget-object v0, p0, Lqws;->g:Lqwp;

    .line 2
    .line 3
    invoke-static {v0}, Lrfl;->n(Lqwb;)Lqwa;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    invoke-virtual {p0, v0}, Lqws;->m(Lqwa;)V

    .line 10
    .line 11
    .line 12
    invoke-direct {p0, v0}, Lqws;->o(Lqwa;)V

    .line 13
    .line 14
    .line 15
    :cond_0
    return-void
.end method
