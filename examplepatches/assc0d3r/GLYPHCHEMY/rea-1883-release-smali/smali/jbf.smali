.class public final Ljbf;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljbb;
.implements Ljwt;


# static fields
.field public static final a:Lxhg;


# instance fields
.field public final b:Lmph;

.field public final c:Lj$/util/Optional;

.field public final d:Ljava/util/Map;

.field public final e:Ljbi;

.field public volatile f:Lqrw;

.field private final g:Lycf;

.field private final h:Lqhw;

.field private final i:Lqco;

.field private volatile j:Lorm;

.field private k:Lorm;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/search/contentsuggestion/scamindex/impl/EmojiKitchenOnDeviceScamEngineImpl"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Ljbf;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Lycf;Lmph;Lqhw;Lj$/util/Optional;Ljbi;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljbe;

    .line 5
    .line 6
    invoke-direct {v0, p0}, Ljbe;-><init>(Ljbf;)V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Ljbf;->i:Lqco;

    .line 10
    .line 11
    iput-object p1, p0, Ljbf;->g:Lycf;

    .line 12
    .line 13
    iput-object p2, p0, Ljbf;->b:Lmph;

    .line 14
    .line 15
    iput-object p3, p0, Ljbf;->h:Lqhw;

    .line 16
    .line 17
    iput-object p4, p0, Ljbf;->c:Lj$/util/Optional;

    .line 18
    .line 19
    iput-object p5, p0, Ljbf;->e:Ljbi;

    .line 20
    .line 21
    new-instance p1, Lskn;

    .line 22
    .line 23
    invoke-direct {p1}, Lskn;-><init>()V

    .line 24
    .line 25
    .line 26
    sget-object p2, Ljbh;->k:Lomh;

    .line 27
    .line 28
    invoke-interface {p2}, Lomh;->g()Ljava/lang/Object;

    .line 29
    .line 30
    .line 31
    move-result-object p2

    .line 32
    check-cast p2, Ljava/lang/Long;

    .line 33
    .line 34
    invoke-virtual {p2}, Ljava/lang/Long;->intValue()I

    .line 35
    .line 36
    .line 37
    move-result p2

    .line 38
    iput p2, p1, Lskn;->a:I

    .line 39
    .line 40
    invoke-virtual {p1}, Lskn;->b()V

    .line 41
    .line 42
    .line 43
    invoke-virtual {p1}, Lskn;->c()V

    .line 44
    .line 45
    .line 46
    invoke-virtual {p1}, Lskn;->a()Lsko;

    .line 47
    .line 48
    .line 49
    move-result-object p1

    .line 50
    invoke-static {p1}, Lj$/util/DesugarCollections;->synchronizedMap(Ljava/util/Map;)Ljava/util/Map;

    .line 51
    .line 52
    .line 53
    move-result-object p1

    .line 54
    iput-object p1, p0, Ljbf;->d:Ljava/util/Map;

    .line 55
    .line 56
    return-void
.end method

.method private final declared-synchronized e()V
    .locals 2

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Ljbf;->d:Ljava/util/Map;

    .line 3
    .line 4
    invoke-interface {v0}, Ljava/util/Map;->clear()V

    .line 5
    .line 6
    .line 7
    iget-object v0, p0, Ljbf;->f:Lqrw;

    .line 8
    .line 9
    const/4 v1, 0x0

    .line 10
    if-eqz v0, :cond_0

    .line 11
    .line 12
    iget-object v0, p0, Ljbf;->f:Lqrw;

    .line 13
    .line 14
    invoke-virtual {v0}, Lqrw;->close()V

    .line 15
    .line 16
    .line 17
    iput-object v1, p0, Ljbf;->f:Lqrw;

    .line 18
    .line 19
    :cond_0
    iget-object v0, p0, Ljbf;->j:Lorm;

    .line 20
    .line 21
    invoke-static {v0}, Lory;->f(Ljava/util/concurrent/Future;)V

    .line 22
    .line 23
    .line 24
    iput-object v1, p0, Ljbf;->j:Lorm;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 25
    .line 26
    monitor-exit p0

    .line 27
    return-void

    .line 28
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 29
    throw v0

    .line 30
    :catchall_0
    move-exception v0

    .line 31
    goto :goto_0
