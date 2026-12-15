.class public final Leqb;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/os/IBinder$DeathRecipient;
.implements Lepa;


# static fields
.field public static final a:Ljava/lang/String; = "eqb"

.field public static final b:Landroid/content/ComponentName;

.field public static final c:Landroid/content/ComponentName;


# instance fields
.field public final d:Lyce;

.field public final e:Landroid/content/Context;

.field public final f:Ljava/util/concurrent/Executor;

.field public final g:Z

.field public final h:Z

.field public final i:Lwsp;

.field public final j:Lfhf;

.field private final k:J

.field private final l:Ljava/util/concurrent/ScheduledExecutorService;

.field private final m:Landroid/os/UserManager;

.field private final n:Ljava/lang/Object;

.field private o:Lepy;

.field private p:Ljava/util/concurrent/ScheduledFuture;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    new-instance v0, Landroid/content/ComponentName;

    .line 2
    .line 3
    const-string v1, "com.google.android.aicore"

    .line 4
    .line 5
    const-string v2, "com.google.android.apps.aicore.service.multiuser.AiCoreMultiUserService"

    .line 6
    .line 7
    invoke-direct {v0, v1, v2}, Landroid/content/ComponentName;-><init>(Ljava/lang/String;Ljava/lang/String;)V

    .line 8
    .line 9
    .line 10
    sput-object v0, Leqb;->b:Landroid/content/ComponentName;

    .line 11
    .line 12
    new-instance v1, Landroid/content/ComponentName;

    .line 13
    .line 14
    invoke-virtual {v0}, Landroid/content/ComponentName;->getPackageName()Ljava/lang/String;

    .line 15
    .line 16
    .line 17
    move-result-object v0

    .line 18
    const-string v2, "com.google.android.apps.aicore.service.AiCoreService"

    .line 19
    .line 20
    invoke-direct {v1, v0, v2}, Landroid/content/ComponentName;-><init>(Ljava/lang/String;Ljava/lang/String;)V

    .line 21
    .line 22
    .line 23
    sput-object v1, Leqb;->c:Landroid/content/ComponentName;

    .line 24
    .line 25
    return-void
.end method

.method public constructor <init>(Lepf;)V
    .locals 4

    .line 1
    new-instance v0, Lfhf;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    new-instance v1, Ljava/lang/Object;

    .line 10
    .line 11
    invoke-direct {v1}, Ljava/lang/Object;-><init>()V

    .line 12
    .line 13
    .line 14
    iput-object v1, p0, Leqb;->n:Ljava/lang/Object;

    .line 15
    .line 16
    iget-object v1, p1, Lepf;->a:Landroid/content/Context;

    .line 17
    .line 18
    iput-object v1, p0, Leqb;->e:Landroid/content/Context;

    .line 19
    .line 20
    iget-object v2, p1, Lepf;->b:Ljava/util/concurrent/ExecutorService;

    .line 21
    .line 22
    invoke-static {v2}, Lxku;->Z(Ljava/util/concurrent/ExecutorService;)Lyce;

    .line 23
    .line 24
    .line 25
    move-result-object v2

    .line 26
    iput-object v2, p0, Leqb;->d:Lyce;

    .line 27
    .line 28
    iget-object v2, p1, Lepf;->c:Ljava/util/concurrent/Executor;

    .line 29
    .line 30
    iput-object v2, p0, Leqb;->f:Ljava/util/concurrent/Executor;

    .line 31
    .line 32
    iget-boolean v2, p1, Lepf;->d:Z

    .line 33
    .line 34
    iput-boolean v2, p0, Leqb;->g:Z

    .line 35
    .line 36
    iget-object v2, p1, Lepf;->e:Lj$/time/Duration;

    .line 37
    .line 38
    invoke-virtual {v2}, Lj$/time/Duration;->toMillis()J

    .line 39
    .line 40
    .line 41
    move-result-wide v2

    .line 42
    iput-wide v2, p0, Leqb;->k:J

    .line 43
    .line 44
    iget-object v2, p1, Lepf;->f:Ljava/util/concurrent/ScheduledExecutorService;

    .line 45
    .line 46
    iput-object v2, p0, Leqb;->l:Ljava/util/concurrent/ScheduledExecutorService;

    .line 47
    .line 48
    const-string v2, "user"

    .line 49
    .line 50
    invoke-virtual {v1, v2}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    .line 51
    .line 52
    .line 53
    move-result-object v1

    .line 54
    check-cast v1, Landroid/os/UserManager;

    .line 55
    .line 56
    iput-object v1, p0, Leqb;->m:Landroid/os/UserManager;

    .line 57
    .line 58
    iget-object p1, p1, Lepf;->g:Lj$/util/Optional;

    .line 59
    .line 60
    sget-object v1, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 61
    .line 62
    invoke-virtual {p1, v1}, Lj$/util/Optional;->orElse(Ljava/lang/Object;)Ljava/lang/Object;

    .line 63
    .line 64
    .line 65
    move-result-object p1

    .line 66
    check-cast p1, Ljava/lang/Boolean;

    .line 67
    .line 68
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 69
    .line 70
    .line 71
    move-result p1

    .line 72
    iput-boolean p1, p0, Leqb;->h:Z

    .line 73
    .line 74
    sget-object p1, Lwpq;->a:Lwsp;

    .line 75
    .line 76
    iput-object p1, p0, Leqb;->i:Lwsp;

    .line 77
    .line 78
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 79
    .line 80
    .line 81
    move-result-object p1

    .line 82
    check-cast p1, Lfhf;

    .line 83
    .line 84
    iput-object p1, p0, Leqb;->j:Lfhf;

    .line 85
    .line 86
    return-void
