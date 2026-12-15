.class public final Lqju;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lqju;

.field public static final b:Lqju;

.field public static final c:Lqju;

.field public static final d:Lqju;

.field public static final e:Lqju;

.field public static final f:Lqju;

.field public static final g:Lomh;

.field public static final h:Lomh;

.field public static final i:Lomh;

.field public static j:Lqju;

.field public static k:J

.field public static l:Lqju;

.field public static m:J

.field public static n:Z

.field public static o:Z

.field static p:Lqhw;

.field private static final u:Lqco;


# instance fields
.field public final q:Ljava/lang/String;

.field public final r:Z

.field public final s:Lqge;

.field public final t:Lqge;

.field private final v:Lqif;


# direct methods
.method static constructor <clinit>()V
    .locals 6

    .line 1
    new-instance v0, Lqju;

    .line 2
    .line 3
    sget-object v2, Lqjv;->a:Lqjv;

    .line 4
    .line 5
    const/4 v4, 0x0

    .line 6
    const/4 v5, 0x0

    .line 7
    const-string v1, "KeyboardLatency.Open"

    .line 8
    .line 9
    const/4 v3, 0x1

    .line 10
    invoke-direct/range {v0 .. v5}, Lqju;-><init>(Ljava/lang/String;Lqif;ZLqge;Lqge;)V

    .line 11
    .line 12
    .line 13
    sput-object v0, Lqju;->a:Lqju;

    .line 14
    .line 15
    new-instance v0, Lqju;

    .line 16
    .line 17
    sget-object v2, Lqjv;->b:Lqjv;

    .line 18
    .line 19
    const-string v1, "KeyboardLatency.Open.Cold"

    .line 20
    .line 21
    invoke-direct/range {v0 .. v5}, Lqju;-><init>(Ljava/lang/String;Lqif;ZLqge;Lqge;)V

    .line 22
    .line 23
    .line 24
    sput-object v0, Lqju;->b:Lqju;

    .line 25
    .line 26
    new-instance v0, Lqju;

    .line 27
    .line 28
    sget-object v2, Lqjv;->c:Lqjv;

    .line 29
    .line 30
    const-string v1, "KeyboardLatency.Open.PostTrim"

    .line 31
    .line 32
    invoke-direct/range {v0 .. v5}, Lqju;-><init>(Ljava/lang/String;Lqif;ZLqge;Lqge;)V

    .line 33
    .line 34
    .line 35
    sput-object v0, Lqju;->c:Lqju;

    .line 36
    .line 37
    new-instance v0, Lqju;

    .line 38
    .line 39
    sget-object v2, Lqjv;->d:Lqjv;

    .line 40
    .line 41
    const-string v1, "KeyboardLatency.Open.Hot"

    .line 42
    .line 43
    invoke-direct/range {v0 .. v5}, Lqju;-><init>(Ljava/lang/String;Lqif;ZLqge;Lqge;)V

    .line 44
    .line 45
    .line 46
    sput-object v0, Lqju;->d:Lqju;

    .line 47
    .line 48
    new-instance v0, Lqju;

    .line 49
    .line 50
    sget-object v2, Lqjv;->e:Lqjv;

    .line 51
    .line 52
    const-string v1, "KeyboardLatency.SwitchLanguage"

    .line 53
    .line 54
    invoke-direct/range {v0 .. v5}, Lqju;-><init>(Ljava/lang/String;Lqif;ZLqge;Lqge;)V

    .line 55
    .line 56
    .line 57
    sput-object v0, Lqju;->e:Lqju;

    .line 58
    .line 59
    new-instance v0, Lqju;

    .line 60
    .line 61
    sget-object v2, Lqjv;->f:Lqjv;

    .line 62
    .line 63
    const-string v1, "KeyboardLatency.SwitchToNextLanguage"

    .line 64
    .line 65
    invoke-direct/range {v0 .. v5}, Lqju;-><init>(Ljava/lang/String;Lqif;ZLqge;Lqge;)V

    .line 66
    .line 67
    .line 68
    sput-object v0, Lqju;->f:Lqju;

    .line 69
    .line 70
    const-string v0, "perfetto_trigger_open_keyboard_latency_cold_threshold_ms"

    .line 71
    .line 72
    const-wide/16 v1, 0x258

    .line 73
    .line 74
    invoke-static {v0, v1, v2}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 75
    .line 76
    .line 77
    move-result-object v0

    .line 78
    sput-object v0, Lqju;->g:Lomh;

    .line 79
    .line 80
    const-string v0, "perfetto_trigger_open_keyboard_latency_post_trim_threshold_ms"

    .line 81
    .line 82
    const-wide/16 v1, 0x12c

    .line 83
    .line 84
    invoke-static {v0, v1, v2}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 85
    .line 86
    .line 87
    move-result-object v0

    .line 88
    sput-object v0, Lqju;->h:Lomh;

    .line 89
    .line 90
    const-string v0, "perfetto_trigger_open_keyboard_latency_hot_threshold_ms"

    .line 91
    .line 92
    const-wide/16 v1, 0xc8

    .line 93
    .line 94
    invoke-static {v0, v1, v2}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 95
    .line 96
    .line 97
    move-result-object v0

    .line 98
    sput-object v0, Lqju;->i:Lomh;

    .line 99
    .line 100
    const/4 v0, 0x0

    .line 101
    sput-object v0, Lqju;->j:Lqju;

    .line 102
    .line 103
    const-wide/16 v1, 0x0

    .line 104
    .line 105
    sput-wide v1, Lqju;->k:J

    .line 106
    .line 107
    sput-object v0, Lqju;->l:Lqju;

    .line 108
    .line 109
    sput-wide v1, Lqju;->m:J

    .line 110
    .line 111
    const/4 v0, 0x1

    .line 112
    sput-boolean v0, Lqju;->n:Z

    .line 113
    .line 114
    const/4 v0, 0x0

    .line 115
    sput-boolean v0, Lqju;->o:Z

    .line 116
    .line 117
    new-instance v0, Lglp;

    .line 118
    .line 119
    const/16 v1, 0x9

    .line 120
    .line 121
    invoke-direct {v0, v1}, Lglp;-><init>(I)V

    .line 122
    .line 123
    .line 124
    sget-object v1, Lyav;->a:Lyav;

    .line 125
    .line 126
    invoke-static {v0, v1}, Lpjh;->n(Ljava/util/function/Consumer;Ljava/util/concurrent/Executor;)Lqco;

    .line 127
    .line 128
    .line 129
    move-result-object v0

    .line 130
    sput-object v0, Lqju;->u:Lqco;

    .line 131
    .line 132
    return-void
