.class public final Lnmb;
.super Lnkf;
.source "PG"


# instance fields
.field public f:F

.field public g:Z

.field public h:Landroid/graphics/Point;

.field public i:Ljava/lang/Runnable;

.field public j:I

.field public k:I

.field public final l:Lqhw;

.field public m:Lnng;

.field public final n:Lnrb;

.field private final o:Landroid/graphics/Rect;

.field private p:Landroid/graphics/Rect;

.field private q:Landroid/graphics/Rect;


# direct methods
.method public constructor <init>(Lqhw;Lacjv;Lnrb;Lmsa;Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetSoftKeyboardView;Landroid/graphics/Rect;Z)V
    .locals 0

    .line 1
    invoke-direct {p0, p2, p4, p5, p7}, Lnkf;-><init>(Lacjv;Lmsa;Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetSoftKeyboardView;Z)V

    .line 2
    .line 3
    .line 4
    const/high16 p2, 0x3f000000    # 0.5f

    .line 5
    .line 6
    iput p2, p0, Lnmb;->f:F

    .line 7
    .line 8
    iput-object p1, p0, Lnmb;->l:Lqhw;

    .line 9
    .line 10
    iput-object p3, p0, Lnmb;->n:Lnrb;

    .line 11
    .line 12
    iput-object p6, p0, Lnmb;->o:Landroid/graphics/Rect;

    .line 13
    .line 14
    return-void
.end method

.method private final u()V
    .locals 1

    .line 1
    iget-object v0, p0, Lnmb;->i:Ljava/lang/Runnable;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-static {v0}, Lvmf;->f(Ljava/lang/Runnable;)V

    .line 6
    .line 7
    .line 8
    const/4 v0, 0x0

    .line 9
    iput-object v0, p0, Lnmb;->i:Ljava/lang/Runnable;

    .line 10
    .line 11
    :cond_0
    return-void
.end method

