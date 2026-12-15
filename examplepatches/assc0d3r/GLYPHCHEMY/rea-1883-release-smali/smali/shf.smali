.class public final Lshf;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/AutoCloseable;


# static fields
.field public static final a:Lxhg;

.field public static final b:Lj$/time/Duration;

.field public static final c:Lxaf;

.field public static final d:Ljava/util/Comparator;

.field public static final e:Ljava/util/Comparator;

.field static final f:Lomh;

.field static final g:Lomh;

.field static final h:Lomh;

.field static final i:Lomh;

.field public static final j:Z

.field private static final q:Lj$/time/Duration;

.field private static final r:Lj$/time/Duration;

.field private static final s:Lj$/time/Duration;

.field private static final t:Ljava/lang/Object;

.field private static final y:Lxyt;


# instance fields
.field public final k:Lyce;

.field public final l:Lj$/time/Duration;

.field public final m:Lj$/time/Duration;

.field public final n:Ljava/util/concurrent/atomic/AtomicBoolean;

.field public final o:Lshe;

.field public final p:Lacjv;

.field private final u:Lj$/time/Duration;

.field private final v:Ljava/lang/Object;

.field private w:Lj$/time/Duration;

.field private x:Z


# direct methods
.method static constructor <clinit>()V
    .locals 4

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/userfeaturecache/DeviceContextMuseStatsUpdater"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lshf;->a:Lxhg;

    .line 8
    .line 9
    const-wide/16 v0, 0x1

    .line 10
    .line 11
    invoke-static {v0, v1}, Lj$/time/Duration;->ofHours(J)Lj$/time/Duration;

    .line 12
    .line 13
    .line 14
    move-result-object v2

    .line 15
    sput-object v2, Lshf;->q:Lj$/time/Duration;

    .line 16
    .line 17
    invoke-static {v0, v1}, Lj$/time/Duration;->ofSeconds(J)Lj$/time/Duration;

    .line 18
    .line 19
    .line 20
    move-result-object v2

    .line 21
    sput-object v2, Lshf;->r:Lj$/time/Duration;

    .line 22
    .line 23
    const-wide/16 v2, 0xa

    .line 24
    .line 25
    invoke-static {v2, v3}, Lj$/time/Duration;->ofSeconds(J)Lj$/time/Duration;

    .line 26
    .line 27
    .line 28
    move-result-object v2

    .line 29
    sput-object v2, Lshf;->s:Lj$/time/Duration;

    .line 30
    .line 31
    invoke-static {v0, v1}, Lj$/time/Duration;->ofMinutes(J)Lj$/time/Duration;

    .line 32
    .line 33
    .line 34
    move-result-object v0

    .line 35
    sput-object v0, Lshf;->b:Lj$/time/Duration;

    .line 36
    .line 37
    new-instance v0, Lxev;

    .line 38
    .line 39
    const-string v1, "UNKNOWN"

    .line 40
    .line 41
    invoke-direct {v0, v1}, Lxev;-><init>(Ljava/lang/Object;)V

    .line 42
    .line 43
    .line 44
    sput-object v0, Lshf;->c:Lxaf;

    .line 45
    .line 46
    new-instance v0, Lshb;

    .line 47
    .line 48
    const/4 v1, 0x0

    .line 49
    invoke-direct {v0, v1}, Lshb;-><init>(I)V

    .line 50
    .line 51
    .line 52
    invoke-static {v0}, Lj$/util/Comparator$-CC;->comparingLong(Ljava/util/function/ToLongFunction;)Ljava/util/Comparator;

    .line 53
    .line 54
    .line 55
    move-result-object v0

    .line 56
    new-instance v2, Lshb;

    .line 57
    .line 58
    const/4 v3, 0x2

    .line 59
    invoke-direct {v2, v3}, Lshb;-><init>(I)V

    .line 60
    .line 61
    .line 62
    invoke-static {v0, v2}, Lj$/util/Comparator$-EL;->thenComparingLong(Ljava/util/Comparator;Ljava/util/function/ToLongFunction;)Ljava/util/Comparator;

    .line 63
    .line 64
    .line 65
    move-result-object v0

    .line 66
    invoke-static {v0}, Lj$/util/Comparator$-EL;->reversed(Ljava/util/Comparator;)Ljava/util/Comparator;

    .line 67
    .line 68
    .line 69
    move-result-object v0

    .line 70
    sput-object v0, Lshf;->d:Ljava/util/Comparator;

    .line 71
    .line 72
    new-instance v0, Lshb;

    .line 73
    .line 74
    invoke-direct {v0, v3}, Lshb;-><init>(I)V

    .line 75
    .line 76
    .line 77
    invoke-static {v0}, Lj$/util/Comparator$-CC;->comparingLong(Ljava/util/function/ToLongFunction;)Ljava/util/Comparator;

    .line 78
    .line 79
    .line 80
    move-result-object v0

    .line 81
    new-instance v2, Lshb;

    .line 82
    .line 83
    invoke-direct {v2, v1}, Lshb;-><init>(I)V

    .line 84
    .line 85
    .line 86
    invoke-static {v0, v2}, Lj$/util/Comparator$-EL;->thenComparingLong(Ljava/util/Comparator;Ljava/util/function/ToLongFunction;)Ljava/util/Comparator;

    .line 87
    .line 88
    .line 89
    move-result-object v0

    .line 90
    invoke-static {v0}, Lj$/util/Comparator$-EL;->reversed(Ljava/util/Comparator;)Ljava/util/Comparator;

    .line 91
    .line 92
    .line 93
    move-result-object v0

    .line 94
    sput-object v0, Lshf;->e:Ljava/util/Comparator;

    .line 95
    .line 96
    const-string v0, "enable_dcontext_biasing"

    .line 97
    .line 98
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 99
    .line 100
    .line 101
    move-result-object v0

    .line 102
    sput-object v0, Lshf;->f:Lomh;

    .line 103
    .line 104
    const-string v0, "enable_dcontext_suggestion_bar"

    .line 105
    .line 106
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 107
    .line 108
    .line 109
    move-result-object v0

    .line 110
    sput-object v0, Lshf;->g:Lomh;

    .line 111
    .line 112
    const-string v0, "dcontext_min_occurrence_count"

    .line 113
    .line 114
    const-wide/16 v2, 0x3

    .line 115
    .line 116
    invoke-static {v0, v2, v3}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 117
    .line 118
    .line 119
    move-result-object v0

    .line 120
    sput-object v0, Lshf;->h:Lomh;

    .line 121
    .line 122
    const-string v0, "dcontext_require_first_party_signature"

    .line 123
    .line 124
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 125
    .line 126
    .line 127
    move-result-object v0

    .line 128
    sput-object v0, Lshf;->i:Lomh;

    .line 129
    .line 130
    const/4 v0, 0x1

    .line 131
    sput-boolean v0, Lshf;->j:Z

    .line 132
    .line 133
    new-instance v0, Ljava/lang/Object;

    .line 134
    .line 135
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 136
    .line 137
    .line 138
    sput-object v0, Lshf;->t:Ljava/lang/Object;

    .line 139
    .line 140
    new-instance v0, Lxyt;

    .line 141
    .line 142
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 143
    .line 144
    .line 145
    sput-object v0, Lshf;->y:Lxyt;

    .line 146
    .line 147
    return-void
