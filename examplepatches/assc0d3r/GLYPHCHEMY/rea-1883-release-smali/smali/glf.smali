.class public Lglf;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lgks;
.implements Lqkk;


# static fields
.field public static final a:Lxhg;

.field public static final b:Lgld;


# instance fields
.field public final c:Landroid/content/Context;

.field public final d:Lqhw;

.field public final e:Ljava/util/concurrent/atomic/AtomicReference;

.field public final f:Lyce;

.field public final g:Ljava/io/File;

.field public final h:Lglr;

.field public final i:Ljava/util/concurrent/atomic/AtomicLong;

.field public final j:Ljava/util/concurrent/atomic/AtomicLong;

.field public final k:Llut;

.field private final l:Lqco;

.field private final m:Lqpl;

.field private final n:Ladxy;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/expression/contentcache/ContentCacheModule"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lglf;->a:Lxhg;

    .line 8
    .line 9
    new-instance v0, Lgld;

    .line 10
    .line 11
    sget-object v1, Lgle;->a:Lgle;

    .line 12
    .line 13
    sget-object v2, Lgma;->a:Lgma;

    .line 14
    .line 15
    invoke-direct {v0, v1, v2}, Lgld;-><init>(Lgle;Lgma;)V

    .line 16
    .line 17
    .line 18
    sput-object v0, Lglf;->b:Lgld;

    .line 19
    .line 20
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lqhw;)V
    .locals 7

    .line 1
    invoke-static {p1}, Lglr;->c(Landroid/content/Context;)Lglr;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    new-instance v1, Llut;

    .line 6
    .line 7
    const/4 v2, 0x0

    .line 8
    invoke-direct {v1, v2}, Llut;-><init>([C)V

    .line 9
    .line 10
    .line 11
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 12
    .line 13
    .line 14
    move-result-object v2

    .line 15
    const/16 v3, 0x13

    .line 16
    .line 17
    invoke-virtual {v2, v3}, Lnqa;->b(I)Lycf;

    .line 18
    .line 19
    .line 20
    move-result-object v2

    .line 21
    new-instance v3, Ljava/io/File;

    .line 22
    .line 23
    new-instance v4, Ljava/io/File;

    .line 24
    .line 25
    invoke-virtual {p1}, Landroid/content/Context;->getFilesDir()Ljava/io/File;

    .line 26
    .line 27
    .line 28
    move-result-object v5

    .line 29
    const-string v6, "contentsuggestion"

    .line 30
    .line 31
    invoke-direct {v4, v5, v6}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 32
    .line 33
    .line 34
    const-string v5, "keyword_images_mapping"

    .line 35
    .line 36
    invoke-direct {v3, v4, v5}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 37
    .line 38
    .line 39
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 40
    .line 41
    .line 42
    new-instance v4, Ljava/util/concurrent/atomic/AtomicReference;

    .line 43
    .line 44
    sget-object v5, Lglf;->b:Lgld;

    .line 45
    .line 46
    invoke-direct {v4, v5}, Ljava/util/concurrent/atomic/AtomicReference;-><init>(Ljava/lang/Object;)V

    .line 47
    .line 48
    .line 49
    iput-object v4, p0, Lglf;->e:Ljava/util/concurrent/atomic/AtomicReference;

    .line 50
    .line 51
    new-instance v4, Ljava/util/concurrent/atomic/AtomicLong;

    .line 52
    .line 53
    const-wide/16 v5, 0x0

    .line 54
    .line 55
    invoke-direct {v4, v5, v6}, Ljava/util/concurrent/atomic/AtomicLong;-><init>(J)V

    .line 56
    .line 57
    .line 58
    iput-object v4, p0, Lglf;->i:Ljava/util/concurrent/atomic/AtomicLong;

    .line 59
    .line 60
    new-instance v4, Ljava/util/concurrent/atomic/AtomicLong;

    .line 61
    .line 62
    invoke-direct {v4, v5, v6}, Ljava/util/concurrent/atomic/AtomicLong;-><init>(J)V

    .line 63
    .line 64
    .line 65
    iput-object v4, p0, Lglf;->j:Ljava/util/concurrent/atomic/AtomicLong;

    .line 66
    .line 67
    new-instance v4, Lglb;

    .line 68
    .line 69
    invoke-direct {v4, p0}, Lglb;-><init>(Lglf;)V

    .line 70
    .line 71
    .line 72
    iput-object v4, p0, Lglf;->l:Lqco;

    .line 73
    .line 74
    new-instance v4, Lgla;

    .line 75
    .line 76
    invoke-direct {v4, p0}, Lgla;-><init>(Lglf;)V

    .line 77
    .line 78
    .line 79
    iput-object v4, p0, Lglf;->m:Lqpl;

    .line 80
    .line 81
    new-instance v4, Ladxy;

    .line 82
    .line 83
    invoke-direct {v4, p0}, Ladxy;-><init>(Ljava/lang/Object;)V

    .line 84
    .line 85
    .line 86
    iput-object v4, p0, Lglf;->n:Ladxy;

    .line 87
    .line 88
    iput-object p1, p0, Lglf;->c:Landroid/content/Context;

    .line 89
    .line 90
    iput-object p2, p0, Lglf;->d:Lqhw;

    .line 91
    .line 92
    iput-object v0, p0, Lglf;->h:Lglr;

    .line 93
    .line 94
    iput-object v1, p0, Lglf;->k:Llut;

    .line 95
    .line 96
    iput-object v2, p0, Lglf;->f:Lyce;

    .line 97
    .line 98
    iput-object v3, p0, Lglf;->g:Ljava/io/File;

    .line 99
    .line 100
    return-void
.end method

.method private static d(Ljava/util/concurrent/Callable;Ljava/util/concurrent/Executor;)Lorm;
    .locals 0

    .line 1
    :try_start_0
    invoke-static {p0, p1}, Lorm;->n(Ljava/util/concurrent/Callable;Ljava/util/concurrent/Executor;)Lorm;

    .line 2
    .line 3
    .line 4
    move-result-object p0
    :try_end_0
    .catch Ljava/util/concurrent/RejectedExecutionException; {:try_start_0 .. :try_end_0} :catch_0

    .line 5
    goto :goto_0

    .line 6
    :catch_0
    move-exception p0

    .line 7
    invoke-static {p0}, Lorm;->k(Ljava/lang/Throwable;)Lorm;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    :goto_0
    return-object p0
.end method


# virtual methods
.method public final a(Ljava/lang/String;)Lwyx;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final b()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final c(Lgld;)V
    .locals 3

    .line 1
    new-instance v0, Lgld;

    .line 2
    .line 3
    sget-object v1, Lgle;->b:Lgle;

    .line 4
    .line 5
    sget-object v2, Lgma;->a:Lgma;

    .line 6
    .line 7
    invoke-direct {v0, v1, v2}, Lgld;-><init>(Lgle;Lgma;)V

    .line 8
    .line 9
    .line 10
    iget-object v1, p0, Lglf;->e:Ljava/util/concurrent/atomic/AtomicReference;

    .line 11
    .line 12
    invoke-static {v1, p1, v0}, La;->m(Ljava/util/concurrent/atomic/AtomicReference;Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 13
    .line 14
    .line 15
    move-result p1

    .line 16
    if-eqz p1, :cond_0

    .line 17
    .line 18
    new-instance p1, Lgkz;

    .line 19
    .line 20
    invoke-direct {p1, p0}, Lgkz;-><init>(Lglf;)V

    .line 21
    .line 22
    .line 23
    iget-object v1, p0, Lglf;->f:Lyce;

    .line 24
    .line 25
    invoke-static {p1, v1}, Lglf;->d(Ljava/util/concurrent/Callable;Ljava/util/concurrent/Executor;)Lorm;

    .line 26
    .line 27
    .line 28
    move-result-object p1

    .line 29
    new-instance v1, Lglc;

    .line 30
    .line 31
    invoke-direct {v1, p0, v0}, Lglc;-><init>(Lglf;Lgld;)V

    .line 32
    .line 33
    .line 34
    sget-object p0, Lyav;->a:Lyav;

    .line 35
    .line 36
    invoke-virtual {p1, v1, p0}, Lorm;->F(Lybn;Ljava/util/concurrent/Executor;)V

    .line 37
    .line 38
    .line 39
    :cond_0
    return-void
.end method

.method public final dump(Landroid/util/Printer;Z)V
    .locals 5

    .line 1
    iget-object v0, p0, Lglf;->e:Ljava/util/concurrent/atomic/AtomicReference;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lgld;

    .line 8
    .line 9
    iget-object v1, v0, Lgld;->b:Lgma;

    .line 10
    .line 11
    iget-object v0, v0, Lgld;->a:Lgle;

    .line 12
    .line 13
    invoke-virtual {v0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    const-string v2, "cacheState = "

    .line 18
    .line 19
    invoke-virtual {v2, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    invoke-interface {p1, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 24
    .line 25
    .line 26
    iget-object v0, v1, Lgma;->c:Lwyz;

    .line 27
    .line 28
    iget v2, v0, Lwzu;->size:I

    .line 29
    .line 30
    new-instance v3, Ljava/lang/StringBuilder;

    .line 31
    .line 32
    const-string v4, "keywordToImagesMapping().size() = "

    .line 33
    .line 34
    invoke-direct {v3, v4}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 35
    .line 36
    .line 37
    invoke-virtual {v3, v2}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 38
    .line 39
    .line 40
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 41
    .line 42
    .line 43
    move-result-object v2

    .line 44
    invoke-interface {p1, v2}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 45
    .line 46
    .line 47
    iget-object v1, v1, Lgma;->b:Lwze;

    .line 48
    .line 49
    invoke-virtual {v1}, Lwze;->size()I

    .line 50
    .line 51
    .line 52
    move-result v1

    .line 53
    new-instance v2, Ljava/lang/StringBuilder;

    .line 54
    .line 55
    const-string v3, "keywordToTimestampMapping().size() = "

    .line 56
    .line 57
    invoke-direct {v2, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 58
    .line 59
    .line 60
    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 61
    .line 62
    .line 63
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 64
    .line 65
    .line 66
    move-result-object v1

    .line 67
    invoke-interface {p1, v1}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 68
    .line 69
    .line 70
    iget-object v1, p0, Lglf;->i:Ljava/util/concurrent/atomic/AtomicLong;

    .line 71
    .line 72
    invoke-virtual {v1}, Ljava/util/concurrent/atomic/AtomicLong;->get()J

    .line 73
    .line 74
    .line 75
    move-result-wide v1

    .line 76
    new-instance v3, Ljava/lang/StringBuilder;

    .line 77
    .line 78
    const-string v4, "hitCount = "

    .line 79
    .line 80
    invoke-direct {v3, v4}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 81
    .line 82
    .line 83
    invoke-virtual {v3, v1, v2}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    .line 84
    .line 85
    .line 86
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 87
    .line 88
    .line 89
    move-result-object v1

    .line 90
    invoke-interface {p1, v1}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 91
    .line 92
    .line 93
    iget-object v1, p0, Lglf;->j:Ljava/util/concurrent/atomic/AtomicLong;

    .line 94
    .line 95
    invoke-virtual {v1}, Ljava/util/concurrent/atomic/AtomicLong;->get()J

    .line 96
    .line 97
    .line 98
    move-result-wide v1

    .line 99
    new-instance v3, Ljava/lang/StringBuilder;

    .line 100
    .line 101
    const-string v4, "missCount = "

    .line 102
    .line 103
    invoke-direct {v3, v4}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 104
    .line 105
    .line 106
    invoke-virtual {v3, v1, v2}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    .line 107
    .line 108
    .line 109
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 110
    .line 111
    .line 112
    move-result-object v1

    .line 113
    invoke-interface {p1, v1}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 114
    .line 115
    .line 116
    new-instance v1, Ljava/io/File;

    .line 117
    .line 118
    new-instance v2, Ljava/io/File;

    .line 119
    .line 120
    iget-object v3, p0, Lglf;->c:Landroid/content/Context;

    .line 121
    .line 122
    invoke-virtual {v3}, Landroid/content/Context;->getFilesDir()Ljava/io/File;

    .line 123
    .line 124
    .line 125
    move-result-object v3

    .line 126
    const-string v4, "contentsuggestion"

    .line 127
    .line 128
    invoke-direct {v2, v3, v4}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 129
    .line 130
    .line 131
    const-string v3, "keywords_requiring_update"

    .line 132
    .line 133
    invoke-direct {v1, v2, v3}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 134
    .line 135
    .line 136
    iget-object p0, p0, Lglf;->d:Lqhw;

    .line 137
    .line 138
    invoke-static {v1, p0}, Lgmc;->a(Ljava/io/File;Lqhw;)Lxaf;

    .line 139
    .line 140
    .line 141
    move-result-object p0

    .line 142
    if-nez p2, :cond_0

    .line 143
    .line 144
    const/16 p2, 0x2c

    .line 145
    .line 146
    invoke-static {p2}, Lwrg;->d(C)Lwrg;

    .line 147
    .line 148
    .line 149
    move-result-object v1

    .line 150
    invoke-virtual {v0}, Lwzu;->r()Lxaf;

    .line 151
    .line 152
    .line 153
    move-result-object v0

    .line 154
    invoke-virtual {v1, v0}, Lwrg;->b(Ljava/lang/Iterable;)Ljava/lang/String;

    .line 155
    .line 156
    .line 157
    move-result-object v0

    .line 158
    const-string v1, "keywords = "

    .line 159
    .line 160
    invoke-virtual {v1, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 161
    .line 162
    .line 163
    move-result-object v0

    .line 164
    invoke-interface {p1, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 165
    .line 166
    .line 167
    invoke-static {p2}, Lwrg;->d(C)Lwrg;

    .line 168
    .line 169
    .line 170
    move-result-object p2

    .line 171
    invoke-virtual {p2, p0}, Lwrg;->b(Ljava/lang/Iterable;)Ljava/lang/String;

    .line 172
    .line 173
    .line 174
    move-result-object p0

    .line 175
    const-string p2, "keywordsRequiringDownload = "

    .line 176
    .line 177
    invoke-virtual {p2, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 178
    .line 179
    .line 180
    move-result-object p0

    .line 181
    invoke-interface {p1, p0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 182
    .line 183
    .line 184
    goto :goto_0

    .line 185
    :cond_0
    invoke-virtual {p0}, Lxaf;->size()I

    .line 186
    .line 187
    .line 188
    move-result p0

    .line 189
    new-instance p2, Ljava/lang/StringBuilder;

    .line 190
    .line 191
    const-string v0, "keywordsRequiringDownload.size() = "

    .line 192
    .line 193
    invoke-direct {p2, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 194
    .line 195
    .line 196
    invoke-virtual {p2, p0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 197
    .line 198
    .line 199
    invoke-virtual {p2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 200
    .line 201
    .line 202
    move-result-object p0

    .line 203
    invoke-interface {p1, p0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 204
    .line 205
    .line 206
    :goto_0
    return-void
.end method

.method public final synthetic dump(Loby;Landroid/util/Printer;Z)V
    .locals 0

    const/4 p1, 0x0

    .line 207
    invoke-interface {p0, p2, p1}, Lobz;->dump(Landroid/util/Printer;Z)V

    return-void
.end method

.method public final gb(Landroid/content/Context;Lqkv;)V
    .locals 5

    .line 1
    const-string p1, "ContentCacheModule.onCreate"

    .line 2
    .line 3
    invoke-static {p1}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string p1, "ContentCacheModule.java"

    .line 7
    .line 8
    :try_start_0
    sget-object p2, Lglf;->a:Lxhg;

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
    const-string v0, "com/google/android/apps/inputmethod/libs/expression/contentcache/ContentCacheModule"

    .line 17
    .line 18
    const-string v1, "onCreate"

    .line 19
    .line 20
    const/16 v2, 0xc2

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
    const-string p2, "ContentCacheModule is created."

    .line 29
    .line 30
    invoke-interface {p1, p2}, Lxhd;->t(Ljava/lang/String;)V

    .line 31
    .line 32
    .line 33
    iget-object p1, p0, Lglf;->l:Lqco;

    .line 34
    .line 35
    sget-object p2, Lyav;->a:Lyav;

    .line 36
    .line 37
    invoke-virtual {p1, p2}, Lqco;->d(Ljava/util/concurrent/Executor;)V

    .line 38
    .line 39
    .line 40
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 41
    .line 42
    .line 43
    move-result-object p1

    .line 44
    iget-object p2, p0, Lglf;->m:Lqpl;

    .line 45
    .line 46
    const-class v0, Lgmd;

    .line 47
    .line 48
    sget-object v1, Lnqi;->b:Lnqi;

    .line 49
    .line 50
    invoke-virtual {p1, p2, v0, v1}, Lqpm;->a(Lqpl;Ljava/lang/Class;Ljava/util/concurrent/Executor;)Lqph;

    .line 51
    .line 52
    .line 53
    iget-object p1, p0, Lglf;->h:Lglr;

    .line 54
    .line 55
    iget-object p2, p0, Lglf;->n:Ladxy;

    .line 56
    .line 57
    const-string v0, "ContentCacheSuperpacksManager.java"

    .line 58
    .line 59
    iget-object p1, p1, Lglr;->g:Ljava/util/Set;

    .line 60
    .line 61
    monitor-enter p1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 62
    :try_start_1
    invoke-interface {p1, p2}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 63
    .line 64
    .line 65
    move-result v1

    .line 66
    if-nez v1, :cond_0

    .line 67
    .line 68
    sget-object v1, Lglr;->a:Lxhg;

    .line 69
    .line 70
    invoke-virtual {v1}, Lxgw;->d()Lxhu;

    .line 71
    .line 72
    .line 73
    move-result-object v1

    .line 74
    check-cast v1, Lxhd;

    .line 75
    .line 76
    const-string v2, "com/google/android/apps/inputmethod/libs/expression/contentcache/ContentCacheSuperpacksManager"

    .line 77
    .line 78
    const-string v3, "registerListener"

    .line 79
    .line 80
    const/16 v4, 0x131

    .line 81
    .line 82
    invoke-interface {v1, v2, v3, v4, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 83
    .line 84
    .line 85
    move-result-object v0

    .line 86
    check-cast v0, Lxhd;

    .line 87
    .line 88
    const-string v1, "Listener %s is already registered."

    .line 89
    .line 90
    invoke-interface {v0, v1, p2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 91
    .line 92
    .line 93
    :cond_0
    monitor-exit p1
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 94
    :try_start_2
    iget-object p1, p0, Lglf;->e:Ljava/util/concurrent/atomic/AtomicReference;

    .line 95
    .line 96
    invoke-virtual {p1}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 97
    .line 98
    .line 99
    move-result-object p1

    .line 100
    check-cast p1, Lgld;

    .line 101
    .line 102
    invoke-virtual {p0, p1}, Lglf;->c(Lgld;)V

    .line 103
    .line 104
    .line 105
    iget-object p1, p0, Lglf;->h:Lglr;

    .line 106
    .line 107
    invoke-virtual {p1}, Lglr;->d()Lwrk;

    .line 108
    .line 109
    .line 110
    move-result-object p1

    .line 111
    invoke-virtual {p1}, Lwrk;->f()Z

    .line 112
    .line 113
    .line 114
    move-result p2

    .line 115
    if-eqz p2, :cond_1

    .line 116
    .line 117
    iget-object p2, p0, Lglf;->f:Lyce;

    .line 118
    .line 119
    new-instance v0, Lgky;

    .line 120
    .line 121
    invoke-direct {v0, p0, p1}, Lgky;-><init>(Lglf;Lwrk;)V

    .line 122
    .line 123
    .line 124
    invoke-interface {p2, v0}, Lyce;->hV(Ljava/lang/Runnable;)Lycb;
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 125
    .line 126
    .line 127
    :cond_1
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 128
    .line 129
    .line 130
    return-void

    .line 131
    :goto_0
    :try_start_3
    monitor-exit p1
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 132
    :try_start_4
    throw p0
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 133
    :catchall_0
    move-exception p0

    .line 134
    goto :goto_0

    .line 135
    :catchall_1
    move-exception p0

    .line 136
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 137
    .line 138
    .line 139
    throw p0
.end method

.method public final gc()V
    .locals 6

    .line 1
    const-string v0, "ContentCacheModule.onDestroy"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    iget-object v0, p0, Lglf;->l:Lqco;

    .line 7
    .line 8
    invoke-virtual {v0}, Lqco;->e()V

    .line 9
    .line 10
    .line 11
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    iget-object v1, p0, Lglf;->m:Lqpl;

    .line 16
    .line 17
    const-class v2, Lgmd;

    .line 18
    .line 19
    invoke-virtual {v0, v1, v2}, Lqpm;->g(Lqpl;Ljava/lang/Class;)V

    .line 20
    .line 21
    .line 22
    iget-object v0, p0, Lglf;->h:Lglr;

    .line 23
    .line 24
    iget-object p0, p0, Lglf;->n:Ladxy;

    .line 25
    .line 26
    const-string v1, "ContentCacheSuperpacksManager.java"

    .line 27
    .line 28
    iget-object v0, v0, Lglr;->g:Ljava/util/Set;

    .line 29
    .line 30
    monitor-enter v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 31
    :try_start_1
    invoke-interface {v0, p0}, Ljava/util/Set;->remove(Ljava/lang/Object;)Z

    .line 32
    .line 33
    .line 34
    move-result v2

    .line 35
    if-nez v2, :cond_0

    .line 36
    .line 37
    sget-object v2, Lglr;->a:Lxhg;

    .line 38
    .line 39
    invoke-virtual {v2}, Lxgw;->d()Lxhu;

    .line 40
    .line 41
    .line 42
    move-result-object v2

    .line 43
    check-cast v2, Lxhd;

    .line 44
    .line 45
    const-string v3, "com/google/android/apps/inputmethod/libs/expression/contentcache/ContentCacheSuperpacksManager"

    .line 46
    .line 47
    const-string v4, "unregisterListener"

    .line 48
    .line 49
    const/16 v5, 0x13f

    .line 50
    .line 51
    invoke-interface {v2, v3, v4, v5, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 52
    .line 53
    .line 54
    move-result-object v1

    .line 55
    check-cast v1, Lxhd;

    .line 56
    .line 57
    const-string v2, "Listener %s is not registered."

    .line 58
    .line 59
    invoke-interface {v1, v2, p0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 60
    .line 61
    .line 62
    :cond_0
    monitor-exit v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 63
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 64
    .line 65
    .line 66
    return-void

    .line 67
    :goto_0
    :try_start_2
    monitor-exit v0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 68
    :try_start_3
    throw p0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 69
    :catchall_0
    move-exception p0

    .line 70
    goto :goto_0

    .line 71
    :catchall_1
    move-exception p0

    .line 72
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 73
    .line 74
    .line 75
    throw p0
.end method

.method public final getDumpableTag()Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, "ContentCacheModule"

    .line 2
    .line 3
    return-object p0
.end method

.method public final synthetic supportDumpOnWorkerThread()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method