.method private final v(Landroid/graphics/Rect;FF)V
    .locals 7

    .line 1
    const/high16 v0, 0x3f000000    # 0.5f

    .line 2
    .line 3
    if-eqz p1, :cond_2

    .line 4
    .line 5
    iget-object v1, p0, Lnmb;->b:Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetSoftKeyboardView;

    .line 6
    .line 7
    invoke-virtual {v1}, Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetSoftKeyboardView;->getHeight()I

    .line 8
    .line 9
    .line 10
    move-result v2

    .line 11
    int-to-float v3, v2

    .line 12
    mul-float v4, v3, v0

    .line 13
    .line 14
    add-float v5, p3, v3

    .line 15
    .line 16
    iget v6, p1, Landroid/graphics/Rect;->top:I

    .line 17
    .line 18
    int-to-float v6, v6

    .line 19
    sub-float/2addr v5, v4

    .line 20
    cmpg-float v5, v5, v6

    .line 21
    .line 22
    if-ltz v5, :cond_2

    .line 23
    .line 24
    sub-float v5, p3, v4

    .line 25
    .line 26
    iget v6, p1, Landroid/graphics/Rect;->bottom:I

    .line 27
    .line 28
    int-to-float v6, v6

    .line 29
    cmpl-float v5, v5, v6

    .line 30
    .line 31
    if-gtz v5, :cond_2

    .line 32
    .line 33
    iget-boolean v5, p0, Lnkf;->c:Z

    .line 34
    .line 35
    if-eqz v5, :cond_0

    .line 36
    .line 37
    invoke-virtual {v1}, Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetSoftKeyboardView;->getWidth()I

    .line 38
    .line 39
    .line 40
    move-result v1

    .line 41
    int-to-float v1, v1

    .line 42
    iget v5, p0, Lnmb;->f:F

    .line 43
    .line 44
    mul-float/2addr v5, v1

    .line 45
    add-float/2addr v1, p2

    .line 46
    iget v6, p1, Landroid/graphics/Rect;->left:I

    .line 47
    .line 48
    int-to-float v6, v6

    .line 49
    sub-float/2addr v1, v5

    .line 50
    cmpg-float v1, v1, v6

    .line 51
    .line 52
    if-ltz v1, :cond_2

    .line 53
    .line 54
    sub-float v1, p2, v5

    .line 55
    .line 56
    iget v5, p1, Landroid/graphics/Rect;->right:I

    .line 57
    .line 58
    int-to-float v5, v5

    .line 59
    cmpl-float v1, v1, v5

    .line 60
    .line 61
    if-gtz v1, :cond_2

    .line 62
    .line 63
    :cond_0
    iget-object v1, p0, Lnkf;->d:Landroid/graphics/Rect;

    .line 64
    .line 65
    iget v5, p1, Landroid/graphics/Rect;->top:I

    .line 66
    .line 67
    sub-int/2addr v5, v2

    .line 68
    int-to-float v2, v5

    .line 69
    add-float/2addr v2, v4

    .line 70
    iget v5, v1, Landroid/graphics/Rect;->top:I

    .line 71
    .line 72
    int-to-float v5, v5

    .line 73
    add-float/2addr v5, v4

    .line 74
    cmpg-float v5, v2, v5

    .line 75
    .line 76
    if-gez v5, :cond_1

    .line 77
    .line 78
    iget p1, p1, Landroid/graphics/Rect;->bottom:I

    .line 79
    .line 80
    int-to-float p1, p1

    .line 81
    add-float v2, p1, v4

    .line 82
    .line 83
    :cond_1
    iget p1, v1, Landroid/graphics/Rect;->top:I

    .line 84
    .line 85
    int-to-float p1, p1

    .line 86
    add-float/2addr p1, v4

    .line 87
    cmpl-float p1, v2, p1

    .line 88
    .line 89
    if-ltz p1, :cond_2

    .line 90
    .line 91
    add-float/2addr v3, v2

    .line 92
    sub-float/2addr v3, v4

    .line 93
    iget p1, v1, Landroid/graphics/Rect;->bottom:I

    .line 94
    .line 95
    int-to-float p1, p1

    .line 96
    cmpg-float p1, v3, p1

    .line 97
    .line 98
    if-gtz p1, :cond_2

    .line 99
    .line 100
    move p3, v2

    .line 101
    :cond_2
    iget p1, p0, Lnmb;->f:F

    .line 102
    .line 103
    invoke-virtual {p0, p2, p3, p1, v0}, Lnkf;->k(FFFF)V

    .line 104
    .line 105
    .line 106
    return-void
.end method

.method private final w(F)V
    .locals 1

    .line 1
    iget-object p0, p0, Lnmb;->b:Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetSoftKeyboardView;

    .line 2
    .line 3
    const/high16 v0, 0x3f000000    # 0.5f

    .line 4
    .line 5
    invoke-virtual {p0, p1, v0}, Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetSoftKeyboardView;->q(FF)V

    .line 6
    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final c()I
    .locals 1

    .line 1
    iget-boolean v0, p0, Lnkf;->c:Z

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    iget-object v0, p0, Lnkf;->d:Landroid/graphics/Rect;

    .line 6
    .line 7
    invoke-virtual {v0}, Landroid/graphics/Rect;->centerX()I

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    int-to-float v0, v0

    .line 12
    invoke-virtual {p0}, Lnkf;->a()F

    .line 13
    .line 14
    .line 15
    move-result p0

    .line 16
    cmpg-float p0, v0, p0

    .line 17
    .line 18
    if-gez p0, :cond_0

    .line 19
    .line 20
    const/4 p0, 0x2

    .line 21
    goto :goto_0

    .line 22
    :cond_0
    const/4 p0, 0x1

    .line 23
    goto :goto_0

    .line 24
    :cond_1
    iget-boolean v0, p0, Lnmb;->g:Z

    .line 25
    .line 26
    if-eqz v0, :cond_3

    .line 27
    .line 28
    invoke-virtual {p0}, Lnkf;->a()F

    .line 29
    .line 30
    .line 31
    move-result v0

    .line 32
    iget-object p0, p0, Lnkf;->d:Landroid/graphics/Rect;

    .line 33
    .line 34
    invoke-virtual {p0}, Landroid/graphics/Rect;->centerX()I

    .line 35
    .line 36
    .line 37
    move-result p0

    .line 38
    int-to-float p0, p0

    .line 39
    cmpl-float p0, v0, p0

    .line 40
    .line 41
    if-nez p0, :cond_2

    .line 42
    .line 43
    const/4 p0, 0x4

    .line 44
    goto :goto_0

    .line 45
    :cond_2
    const/4 p0, 0x3

    .line 46
    goto :goto_0

    .line 47
    :cond_3
    const/4 p0, 0x0

    .line 48
    :goto_0
    return p0
