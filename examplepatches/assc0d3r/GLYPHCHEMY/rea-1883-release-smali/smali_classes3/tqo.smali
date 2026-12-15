.class public final Ltqo;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public a:Landroid/view/inputmethod/CursorAnchorInfo;

.field public b:Z

.field private final c:Lqxf;

.field private final d:Z

.field private final e:Z


# direct methods
.method public constructor <init>(Lqxf;ZZ)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ltqo;->c:Lqxf;

    .line 5
    .line 6
    iput-boolean p2, p0, Ltqo;->d:Z

    .line 7
    .line 8
    iput-boolean p3, p0, Ltqo;->e:Z

    .line 9
    .line 10
    xor-int/lit8 p3, p3, 0x1

    .line 11
    .line 12
    iput-boolean p3, p0, Ltqo;->b:Z

    .line 13
    .line 14
    return-void
.end method

.method private final d(Landroid/view/View;)Lqyi;
    .locals 1

    .line 1
    invoke-static {}, Lqyi;->v()Lqye;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {v0, p1}, Lqye;->F(Landroid/view/View;)V

    .line 6
    .line 7
    .line 8
    iget-object p0, p0, Ltqo;->c:Lqxf;

    .line 9
    .line 10
    invoke-interface {p0}, Lqxf;->a()Landroid/view/View;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    invoke-virtual {v0, p0}, Lqye;->e(Landroid/view/View;)V

    .line 15
    .line 16
    .line 17
    const/high16 p0, 0x3f000000    # 0.5f

    .line 18
    .line 19
    invoke-virtual {v0, p0}, Lqye;->G(F)V

    .line 20
    .line 21
    .line 22
    invoke-virtual {v0}, Lqye;->P()V

    .line 23
    .line 24
    .line 25
    invoke-virtual {v0}, Lqye;->O()V

    .line 26
    .line 27
    .line 28
    sget-object p0, Lqxe;->a:Lqxe;

    .line 29
    .line 30
    iput-object p0, v0, Lqye;->f:Lqxe;

    .line 31
    .line 32
    invoke-virtual {v0}, Lqye;->c()Lqyi;

    .line 33
    .line 34
    .line 35
    move-result-object p0

    .line 36
    return-object p0
.end method

