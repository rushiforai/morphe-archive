.class public final Lqwg;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/AutoCloseable;


# instance fields
.field public final a:Landroid/content/Context;

.field public final b:Lqhw;

.field public final c:Lpxm;

.field public final d:Ltpn;

.field public final e:Landroid/view/View;

.field public f:Landroid/view/View;

.field public g:Lqey;

.field public h:I

.field public final i:I

.field public final j:Landroid/util/SparseArray;

.field public final k:Lqxf;

.field public final l:Lmrd;

.field public m:J

.field public n:J

.field public o:J

.field public final p:Landroid/view/View;

.field public final q:Lqxg;

.field public r:Landroid/view/View;

.field public s:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

.field public t:Ljava/lang/Runnable;

.field public final u:Landroid/view/View$OnClickListener;

.field public final v:Lucg;


# direct methods
.method public constructor <init>(Landroid/content/Context;Lqhw;ILqxf;Lucg;Lmrd;Landroid/view/View;Lqxg;)V
    .locals 3

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Landroid/util/SparseArray;

    .line 5
    .line 6
    const/4 v1, 0x2

    .line 7
    invoke-direct {v0, v1}, Landroid/util/SparseArray;-><init>(I)V

    .line 8
    .line 9
    .line 10
    iput-object v0, p0, Lqwg;->j:Landroid/util/SparseArray;

    .line 11
    .line 12
    new-instance v1, Lpmp;

    .line 13
    .line 14
    const/16 v2, 0x13

    .line 15
    .line 16
    invoke-direct {v1, p0, v2}, Lpmp;-><init>(Ljava/lang/Object;I)V

    .line 17
    .line 18
    .line 19
    iput-object v1, p0, Lqwg;->u:Landroid/view/View$OnClickListener;

    .line 20
    .line 21
    iput-object p1, p0, Lqwg;->a:Landroid/content/Context;

    .line 22
    .line 23
    iput-object p2, p0, Lqwg;->b:Lqhw;

    .line 24
    .line 25
    invoke-static {}, Lpxk;->a()Lpxm;

    .line 26
    .line 27
    .line 28
    move-result-object p2

    .line 29
    iput-object p2, p0, Lqwg;->c:Lpxm;

    .line 30
    .line 31
    iput-object p4, p0, Lqwg;->k:Lqxf;

    .line 32
    .line 33
    iput-object p5, p0, Lqwg;->v:Lucg;

    .line 34
    .line 35
    iput-object p6, p0, Lqwg;->l:Lmrd;

    .line 36
    .line 37
    invoke-static {p1, p3}, Lslw;->k(Landroid/content/Context;I)I

    .line 38
    .line 39
    .line 40
    move-result p2

    .line 41
    iput p2, p0, Lqwg;->h:I

    .line 42
    .line 43
    iput p2, p0, Lqwg;->i:I

    .line 44
    .line 45
    new-instance p3, Ltpn;

    .line 46
    .line 47
    invoke-direct {p3, p1}, Ltpn;-><init>(Landroid/content/Context;)V

    .line 48
    .line 49
    .line 50
    iput-object p3, p0, Lqwg;->d:Ltpn;

    .line 51
    .line 52
    const/4 p4, 0x1

    .line 53
    invoke-virtual {p3, p4}, Ltpn;->setEnabled(Z)V

    .line 54
    .line 55
    .line 56
    const/4 p4, 0x0

    .line 57
    invoke-virtual {p3, p4}, Ltpn;->setClickable(Z)V

    .line 58
    .line 59
    .line 60
    new-instance p5, Lacjv;

    .line 61
    .line 62
    invoke-direct {p5, p0}, Lacjv;-><init>(Ljava/lang/Object;)V

    .line 63
    .line 64
    .line 65
    iput-object p5, p3, Ltpn;->a:Lacjv;

    .line 66
    .line 67
    const p5, 0x7f0b067c

    .line 68
    .line 69
    .line 70
    sget-object p6, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 71
    .line 72
    invoke-virtual {p3, p5, p6}, Ltpn;->setTag(ILjava/lang/Object;)V

    .line 73
    .line 74
    .line 75
    new-instance p5, Landroid/view/ViewGroup$LayoutParams;

    .line 76
    .line 77
    const/4 p6, -0x2

    .line 78
    invoke-direct {p5, p6, p6}, Landroid/view/ViewGroup$LayoutParams;-><init>(II)V

    .line 79
    .line 80
    .line 81
    invoke-virtual {p3, p5}, Ltpn;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 82
    .line 83
    .line 84
    new-instance p5, Landroid/view/View;

    .line 85
    .line 86
    invoke-direct {p5, p1}, Landroid/view/View;-><init>(Landroid/content/Context;)V

    .line 87
    .line 88
    .line 89
    iput-object p5, p0, Lqwg;->e:Landroid/view/View;

    .line 90
    .line 91
    invoke-virtual {p5, p4}, Landroid/view/View;->setClickable(Z)V

    .line 92
    .line 93
    .line 94
    const/16 p6, 0x8

    .line 95
    .line 96
    invoke-virtual {p5, p6}, Landroid/view/View;->setVisibility(I)V

    .line 97
    .line 98
    .line 99
    new-instance p6, Landroid/view/ViewGroup$LayoutParams;

    .line 100
    .line 101
    invoke-direct {p6, p4, p4}, Landroid/view/ViewGroup$LayoutParams;-><init>(II)V

    .line 102
    .line 103
    .line 104
    invoke-virtual {p5, p6}, Landroid/view/View;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 105
    .line 106
    .line 107
    if-eqz p2, :cond_0

    .line 108
    .line 109
    const/4 p4, 0x0

    .line 110
    invoke-static {p1, p2, p4}, Landroid/view/View;->inflate(Landroid/content/Context;ILandroid/view/ViewGroup;)Landroid/view/View;

    .line 111
    .line 112
    .line 113
    move-result-object p1

    .line 114
    iput-object p1, p0, Lqwg;->f:Landroid/view/View;

    .line 115
    .line 116
    invoke-virtual {p3, p1}, Ltpn;->addView(Landroid/view/View;)V

    .line 117
    .line 118
    .line 119
    iget-object p1, p0, Lqwg;->f:Landroid/view/View;

    .line 120
    .line 121
    invoke-virtual {v0, p2, p1}, Landroid/util/SparseArray;->put(ILjava/lang/Object;)V

    .line 122
    .line 123
    .line 124
    :cond_0
    invoke-virtual {p3, p5}, Ltpn;->addView(Landroid/view/View;)V

    .line 125
    .line 126
    .line 127
    iput-object p7, p0, Lqwg;->p:Landroid/view/View;

    .line 128
    .line 129
    iput-object p8, p0, Lqwg;->q:Lqxg;

    .line 130
    .line 131
    return-void