.end method


# virtual methods
.method public final a([FIFI)Lorm;
    .locals 12

    .line 1
    iget-object v1, p0, Ljbf;->f:Lqrw;

    .line 2
    .line 3
    if-nez v1, :cond_0

    .line 4
    .line 5
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 6
    .line 7
    const-string p1, "SimilarityScorer is not ready."

    .line 8
    .line 9
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 10
    .line 11
    .line 12
    invoke-static {p0}, Lorm;->k(Ljava/lang/Throwable;)Lorm;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    goto :goto_0

    .line 17
    :cond_0
    new-instance v7, Ljwk;

    .line 18
    .line 19
    move/from16 v6, p4

    .line 20
    .line 21
    invoke-direct {v7, p1, p2, p3, v6}, Ljwm;-><init>([FIFI)V

    .line 22
    .line 23
    .line 24
    iget-object v0, p0, Ljbf;->d:Ljava/util/Map;

    .line 25
    .line 26
    invoke-interface {v0, v7}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 27
    .line 28
    .line 29
    move-result-object v0

    .line 30
    check-cast v0, Lwyx;

    .line 31
    .line 32
    iget-object v2, p0, Ljbf;->h:Lqhw;

    .line 33
    .line 34
    const/4 v3, 0x0

    .line 35
    const/4 v4, 0x1

    .line 36
    if-eqz v0, :cond_1

    .line 37
    .line 38
    sget-object p0, Lgyq;->v:Lgyq;

    .line 39
    .line 40
    new-array p1, v4, [Ljava/lang/Object;

    .line 41
    .line 42
    sget-object p2, Lgyd;->b:Lgyd;

    .line 43
    .line 44
    aput-object p2, p1, v3

    .line 45
    .line 46
    invoke-interface {v2, p0, p1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 47
    .line 48
    .line 49
    invoke-static {v0}, Lorm;->l(Ljava/lang/Object;)Lorm;

    .line 50
    .line 51
    .line 52
    move-result-object p0

    .line 53
    goto :goto_0

    .line 54
    :cond_1
    sget-object v0, Lgyq;->w:Lgyq;

    .line 55
    .line 56
    new-array v4, v4, [Ljava/lang/Object;

    .line 57
    .line 58
    sget-object v8, Lgyd;->b:Lgyd;

    .line 59
    .line 60
    aput-object v8, v4, v3

    .line 61
    .line 62
    invoke-interface {v2, v0, v4}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 63
    .line 64
    .line 65
    iget-object v0, p0, Ljbf;->b:Lmph;

    .line 66
    .line 67
    invoke-interface {v0}, Lmph;->e()Lj$/time/Instant;

    .line 68
    .line 69
    .line 70
    move-result-object v8

    .line 71
    const-string v0, "EmojiKitchenOnDeviceScamEngine.FindNearestNeighbors"

    .line 72
    .line 73
    invoke-static {v0}, Lrxk;->a(Ljava/lang/String;)I

    .line 74
    .line 75
    .line 76
    move-result v9

    .line 77
    sget-object v0, Lgyr;->ae:Lgyr;

    .line 78
    .line 79
    invoke-interface {v2, v0}, Lqhw;->e(Lqif;)Lqib;

    .line 80
    .line 81
    .line 82
    move-result-object v10

    .line 83
    sget-object v0, Ljbh;->f:Lomh;

    .line 84
    .line 85
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 86
    .line 87
    .line 88
    move-result-object v0

    .line 89
    check-cast v0, Ljava/lang/Long;

    .line 90
    .line 91
    invoke-virtual {v0}, Ljava/lang/Long;->intValue()I

    .line 92
    .line 93
    .line 94
    move-result v3

    .line 95
    invoke-virtual {v1}, Lqrw;->a()Lorm;

    .line 96
    .line 97
    .line 98
    move-result-object v11

    .line 99
    new-instance v0, Lqrt;

    .line 100
    .line 101
    move-object v2, p1

    .line 102
    move v4, p2

    .line 103
    move v5, p3

    .line 104
    invoke-direct/range {v0 .. v6}, Lqrt;-><init>(Lqrw;[FIIFI)V

    .line 105
    .line 106
    .line 107
    iget-object p1, v1, Lqrw;->c:Lycf;

    .line 108
    .line 109
    invoke-virtual {v11, v0, p1}, Lorm;->t(Lyah;Ljava/util/concurrent/Executor;)Lorm;

    .line 110
    .line 111
    .line 112
    move-result-object p1

    .line 113
    new-instance v0, Ljbc;

    .line 114
    .line 115
    move-object v2, v1

    .line 116
    move-object v3, v7

    .line 117
    move-object v6, v8

    .line 118
    move v5, v9

    .line 119
    move-object v4, v10

    .line 120
    move-object v1, p0

    .line 121
    invoke-direct/range {v0 .. v6}, Ljbc;-><init>(Ljbf;Lqrw;Ljwm;Lqib;ILj$/time/Instant;)V

    .line 122
    .line 123
    .line 124
    new-instance p0, Lezn;

    .line 125
    .line 126
    const/4 p2, 0x3

    .line 127
    invoke-direct {p0, v4, v5, p2}, Lezn;-><init>(Ljava/lang/Object;II)V

    .line 128
    .line 129
    .line 130
    sget-object p2, Lyav;->a:Lyav;

    .line 131
    .line 132
    invoke-virtual {p1, v0, p0, p2}, Lorm;->G(Ljava/util/function/Consumer;Ljava/util/function/Consumer;Ljava/util/concurrent/Executor;)V

    .line 133
    .line 134
    .line 135
    move-object p0, p1

    .line 136
    :goto_0
    return-object p0
.end method

.method public final b()Z
    .locals 1

    .line 1
    iget-object p0, p0, Ljbf;->f:Lqrw;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    iget-object v0, p0, Lqrw;->d:Lorm;

    .line 6
    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    iget-object p0, p0, Lqrw;->d:Lorm;

    .line 10
    .line 11
    invoke-virtual {p0}, Lorm;->D()Z

    .line 12
    .line 13
    .line 14
    move-result p0

    .line 15
    if-eqz p0, :cond_0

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

.method public final declared-synchronized c(Lqry;)V
    .locals 11

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    invoke-direct {p0}, Ljbf;->e()V

    .line 3
    .line 4
    .line 5
    iget-object v0, p0, Ljbf;->h:Lqhw;

    .line 6
    .line 7
    const-string v1, "EmojiKitchenOnDeviceScamEngine.Initialize"

    .line 8
    .line 9
    invoke-static {v1}, Lrxk;->a(Ljava/lang/String;)I

    .line 10
    .line 11
    .line 12
    move-result v3

    .line 13
    iget-object v8, p0, Ljbf;->b:Lmph;

    .line 14
    .line 15
    invoke-interface {v8}, Lmph;->e()Lj$/time/Instant;

    .line 16
    .line 17
    .line 18
    move-result-object v1

    .line 19
    sget-object v2, Lgyr;->ad:Lgyr;

    .line 20
    .line 21
    invoke-interface {v0, v2}, Lqhw;->e(Lqif;)Lqib;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 26
    .line 27
    .line 28
    instance-of v2, p1, Lqsa;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 29
    .line 30
    if-eqz v2, :cond_0

    .line 31
    .line 32
    :try_start_1
    move-object v5, p1

    .line 33
    check-cast v5, Lqsa;

    .line 34
    .line 35
    new-instance v4, Lqsd;

    .line 36
    .line 37
    sget-object p1, Ljbh;->d:Lomh;

    .line 38
    .line 39
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 40
    .line 41
    .line 42
    move-result-object p1

    .line 43
    check-cast p1, Ljava/lang/Boolean;

    .line 44
    .line 45
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 46
    .line 47
    .line 48
    move-result v6

    .line 49
    sget-object p1, Ljbh;->e:Lomh;

    .line 50
    .line 51
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 52
    .line 53
    .line 54
    move-result-object p1

    .line 55
    check-cast p1, Ljava/lang/Long;

    .line 56
    .line 57
    invoke-virtual {p1}, Ljava/lang/Long;->longValue()J

    .line 58
    .line 59
    .line 60
    move-result-wide v9

    .line 61
    invoke-static {v9, v10}, Lj$/time/Duration;->ofMinutes(J)Lj$/time/Duration;

    .line 62
    .line 63
    .line 64
    move-result-object v7

    .line 65
    iget-object v9, p0, Ljbf;->g:Lycf;

    .line 66
    .line 67
    invoke-direct/range {v4 .. v9}, Lqsd;-><init>(Lqsa;ZLj$/time/Duration;Lmph;Lycf;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 68
    .line 69
    .line 70
    goto :goto_0

    .line 71
    :catchall_0
    move-exception v0

    .line 72
    move-object p1, v0

    .line 73
    move-object v2, p0

    .line 74
    goto/16 :goto_1

    .line 75
    .line 76
    :cond_0
    :try_start_2
    instance-of v2, p1, Lqrq;

    .line 77
    .line 78
    if-eqz v2, :cond_1

    .line 79
    .line 80
    check-cast p1, Lqrq;

    .line 81
    .line 82
    new-instance v4, Lqrr;

    .line 83
    .line 84
    invoke-direct {v4, p1}, Lqrr;-><init>(Lqrq;)V

    .line 85
    .line 86
    .line 87
    :goto_0
    move-object v5, v4

    .line 88
    new-instance v4, Lqro;

    .line 89
    .line 90
    new-instance v6, Lqua;

    .line 91
    .line 92
    invoke-direct {v6}, Ljava/lang/Object;-><init>()V

    .line 93
    .line 94
    .line 95
    new-instance v7, Lqrz;

    .line 96
    .line 97
    sget-object p1, Ljbh;->i:Lomh;

    .line 98
    .line 99
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 100
    .line 101
    .line 102
    move-result-object p1

    .line 103
    check-cast p1, Ljava/lang/Boolean;

    .line 104
    .line 105
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 106
    .line 107
    .line 108
    move-result p1

    .line 109
    sget-object v2, Ljbh;->j:Lomh;

    .line 110
    .line 111
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    .line 112
    .line 113
    .line 114
    move-result-object v2

    .line 115
    check-cast v2, Ljava/lang/Long;

    .line 116
    .line 117
    invoke-virtual {v2}, Ljava/lang/Long;->intValue()I

    .line 118
    .line 119
    .line 120
    move-result v2

    .line 121
    sget-object v9, Ljbh;->g:Lomh;

    .line 122
    .line 123
    invoke-interface {v9}, Lomh;->g()Ljava/lang/Object;

    .line 124
    .line 125
    .line 126
    move-result-object v9

    .line 127
    check-cast v9, Ljava/lang/Boolean;

    .line 128
    .line 129
    invoke-virtual {v9}, Ljava/lang/Boolean;->booleanValue()Z

    .line 130
    .line 131
    .line 132
    move-result v9

    .line 133
    sget-object v10, Ljbh;->h:Lomh;

    .line 134
    .line 135
    invoke-interface {v10}, Lomh;->g()Ljava/lang/Object;

    .line 136
    .line 137
    .line 138
    move-result-object v10

    .line 139
    check-cast v10, Ljava/lang/Boolean;

    .line 140
    .line 141
    invoke-virtual {v10}, Ljava/lang/Boolean;->booleanValue()Z

    .line 142
    .line 143
    .line 144
    move-result v10

    .line 145
    invoke-direct {v7, p1, v2, v9, v10}, Lqrz;-><init>(ZIZZ)V

    .line 146
    .line 147
    .line 148
    iget-object v9, p0, Ljbf;->g:Lycf;

    .line 149
    .line 150
    invoke-direct/range {v4 .. v9}, Lqro;-><init>(Lqrp;Lqua;Lqrz;Lmph;Lycf;)V

    .line 151
    .line 152
    .line 153
    new-instance p1, Lqrw;

    .line 154
    .line 155
    invoke-direct {p1, v4, v8, v9}, Lqrw;-><init>(Lqro;Lmph;Lycf;)V

    .line 156
    .line 157
    .line 158
    iput-object p1, p0, Ljbf;->f:Lqrw;

    .line 159
    .line 160
    iget-object p1, p0, Ljbf;->f:Lqrw;

    .line 161
    .line 162
    invoke-virtual {p1}, Lqrw;->a()Lorm;

    .line 163
    .line 164
    .line 165
    move-result-object p1

    .line 166
    invoke-virtual {p1}, Lorm;->r()Lorm;

    .line 167
    .line 168
    .line 169
    move-result-object p1

    .line 170
    move-object v5, v1

    .line 171
    new-instance v1, Ljbd;
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 172
    .line 173
    const/4 v6, 0x0

    .line 174
    move-object v2, p0

    .line 175
    move-object v4, v0

    .line 176
    :try_start_3
    invoke-direct/range {v1 .. v6}, Ljbd;-><init>(Ljbf;ILqib;Lj$/time/Instant;I)V

    .line 177
    .line 178
    .line 179
    new-instance p0, Lezn;

    .line 180
    .line 181
    const/4 v0, 0x4

    .line 182
    invoke-direct {p0, v3, v4, v0}, Lezn;-><init>(ILqib;I)V

    .line 183
    .line 184
    .line 185
    sget-object v0, Lyav;->a:Lyav;

    .line 186
    .line 187
    invoke-virtual {p1, v1, p0, v0}, Lorm;->G(Ljava/util/function/Consumer;Ljava/util/function/Consumer;Ljava/util/concurrent/Executor;)V

    .line 188
    .line 189
    .line 190
    iput-object p1, v2, Ljbf;->j:Lorm;
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_2

    .line 191
    .line 192
    monitor-exit v2

    .line 193
    return-void

    .line 194
    :cond_1
    move-object v2, p0

    .line 195
    :try_start_4
    new-instance p0, Ljava/lang/RuntimeException;

    .line 196
    .line 197
    const/4 p1, 0x0

    .line 198
    invoke-direct {p0, p1, p1}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 199
    .line 200
    .line 201
    throw p0

    .line 202
    :catchall_1
    move-exception v0

    .line 203
    move-object v2, p0

    .line 204
    move-object p1, v0

    .line 205
    :goto_1
    monitor-exit v2
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_2

    .line 206
    throw p1

    .line 207
    :catchall_2
    move-exception v0

    .line 208
    move-object p1, v0

    .line 209
    goto :goto_1
.end method

.method public final bridge synthetic d(Ljava/lang/Object;)V
    .locals 5

    .line 1
    check-cast p1, Lqry;

    .line 2
    .line 3
    sget-object v0, Ljbf;->a:Lxhg;

    .line 4
    .line 5
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    check-cast v0, Lxhd;

    .line 10
    .line 11
    const/16 v1, 0x127

    .line 12
    .line 13
    const-string v2, "EmojiKitchenOnDeviceScamEngineImpl.java"

    .line 14
    .line 15
    const-string v3, "com/google/android/apps/inputmethod/libs/search/contentsuggestion/scamindex/impl/EmojiKitchenOnDeviceScamEngineImpl"

    .line 16
    .line 17
    const-string v4, "onIndexDataAvailable"

    .line 18
    .line 19
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    check-cast v0, Lxhd;

    .line 24
    .line 25
    const-string v1, "EmojiKitchenScamIndexData downloaded, start initializing"

    .line 26
    .line 27
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 28
    .line 29
    .line 30
    invoke-virtual {p0, p1}, Ljbf;->c(Lqry;)V

    .line 31
    .line 32
    .line 33
    return-void
.end method

.method public final synthetic dump(Landroid/util/Printer;Z)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic dump(Loby;Landroid/util/Printer;Z)V
    .locals 0

    .line 2
    return-void
.end method

.method public final gb(Landroid/content/Context;Lqkv;)V
    .locals 3

    .line 1
    const-string p1, "EmojiKitchenOnDeviceScamEngineImpl.onCreate"

    .line 2
    .line 3
    invoke-static {p1}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string p1, "EmojiKitchenOnDeviceScamEngineImpl.java"

    .line 7
    .line 8
    :try_start_0
    sget-object p2, Ljbf;->a:Lxhg;

    .line 9
    .line 10
    invoke-virtual {p2}, Lxgw;->b()Lxhu;

    .line 11
    .line 12
    .line 13
    move-result-object p2

    .line 14
    check-cast p2, Lxhd;

    .line 15
    .line 16
    const-string v0, "com/google/android/apps/inputmethod/libs/search/contentsuggestion/scamindex/impl/EmojiKitchenOnDeviceScamEngineImpl"

    .line 17
    .line 18
    const-string v1, "onCreate"

    .line 19
    .line 20
    const/16 v2, 0x10e

    .line 21
    .line 22
    invoke-interface {p2, v0, v1, v2, p1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 23
    .line 24
    .line 25
    move-result-object p1

    .line 26
    check-cast p1, Lxhd;

    .line 27
    .line 28
    const-string p2, "%s: onCreate"

    .line 29
    .line 30
    const-string v0, "EmojiKitchenOnDeviceScamEngineImpl"

    .line 31
    .line 32
    invoke-interface {p1, p2, v0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 33
    .line 34
    .line 35
    iget-object p1, p0, Ljbf;->i:Lqco;

    .line 36
    .line 37
    iget-object p2, p0, Ljbf;->g:Lycf;

    .line 38
    .line 39
    invoke-virtual {p1, p2}, Lqco;->d(Ljava/util/concurrent/Executor;)V

    .line 40
    .line 41
    .line 42
    sget-object p1, Ljbh;->l:Lomh;

    .line 43
    .line 44
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 45
    .line 46
    .line 47
    move-result-object p1

    .line 48
    check-cast p1, Ljava/lang/Long;

    .line 49
    .line 50
    invoke-virtual {p1}, Ljava/lang/Long;->longValue()J

    .line 51
    .line 52
    .line 53
    move-result-wide v0

    .line 54
    new-instance p1, Liup;

    .line 55
    .line 56
    const/16 v2, 0xa

    .line 57
    .line 58
    invoke-direct {p1, p0, v2}, Liup;-><init>(Ljava/lang/Object;I)V

    .line 59
    .line 60
    .line 61
    sget-object v2, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 62
    .line 63
    invoke-interface {p2, p1, v0, v1, v2}, Lycf;->a(Ljava/lang/Runnable;JLjava/util/concurrent/TimeUnit;)Lycd;

    .line 64
    .line 65
    .line 66
    move-result-object p1

    .line 67
    invoke-static {p1}, Lorm;->i(Lycb;)Lorm;

    .line 68
    .line 69
    .line 70
    move-result-object p1

    .line 71
    invoke-virtual {p1}, Lorm;->r()Lorm;

    .line 72
    .line 73
    .line 74
    move-result-object p1

    .line 75
    iput-object p1, p0, Ljbf;->k:Lorm;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 76
    .line 77
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 78
    .line 79
    .line 80
    return-void

    .line 81
    :catchall_0
    move-exception p0

    .line 82
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 83
    .line 84
    .line 85
    throw p0
.end method

.method public final gc()V
    .locals 1

    .line 1
    const-string v0, "EmojiKitchenOnDeviceScamEngineImpl.onDestroy"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    invoke-direct {p0}, Ljbf;->e()V

    .line 7
    .line 8
    .line 9
    iget-object v0, p0, Ljbf;->k:Lorm;

    .line 10
    .line 11
    invoke-static {v0}, Lory;->f(Ljava/util/concurrent/Future;)V

    .line 12
    .line 13
    .line 14
    const/4 v0, 0x0

    .line 15
    iput-object v0, p0, Ljbf;->k:Lorm;

    .line 16
    .line 17
    iget-object v0, p0, Ljbf;->e:Ljbi;

    .line 18
    .line 19
    invoke-virtual {v0}, Ljbi;->close()V

    .line 20
    .line 21
    .line 22
    iget-object p0, p0, Ljbf;->i:Lqco;

    .line 23
    .line 24
    invoke-virtual {p0}, Lqco;->e()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 25
    .line 26
    .line 27
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 28
    .line 29
    .line 30
    return-void

    .line 31
    :catchall_0
    move-exception p0

    .line 32
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 33
    .line 34
    .line 35
    throw p0
.end method

.method public final synthetic getDumpableTag()Ljava/lang/String;
    .locals 0

    .line 1
    invoke-static {p0}, Lrfl;->B(Lobz;)Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final synthetic supportDumpOnWorkerThread()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method
