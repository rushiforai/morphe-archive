.class public Leva;
.super Lpki;
.source "PG"

# interfaces
.implements Lrjs;
.implements Lpss;
.implements Lrvw;


# static fields
.field public static final a:Lona;

.field private static final ab:Lxhg;

.field private static final ac:Lomh;

.field private static final ad:Lomh;

.field private static final ae:Lomh;

.field private static final af:Lxyw;

.field public static final b:Lomh;

.field public static final c:Lomh;


# instance fields
.field private final ag:Lrfe;

.field private ah:Landroid/view/inputmethod/EditorInfo;

.field private ai:Lqxi;

.field private aj:Lrjr;

.field private ak:Loku;

.field private final al:Lqpd;

.field private final am:Lrvz;

.field private final an:Z

.field private ao:Z

.field private final ap:Lpkn;

.field private aq:Z

.field private ar:Ljava/util/concurrent/Future;

.field private as:I

.field private at:F

.field private au:Z

.field private av:Z

.field private aw:Lpmq;

.field private ax:Lpmq;


# direct methods
.method static constructor <clinit>()V
    .locals 6

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/latin/LatinInputMethodServiceBase"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Leva;->ab:Lxhg;

    .line 8
    .line 9
    const-string v0, "adjust_display_density_list"

    .line 10
    .line 11
    sget-object v1, Lnhy;->a:Lnhy;

    .line 12
    .line 13
    invoke-static {v0, v1}, Lomk;->h(Ljava/lang/String;Laayi;)Lona;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    sput-object v0, Leva;->a:Lona;

    .line 18
    .line 19
    const-string v0, "adjust_density_dpi"

    .line 20
    .line 21
    const-wide/16 v1, -0x1

    .line 22
    .line 23
    invoke-static {v0, v1, v2}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    sput-object v0, Leva;->b:Lomh;

    .line 28
    .line 29
    const-string v0, "send_back_to_app_in_toolbar"

    .line 30
    .line 31
    const/4 v1, 0x1

    .line 32
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 33
    .line 34
    .line 35
    move-result-object v0

    .line 36
    sput-object v0, Leva;->ac:Lomh;

    .line 37
    .line 38
    const-string v0, "disable_inline_suggestions"

    .line 39
    .line 40
    const/4 v2, 0x0

    .line 41
    invoke-static {v0, v2}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 42
    .line 43
    .line 44
    move-result-object v0

    .line 45
    sput-object v0, Leva;->ad:Lomh;

    .line 46
    .line 47
    const-string v0, "config_force_full_screen_mode"

    .line 48
    .line 49
    invoke-static {v0, v2}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 50
    .line 51
    .line 52
    move-result-object v0

    .line 53
    sput-object v0, Leva;->ae:Lomh;

    .line 54
    .line 55
    const-string v0, "handle_dummy_ic_allowlist"

    .line 56
    .line 57
    const-string v3, "*"

    .line 58
    .line 59
    invoke-static {v0, v3}, Lomk;->e(Ljava/lang/String;Ljava/lang/String;)Lomh;

    .line 60
    .line 61
    .line 62
    move-result-object v0

    .line 63
    sput-object v0, Leva;->c:Lomh;

    .line 64
    .line 65
    const/16 v0, 0x8

    .line 66
    .line 67
    new-array v3, v0, [I

    .line 68
    .line 69
    fill-array-data v3, :array_0

    .line 70
    .line 71
    .line 72
    sget-object v4, Lxyw;->a:Lxyw;

    .line 73
    .line 74
    const/16 v4, 0x9

    .line 75
    .line 76
    new-array v4, v4, [I

    .line 77
    .line 78
    const v5, 0x7f140958

    .line 79
    .line 80
    .line 81
    aput v5, v4, v2

    .line 82
    .line 83
    invoke-static {v3, v2, v4, v1, v0}, Ljava/lang/System;->arraycopy(Ljava/lang/Object;ILjava/lang/Object;II)V

    .line 84
    .line 85
    .line 86
    new-instance v0, Lxyw;

    .line 87
    .line 88
    invoke-direct {v0, v4}, Lxyw;-><init>([I)V

    .line 89
    .line 90
    .line 91
    sput-object v0, Leva;->af:Lxyw;

    .line 92
    .line 93
    return-void

    .line 94
    nop

    .line 95
    :array_0
    .array-data 4
        0x7f140962
        0x7f140960
        0x7f1409ff
        0x7f140aa8
        0x7f1409d3
        0x7f14093a
        0x7f14095f
        0x7f140973
    .end array-data
.end method

.method public constructor <init>()V
    .locals 6

    .line 1
    invoke-direct {p0}, Lpki;-><init>()V

    .line 2
    .line 3
    .line 4
    sget-object v0, Leva;->c:Lomh;

    .line 5
    .line 6
    sget-object v1, Lrfk;->a:Lrfk;

    .line 7
    .line 8
    new-instance v2, Lrfe;

    .line 9
    .line 10
    new-instance v3, Lwrt;

    .line 11
    .line 12
    invoke-virtual {v0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 13
    .line 14
    .line 15
    invoke-direct {v3, v0}, Lwrt;-><init>(Ljava/lang/Object;)V

    .line 16
    .line 17
    .line 18
    const/4 v0, 0x2

    .line 19
    invoke-direct {v2, v3, v1, v0}, Lrfh;-><init>(Lwrk;Lrfk;I)V

    .line 20
    .line 21
    .line 22
    invoke-virtual {v2}, Lrfh;->j()V

    .line 23
    .line 24
    .line 25
    iput-object v2, p0, Leva;->ag:Lrfe;

    .line 26
    .line 27
    new-instance v0, Leux;

    .line 28
    .line 29
    const/4 v1, 0x1

    .line 30
    invoke-direct {v0, v1}, Leux;-><init>(I)V

    .line 31
    .line 32
    .line 33
    new-instance v2, Leux;

    .line 34
    .line 35
    const/4 v3, 0x0

    .line 36
    invoke-direct {v2, v3}, Leux;-><init>(I)V

    .line 37
    .line 38
    .line 39
    sget-object v4, Lrjk;->a:Lqpc;

    .line 40
    .line 41
    invoke-virtual {v4}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 42
    .line 43
    .line 44
    move-result-object v4

    .line 45
    sget-object v5, Lqpg;->a:Ljava/util/Map;

    .line 46
    .line 47
    new-instance v5, Lqpf;

    .line 48
    .line 49
    invoke-direct {v5, v3, v0, v2, v4}, Lqpf;-><init>(ZLjava/lang/Runnable;Ljava/lang/Runnable;Ljava/lang/Class;)V

    .line 50
    .line 51
    .line 52
    iput-object v5, p0, Leva;->al:Lqpd;

    .line 53
    .line 54
    new-instance v0, Lrvz;

    .line 55
    .line 56
    invoke-direct {v0, p0}, Lrvz;-><init>(Lrvw;)V

    .line 57
    .line 58
    .line 59
    iput-object v0, p0, Leva;->am:Lrvz;

    .line 60
    .line 61
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 62
    .line 63
    const/16 v2, 0x24

    .line 64
    .line 65
    if-lt v0, v2, :cond_0

    .line 66
    .line 67
    move v3, v1

    .line 68
    :cond_0
    iput-boolean v3, p0, Leva;->an:Z

    .line 69
    .line 70
    new-instance v0, Lpkn;

    .line 71
    .line 72
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 73
    .line 74
    .line 75
    iput-object v0, p0, Leva;->ap:Lpkn;

    .line 76
    .line 77
    iput v1, p0, Leva;->as:I

    .line 78
    .line 79
    const/high16 v0, 0x3f800000    # 1.0f

    .line 80
    .line 81
    iput v0, p0, Leva;->at:F

    .line 82
    .line 83
    return-void
.end method

.method private final aG(Landroid/content/res/Configuration;I)Landroid/content/Context;
    .locals 3

    .line 1
    iget v0, p1, Landroid/content/res/Configuration;->densityDpi:I

    .line 2
    .line 3
    if-ne v0, p2, :cond_0

    .line 4
    .line 5
    const/4 p0, 0x0

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    new-instance v0, Landroid/content/res/Configuration;

    .line 8
    .line 9
    invoke-direct {v0, p1}, Landroid/content/res/Configuration;-><init>(Landroid/content/res/Configuration;)V

    .line 10
    .line 11
    .line 12
    iput p2, v0, Landroid/content/res/Configuration;->densityDpi:I

    .line 13
    .line 14
    iget v1, p1, Landroid/content/res/Configuration;->screenWidthDp:I

    .line 15
    .line 16
    iget v2, p1, Landroid/content/res/Configuration;->densityDpi:I

    .line 17
    .line 18
    mul-int/2addr v1, v2

    .line 19
    div-int/2addr v1, p2

    .line 20
    iput v1, v0, Landroid/content/res/Configuration;->screenWidthDp:I

    .line 21
    .line 22
    iget v1, p1, Landroid/content/res/Configuration;->screenHeightDp:I

    .line 23
    .line 24
    iget v2, p1, Landroid/content/res/Configuration;->densityDpi:I

    .line 25
    .line 26
    mul-int/2addr v1, v2

    .line 27
    div-int/2addr v1, p2

    .line 28
    iput v1, v0, Landroid/content/res/Configuration;->screenHeightDp:I

    .line 29
    .line 30
    iget v1, p1, Landroid/content/res/Configuration;->smallestScreenWidthDp:I

    .line 31
    .line 32
    iget p1, p1, Landroid/content/res/Configuration;->densityDpi:I

    .line 33
    .line 34
    mul-int/2addr v1, p1

    .line 35
    div-int/2addr v1, p2

    .line 36
    iput v1, v0, Landroid/content/res/Configuration;->smallestScreenWidthDp:I

    .line 37
    .line 38
    invoke-static {p0, v0}, Lslj;->b(Landroid/content/Context;Landroid/content/res/Configuration;)Landroid/content/Context;

    .line 39
    .line 40
    .line 41
    move-result-object p0

    .line 42
    :goto_0
    return-object p0
.end method

.method private final aH()Ljava/lang/String;
    .locals 0

    .line 1
    invoke-virtual {p0}, Lpki;->dM()Lrrc;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    if-nez p0, :cond_0

    .line 6
    .line 7
    const-string p0, ""

    .line 8
    .line 9
    goto :goto_0

    .line 10
    :cond_0
    check-cast p0, Lrvr;

    .line 11
    .line 12
    iget-object p0, p0, Lrvr;->c:Ljava/lang/String;

    .line 13
    .line 14
    :goto_0
    return-object p0
.end method

.method private final aI()V
    .locals 2

    .line 1
    iget-object v0, p0, Leva;->ar:Ljava/util/concurrent/Future;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    invoke-interface {v0, v1}, Ljava/util/concurrent/Future;->cancel(Z)Z

    .line 7
    .line 8
    .line 9
    const/4 v0, 0x0

    .line 10
    iput-object v0, p0, Leva;->ar:Ljava/util/concurrent/Future;

    .line 11
    .line 12
    :cond_0
    return-void
.end method

.method private final aJ()V
    .locals 2

    .line 1
    iget-object v0, p0, Leva;->ah:Landroid/view/inputmethod/EditorInfo;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    const/4 v1, 0x3

    .line 6
    invoke-static {v0, v1}, Leva;->aP(Landroid/view/inputmethod/EditorInfo;I)V

    .line 7
    .line 8
    .line 9
    const/4 v0, 0x0

    .line 10
    iput-object v0, p0, Leva;->ah:Landroid/view/inputmethod/EditorInfo;

    .line 11
    .line 12
    :cond_0
    return-void
.end method

.method private final aK(Landroid/view/View;)V
    .locals 3

    .line 1
    iget-object v0, p0, Leva;->ax:Lpmq;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    iget-object v2, p0, Leva;->aw:Lpmq;

    .line 7
    .line 8
    if-eq v0, v2, :cond_0

    .line 9
    .line 10
    const/4 v1, 0x0

    .line 11
    :cond_0
    new-instance v0, Leuz;

    .line 12
    .line 13
    invoke-direct {v0, p1}, Leuz;-><init>(Landroid/view/View;)V

    .line 14
    .line 15
    .line 16
    iput-object v0, p0, Leva;->aw:Lpmq;

    .line 17
    .line 18
    const/4 p1, 0x4

    .line 19
    invoke-virtual {v0, p1}, Lpmq;->f(I)V

    .line 20
    .line 21
    .line 22
    if-eqz v1, :cond_1

    .line 23
    .line 24
    iget-object p1, p0, Leva;->aw:Lpmq;

    .line 25
    .line 26
    invoke-virtual {p0, p1}, Leva;->O(Lpmq;)V

    .line 27
    .line 28
    .line 29
    :cond_1
    iget-object p1, p0, Leva;->ap:Lpkn;

    .line 30
    .line 31
    iget-object p0, p0, Leva;->aw:Lpmq;

    .line 32
    .line 33
    invoke-virtual {p1, p0}, Lpkn;->c(Lpmq;)V

    .line 34
    .line 35
    .line 36
    return-void
.end method

.method private final aL()V
    .locals 2

    .line 1
    iget-object v0, p0, Leva;->aj:Lrjr;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    invoke-static {p0}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->getInstance(Landroid/content/Context;)Lcom/google/android/libraries/inputmethod/module/ModuleManager;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    const-class v1, Lrjr;

    .line 10
    .line 11
    invoke-virtual {v0, v1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->b(Ljava/lang/Class;)Lqkk;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    check-cast v0, Lrjr;

    .line 16
    .line 17
    iput-object v0, p0, Leva;->aj:Lrjr;

    .line 18
    .line 19
    if-eqz v0, :cond_0

    .line 20
    .line 21
    invoke-interface {v0, p0}, Lrjr;->x(Lrjs;)V

    .line 22
    .line 23
    .line 24
    :cond_0
    return-void
.end method

.method private final aM()V
    .locals 7

    .line 1
    iget-object v0, p0, Lpki;->k:Lcom/google/android/libraries/inputmethod/inputview/InputView;

    .line 2
    .line 3
    const-string v1, "updateInputViewCoverNavigation"

    .line 4
    .line 5
    const-string v2, "com/google/android/apps/inputmethod/latin/LatinInputMethodServiceBase"

    .line 6
    .line 7
    const-string v3, "LatinInputMethodServiceBase.java"

    .line 8
    .line 9
    if-eqz v0, :cond_4

    .line 10
    .line 11
    invoke-static {}, Ltsh;->x()Ltsh;

    .line 12
    .line 13
    .line 14
    move-result-object v4

    .line 15
    iget-object v4, v4, Ltsh;->c:Landroid/graphics/Rect;

    .line 16
    .line 17
    iget v4, v4, Landroid/graphics/Rect;->bottom:I

    .line 18
    .line 19
    sget-object v5, Leva;->ab:Lxhg;

    .line 20
    .line 21
    invoke-virtual {v5}, Lxgw;->b()Lxhu;

    .line 22
    .line 23
    .line 24
    move-result-object v5

    .line 25
    check-cast v5, Lxhd;

    .line 26
    .line 27
    const/16 v6, 0x15b

    .line 28
    .line 29
    invoke-interface {v5, v2, v1, v6, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 30
    .line 31
    .line 32
    move-result-object v1

    .line 33
    check-cast v1, Lxhd;

    .line 34
    .line 35
    iget-boolean v2, p0, Leva;->ao:Z

    .line 36
    .line 37
    const-string v3, "Update input view padding, isNavbarOverInputWindow=%b, bottom inset=%d"

    .line 38
    .line 39
    invoke-interface {v1, v3, v2, v4}, Lxhd;->K(Ljava/lang/String;ZI)V

    .line 40
    .line 41
    .line 42
    iget-boolean p0, p0, Leva;->ao:Z

    .line 43
    .line 44
    const/4 v1, 0x0

    .line 45
    const/4 v2, 0x1

    .line 46
    if-eq v2, p0, :cond_0

    .line 47
    .line 48
    move v4, v1

    .line 49
    :cond_0
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/inputview/InputView;->getPaddingBottom()I

    .line 50
    .line 51
    .line 52
    move-result p0

    .line 53
    if-eq v4, p0, :cond_5

    .line 54
    .line 55
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/inputview/InputView;->isInLayout()Z

    .line 56
    .line 57
    .line 58
    move-result p0

    .line 59
    if-nez p0, :cond_1

    .line 60
    .line 61
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/inputview/InputView;->getParent()Landroid/view/ViewParent;

    .line 62
    .line 63
    .line 64
    move-result-object p0

    .line 65
    if-eqz p0, :cond_2

    .line 66
    .line 67
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/inputview/InputView;->getParent()Landroid/view/ViewParent;

    .line 68
    .line 69
    .line 70
    move-result-object p0

    .line 71
    invoke-interface {p0}, Landroid/view/ViewParent;->isLayoutRequested()Z

    .line 72
    .line 73
    .line 74
    move-result p0

    .line 75
    if-eqz p0, :cond_2

    .line 76
    .line 77
    :cond_1
    move v1, v2

    .line 78
    :cond_2
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/inputview/InputView;->getPaddingLeft()I

    .line 79
    .line 80
    .line 81
    move-result p0

    .line 82
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/inputview/InputView;->getPaddingTop()I

    .line 83
    .line 84
    .line 85
    move-result v2

    .line 86
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/inputview/InputView;->getPaddingRight()I

    .line 87
    .line 88
    .line 89
    move-result v3

    .line 90
    invoke-virtual {v0, p0, v2, v3, v4}, Lcom/google/android/libraries/inputmethod/inputview/InputView;->setPadding(IIII)V

    .line 91
    .line 92
    .line 93
    if-eqz v1, :cond_3

    .line 94
    .line 95
    new-instance p0, Lnuc;

    .line 96
    .line 97
    const/16 v1, 0x13

    .line 98
    .line 99
    invoke-direct {p0, v0, v1}, Lnuc;-><init>(Ljava/lang/Object;I)V

    .line 100
    .line 101
    .line 102
    invoke-virtual {v0, p0}, Lcom/google/android/libraries/inputmethod/inputview/InputView;->post(Ljava/lang/Runnable;)Z

    .line 103
    .line 104
    .line 105
    :cond_3
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/inputview/InputView;->a()V

    .line 106
    .line 107
    .line 108
    goto :goto_0

    .line 109
    :cond_4
    sget-object p0, Leva;->ab:Lxhg;

    .line 110
    .line 111
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 112
    .line 113
    .line 114
    move-result-object p0

    .line 115
    check-cast p0, Lxhd;

    .line 116
    .line 117
    const/16 v0, 0x160

    .line 118
    .line 119
    invoke-interface {p0, v2, v1, v0, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 120
    .line 121
    .line 122
    move-result-object p0

    .line 123
    check-cast p0, Lxhd;

    .line 124
    .line 125
    const-string v0, "Null input view, cannot update padding!"

    .line 126
    .line 127
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 128
    .line 129
    .line 130
    :cond_5
    :goto_0
    return-void
.end method

.method private final aN(Landroid/view/View;)V
    .locals 5

    .line 1
    instance-of v0, p1, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    check-cast p1, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 7
    .line 8
    iget p1, p1, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->S:I

    .line 9
    .line 10
    goto :goto_0

    .line 11
    :cond_0
    move p1, v1

    .line 12
    :goto_0
    iget-object v0, p0, Leva;->am:Lrvz;

    .line 13
    .line 14
    iget-object v2, p0, Leva;->ax:Lpmq;

    .line 15
    .line 16
    const/4 v3, 0x1

    .line 17
    if-eqz v2, :cond_1

    .line 18
    .line 19
    invoke-virtual {v2}, Lpmq;->h()Z

    .line 20
    .line 21
    .line 22
    move-result v2

    .line 23
    if-eqz v2, :cond_1

    .line 24
    .line 25
    move v2, v3

    .line 26
    goto :goto_1

    .line 27
    :cond_1
    move v2, v1

    .line 28
    :goto_1
    invoke-virtual {p0}, Lpki;->b()I

    .line 29
    .line 30
    .line 31
    move-result p0

    .line 32
    const/4 v4, 0x2

    .line 33
    if-ne p0, v4, :cond_2

    .line 34
    .line 35
    move v1, v3

    .line 36
    :cond_2
    if-nez p1, :cond_3

    .line 37
    .line 38
    const p1, 0x7f06007e

    .line 39
    .line 40
    .line 41
    :cond_3
    new-instance p0, Lrvv;

    .line 42
    .line 43
    invoke-direct {p0, v0, v2, v1, p1}, Lrvv;-><init>(Lrvz;ZZI)V

    .line 44
    .line 45
    .line 46
    iput-object p0, v0, Lrvz;->f:Ljava/lang/Runnable;

    .line 47
    .line 48
    iget-boolean p0, v0, Lrvz;->e:Z

    .line 49
    .line 50
    if-eqz p0, :cond_4

    .line 51
    .line 52
    invoke-virtual {v0}, Lrvz;->c()V

    .line 53
    .line 54
    .line 55
    :cond_4
    return-void
.end method

.method private final aO(Landroid/view/inputmethod/EditorInfo;)Z
    .locals 1

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    iget-object v0, p1, Landroid/view/inputmethod/EditorInfo;->packageName:Ljava/lang/String;

    .line 4
    .line 5
    invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-nez v0, :cond_0

    .line 10
    .line 11
    iget-boolean v0, p0, Lpki;->s:Z

    .line 12
    .line 13
    if-nez v0, :cond_0

    .line 14
    .line 15
    iget-object p0, p0, Leva;->ag:Lrfe;

    .line 16
    .line 17
    iget-object p1, p1, Landroid/view/inputmethod/EditorInfo;->packageName:Ljava/lang/String;

    .line 18
    .line 19
    invoke-virtual {p0, p1}, Lrfh;->k(Ljava/lang/Object;)Z

    .line 20
    .line 21
    .line 22
    move-result p0

    .line 23
    if-nez p0, :cond_0

    .line 24
    .line 25
    const/4 p0, 0x1

    .line 26
    goto :goto_0

    .line 27
    :cond_0
    const/4 p0, 0x0

    .line 28
    :goto_0
    return p0
.end method

.method private static final aP(Landroid/view/inputmethod/EditorInfo;I)V
    .locals 4

    .line 1
    invoke-static {}, Lqht;->b()Lqhw;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    sget-object v1, Lpmg;->c:Lpmg;

    .line 6
    .line 7
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 8
    .line 9
    .line 10
    move-result-object p1

    .line 11
    const/4 v2, 0x2

    .line 12
    new-array v2, v2, [Ljava/lang/Object;

    .line 13
    .line 14
    const/4 v3, 0x0

    .line 15
    aput-object p0, v2, v3

    .line 16
    .line 17
    const/4 p0, 0x1

    .line 18
    aput-object p1, v2, p0

    .line 19
    .line 20
    invoke-interface {v0, v1, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 21
    .line 22
    .line 23
    return-void
.end method

.method private static final aQ()I
    .locals 1

    .line 1
    invoke-static {}, Laakf;->l()Lpho;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-interface {v0}, Lpho;->g()Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    iget-object v0, v0, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->h:Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;

    .line 12
    .line 13
    iget v0, v0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;->i:I

    .line 14
    .line 15
    goto :goto_0

    .line 16
    :cond_0
    const/4 v0, 0x0

    .line 17
    :goto_0
    if-nez v0, :cond_1

    .line 18
    .line 19
    const v0, 0x7f1503ad

    .line 20
    .line 21
    .line 22
    :cond_1
    return v0
.end method


# virtual methods
.method protected final A()V
    .locals 2

    .line 1
    invoke-direct {p0}, Leva;->aM()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lpki;->k:Lcom/google/android/libraries/inputmethod/inputview/InputView;

    .line 5
    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    invoke-virtual {p0}, Lpki;->updateFullscreenMode()V

    .line 9
    .line 10
    .line 11
    invoke-virtual {p0}, Lpki;->isFullscreenMode()Z

    .line 12
    .line 13
    .line 14
    move-result v1

    .line 15
    invoke-virtual {v0, v1}, Lcom/google/android/libraries/inputmethod/inputview/InputView;->b(Z)V

    .line 16
    .line 17
    .line 18
    iget-object v0, p0, Lpki;->X:Lpks;

    .line 19
    .line 20
    sget-object v1, Lqgi;->b:Lqgi;

    .line 21
    .line 22
    invoke-virtual {v0, v1}, Lpks;->j(Lqgi;)Z

    .line 23
    .line 24
    .line 25
    move-result v0

    .line 26
    if-eqz v0, :cond_0

    .line 27
    .line 28
    invoke-virtual {p0}, Lpki;->ah()Lpea;

    .line 29
    .line 30
    .line 31
    move-result-object p0

    .line 32
    if-eqz p0, :cond_0

    .line 33
    .line 34
    invoke-virtual {p0}, Lpea;->M()V

    .line 35
    .line 36
    .line 37
    :cond_0
    return-void
.end method

.method public final B(Z)V
    .locals 0

    .line 1
    iget-object p0, p0, Leva;->am:Lrvz;

    .line 2
    .line 3
    if-eqz p1, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Lrvz;->f()V

    .line 6
    .line 7
    .line 8
    goto :goto_0

    .line 9
    :cond_0
    invoke-virtual {p0}, Lrvz;->d()V

    .line 10
    .line 11
    .line 12
    :goto_0
    return-void
.end method

.method public final C(I)V
    .locals 1

    .line 1
    iget v0, p0, Leva;->as:I

    .line 2
    .line 3
    if-eq v0, p1, :cond_0

    .line 4
    .line 5
    iput p1, p0, Leva;->as:I

    .line 6
    .line 7
    iget-boolean p1, p0, Leva;->aq:Z

    .line 8
    .line 9
    if-nez p1, :cond_0

    .line 10
    .line 11
    iget-object p1, p0, Leva;->m:Lpiq;

    .line 12
    .line 13
    iget-object p1, p1, Lpiq;->x:Lnxw;

    .line 14
    .line 15
    iget-object p1, p1, Lnxw;->c:Lrrd;

    .line 16
    .line 17
    invoke-virtual {p0}, Lpki;->h()Lrrc;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    invoke-virtual {p1, p0}, Lrrd;->a(Lrrc;)V

    .line 22
    .line 23
    .line 24
    :cond_0
    return-void
.end method

.method public final D(I)V
    .locals 1

    .line 1
    iget-object p0, p0, Leva;->ap:Lpkn;

    .line 2
    .line 3
    invoke-virtual {p0}, Lpkn;->b()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    iget-object p0, p0, Lpkn;->c:Lpst;

    .line 10
    .line 11
    invoke-interface {p0, p1}, Lpst;->A(I)V

    .line 12
    .line 13
    .line 14
    :cond_0
    return-void
.end method

.method protected final E(Lpfw;ZZ)V
    .locals 9

    .line 1
    invoke-virtual {p0}, Lpki;->aB()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x1

    .line 6
    if-eqz p2, :cond_0

    .line 7
    .line 8
    iget-object v2, p0, Lpki;->i:Lpdu;

    .line 9
    .line 10
    invoke-interface {v2, v1}, Lpdu;->f(Z)V

    .line 11
    .line 12
    .line 13
    :cond_0
    iget-object v2, p0, Lpki;->x:Lpfw;

    .line 14
    .line 15
    iget-object v3, p0, Lpki;->v:Lpfw;

    .line 16
    .line 17
    invoke-static {v2, v3}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 18
    .line 19
    .line 20
    move-result v2

    .line 21
    invoke-static {p1, v3}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 22
    .line 23
    .line 24
    move-result v4

    .line 25
    iput-object p1, p0, Lpki;->x:Lpfw;

    .line 26
    .line 27
    iget-object v5, p0, Lpki;->R:Lpkm;

    .line 28
    .line 29
    invoke-virtual {p0}, Lpki;->ai()Lpfg;

    .line 30
    .line 31
    .line 32
    move-result-object v6

    .line 33
    iput-object v6, v5, Lpkm;->a:Lpfg;

    .line 34
    .line 35
    iput-boolean v4, v5, Lpkm;->b:Z

    .line 36
    .line 37
    const/4 v5, 0x0

    .line 38
    const/4 v6, 0x0

    .line 39
    if-eqz v0, :cond_8

    .line 40
    .line 41
    invoke-virtual {p1}, Lpfw;->c()Landroid/view/inputmethod/EditorInfo;

    .line 42
    .line 43
    .line 44
    move-result-object v0

    .line 45
    if-eqz v2, :cond_1

    .line 46
    .line 47
    invoke-virtual {v3}, Lpfw;->q()V

    .line 48
    .line 49
    .line 50
    move v2, v1

    .line 51
    goto :goto_0

    .line 52
    :cond_1
    move v2, v6

    .line 53
    :goto_0
    if-eqz v4, :cond_2

    .line 54
    .line 55
    invoke-virtual {v3, p0, v0, v6}, Lpfw;->j(Landroid/content/Context;Landroid/view/inputmethod/EditorInfo;Z)V

    .line 56
    .line 57
    .line 58
    invoke-virtual {v3}, Lpfw;->p()V

    .line 59
    .line 60
    .line 61
    :cond_2
    if-eqz p2, :cond_3

    .line 62
    .line 63
    iget-object p2, p0, Lpki;->i:Lpdu;

    .line 64
    .line 65
    invoke-interface {p2, v0}, Lpdu;->l(Landroid/view/inputmethod/EditorInfo;)V

    .line 66
    .line 67
    .line 68
    goto :goto_1

    .line 69
    :cond_3
    if-eqz v0, :cond_5

    .line 70
    .line 71
    iget-object p2, p0, Lpki;->u:Lpfg;

    .line 72
    .line 73
    invoke-interface {p2}, Lpfg;->l()Landroid/view/inputmethod/EditorInfo;

    .line 74
    .line 75
    .line 76
    move-result-object p2

    .line 77
    if-eqz p2, :cond_4

    .line 78
    .line 79
    iget-object v7, p0, Lpki;->i:Lpdu;

    .line 80
    .line 81
    iget-object v8, p0, Lpki;->w:Lpfg;

    .line 82
    .line 83
    invoke-interface {v8}, Lpfg;->l()Landroid/view/inputmethod/EditorInfo;

    .line 84
    .line 85
    .line 86
    move-result-object v8

    .line 87
    invoke-interface {v7, p2, v8}, Lpdu;->o(Landroid/view/inputmethod/EditorInfo;Landroid/view/inputmethod/EditorInfo;)V

    .line 88
    .line 89
    .line 90
    :cond_4
    iget-object p2, p0, Lpki;->i:Lpdu;

    .line 91
    .line 92
    invoke-interface {p2}, Lpdu;->i()V

    .line 93
    .line 94
    .line 95
    :cond_5
    :goto_1
    iget-object p2, p0, Lpki;->x:Lpfw;

    .line 96
    .line 97
    invoke-static {p2, p1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 98
    .line 99
    .line 100
    move-result p1

    .line 101
    if-eqz p1, :cond_e

    .line 102
    .line 103
    if-eqz v0, :cond_7

    .line 104
    .line 105
    iget-object p1, p0, Lpki;->I:Lokm;

    .line 106
    .line 107
    xor-int/lit8 p2, v4, 0x1

    .line 108
    .line 109
    invoke-interface {p1, v0, p2}, Lokm;->u(Landroid/view/inputmethod/EditorInfo;Z)V

    .line 110
    .line 111
    .line 112
    if-eqz v4, :cond_6

    .line 113
    .line 114
    invoke-virtual {p0}, Lpki;->getCurrentInputEditorInfo()Landroid/view/inputmethod/EditorInfo;

    .line 115
    .line 116
    .line 117
    move-result-object p1

    .line 118
    invoke-virtual {p0}, Lpki;->I()Z

    .line 119
    .line 120
    .line 121
    move-result p2

    .line 122
    invoke-virtual {p0}, Lpki;->aD()Z

    .line 123
    .line 124
    .line 125
    move-result v4

    .line 126
    invoke-static {p1, v0, v1, p2, v4}, Lpmj;->e(Landroid/view/inputmethod/EditorInfo;Landroid/view/inputmethod/EditorInfo;ZZZ)V

    .line 127
    .line 128
    .line 129
    goto :goto_2

    .line 130
    :cond_6
    invoke-virtual {p0}, Lpki;->I()Z

    .line 131
    .line 132
    .line 133
    move-result p1

    .line 134
    invoke-virtual {p0}, Lpki;->aD()Z

    .line 135
    .line 136
    .line 137
    move-result p2

    .line 138
    invoke-static {v0, v5, v1, p1, p2}, Lpmj;->e(Landroid/view/inputmethod/EditorInfo;Landroid/view/inputmethod/EditorInfo;ZZZ)V

    .line 139
    .line 140
    .line 141
    :cond_7
    :goto_2
    if-eqz v2, :cond_b

    .line 142
    .line 143
    goto :goto_3

    .line 144
    :cond_8
    if-eqz v2, :cond_b

    .line 145
    .line 146
    invoke-virtual {v3}, Lpfw;->q()V

    .line 147
    .line 148
    .line 149
    if-nez v4, :cond_a

    .line 150
    .line 151
    iget-boolean p1, p0, Lpki;->o:Z

    .line 152
    .line 153
    if-eqz p1, :cond_a

    .line 154
    .line 155
    iget-object p1, p0, Lpki;->t:Lpfw;

    .line 156
    .line 157
    invoke-virtual {p1}, Lpfw;->c()Landroid/view/inputmethod/EditorInfo;

    .line 158
    .line 159
    .line 160
    move-result-object p1

    .line 161
    if-nez p1, :cond_9

    .line 162
    .line 163
    invoke-virtual {p0}, Lpki;->getCurrentInputEditorInfo()Landroid/view/inputmethod/EditorInfo;

    .line 164
    .line 165
    .line 166
    move-result-object p1

    .line 167
    :cond_9
    if-eqz p1, :cond_a

    .line 168
    .line 169
    iget-object p2, p0, Lpki;->I:Lokm;

    .line 170
    .line 171
    invoke-interface {p2, p1, v1}, Lokm;->u(Landroid/view/inputmethod/EditorInfo;Z)V

    .line 172
    .line 173
    .line 174
    invoke-virtual {p0}, Lpki;->I()Z

    .line 175
    .line 176
    .line 177
    move-result p2

    .line 178
    invoke-virtual {p0}, Lpki;->aD()Z

    .line 179
    .line 180
    .line 181
    move-result v0

    .line 182
    invoke-static {p1, v5, v1, p2, v0}, Lpmj;->e(Landroid/view/inputmethod/EditorInfo;Landroid/view/inputmethod/EditorInfo;ZZZ)V

    .line 183
    .line 184
    .line 185
    :cond_a
    :goto_3
    iget-object p1, p0, Lpki;->U:Lpjf;

    .line 186
    .line 187
    iget-object p2, p1, Lpjf;->d:Lpfw;

    .line 188
    .line 189
    iput-object p2, p1, Lpjf;->f:Lpfw;

    .line 190
    .line 191
    iget-object v0, p1, Lpjf;->e:Lpfw;

    .line 192
    .line 193
    invoke-virtual {p1, v0}, Lpjf;->i(Lpfw;)V

    .line 194
    .line 195
    .line 196
    invoke-virtual {p1, p2}, Lpjf;->f(Lpfw;)Lpje;

    .line 197
    .line 198
    .line 199
    move-result-object p2

    .line 200
    iget-boolean v0, p2, Lpje;->c:Z

    .line 201
    .line 202
    if-eqz v0, :cond_b

    .line 203
    .line 204
    iget-object v0, p2, Lpje;->a:Landroid/view/inputmethod/CursorAnchorInfo;

    .line 205
    .line 206
    if-eqz v0, :cond_b

    .line 207
    .line 208
    invoke-virtual {p1, p2, v0}, Lpjf;->j(Lpje;Landroid/view/inputmethod/CursorAnchorInfo;)V

    .line 209
    .line 210
    .line 211
    :cond_b
    iget-object p1, p0, Lpki;->x:Lpfw;

    .line 212
    .line 213
    invoke-static {p1, v3}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 214
    .line 215
    .line 216
    move-result p1

    .line 217
    if-eqz p1, :cond_c

    .line 218
    .line 219
    iget-object p1, p0, Lpki;->U:Lpjf;

    .line 220
    .line 221
    iget-object p2, p1, Lpjf;->e:Lpfw;

    .line 222
    .line 223
    iput-object p2, p1, Lpjf;->f:Lpfw;

    .line 224
    .line 225
    invoke-virtual {p1, p2, v6}, Lpjf;->h(Lpfw;Z)V

    .line 226
    .line 227
    .line 228
    :cond_c
    if-eqz p3, :cond_d

    .line 229
    .line 230
    sget-object p1, Lpls;->a:Lpls;

    .line 231
    .line 232
    invoke-static {p1}, Lplt;->s(Lpls;)V

    .line 233
    .line 234
    .line 235
    goto :goto_4

    .line 236
    :cond_d
    sget-object p1, Lpls;->a:Lpls;

    .line 237
    .line 238
    invoke-static {p1}, Lplt;->a(Lpls;)V

    .line 239
    .line 240
    .line 241
    :cond_e
    :goto_4
    invoke-direct {p0}, Leva;->aL()V

    .line 242
    .line 243
    .line 244
    iget-object p1, p0, Leva;->aj:Lrjr;

    .line 245
    .line 246
    if-eqz p1, :cond_10

    .line 247
    .line 248
    invoke-virtual {p0}, Lpki;->aE()Z

    .line 249
    .line 250
    .line 251
    move-result p2

    .line 252
    if-nez p2, :cond_f

    .line 253
    .line 254
    iget-object p2, p0, Lpki;->k:Lcom/google/android/libraries/inputmethod/inputview/InputView;

    .line 255
    .line 256
    iget-object p3, p0, Lpki;->w:Lpfg;

    .line 257
    .line 258
    invoke-virtual {p0}, Lpki;->dL()Lqxf;

    .line 259
    .line 260
    .line 261
    move-result-object p0

    .line 262
    invoke-interface {p1, p2, p3, p0}, Lrjr;->e(Landroid/view/View;Lpfg;Lqxf;)V

    .line 263
    .line 264
    .line 265
    goto :goto_5

    .line 266
    :cond_f
    invoke-interface {p1}, Lrjr;->t()V

    .line 267
    .line 268
    .line 269
    :cond_10
    :goto_5
    return-void
.end method

.method public final F(I)V
    .locals 1

    .line 1
    iget-object p0, p0, Leva;->ap:Lpkn;

    .line 2
    .line 3
    invoke-virtual {p0}, Lpkn;->b()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    iget-object p0, p0, Lpkn;->c:Lpst;

    .line 10
    .line 11
    invoke-interface {p0, p1}, Lpst;->B(I)V

    .line 12
    .line 13
    .line 14
    :cond_0
    return-void
.end method

.method public final G(Lpvj;)V
    .locals 1

    .line 1
    iget-object p0, p0, Leva;->ap:Lpkn;

    .line 2
    .line 3
    invoke-virtual {p0}, Lpkn;->b()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    iget-object p0, p0, Lpkn;->c:Lpst;

    .line 10
    .line 11
    invoke-interface {p0, p1}, Lpst;->C(Lpvj;)V

    .line 12
    .line 13
    .line 14
    :cond_0
    return-void
.end method

.method public final H(Z)V
    .locals 1

    .line 1
    iget-object p0, p0, Leva;->ap:Lpkn;

    .line 2
    .line 3
    invoke-virtual {p0}, Lpkn;->b()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    iget-object p0, p0, Lpkn;->c:Lpst;

    .line 10
    .line 11
    invoke-interface {p0, p1}, Lpst;->D(Z)V

    .line 12
    .line 13
    .line 14
    :cond_0
    return-void
.end method

.method public final I()Z
    .locals 0

    .line 1
    invoke-virtual {p0}, Leva;->getCurrentInputEditorInfo()Landroid/view/inputmethod/EditorInfo;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-static {p0}, Lodi;->K(Landroid/view/inputmethod/EditorInfo;)Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    return p0
.end method

.method public final J()Z
    .locals 2

    .line 1
    invoke-virtual {p0}, Lpki;->dA()Landroid/view/inputmethod/EditorInfo;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    iget-object v0, v0, Landroid/view/inputmethod/EditorInfo;->packageName:Ljava/lang/String;

    .line 6
    .line 7
    iget-object v1, p0, Leva;->ag:Lrfe;

    .line 8
    .line 9
    invoke-virtual {v1, v0}, Lrfh;->k(Ljava/lang/Object;)Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-nez v0, :cond_0

    .line 14
    .line 15
    iget-boolean p0, p0, Lpki;->s:Z

    .line 16
    .line 17
    if-nez p0, :cond_0

    .line 18
    .line 19
    const/4 p0, 0x0

    .line 20
    goto :goto_0

    .line 21
    :cond_0
    const/4 p0, 0x1

    .line 22
    :goto_0
    return p0
.end method

.method public final K()Z
    .locals 1

    .line 1
    iget-object p0, p0, Leva;->ap:Lpkn;

    .line 2
    .line 3
    invoke-virtual {p0}, Lpkn;->b()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    iget-object p0, p0, Lpkn;->c:Lpst;

    .line 10
    .line 11
    invoke-interface {p0}, Lpst;->E()Z

    .line 12
    .line 13
    .line 14
    move-result p0

    .line 15
    if-eqz p0, :cond_0

    .line 16
    .line 17
    const/4 p0, 0x1

    .line 18
    goto :goto_0

    .line 19
    :cond_0
    const/4 p0, 0x0

    .line 20
    :goto_0
    return p0
.end method

.method public final L()Z
    .locals 0

    .line 1
    invoke-virtual {p0}, Lpki;->b()I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    invoke-static {p0}, Lpvr;->u(I)Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    return p0
.end method

.method protected final M(Z)Z
    .locals 4

    .line 1
    sget-object v0, Leva;->ae:Lomh;

    .line 2
    .line 3
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Ljava/lang/Boolean;

    .line 8
    .line 9
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    const/4 v1, 0x1

    .line 14
    if-nez v0, :cond_5

    .line 15
    .line 16
    invoke-virtual {p0}, Leva;->getCurrentInputEditorInfo()Landroid/view/inputmethod/EditorInfo;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    sget-object v2, Lodi;->a:Landroid/view/inputmethod/EditorInfo;

    .line 21
    .line 22
    const/4 v2, 0x0

    .line 23
    if-eqz v0, :cond_0

    .line 24
    .line 25
    iget v0, v0, Landroid/view/inputmethod/EditorInfo;->imeOptions:I

    .line 26
    .line 27
    const/high16 v3, 0x2000000

    .line 28
    .line 29
    and-int/2addr v0, v3

    .line 30
    if-nez v0, :cond_4

    .line 31
    .line 32
    :cond_0
    invoke-virtual {p0}, Leva;->getCurrentInputEditorInfo()Landroid/view/inputmethod/EditorInfo;

    .line 33
    .line 34
    .line 35
    move-result-object v0

    .line 36
    if-eqz v0, :cond_1

    .line 37
    .line 38
    iget v0, v0, Landroid/view/inputmethod/EditorInfo;->imeOptions:I

    .line 39
    .line 40
    const/high16 v3, 0x10000000

    .line 41
    .line 42
    and-int/2addr v0, v3

    .line 43
    if-nez v0, :cond_4

    .line 44
    .line 45
    :cond_1
    invoke-virtual {p0}, Leva;->L()Z

    .line 46
    .line 47
    .line 48
    move-result v0

    .line 49
    if-nez v0, :cond_4

    .line 50
    .line 51
    if-eqz p1, :cond_4

    .line 52
    .line 53
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 54
    .line 55
    .line 56
    move-result-object p1

    .line 57
    const-class v0, Lmtq;

    .line 58
    .line 59
    invoke-virtual {p1, v0}, Lqpm;->b(Ljava/lang/Class;)Lqpi;

    .line 60
    .line 61
    .line 62
    move-result-object p1

    .line 63
    check-cast p1, Lmtq;

    .line 64
    .line 65
    if-nez p1, :cond_2

    .line 66
    .line 67
    const/4 p1, 0x0

    .line 68
    goto :goto_0

    .line 69
    :cond_2
    invoke-virtual {p1}, Lmtq;->c()Lmsa;

    .line 70
    .line 71
    .line 72
    move-result-object p1

    .line 73
    :goto_0
    if-nez p1, :cond_4

    .line 74
    .line 75
    sget-object p1, Loaq;->a:Lomh;

    .line 76
    .line 77
    invoke-static {}, Loap;->a()Loam;

    .line 78
    .line 79
    .line 80
    move-result-object p1

    .line 81
    sget-object v0, Loaq;->h:Lxaf;

    .line 82
    .line 83
    invoke-virtual {v0, p1}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 84
    .line 85
    .line 86
    move-result p1

    .line 87
    if-nez p1, :cond_3

    .line 88
    .line 89
    invoke-static {}, Loaq;->b()Z

    .line 90
    .line 91
    .line 92
    move-result p1

    .line 93
    if-eqz p1, :cond_5

    .line 94
    .line 95
    :cond_3
    invoke-virtual {p0}, Lpki;->T()Landroid/content/Context;

    .line 96
    .line 97
    .line 98
    move-result-object p0

    .line 99
    invoke-virtual {p0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 100
    .line 101
    .line 102
    move-result-object p0

    .line 103
    invoke-virtual {p0}, Landroid/content/res/Resources;->getConfiguration()Landroid/content/res/Configuration;

    .line 104
    .line 105
    .line 106
    move-result-object p0

    .line 107
    iget p0, p0, Landroid/content/res/Configuration;->screenHeightDp:I

    .line 108
    .line 109
    const/16 p1, 0x258

    .line 110
    .line 111
    if-lt p0, p1, :cond_5

    .line 112
    .line 113
    :cond_4
    move v1, v2

    .line 114
    :cond_5
    return v1
.end method

.method public final N()Z
    .locals 1

    .line 1
    invoke-virtual {p0}, Lpki;->b()I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    const/4 v0, 0x5

    .line 6
    if-ne p0, v0, :cond_0

    .line 7
    .line 8
    const/4 p0, 0x1

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    const/4 p0, 0x0

    .line 11
    :goto_0
    return p0
.end method

.method public final O(Lpmq;)V
    .locals 11

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    iget-object p1, p0, Leva;->aw:Lpmq;

    .line 4
    .line 5
    :cond_0
    iget-object v0, p0, Leva;->ax:Lpmq;

    .line 6
    .line 7
    if-eq p1, v0, :cond_a

    .line 8
    .line 9
    iput-object p1, p0, Leva;->ax:Lpmq;

    .line 10
    .line 11
    const/4 v0, 0x0

    .line 12
    if-eqz p1, :cond_8

    .line 13
    .line 14
    iget-object v1, p0, Lpki;->X:Lpks;

    .line 15
    .line 16
    iget-object v2, v1, Lpks;->r:Lpmq;

    .line 17
    .line 18
    if-eqz v2, :cond_1

    .line 19
    .line 20
    invoke-virtual {v2, v0}, Lpmq;->e(Lqxg;)V

    .line 21
    .line 22
    .line 23
    :cond_1
    iget-object v3, v1, Lpks;->o:Lqxg;

    .line 24
    .line 25
    invoke-virtual {p1, v3}, Lpmq;->e(Lqxg;)V

    .line 26
    .line 27
    .line 28
    iput-object p1, v1, Lpks;->r:Lpmq;

    .line 29
    .line 30
    sget-object v3, Lpks;->b:[Lqgi;

    .line 31
    .line 32
    array-length v4, v3

    .line 33
    const/4 v4, 0x0

    .line 34
    :goto_0
    const/4 v5, 0x2

    .line 35
    if-ge v4, v5, :cond_4

    .line 36
    .line 37
    aget-object v5, v3, v4

    .line 38
    .line 39
    iget-object v6, v1, Lpks;->d:[Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;

    .line 40
    .line 41
    invoke-virtual {v5}, Lqgi;->ordinal()I

    .line 42
    .line 43
    .line 44
    move-result v7

    .line 45
    aget-object v7, v6, v7

    .line 46
    .line 47
    invoke-virtual {p1, v5}, Lpmq;->c(Lqgi;)Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;

    .line 48
    .line 49
    .line 50
    move-result-object v8

    .line 51
    if-eqz v8, :cond_3

    .line 52
    .line 53
    iget-object v9, v1, Lpks;->j:[Lppc;

    .line 54
    .line 55
    invoke-virtual {v5}, Lqgi;->ordinal()I

    .line 56
    .line 57
    .line 58
    move-result v10

    .line 59
    aget-object v9, v9, v10

    .line 60
    .line 61
    iput-object v9, v8, Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;->g:Lpnu;

    .line 62
    .line 63
    if-eqz v7, :cond_2

    .line 64
    .line 65
    iput-object v0, v7, Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;->h:Lpox;

    .line 66
    .line 67
    invoke-virtual {v8, v7}, Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;->m(Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;)V

    .line 68
    .line 69
    .line 70
    :cond_2
    iget-object v7, p0, Lpki;->D:Lpox;

    .line 71
    .line 72
    iput-object v7, v8, Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;->h:Lpox;

    .line 73
    .line 74
    :cond_3
    invoke-virtual {v5}, Lqgi;->ordinal()I

    .line 75
    .line 76
    .line 77
    move-result v5

    .line 78
    aput-object v8, v6, v5

    .line 79
    .line 80
    add-int/lit8 v4, v4, 0x1

    .line 81
    .line 82
    goto :goto_0

    .line 83
    :cond_4
    iget-object v3, v1, Lpks;->e:Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;

    .line 84
    .line 85
    iget-object v4, p1, Lpmq;->c:Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;

    .line 86
    .line 87
    iput-object v4, v1, Lpks;->e:Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;

    .line 88
    .line 89
    iget-object v4, v1, Lpks;->e:Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;

    .line 90
    .line 91
    if-eqz v4, :cond_6

    .line 92
    .line 93
    if-eqz v3, :cond_5

    .line 94
    .line 95
    iput-object v0, v3, Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;->h:Lpox;

    .line 96
    .line 97
    invoke-virtual {v4, v3}, Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;->m(Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;)V

    .line 98
    .line 99
    .line 100
    :cond_5
    iget-object v3, v1, Lpks;->e:Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;

    .line 101
    .line 102
    new-instance v4, Lpkp;

    .line 103
    .line 104
    invoke-direct {v4}, Ljava/lang/Object;-><init>()V

    .line 105
    .line 106
    .line 107
    iput-object v4, v3, Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;->h:Lpox;

    .line 108
    .line 109
    :cond_6
    sget-object v3, Lqgi;->b:Lqgi;

    .line 110
    .line 111
    invoke-virtual {v1, v3}, Lpks;->h(Lqgi;)V

    .line 112
    .line 113
    .line 114
    sget-object v3, Lqgi;->a:Lqgi;

    .line 115
    .line 116
    invoke-virtual {v1, v3}, Lpks;->h(Lqgi;)V

    .line 117
    .line 118
    .line 119
    if-eqz v2, :cond_8

    .line 120
    .line 121
    const v1, 0x7f0b03f8

    .line 122
    .line 123
    .line 124
    invoke-virtual {v2, v1}, Lpmq;->b(I)Landroid/view/View;

    .line 125
    .line 126
    .line 127
    move-result-object v3

    .line 128
    invoke-virtual {p1, v1}, Lpmq;->b(I)Landroid/view/View;

    .line 129
    .line 130
    .line 131
    move-result-object v1

    .line 132
    if-eqz v3, :cond_7

    .line 133
    .line 134
    if-eq v3, v1, :cond_8

    .line 135
    .line 136
    :cond_7
    const/4 v1, 0x4

    .line 137
    invoke-virtual {v2, v1}, Lpmq;->f(I)V

    .line 138
    .line 139
    .line 140
    :cond_8
    if-eqz p1, :cond_9

    .line 141
    .line 142
    sget-object v1, Lqgi;->b:Lqgi;

    .line 143
    .line 144
    invoke-virtual {p1, v1}, Lpmq;->c(Lqgi;)Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;

    .line 145
    .line 146
    .line 147
    move-result-object p1

    .line 148
    if-eqz p1, :cond_9

    .line 149
    .line 150
    iget-object v0, p1, Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;->b:Landroid/view/View;

    .line 151
    .line 152
    :cond_9
    invoke-direct {p0, v0}, Leva;->aN(Landroid/view/View;)V

    .line 153
    .line 154
    .line 155
    :cond_a
    return-void
.end method

.method protected final P(Landroid/view/inputmethod/EditorInfo;Z)V
    .locals 0

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    invoke-virtual {p0}, Lpki;->U()Landroid/view/inputmethod/EditorInfo;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    :cond_0
    if-eqz p2, :cond_1

    .line 8
    .line 9
    invoke-direct {p0}, Leva;->aJ()V

    .line 10
    .line 11
    .line 12
    invoke-direct {p0, p1}, Leva;->aO(Landroid/view/inputmethod/EditorInfo;)Z

    .line 13
    .line 14
    .line 15
    move-result p0

    .line 16
    if-eqz p0, :cond_4

    .line 17
    .line 18
    const/4 p0, 0x0

    .line 19
    invoke-static {p1, p0}, Leva;->aP(Landroid/view/inputmethod/EditorInfo;I)V

    .line 20
    .line 21
    .line 22
    goto :goto_0

    .line 23
    :cond_1
    invoke-direct {p0, p1}, Leva;->aO(Landroid/view/inputmethod/EditorInfo;)Z

    .line 24
    .line 25
    .line 26
    move-result p2

    .line 27
    if-eqz p2, :cond_3

    .line 28
    .line 29
    iget-object p2, p0, Leva;->ah:Landroid/view/inputmethod/EditorInfo;

    .line 30
    .line 31
    if-eqz p2, :cond_2

    .line 32
    .line 33
    const/4 p2, 0x2

    .line 34
    invoke-static {p1, p2}, Leva;->aP(Landroid/view/inputmethod/EditorInfo;I)V

    .line 35
    .line 36
    .line 37
    const/4 p1, 0x0

    .line 38
    iput-object p1, p0, Leva;->ah:Landroid/view/inputmethod/EditorInfo;

    .line 39
    .line 40
    goto :goto_0

    .line 41
    :cond_2
    const/4 p0, 0x1

    .line 42
    invoke-static {p1, p0}, Leva;->aP(Landroid/view/inputmethod/EditorInfo;I)V

    .line 43
    .line 44
    .line 45
    goto :goto_0

    .line 46
    :cond_3
    invoke-direct {p0}, Leva;->aJ()V

    .line 47
    .line 48
    .line 49
    :cond_4
    :goto_0
    return-void
.end method

.method public final Q()V
    .locals 1

    .line 1
    iget-object p0, p0, Leva;->ap:Lpkn;

    .line 2
    .line 3
    invoke-virtual {p0}, Lpkn;->b()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    iget-object p0, p0, Lpkn;->c:Lpst;

    .line 10
    .line 11
    invoke-interface {p0}, Lpst;->y()V

    .line 12
    .line 13
    .line 14
    :cond_0
    return-void
.end method

.method protected final R()V
    .locals 2

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-boolean v0, p0, Lpki;->o:Z

    .line 3
    .line 4
    iget-object v0, p0, Lpki;->I:Lokm;

    .line 5
    .line 6
    invoke-interface {v0}, Lokm;->j()V

    .line 7
    .line 8
    .line 9
    iget-object v0, p0, Lpki;->i:Lpdu;

    .line 10
    .line 11
    const/4 v1, 0x1

    .line 12
    invoke-interface {v0, v1}, Lpdu;->f(Z)V

    .line 13
    .line 14
    .line 15
    invoke-virtual {p0}, Lpki;->aw()V

    .line 16
    .line 17
    .line 18
    iget-object v0, p0, Lpki;->B:Lqyc;

    .line 19
    .line 20
    const/4 v1, 0x0

    .line 21
    if-eqz v0, :cond_0

    .line 22
    .line 23
    invoke-virtual {v0, v1}, Lqyc;->r(Landroid/view/View;)V

    .line 24
    .line 25
    .line 26
    :cond_0
    invoke-virtual {p0}, Lpki;->ad()Landroid/content/Context;

    .line 27
    .line 28
    .line 29
    move-result-object v0

    .line 30
    invoke-static {v0}, Lrrh;->a(Landroid/content/Context;)V

    .line 31
    .line 32
    .line 33
    iget-object p0, p0, Leva;->am:Lrvz;

    .line 34
    .line 35
    invoke-virtual {p0}, Lrvz;->d()V

    .line 36
    .line 37
    .line 38
    iput-object v1, p0, Lrvz;->g:Landroid/view/inputmethod/EditorInfo;

    .line 39
    .line 40
    return-void
.end method

.method public final a()F
    .locals 0

    .line 1
    iget p0, p0, Leva;->at:F

    .line 2
    .line 3
    return p0
.end method

.method public final b()I
    .locals 1

    .line 1
    const-string v0, "Expected in UI thread, but not."

    .line 2
    .line 3
    invoke-static {v0}, Lpjh;->aC(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget p0, p0, Leva;->as:I

    .line 7
    .line 8
    return p0
.end method

.method public final c()J
    .locals 4

    .line 1
    iget-object p0, p0, Lpki;->I:Lokm;

    .line 2
    .line 3
    invoke-interface {p0}, Lokm;->a()J

    .line 4
    .line 5
    .line 6
    move-result-wide v0

    .line 7
    const/4 p0, 0x1

    .line 8
    invoke-static {}, Lplp;->c()Z

    .line 9
    .line 10
    .line 11
    move-result v2

    .line 12
    if-eq p0, v2, :cond_0

    .line 13
    .line 14
    const-wide/16 v2, 0x0

    .line 15
    .line 16
    goto :goto_0

    .line 17
    :cond_0
    const-wide v2, 0x60000000000L

    .line 18
    .line 19
    .line 20
    .line 21
    .line 22
    :goto_0
    or-long/2addr v0, v2

    .line 23
    return-wide v0
.end method

.method protected final d(Landroid/content/res/Configuration;)Landroid/content/Context;
    .locals 5

    .line 1
    sget-object v0, Leva;->a:Lona;

    .line 2
    .line 3
    invoke-virtual {v0}, Lona;->l()Laayi;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lnhy;

    .line 8
    .line 9
    if-eqz v0, :cond_1

    .line 10
    .line 11
    iget-object v1, v0, Lnhy;->b:Laaxu;

    .line 12
    .line 13
    invoke-interface {v1}, Laaxu;->size()I

    .line 14
    .line 15
    .line 16
    move-result v1

    .line 17
    if-lez v1, :cond_1

    .line 18
    .line 19
    iget-object v0, v0, Lnhy;->b:Laaxu;

    .line 20
    .line 21
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 26
    .line 27
    .line 28
    move-result v1

    .line 29
    if-eqz v1, :cond_2

    .line 30
    .line 31
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 32
    .line 33
    .line 34
    move-result-object v1

    .line 35
    check-cast v1, Lnhx;

    .line 36
    .line 37
    invoke-static {p0}, Lnig;->b(Landroid/content/Context;)I

    .line 38
    .line 39
    .line 40
    move-result v2

    .line 41
    iget v3, v1, Lnhx;->b:I

    .line 42
    .line 43
    if-ne v2, v3, :cond_0

    .line 44
    .line 45
    iget v1, v1, Lnhx;->c:I

    .line 46
    .line 47
    if-lez v1, :cond_0

    .line 48
    .line 49
    invoke-direct {p0, p1, v1}, Leva;->aG(Landroid/content/res/Configuration;I)Landroid/content/Context;

    .line 50
    .line 51
    .line 52
    move-result-object p0

    .line 53
    goto :goto_1

    .line 54
    :cond_0
    goto :goto_0

    .line 55
    :cond_1
    sget-object v0, Leva;->b:Lomh;

    .line 56
    .line 57
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 58
    .line 59
    .line 60
    move-result-object v1

    .line 61
    check-cast v1, Ljava/lang/Long;

    .line 62
    .line 63
    invoke-virtual {v1}, Ljava/lang/Long;->longValue()J

    .line 64
    .line 65
    .line 66
    move-result-wide v1

    .line 67
    const-wide/16 v3, 0x0

    .line 68
    .line 69
    cmp-long v1, v1, v3

    .line 70
    .line 71
    if-lez v1, :cond_2

    .line 72
    .line 73
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 74
    .line 75
    .line 76
    move-result-object v0

    .line 77
    check-cast v0, Ljava/lang/Long;

    .line 78
    .line 79
    invoke-virtual {v0}, Ljava/lang/Long;->intValue()I

    .line 80
    .line 81
    .line 82
    move-result v0

    .line 83
    invoke-direct {p0, p1, v0}, Leva;->aG(Landroid/content/res/Configuration;I)Landroid/content/Context;

    .line 84
    .line 85
    .line 86
    move-result-object p0

    .line 87
    goto :goto_1

    .line 88
    :cond_2
    const/4 p0, 0x0

    .line 89
    :goto_1
    return-object p0
.end method

.method protected final e()Landroid/view/LayoutInflater;
    .locals 3

    .line 1
    invoke-virtual {p0}, Lpki;->getBaseContext()Landroid/content/Context;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-static {v0}, Landroid/view/LayoutInflater;->from(Landroid/content/Context;)Landroid/view/LayoutInflater;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    invoke-virtual {v0, p0}, Landroid/view/LayoutInflater;->cloneInContext(Landroid/content/Context;)Landroid/view/LayoutInflater;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    new-instance v1, Loww;

    .line 14
    .line 15
    invoke-direct {v1}, Loww;-><init>()V

    .line 16
    .line 17
    .line 18
    invoke-static {v0, v1}, Lnfa;->a(Landroid/view/LayoutInflater;Landroid/support/v7/app/AppCompatViewInflater;)V

    .line 19
    .line 20
    .line 21
    new-instance v1, Lrsm;

    .line 22
    .line 23
    invoke-virtual {p0}, Lpki;->ak()Lrrd;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    new-instance v2, Lrry;

    .line 28
    .line 29
    invoke-direct {v2, p0}, Lrry;-><init>(Lrrd;)V

    .line 30
    .line 31
    .line 32
    invoke-direct {v1, v0, v2}, Lrsm;-><init>(Landroid/view/LayoutInflater;Lrrz;)V

    .line 33
    .line 34
    .line 35
    return-object v1
.end method

.method protected final f()Landroid/view/View;
    .locals 5

    .line 1
    iget-object v0, p0, Lpki;->X:Lpks;

    .line 2
    .line 3
    invoke-virtual {v0}, Lpks;->g()V

    .line 4
    .line 5
    .line 6
    sget-object v0, Lcom/google/android/libraries/inputmethod/inputview/InputView;->a:Locc;

    .line 7
    .line 8
    const v0, 0x7f0e017c

    .line 9
    .line 10
    .line 11
    const/4 v1, 0x0

    .line 12
    invoke-static {p0, v0, v1}, Landroid/view/View;->inflate(Landroid/content/Context;ILandroid/view/ViewGroup;)Landroid/view/View;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    check-cast v0, Lcom/google/android/libraries/inputmethod/inputview/InputView;

    .line 17
    .line 18
    iget-object v1, p0, Lpki;->W:Lpmf;

    .line 19
    .line 20
    iput-object v1, v0, Lcom/google/android/libraries/inputmethod/inputview/InputView;->h:Lpmf;

    .line 21
    .line 22
    sget v1, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 23
    .line 24
    const/16 v2, 0x1d

    .line 25
    .line 26
    if-ge v1, v2, :cond_0

    .line 27
    .line 28
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 29
    .line 30
    .line 31
    new-instance v1, Lpog;

    .line 32
    .line 33
    const/4 v2, 0x1

    .line 34
    invoke-direct {v1, v0, v2}, Lpog;-><init>(Ljava/lang/Object;I)V

    .line 35
    .line 36
    .line 37
    invoke-virtual {v0, v1}, Lcom/google/android/libraries/inputmethod/inputview/InputView;->post(Ljava/lang/Runnable;)Z

    .line 38
    .line 39
    .line 40
    :cond_0
    iput-object v0, p0, Lpki;->k:Lcom/google/android/libraries/inputmethod/inputview/InputView;

    .line 41
    .line 42
    sget-object v1, Lpki;->e:Locc;

    .line 43
    .line 44
    const-string v2, "onCreateInputViewInternal(): %s"

    .line 45
    .line 46
    invoke-virtual {v1, v2, v0}, Locc;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 47
    .line 48
    .line 49
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/inputview/InputView;->getPaddingLeft()I

    .line 50
    .line 51
    .line 52
    move-result v1

    .line 53
    invoke-virtual {p0}, Lpki;->getResources()Landroid/content/res/Resources;

    .line 54
    .line 55
    .line 56
    move-result-object v2

    .line 57
    const v3, 0x7f0703c0

    .line 58
    .line 59
    .line 60
    invoke-virtual {v2, v3}, Landroid/content/res/Resources;->getDimension(I)F

    .line 61
    .line 62
    .line 63
    move-result v2

    .line 64
    invoke-static {v2}, Ljava/lang/Math;->round(F)I

    .line 65
    .line 66
    .line 67
    move-result v2

    .line 68
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/inputview/InputView;->getPaddingRight()I

    .line 69
    .line 70
    .line 71
    move-result v3

    .line 72
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/inputview/InputView;->getPaddingBottom()I

    .line 73
    .line 74
    .line 75
    move-result v4

    .line 76
    invoke-virtual {v0, v1, v2, v3, v4}, Lcom/google/android/libraries/inputmethod/inputview/InputView;->setPadding(IIII)V

    .line 77
    .line 78
    .line 79
    invoke-direct {p0}, Leva;->aM()V

    .line 80
    .line 81
    .line 82
    iget-object v1, p0, Leva;->am:Lrvz;

    .line 83
    .line 84
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/inputview/InputView;->getContext()Landroid/content/Context;

    .line 85
    .line 86
    .line 87
    move-result-object v2

    .line 88
    invoke-virtual {p0}, Lpki;->getWindow()Landroid/app/Dialog;

    .line 89
    .line 90
    .line 91
    move-result-object p0

    .line 92
    invoke-virtual {p0}, Landroid/app/Dialog;->getWindow()Landroid/view/Window;

    .line 93
    .line 94
    .line 95
    move-result-object p0

    .line 96
    iput-object v2, v1, Lrvz;->c:Landroid/content/Context;

    .line 97
    .line 98
    sget v2, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 99
    .line 100
    const/16 v3, 0x1c

    .line 101
    .line 102
    if-lt v2, v3, :cond_1

    .line 103
    .line 104
    iput-object p0, v1, Lrvz;->d:Landroid/view/Window;

    .line 105
    .line 106
    :cond_1
    return-object v0
.end method

.method protected final g()Lpnt;
    .locals 3

    .line 1
    new-instance v0, Leuy;

    .line 2
    .line 3
    new-instance v1, Lipx;

    .line 4
    .line 5
    const/4 v2, 0x1

    .line 6
    invoke-direct {v1, p0, v2}, Lipx;-><init>(Ljava/lang/Object;I)V

    .line 7
    .line 8
    .line 9
    invoke-direct {v0, p0, p0, v1}, Leuy;-><init>(Leva;Lpki;Ljava/util/function/Supplier;)V

    .line 10
    .line 11
    .line 12
    return-object v0
.end method

.method protected final h()Lrrc;
    .locals 5

    .line 1
    invoke-virtual {p0}, Lpki;->ak()Lrrd;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    iget v0, v0, Lrrd;->c:I

    .line 6
    .line 7
    if-nez v0, :cond_0

    .line 8
    .line 9
    invoke-static {}, Leva;->aQ()I

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    invoke-virtual {p0}, Lpki;->ak()Lrrd;

    .line 14
    .line 15
    .line 16
    move-result-object v1

    .line 17
    iput v0, v1, Lrrd;->c:I

    .line 18
    .line 19
    :cond_0
    sget-object v1, Lrqx;->a:Lqpc;

    .line 20
    .line 21
    invoke-static {v1}, Lqpg;->f(Lqpc;)Z

    .line 22
    .line 23
    .line 24
    move-result v1

    .line 25
    if-eqz v1, :cond_1

    .line 26
    .line 27
    invoke-static {p0}, Lrrp;->w(Landroid/content/Context;)Lrrp;

    .line 28
    .line 29
    .line 30
    move-result-object v1

    .line 31
    goto :goto_0

    .line 32
    :cond_1
    invoke-virtual {p0}, Lpki;->U()Landroid/view/inputmethod/EditorInfo;

    .line 33
    .line 34
    .line 35
    move-result-object v1

    .line 36
    invoke-static {p0, v1}, Lrrp;->s(Landroid/content/Context;Landroid/view/inputmethod/EditorInfo;)Lrrp;

    .line 37
    .line 38
    .line 39
    move-result-object v1

    .line 40
    :goto_0
    invoke-virtual {p0}, Lpki;->b()I

    .line 41
    .line 42
    .line 43
    move-result v2

    .line 44
    invoke-static {}, Loap;->a()Loam;

    .line 45
    .line 46
    .line 47
    move-result-object v3

    .line 48
    new-instance v4, Lidi;

    .line 49
    .line 50
    invoke-direct {v4, p0, v1, v2, v3}, Lidi;-><init>(Landroid/content/Context;Lrrp;ILoam;)V

    .line 51
    .line 52
    .line 53
    invoke-static {}, Ltsh;->x()Ltsh;

    .line 54
    .line 55
    .line 56
    move-result-object v1

    .line 57
    iput-object v1, v4, Lidi;->a:Ltsh;

    .line 58
    .line 59
    invoke-virtual {v4, v0}, Lidi;->d(I)V

    .line 60
    .line 61
    .line 62
    iget-object p0, p0, Leva;->ap:Lpkn;

    .line 63
    .line 64
    invoke-virtual {p0}, Lpkn;->b()Z

    .line 65
    .line 66
    .line 67
    move-result v0

    .line 68
    if-eqz v0, :cond_2

    .line 69
    .line 70
    iget-object v0, p0, Lpkn;->c:Lpst;

    .line 71
    .line 72
    invoke-interface {v0}, Lpst;->t()Lpvf;

    .line 73
    .line 74
    .line 75
    move-result-object v0

    .line 76
    goto :goto_1

    .line 77
    :cond_2
    sget-object v0, Lpvf;->a:Lpvf;

    .line 78
    .line 79
    :goto_1
    iput-object v0, v4, Lidi;->c:Lpvf;

    .line 80
    .line 81
    invoke-virtual {p0}, Lpkn;->b()Z

    .line 82
    .line 83
    .line 84
    move-result v0

    .line 85
    if-eqz v0, :cond_3

    .line 86
    .line 87
    iget-object p0, p0, Lpkn;->c:Lpst;

    .line 88
    .line 89
    invoke-interface {p0}, Lpst;->e()I

    .line 90
    .line 91
    .line 92
    move-result p0

    .line 93
    goto :goto_2

    .line 94
    :cond_3
    const/4 p0, -0x1

    .line 95
    :goto_2
    iput p0, v4, Lidi;->b:I

    .line 96
    .line 97
    invoke-virtual {v4}, Lidi;->a()Lrvr;

    .line 98
    .line 99
    .line 100
    move-result-object p0

    .line 101
    return-object p0
.end method

.method protected final i()Lrre;
    .locals 2

    .line 1
    new-instance v0, Lrre;

    .line 2
    .line 3
    invoke-virtual {p0}, Lpki;->getBaseContext()Landroid/content/Context;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    invoke-virtual {p0}, Lpki;->ak()Lrrd;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    invoke-direct {v0, v1, p0}, Lrre;-><init>(Landroid/content/Context;Lrrd;)V

    .line 12
    .line 13
    .line 14
    sget p0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 15
    .line 16
    const/16 v1, 0x23

    .line 17
    .line 18
    if-ne p0, v1, :cond_0

    .line 19
    .line 20
    const/4 p0, 0x1

    .line 21
    iput-boolean p0, v0, Lrre;->a:Z

    .line 22
    .line 23
    :cond_0
    return-object v0
.end method

.method public final isInputViewShown()Z
    .locals 2

    .line 1
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 2
    .line 3
    const/16 v1, 0x1c

    .line 4
    .line 5
    if-lt v0, v1, :cond_0

    .line 6
    .line 7
    invoke-super {p0}, Lpki;->isInputViewShown()Z

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    goto :goto_0

    .line 12
    :cond_0
    invoke-super {p0}, Lpki;->isInputViewShown()Z

    .line 13
    .line 14
    .line 15
    move-result v0

    .line 16
    if-eqz v0, :cond_1

    .line 17
    .line 18
    iget-object p0, p0, Lpki;->X:Lpks;

    .line 19
    .line 20
    invoke-static {}, Lqgi;->values()[Lqgi;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    invoke-virtual {p0, v0}, Lpks;->i([Lqgi;)Z

    .line 25
    .line 26
    .line 27
    move-result p0

    .line 28
    if-nez p0, :cond_1

    .line 29
    .line 30
    const/4 p0, 0x1

    .line 31
    goto :goto_0

    .line 32
    :cond_1
    const/4 p0, 0x0

    .line 33
    :goto_0
    return p0
.end method

.method public final j()V
    .locals 5

    .line 1
    const/4 v0, 0x1

    .line 2
    iput-boolean v0, p0, Leva;->au:Z

    .line 3
    .line 4
    iget-boolean v1, p0, Leva;->av:Z

    .line 5
    .line 6
    if-eqz v1, :cond_2

    .line 7
    .line 8
    const/4 v1, 0x0

    .line 9
    iput-boolean v1, p0, Leva;->av:Z

    .line 10
    .line 11
    iget-object v1, p0, Lpki;->k:Lcom/google/android/libraries/inputmethod/inputview/InputView;

    .line 12
    .line 13
    if-eqz v1, :cond_2

    .line 14
    .line 15
    invoke-virtual {p0}, Lpki;->T()Landroid/content/Context;

    .line 16
    .line 17
    .line 18
    move-result-object v2

    .line 19
    const-string v3, "InputView.reinflateKeyboardArea"

    .line 20
    .line 21
    invoke-static {v3}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 22
    .line 23
    .line 24
    :try_start_0
    iget v3, v1, Lcom/google/android/libraries/inputmethod/inputview/InputView;->d:I

    .line 25
    .line 26
    if-eqz v3, :cond_1

    .line 27
    .line 28
    const v4, 0x7f0b05bb

    .line 29
    .line 30
    .line 31
    invoke-virtual {v1, v4}, Lcom/google/android/libraries/inputmethod/inputview/InputView;->findViewById(I)Landroid/view/View;

    .line 32
    .line 33
    .line 34
    move-result-object v4

    .line 35
    if-eqz v4, :cond_0

    .line 36
    .line 37
    invoke-virtual {v1, v4}, Lcom/google/android/libraries/inputmethod/inputview/InputView;->removeView(Landroid/view/View;)V

    .line 38
    .line 39
    .line 40
    :cond_0
    invoke-static {v2}, Landroid/view/LayoutInflater;->from(Landroid/content/Context;)Landroid/view/LayoutInflater;

    .line 41
    .line 42
    .line 43
    move-result-object v2

    .line 44
    invoke-virtual {v2, v3, v1, v0}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;Z)Landroid/view/View;

    .line 45
    .line 46
    .line 47
    const v0, 0x7f0b05be

    .line 48
    .line 49
    .line 50
    invoke-virtual {v1, v0}, Lcom/google/android/libraries/inputmethod/inputview/InputView;->findViewById(I)Landroid/view/View;

    .line 51
    .line 52
    .line 53
    move-result-object v0

    .line 54
    check-cast v0, Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;

    .line 55
    .line 56
    iput-object v0, v1, Lcom/google/android/libraries/inputmethod/inputview/InputView;->f:Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;

    .line 57
    .line 58
    const v0, 0x7f0b05df

    .line 59
    .line 60
    .line 61
    invoke-virtual {v1, v0}, Lcom/google/android/libraries/inputmethod/inputview/InputView;->findViewById(I)Landroid/view/View;

    .line 62
    .line 63
    .line 64
    move-result-object v0

    .line 65
    check-cast v0, Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;

    .line 66
    .line 67
    iput-object v0, v1, Lcom/google/android/libraries/inputmethod/inputview/InputView;->e:Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;

    .line 68
    .line 69
    const v0, 0x7f0b02d8

    .line 70
    .line 71
    .line 72
    invoke-virtual {v1, v0}, Lcom/google/android/libraries/inputmethod/inputview/InputView;->findViewById(I)Landroid/view/View;

    .line 73
    .line 74
    .line 75
    move-result-object v0

    .line 76
    check-cast v0, Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;

    .line 77
    .line 78
    iput-object v0, v1, Lcom/google/android/libraries/inputmethod/inputview/InputView;->g:Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 79
    .line 80
    :cond_1
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 81
    .line 82
    .line 83
    invoke-direct {p0, v1}, Leva;->aK(Landroid/view/View;)V

    .line 84
    .line 85
    .line 86
    iget-object v0, p0, Leva;->ap:Lpkn;

    .line 87
    .line 88
    invoke-virtual {v0}, Lpkn;->a()V

    .line 89
    .line 90
    .line 91
    goto :goto_0

    .line 92
    :catchall_0
    move-exception p0

    .line 93
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 94
    .line 95
    .line 96
    throw p0

    .line 97
    :cond_2
    :goto_0
    iget-object p0, p0, Leva;->ap:Lpkn;

    .line 98
    .line 99
    invoke-virtual {p0}, Lpkn;->b()Z

    .line 100
    .line 101
    .line 102
    move-result v0

    .line 103
    if-eqz v0, :cond_3

    .line 104
    .line 105
    iget-object p0, p0, Lpkn;->c:Lpst;

    .line 106
    .line 107
    invoke-interface {p0}, Lpst;->v()V

    .line 108
    .line 109
    .line 110
    :cond_3
    return-void
.end method

.method public final k(Lpfs;I)V
    .locals 2

    .line 1
    iget-object v0, p0, Lpki;->x:Lpfw;

    .line 2
    .line 3
    iget-object v1, p0, Lpki;->v:Lpfw;

    .line 4
    .line 5
    invoke-static {v0, v1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    iget-object v0, v1, Lpfw;->i:Lpfs;

    .line 12
    .line 13
    invoke-static {v0, p1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 14
    .line 15
    .line 16
    move-result p1

    .line 17
    if-eqz p1, :cond_0

    .line 18
    .line 19
    invoke-virtual {p0}, Lpki;->dA()Landroid/view/inputmethod/EditorInfo;

    .line 20
    .line 21
    .line 22
    move-result-object p1

    .line 23
    if-eqz p1, :cond_0

    .line 24
    .line 25
    invoke-static {p1, p2}, Leva;->ax(Landroid/view/inputmethod/EditorInfo;I)V

    .line 26
    .line 27
    .line 28
    invoke-virtual {p0, p2}, Lpki;->ap(I)V

    .line 29
    .line 30
    .line 31
    :cond_0
    return-void
.end method

.method protected final l()V
    .locals 5

    .line 1
    sget-object v0, Lpki;->d:Lxhg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lxhd;

    .line 8
    .line 9
    const/16 v1, 0x61b

    .line 10
    .line 11
    const-string v2, "GoogleInputMethodService.java"

    .line 12
    .line 13
    const-string v3, "com/google/android/libraries/inputmethod/inputservice/impl/GoogleInputMethodService"

    .line 14
    .line 15
    const-string v4, "discardAllKeyboardViewAndInputView"

    .line 16
    .line 17
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    check-cast v0, Lxhd;

    .line 22
    .line 23
    const-string v1, "discardAllKeyboardViewAndInputView()"

    .line 24
    .line 25
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 26
    .line 27
    .line 28
    sget-object v0, Lpki;->e:Locc;

    .line 29
    .line 30
    invoke-virtual {v0, v1}, Locc;->a(Ljava/lang/String;)V

    .line 31
    .line 32
    .line 33
    const/4 v0, 0x1

    .line 34
    invoke-virtual {p0, v0}, Lpki;->am(Z)V

    .line 35
    .line 36
    .line 37
    iget-object v0, p0, Lpki;->X:Lpks;

    .line 38
    .line 39
    iget-object v1, v0, Lpks;->d:[Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;

    .line 40
    .line 41
    const/4 v2, 0x0

    .line 42
    invoke-static {v1, v2}, Ljava/util/Arrays;->fill([Ljava/lang/Object;Ljava/lang/Object;)V

    .line 43
    .line 44
    .line 45
    iput-object v2, v0, Lpks;->e:Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;

    .line 46
    .line 47
    iput-object v2, v0, Lpks;->r:Lpmq;

    .line 48
    .line 49
    iget-object v0, p0, Lpki;->B:Lqyc;

    .line 50
    .line 51
    if-eqz v0, :cond_0

    .line 52
    .line 53
    invoke-virtual {v0}, Lqyc;->g()V

    .line 54
    .line 55
    .line 56
    :cond_0
    iget-object v0, p0, Lpki;->k:Lcom/google/android/libraries/inputmethod/inputview/InputView;

    .line 57
    .line 58
    if-eqz v0, :cond_1

    .line 59
    .line 60
    iput-object v2, p0, Lpki;->k:Lcom/google/android/libraries/inputmethod/inputview/InputView;

    .line 61
    .line 62
    const/4 v1, -0x1

    .line 63
    iput v1, v0, Lcom/google/android/libraries/inputmethod/inputview/InputView;->c:I

    .line 64
    .line 65
    iput-object v2, v0, Lcom/google/android/libraries/inputmethod/inputview/InputView;->e:Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;

    .line 66
    .line 67
    iput-object v2, v0, Lcom/google/android/libraries/inputmethod/inputview/InputView;->f:Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;

    .line 68
    .line 69
    iput-object v2, v0, Lcom/google/android/libraries/inputmethod/inputview/InputView;->g:Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;

    .line 70
    .line 71
    iput-object v2, v0, Lcom/google/android/libraries/inputmethod/inputview/InputView;->h:Lpmf;

    .line 72
    .line 73
    iput-object v2, v0, Lcom/google/android/libraries/inputmethod/inputview/InputView;->j:Lkar;

    .line 74
    .line 75
    :cond_1
    const/4 v0, 0x0

    .line 76
    iput-boolean v0, p0, Leva;->av:Z

    .line 77
    .line 78
    iput-object v2, p0, Leva;->aw:Lpmq;

    .line 79
    .line 80
    iput-object v2, p0, Leva;->ax:Lpmq;

    .line 81
    .line 82
    iget-object v0, p0, Leva;->ap:Lpkn;

    .line 83
    .line 84
    invoke-virtual {v0, v2}, Lpkn;->c(Lpmq;)V

    .line 85
    .line 86
    .line 87
    iget-object p0, p0, Leva;->am:Lrvz;

    .line 88
    .line 89
    invoke-virtual {p0}, Lrvz;->e()V

    .line 90
    .line 91
    .line 92
    return-void
.end method

.method public final m()V
    .locals 3

    .line 1
    invoke-virtual {p0}, Lpki;->ak()Lrrd;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {p0}, Lpki;->h()Lrrc;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    invoke-virtual {v0, v1}, Lrrd;->a(Lrrc;)V

    .line 10
    .line 11
    .line 12
    invoke-direct {p0}, Leva;->aI()V

    .line 13
    .line 14
    .line 15
    invoke-virtual {p0}, Leva;->getLayoutInflater()Landroid/view/LayoutInflater;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    instance-of v1, v0, Lrsm;

    .line 20
    .line 21
    if-eqz v1, :cond_0

    .line 22
    .line 23
    check-cast v0, Lrsm;

    .line 24
    .line 25
    iget-object v0, v0, Lrsm;->b:Lrrz;

    .line 26
    .line 27
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 28
    .line 29
    .line 30
    new-instance v1, Lqvl;

    .line 31
    .line 32
    const/4 v2, 0x7

    .line 33
    invoke-direct {v1, v0, v2}, Lqvl;-><init>(Ljava/lang/Object;I)V

    .line 34
    .line 35
    .line 36
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 37
    .line 38
    .line 39
    move-result-object v0

    .line 40
    iget-object v0, v0, Lnqa;->c:Lycf;

    .line 41
    .line 42
    invoke-interface {v0, v1}, Lycf;->hV(Ljava/lang/Runnable;)Lycb;

    .line 43
    .line 44
    .line 45
    move-result-object v0

    .line 46
    iput-object v0, p0, Leva;->ar:Ljava/util/concurrent/Future;

    .line 47
    .line 48
    :cond_0
    return-void
.end method

.method protected final n()V
    .locals 7

    .line 1
    const/4 v0, 0x1

    .line 2
    iput-boolean v0, p0, Leva;->aq:Z

    .line 3
    .line 4
    invoke-virtual {p0}, Lpki;->ak()Lrrd;

    .line 5
    .line 6
    .line 7
    move-result-object v1

    .line 8
    invoke-static {}, Leva;->aQ()I

    .line 9
    .line 10
    .line 11
    move-result v2

    .line 12
    iput v2, v1, Lrrd;->c:I

    .line 13
    .line 14
    invoke-static {}, Laakf;->l()Lpho;

    .line 15
    .line 16
    .line 17
    move-result-object v1

    .line 18
    iget-object v2, p0, Leva;->ap:Lpkn;

    .line 19
    .line 20
    invoke-virtual {v2}, Lpkn;->b()Z

    .line 21
    .line 22
    .line 23
    move-result v3

    .line 24
    if-eqz v3, :cond_0

    .line 25
    .line 26
    iget-object v0, v2, Lpkn;->c:Lpst;

    .line 27
    .line 28
    invoke-interface {v0, v1}, Lpst;->z(Lpho;)V

    .line 29
    .line 30
    .line 31
    goto :goto_0

    .line 32
    :cond_0
    iget-object v3, v2, Lpkn;->c:Lpst;

    .line 33
    .line 34
    if-eqz v3, :cond_1

    .line 35
    .line 36
    iget-object v4, v2, Lpkn;->b:Lpss;

    .line 37
    .line 38
    if-eqz v4, :cond_1

    .line 39
    .line 40
    iget-object v5, v2, Lpkn;->f:Lpmq;

    .line 41
    .line 42
    iget-boolean v6, v2, Lpkn;->e:Z

    .line 43
    .line 44
    invoke-interface {v3, v4, v1, v5, v6}, Lpst;->F(Lpss;Lpho;Lpmq;Z)V

    .line 45
    .line 46
    .line 47
    iput-boolean v0, v2, Lpkn;->d:Z

    .line 48
    .line 49
    :cond_1
    :goto_0
    const/4 v0, 0x0

    .line 50
    iput-boolean v0, p0, Leva;->aq:Z

    .line 51
    .line 52
    return-void
.end method

.method protected final o()V
    .locals 8

    .line 1
    iget-object v0, p0, Leva;->ap:Lpkn;

    .line 2
    .line 3
    iput-object p0, v0, Lpkn;->a:Landroid/content/Context;

    .line 4
    .line 5
    iput-object p0, v0, Lpkn;->b:Lpss;

    .line 6
    .line 7
    invoke-static {p0}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->getInstance(Landroid/content/Context;)Lcom/google/android/libraries/inputmethod/module/ModuleManager;

    .line 8
    .line 9
    .line 10
    move-result-object v1

    .line 11
    const-class v2, Lpst;

    .line 12
    .line 13
    invoke-virtual {v1, v2}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->b(Ljava/lang/Class;)Lqkk;

    .line 14
    .line 15
    .line 16
    move-result-object v1

    .line 17
    check-cast v1, Lpst;

    .line 18
    .line 19
    iput-object v1, v0, Lpkn;->c:Lpst;

    .line 20
    .line 21
    new-instance v0, Lpkg;

    .line 22
    .line 23
    invoke-direct {v0, p0}, Lpkg;-><init>(Lpki;)V

    .line 24
    .line 25
    .line 26
    iput-object v0, p0, Lpki;->Y:Ltsg;

    .line 27
    .line 28
    iget-object v0, p0, Lpki;->Y:Ltsg;

    .line 29
    .line 30
    sget-object v1, Lyav;->a:Lyav;

    .line 31
    .line 32
    invoke-virtual {v0, v1}, Ltsg;->d(Ljava/util/concurrent/Executor;)V

    .line 33
    .line 34
    .line 35
    iget-object v0, p0, Lpki;->P:Lpkv;

    .line 36
    .line 37
    iget-object v0, v0, Lpkv;->a:Lpkt;

    .line 38
    .line 39
    const-class v2, Lpjm;

    .line 40
    .line 41
    invoke-virtual {v0, p0, v2}, Lpkt;->a(Landroid/content/Context;Ljava/lang/Class;)V

    .line 42
    .line 43
    .line 44
    iget-object v0, p0, Lpki;->Q:Lpku;

    .line 45
    .line 46
    iget-object v0, v0, Lpku;->a:Lpkt;

    .line 47
    .line 48
    const-class v2, Lngu;

    .line 49
    .line 50
    invoke-virtual {v0, p0, v2}, Lpkt;->a(Landroid/content/Context;Ljava/lang/Class;)V

    .line 51
    .line 52
    .line 53
    new-instance v0, Lpkm;

    .line 54
    .line 55
    new-instance v2, Lsqe;

    .line 56
    .line 57
    invoke-direct {v2, p0}, Lsqe;-><init>(Lpki;)V

    .line 58
    .line 59
    .line 60
    iget-object v3, p0, Lpki;->m:Lpiq;

    .line 61
    .line 62
    invoke-virtual {p0}, Lpki;->ai()Lpfg;

    .line 63
    .line 64
    .line 65
    move-result-object v4

    .line 66
    invoke-direct {v0, p0, v2, v3, v4}, Lpkm;-><init>(Landroid/content/Context;Lsqe;Lphq;Lpfg;)V

    .line 67
    .line 68
    .line 69
    iput-object v0, p0, Lpki;->R:Lpkm;

    .line 70
    .line 71
    const/4 v0, 0x0

    .line 72
    iput-boolean v0, p0, Lpki;->C:Z

    .line 73
    .line 74
    invoke-virtual {p0}, Lpki;->m()V

    .line 75
    .line 76
    .line 77
    iget-object v2, p0, Lpki;->m:Lpiq;

    .line 78
    .line 79
    invoke-virtual {p0}, Lpki;->ad()Landroid/content/Context;

    .line 80
    .line 81
    .line 82
    move-result-object v3

    .line 83
    invoke-virtual {v2, v3}, Lpiq;->aj(Landroid/content/Context;)V

    .line 84
    .line 85
    .line 86
    new-instance v2, Lskr;

    .line 87
    .line 88
    invoke-direct {v2, p0}, Lskr;-><init>(Landroid/content/Context;)V

    .line 89
    .line 90
    .line 91
    iput-object v2, p0, Lpki;->n:Lskr;

    .line 92
    .line 93
    iget-object v2, p0, Lpki;->n:Lskr;

    .line 94
    .line 95
    invoke-virtual {v2}, Lskr;->e()Landroid/view/inputmethod/InputMethodSubtype;

    .line 96
    .line 97
    .line 98
    move-result-object v2

    .line 99
    invoke-static {v2}, Lphh;->a(Landroid/view/inputmethod/InputMethodSubtype;)V

    .line 100
    .line 101
    .line 102
    invoke-static {p0}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 103
    .line 104
    .line 105
    move-result-object v2

    .line 106
    iput-object v2, p0, Lpki;->l:Lqzm;

    .line 107
    .line 108
    new-instance v2, Lqyc;

    .line 109
    .line 110
    invoke-virtual {p0}, Lpki;->ad()Landroid/content/Context;

    .line 111
    .line 112
    .line 113
    move-result-object v3

    .line 114
    new-instance v4, Lqxo;

    .line 115
    .line 116
    invoke-direct {v4, v3, p0}, Lqxo;-><init>(Landroid/content/Context;Lqxp;)V

    .line 117
    .line 118
    .line 119
    new-instance v5, Lqyj;

    .line 120
    .line 121
    invoke-direct {v5, p0}, Lqyj;-><init>(Lqxp;)V

    .line 122
    .line 123
    .line 124
    new-instance v6, Lqxk;

    .line 125
    .line 126
    invoke-direct {v6, v3, p0}, Lqxk;-><init>(Landroid/content/Context;Lqxp;)V

    .line 127
    .line 128
    .line 129
    new-instance v7, Lqxb;

    .line 130
    .line 131
    invoke-direct {v7, v3, p0}, Lqxo;-><init>(Landroid/content/Context;Lqxp;)V

    .line 132
    .line 133
    .line 134
    invoke-direct/range {v2 .. v7}, Lqyc;-><init>(Landroid/content/Context;Lqxo;Lqyj;Lqxk;Lqxb;)V

    .line 135
    .line 136
    .line 137
    iput-object v2, p0, Lpki;->B:Lqyc;

    .line 138
    .line 139
    sget-object v2, Lobw;->b:Lobw;

    .line 140
    .line 141
    iget-object v3, p0, Lpki;->J:Lpwo;

    .line 142
    .line 143
    invoke-virtual {v2, v3}, Lobw;->a(Lobz;)V

    .line 144
    .line 145
    .line 146
    new-instance v2, Lokc;

    .line 147
    .line 148
    invoke-static {p0}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->getInstance(Landroid/content/Context;)Lcom/google/android/libraries/inputmethod/module/ModuleManager;

    .line 149
    .line 150
    .line 151
    move-result-object v3

    .line 152
    invoke-direct {v2, p0, v3, p0}, Lokc;-><init>(Landroid/content/Context;Lcom/google/android/libraries/inputmethod/module/ModuleManager;Lokd;)V

    .line 153
    .line 154
    .line 155
    iput-object v2, p0, Lpki;->I:Lokm;

    .line 156
    .line 157
    iget-object v2, p0, Lpki;->L:Lphe;

    .line 158
    .line 159
    invoke-virtual {v2, v1}, Lphe;->g(Ljava/util/concurrent/Executor;)V

    .line 160
    .line 161
    .line 162
    invoke-virtual {p0, v0}, Lpki;->au(Z)V

    .line 163
    .line 164
    .line 165
    invoke-virtual {p0}, Lpki;->getWindow()Landroid/app/Dialog;

    .line 166
    .line 167
    .line 168
    move-result-object v2

    .line 169
    invoke-virtual {v2}, Landroid/app/Dialog;->getWindow()Landroid/view/Window;

    .line 170
    .line 171
    .line 172
    move-result-object v2

    .line 173
    iget-object v3, p0, Lpki;->X:Lpks;

    .line 174
    .line 175
    iput-object v2, v3, Lpks;->m:Landroid/view/Window;

    .line 176
    .line 177
    sget v4, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 178
    .line 179
    const/16 v5, 0x1e

    .line 180
    .line 181
    if-lt v4, v5, :cond_0

    .line 182
    .line 183
    if-eqz v2, :cond_0

    .line 184
    .line 185
    invoke-virtual {v2}, Landroid/view/Window;->getDecorView()Landroid/view/View;

    .line 186
    .line 187
    .line 188
    move-result-object v2

    .line 189
    invoke-virtual {v2}, Landroid/view/View;->getViewTreeObserver()Landroid/view/ViewTreeObserver;

    .line 190
    .line 191
    .line 192
    move-result-object v2

    .line 193
    iget-object v4, v3, Lpks;->l:Landroid/view/ViewTreeObserver$OnPreDrawListener;

    .line 194
    .line 195
    invoke-virtual {v2, v4}, Landroid/view/ViewTreeObserver;->addOnPreDrawListener(Landroid/view/ViewTreeObserver$OnPreDrawListener;)V

    .line 196
    .line 197
    .line 198
    :cond_0
    iget-object v2, v3, Lpks;->i:[Z

    .line 199
    .line 200
    invoke-static {v2, v0}, Ljava/util/Arrays;->fill([ZZ)V

    .line 201
    .line 202
    .line 203
    iget-object v0, p0, Lpki;->N:Lqpl;

    .line 204
    .line 205
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 206
    .line 207
    .line 208
    move-result-object v2

    .line 209
    const-class v3, Lplv;

    .line 210
    .line 211
    invoke-virtual {v2, v0, v3, v1}, Lqpm;->a(Lqpl;Ljava/lang/Class;Ljava/util/concurrent/Executor;)Lqph;

    .line 212
    .line 213
    .line 214
    iget-object v0, p0, Lpki;->O:Lqpl;

    .line 215
    .line 216
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 217
    .line 218
    .line 219
    move-result-object v2

    .line 220
    const-class v3, Lplu;

    .line 221
    .line 222
    invoke-virtual {v2, v0, v3, v1}, Lqpm;->a(Lqpl;Ljava/lang/Class;Ljava/util/concurrent/Executor;)Lqph;

    .line 223
    .line 224
    .line 225
    iget-object v0, p0, Lpki;->aa:Lmtr;

    .line 226
    .line 227
    const-class v2, Lply;

    .line 228
    .line 229
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 230
    .line 231
    .line 232
    move-result-object v3

    .line 233
    invoke-virtual {v3, v0, v2, v1}, Lqpm;->a(Lqpl;Ljava/lang/Class;Ljava/util/concurrent/Executor;)Lqph;

    .line 234
    .line 235
    .line 236
    iget-object v0, p0, Lpki;->S:Lqco;

    .line 237
    .line 238
    invoke-virtual {v0, v1}, Lqco;->d(Ljava/util/concurrent/Executor;)V

    .line 239
    .line 240
    .line 241
    iget-object v0, p0, Lpki;->V:Lqpd;

    .line 242
    .line 243
    sget-object v2, Lnqi;->a:Lnqi;

    .line 244
    .line 245
    invoke-virtual {v0, v2}, Lqpd;->e(Ljava/util/concurrent/Executor;)V

    .line 246
    .line 247
    .line 248
    iget-object v0, p0, Lpki;->M:Lnhp;

    .line 249
    .line 250
    sget-object v2, Lnqi;->b:Lnqi;

    .line 251
    .line 252
    invoke-virtual {v0, v2}, Lnhp;->d(Ljava/util/concurrent/Executor;)V

    .line 253
    .line 254
    .line 255
    iget-object v0, p0, Lpki;->Z:Lmtr;

    .line 256
    .line 257
    const-class v3, Lplt;

    .line 258
    .line 259
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 260
    .line 261
    .line 262
    move-result-object v4

    .line 263
    invoke-virtual {v4, v0, v3, v2}, Lqpm;->e(Lqpl;Ljava/lang/Class;Ljava/util/concurrent/Executor;)V

    .line 264
    .line 265
    .line 266
    iget-object v0, p0, Leva;->al:Lqpd;

    .line 267
    .line 268
    invoke-virtual {v0, v1}, Lqpd;->e(Ljava/util/concurrent/Executor;)V

    .line 269
    .line 270
    .line 271
    iget-object p0, p0, Leva;->l:Lqzm;

    .line 272
    .line 273
    if-eqz p0, :cond_1

    .line 274
    .line 275
    sget-object v0, Leva;->af:Lxyw;

    .line 276
    .line 277
    invoke-virtual {v0}, Lxyw;->e()[I

    .line 278
    .line 279
    .line 280
    move-result-object v0

    .line 281
    sget-object v1, Lply;->a:Lqzl;

    .line 282
    .line 283
    invoke-virtual {p0, v1, v0}, Lqzm;->ab(Lqzl;[I)V

    .line 284
    .line 285
    .line 286
    :cond_1
    return-void
.end method

.method public final onAppPrivateCommand(Ljava/lang/String;Landroid/os/Bundle;)V
    .locals 4

    .line 1
    sget-object v0, Leva;->e:Locc;

    .line 2
    .line 3
    const-string v1, "onAppPrivateCommand(<action>, <data>)"

    .line 4
    .line 5
    invoke-virtual {v0, v1}, Locc;->a(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    invoke-virtual {p0}, Leva;->getCurrentInputEditorInfo()Landroid/view/inputmethod/EditorInfo;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    if-eqz v0, :cond_0

    .line 13
    .line 14
    iget-object v1, v0, Landroid/view/inputmethod/EditorInfo;->packageName:Ljava/lang/String;

    .line 15
    .line 16
    invoke-static {v1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 17
    .line 18
    .line 19
    move-result-object v1

    .line 20
    const-string v2, "."

    .line 21
    .line 22
    invoke-virtual {v1, v2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 23
    .line 24
    .line 25
    move-result-object v1

    .line 26
    invoke-virtual {p1, v1}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 27
    .line 28
    .line 29
    move-result v2

    .line 30
    if-eqz v2, :cond_0

    .line 31
    .line 32
    invoke-virtual {v1}, Ljava/lang/String;->length()I

    .line 33
    .line 34
    .line 35
    move-result v1

    .line 36
    invoke-virtual {p1, v1}, Ljava/lang/String;->substring(I)Ljava/lang/String;

    .line 37
    .line 38
    .line 39
    move-result-object v1

    .line 40
    goto :goto_0

    .line 41
    :cond_0
    move-object v1, p1

    .line 42
    :goto_0
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 43
    .line 44
    .line 45
    move-result-object v2

    .line 46
    new-instance v3, Lpln;

    .line 47
    .line 48
    invoke-direct {v3, v1, p2}, Lpln;-><init>(Ljava/lang/String;Landroid/os/Bundle;)V

    .line 49
    .line 50
    .line 51
    const-string v1, "AppPrivateCommandNotification.sendNotification->NotificationCenter.notify"

    .line 52
    .line 53
    invoke-static {v1}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 54
    .line 55
    .line 56
    :try_start_0
    invoke-virtual {v2, v3}, Lqpm;->k(Lqph;)Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 57
    .line 58
    .line 59
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 60
    .line 61
    .line 62
    const-string v1, "IME_ACTION"

    .line 63
    .line 64
    invoke-virtual {p1, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 65
    .line 66
    .line 67
    move-result p1

    .line 68
    if-eqz p1, :cond_1

    .line 69
    .line 70
    if-eqz v0, :cond_1

    .line 71
    .line 72
    invoke-virtual {p2, v1}, Landroid/os/Bundle;->getInt(Ljava/lang/String;)I

    .line 73
    .line 74
    .line 75
    move-result p1

    .line 76
    invoke-static {v0, p1}, Leva;->ax(Landroid/view/inputmethod/EditorInfo;I)V

    .line 77
    .line 78
    .line 79
    invoke-virtual {p0}, Lpki;->aE()Z

    .line 80
    .line 81
    .line 82
    move-result p2

    .line 83
    if-eqz p2, :cond_1

    .line 84
    .line 85
    invoke-virtual {p0, p1}, Lpki;->ap(I)V

    .line 86
    .line 87
    .line 88
    :cond_1
    return-void

    .line 89
    :catchall_0
    move-exception p0

    .line 90
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 91
    .line 92
    .line 93
    throw p0
.end method

.method public final onConfigurationChanged(Landroid/content/res/Configuration;)V
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    iput-boolean v0, p0, Leva;->aq:Z

    .line 3
    .line 4
    invoke-super {p0, p1}, Lpki;->onConfigurationChanged(Landroid/content/res/Configuration;)V

    .line 5
    .line 6
    .line 7
    const/4 p1, 0x0

    .line 8
    iput-boolean p1, p0, Leva;->aq:Z

    .line 9
    .line 10
    return-void
.end method

.method public final onConfigureWindow(Landroid/view/Window;ZZ)V
    .locals 7

    .line 1
    sget-object v0, Lpki;->e:Locc;

    .line 2
    .line 3
    invoke-static {p2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    invoke-static {p3}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 8
    .line 9
    .line 10
    move-result-object p3

    .line 11
    const-string v2, "onConfigureWindow(<window>, %b, %b)"

    .line 12
    .line 13
    invoke-virtual {v0, v2, v1, p3}, Locc;->c(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 14
    .line 15
    .line 16
    invoke-virtual {p0}, Lpki;->ah()Lpea;

    .line 17
    .line 18
    .line 19
    move-result-object p3

    .line 20
    if-eqz p3, :cond_0

    .line 21
    .line 22
    iget-boolean v0, p3, Lpea;->i:Z

    .line 23
    .line 24
    if-eq v0, p2, :cond_0

    .line 25
    .line 26
    iput-boolean p2, p3, Lpea;->i:Z

    .line 27
    .line 28
    iget-object v0, p3, Lpea;->s:Lpdy;

    .line 29
    .line 30
    sget-object v1, Lpdy;->b:Lpdy;

    .line 31
    .line 32
    if-ne v0, v1, :cond_0

    .line 33
    .line 34
    invoke-virtual {p3}, Lpea;->c()Lozy;

    .line 35
    .line 36
    .line 37
    move-result-object p3

    .line 38
    invoke-interface {p3, p2}, Lozy;->fP(Z)V

    .line 39
    .line 40
    .line 41
    :cond_0
    iget-object p3, p0, Lpki;->k:Lcom/google/android/libraries/inputmethod/inputview/InputView;

    .line 42
    .line 43
    if-eqz p3, :cond_1

    .line 44
    .line 45
    invoke-virtual {p3, p2}, Lcom/google/android/libraries/inputmethod/inputview/InputView;->b(Z)V

    .line 46
    .line 47
    .line 48
    :cond_1
    const/4 p2, -0x1

    .line 49
    :try_start_0
    invoke-virtual {p1, p2, p2}, Landroid/view/Window;->setLayout(II)V
    :try_end_0
    .catch Ljava/lang/IllegalArgumentException; {:try_start_0 .. :try_end_0} :catch_0

    .line 50
    .line 51
    .line 52
    goto :goto_0

    .line 53
    :catch_0
    move-exception v0

    .line 54
    move-object v6, v0

    .line 55
    sget-object p2, Lpki;->d:Lxhg;

    .line 56
    .line 57
    invoke-virtual {p2}, Lxgw;->c()Lxhu;

    .line 58
    .line 59
    .line 60
    move-result-object v0

    .line 61
    const/16 v4, 0x94c

    .line 62
    .line 63
    const-string v5, "GoogleInputMethodService.java"

    .line 64
    .line 65
    const-string v1, "Failed to update window layout."

    .line 66
    .line 67
    const-string v2, "com/google/android/libraries/inputmethod/inputservice/impl/GoogleInputMethodService"

    .line 68
    .line 69
    const-string v3, "onConfigureWindow"

    .line 70
    .line 71
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 72
    .line 73
    .line 74
    :goto_0
    iget-object p0, p0, Lpki;->T:Locb;

    .line 75
    .line 76
    invoke-virtual {p1}, Landroid/view/Window;->getDecorView()Landroid/view/View;

    .line 77
    .line 78
    .line 79
    move-result-object p2

    .line 80
    iput-object p2, p0, Locb;->a:Landroid/view/View;

    .line 81
    .line 82
    const/4 p0, 0x1

    .line 83
    new-array p0, p0, [Ljava/lang/Class;

    .line 84
    .line 85
    sget-object p2, Ljava/lang/Boolean;->TYPE:Ljava/lang/Class;

    .line 86
    .line 87
    const/4 p3, 0x0

    .line 88
    aput-object p2, p0, p3

    .line 89
    .line 90
    sget p2, Lslw;->a:I

    .line 91
    .line 92
    const-class p2, Landroid/view/Window;

    .line 93
    .line 94
    const-string v0, "setFrameRateBoostOnTouchEnabled"

    .line 95
    .line 96
    :try_start_1
    invoke-virtual {p2, v0, p0}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    .line 97
    .line 98
    .line 99
    move-result-object p0
    :try_end_1
    .catch Ljava/lang/NoSuchMethodException; {:try_start_1 .. :try_end_1} :catch_1

    .line 100
    goto :goto_1

    .line 101
    :catch_1
    const/4 p0, 0x0

    .line 102
    :goto_1
    if-eqz p0, :cond_2

    .line 103
    .line 104
    if-eqz p1, :cond_2

    .line 105
    .line 106
    sget p0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 107
    .line 108
    const/16 p2, 0x23

    .line 109
    .line 110
    if-lt p0, p2, :cond_2

    .line 111
    .line 112
    :try_start_2
    invoke-static {p1, p3}, Lmr$$ExternalSyntheticApiModelOutline1;->m(Landroid/view/Window;Z)V
    :try_end_2
    .catch Ljava/lang/RuntimeException; {:try_start_2 .. :try_end_2} :catch_2

    .line 113
    .line 114
    .line 115
    goto :goto_2

    .line 116
    :catch_2
    move-exception v0

    .line 117
    move-object v5, v0

    .line 118
    sget-object p0, Leva;->ab:Lxhg;

    .line 119
    .line 120
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 121
    .line 122
    .line 123
    move-result-object v0

    .line 124
    const/16 v3, 0x123

    .line 125
    .line 126
    const-string v4, "LatinInputMethodServiceBase.java"

    .line 127
    .line 128
    const-string v1, "com/google/android/apps/inputmethod/latin/LatinInputMethodServiceBase"

    .line 129
    .line 130
    const-string v2, "onConfigureWindow"

    .line 131
    .line 132
    invoke-static/range {v0 .. v5}, Ldkc;->g(Lxhu;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 133
    .line 134
    .line 135
    :cond_2
    :goto_2
    return-void
.end method

.method public final onCreateExtractTextView()Landroid/view/View;
    .locals 7

    .line 1
    new-instance v0, Loku;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object v0, p0, Leva;->ak:Loku;

    .line 7
    .line 8
    sget-object v1, Lohu;->instance:Lohu;

    .line 9
    .line 10
    invoke-virtual {v1}, Lohu;->i()Z

    .line 11
    .line 12
    .line 13
    move-result v1

    .line 14
    const/4 v2, 0x1

    .line 15
    if-eqz v1, :cond_0

    .line 16
    .line 17
    new-instance v1, Loks;

    .line 18
    .line 19
    const/4 v3, 0x0

    .line 20
    invoke-direct {v1, v3}, Loks;-><init>(I)V

    .line 21
    .line 22
    .line 23
    iput-object v1, v0, Loku;->c:Lokt;

    .line 24
    .line 25
    goto :goto_0

    .line 26
    :cond_0
    sget-object v1, Loku;->a:Lxhg;

    .line 27
    .line 28
    invoke-virtual {v1}, Lxgw;->d()Lxhu;

    .line 29
    .line 30
    .line 31
    move-result-object v1

    .line 32
    check-cast v1, Lxhd;

    .line 33
    .line 34
    const/16 v3, 0x60

    .line 35
    .line 36
    const-string v4, "ExtractTextViewHelper.java"

    .line 37
    .line 38
    const-string v5, "com/google/android/libraries/inputmethod/extracttextview/ExtractTextViewHelper"

    .line 39
    .line 40
    const-string v6, "onCreateExtractTextView"

    .line 41
    .line 42
    invoke-interface {v1, v5, v6, v3, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 43
    .line 44
    .line 45
    move-result-object v1

    .line 46
    check-cast v1, Lxhd;

    .line 47
    .line 48
    const-string v3, "EmojiCompat is not yet initialized."

    .line 49
    .line 50
    invoke-interface {v1, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 51
    .line 52
    .line 53
    new-instance v1, Loks;

    .line 54
    .line 55
    invoke-direct {v1, v2}, Loks;-><init>(I)V

    .line 56
    .line 57
    .line 58
    iput-object v1, v0, Loku;->c:Lokt;

    .line 59
    .line 60
    :goto_0
    iget-object v1, v0, Loku;->c:Lokt;

    .line 61
    .line 62
    invoke-interface {v1, p0}, Lokt;->a(Landroid/inputmethodservice/InputMethodService;)Landroid/view/View;

    .line 63
    .line 64
    .line 65
    move-result-object v1

    .line 66
    sget-object v3, Loku;->b:Lomh;

    .line 67
    .line 68
    invoke-interface {v3}, Lomh;->g()Ljava/lang/Object;

    .line 69
    .line 70
    .line 71
    move-result-object v3

    .line 72
    check-cast v3, Ljava/lang/Boolean;

    .line 73
    .line 74
    invoke-virtual {v3}, Ljava/lang/Boolean;->booleanValue()Z

    .line 75
    .line 76
    .line 77
    move-result v3

    .line 78
    if-eqz v3, :cond_3

    .line 79
    .line 80
    new-instance v3, Lkgz;

    .line 81
    .line 82
    const/4 v4, 0x3

    .line 83
    invoke-direct {v3, v4}, Lkgz;-><init>(I)V

    .line 84
    .line 85
    .line 86
    sget-object v4, Lboz;->a:[I

    .line 87
    .line 88
    invoke-static {v1, v3}, Lbop;->c(Landroid/view/View;Lbnw;)V

    .line 89
    .line 90
    .line 91
    invoke-virtual {p0}, Landroid/inputmethodservice/InputMethodService;->getWindow()Landroid/app/Dialog;

    .line 92
    .line 93
    .line 94
    move-result-object p0

    .line 95
    if-nez p0, :cond_1

    .line 96
    .line 97
    const/4 p0, 0x0

    .line 98
    goto :goto_1

    .line 99
    :cond_1
    invoke-virtual {p0}, Landroid/app/Dialog;->getWindow()Landroid/view/Window;

    .line 100
    .line 101
    .line 102
    move-result-object p0

    .line 103
    :goto_1
    if-eqz p0, :cond_2

    .line 104
    .line 105
    invoke-virtual {p0}, Landroid/view/Window;->getDecorView()Landroid/view/View;

    .line 106
    .line 107
    .line 108
    move-result-object p0

    .line 109
    invoke-static {p0}, Lboq;->a(Landroid/view/View;)Lbqj;

    .line 110
    .line 111
    .line 112
    move-result-object p0

    .line 113
    if-eqz p0, :cond_2

    .line 114
    .line 115
    invoke-static {v1, p0}, Loku;->a(Landroid/view/View;Lbqj;)V

    .line 116
    .line 117
    .line 118
    :cond_2
    new-instance p0, Lvro;

    .line 119
    .line 120
    invoke-direct {p0, v2}, Lvro;-><init>(I)V

    .line 121
    .line 122
    .line 123
    invoke-virtual {v1, p0}, Landroid/view/View;->addOnAttachStateChangeListener(Landroid/view/View$OnAttachStateChangeListener;)V

    .line 124
    .line 125
    .line 126
    :cond_3
    iput-object v1, v0, Loku;->d:Landroid/view/View;

    .line 127
    .line 128
    return-object v1
.end method

.method public final onCreateInlineSuggestionsRequest(Landroid/os/Bundle;)Landroid/view/inputmethod/InlineSuggestionsRequest;
    .locals 0

    .line 1
    sget-object p1, Leva;->ad:Lomh;

    .line 2
    .line 3
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    check-cast p1, Ljava/lang/Boolean;

    .line 8
    .line 9
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 10
    .line 11
    .line 12
    move-result p1

    .line 13
    if-eqz p1, :cond_0

    .line 14
    .line 15
    const/4 p0, 0x0

    .line 16
    goto :goto_0

    .line 17
    :cond_0
    iget-object p1, p0, Lpki;->P:Lpkv;

    .line 18
    .line 19
    invoke-virtual {p0}, Lpki;->T()Landroid/content/Context;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    invoke-virtual {p1, p0}, Lpkv;->e(Landroid/content/Context;)Landroid/view/inputmethod/InlineSuggestionsRequest;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    :goto_0
    return-object p0
.end method

.method public final onCustomImeSwitcherButtonRequestedVisible(Z)V
    .locals 1

    .line 1
    iget-object p0, p0, Leva;->ap:Lpkn;

    .line 2
    .line 3
    iput-boolean p1, p0, Lpkn;->e:Z

    .line 4
    .line 5
    invoke-virtual {p0}, Lpkn;->b()Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    iget-object p0, p0, Lpkn;->c:Lpst;

    .line 12
    .line 13
    invoke-interface {p0, p1}, Lpst;->w(Z)V

    .line 14
    .line 15
    .line 16
    :cond_0
    return-void
.end method

.method public final onEvaluateInputViewShown()Z
    .locals 3

    .line 1
    invoke-super {p0}, Lpki;->onEvaluateInputViewShown()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0}, Lpki;->aD()Z

    .line 8
    .line 9
    .line 10
    move-result v1

    .line 11
    if-nez v1, :cond_0

    .line 12
    .line 13
    invoke-virtual {p0}, Lpki;->U()Landroid/view/inputmethod/EditorInfo;

    .line 14
    .line 15
    .line 16
    move-result-object v1

    .line 17
    invoke-direct {p0, v1}, Leva;->aO(Landroid/view/inputmethod/EditorInfo;)Z

    .line 18
    .line 19
    .line 20
    move-result v2

    .line 21
    if-eqz v2, :cond_0

    .line 22
    .line 23
    invoke-direct {p0}, Leva;->aJ()V

    .line 24
    .line 25
    .line 26
    iput-object v1, p0, Leva;->ah:Landroid/view/inputmethod/EditorInfo;

    .line 27
    .line 28
    const/4 v0, 0x0

    .line 29
    :cond_0
    return v0
.end method

.method public final onFinishStylusHandwriting()V
    .locals 1

    .line 1
    iget-object v0, p0, Leva;->aj:Lrjr;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-interface {v0}, Lrjr;->a()V

    .line 6
    .line 7
    .line 8
    :cond_0
    invoke-virtual {p0}, Lpki;->aB()Z

    .line 9
    .line 10
    .line 11
    move-result v0

    .line 12
    if-nez v0, :cond_1

    .line 13
    .line 14
    invoke-virtual {p0}, Lpki;->aw()V

    .line 15
    .line 16
    .line 17
    :cond_1
    return-void
.end method

.method public final onKeyDown(ILandroid/view/KeyEvent;)Z
    .locals 7

    .line 1
    invoke-super {p0, p1, p2}, Lpki;->onKeyDown(ILandroid/view/KeyEvent;)Z

    .line 2
    .line 3
    .line 4
    move-result p2

    .line 5
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 6
    .line 7
    const/16 v1, 0x25

    .line 8
    .line 9
    const/4 v2, 0x0

    .line 10
    const/4 v3, 0x1

    .line 11
    if-lt v0, v1, :cond_3

    .line 12
    .line 13
    const/16 v0, 0x154

    .line 14
    .line 15
    if-ne p1, v0, :cond_3

    .line 16
    .line 17
    sget-object p1, Lrhi;->c:Lomh;

    .line 18
    .line 19
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 20
    .line 21
    .line 22
    move-result-object p1

    .line 23
    check-cast p1, Ljava/lang/Boolean;

    .line 24
    .line 25
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 26
    .line 27
    .line 28
    move-result p1

    .line 29
    if-eqz p1, :cond_2

    .line 30
    .line 31
    invoke-virtual {p0}, Lpki;->aB()Z

    .line 32
    .line 33
    .line 34
    move-result p1

    .line 35
    if-eqz p1, :cond_0

    .line 36
    .line 37
    invoke-virtual {p0}, Lpki;->T()Landroid/content/Context;

    .line 38
    .line 39
    .line 40
    move-result-object p1

    .line 41
    goto :goto_0

    .line 42
    :cond_0
    invoke-virtual {p0}, Lpki;->ad()Landroid/content/Context;

    .line 43
    .line 44
    .line 45
    move-result-object p1

    .line 46
    :goto_0
    new-instance v1, Lkdm;

    .line 47
    .line 48
    invoke-direct {v1, p1}, Lkdm;-><init>(Landroid/content/Context;)V

    .line 49
    .line 50
    .line 51
    invoke-virtual {p0}, Lpki;->aB()Z

    .line 52
    .line 53
    .line 54
    move-result p1

    .line 55
    iget-object v4, v1, Lkdm;->b:Landroid/content/Context;

    .line 56
    .line 57
    invoke-static {v4}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 58
    .line 59
    .line 60
    move-result-object v4

    .line 61
    const-string v5, "getPublic(...)"

    .line 62
    .line 63
    invoke-static {v4, v5}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 64
    .line 65
    .line 66
    const v5, 0x7f14099f

    .line 67
    .line 68
    .line 69
    invoke-virtual {v4, v5, v2}, Lcgm;->x(IZ)Z

    .line 70
    .line 71
    .line 72
    move-result v4

    .line 73
    if-nez v4, :cond_1

    .line 74
    .line 75
    sget-boolean v4, Lkdm;->a:Z

    .line 76
    .line 77
    if-nez v4, :cond_1

    .line 78
    .line 79
    sput-boolean v3, Lkdm;->a:Z

    .line 80
    .line 81
    sget-object v4, Lnqi;->b:Lnqi;

    .line 82
    .line 83
    new-instance v5, Lefj;

    .line 84
    .line 85
    const/16 v6, 0x8

    .line 86
    .line 87
    invoke-direct {v5, v1, p1, v6}, Lefj;-><init>(Ljava/lang/Object;ZI)V

    .line 88
    .line 89
    .line 90
    invoke-interface {v4, v5}, Lycf;->execute(Ljava/lang/Runnable;)V

    .line 91
    .line 92
    .line 93
    :cond_1
    if-nez p2, :cond_2

    .line 94
    .line 95
    invoke-virtual {p0}, Lpki;->aB()Z

    .line 96
    .line 97
    .line 98
    move-result p1

    .line 99
    if-eqz p1, :cond_4

    .line 100
    .line 101
    :cond_2
    move p1, v0

    .line 102
    :cond_3
    if-nez p2, :cond_5

    .line 103
    .line 104
    invoke-virtual {p0}, Lpki;->aB()Z

    .line 105
    .line 106
    .line 107
    move-result v0

    .line 108
    if-nez v0, :cond_5

    .line 109
    .line 110
    invoke-static {}, Lvki;->aE()Z

    .line 111
    .line 112
    .line 113
    move-result v0

    .line 114
    if-eqz v0, :cond_5

    .line 115
    .line 116
    const/16 v0, 0x13f

    .line 117
    .line 118
    if-ne p1, v0, :cond_5

    .line 119
    .line 120
    invoke-virtual {p0}, Lpki;->ad()Landroid/content/Context;

    .line 121
    .line 122
    .line 123
    move-result-object p0

    .line 124
    const p1, 0x7f14029f

    .line 125
    .line 126
    .line 127
    new-array p2, v2, [Ljava/lang/Object;

    .line 128
    .line 129
    invoke-static {p0, v3, p1, p2}, Lnrp;->ai(Landroid/content/Context;II[Ljava/lang/Object;)V

    .line 130
    .line 131
    .line 132
    :cond_4
    move p2, v3

    .line 133
    :cond_5
    return p2
.end method

.method public final onKeyUp(ILandroid/view/KeyEvent;)Z
    .locals 5

    .line 1
    invoke-static {p1}, Lqfa;->b(I)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x1

    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    invoke-static {p1}, Lqez;->d(I)Z

    .line 9
    .line 10
    .line 11
    move-result v0

    .line 12
    if-eqz v0, :cond_2

    .line 13
    .line 14
    :cond_0
    invoke-virtual {p2}, Landroid/view/KeyEvent;->isCapsLockOn()Z

    .line 15
    .line 16
    .line 17
    move-result v0

    .line 18
    const/16 v2, 0x73

    .line 19
    .line 20
    if-ne p1, v2, :cond_1

    .line 21
    .line 22
    move v2, v1

    .line 23
    goto :goto_0

    .line 24
    :cond_1
    const/4 v2, 0x0

    .line 25
    :goto_0
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 26
    .line 27
    .line 28
    move-result-object v3

    .line 29
    new-instance v4, Lplp;

    .line 30
    .line 31
    invoke-direct {v4, v0, v2}, Lplp;-><init>(ZZ)V

    .line 32
    .line 33
    .line 34
    const-string v0, "CapsLockStateNotification.notifyCapsLockState->NotificationCenter.notify"

    .line 35
    .line 36
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 37
    .line 38
    .line 39
    :try_start_0
    invoke-virtual {v3, v4}, Lqpm;->k(Lqph;)Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 40
    .line 41
    .line 42
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 43
    .line 44
    .line 45
    :cond_2
    invoke-super {p0, p1, p2}, Lpki;->onKeyUp(ILandroid/view/KeyEvent;)Z

    .line 46
    .line 47
    .line 48
    move-result v0

    .line 49
    const/4 v2, 0x4

    .line 50
    if-ne p1, v2, :cond_3

    .line 51
    .line 52
    sget-object p1, Leva;->ac:Lomh;

    .line 53
    .line 54
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 55
    .line 56
    .line 57
    move-result-object p1

    .line 58
    check-cast p1, Ljava/lang/Boolean;

    .line 59
    .line 60
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 61
    .line 62
    .line 63
    move-result p1

    .line 64
    if-eqz p1, :cond_3

    .line 65
    .line 66
    invoke-virtual {p2}, Landroid/view/KeyEvent;->isTracking()Z

    .line 67
    .line 68
    .line 69
    move-result p1

    .line 70
    if-eqz p1, :cond_3

    .line 71
    .line 72
    if-eqz v0, :cond_3

    .line 73
    .line 74
    invoke-static {}, Lmtq;->C()Z

    .line 75
    .line 76
    .line 77
    move-result p1

    .line 78
    if-eqz p1, :cond_3

    .line 79
    .line 80
    sget-object p1, Leva;->ab:Lxhg;

    .line 81
    .line 82
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 83
    .line 84
    .line 85
    move-result-object p1

    .line 86
    check-cast p1, Lxhd;

    .line 87
    .line 88
    const/16 p2, 0x3d0

    .line 89
    .line 90
    const-string v0, "LatinInputMethodServiceBase.java"

    .line 91
    .line 92
    const-string v3, "com/google/android/apps/inputmethod/latin/LatinInputMethodServiceBase"

    .line 93
    .line 94
    const-string v4, "onKeyUp"

    .line 95
    .line 96
    invoke-interface {p1, v3, v4, p2, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 97
    .line 98
    .line 99
    move-result-object p1

    .line 100
    check-cast p1, Lxhd;

    .line 101
    .line 102
    const-string p2, "for OnBackCallback: simulate KEYCODE_BACK on IC"

    .line 103
    .line 104
    invoke-interface {p1, p2}, Lxhd;->t(Ljava/lang/String;)V

    .line 105
    .line 106
    .line 107
    invoke-virtual {p0, v2}, Leva;->sendDownUpKeyEvents(I)V

    .line 108
    .line 109
    .line 110
    goto :goto_1

    .line 111
    :cond_3
    move v1, v0

    .line 112
    :goto_1
    return v1

    .line 113
    :catchall_0
    move-exception p0

    .line 114
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 115
    .line 116
    .line 117
    throw p0
.end method

.method public final onPrepareStylusHandwriting()V
    .locals 0

    .line 1
    invoke-direct {p0}, Leva;->aL()V

    .line 2
    .line 3
    .line 4
    iget-object p0, p0, Leva;->aj:Lrjr;

    .line 5
    .line 6
    if-eqz p0, :cond_0

    .line 7
    .line 8
    invoke-interface {p0}, Lrjr;->u()V

    .line 9
    .line 10
    .line 11
    :cond_0
    return-void
.end method

.method public final onShowInputRequested(IZ)Z
    .locals 0

    .line 1
    invoke-super {p0, p1, p2}, Lpki;->onShowInputRequested(IZ)Z

    .line 2
    .line 3
    .line 4
    const/4 p0, 0x1

    .line 5
    return p0
.end method

.method public final onStartConnectionlessStylusHandwriting(ILandroid/view/inputmethod/CursorAnchorInfo;)Z
    .locals 1

    .line 1
    invoke-direct {p0}, Leva;->aL()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Leva;->aj:Lrjr;

    .line 5
    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    invoke-virtual {p0}, Leva;->getCurrentInputEditorInfo()Landroid/view/inputmethod/EditorInfo;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    invoke-interface {v0, p0, p1, p2}, Lrjr;->E(Landroid/view/inputmethod/EditorInfo;ILandroid/view/inputmethod/CursorAnchorInfo;)Z

    .line 13
    .line 14
    .line 15
    move-result p0

    .line 16
    goto :goto_0

    .line 17
    :cond_0
    const/4 p0, 0x0

    .line 18
    :goto_0
    return p0
.end method

.method public final onStartStylusHandwriting()Z
    .locals 4

    .line 1
    invoke-direct {p0}, Leva;->aL()V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0}, Lpki;->aB()Z

    .line 5
    .line 6
    .line 7
    move-result v0

    .line 8
    if-nez v0, :cond_0

    .line 9
    .line 10
    invoke-virtual {p0}, Lpki;->av()V

    .line 11
    .line 12
    .line 13
    :cond_0
    iget-object v0, p0, Leva;->aj:Lrjr;

    .line 14
    .line 15
    const/4 v1, 0x0

    .line 16
    const/4 v2, 0x1

    .line 17
    if-eqz v0, :cond_1

    .line 18
    .line 19
    iget-object v3, p0, Lpki;->u:Lpfg;

    .line 20
    .line 21
    invoke-interface {v0, v3}, Lrjr;->F(Lpfg;)Z

    .line 22
    .line 23
    .line 24
    move-result v0

    .line 25
    if-eqz v0, :cond_1

    .line 26
    .line 27
    move v1, v2

    .line 28
    :cond_1
    if-eqz v1, :cond_2

    .line 29
    .line 30
    invoke-virtual {p0}, Lpki;->aE()Z

    .line 31
    .line 32
    .line 33
    move-result v0

    .line 34
    if-nez v0, :cond_2

    .line 35
    .line 36
    invoke-virtual {p0, v2}, Lpki;->onViewClicked(Z)V

    .line 37
    .line 38
    .line 39
    goto :goto_0

    .line 40
    :cond_2
    move v2, v1

    .line 41
    :goto_0
    return v2
.end method

.method public final onStylusHandwritingMotionEvent(Landroid/view/MotionEvent;)V
    .locals 0

    .line 1
    iget-object p0, p0, Leva;->aj:Lrjr;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-interface {p0, p1}, Lrjr;->d(Landroid/view/MotionEvent;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    return-void
.end method

.method public final onUpdateEditorToolType(I)V
    .locals 0

    .line 1
    invoke-direct {p0}, Leva;->aL()V

    .line 2
    .line 3
    .line 4
    iget-object p0, p0, Leva;->aj:Lrjr;

    .line 5
    .line 6
    if-eqz p0, :cond_0

    .line 7
    .line 8
    invoke-interface {p0, p1}, Lrjr;->w(I)V

    .line 9
    .line 10
    .line 11
    :cond_0
    return-void
.end method

.method public final onUpdateExtractingViews(Landroid/view/inputmethod/EditorInfo;)V
    .locals 2

    .line 1
    iget-object v0, p0, Leva;->ak:Loku;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    invoke-super {p0, p1}, Lpki;->onUpdateExtractingViews(Landroid/view/inputmethod/EditorInfo;)V

    .line 6
    .line 7
    .line 8
    goto :goto_0

    .line 9
    :cond_0
    iget-object v1, v0, Loku;->d:Landroid/view/View;

    .line 10
    .line 11
    iget-object v0, v0, Loku;->c:Lokt;

    .line 12
    .line 13
    if-eqz v0, :cond_1

    .line 14
    .line 15
    if-eqz v1, :cond_1

    .line 16
    .line 17
    invoke-interface {v0, v1, p0, p1}, Lokt;->b(Landroid/view/View;Landroid/inputmethodservice/InputMethodService;Landroid/view/inputmethod/EditorInfo;)V

    .line 18
    .line 19
    .line 20
    :cond_1
    :goto_0
    return-void
.end method

.method public final onUpdateExtractingVisibility(Landroid/view/inputmethod/EditorInfo;)V
    .locals 1

    .line 1
    sget-object v0, Leva;->ae:Lomh;

    .line 2
    .line 3
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Ljava/lang/Boolean;

    .line 8
    .line 9
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-eqz v0, :cond_0

    .line 14
    .line 15
    const/4 p1, 0x1

    .line 16
    invoke-virtual {p0, p1}, Leva;->setExtractViewShown(Z)V

    .line 17
    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    invoke-super {p0, p1}, Lpki;->onUpdateExtractingVisibility(Landroid/view/inputmethod/EditorInfo;)V

    .line 21
    .line 22
    .line 23
    :goto_0
    return-void
.end method

.method protected final p(Lpho;Z)V
    .locals 22

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    invoke-direct {v0}, Leva;->aH()Ljava/lang/String;

    .line 6
    .line 7
    .line 8
    move-result-object v2

    .line 9
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 10
    .line 11
    .line 12
    move-result-wide v3

    .line 13
    if-eqz v1, :cond_0

    .line 14
    .line 15
    iget-object v7, v0, Lpki;->K:Lpho;

    .line 16
    .line 17
    invoke-interface {v1, v7}, Lpho;->y(Lpho;)Z

    .line 18
    .line 19
    .line 20
    move-result v7

    .line 21
    if-eqz v7, :cond_0

    .line 22
    .line 23
    const/4 v7, 0x0

    .line 24
    goto :goto_0

    .line 25
    :cond_0
    const/4 v7, 0x1

    .line 26
    :goto_0
    iget-object v8, v0, Lpki;->z:Landroid/content/Context;

    .line 27
    .line 28
    invoke-virtual {v0}, Lpki;->T()Landroid/content/Context;

    .line 29
    .line 30
    .line 31
    move-result-object v9

    .line 32
    invoke-static {v8, v9}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 33
    .line 34
    .line 35
    move-result v8

    .line 36
    xor-int/lit8 v9, v8, 0x1

    .line 37
    .line 38
    invoke-virtual {v0}, Lpki;->dM()Lrrc;

    .line 39
    .line 40
    .line 41
    move-result-object v10

    .line 42
    if-eqz v10, :cond_1

    .line 43
    .line 44
    check-cast v10, Lrvr;

    .line 45
    .line 46
    iget-object v10, v10, Lrvr;->c:Ljava/lang/String;

    .line 47
    .line 48
    goto :goto_1

    .line 49
    :cond_1
    const/4 v10, 0x0

    .line 50
    :goto_1
    iget-object v12, v0, Lpki;->A:Ljava/lang/String;

    .line 51
    .line 52
    invoke-static {v12, v10}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 53
    .line 54
    .line 55
    move-result v12

    .line 56
    sget-object v13, Lpki;->d:Lxhg;

    .line 57
    .line 58
    invoke-virtual {v13}, Lxgw;->b()Lxhu;

    .line 59
    .line 60
    .line 61
    move-result-object v14

    .line 62
    check-cast v14, Lxhd;

    .line 63
    .line 64
    const/16 v15, 0xaf2

    .line 65
    .line 66
    const-string v11, "com/google/android/libraries/inputmethod/inputservice/impl/GoogleInputMethodService"

    .line 67
    .line 68
    const/16 v16, 0x0

    .line 69
    .line 70
    const-string v5, "onCurrentInputMethodEntryChanged"

    .line 71
    .line 72
    const-string v6, "GoogleInputMethodService.java"

    .line 73
    .line 74
    invoke-interface {v14, v11, v5, v15, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 75
    .line 76
    .line 77
    move-result-object v14

    .line 78
    check-cast v14, Lxhd;

    .line 79
    .line 80
    invoke-static/range {p2 .. p2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 81
    .line 82
    .line 83
    move-result-object v15

    .line 84
    move-wide/from16 v18, v3

    .line 85
    .line 86
    invoke-static {v7}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 87
    .line 88
    .line 89
    move-result-object v3

    .line 90
    invoke-static {v9}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 91
    .line 92
    .line 93
    move-result-object v4

    .line 94
    const-string v9, "onCurrentInputMethodEntryChanged(): imeDefsChanged=%s, entryLanguageVariantChanged=%s, keyboardContextChanged=%s"

    .line 95
    .line 96
    invoke-interface {v14, v9, v15, v3, v4}, Lxhd;->O(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 97
    .line 98
    .line 99
    sget-object v9, Lpki;->e:Locc;

    .line 100
    .line 101
    move-object/from16 v17, v4

    .line 102
    .line 103
    const/4 v14, 0x1

    .line 104
    new-array v4, v14, [Ljava/lang/Object;

    .line 105
    .line 106
    aput-object v17, v4, v16

    .line 107
    .line 108
    move/from16 v20, v14

    .line 109
    .line 110
    const/4 v14, 0x4

    .line 111
    new-array v14, v14, [Ljava/lang/Object;

    .line 112
    .line 113
    const/16 v21, 0x3

    .line 114
    .line 115
    aput-object v17, v14, v21

    .line 116
    .line 117
    move/from16 v21, v7

    .line 118
    .line 119
    const-string v7, "onCurrentInputMethodEntryChanged(): imeDefsChanged=%s, entryLanguageVariantChanged=%s, themedContextChanged=%s"

    .line 120
    .line 121
    invoke-virtual {v9, v7, v15, v3, v4}, Locc;->d(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;[Ljava/lang/Object;)V

    .line 122
    .line 123
    .line 124
    aput-object v15, v14, v20

    .line 125
    .line 126
    const/4 v4, 0x2

    .line 127
    aput-object v3, v14, v4

    .line 128
    .line 129
    sget v3, Lqht;->a:I

    .line 130
    .line 131
    sget-object v3, Lqhw;->e:Ljava/util/concurrent/atomic/AtomicReference;

    .line 132
    .line 133
    invoke-virtual {v3}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 134
    .line 135
    .line 136
    move-result-object v4

    .line 137
    check-cast v4, Lqhw;

    .line 138
    .line 139
    sget-object v7, Lpir;->f:Lpir;

    .line 140
    .line 141
    aput-object v1, v14, v16

    .line 142
    .line 143
    invoke-interface {v4, v7, v14}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 144
    .line 145
    .line 146
    invoke-virtual {v0}, Lpki;->T()Landroid/content/Context;

    .line 147
    .line 148
    .line 149
    move-result-object v4

    .line 150
    iput-object v4, v0, Lpki;->z:Landroid/content/Context;

    .line 151
    .line 152
    iput-object v10, v0, Lpki;->A:Ljava/lang/String;

    .line 153
    .line 154
    if-eqz p2, :cond_2

    .line 155
    .line 156
    iget-object v4, v0, Lpki;->K:Lpho;

    .line 157
    .line 158
    invoke-static {v1, v4}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 159
    .line 160
    .line 161
    move-result v4

    .line 162
    if-eqz v4, :cond_2

    .line 163
    .line 164
    if-eqz v8, :cond_2

    .line 165
    .line 166
    if-eqz v12, :cond_2

    .line 167
    .line 168
    iget-boolean v4, v0, Lpki;->o:Z

    .line 169
    .line 170
    if-nez v4, :cond_2

    .line 171
    .line 172
    invoke-virtual {v13}, Lxgw;->b()Lxhu;

    .line 173
    .line 174
    .line 175
    move-result-object v1

    .line 176
    check-cast v1, Lxhd;

    .line 177
    .line 178
    const/16 v4, 0xb09

    .line 179
    .line 180
    invoke-interface {v1, v11, v5, v4, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 181
    .line 182
    .line 183
    move-result-object v1

    .line 184
    check-cast v1, Lxhd;

    .line 185
    .line 186
    const-string v4, "Skip GIMS re-init; additional ImeDefs will be/were loaded by callback."

    .line 187
    .line 188
    invoke-interface {v1, v4}, Lxhd;->t(Ljava/lang/String;)V

    .line 189
    .line 190
    .line 191
    goto/16 :goto_4

    .line 192
    .line 193
    :cond_2
    if-nez p2, :cond_4

    .line 194
    .line 195
    if-nez v21, :cond_4

    .line 196
    .line 197
    if-eqz v8, :cond_4

    .line 198
    .line 199
    invoke-virtual {v13}, Lxgw;->b()Lxhu;

    .line 200
    .line 201
    .line 202
    move-result-object v1

    .line 203
    check-cast v1, Lxhd;

    .line 204
    .line 205
    const/16 v4, 0xb0d

    .line 206
    .line 207
    invoke-interface {v1, v11, v5, v4, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 208
    .line 209
    .line 210
    move-result-object v1

    .line 211
    check-cast v1, Lxhd;

    .line 212
    .line 213
    const-string v4, "Skip the entry change as the input method entry is consider as not changed."

    .line 214
    .line 215
    invoke-interface {v1, v4}, Lxhd;->t(Ljava/lang/String;)V

    .line 216
    .line 217
    .line 218
    iget-boolean v1, v0, Lpki;->o:Z

    .line 219
    .line 220
    if-eqz v1, :cond_3

    .line 221
    .line 222
    invoke-super {v0}, Lpki;->aq()V

    .line 223
    .line 224
    .line 225
    goto :goto_4

    .line 226
    :cond_3
    if-nez v12, :cond_9

    .line 227
    .line 228
    const/4 v14, 0x1

    .line 229
    invoke-virtual {v0, v14}, Lpki;->am(Z)V

    .line 230
    .line 231
    .line 232
    goto :goto_4

    .line 233
    :cond_4
    if-eqz v1, :cond_5

    .line 234
    .line 235
    invoke-interface {v1}, Lpho;->a()Landroid/content/Context;

    .line 236
    .line 237
    .line 238
    move-result-object v4

    .line 239
    goto :goto_2

    .line 240
    :cond_5
    const/4 v4, 0x0

    .line 241
    :goto_2
    iget-object v5, v0, Lpki;->p:Lmqv;

    .line 242
    .line 243
    iget-object v6, v5, Lmqv;->b:Lycq;

    .line 244
    .line 245
    if-eqz v4, :cond_6

    .line 246
    .line 247
    invoke-virtual {v4}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 248
    .line 249
    .line 250
    move-result-object v11

    .line 251
    goto :goto_3

    .line 252
    :cond_6
    const/4 v11, 0x0

    .line 253
    :goto_3
    iput-object v11, v6, Lycq;->c:Ljava/lang/Object;

    .line 254
    .line 255
    iput-object v4, v5, Lmqv;->a:Landroid/content/Context;

    .line 256
    .line 257
    iget-object v4, v0, Lpki;->B:Lqyc;

    .line 258
    .line 259
    if-eqz v4, :cond_7

    .line 260
    .line 261
    if-eqz v1, :cond_7

    .line 262
    .line 263
    invoke-interface {v1}, Lpho;->i()Lskw;

    .line 264
    .line 265
    .line 266
    move-result-object v1

    .line 267
    invoke-virtual {v1}, Lskw;->a()I

    .line 268
    .line 269
    .line 270
    move-result v1

    .line 271
    invoke-virtual {v4, v1}, Lqyc;->s(I)V

    .line 272
    .line 273
    .line 274
    :cond_7
    iget-boolean v1, v0, Lpki;->F:Z

    .line 275
    .line 276
    if-nez v1, :cond_9

    .line 277
    .line 278
    if-eqz v21, :cond_8

    .line 279
    .line 280
    iget-object v1, v0, Lpki;->i:Lpdu;

    .line 281
    .line 282
    invoke-interface {v1}, Lpdu;->g()V

    .line 283
    .line 284
    .line 285
    :cond_8
    const/16 v17, 0x1

    .line 286
    .line 287
    xor-int/lit8 v7, v21, 0x1

    .line 288
    .line 289
    const-string v1, "entryChange"

    .line 290
    .line 291
    invoke-super {v0, v1, v7}, Lpki;->al(Ljava/lang/String;Z)V

    .line 292
    .line 293
    .line 294
    move/from16 v1, v16

    .line 295
    .line 296
    invoke-virtual {v0, v1}, Lpki;->am(Z)V

    .line 297
    .line 298
    .line 299
    invoke-virtual {v0}, Lpki;->n()V

    .line 300
    .line 301
    .line 302
    invoke-super {v0}, Lpki;->an()V

    .line 303
    .line 304
    .line 305
    iget-boolean v4, v0, Lpki;->o:Z

    .line 306
    .line 307
    if-eqz v4, :cond_9

    .line 308
    .line 309
    iget-object v4, v0, Lpki;->i:Lpdu;

    .line 310
    .line 311
    invoke-virtual {v0}, Lpki;->getCurrentInputEditorInfo()Landroid/view/inputmethod/EditorInfo;

    .line 312
    .line 313
    .line 314
    move-result-object v5

    .line 315
    invoke-interface {v4, v5}, Lpdu;->l(Landroid/view/inputmethod/EditorInfo;)V

    .line 316
    .line 317
    .line 318
    iget-object v4, v0, Lpki;->I:Lokm;

    .line 319
    .line 320
    const/4 v14, 0x1

    .line 321
    invoke-interface {v4, v1, v14}, Lokm;->o(ZZ)V

    .line 322
    .line 323
    .line 324
    :cond_9
    :goto_4
    invoke-direct {v0}, Leva;->aH()Ljava/lang/String;

    .line 325
    .line 326
    .line 327
    move-result-object v1

    .line 328
    invoke-static {v2, v1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 329
    .line 330
    .line 331
    move-result v2

    .line 332
    if-nez v2, :cond_a

    .line 333
    .line 334
    invoke-virtual {v1}, Ljava/lang/String;->isEmpty()Z

    .line 335
    .line 336
    .line 337
    move-result v1

    .line 338
    if-nez v1, :cond_a

    .line 339
    .line 340
    iget-object v0, v0, Leva;->ap:Lpkn;

    .line 341
    .line 342
    invoke-virtual {v0}, Lpkn;->a()V

    .line 343
    .line 344
    .line 345
    :cond_a
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 346
    .line 347
    .line 348
    move-result-wide v0

    .line 349
    invoke-virtual {v3}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 350
    .line 351
    .line 352
    move-result-object v2

    .line 353
    check-cast v2, Lqhw;

    .line 354
    .line 355
    sub-long v0, v0, v18

    .line 356
    .line 357
    sget-object v3, Lpjt;->d:Lpjt;

    .line 358
    .line 359
    invoke-interface {v2, v3, v0, v1}, Lqhw;->p(Lqif;J)V

    .line 360
    .line 361
    .line 362
    return-void
.end method

.method public final q()V
    .locals 2

    .line 1
    iget-object v0, p0, Leva;->ap:Lpkn;

    .line 2
    .line 3
    invoke-virtual {v0}, Lpkn;->b()Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    iget-object v0, v0, Lpkn;->c:Lpst;

    .line 10
    .line 11
    invoke-interface {v0}, Lpst;->u()V

    .line 12
    .line 13
    .line 14
    :cond_0
    iget-object v0, p0, Leva;->ax:Lpmq;

    .line 15
    .line 16
    if-eqz v0, :cond_2

    .line 17
    .line 18
    sget-object v1, Lqgi;->b:Lqgi;

    .line 19
    .line 20
    invoke-virtual {v0, v1}, Lpmq;->c(Lqgi;)Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    if-eqz v0, :cond_2

    .line 25
    .line 26
    iget-object v0, v0, Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;->b:Landroid/view/View;

    .line 27
    .line 28
    instance-of v1, v0, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 29
    .line 30
    if-eqz v1, :cond_1

    .line 31
    .line 32
    check-cast v0, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 33
    .line 34
    goto :goto_0

    .line 35
    :cond_1
    const/4 v0, 0x0

    .line 36
    :goto_0
    invoke-direct {p0, v0}, Leva;->aN(Landroid/view/View;)V

    .line 37
    .line 38
    .line 39
    :cond_2
    const/4 v0, 0x0

    .line 40
    iput-boolean v0, p0, Leva;->au:Z

    .line 41
    .line 42
    return-void
.end method

.method protected final r()V
    .locals 4

    .line 1
    iget-object v0, p0, Leva;->am:Lrvz;

    .line 2
    .line 3
    invoke-virtual {v0}, Lrvz;->e()V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Leva;->ap:Lpkn;

    .line 7
    .line 8
    const/4 v1, 0x0

    .line 9
    iput-object v1, v0, Lpkn;->f:Lpmq;

    .line 10
    .line 11
    iget-object v2, v0, Lpkn;->c:Lpst;

    .line 12
    .line 13
    if-eqz v2, :cond_0

    .line 14
    .line 15
    iget-object v2, v0, Lpkn;->a:Landroid/content/Context;

    .line 16
    .line 17
    invoke-static {v2}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->getInstance(Landroid/content/Context;)Lcom/google/android/libraries/inputmethod/module/ModuleManager;

    .line 18
    .line 19
    .line 20
    move-result-object v2

    .line 21
    const-class v3, Lpst;

    .line 22
    .line 23
    invoke-virtual {v2, v3}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->h(Ljava/lang/Class;)V

    .line 24
    .line 25
    .line 26
    iput-object v1, v0, Lpkn;->c:Lpst;

    .line 27
    .line 28
    :cond_0
    iput-object v1, v0, Lpkn;->b:Lpss;

    .line 29
    .line 30
    const/4 v2, 0x0

    .line 31
    iput-boolean v2, v0, Lpkn;->d:Z

    .line 32
    .line 33
    iget-object v0, p0, Leva;->aj:Lrjr;

    .line 34
    .line 35
    if-eqz v0, :cond_1

    .line 36
    .line 37
    invoke-static {p0}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->getInstance(Landroid/content/Context;)Lcom/google/android/libraries/inputmethod/module/ModuleManager;

    .line 38
    .line 39
    .line 40
    move-result-object v0

    .line 41
    const-class v2, Lrjr;

    .line 42
    .line 43
    invoke-virtual {v0, v2}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->h(Ljava/lang/Class;)V

    .line 44
    .line 45
    .line 46
    iput-object v1, p0, Leva;->aj:Lrjr;

    .line 47
    .line 48
    :cond_1
    iget-object v0, p0, Leva;->l:Lqzm;

    .line 49
    .line 50
    if-eqz v0, :cond_2

    .line 51
    .line 52
    sget-object v1, Leva;->af:Lxyw;

    .line 53
    .line 54
    invoke-virtual {v1}, Lxyw;->e()[I

    .line 55
    .line 56
    .line 57
    move-result-object v1

    .line 58
    sget-object v2, Lply;->a:Lqzl;

    .line 59
    .line 60
    invoke-virtual {v0, v2, v1}, Lqzm;->aj(Lqzl;[I)V

    .line 61
    .line 62
    .line 63
    :cond_2
    iget-object v0, p0, Leva;->al:Lqpd;

    .line 64
    .line 65
    invoke-virtual {v0}, Lqpd;->g()V

    .line 66
    .line 67
    .line 68
    invoke-static {}, Lplp;->a()V

    .line 69
    .line 70
    .line 71
    invoke-direct {p0}, Leva;->aI()V

    .line 72
    .line 73
    .line 74
    invoke-direct {p0}, Leva;->aJ()V

    .line 75
    .line 76
    .line 77
    invoke-super {p0}, Lpki;->r()V

    .line 78
    .line 79
    .line 80
    return-void
.end method

.method protected final s(Z)V
    .locals 1

    .line 1
    iget-object v0, p0, Lpki;->t:Lpfw;

    .line 2
    .line 3
    invoke-virtual {v0}, Lpfw;->i()V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Lpki;->v:Lpfw;

    .line 7
    .line 8
    invoke-virtual {v0}, Lpfw;->i()V

    .line 9
    .line 10
    .line 11
    if-eqz p1, :cond_0

    .line 12
    .line 13
    iget-object p1, p0, Lpki;->U:Lpjf;

    .line 14
    .line 15
    iget-object v0, p1, Lpjf;->e:Lpfw;

    .line 16
    .line 17
    invoke-virtual {p1, v0}, Lpjf;->i(Lpfw;)V

    .line 18
    .line 19
    .line 20
    iget-object v0, p1, Lpjf;->d:Lpfw;

    .line 21
    .line 22
    invoke-virtual {p1, v0}, Lpjf;->i(Lpfw;)V

    .line 23
    .line 24
    .line 25
    const/4 v0, 0x0

    .line 26
    iput-boolean v0, p1, Lpjf;->g:Z

    .line 27
    .line 28
    :cond_0
    invoke-direct {p0}, Leva;->aJ()V

    .line 29
    .line 30
    .line 31
    return-void
.end method

.method public final setExtractView(Landroid/view/View;)V
    .locals 5

    .line 1
    :try_start_0
    invoke-super {p0, p1}, Lpki;->setExtractView(Landroid/view/View;)V
    :try_end_0
    .catch Ljava/lang/ClassCastException; {:try_start_0 .. :try_end_0} :catch_0

    .line 2
    .line 3
    .line 4
    goto :goto_0

    .line 5
    :catch_0
    move-exception p1

    .line 6
    sget-object v0, Leva;->ab:Lxhg;

    .line 7
    .line 8
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    check-cast v0, Lxhd;

    .line 13
    .line 14
    const/16 v1, 0x34d

    .line 15
    .line 16
    const-string v2, "LatinInputMethodServiceBase.java"

    .line 17
    .line 18
    const-string v3, "com/google/android/apps/inputmethod/latin/LatinInputMethodServiceBase"

    .line 19
    .line 20
    const-string v4, "setExtractView"

    .line 21
    .line 22
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 23
    .line 24
    .line 25
    move-result-object v0

    .line 26
    check-cast v0, Lxhd;

    .line 27
    .line 28
    const-string v1, "Detected %s (wrong customization code?). Falling back to default implementation"

    .line 29
    .line 30
    invoke-virtual {p1}, Ljava/lang/ClassCastException;->getMessage()Ljava/lang/String;

    .line 31
    .line 32
    .line 33
    move-result-object p1

    .line 34
    invoke-interface {v0, v1, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 35
    .line 36
    .line 37
    const/4 p1, 0x0

    .line 38
    iput-object p1, p0, Leva;->ak:Loku;

    .line 39
    .line 40
    invoke-super {p0}, Lpki;->onCreateExtractTextView()Landroid/view/View;

    .line 41
    .line 42
    .line 43
    move-result-object p1

    .line 44
    invoke-super {p0, p1}, Lpki;->setExtractView(Landroid/view/View;)V

    .line 45
    .line 46
    .line 47
    :goto_0
    return-void
.end method

.method protected final t(Landroid/view/View;)V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-boolean v0, p0, Leva;->av:Z

    .line 3
    .line 4
    invoke-direct {p0, p1}, Leva;->aK(Landroid/view/View;)V

    .line 5
    .line 6
    .line 7
    return-void
.end method

.method public final u()V
    .locals 1

    .line 1
    sget-object v0, Lpmo;->a:Lomh;

    .line 2
    .line 3
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Ljava/lang/Boolean;

    .line 8
    .line 9
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-eqz v0, :cond_0

    .line 14
    .line 15
    const/4 v0, 0x1

    .line 16
    iput-boolean v0, p0, Leva;->av:Z

    .line 17
    .line 18
    :cond_0
    return-void
.end method

.method public final v(Lqgi;Landroid/view/View;)V
    .locals 1

    .line 1
    iget-boolean v0, p0, Leva;->au:Z

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    sget-object v0, Lqgi;->b:Lqgi;

    .line 6
    .line 7
    if-ne p1, v0, :cond_0

    .line 8
    .line 9
    invoke-direct {p0, p2}, Leva;->aN(Landroid/view/View;)V

    .line 10
    .line 11
    .line 12
    :cond_0
    return-void
.end method

.method protected final w(Landroid/view/inputmethod/EditorInfo;ZZ)V
    .locals 4

    .line 1
    invoke-direct {p0}, Leva;->aJ()V

    .line 2
    .line 3
    .line 4
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 5
    .line 6
    const/16 v1, 0x1e

    .line 7
    .line 8
    const/4 v2, 0x1

    .line 9
    if-lt v0, v1, :cond_1

    .line 10
    .line 11
    iget-boolean v0, p0, Leva;->an:Z

    .line 12
    .line 13
    if-nez v0, :cond_0

    .line 14
    .line 15
    sget-object v0, Lrxj;->a:Lomh;

    .line 16
    .line 17
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    check-cast v0, Ljava/lang/Boolean;

    .line 22
    .line 23
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 24
    .line 25
    .line 26
    move-result v0

    .line 27
    if-nez v0, :cond_0

    .line 28
    .line 29
    const/4 v0, 0x0

    .line 30
    goto :goto_0

    .line 31
    :cond_0
    move v0, v2

    .line 32
    :goto_0
    iput-boolean v0, p0, Leva;->ao:Z

    .line 33
    .line 34
    invoke-direct {p0}, Leva;->aM()V

    .line 35
    .line 36
    .line 37
    :cond_1
    invoke-virtual {p0}, Lpki;->ad()Landroid/content/Context;

    .line 38
    .line 39
    .line 40
    move-result-object v0

    .line 41
    invoke-static {v0}, Lrrh;->a(Landroid/content/Context;)V

    .line 42
    .line 43
    .line 44
    iget-object v0, p0, Lpki;->x:Lpfw;

    .line 45
    .line 46
    iget-object v1, p0, Lpki;->t:Lpfw;

    .line 47
    .line 48
    invoke-static {v0, v1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 49
    .line 50
    .line 51
    move-result v0

    .line 52
    iget-object v3, p0, Lpki;->x:Lpfw;

    .line 53
    .line 54
    if-eqz v0, :cond_2

    .line 55
    .line 56
    invoke-virtual {v3, p0, p1, p2}, Lpfw;->j(Landroid/content/Context;Landroid/view/inputmethod/EditorInfo;Z)V

    .line 57
    .line 58
    .line 59
    goto :goto_1

    .line 60
    :cond_2
    invoke-virtual {v3}, Lpfw;->c()Landroid/view/inputmethod/EditorInfo;

    .line 61
    .line 62
    .line 63
    move-result-object v0

    .line 64
    invoke-virtual {v3, p0, v0, p2}, Lpfw;->j(Landroid/content/Context;Landroid/view/inputmethod/EditorInfo;Z)V

    .line 65
    .line 66
    .line 67
    invoke-virtual {v1, p0, p1, p2}, Lpfw;->j(Landroid/content/Context;Landroid/view/inputmethod/EditorInfo;Z)V

    .line 68
    .line 69
    .line 70
    :goto_1
    if-eqz p3, :cond_3

    .line 71
    .line 72
    iget-object p0, p0, Lpki;->U:Lpjf;

    .line 73
    .line 74
    iput-boolean v2, p0, Lpjf;->g:Z

    .line 75
    .line 76
    iget-object p1, p0, Lpjf;->d:Lpfw;

    .line 77
    .line 78
    invoke-virtual {p0, p1, v2}, Lpjf;->h(Lpfw;Z)V

    .line 79
    .line 80
    .line 81
    :cond_3
    return-void
.end method

.method protected final x(Landroid/view/inputmethod/EditorInfo;Z)V
    .locals 4

    .line 1
    invoke-direct {p0}, Leva;->aL()V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0}, Lpki;->aD()Z

    .line 5
    .line 6
    .line 7
    move-result v0

    .line 8
    if-eqz v0, :cond_0

    .line 9
    .line 10
    iget-object v0, p0, Leva;->aj:Lrjr;

    .line 11
    .line 12
    if-eqz v0, :cond_0

    .line 13
    .line 14
    iget-object v1, p0, Lpki;->u:Lpfg;

    .line 15
    .line 16
    invoke-interface {v0, p1, v1, p2}, Lrjr;->v(Landroid/view/inputmethod/EditorInfo;Lpfg;Z)V

    .line 17
    .line 18
    .line 19
    :cond_0
    invoke-virtual {p0}, Lpki;->getWindow()Landroid/app/Dialog;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    invoke-virtual {v0}, Landroid/app/Dialog;->getWindow()Landroid/view/Window;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    sget v1, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 28
    .line 29
    const/16 v2, 0x1e

    .line 30
    .line 31
    const/4 v3, 0x1

    .line 32
    if-lt v1, v2, :cond_1

    .line 33
    .line 34
    if-eqz v0, :cond_1

    .line 35
    .line 36
    iget-boolean v1, p0, Leva;->ao:Z

    .line 37
    .line 38
    xor-int/2addr v1, v3

    .line 39
    invoke-static {v0, v1}, La$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/Window;Z)V

    .line 40
    .line 41
    .line 42
    :cond_1
    invoke-virtual {p0}, Lpki;->b()I

    .line 43
    .line 44
    .line 45
    move-result v0

    .line 46
    invoke-static {v0}, Lpod;->a(I)F

    .line 47
    .line 48
    .line 49
    move-result v0

    .line 50
    iget v1, p0, Leva;->at:F

    .line 51
    .line 52
    cmpl-float v1, v1, v0

    .line 53
    .line 54
    if-eqz v1, :cond_2

    .line 55
    .line 56
    iput v0, p0, Leva;->at:F

    .line 57
    .line 58
    invoke-virtual {p0, v3}, Lpki;->am(Z)V

    .line 59
    .line 60
    .line 61
    :cond_2
    invoke-virtual {p0}, Lpki;->av()V

    .line 62
    .line 63
    .line 64
    iput-boolean v3, p0, Lpki;->o:Z

    .line 65
    .line 66
    iget-object v0, p0, Lpki;->i:Lpdu;

    .line 67
    .line 68
    invoke-interface {v0, p1, p2}, Lpdu;->m(Landroid/view/inputmethod/EditorInfo;Z)V

    .line 69
    .line 70
    .line 71
    invoke-virtual {p0}, Lpki;->updateFullscreenMode()V

    .line 72
    .line 73
    .line 74
    iget-object v0, p0, Lpki;->k:Lcom/google/android/libraries/inputmethod/inputview/InputView;

    .line 75
    .line 76
    invoke-virtual {p0}, Lpki;->isFullscreenMode()Z

    .line 77
    .line 78
    .line 79
    move-result v1

    .line 80
    invoke-virtual {v0, v1}, Lcom/google/android/libraries/inputmethod/inputview/InputView;->b(Z)V

    .line 81
    .line 82
    .line 83
    iget-object v0, p0, Lpki;->B:Lqyc;

    .line 84
    .line 85
    iget-object v1, p0, Lpki;->k:Lcom/google/android/libraries/inputmethod/inputview/InputView;

    .line 86
    .line 87
    invoke-virtual {v0, v1}, Lqyc;->r(Landroid/view/View;)V

    .line 88
    .line 89
    .line 90
    iget-object v0, p0, Lpki;->I:Lokm;

    .line 91
    .line 92
    const/4 v1, 0x0

    .line 93
    invoke-interface {v0, p2, v1}, Lokm;->o(ZZ)V

    .line 94
    .line 95
    .line 96
    iget-object p2, p0, Leva;->am:Lrvz;

    .line 97
    .line 98
    iput-object p1, p2, Lrvz;->g:Landroid/view/inputmethod/EditorInfo;

    .line 99
    .line 100
    invoke-virtual {p2}, Lrvz;->f()V

    .line 101
    .line 102
    .line 103
    sget-object p1, Lrjp;->a:Lrjp;

    .line 104
    .line 105
    invoke-static {p1}, Lqpg;->f(Lqpc;)Z

    .line 106
    .line 107
    .line 108
    move-result p1

    .line 109
    if-eqz p1, :cond_3

    .line 110
    .line 111
    invoke-static {}, Lskh;->a()Z

    .line 112
    .line 113
    .line 114
    move-result p1

    .line 115
    if-eqz p1, :cond_3

    .line 116
    .line 117
    invoke-static {p0}, Lqte;->e(Landroid/content/Context;)Lqte;

    .line 118
    .line 119
    .line 120
    move-result-object p0

    .line 121
    invoke-virtual {p0}, Lqte;->j()V

    .line 122
    .line 123
    .line 124
    :cond_3
    return-void
.end method

.method public final y()V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-object v0, p0, Leva;->aj:Lrjr;

    .line 3
    .line 4
    return-void
.end method

.method public final z(I)V
    .locals 2

    .line 1
    iget-boolean v0, p0, Leva;->an:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v1, p0, Lpki;->k:Lcom/google/android/libraries/inputmethod/inputview/InputView;

    .line 6
    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    iput p1, v1, Lcom/google/android/libraries/inputmethod/inputview/InputView;->i:I

    .line 10
    .line 11
    invoke-virtual {v1}, Lcom/google/android/libraries/inputmethod/inputview/InputView;->a()V

    .line 12
    .line 13
    .line 14
    :cond_0
    sget p1, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 15
    .line 16
    const/16 v1, 0x1d

    .line 17
    .line 18
    if-lt p1, v1, :cond_1

    .line 19
    .line 20
    invoke-virtual {p0}, Lpki;->getWindow()Landroid/app/Dialog;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    invoke-virtual {p0}, Landroid/app/Dialog;->getWindow()Landroid/view/Window;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    if-eqz p0, :cond_1

    .line 29
    .line 30
    xor-int/lit8 v0, v0, 0x1

    .line 31
    .line 32
    invoke-static {p0, v0}, Ley$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/Window;Z)V

    .line 33
    .line 34
    .line 35
    :cond_1
    return-void
.end method
