.class public final Ljyw;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lj$/time/Duration;

.field private static final g:Lxhg;

.field private static volatile h:Ljyw;


# instance fields
.field public final b:Lycf;

.field public volatile c:Z

.field public volatile d:Z

.field public final e:Ljava/util/concurrent/Semaphore;

.field public f:Ljava/util/concurrent/ScheduledFuture;

.field private final i:Lqhw;

.field private volatile j:Ljzn;

.field private volatile k:Ljyy;

.field private volatile l:Landroid/content/Context;

.field private final m:Lomf;

.field private n:Lqco;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/spellchecker/grammar/GrammarCheckerManager"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Ljyw;->g:Lxhg;

    .line 8
    .line 9
    const-wide/16 v0, 0x258

    .line 10
    .line 11
    invoke-static {v0, v1}, Lj$/time/Duration;->ofSeconds(J)Lj$/time/Duration;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    sput-object v0, Ljyw;->a:Lj$/time/Duration;

    .line 16
    .line 17
    return-void
.end method

.method public constructor <init>()V
    .locals 4

    .line 1
    invoke-static {}, Lqht;->b()Lqhw;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    iget-object v1, v1, Lnqa;->c:Lycf;

    .line 10
    .line 11
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 12
    .line 13
    .line 14
    new-instance v2, Lfga;

    .line 15
    .line 16
    const/4 v3, 0x5

    .line 17
    invoke-direct {v2, p0, v3}, Lfga;-><init>(Ljava/lang/Object;I)V

    .line 18
    .line 19
    .line 20
    iput-object v2, p0, Ljyw;->m:Lomf;

    .line 21
    .line 22
    new-instance v2, Ljava/util/concurrent/Semaphore;

    .line 23
    .line 24
    const/4 v3, 0x1

    .line 25
    invoke-direct {v2, v3, v3}, Ljava/util/concurrent/Semaphore;-><init>(IZ)V

    .line 26
    .line 27
    .line 28
    iput-object v2, p0, Ljyw;->e:Ljava/util/concurrent/Semaphore;

    .line 29
    .line 30
    iput-object v0, p0, Ljyw;->i:Lqhw;

    .line 31
    .line 32
    iput-object v1, p0, Ljyw;->b:Lycf;

    .line 33
    .line 34
    return-void
.end method

