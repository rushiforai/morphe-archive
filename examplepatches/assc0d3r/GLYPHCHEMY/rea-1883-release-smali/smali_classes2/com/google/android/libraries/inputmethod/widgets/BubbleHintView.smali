.class public Lcom/google/android/libraries/inputmethod/widgets/BubbleHintView;
.super Lcom/google/android/libraries/inputmethod/widgets/RectangleWithRoundedArrowDrawableFrameLayout;
.source "PG"


# instance fields
.field public a:Z

.field public b:I

.field public c:I

.field private d:Landroid/view/View;

.field private final e:Ljava/util/List;


# direct methods
.method public constructor <init>(Landroid/content/Context;)V
    .locals 1

    const/4 v0, 0x0

    .line 17
    invoke-direct {p0, p1, v0}, Lcom/google/android/libraries/inputmethod/widgets/BubbleHintView;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;)V

    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Landroid/util/AttributeSet;)V
    .locals 1

    const/4 v0, 0x0

    .line 15
    invoke-direct {p0, p1, p2, v0}, Lcom/google/android/libraries/inputmethod/widgets/BubbleHintView;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;I)V

    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Landroid/util/AttributeSet;I)V
    .locals 1

    const/4 v0, 0x0

    .line 16
    invoke-direct {p0, p1, p2, p3, v0}, Lcom/google/android/libraries/inputmethod/widgets/BubbleHintView;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;II)V

    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Landroid/util/AttributeSet;II)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2, p3, p4}, Lcom/google/android/libraries/inputmethod/widgets/RectangleWithRoundedArrowDrawableFrameLayout;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;II)V

    .line 2
    .line 3
    .line 4
    new-instance p1, Ljava/util/ArrayList;

    .line 5
    .line 6
    invoke-direct {p1}, Ljava/util/ArrayList;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object p1, p0, Lcom/google/android/libraries/inputmethod/widgets/BubbleHintView;->e:Ljava/util/List;

    .line 10
    .line 11
    const/4 p1, 0x3

    .line 12
    iput p1, p0, Lcom/google/android/libraries/inputmethod/widgets/BubbleHintView;->b:I

    .line 13
    .line 14
    return-void
.end method

.method private final f(Z)V
    .locals 2

    .line 1
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/widgets/BubbleHintView;->getBackground()Landroid/graphics/drawable/Drawable;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    instance-of v1, v0, Ltpt;

    .line 6
    .line 7
    if-eqz v1, :cond_1

    .line 8
    .line 9
    check-cast v0, Ltpt;

    .line 10
    .line 11
    const/4 v1, 0x1

    .line 12
    if-ne v1, p1, :cond_0

    .line 13
    .line 14
    const/4 v1, 0x2

    .line 15
    :cond_0
    invoke-static {v0, v1}, Ltpt;->i(Ltpt;I)Ltpt;

    .line 16
    .line 17
    .line 18
    move-result-object p1

    .line 19
    if-eq p1, v0, :cond_1

    .line 20
    .line 21
    invoke-virtual {p0, p1}, Lcom/google/android/libraries/inputmethod/widgets/BubbleHintView;->setBackground(Landroid/graphics/drawable/Drawable;)V

    .line 22
    .line 23
    .line 24
    :cond_1
    return-void
.end method

