.class public final Lhsn;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lhtq;
.implements Lojl;


# static fields
.field public static final a:Lxhg;


# instance fields
.field public A:Landroid/view/View;

.field public B:Landroid/view/View;

.field public C:Lcom/google/android/material/button/MaterialButton;

.field public D:Lcom/google/android/material/button/MaterialButton;

.field public E:Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;

.field public F:Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;

.field public G:Lhrk;

.field public H:Lhtt;

.field public final I:Lhtb;

.field public final J:Lhtf;

.field public K:Lhxt;

.field public L:Landroid/view/View$OnLayoutChangeListener;

.field public final M:Landroid/view/View$OnLayoutChangeListener;

.field public final N:Landroid/view/View$OnLayoutChangeListener;

.field public O:Z

.field public P:Z

.field public Q:Landroid/view/View;

.field public R:Z

.field public S:Z

.field public T:Z

.field public U:Lycb;

.field public V:Z

.field public W:Z

.field public X:Lhsm;

.field public final Y:Ljava/lang/Runnable;

.field public Z:I

.field public aa:Ljz;

.field public final ab:Ljz;

.field public final ac:Lpqu;

.field private final ad:Lhsj;

.field private final ae:Lmrd;

.field private final af:Ljava/util/function/Supplier;

.field private final ag:Lj$/util/Optional;

.field private final ah:I

.field private ai:Landroid/view/View;

.field private aj:Landroid/animation/Animator;

.field public final b:Landroid/content/Context;

.field public final c:Lqhw;

.field public final d:Ljava/lang/Runnable;

.field public final e:Lhsk;

.field public final f:Lhyc;

.field public g:Lhsl;

.field public h:Lhtu;

.field public final i:I

.field public final j:I

.field public k:Lhwf;

.field public l:Lhsm;

.field public m:Lovu;

.field public n:Lrco;

.field public o:Lxty;

.field public p:Lj$/util/Optional;

.field public final q:Ljava/util/concurrent/atomic/AtomicInteger;

.field public r:Landroid/view/View;

.field public s:Landroid/view/View;

.field public t:Landroid/view/View;

.field public u:Landroid/view/View;

.field public v:Landroid/view/View;

.field public w:Landroid/support/v7/widget/RecyclerView;

.field public x:Landroid/support/v7/widget/RecyclerView;

.field public y:Landroid/view/View;

