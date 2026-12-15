.class public final Ljuf;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lpqk;
.implements Ljwx;


# static fields
.field public static final a:Lxhg;


# instance fields
.field public A:Ljava/lang/Runnable;

.field public B:Ljava/lang/Runnable;

.field public C:Lnev;

.field public D:Z

.field public final E:Lnyp;

.field public final F:Lmbk;

.field public final G:Ldis;

.field private final H:Lqzm;

.field private final I:Lgtt;

.field private final J:Lactd;

.field private final K:Lgto;

.field private final L:I

.field private final M:Ljava/util/Map;

.field private N:I

.field private final O:Lmg;

.field private final P:Ljava/util/function/BiConsumer;

.field private final Q:Lpqk;

.field private final R:Landroid/view/View;

.field public final b:Landroid/content/Context;

.field public final c:Lcom/google/android/apps/inputmethod/libs/search/widget/CategoryViewPager;

.field public final d:Landroid/view/View;

.field public final e:Ljwy;

.field public final f:Lgzw;

.field public final g:Lhba;

.field public final h:I

.field public final i:Lgzy;

.field public final j:Lqhw;

.field public final k:Lpnq;

.field public final l:Ljrt;

.field public final m:Ljxf;

.field public n:Ljue;

.field public o:Lgol;

.field public p:Lhbm;

.field public q:Lwyx;

.field public r:I

.field public s:I

.field public t:Ljava/lang/String;

.field public u:Lojw;

.field public final v:Ljava/util/concurrent/atomic/AtomicBoolean;

.field public final w:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

.field public x:Z

.field public final y:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

.field public z:Ljava/lang/Runnable;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/search/sticker/TabletPagerController"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Ljuf;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lpnq;Lgzw;Lgxq;Lqzm;Lgtt;Ldis;Lhba;Lgto;Lqhw;Ljrt;)V
    .locals 3

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    new-instance v0, Lazo;

    invoke-direct {v0}, Lazo;-><init>()V

    iput-object v0, p0, Ljuf;->M:Ljava/util/Map;

    sget-object v0, Ljue;->a:Ljue;

    iput-object v0, p0, Ljuf;->n:Ljue;

    .line 2
    sget-object v0, Lgon;->a:Lgol;

    iput-object v0, p0, Ljuf;->o:Lgol;

    .line 3
    sget-object v0, Lhbm;->a:Lhbm;

    iput-object v0, p0, Ljuf;->p:Lhbm;

    .line 4
    sget-object v0, Lxed;->a:Lwyx;

    iput-object v0, p0, Ljuf;->q:Lwyx;

    const/4 v0, -0x1

    iput v0, p0, Ljuf;->r:I

    iput v0, p0, Ljuf;->s:I

    const-string v1, ""

    iput-object v1, p0, Ljuf;->t:Ljava/lang/String;

    sget-object v1, Lojw;->c:Lojw;

    iput-object v1, p0, Ljuf;->u:Lojw;

    new-instance v1, Ljava/util/concurrent/atomic/AtomicBoolean;

    const/4 v2, 0x0

    .line 5
    invoke-direct {v1, v2}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>(Z)V

    iput-object v1, p0, Ljuf;->v:Ljava/util/concurrent/atomic/AtomicBoolean;

    iput-boolean v2, p0, Ljuf;->x:Z

    iput v0, p0, Ljuf;->N:I

    new-instance v0, Lnyp;

    .line 6
    invoke-direct {v0}, Lnyp;-><init>()V

    iput-object v0, p0, Ljuf;->E:Lnyp;

    sget-object v0, Ljvi;->a:Ljava/lang/Runnable;

    iput-object v0, p0, Ljuf;->z:Ljava/lang/Runnable;

    iput-object v0, p0, Ljuf;->A:Ljava/lang/Runnable;

    new-instance v0, Ljub;

    invoke-direct {v0, p0, v2}, Ljub;-><init>(Ljava/lang/Object;I)V

    iput-object v0, p0, Ljuf;->P:Ljava/util/function/BiConsumer;

    iput-object p0, p0, Ljuf;->Q:Lpqk;

    sget-object v1, Lnev;->a:Lnev;

    iput-object v1, p0, Ljuf;->C:Lnev;

    iput-object p1, p0, Ljuf;->b:Landroid/content/Context;

    iput-object p5, p0, Ljuf;->H:Lqzm;

    iput-object p6, p0, Ljuf;->I:Lgtt;

    iput-object p3, p0, Ljuf;->f:Lgzw;

    .line 7
    invoke-static {p1}, Lkvl;->T(Landroid/content/Context;)I

    move-result p3

    iput p3, p0, Ljuf;->h:I

    .line 8
    invoke-static {p1}, Lkvl;->S(Landroid/content/Context;)I

    move-result p3

    iput p3, p0, Ljuf;->L:I

    new-instance p3, Lsr;

    const/4 p5, 0x7

    invoke-direct {p3, p0, p5}, Lsr;-><init>(Ljava/lang/Object;I)V

    iput-object p3, p0, Ljuf;->J:Lactd;

    iput-object p10, p0, Ljuf;->j:Lqhw;

    iput-object p7, p0, Ljuf;->G:Ldis;

    iput-object p8, p0, Ljuf;->g:Lhba;

    iput-object p9, p0, Ljuf;->K:Lgto;

    iput-object p2, p0, Ljuf;->k:Lpnq;

    iput-object p11, p0, Ljuf;->l:Ljrt;

    .line 9
    invoke-virtual {p4}, Lgxq;->a()Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    move-result-object p3

    const p4, 0x7f0b02d6

    .line 10
    invoke-static {p3, p4}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    move-result-object p4

    check-cast p4, Lcom/google/android/apps/inputmethod/libs/search/widget/CategoryViewPager;

    iput-object p4, p0, Ljuf;->c:Lcom/google/android/apps/inputmethod/libs/search/widget/CategoryViewPager;

    const p5, 0x7f0b02c7

    .line 11
    invoke-static {p3, p5}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    move-result-object p5

    iput-object p5, p0, Ljuf;->d:Landroid/view/View;

    .line 12
    invoke-virtual {p4}, Lcom/google/android/apps/inputmethod/libs/search/widget/CategoryViewPager;->y()V

    new-instance p4, Lgzy;

    const-class p5, Lhbe;

    invoke-direct {p4, p5}, Lgzy;-><init>(Ljava/lang/Class;)V

    iput-object p4, p0, Ljuf;->i:Lgzy;

    new-instance p4, Ljwy;

    .line 13
    invoke-direct {p4, p1, p0}, Lpqh;-><init>(Landroid/content/Context;Lpqk;)V

    iput-object p4, p0, Ljuf;->e:Ljwy;

    const p1, 0x7f0b0171

    .line 14
    invoke-static {p3, p1}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    move-result-object p1

    check-cast p1, Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    iput-object p1, p0, Ljuf;->y:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    iput-object p3, p0, Ljuf;->w:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    new-instance p1, Lmg;

    new-instance p4, Ljud;

    .line 15
    invoke-direct {p4, v0}, Ljud;-><init>(Ljava/util/function/BiConsumer;)V

    invoke-direct {p1, p4}, Lmg;-><init>(Lmb;)V

    iput-object p1, p0, Ljuf;->O:Lmg;

    new-instance p1, Ljxf;

    invoke-direct {p1}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Ljuf;->m:Ljxf;

    const p1, 0x7f0b0761

    .line 16
    invoke-static {p3, p1}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    move-result-object p1

    iput-object p1, p0, Ljuf;->R:Landroid/view/View;

    new-instance p4, Lmbk;

    .line 17
    invoke-interface {p2}, Lpnq;->E()Lqxf;

    move-result-object p5

    .line 18
    invoke-interface {p2}, Lpnq;->dB()Lmrd;

    move-result-object p2

    const p6, 0x7f0b07a7

    .line 19
    invoke-static {p3, p6}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    move-result-object p3

    invoke-direct {p4, p5, p2, p3}, Lmbk;-><init>(Lqxf;Lmrd;Landroid/view/View;)V

    iput-object p4, p0, Ljuf;->F:Lmbk;

    .line 20
    sget-object p2, Lgxe;->a:Lgxe;

    .line 21
    invoke-static {p2}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    move-result-object p2

    new-instance p3, Ljma;

    const/4 p5, 0x5

    invoke-direct {p3, p0, p5}, Ljma;-><init>(Ljava/lang/Object;I)V

    .line 22
    invoke-virtual {p4, p2, p3}, Lmbk;->o(Ljava/util/List;Lgxh;)V

    const p2, 0x7f0b0760

    .line 23
    invoke-static {p1, p2}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    move-result-object p1

    new-instance p2, Ljoe;

    const/16 p3, 0xc

    invoke-direct {p2, p0, p3}, Ljoe;-><init>(Ljava/lang/Object;I)V

    .line 24
    invoke-virtual {p1, p2}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    return-void
.end method

.method public static i(Landroid/view/View;)Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;
    .locals 1

    .line 1
    const v0, 0x7f0b2901

    .line 2
    .line 3
    .line 4
    invoke-static {p0, v0}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    .line 5
    .line 6
    .line 7
    move-result-object p0

    .line 8
    check-cast p0, Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 9
    .line 10
    return-object p0
.end method

