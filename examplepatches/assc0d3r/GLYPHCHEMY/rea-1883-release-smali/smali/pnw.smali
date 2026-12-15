.class public final Lpnw;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lxhg;

.field public static final b:Lomh;

.field public static final c:Lomh;

.field public static final d:Lomh;

.field public static final e:Lomh;

.field public static final f:Lomh;

.field public static final g:Lomh;

.field static final h:Lomh;

.field static final i:Lomh;

.field static final j:Lomh;

.field static final k:Lomh;

.field static final l:Lomh;

.field static final m:Lomh;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/keyboard/KeyboardPaddings"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lpnw;->a:Lxhg;

    .line 8
    .line 9
    const-string v0, "ro.com.google.ime.kb_pad_port_l"

    .line 10
    .line 11
    const-string v1, "config_keyboard_left_padding_portrait"

    .line 12
    .line 13
    const-string v2, ""

    .line 14
    .line 15
    invoke-static {v1, v2, v0}, Lomk;->f(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Lomh;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    sput-object v0, Lpnw;->b:Lomh;

    .line 20
    .line 21
    const-string v0, "config_keyboard_right_padding_portrait"

    .line 22
    .line 23
    const-string v1, "ro.com.google.ime.kb_pad_port_r"

    .line 24
    .line 25
    invoke-static {v0, v2, v1}, Lomk;->f(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Lomh;

    .line 26
    .line 27
    .line 28
    move-result-object v0

    .line 29
    sput-object v0, Lpnw;->c:Lomh;

    .line 30
    .line 31
    const-string v0, "config_keyboard_bottom_padding_portrait"

    .line 32
    .line 33
    const-string v1, "ro.com.google.ime.kb_pad_port_b"

    .line 34
    .line 35
    invoke-static {v0, v2, v1}, Lomk;->f(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Lomh;

    .line 36
    .line 37
    .line 38
    move-result-object v0

    .line 39
    sput-object v0, Lpnw;->d:Lomh;

    .line 40
    .line 41
    const-string v0, "config_keyboard_left_padding_landscape"

    .line 42
    .line 43
    const-string v1, "ro.com.google.ime.kb_pad_land_l"

    .line 44
    .line 45
    invoke-static {v0, v2, v1}, Lomk;->f(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Lomh;

    .line 46
    .line 47
    .line 48
    move-result-object v0

    .line 49
    sput-object v0, Lpnw;->e:Lomh;

    .line 50
    .line 51
    const-string v0, "config_keyboard_right_padding_landscape"

    .line 52
    .line 53
    const-string v1, "ro.com.google.ime.kb_pad_land_r"

    .line 54
    .line 55
    invoke-static {v0, v2, v1}, Lomk;->f(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Lomh;

    .line 56
    .line 57
    .line 58
    move-result-object v0

    .line 59
    sput-object v0, Lpnw;->f:Lomh;

    .line 60
    .line 61
    const-string v0, "config_keyboard_bottom_padding_landscape"

    .line 62
    .line 63
    const-string v1, "ro.com.google.ime.kb_pad_land_b"

    .line 64
    .line 65
    invoke-static {v0, v2, v1}, Lomk;->f(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Lomh;

    .line 66
    .line 67
    .line 68
    move-result-object v0

    .line 69
    sput-object v0, Lpnw;->g:Lomh;

    .line 70
    .line 71
    const-string v0, "config_keyboard_left_padding_foldable_portrait"

    .line 72
    .line 73
    const-string v1, "ro.com.google.ime.kbp_fport_l"

    .line 74
    .line 75
    invoke-static {v0, v2, v1}, Lomk;->f(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Lomh;

    .line 76
    .line 77
    .line 78
    move-result-object v0

    .line 79
    sput-object v0, Lpnw;->h:Lomh;

    .line 80
    .line 81
    const-string v0, "config_keyboard_right_padding_foldable_portrait"

    .line 82
    .line 83
    const-string v1, "ro.com.google.ime.kbp_fport_r"

    .line 84
    .line 85
    invoke-static {v0, v2, v1}, Lomk;->f(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Lomh;

    .line 86
    .line 87
    .line 88
    move-result-object v0

    .line 89
    sput-object v0, Lpnw;->i:Lomh;

    .line 90
    .line 91
    const-string v0, "config_keyboard_bottom_padding_foldable_portrait"

    .line 92
    .line 93
    const-string v1, "ro.com.google.ime.kbp_fport_b"

    .line 94
    .line 95
    invoke-static {v0, v2, v1}, Lomk;->f(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Lomh;

    .line 96
    .line 97
    .line 98
    move-result-object v0

    .line 99
    sput-object v0, Lpnw;->j:Lomh;

    .line 100
    .line 101
    const-string v0, "config_keyboard_left_padding_foldable_landscape"

    .line 102
    .line 103
    const-string v1, "ro.com.google.ime.kbp_fland_l"

    .line 104
    .line 105
    invoke-static {v0, v2, v1}, Lomk;->f(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Lomh;

    .line 106
    .line 107
    .line 108
    move-result-object v0

    .line 109
    sput-object v0, Lpnw;->k:Lomh;

    .line 110
    .line 111
    const-string v0, "config_keyboard_right_padding_foldable_landscape"

    .line 112
    .line 113
    const-string v1, "ro.com.google.ime.kbp_fland_r"

    .line 114
    .line 115
    invoke-static {v0, v2, v1}, Lomk;->f(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Lomh;

    .line 116
    .line 117
    .line 118
    move-result-object v0

    .line 119
    sput-object v0, Lpnw;->l:Lomh;

    .line 120
    .line 121
    const-string v0, "config_keyboard_bottom_padding_foldable_landscape"

    .line 122
    .line 123
    const-string v1, "ro.com.google.ime.kbp_fland_b"

    .line 124
    .line 125
    invoke-static {v0, v2, v1}, Lomk;->f(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Lomh;

    .line 126
    .line 127
    .line 128
    move-result-object v0

    .line 129
    sput-object v0, Lpnw;->m:Lomh;

    .line 130
    .line 131
    return-void
.end method

.method public static a(Landroid/content/Context;)I
    .locals 2

    .line 1
    invoke-static {}, Lpnw;->k()Z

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
    invoke-static {p0}, Lpnw;->g(Landroid/content/Context;)Landroid/view/DisplayCutout;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    if-eqz p0, :cond_0

    .line 13
    .line 14
    invoke-static {p0}, Lfe$$ExternalSyntheticApiModelOutline0;->m$4(Landroid/view/DisplayCutout;)I

    .line 15
    .line 16
    .line 17
    move-result p0

    .line 18
    invoke-static {}, Ltsh;->a()I

    .line 19
    .line 20
    .line 21
    move-result v0

    .line 22
    sub-int/2addr p0, v0

    .line 23
    invoke-static {v1, p0}, Ljava/lang/Math;->max(II)I

    .line 24
    .line 25
    .line 26
    move-result v1

    .line 27
    :cond_0
    return v1
.end method

.method public static b(Lomh;Landroid/content/Context;I)I
    .locals 9

    .line 1
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    move-object v2, p0

    .line 6
    check-cast v2, Ljava/lang/String;

    .line 7
    .line 8
    invoke-virtual {v2}, Ljava/lang/String;->isEmpty()Z

    .line 9
    .line 10
    .line 11
    move-result p0

    .line 12
    const/high16 v8, -0x40800000    # -1.0f

    .line 13
    .line 14
    if-nez p0, :cond_0

    .line 15
    .line 16
    :try_start_0
    invoke-static {v2}, Ljava/lang/Float;->parseFloat(Ljava/lang/String;)F

    .line 17
    .line 18
    .line 19
    move-result v8
    :try_end_0
    .catch Ljava/lang/NumberFormatException; {:try_start_0 .. :try_end_0} :catch_0

    .line 20
    goto :goto_0

    .line 21
    :catch_0
    move-exception v0

    .line 22
    move-object v7, v0

    .line 23
    sget-object p0, Lpnw;->a:Lxhg;

    .line 24
    .line 25
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 26
    .line 27
    .line 28
    move-result-object v0

    .line 29
    const/16 v5, 0xd6

    .line 30
    .line 31
    const-string v6, "KeyboardPaddings.java"

    .line 32
    .line 33
    const-string v1, "fail to parse %s"

    .line 34
    .line 35
    const-string v3, "com/google/android/libraries/inputmethod/keyboard/KeyboardPaddings"

    .line 36
    .line 37
    const-string v4, "getConfigPadding"

    .line 38
    .line 39
    invoke-static/range {v0 .. v7}, La;->cl(Lxhu;Ljava/lang/String;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 40
    .line 41
    .line 42
    :cond_0
    :goto_0
    const/4 p0, 0x0

    .line 43
    cmpg-float p0, v8, p0

    .line 44
    .line 45
    if-ltz p0, :cond_1

    .line 46
    .line 47
    invoke-virtual {p1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 48
    .line 49
    .line 50
    move-result-object p0

    .line 51
    invoke-virtual {p0}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 52
    .line 53
    .line 54
    move-result-object p0

    .line 55
    const/4 p1, 0x1

    .line 56
    invoke-static {p1, v8, p0}, Landroid/util/TypedValue;->applyDimension(IFLandroid/util/DisplayMetrics;)F

    .line 57
    .line 58
    .line 59
    move-result p0

    .line 60
    float-to-int p2, p0

    .line 61
    :cond_1
    return p2
.end method

.method public static c(Landroid/content/Context;)I
    .locals 2

    .line 1
    invoke-static {p0}, Lpnw;->l(Landroid/content/Context;)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-static {p0}, Lpnw;->n(Landroid/content/Context;)I

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    goto :goto_0

    .line 12
    :cond_0
    invoke-static {}, Lpnw;->k()Z

    .line 13
    .line 14
    .line 15
    move-result v0

    .line 16
    const/4 v1, 0x0

    .line 17
    if-eqz v0, :cond_1

    .line 18
    .line 19
    invoke-static {p0}, Lpnw;->g(Landroid/content/Context;)Landroid/view/DisplayCutout;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    if-eqz p0, :cond_1

    .line 24
    .line 25
    invoke-static {p0}, Lfe$$ExternalSyntheticApiModelOutline0;->m$1(Landroid/view/DisplayCutout;)I

    .line 26
    .line 27
    .line 28
    move-result p0

    .line 29
    goto :goto_0

    .line 30
    :cond_1
    move p0, v1

    .line 31
    :goto_0
    return p0
.end method

.method public static d(Landroid/content/Context;)I
    .locals 2

    .line 1
    invoke-static {}, Lpnw;->i()Lomh;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const/4 v1, 0x0

    .line 6
    invoke-static {v0, p0, v1}, Lpnw;->b(Lomh;Landroid/content/Context;I)I

    .line 7
    .line 8
    .line 9
    move-result v0

    .line 10
    invoke-static {p0}, Lpnw;->c(Landroid/content/Context;)I

    .line 11
    .line 12
    .line 13
    move-result p0

    .line 14
    invoke-static {v0, p0}, Ljava/lang/Math;->max(II)I

    .line 15
    .line 16
    .line 17
    move-result p0

    .line 18
    return p0
.end method

.method public static e(Landroid/content/Context;)I
    .locals 2

    .line 1
    invoke-static {p0}, Lpnw;->l(Landroid/content/Context;)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-static {p0}, Lpnw;->n(Landroid/content/Context;)I

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    goto :goto_0

    .line 12
    :cond_0
    invoke-static {}, Lpnw;->k()Z

    .line 13
    .line 14
    .line 15
    move-result v0

    .line 16
    const/4 v1, 0x0

    .line 17
    if-eqz v0, :cond_1

    .line 18
    .line 19
    invoke-static {p0}, Lpnw;->g(Landroid/content/Context;)Landroid/view/DisplayCutout;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    if-eqz p0, :cond_1

    .line 24
    .line 25
    invoke-static {p0}, Lfe$$ExternalSyntheticApiModelOutline0;->m$3(Landroid/view/DisplayCutout;)I

    .line 26
    .line 27
    .line 28
    move-result p0

    .line 29
    goto :goto_0

    .line 30
    :cond_1
    move p0, v1

    .line 31
    :goto_0
    return p0
.end method

.method public static f(Landroid/content/Context;)I
    .locals 2

    .line 1
    invoke-static {}, Lpnw;->j()Lomh;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const/4 v1, 0x0

    .line 6
    invoke-static {v0, p0, v1}, Lpnw;->b(Lomh;Landroid/content/Context;I)I

    .line 7
    .line 8
    .line 9
    move-result v0

    .line 10
    invoke-static {p0}, Lpnw;->e(Landroid/content/Context;)I

    .line 11
    .line 12
    .line 13
    move-result p0

    .line 14
    invoke-static {v0, p0}, Ljava/lang/Math;->max(II)I

    .line 15
    .line 16
    .line 17
    move-result p0

    .line 18
    return p0
.end method

.method public static g(Landroid/content/Context;)Landroid/view/DisplayCutout;
    .locals 0

    .line 1
    invoke-static {p0}, Lnig;->d(Landroid/content/Context;)Landroid/view/Display;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    invoke-static {p0}, Ley$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/Display;)Landroid/view/DisplayCutout;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    goto :goto_0

    .line 12
    :cond_0
    const/4 p0, 0x0

    .line 13
    :goto_0
    return-object p0
.end method

.method public static h()Lomh;
    .locals 1

    .line 1
    invoke-static {}, Loaq;->b()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_1

    .line 6
    .line 7
    invoke-static {}, Lriw;->f()Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-eqz v0, :cond_0

    .line 12
    .line 13
    sget-object v0, Lpnw;->m:Lomh;

    .line 14
    .line 15
    goto :goto_0

    .line 16
    :cond_0
    sget-object v0, Lpnw;->j:Lomh;

    .line 17
    .line 18
    goto :goto_0

    .line 19
    :cond_1
    invoke-static {}, Lriw;->f()Z

    .line 20
    .line 21
    .line 22
    move-result v0

    .line 23
    if-eqz v0, :cond_2

    .line 24
    .line 25
    sget-object v0, Lpnw;->g:Lomh;

    .line 26
    .line 27
    goto :goto_0

    .line 28
    :cond_2
    sget-object v0, Lpnw;->d:Lomh;

    .line 29
    .line 30
    :goto_0
    return-object v0
.end method

.method public static i()Lomh;
    .locals 1

    .line 1
    invoke-static {}, Loaq;->b()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_1

    .line 6
    .line 7
    invoke-static {}, Lriw;->f()Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-eqz v0, :cond_0

    .line 12
    .line 13
    sget-object v0, Lpnw;->k:Lomh;

    .line 14
    .line 15
    goto :goto_0

    .line 16
    :cond_0
    sget-object v0, Lpnw;->h:Lomh;

    .line 17
    .line 18
    goto :goto_0

    .line 19
    :cond_1
    invoke-static {}, Lriw;->f()Z

    .line 20
    .line 21
    .line 22
    move-result v0

    .line 23
    if-eqz v0, :cond_2

    .line 24
    .line 25
    sget-object v0, Lpnw;->e:Lomh;

    .line 26
    .line 27
    goto :goto_0

    .line 28
    :cond_2
    sget-object v0, Lpnw;->b:Lomh;

    .line 29
    .line 30
    :goto_0
    return-object v0
.end method

.method public static j()Lomh;
    .locals 1

    .line 1
    invoke-static {}, Loaq;->b()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_1

    .line 6
    .line 7
    invoke-static {}, Lriw;->f()Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-eqz v0, :cond_0

    .line 12
    .line 13
    sget-object v0, Lpnw;->l:Lomh;

    .line 14
    .line 15
    goto :goto_0

    .line 16
    :cond_0
    sget-object v0, Lpnw;->i:Lomh;

    .line 17
    .line 18
    goto :goto_0

    .line 19
    :cond_1
    invoke-static {}, Lriw;->f()Z

    .line 20
    .line 21
    .line 22
    move-result v0

    .line 23
    if-eqz v0, :cond_2

    .line 24
    .line 25
    sget-object v0, Lpnw;->f:Lomh;

    .line 26
    .line 27
    goto :goto_0

    .line 28
    :cond_2
    sget-object v0, Lpnw;->c:Lomh;

    .line 29
    .line 30
    :goto_0
    return-object v0
.end method

.method public static k()Z
    .locals 2

    .line 1
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 2
    .line 3
    const/16 v1, 0x23

    .line 4
    .line 5
    if-lt v0, v1, :cond_0

    .line 6
    .line 7
    sget-object v0, Lobc;->c:Lomh;

    .line 8
    .line 9
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    check-cast v0, Ljava/lang/Boolean;

    .line 14
    .line 15
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 16
    .line 17
    .line 18
    move-result v0

    .line 19
    if-eqz v0, :cond_0

    .line 20
    .line 21
    sget-object v0, Lobh;->a:Lqpc;

    .line 22
    .line 23
    invoke-static {v0}, Lqpg;->f(Lqpc;)Z

    .line 24
    .line 25
    .line 26
    move-result v0

    .line 27
    if-eqz v0, :cond_0

    .line 28
    .line 29
    const/4 v0, 0x1

    .line 30
    goto :goto_0

    .line 31
    :cond_0
    const/4 v0, 0x0

    .line 32
    :goto_0
    return v0
.end method

.method public static l(Landroid/content/Context;)Z
    .locals 5

    .line 1
    invoke-static {}, Lpnw;->k()Z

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
    invoke-static {p0}, Lpnw;->g(Landroid/content/Context;)Landroid/view/DisplayCutout;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    if-eqz v0, :cond_0

    .line 13
    .line 14
    invoke-virtual {p0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 15
    .line 16
    .line 17
    move-result-object v2

    .line 18
    invoke-virtual {v2}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 19
    .line 20
    .line 21
    move-result-object v2

    .line 22
    iget v2, v2, Landroid/util/DisplayMetrics;->widthPixels:I

    .line 23
    .line 24
    sget v3, Lslw;->a:I

    .line 25
    .line 26
    invoke-virtual {p0}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 27
    .line 28
    .line 29
    move-result-object v3

    .line 30
    invoke-virtual {p0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 31
    .line 32
    .line 33
    move-result-object p0

    .line 34
    invoke-virtual {p0}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 35
    .line 36
    .line 37
    move-result-object p0

    .line 38
    const v4, 0x7f040208

    .line 39
    .line 40
    .line 41
    invoke-static {v3, p0, v4, v1}, Lslw;->h(Landroid/content/res/Resources$Theme;Landroid/util/DisplayMetrics;II)I

    .line 42
    .line 43
    .line 44
    move-result p0

    .line 45
    invoke-static {v0}, Lfe$$ExternalSyntheticApiModelOutline0;->m$1(Landroid/view/DisplayCutout;)I

    .line 46
    .line 47
    .line 48
    move-result v3

    .line 49
    invoke-static {v0}, Lfe$$ExternalSyntheticApiModelOutline0;->m$3(Landroid/view/DisplayCutout;)I

    .line 50
    .line 51
    .line 52
    move-result v0

    .line 53
    invoke-static {v3, v0}, Ljava/lang/Math;->max(II)I

    .line 54
    .line 55
    .line 56
    move-result v0

    .line 57
    const/4 v3, 0x1

    .line 58
    shl-int/2addr v0, v3

    .line 59
    sub-int/2addr v2, v0

    .line 60
    if-lt v2, p0, :cond_0

    .line 61
    .line 62
    move v1, v3

    .line 63
    :cond_0
    return v1
.end method

.method public static m(Landroid/content/Context;)I
    .locals 2

    .line 1
    invoke-static {}, Lpnw;->h()Lomh;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const/4 v1, -0x1

    .line 6
    invoke-static {v0, p0, v1}, Lpnw;->b(Lomh;Landroid/content/Context;I)I

    .line 7
    .line 8
    .line 9
    move-result v0

    .line 10
    invoke-static {p0}, Lpnw;->a(Landroid/content/Context;)I

    .line 11
    .line 12
    .line 13
    move-result p0

    .line 14
    if-lez p0, :cond_0

    .line 15
    .line 16
    invoke-static {v0, p0}, Ljava/lang/Math;->max(II)I

    .line 17
    .line 18
    .line 19
    move-result v0

    .line 20
    :cond_0
    return v0
.end method

.method private static n(Landroid/content/Context;)I
    .locals 1

    .line 1
    invoke-static {}, Lpnw;->k()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-static {p0}, Lpnw;->g(Landroid/content/Context;)Landroid/view/DisplayCutout;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    if-eqz p0, :cond_0

    .line 12
    .line 13
    invoke-static {p0}, Lfe$$ExternalSyntheticApiModelOutline0;->m$1(Landroid/view/DisplayCutout;)I

    .line 14
    .line 15
    .line 16
    move-result v0

    .line 17
    invoke-static {p0}, Lfe$$ExternalSyntheticApiModelOutline0;->m$3(Landroid/view/DisplayCutout;)I

    .line 18
    .line 19
    .line 20
    move-result p0

    .line 21
    invoke-static {v0, p0}, Ljava/lang/Math;->max(II)I

    .line 22
    .line 23
    .line 24
    move-result p0

    .line 25
    goto :goto_0

    .line 26
    :cond_0
    const/4 p0, 0x0

    .line 27
    :goto_0
    return p0
.end method
