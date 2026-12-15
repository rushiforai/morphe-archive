.class public final Lmrr;
.super Lojv;
.source "PG"

# interfaces
.implements Lnzf;


# static fields
.field public static final a:Lxhg;


# instance fields
.field private final A:Lojl;

.field private B:Lpjh;

.field public final b:Lqzm;

.field public final c:Lnls;

.field public d:Lmsv;

.field public final e:Lmrz;

.field public f:Z

.field public g:Lmsa;

.field public h:Ljava/lang/Runnable;

.field public i:Landroid/view/inputmethod/CursorAnchorInfo;

.field public j:Z

.field public k:Z

.field public l:Z

.field public m:Ljava/lang/Runnable;

.field public final n:Lqhw;

.field private o:Z

.field private final p:Lojl;

.field private q:Lngt;

.field private final r:Lojx;

.field private final s:Lmtp;

.field private final t:Lmtp;

.field private final u:Lqpd;

.field private final v:Lqpd;

.field private final w:Lpmi;

.field private final x:Lphe;

.field private y:Lmvd;

.field private final z:Lqpd;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/accessory/AccessoryInputModeManager"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lmrr;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lqhw;Lnls;)V
    .locals 6

    .line 1
    invoke-direct {p0}, Lojv;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lmrk;

    .line 5
    .line 6
    invoke-direct {v0, p0}, Lmrk;-><init>(Lmrr;)V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lmrr;->p:Lojl;

    .line 10
    .line 11
    new-instance v0, Lmrm;

    .line 12
    .line 13
    invoke-direct {v0, p0}, Lmrm;-><init>(Lmrr;)V

    .line 14
    .line 15
    .line 16
    iput-object v0, p0, Lmrr;->r:Lojx;

    .line 17
    .line 18
    new-instance v0, Lmrn;

    .line 19
    .line 20
    invoke-direct {v0, p0}, Lmrn;-><init>(Lmrr;)V

    .line 21
    .line 22
    .line 23
    iput-object v0, p0, Lmrr;->s:Lmtp;

    .line 24
    .line 25
    new-instance v0, Lmro;

    .line 26
    .line 27
    invoke-direct {v0, p0}, Lmro;-><init>(Lmrr;)V

    .line 28
    .line 29
    .line 30
    iput-object v0, p0, Lmrr;->t:Lmtp;

    .line 31
    .line 32
    new-instance v0, Lgjt;

    .line 33
    .line 34
    const/16 v1, 0x12

    .line 35
    .line 36
    invoke-direct {v0, p0, v1}, Lgjt;-><init>(Ljava/lang/Object;I)V

    .line 37
    .line 38
    .line 39
    sget-object v2, Lpmm;->a:Lqpc;

    .line 40
    .line 41
    invoke-virtual {v2}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 42
    .line 43
    .line 44
    move-result-object v2

    .line 45
    sget-object v3, Lqpg;->a:Ljava/util/Map;

    .line 46
    .line 47
    new-instance v3, Lqpf;

    .line 48
    .line 49
    const/4 v4, 0x0

    .line 50
    const/4 v5, 0x0

    .line 51
    invoke-direct {v3, v4, v0, v5, v2}, Lqpf;-><init>(ZLjava/lang/Runnable;Ljava/lang/Runnable;Ljava/lang/Class;)V

    .line 52
    .line 53
    .line 54
    iput-object v3, p0, Lmrr;->u:Lqpd;

    .line 55
    .line 56
    new-instance v0, Lgjt;

    .line 57
    .line 58
    invoke-direct {v0, p0, v1}, Lgjt;-><init>(Ljava/lang/Object;I)V

    .line 59
    .line 60
    .line 61
    sget-object v1, Lpmm;->b:Lqpc;

    .line 62
    .line 63
    invoke-virtual {v1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 64
    .line 65
    .line 66
    move-result-object v1

    .line 67
    new-instance v2, Lqpf;

    .line 68
    .line 69
    invoke-direct {v2, v4, v0, v5, v1}, Lqpf;-><init>(ZLjava/lang/Runnable;Ljava/lang/Runnable;Ljava/lang/Class;)V

    .line 70
    .line 71
    .line 72
    iput-object v2, p0, Lmrr;->v:Lqpd;

    .line 73
    .line 74
    new-instance v0, Lmrp;

    .line 75
    .line 76
    invoke-direct {v0, p0}, Lmrp;-><init>(Lmrr;)V

    .line 77
    .line 78
    .line 79
    iput-object v0, p0, Lmrr;->w:Lpmi;

    .line 80
    .line 81
    new-instance v1, Lmrq;

    .line 82
    .line 83
    invoke-direct {v1, p0}, Lmrq;-><init>(Lmrr;)V

    .line 84
    .line 85
    .line 86
    iput-object v1, p0, Lmrr;->x:Lphe;

    .line 87
    .line 88
    new-instance v1, Lgjt;

    .line 89
    .line 90
    const/16 v2, 0x13

    .line 91
    .line 92
    invoke-direct {v1, p0, v2}, Lgjt;-><init>(Ljava/lang/Object;I)V

    .line 93
    .line 94
    .line 95
    new-instance v3, Lgjt;

    .line 96
    .line 97
    invoke-direct {v3, p0, v2}, Lgjt;-><init>(Ljava/lang/Object;I)V

    .line 98
    .line 99
    .line 100
    sget-object v2, Lrjb;->b:Lqpc;

    .line 101
    .line 102
    invoke-virtual {v2}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 103
    .line 104
    .line 105
    move-result-object v2

    .line 106
    new-instance v5, Lqpf;

    .line 107
    .line 108
    invoke-direct {v5, v4, v1, v3, v2}, Lqpf;-><init>(ZLjava/lang/Runnable;Ljava/lang/Runnable;Ljava/lang/Class;)V

    .line 109
    .line 110
    .line 111
    iput-object v5, p0, Lmrr;->z:Lqpd;

    .line 112
    .line 113
    new-instance v1, Lifz;

    .line 114
    .line 115
    const/4 v2, 0x2

    .line 116
    invoke-direct {v1, p0, v2}, Lifz;-><init>(Ljava/lang/Object;I)V

    .line 117
    .line 118
    .line 119
    iput-object v1, p0, Lmrr;->A:Lojl;

    .line 120
    .line 121
    iput-object p2, p0, Lmrr;->n:Lqhw;

    .line 122
    .line 123
    invoke-static {p1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 124
    .line 125
    .line 126
    move-result-object p2

    .line 127
    iput-object p2, p0, Lmrr;->b:Lqzm;

    .line 128
    .line 129
    iput-object p3, p0, Lmrr;->c:Lnls;

    .line 130
    .line 131
    new-instance p2, Lmrz;

    .line 132
    .line 133
    invoke-direct {p2, p1}, Lmrz;-><init>(Landroid/content/Context;)V

    .line 134
    .line 135
    .line 136
    iput-object p2, p0, Lmrr;->e:Lmrz;

    .line 137
    .line 138
    sget-object p0, Lyav;->a:Lyav;

    .line 139
    .line 140
    invoke-virtual {v0, p0}, Lpmi;->e(Ljava/util/concurrent/Executor;)V

    .line 141
    .line 142
    .line 143
    sget-object p0, Lnqi;->a:Lnqi;

    .line 144
    .line 145
    invoke-virtual {v5, p0}, Lqpd;->e(Ljava/util/concurrent/Executor;)V

    .line 146
    .line 147
    .line 148
    return-void
.end method

.method private final A(Lpho;Landroid/view/inputmethod/EditorInfo;)V
    .locals 1

    .line 1
    invoke-static {}, Lpmj;->h()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_2

    .line 6
    .line 7
    invoke-static {}, Lmtq;->u()Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-eqz v0, :cond_0

    .line 12
    .line 13
    invoke-virtual {p0}, Lojv;->af()Landroid/content/Context;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    invoke-static {p0}, Lmrr;->E(Landroid/content/Context;)Z

    .line 18
    .line 19
    .line 20
    move-result p0

    .line 21
    if-nez p0, :cond_0

    .line 22
    .line 23
    invoke-static {}, Lmtq;->g()V

    .line 24
    .line 25
    .line 26
    :cond_0
    invoke-interface {p1}, Lpho;->D()Z

    .line 27
    .line 28
    .line 29
    move-result p0

    .line 30
    if-eqz p0, :cond_1

    .line 31
    .line 32
    invoke-interface {p1}, Lpho;->a()Landroid/content/Context;

    .line 33
    .line 34
    .line 35
    move-result-object p0

    .line 36
    invoke-static {}, Lpmj;->f()Z

    .line 37
    .line 38
    .line 39
    move-result p1

    .line 40
    invoke-static {p0, p2, p1}, Lvki;->aF(Landroid/content/Context;Landroid/view/inputmethod/EditorInfo;Z)Z

    .line 41
    .line 42
    .line 43
    move-result p0

    .line 44
    if-nez p0, :cond_2

    .line 45
    .line 46
    :cond_1
    invoke-static {}, Lmtq;->g()V

    .line 47
    .line 48
    .line 49
    invoke-static {}, Lmtq;->k()V

    .line 50
    .line 51
    .line 52
    :cond_2
    return-void
.end method

.method private final B()V
    .locals 2

    .line 1
    iget-object v0, p0, Lmrr;->y:Lmvd;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    const v1, 0x7f0b04f8

    .line 6
    .line 7
    .line 8
    iget-object v0, v0, Lmvd;->b:Ljava/lang/String;

    .line 9
    .line 10
    invoke-static {v1, v0}, Lmvr;->a(ILjava/lang/String;)V

    .line 11
    .line 12
    .line 13
    const/4 v0, 0x0

    .line 14
    iput-object v0, p0, Lmrr;->y:Lmvd;

    .line 15
    .line 16
    :cond_0
    return-void
.end method

.method private final C()V
    .locals 2

    .line 1
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const-class v1, Lmtq;

    .line 6
    .line 7
    invoke-virtual {v0, v1}, Lqpm;->b(Ljava/lang/Class;)Lqpi;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    check-cast v0, Lmtq;

    .line 12
    .line 13
    if-nez v0, :cond_0

    .line 14
    .line 15
    const/4 v0, 0x0

    .line 16
    goto :goto_0

    .line 17
    :cond_0
    invoke-virtual {v0}, Lmtq;->c()Lmsa;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    :goto_0
    invoke-static {v0}, Lmtq;->z(Lmsa;)Z

    .line 22
    .line 23
    .line 24
    move-result v0

    .line 25
    if-eqz v0, :cond_1

    .line 26
    .line 27
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    const/16 v0, -0x27b0

    .line 32
    .line 33
    sget-object v1, Lmru;->a:Lqge;

    .line 34
    .line 35
    invoke-static {v0, v1}, Lojj;->e(ILjava/lang/Object;)Lojj;

    .line 36
    .line 37
    .line 38
    move-result-object v0

    .line 39
    invoke-virtual {p0, v0}, Loki;->O(Lojj;)V

    .line 40
    .line 41
    .line 42
    goto :goto_1

    .line 43
    :cond_1
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 44
    .line 45
    .line 46
    move-result-object p0

    .line 47
    const/16 v0, -0x27af

    .line 48
    .line 49
    sget-object v1, Lmru;->a:Lqge;

    .line 50
    .line 51
    invoke-static {v0, v1}, Lojj;->e(ILjava/lang/Object;)Lojj;

    .line 52
    .line 53
    .line 54
    move-result-object v0

    .line 55
    invoke-virtual {p0, v0}, Loki;->O(Lojj;)V

    .line 56
    .line 57
    .line 58
    :goto_1
    return-void
.end method

.method private final D(Lpjl;)V
    .locals 2

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    invoke-static {}, Lpmj;->g()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-nez v0, :cond_0

    .line 8
    .line 9
    new-instance v0, Llkx;

    .line 10
    .line 11
    const/16 v1, 0x11

    .line 12
    .line 13
    invoke-direct {v0, p1, v1}, Llkx;-><init>(Ljava/lang/Object;I)V

    .line 14
    .line 15
    .line 16
    iput-object v0, p0, Lmrr;->h:Ljava/lang/Runnable;

    .line 17
    .line 18
    goto :goto_0

    .line 19
    :cond_0
    const/4 v0, 0x0

    .line 20
    iput-object v0, p0, Lmrr;->h:Ljava/lang/Runnable;

    .line 21
    .line 22
    invoke-static {p1}, Lmts;->a(Lpjl;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    return-void
.end method

.method private static E(Landroid/content/Context;)Z
    .locals 3

    .line 1
    sget-object v0, Lndf;->a:Lomh;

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
    const/4 v1, 0x0

    .line 14
    if-eqz v0, :cond_0

    .line 15
    .line 16
    sget-object v0, Lndf;->c:Lomh;

    .line 17
    .line 18
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    check-cast v0, Ljava/lang/Boolean;

    .line 23
    .line 24
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 25
    .line 26
    .line 27
    move-result v0

    .line 28
    if-eqz v0, :cond_0

    .line 29
    .line 30
    invoke-static {}, Lndi;->c()Z

    .line 31
    .line 32
    .line 33
    move-result v0

    .line 34
    if-eqz v0, :cond_0

    .line 35
    .line 36
    invoke-static {p0}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->getInstance(Landroid/content/Context;)Lcom/google/android/libraries/inputmethod/module/ModuleManager;

    .line 37
    .line 38
    .line 39
    move-result-object v0

    .line 40
    const-class v2, Lndj;

    .line 41
    .line 42
    invoke-virtual {v0, v2}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->l(Ljava/lang/Class;)Z

    .line 43
    .line 44
    .line 45
    move-result v0

    .line 46
    if-eqz v0, :cond_0

    .line 47
    .line 48
    invoke-static {p0}, Lndi;->b(Landroid/content/Context;)Z

    .line 49
    .line 50
    .line 51
    move-result p0

    .line 52
    if-eqz p0, :cond_0

    .line 53
    .line 54
    invoke-static {}, Lndi;->d()Z

    .line 55
    .line 56
    .line 57
    move-result p0

    .line 58
    if-eqz p0, :cond_0

    .line 59
    .line 60
    const/4 v1, 0x1

    .line 61
    :cond_0
    return v1
.end method


# virtual methods
.method public final c()V
    .locals 8

    .line 1
    invoke-virtual {p0}, Lojv;->ai()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0}, Lojv;->hp()V

    .line 8
    .line 9
    .line 10
    :cond_0
    const/4 v0, 0x0

    .line 11
    iput-object v0, p0, Lmrr;->h:Ljava/lang/Runnable;

    .line 12
    .line 13
    invoke-direct {p0}, Lmrr;->B()V

    .line 14
    .line 15
    .line 16
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 17
    .line 18
    .line 19
    move-result-object v1

    .line 20
    const-string v2, "AccessoryInputModeManager.onDestroyExtension->NotificationCenter.clearNotification"

    .line 21
    .line 22
    invoke-static {v2}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 23
    .line 24
    .line 25
    const-class v2, Lmts;

    .line 26
    .line 27
    :try_start_0
    invoke-virtual {v1, v2}, Lqpm;->h(Ljava/lang/Class;)Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 28
    .line 29
    .line 30
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 31
    .line 32
    .line 33
    iget-object v1, p0, Lmrr;->z:Lqpd;

    .line 34
    .line 35
    invoke-virtual {v1}, Lqpd;->g()V

    .line 36
    .line 37
    .line 38
    iget-object v1, p0, Lmrr;->c:Lnls;

    .line 39
    .line 40
    invoke-virtual {v1}, Lnls;->a()V

    .line 41
    .line 42
    .line 43
    iget-object v2, v1, Lnls;->b:Landroid/content/Context;

    .line 44
    .line 45
    invoke-static {v2}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->getInstance(Landroid/content/Context;)Lcom/google/android/libraries/inputmethod/module/ModuleManager;

    .line 46
    .line 47
    .line 48
    move-result-object v2

    .line 49
    const-class v3, Lmuq;

    .line 50
    .line 51
    invoke-virtual {v2, v3}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->a(Ljava/lang/Class;)Lqkk;

    .line 52
    .line 53
    .line 54
    move-result-object v2

    .line 55
    check-cast v2, Lmuq;

    .line 56
    .line 57
    iget-object v3, v1, Lnls;->e:Landroid/util/SparseArray;

    .line 58
    .line 59
    invoke-virtual {v3}, Landroid/util/SparseArray;->size()I

    .line 60
    .line 61
    .line 62
    move-result v4

    .line 63
    const/4 v5, 0x0

    .line 64
    move v6, v5

    .line 65
    :goto_0
    if-ge v6, v4, :cond_2

    .line 66
    .line 67
    if-eqz v2, :cond_1

    .line 68
    .line 69
    invoke-virtual {v3, v6}, Landroid/util/SparseArray;->keyAt(I)I

    .line 70
    .line 71
    .line 72
    move-result v7

    .line 73
    invoke-interface {v2, v7}, Lmuq;->e(I)V

    .line 74
    .line 75
    .line 76
    :cond_1
    invoke-virtual {v3, v6}, Landroid/util/SparseArray;->valueAt(I)Ljava/lang/Object;

    .line 77
    .line 78
    .line 79
    move-result-object v7

    .line 80
    check-cast v7, Lnkm;

    .line 81
    .line 82
    invoke-interface {v7}, Lnkm;->h()V

    .line 83
    .line 84
    .line 85
    add-int/lit8 v6, v6, 0x1

    .line 86
    .line 87
    goto :goto_0

    .line 88
    :cond_2
    iget-object v2, v1, Lnls;->p:Lqpd;

    .line 89
    .line 90
    invoke-virtual {v2}, Lqpd;->g()V

    .line 91
    .line 92
    .line 93
    iget-object v2, v1, Lnls;->c:Lnlz;

    .line 94
    .line 95
    invoke-virtual {v2}, Lnlz;->g()V

    .line 96
    .line 97
    .line 98
    iput-boolean v5, v2, Lnlz;->k:Z

    .line 99
    .line 100
    iget-object v3, v2, Lnlz;->j:Landroid/animation/Animator;

    .line 101
    .line 102
    if-eqz v3, :cond_3

    .line 103
    .line 104
    invoke-virtual {v3}, Landroid/animation/Animator;->isRunning()Z

    .line 105
    .line 106
    .line 107
    move-result v3

    .line 108
    if-eqz v3, :cond_3

    .line 109
    .line 110
    iget-object v3, v2, Lnlz;->j:Landroid/animation/Animator;

    .line 111
    .line 112
    invoke-virtual {v3}, Landroid/animation/Animator;->cancel()V

    .line 113
    .line 114
    .line 115
    :cond_3
    iput-object v0, v2, Lnlz;->j:Landroid/animation/Animator;

    .line 116
    .line 117
    iget-object v3, v2, Lnlz;->c:Lppl;

    .line 118
    .line 119
    invoke-virtual {v3, v5}, Lppl;->d(Z)V

    .line 120
    .line 121
    .line 122
    iget-object v3, v2, Lnlz;->f:Lpoe;

    .line 123
    .line 124
    if-eqz v3, :cond_4

    .line 125
    .line 126
    invoke-virtual {v3}, Lpoe;->d()V

    .line 127
    .line 128
    .line 129
    iput-object v0, v2, Lnlz;->f:Lpoe;

    .line 130
    .line 131
    :cond_4
    iget-object v3, v2, Lnlz;->h:Lpmi;

    .line 132
    .line 133
    if-eqz v3, :cond_5

    .line 134
    .line 135
    invoke-virtual {v3}, Lpmi;->g()V

    .line 136
    .line 137
    .line 138
    iput-object v0, v2, Lnlz;->h:Lpmi;

    .line 139
    .line 140
    :cond_5
    iget-object v2, v2, Lnlz;->e:Lnkl;

    .line 141
    .line 142
    iget-object v3, v2, Lnkl;->b:Lnkh;

    .line 143
    .line 144
    iget-object v3, v3, Lnkh;->a:Landroid/content/Context;

    .line 145
    .line 146
    const v4, 0x7f1404d8

    .line 147
    .line 148
    .line 149
    invoke-virtual {v3, v4}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 150
    .line 151
    .line 152
    move-result-object v3

    .line 153
    const v4, 0x7f0b2a6d

    .line 154
    .line 155
    .line 156
    invoke-static {v4, v3}, Lmvr;->a(ILjava/lang/String;)V

    .line 157
    .line 158
    .line 159
    iput-object v0, v2, Lnkl;->c:Lnkj;

    .line 160
    .line 161
    iget-object v2, v1, Lnls;->i:Lnoa;

    .line 162
    .line 163
    iget-object v3, v2, Lnoa;->d:Lqpd;

    .line 164
    .line 165
    if-eqz v3, :cond_6

    .line 166
    .line 167
    invoke-virtual {v3}, Lqpd;->g()V

    .line 168
    .line 169
    .line 170
    iput-object v0, v2, Lnoa;->d:Lqpd;

    .line 171
    .line 172
    :cond_6
    iget-object v3, v2, Lnoa;->g:Lmtr;

    .line 173
    .line 174
    if-eqz v3, :cond_7

    .line 175
    .line 176
    const-class v4, Lnny;

    .line 177
    .line 178
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 179
    .line 180
    .line 181
    move-result-object v6

    .line 182
    invoke-virtual {v6, v3, v4}, Lqpm;->g(Lqpl;Ljava/lang/Class;)V

    .line 183
    .line 184
    .line 185
    iput-object v0, v2, Lnoa;->g:Lmtr;

    .line 186
    .line 187
    :cond_7
    iget-object v3, v2, Lnoa;->h:Lmtr;

    .line 188
    .line 189
    if-eqz v3, :cond_8

    .line 190
    .line 191
    const-class v4, Lnnx;

    .line 192
    .line 193
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 194
    .line 195
    .line 196
    move-result-object v6

    .line 197
    invoke-virtual {v6, v3, v4}, Lqpm;->g(Lqpl;Ljava/lang/Class;)V

    .line 198
    .line 199
    .line 200
    iput-object v0, v2, Lnoa;->h:Lmtr;

    .line 201
    .line 202
    :cond_8
    invoke-virtual {v2}, Lnoa;->a()V

    .line 203
    .line 204
    .line 205
    iget-object v2, v2, Lnoa;->c:Lazo;

    .line 206
    .line 207
    invoke-virtual {v2}, Lbar;->clear()V

    .line 208
    .line 209
    .line 210
    iget-object v2, v1, Lnls;->l:Lqpd;

    .line 211
    .line 212
    invoke-virtual {v2}, Lqpd;->g()V

    .line 213
    .line 214
    .line 215
    iget-object v2, v1, Lnls;->h:Lnku;

    .line 216
    .line 217
    iget-object v3, v2, Lnku;->g:Lqpd;

    .line 218
    .line 219
    if-eqz v3, :cond_9

    .line 220
    .line 221
    invoke-virtual {v3}, Lqpd;->g()V

    .line 222
    .line 223
    .line 224
    iput-object v0, v2, Lnku;->g:Lqpd;

    .line 225
    .line 226
    :cond_9
    iget-object v3, v2, Lnku;->a:Lnmh;

    .line 227
    .line 228
    iget-object v4, v3, Lnmh;->c:Lomf;

    .line 229
    .line 230
    if-eqz v4, :cond_a

    .line 231
    .line 232
    sget-object v4, Lmsb;->k:Lomh;

    .line 233
    .line 234
    iget-object v6, v3, Lnmh;->c:Lomf;

    .line 235
    .line 236
    invoke-interface {v4, v6}, Lomh;->k(Lomf;)V

    .line 237
    .line 238
    .line 239
    iput-object v0, v3, Lnmh;->c:Lomf;

    .line 240
    .line 241
    :cond_a
    iget-object v3, v3, Lnmh;->b:Lmvh;

    .line 242
    .line 243
    const/4 v4, 0x1

    .line 244
    invoke-virtual {v3, v4}, Lmvh;->b(I)V

    .line 245
    .line 246
    .line 247
    iget-object v3, v2, Lnku;->b:Lnmg;

    .line 248
    .line 249
    iget-object v4, v3, Lnmg;->c:Lmvd;

    .line 250
    .line 251
    invoke-static {v4}, Lnmg;->a(Lmvd;)V

    .line 252
    .line 253
    .line 254
    iput-object v0, v3, Lnmg;->c:Lmvd;

    .line 255
    .line 256
    iget-object v3, v2, Lnku;->c:Lnmd;

    .line 257
    .line 258
    iput-object v0, v3, Lnmd;->b:Lmsa;

    .line 259
    .line 260
    iget-object v4, v3, Lnmd;->a:Lmvd;

    .line 261
    .line 262
    const v6, 0x7f0b2a6b

    .line 263
    .line 264
    .line 265
    if-eqz v4, :cond_b

    .line 266
    .line 267
    iget-object v4, v4, Lmvd;->b:Ljava/lang/String;

    .line 268
    .line 269
    invoke-static {v6, v4}, Lmvr;->a(ILjava/lang/String;)V

    .line 270
    .line 271
    .line 272
    iput-object v0, v3, Lnmd;->a:Lmvd;

    .line 273
    .line 274
    :cond_b
    iget-object v2, v2, Lnku;->d:Lnkg;

    .line 275
    .line 276
    iget-object v3, v2, Lnkg;->c:Landroid/util/SparseArray;

    .line 277
    .line 278
    invoke-virtual {v3}, Landroid/util/SparseArray;->clear()V

    .line 279
    .line 280
    .line 281
    iput v5, v2, Lnkg;->f:I

    .line 282
    .line 283
    iput-object v0, v2, Lnkg;->d:Lmsa;

    .line 284
    .line 285
    iget-object v3, v2, Lnkg;->e:Lmvd;

    .line 286
    .line 287
    if-eqz v3, :cond_c

    .line 288
    .line 289
    iget-object v3, v3, Lmvd;->b:Ljava/lang/String;

    .line 290
    .line 291
    invoke-static {v6, v3}, Lmvr;->a(ILjava/lang/String;)V

    .line 292
    .line 293
    .line 294
    iput-object v0, v2, Lnkg;->e:Lmvd;

    .line 295
    .line 296
    :cond_c
    iput-object v0, v1, Lnls;->s:Loki;

    .line 297
    .line 298
    iget-object v1, p0, Lmrr;->d:Lmsv;

    .line 299
    .line 300
    invoke-virtual {v1}, Lmsv;->f()V

    .line 301
    .line 302
    .line 303
    iget-object v2, v1, Lmsv;->q:Lmtt;

    .line 304
    .line 305
    invoke-virtual {v2}, Lmtt;->e()V

    .line 306
    .line 307
    .line 308
    iget-object v2, v1, Lmsv;->c:Lqxf;

    .line 309
    .line 310
    iget-object v3, v1, Lmsv;->b:Lqxc;

    .line 311
    .line 312
    invoke-interface {v2, v3}, Lqxf;->q(Lqxc;)V

    .line 313
    .line 314
    .line 315
    invoke-virtual {v1}, Lmsv;->b()V

    .line 316
    .line 317
    .line 318
    invoke-virtual {v1}, Lmsv;->c()V

    .line 319
    .line 320
    .line 321
    iget-object v3, v1, Lmsv;->h:Landroid/view/View;

    .line 322
    .line 323
    invoke-interface {v2, v3, v0, v5}, Lqxf;->i(Landroid/view/View;Landroid/animation/Animator;Z)V

    .line 324
    .line 325
    .line 326
    iput-boolean v5, v1, Lmsv;->i:Z

    .line 327
    .line 328
    iget-object v1, p0, Lmrr;->t:Lmtp;

    .line 329
    .line 330
    invoke-virtual {v1}, Lmtp;->g()V

    .line 331
    .line 332
    .line 333
    iget-object v1, p0, Lmrr;->u:Lqpd;

    .line 334
    .line 335
    invoke-virtual {v1}, Lqpd;->g()V

    .line 336
    .line 337
    .line 338
    iget-object v1, p0, Lmrr;->v:Lqpd;

    .line 339
    .line 340
    invoke-virtual {v1}, Lqpd;->g()V

    .line 341
    .line 342
    .line 343
    iget-object v1, p0, Lmrr;->w:Lpmi;

    .line 344
    .line 345
    invoke-virtual {v1}, Lpmi;->g()V

    .line 346
    .line 347
    .line 348
    iget-object v1, p0, Lmrr;->e:Lmrz;

    .line 349
    .line 350
    iget-object v2, v1, Lmrz;->c:Ljava/util/HashMap;

    .line 351
    .line 352
    invoke-virtual {v2}, Ljava/util/HashMap;->clear()V

    .line 353
    .line 354
    .line 355
    iget-object v2, v1, Lmrz;->b:Lazq;

    .line 356
    .line 357
    invoke-virtual {v2}, Lazq;->clear()V

    .line 358
    .line 359
    .line 360
    iget-object v1, v1, Lmrz;->d:Lpgx;

    .line 361
    .line 362
    invoke-virtual {v1}, Lpgx;->f()V

    .line 363
    .line 364
    .line 365
    invoke-static {}, Lmtq;->f()V

    .line 366
    .line 367
    .line 368
    iget-object v1, p0, Lmrr;->x:Lphe;

    .line 369
    .line 370
    invoke-virtual {v1}, Lphe;->h()V

    .line 371
    .line 372
    .line 373
    iget-object v1, p0, Lmrr;->r:Lojx;

    .line 374
    .line 375
    invoke-virtual {v1}, Lojx;->e()V

    .line 376
    .line 377
    .line 378
    iget-object v1, p0, Lmrr;->B:Lpjh;

    .line 379
    .line 380
    invoke-static {v1}, Lrhg;->d(Lpjh;)V

    .line 381
    .line 382
    .line 383
    iput-object v0, p0, Lmrr;->B:Lpjh;

    .line 384
    .line 385
    iget-object v1, p0, Lmrr;->q:Lngt;

    .line 386
    .line 387
    if-eqz v1, :cond_d

    .line 388
    .line 389
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 390
    .line 391
    .line 392
    move-result-object v1

    .line 393
    iget-object v2, p0, Lmrr;->q:Lngt;

    .line 394
    .line 395
    invoke-virtual {v1, v2}, Loki;->ea(Lngt;)V

    .line 396
    .line 397
    .line 398
    iput-object v0, p0, Lmrr;->q:Lngt;

    .line 399
    .line 400
    :cond_d
    return-void

    .line 401
    :catchall_0
    move-exception p0

    .line 402
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 403
    .line 404
    .line 405
    throw p0
.end method

.method public final dump(Landroid/util/Printer;Z)V
    .locals 1

    .line 1
    iget-object p0, p0, Lmrr;->e:Lmrz;

    .line 2
    .line 3
    iget-object p2, p0, Lmrz;->b:Lazq;

    .line 4
    .line 5
    invoke-virtual {p2}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 6
    .line 7
    .line 8
    move-result-object p2

    .line 9
    const-string v0, "showVkDevices = "

    .line 10
    .line 11
    invoke-virtual {v0, p2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 12
    .line 13
    .line 14
    move-result-object p2

    .line 15
    invoke-interface {p1, p2}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 16
    .line 17
    .line 18
    iget-object p2, p0, Lmrz;->c:Ljava/util/HashMap;

    .line 19
    .line 20
    invoke-virtual {p2}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 21
    .line 22
    .line 23
    move-result-object p2

    .line 24
    const-string v0, "connectedPkDevices = "

    .line 25
    .line 26
    invoke-virtual {v0, p2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 27
    .line 28
    .line 29
    move-result-object p2

    .line 30
    invoke-interface {p1, p2}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 31
    .line 32
    .line 33
    iget-boolean p0, p0, Lmrz;->h:Z

    .line 34
    .line 35
    new-instance p2, Ljava/lang/StringBuilder;

    .line 36
    .line 37
    const-string v0, "isDisplayExternal = "

    .line 38
    .line 39
    invoke-direct {p2, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 40
    .line 41
    .line 42
    invoke-virtual {p2, p0}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 43
    .line 44
    .line 45
    invoke-virtual {p2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 46
    .line 47
    .line 48
    move-result-object p0

    .line 49
    invoke-interface {p1, p0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 50
    .line 51
    .line 52
    return-void
.end method

.method public final e()V
    .locals 2

    .line 1
    iget-boolean v0, p0, Lmrr;->f:Z

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    iget-object v0, p0, Lmrr;->g:Lmsa;

    .line 6
    .line 7
    if-nez v0, :cond_1

    .line 8
    .line 9
    const/4 v0, 0x0

    .line 10
    iput-boolean v0, p0, Lmrr;->f:Z

    .line 11
    .line 12
    iget-boolean v1, p0, Lmrr;->o:Z

    .line 13
    .line 14
    if-eqz v1, :cond_0

    .line 15
    .line 16
    invoke-direct {p0}, Lmrr;->B()V

    .line 17
    .line 18
    .line 19
    iput-boolean v0, p0, Lmrr;->o:Z

    .line 20
    .line 21
    const/4 v0, 0x0

    .line 22
    invoke-direct {p0, v0}, Lmrr;->D(Lpjl;)V

    .line 23
    .line 24
    .line 25
    :cond_0
    invoke-virtual {p0}, Lmrr;->y()V

    .line 26
    .line 27
    .line 28
    :cond_1
    return-void
.end method

.method public final fH(Lpho;Landroid/view/inputmethod/EditorInfo;ZLjava/util/Map;Lojw;)Z
    .locals 1

    .line 1
    invoke-super/range {p0 .. p5}, Lojv;->fH(Lpho;Landroid/view/inputmethod/EditorInfo;ZLjava/util/Map;Lojw;)Z

    .line 2
    .line 3
    .line 4
    iput-boolean p3, p0, Lmrr;->j:Z

    .line 5
    .line 6
    iget-object p4, p0, Lmrr;->c:Lnls;

    .line 7
    .line 8
    invoke-virtual {p4, p2, p3}, Lnls;->j(Landroid/view/inputmethod/EditorInfo;Z)V

    .line 9
    .line 10
    .line 11
    invoke-virtual {p4, p1}, Lnls;->k(Lpho;)V

    .line 12
    .line 13
    .line 14
    iget-object p4, p4, Lnls;->i:Lnoa;

    .line 15
    .line 16
    iget-object p4, p4, Lnoa;->a:Lnnz;

    .line 17
    .line 18
    const/4 p5, 0x1

    .line 19
    iput-boolean p5, p4, Lnnz;->h:Z

    .line 20
    .line 21
    iget-object p4, p0, Lmrr;->d:Lmsv;

    .line 22
    .line 23
    invoke-interface {p1}, Lpho;->v()Z

    .line 24
    .line 25
    .line 26
    move-result v0

    .line 27
    iput-boolean v0, p4, Lmsv;->m:Z

    .line 28
    .line 29
    invoke-direct {p0, p1, p2}, Lmrr;->A(Lpho;Landroid/view/inputmethod/EditorInfo;)V

    .line 30
    .line 31
    .line 32
    iget-boolean p4, p0, Lmrr;->k:Z

    .line 33
    .line 34
    if-nez p4, :cond_1

    .line 35
    .line 36
    iget-object p4, p0, Lmrr;->e:Lmrz;

    .line 37
    .line 38
    if-eqz p3, :cond_0

    .line 39
    .line 40
    move-object p3, p2

    .line 41
    goto :goto_0

    .line 42
    :cond_0
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 43
    .line 44
    .line 45
    move-result-object p3

    .line 46
    invoke-virtual {p3}, Loki;->n()Landroid/view/inputmethod/EditorInfo;

    .line 47
    .line 48
    .line 49
    move-result-object p3

    .line 50
    :goto_0
    invoke-interface {p1}, Lpho;->a()Landroid/content/Context;

    .line 51
    .line 52
    .line 53
    move-result-object v0

    .line 54
    invoke-virtual {p4, p1, p3, p2, v0}, Lmrz;->a(Lpho;Landroid/view/inputmethod/EditorInfo;Landroid/view/inputmethod/EditorInfo;Landroid/content/Context;)V

    .line 55
    .line 56
    .line 57
    :cond_1
    const/4 p1, 0x0

    .line 58
    iput-boolean p1, p0, Lmrr;->k:Z

    .line 59
    .line 60
    iget-object p1, p0, Lmrr;->s:Lmtp;

    .line 61
    .line 62
    sget-object p2, Lyav;->a:Lyav;

    .line 63
    .line 64
    invoke-virtual {p1, p2}, Lmtp;->e(Ljava/util/concurrent/Executor;)V

    .line 65
    .line 66
    .line 67
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 68
    .line 69
    .line 70
    move-result-object p1

    .line 71
    iget-object p2, p0, Lmrr;->p:Lojl;

    .line 72
    .line 73
    invoke-virtual {p1, p2, p5}, Loki;->Y(Lojl;I)V

    .line 74
    .line 75
    .line 76
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 77
    .line 78
    .line 79
    move-result-object p1

    .line 80
    iget-object p0, p0, Lmrr;->A:Lojl;

    .line 81
    .line 82
    const/16 p2, 0x44c

    .line 83
    .line 84
    invoke-virtual {p1, p0, p2}, Loki;->Y(Lojl;I)V

    .line 85
    .line 86
    .line 87
    return p5
.end method

.method public final ge()V
    .locals 2

    .line 1
    iget-object v0, p0, Lojv;->P:Landroid/view/inputmethod/EditorInfo;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v1, p0, Lmrr;->c:Lnls;

    .line 6
    .line 7
    iget-boolean p0, p0, Lmrr;->j:Z

    .line 8
    .line 9
    invoke-virtual {v1, v0, p0}, Lnls;->f(Landroid/view/inputmethod/EditorInfo;Z)V

    .line 10
    .line 11
    .line 12
    :cond_0
    return-void
.end method

.method public final getDumpableTag()Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, "AccessoryInputModeManager"

    .line 2
    .line 3
    return-object p0
.end method

.method public final gy(Lqge;)V
    .locals 0

    .line 1
    invoke-virtual {p0}, Lmrr;->u()V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public final hD(Lpho;)V
    .locals 3

    .line 1
    iput-object p1, p0, Lojv;->O:Lpho;

    .line 2
    .line 3
    iget-object v0, p0, Lmrr;->c:Lnls;

    .line 4
    .line 5
    invoke-virtual {v0, p1}, Lnls;->k(Lpho;)V

    .line 6
    .line 7
    .line 8
    iget-object v0, p0, Lmrr;->d:Lmsv;

    .line 9
    .line 10
    invoke-interface {p1}, Lpho;->v()Z

    .line 11
    .line 12
    .line 13
    move-result v1

    .line 14
    iput-boolean v1, v0, Lmsv;->m:Z

    .line 15
    .line 16
    iget-object v0, p0, Lmrr;->g:Lmsa;

    .line 17
    .line 18
    iget-object v1, p0, Lojv;->P:Landroid/view/inputmethod/EditorInfo;

    .line 19
    .line 20
    invoke-direct {p0, p1, v1}, Lmrr;->A(Lpho;Landroid/view/inputmethod/EditorInfo;)V

    .line 21
    .line 22
    .line 23
    invoke-interface {p1}, Lpho;->a()Landroid/content/Context;

    .line 24
    .line 25
    .line 26
    move-result-object v1

    .line 27
    iget-object v2, p0, Lmrr;->e:Lmrz;

    .line 28
    .line 29
    invoke-virtual {v2, p1, v1}, Lmrz;->e(Lpho;Landroid/content/Context;)V

    .line 30
    .line 31
    .line 32
    iget-object p1, p0, Lmrr;->g:Lmsa;

    .line 33
    .line 34
    if-ne p1, v0, :cond_0

    .line 35
    .line 36
    invoke-direct {p0}, Lmrr;->C()V

    .line 37
    .line 38
    .line 39
    :cond_0
    return-void
.end method

.method public final hE()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final hp()V
    .locals 5

    .line 1
    iget-boolean v0, p0, Lmrr;->f:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Lmrr;->e()V

    .line 6
    .line 7
    .line 8
    :cond_0
    iget-object v0, p0, Lmrr;->d:Lmsv;

    .line 9
    .line 10
    invoke-virtual {v0}, Lmsv;->f()V

    .line 11
    .line 12
    .line 13
    const/4 v1, 0x0

    .line 14
    invoke-virtual {v0, v1, v1}, Lmsv;->i(ZZ)Z

    .line 15
    .line 16
    .line 17
    const/4 v2, 0x0

    .line 18
    invoke-static {v2}, Lmtu;->a(Lmto;)V

    .line 19
    .line 20
    .line 21
    iget-object v3, v0, Lmsv;->n:Lmsw;

    .line 22
    .line 23
    invoke-virtual {v3}, Lmsw;->b()V

    .line 24
    .line 25
    .line 26
    iput-object v2, v3, Lmsw;->a:Landroid/view/View;

    .line 27
    .line 28
    iput-boolean v1, v0, Lmsv;->m:Z

    .line 29
    .line 30
    iget-object v0, p0, Lmrr;->c:Lnls;

    .line 31
    .line 32
    iput-object v2, v0, Lnls;->n:Landroid/view/inputmethod/EditorInfo;

    .line 33
    .line 34
    iget-object v3, v0, Lnls;->c:Lnlz;

    .line 35
    .line 36
    invoke-virtual {v3}, Lnlz;->d()V

    .line 37
    .line 38
    .line 39
    invoke-virtual {v3}, Lnlz;->l()Z

    .line 40
    .line 41
    .line 42
    move-result v4

    .line 43
    if-eqz v4, :cond_1

    .line 44
    .line 45
    invoke-virtual {v0}, Lnls;->a()V

    .line 46
    .line 47
    .line 48
    invoke-virtual {v3}, Lnlz;->f()V

    .line 49
    .line 50
    .line 51
    invoke-virtual {v3}, Lnlz;->h()V

    .line 52
    .line 53
    .line 54
    new-instance v3, Lnbe;

    .line 55
    .line 56
    const/16 v4, 0x10

    .line 57
    .line 58
    invoke-direct {v3, v0, v4}, Lnbe;-><init>(Ljava/lang/Object;I)V

    .line 59
    .line 60
    .line 61
    iput-object v3, v0, Lnls;->r:Ljava/lang/Runnable;

    .line 62
    .line 63
    iget-object v3, v0, Lnls;->r:Ljava/lang/Runnable;

    .line 64
    .line 65
    invoke-static {}, Lvmf;->a()Landroid/os/Handler;

    .line 66
    .line 67
    .line 68
    move-result-object v4

    .line 69
    invoke-virtual {v4, v3}, Landroid/os/Handler;->post(Ljava/lang/Runnable;)Z

    .line 70
    .line 71
    .line 72
    :cond_1
    iget-object v3, v0, Lnls;->i:Lnoa;

    .line 73
    .line 74
    iget-object v3, v3, Lnoa;->a:Lnnz;

    .line 75
    .line 76
    iput-boolean v1, v3, Lnnz;->h:Z

    .line 77
    .line 78
    iget-object v4, v3, Lnnz;->f:Ljava/util/Set;

    .line 79
    .line 80
    invoke-interface {v4}, Ljava/util/Set;->clear()V

    .line 81
    .line 82
    .line 83
    iget-object v3, v3, Lnnz;->g:Ljava/util/Set;

    .line 84
    .line 85
    invoke-interface {v3}, Ljava/util/Set;->clear()V

    .line 86
    .line 87
    .line 88
    iput-boolean v1, v0, Lnls;->k:Z

    .line 89
    .line 90
    iget-object v0, p0, Lmrr;->s:Lmtp;

    .line 91
    .line 92
    invoke-virtual {v0}, Lmtp;->g()V

    .line 93
    .line 94
    .line 95
    invoke-virtual {p0}, Lmrr;->v()V

    .line 96
    .line 97
    .line 98
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 99
    .line 100
    .line 101
    move-result-object v0

    .line 102
    iget-object v3, p0, Lmrr;->p:Lojl;

    .line 103
    .line 104
    invoke-virtual {v0, v3}, Loki;->ak(Lojl;)V

    .line 105
    .line 106
    .line 107
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 108
    .line 109
    .line 110
    move-result-object v0

    .line 111
    iget-object v3, p0, Lmrr;->A:Lojl;

    .line 112
    .line 113
    invoke-virtual {v0, v3}, Loki;->ak(Lojl;)V

    .line 114
    .line 115
    .line 116
    invoke-virtual {p0}, Lmrr;->w()V

    .line 117
    .line 118
    .line 119
    iget-object v0, p0, Lmrr;->e:Lmrz;

    .line 120
    .line 121
    iput-object v2, v0, Lmrz;->g:Lpho;

    .line 122
    .line 123
    iput-object v2, v0, Lmrz;->f:Landroid/view/inputmethod/EditorInfo;

    .line 124
    .line 125
    iput-boolean v1, p0, Lmrr;->k:Z

    .line 126
    .line 127
    invoke-super {p0}, Lojv;->hp()V

    .line 128
    .line 129
    .line 130
    return-void
.end method

.method public final if()V
    .locals 5

    .line 1
    new-instance v0, Lmsv;

    .line 2
    .line 3
    invoke-virtual {p0}, Lojv;->af()Landroid/content/Context;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    iget-object v2, p0, Lmrr;->n:Lqhw;

    .line 8
    .line 9
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 10
    .line 11
    .line 12
    move-result-object v3

    .line 13
    invoke-direct {v0, v1, v2, v3}, Lmsv;-><init>(Landroid/content/Context;Lqhw;Loki;)V

    .line 14
    .line 15
    .line 16
    iput-object v0, p0, Lmrr;->d:Lmsv;

    .line 17
    .line 18
    iget-object v0, p0, Lmrr;->c:Lnls;

    .line 19
    .line 20
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 21
    .line 22
    .line 23
    move-result-object v1

    .line 24
    iput-object v1, v0, Lnls;->s:Loki;

    .line 25
    .line 26
    iget-object v0, v0, Lnls;->f:Lnkr;

    .line 27
    .line 28
    iget-object v0, v0, Lnkr;->c:Lnli;

    .line 29
    .line 30
    iput-object v1, v0, Lnli;->q:Loki;

    .line 31
    .line 32
    iget-object v0, p0, Lmrr;->x:Lphe;

    .line 33
    .line 34
    sget-object v1, Lnqi;->b:Lnqi;

    .line 35
    .line 36
    invoke-virtual {v0, v1}, Lphe;->g(Ljava/util/concurrent/Executor;)V

    .line 37
    .line 38
    .line 39
    iget-object v0, p0, Lmrr;->t:Lmtp;

    .line 40
    .line 41
    sget-object v1, Lyav;->a:Lyav;

    .line 42
    .line 43
    invoke-virtual {v0, v1}, Lmtp;->e(Ljava/util/concurrent/Executor;)V

    .line 44
    .line 45
    .line 46
    iget-object v0, p0, Lmrr;->u:Lqpd;

    .line 47
    .line 48
    invoke-virtual {v0, v1}, Lqpd;->e(Ljava/util/concurrent/Executor;)V

    .line 49
    .line 50
    .line 51
    iget-object v0, p0, Lmrr;->v:Lqpd;

    .line 52
    .line 53
    invoke-virtual {v0, v1}, Lqpd;->e(Ljava/util/concurrent/Executor;)V

    .line 54
    .line 55
    .line 56
    sget-object v0, Lnqi;->a:Lnqi;

    .line 57
    .line 58
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 59
    .line 60
    .line 61
    move-result-object v1

    .line 62
    iget-object v2, p0, Lmrr;->r:Lojx;

    .line 63
    .line 64
    const-class v3, Lojy;

    .line 65
    .line 66
    invoke-virtual {v1, v2, v3, v0}, Lqpm;->a(Lqpl;Ljava/lang/Class;Ljava/util/concurrent/Executor;)Lqph;

    .line 67
    .line 68
    .line 69
    iget-object v0, p0, Lmrr;->B:Lpjh;

    .line 70
    .line 71
    if-nez v0, :cond_0

    .line 72
    .line 73
    new-instance v0, Lcyj;

    .line 74
    .line 75
    const/16 v1, 0x9

    .line 76
    .line 77
    invoke-direct {v0, p0, v1}, Lcyj;-><init>(Ljava/lang/Object;I)V

    .line 78
    .line 79
    .line 80
    const/16 v1, 0x3e

    .line 81
    .line 82
    const/4 v2, 0x0

    .line 83
    filled-new-array {v1, v2}, [I

    .line 84
    .line 85
    .line 86
    move-result-object v1

    .line 87
    const v3, 0x7f140d00

    .line 88
    .line 89
    .line 90
    const/4 v4, 0x2

    .line 91
    invoke-static {v3, v0, v2, v4, v1}, Lrhg;->c(ILjava/util/concurrent/Callable;II[I)Lpjh;

    .line 92
    .line 93
    .line 94
    move-result-object v0

    .line 95
    iput-object v0, p0, Lmrr;->B:Lpjh;

    .line 96
    .line 97
    :cond_0
    return-void
.end method

.method public final k(Landroid/view/inputmethod/EditorInfo;Z)V
    .locals 2

    .line 1
    iput-object p1, p0, Lojv;->P:Landroid/view/inputmethod/EditorInfo;

    .line 2
    .line 3
    iput-boolean p2, p0, Lmrr;->j:Z

    .line 4
    .line 5
    iget-object v0, p0, Lmrr;->c:Lnls;

    .line 6
    .line 7
    invoke-virtual {v0, p1, p2}, Lnls;->f(Landroid/view/inputmethod/EditorInfo;Z)V

    .line 8
    .line 9
    .line 10
    invoke-static {}, Lmtq;->A()Z

    .line 11
    .line 12
    .line 13
    move-result v1

    .line 14
    if-eqz v1, :cond_0

    .line 15
    .line 16
    invoke-virtual {v0}, Lnls;->n()Z

    .line 17
    .line 18
    .line 19
    move-result v0

    .line 20
    if-nez v0, :cond_0

    .line 21
    .line 22
    invoke-static {}, Lmtq;->j()V

    .line 23
    .line 24
    .line 25
    :cond_0
    iget-object p0, p0, Lmrr;->e:Lmrz;

    .line 26
    .line 27
    iput-boolean p2, p0, Lmrz;->e:Z

    .line 28
    .line 29
    if-eqz p2, :cond_1

    .line 30
    .line 31
    iput-object p1, p0, Lmrz;->f:Landroid/view/inputmethod/EditorInfo;

    .line 32
    .line 33
    :cond_1
    return-void
.end method

.method public final n()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final t()V
    .locals 2

    .line 1
    invoke-virtual {p0}, Lojv;->af()Landroid/content/Context;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const-string v1, "android.permission.RECORD_AUDIO"

    .line 6
    .line 7
    filled-new-array {v1}, [Ljava/lang/String;

    .line 8
    .line 9
    .line 10
    move-result-object v1

    .line 11
    invoke-static {v0, v1}, Lqtj;->c(Landroid/content/Context;[Ljava/lang/String;)Z

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    if-eqz v0, :cond_1

    .line 16
    .line 17
    invoke-virtual {p0}, Lojv;->af()Landroid/content/Context;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    invoke-static {p0}, Lmrr;->E(Landroid/content/Context;)Z

    .line 22
    .line 23
    .line 24
    move-result p0

    .line 25
    if-eqz p0, :cond_0

    .line 26
    .line 27
    invoke-static {}, Lmtq;->m()V

    .line 28
    .line 29
    .line 30
    goto :goto_0

    .line 31
    :cond_0
    invoke-static {}, Lmtq;->p()V

    .line 32
    .line 33
    .line 34
    :cond_1
    :goto_0
    return-void
.end method

.method public final u()V
    .locals 3

    .line 1
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const-class v1, Lmtq;

    .line 6
    .line 7
    invoke-virtual {v0, v1}, Lqpm;->b(Ljava/lang/Class;)Lqpi;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    check-cast v0, Lmtq;

    .line 12
    .line 13
    const/4 v1, 0x0

    .line 14
    if-nez v0, :cond_0

    .line 15
    .line 16
    move-object v0, v1

    .line 17
    goto :goto_0

    .line 18
    :cond_0
    invoke-virtual {v0}, Lmtq;->c()Lmsa;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    :goto_0
    if-nez v0, :cond_1

    .line 23
    .line 24
    iget-object v0, p0, Lmrr;->q:Lngt;

    .line 25
    .line 26
    if-eqz v0, :cond_3

    .line 27
    .line 28
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 29
    .line 30
    .line 31
    move-result-object v0

    .line 32
    iget-object v2, p0, Lmrr;->q:Lngt;

    .line 33
    .line 34
    invoke-virtual {v0, v2}, Loki;->ea(Lngt;)V

    .line 35
    .line 36
    .line 37
    iput-object v1, p0, Lmrr;->q:Lngt;

    .line 38
    .line 39
    goto :goto_1

    .line 40
    :cond_1
    invoke-static {}, Lojy;->a()Ljava/lang/Class;

    .line 41
    .line 42
    .line 43
    move-result-object v0

    .line 44
    if-nez v0, :cond_2

    .line 45
    .line 46
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 47
    .line 48
    .line 49
    move-result-object v0

    .line 50
    invoke-virtual {v0}, Loki;->B()Lqge;

    .line 51
    .line 52
    .line 53
    move-result-object v0

    .line 54
    sget-object v2, Lqge;->j:Lqge;

    .line 55
    .line 56
    if-ne v0, v2, :cond_2

    .line 57
    .line 58
    iget-object v0, p0, Lmrr;->q:Lngt;

    .line 59
    .line 60
    if-eqz v0, :cond_3

    .line 61
    .line 62
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 63
    .line 64
    .line 65
    move-result-object v0

    .line 66
    iget-object v2, p0, Lmrr;->q:Lngt;

    .line 67
    .line 68
    invoke-virtual {v0, v2}, Loki;->ea(Lngt;)V

    .line 69
    .line 70
    .line 71
    iput-object v1, p0, Lmrr;->q:Lngt;

    .line 72
    .line 73
    goto :goto_1

    .line 74
    :cond_2
    iget-object v0, p0, Lmrr;->q:Lngt;

    .line 75
    .line 76
    if-nez v0, :cond_3

    .line 77
    .line 78
    new-instance v0, Lkci;

    .line 79
    .line 80
    const/4 v1, 0x3

    .line 81
    invoke-direct {v0, p0, v1}, Lkci;-><init>(Ljava/lang/Object;I)V

    .line 82
    .line 83
    .line 84
    iput-object v0, p0, Lmrr;->q:Lngt;

    .line 85
    .line 86
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 87
    .line 88
    .line 89
    move-result-object v0

    .line 90
    iget-object p0, p0, Lmrr;->q:Lngt;

    .line 91
    .line 92
    invoke-virtual {v0, p0}, Loki;->eh(Lngt;)V

    .line 93
    .line 94
    .line 95
    :cond_3
    :goto_1
    return-void
.end method

.method public final v()V
    .locals 1

    .line 1
    iget-boolean v0, p0, Lmrr;->l:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    invoke-virtual {v0, p0}, Loki;->c(Lnzf;)V

    .line 10
    .line 11
    .line 12
    const/4 v0, 0x0

    .line 13
    iput-boolean v0, p0, Lmrr;->l:Z

    .line 14
    .line 15
    :cond_0
    return-void
.end method

.method public final w()V
    .locals 2

    .line 1
    iget-object v0, p0, Lmrr;->m:Ljava/lang/Runnable;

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
    iput-object v0, p0, Lmrr;->m:Ljava/lang/Runnable;

    .line 14
    .line 15
    :cond_0
    return-void
.end method

.method public final x(ZLpvf;Lmsa;)V
    .locals 6

    .line 1
    sget-object v0, Lmrr;->a:Lxhg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lxhd;

    .line 8
    .line 9
    const/16 v1, 0x1ea

    .line 10
    .line 11
    const-string v2, "AccessoryInputModeManager.java"

    .line 12
    .line 13
    const-string v3, "com/google/android/libraries/inputmethod/accessory/AccessoryInputModeManager"

    .line 14
    .line 15
    const-string v4, "switchToFloatingKeyboardMode"

    .line 16
    .line 17
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    check-cast v0, Lxhd;

    .line 22
    .line 23
    const-string v1, "Switching to floating keyboard mode, useCustomizedKeyboardSize=%b, accessoryInputMode=%s"

    .line 24
    .line 25
    invoke-interface {v0, v1, p1, p3}, Lxhd;->M(Ljava/lang/String;ZLjava/lang/Object;)V

    .line 26
    .line 27
    .line 28
    const/4 v0, 0x1

    .line 29
    iput-boolean v0, p0, Lmrr;->o:Z

    .line 30
    .line 31
    invoke-virtual {p0}, Lojv;->ag()Landroid/content/Context;

    .line 32
    .line 33
    .line 34
    move-result-object v0

    .line 35
    if-nez v0, :cond_0

    .line 36
    .line 37
    invoke-virtual {p0}, Lojv;->af()Landroid/content/Context;

    .line 38
    .line 39
    .line 40
    move-result-object v0

    .line 41
    :cond_0
    move-object v2, v0

    .line 42
    new-instance v0, Lmrj;

    .line 43
    .line 44
    move-object v1, p0

    .line 45
    move v3, p1

    .line 46
    move-object v4, p2

    .line 47
    move-object v5, p3

    .line 48
    invoke-direct/range {v0 .. v5}, Lmrj;-><init>(Lmrr;Landroid/content/Context;ZLpvf;Lmsa;)V

    .line 49
    .line 50
    .line 51
    invoke-direct {v1, v0}, Lmrr;->D(Lpjl;)V

    .line 52
    .line 53
    .line 54
    invoke-static {v5}, Lmtq;->z(Lmsa;)Z

    .line 55
    .line 56
    .line 57
    move-result p0

    .line 58
    if-nez p0, :cond_1

    .line 59
    .line 60
    iget-object p0, v1, Lmrr;->y:Lmvd;

    .line 61
    .line 62
    if-nez p0, :cond_2

    .line 63
    .line 64
    invoke-static {}, Lmvd;->c()Lmuy;

    .line 65
    .line 66
    .line 67
    move-result-object p0

    .line 68
    const-string p1, "close_accessory_floating_keyboard"

    .line 69
    .line 70
    invoke-virtual {p0, p1}, Lmuy;->l(Ljava/lang/String;)V

    .line 71
    .line 72
    .line 73
    const p1, 0x7f0806b8

    .line 74
    .line 75
    .line 76
    invoke-virtual {p0, p1}, Lmuy;->i(I)V

    .line 77
    .line 78
    .line 79
    new-instance p1, Lqey;

    .line 80
    .line 81
    sget-object p2, Lqge;->j:Lqge;

    .line 82
    .line 83
    const p3, 0x7fffffff

    .line 84
    .line 85
    .line 86
    const/16 v0, -0x2785

    .line 87
    .line 88
    const/4 v2, 0x0

    .line 89
    invoke-direct {p1, v0, v2, p2, p3}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 90
    .line 91
    .line 92
    invoke-virtual {p0, p1}, Lmuy;->o(Lqey;)V

    .line 93
    .line 94
    .line 95
    const p1, 0x7f140034

    .line 96
    .line 97
    .line 98
    invoke-virtual {p0, p1}, Lmuy;->h(I)V

    .line 99
    .line 100
    .line 101
    const p1, 0x7f0e06ff

    .line 102
    .line 103
    .line 104
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 105
    .line 106
    .line 107
    move-result-object p1

    .line 108
    const-string p2, "layout"

    .line 109
    .line 110
    invoke-virtual {p0, p2, p1}, Lmuy;->c(Ljava/lang/String;Ljava/lang/Object;)V

    .line 111
    .line 112
    .line 113
    invoke-virtual {p0}, Lmuy;->a()Lmvd;

    .line 114
    .line 115
    .line 116
    move-result-object p0

    .line 117
    iput-object p0, v1, Lmrr;->y:Lmvd;

    .line 118
    .line 119
    const p1, 0x7f0b04f8

    .line 120
    .line 121
    .line 122
    invoke-static {p1, p0}, Lmvp;->a(ILmvd;)V

    .line 123
    .line 124
    .line 125
    goto :goto_0

    .line 126
    :cond_1
    invoke-direct {v1}, Lmrr;->B()V

    .line 127
    .line 128
    .line 129
    :cond_2
    :goto_0
    return-void
.end method

.method public final y()V
    .locals 3

    .line 1
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const-class v1, Lmtq;

    .line 6
    .line 7
    invoke-virtual {v0, v1}, Lqpm;->b(Ljava/lang/Class;)Lqpi;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    check-cast v0, Lmtq;

    .line 12
    .line 13
    if-nez v0, :cond_0

    .line 14
    .line 15
    const/4 v0, 0x0

    .line 16
    goto :goto_0

    .line 17
    :cond_0
    invoke-virtual {v0}, Lmtq;->c()Lmsa;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    :goto_0
    invoke-static {v0}, Lmtq;->z(Lmsa;)Z

    .line 22
    .line 23
    .line 24
    move-result v0

    .line 25
    if-eqz v0, :cond_1

    .line 26
    .line 27
    sget-object v0, Lqge;->b:Lqge;

    .line 28
    .line 29
    goto :goto_1

    .line 30
    :cond_1
    sget-object v0, Lqge;->j:Lqge;

    .line 31
    .line 32
    :goto_1
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 33
    .line 34
    .line 35
    move-result-object v1

    .line 36
    invoke-virtual {v1, v0}, Loki;->av(Lqge;)Z

    .line 37
    .line 38
    .line 39
    move-result v1

    .line 40
    if-eqz v1, :cond_2

    .line 41
    .line 42
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 43
    .line 44
    .line 45
    move-result-object v1

    .line 46
    const/16 v2, -0x2714

    .line 47
    .line 48
    invoke-static {v2, v0}, Lojj;->e(ILjava/lang/Object;)Lojj;

    .line 49
    .line 50
    .line 51
    move-result-object v0

    .line 52
    invoke-virtual {v1, v0}, Loki;->O(Lojj;)V

    .line 53
    .line 54
    .line 55
    :cond_2
    invoke-direct {p0}, Lmrr;->C()V

    .line 56
    .line 57
    .line 58
    return-void
.end method

.method public final z(Landroid/view/inputmethod/CursorAnchorInfo;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lmrr;->i:Landroid/view/inputmethod/CursorAnchorInfo;

    .line 2
    .line 3
    return-void
.end method
