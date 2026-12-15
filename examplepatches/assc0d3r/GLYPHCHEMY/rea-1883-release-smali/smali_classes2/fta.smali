.class public final Lfta;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lxhg;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/clipboard/ClipboardOptInTooltip"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lfta;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public static a(Landroid/view/View;Landroid/view/View;Landroid/view/View;Landroid/support/v7/widget/RecyclerView;)V
    .locals 1

    .line 1
    const/16 v0, 0x8

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0, v0}, Landroid/view/View;->setVisibility(I)V

    .line 6
    .line 7
    .line 8
    :cond_0
    const/high16 p0, 0x3f800000    # 1.0f

    .line 9
    .line 10
    if-eqz p1, :cond_1

    .line 11
    .line 12
    invoke-virtual {p1, v0}, Landroid/view/View;->setVisibility(I)V

    .line 13
    .line 14
    .line 15
    if-eqz p3, :cond_1

    .line 16
    .line 17
    invoke-virtual {p3, p0}, Landroid/support/v7/widget/RecyclerView;->setAlpha(F)V

    .line 18
    .line 19
    .line 20
    const/high16 p1, 0x40000

    .line 21
    .line 22
    invoke-virtual {p3, p1}, Landroid/support/v7/widget/RecyclerView;->setDescendantFocusability(I)V

    .line 23
    .line 24
    .line 25
    :cond_1
    if-eqz p2, :cond_2

    .line 26
    .line 27
    invoke-static {p2, p0}, Lfta;->b(Landroid/view/View;F)V

    .line 28
    .line 29
    .line 30
    :cond_2
    return-void
.end method

