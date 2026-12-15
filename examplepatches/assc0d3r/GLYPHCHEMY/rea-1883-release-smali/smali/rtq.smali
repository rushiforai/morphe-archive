.class final Lrtq;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lruw;


# instance fields
.field private final a:Lruq;

.field private final b:Ljava/lang/Float;

.field private final c:Ljava/lang/Float;


# direct methods
.method public constructor <init>(Lruq;)V
    .locals 0

    .line 19
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lrtq;->a:Lruq;

    const/4 p1, 0x0

    iput-object p1, p0, Lrtq;->b:Ljava/lang/Float;

    iput-object p1, p0, Lrtq;->c:Ljava/lang/Float;

    return-void
.end method

.method public constructor <init>(Lruq;FF)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lrtq;->a:Lruq;

    .line 5
    .line 6
    invoke-static {p2}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 7
    .line 8
    .line 9
    move-result-object p1

    .line 10
    iput-object p1, p0, Lrtq;->b:Ljava/lang/Float;

    .line 11
    .line 12
    invoke-static {p3}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 13
    .line 14
    .line 15
    move-result-object p1

    .line 16
    iput-object p1, p0, Lrtq;->c:Ljava/lang/Float;

    .line 17
    .line 18
    return-void
.end method

.method private final f(Landroid/graphics/drawable/Drawable;)V
    .locals 3

    .line 1
    invoke-static {p1}, Lrun;->a(Landroid/graphics/drawable/Drawable;)Landroid/graphics/drawable/Drawable;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    if-eqz p1, :cond_4

    .line 6
    .line 7
    instance-of v0, p1, Landroid/graphics/drawable/GradientDrawable;

    .line 8
    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    check-cast p1, Landroid/graphics/drawable/GradientDrawable;

    .line 12
    .line 13
    invoke-virtual {p1}, Landroid/graphics/drawable/GradientDrawable;->mutate()Landroid/graphics/drawable/Drawable;

    .line 14
    .line 15
    .line 16
    iget-object p0, p0, Lrtq;->a:Lruq;

    .line 17
    .line 18
    invoke-virtual {p0, p1}, Lruq;->d(Landroid/graphics/drawable/GradientDrawable;)V

    .line 19
    .line 20
    .line 21
    goto :goto_0

    .line 22
    :cond_0
    instance-of v0, p1, Lrvi;

    .line 23
    .line 24
    const/4 v1, 0x1

    .line 25
    if-eqz v0, :cond_2

    .line 26
    .line 27
    check-cast p1, Lrvi;

    .line 28
    .line 29
    iget-object v0, p0, Lrtq;->b:Ljava/lang/Float;

    .line 30
    .line 31
    if-eqz v0, :cond_1

    .line 32
    .line 33
    iget-object v2, p0, Lrtq;->c:Ljava/lang/Float;

    .line 34
    .line 35
    if-eqz v2, :cond_1

    .line 36
    .line 37
    iget-object p0, p0, Lrtq;->a:Lruq;

    .line 38
    .line 39
    invoke-virtual {v0}, Ljava/lang/Float;->floatValue()F

    .line 40
    .line 41
    .line 42
    invoke-virtual {v2}, Ljava/lang/Float;->floatValue()F

    .line 43
    .line 44
    .line 45
    iput-object p0, p1, Lrvi;->e:Lruq;

    .line 46
    .line 47
    iput-object v0, p1, Lrvi;->f:Ljava/lang/Float;

    .line 48
    .line 49
    iput-object v2, p1, Lrvi;->g:Ljava/lang/Float;

    .line 50
    .line 51
    iput-boolean v1, p1, Lrvi;->h:Z

    .line 52
    .line 53
    invoke-virtual {p1}, Lrvi;->invalidateSelf()V

    .line 54
    .line 55
    .line 56
    goto :goto_0

    .line 57
    :cond_1
    iget-object p0, p0, Lrtq;->a:Lruq;

    .line 58
    .line 59
    iput-object p0, p1, Lrvi;->e:Lruq;

    .line 60
    .line 61
    const/4 p0, 0x0

    .line 62
    iput-object p0, p1, Lrvi;->f:Ljava/lang/Float;

    .line 63
    .line 64
    iput-object p0, p1, Lrvi;->g:Ljava/lang/Float;

    .line 65
    .line 66
    iput-boolean v1, p1, Lrvi;->h:Z

    .line 67
    .line 68
    invoke-virtual {p1}, Lrvi;->invalidateSelf()V

    .line 69
    .line 70
    .line 71
    goto :goto_0

    .line 72
    :cond_2
    instance-of v0, p1, Lrtk;

    .line 73
    .line 74
    if-eqz v0, :cond_3

    .line 75
    .line 76
    check-cast p1, Lrtk;

    .line 77
    .line 78
    iget-object p0, p0, Lrtq;->a:Lruq;

    .line 79
    .line 80
    invoke-virtual {p0}, Lruq;->e()Z

    .line 81
    .line 82
    .line 83
    move-result v0

    .line 84
    if-eqz v0, :cond_4

    .line 85
    .line 86
    invoke-virtual {p0}, Lruq;->a()F

    .line 87
    .line 88
    .line 89
    move-result p0

    .line 90
    iput p0, p1, Lrtk;->h:F

    .line 91
    .line 92
    iput-boolean v1, p1, Lrtk;->j:Z

    .line 93
    .line 94
    invoke-virtual {p1}, Lrtk;->invalidateSelf()V

    .line 95
    .line 96
    .line 97
    goto :goto_0

    .line 98
    :cond_3
    instance-of v0, p1, Landroid/graphics/drawable/RippleDrawable;

    .line 99
    .line 100
    if-eqz v0, :cond_4

    .line 101
    .line 102
    check-cast p1, Landroid/graphics/drawable/RippleDrawable;

    .line 103
    .line 104
    const v0, 0x102002e

    .line 105
    .line 106
    .line 107
    invoke-virtual {p1, v0}, Landroid/graphics/drawable/RippleDrawable;->findDrawableByLayerId(I)Landroid/graphics/drawable/Drawable;

    .line 108
    .line 109
    .line 110
    move-result-object v0

    .line 111
    invoke-direct {p0, v0}, Lrtq;->f(Landroid/graphics/drawable/Drawable;)V

    .line 112
    .line 113
    .line 114
    const/high16 v0, 0x1020000

    .line 115
    .line 116
    invoke-virtual {p1, v0}, Landroid/graphics/drawable/RippleDrawable;->findDrawableByLayerId(I)Landroid/graphics/drawable/Drawable;

    .line 117
    .line 118
    .line 119
    move-result-object v0

    .line 120
    invoke-direct {p0, v0}, Lrtq;->f(Landroid/graphics/drawable/Drawable;)V

    .line 121
    .line 122
    .line 123
    invoke-virtual {p1}, Landroid/graphics/drawable/RippleDrawable;->invalidateSelf()V

    .line 124
    .line 125
    .line 126
    :cond_4
    :goto_0
    return-void
