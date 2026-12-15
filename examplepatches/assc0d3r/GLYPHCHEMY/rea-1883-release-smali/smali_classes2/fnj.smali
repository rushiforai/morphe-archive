.class final Lfnj;
.super Lfmo;
.source "PG"


# instance fields
.field private final j:Lkab;

.field private k:Landroid/view/View;


# direct methods
.method public constructor <init>(Landroid/content/Context;Lpvz;Ljava/lang/Runnable;Ljava/util/function/Consumer;)V
    .locals 6

    .line 1
    sget-object v3, Lqgi;->d:Lqgi;

    .line 2
    .line 3
    move-object v0, p0

    .line 4
    move-object v1, p1

    .line 5
    move-object v2, p2

    .line 6
    move-object v4, p3

    .line 7
    move-object v5, p4

    .line 8
    invoke-direct/range {v0 .. v5}, Lfmo;-><init>(Landroid/content/Context;Lpvz;Lqgi;Ljava/lang/Runnable;Ljava/util/function/Consumer;)V

    .line 9
    .line 10
    .line 11
    new-instance p0, Lkab;

    .line 12
    .line 13
    invoke-direct {p0, v2, v3}, Lkab;-><init>(Lpvz;Lqgi;)V

    .line 14
    .line 15
    .line 16
    iput-object p0, v0, Lfnj;->j:Lkab;

    .line 17
    .line 18
    return-void
.end method

.method private final ai()V
    .locals 3

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-object v0, p0, Lfnj;->g:Ljava/lang/CharSequence;

    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput-boolean v0, p0, Lfnj;->h:Z

    .line 6
    .line 7
    iget-object v0, p0, Lfnj;->j:Lkab;

    .line 8
    .line 9
    iget-object v1, p0, Lfnj;->k:Landroid/view/View;

    .line 10
    .line 11
    invoke-static {v0, v1}, Lfnj;->P(Lkab;Landroid/view/View;)V

    .line 12
    .line 13
    .line 14
    const-string v1, ""

    .line 15
    .line 16
    sget-object v2, Lpvy;->d:Lpvy;

    .line 17
    .line 18
    invoke-virtual {v0, v1, v2}, Lkab;->e(Ljava/lang/CharSequence;Lpvy;)V

    .line 19
    .line 20
    .line 21
    invoke-direct {p0}, Lfnj;->aj()V

    .line 22
    .line 23
    .line 24
    return-void
.end method

