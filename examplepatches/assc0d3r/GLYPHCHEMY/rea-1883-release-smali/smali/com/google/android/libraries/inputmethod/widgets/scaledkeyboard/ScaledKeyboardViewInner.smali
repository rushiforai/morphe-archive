.class public final Lcom/google/android/libraries/inputmethod/widgets/scaledkeyboard/ScaledKeyboardViewInner;
.super Landroidx/constraintlayout/widget/ConstraintLayout;
.source "PG"

# interfaces
.implements Ltpg;


# static fields
.field private static final a:Lxaf;


# instance fields
.field private final b:F

.field private final c:F

.field private final d:F

.field private final e:Z

.field private final f:Z

.field private final g:F

.field private final h:F

.field private final i:I

.field private final j:I

.field private k:I


# direct methods
.method static constructor <clinit>()V
    .locals 5

    .line 1
    const v0, 0x7f0b04f8

    .line 2
    .line 3
    .line 4
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    const v1, 0x7f0b04f9

    .line 9
    .line 10
    .line 11
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 12
    .line 13
    .line 14
    move-result-object v1

    .line 15
    const v2, 0x7f0b04ff

    .line 16
    .line 17
    .line 18
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 19
    .line 20
    .line 21
    move-result-object v2

    .line 22
    const v3, 0x7f0b0500

    .line 23
    .line 24
    .line 25
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 26
    .line 27
    .line 28
    move-result-object v3

    .line 29
    const v4, 0x7f0b05b5

    .line 30
    .line 31
    .line 32
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 33
    .line 34
    .line 35
    move-result-object v4

    .line 36
    invoke-static {v0, v1, v2, v3, v4}, Lxaf;->t(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lxaf;

    .line 37
    .line 38
    .line 39
    move-result-object v0

    .line 40
    sput-object v0, Lcom/google/android/libraries/inputmethod/widgets/scaledkeyboard/ScaledKeyboardViewInner;->a:Lxaf;

    .line 41
    .line 42
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Landroid/util/AttributeSet;)V
    .locals 1

    const/4 v0, 0x0

    .line 82
    invoke-direct {p0, p1, p2, v0}, Lcom/google/android/libraries/inputmethod/widgets/scaledkeyboard/ScaledKeyboardViewInner;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;I)V

    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Landroid/util/AttributeSet;I)V
    .locals 1

    .line 1
    invoke-direct {p0, p1, p2, p3}, Landroidx/constraintlayout/widget/ConstraintLayout;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;I)V

    .line 2
    .line 3
    .line 4
    const/4 p3, -0x1

    .line 5
    iput p3, p0, Lcom/google/android/libraries/inputmethod/widgets/scaledkeyboard/ScaledKeyboardViewInner;->k:I

    .line 6
    .line 7
    sget-object p3, Ltqw;->a:[I

    .line 8
    .line 9
    invoke-virtual {p1, p2, p3}, Landroid/content/Context;->obtainStyledAttributes(Landroid/util/AttributeSet;[I)Landroid/content/res/TypedArray;

    .line 10
    .line 11
    .line 12
    move-result-object p1

    .line 13
    const/4 p2, 0x6

    .line 14
    const/4 p3, 0x0

    .line 15
    invoke-virtual {p1, p2, p3}, Landroid/content/res/TypedArray;->getFloat(IF)F

    .line 16
    .line 17
    .line 18
    move-result p2

    .line 19
    iput p2, p0, Lcom/google/android/libraries/inputmethod/widgets/scaledkeyboard/ScaledKeyboardViewInner;->b:F

    .line 20
    .line 21
    const/4 p2, 0x5

    .line 22
    invoke-virtual {p1, p2, p3}, Landroid/content/res/TypedArray;->getDimension(IF)F

    .line 23
    .line 24
    .line 25
    move-result p2

    .line 26
    iput p2, p0, Lcom/google/android/libraries/inputmethod/widgets/scaledkeyboard/ScaledKeyboardViewInner;->c:F

    .line 27
    .line 28
    const/4 p2, 0x0

    .line 29
    invoke-virtual {p1, p2, p3}, Landroid/content/res/TypedArray;->getDimension(IF)F

    .line 30
    .line 31
    .line 32
    move-result v0

    .line 33
    iput v0, p0, Lcom/google/android/libraries/inputmethod/widgets/scaledkeyboard/ScaledKeyboardViewInner;->d:F

    .line 34
    .line 35
    const/4 v0, 0x2

    .line 36
    invoke-virtual {p1, v0, p2}, Landroid/content/res/TypedArray;->getBoolean(IZ)Z

    .line 37
    .line 38
    .line 39
    move-result v0

    .line 40
    iput-boolean v0, p0, Lcom/google/android/libraries/inputmethod/widgets/scaledkeyboard/ScaledKeyboardViewInner;->e:Z

    .line 41
    .line 42
    const/4 v0, 0x1

    .line 43
    invoke-virtual {p1, v0, p2}, Landroid/content/res/TypedArray;->getBoolean(IZ)Z

    .line 44
    .line 45
    .line 46
    move-result v0

    .line 47
    iput-boolean v0, p0, Lcom/google/android/libraries/inputmethod/widgets/scaledkeyboard/ScaledKeyboardViewInner;->f:Z

    .line 48
    .line 49
    const/4 v0, 0x4

    .line 50
    invoke-virtual {p1, v0, p3}, Landroid/content/res/TypedArray;->getDimension(IF)F

    .line 51
    .line 52
    .line 53
    move-result v0

    .line 54
    iput v0, p0, Lcom/google/android/libraries/inputmethod/widgets/scaledkeyboard/ScaledKeyboardViewInner;->g:F

    .line 55
    .line 56
    const/4 v0, 0x3

    .line 57
    invoke-virtual {p1, v0, p3}, Landroid/content/res/TypedArray;->getDimension(IF)F

    .line 58
    .line 59
    .line 60
    move-result p3

    .line 61
    iput p3, p0, Lcom/google/android/libraries/inputmethod/widgets/scaledkeyboard/ScaledKeyboardViewInner;->h:F

    .line 62
    .line 63
    const/16 p3, 0x8

    .line 64
    .line 65
    invoke-virtual {p1, p3, p2}, Landroid/content/res/TypedArray;->getDimensionPixelSize(II)I

    .line 66
    .line 67
    .line 68
    move-result p3

    .line 69
    iput p3, p0, Lcom/google/android/libraries/inputmethod/widgets/scaledkeyboard/ScaledKeyboardViewInner;->i:I

    .line 70
    .line 71
    const/4 p3, 0x7

    .line 72
    invoke-virtual {p1, p3, p2}, Landroid/content/res/TypedArray;->getDimensionPixelSize(II)I

    .line 73
    .line 74
    .line 75
    move-result p2

    .line 76
    iput p2, p0, Lcom/google/android/libraries/inputmethod/widgets/scaledkeyboard/ScaledKeyboardViewInner;->j:I

    .line 77
    .line 78
    invoke-virtual {p1}, Landroid/content/res/TypedArray;->recycle()V

    .line 79
    .line 80
    .line 81
    return-void
.end method

.method private final b(Lbjd;F)V
    .locals 4

    .line 1
    const/4 v0, 0x0

    .line 2
    :goto_0
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/widgets/scaledkeyboard/ScaledKeyboardViewInner;->getChildCount()I

    .line 3
    .line 4
    .line 5
    move-result v1

    .line 6
    if-ge v0, v1, :cond_1

    .line 7
    .line 8
    invoke-virtual {p0, v0}, Lcom/google/android/libraries/inputmethod/widgets/scaledkeyboard/ScaledKeyboardViewInner;->getChildAt(I)Landroid/view/View;

    .line 9
    .line 10
    .line 11
    move-result-object v1

    .line 12
    invoke-virtual {v1}, Landroid/view/View;->getId()I

    .line 13
    .line 14
    .line 15
    move-result v1

    .line 16
    sget-object v2, Lcom/google/android/libraries/inputmethod/widgets/scaledkeyboard/ScaledKeyboardViewInner;->a:Lxaf;

    .line 17
    .line 18
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 19
    .line 20
    .line 21
    move-result-object v3

    .line 22
    invoke-virtual {v2, v3}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 23
    .line 24
    .line 25
    move-result v2

    .line 26
    if-eqz v2, :cond_0

    .line 27
    .line 28
    float-to-int v2, p2

    .line 29
    invoke-virtual {p1, v1, v2}, Lbjd;->k(II)V

    .line 30
    .line 31
    .line 32
    :cond_0
    add-int/lit8 v0, v0, 0x1

    .line 33
    .line 34
    goto :goto_0

    .line 35
    :cond_1
    return-void
.end method

.method private final c(Lbjd;F)V
    .locals 5

    .line 1
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/widgets/scaledkeyboard/ScaledKeyboardViewInner;->getContext()Landroid/content/Context;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    sget v1, Lslw;->a:I

    .line 6
    .line 7
    invoke-virtual {v0}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 8
    .line 9
    .line 10
    move-result-object v1

    .line 11
    invoke-virtual {v0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    invoke-virtual {v0}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    const v2, 0x7f04009e

    .line 20
    .line 21
    .line 22
    const/4 v3, 0x0

    .line 23
    invoke-static {v1, v0, v2, v3}, Lslw;->h(Landroid/content/res/Resources$Theme;Landroid/util/DisplayMetrics;II)I

    .line 24
    .line 25
    .line 26
    move-result v0

    .line 27
    int-to-float v0, v0

    .line 28
    sub-float/2addr p2, v0

    .line 29
    iget-boolean v0, p0, Lcom/google/android/libraries/inputmethod/widgets/scaledkeyboard/ScaledKeyboardViewInner;->e:Z

    .line 30
    .line 31
    const/high16 v1, 0x40000000    # 2.0f

    .line 32
    .line 33
    div-float/2addr p2, v1

    .line 34
    const/high16 v1, -0x40800000    # -1.0f

    .line 35
    .line 36
    const/4 v2, -0x1

    .line 37
    if-eqz v0, :cond_0

    .line 38
    .line 39
    iget v0, p0, Lcom/google/android/libraries/inputmethod/widgets/scaledkeyboard/ScaledKeyboardViewInner;->g:F

    .line 40
    .line 41
    sub-float v0, p2, v0

    .line 42
    .line 43
    iget v3, p0, Lcom/google/android/libraries/inputmethod/widgets/scaledkeyboard/ScaledKeyboardViewInner;->i:I

    .line 44
    .line 45
    float-to-int v0, v0

    .line 46
    invoke-static {v0, v3}, Ljava/lang/Math;->max(II)I

    .line 47
    .line 48
    .line 49
    move-result v0

    .line 50
    const v3, 0x7f0b03a6

    .line 51
    .line 52
    .line 53
    invoke-virtual {p1, v3}, Lbjd;->d(I)Lbiy;

    .line 54
    .line 55
    .line 56
    move-result-object v4

    .line 57
    iget-object v4, v4, Lbiy;->e:Lbiz;

    .line 58
    .line 59
    iput v0, v4, Lbiz;->f:I

    .line 60
    .line 61
    invoke-virtual {p1, v3}, Lbjd;->d(I)Lbiy;

    .line 62
    .line 63
    .line 64
    move-result-object v0

    .line 65
    iget-object v0, v0, Lbiy;->e:Lbiz;

    .line 66
    .line 67
    iput v2, v0, Lbiz;->g:I

    .line 68
    .line 69
    invoke-virtual {p1, v3}, Lbjd;->d(I)Lbiy;

    .line 70
    .line 71
    .line 72
    move-result-object v0

    .line 73
    iget-object v0, v0, Lbiy;->e:Lbiz;

    .line 74
    .line 75
    iput v1, v0, Lbiz;->h:F

    .line 76
    .line 77
    :cond_0
    iget-boolean v0, p0, Lcom/google/android/libraries/inputmethod/widgets/scaledkeyboard/ScaledKeyboardViewInner;->f:Z

    .line 78
    .line 79
    if-eqz v0, :cond_1

    .line 80
    .line 81
    iget v0, p0, Lcom/google/android/libraries/inputmethod/widgets/scaledkeyboard/ScaledKeyboardViewInner;->h:F

    .line 82
    .line 83
    sub-float/2addr p2, v0

    .line 84
    iget p0, p0, Lcom/google/android/libraries/inputmethod/widgets/scaledkeyboard/ScaledKeyboardViewInner;->j:I

    .line 85
    .line 86
    float-to-int p2, p2

    .line 87
    invoke-static {p2, p0}, Ljava/lang/Math;->max(II)I

    .line 88
    .line 89
    .line 90
    move-result p0

    .line 91
    const p2, 0x7f0b03a5

    .line 92
    .line 93
    .line 94
    invoke-virtual {p1, p2}, Lbjd;->d(I)Lbiy;

    .line 95
    .line 96
    .line 97
    move-result-object v0

    .line 98
    iget-object v0, v0, Lbiy;->e:Lbiz;

    .line 99
    .line 100
    iput p0, v0, Lbiz;->g:I

    .line 101
    .line 102
    invoke-virtual {p1, p2}, Lbjd;->d(I)Lbiy;

    .line 103
    .line 104
    .line 105
    move-result-object p0

    .line 106
    iget-object p0, p0, Lbiy;->e:Lbiz;

    .line 107
    .line 108
    iput v2, p0, Lbiz;->f:I

    .line 109
    .line 110
    invoke-virtual {p1, p2}, Lbjd;->d(I)Lbiy;

    .line 111
    .line 112
    .line 113
    move-result-object p0

    .line 114
    iget-object p0, p0, Lbiy;->e:Lbiz;

    .line 115
    .line 116
    iput v1, p0, Lbiz;->h:F

    .line 117
    .line 118
    :cond_1
    return-void
.end method

.method private final d()V
    .locals 6

    .line 1
    iget v0, p0, Lcom/google/android/libraries/inputmethod/widgets/scaledkeyboard/ScaledKeyboardViewInner;->b:F

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    cmpg-float v1, v0, v1

    .line 5
    .line 6
    if-lez v1, :cond_2

    .line 7
    .line 8
    new-instance v1, Lbjd;

    .line 9
    .line 10
    invoke-direct {v1}, Lbjd;-><init>()V

    .line 11
    .line 12
    .line 13
    invoke-virtual {v1, p0}, Lbjd;->h(Landroidx/constraintlayout/widget/ConstraintLayout;)V

    .line 14
    .line 15
    .line 16
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/widgets/scaledkeyboard/ScaledKeyboardViewInner;->getContext()Landroid/content/Context;

    .line 17
    .line 18
    .line 19
    move-result-object v2

    .line 20
    invoke-static {v2}, Lpvp;->a(Landroid/content/Context;)I

    .line 21
    .line 22
    .line 23
    move-result v2

    .line 24
    const/4 v3, 0x4

    .line 25
    if-ne v2, v3, :cond_1

    .line 26
    .line 27
    iget v2, p0, Lcom/google/android/libraries/inputmethod/widgets/scaledkeyboard/ScaledKeyboardViewInner;->k:I

    .line 28
    .line 29
    if-lez v2, :cond_0

    .line 30
    .line 31
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/widgets/scaledkeyboard/ScaledKeyboardViewInner;->getWidth()I

    .line 32
    .line 33
    .line 34
    move-result v2

    .line 35
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/widgets/scaledkeyboard/ScaledKeyboardViewInner;->getPaddingStart()I

    .line 36
    .line 37
    .line 38
    move-result v3

    .line 39
    sub-int/2addr v2, v3

    .line 40
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/widgets/scaledkeyboard/ScaledKeyboardViewInner;->getPaddingEnd()I

    .line 41
    .line 42
    .line 43
    move-result v3

    .line 44
    sub-int/2addr v2, v3

    .line 45
    iget v3, p0, Lcom/google/android/libraries/inputmethod/widgets/scaledkeyboard/ScaledKeyboardViewInner;->k:I

    .line 46
    .line 47
    sub-int/2addr v2, v3

    .line 48
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/widgets/scaledkeyboard/ScaledKeyboardViewInner;->getContext()Landroid/content/Context;

    .line 49
    .line 50
    .line 51
    move-result-object v3

    .line 52
    const v4, 0x7f0402c4

    .line 53
    .line 54
    .line 55
    const/4 v5, 0x0

    .line 56
    invoke-static {v3, v4, v5}, Lslw;->g(Landroid/content/Context;II)I

    .line 57
    .line 58
    .line 59
    move-result v3

    .line 60
    shl-int/lit8 v3, v3, 0x1

    .line 61
    .line 62
    add-int/2addr v2, v3

    .line 63
    goto :goto_0

    .line 64
    :cond_0
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/widgets/scaledkeyboard/ScaledKeyboardViewInner;->getContext()Landroid/content/Context;

    .line 65
    .line 66
    .line 67
    move-result-object v2

    .line 68
    invoke-static {v2}, Lpvr;->g(Landroid/content/Context;)I

    .line 69
    .line 70
    .line 71
    move-result v2

    .line 72
    :goto_0
    int-to-float v2, v2

    .line 73
    mul-float/2addr v2, v0

    .line 74
    invoke-direct {p0, v1, v2}, Lcom/google/android/libraries/inputmethod/widgets/scaledkeyboard/ScaledKeyboardViewInner;->b(Lbjd;F)V

    .line 75
    .line 76
    .line 77
    goto :goto_1

    .line 78
    :cond_1
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/widgets/scaledkeyboard/ScaledKeyboardViewInner;->getWidth()I

    .line 79
    .line 80
    .line 81
    move-result v2

    .line 82
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/widgets/scaledkeyboard/ScaledKeyboardViewInner;->getPaddingStart()I

    .line 83
    .line 84
    .line 85
    move-result v3

    .line 86
    sub-int/2addr v2, v3

    .line 87
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/widgets/scaledkeyboard/ScaledKeyboardViewInner;->getPaddingEnd()I

    .line 88
    .line 89
    .line 90
    move-result v3

    .line 91
    sub-int/2addr v2, v3

    .line 92
    iget v3, p0, Lcom/google/android/libraries/inputmethod/widgets/scaledkeyboard/ScaledKeyboardViewInner;->c:F

    .line 93
    .line 94
    int-to-float v2, v2

    .line 95
    add-float v4, v3, v3

    .line 96
    .line 97
    sub-float/2addr v2, v4

    .line 98
    mul-float/2addr v2, v0

    .line 99
    iget v0, p0, Lcom/google/android/libraries/inputmethod/widgets/scaledkeyboard/ScaledKeyboardViewInner;->d:F

    .line 100
    .line 101
    add-float/2addr v2, v3

    .line 102
    add-float/2addr v0, v2

    .line 103
    invoke-direct {p0, v1, v0}, Lcom/google/android/libraries/inputmethod/widgets/scaledkeyboard/ScaledKeyboardViewInner;->b(Lbjd;F)V

    .line 104
    .line 105
    .line 106
    :goto_1
    invoke-direct {p0, v1, v2}, Lcom/google/android/libraries/inputmethod/widgets/scaledkeyboard/ScaledKeyboardViewInner;->c(Lbjd;F)V

    .line 107
    .line 108
    .line 109
    invoke-virtual {v1, p0}, Lbjd;->g(Landroidx/constraintlayout/widget/ConstraintLayout;)V

    .line 110
    .line 111
    .line 112
    :cond_2
    return-void
.end method


# virtual methods
.method public final a(I)V
    .locals 1

    .line 1
    iget v0, p0, Lcom/google/android/libraries/inputmethod/widgets/scaledkeyboard/ScaledKeyboardViewInner;->k:I

    .line 2
    .line 3
    iput p1, p0, Lcom/google/android/libraries/inputmethod/widgets/scaledkeyboard/ScaledKeyboardViewInner;->k:I

    .line 4
    .line 5
    if-eq v0, p1, :cond_0

    .line 6
    .line 7
    invoke-direct {p0}, Lcom/google/android/libraries/inputmethod/widgets/scaledkeyboard/ScaledKeyboardViewInner;->d()V

    .line 8
    .line 9
    .line 10
    :cond_0
    return-void
.end method

.method protected final onLayout(ZIIII)V
    .locals 0

    .line 1
    invoke-super/range {p0 .. p5}, Landroidx/constraintlayout/widget/ConstraintLayout;->onLayout(ZIIII)V

    .line 2
    .line 3
    .line 4
    if-eqz p1, :cond_1

    .line 5
    .line 6
    iget p1, p0, Lcom/google/android/libraries/inputmethod/widgets/scaledkeyboard/ScaledKeyboardViewInner;->b:F

    .line 7
    .line 8
    const/4 p2, 0x0

    .line 9
    cmpl-float p1, p1, p2

    .line 10
    .line 11
    if-lez p1, :cond_0

    .line 12
    .line 13
    invoke-direct {p0}, Lcom/google/android/libraries/inputmethod/widgets/scaledkeyboard/ScaledKeyboardViewInner;->d()V

    .line 14
    .line 15
    .line 16
    goto :goto_0

    .line 17
    :cond_0
    new-instance p1, Lbjd;

    .line 18
    .line 19
    invoke-direct {p1}, Lbjd;-><init>()V

    .line 20
    .line 21
    .line 22
    invoke-virtual {p1, p0}, Lbjd;->h(Landroidx/constraintlayout/widget/ConstraintLayout;)V

    .line 23
    .line 24
    .line 25
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/widgets/scaledkeyboard/ScaledKeyboardViewInner;->getContext()Landroid/content/Context;

    .line 26
    .line 27
    .line 28
    move-result-object p2

    .line 29
    sget p3, Lslw;->a:I

    .line 30
    .line 31
    invoke-virtual {p2}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 32
    .line 33
    .line 34
    move-result-object p3

    .line 35
    invoke-virtual {p2}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 36
    .line 37
    .line 38
    move-result-object p2

    .line 39
    invoke-virtual {p2}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 40
    .line 41
    .line 42
    move-result-object p2

    .line 43
    const p4, 0x7f0402d9

    .line 44
    .line 45
    .line 46
    const/4 p5, 0x0

    .line 47
    invoke-static {p3, p2, p4, p5}, Lslw;->h(Landroid/content/res/Resources$Theme;Landroid/util/DisplayMetrics;II)I

    .line 48
    .line 49
    .line 50
    move-result p2

    .line 51
    int-to-float p2, p2

    .line 52
    invoke-direct {p0, p1, p2}, Lcom/google/android/libraries/inputmethod/widgets/scaledkeyboard/ScaledKeyboardViewInner;->c(Lbjd;F)V

    .line 53
    .line 54
    .line 55
    invoke-virtual {p1, p0}, Lbjd;->g(Landroidx/constraintlayout/widget/ConstraintLayout;)V

    .line 56
    .line 57
    .line 58
    :cond_1
    :goto_0
    return-void
.end method
