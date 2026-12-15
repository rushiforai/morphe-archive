.class public final Lnja;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lxhg;


# instance fields
.field public final b:Ljava/util/HashMap;

.field public final c:Lnjb;

.field private final d:Ljava/util/function/Supplier;

.field private e:Lniy;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/cache/FileCache"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lnja;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Ljava/util/function/Supplier;Lnjb;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/util/HashMap;

    .line 5
    .line 6
    invoke-direct {v0}, Ljava/util/HashMap;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lnja;->b:Ljava/util/HashMap;

    .line 10
    .line 11
    iput-object p1, p0, Lnja;->d:Ljava/util/function/Supplier;

    .line 12
    .line 13
    iput-object p2, p0, Lnja;->c:Lnjb;

    .line 14
    .line 15
    return-void
.end method

.method private final e(Ljava/lang/String;Lycb;Ljava/util/concurrent/Executor;)V
    .locals 8

    .line 1
    :try_start_0
    new-instance v0, Lorl;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    invoke-direct {v0, p0, p1, p2, v1}, Lorl;-><init>(Lnja;Ljava/lang/String;Lycb;I)V

    .line 5
    .line 6
    .line 7
    new-instance p0, Lybp;

    .line 8
    .line 9
    invoke-direct {p0, p2, v0}, Lybp;-><init>(Lycb;Lybn;)V

    .line 10
    .line 11
    .line 12
    invoke-interface {p2, p0, p3}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0

    .line 13
    .line 14
    .line 15
    goto :goto_0

    .line 16
    :catch_0
    move-exception v0

    .line 17
    move-object p0, v0

    .line 18
    move-object v7, p0

    .line 19
    sget-object p0, Lnja;->a:Lxhg;

    .line 20
    .line 21
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    const/16 v5, 0xeb

    .line 26
    .line 27
    const-string v6, "FileCache.java"

    .line 28
    .line 29
    const-string v1, "Failed to add callback for key: %s"

    .line 30
    .line 31
    const-string v3, "com/google/android/libraries/inputmethod/cache/FileCache"

    .line 32
    .line 33
    const-string v4, "removeTaskAfterOnCallback"

    .line 34
    .line 35
    move-object v2, p1

    .line 36
    invoke-static/range {v0 .. v7}, La;->cl(Lxhu;Ljava/lang/String;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 37
    .line 38
    .line 39
    :goto_0
    return-void
.end method


# virtual methods
.method public final a()Lniy;
    .locals 1

    .line 1
    iget-object v0, p0, Lnja;->e:Lniy;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    iget-object v0, p0, Lnja;->d:Ljava/util/function/Supplier;

    .line 6
    .line 7
    invoke-static {v0}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Supplier;)Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    check-cast v0, Lniy;

    .line 12
    .line 13
    iput-object v0, p0, Lnja;->e:Lniy;

    .line 14
    .line 15
    :cond_0
    return-object v0
.end method

