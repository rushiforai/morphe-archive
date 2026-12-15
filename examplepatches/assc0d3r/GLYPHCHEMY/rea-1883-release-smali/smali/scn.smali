.class public final Lscn;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/AutoCloseable;
.implements Lscy;


# static fields
.field private static final f:Lxhg;


# instance fields
.field public final a:Lsci;

.field public final b:Lqhw;

.field public final c:Landroid/util/LruCache;

.field public final d:Lscv;

.field public final e:Llhc;

.field private final g:Lscm;

.field private final h:Ljava/util/concurrent/atomic/AtomicBoolean;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/trainingcache/storage/StorageAdapter"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lscn;->f:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Lsci;Llhc;Lscm;Lqhw;Lscv;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lsck;

    .line 5
    .line 6
    invoke-direct {v0, p0}, Lsck;-><init>(Lscn;)V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lscn;->c:Landroid/util/LruCache;

    .line 10
    .line 11
    new-instance v0, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 12
    .line 13
    const/4 v1, 0x0

    .line 14
    invoke-direct {v0, v1}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>(Z)V

    .line 15
    .line 16
    .line 17
    iput-object v0, p0, Lscn;->h:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 18
    .line 19
    iput-object p1, p0, Lscn;->a:Lsci;

    .line 20
    .line 21
    iput-object p2, p0, Lscn;->e:Llhc;

    .line 22
    .line 23
    iput-object p3, p0, Lscn;->g:Lscm;

    .line 24
    .line 25
    iput-object p4, p0, Lscn;->b:Lqhw;

    .line 26
    .line 27
    iput-object p5, p0, Lscn;->d:Lscv;

    .line 28
    .line 29
    return-void
.end method

.method private final p(Lrdg;Lrea;)Lscx;
    .locals 3

    .line 1
    new-instance v0, Lscb;

    .line 2
    .line 3
    iget-object v1, p0, Lscn;->a:Lsci;

    .line 4
    .line 5
    invoke-interface {p1}, Lrdg;->d()Ljava/lang/String;

    .line 6
    .line 7
    .line 8
    move-result-object v2

    .line 9
    invoke-interface {v1, v2, p2}, Lsci;->a(Ljava/lang/String;Lrea;)Lrdc;

    .line 10
    .line 11
    .line 12
    move-result-object p2

    .line 13
    invoke-interface {p1}, Lrdg;->c()Ljava/lang/Class;

    .line 14
    .line 15
    .line 16
    move-result-object v1

    .line 17
    iget-object p0, p0, Lscn;->e:Llhc;

    .line 18
    .line 19
    invoke-interface {p1}, Lrdg;->b()Laayi;

    .line 20
    .line 21
    .line 22
    move-result-object v2

    .line 23
    invoke-virtual {p0, p1}, Llhc;->Y(Lrdg;)Lxaf;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    invoke-direct {v0, p2, v1, v2, p0}, Lscb;-><init>(Lrdc;Ljava/lang/Class;Laayi;Lxaf;)V

    .line 28
    .line 29
    .line 30
    return-object v0
.end method