.end method

.method public constructor <init>(Lshe;Lacjv;Lyce;Lj$/time/Duration;Lj$/time/Duration;Lj$/time/Duration;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 5
    .line 6
    const/4 v1, 0x0

    .line 7
    invoke-direct {v0, v1}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>(Z)V

    .line 8
    .line 9
    .line 10
    iput-object v0, p0, Lshf;->n:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 11
    .line 12
    new-instance v0, Ljava/lang/Object;

    .line 13
    .line 14
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 15
    .line 16
    .line 17
    iput-object v0, p0, Lshf;->v:Ljava/lang/Object;

    .line 18
    .line 19
    iput-object p1, p0, Lshf;->o:Lshe;

    .line 20
    .line 21
    iput-object p2, p0, Lshf;->p:Lacjv;

    .line 22
    .line 23
    iput-object p3, p0, Lshf;->k:Lyce;

    .line 24
    .line 25
    iput-object p4, p0, Lshf;->l:Lj$/time/Duration;

    .line 26
    .line 27
    iput-object p5, p0, Lshf;->m:Lj$/time/Duration;

    .line 28
    .line 29
    iput-object p6, p0, Lshf;->u:Lj$/time/Duration;

    .line 30
    .line 31
    return-void
.end method

.method public static a(Landroid/content/Context;)Lshf;
    .locals 9

    .line 1
    sget-object v1, Lshf;->t:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v1

    .line 4
    :try_start_0
    sget-object v0, Lshf;->y:Lxyt;

    .line 5
    .line 6
    iget-object v2, v0, Lxyt;->a:Ljava/lang/Object;

    .line 7
    .line 8
    if-eqz v2, :cond_0

    .line 9
    .line 10
    monitor-exit v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 11
    check-cast v2, Lshf;

    .line 12
    .line 13
    goto :goto_0

    .line 14
    :cond_0
    :try_start_1
    invoke-virtual {p0}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 15
    .line 16
    .line 17
    move-result-object v2

    .line 18
    if-eqz v2, :cond_1

    .line 19
    .line 20
    move-object p0, v2

    .line 21
    :cond_1
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 22
    .line 23
    .line 24
    move-result-object v2

    .line 25
    iget-object v5, v2, Lnqa;->c:Lycf;

    .line 26
    .line 27
    new-instance v2, Lshf;

    .line 28
    .line 29
    new-instance v3, Lshe;

    .line 30
    .line 31
    invoke-direct {v3, p0, v5}, Lshe;-><init>(Landroid/content/Context;Lycf;)V

    .line 32
    .line 33
    .line 34
    new-instance v4, Lacjv;

    .line 35
    .line 36
    invoke-direct {v4, p0}, Lacjv;-><init>(Ljava/lang/Object;)V

    .line 37
    .line 38
    .line 39
    sget-object v6, Lshf;->q:Lj$/time/Duration;

    .line 40
    .line 41
    sget-object v7, Lshf;->r:Lj$/time/Duration;

    .line 42
    .line 43
    sget-object v8, Lshf;->s:Lj$/time/Duration;

    .line 44
    .line 45
    invoke-direct/range {v2 .. v8}, Lshf;-><init>(Lshe;Lacjv;Lyce;Lj$/time/Duration;Lj$/time/Duration;Lj$/time/Duration;)V

    .line 46
    .line 47
    .line 48
    iput-object v2, v0, Lxyt;->a:Ljava/lang/Object;

    .line 49
    .line 50
    monitor-exit v1

    .line 51
    :goto_0
    return-object v2

    .line 52
    :goto_1
    monitor-exit v1
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 53
    throw p0

    .line 54
    :catchall_0
    move-exception v0

    .line 55
    move-object p0, v0

    .line 56
    goto :goto_1
.end method

.method public static c(Lsjz;Lwyx;Lj$/time/Instant;)V
    .locals 4

    .line 1
    invoke-static {}, Lnrp;->P()Lshr;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    sget-object v1, Lshf;->f:Lomh;

    .line 6
    .line 7
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object v1

    .line 11
    check-cast v1, Ljava/lang/Boolean;

    .line 12
    .line 13
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 14
    .line 15
    .line 16
    move-result v1

    .line 17
    if-eqz v1, :cond_1

    .line 18
    .line 19
    if-eqz v0, :cond_0

    .line 20
    .line 21
    iget v1, v0, Lshr;->e:I

    .line 22
    .line 23
    goto :goto_0

    .line 24
    :cond_0
    const/16 v1, 0x14

    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_1
    const/4 v1, 0x0

    .line 28
    :goto_0
    if-eqz v0, :cond_2

    .line 29
    .line 30
    const/4 v2, 0x1

    .line 31
    iget v0, v0, Lshr;->d:I

    .line 32
    .line 33
    invoke-static {v2, v0}, Ljava/lang/Math;->max(II)I

    .line 34
    .line 35
    .line 36
    move-result v0

    .line 37
    goto :goto_1

    .line 38
    :cond_2
    const/4 v0, 0x3

    .line 39
    :goto_1
    sget-object v2, Lsji;->u:Lsji;

    .line 40
    .line 41
    new-instance v3, Lsha;

    .line 42
    .line 43
    invoke-direct {v3, p1, p2, v1, v0}, Lsha;-><init>(Lwyx;Lj$/time/Instant;II)V

    .line 44
    .line 45
    .line 46
    const-class p1, Lsic;

    .line 47
    .line 48
    invoke-interface {p0, v2, p1, v3}, Lsjz;->n(Lsji;Ljava/lang/Class;Lwqz;)V

    .line 49
    .line 50
    .line 51
    return-void
.end method

.method public static d()Z
    .locals 1

    .line 1
    sget-boolean v0, Lshf;->j:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    sget-object v0, Lshf;->g:Lomh;

    .line 6
    .line 7
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    check-cast v0, Ljava/lang/Boolean;

    .line 12
    .line 13
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 14
    .line 15
    .line 16
    move-result v0

    .line 17
    if-eqz v0, :cond_0

    .line 18
    .line 19
    const/4 v0, 0x1

    .line 20
    goto :goto_0

    .line 21
    :cond_0
    const/4 v0, 0x0

    .line 22
    :goto_0
    return v0
.end method


# virtual methods
.method public final b()V
    .locals 2

    .line 1
    iget-object v0, p0, Lshf;->v:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    const/4 v1, 0x0

    .line 5
    :try_start_0
    iput-boolean v1, p0, Lshf;->x:Z

    .line 6
    .line 7
    monitor-exit v0

    .line 8
    return-void

    .line 9
    :goto_0
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 10
    throw p0

    .line 11
    :catchall_0
    move-exception p0

    .line 12
    goto :goto_0
.end method

.method public final close()V
    .locals 0

    .line 1
    iget-object p0, p0, Lshf;->o:Lshe;

    .line 2
    .line 3
    invoke-virtual {p0}, Lshe;->close()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final e()V
    .locals 10

    .line 1
    sget-boolean v0, Lshf;->j:Z

    .line 2
    .line 3
    if-eqz v0, :cond_4

    .line 4
    .line 5
    sget-object v0, Lshf;->f:Lomh;

    .line 6
    .line 7
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    check-cast v0, Ljava/lang/Boolean;

    .line 12
    .line 13
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 14
    .line 15
    .line 16
    move-result v0

    .line 17
    const/4 v1, 0x1

    .line 18
    const/4 v2, 0x0

    .line 19
    if-nez v0, :cond_1

    .line 20
    .line 21
    sget-object v0, Lshf;->g:Lomh;

    .line 22
    .line 23
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    check-cast v0, Ljava/lang/Boolean;

    .line 28
    .line 29
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 30
    .line 31
    .line 32
    move-result v0

    .line 33
    if-nez v0, :cond_1

    .line 34
    .line 35
    iget-object v0, p0, Lshf;->n:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 36
    .line 37
    invoke-virtual {v0, v2, v1}, Ljava/util/concurrent/atomic/AtomicBoolean;->compareAndSet(ZZ)Z

    .line 38
    .line 39
    .line 40
    move-result v0

    .line 41
    if-eqz v0, :cond_0

    .line 42
    .line 43
    :try_start_0
    iget-object v0, p0, Lshf;->k:Lyce;

    .line 44
    .line 45
    new-instance v1, Lqvl;

    .line 46
    .line 47
    const/16 v3, 0x9

    .line 48
    .line 49
    invoke-direct {v1, p0, v3}, Lqvl;-><init>(Ljava/lang/Object;I)V

    .line 50
    .line 51
    .line 52
    invoke-interface {v0, v1}, Lyce;->execute(Ljava/lang/Runnable;)V
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0

    .line 53
    .line 54
    .line 55
    goto :goto_0

    .line 56
    :catch_0
    move-exception v0

    .line 57
    move-object v9, v0

    .line 58
    iget-object p0, p0, Lshf;->n:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 59
    .line 60
    invoke-virtual {p0, v2}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 61
    .line 62
    .line 63
    sget-object p0, Lshf;->a:Lxhg;

    .line 64
    .line 65
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 66
    .line 67
    .line 68
    move-result-object v3

    .line 69
    const-string v4, "Failed to schedule dcontext cleanup"

    .line 70
    .line 71
    const-string v5, "com/google/android/libraries/inputmethod/userfeaturecache/DeviceContextMuseStatsUpdater"

    .line 72
    .line 73
    const-string v6, "scheduleDisabledCleanupIfNeeded"

    .line 74
    .line 75
    const/16 v7, 0x1ab

    .line 76
    .line 77
    const-string v8, "DeviceContextMuseStatsUpdater.java"

    .line 78
    .line 79
    invoke-static/range {v3 .. v9}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 80
    .line 81
    .line 82
    :cond_0
    :goto_0
    sget-object p0, Lybx;->a:Lycb;

    .line 83
    .line 84
    goto :goto_2

    .line 85
    :cond_1
    iget-object v0, p0, Lshf;->n:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 86
    .line 87
    invoke-virtual {v0, v2}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 88
    .line 89
    .line 90
    iget-object v2, p0, Lshf;->v:Ljava/lang/Object;

    .line 91
    .line 92
    monitor-enter v2

    .line 93
    :try_start_1
    iget-boolean v0, p0, Lshf;->x:Z

    .line 94
    .line 95
    if-eqz v0, :cond_2

    .line 96
    .line 97
    sget-object p0, Lybx;->a:Lycb;

    .line 98
    .line 99
    monitor-exit v2

    .line 100
    goto :goto_2

    .line 101
    :cond_2
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 102
    .line 103
    .line 104
    move-result-wide v3

    .line 105
    invoke-static {v3, v4}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 106
    .line 107
    .line 108
    move-result-object v0

    .line 109
    iget-object v3, p0, Lshf;->w:Lj$/time/Duration;

    .line 110
    .line 111
    if-eqz v3, :cond_3

    .line 112
    .line 113
    invoke-virtual {v0, v3}, Lj$/time/Duration;->minus(Lj$/time/Duration;)Lj$/time/Duration;

    .line 114
    .line 115
    .line 116
    move-result-object v3

    .line 117
    iget-object v4, p0, Lshf;->u:Lj$/time/Duration;

    .line 118
    .line 119
    invoke-virtual {v3, v4}, Lj$/time/Duration;->compareTo(Lj$/time/Duration;)I

    .line 120
    .line 121
    .line 122
    move-result v3

    .line 123
    if-gez v3, :cond_3

    .line 124
    .line 125
    sget-object p0, Lybx;->a:Lycb;

    .line 126
    .line 127
    monitor-exit v2

    .line 128
    goto :goto_2

    .line 129
    :cond_3
    iput-boolean v1, p0, Lshf;->x:Z

    .line 130
    .line 131
    iput-object v0, p0, Lshf;->w:Lj$/time/Duration;

    .line 132
    .line 133
    monitor-exit v2
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 134
    :try_start_2
    new-instance v0, Lshc;

    .line 135
    .line 136
    invoke-direct {v0, p0}, Lshc;-><init>(Lshf;)V

    .line 137
    .line 138
    .line 139
    iget-object v1, p0, Lshf;->k:Lyce;

    .line 140
    .line 141
    new-instance v2, Lycw;

    .line 142
    .line 143
    invoke-direct {v2, v0}, Lycw;-><init>(Lyag;)V

    .line 144
    .line 145
    .line 146
    invoke-interface {v1, v2}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 147
    .line 148
    .line 149
    invoke-static {v2}, Lybv;->v(Lycb;)Lybv;

    .line 150
    .line 151
    .line 152
    move-result-object v0

    .line 153
    const-class v2, Ljava/lang/Exception;

    .line 154
    .line 155
    new-instance v3, Lrzm;

    .line 156
    .line 157
    const/16 v4, 0xf

    .line 158
    .line 159
    invoke-direct {v3, v4}, Lrzm;-><init>(I)V

    .line 160
    .line 161
    .line 162
    invoke-virtual {v0, v2, v3, v1}, Lybv;->t(Ljava/lang/Class;Lwqz;Ljava/util/concurrent/Executor;)Lybv;

    .line 163
    .line 164
    .line 165
    move-result-object v0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 166
    new-instance v1, Lsbh;

    .line 167
    .line 168
    const/4 v2, 0x4

    .line 169
    invoke-direct {v1, p0, v2}, Lsbh;-><init>(Ljava/lang/Object;I)V

    .line 170
    .line 171
    .line 172
    sget-object p0, Lyav;->a:Lyav;

    .line 173
    .line 174
    invoke-interface {v0, v1, p0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 175
    .line 176
    .line 177
    goto :goto_2

    .line 178
    :catchall_0
    move-exception v0

    .line 179
    invoke-virtual {p0}, Lshf;->b()V

    .line 180
    .line 181
    .line 182
    throw v0

    .line 183
    :goto_1
    :try_start_3
    monitor-exit v2
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 184
    throw p0

    .line 185
    :catchall_1
    move-exception v0

    .line 186
    move-object p0, v0

    .line 187
    goto :goto_1

    .line 188
    :cond_4
    sget-object p0, Lybx;->a:Lycb;

    .line 189
    .line 190
    :goto_2
    return-void
.end method