.end method

.method private final k()V
    .locals 6

    .line 1
    iget-wide v0, p0, Leqb;->k:J

    .line 2
    .line 3
    const-wide/16 v2, 0x0

    .line 4
    .line 5
    cmp-long v2, v0, v2

    .line 6
    .line 7
    if-lez v2, :cond_1

    .line 8
    .line 9
    iget-object v2, p0, Leqb;->n:Ljava/lang/Object;

    .line 10
    .line 11
    monitor-enter v2

    .line 12
    :try_start_0
    iget-object v3, p0, Leqb;->p:Ljava/util/concurrent/ScheduledFuture;

    .line 13
    .line 14
    if-eqz v3, :cond_0

    .line 15
    .line 16
    const/4 v4, 0x0

    .line 17
    invoke-interface {v3, v4}, Ljava/util/concurrent/ScheduledFuture;->cancel(Z)Z

    .line 18
    .line 19
    .line 20
    :cond_0
    iget-object v3, p0, Leqb;->l:Ljava/util/concurrent/ScheduledExecutorService;

    .line 21
    .line 22
    new-instance v4, Ldsw;

    .line 23
    .line 24
    const/4 v5, 0x5

    .line 25
    invoke-direct {v4, p0, v5}, Ldsw;-><init>(Ljava/lang/Object;I)V

    .line 26
    .line 27
    .line 28
    sget-object v5, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 29
    .line 30
    invoke-interface {v3, v4, v0, v1, v5}, Ljava/util/concurrent/ScheduledExecutorService;->schedule(Ljava/lang/Runnable;JLjava/util/concurrent/TimeUnit;)Ljava/util/concurrent/ScheduledFuture;

    .line 31
    .line 32
    .line 33
    move-result-object v0

    .line 34
    iput-object v0, p0, Leqb;->p:Ljava/util/concurrent/ScheduledFuture;

    .line 35
    .line 36
    monitor-exit v2

    .line 37
    :cond_1
    return-void

    .line 38
    :goto_0
    monitor-exit v2
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 39
    throw p0

    .line 40
    :catchall_0
    move-exception p0

    .line 41
    goto :goto_0
.end method