.method private final e(Landroid/graphics/Rect;Landroid/view/View;IILandroid/graphics/Rect;Z)Lqyi;
    .locals 9

    .line 1
    new-instance v0, Landroid/graphics/Rect;

    invoke-direct {v0}, Landroid/graphics/Rect;-><init>()V

    .line 2
    invoke-static {v0}, Ltsh;->A(Landroid/graphics/Rect;)V

    .line 3
    iget v1, v0, Landroid/graphics/Rect;->left:I

    iget v2, p5, Landroid/graphics/Rect;->left:I

    add-int/2addr v1, v2

    iput v1, v0, Landroid/graphics/Rect;->left:I

    .line 4
    iget v1, v0, Landroid/graphics/Rect;->right:I

    iget p5, p5, Landroid/graphics/Rect;->right:I

    sub-int/2addr v1, p5

    iput v1, v0, Landroid/graphics/Rect;->right:I

    .line 5
    invoke-static {p2, v0}, Ltrw;->e(Landroid/view/View;Landroid/graphics/Rect;)Landroid/util/Size;

    move-result-object p5

    .line 6
    invoke-virtual {p2}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    move-result-object v1

    .line 7
    instance-of v2, v1, Landroid/view/ViewGroup$MarginLayoutParams;

    if-eqz v2, :cond_0

    check-cast v1, Landroid/view/ViewGroup$MarginLayoutParams;

    .line 8
    iget v2, v1, Landroid/view/ViewGroup$MarginLayoutParams;->bottomMargin:I

    iget v1, v1, Landroid/view/ViewGroup$MarginLayoutParams;->topMargin:I

    add-int/2addr v2, v1

    goto :goto_0

    :cond_0
    const/4 v2, 0x0

    .line 9
    :goto_0
    iget v1, p1, Landroid/graphics/Rect;->left:I

    add-int/2addr v1, p4

    iget-boolean p4, p0, Ltqo;->e:Z

    if-eqz p4, :cond_1

    .line 10
    iget v3, p1, Landroid/graphics/Rect;->top:I

    invoke-virtual {p5}, Landroid/util/Size;->getHeight()I

    move-result v4

    sub-int/2addr v3, v4

    sub-int/2addr v3, v2

    goto :goto_1

    .line 11
    :cond_1
    iget v3, p1, Landroid/graphics/Rect;->bottom:I

    :goto_1
    add-int/lit8 v4, p3, -0x1

    const/4 v5, 0x0

    if-eqz p3, :cond_8

    const/4 p3, 0x1

    if-eqz v4, :cond_4

    if-eq v4, p3, :cond_3

    const/4 v6, 0x2

    if-ne v4, v6, :cond_2

    const/high16 v4, 0x3f000000    # 0.5f

    goto :goto_2

    :cond_2
    new-instance p0, Ljava/lang/RuntimeException;

    .line 12
    invoke-direct {p0, v5, v5}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    throw p0

    :cond_3
    const/4 v4, 0x0

    goto :goto_2

    :cond_4
    const/high16 v4, 0x3f800000    # 1.0f

    .line 13
    :goto_2
    invoke-virtual {p5}, Landroid/util/Size;->getWidth()I

    move-result v5

    int-to-float v6, v5

    mul-float/2addr v6, v4

    .line 14
    invoke-static {v6}, Ljava/lang/Math;->round(F)I

    move-result v6

    .line 15
    iget v7, v0, Landroid/graphics/Rect;->left:I

    sub-int/2addr v1, v6

    iget v8, v0, Landroid/graphics/Rect;->right:I

    sub-int/2addr v8, v5

    invoke-static {v1, v8}, Ljava/lang/Math;->min(II)I

    move-result v1

    invoke-static {v7, v1}, Ljava/lang/Math;->max(II)I

    move-result v1

    add-int/2addr v6, v1

    new-instance v7, Landroid/graphics/Rect;

    .line 16
    invoke-direct {v7}, Landroid/graphics/Rect;-><init>()V

    .line 17
    iput v1, v7, Landroid/graphics/Rect;->left:I

    .line 18
    iput v3, v7, Landroid/graphics/Rect;->top:I

    .line 19
    iget v1, v7, Landroid/graphics/Rect;->left:I

    add-int/2addr v1, v5

    iput v1, v7, Landroid/graphics/Rect;->right:I

    .line 20
    iget v1, v7, Landroid/graphics/Rect;->top:I

    invoke-virtual {p5}, Landroid/util/Size;->getHeight()I

    move-result v5

    add-int/2addr v1, v5

    add-int/2addr v1, v2

    iput v1, v7, Landroid/graphics/Rect;->bottom:I

    .line 21
    iget v1, v7, Landroid/graphics/Rect;->top:I

    iget v5, v0, Landroid/graphics/Rect;->top:I

    if-lt v1, v5, :cond_5

    iget v1, v7, Landroid/graphics/Rect;->bottom:I

    iget v0, v0, Landroid/graphics/Rect;->bottom:I

    if-gt v1, v0, :cond_5

    if-nez p6, :cond_7

    iget-object p6, p0, Ltqo;->c:Lqxf;

    .line 22
    invoke-interface {p6, v7}, Lqxf;->B(Landroid/graphics/Rect;)Z

    move-result p6

    if-eqz p6, :cond_7

    :cond_5
    if-eqz p4, :cond_6

    .line 23
    iget p1, p1, Landroid/graphics/Rect;->bottom:I

    goto :goto_3

    .line 24
    :cond_6
    iget p1, p1, Landroid/graphics/Rect;->top:I

    invoke-virtual {p5}, Landroid/util/Size;->getHeight()I

    move-result p4

    sub-int/2addr p1, p4

    sub-int/2addr p1, v2

    :goto_3
    move v3, p1

    .line 25
    iget-boolean p1, p0, Ltqo;->b:Z

    xor-int/2addr p1, p3

    iput-boolean p1, p0, Ltqo;->b:Z

    .line 26
    :cond_7
    invoke-static {}, Lqyi;->v()Lqye;

    move-result-object p1

    .line 27
    invoke-virtual {p1, p2}, Lqye;->F(Landroid/view/View;)V

    iget-object p0, p0, Ltqo;->c:Lqxf;

    .line 28
    invoke-interface {p0}, Lqxf;->a()Landroid/view/View;

    move-result-object p0

    invoke-virtual {p1, p0}, Lqye;->e(Landroid/view/View;)V

    sget-object p0, Lqyd;->d:Lqyd;

    iput-object p0, p1, Lqye;->k:Lqyd;

    .line 29
    invoke-virtual {p1, v6}, Lqye;->K(I)V

    .line 30
    invoke-virtual {p1, v3}, Lqye;->L(I)V

    .line 31
    invoke-virtual {p1, v4}, Lqye;->G(F)V

    .line 32
    invoke-virtual {p1}, Lqye;->c()Lqyi;

    move-result-object p0

    return-object p0

    .line 33
    :cond_8
    throw v5
