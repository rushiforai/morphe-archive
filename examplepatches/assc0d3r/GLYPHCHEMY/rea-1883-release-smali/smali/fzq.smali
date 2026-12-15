.class public final Lfzq;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lobz;
.implements Lfza;


# static fields
.field static final c:Lomh;

.field public static final d:Lxhg;

.field private static final l:J

.field private static volatile m:Lfzq;

.field private static final n:Ljava/lang/Object;

.field private static volatile o:Lycf;

.field private static final p:Ljava/lang/Object;

.field private static volatile q:Lycf;

.field private static final r:Ljava/lang/Object;

.field private static volatile s:Lurb;


# instance fields
.field public final e:Ljava/util/Set;

.field public final f:Ljava/util/Map;

.field public final g:Landroid/app/Application;

.field public final h:Lqhw;

.field public final i:Lyce;

.field public final j:Ljava/util/concurrent/atomic/AtomicReference;

.field public final k:Lriv;

.field private final t:Lfyr;

.field private u:Lomf;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "superpacks_enable_history_trace"

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    sput-object v0, Lfzq;->c:Lomh;

    .line 9
    .line 10
    sget-object v0, Ljava/util/concurrent/TimeUnit;->SECONDS:Ljava/util/concurrent/TimeUnit;

    .line 11
    .line 12
    const-wide/16 v0, 0x2710

    .line 13
    .line 14
    sput-wide v0, Lfzq;->l:J

    .line 15
    .line 16
    const-string v0, "com/google/android/apps/inputmethod/libs/dataservice/superpacks/SuperpacksManagerImpl"

    .line 17
    .line 18
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    sput-object v0, Lfzq;->d:Lxhg;

    .line 23
    .line 24
    new-instance v0, Ljava/lang/Object;

    .line 25
    .line 26
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 27
    .line 28
    .line 29
    sput-object v0, Lfzq;->n:Ljava/lang/Object;

    .line 30
    .line 31
    new-instance v0, Ljava/lang/Object;

    .line 32
    .line 33
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 34
    .line 35
    .line 36
    sput-object v0, Lfzq;->p:Ljava/lang/Object;

    .line 37
    .line 38
    new-instance v0, Ljava/lang/Object;

    .line 39
    .line 40
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 41
    .line 42
    .line 43
    sput-object v0, Lfzq;->r:Ljava/lang/Object;

    .line 44
    .line 45
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lqhw;Lyce;Lfyr;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/util/HashSet;

    .line 5
    .line 6
    invoke-direct {v0}, Ljava/util/HashSet;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lfzq;->e:Ljava/util/Set;

    .line 10
    .line 11
    new-instance v0, Ljava/util/HashMap;

    .line 12
    .line 13
    invoke-direct {v0}, Ljava/util/HashMap;-><init>()V

    .line 14
    .line 15
    .line 16
    iput-object v0, p0, Lfzq;->f:Ljava/util/Map;

    .line 17
    .line 18
    new-instance v0, Lfzh;

    .line 19
    .line 20
    invoke-direct {v0, p0}, Lfzh;-><init>(Lfzq;)V

    .line 21
    .line 22
    .line 23
    iput-object v0, p0, Lfzq;->k:Lriv;

    .line 24
    .line 25
    invoke-virtual {p1}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 26
    .line 27
    .line 28
    move-result-object p1

    .line 29
    check-cast p1, Landroid/app/Application;

    .line 30
    .line 31
    iput-object p1, p0, Lfzq;->g:Landroid/app/Application;

    .line 32
    .line 33
    iput-object p2, p0, Lfzq;->h:Lqhw;

    .line 34
    .line 35
    iput-object p3, p0, Lfzq;->i:Lyce;

    .line 36
    .line 37
    new-instance p1, Ljava/util/concurrent/atomic/AtomicReference;

    .line 38
    .line 39
    invoke-direct {p1}, Ljava/util/concurrent/atomic/AtomicReference;-><init>()V

    .line 40
    .line 41
    .line 42
    iput-object p1, p0, Lfzq;->j:Ljava/util/concurrent/atomic/AtomicReference;

    .line 43
    .line 44
    sget-object p1, Lobw;->b:Lobw;

    .line 45
    .line 46
    invoke-virtual {p1, p0}, Lobw;->a(Lobz;)V

    .line 47
    .line 48
    .line 49
    iput-object p4, p0, Lfzq;->t:Lfyr;

    .line 50
    .line 51
    return-void
.end method

.method public static s(Landroid/content/Context;)Lfzq;
    .locals 5

    .line 1
    sget-object v0, Lfzq;->m:Lfzq;

    .line 2
    .line 3
    if-nez v0, :cond_1

    .line 4
    .line 5
    const-class v1, Lfzq;

    .line 6
    .line 7
    monitor-enter v1

    .line 8
    :try_start_0
    sget-object v0, Lfzq;->m:Lfzq;

    .line 9
    .line 10
    if-nez v0, :cond_0

    .line 11
    .line 12
    new-instance v0, Lfzq;

    .line 13
    .line 14
    sget v2, Lqht;->a:I

    .line 15
    .line 16
    sget-object v2, Lqhw;->e:Ljava/util/concurrent/atomic/AtomicReference;

    .line 17
    .line 18
    invoke-virtual {v2}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    move-result-object v2

    .line 22
    check-cast v2, Lqhw;

    .line 23
    .line 24
    invoke-static {}, Lfzq;->v()Lycf;

    .line 25
    .line 26
    .line 27
    move-result-object v3

    .line 28
    new-instance v4, Lfyr;

    .line 29
    .line 30
    invoke-direct {v4, p0}, Lfyr;-><init>(Landroid/content/Context;)V

    .line 31
    .line 32
    .line 33
    invoke-direct {v0, p0, v2, v3, v4}, Lfzq;-><init>(Landroid/content/Context;Lqhw;Lyce;Lfyr;)V

    .line 34
    .line 35
    .line 36
    sput-object v0, Lfzq;->m:Lfzq;

    .line 37
    .line 38
    :cond_0
    monitor-exit v1

    .line 39
    goto :goto_1

    .line 40
    :goto_0
    monitor-exit v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 41
    throw p0

    .line 42
    :catchall_0
    move-exception p0

    .line 43
    goto :goto_0

    .line 44
    :cond_1
    :goto_1
    return-object v0
