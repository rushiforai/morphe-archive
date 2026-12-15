.class public final Lpsd;
.super Lpux;
.source "PG"

# interfaces
.implements Lpro;
.implements Lprq;


# static fields
.field private static final D:Lxhg;


# instance fields
.field private final E:Lycf;

.field private final F:Lprf;

.field private G:Lycb;

.field private H:Ljava/lang/Runnable;

.field private final I:Lpsk;

.field private J:Z

.field private K:Lpus;

.field private L:Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;

.field private M:Lnzf;

.field private N:Lpsc;

.field private O:Z

.field private P:Z

.field private Q:Z

.field public n:Z

.field public o:Lpqx;

.field public p:Lpjl;

.field public q:Landroid/view/inputmethod/CursorAnchorInfo;

.field public r:Z

.field public s:Z

.field public t:Z

.field public final u:Landroid/view/View$OnLayoutChangeListener;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/keyboardmode/FloatingModeController"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lpsd;->D:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lptv;Loam;)V
    .locals 6

    .line 1
    invoke-direct {p0, p1, p2, p3}, Lpux;-><init>(Landroid/content/Context;Lptv;Loam;)V

    .line 2
    .line 3
    .line 4
    sget-object p3, Lnqi;->b:Lnqi;

    .line 5
    .line 6
    iput-object p3, p0, Lpsd;->E:Lycf;

    .line 7
    .line 8
    sget-object p3, Lybx;->a:Lycb;

    .line 9
    .line 10
    iput-object p3, p0, Lpsd;->G:Lycb;

    .line 11
    .line 12
    const/4 p3, 0x1

    .line 13
    iput-boolean p3, p0, Lpsd;->O:Z

    .line 14
    .line 15
    new-instance v0, Lpsf;

    .line 16
    .line 17
    invoke-direct {v0, p0, p3}, Lpsf;-><init>(Lpsd;I)V

    .line 18
    .line 19
    .line 20
    iput-object v0, p0, Lpsd;->u:Landroid/view/View$OnLayoutChangeListener;

    .line 21
    .line 22
    new-instance v0, Lprf;

    .line 23
    .line 24
    iget-object v4, p2, Lptv;->u:Lqhw;

    .line 25
    .line 26
    invoke-virtual {p2}, Lptv;->N()Lqxf;

    .line 27
    .line 28
    .line 29
    move-result-object v5

    .line 30
    move-object v2, p0

    .line 31
    move-object v3, p0

    .line 32
    move-object v1, p0

    .line 33
    invoke-direct/range {v0 .. v5}, Lprf;-><init>(Lpsd;Lpro;Lprq;Lqhw;Lqxf;)V

    .line 34
    .line 35
    .line 36
    iput-object v0, v1, Lpsd;->F:Lprf;

    .line 37
    .line 38
    invoke-static {p1}, Lpsn;->a(Landroid/content/Context;)Lpso;

    .line 39
    .line 40
    .line 41
    move-result-object p0

    .line 42
    if-eqz p0, :cond_0

    .line 43
    .line 44
    new-instance p1, Lpsk;

    .line 45
    .line 46
    invoke-direct {p1, p0}, Lpsk;-><init>(Lpso;)V

    .line 47
    .line 48
    .line 49
    goto :goto_0

    .line 50
    :cond_0
    const/4 p1, 0x0

    .line 51
    :goto_0
    iput-object p1, v1, Lpsd;->I:Lpsk;

    .line 52
    .line 53
    return-void
.end method

.method public static final ag()I
    .locals 1

    .line 1
    invoke-static {}, Ljava/util/Locale;->getDefault()Ljava/util/Locale;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-static {v0}, Landroid/text/TextUtils;->getLayoutDirectionFromLocale(Ljava/util/Locale;)I

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    return v0
.end method

.method private final am()V
    .locals 2

    .line 1
    iget-object v0, p0, Lpsd;->K:Lpus;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0}, Lpus;->a()V

    .line 6
    .line 7
    .line 8
    iget-object v0, p0, Lpsd;->F:Lprf;

    .line 9
    .line 10
    const/4 v1, 0x0

    .line 11
    invoke-virtual {v0, v1}, Lprf;->e(Lpmq;)V

    .line 12
    .line 13
    .line 14
    iput-object v1, p0, Lpsd;->K:Lpus;

    .line 15
    .line 16
    iput-object v1, p0, Lpsd;->L:Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;

    .line 17
    .line 18
    :cond_0
    return-void
.end method

.method private final an()V
    .locals 2

    .line 1
    iget-object v0, p0, Lpsd;->h:Landroid/view/View;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v1, p0, Lpsd;->u:Landroid/view/View$OnLayoutChangeListener;

    .line 6
    .line 7
    invoke-virtual {v0, v1}, Landroid/view/View;->removeOnLayoutChangeListener(Landroid/view/View$OnLayoutChangeListener;)V

    .line 8
    .line 9
    .line 10
    :cond_0
    iget-object p0, p0, Lpsd;->F:Lprf;

    .line 11
    .line 12
    invoke-virtual {p0}, Lprf;->a()V

    .line 13
    .line 14
    .line 15
    return-void
.end method

.method private final ao()V
    .locals 5

    .line 1
    iget-object v0, p0, Lpsd;->M:Lnzf;

    .line 2
    .line 3
    if-nez v0, :cond_2

    .line 4
    .line 5
    new-instance v0, Lnkc;

    .line 6
    .line 7
    const/4 v1, 0x2

    .line 8
    invoke-direct {v0, p0, v1}, Lnkc;-><init>(Ljava/lang/Object;I)V

    .line 9
    .line 10
    .line 11
    iput-object v0, p0, Lpsd;->M:Lnzf;

    .line 12
    .line 13
    iget-object v0, p0, Lpsd;->l:Lptv;

    .line 14
    .line 15
    iget-object v1, p0, Lpsd;->M:Lnzf;

    .line 16
    .line 17
    invoke-virtual {v0, v1}, Lptv;->b(Lnzf;)V

    .line 18
    .line 19
    .line 20
    iget-object v0, p0, Lpsd;->G:Lycb;

    .line 21
    .line 22
    invoke-interface {v0}, Lycb;->isDone()Z

    .line 23
    .line 24
    .line 25
    move-result v0

    .line 26
    if-nez v0, :cond_0

    .line 27
    .line 28
    iget-object v0, p0, Lpsd;->G:Lycb;

    .line 29
    .line 30
    const/4 v1, 0x0

    .line 31
    invoke-interface {v0, v1}, Lycb;->cancel(Z)Z

    .line 32
    .line 33
    .line 34
    :cond_0
    iget-object v0, p0, Lpsd;->H:Ljava/lang/Runnable;

    .line 35
    .line 36
    if-nez v0, :cond_1

    .line 37
    .line 38
    new-instance v0, Lpog;

    .line 39
    .line 40
    const/16 v1, 0xf

    .line 41
    .line 42
    invoke-direct {v0, p0, v1}, Lpog;-><init>(Ljava/lang/Object;I)V

    .line 43
    .line 44
    .line 45
    iput-object v0, p0, Lpsd;->H:Ljava/lang/Runnable;

    .line 46
    .line 47
    :cond_1
    iget-object v0, p0, Lpsd;->E:Lycf;

    .line 48
    .line 49
    iget-object v1, p0, Lpsd;->H:Ljava/lang/Runnable;

    .line 50
    .line 51
    const-wide/16 v2, 0x320

    .line 52
    .line 53
    sget-object v4, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 54
    .line 55
    invoke-interface {v0, v1, v2, v3, v4}, Lycf;->a(Ljava/lang/Runnable;JLjava/util/concurrent/TimeUnit;)Lycd;

    .line 56
    .line 57
    .line 58
    move-result-object v0

    .line 59
    iput-object v0, p0, Lpsd;->G:Lycb;

    .line 60
    .line 61
    :cond_2
    return-void
.end method

.method private final ap()V
    .locals 4

    .line 1
    new-instance v0, Lqey;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const v2, 0x7fffffff

    .line 5
    .line 6
    .line 7
    const/16 v3, -0x27cf

    .line 8
    .line 9
    invoke-direct {v0, v3, v1, v1, v2}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 10
    .line 11
    .line 12
    invoke-static {v0}, Lojj;->d(Lqey;)Lojj;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    iget-object v1, p0, Lpsd;->l:Lptv;

    .line 17
    .line 18
    invoke-virtual {v1, v0}, Lptv;->P(Lojj;)V

    .line 19
    .line 20
    .line 21
    invoke-direct {p0}, Lpsd;->aq()V

    .line 22
    .line 23
    .line 24
    return-void
.end method

.method private final aq()V
    .locals 3

    .line 1
    iget-object p0, p0, Lpsd;->L:Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;

    .line 2
    .line 3
    if-eqz p0, :cond_2

    .line 4
    .line 5
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;->b:Landroid/view/View;

    .line 6
    .line 7
    const/4 v1, 0x0

    .line 8
    if-eqz v0, :cond_0

    .line 9
    .line 10
    invoke-virtual {v0}, Landroid/view/View;->getVisibility()I

    .line 11
    .line 12
    .line 13
    move-result v0

    .line 14
    if-nez v0, :cond_0

    .line 15
    .line 16
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;->b:Landroid/view/View;

    .line 17
    .line 18
    invoke-virtual {v0}, Landroid/view/View;->getHeight()I

    .line 19
    .line 20
    .line 21
    move-result v0

    .line 22
    if-lez v0, :cond_0

    .line 23
    .line 24
    const/4 v0, 0x1

    .line 25
    goto :goto_0

    .line 26
    :cond_0
    move v0, v1

    .line 27
    :goto_0
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;->getVisibility()I

    .line 28
    .line 29
    .line 30
    move-result v2

    .line 31
    if-nez v2, :cond_1

    .line 32
    .line 33
    if-eqz v0, :cond_1

    .line 34
    .line 35
    const/16 v1, 0x8

    .line 36
    .line 37
    :cond_1
    invoke-virtual {p0, v1}, Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;->o(I)V

    .line 38
    .line 39
    .line 40
    :cond_2
    return-void
.end method

.method private final ar(Z)V
    .locals 0

    .line 1
    iput-boolean p1, p0, Lpsd;->n:Z

    .line 2
    .line 3
    iget-object p0, p0, Lpsd;->p:Lpjl;

    .line 4
    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    invoke-interface {p0, p1}, Lpjl;->e(Z)V

    .line 8
    .line 9
    .line 10
    :cond_0
    return-void
.end method

.method private final as()V
    .locals 5

    .line 1
    iget-object v0, p0, Lpsd;->x:Lptl;

    .line 2
    .line 3
    if-eqz v0, :cond_3

    .line 4
    .line 5
    invoke-virtual {v0}, Lptl;->h()I

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    iget-object v1, p0, Lpsd;->x:Lptl;

    .line 10
    .line 11
    invoke-virtual {v1}, Lptl;->l()I

    .line 12
    .line 13
    .line 14
    move-result v1

    .line 15
    const/4 v2, 0x1

    .line 16
    const/4 v3, 0x0

    .line 17
    if-eq v0, v1, :cond_0

    .line 18
    .line 19
    move v0, v2

    .line 20
    goto :goto_0

    .line 21
    :cond_0
    move v0, v3

    .line 22
    :goto_0
    iput-boolean v0, p0, Lpsd;->P:Z

    .line 23
    .line 24
    iget-object v1, p0, Lpsd;->x:Lptl;

    .line 25
    .line 26
    invoke-virtual {v1}, Lptl;->b()F

    .line 27
    .line 28
    .line 29
    move-result v1

    .line 30
    iget-object v4, p0, Lpsd;->x:Lptl;

    .line 31
    .line 32
    invoke-virtual {v4}, Lptl;->c()F

    .line 33
    .line 34
    .line 35
    move-result v4

    .line 36
    invoke-static {v1, v4}, Ljava/lang/Float;->compare(FF)I

    .line 37
    .line 38
    .line 39
    move-result v1

    .line 40
    if-eqz v1, :cond_1

    .line 41
    .line 42
    move v1, v2

    .line 43
    goto :goto_1

    .line 44
    :cond_1
    move v1, v3

    .line 45
    :goto_1
    or-int/2addr v0, v1

    .line 46
    iput-boolean v0, p0, Lpsd;->P:Z

    .line 47
    .line 48
    iget-object v1, p0, Lpsd;->x:Lptl;

    .line 49
    .line 50
    invoke-virtual {v1}, Lptl;->a()F

    .line 51
    .line 52
    .line 53
    move-result v1

    .line 54
    const/high16 v4, 0x3f800000    # 1.0f

    .line 55
    .line 56
    invoke-static {v1, v4}, Ljava/lang/Float;->compare(FF)I

    .line 57
    .line 58
    .line 59
    move-result v1

    .line 60
    if-nez v1, :cond_2

    .line 61
    .line 62
    move v2, v3

    .line 63
    :cond_2
    or-int/2addr v0, v2

    .line 64
    iput-boolean v0, p0, Lpsd;->P:Z

    .line 65
    .line 66
    :cond_3
    return-void
.end method

.method private final at()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lpsd;->l:Lptv;

    .line 2
    .line 3
    invoke-virtual {p0}, Lptv;->I()Landroid/content/Context;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    invoke-static {p0}, Lrom;->j(Landroid/content/Context;)Lrom;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    invoke-virtual {p0}, Lrom;->n()Z

    .line 12
    .line 13
    .line 14
    move-result p0

    .line 15
    return p0
.end method

