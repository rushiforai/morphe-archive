.class public final Lhnq;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lpnk;


# static fields
.field private static final f:Lxhg;


# instance fields
.field a:Lhnp;

.field public b:Lhor;

.field public c:Lbig;

.field d:Lcom/google/android/apps/inputmethod/libs/japanese/keyboard/widget/MonolithicCandidatesRecyclerView;

.field public e:Ljava/lang/Integer;

.field private g:Landroid/view/View$OnLayoutChangeListener;

.field private final h:Lacjv;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/japanese/keyboard/JapaneseBodyViewController"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lhnq;->f:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Lacjv;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    invoke-static {}, Lhnp;->a()Lhno;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    invoke-virtual {v0}, Lhno;->a()Lhnp;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    iput-object v0, p0, Lhnq;->a:Lhnp;

    .line 13
    .line 14
    const/4 v0, 0x0

    .line 15
    iput-object v0, p0, Lhnq;->e:Ljava/lang/Integer;

    .line 16
    .line 17
    iput-object p1, p0, Lhnq;->h:Lacjv;

    .line 18
    .line 19
    return-void
.end method


# virtual methods
.method public final a(Z)I
    .locals 2

    .line 1
    const/4 v0, 0x0

    .line 2
    if-nez p1, :cond_2

    .line 3
    .line 4
    iget-object p1, p0, Lhnq;->b:Lhor;

    .line 5
    .line 6
    if-eqz p1, :cond_0

    .line 7
    .line 8
    invoke-virtual {p1}, Lhor;->l()V

    .line 9
    .line 10
    .line 11
    :cond_0
    iget-object p1, p0, Lhnq;->c:Lbig;

    .line 12
    .line 13
    if-eqz p1, :cond_1

    .line 14
    .line 15
    const/4 v1, 0x0

    .line 16
    invoke-virtual {p1, v1}, Lbig;->q(F)V

    .line 17
    .line 18
    .line 19
    :cond_1
    iget-object p1, p0, Lhnq;->a:Lhnp;

    .line 20
    .line 21
    new-instance v1, Lhno;

    .line 22
    .line 23
    invoke-direct {v1, p1}, Lhno;-><init>(Lhnp;)V

    .line 24
    .line 25
    .line 26
    invoke-virtual {v1, v0}, Lhno;->b(Z)V

    .line 27
    .line 28
    .line 29
    invoke-virtual {v1}, Lhno;->a()Lhnp;

    .line 30
    .line 31
    .line 32
    move-result-object p1

    .line 33
    invoke-virtual {p0, p1}, Lhnq;->c(Lhnp;)V

    .line 34
    .line 35
    .line 36
    :cond_2
    return v0
.end method

.method public final b(Ljava/util/List;Lozm;Z)V
    .locals 0

    .line 1
    iget-object p3, p0, Lhnq;->b:Lhor;

    .line 2
    .line 3
    if-eqz p3, :cond_0

    .line 4
    .line 5
    invoke-virtual {p3}, Lhor;->l()V

    .line 6
    .line 7
    .line 8
    iget-object p3, p0, Lhnq;->b:Lhor;

    .line 9
    .line 10
    invoke-virtual {p3, p1}, Lhor;->k(Ljava/util/List;)V

    .line 11
    .line 12
    .line 13
    iget-object p0, p0, Lhnq;->b:Lhor;

    .line 14
    .line 15
    invoke-virtual {p0, p2}, Lhor;->x(Lozm;)Z

    .line 16
    .line 17
    .line 18
    :cond_0
    return-void
.end method