.end method


# virtual methods
.method public final synthetic a()Landroid/content/res/ColorStateList;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return-object p0
.end method

.method public final synthetic b()Landroid/content/res/ColorStateList;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return-object p0
.end method

.method public final synthetic c()Landroid/content/res/ColorStateList;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return-object p0
.end method

.method public final synthetic d(Landroid/content/Context;)Landroid/graphics/drawable/Drawable;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return-object p0
.end method

.method public final e(Landroid/view/View;)V
    .locals 1

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    instance-of v0, p1, Lcom/google/android/material/button/MaterialButton;

    .line 5
    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    check-cast p1, Lcom/google/android/material/button/MaterialButton;

    .line 9
    .line 10
    iget-object p0, p0, Lrtq;->a:Lruq;

    .line 11
    .line 12
    invoke-virtual {p0}, Lruq;->e()Z

    .line 13
    .line 14
    .line 15
    move-result v0

    .line 16
    if-eqz v0, :cond_3

    .line 17
    .line 18
    invoke-virtual {p0}, Lruq;->a()F

    .line 19
    .line 20
    .line 21
    move-result p0

    .line 22
    float-to-int p0, p0

    .line 23
    invoke-virtual {p1, p0}, Lcom/google/android/material/button/MaterialButton;->m(I)V

    .line 24
    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_0
    instance-of v0, p1, Landroidx/cardview/widget/CardView;

    .line 28
    .line 29
    if-eqz v0, :cond_1

    .line 30
    .line 31
    check-cast p1, Landroidx/cardview/widget/CardView;

    .line 32
    .line 33
    iget-object p0, p0, Lrtq;->a:Lruq;

    .line 34
    .line 35
    invoke-virtual {p0}, Lruq;->e()Z

    .line 36
    .line 37
    .line 38
    move-result v0

    .line 39
    if-eqz v0, :cond_3

    .line 40
    .line 41
    invoke-virtual {p0}, Lruq;->a()F

    .line 42
    .line 43
    .line 44
    move-result p0

    .line 45
    invoke-virtual {p1, p0}, Landroidx/cardview/widget/CardView;->e(F)V

    .line 46
    .line 47
    .line 48
    goto :goto_0

    .line 49
    :cond_1
    instance-of v0, p1, Lcom/google/android/libraries/inputmethod/widgets/EnterSoftKeyView;

    .line 50
    .line 51
    if-eqz v0, :cond_2

    .line 52
    .line 53
    check-cast p1, Lcom/google/android/libraries/inputmethod/widgets/EnterSoftKeyView;

    .line 54
    .line 55
    iget-object p0, p0, Lrtq;->a:Lruq;

    .line 56
    .line 57
    invoke-virtual {p0}, Lruq;->e()Z

    .line 58
    .line 59
    .line 60
    move-result v0

    .line 61
    if-eqz v0, :cond_3

    .line 62
    .line 63
    invoke-virtual {p0}, Lruq;->a()F

    .line 64
    .line 65
    .line 66
    move-result p0

    .line 67
    iget v0, p1, Lcom/google/android/libraries/inputmethod/widgets/EnterSoftKeyView;->a:F

    .line 68
    .line 69
    cmpl-float v0, v0, p0

    .line 70
    .line 71
    if-eqz v0, :cond_3

    .line 72
    .line 73
    iput p0, p1, Lcom/google/android/libraries/inputmethod/widgets/EnterSoftKeyView;->a:F

    .line 74
    .line 75
    sget p0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 76
    .line 77
    const/16 v0, 0x1e

    .line 78
    .line 79
    if-lt p0, v0, :cond_3

    .line 80
    .line 81
    new-instance p0, Ltph;

    .line 82
    .line 83
    iget v0, p1, Lcom/google/android/libraries/inputmethod/widgets/EnterSoftKeyView;->a:F

    .line 84
    .line 85
    invoke-direct {p0, v0}, Ltph;-><init>(F)V

    .line 86
    .line 87
    .line 88
    invoke-virtual {p1, p0}, Lcom/google/android/libraries/inputmethod/widgets/EnterSoftKeyView;->setOutlineProvider(Landroid/view/ViewOutlineProvider;)V

    .line 89
    .line 90
    .line 91
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/widgets/EnterSoftKeyView;->invalidateOutline()V

    .line 92
    .line 93
    .line 94
    goto :goto_0

    .line 95
    :cond_2
    invoke-virtual {p1}, Landroid/view/View;->getBackground()Landroid/graphics/drawable/Drawable;

    .line 96
    .line 97
    .line 98
    move-result-object p1

    .line 99
    invoke-direct {p0, p1}, Lrtq;->f(Landroid/graphics/drawable/Drawable;)V

    .line 100
    .line 101
    .line 102
    :cond_3
    :goto_0
    return-void
.end method