.end method

.method protected final d()Landroid/graphics/Rect;
    .locals 1

    .line 1
    iget-object v0, p0, Lnmb;->o:Landroid/graphics/Rect;

    .line 2
    .line 3
    invoke-super {p0}, Lnkf;->d()Landroid/graphics/Rect;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    invoke-virtual {p0, p0, v0}, Landroid/graphics/Rect;->setIntersect(Landroid/graphics/Rect;Landroid/graphics/Rect;)Z

    .line 10
    .line 11
    .line 12
    :cond_0
    return-object p0
.end method

.method protected final e(Landroid/view/inputmethod/CursorAnchorInfo;)V
    .locals 2

    .line 1
    iget-object v0, p0, Lnmb;->b:Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetSoftKeyboardView;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    invoke-static {p1, v1}, Lrfl;->E(Landroid/view/inputmethod/CursorAnchorInfo;I)Landroid/graphics/Rect;

    .line 5
    .line 6
    .line 7
    move-result-object p1

    .line 8
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetSoftKeyboardView;->getResources()Landroid/content/res/Resources;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    const v1, 0x7f0709cf

    .line 13
    .line 14
    .line 15
    invoke-virtual {v0, v1}, Landroid/content/res/Resources;->getDimensionPixelOffset(I)I

    .line 16
    .line 17
    .line 18
    move-result v0

    .line 19
    neg-int v0, v0

    .line 20
    invoke-virtual {p1, v0, v0}, Landroid/graphics/Rect;->inset(II)V

    .line 21
    .line 22
    .line 23
    invoke-virtual {p0, p1}, Lnmb;->r(Landroid/graphics/Rect;)V

    .line 24
    .line 25
    .line 26
    return-void
.end method

.method protected final f(IIII)V
    .locals 2

    .line 1
    iget-object v0, p0, Lnmb;->b:Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetSoftKeyboardView;

    .line 2
    .line 3
    invoke-static {v0}, Lpjh;->U(Landroid/view/View;)F

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    iget v1, p0, Lnmb;->f:F

    .line 8
    .line 9
    cmpl-float v1, v0, v1

    .line 10
    .line 11
    if-eqz v1, :cond_0

    .line 12
    .line 13
    iput v0, p0, Lnmb;->f:F

    .line 14
    .line 15
    invoke-direct {p0, v0}, Lnmb;->w(F)V

    .line 16
    .line 17
    .line 18
    const/4 v0, 0x1

    .line 19
    goto :goto_0

    .line 20
    :cond_0
    const/4 v0, 0x0

    .line 21
    :goto_0
    if-eqz p3, :cond_2

    .line 22
    .line 23
    if-eqz p4, :cond_2

    .line 24
    .line 25
    if-ne p1, p3, :cond_1

    .line 26
    .line 27
    if-ne p2, p4, :cond_1

    .line 28
    .line 29
    if-eqz v0, :cond_2

    .line 30
    .line 31
    :cond_1
    invoke-virtual {p0}, Lnmb;->n()V

    .line 32
    .line 33
    .line 34
    :cond_2
    return-void