.field public z:Landroid/view/View;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/jarvis/WritingToolsPanelInnerControllerV2"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lhsn;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lqhw;Ljava/lang/Runnable;Lj$/util/Optional;Ljava/util/function/Supplier;Lmrd;Lhsj;)V
    .locals 3

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lhyc;

    .line 5
    .line 6
    invoke-direct {v0}, Lhyc;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lhsn;->f:Lhyc;

    .line 10
    .line 11
    sget-object v0, Lhsm;->a:Lhsm;

    .line 12
    .line 13
    iput-object v0, p0, Lhsn;->l:Lhsm;

    .line 14
    .line 15
    sget-object v0, Lxtw;->n:Lxtw;

    .line 16
    .line 17
    invoke-static {v0}, Lrco;->t(Lxtw;)Lrco;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    iput-object v0, p0, Lhsn;->n:Lrco;

    .line 22
    .line 23
    sget-object v0, Lxty;->h:Lxty;

    .line 24
    .line 25
    iput-object v0, p0, Lhsn;->o:Lxty;

    .line 26
    .line 27
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    iput-object v0, p0, Lhsn;->p:Lj$/util/Optional;

    .line 32
    .line 33
    new-instance v0, Ljava/util/concurrent/atomic/AtomicInteger;

    .line 34
    .line 35
    const/4 v1, 0x0

    .line 36
    invoke-direct {v0, v1}, Ljava/util/concurrent/atomic/AtomicInteger;-><init>(I)V

    .line 37
    .line 38
    .line 39
    iput-object v0, p0, Lhsn;->q:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 40
    .line 41
    new-instance v0, Lhsd;

    .line 42
    .line 43
    invoke-direct {v0, p0}, Lhsd;-><init>(Lhsn;)V

    .line 44
    .line 45
    .line 46
    iput-object v0, p0, Lhsn;->ab:Ljz;

    .line 47
    .line 48
    new-instance v0, Lfbq;

    .line 49
    .line 50
    const/16 v2, 0x8

    .line 51
    .line 52
    invoke-direct {v0, p0, v2}, Lfbq;-><init>(Ljava/lang/Object;I)V

    .line 53
    .line 54
    .line 55
    iput-object v0, p0, Lhsn;->M:Landroid/view/View$OnLayoutChangeListener;

    .line 56
    .line 57
    new-instance v0, Lfbq;

    .line 58
    .line 59
    const/16 v2, 0x9

    .line 60
    .line 61
    invoke-direct {v0, p0, v2}, Lfbq;-><init>(Ljava/lang/Object;I)V

    .line 62
    .line 63
    .line 64
    iput-object v0, p0, Lhsn;->N:Landroid/view/View$OnLayoutChangeListener;

    .line 65
    .line 66
    iput-boolean v1, p0, Lhsn;->O:Z

    .line 67
    .line 68
    iput-boolean v1, p0, Lhsn;->V:Z

    .line 69
    .line 70
    iput-boolean v1, p0, Lhsn;->W:Z

    .line 71
    .line 72
    new-instance v0, Lhrc;

    .line 73
    .line 74
    const/4 v1, 0x7

    .line 75
    const/4 v2, 0x0

    .line 76
    invoke-direct {v0, p0, v1, v2}, Lhrc;-><init>(Lhsn;I[C)V

    .line 77
    .line 78
    .line 79
    iput-object v0, p0, Lhsn;->Y:Ljava/lang/Runnable;

    .line 80
    .line 81
    iput-object p1, p0, Lhsn;->b:Landroid/content/Context;

    .line 82
    .line 83
    iput-object p2, p0, Lhsn;->c:Lqhw;

    .line 84
    .line 85
    iput-object p7, p0, Lhsn;->ad:Lhsj;

    .line 86
    .line 87
    new-instance p7, Lpqu;

    .line 88
    .line 89
    invoke-direct {p7, p2}, Lpqu;-><init>(Ljava/lang/Object;)V

    .line 90
    .line 91
    .line 92
    iput-object p7, p0, Lhsn;->ac:Lpqu;

    .line 93
    .line 94
    new-instance p7, Lhsk;

    .line 95
    .line 96
    invoke-direct {p7, p0}, Lhsk;-><init>(Lhsn;)V

    .line 97
    .line 98
    .line 99
    iput-object p7, p0, Lhsn;->e:Lhsk;

    .line 100
    .line 101
    iput-object p3, p0, Lhsn;->d:Ljava/lang/Runnable;

    .line 102
    .line 103
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 104
    .line 105
    .line 106
    move-result-object p3

    .line 107
    iput-object p3, p0, Lhsn;->p:Lj$/util/Optional;

    .line 108
    .line 109
    iput-object p4, p0, Lhsn;->ag:Lj$/util/Optional;

    .line 110
    .line 111
    iput-object p5, p0, Lhsn;->af:Ljava/util/function/Supplier;

    .line 112
    .line 113
    iput-object p6, p0, Lhsn;->ae:Lmrd;

    .line 114
    .line 115
    invoke-virtual {p1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 116
    .line 117
    .line 118
    move-result-object p3

    .line 119
    const p4, 0x7f07039b

    .line 120
    .line 121
    .line 122
    invoke-virtual {p3, p4}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 123
    .line 124
    .line 125
    move-result p4

    .line 126
    iput p4, p0, Lhsn;->i:I

    .line 127
    .line 128
    const p4, 0x7f07039a

    .line 129
    .line 130
    .line 131
    invoke-virtual {p3, p4}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 132
    .line 133
    .line 134
    move-result p4

    .line 135
    iput p4, p0, Lhsn;->j:I

    .line 136
    .line 137
    const p4, 0x7f0703b0

    .line 138
    .line 139
    .line 140
    invoke-virtual {p3, p4}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 141
    .line 142
    .line 143
    move-result p4

    .line 144
    shl-int/lit8 p4, p4, 0x1

    .line 145
    .line 146
    const p5, 0x7f0703b1

    .line 147
    .line 148
    .line 149
    invoke-virtual {p3, p5}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 150
    .line 151
    .line 152
    move-result p5

    .line 153
    shl-int/lit8 p5, p5, 0x1

    .line 154
    .line 155
    const p6, 0x7f0703ae

    .line 156
    .line 157
    .line 158
    invoke-virtual {p3, p6}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 159
    .line 160
    .line 161
    move-result p3

    .line 162
    add-int/2addr p4, p5

    .line 163
    add-int/2addr p4, p3

    .line 164
    iput p4, p0, Lhsn;->ah:I

    .line 165
    .line 166
    new-instance p3, Lacjv;

    .line 167
    .line 168
    invoke-direct {p3, p0, v2}, Lacjv;-><init>(Lhsn;[B)V

    .line 169
    .line 170
    .line 171
    new-instance p4, Lhtb;

    .line 172
    .line 173
    invoke-direct {p4, p1, p2, p3}, Lhtb;-><init>(Landroid/content/Context;Lqhw;Lacjv;)V

    .line 174
    .line 175
    .line 176
    iput-object p4, p0, Lhsn;->I:Lhtb;

    .line 177
    .line 178
    new-instance p1, Lacjv;

    .line 179
    .line 180
    invoke-direct {p1, p0}, Lacjv;-><init>(Lhsn;)V

    .line 181
    .line 182
    .line 183
    new-instance p3, Lhtf;

    .line 184
    .line 185
    invoke-direct {p3, p2, p1}, Lhtf;-><init>(Lqhw;Lacjv;)V

    .line 186
    .line 187
    .line 188
    iput-object p3, p0, Lhsn;->J:Lhtf;

    .line 189
    .line 190
    return-void
.end method

.method public static C(Lcom/google/android/material/button/MaterialButton;Z)V
    .locals 0

    .line 1
    if-eqz p0, :cond_1

    .line 2
    .line 3
    if-nez p1, :cond_0

    .line 4
    .line 5
    const/4 p1, 0x0

    .line 6
    invoke-virtual {p0, p1}, Lcom/google/android/material/button/MaterialButton;->setSelected(Z)V

    .line 7
    .line 8
    .line 9
    goto :goto_0

    .line 10
    :cond_0
    invoke-virtual {p0}, Lcom/google/android/material/button/MaterialButton;->getWidth()I

    .line 11
    .line 12
    .line 13
    move-result p1

    .line 14
    if-lez p1, :cond_1

    .line 15
    .line 16
    invoke-virtual {p0}, Lcom/google/android/material/button/MaterialButton;->isSelected()Z

    .line 17
    .line 18
    .line 19
    move-result p1

    .line 20
    if-nez p1, :cond_1

    .line 21
    .line 22
    const/4 p1, 0x1

    .line 23
    invoke-virtual {p0, p1}, Lcom/google/android/material/button/MaterialButton;->setSelected(Z)V

    .line 24
    .line 25
    .line 26
    :cond_1
    :goto_0
    return-void
.end method

.method private final Q()Landroid/view/View;
    .locals 4

    .line 1
    iget-object v0, p0, Lhsn;->Q:Landroid/view/View;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    iget-object v0, p0, Lhsn;->b:Landroid/content/Context;

    .line 6
    .line 7
    invoke-static {v0}, Landroid/view/LayoutInflater;->from(Landroid/content/Context;)Landroid/view/LayoutInflater;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    const/4 v1, 0x0

    .line 12
    const/4 v2, 0x0

    .line 13
    const v3, 0x7f0e0685

    .line 14
    .line 15
    .line 16
    invoke-virtual {v0, v3, v1, v2}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;Z)Landroid/view/View;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    iput-object v0, p0, Lhsn;->Q:Landroid/view/View;

    .line 21
    .line 22
    :cond_0
    return-object v0
.end method

.method private final R(Z)V
    .locals 1

    .line 1
    iget-object v0, p0, Lhsn;->H:Lhtt;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object p0, p0, Lhsn;->x:Landroid/support/v7/widget/RecyclerView;

    .line 6
    .line 7
    if-eqz p0, :cond_0

    .line 8
    .line 9
    invoke-virtual {v0, p0, p1}, Lhtt;->Q(Landroid/support/v7/widget/RecyclerView;Z)V

    .line 10
    .line 11
    .line 12
    :cond_0
    return-void
.end method

.method private static S(Landroid/view/View;Z)V
    .locals 0

    .line 1
    invoke-virtual {p0, p1}, Landroid/view/View;->setActivated(Z)V

    .line 2
    .line 3
    .line 4
    invoke-static {p0, p1}, Lpjh;->bk(Landroid/view/View;Z)V

    .line 5
    .line 6
    .line 7
    return-void
.end method

.method private static T(Lovw;)Z
    .locals 1

    .line 1
    sget-object v0, Lovw;->c:Lovw;

    .line 2
    .line 3
    if-eq p0, v0, :cond_0

    .line 4
    .line 5
    sget-object v0, Lovw;->i:Lovw;

    .line 6
    .line 7
    if-eq p0, v0, :cond_0

    .line 8
    .line 9
    const/4 p0, 0x0

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    const/4 p0, 0x1

    .line 12
    :goto_0
    return p0
.end method


# virtual methods
.method public final A()V
    .locals 7

    .line 1
    invoke-virtual {p0}, Lhsn;->L()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_3

    .line 6
    .line 7
    iget-object v0, p0, Lhsn;->K:Lhxt;

    .line 8
    .line 9
    instance-of v1, v0, Lhxp;

    .line 10
    .line 11
    if-eqz v1, :cond_3

    .line 12
    .line 13
    check-cast v0, Lhxp;

    .line 14
    .line 15
    iget-object v1, p0, Lhsn;->s:Landroid/view/View;

    .line 16
    .line 17
    iget-object v2, p0, Lhsn;->D:Lcom/google/android/material/button/MaterialButton;

    .line 18
    .line 19
    const/4 v3, 0x1

    .line 20
    const/4 v4, 0x0

    .line 21
    if-eqz v1, :cond_1

    .line 22
    .line 23
    if-eqz v2, :cond_1

    .line 24
    .line 25
    invoke-virtual {v1}, Landroid/view/View;->getWidth()I

    .line 26
    .line 27
    .line 28
    move-result v5

    .line 29
    if-lez v5, :cond_1

    .line 30
    .line 31
    invoke-virtual {v2}, Lcom/google/android/material/button/MaterialButton;->getVisibility()I

    .line 32
    .line 33
    .line 34
    move-result v5

    .line 35
    const/16 v6, 0x8

    .line 36
    .line 37
    if-ne v5, v6, :cond_0

    .line 38
    .line 39
    sget-object v2, Lhwk;->w:Lomh;

    .line 40
    .line 41
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    .line 42
    .line 43
    .line 44
    move-result-object v2

    .line 45
    check-cast v2, Ljava/lang/Boolean;

    .line 46
    .line 47
    invoke-virtual {v2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 48
    .line 49
    .line 50
    move-result v2

    .line 51
    if-nez v2, :cond_1

    .line 52
    .line 53
    iget-object v2, p0, Lhsn;->l:Lhsm;

    .line 54
    .line 55
    sget-object v5, Lhsm;->e:Lhsm;

    .line 56
    .line 57
    if-eq v2, v5, :cond_1

    .line 58
    .line 59
    invoke-virtual {v1}, Landroid/view/View;->getWidth()I

    .line 60
    .line 61
    .line 62
    move-result v1

    .line 63
    iget p0, p0, Lhsn;->ah:I

    .line 64
    .line 65
    goto :goto_0

    .line 66
    :cond_0
    invoke-virtual {v2}, Lcom/google/android/material/button/MaterialButton;->getWidth()I

    .line 67
    .line 68
    .line 69
    move-result v5

    .line 70
    if-lez v5, :cond_1

    .line 71
    .line 72
    invoke-virtual {v1}, Landroid/view/View;->getWidth()I

    .line 73
    .line 74
    .line 75
    move-result v1

    .line 76
    invoke-virtual {v2}, Lcom/google/android/material/button/MaterialButton;->getWidth()I

    .line 77
    .line 78
    .line 79
    move-result v2

    .line 80
    shl-int/2addr v2, v3

    .line 81
    sub-int/2addr v1, v2

    .line 82
    iget p0, p0, Lhsn;->ah:I

    .line 83
    .line 84
    :goto_0
    sub-int/2addr v1, p0

    .line 85
    goto :goto_1

    .line 86
    :cond_1
    move v1, v4

    .line 87
    :goto_1
    invoke-static {v4, v1}, Ljava/lang/Math;->max(II)I

    .line 88
    .line 89
    .line 90
    move-result p0

    .line 91
    iget v1, v0, Lhxp;->g:I

    .line 92
    .line 93
    if-eq v1, p0, :cond_3

    .line 94
    .line 95
    iput p0, v0, Lhxp;->g:I

    .line 96
    .line 97
    invoke-virtual {v0}, Lhxp;->f()Z

    .line 98
    .line 99
    .line 100
    move-result p0

    .line 101
    if-nez p0, :cond_2

    .line 102
    .line 103
    invoke-virtual {v0}, Lhxp;->d()V

    .line 104
    .line 105
    .line 106
    :cond_2
    iget-object p0, v0, Lhxp;->f:Lhxn;

    .line 107
    .line 108
    const/4 v1, -0x1

    .line 109
    invoke-virtual {p0, v1, v3}, Lbsa;->n(II)V

    .line 110
    .line 111
    .line 112
    iget-object p0, v0, Lhxp;->q:Landroid/support/v7/widget/RecyclerView;

    .line 113
    .line 114
    invoke-virtual {p0}, Landroid/support/v7/widget/RecyclerView;->invalidate()V

    .line 115
    .line 116
    .line 117
    :cond_3
    return-void
.end method

.method public final B(I)V
    .locals 1

    .line 1
    invoke-virtual {p0}, Lhsn;->n()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lhsn;->B:Landroid/view/View;

    .line 5
    .line 6
    invoke-static {v0, p1}, Lhpo;->d(Landroid/view/View;I)V

    .line 7
    .line 8
    .line 9
    iget-object p0, p0, Lhsn;->w:Landroid/support/v7/widget/RecyclerView;

    .line 10
    .line 11
    if-nez p1, :cond_0

    .line 12
    .line 13
    const/16 p1, 0x8

    .line 14
    .line 15
    goto :goto_0

    .line 16
    :cond_0
    const/4 p1, 0x0

    .line 17
    :goto_0
    invoke-static {p0, p1}, Lhpo;->d(Landroid/view/View;I)V

    .line 18
    .line 19
    .line 20
    return-void
.end method

.method public final D(I)V
    .locals 1

    .line 1
    iget-object v0, p0, Lhsn;->D:Lcom/google/android/material/button/MaterialButton;

    .line 2
    .line 3
    invoke-static {v0, p1}, Lhpo;->d(Landroid/view/View;I)V

    .line 4
    .line 5
    .line 6
    const/16 v0, 0x8

    .line 7
    .line 8
    if-eq p1, v0, :cond_0

    .line 9
    .line 10
    sget-object v0, Lhwk;->C:Lomh;

    .line 11
    .line 12
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    check-cast v0, Ljava/lang/Boolean;

    .line 17
    .line 18
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 19
    .line 20
    .line 21
    move-result v0

    .line 22
    if-eqz v0, :cond_1

    .line 23
    .line 24
    :cond_0
    iget-object v0, p0, Lhsn;->E:Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;

    .line 25
    .line 26
    invoke-static {v0, p1}, Lhpo;->d(Landroid/view/View;I)V

    .line 27
    .line 28
    .line 29
    iget-object v0, p0, Lhsn;->F:Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;

    .line 30
    .line 31
    invoke-static {v0, p1}, Lhpo;->d(Landroid/view/View;I)V

    .line 32
    .line 33
    .line 34
    :cond_1
    invoke-virtual {p0}, Lhsn;->A()V

    .line 35
    .line 36
    .line 37
    return-void
.end method

.method public final E()V
    .locals 3

    .line 1
    iget-object v0, p0, Lhsn;->x:Landroid/support/v7/widget/RecyclerView;

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    iget-object v1, p0, Lhsn;->y:Landroid/view/View;

    .line 6
    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    invoke-virtual {p0, v0}, Lhsn;->I(Landroid/support/v7/widget/RecyclerView;)Z

    .line 10
    .line 11
    .line 12
    move-result v2

    .line 13
    invoke-static {v1, v2}, Lhsn;->S(Landroid/view/View;Z)V

    .line 14
    .line 15
    .line 16
    :cond_0
    iget-object v1, p0, Lhsn;->z:Landroid/view/View;

    .line 17
    .line 18
    if-eqz v1, :cond_1

    .line 19
    .line 20
    invoke-virtual {p0, v0}, Lhsn;->K(Landroid/support/v7/widget/RecyclerView;)Z

    .line 21
    .line 22
    .line 23
    move-result p0

    .line 24
    invoke-static {v1, p0}, Lhsn;->S(Landroid/view/View;Z)V

    .line 25
    .line 26
    .line 27
    :cond_1
    return-void
.end method

.method public final F()V
    .locals 12

    .line 1
    iget v0, p0, Lhsn;->Z:I

    .line 2
    .line 3
    iget-object v1, p0, Lhsn;->l:Lhsm;

    .line 4
    .line 5
    if-eqz v0, :cond_20

    .line 6
    .line 7
    iget-boolean v2, p0, Lhsn;->T:Z

    .line 8
    .line 9
    const/4 v3, 0x0

    .line 10
    const/4 v4, 0x0

    .line 11
    const/4 v5, 0x1

    .line 12
    const/4 v6, 0x0

    .line 13
    if-eqz v2, :cond_6

    .line 14
    .line 15
    iget-object v2, p0, Lhsn;->h:Lhtu;

    .line 16
    .line 17
    if-eqz v2, :cond_6

    .line 18
    .line 19
    iget-object v7, v2, Lhtu;->e:Lhsm;

    .line 20
    .line 21
    iput-object v1, v2, Lhtu;->e:Lhsm;

    .line 22
    .line 23
    if-eq v7, v1, :cond_6

    .line 24
    .line 25
    invoke-virtual {v1}, Lhsm;->ordinal()I

    .line 26
    .line 27
    .line 28
    move-result v8

    .line 29
    if-eqz v8, :cond_2

    .line 30
    .line 31
    if-eq v8, v5, :cond_1

    .line 32
    .line 33
    sget-object v8, Lhsm;->a:Lhsm;

    .line 34
    .line 35
    if-ne v7, v8, :cond_4

    .line 36
    .line 37
    invoke-virtual {v2, v6}, Lhtu;->b(Z)V

    .line 38
    .line 39
    .line 40
    iget-object v8, v2, Lhtu;->a:Lhtt;

    .line 41
    .line 42
    if-eqz v8, :cond_0

    .line 43
    .line 44
    iget-object v9, v2, Lhtu;->c:Landroid/support/v7/widget/RecyclerView;

    .line 45
    .line 46
    if-eqz v9, :cond_0

    .line 47
    .line 48
    invoke-virtual {v8, v9, v6}, Lhtt;->P(Landroid/support/v7/widget/RecyclerView;Z)V

    .line 49
    .line 50
    .line 51
    invoke-virtual {v9, v4}, Landroid/support/v7/widget/RecyclerView;->setOnTouchListener(Landroid/view/View$OnTouchListener;)V

    .line 52
    .line 53
    .line 54
    :cond_0
    iget-object v8, v2, Lhtu;->d:Lhrk;

    .line 55
    .line 56
    if-eqz v8, :cond_4

    .line 57
    .line 58
    iget-object v8, v8, Lhrk;->g:Lhpc;

    .line 59
    .line 60
    invoke-virtual {v8}, Lhpc;->b()V

    .line 61
    .line 62
    .line 63
    goto :goto_0

    .line 64
    :cond_1
    sget-object v8, Lhsm;->a:Lhsm;

    .line 65
    .line 66
    if-ne v7, v8, :cond_4

    .line 67
    .line 68
    invoke-virtual {v2, v5}, Lhtu;->b(Z)V

    .line 69
    .line 70
    .line 71
    iget-object v8, v2, Lhtu;->a:Lhtt;

    .line 72
    .line 73
    if-eqz v8, :cond_4

    .line 74
    .line 75
    iget-object v9, v2, Lhtu;->c:Landroid/support/v7/widget/RecyclerView;

    .line 76
    .line 77
    if-eqz v9, :cond_4

    .line 78
    .line 79
    invoke-virtual {v8, v9, v5}, Lhtt;->P(Landroid/support/v7/widget/RecyclerView;Z)V

    .line 80
    .line 81
    .line 82
    goto :goto_0

    .line 83
    :cond_2
    iget-object v8, v2, Lhtu;->b:Landroid/view/View;

    .line 84
    .line 85
    if-eqz v8, :cond_3

    .line 86
    .line 87
    invoke-virtual {v8, v3}, Landroid/view/View;->setAlpha(F)V

    .line 88
    .line 89
    .line 90
    :cond_3
    iget-object v8, v2, Lhtu;->c:Landroid/support/v7/widget/RecyclerView;

    .line 91
    .line 92
    if-eqz v8, :cond_4

    .line 93
    .line 94
    invoke-virtual {v8, v3}, Landroid/support/v7/widget/RecyclerView;->setAlpha(F)V

    .line 95
    .line 96
    .line 97
    new-instance v9, Ldtb;

    .line 98
    .line 99
    const/4 v10, 0x7

    .line 100
    invoke-direct {v9, v10}, Ldtb;-><init>(I)V

    .line 101
    .line 102
    .line 103
    invoke-virtual {v8, v9}, Landroid/support/v7/widget/RecyclerView;->setOnTouchListener(Landroid/view/View$OnTouchListener;)V

    .line 104
    .line 105
    .line 106
    :cond_4
    :goto_0
    iget-object v8, v2, Lhtu;->a:Lhtt;

    .line 107
    .line 108
    if-eqz v8, :cond_6

    .line 109
    .line 110
    iget-object v2, v2, Lhtu;->c:Landroid/support/v7/widget/RecyclerView;

    .line 111
    .line 112
    if-eqz v2, :cond_6

    .line 113
    .line 114
    sget-object v9, Lhsm;->e:Lhsm;

    .line 115
    .line 116
    if-ne v7, v9, :cond_5

    .line 117
    .line 118
    invoke-virtual {v8, v2, v5}, Lhtt;->Q(Landroid/support/v7/widget/RecyclerView;Z)V

    .line 119
    .line 120
    .line 121
    goto :goto_1

    .line 122
    :cond_5
    if-ne v1, v9, :cond_6

    .line 123
    .line 124
    invoke-virtual {v8, v2, v6}, Lhtt;->Q(Landroid/support/v7/widget/RecyclerView;Z)V

    .line 125
    .line 126
    .line 127
    :cond_6
    :goto_1
    const/4 v2, 0x2

    .line 128
    const/16 v7, 0x8

    .line 129
    .line 130
    const/4 v8, 0x3

    .line 131
    if-eqz v1, :cond_a

    .line 132
    .line 133
    sget-object v9, Lhsc;->a:[Lhsm;

    .line 134
    .line 135
    sget-object v10, Lhsc;->b:[Z

    .line 136
    .line 137
    const-string v11, "WAITING"

    .line 138
    .line 139
    invoke-static {v1, v9, v10, v6, v11}, Lfhf;->bP(Lhsm;[Lhsm;[ZILjava/lang/String;)Z

    .line 140
    .line 141
    .line 142
    move-result v9

    .line 143
    if-eqz v9, :cond_7

    .line 144
    .line 145
    new-instance v9, Lhro;

    .line 146
    .line 147
    invoke-direct {v9, v7}, Lhro;-><init>(I)V

    .line 148
    .line 149
    .line 150
    invoke-static {v9}, Lipw;->c(Ljava/util/function/Function;)V

    .line 151
    .line 152
    .line 153
    goto :goto_2

    .line 154
    :cond_7
    const-string v9, "SUCCESS"

    .line 155
    .line 156
    sget-object v11, Lhsc;->a:[Lhsm;

    .line 157
    .line 158
    invoke-static {v1, v11, v10, v5, v9}, Lfhf;->bP(Lhsm;[Lhsm;[ZILjava/lang/String;)Z

    .line 159
    .line 160
    .line 161
    move-result v9

    .line 162
    if-eqz v9, :cond_8

    .line 163
    .line 164
    new-instance v9, Lhro;

    .line 165
    .line 166
    const/16 v10, 0x9

    .line 167
    .line 168
    invoke-direct {v9, v10}, Lhro;-><init>(I)V

    .line 169
    .line 170
    .line 171
    invoke-static {v9}, Lipw;->c(Ljava/util/function/Function;)V

    .line 172
    .line 173
    .line 174
    goto :goto_2

    .line 175
    :cond_8
    const-string v9, "FAILED"

    .line 176
    .line 177
    sget-object v11, Lhsc;->a:[Lhsm;

    .line 178
    .line 179
    invoke-static {v1, v11, v10, v2, v9}, Lfhf;->bP(Lhsm;[Lhsm;[ZILjava/lang/String;)Z

    .line 180
    .line 181
    .line 182
    move-result v9

    .line 183
    if-eqz v9, :cond_9

    .line 184
    .line 185
    new-instance v9, Lhro;

    .line 186
    .line 187
    const/16 v10, 0xa

    .line 188
    .line 189
    invoke-direct {v9, v10}, Lhro;-><init>(I)V

    .line 190
    .line 191
    .line 192
    invoke-static {v9}, Lipw;->c(Ljava/util/function/Function;)V

    .line 193
    .line 194
    .line 195
    goto :goto_2

    .line 196
    :cond_9
    const-string v9, "REPORT"

    .line 197
    .line 198
    sget-object v11, Lhsc;->a:[Lhsm;

    .line 199
    .line 200
    invoke-static {v1, v11, v10, v8, v9}, Lfhf;->bP(Lhsm;[Lhsm;[ZILjava/lang/String;)Z

    .line 201
    .line 202
    .line 203
    :cond_a
    :goto_2
    iget v9, p0, Lhsn;->Z:I

    .line 204
    .line 205
    iget-object v10, p0, Lhsn;->u:Landroid/view/View;

    .line 206
    .line 207
    if-eq v9, v8, :cond_b

    .line 208
    .line 209
    move v11, v7

    .line 210
    goto :goto_3

    .line 211
    :cond_b
    move v11, v6

    .line 212
    :goto_3
    invoke-static {v10, v11}, Lhpo;->d(Landroid/view/View;I)V

    .line 213
    .line 214
    .line 215
    iget-object v10, p0, Lhsn;->x:Landroid/support/v7/widget/RecyclerView;

    .line 216
    .line 217
    if-eq v9, v8, :cond_c

    .line 218
    .line 219
    move v11, v6

    .line 220
    goto :goto_4

    .line 221
    :cond_c
    move v11, v7

    .line 222
    :goto_4
    invoke-static {v10, v11}, Lhpo;->d(Landroid/view/View;I)V

    .line 223
    .line 224
    .line 225
    iget-object v10, p0, Lhsn;->w:Landroid/support/v7/widget/RecyclerView;

    .line 226
    .line 227
    invoke-static {v10, v11}, Lhpo;->d(Landroid/view/View;I)V

    .line 228
    .line 229
    .line 230
    iget-object v10, p0, Lhsn;->y:Landroid/view/View;

    .line 231
    .line 232
    invoke-static {v10, v11}, Lhpo;->d(Landroid/view/View;I)V

    .line 233
    .line 234
    .line 235
    iget-object v10, p0, Lhsn;->z:Landroid/view/View;

    .line 236
    .line 237
    invoke-static {v10, v11}, Lhpo;->d(Landroid/view/View;I)V

    .line 238
    .line 239
    .line 240
    iget-object v10, p0, Lhsn;->v:Landroid/view/View;

    .line 241
    .line 242
    invoke-static {v10, v11}, Lhpo;->d(Landroid/view/View;I)V

    .line 243
    .line 244
    .line 245
    iget-object v10, p0, Lhsn;->A:Landroid/view/View;

    .line 246
    .line 247
    if-eq v9, v8, :cond_d

    .line 248
    .line 249
    iget-boolean v9, p0, Lhsn;->O:Z

    .line 250
    .line 251
    if-nez v9, :cond_d

    .line 252
    .line 253
    move v7, v6

    .line 254
    :cond_d
    invoke-static {v10, v7}, Lhpo;->d(Landroid/view/View;I)V

    .line 255
    .line 256
    .line 257
    iget-object v7, p0, Lhsn;->A:Landroid/view/View;

    .line 258
    .line 259
    invoke-virtual {p0}, Lhsn;->H()Z

    .line 260
    .line 261
    .line 262
    move-result v9

    .line 263
    if-eqz v7, :cond_10

    .line 264
    .line 265
    sget-object v10, Lhsm;->e:Lhsm;

    .line 266
    .line 267
    if-eq v1, v10, :cond_e

    .line 268
    .line 269
    move v10, v5

    .line 270
    goto :goto_5

    .line 271
    :cond_e
    move v10, v6

    .line 272
    :goto_5
    invoke-virtual {v7, v10}, Landroid/view/View;->setEnabled(Z)V

    .line 273
    .line 274
    .line 275
    xor-int/lit8 v10, v9, 0x1

    .line 276
    .line 277
    invoke-static {v10}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 278
    .line 279
    .line 280
    move-result-object v10

    .line 281
    const v11, 0x7f0b0699

    .line 282
    .line 283
    .line 284
    invoke-virtual {v7, v11, v10}, Landroid/view/View;->setTag(ILjava/lang/Object;)V

    .line 285
    .line 286
    .line 287
    invoke-static {v7, v9}, Lpjh;->bk(Landroid/view/View;Z)V

    .line 288
    .line 289
    .line 290
    invoke-virtual {v7}, Landroid/view/View;->getAlpha()F

    .line 291
    .line 292
    .line 293
    move-result v10

    .line 294
    cmpl-float v3, v10, v3

    .line 295
    .line 296
    if-eqz v3, :cond_10

    .line 297
    .line 298
    if-eq v5, v9, :cond_f

    .line 299
    .line 300
    const/high16 v3, 0x3f000000    # 0.5f

    .line 301
    .line 302
    goto :goto_6

    .line 303
    :cond_f
    const/high16 v3, 0x3f800000    # 1.0f

    .line 304
    .line 305
    :goto_6
    invoke-virtual {v7, v3}, Landroid/view/View;->setAlpha(F)V

    .line 306
    .line 307
    .line 308
    :cond_10
    iget-object v3, p0, Lhsn;->C:Lcom/google/android/material/button/MaterialButton;

    .line 309
    .line 310
    invoke-static {v3, v9}, Lhsn;->C(Lcom/google/android/material/button/MaterialButton;Z)V

    .line 311
    .line 312
    .line 313
    iget-object v3, p0, Lhsn;->G:Lhrk;

    .line 314
    .line 315
    const/4 v7, 0x4

    .line 316
    if-eqz v3, :cond_1c

    .line 317
    .line 318
    invoke-virtual {v1}, Lhsm;->ordinal()I

    .line 319
    .line 320
    .line 321
    move-result v9

    .line 322
    const v10, 0x7f140542

    .line 323
    .line 324
    .line 325
    if-eqz v9, :cond_1a

    .line 326
    .line 327
    if-eq v9, v5, :cond_1a

    .line 328
    .line 329
    if-eq v9, v2, :cond_16

    .line 330
    .line 331
    if-eq v9, v8, :cond_12

    .line 332
    .line 333
    if-ne v9, v7, :cond_1c

    .line 334
    .line 335
    iget-boolean v0, p0, Lhsn;->P:Z

    .line 336
    .line 337
    if-eqz v0, :cond_11

    .line 338
    .line 339
    iget-object v0, p0, Lhsn;->ad:Lhsj;

    .line 340
    .line 341
    iget-object v2, p0, Lhsn;->b:Landroid/content/Context;

    .line 342
    .line 343
    const v5, 0x7f140541

    .line 344
    .line 345
    .line 346
    invoke-virtual {v2, v5}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 347
    .line 348
    .line 349
    move-result-object v5

    .line 350
    invoke-static {v2}, Landroid/view/LayoutInflater;->from(Landroid/content/Context;)Landroid/view/LayoutInflater;

    .line 351
    .line 352
    .line 353
    move-result-object v2

    .line 354
    const v8, 0x7f0e013b

    .line 355
    .line 356
    .line 357
    invoke-virtual {v2, v8, v4, v6}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;Z)Landroid/view/View;

    .line 358
    .line 359
    .line 360
    move-result-object v2

    .line 361
    invoke-interface {v0, v5, v4, v2}, Lhsj;->l(Ljava/lang/String;Landroid/view/View;Landroid/view/View;)V

    .line 362
    .line 363
    .line 364
    :cond_11
    sget-object v0, Lhpp;->b:Lhpp;

    .line 365
    .line 366
    invoke-virtual {v3, v0}, Lhrk;->C(Lhpp;)V

    .line 367
    .line 368
    .line 369
    iget-boolean v0, p0, Lhsn;->T:Z

    .line 370
    .line 371
    if-nez v0, :cond_1c

    .line 372
    .line 373
    invoke-direct {p0, v6}, Lhsn;->R(Z)V

    .line 374
    .line 375
    .line 376
    goto/16 :goto_8

    .line 377
    .line 378
    :cond_12
    iget-boolean v0, p0, Lhsn;->T:Z

    .line 379
    .line 380
    if-nez v0, :cond_13

    .line 381
    .line 382
    invoke-direct {p0, v5}, Lhsn;->R(Z)V

    .line 383
    .line 384
    .line 385
    :cond_13
    iget-object v0, p0, Lhsn;->J:Lhtf;

    .line 386
    .line 387
    iget-object v2, v0, Lhtf;->c:Lovw;

    .line 388
    .line 389
    invoke-virtual {p0}, Lhsn;->f()Lovu;

    .line 390
    .line 391
    .line 392
    move-result-object v5

    .line 393
    invoke-virtual {v3, v1, v2, v5}, Lhrk;->E(Lhsm;Lovw;Lovu;)V

    .line 394
    .line 395
    .line 396
    iget-boolean v2, p0, Lhsn;->T:Z

    .line 397
    .line 398
    if-nez v2, :cond_14

    .line 399
    .line 400
    iget-object v2, p0, Lhsn;->H:Lhtt;

    .line 401
    .line 402
    if-eqz v2, :cond_14

    .line 403
    .line 404
    iget-object v3, p0, Lhsn;->x:Landroid/support/v7/widget/RecyclerView;

    .line 405
    .line 406
    if-eqz v3, :cond_14

    .line 407
    .line 408
    invoke-virtual {v2, v3, v6}, Lhtt;->P(Landroid/support/v7/widget/RecyclerView;Z)V

    .line 409
    .line 410
    .line 411
    :cond_14
    iget-boolean v2, p0, Lhsn;->P:Z

    .line 412
    .line 413
    if-eqz v2, :cond_1c

    .line 414
    .line 415
    iget-object v0, v0, Lhtf;->c:Lovw;

    .line 416
    .line 417
    invoke-static {v0}, Lhsn;->T(Lovw;)Z

    .line 418
    .line 419
    .line 420
    move-result v0

    .line 421
    iget-object v2, p0, Lhsn;->ad:Lhsj;

    .line 422
    .line 423
    if-eqz v0, :cond_15

    .line 424
    .line 425
    iget-object v0, p0, Lhsn;->b:Landroid/content/Context;

    .line 426
    .line 427
    invoke-virtual {v0, v10}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 428
    .line 429
    .line 430
    move-result-object v0

    .line 431
    invoke-direct {p0}, Lhsn;->Q()Landroid/view/View;

    .line 432
    .line 433
    .line 434
    move-result-object v3

    .line 435
    invoke-interface {v2, v0, v3, v4}, Lhsj;->l(Ljava/lang/String;Landroid/view/View;Landroid/view/View;)V

    .line 436
    .line 437
    .line 438
    goto :goto_8

    .line 439
    :cond_15
    iget-object v0, p0, Lhsn;->b:Landroid/content/Context;

    .line 440
    .line 441
    invoke-virtual {v0, v10}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 442
    .line 443
    .line 444
    move-result-object v0

    .line 445
    invoke-interface {v2, v0, v4, v4}, Lhsj;->l(Ljava/lang/String;Landroid/view/View;Landroid/view/View;)V

    .line 446
    .line 447
    .line 448
    goto :goto_8

    .line 449
    :cond_16
    if-ne v0, v2, :cond_17

    .line 450
    .line 451
    sget-object v0, Lhpp;->c:Lhpp;

    .line 452
    .line 453
    goto :goto_7

    .line 454
    :cond_17
    sget-object v0, Lhpp;->a:Lhpp;

    .line 455
    .line 456
    :goto_7
    invoke-virtual {v3, v0}, Lhrk;->C(Lhpp;)V

    .line 457
    .line 458
    .line 459
    iget-boolean v0, p0, Lhsn;->T:Z

    .line 460
    .line 461
    if-nez v0, :cond_18

    .line 462
    .line 463
    iget-object v0, p0, Lhsn;->H:Lhtt;

    .line 464
    .line 465
    if-eqz v0, :cond_18

    .line 466
    .line 467
    iget-object v2, p0, Lhsn;->x:Landroid/support/v7/widget/RecyclerView;

    .line 468
    .line 469
    if-eqz v2, :cond_18

    .line 470
    .line 471
    invoke-virtual {v0, v2, v6}, Lhtt;->P(Landroid/support/v7/widget/RecyclerView;Z)V

    .line 472
    .line 473
    .line 474
    :cond_18
    iget-boolean v0, p0, Lhsn;->T:Z

    .line 475
    .line 476
    if-nez v0, :cond_19

    .line 477
    .line 478
    invoke-direct {p0, v5}, Lhsn;->R(Z)V

    .line 479
    .line 480
    .line 481
    :cond_19
    iget-boolean v0, p0, Lhsn;->P:Z

    .line 482
    .line 483
    if-eqz v0, :cond_1c

    .line 484
    .line 485
    iget-object v0, p0, Lhsn;->ad:Lhsj;

    .line 486
    .line 487
    iget-object v2, p0, Lhsn;->b:Landroid/content/Context;

    .line 488
    .line 489
    invoke-virtual {v2, v10}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 490
    .line 491
    .line 492
    move-result-object v2

    .line 493
    invoke-direct {p0}, Lhsn;->Q()Landroid/view/View;

    .line 494
    .line 495
    .line 496
    move-result-object v3

    .line 497
    invoke-interface {v0, v2, v3, v4}, Lhsj;->l(Ljava/lang/String;Landroid/view/View;Landroid/view/View;)V

    .line 498
    .line 499
    .line 500
    goto :goto_8

    .line 501
    :cond_1a
    iget-boolean v0, p0, Lhsn;->T:Z

    .line 502
    .line 503
    if-nez v0, :cond_1b

    .line 504
    .line 505
    invoke-direct {p0, v5}, Lhsn;->R(Z)V

    .line 506
    .line 507
    .line 508
    :cond_1b
    iget-object v0, p0, Lhsn;->J:Lhtf;

    .line 509
    .line 510
    iget-object v0, v0, Lhtf;->c:Lovw;

    .line 511
    .line 512
    invoke-virtual {p0}, Lhsn;->f()Lovu;

    .line 513
    .line 514
    .line 515
    move-result-object v2

    .line 516
    invoke-virtual {v3, v1, v0, v2}, Lhrk;->E(Lhsm;Lovw;Lovu;)V

    .line 517
    .line 518
    .line 519
    iget-boolean v0, p0, Lhsn;->P:Z

    .line 520
    .line 521
    if-eqz v0, :cond_1c

    .line 522
    .line 523
    iget-object v0, p0, Lhsn;->ad:Lhsj;

    .line 524
    .line 525
    iget-object v2, p0, Lhsn;->b:Landroid/content/Context;

    .line 526
    .line 527
    invoke-virtual {v2, v10}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 528
    .line 529
    .line 530
    move-result-object v2

    .line 531
    invoke-interface {v0, v2, v4, v4}, Lhsj;->l(Ljava/lang/String;Landroid/view/View;Landroid/view/View;)V

    .line 532
    .line 533
    .line 534
    :cond_1c
    :goto_8
    invoke-virtual {p0}, Lhsn;->E()V

    .line 535
    .line 536
    .line 537
    sget-object v0, Lhsm;->c:Lhsm;

    .line 538
    .line 539
    if-eq v1, v0, :cond_1e

    .line 540
    .line 541
    sget-object v0, Lhsm;->d:Lhsm;

    .line 542
    .line 543
    if-ne v1, v0, :cond_1d

    .line 544
    .line 545
    iget-object v0, p0, Lhsn;->J:Lhtf;

    .line 546
    .line 547
    iget-object v0, v0, Lhtf;->c:Lovw;

    .line 548
    .line 549
    invoke-static {v0}, Lhsn;->T(Lovw;)Z

    .line 550
    .line 551
    .line 552
    move-result v0

    .line 553
    if-nez v0, :cond_1e

    .line 554
    .line 555
    :cond_1d
    move v6, v7

    .line 556
    :cond_1e
    iget-object v0, p0, Lhsn;->e:Lhsk;

    .line 557
    .line 558
    invoke-virtual {v0, v6}, Lhsk;->f(I)V

    .line 559
    .line 560
    .line 561
    iget-object v0, p0, Lhsn;->r:Landroid/view/View;

    .line 562
    .line 563
    if-eqz v0, :cond_1f

    .line 564
    .line 565
    invoke-virtual {v0}, Landroid/view/View;->requestLayout()V

    .line 566
    .line 567
    .line 568
    :cond_1f
    iget-object p0, p0, Lhsn;->s:Landroid/view/View;

    .line 569
    .line 570
    if-eqz p0, :cond_20

    .line 571
    .line 572
    invoke-virtual {p0}, Landroid/view/View;->requestLayout()V

    .line 573
    .line 574
    .line 575
    :cond_20
    return-void
.end method

.method public final G()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lhsn;->k:Lhwf;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    const/4 p0, 0x1

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    const/4 p0, 0x0

    .line 8
    :goto_0
    return p0
.end method

.method public final H()Z
    .locals 2

    .line 1
    iget-object v0, p0, Lhsn;->l:Lhsm;

    .line 2
    .line 3
    sget-object v1, Lhsm;->e:Lhsm;

    .line 4
    .line 5
    if-eq v0, v1, :cond_0

    .line 6
    .line 7
    iget-object p0, p0, Lhsn;->k:Lhwf;

    .line 8
    .line 9
    if-eqz p0, :cond_0

    .line 10
    .line 11
    check-cast p0, Lhpn;

    .line 12
    .line 13
    iget-boolean p0, p0, Lhpn;->g:Z

    .line 14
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

.method public final I(Landroid/support/v7/widget/RecyclerView;)Z
    .locals 1

    .line 1
    iget-object p0, p0, Lhsn;->l:Lhsm;

    .line 2
    .line 3
    sget-object v0, Lhsm;->e:Lhsm;

    .line 4
    .line 5
    if-eq p0, v0, :cond_0

    .line 6
    .line 7
    if-eqz p1, :cond_0

    .line 8
    .line 9
    invoke-virtual {p1}, Landroid/support/v7/widget/RecyclerView;->computeHorizontalScrollOffset()I

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
    if-lez p0, :cond_0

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

.method public final J(Lovu;)Z
    .locals 23

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v7, p1

    .line 4
    .line 5
    iget-object v1, v0, Lhsn;->k:Lhwf;

    .line 6
    .line 7
    const/4 v2, 0x0

    .line 8
    if-eqz v1, :cond_9

    .line 9
    .line 10
    iget-object v3, v0, Lhsn;->J:Lhtf;

    .line 11
    .line 12
    iget-object v6, v0, Lhsn;->n:Lrco;

    .line 13
    .line 14
    iget-object v0, v0, Lhsn;->o:Lxty;

    .line 15
    .line 16
    sget-object v4, Lhwk;->B:Lomh;

    .line 17
    .line 18
    invoke-interface {v4}, Lomh;->g()Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    move-result-object v4

    .line 22
    check-cast v4, Ljava/lang/Boolean;

    .line 23
    .line 24
    invoke-virtual {v4}, Ljava/lang/Boolean;->booleanValue()Z

    .line 25
    .line 26
    .line 27
    move-result v4

    .line 28
    const-string v5, "style"

    .line 29
    .line 30
    invoke-static {v7, v5}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 31
    .line 32
    .line 33
    const-string v5, "triggerInfo"

    .line 34
    .line 35
    invoke-static {v6, v5}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 36
    .line 37
    .line 38
    const-string v5, "triggerType"

    .line 39
    .line 40
    invoke-static {v0, v5}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 41
    .line 42
    .line 43
    iget-object v5, v3, Lhtf;->b:Lqhw;

    .line 44
    .line 45
    sget-object v8, Lhxj;->c:Lhxj;

    .line 46
    .line 47
    const/4 v9, 0x3

    .line 48
    new-array v9, v9, [Ljava/lang/Object;

    .line 49
    .line 50
    aput-object v6, v9, v2

    .line 51
    .line 52
    const/4 v10, 0x1

    .line 53
    aput-object v0, v9, v10

    .line 54
    .line 55
    const/4 v0, 0x2

    .line 56
    aput-object v7, v9, v0

    .line 57
    .line 58
    invoke-interface {v5, v8, v9}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 59
    .line 60
    .line 61
    sget-object v0, Lovu;->a:Lovu;

    .line 62
    .line 63
    const/4 v8, 0x0

    .line 64
    if-ne v7, v0, :cond_6

    .line 65
    .line 66
    iget-object v0, v3, Lhtf;->h:Lacjv;

    .line 67
    .line 68
    iget-object v0, v0, Lacjv;->a:Ljava/lang/Object;

    .line 69
    .line 70
    move-object v1, v0

    .line 71
    check-cast v1, Lhsn;

    .line 72
    .line 73
    iget-object v3, v1, Lhsn;->k:Lhwf;

    .line 74
    .line 75
    if-eqz v3, :cond_9

    .line 76
    .line 77
    move-object v4, v3

    .line 78
    check-cast v4, Lhpn;

    .line 79
    .line 80
    iget-boolean v12, v4, Lhpn;->g:Z

    .line 81
    .line 82
    iget v4, v4, Lhpn;->l:I

    .line 83
    .line 84
    iget v5, v1, Lhsn;->Z:I

    .line 85
    .line 86
    iget-object v6, v1, Lhsn;->H:Lhtt;

    .line 87
    .line 88
    if-eqz v6, :cond_0

    .line 89
    .line 90
    iget-object v7, v6, Lhtt;->m:Lovu;

    .line 91
    .line 92
    if-nez v7, :cond_1

    .line 93
    .line 94
    iget-object v7, v1, Lhsn;->n:Lrco;

    .line 95
    .line 96
    invoke-virtual {v6, v7}, Lhtt;->B(Lrco;)Lovu;

    .line 97
    .line 98
    .line 99
    move-result-object v7

    .line 100
    goto :goto_0

    .line 101
    :cond_0
    move-object v7, v8

    .line 102
    :cond_1
    :goto_0
    if-nez v7, :cond_2

    .line 103
    .line 104
    sget-object v7, Lovu;->e:Lovu;

    .line 105
    .line 106
    :cond_2
    const/4 v6, 0x4

    .line 107
    if-ne v5, v6, :cond_3

    .line 108
    .line 109
    move-object v14, v8

    .line 110
    goto :goto_1

    .line 111
    :cond_3
    move-object v14, v7

    .line 112
    :goto_1
    invoke-interface {v3}, Lhwf;->t()Landroid/content/Context;

    .line 113
    .line 114
    .line 115
    move-result-object v11

    .line 116
    invoke-virtual {v1}, Lhsn;->g()Lrco;

    .line 117
    .line 118
    .line 119
    move-result-object v13

    .line 120
    if-ne v5, v6, :cond_4

    .line 121
    .line 122
    sget-object v3, Lxrt;->b:Lxrt;

    .line 123
    .line 124
    goto :goto_2

    .line 125
    :cond_4
    invoke-virtual {v1, v14}, Lhsn;->h(Lovu;)Lxrt;

    .line 126
    .line 127
    .line 128
    move-result-object v3

    .line 129
    :goto_2
    move-object v15, v3

    .line 130
    iget-boolean v3, v1, Lhsn;->P:Z

    .line 131
    .line 132
    iget-boolean v5, v1, Lhsn;->O:Z

    .line 133
    .line 134
    invoke-virtual {v1}, Lhsn;->a()Landroid/view/View;

    .line 135
    .line 136
    .line 137
    move-result-object v20

    .line 138
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 139
    .line 140
    .line 141
    new-instance v6, Lhiz;

    .line 142
    .line 143
    const/16 v7, 0x8

    .line 144
    .line 145
    invoke-direct {v6, v0, v7}, Lhiz;-><init>(Ljava/lang/Object;I)V

    .line 146
    .line 147
    .line 148
    const/16 v16, 0x1

    .line 149
    .line 150
    const/16 v19, 0x1

    .line 151
    .line 152
    move/from16 v17, v3

    .line 153
    .line 154
    move/from16 v21, v4

    .line 155
    .line 156
    move/from16 v18, v5

    .line 157
    .line 158
    move-object/from16 v22, v6

    .line 159
    .line 160
    invoke-static/range {v11 .. v22}, Lhqa;->e(Landroid/content/Context;ZLrco;Lovu;Lxrt;ZZZZLandroid/view/View;ILjava/util/function/Consumer;)Z

    .line 161
    .line 162
    .line 163
    move-result v0

    .line 164
    if-eqz v0, :cond_5

    .line 165
    .line 166
    if-eqz v12, :cond_5

    .line 167
    .line 168
    move v2, v10

    .line 169
    :cond_5
    if-eqz v2, :cond_9

    .line 170
    .line 171
    iget-object v0, v1, Lhsn;->J:Lhtf;

    .line 172
    .line 173
    iput-boolean v10, v0, Lhtf;->d:Z

    .line 174
    .line 175
    goto :goto_4

    .line 176
    :cond_6
    invoke-virtual {v3}, Lhtf;->a()V

    .line 177
    .line 178
    .line 179
    sget-object v0, Lovw;->a:Lovw;

    .line 180
    .line 181
    iput-object v0, v3, Lhtf;->c:Lovw;

    .line 182
    .line 183
    iget-object v0, v3, Lhtf;->g:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 184
    .line 185
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicInteger;->get()I

    .line 186
    .line 187
    .line 188
    move-result v0

    .line 189
    move-object v9, v8

    .line 190
    new-instance v8, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 191
    .line 192
    invoke-direct {v8, v2}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>(Z)V

    .line 193
    .line 194
    .line 195
    if-nez v4, :cond_7

    .line 196
    .line 197
    move-object v4, v9

    .line 198
    goto :goto_3

    .line 199
    :cond_7
    new-instance v4, Lhte;

    .line 200
    .line 201
    invoke-direct {v4, v3, v0, v8, v7}, Lhte;-><init>(Lhtf;ILjava/util/concurrent/atomic/AtomicBoolean;Lovu;)V

    .line 202
    .line 203
    .line 204
    :goto_3
    sget-object v0, Lhxk;->a:Lhxk;

    .line 205
    .line 206
    invoke-interface {v5, v0}, Lqhw;->e(Lqif;)Lqib;

    .line 207
    .line 208
    .line 209
    move-result-object v9

    .line 210
    invoke-interface {v1, v7, v6, v4}, Lhwf;->D(Lovu;Lrco;Lote;)Lycb;

    .line 211
    .line 212
    .line 213
    move-result-object v0

    .line 214
    iput-object v0, v3, Lhtf;->e:Lycb;

    .line 215
    .line 216
    invoke-interface {v1}, Lhwf;->F()Ljava/lang/CharSequence;

    .line 217
    .line 218
    .line 219
    move-result-object v5

    .line 220
    invoke-interface {v1}, Lhwf;->E()Ljava/lang/CharSequence;

    .line 221
    .line 222
    .line 223
    move-result-object v4

    .line 224
    iget-object v1, v3, Lhtf;->h:Lacjv;

    .line 225
    .line 226
    iget-object v1, v1, Lacjv;->a:Ljava/lang/Object;

    .line 227
    .line 228
    check-cast v1, Lhsn;

    .line 229
    .line 230
    iget-object v11, v1, Lhsn;->K:Lhxt;

    .line 231
    .line 232
    if-eqz v11, :cond_8

    .line 233
    .line 234
    const/4 v12, 0x0

    .line 235
    invoke-virtual {v11, v12}, Lhxt;->ae(F)V

    .line 236
    .line 237
    .line 238
    iget-object v1, v1, Lhsn;->K:Lhxt;

    .line 239
    .line 240
    invoke-virtual {v1, v2}, Lhxt;->e(I)V

    .line 241
    .line 242
    .line 243
    :cond_8
    sget-object v1, Lnqi;->b:Lnqi;

    .line 244
    .line 245
    new-instance v2, Lhmm;

    .line 246
    .line 247
    const/16 v11, 0xf

    .line 248
    .line 249
    invoke-direct {v2, v3, v0, v11}, Lhmm;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 250
    .line 251
    .line 252
    const-wide/16 v11, 0x32

    .line 253
    .line 254
    sget-object v13, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 255
    .line 256
    invoke-interface {v1, v2, v11, v12, v13}, Lycf;->a(Ljava/lang/Runnable;JLjava/util/concurrent/TimeUnit;)Lycd;

    .line 257
    .line 258
    .line 259
    move-result-object v2

    .line 260
    iput-object v2, v3, Lhtf;->f:Lycb;

    .line 261
    .line 262
    move-object v1, v3

    .line 263
    move-object v3, v0

    .line 264
    new-instance v0, Lhtc;

    .line 265
    .line 266
    invoke-direct/range {v0 .. v9}, Lhtc;-><init>(Lhtf;Lycd;Lycb;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Lrco;Lovu;Ljava/util/concurrent/atomic/AtomicBoolean;Lqib;)V

    .line 267
    .line 268
    .line 269
    sget-object v1, Lnqi;->a:Lnqi;

    .line 270
    .line 271
    invoke-static {v3, v0, v1}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 272
    .line 273
    .line 274
    move v2, v10

    .line 275
    :cond_9
    :goto_4
    return v2
.end method

.method public final K(Landroid/support/v7/widget/RecyclerView;)Z
    .locals 1

    .line 1
    iget-object p0, p0, Lhsn;->l:Lhsm;

    .line 2
    .line 3
    sget-object v0, Lhsm;->e:Lhsm;

    .line 4
    .line 5
    if-eq p0, v0, :cond_0

    .line 6
    .line 7
    if-eqz p1, :cond_0

    .line 8
    .line 9
    invoke-virtual {p1}, Landroid/support/v7/widget/RecyclerView;->computeHorizontalScrollOffset()I

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
    invoke-virtual {p1}, Landroid/support/v7/widget/RecyclerView;->computeHorizontalScrollRange()I

    .line 14
    .line 15
    .line 16
    move-result v0

    .line 17
    invoke-virtual {p1}, Landroid/support/v7/widget/RecyclerView;->computeHorizontalScrollExtent()I

    .line 18
    .line 19
    .line 20
    move-result p1

    .line 21
    sub-int/2addr v0, p1

    .line 22
    if-ge p0, v0, :cond_0

    .line 23
    .line 24
    const/4 p0, 0x1

    .line 25
    goto :goto_0

    .line 26
    :cond_0
    const/4 p0, 0x0

    .line 27
    :goto_0
    return p0
.end method

.method public final L()Z
    .locals 0

    .line 1
    iget-boolean p0, p0, Lhsn;->P:Z

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    sget-object p0, Lpvn;->m:Lomh;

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

.method public final M(I)V
    .locals 3

    .line 1
    sget-object v0, Lhxj;->o:Lhxj;

    .line 2
    .line 3
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    const/4 v1, 0x1

    .line 8
    new-array v1, v1, [Ljava/lang/Object;

    .line 9
    .line 10
    const/4 v2, 0x0

    .line 11
    aput-object p1, v1, v2

    .line 12
    .line 13
    iget-object p0, p0, Lhsn;->c:Lqhw;

    .line 14
    .line 15
    invoke-interface {p0, v0, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 16
    .line 17
    .line 18
    return-void
.end method

.method public final N()Lhzh;
    .locals 0

    .line 1
    iget-object p0, p0, Lhsn;->k:Lhwf;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    check-cast p0, Lhpn;

    .line 6
    .line 7
    iget-object p0, p0, Lhpn;->t:Lhzh;

    .line 8
    .line 9
    goto :goto_0

    .line 10
    :cond_0
    const/4 p0, 0x0

    .line 11
    :goto_0
    return-object p0
.end method

.method public final O()V
    .locals 4

    .line 1
    sget-object v0, Lhxj;->p:Lhxj;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 5
    .line 6
    .line 7
    move-result-object v2

    .line 8
    new-array v1, v1, [Ljava/lang/Object;

    .line 9
    .line 10
    const/4 v3, 0x0

    .line 11
    aput-object v2, v1, v3

    .line 12
    .line 13
    iget-object p0, p0, Lhsn;->c:Lqhw;

    .line 14
    .line 15
    invoke-interface {p0, v0, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 16
    .line 17
    .line 18
    return-void
.end method

.method public final P(ILhsm;)V
    .locals 2

    .line 1
    iget v0, p0, Lhsn;->Z:I

    .line 2
    .line 3
    if-ne p1, v0, :cond_0

    .line 4
    .line 5
    iget-object v0, p0, Lhsn;->l:Lhsm;

    .line 6
    .line 7
    if-ne p2, v0, :cond_0

    .line 8
    .line 9
    invoke-virtual {p0}, Lhsn;->f()Lovu;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    iget-object v1, p0, Lhsn;->m:Lovu;

    .line 14
    .line 15
    if-eq v0, v1, :cond_2

    .line 16
    .line 17
    :cond_0
    invoke-virtual {p0}, Lhsn;->f()Lovu;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    iget-object v1, p0, Lhsn;->m:Lovu;

    .line 22
    .line 23
    if-eq v0, v1, :cond_1

    .line 24
    .line 25
    new-instance v0, Lhro;

    .line 26
    .line 27
    const/16 v1, 0xc

    .line 28
    .line 29
    invoke-direct {v0, v1}, Lhro;-><init>(I)V

    .line 30
    .line 31
    .line 32
    invoke-static {v0}, Lipw;->c(Ljava/util/function/Function;)V

    .line 33
    .line 34
    .line 35
    :cond_1
    iput p1, p0, Lhsn;->Z:I

    .line 36
    .line 37
    iput-object p2, p0, Lhsn;->l:Lhsm;

    .line 38
    .line 39
    invoke-virtual {p0}, Lhsn;->f()Lovu;

    .line 40
    .line 41
    .line 42
    move-result-object p1

    .line 43
    iput-object p1, p0, Lhsn;->m:Lovu;

    .line 44
    .line 45
    invoke-virtual {p0}, Lhsn;->F()V

    .line 46
    .line 47
    .line 48
    :cond_2
    return-void
.end method

.method public final a()Landroid/view/View;
    .locals 0

    .line 1
    iget-object p0, p0, Lhsn;->af:Ljava/util/function/Supplier;

    .line 2
    .line 3
    invoke-static {p0}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Supplier;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Landroid/view/View;

    .line 8
    .line 9
    return-object p0
.end method

.method public final b()I
    .locals 0

    .line 1
    iget-object p0, p0, Lhsn;->D:Lcom/google/android/material/button/MaterialButton;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Lcom/google/android/material/button/MaterialButton;->g()Landroid/content/res/ColorStateList;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    if-eqz p0, :cond_0

    .line 10
    .line 11
    invoke-virtual {p0}, Landroid/content/res/ColorStateList;->getDefaultColor()I

    .line 12
    .line 13
    .line 14
    move-result p0

    .line 15
    goto :goto_0

    .line 16
    :cond_0
    const/4 p0, 0x0

    .line 17
    :goto_0
    return p0
.end method

.method public final c()V
    .locals 2

    .line 1
    iget-object v0, p0, Lhsn;->G:Lhrk;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v1, p0, Lhsn;->q:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 6
    .line 7
    invoke-virtual {v1}, Ljava/util/concurrent/atomic/AtomicInteger;->get()I

    .line 8
    .line 9
    .line 10
    move-result v1

    .line 11
    invoke-virtual {v0, v1}, Lhrk;->y(I)Lhpq;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    if-eqz v0, :cond_0

    .line 16
    .line 17
    invoke-virtual {p0, v0}, Lhsn;->w(Lhpq;)V

    .line 18
    .line 19
    .line 20
    :cond_0
    return-void
.end method

.method public final d()Landroid/view/View;
    .locals 2

    .line 1
    iget-boolean v0, p0, Lhsn;->P:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-direct {p0}, Lhsn;->Q()Landroid/view/View;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    iget v0, p0, Lhsn;->Z:I

    .line 11
    .line 12
    const/4 v1, 0x2

    .line 13
    if-ne v0, v1, :cond_1

    .line 14
    .line 15
    iget-object v0, p0, Lhsn;->e:Lhsk;

    .line 16
    .line 17
    iget-object v0, v0, Lhsk;->f:Landroid/view/View;

    .line 18
    .line 19
    if-eqz v0, :cond_1

    .line 20
    .line 21
    move-object p0, v0

    .line 22
    goto :goto_0

    .line 23
    :cond_1
    iget-object p0, p0, Lhsn;->e:Lhsk;

    .line 24
    .line 25
    iget-object p0, p0, Lhsk;->e:Landroid/view/View;

    .line 26
    .line 27
    :goto_0
    return-object p0
.end method

.method public final e(ILovd;)V
    .locals 7

    .line 1
    invoke-virtual {p0}, Lhsn;->N()Lhzh;

    .line 2
    .line 3
    .line 4
    move-result-object v2

    .line 5
    iget-object v0, p0, Lhsn;->k:Lhwf;

    .line 6
    .line 7
    if-eqz v2, :cond_0

    .line 8
    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    iget-object v1, p0, Lhsn;->I:Lhtb;

    .line 12
    .line 13
    invoke-interface {v0}, Lhwf;->t()Landroid/content/Context;

    .line 14
    .line 15
    .line 16
    move-result-object v3

    .line 17
    const-string p0, "context"

    .line 18
    .line 19
    invoke-static {v3, p0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 20
    .line 21
    .line 22
    const-string p0, "instruction"

    .line 23
    .line 24
    invoke-static {p2, p0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 25
    .line 26
    .line 27
    new-instance v0, Lhta;

    .line 28
    .line 29
    const/4 v6, 0x0

    .line 30
    move v4, p1

    .line 31
    move-object v5, p2

    .line 32
    invoke-direct/range {v0 .. v6}, Lhta;-><init>(Lhtb;Lhzh;Landroid/content/Context;ILovd;Lacvx;)V

    .line 33
    .line 34
    .line 35
    invoke-virtual {v1, v0}, Lhtb;->a(Lacxw;)V

    .line 36
    .line 37
    .line 38
    :cond_0
    return-void
.end method

.method public final f()Lovu;
    .locals 2

    .line 1
    iget v0, p0, Lhsn;->Z:I

    .line 2
    .line 3
    const/4 v1, 0x4

    .line 4
    if-ne v0, v1, :cond_0

    .line 5
    .line 6
    sget-object p0, Lovu;->b:Lovu;

    .line 7
    .line 8
    goto :goto_1

    .line 9
    :cond_0
    iget-object v0, p0, Lhsn;->H:Lhtt;

    .line 10
    .line 11
    if-eqz v0, :cond_2

    .line 12
    .line 13
    iget-object v1, v0, Lhtt;->l:Lovu;

    .line 14
    .line 15
    if-nez v1, :cond_1

    .line 16
    .line 17
    iget-object p0, p0, Lhsn;->n:Lrco;

    .line 18
    .line 19
    invoke-virtual {v0, p0}, Lhtt;->B(Lrco;)Lovu;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    goto :goto_0

    .line 24
    :cond_1
    move-object p0, v1

    .line 25
    goto :goto_0

    .line 26
    :cond_2
    const/4 p0, 0x0

    .line 27
    :goto_0
    if-nez p0, :cond_3

    .line 28
    .line 29
    sget-object p0, Lovu;->e:Lovu;

    .line 30
    .line 31
    :cond_3
    :goto_1
    return-object p0
.end method

.method public final g()Lrco;
    .locals 2

    .line 1
    iget-object v0, p0, Lhsn;->k:Lhwf;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-interface {v0}, Lhwf;->z()Lrco;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    const/4 v0, 0x0

    .line 11
    :goto_0
    iget-object v1, p0, Lhsn;->n:Lrco;

    .line 12
    .line 13
    iget-object v1, v1, Lrco;->h:Lwyx;

    .line 14
    .line 15
    invoke-virtual {v1}, Lwyx;->isEmpty()Z

    .line 16
    .line 17
    .line 18
    move-result v1

    .line 19
    if-eqz v1, :cond_1

    .line 20
    .line 21
    if-eqz v0, :cond_1

    .line 22
    .line 23
    iget-object v0, v0, Lrco;->h:Lwyx;

    .line 24
    .line 25
    invoke-virtual {v0}, Lwyx;->isEmpty()Z

    .line 26
    .line 27
    .line 28
    move-result v1

    .line 29
    if-nez v1, :cond_1

    .line 30
    .line 31
    iget-object p0, p0, Lhsn;->n:Lrco;

    .line 32
    .line 33
    invoke-static {p0}, Lrco;->r(Lrco;)Lrcm;

    .line 34
    .line 35
    .line 36
    move-result-object p0

    .line 37
    invoke-virtual {p0, v0}, Lrcm;->b(Lwyx;)V

    .line 38
    .line 39
    .line 40
    invoke-virtual {p0}, Lrcm;->a()Lrco;

    .line 41
    .line 42
    .line 43
    move-result-object p0

    .line 44
    goto :goto_1

    .line 45
    :cond_1
    iget-object p0, p0, Lhsn;->n:Lrco;

    .line 46
    .line 47
    :goto_1
    return-object p0
.end method

.method public final h(Lovu;)Lxrt;
    .locals 1

    .line 1
    iget-object v0, p0, Lhsn;->H:Lhtt;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object p0, p0, Lhsn;->n:Lrco;

    .line 6
    .line 7
    invoke-virtual {v0, p0}, Lhtt;->B(Lrco;)Lovu;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    if-ne p1, p0, :cond_0

    .line 12
    .line 13
    sget-object p0, Lxrt;->c:Lxrt;

    .line 14
    .line 15
    goto :goto_0

    .line 16
    :cond_0
    sget-object p0, Lxrt;->d:Lxrt;

    .line 17
    .line 18
    :goto_0
    return-object p0
.end method

.method public final i(Lku;)V
    .locals 4

    .line 1
    iget-object v0, p0, Lhsn;->l:Lhsm;

    .line 2
    .line 3
    sget-object v1, Lhsm;->a:Lhsm;

    .line 4
    .line 5
    if-eq v0, v1, :cond_5

    .line 6
    .line 7
    iget-object v0, p0, Lhsn;->J:Lhtf;

    .line 8
    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    iget-boolean v0, v0, Lhtf;->d:Z

    .line 12
    .line 13
    if-nez v0, :cond_5

    .line 14
    .line 15
    :cond_0
    if-eqz p1, :cond_5

    .line 16
    .line 17
    iget-object v0, p0, Lhsn;->G:Lhrk;

    .line 18
    .line 19
    if-eqz v0, :cond_5

    .line 20
    .line 21
    invoke-virtual {p1}, Lku;->b()I

    .line 22
    .line 23
    .line 24
    move-result v0

    .line 25
    if-nez v0, :cond_5

    .line 26
    .line 27
    const/4 v0, 0x1

    .line 28
    iput-boolean v0, p0, Lhsn;->V:Z

    .line 29
    .line 30
    iget-object v1, p0, Lhsn;->l:Lhsm;

    .line 31
    .line 32
    sget-object v2, Lhsm;->b:Lhsm;

    .line 33
    .line 34
    if-ne v1, v2, :cond_1

    .line 35
    .line 36
    iget-object v3, p0, Lhsn;->X:Lhsm;

    .line 37
    .line 38
    if-eq v3, v2, :cond_5

    .line 39
    .line 40
    :cond_1
    iput-object v1, p0, Lhsn;->X:Lhsm;

    .line 41
    .line 42
    iget-object v1, p0, Lhsn;->G:Lhrk;

    .line 43
    .line 44
    invoke-virtual {v1, p1}, Lhrk;->H(Lku;)Z

    .line 45
    .line 46
    .line 47
    move-result p1

    .line 48
    const/4 v1, 0x0

    .line 49
    if-eqz p1, :cond_2

    .line 50
    .line 51
    sget-object p1, Lhwk;->ai:Lomh;

    .line 52
    .line 53
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 54
    .line 55
    .line 56
    move-result-object p1

    .line 57
    check-cast p1, Ljava/lang/Boolean;

    .line 58
    .line 59
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 60
    .line 61
    .line 62
    move-result p1

    .line 63
    if-nez p1, :cond_3

    .line 64
    .line 65
    :cond_2
    move v0, v1

    .line 66
    :cond_3
    iget-object p1, p0, Lhsn;->H:Lhtt;

    .line 67
    .line 68
    if-eqz p1, :cond_4

    .line 69
    .line 70
    iget-object v1, p0, Lhsn;->x:Landroid/support/v7/widget/RecyclerView;

    .line 71
    .line 72
    if-eqz v1, :cond_4

    .line 73
    .line 74
    iget-boolean v2, p0, Lhsn;->T:Z

    .line 75
    .line 76
    if-nez v2, :cond_4

    .line 77
    .line 78
    invoke-virtual {p1, v1, v0}, Lhtt;->P(Landroid/support/v7/widget/RecyclerView;Z)V

    .line 79
    .line 80
    .line 81
    :cond_4
    iget-object p1, p0, Lhsn;->w:Landroid/support/v7/widget/RecyclerView;

    .line 82
    .line 83
    if-eqz p1, :cond_5

    .line 84
    .line 85
    iget-boolean v0, p0, Lhsn;->P:Z

    .line 86
    .line 87
    if-eqz v0, :cond_5

    .line 88
    .line 89
    iget-object p0, p0, Lhsn;->Y:Ljava/lang/Runnable;

    .line 90
    .line 91
    invoke-virtual {p1, p0}, Landroid/support/v7/widget/RecyclerView;->removeCallbacks(Ljava/lang/Runnable;)Z

    .line 92
    .line 93
    .line 94
    :cond_5
    return-void
.end method

.method public final j(Lojj;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lhsn;->k:Lhwf;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-interface {p0, p1}, Lhwf;->P(Lojj;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    return-void
.end method

.method public final k(I)V
    .locals 6

    .line 1
    iget-boolean v0, p0, Lhsn;->T:Z

    .line 2
    .line 3
    if-eqz v0, :cond_3

    .line 4
    .line 5
    iget-boolean v0, p0, Lhsn;->S:Z

    .line 6
    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    iget-object v0, p0, Lhsn;->l:Lhsm;

    .line 10
    .line 11
    sget-object v1, Lhsm;->e:Lhsm;

    .line 12
    .line 13
    if-eq v0, v1, :cond_0

    .line 14
    .line 15
    const/4 p1, 0x2

    .line 16
    new-array p1, p1, [F

    .line 17
    .line 18
    fill-array-data p1, :array_0

    .line 19
    .line 20
    .line 21
    invoke-static {p1}, Landroid/animation/ValueAnimator;->ofFloat([F)Landroid/animation/ValueAnimator;

    .line 22
    .line 23
    .line 24
    move-result-object p1

    .line 25
    const-wide/16 v0, 0xb4

    .line 26
    .line 27
    invoke-virtual {p1, v0, v1}, Landroid/animation/ValueAnimator;->setDuration(J)Landroid/animation/ValueAnimator;

    .line 28
    .line 29
    .line 30
    iget-object v0, p0, Lhsn;->K:Lhxt;

    .line 31
    .line 32
    iput-object p1, p0, Lhsn;->aj:Landroid/animation/Animator;

    .line 33
    .line 34
    new-instance v1, Lhsi;

    .line 35
    .line 36
    invoke-direct {v1, p0, v0}, Lhsi;-><init>(Lhsn;Lhxt;)V

    .line 37
    .line 38
    .line 39
    invoke-virtual {p1, v1}, Landroid/animation/ValueAnimator;->addListener(Landroid/animation/Animator$AnimatorListener;)V

    .line 40
    .line 41
    .line 42
    new-instance v0, Lhth;

    .line 43
    .line 44
    const/4 v1, 0x1

    .line 45
    invoke-direct {v0, p0, v1}, Lhth;-><init>(Ljava/lang/Object;I)V

    .line 46
    .line 47
    .line 48
    invoke-virtual {p1, v0}, Landroid/animation/ValueAnimator;->addUpdateListener(Landroid/animation/ValueAnimator$AnimatorUpdateListener;)V

    .line 49
    .line 50
    .line 51
    invoke-virtual {p1}, Landroid/animation/ValueAnimator;->start()V

    .line 52
    .line 53
    .line 54
    goto :goto_0

    .line 55
    :cond_0
    iget-object v0, p0, Lhsn;->aj:Landroid/animation/Animator;

    .line 56
    .line 57
    if-eqz v0, :cond_1

    .line 58
    .line 59
    invoke-virtual {v0}, Landroid/animation/Animator;->isRunning()Z

    .line 60
    .line 61
    .line 62
    move-result v0

    .line 63
    if-eqz v0, :cond_1

    .line 64
    .line 65
    iget-object v0, p0, Lhsn;->aj:Landroid/animation/Animator;

    .line 66
    .line 67
    invoke-virtual {v0}, Landroid/animation/Animator;->cancel()V

    .line 68
    .line 69
    .line 70
    :cond_1
    const/4 v0, 0x0

    .line 71
    iput-object v0, p0, Lhsn;->aj:Landroid/animation/Animator;

    .line 72
    .line 73
    iget-object v0, p0, Lhsn;->E:Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;

    .line 74
    .line 75
    const/4 v1, 0x0

    .line 76
    const/4 v2, 0x4

    .line 77
    if-eqz v0, :cond_2

    .line 78
    .line 79
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;->getVisibility()I

    .line 80
    .line 81
    .line 82
    move-result v0

    .line 83
    if-ne v0, v2, :cond_2

    .line 84
    .line 85
    iget-object v0, p0, Lhsn;->E:Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;

    .line 86
    .line 87
    invoke-virtual {v0, v1}, Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;->setVisibility(I)V

    .line 88
    .line 89
    .line 90
    :cond_2
    iget-object v0, p0, Lhsn;->F:Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;

    .line 91
    .line 92
    if-eqz v0, :cond_3

    .line 93
    .line 94
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;->getVisibility()I

    .line 95
    .line 96
    .line 97
    move-result v0

    .line 98
    if-ne v0, v2, :cond_3

    .line 99
    .line 100
    iget-object v0, p0, Lhsn;->F:Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;

    .line 101
    .line 102
    invoke-virtual {v0, v1}, Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;->setVisibility(I)V

    .line 103
    .line 104
    .line 105
    :cond_3
    iget-object v1, p0, Lhsn;->D:Lcom/google/android/material/button/MaterialButton;

    .line 106
    .line 107
    if-eqz v1, :cond_4

    .line 108
    .line 109
    iget-object v0, p0, Lhsn;->f:Lhyc;

    .line 110
    .line 111
    iget-boolean v3, p0, Lhsn;->S:Z

    .line 112
    .line 113
    iget-object v4, p0, Lhsn;->K:Lhxt;

    .line 114
    .line 115
    new-instance v5, Lhrc;

    .line 116
    .line 117
    const/4 v2, 0x6

    .line 118
    invoke-direct {v5, p0, v2}, Lhrc;-><init>(Ljava/lang/Object;I)V

    .line 119
    .line 120
    .line 121
    move v2, p1

    .line 122
    invoke-virtual/range {v0 .. v5}, Lhyc;->b(Landroid/view/View;IZLhxt;Ljava/lang/Runnable;)V

    .line 123
    .line 124
    .line 125
    :cond_4
    :goto_0
    return-void

    .line 126
    nop

    .line 127
    :array_0
    .array-data 4
        0x0
        0x3f800000    # 1.0f
    .end array-data
.end method

.method public final l()V
    .locals 3

    .line 1
    iget-object v0, p0, Lhsn;->t:Landroid/view/View;

    .line 2
    .line 3
    if-eqz v0, :cond_4

    .line 4
    .line 5
    iget-object v1, p0, Lhsn;->ai:Landroid/view/View;

    .line 6
    .line 7
    if-nez v1, :cond_0

    .line 8
    .line 9
    const v1, 0x7f0b2a8a

    .line 10
    .line 11
    .line 12
    invoke-virtual {v0, v1}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 13
    .line 14
    .line 15
    move-result-object v1

    .line 16
    iput-object v1, p0, Lhsn;->ai:Landroid/view/View;

    .line 17
    .line 18
    :cond_0
    if-eqz v1, :cond_4

    .line 19
    .line 20
    iget-object v0, p0, Lhsn;->D:Lcom/google/android/material/button/MaterialButton;

    .line 21
    .line 22
    if-nez v0, :cond_1

    .line 23
    .line 24
    const v0, 0x7f0b0458

    .line 25
    .line 26
    .line 27
    invoke-virtual {v1, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    check-cast v0, Lcom/google/android/material/button/MaterialButton;

    .line 32
    .line 33
    iput-object v0, p0, Lhsn;->D:Lcom/google/android/material/button/MaterialButton;

    .line 34
    .line 35
    if-eqz v0, :cond_1

    .line 36
    .line 37
    invoke-virtual {p0}, Lhsn;->L()Z

    .line 38
    .line 39
    .line 40
    move-result v2

    .line 41
    if-eqz v2, :cond_1

    .line 42
    .line 43
    iget-object v2, p0, Lhsn;->N:Landroid/view/View$OnLayoutChangeListener;

    .line 44
    .line 45
    invoke-virtual {v0, v2}, Lcom/google/android/material/button/MaterialButton;->addOnLayoutChangeListener(Landroid/view/View$OnLayoutChangeListener;)V

    .line 46
    .line 47
    .line 48
    :cond_1
    iget-object v0, p0, Lhsn;->E:Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;

    .line 49
    .line 50
    if-nez v0, :cond_2

    .line 51
    .line 52
    const v0, 0x7f0b0461

    .line 53
    .line 54
    .line 55
    invoke-virtual {v1, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 56
    .line 57
    .line 58
    move-result-object v0

    .line 59
    check-cast v0, Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;

    .line 60
    .line 61
    iput-object v0, p0, Lhsn;->E:Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;

    .line 62
    .line 63
    :cond_2
    iget-object v0, p0, Lhsn;->F:Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;

    .line 64
    .line 65
    if-nez v0, :cond_3

    .line 66
    .line 67
    const v0, 0x7f0b0460

    .line 68
    .line 69
    .line 70
    invoke-virtual {v1, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 71
    .line 72
    .line 73
    move-result-object v0

    .line 74
    check-cast v0, Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;

    .line 75
    .line 76
    iput-object v0, p0, Lhsn;->F:Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;

    .line 77
    .line 78
    :cond_3
    const/16 v0, 0x8

    .line 79
    .line 80
    invoke-virtual {p0, v0}, Lhsn;->D(I)V

    .line 81
    .line 82
    .line 83
    :cond_4
    return-void
.end method

.method public final m(Lojj;)Z
    .locals 7

    .line 1
    invoke-virtual {p0}, Lhsn;->G()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x0

    .line 6
    if-eqz v0, :cond_a

    .line 7
    .line 8
    iget-object p1, p1, Lojj;->b:[Lqey;

    .line 9
    .line 10
    if-eqz p1, :cond_a

    .line 11
    .line 12
    array-length v0, p1

    .line 13
    if-lez v0, :cond_a

    .line 14
    .line 15
    aget-object p1, p1, v1

    .line 16
    .line 17
    iget v0, p1, Lqey;->c:I

    .line 18
    .line 19
    const/16 v2, -0x27e0

    .line 20
    .line 21
    const/4 v3, 0x2

    .line 22
    const/4 v4, 0x1

    .line 23
    if-eq v0, v2, :cond_8

    .line 24
    .line 25
    const/16 v2, -0x27ba

    .line 26
    .line 27
    if-eq v0, v2, :cond_4

    .line 28
    .line 29
    const/16 p1, -0x27b8

    .line 30
    .line 31
    if-eq v0, p1, :cond_2

    .line 32
    .line 33
    const/16 p1, -0x27da

    .line 34
    .line 35
    if-eq v0, p1, :cond_1

    .line 36
    .line 37
    const/16 p1, -0x27d9

    .line 38
    .line 39
    if-ne v0, p1, :cond_a

    .line 40
    .line 41
    iget-object p1, p0, Lhsn;->q:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 42
    .line 43
    invoke-virtual {p1}, Ljava/util/concurrent/atomic/AtomicInteger;->get()I

    .line 44
    .line 45
    .line 46
    move-result p1

    .line 47
    iget-object v0, p0, Lhsn;->G:Lhrk;

    .line 48
    .line 49
    if-eqz v0, :cond_0

    .line 50
    .line 51
    invoke-virtual {v0}, Lhrk;->gJ()I

    .line 52
    .line 53
    .line 54
    move-result v1

    .line 55
    :cond_0
    if-le v1, v4, :cond_9

    .line 56
    .line 57
    add-int/lit8 v1, v1, -0x1

    .line 58
    .line 59
    add-int/lit8 v0, p1, 0x1

    .line 60
    .line 61
    invoke-static {v1, v0}, Ljava/lang/Math;->min(II)I

    .line 62
    .line 63
    .line 64
    move-result v0

    .line 65
    if-eq p1, v0, :cond_9

    .line 66
    .line 67
    invoke-virtual {p0, v0}, Lhsn;->y(I)V

    .line 68
    .line 69
    .line 70
    iget-object p0, p0, Lhsn;->w:Landroid/support/v7/widget/RecyclerView;

    .line 71
    .line 72
    if-eqz p0, :cond_9

    .line 73
    .line 74
    invoke-virtual {p0, v0}, Landroid/support/v7/widget/RecyclerView;->ak(I)V

    .line 75
    .line 76
    .line 77
    goto/16 :goto_0

    .line 78
    .line 79
    :cond_1
    iget-object p1, p0, Lhsn;->q:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 80
    .line 81
    invoke-virtual {p1}, Ljava/util/concurrent/atomic/AtomicInteger;->get()I

    .line 82
    .line 83
    .line 84
    move-result p1

    .line 85
    add-int/lit8 v0, p1, -0x1

    .line 86
    .line 87
    invoke-static {v1, v0}, Ljava/lang/Math;->max(II)I

    .line 88
    .line 89
    .line 90
    move-result v0

    .line 91
    if-eq p1, v0, :cond_9

    .line 92
    .line 93
    invoke-virtual {p0, v0}, Lhsn;->y(I)V

    .line 94
    .line 95
    .line 96
    iget-object p0, p0, Lhsn;->w:Landroid/support/v7/widget/RecyclerView;

    .line 97
    .line 98
    if-eqz p0, :cond_9

    .line 99
    .line 100
    invoke-virtual {p0, v0}, Landroid/support/v7/widget/RecyclerView;->ak(I)V

    .line 101
    .line 102
    .line 103
    goto/16 :goto_0

    .line 104
    .line 105
    :cond_2
    iget-object p1, p0, Lhsn;->k:Lhwf;

    .line 106
    .line 107
    if-eqz p1, :cond_3

    .line 108
    .line 109
    iget-object v0, p0, Lhsn;->n:Lrco;

    .line 110
    .line 111
    invoke-static {v0}, Lrco;->w(Lrco;)Lxtw;

    .line 112
    .line 113
    .line 114
    move-result-object v0

    .line 115
    const/4 v2, 0x0

    .line 116
    invoke-interface {p1, v0, v2}, Lhwf;->ab(Lxtw;Lovu;)Z

    .line 117
    .line 118
    .line 119
    move-result p1

    .line 120
    if-eqz p1, :cond_3

    .line 121
    .line 122
    new-instance p1, Lhro;

    .line 123
    .line 124
    const/16 v0, 0xb

    .line 125
    .line 126
    invoke-direct {p1, v0}, Lhro;-><init>(I)V

    .line 127
    .line 128
    .line 129
    invoke-static {p1}, Lipw;->c(Ljava/util/function/Function;)V

    .line 130
    .line 131
    .line 132
    iget-object p1, p0, Lhsn;->c:Lqhw;

    .line 133
    .line 134
    sget-object v0, Lhxj;->c:Lhxj;

    .line 135
    .line 136
    iget-object v2, p0, Lhsn;->n:Lrco;

    .line 137
    .line 138
    invoke-virtual {p0}, Lhsn;->f()Lovu;

    .line 139
    .line 140
    .line 141
    move-result-object v5

    .line 142
    const/4 v6, 0x3

    .line 143
    new-array v6, v6, [Ljava/lang/Object;

    .line 144
    .line 145
    aput-object v2, v6, v1

    .line 146
    .line 147
    sget-object v1, Lxty;->i:Lxty;

    .line 148
    .line 149
    aput-object v1, v6, v4

    .line 150
    .line 151
    aput-object v5, v6, v3

    .line 152
    .line 153
    invoke-interface {p1, v0, v6}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 154
    .line 155
    .line 156
    :cond_3
    iget-object p0, p0, Lhsn;->G:Lhrk;

    .line 157
    .line 158
    if-eqz p0, :cond_9

    .line 159
    .line 160
    invoke-virtual {p0}, Lhrk;->B()V

    .line 161
    .line 162
    .line 163
    goto :goto_0

    .line 164
    :cond_4
    if-eqz p1, :cond_5

    .line 165
    .line 166
    iget-object p1, p1, Lqey;->e:Ljava/lang/Object;

    .line 167
    .line 168
    if-eqz p1, :cond_5

    .line 169
    .line 170
    check-cast p1, Ljava/lang/Integer;

    .line 171
    .line 172
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 173
    .line 174
    .line 175
    move-result v1

    .line 176
    :cond_5
    if-gez v1, :cond_6

    .line 177
    .line 178
    iget-object p1, p0, Lhsn;->q:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 179
    .line 180
    invoke-virtual {p1}, Ljava/util/concurrent/atomic/AtomicInteger;->get()I

    .line 181
    .line 182
    .line 183
    move-result v1

    .line 184
    :cond_6
    iget-object p1, p0, Lhsn;->G:Lhrk;

    .line 185
    .line 186
    if-eqz p1, :cond_9

    .line 187
    .line 188
    iget-object p0, p0, Lhsn;->w:Landroid/support/v7/widget/RecyclerView;

    .line 189
    .line 190
    if-eqz p0, :cond_9

    .line 191
    .line 192
    invoke-virtual {p0, v1}, Landroid/support/v7/widget/RecyclerView;->im(I)Lku;

    .line 193
    .line 194
    .line 195
    move-result-object p0

    .line 196
    iget-object v0, p1, Lhrk;->e:Ljava/util/List;

    .line 197
    .line 198
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 199
    .line 200
    .line 201
    move-result v2

    .line 202
    if-lt v1, v2, :cond_7

    .line 203
    .line 204
    sget-object p0, Lhrk;->a:Lxhg;

    .line 205
    .line 206
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 207
    .line 208
    .line 209
    move-result-object p0

    .line 210
    check-cast p0, Lxhd;

    .line 211
    .line 212
    const/16 p1, 0x16a

    .line 213
    .line 214
    const-string v2, "WritingToolsItemAdapterV2.java"

    .line 215
    .line 216
    const-string v3, "com/google/android/apps/inputmethod/libs/jarvis/WritingToolsItemAdapterV2"

    .line 217
    .line 218
    const-string v5, "selectItem"

    .line 219
    .line 220
    invoke-interface {p0, v3, v5, p1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 221
    .line 222
    .line 223
    move-result-object p0

    .line 224
    check-cast p0, Lxhd;

    .line 225
    .line 226
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 227
    .line 228
    .line 229
    move-result p1

    .line 230
    const-string v0, "Invalid index: %s (size: %s)"

    .line 231
    .line 232
    invoke-interface {p0, v0, v1, p1}, Lxhd;->z(Ljava/lang/String;II)V

    .line 233
    .line 234
    .line 235
    goto :goto_0

    .line 236
    :cond_7
    instance-of v2, p0, Lhrj;

    .line 237
    .line 238
    if-eqz v2, :cond_9

    .line 239
    .line 240
    check-cast p0, Lhrj;

    .line 241
    .line 242
    invoke-interface {v0, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 243
    .line 244
    .line 245
    move-result-object v0

    .line 246
    instance-of v1, v0, Lhpq;

    .line 247
    .line 248
    if-eqz v1, :cond_9

    .line 249
    .line 250
    check-cast v0, Lhpq;

    .line 251
    .line 252
    invoke-virtual {p1, p0}, Lhrk;->D(Lhrj;)V

    .line 253
    .line 254
    .line 255
    iget-object p0, p1, Lhrk;->o:Lhsn;

    .line 256
    .line 257
    invoke-virtual {p0, v0}, Lhsn;->w(Lhpq;)V

    .line 258
    .line 259
    .line 260
    goto :goto_0

    .line 261
    :cond_8
    iget p1, p0, Lhsn;->Z:I

    .line 262
    .line 263
    if-ne p1, v3, :cond_a

    .line 264
    .line 265
    invoke-virtual {p0}, Lhsn;->z()V

    .line 266
    .line 267
    .line 268
    :cond_9
    :goto_0
    move v1, v4

    .line 269
    :cond_a
    return v1
.end method

.method public final n()V
    .locals 2

    .line 1
    iget-object v0, p0, Lhsn;->g:Lhsl;

    .line 2
    .line 3
    if-nez v0, :cond_1

    .line 4
    .line 5
    iget-object v0, p0, Lhsn;->t:Landroid/view/View;

    .line 6
    .line 7
    if-eqz v0, :cond_1

    .line 8
    .line 9
    iget-object v1, p0, Lhsn;->B:Landroid/view/View;

    .line 10
    .line 11
    if-nez v1, :cond_0

    .line 12
    .line 13
    const v1, 0x7f0b0433

    .line 14
    .line 15
    .line 16
    invoke-virtual {v0, v1}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 17
    .line 18
    .line 19
    move-result-object v1

    .line 20
    iput-object v1, p0, Lhsn;->B:Landroid/view/View;

    .line 21
    .line 22
    :cond_0
    if-eqz v1, :cond_1

    .line 23
    .line 24
    new-instance v0, Lhsl;

    .line 25
    .line 26
    invoke-direct {v0, p0, v1}, Lhsl;-><init>(Lhsn;Landroid/view/View;)V

    .line 27
    .line 28
    .line 29
    iput-object v0, p0, Lhsn;->g:Lhsl;

    .line 30
    .line 31
    :cond_1
    return-void
.end method

.method public final o()V
    .locals 4

    .line 1
    iget-object v0, p0, Lhsn;->s:Landroid/view/View;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v1, p0, Lhsn;->N:Landroid/view/View$OnLayoutChangeListener;

    .line 6
    .line 7
    invoke-virtual {v0, v1}, Landroid/view/View;->removeOnLayoutChangeListener(Landroid/view/View$OnLayoutChangeListener;)V

    .line 8
    .line 9
    .line 10
    :cond_0
    invoke-virtual {p0}, Lhsn;->u()V

    .line 11
    .line 12
    .line 13
    iget-object v0, p0, Lhsn;->x:Landroid/support/v7/widget/RecyclerView;

    .line 14
    .line 15
    const/4 v1, 0x0

    .line 16
    if-eqz v0, :cond_2

    .line 17
    .line 18
    iget-object v2, p0, Lhsn;->ab:Ljz;

    .line 19
    .line 20
    invoke-virtual {v0, v2}, Landroid/support/v7/widget/RecyclerView;->aD(Ljz;)V

    .line 21
    .line 22
    .line 23
    iget-object v0, p0, Lhsn;->x:Landroid/support/v7/widget/RecyclerView;

    .line 24
    .line 25
    iget-object v2, p0, Lhsn;->M:Landroid/view/View$OnLayoutChangeListener;

    .line 26
    .line 27
    invoke-virtual {v0, v2}, Landroid/support/v7/widget/RecyclerView;->removeOnLayoutChangeListener(Landroid/view/View$OnLayoutChangeListener;)V

    .line 28
    .line 29
    .line 30
    iget-object v0, p0, Lhsn;->x:Landroid/support/v7/widget/RecyclerView;

    .line 31
    .line 32
    invoke-virtual {v0}, Landroid/support/v7/widget/RecyclerView;->z()V

    .line 33
    .line 34
    .line 35
    iget-object v0, p0, Lhsn;->H:Lhtt;

    .line 36
    .line 37
    if-eqz v0, :cond_1

    .line 38
    .line 39
    iget-object v2, p0, Lhsn;->x:Landroid/support/v7/widget/RecyclerView;

    .line 40
    .line 41
    const/4 v3, 0x1

    .line 42
    invoke-virtual {v0, v2, v3}, Lhtt;->Q(Landroid/support/v7/widget/RecyclerView;Z)V

    .line 43
    .line 44
    .line 45
    :cond_1
    iget-object v0, p0, Lhsn;->x:Landroid/support/v7/widget/RecyclerView;

    .line 46
    .line 47
    invoke-virtual {v0, v1}, Landroid/support/v7/widget/RecyclerView;->af(Ljx;)V

    .line 48
    .line 49
    .line 50
    iput-object v1, p0, Lhsn;->x:Landroid/support/v7/widget/RecyclerView;

    .line 51
    .line 52
    :cond_2
    iget-object v0, p0, Lhsn;->y:Landroid/view/View;

    .line 53
    .line 54
    if-eqz v0, :cond_3

    .line 55
    .line 56
    invoke-virtual {v0, v1}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 57
    .line 58
    .line 59
    iput-object v1, p0, Lhsn;->y:Landroid/view/View;

    .line 60
    .line 61
    :cond_3
    iget-object v0, p0, Lhsn;->z:Landroid/view/View;

    .line 62
    .line 63
    if-eqz v0, :cond_4

    .line 64
    .line 65
    invoke-virtual {v0, v1}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 66
    .line 67
    .line 68
    iput-object v1, p0, Lhsn;->z:Landroid/view/View;

    .line 69
    .line 70
    :cond_4
    iput-object v1, p0, Lhsn;->H:Lhtt;

    .line 71
    .line 72
    return-void
.end method

.method public final p()V
    .locals 1

    .line 1
    iget-object v0, p0, Lhsn;->d:Ljava/lang/Runnable;

    .line 2
    .line 3
    invoke-interface {v0}, Ljava/lang/Runnable;->run()V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Lhsn;->e:Lhsk;

    .line 7
    .line 8
    const/4 v0, 0x0

    .line 9
    invoke-virtual {p0, v0}, Lhsk;->e(Z)V

    .line 10
    .line 11
    .line 12
    return-void
.end method

.method public final q(Lovw;)V
    .locals 2

    .line 1
    iget v0, p0, Lhsn;->Z:I

    .line 2
    .line 3
    const/4 v1, 0x3

    .line 4
    if-eq v0, v1, :cond_0

    .line 5
    .line 6
    iget-object v1, p0, Lhsn;->J:Lhtf;

    .line 7
    .line 8
    invoke-virtual {v1, p1}, Lhtf;->c(Lovw;)V

    .line 9
    .line 10
    .line 11
    sget-object p1, Lhsm;->d:Lhsm;

    .line 12
    .line 13
    invoke-virtual {p0, v0, p1}, Lhsn;->P(ILhsm;)V

    .line 14
    .line 15
    .line 16
    :cond_0
    return-void
.end method

.method public final r(Lovu;)Z
    .locals 0

    .line 1
    invoke-virtual {p0, p1}, Lhsn;->J(Lovu;)Z

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    return p0
.end method

.method public final s(Ljava/util/List;Ljava/lang/CharSequence;Ljava/lang/CharSequence;)V
    .locals 7

    .line 1
    iget v0, p0, Lhsn;->Z:I

    .line 2
    .line 3
    const/4 v1, 0x3

    .line 4
    if-eq v0, v1, :cond_8

    .line 5
    .line 6
    invoke-interface {p1}, Ljava/util/List;->isEmpty()Z

    .line 7
    .line 8
    .line 9
    move-result v0

    .line 10
    if-eqz v0, :cond_0

    .line 11
    .line 12
    sget-object v0, Lovw;->b:Lovw;

    .line 13
    .line 14
    invoke-virtual {p0, v0}, Lhsn;->q(Lovw;)V

    .line 15
    .line 16
    .line 17
    :cond_0
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 18
    .line 19
    .line 20
    move-result v0

    .line 21
    const/4 v1, 0x1

    .line 22
    const/4 v2, 0x0

    .line 23
    if-ne v0, v1, :cond_1

    .line 24
    .line 25
    invoke-interface {p1, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 26
    .line 27
    .line 28
    move-result-object v0

    .line 29
    check-cast v0, Lovv;

    .line 30
    .line 31
    iget-object v0, v0, Lovv;->h:Lovw;

    .line 32
    .line 33
    sget-object v3, Lovw;->a:Lovw;

    .line 34
    .line 35
    if-eq v0, v3, :cond_1

    .line 36
    .line 37
    invoke-interface {p1, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 38
    .line 39
    .line 40
    move-result-object p1

    .line 41
    check-cast p1, Lovv;

    .line 42
    .line 43
    iget-object p1, p1, Lovv;->h:Lovw;

    .line 44
    .line 45
    invoke-virtual {p0, p1}, Lhsn;->q(Lovw;)V

    .line 46
    .line 47
    .line 48
    return-void

    .line 49
    :cond_1
    iget-object v0, p0, Lhsn;->J:Lhtf;

    .line 50
    .line 51
    sget-object v3, Lovw;->a:Lovw;

    .line 52
    .line 53
    invoke-virtual {v0, v3}, Lhtf;->c(Lovw;)V

    .line 54
    .line 55
    .line 56
    iget v0, p0, Lhsn;->Z:I

    .line 57
    .line 58
    sget-object v3, Lhsm;->c:Lhsm;

    .line 59
    .line 60
    invoke-virtual {p0, v0, v3}, Lhsn;->P(ILhsm;)V

    .line 61
    .line 62
    .line 63
    iget-object v0, p0, Lhsn;->G:Lhrk;

    .line 64
    .line 65
    if-eqz v0, :cond_8

    .line 66
    .line 67
    const-string v3, "Expected in UI thread, but not."

    .line 68
    .line 69
    invoke-static {v3}, Lpjh;->aC(Ljava/lang/String;)V

    .line 70
    .line 71
    .line 72
    iget-object v3, v0, Lhrk;->o:Lhsn;

    .line 73
    .line 74
    iput-boolean v2, v3, Lhsn;->S:Z

    .line 75
    .line 76
    invoke-virtual {v0}, Lhrk;->A()V

    .line 77
    .line 78
    .line 79
    if-eqz p2, :cond_2

    .line 80
    .line 81
    invoke-interface {p2}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 82
    .line 83
    .line 84
    move-result-object p2

    .line 85
    goto :goto_0

    .line 86
    :cond_2
    const/4 p2, 0x0

    .line 87
    :goto_0
    iput-object p2, v0, Lhrk;->i:Ljava/lang/String;

    .line 88
    .line 89
    invoke-virtual {v0}, Lhrk;->B()V

    .line 90
    .line 91
    .line 92
    iget-object p2, v0, Lhrk;->e:Ljava/util/List;

    .line 93
    .line 94
    invoke-interface {p2}, Ljava/util/List;->size()I

    .line 95
    .line 96
    .line 97
    move-result v4

    .line 98
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 99
    .line 100
    .line 101
    move-result v5

    .line 102
    invoke-interface {p2}, Ljava/util/List;->clear()V

    .line 103
    .line 104
    .line 105
    invoke-static {p1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 106
    .line 107
    .line 108
    move-result-object p1

    .line 109
    new-instance v6, Lhro;

    .line 110
    .line 111
    invoke-direct {v6, v1}, Lhro;-><init>(I)V

    .line 112
    .line 113
    .line 114
    invoke-interface {p1, v6}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 115
    .line 116
    .line 117
    move-result-object p1

    .line 118
    sget-object v1, Lwwd;->a:Lj$/util/stream/Collector;

    .line 119
    .line 120
    invoke-interface {p1, v1}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 121
    .line 122
    .line 123
    move-result-object p1

    .line 124
    check-cast p1, Ljava/util/Collection;

    .line 125
    .line 126
    invoke-interface {p2, p1}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 127
    .line 128
    .line 129
    invoke-static {v4, v5}, Ljava/lang/Math;->min(II)I

    .line 130
    .line 131
    .line 132
    move-result p1

    .line 133
    invoke-virtual {v0, v2, p1}, Ljx;->gT(II)V

    .line 134
    .line 135
    .line 136
    if-le v4, v5, :cond_3

    .line 137
    .line 138
    sub-int/2addr v4, v5

    .line 139
    invoke-virtual {v0, v5, v4}, Ljx;->gW(II)V

    .line 140
    .line 141
    .line 142
    goto :goto_1

    .line 143
    :cond_3
    if-ge v4, v5, :cond_4

    .line 144
    .line 145
    sub-int/2addr v5, v4

    .line 146
    invoke-virtual {v0, v4, v5}, Ljx;->gV(II)V

    .line 147
    .line 148
    .line 149
    :cond_4
    :goto_1
    iget-object p1, v3, Lhsn;->G:Lhrk;

    .line 150
    .line 151
    if-eqz p1, :cond_5

    .line 152
    .line 153
    invoke-virtual {p1}, Lhrk;->gJ()I

    .line 154
    .line 155
    .line 156
    move-result p1

    .line 157
    goto :goto_2

    .line 158
    :cond_5
    move p1, v2

    .line 159
    :goto_2
    iget-object p2, v3, Lhsn;->q:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 160
    .line 161
    invoke-virtual {p2, v2}, Ljava/util/concurrent/atomic/AtomicInteger;->set(I)V

    .line 162
    .line 163
    .line 164
    iget-object p2, v3, Lhsn;->w:Landroid/support/v7/widget/RecyclerView;

    .line 165
    .line 166
    iget-object p2, p2, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 167
    .line 168
    invoke-virtual {p2, v2}, Lkd;->aj(I)V

    .line 169
    .line 170
    .line 171
    new-instance p2, Lhrp;

    .line 172
    .line 173
    const/4 v1, 0x2

    .line 174
    invoke-direct {p2, v3, p1, v1}, Lhrp;-><init>(Ljava/lang/Object;II)V

    .line 175
    .line 176
    .line 177
    invoke-static {p2}, Lipw;->c(Ljava/util/function/Function;)V

    .line 178
    .line 179
    .line 180
    iput-boolean v2, v0, Lhrk;->h:Z

    .line 181
    .line 182
    if-nez p3, :cond_6

    .line 183
    .line 184
    const-string p1, ""

    .line 185
    .line 186
    goto :goto_3

    .line 187
    :cond_6
    invoke-interface {p3}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 188
    .line 189
    .line 190
    move-result-object p1

    .line 191
    :goto_3
    iput-object p1, v0, Lhrk;->j:Ljava/lang/String;

    .line 192
    .line 193
    iget-object p1, p0, Lhsn;->G:Lhrk;

    .line 194
    .line 195
    iget p0, p0, Lhsn;->Z:I

    .line 196
    .line 197
    if-ne p0, v1, :cond_7

    .line 198
    .line 199
    sget-object p0, Lhpp;->c:Lhpp;

    .line 200
    .line 201
    goto :goto_4

    .line 202
    :cond_7
    sget-object p0, Lhpp;->a:Lhpp;

    .line 203
    .line 204
    :goto_4
    invoke-virtual {p1, p0}, Lhrk;->C(Lhpp;)V

    .line 205
    .line 206
    .line 207
    :cond_8
    return-void
.end method

.method public final t()Z
    .locals 3

    .line 1
    iget-object v0, p0, Lhsn;->D:Lcom/google/android/material/button/MaterialButton;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_1

    .line 5
    .line 6
    invoke-virtual {v0}, Lcom/google/android/material/button/MaterialButton;->getVisibility()I

    .line 7
    .line 8
    .line 9
    move-result v0

    .line 10
    const/16 v2, 0x8

    .line 11
    .line 12
    if-eq v0, v2, :cond_1

    .line 13
    .line 14
    iget-object v0, p0, Lhsn;->G:Lhrk;

    .line 15
    .line 16
    if-eqz v0, :cond_1

    .line 17
    .line 18
    iget-object p0, p0, Lhsn;->q:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 19
    .line 20
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicInteger;->get()I

    .line 21
    .line 22
    .line 23
    move-result p0

    .line 24
    invoke-virtual {v0, p0}, Lhrk;->y(I)Lhpq;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    if-eqz p0, :cond_1

    .line 29
    .line 30
    iget-object p0, p0, Lhpq;->i:Lhpp;

    .line 31
    .line 32
    sget-object v0, Lhpp;->a:Lhpp;

    .line 33
    .line 34
    if-eq p0, v0, :cond_0

    .line 35
    .line 36
    sget-object v0, Lhpp;->c:Lhpp;

    .line 37
    .line 38
    if-ne p0, v0, :cond_1

    .line 39
    .line 40
    :cond_0
    const/4 v1, 0x1

    .line 41
    :cond_1
    return v1
.end method

.method public final u()V
    .locals 3

    .line 1
    iget-object v0, p0, Lhsn;->D:Lcom/google/android/material/button/MaterialButton;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    iget-object v2, p0, Lhsn;->N:Landroid/view/View$OnLayoutChangeListener;

    .line 7
    .line 8
    invoke-virtual {v0, v2}, Lcom/google/android/material/button/MaterialButton;->removeOnLayoutChangeListener(Landroid/view/View$OnLayoutChangeListener;)V

    .line 9
    .line 10
    .line 11
    iget-object v0, p0, Lhsn;->D:Lcom/google/android/material/button/MaterialButton;

    .line 12
    .line 13
    invoke-virtual {v0, v1}, Lcom/google/android/material/button/MaterialButton;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 14
    .line 15
    .line 16
    iput-object v1, p0, Lhsn;->D:Lcom/google/android/material/button/MaterialButton;

    .line 17
    .line 18
    :cond_0
    iget-object v0, p0, Lhsn;->F:Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;

    .line 19
    .line 20
    if-eqz v0, :cond_1

    .line 21
    .line 22
    invoke-virtual {v0, v1}, Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 23
    .line 24
    .line 25
    iput-object v1, p0, Lhsn;->F:Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;

    .line 26
    .line 27
    :cond_1
    iget-object v0, p0, Lhsn;->E:Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;

    .line 28
    .line 29
    if-eqz v0, :cond_2

    .line 30
    .line 31
    invoke-virtual {v0, v1}, Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 32
    .line 33
    .line 34
    iput-object v1, p0, Lhsn;->E:Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;

    .line 35
    .line 36
    :cond_2
    iput-object v1, p0, Lhsn;->ai:Landroid/view/View;

    .line 37
    .line 38
    return-void
.end method

.method public final v(Lhrj;Lhpq;)V
    .locals 1

    .line 1
    iget-object v0, p0, Lhsn;->G:Lhrk;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    if-eqz p1, :cond_0

    .line 6
    .line 7
    invoke-virtual {v0, p1}, Lhrk;->D(Lhrj;)V

    .line 8
    .line 9
    .line 10
    :cond_0
    invoke-virtual {p0, p2}, Lhsn;->w(Lhpq;)V

    .line 11
    .line 12
    .line 13
    return-void
.end method

.method public final w(Lhpq;)V
    .locals 29

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    iget-object v2, v0, Lhsn;->k:Lhwf;

    .line 6
    .line 7
    if-eqz v2, :cond_b

    .line 8
    .line 9
    invoke-interface {v2}, Lhwf;->F()Ljava/lang/CharSequence;

    .line 10
    .line 11
    .line 12
    move-result-object v3

    .line 13
    const/4 v4, 0x1

    .line 14
    const/4 v5, 0x0

    .line 15
    if-eqz v3, :cond_0

    .line 16
    .line 17
    move v3, v4

    .line 18
    goto :goto_0

    .line 19
    :cond_0
    move v3, v5

    .line 20
    :goto_0
    iget-object v6, v1, Lhpq;->e:Ljava/lang/CharSequence;

    .line 21
    .line 22
    if-nez v6, :cond_1

    .line 23
    .line 24
    iget-object v6, v1, Lhpq;->c:Ljava/lang/String;

    .line 25
    .line 26
    :cond_1
    iget-object v7, v1, Lhpq;->g:Lovu;

    .line 27
    .line 28
    sget-object v8, Lovu;->l:Lovu;

    .line 29
    .line 30
    const/4 v9, 0x3

    .line 31
    if-ne v7, v8, :cond_2

    .line 32
    .line 33
    iget-object v6, v1, Lhpq;->d:Lj$/util/Optional;

    .line 34
    .line 35
    new-instance v7, Lhnv;

    .line 36
    .line 37
    invoke-direct {v7, v2, v1, v9}, Lhnv;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 38
    .line 39
    .line 40
    invoke-virtual {v6}, Lj$/util/Optional;->isPresent()Z

    .line 41
    .line 42
    .line 43
    move-result v8

    .line 44
    if-ne v4, v8, :cond_3

    .line 45
    .line 46
    invoke-virtual {v6}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 47
    .line 48
    .line 49
    iget-object v6, v7, Lhnv;->a:Ljava/lang/Object;

    .line 50
    .line 51
    iget-object v7, v7, Lhnv;->b:Ljava/lang/Object;

    .line 52
    .line 53
    check-cast v7, Lhpq;

    .line 54
    .line 55
    iget-object v8, v7, Lhpq;->a:Ljava/lang/String;

    .line 56
    .line 57
    iget v7, v7, Lhpq;->f:I

    .line 58
    .line 59
    invoke-interface {v6}, Lhwf;->ac()V

    .line 60
    .line 61
    .line 62
    goto :goto_1

    .line 63
    :cond_2
    iget-object v8, v1, Lhpq;->a:Ljava/lang/String;

    .line 64
    .line 65
    iget v10, v1, Lhpq;->f:I

    .line 66
    .line 67
    invoke-interface {v2, v6, v8, v10, v7}, Lhwf;->U(Ljava/lang/CharSequence;Ljava/lang/String;ILovu;)V

    .line 68
    .line 69
    .line 70
    :cond_3
    :goto_1
    iget-object v6, v0, Lhsn;->p:Lj$/util/Optional;

    .line 71
    .line 72
    invoke-virtual {v6}, Lj$/util/Optional;->isPresent()Z

    .line 73
    .line 74
    .line 75
    move-result v6

    .line 76
    if-eqz v6, :cond_4

    .line 77
    .line 78
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 79
    .line 80
    .line 81
    move-result-wide v6

    .line 82
    iget-object v8, v0, Lhsn;->p:Lj$/util/Optional;

    .line 83
    .line 84
    invoke-virtual {v8}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 85
    .line 86
    .line 87
    move-result-object v8

    .line 88
    check-cast v8, Ljava/lang/Long;

    .line 89
    .line 90
    invoke-virtual {v8}, Ljava/lang/Long;->longValue()J

    .line 91
    .line 92
    .line 93
    move-result-wide v10

    .line 94
    sub-long/2addr v6, v10

    .line 95
    invoke-static {v6, v7}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 96
    .line 97
    .line 98
    move-result-object v6

    .line 99
    goto :goto_2

    .line 100
    :cond_4
    sget-object v6, Lj$/time/Duration;->ZERO:Lj$/time/Duration;

    .line 101
    .line 102
    :goto_2
    iget-object v7, v0, Lhsn;->c:Lqhw;

    .line 103
    .line 104
    sget-object v8, Lhxj;->l:Lhxj;

    .line 105
    .line 106
    iget-object v10, v0, Lhsn;->n:Lrco;

    .line 107
    .line 108
    invoke-static {v10}, Lrco;->w(Lrco;)Lxtw;

    .line 109
    .line 110
    .line 111
    move-result-object v10

    .line 112
    const/16 v11, 0x8

    .line 113
    .line 114
    new-array v12, v11, [Ljava/lang/Object;

    .line 115
    .line 116
    aput-object v10, v12, v5

    .line 117
    .line 118
    invoke-virtual {v0}, Lhsn;->f()Lovu;

    .line 119
    .line 120
    .line 121
    move-result-object v10

    .line 122
    const/4 v13, 0x2

    .line 123
    aput-object v10, v12, v13

    .line 124
    .line 125
    iget-object v10, v1, Lhpq;->c:Ljava/lang/String;

    .line 126
    .line 127
    iget-object v14, v1, Lhpq;->a:Ljava/lang/String;

    .line 128
    .line 129
    iget v15, v1, Lhpq;->f:I

    .line 130
    .line 131
    invoke-static {v15}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 132
    .line 133
    .line 134
    move-result-object v15

    .line 135
    const/16 v16, 0x5

    .line 136
    .line 137
    aput-object v15, v12, v16

    .line 138
    .line 139
    invoke-static {v3}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 140
    .line 141
    .line 142
    move-result-object v3

    .line 143
    sget-object v15, Lxty;->h:Lxty;

    .line 144
    .line 145
    aput-object v15, v12, v4

    .line 146
    .line 147
    aput-object v10, v12, v9

    .line 148
    .line 149
    const/4 v15, 0x4

    .line 150
    aput-object v14, v12, v15

    .line 151
    .line 152
    const/4 v14, 0x6

    .line 153
    aput-object v3, v12, v14

    .line 154
    .line 155
    const/4 v3, 0x7

    .line 156
    aput-object v6, v12, v3

    .line 157
    .line 158
    invoke-interface {v7, v8, v12}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 159
    .line 160
    .line 161
    iget v7, v0, Lhsn;->Z:I

    .line 162
    .line 163
    const/4 v12, 0x0

    .line 164
    if-ne v7, v15, :cond_7

    .line 165
    .line 166
    invoke-virtual {v0}, Lhsn;->N()Lhzh;

    .line 167
    .line 168
    .line 169
    move-result-object v7

    .line 170
    if-eqz v7, :cond_7

    .line 171
    .line 172
    move/from16 v17, v3

    .line 173
    .line 174
    iget-object v3, v0, Lhsn;->I:Lhtb;

    .line 175
    .line 176
    move/from16 v18, v5

    .line 177
    .line 178
    invoke-interface {v2}, Lhwf;->t()Landroid/content/Context;

    .line 179
    .line 180
    .line 181
    move-result-object v5

    .line 182
    move/from16 v19, v9

    .line 183
    .line 184
    const-string v9, "context"

    .line 185
    .line 186
    invoke-static {v5, v9}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 187
    .line 188
    .line 189
    const-string v9, "itemContent"

    .line 190
    .line 191
    invoke-static {v10, v9}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 192
    .line 193
    .line 194
    const-string v9, "elapsedTimeSinceSessionStart"

    .line 195
    .line 196
    invoke-static {v6, v9}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 197
    .line 198
    .line 199
    iget-object v9, v3, Lhtb;->e:Lhsv;

    .line 200
    .line 201
    move/from16 v20, v11

    .line 202
    .line 203
    if-eqz v9, :cond_5

    .line 204
    .line 205
    iget-object v11, v9, Lhsv;->b:Lovd;

    .line 206
    .line 207
    if-eqz v11, :cond_5

    .line 208
    .line 209
    iget-boolean v11, v11, Lovd;->d:Z

    .line 210
    .line 211
    if-ne v11, v4, :cond_5

    .line 212
    .line 213
    move v11, v4

    .line 214
    move/from16 v21, v11

    .line 215
    .line 216
    goto :goto_3

    .line 217
    :cond_5
    move/from16 v21, v4

    .line 218
    .line 219
    move/from16 v11, v18

    .line 220
    .line 221
    :goto_3
    iget-object v4, v3, Lhtb;->a:Lqhw;

    .line 222
    .line 223
    move/from16 v22, v14

    .line 224
    .line 225
    sget-object v14, Louz;->g:Louz;

    .line 226
    .line 227
    invoke-static/range {v18 .. v18}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 228
    .line 229
    .line 230
    move-result-object v23

    .line 231
    invoke-virtual {v7}, Lhzh;->a()Louu;

    .line 232
    .line 233
    .line 234
    move-result-object v24

    .line 235
    invoke-virtual {v3, v7}, Lhtb;->c(Lhzh;)Lrmc;

    .line 236
    .line 237
    .line 238
    move-result-object v25

    .line 239
    invoke-static {v5}, Lrme;->e(Landroid/content/Context;)Z

    .line 240
    .line 241
    .line 242
    move-result v5

    .line 243
    invoke-static {v5}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 244
    .line 245
    .line 246
    move-result-object v5

    .line 247
    invoke-virtual {v3, v7}, Lhtb;->j(Lhzh;)Z

    .line 248
    .line 249
    .line 250
    move-result v26

    .line 251
    invoke-static/range {v26 .. v26}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 252
    .line 253
    .line 254
    move-result-object v26

    .line 255
    move/from16 v27, v15

    .line 256
    .line 257
    iget-object v15, v3, Lhtb;->c:Lrco;

    .line 258
    .line 259
    iget-object v15, v15, Lrco;->i:Lj$/util/Optional;

    .line 260
    .line 261
    const/16 v28, 0xe

    .line 262
    .line 263
    const-string v8, "conversationHistory(...)"

    .line 264
    .line 265
    invoke-static {v15, v8}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 266
    .line 267
    .line 268
    const-string v8, ""

    .line 269
    .line 270
    invoke-static {v15, v8}, Lacyo;->D(Lj$/util/Optional;Ljava/lang/Object;)Ljava/lang/Object;

    .line 271
    .line 272
    .line 273
    move-result-object v8

    .line 274
    invoke-virtual {v3, v7, v11}, Lhtb;->h(Lhzh;Z)Ljava/lang/String;

    .line 275
    .line 276
    .line 277
    move-result-object v3

    .line 278
    if-eqz v9, :cond_6

    .line 279
    .line 280
    iget v7, v9, Lhsv;->a:I

    .line 281
    .line 282
    invoke-static {v7}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 283
    .line 284
    .line 285
    move-result-object v7

    .line 286
    goto :goto_4

    .line 287
    :cond_6
    move-object v7, v12

    .line 288
    :goto_4
    const/16 v9, 0xf

    .line 289
    .line 290
    new-array v9, v9, [Ljava/lang/Object;

    .line 291
    .line 292
    aput-object v6, v9, v18

    .line 293
    .line 294
    aput-object v23, v9, v21

    .line 295
    .line 296
    aput-object v10, v9, v13

    .line 297
    .line 298
    sget-object v6, Louk;->a:Louk;

    .line 299
    .line 300
    aput-object v6, v9, v19

    .line 301
    .line 302
    aput-object v6, v9, v27

    .line 303
    .line 304
    sget-object v6, Lyxd;->a:Lyxd;

    .line 305
    .line 306
    aput-object v6, v9, v16

    .line 307
    .line 308
    aput-object v24, v9, v22

    .line 309
    .line 310
    aput-object v25, v9, v17

    .line 311
    .line 312
    aput-object v5, v9, v20

    .line 313
    .line 314
    const/16 v5, 0x9

    .line 315
    .line 316
    aput-object v26, v9, v5

    .line 317
    .line 318
    const/16 v5, 0xa

    .line 319
    .line 320
    aput-object v8, v9, v5

    .line 321
    .line 322
    sget-object v5, Lxru;->b:Lxru;

    .line 323
    .line 324
    const/16 v6, 0xb

    .line 325
    .line 326
    aput-object v5, v9, v6

    .line 327
    .line 328
    sget-object v5, Lxrt;->a:Lxrt;

    .line 329
    .line 330
    const/16 v6, 0xc

    .line 331
    .line 332
    aput-object v5, v9, v6

    .line 333
    .line 334
    const/16 v5, 0xd

    .line 335
    .line 336
    aput-object v3, v9, v5

    .line 337
    .line 338
    aput-object v7, v9, v28

    .line 339
    .line 340
    invoke-interface {v4, v14, v9}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 341
    .line 342
    .line 343
    goto :goto_5

    .line 344
    :cond_7
    move/from16 v21, v4

    .line 345
    .line 346
    const/16 v28, 0xe

    .line 347
    .line 348
    :goto_5
    iget v3, v0, Lhsn;->Z:I

    .line 349
    .line 350
    if-ne v3, v13, :cond_8

    .line 351
    .line 352
    sget-object v3, Lipt;->f:Lipt;

    .line 353
    .line 354
    goto :goto_6

    .line 355
    :cond_8
    sget-object v3, Lipt;->e:Lipt;

    .line 356
    .line 357
    :goto_6
    new-instance v4, Lfqu;

    .line 358
    .line 359
    const/16 v5, 0x11

    .line 360
    .line 361
    invoke-direct {v4, v1, v3, v5, v12}, Lfqu;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 362
    .line 363
    .line 364
    invoke-static {v4}, Lipw;->c(Ljava/util/function/Function;)V

    .line 365
    .line 366
    .line 367
    iget-object v1, v0, Lhsn;->G:Lhrk;

    .line 368
    .line 369
    if-eqz v1, :cond_9

    .line 370
    .line 371
    invoke-virtual {v1}, Lhrk;->gJ()I

    .line 372
    .line 373
    .line 374
    move-result v4

    .line 375
    goto :goto_7

    .line 376
    :cond_9
    move/from16 v4, v21

    .line 377
    .line 378
    :goto_7
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 379
    .line 380
    .line 381
    move-result-object v1

    .line 382
    iget-object v3, v0, Lhsn;->n:Lrco;

    .line 383
    .line 384
    invoke-static {v1, v3}, Landroid/util/Pair;->create(Ljava/lang/Object;Ljava/lang/Object;)Landroid/util/Pair;

    .line 385
    .line 386
    .line 387
    move-result-object v1

    .line 388
    iget-object v3, v0, Lhsn;->ag:Lj$/util/Optional;

    .line 389
    .line 390
    invoke-virtual {v3}, Lj$/util/Optional;->isPresent()Z

    .line 391
    .line 392
    .line 393
    move-result v4

    .line 394
    if-eqz v4, :cond_a

    .line 395
    .line 396
    sget-object v4, Lnqi;->b:Lnqi;

    .line 397
    .line 398
    new-instance v5, Lhmm;

    .line 399
    .line 400
    move/from16 v6, v28

    .line 401
    .line 402
    invoke-direct {v5, v2, v1, v6, v12}, Lhmm;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 403
    .line 404
    .line 405
    invoke-virtual {v3}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 406
    .line 407
    .line 408
    move-result-object v1

    .line 409
    check-cast v1, Lj$/time/Duration;

    .line 410
    .line 411
    invoke-virtual {v1}, Lj$/time/Duration;->toMillis()J

    .line 412
    .line 413
    .line 414
    move-result-wide v1

    .line 415
    sget-object v3, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 416
    .line 417
    invoke-interface {v4, v5, v1, v2, v3}, Lycf;->a(Ljava/lang/Runnable;JLjava/util/concurrent/TimeUnit;)Lycd;

    .line 418
    .line 419
    .line 420
    goto :goto_8

    .line 421
    :cond_a
    const/16 v3, -0x27c7

    .line 422
    .line 423
    invoke-static {v3, v1}, Lojj;->e(ILjava/lang/Object;)Lojj;

    .line 424
    .line 425
    .line 426
    move-result-object v1

    .line 427
    invoke-interface {v2, v1}, Lhwf;->P(Lojj;)V

    .line 428
    .line 429
    .line 430
    :goto_8
    iget-object v0, v0, Lhsn;->d:Ljava/lang/Runnable;

    .line 431
    .line 432
    invoke-interface {v0}, Ljava/lang/Runnable;->run()V

    .line 433
    .line 434
    .line 435
    :cond_b
    return-void
.end method

.method public final x(F)V
    .locals 1

    .line 1
    iget-object v0, p0, Lhsn;->D:Lcom/google/android/material/button/MaterialButton;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0, p1}, Lcom/google/android/material/button/MaterialButton;->setAlpha(F)V

    .line 6
    .line 7
    .line 8
    :cond_0
    iget-object v0, p0, Lhsn;->E:Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;

    .line 9
    .line 10
    if-eqz v0, :cond_1

    .line 11
    .line 12
    invoke-virtual {v0, p1}, Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;->setAlpha(F)V

    .line 13
    .line 14
    .line 15
    :cond_1
    iget-object v0, p0, Lhsn;->F:Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;

    .line 16
    .line 17
    if-eqz v0, :cond_2

    .line 18
    .line 19
    invoke-virtual {v0, p1}, Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;->setAlpha(F)V

    .line 20
    .line 21
    .line 22
    :cond_2
    iget-object p0, p0, Lhsn;->K:Lhxt;

    .line 23
    .line 24
    if-eqz p0, :cond_3

    .line 25
    .line 26
    invoke-virtual {p0, p1}, Lhxt;->ae(F)V

    .line 27
    .line 28
    .line 29
    :cond_3
    return-void
.end method

.method final y(I)V
    .locals 4

    .line 1
    iget-object v0, p0, Lhsn;->q:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicInteger;->get()I

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    if-eq v1, p1, :cond_1

    .line 8
    .line 9
    iget-object v1, p0, Lhsn;->E:Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;

    .line 10
    .line 11
    const/4 v2, 0x0

    .line 12
    if-eqz v1, :cond_0

    .line 13
    .line 14
    iget-boolean v3, v1, Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;->a:Z

    .line 15
    .line 16
    if-eqz v3, :cond_0

    .line 17
    .line 18
    invoke-virtual {v1, v2}, Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;->setChecked(Z)V

    .line 19
    .line 20
    .line 21
    :cond_0
    iget-object p0, p0, Lhsn;->F:Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;

    .line 22
    .line 23
    if-eqz p0, :cond_1

    .line 24
    .line 25
    iget-boolean v1, p0, Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;->a:Z

    .line 26
    .line 27
    if-eqz v1, :cond_1

    .line 28
    .line 29
    invoke-virtual {p0, v2}, Lcom/google/android/libraries/inputmethod/widgets/CheckableImageView;->setChecked(Z)V

    .line 30
    .line 31
    .line 32
    :cond_1
    invoke-virtual {v0, p1}, Ljava/util/concurrent/atomic/AtomicInteger;->set(I)V

    .line 33
    .line 34
    .line 35
    new-instance p0, Lgcd;

    .line 36
    .line 37
    const/4 v0, 0x5

    .line 38
    invoke-direct {p0, p1, v0}, Lgcd;-><init>(II)V

    .line 39
    .line 40
    .line 41
    invoke-static {p0}, Lipw;->c(Ljava/util/function/Function;)V

    .line 42
    .line 43
    .line 44
    return-void
.end method

.method public final z()V
    .locals 7

    .line 1
    invoke-virtual {p0}, Lhsn;->d()Landroid/view/View;

    .line 2
    .line 3
    .line 4
    move-result-object v1

    .line 5
    if-eqz v1, :cond_1

    .line 6
    .line 7
    iget-object v0, p0, Lhsn;->B:Landroid/view/View;

    .line 8
    .line 9
    const/4 v2, 0x1

    .line 10
    if-eqz v0, :cond_0

    .line 11
    .line 12
    invoke-virtual {v0}, Landroid/view/View;->getVisibility()I

    .line 13
    .line 14
    .line 15
    move-result v0

    .line 16
    if-nez v0, :cond_0

    .line 17
    .line 18
    const/4 v2, 0x0

    .line 19
    :cond_0
    move v5, v2

    .line 20
    iget-object v0, p0, Lhsn;->k:Lhwf;

    .line 21
    .line 22
    if-eqz v0, :cond_1

    .line 23
    .line 24
    invoke-virtual {p0}, Lhsn;->a()Landroid/view/View;

    .line 25
    .line 26
    .line 27
    move-result-object v2

    .line 28
    new-instance v3, Lhmm;

    .line 29
    .line 30
    const/16 v4, 0xd

    .line 31
    .line 32
    const/4 v6, 0x0

    .line 33
    invoke-direct {v3, p0, v1, v4, v6}, Lhmm;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 34
    .line 35
    .line 36
    invoke-virtual {p0}, Lhsn;->L()Z

    .line 37
    .line 38
    .line 39
    iget-object v4, p0, Lhsn;->ae:Lmrd;

    .line 40
    .line 41
    iget-object v6, p0, Lhsn;->n:Lrco;

    .line 42
    .line 43
    invoke-interface/range {v0 .. v6}, Lhwf;->ad(Landroid/view/View;Landroid/view/View;Ljava/lang/Runnable;Lmrd;ZLrco;)V

    .line 44
    .line 45
    .line 46
    :cond_1
    return-void
.end method