.method public static declared-synchronized a(Landroid/content/Context;)Ljyw;
    .locals 10

    .line 1
    const-class v0, Ljyw;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    sget-object v1, Ljyw;->h:Ljyw;

    .line 5
    .line 6
    if-nez v1, :cond_3

    .line 7
    .line 8
    monitor-enter v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_2

    .line 9
    :try_start_1
    sget-object v1, Ljyw;->h:Ljyw;

    .line 10
    .line 11
    if-nez v1, :cond_2

    .line 12
    .line 13
    new-instance v1, Ljyw;

    .line 14
    .line 15
    invoke-direct {v1}, Ljyw;-><init>()V

    .line 16
    .line 17
    .line 18
    invoke-static {p0}, Ljzn;->b(Landroid/content/Context;)Ljzn;

    .line 19
    .line 20
    .line 21
    move-result-object v2

    .line 22
    iput-object v2, v1, Ljyw;->j:Ljzn;

    .line 23
    .line 24
    iget-object v2, v1, Ljyw;->j:Ljzn;

    .line 25
    .line 26
    iget-boolean v3, v2, Ljzn;->c:Z

    .line 27
    .line 28
    if-nez v3, :cond_1

    .line 29
    .line 30
    iget-object v3, v2, Ljzn;->d:Ljava/lang/Object;

    .line 31
    .line 32
    monitor-enter v3
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 33
    :try_start_2
    iget-boolean v4, v2, Ljzn;->c:Z

    .line 34
    .line 35
    if-eqz v4, :cond_0

    .line 36
    .line 37
    monitor-exit v3

    .line 38
    goto :goto_0

    .line 39
    :cond_0
    iget-object v4, v2, Ljzn;->g:Ljzq;

    .line 40
    .line 41
    invoke-virtual {v4}, Ljzq;->b()V

    .line 42
    .line 43
    .line 44
    iget-object v5, v4, Ljzq;->d:Lfza;

    .line 45
    .line 46
    iget-object v4, v4, Ljzq;->c:Ljava/lang/String;

    .line 47
    .line 48
    invoke-interface {v5, v4}, Lfza;->f(Ljava/lang/String;)Lycb;

    .line 49
    .line 50
    .line 51
    move-result-object v4

    .line 52
    invoke-static {v4}, Lybv;->v(Lycb;)Lybv;

    .line 53
    .line 54
    .line 55
    move-result-object v4

    .line 56
    new-instance v5, Ljzj;

    .line 57
    .line 58
    const/4 v6, 0x2

    .line 59
    invoke-direct {v5, v2, v6}, Ljzj;-><init>(Ljava/lang/Object;I)V

    .line 60
    .line 61
    .line 62
    iget-object v7, v2, Ljzn;->h:Ljava/util/concurrent/ScheduledExecutorService;

    .line 63
    .line 64
    invoke-virtual {v4, v5, v7}, Lybv;->w(Lwqz;Ljava/util/concurrent/Executor;)Lybv;

    .line 65
    .line 66
    .line 67
    move-result-object v4

    .line 68
    const-class v5, Ljava/lang/Throwable;

    .line 69
    .line 70
    new-instance v8, Ljtz;

    .line 71
    .line 72
    const/16 v9, 0xe

    .line 73
    .line 74
    invoke-direct {v8, v9}, Ljtz;-><init>(I)V

    .line 75
    .line 76
    .line 77
    sget-object v9, Lyav;->a:Lyav;

    .line 78
    .line 79
    invoke-virtual {v4, v5, v8, v9}, Lybv;->t(Ljava/lang/Class;Lwqz;Ljava/util/concurrent/Executor;)Lybv;

    .line 80
    .line 81
    .line 82
    move-result-object v4

    .line 83
    iput-object v4, v2, Ljzn;->n:Lycb;

    .line 84
    .line 85
    const/4 v4, 0x1

    .line 86
    new-array v5, v4, [Lomh;

    .line 87
    .line 88
    sget-object v8, Ljyp;->d:Lomh;

    .line 89
    .line 90
    const/4 v9, 0x0

    .line 91
    aput-object v8, v5, v9

    .line 92
    .line 93
    invoke-static {v2, v5}, Lomk;->k(Lomj;[Lomh;)V

    .line 94
    .line 95
    .line 96
    new-instance v5, Ljuo;

    .line 97
    .line 98
    invoke-direct {v5, v6}, Ljuo;-><init>(I)V

    .line 99
    .line 100
    .line 101
    new-instance v6, Ljuo;

    .line 102
    .line 103
    const/4 v8, 0x3

    .line 104
    invoke-direct {v6, v8}, Ljuo;-><init>(I)V

    .line 105
    .line 106
    .line 107
    sget-object v8, Liyp;->a:Lqpc;

    .line 108
    .line 109
    invoke-static {v5, v6, v8}, Lqpg;->c(Ljava/lang/Runnable;Ljava/lang/Runnable;Lqpc;)Lqpd;

    .line 110
    .line 111
    .line 112
    move-result-object v5

    .line 113
    iput-object v5, v2, Ljzn;->m:Lqpd;

    .line 114
    .line 115
    iget-object v5, v2, Ljzn;->m:Lqpd;

    .line 116
    .line 117
    invoke-virtual {v5, v7}, Lqpd;->e(Ljava/util/concurrent/Executor;)V

    .line 118
    .line 119
    .line 120
    iget-object v5, v2, Ljzn;->f:Lphm;

    .line 121
    .line 122
    invoke-virtual {v5, v7}, Lphm;->e(Ljava/util/concurrent/Executor;)V

    .line 123
    .line 124
    .line 125
    iput-boolean v4, v2, Ljzn;->c:Z

    .line 126
    .line 127
    monitor-exit v3
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 128
    :cond_1
    :goto_0
    :try_start_3
    sget-object v2, Ljyu;->h:Lomh;

    .line 129
    .line 130
    iget-object v3, v1, Ljyw;->m:Lomf;

    .line 131
    .line 132
    invoke-interface {v2, v3}, Lomh;->i(Lomf;)V

    .line 133
    .line 134
    .line 135
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    .line 136
    .line 137
    .line 138
    move-result-object v2

    .line 139
    check-cast v2, Ljava/lang/Boolean;

    .line 140
    .line 141
    invoke-virtual {v2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 142
    .line 143
    .line 144
    move-result v2

    .line 145
    iput-boolean v2, v1, Ljyw;->d:Z

    .line 146
    .line 147
    invoke-virtual {p0}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 148
    .line 149
    .line 150
    move-result-object p0

    .line 151
    iput-object p0, v1, Ljyw;->l:Landroid/content/Context;

    .line 152
    .line 153
    sput-object v1, Ljyw;->h:Ljyw;
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 154
    .line 155
    goto :goto_2

    .line 156
    :goto_1
    :try_start_4
    monitor-exit v3
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    .line 157
    :try_start_5
    throw p0

    .line 158
    :catchall_0
    move-exception p0

    .line 159
    goto :goto_1

    .line 160
    :cond_2
    :goto_2
    monitor-exit v0

    .line 161
    goto :goto_4

    .line 162
    :goto_3
    monitor-exit v0
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_1

    .line 163
    :try_start_6
    throw p0
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_2

    .line 164
    :catchall_1
    move-exception p0

    .line 165
    goto :goto_3

    .line 166
    :cond_3
    :goto_4
    monitor-exit v0

    .line 167
    return-object v1

    .line 168
    :goto_5
    :try_start_7
    monitor-exit v0
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_2

    .line 169
    throw p0

    .line 170
    :catchall_2
    move-exception p0

    .line 171
    goto :goto_5
.end method

.method private final d()V
    .locals 1

    .line 1
    iget-object v0, p0, Ljyw;->k:Ljyy;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v0, p0, Ljyw;->k:Ljyy;

    .line 6
    .line 7
    invoke-interface {v0}, Ljyy;->close()V

    .line 8
    .line 9
    .line 10
    const/4 v0, 0x0

    .line 11
    iput-object v0, p0, Ljyw;->k:Ljyy;

    .line 12
    .line 13
    :cond_0
    return-void
.end method


# virtual methods
.method public final b(Lskw;)Ljyy;
    .locals 10

    .line 1
    const-string v0, "acquire"

    .line 2
    .line 3
    const-string v1, "com/google/android/apps/inputmethod/libs/spellchecker/grammar/GrammarCheckerManager"

    .line 4
    .line 5
    new-instance v2, Lrxm;

    .line 6
    .line 7
    const-string v3, "SpellChecker.acquireGrammarChecker"

    .line 8
    .line 9
    invoke-direct {v2, v3}, Lrxm;-><init>(Ljava/lang/String;)V

    .line 10
    .line 11
    .line 12
    const-string v3, "GrammarCheckerManager.java"

    .line 13
    .line 14
    :try_start_0
    iget-object v4, p0, Ljyw;->j:Ljzn;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 15
    .line 16
    const/4 v5, 0x0

    .line 17
    if-eqz v4, :cond_6

    .line 18
    .line 19
    const/4 v4, 0x1

    .line 20
    :try_start_1
    iget-object v6, p0, Ljyw;->e:Ljava/util/concurrent/Semaphore;

    .line 21
    .line 22
    sget-object v7, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 23
    .line 24
    const-wide/16 v8, 0x1f4

    .line 25
    .line 26
    invoke-virtual {v6, v8, v9, v7}, Ljava/util/concurrent/Semaphore;->tryAcquire(JLjava/util/concurrent/TimeUnit;)Z

    .line 27
    .line 28
    .line 29
    move-result v6
    :try_end_1
    .catch Ljava/lang/InterruptedException; {:try_start_1 .. :try_end_1} :catch_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 30
    if-eqz v6, :cond_6

    .line 31
    .line 32
    :try_start_2
    iget-object v6, p0, Ljyw;->j:Ljzn;

    .line 33
    .line 34
    if-nez v6, :cond_0

    .line 35
    .line 36
    sget-object p1, Ljyw;->g:Lxhg;

    .line 37
    .line 38
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 39
    .line 40
    .line 41
    move-result-object p1

    .line 42
    check-cast p1, Lxhd;

    .line 43
    .line 44
    sget-object v6, Ljava/util/concurrent/TimeUnit;->MINUTES:Ljava/util/concurrent/TimeUnit;

    .line 45
    .line 46
    invoke-interface {p1, v4, v6}, Lxhd;->g(ILjava/util/concurrent/TimeUnit;)Lxhu;

    .line 47
    .line 48
    .line 49
    move-result-object p1

    .line 50
    check-cast p1, Lxhd;

    .line 51
    .line 52
    const/16 v4, 0xc3

    .line 53
    .line 54
    invoke-interface {p1, v1, v0, v4, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 55
    .line 56
    .line 57
    move-result-object p1

    .line 58
    check-cast p1, Lxhd;

    .line 59
    .line 60
    const-string v0, "Not initialized yet."

    .line 61
    .line 62
    invoke-interface {p1, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 63
    .line 64
    .line 65
    iget-object p0, p0, Ljyw;->e:Ljava/util/concurrent/Semaphore;

    .line 66
    .line 67
    invoke-virtual {p0}, Ljava/util/concurrent/Semaphore;->release()V

    .line 68
    .line 69
    .line 70
    goto/16 :goto_0

    .line 71
    .line 72
    :cond_0
    iget-boolean v6, p0, Ljyw;->c:Z

    .line 73
    .line 74
    if-nez v6, :cond_1

    .line 75
    .line 76
    iget-object v6, p0, Ljyw;->k:Ljyy;

    .line 77
    .line 78
    if-eqz v6, :cond_1

    .line 79
    .line 80
    iget-object v6, p0, Ljyw;->k:Ljyy;

    .line 81
    .line 82
    invoke-interface {v6, p1}, Ljyy;->a(Lskw;)Z

    .line 83
    .line 84
    .line 85
    move-result v6

    .line 86
    if-eqz v6, :cond_1

    .line 87
    .line 88
    new-instance v5, Ljyv;

    .line 89
    .line 90
    iget-object p1, p0, Ljyw;->k:Ljyy;

    .line 91
    .line 92
    invoke-direct {v5, p0, p1}, Ljyv;-><init>(Ljyw;Ljyy;)V

    .line 93
    .line 94
    .line 95
    goto/16 :goto_0

    .line 96
    .line 97
    :cond_1
    iget-boolean v6, p0, Ljyw;->d:Z

    .line 98
    .line 99
    if-eqz v6, :cond_2

    .line 100
    .line 101
    iget-object v6, p0, Ljyw;->j:Ljzn;

    .line 102
    .line 103
    sget-object v7, Ljzi;->d:Ljzi;

    .line 104
    .line 105
    invoke-virtual {v6, p1, v7}, Ljzn;->e(Lskw;Ljzi;)Ljzl;

    .line 106
    .line 107
    .line 108
    move-result-object v6

    .line 109
    if-nez v6, :cond_3

    .line 110
    .line 111
    :cond_2
    iget-object v6, p0, Ljyw;->j:Ljzn;

    .line 112
    .line 113
    sget-object v7, Ljzi;->c:Ljzi;

    .line 114
    .line 115
    invoke-virtual {v6, p1, v7}, Ljzn;->e(Lskw;Ljzi;)Ljzl;

    .line 116
    .line 117
    .line 118
    move-result-object v6

    .line 119
    :cond_3
    if-eqz v6, :cond_5

    .line 120
    .line 121
    invoke-virtual {v6}, Ljzl;->c()Ljava/lang/String;

    .line 122
    .line 123
    .line 124
    move-result-object p1
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 125
    if-eqz p1, :cond_5

    .line 126
    .line 127
    :try_start_3
    invoke-direct {p0}, Ljyw;->d()V

    .line 128
    .line 129
    .line 130
    iget-object v7, p0, Ljyw;->n:Lqco;

    .line 131
    .line 132
    if-nez v7, :cond_4

    .line 133
    .line 134
    new-instance v7, Ljpy;

    .line 135
    .line 136
    const/16 v8, 0x13

    .line 137
    .line 138
    invoke-direct {v7, p0, v8}, Ljpy;-><init>(Ljava/lang/Object;I)V

    .line 139
    .line 140
    .line 141
    iget-object v8, p0, Ljyw;->b:Lycf;

    .line 142
    .line 143
    invoke-static {v7, v8}, Lpjh;->n(Ljava/util/function/Consumer;Ljava/util/concurrent/Executor;)Lqco;

    .line 144
    .line 145
    .line 146
    move-result-object v7

    .line 147
    iput-object v7, p0, Ljyw;->n:Lqco;

    .line 148
    .line 149
    :cond_4
    iget-object v7, p0, Ljyw;->i:Lqhw;

    .line 150
    .line 151
    iget-object v6, v6, Ljzl;->a:Lskw;

    .line 152
    .line 153
    new-instance v8, Ljyz;

    .line 154
    .line 155
    iget-object v9, p0, Ljyw;->l:Landroid/content/Context;

    .line 156
    .line 157
    invoke-direct {v8, v7, v6, p1, v9}, Ljyz;-><init>(Lqhw;Lskw;Ljava/lang/String;Landroid/content/Context;)V

    .line 158
    .line 159
    .line 160
    iput-object v8, p0, Ljyw;->k:Ljyy;

    .line 161
    .line 162
    const/4 p1, 0x0

    .line 163
    iput-boolean p1, p0, Ljyw;->c:Z

    .line 164
    .line 165
    new-instance p1, Ljyv;

    .line 166
    .line 167
    iget-object v6, p0, Ljyw;->k:Ljyy;

    .line 168
    .line 169
    invoke-direct {p1, p0, v6}, Ljyv;-><init>(Ljyw;Ljyy;)V
    :try_end_3
    .catch Ljava/lang/RuntimeException; {:try_start_3 .. :try_end_3} :catch_0
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 170
    .line 171
    .line 172
    move-object v5, p1

    .line 173
    goto :goto_0

    .line 174
    :catch_0
    move-exception p1

    .line 175
    :try_start_4
    sget-object v6, Ljyw;->g:Lxhg;

    .line 176
    .line 177
    invoke-virtual {v6}, Lxgw;->d()Lxhu;

    .line 178
    .line 179
    .line 180
    move-result-object v6

    .line 181
    check-cast v6, Lxhd;

    .line 182
    .line 183
    invoke-interface {v6, p1}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 184
    .line 185
    .line 186
    move-result-object p1

    .line 187
    check-cast p1, Lxhd;

    .line 188
    .line 189
    sget-object v6, Ljava/util/concurrent/TimeUnit;->MINUTES:Ljava/util/concurrent/TimeUnit;

    .line 190
    .line 191
    invoke-interface {p1, v4, v6}, Lxhd;->g(ILjava/util/concurrent/TimeUnit;)Lxhu;

    .line 192
    .line 193
    .line 194
    move-result-object p1

    .line 195
    check-cast p1, Lxhd;

    .line 196
    .line 197
    const/16 v4, 0xd5

    .line 198
    .line 199
    invoke-interface {p1, v1, v0, v4, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 200
    .line 201
    .line 202
    move-result-object p1

    .line 203
    check-cast p1, Lxhd;

    .line 204
    .line 205
    const-string v0, "Failed to create grammar checker."

    .line 206
    .line 207
    invoke-interface {p1, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 208
    .line 209
    .line 210
    :cond_5
    iget-object p0, p0, Ljyw;->e:Ljava/util/concurrent/Semaphore;

    .line 211
    .line 212
    invoke-virtual {p0}, Ljava/util/concurrent/Semaphore;->release()V

    .line 213
    .line 214
    .line 215
    goto :goto_0

    .line 216
    :catch_1
    move-exception p0

    .line 217
    sget-object p1, Ljyw;->g:Lxhg;

    .line 218
    .line 219
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 220
    .line 221
    .line 222
    move-result-object p1

    .line 223
    check-cast p1, Lxhd;

    .line 224
    .line 225
    invoke-interface {p1, p0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 226
    .line 227
    .line 228
    move-result-object p0

    .line 229
    check-cast p0, Lxhd;

    .line 230
    .line 231
    sget-object p1, Ljava/util/concurrent/TimeUnit;->MINUTES:Ljava/util/concurrent/TimeUnit;

    .line 232
    .line 233
    invoke-interface {p0, v4, p1}, Lxhd;->g(ILjava/util/concurrent/TimeUnit;)Lxhu;

    .line 234
    .line 235
    .line 236
    move-result-object p0

    .line 237
    check-cast p0, Lxhd;

    .line 238
    .line 239
    const/16 p1, 0xbe

    .line 240
    .line 241
    invoke-interface {p0, v1, v0, p1, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 242
    .line 243
    .line 244
    move-result-object p0

    .line 245
    check-cast p0, Lxhd;

    .line 246
    .line 247
    const-string p1, "Grammar checker is not available."

    .line 248
    .line 249
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    .line 250
    .line 251
    .line 252
    :cond_6
    :goto_0
    invoke-virtual {v2}, Lrxm;->close()V

    .line 253
    .line 254
    .line 255
    return-object v5

    .line 256
    :catchall_0
    move-exception p0

    .line 257
    :try_start_5
    invoke-virtual {v2}, Lrxm;->close()V
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_1

    .line 258
    .line 259
    .line 260
    goto :goto_1

    .line 261
    :catchall_1
    move-exception p1

    .line 262
    invoke-virtual {p0, p1}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 263
    .line 264
    .line 265
    :goto_1
    throw p0
.end method

.method public final c()V
    .locals 2

    .line 1
    iget-object v0, p0, Ljyw;->e:Ljava/util/concurrent/Semaphore;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/util/concurrent/Semaphore;->tryAcquire()Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    if-eqz v1, :cond_1

    .line 8
    .line 9
    invoke-direct {p0}, Ljyw;->d()V

    .line 10
    .line 11
    .line 12
    iget-object v1, p0, Ljyw;->n:Lqco;

    .line 13
    .line 14
    if-eqz v1, :cond_0

    .line 15
    .line 16
    invoke-virtual {v1}, Lqco;->e()V

    .line 17
    .line 18
    .line 19
    const/4 v1, 0x0

    .line 20
    iput-object v1, p0, Ljyw;->n:Lqco;

    .line 21
    .line 22
    :cond_0
    invoke-virtual {v0}, Ljava/util/concurrent/Semaphore;->release()V

    .line 23
    .line 24
    .line 25
    :cond_1
    return-void
.end method