.end method

.method private final e()V
    .locals 3

    .line 1
    iget-object v0, p0, Lqwg;->r:Landroid/view/View;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v1, p0, Lqwg;->k:Lqxf;

    .line 6
    .line 7
    invoke-interface {v1, v0}, Lqxf;->A(Landroid/view/View;)Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-eqz v0, :cond_0

    .line 12
    .line 13
    iget-object p0, p0, Lqwg;->r:Landroid/view/View;

    .line 14
    .line 15
    const/4 v0, 0x0

    .line 16
    const/4 v2, 0x0

    .line 17
    invoke-interface {v1, p0, v0, v2}, Lqxf;->i(Landroid/view/View;Landroid/animation/Animator;Z)V

    .line 18
    .line 19
    .line 20
    :cond_0
    return-void
.end method


# virtual methods
.method public final a(J)V
    .locals 4

    .line 1
    iget-wide v0, p0, Lqwg;->n:J

    .line 2
    .line 3
    const-wide/16 v2, 0x0

    .line 4
    .line 5
    cmp-long v0, v0, v2

    .line 6
    .line 7
    if-nez v0, :cond_0

    .line 8
    .line 9
    iput-wide p1, p0, Lqwg;->n:J

    .line 10
    .line 11
    iput-wide v2, p0, Lqwg;->m:J

    .line 12
    .line 13
    :cond_0
    sget-boolean p1, Lmqs;->a:Z

    .line 14
    .line 15
    const/4 p2, 0x0

    .line 16
    const/4 v0, 0x0

    .line 17
    if-eqz p1, :cond_1

    .line 18
    .line 19
    iget-object p1, p0, Lqwg;->e:Landroid/view/View;

    .line 20
    .line 21
    const/16 v1, 0x8

    .line 22
    .line 23
    invoke-virtual {p1, v1}, Landroid/view/View;->setVisibility(I)V

    .line 24
    .line 25
    .line 26
    invoke-virtual {p1, p2}, Landroid/view/View;->setAccessibilityLiveRegion(I)V

    .line 27
    .line 28
    .line 29
    invoke-virtual {p1, v0}, Landroid/view/View;->setContentDescription(Ljava/lang/CharSequence;)V

    .line 30
    .line 31
    .line 32
    goto :goto_0

    .line 33
    :cond_1
    iget-object p1, p0, Lqwg;->k:Lqxf;

    .line 34
    .line 35
    iget-object v1, p0, Lqwg;->d:Ltpn;

    .line 36
    .line 37
    invoke-interface {p1, v1}, Lqxf;->A(Landroid/view/View;)Z

    .line 38
    .line 39
    .line 40
    move-result p1

    .line 41
    if-eqz p1, :cond_2

    .line 42
    .line 43
    iget-object p1, p0, Lqwg;->l:Lmrd;

    .line 44
    .line 45
    const v1, 0x7f1401ae

    .line 46
    .line 47
    .line 48
    new-array v2, p2, [Ljava/lang/Object;

    .line 49
    .line 50
    invoke-interface {p1, v1, v2}, Lmrd;->e(I[Ljava/lang/Object;)V

    .line 51
    .line 52
    .line 53
    :cond_2
    :goto_0
    iput-object v0, p0, Lqwg;->g:Lqey;

    .line 54
    .line 55
    iget-object p1, p0, Lqwg;->f:Landroid/view/View;

    .line 56
    .line 57
    check-cast p1, Ltpo;

    .line 58
    .line 59
    if-eqz p1, :cond_3

    .line 60
    .line 61
    invoke-interface {p1}, Ltpo;->d()V

    .line 62
    .line 63
    .line 64
    invoke-interface {p1}, Ltpo;->k()Z

    .line 65
    .line 66
    .line 67
    move-result v1

    .line 68
    if-eqz v1, :cond_3

    .line 69
    .line 70
    invoke-direct {p0}, Lqwg;->e()V

    .line 71
    .line 72
    .line 73
    :cond_3
    if-eqz p1, :cond_4

    .line 74
    .line 75
    iget-object v1, p0, Lqwg;->v:Lucg;

    .line 76
    .line 77
    invoke-interface {p1, v1}, Ltpo;->o(Lucg;)Landroid/animation/Animator;

    .line 78
    .line 79
    .line 80
    move-result-object p1

    .line 81
    goto :goto_1

    .line 82
    :cond_4
    move-object p1, v0

    .line 83
    :goto_1
    iget-object v1, p0, Lqwg;->k:Lqxf;

    .line 84
    .line 85
    iget-object v2, p0, Lqwg;->d:Ltpn;

    .line 86
    .line 87
    invoke-interface {v1, v2, p1, p2}, Lqxf;->l(Landroid/view/View;Landroid/animation/Animator;Z)V

    .line 88
    .line 89
    .line 90
    iput-object v0, p0, Lqwg;->s:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 91
    .line 92
    iput-object v0, p0, Lqwg;->t:Ljava/lang/Runnable;

    .line 93
    .line 94
    return-void
.end method

.method public final b()Z
    .locals 1

    .line 1
    iget-object v0, p0, Lqwg;->f:Landroid/view/View;

    .line 2
    .line 3
    check-cast v0, Ltpo;

    .line 4
    .line 5
    invoke-virtual {p0}, Lqwg;->d()Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    if-eqz p0, :cond_0

    .line 10
    .line 11
    invoke-interface {v0}, Ltpo;->g()Z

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

.method public final c(FFZ)Z
    .locals 1

    .line 1
    invoke-virtual {p0}, Lqwg;->b()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    iget-object v0, p0, Lqwg;->f:Landroid/view/View;

    .line 8
    .line 9
    check-cast v0, Ltpo;

    .line 10
    .line 11
    invoke-interface {v0, p1, p2, p3}, Ltpo;->a(FFZ)Lqey;

    .line 12
    .line 13
    .line 14
    move-result-object p1

    .line 15
    iput-object p1, p0, Lqwg;->g:Lqey;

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

.method public final close()V
    .locals 4

    .line 1
    invoke-direct {p0}, Lqwg;->e()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lqwg;->k:Lqxf;

    .line 5
    .line 6
    iget-object v1, p0, Lqwg;->d:Ltpn;

    .line 7
    .line 8
    const/4 v2, 0x1

    .line 9
    const/4 v3, 0x0

    .line 10
    invoke-interface {v0, v1, v3, v2}, Lqxf;->i(Landroid/view/View;Landroid/animation/Animator;Z)V

    .line 11
    .line 12
    .line 13
    iput-object v3, p0, Lqwg;->f:Landroid/view/View;

    .line 14
    .line 15
    const/4 v0, 0x0

    .line 16
    iput v0, p0, Lqwg;->h:I

    .line 17
    .line 18
    iget-object v0, p0, Lqwg;->j:Landroid/util/SparseArray;

    .line 19
    .line 20
    invoke-virtual {v0}, Landroid/util/SparseArray;->clear()V

    .line 21
    .line 22
    .line 23
    const-wide/16 v0, 0x0

    .line 24
    .line 25
    iput-wide v0, p0, Lqwg;->m:J

    .line 26
    .line 27
    iput-wide v0, p0, Lqwg;->n:J

    .line 28
    .line 29
    iput-wide v0, p0, Lqwg;->o:J

    .line 30
    .line 31
    iput-object v3, p0, Lqwg;->t:Ljava/lang/Runnable;

    .line 32
    .line 33
    return-void
.end method

.method public final d()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lqwg;->f:Landroid/view/View;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Landroid/view/View;->isShown()Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    if-eqz p0, :cond_0

    .line 10
    .line 11
    const/4 p0, 0x1

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    const/4 p0, 0x0

    .line 14
    :goto_0
    return p0
.end method