.end method

.method public static t(Landroid/content/Context;)Lurb;
    .locals 5

    .line 1
    sget-object v0, Lfzq;->s:Lurb;

    .line 2
    .line 3
    if-nez v0, :cond_4

    .line 4
    .line 5
    sget-object v1, Lfzq;->r:Ljava/lang/Object;

    .line 6
    .line 7
    monitor-enter v1

    .line 8
    :try_start_0
    sget-object v0, Lfzq;->s:Lurb;

    .line 9
    .line 10
    if-nez v0, :cond_3

    .line 11
    .line 12
    invoke-virtual {p0}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    sget v0, Luqn;->a:I

    .line 17
    .line 18
    new-instance v0, Luqm;

    .line 19
    .line 20
    invoke-direct {v0}, Luqm;-><init>()V

    .line 21
    .line 22
    .line 23
    const-class v2, Lcom/google/android/apps/inputmethod/libs/dataservice/superpacks/SuperpacksBackgroundJobService;

    .line 24
    .line 25
    iput-object v2, v0, Luqm;->c:Ljava/lang/Class;

    .line 26
    .line 27
    iput-object p0, v0, Luqm;->b:Landroid/content/Context;

    .line 28
    .line 29
    const/high16 v2, 0x10000000

    .line 30
    .line 31
    iput v2, v0, Luqm;->f:I

    .line 32
    .line 33
    const v2, 0x10003fff

    .line 34
    .line 35
    .line 36
    iput v2, v0, Luqm;->g:I

    .line 37
    .line 38
    invoke-virtual {v0}, Luqm;->a()Luqn;

    .line 39
    .line 40
    .line 41
    move-result-object v0

    .line 42
    sget v2, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 43
    .line 44
    const/16 v3, 0x23

    .line 45
    .line 46
    if-ge v2, v3, :cond_2

    .line 47
    .line 48
    const-class v2, Lcom/google/android/apps/inputmethod/libs/dataservice/superpacks/SuperpacksForegroundTaskService;

    .line 49
    .line 50
    new-instance v3, Luqe;

    .line 51
    .line 52
    invoke-direct {v3, p0, v2}, Luqe;-><init>(Landroid/content/Context;Ljava/lang/Class;)V

    .line 53
    .line 54
    .line 55
    new-instance p0, Labyt;

    .line 56
    .line 57
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 58
    .line 59
    .line 60
    new-instance v2, Lfzb;

    .line 61
    .line 62
    const/4 v4, 0x1

    .line 63
    invoke-direct {v2, v4}, Lfzb;-><init>(I)V

    .line 64
    .line 65
    .line 66
    invoke-virtual {p0, v3, v2}, Labyt;->d(Lurb;Lwrm;)V

    .line 67
    .line 68
    .line 69
    new-instance v2, Lfzb;

    .line 70
    .line 71
    const/4 v3, 0x0

    .line 72
    invoke-direct {v2, v3}, Lfzb;-><init>(I)V

    .line 73
    .line 74
    .line 75
    invoke-virtual {p0, v0, v2}, Labyt;->d(Lurb;Lwrm;)V

    .line 76
    .line 77
    .line 78
    iget-object v0, p0, Labyt;->b:Ljava/lang/Object;

    .line 79
    .line 80
    if-eqz v0, :cond_0

    .line 81
    .line 82
    check-cast v0, Lwys;

    .line 83
    .line 84
    invoke-virtual {v0}, Lwys;->g()Lwyx;

    .line 85
    .line 86
    .line 87
    move-result-object v0

    .line 88
    iput-object v0, p0, Labyt;->a:Ljava/lang/Object;

    .line 89
    .line 90
    goto :goto_0

    .line 91
    :cond_0
    iget-object v0, p0, Labyt;->a:Ljava/lang/Object;

    .line 92
    .line 93
    if-nez v0, :cond_1

    .line 94
    .line 95
    sget-object v0, Lxed;->a:Lwyx;

    .line 96
    .line 97
    iput-object v0, p0, Labyt;->a:Ljava/lang/Object;

    .line 98
    .line 99
    :cond_1
    :goto_0
    new-instance v0, Luqj;

    .line 100
    .line 101
    iget-object p0, p0, Labyt;->a:Ljava/lang/Object;

    .line 102
    .line 103
    check-cast p0, Lwyx;

    .line 104
    .line 105
    invoke-direct {v0, p0}, Luqj;-><init>(Lwyx;)V

    .line 106
    .line 107
    .line 108
    :cond_2
    sput-object v0, Lfzq;->s:Lurb;

    .line 109
    .line 110
    :cond_3
    monitor-exit v1

    .line 111
    goto :goto_2

    .line 112
    :goto_1
    monitor-exit v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 113
    throw p0

    .line 114
    :catchall_0
    move-exception p0

    .line 115
    goto :goto_1

    .line 116
    :cond_4
    :goto_2
    return-object v0
.end method

.method public static v()Lycf;
    .locals 3

    .line 1
    sget-object v0, Lfzq;->o:Lycf;

    .line 2
    .line 3
    if-nez v0, :cond_1

    .line 4
    .line 5
    sget-object v1, Lfzq;->n:Ljava/lang/Object;

    .line 6
    .line 7
    monitor-enter v1

    .line 8
    :try_start_0
    sget-object v0, Lfzq;->o:Lycf;

    .line 9
    .line 10
    if-nez v0, :cond_0

    .line 11
    .line 12
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 13
    .line 14
    .line 15
    const-string v0, "sp-control"

    .line 16
    .line 17
    const/16 v2, 0xb

    .line 18
    .line 19
    invoke-static {v0, v2}, Lnqa;->i(Ljava/lang/String;I)Lycf;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    sput-object v0, Lfzq;->o:Lycf;

    .line 24
    .line 25
    :cond_0
    monitor-exit v1

    .line 26
    goto :goto_1

    .line 27
    :goto_0
    monitor-exit v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 28
    throw v0

    .line 29
    :catchall_0
    move-exception v0

    .line 30
    goto :goto_0

    .line 31
    :cond_1
    :goto_1
    return-object v0