.end method

.method public final g()V
    .locals 2

    .line 1
    invoke-super {p0}, Lnkf;->g()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lnmb;->b:Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetSoftKeyboardView;

    .line 5
    .line 6
    const/4 v1, 0x0

    .line 7
    iput-object v1, v0, Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetSoftKeyboardView;->r:Lnmb;

    .line 8
    .line 9
    invoke-direct {p0}, Lnmb;->u()V

    .line 10
    .line 11
    .line 12
    invoke-virtual {p0}, Lnmb;->q()V

    .line 13
    .line 14
    .line 15
    iput-object v1, p0, Lnmb;->p:Landroid/graphics/Rect;

    .line 16
    .line 17
    iput-object v1, p0, Lnmb;->q:Landroid/graphics/Rect;

    .line 18
    .line 19
    return-void
.end method

.method public final h(Landroid/graphics/Point;Z)V
    .locals 4

    .line 1
    iput-object p1, p0, Lnmb;->h:Landroid/graphics/Point;

    .line 2
    .line 3
    if-eqz p2, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Lnkf;->i()V

    .line 6
    .line 7
    .line 8
    iget-object v0, p0, Lnmb;->b:Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetSoftKeyboardView;

    .line 9
    .line 10
    new-instance v1, Lnbe;

    .line 11
    .line 12
    const/16 v2, 0x14

    .line 13
    .line 14
    invoke-direct {v1, p0, v2}, Lnbe;-><init>(Ljava/lang/Object;I)V

    .line 15
    .line 16
    .line 17
    const-wide/16 v2, 0x1f4

    .line 18
    .line 19
    invoke-virtual {v0, v1, v2, v3}, Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetSoftKeyboardView;->postDelayed(Ljava/lang/Runnable;J)Z

    .line 20
    .line 21
    .line 22
    goto :goto_0

    .line 23
    :cond_0
    invoke-virtual {p0}, Lnkf;->l()V

    .line 24
    .line 25
    .line 26
    const/4 v0, 0x0

    .line 27
    iput-object v0, p0, Lnmb;->p:Landroid/graphics/Rect;

    .line 28
    .line 29
    iput-object v0, p0, Lnmb;->q:Landroid/graphics/Rect;

    .line 30
    .line 31
    :goto_0
    iget-object v0, p0, Lnmb;->b:Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetSoftKeyboardView;

    .line 32
    .line 33
    iput-object p0, v0, Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetSoftKeyboardView;->r:Lnmb;

    .line 34
    .line 35
    invoke-static {v0}, Lpjh;->U(Landroid/view/View;)F

    .line 36
    .line 37
    .line 38
    move-result v0

    .line 39
    iput v0, p0, Lnmb;->f:F

    .line 40
    .line 41
    invoke-direct {p0, v0}, Lnmb;->w(F)V

    .line 42
    .line 43
    .line 44
    invoke-super {p0, p1, p2}, Lnkf;->h(Landroid/graphics/Point;Z)V

    .line 45
    .line 46
    .line 47
    return-void
.end method