.end method


# virtual methods
.method public final a()V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-object v0, p0, Ltqo;->a:Landroid/view/inputmethod/CursorAnchorInfo;

    .line 3
    .line 4
    return-void
.end method

.method public final b(Landroid/view/inputmethod/CursorAnchorInfo;Landroid/view/View;IILandroid/graphics/Rect;ZI)Z
    .locals 5

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    iget-object p1, p0, Ltqo;->a:Landroid/view/inputmethod/CursorAnchorInfo;

    .line 4
    .line 5
    goto :goto_0

    .line 6
    :cond_0
    iput-object p1, p0, Ltqo;->a:Landroid/view/inputmethod/CursorAnchorInfo;

    .line 7
    .line 8
    :goto_0
    iget-boolean v0, p0, Ltqo;->e:Z

    .line 9
    .line 10
    const/4 v1, 0x1

    .line 11
    xor-int/2addr v0, v1

    .line 12
    iput-boolean v0, p0, Ltqo;->b:Z

    .line 13
    .line 14
    invoke-virtual {p2}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 15
    .line 16
    .line 17
    move-result-object v0

    .line 18
    invoke-static {v0, p1}, Lrfl;->D(Landroid/content/Context;Landroid/view/inputmethod/CursorAnchorInfo;)Z

    .line 19
    .line 20
    .line 21
    move-result v0

    .line 22
    if-nez v0, :cond_2

    .line 23
    .line 24
    iget-boolean p1, p0, Ltqo;->d:Z

    .line 25
    .line 26
    if-nez p1, :cond_1

    .line 27
    .line 28
    const/4 v1, 0x0

    .line 29
    goto :goto_4

    .line 30
    :cond_1
    invoke-direct {p0, p2}, Ltqo;->d(Landroid/view/View;)Lqyi;

    .line 31
    .line 32
    .line 33
    move-result-object p1

    .line 34
    goto :goto_3

    .line 35
    :cond_2
    if-nez p1, :cond_3

    .line 36
    .line 37
    new-instance p1, Landroid/graphics/Rect;

    .line 38
    .line 39
    invoke-direct {p1}, Landroid/graphics/Rect;-><init>()V

    .line 40
    .line 41
    .line 42
    goto :goto_2

    .line 43
    :cond_3
    invoke-virtual {p1}, Landroid/view/inputmethod/CursorAnchorInfo;->getComposingTextStart()I

    .line 44
    .line 45
    .line 46
    move-result v0

    .line 47
    if-ltz v0, :cond_4

    .line 48
    .line 49
    add-int/2addr v0, p7

    .line 50
    invoke-static {p1, v0}, Lrfl;->C(Landroid/view/inputmethod/CursorAnchorInfo;I)Landroid/graphics/RectF;

    .line 51
    .line 52
    .line 53
    move-result-object p7

    .line 54
    goto :goto_1

    .line 55
    :cond_4
    const/4 p7, 0x0

    .line 56
    :goto_1
    if-nez p7, :cond_5

    .line 57
    .line 58
    invoke-virtual {p1}, Landroid/view/inputmethod/CursorAnchorInfo;->getInsertionMarkerHorizontal()F

    .line 59
    .line 60
    .line 61
    move-result v0

    .line 62
    invoke-static {v0}, Ljava/lang/Float;->isNaN(F)Z

    .line 63
    .line 64
    .line 65
    move-result v0

    .line 66
    if-nez v0, :cond_5

    .line 67
    .line 68
    new-instance p7, Landroid/graphics/RectF;

    .line 69
    .line 70
    invoke-virtual {p1}, Landroid/view/inputmethod/CursorAnchorInfo;->getInsertionMarkerHorizontal()F

    .line 71
    .line 72
    .line 73
    move-result v0

    .line 74
    invoke-virtual {p1}, Landroid/view/inputmethod/CursorAnchorInfo;->getInsertionMarkerTop()F

    .line 75
    .line 76
    .line 77
    move-result v2

    .line 78
    invoke-virtual {p1}, Landroid/view/inputmethod/CursorAnchorInfo;->getInsertionMarkerHorizontal()F

    .line 79
    .line 80
    .line 81
    move-result v3

    .line 82
    invoke-virtual {p1}, Landroid/view/inputmethod/CursorAnchorInfo;->getInsertionMarkerBottom()F

    .line 83
    .line 84
    .line 85
    move-result v4

    .line 86
    invoke-direct {p7, v0, v2, v3, v4}, Landroid/graphics/RectF;-><init>(FFFF)V

    .line 87
    .line 88
    .line 89
    :cond_5
    new-instance v0, Landroid/graphics/Rect;

    .line 90
    .line 91
    invoke-direct {v0}, Landroid/graphics/Rect;-><init>()V

    .line 92
    .line 93
    .line 94
    if-eqz p7, :cond_6

    .line 95
    .line 96
    invoke-virtual {p1}, Landroid/view/inputmethod/CursorAnchorInfo;->getMatrix()Landroid/graphics/Matrix;

    .line 97
    .line 98
    .line 99
    move-result-object p1

    .line 100
    invoke-virtual {p1, p7}, Landroid/graphics/Matrix;->mapRect(Landroid/graphics/RectF;)Z

    .line 101
    .line 102
    .line 103
    invoke-virtual {p7, v0}, Landroid/graphics/RectF;->round(Landroid/graphics/Rect;)V

    .line 104
    .line 105
    .line 106
    :cond_6
    move-object p1, v0

    .line 107
    :goto_2
    invoke-direct/range {p0 .. p6}, Ltqo;->e(Landroid/graphics/Rect;Landroid/view/View;IILandroid/graphics/Rect;Z)Lqyi;

    .line 108
    .line 109
    .line 110
    move-result-object p1

    .line 111
    :goto_3
    iget-object p0, p0, Ltqo;->c:Lqxf;

    .line 112
    .line 113
    invoke-interface {p0, p1}, Lqxf;->v(Lqyi;)V

    .line 114
    .line 115
    .line 116
    :goto_4
    return v1