.method private final au()Z
    .locals 2

    .line 1
    iget-object p0, p0, Lpsd;->h:Landroid/view/View;

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    if-eqz p0, :cond_0

    .line 5
    .line 6
    sget-object v1, Lboz;->a:[I

    .line 7
    .line 8
    invoke-static {p0}, Lboq;->a(Landroid/view/View;)Lbqj;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    if-eqz p0, :cond_0

    .line 13
    .line 14
    const/16 v1, 0x40

    .line 15
    .line 16
    invoke-virtual {p0, v1}, Lbqj;->f(I)Lbkz;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    iget p0, p0, Lbkz;->e:I

    .line 21
    .line 22
    if-lez p0, :cond_0

    .line 23
    .line 24
    const/4 v0, 0x1

    .line 25
    :cond_0
    return v0
.end method


# virtual methods
.method public final A()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final B()Z
    .locals 0

    .line 1
    iget-boolean p0, p0, Lpsd;->Q:Z

    .line 2
    .line 3
    return p0
.end method

.method public final C(Lpnt;)F
    .locals 5

    .line 1
    iget-object v0, p0, Lpsd;->p:Lpjl;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    invoke-interface {v0}, Lpjl;->g()Z

    .line 7
    .line 8
    .line 9
    move-result v2

    .line 10
    if-eqz v2, :cond_0

    .line 11
    .line 12
    const/4 v2, 0x1

    .line 13
    goto :goto_0

    .line 14
    :cond_0
    move v2, v1

    .line 15
    :goto_0
    if-eqz v2, :cond_1

    .line 16
    .line 17
    invoke-interface {v0}, Lpjl;->a()F

    .line 18
    .line 19
    .line 20
    move-result v0

    .line 21
    goto :goto_1

    .line 22
    :cond_1
    iget-object v0, p0, Lpsd;->x:Lptl;

    .line 23
    .line 24
    if-eqz v0, :cond_2

    .line 25
    .line 26
    invoke-virtual {v0}, Lptl;->b()F

    .line 27
    .line 28
    .line 29
    move-result v0

    .line 30
    goto :goto_1

    .line 31
    :cond_2
    const/high16 v0, 0x3f800000    # 1.0f

    .line 32
    .line 33
    :goto_1
    float-to-double v3, v0

    .line 34
    invoke-static {v3, v4}, Ljava/lang/Math;->sqrt(D)D

    .line 35
    .line 36
    .line 37
    move-result-wide v3

    .line 38
    double-to-float v3, v3

    .line 39
    sget-object v4, Lqgi;->b:Lqgi;

    .line 40
    .line 41
    invoke-virtual {p0, v4}, Lpqz;->iQ(Lqgi;)I

    .line 42
    .line 43
    .line 44
    move-result v4

    .line 45
    int-to-float v4, v4

    .line 46
    mul-float/2addr v4, v0

    .line 47
    if-nez v2, :cond_3

    .line 48
    .line 49
    iget-object v0, p0, Lpsd;->x:Lptl;

    .line 50
    .line 51
    invoke-virtual {v0}, Lptl;->a()F

    .line 52
    .line 53
    .line 54
    move-result v0

    .line 55
    mul-float/2addr v4, v0

    .line 56
    iget-object v0, p0, Lpsd;->x:Lptl;

    .line 57
    .line 58
    invoke-virtual {v0}, Lptl;->d()F

    .line 59
    .line 60
    .line 61
    move-result v0

    .line 62
    mul-float/2addr v3, v0

    .line 63
    :cond_3
    sget-object v0, Lqgi;->a:Lqgi;

    .line 64
    .line 65
    invoke-virtual {p0, v0}, Lpqz;->iQ(Lqgi;)I

    .line 66
    .line 67
    .line 68
    move-result v0

    .line 69
    int-to-float v0, v0

    .line 70
    mul-float/2addr v0, v3

    .line 71
    add-float/2addr v4, v0

    .line 72
    float-to-int v0, v4

    .line 73
    if-gez v0, :cond_4

    .line 74
    .line 75
    sget-object p0, Lpsd;->D:Lxhg;

    .line 76
    .line 77
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 78
    .line 79
    .line 80
    move-result-object p0

    .line 81
    check-cast p0, Lxhd;

    .line 82
    .line 83
    const/16 p1, 0x194

    .line 84
    .line 85
    const-string v0, "FloatingModeController.java"

    .line 86
    .line 87
    const-string v1, "com/google/android/libraries/inputmethod/keyboardmode/FloatingModeController"

    .line 88
    .line 89
    const-string v2, "calculateFloatingKeyboardHeight"

    .line 90
    .line 91
    invoke-interface {p0, v1, v2, p1, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 92
    .line 93
    .line 94
    move-result-object p0

    .line 95
    check-cast p0, Lxhd;

    .line 96
    .line 97
    const-string p1, "The keyboard height is not available!"

    .line 98
    .line 99
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 100
    .line 101
    .line 102
    const/4 p0, 0x0

    .line 103
    goto :goto_4

    .line 104
    :cond_4
    iget-object v2, p0, Lpsd;->h:Landroid/view/View;

    .line 105
    .line 106
    if-eqz v2, :cond_5

    .line 107
    .line 108
    invoke-virtual {v2}, Landroid/view/View;->getPaddingBottom()I

    .line 109
    .line 110
    .line 111
    move-result v2

    .line 112
    invoke-static {v1, v2}, Ljava/lang/Math;->min(II)I

    .line 113
    .line 114
    .line 115
    move-result v2

    .line 116
    goto :goto_2

    .line 117
    :cond_5
    move v2, v1

    .line 118
    :goto_2
    add-int/2addr v0, v2

    .line 119
    invoke-static {v1, v0}, Ljava/lang/Math;->max(II)I

    .line 120
    .line 121
    .line 122
    move-result v0

    .line 123
    invoke-interface {p1}, Lpnt;->d()I

    .line 124
    .line 125
    .line 126
    move-result p1

    .line 127
    if-eqz p1, :cond_6

    .line 128
    .line 129
    int-to-float p1, p1

    .line 130
    mul-float/2addr p1, v3

    .line 131
    goto :goto_3

    .line 132
    :cond_6
    invoke-virtual {p0}, Lpsd;->H()Lpsc;

    .line 133
    .line 134
    .line 135
    move-result-object p1

    .line 136
    iget p1, p1, Lpsc;->d:I

    .line 137
    .line 138
    int-to-float p1, p1

    .line 139
    :goto_3
    int-to-float v0, v0

    .line 140
    invoke-virtual {p0}, Lpsd;->H()Lpsc;

    .line 141
    .line 142
    .line 143
    move-result-object p0

    .line 144
    iget p0, p0, Lpsc;->c:I

    .line 145
    .line 146
    add-float/2addr v0, p1

    .line 147
    int-to-float p0, p0

    .line 148
    add-float/2addr p0, v0

    .line 149
    :goto_4
    return p0
.end method

.method public final D()Landroid/view/View;
    .locals 0

    .line 1
    iget-object p0, p0, Lpsd;->F:Lprf;

    .line 2
    .line 3
    iget-object p0, p0, Lprf;->b:Landroid/view/View;

    .line 4
    .line 5
    return-object p0
.end method

.method public final E()Landroid/view/View;
    .locals 0

    .line 1
    iget-object p0, p0, Lpsd;->F:Lprf;

    .line 2
    .line 3
    iget-object p0, p0, Lprf;->a:Landroid/view/View;

    .line 4
    .line 5
    return-object p0
.end method

.method public final F()Landroid/view/View;
    .locals 1

    .line 1
    iget-object p0, p0, Lpsd;->F:Lprf;

    .line 2
    .line 3
    iget-object v0, p0, Lprf;->c:Landroid/view/View;

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    iget-boolean p0, p0, Lprf;->i:Z

    .line 8
    .line 9
    if-nez p0, :cond_1

    .line 10
    .line 11
    :cond_0
    const/4 v0, 0x0

    .line 12
    :cond_1
    return-object v0
.end method

.method public final G(Z)Lpry;
    .locals 14

    .line 1
    iget-object p1, p0, Lpsd;->m:Lpmq;

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    if-eqz p1, :cond_0

    .line 5
    .line 6
    iget-object p1, p1, Lpmq;->d:Landroid/view/View;

    .line 7
    .line 8
    goto :goto_0

    .line 9
    :cond_0
    move-object p1, v0

    .line 10
    :goto_0
    invoke-virtual {p0}, Lpsd;->ab()Z

    .line 11
    .line 12
    .line 13
    move-result v1

    .line 14
    if-eqz v1, :cond_2

    .line 15
    .line 16
    iget-object v1, p0, Lpsd;->h:Landroid/view/View;

    .line 17
    .line 18
    if-eqz v1, :cond_2

    .line 19
    .line 20
    iget-object v1, p0, Lpsd;->x:Lptl;

    .line 21
    .line 22
    if-eqz v1, :cond_2

    .line 23
    .line 24
    if-eqz p1, :cond_2

    .line 25
    .line 26
    new-instance v0, Landroid/graphics/Rect;

    .line 27
    .line 28
    invoke-direct {v0}, Landroid/graphics/Rect;-><init>()V

    .line 29
    .line 30
    .line 31
    invoke-virtual {p0}, Lpsd;->k()Lpsu;

    .line 32
    .line 33
    .line 34
    move-result-object v2

    .line 35
    iget-object v3, p0, Lpsd;->e:Landroid/graphics/Rect;

    .line 36
    .line 37
    invoke-interface {v2, v3}, Lpsu;->a(Landroid/graphics/Rect;)Landroid/graphics/Rect;

    .line 38
    .line 39
    .line 40
    move-result-object v2

    .line 41
    invoke-virtual {v0, v2}, Landroid/graphics/Rect;->set(Landroid/graphics/Rect;)V

    .line 42
    .line 43
    .line 44
    iget-object v2, p0, Lpsd;->l:Lptv;

    .line 45
    .line 46
    invoke-virtual {v2}, Lptv;->K()Lpnt;

    .line 47
    .line 48
    .line 49
    move-result-object v3

    .line 50
    sget-object v4, Lqgi;->b:Lqgi;

    .line 51
    .line 52
    invoke-static {v4}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 53
    .line 54
    .line 55
    move-result-object v4

    .line 56
    const/4 v5, 0x1

    .line 57
    invoke-interface {v3, v4, v5}, Lpnt;->c(Ljava/lang/Iterable;Z)I

    .line 58
    .line 59
    .line 60
    move-result v4

    .line 61
    int-to-float v4, v4

    .line 62
    const/high16 v6, 0x3f400000    # 0.75f

    .line 63
    .line 64
    mul-float/2addr v6, v4

    .line 65
    invoke-static {v6}, Ljava/lang/Math;->round(F)I

    .line 66
    .line 67
    .line 68
    move-result v6

    .line 69
    const/high16 v7, 0x3fc00000    # 1.5f

    .line 70
    .line 71
    mul-float/2addr v4, v7

    .line 72
    invoke-static {v4}, Ljava/lang/Math;->round(F)I

    .line 73
    .line 74
    .line 75
    move-result v4

    .line 76
    invoke-virtual {v1}, Lptl;->c()F

    .line 77
    .line 78
    .line 79
    move-result v7

    .line 80
    float-to-double v8, v7

    .line 81
    invoke-static {v8, v9}, Ljava/lang/Math;->sqrt(D)D

    .line 82
    .line 83
    .line 84
    move-result-wide v8

    .line 85
    double-to-float v8, v8

    .line 86
    invoke-virtual {v1}, Lptl;->b()F

    .line 87
    .line 88
    .line 89
    move-result v9

    .line 90
    float-to-double v9, v9

    .line 91
    invoke-static {v9, v10}, Ljava/lang/Math;->sqrt(D)D

    .line 92
    .line 93
    .line 94
    move-result-wide v9

    .line 95
    double-to-float v9, v9

    .line 96
    invoke-interface {v3}, Lpnt;->d()I

    .line 97
    .line 98
    .line 99
    move-result v10

    .line 100
    int-to-float v10, v10

    .line 101
    div-float/2addr v10, v9

    .line 102
    mul-float/2addr v10, v8

    .line 103
    float-to-int v10, v10

    .line 104
    if-gtz v10, :cond_1

    .line 105
    .line 106
    invoke-virtual {p0}, Lpsd;->H()Lpsc;

    .line 107
    .line 108
    .line 109
    move-result-object v10

    .line 110
    iget v10, v10, Lpsc;->d:I

    .line 111
    .line 112
    :cond_1
    sget-object v11, Lqgi;->a:Lqgi;

    .line 113
    .line 114
    invoke-static {v11}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 115
    .line 116
    .line 117
    move-result-object v11

    .line 118
    const/4 v12, 0x0

    .line 119
    invoke-interface {v3, v11, v12}, Lpnt;->c(Ljava/lang/Iterable;Z)I

    .line 120
    .line 121
    .line 122
    move-result v11

    .line 123
    int-to-float v6, v6

    .line 124
    mul-float/2addr v6, v7

    .line 125
    int-to-float v11, v11

    .line 126
    mul-float/2addr v11, v8

    .line 127
    invoke-virtual {p0}, Lpsd;->H()Lpsc;

    .line 128
    .line 129
    .line 130
    move-result-object v8

    .line 131
    iget v8, v8, Lpsc;->c:I

    .line 132
    .line 133
    int-to-float v4, v4

    .line 134
    mul-float/2addr v4, v7

    .line 135
    invoke-virtual {p0}, Lpsd;->H()Lpsc;

    .line 136
    .line 137
    .line 138
    move-result-object v7

    .line 139
    iget v7, v7, Lpsc;->c:I

    .line 140
    .line 141
    invoke-virtual {v0}, Landroid/graphics/Rect;->height()I

    .line 142
    .line 143
    .line 144
    move-result v13

    .line 145
    int-to-float v10, v10

    .line 146
    add-float/2addr v4, v10

    .line 147
    add-float/2addr v4, v11

    .line 148
    int-to-float v7, v7

    .line 149
    add-float/2addr v4, v7

    .line 150
    float-to-int v4, v4

    .line 151
    invoke-static {v4, v13}, Ljava/lang/Math;->min(II)I

    .line 152
    .line 153
    .line 154
    move-result v4

    .line 155
    new-instance v7, Lpsz;

    .line 156
    .line 157
    invoke-direct {v7}, Lpsz;-><init>()V

    .line 158
    .line 159
    .line 160
    iput-boolean v12, v7, Lpsz;->a:Z

    .line 161
    .line 162
    iget-object v12, p0, Lpsd;->a:Lqhw;

    .line 163
    .line 164
    iput-object v12, v7, Lpsz;->q:Lqhw;

    .line 165
    .line 166
    invoke-virtual {v2}, Lptv;->I()Landroid/content/Context;

    .line 167
    .line 168
    .line 169
    move-result-object v12

    .line 170
    iput-object v12, v7, Lpsz;->p:Landroid/content/Context;

    .line 171
    .line 172
    iput-object p0, v7, Lpsz;->r:Lptd;

    .line 173
    .line 174
    iput-object p1, v7, Lpsz;->m:Landroid/view/View;

    .line 175
    .line 176
    invoke-static {}, Lpsx;->a()Laavh;

    .line 177
    .line 178
    .line 179
    move-result-object p1

    .line 180
    invoke-virtual {p1}, Laavh;->v()Lpsx;

    .line 181
    .line 182
    .line 183
    move-result-object p1

    .line 184
    iput-object p1, v7, Lpsz;->n:Lpsx;

    .line 185
    .line 186
    iput-object v3, v7, Lpsz;->l:Lpnt;

    .line 187
    .line 188
    iput-object v0, v7, Lpsz;->k:Landroid/graphics/Rect;

    .line 189
    .line 190
    invoke-virtual {v2}, Lptv;->N()Lqxf;

    .line 191
    .line 192
    .line 193
    move-result-object p1

    .line 194
    iput-object p1, v7, Lpsz;->o:Lqxf;

    .line 195
    .line 196
    iput v4, v7, Lpsz;->d:I

    .line 197
    .line 198
    add-float/2addr v6, v10

    .line 199
    add-float/2addr v6, v11

    .line 200
    int-to-float p1, v8

    .line 201
    add-float/2addr v6, p1

    .line 202
    float-to-int p1, v6

    .line 203
    iput p1, v7, Lpsz;->e:I

    .line 204
    .line 205
    invoke-virtual {v1}, Lptl;->n()I

    .line 206
    .line 207
    .line 208
    move-result p1

    .line 209
    invoke-virtual {v1}, Lptl;->h()I

    .line 210
    .line 211
    .line 212
    move-result v0

    .line 213
    invoke-static {p1, v0}, Ljava/lang/Math;->max(II)I

    .line 214
    .line 215
    .line 216
    move-result p1

    .line 217
    iput p1, v7, Lpsz;->b:I

    .line 218
    .line 219
    invoke-virtual {v1}, Lptl;->r()I

    .line 220
    .line 221
    .line 222
    move-result p1

    .line 223
    invoke-virtual {v1}, Lptl;->h()I

    .line 224
    .line 225
    .line 226
    move-result v0

    .line 227
    invoke-static {p1, v0}, Ljava/lang/Math;->min(II)I

    .line 228
    .line 229
    .line 230
    move-result p1

    .line 231
    iput p1, v7, Lpsz;->c:I

    .line 232
    .line 233
    invoke-virtual {p0}, Lpsd;->H()Lpsc;

    .line 234
    .line 235
    .line 236
    move-result-object p1

    .line 237
    iget p1, p1, Lpsc;->d:I

    .line 238
    .line 239
    iput p1, v7, Lpsz;->h:I

    .line 240
    .line 241
    invoke-virtual {p0}, Lpsd;->H()Lpsc;

    .line 242
    .line 243
    .line 244
    move-result-object p1

    .line 245
    iget p1, p1, Lpsc;->c:I

    .line 246
    .line 247
    iput p1, v7, Lpsz;->i:I

    .line 248
    .line 249
    invoke-interface {v3}, Lpnt;->d()I

    .line 250
    .line 251
    .line 252
    move-result p1

    .line 253
    int-to-float p1, p1

    .line 254
    div-float/2addr p1, v9

    .line 255
    float-to-int p1, p1

    .line 256
    iput p1, v7, Lpsz;->j:I

    .line 257
    .line 258
    invoke-virtual {p0}, Lpux;->ak()Lptl;

    .line 259
    .line 260
    .line 261
    move-result-object p1

    .line 262
    invoke-virtual {p1}, Lptl;->l()I

    .line 263
    .line 264
    .line 265
    move-result p1

    .line 266
    iput p1, v7, Lpsz;->f:I

    .line 267
    .line 268
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 269
    .line 270
    .line 271
    new-instance p1, Lpsa;

    .line 272
    .line 273
    const/4 v0, 0x3

    .line 274
    invoke-direct {p1, v2, v0}, Lpsa;-><init>(Ljava/lang/Object;I)V

    .line 275
    .line 276
    .line 277
    iput-object p1, v7, Lpsz;->s:Lwsj;

    .line 278
    .line 279
    iget-boolean p1, p0, Lpsd;->t:Z

    .line 280
    .line 281
    xor-int/2addr p1, v5

    .line 282
    iput-boolean p1, v7, Lpsz;->t:Z

    .line 283
    .line 284
    invoke-virtual {p0}, Lpsd;->H()Lpsc;

    .line 285
    .line 286
    .line 287
    move-result-object p1

    .line 288
    iget p1, p1, Lpsc;->h:I

    .line 289
    .line 290
    iput p1, v7, Lpsz;->u:I

    .line 291
    .line 292
    iget-boolean p0, p0, Lpsd;->t:Z

    .line 293
    .line 294
    iput-boolean p0, v7, Lpsz;->v:Z

    .line 295
    .line 296
    new-instance v0, Lpry;

    .line 297
    .line 298
    invoke-direct {v0, v7}, Lpry;-><init>(Lpsz;)V

    .line 299
    .line 300
    .line 301
    :cond_2
    return-object v0
.end method

.method public final H()Lpsc;
    .locals 2

    .line 1
    iget-object v0, p0, Lpsd;->N:Lpsc;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    iget-object v0, p0, Lpsd;->l:Lptv;

    .line 6
    .line 7
    new-instance v1, Lpsc;

    .line 8
    .line 9
    invoke-virtual {v0}, Lptv;->I()Landroid/content/Context;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    iget-boolean p0, p0, Lpsd;->t:Z

    .line 14
    .line 15
    invoke-direct {v1, v0, p0}, Lpsc;-><init>(Landroid/content/Context;Z)V

    .line 16
    .line 17
    .line 18
    move-object v0, v1

    .line 19
    :cond_0
    return-object v0
.end method

.method public final bridge synthetic I(Z)Lpta;
    .locals 0

    .line 1
    const/4 p1, 0x1

    .line 2
    invoke-virtual {p0, p1}, Lpsd;->G(Z)Lpry;

    .line 3
    .line 4
    .line 5
    move-result-object p0

    .line 6
    return-object p0
.end method

.method public final J(Landroid/content/Context;Landroid/graphics/Rect;)Lptk;
    .locals 8

    .line 1
    iget-object v0, p0, Lpsd;->b:Landroid/content/Context;

    .line 2
    .line 3
    invoke-static {p2, v0}, Lpvr;->j(Landroid/graphics/Rect;Landroid/content/Context;)Landroid/graphics/Rect;

    .line 4
    .line 5
    .line 6
    move-result-object p2

    .line 7
    invoke-virtual {p2}, Landroid/graphics/Rect;->width()I

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    invoke-static {p1, p2}, Lpvr;->a(Landroid/content/Context;Landroid/graphics/Rect;)F

    .line 12
    .line 13
    .line 14
    move-result v1

    .line 15
    invoke-static {p1, p2}, Lpvr;->c(Landroid/content/Context;Landroid/graphics/Rect;)I

    .line 16
    .line 17
    .line 18
    move-result v2

    .line 19
    invoke-virtual {p0}, Lpsd;->H()Lpsc;

    .line 20
    .line 21
    .line 22
    move-result-object v3

    .line 23
    iget v3, v3, Lpsc;->a:F

    .line 24
    .line 25
    sub-int/2addr v0, v2

    .line 26
    const v4, 0x7f040144

    .line 27
    .line 28
    .line 29
    const/4 v5, 0x0

    .line 30
    invoke-static {p1, v4, v5}, Lslw;->g(Landroid/content/Context;II)I

    .line 31
    .line 32
    .line 33
    move-result v4

    .line 34
    invoke-virtual {p2}, Landroid/graphics/Rect;->width()I

    .line 35
    .line 36
    .line 37
    move-result v6

    .line 38
    invoke-virtual {p2}, Landroid/graphics/Rect;->height()I

    .line 39
    .line 40
    .line 41
    move-result v7

    .line 42
    invoke-static {v6, v7}, Ljava/lang/Math;->min(II)I

    .line 43
    .line 44
    .line 45
    move-result v6

    .line 46
    invoke-virtual {p0}, Lpsd;->H()Lpsc;

    .line 47
    .line 48
    .line 49
    move-result-object p0

    .line 50
    iget p0, p0, Lpsc;->h:I

    .line 51
    .line 52
    shl-int/lit8 p0, p0, 0x1

    .line 53
    .line 54
    sub-int/2addr v6, p0

    .line 55
    invoke-static {}, Lptk;->a()Lpqw;

    .line 56
    .line 57
    .line 58
    move-result-object p0

    .line 59
    iput-object p2, p0, Lpqw;->a:Landroid/graphics/Rect;

    .line 60
    .line 61
    invoke-virtual {p0, v2}, Lpqw;->l(I)V

    .line 62
    .line 63
    .line 64
    const p2, 0x7f040143

    .line 65
    .line 66
    .line 67
    invoke-static {p1, p2, v5}, Lslw;->g(Landroid/content/Context;II)I

    .line 68
    .line 69
    .line 70
    move-result p2

    .line 71
    invoke-virtual {p0, p2}, Lpqw;->i(I)V

    .line 72
    .line 73
    .line 74
    const p2, 0x7f040141

    .line 75
    .line 76
    .line 77
    invoke-static {p1, p2, v5}, Lslw;->g(Landroid/content/Context;II)I

    .line 78
    .line 79
    .line 80
    move-result p1

    .line 81
    invoke-static {v6, p1}, Ljava/lang/Math;->min(II)I

    .line 82
    .line 83
    .line 84
    move-result p1

    .line 85
    invoke-virtual {p0, p1}, Lpqw;->e(I)V

    .line 86
    .line 87
    .line 88
    invoke-virtual {p0, v4}, Lpqw;->j(I)V

    .line 89
    .line 90
    .line 91
    invoke-virtual {p0, v1}, Lpqw;->b(F)V

    .line 92
    .line 93
    .line 94
    int-to-float p1, v0

    .line 95
    mul-float/2addr v3, p1

    .line 96
    float-to-int p1, v3

    .line 97
    invoke-virtual {p0, p1}, Lpqw;->d(I)V

    .line 98
    .line 99
    .line 100
    invoke-virtual {p0}, Lpqw;->a()Lptk;

    .line 101
    .line 102
    .line 103
    move-result-object p0

    .line 104
    return-object p0
.end method

.method public final K(IFFIIZ)V
    .locals 1

    .line 1
    xor-int/lit8 v0, p6, 0x1

    .line 2
    .line 3
    iput-boolean v0, p0, Lpsd;->s:Z

    .line 4
    .line 5
    invoke-super/range {p0 .. p6}, Lpux;->K(IFFIIZ)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final L()V
    .locals 2

    .line 1
    iget-object v0, p0, Lpsd;->M:Lnzf;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v1, p0, Lpsd;->l:Lptv;

    .line 6
    .line 7
    invoke-virtual {v1, v0}, Lptv;->d(Lnzf;)V

    .line 8
    .line 9
    .line 10
    const/4 v0, 0x0

    .line 11
    iput-object v0, p0, Lpsd;->M:Lnzf;

    .line 12
    .line 13
    iget-object p0, p0, Lpsd;->o:Lpqx;

    .line 14
    .line 15
    if-eqz p0, :cond_0

    .line 16
    .line 17
    const/4 v0, 0x1

    .line 18
    iput-boolean v0, p0, Lpqx;->b:Z

    .line 19
    .line 20
    :cond_0
    return-void
.end method

.method public final M(Lojj;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lpsd;->l:Lptv;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lptv;->P(Lojj;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final N()V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-boolean v0, p0, Lpsd;->r:Z

    .line 3
    .line 4
    invoke-super {p0}, Lpux;->N()V

    .line 5
    .line 6
    .line 7
    return-void
.end method

.method public final O()V
    .locals 1

    .line 1
    iget-boolean v0, p0, Lpsd;->J:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Lpsd;->ad()Z

    .line 6
    .line 7
    .line 8
    :cond_0
    iget-object v0, p0, Lpsd;->f:Lpuc;

    .line 9
    .line 10
    if-eqz v0, :cond_1

    .line 11
    .line 12
    invoke-virtual {v0}, Lpuc;->o()V

    .line 13
    .line 14
    .line 15
    iget-object p0, p0, Lpsd;->f:Lpuc;

    .line 16
    .line 17
    invoke-virtual {p0}, Lpuc;->l()V

    .line 18
    .line 19
    .line 20
    :cond_1
    return-void
.end method

.method public final P(Lqge;)V
    .locals 0

    .line 1
    invoke-super {p0, p1}, Lpux;->P(Lqge;)V

    .line 2
    .line 3
    .line 4
    iget-boolean p1, p0, Lpsd;->J:Z

    .line 5
    .line 6
    if-eqz p1, :cond_0

    .line 7
    .line 8
    iget-boolean p1, p0, Lpsd;->t:Z

    .line 9
    .line 10
    if-eqz p1, :cond_0

    .line 11
    .line 12
    const/4 p1, 0x1

    .line 13
    invoke-virtual {p0, p1}, Lpux;->Y(Z)V

    .line 14
    .line 15
    .line 16
    :cond_0
    return-void
.end method

.method public final Q()V
    .locals 0

    .line 1
    invoke-super {p0}, Lpux;->Q()V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0}, Lpux;->N()V

    .line 5
    .line 6
    .line 7
    invoke-direct {p0}, Lpsd;->an()V

    .line 8
    .line 9
    .line 10
    invoke-virtual {p0}, Lpsd;->L()V

    .line 11
    .line 12
    .line 13
    return-void
.end method

.method public final R()V
    .locals 5

    .line 1
    sget-boolean v0, Lmqs;->a:Z

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    iget-object v0, p0, Lpsd;->d:Lmrd;

    .line 6
    .line 7
    const v1, 0x7f140392

    .line 8
    .line 9
    .line 10
    invoke-interface {v0, v1}, Lmrd;->a(I)Lycb;

    .line 11
    .line 12
    .line 13
    :cond_0
    iget-boolean v0, p0, Lpsd;->O:Z

    .line 14
    .line 15
    const v1, 0x7fffffff

    .line 16
    .line 17
    .line 18
    const/4 v2, 0x0

    .line 19
    if-eqz v0, :cond_1

    .line 20
    .line 21
    iget-object v0, p0, Lpsd;->l:Lptv;

    .line 22
    .line 23
    new-instance v3, Lqey;

    .line 24
    .line 25
    const/16 v4, -0x27d0

    .line 26
    .line 27
    invoke-direct {v3, v4, v2, v2, v1}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 28
    .line 29
    .line 30
    invoke-static {v3}, Lojj;->d(Lqey;)Lojj;

    .line 31
    .line 32
    .line 33
    move-result-object v3

    .line 34
    invoke-virtual {v0, v3}, Lptv;->P(Lojj;)V

    .line 35
    .line 36
    .line 37
    invoke-direct {p0}, Lpsd;->aq()V

    .line 38
    .line 39
    .line 40
    :cond_1
    iput-object v2, p0, Lpsd;->w:Lpta;

    .line 41
    .line 42
    iget-object p0, p0, Lpsd;->l:Lptv;

    .line 43
    .line 44
    new-instance v0, Lqey;

    .line 45
    .line 46
    const/16 v3, -0x27df

    .line 47
    .line 48
    invoke-direct {v0, v3, v2, v2, v1}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 49
    .line 50
    .line 51
    invoke-static {v0}, Lojj;->d(Lqey;)Lojj;

    .line 52
    .line 53
    .line 54
    move-result-object v0

    .line 55
    invoke-virtual {p0, v0}, Lptv;->P(Lojj;)V

    .line 56
    .line 57
    .line 58
    return-void
.end method

.method public final S()V
    .locals 4

    .line 1
    invoke-virtual {p0}, Lpux;->N()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lpsd;->F:Lprf;

    .line 5
    .line 6
    iget-object p0, p0, Lpsd;->l:Lptv;

    .line 7
    .line 8
    invoke-virtual {p0}, Lptv;->I()Landroid/content/Context;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    iget-object v1, v0, Lprf;->b:Landroid/view/View;

    .line 13
    .line 14
    if-eqz v1, :cond_0

    .line 15
    .line 16
    const v2, 0x7f140488

    .line 17
    .line 18
    .line 19
    invoke-virtual {p0, v2}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 20
    .line 21
    .line 22
    move-result-object v2

    .line 23
    invoke-static {v1, p0, v2}, Ltrw;->y(Landroid/view/View;Landroid/content/Context;Ljava/lang/CharSequence;)V

    .line 24
    .line 25
    .line 26
    :cond_0
    iget-object v1, v0, Lprf;->c:Landroid/view/View;

    .line 27
    .line 28
    if-eqz v1, :cond_1

    .line 29
    .line 30
    const v2, 0x7f1403e1

    .line 31
    .line 32
    .line 33
    invoke-virtual {p0, v2}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 34
    .line 35
    .line 36
    move-result-object v2

    .line 37
    invoke-static {v1, p0, v2}, Ltrw;->y(Landroid/view/View;Landroid/content/Context;Ljava/lang/CharSequence;)V

    .line 38
    .line 39
    .line 40
    :cond_1
    iget-object v1, v0, Lprf;->h:Landroid/widget/FrameLayout;

    .line 41
    .line 42
    if-eqz v1, :cond_3

    .line 43
    .line 44
    const v2, 0x7f0b0351

    .line 45
    .line 46
    .line 47
    invoke-virtual {v1, v2}, Landroid/widget/FrameLayout;->findViewById(I)Landroid/view/View;

    .line 48
    .line 49
    .line 50
    move-result-object v1

    .line 51
    iget-object v2, v0, Lprf;->h:Landroid/widget/FrameLayout;

    .line 52
    .line 53
    const/4 v3, 0x0

    .line 54
    invoke-virtual {v2, v3}, Landroid/widget/FrameLayout;->getChildAt(I)Landroid/view/View;

    .line 55
    .line 56
    .line 57
    move-result-object v2

    .line 58
    if-eqz v2, :cond_2

    .line 59
    .line 60
    iget-object v3, v0, Lprf;->j:Lpsd;

    .line 61
    .line 62
    invoke-static {}, Lpsd;->ag()I

    .line 63
    .line 64
    .line 65
    move-result v3

    .line 66
    invoke-virtual {v2, v3}, Landroid/view/View;->setLayoutDirection(I)V

    .line 67
    .line 68
    .line 69
    :cond_2
    if-eqz v1, :cond_3

    .line 70
    .line 71
    const v2, 0x7f1407b8

    .line 72
    .line 73
    .line 74
    invoke-virtual {p0, v2}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 75
    .line 76
    .line 77
    move-result-object v2

    .line 78
    invoke-static {v1, p0, v2}, Ltrw;->y(Landroid/view/View;Landroid/content/Context;Ljava/lang/CharSequence;)V

    .line 79
    .line 80
    .line 81
    :cond_3
    iget-object v1, v0, Lprf;->a:Landroid/view/View;

    .line 82
    .line 83
    if-eqz v1, :cond_4

    .line 84
    .line 85
    const v2, 0x7f140aeb

    .line 86
    .line 87
    .line 88
    invoke-virtual {p0, v2}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 89
    .line 90
    .line 91
    move-result-object v2

    .line 92
    invoke-static {v1, p0, v2}, Ltrw;->y(Landroid/view/View;Landroid/content/Context;Ljava/lang/CharSequence;)V

    .line 93
    .line 94
    .line 95
    iget-object v0, v0, Lprf;->a:Landroid/view/View;

    .line 96
    .line 97
    const v1, 0x7f0b2981

    .line 98
    .line 99
    .line 100
    invoke-virtual {v0, v1}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 101
    .line 102
    .line 103
    move-result-object v0

    .line 104
    check-cast v0, Landroid/widget/TextView;

    .line 105
    .line 106
    if-eqz v0, :cond_4

    .line 107
    .line 108
    const v1, 0x7f14066e

    .line 109
    .line 110
    .line 111
    invoke-virtual {p0, v1}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 112
    .line 113
    .line 114
    move-result-object p0

    .line 115
    invoke-static {v0, p0}, Ltrw;->B(Landroid/widget/TextView;Ljava/lang/CharSequence;)V

    .line 116
    .line 117
    .line 118
    :cond_4
    return-void
.end method

.method public final T()V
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
    invoke-direct {p0}, Lpsd;->am()V

    .line 16
    .line 17
    .line 18
    iget-object v0, p0, Lpsd;->l:Lptv;

    .line 19
    .line 20
    invoke-virtual {v0}, Lptv;->ad()V

    .line 21
    .line 22
    .line 23
    :cond_0
    invoke-super {p0}, Lpux;->T()V

    .line 24
    .line 25
    .line 26
    iget-object v0, p0, Lpsd;->F:Lprf;

    .line 27
    .line 28
    iget-object p0, p0, Lpsd;->l:Lptv;

    .line 29
    .line 30
    invoke-virtual {p0}, Lptv;->I()Landroid/content/Context;

    .line 31
    .line 32
    .line 33
    move-result-object p0

    .line 34
    invoke-virtual {v0, p0}, Lprf;->c(Landroid/content/Context;)V

    .line 35
    .line 36
    .line 37
    return-void
.end method

.method public final U()V
    .locals 1

    .line 1
    iget-boolean v0, p0, Lpsd;->J:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-boolean v0, p0, Lpsd;->t:Z

    .line 6
    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    const/4 v0, 0x1

    .line 10
    invoke-virtual {p0, v0}, Lpux;->Y(Z)V

    .line 11
    .line 12
    .line 13
    :cond_0
    return-void
.end method

.method public final V()V
    .locals 6

    .line 1
    iget-object v0, p0, Lpsd;->x:Lptl;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0}, Lptl;->h()I

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    iget-object v1, p0, Lpsd;->x:Lptl;

    .line 10
    .line 11
    iget-object v2, v1, Lptl;->h:Laawz;

    .line 12
    .line 13
    invoke-virtual {v2}, Laawz;->O()V

    .line 14
    .line 15
    .line 16
    iget-object v3, v2, Laawz;->b:Laaxe;

    .line 17
    .line 18
    check-cast v3, Lpvh;

    .line 19
    .line 20
    sget-object v4, Lpvh;->a:Lpvh;

    .line 21
    .line 22
    iget v4, v3, Lpvh;->b:I

    .line 23
    .line 24
    and-int/lit8 v4, v4, -0x2

    .line 25
    .line 26
    iput v4, v3, Lpvh;->b:I

    .line 27
    .line 28
    const/4 v4, 0x0

    .line 29
    iput v4, v3, Lpvh;->c:F

    .line 30
    .line 31
    invoke-virtual {v2}, Laawz;->O()V

    .line 32
    .line 33
    .line 34
    iget-object v3, v2, Laawz;->b:Laaxe;

    .line 35
    .line 36
    check-cast v3, Lpvh;

    .line 37
    .line 38
    iget v5, v3, Lpvh;->b:I

    .line 39
    .line 40
    and-int/lit8 v5, v5, -0x9

    .line 41
    .line 42
    iput v5, v3, Lpvh;->b:I

    .line 43
    .line 44
    iput v4, v3, Lpvh;->f:F

    .line 45
    .line 46
    invoke-virtual {v2}, Laawz;->O()V

    .line 47
    .line 48
    .line 49
    iget-object v3, v2, Laawz;->b:Laaxe;

    .line 50
    .line 51
    check-cast v3, Lpvh;

    .line 52
    .line 53
    iget v5, v3, Lpvh;->b:I

    .line 54
    .line 55
    and-int/lit8 v5, v5, -0x11

    .line 56
    .line 57
    iput v5, v3, Lpvh;->b:I

    .line 58
    .line 59
    iput v4, v3, Lpvh;->g:F

    .line 60
    .line 61
    invoke-virtual {v2}, Laawz;->O()V

    .line 62
    .line 63
    .line 64
    iget-object v2, v2, Laawz;->b:Laaxe;

    .line 65
    .line 66
    check-cast v2, Lpvh;

    .line 67
    .line 68
    iget v3, v2, Lpvh;->b:I

    .line 69
    .line 70
    and-int/lit8 v3, v3, -0x21

    .line 71
    .line 72
    iput v3, v2, Lpvh;->b:I

    .line 73
    .line 74
    iput v4, v2, Lpvh;->h:F

    .line 75
    .line 76
    const/4 v2, 0x0

    .line 77
    iput-object v2, v1, Lptl;->c:Lwsj;

    .line 78
    .line 79
    iput-object v2, v1, Lptl;->d:Lwsj;

    .line 80
    .line 81
    iput-object v2, v1, Lptl;->e:Lwsj;

    .line 82
    .line 83
    iput-object v2, v1, Lptl;->f:Lwsj;

    .line 84
    .line 85
    iput-object v2, v1, Lptl;->g:Lwsj;

    .line 86
    .line 87
    iget-object v1, p0, Lpsd;->x:Lptl;

    .line 88
    .line 89
    invoke-virtual {v1}, Lptl;->h()I

    .line 90
    .line 91
    .line 92
    move-result v1

    .line 93
    iget-object v2, p0, Lpsd;->x:Lptl;

    .line 94
    .line 95
    invoke-virtual {v2}, Lptl;->m()I

    .line 96
    .line 97
    .line 98
    move-result v2

    .line 99
    add-int/2addr v2, v0

    .line 100
    sub-int/2addr v2, v1

    .line 101
    const/4 v0, 0x0

    .line 102
    invoke-static {v2, v0}, Ljava/lang/Math;->max(II)I

    .line 103
    .line 104
    .line 105
    move-result v1

    .line 106
    iget-object v2, p0, Lpsd;->x:Lptl;

    .line 107
    .line 108
    invoke-virtual {v2, v1}, Lptl;->A(I)V

    .line 109
    .line 110
    .line 111
    const/4 v1, 0x1

    .line 112
    invoke-direct {p0, v1}, Lpsd;->ar(Z)V

    .line 113
    .line 114
    .line 115
    invoke-virtual {p0}, Lpux;->al()V

    .line 116
    .line 117
    .line 118
    invoke-virtual {p0, v1}, Lpux;->aa(Z)V

    .line 119
    .line 120
    .line 121
    iput-boolean v0, p0, Lpsd;->P:Z

    .line 122
    .line 123
    :cond_0
    return-void
.end method

.method public final W(Z)V
    .locals 0

    .line 1
    iget-object p0, p0, Lpsd;->F:Lprf;

    .line 2
    .line 3
    iput-boolean p1, p0, Lprf;->e:Z

    .line 4
    .line 5
    return-void
.end method

.method public final X()V
    .locals 3

    .line 1
    iget-object v0, p0, Lpsd;->h:Landroid/view/View;

    .line 2
    .line 3
    if-eqz v0, :cond_2

    .line 4
    .line 5
    invoke-virtual {v0}, Landroid/view/View;->getHeight()I

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-gtz v0, :cond_0

    .line 10
    .line 11
    iget-object v0, p0, Lpsd;->h:Landroid/view/View;

    .line 12
    .line 13
    iget-object p0, p0, Lpsd;->u:Landroid/view/View$OnLayoutChangeListener;

    .line 14
    .line 15
    invoke-virtual {v0, p0}, Landroid/view/View;->addOnLayoutChangeListener(Landroid/view/View$OnLayoutChangeListener;)V

    .line 16
    .line 17
    .line 18
    goto :goto_0

    .line 19
    :cond_0
    iget-object v0, p0, Lpsd;->F:Lprf;

    .line 20
    .line 21
    iget-object p0, p0, Lpsd;->l:Lptv;

    .line 22
    .line 23
    invoke-virtual {p0}, Lptv;->I()Landroid/content/Context;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    iget-object v1, v0, Lprf;->f:Landroid/view/View;

    .line 28
    .line 29
    if-eqz v1, :cond_2

    .line 30
    .line 31
    iget-object v1, v0, Lprf;->h:Landroid/widget/FrameLayout;

    .line 32
    .line 33
    if-eqz v1, :cond_2

    .line 34
    .line 35
    const v2, 0x7f0b0351

    .line 36
    .line 37
    .line 38
    invoke-virtual {v1, v2}, Landroid/widget/FrameLayout;->findViewById(I)Landroid/view/View;

    .line 39
    .line 40
    .line 41
    move-result-object v1

    .line 42
    if-eqz v1, :cond_1

    .line 43
    .line 44
    iget-object v1, v0, Lprf;->f:Landroid/view/View;

    .line 45
    .line 46
    if-eqz v1, :cond_1

    .line 47
    .line 48
    invoke-virtual {v1}, Landroid/view/View;->getHeight()I

    .line 49
    .line 50
    .line 51
    move-result v1

    .line 52
    if-lez v1, :cond_1

    .line 53
    .line 54
    iget-object v1, v0, Lprf;->h:Landroid/widget/FrameLayout;

    .line 55
    .line 56
    if-eqz v1, :cond_1

    .line 57
    .line 58
    const/4 v2, 0x0

    .line 59
    invoke-virtual {v1, v2}, Landroid/widget/FrameLayout;->setVisibility(I)V

    .line 60
    .line 61
    .line 62
    invoke-virtual {v0, p0}, Lprf;->b(Landroid/content/Context;)V

    .line 63
    .line 64
    .line 65
    goto :goto_0

    .line 66
    :cond_1
    invoke-virtual {v0, p0}, Lprf;->c(Landroid/content/Context;)V

    .line 67
    .line 68
    .line 69
    :cond_2
    :goto_0
    return-void
.end method

.method public final Y(Z)V
    .locals 5

    .line 1
    invoke-virtual {p0}, Lpsd;->ab()Z

    .line 2
    .line 3
    .line 4
    move-result p1

    .line 5
    if-eqz p1, :cond_2

    .line 6
    .line 7
    iget-object p1, p0, Lpsd;->h:Landroid/view/View;

    .line 8
    .line 9
    if-eqz p1, :cond_2

    .line 10
    .line 11
    iget-object v0, p0, Lpsd;->v:Ljava/lang/Runnable;

    .line 12
    .line 13
    if-nez v0, :cond_2

    .line 14
    .line 15
    invoke-virtual {p1}, Landroid/view/View;->getHeight()I

    .line 16
    .line 17
    .line 18
    move-result p1

    .line 19
    const/4 v0, 0x1

    .line 20
    if-lez p1, :cond_1

    .line 21
    .line 22
    iget-object p1, p0, Lpsd;->h:Landroid/view/View;

    .line 23
    .line 24
    invoke-virtual {p1}, Landroid/view/View;->isInLayout()Z

    .line 25
    .line 26
    .line 27
    move-result p1

    .line 28
    if-nez p1, :cond_1

    .line 29
    .line 30
    iget-object p1, p0, Lpsd;->w:Lpta;

    .line 31
    .line 32
    const/4 v1, 0x0

    .line 33
    if-eqz p1, :cond_0

    .line 34
    .line 35
    check-cast p1, Lpry;

    .line 36
    .line 37
    invoke-virtual {p1}, Lpry;->j()V

    .line 38
    .line 39
    .line 40
    iput-object v1, p0, Lpsd;->w:Lpta;

    .line 41
    .line 42
    :cond_0
    new-instance p1, Lefj;

    .line 43
    .line 44
    const/4 v2, 0x0

    .line 45
    const/16 v3, 0xd

    .line 46
    .line 47
    invoke-direct {p1, p0, v2, v3}, Lefj;-><init>(Lpux;ZI)V

    .line 48
    .line 49
    .line 50
    iput-object p1, p0, Lpsd;->v:Ljava/lang/Runnable;

    .line 51
    .line 52
    iget-object p1, p0, Lpsd;->l:Lptv;

    .line 53
    .line 54
    new-instance v2, Lqey;

    .line 55
    .line 56
    const/16 v3, -0x27d4

    .line 57
    .line 58
    const v4, 0x7fffffff

    .line 59
    .line 60
    .line 61
    invoke-direct {v2, v3, v1, v1, v4}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 62
    .line 63
    .line 64
    invoke-static {v2}, Lojj;->d(Lqey;)Lojj;

    .line 65
    .line 66
    .line 67
    move-result-object v1

    .line 68
    invoke-virtual {p1, v1}, Lptv;->P(Lojj;)V

    .line 69
    .line 70
    .line 71
    invoke-direct {p0}, Lpsd;->ap()V

    .line 72
    .line 73
    .line 74
    iput-boolean v0, p0, Lpsd;->O:Z

    .line 75
    .line 76
    iget-object p1, p0, Lpsd;->h:Landroid/view/View;

    .line 77
    .line 78
    if-eqz p1, :cond_2

    .line 79
    .line 80
    iget-object p0, p0, Lpsd;->v:Ljava/lang/Runnable;

    .line 81
    .line 82
    if-eqz p0, :cond_2

    .line 83
    .line 84
    invoke-virtual {p1, p0}, Landroid/view/View;->post(Ljava/lang/Runnable;)Z

    .line 85
    .line 86
    .line 87
    goto :goto_0

    .line 88
    :cond_1
    iput-boolean v0, p0, Lpsd;->r:Z

    .line 89
    .line 90
    iget-object p1, p0, Lpsd;->h:Landroid/view/View;

    .line 91
    .line 92
    iget-object p0, p0, Lpsd;->u:Landroid/view/View$OnLayoutChangeListener;

    .line 93
    .line 94
    invoke-virtual {p1, p0}, Landroid/view/View;->addOnLayoutChangeListener(Landroid/view/View$OnLayoutChangeListener;)V

    .line 95
    .line 96
    .line 97
    :cond_2
    :goto_0
    return-void
.end method

.method public final Z(IFFII)V
    .locals 1

    .line 1
    invoke-super/range {p0 .. p5}, Lpux;->Z(IFFII)V

    .line 2
    .line 3
    .line 4
    iget-boolean p4, p0, Lpsd;->P:Z

    .line 5
    .line 6
    const/4 p5, -0x1

    .line 7
    const/4 v0, 0x1

    .line 8
    if-ne p1, p5, :cond_0

    .line 9
    .line 10
    const/high16 p1, -0x40800000    # -1.0f

    .line 11
    .line 12
    cmpl-float p2, p2, p1

    .line 13
    .line 14
    if-nez p2, :cond_0

    .line 15
    .line 16
    cmpl-float p1, p3, p1

    .line 17
    .line 18
    if-nez p1, :cond_0

    .line 19
    .line 20
    const/4 p1, 0x0

    .line 21
    goto :goto_0

    .line 22
    :cond_0
    move p1, v0

    .line 23
    :goto_0
    or-int/2addr p4, p1

    .line 24
    iput-boolean p4, p0, Lpsd;->P:Z

    .line 25
    .line 26
    invoke-direct {p0, v0}, Lpsd;->ar(Z)V

    .line 27
    .line 28
    .line 29
    return-void
.end method

.method public final a()I
    .locals 0

    .line 1
    invoke-virtual {p0}, Lpsd;->H()Lpsc;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    iget p0, p0, Lpsc;->f:I

    .line 6
    .line 7
    return p0
.end method

.method public final aa(Z)V
    .locals 0

    .line 1
    invoke-super {p0, p1}, Lpux;->aa(Z)V

    .line 2
    .line 3
    .line 4
    iget-object p1, p0, Lpsd;->p:Lpjl;

    .line 5
    .line 6
    if-eqz p1, :cond_0

    .line 7
    .line 8
    const/4 p1, 0x1

    .line 9
    invoke-direct {p0, p1}, Lpsd;->ar(Z)V

    .line 10
    .line 11
    .line 12
    :cond_0
    return-void
.end method

.method public final ab()Z
    .locals 1

    .line 1
    iget-object v0, p0, Lpsd;->d:Lmrd;

    .line 2
    .line 3
    invoke-interface {v0}, Lmrd;->v()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-nez v0, :cond_1

    .line 8
    .line 9
    iget-object v0, p0, Lpsd;->p:Lpjl;

    .line 10
    .line 11
    if-eqz v0, :cond_0

    .line 12
    .line 13
    invoke-interface {v0}, Lpjl;->g()Z

    .line 14
    .line 15
    .line 16
    move-result v0

    .line 17
    if-nez v0, :cond_1

    .line 18
    .line 19
    :cond_0
    iget-boolean p0, p0, Lpsd;->A:Z

    .line 20
    .line 21
    if-nez p0, :cond_1

    .line 22
    .line 23
    const/4 p0, 0x1

    .line 24
    goto :goto_0

    .line 25
    :cond_1
    const/4 p0, 0x0

    .line 26
    :goto_0
    return p0
.end method

.method public final ac(Z)Z
    .locals 1

    .line 1
    invoke-super {p0, p1}, Lpux;->ac(Z)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_1

    .line 6
    .line 7
    iget-object v0, p0, Lpsd;->w:Lpta;

    .line 8
    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    check-cast v0, Lpry;

    .line 12
    .line 13
    invoke-virtual {v0}, Lpry;->j()V

    .line 14
    .line 15
    .line 16
    :cond_0
    const/4 v0, 0x1

    .line 17
    if-nez p1, :cond_2

    .line 18
    .line 19
    iget-boolean p1, p0, Lpsd;->t:Z

    .line 20
    .line 21
    if-eqz p1, :cond_2

    .line 22
    .line 23
    invoke-virtual {p0, v0}, Lpux;->Y(Z)V

    .line 24
    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_1
    const/4 v0, 0x0

    .line 28
    :cond_2
    :goto_0
    return v0
.end method

.method public activate(Lpsq;)V
    .locals 8

    .line 1
    const/4 v0, 0x1

    .line 2
    iput-boolean v0, p0, Lpsd;->J:Z

    .line 3
    .line 4
    sget-object v1, Lpvn;->o:Lomh;

    .line 5
    .line 6
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 7
    .line 8
    .line 9
    move-result-object v1

    .line 10
    check-cast v1, Ljava/lang/Boolean;

    .line 11
    .line 12
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 13
    .line 14
    .line 15
    move-result v1

    .line 16
    iput-boolean v1, p0, Lpsd;->t:Z

    .line 17
    .line 18
    new-instance v1, Lpsc;

    .line 19
    .line 20
    iget-object v2, p0, Lpsd;->l:Lptv;

    .line 21
    .line 22
    invoke-virtual {v2}, Lptv;->I()Landroid/content/Context;

    .line 23
    .line 24
    .line 25
    move-result-object v3

    .line 26
    iget-boolean v4, p0, Lpsd;->t:Z

    .line 27
    .line 28
    invoke-direct {v1, v3, v4}, Lpsc;-><init>(Landroid/content/Context;Z)V

    .line 29
    .line 30
    .line 31
    iput-object v1, p0, Lpsd;->N:Lpsc;

    .line 32
    .line 33
    iget-object v1, p1, Lpsq;->e:Ljava/lang/Object;

    .line 34
    .line 35
    instance-of v3, v1, Lpjl;

    .line 36
    .line 37
    if-eqz v3, :cond_0

    .line 38
    .line 39
    check-cast v1, Lpjl;

    .line 40
    .line 41
    sget-object v3, Lpsd;->D:Lxhg;

    .line 42
    .line 43
    invoke-virtual {v3}, Lxgw;->b()Lxhu;

    .line 44
    .line 45
    .line 46
    move-result-object v3

    .line 47
    check-cast v3, Lxhd;

    .line 48
    .line 49
    const/16 v4, 0x103

    .line 50
    .line 51
    const-string v5, "FloatingModeController.java"

    .line 52
    .line 53
    const-string v6, "com/google/android/libraries/inputmethod/keyboardmode/FloatingModeController"

    .line 54
    .line 55
    const-string v7, "activate"

    .line 56
    .line 57
    invoke-interface {v3, v6, v7, v4, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 58
    .line 59
    .line 60
    move-result-object v3

    .line 61
    check-cast v3, Lxhd;

    .line 62
    .line 63
    const-string v4, "Activating floating mode with keyboard customization %s"

    .line 64
    .line 65
    invoke-interface {v3, v4, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 66
    .line 67
    .line 68
    iput-object v1, p0, Lpsd;->p:Lpjl;

    .line 69
    .line 70
    :cond_0
    invoke-direct {p0}, Lpsd;->ao()V

    .line 71
    .line 72
    .line 73
    iget-object v1, p0, Lpsd;->K:Lpus;

    .line 74
    .line 75
    if-eqz v1, :cond_1

    .line 76
    .line 77
    invoke-virtual {v1}, Lpus;->b()V

    .line 78
    .line 79
    .line 80
    :cond_1
    invoke-super {p0, p1}, Lpux;->activate(Lpsq;)V

    .line 81
    .line 82
    .line 83
    invoke-direct {p0}, Lpsd;->as()V

    .line 84
    .line 85
    .line 86
    invoke-virtual {p0}, Lpsd;->O()V

    .line 87
    .line 88
    .line 89
    iget-object p1, p0, Lpsd;->m:Lpmq;

    .line 90
    .line 91
    if-eqz p1, :cond_3

    .line 92
    .line 93
    iget-boolean p1, p0, Lpsd;->t:Z

    .line 94
    .line 95
    if-eqz p1, :cond_2

    .line 96
    .line 97
    invoke-virtual {p0, v0}, Lpux;->Y(Z)V

    .line 98
    .line 99
    .line 100
    :cond_2
    iget-object p0, p0, Lpsd;->F:Lprf;

    .line 101
    .line 102
    const p1, 0x7f0b05e8

    .line 103
    .line 104
    .line 105
    invoke-virtual {p0, p1}, Lprf;->d(I)V

    .line 106
    .line 107
    .line 108
    invoke-virtual {v2}, Lptv;->I()Landroid/content/Context;

    .line 109
    .line 110
    .line 111
    move-result-object p1

    .line 112
    invoke-virtual {p0, p1}, Lprf;->c(Landroid/content/Context;)V

    .line 113
    .line 114
    .line 115
    :cond_3
    return-void
.end method

.method public final ad()Z
    .locals 8

    .line 1
    iget-object v0, p0, Lpsd;->l:Lptv;

    .line 2
    .line 3
    iget-object v1, p0, Lpsd;->p:Lpjl;

    .line 4
    .line 5
    invoke-virtual {v0}, Lptv;->K()Lpnt;

    .line 6
    .line 7
    .line 8
    move-result-object v2

    .line 9
    const/4 v3, 0x0

    .line 10
    if-eqz v1, :cond_3

    .line 11
    .line 12
    if-eqz v2, :cond_3

    .line 13
    .line 14
    invoke-interface {v1}, Lpjl;->f()Z

    .line 15
    .line 16
    .line 17
    move-result v2

    .line 18
    if-eqz v2, :cond_3

    .line 19
    .line 20
    iget-object v2, p0, Lpsd;->x:Lptl;

    .line 21
    .line 22
    if-eqz v2, :cond_3

    .line 23
    .line 24
    invoke-virtual {v2}, Lptl;->m()I

    .line 25
    .line 26
    .line 27
    move-result v4

    .line 28
    invoke-virtual {v2}, Lptl;->i()I

    .line 29
    .line 30
    .line 31
    move-result v5

    .line 32
    iget-object v6, p0, Lpsd;->x:Lptl;

    .line 33
    .line 34
    if-nez v6, :cond_0

    .line 35
    .line 36
    invoke-static {}, Lpvr;->p()V

    .line 37
    .line 38
    .line 39
    new-instance v0, Lpjj;

    .line 40
    .line 41
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 42
    .line 43
    .line 44
    invoke-virtual {v0}, Lpjj;->a()Lpjk;

    .line 45
    .line 46
    .line 47
    move-result-object v0

    .line 48
    goto :goto_1

    .line 49
    :cond_0
    invoke-virtual {v0}, Lptv;->K()Lpnt;

    .line 50
    .line 51
    .line 52
    move-result-object v0

    .line 53
    invoke-virtual {p0, v0}, Lpsd;->C(Lpnt;)F

    .line 54
    .line 55
    .line 56
    move-result v0

    .line 57
    new-instance v6, Lpjj;

    .line 58
    .line 59
    invoke-direct {v6}, Ljava/lang/Object;-><init>()V

    .line 60
    .line 61
    .line 62
    invoke-virtual {p0}, Lpsd;->c()Landroid/graphics/Rect;

    .line 63
    .line 64
    .line 65
    move-result-object v7

    .line 66
    iput-object v7, v6, Lpjj;->a:Landroid/graphics/Rect;

    .line 67
    .line 68
    iget-object v7, p0, Lpsd;->e:Landroid/graphics/Rect;

    .line 69
    .line 70
    iput-object v7, v6, Lpjj;->b:Landroid/graphics/Rect;

    .line 71
    .line 72
    invoke-virtual {p0}, Lpsd;->H()Lpsc;

    .line 73
    .line 74
    .line 75
    move-result-object v7

    .line 76
    iget v7, v7, Lpsc;->a:F

    .line 77
    .line 78
    invoke-virtual {v6, v7}, Lpjj;->d(F)V

    .line 79
    .line 80
    .line 81
    invoke-virtual {p0}, Lpux;->ak()Lptl;

    .line 82
    .line 83
    .line 84
    move-result-object v7

    .line 85
    invoke-virtual {v7}, Lptl;->j()I

    .line 86
    .line 87
    .line 88
    move-result v7

    .line 89
    invoke-virtual {v6, v7}, Lpjj;->e(I)V

    .line 90
    .line 91
    .line 92
    invoke-virtual {p0}, Lpux;->ak()Lptl;

    .line 93
    .line 94
    .line 95
    move-result-object v7

    .line 96
    invoke-virtual {v7}, Lptl;->m()I

    .line 97
    .line 98
    .line 99
    move-result v7

    .line 100
    invoke-virtual {v6, v7}, Lpjj;->b(I)V

    .line 101
    .line 102
    .line 103
    invoke-virtual {p0}, Lpux;->ak()Lptl;

    .line 104
    .line 105
    .line 106
    move-result-object v7

    .line 107
    invoke-virtual {v7}, Lptl;->i()I

    .line 108
    .line 109
    .line 110
    move-result v7

    .line 111
    invoke-virtual {v6, v7}, Lpjj;->c(I)V

    .line 112
    .line 113
    .line 114
    float-to-int v0, v0

    .line 115
    invoke-virtual {v6, v0}, Lpjj;->f(I)V

    .line 116
    .line 117
    .line 118
    iget-object v0, p0, Lpsd;->p:Lpjl;

    .line 119
    .line 120
    if-eqz v0, :cond_1

    .line 121
    .line 122
    invoke-interface {v0}, Lpjl;->g()Z

    .line 123
    .line 124
    .line 125
    move-result v7

    .line 126
    if-eqz v7, :cond_1

    .line 127
    .line 128
    invoke-interface {v0}, Lpjl;->b()I

    .line 129
    .line 130
    .line 131
    move-result v0

    .line 132
    goto :goto_0

    .line 133
    :cond_1
    invoke-virtual {p0}, Lpux;->ak()Lptl;

    .line 134
    .line 135
    .line 136
    move-result-object v0

    .line 137
    invoke-virtual {v0}, Lptl;->h()I

    .line 138
    .line 139
    .line 140
    move-result v0

    .line 141
    :goto_0
    invoke-virtual {v6, v0}, Lpjj;->g(I)V

    .line 142
    .line 143
    .line 144
    invoke-virtual {p0}, Lpux;->ak()Lptl;

    .line 145
    .line 146
    .line 147
    move-result-object v0

    .line 148
    invoke-virtual {v0}, Lptl;->k()I

    .line 149
    .line 150
    .line 151
    move-result v0

    .line 152
    invoke-virtual {v6, v0}, Lpjj;->h(I)V

    .line 153
    .line 154
    .line 155
    invoke-virtual {v6}, Lpjj;->a()Lpjk;

    .line 156
    .line 157
    .line 158
    move-result-object v0

    .line 159
    :goto_1
    invoke-interface {v1, v0}, Lpjl;->c(Lpjk;)Landroid/graphics/Point;

    .line 160
    .line 161
    .line 162
    move-result-object v0

    .line 163
    if-eqz v0, :cond_3

    .line 164
    .line 165
    new-instance v1, Lpsa;

    .line 166
    .line 167
    const/4 v6, 0x4

    .line 168
    invoke-direct {v1, v0, v6}, Lpsa;-><init>(Ljava/lang/Object;I)V

    .line 169
    .line 170
    .line 171
    iput-object v1, v2, Lptl;->a:Lwsj;

    .line 172
    .line 173
    new-instance v1, Lhnm;

    .line 174
    .line 175
    const/4 v6, 0x6

    .line 176
    invoke-direct {v1, p0, v0, v6}, Lhnm;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 177
    .line 178
    .line 179
    iput-object v1, v2, Lptl;->b:Lwsj;

    .line 180
    .line 181
    invoke-virtual {v2}, Lptl;->m()I

    .line 182
    .line 183
    .line 184
    move-result p0

    .line 185
    if-ne p0, v4, :cond_2

    .line 186
    .line 187
    invoke-virtual {v2}, Lptl;->i()I

    .line 188
    .line 189
    .line 190
    move-result p0

    .line 191
    if-eq p0, v5, :cond_3

    .line 192
    .line 193
    :cond_2
    const/4 v3, 0x1

    .line 194
    :cond_3
    return v3
.end method

.method public final ae()Z
    .locals 0

    .line 1
    iget-boolean p0, p0, Lpsd;->P:Z

    .line 2
    .line 3
    return p0
.end method

.method public final af()Lpmq;
    .locals 5

    .line 1
    iget-object v0, p0, Lpsd;->l:Lptv;

    .line 2
    .line 3
    invoke-virtual {v0}, Lptv;->I()Landroid/content/Context;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    invoke-virtual {v0}, Lptv;->N()Lqxf;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    iget-object v2, p0, Lpsd;->K:Lpus;

    .line 12
    .line 13
    if-nez v2, :cond_1

    .line 14
    .line 15
    iget-object v2, p0, Lpsd;->h:Landroid/view/View;

    .line 16
    .line 17
    if-eqz v2, :cond_0

    .line 18
    .line 19
    iget-object v3, p0, Lpsd;->u:Landroid/view/View$OnLayoutChangeListener;

    .line 20
    .line 21
    invoke-virtual {v2, v3}, Landroid/view/View;->removeOnLayoutChangeListener(Landroid/view/View$OnLayoutChangeListener;)V

    .line 22
    .line 23
    .line 24
    :cond_0
    new-instance v2, Lpus;

    .line 25
    .line 26
    new-instance v3, Lpog;

    .line 27
    .line 28
    const/16 v4, 0xe

    .line 29
    .line 30
    invoke-direct {v3, p0, v4}, Lpog;-><init>(Ljava/lang/Object;I)V

    .line 31
    .line 32
    .line 33
    const v4, 0x7f0e0137

    .line 34
    .line 35
    .line 36
    invoke-direct {v2, v1, v0, v3, v4}, Lpus;-><init>(Landroid/content/Context;Lqxf;Ljava/lang/Runnable;I)V

    .line 37
    .line 38
    .line 39
    iput-object v2, p0, Lpsd;->K:Lpus;

    .line 40
    .line 41
    :cond_1
    iget-object v0, v2, Lpus;->a:Lpmq;

    .line 42
    .line 43
    invoke-virtual {p0, v0}, Lpqz;->iL(Lpmq;)V

    .line 44
    .line 45
    .line 46
    iget-object v1, p0, Lpsd;->h:Landroid/view/View;

    .line 47
    .line 48
    const/4 v2, 0x0

    .line 49
    if-eqz v1, :cond_2

    .line 50
    .line 51
    const v3, 0x7f0b02d8

    .line 52
    .line 53
    .line 54
    invoke-virtual {v1, v3}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 55
    .line 56
    .line 57
    move-result-object v1

    .line 58
    check-cast v1, Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;

    .line 59
    .line 60
    goto :goto_0

    .line 61
    :cond_2
    move-object v1, v2

    .line 62
    :goto_0
    iput-object v1, p0, Lpsd;->L:Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;

    .line 63
    .line 64
    iget-object v1, p0, Lpsd;->F:Lprf;

    .line 65
    .line 66
    invoke-virtual {v1, v0}, Lprf;->e(Lpmq;)V

    .line 67
    .line 68
    .line 69
    iget-object v0, p0, Lpsd;->K:Lpus;

    .line 70
    .line 71
    if-eqz v0, :cond_3

    .line 72
    .line 73
    invoke-virtual {v0}, Lpus;->a()V

    .line 74
    .line 75
    .line 76
    :cond_3
    iget-object p0, p0, Lpsd;->K:Lpus;

    .line 77
    .line 78
    if-eqz p0, :cond_4

    .line 79
    .line 80
    iget-object v2, p0, Lpus;->a:Lpmq;

    .line 81
    .line 82
    :cond_4
    return-object v2
.end method

.method public final ah(J)V
    .locals 3

    .line 1
    iget-object v0, p0, Lpsd;->l:Lptv;

    .line 2
    .line 3
    iget-object p0, p0, Lpsd;->F:Lprf;

    .line 4
    .line 5
    invoke-virtual {v0}, Lptv;->I()Landroid/content/Context;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    iget-wide v1, p0, Lprf;->d:J

    .line 10
    .line 11
    cmp-long v1, v1, p1

    .line 12
    .line 13
    if-eqz v1, :cond_0

    .line 14
    .line 15
    iput-wide p1, p0, Lprf;->d:J

    .line 16
    .line 17
    iget-object p1, p0, Lprf;->f:Landroid/view/View;

    .line 18
    .line 19
    if-eqz p1, :cond_0

    .line 20
    .line 21
    invoke-virtual {p0, v0}, Lprf;->b(Landroid/content/Context;)V

    .line 22
    .line 23
    .line 24
    :cond_0
    return-void
.end method

.method public final ai()Lpjh;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return-object p0
.end method

.method public final b()I
    .locals 0

    .line 1
    const p0, 0x7f140d0b

    .line 2
    .line 3
    .line 4
    return p0
.end method

.method public final c()Landroid/graphics/Rect;
    .locals 1

    .line 1
    invoke-virtual {p0}, Lpsd;->k()Lpsu;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    iget-object p0, p0, Lpsd;->e:Landroid/graphics/Rect;

    .line 6
    .line 7
    invoke-interface {v0, p0}, Lpsu;->a(Landroid/graphics/Rect;)Landroid/graphics/Rect;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    return-object p0
.end method

.method public final d()I
    .locals 0

    .line 1
    const p0, 0x7f140391

    .line 2
    .line 3
    .line 4
    return p0
.end method

.method public dump(Landroid/util/Printer;Z)V
    .locals 3

    .line 1
    invoke-super {p0, p1, p2}, Lpux;->dump(Landroid/util/Printer;Z)V

    .line 2
    .line 3
    .line 4
    iget-boolean v0, p0, Lpsd;->J:Z

    .line 5
    .line 6
    new-instance v1, Ljava/lang/StringBuilder;

    .line 7
    .line 8
    const-string v2, "isActivated="

    .line 9
    .line 10
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 14
    .line 15
    .line 16
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    invoke-interface {p1, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 21
    .line 22
    .line 23
    iget-object v0, p0, Lpsd;->N:Lpsc;

    .line 24
    .line 25
    if-nez v0, :cond_0

    .line 26
    .line 27
    const/4 v0, 0x0

    .line 28
    :cond_0
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 29
    .line 30
    .line 31
    move-result-object v0

    .line 32
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 33
    .line 34
    .line 35
    move-result-object v0

    .line 36
    const-string v1, "modeSpecificValues="

    .line 37
    .line 38
    invoke-virtual {v1, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 39
    .line 40
    .line 41
    move-result-object v0

    .line 42
    invoke-interface {p1, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 43
    .line 44
    .line 45
    iget-boolean v0, p0, Lpsd;->P:Z

    .line 46
    .line 47
    new-instance v1, Ljava/lang/StringBuilder;

    .line 48
    .line 49
    const-string v2, "userAdjustedKeyboardSize "

    .line 50
    .line 51
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 52
    .line 53
    .line 54
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 55
    .line 56
    .line 57
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 58
    .line 59
    .line 60
    move-result-object v0

    .line 61
    invoke-interface {p1, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 62
    .line 63
    .line 64
    iget-object p0, p0, Lpsd;->p:Lpjl;

    .line 65
    .line 66
    if-eqz p0, :cond_1

    .line 67
    .line 68
    invoke-interface {p0, p1, p2}, Lpjl;->dump(Landroid/util/Printer;Z)V

    .line 69
    .line 70
    .line 71
    :cond_1
    return-void
.end method

.method public final e()Landroid/view/View;
    .locals 0

    .line 1
    iget-object p0, p0, Lpsd;->m:Lpmq;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    iget-object p0, p0, Lpmq;->d:Landroid/view/View;

    .line 6
    .line 7
    goto :goto_0

    .line 8
    :cond_0
    const/4 p0, 0x0

    .line 9
    :goto_0
    return-object p0
.end method

.method public final g()V
    .locals 4

    .line 1
    iget-object v0, p0, Lpsd;->x:Lptl;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v1, v0, Lptl;->h:Laawz;

    .line 6
    .line 7
    invoke-virtual {v1}, Laawz;->O()V

    .line 8
    .line 9
    .line 10
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 11
    .line 12
    check-cast v2, Lpvh;

    .line 13
    .line 14
    sget-object v3, Lpvh;->a:Lpvh;

    .line 15
    .line 16
    iget v3, v2, Lpvh;->b:I

    .line 17
    .line 18
    and-int/lit8 v3, v3, -0x3

    .line 19
    .line 20
    iput v3, v2, Lpvh;->b:I

    .line 21
    .line 22
    const/4 v3, 0x0

    .line 23
    iput v3, v2, Lpvh;->d:F

    .line 24
    .line 25
    invoke-virtual {v1}, Laawz;->O()V

    .line 26
    .line 27
    .line 28
    iget-object v1, v1, Laawz;->b:Laaxe;

    .line 29
    .line 30
    check-cast v1, Lpvh;

    .line 31
    .line 32
    iget v2, v1, Lpvh;->b:I

    .line 33
    .line 34
    and-int/lit8 v2, v2, -0x5

    .line 35
    .line 36
    iput v2, v1, Lpvh;->b:I

    .line 37
    .line 38
    iput v3, v1, Lpvh;->e:F

    .line 39
    .line 40
    const/4 v1, 0x0

    .line 41
    iput-object v1, v0, Lptl;->a:Lwsj;

    .line 42
    .line 43
    iput-object v1, v0, Lptl;->b:Lwsj;

    .line 44
    .line 45
    invoke-virtual {p0}, Lpux;->al()V

    .line 46
    .line 47
    .line 48
    invoke-virtual {p0}, Lpux;->iA()V

    .line 49
    .line 50
    .line 51
    iget-object p0, p0, Lpsd;->l:Lptv;

    .line 52
    .line 53
    invoke-virtual {p0}, Lptv;->Q()V

    .line 54
    .line 55
    .line 56
    :cond_0
    return-void
.end method

.method public final h()V
    .locals 1

    .line 1
    iget-boolean v0, p0, Lpsd;->t:Z

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Lpux;->N()V

    .line 6
    .line 7
    .line 8
    :cond_0
    const/4 v0, 0x1

    .line 9
    iput-boolean v0, p0, Lpsd;->O:Z

    .line 10
    .line 11
    invoke-virtual {p0}, Lpux;->al()V

    .line 12
    .line 13
    .line 14
    invoke-virtual {p0}, Lpux;->iA()V

    .line 15
    .line 16
    .line 17
    return-void
.end method

.method public final i()I
    .locals 0

    .line 1
    const/4 p0, 0x3

    .line 2
    return p0
.end method

.method public final j()I
    .locals 0

    .line 1
    const p0, 0x7f1403de

    .line 2
    .line 3
    .line 4
    return p0
.end method

.method public final k()Lpsu;
    .locals 6

    .line 1
    new-instance v0, Lprz;

    .line 2
    .line 3
    invoke-virtual {p0}, Lpsd;->H()Lpsc;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    iget v2, v1, Lpsc;->e:I

    .line 8
    .line 9
    iget v3, p0, Lpsd;->k:I

    .line 10
    .line 11
    invoke-virtual {p0}, Lpsd;->H()Lpsc;

    .line 12
    .line 13
    .line 14
    move-result-object v1

    .line 15
    iget v4, v1, Lpsc;->g:I

    .line 16
    .line 17
    iget-object v1, p0, Lpsd;->b:Landroid/content/Context;

    .line 18
    .line 19
    iget-boolean v5, p0, Lpsd;->Q:Z

    .line 20
    .line 21
    invoke-direct/range {v0 .. v5}, Lprz;-><init>(Landroid/content/Context;IIIZ)V

    .line 22
    .line 23
    .line 24
    return-object v0
.end method

.method public final l()Lpte;
    .locals 4

    .line 1
    iget-object v0, p0, Lpsd;->x:Lptl;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    invoke-static {}, Lpvr;->p()V

    .line 6
    .line 7
    .line 8
    invoke-static {}, Lptf;->a()Lpte;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    invoke-super {p0}, Lpux;->l()Lpte;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    new-instance v1, Lpsa;

    .line 18
    .line 19
    const/4 v2, 0x5

    .line 20
    invoke-direct {v1, p0, v2}, Lpsa;-><init>(Ljava/lang/Object;I)V

    .line 21
    .line 22
    .line 23
    iput-object v1, v0, Lpte;->b:Lwsj;

    .line 24
    .line 25
    new-instance v1, Lpsa;

    .line 26
    .line 27
    const/4 v2, 0x6

    .line 28
    invoke-direct {v1, p0, v2}, Lpsa;-><init>(Ljava/lang/Object;I)V

    .line 29
    .line 30
    .line 31
    iput-object v1, v0, Lpte;->c:Lwsj;

    .line 32
    .line 33
    new-instance v1, Lpsa;

    .line 34
    .line 35
    const/4 v2, 0x7

    .line 36
    invoke-direct {v1, p0, v2}, Lpsa;-><init>(Ljava/lang/Object;I)V

    .line 37
    .line 38
    .line 39
    iput-object v1, v0, Lpte;->d:Lwsj;

    .line 40
    .line 41
    new-instance v1, Ljsg;

    .line 42
    .line 43
    const/16 v2, 0x13

    .line 44
    .line 45
    invoke-direct {v1, p0, v2}, Ljsg;-><init>(Ljava/lang/Object;I)V

    .line 46
    .line 47
    .line 48
    iput-object v1, v0, Lpte;->l:Lwsj;

    .line 49
    .line 50
    new-instance v1, Ljsg;

    .line 51
    .line 52
    const/16 v2, 0x14

    .line 53
    .line 54
    invoke-direct {v1, p0, v2}, Ljsg;-><init>(Ljava/lang/Object;I)V

    .line 55
    .line 56
    .line 57
    iput-object v1, v0, Lpte;->p:Lwsj;

    .line 58
    .line 59
    new-instance v1, Lpsa;

    .line 60
    .line 61
    const/4 v3, 0x1

    .line 62
    invoke-direct {v1, p0, v3}, Lpsa;-><init>(Ljava/lang/Object;I)V

    .line 63
    .line 64
    .line 65
    iput-object v1, v0, Lpte;->h:Lwsj;

    .line 66
    .line 67
    new-instance v1, Lpsa;

    .line 68
    .line 69
    const/4 v3, 0x0

    .line 70
    invoke-direct {v1, p0, v3}, Lpsa;-><init>(Ljava/lang/Object;I)V

    .line 71
    .line 72
    .line 73
    iput-object v1, v0, Lpte;->j:Lwsj;

    .line 74
    .line 75
    new-instance v1, Lpsa;

    .line 76
    .line 77
    const/4 v3, 0x2

    .line 78
    invoke-direct {v1, p0, v3}, Lpsa;-><init>(Ljava/lang/Object;I)V

    .line 79
    .line 80
    .line 81
    iput-object v1, v0, Lpte;->t:Lwsj;

    .line 82
    .line 83
    new-instance p0, Lepn;

    .line 84
    .line 85
    invoke-direct {p0, v2}, Lepn;-><init>(I)V

    .line 86
    .line 87
    .line 88
    iput-object p0, v0, Lpte;->u:Lwsj;

    .line 89
    .line 90
    move-object p0, v0

    .line 91
    :goto_0
    return-object p0
.end method

.method public final m()Lpub;
    .locals 2

    .line 1
    new-instance v0, Lpsg;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    invoke-direct {v0, p0, v1}, Lpsg;-><init>(Lpsd;I)V

    .line 5
    .line 6
    .line 7
    return-object v0
.end method

.method public final n()Lpuc;
    .locals 3

    .line 1
    new-instance v0, Lpua;

    .line 2
    .line 3
    invoke-direct {v0}, Lpua;-><init>()V

    .line 4
    .line 5
    .line 6
    iget-object v1, p0, Lpsd;->b:Landroid/content/Context;

    .line 7
    .line 8
    iput-object v1, v0, Lpua;->a:Landroid/content/Context;

    .line 9
    .line 10
    iget-object v1, p0, Lpsd;->a:Lqhw;

    .line 11
    .line 12
    iput-object v1, v0, Lpua;->b:Lqhw;

    .line 13
    .line 14
    new-instance v1, Lpsg;

    .line 15
    .line 16
    const/4 v2, 0x1

    .line 17
    invoke-direct {v1, p0, v2}, Lpsg;-><init>(Lpsd;I)V

    .line 18
    .line 19
    .line 20
    iput-object v1, v0, Lpua;->c:Lpub;

    .line 21
    .line 22
    invoke-virtual {v0}, Lpua;->a()V

    .line 23
    .line 24
    .line 25
    new-instance p0, Lpuc;

    .line 26
    .line 27
    invoke-direct {p0, v0}, Lpuc;-><init>(Lpua;)V

    .line 28
    .line 29
    .line 30
    return-object p0
.end method

.method public final o()V
    .locals 2

    .line 1
    const/4 v0, 0x1

    .line 2
    iput-boolean v0, p0, Lpsd;->O:Z

    .line 3
    .line 4
    invoke-virtual {p0}, Lpux;->iA()V

    .line 5
    .line 6
    .line 7
    iget-boolean v1, p0, Lpsd;->t:Z

    .line 8
    .line 9
    if-eqz v1, :cond_0

    .line 10
    .line 11
    invoke-virtual {p0}, Lpux;->iJ()Z

    .line 12
    .line 13
    .line 14
    move-result v1

    .line 15
    if-nez v1, :cond_1

    .line 16
    .line 17
    :cond_0
    invoke-virtual {p0, v0}, Lpux;->Y(Z)V

    .line 18
    .line 19
    .line 20
    :cond_1
    return-void
.end method

.method public final p()Z
    .locals 1

    .line 1
    invoke-direct {p0}, Lpsd;->at()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-direct {p0}, Lpsd;->au()Z

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    if-nez p0, :cond_0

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

.method public final r()V
    .locals 2

    .line 1
    invoke-super {p0}, Lpux;->r()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lpsd;->I:Lpsk;

    .line 5
    .line 6
    const/4 v1, 0x0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    iput-boolean v1, v0, Lpsk;->a:Z

    .line 10
    .line 11
    :cond_0
    iput-boolean v1, p0, Lpsd;->J:Z

    .line 12
    .line 13
    iput-boolean v1, p0, Lpsd;->t:Z

    .line 14
    .line 15
    invoke-direct {p0, v1}, Lpsd;->ar(Z)V

    .line 16
    .line 17
    .line 18
    iget-object v0, p0, Lpsd;->F:Lprf;

    .line 19
    .line 20
    invoke-virtual {v0, v1}, Lprf;->d(I)V

    .line 21
    .line 22
    .line 23
    invoke-virtual {p0}, Lpux;->N()V

    .line 24
    .line 25
    .line 26
    invoke-direct {p0}, Lpsd;->an()V

    .line 27
    .line 28
    .line 29
    iget-object v0, p0, Lpsd;->K:Lpus;

    .line 30
    .line 31
    if-eqz v0, :cond_1

    .line 32
    .line 33
    invoke-direct {p0}, Lpsd;->am()V

    .line 34
    .line 35
    .line 36
    :cond_1
    const/4 v0, 0x0

    .line 37
    iput-object v0, p0, Lpsd;->o:Lpqx;

    .line 38
    .line 39
    iput-object v0, p0, Lpsd;->N:Lpsc;

    .line 40
    .line 41
    iput-object v0, p0, Lpsd;->p:Lpjl;

    .line 42
    .line 43
    invoke-virtual {p0}, Lpsd;->L()V

    .line 44
    .line 45
    .line 46
    iget-object p0, p0, Lpsd;->c:Lqzm;

    .line 47
    .line 48
    sget-object v0, Lprd;->a:Lj$/time/Duration;

    .line 49
    .line 50
    const-string v0, "exit_floating_keyboard_hint_shown_times"

    .line 51
    .line 52
    const v1, 0x7fffffff

    .line 53
    .line 54
    .line 55
    invoke-virtual {p0, v0, v1}, Lcgm;->g(Ljava/lang/String;I)V

    .line 56
    .line 57
    .line 58
    return-void
.end method

.method public final s()V
    .locals 1

    .line 1
    iget-boolean v0, p0, Lpsd;->t:Z

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Lpux;->N()V

    .line 6
    .line 7
    .line 8
    :cond_0
    invoke-direct {p0}, Lpsd;->ap()V

    .line 9
    .line 10
    .line 11
    const/4 v0, 0x0

    .line 12
    iput-boolean v0, p0, Lpsd;->O:Z

    .line 13
    .line 14
    invoke-virtual {p0}, Lpux;->iB()V

    .line 15
    .line 16
    .line 17
    return-void
.end method

.method public setKeyboardCustomization(Landroid/content/Context;Lpjl;)V
    .locals 4

    .line 1
    sget-object p1, Lpsd;->D:Lxhg;

    .line 2
    .line 3
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    check-cast p1, Lxhd;

    .line 8
    .line 9
    const/16 v0, 0x382

    .line 10
    .line 11
    const-string v1, "FloatingModeController.java"

    .line 12
    .line 13
    const-string v2, "com/google/android/libraries/inputmethod/keyboardmode/FloatingModeController"

    .line 14
    .line 15
    const-string v3, "setKeyboardCustomization"

    .line 16
    .line 17
    invoke-interface {p1, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object p1

    .line 21
    check-cast p1, Lxhd;

    .line 22
    .line 23
    iget-object v0, p0, Lpsd;->p:Lpjl;

    .line 24
    .line 25
    iget-boolean v1, p0, Lpsd;->J:Z

    .line 26
    .line 27
    invoke-static {v1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 28
    .line 29
    .line 30
    move-result-object v1

    .line 31
    const-string v2, "Setting keyboard customization: %s->%s, isActivated=%s"

    .line 32
    .line 33
    invoke-interface {p1, v2, v0, p2, v1}, Lxhd;->O(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 34
    .line 35
    .line 36
    if-nez p2, :cond_2

    .line 37
    .line 38
    iget-object p2, p0, Lpsd;->I:Lpsk;

    .line 39
    .line 40
    if-eqz p2, :cond_0

    .line 41
    .line 42
    invoke-virtual {p2}, Lpsk;->f()Z

    .line 43
    .line 44
    .line 45
    move-result p1

    .line 46
    if-eqz p1, :cond_0

    .line 47
    .line 48
    iget-boolean p1, p0, Lpsd;->n:Z

    .line 49
    .line 50
    if-eqz p1, :cond_2

    .line 51
    .line 52
    :cond_0
    iget-object p1, p0, Lpsd;->o:Lpqx;

    .line 53
    .line 54
    if-nez p1, :cond_1

    .line 55
    .line 56
    new-instance p1, Lpqx;

    .line 57
    .line 58
    invoke-direct {p1}, Lpqx;-><init>()V

    .line 59
    .line 60
    .line 61
    iput-object p1, p0, Lpsd;->o:Lpqx;

    .line 62
    .line 63
    :cond_1
    move-object p2, p1

    .line 64
    :cond_2
    iput-object p2, p0, Lpsd;->p:Lpjl;

    .line 65
    .line 66
    iget-boolean p1, p0, Lpsd;->J:Z

    .line 67
    .line 68
    if-eqz p1, :cond_3

    .line 69
    .line 70
    iget-object p1, p0, Lpsd;->x:Lptl;

    .line 71
    .line 72
    if-eqz p1, :cond_3

    .line 73
    .line 74
    invoke-virtual {p0}, Lpsd;->O()V

    .line 75
    .line 76
    .line 77
    invoke-virtual {p0}, Lpqz;->y()V

    .line 78
    .line 79
    .line 80
    :cond_3
    return-void
.end method

.method public final u()V
    .locals 2

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-boolean v0, p0, Lpsd;->J:Z

    .line 3
    .line 4
    iput-boolean v0, p0, Lpsd;->t:Z

    .line 5
    .line 6
    invoke-direct {p0, v0}, Lpsd;->ar(Z)V

    .line 7
    .line 8
    .line 9
    iget-object v1, p0, Lpsd;->F:Lprf;

    .line 10
    .line 11
    invoke-virtual {v1, v0}, Lprf;->d(I)V

    .line 12
    .line 13
    .line 14
    invoke-virtual {p0}, Lpux;->N()V

    .line 15
    .line 16
    .line 17
    invoke-direct {p0}, Lpsd;->an()V

    .line 18
    .line 19
    .line 20
    invoke-direct {p0}, Lpsd;->am()V

    .line 21
    .line 22
    .line 23
    invoke-virtual {p0}, Lpsd;->L()V

    .line 24
    .line 25
    .line 26
    const/4 v0, 0x0

    .line 27
    iput-object v0, p0, Lpsd;->o:Lpqx;

    .line 28
    .line 29
    invoke-super {p0}, Lpux;->u()V

    .line 30
    .line 31
    .line 32
    return-void
.end method

.method public final v()V
    .locals 1

    .line 1
    iget-object v0, p0, Lpsd;->K:Lpus;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-direct {p0}, Lpsd;->am()V

    .line 6
    .line 7
    .line 8
    invoke-super {p0}, Lpux;->v()V

    .line 9
    .line 10
    .line 11
    :cond_0
    return-void
.end method

.method public final w()V
    .locals 2

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-direct {p0, v0}, Lpsd;->ar(Z)V

    .line 3
    .line 4
    .line 5
    iget-boolean v0, p0, Lpsd;->J:Z

    .line 6
    .line 7
    if-eqz v0, :cond_1

    .line 8
    .line 9
    iget-object v0, p0, Lpsd;->K:Lpus;

    .line 10
    .line 11
    if-eqz v0, :cond_0

    .line 12
    .line 13
    invoke-virtual {v0}, Lpus;->b()V

    .line 14
    .line 15
    .line 16
    :cond_0
    invoke-direct {p0}, Lpsd;->ao()V

    .line 17
    .line 18
    .line 19
    iget-object v0, p0, Lpsd;->F:Lprf;

    .line 20
    .line 21
    const v1, 0x7f0b05e8

    .line 22
    .line 23
    .line 24
    invoke-virtual {v0, v1}, Lprf;->d(I)V

    .line 25
    .line 26
    .line 27
    :cond_1
    invoke-super {p0}, Lpux;->w()V

    .line 28
    .line 29
    .line 30
    iget-boolean v0, p0, Lpsd;->J:Z

    .line 31
    .line 32
    if-eqz v0, :cond_2

    .line 33
    .line 34
    iget-boolean v0, p0, Lpsd;->t:Z

    .line 35
    .line 36
    if-eqz v0, :cond_2

    .line 37
    .line 38
    const/4 v0, 0x1

    .line 39
    invoke-virtual {p0, v0}, Lpux;->Y(Z)V

    .line 40
    .line 41
    .line 42
    :cond_2
    return-void
.end method

.method public final x(Landroid/graphics/Rect;I)V
    .locals 1

    .line 1
    invoke-virtual {p0}, Lpsd;->k()Lpsu;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    iput-object v0, p0, Lpsd;->j:Lpsu;

    .line 6
    .line 7
    invoke-super {p0, p1, p2}, Lpux;->x(Landroid/graphics/Rect;I)V

    .line 8
    .line 9
    .line 10
    invoke-direct {p0}, Lpsd;->as()V

    .line 11
    .line 12
    .line 13
    iget-boolean p1, p0, Lpsd;->n:Z

    .line 14
    .line 15
    if-nez p1, :cond_0

    .line 16
    .line 17
    invoke-virtual {p0}, Lpsd;->O()V

    .line 18
    .line 19
    .line 20
    :cond_0
    return-void
.end method

.method public final y()V
    .locals 3

    .line 1
    iget-boolean v0, p0, Lpsd;->J:Z

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    invoke-super {p0}, Lpux;->y()V

    .line 6
    .line 7
    .line 8
    invoke-virtual {p0}, Lpsd;->X()V

    .line 9
    .line 10
    .line 11
    invoke-direct {p0}, Lpsd;->at()Z

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    const/4 v1, 0x0

    .line 16
    if-eqz v0, :cond_0

    .line 17
    .line 18
    sget-object v0, Lrvz;->b:Lomh;

    .line 19
    .line 20
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    check-cast v0, Ljava/lang/Boolean;

    .line 25
    .line 26
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 27
    .line 28
    .line 29
    move-result v0

    .line 30
    if-nez v0, :cond_0

    .line 31
    .line 32
    iget-object v0, p0, Lpsd;->l:Lptv;

    .line 33
    .line 34
    iget-object v0, v0, Lptv;->h:Landroid/view/inputmethod/EditorInfo;

    .line 35
    .line 36
    if-eqz v0, :cond_0

    .line 37
    .line 38
    sget-object v2, Lpvn;->l:Lomh;

    .line 39
    .line 40
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    .line 41
    .line 42
    .line 43
    move-result-object v2

    .line 44
    check-cast v2, Ljava/lang/String;

    .line 45
    .line 46
    iget-object v0, v0, Landroid/view/inputmethod/EditorInfo;->packageName:Ljava/lang/String;

    .line 47
    .line 48
    invoke-virtual {v2, v0}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    .line 49
    .line 50
    .line 51
    move-result v0

    .line 52
    if-eqz v0, :cond_0

    .line 53
    .line 54
    invoke-direct {p0}, Lpsd;->au()Z

    .line 55
    .line 56
    .line 57
    move-result v0

    .line 58
    if-nez v0, :cond_0

    .line 59
    .line 60
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 61
    .line 62
    const/16 v2, 0x24

    .line 63
    .line 64
    if-lt v0, v2, :cond_0

    .line 65
    .line 66
    const/4 v1, 0x1

    .line 67
    :cond_0
    iput-boolean v1, p0, Lpsd;->Q:Z

    .line 68
    .line 69
    iget-object p0, p0, Lpsd;->j:Lpsu;

    .line 70
    .line 71
    invoke-interface {p0, v1}, Lpsu;->b(Z)V

    .line 72
    .line 73
    .line 74
    :cond_1
    return-void
.end method

.method public final z()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method
