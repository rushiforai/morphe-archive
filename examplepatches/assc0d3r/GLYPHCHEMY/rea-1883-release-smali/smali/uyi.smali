.class public final Luyi;
.super Luyq;
.source "PG"

# interfaces
.implements Luun;
.implements Luwi;


# instance fields
.field public final a:Luyt;

.field private final b:Landroid/content/Context;

.field private final c:Luzc;

.field private final d:Luyf;

.field private final e:Luyh;

.field private final f:Landroid/util/ArrayMap;

.field private final g:Luwg;

.field private final h:Lactd;

.field private final i:Lwrk;

.field private final j:Lucn;

.field private final k:Lucg;


# direct methods
.method public constructor <init>(Lvet;Landroid/content/Context;Lucg;Labso;Luyf;Lactd;Lactd;Ljava/util/concurrent/Executor;Luci;Lactd;Lucn;Luyt;Lwrk;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Luyq;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Landroid/util/ArrayMap;

    .line 5
    .line 6
    invoke-direct {v0}, Landroid/util/ArrayMap;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Luyi;->f:Landroid/util/ArrayMap;

    .line 10
    .line 11
    invoke-virtual {p1, p8, p4, p7}, Lvet;->d(Ljava/util/concurrent/Executor;Labso;Lactd;)Luwg;

    .line 12
    .line 13
    .line 14
    move-result-object p1

    .line 15
    iput-object p1, p0, Luyi;->g:Luwg;

    .line 16
    .line 17
    iput-object p2, p0, Luyi;->b:Landroid/content/Context;

    .line 18
    .line 19
    iput-object p3, p0, Luyi;->k:Lucg;

    .line 20
    .line 21
    iput-object p6, p0, Luyi;->h:Lactd;

    .line 22
    .line 23
    iput-object p5, p0, Luyi;->d:Luyf;

    .line 24
    .line 25
    iput-object p11, p0, Luyi;->j:Lucn;

    .line 26
    .line 27
    new-instance p1, Luyh;

    .line 28
    .line 29
    invoke-direct {p1, p2, v0, p10}, Luyh;-><init>(Landroid/content/Context;Landroid/util/ArrayMap;Lactd;)V

    .line 30
    .line 31
    .line 32
    iput-object p1, p0, Luyi;->e:Luyh;

    .line 33
    .line 34
    new-instance p2, Luzc;

    .line 35
    .line 36
    iget-object p3, p9, Luci;->b:Ljava/lang/Object;

    .line 37
    .line 38
    invoke-interface {p3}, Lactd;->get()Ljava/lang/Object;

    .line 39
    .line 40
    .line 41
    move-result-object p3

    .line 42
    invoke-virtual {p3}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 43
    .line 44
    .line 45
    iget-object p4, p9, Luci;->a:Ljava/lang/Object;

    .line 46
    .line 47
    invoke-interface {p4}, Lactd;->get()Ljava/lang/Object;

    .line 48
    .line 49
    .line 50
    move-result-object p4

    .line 51
    check-cast p4, Lycf;

    .line 52
    .line 53
    invoke-virtual {p4}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 54
    .line 55
    .line 56
    invoke-direct {p2, p3, p1}, Luzc;-><init>(Labso;Landroid/view/Window$OnFrameMetricsAvailableListener;)V

    .line 57
    .line 58
    .line 59
    iput-object p2, p0, Luyi;->c:Luzc;

    .line 60
    .line 61
    iput-object p12, p0, Luyi;->a:Luyt;

    .line 62
    .line 63
    sget p1, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 64
    .line 65
    const/16 p2, 0x1f

    .line 66
    .line 67
    if-ge p1, p2, :cond_0

    .line 68
    .line 69
    sget-object p13, Lwpr;->a:Lwpr;

    .line 70
    .line 71
    :cond_0
    iput-object p13, p0, Luyi;->i:Lwrk;

    .line 72
    .line 73
    return-void
.end method


# virtual methods
.method public final a(Lusg;)V
    .locals 3

    .line 1
    new-instance v0, Luyx;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/4 v2, 0x0

    .line 5
    invoke-direct {v0, v1, p1, v2}, Luyx;-><init>(Ljava/lang/String;Lusg;Z)V

    .line 6
    .line 7
    .line 8
    invoke-virtual {p0, v0}, Luyi;->b(Luyx;)V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public final b(Luyx;)V
    .locals 5

    .line 1
    iget-object v0, p0, Luyi;->g:Luwg;

    .line 2
    .line 3
    invoke-virtual {p1}, Luyx;->b()Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    invoke-virtual {v0, v1}, Luwg;->b(Ljava/lang/String;)Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-eqz v0, :cond_5

    .line 12
    .line 13
    iget-object v0, p0, Luyi;->f:Landroid/util/ArrayMap;

    .line 14
    .line 15
    monitor-enter v0

    .line 16
    :try_start_0
    invoke-virtual {v0}, Landroid/util/ArrayMap;->size()I

    .line 17
    .line 18
    .line 19
    move-result v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 20
    const-string v2, "FrameMetricServiceImpl.java"

    .line 21
    .line 22
    const/16 v3, 0x19

    .line 23
    .line 24
    if-lt v1, v3, :cond_0

    .line 25
    .line 26
    :try_start_1
    sget-object p0, Lusp;->a:Lxhg;

    .line 27
    .line 28
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 29
    .line 30
    .line 31
    move-result-object p0

    .line 32
    check-cast p0, Lxhd;

    .line 33
    .line 34
    const-string v1, "com/google/android/libraries/performance/primes/metrics/jank/FrameMetricServiceImpl"

    .line 35
    .line 36
    const-string v3, "start"

    .line 37
    .line 38
    const/16 v4, 0x9e

    .line 39
    .line 40
    invoke-interface {p0, v1, v3, v4, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 41
    .line 42
    .line 43
    move-result-object p0

    .line 44
    check-cast p0, Lxhd;

    .line 45
    .line 46
    const-string v1, "Too many concurrent measurements, ignoring %s"

    .line 47
    .line 48
    invoke-interface {p0, v1, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 49
    .line 50
    .line 51
    monitor-exit v0

    .line 52
    return-void

    .line 53
    :cond_0
    iget-object v1, p0, Luyi;->h:Lactd;

    .line 54
    .line 55
    check-cast v1, Luyl;

    .line 56
    .line 57
    invoke-virtual {v1}, Luyl;->a()Luyk;

    .line 58
    .line 59
    .line 60
    move-result-object v1

    .line 61
    invoke-virtual {v0, p1, v1}, Landroid/util/ArrayMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 62
    .line 63
    .line 64
    move-result-object v3

    .line 65
    check-cast v3, Luyk;

    .line 66
    .line 67
    if-eqz v3, :cond_1

    .line 68
    .line 69
    invoke-virtual {v0, p1, v3}, Landroid/util/ArrayMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 70
    .line 71
    .line 72
    sget-object p0, Lusp;->a:Lxhg;

    .line 73
    .line 74
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 75
    .line 76
    .line 77
    move-result-object p0

    .line 78
    check-cast p0, Lxhd;

    .line 79
    .line 80
    const-string v1, "com/google/android/libraries/performance/primes/metrics/jank/FrameMetricServiceImpl"

    .line 81
    .line 82
    const-string v3, "start"

    .line 83
    .line 84
    const/16 v4, 0xac

    .line 85
    .line 86
    invoke-interface {p0, v1, v3, v4, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 87
    .line 88
    .line 89
    move-result-object p0

    .line 90
    check-cast p0, Lxhd;

    .line 91
    .line 92
    const-string v1, "measurement already started: %s"

    .line 93
    .line 94
    invoke-interface {p0, v1, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 95
    .line 96
    .line 97
    monitor-exit v0

    .line 98
    goto :goto_0

    .line 99
    :cond_1
    iget-object v2, p0, Luyi;->i:Lwrk;

    .line 100
    .line 101
    invoke-virtual {v2}, Lwrk;->f()Z

    .line 102
    .line 103
    .line 104
    move-result v3

    .line 105
    const/4 v4, 0x1

    .line 106
    if-eqz v3, :cond_2

    .line 107
    .line 108
    invoke-virtual {v2}, Lwrk;->b()Ljava/lang/Object;

    .line 109
    .line 110
    .line 111
    move-result-object v2

    .line 112
    check-cast v2, Luzb;

    .line 113
    .line 114
    invoke-virtual {p1}, Luyx;->b()Ljava/lang/String;

    .line 115
    .line 116
    .line 117
    invoke-interface {v2}, Luzb;->a()Z

    .line 118
    .line 119
    .line 120
    move-result v2

    .line 121
    if-eqz v2, :cond_2

    .line 122
    .line 123
    iput-boolean v4, v1, Luyk;->p:Z

    .line 124
    .line 125
    :cond_2
    invoke-virtual {v0}, Landroid/util/ArrayMap;->size()I

    .line 126
    .line 127
    .line 128
    move-result v1

    .line 129
    if-ne v1, v4, :cond_3

    .line 130
    .line 131
    iget-object p0, p0, Luyi;->c:Luzc;

    .line 132
    .line 133
    invoke-virtual {p0}, Luzc;->g()V

    .line 134
    .line 135
    .line 136
    :cond_3
    invoke-virtual {p1}, Luyx;->b()Ljava/lang/String;

    .line 137
    .line 138
    .line 139
    move-result-object p0

    .line 140
    sget p1, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 141
    .line 142
    const/16 v1, 0x1d

    .line 143
    .line 144
    if-lt p1, v1, :cond_4

    .line 145
    .line 146
    invoke-static {}, Lck$$ExternalSyntheticApiModelOutline0;->m()Z

    .line 147
    .line 148
    .line 149
    move-result p1

    .line 150
    if-eqz p1, :cond_4

    .line 151
    .line 152
    sget-object p1, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 153
    .line 154
    const-string v1, "J<%s>"

    .line 155
    .line 156
    new-array v2, v4, [Ljava/lang/Object;

    .line 157
    .line 158
    const/4 v3, 0x0

    .line 159
    aput-object p0, v2, v3

    .line 160
    .line 161
    invoke-static {p1, v1, v2}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 162
    .line 163
    .line 164
    move-result-object p0

    .line 165
    const p1, 0x1505a658

    .line 166
    .line 167
    .line 168
    invoke-static {p0, p1}, Lck$$ExternalSyntheticApiModelOutline0;->m$1(Ljava/lang/String;I)V

    .line 169
    .line 170
    .line 171
    invoke-static {}, Landroid/os/Looper;->getMainLooper()Landroid/os/Looper;

    .line 172
    .line 173
    .line 174
    move-result-object p1

    .line 175
    invoke-virtual {p1}, Landroid/os/Looper;->getThread()Ljava/lang/Thread;

    .line 176
    .line 177
    .line 178
    move-result-object p1

    .line 179
    invoke-static {}, Ljava/lang/Thread;->currentThread()Ljava/lang/Thread;

    .line 180
    .line 181
    .line 182
    move-result-object v1

    .line 183
    if-ne p1, v1, :cond_4

    .line 184
    .line 185
    const-string p1, "#UIThread"

    .line 186
    .line 187
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 188
    .line 189
    .line 190
    move-result-object p0

    .line 191
    invoke-virtual {p0, p1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 192
    .line 193
    .line 194
    move-result-object p0

    .line 195
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    .line 196
    .line 197
    .line 198
    move-result p1

    .line 199
    const/16 v1, 0x7f

    .line 200
    .line 201
    if-gt p1, v1, :cond_4

    .line 202
    .line 203
    invoke-static {p0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 204
    .line 205
    .line 206
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 207
    .line 208
    .line 209
    :cond_4
    monitor-exit v0

    .line 210
    :cond_5
    :goto_0
    return-void

    .line 211
    :goto_1
    monitor-exit v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 212
    throw p0

    .line 213
    :catchall_0
    move-exception p0

    .line 214
    goto :goto_1
.end method

.method public final c(Luyv;)V
    .locals 3

    .line 1
    new-instance v0, Luyr;

    .line 2
    .line 3
    iget-object v1, p0, Luyi;->j:Lucn;

    .line 4
    .line 5
    iget-object v2, v1, Lucn;->b:Ljava/lang/Object;

    .line 6
    .line 7
    invoke-interface {v2}, Lactd;->get()Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object v2

    .line 11
    check-cast v2, Luyi;

    .line 12
    .line 13
    invoke-virtual {v2}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 14
    .line 15
    .line 16
    iget-object v1, v1, Lucn;->a:Ljava/lang/Object;

    .line 17
    .line 18
    invoke-interface {v1}, Lactd;->get()Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    move-result-object v1

    .line 22
    invoke-virtual {v1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 23
    .line 24
    .line 25
    iget-object p0, p0, Luyi;->e:Luyh;

    .line 26
    .line 27
    invoke-direct {v0, p0, v2, v1}, Luyr;-><init>(Landroid/view/Window$OnFrameMetricsAvailableListener;Luyi;Labso;)V

    .line 28
    .line 29
    .line 30
    iget-object p0, v0, Luyr;->a:Luyv;

    .line 31
    .line 32
    if-nez p0, :cond_0

    .line 33
    .line 34
    iput-object p1, v0, Luyr;->a:Luyv;

    .line 35
    .line 36
    check-cast p1, Lpkj;

    .line 37
    .line 38
    iget-object p0, p1, Lpkj;->d:Lcdc;

    .line 39
    .line 40
    invoke-virtual {p0, v0}, Lcdc;->a(Lcdg;)V

    .line 41
    .line 42
    .line 43
    return-void

    .line 44
    :cond_0
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 45
    .line 46
    const-string p1, "source is already attached"

    .line 47
    .line 48
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 49
    .line 50
    .line 51
    throw p0
.end method

.method public final d(Luyp;)V
    .locals 6

    .line 1
    iget-object v0, p1, Luyp;->b:Lusg;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/4 v2, 0x0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    new-instance v3, Luyx;

    .line 8
    .line 9
    invoke-direct {v3, v2, v0, v1}, Luyx;-><init>(Ljava/lang/String;Lusg;Z)V

    .line 10
    .line 11
    .line 12
    goto :goto_0

    .line 13
    :cond_0
    iget-object v0, p1, Luyp;->a:Ljava/lang/String;

    .line 14
    .line 15
    new-instance v3, Luyx;

    .line 16
    .line 17
    invoke-direct {v3, v0, v2, v1}, Luyx;-><init>(Ljava/lang/String;Lusg;Z)V

    .line 18
    .line 19
    .line 20
    :goto_0
    move-object v1, v3

    .line 21
    iget-object v2, p1, Luyp;->c:Lwrk;

    .line 22
    .line 23
    iget-object v3, p1, Luyp;->d:Lwrk;

    .line 24
    .line 25
    iget-object v4, p1, Luyp;->e:Lwrk;

    .line 26
    .line 27
    iget-object v5, p1, Luyp;->f:Lwrk;

    .line 28
    .line 29
    new-instance v0, Luym;

    .line 30
    .line 31
    invoke-direct/range {v0 .. v5}, Luym;-><init>(Luyx;Lwrk;Lwrk;Lwrk;Lwrk;)V

    .line 32
    .line 33
    .line 34
    invoke-virtual {p0, v0}, Luyi;->e(Luym;)V

    .line 35
    .line 36
    .line 37
    return-void
.end method

.method public final e(Luym;)V
    .locals 12

    .line 1
    iget-object v0, p0, Luyi;->g:Luwg;

    .line 2
    .line 3
    iget-object v0, v0, Luwg;->c:Lvbr;

    .line 4
    .line 5
    iget-boolean v1, v0, Lvbr;->b:Z

    .line 6
    .line 7
    iget-object v0, v0, Lvbr;->a:Lvbu;

    .line 8
    .line 9
    if-eqz v1, :cond_14

    .line 10
    .line 11
    iget-boolean v0, v0, Lvbu;->a:Z

    .line 12
    .line 13
    if-eqz v0, :cond_14

    .line 14
    .line 15
    iget-object v0, p0, Luyi;->f:Landroid/util/ArrayMap;

    .line 16
    .line 17
    monitor-enter v0

    .line 18
    :try_start_0
    iget-object v1, p1, Luym;->a:Luyx;

    .line 19
    .line 20
    invoke-virtual {v0, v1}, Landroid/util/ArrayMap;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    move-result-object v1

    .line 24
    check-cast v1, Luyk;

    .line 25
    .line 26
    invoke-virtual {v0}, Landroid/util/ArrayMap;->isEmpty()Z

    .line 27
    .line 28
    .line 29
    move-result v2

    .line 30
    if-eqz v2, :cond_0

    .line 31
    .line 32
    iget-object v2, p0, Luyi;->c:Luzc;

    .line 33
    .line 34
    invoke-virtual {v2}, Luzc;->j()V

    .line 35
    .line 36
    .line 37
    :cond_0
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 38
    if-nez v1, :cond_1

    .line 39
    .line 40
    sget-object p0, Lusp;->a:Lxhg;

    .line 41
    .line 42
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 43
    .line 44
    .line 45
    move-result-object p0

    .line 46
    check-cast p0, Lxhd;

    .line 47
    .line 48
    const-string v0, "com/google/android/libraries/performance/primes/metrics/jank/FrameMetricServiceImpl"

    .line 49
    .line 50
    const-string v1, "stopAsFuture"

    .line 51
    .line 52
    const/16 v2, 0xd7

    .line 53
    .line 54
    const-string v3, "FrameMetricServiceImpl.java"

    .line 55
    .line 56
    invoke-interface {p0, v0, v1, v2, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 57
    .line 58
    .line 59
    move-result-object p0

    .line 60
    check-cast p0, Lxhd;

    .line 61
    .line 62
    iget-object p1, p1, Luym;->a:Luyx;

    .line 63
    .line 64
    new-instance v0, Luuk;

    .line 65
    .line 66
    iget-object p1, p1, Luyx;->a:Lusg;

    .line 67
    .line 68
    invoke-direct {v0, p1}, Luuk;-><init>(Lusg;)V

    .line 69
    .line 70
    .line 71
    const-string p1, "Measurement not found: %s"

    .line 72
    .line 73
    invoke-interface {p0, p1, v0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 74
    .line 75
    .line 76
    sget-object p0, Lybx;->a:Lycb;

    .line 77
    .line 78
    return-void

    .line 79
    :cond_1
    iget-object v0, p0, Luyi;->a:Luyt;

    .line 80
    .line 81
    iget-object p1, p1, Luym;->a:Luyx;

    .line 82
    .line 83
    invoke-virtual {p1}, Luyx;->b()Ljava/lang/String;

    .line 84
    .line 85
    .line 86
    move-result-object v2

    .line 87
    sget v3, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 88
    .line 89
    const/16 v4, 0x1d

    .line 90
    .line 91
    const/4 v5, 0x0

    .line 92
    const/4 v6, 0x1

    .line 93
    if-lt v3, v4, :cond_3

    .line 94
    .line 95
    invoke-static {}, Lck$$ExternalSyntheticApiModelOutline0;->m()Z

    .line 96
    .line 97
    .line 98
    move-result v3

    .line 99
    if-eqz v3, :cond_3

    .line 100
    .line 101
    const-string v3, "FT#end"

    .line 102
    .line 103
    const-wide/16 v7, 0x0

    .line 104
    .line 105
    invoke-static {v2, v3, v7, v8}, Luyt;->a(Ljava/lang/String;Ljava/lang/String;J)V

    .line 106
    .line 107
    .line 108
    sget-object v3, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 109
    .line 110
    new-array v7, v6, [Ljava/lang/Object;

    .line 111
    .line 112
    aput-object v2, v7, v5

    .line 113
    .line 114
    const-string v8, "J<%s>"

    .line 115
    .line 116
    invoke-static {v3, v8, v7}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 117
    .line 118
    .line 119
    move-result-object v3

    .line 120
    const v7, 0x1505a658

    .line 121
    .line 122
    .line 123
    invoke-static {v3, v7}, Lck$$ExternalSyntheticApiModelOutline0;->m(Ljava/lang/String;I)V

    .line 124
    .line 125
    .line 126
    iget-object v3, v0, Luyt;->b:Lactd;

    .line 127
    .line 128
    invoke-interface {v3}, Lactd;->get()Ljava/lang/Object;

    .line 129
    .line 130
    .line 131
    move-result-object v3

    .line 132
    check-cast v3, Luyz;

    .line 133
    .line 134
    iget-object v3, v3, Luyz;->c:Laaxu;

    .line 135
    .line 136
    invoke-interface {v3}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 137
    .line 138
    .line 139
    move-result-object v3

    .line 140
    :goto_0
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 141
    .line 142
    .line 143
    move-result v7

    .line 144
    if-eqz v7, :cond_3

    .line 145
    .line 146
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 147
    .line 148
    .line 149
    move-result-object v7

    .line 150
    check-cast v7, Luyy;

    .line 151
    .line 152
    iget v8, v7, Luyy;->b:I

    .line 153
    .line 154
    invoke-static {v8}, La;->aJ(I)I

    .line 155
    .line 156
    .line 157
    move-result v8

    .line 158
    if-nez v8, :cond_2

    .line 159
    .line 160
    move v8, v6

    .line 161
    :cond_2
    add-int/lit8 v8, v8, -0x1

    .line 162
    .line 163
    packed-switch v8, :pswitch_data_0

    .line 164
    .line 165
    .line 166
    iget-object v7, v7, Luyy;->c:Ljava/lang/String;

    .line 167
    .line 168
    goto :goto_2

    .line 169
    :pswitch_0
    iget v8, v1, Luyk;->n:I

    .line 170
    .line 171
    goto :goto_1

    .line 172
    :pswitch_1
    iget v8, v1, Luyk;->l:I

    .line 173
    .line 174
    goto :goto_1

    .line 175
    :pswitch_2
    iget v8, v1, Luyk;->k:I

    .line 176
    .line 177
    goto :goto_1

    .line 178
    :pswitch_3
    iget v8, v1, Luyk;->j:I

    .line 179
    .line 180
    goto :goto_1

    .line 181
    :pswitch_4
    iget v8, v1, Luyk;->i:I

    .line 182
    .line 183
    goto :goto_1

    .line 184
    :pswitch_5
    iget v8, v1, Luyk;->g:I

    .line 185
    .line 186
    goto :goto_1

    .line 187
    :pswitch_6
    move v8, v5

    .line 188
    :goto_1
    iget-object v7, v7, Luyy;->c:Ljava/lang/String;

    .line 189
    .line 190
    const-string v9, "%EVENT_NAME%"

    .line 191
    .line 192
    invoke-virtual {v7, v9, v2}, Ljava/lang/String;->replace(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Ljava/lang/String;

    .line 193
    .line 194
    .line 195
    move-result-object v7

    .line 196
    int-to-long v8, v8

    .line 197
    invoke-static {v7, v8, v9}, Lck$$ExternalSyntheticApiModelOutline0;->m(Ljava/lang/String;J)V

    .line 198
    .line 199
    .line 200
    :goto_2
    goto :goto_0

    .line 201
    :cond_3
    iget v2, v1, Luyk;->i:I

    .line 202
    .line 203
    if-nez v2, :cond_4

    .line 204
    .line 205
    sget-object p0, Lybx;->a:Lycb;

    .line 206
    .line 207
    return-void

    .line 208
    :cond_4
    iget-object v2, v0, Luyt;->b:Lactd;

    .line 209
    .line 210
    invoke-interface {v2}, Lactd;->get()Ljava/lang/Object;

    .line 211
    .line 212
    .line 213
    move-result-object v3

    .line 214
    check-cast v3, Luyz;

    .line 215
    .line 216
    iget-boolean v3, v3, Luyz;->d:Z

    .line 217
    .line 218
    if-eqz v3, :cond_5

    .line 219
    .line 220
    iget-object v3, v0, Luyt;->c:Labso;

    .line 221
    .line 222
    invoke-interface {v3}, Labso;->get()Ljava/lang/Object;

    .line 223
    .line 224
    .line 225
    move-result-object v3

    .line 226
    check-cast v3, Luyo;

    .line 227
    .line 228
    sget-object v3, Ljava/util/concurrent/TimeUnit;->SECONDS:Ljava/util/concurrent/TimeUnit;

    .line 229
    .line 230
    iget v3, v1, Luyk;->n:I

    .line 231
    .line 232
    int-to-long v7, v3

    .line 233
    const-wide/16 v9, 0x2328

    .line 234
    .line 235
    cmp-long v3, v7, v9

    .line 236
    .line 237
    if-gtz v3, :cond_5

    .line 238
    .line 239
    iget v3, v1, Luyk;->g:I

    .line 240
    .line 241
    if-eqz v3, :cond_5

    .line 242
    .line 243
    iget-object v3, v0, Luyt;->a:Labso;

    .line 244
    .line 245
    invoke-interface {v3}, Labso;->get()Ljava/lang/Object;

    .line 246
    .line 247
    .line 248
    move-result-object v3

    .line 249
    check-cast v3, Luwn;

    .line 250
    .line 251
    sget-object v7, Lwpr;->a:Lwpr;

    .line 252
    .line 253
    invoke-interface {v2}, Lactd;->get()Ljava/lang/Object;

    .line 254
    .line 255
    .line 256
    move-result-object v2

    .line 257
    check-cast v2, Luyz;

    .line 258
    .line 259
    iget-object v2, v2, Luyz;->b:Ljava/lang/String;

    .line 260
    .line 261
    iget-object v0, v0, Luyt;->d:Landroid/content/Context;

    .line 262
    .line 263
    const-string v8, "%PACKAGE_NAME%"

    .line 264
    .line 265
    invoke-virtual {v0}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 266
    .line 267
    .line 268
    move-result-object v0

    .line 269
    invoke-virtual {v2, v8, v0}, Ljava/lang/String;->replace(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Ljava/lang/String;

    .line 270
    .line 271
    .line 272
    move-result-object v0

    .line 273
    invoke-virtual {v7, v0}, Lwrk;->d(Ljava/lang/Object;)Ljava/lang/Object;

    .line 274
    .line 275
    .line 276
    invoke-virtual {v3, v0}, Luwn;->a(Ljava/lang/String;)V

    .line 277
    .line 278
    .line 279
    :cond_5
    iget-object v0, v1, Luyk;->c:Lmph;

    .line 280
    .line 281
    iget-wide v2, v1, Luyk;->d:J

    .line 282
    .line 283
    invoke-interface {v0}, Lmph;->a()J

    .line 284
    .line 285
    .line 286
    move-result-wide v7

    .line 287
    sub-long/2addr v7, v2

    .line 288
    sget-object v0, Ladqx;->a:Ladqx;

    .line 289
    .line 290
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 291
    .line 292
    .line 293
    move-result-object v0

    .line 294
    check-cast v0, Laaxb;

    .line 295
    .line 296
    invoke-virtual {v0}, Laawz;->O()V

    .line 297
    .line 298
    .line 299
    iget-object v2, v0, Laaxb;->b:Laaxe;

    .line 300
    .line 301
    check-cast v2, Ladqx;

    .line 302
    .line 303
    iget v3, v2, Ladqx;->b:I

    .line 304
    .line 305
    or-int/lit8 v3, v3, 0x10

    .line 306
    .line 307
    iput v3, v2, Ladqx;->b:I

    .line 308
    .line 309
    long-to-int v3, v7

    .line 310
    add-int/2addr v3, v6

    .line 311
    iput v3, v2, Ladqx;->g:I

    .line 312
    .line 313
    iget v2, v1, Luyk;->g:I

    .line 314
    .line 315
    invoke-virtual {v0}, Laawz;->O()V

    .line 316
    .line 317
    .line 318
    iget-object v3, v0, Laaxb;->b:Laaxe;

    .line 319
    .line 320
    check-cast v3, Ladqx;

    .line 321
    .line 322
    iget v7, v3, Ladqx;->b:I

    .line 323
    .line 324
    or-int/2addr v7, v6

    .line 325
    iput v7, v3, Ladqx;->b:I

    .line 326
    .line 327
    iput v2, v3, Ladqx;->c:I

    .line 328
    .line 329
    iget v2, v1, Luyk;->i:I

    .line 330
    .line 331
    invoke-virtual {v0}, Laawz;->O()V

    .line 332
    .line 333
    .line 334
    iget-object v3, v0, Laaxb;->b:Laaxe;

    .line 335
    .line 336
    check-cast v3, Ladqx;

    .line 337
    .line 338
    iget v7, v3, Ladqx;->b:I

    .line 339
    .line 340
    or-int/lit8 v7, v7, 0x2

    .line 341
    .line 342
    iput v7, v3, Ladqx;->b:I

    .line 343
    .line 344
    iput v2, v3, Ladqx;->d:I

    .line 345
    .line 346
    iget v2, v1, Luyk;->j:I

    .line 347
    .line 348
    invoke-virtual {v0}, Laawz;->O()V

    .line 349
    .line 350
    .line 351
    iget-object v3, v0, Laaxb;->b:Laaxe;

    .line 352
    .line 353
    check-cast v3, Ladqx;

    .line 354
    .line 355
    iget v7, v3, Ladqx;->b:I

    .line 356
    .line 357
    or-int/lit8 v7, v7, 0x4

    .line 358
    .line 359
    iput v7, v3, Ladqx;->b:I

    .line 360
    .line 361
    iput v2, v3, Ladqx;->e:I

    .line 362
    .line 363
    iget v2, v1, Luyk;->l:I

    .line 364
    .line 365
    invoke-virtual {v0}, Laawz;->O()V

    .line 366
    .line 367
    .line 368
    iget-object v3, v0, Laaxb;->b:Laaxe;

    .line 369
    .line 370
    check-cast v3, Ladqx;

    .line 371
    .line 372
    iget v7, v3, Ladqx;->b:I

    .line 373
    .line 374
    or-int/lit8 v7, v7, 0x20

    .line 375
    .line 376
    iput v7, v3, Ladqx;->b:I

    .line 377
    .line 378
    iput v2, v3, Ladqx;->h:I

    .line 379
    .line 380
    iget v2, v1, Luyk;->n:I

    .line 381
    .line 382
    invoke-virtual {v0}, Laawz;->O()V

    .line 383
    .line 384
    .line 385
    iget-object v3, v0, Laaxb;->b:Laaxe;

    .line 386
    .line 387
    check-cast v3, Ladqx;

    .line 388
    .line 389
    iget v7, v3, Ladqx;->b:I

    .line 390
    .line 391
    or-int/lit8 v7, v7, 0x40

    .line 392
    .line 393
    iput v7, v3, Ladqx;->b:I

    .line 394
    .line 395
    iput v2, v3, Ladqx;->i:I

    .line 396
    .line 397
    iget v2, v1, Luyk;->k:I

    .line 398
    .line 399
    invoke-virtual {v0}, Laawz;->O()V

    .line 400
    .line 401
    .line 402
    iget-object v3, v0, Laaxb;->b:Laaxe;

    .line 403
    .line 404
    check-cast v3, Ladqx;

    .line 405
    .line 406
    iget v7, v3, Ladqx;->b:I

    .line 407
    .line 408
    or-int/lit8 v7, v7, 0x8

    .line 409
    .line 410
    iput v7, v3, Ladqx;->b:I

    .line 411
    .line 412
    iput v2, v3, Ladqx;->f:I

    .line 413
    .line 414
    iget-boolean v2, v1, Luyk;->p:Z

    .line 415
    .line 416
    if-eqz v2, :cond_6

    .line 417
    .line 418
    iget-boolean v2, v1, Luyk;->q:Z

    .line 419
    .line 420
    if-nez v2, :cond_6

    .line 421
    .line 422
    iget-wide v2, v1, Luyk;->r:J

    .line 423
    .line 424
    const-wide/32 v7, 0xf4240

    .line 425
    .line 426
    .line 427
    div-long/2addr v2, v7

    .line 428
    invoke-virtual {v0}, Laawz;->O()V

    .line 429
    .line 430
    .line 431
    iget-object v7, v0, Laaxb;->b:Laaxe;

    .line 432
    .line 433
    check-cast v7, Ladqx;

    .line 434
    .line 435
    iget v8, v7, Ladqx;->b:I

    .line 436
    .line 437
    or-int/lit16 v8, v8, 0x1000

    .line 438
    .line 439
    iput v8, v7, Ladqx;->b:I

    .line 440
    .line 441
    long-to-int v2, v2

    .line 442
    iput v2, v7, Ladqx;->p:I

    .line 443
    .line 444
    :cond_6
    iget v2, v1, Luyk;->o:I

    .line 445
    .line 446
    const/high16 v3, -0x80000000

    .line 447
    .line 448
    if-eq v2, v3, :cond_c

    .line 449
    .line 450
    iget-object v3, v1, Luyk;->f:[I

    .line 451
    .line 452
    sget-object v7, Luyk;->b:[I

    .line 453
    .line 454
    sget-object v8, Ladrc;->a:Ladrc;

    .line 455
    .line 456
    invoke-virtual {v8}, Laaxe;->n()Laawz;

    .line 457
    .line 458
    .line 459
    move-result-object v8

    .line 460
    move v9, v5

    .line 461
    :goto_3
    const/16 v10, 0x34

    .line 462
    .line 463
    if-ge v9, v10, :cond_a

    .line 464
    .line 465
    aget v10, v7, v9

    .line 466
    .line 467
    if-le v10, v2, :cond_7

    .line 468
    .line 469
    invoke-virtual {v8, v5}, Laawz;->db(I)V

    .line 470
    .line 471
    .line 472
    add-int/2addr v2, v6

    .line 473
    invoke-virtual {v8, v2}, Laawz;->da(I)V

    .line 474
    .line 475
    .line 476
    invoke-virtual {v8}, Laawz;->J()Laaxe;

    .line 477
    .line 478
    .line 479
    move-result-object v2

    .line 480
    check-cast v2, Ladrc;

    .line 481
    .line 482
    goto :goto_4

    .line 483
    :cond_7
    aget v10, v3, v9

    .line 484
    .line 485
    if-gtz v10, :cond_8

    .line 486
    .line 487
    if-lez v9, :cond_9

    .line 488
    .line 489
    add-int/lit8 v11, v9, -0x1

    .line 490
    .line 491
    aget v11, v3, v11

    .line 492
    .line 493
    if-lez v11, :cond_9

    .line 494
    .line 495
    :cond_8
    invoke-virtual {v8, v10}, Laawz;->db(I)V

    .line 496
    .line 497
    .line 498
    aget v10, v7, v9

    .line 499
    .line 500
    invoke-virtual {v8, v10}, Laawz;->da(I)V

    .line 501
    .line 502
    .line 503
    :cond_9
    add-int/lit8 v9, v9, 0x1

    .line 504
    .line 505
    goto :goto_3

    .line 506
    :cond_a
    const/16 v7, 0x33

    .line 507
    .line 508
    aget v3, v3, v7

    .line 509
    .line 510
    if-lez v3, :cond_b

    .line 511
    .line 512
    add-int/2addr v2, v6

    .line 513
    invoke-virtual {v8, v2}, Laawz;->da(I)V

    .line 514
    .line 515
    .line 516
    invoke-virtual {v8, v5}, Laawz;->db(I)V

    .line 517
    .line 518
    .line 519
    :cond_b
    invoke-virtual {v8}, Laawz;->J()Laaxe;

    .line 520
    .line 521
    .line 522
    move-result-object v2

    .line 523
    check-cast v2, Ladrc;

    .line 524
    .line 525
    :goto_4
    invoke-virtual {v0}, Laawz;->O()V

    .line 526
    .line 527
    .line 528
    iget-object v3, v0, Laaxb;->b:Laaxe;

    .line 529
    .line 530
    check-cast v3, Ladqx;

    .line 531
    .line 532
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 533
    .line 534
    .line 535
    iput-object v2, v3, Ladqx;->o:Ladrc;

    .line 536
    .line 537
    iget v2, v3, Ladqx;->b:I

    .line 538
    .line 539
    or-int/lit16 v2, v2, 0x800

    .line 540
    .line 541
    iput v2, v3, Ladqx;->b:I

    .line 542
    .line 543
    iget v2, v1, Luyk;->h:I

    .line 544
    .line 545
    invoke-virtual {v0}, Laawz;->O()V

    .line 546
    .line 547
    .line 548
    iget-object v3, v0, Laaxb;->b:Laaxe;

    .line 549
    .line 550
    check-cast v3, Ladqx;

    .line 551
    .line 552
    iget v7, v3, Ladqx;->b:I

    .line 553
    .line 554
    or-int/lit16 v7, v7, 0x200

    .line 555
    .line 556
    iput v7, v3, Ladqx;->b:I

    .line 557
    .line 558
    iput v2, v3, Ladqx;->m:I

    .line 559
    .line 560
    iget v2, v1, Luyk;->m:I

    .line 561
    .line 562
    invoke-virtual {v0}, Laawz;->O()V

    .line 563
    .line 564
    .line 565
    iget-object v3, v0, Laaxb;->b:Laaxe;

    .line 566
    .line 567
    check-cast v3, Ladqx;

    .line 568
    .line 569
    iget v7, v3, Ladqx;->b:I

    .line 570
    .line 571
    or-int/lit16 v7, v7, 0x400

    .line 572
    .line 573
    iput v7, v3, Ladqx;->b:I

    .line 574
    .line 575
    iput v2, v3, Ladqx;->n:I

    .line 576
    .line 577
    :cond_c
    move v2, v5

    .line 578
    :goto_5
    if-ge v2, v4, :cond_10

    .line 579
    .line 580
    add-int/lit8 v3, v2, 0x1

    .line 581
    .line 582
    iget-object v7, v1, Luyk;->e:[I

    .line 583
    .line 584
    aget v8, v7, v2

    .line 585
    .line 586
    if-lez v8, :cond_f

    .line 587
    .line 588
    sget-object v8, Ladqw;->a:Ladqw;

    .line 589
    .line 590
    invoke-virtual {v8}, Laaxe;->n()Laawz;

    .line 591
    .line 592
    .line 593
    move-result-object v8

    .line 594
    aget v7, v7, v2

    .line 595
    .line 596
    invoke-virtual {v8}, Laawz;->O()V

    .line 597
    .line 598
    .line 599
    iget-object v9, v8, Laawz;->b:Laaxe;

    .line 600
    .line 601
    check-cast v9, Ladqw;

    .line 602
    .line 603
    iget v10, v9, Ladqw;->b:I

    .line 604
    .line 605
    or-int/2addr v10, v6

    .line 606
    iput v10, v9, Ladqw;->b:I

    .line 607
    .line 608
    iput v7, v9, Ladqw;->c:I

    .line 609
    .line 610
    sget-object v7, Luyk;->a:[I

    .line 611
    .line 612
    aget v2, v7, v2

    .line 613
    .line 614
    invoke-virtual {v8}, Laawz;->O()V

    .line 615
    .line 616
    .line 617
    iget-object v9, v8, Laawz;->b:Laaxe;

    .line 618
    .line 619
    check-cast v9, Ladqw;

    .line 620
    .line 621
    iget v10, v9, Ladqw;->b:I

    .line 622
    .line 623
    or-int/lit8 v10, v10, 0x2

    .line 624
    .line 625
    iput v10, v9, Ladqw;->b:I

    .line 626
    .line 627
    iput v2, v9, Ladqw;->d:I

    .line 628
    .line 629
    if-ge v3, v4, :cond_d

    .line 630
    .line 631
    aget v2, v7, v3

    .line 632
    .line 633
    add-int/lit8 v2, v2, -0x1

    .line 634
    .line 635
    invoke-virtual {v8}, Laawz;->O()V

    .line 636
    .line 637
    .line 638
    iget-object v7, v8, Laawz;->b:Laaxe;

    .line 639
    .line 640
    check-cast v7, Ladqw;

    .line 641
    .line 642
    iget v9, v7, Ladqw;->b:I

    .line 643
    .line 644
    or-int/lit8 v9, v9, 0x4

    .line 645
    .line 646
    iput v9, v7, Ladqw;->b:I

    .line 647
    .line 648
    iput v2, v7, Ladqw;->e:I

    .line 649
    .line 650
    :cond_d
    invoke-virtual {v0}, Laawz;->O()V

    .line 651
    .line 652
    .line 653
    iget-object v2, v0, Laaxb;->b:Laaxe;

    .line 654
    .line 655
    check-cast v2, Ladqx;

    .line 656
    .line 657
    invoke-virtual {v8}, Laawz;->J()Laaxe;

    .line 658
    .line 659
    .line 660
    move-result-object v7

    .line 661
    check-cast v7, Ladqw;

    .line 662
    .line 663
    invoke-static {v7}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 664
    .line 665
    .line 666
    iget-object v8, v2, Ladqx;->k:Laaxu;

    .line 667
    .line 668
    invoke-interface {v8}, Laaxu;->c()Z

    .line 669
    .line 670
    .line 671
    move-result v9

    .line 672
    if-nez v9, :cond_e

    .line 673
    .line 674
    invoke-interface {v8}, Laaxu;->size()I

    .line 675
    .line 676
    .line 677
    move-result v9

    .line 678
    shl-int/2addr v9, v6

    .line 679
    invoke-interface {v8, v9}, Laaxu;->e(I)Laaxu;

    .line 680
    .line 681
    .line 682
    move-result-object v8

    .line 683
    iput-object v8, v2, Ladqx;->k:Laaxu;

    .line 684
    .line 685
    :cond_e
    iget-object v2, v2, Ladqx;->k:Laaxu;

    .line 686
    .line 687
    invoke-interface {v2, v7}, Laaxu;->add(Ljava/lang/Object;)Z

    .line 688
    .line 689
    .line 690
    :cond_f
    move v2, v3

    .line 691
    goto :goto_5

    .line 692
    :cond_10
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 693
    .line 694
    .line 695
    move-result-object v0

    .line 696
    check-cast v0, Ladqx;

    .line 697
    .line 698
    invoke-virtual {v0}, Laaxe;->q()Laawz;

    .line 699
    .line 700
    .line 701
    move-result-object v0

    .line 702
    check-cast v0, Laaxb;

    .line 703
    .line 704
    iget-object v1, p0, Luyi;->b:Landroid/content/Context;

    .line 705
    .line 706
    invoke-static {v1}, Luyg;->a(Landroid/content/Context;)Lwrk;

    .line 707
    .line 708
    .line 709
    move-result-object v1

    .line 710
    invoke-virtual {v1}, Lwrk;->f()Z

    .line 711
    .line 712
    .line 713
    move-result v2

    .line 714
    if-eqz v2, :cond_11

    .line 715
    .line 716
    invoke-virtual {v1}, Lwrk;->b()Ljava/lang/Object;

    .line 717
    .line 718
    .line 719
    move-result-object v1

    .line 720
    check-cast v1, Ljava/lang/Float;

    .line 721
    .line 722
    invoke-virtual {v1}, Ljava/lang/Float;->intValue()I

    .line 723
    .line 724
    .line 725
    move-result v1

    .line 726
    invoke-virtual {v0}, Laawz;->O()V

    .line 727
    .line 728
    .line 729
    iget-object v2, v0, Laaxb;->b:Laaxe;

    .line 730
    .line 731
    check-cast v2, Ladqx;

    .line 732
    .line 733
    iget v3, v2, Ladqx;->b:I

    .line 734
    .line 735
    or-int/lit16 v3, v3, 0x100

    .line 736
    .line 737
    iput v3, v2, Ladqx;->b:I

    .line 738
    .line 739
    iput v1, v2, Ladqx;->l:I

    .line 740
    .line 741
    :cond_11
    iget-object p0, p0, Luyi;->g:Luwg;

    .line 742
    .line 743
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 744
    .line 745
    .line 746
    move-result-object v0

    .line 747
    check-cast v0, Ladqx;

    .line 748
    .line 749
    invoke-static {}, Luwd;->a()Luwc;

    .line 750
    .line 751
    .line 752
    move-result-object v1

    .line 753
    sget-object v2, Ladrf;->a:Ladrf;

    .line 754
    .line 755
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 756
    .line 757
    .line 758
    move-result-object v2

    .line 759
    invoke-virtual {v2}, Laawz;->O()V

    .line 760
    .line 761
    .line 762
    iget-object v3, v2, Laawz;->b:Laaxe;

    .line 763
    .line 764
    check-cast v3, Ladrf;

    .line 765
    .line 766
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 767
    .line 768
    .line 769
    iput-object v0, v3, Ladrf;->k:Ladqx;

    .line 770
    .line 771
    iget v0, v3, Ladrf;->b:I

    .line 772
    .line 773
    or-int/lit16 v0, v0, 0x200

    .line 774
    .line 775
    iput v0, v3, Ladrf;->b:I

    .line 776
    .line 777
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 778
    .line 779
    .line 780
    move-result-object v0

    .line 781
    check-cast v0, Ladrf;

    .line 782
    .line 783
    invoke-virtual {v1, v0}, Luwc;->g(Ladrf;)V

    .line 784
    .line 785
    .line 786
    const/4 v0, 0x0

    .line 787
    iput-object v0, v1, Luwc;->b:Ladpo;

    .line 788
    .line 789
    iget-boolean v2, p1, Luyx;->b:Z

    .line 790
    .line 791
    if-ne v6, v2, :cond_12

    .line 792
    .line 793
    const-string v0, "Activity"

    .line 794
    .line 795
    :cond_12
    iput-object v0, v1, Luwc;->c:Ljava/lang/String;

    .line 796
    .line 797
    invoke-virtual {p1}, Luyx;->b()Ljava/lang/String;

    .line 798
    .line 799
    .line 800
    move-result-object v0

    .line 801
    iput-object v0, v1, Luwc;->a:Ljava/lang/String;

    .line 802
    .line 803
    iget-object p1, p1, Luyx;->a:Lusg;

    .line 804
    .line 805
    if-eqz p1, :cond_13

    .line 806
    .line 807
    move v5, v6

    .line 808
    :cond_13
    invoke-virtual {v1, v5}, Luwc;->d(Z)V

    .line 809
    .line 810
    .line 811
    invoke-virtual {v1}, Luwc;->a()Luwd;

    .line 812
    .line 813
    .line 814
    move-result-object p1

    .line 815
    invoke-virtual {p0, p1}, Luwg;->a(Luwd;)Lycb;

    .line 816
    .line 817
    .line 818
    goto :goto_7

    .line 819
    :goto_6
    :try_start_1
    monitor-exit v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 820
    throw p0

    .line 821
    :catchall_0
    move-exception p0

    .line 822
    goto :goto_6

    .line 823
    :cond_14
    sget-object p0, Lybx;->a:Lycb;

    .line 824
    .line 825
    :goto_7
    return-void

    .line 826
    nop

    .line 827
    :pswitch_data_0
    .packed-switch 0x1
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method

.method public final g(Lusg;)V
    .locals 1

    .line 1
    iget-object p0, p0, Luyi;->f:Landroid/util/ArrayMap;

    .line 2
    .line 3
    monitor-enter p0

    .line 4
    :try_start_0
    new-instance p1, Ljst;

    .line 5
    .line 6
    const/16 v0, 0x8

    .line 7
    .line 8
    invoke-direct {p1, v0}, Ljst;-><init>(I)V

    .line 9
    .line 10
    .line 11
    invoke-static {p0, p1}, Lj$/util/Map$-EL;->forEach(Ljava/util/Map;Ljava/util/function/BiConsumer;)V

    .line 12
    .line 13
    .line 14
    invoke-virtual {p0}, Landroid/util/ArrayMap;->clear()V

    .line 15
    .line 16
    .line 17
    monitor-exit p0

    .line 18
    return-void

    .line 19
    :goto_0
    monitor-exit p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 20
    throw p1

    .line 21
    :catchall_0
    move-exception p1

    .line 22
    goto :goto_0
.end method

.method public final synthetic j(Lusg;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final k()V
    .locals 2

    .line 1
    iget-object v0, p0, Luyi;->k:Lucg;

    .line 2
    .line 3
    iget-object v1, p0, Luyi;->c:Luzc;

    .line 4
    .line 5
    invoke-virtual {v0, v1}, Lucg;->p(Luux;)V

    .line 6
    .line 7
    .line 8
    iget-object p0, p0, Luyi;->d:Luyf;

    .line 9
    .line 10
    invoke-virtual {v0, p0}, Lucg;->p(Luux;)V

    .line 11
    .line 12
    .line 13
    return-void
.end method