.method private static x(Lhbk;)Ljava/lang/String;
    .locals 1
    .annotation runtime Ljava/lang/Deprecated;
    .end annotation

    .line 1
    const-string v0, "featured/"

    .line 2
    .line 3
    iget-object p0, p0, Lhbk;->b:Ljava/lang/String;

    .line 4
    .line 5
    invoke-virtual {v0, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    return-object p0
.end method

.method private final y(Lxqo;Ljava/lang/String;IILxqk;)V
    .locals 5

    .line 1
    sget-object v0, Lgyn;->B:Lgyn;

    .line 2
    .line 3
    sget-object v1, Lxqp;->a:Lxqp;

    .line 4
    .line 5
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    invoke-virtual {v1}, Laawz;->O()V

    .line 10
    .line 11
    .line 12
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 13
    .line 14
    check-cast v2, Lxqp;

    .line 15
    .line 16
    const/4 v3, 0x3

    .line 17
    iput v3, v2, Lxqp;->c:I

    .line 18
    .line 19
    iget v3, v2, Lxqp;->b:I

    .line 20
    .line 21
    const/4 v4, 0x1

    .line 22
    or-int/2addr v3, v4

    .line 23
    iput v3, v2, Lxqp;->b:I

    .line 24
    .line 25
    invoke-virtual {v1}, Laawz;->O()V

    .line 26
    .line 27
    .line 28
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 29
    .line 30
    check-cast v2, Lxqp;

    .line 31
    .line 32
    iget p1, p1, Lxqo;->w:I

    .line 33
    .line 34
    iput p1, v2, Lxqp;->d:I

    .line 35
    .line 36
    iget p1, v2, Lxqp;->b:I

    .line 37
    .line 38
    or-int/lit8 p1, p1, 0x2

    .line 39
    .line 40
    iput p1, v2, Lxqp;->b:I

    .line 41
    .line 42
    sget-object p1, Lxql;->a:Lxql;

    .line 43
    .line 44
    invoke-virtual {p1}, Laaxe;->n()Laawz;

    .line 45
    .line 46
    .line 47
    move-result-object p1

    .line 48
    invoke-virtual {p1}, Laawz;->O()V

    .line 49
    .line 50
    .line 51
    iget-object v2, p1, Laawz;->b:Laaxe;

    .line 52
    .line 53
    check-cast v2, Lxql;

    .line 54
    .line 55
    iget p5, p5, Lxqk;->t:I

    .line 56
    .line 57
    iput p5, v2, Lxql;->f:I

    .line 58
    .line 59
    iget p5, v2, Lxql;->b:I

    .line 60
    .line 61
    or-int/lit8 p5, p5, 0x8

    .line 62
    .line 63
    iput p5, v2, Lxql;->b:I

    .line 64
    .line 65
    invoke-virtual {p1}, Laawz;->O()V

    .line 66
    .line 67
    .line 68
    iget-object p5, p1, Laawz;->b:Laaxe;

    .line 69
    .line 70
    check-cast p5, Lxql;

    .line 71
    .line 72
    invoke-static {p2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 73
    .line 74
    .line 75
    iget v2, p5, Lxql;->b:I

    .line 76
    .line 77
    or-int/2addr v2, v4

    .line 78
    iput v2, p5, Lxql;->b:I

    .line 79
    .line 80
    iput-object p2, p5, Lxql;->c:Ljava/lang/String;

    .line 81
    .line 82
    invoke-virtual {p1}, Laawz;->O()V

    .line 83
    .line 84
    .line 85
    iget-object p2, p1, Laawz;->b:Laaxe;

    .line 86
    .line 87
    check-cast p2, Lxql;

    .line 88
    .line 89
    if-eqz p4, :cond_0

    .line 90
    .line 91
    add-int/lit8 p4, p4, -0x1

    .line 92
    .line 93
    iget-object p0, p0, Ljuf;->j:Lqhw;

    .line 94
    .line 95
    iput p4, p2, Lxql;->d:I

    .line 96
    .line 97
    iget p4, p2, Lxql;->b:I

    .line 98
    .line 99
    or-int/lit8 p4, p4, 0x2

    .line 100
    .line 101
    iput p4, p2, Lxql;->b:I

    .line 102
    .line 103
    invoke-virtual {p1}, Laawz;->O()V

    .line 104
    .line 105
    .line 106
    iget-object p2, p1, Laawz;->b:Laaxe;

    .line 107
    .line 108
    check-cast p2, Lxql;

    .line 109
    .line 110
    iget p4, p2, Lxql;->b:I

    .line 111
    .line 112
    or-int/lit8 p4, p4, 0x4

    .line 113
    .line 114
    iput p4, p2, Lxql;->b:I

    .line 115
    .line 116
    iput p3, p2, Lxql;->e:I

    .line 117
    .line 118
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 119
    .line 120
    .line 121
    move-result-object p1

    .line 122
    check-cast p1, Lxql;

    .line 123
    .line 124
    invoke-virtual {v1}, Laawz;->O()V

    .line 125
    .line 126
    .line 127
    iget-object p2, v1, Laawz;->b:Laaxe;

    .line 128
    .line 129
    check-cast p2, Lxqp;

    .line 130
    .line 131
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 132
    .line 133
    .line 134
    iput-object p1, p2, Lxqp;->f:Lxql;

    .line 135
    .line 136
    iget p1, p2, Lxqp;->b:I

    .line 137
    .line 138
    or-int/lit8 p1, p1, 0x8

    .line 139
    .line 140
    iput p1, p2, Lxqp;->b:I

    .line 141
    .line 142
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 143
    .line 144
    .line 145
    move-result-object p1

    .line 146
    new-array p2, v4, [Ljava/lang/Object;

    .line 147
    .line 148
    const/4 p3, 0x0

    .line 149
    aput-object p1, p2, p3

    .line 150
    .line 151
    invoke-interface {p0, v0, p2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 152
    .line 153
    .line 154
    return-void

    .line 155
    :cond_0
    const/4 p0, 0x0

    .line 156
    throw p0
.end method


# virtual methods
.method public final a(Landroid/view/View;)V
    .locals 2

    .line 1
    iget-object v0, p0, Ljuf;->E:Lnyp;

    .line 2
    .line 3
    invoke-virtual {v0, p1}, Lnyp;->c(Ljava/lang/Object;)V

    .line 4
    .line 5
    .line 6
    invoke-static {p1}, Ljuf;->i(Landroid/view/View;)Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 7
    .line 8
    .line 9
    move-result-object v0

    .line 10
    invoke-virtual {v0}, Landroid/support/v7/widget/RecyclerView;->A()V

    .line 11
    .line 12
    .line 13
    const/4 v1, 0x1

    .line 14
    invoke-virtual {v0, v1}, Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;->setVerticalScrollBarEnabled(Z)V

    .line 15
    .line 16
    .line 17
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;->a()Lreh;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    iget-object p0, p0, Ljuf;->M:Ljava/util/Map;

    .line 22
    .line 23
    invoke-interface {p0, p1}, Ljava/util/Map;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    check-cast p0, La;

    .line 28
    .line 29
    if-eqz v1, :cond_1

    .line 30
    .line 31
    if-eqz p0, :cond_0

    .line 32
    .line 33
    invoke-virtual {v1, p0}, Ljx;->ha(La;)V

    .line 34
    .line 35
    .line 36
    :cond_0
    invoke-virtual {v1}, Lreh;->J()V

    .line 37
    .line 38
    .line 39
    :cond_1
    const/4 p0, 0x0

    .line 40
    invoke-virtual {v0, p0}, Landroid/support/v7/widget/RecyclerView;->af(Ljx;)V

    .line 41
    .line 42
    .line 43
    invoke-virtual {v0, p0}, Landroid/support/v7/widget/RecyclerView;->ai(Lkd;)V

    .line 44
    .line 45
    .line 46
    return-void
.end method

.method public final b(Landroid/view/View;I)V
    .locals 16

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    move/from16 v2, p2

    .line 6
    .line 7
    invoke-static {v1}, Ljuf;->i(Landroid/view/View;)Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 8
    .line 9
    .line 10
    move-result-object v3

    .line 11
    iget-object v4, v0, Ljuf;->n:Ljue;

    .line 12
    .line 13
    sget-object v5, Ljue;->h:Ljue;

    .line 14
    .line 15
    const/16 v6, 0x13

    .line 16
    .line 17
    const/4 v7, 0x4

    .line 18
    const/4 v8, 0x1

    .line 19
    const/4 v9, 0x2

    .line 20
    const/4 v10, 0x0

    .line 21
    const/4 v11, 0x0

    .line 22
    if-ne v4, v5, :cond_0

    .line 23
    .line 24
    iget-object v4, v0, Ljuf;->b:Landroid/content/Context;

    .line 25
    .line 26
    new-instance v5, Lwza;

    .line 27
    .line 28
    invoke-direct {v5, v7}, Lwza;-><init>(I)V

    .line 29
    .line 30
    .line 31
    iget-object v7, v0, Ljuf;->O:Lmg;

    .line 32
    .line 33
    new-instance v12, Ljst;

    .line 34
    .line 35
    invoke-direct {v12, v9}, Ljst;-><init>(I)V

    .line 36
    .line 37
    .line 38
    invoke-static {v7, v10, v12}, Ljvi;->c(Lmg;ZLjava/util/function/BiConsumer;)Lrfc;

    .line 39
    .line 40
    .line 41
    move-result-object v12

    .line 42
    const-class v13, Lhbk;

    .line 43
    .line 44
    invoke-virtual {v5, v13, v12}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 45
    .line 46
    .line 47
    invoke-static {v5, v4, v7}, Lrfl;->b(Lwza;Landroid/content/Context;Lmg;)Lreh;

    .line 48
    .line 49
    .line 50
    move-result-object v4

    .line 51
    goto/16 :goto_1

    .line 52
    .line 53
    :cond_0
    new-instance v4, Ljsf;

    .line 54
    .line 55
    invoke-direct {v4, v0, v2, v9}, Ljsf;-><init>(Ljava/lang/Object;II)V

    .line 56
    .line 57
    .line 58
    iget-object v5, v0, Ljuf;->b:Landroid/content/Context;

    .line 59
    .line 60
    new-instance v12, Lwza;

    .line 61
    .line 62
    invoke-direct {v12, v7}, Lwza;-><init>(I)V

    .line 63
    .line 64
    .line 65
    iget-object v7, v0, Ljuf;->k:Lpnq;

    .line 66
    .line 67
    new-instance v13, Lgon;

    .line 68
    .line 69
    invoke-interface {v7}, Lpnq;->dB()Lmrd;

    .line 70
    .line 71
    .line 72
    move-result-object v7

    .line 73
    invoke-direct {v13, v7}, Lgon;-><init>(Lmrd;)V

    .line 74
    .line 75
    .line 76
    const-class v7, Lgol;

    .line 77
    .line 78
    invoke-virtual {v12, v7, v13}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 79
    .line 80
    .line 81
    new-instance v7, Ljqg;

    .line 82
    .line 83
    const/16 v13, 0x12

    .line 84
    .line 85
    invoke-direct {v7, v0, v13}, Ljqg;-><init>(Ljava/lang/Object;I)V

    .line 86
    .line 87
    .line 88
    iget-object v13, v0, Ljuf;->E:Lnyp;

    .line 89
    .line 90
    new-instance v14, Lpqu;

    .line 91
    .line 92
    invoke-direct {v14}, Lpqu;-><init>()V

    .line 93
    .line 94
    .line 95
    new-instance v15, Ljug;

    .line 96
    .line 97
    invoke-direct {v15, v7, v13, v4}, Ljug;-><init>(Ljava/util/function/BiConsumer;Lnyp;Lwqz;)V

    .line 98
    .line 99
    .line 100
    const v7, 0x7f0e0048

    .line 101
    .line 102
    .line 103
    invoke-virtual {v14, v7, v15}, Lpqu;->f(ILwqz;)V

    .line 104
    .line 105
    .line 106
    invoke-virtual {v14}, Lpqu;->b()Lrfc;

    .line 107
    .line 108
    .line 109
    move-result-object v7

    .line 110
    const-class v14, Lozf;

    .line 111
    .line 112
    invoke-virtual {v12, v14, v7}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 113
    .line 114
    .line 115
    new-instance v7, Ljsg;

    .line 116
    .line 117
    const/4 v14, 0x6

    .line 118
    invoke-direct {v7, v0, v14}, Ljsg;-><init>(Ljava/lang/Object;I)V

    .line 119
    .line 120
    .line 121
    new-instance v14, Ljqg;

    .line 122
    .line 123
    invoke-direct {v14, v0, v6}, Ljqg;-><init>(Ljava/lang/Object;I)V

    .line 124
    .line 125
    .line 126
    new-instance v15, Lpqu;

    .line 127
    .line 128
    invoke-direct {v15}, Lpqu;-><init>()V

    .line 129
    .line 130
    .line 131
    new-instance v9, Ljui;

    .line 132
    .line 133
    invoke-direct {v9, v7, v14, v13, v4}, Ljui;-><init>(Lwsj;Ljava/util/function/BiConsumer;Lnyp;Lwqz;)V

    .line 134
    .line 135
    .line 136
    const v4, 0x7f0e0046

    .line 137
    .line 138
    .line 139
    invoke-virtual {v15, v4, v9}, Lpqu;->f(ILwqz;)V

    .line 140
    .line 141
    .line 142
    invoke-virtual {v15}, Lpqu;->b()Lrfc;

    .line 143
    .line 144
    .line 145
    move-result-object v4

    .line 146
    const-class v7, Lhbe;

    .line 147
    .line 148
    invoke-virtual {v12, v7, v4}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 149
    .line 150
    .line 151
    iget-object v4, v0, Ljuf;->n:Ljue;

    .line 152
    .line 153
    sget-object v7, Ljue;->e:Ljue;

    .line 154
    .line 155
    iget-object v9, v0, Ljuf;->G:Ldis;

    .line 156
    .line 157
    if-ne v4, v7, :cond_1

    .line 158
    .line 159
    new-instance v4, Ljqg;

    .line 160
    .line 161
    const/16 v7, 0x14

    .line 162
    .line 163
    invoke-direct {v4, v0, v7}, Ljqg;-><init>(Ljava/lang/Object;I)V

    .line 164
    .line 165
    .line 166
    new-instance v7, Ljub;

    .line 167
    .line 168
    invoke-direct {v7, v0, v8}, Ljub;-><init>(Ljava/lang/Object;I)V

    .line 169
    .line 170
    .line 171
    invoke-static {v5, v9, v4, v7}, Ljvi;->d(Landroid/content/Context;Ldis;Ljava/util/function/BiConsumer;Ljava/util/function/BiConsumer;)Lrfc;

    .line 172
    .line 173
    .line 174
    move-result-object v4

    .line 175
    const-class v7, Ljro;

    .line 176
    .line 177
    invoke-virtual {v12, v7, v4}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 178
    .line 179
    .line 180
    goto :goto_0

    .line 181
    :cond_1
    new-instance v4, Ljua;

    .line 182
    .line 183
    invoke-direct {v4, v0}, Ljua;-><init>(Ljuf;)V

    .line 184
    .line 185
    .line 186
    iget-object v7, v0, Ljuf;->z:Ljava/lang/Runnable;

    .line 187
    .line 188
    invoke-static {v9, v4, v7}, Ljvi;->e(Ldis;Ljava/util/function/BiConsumer;Ljava/lang/Runnable;)Lrfc;

    .line 189
    .line 190
    .line 191
    move-result-object v4

    .line 192
    const-class v7, Ljsw;

    .line 193
    .line 194
    invoke-virtual {v12, v7, v4}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 195
    .line 196
    .line 197
    :goto_0
    invoke-static {v12, v5, v11}, Lrfl;->b(Lwza;Landroid/content/Context;Lmg;)Lreh;

    .line 198
    .line 199
    .line 200
    move-result-object v4

    .line 201
    :goto_1
    invoke-virtual {v3, v4}, Landroid/support/v7/widget/RecyclerView;->af(Ljx;)V

    .line 202
    .line 203
    .line 204
    iget-object v5, v0, Ljuf;->J:Lactd;

    .line 205
    .line 206
    invoke-interface {v5}, Lactd;->get()Ljava/lang/Object;

    .line 207
    .line 208
    .line 209
    move-result-object v5

    .line 210
    iget-object v7, v0, Ljuf;->n:Ljue;

    .line 211
    .line 212
    sget-object v9, Ljue;->e:Ljue;

    .line 213
    .line 214
    if-ne v7, v9, :cond_2

    .line 215
    .line 216
    iget v7, v0, Ljuf;->L:I

    .line 217
    .line 218
    goto :goto_2

    .line 219
    :cond_2
    iget v7, v0, Ljuf;->h:I

    .line 220
    .line 221
    :goto_2
    move-object v12, v5

    .line 222
    check-cast v12, Landroid/support/v7/widget/GridLayoutManager;

    .line 223
    .line 224
    invoke-virtual {v12, v7}, Landroid/support/v7/widget/GridLayoutManager;->A(I)V

    .line 225
    .line 226
    .line 227
    check-cast v5, Lkd;

    .line 228
    .line 229
    invoke-virtual {v3, v5}, Landroid/support/v7/widget/RecyclerView;->ai(Lkd;)V

    .line 230
    .line 231
    .line 232
    iget-object v5, v0, Ljuf;->n:Ljue;

    .line 233
    .line 234
    if-ne v5, v9, :cond_3

    .line 235
    .line 236
    if-gtz v2, :cond_c

    .line 237
    .line 238
    :cond_3
    invoke-virtual {v5}, Ljue;->ordinal()I

    .line 239
    .line 240
    .line 241
    move-result v5

    .line 242
    const/4 v7, 0x5

    .line 243
    packed-switch v5, :pswitch_data_0

    .line 244
    .line 245
    .line 246
    goto/16 :goto_5

    .line 247
    .line 248
    :pswitch_0
    iget-object v2, v0, Ljuf;->p:Lhbm;

    .line 249
    .line 250
    iget-object v2, v2, Lhbm;->d:Lwyx;

    .line 251
    .line 252
    const-class v3, Lhbk;

    .line 253
    .line 254
    invoke-virtual {v4, v3, v2}, Lreh;->T(Ljava/lang/Class;Ljava/util/Collection;)V

    .line 255
    .line 256
    .line 257
    goto/16 :goto_5

    .line 258
    .line 259
    :pswitch_1
    iget-object v2, v0, Ljuf;->q:Lwyx;

    .line 260
    .line 261
    const-class v5, Lhbe;

    .line 262
    .line 263
    invoke-virtual {v4, v5, v2}, Lreh;->T(Ljava/lang/Class;Ljava/util/Collection;)V

    .line 264
    .line 265
    .line 266
    iget-object v2, v0, Ljuf;->i:Lgzy;

    .line 267
    .line 268
    invoke-virtual {v3, v2}, Landroid/support/v7/widget/RecyclerView;->aC(Ljz;)V

    .line 269
    .line 270
    .line 271
    invoke-virtual {v3, v10}, Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;->setVerticalScrollBarEnabled(Z)V

    .line 272
    .line 273
    .line 274
    new-instance v2, Liwx;

    .line 275
    .line 276
    invoke-direct {v2, v0, v3, v6}, Liwx;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 277
    .line 278
    .line 279
    invoke-static {v4, v5, v2}, Ljrp;->cy(Lreh;Ljava/lang/Class;Ljava/lang/Runnable;)Ljrp;

    .line 280
    .line 281
    .line 282
    move-result-object v11

    .line 283
    goto/16 :goto_5

    .line 284
    .line 285
    :pswitch_2
    iget-object v3, v0, Ljuf;->p:Lhbm;

    .line 286
    .line 287
    iget-object v3, v3, Lhbm;->c:Lwyx;

    .line 288
    .line 289
    invoke-virtual {v3, v2}, Lwyx;->get(I)Ljava/lang/Object;

    .line 290
    .line 291
    .line 292
    move-result-object v2

    .line 293
    check-cast v2, Lhbk;

    .line 294
    .line 295
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 296
    .line 297
    .line 298
    new-instance v3, Ljrk;

    .line 299
    .line 300
    invoke-direct {v3, v2}, Ljrk;-><init>(Lhbk;)V

    .line 301
    .line 302
    .line 303
    invoke-virtual {v4, v3}, Lreh;->F(Ljava/lang/Object;)V

    .line 304
    .line 305
    .line 306
    iget-object v2, v2, Lhbk;->g:Lwyx;

    .line 307
    .line 308
    const-class v3, Lhbe;

    .line 309
    .line 310
    invoke-virtual {v4, v3, v2}, Lreh;->H(Ljava/lang/Class;Ljava/util/Collection;)V

    .line 311
    .line 312
    .line 313
    invoke-static {v4, v3}, Ljrp;->cx(Lreh;Ljava/lang/Class;)Ljrp;

    .line 314
    .line 315
    .line 316
    move-result-object v11

    .line 317
    goto/16 :goto_5

    .line 318
    .line 319
    :pswitch_3
    iget-object v2, v0, Ljuf;->p:Lhbm;

    .line 320
    .line 321
    invoke-virtual {v2}, Lhbm;->a()Lhbm;

    .line 322
    .line 323
    .line 324
    move-result-object v2

    .line 325
    iput-object v2, v0, Ljuf;->p:Lhbm;

    .line 326
    .line 327
    iget-object v5, v0, Ljuf;->g:Lhba;

    .line 328
    .line 329
    invoke-virtual {v2, v5}, Lhbm;->r(Lhba;)Lhbm;

    .line 330
    .line 331
    .line 332
    move-result-object v2

    .line 333
    iput-object v2, v0, Ljuf;->p:Lhbm;

    .line 334
    .line 335
    iget-object v2, v2, Lhbm;->i:Lwrk;

    .line 336
    .line 337
    invoke-virtual {v2}, Lwrk;->f()Z

    .line 338
    .line 339
    .line 340
    move-result v2

    .line 341
    if-eqz v2, :cond_4

    .line 342
    .line 343
    iget-object v2, v0, Ljuf;->p:Lhbm;

    .line 344
    .line 345
    iget-object v2, v2, Lhbm;->i:Lwrk;

    .line 346
    .line 347
    invoke-virtual {v2}, Lwrk;->b()Ljava/lang/Object;

    .line 348
    .line 349
    .line 350
    move-result-object v2

    .line 351
    new-instance v5, Ljtz;

    .line 352
    .line 353
    invoke-direct {v5, v8}, Ljtz;-><init>(I)V

    .line 354
    .line 355
    .line 356
    invoke-static {v2, v5}, Lwcs;->ad(Ljava/util/List;Lwqz;)Ljava/util/List;

    .line 357
    .line 358
    .line 359
    move-result-object v2

    .line 360
    const-class v5, Ljro;

    .line 361
    .line 362
    invoke-virtual {v4, v5, v2}, Lreh;->H(Ljava/lang/Class;Ljava/util/Collection;)V

    .line 363
    .line 364
    .line 365
    :cond_4
    iget-object v2, v0, Ljuf;->p:Lhbm;

    .line 366
    .line 367
    iget-object v2, v2, Lhbm;->i:Lwrk;

    .line 368
    .line 369
    invoke-virtual {v2}, Lwrk;->f()Z

    .line 370
    .line 371
    .line 372
    move-result v2

    .line 373
    iget-object v5, v0, Ljuf;->p:Lhbm;

    .line 374
    .line 375
    if-eqz v2, :cond_5

    .line 376
    .line 377
    iget-object v2, v5, Lhbm;->i:Lwrk;

    .line 378
    .line 379
    invoke-virtual {v2}, Lwrk;->b()Ljava/lang/Object;

    .line 380
    .line 381
    .line 382
    move-result-object v2

    .line 383
    invoke-static {v2}, Lxaf;->n(Ljava/util/Collection;)Lxaf;

    .line 384
    .line 385
    .line 386
    move-result-object v2

    .line 387
    iget-object v5, v0, Ljuf;->p:Lhbm;

    .line 388
    .line 389
    iget-object v5, v5, Lhbm;->c:Lwyx;

    .line 390
    .line 391
    invoke-static {v5}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 392
    .line 393
    .line 394
    move-result-object v5

    .line 395
    new-instance v6, Ljhj;

    .line 396
    .line 397
    const/4 v8, 0x3

    .line 398
    invoke-direct {v6, v2, v8}, Ljhj;-><init>(Ljava/lang/Object;I)V

    .line 399
    .line 400
    .line 401
    invoke-interface {v5, v6}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 402
    .line 403
    .line 404
    move-result-object v2

    .line 405
    new-instance v5, Ljqh;

    .line 406
    .line 407
    invoke-direct {v5, v7}, Ljqh;-><init>(I)V

    .line 408
    .line 409
    .line 410
    invoke-interface {v2, v5}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 411
    .line 412
    .line 413
    move-result-object v2

    .line 414
    sget-object v5, Lwwd;->a:Lj$/util/stream/Collector;

    .line 415
    .line 416
    invoke-interface {v2, v5}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 417
    .line 418
    .line 419
    move-result-object v2

    .line 420
    check-cast v2, Ljava/util/Collection;

    .line 421
    .line 422
    const-class v5, Ljro;

    .line 423
    .line 424
    invoke-virtual {v4, v5, v2}, Lreh;->H(Ljava/lang/Class;Ljava/util/Collection;)V

    .line 425
    .line 426
    .line 427
    goto :goto_3

    .line 428
    :cond_5
    iget-object v2, v5, Lhbm;->c:Lwyx;

    .line 429
    .line 430
    new-instance v5, Ljtz;

    .line 431
    .line 432
    invoke-direct {v5, v10}, Ljtz;-><init>(I)V

    .line 433
    .line 434
    .line 435
    invoke-static {v2, v5}, Lwcs;->ad(Ljava/util/List;Lwqz;)Ljava/util/List;

    .line 436
    .line 437
    .line 438
    move-result-object v2

    .line 439
    const-class v5, Ljro;

    .line 440
    .line 441
    invoke-virtual {v4, v5, v2}, Lreh;->H(Ljava/lang/Class;Ljava/util/Collection;)V

    .line 442
    .line 443
    .line 444
    :goto_3
    const-class v2, Ljro;

    .line 445
    .line 446
    invoke-static {v4, v2}, Ljrp;->cx(Lreh;Ljava/lang/Class;)Ljrp;

    .line 447
    .line 448
    .line 449
    move-result-object v11

    .line 450
    iget v2, v0, Ljuf;->s:I

    .line 451
    .line 452
    const/4 v5, -0x1

    .line 453
    if-eq v2, v5, :cond_7

    .line 454
    .line 455
    invoke-virtual {v4}, Lreh;->gJ()I

    .line 456
    .line 457
    .line 458
    move-result v2

    .line 459
    if-eqz v2, :cond_7

    .line 460
    .line 461
    iget v2, v0, Ljuf;->s:I

    .line 462
    .line 463
    invoke-virtual {v4}, Lreh;->gJ()I

    .line 464
    .line 465
    .line 466
    move-result v6

    .line 467
    if-lt v2, v6, :cond_6

    .line 468
    .line 469
    invoke-virtual {v4}, Lreh;->gJ()I

    .line 470
    .line 471
    .line 472
    move-result v2

    .line 473
    add-int/lit8 v10, v2, -0x1

    .line 474
    .line 475
    goto :goto_4

    .line 476
    :cond_6
    iget v10, v0, Ljuf;->s:I

    .line 477
    .line 478
    :cond_7
    :goto_4
    new-instance v2, Lagi;

    .line 479
    .line 480
    const/16 v6, 0xe

    .line 481
    .line 482
    invoke-direct {v2, v3, v10, v6}, Lagi;-><init>(Ljava/lang/Object;II)V

    .line 483
    .line 484
    .line 485
    invoke-virtual {v3, v2}, Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;->post(Ljava/lang/Runnable;)Z

    .line 486
    .line 487
    .line 488
    iput v5, v0, Ljuf;->s:I

    .line 489
    .line 490
    goto :goto_5

    .line 491
    :pswitch_4
    invoke-virtual {v0, v2}, Ljuf;->h(I)Ljrz;

    .line 492
    .line 493
    .line 494
    move-result-object v2

    .line 495
    if-eqz v2, :cond_a

    .line 496
    .line 497
    invoke-virtual {v2}, Ljrz;->a()Ljry;

    .line 498
    .line 499
    .line 500
    move-result-object v3

    .line 501
    invoke-virtual {v3}, Ljry;->ordinal()I

    .line 502
    .line 503
    .line 504
    move-result v3

    .line 505
    if-eqz v3, :cond_9

    .line 506
    .line 507
    const/4 v5, 0x2

    .line 508
    if-eq v3, v5, :cond_8

    .line 509
    .line 510
    if-ne v3, v7, :cond_a

    .line 511
    .line 512
    invoke-virtual {v2}, Ljrz;->b()Lhbk;

    .line 513
    .line 514
    .line 515
    move-result-object v2

    .line 516
    invoke-static {v2}, Lkvl;->W(Lhbk;)Ljsw;

    .line 517
    .line 518
    .line 519
    move-result-object v3

    .line 520
    invoke-virtual {v4, v3}, Lreh;->F(Ljava/lang/Object;)V

    .line 521
    .line 522
    .line 523
    iget-object v2, v2, Lhbk;->g:Lwyx;

    .line 524
    .line 525
    const-class v3, Lhbe;

    .line 526
    .line 527
    invoke-virtual {v4, v3, v2}, Lreh;->H(Ljava/lang/Class;Ljava/util/Collection;)V

    .line 528
    .line 529
    .line 530
    invoke-static {v4, v3}, Ljrp;->cx(Lreh;Ljava/lang/Class;)Ljrp;

    .line 531
    .line 532
    .line 533
    move-result-object v11

    .line 534
    goto :goto_5

    .line 535
    :cond_8
    invoke-virtual {v0}, Ljuf;->j()Ljava/util/List;

    .line 536
    .line 537
    .line 538
    move-result-object v2

    .line 539
    invoke-virtual {v4, v2}, Lreh;->S(Ljava/lang/Iterable;)V

    .line 540
    .line 541
    .line 542
    goto :goto_5

    .line 543
    :cond_9
    invoke-virtual {v2}, Ljrz;->c()Lhbk;

    .line 544
    .line 545
    .line 546
    move-result-object v2

    .line 547
    iget-object v3, v2, Lhbk;->g:Lwyx;

    .line 548
    .line 549
    const-class v5, Lhbe;

    .line 550
    .line 551
    invoke-virtual {v4, v5, v3}, Lreh;->H(Ljava/lang/Class;Ljava/util/Collection;)V

    .line 552
    .line 553
    .line 554
    invoke-static {v2}, Lkvl;->X(Lhbk;)Ljsw;

    .line 555
    .line 556
    .line 557
    move-result-object v2

    .line 558
    invoke-virtual {v4, v2}, Lreh;->F(Ljava/lang/Object;)V

    .line 559
    .line 560
    .line 561
    invoke-static {v4, v5}, Ljrp;->cx(Lreh;Ljava/lang/Class;)Ljrp;

    .line 562
    .line 563
    .line 564
    move-result-object v11

    .line 565
    goto :goto_5

    .line 566
    :pswitch_5
    new-array v2, v8, [Lgol;

    .line 567
    .line 568
    iget-object v3, v0, Ljuf;->o:Lgol;

    .line 569
    .line 570
    aput-object v3, v2, v10

    .line 571
    .line 572
    const-class v3, Lgol;

    .line 573
    .line 574
    invoke-virtual {v4, v3, v2}, Lreh;->U(Ljava/lang/Class;[Ljava/lang/Object;)V

    .line 575
    .line 576
    .line 577
    :cond_a
    :goto_5
    if-eqz v11, :cond_b

    .line 578
    .line 579
    invoke-virtual {v4, v11}, Ljx;->gZ(La;)V

    .line 580
    .line 581
    .line 582
    iget-object v2, v0, Ljuf;->M:Ljava/util/Map;

    .line 583
    .line 584
    invoke-interface {v2, v1, v11}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 585
    .line 586
    .line 587
    :cond_b
    iget-object v0, v0, Ljuf;->E:Lnyp;

    .line 588
    .line 589
    new-instance v2, Ljtc;

    .line 590
    .line 591
    invoke-direct {v2, v4}, Lnes;-><init>(Lreh;)V

    .line 592
    .line 593
    .line 594
    invoke-virtual {v0, v1, v2}, Lnyp;->e(Ljava/lang/Object;Lnes;)V

    .line 595
    .line 596
    .line 597
    :cond_c
    return-void

    .line 598
    nop

    .line 599
    :pswitch_data_0
    .packed-switch 0x1
        :pswitch_5
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method

.method public final c()I
    .locals 0

    .line 1
    const p0, 0x7f0e07a2

    .line 2
    .line 3
    .line 4
    return p0
.end method

.method public final d()I
    .locals 2

    .line 1
    iget-object v0, p0, Ljuf;->n:Ljue;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljue;->ordinal()I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-eqz v0, :cond_4

    .line 8
    .line 9
    const/4 v1, 0x3

    .line 10
    if-eq v0, v1, :cond_3

    .line 11
    .line 12
    const/4 v1, 0x4

    .line 13
    if-eq v0, v1, :cond_1

    .line 14
    .line 15
    const/4 v1, 0x5

    .line 16
    if-eq v0, v1, :cond_0

    .line 17
    .line 18
    const/4 p0, 0x1

    .line 19
    goto :goto_0

    .line 20
    :cond_0
    iget-object p0, p0, Ljuf;->p:Lhbm;

    .line 21
    .line 22
    iget-object p0, p0, Lhbm;->c:Lwyx;

    .line 23
    .line 24
    invoke-virtual {p0}, Lwyx;->size()I

    .line 25
    .line 26
    .line 27
    move-result p0

    .line 28
    goto :goto_0

    .line 29
    :cond_1
    iget-boolean v0, p0, Ljuf;->x:Z

    .line 30
    .line 31
    if-eqz v0, :cond_2

    .line 32
    .line 33
    iget p0, p0, Ljuf;->N:I

    .line 34
    .line 35
    goto :goto_0

    .line 36
    :cond_2
    invoke-virtual {p0}, Ljuf;->e()I

    .line 37
    .line 38
    .line 39
    move-result p0

    .line 40
    goto :goto_0

    .line 41
    :cond_3
    invoke-virtual {p0}, Ljuf;->e()I

    .line 42
    .line 43
    .line 44
    move-result p0

    .line 45
    goto :goto_0

    .line 46
    :cond_4
    const/4 p0, 0x0

    .line 47
    :goto_0
    return p0
.end method

.method public final e()I
    .locals 1

    .line 1
    iget-object p0, p0, Ljuf;->y:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 2
    .line 3
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;->a()Lreh;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    const/4 v0, 0x0

    .line 8
    if-eqz p0, :cond_0

    .line 9
    .line 10
    invoke-virtual {p0}, Lreh;->gJ()I

    .line 11
    .line 12
    .line 13
    move-result p0

    .line 14
    add-int/lit8 p0, p0, -0x1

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

.method public final f()I
    .locals 5

    .line 1
    iget-object p0, p0, Ljuf;->y:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 2
    .line 3
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;->a()Lreh;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    const/4 v0, -0x1

    .line 8
    if-eqz p0, :cond_0

    .line 9
    .line 10
    invoke-virtual {p0}, Lreh;->gJ()I

    .line 11
    .line 12
    .line 13
    move-result p0

    .line 14
    add-int/2addr v0, p0

    .line 15
    goto :goto_0

    .line 16
    :cond_0
    sget-object p0, Ljuf;->a:Lxhg;

    .line 17
    .line 18
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    check-cast p0, Lxhd;

    .line 23
    .line 24
    const/16 v1, 0x488

    .line 25
    .line 26
    const-string v2, "TabletPagerController.java"

    .line 27
    .line 28
    const-string v3, "com/google/android/apps/inputmethod/libs/search/sticker/TabletPagerController"

    .line 29
    .line 30
    const-string v4, "getSettingsPosition"

    .line 31
    .line 32
    invoke-interface {p0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 33
    .line 34
    .line 35
    move-result-object p0

    .line 36
    check-cast p0, Lxhd;

    .line 37
    .line 38
    const-string v1, "Get setting position, but binding adapter is null"

    .line 39
    .line 40
    invoke-interface {p0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 41
    .line 42
    .line 43
    :goto_0
    return v0
.end method

.method public final g()I
    .locals 3

    .line 1
    iget-object v0, p0, Ljuf;->y:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 2
    .line 3
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;->a()Lreh;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    if-eqz v0, :cond_1

    .line 8
    .line 9
    invoke-virtual {v0}, Lreh;->X()Z

    .line 10
    .line 11
    .line 12
    move-result v1

    .line 13
    if-nez v1, :cond_1

    .line 14
    .line 15
    iget v1, p0, Ljuf;->r:I

    .line 16
    .line 17
    const/4 v2, 0x2

    .line 18
    if-lt v1, v2, :cond_1

    .line 19
    .line 20
    invoke-virtual {p0}, Ljuf;->f()I

    .line 21
    .line 22
    .line 23
    move-result v2

    .line 24
    if-ge v1, v2, :cond_1

    .line 25
    .line 26
    iget v1, p0, Ljuf;->r:I

    .line 27
    .line 28
    const/4 v2, -0x1

    .line 29
    iput v2, p0, Ljuf;->r:I

    .line 30
    .line 31
    invoke-virtual {v0, v1}, Lreh;->O(I)V

    .line 32
    .line 33
    .line 34
    invoke-virtual {p0}, Ljuf;->f()I

    .line 35
    .line 36
    .line 37
    move-result v0

    .line 38
    if-ne v1, v0, :cond_0

    .line 39
    .line 40
    add-int/lit8 v1, v1, -0x1

    .line 41
    .line 42
    :cond_0
    iput v1, p0, Ljuf;->r:I

    .line 43
    .line 44
    return v1

    .line 45
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 46
    .line 47
    const-string v0, "current pack is not removable"

    .line 48
    .line 49
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 50
    .line 51
    .line 52
    throw p0
.end method

.method public final h(I)Ljrz;
    .locals 1

    .line 1
    iget-object p0, p0, Ljuf;->y:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 2
    .line 3
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;->a()Lreh;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    if-eqz p0, :cond_0

    .line 8
    .line 9
    const-class v0, Ljrz;

    .line 10
    .line 11
    invoke-virtual {p0, v0, p1}, Lreh;->D(Ljava/lang/Class;I)Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    check-cast p0, Ljrz;

    .line 16
    .line 17
    goto :goto_0

    .line 18
    :cond_0
    const/4 p0, 0x0

    .line 19
    :goto_0
    return-object p0
.end method

.method public final hl(Landroid/view/View;II)V
    .locals 3

    .line 1
    sget-object v0, Lnev;->a:Lnev;

    .line 2
    .line 3
    invoke-virtual {p0, v0}, Ljuf;->o(Lnev;)V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Ljuf;->n:Ljue;

    .line 7
    .line 8
    sget-object v1, Ljue;->e:Ljue;

    .line 9
    .line 10
    if-ne v0, v1, :cond_0

    .line 11
    .line 12
    if-lez p2, :cond_0

    .line 13
    .line 14
    invoke-virtual {p0}, Ljuf;->m()V

    .line 15
    .line 16
    .line 17
    sget-object v0, Ljue;->d:Ljue;

    .line 18
    .line 19
    invoke-virtual {p0, v0}, Ljuf;->p(Ljue;)V

    .line 20
    .line 21
    .line 22
    :cond_0
    iget-object v0, p0, Ljuf;->n:Ljue;

    .line 23
    .line 24
    sget-object v2, Ljue;->d:Ljue;

    .line 25
    .line 26
    if-ne v0, v2, :cond_1

    .line 27
    .line 28
    if-nez p2, :cond_1

    .line 29
    .line 30
    invoke-virtual {p0, v1}, Ljuf;->p(Ljue;)V

    .line 31
    .line 32
    .line 33
    :cond_1
    iget-object v0, p0, Ljuf;->n:Ljue;

    .line 34
    .line 35
    if-eq v0, v1, :cond_2

    .line 36
    .line 37
    invoke-static {p1}, Ljuf;->i(Landroid/view/View;)Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 38
    .line 39
    .line 40
    move-result-object p1

    .line 41
    const/4 v0, 0x0

    .line 42
    invoke-virtual {p1, v0}, Landroid/support/v7/widget/RecyclerView;->ad(I)V

    .line 43
    .line 44
    .line 45
    :cond_2
    iget-object p1, p0, Ljuf;->n:Ljue;

    .line 46
    .line 47
    const/4 v0, 0x3

    .line 48
    if-eq p1, v2, :cond_3

    .line 49
    .line 50
    if-eq p1, v1, :cond_3

    .line 51
    .line 52
    sget-object v1, Ljue;->f:Ljue;

    .line 53
    .line 54
    if-ne p1, v1, :cond_4

    .line 55
    .line 56
    if-eq p3, v0, :cond_4

    .line 57
    .line 58
    invoke-virtual {p0, p2, p3}, Ljuf;->v(II)V

    .line 59
    .line 60
    .line 61
    goto :goto_0

    .line 62
    :cond_3
    if-eq p3, v0, :cond_4

    .line 63
    .line 64
    const/4 p1, 0x2

    .line 65
    if-eq p3, p1, :cond_4

    .line 66
    .line 67
    invoke-virtual {p0, p2}, Ljuf;->h(I)Ljrz;

    .line 68
    .line 69
    .line 70
    move-result-object p1

    .line 71
    if-eqz p1, :cond_4

    .line 72
    .line 73
    invoke-virtual {p0, p1, p2, p3}, Ljuf;->u(Ljrz;II)V

    .line 74
    .line 75
    .line 76
    :cond_4
    :goto_0
    return-void
.end method

.method public final j()Ljava/util/List;
    .locals 3

    .line 1
    iget-object p0, p0, Ljuf;->I:Lgtt;

    .line 2
    .line 3
    const/4 v0, 0x1

    .line 4
    invoke-virtual {p0, v0}, Lgtt;->e(Z)Ljava/util/List;

    .line 5
    .line 6
    .line 7
    move-result-object p0

    .line 8
    invoke-interface {p0}, Ljava/util/List;->isEmpty()Z

    .line 9
    .line 10
    .line 11
    move-result v1

    .line 12
    if-eqz v1, :cond_0

    .line 13
    .line 14
    new-array p0, v0, [Lgol;

    .line 15
    .line 16
    invoke-static {}, Lgol;->a()Lgok;

    .line 17
    .line 18
    .line 19
    move-result-object v1

    .line 20
    const/4 v2, 0x0

    .line 21
    invoke-virtual {v1, v2}, Lgok;->c(Z)V

    .line 22
    .line 23
    .line 24
    invoke-virtual {v1, v0}, Lgok;->f(I)V

    .line 25
    .line 26
    .line 27
    const v0, 0x7f0805f8

    .line 28
    .line 29
    .line 30
    invoke-virtual {v1, v0}, Lgok;->h(I)V

    .line 31
    .line 32
    .line 33
    const v0, 0x7f140da9

    .line 34
    .line 35
    .line 36
    invoke-virtual {v1, v0}, Lgok;->g(I)V

    .line 37
    .line 38
    .line 39
    invoke-virtual {v1}, Lgok;->a()Lgol;

    .line 40
    .line 41
    .line 42
    move-result-object v0

    .line 43
    aput-object v0, p0, v2

    .line 44
    .line 45
    invoke-static {p0}, Lwcs;->aa([Ljava/lang/Object;)Ljava/util/ArrayList;

    .line 46
    .line 47
    .line 48
    move-result-object p0

    .line 49
    :cond_0
    return-object p0
.end method

.method public final k(Lhbk;Z)V
    .locals 8

    .line 1
    iget-object v0, p0, Ljuf;->l:Ljrt;

    .line 2
    .line 3
    iget-object v1, p1, Lhbk;->b:Ljava/lang/String;

    .line 4
    .line 5
    invoke-virtual {v0, v1}, Ljrt;->c(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    iget-object v0, p0, Ljuf;->p:Lhbm;

    .line 9
    .line 10
    new-instance v2, Lhbl;

    .line 11
    .line 12
    invoke-direct {v2, v0}, Lhbl;-><init>(Lhbm;)V

    .line 13
    .line 14
    .line 15
    const/4 v0, 0x0

    .line 16
    invoke-virtual {v2, v0}, Lhbl;->g(Z)V

    .line 17
    .line 18
    .line 19
    invoke-virtual {v2}, Lhbl;->a()Lhbm;

    .line 20
    .line 21
    .line 22
    move-result-object v2

    .line 23
    iput-object v2, p0, Ljuf;->p:Lhbm;

    .line 24
    .line 25
    iget-object v2, p0, Ljuf;->G:Ldis;

    .line 26
    .line 27
    invoke-virtual {v2, p1, p2}, Ldis;->m(Lhbk;Z)V

    .line 28
    .line 29
    .line 30
    const/4 v3, 0x2

    .line 31
    if-eqz p2, :cond_1

    .line 32
    .line 33
    iget-object v4, p0, Ljuf;->c:Lcom/google/android/apps/inputmethod/libs/search/widget/CategoryViewPager;

    .line 34
    .line 35
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 36
    .line 37
    .line 38
    move-result-object v5

    .line 39
    invoke-virtual {v4, v5}, Lcom/google/android/apps/inputmethod/libs/search/widget/CategoryViewPager;->u(Ljava/lang/Integer;)Landroid/view/View;

    .line 40
    .line 41
    .line 42
    move-result-object v4

    .line 43
    if-eqz v4, :cond_0

    .line 44
    .line 45
    invoke-static {v4}, Ljuf;->i(Landroid/view/View;)Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 46
    .line 47
    .line 48
    move-result-object v4

    .line 49
    invoke-virtual {v4}, Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;->a()Lreh;

    .line 50
    .line 51
    .line 52
    move-result-object v4

    .line 53
    if-eqz v4, :cond_0

    .line 54
    .line 55
    invoke-virtual {v4, v0}, Lreh;->O(I)V

    .line 56
    .line 57
    .line 58
    invoke-static {p1}, Lkvl;->X(Lhbk;)Ljsw;

    .line 59
    .line 60
    .line 61
    move-result-object p1

    .line 62
    invoke-virtual {v4, p1}, Lreh;->F(Ljava/lang/Object;)V

    .line 63
    .line 64
    .line 65
    :cond_0
    iget-object p1, p0, Ljuf;->p:Lhbm;

    .line 66
    .line 67
    invoke-virtual {p1, v2}, Lhbm;->t(Ldis;)Lhbm;

    .line 68
    .line 69
    .line 70
    move-result-object p1

    .line 71
    iput-object p1, p0, Ljuf;->p:Lhbm;

    .line 72
    .line 73
    iget p1, p0, Ljuf;->r:I

    .line 74
    .line 75
    invoke-virtual {p0, p1}, Ljuf;->t(I)V

    .line 76
    .line 77
    .line 78
    goto :goto_0

    .line 79
    :cond_1
    iget p1, p0, Ljuf;->r:I

    .line 80
    .line 81
    invoke-virtual {p0}, Ljuf;->g()I

    .line 82
    .line 83
    .line 84
    iget-object v2, p0, Ljuf;->e:Ljwy;

    .line 85
    .line 86
    invoke-virtual {v2}, Lcqb;->k()V

    .line 87
    .line 88
    .line 89
    iget-object v2, p0, Ljuf;->c:Lcom/google/android/apps/inputmethod/libs/search/widget/CategoryViewPager;

    .line 90
    .line 91
    invoke-virtual {v2, p1, v0, v3}, Lcom/google/android/apps/inputmethod/libs/search/widget/CategoryViewPager;->z(IZI)V

    .line 92
    .line 93
    .line 94
    invoke-virtual {p0, p1}, Ljuf;->h(I)Ljrz;

    .line 95
    .line 96
    .line 97
    move-result-object v2

    .line 98
    if-eqz v2, :cond_2

    .line 99
    .line 100
    invoke-virtual {p0, v2, p1, v3}, Ljuf;->u(Ljrz;II)V

    .line 101
    .line 102
    .line 103
    :cond_2
    :goto_0
    iget-object p0, p0, Ljuf;->j:Lqhw;

    .line 104
    .line 105
    sget-object p1, Lgyn;->i:Lgyn;

    .line 106
    .line 107
    sget-object v2, Lxqp;->a:Lxqp;

    .line 108
    .line 109
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 110
    .line 111
    .line 112
    move-result-object v2

    .line 113
    invoke-virtual {v2}, Laawz;->O()V

    .line 114
    .line 115
    .line 116
    iget-object v4, v2, Laawz;->b:Laaxe;

    .line 117
    .line 118
    check-cast v4, Lxqp;

    .line 119
    .line 120
    const/4 v5, 0x3

    .line 121
    iput v5, v4, Lxqp;->c:I

    .line 122
    .line 123
    iget v6, v4, Lxqp;->b:I

    .line 124
    .line 125
    const/4 v7, 0x1

    .line 126
    or-int/2addr v6, v7

    .line 127
    iput v6, v4, Lxqp;->b:I

    .line 128
    .line 129
    sget-object v4, Lxqo;->g:Lxqo;

    .line 130
    .line 131
    invoke-virtual {v2}, Laawz;->O()V

    .line 132
    .line 133
    .line 134
    iget-object v6, v2, Laawz;->b:Laaxe;

    .line 135
    .line 136
    check-cast v6, Lxqp;

    .line 137
    .line 138
    iget v4, v4, Lxqo;->w:I

    .line 139
    .line 140
    iput v4, v6, Lxqp;->d:I

    .line 141
    .line 142
    iget v4, v6, Lxqp;->b:I

    .line 143
    .line 144
    or-int/2addr v4, v3

    .line 145
    iput v4, v6, Lxqp;->b:I

    .line 146
    .line 147
    sget-object v4, Lxqt;->a:Lxqt;

    .line 148
    .line 149
    invoke-virtual {v4}, Laaxe;->n()Laawz;

    .line 150
    .line 151
    .line 152
    move-result-object v4

    .line 153
    if-ne v7, p2, :cond_3

    .line 154
    .line 155
    move v5, v3

    .line 156
    :cond_3
    invoke-virtual {v4}, Laawz;->O()V

    .line 157
    .line 158
    .line 159
    iget-object p2, v4, Laawz;->b:Laaxe;

    .line 160
    .line 161
    check-cast p2, Lxqt;

    .line 162
    .line 163
    add-int/lit8 v5, v5, -0x1

    .line 164
    .line 165
    iput v5, p2, Lxqt;->d:I

    .line 166
    .line 167
    iget v5, p2, Lxqt;->b:I

    .line 168
    .line 169
    or-int/2addr v5, v3

    .line 170
    iput v5, p2, Lxqt;->b:I

    .line 171
    .line 172
    invoke-virtual {v4}, Laawz;->O()V

    .line 173
    .line 174
    .line 175
    iget-object p2, v4, Laawz;->b:Laaxe;

    .line 176
    .line 177
    check-cast p2, Lxqt;

    .line 178
    .line 179
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 180
    .line 181
    .line 182
    iget v3, p2, Lxqt;->b:I

    .line 183
    .line 184
    or-int/2addr v3, v7

    .line 185
    iput v3, p2, Lxqt;->b:I

    .line 186
    .line 187
    iput-object v1, p2, Lxqt;->c:Ljava/lang/String;

    .line 188
    .line 189
    invoke-virtual {v4}, Laawz;->J()Laaxe;

    .line 190
    .line 191
    .line 192
    move-result-object p2

    .line 193
    check-cast p2, Lxqt;

    .line 194
    .line 195
    invoke-virtual {v2}, Laawz;->O()V

    .line 196
    .line 197
    .line 198
    iget-object v1, v2, Laawz;->b:Laaxe;

    .line 199
    .line 200
    check-cast v1, Lxqp;

    .line 201
    .line 202
    invoke-static {p2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 203
    .line 204
    .line 205
    iput-object p2, v1, Lxqp;->k:Lxqt;

    .line 206
    .line 207
    iget p2, v1, Lxqp;->b:I

    .line 208
    .line 209
    or-int/lit16 p2, p2, 0x200

    .line 210
    .line 211
    iput p2, v1, Lxqp;->b:I

    .line 212
    .line 213
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 214
    .line 215
    .line 216
    move-result-object p2

    .line 217
    new-array v1, v7, [Ljava/lang/Object;

    .line 218
    .line 219
    aput-object p2, v1, v0

    .line 220
    .line 221
    invoke-interface {p0, p1, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 222
    .line 223
    .line 224
    return-void
.end method

.method public final l()V
    .locals 6

    .line 1
    const/4 v0, 0x1

    .line 2
    iput-boolean v0, p0, Ljuf;->D:Z

    .line 3
    .line 4
    const-class v1, Lcom/google/android/apps/inputmethod/libs/expression/extension/IStickerExtension;

    .line 5
    .line 6
    sget-object v3, Lojw;->c:Lojw;

    .line 7
    .line 8
    const-string v4, "query"

    .line 9
    .line 10
    iget-object v5, p0, Ljuf;->t:Ljava/lang/String;

    .line 11
    .line 12
    const-string v0, "extension_interface"

    .line 13
    .line 14
    const-string v2, "activation_source"

    .line 15
    .line 16
    invoke-static/range {v0 .. v5}, Lwze;->m(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lwze;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    new-instance v1, Lqey;

    .line 21
    .line 22
    const/4 v2, 0x0

    .line 23
    const v3, 0x7fffffff

    .line 24
    .line 25
    .line 26
    const/16 v4, -0x274b

    .line 27
    .line 28
    invoke-direct {v1, v4, v2, v0, v3}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 29
    .line 30
    .line 31
    invoke-static {v1}, Lojj;->d(Lqey;)Lojj;

    .line 32
    .line 33
    .line 34
    move-result-object v0

    .line 35
    iget-object p0, p0, Ljuf;->k:Lpnq;

    .line 36
    .line 37
    invoke-interface {p0, v0}, Lpnq;->O(Lojj;)V

    .line 38
    .line 39
    .line 40
    return-void
.end method

.method public final m()V
    .locals 1

    .line 1
    iget-boolean v0, p0, Ljuf;->x:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    const/4 v0, 0x0

    .line 6
    iput-boolean v0, p0, Ljuf;->x:Z

    .line 7
    .line 8
    const/4 v0, -0x1

    .line 9
    iput v0, p0, Ljuf;->N:I

    .line 10
    .line 11
    :cond_0
    return-void
.end method

.method public final n()V
    .locals 2

    .line 1
    iget-object v0, p0, Ljuf;->v:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    if-eqz v1, :cond_1

    .line 8
    .line 9
    const-string v1, ""

    .line 10
    .line 11
    iput-object v1, p0, Ljuf;->t:Ljava/lang/String;

    .line 12
    .line 13
    iget-object v1, p0, Ljuf;->m:Ljxf;

    .line 14
    .line 15
    invoke-virtual {v1}, Ljxf;->d()V

    .line 16
    .line 17
    .line 18
    iget-object p0, p0, Ljuf;->B:Ljava/lang/Runnable;

    .line 19
    .line 20
    if-eqz p0, :cond_0

    .line 21
    .line 22
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 23
    .line 24
    .line 25
    :cond_0
    const/4 p0, 0x0

    .line 26
    invoke-virtual {v0, p0}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 27
    .line 28
    .line 29
    :cond_1
    return-void
.end method

.method public final o(Lnev;)V
    .locals 3

    .line 1
    iget-object v0, p0, Ljuf;->C:Lnev;

    .line 2
    .line 3
    if-eq v0, p1, :cond_2

    .line 4
    .line 5
    iput-object p1, p0, Ljuf;->C:Lnev;

    .line 6
    .line 7
    iget-object v0, p0, Ljuf;->R:Landroid/view/View;

    .line 8
    .line 9
    const/4 v1, 0x0

    .line 10
    if-eqz v0, :cond_1

    .line 11
    .line 12
    sget-object v2, Lnev;->b:Lnev;

    .line 13
    .line 14
    if-ne p1, v2, :cond_0

    .line 15
    .line 16
    move v2, v1

    .line 17
    goto :goto_0

    .line 18
    :cond_0
    const/16 v2, 0x8

    .line 19
    .line 20
    :goto_0
    invoke-virtual {v0, v2}, Landroid/view/View;->setVisibility(I)V

    .line 21
    .line 22
    .line 23
    :cond_1
    iget-object v0, p0, Ljuf;->n:Ljue;

    .line 24
    .line 25
    sget-object v2, Ljue;->g:Ljue;

    .line 26
    .line 27
    if-ne v0, v2, :cond_2

    .line 28
    .line 29
    iget-object p0, p0, Ljuf;->c:Lcom/google/android/apps/inputmethod/libs/search/widget/CategoryViewPager;

    .line 30
    .line 31
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 32
    .line 33
    .line 34
    move-result-object v0

    .line 35
    invoke-virtual {p0, v0}, Lcom/google/android/apps/inputmethod/libs/search/widget/CategoryViewPager;->u(Ljava/lang/Integer;)Landroid/view/View;

    .line 36
    .line 37
    .line 38
    move-result-object p0

    .line 39
    if-eqz p0, :cond_2

    .line 40
    .line 41
    invoke-static {p0}, Ljuf;->i(Landroid/view/View;)Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 42
    .line 43
    .line 44
    move-result-object p0

    .line 45
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;->a()Lreh;

    .line 46
    .line 47
    .line 48
    move-result-object p0

    .line 49
    if-eqz p0, :cond_2

    .line 50
    .line 51
    invoke-virtual {p0, p1}, Lreh;->K(Ljava/lang/Object;)V

    .line 52
    .line 53
    .line 54
    :cond_2
    return-void
.end method

.method public final p(Ljue;)V
    .locals 4

    .line 1
    iget-object v0, p0, Ljuf;->n:Ljue;

    .line 2
    .line 3
    if-eq v0, p1, :cond_3

    .line 4
    .line 5
    iput-object p1, p0, Ljuf;->n:Ljue;

    .line 6
    .line 7
    sget-object v0, Ljue;->g:Ljue;

    .line 8
    .line 9
    const/4 v1, 0x1

    .line 10
    if-eq p1, v0, :cond_1

    .line 11
    .line 12
    sget-object v0, Ljue;->b:Ljue;

    .line 13
    .line 14
    const/4 v2, 0x0

    .line 15
    if-ne p1, v0, :cond_0

    .line 16
    .line 17
    iget-object v0, p0, Ljuf;->t:Ljava/lang/String;

    .line 18
    .line 19
    invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 20
    .line 21
    .line 22
    move-result v0

    .line 23
    if-eqz v0, :cond_1

    .line 24
    .line 25
    :cond_0
    move v1, v2

    .line 26
    :cond_1
    iget-object v0, p0, Ljuf;->m:Ljxf;

    .line 27
    .line 28
    new-instance v2, Ljoe;

    .line 29
    .line 30
    const/16 v3, 0xd

    .line 31
    .line 32
    invoke-direct {v2, p0, v3}, Ljoe;-><init>(Ljava/lang/Object;I)V

    .line 33
    .line 34
    .line 35
    invoke-virtual {v0, v1, v2}, Ljxf;->c(ZLandroid/view/View$OnClickListener;)V

    .line 36
    .line 37
    .line 38
    sget-object v0, Ljue;->e:Ljue;

    .line 39
    .line 40
    if-ne p1, v0, :cond_2

    .line 41
    .line 42
    invoke-virtual {p0}, Ljuf;->e()I

    .line 43
    .line 44
    .line 45
    move-result p1

    .line 46
    iput p1, p0, Ljuf;->N:I

    .line 47
    .line 48
    :cond_2
    iget-object p0, p0, Ljuf;->e:Ljwy;

    .line 49
    .line 50
    invoke-virtual {p0}, Lcqb;->k()V

    .line 51
    .line 52
    .line 53
    :cond_3
    return-void
.end method

.method public final q(Lgol;)V
    .locals 1

    .line 1
    iput-object p1, p0, Ljuf;->o:Lgol;

    .line 2
    .line 3
    sget-object p1, Lhbm;->a:Lhbm;

    .line 4
    .line 5
    iput-object p1, p0, Ljuf;->p:Lhbm;

    .line 6
    .line 7
    sget-object p1, Lxed;->a:Lwyx;

    .line 8
    .line 9
    iput-object p1, p0, Ljuf;->q:Lwyx;

    .line 10
    .line 11
    iget-object p1, p0, Ljuf;->i:Lgzy;

    .line 12
    .line 13
    const/4 v0, 0x0

    .line 14
    iput-object v0, p1, Lgzy;->b:Lorn;

    .line 15
    .line 16
    sget-object p1, Ljue;->c:Ljue;

    .line 17
    .line 18
    invoke-virtual {p0, p1}, Ljuf;->p(Ljue;)V

    .line 19
    .line 20
    .line 21
    return-void
.end method

.method public final r()V
    .locals 2

    .line 1
    sget-object v0, Lgon;->a:Lgol;

    .line 2
    .line 3
    iput-object v0, p0, Ljuf;->o:Lgol;

    .line 4
    .line 5
    sget-object v0, Lhbm;->a:Lhbm;

    .line 6
    .line 7
    iput-object v0, p0, Ljuf;->p:Lhbm;

    .line 8
    .line 9
    sget-object v0, Lxed;->a:Lwyx;

    .line 10
    .line 11
    iput-object v0, p0, Ljuf;->q:Lwyx;

    .line 12
    .line 13
    iget-object v0, p0, Ljuf;->i:Lgzy;

    .line 14
    .line 15
    const/4 v1, 0x0

    .line 16
    iput-object v1, v0, Lgzy;->b:Lorn;

    .line 17
    .line 18
    sget-object v0, Ljue;->b:Ljue;

    .line 19
    .line 20
    invoke-virtual {p0, v0}, Ljuf;->p(Ljue;)V

    .line 21
    .line 22
    .line 23
    return-void
.end method

.method public final s(Lhbm;IZZ)V
    .locals 6

    .line 1
    sget-object v0, Lgon;->a:Lgol;

    .line 2
    .line 3
    iput-object v0, p0, Ljuf;->o:Lgol;

    .line 4
    .line 5
    iput-object p1, p0, Ljuf;->p:Lhbm;

    .line 6
    .line 7
    sget-object p1, Lxed;->a:Lwyx;

    .line 8
    .line 9
    iput-object p1, p0, Ljuf;->q:Lwyx;

    .line 10
    .line 11
    iget-object p1, p0, Ljuf;->i:Lgzy;

    .line 12
    .line 13
    const/4 v0, 0x0

    .line 14
    iput-object v0, p1, Lgzy;->b:Lorn;

    .line 15
    .line 16
    const/4 p1, 0x1

    .line 17
    const/4 v0, -0x1

    .line 18
    if-ne p2, v0, :cond_0

    .line 19
    .line 20
    iget-object p2, p0, Ljuf;->I:Lgtt;

    .line 21
    .line 22
    invoke-virtual {p2}, Lgtt;->j()Z

    .line 23
    .line 24
    .line 25
    move-result p2

    .line 26
    xor-int/2addr p2, p1

    .line 27
    iget-object v1, p0, Ljuf;->H:Lqzm;

    .line 28
    .line 29
    iget-object v2, p0, Ljuf;->p:Lhbm;

    .line 30
    .line 31
    invoke-static {v1, v2, p2}, Ljrx;->d(Lqzm;Lhbm;Z)I

    .line 32
    .line 33
    .line 34
    move-result p2

    .line 35
    add-int/2addr p2, v0

    .line 36
    :cond_0
    if-eqz p4, :cond_1

    .line 37
    .line 38
    invoke-virtual {p0, p2}, Ljuf;->t(I)V

    .line 39
    .line 40
    .line 41
    :cond_1
    invoke-virtual {p0, p2}, Ljuf;->h(I)Ljrz;

    .line 42
    .line 43
    .line 44
    move-result-object v0

    .line 45
    const/4 v1, 0x2

    .line 46
    if-eqz v0, :cond_5

    .line 47
    .line 48
    sget-boolean v2, Lmqs;->a:Z

    .line 49
    .line 50
    if-nez v2, :cond_5

    .line 51
    .line 52
    iget-object v2, p0, Ljuf;->k:Lpnq;

    .line 53
    .line 54
    invoke-interface {v2}, Lpnq;->dB()Lmrd;

    .line 55
    .line 56
    .line 57
    move-result-object v2

    .line 58
    invoke-virtual {v0}, Ljrz;->a()Ljry;

    .line 59
    .line 60
    .line 61
    move-result-object v3

    .line 62
    invoke-virtual {v3}, Ljry;->ordinal()I

    .line 63
    .line 64
    .line 65
    move-result v3

    .line 66
    const/4 v4, 0x0

    .line 67
    if-eqz v3, :cond_4

    .line 68
    .line 69
    if-eq v3, p1, :cond_3

    .line 70
    .line 71
    if-eq v3, v1, :cond_2

    .line 72
    .line 73
    const/4 v5, 0x5

    .line 74
    if-ne v3, v5, :cond_5

    .line 75
    .line 76
    invoke-virtual {v0}, Ljrz;->b()Lhbk;

    .line 77
    .line 78
    .line 79
    move-result-object v0

    .line 80
    invoke-static {v0}, Lkvl;->ad(Lhbk;)Ljava/lang/String;

    .line 81
    .line 82
    .line 83
    move-result-object v0

    .line 84
    new-array p1, p1, [Ljava/lang/Object;

    .line 85
    .line 86
    aput-object v0, p1, v4

    .line 87
    .line 88
    const v0, 0x7f140438

    .line 89
    .line 90
    .line 91
    invoke-interface {v2, v0, p1}, Lmrd;->e(I[Ljava/lang/Object;)V

    .line 92
    .line 93
    .line 94
    goto :goto_0

    .line 95
    :cond_2
    const p1, 0x7f140448

    .line 96
    .line 97
    .line 98
    filled-new-array {p1}, [I

    .line 99
    .line 100
    .line 101
    move-result-object p1

    .line 102
    invoke-interface {v2, p1}, Lmrd;->z([I)V

    .line 103
    .line 104
    .line 105
    goto :goto_0

    .line 106
    :cond_3
    const p1, 0x7f140da8

    .line 107
    .line 108
    .line 109
    filled-new-array {p1}, [I

    .line 110
    .line 111
    .line 112
    move-result-object p1

    .line 113
    invoke-interface {v2, p1}, Lmrd;->z([I)V

    .line 114
    .line 115
    .line 116
    goto :goto_0

    .line 117
    :cond_4
    invoke-virtual {v0}, Ljrz;->c()Lhbk;

    .line 118
    .line 119
    .line 120
    move-result-object v0

    .line 121
    invoke-static {v0}, Lkvl;->ad(Lhbk;)Ljava/lang/String;

    .line 122
    .line 123
    .line 124
    move-result-object v0

    .line 125
    new-array p1, p1, [Ljava/lang/Object;

    .line 126
    .line 127
    aput-object v0, p1, v4

    .line 128
    .line 129
    const v0, 0x7f14043b

    .line 130
    .line 131
    .line 132
    invoke-interface {v2, v0, p1}, Lmrd;->e(I[Ljava/lang/Object;)V

    .line 133
    .line 134
    .line 135
    :cond_5
    :goto_0
    if-nez p2, :cond_6

    .line 136
    .line 137
    sget-object p1, Ljue;->e:Ljue;

    .line 138
    .line 139
    invoke-virtual {p0, p1}, Ljuf;->p(Ljue;)V

    .line 140
    .line 141
    .line 142
    goto :goto_1

    .line 143
    :cond_6
    sget-object p1, Ljue;->d:Ljue;

    .line 144
    .line 145
    invoke-virtual {p0, p1}, Ljuf;->p(Ljue;)V

    .line 146
    .line 147
    .line 148
    :goto_1
    iget-object p1, p0, Ljuf;->c:Lcom/google/android/apps/inputmethod/libs/search/widget/CategoryViewPager;

    .line 149
    .line 150
    invoke-virtual {p1, p2, p3, v1}, Lcom/google/android/apps/inputmethod/libs/search/widget/CategoryViewPager;->z(IZI)V

    .line 151
    .line 152
    .line 153
    iget-object p1, p0, Ljuf;->y:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 154
    .line 155
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;->a()Lreh;

    .line 156
    .line 157
    .line 158
    move-result-object p1

    .line 159
    if-eqz p1, :cond_7

    .line 160
    .line 161
    const-class p3, Ljrz;

    .line 162
    .line 163
    invoke-virtual {p1, p3, p2}, Lreh;->D(Ljava/lang/Class;I)Ljava/lang/Object;

    .line 164
    .line 165
    .line 166
    move-result-object p1

    .line 167
    check-cast p1, Ljrz;

    .line 168
    .line 169
    if-eqz p4, :cond_7

    .line 170
    .line 171
    invoke-virtual {p0, p1, p2, v1}, Ljuf;->u(Ljrz;II)V

    .line 172
    .line 173
    .line 174
    :cond_7
    return-void
.end method

.method public final t(I)V
    .locals 6

    .line 1
    iget-object v0, p0, Ljuf;->y:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 2
    .line 3
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;->a()Lreh;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    iget v2, p0, Ljuf;->r:I

    .line 8
    .line 9
    const/4 v3, -0x1

    .line 10
    if-eq v2, v3, :cond_0

    .line 11
    .line 12
    if-eqz v1, :cond_0

    .line 13
    .line 14
    sget-object v4, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 15
    .line 16
    invoke-virtual {v1, v2, v4}, Lreh;->M(ILjava/lang/Object;)V

    .line 17
    .line 18
    .line 19
    iput v3, p0, Ljuf;->r:I

    .line 20
    .line 21
    :cond_0
    new-instance v2, Lwys;

    .line 22
    .line 23
    const/4 v3, 0x4

    .line 24
    invoke-direct {v2, v3}, Lwym;-><init>(I)V

    .line 25
    .line 26
    .line 27
    sget-object v3, Ljrd;->a:Ljrd;

    .line 28
    .line 29
    invoke-virtual {v2, v3}, Lwys;->h(Ljava/lang/Object;)V

    .line 30
    .line 31
    .line 32
    sget-object v3, Ljrf;->a:Ljrf;

    .line 33
    .line 34
    invoke-virtual {v2, v3}, Lwys;->h(Ljava/lang/Object;)V

    .line 35
    .line 36
    .line 37
    iget-object v3, p0, Ljuf;->p:Lhbm;

    .line 38
    .line 39
    iget-object v3, v3, Lhbm;->f:Lwrk;

    .line 40
    .line 41
    invoke-virtual {v3}, Lwrk;->f()Z

    .line 42
    .line 43
    .line 44
    move-result v3

    .line 45
    if-eqz v3, :cond_1

    .line 46
    .line 47
    iget-object v3, p0, Ljuf;->p:Lhbm;

    .line 48
    .line 49
    iget-object v3, v3, Lhbm;->f:Lwrk;

    .line 50
    .line 51
    invoke-virtual {v3}, Lwrk;->b()Ljava/lang/Object;

    .line 52
    .line 53
    .line 54
    move-result-object v3

    .line 55
    check-cast v3, Lhbk;

    .line 56
    .line 57
    invoke-static {v3}, Lkvl;->Y(Lhbk;)Ljrz;

    .line 58
    .line 59
    .line 60
    move-result-object v3

    .line 61
    invoke-virtual {v2, v3}, Lwys;->h(Ljava/lang/Object;)V

    .line 62
    .line 63
    .line 64
    :cond_1
    iget-object v3, p0, Ljuf;->p:Lhbm;

    .line 65
    .line 66
    iget-object v3, v3, Lhbm;->d:Lwyx;

    .line 67
    .line 68
    new-instance v4, Ljnc;

    .line 69
    .line 70
    const/16 v5, 0x14

    .line 71
    .line 72
    invoke-direct {v4, v5}, Ljnc;-><init>(I)V

    .line 73
    .line 74
    .line 75
    invoke-static {v3, v4}, Lwcs;->aw(Ljava/lang/Iterable;Lwqz;)Ljava/lang/Iterable;

    .line 76
    .line 77
    .line 78
    move-result-object v3

    .line 79
    invoke-virtual {v2, v3}, Lwys;->j(Ljava/lang/Iterable;)V

    .line 80
    .line 81
    .line 82
    sget-object v3, Ljrh;->a:Ljrh;

    .line 83
    .line 84
    invoke-virtual {v2, v3}, Lwys;->h(Ljava/lang/Object;)V

    .line 85
    .line 86
    .line 87
    if-eqz v1, :cond_2

    .line 88
    .line 89
    invoke-virtual {v2}, Lwys;->g()Lwyx;

    .line 90
    .line 91
    .line 92
    move-result-object v2

    .line 93
    const-class v3, Ljrz;

    .line 94
    .line 95
    invoke-virtual {v1, v3, v2}, Lreh;->T(Ljava/lang/Class;Ljava/util/Collection;)V

    .line 96
    .line 97
    .line 98
    sget-object v2, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 99
    .line 100
    invoke-virtual {v1, p1, v2}, Lreh;->M(ILjava/lang/Object;)V

    .line 101
    .line 102
    .line 103
    invoke-virtual {v0, p1}, Landroid/support/v7/widget/RecyclerView;->ak(I)V

    .line 104
    .line 105
    .line 106
    iput p1, p0, Ljuf;->r:I

    .line 107
    .line 108
    :cond_2
    return-void
.end method

.method public final u(Ljrz;II)V
    .locals 10

    .line 1
    sget-object v0, Lxqk;->a:Lxqk;

    .line 2
    .line 3
    sget-object v1, Lxqo;->a:Lxqo;

    .line 4
    .line 5
    invoke-virtual {p1}, Ljrz;->a()Ljry;

    .line 6
    .line 7
    .line 8
    move-result-object v2

    .line 9
    invoke-virtual {v2}, Ljry;->ordinal()I

    .line 10
    .line 11
    .line 12
    move-result v2

    .line 13
    if-eqz v2, :cond_4

    .line 14
    .line 15
    const/4 v3, 0x5

    .line 16
    const/4 v4, 0x0

    .line 17
    const/4 v5, 0x2

    .line 18
    const/4 v6, 0x1

    .line 19
    if-eq v2, v6, :cond_2

    .line 20
    .line 21
    if-eq v2, v5, :cond_1

    .line 22
    .line 23
    if-eq v2, v3, :cond_0

    .line 24
    .line 25
    const-string p1, ""

    .line 26
    .line 27
    goto/16 :goto_0

    .line 28
    .line 29
    :cond_0
    invoke-virtual {p1}, Ljrz;->b()Lhbk;

    .line 30
    .line 31
    .line 32
    move-result-object p1

    .line 33
    invoke-static {p1}, Ljuf;->x(Lhbk;)Ljava/lang/String;

    .line 34
    .line 35
    .line 36
    move-result-object p1

    .line 37
    iget-object v1, p0, Ljuf;->j:Lqhw;

    .line 38
    .line 39
    sget-object v2, Lxqo;->g:Lxqo;

    .line 40
    .line 41
    sget-object v3, Lgyq;->a:Lgyq;

    .line 42
    .line 43
    new-array v5, v6, [Ljava/lang/Object;

    .line 44
    .line 45
    sget-object v6, Lgys;->f:Lgys;

    .line 46
    .line 47
    aput-object v6, v5, v4

    .line 48
    .line 49
    invoke-interface {v1, v3, v5}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 50
    .line 51
    .line 52
    move-object v5, v0

    .line 53
    move-object v1, v2

    .line 54
    move-object v2, p1

    .line 55
    goto/16 :goto_1

    .line 56
    .line 57
    :cond_1
    sget-object v0, Lxqk;->b:Lxqk;

    .line 58
    .line 59
    sget-object v1, Lxqo;->e:Lxqo;

    .line 60
    .line 61
    const-string p1, "RECENTS"

    .line 62
    .line 63
    goto :goto_0

    .line 64
    :cond_2
    sget-object v1, Lxqo;->b:Lxqo;

    .line 65
    .line 66
    iget-object p1, p0, Ljuf;->p:Lhbm;

    .line 67
    .line 68
    iget-object p1, p1, Lhbm;->i:Lwrk;

    .line 69
    .line 70
    invoke-virtual {p1}, Lwrk;->f()Z

    .line 71
    .line 72
    .line 73
    move-result p1

    .line 74
    if-eqz p1, :cond_3

    .line 75
    .line 76
    iget-object p1, p0, Ljuf;->j:Lqhw;

    .line 77
    .line 78
    sget-object v2, Lgyn;->C:Lgyn;

    .line 79
    .line 80
    sget-object v7, Lxqp;->a:Lxqp;

    .line 81
    .line 82
    invoke-virtual {v7}, Laaxe;->n()Laawz;

    .line 83
    .line 84
    .line 85
    move-result-object v7

    .line 86
    invoke-virtual {v7}, Laawz;->O()V

    .line 87
    .line 88
    .line 89
    iget-object v8, v7, Laawz;->b:Laaxe;

    .line 90
    .line 91
    check-cast v8, Lxqp;

    .line 92
    .line 93
    const/4 v9, 0x3

    .line 94
    iput v9, v8, Lxqp;->c:I

    .line 95
    .line 96
    iget v9, v8, Lxqp;->b:I

    .line 97
    .line 98
    or-int/2addr v9, v6

    .line 99
    iput v9, v8, Lxqp;->b:I

    .line 100
    .line 101
    invoke-virtual {v7}, Laawz;->O()V

    .line 102
    .line 103
    .line 104
    iget-object v8, v7, Laawz;->b:Laaxe;

    .line 105
    .line 106
    check-cast v8, Lxqp;

    .line 107
    .line 108
    iget v9, v1, Lxqo;->w:I

    .line 109
    .line 110
    iput v9, v8, Lxqp;->d:I

    .line 111
    .line 112
    iget v9, v8, Lxqp;->b:I

    .line 113
    .line 114
    or-int/2addr v9, v5

    .line 115
    iput v9, v8, Lxqp;->b:I

    .line 116
    .line 117
    sget-object v8, Lxrk;->a:Lxrk;

    .line 118
    .line 119
    invoke-virtual {v8}, Laaxe;->n()Laawz;

    .line 120
    .line 121
    .line 122
    move-result-object v8

    .line 123
    invoke-virtual {v8}, Laawz;->O()V

    .line 124
    .line 125
    .line 126
    iget-object v9, v8, Laawz;->b:Laaxe;

    .line 127
    .line 128
    check-cast v9, Lxrk;

    .line 129
    .line 130
    iput v3, v9, Lxrk;->d:I

    .line 131
    .line 132
    iget v3, v9, Lxrk;->b:I

    .line 133
    .line 134
    or-int/2addr v3, v5

    .line 135
    iput v3, v9, Lxrk;->b:I

    .line 136
    .line 137
    invoke-virtual {v7, v8}, Laawz;->cb(Laawz;)V

    .line 138
    .line 139
    .line 140
    invoke-virtual {v7}, Laawz;->J()Laaxe;

    .line 141
    .line 142
    .line 143
    move-result-object v3

    .line 144
    new-array v5, v6, [Ljava/lang/Object;

    .line 145
    .line 146
    aput-object v3, v5, v4

    .line 147
    .line 148
    invoke-interface {p1, v2, v5}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 149
    .line 150
    .line 151
    sget-object v2, Lgyq;->a:Lgyq;

    .line 152
    .line 153
    new-array v3, v6, [Ljava/lang/Object;

    .line 154
    .line 155
    sget-object v5, Lgys;->e:Lgys;

    .line 156
    .line 157
    aput-object v5, v3, v4

    .line 158
    .line 159
    invoke-interface {p1, v2, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 160
    .line 161
    .line 162
    :cond_3
    const-string p1, "BROWSE"

    .line 163
    .line 164
    goto :goto_0

    .line 165
    :cond_4
    invoke-virtual {p1}, Ljrz;->c()Lhbk;

    .line 166
    .line 167
    .line 168
    move-result-object p1

    .line 169
    iget-object p1, p1, Lhbk;->b:Ljava/lang/String;

    .line 170
    .line 171
    sget-object v1, Lxqo;->f:Lxqo;

    .line 172
    .line 173
    :goto_0
    move-object v2, p1

    .line 174
    move-object v5, v0

    .line 175
    :goto_1
    invoke-static {v2}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 176
    .line 177
    .line 178
    move-result p1

    .line 179
    if-nez p1, :cond_5

    .line 180
    .line 181
    iget-object p1, p0, Ljuf;->H:Lqzm;

    .line 182
    .line 183
    const-string v0, "pref_key_last_sticker_pack_key"

    .line 184
    .line 185
    invoke-virtual {p1, v0, v2}, Lcgm;->i(Ljava/lang/String;Ljava/lang/String;)V

    .line 186
    .line 187
    .line 188
    move-object v0, p0

    .line 189
    move v3, p2

    .line 190
    move v4, p3

    .line 191
    invoke-direct/range {v0 .. v5}, Ljuf;->y(Lxqo;Ljava/lang/String;IILxqk;)V

    .line 192
    .line 193
    .line 194
    :cond_5
    return-void
.end method

.method public final v(II)V
    .locals 6

    .line 1
    iget-object v0, p0, Ljuf;->p:Lhbm;

    .line 2
    .line 3
    iget-object v0, v0, Lhbm;->c:Lwyx;

    .line 4
    .line 5
    invoke-virtual {v0, p1}, Lwyx;->get(I)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    check-cast v0, Lhbk;

    .line 10
    .line 11
    iget-object v2, v0, Lhbk;->b:Ljava/lang/String;

    .line 12
    .line 13
    sget-object v1, Lxqo;->f:Lxqo;

    .line 14
    .line 15
    sget-object v5, Lxqk;->a:Lxqk;

    .line 16
    .line 17
    move-object v0, p0

    .line 18
    move v3, p1

    .line 19
    move v4, p2

    .line 20
    invoke-direct/range {v0 .. v5}, Ljuf;->y(Lxqo;Ljava/lang/String;IILxqk;)V

    .line 21
    .line 22
    .line 23
    return-void
.end method

.method public final w(Lozf;I)V
    .locals 11

    .line 1
    sget-object v0, Lxqo;->a:Lxqo;

    .line 2
    .line 3
    iget-object v1, p0, Ljuf;->n:Ljue;

    .line 4
    .line 5
    invoke-virtual {v1}, Ljue;->ordinal()I

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    const/4 v2, 0x3

    .line 10
    const/4 v3, 0x5

    .line 11
    if-eq v1, v2, :cond_3

    .line 12
    .line 13
    if-eq v1, v3, :cond_2

    .line 14
    .line 15
    const/4 v2, 0x6

    .line 16
    if-eq v1, v2, :cond_1

    .line 17
    .line 18
    const/4 v2, 0x7

    .line 19
    if-eq v1, v2, :cond_0

    .line 20
    .line 21
    sget-object v1, Ljuf;->a:Lxhg;

    .line 22
    .line 23
    invoke-virtual {v1}, Lxgw;->c()Lxhu;

    .line 24
    .line 25
    .line 26
    move-result-object v1

    .line 27
    check-cast v1, Lxhd;

    .line 28
    .line 29
    const/16 v2, 0x524

    .line 30
    .line 31
    const-string v4, "TabletPagerController.java"

    .line 32
    .line 33
    const-string v5, "com/google/android/apps/inputmethod/libs/search/sticker/TabletPagerController"

    .line 34
    .line 35
    const-string v6, "getCategoryIdAndTabState"

    .line 36
    .line 37
    invoke-interface {v1, v5, v6, v2, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 38
    .line 39
    .line 40
    move-result-object v1

    .line 41
    check-cast v1, Lxhd;

    .line 42
    .line 43
    iget-object v2, p0, Ljuf;->n:Ljue;

    .line 44
    .line 45
    const-string v4, "Unexpected view state in logShare: %s"

    .line 46
    .line 47
    invoke-interface {v1, v4, v2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 48
    .line 49
    .line 50
    goto :goto_0

    .line 51
    :cond_0
    sget-object v0, Lxqo;->h:Lxqo;

    .line 52
    .line 53
    const-string v1, "REORDER"

    .line 54
    .line 55
    goto :goto_1

    .line 56
    :cond_1
    sget-object v0, Lxqo;->c:Lxqo;

    .line 57
    .line 58
    const-string v1, "MANUAL_SEARCH"

    .line 59
    .line 60
    goto :goto_1

    .line 61
    :cond_2
    iget-object v0, p0, Ljuf;->p:Lhbm;

    .line 62
    .line 63
    iget-object v0, v0, Lhbm;->c:Lwyx;

    .line 64
    .line 65
    iget-object v1, p0, Ljuf;->c:Lcom/google/android/apps/inputmethod/libs/search/widget/CategoryViewPager;

    .line 66
    .line 67
    invoke-virtual {v1}, Lcql;->a()I

    .line 68
    .line 69
    .line 70
    move-result v1

    .line 71
    invoke-virtual {v0, v1}, Lwyx;->get(I)Ljava/lang/Object;

    .line 72
    .line 73
    .line 74
    move-result-object v0

    .line 75
    check-cast v0, Lhbk;

    .line 76
    .line 77
    iget-object v1, v0, Lhbk;->b:Ljava/lang/String;

    .line 78
    .line 79
    sget-object v0, Lxqo;->f:Lxqo;

    .line 80
    .line 81
    goto :goto_1

    .line 82
    :cond_3
    iget v1, p0, Ljuf;->r:I

    .line 83
    .line 84
    invoke-virtual {p0, v1}, Ljuf;->h(I)Ljrz;

    .line 85
    .line 86
    .line 87
    move-result-object v1

    .line 88
    if-eqz v1, :cond_6

    .line 89
    .line 90
    invoke-virtual {v1}, Ljrz;->a()Ljry;

    .line 91
    .line 92
    .line 93
    move-result-object v2

    .line 94
    invoke-virtual {v2}, Ljry;->ordinal()I

    .line 95
    .line 96
    .line 97
    move-result v2

    .line 98
    if-eqz v2, :cond_5

    .line 99
    .line 100
    const/4 v4, 0x2

    .line 101
    if-eq v2, v4, :cond_4

    .line 102
    .line 103
    if-ne v2, v3, :cond_6

    .line 104
    .line 105
    invoke-virtual {v1}, Ljrz;->b()Lhbk;

    .line 106
    .line 107
    .line 108
    move-result-object v0

    .line 109
    invoke-static {v0}, Ljuf;->x(Lhbk;)Ljava/lang/String;

    .line 110
    .line 111
    .line 112
    move-result-object v1

    .line 113
    sget-object v0, Lxqo;->g:Lxqo;

    .line 114
    .line 115
    goto :goto_1

    .line 116
    :cond_4
    sget-object v0, Lxqo;->e:Lxqo;

    .line 117
    .line 118
    const-string v1, "RECENTS"

    .line 119
    .line 120
    goto :goto_1

    .line 121
    :cond_5
    invoke-virtual {v1}, Ljrz;->c()Lhbk;

    .line 122
    .line 123
    .line 124
    move-result-object v0

    .line 125
    iget-object v1, v0, Lhbk;->b:Ljava/lang/String;

    .line 126
    .line 127
    sget-object v0, Lxqo;->b:Lxqo;

    .line 128
    .line 129
    goto :goto_1

    .line 130
    :cond_6
    :goto_0
    const-string v1, "UNKNOWN"

    .line 131
    .line 132
    :goto_1
    new-instance v7, Ljuc;

    .line 133
    .line 134
    invoke-direct {v7, v1, v0}, Ljuc;-><init>(Ljava/lang/String;Lxqo;)V

    .line 135
    .line 136
    .line 137
    iget-object v8, p0, Ljuf;->t:Ljava/lang/String;

    .line 138
    .line 139
    iget-object v9, p0, Ljuf;->u:Lojw;

    .line 140
    .line 141
    iget-object v0, p0, Ljuf;->E:Lnyp;

    .line 142
    .line 143
    invoke-virtual {v0, p1}, Lnyp;->d(Lozf;)V

    .line 144
    .line 145
    .line 146
    iget-object v0, p0, Ljuf;->K:Lgto;

    .line 147
    .line 148
    invoke-static {}, Lgtk;->a()Lgtj;

    .line 149
    .line 150
    .line 151
    move-result-object v1

    .line 152
    invoke-virtual {v1, p1}, Lgtj;->f(Lozf;)V

    .line 153
    .line 154
    .line 155
    invoke-virtual {v1, p2}, Lgtj;->h(I)V

    .line 156
    .line 157
    .line 158
    iget-object p2, p0, Ljuf;->f:Lgzw;

    .line 159
    .line 160
    invoke-interface {p2}, Lgzw;->k()Landroid/view/inputmethod/EditorInfo;

    .line 161
    .line 162
    .line 163
    move-result-object v2

    .line 164
    invoke-virtual {v1, v2}, Lgtj;->d(Landroid/view/inputmethod/EditorInfo;)V

    .line 165
    .line 166
    .line 167
    iget-object v2, p0, Ljuf;->I:Lgtt;

    .line 168
    .line 169
    invoke-virtual {v1, v2}, Lgtj;->i(Lgtt;)V

    .line 170
    .line 171
    .line 172
    invoke-static {p2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 173
    .line 174
    .line 175
    new-instance v2, Ljsg;

    .line 176
    .line 177
    invoke-direct {v2, p2, v3}, Ljsg;-><init>(Ljava/lang/Object;I)V

    .line 178
    .line 179
    .line 180
    invoke-virtual {v1, v2}, Lgtj;->k(Lwsj;)V

    .line 181
    .line 182
    .line 183
    const p2, 0x7f14043d

    .line 184
    .line 185
    .line 186
    invoke-virtual {v1, p2}, Lgtj;->c(I)V

    .line 187
    .line 188
    .line 189
    iget-object p2, p0, Ljuf;->k:Lpnq;

    .line 190
    .line 191
    invoke-static {p2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 192
    .line 193
    .line 194
    new-instance v2, Ljpy;

    .line 195
    .line 196
    const/16 v3, 0x11

    .line 197
    .line 198
    invoke-direct {v2, p2, v3}, Ljpy;-><init>(Ljava/lang/Object;I)V

    .line 199
    .line 200
    .line 201
    iput-object v2, v1, Lgtj;->c:Ljava/util/function/Consumer;

    .line 202
    .line 203
    invoke-virtual {v1}, Lgtj;->a()Lgtk;

    .line 204
    .line 205
    .line 206
    move-result-object p2

    .line 207
    invoke-virtual {v0, p2}, Lgto;->a(Lgtk;)Lorm;

    .line 208
    .line 209
    .line 210
    move-result-object p2

    .line 211
    new-instance v0, Lorv;

    .line 212
    .line 213
    invoke-direct {v0}, Lorv;-><init>()V

    .line 214
    .line 215
    .line 216
    new-instance v4, Ljsk;

    .line 217
    .line 218
    const/4 v10, 0x3

    .line 219
    move-object v5, p0

    .line 220
    move-object v6, p1

    .line 221
    invoke-direct/range {v4 .. v10}, Ljsk;-><init>(Ljava/lang/Object;Lozf;Ldtk;Ljava/lang/String;Lojw;I)V

    .line 222
    .line 223
    .line 224
    invoke-virtual {v0, v4}, Lorv;->d(Ljava/util/function/Consumer;)V

    .line 225
    .line 226
    .line 227
    sget-object p0, Lnqi;->b:Lnqi;

    .line 228
    .line 229
    iput-object p0, v0, Lorv;->a:Ljava/util/concurrent/Executor;

    .line 230
    .line 231
    invoke-virtual {v0}, Lorv;->a()Lorh;

    .line 232
    .line 233
    .line 234
    move-result-object p0

    .line 235
    invoke-virtual {p2, p0}, Lorm;->E(Lorh;)V

    .line 236
    .line 237
    .line 238
    return-void
.end method