.end method

.method public static w()Lycf;
    .locals 3

    .line 1
    sget-object v0, Lfzq;->q:Lycf;

    .line 2
    .line 3
    if-nez v0, :cond_1

    .line 4
    .line 5
    sget-object v1, Lfzq;->p:Ljava/lang/Object;

    .line 6
    .line 7
    monitor-enter v1

    .line 8
    :try_start_0
    sget-object v0, Lfzq;->q:Lycf;

    .line 9
    .line 10
    if-nez v0, :cond_0

    .line 11
    .line 12
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 13
    .line 14
    .line 15
    const-string v0, "sp-download"

    .line 16
    .line 17
    const/16 v2, 0xb

    .line 18
    .line 19
    invoke-static {v0, v2}, Lnqa;->i(Ljava/lang/String;I)Lycf;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    sput-object v0, Lfzq;->q:Lycf;

    .line 24
    .line 25
    :cond_0
    monitor-exit v1

    .line 26
    goto :goto_1

    .line 27
    :goto_0
    monitor-exit v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 28
    throw v0

    .line 29
    :catchall_0
    move-exception v0

    .line 30
    goto :goto_0

    .line 31
    :cond_1
    :goto_1
    return-object v0
.end method


# virtual methods
.method public final a()Lfyq;
    .locals 0

    .line 1
    iget-object p0, p0, Lfzq;->t:Lfyr;

    .line 2
    .line 3
    return-object p0
.end method

.method public final b(Ljava/lang/String;)Lfyv;
    .locals 1

    .line 1
    :try_start_0
    new-instance v0, Lfyv;

    .line 2
    .line 3
    iget-object p0, p0, Lfzq;->j:Ljava/util/concurrent/atomic/AtomicReference;

    .line 4
    .line 5
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    check-cast p0, Luin;

    .line 10
    .line 11
    invoke-virtual {p0, p1}, Luin;->b(Ljava/lang/String;)Lulq;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    invoke-direct {v0, p0}, Lfyv;-><init>(Lulq;)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 16
    .line 17
    .line 18
    goto :goto_0

    .line 19
    :catch_0
    sget-object v0, Lfyv;->a:Lfyv;

    .line 20
    .line 21
    :goto_0
    return-object v0
.end method

