.class public final Lcom/google/android/libraries/inputmethod/trainingcache/maintenance/maintainer/MaintenanceTaskWorker;
.super Lcom/google/android/libraries/inputmethod/work/ImeListenableWorker;
.source "PG"


# static fields
.field public static final d:Lxhg;

.field public static final e:[Ljava/lang/String;

.field public static final h:Lluk;


# instance fields
.field public final f:Lmph;

.field public final g:Ljava/util/function/Supplier;

.field public final i:Lylb;

.field private final j:Ljava/util/concurrent/Executor;

.field private k:Lycb;


# direct methods
.method static constructor <clinit>()V
    .locals 4

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/trainingcache/maintenance/maintainer/MaintenanceTaskWorker"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lcom/google/android/libraries/inputmethod/trainingcache/maintenance/maintainer/MaintenanceTaskWorker;->d:Lxhg;

    .line 8
    .line 9
    new-instance v0, Lcwf;

    .line 10
    .line 11
    sget-object v1, Ljava/util/concurrent/TimeUnit;->HOURS:Ljava/util/concurrent/TimeUnit;

    .line 12
    .line 13
    sget-object v2, Ljava/util/concurrent/TimeUnit;->HOURS:Ljava/util/concurrent/TimeUnit;

    .line 14
    .line 15
    const-class v3, Lcom/google/android/libraries/inputmethod/trainingcache/maintenance/maintainer/MaintenanceTaskWorker;

    .line 16
    .line 17
    invoke-direct {v0, v3, v1, v2}, Lcwf;-><init>(Ljava/lang/Class;Ljava/util/concurrent/TimeUnit;Ljava/util/concurrent/TimeUnit;)V

    .line 18
    .line 19
    .line 20
    const-string v1, "traning_cache_storage_maintenance_work"

    .line 21
    .line 22
    invoke-virtual {v0, v1}, Lcwk;->b(Ljava/lang/String;)V

    .line 23
    .line 24
    .line 25
    invoke-virtual {v0, v1}, Lcwk;->f(Ljava/lang/String;)V

    .line 26
    .line 27
    .line 28
    new-instance v1, Lcvh;

    .line 29
    .line 30
    invoke-direct {v1}, Lcvh;-><init>()V

    .line 31
    .line 32
    .line 33
    const/4 v2, 0x1

    .line 34
    iput-boolean v2, v1, Lcvh;->b:Z

    .line 35
    .line 36
    invoke-virtual {v1}, Lcvh;->a()Lcvj;

    .line 37
    .line 38
    .line 39
    move-result-object v1

    .line 40
    invoke-virtual {v0, v1}, Lcwk;->d(Lcvj;)V

    .line 41
    .line 42
    .line 43
    invoke-virtual {v0}, Lcwk;->g()Lluk;

    .line 44
    .line 45
    .line 46
    move-result-object v0

    .line 47
    sput-object v0, Lcom/google/android/libraries/inputmethod/trainingcache/maintenance/maintainer/MaintenanceTaskWorker;->h:Lluk;

    .line 48
    .line 49
    const-string v0, "trainingcachev2.db"

    .line 50
    .line 51
    const-string v1, "trainingcachev2.db-journal"

    .line 52
    .line 53
    filled-new-array {v0, v1}, [Ljava/lang/String;

    .line 54
    .line 55
    .line 56
    move-result-object v0

    .line 57
    sput-object v0, Lcom/google/android/libraries/inputmethod/trainingcache/maintenance/maintainer/MaintenanceTaskWorker;->e:[Ljava/lang/String;

    .line 58
    .line 59
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Landroidx/work/WorkerParameters;)V
    .locals 1

    .line 1
    const-string v0, "traning_cache_storage_maintenance_work"

    .line 2
    .line 3
    invoke-direct {p0, p1, p2, v0}, Lcom/google/android/libraries/inputmethod/work/ImeListenableWorker;-><init>(Landroid/content/Context;Landroidx/work/WorkerParameters;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    sget-object p2, Lnhz;->a:Lmph;

    .line 7
    .line 8
    iput-object p2, p0, Lcom/google/android/libraries/inputmethod/trainingcache/maintenance/maintainer/MaintenanceTaskWorker;->f:Lmph;

    .line 9
    .line 10
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 11
    .line 12
    .line 13
    move-result-object p2

    .line 14
    invoke-virtual {p2}, Lnqa;->c()Lycf;

    .line 15
    .line 16
    .line 17
    move-result-object p2

    .line 18
    iput-object p2, p0, Lcom/google/android/libraries/inputmethod/trainingcache/maintenance/maintainer/MaintenanceTaskWorker;->j:Ljava/util/concurrent/Executor;

    .line 19
    .line 20
    new-instance v0, Lylb;

    .line 21
    .line 22
    invoke-direct {v0, p1, p2}, Lylb;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 23
    .line 24
    .line 25
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/trainingcache/maintenance/maintainer/MaintenanceTaskWorker;->i:Lylb;

    .line 26
    .line 27
    new-instance p2, Lnsf;

    .line 28
    .line 29
    const/16 v0, 0x8

    .line 30
    .line 31
    invoke-direct {p2, p1, v0}, Lnsf;-><init>(Ljava/lang/Object;I)V

    .line 32
    .line 33
    .line 34
    iput-object p2, p0, Lcom/google/android/libraries/inputmethod/trainingcache/maintenance/maintainer/MaintenanceTaskWorker;->g:Ljava/util/function/Supplier;

    .line 35
    .line 36
    return-void
.end method

.method public static k(Landroid/content/Context;Lqhw;Ljava/util/concurrent/Executor;)Lycb;
    .locals 6

    .line 1
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {v0}, Lj$/time/Instant;->toEpochMilli()J

    .line 6
    .line 7
    .line 8
    move-result-wide v3

    .line 9
    new-instance v0, Lsbh;

    .line 10
    .line 11
    const/4 v1, 0x0

    .line 12
    invoke-direct {v0, p0, v1}, Lsbh;-><init>(Ljava/lang/Object;I)V

    .line 13
    .line 14
    .line 15
    invoke-static {v0, p2}, Lxku;->al(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)Lycb;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    new-instance v1, Lryy;

    .line 20
    .line 21
    const/4 v2, 0x5

    .line 22
    invoke-direct {v1, v2}, Lryy;-><init>(I)V

    .line 23
    .line 24
    .line 25
    invoke-static {v0, v1, p2}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 26
    .line 27
    .line 28
    invoke-static {p0}, Lscp;->b(Landroid/content/Context;)Lscp;

    .line 29
    .line 30
    .line 31
    move-result-object v0

    .line 32
    invoke-virtual {v0}, Lscp;->d()Lycb;

    .line 33
    .line 34
    .line 35
    move-result-object v0

    .line 36
    new-instance v1, Lrzm;

    .line 37
    .line 38
    const/16 v2, 0xa

    .line 39
    .line 40
    invoke-direct {v1, v2}, Lrzm;-><init>(I)V

    .line 41
    .line 42
    .line 43
    invoke-static {v0, v1, p2}, Lyab;->f(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 44
    .line 45
    .line 46
    move-result-object p2

    .line 47
    new-instance v0, Lsbi;

    .line 48
    .line 49
    const/4 v5, 0x0

    .line 50
    move-object v1, p0

    .line 51
    move-object v2, p1

    .line 52
    invoke-direct/range {v0 .. v5}, Lsbi;-><init>(Ljava/lang/Object;Ljava/lang/Object;JI)V

    .line 53
    .line 54
    .line 55
    sget-object p0, Lyav;->a:Lyav;

    .line 56
    .line 57
    invoke-static {p2, v0, p0}, Lyab;->f(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 58
    .line 59
    .line 60
    move-result-object p0

    .line 61
    return-object p0
.end method


# virtual methods
.method public final c()Lycb;
    .locals 8

    .line 1
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {v0}, Lj$/time/Instant;->toEpochMilli()J

    .line 6
    .line 7
    .line 8
    move-result-wide v3

    .line 9
    invoke-static {}, Lskh;->a()Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-eqz v0, :cond_1

    .line 14
    .line 15
    iget-object v0, p0, Lcvx;->a:Landroid/content/Context;

    .line 16
    .line 17
    invoke-static {}, Lqht;->b()Lqhw;

    .line 18
    .line 19
    .line 20
    move-result-object v2

    .line 21
    invoke-static {v0}, Lrye;->f(Landroid/content/Context;)Lrxv;

    .line 22
    .line 23
    .line 24
    move-result-object v1

    .line 25
    invoke-interface {v1}, Lrxv;->c()Z

    .line 26
    .line 27
    .line 28
    move-result v1

    .line 29
    if-eqz v1, :cond_0

    .line 30
    .line 31
    sget-object p0, Lsbl;->q:Lsbl;

    .line 32
    .line 33
    const/4 v0, 0x1

    .line 34
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 35
    .line 36
    .line 37
    move-result-object v1

    .line 38
    new-array v0, v0, [Ljava/lang/Object;

    .line 39
    .line 40
    const/4 v3, 0x0

    .line 41
    aput-object v1, v0, v3

    .line 42
    .line 43
    invoke-interface {v2, p0, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 44
    .line 45
    .line 46
    new-instance p0, Lcvv;

    .line 47
    .line 48
    invoke-direct {p0}, Lcvv;-><init>()V

    .line 49
    .line 50
    .line 51
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 52
    .line 53
    .line 54
    move-result-object p0

    .line 55
    goto :goto_0

    .line 56
    :cond_0
    iget-object v6, p0, Lcom/google/android/libraries/inputmethod/trainingcache/maintenance/maintainer/MaintenanceTaskWorker;->j:Ljava/util/concurrent/Executor;

    .line 57
    .line 58
    invoke-static {v0, v2, v6}, Lcom/google/android/libraries/inputmethod/trainingcache/maintenance/maintainer/MaintenanceTaskWorker;->k(Landroid/content/Context;Lqhw;Ljava/util/concurrent/Executor;)Lycb;

    .line 59
    .line 60
    .line 61
    move-result-object v0

    .line 62
    invoke-static {v0}, Lybv;->v(Lycb;)Lybv;

    .line 63
    .line 64
    .line 65
    move-result-object v0

    .line 66
    new-instance v1, Llbd;

    .line 67
    .line 68
    const/16 v5, 0xa

    .line 69
    .line 70
    invoke-direct {v1, p0, v2, v5}, Llbd;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 71
    .line 72
    .line 73
    invoke-virtual {v0, v1, v6}, Lybv;->x(Lyah;Ljava/util/concurrent/Executor;)Lybv;

    .line 74
    .line 75
    .line 76
    move-result-object v7

    .line 77
    new-instance v0, Lsbi;

    .line 78
    .line 79
    const/4 v5, 0x2

    .line 80
    move-object v1, p0

    .line 81
    invoke-direct/range {v0 .. v5}, Lsbi;-><init>(Lcom/google/android/libraries/inputmethod/trainingcache/maintenance/maintainer/MaintenanceTaskWorker;Lqhw;JI)V

    .line 82
    .line 83
    .line 84
    invoke-virtual {v7, v0, v6}, Lybv;->w(Lwqz;Ljava/util/concurrent/Executor;)Lybv;

    .line 85
    .line 86
    .line 87
    move-result-object p0

    .line 88
    iput-object p0, v1, Lcom/google/android/libraries/inputmethod/trainingcache/maintenance/maintainer/MaintenanceTaskWorker;->k:Lycb;

    .line 89
    .line 90
    goto :goto_0

    .line 91
    :cond_1
    new-instance p0, Lcvv;

    .line 92
    .line 93
    invoke-direct {p0}, Lcvv;-><init>()V

    .line 94
    .line 95
    .line 96
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 97
    .line 98
    .line 99
    move-result-object p0

    .line 100
    :goto_0
    return-object p0
.end method

.method public final d()V
    .locals 1

    .line 1
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/trainingcache/maintenance/maintainer/MaintenanceTaskWorker;->k:Lycb;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-interface {v0}, Lycb;->isDone()Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-nez v0, :cond_0

    .line 10
    .line 11
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/trainingcache/maintenance/maintainer/MaintenanceTaskWorker;->k:Lycb;

    .line 12
    .line 13
    const/4 v0, 0x0

    .line 14
    invoke-interface {p0, v0}, Lycb;->cancel(Z)Z

    .line 15
    .line 16
    .line 17
    :cond_0
    return-void
.end method
