.class public final Lmyl;
.super Lojv;
.source "PG"

# interfaces
.implements Lmuq;
.implements Lokk;
.implements Lojl;
.implements Lpvv;
.implements Lpns;
.implements Lmye;
.implements Lmzd;


# static fields
.field public static final a:Lxhg;

.field private static final s:Lj$/time/Duration;


# instance fields
.field private final A:Lmtr;

.field private final B:Lmtr;

.field private final C:Lmtr;

.field private final D:Ltkh;

.field public b:Lpgl;

.field public final c:Lmzl;

.field public final d:Lmwz;

.field public e:Lqpd;

.field public final f:Landroid/util/SparseArray;

.field public final g:Landroid/util/SparseArray;

.field public h:Z

.field public i:Lpvx;

.field public final j:[Landroid/view/View;

.field public k:Ljava/lang/Runnable;

.field public l:Ljava/lang/Runnable;

.field public m:Ljava/lang/Runnable;

.field public n:Lcom/google/android/libraries/inputmethod/accesspoint/impl/AccessPointKeyboard;

.field public o:Z

.field public p:Lqgf;

.field public final q:Lmyp;

.field public final r:Lmyf;

.field private final t:Lpoe;

.field private final u:Landroid/view/accessibility/AccessibilityManager$TouchExplorationStateChangeListener;

.field private final v:Lmtt;

.field private final w:Lmvk;

.field private final x:Lsfv;

.field private y:Z

.field private z:Lpoa;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-wide/16 v0, 0x96

    .line 2
    .line 3
    invoke-static {v0, v1}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lmyl;->s:Lj$/time/Duration;

    .line 8
    .line 9
    const-string v0, "com/google/android/libraries/inputmethod/accesspoint/impl/AccessPointsManager"

    .line 10
    .line 11
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    sput-object v0, Lmyl;->a:Lxhg;

    .line 16
    .line 17
    return-void
.end method

.method public constructor <init>(Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;)V
    .locals 4

    .line 1
    invoke-direct {p0}, Lojv;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lmtr;

    .line 5
    .line 6
    const/4 v1, 0x2

    .line 7
    invoke-direct {v0, p0, v1}, Lmtr;-><init>(Lmyl;I)V

    .line 8
    .line 9
    .line 10
    iput-object v0, p0, Lmyl;->A:Lmtr;

    .line 11
    .line 12
    new-instance v0, Lmtr;

    .line 13
    .line 14
    const/4 v1, 0x4

    .line 15
    const/4 v2, 0x0

    .line 16
    invoke-direct {v0, p0, v1, v2}, Lmtr;-><init>(Lmyl;I[C)V

    .line 17
    .line 18
    .line 19
    iput-object v0, p0, Lmyl;->B:Lmtr;

    .line 20
    .line 21
    new-instance v0, Lmtr;

    .line 22
    .line 23
    const/4 v1, 0x3

    .line 24
    invoke-direct {v0, p0, v1, v2}, Lmtr;-><init>(Lmyl;I[B)V

    .line 25
    .line 26
    .line 27
    iput-object v0, p0, Lmyl;->C:Lmtr;

    .line 28
    .line 29
    new-instance v0, Lmyi;

    .line 30
    .line 31
    invoke-direct {v0, p0}, Lmyi;-><init>(Lmyl;)V

    .line 32
    .line 33
    .line 34
    iput-object v0, p0, Lmyl;->t:Lpoe;

    .line 35
    .line 36
    new-instance v0, Lptn;

    .line 37
    .line 38
    const/4 v1, 0x1

    .line 39
    invoke-direct {v0, p0, v1}, Lptn;-><init>(Ljava/lang/Object;I)V

    .line 40
    .line 41
    .line 42
    iput-object v0, p0, Lmyl;->u:Landroid/view/accessibility/AccessibilityManager$TouchExplorationStateChangeListener;

    .line 43
    .line 44
    new-instance v0, Lmyj;

    .line 45
    .line 46
    invoke-direct {v0, p0}, Lmyj;-><init>(Lmyl;)V

    .line 47
    .line 48
    .line 49
    iput-object v0, p0, Lmyl;->v:Lmtt;

    .line 50
    .line 51
    new-instance v0, Landroid/util/SparseArray;

    .line 52
    .line 53
    invoke-direct {v0}, Landroid/util/SparseArray;-><init>()V

    .line 54
    .line 55
    .line 56
    iput-object v0, p0, Lmyl;->f:Landroid/util/SparseArray;

    .line 57
    .line 58
    new-instance v0, Landroid/util/SparseArray;

    .line 59
    .line 60
    invoke-direct {v0}, Landroid/util/SparseArray;-><init>()V

    .line 61
    .line 62
    .line 63
    iput-object v0, p0, Lmyl;->g:Landroid/util/SparseArray;

    .line 64
    .line 65
    invoke-static {}, Lqgi;->values()[Lqgi;

    .line 66
    .line 67
    .line 68
    move-result-object v0

    .line 69
    array-length v0, v0

    .line 70
    new-array v0, v0, [Landroid/view/View;

    .line 71
    .line 72
    iput-object v0, p0, Lmyl;->j:[Landroid/view/View;

    .line 73
    .line 74
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 75
    .line 76
    .line 77
    move-result-object v0

    .line 78
    new-instance v1, Lmzl;

    .line 79
    .line 80
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getMetrics()Lqhw;

    .line 81
    .line 82
    .line 83
    move-result-object p1

    .line 84
    invoke-direct {v1, p1}, Lmzl;-><init>(Lqhw;)V

    .line 85
    .line 86
    .line 87
    iput-object v1, p0, Lmyl;->c:Lmzl;

    .line 88
    .line 89
    new-instance p1, Lmyf;

    .line 90
    .line 91
    invoke-direct {p1, v0, v1}, Lmyf;-><init>(Landroid/content/Context;Lmzl;)V

    .line 92
    .line 93
    .line 94
    iput-object p1, p0, Lmyl;->r:Lmyf;

    .line 95
    .line 96
    new-instance p1, Lmyp;

    .line 97
    .line 98
    invoke-direct {p1, v0}, Lmyp;-><init>(Landroid/content/Context;)V

    .line 99
    .line 100
    .line 101
    iput-object p1, p0, Lmyl;->q:Lmyp;

    .line 102
    .line 103
    new-instance p1, Ltkh;

    .line 104
    .line 105
    invoke-direct {p1}, Ltkh;-><init>()V

    .line 106
    .line 107
    .line 108
    iput-object p1, p0, Lmyl;->D:Ltkh;

    .line 109
    .line 110
    new-instance p1, Lmwz;

    .line 111
    .line 112
    new-instance v1, Lipx;

    .line 113
    .line 114
    const/16 v3, 0x8

    .line 115
    .line 116
    invoke-direct {v1, p0, v3}, Lipx;-><init>(Ljava/lang/Object;I)V

    .line 117
    .line 118
    .line 119
    new-instance v3, Lsqe;

    .line 120
    .line 121
    invoke-direct {v3, p0}, Lsqe;-><init>(Lmyl;)V

    .line 122
    .line 123
    .line 124
    invoke-direct {p1, v1, v3}, Lmwz;-><init>(Ljava/util/function/Supplier;Lsqe;)V

    .line 125
    .line 126
    .line 127
    iput-object p1, p0, Lmyl;->d:Lmwz;

    .line 128
    .line 129
    new-instance p1, Lmvk;

    .line 130
    .line 131
    invoke-direct {p1, v0}, Lmvk;-><init>(Landroid/content/Context;)V

    .line 132
    .line 133
    .line 134
    iput-object p1, p0, Lmyl;->w:Lmvk;

    .line 135
    .line 136
    iput-object v2, p0, Lmyl;->x:Lsfv;

    .line 137
    .line 138
    return-void
.end method

.method private final P(ILmul;)V
    .locals 1

    .line 1
    iget-object v0, p0, Lmyl;->f:Landroid/util/SparseArray;

    .line 2
    .line 3
    invoke-virtual {v0, p1, p2}, Landroid/util/SparseArray;->put(ILjava/lang/Object;)V

    .line 4
    .line 5
    .line 6
    invoke-interface {p2, p0}, Lmul;->k(Lmuk;)V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method private final Q()V
    .locals 2

    .line 1
    iget-object v0, p0, Lmyl;->m:Ljava/lang/Runnable;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-static {}, Lvmf;->a()Landroid/os/Handler;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    invoke-virtual {v1, v0}, Landroid/os/Handler;->removeCallbacks(Ljava/lang/Runnable;)V

    .line 10
    .line 11
    .line 12
    const/4 v0, 0x0

    .line 13
    iput-object v0, p0, Lmyl;->m:Ljava/lang/Runnable;

    .line 14
    .line 15
    :cond_0
    return-void
.end method

.method private final R()V
    .locals 2

    .line 1
    iget-object v0, p0, Lmyl;->k:Ljava/lang/Runnable;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-static {}, Lvmf;->a()Landroid/os/Handler;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    invoke-virtual {v1, v0}, Landroid/os/Handler;->removeCallbacks(Ljava/lang/Runnable;)V

    .line 10
    .line 11
    .line 12
    const/4 v0, 0x0

    .line 13
    iput-object v0, p0, Lmyl;->k:Ljava/lang/Runnable;

    .line 14
    .line 15
    :cond_0
    return-void
.end method

.method private final S()V
    .locals 1

    .line 1
    iget-object v0, p0, Lmyl;->b:Lpgl;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0}, Lpgl;->j()V

    .line 6
    .line 7
    .line 8
    const/4 v0, 0x0

    .line 9
    iput-object v0, p0, Lmyl;->b:Lpgl;

    .line 10
    .line 11
    :cond_0
    return-void
.end method

.method private final T(Z)V
    .locals 4

    .line 1
    iget-object p0, p0, Lmyl;->f:Landroid/util/SparseArray;

    .line 2
    .line 3
    invoke-virtual {p0}, Landroid/util/SparseArray;->size()I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    const/4 v1, 0x0

    .line 8
    :goto_0
    if-ge v1, v0, :cond_1

    .line 9
    .line 10
    invoke-virtual {p0, v1}, Landroid/util/SparseArray;->valueAt(I)Ljava/lang/Object;

    .line 11
    .line 12
    .line 13
    move-result-object v2

    .line 14
    check-cast v2, Lmul;

    .line 15
    .line 16
    instance-of v3, v2, Lmur;

    .line 17
    .line 18
    if-eqz v3, :cond_0

    .line 19
    .line 20
    check-cast v2, Lmur;

    .line 21
    .line 22
    invoke-interface {v2, p1}, Lmur;->q(Z)V

    .line 23
    .line 24
    .line 25
    :cond_0
    add-int/lit8 v1, v1, 0x1

    .line 26
    .line 27
    goto :goto_0

    .line 28
    :cond_1
    return-void
.end method

.method private final U()Z
    .locals 0

    .line 1
    invoke-virtual {p0}, Lmyl;->f()Lmrd;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-interface {p0}, Lmrd;->v()Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    if-nez p0, :cond_0

    .line 10
    .line 11
    invoke-static {}, Lmtu;->e()Z

    .line 12
    .line 13
    .line 14
    move-result p0

    .line 15
    if-nez p0, :cond_0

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

.method private final V(ZZLpvy;)Z
    .locals 7

    .line 1
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-virtual {p0}, Loki;->A()Lpvz;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    sget-object v1, Lqgi;->a:Lqgi;

    .line 10
    .line 11
    const v2, 0x7f0b008f

    .line 12
    .line 13
    .line 14
    const/4 v5, 0x1

    .line 15
    move v3, p1

    .line 16
    move v6, p2

    .line 17
    move-object v4, p3

    .line 18
    invoke-interface/range {v0 .. v6}, Lpvz;->p(Lqgi;IZLpvy;ZZ)Z

    .line 19
    .line 20
    .line 21
    move-result p0

    .line 22
    return p0
.end method


# virtual methods
.method public final A(Lmvd;Lcom/google/android/libraries/inputmethod/metadata/ActionDef;JLjava/lang/Object;)V
    .locals 0

    .line 1
    iget-object p1, p1, Lmvd;->b:Ljava/lang/String;

    .line 2
    .line 3
    iget-object p1, p2, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->c:Lqdz;

    .line 4
    .line 5
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    invoke-virtual {p2}, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->b()Lqey;

    .line 10
    .line 11
    .line 12
    move-result-object p1

    .line 13
    invoke-static {p1}, Lojj;->d(Lqey;)Lojj;

    .line 14
    .line 15
    .line 16
    move-result-object p1

    .line 17
    iput-wide p3, p1, Lojj;->j:J

    .line 18
    .line 19
    iput-object p5, p1, Lojj;->l:Ljava/lang/Object;

    .line 20
    .line 21
    invoke-virtual {p0, p1}, Loki;->O(Lojj;)V

    .line 22
    .line 23
    .line 24
    return-void
.end method

.method public final B(ZZLpvy;Z)V
    .locals 4

    .line 1
    invoke-direct {p0}, Lmyl;->Q()V

    .line 2
    .line 3
    .line 4
    iget-boolean v0, p0, Lmyl;->y:Z

    .line 5
    .line 6
    if-eqz v0, :cond_2

    .line 7
    .line 8
    iget-object p0, p0, Lmyl;->r:Lmyf;

    .line 9
    .line 10
    iget-boolean v0, p0, Lmyf;->n:Z

    .line 11
    .line 12
    iget-object v1, p0, Lmyf;->j:Lmuo;

    .line 13
    .line 14
    if-eqz v1, :cond_2

    .line 15
    .line 16
    sget-object v1, Lpvy;->a:Lpvy;

    .line 17
    .line 18
    const/4 v2, 0x0

    .line 19
    const/4 v3, 0x1

    .line 20
    if-ne p3, v1, :cond_0

    .line 21
    .line 22
    move v1, v3

    .line 23
    goto :goto_0

    .line 24
    :cond_0
    move v1, v2

    .line 25
    :goto_0
    iput-boolean v1, p0, Lmyf;->p:Z

    .line 26
    .line 27
    invoke-virtual {p0}, Lmyf;->u()Lmye;

    .line 28
    .line 29
    .line 30
    move-result-object v1

    .line 31
    check-cast v1, Lmyl;

    .line 32
    .line 33
    invoke-direct {v1, p1, p2, p3}, Lmyl;->V(ZZLpvy;)Z

    .line 34
    .line 35
    .line 36
    move-result p1

    .line 37
    iput-boolean p1, p0, Lmyf;->n:Z

    .line 38
    .line 39
    if-nez v0, :cond_2

    .line 40
    .line 41
    if-eqz p1, :cond_2

    .line 42
    .line 43
    iget-object p1, p0, Lmyf;->g:Lmxq;

    .line 44
    .line 45
    iget-object p1, p1, Lmxq;->d:Lmwr;

    .line 46
    .line 47
    invoke-virtual {p1, p4}, Lmwr;->g(Z)V

    .line 48
    .line 49
    .line 50
    invoke-virtual {p0}, Lmyf;->w()Ljava/util/List;

    .line 51
    .line 52
    .line 53
    move-result-object p1

    .line 54
    invoke-virtual {p0, p1}, Lmyf;->E(Ljava/util/List;)V

    .line 55
    .line 56
    .line 57
    invoke-virtual {p0}, Lmyf;->u()Lmye;

    .line 58
    .line 59
    .line 60
    move-result-object p1

    .line 61
    invoke-static {v3, p4}, Lmvm;->a(ZZ)V

    .line 62
    .line 63
    .line 64
    check-cast p1, Lmyl;

    .line 65
    .line 66
    iget-object p1, p1, Lmyl;->c:Lmzl;

    .line 67
    .line 68
    iget-object p1, p1, Lmzl;->a:Lqhw;

    .line 69
    .line 70
    sget-object p2, Lmzm;->c:Lmzm;

    .line 71
    .line 72
    new-instance p3, Lmzo;

    .line 73
    .line 74
    invoke-direct {p3}, Ljava/lang/Object;-><init>()V

    .line 75
    .line 76
    .line 77
    xor-int/lit8 v0, p4, 0x1

    .line 78
    .line 79
    invoke-virtual {p3, v0}, Lmzo;->c(Z)V

    .line 80
    .line 81
    .line 82
    invoke-static {}, Lmzl;->b()Z

    .line 83
    .line 84
    .line 85
    move-result v0

    .line 86
    invoke-virtual {p3, v0}, Lmzo;->b(Z)V

    .line 87
    .line 88
    .line 89
    invoke-virtual {p3}, Lmzo;->a()Lmzp;

    .line 90
    .line 91
    .line 92
    move-result-object p3

    .line 93
    new-array v0, v3, [Ljava/lang/Object;

    .line 94
    .line 95
    aput-object p3, v0, v2

    .line 96
    .line 97
    invoke-interface {p1, p2, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 98
    .line 99
    .line 100
    if-nez p4, :cond_1

    .line 101
    .line 102
    iget-boolean p1, p0, Lmyf;->s:Z

    .line 103
    .line 104
    if-eqz p1, :cond_2

    .line 105
    .line 106
    :cond_1
    iget-object p1, p0, Lmyf;->f:Lmzl;

    .line 107
    .line 108
    iget-object p2, p0, Lmyf;->i:Lwyx;

    .line 109
    .line 110
    invoke-virtual {p0, p2}, Lmyf;->v(Ljava/util/List;)Lwyx;

    .line 111
    .line 112
    .line 113
    move-result-object p2

    .line 114
    new-array p3, v3, [Ljava/lang/Object;

    .line 115
    .line 116
    aput-object p2, p3, v2

    .line 117
    .line 118
    iget-object p1, p1, Lmzl;->a:Lqhw;

    .line 119
    .line 120
    sget-object p2, Lmzm;->i:Lmzm;

    .line 121
    .line 122
    invoke-interface {p1, p2, p3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 123
    .line 124
    .line 125
    if-nez p4, :cond_2

    .line 126
    .line 127
    iget-boolean p1, p0, Lmyf;->s:Z

    .line 128
    .line 129
    if-eqz p1, :cond_2

    .line 130
    .line 131
    iput-boolean v2, p0, Lmyf;->s:Z

    .line 132
    .line 133
    :cond_2
    return-void
.end method

.method public final C()V
    .locals 5

    .line 1
    iget-boolean v0, p0, Lmyl;->y:Z

    .line 2
    .line 3
    sget-object v1, Lqgi;->a:Lqgi;

    .line 4
    .line 5
    invoke-virtual {v1}, Lqgi;->ordinal()I

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    iget-object v2, p0, Lmyl;->j:[Landroid/view/View;

    .line 10
    .line 11
    aget-object v1, v2, v1

    .line 12
    .line 13
    const/4 v2, 0x0

    .line 14
    if-eqz v1, :cond_1

    .line 15
    .line 16
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 17
    .line 18
    .line 19
    move-result-object v3

    .line 20
    const-class v4, Lmtq;

    .line 21
    .line 22
    invoke-virtual {v3, v4}, Lqpm;->b(Ljava/lang/Class;)Lqpi;

    .line 23
    .line 24
    .line 25
    move-result-object v3

    .line 26
    check-cast v3, Lmtq;

    .line 27
    .line 28
    if-nez v3, :cond_0

    .line 29
    .line 30
    const/4 v3, 0x0

    .line 31
    goto :goto_0

    .line 32
    :cond_0
    invoke-virtual {v3}, Lmtq;->c()Lmsa;

    .line 33
    .line 34
    .line 35
    move-result-object v3

    .line 36
    :goto_0
    invoke-static {v3}, Lmtq;->z(Lmsa;)Z

    .line 37
    .line 38
    .line 39
    move-result v3

    .line 40
    if-eqz v3, :cond_1

    .line 41
    .line 42
    instance-of v3, v1, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 43
    .line 44
    if-eqz v3, :cond_1

    .line 45
    .line 46
    check-cast v1, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 47
    .line 48
    const v3, 0x7f0b008f

    .line 49
    .line 50
    .line 51
    invoke-virtual {v1, v3}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->N(I)Z

    .line 52
    .line 53
    .line 54
    move-result v3

    .line 55
    if-eqz v3, :cond_1

    .line 56
    .line 57
    const v3, 0x7f0b04f8

    .line 58
    .line 59
    .line 60
    invoke-virtual {v1, v3}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->N(I)Z

    .line 61
    .line 62
    .line 63
    move-result v1

    .line 64
    if-eqz v1, :cond_1

    .line 65
    .line 66
    const/4 v1, 0x1

    .line 67
    goto :goto_1

    .line 68
    :cond_1
    move v1, v2

    .line 69
    :goto_1
    iput-boolean v1, p0, Lmyl;->y:Z

    .line 70
    .line 71
    if-eq v0, v1, :cond_3

    .line 72
    .line 73
    iget-object v0, p0, Lmyl;->q:Lmyp;

    .line 74
    .line 75
    iget-object v3, p0, Lmyl;->r:Lmyf;

    .line 76
    .line 77
    iget-boolean v3, v3, Lmyf;->o:Z

    .line 78
    .line 79
    iget-boolean v4, v0, Lmyp;->e:Z

    .line 80
    .line 81
    if-eq v4, v1, :cond_2

    .line 82
    .line 83
    iput-boolean v1, v0, Lmyp;->e:Z

    .line 84
    .line 85
    invoke-virtual {v0, v1, v3}, Lmyp;->b(ZZ)V

    .line 86
    .line 87
    .line 88
    :cond_2
    iget-object v0, p0, Lmyl;->f:Landroid/util/SparseArray;

    .line 89
    .line 90
    invoke-virtual {v0}, Landroid/util/SparseArray;->size()I

    .line 91
    .line 92
    .line 93
    move-result v1

    .line 94
    :goto_2
    if-ge v2, v1, :cond_3

    .line 95
    .line 96
    invoke-virtual {v0, v2}, Landroid/util/SparseArray;->valueAt(I)Ljava/lang/Object;

    .line 97
    .line 98
    .line 99
    move-result-object v3

    .line 100
    check-cast v3, Lmul;

    .line 101
    .line 102
    iget-boolean v4, p0, Lmyl;->y:Z

    .line 103
    .line 104
    invoke-interface {v3, v4}, Lmul;->j(Z)V

    .line 105
    .line 106
    .line 107
    add-int/lit8 v2, v2, 0x1

    .line 108
    .line 109
    goto :goto_2

    .line 110
    :cond_3
    return-void
.end method

.method public final D()V
    .locals 0

    .line 1
    invoke-virtual {p0}, Lmyl;->C()V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0}, Lmyl;->z()V

    .line 5
    .line 6
    .line 7
    return-void
.end method

.method public final E(Lpvy;)V
    .locals 1

    .line 1
    invoke-virtual {p0}, Lmyl;->M()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    iget-boolean v0, p0, Lmyl;->y:Z

    .line 8
    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    const/4 v0, 0x0

    .line 12
    invoke-direct {p0, v0, v0, p1}, Lmyl;->V(ZZLpvy;)Z

    .line 13
    .line 14
    .line 15
    :cond_0
    return-void
.end method

.method public final F(Z)V
    .locals 5

    .line 1
    iget-object v0, p0, Lmyl;->f:Landroid/util/SparseArray;

    .line 2
    .line 3
    invoke-virtual {v0}, Landroid/util/SparseArray;->size()I

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    const/4 v2, 0x0

    .line 8
    :goto_0
    if-ge v2, v1, :cond_1

    .line 9
    .line 10
    invoke-virtual {v0, v2}, Landroid/util/SparseArray;->valueAt(I)Ljava/lang/Object;

    .line 11
    .line 12
    .line 13
    move-result-object v3

    .line 14
    check-cast v3, Lmul;

    .line 15
    .line 16
    instance-of v4, v3, Lmur;

    .line 17
    .line 18
    if-eqz v4, :cond_0

    .line 19
    .line 20
    check-cast v3, Lmur;

    .line 21
    .line 22
    invoke-interface {v3, p1}, Lmur;->o(Z)V

    .line 23
    .line 24
    .line 25
    :cond_0
    add-int/lit8 v2, v2, 0x1

    .line 26
    .line 27
    goto :goto_0

    .line 28
    :cond_1
    iget-object p0, p0, Lmyl;->D:Ltkh;

    .line 29
    .line 30
    if-eqz p0, :cond_3

    .line 31
    .line 32
    iget-boolean v0, p0, Ltkh;->a:Z

    .line 33
    .line 34
    if-eq p1, v0, :cond_3

    .line 35
    .line 36
    iput-boolean p1, p0, Ltkh;->a:Z

    .line 37
    .line 38
    const v0, 0x7f0b04f8

    .line 39
    .line 40
    .line 41
    if-eqz p1, :cond_2

    .line 42
    .line 43
    iget-object p0, p0, Ltkh;->b:Ljava/lang/Object;

    .line 44
    .line 45
    check-cast p0, Lmvd;

    .line 46
    .line 47
    invoke-static {v0, p0}, Lmvp;->a(ILmvd;)V

    .line 48
    .line 49
    .line 50
    goto :goto_1

    .line 51
    :cond_2
    iget-object p0, p0, Ltkh;->b:Ljava/lang/Object;

    .line 52
    .line 53
    check-cast p0, Lmvd;

    .line 54
    .line 55
    iget-object p0, p0, Lmvd;->b:Ljava/lang/String;

    .line 56
    .line 57
    invoke-static {v0, p0}, Lmvr;->a(ILjava/lang/String;)V

    .line 58
    .line 59
    .line 60
    :cond_3
    :goto_1
    return-void
.end method

.method public final synthetic H(Lqge;)Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final I(Ljava/lang/String;Ljava/lang/String;)V
    .locals 3

    .line 1
    iget-object v0, p0, Lmyl;->f:Landroid/util/SparseArray;

    .line 2
    .line 3
    const v1, 0x7f0b04ff

    .line 4
    .line 5
    .line 6
    invoke-virtual {v0, v1}, Landroid/util/SparseArray;->get(I)Ljava/lang/Object;

    .line 7
    .line 8
    .line 9
    move-result-object v0

    .line 10
    check-cast v0, Lmul;

    .line 11
    .line 12
    if-eqz v0, :cond_1

    .line 13
    .line 14
    invoke-interface {v0, p1}, Lmul;->c(Ljava/lang/String;)Lmvd;

    .line 15
    .line 16
    .line 17
    move-result-object p1

    .line 18
    const/4 v1, 0x0

    .line 19
    if-eqz p1, :cond_0

    .line 20
    .line 21
    iget-object v2, p0, Lmyl;->r:Lmyf;

    .line 22
    .line 23
    invoke-virtual {v2, p1, v1}, Lmyf;->g(Lmvd;Z)V

    .line 24
    .line 25
    .line 26
    :cond_0
    iget-object p0, p0, Lmyl;->r:Lmyf;

    .line 27
    .line 28
    invoke-virtual {p0, p2}, Lmyf;->c(Ljava/lang/String;)Lmvd;

    .line 29
    .line 30
    .line 31
    move-result-object p0

    .line 32
    if-eqz p0, :cond_1

    .line 33
    .line 34
    invoke-interface {v0, p0, v1}, Lmul;->g(Lmvd;Z)V

    .line 35
    .line 36
    .line 37
    :cond_1
    return-void
.end method

.method public final J(Landroid/content/Context;Lpnq;Lcom/google/android/libraries/inputmethod/metadata/ImeDef;Lqge;Ljava/lang/String;Lysr;Lpnr;)V
    .locals 2

    .line 1
    move-object v0, p0

    .line 2
    iget-object p0, v0, Lmyl;->z:Lpoa;

    .line 3
    .line 4
    move-object v1, p7

    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    new-instance p7, Lmyg;

    .line 8
    .line 9
    invoke-direct {p7, v0, v1}, Lmyg;-><init>(Lmyl;Lpnr;)V

    .line 10
    .line 11
    .line 12
    invoke-virtual/range {p0 .. p7}, Lpoa;->a(Landroid/content/Context;Lpnq;Lcom/google/android/libraries/inputmethod/metadata/ImeDef;Lqge;Ljava/lang/String;Lysr;Lpnr;)V

    .line 13
    .line 14
    .line 15
    goto :goto_0

    .line 16
    :cond_0
    const/4 p0, 0x0

    .line 17
    invoke-interface {v1, p4, p0, p0}, Lpnr;->a(Lqge;Lpnp;Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;)V

    .line 18
    .line 19
    .line 20
    :goto_0
    return-void
.end method

.method public final synthetic K(Landroid/content/Context;Lpnq;Lcom/google/android/libraries/inputmethod/metadata/ImeDef;Lqge;Ljava/lang/String;Lysr;Lpnr;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final L()V
    .locals 6

    .line 1
    iget-object v0, p0, Lmyl;->f:Landroid/util/SparseArray;

    .line 2
    .line 3
    invoke-direct {p0}, Lmyl;->U()Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    invoke-virtual {v0}, Landroid/util/SparseArray;->size()I

    .line 8
    .line 9
    .line 10
    move-result v2

    .line 11
    const/4 v3, 0x0

    .line 12
    move v4, v3

    .line 13
    :goto_0
    if-ge v4, v2, :cond_0

    .line 14
    .line 15
    invoke-virtual {v0, v4}, Landroid/util/SparseArray;->valueAt(I)Ljava/lang/Object;

    .line 16
    .line 17
    .line 18
    move-result-object v5

    .line 19
    check-cast v5, Lmul;

    .line 20
    .line 21
    invoke-interface {v5, v1}, Lmul;->l(Z)V

    .line 22
    .line 23
    .line 24
    add-int/lit8 v4, v4, 0x1

    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_0
    if-nez v1, :cond_1

    .line 28
    .line 29
    invoke-virtual {p0, v3}, Lmyl;->F(Z)V

    .line 30
    .line 31
    .line 32
    :cond_1
    return-void
.end method

.method public final M()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lmyl;->r:Lmyf;

    .line 2
    .line 3
    iget-boolean p0, p0, Lmyf;->n:Z

    .line 4
    .line 5
    return p0
.end method

.method public final N(Z)V
    .locals 2

    .line 1
    const/4 v0, 0x1

    .line 2
    iput-boolean v0, p0, Lmyl;->h:Z

    .line 3
    .line 4
    iget-boolean v0, p0, Lmyl;->y:Z

    .line 5
    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    invoke-virtual {p0}, Lmyl;->M()Z

    .line 9
    .line 10
    .line 11
    move-result v0

    .line 12
    if-nez v0, :cond_0

    .line 13
    .line 14
    sget-object v0, Lpvy;->a:Lpvy;

    .line 15
    .line 16
    const/4 v1, 0x0

    .line 17
    invoke-virtual {p0, v1, p1, v0, v1}, Lmyl;->B(ZZLpvy;Z)V

    .line 18
    .line 19
    .line 20
    invoke-virtual {p0}, Lmyl;->M()Z

    .line 21
    .line 22
    .line 23
    move-result p1

    .line 24
    iput-boolean p1, p0, Lmyl;->h:Z

    .line 25
    .line 26
    :cond_0
    return-void
.end method

.method public final O()V
    .locals 1

    .line 1
    invoke-virtual {p0}, Lojv;->ag()Landroid/content/Context;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0}, Lojv;->af()Landroid/content/Context;

    .line 8
    .line 9
    .line 10
    :cond_0
    return-void
.end method

.method public final a(Lmvg;)Lwyx;
    .locals 3

    .line 1
    iget-object p0, p0, Lmyl;->f:Landroid/util/SparseArray;

    .line 2
    .line 3
    invoke-virtual {p0}, Landroid/util/SparseArray;->size()I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    const/4 v1, 0x0

    .line 8
    :goto_0
    if-ge v1, v0, :cond_0

    .line 9
    .line 10
    invoke-virtual {p0, v1}, Landroid/util/SparseArray;->valueAt(I)Ljava/lang/Object;

    .line 11
    .line 12
    .line 13
    move-result-object v2

    .line 14
    check-cast v2, Lmul;

    .line 15
    .line 16
    invoke-interface {v2, p1}, Lmul;->e(Lmvg;)Lwyx;

    .line 17
    .line 18
    .line 19
    move-result-object v2

    .line 20
    if-nez v2, :cond_1

    .line 21
    .line 22
    add-int/lit8 v1, v1, 0x1

    .line 23
    .line 24
    goto :goto_0

    .line 25
    :cond_0
    sget-object v2, Lxed;->a:Lwyx;

    .line 26
    .line 27
    :cond_1
    return-object v2
.end method

.method protected final c()V
    .locals 5

    .line 1
    iget-object v0, p0, Lmyl;->l:Ljava/lang/Runnable;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    invoke-static {v0}, Lvmf;->f(Ljava/lang/Runnable;)V

    .line 7
    .line 8
    .line 9
    iput-object v1, p0, Lmyl;->l:Ljava/lang/Runnable;

    .line 10
    .line 11
    :cond_0
    iget-object v0, p0, Lmyl;->d:Lmwz;

    .line 12
    .line 13
    invoke-virtual {v0, v1}, Lmwz;->d(Landroid/view/MotionEvent;)V

    .line 14
    .line 15
    .line 16
    invoke-virtual {p0}, Lmyl;->v()V

    .line 17
    .line 18
    .line 19
    invoke-direct {p0}, Lmyl;->S()V

    .line 20
    .line 21
    .line 22
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 23
    .line 24
    .line 25
    move-result-object v0

    .line 26
    invoke-virtual {v0}, Loki;->A()Lpvz;

    .line 27
    .line 28
    .line 29
    move-result-object v0

    .line 30
    sget-object v2, Lqgi;->a:Lqgi;

    .line 31
    .line 32
    move-object v3, v0

    .line 33
    check-cast v3, Lpwo;

    .line 34
    .line 35
    const v4, 0x7f0b008f

    .line 36
    .line 37
    .line 38
    invoke-virtual {v3, v1, v2, v4}, Lpwo;->A(Lqge;Lqgi;I)V

    .line 39
    .line 40
    .line 41
    iget-object v2, p0, Lmyl;->i:Lpvx;

    .line 42
    .line 43
    if-eqz v2, :cond_1

    .line 44
    .line 45
    invoke-interface {v0, v2}, Lpvz;->q(Lpvx;)V

    .line 46
    .line 47
    .line 48
    iput-object v1, p0, Lmyl;->i:Lpvx;

    .line 49
    .line 50
    :cond_1
    iget-object v0, p0, Lmyl;->j:[Landroid/view/View;

    .line 51
    .line 52
    invoke-static {v0, v1}, Ljava/util/Arrays;->fill([Ljava/lang/Object;Ljava/lang/Object;)V

    .line 53
    .line 54
    .line 55
    iget-object v0, p0, Lmyl;->A:Lmtr;

    .line 56
    .line 57
    const-class v2, Lmvp;

    .line 58
    .line 59
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 60
    .line 61
    .line 62
    move-result-object v3

    .line 63
    invoke-virtual {v3, v0, v2}, Lqpm;->g(Lqpl;Ljava/lang/Class;)V

    .line 64
    .line 65
    .line 66
    iget-object v0, p0, Lmyl;->B:Lmtr;

    .line 67
    .line 68
    const-class v2, Lmvr;

    .line 69
    .line 70
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 71
    .line 72
    .line 73
    move-result-object v3

    .line 74
    invoke-virtual {v3, v0, v2}, Lqpm;->g(Lqpl;Ljava/lang/Class;)V

    .line 75
    .line 76
    .line 77
    iget-object v0, p0, Lmyl;->C:Lmtr;

    .line 78
    .line 79
    const-class v2, Lmvq;

    .line 80
    .line 81
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 82
    .line 83
    .line 84
    move-result-object v3

    .line 85
    invoke-virtual {v3, v0, v2}, Lqpm;->g(Lqpl;Ljava/lang/Class;)V

    .line 86
    .line 87
    .line 88
    iget-object v0, p0, Lmyl;->t:Lpoe;

    .line 89
    .line 90
    invoke-virtual {v0}, Lpoe;->d()V

    .line 91
    .line 92
    .line 93
    iget-object v0, p0, Lmyl;->f:Landroid/util/SparseArray;

    .line 94
    .line 95
    invoke-virtual {v0}, Landroid/util/SparseArray;->size()I

    .line 96
    .line 97
    .line 98
    move-result v2

    .line 99
    const/4 v3, 0x0

    .line 100
    :goto_0
    if-ge v3, v2, :cond_2

    .line 101
    .line 102
    invoke-virtual {v0, v3}, Landroid/util/SparseArray;->valueAt(I)Ljava/lang/Object;

    .line 103
    .line 104
    .line 105
    move-result-object v4

    .line 106
    check-cast v4, Lmul;

    .line 107
    .line 108
    invoke-interface {v4}, Lmul;->h()V

    .line 109
    .line 110
    .line 111
    add-int/lit8 v3, v3, 0x1

    .line 112
    .line 113
    goto :goto_0

    .line 114
    :cond_2
    invoke-virtual {v0}, Landroid/util/SparseArray;->clear()V

    .line 115
    .line 116
    .line 117
    iget-object v0, p0, Lmyl;->q:Lmyp;

    .line 118
    .line 119
    iget-object v0, v0, Lmyp;->d:Lpmi;

    .line 120
    .line 121
    invoke-virtual {v0}, Lpmi;->g()V

    .line 122
    .line 123
    .line 124
    invoke-virtual {p0}, Lmyl;->f()Lmrd;

    .line 125
    .line 126
    .line 127
    move-result-object v0

    .line 128
    iget-object v2, p0, Lmyl;->u:Landroid/view/accessibility/AccessibilityManager$TouchExplorationStateChangeListener;

    .line 129
    .line 130
    invoke-interface {v0, v2}, Lmrd;->q(Landroid/view/accessibility/AccessibilityManager$TouchExplorationStateChangeListener;)V

    .line 131
    .line 132
    .line 133
    iget-object v0, p0, Lmyl;->v:Lmtt;

    .line 134
    .line 135
    invoke-virtual {v0}, Lmtt;->e()V

    .line 136
    .line 137
    .line 138
    iget-object v0, p0, Lmyl;->e:Lqpd;

    .line 139
    .line 140
    if-eqz v0, :cond_3

    .line 141
    .line 142
    invoke-virtual {v0}, Lqpd;->g()V

    .line 143
    .line 144
    .line 145
    iput-object v1, p0, Lmyl;->e:Lqpd;

    .line 146
    .line 147
    :cond_3
    iget-object v0, p0, Lmyl;->c:Lmzl;

    .line 148
    .line 149
    iget-object v0, v0, Lmzl;->b:Lpgl;

    .line 150
    .line 151
    invoke-virtual {v0}, Lpgl;->j()V

    .line 152
    .line 153
    .line 154
    iput-object v1, p0, Lmyl;->z:Lpoa;

    .line 155
    .line 156
    iput-object v1, p0, Lmyl;->n:Lcom/google/android/libraries/inputmethod/accesspoint/impl/AccessPointKeyboard;

    .line 157
    .line 158
    sget-object p0, Lmvj;->a:Lqpc;

    .line 159
    .line 160
    invoke-static {p0}, Lqpg;->h(Lqpc;)Z

    .line 161
    .line 162
    .line 163
    return-void
.end method

.method public final d(ILmul;)V
    .locals 7

    .line 1
    invoke-virtual {p0}, Lojv;->ag()Landroid/content/Context;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-interface {p2, v0}, Lmul;->m(Landroid/content/Context;)V

    .line 8
    .line 9
    .line 10
    :cond_0
    invoke-static {}, Lqgi;->values()[Lqgi;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    array-length v1, v0

    .line 15
    const/4 v2, 0x0

    .line 16
    move v3, v2

    .line 17
    :goto_0
    if-ge v3, v1, :cond_2

    .line 18
    .line 19
    aget-object v4, v0, v3

    .line 20
    .line 21
    iget-object v5, p0, Lmyl;->j:[Landroid/view/View;

    .line 22
    .line 23
    invoke-virtual {v4}, Lqgi;->ordinal()I

    .line 24
    .line 25
    .line 26
    move-result v6

    .line 27
    aget-object v5, v5, v6

    .line 28
    .line 29
    if-eqz v5, :cond_1

    .line 30
    .line 31
    invoke-interface {p2, v4, v5}, Lmul;->n(Lqgi;Landroid/view/View;)V

    .line 32
    .line 33
    .line 34
    :cond_1
    add-int/lit8 v3, v3, 0x1

    .line 35
    .line 36
    goto :goto_0

    .line 37
    :cond_2
    iget-boolean v0, p0, Lmyl;->y:Z

    .line 38
    .line 39
    invoke-interface {p2, v0}, Lmul;->j(Z)V

    .line 40
    .line 41
    .line 42
    invoke-direct {p0}, Lmyl;->U()Z

    .line 43
    .line 44
    .line 45
    move-result v0

    .line 46
    invoke-interface {p2, v0}, Lmul;->l(Z)V

    .line 47
    .line 48
    .line 49
    invoke-direct {p0, p1, p2}, Lmyl;->P(ILmul;)V

    .line 50
    .line 51
    .line 52
    iget-object p0, p0, Lmyl;->g:Landroid/util/SparseArray;

    .line 53
    .line 54
    invoke-virtual {p0, p1}, Landroid/util/SparseArray;->get(I)Ljava/lang/Object;

    .line 55
    .line 56
    .line 57
    move-result-object v0

    .line 58
    check-cast v0, Ljava/util/List;

    .line 59
    .line 60
    if-eqz v0, :cond_4

    .line 61
    .line 62
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 63
    .line 64
    .line 65
    move-result-object v0

    .line 66
    :goto_1
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 67
    .line 68
    .line 69
    move-result v1

    .line 70
    if-eqz v1, :cond_3

    .line 71
    .line 72
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 73
    .line 74
    .line 75
    move-result-object v1

    .line 76
    check-cast v1, Lmvd;

    .line 77
    .line 78
    invoke-interface {p2, v1, v2}, Lmul;->g(Lmvd;Z)V

    .line 79
    .line 80
    .line 81
    goto :goto_1

    .line 82
    :cond_3
    invoke-virtual {p0, p1}, Landroid/util/SparseArray;->remove(I)V

    .line 83
    .line 84
    .line 85
    :cond_4
    return-void
.end method

.method public final dump(Landroid/util/Printer;Z)V
    .locals 7

    .line 1
    iget-boolean v0, p0, Lmyl;->y:Z

    .line 2
    .line 3
    new-instance v1, Ljava/lang/StringBuilder;

    .line 4
    .line 5
    const-string v2, "AccessPointsBarEnabled: "

    .line 6
    .line 7
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 8
    .line 9
    .line 10
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 11
    .line 12
    .line 13
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    invoke-interface {p1, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 18
    .line 19
    .line 20
    const-string v0, "AccessPoints:"

    .line 21
    .line 22
    invoke-interface {p1, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 23
    .line 24
    .line 25
    iget-object v0, p0, Lmyl;->f:Landroid/util/SparseArray;

    .line 26
    .line 27
    invoke-virtual {v0}, Landroid/util/SparseArray;->size()I

    .line 28
    .line 29
    .line 30
    move-result v1

    .line 31
    const/4 v2, 0x0

    .line 32
    move v3, v2

    .line 33
    :goto_0
    if-ge v3, v1, :cond_1

    .line 34
    .line 35
    invoke-virtual {v0, v3}, Landroid/util/SparseArray;->valueAt(I)Ljava/lang/Object;

    .line 36
    .line 37
    .line 38
    move-result-object v4

    .line 39
    check-cast v4, Lmul;

    .line 40
    .line 41
    if-eqz v4, :cond_0

    .line 42
    .line 43
    invoke-virtual {v0, v3}, Landroid/util/SparseArray;->keyAt(I)I

    .line 44
    .line 45
    .line 46
    move-result v5

    .line 47
    invoke-virtual {p0}, Lmyl;->O()V

    .line 48
    .line 49
    .line 50
    invoke-static {v5}, Lslj;->k(I)Ljava/lang/String;

    .line 51
    .line 52
    .line 53
    move-result-object v5

    .line 54
    const-string v6, "AccessPointsForHolder "

    .line 55
    .line 56
    invoke-virtual {v6, v5}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 57
    .line 58
    .line 59
    move-result-object v5

    .line 60
    invoke-interface {p1, v5}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 61
    .line 62
    .line 63
    invoke-interface {v4, p1, p2}, Lmul;->dump(Landroid/util/Printer;Z)V

    .line 64
    .line 65
    .line 66
    :cond_0
    add-int/lit8 v3, v3, 0x1

    .line 67
    .line 68
    goto :goto_0

    .line 69
    :cond_1
    const-string p2, "PendingAccessPoints:"

    .line 70
    .line 71
    invoke-interface {p1, p2}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 72
    .line 73
    .line 74
    iget-object p2, p0, Lmyl;->g:Landroid/util/SparseArray;

    .line 75
    .line 76
    invoke-virtual {p2}, Landroid/util/SparseArray;->size()I

    .line 77
    .line 78
    .line 79
    move-result v0

    .line 80
    :goto_1
    if-ge v2, v0, :cond_2

    .line 81
    .line 82
    invoke-virtual {p2, v2}, Landroid/util/SparseArray;->keyAt(I)I

    .line 83
    .line 84
    .line 85
    move-result v1

    .line 86
    invoke-virtual {p2, v2}, Landroid/util/SparseArray;->valueAt(I)Ljava/lang/Object;

    .line 87
    .line 88
    .line 89
    move-result-object v3

    .line 90
    check-cast v3, Ljava/util/List;

    .line 91
    .line 92
    invoke-virtual {p0}, Lmyl;->O()V

    .line 93
    .line 94
    .line 95
    invoke-static {v1}, Lslj;->k(I)Ljava/lang/String;

    .line 96
    .line 97
    .line 98
    move-result-object v1

    .line 99
    invoke-static {v3}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 100
    .line 101
    .line 102
    move-result-object v3

    .line 103
    new-instance v4, Ljava/lang/StringBuilder;

    .line 104
    .line 105
    const-string v5, "PendingAccessPointsForHolder "

    .line 106
    .line 107
    invoke-direct {v4, v5}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 108
    .line 109
    .line 110
    invoke-virtual {v4, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 111
    .line 112
    .line 113
    const-string v1, ": "

    .line 114
    .line 115
    invoke-virtual {v4, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 116
    .line 117
    .line 118
    invoke-virtual {v4, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 119
    .line 120
    .line 121
    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 122
    .line 123
    .line 124
    move-result-object v1

    .line 125
    invoke-interface {p1, v1}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 126
    .line 127
    .line 128
    add-int/lit8 v2, v2, 0x1

    .line 129
    .line 130
    goto :goto_1

    .line 131
    :cond_2
    return-void
.end method

.method public final e(I)V
    .locals 2

    .line 1
    iget-object v0, p0, Lmyl;->f:Landroid/util/SparseArray;

    .line 2
    .line 3
    invoke-virtual {v0, p1}, Landroid/util/SparseArray;->get(I)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    check-cast v1, Lmul;

    .line 8
    .line 9
    if-eqz v1, :cond_0

    .line 10
    .line 11
    invoke-virtual {v0, p1}, Landroid/util/SparseArray;->remove(I)V

    .line 12
    .line 13
    .line 14
    const/4 v0, 0x0

    .line 15
    invoke-interface {v1, v0}, Lmul;->k(Lmuk;)V

    .line 16
    .line 17
    .line 18
    iget-object p0, p0, Lmyl;->g:Landroid/util/SparseArray;

    .line 19
    .line 20
    new-instance v0, Ljava/util/ArrayList;

    .line 21
    .line 22
    invoke-interface {v1}, Lmul;->d()Lwyx;

    .line 23
    .line 24
    .line 25
    move-result-object v1

    .line 26
    invoke-direct {v0, v1}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 27
    .line 28
    .line 29
    invoke-virtual {p0, p1, v0}, Landroid/util/SparseArray;->put(ILjava/lang/Object;)V

    .line 30
    .line 31
    .line 32
    :cond_0
    return-void
.end method

.method public final f()Lmrd;
    .locals 0

    .line 1
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-virtual {p0}, Loki;->dB()Lmrd;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    return-object p0
.end method

.method public final fH(Lpho;Landroid/view/inputmethod/EditorInfo;ZLjava/util/Map;Lojw;)Z
    .locals 2

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-object v0, p0, Lmyl;->p:Lqgf;

    .line 3
    .line 4
    invoke-virtual {p0}, Lojv;->ag()Landroid/content/Context;

    .line 5
    .line 6
    .line 7
    move-result-object v1

    .line 8
    invoke-super/range {p0 .. p5}, Lojv;->fH(Lpho;Landroid/view/inputmethod/EditorInfo;ZLjava/util/Map;Lojw;)Z

    .line 9
    .line 10
    .line 11
    iget-object p1, p0, Lmyl;->c:Lmzl;

    .line 12
    .line 13
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 14
    .line 15
    .line 16
    move-result-object p2

    .line 17
    iput-object p2, p1, Lmzl;->f:Lj$/time/Instant;

    .line 18
    .line 19
    const/4 p2, 0x0

    .line 20
    iput-boolean p2, p1, Lmzl;->g:Z

    .line 21
    .line 22
    invoke-virtual {p0}, Lojv;->ag()Landroid/content/Context;

    .line 23
    .line 24
    .line 25
    move-result-object p1

    .line 26
    if-eq v1, p1, :cond_0

    .line 27
    .line 28
    if-eqz p1, :cond_0

    .line 29
    .line 30
    move p3, p2

    .line 31
    :goto_0
    iget-object p4, p0, Lmyl;->f:Landroid/util/SparseArray;

    .line 32
    .line 33
    invoke-virtual {p4}, Landroid/util/SparseArray;->size()I

    .line 34
    .line 35
    .line 36
    move-result p5

    .line 37
    if-ge p3, p5, :cond_0

    .line 38
    .line 39
    invoke-virtual {p4, p3}, Landroid/util/SparseArray;->valueAt(I)Ljava/lang/Object;

    .line 40
    .line 41
    .line 42
    move-result-object p4

    .line 43
    check-cast p4, Lmul;

    .line 44
    .line 45
    invoke-interface {p4, p1}, Lmul;->m(Landroid/content/Context;)V

    .line 46
    .line 47
    .line 48
    add-int/lit8 p3, p3, 0x1

    .line 49
    .line 50
    goto :goto_0

    .line 51
    :cond_0
    iget-object p1, p0, Lmyl;->r:Lmyf;

    .line 52
    .line 53
    const/4 p3, 0x1

    .line 54
    iput-boolean p3, p1, Lmyf;->s:Z

    .line 55
    .line 56
    sget-object p4, Lmve;->e:Lomh;

    .line 57
    .line 58
    invoke-interface {p4}, Lomh;->g()Ljava/lang/Object;

    .line 59
    .line 60
    .line 61
    move-result-object p4

    .line 62
    check-cast p4, Ljava/lang/Boolean;

    .line 63
    .line 64
    invoke-virtual {p4}, Ljava/lang/Boolean;->booleanValue()Z

    .line 65
    .line 66
    .line 67
    move-result p4

    .line 68
    iput-boolean p4, p0, Lmyl;->o:Z

    .line 69
    .line 70
    iget-boolean p5, p1, Lmyf;->q:Z

    .line 71
    .line 72
    if-eq p5, p4, :cond_1

    .line 73
    .line 74
    iput-boolean p4, p1, Lmyf;->q:Z

    .line 75
    .line 76
    iput-object v0, p1, Lmyf;->k:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 77
    .line 78
    iput-object v0, p1, Lmyf;->v:Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelV2;

    .line 79
    .line 80
    iput-boolean p2, p1, Lmyf;->o:Z

    .line 81
    .line 82
    iget-object p1, p1, Lmyf;->e:Lppl;

    .line 83
    .line 84
    invoke-virtual {p1, v0, p3}, Lppl;->e(Landroid/animation/Animator;Z)V

    .line 85
    .line 86
    .line 87
    :cond_1
    invoke-virtual {p0}, Lmyl;->D()V

    .line 88
    .line 89
    .line 90
    return p3
.end method

.method public final g(Ljava/lang/String;Lmvg;Lmvg;)Lnrb;
    .locals 10

    .line 1
    sget-object v0, Lmyl;->a:Lxhg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    check-cast v1, Lxhd;

    .line 8
    .line 9
    const/16 v2, 0x5a6

    .line 10
    .line 11
    const-string v3, "com/google/android/libraries/inputmethod/accesspoint/impl/AccessPointsManager"

    .line 12
    .line 13
    const-string v4, "startAccessPointMovingTask"

    .line 14
    .line 15
    const-string v5, "AccessPointsManager.java"

    .line 16
    .line 17
    invoke-interface {v1, v3, v4, v2, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    check-cast v1, Lxhd;

    .line 22
    .line 23
    const-string v2, "start moving access point %s: %s -> %s"

    .line 24
    .line 25
    invoke-interface {v1, v2, p1, p2, p3}, Lxhd;->O(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 26
    .line 27
    .line 28
    const/4 v1, 0x0

    .line 29
    if-eq p2, p3, :cond_6

    .line 30
    .line 31
    iget-object v2, p0, Lmyl;->f:Landroid/util/SparseArray;

    .line 32
    .line 33
    invoke-virtual {v2}, Landroid/util/SparseArray;->size()I

    .line 34
    .line 35
    .line 36
    move-result v6

    .line 37
    const/4 v7, 0x0

    .line 38
    move v8, v7

    .line 39
    :goto_0
    if-ge v8, v6, :cond_0

    .line 40
    .line 41
    invoke-virtual {v2, v8}, Landroid/util/SparseArray;->valueAt(I)Ljava/lang/Object;

    .line 42
    .line 43
    .line 44
    move-result-object v9

    .line 45
    check-cast v9, Lmul;

    .line 46
    .line 47
    invoke-interface {v9, p2, p1}, Lmul;->p(Lmvg;Ljava/lang/String;)Lvqp;

    .line 48
    .line 49
    .line 50
    move-result-object v9

    .line 51
    if-nez v9, :cond_1

    .line 52
    .line 53
    add-int/lit8 v8, v8, 0x1

    .line 54
    .line 55
    goto :goto_0

    .line 56
    :cond_0
    move-object v9, v1

    .line 57
    :cond_1
    if-nez v9, :cond_2

    .line 58
    .line 59
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 60
    .line 61
    .line 62
    move-result-object p0

    .line 63
    check-cast p0, Lxhd;

    .line 64
    .line 65
    const/16 p3, 0x5ae

    .line 66
    .line 67
    invoke-interface {p0, v3, v4, p3, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 68
    .line 69
    .line 70
    move-result-object p0

    .line 71
    check-cast p0, Lxhd;

    .line 72
    .line 73
    const-string p3, "No holder controller support moving out the access point %s from %s"

    .line 74
    .line 75
    invoke-interface {p0, p3, p1, p2}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 76
    .line 77
    .line 78
    goto :goto_2

    .line 79
    :cond_2
    invoke-virtual {v2}, Landroid/util/SparseArray;->size()I

    .line 80
    .line 81
    .line 82
    move-result p1

    .line 83
    :goto_1
    if-ge v7, p1, :cond_3

    .line 84
    .line 85
    invoke-virtual {v2, v7}, Landroid/util/SparseArray;->valueAt(I)Ljava/lang/Object;

    .line 86
    .line 87
    .line 88
    move-result-object p2

    .line 89
    check-cast p2, Lmul;

    .line 90
    .line 91
    invoke-interface {p2, p3}, Lmul;->b(Lmvg;)Lmum;

    .line 92
    .line 93
    .line 94
    move-result-object p2

    .line 95
    if-nez p2, :cond_4

    .line 96
    .line 97
    add-int/lit8 v7, v7, 0x1

    .line 98
    .line 99
    goto :goto_1

    .line 100
    :cond_3
    move-object p2, v1

    .line 101
    :cond_4
    if-nez p2, :cond_5

    .line 102
    .line 103
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 104
    .line 105
    .line 106
    move-result-object p0

    .line 107
    check-cast p0, Lxhd;

    .line 108
    .line 109
    const/16 p1, 0x5b5

    .line 110
    .line 111
    invoke-interface {p0, v3, v4, p1, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 112
    .line 113
    .line 114
    move-result-object p0

    .line 115
    check-cast p0, Lxhd;

    .line 116
    .line 117
    const-string p1, "No holder controller support the moving in access point to position %s"

    .line 118
    .line 119
    invoke-interface {p0, p1, p3}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 120
    .line 121
    .line 122
    goto :goto_2

    .line 123
    :cond_5
    new-instance v1, Lnrb;

    .line 124
    .line 125
    invoke-direct {v1, p0, v9, p2}, Lnrb;-><init>(Lmyl;Lvqp;Lmum;)V

    .line 126
    .line 127
    .line 128
    goto :goto_2

    .line 129
    :cond_6
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 130
    .line 131
    .line 132
    move-result-object p0

    .line 133
    check-cast p0, Lxhd;

    .line 134
    .line 135
    const/16 p1, 0x5a9

    .line 136
    .line 137
    invoke-interface {p0, v3, v4, p1, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 138
    .line 139
    .line 140
    move-result-object p0

    .line 141
    check-cast p0, Lxhd;

    .line 142
    .line 143
    const-string p1, "The from position is the same as the to position"

    .line 144
    .line 145
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 146
    .line 147
    .line 148
    :goto_2
    return-object v1
.end method

.method public final getDumpableTag()Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, "AccessPointsManager"

    .line 2
    .line 3
    return-object p0
.end method

.method public final synthetic hi(Lqge;)Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final hp()V
    .locals 2

    .line 1
    iget-object v0, p0, Lmyl;->c:Lmzl;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    iput-object v1, v0, Lmzl;->f:Lj$/time/Instant;

    .line 5
    .line 6
    invoke-direct {p0}, Lmyl;->R()V

    .line 7
    .line 8
    .line 9
    const/4 v0, 0x0

    .line 10
    invoke-direct {p0, v0}, Lmyl;->T(Z)V

    .line 11
    .line 12
    .line 13
    invoke-virtual {p0}, Lmyl;->v()V

    .line 14
    .line 15
    .line 16
    invoke-super {p0}, Lojv;->hp()V

    .line 17
    .line 18
    .line 19
    return-void
.end method

.method public final i(I)V
    .locals 1

    .line 1
    const/4 p1, 0x0

    .line 2
    iput-boolean p1, p0, Lmyl;->h:Z

    .line 3
    .line 4
    iget-object p0, p0, Lmyl;->r:Lmyf;

    .line 5
    .line 6
    iget-boolean v0, p0, Lmyf;->n:Z

    .line 7
    .line 8
    if-eqz v0, :cond_0

    .line 9
    .line 10
    iput-boolean p1, p0, Lmyf;->n:Z

    .line 11
    .line 12
    invoke-virtual {p0}, Lmyf;->u()Lmye;

    .line 13
    .line 14
    .line 15
    invoke-static {p1, p1}, Lmvm;->a(ZZ)V

    .line 16
    .line 17
    .line 18
    :cond_0
    iget-boolean v0, p0, Lmyf;->q:Z

    .line 19
    .line 20
    if-eqz v0, :cond_1

    .line 21
    .line 22
    iget-boolean v0, p0, Lmyf;->o:Z

    .line 23
    .line 24
    if-eqz v0, :cond_2

    .line 25
    .line 26
    :cond_1
    invoke-virtual {p0, p1}, Lmyf;->z(Z)V

    .line 27
    .line 28
    .line 29
    :cond_2
    return-void
.end method

.method protected final if()V
    .locals 8

    .line 1
    new-instance v0, Lpoa;

    .line 2
    .line 3
    invoke-virtual {p0}, Lojv;->af()Landroid/content/Context;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    const/high16 v2, 0x7f170000

    .line 8
    .line 9
    invoke-direct {v0, p0, v1, v2}, Lpoa;-><init>(Ljava/lang/Object;Landroid/content/Context;I)V

    .line 10
    .line 11
    .line 12
    iput-object v0, p0, Lmyl;->z:Lpoa;

    .line 13
    .line 14
    iget-object v0, p0, Lmyl;->d:Lmwz;

    .line 15
    .line 16
    const v1, 0x7f0e060a

    .line 17
    .line 18
    .line 19
    iput v1, v0, Lmwz;->c:I

    .line 20
    .line 21
    invoke-virtual {p0}, Lojv;->af()Landroid/content/Context;

    .line 22
    .line 23
    .line 24
    move-result-object v1

    .line 25
    new-instance v0, Lmuf;

    .line 26
    .line 27
    sget-object v2, Lqgi;->a:Lqgi;

    .line 28
    .line 29
    sget-object v3, Lmvg;->d:Lmvg;

    .line 30
    .line 31
    const/4 v6, 0x0

    .line 32
    const/4 v7, 0x1

    .line 33
    const v4, 0x7f0b04f8

    .line 34
    .line 35
    .line 36
    const/4 v5, 0x1

    .line 37
    invoke-direct/range {v0 .. v7}, Lmuf;-><init>(Landroid/content/Context;Lqgi;Lmvg;IZZZ)V

    .line 38
    .line 39
    .line 40
    const v3, 0x7f0b04f8

    .line 41
    .line 42
    .line 43
    invoke-direct {p0, v3, v0}, Lmyl;->P(ILmul;)V

    .line 44
    .line 45
    .line 46
    new-instance v0, Lmze;

    .line 47
    .line 48
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 49
    .line 50
    .line 51
    move-result-object v3

    .line 52
    invoke-virtual {v3}, Loki;->E()Lqxf;

    .line 53
    .line 54
    .line 55
    move-result-object v3

    .line 56
    iget-object v4, p0, Lmyl;->c:Lmzl;

    .line 57
    .line 58
    invoke-direct {v0, v1, v3, v4}, Lmze;-><init>(Landroid/content/Context;Lqxf;Lmzl;)V

    .line 59
    .line 60
    .line 61
    const v3, 0x7f0b04ff

    .line 62
    .line 63
    .line 64
    invoke-direct {p0, v3, v0}, Lmyl;->P(ILmul;)V

    .line 65
    .line 66
    .line 67
    new-instance v0, Lmuf;

    .line 68
    .line 69
    sget-object v3, Lmvg;->e:Lmvg;

    .line 70
    .line 71
    const v4, 0x7f0b0502

    .line 72
    .line 73
    .line 74
    invoke-direct/range {v0 .. v7}, Lmuf;-><init>(Landroid/content/Context;Lqgi;Lmvg;IZZZ)V

    .line 75
    .line 76
    .line 77
    const v3, 0x7f0b0502

    .line 78
    .line 79
    .line 80
    invoke-direct {p0, v3, v0}, Lmyl;->P(ILmul;)V

    .line 81
    .line 82
    .line 83
    new-instance v0, Lmuf;

    .line 84
    .line 85
    sget-object v3, Lmvg;->f:Lmvg;

    .line 86
    .line 87
    const/4 v6, 0x1

    .line 88
    const v4, 0x7f0b04fd

    .line 89
    .line 90
    .line 91
    invoke-direct/range {v0 .. v7}, Lmuf;-><init>(Landroid/content/Context;Lqgi;Lmvg;IZZZ)V

    .line 92
    .line 93
    .line 94
    const v1, 0x7f0b04fd

    .line 95
    .line 96
    .line 97
    invoke-direct {p0, v1, v0}, Lmyl;->P(ILmul;)V

    .line 98
    .line 99
    .line 100
    const/4 v0, 0x0

    .line 101
    iget-object v1, p0, Lmyl;->r:Lmyf;

    .line 102
    .line 103
    invoke-direct {p0, v0, v1}, Lmyl;->P(ILmul;)V

    .line 104
    .line 105
    .line 106
    sget-object v0, Lnqi;->a:Lnqi;

    .line 107
    .line 108
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 109
    .line 110
    .line 111
    move-result-object v1

    .line 112
    iget-object v3, p0, Lmyl;->A:Lmtr;

    .line 113
    .line 114
    const-class v4, Lmvp;

    .line 115
    .line 116
    invoke-virtual {v1, v3, v4, v0}, Lqpm;->a(Lqpl;Ljava/lang/Class;Ljava/util/concurrent/Executor;)Lqph;

    .line 117
    .line 118
    .line 119
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 120
    .line 121
    .line 122
    move-result-object v1

    .line 123
    iget-object v3, p0, Lmyl;->B:Lmtr;

    .line 124
    .line 125
    const-class v4, Lmvr;

    .line 126
    .line 127
    invoke-virtual {v1, v3, v4, v0}, Lqpm;->a(Lqpl;Ljava/lang/Class;Ljava/util/concurrent/Executor;)Lqph;

    .line 128
    .line 129
    .line 130
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 131
    .line 132
    .line 133
    move-result-object v1

    .line 134
    iget-object v3, p0, Lmyl;->C:Lmtr;

    .line 135
    .line 136
    const-class v4, Lmvq;

    .line 137
    .line 138
    invoke-virtual {v1, v3, v4, v0}, Lqpm;->a(Lqpl;Ljava/lang/Class;Ljava/util/concurrent/Executor;)Lqph;

    .line 139
    .line 140
    .line 141
    iget-object v1, p0, Lmyl;->t:Lpoe;

    .line 142
    .line 143
    sget-object v3, Lyav;->a:Lyav;

    .line 144
    .line 145
    invoke-virtual {v1, v3}, Lpoe;->c(Ljava/util/concurrent/Executor;)V

    .line 146
    .line 147
    .line 148
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 149
    .line 150
    .line 151
    move-result-object v1

    .line 152
    invoke-virtual {v1}, Loki;->A()Lpvz;

    .line 153
    .line 154
    .line 155
    move-result-object v1

    .line 156
    check-cast v1, Lpwo;

    .line 157
    .line 158
    const v4, 0x7f0b008f

    .line 159
    .line 160
    .line 161
    const/4 v5, 0x0

    .line 162
    invoke-virtual {v1, v5, v2, v4, p0}, Lpwo;->z(Lqge;Lqgi;ILpvv;)Z

    .line 163
    .line 164
    .line 165
    sget-object v1, Lrjp;->a:Lrjp;

    .line 166
    .line 167
    invoke-static {v1}, Lqpg;->f(Lqpc;)Z

    .line 168
    .line 169
    .line 170
    move-result v2

    .line 171
    if-nez v2, :cond_0

    .line 172
    .line 173
    new-instance v2, Lmvn;

    .line 174
    .line 175
    const/16 v4, 0xd

    .line 176
    .line 177
    invoke-direct {v2, p0, v4}, Lmvn;-><init>(Ljava/lang/Object;I)V

    .line 178
    .line 179
    .line 180
    invoke-virtual {v1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 181
    .line 182
    .line 183
    move-result-object v1

    .line 184
    new-instance v4, Lqpf;

    .line 185
    .line 186
    const/4 v6, 0x1

    .line 187
    invoke-direct {v4, v6, v2, v5, v1}, Lqpf;-><init>(ZLjava/lang/Runnable;Ljava/lang/Runnable;Ljava/lang/Class;)V

    .line 188
    .line 189
    .line 190
    iput-object v4, p0, Lmyl;->e:Lqpd;

    .line 191
    .line 192
    invoke-virtual {v4, v0}, Lqpd;->e(Ljava/util/concurrent/Executor;)V

    .line 193
    .line 194
    .line 195
    :cond_0
    invoke-virtual {p0}, Lmyl;->f()Lmrd;

    .line 196
    .line 197
    .line 198
    move-result-object v0

    .line 199
    invoke-direct {p0}, Lmyl;->U()Z

    .line 200
    .line 201
    .line 202
    move-result v1

    .line 203
    if-eqz v1, :cond_1

    .line 204
    .line 205
    invoke-virtual {p0}, Lmyl;->L()V

    .line 206
    .line 207
    .line 208
    :cond_1
    iget-object v1, p0, Lmyl;->u:Landroid/view/accessibility/AccessibilityManager$TouchExplorationStateChangeListener;

    .line 209
    .line 210
    invoke-interface {v0, v1}, Lmrd;->o(Landroid/view/accessibility/AccessibilityManager$TouchExplorationStateChangeListener;)V

    .line 211
    .line 212
    .line 213
    iget-object v0, p0, Lmyl;->v:Lmtt;

    .line 214
    .line 215
    invoke-virtual {v0, v3}, Lmtt;->d(Ljava/util/concurrent/Executor;)V

    .line 216
    .line 217
    .line 218
    new-instance v0, Lmvu;

    .line 219
    .line 220
    const/4 v1, 0x4

    .line 221
    invoke-direct {v0, p0, v1}, Lmvu;-><init>(Ljava/lang/Object;I)V

    .line 222
    .line 223
    .line 224
    iput-object v0, p0, Lmyl;->l:Ljava/lang/Runnable;

    .line 225
    .line 226
    invoke-static {}, Lvmf;->a()Landroid/os/Handler;

    .line 227
    .line 228
    .line 229
    move-result-object p0

    .line 230
    invoke-virtual {p0, v0}, Landroid/os/Handler;->post(Ljava/lang/Runnable;)Z

    .line 231
    .line 232
    .line 233
    return-void
.end method

.method public final j()Lqxf;
    .locals 0

    .line 1
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-virtual {p0}, Loki;->E()Lqxf;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    return-object p0
.end method

.method public final k(Landroid/view/inputmethod/EditorInfo;Z)V
    .locals 0

    .line 1
    iput-object p1, p0, Lojv;->P:Landroid/view/inputmethod/EditorInfo;

    .line 2
    .line 3
    invoke-virtual {p0}, Lmyl;->D()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final l(Lojj;)V
    .locals 0

    .line 1
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-virtual {p0, p1}, Loki;->O(Lojj;)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final m(Lojj;)Z
    .locals 17

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    const-string v2, "AccessPointsManager.consumeEvent"

    .line 6
    .line 7
    invoke-static {v2}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 8
    .line 9
    .line 10
    :try_start_0
    invoke-virtual {v1}, Lojj;->g()Lqey;

    .line 11
    .line 12
    .line 13
    move-result-object v2
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 14
    const/4 v3, 0x0

    .line 15
    if-nez v2, :cond_0

    .line 16
    .line 17
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 18
    .line 19
    .line 20
    return v3

    .line 21
    :cond_0
    move v5, v3

    .line 22
    :try_start_1
    iget-wide v3, v1, Lojj;->j:J

    .line 23
    .line 24
    iget-object v1, v1, Lojj;->l:Ljava/lang/Object;

    .line 25
    .line 26
    iget v6, v2, Lqey;->c:I
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 27
    .line 28
    const-string v7, "AccessPointsManager.java"

    .line 29
    .line 30
    const-string v8, "com/google/android/libraries/inputmethod/accesspoint/impl/AccessPointsManager"

    .line 31
    .line 32
    const/4 v9, 0x1

    .line 33
    packed-switch v6, :pswitch_data_0

    .line 34
    .line 35
    .line 36
    :pswitch_0
    :try_start_2
    iget-boolean v1, v0, Lmyl;->o:Z

    .line 37
    .line 38
    goto/16 :goto_b

    .line 39
    .line 40
    :pswitch_1
    iget-object v2, v2, Lqey;->e:Ljava/lang/Object;

    .line 41
    .line 42
    instance-of v6, v2, Lmty;

    .line 43
    .line 44
    if-eqz v6, :cond_9

    .line 45
    .line 46
    check-cast v2, Lmty;

    .line 47
    .line 48
    iget-object v6, v2, Lmty;->a:Lmvg;

    .line 49
    .line 50
    sget-object v10, Lmvg;->a:Lmvg;

    .line 51
    .line 52
    if-eq v6, v10, :cond_1

    .line 53
    .line 54
    sget-object v10, Lmvg;->b:Lmvg;
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 55
    .line 56
    if-ne v6, v10, :cond_2

    .line 57
    .line 58
    :cond_1
    move v5, v9

    .line 59
    :cond_2
    const-string v10, "handleAccessPointClickEvent"

    .line 60
    .line 61
    if-eqz v5, :cond_3

    .line 62
    .line 63
    :try_start_3
    invoke-virtual {v0}, Lmyl;->M()Z

    .line 64
    .line 65
    .line 66
    move-result v11

    .line 67
    if-nez v11, :cond_3

    .line 68
    .line 69
    sget-object v0, Lmyl;->a:Lxhg;

    .line 70
    .line 71
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 72
    .line 73
    .line 74
    move-result-object v0

    .line 75
    check-cast v0, Lxhd;

    .line 76
    .line 77
    const/16 v1, 0x3b5

    .line 78
    .line 79
    invoke-interface {v0, v8, v10, v1, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 80
    .line 81
    .line 82
    move-result-object v0

    .line 83
    check-cast v0, Lxhd;

    .line 84
    .line 85
    const-string v1, "Can\'t handle click event: The access points are not showing"

    .line 86
    .line 87
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 88
    .line 89
    .line 90
    goto/16 :goto_9

    .line 91
    .line 92
    :cond_3
    sget-object v11, Lmvg;->b:Lmvg;

    .line 93
    .line 94
    if-ne v6, v11, :cond_4

    .line 95
    .line 96
    iget-object v11, v0, Lmyl;->r:Lmyf;

    .line 97
    .line 98
    iget-boolean v11, v11, Lmyf;->o:Z

    .line 99
    .line 100
    if-nez v11, :cond_4

    .line 101
    .line 102
    sget-object v0, Lmyl;->a:Lxhg;

    .line 103
    .line 104
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 105
    .line 106
    .line 107
    move-result-object v0

    .line 108
    check-cast v0, Lxhd;

    .line 109
    .line 110
    const/16 v1, 0x3ba

    .line 111
    .line 112
    invoke-interface {v0, v8, v10, v1, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 113
    .line 114
    .line 115
    move-result-object v0

    .line 116
    check-cast v0, Lxhd;

    .line 117
    .line 118
    const-string v1, "Can\'t handle click event from panel: the panel is not showing"

    .line 119
    .line 120
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 121
    .line 122
    .line 123
    goto/16 :goto_9

    .line 124
    .line 125
    :cond_4
    move v11, v5

    .line 126
    move-object v5, v1

    .line 127
    iget-object v1, v2, Lmty;->c:Lmvd;

    .line 128
    .line 129
    iget-object v2, v2, Lmty;->b:Lqdz;

    .line 130
    .line 131
    invoke-virtual {v1, v2}, Lmvd;->e(Lqdz;)Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 132
    .line 133
    .line 134
    move-result-object v12

    .line 135
    if-nez v12, :cond_5

    .line 136
    .line 137
    sget-object v0, Lmyl;->a:Lxhg;

    .line 138
    .line 139
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 140
    .line 141
    .line 142
    move-result-object v0

    .line 143
    check-cast v0, Lxhd;

    .line 144
    .line 145
    const/16 v1, 0x3c0

    .line 146
    .line 147
    invoke-interface {v0, v8, v10, v1, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 148
    .line 149
    .line 150
    move-result-object v0

    .line 151
    check-cast v0, Lxhd;

    .line 152
    .line 153
    const-string v1, "Failed to perform access point action."

    .line 154
    .line 155
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 156
    .line 157
    .line 158
    goto/16 :goto_9

    .line 159
    .line 160
    :cond_5
    invoke-static {v6}, Lmug;->a(Lmvg;)I

    .line 161
    .line 162
    .line 163
    move-result v7

    .line 164
    invoke-virtual {v0, v1, v7}, Lmyl;->y(Lmvd;I)V

    .line 165
    .line 166
    .line 167
    if-nez v11, :cond_6

    .line 168
    .line 169
    sget-object v7, Lmvg;->c:Lmvg;

    .line 170
    .line 171
    if-ne v6, v7, :cond_8

    .line 172
    .line 173
    invoke-virtual {v1}, Lmvd;->o()Z

    .line 174
    .line 175
    .line 176
    move-result v6

    .line 177
    if-nez v6, :cond_6

    .line 178
    .line 179
    iget-object v6, v0, Lmyl;->f:Landroid/util/SparseArray;

    .line 180
    .line 181
    const v7, 0x7f0b04ff

    .line 182
    .line 183
    .line 184
    invoke-virtual {v6, v7}, Landroid/util/SparseArray;->get(I)Ljava/lang/Object;

    .line 185
    .line 186
    .line 187
    move-result-object v6

    .line 188
    check-cast v6, Lmul;

    .line 189
    .line 190
    if-eqz v6, :cond_8

    .line 191
    .line 192
    iget-object v7, v1, Lmvd;->b:Ljava/lang/String;

    .line 193
    .line 194
    invoke-interface {v6}, Lmul;->f()Ljava/lang/String;

    .line 195
    .line 196
    .line 197
    move-result-object v6

    .line 198
    invoke-virtual {v7, v6}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 199
    .line 200
    .line 201
    move-result v6

    .line 202
    if-eqz v6, :cond_8

    .line 203
    .line 204
    :cond_6
    sget-object v6, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 205
    .line 206
    const-string v7, "not_close_more_access_points"

    .line 207
    .line 208
    invoke-virtual {v1, v7}, Lmvd;->g(Ljava/lang/String;)Ljava/lang/Object;

    .line 209
    .line 210
    .line 211
    move-result-object v7

    .line 212
    invoke-virtual {v6, v7}, Ljava/lang/Boolean;->equals(Ljava/lang/Object;)Z

    .line 213
    .line 214
    .line 215
    move-result v6

    .line 216
    if-nez v6, :cond_8

    .line 217
    .line 218
    sget-object v6, Lqdz;->a:Lqdz;

    .line 219
    .line 220
    if-ne v2, v6, :cond_7

    .line 221
    .line 222
    sget-object v2, Lqdz;->g:Lqdz;

    .line 223
    .line 224
    invoke-virtual {v1, v2}, Lmvd;->n(Lqdz;)Z

    .line 225
    .line 226
    .line 227
    move-result v2

    .line 228
    if-eqz v2, :cond_7

    .line 229
    .line 230
    invoke-direct {v0}, Lmyl;->R()V

    .line 231
    .line 232
    .line 233
    new-instance v2, Lmvn;

    .line 234
    .line 235
    const/16 v6, 0xb

    .line 236
    .line 237
    invoke-direct {v2, v0, v6}, Lmvn;-><init>(Ljava/lang/Object;I)V

    .line 238
    .line 239
    .line 240
    iput-object v2, v0, Lmyl;->k:Ljava/lang/Runnable;

    .line 241
    .line 242
    invoke-static {}, Landroid/view/ViewConfiguration;->getDoubleTapTimeout()I

    .line 243
    .line 244
    .line 245
    move-result v6

    .line 246
    int-to-long v6, v6

    .line 247
    invoke-static {}, Lvmf;->a()Landroid/os/Handler;

    .line 248
    .line 249
    .line 250
    move-result-object v8

    .line 251
    invoke-virtual {v8, v2, v6, v7}, Landroid/os/Handler;->postDelayed(Ljava/lang/Runnable;J)Z

    .line 252
    .line 253
    .line 254
    goto :goto_0

    .line 255
    :cond_7
    invoke-virtual {v0}, Lmyl;->w()V

    .line 256
    .line 257
    .line 258
    :cond_8
    :goto_0
    move-object v2, v12

    .line 259
    invoke-virtual/range {v0 .. v5}, Lmyl;->A(Lmvd;Lcom/google/android/libraries/inputmethod/metadata/ActionDef;JLjava/lang/Object;)V

    .line 260
    .line 261
    .line 262
    goto/16 :goto_9

    .line 263
    .line 264
    :cond_9
    sget-object v0, Lmyl;->a:Lxhg;

    .line 265
    .line 266
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 267
    .line 268
    .line 269
    move-result-object v0

    .line 270
    check-cast v0, Lxhd;

    .line 271
    .line 272
    const-string v1, "consumeAccessPointEvent"

    .line 273
    .line 274
    const/16 v2, 0x37a

    .line 275
    .line 276
    invoke-interface {v0, v8, v1, v2, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 277
    .line 278
    .line 279
    move-result-object v0

    .line 280
    check-cast v0, Lxhd;

    .line 281
    .line 282
    const-string v1, "The click data is not specified"

    .line 283
    .line 284
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 285
    .line 286
    .line 287
    goto/16 :goto_9

    .line 288
    .line 289
    :pswitch_2
    iget-boolean v1, v0, Lmyl;->y:Z

    .line 290
    .line 291
    if-eqz v1, :cond_23

    .line 292
    .line 293
    iget-object v1, v2, Lqey;->e:Ljava/lang/Object;

    .line 294
    .line 295
    check-cast v1, Ljava/lang/String;

    .line 296
    .line 297
    if-eqz v1, :cond_23

    .line 298
    .line 299
    invoke-virtual {v0}, Lmyl;->M()Z

    .line 300
    .line 301
    .line 302
    move-result v2

    .line 303
    if-eqz v2, :cond_23

    .line 304
    .line 305
    iget-object v2, v0, Lmyl;->r:Lmyf;

    .line 306
    .line 307
    iget-boolean v2, v2, Lmyf;->o:Z
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 308
    .line 309
    const-string v3, "dragAccessPoint"

    .line 310
    .line 311
    if-nez v2, :cond_a

    .line 312
    .line 313
    :try_start_4
    sget-object v0, Lmyl;->a:Lxhg;

    .line 314
    .line 315
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 316
    .line 317
    .line 318
    move-result-object v0

    .line 319
    check-cast v0, Lxhd;

    .line 320
    .line 321
    const/16 v1, 0x4b2

    .line 322
    .line 323
    invoke-interface {v0, v8, v3, v1, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 324
    .line 325
    .line 326
    move-result-object v0

    .line 327
    check-cast v0, Lxhd;

    .line 328
    .line 329
    const-string v1, "Can\'t drag access point: the more access points is not showing"

    .line 330
    .line 331
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 332
    .line 333
    .line 334
    goto/16 :goto_9

    .line 335
    .line 336
    :cond_a
    invoke-virtual {v0}, Lojv;->ag()Landroid/content/Context;

    .line 337
    .line 338
    .line 339
    move-result-object v2

    .line 340
    if-nez v2, :cond_b

    .line 341
    .line 342
    sget-object v0, Lmyl;->a:Lxhg;

    .line 343
    .line 344
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 345
    .line 346
    .line 347
    move-result-object v0

    .line 348
    check-cast v0, Lxhd;

    .line 349
    .line 350
    const/16 v1, 0x4b8

    .line 351
    .line 352
    invoke-interface {v0, v8, v3, v1, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 353
    .line 354
    .line 355
    move-result-object v0

    .line 356
    check-cast v0, Lxhd;

    .line 357
    .line 358
    const-string v1, "Keyboard context is null"

    .line 359
    .line 360
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 361
    .line 362
    .line 363
    goto/16 :goto_9

    .line 364
    .line 365
    :cond_b
    iget-object v3, v0, Lmyl;->f:Landroid/util/SparseArray;

    .line 366
    .line 367
    invoke-virtual {v3}, Landroid/util/SparseArray;->size()I

    .line 368
    .line 369
    .line 370
    move-result v4

    .line 371
    new-instance v6, Ljava/util/ArrayList;

    .line 372
    .line 373
    invoke-direct {v6}, Ljava/util/ArrayList;-><init>()V

    .line 374
    .line 375
    .line 376
    const/4 v7, 0x0

    .line 377
    move v8, v5

    .line 378
    move-object v10, v7

    .line 379
    :goto_1
    if-ge v8, v4, :cond_e

    .line 380
    .line 381
    invoke-virtual {v3, v8}, Landroid/util/SparseArray;->valueAt(I)Ljava/lang/Object;

    .line 382
    .line 383
    .line 384
    move-result-object v11

    .line 385
    check-cast v11, Lmul;

    .line 386
    .line 387
    instance-of v12, v11, Lmur;

    .line 388
    .line 389
    if-eqz v12, :cond_d

    .line 390
    .line 391
    check-cast v11, Lmur;

    .line 392
    .line 393
    if-nez v10, :cond_c

    .line 394
    .line 395
    invoke-interface {v11, v1}, Lmur;->a(Ljava/lang/String;)Lmuj;

    .line 396
    .line 397
    .line 398
    move-result-object v10

    .line 399
    :cond_c
    invoke-interface {v11}, Lmur;->r()Ljava/util/List;

    .line 400
    .line 401
    .line 402
    move-result-object v11

    .line 403
    invoke-interface {v6, v11}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 404
    .line 405
    .line 406
    :cond_d
    add-int/lit8 v8, v8, 0x1

    .line 407
    .line 408
    goto :goto_1

    .line 409
    :cond_e
    if-eqz v10, :cond_23

    .line 410
    .line 411
    invoke-interface {v6}, Ljava/util/List;->isEmpty()Z

    .line 412
    .line 413
    .line 414
    move-result v1

    .line 415
    if-nez v1, :cond_23

    .line 416
    .line 417
    iget-object v0, v0, Lmyl;->d:Lmwz;

    .line 418
    .line 419
    new-array v1, v5, [Lmui;

    .line 420
    .line 421
    invoke-interface {v6, v1}, Ljava/util/List;->toArray([Ljava/lang/Object;)[Ljava/lang/Object;

    .line 422
    .line 423
    .line 424
    move-result-object v1

    .line 425
    check-cast v1, [Lmui;

    .line 426
    .line 427
    iget-object v3, v0, Lmwz;->e:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 428
    .line 429
    if-eqz v3, :cond_f

    .line 430
    .line 431
    invoke-virtual {v0, v7}, Lmwz;->c(Landroid/view/MotionEvent;)V

    .line 432
    .line 433
    .line 434
    :cond_f
    invoke-interface {v10}, Lmuj;->g()Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 435
    .line 436
    .line 437
    move-result-object v13

    .line 438
    invoke-virtual {v13}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->getWindowToken()Landroid/os/IBinder;

    .line 439
    .line 440
    .line 441
    move-result-object v3

    .line 442
    if-eqz v3, :cond_23

    .line 443
    .line 444
    iput-object v13, v0, Lmwz;->e:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 445
    .line 446
    iget-object v3, v13, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->B:Ltpf;

    .line 447
    .line 448
    iput-object v3, v0, Lmwz;->f:Ltpf;

    .line 449
    .line 450
    iput-object v10, v0, Lmwz;->i:Lmuj;

    .line 451
    .line 452
    iput-object v1, v0, Lmwz;->g:[Lmui;

    .line 453
    .line 454
    iput-object v7, v0, Lmwz;->h:Lmui;

    .line 455
    .line 456
    invoke-static {}, Lskm;->h()Z

    .line 457
    .line 458
    .line 459
    move-result v1

    .line 460
    iget-object v3, v0, Lmwz;->i:Lmuj;

    .line 461
    .line 462
    if-eqz v3, :cond_10

    .line 463
    .line 464
    invoke-interface {v3, v1}, Lmuj;->l(Z)V

    .line 465
    .line 466
    .line 467
    :cond_10
    iget-object v3, v0, Lmwz;->g:[Lmui;

    .line 468
    .line 469
    if-eqz v3, :cond_11

    .line 470
    .line 471
    array-length v4, v3

    .line 472
    move v6, v5

    .line 473
    :goto_2
    if-ge v6, v4, :cond_11

    .line 474
    .line 475
    aget-object v8, v3, v6

    .line 476
    .line 477
    invoke-interface {v8, v1}, Lmui;->g(Z)V

    .line 478
    .line 479
    .line 480
    add-int/lit8 v6, v6, 0x1

    .line 481
    .line 482
    goto :goto_2

    .line 483
    :cond_11
    iget-object v1, v0, Lmwz;->l:Lsqe;

    .line 484
    .line 485
    iget-object v1, v1, Lsqe;->a:Ljava/lang/Object;

    .line 486
    .line 487
    check-cast v1, Lojv;

    .line 488
    .line 489
    invoke-virtual {v1}, Lojv;->aj()Loki;

    .line 490
    .line 491
    .line 492
    move-result-object v1

    .line 493
    invoke-virtual {v1}, Loki;->dB()Lmrd;

    .line 494
    .line 495
    .line 496
    move-result-object v1

    .line 497
    invoke-interface {v1}, Lmrd;->v()Z

    .line 498
    .line 499
    .line 500
    move-result v1

    .line 501
    if-eqz v1, :cond_12

    .line 502
    .line 503
    iget-object v1, v13, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->P:Landroid/view/MotionEvent;

    .line 504
    .line 505
    goto :goto_3

    .line 506
    :cond_12
    iget-object v1, v13, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->O:Landroid/view/MotionEvent;

    .line 507
    .line 508
    :goto_3
    invoke-interface {v10}, Lmuj;->b()Landroid/view/View;

    .line 509
    .line 510
    .line 511
    move-result-object v3

    .line 512
    if-eqz v1, :cond_13

    .line 513
    .line 514
    invoke-virtual {v1}, Landroid/view/MotionEvent;->getActionIndex()I

    .line 515
    .line 516
    .line 517
    move-result v4

    .line 518
    iput v4, v0, Lmwz;->j:I

    .line 519
    .line 520
    invoke-virtual {v1, v4}, Landroid/view/MotionEvent;->getX(I)F

    .line 521
    .line 522
    .line 523
    move-result v4

    .line 524
    iget v6, v0, Lmwz;->j:I

    .line 525
    .line 526
    invoke-virtual {v1, v6}, Landroid/view/MotionEvent;->getY(I)F

    .line 527
    .line 528
    .line 529
    move-result v1

    .line 530
    goto :goto_4

    .line 531
    :cond_13
    const/4 v1, -0x1

    .line 532
    iput v1, v0, Lmwz;->j:I

    .line 533
    .line 534
    iget-object v1, v0, Lmwz;->a:Landroid/graphics/Rect;

    .line 535
    .line 536
    sget-object v4, Ltrw;->a:Landroid/graphics/RectF;

    .line 537
    .line 538
    invoke-virtual {v3}, Landroid/view/View;->getWidth()I

    .line 539
    .line 540
    .line 541
    move-result v4

    .line 542
    invoke-virtual {v3}, Landroid/view/View;->getHeight()I

    .line 543
    .line 544
    .line 545
    move-result v6

    .line 546
    invoke-virtual {v1, v5, v5, v4, v6}, Landroid/graphics/Rect;->set(IIII)V

    .line 547
    .line 548
    .line 549
    invoke-static {v1, v3, v13}, Ltrw;->l(Landroid/graphics/Rect;Landroid/view/View;Landroid/view/View;)Landroid/view/View;

    .line 550
    .line 551
    .line 552
    invoke-virtual {v1}, Landroid/graphics/Rect;->centerX()I

    .line 553
    .line 554
    .line 555
    move-result v4

    .line 556
    int-to-float v4, v4

    .line 557
    invoke-virtual {v1}, Landroid/graphics/Rect;->centerY()I

    .line 558
    .line 559
    .line 560
    move-result v1

    .line 561
    int-to-float v1, v1

    .line 562
    :goto_4
    iget-object v6, v0, Lmwz;->k:Ltpf;

    .line 563
    .line 564
    iput-object v6, v13, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->B:Ltpf;

    .line 565
    .line 566
    iget-object v6, v0, Lmwz;->b:Ljava/util/function/Supplier;

    .line 567
    .line 568
    invoke-static {v6}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Supplier;)Ljava/lang/Object;

    .line 569
    .line 570
    .line 571
    move-result-object v8

    .line 572
    check-cast v8, Lqxf;

    .line 573
    .line 574
    iget-object v11, v0, Lmwz;->d:Lcom/google/android/libraries/inputmethod/accesspoint/impl/AccessPointDragPopupView;

    .line 575
    .line 576
    invoke-interface {v8, v11}, Lqxf;->A(Landroid/view/View;)Z

    .line 577
    .line 578
    .line 579
    move-result v8

    .line 580
    if-eqz v8, :cond_14

    .line 581
    .line 582
    invoke-virtual {v0}, Lmwz;->a()V

    .line 583
    .line 584
    .line 585
    :cond_14
    const/4 v8, 0x2

    .line 586
    new-array v8, v8, [F

    .line 587
    .line 588
    aput v4, v8, v5

    .line 589
    .line 590
    aput v1, v8, v9

    .line 591
    .line 592
    invoke-static {v8, v13, v7}, Ltrw;->k([FLandroid/view/View;Landroid/view/View;)Landroid/view/View;

    .line 593
    .line 594
    .line 595
    invoke-static {v6}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Supplier;)Ljava/lang/Object;

    .line 596
    .line 597
    .line 598
    move-result-object v11

    .line 599
    check-cast v11, Lqxf;

    .line 600
    .line 601
    iget v12, v0, Lmwz;->c:I

    .line 602
    .line 603
    invoke-interface {v11, v2, v12}, Lqxf;->d(Landroid/content/Context;I)Landroid/view/View;

    .line 604
    .line 605
    .line 606
    move-result-object v2

    .line 607
    move-object v12, v2

    .line 608
    check-cast v12, Lcom/google/android/libraries/inputmethod/accesspoint/impl/AccessPointDragPopupView;

    .line 609
    .line 610
    iput-object v12, v0, Lmwz;->d:Lcom/google/android/libraries/inputmethod/accesspoint/impl/AccessPointDragPopupView;

    .line 611
    .line 612
    invoke-interface {v10}, Lmuj;->e()Lmvd;

    .line 613
    .line 614
    .line 615
    move-result-object v2

    .line 616
    aget v11, v8, v5

    .line 617
    .line 618
    aget v8, v8, v9

    .line 619
    .line 620
    invoke-interface {v10}, Lmuj;->c()Lmtz;

    .line 621
    .line 622
    .line 623
    move-result-object v14

    .line 624
    new-instance v15, Lnrb;

    .line 625
    .line 626
    invoke-direct {v15, v0, v13}, Lnrb;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 627
    .line 628
    .line 629
    iget-object v9, v12, Lcom/google/android/libraries/inputmethod/accesspoint/impl/AccessPointDragPopupView;->d:Landroid/view/View;

    .line 630
    .line 631
    if-eqz v9, :cond_1d

    .line 632
    .line 633
    iput-object v15, v12, Lcom/google/android/libraries/inputmethod/accesspoint/impl/AccessPointDragPopupView;->p:Lnrb;

    .line 634
    .line 635
    invoke-static {v3}, Ltrw;->a(Landroid/view/View;)F

    .line 636
    .line 637
    .line 638
    move-result v9

    .line 639
    iput v9, v12, Lcom/google/android/libraries/inputmethod/accesspoint/impl/AccessPointDragPopupView;->m:F

    .line 640
    .line 641
    invoke-static {v3}, Ltrw;->b(Landroid/view/View;)F

    .line 642
    .line 643
    .line 644
    move-result v9

    .line 645
    iput v9, v12, Lcom/google/android/libraries/inputmethod/accesspoint/impl/AccessPointDragPopupView;->n:F

    .line 646
    .line 647
    invoke-virtual {v12}, Lcom/google/android/libraries/inputmethod/accesspoint/impl/AccessPointDragPopupView;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 648
    .line 649
    .line 650
    move-result-object v9

    .line 651
    invoke-static {}, Ltsh;->w()I

    .line 652
    .line 653
    .line 654
    move-result v15

    .line 655
    invoke-static {}, Ltsh;->x()Ltsh;

    .line 656
    .line 657
    .line 658
    move-result-object v16

    .line 659
    invoke-virtual/range {v16 .. v16}, Ltsh;->r()I

    .line 660
    .line 661
    .line 662
    move-result v7

    .line 663
    if-nez v9, :cond_15

    .line 664
    .line 665
    new-instance v9, Landroid/view/ViewGroup$LayoutParams;

    .line 666
    .line 667
    invoke-direct {v9, v15, v7}, Landroid/view/ViewGroup$LayoutParams;-><init>(II)V

    .line 668
    .line 669
    .line 670
    goto :goto_5

    .line 671
    :cond_15
    iput v7, v9, Landroid/view/ViewGroup$LayoutParams;->height:I

    .line 672
    .line 673
    iput v15, v9, Landroid/view/ViewGroup$LayoutParams;->width:I

    .line 674
    .line 675
    :goto_5
    invoke-virtual {v12, v9}, Lcom/google/android/libraries/inputmethod/accesspoint/impl/AccessPointDragPopupView;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 676
    .line 677
    .line 678
    iget-object v7, v12, Lcom/google/android/libraries/inputmethod/accesspoint/impl/AccessPointDragPopupView;->d:Landroid/view/View;

    .line 679
    .line 680
    if-eqz v7, :cond_1a

    .line 681
    .line 682
    const v9, 0x7f0b03c6

    .line 683
    .line 684
    .line 685
    invoke-virtual {v7, v9}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 686
    .line 687
    .line 688
    move-result-object v7

    .line 689
    check-cast v7, Landroid/widget/ImageView;

    .line 690
    .line 691
    if-eqz v7, :cond_16

    .line 692
    .line 693
    iget v9, v2, Lmvd;->c:I

    .line 694
    .line 695
    if-eqz v9, :cond_16

    .line 696
    .line 697
    invoke-virtual {v12}, Lcom/google/android/libraries/inputmethod/accesspoint/impl/AccessPointDragPopupView;->getContext()Landroid/content/Context;

    .line 698
    .line 699
    .line 700
    move-result-object v15

    .line 701
    invoke-static {v15, v9}, Lslx;->g(Landroid/content/Context;I)I

    .line 702
    .line 703
    .line 704
    move-result v9

    .line 705
    invoke-virtual {v7, v9}, Landroid/widget/ImageView;->setImageResource(I)V

    .line 706
    .line 707
    .line 708
    invoke-virtual {v7, v5}, Landroid/widget/ImageView;->setVisibility(I)V

    .line 709
    .line 710
    .line 711
    :cond_16
    iget-object v7, v12, Lcom/google/android/libraries/inputmethod/accesspoint/impl/AccessPointDragPopupView;->d:Landroid/view/View;

    .line 712
    .line 713
    const v9, 0x7f0b05e9

    .line 714
    .line 715
    .line 716
    invoke-virtual {v7, v9}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 717
    .line 718
    .line 719
    move-result-object v7

    .line 720
    check-cast v7, Landroid/widget/TextView;

    .line 721
    .line 722
    if-eqz v7, :cond_17

    .line 723
    .line 724
    invoke-virtual {v12}, Lcom/google/android/libraries/inputmethod/accesspoint/impl/AccessPointDragPopupView;->getContext()Landroid/content/Context;

    .line 725
    .line 726
    .line 727
    move-result-object v9

    .line 728
    invoke-virtual {v2, v9}, Lmvd;->h(Landroid/content/Context;)Ljava/lang/String;

    .line 729
    .line 730
    .line 731
    move-result-object v9

    .line 732
    invoke-virtual {v7, v9}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 733
    .line 734
    .line 735
    invoke-virtual {v7, v5}, Landroid/widget/TextView;->setVisibility(I)V

    .line 736
    .line 737
    .line 738
    :cond_17
    iget-object v7, v12, Lcom/google/android/libraries/inputmethod/accesspoint/impl/AccessPointDragPopupView;->d:Landroid/view/View;

    .line 739
    .line 740
    const v9, 0x7f0b0083

    .line 741
    .line 742
    .line 743
    invoke-virtual {v7, v9}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 744
    .line 745
    .line 746
    move-result-object v7

    .line 747
    check-cast v7, Landroid/widget/ImageView;

    .line 748
    .line 749
    if-eqz v7, :cond_19

    .line 750
    .line 751
    invoke-virtual {v2}, Lmvd;->q()Z

    .line 752
    .line 753
    .line 754
    move-result v9

    .line 755
    if-eqz v9, :cond_18

    .line 756
    .line 757
    const v9, 0x7f080428

    .line 758
    .line 759
    .line 760
    invoke-virtual {v7, v9}, Landroid/widget/ImageView;->setImageResource(I)V

    .line 761
    .line 762
    .line 763
    invoke-virtual {v7, v5}, Landroid/widget/ImageView;->setVisibility(I)V

    .line 764
    .line 765
    .line 766
    goto :goto_6

    .line 767
    :cond_18
    const/16 v9, 0x8

    .line 768
    .line 769
    invoke-virtual {v7, v9}, Landroid/widget/ImageView;->setVisibility(I)V

    .line 770
    .line 771
    .line 772
    :cond_19
    :goto_6
    iget-object v7, v12, Lcom/google/android/libraries/inputmethod/accesspoint/impl/AccessPointDragPopupView;->d:Landroid/view/View;

    .line 773
    .line 774
    iget v9, v12, Lcom/google/android/libraries/inputmethod/accesspoint/impl/AccessPointDragPopupView;->m:F

    .line 775
    .line 776
    iget v15, v12, Lcom/google/android/libraries/inputmethod/accesspoint/impl/AccessPointDragPopupView;->a:F

    .line 777
    .line 778
    mul-float/2addr v9, v15

    .line 779
    invoke-virtual {v7, v9}, Landroid/view/View;->setScaleX(F)V

    .line 780
    .line 781
    .line 782
    iget-object v7, v12, Lcom/google/android/libraries/inputmethod/accesspoint/impl/AccessPointDragPopupView;->d:Landroid/view/View;

    .line 783
    .line 784
    iget v9, v12, Lcom/google/android/libraries/inputmethod/accesspoint/impl/AccessPointDragPopupView;->n:F

    .line 785
    .line 786
    mul-float/2addr v9, v15

    .line 787
    invoke-virtual {v7, v9}, Landroid/view/View;->setScaleY(F)V

    .line 788
    .line 789
    .line 790
    iget-object v7, v12, Lcom/google/android/libraries/inputmethod/accesspoint/impl/AccessPointDragPopupView;->d:Landroid/view/View;

    .line 791
    .line 792
    const-string v9, "highlighted"

    .line 793
    .line 794
    invoke-virtual {v2, v9}, Lmvd;->g(Ljava/lang/String;)Ljava/lang/Object;

    .line 795
    .line 796
    .line 797
    move-result-object v2

    .line 798
    sget-object v9, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 799
    .line 800
    invoke-static {v2, v9}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 801
    .line 802
    .line 803
    move-result v2

    .line 804
    invoke-virtual {v7, v2}, Landroid/view/View;->setActivated(Z)V

    .line 805
    .line 806
    .line 807
    :cond_1a
    const v2, 0x7f0b0084

    .line 808
    .line 809
    .line 810
    invoke-virtual {v3, v2}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 811
    .line 812
    .line 813
    move-result-object v2

    .line 814
    if-eqz v2, :cond_1b

    .line 815
    .line 816
    new-instance v3, Landroid/graphics/Rect;

    .line 817
    .line 818
    invoke-direct {v3}, Landroid/graphics/Rect;-><init>()V

    .line 819
    .line 820
    .line 821
    invoke-virtual {v2}, Landroid/view/View;->getWidth()I

    .line 822
    .line 823
    .line 824
    move-result v7

    .line 825
    invoke-virtual {v2}, Landroid/view/View;->getHeight()I

    .line 826
    .line 827
    .line 828
    move-result v8

    .line 829
    invoke-virtual {v3, v5, v5, v7, v8}, Landroid/graphics/Rect;->set(IIII)V

    .line 830
    .line 831
    .line 832
    const/4 v7, 0x0

    .line 833
    invoke-static {v3, v2, v7}, Ltrw;->l(Landroid/graphics/Rect;Landroid/view/View;Landroid/view/View;)Landroid/view/View;

    .line 834
    .line 835
    .line 836
    invoke-virtual {v3}, Landroid/graphics/Rect;->centerX()I

    .line 837
    .line 838
    .line 839
    move-result v2

    .line 840
    int-to-float v2, v2

    .line 841
    iput v2, v12, Lcom/google/android/libraries/inputmethod/accesspoint/impl/AccessPointDragPopupView;->f:F

    .line 842
    .line 843
    invoke-virtual {v3}, Landroid/graphics/Rect;->centerY()I

    .line 844
    .line 845
    .line 846
    move-result v2

    .line 847
    int-to-float v2, v2

    .line 848
    iput v2, v12, Lcom/google/android/libraries/inputmethod/accesspoint/impl/AccessPointDragPopupView;->g:F

    .line 849
    .line 850
    goto :goto_7

    .line 851
    :cond_1b
    iput v11, v12, Lcom/google/android/libraries/inputmethod/accesspoint/impl/AccessPointDragPopupView;->f:F

    .line 852
    .line 853
    iput v8, v12, Lcom/google/android/libraries/inputmethod/accesspoint/impl/AccessPointDragPopupView;->g:F

    .line 854
    .line 855
    :goto_7
    const/4 v2, 0x0

    .line 856
    iput v2, v12, Lcom/google/android/libraries/inputmethod/accesspoint/impl/AccessPointDragPopupView;->k:F

    .line 857
    .line 858
    iput v2, v12, Lcom/google/android/libraries/inputmethod/accesspoint/impl/AccessPointDragPopupView;->l:F

    .line 859
    .line 860
    iput-boolean v5, v12, Lcom/google/android/libraries/inputmethod/accesspoint/impl/AccessPointDragPopupView;->h:Z

    .line 861
    .line 862
    iget-object v2, v12, Lcom/google/android/libraries/inputmethod/accesspoint/impl/AccessPointDragPopupView;->d:Landroid/view/View;

    .line 863
    .line 864
    invoke-virtual {v2, v5}, Landroid/view/View;->setVisibility(I)V

    .line 865
    .line 866
    .line 867
    iget-object v2, v12, Lcom/google/android/libraries/inputmethod/accesspoint/impl/AccessPointDragPopupView;->e:Lmxe;

    .line 868
    .line 869
    if-eqz v2, :cond_1c

    .line 870
    .line 871
    invoke-virtual {v2, v14, v5}, Lmxe;->b(Lmtz;Z)V

    .line 872
    .line 873
    .line 874
    :cond_1c
    invoke-virtual {v12}, Lcom/google/android/libraries/inputmethod/accesspoint/impl/AccessPointDragPopupView;->a()V

    .line 875
    .line 876
    .line 877
    :cond_1d
    invoke-static {v6}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Supplier;)Ljava/lang/Object;

    .line 878
    .line 879
    .line 880
    move-result-object v2

    .line 881
    move-object v11, v2

    .line 882
    check-cast v11, Lqxf;

    .line 883
    .line 884
    const/4 v15, 0x0

    .line 885
    const/16 v16, 0x0

    .line 886
    .line 887
    const/4 v14, 0x0

    .line 888
    invoke-interface/range {v11 .. v16}, Lqxf;->E(Landroid/view/View;Landroid/view/View;III)V

    .line 889
    .line 890
    .line 891
    invoke-interface {v10}, Lmuj;->k()V

    .line 892
    .line 893
    .line 894
    invoke-virtual {v0, v4, v1}, Lmwz;->b(FF)V

    .line 895
    .line 896
    .line 897
    goto :goto_8

    .line 898
    :pswitch_3
    iget-boolean v1, v0, Lmyl;->y:Z

    .line 899
    .line 900
    if-eqz v1, :cond_22

    .line 901
    .line 902
    invoke-virtual {v0}, Lmyl;->M()Z

    .line 903
    .line 904
    .line 905
    move-result v1

    .line 906
    if-eqz v1, :cond_1e

    .line 907
    .line 908
    iget-object v0, v0, Lmyl;->r:Lmyf;

    .line 909
    .line 910
    invoke-virtual {v0}, Lmyf;->F()V

    .line 911
    .line 912
    .line 913
    goto :goto_8

    .line 914
    :cond_1e
    iget-boolean v1, v0, Lmyl;->o:Z

    .line 915
    .line 916
    if-nez v1, :cond_1f

    .line 917
    .line 918
    sget-object v1, Lpvy;->b:Lpvy;

    .line 919
    .line 920
    const/4 v2, 0x1

    .line 921
    invoke-virtual {v0, v2, v5, v1, v2}, Lmyl;->B(ZZLpvy;Z)V

    .line 922
    .line 923
    .line 924
    :cond_1f
    iget-object v0, v0, Lmyl;->r:Lmyf;

    .line 925
    .line 926
    invoke-virtual {v0}, Lmyf;->F()V

    .line 927
    .line 928
    .line 929
    goto :goto_8

    .line 930
    :pswitch_4
    iget-boolean v1, v0, Lmyl;->y:Z

    .line 931
    .line 932
    if-eqz v1, :cond_22

    .line 933
    .line 934
    const/4 v2, 0x1

    .line 935
    invoke-virtual {v0, v2, v2}, Lmyl;->x(ZZ)V

    .line 936
    .line 937
    .line 938
    goto :goto_8

    .line 939
    :pswitch_5
    iget-object v0, v2, Lqey;->e:Ljava/lang/Object;

    .line 940
    .line 941
    instance-of v1, v0, Ljava/lang/Runnable;

    .line 942
    .line 943
    if-eqz v1, :cond_22

    .line 944
    .line 945
    check-cast v0, Ljava/lang/Runnable;

    .line 946
    .line 947
    invoke-interface {v0}, Ljava/lang/Runnable;->run()V

    .line 948
    .line 949
    .line 950
    goto :goto_8

    .line 951
    :pswitch_6
    invoke-direct {v0}, Lmyl;->U()Z

    .line 952
    .line 953
    .line 954
    move-result v1

    .line 955
    if-eqz v1, :cond_22

    .line 956
    .line 957
    iget-object v1, v2, Lqey;->e:Ljava/lang/Object;

    .line 958
    .line 959
    check-cast v1, Ljava/lang/Boolean;

    .line 960
    .line 961
    if-eqz v1, :cond_20

    .line 962
    .line 963
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 964
    .line 965
    .line 966
    move-result v1

    .line 967
    if-eqz v1, :cond_21

    .line 968
    .line 969
    :cond_20
    iget-object v1, v0, Lmyl;->c:Lmzl;

    .line 970
    .line 971
    iget-object v1, v1, Lmzl;->a:Lqhw;

    .line 972
    .line 973
    sget-object v2, Lmzm;->h:Lmzm;

    .line 974
    .line 975
    new-array v3, v5, [Ljava/lang/Object;

    .line 976
    .line 977
    invoke-interface {v1, v2, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 978
    .line 979
    .line 980
    :cond_21
    const/4 v2, 0x1

    .line 981
    invoke-virtual {v0, v2}, Lmyl;->F(Z)V

    .line 982
    .line 983
    .line 984
    goto :goto_8

    .line 985
    :pswitch_7
    invoke-virtual {v0, v5}, Lmyl;->F(Z)V

    .line 986
    .line 987
    .line 988
    :cond_22
    :goto_8
    const/4 v2, 0x1

    .line 989
    goto :goto_a

    .line 990
    :pswitch_8
    move v2, v9

    .line 991
    invoke-direct {v0, v2}, Lmyl;->T(Z)V

    .line 992
    .line 993
    .line 994
    goto :goto_a

    .line 995
    :pswitch_9
    move v2, v9

    .line 996
    invoke-direct {v0, v5}, Lmyl;->T(Z)V
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    .line 997
    .line 998
    .line 999
    goto :goto_a

    .line 1000
    :cond_23
    :goto_9
    :pswitch_a
    move v2, v9

    .line 1001
    :goto_a
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 1002
    .line 1003
    .line 1004
    move v3, v2

    .line 1005
    goto :goto_c

    .line 1006
    :goto_b
    if-nez v1, :cond_25

    .line 1007
    .line 1008
    const/16 v1, -0x2791

    .line 1009
    .line 1010
    if-eq v6, v1, :cond_24

    .line 1011
    .line 1012
    const/16 v1, -0x278b

    .line 1013
    .line 1014
    if-eq v6, v1, :cond_24

    .line 1015
    .line 1016
    const/16 v1, -0x2785

    .line 1017
    .line 1018
    if-eq v6, v1, :cond_24

    .line 1019
    .line 1020
    const/16 v1, -0x2778

    .line 1021
    .line 1022
    if-eq v6, v1, :cond_24

    .line 1023
    .line 1024
    const/16 v1, -0x2714

    .line 1025
    .line 1026
    if-ne v6, v1, :cond_25

    .line 1027
    .line 1028
    :cond_24
    :try_start_5
    iget-object v0, v0, Lmyl;->r:Lmyf;

    .line 1029
    .line 1030
    invoke-virtual {v0, v5}, Lmyf;->z(Z)V
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_0

    .line 1031
    .line 1032
    .line 1033
    :cond_25
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 1034
    .line 1035
    .line 1036
    move v3, v5

    .line 1037
    :goto_c
    return v3

    .line 1038
    :catchall_0
    move-exception v0

    .line 1039
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 1040
    .line 1041
    .line 1042
    throw v0

    .line 1043
    :pswitch_data_0
    .packed-switch -0x9c4d
        :pswitch_a
        :pswitch_a
        :pswitch_9
        :pswitch_8
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_0
        :pswitch_2
        :pswitch_1
    .end packed-switch
.end method

.method public final n()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final o()Landroid/animation/Animator;
    .locals 3

    .line 1
    iget-object p0, p0, Lmyl;->r:Lmyf;

    .line 2
    .line 3
    iget-object v0, p0, Lmyf;->j:Lmuo;

    .line 4
    .line 5
    check-cast v0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;

    .line 6
    .line 7
    const/4 v1, 0x0

    .line 8
    if-eqz v0, :cond_1

    .line 9
    .line 10
    invoke-static {}, Lskm;->h()Z

    .line 11
    .line 12
    .line 13
    move-result v2

    .line 14
    if-eqz v2, :cond_1

    .line 15
    .line 16
    iget-boolean p0, p0, Lmyf;->p:Z

    .line 17
    .line 18
    if-eqz p0, :cond_0

    .line 19
    .line 20
    const/16 p0, 0xc8

    .line 21
    .line 22
    invoke-static {v0, p0}, Lotv;->i(Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;I)Landroid/animation/Animator;

    .line 23
    .line 24
    .line 25
    move-result-object v1

    .line 26
    goto :goto_0

    .line 27
    :cond_0
    invoke-static {v0}, Lotv;->j(Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;)Landroid/animation/Animator;

    .line 28
    .line 29
    .line 30
    move-result-object v1

    .line 31
    :cond_1
    :goto_0
    return-object v1
.end method

.method public final p()Landroid/animation/Animator;
    .locals 1

    .line 1
    iget-object p0, p0, Lmyl;->r:Lmyf;

    .line 2
    .line 3
    iget-object p0, p0, Lmyf;->j:Lmuo;

    .line 4
    .line 5
    check-cast p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;

    .line 6
    .line 7
    if-eqz p0, :cond_0

    .line 8
    .line 9
    invoke-static {}, Lskm;->h()Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-eqz v0, :cond_0

    .line 14
    .line 15
    invoke-static {p0}, Lotv;->h(Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;)Landroid/animation/Animator;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    goto :goto_0

    .line 20
    :cond_0
    const/4 p0, 0x0

    .line 21
    :goto_0
    return-object p0
.end method

.method public final q()V
    .locals 8

    .line 1
    sget-boolean v0, Lmqs;->a:Z

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-nez v0, :cond_0

    .line 5
    .line 6
    invoke-virtual {p0}, Lmyl;->f()Lmrd;

    .line 7
    .line 8
    .line 9
    move-result-object v0

    .line 10
    const v2, 0x7f1401ac

    .line 11
    .line 12
    .line 13
    new-array v3, v1, [Ljava/lang/Object;

    .line 14
    .line 15
    invoke-interface {v0, v2, v3}, Lmrd;->e(I[Ljava/lang/Object;)V

    .line 16
    .line 17
    .line 18
    :cond_0
    invoke-virtual {p0, v1}, Lmyl;->F(Z)V

    .line 19
    .line 20
    .line 21
    iget-boolean v0, p0, Lmyl;->o:Z

    .line 22
    .line 23
    const/4 v2, 0x1

    .line 24
    if-nez v0, :cond_2

    .line 25
    .line 26
    invoke-virtual {p0}, Lmyl;->M()Z

    .line 27
    .line 28
    .line 29
    move-result v0

    .line 30
    if-eqz v0, :cond_1

    .line 31
    .line 32
    sget-object v0, Lpvy;->b:Lpvy;

    .line 33
    .line 34
    invoke-virtual {p0, v0}, Lmyl;->E(Lpvy;)V

    .line 35
    .line 36
    .line 37
    :cond_1
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 38
    .line 39
    .line 40
    move-result-object v0

    .line 41
    sget-object v3, Lqgi;->b:Lqgi;

    .line 42
    .line 43
    invoke-virtual {v0, v2, v3}, Loki;->ai(ZLqgi;)V

    .line 44
    .line 45
    .line 46
    :cond_2
    iget-object v0, p0, Lmyl;->c:Lmzl;

    .line 47
    .line 48
    invoke-virtual {v0}, Lmzl;->a()Lj$/time/Duration;

    .line 49
    .line 50
    .line 51
    move-result-object v3

    .line 52
    sget-object v4, Lj$/time/Duration;->ZERO:Lj$/time/Duration;

    .line 53
    .line 54
    invoke-virtual {v3, v4}, Lj$/time/Duration;->equals(Ljava/lang/Object;)Z

    .line 55
    .line 56
    .line 57
    move-result v4

    .line 58
    if-nez v4, :cond_4

    .line 59
    .line 60
    iget-object v4, v0, Lmzl;->a:Lqhw;

    .line 61
    .line 62
    sget-object v5, Lmzn;->a:Lmzn;

    .line 63
    .line 64
    invoke-virtual {v3}, Lj$/time/Duration;->toMillis()J

    .line 65
    .line 66
    .line 67
    move-result-wide v6

    .line 68
    invoke-interface {v4, v5, v6, v7}, Lqhw;->p(Lqif;J)V

    .line 69
    .line 70
    .line 71
    iget-boolean v5, v0, Lmzl;->d:Z

    .line 72
    .line 73
    if-nez v5, :cond_3

    .line 74
    .line 75
    sget-object v5, Lmzn;->c:Lmzn;

    .line 76
    .line 77
    invoke-virtual {v3}, Lj$/time/Duration;->toMillis()J

    .line 78
    .line 79
    .line 80
    move-result-wide v6

    .line 81
    invoke-interface {v4, v5, v6, v7}, Lqhw;->p(Lqif;J)V

    .line 82
    .line 83
    .line 84
    goto :goto_0

    .line 85
    :cond_3
    iput-boolean v1, v0, Lmzl;->d:Z

    .line 86
    .line 87
    :goto_0
    const-wide/16 v3, -0x1

    .line 88
    .line 89
    iput-wide v3, v0, Lmzl;->c:J

    .line 90
    .line 91
    :cond_4
    invoke-direct {p0}, Lmyl;->S()V

    .line 92
    .line 93
    .line 94
    iget-object p0, p0, Lmyl;->q:Lmyp;

    .line 95
    .line 96
    if-eqz p0, :cond_5

    .line 97
    .line 98
    iget-boolean v0, p0, Lmyp;->e:Z

    .line 99
    .line 100
    if-eqz v0, :cond_5

    .line 101
    .line 102
    invoke-virtual {p0, v2, v1}, Lmyp;->b(ZZ)V

    .line 103
    .line 104
    .line 105
    invoke-virtual {p0}, Lmyp;->a()V

    .line 106
    .line 107
    .line 108
    :cond_5
    invoke-static {v1}, Lmvm;->d(Z)V

    .line 109
    .line 110
    .line 111
    return-void
.end method

.method public final s()V
    .locals 3

    .line 1
    invoke-direct {p0}, Lmyl;->Q()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x1

    .line 5
    iput-boolean v0, p0, Lmyl;->h:Z

    .line 6
    .line 7
    new-instance v0, Lmvn;

    .line 8
    .line 9
    const/16 v1, 0xc

    .line 10
    .line 11
    invoke-direct {v0, p0, v1}, Lmvn;-><init>(Ljava/lang/Object;I)V

    .line 12
    .line 13
    .line 14
    iput-object v0, p0, Lmyl;->m:Ljava/lang/Runnable;

    .line 15
    .line 16
    sget-object p0, Lmyl;->s:Lj$/time/Duration;

    .line 17
    .line 18
    invoke-virtual {p0}, Lj$/time/Duration;->toMillis()J

    .line 19
    .line 20
    .line 21
    move-result-wide v1

    .line 22
    invoke-static {v0, v1, v2}, Lvmf;->d(Ljava/lang/Runnable;J)V

    .line 23
    .line 24
    .line 25
    return-void
.end method

.method public final t(ILjava/lang/String;)Lmul;
    .locals 5

    .line 1
    if-nez p1, :cond_1

    .line 2
    .line 3
    iget-object p1, p0, Lmyl;->f:Landroid/util/SparseArray;

    .line 4
    .line 5
    invoke-virtual {p1}, Landroid/util/SparseArray;->size()I

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    const/4 v1, 0x0

    .line 10
    move v2, v1

    .line 11
    :goto_0
    if-ge v2, v0, :cond_0

    .line 12
    .line 13
    invoke-virtual {p1, v2}, Landroid/util/SparseArray;->valueAt(I)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object v3

    .line 17
    check-cast v3, Lmul;

    .line 18
    .line 19
    invoke-interface {v3}, Lmul;->f()Ljava/lang/String;

    .line 20
    .line 21
    .line 22
    move-result-object v4

    .line 23
    invoke-virtual {p2, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 24
    .line 25
    .line 26
    move-result v4

    .line 27
    if-nez v4, :cond_2

    .line 28
    .line 29
    add-int/lit8 v2, v2, 0x1

    .line 30
    .line 31
    goto :goto_0

    .line 32
    :cond_0
    move p1, v1

    .line 33
    :cond_1
    iget-object p0, p0, Lmyl;->f:Landroid/util/SparseArray;

    .line 34
    .line 35
    invoke-virtual {p0, p1}, Landroid/util/SparseArray;->get(I)Ljava/lang/Object;

    .line 36
    .line 37
    .line 38
    move-result-object p0

    .line 39
    move-object v3, p0

    .line 40
    check-cast v3, Lmul;

    .line 41
    .line 42
    :cond_2
    return-object v3
.end method

.method public final u(ILmvd;Z)V
    .locals 6

    .line 1
    iget-object v0, p2, Lmvd;->b:Ljava/lang/String;

    .line 2
    .line 3
    invoke-virtual {p0, p1, v0}, Lmyl;->t(ILjava/lang/String;)Lmul;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    invoke-interface {v1, p2, p3}, Lmul;->g(Lmvd;Z)V

    .line 10
    .line 11
    .line 12
    goto :goto_3

    .line 13
    :cond_0
    sget-object v1, Lmyl;->a:Lxhg;

    .line 14
    .line 15
    invoke-virtual {v1}, Lxgw;->d()Lxhu;

    .line 16
    .line 17
    .line 18
    move-result-object v1

    .line 19
    check-cast v1, Lxhd;

    .line 20
    .line 21
    const/16 v2, 0x451

    .line 22
    .line 23
    const-string v3, "AccessPointsManager.java"

    .line 24
    .line 25
    const-string v4, "com/google/android/libraries/inputmethod/accesspoint/impl/AccessPointsManager"

    .line 26
    .line 27
    const-string v5, "addAccessPoint"

    .line 28
    .line 29
    invoke-interface {v1, v4, v5, v2, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 30
    .line 31
    .line 32
    move-result-object v1

    .line 33
    check-cast v1, Lxhd;

    .line 34
    .line 35
    invoke-virtual {p0}, Lmyl;->O()V

    .line 36
    .line 37
    .line 38
    sget-object v2, Lslj;->a:Ljava/util/Map;

    .line 39
    .line 40
    if-nez p1, :cond_1

    .line 41
    .line 42
    const-string v2, "0"

    .line 43
    .line 44
    goto :goto_0

    .line 45
    :cond_1
    invoke-static {p1}, Ljava/lang/Integer;->toHexString(I)Ljava/lang/String;

    .line 46
    .line 47
    .line 48
    move-result-object v2

    .line 49
    invoke-static {v2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 50
    .line 51
    .line 52
    move-result-object v2

    .line 53
    const-string v3, "#0x"

    .line 54
    .line 55
    invoke-virtual {v3, v2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 56
    .line 57
    .line 58
    move-result-object v2

    .line 59
    :goto_0
    const-string v3, "The holder controller %s is not registered"

    .line 60
    .line 61
    invoke-interface {v1, v3, v2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 62
    .line 63
    .line 64
    const/4 v1, 0x0

    .line 65
    if-eqz p3, :cond_2

    .line 66
    .line 67
    invoke-virtual {p2, v1}, Lmvd;->i(Z)V

    .line 68
    .line 69
    .line 70
    goto :goto_3

    .line 71
    :cond_2
    iget-object p0, p0, Lmyl;->g:Landroid/util/SparseArray;

    .line 72
    .line 73
    invoke-virtual {p0, p1}, Landroid/util/SparseArray;->get(I)Ljava/lang/Object;

    .line 74
    .line 75
    .line 76
    move-result-object p3

    .line 77
    check-cast p3, Ljava/util/List;

    .line 78
    .line 79
    if-nez p3, :cond_3

    .line 80
    .line 81
    new-instance p3, Ljava/util/ArrayList;

    .line 82
    .line 83
    invoke-direct {p3}, Ljava/util/ArrayList;-><init>()V

    .line 84
    .line 85
    .line 86
    invoke-virtual {p0, p1, p3}, Landroid/util/SparseArray;->put(ILjava/lang/Object;)V

    .line 87
    .line 88
    .line 89
    goto :goto_2

    .line 90
    :cond_3
    :goto_1
    invoke-interface {p3}, Ljava/util/List;->size()I

    .line 91
    .line 92
    .line 93
    move-result p0

    .line 94
    if-ge v1, p0, :cond_5

    .line 95
    .line 96
    invoke-interface {p3, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 97
    .line 98
    .line 99
    move-result-object p0

    .line 100
    check-cast p0, Lmvd;

    .line 101
    .line 102
    iget-object p0, p0, Lmvd;->b:Ljava/lang/String;

    .line 103
    .line 104
    invoke-virtual {v0, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 105
    .line 106
    .line 107
    move-result p0

    .line 108
    if-eqz p0, :cond_4

    .line 109
    .line 110
    invoke-interface {p3, v1}, Ljava/util/List;->remove(I)Ljava/lang/Object;

    .line 111
    .line 112
    .line 113
    goto :goto_2

    .line 114
    :cond_4
    add-int/lit8 v1, v1, 0x1

    .line 115
    .line 116
    goto :goto_1

    .line 117
    :cond_5
    :goto_2
    invoke-interface {p3, p2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 118
    .line 119
    .line 120
    :goto_3
    return-void
.end method

.method public final v()V
    .locals 1

    .line 1
    invoke-direct {p0}, Lmyl;->Q()V

    .line 2
    .line 3
    .line 4
    iget-object p0, p0, Lmyl;->r:Lmyf;

    .line 5
    .line 6
    const/4 v0, 0x0

    .line 7
    invoke-virtual {p0, v0, v0}, Lmyf;->y(ZZ)V

    .line 8
    .line 9
    .line 10
    return-void
.end method

.method public final w()V
    .locals 1

    .line 1
    invoke-direct {p0}, Lmyl;->R()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    invoke-virtual {p0, v0, v0}, Lmyl;->x(ZZ)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final x(ZZ)V
    .locals 1

    .line 1
    iget-boolean v0, p0, Lmyl;->o:Z

    .line 2
    .line 3
    if-nez v0, :cond_1

    .line 4
    .line 5
    iget-boolean v0, p0, Lmyl;->h:Z

    .line 6
    .line 7
    if-nez v0, :cond_0

    .line 8
    .line 9
    invoke-direct {p0}, Lmyl;->Q()V

    .line 10
    .line 11
    .line 12
    iget-object p0, p0, Lmyl;->r:Lmyf;

    .line 13
    .line 14
    invoke-virtual {p0, p1, p2}, Lmyf;->y(ZZ)V

    .line 15
    .line 16
    .line 17
    goto :goto_0

    .line 18
    :cond_0
    iget-object p0, p0, Lmyl;->r:Lmyf;

    .line 19
    .line 20
    invoke-virtual {p0, p1}, Lmyf;->z(Z)V

    .line 21
    .line 22
    .line 23
    goto :goto_0

    .line 24
    :cond_1
    iget-object p0, p0, Lmyl;->r:Lmyf;

    .line 25
    .line 26
    invoke-virtual {p0, p1}, Lmyf;->z(Z)V

    .line 27
    .line 28
    .line 29
    :goto_0
    return-void
.end method

.method public final y(Lmvd;I)V
    .locals 21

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
    const/4 v3, 0x2

    .line 8
    const/4 v4, 0x1

    .line 9
    if-eq v2, v4, :cond_0

    .line 10
    .line 11
    if-ne v2, v3, :cond_1

    .line 12
    .line 13
    move v2, v3

    .line 14
    :cond_0
    iget-object v5, v0, Lmyl;->r:Lmyf;

    .line 15
    .line 16
    iget-boolean v5, v5, Lmyf;->o:Z

    .line 17
    .line 18
    if-eqz v5, :cond_1

    .line 19
    .line 20
    iget-object v5, v0, Lmyl;->c:Lmzl;

    .line 21
    .line 22
    invoke-virtual {v5}, Lmzl;->a()Lj$/time/Duration;

    .line 23
    .line 24
    .line 25
    move-result-object v6

    .line 26
    sget-object v7, Lj$/time/Duration;->ZERO:Lj$/time/Duration;

    .line 27
    .line 28
    invoke-virtual {v6, v7}, Lj$/time/Duration;->equals(Ljava/lang/Object;)Z

    .line 29
    .line 30
    .line 31
    move-result v7

    .line 32
    if-nez v7, :cond_1

    .line 33
    .line 34
    iput-boolean v4, v5, Lmzl;->d:Z

    .line 35
    .line 36
    iget-object v5, v5, Lmzl;->a:Lqhw;

    .line 37
    .line 38
    sget-object v7, Lmzn;->b:Lmzn;

    .line 39
    .line 40
    invoke-virtual {v6}, Lj$/time/Duration;->toMillis()J

    .line 41
    .line 42
    .line 43
    move-result-wide v8

    .line 44
    invoke-interface {v5, v7, v8, v9}, Lqhw;->p(Lqif;J)V

    .line 45
    .line 46
    .line 47
    :cond_1
    const-string v5, "closeAction"

    .line 48
    .line 49
    invoke-virtual {v1, v5}, Lmvd;->g(Ljava/lang/String;)Ljava/lang/Object;

    .line 50
    .line 51
    .line 52
    move-result-object v5

    .line 53
    sget-object v6, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 54
    .line 55
    if-eq v5, v6, :cond_15

    .line 56
    .line 57
    invoke-virtual {v1}, Lmvd;->p()Z

    .line 58
    .line 59
    .line 60
    move-result v5

    .line 61
    if-nez v5, :cond_15

    .line 62
    .line 63
    if-eqz v2, :cond_15

    .line 64
    .line 65
    const/4 v5, 0x4

    .line 66
    if-ne v2, v5, :cond_3

    .line 67
    .line 68
    iget-object v6, v0, Lmyl;->f:Landroid/util/SparseArray;

    .line 69
    .line 70
    const v7, 0x7f0b04ff

    .line 71
    .line 72
    .line 73
    invoke-virtual {v6, v7}, Landroid/util/SparseArray;->get(I)Ljava/lang/Object;

    .line 74
    .line 75
    .line 76
    move-result-object v6

    .line 77
    check-cast v6, Lmul;

    .line 78
    .line 79
    if-eqz v6, :cond_2

    .line 80
    .line 81
    invoke-interface {v6}, Lmul;->f()Ljava/lang/String;

    .line 82
    .line 83
    .line 84
    move-result-object v6

    .line 85
    goto :goto_0

    .line 86
    :cond_2
    const/4 v6, 0x0

    .line 87
    :goto_0
    iget-object v7, v1, Lmvd;->b:Ljava/lang/String;

    .line 88
    .line 89
    invoke-virtual {v7, v6}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 90
    .line 91
    .line 92
    move-result v6

    .line 93
    if-eqz v6, :cond_15

    .line 94
    .line 95
    :cond_3
    iget-object v6, v0, Lmyl;->c:Lmzl;

    .line 96
    .line 97
    iget-object v1, v1, Lmvd;->b:Ljava/lang/String;

    .line 98
    .line 99
    iget-boolean v7, v0, Lmyl;->h:Z

    .line 100
    .line 101
    invoke-static {}, Lmtu;->e()Z

    .line 102
    .line 103
    .line 104
    move-result v8

    .line 105
    if-eqz v8, :cond_4

    .line 106
    .line 107
    sget-object v8, Lmuv;->b:Lmuv;

    .line 108
    .line 109
    goto :goto_1

    .line 110
    :cond_4
    sget-object v8, Lmuv;->a:Lmuv;

    .line 111
    .line 112
    :goto_1
    iget-object v9, v6, Lmzl;->a:Lqhw;

    .line 113
    .line 114
    sget-object v10, Lmzm;->a:Lmzm;

    .line 115
    .line 116
    new-instance v11, Lmzi;

    .line 117
    .line 118
    invoke-direct {v11}, Ljava/lang/Object;-><init>()V

    .line 119
    .line 120
    .line 121
    if-eqz v1, :cond_14

    .line 122
    .line 123
    iput-object v1, v11, Lmzi;->a:Ljava/lang/String;

    .line 124
    .line 125
    if-ne v2, v4, :cond_5

    .line 126
    .line 127
    move v13, v4

    .line 128
    goto :goto_2

    .line 129
    :cond_5
    const/4 v13, 0x0

    .line 130
    :goto_2
    iput-boolean v13, v11, Lmzi;->b:Z

    .line 131
    .line 132
    iget-byte v13, v11, Lmzi;->i:B

    .line 133
    .line 134
    iput v2, v11, Lmzi;->c:I

    .line 135
    .line 136
    or-int/lit8 v13, v13, 0x3

    .line 137
    .line 138
    int-to-byte v13, v13

    .line 139
    iput-byte v13, v11, Lmzi;->i:B

    .line 140
    .line 141
    invoke-virtual {v11}, Lmzi;->a()Lmzo;

    .line 142
    .line 143
    .line 144
    move-result-object v13

    .line 145
    invoke-virtual {v13, v7}, Lmzo;->c(Z)V

    .line 146
    .line 147
    .line 148
    invoke-static {}, Lmzl;->b()Z

    .line 149
    .line 150
    .line 151
    move-result v7

    .line 152
    invoke-virtual {v11}, Lmzi;->a()Lmzo;

    .line 153
    .line 154
    .line 155
    move-result-object v13

    .line 156
    invoke-virtual {v13, v7}, Lmzo;->b(Z)V

    .line 157
    .line 158
    .line 159
    iput-object v8, v11, Lmzi;->f:Lmuv;

    .line 160
    .line 161
    iget-boolean v7, v6, Lmzl;->e:Z

    .line 162
    .line 163
    iput-boolean v7, v11, Lmzi;->g:Z

    .line 164
    .line 165
    iget-byte v7, v11, Lmzi;->i:B

    .line 166
    .line 167
    or-int/2addr v7, v5

    .line 168
    int-to-byte v7, v7

    .line 169
    iput-byte v7, v11, Lmzi;->i:B

    .line 170
    .line 171
    invoke-virtual {v6}, Lmzl;->a()Lj$/time/Duration;

    .line 172
    .line 173
    .line 174
    move-result-object v7

    .line 175
    if-eqz v7, :cond_13

    .line 176
    .line 177
    iput-object v7, v11, Lmzi;->h:Lj$/time/Duration;

    .line 178
    .line 179
    iget-object v7, v11, Lmzi;->d:Lmzo;

    .line 180
    .line 181
    if-eqz v7, :cond_6

    .line 182
    .line 183
    invoke-virtual {v7}, Lmzo;->a()Lmzp;

    .line 184
    .line 185
    .line 186
    move-result-object v7

    .line 187
    iput-object v7, v11, Lmzi;->e:Lmzp;

    .line 188
    .line 189
    goto :goto_3

    .line 190
    :cond_6
    iget-object v7, v11, Lmzi;->e:Lmzp;

    .line 191
    .line 192
    if-nez v7, :cond_7

    .line 193
    .line 194
    new-instance v7, Lmzo;

    .line 195
    .line 196
    invoke-direct {v7}, Ljava/lang/Object;-><init>()V

    .line 197
    .line 198
    .line 199
    invoke-virtual {v7}, Lmzo;->a()Lmzp;

    .line 200
    .line 201
    .line 202
    move-result-object v7

    .line 203
    iput-object v7, v11, Lmzi;->e:Lmzp;

    .line 204
    .line 205
    :cond_7
    :goto_3
    iget-byte v7, v11, Lmzi;->i:B

    .line 206
    .line 207
    const/4 v8, 0x7

    .line 208
    if-ne v7, v8, :cond_c

    .line 209
    .line 210
    iget-object v14, v11, Lmzi;->a:Ljava/lang/String;

    .line 211
    .line 212
    if-eqz v14, :cond_c

    .line 213
    .line 214
    iget-object v7, v11, Lmzi;->f:Lmuv;

    .line 215
    .line 216
    if-eqz v7, :cond_c

    .line 217
    .line 218
    iget-object v8, v11, Lmzi;->h:Lj$/time/Duration;

    .line 219
    .line 220
    if-eqz v8, :cond_c

    .line 221
    .line 222
    new-instance v13, Lmzj;

    .line 223
    .line 224
    iget-boolean v15, v11, Lmzi;->b:Z

    .line 225
    .line 226
    const/16 p1, 0x0

    .line 227
    .line 228
    iget v12, v11, Lmzi;->c:I

    .line 229
    .line 230
    iget-object v5, v11, Lmzi;->e:Lmzp;

    .line 231
    .line 232
    iget-boolean v11, v11, Lmzi;->g:Z

    .line 233
    .line 234
    move-object/from16 v17, v5

    .line 235
    .line 236
    move-object/from16 v18, v7

    .line 237
    .line 238
    move-object/from16 v20, v8

    .line 239
    .line 240
    move/from16 v19, v11

    .line 241
    .line 242
    move/from16 v16, v12

    .line 243
    .line 244
    invoke-direct/range {v13 .. v20}, Lmzj;-><init>(Ljava/lang/String;ZILmzp;Lmuv;ZLj$/time/Duration;)V

    .line 245
    .line 246
    .line 247
    new-array v5, v4, [Ljava/lang/Object;

    .line 248
    .line 249
    aput-object v13, v5, p1

    .line 250
    .line 251
    invoke-interface {v9, v10, v5}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 252
    .line 253
    .line 254
    iget-boolean v5, v6, Lmzl;->g:Z

    .line 255
    .line 256
    if-nez v5, :cond_9

    .line 257
    .line 258
    if-ne v2, v4, :cond_9

    .line 259
    .line 260
    iget-object v5, v6, Lmzl;->f:Lj$/time/Instant;

    .line 261
    .line 262
    if-eqz v5, :cond_8

    .line 263
    .line 264
    sget-object v5, Lmzn;->d:Lmzn;

    .line 265
    .line 266
    sget-object v7, Lj$/time/temporal/ChronoUnit;->MILLIS:Lj$/time/temporal/ChronoUnit;

    .line 267
    .line 268
    iget-object v8, v6, Lmzl;->f:Lj$/time/Instant;

    .line 269
    .line 270
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 271
    .line 272
    .line 273
    move-result-object v10

    .line 274
    invoke-virtual {v7, v8, v10}, Lj$/time/temporal/ChronoUnit;->between(Lj$/time/temporal/Temporal;Lj$/time/temporal/Temporal;)J

    .line 275
    .line 276
    .line 277
    move-result-wide v7

    .line 278
    invoke-interface {v9, v5, v7, v8}, Lqhw;->p(Lqif;J)V

    .line 279
    .line 280
    .line 281
    iput-boolean v4, v6, Lmzl;->g:Z

    .line 282
    .line 283
    :cond_8
    move v5, v4

    .line 284
    goto :goto_4

    .line 285
    :cond_9
    move v5, v2

    .line 286
    :goto_4
    iget-object v0, v0, Lmyl;->w:Lmvk;

    .line 287
    .line 288
    if-eq v5, v4, :cond_a

    .line 289
    .line 290
    if-eq v5, v3, :cond_a

    .line 291
    .line 292
    const/4 v4, 0x4

    .line 293
    if-ne v2, v4, :cond_15

    .line 294
    .line 295
    :cond_a
    iget-object v2, v0, Lmvk;->b:Ljava/util/Map;

    .line 296
    .line 297
    new-instance v4, Lmrx;

    .line 298
    .line 299
    invoke-direct {v4, v3}, Lmrx;-><init>(I)V

    .line 300
    .line 301
    .line 302
    invoke-static {v2, v1, v4}, Lj$/util/Map$-EL;->computeIfAbsent(Ljava/util/Map;Ljava/lang/Object;Ljava/util/function/Function;)Ljava/lang/Object;

    .line 303
    .line 304
    .line 305
    move-result-object v1

    .line 306
    check-cast v1, Ljava/util/ArrayDeque;

    .line 307
    .line 308
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 309
    .line 310
    .line 311
    move-result-object v3

    .line 312
    invoke-virtual {v3}, Lj$/time/Instant;->toEpochMilli()J

    .line 313
    .line 314
    .line 315
    move-result-wide v3

    .line 316
    invoke-virtual {v1}, Ljava/util/ArrayDeque;->size()I

    .line 317
    .line 318
    .line 319
    move-result v5

    .line 320
    add-int/lit8 v5, v5, -0x13

    .line 321
    .line 322
    move/from16 v12, p1

    .line 323
    .line 324
    :goto_5
    if-ge v12, v5, :cond_b

    .line 325
    .line 326
    invoke-virtual {v1}, Ljava/util/ArrayDeque;->pollFirst()Ljava/lang/Object;

    .line 327
    .line 328
    .line 329
    move-result-object v6

    .line 330
    if-eqz v6, :cond_b

    .line 331
    .line 332
    add-int/lit8 v12, v12, 0x1

    .line 333
    .line 334
    goto :goto_5

    .line 335
    :cond_b
    invoke-static {v3, v4}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 336
    .line 337
    .line 338
    move-result-object v3

    .line 339
    invoke-virtual {v1, v3}, Ljava/util/ArrayDeque;->add(Ljava/lang/Object;)Z

    .line 340
    .line 341
    .line 342
    iget-object v0, v0, Lmvk;->a:Lqzm;

    .line 343
    .line 344
    invoke-static {v0, v2}, Lmvk;->c(Lqzm;Ljava/util/Map;)V

    .line 345
    .line 346
    .line 347
    goto :goto_6

    .line 348
    :cond_c
    new-instance v0, Ljava/lang/StringBuilder;

    .line 349
    .line 350
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 351
    .line 352
    .line 353
    iget-object v1, v11, Lmzi;->a:Ljava/lang/String;

    .line 354
    .line 355
    if-nez v1, :cond_d

    .line 356
    .line 357
    const-string v1, " featureId"

    .line 358
    .line 359
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 360
    .line 361
    .line 362
    :cond_d
    iget-byte v1, v11, Lmzi;->i:B

    .line 363
    .line 364
    and-int/2addr v1, v4

    .line 365
    if-nez v1, :cond_e

    .line 366
    .line 367
    const-string v1, " clickedInBar"

    .line 368
    .line 369
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 370
    .line 371
    .line 372
    :cond_e
    iget-byte v1, v11, Lmzi;->i:B

    .line 373
    .line 374
    and-int/2addr v1, v3

    .line 375
    if-nez v1, :cond_f

    .line 376
    .line 377
    const-string v1, " accessPointClickPosition"

    .line 378
    .line 379
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 380
    .line 381
    .line 382
    :cond_f
    iget-object v1, v11, Lmzi;->f:Lmuv;

    .line 383
    .line 384
    if-nez v1, :cond_10

    .line 385
    .line 386
    const-string v1, " accessPointClickType"

    .line 387
    .line 388
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 389
    .line 390
    .line 391
    :cond_10
    iget-byte v1, v11, Lmzi;->i:B

    .line 392
    .line 393
    const/4 v4, 0x4

    .line 394
    and-int/2addr v1, v4

    .line 395
    if-nez v1, :cond_11

    .line 396
    .line 397
    const-string v1, " inputContentChangedByKeyboard"

    .line 398
    .line 399
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 400
    .line 401
    .line 402
    :cond_11
    iget-object v1, v11, Lmzi;->h:Lj$/time/Duration;

    .line 403
    .line 404
    if-nez v1, :cond_12

    .line 405
    .line 406
    const-string v1, " expandPanelShownDuration"

    .line 407
    .line 408
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 409
    .line 410
    .line 411
    :cond_12
    new-instance v1, Ljava/lang/IllegalStateException;

    .line 412
    .line 413
    invoke-virtual {v0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 414
    .line 415
    .line 416
    move-result-object v0

    .line 417
    const-string v2, "Missing required properties:"

    .line 418
    .line 419
    invoke-virtual {v2, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 420
    .line 421
    .line 422
    move-result-object v0

    .line 423
    invoke-direct {v1, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 424
    .line 425
    .line 426
    throw v1

    .line 427
    :cond_13
    new-instance v0, Ljava/lang/NullPointerException;

    .line 428
    .line 429
    const-string v1, "Null expandPanelShownDuration"

    .line 430
    .line 431
    invoke-direct {v0, v1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 432
    .line 433
    .line 434
    throw v0

    .line 435
    :cond_14
    new-instance v0, Ljava/lang/NullPointerException;

    .line 436
    .line 437
    const-string v1, "Null featureId"

    .line 438
    .line 439
    invoke-direct {v0, v1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 440
    .line 441
    .line 442
    throw v0

    .line 443
    :cond_15
    :goto_6
    return-void
.end method

.method public final z()V
    .locals 1

    .line 1
    iget-boolean v0, p0, Lmyl;->y:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v0, p0, Lmyl;->m:Ljava/lang/Runnable;

    .line 6
    .line 7
    if-nez v0, :cond_1

    .line 8
    .line 9
    invoke-virtual {p0}, Lmyl;->M()Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-nez v0, :cond_1

    .line 14
    .line 15
    const/4 v0, 0x0

    .line 16
    invoke-virtual {p0, v0}, Lmyl;->N(Z)V

    .line 17
    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    invoke-virtual {p0}, Lmyl;->v()V

    .line 21
    .line 22
    .line 23
    :cond_1
    :goto_0
    return-void
.end method