.method public final c(Ljava/lang/String;)Lycb;
    .locals 4

    .line 1
    invoke-virtual {p0, p1}, Lfzq;->u(Ljava/lang/String;)Lycb;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-static {v0}, Lybv;->v(Lycb;)Lybv;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    new-instance v1, Lfzd;

    .line 10
    .line 11
    const/4 v2, 0x1

    .line 12
    const/4 v3, 0x0

    .line 13
    invoke-direct {v1, p0, p1, v2, v3}, Lfzd;-><init>(Lfzq;Ljava/lang/String;I[B)V

    .line 14
    .line 15
    .line 16
    iget-object p1, p0, Lfzq;->i:Lyce;

    .line 17
    .line 18
    invoke-virtual {v0, v1, p1}, Lybv;->x(Lyah;Ljava/util/concurrent/Executor;)Lybv;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    new-instance v1, Lfzf;

    .line 23
    .line 24
    invoke-direct {v1, p0, v2, v3}, Lfzf;-><init>(Lfzq;I[B)V

    .line 25
    .line 26
    .line 27
    invoke-virtual {v0, v1, p1}, Lybv;->x(Lyah;Ljava/util/concurrent/Executor;)Lybv;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    return-object p0
.end method

.method public final d(Ljava/lang/String;)Lycb;
    .locals 4

    .line 1
    invoke-virtual {p0, p1}, Lfzq;->u(Ljava/lang/String;)Lycb;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    new-instance v1, Lfzk;

    .line 6
    .line 7
    const/4 v2, 0x1

    .line 8
    const/4 v3, 0x0

    .line 9
    invoke-direct {v1, p0, p1, v2, v3}, Lfzk;-><init>(Lfzq;Ljava/lang/String;I[B)V

    .line 10
    .line 11
    .line 12
    sget p1, Lyab;->c:I

    .line 13
    .line 14
    iget-object p1, p0, Lfzq;->i:Lyce;

    .line 15
    .line 16
    new-instance v2, Lxzz;

    .line 17
    .line 18
    invoke-direct {v2, v0, v1}, Lxzz;-><init>(Lycb;Lyah;)V

    .line 19
    .line 20
    .line 21
    invoke-static {p1, v2}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 22
    .line 23
    .line 24
    move-result-object v1

    .line 25
    invoke-interface {v0, v2, v1}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 26
    .line 27
    .line 28
    new-instance v0, Lfze;

    .line 29
    .line 30
    invoke-direct {v0, p0}, Lfze;-><init>(Lfzq;)V

    .line 31
    .line 32
    .line 33
    new-instance p0, Lxzz;

    .line 34
    .line 35
    invoke-direct {p0, v2, v0}, Lxzz;-><init>(Lycb;Lyah;)V

    .line 36
    .line 37
    .line 38
    invoke-static {p1, p0}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 39
    .line 40
    .line 41
    move-result-object p1

    .line 42
    invoke-interface {v2, p0, p1}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 43
    .line 44
    .line 45
    return-object p0
.end method

.method public final dump(Landroid/util/Printer;Z)V
    .locals 7

    .line 1
    iget-object v0, p0, Lfzq;->j:Ljava/util/concurrent/atomic/AtomicReference;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Luin;

    .line 8
    .line 9
    if-nez v0, :cond_0

    .line 10
    .line 11
    const-string p0, "Superpacks not yet setup."

    .line 12
    .line 13
    invoke-interface {p1, p0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    return-void

    .line 17
    :cond_0
    :try_start_0
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    iget-object v1, v1, Lnqa;->d:Lycf;

    .line 22
    .line 23
    new-instance v2, Lkuj;

    .line 24
    .line 25
    const/4 v3, 0x1

    .line 26
    invoke-direct {v2, v0, p2, v3}, Lkuj;-><init>(Ljava/lang/Object;ZI)V

    .line 27
    .line 28
    .line 29
    invoke-interface {v1, v2}, Lycf;->hW(Ljava/util/concurrent/Callable;)Lycb;

    .line 30
    .line 31
    .line 32
    move-result-object v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_3

    .line 33
    :try_start_1
    sget-object v1, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 34
    .line 35
    const-wide/16 v2, 0x1f4

    .line 36
    .line 37
    invoke-interface {v0, v2, v3, v1}, Lycb;->get(JLjava/util/concurrent/TimeUnit;)Ljava/lang/Object;

    .line 38
    .line 39
    .line 40
    move-result-object v0

    .line 41
    check-cast v0, Ljava/lang/String;
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_0
    .catchall {:try_start_1 .. :try_end_1} :catchall_3

    .line 42
    .line 43
    goto :goto_0

    .line 44
    :catch_0
    :try_start_2
    const-string v0, "Superpacks#getStatusReport timeout"

    .line 45
    .line 46
    :goto_0
    invoke-interface {p1, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 47
    .line 48
    .line 49
    iget-object v0, p0, Lfzq;->t:Lfyr;

    .line 50
    .line 51
    new-instance v1, Ljava/lang/StringBuilder;

    .line 52
    .line 53
    invoke-direct {v1}, Ljava/lang/StringBuilder;-><init>()V

    .line 54
    .line 55
    .line 56
    const-string v2, "## FG Report:  "

    .line 57
    .line 58
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 59
    .line 60
    .line 61
    iget-object v2, v0, Lfyr;->b:Ljava/util/Set;

    .line 62
    .line 63
    monitor-enter v2
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_3

    .line 64
    :try_start_3
    invoke-interface {v2}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 65
    .line 66
    .line 67
    move-result-object v3

    .line 68
    :goto_1
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 69
    .line 70
    .line 71
    move-result v4

    .line 72
    if-eqz v4, :cond_1

    .line 73
    .line 74
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 75
    .line 76
    .line 77
    move-result-object v4

    .line 78
    check-cast v4, Lukd;

    .line 79
    .line 80
    const-string v5, "\n- In progress: "

    .line 81
    .line 82
    invoke-virtual {v1, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 83
    .line 84
    .line 85
    invoke-virtual {v1, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 86
    .line 87
    .line 88
    goto :goto_1

    .line 89
    :cond_1
    monitor-exit v2
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_2

    .line 90
    :try_start_4
    iget-object v2, v0, Lfyr;->c:Ljava/util/List;

    .line 91
    .line 92
    monitor-enter v2
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_3

    .line 93
    :try_start_5
    invoke-interface {v2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 94
    .line 95
    .line 96
    move-result-object v3

    .line 97
    :goto_2
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 98
    .line 99
    .line 100
    move-result v4

    .line 101
    if-eqz v4, :cond_2

    .line 102
    .line 103
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 104
    .line 105
    .line 106
    move-result-object v4

    .line 107
    check-cast v4, Lukd;

    .line 108
    .line 109
    const-string v5, "\n- Failed : "

    .line 110
    .line 111
    invoke-virtual {v1, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 112
    .line 113
    .line 114
    invoke-virtual {v1, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 115
    .line 116
    .line 117
    goto :goto_2

    .line 118
    :cond_2
    monitor-exit v2
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_1

    .line 119
    :try_start_6
    iget-object v2, v0, Lfyr;->d:Ljava/util/List;

    .line 120
    .line 121
    monitor-enter v2
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_3

    .line 122
    :try_start_7
    invoke-interface {v2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 123
    .line 124
    .line 125
    move-result-object v3

    .line 126
    :goto_3
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 127
    .line 128
    .line 129
    move-result v4

    .line 130
    if-eqz v4, :cond_3

    .line 131
    .line 132
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 133
    .line 134
    .line 135
    move-result-object v4

    .line 136
    check-cast v4, Lukd;

    .line 137
    .line 138
    const-string v5, "\n- Successful : "

    .line 139
    .line 140
    invoke-virtual {v1, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 141
    .line 142
    .line 143
    invoke-virtual {v1, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 144
    .line 145
    .line 146
    goto :goto_3

    .line 147
    :cond_3
    monitor-exit v2
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_0

    .line 148
    :try_start_8
    iget-object v0, v0, Lfyr;->e:Landroid/app/Application;

    .line 149
    .line 150
    const/4 v2, 0x0

    .line 151
    invoke-static {v0, v2}, Lqzm;->H(Landroid/content/Context;Ljava/lang/String;)Lqzm;

    .line 152
    .line 153
    .line 154
    move-result-object v2

    .line 155
    const-string v3, "\n- Failure count: "

    .line 156
    .line 157
    invoke-virtual {v1, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 158
    .line 159
    .line 160
    const-string v3, "fg_download_failures"

    .line 161
    .line 162
    const/4 v4, 0x0

    .line 163
    invoke-virtual {v2, v3, v4}, Lcgm;->b(Ljava/lang/String;I)I

    .line 164
    .line 165
    .line 166
    move-result v3

    .line 167
    invoke-virtual {v1, v3}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 168
    .line 169
    .line 170
    const-string v3, "\n- Interval start: "

    .line 171
    .line 172
    invoke-virtual {v1, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 173
    .line 174
    .line 175
    const-string v3, "fg_failure_interval_start"

    .line 176
    .line 177
    const-wide/16 v4, 0x0

    .line 178
    .line 179
    invoke-virtual {v2, v3, v4, v5}, Lcgm;->c(Ljava/lang/String;J)J

    .line 180
    .line 181
    .line 182
    move-result-wide v2

    .line 183
    const/16 v4, 0x11

    .line 184
    .line 185
    invoke-static {v0, v2, v3, v4}, Landroid/text/format/DateUtils;->formatDateTime(Landroid/content/Context;JI)Ljava/lang/String;

    .line 186
    .line 187
    .line 188
    move-result-object v0

    .line 189
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 190
    .line 191
    .line 192
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 193
    .line 194
    .line 195
    move-result-object v0

    .line 196
    invoke-interface {p1, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 197
    .line 198
    .line 199
    if-nez p2, :cond_5

    .line 200
    .line 201
    const-string p2, ""

    .line 202
    .line 203
    const-string v5, "SuperpacksManagerImpl.java"

    .line 204
    .line 205
    sget-object v0, Lfzq;->c:Lomh;

    .line 206
    .line 207
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 208
    .line 209
    .line 210
    move-result-object v0

    .line 211
    check-cast v0, Ljava/lang/Boolean;

    .line 212
    .line 213
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 214
    .line 215
    .line 216
    move-result v0

    .line 217
    if-eqz v0, :cond_4

    .line 218
    .line 219
    invoke-virtual {p0}, Lfzq;->y()V
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_3

    .line 220
    .line 221
    .line 222
    :try_start_9
    sget-object p0, Lujr;->a:Lujr;

    .line 223
    .line 224
    sget-wide v0, Lfzq;->l:J

    .line 225
    .line 226
    invoke-virtual {p0, v0, v1}, Lujr;->c(J)Ljava/lang/String;

    .line 227
    .line 228
    .line 229
    move-result-object p2
    :try_end_9
    .catch Ljava/io/IOException; {:try_start_9 .. :try_end_9} :catch_2
    .catch Ljava/lang/IllegalStateException; {:try_start_9 .. :try_end_9} :catch_1
    .catchall {:try_start_9 .. :try_end_9} :catchall_3

    .line 230
    goto :goto_5

    .line 231
    :catch_1
    move-exception v0

    .line 232
    goto :goto_4

    .line 233
    :catch_2
    move-exception v0

    .line 234
    :goto_4
    move-object p0, v0

    .line 235
    move-object v6, p0

    .line 236
    :try_start_a
    sget-object p0, Lfzq;->d:Lxhg;

    .line 237
    .line 238
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 239
    .line 240
    .line 241
    move-result-object v0

    .line 242
    const-string v2, "com/google/android/apps/inputmethod/libs/dataservice/superpacks/SuperpacksManagerImpl"

    .line 243
    .line 244
    const-string v3, "generateHistoryTrace"

    .line 245
    .line 246
    const-string v1, "generateHistoryTrace()"

    .line 247
    .line 248
    const/16 v4, 0x33a

    .line 249
    .line 250
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 251
    .line 252
    .line 253
    const-string p2, "Unable to generate trace"

    .line 254
    .line 255
    :cond_4
    :goto_5
    invoke-static {p2}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 256
    .line 257
    .line 258
    move-result p0

    .line 259
    if-nez p0, :cond_5

    .line 260
    .line 261
    invoke-interface {p1, p2}, Landroid/util/Printer;->println(Ljava/lang/String;)V
    :try_end_a
    .catchall {:try_start_a .. :try_end_a} :catchall_3

    .line 262
    .line 263
    .line 264
    goto :goto_9

    .line 265
    :goto_6
    :try_start_b
    monitor-exit v2
    :try_end_b
    .catchall {:try_start_b .. :try_end_b} :catchall_0

    .line 266
    :try_start_c
    throw p0
    :try_end_c
    .catchall {:try_start_c .. :try_end_c} :catchall_3

    .line 267
    :catchall_0
    move-exception v0

    .line 268
    move-object p0, v0

    .line 269
    goto :goto_6

    .line 270
    :goto_7
    :try_start_d
    monitor-exit v2
    :try_end_d
    .catchall {:try_start_d .. :try_end_d} :catchall_1

    .line 271
    :try_start_e
    throw p0
    :try_end_e
    .catchall {:try_start_e .. :try_end_e} :catchall_3

    .line 272
    :catchall_1
    move-exception v0

    .line 273
    move-object p0, v0

    .line 274
    goto :goto_7

    .line 275
    :goto_8
    :try_start_f
    monitor-exit v2
    :try_end_f
    .catchall {:try_start_f .. :try_end_f} :catchall_2

    .line 276
    :try_start_10
    throw p0
    :try_end_10
    .catchall {:try_start_10 .. :try_end_10} :catchall_3

    .line 277
    :catchall_2
    move-exception v0

    .line 278
    move-object p0, v0

    .line 279
    goto :goto_8

    .line 280
    :catchall_3
    move-exception v0

    .line 281
    move-object p0, v0

    .line 282
    sget-object p2, Lfzq;->d:Lxhg;

    .line 283
    .line 284
    sget-object v0, Lood;->a:Lood;

    .line 285
    .line 286
    invoke-virtual {p2, v0}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 287
    .line 288
    .line 289
    move-result-object p2

    .line 290
    invoke-interface {p2, p0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 291
    .line 292
    .line 293
    move-result-object p0

    .line 294
    check-cast p0, Lxhd;

    .line 295
    .line 296
    const-string p2, "com/google/android/apps/inputmethod/libs/dataservice/superpacks/SuperpacksManagerImpl"

    .line 297
    .line 298
    const-string v0, "dump"

    .line 299
    .line 300
    const/16 v1, 0x311

    .line 301
    .line 302
    const-string v2, "SuperpacksManagerImpl.java"

    .line 303
    .line 304
    invoke-interface {p0, p2, v0, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 305
    .line 306
    .line 307
    move-result-object p0

    .line 308
    check-cast p0, Lxhd;

    .line 309
    .line 310
    const-string p2, "Error obtaining Superpacks internal state"

    .line 311
    .line 312
    invoke-interface {p0, p2}, Lxhd;->t(Ljava/lang/String;)V

    .line 313
    .line 314
    .line 315
    const-string p0, "Error obtaining Superpacks internal state"

    .line 316
    .line 317
    invoke-interface {p1, p0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 318
    .line 319
    .line 320
    :cond_5
    :goto_9
    return-void
.end method

.method public final synthetic dump(Loby;Landroid/util/Printer;Z)V
    .locals 0

    const/4 p1, 0x0

    .line 321
    invoke-interface {p0, p2, p1}, Lobz;->dump(Landroid/util/Printer;Z)V

    return-void
.end method

.method public final e(Ljava/lang/String;Ljava/util/Collection;)Lycb;
    .locals 2

    .line 1
    invoke-virtual {p0, p1}, Lfzq;->u(Ljava/lang/String;)Lycb;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    new-instance v0, Lfzd;

    .line 6
    .line 7
    const/4 v1, 0x2

    .line 8
    invoke-direct {v0, p0, p2, v1}, Lfzd;-><init>(Lfzq;Ljava/util/Collection;I)V

    .line 9
    .line 10
    .line 11
    iget-object p2, p0, Lfzq;->i:Lyce;

    .line 12
    .line 13
    invoke-static {p1, v0, p2}, Lyab;->g(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 14
    .line 15
    .line 16
    move-result-object p1

    .line 17
    new-instance v0, Lfzf;

    .line 18
    .line 19
    const/4 v1, 0x0

    .line 20
    invoke-direct {v0, p0, v1}, Lfzf;-><init>(Lfzq;I)V

    .line 21
    .line 22
    .line 23
    invoke-static {p1, v0, p2}, Lyab;->g(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    return-object p0
.end method

.method public final f(Ljava/lang/String;)Lycb;
    .locals 3

    .line 1
    invoke-virtual {p0, p1}, Lfzq;->u(Ljava/lang/String;)Lycb;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    new-instance v1, Lfyd;

    .line 6
    .line 7
    const/4 v2, 0x2

    .line 8
    invoke-direct {v1, p0, p1, v2}, Lfyd;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 9
    .line 10
    .line 11
    sget p1, Lyab;->c:I

    .line 12
    .line 13
    iget-object p1, p0, Lfzq;->i:Lyce;

    .line 14
    .line 15
    new-instance v2, Lxzz;

    .line 16
    .line 17
    invoke-direct {v2, v0, v1}, Lxzz;-><init>(Lycb;Lyah;)V

    .line 18
    .line 19
    .line 20
    invoke-static {p1, v2}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 21
    .line 22
    .line 23
    move-result-object v1

    .line 24
    invoke-interface {v0, v2, v1}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 25
    .line 26
    .line 27
    new-instance v0, Lfzc;

    .line 28
    .line 29
    const/4 v1, 0x0

    .line 30
    invoke-direct {v0, p0, v1}, Lfzc;-><init>(Lfzq;I)V

    .line 31
    .line 32
    .line 33
    new-instance p0, Lybp;

    .line 34
    .line 35
    invoke-direct {p0, v2, v0}, Lybp;-><init>(Lycb;Lybn;)V

    .line 36
    .line 37
    .line 38
    invoke-interface {v2, p0, p1}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 39
    .line 40
    .line 41
    return-object v2
.end method

.method public final g(Ljava/lang/String;)Lycb;
    .locals 3

    .line 1
    invoke-virtual {p0, p1}, Lfzq;->u(Ljava/lang/String;)Lycb;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    new-instance v1, Lfzk;

    .line 6
    .line 7
    const/4 v2, 0x0

    .line 8
    invoke-direct {v1, p0, p1, v2}, Lfzk;-><init>(Lfzq;Ljava/lang/String;I)V

    .line 9
    .line 10
    .line 11
    sget p1, Lyab;->c:I

    .line 12
    .line 13
    iget-object p0, p0, Lfzq;->i:Lyce;

    .line 14
    .line 15
    new-instance p1, Lxzz;

    .line 16
    .line 17
    invoke-direct {p1, v0, v1}, Lxzz;-><init>(Lycb;Lyah;)V

    .line 18
    .line 19
    .line 20
    invoke-static {p0, p1}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    invoke-interface {v0, p1, p0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 25
    .line 26
    .line 27
    return-object p1
.end method

.method public final getDumpableTag()Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, "SuperpacksManager"

    .line 2
    .line 3
    return-object p0
.end method

.method public final h(Ljava/lang/String;I)Lycb;
    .locals 2

    .line 1
    invoke-virtual {p0, p1}, Lfzq;->u(Ljava/lang/String;)Lycb;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    new-instance v1, Lfzn;

    .line 6
    .line 7
    invoke-direct {v1, p0, p1, p2}, Lfzn;-><init>(Lfzq;Ljava/lang/String;I)V

    .line 8
    .line 9
    .line 10
    sget p1, Lyab;->c:I

    .line 11
    .line 12
    iget-object p0, p0, Lfzq;->i:Lyce;

    .line 13
    .line 14
    new-instance p1, Lxzz;

    .line 15
    .line 16
    invoke-direct {p1, v0, v1}, Lxzz;-><init>(Lycb;Lyah;)V

    .line 17
    .line 18
    .line 19
    invoke-static {p0, p1}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    invoke-interface {v0, p1, p0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 24
    .line 25
    .line 26
    return-object p1
.end method

.method public final i(Ljava/lang/String;ILukh;)Lycb;
    .locals 2

    .line 1
    invoke-virtual {p0, p1}, Lfzq;->u(Ljava/lang/String;)Lycb;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    new-instance v1, Lfzj;

    .line 6
    .line 7
    invoke-direct {v1, p0, p1, p2, p3}, Lfzj;-><init>(Lfzq;Ljava/lang/String;ILukh;)V

    .line 8
    .line 9
    .line 10
    sget p1, Lyab;->c:I

    .line 11
    .line 12
    iget-object p0, p0, Lfzq;->i:Lyce;

    .line 13
    .line 14
    new-instance p1, Lxzz;

    .line 15
    .line 16
    invoke-direct {p1, v0, v1}, Lxzz;-><init>(Lycb;Lyah;)V

    .line 17
    .line 18
    .line 19
    invoke-static {p0, p1}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    invoke-interface {v0, p1, p0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 24
    .line 25
    .line 26
    return-object p1
.end method

.method public final j(Ljava/lang/String;)Lycb;
    .locals 3

    .line 1
    invoke-virtual {p0, p1}, Lfzq;->u(Ljava/lang/String;)Lycb;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    new-instance v1, Lfzd;

    .line 6
    .line 7
    const/4 v2, 0x0

    .line 8
    invoke-direct {v1, p0, p1, v2}, Lfzd;-><init>(Lfzq;Ljava/lang/String;I)V

    .line 9
    .line 10
    .line 11
    iget-object p0, p0, Lfzq;->i:Lyce;

    .line 12
    .line 13
    invoke-static {v0, v1, p0}, Lyab;->g(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    return-object p0
.end method

.method public final k(Ljava/lang/String;Lukc;)Lycb;
    .locals 2

    .line 1
    invoke-virtual {p0, p1}, Lfzq;->u(Ljava/lang/String;)Lycb;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    new-instance v1, Lfzl;

    .line 6
    .line 7
    invoke-direct {v1, p0, p1, p2}, Lfzl;-><init>(Lfzq;Ljava/lang/String;Lukc;)V

    .line 8
    .line 9
    .line 10
    sget p1, Lyab;->c:I

    .line 11
    .line 12
    iget-object p0, p0, Lfzq;->i:Lyce;

    .line 13
    .line 14
    new-instance p1, Lxzz;

    .line 15
    .line 16
    invoke-direct {p1, v0, v1}, Lxzz;-><init>(Lycb;Lyah;)V

    .line 17
    .line 18
    .line 19
    invoke-static {p0, p1}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    invoke-interface {v0, p1, p0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 24
    .line 25
    .line 26
    return-object p1
.end method

.method public final l(Ljava/lang/String;Luhx;Lukc;)Lycb;
    .locals 2

    .line 1
    invoke-virtual {p0, p1}, Lfzq;->u(Ljava/lang/String;)Lycb;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    new-instance v1, Lfzm;

    .line 6
    .line 7
    invoke-direct {v1, p0, p1, p2, p3}, Lfzm;-><init>(Lfzq;Ljava/lang/String;Luhx;Lukc;)V

    .line 8
    .line 9
    .line 10
    sget p1, Lyab;->c:I

    .line 11
    .line 12
    iget-object p0, p0, Lfzq;->i:Lyce;

    .line 13
    .line 14
    new-instance p1, Lxzz;

    .line 15
    .line 16
    invoke-direct {p1, v0, v1}, Lxzz;-><init>(Lycb;Lyah;)V

    .line 17
    .line 18
    .line 19
    invoke-static {p0, p1}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    invoke-interface {v0, p1, p0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 24
    .line 25
    .line 26
    return-object p1
.end method

.method public final m()Lycb;
    .locals 3

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-virtual {p0, v0}, Lfzq;->u(Ljava/lang/String;)Lycb;

    .line 3
    .line 4
    .line 5
    move-result-object v0

    .line 6
    new-instance v1, Lhio;

    .line 7
    .line 8
    const/4 v2, 0x1

    .line 9
    invoke-direct {v1, p0, v2}, Lhio;-><init>(Lfzq;I)V

    .line 10
    .line 11
    .line 12
    iget-object p0, p0, Lfzq;->i:Lyce;

    .line 13
    .line 14
    invoke-static {v0, v1, p0}, Lyab;->g(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    return-object p0
.end method

.method public final n(Lfzt;)V
    .locals 1

    .line 1
    iget-object p0, p0, Lfzq;->f:Ljava/util/Map;

    .line 2
    .line 3
    monitor-enter p0

    .line 4
    :try_start_0
    iget-object v0, p1, Lfzt;->a:Ljava/lang/String;

    .line 5
    .line 6
    invoke-interface {p0, v0, p1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 7
    .line 8
    .line 9
    monitor-exit p0

    .line 10
    return-void

    .line 11
    :goto_0
    monitor-exit p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 12
    throw p1

    .line 13
    :catchall_0
    move-exception p1

    .line 14
    goto :goto_0
.end method

.method public final o()V
    .locals 3

    .line 1
    sget-wide v0, Luqs;->a:J

    .line 2
    .line 3
    sget-object v0, Luqw;->f:Lucg;

    .line 4
    .line 5
    new-instance v1, Lfyy;

    .line 6
    .line 7
    iget-object v2, p0, Lfzq;->h:Lqhw;

    .line 8
    .line 9
    invoke-direct {v1, v2}, Lfyy;-><init>(Lqhw;)V

    .line 10
    .line 11
    .line 12
    invoke-virtual {v0, v1}, Lucg;->t(Ljava/lang/Object;)V

    .line 13
    .line 14
    .line 15
    iget-object v1, p0, Lfzq;->t:Lfyr;

    .line 16
    .line 17
    invoke-virtual {v0, v1}, Lucg;->t(Ljava/lang/Object;)V

    .line 18
    .line 19
    .line 20
    sget-object v0, Lfzq;->c:Lomh;

    .line 21
    .line 22
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 23
    .line 24
    .line 25
    move-result-object v1

    .line 26
    check-cast v1, Ljava/lang/Boolean;

    .line 27
    .line 28
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 29
    .line 30
    .line 31
    move-result v1

    .line 32
    if-eqz v1, :cond_0

    .line 33
    .line 34
    invoke-virtual {p0}, Lfzq;->y()V

    .line 35
    .line 36
    .line 37
    goto :goto_0

    .line 38
    :cond_0
    iget-object v1, p0, Lfzq;->u:Lomf;

    .line 39
    .line 40
    if-nez v1, :cond_1

    .line 41
    .line 42
    new-instance v1, Lfhl;

    .line 43
    .line 44
    const/4 v2, 0x2

    .line 45
    invoke-direct {v1, p0, v2}, Lfhl;-><init>(Ljava/lang/Object;I)V

    .line 46
    .line 47
    .line 48
    iput-object v1, p0, Lfzq;->u:Lomf;

    .line 49
    .line 50
    invoke-interface {v0, v1}, Lomh;->i(Lomf;)V

    .line 51
    .line 52
    .line 53
    :cond_1
    :goto_0
    return-void
.end method

.method public final p()V
    .locals 4

    .line 1
    iget-object p0, p0, Lfzq;->g:Landroid/app/Application;

    .line 2
    .line 3
    new-instance v0, Landroid/app/NotificationChannel;

    .line 4
    .line 5
    const v1, 0x7f1410c8

    .line 6
    .line 7
    .line 8
    invoke-virtual {p0, v1}, Landroid/app/Application;->getString(I)Ljava/lang/String;

    .line 9
    .line 10
    .line 11
    move-result-object v1

    .line 12
    const v2, 0x7f1410c9

    .line 13
    .line 14
    .line 15
    invoke-virtual {p0, v2}, Landroid/app/Application;->getString(I)Ljava/lang/String;

    .line 16
    .line 17
    .line 18
    move-result-object v2

    .line 19
    const/4 v3, 0x2

    .line 20
    invoke-direct {v0, v1, v2, v3}, Landroid/app/NotificationChannel;-><init>(Ljava/lang/String;Ljava/lang/CharSequence;I)V

    .line 21
    .line 22
    .line 23
    const-string v1, "notification"

    .line 24
    .line 25
    invoke-virtual {p0, v1}, Landroid/app/Application;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    check-cast p0, Landroid/app/NotificationManager;

    .line 30
    .line 31
    if-eqz p0, :cond_0

    .line 32
    .line 33
    invoke-static {p0, v0}, Lck$$ExternalSyntheticApiModelOutline1;->m(Landroid/app/NotificationManager;Landroid/app/NotificationChannel;)V

    .line 34
    .line 35
    .line 36
    :cond_0
    return-void
.end method

.method public final q(Ljava/lang/String;)Lkso;
    .locals 0

    .line 1
    iget-object p0, p0, Lfzq;->f:Ljava/util/Map;

    .line 2
    .line 3
    monitor-enter p0

    .line 4
    :try_start_0
    invoke-interface {p0, p1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 5
    .line 6
    .line 7
    move-result-object p1

    .line 8
    check-cast p1, Lfzt;

    .line 9
    .line 10
    monitor-exit p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 11
    if-nez p1, :cond_0

    .line 12
    .line 13
    const/4 p0, 0x0

    .line 14
    goto :goto_0

    .line 15
    :cond_0
    iget-object p0, p1, Lfzt;->g:Lkso;

    .line 16
    .line 17
    :goto_0
    return-object p0

    .line 18
    :goto_1
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 19
    throw p1

    .line 20
    :catchall_0
    move-exception p1

    .line 21
    goto :goto_1
.end method

.method public final r(Ljava/util/List;Ljava/lang/String;ILuhx;Lfzt;)Lycb;
    .locals 8

    .line 1
    const-string v0, "themes"

    .line 2
    .line 3
    invoke-virtual {p0, v0}, Lfzq;->u(Ljava/lang/String;)Lycb;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    new-instance v1, Lfzp;

    .line 8
    .line 9
    move-object v2, p0

    .line 10
    move-object v7, p1

    .line 11
    move-object v4, p2

    .line 12
    move v6, p3

    .line 13
    move-object v5, p4

    .line 14
    move-object v3, p5

    .line 15
    invoke-direct/range {v1 .. v7}, Lfzp;-><init>(Lfzq;Lfzt;Ljava/lang/String;Luhx;ILjava/util/List;)V

    .line 16
    .line 17
    .line 18
    iget-object p0, v2, Lfzq;->i:Lyce;

    .line 19
    .line 20
    invoke-static {v0, v1, p0}, Lyab;->g(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    return-object p0
.end method

.method public final synthetic supportDumpOnWorkerThread()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final u(Ljava/lang/String;)Lycb;
    .locals 1

    .line 1
    new-instance v0, Lfzi;

    .line 2
    .line 3
    invoke-direct {v0, p0, p1}, Lfzi;-><init>(Lfzq;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    new-instance p1, Lycw;

    .line 7
    .line 8
    invoke-direct {p1, v0}, Lycw;-><init>(Lyag;)V

    .line 9
    .line 10
    .line 11
    iget-object p0, p0, Lfzq;->i:Lyce;

    .line 12
    .line 13
    invoke-interface {p0, p1}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 14
    .line 15
    .line 16
    return-object p1
.end method

.method public final x(Lycb;Ljava/lang/String;)V
    .locals 1

    .line 1
    new-instance v0, Lfzg;

    .line 2
    .line 3
    invoke-direct {v0, p0, p2, p2}, Lfzg;-><init>(Lfzq;Ljava/lang/String;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    new-instance p2, Lybp;

    .line 7
    .line 8
    invoke-direct {p2, p1, v0}, Lybp;-><init>(Lycb;Lybn;)V

    .line 9
    .line 10
    .line 11
    iget-object p0, p0, Lfzq;->i:Lyce;

    .line 12
    .line 13
    invoke-interface {p1, p2, p0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 14
    .line 15
    .line 16
    return-void
.end method

.method public final y()V
    .locals 8

    .line 1
    sget-object v0, Lujr;->a:Lujr;

    .line 2
    .line 3
    const-string v6, "emoji"

    .line 4
    .line 5
    const-string v7, "bundled_emoji"

    .line 6
    .line 7
    const-string v1, "scheduling"

    .line 8
    .line 9
    const-string v2, "gc"

    .line 10
    .line 11
    const-string v3, "manifests"

    .line 12
    .line 13
    const-string v4, "delight"

    .line 14
    .line 15
    const-string v5, "bundled_delight"

    .line 16
    .line 17
    filled-new-array/range {v1 .. v7}, [Ljava/lang/String;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    iget-object p0, p0, Lfzq;->g:Landroid/app/Application;

    .line 22
    .line 23
    invoke-virtual {v0, p0, v1}, Lujr;->d(Landroid/content/Context;[Ljava/lang/String;)V

    .line 24
    .line 25
    .line 26
    return-void
.end method
