.class public final Losv;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lotg;


# static fields
.field public static final a:Lxhg;

.field public static final b:Locc;


# instance fields
.field public final c:F

.field public final d:I

.field public final e:Lepa;

.field public final f:Ljava/util/concurrent/Executor;

.field public final g:Lqhw;

.field final h:Ljava/util/Map;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/genai/GenAiPrivateInferenceAiCoreHandler"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Losv;->a:Lxhg;

    .line 8
    .line 9
    new-instance v0, Locc;

    .line 10
    .line 11
    const-string v1, "PrivateInferenceAiCoreHandler"

    .line 12
    .line 13
    invoke-direct {v0, v1}, Locc;-><init>(Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    sput-object v0, Losv;->b:Locc;

    .line 17
    .line 18
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lqhw;)V
    .locals 4

    .line 1
    invoke-static {p1}, Lepf;->a(Landroid/content/Context;)Lepc;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    sget-object v0, Losl;->r:Lomh;

    .line 6
    .line 7
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    check-cast v0, Ljava/lang/Long;

    .line 12
    .line 13
    invoke-virtual {v0}, Ljava/lang/Long;->longValue()J

    .line 14
    .line 15
    .line 16
    move-result-wide v0

    .line 17
    const-wide/16 v2, 0x0

    .line 18
    .line 19
    cmp-long v2, v0, v2

    .line 20
    .line 21
    if-lez v2, :cond_0

    .line 22
    .line 23
    invoke-static {v0, v1}, Lj$/time/Duration;->ofSeconds(J)Lj$/time/Duration;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    invoke-virtual {p1, v0}, Lepc;->b(Lj$/time/Duration;)V

    .line 28
    .line 29
    .line 30
    :cond_0
    invoke-virtual {p1}, Lepc;->a()Lepf;

    .line 31
    .line 32
    .line 33
    move-result-object p1

    .line 34
    new-instance v0, Leqb;

    .line 35
    .line 36
    invoke-direct {v0, p1}, Leqb;-><init>(Lepf;)V

    .line 37
    .line 38
    .line 39
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 40
    .line 41
    .line 42
    move-result-object p1

    .line 43
    iget-object p1, p1, Lnqa;->c:Lycf;

    .line 44
    .line 45
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 46
    .line 47
    .line 48
    sget-object v1, Loum;->u:Lomh;

    .line 49
    .line 50
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 51
    .line 52
    .line 53
    move-result-object v1

    .line 54
    check-cast v1, Ljava/lang/Double;

    .line 55
    .line 56
    invoke-virtual {v1}, Ljava/lang/Double;->floatValue()F

    .line 57
    .line 58
    .line 59
    move-result v1

    .line 60
    iput v1, p0, Losv;->c:F

    .line 61
    .line 62
    sget-object v1, Loum;->v:Lomh;

    .line 63
    .line 64
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 65
    .line 66
    .line 67
    move-result-object v1

    .line 68
    check-cast v1, Ljava/lang/Long;

    .line 69
    .line 70
    invoke-virtual {v1}, Ljava/lang/Long;->intValue()I

    .line 71
    .line 72
    .line 73
    move-result v1

    .line 74
    iput v1, p0, Losv;->d:I

    .line 75
    .line 76
    new-instance v1, Lj$/util/concurrent/ConcurrentHashMap;

    .line 77
    .line 78
    invoke-direct {v1}, Lj$/util/concurrent/ConcurrentHashMap;-><init>()V

    .line 79
    .line 80
    .line 81
    iput-object v1, p0, Losv;->h:Ljava/util/Map;

    .line 82
    .line 83
    iput-object v0, p0, Losv;->e:Lepa;

    .line 84
    .line 85
    iput-object p1, p0, Losv;->f:Ljava/util/concurrent/Executor;

    .line 86
    .line 87
    iput-object p2, p0, Losv;->g:Lqhw;

    .line 88
    .line 89
    return-void
.end method

.method public static h(Lovw;)Lwyx;
    .locals 1

    .line 1
    invoke-static {}, Lovv;->r()Lovt;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {v0, p0}, Lovt;->c(Lovw;)V

    .line 6
    .line 7
    .line 8
    sget-object p0, Lovr;->e:Lovr;

    .line 9
    .line 10
    invoke-virtual {v0, p0}, Lovt;->b(Lovr;)V

    .line 11
    .line 12
    .line 13
    invoke-virtual {v0}, Lovt;->a()Lovv;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    invoke-static {p0}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    return-object p0
.end method

.method public static k(I)I
    .locals 0

    .line 1
    add-int/lit8 p0, p0, -0x1

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    const/4 p0, 0x0

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    const/4 p0, 0x2

    .line 8
    :goto_0
    return p0
.end method

.method private static l(Ljava/lang/String;I)Landroid/util/Pair;
    .locals 1

    .line 1
    new-instance v0, Landroid/util/Pair;

    .line 2
    .line 3
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    invoke-direct {v0, p0, p1}, Landroid/util/Pair;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 8
    .line 9
    .line 10
    return-object v0
.end method