.method public final c(Lhnp;)V
    .locals 4

    .line 1
    iget-object v0, p0, Lhnq;->a:Lhnp;

    .line 2
    .line 3
    invoke-virtual {p1, v0}, Lhnp;->r(Ljava/lang/Object;)Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-nez v0, :cond_1

    .line 8
    .line 9
    iget-object v0, p0, Lhnq;->a:Lhnp;

    .line 10
    .line 11
    iput-object p1, p0, Lhnq;->a:Lhnp;

    .line 12
    .line 13
    iget-object p0, p0, Lhnq;->h:Lacjv;

    .line 14
    .line 15
    invoke-virtual {v0, p1}, Lhnp;->r(Ljava/lang/Object;)Z

    .line 16
    .line 17
    .line 18
    move-result v1

    .line 19
    if-nez v1, :cond_1

    .line 20
    .line 21
    iget-object p0, p0, Lacjv;->a:Ljava/lang/Object;

    .line 22
    .line 23
    iget-boolean v0, v0, Lhnp;->a:Z

    .line 24
    .line 25
    iget-boolean p1, p1, Lhnp;->a:Z

    .line 26
    .line 27
    if-eq v0, p1, :cond_0

    .line 28
    .line 29
    move-object v1, p0

    .line 30
    check-cast v1, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;

    .line 31
    .line 32
    const-wide/16 v2, 0x200

    .line 33
    .line 34
    invoke-virtual {v1, v2, v3, p1}, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->eE(JZ)V

    .line 35
    .line 36
    .line 37
    :cond_0
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/japanese/keyboard/JapanesePrimeKeyboard;

    .line 38
    .line 39
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/libs/japanese/keyboard/JapanesePrimeKeyboard;->a:Lhob;

    .line 40
    .line 41
    if-eqz p0, :cond_1

    .line 42
    .line 43
    if-eq v0, p1, :cond_1

    .line 44
    .line 45
    iget-object p0, p0, Lhob;->c:Lcom/google/android/apps/inputmethod/libs/japanese/keyboard/widget/DragDetectionLayer;

    .line 46
    .line 47
    if-eqz p0, :cond_1

    .line 48
    .line 49
    const/4 p1, -0x1

    .line 50
    iput p1, p0, Lcom/google/android/apps/inputmethod/libs/japanese/keyboard/widget/DragDetectionLayer;->a:I

    .line 51
    .line 52
    :cond_1
    return-void
.end method

.method public final synthetic close()V
    .locals 0

    .line 1
    return-void
.end method

.method public final e(JJ)V
    .locals 4

    .line 1
    xor-long/2addr p1, p3

    .line 2
    const-wide/16 v0, 0x200

    .line 3
    .line 4
    and-long/2addr p1, v0

    .line 5
    const-wide/16 v2, 0x0

    .line 6
    .line 7
    cmp-long p1, p1, v2

    .line 8
    .line 9
    if-eqz p1, :cond_3

    .line 10
    .line 11
    and-long/2addr p3, v0

    .line 12
    cmp-long p1, p3, v2

    .line 13
    .line 14
    if-eqz p1, :cond_0

    .line 15
    .line 16
    const/4 p1, 0x1

    .line 17
    goto :goto_0

    .line 18
    :cond_0
    const/4 p1, 0x0

    .line 19
    :goto_0
    iget-object p2, p0, Lhnq;->c:Lbig;

    .line 20
    .line 21
    if-eqz p2, :cond_2

    .line 22
    .line 23
    if-eqz p1, :cond_1

    .line 24
    .line 25
    invoke-virtual {p2}, Lbig;->v()V

    .line 26
    .line 27
    .line 28
    goto :goto_1

    .line 29
    :cond_1
    const/4 p3, 0x0

    .line 30
    invoke-virtual {p2, p3}, Lbig;->i(F)V

    .line 31
    .line 32
    .line 33
    :cond_2
    :goto_1
    iget-object p2, p0, Lhnq;->a:Lhnp;

    .line 34
    .line 35
    new-instance p3, Lhno;

    .line 36
    .line 37
    invoke-direct {p3, p2}, Lhno;-><init>(Lhnp;)V

    .line 38
    .line 39
    .line 40
    invoke-virtual {p3, p1}, Lhno;->b(Z)V

    .line 41
    .line 42
    .line 43
    invoke-virtual {p3}, Lhno;->a()Lhnp;

    .line 44
    .line 45
    .line 46
    move-result-object p1

    .line 47
    invoke-virtual {p0, p1}, Lhnq;->c(Lhnp;)V

    .line 48
    .line 49
    .line 50
    :cond_3
    return-void