.method protected final n()V
    .locals 13

    .line 1
    iget-object v0, p0, Lnmb;->b:Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetSoftKeyboardView;

    .line 2
    .line 3
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetSoftKeyboardView;->getContext()Landroid/content/Context;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetSoftKeyboardView;->getWidth()I

    .line 8
    .line 9
    .line 10
    move-result v2

    .line 11
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetSoftKeyboardView;->getHeight()I

    .line 12
    .line 13
    .line 14
    move-result v3

    .line 15
    iget-boolean v4, p0, Lnkf;->c:Z

    .line 16
    .line 17
    if-eqz v4, :cond_0

    .line 18
    .line 19
    if-nez v2, :cond_1

    .line 20
    .line 21
    invoke-static {v1}, Lpjh;->Y(Landroid/content/Context;)I

    .line 22
    .line 23
    .line 24
    move-result v2

    .line 25
    goto :goto_0

    .line 26
    :cond_0
    if-nez v3, :cond_1

    .line 27
    .line 28
    invoke-static {v1}, Lpjh;->X(Landroid/content/Context;)I

    .line 29
    .line 30
    .line 31
    move-result v3

    .line 32
    :cond_1
    :goto_0
    iget v5, p0, Lnmb;->f:F

    .line 33
    .line 34
    iget-object v6, p0, Lnmb;->h:Landroid/graphics/Point;

    .line 35
    .line 36
    const/4 v7, 0x1

    .line 37
    const/4 v8, 0x0

    .line 38
    if-eqz v6, :cond_2

    .line 39
    .line 40
    new-instance v9, Landroid/graphics/PointF;

    .line 41
    .line 42
    invoke-direct {v9, v6}, Landroid/graphics/PointF;-><init>(Landroid/graphics/Point;)V

    .line 43
    .line 44
    .line 45
    goto :goto_1

    .line 46
    :cond_2
    iget-object v6, p0, Lnkf;->a:Lmsa;

    .line 47
    .line 48
    iget-object v9, p0, Lnkf;->d:Landroid/graphics/Rect;

    .line 49
    .line 50
    if-eqz v4, :cond_6

    .line 51
    .line 52
    const-string v4, "vertical_"

    .line 53
    .line 54
    invoke-static {v1, v6, v4}, Lpjh;->aa(Landroid/content/Context;Lmsa;Ljava/lang/String;)Landroid/graphics/PointF;

    .line 55
    .line 56
    .line 57
    move-result-object v4

    .line 58
    iget v6, v4, Landroid/graphics/PointF;->x:F

    .line 59
    .line 60
    invoke-static {v6}, Lpjh;->ar(F)Z

    .line 61
    .line 62
    .line 63
    move-result v6

    .line 64
    iget v10, v4, Landroid/graphics/PointF;->y:F

    .line 65
    .line 66
    invoke-static {v10}, Lpjh;->ar(F)Z

    .line 67
    .line 68
    .line 69
    move-result v10

    .line 70
    if-eqz v6, :cond_3

    .line 71
    .line 72
    if-nez v10, :cond_5

    .line 73
    .line 74
    move v10, v8

    .line 75
    :cond_3
    invoke-static {v9, v2}, Lpjh;->ax(Landroid/graphics/Rect;I)Landroid/graphics/Point;

    .line 76
    .line 77
    .line 78
    move-result-object v9

    .line 79
    if-nez v6, :cond_4

    .line 80
    .line 81
    iget v6, v9, Landroid/graphics/Point;->x:I

    .line 82
    .line 83
    int-to-float v6, v6

    .line 84
    iput v6, v4, Landroid/graphics/PointF;->x:F

    .line 85
    .line 86
    :cond_4
    if-nez v10, :cond_5

    .line 87
    .line 88
    iget v6, v9, Landroid/graphics/Point;->y:I

    .line 89
    .line 90
    int-to-float v6, v6

    .line 91
    iput v6, v4, Landroid/graphics/PointF;->y:F

    .line 92
    .line 93
    :cond_5
    move-object v9, v4

    .line 94
    move v4, v7

    .line 95
    goto :goto_1

    .line 96
    :cond_6
    const-string v4, ""

    .line 97
    .line 98
    invoke-static {v1, v6, v4}, Lpjh;->aa(Landroid/content/Context;Lmsa;Ljava/lang/String;)Landroid/graphics/PointF;

    .line 99
    .line 100
    .line 101
    move-result-object v4

    .line 102
    iget v6, v4, Landroid/graphics/PointF;->x:F

    .line 103
    .line 104
    invoke-static {v6}, Lpjh;->ar(F)Z

    .line 105
    .line 106
    .line 107
    move-result v6

    .line 108
    iget v10, v4, Landroid/graphics/PointF;->y:F

    .line 109
    .line 110
    invoke-static {v10}, Lpjh;->ar(F)Z

    .line 111
    .line 112
    .line 113
    move-result v10

    .line 114
    if-eqz v6, :cond_7

    .line 115
    .line 116
    if-nez v10, :cond_9

    .line 117
    .line 118
    move v10, v8

    .line 119
    :cond_7
    invoke-static {v9, v3}, Lpjh;->aw(Landroid/graphics/Rect;I)Landroid/graphics/Point;

    .line 120
    .line 121
    .line 122
    move-result-object v9

    .line 123
    if-nez v6, :cond_8

    .line 124
    .line 125
    iget v6, v9, Landroid/graphics/Point;->x:I

    .line 126
    .line 127
    int-to-float v6, v6

    .line 128
    iput v6, v4, Landroid/graphics/PointF;->x:F

    .line 129
    .line 130
    :cond_8
    if-nez v10, :cond_9

    .line 131
    .line 132
    iget v6, v9, Landroid/graphics/Point;->y:I

    .line 133
    .line 134
    int-to-float v6, v6

    .line 135
    iput v6, v4, Landroid/graphics/PointF;->y:F

    .line 136
    .line 137
    :cond_9
    move-object v9, v4

    .line 138
    move v4, v8

    .line 139
    :goto_1
    iget-object v6, p0, Lnkf;->d:Landroid/graphics/Rect;

    .line 140
    .line 141
    const/high16 v10, 0x3f000000    # 0.5f

    .line 142
    .line 143
    if-eqz v4, :cond_b

    .line 144
    .line 145
    int-to-float v4, v2

    .line 146
    mul-float/2addr v4, v5

    .line 147
    iget v11, v9, Landroid/graphics/PointF;->x:F

    .line 148
    .line 149
    invoke-virtual {v6}, Landroid/graphics/Rect;->centerX()I

    .line 150
    .line 151
    .line 152
    move-result v12

    .line 153
    int-to-float v12, v12

    .line 154
    cmpl-float v11, v11, v12

    .line 155
    .line 156
    if-lez v11, :cond_a

    .line 157
    .line 158
    iget v11, v6, Landroid/graphics/Rect;->right:I

    .line 159
    .line 160
    int-to-float v11, v11

    .line 161
    sub-float/2addr v11, v4

    .line 162
    iput v11, v9, Landroid/graphics/PointF;->x:F

    .line 163
    .line 164
    goto :goto_2

    .line 165
    :cond_a
    iget v11, v6, Landroid/graphics/Rect;->left:I

    .line 166
    .line 167
    int-to-float v11, v11

    .line 168
    add-float/2addr v11, v4

    .line 169
    iput v11, v9, Landroid/graphics/PointF;->x:F

    .line 170
    .line 171
    goto :goto_2

    .line 172
    :cond_b
    iget v4, v9, Landroid/graphics/PointF;->y:F

    .line 173
    .line 174
    invoke-virtual {p0, v1, v3, v4}, Lnmb;->t(Landroid/content/Context;IF)Z

    .line 175
    .line 176
    .line 177
    move-result v4

    .line 178
    if-eqz v4, :cond_c

    .line 179
    .line 180
    invoke-virtual {v6}, Landroid/graphics/Rect;->centerX()I

    .line 181
    .line 182
    .line 183
    move-result v4

    .line 184
    iget v11, v9, Landroid/graphics/PointF;->x:F

    .line 185
    .line 186
    invoke-static {v1, v4, v11}, Lpjh;->V(Landroid/content/Context;IF)F

    .line 187
    .line 188
    .line 189
    move-result v4

    .line 190
    iput v4, v9, Landroid/graphics/PointF;->x:F

    .line 191
    .line 192
    iget v4, v6, Landroid/graphics/Rect;->bottom:I

    .line 193
    .line 194
    invoke-static {v4, v3, v10}, Lpjh;->W(IIF)I

    .line 195
    .line 196
    .line 197
    move-result v4

    .line 198
    int-to-float v4, v4

    .line 199
    iput v4, v9, Landroid/graphics/PointF;->y:F

    .line 200
    .line 201
    :cond_c
    :goto_2
    iget v4, v9, Landroid/graphics/PointF;->x:F

    .line 202
    .line 203
    invoke-static {v6, v2, v5, v4}, Lpjh;->S(Landroid/graphics/Rect;IFF)F

    .line 204
    .line 205
    .line 206
    move-result v2

    .line 207
    iput v2, v9, Landroid/graphics/PointF;->x:F

    .line 208
    .line 209
    iget v2, v9, Landroid/graphics/PointF;->y:F

    .line 210
    .line 211
    invoke-static {v6, v3, v10, v2}, Lpjh;->T(Landroid/graphics/Rect;IFF)F

    .line 212
    .line 213
    .line 214
    move-result v2

    .line 215
    iput v2, v9, Landroid/graphics/PointF;->y:F

    .line 216
    .line 217
    iget v2, v9, Landroid/graphics/PointF;->y:F

    .line 218
    .line 219
    invoke-virtual {p0, v1, v3, v2}, Lnmb;->t(Landroid/content/Context;IF)Z

    .line 220
    .line 221
    .line 222
    move-result v1

    .line 223
    iput-boolean v1, p0, Lnmb;->g:Z

    .line 224
    .line 225
    if-eqz v1, :cond_d

    .line 226
    .line 227
    invoke-virtual {p0, v7}, Lnmb;->s(Z)V

    .line 228
    .line 229
    .line 230
    goto :goto_3

    .line 231
    :cond_d
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetSoftKeyboardView;->isLayoutRequested()Z

    .line 232
    .line 233
    .line 234
    move-result v0

    .line 235
    if-eqz v0, :cond_e

    .line 236
    .line 237
    iget-object v0, p0, Lnmb;->i:Ljava/lang/Runnable;

    .line 238
    .line 239
    if-nez v0, :cond_f

    .line 240
    .line 241
    new-instance v0, Lnbe;

    .line 242
    .line 243
    const/16 v1, 0x13

    .line 244
    .line 245
    invoke-direct {v0, p0, v1}, Lnbe;-><init>(Ljava/lang/Object;I)V

    .line 246
    .line 247
    .line 248
    iput-object v0, p0, Lnmb;->i:Ljava/lang/Runnable;

    .line 249
    .line 250
    invoke-static {v0}, Lvmf;->e(Ljava/lang/Runnable;)V

    .line 251
    .line 252
    .line 253
    goto :goto_3

    .line 254
    :cond_e
    invoke-virtual {p0, v8}, Lnmb;->s(Z)V

    .line 255
    .line 256
    .line 257
    :cond_f
    :goto_3
    iget-object v0, p0, Lnmb;->p:Landroid/graphics/Rect;

    .line 258
    .line 259
    const/4 v1, 0x0

    .line 260
    if-eqz v0, :cond_11

    .line 261
    .line 262
    iget-boolean v2, p0, Lnmb;->g:Z

    .line 263
    .line 264
    if-nez v2, :cond_10

    .line 265
    .line 266
    iput-object v0, p0, Lnmb;->q:Landroid/graphics/Rect;

    .line 267
    .line 268
    :cond_10
    iput-object v1, p0, Lnmb;->p:Landroid/graphics/Rect;

    .line 269
    .line 270
    :cond_11
    iget-boolean v0, p0, Lnmb;->g:Z

    .line 271
    .line 272
    if-eqz v0, :cond_12

    .line 273
    .line 274
    iput-object v1, p0, Lnmb;->q:Landroid/graphics/Rect;

    .line 275
    .line 276
    :cond_12
    iget-object v0, p0, Lnmb;->q:Landroid/graphics/Rect;

    .line 277
    .line 278
    iget v1, v9, Landroid/graphics/PointF;->x:F

    .line 279
    .line 280
    iget v2, v9, Landroid/graphics/PointF;->y:F

    .line 281
    .line 282
    invoke-direct {p0, v0, v1, v2}, Lnmb;->v(Landroid/graphics/Rect;FF)V

    .line 283
    .line 284
    .line 285
    return-void
