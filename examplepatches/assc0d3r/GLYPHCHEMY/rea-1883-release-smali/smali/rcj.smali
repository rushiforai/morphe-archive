.class public final Lrcj;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lqpc;

.field public static final b:Lqpc;

.field public static final c:Lqpc;

.field public static final d:Lqpc;

.field public static final e:Lqpc;

.field public static final f:Lqpc;

.field public static final g:Lqpc;

.field public static final h:Lqpc;

.field public static final i:Lqpc;

.field private static final j:Ljava/lang/Object;

.field private static final k:Lwyx;

.field private static final l:Lqpl;

.field private static final m:Lomg;


# direct methods
.method static constructor <clinit>()V
    .locals 10

    .line 1
    new-instance v0, Ljava/lang/Object;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lrcj;->j:Ljava/lang/Object;

    .line 7
    .line 8
    new-instance v0, Lrcf;

    .line 9
    .line 10
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 11
    .line 12
    .line 13
    sput-object v0, Lrcj;->a:Lqpc;

    .line 14
    .line 15
    new-instance v1, Lrcg;

    .line 16
    .line 17
    invoke-direct {v1}, Ljava/lang/Object;-><init>()V

    .line 18
    .line 19
    .line 20
    sput-object v1, Lrcj;->b:Lqpc;

    .line 21
    .line 22
    new-instance v2, Lrch;

    .line 23
    .line 24
    invoke-direct {v2}, Ljava/lang/Object;-><init>()V

    .line 25
    .line 26
    .line 27
    sput-object v2, Lrcj;->c:Lqpc;

    .line 28
    .line 29
    new-instance v3, Lrci;

    .line 30
    .line 31
    invoke-direct {v3}, Ljava/lang/Object;-><init>()V

    .line 32
    .line 33
    .line 34
    sput-object v3, Lrcj;->d:Lqpc;

    .line 35
    .line 36
    new-instance v4, Lrcd;

    .line 37
    .line 38
    invoke-direct {v4}, Ljava/lang/Object;-><init>()V

    .line 39
    .line 40
    .line 41
    sput-object v4, Lrcj;->e:Lqpc;

    .line 42
    .line 43
    new-instance v5, Lrce;

    .line 44
    .line 45
    invoke-direct {v5}, Ljava/lang/Object;-><init>()V

    .line 46
    .line 47
    .line 48
    sput-object v5, Lrcj;->f:Lqpc;

    .line 49
    .line 50
    new-instance v6, Lrbz;

    .line 51
    .line 52
    invoke-direct {v6}, Ljava/lang/Object;-><init>()V

    .line 53
    .line 54
    .line 55
    sput-object v6, Lrcj;->g:Lqpc;

    .line 56
    .line 57
    new-instance v7, Lrcc;

    .line 58
    .line 59
    invoke-direct {v7}, Ljava/lang/Object;-><init>()V

    .line 60
    .line 61
    .line 62
    sput-object v7, Lrcj;->h:Lqpc;

    .line 63
    .line 64
    new-instance v8, Lrca;

    .line 65
    .line 66
    invoke-direct {v8}, Ljava/lang/Object;-><init>()V

    .line 67
    .line 68
    .line 69
    sput-object v8, Lrcj;->i:Lqpc;

    .line 70
    .line 71
    new-instance v9, Lrbx;

    .line 72
    .line 73
    invoke-direct {v9}, Ljava/lang/Object;-><init>()V

    .line 74
    .line 75
    .line 76
    sput-object v9, Lrcj;->m:Lomg;

    .line 77
    .line 78
    const-string v9, "ProofreadModelProvisionedTag"

    .line 79
    .line 80
    invoke-static {v9, v2}, Lqpg;->e(Ljava/lang/String;Lqpc;)V

    .line 81
    .line 82
    .line 83
    const-string v9, "ProofreadModelReadyTag"

    .line 84
    .line 85
    invoke-static {v9, v3}, Lqpg;->e(Ljava/lang/String;Lqpc;)V

    .line 86
    .line 87
    .line 88
    const-string v9, "OnDeviceModelProvisionedTag"

    .line 89
    .line 90
    invoke-static {v9, v0}, Lqpg;->e(Ljava/lang/String;Lqpc;)V

    .line 91
    .line 92
    .line 93
    const-string v9, "OnDeviceModelReadyTag"

    .line 94
    .line 95
    invoke-static {v9, v1}, Lqpg;->e(Ljava/lang/String;Lqpc;)V

    .line 96
    .line 97
    .line 98
    const-string v9, "HybridModelProvisionedTag"

    .line 99
    .line 100
    invoke-static {v9, v4}, Lqpg;->e(Ljava/lang/String;Lqpc;)V

    .line 101
    .line 102
    .line 103
    const-string v9, "HybridModelReadyTag"

    .line 104
    .line 105
    invoke-static {v9, v5}, Lqpg;->e(Ljava/lang/String;Lqpc;)V

    .line 106
    .line 107
    .line 108
    const-string v9, "CurrentHandlerModelProvisionedTag"

    .line 109
    .line 110
    invoke-static {v9, v6}, Lqpg;->e(Ljava/lang/String;Lqpc;)V

    .line 111
    .line 112
    .line 113
    const-string v6, "CurrentHandlerModelReadyTag"

    .line 114
    .line 115
    invoke-static {v6, v8}, Lqpg;->e(Ljava/lang/String;Lqpc;)V

    .line 116
    .line 117
    .line 118
    const-string v6, "HandlerEverProvisionedTag"

    .line 119
    .line 120
    invoke-static {v6, v7}, Lqpg;->e(Ljava/lang/String;Lqpc;)V

    .line 121
    .line 122
    .line 123
    invoke-static/range {v0 .. v5}, Lwyx;->v(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lwyx;

    .line 124
    .line 125
    .line 126
    move-result-object v0

    .line 127
    invoke-static {v0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 128
    .line 129
    .line 130
    move-result-object v0

    .line 131
    new-instance v1, Ljjr;

    .line 132
    .line 133
    const/16 v2, 0x11

    .line 134
    .line 135
    invoke-direct {v1, v2}, Ljjr;-><init>(I)V

    .line 136
    .line 137
    .line 138
    invoke-interface {v0, v1}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 139
    .line 140
    .line 141
    move-result-object v0

    .line 142
    sget-object v1, Lwwd;->a:Lj$/util/stream/Collector;

    .line 143
    .line 144
    invoke-interface {v0, v1}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 145
    .line 146
    .line 147
    move-result-object v0

    .line 148
    check-cast v0, Lwyx;

    .line 149
    .line 150
    sput-object v0, Lrcj;->k:Lwyx;

    .line 151
    .line 152
    new-instance v1, Lrby;

    .line 153
    .line 154
    invoke-direct {v1}, Ljava/lang/Object;-><init>()V

    .line 155
    .line 156
    .line 157
    sput-object v1, Lrcj;->l:Lqpl;

    .line 158
    .line 159
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 160
    .line 161
    .line 162
    move-result-object v1

    .line 163
    iget-object v1, v1, Lnqa;->c:Lycf;

    .line 164
    .line 165
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 166
    .line 167
    .line 168
    move-result v2

    .line 169
    const/4 v3, 0x0

    .line 170
    :goto_0
    if-ge v3, v2, :cond_0

    .line 171
    .line 172
    invoke-interface {v0, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 173
    .line 174
    .line 175
    move-result-object v4

    .line 176
    check-cast v4, Lqpd;

    .line 177
    .line 178
    invoke-virtual {v4, v1}, Lqpd;->e(Ljava/util/concurrent/Executor;)V

    .line 179
    .line 180
    .line 181
    add-int/lit8 v3, v3, 0x1

    .line 182
    .line 183
    goto :goto_0

    .line 184
    :cond_0
    sget-object v0, Lrcj;->l:Lqpl;

    .line 185
    .line 186
    const-class v2, Lrcb;

    .line 187
    .line 188
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 189
    .line 190
    .line 191
    move-result-object v3

    .line 192
    invoke-virtual {v3, v0, v2, v1}, Lqpm;->a(Lqpl;Ljava/lang/Class;Ljava/util/concurrent/Executor;)Lqph;

    .line 193
    .line 194
    .line 195
    sget-object v0, Lrbw;->a:Lomh;

    .line 196
    .line 197
    sget-object v2, Lrcj;->m:Lomg;

    .line 198
    .line 199
    invoke-interface {v0, v2, v1}, Lomh;->j(Lomf;Ljava/util/concurrent/Executor;)V

    .line 200
    .line 201
    .line 202
    sget-object v0, Lrcj;->c:Lqpc;

    .line 203
    .line 204
    invoke-static {v0}, Lqpg;->g(Lqpc;)Z

    .line 205
    .line 206
    .line 207
    sget-object v0, Lrcj;->d:Lqpc;

    .line 208
    .line 209
    invoke-static {v0}, Lqpg;->g(Lqpc;)Z

    .line 210
    .line 211
    .line 212
    return-void
.end method

.method public static a()V
    .locals 5

    .line 1
    invoke-static {}, Lrcj;->b()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    add-int/lit8 v0, v0, -0x1

    .line 6
    .line 7
    const/4 v1, 0x0

    .line 8
    const/4 v2, 0x2

    .line 9
    const/4 v3, 0x1

    .line 10
    if-eqz v0, :cond_2

    .line 11
    .line 12
    if-eq v0, v3, :cond_1

    .line 13
    .line 14
    if-eq v0, v2, :cond_0

    .line 15
    .line 16
    sget-object v4, Lrcj;->f:Lqpc;

    .line 17
    .line 18
    goto :goto_0

    .line 19
    :cond_0
    sget-object v4, Lrcj;->b:Lqpc;

    .line 20
    .line 21
    goto :goto_0

    .line 22
    :cond_1
    sget-object v4, Lrcj;->d:Lqpc;

    .line 23
    .line 24
    goto :goto_0

    .line 25
    :cond_2
    move-object v4, v1

    .line 26
    :goto_0
    if-eqz v4, :cond_3

    .line 27
    .line 28
    invoke-static {v4}, Lqpg;->f(Lqpc;)Z

    .line 29
    .line 30
    .line 31
    move-result v4

    .line 32
    if-eqz v4, :cond_3

    .line 33
    .line 34
    sget-object v4, Lrcj;->i:Lqpc;

    .line 35
    .line 36
    invoke-static {v4}, Lqpg;->g(Lqpc;)Z

    .line 37
    .line 38
    .line 39
    goto :goto_1

    .line 40
    :cond_3
    sget-object v4, Lrcj;->i:Lqpc;

    .line 41
    .line 42
    invoke-static {v4}, Lqpg;->h(Lqpc;)Z

    .line 43
    .line 44
    .line 45
    :goto_1
    if-eqz v0, :cond_6

    .line 46
    .line 47
    if-eq v0, v3, :cond_5

    .line 48
    .line 49
    if-eq v0, v2, :cond_4

    .line 50
    .line 51
    sget-object v1, Lrcj;->e:Lqpc;

    .line 52
    .line 53
    goto :goto_2

    .line 54
    :cond_4
    sget-object v1, Lrcj;->a:Lqpc;

    .line 55
    .line 56
    goto :goto_2

    .line 57
    :cond_5
    sget-object v1, Lrcj;->c:Lqpc;

    .line 58
    .line 59
    :cond_6
    :goto_2
    if-eqz v1, :cond_7

    .line 60
    .line 61
    invoke-static {v1}, Lqpg;->f(Lqpc;)Z

    .line 62
    .line 63
    .line 64
    move-result v0

    .line 65
    if-eqz v0, :cond_7

    .line 66
    .line 67
    sget-object v0, Lrcj;->g:Lqpc;

    .line 68
    .line 69
    invoke-static {v0}, Lqpg;->g(Lqpc;)Z

    .line 70
    .line 71
    .line 72
    goto :goto_3

    .line 73
    :cond_7
    sget-object v0, Lrcj;->g:Lqpc;

    .line 74
    .line 75
    invoke-static {v0}, Lqpg;->h(Lqpc;)Z

    .line 76
    .line 77
    .line 78
    :goto_3
    return-void
.end method

.method public static b()I
    .locals 2

    .line 1
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const-class v1, Lrcb;

    .line 6
    .line 7
    invoke-virtual {v0, v1}, Lqpm;->b(Ljava/lang/Class;)Lqpi;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    check-cast v0, Lrcb;

    .line 12
    .line 13
    const/4 v1, 0x1

    .line 14
    if-eqz v0, :cond_0

    .line 15
    .line 16
    iget v0, v0, Lrcb;->a:I

    .line 17
    .line 18
    if-eq v0, v1, :cond_0

    .line 19
    .line 20
    move v1, v0

    .line 21
    goto :goto_0

    .line 22
    :cond_0
    sget-object v0, Lrbw;->a:Lomh;

    .line 23
    .line 24
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 25
    .line 26
    .line 27
    move-result-object v0

    .line 28
    check-cast v0, Ljava/lang/Boolean;

    .line 29
    .line 30
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 31
    .line 32
    .line 33
    move-result v0

    .line 34
    if-nez v0, :cond_1

    .line 35
    .line 36
    const/4 v1, 0x2

    .line 37
    :cond_1
    :goto_0
    return v1
.end method

.method public static c(I)V
    .locals 4

    .line 1
    const-string v0, "ProofreadModelTag.notifyHandlerStart->NotificationCenter.notify"

    .line 2
    .line 3
    invoke-static {}, Lrcj;->b()I

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    if-eq v1, p0, :cond_0

    .line 8
    .line 9
    sget-object v1, Lrcj;->j:Ljava/lang/Object;

    .line 10
    .line 11
    monitor-enter v1

    .line 12
    :try_start_0
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 13
    .line 14
    .line 15
    move-result-object v2

    .line 16
    new-instance v3, Lrcb;

    .line 17
    .line 18
    invoke-direct {v3, p0}, Lrcb;-><init>(I)V

    .line 19
    .line 20
    .line 21
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 22
    .line 23
    .line 24
    :try_start_1
    invoke-virtual {v2, v3}, Lqpm;->k(Lqph;)Z
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 25
    .line 26
    .line 27
    :try_start_2
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 28
    .line 29
    .line 30
    monitor-exit v1

    .line 31
    :cond_0
    return-void

    .line 32
    :catchall_0
    move-exception p0

    .line 33
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 34
    .line 35
    .line 36
    throw p0

    .line 37
    :goto_0
    monitor-exit v1
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 38
    throw p0

    .line 39
    :catchall_1
    move-exception p0

    .line 40
    goto :goto_0
.end method

.method public static d(I)V
    .locals 4

    .line 1
    sget-object v0, Lrcj;->j:Ljava/lang/Object;

    .line 2
    .line 3
    const-string v1, "ProofreadModelTag.notifyHandlerStop->NotificationCenter.notify"

    .line 4
    .line 5
    monitor-enter v0

    .line 6
    :try_start_0
    invoke-static {}, Lrcj;->b()I

    .line 7
    .line 8
    .line 9
    move-result v2

    .line 10
    if-eq v2, p0, :cond_0

    .line 11
    .line 12
    monitor-exit v0

    .line 13
    goto :goto_0

    .line 14
    :cond_0
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    new-instance v2, Lrcb;

    .line 19
    .line 20
    const/4 v3, 0x1

    .line 21
    invoke-direct {v2, v3}, Lrcb;-><init>(I)V

    .line 22
    .line 23
    .line 24
    invoke-static {v1}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 25
    .line 26
    .line 27
    :try_start_1
    invoke-virtual {p0, v2}, Lqpm;->k(Lqph;)Z
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 28
    .line 29
    .line 30
    :try_start_2
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 31
    .line 32
    .line 33
    monitor-exit v0

    .line 34
    :goto_0
    return-void

    .line 35
    :catchall_0
    move-exception p0

    .line 36
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 37
    .line 38
    .line 39
    throw p0

    .line 40
    :goto_1
    monitor-exit v0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 41
    throw p0

    .line 42
    :catchall_1
    move-exception p0

    .line 43
    goto :goto_1
.end method
