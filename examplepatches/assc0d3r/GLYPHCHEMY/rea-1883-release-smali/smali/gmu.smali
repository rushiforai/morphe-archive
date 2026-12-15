.class public final Lgmu;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lobz;


# static fields
.field public static final a:Lxhg;

.field static final b:Lomh;

.field static final c:Lomh;

.field private static volatile m:Lgmu;


# instance fields
.field public final d:Lfza;

.field public final e:Landroid/app/Application;

.field public final f:Lyce;

.field public final g:Ljava/util/concurrent/atomic/AtomicInteger;

.field public final h:Ljava/util/concurrent/atomic/AtomicReference;

.field public final i:Ljava/util/concurrent/atomic/AtomicReference;

.field public final j:Ljava/util/Map;

.field public final k:Ljava/util/Map;

.field public final l:Locc;

.field private final n:Lomj;

.field private final o:Lphq;

.field private final p:Ljava/util/Map;

.field private final q:Ljava/util/concurrent/atomic/AtomicInteger;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/expression/data/emoji/search/EmojiSuperpacksManager"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lgmu;->a:Lxhg;

    .line 8
    .line 9
    const-string v0, "emoji_superpacks_manifest_url"

    .line 10
    .line 11
    const-string v1, "https://www.gstatic.com/android/keyboard/modelpack/emoji/20250115185814/superpacks_manifest.zip"

    .line 12
    .line 13
    invoke-static {v0, v1}, Lomk;->e(Ljava/lang/String;Ljava/lang/String;)Lomh;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    sput-object v0, Lgmu;->b:Lomh;

    .line 18
    .line 19
    const-string v0, "emoji_superpacks_manifest_version"

    .line 20
    .line 21
    const-wide/32 v1, 0x78b3393e    # 1.0004886235E-314

    .line 22
    .line 23
    .line 24
    invoke-static {v0, v1, v2}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 25
    .line 26
    .line 27
    move-result-object v0

    .line 28
    sput-object v0, Lgmu;->c:Lomh;

    .line 29
    .line 30
    return-void
.end method

.method private constructor <init>(Landroid/content/Context;)V
    .locals 5

    .line 1
    sget v0, Lfyz;->a:I

    .line 2
    .line 3
    sget-object v0, Lfza;->b:Lnik;

    .line 4
    .line 5
    new-instance v1, Lfdr;

    .line 6
    .line 7
    const/16 v2, 0x9

    .line 8
    .line 9
    invoke-direct {v1, p1, v2}, Lfdr;-><init>(Ljava/lang/Object;I)V

    .line 10
    .line 11
    .line 12
    invoke-virtual {v0, v1}, Lnik;->a(Lwsj;)Ljava/lang/Object;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    check-cast v0, Lfza;

    .line 17
    .line 18
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 19
    .line 20
    .line 21
    move-result-object v1

    .line 22
    iget-object v1, v1, Lnqa;->d:Lycf;

    .line 23
    .line 24
    invoke-static {p1}, Lpiq;->F(Landroid/content/Context;)Lpiq;

    .line 25
    .line 26
    .line 27
    move-result-object v2

    .line 28
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 29
    .line 30
    .line 31
    new-instance v3, Levm;

    .line 32
    .line 33
    const/4 v4, 0x7

    .line 34
    invoke-direct {v3, p0, v4}, Levm;-><init>(Ljava/lang/Object;I)V

    .line 35
    .line 36
    .line 37
    iput-object v3, p0, Lgmu;->n:Lomj;

    .line 38
    .line 39
    new-instance v3, Ljava/util/concurrent/atomic/AtomicInteger;

    .line 40
    .line 41
    const/4 v4, -0x1

    .line 42
    invoke-direct {v3, v4}, Ljava/util/concurrent/atomic/AtomicInteger;-><init>(I)V

    .line 43
    .line 44
    .line 45
    iput-object v3, p0, Lgmu;->g:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 46
    .line 47
    new-instance v3, Ljava/util/concurrent/atomic/AtomicReference;

    .line 48
    .line 49
    const/4 v4, 0x0

    .line 50
    invoke-direct {v3, v4}, Ljava/util/concurrent/atomic/AtomicReference;-><init>(Ljava/lang/Object;)V

    .line 51
    .line 52
    .line 53
    iput-object v3, p0, Lgmu;->h:Ljava/util/concurrent/atomic/AtomicReference;

    .line 54
    .line 55
    new-instance v3, Ljava/util/concurrent/atomic/AtomicReference;

    .line 56
    .line 57
    invoke-direct {v3, v4}, Ljava/util/concurrent/atomic/AtomicReference;-><init>(Ljava/lang/Object;)V

    .line 58
    .line 59
    .line 60
    iput-object v3, p0, Lgmu;->i:Ljava/util/concurrent/atomic/AtomicReference;

    .line 61
    .line 62
    new-instance v3, Lj$/util/concurrent/ConcurrentHashMap;

    .line 63
    .line 64
    const/4 v4, 0x2

    .line 65
    invoke-direct {v3, v4}, Lj$/util/concurrent/ConcurrentHashMap;-><init>(I)V

    .line 66
    .line 67
    .line 68
    iput-object v3, p0, Lgmu;->j:Ljava/util/Map;

    .line 69
    .line 70
    new-instance v3, Lj$/util/concurrent/ConcurrentHashMap;

    .line 71
    .line 72
    invoke-direct {v3, v4}, Lj$/util/concurrent/ConcurrentHashMap;-><init>(I)V

    .line 73
    .line 74
    .line 75
    iput-object v3, p0, Lgmu;->k:Ljava/util/Map;

    .line 76
    .line 77
    new-instance v3, Lj$/util/concurrent/ConcurrentHashMap;

    .line 78
    .line 79
    invoke-direct {v3, v4}, Lj$/util/concurrent/ConcurrentHashMap;-><init>(I)V

    .line 80
    .line 81
    .line 82
    iput-object v3, p0, Lgmu;->p:Ljava/util/Map;

    .line 83
    .line 84
    new-instance v3, Ljava/util/concurrent/atomic/AtomicInteger;

    .line 85
    .line 86
    const/4 v4, 0x0

    .line 87
    invoke-direct {v3, v4}, Ljava/util/concurrent/atomic/AtomicInteger;-><init>(I)V

    .line 88
    .line 89
    .line 90
    iput-object v3, p0, Lgmu;->q:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 91
    .line 92
    new-instance v3, Locc;

    .line 93
    .line 94
    const-string v4, "EmojiSuperpacksManager"

    .line 95
    .line 96
    invoke-direct {v3, v4}, Locc;-><init>(Ljava/lang/String;)V

    .line 97
    .line 98
    .line 99
    iput-object v3, p0, Lgmu;->l:Locc;

    .line 100
    .line 101
    invoke-virtual {p1}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 102
    .line 103
    .line 104
    move-result-object p1

    .line 105
    check-cast p1, Landroid/app/Application;

    .line 106
    .line 107
    iput-object p1, p0, Lgmu;->e:Landroid/app/Application;

    .line 108
    .line 109
    iput-object v0, p0, Lgmu;->d:Lfza;

    .line 110
    .line 111
    iput-object v1, p0, Lgmu;->f:Lyce;

    .line 112
    .line 113
    iput-object v2, p0, Lgmu;->o:Lphq;

    .line 114
    .line 115
    return-void
.end method