.end method

.method public final o()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final p()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final q()V
    .locals 1

    .line 1
    iget-object v0, p0, Lnmb;->m:Lnng;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0}, Lnng;->b()V

    .line 6
    .line 7
    .line 8
    const/4 v0, 0x0

    .line 9
    iput-object v0, p0, Lnmb;->m:Lnng;

    .line 10
    .line 11
    :cond_0
    return-void
.end method

.method public final r(Landroid/graphics/Rect;)V
    .locals 2

    .line 1
    iget-boolean v0, p0, Lnkf;->e:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v0, p0, Lnmb;->b:Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetSoftKeyboardView;

    .line 6
    .line 7
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetSoftKeyboardView;->getWidth()I

    .line 8
    .line 9
    .line 10
    move-result v1

    .line 11
    if-eqz v1, :cond_0

    .line 12
    .line 13
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetSoftKeyboardView;->getHeight()I

    .line 14
    .line 15
    .line 16
    move-result v0

    .line 17
    if-eqz v0, :cond_0

    .line 18
    .line 19
    iget-boolean v0, p0, Lnmb;->g:Z

    .line 20
    .line 21
    if-nez v0, :cond_1

    .line 22
    .line 23
    iput-object p1, p0, Lnmb;->q:Landroid/graphics/Rect;

    .line 24
    .line 25
    if-eqz p1, :cond_1

    .line 26
    .line 27
    invoke-virtual {p0}, Lnkf;->a()F

    .line 28
    .line 29
    .line 30
    move-result v0

    .line 31
    invoke-virtual {p0}, Lnkf;->b()F

    .line 32
    .line 33
    .line 34
    move-result v1

    .line 35
    invoke-direct {p0, p1, v0, v1}, Lnmb;->v(Landroid/graphics/Rect;FF)V

    .line 36
    .line 37
    .line 38
    goto :goto_0

    .line 39
    :cond_0
    iput-object p1, p0, Lnmb;->p:Landroid/graphics/Rect;

    .line 40
    .line 41
    :cond_1
    :goto_0
    return-void