.method public final declared-synchronized b(Ljava/lang/String;Lyce;)Lycb;
    .locals 8

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lnja;->b:Ljava/util/HashMap;

    .line 3
    .line 4
    invoke-virtual {v0, p1}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    check-cast v0, Lycb;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 9
    .line 10
    if-nez v0, :cond_0

    .line 11
    .line 12
    :try_start_1
    new-instance v0, Lgbc;

    .line 13
    .line 14
    const/4 v1, 0x4

    .line 15
    invoke-direct {v0, p0, p1, v1}, Lgbc;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 16
    .line 17
    .line 18
    invoke-interface {p2, v0}, Lyce;->hW(Ljava/util/concurrent/Callable;)Lycb;

    .line 19
    .line 20
    .line 21
    move-result-object v0
    :try_end_1
    .catch Ljava/lang/RuntimeException; {:try_start_1 .. :try_end_1} :catch_0
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 22
    :try_start_2
    iget-object v1, p0, Lnja;->b:Ljava/util/HashMap;

    .line 23
    .line 24
    invoke-virtual {v1, p1, v0}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 25
    .line 26
    .line 27
    invoke-direct {p0, p1, v0, p2}, Lnja;->e(Ljava/lang/String;Lycb;Ljava/util/concurrent/Executor;)V

    .line 28
    .line 29
    .line 30
    invoke-static {v0}, Lxku;->aj(Lycb;)Lycb;

    .line 31
    .line 32
    .line 33
    move-result-object p1
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 34
    monitor-exit p0

    .line 35
    goto :goto_0

    .line 36
    :catch_0
    move-exception v0

    .line 37
    move-object p2, v0

    .line 38
    move-object v7, p2

    .line 39
    :try_start_3
    sget-object p2, Lnja;->a:Lxhg;

    .line 40
    .line 41
    invoke-virtual {p2}, Lxgw;->d()Lxhu;

    .line 42
    .line 43
    .line 44
    move-result-object v0

    .line 45
    const-string v3, "com/google/android/libraries/inputmethod/cache/FileCache"

    .line 46
    .line 47
    const-string v4, "get"

    .line 48
    .line 49
    const-string v1, "Failed to submit get task for key: %s"

    .line 50
    .line 51
    const-string v6, "FileCache.java"

    .line 52
    .line 53
    const/16 v5, 0x65

    .line 54
    .line 55
    move-object v2, p1

    .line 56
    invoke-static/range {v0 .. v7}, La;->cl(Lxhu;Ljava/lang/String;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 57
    .line 58
    .line 59
    sget-object p1, Lybx;->a:Lycb;
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 60
    .line 61
    monitor-exit p0

    .line 62
    goto :goto_0

    .line 63
    :cond_0
    :try_start_4
    invoke-static {v0}, Lxku;->aj(Lycb;)Lycb;

    .line 64
    .line 65
    .line 66
    move-result-object p1
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    .line 67
    monitor-exit p0

    .line 68
    :goto_0
    return-object p1

    .line 69
    :goto_1
    :try_start_5
    monitor-exit p0
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_0

    .line 70
    throw p1

    .line 71
    :catchall_0
    move-exception v0

    .line 72
    move-object p1, v0

    .line 73
    goto :goto_1
.end method

.method public final declared-synchronized c(Ljava/lang/String;Ljava/lang/Object;Lyce;)Lycb;
    .locals 9

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lnja;->b:Ljava/util/HashMap;

    .line 3
    .line 4
    invoke-virtual {v0, p1}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    check-cast v0, Lycb;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_3

    .line 9
    .line 10
    if-eqz v0, :cond_0

    .line 11
    .line 12
    :try_start_1
    new-instance v1, Lgql;
    :try_end_1
    .catch Ljava/lang/RuntimeException; {:try_start_1 .. :try_end_1} :catch_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 13
    .line 14
    const/16 v5, 0xc

    .line 15
    .line 16
    const/4 v6, 0x0

    .line 17
    move-object v2, p0

    .line 18
    move-object v3, p1

    .line 19
    move-object v4, p2

    .line 20
    :try_start_2
    invoke-direct/range {v1 .. v6}, Lgql;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 21
    .line 22
    .line 23
    sget p0, Lyab;->c:I

    .line 24
    .line 25
    new-instance p0, Lyaa;

    .line 26
    .line 27
    invoke-direct {p0, v0, v1}, Lyaa;-><init>(Lycb;Lwqz;)V

    .line 28
    .line 29
    .line 30
    invoke-static {p3, p0}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 31
    .line 32
    .line 33
    move-result-object p1

    .line 34
    invoke-interface {v0, p0, p1}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V
    :try_end_2
    .catch Ljava/lang/RuntimeException; {:try_start_2 .. :try_end_2} :catch_0
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 35
    .line 36
    .line 37
    move-object p1, p0

    .line 38
    move-object p0, v2

    .line 39
    goto :goto_2

    .line 40
    :catchall_0
    move-exception v0

    .line 41
    goto :goto_0

    .line 42
    :catch_0
    move-exception v0

    .line 43
    goto :goto_1

    .line 44
    :catchall_1
    move-exception v0

    .line 45
    move-object v2, p0

    .line 46
    :goto_0
    move-object p0, v0

    .line 47
    move-object p1, p0

    .line 48
    move-object p0, v2

    .line 49
    goto :goto_6

    .line 50
    :catch_1
    move-exception v0

    .line 51
    move-object v2, p0

    .line 52
    move-object v3, p1

    .line 53
    :goto_1
    move-object p0, v0

    .line 54
    move-object v8, p0

    .line 55
    move-object p0, v2

    .line 56
    goto :goto_4

    .line 57
    :cond_0
    move-object v2, p0

    .line 58
    move-object v3, p1

    .line 59
    move-object v4, p2

    .line 60
    :try_start_3
    new-instance v1, Lgkv;

    .line 61
    .line 62
    const/4 v5, 0x2

    .line 63
    const/4 v6, 0x0

    .line 64
    invoke-direct/range {v1 .. v6}, Lgkv;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[B)V
    :try_end_3
    .catch Ljava/lang/RuntimeException; {:try_start_3 .. :try_end_3} :catch_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_2

    .line 65
    .line 66
    .line 67
    move-object p0, v2

    .line 68
    :try_start_4
    invoke-interface {p3, v1}, Lyce;->hW(Ljava/util/concurrent/Callable;)Lycb;

    .line 69
    .line 70
    .line 71
    move-result-object p1
    :try_end_4
    .catch Ljava/lang/RuntimeException; {:try_start_4 .. :try_end_4} :catch_2
    .catchall {:try_start_4 .. :try_end_4} :catchall_3

    .line 72
    :goto_2
    :try_start_5
    iget-object p2, p0, Lnja;->b:Ljava/util/HashMap;

    .line 73
    .line 74
    invoke-virtual {p2, v3, p1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 75
    .line 76
    .line 77
    invoke-direct {p0, v3, p1, p3}, Lnja;->e(Ljava/lang/String;Lycb;Ljava/util/concurrent/Executor;)V

    .line 78
    .line 79
    .line 80
    invoke-static {p1}, Lxku;->aj(Lycb;)Lycb;

    .line 81
    .line 82
    .line 83
    move-result-object p1
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_3

    .line 84
    monitor-exit p0

    .line 85
    goto :goto_5

    .line 86
    :catch_2
    move-exception v0

    .line 87
    goto :goto_3

    .line 88
    :catchall_2
    move-exception v0

    .line 89
    move-object p0, v2

    .line 90
    move-object p1, v0

    .line 91
    goto :goto_6

    .line 92
    :catch_3
    move-exception v0

    .line 93
    move-object p0, v2

    .line 94
    :goto_3
    move-object p1, v0

    .line 95
    move-object v8, p1

    .line 96
    :goto_4
    :try_start_6
    sget-object p1, Lnja;->a:Lxhg;

    .line 97
    .line 98
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 99
    .line 100
    .line 101
    move-result-object v1

    .line 102
    const-string v4, "com/google/android/libraries/inputmethod/cache/FileCache"

    .line 103
    .line 104
    const-string v5, "put"

    .line 105
    .line 106
    const-string v2, "Failed to submit put task for key: %s"

    .line 107
    .line 108
    const-string v7, "FileCache.java"

    .line 109
    .line 110
    const/16 v6, 0xa8

    .line 111
    .line 112
    invoke-static/range {v1 .. v8}, La;->cl(Lxhu;Ljava/lang/String;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 113
    .line 114
    .line 115
    sget-object p1, Lybx;->a:Lycb;
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_3

    .line 116
    .line 117
    monitor-exit p0

    .line 118
    :goto_5
    return-object p1

    .line 119
    :goto_6
    :try_start_7
    monitor-exit p0
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_3

    .line 120
    throw p1

    .line 121
    :catchall_3
    move-exception v0

    .line 122
    move-object p1, v0

    .line 123
    goto :goto_6
.end method

.method public final d(Ljava/lang/String;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 10

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/cache/FileCache"

    .line 2
    .line 3
    const-string v1, "FileCache.putInternal"

    .line 4
    .line 5
    invoke-static {v1}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    const-string v7, "FileCache.java"

    .line 9
    .line 10
    const/4 v9, 0x0

    .line 11
    :try_start_0
    const-string v1, "FileCache.java"

    .line 12
    .line 13
    const-string v2, "FileCache.createFolderIfAbsent"

    .line 14
    .line 15
    invoke-static {v2}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_5

    .line 16
    .line 17
    .line 18
    :try_start_1
    invoke-virtual {p0}, Lnja;->a()Lniy;

    .line 19
    .line 20
    .line 21
    move-result-object v2

    .line 22
    iget-object v2, v2, Lniy;->b:Ljava/io/File;

    .line 23
    .line 24
    invoke-virtual {v2}, Ljava/io/File;->exists()Z

    .line 25
    .line 26
    .line 27
    move-result v3

    .line 28
    if-nez v3, :cond_0

    .line 29
    .line 30
    sget-object v3, Lskp;->b:Lskp;

    .line 31
    .line 32
    invoke-virtual {v3, v2}, Lskp;->g(Ljava/io/File;)Z

    .line 33
    .line 34
    .line 35
    move-result v3

    .line 36
    if-nez v3, :cond_0

    .line 37
    .line 38
    sget-object p0, Lnja;->a:Lxhg;

    .line 39
    .line 40
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 41
    .line 42
    .line 43
    move-result-object p2

    .line 44
    check-cast p2, Lxhd;

    .line 45
    .line 46
    const-string v3, "createFolderIfAbsent"

    .line 47
    .line 48
    const/16 v4, 0xf9

    .line 49
    .line 50
    invoke-interface {p2, v0, v3, v4, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 51
    .line 52
    .line 53
    move-result-object p2

    .line 54
    check-cast p2, Lxhd;

    .line 55
    .line 56
    const-string v1, "Failed to create directory: %s"

    .line 57
    .line 58
    invoke-interface {p2, v1, v2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_4

    .line 59
    .line 60
    .line 61
    :try_start_2
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 62
    .line 63
    .line 64
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 65
    .line 66
    .line 67
    move-result-object p0

    .line 68
    check-cast p0, Lxhd;

    .line 69
    .line 70
    const-string p2, "putInternal"

    .line 71
    .line 72
    const/16 v1, 0xb5

    .line 73
    .line 74
    invoke-interface {p0, v0, p2, v1, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 75
    .line 76
    .line 77
    move-result-object p0

    .line 78
    check-cast p0, Lxhd;

    .line 79
    .line 80
    const-string p2, "Failed to create folder for file: %s"

    .line 81
    .line 82
    invoke-interface {p0, p2, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 83
    .line 84
    .line 85
    goto :goto_2

    .line 86
    :cond_0
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 87
    .line 88
    .line 89
    new-instance v0, Ljava/io/File;

    .line 90
    .line 91
    invoke-virtual {p0}, Lnja;->a()Lniy;

    .line 92
    .line 93
    .line 94
    move-result-object v1

    .line 95
    iget-object v1, v1, Lniy;->b:Ljava/io/File;

    .line 96
    .line 97
    invoke-direct {v0, v1, p1}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_5

    .line 98
    .line 99
    .line 100
    :try_start_3
    new-instance v1, Ljava/io/FileOutputStream;

    .line 101
    .line 102
    invoke-direct {v1, v0}, Ljava/io/FileOutputStream;-><init>(Ljava/io/File;)V
    :try_end_3
    .catch Ljava/io/FileNotFoundException; {:try_start_3 .. :try_end_3} :catch_0
    .catchall {:try_start_3 .. :try_end_3} :catchall_5

    .line 103
    .line 104
    .line 105
    :try_start_4
    iget-object p0, p0, Lnja;->c:Lnjb;

    .line 106
    .line 107
    invoke-interface {p0, v1, p2}, Lnjb;->b(Ljava/io/OutputStream;Ljava/lang/Object;)V
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_2

    .line 108
    .line 109
    .line 110
    :try_start_5
    invoke-virtual {v1}, Ljava/io/OutputStream;->close()V
    :try_end_5
    .catch Ljava/io/FileNotFoundException; {:try_start_5 .. :try_end_5} :catch_0
    .catchall {:try_start_5 .. :try_end_5} :catchall_5

    .line 111
    .line 112
    .line 113
    :try_start_6
    new-instance p0, Ljava/io/RandomAccessFile;

    .line 114
    .line 115
    const-string v1, "rw"

    .line 116
    .line 117
    invoke-direct {p0, v0, v1}, Ljava/io/RandomAccessFile;-><init>(Ljava/io/File;Ljava/lang/String;)V
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_5

    .line 118
    .line 119
    .line 120
    :try_start_7
    invoke-virtual {p0}, Ljava/io/RandomAccessFile;->length()J

    .line 121
    .line 122
    .line 123
    move-result-wide v0

    .line 124
    long-to-int v0, v0

    .line 125
    int-to-long v1, v0

    .line 126
    invoke-virtual {p0, v1, v2}, Ljava/io/RandomAccessFile;->seek(J)V

    .line 127
    .line 128
    .line 129
    invoke-virtual {p0, v0}, Ljava/io/RandomAccessFile;->writeInt(I)V
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_0

    .line 130
    .line 131
    .line 132
    :try_start_8
    invoke-virtual {p0}, Ljava/io/RandomAccessFile;->close()V
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_5

    .line 133
    .line 134
    .line 135
    goto :goto_3

    .line 136
    :catchall_0
    move-exception v0

    .line 137
    move-object p2, v0

    .line 138
    :try_start_9
    invoke-virtual {p0}, Ljava/io/RandomAccessFile;->close()V
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_1

    .line 139
    .line 140
    .line 141
    goto :goto_0

    .line 142
    :catchall_1
    move-exception v0

    .line 143
    move-object p0, v0

    .line 144
    :try_start_a
    invoke-virtual {p2, p0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 145
    .line 146
    .line 147
    :goto_0
    throw p2
    :try_end_a
    .catchall {:try_start_a .. :try_end_a} :catchall_5

    .line 148
    :catchall_2
    move-exception v0

    .line 149
    move-object p0, v0

    .line 150
    :try_start_b
    invoke-virtual {v1}, Ljava/io/OutputStream;->close()V
    :try_end_b
    .catchall {:try_start_b .. :try_end_b} :catchall_3

    .line 151
    .line 152
    .line 153
    goto :goto_1

    .line 154
    :catchall_3
    move-exception v0

    .line 155
    move-object p2, v0

    .line 156
    :try_start_c
    invoke-virtual {p0, p2}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 157
    .line 158
    .line 159
    :goto_1
    throw p0
    :try_end_c
    .catch Ljava/io/FileNotFoundException; {:try_start_c .. :try_end_c} :catch_0
    .catchall {:try_start_c .. :try_end_c} :catchall_5

    .line 160
    :catchall_4
    move-exception v0

    .line 161
    move-object p0, v0

    .line 162
    :try_start_d
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 163
    .line 164
    .line 165
    throw p0
    :try_end_d
    .catchall {:try_start_d .. :try_end_d} :catchall_5

    .line 166
    :catchall_5
    move-exception v0

    .line 167
    move-object p0, v0

    .line 168
    move-object v8, p0

    .line 169
    :try_start_e
    sget-object p0, Lnja;->a:Lxhg;

    .line 170
    .line 171
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 172
    .line 173
    .line 174
    move-result-object v1

    .line 175
    const-string v4, "com/google/android/libraries/inputmethod/cache/FileCache"

    .line 176
    .line 177
    const-string v5, "putInternal"

    .line 178
    .line 179
    const-string v2, "Error writing file: %s"

    .line 180
    .line 181
    const/16 v6, 0xc2

    .line 182
    .line 183
    move-object v3, p1

    .line 184
    invoke-static/range {v1 .. v8}, La;->cl(Lxhu;Ljava/lang/String;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V
    :try_end_e
    .catchall {:try_start_e .. :try_end_e} :catchall_6

    .line 185
    .line 186
    .line 187
    :catch_0
    :goto_2
    move-object p2, v9

    .line 188
    :goto_3
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 189
    .line 190
    .line 191
    return-object p2

    .line 192
    :catchall_6
    move-exception v0

    .line 193
    move-object p0, v0

    .line 194
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 195
    .line 196
    .line 197
    throw p0
.end method