.method public static b(Landroid/view/View;F)V
    .locals 1

    .line 1
    const v0, 0x7f0b04db

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    if-eqz v0, :cond_0

    .line 9
    .line 10
    invoke-virtual {v0, p1}, Landroid/view/View;->setAlpha(F)V

    .line 11
    .line 12
    .line 13
    :cond_0
    const v0, 0x7f0b01a9

    .line 14
    .line 15
    .line 16
    invoke-virtual {p0, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    if-eqz v0, :cond_1

    .line 21
    .line 22
    invoke-virtual {v0, p1}, Landroid/view/View;->setAlpha(F)V

    .line 23
    .line 24
    .line 25
    :cond_1
    const v0, 0x7f0b04dc

    .line 26
    .line 27
    .line 28
    invoke-virtual {p0, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 29
    .line 30
    .line 31
    move-result-object v0

    .line 32
    if-eqz v0, :cond_2

    .line 33
    .line 34
    invoke-virtual {v0, p1}, Landroid/view/View;->setAlpha(F)V

    .line 35
    .line 36
    .line 37
    :cond_2
    const v0, 0x7f0b04e0

    .line 38
    .line 39
    .line 40
    invoke-virtual {p0, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 41
    .line 42
    .line 43
    move-result-object p0

    .line 44
    if-eqz p0, :cond_3

    .line 45
    .line 46
    invoke-virtual {p0, p1}, Landroid/view/View;->setAlpha(F)V

    .line 47
    .line 48
    .line 49
    :cond_3
    return-void
.end method

.method public static c(Ltpt;ILandroid/view/View;Landroid/view/View;Landroid/view/View;ZLandroid/content/Context;)V
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    if-ne p1, v0, :cond_0

    .line 3
    .line 4
    invoke-static {p3, p4, p5, p6}, Lfta;->d(Landroid/view/View;Landroid/view/View;ZLandroid/content/Context;)I

    .line 5
    .line 6
    .line 7
    move-result p1

    .line 8
    goto :goto_0

    .line 9
    :cond_0
    invoke-virtual {p2}, Landroid/view/View;->getWidth()I

    .line 10
    .line 11
    .line 12
    move-result p1

    .line 13
    invoke-static {p3, p4, p5, p6}, Lfta;->d(Landroid/view/View;Landroid/view/View;ZLandroid/content/Context;)I

    .line 14
    .line 15
    .line 16
    move-result p2

    .line 17
    sub-int/2addr p1, p2

    .line 18
    :goto_0
    int-to-float p1, p1

    .line 19
    invoke-virtual {p0, p1}, Ltpt;->e(F)V

    .line 20
    .line 21
    .line 22
    return-void
.end method

.method private static d(Landroid/view/View;Landroid/view/View;ZLandroid/content/Context;)I
    .locals 3

    .line 1
    if-eqz p2, :cond_0

    .line 2
    .line 3
    const p0, 0x7f04009e

    .line 4
    .line 5
    .line 6
    const/4 p2, 0x0

    .line 7
    invoke-static {p3, p0, p2}, Lslw;->g(Landroid/content/Context;II)I

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    int-to-float p0, p0

    .line 12
    invoke-virtual {p3}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    const v1, 0x7f0701bd

    .line 17
    .line 18
    .line 19
    invoke-virtual {v0, v1}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 20
    .line 21
    .line 22
    move-result v0

    .line 23
    shl-int/lit8 v0, v0, 0x1

    .line 24
    .line 25
    const v1, 0x7f0401ef

    .line 26
    .line 27
    .line 28
    invoke-static {p3, v1, p2}, Lslw;->g(Landroid/content/Context;II)I

    .line 29
    .line 30
    .line 31
    move-result p2

    .line 32
    int-to-float p2, p2

    .line 33
    invoke-virtual {p1}, Landroid/view/View;->getScaleX()F

    .line 34
    .line 35
    .line 36
    move-result p1

    .line 37
    const/high16 p3, 0x3fc00000    # 1.5f

    .line 38
    .line 39
    mul-float/2addr p0, p3

    .line 40
    int-to-float p3, v0

    .line 41
    add-float/2addr p0, p3

    .line 42
    sub-float/2addr p0, p2

    .line 43
    div-float/2addr p0, p1

    .line 44
    float-to-int p0, p0

    .line 45
    goto :goto_3

    .line 46
    :cond_0
    const p2, 0x7f0b04e1

    .line 47
    .line 48
    .line 49
    invoke-virtual {p0, p2}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 50
    .line 51
    .line 52
    move-result-object p2

    .line 53
    const p3, 0x7f0b04dd

    .line 54
    .line 55
    .line 56
    invoke-virtual {p0, p3}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 57
    .line 58
    .line 59
    move-result-object p3

    .line 60
    const v0, 0x7f0b04e0

    .line 61
    .line 62
    .line 63
    invoke-virtual {p0, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 64
    .line 65
    .line 66
    move-result-object v0

    .line 67
    const/high16 v1, 0x40000000    # 2.0f

    .line 68
    .line 69
    if-eqz p3, :cond_3

    .line 70
    .line 71
    if-eqz v0, :cond_3

    .line 72
    .line 73
    instance-of p2, v0, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 74
    .line 75
    if-eqz p2, :cond_1

    .line 76
    .line 77
    move-object p2, v0

    .line 78
    check-cast p2, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 79
    .line 80
    invoke-virtual {p2}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->e()Landroid/view/ViewGroup;

    .line 81
    .line 82
    .line 83
    move-result-object p2

    .line 84
    goto :goto_0

    .line 85
    :cond_1
    const/4 p2, 0x0

    .line 86
    :goto_0
    if-eqz p2, :cond_2

    .line 87
    .line 88
    invoke-virtual {p2, v0}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 89
    .line 90
    .line 91
    move-result v2

    .line 92
    if-nez v2, :cond_2

    .line 93
    .line 94
    invoke-virtual {p2}, Landroid/view/View;->getWidth()I

    .line 95
    .line 96
    .line 97
    move-result p2

    .line 98
    invoke-virtual {v0}, Landroid/view/View;->getPaddingStart()I

    .line 99
    .line 100
    .line 101
    move-result v0

    .line 102
    add-int/2addr p2, v0

    .line 103
    goto :goto_1

    .line 104
    :cond_2
    invoke-virtual {v0}, Landroid/view/View;->getWidth()I

    .line 105
    .line 106
    .line 107
    move-result p2

    .line 108
    invoke-virtual {v0}, Landroid/view/View;->getPaddingEnd()I

    .line 109
    .line 110
    .line 111
    move-result v0

    .line 112
    sub-int/2addr p2, v0

    .line 113
    :goto_1
    int-to-float p2, p2

    .line 114
    invoke-virtual {p3}, Landroid/view/View;->getWidth()I

    .line 115
    .line 116
    .line 117
    move-result p3

    .line 118
    int-to-float p3, p3

    .line 119
    div-float/2addr p3, v1

    .line 120
    add-float/2addr p2, p3

    .line 121
    goto :goto_2

    .line 122
    :cond_3
    invoke-virtual {p2}, Landroid/view/View;->getWidth()I

    .line 123
    .line 124
    .line 125
    move-result p2

    .line 126
    int-to-float p2, p2

    .line 127
    div-float/2addr p2, v1

    .line 128
    :goto_2
    invoke-virtual {p0}, Landroid/view/View;->getScaleX()F

    .line 129
    .line 130
    .line 131
    move-result p0

    .line 132
    mul-float/2addr p2, p0

    .line 133
    invoke-virtual {p1}, Landroid/view/View;->getScaleX()F

    .line 134
    .line 135
    .line 136
    move-result p0

    .line 137
    div-float/2addr p2, p0

    .line 138
    float-to-int p0, p2

    .line 139
    :goto_3
    return p0
.end method
