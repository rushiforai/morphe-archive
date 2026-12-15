.class public final Lfph;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lfpj;


# static fields
.field public static final a:Lxhg;


# instance fields
.field public volatile b:Lfza;

.field public volatile c:Ljcc;

.field private volatile d:Lyce;

.field private volatile e:Lycb;

.field private final f:Lphm;

.field private final g:Lomj;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/badwordchecker/datamanager/BadWordDataManager"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lfph;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>()V
    .locals 4

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    sget-object v0, Lybx;->a:Lycb;

    .line 5
    .line 6
    iput-object v0, p0, Lfph;->e:Lycb;

    .line 7
    .line 8
    new-instance v0, Ljcc;

    .line 9
    .line 10
    sget-object v1, Lfyv;->a:Lfyv;

    .line 11
    .line 12
    sget-object v2, Lxei;->b:Lwze;

    .line 13
    .line 14
    const/4 v3, 0x1

    .line 15
    invoke-direct {v0, v1, v2, v3}, Ljcc;-><init>(Lfyv;Lwze;I)V

    .line 16
    .line 17
    .line 18
    iput-object v0, p0, Lfph;->c:Ljcc;

    .line 19
    .line 20
    new-instance v0, Lfpg;

    .line 21
    .line 22
    invoke-direct {v0, p0}, Lfpg;-><init>(Lfph;)V

    .line 23
    .line 24
    .line 25
    iput-object v0, p0, Lfph;->f:Lphm;

    .line 26
    .line 27
    new-instance v0, Lhmt;

    .line 28
    .line 29
    invoke-direct {v0, p0, v3}, Lhmt;-><init>(Lfph;I)V

    .line 30
    .line 31
    .line 32
    iput-object v0, p0, Lfph;->g:Lomj;

    .line 33
    .line 34
    return-void
.end method