.method private final g(Landroid/view/View;Landroid/graphics/Rect;ZI)Z
    .locals 5

    .line 1
    invoke-virtual {p2}, Landroid/graphics/Rect;->isEmpty()Z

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
    invoke-virtual {p0, v1, v1}, Lcom/google/android/libraries/inputmethod/widgets/BubbleHintView;->measure(II)V

    .line 9
    .line 10
    .line 11
    goto :goto_0

    .line 12
    :cond_0
    invoke-virtual {p2}, Landroid/graphics/Rect;->width()I

    .line 13
    .line 14
    .line 15
    move-result v0

    .line 16
    const/high16 v2, -0x80000000

    .line 17
    .line 18
    invoke-static {v0, v2}, Landroid/view/View$MeasureSpec;->makeMeasureSpec(II)I

    .line 19
    .line 20
    .line 21
    move-result v0

    .line 22
    invoke-virtual {p2}, Landroid/graphics/Rect;->height()I

    .line 23
    .line 24
    .line 25
    move-result v3

    .line 26
    invoke-static {v3, v2}, Landroid/view/View$MeasureSpec;->makeMeasureSpec(II)I

    .line 27
    .line 28
    .line 29
    move-result v2

    .line 30
    invoke-virtual {p0, v0, v2}, Lcom/google/android/libraries/inputmethod/widgets/BubbleHintView;->measure(II)V

    .line 31
    .line 32
    .line 33
    :goto_0
    new-instance v0, Landroid/graphics/Rect;

    .line 34
    .line 35
    invoke-direct {v0}, Landroid/graphics/Rect;-><init>()V

    .line 36
    .line 37
    .line 38
    const/4 v2, 0x0

    .line 39
    invoke-static {p1, v2, v0}, Ltrw;->G(Landroid/view/View;Landroid/view/View;Landroid/graphics/Rect;)V

    .line 40
    .line 41
    .line 42
    iget-object p1, p0, Lcom/google/android/libraries/inputmethod/widgets/BubbleHintView;->e:Ljava/util/List;

    .line 43
    .line 44
    invoke-interface {p1}, Ljava/util/List;->clear()V

    .line 45
    .line 46
    .line 47
    iget v2, v0, Landroid/graphics/Rect;->right:I

    .line 48
    .line 49
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/widgets/BubbleHintView;->getMeasuredWidth()I

    .line 50
    .line 51
    .line 52
    move-result v3

    .line 53
    sub-int/2addr v2, v3

    .line 54
    iget v3, p2, Landroid/graphics/Rect;->left:I

    .line 55
    .line 56
    if-le v2, v3, :cond_1

    .line 57
    .line 58
    const/4 v2, 0x4

    .line 59
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 60
    .line 61
    .line 62
    move-result-object v2

    .line 63
    invoke-interface {p1, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 64
    .line 65
    .line 66
    :cond_1
    iget v2, v0, Landroid/graphics/Rect;->left:I

    .line 67
    .line 68
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/widgets/BubbleHintView;->getMeasuredWidth()I

    .line 69
    .line 70
    .line 71
    move-result v3

    .line 72
    add-int/2addr v2, v3

    .line 73
    iget v3, p2, Landroid/graphics/Rect;->right:I

    .line 74
    .line 75
    const/4 v4, 0x2

    .line 76
    if-ge v2, v3, :cond_2

    .line 77
    .line 78
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 79
    .line 80
    .line 81
    move-result-object v2

    .line 82
    invoke-interface {p1, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 83
    .line 84
    .line 85
    :cond_2
    invoke-virtual {v0}, Landroid/graphics/Rect;->centerX()I

    .line 86
    .line 87
    .line 88
    move-result v2

    .line 89
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/widgets/BubbleHintView;->getMeasuredWidth()I

    .line 90
    .line 91
    .line 92
    move-result v3

    .line 93
    div-int/2addr v3, v4

    .line 94
    sub-int/2addr v2, v3

    .line 95
    iget v3, p2, Landroid/graphics/Rect;->left:I

    .line 96
    .line 97
    if-le v2, v3, :cond_3

    .line 98
    .line 99
    invoke-virtual {v0}, Landroid/graphics/Rect;->centerX()I

    .line 100
    .line 101
    .line 102
    move-result v2

    .line 103
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/widgets/BubbleHintView;->getMeasuredWidth()I

    .line 104
    .line 105
    .line 106
    move-result v3

    .line 107
    div-int/2addr v3, v4

    .line 108
    add-int/2addr v2, v3

    .line 109
    iget v3, p2, Landroid/graphics/Rect;->right:I

    .line 110
    .line 111
    if-ge v2, v3, :cond_3

    .line 112
    .line 113
    const/4 v2, 0x3

    .line 114
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 115
    .line 116
    .line 117
    move-result-object v2

    .line 118
    invoke-interface {p1, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 119
    .line 120
    .line 121
    :cond_3
    invoke-virtual {p2}, Landroid/graphics/Rect;->isEmpty()Z

    .line 122
    .line 123
    .line 124
    move-result p1

    .line 125
    if-nez p1, :cond_6

    .line 126
    .line 127
    const/4 p1, 0x1

    .line 128
    if-eqz p3, :cond_4

    .line 129
    .line 130
    iget p3, v0, Landroid/graphics/Rect;->bottom:I

    .line 131
    .line 132
    add-int/2addr p3, p4

    .line 133
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/widgets/BubbleHintView;->getMeasuredHeight()I

    .line 134
    .line 135
    .line 136
    move-result p0

    .line 137
    add-int/2addr p3, p0

    .line 138
    iget p0, p2, Landroid/graphics/Rect;->bottom:I

    .line 139
    .line 140
    if-gt p3, p0, :cond_5

    .line 141
    .line 142
    goto :goto_1

    .line 143
    :cond_4
    iget p3, v0, Landroid/graphics/Rect;->top:I

    .line 144
    .line 145
    sub-int/2addr p3, p4

    .line 146
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/widgets/BubbleHintView;->getMeasuredHeight()I

    .line 147
    .line 148
    .line 149
    move-result p0

    .line 150
    sub-int/2addr p3, p0

    .line 151
    iget p0, p2, Landroid/graphics/Rect;->top:I

    .line 152
    .line 153
    if-ge p3, p0, :cond_5

    .line 154
    .line 155
    :goto_1
    move p3, p1

    .line 156
    goto :goto_2

    .line 157
    :cond_5
    move p3, v1

    .line 158
    :cond_6
    :goto_2
    return p3
.end method


# virtual methods
.method public final a()I
    .locals 3

    .line 1
    const/4 v0, 0x3

    .line 2
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 3
    .line 4
    .line 5
    move-result-object v1

    .line 6
    invoke-virtual {p0, v1}, Lcom/google/android/libraries/inputmethod/widgets/BubbleHintView;->d(Ljava/lang/Integer;)Z

    .line 7
    .line 8
    .line 9
    move-result v1

    .line 10
    if-nez v1, :cond_1

    .line 11
    .line 12
    const/4 v1, 0x4

    .line 13
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 14
    .line 15
    .line 16
    move-result-object v2

    .line 17
    invoke-virtual {p0, v2}, Lcom/google/android/libraries/inputmethod/widgets/BubbleHintView;->d(Ljava/lang/Integer;)Z

    .line 18
    .line 19
    .line 20
    move-result v2

    .line 21
    if-nez v2, :cond_0

    .line 22
    .line 23
    const/4 v1, 0x2

    .line 24
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 25
    .line 26
    .line 27
    move-result-object v2

    .line 28
    invoke-virtual {p0, v2}, Lcom/google/android/libraries/inputmethod/widgets/BubbleHintView;->d(Ljava/lang/Integer;)Z

    .line 29
    .line 30
    .line 31
    move-result p0

    .line 32
    if-eqz p0, :cond_1

    .line 33
    .line 34
    :cond_0
    move v0, v1

    .line 35
    :cond_1
    return v0
.end method

.method public final b(Landroid/view/View;Landroid/graphics/Rect;)V
    .locals 2

    .line 1
    iput-object p1, p0, Lcom/google/android/libraries/inputmethod/widgets/BubbleHintView;->d:Landroid/view/View;

    .line 2
    .line 3
    iget-boolean v0, p0, Lcom/google/android/libraries/inputmethod/widgets/BubbleHintView;->a:Z

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    invoke-direct {p0, p1, p2, v1, v1}, Lcom/google/android/libraries/inputmethod/widgets/BubbleHintView;->g(Landroid/view/View;Landroid/graphics/Rect;ZI)Z

    .line 7
    .line 8
    .line 9
    move-result p1

    .line 10
    iput-boolean p1, p0, Lcom/google/android/libraries/inputmethod/widgets/BubbleHintView;->a:Z

    .line 11
    .line 12
    if-eq p1, v0, :cond_0

    .line 13
    .line 14
    invoke-direct {p0, p1}, Lcom/google/android/libraries/inputmethod/widgets/BubbleHintView;->f(Z)V

    .line 15
    .line 16
    .line 17
    :cond_0
    return-void
.end method

.method public final c()V
    .locals 4

    .line 1
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/widgets/RectangleWithRoundedArrowDrawableFrameLayout;->j()Ltpt;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/widgets/BubbleHintView;->d:Landroid/view/View;

    .line 6
    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    invoke-virtual {v1}, Landroid/view/View;->getWidth()I

    .line 12
    .line 13
    .line 14
    move-result v1

    .line 15
    div-int/lit8 v1, v1, 0x2

    .line 16
    .line 17
    const/4 v2, 0x0

    .line 18
    filled-new-array {v1, v2}, [I

    .line 19
    .line 20
    .line 21
    move-result-object v1

    .line 22
    iget-object v3, p0, Lcom/google/android/libraries/inputmethod/widgets/BubbleHintView;->d:Landroid/view/View;

    .line 23
    .line 24
    invoke-static {v1, v3}, Ltrw;->F([ILandroid/view/View;)V

    .line 25
    .line 26
    .line 27
    filled-new-array {v2, v2}, [I

    .line 28
    .line 29
    .line 30
    move-result-object v3

    .line 31
    invoke-static {v3, p0}, Ltrw;->F([ILandroid/view/View;)V

    .line 32
    .line 33
    .line 34
    aget v1, v1, v2

    .line 35
    .line 36
    aget v2, v3, v2

    .line 37
    .line 38
    sub-int/2addr v1, v2

    .line 39
    invoke-static {p0}, Ltrw;->a(Landroid/view/View;)F

    .line 40
    .line 41
    .line 42
    move-result v2

    .line 43
    int-to-float v1, v1

    .line 44
    div-float/2addr v1, v2

    .line 45
    iget-object v2, v0, Ltpt;->a:Ltps;

    .line 46
    .line 47
    iget v2, v2, Ltps;->a:I

    .line 48
    .line 49
    div-int/lit8 v2, v2, 0x2

    .line 50
    .line 51
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/widgets/BubbleHintView;->getWidth()I

    .line 52
    .line 53
    .line 54
    move-result p0

    .line 55
    sub-int/2addr p0, v2

    .line 56
    float-to-int v1, v1

    .line 57
    invoke-static {v1, v2, p0}, Lslw;->e(III)I

    .line 58
    .line 59
    .line 60
    move-result p0

    .line 61
    int-to-float p0, p0

    .line 62
    invoke-virtual {v0, p0}, Ltpt;->e(F)V

    .line 63
    .line 64
    .line 65
    :cond_0
    return-void
.end method

.method public final d(Ljava/lang/Integer;)Z
    .locals 0

    .line 1
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/widgets/BubbleHintView;->e:Ljava/util/List;

    .line 2
    .line 3
    invoke-interface {p0, p1}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method public final e(Landroid/view/View;Landroid/graphics/Rect;ZI)V
    .locals 17

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p2

    .line 4
    .line 5
    move-object/from16 v2, p1

    .line 6
    .line 7
    iput-object v2, v0, Lcom/google/android/libraries/inputmethod/widgets/BubbleHintView;->d:Landroid/view/View;

    .line 8
    .line 9
    invoke-direct/range {p0 .. p4}, Lcom/google/android/libraries/inputmethod/widgets/BubbleHintView;->g(Landroid/view/View;Landroid/graphics/Rect;ZI)Z

    .line 10
    .line 11
    .line 12
    move-result v2

    .line 13
    iput-boolean v2, v0, Lcom/google/android/libraries/inputmethod/widgets/BubbleHintView;->a:Z

    .line 14
    .line 15
    invoke-direct {v0, v2}, Lcom/google/android/libraries/inputmethod/widgets/BubbleHintView;->f(Z)V

    .line 16
    .line 17
    .line 18
    const/4 v2, 0x3

    .line 19
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 20
    .line 21
    .line 22
    move-result-object v3

    .line 23
    invoke-virtual {v0, v3}, Lcom/google/android/libraries/inputmethod/widgets/BubbleHintView;->d(Ljava/lang/Integer;)Z

    .line 24
    .line 25
    .line 26
    move-result v3

    .line 27
    if-eqz v3, :cond_0

    .line 28
    .line 29
    move v3, v2

    .line 30
    goto :goto_0

    .line 31
    :cond_0
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/widgets/BubbleHintView;->a()I

    .line 32
    .line 33
    .line 34
    move-result v3

    .line 35
    :goto_0
    iput v3, v0, Lcom/google/android/libraries/inputmethod/widgets/BubbleHintView;->b:I

    .line 36
    .line 37
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/widgets/RectangleWithRoundedArrowDrawableFrameLayout;->j()Ltpt;

    .line 38
    .line 39
    .line 40
    move-result-object v4

    .line 41
    iget-object v5, v0, Lcom/google/android/libraries/inputmethod/widgets/BubbleHintView;->d:Landroid/view/View;

    .line 42
    .line 43
    if-eqz v5, :cond_e

    .line 44
    .line 45
    if-eqz v4, :cond_e

    .line 46
    .line 47
    invoke-virtual {v1}, Landroid/graphics/Rect;->isEmpty()Z

    .line 48
    .line 49
    .line 50
    move-result v7

    .line 51
    if-nez v7, :cond_e

    .line 52
    .line 53
    if-ne v3, v2, :cond_1

    .line 54
    .line 55
    const/4 v6, 0x0

    .line 56
    goto/16 :goto_5

    .line 57
    .line 58
    :cond_1
    new-instance v7, Landroid/graphics/Rect;

    .line 59
    .line 60
    invoke-direct {v7}, Landroid/graphics/Rect;-><init>()V

    .line 61
    .line 62
    .line 63
    const/4 v8, 0x0

    .line 64
    invoke-static {v5, v8, v7}, Ltrw;->G(Landroid/view/View;Landroid/view/View;Landroid/graphics/Rect;)V

    .line 65
    .line 66
    .line 67
    invoke-virtual {v7}, Landroid/graphics/Rect;->width()I

    .line 68
    .line 69
    .line 70
    move-result v5

    .line 71
    int-to-double v9, v5

    .line 72
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/widgets/BubbleHintView;->getMeasuredWidth()I

    .line 73
    .line 74
    .line 75
    move-result v5

    .line 76
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/widgets/BubbleHintView;->getMeasuredHeight()I

    .line 77
    .line 78
    .line 79
    move-result v11

    .line 80
    int-to-float v5, v5

    .line 81
    int-to-float v11, v11

    .line 82
    iget-object v12, v4, Ltpt;->a:Ltps;

    .line 83
    .line 84
    iget v13, v12, Ltps;->j:I

    .line 85
    .line 86
    add-int/lit8 v14, v13, -0x1

    .line 87
    .line 88
    if-eqz v13, :cond_d

    .line 89
    .line 90
    const/4 v13, 0x2

    .line 91
    const/4 v15, 0x1

    .line 92
    if-eqz v14, :cond_3

    .line 93
    .line 94
    if-eq v14, v15, :cond_3

    .line 95
    .line 96
    if-eq v14, v13, :cond_2

    .line 97
    .line 98
    if-ne v14, v2, :cond_4

    .line 99
    .line 100
    :cond_2
    invoke-virtual {v4}, Ltpt;->b()I

    .line 101
    .line 102
    .line 103
    move-result v4

    .line 104
    int-to-float v4, v4

    .line 105
    sub-float/2addr v5, v4

    .line 106
    goto :goto_1

    .line 107
    :cond_3
    invoke-virtual {v4}, Ltpt;->b()I

    .line 108
    .line 109
    .line 110
    move-result v4

    .line 111
    int-to-float v4, v4

    .line 112
    sub-float/2addr v11, v4

    .line 113
    :cond_4
    :goto_1
    const/4 v4, 0x0

    .line 114
    cmpg-float v16, v5, v4

    .line 115
    .line 116
    if-lez v16, :cond_8

    .line 117
    .line 118
    cmpg-float v16, v11, v4

    .line 119
    .line 120
    if-lez v16, :cond_8

    .line 121
    .line 122
    iget v4, v12, Ltps;->e:I

    .line 123
    .line 124
    iget v6, v12, Ltps;->d:I

    .line 125
    .line 126
    add-int v8, v6, v4

    .line 127
    .line 128
    int-to-float v8, v8

    .line 129
    div-float/2addr v11, v8

    .line 130
    const/high16 v8, 0x3f800000    # 1.0f

    .line 131
    .line 132
    invoke-static {v8, v11}, Ljava/lang/Math;->min(FF)F

    .line 133
    .line 134
    .line 135
    move-result v8

    .line 136
    invoke-static {v6, v4}, Ljava/lang/Math;->max(II)I

    .line 137
    .line 138
    .line 139
    move-result v11

    .line 140
    shl-int/lit8 v2, v11, 0x1

    .line 141
    .line 142
    int-to-float v2, v2

    .line 143
    div-float/2addr v5, v2

    .line 144
    invoke-static {v8, v5}, Ljava/lang/Math;->min(FF)F

    .line 145
    .line 146
    .line 147
    move-result v2

    .line 148
    if-eqz v14, :cond_7

    .line 149
    .line 150
    if-eq v14, v15, :cond_6

    .line 151
    .line 152
    if-eq v14, v13, :cond_5

    .line 153
    .line 154
    const/4 v4, 0x3

    .line 155
    if-eq v14, v4, :cond_5

    .line 156
    .line 157
    new-instance v0, Ljava/lang/RuntimeException;

    .line 158
    .line 159
    const/4 v1, 0x0

    .line 160
    invoke-direct {v0, v1, v1}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 161
    .line 162
    .line 163
    throw v0

    .line 164
    :cond_5
    move v4, v11

    .line 165
    goto :goto_2

    .line 166
    :cond_6
    move v4, v6

    .line 167
    :cond_7
    :goto_2
    int-to-float v4, v4

    .line 168
    mul-float/2addr v4, v2

    .line 169
    :cond_8
    const-wide/high16 v5, 0x4000000000000000L    # 2.0

    .line 170
    .line 171
    div-double/2addr v9, v5

    .line 172
    iget v2, v12, Ltps;->a:I

    .line 173
    .line 174
    int-to-double v11, v2

    .line 175
    div-double/2addr v11, v5

    .line 176
    float-to-double v4, v4

    .line 177
    add-double/2addr v4, v11

    .line 178
    sub-double/2addr v4, v9

    .line 179
    const-wide/16 v8, 0x0

    .line 180
    .line 181
    invoke-static {v4, v5, v8, v9}, Ljava/lang/Math;->max(DD)D

    .line 182
    .line 183
    .line 184
    move-result-wide v4

    .line 185
    invoke-static {v4, v5}, Ljava/lang/Math;->ceil(D)D

    .line 186
    .line 187
    .line 188
    move-result-wide v4

    .line 189
    double-to-int v2, v4

    .line 190
    const/4 v4, 0x4

    .line 191
    if-eq v3, v13, :cond_a

    .line 192
    .line 193
    if-eq v3, v4, :cond_9

    .line 194
    .line 195
    const/4 v1, 0x0

    .line 196
    goto :goto_3

    .line 197
    :cond_9
    iget v1, v1, Landroid/graphics/Rect;->right:I

    .line 198
    .line 199
    iget v5, v7, Landroid/graphics/Rect;->right:I

    .line 200
    .line 201
    sub-int/2addr v1, v5

    .line 202
    goto :goto_3

    .line 203
    :cond_a
    iget v5, v7, Landroid/graphics/Rect;->left:I

    .line 204
    .line 205
    iget v1, v1, Landroid/graphics/Rect;->left:I

    .line 206
    .line 207
    sub-int v1, v5, v1

    .line 208
    .line 209
    :goto_3
    const/4 v5, 0x0

    .line 210
    invoke-static {v1, v5}, Ljava/lang/Math;->max(II)I

    .line 211
    .line 212
    .line 213
    move-result v1

    .line 214
    if-eq v3, v13, :cond_c

    .line 215
    .line 216
    if-eq v3, v4, :cond_b

    .line 217
    .line 218
    move v6, v5

    .line 219
    goto :goto_4

    .line 220
    :cond_b
    move v6, v15

    .line 221
    goto :goto_4

    .line 222
    :cond_c
    const/4 v6, -0x1

    .line 223
    :goto_4
    invoke-static {v2, v1}, Ljava/lang/Math;->min(II)I

    .line 224
    .line 225
    .line 226
    move-result v1

    .line 227
    mul-int/2addr v6, v1

    .line 228
    goto :goto_5

    .line 229
    :cond_d
    move-object v1, v8

    .line 230
    throw v1

    .line 231
    :cond_e
    const/4 v5, 0x0

    .line 232
    move v6, v5

    .line 233
    :goto_5
    iput v6, v0, Lcom/google/android/libraries/inputmethod/widgets/BubbleHintView;->c:I

    .line 234
    .line 235
    return-void
.end method

.method protected final onLayout(ZIIII)V
    .locals 0

    .line 1
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/widgets/BubbleHintView;->c()V

    .line 2
    .line 3
    .line 4
    invoke-super/range {p0 .. p5}, Lcom/google/android/libraries/inputmethod/widgets/RectangleWithRoundedArrowDrawableFrameLayout;->onLayout(ZIIII)V

    .line 5
    .line 6
    .line 7
    return-void
.end method
