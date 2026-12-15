.class public final Ljso;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lpqk;
.implements Ljwx;


# static fields
.field public static final a:Lxhg;


# instance fields
.field private final A:Lgtt;

.field private final B:Lactd;

.field private final C:Lgto;

.field private final D:I

.field private final E:Ljava/util/Map;

.field private F:I

.field public final b:Landroid/content/Context;

.field public final c:Lcom/google/android/apps/inputmethod/libs/search/widget/CategoryViewPager;

.field public final d:Landroid/view/View;

.field public final e:Ljwy;

.field public final f:Lgzw;

.field public final g:Ljrx;

.field public final h:Lhba;

.field public final i:I

.field public final j:Lgzy;

.field public final k:Lqhw;

.field public final l:Lpnq;

.field public final m:Ljrt;

.field public n:Lnev;

.field public o:Ljsn;

.field public p:Lgol;

.field public q:Lhbm;

.field public r:Lwyx;

.field public s:I

.field public t:Ljava/lang/String;

.field public u:Lojw;

.field public v:Z

.field public w:Z

.field public final x:Lnyp;

.field public final y:Ldis;

.field private final z:Lqzm;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/search/sticker/PagerController"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Ljso;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lpnq;Lgzw;Lgxq;Ljrx;Lqzm;Lgtt;Ldis;Lhba;Lgto;Lqhw;Ljrt;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lazo;

    .line 5
    .line 6
    invoke-direct {v0}, Lazo;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Ljso;->E:Ljava/util/Map;

    .line 10
    .line 11
    sget-object v0, Lnev;->a:Lnev;

    .line 12
    .line 13
    iput-object v0, p0, Ljso;->n:Lnev;

    .line 14
    .line 15
    sget-object v0, Ljsn;->a:Ljsn;

    .line 16
    .line 17
    iput-object v0, p0, Ljso;->o:Ljsn;

    .line 18
    .line 19
    sget-object v0, Lgon;->a:Lgol;

    .line 20
    .line 21
    iput-object v0, p0, Ljso;->p:Lgol;

    .line 22
    .line 23
    sget-object v0, Lhbm;->a:Lhbm;

    .line 24
    .line 25
    iput-object v0, p0, Ljso;->q:Lhbm;

    .line 26
    .line 27
    sget-object v0, Lxed;->a:Lwyx;

    .line 28
    .line 29
    iput-object v0, p0, Ljso;->r:Lwyx;

    .line 30
    .line 31
    const/4 v0, -0x1

    .line 32
    iput v0, p0, Ljso;->s:I

    .line 33
    .line 34
    const-string v1, ""

    .line 35
    .line 36
    iput-object v1, p0, Ljso;->t:Ljava/lang/String;

    .line 37
    .line 38
    sget-object v1, Lojw;->c:Lojw;

    .line 39
    .line 40
    iput-object v1, p0, Ljso;->u:Lojw;

    .line 41
    .line 42
    const/4 v1, 0x0

    .line 43
    iput-boolean v1, p0, Ljso;->v:Z

    .line 44
    .line 45
    iput v0, p0, Ljso;->F:I

    .line 46
    .line 47
    new-instance v0, Lnyp;

    .line 48
    .line 49
    invoke-direct {v0}, Lnyp;-><init>()V

    .line 50
    .line 51
    .line 52
    iput-object v0, p0, Ljso;->x:Lnyp;

    .line 53
    .line 54
    iput-object p1, p0, Ljso;->b:Landroid/content/Context;

    .line 55
    .line 56
    iput-object p6, p0, Ljso;->z:Lqzm;

    .line 57
    .line 58
    iput-object p7, p0, Ljso;->A:Lgtt;

    .line 59
    .line 60
    iput-object p3, p0, Ljso;->f:Lgzw;

    .line 61
    .line 62
    iput-object p5, p0, Ljso;->g:Ljrx;

    .line 63
    .line 64
    invoke-static {p1}, Lkvl;->T(Landroid/content/Context;)I

    .line 65
    .line 66
    .line 67
    move-result p3

    .line 68
    iput p3, p0, Ljso;->i:I

    .line 69
    .line 70
    invoke-static {p1}, Lkvl;->S(Landroid/content/Context;)I

    .line 71
    .line 72
    .line 73
    move-result p3

    .line 74
    iput p3, p0, Ljso;->D:I

    .line 75
    .line 76
    new-instance p3, Lsr;

    .line 77
    .line 78
    const/4 p5, 0x6

    .line 79
    invoke-direct {p3, p0, p5}, Lsr;-><init>(Ljava/lang/Object;I)V

    .line 80
    .line 81
    .line 82
    iput-object p3, p0, Ljso;->B:Lactd;

    .line 83
    .line 84
    iput-object p11, p0, Ljso;->k:Lqhw;

    .line 85
    .line 86
    iput-object p8, p0, Ljso;->y:Ldis;

    .line 87
    .line 88
    iput-object p9, p0, Ljso;->h:Lhba;

    .line 89
    .line 90
    iput-object p10, p0, Ljso;->C:Lgto;

    .line 91
    .line 92
    iput-object p2, p0, Ljso;->l:Lpnq;

    .line 93
    .line 94
    iput-object p12, p0, Ljso;->m:Ljrt;

    .line 95
    .line 96
    invoke-virtual {p4}, Lgxq;->a()Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 97
    .line 98
    .line 99
    move-result-object p2

    .line 100
    const p3, 0x7f0b02d6

    .line 101
    .line 102
    .line 103
    invoke-static {p2, p3}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    .line 104
    .line 105
    .line 106
    move-result-object p3

    .line 107
    check-cast p3, Lcom/google/android/apps/inputmethod/libs/search/widget/CategoryViewPager;

    .line 108
    .line 109
    iput-object p3, p0, Ljso;->c:Lcom/google/android/apps/inputmethod/libs/search/widget/CategoryViewPager;

    .line 110
    .line 111
    const p4, 0x7f0b02c7

    .line 112
    .line 113
    .line 114
    invoke-static {p2, p4}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    .line 115
    .line 116
    .line 117
    move-result-object p2

    .line 118
    iput-object p2, p0, Ljso;->d:Landroid/view/View;

    .line 119
    .line 120
    invoke-virtual {p3}, Lcom/google/android/apps/inputmethod/libs/search/widget/CategoryViewPager;->y()V

    .line 121
    .line 122
    .line 123
    new-instance p2, Lgzy;

    .line 124
    .line 125
    const-class p3, Lhbe;

    .line 126
    .line 127
    invoke-direct {p2, p3}, Lgzy;-><init>(Ljava/lang/Class;)V

    .line 128
    .line 129
    .line 130
    iput-object p2, p0, Ljso;->j:Lgzy;

    .line 131
    .line 132
    new-instance p2, Ljwy;

    .line 133
    .line 134
    invoke-direct {p2, p1, p0}, Lpqh;-><init>(Landroid/content/Context;Lpqk;)V

    .line 135
    .line 136
    .line 137
    iput-object p2, p0, Ljso;->e:Ljwy;

    .line 138
    .line 139
    return-void
.end method

.method public static e(Landroid/view/View;)Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;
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

.method private final p()Landroid/support/v7/widget/GridLayoutManager;
    .locals 3

    .line 1
    iget-object v0, p0, Ljso;->B:Lactd;

    .line 2
    .line 3
    invoke-interface {v0}, Lactd;->get()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    iget-object v1, p0, Ljso;->o:Ljsn;

    .line 8
    .line 9
    sget-object v2, Ljsn;->e:Ljsn;

    .line 10
    .line 11
    if-ne v1, v2, :cond_0

    .line 12
    .line 13
    iget p0, p0, Ljso;->D:I

    .line 14
    .line 15
    goto :goto_0

    .line 16
    :cond_0
    iget p0, p0, Ljso;->i:I

    .line 17
    .line 18
    :goto_0
    check-cast v0, Landroid/support/v7/widget/GridLayoutManager;

    .line 19
    .line 20
    invoke-virtual {v0, p0}, Landroid/support/v7/widget/GridLayoutManager;->A(I)V

    .line 21
    .line 22
    .line 23
    return-object v0
.end method

.method private static q(Lhbk;)Ljava/lang/String;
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