.method private final m(Ljava/lang/String;I)Lycb;
    .locals 4

    .line 1
    iget-object v0, p0, Losv;->h:Ljava/util/Map;

    .line 2
    .line 3
    invoke-static {p1, p2}, Losv;->l(Ljava/lang/String;I)Landroid/util/Pair;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    invoke-interface {v0, v1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object v2

    .line 11
    check-cast v2, Lycb;

    .line 12
    .line 13
    if-eqz v2, :cond_0

    .line 14
    .line 15
    invoke-static {p1, p2}, Losv;->l(Ljava/lang/String;I)Landroid/util/Pair;

    .line 16
    .line 17
    .line 18
    move-result-object v3

    .line 19
    invoke-interface {v0, v3}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    check-cast v0, Lycb;

    .line 24
    .line 25
    if-eqz v0, :cond_1

    .line 26
    .line 27
    invoke-interface {v0}, Lycb;->isDone()Z

    .line 28
    .line 29
    .line 30
    move-result v3

    .line 31
    if-eqz v3, :cond_1

    .line 32
    .line 33
    :try_start_0
    invoke-static {v0}, Lxku;->as(Ljava/util/concurrent/Future;)Ljava/lang/Object;
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 34
    .line 35
    .line 36
    goto :goto_0

    .line 37
    :catch_0
    :cond_0
    invoke-direct {p0, p1, p2}, Losv;->n(Ljava/lang/String;I)V

    .line 38
    .line 39
    .line 40
    iget-object p0, p0, Losv;->h:Ljava/util/Map;

    .line 41
    .line 42
    invoke-interface {p0, v1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 43
    .line 44
    .line 45
    move-result-object p0

    .line 46
    move-object v2, p0

    .line 47
    check-cast v2, Lycb;

    .line 48
    .line 49
    :cond_1
    :goto_0
    if-nez v2, :cond_2

    .line 50
    .line 51
    invoke-static {p1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 52
    .line 53
    .line 54
    move-result-object p0

    .line 55
    new-instance p1, Ljava/lang/IllegalStateException;

    .line 56
    .line 57
    const-string p2, "Failed to prepare session for model "

    .line 58
    .line 59
    invoke-virtual {p2, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 60
    .line 61
    .line 62
    move-result-object p0

    .line 63
    invoke-direct {p1, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 64
    .line 65
    .line 66
    invoke-static {p1}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 67
    .line 68
    .line 69
    move-result-object v2

    .line 70
    :cond_2
    return-object v2
.end method

.method private final declared-synchronized n(Ljava/lang/String;I)V
    .locals 7

    .line 1
    const-string v0, "prepareModel() - Previous session failed for model "

    .line 2
    .line 3
    monitor-enter p0

    .line 4
    :try_start_0
    iget-object v1, p0, Losv;->h:Ljava/util/Map;

    .line 5
    .line 6
    invoke-static {p1, p2}, Losv;->l(Ljava/lang/String;I)Landroid/util/Pair;

    .line 7
    .line 8
    .line 9
    move-result-object v2

    .line 10
    invoke-interface {v1, v2}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 11
    .line 12
    .line 13
    move-result-object v3

    .line 14
    check-cast v3, Lycb;

    .line 15
    .line 16
    if-eqz v3, :cond_1

    .line 17
    .line 18
    invoke-interface {v3}, Lycb;->isDone()Z

    .line 19
    .line 20
    .line 21
    move-result v4

    .line 22
    if-nez v4, :cond_0

    .line 23
    .line 24
    const-string v0, "prepareModel() - Already preparing for model "

    .line 25
    .line 26
    const-string v1, ", featureId "

    .line 27
    .line 28
    sget-object v2, Losv;->b:Locc;

    .line 29
    .line 30
    invoke-static {p2, p1, v0, v1}, Ldkc;->i(ILjava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 31
    .line 32
    .line 33
    move-result-object p1

    .line 34
    invoke-virtual {v2, p1}, Locc;->a(Ljava/lang/String;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 35
    .line 36
    .line 37
    monitor-exit p0

    .line 38
    goto :goto_0

    .line 39
    :cond_0
    :try_start_1
    invoke-static {v3}, Lxku;->as(Ljava/util/concurrent/Future;)Ljava/lang/Object;

    .line 40
    .line 41
    .line 42
    move-result-object v3

    .line 43
    check-cast v3, Leqv;

    .line 44
    .line 45
    sget-object v4, Losv;->b:Locc;

    .line 46
    .line 47
    const-string v5, "prepareModel() - Rescheduling prepare task for model "

    .line 48
    .line 49
    const-string v6, ", featureId "

    .line 50
    .line 51
    invoke-static {p2, p1, v5, v6}, Ldkc;->i(ILjava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 52
    .line 53
    .line 54
    move-result-object v5

    .line 55
    invoke-virtual {v4, v5}, Locc;->a(Ljava/lang/String;)V

    .line 56
    .line 57
    .line 58
    invoke-virtual {v3}, Leps;->a()Lycb;

    .line 59
    .line 60
    .line 61
    move-result-object v4

    .line 62
    new-instance v5, Locl;

    .line 63
    .line 64
    const/4 v6, 0x7

    .line 65
    invoke-direct {v5, v3, v6}, Locl;-><init>(Ljava/lang/Object;I)V

    .line 66
    .line 67
    .line 68
    iget-object v3, p0, Losv;->f:Ljava/util/concurrent/Executor;

    .line 69
    .line 70
    invoke-static {v4, v5, v3}, Lyab;->f(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 71
    .line 72
    .line 73
    move-result-object v3

    .line 74
    invoke-interface {v1, v2, v3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 75
    .line 76
    .line 77
    monitor-exit p0

    .line 78
    goto :goto_0

    .line 79
    :catchall_0
    move-exception v1

    .line 80
    :try_start_2
    sget-object v3, Losv;->b:Locc;

    .line 81
    .line 82
    invoke-virtual {v1}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 83
    .line 84
    .line 85
    move-result-object v1

    .line 86
    new-instance v4, Ljava/lang/StringBuilder;

    .line 87
    .line 88
    invoke-direct {v4, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 89
    .line 90
    .line 91
    invoke-virtual {v4, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 92
    .line 93
    .line 94
    const-string v0, ", featureId "

    .line 95
    .line 96
    invoke-virtual {v4, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 97
    .line 98
    .line 99
    invoke-virtual {v4, p2}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 100
    .line 101
    .line 102
    const-string v0, ": "

    .line 103
    .line 104
    invoke-virtual {v4, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 105
    .line 106
    .line 107
    invoke-virtual {v4, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 108
    .line 109
    .line 110
    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 111
    .line 112
    .line 113
    move-result-object v0

    .line 114
    invoke-virtual {v3, v0}, Locc;->a(Ljava/lang/String;)V

    .line 115
    .line 116
    .line 117
    :cond_1
    sget-object v0, Losv;->b:Locc;

    .line 118
    .line 119
    invoke-static {p2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 120
    .line 121
    .line 122
    move-result-object v1

    .line 123
    const-string v3, "prepareModel() - Recreating session for feature: %s, modelId: %s"

    .line 124
    .line 125
    invoke-virtual {v0, v3, v1, p1}, Locc;->c(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 126
    .line 127
    .line 128
    iget-object v0, p0, Losv;->e:Lepa;

    .line 129
    .line 130
    invoke-interface {v0, p2}, Lepa;->a(I)Lycb;

    .line 131
    .line 132
    .line 133
    move-result-object p2

    .line 134
    new-instance v0, Llbd;

    .line 135
    .line 136
    const/4 v1, 0x5

    .line 137
    const/4 v3, 0x0

    .line 138
    invoke-direct {v0, p0, p1, v1, v3}, Llbd;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 139
    .line 140
    .line 141
    iget-object p1, p0, Losv;->f:Ljava/util/concurrent/Executor;

    .line 142
    .line 143
    invoke-static {p2, v0, p1}, Lyab;->g(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 144
    .line 145
    .line 146
    move-result-object p1

    .line 147
    iget-object p2, p0, Losv;->h:Ljava/util/Map;

    .line 148
    .line 149
    invoke-interface {p2, v2, p1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 150
    .line 151
    .line 152
    monitor-exit p0

    .line 153
    :goto_0
    return-void

    .line 154
    :goto_1
    :try_start_3
    monitor-exit p0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 155
    throw p1

    .line 156
    :catchall_1
    move-exception p1

    .line 157
    goto :goto_1
.end method

.method private final o(Ljava/lang/String;Lovu;Lyxf;Lskw;Landroid/content/Context;Lrmc;Lwyx;Lote;)Lycb;
    .locals 9

    .line 1
    if-nez p4, :cond_0

    .line 2
    .line 3
    invoke-static {}, Lphf;->d()Lskw;

    .line 4
    .line 5
    .line 6
    move-result-object p4

    .line 7
    if-nez p4, :cond_0

    .line 8
    .line 9
    sget-object p4, Lskw;->e:Lskw;

    .line 10
    .line 11
    :cond_0
    move-object v3, p1

    .line 12
    move-object v0, p2

    .line 13
    move-object v2, p3

    .line 14
    move-object v1, p4

    .line 15
    move-object v4, p5

    .line 16
    move-object v5, p6

    .line 17
    move-object/from16 v6, p7

    .line 18
    .line 19
    invoke-static/range {v0 .. v6}, Loth;->d(Lovu;Lskw;Lyxf;Ljava/lang/String;Landroid/content/Context;Lrmc;Lwyx;)Lwyx;

    .line 20
    .line 21
    .line 22
    move-result-object p3

    .line 23
    invoke-static {p3}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 24
    .line 25
    .line 26
    move-result-object p3

    .line 27
    new-instance p4, Lnve;

    .line 28
    .line 29
    const/16 v0, 0xd

    .line 30
    .line 31
    invoke-direct {p4, v0}, Lnve;-><init>(I)V

    .line 32
    .line 33
    .line 34
    invoke-interface {p3, p4}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 35
    .line 36
    .line 37
    move-result-object p3

    .line 38
    sget-object p4, Lwwd;->a:Lj$/util/stream/Collector;

    .line 39
    .line 40
    invoke-interface {p3, p4}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 41
    .line 42
    .line 43
    move-result-object p3

    .line 44
    move-object v2, p3

    .line 45
    check-cast v2, Lwyx;

    .line 46
    .line 47
    const/4 p3, 0x7

    .line 48
    invoke-static {p5, p3}, Losl;->b(Landroid/content/Context;I)Z

    .line 49
    .line 50
    .line 51
    move-result p3

    .line 52
    if-eqz p3, :cond_1

    .line 53
    .line 54
    sget-object p3, Losl;->l:Lomh;

    .line 55
    .line 56
    invoke-interface {p3}, Lomh;->g()Ljava/lang/Object;

    .line 57
    .line 58
    .line 59
    move-result-object p3

    .line 60
    check-cast p3, Ljava/lang/String;

    .line 61
    .line 62
    sget-object v0, Losl;->m:Lomh;

    .line 63
    .line 64
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 65
    .line 66
    .line 67
    move-result-object v0

    .line 68
    check-cast v0, Ljava/lang/Long;

    .line 69
    .line 70
    invoke-virtual {v0}, Ljava/lang/Long;->intValue()I

    .line 71
    .line 72
    .line 73
    move-result v0

    .line 74
    goto :goto_0

    .line 75
    :cond_1
    const-string p3, ""

    .line 76
    .line 77
    const/16 v0, 0x2bf

    .line 78
    .line 79
    :goto_0
    move-object v3, p3

    .line 80
    move p3, v0

    .line 81
    sget-object v0, Losv;->b:Locc;

    .line 82
    .line 83
    const-string v1, "generateResponseForTextStylizationType()"

    .line 84
    .line 85
    invoke-virtual {v0, v1}, Locc;->a(Ljava/lang/String;)V

    .line 86
    .line 87
    .line 88
    invoke-direct {p0, v3, p3}, Losv;->m(Ljava/lang/String;I)Lycb;

    .line 89
    .line 90
    .line 91
    move-result-object v0

    .line 92
    invoke-static {v0}, Lybv;->v(Lycb;)Lybv;

    .line 93
    .line 94
    .line 95
    move-result-object v8

    .line 96
    new-instance v0, Ljab;

    .line 97
    .line 98
    const/4 v7, 0x2

    .line 99
    move-object v1, p0

    .line 100
    move-object v5, p1

    .line 101
    move-object/from16 v4, p8

    .line 102
    .line 103
    move-object v6, v3

    .line 104
    move-object v3, p2

    .line 105
    invoke-direct/range {v0 .. v7}, Ljab;-><init>(Losv;Lwyx;Lovu;Lote;Ljava/lang/String;Ljava/lang/String;I)V

    .line 106
    .line 107
    .line 108
    move-object v3, v6

    .line 109
    iget-object p1, p0, Losv;->f:Ljava/util/concurrent/Executor;

    .line 110
    .line 111
    invoke-virtual {v8, v0, p1}, Lybv;->x(Lyah;Ljava/util/concurrent/Executor;)Lybv;

    .line 112
    .line 113
    .line 114
    move-result-object p2

    .line 115
    new-instance v0, Lgac;

    .line 116
    .line 117
    const/4 v5, 0x5

    .line 118
    move v4, p3

    .line 119
    move-object v2, p5

    .line 120
    invoke-direct/range {v0 .. v5}, Lgac;-><init>(Losv;Landroid/content/Context;Ljava/lang/String;II)V

    .line 121
    .line 122
    .line 123
    const-class p0, Ljava/lang/Throwable;

    .line 124
    .line 125
    invoke-virtual {p2, p0, v0, p1}, Lybv;->u(Ljava/lang/Class;Lyah;Ljava/util/concurrent/Executor;)Lybv;

    .line 126
    .line 127
    .line 128
    move-result-object p0

    .line 129
    return-object p0
.end method


# virtual methods
.method public final a()Lovr;
    .locals 0

    .line 1
    sget-object p0, Lovr;->e:Lovr;

    .line 2
    .line 3
    return-object p0
.end method

.method public final b(Landroid/content/Context;)Lycb;
    .locals 2

    .line 1
    iget-object p1, p0, Losv;->e:Lepa;

    .line 2
    .line 3
    const/16 v0, 0x2bf

    .line 4
    .line 5
    invoke-interface {p1, v0}, Lepa;->a(I)Lycb;

    .line 6
    .line 7
    .line 8
    move-result-object p1

    .line 9
    invoke-static {p1}, Lybv;->v(Lycb;)Lybv;

    .line 10
    .line 11
    .line 12
    move-result-object p1

    .line 13
    new-instance v0, Losu;

    .line 14
    .line 15
    const/4 v1, 0x0

    .line 16
    invoke-direct {v0, v1}, Losu;-><init>(I)V

    .line 17
    .line 18
    .line 19
    iget-object p0, p0, Losv;->f:Ljava/util/concurrent/Executor;

    .line 20
    .line 21
    invoke-virtual {p1, v0, p0}, Lybv;->w(Lwqz;Ljava/util/concurrent/Executor;)Lybv;

    .line 22
    .line 23
    .line 24
    move-result-object p1

    .line 25
    new-instance v0, Losu;

    .line 26
    .line 27
    const/4 v1, 0x2

    .line 28
    invoke-direct {v0, v1}, Losu;-><init>(I)V

    .line 29
    .line 30
    .line 31
    const-class v1, Ljava/lang/Exception;

    .line 32
    .line 33
    invoke-virtual {p1, v1, v0, p0}, Lybv;->t(Ljava/lang/Class;Lwqz;Ljava/util/concurrent/Executor;)Lybv;

    .line 34
    .line 35
    .line 36
    move-result-object p0

    .line 37
    return-object p0
.end method

.method public final c(Landroid/content/Context;Lwyx;Landroid/view/inputmethod/EditorInfo;Lotd;)Lycb;
    .locals 6

    .line 1
    const/4 v5, 0x0

    .line 2
    move-object v0, p0

    .line 3
    move-object v1, p1

    .line 4
    move-object v2, p2

    .line 5
    move-object v3, p3

    .line 6
    move-object v4, p4

    .line 7
    invoke-virtual/range {v0 .. v5}, Losv;->d(Landroid/content/Context;Lwyx;Landroid/view/inputmethod/EditorInfo;Lotd;Lote;)Lycb;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    return-object p0
.end method

.method public final declared-synchronized close()V
    .locals 7

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    sget-object v0, Losv;->b:Locc;

    .line 3
    .line 4
    const-string v1, "close() - closing AICore client and clearing sessions"

    .line 5
    .line 6
    invoke-virtual {v0, v1}, Locc;->a(Ljava/lang/String;)V

    .line 7
    .line 8
    .line 9
    iget-object v0, p0, Losv;->h:Ljava/util/Map;

    .line 10
    .line 11
    invoke-interface {v0}, Ljava/util/Map;->values()Ljava/util/Collection;

    .line 12
    .line 13
    .line 14
    move-result-object v1

    .line 15
    invoke-interface {v1}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 16
    .line 17
    .line 18
    move-result-object v1

    .line 19
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 20
    .line 21
    .line 22
    move-result v2

    .line 23
    if-eqz v2, :cond_1

    .line 24
    .line 25
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 26
    .line 27
    .line 28
    move-result-object v2

    .line 29
    check-cast v2, Lycb;

    .line 30
    .line 31
    if-eqz v2, :cond_0

    .line 32
    .line 33
    invoke-interface {v2}, Lycb;->isDone()Z

    .line 34
    .line 35
    .line 36
    move-result v3

    .line 37
    if-nez v3, :cond_0

    .line 38
    .line 39
    const/4 v3, 0x0

    .line 40
    invoke-interface {v2, v3}, Lycb;->cancel(Z)Z

    .line 41
    .line 42
    .line 43
    :cond_0
    goto :goto_0

    .line 44
    :cond_1
    invoke-interface {v0}, Ljava/util/Map;->clear()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 45
    .line 46
    .line 47
    :try_start_1
    iget-object v0, p0, Losv;->e:Lepa;

    .line 48
    .line 49
    check-cast v0, Leqb;

    .line 50
    .line 51
    invoke-virtual {v0}, Leqb;->f()V
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_0
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 52
    .line 53
    .line 54
    monitor-exit p0

    .line 55
    goto :goto_1

    .line 56
    :catch_0
    move-exception v0

    .line 57
    move-object v6, v0

    .line 58
    :try_start_2
    sget-object v0, Losv;->a:Lxhg;

    .line 59
    .line 60
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 61
    .line 62
    .line 63
    move-result-object v0

    .line 64
    const-string v1, "Failed to close AiCore client"

    .line 65
    .line 66
    const-string v2, "com/google/android/libraries/inputmethod/genai/GenAiPrivateInferenceAiCoreHandler"

    .line 67
    .line 68
    const-string v3, "close"

    .line 69
    .line 70
    const-string v5, "GenAiPrivateInferenceAiCoreHandler.java"

    .line 71
    .line 72
    const/16 v4, 0x2cb

    .line 73
    .line 74
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 75
    .line 76
    .line 77
    monitor-exit p0

    .line 78
    :goto_1
    return-void

    .line 79
    :goto_2
    :try_start_3
    monitor-exit p0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 80
    throw v0

    .line 81
    :catchall_0
    move-exception v0

    .line 82
    goto :goto_2
.end method

.method public final d(Landroid/content/Context;Lwyx;Landroid/view/inputmethod/EditorInfo;Lotd;Lote;)Lycb;
    .locals 10

    .line 1
    if-eqz p4, :cond_0

    .line 2
    .line 3
    iget-object v0, p4, Lotd;->d:Ljava/lang/String;

    .line 4
    .line 5
    iget-object v2, p4, Lotd;->e:Ljava/lang/Integer;

    .line 6
    .line 7
    goto :goto_0

    .line 8
    :cond_0
    const/4 v0, 0x0

    .line 9
    move-object v2, v0

    .line 10
    :goto_0
    if-eqz v2, :cond_1

    .line 11
    .line 12
    invoke-virtual {v2}, Ljava/lang/Integer;->intValue()I

    .line 13
    .line 14
    .line 15
    move-result v2

    .line 16
    goto :goto_1

    .line 17
    :cond_1
    const/16 v2, 0x2bf

    .line 18
    .line 19
    :goto_1
    move v6, v2

    .line 20
    if-nez v0, :cond_2

    .line 21
    .line 22
    const-string v0, ""

    .line 23
    .line 24
    :cond_2
    move-object v7, v0

    .line 25
    sget-object v0, Losv;->b:Locc;

    .line 26
    .line 27
    const-string v2, "generateResponse() for model "

    .line 28
    .line 29
    const-string v4, ", featureId "

    .line 30
    .line 31
    invoke-static {v6, v7, v2, v4}, Ldkc;->i(ILjava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 32
    .line 33
    .line 34
    move-result-object v2

    .line 35
    invoke-virtual {v0, v2}, Locc;->a(Ljava/lang/String;)V

    .line 36
    .line 37
    .line 38
    iget-object v0, p0, Losv;->g:Lqhw;

    .line 39
    .line 40
    sget-object v2, Loss;->d:Loss;

    .line 41
    .line 42
    const/4 v4, 0x1

    .line 43
    new-array v4, v4, [Ljava/lang/Object;

    .line 44
    .line 45
    sget-object v5, Lovr;->e:Lovr;

    .line 46
    .line 47
    const/4 v8, 0x0

    .line 48
    aput-object v5, v4, v8

    .line 49
    .line 50
    invoke-interface {v0, v2, v4}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 51
    .line 52
    .line 53
    invoke-direct {p0, v7, v6}, Losv;->m(Ljava/lang/String;I)Lycb;

    .line 54
    .line 55
    .line 56
    move-result-object v2

    .line 57
    sget-object v4, Lota;->G:Lota;

    .line 58
    .line 59
    invoke-interface {v0, v4}, Lqhw;->e(Lqif;)Lqib;

    .line 60
    .line 61
    .line 62
    move-result-object v0

    .line 63
    new-instance v4, Ljap;

    .line 64
    .line 65
    const/16 v5, 0x13

    .line 66
    .line 67
    invoke-direct {v4, p0, v0, v5}, Ljap;-><init>(Losv;Lqib;I)V

    .line 68
    .line 69
    .line 70
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 71
    .line 72
    .line 73
    move-result-object v0

    .line 74
    iget-object v0, v0, Lnqa;->b:Lycf;

    .line 75
    .line 76
    invoke-static {v2, v4, v0}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 77
    .line 78
    .line 79
    invoke-static {v2}, Lybv;->v(Lycb;)Lybv;

    .line 80
    .line 81
    .line 82
    move-result-object v8

    .line 83
    new-instance v0, Lgaa;

    .line 84
    .line 85
    const/16 v5, 0x8

    .line 86
    .line 87
    move-object v1, p0

    .line 88
    move-object v2, p2

    .line 89
    move-object v3, p4

    .line 90
    move-object v4, p5

    .line 91
    invoke-direct/range {v0 .. v5}, Lgaa;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 92
    .line 93
    .line 94
    iget-object v9, p0, Losv;->f:Ljava/util/concurrent/Executor;

    .line 95
    .line 96
    invoke-virtual {v8, v0, v9}, Lybv;->x(Lyah;Ljava/util/concurrent/Executor;)Lybv;

    .line 97
    .line 98
    .line 99
    move-result-object v8

    .line 100
    new-instance v0, Lgac;

    .line 101
    .line 102
    const/4 v5, 0x6

    .line 103
    move-object v2, p1

    .line 104
    move v4, v6

    .line 105
    move-object v3, v7

    .line 106
    invoke-direct/range {v0 .. v5}, Lgac;-><init>(Losv;Landroid/content/Context;Ljava/lang/String;II)V

    .line 107
    .line 108
    .line 109
    const-class v1, Ljava/lang/Throwable;

    .line 110
    .line 111
    invoke-virtual {v8, v1, v0, v9}, Lybv;->u(Ljava/lang/Class;Lyah;Ljava/util/concurrent/Executor;)Lybv;

    .line 112
    .line 113
    .line 114
    move-result-object v0

    .line 115
    return-object v0
.end method

.method public final e(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;Landroid/view/inputmethod/EditorInfo;Lskw;Lyxf;Lrmc;Lote;)Lycb;
    .locals 0

    .line 1
    move-object p4, p5

    .line 2
    move-object p5, p1

    .line 3
    move-object p1, p2

    .line 4
    sget-object p2, Lovu;->e:Lovu;

    .line 5
    .line 6
    move-object p3, p6

    .line 7
    move-object p6, p7

    .line 8
    sget-object p7, Lxed;->a:Lwyx;

    .line 9
    .line 10
    invoke-direct/range {p0 .. p8}, Losv;->o(Ljava/lang/String;Lovu;Lyxf;Lskw;Landroid/content/Context;Lrmc;Lwyx;Lote;)Lycb;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    return-object p0
.end method

.method public final f(Ljava/lang/String;Lwyx;Landroid/view/inputmethod/EditorInfo;Lyxf;Landroid/content/Context;Lrmc;Lote;)Lycb;
    .locals 9

    .line 1
    sget-object v7, Lxed;->a:Lwyx;

    .line 2
    .line 3
    move-object v0, p0

    .line 4
    move-object v1, p1

    .line 5
    move-object v2, p2

    .line 6
    move-object v3, p3

    .line 7
    move-object v4, p4

    .line 8
    move-object v5, p5

    .line 9
    move-object v6, p6

    .line 10
    move-object/from16 v8, p7

    .line 11
    .line 12
    invoke-virtual/range {v0 .. v8}, Losv;->g(Ljava/lang/String;Lwyx;Landroid/view/inputmethod/EditorInfo;Lyxf;Landroid/content/Context;Lrmc;Lwyx;Lote;)Lycb;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    return-object p0
.end method

.method public final g(Ljava/lang/String;Lwyx;Landroid/view/inputmethod/EditorInfo;Lyxf;Landroid/content/Context;Lrmc;Lwyx;Lote;)Lycb;
    .locals 1

    .line 1
    invoke-virtual {p2}, Lwyx;->isEmpty()Z

    .line 2
    .line 3
    .line 4
    move-result p3

    .line 5
    if-nez p3, :cond_1

    .line 6
    .line 7
    move-object p3, p2

    .line 8
    check-cast p3, Lxed;

    .line 9
    .line 10
    iget p3, p3, Lxed;->d:I

    .line 11
    .line 12
    const/4 v0, 0x1

    .line 13
    if-eq p3, v0, :cond_0

    .line 14
    .line 15
    sget-object p0, Losv;->a:Lxhg;

    .line 16
    .line 17
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    check-cast p0, Lxhd;

    .line 22
    .line 23
    const/16 p1, 0x1c7

    .line 24
    .line 25
    const-string p2, "GenAiPrivateInferenceAiCoreHandler.java"

    .line 26
    .line 27
    const-string p3, "com/google/android/libraries/inputmethod/genai/GenAiPrivateInferenceAiCoreHandler"

    .line 28
    .line 29
    const-string p4, "generateResponseForTextStylization"

    .line 30
    .line 31
    invoke-interface {p0, p3, p4, p1, p2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    check-cast p0, Lxhd;

    .line 36
    .line 37
    const-string p1, "Only support one text stylization type at a time"

    .line 38
    .line 39
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 40
    .line 41
    .line 42
    sget-object p0, Lovw;->q:Lovw;

    .line 43
    .line 44
    invoke-static {p0}, Losv;->h(Lovw;)Lwyx;

    .line 45
    .line 46
    .line 47
    move-result-object p0

    .line 48
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 49
    .line 50
    .line 51
    move-result-object p0

    .line 52
    goto :goto_0

    .line 53
    :cond_0
    const/4 p3, 0x0

    .line 54
    invoke-virtual {p2, p3}, Lwyx;->get(I)Ljava/lang/Object;

    .line 55
    .line 56
    .line 57
    move-result-object p2

    .line 58
    check-cast p2, Lovu;

    .line 59
    .line 60
    move-object p3, p4

    .line 61
    const/4 p4, 0x0

    .line 62
    invoke-direct/range {p0 .. p8}, Losv;->o(Ljava/lang/String;Lovu;Lyxf;Lskw;Landroid/content/Context;Lrmc;Lwyx;Lote;)Lycb;

    .line 63
    .line 64
    .line 65
    move-result-object p0

    .line 66
    goto :goto_0

    .line 67
    :cond_1
    sget-object p0, Lxed;->a:Lwyx;

    .line 68
    .line 69
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 70
    .line 71
    .line 72
    move-result-object p0

    .line 73
    :goto_0
    return-object p0
.end method

.method public final i(Landroid/content/Context;Ljava/lang/Throwable;Ljava/lang/String;Ljava/lang/String;I)Lycb;
    .locals 3

    .line 1
    sget-object v0, Losv;->b:Locc;

    .line 2
    .line 3
    invoke-static {p2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    new-instance v2, Ljava/lang/StringBuilder;

    .line 8
    .line 9
    invoke-direct {v2}, Ljava/lang/StringBuilder;-><init>()V

    .line 10
    .line 11
    .line 12
    invoke-virtual {v2, p3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 13
    .line 14
    .line 15
    const-string p3, "failed: "

    .line 16
    .line 17
    invoke-virtual {v2, p3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 18
    .line 19
    .line 20
    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 21
    .line 22
    .line 23
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 24
    .line 25
    .line 26
    move-result-object p3

    .line 27
    invoke-virtual {v0, p3}, Locc;->a(Ljava/lang/String;)V

    .line 28
    .line 29
    .line 30
    instance-of p3, p2, Ljava/util/concurrent/TimeoutException;

    .line 31
    .line 32
    if-nez p3, :cond_8

    .line 33
    .line 34
    instance-of p3, p2, Ljava/util/concurrent/CancellationException;

    .line 35
    .line 36
    if-nez p3, :cond_8

    .line 37
    .line 38
    instance-of p3, p2, Lepg;

    .line 39
    .line 40
    sget-object v0, Lovw;->f:Lovw;

    .line 41
    .line 42
    const/4 v1, 0x0

    .line 43
    if-eqz p3, :cond_5

    .line 44
    .line 45
    check-cast p2, Lepg;

    .line 46
    .line 47
    iget p2, p2, Lepg;->b:I

    .line 48
    .line 49
    const/4 p3, 0x2

    .line 50
    if-eq p2, p3, :cond_4

    .line 51
    .line 52
    const/4 p3, 0x4

    .line 53
    if-eq p2, p3, :cond_1

    .line 54
    .line 55
    const/16 p3, 0xb

    .line 56
    .line 57
    if-eq p2, p3, :cond_1

    .line 58
    .line 59
    const/16 p1, 0x1f

    .line 60
    .line 61
    if-eq p2, p1, :cond_0

    .line 62
    .line 63
    const/4 p1, 0x7

    .line 64
    if-eq p2, p1, :cond_0

    .line 65
    .line 66
    const/16 p1, 0x8

    .line 67
    .line 68
    if-eq p2, p1, :cond_4

    .line 69
    .line 70
    const/16 p1, 0x16

    .line 71
    .line 72
    if-eq p2, p1, :cond_4

    .line 73
    .line 74
    const/16 p1, 0x17

    .line 75
    .line 76
    if-eq p2, p1, :cond_4

    .line 77
    .line 78
    sget-object p1, Lovw;->A:Lovw;

    .line 79
    .line 80
    goto :goto_0

    .line 81
    :cond_0
    sget-object p1, Lovw;->d:Lovw;

    .line 82
    .line 83
    goto :goto_0

    .line 84
    :cond_1
    sget-object p2, Losl;->t:Lomh;

    .line 85
    .line 86
    invoke-interface {p2}, Lomh;->g()Ljava/lang/Object;

    .line 87
    .line 88
    .line 89
    move-result-object p2

    .line 90
    check-cast p2, Ljava/lang/Boolean;

    .line 91
    .line 92
    invoke-virtual {p2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 93
    .line 94
    .line 95
    move-result p2

    .line 96
    if-nez p2, :cond_2

    .line 97
    .line 98
    invoke-static {p1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 99
    .line 100
    .line 101
    move-result-object p1

    .line 102
    const p2, 0x7f140ab5

    .line 103
    .line 104
    .line 105
    invoke-virtual {p1, p2, v1}, Lcgm;->x(IZ)Z

    .line 106
    .line 107
    .line 108
    move-result p1

    .line 109
    if-eqz p1, :cond_3

    .line 110
    .line 111
    :cond_2
    sget-object p1, Lotb;->a:Lj$/time/Duration;

    .line 112
    .line 113
    :cond_3
    sget-object p1, Lovw;->h:Lovw;

    .line 114
    .line 115
    goto :goto_0

    .line 116
    :cond_4
    sget-object p1, Lovw;->z:Lovw;

    .line 117
    .line 118
    goto :goto_0

    .line 119
    :cond_5
    move-object p1, v0

    .line 120
    :goto_0
    if-eq p1, v0, :cond_6

    .line 121
    .line 122
    sget-object p2, Lovw;->z:Lovw;

    .line 123
    .line 124
    if-ne p1, p2, :cond_7

    .line 125
    .line 126
    :cond_6
    iget-object p0, p0, Losv;->h:Ljava/util/Map;

    .line 127
    .line 128
    invoke-static {p4, p5}, Losv;->l(Ljava/lang/String;I)Landroid/util/Pair;

    .line 129
    .line 130
    .line 131
    move-result-object p2

    .line 132
    invoke-interface {p0, p2}, Ljava/util/Map;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 133
    .line 134
    .line 135
    move-result-object p0

    .line 136
    check-cast p0, Lycb;

    .line 137
    .line 138
    if-eqz p0, :cond_7

    .line 139
    .line 140
    invoke-interface {p0, v1}, Lycb;->cancel(Z)Z

    .line 141
    .line 142
    .line 143
    :cond_7
    invoke-static {p1}, Losv;->h(Lovw;)Lwyx;

    .line 144
    .line 145
    .line 146
    move-result-object p0

    .line 147
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 148
    .line 149
    .line 150
    move-result-object p0

    .line 151
    goto :goto_1

    .line 152
    :cond_8
    invoke-static {p2}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 153
    .line 154
    .line 155
    move-result-object p0

    .line 156
    :goto_1
    return-object p0
.end method

.method public final j()Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, "Private Inference via AICore"

    .line 2
    .line 3
    return-object p0
.end method

.method public final r()V
    .locals 2

    .line 1
    sget-object v0, Losv;->b:Locc;

    .line 2
    .line 3
    const-string v1, "onWritingToolsSessionDeactivate()"

    .line 4
    .line 5
    invoke-virtual {v0, v1}, Locc;->a(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    invoke-virtual {p0}, Losv;->close()V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public final declared-synchronized s(Landroid/content/Context;)V
    .locals 1

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    const-string p1, ""

    .line 3
    .line 4
    const/16 v0, 0x2bf

    .line 5
    .line 6
    invoke-direct {p0, p1, v0}, Losv;->n(Ljava/lang/String;I)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 7
    .line 8
    .line 9
    monitor-exit p0

    .line 10
    return-void

    .line 11
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 12
    throw p1

    .line 13
    :catchall_0
    move-exception p1

    .line 14
    goto :goto_0
.end method

.method public final v()Z
    .locals 0

    .line 1
    sget-object p0, Losl;->j:Lomh;

    .line 2
    .line 3
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Ljava/lang/Boolean;

    .line 8
    .line 9
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
    return p0
.end method