.end method

.method public final s(Z)V
    .locals 0

    .line 1
    invoke-direct {p0}, Lnmb;->u()V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0, p1}, Lnkf;->j(Z)V

    .line 5
    .line 6
    .line 7
    return-void
.end method

.method public final t(Landroid/content/Context;IF)Z
    .locals 1

    .line 1
    iget-boolean v0, p0, Lnkf;->c:Z

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    iget-object p0, p0, Lnkf;->d:Landroid/graphics/Rect;

    .line 6
    .line 7
    iget p0, p0, Landroid/graphics/Rect;->bottom:I

    .line 8
    .line 9
    int-to-float p2, p2

    .line 10
    const/high16 v0, 0x3f000000    # 0.5f

    .line 11
    .line 12
    mul-float/2addr p2, v0

    .line 13
    add-float/2addr p3, p2

    .line 14
    float-to-int p2, p3

    .line 15
    invoke-static {p1, p0, p2}, Lpjh;->au(Landroid/content/Context;II)Z

    .line 16
    .line 17
    .line 18
    move-result p0

    .line 19
    if-eqz p0, :cond_0

    .line 20
    .line 21
    const/4 p0, 0x1

    .line 22
    goto :goto_0

    .line 23
    :cond_0
    const/4 p0, 0x0

    .line 24
    :goto_0
    return p0
.end method