.method private static q(Ljava/io/File;)V
    .locals 5

    .line 1
    if-eqz p0, :cond_0

    .line 2
    .line 3
    invoke-virtual {p0}, Ljava/io/File;->exists()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    invoke-virtual {p0}, Ljava/io/File;->delete()Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-nez v0, :cond_0

    .line 14
    .line 15
    sget-object v0, Lscn;->f:Lxhg;

    .line 16
    .line 17
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    check-cast v0, Lxhd;

    .line 22
    .line 23
    const/16 v1, 0x20b

    .line 24
    .line 25
    const-string v2, "StorageAdapter.java"

    .line 26
    .line 27
    const-string v3, "com/google/android/libraries/inputmethod/trainingcache/storage/StorageAdapter"

    .line 28
    .line 29
    const-string v4, "deleteTempFile"

    .line 30
    .line 31
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 32
    .line 33
    .line 34
    move-result-object v0

    .line 35
    check-cast v0, Lxhd;

    .line 36
    .line 37
    const-string v1, "Failed to delete temp file: %s"

    .line 38
    .line 39
    invoke-interface {v0, v1, p0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 40
    .line 41
    .line 42
    :cond_0
    return-void
.end method

.method private final r(Lrdg;[BLaayi;Lrdp;Lj$/time/Instant;JLjava/io/File;)V
    .locals 2

    .line 1
    sget-object v0, Lqii;->a:Lqih;

    .line 2
    .line 3
    invoke-virtual {v0}, Lqih;->a()J

    .line 4
    .line 5
    .line 6
    move-result-wide v0

    .line 7
    cmp-long v0, p6, v0

    .line 8
    .line 9
    if-nez v0, :cond_0

    .line 10
    .line 11
    sget-object p0, Lscn;->f:Lxhg;

    .line 12
    .line 13
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    check-cast p0, Lxhd;

    .line 18
    .line 19
    const/16 p1, 0x1ab

    .line 20
    .line 21
    const-string p2, "StorageAdapter.java"

    .line 22
    .line 23
    const-string p3, "com/google/android/libraries/inputmethod/trainingcache/storage/StorageAdapter"

    .line 24
    .line 25
    const-string p4, "logToCacheInternal"

    .line 26
    .line 27
    invoke-interface {p0, p3, p4, p1, p2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    check-cast p0, Lxhd;

    .line 32
    .line 33
    const-string p1, "Failed to log, because sessionId is invalid, which may indicate the session has not begun."

    .line 34
    .line 35
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 36
    .line 37
    .line 38
    invoke-static {p8}, Lscn;->q(Ljava/io/File;)V

    .line 39
    .line 40
    .line 41
    goto :goto_0

    .line 42
    :cond_0
    iget-object p0, p0, Lscn;->a:Lsci;

    .line 43
    .line 44
    invoke-static {}, Lrcu;->a()Lacdp;

    .line 45
    .line 46
    .line 47
    move-result-object v0

    .line 48
    iput-object p2, v0, Lacdp;->d:Ljava/lang/Object;

    .line 49
    .line 50
    iput-object p3, v0, Lacdp;->f:Ljava/lang/Object;

    .line 51
    .line 52
    iput-object p8, v0, Lacdp;->a:Ljava/lang/Object;

    .line 53
    .line 54
    invoke-interface {p1}, Lrdg;->d()Ljava/lang/String;

    .line 55
    .line 56
    .line 57
    move-result-object p1

    .line 58
    iput-object p1, v0, Lacdp;->b:Ljava/lang/Object;

    .line 59
    .line 60
    invoke-virtual {v0}, Lacdp;->j()Llut;

    .line 61
    .line 62
    .line 63
    move-result-object p1

    .line 64
    if-eqz p4, :cond_1

    .line 65
    .line 66
    iget-object p1, p1, Llut;->a:Ljava/lang/Object;

    .line 67
    .line 68
    iget-object p2, p4, Lrdp;->a:Lwze;

    .line 69
    .line 70
    invoke-interface {p1, p2}, Ljava/util/Map;->putAll(Ljava/util/Map;)V

    .line 71
    .line 72
    .line 73
    :cond_1
    const-string p1, "_session_id"

    .line 74
    .line 75
    invoke-virtual {v0, p1, p6, p7}, Lacdp;->h(Ljava/lang/String;J)V

    .line 76
    .line 77
    .line 78
    invoke-virtual {p5}, Lj$/time/Instant;->toEpochMilli()J

    .line 79
    .line 80
    .line 81
    move-result-wide p1

    .line 82
    const-string p3, "_timestamp_"

    .line 83
    .line 84
    invoke-virtual {v0, p3, p1, p2}, Lacdp;->h(Ljava/lang/String;J)V

    .line 85
    .line 86
    .line 87
    invoke-virtual {v0}, Lacdp;->g()Lrcu;

    .line 88
    .line 89
    .line 90
    move-result-object p1

    .line 91
    const/4 p2, 0x1

    .line 92
    new-array p3, p2, [Ljava/lang/Object;

    .line 93
    .line 94
    const/4 p4, 0x0

    .line 95
    aput-object p1, p3, p4

    .line 96
    .line 97
    invoke-static {p3, p2}, Lxku;->y([Ljava/lang/Object;I)V

    .line 98
    .line 99
    .line 100
    new-instance p1, Lxed;

    .line 101
    .line 102
    invoke-direct {p1, p3, p2}, Lxed;-><init>([Ljava/lang/Object;I)V

    .line 103
    .line 104
    .line 105
    move-object p2, p0

    .line 106
    check-cast p2, Lscj;

    .line 107
    .line 108
    iget-object p3, p2, Lscj;->e:Llhc;

    .line 109
    .line 110
    invoke-virtual {p3, p1}, Llhc;->ab(Ljava/util/Collection;)Z

    .line 111
    .line 112
    .line 113
    move-result p1

    .line 114
    if-eqz p1, :cond_2

    .line 115
    .line 116
    new-instance p1, Lsbh;

    .line 117
    .line 118
    const/4 p3, 0x2

    .line 119
    invoke-direct {p1, p0, p3}, Lsbh;-><init>(Ljava/lang/Object;I)V

    .line 120
    .line 121
    .line 122
    iget-object p0, p2, Lscj;->d:Ljava/util/concurrent/Executor;

    .line 123
    .line 124
    new-instance p3, Lycw;

    .line 125
    .line 126
    const/4 p4, 0x0

    .line 127
    invoke-static {p1, p4}, Ljava/util/concurrent/Executors;->callable(Ljava/lang/Runnable;Ljava/lang/Object;)Ljava/util/concurrent/Callable;

    .line 128
    .line 129
    .line 130
    move-result-object p1

    .line 131
    invoke-direct {p3, p1}, Lycw;-><init>(Ljava/util/concurrent/Callable;)V

    .line 132
    .line 133
    .line 134
    invoke-interface {p0, p3}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 135
    .line 136
    .line 137
    new-instance p1, Lryy;

    .line 138
    .line 139
    const/16 p4, 0x8

    .line 140
    .line 141
    invoke-direct {p1, p2, p4}, Lryy;-><init>(Lscj;I)V

    .line 142
    .line 143
    .line 144
    new-instance p2, Lybp;

    .line 145
    .line 146
    invoke-direct {p2, p3, p1}, Lybp;-><init>(Lycb;Lybn;)V

    .line 147
    .line 148
    .line 149
    invoke-interface {p3, p2, p0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 150
    .line 151
    .line 152
    :cond_2
    :goto_0
    return-void
.end method


# virtual methods
.method public final a(Lrdg;)Lscx;
    .locals 2

    .line 1
    invoke-virtual {p0, p1}, Lscn;->l(Lrdg;)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    new-instance p0, Lsch;

    .line 8
    .line 9
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 10
    .line 11
    .line 12
    goto :goto_0

    .line 13
    :cond_0
    invoke-static {}, Lrea;->a()Laalq;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    const/4 v1, 0x0

    .line 18
    invoke-virtual {v0, v1}, Laalq;->j(Z)V

    .line 19
    .line 20
    .line 21
    new-instance v1, Lrea;

    .line 22
    .line 23
    invoke-direct {v1, v0}, Lrea;-><init>(Laalq;)V

    .line 24
    .line 25
    .line 26
    invoke-direct {p0, p1, v1}, Lscn;->p(Lrdg;Lrea;)Lscx;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    :goto_0
    return-object p0
.end method

.method public final b()V
    .locals 0

    .line 1
    iget-object p0, p0, Lscn;->a:Lsci;

    .line 2
    .line 3
    invoke-interface {p0}, Lsci;->f()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final c(Lrdg;[BLrdp;Lj$/time/Instant;JLjava/io/File;)V
    .locals 9

    .line 1
    invoke-virtual/range {p0 .. p1}, Lscn;->l(Lrdg;)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-static/range {p7 .. p7}, Lscn;->q(Ljava/io/File;)V

    .line 8
    .line 9
    .line 10
    goto :goto_0

    .line 11
    :cond_0
    const/4 v3, 0x0

    .line 12
    move-object v0, p0

    .line 13
    move-object v1, p1

    .line 14
    move-object v2, p2

    .line 15
    move-object v4, p3

    .line 16
    move-object v5, p4

    .line 17
    move-wide v6, p5

    .line 18
    move-object/from16 v8, p7

    .line 19
    .line 20
    invoke-direct/range {v0 .. v8}, Lscn;->r(Lrdg;[BLaayi;Lrdp;Lj$/time/Instant;JLjava/io/File;)V

    .line 21
    .line 22
    .line 23
    :goto_0
    return-void
.end method

.method public final close()V
    .locals 3

    .line 1
    invoke-virtual {p0}, Lscn;->b()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lscn;->h:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 5
    .line 6
    const/4 v1, 0x0

    .line 7
    const/4 v2, 0x1

    .line 8
    invoke-virtual {v0, v1, v2}, Ljava/util/concurrent/atomic/AtomicBoolean;->compareAndSet(ZZ)Z

    .line 9
    .line 10
    .line 11
    move-result v0

    .line 12
    if-eqz v0, :cond_0

    .line 13
    .line 14
    iget-object v0, p0, Lscn;->g:Lscm;

    .line 15
    .line 16
    invoke-interface {v0}, Lscm;->a()V

    .line 17
    .line 18
    .line 19
    iget-object p0, p0, Lscn;->c:Landroid/util/LruCache;

    .line 20
    .line 21
    invoke-virtual {p0}, Landroid/util/LruCache;->evictAll()V

    .line 22
    .line 23
    .line 24
    :cond_0
    return-void
.end method

.method public final d(Lrdg;Laayi;Lrdp;Lj$/time/Instant;JLjava/io/File;)V
    .locals 9

    .line 1
    invoke-virtual/range {p0 .. p1}, Lscn;->l(Lrdg;)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-static/range {p7 .. p7}, Lscn;->q(Ljava/io/File;)V

    .line 8
    .line 9
    .line 10
    goto :goto_0

    .line 11
    :cond_0
    const/4 v2, 0x0

    .line 12
    move-object v0, p0

    .line 13
    move-object v1, p1

    .line 14
    move-object v3, p2

    .line 15
    move-object v4, p3

    .line 16
    move-object v5, p4

    .line 17
    move-wide v6, p5

    .line 18
    move-object/from16 v8, p7

    .line 19
    .line 20
    invoke-direct/range {v0 .. v8}, Lscn;->r(Lrdg;[BLaayi;Lrdp;Lj$/time/Instant;JLjava/io/File;)V

    .line 21
    .line 22
    .line 23
    :goto_0
    return-void
.end method

.method public final e()Ljava/io/File;
    .locals 10

    .line 1
    iget-object p0, p0, Lscn;->a:Lsci;

    .line 2
    .line 3
    check-cast p0, Lscj;

    .line 4
    .line 5
    iget-object p0, p0, Lscj;->c:Lrdf;

    .line 6
    .line 7
    move-object v0, p0

    .line 8
    check-cast v0, Lrdh;

    .line 9
    .line 10
    iget-object v0, v0, Lrdh;->e:Ljava/io/File;

    .line 11
    .line 12
    new-instance v3, Ljava/io/File;

    .line 13
    .line 14
    const-string v1, "_tmp"

    .line 15
    .line 16
    invoke-direct {v3, v0, v1}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 17
    .line 18
    .line 19
    invoke-virtual {v3}, Ljava/io/File;->exists()Z

    .line 20
    .line 21
    .line 22
    move-result v0

    .line 23
    const-string v1, "rambler_audio_"

    .line 24
    .line 25
    const-string v2, ".ogg"

    .line 26
    .line 27
    const/4 v9, 0x0

    .line 28
    const-string v7, "ProtoxDb.java"

    .line 29
    .line 30
    if-nez v0, :cond_0

    .line 31
    .line 32
    invoke-virtual {v3}, Ljava/io/File;->mkdirs()Z

    .line 33
    .line 34
    .line 35
    move-result v0

    .line 36
    if-nez v0, :cond_0

    .line 37
    .line 38
    sget-object p0, Lrdh;->a:Lxhg;

    .line 39
    .line 40
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 41
    .line 42
    .line 43
    move-result-object p0

    .line 44
    check-cast p0, Lxhd;

    .line 45
    .line 46
    const-string v0, "createTempFile"

    .line 47
    .line 48
    const/16 v1, 0x45

    .line 49
    .line 50
    const-string v2, "com/google/android/libraries/inputmethod/protoxdb/ProtoxDb"

    .line 51
    .line 52
    invoke-interface {p0, v2, v0, v1, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 53
    .line 54
    .line 55
    move-result-object p0

    .line 56
    check-cast p0, Lxhd;

    .line 57
    .line 58
    const-string v0, "Failed to create temp directory: %s"

    .line 59
    .line 60
    invoke-interface {p0, v0, v3}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 61
    .line 62
    .line 63
    goto :goto_0

    .line 64
    :cond_0
    :try_start_0
    invoke-static {v1, v2, v3}, Ljava/io/File;->createTempFile(Ljava/lang/String;Ljava/lang/String;Ljava/io/File;)Ljava/io/File;

    .line 65
    .line 66
    .line 67
    move-result-object v0

    .line 68
    check-cast p0, Lrdh;

    .line 69
    .line 70
    const-wide/16 v1, -0x1

    .line 71
    .line 72
    iput-wide v1, p0, Lrdh;->f:J
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 73
    .line 74
    move-object v9, v0

    .line 75
    goto :goto_0

    .line 76
    :catch_0
    move-exception v0

    .line 77
    move-object p0, v0

    .line 78
    move-object v8, p0

    .line 79
    sget-object p0, Lrdh;->a:Lxhg;

    .line 80
    .line 81
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 82
    .line 83
    .line 84
    move-result-object v1

    .line 85
    const-string v2, "Failed to create temp file in directory: %s"

    .line 86
    .line 87
    const/16 v6, 0x4d

    .line 88
    .line 89
    const-string v4, "com/google/android/libraries/inputmethod/protoxdb/ProtoxDb"

    .line 90
    .line 91
    const-string v5, "createTempFile"

    .line 92
    .line 93
    invoke-static/range {v1 .. v8}, La;->cl(Lxhu;Ljava/lang/String;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 94
    .line 95
    .line 96
    :goto_0
    return-object v9
.end method

.method public final f(Lrdg;Lrea;)Lscx;
    .locals 1

    .line 1
    invoke-virtual {p0, p1}, Lscn;->l(Lrdg;)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    new-instance p0, Lsch;

    .line 8
    .line 9
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 10
    .line 11
    .line 12
    goto :goto_0

    .line 13
    :cond_0
    invoke-direct {p0, p1, p2}, Lscn;->p(Lrdg;Lrea;)Lscx;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    :goto_0
    return-object p0
.end method

.method public final g(Lrdg;Lj$/time/Instant;Lj$/time/Instant;)Lscx;
    .locals 4

    .line 1
    invoke-virtual {p0, p1}, Lscn;->l(Lrdg;)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    new-instance p0, Lsch;

    .line 8
    .line 9
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 10
    .line 11
    .line 12
    goto :goto_0

    .line 13
    :cond_0
    invoke-static {}, Lrea;->a()Laalq;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    sget-object v1, Lrdz;->h:Lrdz;

    .line 18
    .line 19
    invoke-virtual {p2}, Lj$/time/Instant;->toEpochMilli()J

    .line 20
    .line 21
    .line 22
    move-result-wide v2

    .line 23
    invoke-static {v2, v3}, Ljava/lang/String;->valueOf(J)Ljava/lang/String;

    .line 24
    .line 25
    .line 26
    move-result-object p2

    .line 27
    invoke-virtual {p3}, Lj$/time/Instant;->toEpochMilli()J

    .line 28
    .line 29
    .line 30
    move-result-wide v2

    .line 31
    invoke-static {v2, v3}, Ljava/lang/String;->valueOf(J)Ljava/lang/String;

    .line 32
    .line 33
    .line 34
    move-result-object p3

    .line 35
    filled-new-array {p2, p3}, [Ljava/lang/String;

    .line 36
    .line 37
    .line 38
    move-result-object p2

    .line 39
    const-string p3, "_timestamp_"

    .line 40
    .line 41
    invoke-virtual {v0, p3, v1, p2}, Laalq;->k(Ljava/lang/String;Lrdz;[Ljava/lang/String;)V

    .line 42
    .line 43
    .line 44
    const/4 p2, 0x0

    .line 45
    invoke-virtual {v0, p2}, Laalq;->j(Z)V

    .line 46
    .line 47
    .line 48
    new-instance p2, Lrea;

    .line 49
    .line 50
    invoke-direct {p2, v0}, Lrea;-><init>(Laalq;)V

    .line 51
    .line 52
    .line 53
    invoke-direct {p0, p1, p2}, Lscn;->p(Lrdg;Lrea;)Lscx;

    .line 54
    .line 55
    .line 56
    move-result-object p0

    .line 57
    :goto_0
    return-object p0
.end method

.method public final h(Lrdg;Lrdu;)Lwyx;
    .locals 27

    .line 1
    move-object/from16 v0, p2

    .line 2
    .line 3
    invoke-virtual/range {p0 .. p1}, Lscn;->l(Lrdg;)Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    sget-object v0, Lxed;->a:Lwyx;

    .line 10
    .line 11
    return-object v0

    .line 12
    :cond_0
    move-object/from16 v1, p0

    .line 13
    .line 14
    iget-object v1, v1, Lscn;->a:Lsci;

    .line 15
    .line 16
    check-cast v1, Lscj;

    .line 17
    .line 18
    invoke-virtual {v1}, Lscj;->f()V

    .line 19
    .line 20
    .line 21
    iget-object v1, v1, Lscj;->c:Lrdf;

    .line 22
    .line 23
    check-cast v1, Lrdh;

    .line 24
    .line 25
    iget-object v1, v1, Lrdh;->b:Lwze;

    .line 26
    .line 27
    const-string v2, "session"

    .line 28
    .line 29
    invoke-virtual {v1, v2}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 30
    .line 31
    .line 32
    move-result-object v1

    .line 33
    check-cast v1, Lrdn;

    .line 34
    .line 35
    if-eqz v1, :cond_17

    .line 36
    .line 37
    new-instance v2, Ljava/util/ArrayList;

    .line 38
    .line 39
    invoke-direct {v2}, Ljava/util/ArrayList;-><init>()V

    .line 40
    .line 41
    .line 42
    new-instance v3, Lwza;

    .line 43
    .line 44
    const/4 v4, 0x4

    .line 45
    invoke-direct {v3, v4}, Lwza;-><init>(I)V

    .line 46
    .line 47
    .line 48
    iget-object v5, v0, Lrdu;->b:Lwyx;

    .line 49
    .line 50
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 51
    .line 52
    .line 53
    move-result v6

    .line 54
    const/4 v8, 0x0

    .line 55
    :goto_0
    if-ge v8, v6, :cond_1

    .line 56
    .line 57
    invoke-interface {v5, v8}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 58
    .line 59
    .line 60
    move-result-object v9

    .line 61
    check-cast v9, Ljava/lang/String;

    .line 62
    .line 63
    invoke-interface {v2, v9}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 64
    .line 65
    .line 66
    invoke-virtual {v1, v9}, Lrdn;->c(Ljava/lang/String;)Laayc;

    .line 67
    .line 68
    .line 69
    move-result-object v10

    .line 70
    invoke-virtual {v3, v9, v10}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 71
    .line 72
    .line 73
    add-int/lit8 v8, v8, 0x1

    .line 74
    .line 75
    goto :goto_0

    .line 76
    :cond_1
    iget-object v6, v0, Lrdu;->c:Lwyx;

    .line 77
    .line 78
    invoke-interface {v6}, Ljava/util/List;->size()I

    .line 79
    .line 80
    .line 81
    move-result v8

    .line 82
    const/4 v9, 0x0

    .line 83
    :goto_1
    const/4 v11, 0x1

    .line 84
    if-ge v9, v8, :cond_d

    .line 85
    .line 86
    invoke-interface {v6, v9}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 87
    .line 88
    .line 89
    move-result-object v12

    .line 90
    check-cast v12, Lrdq;

    .line 91
    .line 92
    iget-object v13, v1, Lrdn;->j:Lwze;

    .line 93
    .line 94
    iget-object v14, v12, Lrdq;->c:Ljava/lang/String;

    .line 95
    .line 96
    invoke-virtual {v13, v14}, Lwze;->containsKey(Ljava/lang/Object;)Z

    .line 97
    .line 98
    .line 99
    move-result v13

    .line 100
    if-nez v13, :cond_c

    .line 101
    .line 102
    iget-object v13, v12, Lrdq;->a:Lrds;

    .line 103
    .line 104
    const/16 p0, 0x0

    .line 105
    .line 106
    sget-object v7, Lrds;->a:Lrds;

    .line 107
    .line 108
    if-ne v13, v7, :cond_2

    .line 109
    .line 110
    const-string v16, "COUNT(*)"

    .line 111
    .line 112
    move-object/from16 v4, v16

    .line 113
    .line 114
    goto :goto_2

    .line 115
    :cond_2
    invoke-virtual {v13}, Lrds;->name()Ljava/lang/String;

    .line 116
    .line 117
    .line 118
    move-result-object v10

    .line 119
    iget-object v4, v12, Lrdq;->b:Ljava/lang/String;

    .line 120
    .line 121
    new-instance v15, Ljava/lang/StringBuilder;

    .line 122
    .line 123
    invoke-direct {v15}, Ljava/lang/StringBuilder;-><init>()V

    .line 124
    .line 125
    .line 126
    invoke-virtual {v15, v10}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 127
    .line 128
    .line 129
    const/16 v10, 0x28

    .line 130
    .line 131
    invoke-virtual {v15, v10}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 132
    .line 133
    .line 134
    invoke-virtual {v15, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 135
    .line 136
    .line 137
    const/16 v4, 0x29

    .line 138
    .line 139
    invoke-virtual {v15, v4}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 140
    .line 141
    .line 142
    invoke-virtual {v15}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 143
    .line 144
    .line 145
    move-result-object v4

    .line 146
    :goto_2
    invoke-static {v14}, Lrdn;->d(Ljava/lang/String;)Ljava/lang/String;

    .line 147
    .line 148
    .line 149
    move-result-object v10

    .line 150
    new-instance v15, Ljava/lang/StringBuilder;

    .line 151
    .line 152
    invoke-direct {v15}, Ljava/lang/StringBuilder;-><init>()V

    .line 153
    .line 154
    .line 155
    invoke-virtual {v15, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 156
    .line 157
    .line 158
    const-string v4, " AS "

    .line 159
    .line 160
    invoke-virtual {v15, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 161
    .line 162
    .line 163
    invoke-virtual {v15, v10}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 164
    .line 165
    .line 166
    invoke-virtual {v15}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 167
    .line 168
    .line 169
    move-result-object v4

    .line 170
    invoke-interface {v2, v4}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 171
    .line 172
    .line 173
    if-ne v13, v7, :cond_3

    .line 174
    .line 175
    sget-object v4, Laayc;->c:Laayc;

    .line 176
    .line 177
    goto/16 :goto_6

    .line 178
    .line 179
    :cond_3
    iget-object v4, v12, Lrdq;->b:Ljava/lang/String;

    .line 180
    .line 181
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 182
    .line 183
    .line 184
    move-result-object v4

    .line 185
    check-cast v4, Ljava/lang/String;

    .line 186
    .line 187
    invoke-virtual {v1, v4}, Lrdn;->c(Ljava/lang/String;)Laayc;

    .line 188
    .line 189
    .line 190
    move-result-object v7

    .line 191
    sget-object v10, Laayc;->b:Laayc;

    .line 192
    .line 193
    if-eq v7, v10, :cond_4

    .line 194
    .line 195
    sget-object v10, Laayc;->c:Laayc;

    .line 196
    .line 197
    if-eq v7, v10, :cond_4

    .line 198
    .line 199
    sget-object v10, Laayc;->d:Laayc;

    .line 200
    .line 201
    if-eq v7, v10, :cond_4

    .line 202
    .line 203
    sget-object v10, Laayc;->e:Laayc;

    .line 204
    .line 205
    if-eq v7, v10, :cond_4

    .line 206
    .line 207
    move/from16 v10, p0

    .line 208
    .line 209
    goto :goto_3

    .line 210
    :cond_4
    move v10, v11

    .line 211
    :goto_3
    invoke-virtual {v13}, Lrds;->ordinal()I

    .line 212
    .line 213
    .line 214
    move-result v15

    .line 215
    move-object/from16 v18, v4

    .line 216
    .line 217
    const/4 v4, 0x3

    .line 218
    move/from16 v19, v11

    .line 219
    .line 220
    if-eqz v15, :cond_8

    .line 221
    .line 222
    if-eq v15, v11, :cond_6

    .line 223
    .line 224
    const/4 v11, 0x2

    .line 225
    if-eq v15, v11, :cond_5

    .line 226
    .line 227
    if-eq v15, v4, :cond_5

    .line 228
    .line 229
    const/4 v11, 0x4

    .line 230
    if-eq v15, v11, :cond_6

    .line 231
    .line 232
    new-instance v0, Ljava/lang/RuntimeException;

    .line 233
    .line 234
    const/4 v1, 0x0

    .line 235
    invoke-direct {v0, v1, v1}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 236
    .line 237
    .line 238
    throw v0

    .line 239
    :cond_5
    if-nez v10, :cond_8

    .line 240
    .line 241
    sget-object v10, Laayc;->g:Laayc;

    .line 242
    .line 243
    if-ne v7, v10, :cond_7

    .line 244
    .line 245
    goto :goto_4

    .line 246
    :cond_6
    if-eqz v10, :cond_7

    .line 247
    .line 248
    :goto_4
    goto :goto_5

    .line 249
    :cond_7
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 250
    .line 251
    iget-object v2, v12, Lrdq;->a:Lrds;

    .line 252
    .line 253
    iget-object v1, v1, Lrdn;->c:Ljava/lang/String;

    .line 254
    .line 255
    const/4 v11, 0x4

    .line 256
    new-array v3, v11, [Ljava/lang/Object;

    .line 257
    .line 258
    aput-object v2, v3, p0

    .line 259
    .line 260
    aput-object v18, v3, v19

    .line 261
    .line 262
    const/4 v11, 0x2

    .line 263
    aput-object v7, v3, v11

    .line 264
    .line 265
    aput-object v1, v3, v4

    .line 266
    .line 267
    const-string v1, "Function %s doesn\'t support field %s with type %s in the table %s"

    .line 268
    .line 269
    invoke-static {v1, v3}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 270
    .line 271
    .line 272
    move-result-object v1

    .line 273
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 274
    .line 275
    .line 276
    throw v0

    .line 277
    :cond_8
    :goto_5
    const/4 v11, 0x2

    .line 278
    invoke-virtual {v13}, Lrds;->ordinal()I

    .line 279
    .line 280
    .line 281
    move-result v10

    .line 282
    if-eqz v10, :cond_b

    .line 283
    .line 284
    move/from16 v12, v19

    .line 285
    .line 286
    if-eq v10, v12, :cond_a

    .line 287
    .line 288
    if-eq v10, v11, :cond_9

    .line 289
    .line 290
    if-eq v10, v4, :cond_9

    .line 291
    .line 292
    const/4 v11, 0x4

    .line 293
    if-eq v10, v11, :cond_a

    .line 294
    .line 295
    new-instance v0, Ljava/lang/RuntimeException;

    .line 296
    .line 297
    const/4 v1, 0x0

    .line 298
    invoke-direct {v0, v1, v1}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 299
    .line 300
    .line 301
    throw v0

    .line 302
    :cond_9
    move-object v4, v7

    .line 303
    goto :goto_6

    .line 304
    :cond_a
    sget-object v4, Laayc;->e:Laayc;

    .line 305
    .line 306
    goto :goto_6

    .line 307
    :cond_b
    sget-object v4, Laayc;->c:Laayc;

    .line 308
    .line 309
    :goto_6
    invoke-virtual {v3, v14, v4}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 310
    .line 311
    .line 312
    add-int/lit8 v9, v9, 0x1

    .line 313
    .line 314
    goto/16 :goto_1

    .line 315
    .line 316
    :cond_c
    const/16 p0, 0x0

    .line 317
    .line 318
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 319
    .line 320
    iget-object v2, v12, Lrdq;->c:Ljava/lang/String;

    .line 321
    .line 322
    iget-object v1, v1, Lrdn;->c:Ljava/lang/String;

    .line 323
    .line 324
    const/4 v11, 0x2

    .line 325
    new-array v3, v11, [Ljava/lang/Object;

    .line 326
    .line 327
    aput-object v2, v3, p0

    .line 328
    .line 329
    const/4 v12, 0x1

    .line 330
    aput-object v1, v3, v12

    .line 331
    .line 332
    const-string v1, "Alias %s is the name of a column in the table %s"

    .line 333
    .line 334
    invoke-static {v1, v3}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 335
    .line 336
    .line 337
    move-result-object v1

    .line 338
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 339
    .line 340
    .line 341
    throw v0

    .line 342
    :cond_d
    move v12, v11

    .line 343
    const/16 p0, 0x0

    .line 344
    .line 345
    invoke-virtual {v3, v12}, Lwza;->f(Z)Lwze;

    .line 346
    .line 347
    .line 348
    move-result-object v3

    .line 349
    invoke-virtual {v3}, Lwze;->js()Lxaf;

    .line 350
    .line 351
    .line 352
    move-result-object v3

    .line 353
    invoke-virtual {v3}, Lwyn;->g()Lwyx;

    .line 354
    .line 355
    .line 356
    move-result-object v3

    .line 357
    new-instance v4, Ljava/util/ArrayList;

    .line 358
    .line 359
    invoke-direct {v4}, Ljava/util/ArrayList;-><init>()V

    .line 360
    .line 361
    .line 362
    iget-object v6, v0, Lrdu;->e:Lwyx;

    .line 363
    .line 364
    invoke-interface {v6}, Ljava/util/List;->size()I

    .line 365
    .line 366
    .line 367
    move-result v7

    .line 368
    move/from16 v8, p0

    .line 369
    .line 370
    :goto_7
    if-ge v8, v7, :cond_e

    .line 371
    .line 372
    invoke-interface {v6, v8}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 373
    .line 374
    .line 375
    move-result-object v9

    .line 376
    check-cast v9, Lrdt;

    .line 377
    .line 378
    iget-object v9, v9, Lrdt;->a:Ljava/lang/String;

    .line 379
    .line 380
    invoke-static {v9}, Lrdn;->d(Ljava/lang/String;)Ljava/lang/String;

    .line 381
    .line 382
    .line 383
    move-result-object v9

    .line 384
    const-string v10, " DESC"

    .line 385
    .line 386
    invoke-virtual {v9, v10}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 387
    .line 388
    .line 389
    move-result-object v9

    .line 390
    invoke-interface {v4, v9}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 391
    .line 392
    .line 393
    add-int/lit8 v8, v8, 0x1

    .line 394
    .line 395
    goto :goto_7

    .line 396
    :cond_e
    iget-object v6, v0, Lrdu;->d:Lrea;

    .line 397
    .line 398
    iget-object v7, v1, Lrdn;->e:Landroid/database/sqlite/SQLiteDatabase;

    .line 399
    .line 400
    iget-object v1, v1, Lrdn;->c:Ljava/lang/String;

    .line 401
    .line 402
    move/from16 v8, p0

    .line 403
    .line 404
    new-array v9, v8, [Ljava/lang/String;

    .line 405
    .line 406
    invoke-interface {v2, v9}, Ljava/util/List;->toArray([Ljava/lang/Object;)[Ljava/lang/Object;

    .line 407
    .line 408
    .line 409
    move-result-object v2

    .line 410
    move-object/from16 v20, v2

    .line 411
    .line 412
    check-cast v20, [Ljava/lang/String;

    .line 413
    .line 414
    invoke-virtual {v5}, Lwyx;->isEmpty()Z

    .line 415
    .line 416
    .line 417
    move-result v2

    .line 418
    const-string v9, ", "

    .line 419
    .line 420
    if-eqz v2, :cond_f

    .line 421
    .line 422
    const/16 v23, 0x0

    .line 423
    .line 424
    goto :goto_8

    .line 425
    :cond_f
    invoke-static {v9, v5}, Landroid/text/TextUtils;->join(Ljava/lang/CharSequence;Ljava/lang/Iterable;)Ljava/lang/String;

    .line 426
    .line 427
    .line 428
    move-result-object v2

    .line 429
    move-object/from16 v23, v2

    .line 430
    .line 431
    :goto_8
    invoke-interface {v4}, Ljava/util/List;->isEmpty()Z

    .line 432
    .line 433
    .line 434
    move-result v2

    .line 435
    if-eqz v2, :cond_10

    .line 436
    .line 437
    const/16 v25, 0x0

    .line 438
    .line 439
    goto :goto_9

    .line 440
    :cond_10
    invoke-static {v9, v4}, Landroid/text/TextUtils;->join(Ljava/lang/CharSequence;Ljava/lang/Iterable;)Ljava/lang/String;

    .line 441
    .line 442
    .line 443
    move-result-object v2

    .line 444
    move-object/from16 v25, v2

    .line 445
    .line 446
    :goto_9
    iget v0, v0, Lrdu;->f:I

    .line 447
    .line 448
    const/4 v2, -0x1

    .line 449
    if-ne v0, v2, :cond_11

    .line 450
    .line 451
    const/16 v26, 0x0

    .line 452
    .line 453
    goto :goto_a

    .line 454
    :cond_11
    invoke-static {v0}, Ljava/lang/String;->valueOf(I)Ljava/lang/String;

    .line 455
    .line 456
    .line 457
    move-result-object v0

    .line 458
    move-object/from16 v26, v0

    .line 459
    .line 460
    :goto_a
    iget-object v0, v6, Lrea;->e:[Ljava/lang/String;

    .line 461
    .line 462
    iget-object v2, v6, Lrea;->d:Ljava/lang/String;

    .line 463
    .line 464
    const/16 v24, 0x0

    .line 465
    .line 466
    const/16 v18, 0x0

    .line 467
    .line 468
    move-object/from16 v22, v0

    .line 469
    .line 470
    move-object/from16 v19, v1

    .line 471
    .line 472
    move-object/from16 v21, v2

    .line 473
    .line 474
    move-object/from16 v17, v7

    .line 475
    .line 476
    invoke-virtual/range {v17 .. v26}, Landroid/database/sqlite/SQLiteDatabase;->query(ZLjava/lang/String;[Ljava/lang/String;Ljava/lang/String;[Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Landroid/database/Cursor;

    .line 477
    .line 478
    .line 479
    move-result-object v1

    .line 480
    :try_start_0
    new-instance v0, Lwys;

    .line 481
    .line 482
    const/4 v11, 0x4

    .line 483
    invoke-direct {v0, v11}, Lwym;-><init>(I)V

    .line 484
    .line 485
    .line 486
    :goto_b
    invoke-interface {v1}, Landroid/database/Cursor;->moveToNext()Z

    .line 487
    .line 488
    .line 489
    move-result v2

    .line 490
    if-eqz v2, :cond_15

    .line 491
    .line 492
    new-instance v2, Llut;

    .line 493
    .line 494
    const/4 v4, 0x0

    .line 495
    invoke-direct {v2, v4}, Llut;-><init>([B)V

    .line 496
    .line 497
    .line 498
    move v5, v8

    .line 499
    :goto_c
    invoke-virtual {v3}, Lwyx;->size()I

    .line 500
    .line 501
    .line 502
    move-result v6

    .line 503
    if-ge v5, v6, :cond_14

    .line 504
    .line 505
    invoke-interface {v1, v5}, Landroid/database/Cursor;->isNull(I)Z

    .line 506
    .line 507
    .line 508
    move-result v6

    .line 509
    if-nez v6, :cond_13

    .line 510
    .line 511
    invoke-virtual {v3, v5}, Lwyx;->get(I)Ljava/lang/Object;

    .line 512
    .line 513
    .line 514
    move-result-object v6

    .line 515
    check-cast v6, Ljava/util/Map$Entry;

    .line 516
    .line 517
    invoke-interface {v6}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 518
    .line 519
    .line 520
    move-result-object v6

    .line 521
    check-cast v6, Ljava/lang/String;

    .line 522
    .line 523
    sget-object v7, Laayc;->a:Laayc;

    .line 524
    .line 525
    invoke-virtual {v3, v5}, Lwyx;->get(I)Ljava/lang/Object;

    .line 526
    .line 527
    .line 528
    move-result-object v7

    .line 529
    check-cast v7, Ljava/util/Map$Entry;

    .line 530
    .line 531
    invoke-interface {v7}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 532
    .line 533
    .line 534
    move-result-object v7

    .line 535
    check-cast v7, Laayc;

    .line 536
    .line 537
    invoke-virtual {v7}, Laayc;->ordinal()I

    .line 538
    .line 539
    .line 540
    move-result v7

    .line 541
    packed-switch v7, :pswitch_data_0

    .line 542
    .line 543
    .line 544
    new-instance v0, Ljava/lang/AssertionError;

    .line 545
    .line 546
    goto :goto_f

    .line 547
    :pswitch_0
    invoke-interface {v1, v5}, Landroid/database/Cursor;->getInt(I)I

    .line 548
    .line 549
    .line 550
    move-result v7

    .line 551
    invoke-virtual {v2, v6, v7}, Llut;->B(Ljava/lang/String;I)V

    .line 552
    .line 553
    .line 554
    goto :goto_e

    .line 555
    :pswitch_1
    invoke-interface {v1, v5}, Landroid/database/Cursor;->getBlob(I)[B

    .line 556
    .line 557
    .line 558
    move-result-object v7

    .line 559
    invoke-static {v7}, Laawg;->s([B)Laawg;

    .line 560
    .line 561
    .line 562
    move-result-object v7

    .line 563
    invoke-virtual {v2, v6, v7}, Llut;->y(Ljava/lang/String;Laawg;)V

    .line 564
    .line 565
    .line 566
    goto :goto_e

    .line 567
    :pswitch_2
    invoke-interface {v1, v5}, Landroid/database/Cursor;->getString(I)Ljava/lang/String;

    .line 568
    .line 569
    .line 570
    move-result-object v7

    .line 571
    invoke-static {v7}, Lwcs;->bF(Ljava/lang/String;)Ljava/lang/String;

    .line 572
    .line 573
    .line 574
    move-result-object v7

    .line 575
    invoke-virtual {v2, v6, v7}, Llut;->D(Ljava/lang/String;Ljava/lang/String;)V

    .line 576
    .line 577
    .line 578
    goto :goto_e

    .line 579
    :pswitch_3
    invoke-interface {v1, v5}, Landroid/database/Cursor;->getInt(I)I

    .line 580
    .line 581
    .line 582
    move-result v7

    .line 583
    if-eqz v7, :cond_12

    .line 584
    .line 585
    move v7, v12

    .line 586
    goto :goto_d

    .line 587
    :cond_12
    move v7, v8

    .line 588
    :goto_d
    invoke-virtual {v2, v6, v7}, Llut;->x(Ljava/lang/String;Z)V

    .line 589
    .line 590
    .line 591
    goto :goto_e

    .line 592
    :pswitch_4
    invoke-interface {v1, v5}, Landroid/database/Cursor;->getDouble(I)D

    .line 593
    .line 594
    .line 595
    move-result-wide v9

    .line 596
    invoke-virtual {v2, v6, v9, v10}, Llut;->z(Ljava/lang/String;D)V

    .line 597
    .line 598
    .line 599
    goto :goto_e

    .line 600
    :pswitch_5
    invoke-interface {v1, v5}, Landroid/database/Cursor;->getFloat(I)F

    .line 601
    .line 602
    .line 603
    move-result v7

    .line 604
    invoke-virtual {v2, v6, v7}, Llut;->A(Ljava/lang/String;F)V

    .line 605
    .line 606
    .line 607
    goto :goto_e

    .line 608
    :pswitch_6
    invoke-interface {v1, v5}, Landroid/database/Cursor;->getLong(I)J

    .line 609
    .line 610
    .line 611
    move-result-wide v9

    .line 612
    invoke-virtual {v2, v6, v9, v10}, Llut;->C(Ljava/lang/String;J)V

    .line 613
    .line 614
    .line 615
    goto :goto_e

    .line 616
    :pswitch_7
    invoke-interface {v1, v5}, Landroid/database/Cursor;->getInt(I)I

    .line 617
    .line 618
    .line 619
    move-result v7

    .line 620
    invoke-virtual {v2, v6, v7}, Llut;->B(Ljava/lang/String;I)V

    .line 621
    .line 622
    .line 623
    :cond_13
    :goto_e
    add-int/lit8 v5, v5, 0x1

    .line 624
    .line 625
    goto :goto_c

    .line 626
    :goto_f
    invoke-virtual {v3, v5}, Lwyx;->get(I)Ljava/lang/Object;

    .line 627
    .line 628
    .line 629
    move-result-object v2

    .line 630
    check-cast v2, Ljava/util/Map$Entry;

    .line 631
    .line 632
    invoke-interface {v2}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 633
    .line 634
    .line 635
    move-result-object v2

    .line 636
    invoke-static {v2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 637
    .line 638
    .line 639
    move-result-object v2

    .line 640
    new-instance v3, Ljava/lang/StringBuilder;

    .line 641
    .line 642
    invoke-direct {v3}, Ljava/lang/StringBuilder;-><init>()V

    .line 643
    .line 644
    .line 645
    const-string v4, "Unsupported type: "

    .line 646
    .line 647
    invoke-virtual {v3, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 648
    .line 649
    .line 650
    invoke-virtual {v3, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 651
    .line 652
    .line 653
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 654
    .line 655
    .line 656
    move-result-object v2

    .line 657
    invoke-direct {v0, v2}, Ljava/lang/AssertionError;-><init>(Ljava/lang/Object;)V

    .line 658
    .line 659
    .line 660
    throw v0

    .line 661
    :cond_14
    invoke-virtual {v2}, Llut;->v()Lrdp;

    .line 662
    .line 663
    .line 664
    move-result-object v2

    .line 665
    invoke-virtual {v0, v2}, Lwys;->h(Ljava/lang/Object;)V

    .line 666
    .line 667
    .line 668
    goto/16 :goto_b

    .line 669
    .line 670
    :cond_15
    invoke-virtual {v0}, Lwys;->g()Lwyx;

    .line 671
    .line 672
    .line 673
    move-result-object v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 674
    if-eqz v1, :cond_18

    .line 675
    .line 676
    invoke-interface {v1}, Landroid/database/Cursor;->close()V

    .line 677
    .line 678
    .line 679
    goto :goto_11

    .line 680
    :catchall_0
    move-exception v0

    .line 681
    move-object v2, v0

    .line 682
    if-eqz v1, :cond_16

    .line 683
    .line 684
    :try_start_1
    invoke-interface {v1}, Landroid/database/Cursor;->close()V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 685
    .line 686
    .line 687
    goto :goto_10

    .line 688
    :catchall_1
    move-exception v0

    .line 689
    invoke-virtual {v2, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 690
    .line 691
    .line 692
    :cond_16
    :goto_10
    throw v2

    .line 693
    :cond_17
    sget-object v0, Lrdh;->a:Lxhg;

    .line 694
    .line 695
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 696
    .line 697
    .line 698
    move-result-object v0

    .line 699
    check-cast v0, Lxhd;

    .line 700
    .line 701
    const/16 v1, 0xc2

    .line 702
    .line 703
    const-string v3, "ProtoxDb.java"

    .line 704
    .line 705
    const-string v4, "com/google/android/libraries/inputmethod/protoxdb/ProtoxDb"

    .line 706
    .line 707
    const-string v5, "selectAggregates"

    .line 708
    .line 709
    invoke-interface {v0, v4, v5, v1, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 710
    .line 711
    .line 712
    move-result-object v0

    .line 713
    check-cast v0, Lxhd;

    .line 714
    .line 715
    const-string v1, "Failed to select aggregates because given table name [%s] not exists"

    .line 716
    .line 717
    invoke-interface {v0, v1, v2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 718
    .line 719
    .line 720
    sget-object v0, Lxed;->a:Lwyx;

    .line 721
    .line 722
    :cond_18
    :goto_11
    return-object v0

    .line 723
    :pswitch_data_0
    .packed-switch 0x1
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method

.method public final i(Lrdg;Lrea;Lxaf;)Lwyx;
    .locals 10

    .line 1
    iget-object p0, p0, Lscn;->a:Lsci;

    .line 2
    .line 3
    invoke-interface {p1}, Lrdg;->d()Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-interface {p0, v0, p2}, Lsci;->a(Ljava/lang/String;Lrea;)Lrdc;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    :try_start_0
    new-instance p2, Ljava/util/ArrayList;

    .line 12
    .line 13
    invoke-direct {p2}, Ljava/util/ArrayList;-><init>()V

    .line 14
    .line 15
    .line 16
    :goto_0
    invoke-interface {p0}, Lrdc;->hasNext()Z

    .line 17
    .line 18
    .line 19
    move-result v0

    .line 20
    if-eqz v0, :cond_2

    .line 21
    .line 22
    invoke-interface {p0}, Lrdc;->next()Ljava/lang/Object;

    .line 23
    .line 24
    .line 25
    move-result-object v0

    .line 26
    move-object v1, v0

    .line 27
    check-cast v1, Lrcu;

    .line 28
    .line 29
    iget-object v1, v1, Lrcu;->d:[B

    .line 30
    .line 31
    if-nez v1, :cond_1

    .line 32
    .line 33
    move-object v1, v0

    .line 34
    check-cast v1, Lrcu;

    .line 35
    .line 36
    iget-object v1, v1, Lrcu;->c:Laayi;

    .line 37
    .line 38
    if-eqz v1, :cond_0

    .line 39
    .line 40
    invoke-interface {v1}, Laayi;->j()[B

    .line 41
    .line 42
    .line 43
    move-result-object v1

    .line 44
    goto :goto_1

    .line 45
    :cond_0
    new-instance p1, Ljava/lang/IllegalArgumentException;

    .line 46
    .line 47
    const-string p2, "DataItem#protoBytes() and DataItem#message() should not be null at the same time."

    .line 48
    .line 49
    invoke-direct {p1, p2}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 50
    .line 51
    .line 52
    throw p1

    .line 53
    :cond_1
    :goto_1
    move-object v6, v1

    .line 54
    move-object v1, v0

    .line 55
    check-cast v1, Lrcu;

    .line 56
    .line 57
    iget-object v1, v1, Lrcu;->b:Lrdp;

    .line 58
    .line 59
    const-string v2, "_timestamp_"

    .line 60
    .line 61
    const-wide/16 v3, 0x0

    .line 62
    .line 63
    invoke-virtual {v1, v2, v3, v4}, Lrdp;->a(Ljava/lang/String;J)J

    .line 64
    .line 65
    .line 66
    move-result-wide v7

    .line 67
    invoke-static {v7, v8}, Lj$/time/Instant;->ofEpochMilli(J)Lj$/time/Instant;

    .line 68
    .line 69
    .line 70
    move-result-object v2

    .line 71
    const-string v5, "_session_id"

    .line 72
    .line 73
    invoke-virtual {v1, v5, v3, v4}, Lrdp;->a(Ljava/lang/String;J)J

    .line 74
    .line 75
    .line 76
    move-result-wide v3

    .line 77
    move-object v5, v1

    .line 78
    move-object v1, v2

    .line 79
    move-wide v2, v3

    .line 80
    invoke-interface {p1}, Lrdg;->c()Ljava/lang/Class;

    .line 81
    .line 82
    .line 83
    move-result-object v4

    .line 84
    move-object v7, v5

    .line 85
    invoke-interface {p1}, Lrdg;->b()Laayi;

    .line 86
    .line 87
    .line 88
    move-result-object v5

    .line 89
    new-instance v8, Llut;

    .line 90
    .line 91
    const/4 v9, 0x0

    .line 92
    invoke-direct {v8, v9}, Llut;-><init>([B)V

    .line 93
    .line 94
    .line 95
    invoke-virtual {v8, v7, p3}, Llut;->w(Lrdp;Ljava/util/Collection;)V

    .line 96
    .line 97
    .line 98
    invoke-virtual {v8}, Llut;->v()Lrdp;

    .line 99
    .line 100
    .line 101
    move-result-object v7

    .line 102
    check-cast v0, Lrcu;

    .line 103
    .line 104
    iget-object v8, v0, Lrcu;->f:Ljava/lang/String;

    .line 105
    .line 106
    invoke-static/range {v1 .. v8}, Lscw;->a(Lj$/time/Instant;JLjava/lang/Class;Laayi;[BLrdp;Ljava/lang/String;)Lscw;

    .line 107
    .line 108
    .line 109
    move-result-object v0

    .line 110
    invoke-interface {p2, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 111
    .line 112
    .line 113
    goto :goto_0

    .line 114
    :cond_2
    invoke-static {p2}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 115
    .line 116
    .line 117
    move-result-object p1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 118
    invoke-interface {p0}, Lrdc;->close()V

    .line 119
    .line 120
    .line 121
    return-object p1

    .line 122
    :catchall_0
    move-exception v0

    .line 123
    move-object p1, v0

    .line 124
    :try_start_1
    invoke-interface {p0}, Lrdc;->close()V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 125
    .line 126
    .line 127
    goto :goto_2

    .line 128
    :catchall_1
    move-exception v0

    .line 129
    move-object p0, v0

    .line 130
    invoke-virtual {p1, p0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 131
    .line 132
    .line 133
    :goto_2
    throw p1
.end method

.method public final j(Lrdg;J)Ljava/util/List;
    .locals 1

    .line 1
    invoke-virtual {p0, p1}, Lscn;->l(Lrdg;)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    sget-object p0, Lxed;->a:Lwyx;

    .line 8
    .line 9
    goto :goto_0

    .line 10
    :cond_0
    sget-object v0, Lrdz;->a:Lrdz;

    .line 11
    .line 12
    invoke-static {p2, p3}, Ljava/lang/String;->valueOf(J)Ljava/lang/String;

    .line 13
    .line 14
    .line 15
    move-result-object p2

    .line 16
    filled-new-array {p2}, [Ljava/lang/String;

    .line 17
    .line 18
    .line 19
    move-result-object p2

    .line 20
    const-string p3, "_session_id"

    .line 21
    .line 22
    invoke-static {p3, v0, p2}, Lrea;->b(Ljava/lang/String;Lrdz;[Ljava/lang/String;)Laalq;

    .line 23
    .line 24
    .line 25
    move-result-object p2

    .line 26
    const/4 p3, 0x0

    .line 27
    invoke-virtual {p2, p3}, Laalq;->j(Z)V

    .line 28
    .line 29
    .line 30
    new-instance p3, Lrea;

    .line 31
    .line 32
    invoke-direct {p3, p2}, Lrea;-><init>(Laalq;)V

    .line 33
    .line 34
    .line 35
    iget-object p2, p0, Lscn;->e:Llhc;

    .line 36
    .line 37
    invoke-virtual {p2, p1}, Llhc;->Y(Lrdg;)Lxaf;

    .line 38
    .line 39
    .line 40
    move-result-object p2

    .line 41
    invoke-virtual {p0, p1, p3, p2}, Lscn;->i(Lrdg;Lrea;Lxaf;)Lwyx;

    .line 42
    .line 43
    .line 44
    move-result-object p0

    .line 45
    :goto_0
    return-object p0
.end method

.method public final k()V
    .locals 2

    .line 1
    iget-object v0, p0, Lscn;->a:Lsci;

    .line 2
    .line 3
    check-cast v0, Lscj;

    .line 4
    .line 5
    iget-object v1, v0, Lscj;->e:Llhc;

    .line 6
    .line 7
    invoke-virtual {v1}, Llhc;->aa()V

    .line 8
    .line 9
    .line 10
    iget-object v0, v0, Lscj;->c:Lrdf;

    .line 11
    .line 12
    invoke-interface {v0}, Lrdf;->e()V

    .line 13
    .line 14
    .line 15
    iget-object p0, p0, Lscn;->c:Landroid/util/LruCache;

    .line 16
    .line 17
    invoke-virtual {p0}, Landroid/util/LruCache;->evictAll()V

    .line 18
    .line 19
    .line 20
    return-void
.end method

.method public final l(Lrdg;)Z
    .locals 4

    .line 1
    iget-object p0, p0, Lscn;->e:Llhc;

    .line 2
    .line 3
    iget-object p0, p0, Llhc;->a:Ljava/lang/Object;

    .line 4
    .line 5
    check-cast p0, Lwze;

    .line 6
    .line 7
    invoke-virtual {p0, p1}, Lwze;->containsKey(Ljava/lang/Object;)Z

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    if-eqz p0, :cond_0

    .line 12
    .line 13
    const/4 p0, 0x0

    .line 14
    goto :goto_0

    .line 15
    :cond_0
    sget-object p0, Lscn;->f:Lxhg;

    .line 16
    .line 17
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    check-cast p0, Lxhd;

    .line 22
    .line 23
    const/16 v0, 0x204

    .line 24
    .line 25
    const-string v1, "StorageAdapter.java"

    .line 26
    .line 27
    const-string v2, "com/google/android/libraries/inputmethod/trainingcache/storage/StorageAdapter"

    .line 28
    .line 29
    const-string v3, "tableNotRegistered"

    .line 30
    .line 31
    invoke-interface {p0, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    check-cast p0, Lxhd;

    .line 36
    .line 37
    invoke-interface {p1}, Lrdg;->d()Ljava/lang/String;

    .line 38
    .line 39
    .line 40
    move-result-object p1

    .line 41
    const-string v0, "Table with name %s not registered."

    .line 42
    .line 43
    invoke-interface {p0, v0, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 44
    .line 45
    .line 46
    const/4 p0, 0x1

    .line 47
    :goto_0
    return p0
.end method

.method public final m(Lrdg;Laayi;Lscd;)J
    .locals 4

    .line 1
    invoke-virtual {p0, p1}, Lscn;->l(Lrdg;)Z

    .line 2
    .line 3
    .line 4
    move-result p1

    .line 5
    const-wide/16 v0, 0x0

    .line 6
    .line 7
    if-nez p1, :cond_1

    .line 8
    .line 9
    iget-object p0, p0, Lscn;->a:Lsci;

    .line 10
    .line 11
    const-string p1, "session"

    .line 12
    .line 13
    invoke-interface {p0, p1}, Lsci;->b(Ljava/lang/String;)Lwze;

    .line 14
    .line 15
    .line 16
    move-result-object v2

    .line 17
    check-cast p2, Lznh;

    .line 18
    .line 19
    invoke-virtual {p3, p2, v2}, Lscd;->a(Lznh;Lwze;)Lrea;

    .line 20
    .line 21
    .line 22
    move-result-object p2

    .line 23
    check-cast p0, Lscj;

    .line 24
    .line 25
    invoke-virtual {p0}, Lscj;->f()V

    .line 26
    .line 27
    .line 28
    iget-object p0, p0, Lscj;->c:Lrdf;

    .line 29
    .line 30
    check-cast p0, Lrdh;

    .line 31
    .line 32
    iget-object p0, p0, Lrdh;->b:Lwze;

    .line 33
    .line 34
    invoke-virtual {p0, p1}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 35
    .line 36
    .line 37
    move-result-object p0

    .line 38
    check-cast p0, Lrdn;

    .line 39
    .line 40
    if-eqz p0, :cond_0

    .line 41
    .line 42
    iget-object p1, p2, Lrea;->d:Ljava/lang/String;

    .line 43
    .line 44
    iget-object p3, p2, Lrea;->e:[Ljava/lang/String;

    .line 45
    .line 46
    iget-object p2, p2, Lrea;->g:Ljava/lang/String;

    .line 47
    .line 48
    iget-object v0, p0, Lrdn;->e:Landroid/database/sqlite/SQLiteDatabase;

    .line 49
    .line 50
    iget-object p0, p0, Lrdn;->c:Ljava/lang/String;

    .line 51
    .line 52
    invoke-static {v0, p0, p1, p3}, Landroid/database/DatabaseUtils;->queryNumEntries(Landroid/database/sqlite/SQLiteDatabase;Ljava/lang/String;Ljava/lang/String;[Ljava/lang/String;)J

    .line 53
    .line 54
    .line 55
    move-result-wide v0

    .line 56
    if-eqz p2, :cond_1

    .line 57
    .line 58
    invoke-static {p2}, Ljava/lang/Long;->parseLong(Ljava/lang/String;)J

    .line 59
    .line 60
    .line 61
    move-result-wide p0

    .line 62
    invoke-static {v0, v1, p0, p1}, Ljava/lang/Math;->min(JJ)J

    .line 63
    .line 64
    .line 65
    move-result-wide v0

    .line 66
    goto :goto_0

    .line 67
    :cond_0
    sget-object p0, Lrdh;->a:Lxhg;

    .line 68
    .line 69
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 70
    .line 71
    .line 72
    move-result-object p0

    .line 73
    check-cast p0, Lxhd;

    .line 74
    .line 75
    const/16 p2, 0xd1

    .line 76
    .line 77
    const-string p3, "ProtoxDb.java"

    .line 78
    .line 79
    const-string v2, "com/google/android/libraries/inputmethod/protoxdb/ProtoxDb"

    .line 80
    .line 81
    const-string v3, "selectDataItemCount"

    .line 82
    .line 83
    invoke-interface {p0, v2, v3, p2, p3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 84
    .line 85
    .line 86
    move-result-object p0

    .line 87
    check-cast p0, Lxhd;

    .line 88
    .line 89
    const-string p2, "Failed to select data item count because given table name [%s] not exists"

    .line 90
    .line 91
    invoke-interface {p0, p2, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 92
    .line 93
    .line 94
    :cond_1
    :goto_0
    return-wide v0
.end method

.method public final n(Lrdg;Laayi;Lscd;)Lscx;
    .locals 2

    .line 1
    invoke-virtual {p0, p1}, Lscn;->l(Lrdg;)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    new-instance p0, Lsch;

    .line 8
    .line 9
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 10
    .line 11
    .line 12
    goto :goto_0

    .line 13
    :cond_0
    iget-object v0, p0, Lscn;->a:Lsci;

    .line 14
    .line 15
    invoke-interface {p1}, Lrdg;->d()Ljava/lang/String;

    .line 16
    .line 17
    .line 18
    move-result-object v1

    .line 19
    invoke-interface {v0, v1}, Lsci;->b(Ljava/lang/String;)Lwze;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    check-cast p2, Lznh;

    .line 24
    .line 25
    invoke-virtual {p3, p2, v0}, Lscd;->a(Lznh;Lwze;)Lrea;

    .line 26
    .line 27
    .line 28
    move-result-object p2

    .line 29
    invoke-direct {p0, p1, p2}, Lscn;->p(Lrdg;Lrea;)Lscx;

    .line 30
    .line 31
    .line 32
    move-result-object p0

    .line 33
    :goto_0
    return-object p0
.end method

.method public final o(Lrdg;I)Lscw;
    .locals 14

    .line 1
    invoke-virtual/range {p0 .. p1}, Lscn;->l(Lrdg;)Z

    .line 2
    .line 3
    .line 4
    move-result v2

    .line 5
    const/4 v3, 0x0

    .line 6
    if-nez v2, :cond_1

    .line 7
    .line 8
    iget-object v2, p0, Lscn;->e:Llhc;

    .line 9
    .line 10
    iget-object v4, v2, Llhc;->a:Ljava/lang/Object;

    .line 11
    .line 12
    check-cast v4, Lwze;

    .line 13
    .line 14
    invoke-virtual {v4, p1}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 15
    .line 16
    .line 17
    move-result-object v4

    .line 18
    check-cast v4, Lrdm;

    .line 19
    .line 20
    if-eqz v4, :cond_2

    .line 21
    .line 22
    iget-object v4, v4, Lrdm;->d:Ljava/lang/String;

    .line 23
    .line 24
    const-string v5, "_hash_"

    .line 25
    .line 26
    invoke-static {v4, v5}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 27
    .line 28
    .line 29
    move-result v4

    .line 30
    if-eqz v4, :cond_2

    .line 31
    .line 32
    invoke-interface {p1}, Lrdg;->d()Ljava/lang/String;

    .line 33
    .line 34
    .line 35
    move-result-object v4

    .line 36
    const/4 v6, 0x2

    .line 37
    new-array v6, v6, [Ljava/lang/Object;

    .line 38
    .line 39
    const/4 v7, 0x0

    .line 40
    aput-object v4, v6, v7

    .line 41
    .line 42
    invoke-static {}, Ljava/util/Locale;->getDefault()Ljava/util/Locale;

    .line 43
    .line 44
    .line 45
    move-result-object v4

    .line 46
    invoke-static/range {p2 .. p2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 47
    .line 48
    .line 49
    move-result-object v8

    .line 50
    const/4 v9, 0x1

    .line 51
    aput-object v8, v6, v9

    .line 52
    .line 53
    const-string v8, "%s-%d"

    .line 54
    .line 55
    invoke-static {v4, v8, v6}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 56
    .line 57
    .line 58
    move-result-object v4

    .line 59
    iget-object v6, p0, Lscn;->c:Landroid/util/LruCache;

    .line 60
    .line 61
    invoke-virtual {v6, v4}, Landroid/util/LruCache;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 62
    .line 63
    .line 64
    move-result-object v8

    .line 65
    check-cast v8, Lscl;

    .line 66
    .line 67
    if-nez v8, :cond_0

    .line 68
    .line 69
    sget-object v8, Lrdz;->a:Lrdz;

    .line 70
    .line 71
    invoke-static/range {p2 .. p2}, Ljava/lang/String;->valueOf(I)Ljava/lang/String;

    .line 72
    .line 73
    .line 74
    move-result-object v10

    .line 75
    filled-new-array {v10}, [Ljava/lang/String;

    .line 76
    .line 77
    .line 78
    move-result-object v10

    .line 79
    invoke-static {v5, v8, v10}, Lrea;->b(Ljava/lang/String;Lrdz;[Ljava/lang/String;)Laalq;

    .line 80
    .line 81
    .line 82
    move-result-object v5

    .line 83
    invoke-virtual {v5, v7}, Laalq;->j(Z)V

    .line 84
    .line 85
    .line 86
    invoke-virtual {v5, v9}, Laalq;->i(I)V

    .line 87
    .line 88
    .line 89
    new-instance v7, Lrea;

    .line 90
    .line 91
    invoke-direct {v7, v5}, Lrea;-><init>(Laalq;)V

    .line 92
    .line 93
    .line 94
    invoke-virtual {v2, p1}, Llhc;->Y(Lrdg;)Lxaf;

    .line 95
    .line 96
    .line 97
    move-result-object v2

    .line 98
    invoke-virtual {p0, p1, v7, v2}, Lscn;->i(Lrdg;Lrea;Lxaf;)Lwyx;

    .line 99
    .line 100
    .line 101
    move-result-object v0

    .line 102
    invoke-static {v0, v3}, Lwcs;->ay(Ljava/lang/Iterable;Ljava/lang/Object;)Ljava/lang/Object;

    .line 103
    .line 104
    .line 105
    move-result-object v0

    .line 106
    check-cast v0, Lscw;

    .line 107
    .line 108
    if-eqz v0, :cond_1

    .line 109
    .line 110
    iget-object v13, v0, Lscw;->e:Ljava/lang/String;

    .line 111
    .line 112
    iget-object v12, v0, Lscw;->d:Lrdp;

    .line 113
    .line 114
    iget-object v11, v0, Lscw;->c:[B

    .line 115
    .line 116
    iget-wide v9, v0, Lscw;->b:J

    .line 117
    .line 118
    new-instance v7, Lscl;

    .line 119
    .line 120
    iget-object v8, v0, Lscw;->a:Lj$/time/Instant;

    .line 121
    .line 122
    invoke-direct/range {v7 .. v13}, Lscl;-><init>(Lj$/time/Instant;J[BLrdp;Ljava/lang/String;)V

    .line 123
    .line 124
    .line 125
    invoke-virtual {v6, v4, v7}, Landroid/util/LruCache;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 126
    .line 127
    .line 128
    move-object v3, v0

    .line 129
    goto :goto_0

    .line 130
    :cond_0
    invoke-interface {p1}, Lrdg;->c()Ljava/lang/Class;

    .line 131
    .line 132
    .line 133
    move-result-object v3

    .line 134
    invoke-interface {p1}, Lrdg;->b()Laayi;

    .line 135
    .line 136
    .line 137
    move-result-object v4

    .line 138
    iget-object v7, v8, Lscl;->e:Ljava/lang/String;

    .line 139
    .line 140
    iget-object v6, v8, Lscl;->d:Lrdp;

    .line 141
    .line 142
    iget-object v5, v8, Lscl;->c:[B

    .line 143
    .line 144
    iget-wide v1, v8, Lscl;->b:J

    .line 145
    .line 146
    iget-object v0, v8, Lscl;->a:Lj$/time/Instant;

    .line 147
    .line 148
    invoke-static/range {v0 .. v7}, Lscw;->a(Lj$/time/Instant;JLjava/lang/Class;Laayi;[BLrdp;Ljava/lang/String;)Lscw;

    .line 149
    .line 150
    .line 151
    move-result-object v3

    .line 152
    :cond_1
    :goto_0
    return-object v3

    .line 153
    :cond_2
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 154
    .line 155
    const-string v1, "Data type to be queried is not set unique on hash."

    .line 156
    .line 157
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 158
    .line 159
    .line 160
    throw v0
.end method