.end method

.method public final eP()V
    .locals 2

    .line 1
    iget-object v0, p0, Lhnq;->b:Lhor;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0}, Lhor;->l()V

    .line 6
    .line 7
    .line 8
    :cond_0
    iget-object v0, p0, Lhnq;->c:Lbig;

    .line 9
    .line 10
    if-eqz v0, :cond_1

    .line 11
    .line 12
    const/4 v1, 0x0

    .line 13
    invoke-virtual {v0, v1}, Lbig;->q(F)V

    .line 14
    .line 15
    .line 16
    :cond_1
    const/4 v0, 0x0

    .line 17
    iput-object v0, p0, Lhnq;->e:Ljava/lang/Integer;

    .line 18
    .line 19
    invoke-static {}, Lhnp;->a()Lhno;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    invoke-virtual {v0}, Lhno;->a()Lhnp;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    invoke-virtual {p0, v0}, Lhnq;->c(Lhnp;)V

    .line 28
    .line 29
    .line 30
    return-void
.end method

.method public final synthetic eT(Lqgi;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic f(Landroid/view/View;Lqgi;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final fb(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;)V
    .locals 6

    .line 1
    iget-object v0, p2, Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;->b:Lqgi;

    .line 2
    .line 3
    sget-object v1, Lqgi;->b:Lqgi;

    .line 4
    .line 5
    if-eq v0, v1, :cond_0

    .line 6
    .line 7
    sget-object p0, Lhnq;->f:Lxhg;

    .line 8
    .line 9
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    check-cast p0, Lxhd;

    .line 14
    .line 15
    const/16 p1, 0x7c

    .line 16
    .line 17
    const-string p2, "JapaneseBodyViewController.java"

    .line 18
    .line 19
    const-string v1, "com/google/android/apps/inputmethod/libs/japanese/keyboard/JapaneseBodyViewController"

    .line 20
    .line 21
    const-string v2, "onKeyboardViewCreated"

    .line 22
    .line 23
    invoke-interface {p0, v1, v2, p1, p2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    check-cast p0, Lxhd;

    .line 28
    .line 29
    const-string p1, "Unexpected keyboard type (%s)"

    .line 30
    .line 31
    invoke-interface {p0, p1, v0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 32
    .line 33
    .line 34
    goto :goto_0

    .line 35
    :cond_0
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->getContext()Landroid/content/Context;

    .line 36
    .line 37
    .line 38
    const v0, 0x7f0b041a

    .line 39
    .line 40
    .line 41
    invoke-virtual {p1, v0}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->findViewById(I)Landroid/view/View;

    .line 42
    .line 43
    .line 44
    move-result-object v0

    .line 45
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/japanese/keyboard/widget/MonolithicCandidatesRecyclerView;

    .line 46
    .line 47
    iput-object v0, p0, Lhnq;->d:Lcom/google/android/apps/inputmethod/libs/japanese/keyboard/widget/MonolithicCandidatesRecyclerView;

    .line 48
    .line 49
    if-eqz v0, :cond_1

    .line 50
    .line 51
    new-instance v1, Lhor;

    .line 52
    .line 53
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->getContext()Landroid/content/Context;

    .line 54
    .line 55
    .line 56
    move-result-object v2

    .line 57
    iget v3, v0, Lcom/google/android/apps/inputmethod/libs/japanese/keyboard/widget/MonolithicCandidatesRecyclerView;->ac:F

    .line 58
    .line 59
    iget v4, v0, Lcom/google/android/apps/inputmethod/libs/japanese/keyboard/widget/MonolithicCandidatesRecyclerView;->ab:I

    .line 60
    .line 61
    int-to-float v4, v4

    .line 62
    mul-float/2addr v4, v3

    .line 63
    iget v3, v0, Lcom/google/android/apps/inputmethod/libs/japanese/keyboard/widget/MonolithicCandidatesRecyclerView;->ad:I

    .line 64
    .line 65
    iget-object v5, v0, Lcom/google/android/apps/inputmethod/libs/japanese/keyboard/widget/MonolithicCandidatesRecyclerView;->ae:Ltol;

    .line 66
    .line 67
    float-to-int v4, v4

    .line 68
    invoke-direct {v1, v2, v5, v3, v4}, Lhor;-><init>(Landroid/content/Context;Ltol;II)V

    .line 69
    .line 70
    .line 71
    iput-object v1, p0, Lhnq;->b:Lhor;

    .line 72
    .line 73
    invoke-virtual {v0, v1}, Landroid/support/v7/widget/RecyclerView;->af(Ljx;)V

    .line 74
    .line 75
    .line 76
    new-instance v1, Lhnn;

    .line 77
    .line 78
    invoke-direct {v1, p0}, Lhnn;-><init>(Lhnq;)V

    .line 79
    .line 80
    .line 81
    invoke-virtual {v0, v1}, Landroid/support/v7/widget/RecyclerView;->ai(Lkd;)V

    .line 82
    .line 83
    .line 84
    const/4 v1, 0x0

    .line 85
    invoke-virtual {v0, v1}, Landroid/support/v7/widget/RecyclerView;->ag(Lka;)V

    .line 86
    .line 87
    .line 88
    new-instance v1, Lfbq;

    .line 89
    .line 90
    const/4 v2, 0x5

    .line 91
    invoke-direct {v1, p0, v2}, Lfbq;-><init>(Ljava/lang/Object;I)V

    .line 92
    .line 93
    .line 94
    iput-object v1, p0, Lhnq;->g:Landroid/view/View$OnLayoutChangeListener;

    .line 95
    .line 96
    invoke-virtual {v0, v1}, Lcom/google/android/apps/inputmethod/libs/japanese/keyboard/widget/MonolithicCandidatesRecyclerView;->addOnLayoutChangeListener(Landroid/view/View$OnLayoutChangeListener;)V

    .line 97
    .line 98
    .line 99
    :cond_1
    const v0, 0x7f0b041b

    .line 100
    .line 101
    .line 102
    invoke-virtual {p1, v0}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->findViewById(I)Landroid/view/View;

    .line 103
    .line 104
    .line 105
    move-result-object p1

    .line 106
    check-cast p1, Lbig;

    .line 107
    .line 108
    iput-object p1, p0, Lhnq;->c:Lbig;

    .line 109
    .line 110
    :try_start_0
    iget-object p1, p0, Lhnq;->b:Lhor;

    .line 111
    .line 112
    invoke-static {p1}, Lskj;->d(Ljava/lang/Object;)Z

    .line 113
    .line 114
    .line 115
    iget-object p1, p0, Lhnq;->c:Lbig;

    .line 116
    .line 117
    invoke-static {p1}, Lskj;->d(Ljava/lang/Object;)Z

    .line 118
    .line 119
    .line 120
    iget-object p0, p0, Lhnq;->d:Lcom/google/android/apps/inputmethod/libs/japanese/keyboard/widget/MonolithicCandidatesRecyclerView;

    .line 121
    .line 122
    invoke-static {p0}, Lskj;->d(Ljava/lang/Object;)Z
    :try_end_0
    .catch Ljava/lang/IllegalStateException; {:try_start_0 .. :try_end_0} :catch_0

    .line 123
    .line 124
    .line 125
    :goto_0
    return-void

    .line 126
    :catch_0
    move-exception p0

    .line 127
    new-instance p1, Ljava/lang/IllegalStateException;

    .line 128
    .line 129
    invoke-virtual {p2}, Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;->toString()Ljava/lang/String;

    .line 130
    .line 131
    .line 132
    move-result-object p2

    .line 133
    invoke-direct {p1, p2, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 134
    .line 135
    .line 136
    throw p1
.end method

.method public final fc(Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;)V
    .locals 4

    .line 1
    iget-object p1, p1, Lcom/google/android/libraries/inputmethod/metadata/KeyboardViewDef;->b:Lqgi;

    .line 2
    .line 3
    sget-object v0, Lqgi;->b:Lqgi;

    .line 4
    .line 5
    if-eq p1, v0, :cond_0

    .line 6
    .line 7
    sget-object p0, Lhnq;->f:Lxhg;

    .line 8
    .line 9
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    check-cast p0, Lxhd;

    .line 14
    .line 15
    const/16 v0, 0xc5

    .line 16
    .line 17
    const-string v1, "JapaneseBodyViewController.java"

    .line 18
    .line 19
    const-string v2, "com/google/android/apps/inputmethod/libs/japanese/keyboard/JapaneseBodyViewController"

    .line 20
    .line 21
    const-string v3, "onKeyboardViewDiscarded"

    .line 22
    .line 23
    invoke-interface {p0, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    check-cast p0, Lxhd;

    .line 28
    .line 29
    const-string v0, "Unexpected keyboard type (%s)"

    .line 30
    .line 31
    invoke-interface {p0, v0, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 32
    .line 33
    .line 34
    goto :goto_0

    .line 35
    :cond_0
    iget-object p1, p0, Lhnq;->d:Lcom/google/android/apps/inputmethod/libs/japanese/keyboard/widget/MonolithicCandidatesRecyclerView;

    .line 36
    .line 37
    const/4 v0, 0x0

    .line 38
    if-eqz p1, :cond_2

    .line 39
    .line 40
    iget-object v1, p0, Lhnq;->g:Landroid/view/View$OnLayoutChangeListener;

    .line 41
    .line 42
    if-eqz v1, :cond_1

    .line 43
    .line 44
    invoke-virtual {p1, v1}, Lcom/google/android/apps/inputmethod/libs/japanese/keyboard/widget/MonolithicCandidatesRecyclerView;->removeOnLayoutChangeListener(Landroid/view/View$OnLayoutChangeListener;)V

    .line 45
    .line 46
    .line 47
    :cond_1
    iget-object p1, p0, Lhnq;->d:Lcom/google/android/apps/inputmethod/libs/japanese/keyboard/widget/MonolithicCandidatesRecyclerView;

    .line 48
    .line 49
    invoke-virtual {p1, v0}, Landroid/support/v7/widget/RecyclerView;->ai(Lkd;)V

    .line 50
    .line 51
    .line 52
    iget-object p1, p0, Lhnq;->d:Lcom/google/android/apps/inputmethod/libs/japanese/keyboard/widget/MonolithicCandidatesRecyclerView;

    .line 53
    .line 54
    invoke-virtual {p1, v0}, Landroid/support/v7/widget/RecyclerView;->af(Ljx;)V

    .line 55
    .line 56
    .line 57
    :cond_2
    iput-object v0, p0, Lhnq;->b:Lhor;

    .line 58
    .line 59
    iput-object v0, p0, Lhnq;->c:Lbig;

    .line 60
    .line 61
    iput-object v0, p0, Lhnq;->d:Lcom/google/android/apps/inputmethod/libs/japanese/keyboard/widget/MonolithicCandidatesRecyclerView;

    .line 62
    .line 63
    :goto_0
    return-void
.end method

.method public final j(Lojj;)Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final m(Lqgi;)Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final q()V
    .locals 0

    .line 1
    return-void
.end method