.method public static b(Landroid/content/Context;)Lgmu;
    .locals 12

    .line 1
    sget-object v0, Lgmu;->m:Lgmu;

    .line 2
    .line 3
    if-nez v0, :cond_1

    .line 4
    .line 5
    const-class v1, Lgmu;

    .line 6
    .line 7
    monitor-enter v1

    .line 8
    :try_start_0
    sget-object v0, Lgmu;->m:Lgmu;

    .line 9
    .line 10
    if-nez v0, :cond_0

    .line 11
    .line 12
    new-instance v0, Lgmu;

    .line 13
    .line 14
    invoke-direct {v0, p0}, Lgmu;-><init>(Landroid/content/Context;)V

    .line 15
    .line 16
    .line 17
    sget-object p0, Lobw;->b:Lobw;

    .line 18
    .line 19
    invoke-virtual {p0, v0}, Lobw;->a(Lobz;)V

    .line 20
    .line 21
    .line 22
    iget-object p0, v0, Lgmu;->n:Lomj;

    .line 23
    .line 24
    const/4 v2, 0x3

    .line 25
    new-array v2, v2, [Lomh;

    .line 26
    .line 27
    sget-object v3, Lgmu;->b:Lomh;

    .line 28
    .line 29
    const/4 v4, 0x0

    .line 30
    aput-object v3, v2, v4

    .line 31
    .line 32
    sget-object v3, Lgmu;->c:Lomh;

    .line 33
    .line 34
    const/4 v5, 0x1

    .line 35
    aput-object v3, v2, v5

    .line 36
    .line 37
    sget-object v3, Lhbn;->a:Lomh;

    .line 38
    .line 39
    const/4 v5, 0x2

    .line 40
    aput-object v3, v2, v5

    .line 41
    .line 42
    sget-object v3, Lomk;->a:Lomh;

    .line 43
    .line 44
    sget-object v3, Lomq;->a:Lomq;

    .line 45
    .line 46
    invoke-virtual {v3, p0, v2}, Lomq;->o(Lomj;[Lomh;)V

    .line 47
    .line 48
    .line 49
    sget-object v7, Lskp;->b:Lskp;

    .line 50
    .line 51
    iget-object p0, v0, Lgmu;->d:Lfza;

    .line 52
    .line 53
    const-string v2, "emoji"

    .line 54
    .line 55
    new-instance v3, Lfzs;

    .line 56
    .line 57
    invoke-direct {v3, v2}, Lfzs;-><init>(Ljava/lang/String;)V

    .line 58
    .line 59
    .line 60
    const/16 v2, 0x12c

    .line 61
    .line 62
    iput v2, v3, Lfzs;->e:I

    .line 63
    .line 64
    iput v2, v3, Lfzs;->f:I

    .line 65
    .line 66
    new-instance v5, Lfzt;

    .line 67
    .line 68
    invoke-direct {v5, v3}, Lfzt;-><init>(Lfzs;)V

    .line 69
    .line 70
    .line 71
    invoke-interface {p0, v5}, Lfza;->n(Lfzt;)V

    .line 72
    .line 73
    .line 74
    const-string v3, "bundled_emoji"

    .line 75
    .line 76
    new-instance v11, Lfzs;

    .line 77
    .line 78
    invoke-direct {v11, v3}, Lfzs;-><init>(Ljava/lang/String;)V

    .line 79
    .line 80
    .line 81
    new-instance v3, Lgmh;

    .line 82
    .line 83
    iget-object v6, v0, Lgmu;->e:Landroid/app/Application;

    .line 84
    .line 85
    iget-object v8, v0, Lgmu;->f:Lyce;

    .line 86
    .line 87
    invoke-direct {v3, v6, v7, v8, v4}, Lgmh;-><init>(Landroid/content/Context;Lskp;Lyce;I)V

    .line 88
    .line 89
    .line 90
    invoke-virtual {v11, v3}, Lfzs;->a(Lulk;)V

    .line 91
    .line 92
    .line 93
    new-instance v5, Lgmh;

    .line 94
    .line 95
    const/4 v9, 0x1

    .line 96
    const/4 v10, 0x0

    .line 97
    invoke-direct/range {v5 .. v10}, Lgmh;-><init>(Landroid/content/Context;Lskp;Lyce;I[B)V

    .line 98
    .line 99
    .line 100
    invoke-virtual {v11, v5}, Lfzs;->a(Lulk;)V

    .line 101
    .line 102
    .line 103
    iput v2, v11, Lfzs;->e:I

    .line 104
    .line 105
    iput v2, v11, Lfzs;->f:I

    .line 106
    .line 107
    new-instance v2, Lfzt;

    .line 108
    .line 109
    invoke-direct {v2, v11}, Lfzt;-><init>(Lfzs;)V

    .line 110
    .line 111
    .line 112
    invoke-interface {p0, v2}, Lfza;->n(Lfzt;)V

    .line 113
    .line 114
    .line 115
    const-string v2, "emoji"

    .line 116
    .line 117
    invoke-interface {p0, v2}, Lfza;->g(Ljava/lang/String;)Lycb;

    .line 118
    .line 119
    .line 120
    move-result-object p0

    .line 121
    new-instance v2, Lfzc;

    .line 122
    .line 123
    const/4 v3, 0x6

    .line 124
    invoke-direct {v2, v0, v3}, Lfzc;-><init>(Lgmu;I)V

    .line 125
    .line 126
    .line 127
    new-instance v3, Lybp;

    .line 128
    .line 129
    invoke-direct {v3, p0, v2}, Lybp;-><init>(Lycb;Lybn;)V

    .line 130
    .line 131
    .line 132
    invoke-interface {p0, v3, v8}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 133
    .line 134
    .line 135
    iget-object p0, v0, Lgmu;->l:Locc;

    .line 136
    .line 137
    const-string v2, "init"

    .line 138
    .line 139
    invoke-virtual {p0, v2}, Locc;->a(Ljava/lang/String;)V

    .line 140
    .line 141
    .line 142
    sput-object v0, Lgmu;->m:Lgmu;

    .line 143
    .line 144
    :cond_0
    monitor-exit v1

    .line 145
    goto :goto_1

    .line 146
    :goto_0
    monitor-exit v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 147
    throw p0

    .line 148
    :catchall_0
    move-exception v0

    .line 149
    move-object p0, v0

    .line 150
    goto :goto_0

    .line 151
    :cond_1
    :goto_1
    return-object v0
.end method

.method private final g(Ljava/util/Locale;Lgmv;Lfyv;)Ljava/io/File;
    .locals 3

    .line 1
    const/4 v0, 0x0

    .line 2
    if-eqz p3, :cond_3

    .line 3
    .line 4
    iget-object p0, p0, Lgmu;->e:Landroid/app/Application;

    .line 5
    .line 6
    invoke-virtual {p3}, Lfyv;->g()Ljava/util/Collection;

    .line 7
    .line 8
    .line 9
    move-result-object v1

    .line 10
    invoke-static {p0, p1, v1}, Lhbo;->a(Landroid/content/Context;Ljava/util/Locale;Ljava/util/Collection;)Lulo;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    if-eqz p0, :cond_3

    .line 15
    .line 16
    invoke-virtual {p0}, Lulo;->i()Ljava/lang/String;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    invoke-virtual {p3, p0}, Lfyv;->f(Ljava/lang/String;)Ljava/io/File;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    invoke-virtual {p0}, Ljava/io/File;->listFiles()[Ljava/io/File;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    if-eqz p0, :cond_3

    .line 29
    .line 30
    const/4 p1, 0x0

    .line 31
    :goto_0
    array-length p3, p0

    .line 32
    if-ge p1, p3, :cond_3

    .line 33
    .line 34
    aget-object p3, p0, p1

    .line 35
    .line 36
    sget-object v1, Lgmv;->b:Lgmv;

    .line 37
    .line 38
    const-string v2, ".shortcuts"

    .line 39
    .line 40
    if-ne p2, v1, :cond_0

    .line 41
    .line 42
    invoke-virtual {p3}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 43
    .line 44
    .line 45
    move-result-object v1

    .line 46
    invoke-virtual {v1, v2}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z

    .line 47
    .line 48
    .line 49
    move-result v1

    .line 50
    if-nez v1, :cond_1

    .line 51
    .line 52
    :cond_0
    sget-object v1, Lgmv;->a:Lgmv;

    .line 53
    .line 54
    if-ne p2, v1, :cond_2

    .line 55
    .line 56
    invoke-virtual {p3}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 57
    .line 58
    .line 59
    move-result-object v1

    .line 60
    invoke-virtual {v1, v2}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z

    .line 61
    .line 62
    .line 63
    move-result v1

    .line 64
    if-nez v1, :cond_2

    .line 65
    .line 66
    :cond_1
    invoke-virtual {p3}, Ljava/io/File;->exists()Z

    .line 67
    .line 68
    .line 69
    move-result v1

    .line 70
    if-eqz v1, :cond_2

    .line 71
    .line 72
    move-object v0, p3

    .line 73
    goto :goto_1

    .line 74
    :cond_2
    add-int/lit8 p1, p1, 0x1

    .line 75
    .line 76
    goto :goto_0

    .line 77
    :cond_3
    :goto_1
    return-object v0
.end method

.method private final h(Ljava/lang/String;Landroid/util/Printer;)V
    .locals 6

    .line 1
    const-string v0, "  manifest registration version: "

    .line 2
    .line 3
    iget-object v1, p0, Lgmu;->k:Ljava/util/Map;

    .line 4
    .line 5
    invoke-interface {v1, p1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    check-cast v1, Landroid/util/Pair;

    .line 10
    .line 11
    iget-object p0, p0, Lgmu;->p:Ljava/util/Map;

    .line 12
    .line 13
    invoke-interface {p0, p1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    check-cast p0, Lgmt;

    .line 18
    .line 19
    const/4 p1, 0x0

    .line 20
    if-eqz p0, :cond_0

    .line 21
    .line 22
    iget-object v2, p0, Lgmt;->d:Lorm;

    .line 23
    .line 24
    iget-object p0, p0, Lgmt;->e:Lorm;

    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_0
    move-object p0, p1

    .line 28
    move-object v2, p0

    .line 29
    :goto_0
    if-eqz v1, :cond_1

    .line 30
    .line 31
    :try_start_0
    iget-object v3, v1, Landroid/util/Pair;->first:Ljava/lang/Object;

    .line 32
    .line 33
    invoke-static {v3}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 34
    .line 35
    .line 36
    move-result-object v3

    .line 37
    new-instance v4, Ljava/lang/StringBuilder;

    .line 38
    .line 39
    invoke-direct {v4, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 40
    .line 41
    .line 42
    invoke-virtual {v4, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 43
    .line 44
    .line 45
    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 46
    .line 47
    .line 48
    move-result-object v0

    .line 49
    invoke-interface {p2, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 50
    .line 51
    .line 52
    iget-object v0, v1, Landroid/util/Pair;->second:Ljava/lang/Object;

    .line 53
    .line 54
    check-cast v0, Lorm;

    .line 55
    .line 56
    invoke-virtual {v0}, Lorm;->y()Ljava/lang/Object;

    .line 57
    .line 58
    .line 59
    move-result-object v0

    .line 60
    check-cast v0, Luhz;
    :try_end_0
    .catch Ljava/util/concurrent/ExecutionException; {:try_start_0 .. :try_end_0} :catch_5
    .catch Ljava/util/concurrent/CancellationException; {:try_start_0 .. :try_end_0} :catch_3
    .catch Ljava/lang/IllegalStateException; {:try_start_0 .. :try_end_0} :catch_1

    .line 61
    .line 62
    :try_start_1
    const-string v1, "  manifest registration state: success"

    .line 63
    .line 64
    invoke-interface {p2, v1}, Landroid/util/Printer;->println(Ljava/lang/String;)V
    :try_end_1
    .catch Ljava/util/concurrent/ExecutionException; {:try_start_1 .. :try_end_1} :catch_0
    .catch Ljava/util/concurrent/CancellationException; {:try_start_1 .. :try_end_1} :catch_4
    .catch Ljava/lang/IllegalStateException; {:try_start_1 .. :try_end_1} :catch_2

    .line 65
    .line 66
    .line 67
    goto :goto_2

    .line 68
    :catch_0
    move-exception v1

    .line 69
    goto :goto_1

    .line 70
    :cond_1
    :try_start_2
    const-string v0, "  manifest registration state: null"

    .line 71
    .line 72
    invoke-interface {p2, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V
    :try_end_2
    .catch Ljava/util/concurrent/ExecutionException; {:try_start_2 .. :try_end_2} :catch_5
    .catch Ljava/util/concurrent/CancellationException; {:try_start_2 .. :try_end_2} :catch_3
    .catch Ljava/lang/IllegalStateException; {:try_start_2 .. :try_end_2} :catch_1

    .line 73
    .line 74
    .line 75
    move-object v0, p1

    .line 76
    goto :goto_2

    .line 77
    :catch_1
    move-object v0, p1

    .line 78
    :catch_2
    const-string v1, "  manifest registration state: pending"

    .line 79
    .line 80
    invoke-interface {p2, v1}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 81
    .line 82
    .line 83
    goto :goto_2

    .line 84
    :catch_3
    move-object v0, p1

    .line 85
    :catch_4
    const-string v1, "  manifest registration state: canceled"

    .line 86
    .line 87
    invoke-interface {p2, v1}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 88
    .line 89
    .line 90
    goto :goto_2

    .line 91
    :catch_5
    move-exception v0

    .line 92
    move-object v1, v0

    .line 93
    move-object v0, p1

    .line 94
    :goto_1
    const-string v3, "  manifest registration state: failed"

    .line 95
    .line 96
    invoke-interface {p2, v3}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 97
    .line 98
    .line 99
    const-string v3, "  manifest registration exception: "

    .line 100
    .line 101
    invoke-interface {p2, v3}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 102
    .line 103
    .line 104
    invoke-static {v1}, Lwsn;->a(Ljava/lang/Throwable;)Ljava/lang/String;

    .line 105
    .line 106
    .line 107
    move-result-object v1

    .line 108
    invoke-interface {p2, v1}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 109
    .line 110
    .line 111
    :goto_2
    if-eqz v0, :cond_2

    .line 112
    .line 113
    invoke-static {v0, p2}, Lgmu;->k(Luhz;Landroid/util/Printer;)V

    .line 114
    .line 115
    .line 116
    :cond_2
    if-eqz v2, :cond_3

    .line 117
    .line 118
    :try_start_3
    invoke-virtual {v2}, Lorm;->y()Ljava/lang/Object;

    .line 119
    .line 120
    .line 121
    move-result-object v0

    .line 122
    check-cast v0, Luiu;
    :try_end_3
    .catch Ljava/util/concurrent/ExecutionException; {:try_start_3 .. :try_end_3} :catch_b
    .catch Ljava/util/concurrent/CancellationException; {:try_start_3 .. :try_end_3} :catch_9
    .catch Ljava/lang/IllegalStateException; {:try_start_3 .. :try_end_3} :catch_7

    .line 123
    .line 124
    :try_start_4
    const-string v1, "  sync state: success"

    .line 125
    .line 126
    invoke-interface {p2, v1}, Landroid/util/Printer;->println(Ljava/lang/String;)V
    :try_end_4
    .catch Ljava/util/concurrent/ExecutionException; {:try_start_4 .. :try_end_4} :catch_6
    .catch Ljava/util/concurrent/CancellationException; {:try_start_4 .. :try_end_4} :catch_a
    .catch Ljava/lang/IllegalStateException; {:try_start_4 .. :try_end_4} :catch_8

    .line 127
    .line 128
    .line 129
    goto :goto_4

    .line 130
    :catch_6
    move-exception v1

    .line 131
    goto :goto_3

    .line 132
    :cond_3
    :try_start_5
    const-string v0, "  sync state: null"

    .line 133
    .line 134
    invoke-interface {p2, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V
    :try_end_5
    .catch Ljava/util/concurrent/ExecutionException; {:try_start_5 .. :try_end_5} :catch_b
    .catch Ljava/util/concurrent/CancellationException; {:try_start_5 .. :try_end_5} :catch_9
    .catch Ljava/lang/IllegalStateException; {:try_start_5 .. :try_end_5} :catch_7

    .line 135
    .line 136
    .line 137
    move-object v0, p1

    .line 138
    goto :goto_4

    .line 139
    :catch_7
    move-object v0, p1

    .line 140
    :catch_8
    const-string v1, "  sync state: pending"

    .line 141
    .line 142
    invoke-interface {p2, v1}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 143
    .line 144
    .line 145
    goto :goto_4

    .line 146
    :catch_9
    move-object v0, p1

    .line 147
    :catch_a
    const-string v1, "  sync state: canceled"

    .line 148
    .line 149
    invoke-interface {p2, v1}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 150
    .line 151
    .line 152
    goto :goto_4

    .line 153
    :catch_b
    move-exception v0

    .line 154
    move-object v1, v0

    .line 155
    move-object v0, p1

    .line 156
    :goto_3
    const-string v2, "  sync state: failed"

    .line 157
    .line 158
    invoke-interface {p2, v2}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 159
    .line 160
    .line 161
    const-string v2, "  sync exception: "

    .line 162
    .line 163
    invoke-interface {p2, v2}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 164
    .line 165
    .line 166
    invoke-static {v1}, Lwsn;->a(Ljava/lang/Throwable;)Ljava/lang/String;

    .line 167
    .line 168
    .line 169
    move-result-object v1

    .line 170
    invoke-interface {p2, v1}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 171
    .line 172
    .line 173
    :goto_4
    if-eqz v0, :cond_5

    .line 174
    .line 175
    const-string v1, "  sync packs: ["

    .line 176
    .line 177
    invoke-interface {p2, v1}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 178
    .line 179
    .line 180
    invoke-virtual {v0}, Luiu;->b()Lwyx;

    .line 181
    .line 182
    .line 183
    move-result-object v0

    .line 184
    move-object v1, v0

    .line 185
    check-cast v1, Lxed;

    .line 186
    .line 187
    iget v1, v1, Lxed;->d:I

    .line 188
    .line 189
    const/4 v2, 0x0

    .line 190
    :goto_5
    if-ge v2, v1, :cond_4

    .line 191
    .line 192
    invoke-interface {v0, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 193
    .line 194
    .line 195
    move-result-object v3

    .line 196
    check-cast v3, Lulo;

    .line 197
    .line 198
    invoke-static {v3, p2}, Lgmu;->i(Lulo;Landroid/util/Printer;)V

    .line 199
    .line 200
    .line 201
    add-int/lit8 v2, v2, 0x1

    .line 202
    .line 203
    goto :goto_5

    .line 204
    :cond_4
    const-string v0, "  ]"

    .line 205
    .line 206
    invoke-interface {p2, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 207
    .line 208
    .line 209
    :cond_5
    if-eqz p0, :cond_6

    .line 210
    .line 211
    :try_start_6
    invoke-virtual {p0}, Lorm;->y()Ljava/lang/Object;

    .line 212
    .line 213
    .line 214
    move-result-object p0

    .line 215
    check-cast p0, Lfyv;
    :try_end_6
    .catch Ljava/util/concurrent/ExecutionException; {:try_start_6 .. :try_end_6} :catch_11
    .catch Ljava/util/concurrent/CancellationException; {:try_start_6 .. :try_end_6} :catch_10
    .catch Ljava/lang/IllegalStateException; {:try_start_6 .. :try_end_6} :catch_f

    .line 216
    .line 217
    :try_start_7
    const-string p1, "  get packs state: success"

    .line 218
    .line 219
    invoke-interface {p2, p1}, Landroid/util/Printer;->println(Ljava/lang/String;)V
    :try_end_7
    .catch Ljava/util/concurrent/ExecutionException; {:try_start_7 .. :try_end_7} :catch_e
    .catch Ljava/util/concurrent/CancellationException; {:try_start_7 .. :try_end_7} :catch_d
    .catch Ljava/lang/IllegalStateException; {:try_start_7 .. :try_end_7} :catch_c

    .line 220
    .line 221
    .line 222
    goto :goto_9

    .line 223
    :catch_c
    move-object p1, p0

    .line 224
    goto :goto_6

    .line 225
    :catch_d
    move-object p1, p0

    .line 226
    goto :goto_7

    .line 227
    :catch_e
    move-exception p1

    .line 228
    goto :goto_8

    .line 229
    :cond_6
    :try_start_8
    const-string p0, "  get packs state: null"

    .line 230
    .line 231
    invoke-interface {p2, p0}, Landroid/util/Printer;->println(Ljava/lang/String;)V
    :try_end_8
    .catch Ljava/util/concurrent/ExecutionException; {:try_start_8 .. :try_end_8} :catch_11
    .catch Ljava/util/concurrent/CancellationException; {:try_start_8 .. :try_end_8} :catch_10
    .catch Ljava/lang/IllegalStateException; {:try_start_8 .. :try_end_8} :catch_f

    .line 232
    .line 233
    .line 234
    goto :goto_a

    .line 235
    :catch_f
    :goto_6
    const-string p0, "  get packs state: pending"

    .line 236
    .line 237
    invoke-interface {p2, p0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 238
    .line 239
    .line 240
    goto :goto_a

    .line 241
    :catch_10
    :goto_7
    const-string p0, "  get packs state: canceled"

    .line 242
    .line 243
    invoke-interface {p2, p0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 244
    .line 245
    .line 246
    goto :goto_a

    .line 247
    :catch_11
    move-exception p0

    .line 248
    move-object v5, p1

    .line 249
    move-object p1, p0

    .line 250
    move-object p0, v5

    .line 251
    :goto_8
    const-string v0, "  get packs state: failed"

    .line 252
    .line 253
    invoke-interface {p2, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 254
    .line 255
    .line 256
    const-string v0, "  get packs exception: "

    .line 257
    .line 258
    invoke-interface {p2, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 259
    .line 260
    .line 261
    invoke-static {p1}, Lwsn;->a(Ljava/lang/Throwable;)Ljava/lang/String;

    .line 262
    .line 263
    .line 264
    move-result-object p1

    .line 265
    invoke-interface {p2, p1}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 266
    .line 267
    .line 268
    :goto_9
    move-object p1, p0

    .line 269
    :goto_a
    if-eqz p1, :cond_7

    .line 270
    .line 271
    invoke-static {p1, p2}, Lgmu;->j(Lfyv;Landroid/util/Printer;)V

    .line 272
    .line 273
    .line 274
    :cond_7
    return-void
.end method

.method private static i(Lulo;Landroid/util/Printer;)V
    .locals 3

    .line 1
    invoke-virtual {p0}, Lulo;->i()Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    sget-object v1, Lhbo;->a:Lxhg;

    .line 6
    .line 7
    invoke-virtual {p0}, Lulo;->n()Lukc;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    const-string v1, "locales"

    .line 12
    .line 13
    const-string v2, ""

    .line 14
    .line 15
    invoke-virtual {p0, v1, v2}, Lukc;->b(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    new-instance v1, Ljava/lang/StringBuilder;

    .line 20
    .line 21
    const-string v2, "    "

    .line 22
    .line 23
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 24
    .line 25
    .line 26
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 27
    .line 28
    .line 29
    const-string v0, " : "

    .line 30
    .line 31
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 32
    .line 33
    .line 34
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 35
    .line 36
    .line 37
    const/16 p0, 0x2c

    .line 38
    .line 39
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 40
    .line 41
    .line 42
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 43
    .line 44
    .line 45
    move-result-object p0

    .line 46
    invoke-interface {p1, p0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 47
    .line 48
    .line 49
    return-void
.end method

.method private static j(Lfyv;Landroid/util/Printer;)V
    .locals 2

    .line 1
    invoke-virtual {p0}, Lfyv;->d()Luld;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    const-string v1, "  get packs name: "

    .line 14
    .line 15
    invoke-virtual {v1, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    invoke-interface {p1, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 20
    .line 21
    .line 22
    const-string v0, "  get packs: ["

    .line 23
    .line 24
    invoke-interface {p1, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 25
    .line 26
    .line 27
    invoke-virtual {p0}, Lfyv;->g()Ljava/util/Collection;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    invoke-interface {p0}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 36
    .line 37
    .line 38
    move-result v0

    .line 39
    if-eqz v0, :cond_0

    .line 40
    .line 41
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 42
    .line 43
    .line 44
    move-result-object v0

    .line 45
    check-cast v0, Lulo;

    .line 46
    .line 47
    invoke-static {v0, p1}, Lgmu;->i(Lulo;Landroid/util/Printer;)V

    .line 48
    .line 49
    .line 50
    goto :goto_0

    .line 51
    :cond_0
    const-string p0, "  ]"

    .line 52
    .line 53
    invoke-interface {p1, p0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 54
    .line 55
    .line 56
    return-void
.end method

.method private static k(Luhz;Landroid/util/Printer;)V
    .locals 3

    .line 1
    invoke-virtual {p0}, Luhz;->a()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    new-instance v1, Ljava/lang/StringBuilder;

    .line 6
    .line 7
    const-string v2, "  manifest version: "

    .line 8
    .line 9
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 10
    .line 11
    .line 12
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 13
    .line 14
    .line 15
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    invoke-interface {p1, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 20
    .line 21
    .line 22
    const-string v0, "  manifest name: "

    .line 23
    .line 24
    invoke-virtual {p0}, Luhz;->c()Ljava/lang/String;

    .line 25
    .line 26
    .line 27
    move-result-object v1

    .line 28
    invoke-virtual {v0, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 29
    .line 30
    .line 31
    move-result-object v0

    .line 32
    invoke-interface {p1, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 33
    .line 34
    .line 35
    const-string v0, "  manifest packs: ["

    .line 36
    .line 37
    invoke-interface {p1, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 38
    .line 39
    .line 40
    invoke-virtual {p0}, Luhz;->i()Ljava/util/Collection;

    .line 41
    .line 42
    .line 43
    move-result-object p0

    .line 44
    check-cast p0, Lwyx;

    .line 45
    .line 46
    const/4 v0, 0x0

    .line 47
    invoke-virtual {p0, v0}, Lwyx;->E(I)Lxfp;

    .line 48
    .line 49
    .line 50
    move-result-object p0

    .line 51
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 52
    .line 53
    .line 54
    move-result v0

    .line 55
    if-eqz v0, :cond_0

    .line 56
    .line 57
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 58
    .line 59
    .line 60
    move-result-object v0

    .line 61
    check-cast v0, Lulo;

    .line 62
    .line 63
    invoke-static {v0, p1}, Lgmu;->i(Lulo;Landroid/util/Printer;)V

    .line 64
    .line 65
    .line 66
    goto :goto_0

    .line 67
    :cond_0
    const-string p0, "  ]"

    .line 68
    .line 69
    invoke-interface {p1, p0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 70
    .line 71
    .line 72
    return-void
.end method

.method private static final l()Lxaf;
    .locals 4

    .line 1
    invoke-static {}, Lphn;->a()Lwyx;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {v0}, Lwyx;->size()I

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    const-string v2, "expectedSize"

    .line 10
    .line 11
    invoke-static {v1, v2}, Lwcs;->aY(ILjava/lang/String;)V

    .line 12
    .line 13
    .line 14
    new-instance v2, Lxad;

    .line 15
    .line 16
    const/4 v3, 0x1

    .line 17
    invoke-direct {v2, v1, v3}, Lxad;-><init>(IZ)V

    .line 18
    .line 19
    .line 20
    const/4 v1, 0x0

    .line 21
    :goto_0
    invoke-virtual {v0}, Lwyx;->size()I

    .line 22
    .line 23
    .line 24
    move-result v3

    .line 25
    if-ge v1, v3, :cond_0

    .line 26
    .line 27
    invoke-virtual {v0, v1}, Lwyx;->get(I)Ljava/lang/Object;

    .line 28
    .line 29
    .line 30
    move-result-object v3

    .line 31
    check-cast v3, Lpho;

    .line 32
    .line 33
    invoke-interface {v3}, Lpho;->i()Lskw;

    .line 34
    .line 35
    .line 36
    move-result-object v3

    .line 37
    invoke-virtual {v3}, Lskw;->t()Ljava/util/Locale;

    .line 38
    .line 39
    .line 40
    move-result-object v3

    .line 41
    invoke-virtual {v2, v3}, Lxad;->h(Ljava/lang/Object;)V

    .line 42
    .line 43
    .line 44
    add-int/lit8 v1, v1, 0x1

    .line 45
    .line 46
    goto :goto_0

    .line 47
    :cond_0
    invoke-virtual {v2}, Lxad;->g()Lxaf;

    .line 48
    .line 49
    .line 50
    move-result-object v0

    .line 51
    return-object v0
.end method


# virtual methods
.method public final a(Ljava/util/Locale;)Lgmj;
    .locals 6

    .line 1
    invoke-virtual {p0, p1}, Lgmu;->f(Ljava/util/Locale;)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    sget-object p0, Lgmj;->b:Lgmj;

    .line 8
    .line 9
    goto :goto_1

    .line 10
    :cond_0
    iget-object v0, p0, Lgmu;->i:Ljava/util/concurrent/atomic/AtomicReference;

    .line 11
    .line 12
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    check-cast v0, Luhz;

    .line 17
    .line 18
    const-string v1, "getEmojiDataState"

    .line 19
    .line 20
    const-string v2, "com/google/android/apps/inputmethod/libs/expression/data/emoji/search/EmojiSuperpacksManager"

    .line 21
    .line 22
    const-string v3, "EmojiSuperpacksManager.java"

    .line 23
    .line 24
    if-nez v0, :cond_1

    .line 25
    .line 26
    sget-object p0, Lgmu;->a:Lxhg;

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
    const/16 p1, 0x120

    .line 35
    .line 36
    invoke-interface {p0, v2, v1, p1, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    check-cast p0, Lxhd;

    .line 41
    .line 42
    const-string p1, "The manifest of emoji superpack data is not registered yet"

    .line 43
    .line 44
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 45
    .line 46
    .line 47
    sget-object p0, Lgmj;->d:Lgmj;

    .line 48
    .line 49
    goto :goto_1

    .line 50
    :cond_1
    const-string v4, "bundled_emoji"

    .line 51
    .line 52
    invoke-virtual {v0}, Luhz;->c()Ljava/lang/String;

    .line 53
    .line 54
    .line 55
    move-result-object v5

    .line 56
    invoke-static {v4, v5}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 57
    .line 58
    .line 59
    move-result v4

    .line 60
    if-eqz v4, :cond_2

    .line 61
    .line 62
    sget-object p0, Lgmu;->a:Lxhg;

    .line 63
    .line 64
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 65
    .line 66
    .line 67
    move-result-object p0

    .line 68
    check-cast p0, Lxhd;

    .line 69
    .line 70
    const/16 p1, 0x126

    .line 71
    .line 72
    invoke-interface {p0, v2, v1, p1, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 73
    .line 74
    .line 75
    move-result-object p0

    .line 76
    check-cast p0, Lxhd;

    .line 77
    .line 78
    const-string p1, "Bundled emoji data superpack has no enough information to choose locale"

    .line 79
    .line 80
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 81
    .line 82
    .line 83
    sget-object p0, Lgmj;->c:Lgmj;

    .line 84
    .line 85
    goto :goto_1

    .line 86
    :cond_2
    iget-object p0, p0, Lgmu;->e:Landroid/app/Application;

    .line 87
    .line 88
    invoke-virtual {v0}, Luhz;->i()Ljava/util/Collection;

    .line 89
    .line 90
    .line 91
    move-result-object v0

    .line 92
    invoke-static {p0, p1, v0}, Lhbo;->a(Landroid/content/Context;Ljava/util/Locale;Ljava/util/Collection;)Lulo;

    .line 93
    .line 94
    .line 95
    move-result-object p0

    .line 96
    sget-object p1, Lgmu;->a:Lxhg;

    .line 97
    .line 98
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 99
    .line 100
    .line 101
    move-result-object p1

    .line 102
    check-cast p1, Lxhd;

    .line 103
    .line 104
    const/16 v0, 0x12d

    .line 105
    .line 106
    invoke-interface {p1, v2, v1, v0, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 107
    .line 108
    .line 109
    move-result-object p1

    .line 110
    check-cast p1, Lxhd;

    .line 111
    .line 112
    if-nez p0, :cond_3

    .line 113
    .line 114
    const-string v0, "available"

    .line 115
    .line 116
    goto :goto_0

    .line 117
    :cond_3
    const-string v0, "downloaded yet"

    .line 118
    .line 119
    :goto_0
    const-string v1, "Emoji data pack is not :%s"

    .line 120
    .line 121
    invoke-interface {p1, v1, v0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 122
    .line 123
    .line 124
    if-nez p0, :cond_4

    .line 125
    .line 126
    sget-object p0, Lgmj;->e:Lgmj;

    .line 127
    .line 128
    goto :goto_1

    .line 129
    :cond_4
    sget-object p0, Lgmj;->c:Lgmj;

    .line 130
    .line 131
    :goto_1
    return-object p0
.end method

.method public final c(Ljava/lang/String;II)Lorm;
    .locals 10

    .line 1
    invoke-static {p3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 2
    .line 3
    .line 4
    move-result-object p3

    .line 5
    invoke-static {p2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    const/4 v1, 0x1

    .line 10
    new-array v2, v1, [Ljava/lang/Object;

    .line 11
    .line 12
    const/4 v3, 0x0

    .line 13
    aput-object v0, v2, v3

    .line 14
    .line 15
    iget-object v4, p0, Lgmu;->l:Locc;

    .line 16
    .line 17
    const-string v5, "register manifest: #=%s, name=%s, version=%s"

    .line 18
    .line 19
    invoke-virtual {v4, v5, p3, p1, v2}, Locc;->d(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;[Ljava/lang/Object;)V

    .line 20
    .line 21
    .line 22
    const-string p3, "bundled_emoji"

    .line 23
    .line 24
    invoke-static {p1, p3}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 25
    .line 26
    .line 27
    move-result p3

    .line 28
    if-eqz p3, :cond_0

    .line 29
    .line 30
    new-instance p3, Luxf;

    .line 31
    .line 32
    invoke-direct {p3, p0, p1, p2, v1}, Luxf;-><init>(Ljava/lang/Object;Ljava/lang/Object;II)V

    .line 33
    .line 34
    .line 35
    iget-object p2, p0, Lgmu;->f:Lyce;

    .line 36
    .line 37
    sget-object v1, Lorm;->a:Lxhg;

    .line 38
    .line 39
    new-instance v1, Lycw;

    .line 40
    .line 41
    invoke-direct {v1, p3}, Lycw;-><init>(Lyag;)V

    .line 42
    .line 43
    .line 44
    invoke-interface {p2, v1}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 45
    .line 46
    .line 47
    invoke-static {v1}, Lorm;->i(Lycb;)Lorm;

    .line 48
    .line 49
    .line 50
    move-result-object p2

    .line 51
    move-object v5, p0

    .line 52
    move-object v6, p1

    .line 53
    goto :goto_1

    .line 54
    :cond_0
    sget-object p3, Lgmu;->b:Lomh;

    .line 55
    .line 56
    invoke-interface {p3}, Lomh;->g()Ljava/lang/Object;

    .line 57
    .line 58
    .line 59
    move-result-object p3

    .line 60
    move-object v8, p3

    .line 61
    check-cast v8, Ljava/lang/String;

    .line 62
    .line 63
    iget-object p3, p0, Lgmu;->g:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 64
    .line 65
    invoke-virtual {p3}, Ljava/util/concurrent/atomic/AtomicInteger;->get()I

    .line 66
    .line 67
    .line 68
    move-result p3

    .line 69
    const/4 v2, -0x1

    .line 70
    if-ne p3, v2, :cond_1

    .line 71
    .line 72
    iget-object p3, p0, Lgmu;->d:Lfza;

    .line 73
    .line 74
    invoke-interface {p3}, Lfza;->a()Lfyq;

    .line 75
    .line 76
    .line 77
    move-result-object p3

    .line 78
    invoke-interface {p3}, Lfyq;->a()Z

    .line 79
    .line 80
    .line 81
    move-result p3

    .line 82
    if-eqz p3, :cond_1

    .line 83
    .line 84
    move v9, v1

    .line 85
    goto :goto_0

    .line 86
    :cond_1
    move v9, v3

    .line 87
    :goto_0
    new-instance v4, Lgmp;

    .line 88
    .line 89
    move-object v5, p0

    .line 90
    move-object v6, p1

    .line 91
    move v7, p2

    .line 92
    invoke-direct/range {v4 .. v9}, Lgmp;-><init>(Lgmu;Ljava/lang/String;ILjava/lang/String;Z)V

    .line 93
    .line 94
    .line 95
    iget-object p0, v5, Lgmu;->f:Lyce;

    .line 96
    .line 97
    sget-object p1, Lorm;->a:Lxhg;

    .line 98
    .line 99
    new-instance p1, Lycw;

    .line 100
    .line 101
    invoke-direct {p1, v4}, Lycw;-><init>(Lyag;)V

    .line 102
    .line 103
    .line 104
    invoke-interface {p0, p1}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 105
    .line 106
    .line 107
    invoke-static {p1}, Lorm;->i(Lycb;)Lorm;

    .line 108
    .line 109
    .line 110
    move-result-object p2

    .line 111
    :goto_1
    iget-object p0, v5, Lgmu;->k:Ljava/util/Map;

    .line 112
    .line 113
    invoke-static {v0, p2}, Landroid/util/Pair;->create(Ljava/lang/Object;Ljava/lang/Object;)Landroid/util/Pair;

    .line 114
    .line 115
    .line 116
    move-result-object p1

    .line 117
    invoke-interface {p0, v6, p1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 118
    .line 119
    .line 120
    return-object p2
.end method

.method public final d(ZLjava/util/Locale;Lgmv;)Ljava/io/File;
    .locals 9

    .line 1
    iget-object v0, p0, Lgmu;->j:Ljava/util/Map;

    .line 2
    .line 3
    const-string v1, "emoji"

    .line 4
    .line 5
    invoke-interface {v0, v1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    check-cast v1, Lfyv;

    .line 10
    .line 11
    invoke-direct {p0, p2, p3, v1}, Lgmu;->g(Ljava/util/Locale;Lgmv;Lfyv;)Ljava/io/File;

    .line 12
    .line 13
    .line 14
    move-result-object v1

    .line 15
    if-eqz v1, :cond_0

    .line 16
    .line 17
    iget-object p0, p0, Lgmu;->l:Locc;

    .line 18
    .line 19
    const-string p1, "requested file: status=downloaded, locale=%s, type=%s"

    .line 20
    .line 21
    invoke-virtual {p0, p1, p2, p3}, Locc;->c(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 22
    .line 23
    .line 24
    goto :goto_3

    .line 25
    :cond_0
    const/4 v1, 0x0

    .line 26
    invoke-virtual {p0, v1, p1}, Lgmu;->e(ZZ)V

    .line 27
    .line 28
    .line 29
    iget-object p1, p0, Lgmu;->e:Landroid/app/Application;

    .line 30
    .line 31
    invoke-static {p1, p2}, Lhbo;->b(Landroid/content/Context;Ljava/util/Locale;)Lwyx;

    .line 32
    .line 33
    .line 34
    move-result-object v2

    .line 35
    sget-object v3, Lhbo;->b:Lwsg;

    .line 36
    .line 37
    invoke-virtual {p1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 38
    .line 39
    .line 40
    move-result-object p1

    .line 41
    const v4, 0x7f03000b

    .line 42
    .line 43
    .line 44
    invoke-virtual {p1, v4}, Landroid/content/res/Resources;->getStringArray(I)[Ljava/lang/String;

    .line 45
    .line 46
    .line 47
    move-result-object p1

    .line 48
    aget-object p1, p1, v1

    .line 49
    .line 50
    invoke-virtual {v3, p1}, Lwsg;->j(Ljava/lang/CharSequence;)Ljava/lang/Iterable;

    .line 51
    .line 52
    .line 53
    move-result-object p1

    .line 54
    invoke-interface {v2}, Ljava/util/List;->size()I

    .line 55
    .line 56
    .line 57
    move-result v3

    .line 58
    move v4, v1

    .line 59
    :goto_0
    if-ge v4, v3, :cond_4

    .line 60
    .line 61
    invoke-interface {v2, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 62
    .line 63
    .line 64
    move-result-object v5

    .line 65
    check-cast v5, Ljava/util/Locale;

    .line 66
    .line 67
    invoke-interface {p1}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 68
    .line 69
    .line 70
    move-result-object v6

    .line 71
    :goto_1
    invoke-interface {v6}, Ljava/util/Iterator;->hasNext()Z

    .line 72
    .line 73
    .line 74
    move-result v7

    .line 75
    add-int/lit8 v8, v4, 0x1

    .line 76
    .line 77
    if-eqz v7, :cond_3

    .line 78
    .line 79
    invoke-interface {v6}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 80
    .line 81
    .line 82
    move-result-object v7

    .line 83
    check-cast v7, Ljava/lang/String;

    .line 84
    .line 85
    invoke-static {v7}, Lskz;->c(Ljava/lang/String;)Ljava/util/Locale;

    .line 86
    .line 87
    .line 88
    move-result-object v7

    .line 89
    invoke-static {v7, v5}, Lskz;->e(Ljava/util/Locale;Ljava/util/Locale;)Z

    .line 90
    .line 91
    .line 92
    move-result v7

    .line 93
    if-eqz v7, :cond_2

    .line 94
    .line 95
    const-string p1, "bundled_emoji"

    .line 96
    .line 97
    invoke-interface {v0, p1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 98
    .line 99
    .line 100
    move-result-object p1

    .line 101
    check-cast p1, Lfyv;

    .line 102
    .line 103
    invoke-direct {p0, p2, p3, p1}, Lgmu;->g(Ljava/util/Locale;Lgmv;Lfyv;)Ljava/io/File;

    .line 104
    .line 105
    .line 106
    move-result-object p1

    .line 107
    if-eqz p1, :cond_1

    .line 108
    .line 109
    iget-object p0, p0, Lgmu;->l:Locc;

    .line 110
    .line 111
    const-string v0, "requested file: status=bundled, locale=%s, type=%s"

    .line 112
    .line 113
    invoke-virtual {p0, v0, p2, p3}, Locc;->c(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 114
    .line 115
    .line 116
    move-object v1, p1

    .line 117
    goto :goto_3

    .line 118
    :cond_1
    const/4 p1, 0x1

    .line 119
    invoke-virtual {p0, p1, v1}, Lgmu;->e(ZZ)V

    .line 120
    .line 121
    .line 122
    goto :goto_2

    .line 123
    :cond_2
    goto :goto_1

    .line 124
    :cond_3
    move v4, v8

    .line 125
    goto :goto_0

    .line 126
    :cond_4
    :goto_2
    iget-object p0, p0, Lgmu;->l:Locc;

    .line 127
    .line 128
    const-string p1, "requested file: status=failed, locale=%s, type=%s"

    .line 129
    .line 130
    invoke-virtual {p0, p1, p2, p3}, Locc;->c(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 131
    .line 132
    .line 133
    const/4 v1, 0x0

    .line 134
    :goto_3
    return-object v1
.end method

.method public final dump(Landroid/util/Printer;Z)V
    .locals 4

    .line 1
    const-string p2, "EmojiSuperpacksManager"

    .line 2
    .line 3
    invoke-interface {p1, p2}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-static {}, Lgmu;->l()Lxaf;

    .line 7
    .line 8
    .line 9
    move-result-object p2

    .line 10
    invoke-static {p2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 11
    .line 12
    .line 13
    move-result-object p2

    .line 14
    invoke-static {p2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 15
    .line 16
    .line 17
    move-result-object p2

    .line 18
    const-string v0, "enabled locales: "

    .line 19
    .line 20
    invoke-virtual {v0, p2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 21
    .line 22
    .line 23
    move-result-object p2

    .line 24
    invoke-interface {p1, p2}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 25
    .line 26
    .line 27
    iget-object p2, p0, Lgmu;->q:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 28
    .line 29
    invoke-virtual {p2}, Ljava/util/concurrent/atomic/AtomicInteger;->get()I

    .line 30
    .line 31
    .line 32
    move-result p2

    .line 33
    new-instance v0, Ljava/lang/StringBuilder;

    .line 34
    .line 35
    const-string v1, "sync count: "

    .line 36
    .line 37
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 38
    .line 39
    .line 40
    invoke-virtual {v0, p2}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 41
    .line 42
    .line 43
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 44
    .line 45
    .line 46
    move-result-object p2

    .line 47
    invoke-interface {p1, p2}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 48
    .line 49
    .line 50
    iget-object p2, p0, Lgmu;->g:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 51
    .line 52
    invoke-virtual {p2}, Ljava/util/concurrent/atomic/AtomicInteger;->get()I

    .line 53
    .line 54
    .line 55
    move-result p2

    .line 56
    new-instance v0, Ljava/lang/StringBuilder;

    .line 57
    .line 58
    const-string v1, "pack version at init: "

    .line 59
    .line 60
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 61
    .line 62
    .line 63
    invoke-virtual {v0, p2}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 64
    .line 65
    .line 66
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 67
    .line 68
    .line 69
    move-result-object p2

    .line 70
    invoke-interface {p1, p2}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 71
    .line 72
    .line 73
    const-string p2, "cached pack manifest:"

    .line 74
    .line 75
    invoke-interface {p1, p2}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 76
    .line 77
    .line 78
    iget-object p2, p0, Lgmu;->i:Ljava/util/concurrent/atomic/AtomicReference;

    .line 79
    .line 80
    invoke-virtual {p2}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 81
    .line 82
    .line 83
    move-result-object p2

    .line 84
    check-cast p2, Luhz;

    .line 85
    .line 86
    const-string v0, "  null"

    .line 87
    .line 88
    if-eqz p2, :cond_0

    .line 89
    .line 90
    invoke-static {p2, p1}, Lgmu;->k(Luhz;Landroid/util/Printer;)V

    .line 91
    .line 92
    .line 93
    goto :goto_0

    .line 94
    :cond_0
    invoke-interface {p1, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 95
    .line 96
    .line 97
    :goto_0
    const-string p2, ""

    .line 98
    .line 99
    invoke-interface {p1, p2}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 100
    .line 101
    .line 102
    const-string v1, "cached bundled pack set:"

    .line 103
    .line 104
    invoke-interface {p1, v1}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 105
    .line 106
    .line 107
    iget-object v1, p0, Lgmu;->j:Ljava/util/Map;

    .line 108
    .line 109
    const-string v2, "bundled_emoji"

    .line 110
    .line 111
    invoke-interface {v1, v2}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 112
    .line 113
    .line 114
    move-result-object v3

    .line 115
    check-cast v3, Lfyv;

    .line 116
    .line 117
    if-eqz v3, :cond_1

    .line 118
    .line 119
    invoke-static {v3, p1}, Lgmu;->j(Lfyv;Landroid/util/Printer;)V

    .line 120
    .line 121
    .line 122
    goto :goto_1

    .line 123
    :cond_1
    invoke-interface {p1, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 124
    .line 125
    .line 126
    :goto_1
    invoke-interface {p1, p2}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 127
    .line 128
    .line 129
    const-string v3, "cached downloaded pack set:"

    .line 130
    .line 131
    invoke-interface {p1, v3}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 132
    .line 133
    .line 134
    const-string v3, "emoji"

    .line 135
    .line 136
    invoke-interface {v1, v3}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 137
    .line 138
    .line 139
    move-result-object v1

    .line 140
    check-cast v1, Lfyv;

    .line 141
    .line 142
    if-eqz v1, :cond_2

    .line 143
    .line 144
    invoke-static {v1, p1}, Lgmu;->j(Lfyv;Landroid/util/Printer;)V

    .line 145
    .line 146
    .line 147
    goto :goto_2

    .line 148
    :cond_2
    invoke-interface {p1, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 149
    .line 150
    .line 151
    :goto_2
    invoke-interface {p1, p2}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 152
    .line 153
    .line 154
    const-string v0, "bundled futures state:"

    .line 155
    .line 156
    invoke-interface {p1, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 157
    .line 158
    .line 159
    invoke-direct {p0, v2, p1}, Lgmu;->h(Ljava/lang/String;Landroid/util/Printer;)V

    .line 160
    .line 161
    .line 162
    invoke-interface {p1, p2}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 163
    .line 164
    .line 165
    const-string p2, "downloaded futures state:"

    .line 166
    .line 167
    invoke-interface {p1, p2}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 168
    .line 169
    .line 170
    invoke-direct {p0, v3, p1}, Lgmu;->h(Ljava/lang/String;Landroid/util/Printer;)V

    .line 171
    .line 172
    .line 173
    return-void
.end method

.method public final synthetic dump(Loby;Landroid/util/Printer;Z)V
    .locals 0

    const/4 p1, 0x0

    .line 174
    invoke-interface {p0, p2, p1}, Lobz;->dump(Landroid/util/Printer;Z)V

    return-void
.end method

.method public final e(ZZ)V
    .locals 10

    .line 1
    iget-object v0, p0, Lgmu;->q:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicInteger;->incrementAndGet()I

    .line 4
    .line 5
    .line 6
    move-result v5

    .line 7
    sget-object v0, Lgmu;->a:Lxhg;

    .line 8
    .line 9
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    check-cast v0, Lxhd;

    .line 14
    .line 15
    const/16 v1, 0x18a

    .line 16
    .line 17
    const-string v2, "EmojiSuperpacksManager.java"

    .line 18
    .line 19
    const-string v3, "com/google/android/apps/inputmethod/libs/expression/data/emoji/search/EmojiSuperpacksManager"

    .line 20
    .line 21
    const-string v4, "triggerSync"

    .line 22
    .line 23
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    check-cast v0, Lxhd;

    .line 28
    .line 29
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 30
    .line 31
    .line 32
    move-result-object v1

    .line 33
    invoke-static {p1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 34
    .line 35
    .line 36
    move-result-object v2

    .line 37
    invoke-static {p2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 38
    .line 39
    .line 40
    move-result-object v3

    .line 41
    const-string v4, "triggerSync(%s) : isBundled=%s, isUserInitiated=%s"

    .line 42
    .line 43
    invoke-interface {v0, v4, v1, v2, v3}, Lxhd;->O(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 44
    .line 45
    .line 46
    const/4 v0, 0x1

    .line 47
    new-array v4, v0, [Ljava/lang/Object;

    .line 48
    .line 49
    const/4 v6, 0x0

    .line 50
    aput-object v3, v4, v6

    .line 51
    .line 52
    iget-object v3, p0, Lgmu;->l:Locc;

    .line 53
    .line 54
    const-string v6, "triggerSync started: #=%s, bundled=%s, userInitiated=%s"

    .line 55
    .line 56
    invoke-virtual {v3, v6, v1, v2, v4}, Locc;->d(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;[Ljava/lang/Object;)V

    .line 57
    .line 58
    .line 59
    const-string v1, "bundled_emoji"

    .line 60
    .line 61
    if-eq v0, p1, :cond_0

    .line 62
    .line 63
    const-string v0, "emoji"

    .line 64
    .line 65
    move-object v8, v0

    .line 66
    goto :goto_0

    .line 67
    :cond_0
    move-object v8, v1

    .line 68
    :goto_0
    invoke-static {v8, v1}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 69
    .line 70
    .line 71
    move-result v0

    .line 72
    if-eqz v0, :cond_1

    .line 73
    .line 74
    const v0, 0x78b3393e

    .line 75
    .line 76
    .line 77
    goto :goto_1

    .line 78
    :cond_1
    sget-object v0, Lgmu;->c:Lomh;

    .line 79
    .line 80
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 81
    .line 82
    .line 83
    move-result-object v0

    .line 84
    check-cast v0, Ljava/lang/Long;

    .line 85
    .line 86
    invoke-virtual {v0}, Ljava/lang/Long;->intValue()I

    .line 87
    .line 88
    .line 89
    move-result v0

    .line 90
    :goto_1
    move v2, v0

    .line 91
    invoke-static {}, Lgmu;->l()Lxaf;

    .line 92
    .line 93
    .line 94
    move-result-object v3

    .line 95
    sget-object v0, Lhbn;->a:Lomh;

    .line 96
    .line 97
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 98
    .line 99
    .line 100
    move-result-object v0

    .line 101
    check-cast v0, Ljava/lang/Boolean;

    .line 102
    .line 103
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 104
    .line 105
    .line 106
    move-result v4

    .line 107
    iget-object v9, p0, Lgmu;->p:Ljava/util/Map;

    .line 108
    .line 109
    new-instance v0, Lgmm;

    .line 110
    .line 111
    move-object v1, p0

    .line 112
    move v7, p1

    .line 113
    move v6, p2

    .line 114
    invoke-direct/range {v0 .. v7}, Lgmm;-><init>(Lgmu;ILxaf;ZIZZ)V

    .line 115
    .line 116
    .line 117
    invoke-static {v9, v8, v0}, Lj$/util/Map$-EL;->compute(Ljava/util/Map;Ljava/lang/Object;Ljava/util/function/BiFunction;)Ljava/lang/Object;

    .line 118
    .line 119
    .line 120
    return-void
.end method

.method public final f(Ljava/util/Locale;)Z
    .locals 4

    .line 1
    iget-object v0, p0, Lgmu;->j:Ljava/util/Map;

    .line 2
    .line 3
    sget-object v1, Lgmv;->a:Lgmv;

    .line 4
    .line 5
    const-string v2, "bundled_emoji"

    .line 6
    .line 7
    invoke-interface {v0, v2}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object v2

    .line 11
    check-cast v2, Lfyv;

    .line 12
    .line 13
    invoke-direct {p0, p1, v1, v2}, Lgmu;->g(Ljava/util/Locale;Lgmv;Lfyv;)Ljava/io/File;

    .line 14
    .line 15
    .line 16
    move-result-object v2

    .line 17
    const/4 v3, 0x1

    .line 18
    if-nez v2, :cond_0

    .line 19
    .line 20
    const-string v2, "emoji"

    .line 21
    .line 22
    invoke-interface {v0, v2}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 23
    .line 24
    .line 25
    move-result-object v0

    .line 26
    check-cast v0, Lfyv;

    .line 27
    .line 28
    invoke-direct {p0, p1, v1, v0}, Lgmu;->g(Ljava/util/Locale;Lgmv;Lfyv;)Ljava/io/File;

    .line 29
    .line 30
    .line 31
    move-result-object p0

    .line 32
    if-nez p0, :cond_0

    .line 33
    .line 34
    const/4 v3, 0x0

    .line 35
    :cond_0
    return v3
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
