.class public final Lpvr;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static final a:Lxhg;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/keyboardmode/core/KeyboardModeUtils"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lpvr;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public static a(Landroid/content/Context;Landroid/graphics/Rect;)F
    .locals 5

    .line 1
    const v0, 0x7f040148

    .line 2
    .line 3
    .line 4
    const/high16 v1, 0x3f800000    # 1.0f

    .line 5
    .line 6
    invoke-static {p0, v0, v1}, Lslw;->d(Landroid/content/Context;IF)F

    .line 7
    .line 8
    .line 9
    move-result v0

    .line 10
    const v1, 0x7f04014a

    .line 11
    .line 12
    .line 13
    const/4 v2, 0x0

    .line 14
    invoke-static {p0, v1, v2}, Lslw;->g(Landroid/content/Context;II)I

    .line 15
    .line 16
    .line 17
    move-result v1

    .line 18
    invoke-virtual {p0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    const v2, 0x7f0701b8

    .line 23
    .line 24
    .line 25
    invoke-virtual {p0, v2}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 26
    .line 27
    .line 28
    move-result p0

    .line 29
    invoke-virtual {p1}, Landroid/graphics/Rect;->width()I

    .line 30
    .line 31
    .line 32
    move-result v2

    .line 33
    invoke-virtual {p1}, Landroid/graphics/Rect;->height()I

    .line 34
    .line 35
    .line 36
    move-result p1

    .line 37
    invoke-static {v2, p1}, Ljava/lang/Math;->min(II)I

    .line 38
    .line 39
    .line 40
    move-result p1

    .line 41
    shl-int/lit8 p0, p0, 0x1

    .line 42
    .line 43
    sub-int/2addr p1, p0

    .line 44
    int-to-float p0, v1

    .line 45
    int-to-float p1, p1

    .line 46
    div-float/2addr p1, p0

    .line 47
    invoke-static {v0, p1}, Ljava/lang/Math;->min(FF)F

    .line 48
    .line 49
    .line 50
    move-result p0

    .line 51
    invoke-static {p0}, La;->ad(F)Z

    .line 52
    .line 53
    .line 54
    move-result p1

    .line 55
    if-eqz p1, :cond_0

    .line 56
    .line 57
    invoke-static {p0}, Ljava/lang/Float;->isNaN(F)Z

    .line 58
    .line 59
    .line 60
    move-result p1

    .line 61
    if-nez p1, :cond_0

    .line 62
    .line 63
    const/high16 p1, 0x40200000    # 2.5f

    .line 64
    .line 65
    cmpg-float p1, p0, p1

    .line 66
    .line 67
    if-gez p1, :cond_0

    .line 68
    .line 69
    const p1, 0x3dcccccd    # 0.1f

    .line 70
    .line 71
    .line 72
    invoke-static {p0, p1}, Ljava/lang/Float;->compare(FF)I

    .line 73
    .line 74
    .line 75
    move-result p1

    .line 76
    if-ltz p1, :cond_0

    .line 77
    .line 78
    move v0, p0

    .line 79
    goto :goto_0

    .line 80
    :cond_0
    sget-object p1, Lpvr;->a:Lxhg;

    .line 81
    .line 82
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 83
    .line 84
    .line 85
    move-result-object p1

    .line 86
    check-cast p1, Lxhd;

    .line 87
    .line 88
    sget-object v1, Lxii;->a:Lxii;

    .line 89
    .line 90
    invoke-interface {p1, v1}, Lxhd;->k(Lxii;)Lxhu;

    .line 91
    .line 92
    .line 93
    move-result-object p1

    .line 94
    check-cast p1, Lxhd;

    .line 95
    .line 96
    const/16 v1, 0x226

    .line 97
    .line 98
    const-string v2, "KeyboardModeUtils.java"

    .line 99
    .line 100
    const-string v3, "com/google/android/libraries/inputmethod/keyboardmode/core/KeyboardModeUtils"

    .line 101
    .line 102
    const-string v4, "checkFloatValueValidForSize"

    .line 103
    .line 104
    invoke-interface {p1, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 105
    .line 106
    .line 107
    move-result-object p1

    .line 108
    check-cast p1, Lxhd;

    .line 109
    .line 110
    invoke-static {p0}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 111
    .line 112
    .line 113
    move-result-object p0

    .line 114
    const-string v1, "Attempting to save invalid value %f"

    .line 115
    .line 116
    invoke-interface {p1, v1, p0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 117
    .line 118
    .line 119
    :goto_0
    return v0
.end method

.method public static b(Landroid/content/Context;Ljava/lang/String;)I
    .locals 1

    .line 1
    const v0, 0x7f14021b

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0, v0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    invoke-virtual {p1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 9
    .line 10
    .line 11
    move-result v0

    .line 12
    if-nez v0, :cond_2

    .line 13
    .line 14
    const v0, 0x7f140216

    .line 15
    .line 16
    .line 17
    invoke-virtual {p0, v0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    invoke-virtual {p1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 22
    .line 23
    .line 24
    move-result v0

    .line 25
    if-nez v0, :cond_2

    .line 26
    .line 27
    const v0, 0x7f140221

    .line 28
    .line 29
    .line 30
    invoke-virtual {p0, v0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 31
    .line 32
    .line 33
    move-result-object v0

    .line 34
    invoke-virtual {p1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 35
    .line 36
    .line 37
    move-result v0

    .line 38
    if-eqz v0, :cond_0

    .line 39
    .line 40
    const/4 p0, 0x4

    .line 41
    goto :goto_0

    .line 42
    :cond_0
    const v0, 0x7f1401ea

    .line 43
    .line 44
    .line 45
    invoke-virtual {p0, v0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 46
    .line 47
    .line 48
    move-result-object p0

    .line 49
    invoke-virtual {p1, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 50
    .line 51
    .line 52
    move-result p0

    .line 53
    if-eqz p0, :cond_1

    .line 54
    .line 55
    const/4 p0, 0x3

    .line 56
    goto :goto_0

    .line 57
    :cond_1
    const/4 p0, 0x1

    .line 58
    goto :goto_0

    .line 59
    :cond_2
    const/4 p0, 0x2

    .line 60
    :goto_0
    return p0
.end method

.method public static c(Landroid/content/Context;Landroid/graphics/Rect;)I
    .locals 2

    .line 1
    const v0, 0x7f04014a

    .line 2
    .line 3
    .line 4
    const/4 v1, 0x0

    .line 5
    invoke-static {p0, v0, v1}, Lslw;->g(Landroid/content/Context;II)I

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    int-to-float v0, v0

    .line 10
    invoke-static {p0, p1}, Lpvr;->a(Landroid/content/Context;Landroid/graphics/Rect;)F

    .line 11
    .line 12
    .line 13
    move-result p0

    .line 14
    mul-float/2addr v0, p0

    .line 15
    float-to-int p0, v0

    .line 16
    return p0
.end method

.method public static d(Landroid/content/Context;IIZ)I
    .locals 11

    .line 1
    const/4 v0, 0x2

    .line 2
    const/4 v1, 0x0

    .line 3
    if-eq p1, v0, :cond_2

    .line 4
    .line 5
    invoke-static {p1}, Lpvr;->u(I)Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-nez v0, :cond_2

    .line 10
    .line 11
    if-eqz p3, :cond_0

    .line 12
    .line 13
    const/4 p2, 0x1

    .line 14
    invoke-static {p0, p1, p2}, Lpvr;->x(Landroid/content/Context;IZ)I

    .line 15
    .line 16
    .line 17
    move-result v1

    .line 18
    goto :goto_0

    .line 19
    :cond_0
    sget-object p3, Lpvn;->g:Lomh;

    .line 20
    .line 21
    invoke-interface {p3}, Lomh;->g()Ljava/lang/Object;

    .line 22
    .line 23
    .line 24
    move-result-object p3

    .line 25
    check-cast p3, Ljava/lang/Double;

    .line 26
    .line 27
    invoke-virtual {p3}, Ljava/lang/Double;->floatValue()F

    .line 28
    .line 29
    .line 30
    move-result p3

    .line 31
    invoke-virtual {p0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 32
    .line 33
    .line 34
    move-result-object v0

    .line 35
    invoke-virtual {v0}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 36
    .line 37
    .line 38
    move-result-object v0

    .line 39
    iget v0, v0, Landroid/util/DisplayMetrics;->ydpi:F

    .line 40
    .line 41
    mul-float v2, p3, v0

    .line 42
    .line 43
    float-to-int v2, v2

    .line 44
    sub-int v3, v2, p2

    .line 45
    .line 46
    sget-object v4, Lpvr;->a:Lxhg;

    .line 47
    .line 48
    invoke-virtual {v4}, Lxgw;->b()Lxhu;

    .line 49
    .line 50
    .line 51
    move-result-object v4

    .line 52
    check-cast v4, Lxhd;

    .line 53
    .line 54
    const/16 v5, 0x1b8

    .line 55
    .line 56
    const-string v6, "KeyboardModeUtils.java"

    .line 57
    .line 58
    const-string v7, "com/google/android/libraries/inputmethod/keyboardmode/core/KeyboardModeUtils"

    .line 59
    .line 60
    const-string v8, "getKeyboardBottomOffset"

    .line 61
    .line 62
    invoke-interface {v4, v7, v8, v5, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 63
    .line 64
    .line 65
    move-result-object v4

    .line 66
    check-cast v4, Lxhd;

    .line 67
    .line 68
    invoke-static {p3}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 69
    .line 70
    .line 71
    move-result-object v6

    .line 72
    invoke-static {v0}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 73
    .line 74
    .line 75
    move-result-object v7

    .line 76
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 77
    .line 78
    .line 79
    move-result-object v8

    .line 80
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 81
    .line 82
    .line 83
    move-result-object v9

    .line 84
    invoke-static {p2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 85
    .line 86
    .line 87
    move-result-object v10

    .line 88
    const-string v5, "inch: %f ydpi: %f keyboardBottomToScreenPx: %d keyboardBottomToNavBarPx: %d navBarHeight: %d"

    .line 89
    .line 90
    invoke-interface/range {v4 .. v10}, Lxhd;->Q(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 91
    .line 92
    .line 93
    if-lez v3, :cond_1

    .line 94
    .line 95
    move v1, v3

    .line 96
    goto :goto_0

    .line 97
    :cond_1
    invoke-static {p0, p1, v1}, Lpvr;->x(Landroid/content/Context;IZ)I

    .line 98
    .line 99
    .line 100
    move-result v1

    .line 101
    :cond_2
    :goto_0
    return v1
.end method

.method public static e(Landroid/content/Context;I)I
    .locals 1

    .line 1
    const/4 v0, 0x4

    .line 2
    if-ne p1, v0, :cond_0

    .line 3
    .line 4
    invoke-static {p0}, Lpvr;->g(Landroid/content/Context;)I

    .line 5
    .line 6
    .line 7
    move-result p0

    .line 8
    goto :goto_0

    .line 9
    :cond_0
    const/4 p0, 0x0

    .line 10
    :goto_0
    return p0
.end method

.method public static f(Landroid/content/Context;ZZ)I
    .locals 3

    .line 1
    invoke-static {p0}, Lpvr;->h(Landroid/content/Context;)I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x1

    .line 6
    const/4 v2, 0x2

    .line 7
    if-ne v0, v2, :cond_0

    .line 8
    .line 9
    if-eqz p1, :cond_2

    .line 10
    .line 11
    move v0, v2

    .line 12
    :cond_0
    const/4 p1, 0x4

    .line 13
    if-ne v0, p1, :cond_1

    .line 14
    .line 15
    if-eqz p2, :cond_2

    .line 16
    .line 17
    invoke-static {}, Lpvr;->w()Z

    .line 18
    .line 19
    .line 20
    move-result p1

    .line 21
    if-eqz p1, :cond_2

    .line 22
    .line 23
    invoke-static {}, Ltsh;->w()I

    .line 24
    .line 25
    .line 26
    move-result p1

    .line 27
    invoke-static {}, Lriw;->f()Z

    .line 28
    .line 29
    .line 30
    move-result p2

    .line 31
    invoke-static {p0, p1, p2}, Lpvr;->q(Landroid/content/Context;IZ)Z

    .line 32
    .line 33
    .line 34
    move-result p0

    .line 35
    if-eqz p0, :cond_2

    .line 36
    .line 37
    :cond_1
    move v1, v0

    .line 38
    :cond_2
    return v1
.end method

.method public static g(Landroid/content/Context;)I
    .locals 2

    .line 1
    invoke-static {}, Loaq;->e()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    sget-object v0, Lpvn;->i:Lomh;

    .line 8
    .line 9
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    check-cast v0, Ljava/lang/Long;

    .line 14
    .line 15
    invoke-virtual {v0}, Ljava/lang/Long;->intValue()I

    .line 16
    .line 17
    .line 18
    move-result v0

    .line 19
    goto :goto_0

    .line 20
    :cond_0
    sget-object v0, Lpvn;->h:Lomh;

    .line 21
    .line 22
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 23
    .line 24
    .line 25
    move-result-object v0

    .line 26
    check-cast v0, Ljava/lang/Long;

    .line 27
    .line 28
    invoke-virtual {v0}, Ljava/lang/Long;->intValue()I

    .line 29
    .line 30
    .line 31
    move-result v0

    .line 32
    :goto_0
    int-to-float v0, v0

    .line 33
    const/4 v1, 0x1

    .line 34
    invoke-static {p0, v0, v1}, Lpjh;->aH(Landroid/content/Context;FI)F

    .line 35
    .line 36
    .line 37
    move-result p0

    .line 38
    float-to-int p0, p0

    .line 39
    return p0
.end method

.method public static h(Landroid/content/Context;)I
    .locals 8

    .line 1
    invoke-static {}, Loap;->a()Loam;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-static {v0}, Lpvr;->n(Loam;)Ljava/lang/String;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    invoke-static {p0, v0}, Lpvr;->b(Landroid/content/Context;Ljava/lang/String;)I

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    invoke-static {}, Loap;->a()Loam;

    .line 14
    .line 15
    .line 16
    move-result-object v1

    .line 17
    sget-object v2, Loaq;->h:Lxaf;

    .line 18
    .line 19
    invoke-virtual {v2, v1}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 20
    .line 21
    .line 22
    move-result v2

    .line 23
    if-eqz v2, :cond_5

    .line 24
    .line 25
    invoke-static {p0}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 26
    .line 27
    .line 28
    move-result-object v2

    .line 29
    const v3, 0x7f140a9c

    .line 30
    .line 31
    .line 32
    const/4 v4, 0x0

    .line 33
    invoke-virtual {v2, v3, v4}, Lcgm;->x(IZ)Z

    .line 34
    .line 35
    .line 36
    move-result v5

    .line 37
    const/4 v6, 0x1

    .line 38
    if-nez v5, :cond_2

    .line 39
    .line 40
    const v5, 0x7f140a4f

    .line 41
    .line 42
    .line 43
    invoke-virtual {v2, v5, v4}, Lcgm;->l(II)I

    .line 44
    .line 45
    .line 46
    move-result v5

    .line 47
    if-eqz v5, :cond_0

    .line 48
    .line 49
    const v7, 0x7f140a53

    .line 50
    .line 51
    .line 52
    invoke-virtual {v2, v7, v5}, Lcgm;->r(II)V

    .line 53
    .line 54
    .line 55
    :cond_0
    const v5, 0x7f1409e7

    .line 56
    .line 57
    .line 58
    invoke-virtual {v2, v5, v4}, Lcgm;->l(II)I

    .line 59
    .line 60
    .line 61
    move-result v5

    .line 62
    if-eqz v5, :cond_1

    .line 63
    .line 64
    const v7, 0x7f1409eb

    .line 65
    .line 66
    .line 67
    invoke-virtual {v2, v7, v5}, Lcgm;->r(II)V

    .line 68
    .line 69
    .line 70
    :cond_1
    invoke-virtual {v2, v3, v6}, Lcgm;->q(IZ)V

    .line 71
    .line 72
    .line 73
    :cond_2
    const v3, 0x7f140a9d

    .line 74
    .line 75
    .line 76
    invoke-virtual {v2, v3, v4}, Lcgm;->x(IZ)Z

    .line 77
    .line 78
    .line 79
    move-result v4

    .line 80
    if-nez v4, :cond_5

    .line 81
    .line 82
    const v4, 0x7f140a54

    .line 83
    .line 84
    .line 85
    const/4 v5, -0x1

    .line 86
    invoke-virtual {v2, v4, v5}, Lcgm;->l(II)I

    .line 87
    .line 88
    .line 89
    move-result v4

    .line 90
    if-lez v4, :cond_3

    .line 91
    .line 92
    const v5, 0x7f140a56

    .line 93
    .line 94
    .line 95
    invoke-virtual {v2, v5, v4}, Lcgm;->r(II)V

    .line 96
    .line 97
    .line 98
    :cond_3
    const v4, 0x7f140a3d

    .line 99
    .line 100
    .line 101
    const-string v5, ""

    .line 102
    .line 103
    invoke-virtual {v2, v4, v5}, Lcgm;->o(ILjava/lang/String;)Ljava/lang/String;

    .line 104
    .line 105
    .line 106
    move-result-object v4

    .line 107
    invoke-static {p0, v4}, Lpvr;->l(Landroid/content/Context;Ljava/lang/String;)Lpvm;

    .line 108
    .line 109
    .line 110
    move-result-object v5

    .line 111
    invoke-static {v5}, Lpjh;->s(Lpvm;)Z

    .line 112
    .line 113
    .line 114
    move-result v5

    .line 115
    if-eqz v5, :cond_4

    .line 116
    .line 117
    const v5, 0x7f140a9e

    .line 118
    .line 119
    .line 120
    invoke-virtual {v2, v5, v4}, Lcgm;->t(ILjava/lang/String;)V

    .line 121
    .line 122
    .line 123
    :cond_4
    invoke-virtual {v2, v3, v6}, Lcgm;->q(IZ)V

    .line 124
    .line 125
    .line 126
    :cond_5
    invoke-static {p0}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 127
    .line 128
    .line 129
    move-result-object p0

    .line 130
    invoke-static {v1}, Lpvq;->a(Loam;)I

    .line 131
    .line 132
    .line 133
    move-result v1

    .line 134
    invoke-virtual {p0, v1, v0}, Lcgm;->l(II)I

    .line 135
    .line 136
    .line 137
    move-result p0

    .line 138
    return p0
.end method

.method public static i(Landroid/view/View;IILandroid/graphics/Rect;Z)Landroid/graphics/Point;
    .locals 3

    .line 1
    invoke-virtual {p0}, Landroid/view/View;->getWidth()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    invoke-virtual {p0}, Landroid/view/View;->getHeight()I

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    const/4 v2, 0x0

    .line 10
    if-eqz p4, :cond_0

    .line 11
    .line 12
    invoke-virtual {p0}, Landroid/view/View;->getHeight()I

    .line 13
    .line 14
    .line 15
    move-result p0

    .line 16
    invoke-virtual {p3}, Landroid/graphics/Rect;->height()I

    .line 17
    .line 18
    .line 19
    move-result p4

    .line 20
    if-lt p0, p4, :cond_0

    .line 21
    .line 22
    const/4 p0, 0x1

    .line 23
    goto :goto_0

    .line 24
    :cond_0
    move p0, v2

    .line 25
    :goto_0
    iget p4, p3, Landroid/graphics/Rect;->right:I

    .line 26
    .line 27
    sub-int/2addr p4, v0

    .line 28
    if-nez p0, :cond_1

    .line 29
    .line 30
    iget v0, p3, Landroid/graphics/Rect;->bottom:I

    .line 31
    .line 32
    sub-int v2, v0, v1

    .line 33
    .line 34
    :cond_1
    iget v0, p3, Landroid/graphics/Rect;->left:I

    .line 35
    .line 36
    invoke-static {p1, p4}, Ljava/lang/Math;->min(II)I

    .line 37
    .line 38
    .line 39
    move-result p1

    .line 40
    invoke-static {v0, p1}, Ljava/lang/Math;->max(II)I

    .line 41
    .line 42
    .line 43
    move-result p1

    .line 44
    if-eqz p0, :cond_2

    .line 45
    .line 46
    iget p0, p3, Landroid/graphics/Rect;->top:I

    .line 47
    .line 48
    invoke-static {p2, p0}, Ljava/lang/Math;->max(II)I

    .line 49
    .line 50
    .line 51
    move-result p0

    .line 52
    invoke-static {v2, p0}, Ljava/lang/Math;->min(II)I

    .line 53
    .line 54
    .line 55
    move-result p0

    .line 56
    goto :goto_1

    .line 57
    :cond_2
    iget p0, p3, Landroid/graphics/Rect;->top:I

    .line 58
    .line 59
    invoke-static {p2, v2}, Ljava/lang/Math;->min(II)I

    .line 60
    .line 61
    .line 62
    move-result p2

    .line 63
    invoke-static {p0, p2}, Ljava/lang/Math;->max(II)I

    .line 64
    .line 65
    .line 66
    move-result p0

    .line 67
    :goto_1
    new-instance p2, Landroid/graphics/Point;

    .line 68
    .line 69
    invoke-direct {p2, p1, p0}, Landroid/graphics/Point;-><init>(II)V

    .line 70
    .line 71
    .line 72
    return-object p2
.end method

.method public static j(Landroid/graphics/Rect;Landroid/content/Context;)Landroid/graphics/Rect;
    .locals 2

    .line 1
    new-instance v0, Landroid/graphics/Rect;

    .line 2
    .line 3
    invoke-direct {v0}, Landroid/graphics/Rect;-><init>()V

    .line 4
    .line 5
    .line 6
    invoke-virtual {v0, p0}, Landroid/graphics/Rect;->set(Landroid/graphics/Rect;)V

    .line 7
    .line 8
    .line 9
    invoke-virtual {v0}, Landroid/graphics/Rect;->height()I

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
    const/4 v1, 0x0

    .line 14
    if-gtz p0, :cond_0

    .line 15
    .line 16
    iput v1, v0, Landroid/graphics/Rect;->top:I

    .line 17
    .line 18
    invoke-virtual {p1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    invoke-virtual {p0}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    iget p0, p0, Landroid/util/DisplayMetrics;->heightPixels:I

    .line 27
    .line 28
    iput p0, v0, Landroid/graphics/Rect;->bottom:I

    .line 29
    .line 30
    :cond_0
    invoke-virtual {v0}, Landroid/graphics/Rect;->width()I

    .line 31
    .line 32
    .line 33
    move-result p0

    .line 34
    if-gtz p0, :cond_1

    .line 35
    .line 36
    iput v1, v0, Landroid/graphics/Rect;->left:I

    .line 37
    .line 38
    invoke-virtual {p1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 39
    .line 40
    .line 41
    move-result-object p0

    .line 42
    invoke-virtual {p0}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 43
    .line 44
    .line 45
    move-result-object p0

    .line 46
    iget p0, p0, Landroid/util/DisplayMetrics;->widthPixels:I

    .line 47
    .line 48
    iput p0, v0, Landroid/graphics/Rect;->right:I

    .line 49
    .line 50
    :cond_1
    return-object v0
.end method

.method public static k(Landroid/content/Context;Loam;)Lpvm;
    .locals 1

    .line 1
    invoke-static {p1}, Lpvr;->n(Loam;)Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    invoke-static {p0}, Lpvr;->v(Landroid/content/Context;)Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-eqz v0, :cond_1

    .line 10
    .line 11
    const v0, 0x7f14021b

    .line 12
    .line 13
    .line 14
    invoke-virtual {p0, v0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 15
    .line 16
    .line 17
    move-result-object v0

    .line 18
    invoke-virtual {p1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 19
    .line 20
    .line 21
    move-result v0

    .line 22
    if-eqz v0, :cond_0

    .line 23
    .line 24
    sget-object p0, Lpvm;->c:Lpvm;

    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_0
    const v0, 0x7f140216

    .line 28
    .line 29
    .line 30
    invoke-virtual {p0, v0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 31
    .line 32
    .line 33
    move-result-object p0

    .line 34
    invoke-virtual {p1, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 35
    .line 36
    .line 37
    move-result p0

    .line 38
    if-eqz p0, :cond_1

    .line 39
    .line 40
    sget-object p0, Lpvm;->b:Lpvm;

    .line 41
    .line 42
    goto :goto_0

    .line 43
    :cond_1
    sget-object p0, Lpvm;->a:Lpvm;

    .line 44
    .line 45
    :goto_0
    return-object p0
.end method

.method public static l(Landroid/content/Context;Ljava/lang/String;)Lpvm;
    .locals 1

    .line 1
    const v0, 0x7f1408dd

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0, v0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    invoke-virtual {v0, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 9
    .line 10
    .line 11
    move-result v0

    .line 12
    if-eqz v0, :cond_0

    .line 13
    .line 14
    sget-object p0, Lpvm;->b:Lpvm;

    .line 15
    .line 16
    goto :goto_0

    .line 17
    :cond_0
    const v0, 0x7f1408e0

    .line 18
    .line 19
    .line 20
    invoke-virtual {p0, v0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    invoke-virtual {p0, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 25
    .line 26
    .line 27
    move-result p0

    .line 28
    if-eqz p0, :cond_1

    .line 29
    .line 30
    sget-object p0, Lpvm;->c:Lpvm;

    .line 31
    .line 32
    goto :goto_0

    .line 33
    :cond_1
    sget-object p0, Lpvm;->a:Lpvm;

    .line 34
    .line 35
    :goto_0
    return-object p0
.end method

.method public static m(Landroid/content/Context;II)Lpvs;
    .locals 1

    .line 1
    invoke-static {p1}, Lpvr;->u(I)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_d

    .line 6
    .line 7
    const/4 v0, 0x2

    .line 8
    if-eq p1, v0, :cond_d

    .line 9
    .line 10
    const/4 v0, 0x1

    .line 11
    if-ne p1, v0, :cond_6

    .line 12
    .line 13
    sget-object p1, Loaq;->a:Lomh;

    .line 14
    .line 15
    invoke-static {}, Loap;->a()Loam;

    .line 16
    .line 17
    .line 18
    move-result-object p1

    .line 19
    invoke-static {p1}, Loaq;->d(Loam;)Z

    .line 20
    .line 21
    .line 22
    move-result p1

    .line 23
    if-eqz p1, :cond_2

    .line 24
    .line 25
    invoke-virtual {p0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    const p1, 0x7f0701d5

    .line 30
    .line 31
    .line 32
    invoke-virtual {p0, p1}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 33
    .line 34
    .line 35
    move-result p0

    .line 36
    if-ge p2, p0, :cond_0

    .line 37
    .line 38
    sget-object p0, Lpvs;->b:Lpvs;

    .line 39
    .line 40
    return-object p0

    .line 41
    :cond_0
    invoke-static {}, Lriw;->f()Z

    .line 42
    .line 43
    .line 44
    move-result p0

    .line 45
    if-eqz p0, :cond_1

    .line 46
    .line 47
    sget-object p0, Lpvs;->c:Lpvs;

    .line 48
    .line 49
    return-object p0

    .line 50
    :cond_1
    sget-object p0, Lpvs;->d:Lpvs;

    .line 51
    .line 52
    return-object p0

    .line 53
    :cond_2
    invoke-static {}, Loap;->a()Loam;

    .line 54
    .line 55
    .line 56
    move-result-object p1

    .line 57
    sget-object v0, Loaq;->h:Lxaf;

    .line 58
    .line 59
    invoke-virtual {v0, p1}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 60
    .line 61
    .line 62
    move-result p1

    .line 63
    if-eqz p1, :cond_c

    .line 64
    .line 65
    invoke-virtual {p0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 66
    .line 67
    .line 68
    move-result-object p1

    .line 69
    const v0, 0x7f070977

    .line 70
    .line 71
    .line 72
    invoke-virtual {p1, v0}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 73
    .line 74
    .line 75
    move-result p1

    .line 76
    if-ge p2, p1, :cond_3

    .line 77
    .line 78
    sget-object p0, Lpvs;->e:Lpvs;

    .line 79
    .line 80
    return-object p0

    .line 81
    :cond_3
    invoke-virtual {p0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 82
    .line 83
    .line 84
    move-result-object p1

    .line 85
    const v0, 0x7f070975

    .line 86
    .line 87
    .line 88
    invoke-virtual {p1, v0}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 89
    .line 90
    .line 91
    move-result p1

    .line 92
    if-ge p2, p1, :cond_4

    .line 93
    .line 94
    sget-object p0, Lpvs;->f:Lpvs;

    .line 95
    .line 96
    goto :goto_0

    .line 97
    :cond_4
    invoke-virtual {p0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 98
    .line 99
    .line 100
    move-result-object p0

    .line 101
    const p1, 0x7f070974

    .line 102
    .line 103
    .line 104
    invoke-virtual {p0, p1}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 105
    .line 106
    .line 107
    move-result p0

    .line 108
    if-ge p2, p0, :cond_5

    .line 109
    .line 110
    sget-object p0, Lpvs;->g:Lpvs;

    .line 111
    .line 112
    goto :goto_0

    .line 113
    :cond_5
    sget-object p0, Lpvs;->h:Lpvs;

    .line 114
    .line 115
    goto :goto_0

    .line 116
    :cond_6
    const/4 v0, 0x4

    .line 117
    if-ne p1, v0, :cond_c

    .line 118
    .line 119
    invoke-static {}, Loaq;->b()Z

    .line 120
    .line 121
    .line 122
    move-result p1

    .line 123
    if-eqz p1, :cond_9

    .line 124
    .line 125
    invoke-virtual {p0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 126
    .line 127
    .line 128
    move-result-object p1

    .line 129
    const v0, 0x7f0701d7

    .line 130
    .line 131
    .line 132
    invoke-virtual {p1, v0}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 133
    .line 134
    .line 135
    move-result p1

    .line 136
    if-ge p2, p1, :cond_7

    .line 137
    .line 138
    sget-object p0, Lpvs;->i:Lpvs;

    .line 139
    .line 140
    goto :goto_0

    .line 141
    :cond_7
    invoke-virtual {p0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 142
    .line 143
    .line 144
    move-result-object p0

    .line 145
    const p1, 0x7f0701d6

    .line 146
    .line 147
    .line 148
    invoke-virtual {p0, p1}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 149
    .line 150
    .line 151
    move-result p0

    .line 152
    if-ge p2, p0, :cond_8

    .line 153
    .line 154
    sget-object p0, Lpvs;->j:Lpvs;

    .line 155
    .line 156
    goto :goto_0

    .line 157
    :cond_8
    sget-object p0, Lpvs;->k:Lpvs;

    .line 158
    .line 159
    goto :goto_0

    .line 160
    :cond_9
    invoke-static {}, Loap;->a()Loam;

    .line 161
    .line 162
    .line 163
    move-result-object p1

    .line 164
    sget-object v0, Loaq;->h:Lxaf;

    .line 165
    .line 166
    invoke-virtual {v0, p1}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 167
    .line 168
    .line 169
    move-result p1

    .line 170
    if-eqz p1, :cond_c

    .line 171
    .line 172
    invoke-virtual {p0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 173
    .line 174
    .line 175
    move-result-object p1

    .line 176
    const v0, 0x7f070978

    .line 177
    .line 178
    .line 179
    invoke-virtual {p1, v0}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 180
    .line 181
    .line 182
    move-result p1

    .line 183
    if-ge p2, p1, :cond_a

    .line 184
    .line 185
    sget-object p0, Lpvs;->l:Lpvs;

    .line 186
    .line 187
    goto :goto_0

    .line 188
    :cond_a
    invoke-virtual {p0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 189
    .line 190
    .line 191
    move-result-object p0

    .line 192
    const p1, 0x7f070976

    .line 193
    .line 194
    .line 195
    invoke-virtual {p0, p1}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 196
    .line 197
    .line 198
    move-result p0

    .line 199
    if-ge p2, p0, :cond_b

    .line 200
    .line 201
    sget-object p0, Lpvs;->m:Lpvs;

    .line 202
    .line 203
    goto :goto_0

    .line 204
    :cond_b
    sget-object p0, Lpvs;->n:Lpvs;

    .line 205
    .line 206
    goto :goto_0

    .line 207
    :cond_c
    sget-object p0, Lpvs;->a:Lpvs;

    .line 208
    .line 209
    goto :goto_0

    .line 210
    :cond_d
    sget-object p0, Lpvs;->a:Lpvs;

    .line 211
    .line 212
    :goto_0
    return-object p0
.end method

.method public static n(Loam;)Ljava/lang/String;
    .locals 0

    .line 1
    invoke-static {p0}, Loaq;->d(Loam;)Z

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    sget-object p0, Lpvn;->b:Lomh;

    .line 8
    .line 9
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    check-cast p0, Ljava/lang/String;

    .line 14
    .line 15
    goto :goto_0

    .line 16
    :cond_0
    sget-object p0, Lpvn;->a:Lomh;

    .line 17
    .line 18
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    check-cast p0, Ljava/lang/String;

    .line 23
    .line 24
    :goto_0
    return-object p0
.end method

.method public static o(Landroid/content/Context;Lpvm;)Ljava/lang/String;
    .locals 2

    .line 1
    const v0, 0x7f1408de

    .line 2
    .line 3
    .line 4
    if-nez p1, :cond_0

    .line 5
    .line 6
    invoke-virtual {p0, v0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    invoke-virtual {p1}, Lpvm;->ordinal()I

    .line 12
    .line 13
    .line 14
    move-result p1

    .line 15
    const/4 v1, 0x1

    .line 16
    if-eq p1, v1, :cond_2

    .line 17
    .line 18
    const/4 v1, 0x2

    .line 19
    if-eq p1, v1, :cond_1

    .line 20
    .line 21
    invoke-virtual {p0, v0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    goto :goto_0

    .line 26
    :cond_1
    const p1, 0x7f1408e0

    .line 27
    .line 28
    .line 29
    invoke-virtual {p0, p1}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 30
    .line 31
    .line 32
    move-result-object p0

    .line 33
    goto :goto_0

    .line 34
    :cond_2
    const p1, 0x7f1408dd

    .line 35
    .line 36
    .line 37
    invoke-virtual {p0, p1}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 38
    .line 39
    .line 40
    move-result-object p0

    .line 41
    :goto_0
    return-object p0
.end method

.method public static p()V
    .locals 5

    .line 1
    sget-object v0, Lpvr;->a:Lxhg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lxhd;

    .line 8
    .line 9
    sget-object v1, Lxii;->a:Lxii;

    .line 10
    .line 11
    invoke-interface {v0, v1}, Lxhd;->k(Lxii;)Lxhu;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    check-cast v0, Lxhd;

    .line 16
    .line 17
    const/16 v1, 0x18f

    .line 18
    .line 19
    const-string v2, "KeyboardModeUtils.java"

    .line 20
    .line 21
    const-string v3, "com/google/android/libraries/inputmethod/keyboardmode/core/KeyboardModeUtils"

    .line 22
    .line 23
    const-string v4, "logOrCrashCanaryOnNullModeData"

    .line 24
    .line 25
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 26
    .line 27
    .line 28
    move-result-object v0

    .line 29
    check-cast v0, Lxhd;

    .line 30
    .line 31
    const-string v1, "KeyboardModeData should not be accessed before the current keyboardModeController has been activated!"

    .line 32
    .line 33
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 34
    .line 35
    .line 36
    return-void
.end method

.method public static q(Landroid/content/Context;IZ)Z
    .locals 3

    .line 1
    const/4 v0, 0x0

    .line 2
    if-eqz p1, :cond_1

    .line 3
    .line 4
    invoke-static {p0}, Lpvr;->g(Landroid/content/Context;)I

    .line 5
    .line 6
    .line 7
    move-result v1

    .line 8
    const/4 v2, 0x1

    .line 9
    if-eq v2, p2, :cond_0

    .line 10
    .line 11
    const p2, 0x7f0402c7

    .line 12
    .line 13
    .line 14
    goto :goto_0

    .line 15
    :cond_0
    const p2, 0x7f0402c6

    .line 16
    .line 17
    .line 18
    :goto_0
    invoke-static {p0, p2, v0}, Lslw;->g(Landroid/content/Context;II)I

    .line 19
    .line 20
    .line 21
    move-result p2

    .line 22
    shl-int/2addr p2, v2

    .line 23
    add-int/2addr v1, p2

    .line 24
    invoke-static {p0}, Lpnw;->f(Landroid/content/Context;)I

    .line 25
    .line 26
    .line 27
    move-result p2

    .line 28
    add-int/2addr v1, p2

    .line 29
    invoke-static {p0}, Lpnw;->d(Landroid/content/Context;)I

    .line 30
    .line 31
    .line 32
    move-result p0

    .line 33
    add-int/2addr v1, p0

    .line 34
    if-gt v1, p1, :cond_1

    .line 35
    .line 36
    move v0, v2

    .line 37
    :cond_1
    return v0
.end method

.method public static r(Landroid/content/Context;)Z
    .locals 1

    .line 1
    invoke-static {p0}, Lpvr;->t(Landroid/content/Context;)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    invoke-static {p0}, Lpvr;->s(Landroid/content/Context;)Z

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    if-nez p0, :cond_0

    .line 12
    .line 13
    const/4 p0, 0x0

    .line 14
    goto :goto_0

    .line 15
    :cond_0
    const/4 p0, 0x1

    .line 16
    :goto_0
    return p0
.end method

.method public static s(Landroid/content/Context;)Z
    .locals 5

    .line 1
    invoke-static {}, Loap;->a()Loam;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-static {p0}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    invoke-static {v0}, Lpvq;->a(Loam;)I

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    invoke-static {p0}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 14
    .line 15
    .line 16
    move-result-object v2

    .line 17
    const/4 v3, 0x0

    .line 18
    invoke-virtual {v2, v0, v3}, Lcgm;->l(II)I

    .line 19
    .line 20
    .line 21
    move-result v2

    .line 22
    const/4 v4, 0x1

    .line 23
    if-ne v2, v4, :cond_0

    .line 24
    .line 25
    invoke-virtual {p0, v0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    invoke-virtual {v1, p0}, Lqzm;->ao(Ljava/lang/String;)Z

    .line 30
    .line 31
    .line 32
    move-result p0

    .line 33
    if-eqz p0, :cond_0

    .line 34
    .line 35
    move v3, v4

    .line 36
    :cond_0
    return v3
.end method

.method public static t(Landroid/content/Context;)Z
    .locals 4

    .line 1
    invoke-static {}, Loap;->a()Loam;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-static {p0}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    invoke-static {v0}, Lpvq;->a(Loam;)I

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    const/4 v1, 0x0

    .line 14
    invoke-virtual {p0, v0, v1}, Lcgm;->l(II)I

    .line 15
    .line 16
    .line 17
    move-result v2

    .line 18
    const/4 v3, 0x1

    .line 19
    if-ne v2, v3, :cond_0

    .line 20
    .line 21
    invoke-virtual {p0, v0}, Lqzm;->ap(I)Z

    .line 22
    .line 23
    .line 24
    move-result p0

    .line 25
    if-eqz p0, :cond_0

    .line 26
    .line 27
    move v1, v3

    .line 28
    :cond_0
    return v1
.end method

.method public static u(I)Z
    .locals 1

    .line 1
    const/4 v0, 0x3

    .line 2
    if-eq p0, v0, :cond_0

    .line 3
    .line 4
    const/4 v0, 0x5

    .line 5
    if-eq p0, v0, :cond_0

    .line 6
    .line 7
    const/4 p0, 0x0

    .line 8
    goto :goto_0

    .line 9
    :cond_0
    const/4 p0, 0x1

    .line 10
    :goto_0
    return p0
.end method

.method public static v(Landroid/content/Context;)Z
    .locals 3

    .line 1
    sget-object v0, Loaq;->a:Lomh;

    .line 2
    .line 3
    invoke-static {}, Loap;->a()Loam;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-static {v0}, Loaq;->d(Loam;)Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    const/4 v1, 0x1

    .line 12
    if-nez v0, :cond_1

    .line 13
    .line 14
    invoke-static {}, Loap;->a()Loam;

    .line 15
    .line 16
    .line 17
    move-result-object v0

    .line 18
    sget-object v2, Loaq;->h:Lxaf;

    .line 19
    .line 20
    invoke-virtual {v2, v0}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 21
    .line 22
    .line 23
    move-result v0

    .line 24
    const/4 v2, 0x0

    .line 25
    if-nez v0, :cond_0

    .line 26
    .line 27
    invoke-virtual {p0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    const v0, 0x7f0500d7

    .line 32
    .line 33
    .line 34
    invoke-virtual {p0, v0}, Landroid/content/res/Resources;->getBoolean(I)Z

    .line 35
    .line 36
    .line 37
    move-result p0

    .line 38
    if-eqz p0, :cond_0

    .line 39
    .line 40
    invoke-static {}, Lriw;->f()Z

    .line 41
    .line 42
    .line 43
    move-result p0

    .line 44
    if-eqz p0, :cond_1

    .line 45
    .line 46
    :cond_0
    move v1, v2

    .line 47
    :cond_1
    return v1
.end method

.method public static w()Z
    .locals 4

    .line 1
    invoke-static {}, Loap;->a()Loam;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    sget-object v1, Loaq;->a:Lomh;

    .line 6
    .line 7
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object v1

    .line 11
    check-cast v1, Ljava/lang/Boolean;

    .line 12
    .line 13
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 14
    .line 15
    .line 16
    move-result v1

    .line 17
    const/4 v2, 0x1

    .line 18
    if-eqz v1, :cond_0

    .line 19
    .line 20
    sget-object v1, Loam;->g:Loam;

    .line 21
    .line 22
    if-eq v0, v1, :cond_2

    .line 23
    .line 24
    :cond_0
    invoke-static {v0}, Loaq;->d(Loam;)Z

    .line 25
    .line 26
    .line 27
    move-result v1

    .line 28
    if-nez v1, :cond_2

    .line 29
    .line 30
    sget-object v1, Loam;->a:Loam;

    .line 31
    .line 32
    const/4 v3, 0x0

    .line 33
    if-ne v0, v1, :cond_1

    .line 34
    .line 35
    invoke-static {}, Lriw;->f()Z

    .line 36
    .line 37
    .line 38
    move-result v0

    .line 39
    if-nez v0, :cond_2

    .line 40
    .line 41
    :cond_1
    move v2, v3

    .line 42
    :cond_2
    return v2
.end method

.method private static x(Landroid/content/Context;IZ)I
    .locals 2

    .line 1
    const/4 v0, 0x2

    .line 2
    const/4 v1, 0x0

    .line 3
    if-eq p1, v0, :cond_1

    .line 4
    .line 5
    invoke-static {p1}, Lpvr;->u(I)Z

    .line 6
    .line 7
    .line 8
    move-result p1

    .line 9
    if-nez p1, :cond_1

    .line 10
    .line 11
    invoke-static {p0}, Lpnw;->m(Landroid/content/Context;)I

    .line 12
    .line 13
    .line 14
    move-result p1

    .line 15
    const/4 v0, -0x1

    .line 16
    if-eq p1, v0, :cond_0

    .line 17
    .line 18
    move v1, p1

    .line 19
    goto :goto_0

    .line 20
    :cond_0
    if-nez p2, :cond_1

    .line 21
    .line 22
    sget-object p1, Lpvn;->f:Lomh;

    .line 23
    .line 24
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 25
    .line 26
    .line 27
    move-result-object p1

    .line 28
    check-cast p1, Ljava/lang/Double;

    .line 29
    .line 30
    invoke-virtual {p1}, Ljava/lang/Double;->floatValue()F

    .line 31
    .line 32
    .line 33
    move-result p1

    .line 34
    invoke-virtual {p0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 35
    .line 36
    .line 37
    move-result-object p0

    .line 38
    invoke-virtual {p0}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 39
    .line 40
    .line 41
    move-result-object p0

    .line 42
    const/4 p2, 0x4

    .line 43
    invoke-static {p2, p1, p0}, Landroid/util/TypedValue;->applyDimension(IFLandroid/util/DisplayMetrics;)F

    .line 44
    .line 45
    .line 46
    move-result p0

    .line 47
    float-to-int v1, p0

    .line 48
    :cond_1
    :goto_0
    return v1
.end method
