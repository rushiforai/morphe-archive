.class public final Lnlz;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lxhg;


# instance fields
.field public b:Landroid/content/Context;

.field public final c:Lppl;

.field public final d:Lnlj;

.field public final e:Lnkl;

.field public f:Lpoe;

.field public g:Lnkf;

.field public h:Lpmi;

.field public i:Landroid/animation/Animator;

.field public j:Landroid/animation/Animator;

.field public k:Z

.field public l:Ljava/lang/Runnable;

.field public m:Z

.field public n:Landroid/graphics/Point;

.field public o:Lskw;

.field public p:Lmsa;

.field public q:Landroid/view/inputmethod/EditorInfo;

.field public final r:Lsqe;

.field private final s:Landroid/content/Context;

.field private t:Z

.field private u:Lycb;

.field private final v:Lqhw;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/companionwidget/WidgetViewShowingController"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lnlz;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lqhw;Lsqe;)V
    .locals 8

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    sget-object v0, Lybx;->a:Lycb;

    .line 5
    .line 6
    iput-object v0, p0, Lnlz;->u:Lycb;

    .line 7
    .line 8
    iput-object p1, p0, Lnlz;->s:Landroid/content/Context;

    .line 9
    .line 10
    iput-object p2, p0, Lnlz;->v:Lqhw;

    .line 11
    .line 12
    iput-object p3, p0, Lnlz;->r:Lsqe;

    .line 13
    .line 14
    new-instance v0, Lnlj;

    .line 15
    .line 16
    new-instance v1, Lsqe;

    .line 17
    .line 18
    invoke-direct {v1, p0, p3}, Lsqe;-><init>(Lnlz;Lsqe;)V

    .line 19
    .line 20
    .line 21
    invoke-direct {v0, v1}, Lnlj;-><init>(Lsqe;)V

    .line 22
    .line 23
    .line 24
    iput-object v0, p0, Lnlz;->d:Lnlj;

    .line 25
    .line 26
    new-instance v0, Lppl;

    .line 27
    .line 28
    new-instance v2, Lnlv;

    .line 29
    .line 30
    invoke-direct {v2, p0, p3}, Lnlv;-><init>(Lnlz;Lsqe;)V

    .line 31
    .line 32
    .line 33
    invoke-static {p3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 34
    .line 35
    .line 36
    new-instance v3, Ljng;

    .line 37
    .line 38
    const/16 v1, 0xf

    .line 39
    .line 40
    invoke-direct {v3, p3, v1}, Ljng;-><init>(Ljava/lang/Object;I)V

    .line 41
    .line 42
    .line 43
    invoke-static {p3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 44
    .line 45
    .line 46
    new-instance v4, Ljng;

    .line 47
    .line 48
    const/16 v1, 0x10

    .line 49
    .line 50
    invoke-direct {v4, p3, v1}, Ljng;-><init>(Ljava/lang/Object;I)V

    .line 51
    .line 52
    .line 53
    invoke-static {p3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 54
    .line 55
    .line 56
    new-instance v5, Lipx;

    .line 57
    .line 58
    const/16 v1, 0xa

    .line 59
    .line 60
    invoke-direct {v5, p3, v1}, Lipx;-><init>(Ljava/lang/Object;I)V

    .line 61
    .line 62
    .line 63
    const v6, 0x7f1704dc

    .line 64
    .line 65
    .line 66
    sget-object v7, Lqge;->j:Lqge;

    .line 67
    .line 68
    move-object v1, p2

    .line 69
    invoke-direct/range {v0 .. v7}, Lppl;-><init>(Lqhw;Lppk;Ljava/util/function/Supplier;Ljava/util/function/Supplier;Ljava/util/function/Supplier;ILqge;)V

    .line 70
    .line 71
    .line 72
    iput-object v0, p0, Lnlz;->c:Lppl;

    .line 73
    .line 74
    new-instance p2, Lnkl;

    .line 75
    .line 76
    new-instance v0, Lsqe;

    .line 77
    .line 78
    invoke-direct {v0, p3}, Lsqe;-><init>(Ljava/lang/Object;)V

    .line 79
    .line 80
    .line 81
    invoke-direct {p2, p1, v0}, Lnkl;-><init>(Landroid/content/Context;Lsqe;)V

    .line 82
    .line 83
    .line 84
    iput-object p2, p0, Lnlz;->e:Lnkl;

    .line 85
    .line 86
    return-void
.end method

.method private final m(Lmsa;Z)I
    .locals 3

    .line 1
    sget-object v0, Lmsa;->d:Lmsa;

    .line 2
    .line 3
    if-ne p1, v0, :cond_1

    .line 4
    .line 5
    sget-object p0, Lmsb;->n:Lomh;

    .line 6
    .line 7
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    check-cast p0, Ljava/lang/Boolean;

    .line 12
    .line 13
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 14
    .line 15
    .line 16
    move-result p0

    .line 17
    if-eqz p0, :cond_0

    .line 18
    .line 19
    const p0, 0x7f0b0701

    .line 20
    .line 21
    .line 22
    goto :goto_1

    .line 23
    :cond_0
    const p0, 0x7f0b0700

    .line 24
    .line 25
    .line 26
    goto :goto_1

    .line 27
    :cond_1
    sget-object v0, Lmsb;->l:Lomh;

    .line 28
    .line 29
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 30
    .line 31
    .line 32
    move-result-object v0

    .line 33
    check-cast v0, Ljava/lang/Boolean;

    .line 34
    .line 35
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 36
    .line 37
    .line 38
    move-result v0

    .line 39
    if-eqz v0, :cond_3

    .line 40
    .line 41
    sget-object v0, Lmsa;->c:Lmsa;

    .line 42
    .line 43
    if-eq p1, v0, :cond_2

    .line 44
    .line 45
    sget-object v0, Lmsa;->e:Lmsa;

    .line 46
    .line 47
    if-eq p1, v0, :cond_2

    .line 48
    .line 49
    sget-object v0, Lmsa;->b:Lmsa;

    .line 50
    .line 51
    if-ne p1, v0, :cond_3

    .line 52
    .line 53
    const p0, 0x7f0b06ff

    .line 54
    .line 55
    .line 56
    goto :goto_1

    .line 57
    :cond_2
    const p0, 0x7f0b0708

    .line 58
    .line 59
    .line 60
    goto :goto_1

    .line 61
    :cond_3
    invoke-static {p1}, Lpjh;->bi(Lmsa;)Z

    .line 62
    .line 63
    .line 64
    move-result v0

    .line 65
    if-eqz v0, :cond_4

    .line 66
    .line 67
    const p0, 0x7f0b0703

    .line 68
    .line 69
    .line 70
    const p1, 0x7f0b0704

    .line 71
    .line 72
    .line 73
    goto :goto_0

    .line 74
    :cond_4
    sget-object v0, Lmsa;->c:Lmsa;

    .line 75
    .line 76
    const v1, 0x7f0b0707

    .line 77
    .line 78
    .line 79
    const v2, 0x7f0b0705

    .line 80
    .line 81
    .line 82
    if-eq p1, v0, :cond_6

    .line 83
    .line 84
    sget-object v0, Lmsa;->e:Lmsa;

    .line 85
    .line 86
    if-eq p1, v0, :cond_6

    .line 87
    .line 88
    iget-object p0, p0, Lnlz;->o:Lskw;

    .line 89
    .line 90
    invoke-static {p0}, Lpjh;->av(Lskw;)Z

    .line 91
    .line 92
    .line 93
    move-result p0

    .line 94
    const p1, 0x7f0b06fe

    .line 95
    .line 96
    .line 97
    if-eqz p0, :cond_5

    .line 98
    .line 99
    const p0, 0x7f0b06fd

    .line 100
    .line 101
    .line 102
    goto :goto_0

    .line 103
    :cond_5
    const p0, 0x7f0b06fc

    .line 104
    .line 105
    .line 106
    goto :goto_0

    .line 107
    :cond_6
    move p1, v1

    .line 108
    move p0, v2

    .line 109
    :goto_0
    if-eqz p2, :cond_7

    .line 110
    .line 111
    move p0, p1

    .line 112
    :cond_7
    :goto_1
    return p0
.end method

.method private final n()V
    .locals 6

    .line 1
    iget-object v0, p0, Lnlz;->g:Lnkf;

    .line 2
    .line 3
    if-eqz v0, :cond_5

    .line 4
    .line 5
    invoke-virtual {v0}, Lnkf;->p()Z

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    const/4 v2, 0x0

    .line 10
    if-eqz v1, :cond_2

    .line 11
    .line 12
    iget-object v1, v0, Lnkf;->a:Lmsa;

    .line 13
    .line 14
    iget-object v3, p0, Lnlz;->e:Lnkl;

    .line 15
    .line 16
    iget-boolean v4, v0, Lnkf;->c:Z

    .line 17
    .line 18
    invoke-virtual {v3, v1}, Lnkl;->a(Lmsa;)Z

    .line 19
    .line 20
    .line 21
    move-result v1

    .line 22
    if-eqz v1, :cond_1

    .line 23
    .line 24
    iget-object v1, v3, Lnkl;->c:Lnkj;

    .line 25
    .line 26
    if-eqz v4, :cond_0

    .line 27
    .line 28
    iget-boolean v3, v1, Lnkj;->g:Z

    .line 29
    .line 30
    if-nez v3, :cond_1

    .line 31
    .line 32
    iget-object v1, v1, Lnkj;->e:Landroid/graphics/Point;

    .line 33
    .line 34
    if-eqz v1, :cond_1

    .line 35
    .line 36
    new-instance v2, Landroid/graphics/Point;

    .line 37
    .line 38
    invoke-direct {v2, v1}, Landroid/graphics/Point;-><init>(Landroid/graphics/Point;)V

    .line 39
    .line 40
    .line 41
    goto :goto_0

    .line 42
    :cond_0
    iget-boolean v3, v1, Lnkj;->f:Z

    .line 43
    .line 44
    if-nez v3, :cond_1

    .line 45
    .line 46
    iget-object v1, v1, Lnkj;->d:Landroid/graphics/Point;

    .line 47
    .line 48
    if-eqz v1, :cond_1

    .line 49
    .line 50
    new-instance v2, Landroid/graphics/Point;

    .line 51
    .line 52
    invoke-direct {v2, v1}, Landroid/graphics/Point;-><init>(Landroid/graphics/Point;)V

    .line 53
    .line 54
    .line 55
    :cond_1
    :goto_0
    if-nez v2, :cond_2

    .line 56
    .line 57
    iget-boolean v1, p0, Lnlz;->m:Z

    .line 58
    .line 59
    if-eqz v1, :cond_2

    .line 60
    .line 61
    iget-object v2, p0, Lnlz;->n:Landroid/graphics/Point;

    .line 62
    .line 63
    :cond_2
    invoke-virtual {v0}, Lnkf;->o()Z

    .line 64
    .line 65
    .line 66
    move-result v1

    .line 67
    const/4 v3, 0x0

    .line 68
    if-eqz v1, :cond_4

    .line 69
    .line 70
    iget-boolean v1, p0, Lnlz;->m:Z

    .line 71
    .line 72
    const/4 v4, 0x1

    .line 73
    if-eqz v1, :cond_3

    .line 74
    .line 75
    iget-object v1, p0, Lnlz;->n:Landroid/graphics/Point;

    .line 76
    .line 77
    if-nez v1, :cond_4

    .line 78
    .line 79
    :cond_3
    move v3, v4

    .line 80
    :cond_4
    invoke-virtual {v0, v2, v3}, Lnkf;->h(Landroid/graphics/Point;Z)V

    .line 81
    .line 82
    .line 83
    :cond_5
    invoke-virtual {p0}, Lnlz;->g()V

    .line 84
    .line 85
    .line 86
    iget-object p0, p0, Lnlz;->d:Lnlj;

    .line 87
    .line 88
    iget-object v0, p0, Lnlj;->a:Lnmb;

    .line 89
    .line 90
    iget-object p0, p0, Lnlj;->b:Lnmb;

    .line 91
    .line 92
    invoke-static {v0, p0}, Lnlj;->h(Lnmb;Lnmb;)Z

    .line 93
    .line 94
    .line 95
    move-result v1

    .line 96
    if-eqz v1, :cond_6

    .line 97
    .line 98
    iget-object v1, v0, Lnkf;->b:Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetSoftKeyboardView;

    .line 99
    .line 100
    iget-object v2, p0, Lnkf;->b:Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetSoftKeyboardView;

    .line 101
    .line 102
    const/16 v3, 0x8

    .line 103
    .line 104
    invoke-virtual {v2, v3}, Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetSoftKeyboardView;->setVisibility(I)V

    .line 105
    .line 106
    .line 107
    invoke-virtual {v0}, Lnkf;->a()F

    .line 108
    .line 109
    .line 110
    move-result v3

    .line 111
    invoke-virtual {v1}, Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetSoftKeyboardView;->getTranslationX()F

    .line 112
    .line 113
    .line 114
    move-result v4

    .line 115
    add-float/2addr v3, v4

    .line 116
    invoke-virtual {p0}, Lnkf;->a()F

    .line 117
    .line 118
    .line 119
    move-result v4

    .line 120
    sub-float/2addr v3, v4

    .line 121
    invoke-virtual {v2}, Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetSoftKeyboardView;->getTranslationX()F

    .line 122
    .line 123
    .line 124
    move-result v4

    .line 125
    sub-float/2addr v3, v4

    .line 126
    iget v4, v2, Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetSoftKeyboardView;->o:F

    .line 127
    .line 128
    iget v5, v1, Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetSoftKeyboardView;->o:F

    .line 129
    .line 130
    sub-float/2addr v4, v5

    .line 131
    invoke-virtual {v1}, Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetSoftKeyboardView;->getWidth()I

    .line 132
    .line 133
    .line 134
    move-result v5

    .line 135
    int-to-float v5, v5

    .line 136
    mul-float/2addr v4, v5

    .line 137
    add-float/2addr v3, v4

    .line 138
    invoke-virtual {v1, v3}, Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetSoftKeyboardView;->setTranslationX(F)V

    .line 139
    .line 140
    .line 141
    invoke-virtual {v0}, Lnkf;->b()F

    .line 142
    .line 143
    .line 144
    move-result v0

    .line 145
    invoke-virtual {v1}, Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetSoftKeyboardView;->getTranslationY()F

    .line 146
    .line 147
    .line 148
    move-result v3

    .line 149
    add-float/2addr v0, v3

    .line 150
    invoke-virtual {p0}, Lnkf;->b()F

    .line 151
    .line 152
    .line 153
    move-result p0

    .line 154
    sub-float/2addr v0, p0

    .line 155
    invoke-virtual {v2}, Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetSoftKeyboardView;->getTranslationY()F

    .line 156
    .line 157
    .line 158
    move-result p0

    .line 159
    sub-float/2addr v0, p0

    .line 160
    iget p0, v2, Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetSoftKeyboardView;->p:F

    .line 161
    .line 162
    iget v2, v1, Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetSoftKeyboardView;->p:F

    .line 163
    .line 164
    sub-float/2addr p0, v2

    .line 165
    invoke-virtual {v1}, Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetSoftKeyboardView;->getHeight()I

    .line 166
    .line 167
    .line 168
    move-result v2

    .line 169
    int-to-float v2, v2

    .line 170
    mul-float/2addr p0, v2

    .line 171
    add-float/2addr v0, p0

    .line 172
    invoke-virtual {v1, v0}, Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetSoftKeyboardView;->setTranslationY(F)V

    .line 173
    .line 174
    .line 175
    :cond_6
    return-void
.end method

.method private final o(Lmsa;Lmsa;Z)V
    .locals 7

    .line 1
    iget-object v0, p0, Lnlz;->l:Ljava/lang/Runnable;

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
    iput-object v0, p0, Lnlz;->l:Ljava/lang/Runnable;

    .line 10
    .line 11
    :cond_0
    iget-object v0, p0, Lnlz;->r:Lsqe;

    .line 12
    .line 13
    invoke-virtual {v0}, Lsqe;->m()Landroid/view/View;

    .line 14
    .line 15
    .line 16
    move-result-object v1

    .line 17
    const/4 v2, 0x0

    .line 18
    invoke-virtual {v0, v2}, Lsqe;->q(Z)V

    .line 19
    .line 20
    .line 21
    if-nez v1, :cond_1

    .line 22
    .line 23
    sget-object v0, Lnlz;->a:Lxhg;

    .line 24
    .line 25
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 26
    .line 27
    .line 28
    move-result-object v0

    .line 29
    check-cast v0, Lxhd;

    .line 30
    .line 31
    const/16 v1, 0x25f

    .line 32
    .line 33
    const-string v2, "WidgetViewShowingController.java"

    .line 34
    .line 35
    const-string v3, "com/google/android/libraries/inputmethod/companionwidget/WidgetViewShowingController"

    .line 36
    .line 37
    const-string v4, "showWidgetKeyboard"

    .line 38
    .line 39
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 40
    .line 41
    .line 42
    move-result-object v0

    .line 43
    check-cast v0, Lxhd;

    .line 44
    .line 45
    const-string v1, "The anchor view is null"

    .line 46
    .line 47
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 48
    .line 49
    .line 50
    invoke-static {}, Lplv;->c()V

    .line 51
    .line 52
    .line 53
    sget-object v0, Lnqi;->b:Lnqi;

    .line 54
    .line 55
    new-instance v1, Luib;

    .line 56
    .line 57
    const/4 v6, 0x1

    .line 58
    move-object v2, p0

    .line 59
    move-object v3, p1

    .line 60
    move-object v4, p2

    .line 61
    move v5, p3

    .line 62
    invoke-direct/range {v1 .. v6}, Luib;-><init>(Lnlz;Lmsa;Lmsa;ZI)V

    .line 63
    .line 64
    .line 65
    invoke-interface {v0, v1}, Lycf;->hW(Ljava/util/concurrent/Callable;)Lycb;

    .line 66
    .line 67
    .line 68
    move-result-object p0

    .line 69
    iput-object p0, v2, Lnlz;->u:Lycb;

    .line 70
    .line 71
    goto :goto_0

    .line 72
    :cond_1
    move-object v2, p0

    .line 73
    move-object v3, p1

    .line 74
    move-object v4, p2

    .line 75
    move v5, p3

    .line 76
    invoke-virtual {v2, v1, v3, v4, v5}, Lnlz;->i(Landroid/view/View;Lmsa;Lmsa;Z)V

    .line 77
    .line 78
    .line 79
    :goto_0
    return-void
.end method

.method private final p(Lmsa;Landroid/view/View;ZZ)V
    .locals 10

    .line 1
    instance-of v0, p2, Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetSoftKeyboardView;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-nez v0, :cond_0

    .line 5
    .line 6
    invoke-virtual {p0}, Lnlz;->e()V

    .line 7
    .line 8
    .line 9
    goto :goto_2

    .line 10
    :cond_0
    iget-object v0, p0, Lnlz;->g:Lnkf;

    .line 11
    .line 12
    if-eqz v0, :cond_1

    .line 13
    .line 14
    iget-object v2, v0, Lnkf;->a:Lmsa;

    .line 15
    .line 16
    if-ne p1, v2, :cond_1

    .line 17
    .line 18
    iget-object v2, v0, Lnkf;->b:Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetSoftKeyboardView;

    .line 19
    .line 20
    if-ne p2, v2, :cond_1

    .line 21
    .line 22
    iget-boolean v2, v0, Lnkf;->c:Z

    .line 23
    .line 24
    if-ne p3, v2, :cond_1

    .line 25
    .line 26
    instance-of v2, v0, Lnlu;

    .line 27
    .line 28
    if-eq p4, v2, :cond_5

    .line 29
    .line 30
    :cond_1
    if-eqz v0, :cond_2

    .line 31
    .line 32
    invoke-virtual {v0}, Lnkf;->g()V

    .line 33
    .line 34
    .line 35
    :cond_2
    move-object v7, p2

    .line 36
    check-cast v7, Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetSoftKeyboardView;

    .line 37
    .line 38
    if-eqz p4, :cond_3

    .line 39
    .line 40
    new-instance p2, Lnlu;

    .line 41
    .line 42
    new-instance p3, Lacjv;

    .line 43
    .line 44
    invoke-direct {p3, p0}, Lacjv;-><init>(Lnlz;)V

    .line 45
    .line 46
    .line 47
    invoke-direct {p2, p3, p1, v7}, Lnlu;-><init>(Lacjv;Lmsa;Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetSoftKeyboardView;)V

    .line 48
    .line 49
    .line 50
    goto :goto_1

    .line 51
    :cond_3
    iget-object v3, p0, Lnlz;->v:Lqhw;

    .line 52
    .line 53
    new-instance v2, Lnmb;

    .line 54
    .line 55
    new-instance v4, Lacjv;

    .line 56
    .line 57
    invoke-direct {v4, p0}, Lacjv;-><init>(Lnlz;)V

    .line 58
    .line 59
    .line 60
    new-instance v5, Lnrb;

    .line 61
    .line 62
    invoke-direct {v5, p0, p1}, Lnrb;-><init>(Lnlz;Lmsa;)V

    .line 63
    .line 64
    .line 65
    iget-object p2, p0, Lnlz;->e:Lnkl;

    .line 66
    .line 67
    invoke-virtual {p2, p1}, Lnkl;->a(Lmsa;)Z

    .line 68
    .line 69
    .line 70
    move-result p4

    .line 71
    if-eqz p4, :cond_4

    .line 72
    .line 73
    iget-object p2, p2, Lnkl;->c:Lnkj;

    .line 74
    .line 75
    iget-object p2, p2, Lnkj;->b:Landroid/graphics/Rect;

    .line 76
    .line 77
    move-object v8, p2

    .line 78
    goto :goto_0

    .line 79
    :cond_4
    move-object v8, v1

    .line 80
    :goto_0
    move-object v6, p1

    .line 81
    move v9, p3

    .line 82
    invoke-direct/range {v2 .. v9}, Lnmb;-><init>(Lqhw;Lacjv;Lnrb;Lmsa;Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetSoftKeyboardView;Landroid/graphics/Rect;Z)V

    .line 83
    .line 84
    .line 85
    move-object p2, v2

    .line 86
    :goto_1
    iput-object p2, p0, Lnlz;->g:Lnkf;

    .line 87
    .line 88
    :cond_5
    :goto_2
    iget-object p1, p0, Lnlz;->g:Lnkf;

    .line 89
    .line 90
    instance-of p2, p1, Lnmb;

    .line 91
    .line 92
    if-eqz p2, :cond_6

    .line 93
    .line 94
    check-cast p1, Lnmb;

    .line 95
    .line 96
    iget-object p0, p0, Lnlz;->d:Lnlj;

    .line 97
    .line 98
    invoke-virtual {p0, p1}, Lnlj;->g(Lnmb;)V

    .line 99
    .line 100
    .line 101
    goto :goto_3

    .line 102
    :cond_6
    iget-object p0, p0, Lnlz;->d:Lnlj;

    .line 103
    .line 104
    invoke-virtual {p0, v1}, Lnlj;->g(Lnmb;)V

    .line 105
    .line 106
    .line 107
    :goto_3
    return-void
.end method

.method private static q(Lmsa;)Z
    .locals 1

    .line 1
    sget-object v0, Lmsa;->d:Lmsa;

    .line 2
    .line 3
    if-ne p0, v0, :cond_0

    .line 4
    .line 5
    sget-object p0, Lmsb;->n:Lomh;

    .line 6
    .line 7
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    check-cast p0, Ljava/lang/Boolean;

    .line 12
    .line 13
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 14
    .line 15
    .line 16
    move-result p0

    .line 17
    if-eqz p0, :cond_0

    .line 18
    .line 19
    const/4 p0, 0x1

    .line 20
    goto :goto_0

    .line 21
    :cond_0
    const/4 p0, 0x0

    .line 22
    :goto_0
    return p0
.end method


# virtual methods
.method public final a()Landroid/content/Context;
    .locals 1

    .line 1
    iget-object v0, p0, Lnlz;->b:Landroid/content/Context;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    iget-object v0, p0, Lnlz;->s:Landroid/content/Context;

    .line 6
    .line 7
    :cond_0
    return-object v0
.end method

.method public final b()Landroid/view/View;
    .locals 0

    .line 1
    iget-object p0, p0, Lnlz;->c:Lppl;

    .line 2
    .line 3
    invoke-virtual {p0}, Lppl;->b()Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final c()V
    .locals 6

    .line 1
    iget-object v0, p0, Lnlz;->j:Landroid/animation/Animator;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    invoke-virtual {v0}, Landroid/animation/Animator;->isRunning()Z

    .line 7
    .line 8
    .line 9
    move-result v0

    .line 10
    if-eqz v0, :cond_0

    .line 11
    .line 12
    iput-boolean v1, p0, Lnlz;->k:Z

    .line 13
    .line 14
    goto :goto_0

    .line 15
    :cond_0
    const/4 v0, 0x0

    .line 16
    iput-boolean v0, p0, Lnlz;->k:Z

    .line 17
    .line 18
    invoke-virtual {p0}, Lnlz;->l()Z

    .line 19
    .line 20
    .line 21
    move-result v0

    .line 22
    invoke-virtual {p0}, Lnlz;->k()Z

    .line 23
    .line 24
    .line 25
    move-result v2

    .line 26
    iget-object v3, p0, Lnlz;->c:Lppl;

    .line 27
    .line 28
    invoke-virtual {v3, v0}, Lppl;->d(Z)V

    .line 29
    .line 30
    .line 31
    invoke-virtual {p0}, Lnlz;->f()V

    .line 32
    .line 33
    .line 34
    invoke-virtual {p0}, Lnlz;->e()V

    .line 35
    .line 36
    .line 37
    iget-object v4, p0, Lnlz;->p:Lmsa;

    .line 38
    .line 39
    if-eqz v0, :cond_1

    .line 40
    .line 41
    if-eqz v4, :cond_1

    .line 42
    .line 43
    iput-boolean v1, p0, Lnlz;->m:Z

    .line 44
    .line 45
    iget-boolean v0, p0, Lnlz;->t:Z

    .line 46
    .line 47
    invoke-direct {p0, v4, v0}, Lnlz;->m(Lmsa;Z)I

    .line 48
    .line 49
    .line 50
    move-result v0

    .line 51
    invoke-virtual {v3, v0}, Lppl;->c(I)Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 52
    .line 53
    .line 54
    move-result-object v1

    .line 55
    iget-boolean v5, p0, Lnlz;->t:Z

    .line 56
    .line 57
    invoke-direct {p0, v4, v1, v5, v2}, Lnlz;->p(Lmsa;Landroid/view/View;ZZ)V

    .line 58
    .line 59
    .line 60
    invoke-virtual {v3, v0}, Lppl;->f(I)V

    .line 61
    .line 62
    .line 63
    iget-boolean v0, p0, Lnlz;->t:Z

    .line 64
    .line 65
    invoke-direct {p0, v4, v4, v0}, Lnlz;->o(Lmsa;Lmsa;Z)V

    .line 66
    .line 67
    .line 68
    :cond_1
    :goto_0
    return-void
.end method

.method public final d()V
    .locals 1

    .line 1
    iget-object p0, p0, Lnlz;->u:Lycb;

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    invoke-interface {p0, v0}, Lycb;->cancel(Z)Z

    .line 5
    .line 6
    .line 7
    return-void
.end method

.method public final e()V
    .locals 2

    .line 1
    iget-object v0, p0, Lnlz;->g:Lnkf;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    invoke-virtual {v0}, Lnkf;->g()V

    .line 7
    .line 8
    .line 9
    iput-object v1, p0, Lnlz;->g:Lnkf;

    .line 10
    .line 11
    :cond_0
    iget-object p0, p0, Lnlz;->d:Lnlj;

    .line 12
    .line 13
    invoke-virtual {p0}, Lnlj;->b()V

    .line 14
    .line 15
    .line 16
    invoke-virtual {p0}, Lnlj;->f()V

    .line 17
    .line 18
    .line 19
    iput-object v1, p0, Lnlj;->a:Lnmb;

    .line 20
    .line 21
    iput-object v1, p0, Lnlj;->b:Lnmb;

    .line 22
    .line 23
    return-void
.end method

.method public final f()V
    .locals 3

    .line 1
    iget-object v0, p0, Lnlz;->g:Lnkf;

    .line 2
    .line 3
    instance-of v1, v0, Lnmb;

    .line 4
    .line 5
    if-eqz v1, :cond_0

    .line 6
    .line 7
    new-instance v1, Landroid/graphics/Point;

    .line 8
    .line 9
    invoke-virtual {v0}, Lnkf;->a()F

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    float-to-int v0, v0

    .line 14
    iget-object v2, p0, Lnlz;->g:Lnkf;

    .line 15
    .line 16
    invoke-virtual {v2}, Lnkf;->b()F

    .line 17
    .line 18
    .line 19
    move-result v2

    .line 20
    float-to-int v2, v2

    .line 21
    invoke-direct {v1, v0, v2}, Landroid/graphics/Point;-><init>(II)V

    .line 22
    .line 23
    .line 24
    iput-object v1, p0, Lnlz;->n:Landroid/graphics/Point;

    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_0
    const/4 v0, 0x0

    .line 28
    iput-object v0, p0, Lnlz;->n:Landroid/graphics/Point;

    .line 29
    .line 30
    :goto_0
    return-void
.end method

.method public final g()V
    .locals 1

    .line 1
    iget-object v0, p0, Lnlz;->l:Ljava/lang/Runnable;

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
    iput-object v0, p0, Lnlz;->l:Ljava/lang/Runnable;

    .line 10
    .line 11
    :cond_0
    const/4 v0, 0x0

    .line 12
    iput-boolean v0, p0, Lnlz;->m:Z

    .line 13
    .line 14
    return-void
.end method

.method public final h()V
    .locals 3

    .line 1
    iget-object v0, p0, Lnlz;->l:Ljava/lang/Runnable;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-static {v0}, Lvmf;->f(Ljava/lang/Runnable;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    const/4 v0, 0x1

    .line 9
    iput-boolean v0, p0, Lnlz;->m:Z

    .line 10
    .line 11
    new-instance v0, Lnbe;

    .line 12
    .line 13
    const/16 v1, 0x12

    .line 14
    .line 15
    invoke-direct {v0, p0, v1}, Lnbe;-><init>(Ljava/lang/Object;I)V

    .line 16
    .line 17
    .line 18
    iput-object v0, p0, Lnlz;->l:Ljava/lang/Runnable;

    .line 19
    .line 20
    const-wide/16 v1, 0x1f4

    .line 21
    .line 22
    invoke-static {v0, v1, v2}, Lvmf;->d(Ljava/lang/Runnable;J)V

    .line 23
    .line 24
    .line 25
    return-void
.end method

.method public final i(Landroid/view/View;Lmsa;Lmsa;Z)V
    .locals 21

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p3

    .line 4
    .line 5
    move/from16 v2, p4

    .line 6
    .line 7
    sget-object v3, Lnlz;->a:Lxhg;

    .line 8
    .line 9
    invoke-virtual {v3}, Lxgw;->b()Lxhu;

    .line 10
    .line 11
    .line 12
    move-result-object v3

    .line 13
    check-cast v3, Lxhd;

    .line 14
    .line 15
    const/16 v4, 0x27a

    .line 16
    .line 17
    const-string v5, "WidgetViewShowingController.java"

    .line 18
    .line 19
    const-string v6, "com/google/android/libraries/inputmethod/companionwidget/WidgetViewShowingController"

    .line 20
    .line 21
    const-string v7, "showWidgetKeyboardInternal"

    .line 22
    .line 23
    invoke-interface {v3, v6, v7, v4, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 24
    .line 25
    .line 26
    move-result-object v3

    .line 27
    check-cast v3, Lxhd;

    .line 28
    .line 29
    const-string v4, "Show companion widget"

    .line 30
    .line 31
    invoke-interface {v3, v4}, Lxhd;->t(Ljava/lang/String;)V

    .line 32
    .line 33
    .line 34
    new-instance v3, Lmgh;

    .line 35
    .line 36
    const/4 v4, 0x7

    .line 37
    const/4 v5, 0x0

    .line 38
    invoke-direct {v3, v0, v1, v4, v5}, Lmgh;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 39
    .line 40
    .line 41
    new-instance v6, Lnbe;

    .line 42
    .line 43
    const/16 v7, 0x11

    .line 44
    .line 45
    invoke-direct {v6, v0, v7}, Lnbe;-><init>(Ljava/lang/Object;I)V

    .line 46
    .line 47
    .line 48
    iget-boolean v7, v0, Lnlz;->m:Z

    .line 49
    .line 50
    const/4 v8, 0x1

    .line 51
    if-nez v7, :cond_17

    .line 52
    .line 53
    iget-object v7, v0, Lnlz;->c:Lppl;

    .line 54
    .line 55
    iget-object v9, v0, Lnlz;->r:Lsqe;

    .line 56
    .line 57
    invoke-virtual {v7}, Lppl;->b()Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 58
    .line 59
    .line 60
    move-result-object v7

    .line 61
    invoke-virtual {v9}, Lsqe;->n()Lqxf;

    .line 62
    .line 63
    .line 64
    move-result-object v11

    .line 65
    if-eqz v7, :cond_17

    .line 66
    .line 67
    if-eqz v11, :cond_17

    .line 68
    .line 69
    invoke-virtual {v9}, Lsqe;->l()Landroid/view/View;

    .line 70
    .line 71
    .line 72
    move-result-object v10

    .line 73
    iget-object v9, v9, Lsqe;->a:Ljava/lang/Object;

    .line 74
    .line 75
    check-cast v9, Lnls;

    .line 76
    .line 77
    iget-object v9, v9, Lnls;->s:Loki;

    .line 78
    .line 79
    if-eqz v9, :cond_0

    .line 80
    .line 81
    invoke-virtual {v9}, Loki;->f()I

    .line 82
    .line 83
    .line 84
    move-result v9

    .line 85
    goto :goto_0

    .line 86
    :cond_0
    move v9, v8

    .line 87
    :goto_0
    invoke-static {}, Lskm;->h()Z

    .line 88
    .line 89
    .line 90
    move-result v12

    .line 91
    if-eqz v12, :cond_17

    .line 92
    .line 93
    instance-of v12, v7, Lcom/google/android/libraries/inputmethod/companionwidget/widget/RamblerAlWidgetSoftKeyboardView;

    .line 94
    .line 95
    const/4 v14, 0x3

    .line 96
    const/4 v15, 0x0

    .line 97
    if-eqz v12, :cond_1

    .line 98
    .line 99
    move-object v1, v7

    .line 100
    check-cast v1, Lcom/google/android/libraries/inputmethod/companionwidget/widget/RamblerAlWidgetSoftKeyboardView;

    .line 101
    .line 102
    invoke-virtual {v1}, Lcom/google/android/libraries/inputmethod/companionwidget/widget/RamblerAlWidgetSoftKeyboardView;->c()Landroid/animation/Animator;

    .line 103
    .line 104
    .line 105
    move-result-object v1

    .line 106
    new-instance v2, Lnnd;

    .line 107
    .line 108
    invoke-direct {v2, v3}, Lnnd;-><init>(Ljava/lang/Runnable;)V

    .line 109
    .line 110
    .line 111
    invoke-virtual {v1, v2}, Landroid/animation/Animator;->addListener(Landroid/animation/Animator$AnimatorListener;)V

    .line 112
    .line 113
    .line 114
    goto/16 :goto_2

    .line 115
    .line 116
    :cond_1
    if-eqz v2, :cond_4

    .line 117
    .line 118
    invoke-virtual {v7}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 119
    .line 120
    .line 121
    move-result-object v12

    .line 122
    const-string v13, "vertical_"

    .line 123
    .line 124
    invoke-static {v12, v1, v13}, Lpjh;->aa(Landroid/content/Context;Lmsa;Ljava/lang/String;)Landroid/graphics/PointF;

    .line 125
    .line 126
    .line 127
    move-result-object v1

    .line 128
    invoke-static {v12, v8}, Lpjh;->ab(Landroid/content/Context;Z)Landroid/graphics/Rect;

    .line 129
    .line 130
    .line 131
    move-result-object v13

    .line 132
    iget v1, v1, Landroid/graphics/PointF;->x:F

    .line 133
    .line 134
    invoke-static {v1}, Lpjh;->ar(F)Z

    .line 135
    .line 136
    .line 137
    move-result v16

    .line 138
    if-nez v16, :cond_2

    .line 139
    .line 140
    invoke-static {v12}, Lpjh;->Y(Landroid/content/Context;)I

    .line 141
    .line 142
    .line 143
    move-result v1

    .line 144
    invoke-static {v13, v1}, Lpjh;->ax(Landroid/graphics/Rect;I)Landroid/graphics/Point;

    .line 145
    .line 146
    .line 147
    move-result-object v1

    .line 148
    iget v1, v1, Landroid/graphics/Point;->x:I

    .line 149
    .line 150
    int-to-float v1, v1

    .line 151
    :cond_2
    invoke-virtual {v13}, Landroid/graphics/Rect;->centerX()I

    .line 152
    .line 153
    .line 154
    move-result v12

    .line 155
    int-to-float v12, v12

    .line 156
    cmpl-float v1, v1, v12

    .line 157
    .line 158
    if-lez v1, :cond_3

    .line 159
    .line 160
    const/4 v1, 0x2

    .line 161
    goto :goto_1

    .line 162
    :cond_3
    move v1, v8

    .line 163
    goto :goto_1

    .line 164
    :cond_4
    invoke-virtual {v7}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 165
    .line 166
    .line 167
    move-result-object v12

    .line 168
    const-string v13, ""

    .line 169
    .line 170
    invoke-static {v12, v1, v13}, Lpjh;->aa(Landroid/content/Context;Lmsa;Ljava/lang/String;)Landroid/graphics/PointF;

    .line 171
    .line 172
    .line 173
    move-result-object v1

    .line 174
    invoke-static {v12, v15}, Lpjh;->ab(Landroid/content/Context;Z)Landroid/graphics/Rect;

    .line 175
    .line 176
    .line 177
    move-result-object v13

    .line 178
    iget v1, v1, Landroid/graphics/PointF;->y:F

    .line 179
    .line 180
    invoke-static {v1}, Lpjh;->ar(F)Z

    .line 181
    .line 182
    .line 183
    move-result v16

    .line 184
    if-nez v16, :cond_5

    .line 185
    .line 186
    invoke-static {v12}, Lpjh;->X(Landroid/content/Context;)I

    .line 187
    .line 188
    .line 189
    move-result v1

    .line 190
    invoke-static {v13, v1}, Lpjh;->aw(Landroid/graphics/Rect;I)Landroid/graphics/Point;

    .line 191
    .line 192
    .line 193
    move-result-object v1

    .line 194
    iget v1, v1, Landroid/graphics/Point;->y:I

    .line 195
    .line 196
    int-to-float v1, v1

    .line 197
    :cond_5
    iget v13, v13, Landroid/graphics/Rect;->bottom:I

    .line 198
    .line 199
    invoke-static {v12}, Lpjh;->X(Landroid/content/Context;)I

    .line 200
    .line 201
    .line 202
    move-result v4

    .line 203
    int-to-float v4, v4

    .line 204
    const/high16 v17, 0x3f000000    # 0.5f

    .line 205
    .line 206
    mul-float v4, v4, v17

    .line 207
    .line 208
    add-float/2addr v1, v4

    .line 209
    float-to-int v1, v1

    .line 210
    invoke-static {v12, v13, v1}, Lpjh;->au(Landroid/content/Context;II)Z

    .line 211
    .line 212
    .line 213
    move-result v1

    .line 214
    if-eq v8, v1, :cond_6

    .line 215
    .line 216
    move v1, v15

    .line 217
    goto :goto_1

    .line 218
    :cond_6
    move v1, v14

    .line 219
    :goto_1
    invoke-static {v7, v2, v1}, Lnne;->b(Landroid/view/View;ZI)Landroid/animation/Animator;

    .line 220
    .line 221
    .line 222
    move-result-object v2

    .line 223
    new-instance v4, Lnmq;

    .line 224
    .line 225
    invoke-direct {v4, v7, v1, v3}, Lnmq;-><init>(Landroid/view/View;ILjava/lang/Runnable;)V

    .line 226
    .line 227
    .line 228
    invoke-virtual {v2, v4}, Landroid/animation/Animator;->addListener(Landroid/animation/Animator$AnimatorListener;)V

    .line 229
    .line 230
    .line 231
    move-object v1, v2

    .line 232
    :goto_2
    new-instance v2, Lnnb;

    .line 233
    .line 234
    invoke-direct {v2, v7, v6}, Lnnb;-><init>(Landroid/view/View;Ljava/lang/Runnable;)V

    .line 235
    .line 236
    .line 237
    invoke-virtual {v1, v2}, Landroid/animation/Animator;->addListener(Landroid/animation/Animator$AnimatorListener;)V

    .line 238
    .line 239
    .line 240
    if-nez p2, :cond_16

    .line 241
    .line 242
    if-eqz v10, :cond_16

    .line 243
    .line 244
    invoke-virtual {v10}, Landroid/view/View;->isShown()Z

    .line 245
    .line 246
    .line 247
    move-result v2

    .line 248
    if-eqz v2, :cond_16

    .line 249
    .line 250
    invoke-virtual {v10}, Landroid/view/View;->getHeight()I

    .line 251
    .line 252
    .line 253
    move-result v2

    .line 254
    filled-new-array {v15, v2}, [I

    .line 255
    .line 256
    .line 257
    move-result-object v2

    .line 258
    invoke-static {v2, v10}, Ltrw;->F([ILandroid/view/View;)V

    .line 259
    .line 260
    .line 261
    if-eq v9, v14, :cond_7

    .line 262
    .line 263
    const v4, 0x7f0b03f8

    .line 264
    .line 265
    .line 266
    invoke-static {v10, v4}, Ltrw;->m(Landroid/view/View;I)Landroid/view/ViewGroup;

    .line 267
    .line 268
    .line 269
    move-result-object v4

    .line 270
    goto :goto_3

    .line 271
    :cond_7
    move-object v4, v5

    .line 272
    :goto_3
    if-nez v4, :cond_8

    .line 273
    .line 274
    move-object v4, v10

    .line 275
    :cond_8
    invoke-virtual {v4}, Landroid/view/View;->isLayoutRequested()Z

    .line 276
    .line 277
    .line 278
    move-result v12

    .line 279
    if-nez v12, :cond_9

    .line 280
    .line 281
    move/from16 v17, v8

    .line 282
    .line 283
    goto :goto_6

    .line 284
    :cond_9
    invoke-virtual {v4}, Landroid/view/View;->isInLayout()Z

    .line 285
    .line 286
    .line 287
    move-result v12

    .line 288
    if-nez v12, :cond_b

    .line 289
    .line 290
    invoke-virtual {v4}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 291
    .line 292
    .line 293
    move-result-object v12

    .line 294
    check-cast v12, Landroid/view/ViewGroup$MarginLayoutParams;

    .line 295
    .line 296
    invoke-virtual {v4}, Landroid/view/View;->getMeasuredWidth()I

    .line 297
    .line 298
    .line 299
    move-result v13

    .line 300
    const/high16 v14, 0x40000000    # 2.0f

    .line 301
    .line 302
    invoke-static {v13, v14}, Landroid/view/View$MeasureSpec;->makeMeasureSpec(II)I

    .line 303
    .line 304
    .line 305
    move-result v13

    .line 306
    invoke-static {}, Ltsh;->v()I

    .line 307
    .line 308
    .line 309
    move-result v14

    .line 310
    move/from16 v17, v8

    .line 311
    .line 312
    const/high16 v8, -0x80000000

    .line 313
    .line 314
    invoke-static {v14, v8}, Landroid/view/View$MeasureSpec;->makeMeasureSpec(II)I

    .line 315
    .line 316
    .line 317
    move-result v8

    .line 318
    if-eqz v12, :cond_a

    .line 319
    .line 320
    iget v12, v12, Landroid/view/ViewGroup$MarginLayoutParams;->height:I

    .line 321
    .line 322
    goto :goto_4

    .line 323
    :cond_a
    move v12, v15

    .line 324
    :goto_4
    invoke-static {v8, v15, v12}, Landroid/view/ViewGroup;->getChildMeasureSpec(III)I

    .line 325
    .line 326
    .line 327
    move-result v8

    .line 328
    invoke-virtual {v4, v13, v8}, Landroid/view/View;->measure(II)V

    .line 329
    .line 330
    .line 331
    goto :goto_5

    .line 332
    :cond_b
    move/from16 v17, v8

    .line 333
    .line 334
    :goto_5
    invoke-virtual {v4}, Landroid/view/View;->getMeasuredWidth()I

    .line 335
    .line 336
    .line 337
    move-result v8

    .line 338
    invoke-virtual {v4}, Landroid/view/View;->getMeasuredHeight()I

    .line 339
    .line 340
    .line 341
    move-result v12

    .line 342
    invoke-virtual {v4, v15, v15, v8, v12}, Landroid/view/View;->layout(IIII)V

    .line 343
    .line 344
    .line 345
    :goto_6
    invoke-virtual {v10}, Landroid/view/View;->getWidth()I

    .line 346
    .line 347
    .line 348
    move-result v8

    .line 349
    if-eqz v8, :cond_11

    .line 350
    .line 351
    invoke-virtual {v10}, Landroid/view/View;->getHeight()I

    .line 352
    .line 353
    .line 354
    move-result v8

    .line 355
    if-eqz v8, :cond_11

    .line 356
    .line 357
    filled-new-array {v15, v15}, [I

    .line 358
    .line 359
    .line 360
    move-result-object v8

    .line 361
    if-eq v4, v10, :cond_c

    .line 362
    .line 363
    invoke-static {v8, v10, v4}, Ltrw;->O([ILandroid/view/View;Landroid/view/View;)V

    .line 364
    .line 365
    .line 366
    :cond_c
    const v12, 0x7f0b05be

    .line 367
    .line 368
    .line 369
    invoke-virtual {v10, v12}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 370
    .line 371
    .line 372
    move-result-object v12

    .line 373
    if-eqz v12, :cond_d

    .line 374
    .line 375
    invoke-virtual {v12}, Landroid/view/View;->getVisibility()I

    .line 376
    .line 377
    .line 378
    move-result v13

    .line 379
    goto :goto_7

    .line 380
    :cond_d
    const/16 v13, 0x8

    .line 381
    .line 382
    :goto_7
    if-eqz v12, :cond_e

    .line 383
    .line 384
    if-eqz v13, :cond_e

    .line 385
    .line 386
    invoke-virtual {v12, v15}, Landroid/view/View;->setVisibility(I)V

    .line 387
    .line 388
    .line 389
    :cond_e
    invoke-virtual {v10}, Landroid/view/View;->getWidth()I

    .line 390
    .line 391
    .line 392
    move-result v14

    .line 393
    invoke-virtual {v4}, Landroid/view/View;->getHeight()I

    .line 394
    .line 395
    .line 396
    move-result v18

    .line 397
    aget v19, v8, v17

    .line 398
    .line 399
    move/from16 v20, v15

    .line 400
    .line 401
    sub-int v15, v18, v19

    .line 402
    .line 403
    sget-object v5, Landroid/graphics/Bitmap$Config;->ARGB_8888:Landroid/graphics/Bitmap$Config;

    .line 404
    .line 405
    invoke-static {v14, v15, v5}, Landroid/graphics/Bitmap;->createBitmap(IILandroid/graphics/Bitmap$Config;)Landroid/graphics/Bitmap;

    .line 406
    .line 407
    .line 408
    move-result-object v5

    .line 409
    move-object/from16 v19, v1

    .line 410
    .line 411
    new-instance v1, Landroid/graphics/Canvas;

    .line 412
    .line 413
    invoke-direct {v1, v5}, Landroid/graphics/Canvas;-><init>(Landroid/graphics/Bitmap;)V

    .line 414
    .line 415
    .line 416
    aget v8, v8, v17

    .line 417
    .line 418
    neg-int v8, v8

    .line 419
    int-to-float v8, v8

    .line 420
    move-object/from16 p2, v2

    .line 421
    .line 422
    const/4 v2, 0x0

    .line 423
    invoke-virtual {v1, v2, v8}, Landroid/graphics/Canvas;->translate(FF)V

    .line 424
    .line 425
    .line 426
    invoke-virtual {v4, v1}, Landroid/view/View;->draw(Landroid/graphics/Canvas;)V

    .line 427
    .line 428
    .line 429
    new-instance v1, Landroid/view/View;

    .line 430
    .line 431
    invoke-virtual {v10}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 432
    .line 433
    .line 434
    move-result-object v2

    .line 435
    invoke-direct {v1, v2}, Landroid/view/View;-><init>(Landroid/content/Context;)V

    .line 436
    .line 437
    .line 438
    new-instance v2, Landroid/view/ViewGroup$LayoutParams;

    .line 439
    .line 440
    invoke-direct {v2, v14, v15}, Landroid/view/ViewGroup$LayoutParams;-><init>(II)V

    .line 441
    .line 442
    .line 443
    invoke-virtual {v1, v2}, Landroid/view/View;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 444
    .line 445
    .line 446
    invoke-virtual {v10}, Landroid/view/View;->getElevation()F

    .line 447
    .line 448
    .line 449
    move-result v2

    .line 450
    invoke-virtual {v1, v2}, Landroid/view/View;->setElevation(F)V

    .line 451
    .line 452
    .line 453
    new-instance v2, Landroid/graphics/drawable/BitmapDrawable;

    .line 454
    .line 455
    invoke-virtual {v10}, Landroid/view/View;->getResources()Landroid/content/res/Resources;

    .line 456
    .line 457
    .line 458
    move-result-object v4

    .line 459
    invoke-direct {v2, v4, v5}, Landroid/graphics/drawable/BitmapDrawable;-><init>(Landroid/content/res/Resources;Landroid/graphics/Bitmap;)V

    .line 460
    .line 461
    .line 462
    invoke-virtual {v1, v2}, Landroid/view/View;->setBackground(Landroid/graphics/drawable/Drawable;)V

    .line 463
    .line 464
    .line 465
    invoke-virtual {v10}, Landroid/view/View;->getOutlineProvider()Landroid/view/ViewOutlineProvider;

    .line 466
    .line 467
    .line 468
    move-result-object v2

    .line 469
    invoke-virtual {v1, v2}, Landroid/view/View;->setOutlineProvider(Landroid/view/ViewOutlineProvider;)V

    .line 470
    .line 471
    .line 472
    invoke-virtual {v10}, Landroid/view/View;->getClipToOutline()Z

    .line 473
    .line 474
    .line 475
    move-result v2

    .line 476
    invoke-virtual {v1, v2}, Landroid/view/View;->setClipToOutline(Z)V

    .line 477
    .line 478
    .line 479
    invoke-virtual {v10}, Landroid/view/View;->getOutlineProvider()Landroid/view/ViewOutlineProvider;

    .line 480
    .line 481
    .line 482
    move-result-object v2

    .line 483
    if-eqz v2, :cond_f

    .line 484
    .line 485
    new-instance v4, Landroid/graphics/Outline;

    .line 486
    .line 487
    invoke-direct {v4}, Landroid/graphics/Outline;-><init>()V

    .line 488
    .line 489
    .line 490
    invoke-virtual {v2, v10, v4}, Landroid/view/ViewOutlineProvider;->getOutline(Landroid/view/View;Landroid/graphics/Outline;)V

    .line 491
    .line 492
    .line 493
    new-instance v2, Lnms;

    .line 494
    .line 495
    invoke-direct {v2, v4}, Lnms;-><init>(Landroid/graphics/Outline;)V

    .line 496
    .line 497
    .line 498
    invoke-virtual {v1, v2}, Landroid/view/View;->setOutlineProvider(Landroid/view/ViewOutlineProvider;)V

    .line 499
    .line 500
    .line 501
    const/4 v2, 0x0

    .line 502
    goto :goto_8

    .line 503
    :cond_f
    const/4 v2, 0x0

    .line 504
    invoke-virtual {v1, v2}, Landroid/view/View;->setOutlineProvider(Landroid/view/ViewOutlineProvider;)V

    .line 505
    .line 506
    .line 507
    :goto_8
    if-eqz v12, :cond_10

    .line 508
    .line 509
    if-eqz v13, :cond_10

    .line 510
    .line 511
    invoke-virtual {v12, v13}, Landroid/view/View;->setVisibility(I)V

    .line 512
    .line 513
    .line 514
    :cond_10
    move-object v12, v1

    .line 515
    goto :goto_9

    .line 516
    :cond_11
    move-object/from16 v19, v1

    .line 517
    .line 518
    move-object/from16 p2, v2

    .line 519
    .line 520
    move-object v2, v5

    .line 521
    move/from16 v20, v15

    .line 522
    .line 523
    sget-object v1, Lnne;->a:Lxhg;

    .line 524
    .line 525
    invoke-virtual {v1}, Lxgw;->d()Lxhu;

    .line 526
    .line 527
    .line 528
    move-result-object v1

    .line 529
    check-cast v1, Lxhd;

    .line 530
    .line 531
    const/16 v4, 0x38c

    .line 532
    .line 533
    const-string v5, "WidgetAnimationUtils.java"

    .line 534
    .line 535
    const-string v8, "com/google/android/libraries/inputmethod/companionwidget/animation/WidgetAnimationUtils"

    .line 536
    .line 537
    const-string v12, "createAnimatedKeyboardAreaViewForCollapse"

    .line 538
    .line 539
    invoke-interface {v1, v8, v12, v4, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 540
    .line 541
    .line 542
    move-result-object v1

    .line 543
    check-cast v1, Lxhd;

    .line 544
    .line 545
    const-string v4, "The keyboard area width or height is 0"

    .line 546
    .line 547
    invoke-interface {v1, v4}, Lxhd;->t(Ljava/lang/String;)V

    .line 548
    .line 549
    .line 550
    move-object v12, v2

    .line 551
    :goto_9
    if-eqz v12, :cond_14

    .line 552
    .line 553
    aget v13, p2, v20

    .line 554
    .line 555
    aget v1, p2, v17

    .line 556
    .line 557
    invoke-virtual {v10}, Landroid/view/View;->getHeight()I

    .line 558
    .line 559
    .line 560
    move-result v4

    .line 561
    sub-int v14, v1, v4

    .line 562
    .line 563
    invoke-virtual {v12}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 564
    .line 565
    .line 566
    move-result-object v1

    .line 567
    if-eqz v1, :cond_12

    .line 568
    .line 569
    iget v1, v1, Landroid/view/ViewGroup$LayoutParams;->height:I

    .line 570
    .line 571
    goto :goto_a

    .line 572
    :cond_12
    move/from16 v1, v20

    .line 573
    .line 574
    :goto_a
    if-gtz v1, :cond_13

    .line 575
    .line 576
    move-object v1, v2

    .line 577
    const/4 v4, 0x2

    .line 578
    goto :goto_b

    .line 579
    :cond_13
    invoke-static {v9}, Lpvr;->u(I)Z

    .line 580
    .line 581
    .line 582
    move-result v4

    .line 583
    xor-int/lit8 v15, v4, 0x1

    .line 584
    .line 585
    add-int/2addr v1, v14

    .line 586
    filled-new-array {v14, v1}, [I

    .line 587
    .line 588
    .line 589
    move-result-object v1

    .line 590
    invoke-static {v1}, Landroid/animation/ValueAnimator;->ofInt([I)Landroid/animation/ValueAnimator;

    .line 591
    .line 592
    .line 593
    move-result-object v1

    .line 594
    invoke-virtual {v12}, Landroid/view/View;->getResources()Landroid/content/res/Resources;

    .line 595
    .line 596
    .line 597
    move-result-object v4

    .line 598
    const v5, 0x7f0c006a

    .line 599
    .line 600
    .line 601
    invoke-virtual {v4, v5}, Landroid/content/res/Resources;->getInteger(I)I

    .line 602
    .line 603
    .line 604
    move-result v4

    .line 605
    int-to-long v4, v4

    .line 606
    invoke-virtual {v1, v4, v5}, Landroid/animation/ValueAnimator;->setDuration(J)Landroid/animation/ValueAnimator;

    .line 607
    .line 608
    .line 609
    new-instance v10, Lnmr;

    .line 610
    .line 611
    const/4 v4, 0x2

    .line 612
    invoke-direct/range {v10 .. v15}, Lnmr;-><init>(Lqxf;Landroid/view/View;IIZ)V

    .line 613
    .line 614
    .line 615
    invoke-virtual {v1, v10}, Landroid/animation/ValueAnimator;->addListener(Landroid/animation/Animator$AnimatorListener;)V

    .line 616
    .line 617
    .line 618
    new-instance v5, Lggm;

    .line 619
    .line 620
    const/4 v8, 0x7

    .line 621
    invoke-direct {v5, v11, v12, v8}, Lggm;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 622
    .line 623
    .line 624
    invoke-virtual {v1, v5}, Landroid/animation/ValueAnimator;->addUpdateListener(Landroid/animation/ValueAnimator$AnimatorUpdateListener;)V

    .line 625
    .line 626
    .line 627
    invoke-virtual {v12}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 628
    .line 629
    .line 630
    move-result-object v5

    .line 631
    new-instance v8, Lcco;

    .line 632
    .line 633
    invoke-direct {v8}, Ljava/lang/Object;-><init>()V

    .line 634
    .line 635
    .line 636
    const v9, 0x7f04083e

    .line 637
    .line 638
    .line 639
    invoke-static {v5, v9, v8}, Lvzc;->c(Landroid/content/Context;ILandroid/animation/TimeInterpolator;)Landroid/animation/TimeInterpolator;

    .line 640
    .line 641
    .line 642
    move-result-object v5

    .line 643
    invoke-virtual {v1, v5}, Landroid/animation/ValueAnimator;->setInterpolator(Landroid/animation/TimeInterpolator;)V

    .line 644
    .line 645
    .line 646
    :goto_b
    if-nez v1, :cond_15

    .line 647
    .line 648
    :cond_14
    move-object v5, v2

    .line 649
    goto :goto_c

    .line 650
    :cond_15
    new-instance v5, Landroid/animation/AnimatorSet;

    .line 651
    .line 652
    invoke-direct {v5}, Landroid/animation/AnimatorSet;-><init>()V

    .line 653
    .line 654
    .line 655
    new-array v2, v4, [Landroid/animation/Animator;

    .line 656
    .line 657
    aput-object v1, v2, v20

    .line 658
    .line 659
    aput-object v19, v2, v17

    .line 660
    .line 661
    invoke-virtual {v5, v2}, Landroid/animation/AnimatorSet;->playSequentially([Landroid/animation/Animator;)V

    .line 662
    .line 663
    .line 664
    new-instance v1, Lnnc;

    .line 665
    .line 666
    invoke-direct {v1, v7}, Lnnc;-><init>(Landroid/view/View;)V

    .line 667
    .line 668
    .line 669
    invoke-virtual {v5, v1}, Landroid/animation/AnimatorSet;->addListener(Landroid/animation/Animator$AnimatorListener;)V

    .line 670
    .line 671
    .line 672
    goto :goto_c

    .line 673
    :cond_16
    move-object/from16 v19, v1

    .line 674
    .line 675
    move/from16 v17, v8

    .line 676
    .line 677
    move-object/from16 v5, v19

    .line 678
    .line 679
    goto :goto_c

    .line 680
    :cond_17
    move/from16 v17, v8

    .line 681
    .line 682
    :goto_c
    iput-object v5, v0, Lnlz;->i:Landroid/animation/Animator;

    .line 683
    .line 684
    iget-object v7, v0, Lnlz;->c:Lppl;

    .line 685
    .line 686
    iget-object v1, v0, Lnlz;->p:Lmsa;

    .line 687
    .line 688
    invoke-static {v1}, Lnlz;->q(Lmsa;)Z

    .line 689
    .line 690
    .line 691
    move-result v1

    .line 692
    move/from16 v2, v17

    .line 693
    .line 694
    if-eq v2, v1, :cond_18

    .line 695
    .line 696
    const/16 v1, 0x400

    .line 697
    .line 698
    goto :goto_d

    .line 699
    :cond_18
    const/16 v1, 0x1000

    .line 700
    .line 701
    :goto_d
    iget-boolean v14, v0, Lnlz;->m:Z

    .line 702
    .line 703
    iget-object v15, v0, Lnlz;->i:Landroid/animation/Animator;

    .line 704
    .line 705
    const v2, 0x8100

    .line 706
    .line 707
    .line 708
    or-int v9, v1, v2

    .line 709
    .line 710
    const/4 v12, 0x0

    .line 711
    const/4 v13, 0x1

    .line 712
    const/high16 v10, 0x3f000000    # 0.5f

    .line 713
    .line 714
    move v11, v10

    .line 715
    move-object/from16 v8, p1

    .line 716
    .line 717
    invoke-virtual/range {v7 .. v15}, Lppl;->j(Landroid/view/View;IFFZZZLandroid/animation/Animator;)V

    .line 718
    .line 719
    .line 720
    iget-object v1, v0, Lnlz;->i:Landroid/animation/Animator;

    .line 721
    .line 722
    if-nez v1, :cond_19

    .line 723
    .line 724
    invoke-interface {v6}, Ljava/lang/Runnable;->run()V

    .line 725
    .line 726
    .line 727
    invoke-interface {v3}, Ljava/lang/Runnable;->run()V

    .line 728
    .line 729
    .line 730
    :cond_19
    invoke-direct {v0}, Lnlz;->n()V

    .line 731
    .line 732
    .line 733
    return-void
.end method

.method public final j(Lmsa;Lmsa;Z)V
    .locals 8

    .line 1
    invoke-static {}, Lmtq;->D()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const-string v1, "showWidgetView"

    .line 6
    .line 7
    const-string v2, "com/google/android/libraries/inputmethod/companionwidget/WidgetViewShowingController"

    .line 8
    .line 9
    const/4 v3, 0x0

    .line 10
    const-string v4, "WidgetViewShowingController.java"

    .line 11
    .line 12
    if-nez v0, :cond_0

    .line 13
    .line 14
    if-eqz p3, :cond_0

    .line 15
    .line 16
    sget-object p3, Lnlz;->a:Lxhg;

    .line 17
    .line 18
    invoke-virtual {p3}, Lxgw;->c()Lxhu;

    .line 19
    .line 20
    .line 21
    move-result-object p3

    .line 22
    check-cast p3, Lxhd;

    .line 23
    .line 24
    const/16 v0, 0x18a

    .line 25
    .line 26
    invoke-interface {p3, v2, v1, v0, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 27
    .line 28
    .line 29
    move-result-object p3

    .line 30
    check-cast p3, Lxhd;

    .line 31
    .line 32
    const-string v0, "The rambler/signboard toolbar shouldn\'t be vertical"

    .line 33
    .line 34
    invoke-interface {p3, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 35
    .line 36
    .line 37
    move p3, v3

    .line 38
    :cond_0
    iget-object v0, p0, Lnlz;->i:Landroid/animation/Animator;

    .line 39
    .line 40
    if-eqz v0, :cond_1

    .line 41
    .line 42
    invoke-virtual {v0}, Landroid/animation/Animator;->isRunning()Z

    .line 43
    .line 44
    .line 45
    move-result v0

    .line 46
    if-eqz v0, :cond_1

    .line 47
    .line 48
    iget-object v0, p0, Lnlz;->i:Landroid/animation/Animator;

    .line 49
    .line 50
    invoke-virtual {v0}, Landroid/animation/Animator;->cancel()V

    .line 51
    .line 52
    .line 53
    :cond_1
    iget-object v0, p0, Lnlz;->j:Landroid/animation/Animator;

    .line 54
    .line 55
    if-eqz v0, :cond_2

    .line 56
    .line 57
    invoke-virtual {v0}, Landroid/animation/Animator;->isRunning()Z

    .line 58
    .line 59
    .line 60
    move-result v0

    .line 61
    if-eqz v0, :cond_2

    .line 62
    .line 63
    iget-object v0, p0, Lnlz;->j:Landroid/animation/Animator;

    .line 64
    .line 65
    invoke-virtual {v0}, Landroid/animation/Animator;->cancel()V

    .line 66
    .line 67
    .line 68
    :cond_2
    const/4 v0, 0x0

    .line 69
    iput-object v0, p0, Lnlz;->j:Landroid/animation/Animator;

    .line 70
    .line 71
    if-ne p1, p2, :cond_3

    .line 72
    .line 73
    iget-boolean v5, p0, Lnlz;->t:Z

    .line 74
    .line 75
    if-eq v5, p3, :cond_4

    .line 76
    .line 77
    :cond_3
    iput-object v0, p0, Lnlz;->n:Landroid/graphics/Point;

    .line 78
    .line 79
    invoke-virtual {p0}, Lnlz;->g()V

    .line 80
    .line 81
    .line 82
    :cond_4
    iput-object v0, p0, Lnlz;->i:Landroid/animation/Animator;

    .line 83
    .line 84
    iput-object p2, p0, Lnlz;->p:Lmsa;

    .line 85
    .line 86
    iput-boolean p3, p0, Lnlz;->t:Z

    .line 87
    .line 88
    invoke-direct {p0, p2, p3}, Lnlz;->m(Lmsa;Z)I

    .line 89
    .line 90
    .line 91
    move-result v0

    .line 92
    sget-object v5, Lmsa;->d:Lmsa;

    .line 93
    .line 94
    const/4 v6, 0x1

    .line 95
    if-ne p2, v5, :cond_5

    .line 96
    .line 97
    sget-object v5, Lmsb;->m:Lomh;

    .line 98
    .line 99
    invoke-interface {v5}, Lomh;->g()Ljava/lang/Object;

    .line 100
    .line 101
    .line 102
    move-result-object v5

    .line 103
    check-cast v5, Ljava/lang/Boolean;

    .line 104
    .line 105
    invoke-virtual {v5}, Ljava/lang/Boolean;->booleanValue()Z

    .line 106
    .line 107
    .line 108
    move-result v5

    .line 109
    if-eqz v5, :cond_5

    .line 110
    .line 111
    move v3, v6

    .line 112
    :cond_5
    iget-object v5, p0, Lnlz;->c:Lppl;

    .line 113
    .line 114
    invoke-virtual {v5, v0}, Lppl;->c(I)Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 115
    .line 116
    .line 117
    move-result-object v7

    .line 118
    invoke-direct {p0, p2, v7, p3, v3}, Lnlz;->p(Lmsa;Landroid/view/View;ZZ)V

    .line 119
    .line 120
    .line 121
    invoke-virtual {v5, v0}, Lppl;->f(I)V

    .line 122
    .line 123
    .line 124
    invoke-virtual {v5}, Lppl;->i()Z

    .line 125
    .line 126
    .line 127
    move-result v0

    .line 128
    if-eqz v0, :cond_7

    .line 129
    .line 130
    invoke-static {p2}, Lnlz;->q(Lmsa;)Z

    .line 131
    .line 132
    .line 133
    move-result p2

    .line 134
    invoke-static {p1}, Lnlz;->q(Lmsa;)Z

    .line 135
    .line 136
    .line 137
    move-result p1

    .line 138
    if-eq p2, p1, :cond_6

    .line 139
    .line 140
    sget-object p1, Lnlz;->a:Lxhg;

    .line 141
    .line 142
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 143
    .line 144
    .line 145
    move-result-object p1

    .line 146
    check-cast p1, Lxhd;

    .line 147
    .line 148
    const/16 p3, 0x1a8

    .line 149
    .line 150
    invoke-interface {p1, v2, v1, p3, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 151
    .line 152
    .line 153
    move-result-object p1

    .line 154
    check-cast p1, Lxhd;

    .line 155
    .line 156
    const-string p3, "Change popup view z order"

    .line 157
    .line 158
    invoke-interface {p1, p3}, Lxhd;->t(Ljava/lang/String;)V

    .line 159
    .line 160
    .line 161
    new-instance p1, Lrha;

    .line 162
    .line 163
    invoke-direct {p1, p2, v6}, Lrha;-><init>(ZI)V

    .line 164
    .line 165
    .line 166
    invoke-virtual {v5, p1, v6}, Lppl;->h(Ljava/util/function/Consumer;Z)V

    .line 167
    .line 168
    .line 169
    :cond_6
    invoke-direct {p0}, Lnlz;->n()V

    .line 170
    .line 171
    .line 172
    goto :goto_0

    .line 173
    :cond_7
    invoke-direct {p0, p1, p2, p3}, Lnlz;->o(Lmsa;Lmsa;Z)V

    .line 174
    .line 175
    .line 176
    :goto_0
    return-void
.end method

.method public final k()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lnlz;->g:Lnkf;

    .line 2
    .line 3
    instance-of p0, p0, Lnlu;

    .line 4
    .line 5
    return p0
.end method

.method public final l()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lnlz;->c:Lppl;

    .line 2
    .line 3
    invoke-virtual {p0}, Lppl;->i()Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method