.method private final r(Lxqo;Ljava/lang/String;IILxqk;)V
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
    iget-object p0, p0, Ljso;->k:Lqhw;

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
    iget-object v0, p0, Ljso;->x:Lnyp;

    .line 2
    .line 3
    invoke-virtual {v0, p1}, Lnyp;->c(Ljava/lang/Object;)V

    .line 4
    .line 5
    .line 6
    invoke-static {p1}, Ljso;->e(Landroid/view/View;)Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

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
    iget-object p0, p0, Ljso;->E:Ljava/util/Map;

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
    .locals 13

    .line 1
    invoke-static {p1}, Ljso;->e(Landroid/view/View;)Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    new-instance v6, Ljsf;

    .line 6
    .line 7
    const/4 v7, 0x0

    .line 8
    invoke-direct {v6, p0, p2, v7}, Ljsf;-><init>(Ljava/lang/Object;II)V

    .line 9
    .line 10
    .line 11
    new-instance v8, Lwza;

    .line 12
    .line 13
    const/4 v1, 0x4

    .line 14
    invoke-direct {v8, v1}, Lwza;-><init>(I)V

    .line 15
    .line 16
    .line 17
    iget-object v2, p0, Ljso;->l:Lpnq;

    .line 18
    .line 19
    new-instance v3, Lgon;

    .line 20
    .line 21
    invoke-interface {v2}, Lpnq;->dB()Lmrd;

    .line 22
    .line 23
    .line 24
    move-result-object v2

    .line 25
    invoke-direct {v3, v2}, Lgon;-><init>(Lmrd;)V

    .line 26
    .line 27
    .line 28
    const-class v9, Lgol;

    .line 29
    .line 30
    invoke-virtual {v8, v9, v3}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 31
    .line 32
    .line 33
    new-instance v2, Ljqg;

    .line 34
    .line 35
    invoke-direct {v2, p0, v1}, Ljqg;-><init>(Ljava/lang/Object;I)V

    .line 36
    .line 37
    .line 38
    new-instance v1, Lpqu;

    .line 39
    .line 40
    invoke-direct {v1}, Lpqu;-><init>()V

    .line 41
    .line 42
    .line 43
    new-instance v3, Ljus;

    .line 44
    .line 45
    iget-object v5, p0, Ljso;->x:Lnyp;

    .line 46
    .line 47
    invoke-direct {v3, v2, v5, v6}, Ljus;-><init>(Ljava/util/function/BiConsumer;Lnyp;Lwqz;)V

    .line 48
    .line 49
    .line 50
    const v10, 0x7f0e0046

    .line 51
    .line 52
    .line 53
    invoke-virtual {v1, v10, v3}, Lpqu;->f(ILwqz;)V

    .line 54
    .line 55
    .line 56
    invoke-virtual {v1}, Lpqu;->b()Lrfc;

    .line 57
    .line 58
    .line 59
    move-result-object v1

    .line 60
    const-class v2, Lozf;

    .line 61
    .line 62
    invoke-virtual {v8, v2, v1}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 63
    .line 64
    .line 65
    new-instance v2, Ljsg;

    .line 66
    .line 67
    invoke-direct {v2, p0, v7}, Ljsg;-><init>(Ljava/lang/Object;I)V

    .line 68
    .line 69
    .line 70
    new-instance v3, Ljqg;

    .line 71
    .line 72
    const/4 v11, 0x5

    .line 73
    invoke-direct {v3, p0, v11}, Ljqg;-><init>(Ljava/lang/Object;I)V

    .line 74
    .line 75
    .line 76
    new-instance v4, Ljsh;

    .line 77
    .line 78
    invoke-direct {v4, p0, v7}, Ljsh;-><init>(Ljava/lang/Object;I)V

    .line 79
    .line 80
    .line 81
    new-instance v12, Lpqu;

    .line 82
    .line 83
    invoke-direct {v12}, Lpqu;-><init>()V

    .line 84
    .line 85
    .line 86
    new-instance v1, Ljun;

    .line 87
    .line 88
    invoke-direct/range {v1 .. v6}, Ljun;-><init>(Lwsj;Ljava/util/function/BiConsumer;Ljava/util/function/BiFunction;Lnyp;Lwqz;)V

    .line 89
    .line 90
    .line 91
    invoke-virtual {v12, v10, v1}, Lpqu;->f(ILwqz;)V

    .line 92
    .line 93
    .line 94
    invoke-virtual {v12}, Lpqu;->b()Lrfc;

    .line 95
    .line 96
    .line 97
    move-result-object v1

    .line 98
    const-class v2, Lhbe;

    .line 99
    .line 100
    invoke-virtual {v8, v2, v1}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 101
    .line 102
    .line 103
    iget-object v1, p0, Ljso;->b:Landroid/content/Context;

    .line 104
    .line 105
    iget-object v3, p0, Ljso;->o:Ljsn;

    .line 106
    .line 107
    sget-object v4, Ljsn;->e:Ljsn;

    .line 108
    .line 109
    iget-object v6, p0, Ljso;->y:Ldis;

    .line 110
    .line 111
    if-ne v3, v4, :cond_0

    .line 112
    .line 113
    new-instance v3, Ljqg;

    .line 114
    .line 115
    const/4 v10, 0x6

    .line 116
    invoke-direct {v3, p0, v10}, Ljqg;-><init>(Ljava/lang/Object;I)V

    .line 117
    .line 118
    .line 119
    new-instance v10, Ljqg;

    .line 120
    .line 121
    const/4 v12, 0x7

    .line 122
    invoke-direct {v10, p0, v12}, Ljqg;-><init>(Ljava/lang/Object;I)V

    .line 123
    .line 124
    .line 125
    invoke-static {v1, v6, v3, v10}, Ljvi;->d(Landroid/content/Context;Ldis;Ljava/util/function/BiConsumer;Ljava/util/function/BiConsumer;)Lrfc;

    .line 126
    .line 127
    .line 128
    move-result-object v3

    .line 129
    const-class v6, Ljro;

    .line 130
    .line 131
    invoke-virtual {v8, v6, v3}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 132
    .line 133
    .line 134
    goto :goto_0

    .line 135
    :cond_0
    new-instance v3, Ljqg;

    .line 136
    .line 137
    const/16 v10, 0x8

    .line 138
    .line 139
    invoke-direct {v3, p0, v10}, Ljqg;-><init>(Ljava/lang/Object;I)V

    .line 140
    .line 141
    .line 142
    sget-object v10, Ljvi;->a:Ljava/lang/Runnable;

    .line 143
    .line 144
    invoke-static {v6, v3, v10}, Ljvi;->e(Ldis;Ljava/util/function/BiConsumer;Ljava/lang/Runnable;)Lrfc;

    .line 145
    .line 146
    .line 147
    move-result-object v3

    .line 148
    const-class v6, Ljsw;

    .line 149
    .line 150
    invoke-virtual {v8, v6, v3}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 151
    .line 152
    .line 153
    :goto_0
    const/4 v3, 0x0

    .line 154
    invoke-static {v8, v1, v3}, Lrfl;->b(Lwza;Landroid/content/Context;Lmg;)Lreh;

    .line 155
    .line 156
    .line 157
    move-result-object v1

    .line 158
    invoke-virtual {v0, v1}, Landroid/support/v7/widget/RecyclerView;->af(Ljx;)V

    .line 159
    .line 160
    .line 161
    invoke-direct {p0}, Ljso;->p()Landroid/support/v7/widget/GridLayoutManager;

    .line 162
    .line 163
    .line 164
    move-result-object v6

    .line 165
    invoke-virtual {v0, v6}, Landroid/support/v7/widget/RecyclerView;->ai(Lkd;)V

    .line 166
    .line 167
    .line 168
    iget-object v6, p0, Ljso;->o:Ljsn;

    .line 169
    .line 170
    if-ne v6, v4, :cond_1

    .line 171
    .line 172
    if-gtz p2, :cond_a

    .line 173
    .line 174
    :cond_1
    new-instance v4, Ljsl;

    .line 175
    .line 176
    invoke-direct {v4, p0}, Ljsl;-><init>(Ljso;)V

    .line 177
    .line 178
    .line 179
    invoke-virtual {v0, v4}, Landroid/support/v7/widget/RecyclerView;->aC(Ljz;)V

    .line 180
    .line 181
    .line 182
    iget-object v4, p0, Ljso;->o:Ljsn;

    .line 183
    .line 184
    invoke-virtual {v4}, Ljsn;->ordinal()I

    .line 185
    .line 186
    .line 187
    move-result v4

    .line 188
    const/16 v6, 0xd

    .line 189
    .line 190
    const/4 v8, 0x1

    .line 191
    const/4 v10, 0x2

    .line 192
    packed-switch v4, :pswitch_data_0

    .line 193
    .line 194
    .line 195
    goto/16 :goto_3

    .line 196
    .line 197
    :pswitch_0
    invoke-direct {p0}, Ljso;->p()Landroid/support/v7/widget/GridLayoutManager;

    .line 198
    .line 199
    .line 200
    move-result-object p2

    .line 201
    invoke-virtual {v0, p2}, Landroid/support/v7/widget/RecyclerView;->ai(Lkd;)V

    .line 202
    .line 203
    .line 204
    iget-object p2, p0, Ljso;->r:Lwyx;

    .line 205
    .line 206
    invoke-virtual {v1, v2, p2}, Lreh;->T(Ljava/lang/Class;Ljava/util/Collection;)V

    .line 207
    .line 208
    .line 209
    iget-object p2, p0, Ljso;->j:Lgzy;

    .line 210
    .line 211
    invoke-virtual {v0, p2}, Landroid/support/v7/widget/RecyclerView;->aC(Ljz;)V

    .line 212
    .line 213
    .line 214
    invoke-virtual {v0, v7}, Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;->setVerticalScrollBarEnabled(Z)V

    .line 215
    .line 216
    .line 217
    new-instance p2, Liwx;

    .line 218
    .line 219
    invoke-direct {p2, p0, v0, v6}, Liwx;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 220
    .line 221
    .line 222
    invoke-static {v1, v2, p2}, Ljrp;->cy(Lreh;Ljava/lang/Class;Ljava/lang/Runnable;)Ljrp;

    .line 223
    .line 224
    .line 225
    move-result-object v3

    .line 226
    goto/16 :goto_3

    .line 227
    .line 228
    :pswitch_1
    iget-object v0, p0, Ljso;->q:Lhbm;

    .line 229
    .line 230
    iget-object v0, v0, Lhbm;->c:Lwyx;

    .line 231
    .line 232
    invoke-virtual {v0, p2}, Lwyx;->get(I)Ljava/lang/Object;

    .line 233
    .line 234
    .line 235
    move-result-object p2

    .line 236
    check-cast p2, Lhbk;

    .line 237
    .line 238
    iget-object p2, p2, Lhbk;->g:Lwyx;

    .line 239
    .line 240
    invoke-virtual {v1, v2, p2}, Lreh;->H(Ljava/lang/Class;Ljava/util/Collection;)V

    .line 241
    .line 242
    .line 243
    invoke-static {v1, v2}, Ljrp;->cx(Lreh;Ljava/lang/Class;)Ljrp;

    .line 244
    .line 245
    .line 246
    move-result-object v3

    .line 247
    goto/16 :goto_3

    .line 248
    .line 249
    :pswitch_2
    iget-object p2, p0, Ljso;->q:Lhbm;

    .line 250
    .line 251
    invoke-virtual {p2}, Lhbm;->a()Lhbm;

    .line 252
    .line 253
    .line 254
    move-result-object p2

    .line 255
    iput-object p2, p0, Ljso;->q:Lhbm;

    .line 256
    .line 257
    iget-object v2, p0, Ljso;->h:Lhba;

    .line 258
    .line 259
    invoke-virtual {p2, v2}, Lhbm;->r(Lhba;)Lhbm;

    .line 260
    .line 261
    .line 262
    move-result-object p2

    .line 263
    iput-object p2, p0, Ljso;->q:Lhbm;

    .line 264
    .line 265
    iget-object p2, p2, Lhbm;->i:Lwrk;

    .line 266
    .line 267
    invoke-virtual {p2}, Lwrk;->f()Z

    .line 268
    .line 269
    .line 270
    move-result p2

    .line 271
    if-eqz p2, :cond_2

    .line 272
    .line 273
    iget-object p2, p0, Ljso;->q:Lhbm;

    .line 274
    .line 275
    iget-object p2, p2, Lhbm;->i:Lwrk;

    .line 276
    .line 277
    invoke-virtual {p2}, Lwrk;->b()Ljava/lang/Object;

    .line 278
    .line 279
    .line 280
    move-result-object p2

    .line 281
    new-instance v2, Ljnc;

    .line 282
    .line 283
    const/16 v3, 0x9

    .line 284
    .line 285
    invoke-direct {v2, v3}, Ljnc;-><init>(I)V

    .line 286
    .line 287
    .line 288
    invoke-static {p2, v2}, Lwcs;->ad(Ljava/util/List;Lwqz;)Ljava/util/List;

    .line 289
    .line 290
    .line 291
    move-result-object p2

    .line 292
    const-class v2, Ljro;

    .line 293
    .line 294
    invoke-virtual {v1, v2, p2}, Lreh;->H(Ljava/lang/Class;Ljava/util/Collection;)V

    .line 295
    .line 296
    .line 297
    :cond_2
    iget-object p2, p0, Ljso;->q:Lhbm;

    .line 298
    .line 299
    iget-object p2, p2, Lhbm;->i:Lwrk;

    .line 300
    .line 301
    invoke-virtual {p2}, Lwrk;->f()Z

    .line 302
    .line 303
    .line 304
    move-result p2

    .line 305
    iget-object v2, p0, Ljso;->q:Lhbm;

    .line 306
    .line 307
    if-eqz p2, :cond_3

    .line 308
    .line 309
    iget-object p2, v2, Lhbm;->i:Lwrk;

    .line 310
    .line 311
    invoke-virtual {p2}, Lwrk;->b()Ljava/lang/Object;

    .line 312
    .line 313
    .line 314
    move-result-object p2

    .line 315
    invoke-static {p2}, Lxaf;->n(Ljava/util/Collection;)Lxaf;

    .line 316
    .line 317
    .line 318
    move-result-object p2

    .line 319
    iget-object v2, p0, Ljso;->q:Lhbm;

    .line 320
    .line 321
    iget-object v2, v2, Lhbm;->c:Lwyx;

    .line 322
    .line 323
    invoke-static {v2}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 324
    .line 325
    .line 326
    move-result-object v2

    .line 327
    new-instance v3, Ljhj;

    .line 328
    .line 329
    invoke-direct {v3, p2, v10}, Ljhj;-><init>(Ljava/lang/Object;I)V

    .line 330
    .line 331
    .line 332
    invoke-interface {v2, v3}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 333
    .line 334
    .line 335
    move-result-object p2

    .line 336
    new-instance v2, Ljqh;

    .line 337
    .line 338
    invoke-direct {v2, v10}, Ljqh;-><init>(I)V

    .line 339
    .line 340
    .line 341
    invoke-interface {p2, v2}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 342
    .line 343
    .line 344
    move-result-object p2

    .line 345
    sget-object v2, Lwwd;->a:Lj$/util/stream/Collector;

    .line 346
    .line 347
    invoke-interface {p2, v2}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 348
    .line 349
    .line 350
    move-result-object p2

    .line 351
    check-cast p2, Ljava/util/Collection;

    .line 352
    .line 353
    const-class v2, Ljro;

    .line 354
    .line 355
    invoke-virtual {v1, v2, p2}, Lreh;->H(Ljava/lang/Class;Ljava/util/Collection;)V

    .line 356
    .line 357
    .line 358
    goto :goto_1

    .line 359
    :cond_3
    iget-object p2, v2, Lhbm;->c:Lwyx;

    .line 360
    .line 361
    new-instance v2, Ljnc;

    .line 362
    .line 363
    const/16 v3, 0xa

    .line 364
    .line 365
    invoke-direct {v2, v3}, Ljnc;-><init>(I)V

    .line 366
    .line 367
    .line 368
    invoke-static {p2, v2}, Lwcs;->ad(Ljava/util/List;Lwqz;)Ljava/util/List;

    .line 369
    .line 370
    .line 371
    move-result-object p2

    .line 372
    const-class v2, Ljro;

    .line 373
    .line 374
    invoke-virtual {v1, v2, p2}, Lreh;->H(Ljava/lang/Class;Ljava/util/Collection;)V

    .line 375
    .line 376
    .line 377
    :goto_1
    const-class p2, Ljro;

    .line 378
    .line 379
    invoke-static {v1, p2}, Ljrp;->cx(Lreh;Ljava/lang/Class;)Ljrp;

    .line 380
    .line 381
    .line 382
    move-result-object v3

    .line 383
    iget p2, p0, Ljso;->s:I

    .line 384
    .line 385
    const/4 v2, -0x1

    .line 386
    if-eq p2, v2, :cond_5

    .line 387
    .line 388
    invoke-virtual {v1}, Lreh;->gJ()I

    .line 389
    .line 390
    .line 391
    move-result p2

    .line 392
    if-eqz p2, :cond_5

    .line 393
    .line 394
    iget p2, p0, Ljso;->s:I

    .line 395
    .line 396
    invoke-virtual {v1}, Lreh;->gJ()I

    .line 397
    .line 398
    .line 399
    move-result v4

    .line 400
    if-lt p2, v4, :cond_4

    .line 401
    .line 402
    invoke-virtual {v1}, Lreh;->gJ()I

    .line 403
    .line 404
    .line 405
    move-result p2

    .line 406
    add-int/lit8 v7, p2, -0x1

    .line 407
    .line 408
    goto :goto_2

    .line 409
    :cond_4
    iget v7, p0, Ljso;->s:I

    .line 410
    .line 411
    :cond_5
    :goto_2
    new-instance p2, Lagi;

    .line 412
    .line 413
    invoke-direct {p2, v0, v7, v6}, Lagi;-><init>(Ljava/lang/Object;II)V

    .line 414
    .line 415
    .line 416
    invoke-virtual {v0, p2}, Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;->post(Ljava/lang/Runnable;)Z

    .line 417
    .line 418
    .line 419
    iput v2, p0, Ljso;->s:I

    .line 420
    .line 421
    goto :goto_3

    .line 422
    :pswitch_3
    iget-object v0, p0, Ljso;->g:Ljrx;

    .line 423
    .line 424
    add-int/2addr p2, v8

    .line 425
    invoke-virtual {v0, p2}, Ljrx;->h(I)Ljrz;

    .line 426
    .line 427
    .line 428
    move-result-object p2

    .line 429
    invoke-virtual {p2}, Ljrz;->a()Ljry;

    .line 430
    .line 431
    .line 432
    move-result-object v0

    .line 433
    invoke-virtual {v0}, Ljry;->ordinal()I

    .line 434
    .line 435
    .line 436
    move-result v0

    .line 437
    if-eqz v0, :cond_7

    .line 438
    .line 439
    if-eq v0, v10, :cond_6

    .line 440
    .line 441
    if-ne v0, v11, :cond_8

    .line 442
    .line 443
    invoke-virtual {p2}, Ljrz;->b()Lhbk;

    .line 444
    .line 445
    .line 446
    move-result-object p2

    .line 447
    invoke-static {p2}, Lkvl;->W(Lhbk;)Ljsw;

    .line 448
    .line 449
    .line 450
    move-result-object v0

    .line 451
    invoke-virtual {v1, v0}, Lreh;->F(Ljava/lang/Object;)V

    .line 452
    .line 453
    .line 454
    iget-object p2, p2, Lhbk;->g:Lwyx;

    .line 455
    .line 456
    invoke-virtual {v1, v2, p2}, Lreh;->H(Ljava/lang/Class;Ljava/util/Collection;)V

    .line 457
    .line 458
    .line 459
    invoke-static {v1, v2}, Ljrp;->cx(Lreh;Ljava/lang/Class;)Ljrp;

    .line 460
    .line 461
    .line 462
    move-result-object v3

    .line 463
    goto :goto_3

    .line 464
    :cond_6
    invoke-virtual {p0}, Ljso;->f()Ljava/util/List;

    .line 465
    .line 466
    .line 467
    move-result-object p2

    .line 468
    invoke-virtual {v1, p2}, Lreh;->S(Ljava/lang/Iterable;)V

    .line 469
    .line 470
    .line 471
    goto :goto_3

    .line 472
    :cond_7
    invoke-virtual {p2}, Ljrz;->c()Lhbk;

    .line 473
    .line 474
    .line 475
    move-result-object p2

    .line 476
    iget-object v0, p2, Lhbk;->g:Lwyx;

    .line 477
    .line 478
    invoke-virtual {v1, v2, v0}, Lreh;->H(Ljava/lang/Class;Ljava/util/Collection;)V

    .line 479
    .line 480
    .line 481
    invoke-static {p2}, Lkvl;->X(Lhbk;)Ljsw;

    .line 482
    .line 483
    .line 484
    move-result-object p2

    .line 485
    invoke-virtual {v1, p2}, Lreh;->F(Ljava/lang/Object;)V

    .line 486
    .line 487
    .line 488
    invoke-static {v1, v2}, Ljrp;->cx(Lreh;Ljava/lang/Class;)Ljrp;

    .line 489
    .line 490
    .line 491
    move-result-object v3

    .line 492
    goto :goto_3

    .line 493
    :pswitch_4
    new-array p2, v8, [Lgol;

    .line 494
    .line 495
    iget-object v0, p0, Ljso;->p:Lgol;

    .line 496
    .line 497
    aput-object v0, p2, v7

    .line 498
    .line 499
    invoke-virtual {v1, v9, p2}, Lreh;->U(Ljava/lang/Class;[Ljava/lang/Object;)V

    .line 500
    .line 501
    .line 502
    :cond_8
    :goto_3
    if-eqz v3, :cond_9

    .line 503
    .line 504
    invoke-virtual {v1, v3}, Ljx;->gZ(La;)V

    .line 505
    .line 506
    .line 507
    iget-object p0, p0, Ljso;->E:Ljava/util/Map;

    .line 508
    .line 509
    invoke-interface {p0, p1, v3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 510
    .line 511
    .line 512
    :cond_9
    new-instance p0, Ljtc;

    .line 513
    .line 514
    invoke-direct {p0, v1}, Lnes;-><init>(Lreh;)V

    .line 515
    .line 516
    .line 517
    invoke-virtual {v5, p1, p0}, Lnyp;->e(Ljava/lang/Object;Lnes;)V

    .line 518
    .line 519
    .line 520
    :cond_a
    return-void

    .line 521
    :pswitch_data_0
    .packed-switch 0x1
        :pswitch_4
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
    const p0, 0x7f0e07a1

    .line 2
    .line 3
    .line 4
    return p0
.end method

.method public final d()I
    .locals 2

    .line 1
    iget-object v0, p0, Ljso;->o:Ljsn;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljsn;->ordinal()I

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
    iget-object p0, p0, Ljso;->q:Lhbm;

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
    iget-boolean v0, p0, Ljso;->v:Z

    .line 30
    .line 31
    if-eqz v0, :cond_2

    .line 32
    .line 33
    iget p0, p0, Ljso;->F:I

    .line 34
    .line 35
    goto :goto_0

    .line 36
    :cond_2
    iget-object p0, p0, Ljso;->g:Ljrx;

    .line 37
    .line 38
    invoke-virtual {p0}, Ljrx;->e()I

    .line 39
    .line 40
    .line 41
    move-result p0

    .line 42
    goto :goto_0

    .line 43
    :cond_3
    iget-object p0, p0, Ljso;->g:Ljrx;

    .line 44
    .line 45
    invoke-virtual {p0}, Ljrx;->e()I

    .line 46
    .line 47
    .line 48
    move-result p0

    .line 49
    goto :goto_0

    .line 50
    :cond_4
    const/4 p0, 0x0

    .line 51
    :goto_0
    return p0
.end method

.method public final f()Ljava/util/List;
    .locals 3

    .line 1
    iget-object p0, p0, Ljso;->A:Lgtt;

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

.method public final g(Lhbk;Z)V
    .locals 8

    .line 1
    iget-object v0, p0, Ljso;->m:Ljrt;

    .line 2
    .line 3
    iget-object v1, p1, Lhbk;->b:Ljava/lang/String;

    .line 4
    .line 5
    invoke-virtual {v0, v1}, Ljrt;->c(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    iget-object v0, p0, Ljso;->q:Lhbm;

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
    iput-object v2, p0, Ljso;->q:Lhbm;

    .line 24
    .line 25
    iget-object v2, p0, Ljso;->y:Ldis;

    .line 26
    .line 27
    invoke-virtual {v2, p1, p2}, Ldis;->m(Lhbk;Z)V

    .line 28
    .line 29
    .line 30
    const/4 v3, 0x3

    .line 31
    const/4 v4, 0x2

    .line 32
    if-eqz p2, :cond_1

    .line 33
    .line 34
    iget-object v5, p0, Ljso;->c:Lcom/google/android/apps/inputmethod/libs/search/widget/CategoryViewPager;

    .line 35
    .line 36
    sget-object v6, Ljrx;->a:Lxhg;

    .line 37
    .line 38
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 39
    .line 40
    .line 41
    move-result-object v6

    .line 42
    invoke-virtual {v5, v6}, Lcom/google/android/apps/inputmethod/libs/search/widget/CategoryViewPager;->u(Ljava/lang/Integer;)Landroid/view/View;

    .line 43
    .line 44
    .line 45
    move-result-object v5

    .line 46
    if-eqz v5, :cond_0

    .line 47
    .line 48
    invoke-static {v5}, Ljso;->e(Landroid/view/View;)Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 49
    .line 50
    .line 51
    move-result-object v5

    .line 52
    invoke-virtual {v5}, Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;->a()Lreh;

    .line 53
    .line 54
    .line 55
    move-result-object v5

    .line 56
    if-eqz v5, :cond_0

    .line 57
    .line 58
    invoke-virtual {v5, v0}, Lreh;->O(I)V

    .line 59
    .line 60
    .line 61
    invoke-static {p1}, Lkvl;->X(Lhbk;)Ljsw;

    .line 62
    .line 63
    .line 64
    move-result-object p1

    .line 65
    invoke-virtual {v5, p1}, Lreh;->F(Ljava/lang/Object;)V

    .line 66
    .line 67
    .line 68
    :cond_0
    iget-object p1, p0, Ljso;->q:Lhbm;

    .line 69
    .line 70
    invoke-virtual {p1, v2}, Lhbm;->t(Ldis;)Lhbm;

    .line 71
    .line 72
    .line 73
    move-result-object p1

    .line 74
    iput-object p1, p0, Ljso;->q:Lhbm;

    .line 75
    .line 76
    iget-object v2, p0, Ljso;->g:Ljrx;

    .line 77
    .line 78
    invoke-virtual {v2, p1, v3}, Ljrx;->ac(Lhbm;I)V

    .line 79
    .line 80
    .line 81
    goto :goto_0

    .line 82
    :cond_1
    iget-object p1, p0, Ljso;->g:Ljrx;

    .line 83
    .line 84
    iget-object v2, p0, Ljso;->e:Ljwy;

    .line 85
    .line 86
    invoke-virtual {p1}, Ljrx;->f()I

    .line 87
    .line 88
    .line 89
    move-result v5

    .line 90
    invoke-virtual {v2}, Lcqb;->k()V

    .line 91
    .line 92
    .line 93
    iget-object v2, p0, Ljso;->c:Lcom/google/android/apps/inputmethod/libs/search/widget/CategoryViewPager;

    .line 94
    .line 95
    add-int/lit8 v6, v5, -0x1

    .line 96
    .line 97
    invoke-virtual {v2, v6, v0, v4}, Lcom/google/android/apps/inputmethod/libs/search/widget/CategoryViewPager;->z(IZI)V

    .line 98
    .line 99
    .line 100
    invoke-virtual {p1, v5}, Ljrx;->h(I)Ljrz;

    .line 101
    .line 102
    .line 103
    move-result-object p1

    .line 104
    invoke-virtual {p0, p1, v5, v4}, Ljso;->m(Ljrz;II)V

    .line 105
    .line 106
    .line 107
    :goto_0
    iget-object p0, p0, Ljso;->k:Lqhw;

    .line 108
    .line 109
    sget-object p1, Lgyn;->i:Lgyn;

    .line 110
    .line 111
    sget-object v2, Lxqp;->a:Lxqp;

    .line 112
    .line 113
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 114
    .line 115
    .line 116
    move-result-object v2

    .line 117
    invoke-virtual {v2}, Laawz;->O()V

    .line 118
    .line 119
    .line 120
    iget-object v5, v2, Laawz;->b:Laaxe;

    .line 121
    .line 122
    check-cast v5, Lxqp;

    .line 123
    .line 124
    iput v3, v5, Lxqp;->c:I

    .line 125
    .line 126
    iget v6, v5, Lxqp;->b:I

    .line 127
    .line 128
    const/4 v7, 0x1

    .line 129
    or-int/2addr v6, v7

    .line 130
    iput v6, v5, Lxqp;->b:I

    .line 131
    .line 132
    sget-object v5, Lxqo;->g:Lxqo;

    .line 133
    .line 134
    invoke-virtual {v2}, Laawz;->O()V

    .line 135
    .line 136
    .line 137
    iget-object v6, v2, Laawz;->b:Laaxe;

    .line 138
    .line 139
    check-cast v6, Lxqp;

    .line 140
    .line 141
    iget v5, v5, Lxqo;->w:I

    .line 142
    .line 143
    iput v5, v6, Lxqp;->d:I

    .line 144
    .line 145
    iget v5, v6, Lxqp;->b:I

    .line 146
    .line 147
    or-int/2addr v5, v4

    .line 148
    iput v5, v6, Lxqp;->b:I

    .line 149
    .line 150
    sget-object v5, Lxqt;->a:Lxqt;

    .line 151
    .line 152
    invoke-virtual {v5}, Laaxe;->n()Laawz;

    .line 153
    .line 154
    .line 155
    move-result-object v5

    .line 156
    if-ne v7, p2, :cond_2

    .line 157
    .line 158
    move v3, v4

    .line 159
    :cond_2
    invoke-virtual {v5}, Laawz;->O()V

    .line 160
    .line 161
    .line 162
    iget-object p2, v5, Laawz;->b:Laaxe;

    .line 163
    .line 164
    check-cast p2, Lxqt;

    .line 165
    .line 166
    add-int/lit8 v3, v3, -0x1

    .line 167
    .line 168
    iput v3, p2, Lxqt;->d:I

    .line 169
    .line 170
    iget v3, p2, Lxqt;->b:I

    .line 171
    .line 172
    or-int/2addr v3, v4

    .line 173
    iput v3, p2, Lxqt;->b:I

    .line 174
    .line 175
    invoke-virtual {v5}, Laawz;->O()V

    .line 176
    .line 177
    .line 178
    iget-object p2, v5, Laawz;->b:Laaxe;

    .line 179
    .line 180
    check-cast p2, Lxqt;

    .line 181
    .line 182
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 183
    .line 184
    .line 185
    iget v3, p2, Lxqt;->b:I

    .line 186
    .line 187
    or-int/2addr v3, v7

    .line 188
    iput v3, p2, Lxqt;->b:I

    .line 189
    .line 190
    iput-object v1, p2, Lxqt;->c:Ljava/lang/String;

    .line 191
    .line 192
    invoke-virtual {v5}, Laawz;->J()Laaxe;

    .line 193
    .line 194
    .line 195
    move-result-object p2

    .line 196
    check-cast p2, Lxqt;

    .line 197
    .line 198
    invoke-virtual {v2}, Laawz;->O()V

    .line 199
    .line 200
    .line 201
    iget-object v1, v2, Laawz;->b:Laaxe;

    .line 202
    .line 203
    check-cast v1, Lxqp;

    .line 204
    .line 205
    invoke-static {p2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 206
    .line 207
    .line 208
    iput-object p2, v1, Lxqp;->k:Lxqt;

    .line 209
    .line 210
    iget p2, v1, Lxqp;->b:I

    .line 211
    .line 212
    or-int/lit16 p2, p2, 0x200

    .line 213
    .line 214
    iput p2, v1, Lxqp;->b:I

    .line 215
    .line 216
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 217
    .line 218
    .line 219
    move-result-object p2

    .line 220
    new-array v1, v7, [Ljava/lang/Object;

    .line 221
    .line 222
    aput-object p2, v1, v0

    .line 223
    .line 224
    invoke-interface {p0, p1, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 225
    .line 226
    .line 227
    return-void
.end method

.method public final h()V
    .locals 1

    .line 1
    iget-boolean v0, p0, Ljso;->v:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    const/4 v0, 0x0

    .line 6
    iput-boolean v0, p0, Ljso;->v:Z

    .line 7
    .line 8
    const/4 v0, -0x1

    .line 9
    iput v0, p0, Ljso;->F:I

    .line 10
    .line 11
    :cond_0
    return-void
.end method

.method public final hl(Landroid/view/View;II)V
    .locals 3

    .line 1
    iget-object v0, p0, Ljso;->o:Ljsn;

    .line 2
    .line 3
    sget-object v1, Ljsn;->e:Ljsn;

    .line 4
    .line 5
    if-ne v0, v1, :cond_0

    .line 6
    .line 7
    if-lez p2, :cond_0

    .line 8
    .line 9
    invoke-virtual {p0}, Ljso;->h()V

    .line 10
    .line 11
    .line 12
    sget-object v0, Ljsn;->d:Ljsn;

    .line 13
    .line 14
    invoke-virtual {p0, v0}, Ljso;->i(Ljsn;)V

    .line 15
    .line 16
    .line 17
    :cond_0
    iget-object v0, p0, Ljso;->o:Ljsn;

    .line 18
    .line 19
    sget-object v2, Ljsn;->d:Ljsn;

    .line 20
    .line 21
    if-ne v0, v2, :cond_1

    .line 22
    .line 23
    if-nez p2, :cond_1

    .line 24
    .line 25
    invoke-virtual {p0, v1}, Ljso;->i(Ljsn;)V

    .line 26
    .line 27
    .line 28
    :cond_1
    iget-object v0, p0, Ljso;->o:Ljsn;

    .line 29
    .line 30
    if-eq v0, v1, :cond_2

    .line 31
    .line 32
    invoke-static {p1}, Ljso;->e(Landroid/view/View;)Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 33
    .line 34
    .line 35
    move-result-object p1

    .line 36
    const/4 v0, 0x0

    .line 37
    invoke-virtual {p1, v0}, Landroid/support/v7/widget/RecyclerView;->ad(I)V

    .line 38
    .line 39
    .line 40
    :cond_2
    iget-object p1, p0, Ljso;->o:Ljsn;

    .line 41
    .line 42
    const/4 v0, 0x3

    .line 43
    if-eq p1, v2, :cond_3

    .line 44
    .line 45
    if-eq p1, v1, :cond_3

    .line 46
    .line 47
    sget-object v1, Ljsn;->f:Ljsn;

    .line 48
    .line 49
    if-ne p1, v1, :cond_4

    .line 50
    .line 51
    if-eq p3, v0, :cond_4

    .line 52
    .line 53
    invoke-virtual {p0, p2, p3}, Ljso;->n(II)V

    .line 54
    .line 55
    .line 56
    goto :goto_0

    .line 57
    :cond_3
    sget-object p1, Ljrx;->a:Lxhg;

    .line 58
    .line 59
    add-int/lit8 p2, p2, 0x1

    .line 60
    .line 61
    iget-object p1, p0, Ljso;->g:Ljrx;

    .line 62
    .line 63
    invoke-virtual {p1, p2}, Ljrx;->ab(I)V

    .line 64
    .line 65
    .line 66
    invoke-virtual {p1, p2}, Ljrx;->af(I)V

    .line 67
    .line 68
    .line 69
    if-eq p3, v0, :cond_4

    .line 70
    .line 71
    const/4 v0, 0x2

    .line 72
    if-eq p3, v0, :cond_4

    .line 73
    .line 74
    invoke-virtual {p1, p2}, Ljrx;->h(I)Ljrz;

    .line 75
    .line 76
    .line 77
    move-result-object p1

    .line 78
    invoke-virtual {p0, p1, p2, p3}, Ljso;->m(Ljrz;II)V

    .line 79
    .line 80
    .line 81
    :cond_4
    :goto_0
    return-void
.end method

.method public final i(Ljsn;)V
    .locals 12

    .line 1
    iget-object v0, p0, Ljso;->o:Ljsn;

    .line 2
    .line 3
    if-eq v0, p1, :cond_5

    .line 4
    .line 5
    iput-object p1, p0, Ljso;->o:Ljsn;

    .line 6
    .line 7
    sget-object v0, Ljsn;->e:Ljsn;

    .line 8
    .line 9
    if-ne p1, v0, :cond_0

    .line 10
    .line 11
    iget-object v0, p0, Ljso;->g:Ljrx;

    .line 12
    .line 13
    invoke-virtual {v0}, Ljrx;->e()I

    .line 14
    .line 15
    .line 16
    move-result v0

    .line 17
    iput v0, p0, Ljso;->F:I

    .line 18
    .line 19
    :cond_0
    sget-object v0, Ljsn;->f:Ljsn;

    .line 20
    .line 21
    const/4 v1, 0x1

    .line 22
    const/4 v2, 0x0

    .line 23
    if-ne p1, v0, :cond_1

    .line 24
    .line 25
    move p1, v1

    .line 26
    goto :goto_0

    .line 27
    :cond_1
    move p1, v2

    .line 28
    :goto_0
    iget-object v0, p0, Ljso;->l:Lpnq;

    .line 29
    .line 30
    invoke-interface {v0}, Lpnq;->ay()Z

    .line 31
    .line 32
    .line 33
    move-result v3

    .line 34
    if-eqz v3, :cond_4

    .line 35
    .line 36
    iget-object v3, p0, Ljso;->b:Landroid/content/Context;

    .line 37
    .line 38
    new-instance v4, Lpvj;

    .line 39
    .line 40
    if-eqz p1, :cond_2

    .line 41
    .line 42
    const v5, 0x7f14043e

    .line 43
    .line 44
    .line 45
    goto :goto_1

    .line 46
    :cond_2
    const v5, 0x7f14043d

    .line 47
    .line 48
    .line 49
    :goto_1
    invoke-virtual {v3, v5}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 50
    .line 51
    .line 52
    move-result-object v5

    .line 53
    if-eqz p1, :cond_3

    .line 54
    .line 55
    sget-object p1, Lpvl;->a:Lpvl;

    .line 56
    .line 57
    new-instance v6, Lpvk;

    .line 58
    .line 59
    invoke-static {v3}, Landroid/view/LayoutInflater;->from(Landroid/content/Context;)Landroid/view/LayoutInflater;

    .line 60
    .line 61
    .line 62
    move-result-object v7

    .line 63
    new-instance v8, Landroid/widget/FrameLayout;

    .line 64
    .line 65
    invoke-direct {v8, v3}, Landroid/widget/FrameLayout;-><init>(Landroid/content/Context;)V

    .line 66
    .line 67
    .line 68
    const v3, 0x7f0e013b

    .line 69
    .line 70
    .line 71
    invoke-virtual {v7, v3, v8, v2}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;Z)Landroid/view/View;

    .line 72
    .line 73
    .line 74
    move-result-object v7

    .line 75
    new-instance v10, Ljnk;

    .line 76
    .line 77
    const/4 v2, 0x5

    .line 78
    invoke-direct {v10, p0, v2}, Ljnk;-><init>(Ljava/lang/Object;I)V

    .line 79
    .line 80
    .line 81
    const/4 v11, 0x0

    .line 82
    const v8, 0x7f140da6

    .line 83
    .line 84
    .line 85
    const v9, 0x7f1404f2

    .line 86
    .line 87
    .line 88
    invoke-direct/range {v6 .. v11}, Lpvk;-><init>(Landroid/view/View;IILjava/lang/Runnable;Ljava/lang/Boolean;)V

    .line 89
    .line 90
    .line 91
    invoke-static {p1, v6}, Lwze;->k(Ljava/lang/Object;Ljava/lang/Object;)Lwze;

    .line 92
    .line 93
    .line 94
    move-result-object p1

    .line 95
    goto :goto_2

    .line 96
    :cond_3
    sget-object p1, Lxei;->b:Lwze;

    .line 97
    .line 98
    :goto_2
    invoke-direct {v4, v5, p1, v1}, Lpvj;-><init>(Ljava/lang/String;Lwze;Z)V

    .line 99
    .line 100
    .line 101
    invoke-interface {v0, v4}, Lpnq;->ao(Lpvj;)V

    .line 102
    .line 103
    .line 104
    :cond_4
    iget-object p0, p0, Ljso;->e:Ljwy;

    .line 105
    .line 106
    invoke-virtual {p0}, Lcqb;->k()V

    .line 107
    .line 108
    .line 109
    :cond_5
    return-void
.end method

.method public final j(Lgol;)V
    .locals 1

    .line 1
    iput-object p1, p0, Ljso;->p:Lgol;

    .line 2
    .line 3
    sget-object p1, Lhbm;->a:Lhbm;

    .line 4
    .line 5
    iput-object p1, p0, Ljso;->q:Lhbm;

    .line 6
    .line 7
    sget-object p1, Lxed;->a:Lwyx;

    .line 8
    .line 9
    iput-object p1, p0, Ljso;->r:Lwyx;

    .line 10
    .line 11
    iget-object p1, p0, Ljso;->j:Lgzy;

    .line 12
    .line 13
    const/4 v0, 0x0

    .line 14
    iput-object v0, p1, Lgzy;->b:Lorn;

    .line 15
    .line 16
    sget-object p1, Ljsn;->c:Ljsn;

    .line 17
    .line 18
    invoke-virtual {p0, p1}, Ljso;->i(Ljsn;)V

    .line 19
    .line 20
    .line 21
    return-void
.end method

.method public final k()V
    .locals 2

    .line 1
    sget-object v0, Lgon;->a:Lgol;

    .line 2
    .line 3
    iput-object v0, p0, Ljso;->p:Lgol;

    .line 4
    .line 5
    sget-object v0, Lhbm;->a:Lhbm;

    .line 6
    .line 7
    iput-object v0, p0, Ljso;->q:Lhbm;

    .line 8
    .line 9
    sget-object v0, Lxed;->a:Lwyx;

    .line 10
    .line 11
    iput-object v0, p0, Ljso;->r:Lwyx;

    .line 12
    .line 13
    iget-object v0, p0, Ljso;->j:Lgzy;

    .line 14
    .line 15
    const/4 v1, 0x0

    .line 16
    iput-object v1, v0, Lgzy;->b:Lorn;

    .line 17
    .line 18
    sget-object v0, Ljsn;->b:Ljsn;

    .line 19
    .line 20
    invoke-virtual {p0, v0}, Ljso;->i(Ljsn;)V

    .line 21
    .line 22
    .line 23
    return-void
.end method

.method public final l(Lhbm;IZ)V
    .locals 7

    .line 1
    sget-object v0, Lgon;->a:Lgol;

    .line 2
    .line 3
    iput-object v0, p0, Ljso;->p:Lgol;

    .line 4
    .line 5
    iput-object p1, p0, Ljso;->q:Lhbm;

    .line 6
    .line 7
    sget-object v0, Lxed;->a:Lwyx;

    .line 8
    .line 9
    iput-object v0, p0, Ljso;->r:Lwyx;

    .line 10
    .line 11
    iget-object v0, p0, Ljso;->j:Lgzy;

    .line 12
    .line 13
    const/4 v1, 0x0

    .line 14
    iput-object v1, v0, Lgzy;->b:Lorn;

    .line 15
    .line 16
    const/4 v0, -0x1

    .line 17
    const/4 v1, 0x1

    .line 18
    if-ne p2, v0, :cond_0

    .line 19
    .line 20
    iget-object p2, p0, Ljso;->A:Lgtt;

    .line 21
    .line 22
    invoke-virtual {p2}, Lgtt;->j()Z

    .line 23
    .line 24
    .line 25
    move-result p2

    .line 26
    xor-int/2addr p2, v1

    .line 27
    iget-object v0, p0, Ljso;->z:Lqzm;

    .line 28
    .line 29
    iget-object v2, p0, Ljso;->q:Lhbm;

    .line 30
    .line 31
    invoke-static {v0, v2, p2}, Ljrx;->d(Lqzm;Lhbm;Z)I

    .line 32
    .line 33
    .line 34
    move-result p2

    .line 35
    :cond_0
    iget-object v0, p0, Ljso;->g:Ljrx;

    .line 36
    .line 37
    invoke-virtual {v0, p1, p2}, Ljrx;->ac(Lhbm;I)V

    .line 38
    .line 39
    .line 40
    invoke-virtual {v0, p2}, Ljrx;->h(I)Ljrz;

    .line 41
    .line 42
    .line 43
    move-result-object p1

    .line 44
    sget-boolean v2, Lmqs;->a:Z

    .line 45
    .line 46
    const/4 v3, 0x2

    .line 47
    if-nez v2, :cond_4

    .line 48
    .line 49
    iget-object v2, p0, Ljso;->l:Lpnq;

    .line 50
    .line 51
    invoke-interface {v2}, Lpnq;->dB()Lmrd;

    .line 52
    .line 53
    .line 54
    move-result-object v2

    .line 55
    invoke-virtual {p1}, Ljrz;->a()Ljry;

    .line 56
    .line 57
    .line 58
    move-result-object v4

    .line 59
    invoke-virtual {v4}, Ljry;->ordinal()I

    .line 60
    .line 61
    .line 62
    move-result v4

    .line 63
    const/4 v5, 0x0

    .line 64
    if-eqz v4, :cond_3

    .line 65
    .line 66
    if-eq v4, v1, :cond_2

    .line 67
    .line 68
    if-eq v4, v3, :cond_1

    .line 69
    .line 70
    const/4 v6, 0x5

    .line 71
    if-ne v4, v6, :cond_4

    .line 72
    .line 73
    invoke-virtual {p1}, Ljrz;->b()Lhbk;

    .line 74
    .line 75
    .line 76
    move-result-object p1

    .line 77
    invoke-static {p1}, Lkvl;->ad(Lhbk;)Ljava/lang/String;

    .line 78
    .line 79
    .line 80
    move-result-object p1

    .line 81
    new-array v4, v1, [Ljava/lang/Object;

    .line 82
    .line 83
    aput-object p1, v4, v5

    .line 84
    .line 85
    const p1, 0x7f140438

    .line 86
    .line 87
    .line 88
    invoke-interface {v2, p1, v4}, Lmrd;->e(I[Ljava/lang/Object;)V

    .line 89
    .line 90
    .line 91
    goto :goto_0

    .line 92
    :cond_1
    const p1, 0x7f140448

    .line 93
    .line 94
    .line 95
    filled-new-array {p1}, [I

    .line 96
    .line 97
    .line 98
    move-result-object p1

    .line 99
    invoke-interface {v2, p1}, Lmrd;->z([I)V

    .line 100
    .line 101
    .line 102
    goto :goto_0

    .line 103
    :cond_2
    const p1, 0x7f140da8

    .line 104
    .line 105
    .line 106
    filled-new-array {p1}, [I

    .line 107
    .line 108
    .line 109
    move-result-object p1

    .line 110
    invoke-interface {v2, p1}, Lmrd;->z([I)V

    .line 111
    .line 112
    .line 113
    goto :goto_0

    .line 114
    :cond_3
    invoke-virtual {p1}, Ljrz;->c()Lhbk;

    .line 115
    .line 116
    .line 117
    move-result-object p1

    .line 118
    invoke-static {p1}, Lkvl;->ad(Lhbk;)Ljava/lang/String;

    .line 119
    .line 120
    .line 121
    move-result-object p1

    .line 122
    new-array v4, v1, [Ljava/lang/Object;

    .line 123
    .line 124
    aput-object p1, v4, v5

    .line 125
    .line 126
    const p1, 0x7f14043b

    .line 127
    .line 128
    .line 129
    invoke-interface {v2, p1, v4}, Lmrd;->e(I[Ljava/lang/Object;)V

    .line 130
    .line 131
    .line 132
    :cond_4
    :goto_0
    if-ne p2, v1, :cond_5

    .line 133
    .line 134
    sget-object p1, Ljsn;->e:Ljsn;

    .line 135
    .line 136
    invoke-virtual {p0, p1}, Ljso;->i(Ljsn;)V

    .line 137
    .line 138
    .line 139
    goto :goto_1

    .line 140
    :cond_5
    sget-object p1, Ljsn;->d:Ljsn;

    .line 141
    .line 142
    invoke-virtual {p0, p1}, Ljso;->i(Ljsn;)V

    .line 143
    .line 144
    .line 145
    :goto_1
    iget-object p1, p0, Ljso;->c:Lcom/google/android/apps/inputmethod/libs/search/widget/CategoryViewPager;

    .line 146
    .line 147
    add-int/lit8 v1, p2, -0x1

    .line 148
    .line 149
    invoke-virtual {p1, v1, p3, v3}, Lcom/google/android/apps/inputmethod/libs/search/widget/CategoryViewPager;->z(IZI)V

    .line 150
    .line 151
    .line 152
    invoke-virtual {v0, p2}, Ljrx;->af(I)V

    .line 153
    .line 154
    .line 155
    invoke-virtual {v0, p2}, Ljrx;->h(I)Ljrz;

    .line 156
    .line 157
    .line 158
    move-result-object p1

    .line 159
    invoke-virtual {p0, p1, p2, v3}, Ljso;->m(Ljrz;II)V

    .line 160
    .line 161
    .line 162
    return-void
.end method

.method public final m(Ljrz;II)V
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
    invoke-static {p1}, Ljso;->q(Lhbk;)Ljava/lang/String;

    .line 34
    .line 35
    .line 36
    move-result-object p1

    .line 37
    iget-object v1, p0, Ljso;->k:Lqhw;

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
    iget-object p1, p0, Ljso;->q:Lhbm;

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
    iget-object p1, p0, Ljso;->k:Lqhw;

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
    iget-object p1, p0, Ljso;->z:Lqzm;

    .line 182
    .line 183
    const-string v0, "pref_key_last_sticker_pack_key"

    .line 184
    .line 185
    invoke-virtual {p1, v0, v2}, Lcgm;->i(Ljava/lang/String;Ljava/lang/String;)V

    .line 186
    .line 187
    .line 188
    sget-object p1, Ljrx;->a:Lxhg;

    .line 189
    .line 190
    add-int/lit8 v3, p2, -0x1

    .line 191
    .line 192
    move-object v0, p0

    .line 193
    move v4, p3

    .line 194
    invoke-direct/range {v0 .. v5}, Ljso;->r(Lxqo;Ljava/lang/String;IILxqk;)V

    .line 195
    .line 196
    .line 197
    :cond_5
    return-void
.end method

.method public final n(II)V
    .locals 6

    .line 1
    iget-object v0, p0, Ljso;->q:Lhbm;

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
    invoke-direct/range {v0 .. v5}, Ljso;->r(Lxqo;Ljava/lang/String;IILxqk;)V

    .line 21
    .line 22
    .line 23
    return-void
.end method

.method public final o(Lozf;I)V
    .locals 12

    .line 1
    sget-object v0, Lxqo;->a:Lxqo;

    .line 2
    .line 3
    iget-object v1, p0, Ljso;->o:Ljsn;

    .line 4
    .line 5
    invoke-virtual {v1}, Ljsn;->ordinal()I

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    const/4 v2, 0x2

    .line 10
    const/4 v3, 0x5

    .line 11
    const/4 v4, 0x3

    .line 12
    if-eq v1, v4, :cond_2

    .line 13
    .line 14
    if-eq v1, v3, :cond_1

    .line 15
    .line 16
    const/4 v3, 0x6

    .line 17
    if-eq v1, v3, :cond_0

    .line 18
    .line 19
    sget-object v1, Ljso;->a:Lxhg;

    .line 20
    .line 21
    invoke-virtual {v1}, Lxgw;->c()Lxhu;

    .line 22
    .line 23
    .line 24
    move-result-object v1

    .line 25
    check-cast v1, Lxhd;

    .line 26
    .line 27
    const/16 v3, 0x45d

    .line 28
    .line 29
    const-string v5, "PagerController.java"

    .line 30
    .line 31
    const-string v6, "com/google/android/apps/inputmethod/libs/search/sticker/PagerController"

    .line 32
    .line 33
    const-string v7, "getCategoryIdAndTabState"

    .line 34
    .line 35
    invoke-interface {v1, v6, v7, v3, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 36
    .line 37
    .line 38
    move-result-object v1

    .line 39
    check-cast v1, Lxhd;

    .line 40
    .line 41
    iget-object v3, p0, Ljso;->o:Ljsn;

    .line 42
    .line 43
    const-string v5, "Unexpected view state in logShare: %s"

    .line 44
    .line 45
    invoke-interface {v1, v5, v3}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 46
    .line 47
    .line 48
    goto :goto_0

    .line 49
    :cond_0
    sget-object v0, Lxqo;->c:Lxqo;

    .line 50
    .line 51
    const-string v1, "MANUAL_SEARCH"

    .line 52
    .line 53
    goto :goto_1

    .line 54
    :cond_1
    iget-object v0, p0, Ljso;->q:Lhbm;

    .line 55
    .line 56
    iget-object v0, v0, Lhbm;->c:Lwyx;

    .line 57
    .line 58
    iget-object v1, p0, Ljso;->c:Lcom/google/android/apps/inputmethod/libs/search/widget/CategoryViewPager;

    .line 59
    .line 60
    invoke-virtual {v1}, Lcql;->a()I

    .line 61
    .line 62
    .line 63
    move-result v1

    .line 64
    invoke-virtual {v0, v1}, Lwyx;->get(I)Ljava/lang/Object;

    .line 65
    .line 66
    .line 67
    move-result-object v0

    .line 68
    check-cast v0, Lhbk;

    .line 69
    .line 70
    iget-object v1, v0, Lhbk;->b:Ljava/lang/String;

    .line 71
    .line 72
    sget-object v0, Lxqo;->f:Lxqo;

    .line 73
    .line 74
    goto :goto_1

    .line 75
    :cond_2
    iget-object v1, p0, Ljso;->g:Ljrx;

    .line 76
    .line 77
    iget v5, v1, Ljrx;->p:I

    .line 78
    .line 79
    invoke-virtual {v1, v5}, Ljrx;->h(I)Ljrz;

    .line 80
    .line 81
    .line 82
    move-result-object v1

    .line 83
    invoke-virtual {v1}, Ljrz;->a()Ljry;

    .line 84
    .line 85
    .line 86
    move-result-object v5

    .line 87
    invoke-virtual {v5}, Ljry;->ordinal()I

    .line 88
    .line 89
    .line 90
    move-result v5

    .line 91
    if-eqz v5, :cond_5

    .line 92
    .line 93
    if-eq v5, v2, :cond_4

    .line 94
    .line 95
    if-eq v5, v3, :cond_3

    .line 96
    .line 97
    :goto_0
    const-string v1, "UNKNOWN"

    .line 98
    .line 99
    goto :goto_1

    .line 100
    :cond_3
    invoke-virtual {v1}, Ljrz;->b()Lhbk;

    .line 101
    .line 102
    .line 103
    move-result-object v0

    .line 104
    invoke-static {v0}, Ljso;->q(Lhbk;)Ljava/lang/String;

    .line 105
    .line 106
    .line 107
    move-result-object v1

    .line 108
    sget-object v0, Lxqo;->g:Lxqo;

    .line 109
    .line 110
    goto :goto_1

    .line 111
    :cond_4
    sget-object v0, Lxqo;->e:Lxqo;

    .line 112
    .line 113
    const-string v1, "RECENTS"

    .line 114
    .line 115
    goto :goto_1

    .line 116
    :cond_5
    invoke-virtual {v1}, Ljrz;->c()Lhbk;

    .line 117
    .line 118
    .line 119
    move-result-object v0

    .line 120
    iget-object v1, v0, Lhbk;->b:Ljava/lang/String;

    .line 121
    .line 122
    sget-object v0, Lxqo;->b:Lxqo;

    .line 123
    .line 124
    :goto_1
    new-instance v8, Ljsm;

    .line 125
    .line 126
    invoke-direct {v8, v1, v0}, Ljsm;-><init>(Ljava/lang/String;Lxqo;)V

    .line 127
    .line 128
    .line 129
    iget-object v9, p0, Ljso;->t:Ljava/lang/String;

    .line 130
    .line 131
    iget-object v10, p0, Ljso;->u:Lojw;

    .line 132
    .line 133
    iget-object v0, p0, Ljso;->x:Lnyp;

    .line 134
    .line 135
    invoke-virtual {v0, p1}, Lnyp;->d(Lozf;)V

    .line 136
    .line 137
    .line 138
    iget-object v0, p0, Ljso;->C:Lgto;

    .line 139
    .line 140
    invoke-static {}, Lgtk;->a()Lgtj;

    .line 141
    .line 142
    .line 143
    move-result-object v1

    .line 144
    invoke-virtual {v1, p1}, Lgtj;->f(Lozf;)V

    .line 145
    .line 146
    .line 147
    invoke-virtual {v1, p2}, Lgtj;->h(I)V

    .line 148
    .line 149
    .line 150
    iget-object p2, p0, Ljso;->f:Lgzw;

    .line 151
    .line 152
    invoke-interface {p2}, Lgzw;->k()Landroid/view/inputmethod/EditorInfo;

    .line 153
    .line 154
    .line 155
    move-result-object v3

    .line 156
    invoke-virtual {v1, v3}, Lgtj;->d(Landroid/view/inputmethod/EditorInfo;)V

    .line 157
    .line 158
    .line 159
    iget-object v3, p0, Ljso;->A:Lgtt;

    .line 160
    .line 161
    invoke-virtual {v1, v3}, Lgtj;->i(Lgtt;)V

    .line 162
    .line 163
    .line 164
    invoke-static {p2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 165
    .line 166
    .line 167
    new-instance v3, Ljsg;

    .line 168
    .line 169
    invoke-direct {v3, p2, v2}, Ljsg;-><init>(Ljava/lang/Object;I)V

    .line 170
    .line 171
    .line 172
    invoke-virtual {v1, v3}, Lgtj;->k(Lwsj;)V

    .line 173
    .line 174
    .line 175
    const p2, 0x7f14043d

    .line 176
    .line 177
    .line 178
    invoke-virtual {v1, p2}, Lgtj;->c(I)V

    .line 179
    .line 180
    .line 181
    iget-object p2, p0, Ljso;->l:Lpnq;

    .line 182
    .line 183
    invoke-static {p2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 184
    .line 185
    .line 186
    new-instance v2, Ljpy;

    .line 187
    .line 188
    invoke-direct {v2, p2, v4}, Ljpy;-><init>(Ljava/lang/Object;I)V

    .line 189
    .line 190
    .line 191
    iput-object v2, v1, Lgtj;->c:Ljava/util/function/Consumer;

    .line 192
    .line 193
    invoke-virtual {v1}, Lgtj;->a()Lgtk;

    .line 194
    .line 195
    .line 196
    move-result-object p2

    .line 197
    invoke-virtual {v0, p2}, Lgto;->a(Lgtk;)Lorm;

    .line 198
    .line 199
    .line 200
    move-result-object p2

    .line 201
    new-instance v0, Lorv;

    .line 202
    .line 203
    invoke-direct {v0}, Lorv;-><init>()V

    .line 204
    .line 205
    .line 206
    new-instance v5, Ljsk;

    .line 207
    .line 208
    const/4 v11, 0x0

    .line 209
    move-object v6, p0

    .line 210
    move-object v7, p1

    .line 211
    invoke-direct/range {v5 .. v11}, Ljsk;-><init>(Ljava/lang/Object;Lozf;Ldtk;Ljava/lang/String;Lojw;I)V

    .line 212
    .line 213
    .line 214
    invoke-virtual {v0, v5}, Lorv;->d(Ljava/util/function/Consumer;)V

    .line 215
    .line 216
    .line 217
    sget-object p0, Lnqi;->b:Lnqi;

    .line 218
    .line 219
    iput-object p0, v0, Lorv;->a:Ljava/util/concurrent/Executor;

    .line 220
    .line 221
    invoke-virtual {v0}, Lorv;->a()Lorh;

    .line 222
    .line 223
    .line 224
    move-result-object p0

    .line 225
    invoke-virtual {p2, p0}, Lorm;->E(Lorh;)V

    .line 226
    .line 227
    .line 228
    return-void
.end method