# virtual methods
.method public final a(Lskw;)Ljava/io/File;
    .locals 2

    .line 1
    iget-object p0, p0, Lfph;->c:Ljcc;

    .line 2
    .line 3
    iget-object v0, p0, Ljcc;->a:Ljava/lang/Object;

    .line 4
    .line 5
    check-cast v0, Lwze;

    .line 6
    .line 7
    invoke-virtual {v0}, Lwze;->f()Lxaf;

    .line 8
    .line 9
    .line 10
    move-result-object v1

    .line 11
    invoke-virtual {p1, v1}, Lskw;->j(Ljava/util/Collection;)Lskw;

    .line 12
    .line 13
    .line 14
    move-result-object p1

    .line 15
    const/4 v1, 0x0

    .line 16
    if-eqz p1, :cond_1

    .line 17
    .line 18
    invoke-virtual {v0, p1}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    move-result-object p1

    .line 22
    check-cast p1, Ljava/lang/String;

    .line 23
    .line 24
    if-eqz p1, :cond_1

    .line 25
    .line 26
    iget-object p0, p0, Ljcc;->b:Ljava/lang/Object;

    .line 27
    .line 28
    check-cast p0, Lfyv;

    .line 29
    .line 30
    invoke-virtual {p0, p1}, Lfyv;->c(Ljava/lang/String;)Lfyw;

    .line 31
    .line 32
    .line 33
    move-result-object p0

    .line 34
    invoke-virtual {p0}, Lfyw;->b()Ljava/io/File;

    .line 35
    .line 36
    .line 37
    move-result-object p0

    .line 38
    if-eqz p0, :cond_0

    .line 39
    .line 40
    invoke-virtual {p0}, Ljava/io/File;->isFile()Z

    .line 41
    .line 42
    .line 43
    move-result p1

    .line 44
    if-nez p1, :cond_0

    .line 45
    .line 46
    invoke-virtual {p0}, Ljava/io/File;->isDirectory()Z

    .line 47
    .line 48
    .line 49
    move-result p1

    .line 50
    if-eqz p1, :cond_1

    .line 51
    .line 52
    invoke-virtual {p0}, Ljava/io/File;->listFiles()[Ljava/io/File;

    .line 53
    .line 54
    .line 55
    move-result-object p0

    .line 56
    if-eqz p0, :cond_1

    .line 57
    .line 58
    array-length p1, p0

    .line 59
    const/4 v0, 0x1

    .line 60
    if-ne p1, v0, :cond_1

    .line 61
    .line 62
    const/4 p1, 0x0

    .line 63
    aget-object v0, p0, p1

    .line 64
    .line 65
    invoke-virtual {v0}, Ljava/io/File;->isFile()Z

    .line 66
    .line 67
    .line 68
    move-result v0

    .line 69
    if-eqz v0, :cond_1

    .line 70
    .line 71
    aget-object v1, p0, p1

    .line 72
    .line 73
    goto :goto_0

    .line 74
    :cond_0
    move-object v1, p0

    .line 75
    :cond_1
    :goto_0
    return-object v1
.end method

.method public final declared-synchronized b()V
    .locals 10

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lfph;->e:Lycb;

    .line 3
    .line 4
    invoke-interface {v0}, Lycb;->isDone()Z

    .line 5
    .line 6
    .line 7
    move-result v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 8
    if-nez v0, :cond_0

    .line 9
    .line 10
    monitor-exit p0

    .line 11
    return-void

    .line 12
    :cond_0
    :try_start_1
    invoke-static {}, Lphn;->a()Lwyx;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    invoke-static {v0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    new-instance v1, Lfoh;

    .line 21
    .line 22
    const/4 v2, 0x4

    .line 23
    invoke-direct {v1, v2}, Lfoh;-><init>(I)V

    .line 24
    .line 25
    .line 26
    invoke-interface {v0, v1}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 27
    .line 28
    .line 29
    move-result-object v0

    .line 30
    sget-object v1, Lwwd;->a:Lj$/util/stream/Collector;

    .line 31
    .line 32
    invoke-interface {v0, v1}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 33
    .line 34
    .line 35
    move-result-object v0

    .line 36
    check-cast v0, Lwyx;

    .line 37
    .line 38
    invoke-static {}, Lukh;->j()Lukg;

    .line 39
    .line 40
    .line 41
    move-result-object v1

    .line 42
    sget-object v3, Lfpi;->a:Lomh;

    .line 43
    .line 44
    invoke-interface {v3}, Lomh;->g()Ljava/lang/Object;

    .line 45
    .line 46
    .line 47
    move-result-object v3

    .line 48
    check-cast v3, Ljava/lang/String;

    .line 49
    .line 50
    iput-object v3, v1, Lukg;->a:Ljava/lang/String;

    .line 51
    .line 52
    const/4 v3, 0x2

    .line 53
    invoke-virtual {v1, v3}, Lukg;->g(I)V

    .line 54
    .line 55
    .line 56
    invoke-virtual {v1, v3}, Lukg;->d(I)V

    .line 57
    .line 58
    .line 59
    invoke-virtual {v1}, Lukg;->a()Lukh;

    .line 60
    .line 61
    .line 62
    move-result-object v1

    .line 63
    iget-object v4, p0, Lfph;->b:Lfza;

    .line 64
    .line 65
    sget-object v5, Lfpi;->b:Lomh;

    .line 66
    .line 67
    invoke-interface {v5}, Lomh;->g()Ljava/lang/Object;

    .line 68
    .line 69
    .line 70
    move-result-object v5

    .line 71
    check-cast v5, Ljava/lang/Long;

    .line 72
    .line 73
    invoke-virtual {v5}, Ljava/lang/Long;->intValue()I

    .line 74
    .line 75
    .line 76
    move-result v5

    .line 77
    const-string v6, "bad_word"

    .line 78
    .line 79
    invoke-interface {v4, v6, v5, v1}, Lfza;->i(Ljava/lang/String;ILukh;)Lycb;

    .line 80
    .line 81
    .line 82
    move-result-object v1

    .line 83
    sget-object v4, Lukc;->a:Lukc;

    .line 84
    .line 85
    new-instance v4, Labyt;

    .line 86
    .line 87
    invoke-direct {v4}, Ljava/lang/Object;-><init>()V

    .line 88
    .line 89
    .line 90
    const-string v5, "language_tags"

    .line 91
    .line 92
    invoke-virtual {v4, v5, v0}, Labyt;->h(Ljava/lang/String;Ljava/lang/Object;)V

    .line 93
    .line 94
    .line 95
    invoke-virtual {v4}, Labyt;->e()Lukc;

    .line 96
    .line 97
    .line 98
    move-result-object v4

    .line 99
    sget-object v5, Lfph;->a:Lxhg;

    .line 100
    .line 101
    invoke-virtual {v5}, Lxgw;->b()Lxhu;

    .line 102
    .line 103
    .line 104
    move-result-object v5

    .line 105
    check-cast v5, Lxhd;

    .line 106
    .line 107
    const-string v6, "com/google/android/apps/inputmethod/libs/badwordchecker/datamanager/BadWordDataManager"

    .line 108
    .line 109
    const-string v7, "sync"

    .line 110
    .line 111
    const-string v8, "BadWordDataManager.java"

    .line 112
    .line 113
    const/16 v9, 0xc8

    .line 114
    .line 115
    invoke-interface {v5, v6, v7, v9, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 116
    .line 117
    .line 118
    move-result-object v5

    .line 119
    check-cast v5, Lxhd;

    .line 120
    .line 121
    invoke-static {v0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 122
    .line 123
    .line 124
    move-result-object v0

    .line 125
    new-instance v6, Lfoh;

    .line 126
    .line 127
    const/4 v7, 0x3

    .line 128
    invoke-direct {v6, v7}, Lfoh;-><init>(I)V

    .line 129
    .line 130
    .line 131
    invoke-interface {v0, v6}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 132
    .line 133
    .line 134
    move-result-object v0

    .line 135
    const-string v6, ","

    .line 136
    .line 137
    invoke-static {v6}, Lj$/util/stream/Collectors;->joining(Ljava/lang/CharSequence;)Lj$/util/stream/Collector;

    .line 138
    .line 139
    .line 140
    move-result-object v6

    .line 141
    invoke-interface {v0, v6}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 142
    .line 143
    .line 144
    move-result-object v0

    .line 145
    const-string v6, "Sync languages: %s"

    .line 146
    .line 147
    invoke-interface {v5, v6, v0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 148
    .line 149
    .line 150
    invoke-static {v1}, Lybv;->v(Lycb;)Lybv;

    .line 151
    .line 152
    .line 153
    move-result-object v0

    .line 154
    new-instance v1, Lepo;

    .line 155
    .line 156
    invoke-direct {v1, p0, v4, v2}, Lepo;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 157
    .line 158
    .line 159
    iget-object v2, p0, Lfph;->d:Lyce;

    .line 160
    .line 161
    invoke-virtual {v0, v1, v2}, Lybv;->x(Lyah;Ljava/util/concurrent/Executor;)Lybv;

    .line 162
    .line 163
    .line 164
    move-result-object v0

    .line 165
    new-instance v1, Lepm;

    .line 166
    .line 167
    const/16 v2, 0xf

    .line 168
    .line 169
    invoke-direct {v1, p0, v2}, Lepm;-><init>(Ljava/lang/Object;I)V

    .line 170
    .line 171
    .line 172
    iget-object v2, p0, Lfph;->d:Lyce;

    .line 173
    .line 174
    invoke-virtual {v0, v1, v2}, Lybv;->x(Lyah;Ljava/util/concurrent/Executor;)Lybv;

    .line 175
    .line 176
    .line 177
    move-result-object v0

    .line 178
    new-instance v1, Lfdi;

    .line 179
    .line 180
    const/16 v2, 0x9

    .line 181
    .line 182
    invoke-direct {v1, p0, v2}, Lfdi;-><init>(Ljava/lang/Object;I)V

    .line 183
    .line 184
    .line 185
    iget-object v2, p0, Lfph;->d:Lyce;

    .line 186
    .line 187
    invoke-virtual {v0, v1, v2}, Lybv;->w(Lwqz;Ljava/util/concurrent/Executor;)Lybv;

    .line 188
    .line 189
    .line 190
    move-result-object v0

    .line 191
    iput-object v0, p0, Lfph;->e:Lycb;

    .line 192
    .line 193
    iget-object v0, p0, Lfph;->e:Lycb;

    .line 194
    .line 195
    new-instance v1, Lfli;

    .line 196
    .line 197
    invoke-direct {v1, p0, v3}, Lfli;-><init>(Lfph;I)V

    .line 198
    .line 199
    .line 200
    iget-object v2, p0, Lfph;->d:Lyce;

    .line 201
    .line 202
    invoke-static {v0, v1, v2}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 203
    .line 204
    .line 205
    monitor-exit p0

    .line 206
    return-void

    .line 207
    :goto_0
    :try_start_2
    monitor-exit p0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 208
    throw v0

    .line 209
    :catchall_0
    move-exception v0

    .line 210
    goto :goto_0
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
    .locals 2

    .line 1
    const-string p2, "BadWordDataManager.onCreate"

    .line 2
    .line 3
    invoke-static {p2}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    iget-object p2, p0, Lfph;->d:Lyce;

    .line 7
    .line 8
    if-nez p2, :cond_0

    .line 9
    .line 10
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 11
    .line 12
    .line 13
    move-result-object p2

    .line 14
    iget-object p2, p2, Lnqa;->c:Lycf;

    .line 15
    .line 16
    iput-object p2, p0, Lfph;->d:Lyce;

    .line 17
    .line 18
    :cond_0
    iget-object p2, p0, Lfph;->b:Lfza;

    .line 19
    .line 20
    if-nez p2, :cond_1

    .line 21
    .line 22
    invoke-static {p1}, Lfyz;->a(Landroid/content/Context;)Lfza;

    .line 23
    .line 24
    .line 25
    move-result-object p1

    .line 26
    iput-object p1, p0, Lfph;->b:Lfza;

    .line 27
    .line 28
    :cond_1
    iget-object p1, p0, Lfph;->b:Lfza;

    .line 29
    .line 30
    const-string p2, "bad_word"

    .line 31
    .line 32
    new-instance v0, Lfzs;

    .line 33
    .line 34
    invoke-direct {v0, p2}, Lfzs;-><init>(Ljava/lang/String;)V

    .line 35
    .line 36
    .line 37
    const/16 p2, 0x12c

    .line 38
    .line 39
    iput p2, v0, Lfzs;->e:I

    .line 40
    .line 41
    iput p2, v0, Lfzs;->f:I

    .line 42
    .line 43
    new-instance p2, Lfzt;

    .line 44
    .line 45
    invoke-direct {p2, v0}, Lfzt;-><init>(Lfzs;)V

    .line 46
    .line 47
    .line 48
    invoke-interface {p1, p2}, Lfza;->n(Lfzt;)V

    .line 49
    .line 50
    .line 51
    iget-object p1, p0, Lfph;->f:Lphm;

    .line 52
    .line 53
    iget-object p2, p0, Lfph;->d:Lyce;

    .line 54
    .line 55
    invoke-virtual {p1, p2}, Lphm;->d(Ljava/util/concurrent/Executor;)V

    .line 56
    .line 57
    .line 58
    iget-object p1, p0, Lfph;->g:Lomj;

    .line 59
    .line 60
    const/4 p2, 0x2

    .line 61
    new-array p2, p2, [Lomh;

    .line 62
    .line 63
    sget-object v0, Lfpi;->a:Lomh;

    .line 64
    .line 65
    const/4 v1, 0x0

    .line 66
    aput-object v0, p2, v1

    .line 67
    .line 68
    sget-object v0, Lfpi;->b:Lomh;

    .line 69
    .line 70
    const/4 v1, 0x1

    .line 71
    aput-object v0, p2, v1

    .line 72
    .line 73
    invoke-static {p1, p2}, Lomk;->k(Lomj;[Lomh;)V

    .line 74
    .line 75
    .line 76
    invoke-virtual {p0}, Lfph;->b()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 77
    .line 78
    .line 79
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 80
    .line 81
    .line 82
    return-void

    .line 83
    :catchall_0
    move-exception p0

    .line 84
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 85
    .line 86
    .line 87
    throw p0
.end method

.method public final gc()V
    .locals 1

    .line 1
    const-string v0, "BadWordDataManager.onDestroy"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    iget-object v0, p0, Lfph;->g:Lomj;

    .line 7
    .line 8
    invoke-static {v0}, Lomk;->l(Lomj;)V

    .line 9
    .line 10
    .line 11
    iget-object v0, p0, Lfph;->f:Lphm;

    .line 12
    .line 13
    invoke-virtual {v0}, Lphm;->f()V

    .line 14
    .line 15
    .line 16
    monitor-enter p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 17
    :try_start_1
    iget-object v0, p0, Lfph;->c:Ljcc;

    .line 18
    .line 19
    invoke-static {v0}, Lnia;->a(Ljava/lang/AutoCloseable;)V

    .line 20
    .line 21
    .line 22
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 23
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 24
    .line 25
    .line 26
    return-void

    .line 27
    :goto_0
    :try_start_2
    monitor-exit p0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 28
    :try_start_3
    throw v0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 29
    :catchall_0
    move-exception v0

    .line 30
    goto :goto_0

    .line 31
    :catchall_1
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