.end method

.method public final c(Landroid/view/inputmethod/CursorAnchorInfo;Landroid/view/View;IILandroid/graphics/Rect;Z)Z
    .locals 2

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    iget-object p1, p0, Ltqo;->a:Landroid/view/inputmethod/CursorAnchorInfo;

    .line 4
    .line 5
    goto :goto_0

    .line 6
    :cond_0
    iput-object p1, p0, Ltqo;->a:Landroid/view/inputmethod/CursorAnchorInfo;

    .line 7
    .line 8
    :goto_0
    iget-boolean v0, p0, Ltqo;->e:Z

    .line 9
    .line 10
    const/4 v1, 0x1

    .line 11
    xor-int/2addr v0, v1

    .line 12
    iput-boolean v0, p0, Ltqo;->b:Z

    .line 13
    .line 14
    invoke-virtual {p2}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 15
    .line 16
    .line 17
    move-result-object v0

    .line 18
    invoke-static {v0, p1}, Lrfl;->D(Landroid/content/Context;Landroid/view/inputmethod/CursorAnchorInfo;)Z

    .line 19
    .line 20
    .line 21
    move-result v0

    .line 22
    if-nez v0, :cond_2

    .line 23
    .line 24
    iget-boolean p1, p0, Ltqo;->d:Z

    .line 25
    .line 26
    if-nez p1, :cond_1

    .line 27
    .line 28
    const/4 v1, 0x0

    .line 29
    goto :goto_2

    .line 30
    :cond_1
    invoke-direct {p0, p2}, Ltqo;->d(Landroid/view/View;)Lqyi;

    .line 31
    .line 32
    .line 33
    move-result-object p1

    .line 34
    goto :goto_1

    .line 35
    :cond_2
    const/4 v0, 0x3

    .line 36
    invoke-static {p1, v0}, Lrfl;->E(Landroid/view/inputmethod/CursorAnchorInfo;I)Landroid/graphics/Rect;

    .line 37
    .line 38
    .line 39
    move-result-object p1

    .line 40
    invoke-direct/range {p0 .. p6}, Ltqo;->e(Landroid/graphics/Rect;Landroid/view/View;IILandroid/graphics/Rect;Z)Lqyi;

    .line 41
    .line 42
    .line 43
    move-result-object p1

    .line 44
    :goto_1
    iget-object p0, p0, Ltqo;->c:Lqxf;

    .line 45
    .line 46
    invoke-interface {p0, p1}, Lqxf;->v(Lqyi;)V

    .line 47
    .line 48
    .line 49
    :goto_2
    return v1
.end method
