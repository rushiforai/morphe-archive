.class final Lrui;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lruw;


# static fields
.field private static final a:Lxhg;


# instance fields
.field private final b:Landroid/content/res/Resources;

.field private final c:Lqot;

.field private final d:F


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/theme/inflater/property/PropertyNonLinearScale"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lrui;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/res/Resources;Lqot;F)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lrui;->b:Landroid/content/res/Resources;

    .line 5
    .line 6
    iput-object p2, p0, Lrui;->c:Lqot;

    .line 7
    .line 8
    iput p3, p0, Lrui;->d:F

    .line 9
    .line 10
    return-void
.end method

.method private final f(ILandroid/util/DisplayMetrics;II)I
    .locals 1

    .line 1
    sub-int/2addr p1, p3

    .line 2
    sub-int/2addr p1, p4

    .line 3
    iget v0, p0, Lrui;->d:F

    .line 4
    .line 5
    int-to-float p1, p1

    .line 6
    iget-object p0, p0, Lrui;->c:Lqot;

    .line 7
    .line 8
    invoke-virtual {p0, p2, v0, p1}, Lqot;->c(Landroid/util/DisplayMetrics;FF)F

    .line 9
    .line 10
    .line 11
    move-result p0

    .line 12
    float-to-int p0, p0

    .line 13
    add-int/2addr p0, p3

    .line 14
    add-int/2addr p0, p4

    .line 15
    return p0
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
    .locals 8

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    instance-of v0, p1, Landroid/widget/TextView;

    .line 5
    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    check-cast p1, Landroid/widget/TextView;

    .line 9
    .line 10
    iget-object v0, p0, Lrui;->c:Lqot;

    .line 11
    .line 12
    iget p0, p0, Lrui;->d:F

    .line 13
    .line 14
    invoke-static {p1, v0, p0}, Lpjh;->bB(Landroid/widget/TextView;Lqot;F)V

    .line 15
    .line 16
    .line 17
    const p0, 0x7f0b0402

    .line 18
    .line 19
    .line 20
    sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 21
    .line 22
    invoke-virtual {p1, p0, v0}, Landroid/view/View;->setTag(ILjava/lang/Object;)V

    .line 23
    .line 24
    .line 25
    goto :goto_0

    .line 26
    :cond_0
    instance-of v0, p1, Lqos;

    .line 27
    .line 28
    if-eqz v0, :cond_1

    .line 29
    .line 30
    check-cast p1, Lqos;

    .line 31
    .line 32
    iget-object v0, p0, Lrui;->c:Lqot;

    .line 33
    .line 34
    iget p0, p0, Lrui;->d:F

    .line 35
    .line 36
    invoke-interface {p1, v0, p0}, Lqos;->g(Lqot;F)V

    .line 37
    .line 38
    .line 39
    goto :goto_0

    .line 40
    :cond_1
    iget-object v0, p0, Lrui;->b:Landroid/content/res/Resources;

    .line 41
    .line 42
    invoke-virtual {v0}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 43
    .line 44
    .line 45
    move-result-object v0

    .line 46
    invoke-virtual {p1}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 47
    .line 48
    .line 49
    move-result-object v1

    .line 50
    if-nez v1, :cond_2

    .line 51
    .line 52
    sget-object p0, Lrui;->a:Lxhg;

    .line 53
    .line 54
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 55
    .line 56
    .line 57
    move-result-object p0

    .line 58
    check-cast p0, Lxhd;

    .line 59
    .line 60
    const/16 p1, 0x3e

    .line 61
    .line 62
    const-string v0, "PropertyNonLinearScale.java"

    .line 63
    .line 64
    const-string v1, "com/google/android/libraries/inputmethod/theme/inflater/property/PropertyNonLinearScale"

    .line 65
    .line 66
    const-string v2, "applyToView"

    .line 67
    .line 68
    invoke-interface {p0, v1, v2, p1, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 69
    .line 70
    .line 71
    move-result-object p0

    .line 72
    check-cast p0, Lxhd;

    .line 73
    .line 74
    const-string p1, "Cannot adjusted view size since the layoutParams is null."

    .line 75
    .line 76
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 77
    .line 78
    .line 79
    goto :goto_0

    .line 80
    :cond_2
    iget v2, v1, Landroid/view/ViewGroup$LayoutParams;->width:I

    .line 81
    .line 82
    iget v3, v1, Landroid/view/ViewGroup$LayoutParams;->height:I

    .line 83
    .line 84
    invoke-virtual {p1}, Landroid/view/View;->getPaddingStart()I

    .line 85
    .line 86
    .line 87
    move-result v4

    .line 88
    invoke-virtual {p1}, Landroid/view/View;->getPaddingEnd()I

    .line 89
    .line 90
    .line 91
    move-result v5

    .line 92
    invoke-virtual {p1}, Landroid/view/View;->getPaddingTop()I

    .line 93
    .line 94
    .line 95
    move-result v6

    .line 96
    invoke-virtual {p1}, Landroid/view/View;->getPaddingBottom()I

    .line 97
    .line 98
    .line 99
    move-result v7

    .line 100
    if-lez v2, :cond_3

    .line 101
    .line 102
    invoke-direct {p0, v2, v0, v4, v5}, Lrui;->f(ILandroid/util/DisplayMetrics;II)I

    .line 103
    .line 104
    .line 105
    move-result v4

    .line 106
    iput v4, v1, Landroid/view/ViewGroup$LayoutParams;->width:I

    .line 107
    .line 108
    :cond_3
    if-lez v3, :cond_4

    .line 109
    .line 110
    invoke-direct {p0, v3, v0, v6, v7}, Lrui;->f(ILandroid/util/DisplayMetrics;II)I

    .line 111
    .line 112
    .line 113
    move-result p0

    .line 114
    iput p0, v1, Landroid/view/ViewGroup$LayoutParams;->height:I

    .line 115
    .line 116
    :cond_4
    if-gtz v2, :cond_5

    .line 117
    .line 118
    if-lez v3, :cond_6

    .line 119
    .line 120
    :cond_5
    invoke-virtual {p1, v1}, Landroid/view/View;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 121
    .line 122
    .line 123
    :cond_6
    iget p0, v1, Landroid/view/ViewGroup$LayoutParams;->height:I

    .line 124
    .line 125
    iget p0, v1, Landroid/view/ViewGroup$LayoutParams;->width:I

    .line 126
    .line 127
    :goto_0
    return-void
.end method
