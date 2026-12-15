.class public final Llbi;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final synthetic j:I

.field private static final k:Lxaf;


# instance fields
.field public final a:Ljava/util/concurrent/Executor;

.field public final b:Ljava/util/IdentityHashMap;

.field public final c:Ljava/util/Queue;

.field public final d:Ljava/util/List;

.field public final e:Ljava/util/Map;

.field public final f:Ljava/lang/Object;

.field public final g:Ljava/util/Set;

.field public h:I

.field public final i:Llbk;

.field private final l:Lwze;

.field private final m:I

.field private final n:Llak;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "http"

    .line 2
    .line 3
    const-string v1, "https"

    .line 4
    .line 5
    invoke-static {v0, v1}, Lxaf;->q(Ljava/lang/Object;Ljava/lang/Object;)Lxaf;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    sput-object v0, Llbi;->k:Lxaf;

    .line 10
    .line 11
    return-void
.end method

.method public constructor <init>(Llbf;)V
    .locals 5

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/util/IdentityHashMap;

    .line 5
    .line 6
    invoke-direct {v0}, Ljava/util/IdentityHashMap;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Llbi;->b:Ljava/util/IdentityHashMap;

    .line 10
    .line 11
    new-instance v0, Ljava/util/ArrayDeque;

    .line 12
    .line 13
    invoke-direct {v0}, Ljava/util/ArrayDeque;-><init>()V

    .line 14
    .line 15
    .line 16
    iput-object v0, p0, Llbi;->c:Ljava/util/Queue;

    .line 17
    .line 18
    new-instance v0, Ljava/util/ArrayList;

    .line 19
    .line 20
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 21
    .line 22
    .line 23
    iput-object v0, p0, Llbi;->d:Ljava/util/List;

    .line 24
    .line 25
    new-instance v0, Ljava/util/HashMap;

    .line 26
    .line 27
    invoke-direct {v0}, Ljava/util/HashMap;-><init>()V

    .line 28
    .line 29
    .line 30
    iput-object v0, p0, Llbi;->e:Ljava/util/Map;

    .line 31
    .line 32
    new-instance v0, Ljava/lang/Object;

    .line 33
    .line 34
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 35
    .line 36
    .line 37
    iput-object v0, p0, Llbi;->f:Ljava/lang/Object;

    .line 38
    .line 39
    new-instance v0, Ljava/util/HashSet;

    .line 40
    .line 41
    invoke-direct {v0}, Ljava/util/HashSet;-><init>()V

    .line 42
    .line 43
    .line 44
    iput-object v0, p0, Llbi;->g:Ljava/util/Set;

    .line 45
    .line 46
    const/4 v0, 0x0

    .line 47
    iput v0, p0, Llbi;->h:I

    .line 48
    .line 49
    iget-object v1, p1, Llbf;->a:Ljava/util/Map;

    .line 50
    .line 51
    invoke-static {v1}, Lwze;->i(Ljava/util/Map;)Lwze;

    .line 52
    .line 53
    .line 54
    move-result-object v1

    .line 55
    invoke-virtual {v1}, Lwze;->isEmpty()Z

    .line 56
    .line 57
    .line 58
    move-result v2

    .line 59
    const/4 v3, 0x1

    .line 60
    xor-int/2addr v2, v3

    .line 61
    const-string v4, "Must have at least one UrlEngine"

    .line 62
    .line 63
    invoke-static {v2, v4}, Lwcs;->bi(ZLjava/lang/Object;)V

    .line 64
    .line 65
    .line 66
    iget-object v2, p1, Llbf;->b:Ljava/util/concurrent/Executor;

    .line 67
    .line 68
    if-eqz v2, :cond_0

    .line 69
    .line 70
    move v2, v3

    .line 71
    goto :goto_0

    .line 72
    :cond_0
    move v2, v0

    .line 73
    :goto_0
    const-string v4, "Must set a callback executor"

    .line 74
    .line 75
    invoke-static {v2, v4}, Lwcs;->bi(ZLjava/lang/Object;)V

    .line 76
    .line 77
    .line 78
    iget-object v2, p1, Llbf;->d:Llbk;

    .line 79
    .line 80
    if-eqz v2, :cond_1

    .line 81
    .line 82
    move v2, v3

    .line 83
    goto :goto_1

    .line 84
    :cond_1
    move v2, v0

    .line 85
    :goto_1
    const-string v4, "Must set a logger"

    .line 86
    .line 87
    invoke-static {v2, v4}, Lwcs;->bi(ZLjava/lang/Object;)V

    .line 88
    .line 89
    .line 90
    iget-object v2, p1, Llbf;->e:Llak;

    .line 91
    .line 92
    if-eqz v2, :cond_2

    .line 93
    .line 94
    move v0, v3

    .line 95
    :cond_2
    const-string v2, "Must set a connectivity handler"

    .line 96
    .line 97
    invoke-static {v0, v2}, Lwcs;->bi(ZLjava/lang/Object;)V

    .line 98
    .line 99
    .line 100
    iput-object v1, p0, Llbi;->l:Lwze;

    .line 101
    .line 102
    iget-object v0, p1, Llbf;->b:Ljava/util/concurrent/Executor;

    .line 103
    .line 104
    iput-object v0, p0, Llbi;->a:Ljava/util/concurrent/Executor;

    .line 105
    .line 106
    iget-object v0, p1, Llbf;->d:Llbk;

    .line 107
    .line 108
    iput-object v0, p0, Llbi;->i:Llbk;

    .line 109
    .line 110
    iget-object v0, p1, Llbf;->e:Llak;

    .line 111
    .line 112
    iput-object v0, p0, Llbi;->n:Llak;

    .line 113
    .line 114
    iget p1, p1, Llbf;->c:I

    .line 115
    .line 116
    iput p1, p0, Llbi;->m:I

    .line 117
    .line 118
    return-void
