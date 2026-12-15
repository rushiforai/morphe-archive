.class public final Lgqi;
.super Ljava/lang/Object;
.source "PG"


# direct methods
.method public constructor <init>()V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public static final A(II)I
    .locals 4

    .line 1
    const/4 v0, 0x2

    .line 2
    if-eq p1, v0, :cond_0

    .line 3
    .line 4
    sget-object p0, Lcom/google/android/apps/inputmethod/libs/handwriting/ime/NlHandwritingIme;->u:Lxhg;

    .line 5
    .line 6
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    check-cast p0, Lxhd;

    .line 11
    .line 12
    const/16 v0, 0x142

    .line 13
    .line 14
    const-string v1, "NlHandwritingIme.java"

    .line 15
    .line 16
    const-string v2, "com/google/android/apps/inputmethod/libs/handwriting/ime/NlHandwritingIme$PredictionInContext"

    .line 17
    .line 18
    const-string v3, "getComposingLengthBeforeCursor"

    .line 19
    .line 20
    invoke-interface {p0, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    check-cast p0, Lxhd;

    .line 25
    .line 26
    add-int/lit8 p1, p1, -0x1

    .line 27
    .line 28
    const-string v0, "getComposingLengthBeforeCursor: there was no successful decode call, current code: %s"

    .line 29
    .line 30
    invoke-interface {p0, v0, p1}, Lxhd;->u(Ljava/lang/String;I)V

    .line 31
    .line 32
    .line 33
    const/4 p0, 0x0

    .line 34
    :cond_0
    return p0
.end method

.method public static final B(III)Z
    .locals 1

    .line 1
    const/4 v0, 0x2

    .line 2
    if-ne p2, v0, :cond_0

    .line 3
    .line 4
    invoke-static {p1, v0}, Lgqi;->z(II)I

    .line 5
    .line 6
    .line 7
    move-result p1

    .line 8
    if-nez p1, :cond_0

    .line 9
    .line 10
    invoke-static {p0, v0}, Lgqi;->A(II)I

    .line 11
    .line 12
    .line 13
    move-result p0

    .line 14
    if-nez p0, :cond_0

    .line 15
    .line 16
    const/4 p0, 0x1

    .line 17
    goto :goto_0

    .line 18
    :cond_0
    const/4 p0, 0x0

    .line 19
    :goto_0
    return p0
.end method

.method public static C(Lhgc;)Lhfz;
    .locals 0

    .line 1
    invoke-virtual {p0}, Lhgc;->ordinal()I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    packed-switch p0, :pswitch_data_0

    .line 6
    .line 7
    .line 8
    sget-object p0, Lhfz;->a:Lhfz;

    .line 9
    .line 10
    goto :goto_0

    .line 11
    :pswitch_0
    sget-object p0, Lhfz;->l:Lhfz;

    .line 12
    .line 13
    goto :goto_0

    .line 14
    :pswitch_1
    sget-object p0, Lhfz;->k:Lhfz;

    .line 15
    .line 16
    goto :goto_0

    .line 17
    :pswitch_2
    sget-object p0, Lhfz;->j:Lhfz;

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :pswitch_3
    sget-object p0, Lhfz;->i:Lhfz;

    .line 21
    .line 22
    goto :goto_0

    .line 23
    :pswitch_4
    sget-object p0, Lhfz;->h:Lhfz;

    .line 24
    .line 25
    goto :goto_0

    .line 26
    :pswitch_5
    sget-object p0, Lhfz;->g:Lhfz;

    .line 27
    .line 28
    goto :goto_0

    .line 29
    :pswitch_6
    sget-object p0, Lhfz;->f:Lhfz;

    .line 30
    .line 31
    goto :goto_0

    .line 32
    :pswitch_7
    sget-object p0, Lhfz;->e:Lhfz;

    .line 33
    .line 34
    goto :goto_0

    .line 35
    :pswitch_8
    sget-object p0, Lhfz;->c:Lhfz;

    .line 36
    .line 37
    goto :goto_0

    .line 38
    :pswitch_9
    sget-object p0, Lhfz;->b:Lhfz;

    .line 39
    .line 40
    goto :goto_0

    .line 41
    :pswitch_a
    sget-object p0, Lhfz;->d:Lhfz;

    .line 42
    .line 43
    :goto_0
    return-object p0

    .line 44
    nop

    .line 45
    :pswitch_data_0
    .packed-switch 0x1
        :pswitch_a
        :pswitch_9
        :pswitch_8
        :pswitch_8
        :pswitch_7
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method

.method public static D(Lhgc;)I
    .locals 1

    .line 1
    invoke-virtual {p0}, Lhgc;->ordinal()I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    const/16 v0, 0x8

    .line 6
    .line 7
    if-eq p0, v0, :cond_0

    .line 8
    .line 9
    const/4 p0, 0x2

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    const/4 p0, 0x3

    .line 12
    :goto_0
    return p0
.end method

.method public static E(Lhgc;)I
    .locals 2

    .line 1
    invoke-virtual {p0}, Lhgc;->ordinal()I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    const/4 v0, 0x2

    .line 6
    if-lez p0, :cond_0

    .line 7
    .line 8
    const/4 v1, 0x6

    .line 9
    if-gt p0, v1, :cond_0

    .line 10
    .line 11
    add-int/2addr v0, p0

    .line 12
    :cond_0
    return v0
.end method

.method public static F(J)J
    .locals 0

    .line 1
    invoke-static {p0, p1}, Lgqi;->ak(J)Ljava/util/Calendar;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-virtual {p0}, Ljava/util/Calendar;->getTimeInMillis()J

    .line 6
    .line 7
    .line 8
    move-result-wide p0

    .line 9
    return-wide p0
.end method

.method public static G(JI)J
    .locals 0

    .line 1
    invoke-static {p0, p1}, Lgqi;->ak(J)Ljava/util/Calendar;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    const/4 p1, 0x2

    .line 6
    invoke-virtual {p0, p1, p2}, Ljava/util/Calendar;->add(II)V

    .line 7
    .line 8
    .line 9
    invoke-virtual {p0}, Ljava/util/Calendar;->getTimeInMillis()J

    .line 10
    .line 11
    .line 12
    move-result-wide p0

    .line 13
    return-wide p0
.end method

.method public static H(Landroid/content/Context;Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;Lpnq;Lgzi;)V
    .locals 8

    .line 1
    iget v0, p3, Lgzi;->a:I

    .line 2
    .line 3
    invoke-virtual {p1, v0}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->findViewById(I)Landroid/view/View;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    const/4 v1, 0x0

    .line 8
    if-eqz v0, :cond_0

    .line 9
    .line 10
    invoke-virtual {v0, v1}, Landroid/view/View;->setVisibility(I)V

    .line 11
    .line 12
    .line 13
    :cond_0
    iget v0, p3, Lgzi;->b:I

    .line 14
    .line 15
    invoke-virtual {p1, v0}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->findViewById(I)Landroid/view/View;

    .line 16
    .line 17
    .line 18
    move-result-object v2

    .line 19
    if-eqz v2, :cond_5

    .line 20
    .line 21
    invoke-virtual {v2, v1}, Landroid/view/View;->setVisibility(I)V

    .line 22
    .line 23
    .line 24
    iget-object v3, p3, Lgzi;->f:Lwrk;

    .line 25
    .line 26
    invoke-virtual {v3}, Lwrk;->f()Z

    .line 27
    .line 28
    .line 29
    move-result v4

    .line 30
    if-eqz v4, :cond_1

    .line 31
    .line 32
    invoke-virtual {v3}, Lwrk;->b()Ljava/lang/Object;

    .line 33
    .line 34
    .line 35
    move-result-object v3

    .line 36
    invoke-virtual {v2, v3}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 37
    .line 38
    .line 39
    goto :goto_0

    .line 40
    :cond_1
    new-instance v3, Lgzg;

    .line 41
    .line 42
    invoke-direct {v3, p2, v1}, Lgzg;-><init>(Ljava/lang/Object;I)V

    .line 43
    .line 44
    .line 45
    invoke-virtual {v2, v3}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 46
    .line 47
    .line 48
    :goto_0
    iget v3, p3, Lgzi;->e:I

    .line 49
    .line 50
    iget-object v4, p3, Lgzi;->g:Lwrk;

    .line 51
    .line 52
    invoke-virtual {v4}, Lwrk;->e()Ljava/lang/Object;

    .line 53
    .line 54
    .line 55
    move-result-object v4

    .line 56
    check-cast v4, Ljava/lang/CharSequence;

    .line 57
    .line 58
    invoke-virtual {p1, v0}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->findViewById(I)Landroid/view/View;

    .line 59
    .line 60
    .line 61
    move-result-object v0

    .line 62
    const/4 v5, 0x1

    .line 63
    const v6, 0x7f1403a5

    .line 64
    .line 65
    .line 66
    if-eqz v0, :cond_3

    .line 67
    .line 68
    if-eqz v4, :cond_2

    .line 69
    .line 70
    invoke-virtual {v0, v4}, Landroid/view/View;->setContentDescription(Ljava/lang/CharSequence;)V

    .line 71
    .line 72
    .line 73
    goto :goto_1

    .line 74
    :cond_2
    invoke-interface {p2}, Lpnq;->dB()Lmrd;

    .line 75
    .line 76
    .line 77
    move-result-object p2

    .line 78
    invoke-virtual {p0, v3}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 79
    .line 80
    .line 81
    move-result-object v4

    .line 82
    new-array v7, v5, [Ljava/lang/Object;

    .line 83
    .line 84
    aput-object v4, v7, v1

    .line 85
    .line 86
    invoke-virtual {p0, v6, v7}, Landroid/content/Context;->getString(I[Ljava/lang/Object;)Ljava/lang/String;

    .line 87
    .line 88
    .line 89
    move-result-object v4

    .line 90
    invoke-interface {p2, v4}, Lmrd;->b(Ljava/lang/CharSequence;)Ljava/lang/CharSequence;

    .line 91
    .line 92
    .line 93
    move-result-object p2

    .line 94
    invoke-virtual {v0, p2}, Landroid/view/View;->setContentDescription(Ljava/lang/CharSequence;)V

    .line 95
    .line 96
    .line 97
    :cond_3
    :goto_1
    iget-boolean p2, p1, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->M:Z

    .line 98
    .line 99
    if-eqz p2, :cond_4

    .line 100
    .line 101
    invoke-virtual {p0, v3}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 102
    .line 103
    .line 104
    move-result-object p2

    .line 105
    new-array v0, v5, [Ljava/lang/Object;

    .line 106
    .line 107
    aput-object p2, v0, v1

    .line 108
    .line 109
    invoke-virtual {p0, v6, v0}, Landroid/content/Context;->getString(I[Ljava/lang/Object;)Ljava/lang/String;

    .line 110
    .line 111
    .line 112
    move-result-object p0

    .line 113
    goto :goto_2

    .line 114
    :cond_4
    const/4 p0, 0x0

    .line 115
    :goto_2
    invoke-static {v2, p0}, Lck$$ExternalSyntheticApiModelOutline1;->m(Landroid/view/View;Ljava/lang/CharSequence;)V

    .line 116
    .line 117
    .line 118
    :cond_5
    iget p0, p3, Lgzi;->c:I

    .line 119
    .line 120
    invoke-virtual {p1, p0}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->findViewById(I)Landroid/view/View;

    .line 121
    .line 122
    .line 123
    move-result-object p0

    .line 124
    check-cast p0, Landroid/widget/TextView;

    .line 125
    .line 126
    if-eqz p0, :cond_6

    .line 127
    .line 128
    iget p1, p3, Lgzi;->d:I

    .line 129
    .line 130
    invoke-virtual {p0}, Landroid/widget/TextView;->getContext()Landroid/content/Context;

    .line 131
    .line 132
    .line 133
    move-result-object p2

    .line 134
    invoke-virtual {p2, p1}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 135
    .line 136
    .line 137
    move-result-object p1

    .line 138
    invoke-virtual {p0, p1}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 139
    .line 140
    .line 141
    :cond_6
    return-void
.end method

.method public static I(Landroid/content/Context;Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;IILpnq;)V
    .locals 1

    .line 1
    new-instance v0, Lgzh;

    .line 2
    .line 3
    invoke-direct {v0}, Lgzh;-><init>()V

    .line 4
    .line 5
    .line 6
    invoke-virtual {v0}, Lgzh;->e()V

    .line 7
    .line 8
    .line 9
    invoke-virtual {v0}, Lgzh;->b()V

    .line 10
    .line 11
    .line 12
    invoke-virtual {v0}, Lgzh;->f()V

    .line 13
    .line 14
    .line 15
    invoke-virtual {v0, p2}, Lgzh;->d(I)V

    .line 16
    .line 17
    .line 18
    invoke-virtual {v0, p3}, Lgzh;->c(I)V

    .line 19
    .line 20
    .line 21
    invoke-virtual {v0}, Lgzh;->a()Lgzi;

    .line 22
    .line 23
    .line 24
    move-result-object p2

    .line 25
    invoke-static {p0, p1, p4, p2}, Lgqi;->H(Landroid/content/Context;Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;Lpnq;Lgzi;)V

    .line 26
    .line 27
    .line 28
    return-void
.end method

.method public static synthetic J(I)Ljava/lang/String;
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eq p0, v0, :cond_1

    .line 3
    .line 4
    const/4 v0, 0x2

    .line 5
    if-eq p0, v0, :cond_0

    .line 6
    .line 7
    const-string p0, "CANCELLATION"

    .line 8
    .line 9
    goto :goto_0

    .line 10
    :cond_0
    const-string p0, "FAILURE"

    .line 11
    .line 12
    goto :goto_0

    .line 13
    :cond_1
    const-string p0, "SUCCESS"

    .line 14
    .line 15
    :goto_0
    return-object p0
.end method

.method public static K(Ljava/lang/Object;)Lgxy;
    .locals 1

    .line 1
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    new-instance v0, Lgxv;

    .line 5
    .line 6
    invoke-direct {v0, p0}, Lgxv;-><init>(Ljava/lang/Object;)V

    .line 7
    .line 8
    .line 9
    return-object v0
.end method

.method public static L(Lpnp;Lgxl;)V
    .locals 1

    .line 1
    instance-of v0, p0, Lcom/google/android/apps/inputmethod/libs/expression/keyboard/ExpressionKeyboard;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/expression/keyboard/ExpressionKeyboard;

    .line 6
    .line 7
    invoke-virtual {p0, p1}, Lcom/google/android/apps/inputmethod/libs/expression/keyboard/BaseExpressionKeyboard;->z(Lgxl;)V

    .line 8
    .line 9
    .line 10
    :cond_0
    return-void
.end method

.method public static M()Lxaf;
    .locals 2

    .line 1
    sget-object v0, Lgxp;->a:Lgxp;

    .line 2
    .line 3
    sget-object v1, Lgxp;->b:Lgxp;

    .line 4
    .line 5
    invoke-static {v0, v1}, Lxaf;->q(Ljava/lang/Object;Ljava/lang/Object;)Lxaf;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    return-object v0
.end method

.method public static N(II)Lrqd;
    .locals 1

    .line 1
    invoke-static {}, Lgrn;->a()Lrqd;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-static {p0, p1}, Lgqi;->q(II)Lgrj;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    iput-object p0, v0, Lrqd;->f:Ljava/lang/Object;

    .line 10
    .line 11
    return-object v0
.end method

.method public static O(Ljava/lang/String;I)Lrqd;
    .locals 3

    .line 1
    invoke-static {}, Lgrn;->a()Lrqd;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-static {p1}, Lgqi;->r(I)Lgrj;

    .line 6
    .line 7
    .line 8
    move-result-object p1

    .line 9
    iput-object p1, v0, Lrqd;->f:Ljava/lang/Object;

    .line 10
    .line 11
    invoke-static {}, Lgrj;->a()Laalq;

    .line 12
    .line 13
    .line 14
    move-result-object p1

    .line 15
    sget-object v1, Lgrd;->b:Lgrd;

    .line 16
    .line 17
    iput-object v1, p1, Laalq;->c:Ljava/lang/Object;

    .line 18
    .line 19
    invoke-static {}, Lgrh;->a()Lzye;

    .line 20
    .line 21
    .line 22
    move-result-object v1

    .line 23
    invoke-virtual {v1, p0}, Lzye;->m(Ljava/lang/String;)V

    .line 24
    .line 25
    .line 26
    invoke-virtual {v1, p0}, Lzye;->j(Ljava/lang/String;)V

    .line 27
    .line 28
    .line 29
    invoke-virtual {v1}, Lzye;->i()Lgrh;

    .line 30
    .line 31
    .line 32
    move-result-object p0

    .line 33
    iput-object p0, p1, Laalq;->a:Ljava/lang/Object;

    .line 34
    .line 35
    new-instance p0, Lgrc;

    .line 36
    .line 37
    const/16 v1, -0x2713

    .line 38
    .line 39
    const-string v2, ""

    .line 40
    .line 41
    invoke-direct {p0, v1, v2}, Lgrc;-><init>(ILjava/lang/String;)V

    .line 42
    .line 43
    .line 44
    iput-object p0, p1, Laalq;->b:Ljava/lang/Object;

    .line 45
    .line 46
    invoke-virtual {p1}, Laalq;->v()Lgrj;

    .line 47
    .line 48
    .line 49
    move-result-object p0

    .line 50
    invoke-virtual {v0, p0}, Lrqd;->h(Lgrj;)V

    .line 51
    .line 52
    .line 53
    invoke-static {}, Lgrj;->a()Laalq;

    .line 54
    .line 55
    .line 56
    move-result-object p0

    .line 57
    sget-object p1, Lgrd;->c:Lgrd;

    .line 58
    .line 59
    iput-object p1, p0, Laalq;->c:Ljava/lang/Object;

    .line 60
    .line 61
    new-instance p1, Lgrc;

    .line 62
    .line 63
    const/16 v1, -0x2712

    .line 64
    .line 65
    invoke-direct {p1, v1, v2}, Lgrc;-><init>(ILjava/lang/String;)V

    .line 66
    .line 67
    .line 68
    iput-object p1, p0, Laalq;->b:Ljava/lang/Object;

    .line 69
    .line 70
    invoke-static {}, Lgrf;->a()Lnvm;

    .line 71
    .line 72
    .line 73
    move-result-object p1

    .line 74
    const v1, 0x7f08042b

    .line 75
    .line 76
    .line 77
    invoke-virtual {p1, v1}, Lnvm;->j(I)V

    .line 78
    .line 79
    .line 80
    sget-object v1, Lgre;->a:Lgre;

    .line 81
    .line 82
    iput-object v1, p1, Lnvm;->a:Ljava/lang/Object;

    .line 83
    .line 84
    const v1, 0x7f140179

    .line 85
    .line 86
    .line 87
    invoke-virtual {p1, v1}, Lnvm;->i(I)V

    .line 88
    .line 89
    .line 90
    sget-object v1, Lgrg;->b:Lgrg;

    .line 91
    .line 92
    iput-object v1, p1, Lnvm;->b:Ljava/lang/Object;

    .line 93
    .line 94
    invoke-virtual {p1}, Lnvm;->g()Lgrf;

    .line 95
    .line 96
    .line 97
    move-result-object p1

    .line 98
    iput-object p1, p0, Laalq;->d:Ljava/lang/Object;

    .line 99
    .line 100
    invoke-virtual {p0}, Laalq;->v()Lgrj;

    .line 101
    .line 102
    .line 103
    move-result-object p0

    .line 104
    iget-object p1, v0, Lrqd;->e:Ljava/lang/Object;

    .line 105
    .line 106
    if-nez p1, :cond_1

    .line 107
    .line 108
    iget-object p1, v0, Lrqd;->c:Ljava/lang/Object;

    .line 109
    .line 110
    const/4 v1, 0x4

    .line 111
    if-nez p1, :cond_0

    .line 112
    .line 113
    new-instance p1, Lwys;

    .line 114
    .line 115
    invoke-direct {p1, v1}, Lwym;-><init>(I)V

    .line 116
    .line 117
    .line 118
    iput-object p1, v0, Lrqd;->e:Ljava/lang/Object;

    .line 119
    .line 120
    goto :goto_0

    .line 121
    :cond_0
    new-instance p1, Lwys;

    .line 122
    .line 123
    invoke-direct {p1, v1}, Lwym;-><init>(I)V

    .line 124
    .line 125
    .line 126
    iput-object p1, v0, Lrqd;->e:Ljava/lang/Object;

    .line 127
    .line 128
    iget-object p1, v0, Lrqd;->e:Ljava/lang/Object;

    .line 129
    .line 130
    iget-object v1, v0, Lrqd;->c:Ljava/lang/Object;

    .line 131
    .line 132
    check-cast p1, Lwys;

    .line 133
    .line 134
    invoke-virtual {p1, v1}, Lwys;->j(Ljava/lang/Iterable;)V

    .line 135
    .line 136
    .line 137
    const/4 p1, 0x0

    .line 138
    iput-object p1, v0, Lrqd;->c:Ljava/lang/Object;

    .line 139
    .line 140
    :cond_1
    :goto_0
    iget-object p1, v0, Lrqd;->e:Ljava/lang/Object;

    .line 141
    .line 142
    check-cast p1, Lwys;

    .line 143
    .line 144
    invoke-virtual {p1, p0}, Lwys;->h(Ljava/lang/Object;)V

    .line 145
    .line 146
    .line 147
    return-object v0
.end method

.method public static P(Lzeg;ZZ)I
    .locals 3

    .line 1
    iget p0, p0, Lzeg;->d:I

    .line 2
    .line 3
    invoke-static {p0}, Lzdq;->b(I)Lzdq;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    if-nez p0, :cond_0

    .line 8
    .line 9
    sget-object p0, Lzdq;->a:Lzdq;

    .line 10
    .line 11
    :cond_0
    invoke-virtual {p0}, Lzdq;->ordinal()I

    .line 12
    .line 13
    .line 14
    move-result p0

    .line 15
    const/4 v0, 0x3

    .line 16
    const/16 v1, 0x16

    .line 17
    .line 18
    if-eq p0, v0, :cond_7

    .line 19
    .line 20
    const/16 v0, 0xf

    .line 21
    .line 22
    const/16 v2, 0x15

    .line 23
    .line 24
    if-eq p0, v0, :cond_4

    .line 25
    .line 26
    const/16 p1, 0x19

    .line 27
    .line 28
    const/16 p2, 0x17

    .line 29
    .line 30
    if-eq p0, p1, :cond_3

    .line 31
    .line 32
    const/16 p1, 0x1b

    .line 33
    .line 34
    if-eq p0, p1, :cond_5

    .line 35
    .line 36
    const/16 p1, 0x1d

    .line 37
    .line 38
    if-eq p0, p1, :cond_5

    .line 39
    .line 40
    if-eq p0, v1, :cond_5

    .line 41
    .line 42
    if-eq p0, p2, :cond_8

    .line 43
    .line 44
    const/16 p1, 0x20

    .line 45
    .line 46
    if-eq p0, p1, :cond_2

    .line 47
    .line 48
    const/16 p1, 0x21

    .line 49
    .line 50
    if-eq p0, p1, :cond_1

    .line 51
    .line 52
    packed-switch p0, :pswitch_data_0

    .line 53
    .line 54
    .line 55
    const/4 v1, 0x0

    .line 56
    goto :goto_0

    .line 57
    :pswitch_0
    const/16 v1, 0x13

    .line 58
    .line 59
    goto :goto_0

    .line 60
    :pswitch_1
    const/16 v1, 0xb

    .line 61
    .line 62
    goto :goto_0

    .line 63
    :cond_1
    const/16 v1, 0x1a

    .line 64
    .line 65
    goto :goto_0

    .line 66
    :cond_2
    const/16 v1, 0x18

    .line 67
    .line 68
    goto :goto_0

    .line 69
    :cond_3
    move v1, p2

    .line 70
    goto :goto_0

    .line 71
    :cond_4
    if-eqz p1, :cond_6

    .line 72
    .line 73
    :cond_5
    move v1, v2

    .line 74
    goto :goto_0

    .line 75
    :cond_6
    if-nez p2, :cond_8

    .line 76
    .line 77
    :pswitch_2
    const/16 v1, 0x9

    .line 78
    .line 79
    goto :goto_0

    .line 80
    :cond_7
    if-nez p2, :cond_8

    .line 81
    .line 82
    const/16 v1, 0xa

    .line 83
    .line 84
    :cond_8
    :goto_0
    return v1

    .line 85
    :pswitch_data_0
    .packed-switch 0x11
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method

.method public static Q(Lgkn;Lgjl;)Z
    .locals 3

    .line 1
    invoke-interface {p1}, Lgjl;->k()Z

    .line 2
    .line 3
    .line 4
    move-result p1

    .line 5
    const/4 v0, 0x1

    .line 6
    const/4 v1, 0x0

    .line 7
    const/4 v2, 0x2

    .line 8
    if-nez p1, :cond_0

    .line 9
    .line 10
    iget-boolean p1, p0, Lgkn;->c:Z

    .line 11
    .line 12
    if-nez p1, :cond_0

    .line 13
    .line 14
    invoke-virtual {p0}, Lgkn;->n()I

    .line 15
    .line 16
    .line 17
    move-result p0

    .line 18
    if-lt p0, v2, :cond_1

    .line 19
    .line 20
    goto :goto_0

    .line 21
    :cond_0
    invoke-virtual {p0}, Lgkn;->n()I

    .line 22
    .line 23
    .line 24
    move-result p0

    .line 25
    if-eq p0, v2, :cond_2

    .line 26
    .line 27
    :cond_1
    move v0, v1

    .line 28
    :cond_2
    :goto_0
    return v0
.end method

.method public static R(Lwyx;)Lgjp;
    .locals 1

    .line 1
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    new-instance v0, Lgiv;

    .line 5
    .line 6
    invoke-direct {v0, p0}, Lgiv;-><init>(Lwyx;)V

    .line 7
    .line 8
    .line 9
    return-object v0
.end method

.method public static synthetic S(Landroid/content/Context;Lozj;Lgkn;IIZ)Lozm;
    .locals 1

    .line 1
    invoke-virtual {p1}, Lozj;->c()V

    .line 2
    .line 3
    .line 4
    sget-object v0, Lozl;->k:Lozl;

    .line 5
    .line 6
    iput-object v0, p1, Lozj;->e:Lozl;

    .line 7
    .line 8
    const/4 v0, 0x5

    .line 9
    iput v0, p1, Lozj;->w:I

    .line 10
    .line 11
    iget-object v0, p2, Lgkn;->b:Lzeg;

    .line 12
    .line 13
    iget-object v0, v0, Lzeg;->e:Ljava/lang/String;

    .line 14
    .line 15
    iput-object v0, p1, Lozj;->a:Ljava/lang/CharSequence;

    .line 16
    .line 17
    iput-object p2, p1, Lozj;->m:Ljava/lang/Object;

    .line 18
    .line 19
    iput-boolean p5, p1, Lozj;->f:Z

    .line 20
    .line 21
    iput p3, p1, Lozj;->k:I

    .line 22
    .line 23
    iput p4, p1, Lozj;->l:I

    .line 24
    .line 25
    invoke-static {p0, v0}, Lnrp;->k(Landroid/content/Context;Ljava/lang/String;)Ljava/lang/String;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    iput-object p0, p1, Lozj;->c:Ljava/lang/String;

    .line 30
    .line 31
    invoke-virtual {p1}, Lozj;->a()Lozm;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    return-object p0
.end method

.method public static synthetic T(Lzeg;)Ljava/lang/String;
    .locals 1

    .line 1
    iget v0, p0, Lzeg;->c:I

    .line 2
    .line 3
    and-int/lit16 v0, v0, 0x4000

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    iget-object p0, p0, Lzeg;->r:Ljava/lang/String;

    .line 8
    .line 9
    goto :goto_0

    .line 10
    :cond_0
    iget-object p0, p0, Lzeg;->e:Ljava/lang/String;

    .line 11
    .line 12
    :goto_0
    return-object p0
.end method

.method public static final U(Lwjn;Lgfr;)Lwjn;
    .locals 9

    .line 1
    iget-object v0, p0, Lwjn;->a:Lwjw;

    .line 2
    .line 3
    sget-object v1, Lwjw;->a:[F

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    const/16 v3, 0xfef

    .line 7
    .line 8
    invoke-static {v0, v1, v2, v3}, Lwjw;->a(Lwjw;[FFI)Lwjw;

    .line 9
    .line 10
    .line 11
    move-result-object v1

    .line 12
    iget-object v0, p0, Lwjn;->b:Lwjy;

    .line 13
    .line 14
    if-eqz v0, :cond_0

    .line 15
    .line 16
    iget p1, p1, Lgfr;->b:F

    .line 17
    .line 18
    invoke-static {v0, p1}, Lwjy;->a(Lwjy;F)Lwjy;

    .line 19
    .line 20
    .line 21
    move-result-object p1

    .line 22
    goto :goto_0

    .line 23
    :cond_0
    const/4 p1, 0x0

    .line 24
    :goto_0
    move-object v2, p1

    .line 25
    const/4 v7, 0x0

    .line 26
    const/16 v8, 0xffc

    .line 27
    .line 28
    const/4 v3, 0x0

    .line 29
    const/4 v4, 0x0

    .line 30
    const/4 v5, 0x0

    .line 31
    const/4 v6, 0x0

    .line 32
    move-object v0, p0

    .line 33
    invoke-static/range {v0 .. v8}, Lwjn;->b(Lwjn;Lwjw;Lwjy;Lwkd;Lwjj;Lwkb;Lwjp;Lwjl;I)Lwjn;

    .line 34
    .line 35
    .line 36
    move-result-object p0

    .line 37
    return-object p0
.end method

.method public static V(Ljava/util/List;Ljava/lang/String;IZI)V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-static {v0, p1, p2, p4}, Lgqi;->al(ZLjava/lang/String;II)Lzhp;

    .line 3
    .line 4
    .line 5
    move-result-object v0

    .line 6
    invoke-interface {p0, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 7
    .line 8
    .line 9
    if-eqz p3, :cond_0

    .line 10
    .line 11
    const/4 p3, 0x1

    .line 12
    invoke-static {p3, p1, p2, p4}, Lgqi;->al(ZLjava/lang/String;II)Lzhp;

    .line 13
    .line 14
    .line 15
    move-result-object p1

    .line 16
    invoke-interface {p0, p1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 17
    .line 18
    .line 19
    :cond_0
    return-void
.end method

.method public static W(Ljava/lang/String;)Z
    .locals 1

    .line 1
    const-string v0, "EmailDataUtils.isValidEmailAddress"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    invoke-static {p0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 7
    .line 8
    .line 9
    move-result v0

    .line 10
    if-nez v0, :cond_0

    .line 11
    .line 12
    sget-object v0, Landroid/util/Patterns;->EMAIL_ADDRESS:Ljava/util/regex/Pattern;

    .line 13
    .line 14
    invoke-virtual {v0, p0}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    invoke-virtual {p0}, Ljava/util/regex/Matcher;->matches()Z

    .line 19
    .line 20
    .line 21
    move-result p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 22
    if-eqz p0, :cond_0

    .line 23
    .line 24
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 25
    .line 26
    .line 27
    const/4 p0, 0x1

    .line 28
    goto :goto_0

    .line 29
    :cond_0
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 30
    .line 31
    .line 32
    const/4 p0, 0x0

    .line 33
    :goto_0
    return p0

    .line 34
    :catchall_0
    move-exception p0

    .line 35
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 36
    .line 37
    .line 38
    throw p0
.end method

.method public static X(Ljava/lang/String;)Z
    .locals 8

    .line 1
    const/4 v0, 0x0

    .line 2
    move v1, v0

    .line 3
    move v2, v1

    .line 4
    move v3, v2

    .line 5
    move v4, v3

    .line 6
    :goto_0
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    .line 7
    .line 8
    .line 9
    move-result v5

    .line 10
    const/4 v6, 0x1

    .line 11
    if-ge v1, v5, :cond_3

    .line 12
    .line 13
    invoke-virtual {p0, v1}, Ljava/lang/String;->codePointAt(I)I

    .line 14
    .line 15
    .line 16
    move-result v5

    .line 17
    invoke-static {v5}, Ljava/lang/Character;->charCount(I)I

    .line 18
    .line 19
    .line 20
    move-result v7

    .line 21
    add-int/2addr v1, v7

    .line 22
    invoke-static {v5}, Ljava/lang/Character;->isWhitespace(I)Z

    .line 23
    .line 24
    .line 25
    move-result v7

    .line 26
    if-eqz v7, :cond_0

    .line 27
    .line 28
    if-nez v4, :cond_2

    .line 29
    .line 30
    add-int/lit8 v2, v2, 0x1

    .line 31
    .line 32
    move v4, v6

    .line 33
    goto :goto_1

    .line 34
    :cond_0
    invoke-static {v5}, Lgqi;->ar(I)Z

    .line 35
    .line 36
    .line 37
    move-result v4

    .line 38
    if-nez v4, :cond_1

    .line 39
    .line 40
    add-int/lit8 v2, v2, 0x1

    .line 41
    .line 42
    invoke-static {v5}, Lgqi;->aq(I)Z

    .line 43
    .line 44
    .line 45
    move-result v4

    .line 46
    if-eqz v4, :cond_1

    .line 47
    .line 48
    add-int/lit8 v3, v3, 0x1

    .line 49
    .line 50
    :cond_1
    move v4, v0

    .line 51
    :cond_2
    :goto_1
    goto :goto_0

    .line 52
    :cond_3
    const/4 p0, 0x5

    .line 53
    if-lt v2, p0, :cond_4

    .line 54
    .line 55
    const/4 p0, 0x2

    .line 56
    if-lt v3, p0, :cond_4

    .line 57
    .line 58
    move v0, v6

    .line 59
    :cond_4
    return v0
.end method

.method public static Y(I)Z
    .locals 1

    .line 1
    invoke-static {p0}, Lgqi;->aq(I)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    invoke-static {p0}, Lgqi;->ar(I)Z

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

.method public static Z(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Z
    .locals 8

    .line 1
    const/4 v0, 0x0

    .line 2
    move v1, v0

    .line 3
    move v2, v1

    .line 4
    move v3, v2

    .line 5
    :goto_0
    invoke-virtual {p1}, Ljava/lang/String;->length()I

    .line 6
    .line 7
    .line 8
    move-result v4

    .line 9
    const/4 v5, 0x1

    .line 10
    if-ge v1, v4, :cond_d

    .line 11
    .line 12
    invoke-virtual {p1, v1}, Ljava/lang/String;->codePointAt(I)I

    .line 13
    .line 14
    .line 15
    move-result v4

    .line 16
    invoke-static {v4}, Ljava/lang/Character;->isWhitespace(I)Z

    .line 17
    .line 18
    .line 19
    move-result v6

    .line 20
    if-eqz v6, :cond_2

    .line 21
    .line 22
    :goto_1
    invoke-virtual {p1}, Ljava/lang/String;->length()I

    .line 23
    .line 24
    .line 25
    move-result v4

    .line 26
    if-ge v1, v4, :cond_0

    .line 27
    .line 28
    invoke-virtual {p1, v1}, Ljava/lang/String;->codePointAt(I)I

    .line 29
    .line 30
    .line 31
    move-result v4

    .line 32
    invoke-static {v4}, Ljava/lang/Character;->isWhitespace(I)Z

    .line 33
    .line 34
    .line 35
    move-result v6

    .line 36
    if-eqz v6, :cond_0

    .line 37
    .line 38
    invoke-static {v4}, Ljava/lang/Character;->charCount(I)I

    .line 39
    .line 40
    .line 41
    move-result v4

    .line 42
    add-int/2addr v1, v4

    .line 43
    goto :goto_1

    .line 44
    :cond_0
    if-nez v3, :cond_c

    .line 45
    .line 46
    invoke-static {p0, v2}, Lgqi;->ao(Ljava/lang/String;I)I

    .line 47
    .line 48
    .line 49
    move-result v2

    .line 50
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    .line 51
    .line 52
    .line 53
    move-result v3

    .line 54
    if-ge v2, v3, :cond_f

    .line 55
    .line 56
    invoke-virtual {p0, v2}, Ljava/lang/String;->codePointAt(I)I

    .line 57
    .line 58
    .line 59
    move-result v3

    .line 60
    invoke-static {v3}, Lgqi;->aq(I)Z

    .line 61
    .line 62
    .line 63
    move-result v4

    .line 64
    if-nez v4, :cond_f

    .line 65
    .line 66
    invoke-virtual {p1}, Ljava/lang/String;->length()I

    .line 67
    .line 68
    .line 69
    move-result v4

    .line 70
    if-ge v1, v4, :cond_1

    .line 71
    .line 72
    invoke-virtual {p1, v1}, Ljava/lang/String;->codePointAt(I)I

    .line 73
    .line 74
    .line 75
    move-result v4

    .line 76
    invoke-static {v4}, Lgqi;->Y(I)Z

    .line 77
    .line 78
    .line 79
    move-result v4

    .line 80
    if-nez v4, :cond_1

    .line 81
    .line 82
    invoke-static {v3}, Ljava/lang/Character;->isWhitespace(I)Z

    .line 83
    .line 84
    .line 85
    move-result v4

    .line 86
    if-eqz v4, :cond_b

    .line 87
    .line 88
    :cond_1
    invoke-static {v3}, Ljava/lang/Character;->charCount(I)I

    .line 89
    .line 90
    .line 91
    move-result v3

    .line 92
    goto :goto_3

    .line 93
    :cond_2
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    .line 94
    .line 95
    .line 96
    move-result v6

    .line 97
    if-ge v2, v6, :cond_f

    .line 98
    .line 99
    invoke-virtual {p0, v2}, Ljava/lang/String;->codePointAt(I)I

    .line 100
    .line 101
    .line 102
    move-result v6

    .line 103
    invoke-static {v6}, Lgqi;->ar(I)Z

    .line 104
    .line 105
    .line 106
    move-result v7

    .line 107
    if-eqz v7, :cond_4

    .line 108
    .line 109
    invoke-static {v4}, Lgqi;->ar(I)Z

    .line 110
    .line 111
    .line 112
    move-result v5

    .line 113
    if-nez v5, :cond_3

    .line 114
    .line 115
    invoke-static {v6}, Ljava/lang/Character;->charCount(I)I

    .line 116
    .line 117
    .line 118
    move-result v4

    .line 119
    goto :goto_2

    .line 120
    :cond_3
    if-ne v6, v4, :cond_f

    .line 121
    .line 122
    invoke-static {v6}, Ljava/lang/Character;->charCount(I)I

    .line 123
    .line 124
    .line 125
    move-result v5

    .line 126
    add-int/2addr v2, v5

    .line 127
    invoke-static {v4}, Ljava/lang/Character;->charCount(I)I

    .line 128
    .line 129
    .line 130
    move-result v4

    .line 131
    add-int/2addr v1, v4

    .line 132
    goto/16 :goto_5

    .line 133
    .line 134
    :cond_4
    invoke-static {v6}, Ljava/lang/Character;->isWhitespace(I)Z

    .line 135
    .line 136
    .line 137
    move-result v7

    .line 138
    if-eqz v7, :cond_6

    .line 139
    .line 140
    if-nez v3, :cond_5

    .line 141
    .line 142
    invoke-static {v4}, Lgqi;->Y(I)Z

    .line 143
    .line 144
    .line 145
    move-result v4

    .line 146
    if-nez v4, :cond_f

    .line 147
    .line 148
    :cond_5
    invoke-static {v6}, Ljava/lang/Character;->charCount(I)I

    .line 149
    .line 150
    .line 151
    move-result v4

    .line 152
    :goto_2
    add-int/2addr v2, v4

    .line 153
    goto :goto_5

    .line 154
    :cond_6
    invoke-static {v6}, Lgqi;->Y(I)Z

    .line 155
    .line 156
    .line 157
    move-result v3

    .line 158
    if-nez v3, :cond_8

    .line 159
    .line 160
    invoke-static {v4}, Lgqi;->Y(I)Z

    .line 161
    .line 162
    .line 163
    move-result v3

    .line 164
    if-nez v3, :cond_7

    .line 165
    .line 166
    invoke-static {v6}, Lgqi;->an(I)I

    .line 167
    .line 168
    .line 169
    move-result v3

    .line 170
    invoke-static {v4}, Lgqi;->an(I)I

    .line 171
    .line 172
    .line 173
    move-result v7

    .line 174
    if-ne v3, v7, :cond_7

    .line 175
    .line 176
    invoke-static {v6}, Ljava/lang/Character;->charCount(I)I

    .line 177
    .line 178
    .line 179
    move-result v3

    .line 180
    add-int/2addr v2, v3

    .line 181
    invoke-static {v4}, Ljava/lang/Character;->charCount(I)I

    .line 182
    .line 183
    .line 184
    move-result v3

    .line 185
    add-int/2addr v1, v3

    .line 186
    goto :goto_4

    .line 187
    :cond_7
    invoke-static {v6}, Ljava/lang/Character;->charCount(I)I

    .line 188
    .line 189
    .line 190
    move-result v3

    .line 191
    :goto_3
    add-int/2addr v2, v3

    .line 192
    :goto_4
    move v3, v5

    .line 193
    goto :goto_5

    .line 194
    :cond_8
    invoke-static {v4}, Lgqi;->aq(I)Z

    .line 195
    .line 196
    .line 197
    move-result v3

    .line 198
    if-eqz v3, :cond_f

    .line 199
    .line 200
    invoke-static {v6, v4}, Lgqi;->ap(II)Z

    .line 201
    .line 202
    .line 203
    move-result v3

    .line 204
    if-nez v3, :cond_a

    .line 205
    .line 206
    invoke-static {v6}, Lgqi;->am(I)I

    .line 207
    .line 208
    .line 209
    move-result v3

    .line 210
    invoke-static {v4}, Lgqi;->am(I)I

    .line 211
    .line 212
    .line 213
    move-result v5

    .line 214
    if-ne v3, v6, :cond_9

    .line 215
    .line 216
    if-eq v5, v4, :cond_f

    .line 217
    .line 218
    :cond_9
    invoke-static {v3, v5}, Lgqi;->ap(II)Z

    .line 219
    .line 220
    .line 221
    move-result v3

    .line 222
    if-eqz v3, :cond_f

    .line 223
    .line 224
    :cond_a
    invoke-static {v6}, Ljava/lang/Character;->charCount(I)I

    .line 225
    .line 226
    .line 227
    move-result v3

    .line 228
    add-int/2addr v2, v3

    .line 229
    invoke-static {v4}, Ljava/lang/Character;->charCount(I)I

    .line 230
    .line 231
    .line 232
    move-result v3

    .line 233
    add-int/2addr v1, v3

    .line 234
    invoke-static {p0, v2}, Lgqi;->ao(Ljava/lang/String;I)I

    .line 235
    .line 236
    .line 237
    move-result v2

    .line 238
    invoke-static {p1, v1}, Lgqi;->ao(Ljava/lang/String;I)I

    .line 239
    .line 240
    .line 241
    move-result v1

    .line 242
    :cond_b
    move v3, v0

    .line 243
    :cond_c
    :goto_5
    goto/16 :goto_0

    .line 244
    .line 245
    :cond_d
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    .line 246
    .line 247
    .line 248
    move-result p1

    .line 249
    if-lt v2, p1, :cond_e

    .line 250
    .line 251
    invoke-virtual {p0, p2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 252
    .line 253
    .line 254
    move-result p1

    .line 255
    if-nez p1, :cond_f

    .line 256
    .line 257
    sget-object p1, Ljava/text/Normalizer$Form;->NFC:Ljava/text/Normalizer$Form;

    .line 258
    .line 259
    invoke-static {p0, p1}, Ljava/text/Normalizer;->normalize(Ljava/lang/CharSequence;Ljava/text/Normalizer$Form;)Ljava/lang/String;

    .line 260
    .line 261
    .line 262
    move-result-object p0

    .line 263
    sget-object p1, Ljava/text/Normalizer$Form;->NFC:Ljava/text/Normalizer$Form;

    .line 264
    .line 265
    invoke-static {p2, p1}, Ljava/text/Normalizer;->normalize(Ljava/lang/CharSequence;Ljava/text/Normalizer$Form;)Ljava/lang/String;

    .line 266
    .line 267
    .line 268
    move-result-object p1

    .line 269
    invoke-virtual {p0, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 270
    .line 271
    .line 272
    move-result p0

    .line 273
    if-nez p0, :cond_f

    .line 274
    .line 275
    :cond_e
    move v0, v5

    .line 276
    :cond_f
    return v0
.end method

.method public static synthetic a(Lgpp;)I
    .locals 1

    .line 1
    instance-of v0, p0, Lgpn;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    const/4 p0, 0x0

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    instance-of p0, p0, Lgpo;

    .line 8
    .line 9
    if-eqz p0, :cond_1

    .line 10
    .line 11
    const/4 p0, 0x1

    .line 12
    goto :goto_0

    .line 13
    :cond_1
    const/4 p0, -0x2

    .line 14
    :goto_0
    return p0
.end method

.method public static aa(Landroid/content/Context;)Ljava/lang/String;
    .locals 10

    .line 1
    invoke-static {}, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;->f()Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    if-eqz v0, :cond_3

    .line 6
    .line 7
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;->l()Ljava/util/List;

    .line 8
    .line 9
    .line 10
    move-result-object v1

    .line 11
    invoke-interface {v1}, Ljava/util/List;->isEmpty()Z

    .line 12
    .line 13
    .line 14
    move-result v2

    .line 15
    if-nez v2, :cond_3

    .line 16
    .line 17
    new-instance v2, Ljava/lang/StringBuilder;

    .line 18
    .line 19
    invoke-direct {v2}, Ljava/lang/StringBuilder;-><init>()V

    .line 20
    .line 21
    .line 22
    invoke-virtual {p0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    invoke-interface {v1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 27
    .line 28
    .line 29
    move-result-object v1

    .line 30
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 31
    .line 32
    .line 33
    move-result v3

    .line 34
    if-eqz v3, :cond_2

    .line 35
    .line 36
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 37
    .line 38
    .line 39
    move-result-object v3

    .line 40
    check-cast v3, Lzin;

    .line 41
    .line 42
    iget-object v4, v3, Lzin;->i:Ljava/lang/String;

    .line 43
    .line 44
    iget-object v5, v3, Lzin;->j:Ljava/lang/String;

    .line 45
    .line 46
    invoke-static {v4, v5}, Lsla;->b(Ljava/lang/String;Ljava/lang/String;)Ljava/util/Locale;

    .line 47
    .line 48
    .line 49
    new-instance v4, Ljava/lang/StringBuilder;

    .line 50
    .line 51
    invoke-direct {v4}, Ljava/lang/StringBuilder;-><init>()V

    .line 52
    .line 53
    .line 54
    iget-object v5, v3, Lzin;->i:Ljava/lang/String;

    .line 55
    .line 56
    invoke-virtual {v5}, Ljava/lang/String;->isEmpty()Z

    .line 57
    .line 58
    .line 59
    move-result v5

    .line 60
    if-nez v5, :cond_0

    .line 61
    .line 62
    iget-object v5, v3, Lzin;->i:Ljava/lang/String;

    .line 63
    .line 64
    invoke-virtual {v4, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 65
    .line 66
    .line 67
    iget-object v5, v3, Lzin;->j:Ljava/lang/String;

    .line 68
    .line 69
    invoke-virtual {v5}, Ljava/lang/String;->isEmpty()Z

    .line 70
    .line 71
    .line 72
    move-result v5

    .line 73
    if-nez v5, :cond_0

    .line 74
    .line 75
    const/16 v5, 0x5f

    .line 76
    .line 77
    invoke-virtual {v4, v5}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 78
    .line 79
    .line 80
    iget-object v5, v3, Lzin;->j:Ljava/lang/String;

    .line 81
    .line 82
    invoke-virtual {v4, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 83
    .line 84
    .line 85
    :cond_0
    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 86
    .line 87
    .line 88
    move-result-object v4

    .line 89
    const/4 v5, 0x1

    .line 90
    new-array v6, v5, [Ljava/lang/Object;

    .line 91
    .line 92
    const/4 v7, 0x0

    .line 93
    aput-object v4, v6, v7

    .line 94
    .line 95
    const v4, 0x7f140b2e

    .line 96
    .line 97
    .line 98
    invoke-virtual {p0, v4, v6}, Landroid/content/res/Resources;->getString(I[Ljava/lang/Object;)Ljava/lang/String;

    .line 99
    .line 100
    .line 101
    move-result-object v4

    .line 102
    invoke-virtual {v2, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 103
    .line 104
    .line 105
    const-string v4, "\n  "

    .line 106
    .line 107
    invoke-virtual {v2, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 108
    .line 109
    .line 110
    iget-wide v8, v3, Lzin;->l:J

    .line 111
    .line 112
    invoke-static {v8, v9}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 113
    .line 114
    .line 115
    move-result-object v4

    .line 116
    new-array v6, v5, [Ljava/lang/Object;

    .line 117
    .line 118
    aput-object v4, v6, v7

    .line 119
    .line 120
    const v4, 0x7f140b31

    .line 121
    .line 122
    .line 123
    invoke-virtual {p0, v4, v6}, Landroid/content/res/Resources;->getString(I[Ljava/lang/Object;)Ljava/lang/String;

    .line 124
    .line 125
    .line 126
    move-result-object v4

    .line 127
    invoke-virtual {v2, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 128
    .line 129
    .line 130
    const/16 v4, 0xa

    .line 131
    .line 132
    invoke-virtual {v2, v4}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 133
    .line 134
    .line 135
    invoke-virtual {v0, v3}, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;->D(Lzin;)Z

    .line 136
    .line 137
    .line 138
    move-result v3

    .line 139
    if-eq v5, v3, :cond_1

    .line 140
    .line 141
    const v3, 0x7f140b30

    .line 142
    .line 143
    .line 144
    goto :goto_1

    .line 145
    :cond_1
    const v3, 0x7f140b2f

    .line 146
    .line 147
    .line 148
    :goto_1
    invoke-virtual {p0, v3}, Landroid/content/res/Resources;->getString(I)Ljava/lang/String;

    .line 149
    .line 150
    .line 151
    move-result-object v3

    .line 152
    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 153
    .line 154
    .line 155
    invoke-virtual {v2, v4}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 156
    .line 157
    .line 158
    goto :goto_0

    .line 159
    :cond_2
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 160
    .line 161
    .line 162
    move-result-object p0

    .line 163
    invoke-virtual {p0}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 164
    .line 165
    .line 166
    move-result-object p0

    .line 167
    goto :goto_2

    .line 168
    :cond_3
    const/4 p0, 0x0

    .line 169
    :goto_2
    return-object p0
.end method

.method public static ab(Lulo;)Lfzx;
    .locals 6

    .line 1
    sget-object v0, Lfzx;->a:Lfzx;

    .line 2
    .line 3
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-virtual {p0}, Lulo;->i()Ljava/lang/String;

    .line 8
    .line 9
    .line 10
    move-result-object v1

    .line 11
    invoke-virtual {v0}, Laawz;->O()V

    .line 12
    .line 13
    .line 14
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 15
    .line 16
    check-cast v2, Lfzx;

    .line 17
    .line 18
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    iput-object v1, v2, Lfzx;->e:Ljava/lang/String;

    .line 22
    .line 23
    invoke-virtual {p0}, Lulo;->d()J

    .line 24
    .line 25
    .line 26
    move-result-wide v1

    .line 27
    long-to-int v1, v1

    .line 28
    invoke-virtual {v0}, Laawz;->O()V

    .line 29
    .line 30
    .line 31
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 32
    .line 33
    check-cast v2, Lfzx;

    .line 34
    .line 35
    iput v1, v2, Lfzx;->f:I

    .line 36
    .line 37
    invoke-virtual {p0}, Lulo;->c()J

    .line 38
    .line 39
    .line 40
    move-result-wide v1

    .line 41
    long-to-int v1, v1

    .line 42
    invoke-virtual {v0}, Laawz;->O()V

    .line 43
    .line 44
    .line 45
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 46
    .line 47
    check-cast v2, Lfzx;

    .line 48
    .line 49
    iput v1, v2, Lfzx;->g:I

    .line 50
    .line 51
    invoke-virtual {p0}, Lulo;->b()I

    .line 52
    .line 53
    .line 54
    move-result v1

    .line 55
    invoke-virtual {v0}, Laawz;->O()V

    .line 56
    .line 57
    .line 58
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 59
    .line 60
    check-cast v2, Lfzx;

    .line 61
    .line 62
    iput v1, v2, Lfzx;->h:I

    .line 63
    .line 64
    invoke-virtual {p0}, Lulo;->a()I

    .line 65
    .line 66
    .line 67
    move-result v1

    .line 68
    invoke-virtual {v0}, Laawz;->O()V

    .line 69
    .line 70
    .line 71
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 72
    .line 73
    check-cast v2, Lfzx;

    .line 74
    .line 75
    iput v1, v2, Lfzx;->i:I

    .line 76
    .line 77
    invoke-virtual {p0}, Lulo;->h()Lwyx;

    .line 78
    .line 79
    .line 80
    move-result-object v1

    .line 81
    invoke-virtual {v0}, Laawz;->O()V

    .line 82
    .line 83
    .line 84
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 85
    .line 86
    check-cast v2, Lfzx;

    .line 87
    .line 88
    iget-object v3, v2, Lfzx;->j:Laaxu;

    .line 89
    .line 90
    invoke-interface {v3}, Laaxu;->c()Z

    .line 91
    .line 92
    .line 93
    move-result v4

    .line 94
    if-nez v4, :cond_0

    .line 95
    .line 96
    invoke-static {v3}, Laaxe;->E(Laaxu;)Laaxu;

    .line 97
    .line 98
    .line 99
    move-result-object v3

    .line 100
    iput-object v3, v2, Lfzx;->j:Laaxu;

    .line 101
    .line 102
    :cond_0
    iget-object v2, v2, Lfzx;->j:Laaxu;

    .line 103
    .line 104
    invoke-static {v1, v2}, Laavo;->C(Ljava/lang/Iterable;Ljava/util/List;)V

    .line 105
    .line 106
    .line 107
    invoke-virtual {p0}, Lulo;->g()Lwyx;

    .line 108
    .line 109
    .line 110
    move-result-object v1

    .line 111
    invoke-virtual {v0}, Laawz;->O()V

    .line 112
    .line 113
    .line 114
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 115
    .line 116
    check-cast v2, Lfzx;

    .line 117
    .line 118
    iget-object v3, v2, Lfzx;->m:Laaxu;

    .line 119
    .line 120
    invoke-interface {v3}, Laaxu;->c()Z

    .line 121
    .line 122
    .line 123
    move-result v4

    .line 124
    if-nez v4, :cond_1

    .line 125
    .line 126
    invoke-static {v3}, Laaxe;->E(Laaxu;)Laaxu;

    .line 127
    .line 128
    .line 129
    move-result-object v3

    .line 130
    iput-object v3, v2, Lfzx;->m:Laaxu;

    .line 131
    .line 132
    :cond_1
    iget-object v2, v2, Lfzx;->m:Laaxu;

    .line 133
    .line 134
    invoke-static {v1, v2}, Laavo;->C(Ljava/lang/Iterable;Ljava/util/List;)V

    .line 135
    .line 136
    .line 137
    invoke-virtual {p0}, Lulo;->j()Ljava/lang/String;

    .line 138
    .line 139
    .line 140
    move-result-object v1

    .line 141
    invoke-virtual {v0}, Laawz;->O()V

    .line 142
    .line 143
    .line 144
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 145
    .line 146
    check-cast v2, Lfzx;

    .line 147
    .line 148
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 149
    .line 150
    .line 151
    iput-object v1, v2, Lfzx;->d:Ljava/lang/String;

    .line 152
    .line 153
    invoke-virtual {p0}, Lulo;->e()Luld;

    .line 154
    .line 155
    .line 156
    move-result-object v1

    .line 157
    if-eqz v1, :cond_2

    .line 158
    .line 159
    invoke-virtual {v1}, Luld;->b()Ljava/lang/String;

    .line 160
    .line 161
    .line 162
    move-result-object v2

    .line 163
    invoke-virtual {v0}, Laawz;->O()V

    .line 164
    .line 165
    .line 166
    iget-object v3, v0, Laawz;->b:Laaxe;

    .line 167
    .line 168
    check-cast v3, Lfzx;

    .line 169
    .line 170
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 171
    .line 172
    .line 173
    iput-object v2, v3, Lfzx;->b:Ljava/lang/String;

    .line 174
    .line 175
    invoke-virtual {v1}, Luld;->a()I

    .line 176
    .line 177
    .line 178
    move-result v1

    .line 179
    invoke-virtual {v0}, Laawz;->O()V

    .line 180
    .line 181
    .line 182
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 183
    .line 184
    check-cast v2, Lfzx;

    .line 185
    .line 186
    iput v1, v2, Lfzx;->c:I

    .line 187
    .line 188
    :cond_2
    invoke-virtual {p0}, Lulo;->k()Ljava/lang/String;

    .line 189
    .line 190
    .line 191
    move-result-object v1

    .line 192
    if-eqz v1, :cond_3

    .line 193
    .line 194
    invoke-virtual {v0}, Laawz;->O()V

    .line 195
    .line 196
    .line 197
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 198
    .line 199
    check-cast v2, Lfzx;

    .line 200
    .line 201
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 202
    .line 203
    .line 204
    iput-object v1, v2, Lfzx;->k:Ljava/lang/String;

    .line 205
    .line 206
    :cond_3
    invoke-virtual {p0}, Lulo;->n()Lukc;

    .line 207
    .line 208
    .line 209
    move-result-object p0

    .line 210
    iget-object p0, p0, Lukc;->b:Lwze;

    .line 211
    .line 212
    invoke-virtual {p0}, Lwze;->js()Lxaf;

    .line 213
    .line 214
    .line 215
    move-result-object p0

    .line 216
    invoke-virtual {p0}, Lxaf;->k()Lxfo;

    .line 217
    .line 218
    .line 219
    move-result-object p0

    .line 220
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 221
    .line 222
    .line 223
    move-result v1

    .line 224
    if-eqz v1, :cond_8

    .line 225
    .line 226
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 227
    .line 228
    .line 229
    move-result-object v1

    .line 230
    check-cast v1, Ljava/util/Map$Entry;

    .line 231
    .line 232
    invoke-interface {v1}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 233
    .line 234
    .line 235
    move-result-object v2

    .line 236
    check-cast v2, Ljava/lang/String;

    .line 237
    .line 238
    invoke-interface {v1}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 239
    .line 240
    .line 241
    move-result-object v1

    .line 242
    instance-of v3, v1, Ljava/lang/Integer;

    .line 243
    .line 244
    if-eqz v3, :cond_4

    .line 245
    .line 246
    sget-object v3, Lfzw;->a:Lfzw;

    .line 247
    .line 248
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    .line 249
    .line 250
    .line 251
    move-result-object v3

    .line 252
    check-cast v1, Ljava/lang/Integer;

    .line 253
    .line 254
    invoke-virtual {v1}, Ljava/lang/Integer;->intValue()I

    .line 255
    .line 256
    .line 257
    invoke-virtual {v3}, Laawz;->O()V

    .line 258
    .line 259
    .line 260
    iget-object v4, v3, Laawz;->b:Laaxe;

    .line 261
    .line 262
    check-cast v4, Lfzw;

    .line 263
    .line 264
    const/4 v5, 0x1

    .line 265
    iput v5, v4, Lfzw;->b:I

    .line 266
    .line 267
    iput-object v1, v4, Lfzw;->c:Ljava/lang/Object;

    .line 268
    .line 269
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 270
    .line 271
    .line 272
    move-result-object v1

    .line 273
    check-cast v1, Lfzw;

    .line 274
    .line 275
    invoke-virtual {v0, v2, v1}, Laawz;->V(Ljava/lang/String;Lfzw;)V

    .line 276
    .line 277
    .line 278
    goto :goto_1

    .line 279
    :cond_4
    instance-of v3, v1, Ljava/lang/Long;

    .line 280
    .line 281
    if-eqz v3, :cond_5

    .line 282
    .line 283
    sget-object v3, Lfzw;->a:Lfzw;

    .line 284
    .line 285
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    .line 286
    .line 287
    .line 288
    move-result-object v3

    .line 289
    check-cast v1, Ljava/lang/Long;

    .line 290
    .line 291
    invoke-virtual {v1}, Ljava/lang/Long;->longValue()J

    .line 292
    .line 293
    .line 294
    invoke-virtual {v3}, Laawz;->O()V

    .line 295
    .line 296
    .line 297
    iget-object v4, v3, Laawz;->b:Laaxe;

    .line 298
    .line 299
    check-cast v4, Lfzw;

    .line 300
    .line 301
    const/4 v5, 0x4

    .line 302
    iput v5, v4, Lfzw;->b:I

    .line 303
    .line 304
    iput-object v1, v4, Lfzw;->c:Ljava/lang/Object;

    .line 305
    .line 306
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 307
    .line 308
    .line 309
    move-result-object v1

    .line 310
    check-cast v1, Lfzw;

    .line 311
    .line 312
    invoke-virtual {v0, v2, v1}, Laawz;->V(Ljava/lang/String;Lfzw;)V

    .line 313
    .line 314
    .line 315
    goto :goto_1

    .line 316
    :cond_5
    instance-of v3, v1, Ljava/lang/String;

    .line 317
    .line 318
    if-eqz v3, :cond_6

    .line 319
    .line 320
    sget-object v3, Lfzw;->a:Lfzw;

    .line 321
    .line 322
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    .line 323
    .line 324
    .line 325
    move-result-object v3

    .line 326
    check-cast v1, Ljava/lang/String;

    .line 327
    .line 328
    invoke-virtual {v3}, Laawz;->O()V

    .line 329
    .line 330
    .line 331
    iget-object v4, v3, Laawz;->b:Laaxe;

    .line 332
    .line 333
    check-cast v4, Lfzw;

    .line 334
    .line 335
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 336
    .line 337
    .line 338
    const/4 v5, 0x2

    .line 339
    iput v5, v4, Lfzw;->b:I

    .line 340
    .line 341
    iput-object v1, v4, Lfzw;->c:Ljava/lang/Object;

    .line 342
    .line 343
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 344
    .line 345
    .line 346
    move-result-object v1

    .line 347
    check-cast v1, Lfzw;

    .line 348
    .line 349
    invoke-virtual {v0, v2, v1}, Laawz;->V(Ljava/lang/String;Lfzw;)V

    .line 350
    .line 351
    .line 352
    goto :goto_1

    .line 353
    :cond_6
    instance-of v3, v1, Ljava/lang/Boolean;

    .line 354
    .line 355
    if-eqz v3, :cond_7

    .line 356
    .line 357
    sget-object v3, Lfzw;->a:Lfzw;

    .line 358
    .line 359
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    .line 360
    .line 361
    .line 362
    move-result-object v3

    .line 363
    check-cast v1, Ljava/lang/Boolean;

    .line 364
    .line 365
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 366
    .line 367
    .line 368
    invoke-virtual {v3}, Laawz;->O()V

    .line 369
    .line 370
    .line 371
    iget-object v4, v3, Laawz;->b:Laaxe;

    .line 372
    .line 373
    check-cast v4, Lfzw;

    .line 374
    .line 375
    const/4 v5, 0x3

    .line 376
    iput v5, v4, Lfzw;->b:I

    .line 377
    .line 378
    iput-object v1, v4, Lfzw;->c:Ljava/lang/Object;

    .line 379
    .line 380
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 381
    .line 382
    .line 383
    move-result-object v1

    .line 384
    check-cast v1, Lfzw;

    .line 385
    .line 386
    invoke-virtual {v0, v2, v1}, Laawz;->V(Ljava/lang/String;Lfzw;)V

    .line 387
    .line 388
    .line 389
    :goto_1
    goto/16 :goto_0

    .line 390
    .line 391
    :cond_7
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 392
    .line 393
    invoke-virtual {v1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 394
    .line 395
    .line 396
    move-result-object v0

    .line 397
    invoke-virtual {v0}, Ljava/lang/Class;->getName()Ljava/lang/String;

    .line 398
    .line 399
    .line 400
    move-result-object v0

    .line 401
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 402
    .line 403
    .line 404
    move-result-object v0

    .line 405
    const-string v1, "Does not support extra value with type: %s"

    .line 406
    .line 407
    invoke-virtual {v1, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 408
    .line 409
    .line 410
    move-result-object v0

    .line 411
    invoke-direct {p0, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 412
    .line 413
    .line 414
    throw p0

    .line 415
    :cond_8
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 416
    .line 417
    .line 418
    move-result-object p0

    .line 419
    check-cast p0, Lfzx;

    .line 420
    .line 421
    return-object p0
.end method

.method public static ac(Ljava/util/Collection;)Lfzy;
    .locals 5

    .line 1
    sget-object v0, Lfzy;->a:Lfzy;

    .line 2
    .line 3
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-interface {p0}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 12
    .line 13
    .line 14
    move-result v1

    .line 15
    if-eqz v1, :cond_1

    .line 16
    .line 17
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    check-cast v1, Lulo;

    .line 22
    .line 23
    invoke-static {v1}, Lgqi;->ab(Lulo;)Lfzx;

    .line 24
    .line 25
    .line 26
    move-result-object v1

    .line 27
    invoke-virtual {v0}, Laawz;->O()V

    .line 28
    .line 29
    .line 30
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 31
    .line 32
    check-cast v2, Lfzy;

    .line 33
    .line 34
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 35
    .line 36
    .line 37
    iget-object v3, v2, Lfzy;->b:Laaxu;

    .line 38
    .line 39
    invoke-interface {v3}, Laaxu;->c()Z

    .line 40
    .line 41
    .line 42
    move-result v4

    .line 43
    if-nez v4, :cond_0

    .line 44
    .line 45
    invoke-static {v3}, Laaxe;->E(Laaxu;)Laaxu;

    .line 46
    .line 47
    .line 48
    move-result-object v3

    .line 49
    iput-object v3, v2, Lfzy;->b:Laaxu;

    .line 50
    .line 51
    :cond_0
    iget-object v2, v2, Lfzy;->b:Laaxu;

    .line 52
    .line 53
    invoke-interface {v2, v1}, Laaxu;->add(Ljava/lang/Object;)Z

    .line 54
    .line 55
    .line 56
    goto :goto_0

    .line 57
    :cond_1
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 58
    .line 59
    .line 60
    move-result-object p0

    .line 61
    check-cast p0, Lfzy;

    .line 62
    .line 63
    return-object p0
.end method

.method public static ad(Lfzx;)Lulo;
    .locals 5

    .line 1
    invoke-static {}, Lulo;->p()Luln;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    iget-object v1, p0, Lfzx;->b:Ljava/lang/String;

    .line 6
    .line 7
    iget v2, p0, Lfzx;->c:I

    .line 8
    .line 9
    invoke-static {v1, v2}, Luld;->c(Ljava/lang/String;I)Luld;

    .line 10
    .line 11
    .line 12
    move-result-object v1

    .line 13
    iput-object v1, v0, Luln;->a:Luld;

    .line 14
    .line 15
    iget-object v1, p0, Lfzx;->e:Ljava/lang/String;

    .line 16
    .line 17
    invoke-virtual {v0, v1}, Luln;->l(Ljava/lang/String;)V

    .line 18
    .line 19
    .line 20
    iget v1, p0, Lfzx;->f:I

    .line 21
    .line 22
    int-to-long v1, v1

    .line 23
    invoke-virtual {v0, v1, v2}, Luln;->n(J)V

    .line 24
    .line 25
    .line 26
    iget v1, p0, Lfzx;->g:I

    .line 27
    .line 28
    int-to-long v1, v1

    .line 29
    invoke-virtual {v0, v1, v2}, Luln;->h(J)V

    .line 30
    .line 31
    .line 32
    iget v1, p0, Lfzx;->h:I

    .line 33
    .line 34
    invoke-virtual {v0, v1}, Luln;->k(I)V

    .line 35
    .line 36
    .line 37
    iget v1, p0, Lfzx;->i:I

    .line 38
    .line 39
    invoke-virtual {v0, v1}, Luln;->i(I)V

    .line 40
    .line 41
    .line 42
    iget-object v1, p0, Lfzx;->j:Laaxu;

    .line 43
    .line 44
    invoke-virtual {v0, v1}, Luln;->g(Ljava/util/List;)V

    .line 45
    .line 46
    .line 47
    iget-object v1, p0, Lfzx;->d:Ljava/lang/String;

    .line 48
    .line 49
    invoke-virtual {v0, v1}, Luln;->m(Ljava/lang/String;)V

    .line 50
    .line 51
    .line 52
    iget-object v1, p0, Lfzx;->k:Ljava/lang/String;

    .line 53
    .line 54
    invoke-virtual {v1}, Ljava/lang/String;->isEmpty()Z

    .line 55
    .line 56
    .line 57
    move-result v1

    .line 58
    if-nez v1, :cond_0

    .line 59
    .line 60
    iget-object v1, p0, Lfzx;->k:Ljava/lang/String;

    .line 61
    .line 62
    iput-object v1, v0, Luln;->c:Ljava/lang/String;

    .line 63
    .line 64
    :cond_0
    iget-object v1, p0, Lfzx;->m:Laaxu;

    .line 65
    .line 66
    invoke-interface {v1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 67
    .line 68
    .line 69
    move-result-object v1

    .line 70
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 71
    .line 72
    .line 73
    move-result v2

    .line 74
    if-eqz v2, :cond_1

    .line 75
    .line 76
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 77
    .line 78
    .line 79
    move-result-object v2

    .line 80
    check-cast v2, Ljava/lang/String;

    .line 81
    .line 82
    invoke-virtual {v0, v2}, Luln;->d(Ljava/lang/String;)V

    .line 83
    .line 84
    .line 85
    goto :goto_0

    .line 86
    :cond_1
    iget-object p0, p0, Lfzx;->l:Laayf;

    .line 87
    .line 88
    invoke-static {p0}, Lj$/util/DesugarCollections;->unmodifiableMap(Ljava/util/Map;)Ljava/util/Map;

    .line 89
    .line 90
    .line 91
    move-result-object p0

    .line 92
    invoke-interface {p0}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 93
    .line 94
    .line 95
    move-result-object p0

    .line 96
    invoke-interface {p0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 97
    .line 98
    .line 99
    move-result-object p0

    .line 100
    :goto_1
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 101
    .line 102
    .line 103
    move-result v1

    .line 104
    if-eqz v1, :cond_6

    .line 105
    .line 106
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 107
    .line 108
    .line 109
    move-result-object v1

    .line 110
    check-cast v1, Ljava/util/Map$Entry;

    .line 111
    .line 112
    invoke-interface {v1}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 113
    .line 114
    .line 115
    move-result-object v2

    .line 116
    check-cast v2, Ljava/lang/String;

    .line 117
    .line 118
    invoke-interface {v1}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 119
    .line 120
    .line 121
    move-result-object v1

    .line 122
    check-cast v1, Lfzw;

    .line 123
    .line 124
    iget v3, v1, Lfzw;->b:I

    .line 125
    .line 126
    const/4 v4, 0x2

    .line 127
    if-ne v3, v4, :cond_2

    .line 128
    .line 129
    iget-object v1, v1, Lfzw;->c:Ljava/lang/Object;

    .line 130
    .line 131
    check-cast v1, Ljava/lang/String;

    .line 132
    .line 133
    invoke-virtual {v0, v2, v1}, Luln;->e(Ljava/lang/String;Ljava/lang/Object;)V

    .line 134
    .line 135
    .line 136
    goto :goto_2

    .line 137
    :cond_2
    const/4 v4, 0x3

    .line 138
    if-ne v3, v4, :cond_3

    .line 139
    .line 140
    iget-object v1, v1, Lfzw;->c:Ljava/lang/Object;

    .line 141
    .line 142
    check-cast v1, Ljava/lang/Boolean;

    .line 143
    .line 144
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 145
    .line 146
    .line 147
    invoke-virtual {v0, v2, v1}, Luln;->e(Ljava/lang/String;Ljava/lang/Object;)V

    .line 148
    .line 149
    .line 150
    goto :goto_2

    .line 151
    :cond_3
    const/4 v4, 0x1

    .line 152
    if-ne v3, v4, :cond_4

    .line 153
    .line 154
    iget-object v1, v1, Lfzw;->c:Ljava/lang/Object;

    .line 155
    .line 156
    check-cast v1, Ljava/lang/Integer;

    .line 157
    .line 158
    invoke-virtual {v1}, Ljava/lang/Integer;->intValue()I

    .line 159
    .line 160
    .line 161
    invoke-virtual {v0, v2, v1}, Luln;->e(Ljava/lang/String;Ljava/lang/Object;)V

    .line 162
    .line 163
    .line 164
    goto :goto_2

    .line 165
    :cond_4
    const/4 v4, 0x4

    .line 166
    if-ne v3, v4, :cond_5

    .line 167
    .line 168
    iget-object v1, v1, Lfzw;->c:Ljava/lang/Object;

    .line 169
    .line 170
    check-cast v1, Ljava/lang/Long;

    .line 171
    .line 172
    invoke-virtual {v1}, Ljava/lang/Long;->longValue()J

    .line 173
    .line 174
    .line 175
    invoke-virtual {v0, v2, v1}, Luln;->e(Ljava/lang/String;Ljava/lang/Object;)V

    .line 176
    .line 177
    .line 178
    :cond_5
    :goto_2
    goto :goto_1

    .line 179
    :cond_6
    invoke-virtual {v0}, Luln;->a()Lulo;

    .line 180
    .line 181
    .line 182
    move-result-object p0

    .line 183
    return-object p0
.end method

.method public static ae(Landroid/content/Context;)Lfxa;
    .locals 3

    .line 1
    invoke-static {p0}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->getInstance(Landroid/content/Context;)Lcom/google/android/libraries/inputmethod/module/ModuleManager;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    const-class v0, Lfxb;

    .line 6
    .line 7
    invoke-virtual {p0, v0}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->a(Ljava/lang/Class;)Lqkk;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    check-cast p0, Lfxb;

    .line 12
    .line 13
    if-nez p0, :cond_0

    .line 14
    .line 15
    sget-object p0, Lfxa;->a:Lfxa;

    .line 16
    .line 17
    goto :goto_0

    .line 18
    :cond_0
    iget-object v0, p0, Lfxb;->b:Lfwx;

    .line 19
    .line 20
    iget-object v1, v0, Lfwx;->a:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 21
    .line 22
    const/4 v2, 0x1

    .line 23
    invoke-virtual {v1, v2}, Ljava/util/concurrent/atomic/AtomicBoolean;->getAndSet(Z)Z

    .line 24
    .line 25
    .line 26
    move-result v1

    .line 27
    if-nez v1, :cond_1

    .line 28
    .line 29
    iget-object v1, v0, Lfwx;->c:Lyrk;

    .line 30
    .line 31
    new-instance v2, Lacjv;

    .line 32
    .line 33
    invoke-direct {v2, v0}, Lacjv;-><init>(Ljava/lang/Object;)V

    .line 34
    .line 35
    .line 36
    iget-object v0, v1, Lyrk;->e:Ljava/lang/Object;

    .line 37
    .line 38
    check-cast v0, Ljava/util/concurrent/atomic/AtomicReference;

    .line 39
    .line 40
    invoke-virtual {v0, v2}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 41
    .line 42
    .line 43
    iget-object v0, v1, Lyrk;->c:Ljava/lang/Object;

    .line 44
    .line 45
    check-cast v0, Lpgl;

    .line 46
    .line 47
    iget-object v1, v1, Lyrk;->b:Ljava/lang/Object;

    .line 48
    .line 49
    invoke-virtual {v0, v1}, Lpgl;->i(Ljava/util/concurrent/Executor;)V

    .line 50
    .line 51
    .line 52
    :cond_1
    :goto_0
    return-object p0
.end method

.method public static af(Lfxa;)I
    .locals 1

    .line 1
    invoke-interface {p0}, Lfxa;->c()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    const/4 p0, 0x1

    .line 8
    goto :goto_0

    .line 9
    :cond_0
    invoke-interface {p0}, Lfxa;->b()Ljava/lang/String;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    invoke-virtual {p0}, Ljava/lang/String;->isEmpty()Z

    .line 14
    .line 15
    .line 16
    move-result p0

    .line 17
    if-eqz p0, :cond_1

    .line 18
    .line 19
    const/4 p0, 0x2

    .line 20
    goto :goto_0

    .line 21
    :cond_1
    const/4 p0, 0x3

    .line 22
    :goto_0
    return p0
.end method

.method public static final ag(Ljava/lang/String;Ljava/lang/String;ILacxh;)Ljava/lang/CharSequence;
    .locals 6

    .line 1
    invoke-interface {p1}, Ljava/lang/CharSequence;->length()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_2

    .line 6
    .line 7
    new-instance v0, Laday;

    .line 8
    .line 9
    const-string v1, "literal"

    .line 10
    .line 11
    invoke-static {p1, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 12
    .line 13
    .line 14
    invoke-static {p1}, Ljava/util/regex/Pattern;->quote(Ljava/lang/String;)Ljava/lang/String;

    .line 15
    .line 16
    .line 17
    move-result-object p1

    .line 18
    const-string v1, "quote(...)"

    .line 19
    .line 20
    invoke-static {p1, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 21
    .line 22
    .line 23
    sget-object v1, Ladaz;->a:Ladaz;

    .line 24
    .line 25
    const-string v2, "pattern"

    .line 26
    .line 27
    invoke-static {p1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 28
    .line 29
    .line 30
    iget v1, v1, Ladaz;->h:I

    .line 31
    .line 32
    invoke-static {v1}, Lacyz;->e(I)I

    .line 33
    .line 34
    .line 35
    move-result v1

    .line 36
    invoke-static {p1, v1}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;I)Ljava/util/regex/Pattern;

    .line 37
    .line 38
    .line 39
    move-result-object p1

    .line 40
    const-string v1, "compile(...)"

    .line 41
    .line 42
    invoke-static {p1, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 43
    .line 44
    .line 45
    invoke-direct {v0, p1}, Laday;-><init>(Ljava/util/regex/Pattern;)V

    .line 46
    .line 47
    .line 48
    invoke-virtual {v0, p0}, Laday;->g(Ljava/lang/CharSequence;)Ladah;

    .line 49
    .line 50
    .line 51
    move-result-object p1

    .line 52
    new-instance v0, Ladaf;

    .line 53
    .line 54
    check-cast p1, Ladag;

    .line 55
    .line 56
    invoke-direct {v0, p1}, Ladaf;-><init>(Ladag;)V

    .line 57
    .line 58
    .line 59
    const/4 p1, 0x0

    .line 60
    const/4 v1, 0x0

    .line 61
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 62
    .line 63
    .line 64
    move-result v2

    .line 65
    if-eqz v2, :cond_1

    .line 66
    .line 67
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 68
    .line 69
    .line 70
    move-result-object v2

    .line 71
    check-cast v2, Ladas;

    .line 72
    .line 73
    if-ge p1, p2, :cond_1

    .line 74
    .line 75
    if-nez v1, :cond_0

    .line 76
    .line 77
    new-instance v1, Landroid/text/SpannableStringBuilder;

    .line 78
    .line 79
    invoke-direct {v1, p0}, Landroid/text/SpannableStringBuilder;-><init>(Ljava/lang/CharSequence;)V

    .line 80
    .line 81
    .line 82
    :cond_0
    invoke-interface {p3}, Lacxh;->a()Ljava/lang/Object;

    .line 83
    .line 84
    .line 85
    move-result-object v3

    .line 86
    invoke-interface {v2}, Ladas;->c()Laczp;

    .line 87
    .line 88
    .line 89
    move-result-object v4

    .line 90
    iget v4, v4, Laczn;->a:I

    .line 91
    .line 92
    invoke-interface {v2}, Ladas;->c()Laczp;

    .line 93
    .line 94
    .line 95
    move-result-object v2

    .line 96
    iget v2, v2, Laczn;->b:I

    .line 97
    .line 98
    add-int/lit8 v2, v2, 0x1

    .line 99
    .line 100
    const/16 v5, 0x11

    .line 101
    .line 102
    invoke-virtual {v1, v3, v4, v2, v5}, Landroid/text/SpannableStringBuilder;->setSpan(Ljava/lang/Object;III)V

    .line 103
    .line 104
    .line 105
    add-int/lit8 p1, p1, 0x1

    .line 106
    .line 107
    goto :goto_0

    .line 108
    :cond_1
    if-eqz v1, :cond_2

    .line 109
    .line 110
    move-object p0, v1

    .line 111
    :cond_2
    return-object p0
.end method

.method public static final ah(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/CharSequence;
    .locals 2

    .line 1
    const-string v0, "context"

    .line 2
    .line 3
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "text"

    .line 7
    .line 8
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    const-string v0, "query"

    .line 12
    .line 13
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    const v0, 0x7f0404c6

    .line 17
    .line 18
    .line 19
    const/4 v1, 0x0

    .line 20
    invoke-static {p0, v0, v1}, Lrrl;->a(Landroid/content/Context;II)I

    .line 21
    .line 22
    .line 23
    move-result p0

    .line 24
    if-eqz p0, :cond_0

    .line 25
    .line 26
    new-instance v0, Lfwh;

    .line 27
    .line 28
    invoke-direct {v0, p0}, Lfwh;-><init>(I)V

    .line 29
    .line 30
    .line 31
    const/4 p0, 0x1

    .line 32
    invoke-static {p1, p2, p0, v0}, Lgqi;->ag(Ljava/lang/String;Ljava/lang/String;ILacxh;)Ljava/lang/CharSequence;

    .line 33
    .line 34
    .line 35
    move-result-object p1

    .line 36
    :cond_0
    return-object p1
.end method

.method private static ai()Lzfa;
    .locals 1

    .line 1
    invoke-static {}, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;->f()Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    const/4 v0, 0x0

    .line 8
    goto :goto_0

    .line 9
    :cond_0
    iget-object v0, v0, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;->k:Lgba;

    .line 10
    .line 11
    invoke-virtual {v0}, Lgba;->i()Lzfa;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    :goto_0
    return-object v0
.end method

.method private static aj(I)Z
    .locals 1

    .line 1
    const/16 v0, 0xf

    .line 2
    .line 3
    if-eq p0, v0, :cond_0

    .line 4
    .line 5
    const/16 v0, 0x14

    .line 6
    .line 7
    if-eq p0, v0, :cond_0

    .line 8
    .line 9
    const/16 v0, 0x16

    .line 10
    .line 11
    if-eq p0, v0, :cond_0

    .line 12
    .line 13
    const/16 v0, 0x17

    .line 14
    .line 15
    if-eq p0, v0, :cond_0

    .line 16
    .line 17
    const/16 v0, 0x1b

    .line 18
    .line 19
    if-eq p0, v0, :cond_0

    .line 20
    .line 21
    const/16 v0, 0x18

    .line 22
    .line 23
    if-eq p0, v0, :cond_0

    .line 24
    .line 25
    const/4 p0, 0x0

    .line 26
    goto :goto_0

    .line 27
    :cond_0
    const/4 p0, 0x1

    .line 28
    :goto_0
    return p0
.end method

.method private static ak(J)Ljava/util/Calendar;
    .locals 2

    .line 1
    const-string v0, "UTC"

    .line 2
    .line 3
    invoke-static {v0}, Lj$/util/DesugarTimeZone;->getTimeZone(Ljava/lang/String;)Ljava/util/TimeZone;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-static {v0}, Ljava/util/Calendar;->getInstance(Ljava/util/TimeZone;)Ljava/util/Calendar;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    invoke-virtual {v0}, Ljava/util/Calendar;->clear()V

    .line 12
    .line 13
    .line 14
    const/4 v1, 0x2

    .line 15
    invoke-virtual {v0, v1}, Ljava/util/Calendar;->setFirstDayOfWeek(I)V

    .line 16
    .line 17
    .line 18
    invoke-virtual {v0, p0, p1}, Ljava/util/Calendar;->setTimeInMillis(J)V

    .line 19
    .line 20
    .line 21
    const/16 p0, 0xb

    .line 22
    .line 23
    const/4 p1, 0x0

    .line 24
    invoke-virtual {v0, p0, p1}, Ljava/util/Calendar;->set(II)V

    .line 25
    .line 26
    .line 27
    const/16 p0, 0xc

    .line 28
    .line 29
    invoke-virtual {v0, p0, p1}, Ljava/util/Calendar;->set(II)V

    .line 30
    .line 31
    .line 32
    const/16 p0, 0xd

    .line 33
    .line 34
    invoke-virtual {v0, p0, p1}, Ljava/util/Calendar;->set(II)V

    .line 35
    .line 36
    .line 37
    const/16 p0, 0xe

    .line 38
    .line 39
    invoke-virtual {v0, p0, p1}, Ljava/util/Calendar;->set(II)V

    .line 40
    .line 41
    .line 42
    const/4 p0, 0x5

    .line 43
    const/4 p1, 0x1

    .line 44
    invoke-virtual {v0, p0, p1}, Ljava/util/Calendar;->set(II)V

    .line 45
    .line 46
    .line 47
    return-object v0
.end method

.method private static al(ZLjava/lang/String;II)Lzhp;
    .locals 3

    .line 1
    sget-object v0, Lzhp;->a:Lzhp;

    .line 2
    .line 3
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-virtual {v0}, Laawz;->O()V

    .line 8
    .line 9
    .line 10
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 11
    .line 12
    check-cast v1, Lzhp;

    .line 13
    .line 14
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 15
    .line 16
    .line 17
    iget v2, v1, Lzhp;->b:I

    .line 18
    .line 19
    or-int/lit8 v2, v2, 0x1

    .line 20
    .line 21
    iput v2, v1, Lzhp;->b:I

    .line 22
    .line 23
    iput-object p1, v1, Lzhp;->c:Ljava/lang/String;

    .line 24
    .line 25
    invoke-virtual {v0}, Laawz;->O()V

    .line 26
    .line 27
    .line 28
    iget-object p1, v0, Laawz;->b:Laaxe;

    .line 29
    .line 30
    check-cast p1, Lzhp;

    .line 31
    .line 32
    iget v1, p1, Lzhp;->b:I

    .line 33
    .line 34
    or-int/lit8 v1, v1, 0x4

    .line 35
    .line 36
    iput v1, p1, Lzhp;->b:I

    .line 37
    .line 38
    iput p2, p1, Lzhp;->e:I

    .line 39
    .line 40
    invoke-virtual {v0}, Laawz;->O()V

    .line 41
    .line 42
    .line 43
    iget-object p1, v0, Laawz;->b:Laaxe;

    .line 44
    .line 45
    check-cast p1, Lzhp;

    .line 46
    .line 47
    iget p2, p1, Lzhp;->b:I

    .line 48
    .line 49
    or-int/lit8 p2, p2, 0x8

    .line 50
    .line 51
    iput p2, p1, Lzhp;->b:I

    .line 52
    .line 53
    int-to-long p2, p3

    .line 54
    iput-wide p2, p1, Lzhp;->f:J

    .line 55
    .line 56
    if-eqz p0, :cond_0

    .line 57
    .line 58
    invoke-virtual {v0}, Laawz;->O()V

    .line 59
    .line 60
    .line 61
    iget-object p0, v0, Laawz;->b:Laaxe;

    .line 62
    .line 63
    check-cast p0, Lzhp;

    .line 64
    .line 65
    const-string p1, "<S>"

    .line 66
    .line 67
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 68
    .line 69
    .line 70
    iget p2, p0, Lzhp;->b:I

    .line 71
    .line 72
    or-int/lit8 p2, p2, 0x2

    .line 73
    .line 74
    iput p2, p0, Lzhp;->b:I

    .line 75
    .line 76
    iput-object p1, p0, Lzhp;->d:Ljava/lang/String;

    .line 77
    .line 78
    :cond_0
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 79
    .line 80
    .line 81
    move-result-object p0

    .line 82
    check-cast p0, Lzhp;

    .line 83
    .line 84
    return-object p0
.end method

.method private static am(I)I
    .locals 2

    .line 1
    const/16 v0, 0x80

    .line 2
    .line 3
    if-lt p0, v0, :cond_0

    .line 4
    .line 5
    new-instance v0, Ljava/lang/String;

    .line 6
    .line 7
    invoke-static {p0}, Ljava/lang/Character;->toChars(I)[C

    .line 8
    .line 9
    .line 10
    move-result-object v1

    .line 11
    invoke-direct {v0, v1}, Ljava/lang/String;-><init>([C)V

    .line 12
    .line 13
    .line 14
    sget-object v1, Ljava/text/Normalizer$Form;->NFD:Ljava/text/Normalizer$Form;

    .line 15
    .line 16
    invoke-static {v0, v1}, Ljava/text/Normalizer;->normalize(Ljava/lang/CharSequence;Ljava/text/Normalizer$Form;)Ljava/lang/String;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    invoke-virtual {v0}, Ljava/lang/String;->isEmpty()Z

    .line 21
    .line 22
    .line 23
    move-result v1

    .line 24
    if-nez v1, :cond_0

    .line 25
    .line 26
    const/4 p0, 0x0

    .line 27
    invoke-virtual {v0, p0}, Ljava/lang/String;->codePointAt(I)I

    .line 28
    .line 29
    .line 30
    move-result p0

    .line 31
    :cond_0
    return p0
.end method

.method private static an(I)I
    .locals 1

    .line 1
    const/16 v0, 0x60

    .line 2
    .line 3
    if-eq p0, v0, :cond_2

    .line 4
    .line 5
    const/16 v0, 0x2032

    .line 6
    .line 7
    if-eq p0, v0, :cond_2

    .line 8
    .line 9
    const/16 v0, 0x2212

    .line 10
    .line 11
    if-eq p0, v0, :cond_1

    .line 12
    .line 13
    const/16 v0, 0x2bb

    .line 14
    .line 15
    if-eq p0, v0, :cond_2

    .line 16
    .line 17
    const/16 v0, 0x2bc

    .line 18
    .line 19
    if-eq p0, v0, :cond_2

    .line 20
    .line 21
    const/16 v0, 0x2018

    .line 22
    .line 23
    if-eq p0, v0, :cond_2

    .line 24
    .line 25
    const/16 v0, 0x2019

    .line 26
    .line 27
    if-eq p0, v0, :cond_2

    .line 28
    .line 29
    const/16 v0, 0x201c

    .line 30
    .line 31
    if-eq p0, v0, :cond_0

    .line 32
    .line 33
    const/16 v0, 0x201d

    .line 34
    .line 35
    if-eq p0, v0, :cond_0

    .line 36
    .line 37
    packed-switch p0, :pswitch_data_0

    .line 38
    .line 39
    .line 40
    goto :goto_0

    .line 41
    :cond_0
    const/16 p0, 0x22

    .line 42
    .line 43
    goto :goto_0

    .line 44
    :cond_1
    :pswitch_0
    const/16 p0, 0x2d

    .line 45
    .line 46
    goto :goto_0

    .line 47
    :cond_2
    const/16 p0, 0x27

    .line 48
    .line 49
    :goto_0
    return p0

    .line 50
    nop

    .line 51
    :pswitch_data_0
    .packed-switch 0x2010
        :pswitch_0
        :pswitch_0
        :pswitch_0
        :pswitch_0
        :pswitch_0
    .end packed-switch
.end method

.method private static ao(Ljava/lang/String;I)I
    .locals 2

    .line 1
    :goto_0
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-ge p1, v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0, p1}, Ljava/lang/String;->codePointAt(I)I

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    invoke-static {v0}, Lgqi;->ar(I)Z

    .line 12
    .line 13
    .line 14
    move-result v1

    .line 15
    if-eqz v1, :cond_0

    .line 16
    .line 17
    invoke-static {v0}, Ljava/lang/Character;->charCount(I)I

    .line 18
    .line 19
    .line 20
    move-result v0

    .line 21
    add-int/2addr p1, v0

    .line 22
    goto :goto_0

    .line 23
    :cond_0
    return p1
.end method

.method private static ap(II)Z
    .locals 4

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eq p0, p1, :cond_2

    .line 3
    .line 4
    const/4 v1, 0x0

    .line 5
    const/16 v2, 0x80

    .line 6
    .line 7
    if-ge p0, v2, :cond_0

    .line 8
    .line 9
    if-ge p1, v2, :cond_0

    .line 10
    .line 11
    int-to-char p0, p0

    .line 12
    int-to-char p1, p1

    .line 13
    invoke-static {p0}, Lwcs;->y(C)C

    .line 14
    .line 15
    .line 16
    move-result p0

    .line 17
    invoke-static {p1}, Lwcs;->y(C)C

    .line 18
    .line 19
    .line 20
    move-result p1

    .line 21
    if-ne p0, p1, :cond_1

    .line 22
    .line 23
    goto :goto_0

    .line 24
    :cond_0
    invoke-static {p0}, Ljava/lang/Character;->toLowerCase(I)I

    .line 25
    .line 26
    .line 27
    move-result v2

    .line 28
    invoke-static {p1}, Ljava/lang/Character;->toLowerCase(I)I

    .line 29
    .line 30
    .line 31
    move-result v3

    .line 32
    if-eq v2, v3, :cond_2

    .line 33
    .line 34
    invoke-static {p0}, Ljava/lang/Character;->toUpperCase(I)I

    .line 35
    .line 36
    .line 37
    move-result p0

    .line 38
    invoke-static {p1}, Ljava/lang/Character;->toUpperCase(I)I

    .line 39
    .line 40
    .line 41
    move-result p1

    .line 42
    if-eq p0, p1, :cond_2

    .line 43
    .line 44
    :cond_1
    move v0, v1

    .line 45
    :cond_2
    :goto_0
    return v0
.end method

.method private static aq(I)Z
    .locals 1

    .line 1
    const/16 v0, 0x2bb

    .line 2
    .line 3
    if-eq p0, v0, :cond_0

    .line 4
    .line 5
    const/16 v0, 0x2bc

    .line 6
    .line 7
    if-eq p0, v0, :cond_0

    .line 8
    .line 9
    invoke-static {p0}, Ljava/lang/Character;->isLetterOrDigit(I)Z

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
    if-eqz p0, :cond_0

    .line 14
    .line 15
    const/4 p0, 0x1

    .line 16
    goto :goto_0

    .line 17
    :cond_0
    const/4 p0, 0x0

    .line 18
    :goto_0
    return p0
.end method

.method private static ar(I)Z
    .locals 1

    .line 1
    invoke-static {p0}, Ljava/lang/Character;->getType(I)I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    const/4 v0, 0x6

    .line 6
    if-eq p0, v0, :cond_0

    .line 7
    .line 8
    const/16 v0, 0x8

    .line 9
    .line 10
    if-eq p0, v0, :cond_0

    .line 11
    .line 12
    const/4 v0, 0x7

    .line 13
    if-eq p0, v0, :cond_0

    .line 14
    .line 15
    const/4 p0, 0x0

    .line 16
    goto :goto_0

    .line 17
    :cond_0
    const/4 p0, 0x1

    .line 18
    :goto_0
    return p0
.end method

.method public static b(Lgoy;)I
    .locals 1

    .line 1
    invoke-virtual {p0}, Lgoy;->ordinal()I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    packed-switch p0, :pswitch_data_0

    .line 6
    .line 7
    .line 8
    new-instance p0, Ljava/lang/RuntimeException;

    .line 9
    .line 10
    const/4 v0, 0x0

    .line 11
    invoke-direct {p0, v0, v0}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 12
    .line 13
    .line 14
    throw p0

    .line 15
    :pswitch_0
    const p0, 0x7f0e016d

    .line 16
    .line 17
    .line 18
    goto :goto_0

    .line 19
    :pswitch_1
    const p0, 0x7f0e016c

    .line 20
    .line 21
    .line 22
    goto :goto_0

    .line 23
    :pswitch_2
    const p0, 0x7f0e00f9

    .line 24
    .line 25
    .line 26
    goto :goto_0

    .line 27
    :pswitch_3
    const p0, 0x7f0e00f6

    .line 28
    .line 29
    .line 30
    goto :goto_0

    .line 31
    :pswitch_4
    const p0, 0x7f0e00f7

    .line 32
    .line 33
    .line 34
    goto :goto_0

    .line 35
    :pswitch_5
    const p0, 0x7f0e00f8

    .line 36
    .line 37
    .line 38
    goto :goto_0

    .line 39
    :pswitch_6
    const p0, 0x7f0e00fa

    .line 40
    .line 41
    .line 42
    :goto_0
    return p0

    .line 43
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method

.method public static c(Landroid/widget/ImageView;Lowj;Lgov;)V
    .locals 3

    .line 1
    invoke-virtual {p1}, Lowj;->p()V

    .line 2
    .line 3
    .line 4
    invoke-static {p2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 5
    .line 6
    .line 7
    if-eqz p2, :cond_2

    .line 8
    .line 9
    instance-of v0, p2, Lgou;

    .line 10
    .line 11
    if-eqz v0, :cond_0

    .line 12
    .line 13
    move-object v0, p2

    .line 14
    check-cast v0, Lgou;

    .line 15
    .line 16
    invoke-virtual {p0}, Landroid/widget/ImageView;->getContext()Landroid/content/Context;

    .line 17
    .line 18
    .line 19
    move-result-object v1

    .line 20
    invoke-static {v1}, Lowi;->b(Landroid/content/Context;)Lduw;

    .line 21
    .line 22
    .line 23
    move-result-object v1

    .line 24
    invoke-virtual {v1}, Lduw;->c()Ldut;

    .line 25
    .line 26
    .line 27
    move-result-object v1

    .line 28
    iget-object v2, v0, Lgou;->b:Landroid/graphics/drawable/Drawable;

    .line 29
    .line 30
    invoke-virtual {v1, v2}, Lefu;->L(Landroid/graphics/drawable/Drawable;)Lefu;

    .line 31
    .line 32
    .line 33
    move-result-object v1

    .line 34
    check-cast v1, Ldut;

    .line 35
    .line 36
    const v2, 0x7f0805fd

    .line 37
    .line 38
    .line 39
    invoke-virtual {v1, v2}, Lefu;->A(I)Lefu;

    .line 40
    .line 41
    .line 42
    move-result-object v1

    .line 43
    check-cast v1, Ldut;

    .line 44
    .line 45
    iget-object v0, v0, Lgou;->a:Ljava/lang/Object;

    .line 46
    .line 47
    invoke-virtual {v1, v0}, Ldut;->k(Ljava/lang/Object;)Ldut;

    .line 48
    .line 49
    .line 50
    move-result-object v0

    .line 51
    invoke-virtual {v0, p1}, Ldut;->t(Legn;)V

    .line 52
    .line 53
    .line 54
    goto :goto_0

    .line 55
    :cond_0
    instance-of v0, p2, Lgow;

    .line 56
    .line 57
    if-eqz v0, :cond_2

    .line 58
    .line 59
    move-object v0, p2

    .line 60
    check-cast v0, Lgow;

    .line 61
    .line 62
    iget v0, v0, Lgow;->a:I

    .line 63
    .line 64
    const/4 v1, 0x0

    .line 65
    invoke-virtual {p1, v0, v1}, Lowj;->s(IZ)V

    .line 66
    .line 67
    .line 68
    :goto_0
    invoke-interface {p2}, Lgov;->t()Ljava/lang/String;

    .line 69
    .line 70
    .line 71
    move-result-object p1

    .line 72
    invoke-static {p1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 73
    .line 74
    .line 75
    move-result p1

    .line 76
    if-nez p1, :cond_1

    .line 77
    .line 78
    invoke-interface {p2}, Lgov;->t()Ljava/lang/String;

    .line 79
    .line 80
    .line 81
    move-result-object p1

    .line 82
    goto :goto_1

    .line 83
    :cond_1
    invoke-virtual {p0}, Landroid/widget/ImageView;->getContext()Landroid/content/Context;

    .line 84
    .line 85
    .line 86
    move-result-object p1

    .line 87
    invoke-interface {p2}, Lgov;->s()I

    .line 88
    .line 89
    .line 90
    move-result p2

    .line 91
    invoke-virtual {p1, p2}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 92
    .line 93
    .line 94
    move-result-object p1

    .line 95
    :goto_1
    invoke-virtual {p0}, Landroid/widget/ImageView;->getContext()Landroid/content/Context;

    .line 96
    .line 97
    .line 98
    move-result-object p2

    .line 99
    invoke-static {p2, p1}, Lslt;->c(Landroid/content/Context;Ljava/lang/CharSequence;)Ljava/lang/CharSequence;

    .line 100
    .line 101
    .line 102
    move-result-object p1

    .line 103
    invoke-virtual {p0, p1}, Landroid/widget/ImageView;->setContentDescription(Ljava/lang/CharSequence;)V

    .line 104
    .line 105
    .line 106
    return-void

    .line 107
    :cond_2
    new-instance p0, Ljava/lang/RuntimeException;

    .line 108
    .line 109
    const/4 p1, 0x0

    .line 110
    invoke-direct {p0, p1, p1}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 111
    .line 112
    .line 113
    throw p0
.end method

.method public static d(Landroid/widget/TextView;Lgox;)V
    .locals 4

    .line 1
    iget-object v0, p1, Lgox;->a:Ljava/lang/String;

    .line 2
    .line 3
    invoke-virtual {p0, v0}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0}, Landroid/widget/TextView;->getContext()Landroid/content/Context;

    .line 7
    .line 8
    .line 9
    move-result-object v0

    .line 10
    iget-object v1, p1, Lgox;->b:Ljava/lang/String;

    .line 11
    .line 12
    invoke-static {v0, v1}, Lslt;->c(Landroid/content/Context;Ljava/lang/CharSequence;)Ljava/lang/CharSequence;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    invoke-virtual {p0, v0}, Landroid/widget/TextView;->setContentDescription(Ljava/lang/CharSequence;)V

    .line 17
    .line 18
    .line 19
    iget p1, p1, Lgox;->c:I

    .line 20
    .line 21
    const/4 v0, 0x0

    .line 22
    if-eqz p1, :cond_0

    .line 23
    .line 24
    invoke-virtual {p0}, Landroid/widget/TextView;->getContext()Landroid/content/Context;

    .line 25
    .line 26
    .line 27
    move-result-object v1

    .line 28
    invoke-virtual {v1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 29
    .line 30
    .line 31
    move-result-object v2

    .line 32
    invoke-virtual {v1, p1}, Landroid/content/Context;->getDrawable(I)Landroid/graphics/drawable/Drawable;

    .line 33
    .line 34
    .line 35
    move-result-object p1

    .line 36
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 37
    .line 38
    .line 39
    move-result-object p1

    .line 40
    check-cast p1, Landroid/graphics/drawable/Drawable;

    .line 41
    .line 42
    invoke-virtual {p1}, Landroid/graphics/drawable/Drawable;->mutate()Landroid/graphics/drawable/Drawable;

    .line 43
    .line 44
    .line 45
    move-result-object p1

    .line 46
    const v1, 0x7f07090d

    .line 47
    .line 48
    .line 49
    invoke-virtual {v2, v1}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 50
    .line 51
    .line 52
    move-result v1

    .line 53
    const/4 v3, 0x0

    .line 54
    invoke-virtual {p1, v3, v3, v1, v1}, Landroid/graphics/drawable/Drawable;->setBounds(IIII)V

    .line 55
    .line 56
    .line 57
    const v1, 0x7f070137

    .line 58
    .line 59
    .line 60
    invoke-virtual {v2, v1}, Landroid/content/res/Resources;->getDimensionPixelOffset(I)I

    .line 61
    .line 62
    .line 63
    move-result v1

    .line 64
    invoke-virtual {p0, v1}, Landroid/widget/TextView;->setCompoundDrawablePadding(I)V

    .line 65
    .line 66
    .line 67
    invoke-virtual {p0, p1, v0, v0, v0}, Landroid/widget/TextView;->setCompoundDrawablesRelative(Landroid/graphics/drawable/Drawable;Landroid/graphics/drawable/Drawable;Landroid/graphics/drawable/Drawable;Landroid/graphics/drawable/Drawable;)V

    .line 68
    .line 69
    .line 70
    goto :goto_0

    .line 71
    :cond_0
    invoke-virtual {p0, v0, v0, v0, v0}, Landroid/widget/TextView;->setCompoundDrawablesRelativeWithIntrinsicBounds(Landroid/graphics/drawable/Drawable;Landroid/graphics/drawable/Drawable;Landroid/graphics/drawable/Drawable;Landroid/graphics/drawable/Drawable;)V

    .line 72
    .line 73
    .line 74
    :goto_0
    invoke-virtual {p0}, Landroid/widget/TextView;->refreshDrawableState()V

    .line 75
    .line 76
    .line 77
    return-void
.end method

.method public static e(Landroid/widget/ImageView;Lowj;)V
    .locals 0

    .line 1
    invoke-virtual {p1}, Lowj;->p()V

    .line 2
    .line 3
    .line 4
    const/4 p1, 0x0

    .line 5
    invoke-virtual {p0, p1}, Landroid/widget/ImageView;->setContentDescription(Ljava/lang/CharSequence;)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public static f(Landroid/widget/TextView;)V
    .locals 1

    .line 1
    const-string v0, ""

    .line 2
    .line 3
    invoke-virtual {p0, v0}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 4
    .line 5
    .line 6
    const/4 v0, 0x0

    .line 7
    invoke-virtual {p0, v0}, Landroid/widget/TextView;->setContentDescription(Ljava/lang/CharSequence;)V

    .line 8
    .line 9
    .line 10
    invoke-virtual {p0, v0, v0, v0, v0}, Landroid/widget/TextView;->setCompoundDrawablesRelativeWithIntrinsicBounds(Landroid/graphics/drawable/Drawable;Landroid/graphics/drawable/Drawable;Landroid/graphics/drawable/Drawable;Landroid/graphics/drawable/Drawable;)V

    .line 11
    .line 12
    .line 13
    return-void
.end method

.method public static g(Ljava/util/function/Supplier;Ljava/util/function/BiConsumer;)Lrfc;
    .locals 4

    .line 1
    new-instance v0, Lpqu;

    .line 2
    .line 3
    invoke-direct {v0}, Lpqu;-><init>()V

    .line 4
    .line 5
    .line 6
    new-instance v1, Lgaz;

    .line 7
    .line 8
    const/16 v2, 0xe

    .line 9
    .line 10
    invoke-direct {v1, v2}, Lgaz;-><init>(I)V

    .line 11
    .line 12
    .line 13
    invoke-virtual {v0, v1}, Lpqu;->g(Lwqz;)V

    .line 14
    .line 15
    .line 16
    sget-object v1, Lgoy;->b:Lgoy;

    .line 17
    .line 18
    invoke-static {v1}, Lgqi;->b(Lgoy;)I

    .line 19
    .line 20
    .line 21
    move-result v2

    .line 22
    new-instance v3, Lgpb;

    .line 23
    .line 24
    invoke-direct {v3, p0, p1}, Lgpb;-><init>(Ljava/util/function/Supplier;Ljava/util/function/BiConsumer;)V

    .line 25
    .line 26
    .line 27
    invoke-virtual {v0, v1, v2, v3}, Lpqu;->e(Ljava/lang/Enum;ILwqz;)V

    .line 28
    .line 29
    .line 30
    sget-object v1, Lgoy;->c:Lgoy;

    .line 31
    .line 32
    invoke-static {v1}, Lgqi;->b(Lgoy;)I

    .line 33
    .line 34
    .line 35
    move-result v2

    .line 36
    new-instance v3, Lgpc;

    .line 37
    .line 38
    invoke-direct {v3, p0, p1}, Lgpc;-><init>(Ljava/util/function/Supplier;Ljava/util/function/BiConsumer;)V

    .line 39
    .line 40
    .line 41
    invoke-virtual {v0, v1, v2, v3}, Lpqu;->e(Ljava/lang/Enum;ILwqz;)V

    .line 42
    .line 43
    .line 44
    sget-object v1, Lgoy;->d:Lgoy;

    .line 45
    .line 46
    invoke-static {v1}, Lgqi;->b(Lgoy;)I

    .line 47
    .line 48
    .line 49
    move-result v2

    .line 50
    new-instance v3, Lgpd;

    .line 51
    .line 52
    invoke-direct {v3, p0, p1}, Lgpd;-><init>(Ljava/util/function/Supplier;Ljava/util/function/BiConsumer;)V

    .line 53
    .line 54
    .line 55
    invoke-virtual {v0, v1, v2, v3}, Lpqu;->e(Ljava/lang/Enum;ILwqz;)V

    .line 56
    .line 57
    .line 58
    sget-object v1, Lgoy;->e:Lgoy;

    .line 59
    .line 60
    invoke-static {v1}, Lgqi;->b(Lgoy;)I

    .line 61
    .line 62
    .line 63
    move-result v2

    .line 64
    new-instance v3, Lgpe;

    .line 65
    .line 66
    invoke-direct {v3, p0, p1}, Lgpe;-><init>(Ljava/util/function/Supplier;Ljava/util/function/BiConsumer;)V

    .line 67
    .line 68
    .line 69
    invoke-virtual {v0, v1, v2, v3}, Lpqu;->e(Ljava/lang/Enum;ILwqz;)V

    .line 70
    .line 71
    .line 72
    invoke-virtual {v0}, Lpqu;->b()Lrfc;

    .line 73
    .line 74
    .line 75
    move-result-object p0

    .line 76
    return-object p0
.end method

.method public static h(I)I
    .locals 2

    .line 1
    if-eqz p0, :cond_3

    .line 2
    .line 3
    add-int/lit8 p0, p0, -0x2

    .line 4
    .line 5
    const/4 v0, 0x1

    .line 6
    if-eqz p0, :cond_2

    .line 7
    .line 8
    const/4 v1, 0x2

    .line 9
    if-eq p0, v0, :cond_1

    .line 10
    .line 11
    if-ne p0, v1, :cond_0

    .line 12
    .line 13
    const/4 v0, 0x3

    .line 14
    goto :goto_0

    .line 15
    :cond_0
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 16
    .line 17
    const-string v0, "Unrecognized model type"

    .line 18
    .line 19
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 20
    .line 21
    .line 22
    throw p0

    .line 23
    :cond_1
    move v0, v1

    .line 24
    :cond_2
    :goto_0
    return v0

    .line 25
    :cond_3
    const/4 p0, 0x0

    .line 26
    throw p0
.end method

.method public static i(Lzeg;Z)Z
    .locals 2

    .line 1
    iget p0, p0, Lzeg;->d:I

    .line 2
    .line 3
    invoke-static {p0}, Lzdq;->b(I)Lzdq;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    if-nez v0, :cond_0

    .line 8
    .line 9
    sget-object v0, Lzdq;->a:Lzdq;

    .line 10
    .line 11
    :cond_0
    sget-object v1, Lzdq;->d:Lzdq;

    .line 12
    .line 13
    if-ne v0, v1, :cond_1

    .line 14
    .line 15
    if-nez p1, :cond_f

    .line 16
    .line 17
    :cond_1
    invoke-static {p0}, Lzdq;->b(I)Lzdq;

    .line 18
    .line 19
    .line 20
    move-result-object p1

    .line 21
    if-nez p1, :cond_2

    .line 22
    .line 23
    sget-object p1, Lzdq;->a:Lzdq;

    .line 24
    .line 25
    :cond_2
    sget-object v0, Lzdq;->s:Lzdq;

    .line 26
    .line 27
    if-eq p1, v0, :cond_f

    .line 28
    .line 29
    invoke-static {p0}, Lzdq;->b(I)Lzdq;

    .line 30
    .line 31
    .line 32
    move-result-object p1

    .line 33
    if-nez p1, :cond_3

    .line 34
    .line 35
    sget-object p1, Lzdq;->a:Lzdq;

    .line 36
    .line 37
    :cond_3
    sget-object v0, Lzdq;->p:Lzdq;

    .line 38
    .line 39
    if-eq p1, v0, :cond_f

    .line 40
    .line 41
    invoke-static {p0}, Lzdq;->b(I)Lzdq;

    .line 42
    .line 43
    .line 44
    move-result-object p1

    .line 45
    if-nez p1, :cond_4

    .line 46
    .line 47
    sget-object p1, Lzdq;->a:Lzdq;

    .line 48
    .line 49
    :cond_4
    sget-object v0, Lzdq;->x:Lzdq;

    .line 50
    .line 51
    if-eq p1, v0, :cond_f

    .line 52
    .line 53
    invoke-static {p0}, Lzdq;->b(I)Lzdq;

    .line 54
    .line 55
    .line 56
    move-result-object p1

    .line 57
    if-nez p1, :cond_5

    .line 58
    .line 59
    sget-object p1, Lzdq;->a:Lzdq;

    .line 60
    .line 61
    :cond_5
    sget-object v0, Lzdq;->z:Lzdq;

    .line 62
    .line 63
    if-eq p1, v0, :cond_f

    .line 64
    .line 65
    invoke-static {p0}, Lzdq;->b(I)Lzdq;

    .line 66
    .line 67
    .line 68
    move-result-object p1

    .line 69
    if-nez p1, :cond_6

    .line 70
    .line 71
    sget-object p1, Lzdq;->a:Lzdq;

    .line 72
    .line 73
    :cond_6
    sget-object v0, Lzdq;->q:Lzdq;

    .line 74
    .line 75
    if-eq p1, v0, :cond_f

    .line 76
    .line 77
    invoke-static {p0}, Lzdq;->b(I)Lzdq;

    .line 78
    .line 79
    .line 80
    move-result-object p1

    .line 81
    if-nez p1, :cond_7

    .line 82
    .line 83
    sget-object p1, Lzdq;->a:Lzdq;

    .line 84
    .line 85
    :cond_7
    sget-object v0, Lzdq;->r:Lzdq;

    .line 86
    .line 87
    if-eq p1, v0, :cond_f

    .line 88
    .line 89
    invoke-static {p0}, Lzdq;->b(I)Lzdq;

    .line 90
    .line 91
    .line 92
    move-result-object p1

    .line 93
    if-nez p1, :cond_8

    .line 94
    .line 95
    sget-object p1, Lzdq;->a:Lzdq;

    .line 96
    .line 97
    :cond_8
    sget-object v0, Lzdq;->t:Lzdq;

    .line 98
    .line 99
    if-eq p1, v0, :cond_f

    .line 100
    .line 101
    invoke-static {p0}, Lzdq;->b(I)Lzdq;

    .line 102
    .line 103
    .line 104
    move-result-object p1

    .line 105
    if-nez p1, :cond_9

    .line 106
    .line 107
    sget-object p1, Lzdq;->a:Lzdq;

    .line 108
    .line 109
    :cond_9
    sget-object v0, Lzdq;->w:Lzdq;

    .line 110
    .line 111
    if-eq p1, v0, :cond_f

    .line 112
    .line 113
    invoke-static {p0}, Lzdq;->b(I)Lzdq;

    .line 114
    .line 115
    .line 116
    move-result-object p1

    .line 117
    if-nez p1, :cond_a

    .line 118
    .line 119
    sget-object p1, Lzdq;->a:Lzdq;

    .line 120
    .line 121
    :cond_a
    sget-object v0, Lzdq;->y:Lzdq;

    .line 122
    .line 123
    if-eq p1, v0, :cond_f

    .line 124
    .line 125
    invoke-static {p0}, Lzdq;->b(I)Lzdq;

    .line 126
    .line 127
    .line 128
    move-result-object p1

    .line 129
    if-nez p1, :cond_b

    .line 130
    .line 131
    sget-object p1, Lzdq;->a:Lzdq;

    .line 132
    .line 133
    :cond_b
    sget-object v0, Lzdq;->B:Lzdq;

    .line 134
    .line 135
    if-eq p1, v0, :cond_f

    .line 136
    .line 137
    invoke-static {p0}, Lzdq;->b(I)Lzdq;

    .line 138
    .line 139
    .line 140
    move-result-object p1

    .line 141
    if-nez p1, :cond_c

    .line 142
    .line 143
    sget-object p1, Lzdq;->a:Lzdq;

    .line 144
    .line 145
    :cond_c
    sget-object v0, Lzdq;->D:Lzdq;

    .line 146
    .line 147
    if-eq p1, v0, :cond_f

    .line 148
    .line 149
    invoke-static {p0}, Lzdq;->b(I)Lzdq;

    .line 150
    .line 151
    .line 152
    move-result-object p1

    .line 153
    if-nez p1, :cond_d

    .line 154
    .line 155
    sget-object p1, Lzdq;->a:Lzdq;

    .line 156
    .line 157
    :cond_d
    sget-object v0, Lzdq;->G:Lzdq;

    .line 158
    .line 159
    if-eq p1, v0, :cond_f

    .line 160
    .line 161
    invoke-static {p0}, Lzdq;->b(I)Lzdq;

    .line 162
    .line 163
    .line 164
    move-result-object p0

    .line 165
    if-nez p0, :cond_e

    .line 166
    .line 167
    sget-object p0, Lzdq;->a:Lzdq;

    .line 168
    .line 169
    :cond_e
    sget-object p1, Lzdq;->I:Lzdq;

    .line 170
    .line 171
    if-eq p0, p1, :cond_f

    .line 172
    .line 173
    const/4 p0, 0x0

    .line 174
    goto :goto_0

    .line 175
    :cond_f
    const/4 p0, 0x1

    .line 176
    :goto_0
    return p0
.end method

.method public static synthetic j(I)Ljava/lang/String;
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eq p0, v0, :cond_2

    .line 3
    .line 4
    const/4 v0, 0x2

    .line 5
    if-eq p0, v0, :cond_1

    .line 6
    .line 7
    const/4 v0, 0x3

    .line 8
    if-eq p0, v0, :cond_0

    .line 9
    .line 10
    const-string p0, "SUCCESS_EXPRESSION_MOMENT"

    .line 11
    .line 12
    goto :goto_0

    .line 13
    :cond_0
    const-string p0, "SUCCESS"

    .line 14
    .line 15
    goto :goto_0

    .line 16
    :cond_1
    const-string p0, "DROP_ALL"

    .line 17
    .line 18
    goto :goto_0

    .line 19
    :cond_2
    const-string p0, "UNHANDLED"

    .line 20
    .line 21
    :goto_0
    return-object p0
.end method

.method public static k(Landroid/content/Context;Lycf;)Llxg;
    .locals 3

    .line 1
    new-instance v0, Llxg;

    .line 2
    .line 3
    new-instance v1, Lycq;

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    invoke-direct {v1, v2}, Lycq;-><init>([B)V

    .line 7
    .line 8
    .line 9
    invoke-virtual {v1, p0}, Lycq;->e(Landroid/content/Context;)V

    .line 10
    .line 11
    .line 12
    iput-object p1, v1, Lycq;->a:Ljava/lang/Object;

    .line 13
    .line 14
    invoke-virtual {v1}, Lycq;->g()V

    .line 15
    .line 16
    .line 17
    invoke-virtual {v1}, Lycq;->d()Lrpv;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    const-string v2, "recent_gifs_shared"

    .line 22
    .line 23
    invoke-static {p0, v2}, Lgtt;->a(Landroid/content/Context;Ljava/lang/String;)Lgtt;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    invoke-direct {v0, v1, p0, p1}, Llxg;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 28
    .line 29
    .line 30
    return-object v0
.end method

.method public static final m(Landroid/content/Context;)Lj$/nio/file/Path;
    .locals 1

    .line 1
    invoke-virtual {p0}, Landroid/content/Context;->getCacheDir()Ljava/io/File;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-static {p0}, Lj$/io/FileRetargetClass;->toPath(Ljava/io/File;)Lj$/nio/file/Path;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    const/4 v0, 0x0

    .line 10
    new-array v0, v0, [Lj$/nio/file/LinkOption;

    .line 11
    .line 12
    invoke-interface {p0, v0}, Lj$/nio/file/Path;->toRealPath([Lj$/nio/file/LinkOption;)Lj$/nio/file/Path;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    const-string v0, "toRealPath(...)"

    .line 17
    .line 18
    invoke-static {p0, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 19
    .line 20
    .line 21
    return-object p0
.end method

.method public static final n(Landroid/content/Context;)Lj$/nio/file/Path;
    .locals 1

    .line 1
    invoke-virtual {p0}, Landroid/content/Context;->getFilesDir()Ljava/io/File;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-static {p0}, Lj$/io/FileRetargetClass;->toPath(Ljava/io/File;)Lj$/nio/file/Path;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    const/4 v0, 0x0

    .line 10
    new-array v0, v0, [Lj$/nio/file/LinkOption;

    .line 11
    .line 12
    invoke-interface {p0, v0}, Lj$/nio/file/Path;->toRealPath([Lj$/nio/file/LinkOption;)Lj$/nio/file/Path;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    const-string v0, "toRealPath(...)"

    .line 17
    .line 18
    invoke-static {p0, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 19
    .line 20
    .line 21
    return-object p0
.end method

.method public static final o(Lj$/nio/file/Path;)V
    .locals 6

    .line 1
    const-string v0, "<this>"

    .line 2
    .line 3
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const/4 v0, 0x1

    .line 7
    new-array v1, v0, [Lxob;

    .line 8
    .line 9
    sget-object v2, Lxob;->a:Lxob;

    .line 10
    .line 11
    const/4 v3, 0x0

    .line 12
    aput-object v2, v1, v3

    .line 13
    .line 14
    invoke-static {p0}, Lxnz;->a(Lj$/nio/file/Path;)Lj$/nio/file/Path;

    .line 15
    .line 16
    .line 17
    move-result-object v2

    .line 18
    const/4 v4, 0x0

    .line 19
    if-eqz v2, :cond_a

    .line 20
    .line 21
    invoke-static {v2}, Lj$/nio/file/Files;->newDirectoryStream(Lj$/nio/file/Path;)Ljava/nio/file/DirectoryStream;

    .line 22
    .line 23
    .line 24
    move-result-object v2

    .line 25
    :try_start_0
    instance-of v5, v2, Lj$/nio/file/SecureDirectoryStream;

    .line 26
    .line 27
    if-eqz v5, :cond_0

    .line 28
    .line 29
    move-object v3, v2

    .line 30
    check-cast v3, Lj$/nio/file/SecureDirectoryStream;

    .line 31
    .line 32
    invoke-interface {p0}, Lj$/nio/file/Path;->getFileName()Lj$/nio/file/Path;

    .line 33
    .line 34
    .line 35
    move-result-object v5

    .line 36
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 37
    .line 38
    .line 39
    move-result-object v5

    .line 40
    check-cast v5, Lj$/nio/file/Path;

    .line 41
    .line 42
    invoke-static {v3, v5}, Lxnz;->c(Lj$/nio/file/SecureDirectoryStream;Lj$/nio/file/Path;)Ljava/util/Collection;

    .line 43
    .line 44
    .line 45
    move-result-object v3
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 46
    move-object v5, v3

    .line 47
    move v3, v0

    .line 48
    goto :goto_0

    .line 49
    :cond_0
    move-object v5, v4

    .line 50
    :goto_0
    if-eqz v2, :cond_1

    .line 51
    .line 52
    invoke-static {v2}, Lk$$ExternalSyntheticApiModelOutline1;->m(Ljava/nio/file/DirectoryStream;)V

    .line 53
    .line 54
    .line 55
    :cond_1
    if-nez v3, :cond_3

    .line 56
    .line 57
    invoke-static {v1}, Ljava/util/Arrays;->asList([Ljava/lang/Object;)Ljava/util/List;

    .line 58
    .line 59
    .line 60
    move-result-object v1

    .line 61
    sget-object v2, Lxob;->a:Lxob;

    .line 62
    .line 63
    invoke-interface {v1, v2}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 64
    .line 65
    .line 66
    move-result v1

    .line 67
    if-eqz v1, :cond_2

    .line 68
    .line 69
    invoke-static {p0}, Lxnz;->b(Lj$/nio/file/Path;)Ljava/util/Collection;

    .line 70
    .line 71
    .line 72
    move-result-object v5

    .line 73
    goto :goto_1

    .line 74
    :cond_2
    new-instance v0, Lxny;

    .line 75
    .line 76
    invoke-interface {p0}, Lj$/nio/file/Path;->toString()Ljava/lang/String;

    .line 77
    .line 78
    .line 79
    move-result-object p0

    .line 80
    invoke-direct {v0, p0}, Lxny;-><init>(Ljava/lang/String;)V

    .line 81
    .line 82
    .line 83
    throw v0

    .line 84
    :cond_3
    :goto_1
    if-eqz v5, :cond_8

    .line 85
    .line 86
    invoke-interface {v5}, Ljava/util/Collection;->size()I

    .line 87
    .line 88
    .line 89
    move-result v1

    .line 90
    if-ne v1, v0, :cond_4

    .line 91
    .line 92
    invoke-static {v5}, Lwcs;->aA(Ljava/lang/Iterable;)Ljava/lang/Object;

    .line 93
    .line 94
    .line 95
    move-result-object v0

    .line 96
    check-cast v0, Ljava/io/IOException;

    .line 97
    .line 98
    invoke-static {v0}, Lk$$ExternalSyntheticApiModelOutline1;->m(Ljava/lang/Object;)Z

    .line 99
    .line 100
    .line 101
    move-result v1

    .line 102
    if-eqz v1, :cond_4

    .line 103
    .line 104
    invoke-static {v0}, Lk$$ExternalSyntheticApiModelOutline1;->m(Ljava/lang/Object;)Ljava/nio/file/NoSuchFileException;

    .line 105
    .line 106
    .line 107
    move-result-object v0

    .line 108
    invoke-static {v0}, Lk$$ExternalSyntheticApiModelOutline1;->m(Ljava/nio/file/NoSuchFileException;)Ljava/lang/String;

    .line 109
    .line 110
    .line 111
    move-result-object v1

    .line 112
    if-eqz v1, :cond_4

    .line 113
    .line 114
    invoke-static {p0}, Lxnz;->a(Lj$/nio/file/Path;)Lj$/nio/file/Path;

    .line 115
    .line 116
    .line 117
    move-result-object v2

    .line 118
    if-eqz v2, :cond_4

    .line 119
    .line 120
    invoke-interface {p0}, Lj$/nio/file/Path;->getFileName()Lj$/nio/file/Path;

    .line 121
    .line 122
    .line 123
    move-result-object v3

    .line 124
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 125
    .line 126
    .line 127
    move-result-object v3

    .line 128
    check-cast v3, Lj$/nio/file/Path;

    .line 129
    .line 130
    invoke-interface {v2, v3}, Lj$/nio/file/Path;->resolve(Lj$/nio/file/Path;)Lj$/nio/file/Path;

    .line 131
    .line 132
    .line 133
    move-result-object v2

    .line 134
    invoke-interface {v2}, Lj$/nio/file/Path;->toString()Ljava/lang/String;

    .line 135
    .line 136
    .line 137
    move-result-object v2

    .line 138
    invoke-virtual {v1, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 139
    .line 140
    .line 141
    move-result v1

    .line 142
    if-nez v1, :cond_5

    .line 143
    .line 144
    :cond_4
    move-object v0, v4

    .line 145
    :cond_5
    if-nez v0, :cond_7

    .line 146
    .line 147
    new-instance v0, Ljava/nio/file/FileSystemException;

    .line 148
    .line 149
    invoke-interface {p0}, Lj$/nio/file/Path;->toString()Ljava/lang/String;

    .line 150
    .line 151
    .line 152
    move-result-object p0

    .line 153
    const-string v1, "failed to delete one or more files; see suppressed exceptions for details"

    .line 154
    .line 155
    invoke-direct {v0, p0, v4, v1}, Ljava/nio/file/FileSystemException;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V

    .line 156
    .line 157
    .line 158
    invoke-interface {v5}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 159
    .line 160
    .line 161
    move-result-object p0

    .line 162
    :goto_2
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 163
    .line 164
    .line 165
    move-result v1

    .line 166
    if-eqz v1, :cond_6

    .line 167
    .line 168
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 169
    .line 170
    .line 171
    move-result-object v1

    .line 172
    check-cast v1, Ljava/io/IOException;

    .line 173
    .line 174
    invoke-static {v0, v1}, Lk$$ExternalSyntheticApiModelOutline1;->m(Ljava/nio/file/FileSystemException;Ljava/lang/Throwable;)V

    .line 175
    .line 176
    .line 177
    goto :goto_2

    .line 178
    :cond_6
    throw v0

    .line 179
    :cond_7
    throw v0

    .line 180
    :cond_8
    return-void

    .line 181
    :catchall_0
    move-exception p0

    .line 182
    if-eqz v2, :cond_9

    .line 183
    .line 184
    :try_start_1
    invoke-static {v2}, Lk$$ExternalSyntheticApiModelOutline1;->m(Ljava/nio/file/DirectoryStream;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 185
    .line 186
    .line 187
    goto :goto_3

    .line 188
    :catchall_1
    move-exception v0

    .line 189
    invoke-virtual {p0, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 190
    .line 191
    .line 192
    :cond_9
    :goto_3
    throw p0

    .line 193
    :cond_a
    new-instance v0, Ljava/nio/file/FileSystemException;

    .line 194
    .line 195
    invoke-interface {p0}, Lj$/nio/file/Path;->toString()Ljava/lang/String;

    .line 196
    .line 197
    .line 198
    move-result-object p0

    .line 199
    const-string v1, "can\'t delete recursively"

    .line 200
    .line 201
    invoke-direct {v0, p0, v4, v1}, Ljava/nio/file/FileSystemException;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V

    .line 202
    .line 203
    .line 204
    throw v0
.end method

.method public static final p(Ljava/util/zip/ZipOutputStream;Lj$/nio/file/Path;Lj$/nio/file/Path;)V
    .locals 1

    .line 1
    invoke-static {p1, p2}, Lacxe;->c(Lj$/nio/file/Path;Lj$/nio/file/Path;)Lj$/nio/file/Path;

    .line 2
    .line 3
    .line 4
    move-result-object p2

    .line 5
    new-instance v0, Ljava/util/zip/ZipEntry;

    .line 6
    .line 7
    invoke-virtual {p2}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 8
    .line 9
    .line 10
    move-result-object p2

    .line 11
    invoke-direct {v0, p2}, Ljava/util/zip/ZipEntry;-><init>(Ljava/lang/String;)V

    .line 12
    .line 13
    .line 14
    invoke-virtual {p0, v0}, Ljava/util/zip/ZipOutputStream;->putNextEntry(Ljava/util/zip/ZipEntry;)V

    .line 15
    .line 16
    .line 17
    const/4 p2, 0x0

    .line 18
    new-array v0, p2, [Lj$/nio/file/OpenOption;

    .line 19
    .line 20
    invoke-static {v0, p2}, Ljava/util/Arrays;->copyOf([Ljava/lang/Object;I)[Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    move-result-object p2

    .line 24
    check-cast p2, [Lj$/nio/file/OpenOption;

    .line 25
    .line 26
    invoke-static {p1, p2}, Lj$/nio/file/Files;->newInputStream(Lj$/nio/file/Path;[Lj$/nio/file/OpenOption;)Ljava/io/InputStream;

    .line 27
    .line 28
    .line 29
    move-result-object p1

    .line 30
    const-string p2, "newInputStream(...)"

    .line 31
    .line 32
    invoke-static {p1, p2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 33
    .line 34
    .line 35
    instance-of p2, p1, Ljava/io/BufferedInputStream;

    .line 36
    .line 37
    if-eqz p2, :cond_0

    .line 38
    .line 39
    check-cast p1, Ljava/io/BufferedInputStream;

    .line 40
    .line 41
    goto :goto_0

    .line 42
    :cond_0
    new-instance p2, Ljava/io/BufferedInputStream;

    .line 43
    .line 44
    const/16 v0, 0x2000

    .line 45
    .line 46
    invoke-direct {p2, p1, v0}, Ljava/io/BufferedInputStream;-><init>(Ljava/io/InputStream;I)V

    .line 47
    .line 48
    .line 49
    move-object p1, p2

    .line 50
    :goto_0
    :try_start_0
    invoke-static {p1, p0}, Lzyn;->b(Ljava/io/InputStream;Ljava/io/OutputStream;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 51
    .line 52
    .line 53
    const/4 p2, 0x0

    .line 54
    invoke-static {p1, p2}, Lzws;->x(Ljava/io/Closeable;Ljava/lang/Throwable;)V

    .line 55
    .line 56
    .line 57
    invoke-virtual {p0}, Ljava/util/zip/ZipOutputStream;->closeEntry()V

    .line 58
    .line 59
    .line 60
    return-void

    .line 61
    :catchall_0
    move-exception p0

    .line 62
    :try_start_1
    throw p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 63
    :catchall_1
    move-exception p2

    .line 64
    invoke-static {p1, p0}, Lzws;->x(Ljava/io/Closeable;Ljava/lang/Throwable;)V

    .line 65
    .line 66
    .line 67
    throw p2
.end method

.method public static q(II)Lgrj;
    .locals 4

    .line 1
    invoke-static {}, Lgrj;->a()Laalq;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    sget-object v1, Lgrd;->d:Lgrd;

    .line 6
    .line 7
    iput-object v1, v0, Laalq;->c:Ljava/lang/Object;

    .line 8
    .line 9
    new-instance v1, Lgrc;

    .line 10
    .line 11
    const/16 v2, -0x2711

    .line 12
    .line 13
    const-string v3, ""

    .line 14
    .line 15
    invoke-direct {v1, v2, v3}, Lgrc;-><init>(ILjava/lang/String;)V

    .line 16
    .line 17
    .line 18
    iput-object v1, v0, Laalq;->b:Ljava/lang/Object;

    .line 19
    .line 20
    new-instance v1, Lgri;

    .line 21
    .line 22
    invoke-direct {v1, p1}, Lgri;-><init>(I)V

    .line 23
    .line 24
    .line 25
    iput-object v1, v0, Laalq;->e:Ljava/lang/Object;

    .line 26
    .line 27
    invoke-static {}, Lgrf;->a()Lnvm;

    .line 28
    .line 29
    .line 30
    move-result-object p1

    .line 31
    const v1, 0x7f0804ce

    .line 32
    .line 33
    .line 34
    invoke-virtual {p1, v1}, Lnvm;->j(I)V

    .line 35
    .line 36
    .line 37
    invoke-virtual {p1, p0}, Lnvm;->i(I)V

    .line 38
    .line 39
    .line 40
    sget-object p0, Lgrg;->b:Lgrg;

    .line 41
    .line 42
    iput-object p0, p1, Lnvm;->b:Ljava/lang/Object;

    .line 43
    .line 44
    invoke-virtual {p1}, Lnvm;->g()Lgrf;

    .line 45
    .line 46
    .line 47
    move-result-object p0

    .line 48
    iput-object p0, v0, Laalq;->d:Ljava/lang/Object;

    .line 49
    .line 50
    invoke-virtual {v0}, Laalq;->v()Lgrj;

    .line 51
    .line 52
    .line 53
    move-result-object p0

    .line 54
    return-object p0
.end method

.method public static r(I)Lgrj;
    .locals 4

    .line 1
    invoke-static {}, Lgrj;->a()Laalq;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    sget-object v1, Lgrd;->c:Lgrd;

    .line 6
    .line 7
    iput-object v1, v0, Laalq;->c:Ljava/lang/Object;

    .line 8
    .line 9
    new-instance v1, Lgrc;

    .line 10
    .line 11
    const/16 v2, -0x2711

    .line 12
    .line 13
    const-string v3, ""

    .line 14
    .line 15
    invoke-direct {v1, v2, v3}, Lgrc;-><init>(ILjava/lang/String;)V

    .line 16
    .line 17
    .line 18
    iput-object v1, v0, Laalq;->b:Ljava/lang/Object;

    .line 19
    .line 20
    invoke-static {}, Lgrf;->a()Lnvm;

    .line 21
    .line 22
    .line 23
    move-result-object v1

    .line 24
    const v2, 0x7f0804ce

    .line 25
    .line 26
    .line 27
    invoke-virtual {v1, v2}, Lnvm;->j(I)V

    .line 28
    .line 29
    .line 30
    invoke-virtual {v1, p0}, Lnvm;->i(I)V

    .line 31
    .line 32
    .line 33
    sget-object p0, Lgrg;->b:Lgrg;

    .line 34
    .line 35
    iput-object p0, v1, Lnvm;->b:Ljava/lang/Object;

    .line 36
    .line 37
    invoke-virtual {v1}, Lnvm;->g()Lgrf;

    .line 38
    .line 39
    .line 40
    move-result-object p0

    .line 41
    iput-object p0, v0, Laalq;->d:Ljava/lang/Object;

    .line 42
    .line 43
    invoke-virtual {v0}, Laalq;->v()Lgrj;

    .line 44
    .line 45
    .line 46
    move-result-object p0

    .line 47
    return-object p0
.end method

.method public static s()Lxaf;
    .locals 2

    .line 1
    const/4 v0, 0x3

    .line 2
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 3
    .line 4
    .line 5
    move-result-object v0

    .line 6
    new-instance v1, Lxev;

    .line 7
    .line 8
    invoke-direct {v1, v0}, Lxev;-><init>(Ljava/lang/Object;)V

    .line 9
    .line 10
    .line 11
    return-object v1
.end method

.method public static final t()Lyxd;
    .locals 12

    .line 1
    invoke-static {}, Lgqi;->ai()Lzfa;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    sget-object v0, Lyxd;->a:Lyxd;

    .line 8
    .line 9
    return-object v0

    .line 10
    :cond_0
    sget-object v1, Lyxd;->a:Lyxd;

    .line 11
    .line 12
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 13
    .line 14
    .line 15
    move-result-object v1

    .line 16
    sget-object v2, Lyxe;->a:Lyxe;

    .line 17
    .line 18
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 19
    .line 20
    .line 21
    move-result-object v3

    .line 22
    sget-object v4, Lyxf;->a:Lyxf;

    .line 23
    .line 24
    invoke-virtual {v3}, Laawz;->O()V

    .line 25
    .line 26
    .line 27
    iget-object v5, v3, Laawz;->b:Laaxe;

    .line 28
    .line 29
    check-cast v5, Lyxe;

    .line 30
    .line 31
    iget v6, v4, Lyxf;->d:I

    .line 32
    .line 33
    iput v6, v5, Lyxe;->e:I

    .line 34
    .line 35
    iget v6, v5, Lyxe;->b:I

    .line 36
    .line 37
    or-int/lit8 v6, v6, 0x4

    .line 38
    .line 39
    iput v6, v5, Lyxe;->b:I

    .line 40
    .line 41
    const/4 v5, 0x0

    .line 42
    move v6, v5

    .line 43
    :goto_0
    iget-object v7, v0, Lzfa;->b:Laaxu;

    .line 44
    .line 45
    invoke-interface {v7}, Laaxu;->size()I

    .line 46
    .line 47
    .line 48
    move-result v7

    .line 49
    const/4 v8, 0x1

    .line 50
    if-ge v5, v7, :cond_6

    .line 51
    .line 52
    iget-object v7, v0, Lzfa;->b:Laaxu;

    .line 53
    .line 54
    invoke-interface {v7, v5}, Laaxu;->get(I)Ljava/lang/Object;

    .line 55
    .line 56
    .line 57
    move-result-object v7

    .line 58
    check-cast v7, Lzez;

    .line 59
    .line 60
    iget v9, v7, Lzez;->c:I

    .line 61
    .line 62
    invoke-static {v9}, Lxku;->N(I)I

    .line 63
    .line 64
    .line 65
    move-result v9

    .line 66
    if-nez v9, :cond_1

    .line 67
    .line 68
    move v9, v8

    .line 69
    :cond_1
    invoke-static {v9}, Lgqi;->aj(I)Z

    .line 70
    .line 71
    .line 72
    move-result v9

    .line 73
    if-eqz v9, :cond_2

    .line 74
    .line 75
    sget-object v9, Lyxf;->c:Lyxf;

    .line 76
    .line 77
    goto :goto_1

    .line 78
    :cond_2
    sget-object v9, Lyxf;->b:Lyxf;

    .line 79
    .line 80
    :goto_1
    iget-object v10, v3, Laawz;->b:Laaxe;

    .line 81
    .line 82
    check-cast v10, Lyxe;

    .line 83
    .line 84
    iget v11, v10, Lyxe;->e:I

    .line 85
    .line 86
    invoke-static {v11}, Lyxf;->b(I)Lyxf;

    .line 87
    .line 88
    .line 89
    move-result-object v11

    .line 90
    if-nez v11, :cond_3

    .line 91
    .line 92
    move-object v11, v4

    .line 93
    :cond_3
    if-ne v11, v9, :cond_4

    .line 94
    .line 95
    iget v8, v10, Lyxe;->d:I

    .line 96
    .line 97
    iget v9, v7, Lzez;->b:I

    .line 98
    .line 99
    add-int/2addr v8, v9

    .line 100
    invoke-virtual {v3}, Laawz;->O()V

    .line 101
    .line 102
    .line 103
    iget-object v9, v3, Laawz;->b:Laaxe;

    .line 104
    .line 105
    check-cast v9, Lyxe;

    .line 106
    .line 107
    iget v10, v9, Lyxe;->b:I

    .line 108
    .line 109
    or-int/lit8 v10, v10, 0x2

    .line 110
    .line 111
    iput v10, v9, Lyxe;->b:I

    .line 112
    .line 113
    iput v8, v9, Lyxe;->d:I

    .line 114
    .line 115
    goto :goto_2

    .line 116
    :cond_4
    iget v11, v10, Lyxe;->d:I

    .line 117
    .line 118
    iget v10, v10, Lyxe;->c:I

    .line 119
    .line 120
    sub-int/2addr v11, v10

    .line 121
    if-lez v11, :cond_5

    .line 122
    .line 123
    invoke-virtual {v1, v3}, Laawz;->cd(Laawz;)V

    .line 124
    .line 125
    .line 126
    :cond_5
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 127
    .line 128
    .line 129
    move-result-object v3

    .line 130
    invoke-virtual {v3}, Laawz;->O()V

    .line 131
    .line 132
    .line 133
    iget-object v10, v3, Laawz;->b:Laaxe;

    .line 134
    .line 135
    check-cast v10, Lyxe;

    .line 136
    .line 137
    iget v9, v9, Lyxf;->d:I

    .line 138
    .line 139
    iput v9, v10, Lyxe;->e:I

    .line 140
    .line 141
    iget v9, v10, Lyxe;->b:I

    .line 142
    .line 143
    or-int/lit8 v9, v9, 0x4

    .line 144
    .line 145
    iput v9, v10, Lyxe;->b:I

    .line 146
    .line 147
    invoke-virtual {v3}, Laawz;->O()V

    .line 148
    .line 149
    .line 150
    iget-object v9, v3, Laawz;->b:Laaxe;

    .line 151
    .line 152
    check-cast v9, Lyxe;

    .line 153
    .line 154
    iget v10, v9, Lyxe;->b:I

    .line 155
    .line 156
    or-int/2addr v10, v8

    .line 157
    iput v10, v9, Lyxe;->b:I

    .line 158
    .line 159
    iput v6, v9, Lyxe;->c:I

    .line 160
    .line 161
    iget v8, v7, Lzez;->b:I

    .line 162
    .line 163
    add-int/2addr v8, v6

    .line 164
    invoke-virtual {v3}, Laawz;->O()V

    .line 165
    .line 166
    .line 167
    iget-object v9, v3, Laawz;->b:Laaxe;

    .line 168
    .line 169
    check-cast v9, Lyxe;

    .line 170
    .line 171
    iget v10, v9, Lyxe;->b:I

    .line 172
    .line 173
    or-int/lit8 v10, v10, 0x2

    .line 174
    .line 175
    iput v10, v9, Lyxe;->b:I

    .line 176
    .line 177
    iput v8, v9, Lyxe;->d:I

    .line 178
    .line 179
    :goto_2
    iget v7, v7, Lzez;->b:I

    .line 180
    .line 181
    add-int/2addr v6, v7

    .line 182
    add-int/lit8 v5, v5, 0x1

    .line 183
    .line 184
    goto/16 :goto_0

    .line 185
    .line 186
    :cond_6
    iget-object v0, v3, Laawz;->b:Laaxe;

    .line 187
    .line 188
    check-cast v0, Lyxe;

    .line 189
    .line 190
    iget v2, v0, Lyxe;->d:I

    .line 191
    .line 192
    iget v0, v0, Lyxe;->c:I

    .line 193
    .line 194
    sub-int/2addr v2, v0

    .line 195
    if-lez v2, :cond_7

    .line 196
    .line 197
    invoke-virtual {v1, v3}, Laawz;->cd(Laawz;)V

    .line 198
    .line 199
    .line 200
    :cond_7
    invoke-virtual {v1}, Laawz;->O()V

    .line 201
    .line 202
    .line 203
    iget-object v0, v1, Laawz;->b:Laaxe;

    .line 204
    .line 205
    check-cast v0, Lyxd;

    .line 206
    .line 207
    iget v2, v0, Lyxd;->b:I

    .line 208
    .line 209
    or-int/2addr v2, v8

    .line 210
    iput v2, v0, Lyxd;->b:I

    .line 211
    .line 212
    iput v6, v0, Lyxd;->c:I

    .line 213
    .line 214
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 215
    .line 216
    .line 217
    move-result-object v0

    .line 218
    check-cast v0, Lyxd;

    .line 219
    .line 220
    return-object v0
.end method

.method public static final u()Lyxf;
    .locals 7

    .line 1
    invoke-static {}, Lgqi;->ai()Lzfa;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    sget-object v0, Lyxf;->a:Lyxf;

    .line 8
    .line 9
    goto :goto_1

    .line 10
    :cond_0
    iget-object v1, v0, Lzfa;->b:Laaxu;

    .line 11
    .line 12
    invoke-interface {v1}, Laaxu;->size()I

    .line 13
    .line 14
    .line 15
    move-result v1

    .line 16
    const/4 v2, 0x0

    .line 17
    move v3, v2

    .line 18
    move v4, v3

    .line 19
    :goto_0
    if-ge v2, v1, :cond_3

    .line 20
    .line 21
    iget-object v5, v0, Lzfa;->b:Laaxu;

    .line 22
    .line 23
    invoke-interface {v5, v2}, Laaxu;->get(I)Ljava/lang/Object;

    .line 24
    .line 25
    .line 26
    move-result-object v5

    .line 27
    check-cast v5, Lzez;

    .line 28
    .line 29
    iget v6, v5, Lzez;->b:I

    .line 30
    .line 31
    iget v5, v5, Lzez;->c:I

    .line 32
    .line 33
    invoke-static {v5}, Lxku;->N(I)I

    .line 34
    .line 35
    .line 36
    move-result v5

    .line 37
    if-nez v5, :cond_1

    .line 38
    .line 39
    const/4 v5, 0x1

    .line 40
    :cond_1
    add-int/2addr v3, v6

    .line 41
    invoke-static {v5}, Lgqi;->aj(I)Z

    .line 42
    .line 43
    .line 44
    move-result v5

    .line 45
    if-eqz v5, :cond_2

    .line 46
    .line 47
    add-int/2addr v4, v6

    .line 48
    :cond_2
    add-int/lit8 v2, v2, 0x1

    .line 49
    .line 50
    goto :goto_0

    .line 51
    :cond_3
    sub-int/2addr v3, v4

    .line 52
    if-le v4, v3, :cond_4

    .line 53
    .line 54
    sget-object v0, Lyxf;->c:Lyxf;

    .line 55
    .line 56
    goto :goto_1

    .line 57
    :cond_4
    sget-object v0, Lyxf;->b:Lyxf;

    .line 58
    .line 59
    :goto_1
    return-object v0
.end method

.method public static v(Ljava/lang/String;)[Ljava/lang/String;
    .locals 5

    .line 1
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x0

    .line 6
    invoke-virtual {p0, v1, v0}, Ljava/lang/String;->codePointCount(II)I

    .line 7
    .line 8
    .line 9
    move-result v0

    .line 10
    invoke-static {v0}, Lwcs;->ab(I)Ljava/util/ArrayList;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    .line 15
    .line 16
    .line 17
    move-result v2

    .line 18
    :goto_0
    if-ge v1, v2, :cond_1

    .line 19
    .line 20
    invoke-virtual {p0, v1}, Ljava/lang/String;->codePointAt(I)I

    .line 21
    .line 22
    .line 23
    move-result v3

    .line 24
    const/16 v4, 0x61

    .line 25
    .line 26
    if-lt v3, v4, :cond_0

    .line 27
    .line 28
    const/16 v4, 0x7a

    .line 29
    .line 30
    if-gt v3, v4, :cond_0

    .line 31
    .line 32
    invoke-static {v3}, Ljava/lang/Character;->toChars(I)[C

    .line 33
    .line 34
    .line 35
    move-result-object v4

    .line 36
    invoke-static {v4}, Ljava/lang/String;->valueOf([C)Ljava/lang/String;

    .line 37
    .line 38
    .line 39
    move-result-object v4

    .line 40
    invoke-virtual {v4}, Ljava/lang/String;->intern()Ljava/lang/String;

    .line 41
    .line 42
    .line 43
    move-result-object v4

    .line 44
    invoke-interface {v0, v4}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 45
    .line 46
    .line 47
    :cond_0
    invoke-static {v3}, Ljava/lang/Character;->charCount(I)I

    .line 48
    .line 49
    .line 50
    move-result v3

    .line 51
    add-int/2addr v1, v3

    .line 52
    goto :goto_0

    .line 53
    :cond_1
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 54
    .line 55
    .line 56
    move-result p0

    .line 57
    new-array p0, p0, [Ljava/lang/String;

    .line 58
    .line 59
    invoke-interface {v0, p0}, Ljava/util/List;->toArray([Ljava/lang/Object;)[Ljava/lang/Object;

    .line 60
    .line 61
    .line 62
    move-result-object p0

    .line 63
    check-cast p0, [Ljava/lang/String;

    .line 64
    .line 65
    return-object p0
.end method

.method public static synthetic w(I)Ljava/lang/String;
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eq p0, v0, :cond_1

    .line 3
    .line 4
    const/4 v0, 0x2

    .line 5
    if-eq p0, v0, :cond_0

    .line 6
    .line 7
    const-string p0, "DOWNLOAD"

    .line 8
    .line 9
    goto :goto_0

    .line 10
    :cond_0
    const-string p0, "OEM"

    .line 11
    .line 12
    goto :goto_0

    .line 13
    :cond_1
    const-string p0, "APK"

    .line 14
    .line 15
    :goto_0
    return-object p0
.end method

.method public static x()[I
    .locals 4

    .line 1
    const/4 v0, 0x3

    .line 2
    const/4 v1, 0x4

    .line 3
    const/4 v2, 0x1

    .line 4
    const/4 v3, 0x2

    .line 5
    filled-new-array {v2, v3, v0, v1}, [I

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    return-object v0
.end method

.method public static y(Lcom/google/android/libraries/inputmethod/metadata/ImeDef;)Z
    .locals 1

    .line 1
    if-eqz p0, :cond_0

    .line 2
    .line 3
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->d:Ljava/lang/String;

    .line 4
    .line 5
    const-string v0, "HybridHandwritingImeWrapper"

    .line 6
    .line 7
    invoke-virtual {p0, v0}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    if-eqz p0, :cond_0

    .line 12
    .line 13
    const/4 p0, 0x1

    .line 14
    goto :goto_0

    .line 15
    :cond_0
    const/4 p0, 0x0

    .line 16
    :goto_0
    return p0
.end method

.method public static final z(II)I
    .locals 4

    .line 1
    const/4 v0, 0x2

    .line 2
    if-eq p1, v0, :cond_0

    .line 3
    .line 4
    sget-object p0, Lcom/google/android/apps/inputmethod/libs/handwriting/ime/NlHandwritingIme;->u:Lxhg;

    .line 5
    .line 6
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    check-cast p0, Lxhd;

    .line 11
    .line 12
    const/16 v0, 0x137

    .line 13
    .line 14
    const-string v1, "NlHandwritingIme.java"

    .line 15
    .line 16
    const-string v2, "com/google/android/apps/inputmethod/libs/handwriting/ime/NlHandwritingIme$PredictionInContext"

    .line 17
    .line 18
    const-string v3, "getComposingLengthAfterCursor"

    .line 19
    .line 20
    invoke-interface {p0, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    check-cast p0, Lxhd;

    .line 25
    .line 26
    add-int/lit8 p1, p1, -0x1

    .line 27
    .line 28
    const-string v0, "getComposingLengthAfterCursor: there was no successful decode call, current code: %s"

    .line 29
    .line 30
    invoke-interface {p0, v0, p1}, Lxhd;->u(Ljava/lang/String;I)V

    .line 31
    .line 32
    .line 33
    const/4 p0, 0x0

    .line 34
    :cond_0
    return p0
.end method


# virtual methods
.method public final l(Landroid/content/Context;Lacvx;)Ljava/lang/Object;
    .locals 4

    .line 1
    instance-of v0, p2, Lgwh;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p2

    .line 6
    check-cast v0, Lgwh;

    .line 7
    .line 8
    iget v1, v0, Lgwh;->b:I

    .line 9
    .line 10
    const/high16 v2, -0x80000000

    .line 11
    .line 12
    and-int v3, v1, v2

    .line 13
    .line 14
    if-eqz v3, :cond_0

    .line 15
    .line 16
    sub-int/2addr v1, v2

    .line 17
    iput v1, v0, Lgwh;->b:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Lgwh;

    .line 21
    .line 22
    invoke-direct {v0, p0, p2}, Lgwh;-><init>(Lgqi;Lacvx;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    iget-object p0, v0, Lgwh;->a:Ljava/lang/Object;

    .line 26
    .line 27
    sget-object p2, Lacwf;->a:Lacwf;

    .line 28
    .line 29
    iget v1, v0, Lgwh;->b:I

    .line 30
    .line 31
    const/4 v2, 0x1

    .line 32
    if-eqz v1, :cond_2

    .line 33
    .line 34
    if-ne v1, v2, :cond_1

    .line 35
    .line 36
    invoke-static {p0}, Lacsp;->P(Ljava/lang/Object;)V

    .line 37
    .line 38
    .line 39
    goto :goto_1

    .line 40
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 41
    .line 42
    const-string p1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 43
    .line 44
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 45
    .line 46
    .line 47
    throw p0

    .line 48
    :cond_2
    invoke-static {p0}, Lacsp;->P(Ljava/lang/Object;)V

    .line 49
    .line 50
    .line 51
    new-instance p0, Lcvz;

    .line 52
    .line 53
    const-class v1, Lcom/google/android/apps/inputmethod/libs/expression/image/storage/ImageFileCleanupWorker;

    .line 54
    .line 55
    invoke-direct {p0, v1}, Lcwk;-><init>(Ljava/lang/Class;)V

    .line 56
    .line 57
    .line 58
    const-string v1, "image-file-cleanup"

    .line 59
    .line 60
    invoke-virtual {p0, v1}, Lcwk;->b(Ljava/lang/String;)V

    .line 61
    .line 62
    .line 63
    invoke-virtual {p0, v1}, Lcwk;->f(Ljava/lang/String;)V

    .line 64
    .line 65
    .line 66
    invoke-virtual {p0}, Lcwk;->g()Lluk;

    .line 67
    .line 68
    .line 69
    move-result-object p0

    .line 70
    invoke-static {p1}, Ltsp;->g(Landroid/content/Context;)Ltsi;

    .line 71
    .line 72
    .line 73
    move-result-object p1

    .line 74
    invoke-interface {p1, v1, v2, p0}, Ltsi;->c(Ljava/lang/String;ILluk;)Lycb;

    .line 75
    .line 76
    .line 77
    move-result-object p0

    .line 78
    iput v2, v0, Lgwh;->b:I

    .line 79
    .line 80
    invoke-static {p0, v0}, Lacyz;->q(Lycb;Lacvx;)Ljava/lang/Object;

    .line 81
    .line 82
    .line 83
    move-result-object p0

    .line 84
    if-eq p0, p2, :cond_3

    .line 85
    .line 86
    :goto_1
    const-string p1, "await(...)"

    .line 87
    .line 88
    invoke-static {p0, p1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 89
    .line 90
    .line 91
    move-object p2, p0

    .line 92
    :cond_3
    return-object p2
.end method