.end method

.method public constructor <init>(Ljava/lang/String;Lqif;ZLqge;Lqge;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lqju;->q:Ljava/lang/String;

    .line 5
    .line 6
    iput-object p2, p0, Lqju;->v:Lqif;

    .line 7
    .line 8
    iput-boolean p3, p0, Lqju;->r:Z

    .line 9
    .line 10
    iput-object p4, p0, Lqju;->s:Lqge;

    .line 11
    .line 12
    iput-object p5, p0, Lqju;->t:Lqge;

    .line 13
    .line 14
    return-void
.end method

.method public static a()V
    .locals 4

    .line 1
    const-class v0, Lqju;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    const/4 v1, 0x0

    .line 5
    :try_start_0
    sput-object v1, Lqju;->j:Lqju;

    .line 6
    .line 7
    const-wide/16 v2, 0x0

    .line 8
    .line 9
    sput-wide v2, Lqju;->k:J

    .line 10
    .line 11
    sput-object v1, Lqju;->l:Lqju;

    .line 12
    .line 13
    sput-wide v2, Lqju;->m:J

    .line 14
    .line 15
    monitor-exit v0

    .line 16
    return-void

    .line 17
    :goto_0
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 18
    throw v1

    .line 19
    :catchall_0
    move-exception v1

    .line 20
    goto :goto_0
.end method

.method public static declared-synchronized b(I)V
    .locals 1

    .line 1
    const-class v0, Lqju;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    invoke-static {p0}, Lpjh;->p(I)Z

    .line 5
    .line 6
    .line 7
    move-result p0

    .line 8
    if-eqz p0, :cond_0

    .line 9
    .line 10
    const/4 p0, 0x1

    .line 11
    sput-boolean p0, Lqju;->o:Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 12
    .line 13
    :cond_0
    monitor-exit v0

    .line 14
    return-void

    .line 15
    :goto_0
    :try_start_1
    monitor-exit v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 16
    throw p0

    .line 17
    :catchall_0
    move-exception p0

    .line 18
    goto :goto_0
.end method

.method public static c(Lqju;)V
    .locals 3

    .line 1
    const-class v0, Lqju;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    sget-object v1, Lqju;->j:Lqju;

    .line 5
    .line 6
    if-eqz v1, :cond_0

    .line 7
    .line 8
    iget-boolean v1, p0, Lqju;->r:Z

    .line 9
    .line 10
    if-nez v1, :cond_0

    .line 11
    .line 12
    monitor-exit v0

    .line 13
    goto :goto_0

    .line 14
    :cond_0
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 15
    .line 16
    .line 17
    move-result-wide v1

    .line 18
    sput-wide v1, Lqju;->k:J

    .line 19
    .line 20
    sput-object p0, Lqju;->j:Lqju;

    .line 21
    .line 22
    monitor-exit v0

    .line 23
    :goto_0
    return-void

    .line 24
    :goto_1
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 25
    throw p0

    .line 26
    :catchall_0
    move-exception p0

    .line 27
    goto :goto_1
.end method