.end method

.method private final f(Llbg;)V
    .locals 3

    .line 1
    iget-object v0, p0, Llbi;->c:Ljava/util/Queue;

    .line 2
    .line 3
    invoke-interface {v0, p1}, Ljava/util/Queue;->add(Ljava/lang/Object;)Z

    .line 4
    .line 5
    .line 6
    new-instance v0, Lkru;

    .line 7
    .line 8
    const/16 v1, 0xa

    .line 9
    .line 10
    const/4 v2, 0x0

    .line 11
    invoke-direct {v0, p0, p1, v1, v2}, Lkru;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 12
    .line 13
    .line 14
    iget-object p1, p1, Llbg;->b:Lycc;

    .line 15
    .line 16
    sget-object v1, Lyav;->a:Lyav;

    .line 17
    .line 18
    invoke-virtual {p1, v0, v1}, Lycc;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 19
    .line 20
    .line 21
    invoke-virtual {p0}, Llbi;->d()V

    .line 22
    .line 23
    .line 24
    return-void
.end method


# virtual methods
.method public final a(Llaw;)Lycb;
    .locals 7

    .line 1
    iget-object v0, p0, Llbi;->f:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iget-object v1, p0, Llbi;->e:Ljava/util/Map;

    .line 5
    .line 6
    iget-object v2, p1, Llaw;->f:Lvnn;

    .line 7
    .line 8
    invoke-interface {v1, v2}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 9
    .line 10
    .line 11
    move-result-object v3

    .line 12
    check-cast v3, Llba;

    .line 13
    .line 14
    if-eqz v3, :cond_0

    .line 15
    .line 16
    iget-object v1, p0, Llbi;->i:Llbk;

    .line 17
    .line 18
    const-string v4, "Existing request context found for destination, waiting for it to complete: %s"

    .line 19
    .line 20
    const/4 v5, 0x1

    .line 21
    new-array v5, v5, [Ljava/lang/Object;

    .line 22
    .line 23
    const/4 v6, 0x0

    .line 24
    aput-object v2, v5, v6

    .line 25
    .line 26
    invoke-virtual {v1, v4, v5}, Llbk;->a(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 27
    .line 28
    .line 29
    iget-object v1, v3, Llba;->f:Lycc;

    .line 30
    .line 31
    new-instance v2, Llbd;

    .line 32
    .line 33
    const/4 v3, 0x2

    .line 34
    invoke-direct {v2, p0, p1, v3}, Llbd;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 35
    .line 36
    .line 37
    iget-object p0, p0, Llbi;->a:Ljava/util/concurrent/Executor;

    .line 38
    .line 39
    invoke-static {v1, v2, p0}, Lyab;->g(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 40
    .line 41
    .line 42
    move-result-object p0

    .line 43
    monitor-exit v0

    .line 44
    goto :goto_0

    .line 45
    :cond_0
    iget-object v3, p0, Llbi;->l:Lwze;

    .line 46
    .line 47
    iget-object v4, p1, Llaw;->a:Ljava/net/URI;

    .line 48
    .line 49
    invoke-virtual {v4}, Ljava/net/URI;->getScheme()Ljava/lang/String;

    .line 50
    .line 51
    .line 52
    move-result-object v4

    .line 53
    invoke-virtual {v3, v4}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 54
    .line 55
    .line 56
    move-result-object v3

    .line 57
    check-cast v3, Llbq;

    .line 58
    .line 59
    invoke-static {v3}, Lwcs;->bA(Ljava/lang/Object;)V

    .line 60
    .line 61
    .line 62
    new-instance v4, Llba;

    .line 63
    .line 64
    iget-object v5, p0, Llbi;->i:Llbk;

    .line 65
    .line 66
    iget-object v6, p0, Llbi;->a:Ljava/util/concurrent/Executor;

    .line 67
    .line 68
    invoke-direct {v4, v5, p1, v3, v6}, Llba;-><init>(Llbk;Llaw;Llbq;Ljava/util/concurrent/Executor;)V

    .line 69
    .line 70
    .line 71
    invoke-interface {v1, v2, v4}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 72
    .line 73
    .line 74
    iget-object v1, v4, Llba;->f:Lycc;

    .line 75
    .line 76
    new-instance v2, Lkcu;

    .line 77
    .line 78
    const/16 v3, 0xb

    .line 79
    .line 80
    invoke-direct {v2, p0, p1, v4, v3}, Lkcu;-><init>(Llbi;Llaw;Llba;I)V

    .line 81
    .line 82
    .line 83
    sget-object p0, Lyav;->a:Lyav;

    .line 84
    .line 85
    invoke-interface {v1, v2, p0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 86
    .line 87
    .line 88
    invoke-static {v4}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 89
    .line 90
    .line 91
    move-result-object p0

    .line 92
    monitor-exit v0

    .line 93
    :goto_0
    return-object p0

    .line 94
    :goto_1
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 95
    throw p0

    .line 96
    :catchall_0
    move-exception p0

    .line 97
    goto :goto_1
.end method

.method public final b()V
    .locals 13

    .line 1
    :goto_0
    iget-object v0, p0, Llbi;->f:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iget-object v1, p0, Llbi;->g:Ljava/util/Set;

    .line 5
    .line 6
    invoke-interface {v1}, Ljava/util/Set;->size()I

    .line 7
    .line 8
    .line 9
    move-result v2

    .line 10
    iget v3, p0, Llbi;->m:I

    .line 11
    .line 12
    const/4 v4, 0x0

    .line 13
    if-lt v2, v3, :cond_0

    .line 14
    .line 15
    iget-object p0, p0, Llbi;->i:Llbk;

    .line 16
    .line 17
    const-string v1, "Exceeded max concurrent downloads, not running another queued request"

    .line 18
    .line 19
    new-array v2, v4, [Ljava/lang/Object;

    .line 20
    .line 21
    invoke-virtual {p0, v1, v2}, Llbk;->a(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 22
    .line 23
    .line 24
    monitor-exit v0

    .line 25
    goto :goto_1

    .line 26
    :cond_0
    iget-object v2, p0, Llbi;->c:Ljava/util/Queue;

    .line 27
    .line 28
    invoke-interface {v2}, Ljava/util/Queue;->poll()Ljava/lang/Object;

    .line 29
    .line 30
    .line 31
    move-result-object v2

    .line 32
    check-cast v2, Llbg;

    .line 33
    .line 34
    if-nez v2, :cond_1

    .line 35
    .line 36
    monitor-exit v0

    .line 37
    :goto_1
    return-void

    .line 38
    :cond_1
    iget-object v3, v2, Llbg;->a:Llaw;

    .line 39
    .line 40
    sget-object v5, Llbi;->k:Lxaf;

    .line 41
    .line 42
    iget-object v6, v3, Llaw;->a:Ljava/net/URI;

    .line 43
    .line 44
    invoke-virtual {v6}, Ljava/net/URI;->getScheme()Ljava/lang/String;

    .line 45
    .line 46
    .line 47
    move-result-object v7

    .line 48
    invoke-virtual {v5, v7}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 49
    .line 50
    .line 51
    move-result v5

    .line 52
    const/4 v7, 0x0

    .line 53
    if-nez v5, :cond_2

    .line 54
    .line 55
    sget-object v5, Lybx;->a:Lycb;

    .line 56
    .line 57
    goto :goto_2

    .line 58
    :cond_2
    iget-object v5, p0, Llbi;->n:Llak;

    .line 59
    .line 60
    iget-object v8, v3, Llaw;->c:Llat;

    .line 61
    .line 62
    invoke-virtual {v5, v8}, Llak;->a(Llat;)Z

    .line 63
    .line 64
    .line 65
    move-result v9

    .line 66
    if-eqz v9, :cond_3

    .line 67
    .line 68
    sget-object v5, Lybx;->a:Lycb;

    .line 69
    .line 70
    goto :goto_2

    .line 71
    :cond_3
    new-instance v9, Llai;

    .line 72
    .line 73
    invoke-direct {v9, v4}, Llai;-><init>(I)V

    .line 74
    .line 75
    .line 76
    new-instance v10, Lycc;

    .line 77
    .line 78
    invoke-direct {v10, v9}, Lycc;-><init>(Ljava/util/concurrent/Callable;)V

    .line 79
    .line 80
    .line 81
    new-instance v9, Llaj;

    .line 82
    .line 83
    invoke-direct {v9, v5, v8, v10}, Llaj;-><init>(Llak;Llat;Ljava/lang/Runnable;)V

    .line 84
    .line 85
    .line 86
    iget-object v8, v5, Llak;->b:Landroid/content/Context;

    .line 87
    .line 88
    const-string v11, "android.net.conn.CONNECTIVITY_CHANGE"

    .line 89
    .line 90
    new-instance v12, Landroid/content/IntentFilter;

    .line 91
    .line 92
    invoke-direct {v12, v11}, Landroid/content/IntentFilter;-><init>(Ljava/lang/String;)V

    .line 93
    .line 94
    .line 95
    invoke-virtual {v8, v9, v12}, Landroid/content/Context;->registerReceiver(Landroid/content/BroadcastReceiver;Landroid/content/IntentFilter;)Landroid/content/Intent;

    .line 96
    .line 97
    .line 98
    new-instance v8, Lkru;

    .line 99
    .line 100
    const/4 v11, 0x6

    .line 101
    invoke-direct {v8, v5, v9, v11, v7}, Lkru;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 102
    .line 103
    .line 104
    sget-object v9, Lyav;->a:Lyav;

    .line 105
    .line 106
    invoke-virtual {v10, v8, v9}, Lycc;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 107
    .line 108
    .line 109
    iget-wide v8, v5, Llak;->d:J

    .line 110
    .line 111
    sget-object v11, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 112
    .line 113
    iget-object v5, v5, Llak;->c:Ljava/util/concurrent/ScheduledExecutorService;

    .line 114
    .line 115
    invoke-static {v10, v8, v9, v11, v5}, Lxku;->ar(Lycb;JLjava/util/concurrent/TimeUnit;Ljava/util/concurrent/ScheduledExecutorService;)Lycb;

    .line 116
    .line 117
    .line 118
    move-result-object v5

    .line 119
    :goto_2
    invoke-interface {v5}, Lycb;->isDone()Z

    .line 120
    .line 121
    .line 122
    move-result v8

    .line 123
    if-eqz v8, :cond_4

    .line 124
    .line 125
    iget-object v4, v3, Llaw;->f:Lvnn;

    .line 126
    .line 127
    invoke-interface {v1, v4}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 128
    .line 129
    .line 130
    iget-object v1, v2, Llbg;->c:Lybv;

    .line 131
    .line 132
    new-instance v4, Lkru;

    .line 133
    .line 134
    const/4 v5, 0x7

    .line 135
    invoke-direct {v4, p0, v3, v5, v7}, Lkru;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 136
    .line 137
    .line 138
    iget-object v3, p0, Llbi;->a:Ljava/util/concurrent/Executor;

    .line 139
    .line 140
    invoke-virtual {v1, v4, v3}, Lxzq;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 141
    .line 142
    .line 143
    invoke-virtual {p0}, Llbi;->d()V

    .line 144
    .line 145
    .line 146
    iget-object v1, v2, Llbg;->b:Lycc;

    .line 147
    .line 148
    invoke-virtual {v1}, Lycc;->run()V

    .line 149
    .line 150
    .line 151
    goto :goto_3

    .line 152
    :cond_4
    iget-object v1, p0, Llbi;->i:Llbk;

    .line 153
    .line 154
    const-string v3, "Waiting on connectivity for request: uri=%s"

    .line 155
    .line 156
    const/4 v7, 0x1

    .line 157
    new-array v8, v7, [Ljava/lang/Object;

    .line 158
    .line 159
    aput-object v6, v8, v4

    .line 160
    .line 161
    invoke-virtual {v1, v3, v8}, Llbk;->a(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 162
    .line 163
    .line 164
    iget v1, p0, Llbi;->h:I

    .line 165
    .line 166
    add-int/2addr v1, v7

    .line 167
    iput v1, p0, Llbi;->h:I

    .line 168
    .line 169
    new-instance v1, Lksa;

    .line 170
    .line 171
    const/16 v3, 0xd

    .line 172
    .line 173
    invoke-direct {v1, p0, v3}, Lksa;-><init>(Ljava/lang/Object;I)V

    .line 174
    .line 175
    .line 176
    sget-object v3, Lyav;->a:Lyav;

    .line 177
    .line 178
    invoke-interface {v5, v1, v3}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 179
    .line 180
    .line 181
    invoke-virtual {p0}, Llbi;->d()V

    .line 182
    .line 183
    .line 184
    new-instance v1, Liwe;

    .line 185
    .line 186
    const/16 v4, 0x9

    .line 187
    .line 188
    invoke-direct {v1, p0, v2, v4}, Liwe;-><init>(Llbi;Llbg;I)V

    .line 189
    .line 190
    .line 191
    iget-object v4, p0, Llbi;->a:Ljava/util/concurrent/Executor;

    .line 192
    .line 193
    invoke-static {v5, v1, v4}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 194
    .line 195
    .line 196
    iget-object v1, v2, Llbg;->b:Lycc;

    .line 197
    .line 198
    new-instance v2, Lkru;

    .line 199
    .line 200
    const/16 v4, 0x8

    .line 201
    .line 202
    invoke-direct {v2, p0, v5, v4}, Lkru;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 203
    .line 204
    .line 205
    invoke-virtual {v1, v2, v3}, Lycc;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 206
    .line 207
    .line 208
    :goto_3
    monitor-exit v0

    .line 209
    goto/16 :goto_0

    .line 210
    .line 211
    :goto_4
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 212
    throw p0

    .line 213
    :catchall_0
    move-exception p0

    .line 214
    goto :goto_4
.end method

.method public final c(Llbg;)V
    .locals 3

    .line 1
    iget-object v0, p0, Llbi;->f:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    invoke-direct {p0, p1}, Llbi;->f(Llbg;)V

    .line 5
    .line 6
    .line 7
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 8
    iget-object v0, p0, Llbi;->i:Llbk;

    .line 9
    .line 10
    iget-object p1, p1, Llbg;->a:Llaw;

    .line 11
    .line 12
    iget-object p1, p1, Llaw;->a:Ljava/net/URI;

    .line 13
    .line 14
    const/4 v1, 0x1

    .line 15
    new-array v1, v1, [Ljava/lang/Object;

    .line 16
    .line 17
    const/4 v2, 0x0

    .line 18
    aput-object p1, v1, v2

    .line 19
    .line 20
    const-string p1, "Requeuing download after connectivity change: %s"

    .line 21
    .line 22
    invoke-virtual {v0, p1, v1}, Llbk;->a(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 23
    .line 24
    .line 25
    invoke-virtual {p0}, Llbi;->b()V

    .line 26
    .line 27
    .line 28
    return-void

    .line 29
    :goto_0
    :try_start_1
    monitor-exit v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 30
    throw p0

    .line 31
    :catchall_0
    move-exception p0

    .line 32
    goto :goto_0
.end method

.method public final d()V
    .locals 6

    .line 1
    iget-object v0, p0, Llbi;->g:Ljava/util/Set;

    .line 2
    .line 3
    invoke-interface {v0}, Ljava/util/Set;->size()I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    iget-object v1, p0, Llbi;->c:Ljava/util/Queue;

    .line 8
    .line 9
    invoke-interface {v1}, Ljava/util/Queue;->size()I

    .line 10
    .line 11
    .line 12
    move-result v1

    .line 13
    iget v2, p0, Llbi;->h:I

    .line 14
    .line 15
    new-instance v3, Llbh;

    .line 16
    .line 17
    invoke-direct {v3, v0, v1, v2}, Llbh;-><init>(III)V

    .line 18
    .line 19
    .line 20
    iget-object p0, p0, Llbi;->b:Ljava/util/IdentityHashMap;

    .line 21
    .line 22
    invoke-virtual {p0}, Ljava/util/IdentityHashMap;->entrySet()Ljava/util/Set;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    invoke-interface {p0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 31
    .line 32
    .line 33
    move-result v0

    .line 34
    if-eqz v0, :cond_0

    .line 35
    .line 36
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 37
    .line 38
    .line 39
    move-result-object v0

    .line 40
    check-cast v0, Ljava/util/Map$Entry;

    .line 41
    .line 42
    invoke-interface {v0}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 43
    .line 44
    .line 45
    move-result-object v1

    .line 46
    check-cast v1, Ljava/util/concurrent/Executor;

    .line 47
    .line 48
    new-instance v2, Lkru;

    .line 49
    .line 50
    const/16 v4, 0x9

    .line 51
    .line 52
    const/4 v5, 0x0

    .line 53
    invoke-direct {v2, v0, v3, v4, v5}, Lkru;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 54
    .line 55
    .line 56
    invoke-interface {v1, v2}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 57
    .line 58
    .line 59
    goto :goto_0

    .line 60
    :cond_0
    return-void
.end method

.method public final e(Llaw;I)Lybv;
    .locals 7

    .line 1
    iget-object v0, p0, Llbi;->f:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    new-instance v1, Llai;

    .line 5
    .line 6
    const/4 v2, 0x3

    .line 7
    invoke-direct {v1, v2}, Llai;-><init>(I)V

    .line 8
    .line 9
    .line 10
    new-instance v3, Lycc;

    .line 11
    .line 12
    invoke-direct {v3, v1}, Lycc;-><init>(Ljava/util/concurrent/Callable;)V

    .line 13
    .line 14
    .line 15
    invoke-static {v3}, Lybv;->v(Lycb;)Lybv;

    .line 16
    .line 17
    .line 18
    move-result-object v1

    .line 19
    new-instance v4, Llbd;

    .line 20
    .line 21
    const/4 v5, 0x0

    .line 22
    invoke-direct {v4, p0, p1, v5}, Llbd;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 23
    .line 24
    .line 25
    iget-object v5, p0, Llbi;->a:Ljava/util/concurrent/Executor;

    .line 26
    .line 27
    invoke-virtual {v1, v4, v5}, Lybv;->x(Lyah;Ljava/util/concurrent/Executor;)Lybv;

    .line 28
    .line 29
    .line 30
    move-result-object v1

    .line 31
    new-instance v4, Llax;

    .line 32
    .line 33
    const/4 v6, 0x6

    .line 34
    invoke-direct {v4, v6}, Llax;-><init>(I)V

    .line 35
    .line 36
    .line 37
    invoke-virtual {v1, v4, v5}, Lybv;->x(Lyah;Ljava/util/concurrent/Executor;)Lybv;

    .line 38
    .line 39
    .line 40
    move-result-object v1

    .line 41
    const-class v4, Ljava/lang/Exception;

    .line 42
    .line 43
    new-instance v6, Lgae;

    .line 44
    .line 45
    invoke-direct {v6, p0, p1, p2, v2}, Lgae;-><init>(Llbi;Llaw;II)V

    .line 46
    .line 47
    .line 48
    invoke-virtual {v1, v4, v6, v5}, Lybv;->u(Ljava/lang/Class;Lyah;Ljava/util/concurrent/Executor;)Lybv;

    .line 49
    .line 50
    .line 51
    move-result-object p2

    .line 52
    new-instance v1, Llbe;

    .line 53
    .line 54
    invoke-direct {v1, p0, p2, p1}, Llbe;-><init>(Llbi;Lybv;Llaw;)V

    .line 55
    .line 56
    .line 57
    sget-object v2, Lyav;->a:Lyav;

    .line 58
    .line 59
    invoke-virtual {p2, v1, v2}, Lxzq;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 60
    .line 61
    .line 62
    new-instance v1, Llbg;

    .line 63
    .line 64
    invoke-direct {v1, p1, v3, p2}, Llbg;-><init>(Llaw;Lycc;Lybv;)V

    .line 65
    .line 66
    .line 67
    invoke-direct {p0, v1}, Llbi;->f(Llbg;)V

    .line 68
    .line 69
    .line 70
    monitor-exit v0

    .line 71
    return-object p2

    .line 72
    :goto_0
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 73
    throw p0

    .line 74
    :catchall_0
    move-exception p0

    .line 75
    goto :goto_0
.end method