.method private final aj()V
    .locals 2

    .line 1
    iget-object v0, p0, Lfnj;->k:Landroid/view/View;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    invoke-virtual {v0, v1}, Landroid/view/View;->setVisibility(I)V

    .line 7
    .line 8
    .line 9
    iget-object p0, p0, Lfnj;->k:Landroid/view/View;

    .line 10
    .line 11
    const v0, 0x7f0b2a43

    .line 12
    .line 13
    .line 14
    invoke-virtual {p0, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    if-eqz p0, :cond_0

    .line 19
    .line 20
    invoke-virtual {p0, v1}, Landroid/view/View;->setVisibility(I)V

    .line 21
    .line 22
    .line 23
    :cond_0
    return-void
.end method


# virtual methods
.method protected final A()I
    .locals 0

    .line 1
    const p0, 0x7f0b2a71

    .line 2
    .line 3
    .line 4
    return p0
.end method

.method protected final C(Landroid/view/ViewGroup;)Landroid/view/View;
    .locals 0

    .line 1
    const p0, 0x7f0b0702

    .line 2
    .line 3
    .line 4
    invoke-virtual {p1, p0}, Landroid/view/ViewGroup;->findViewById(I)Landroid/view/View;

    .line 5
    .line 6
    .line 7
    move-result-object p0

    .line 8
    return-object p0
.end method

.method protected final E()Landroid/view/View;
    .locals 0

    .line 1
    iget-object p0, p0, Lfnj;->j:Lkab;

    .line 2
    .line 3
    iget-object p0, p0, Lkab;->b:Landroid/widget/TextView;

    .line 4
    .line 5
    return-object p0
.end method

.method protected final G(Ljava/lang/String;IZ)Lmuy;
    .locals 0

    .line 1
    invoke-super {p0, p1, p2, p3}, Lfmo;->G(Ljava/lang/String;IZ)Lmuy;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    sget-object p1, Lmsa;->d:Lmsa;

    .line 6
    .line 7
    new-instance p2, Lxev;

    .line 8
    .line 9
    invoke-direct {p2, p1}, Lxev;-><init>(Ljava/lang/Object;)V

    .line 10
    .line 11
    .line 12
    const-string p1, "widget_modes"

    .line 13
    .line 14
    invoke-virtual {p0, p1, p2}, Lmuy;->c(Ljava/lang/String;Ljava/lang/Object;)V

    .line 15
    .line 16
    .line 17
    return-object p0
.end method

.method protected final I()Lmvd;
    .locals 2

    .line 1
    invoke-static {}, Lndi;->c()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    new-instance v0, Laww;

    .line 8
    .line 9
    const/4 v1, 0x5

    .line 10
    invoke-direct {v0, v1}, Laww;-><init>(I)V

    .line 11
    .line 12
    .line 13
    const v1, 0x7f080485

    .line 14
    .line 15
    .line 16
    invoke-virtual {p0, v1, v0}, Lfmo;->K(ILjava/lang/Runnable;)Lmvd;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    goto :goto_0

    .line 21
    :cond_0
    invoke-virtual {p0}, Lfmo;->w()I

    .line 22
    .line 23
    .line 24
    move-result v0

    .line 25
    invoke-virtual {p0, v0}, Lfmo;->J(I)Lmvd;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    :goto_0
    return-object p0
.end method

.method public final Q()V
    .locals 1

    .line 1
    invoke-super {p0}, Lfmo;->Q()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lfnj;->j:Lkab;

    .line 5
    .line 6
    iget-object p0, p0, Lfnj;->k:Landroid/view/View;

    .line 7
    .line 8
    invoke-static {v0, p0}, Lfnj;->P(Lkab;Landroid/view/View;)V

    .line 9
    .line 10
    .line 11
    const/4 p0, 0x1

    .line 12
    invoke-virtual {v0, p0}, Lkab;->b(Z)V

    .line 13
    .line 14
    .line 15
    return-void
.end method

.method protected final V(Landroid/view/ViewGroup;)V
    .locals 2

    .line 1
    instance-of v0, p1, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p1

    .line 6
    check-cast v0, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 7
    .line 8
    iget-object v1, p0, Lfnj;->j:Lkab;

    .line 9
    .line 10
    invoke-virtual {v1, v0}, Lkab;->g(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;)V

    .line 11
    .line 12
    .line 13
    :cond_0
    invoke-super {p0, p1}, Lfmo;->V(Landroid/view/ViewGroup;)V

    .line 14
    .line 15
    .line 16
    if-eqz p1, :cond_1

    .line 17
    .line 18
    const v0, 0x7f0b2a6e

    .line 19
    .line 20
    .line 21
    invoke-virtual {p1, v0}, Landroid/view/ViewGroup;->findViewById(I)Landroid/view/View;

    .line 22
    .line 23
    .line 24
    move-result-object p1

    .line 25
    goto :goto_0

    .line 26
    :cond_1
    const/4 p1, 0x0

    .line 27
    :goto_0
    iput-object p1, p0, Lfnj;->k:Landroid/view/View;

    .line 28
    .line 29
    return-void
.end method

.method protected final Z(Landroid/content/Context;)V
    .locals 2

    .line 1
    invoke-super {p0, p1}, Lfmo;->Z(Landroid/content/Context;)V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lfmo;->c:Landroid/view/ViewGroup;

    .line 5
    .line 6
    instance-of v1, v0, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 7
    .line 8
    if-eqz v1, :cond_0

    .line 9
    .line 10
    check-cast v0, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 11
    .line 12
    iget-object v1, p0, Lfnj;->j:Lkab;

    .line 13
    .line 14
    invoke-virtual {v1, v0}, Lkab;->g(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;)V

    .line 15
    .line 16
    .line 17
    :cond_0
    invoke-direct {p0}, Lfnj;->aj()V

    .line 18
    .line 19
    .line 20
    iget-object v0, p0, Lfnj;->j:Lkab;

    .line 21
    .line 22
    sget-object v1, Lpvy;->d:Lpvy;

    .line 23
    .line 24
    invoke-virtual {v0, v1}, Lkab;->f(Lpvy;)V

    .line 25
    .line 26
    .line 27
    invoke-virtual {p0, p1, v0}, Lfmo;->aa(Landroid/content/Context;Lkab;)V

    .line 28
    .line 29
    .line 30
    return-void
.end method

.method protected final ac(Ljava/lang/CharSequence;Z)V
    .locals 3

    .line 1
    iget-object v0, p0, Lfmo;->c:Landroid/view/ViewGroup;

    .line 2
    .line 3
    instance-of v1, v0, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 4
    .line 5
    if-eqz v1, :cond_0

    .line 6
    .line 7
    check-cast v0, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 8
    .line 9
    iget-object v1, p0, Lfnj;->j:Lkab;

    .line 10
    .line 11
    invoke-virtual {v1, v0}, Lkab;->g(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;)V

    .line 12
    .line 13
    .line 14
    :cond_0
    invoke-direct {p0}, Lfnj;->aj()V

    .line 15
    .line 16
    .line 17
    iget-object v0, p0, Lfnj;->j:Lkab;

    .line 18
    .line 19
    iget-object v1, p0, Lfnj;->k:Landroid/view/View;

    .line 20
    .line 21
    invoke-static {v0, v1}, Lfnj;->P(Lkab;Landroid/view/View;)V

    .line 22
    .line 23
    .line 24
    iget-object v1, v0, Lkab;->b:Landroid/widget/TextView;

    .line 25
    .line 26
    if-eqz v1, :cond_1

    .line 27
    .line 28
    invoke-virtual {p0}, Lfmo;->ah()Z

    .line 29
    .line 30
    .line 31
    move-result p0

    .line 32
    invoke-virtual {v1, p0}, Landroid/widget/TextView;->setAccessibilityLiveRegion(I)V

    .line 33
    .line 34
    .line 35
    :cond_1
    sget-object p0, Lpvy;->d:Lpvy;

    .line 36
    .line 37
    invoke-virtual {v0, p0}, Lkab;->f(Lpvy;)V

    .line 38
    .line 39
    .line 40
    if-eqz v1, :cond_3

    .line 41
    .line 42
    invoke-virtual {v1}, Landroid/widget/TextView;->animate()Landroid/view/ViewPropertyAnimator;

    .line 43
    .line 44
    .line 45
    move-result-object p0

    .line 46
    invoke-virtual {p0}, Landroid/view/ViewPropertyAnimator;->cancel()V

    .line 47
    .line 48
    .line 49
    const/high16 p0, 0x3f800000    # 1.0f

    .line 50
    .line 51
    if-eqz p2, :cond_2

    .line 52
    .line 53
    const/4 p2, 0x0

    .line 54
    invoke-virtual {v1, p2}, Landroid/widget/TextView;->setAlpha(F)V

    .line 55
    .line 56
    .line 57
    invoke-virtual {v1}, Landroid/widget/TextView;->animate()Landroid/view/ViewPropertyAnimator;

    .line 58
    .line 59
    .line 60
    move-result-object p2

    .line 61
    invoke-virtual {p2, p0}, Landroid/view/ViewPropertyAnimator;->alpha(F)Landroid/view/ViewPropertyAnimator;

    .line 62
    .line 63
    .line 64
    move-result-object p0

    .line 65
    const-wide/16 v1, 0x1f4

    .line 66
    .line 67
    invoke-virtual {p0, v1, v2}, Landroid/view/ViewPropertyAnimator;->setDuration(J)Landroid/view/ViewPropertyAnimator;

    .line 68
    .line 69
    .line 70
    move-result-object p0

    .line 71
    invoke-virtual {p0}, Landroid/view/ViewPropertyAnimator;->start()V

    .line 72
    .line 73
    .line 74
    goto :goto_0

    .line 75
    :cond_2
    invoke-virtual {v1, p0}, Landroid/widget/TextView;->setAlpha(F)V

    .line 76
    .line 77
    .line 78
    :cond_3
    :goto_0
    invoke-virtual {v0, p1}, Lkab;->h(Ljava/lang/CharSequence;)V

    .line 79
    .line 80
    .line 81
    return-void
.end method

.method protected final af()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final d()V
    .locals 3

    .line 1
    invoke-super {p0}, Lfmo;->d()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lfnj;->k:Landroid/view/View;

    .line 5
    .line 6
    const/4 v1, 0x0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    invoke-virtual {v0, v1}, Landroid/view/View;->setVisibility(I)V

    .line 10
    .line 11
    .line 12
    :cond_0
    invoke-static {}, Lndi;->c()Z

    .line 13
    .line 14
    .line 15
    move-result v0

    .line 16
    if-eqz v0, :cond_1

    .line 17
    .line 18
    new-instance v0, Laww;

    .line 19
    .line 20
    const/4 v2, 0x5

    .line 21
    invoke-direct {v0, v2}, Laww;-><init>(I)V

    .line 22
    .line 23
    .line 24
    const v2, 0x7f080485

    .line 25
    .line 26
    .line 27
    invoke-virtual {p0, v2, v0}, Lfmo;->H(ILjava/lang/Runnable;)Lmuy;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 32
    .line 33
    .line 34
    move-result-object v0

    .line 35
    const-string v1, "layout"

    .line 36
    .line 37
    invoke-virtual {p0, v1, v0}, Lmuy;->c(Ljava/lang/String;Ljava/lang/Object;)V

    .line 38
    .line 39
    .line 40
    invoke-virtual {p0}, Lmuy;->a()Lmvd;

    .line 41
    .line 42
    .line 43
    move-result-object p0

    .line 44
    const v0, 0x7f0b2a71

    .line 45
    .line 46
    .line 47
    invoke-static {v0, p0}, Lmvp;->a(ILmvd;)V

    .line 48
    .line 49
    .line 50
    :cond_1
    return-void
.end method

.method public final g()V
    .locals 0

    .line 1
    invoke-super {p0}, Lfmo;->g()V

    .line 2
    .line 3
    .line 4
    invoke-direct {p0}, Lfnj;->ai()V

    .line 5
    .line 6
    .line 7
    return-void
.end method

.method public final h()V
    .locals 0

    .line 1
    invoke-super {p0}, Lfmo;->h()V

    .line 2
    .line 3
    .line 4
    invoke-direct {p0}, Lfnj;->ai()V

    .line 5
    .line 6
    .line 7
    return-void
.end method

.method public final k(Z)V
    .locals 1

    .line 1
    invoke-super {p0, p1}, Lfmo;->k(Z)V

    .line 2
    .line 3
    .line 4
    iget-object p1, p0, Lfnj;->j:Lkab;

    .line 5
    .line 6
    const/4 v0, 0x0

    .line 7
    invoke-virtual {p1, v0}, Lkab;->g(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;)V

    .line 8
    .line 9
    .line 10
    iput-object v0, p0, Lfnj;->k:Landroid/view/View;

    .line 11
    .line 12
    return-void
.end method

.method public final l(Lfmg;)V
    .locals 4

    .line 1
    sget-object v0, Lfmg;->a:Lfmg;

    .line 2
    .line 3
    if-eq p1, v0, :cond_3

    .line 4
    .line 5
    iget-object v0, p0, Lfmo;->a:Lpvz;

    .line 6
    .line 7
    sget-object v1, Lqgi;->d:Lqgi;

    .line 8
    .line 9
    invoke-interface {v0, v1}, Lpvz;->a(Lqgi;)Landroid/view/View;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    check-cast v0, Landroid/view/ViewGroup;

    .line 14
    .line 15
    invoke-virtual {p0, v0}, Lfmo;->V(Landroid/view/ViewGroup;)V

    .line 16
    .line 17
    .line 18
    iget-object v0, p0, Lfnj;->g:Ljava/lang/CharSequence;

    .line 19
    .line 20
    iget-boolean v1, p0, Lfnj;->h:Z

    .line 21
    .line 22
    invoke-direct {p0}, Lfnj;->ai()V

    .line 23
    .line 24
    .line 25
    sget-object v2, Lfmg;->g:Lfmg;

    .line 26
    .line 27
    if-eq p1, v2, :cond_2

    .line 28
    .line 29
    sget-object v2, Lfmg;->f:Lfmg;

    .line 30
    .line 31
    if-eq p1, v2, :cond_1

    .line 32
    .line 33
    iget-object v2, p0, Lfnj;->d:Landroid/view/View;

    .line 34
    .line 35
    if-eqz v2, :cond_1

    .line 36
    .line 37
    sget v2, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 38
    .line 39
    const/16 v3, 0x21

    .line 40
    .line 41
    if-lt v2, v3, :cond_1

    .line 42
    .line 43
    iget-object v2, p0, Lfmo;->e:Lflw;

    .line 44
    .line 45
    if-nez v2, :cond_0

    .line 46
    .line 47
    iget-object v2, p0, Lfnj;->d:Landroid/view/View;

    .line 48
    .line 49
    invoke-virtual {v2}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 50
    .line 51
    .line 52
    move-result-object v3

    .line 53
    invoke-virtual {p0, v3}, Lfmo;->v(Landroid/content/Context;)F

    .line 54
    .line 55
    .line 56
    move-result v3

    .line 57
    invoke-static {v2, v3}, Lfhf;->l(Landroid/view/View;F)Lflw;

    .line 58
    .line 59
    .line 60
    move-result-object v2

    .line 61
    :cond_0
    iget-object v3, p0, Lfnj;->d:Landroid/view/View;

    .line 62
    .line 63
    invoke-virtual {p0, v3, v2}, Lfmo;->W(Landroid/view/View;Lflw;)V

    .line 64
    .line 65
    .line 66
    :cond_1
    const v2, 0x7f0b2a71

    .line 67
    .line 68
    .line 69
    invoke-virtual {p0}, Lfnj;->I()Lmvd;

    .line 70
    .line 71
    .line 72
    move-result-object v3

    .line 73
    invoke-static {v2, v3}, Lmvp;->a(ILmvd;)V

    .line 74
    .line 75
    .line 76
    const v2, 0x7f0b2a81

    .line 77
    .line 78
    .line 79
    invoke-virtual {p0}, Lfmo;->L()Lmvd;

    .line 80
    .line 81
    .line 82
    move-result-object v3

    .line 83
    invoke-static {v2, v3}, Lmvp;->a(ILmvd;)V

    .line 84
    .line 85
    .line 86
    :cond_2
    invoke-virtual {p1}, Lfmg;->ordinal()I

    .line 87
    .line 88
    .line 89
    move-result p1

    .line 90
    packed-switch p1, :pswitch_data_0

    .line 91
    .line 92
    .line 93
    goto :goto_0

    .line 94
    :pswitch_0
    invoke-virtual {p0}, Lfmo;->c()V

    .line 95
    .line 96
    .line 97
    goto :goto_0

    .line 98
    :pswitch_1
    invoke-virtual {p0}, Lfmo;->f()V

    .line 99
    .line 100
    .line 101
    goto :goto_0

    .line 102
    :pswitch_2
    invoke-virtual {p0}, Lfmo;->g()V

    .line 103
    .line 104
    .line 105
    goto :goto_0

    .line 106
    :pswitch_3
    invoke-virtual {p0}, Lfmo;->e()V

    .line 107
    .line 108
    .line 109
    goto :goto_0

    .line 110
    :pswitch_4
    invoke-virtual {p0}, Lfmo;->h()V

    .line 111
    .line 112
    .line 113
    :goto_0
    invoke-virtual {p0, v0, v1}, Lfmo;->U(Ljava/lang/CharSequence;Z)V

    .line 114
    .line 115
    .line 116
    :cond_3
    return-void

    .line 117
    :pswitch_data_0
    .packed-switch 0x1
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method

.method public final n(Landroid/content/Context;Lsna;Lflr;)V
    .locals 2

    .line 1
    iget-object v0, p0, Lfnj;->j:Lkab;

    .line 2
    .line 3
    iget-object v1, p0, Lfnj;->k:Landroid/view/View;

    .line 4
    .line 5
    invoke-static {v0, v1}, Lfnj;->P(Lkab;Landroid/view/View;)V

    .line 6
    .line 7
    .line 8
    invoke-super {p0, p1, p2, p3}, Lfmo;->n(Landroid/content/Context;Lsna;Lflr;)V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public final o()V
    .locals 0

    .line 1
    invoke-super {p0}, Lfmo;->o()V

    .line 2
    .line 3
    .line 4
    invoke-direct {p0}, Lfnj;->ai()V

    .line 5
    .line 6
    .line 7
    return-void
.end method

.method protected final y()I
    .locals 0

    .line 1
    const p0, 0x7f0b2a81

    .line 2
    .line 3
    .line 4
    return p0
.end method