.method private final l(IILeqa;Ljava/lang/String;)Lycb;
    .locals 8

    .line 1
    invoke-virtual {p0}, Leqb;->h()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    new-instance v6, Leqd;

    .line 6
    .line 7
    new-instance v1, Leso;

    .line 8
    .line 9
    iget-object v2, p0, Leqb;->i:Lwsp;

    .line 10
    .line 11
    invoke-direct {v1, v2}, Leso;-><init>(Lwsp;)V

    .line 12
    .line 13
    .line 14
    invoke-direct {v6, v1, v0}, Leqd;-><init>(Leso;Z)V

    .line 15
    .line 16
    .line 17
    invoke-direct {p0}, Leqb;->k()V

    .line 18
    .line 19
    .line 20
    invoke-virtual {p0}, Leqb;->d()Lycb;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    invoke-static {v0}, Lybv;->v(Lycb;)Lybv;

    .line 25
    .line 26
    .line 27
    move-result-object v0

    .line 28
    new-instance v1, Lfch;

    .line 29
    .line 30
    const/4 v2, 0x1

    .line 31
    invoke-direct {v1, v2}, Lfch;-><init>(I)V

    .line 32
    .line 33
    .line 34
    sget-object v2, Lyav;->a:Lyav;

    .line 35
    .line 36
    invoke-virtual {v0, v1, v2}, Lybv;->w(Lwqz;Ljava/util/concurrent/Executor;)Lybv;

    .line 37
    .line 38
    .line 39
    move-result-object v0

    .line 40
    new-instance v1, Lepv;

    .line 41
    .line 42
    move-object v2, p0

    .line 43
    move v4, p1

    .line 44
    move v5, p2

    .line 45
    move-object v3, p3

    .line 46
    move-object v7, p4

    .line 47
    invoke-direct/range {v1 .. v7}, Lepv;-><init>(Leqb;Leqa;IILeqd;Ljava/lang/String;)V

    .line 48
    .line 49
    .line 50
    iget-object p0, v2, Leqb;->d:Lyce;

    .line 51
    .line 52
    invoke-static {v0, v1, p0}, Lyab;->g(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 53
    .line 54
    .line 55
    move-result-object p0

    .line 56
    return-object p0
.end method


# virtual methods
.method public final a(I)Lycb;
    .locals 3

    .line 1
    new-instance v0, Lept;

    .line 2
    .line 3
    invoke-direct {v0, p1}, Lept;-><init>(I)V

    .line 4
    .line 5
    .line 6
    const-string v1, "AiCore service failed to get feature."

    .line 7
    .line 8
    const/4 v2, 0x4

    .line 9
    invoke-direct {p0, v2, p1, v0, v1}, Leqb;->l(IILeqa;Ljava/lang/String;)Lycb;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    return-object p0
.end method

.method public final b(II)Lycb;
    .locals 2

    .line 1
    new-instance v0, Lepu;

    .line 2
    .line 3
    invoke-direct {v0, p1, p2}, Lepu;-><init>(II)V

    .line 4
    .line 5
    .line 6
    const-string p2, "AiCore service failed to get feature."

    .line 7
    .line 8
    const/4 v1, 0x4

    .line 9
    invoke-direct {p0, v1, p1, v0, p2}, Leqb;->l(IILeqa;Ljava/lang/String;)Lycb;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    return-object p0
.end method

.method public final binderDied()V
    .locals 0

    .line 24
    return-void
.end method

.method public final binderDied(Landroid/os/IBinder;)V
    .locals 2

    .line 1
    sget-object v0, Leqb;->a:Ljava/lang/String;

    .line 2
    .line 3
    invoke-static {p1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    invoke-static {p1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 8
    .line 9
    .line 10
    move-result-object p1

    .line 11
    const-string v1, "Binder died for component: "

    .line 12
    .line 13
    invoke-virtual {v1, p1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 14
    .line 15
    .line 16
    move-result-object p1

    .line 17
    invoke-static {v0, p1}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 18
    .line 19
    .line 20
    invoke-virtual {p0}, Leqb;->f()V

    .line 21
    .line 22
    .line 23
    return-void
.end method

.method public final c(Lepi;)Lycb;
    .locals 3

    .line 1
    new-instance v0, Lepw;

    .line 2
    .line 3
    invoke-direct {v0, p1}, Lepw;-><init>(Lepi;)V

    .line 4
    .line 5
    .line 6
    const-string v1, "AiCore service failed to get feature status for "

    .line 7
    .line 8
    iget-object v2, p1, Lepi;->a:Ljava/lang/String;

    .line 9
    .line 10
    invoke-virtual {v1, v2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 11
    .line 12
    .line 13
    move-result-object v1

    .line 14
    const/4 v2, 0x6

    .line 15
    iget p1, p1, Lepi;->c:I

    .line 16
    .line 17
    invoke-direct {p0, v2, p1, v0, v1}, Leqb;->l(IILeqa;Ljava/lang/String;)Lycb;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    return-object p0
.end method

.method public final close()V
    .locals 0

    .line 1
    invoke-virtual {p0}, Leqb;->f()V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public final d()Lycb;
    .locals 6

    .line 1
    iget-object v0, p0, Leqb;->m:Landroid/os/UserManager;

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    invoke-static {v0}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/os/UserManager;)Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-eqz v0, :cond_1

    .line 10
    .line 11
    iget-object v1, p0, Leqb;->n:Ljava/lang/Object;

    .line 12
    .line 13
    monitor-enter v1

    .line 14
    :try_start_0
    invoke-direct {p0}, Leqb;->k()V

    .line 15
    .line 16
    .line 17
    iget-object v0, p0, Leqb;->o:Lepy;

    .line 18
    .line 19
    if-eqz v0, :cond_0

    .line 20
    .line 21
    monitor-exit v1

    .line 22
    goto :goto_0

    .line 23
    :cond_0
    new-instance v0, Lepz;

    .line 24
    .line 25
    invoke-direct {v0, p0}, Lepz;-><init>(Leqb;)V

    .line 26
    .line 27
    .line 28
    iput-object v0, p0, Leqb;->o:Lepy;

    .line 29
    .line 30
    invoke-virtual {v0}, Lepy;->b()V

    .line 31
    .line 32
    .line 33
    monitor-exit v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 34
    :goto_0
    invoke-virtual {v0}, Lepy;->a()Lycb;

    .line 35
    .line 36
    .line 37
    move-result-object p0

    .line 38
    goto :goto_2

    .line 39
    :goto_1
    :try_start_1
    monitor-exit v1
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 40
    throw p0

    .line 41
    :catchall_0
    move-exception v0

    .line 42
    move-object p0, v0

    .line 43
    goto :goto_1

    .line 44
    :cond_1
    new-instance v0, Lepg;

    .line 45
    .line 46
    const-string v3, "User is not unlocked."

    .line 47
    .line 48
    const/4 v4, 0x0

    .line 49
    const/4 v5, 0x0

    .line 50
    const/4 v1, 0x4

    .line 51
    const/16 v2, 0x259

    .line 52
    .line 53
    invoke-direct/range {v0 .. v5}, Lepg;-><init>(IILjava/lang/String;Ljava/lang/Throwable;Lenu;)V

    .line 54
    .line 55
    .line 56
    invoke-static {v0}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 57
    .line 58
    .line 59
    move-result-object p0

    .line 60
    :goto_2
    return-object p0
.end method

.method public final e(Lepi;Lepj;)Lycb;
    .locals 7

    .line 1
    invoke-static {p0}, Leqd;->a(Lepa;)Leqd;

    .line 2
    .line 3
    .line 4
    move-result-object v4

    .line 5
    invoke-virtual {p0}, Leqb;->d()Lycb;

    .line 6
    .line 7
    .line 8
    move-result-object v6

    .line 9
    new-instance v0, Lgaa;

    .line 10
    .line 11
    const/4 v5, 0x1

    .line 12
    move-object v1, p0

    .line 13
    move-object v2, p1

    .line 14
    move-object v3, p2

    .line 15
    invoke-direct/range {v0 .. v5}, Lgaa;-><init>(Leqb;Lepi;Lepj;Leqd;I)V

    .line 16
    .line 17
    .line 18
    iget-object p0, v1, Leqb;->d:Lyce;

    .line 19
    .line 20
    invoke-static {v6, v0, p0}, Lyab;->g(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    return-object p0
.end method

.method public final f()V
    .locals 4

    .line 1
    iget-object v0, p0, Leqb;->n:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iget-object v1, p0, Leqb;->o:Lepy;

    .line 5
    .line 6
    const/4 v2, 0x0

    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    invoke-virtual {v1}, Lepy;->e()V

    .line 10
    .line 11
    .line 12
    iput-object v2, p0, Leqb;->o:Lepy;

    .line 13
    .line 14
    :cond_0
    iget-object v1, p0, Leqb;->p:Ljava/util/concurrent/ScheduledFuture;

    .line 15
    .line 16
    if-eqz v1, :cond_1

    .line 17
    .line 18
    const/4 v3, 0x0

    .line 19
    invoke-interface {v1, v3}, Ljava/util/concurrent/ScheduledFuture;->cancel(Z)Z

    .line 20
    .line 21
    .line 22
    iput-object v2, p0, Leqb;->p:Ljava/util/concurrent/ScheduledFuture;

    .line 23
    .line 24
    :cond_1
    monitor-exit v0

    .line 25
    return-void

    .line 26
    :goto_0
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 27
    throw p0

    .line 28
    :catchall_0
    move-exception p0

    .line 29
    goto :goto_0
.end method

.method public final g(Leoz;)V
    .locals 4

    .line 1
    iget-wide v0, p0, Leqb;->k:J

    .line 2
    .line 3
    const-wide/16 v2, 0x0

    .line 4
    .line 5
    cmp-long v0, v0, v2

    .line 6
    .line 7
    if-lez v0, :cond_1

    .line 8
    .line 9
    iget-object v0, p0, Leqb;->n:Ljava/lang/Object;

    .line 10
    .line 11
    monitor-enter v0

    .line 12
    :try_start_0
    iget-object v1, p0, Leqb;->o:Lepy;

    .line 13
    .line 14
    if-eqz v1, :cond_0

    .line 15
    .line 16
    iget-object p1, p1, Leoz;->b:Lefl;

    .line 17
    .line 18
    iget-object v1, p1, Lefl;->c:Ljava/lang/Object;

    .line 19
    .line 20
    monitor-enter v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 21
    :try_start_1
    iget-boolean p1, p1, Lefl;->a:Z

    .line 22
    .line 23
    monitor-exit v1
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 24
    if-nez p1, :cond_0

    .line 25
    .line 26
    :try_start_2
    invoke-direct {p0}, Leqb;->k()V

    .line 27
    .line 28
    .line 29
    monitor-exit v0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 30
    goto :goto_1

    .line 31
    :goto_0
    :try_start_3
    monitor-exit v1
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 32
    :try_start_4
    throw p0

    .line 33
    :catchall_0
    move-exception p0

    .line 34
    goto :goto_0

    .line 35
    :cond_0
    monitor-exit v0

    .line 36
    :cond_1
    :goto_1
    return-void

    .line 37
    :goto_2
    monitor-exit v0
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 38
    throw p0

    .line 39
    :catchall_1
    move-exception p0

    .line 40
    goto :goto_2
.end method

.method public final h()Z
    .locals 2

    .line 1
    iget-object v0, p0, Leqb;->n:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iget-object p0, p0, Leqb;->o:Lepy;

    .line 5
    .line 6
    const/4 v1, 0x0

    .line 7
    if-eqz p0, :cond_0

    .line 8
    .line 9
    invoke-virtual {p0}, Lepy;->a()Lycb;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    invoke-interface {p0}, Lycb;->isDone()Z

    .line 14
    .line 15
    .line 16
    move-result p0

    .line 17
    if-eqz p0, :cond_0

    .line 18
    .line 19
    const/4 v1, 0x1

    .line 20
    :cond_0
    monitor-exit v0

    .line 21
    return v1

    .line 22
    :goto_0
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 23
    throw p0

    .line 24
    :catchall_0
    move-exception p0

    .line 25
    goto :goto_0
.end method

.method public final i()Z
    .locals 0

    .line 1
    iget-object p0, p0, Leqb;->m:Landroid/os/UserManager;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Landroid/os/UserManager;->isSystemUser()Z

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

.method public final j(IILeqd;II)V
    .locals 0

    .line 1
    iget-object p0, p0, Leqb;->i:Lwsp;

    .line 2
    .line 3
    invoke-static/range {p0 .. p5}, Lfhf;->p(Lwsp;IILeqd;II)V

    .line 4
    .line 5
    .line 6
    return-void
.end method
