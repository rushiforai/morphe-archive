.class public final Lqsd;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqrp;


# static fields
.field private static final c:Lxhg;


# instance fields
.field public final a:Lmph;

.field public final b:Lqsa;

.field private final d:Lycf;

.field private final e:Z

.field private final f:Lj$/time/Duration;

.field private volatile g:Ljava/nio/MappedByteBuffer;

.field private volatile h:Lorm;

.field private volatile i:Lorm;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/ondevicescam/SingleFileWithOffsetPartitionGfvLoader"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lqsd;->c:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Lqsa;ZLj$/time/Duration;Lmph;Lycf;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p4, p0, Lqsd;->a:Lmph;

    .line 5
    .line 6
    iput-object p5, p0, Lqsd;->d:Lycf;

    .line 7
    .line 8
    iput-object p1, p0, Lqsd;->b:Lqsa;

    .line 9
    .line 10
    iput-boolean p2, p0, Lqsd;->e:Z

    .line 11
    .line 12
    iput-object p3, p0, Lqsd;->f:Lj$/time/Duration;

    .line 13
    .line 14
    return-void
.end method

.method private final g(Ljava/io/File;I)J
    .locals 1

    .line 1
    invoke-direct {p0}, Lqsd;->i()Lqsc;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    iget-object p0, p0, Lqsc;->b:Lwyx;

    .line 8
    .line 9
    invoke-virtual {p0}, Lwyx;->size()I

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-lt p2, v0, :cond_1

    .line 14
    .line 15
    invoke-virtual {p0}, Lwyx;->size()I

    .line 16
    .line 17
    .line 18
    move-result p0

    .line 19
    if-ne p2, p0, :cond_0

    .line 20
    .line 21
    invoke-virtual {p1}, Ljava/io/File;->length()J

    .line 22
    .line 23
    .line 24
    move-result-wide p0

    .line 25
    goto :goto_0

    .line 26
    :cond_0
    const-wide p0, 0x7fffffffffffffffL

    .line 27
    .line 28
    .line 29
    .line 30
    .line 31
    goto :goto_0

    .line 32
    :cond_1
    invoke-virtual {p0, p2}, Lwyx;->get(I)Ljava/lang/Object;

    .line 33
    .line 34
    .line 35
    move-result-object p0

    .line 36
    check-cast p0, Ljava/lang/Long;

    .line 37
    .line 38
    invoke-virtual {p0}, Ljava/lang/Long;->longValue()J

    .line 39
    .line 40
    .line 41
    move-result-wide p0

    .line 42
    :goto_0
    return-wide p0
.end method

.method private final declared-synchronized h()Lorm;
    .locals 2

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lqsd;->h:Lorm;

    .line 3
    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    iget-object v0, p0, Lqsd;->h:Lorm;

    .line 7
    .line 8
    invoke-virtual {v0}, Lorm;->B()Z

    .line 9
    .line 10
    .line 11
    move-result v0

    .line 12
    if-eqz v0, :cond_1

    .line 13
    .line 14
    :cond_0
    new-instance v0, Liuo;

    .line 15
    .line 16
    const/16 v1, 0x13

    .line 17
    .line 18
    invoke-direct {v0, p0, v1}, Liuo;-><init>(Ljava/lang/Object;I)V

    .line 19
    .line 20
    .line 21
    iget-object v1, p0, Lqsd;->d:Lycf;

    .line 22
    .line 23
    invoke-static {v0, v1}, Lorm;->n(Ljava/util/concurrent/Callable;Ljava/util/concurrent/Executor;)Lorm;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    iput-object v0, p0, Lqsd;->h:Lorm;

    .line 28
    .line 29
    :cond_1
    iget-object v0, p0, Lqsd;->h:Lorm;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 30
    .line 31
    monitor-exit p0

    .line 32
    return-object v0

    .line 33
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 34
    throw v0

    .line 35
    :catchall_0
    move-exception v0

    .line 36
    goto :goto_0
.end method

.method private final i()Lqsc;
    .locals 0

    .line 1
    iget-object p0, p0, Lqsd;->h:Lorm;

    .line 2
    .line 3
    if-nez p0, :cond_0

    .line 4
    .line 5
    const/4 p0, 0x0

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    invoke-virtual {p0}, Lorm;->A()Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    check-cast p0, Lqsc;

    .line 12
    .line 13
    :goto_0
    return-object p0
.end method

.method private final declared-synchronized j(Ljava/io/File;)Ljava/nio/MappedByteBuffer;
    .locals 8

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lqsd;->g:Ljava/nio/MappedByteBuffer;

    .line 3
    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    iget-object p1, p0, Lqsd;->g:Ljava/nio/MappedByteBuffer;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_2

    .line 7
    .line 8
    monitor-exit p0

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    :try_start_1
    new-instance v1, Ljava/io/FileInputStream;

    .line 11
    .line 12
    invoke-direct {v1, p1}, Ljava/io/FileInputStream;-><init>(Ljava/io/File;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_2

    .line 13
    .line 14
    .line 15
    :try_start_2
    invoke-static {v1}, Lqua;->b(Ljava/io/FileInputStream;)Ljava/nio/channels/FileChannel;

    .line 16
    .line 17
    .line 18
    move-result-object v2

    .line 19
    sget-object v3, Ljava/nio/channels/FileChannel$MapMode;->READ_ONLY:Ljava/nio/channels/FileChannel$MapMode;

    .line 20
    .line 21
    invoke-virtual {v2}, Ljava/nio/channels/FileChannel;->size()J

    .line 22
    .line 23
    .line 24
    move-result-wide v6

    .line 25
    const-wide/16 v4, 0x0

    .line 26
    .line 27
    invoke-virtual/range {v2 .. v7}, Ljava/nio/channels/FileChannel;->map(Ljava/nio/channels/FileChannel$MapMode;JJ)Ljava/nio/MappedByteBuffer;

    .line 28
    .line 29
    .line 30
    move-result-object p1

    .line 31
    iput-object p1, p0, Lqsd;->g:Ljava/nio/MappedByteBuffer;

    .line 32
    .line 33
    iget-object p1, p0, Lqsd;->g:Ljava/nio/MappedByteBuffer;
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 34
    .line 35
    :try_start_3
    invoke-virtual {v1}, Ljava/io/FileInputStream;->close()V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_2

    .line 36
    .line 37
    .line 38
    monitor-exit p0

    .line 39
    :goto_0
    return-object p1

    .line 40
    :catchall_0
    move-exception v0

    .line 41
    move-object p1, v0

    .line 42
    :try_start_4
    invoke-virtual {v1}, Ljava/io/FileInputStream;->close()V
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 43
    .line 44
    .line 45
    goto :goto_1

    .line 46
    :catchall_1
    move-exception v0

    .line 47
    :try_start_5
    invoke-virtual {p1, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 48
    .line 49
    .line 50
    :goto_1
    throw p1

    .line 51
    :goto_2
    monitor-exit p0
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_2

    .line 52
    throw p1

    .line 53
    :catchall_2
    move-exception v0

    .line 54
    move-object p1, v0

    .line 55
    goto :goto_2
.end method

.method private final declared-synchronized k()V
    .locals 5

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lqsd;->i:Lorm;

    .line 3
    .line 4
    invoke-static {v0}, Lory;->f(Ljava/util/concurrent/Future;)V

    .line 5
    .line 6
    .line 7
    const/4 v0, 0x0

    .line 8
    iput-object v0, p0, Lqsd;->i:Lorm;

    .line 9
    .line 10
    iget-object v0, p0, Lqsd;->g:Ljava/nio/MappedByteBuffer;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 11
    .line 12
    if-nez v0, :cond_0

    .line 13
    .line 14
    monitor-exit p0

    .line 15
    goto :goto_0

    .line 16
    :cond_0
    :try_start_1
    iget-object v0, p0, Lqsd;->d:Lycf;

    .line 17
    .line 18
    new-instance v1, Lqsb;

    .line 19
    .line 20
    const/4 v2, 0x0

    .line 21
    invoke-direct {v1, p0, v2}, Lqsb;-><init>(Ljava/lang/Object;I)V

    .line 22
    .line 23
    .line 24
    iget-object v2, p0, Lqsd;->f:Lj$/time/Duration;

    .line 25
    .line 26
    invoke-virtual {v2}, Lj$/time/Duration;->toMillis()J

    .line 27
    .line 28
    .line 29
    move-result-wide v2

    .line 30
    sget-object v4, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 31
    .line 32
    invoke-interface {v0, v1, v2, v3, v4}, Lycf;->a(Ljava/lang/Runnable;JLjava/util/concurrent/TimeUnit;)Lycd;

    .line 33
    .line 34
    .line 35
    move-result-object v0

    .line 36
    invoke-static {v0}, Lorm;->i(Lycb;)Lorm;

    .line 37
    .line 38
    .line 39
    move-result-object v0

    .line 40
    invoke-virtual {v0}, Lorm;->r()Lorm;

    .line 41
    .line 42
    .line 43
    move-result-object v0

    .line 44
    iput-object v0, p0, Lqsd;->i:Lorm;
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 45
    .line 46
    monitor-exit p0

    .line 47
    :goto_0
    return-void

    .line 48
    :goto_1
    :try_start_2
    monitor-exit p0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 49
    throw v0

    .line 50
    :catchall_0
    move-exception v0

    .line 51
    goto :goto_1
.end method


# virtual methods
.method public final a()I
    .locals 0

    .line 1
    invoke-direct {p0}, Lqsd;->i()Lqsc;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    if-nez p0, :cond_0

    .line 6
    .line 7
    const/4 p0, 0x0

    .line 8
    goto :goto_0

    .line 9
    :cond_0
    iget-object p0, p0, Lqsc;->b:Lwyx;

    .line 10
    .line 11
    invoke-virtual {p0}, Lwyx;->size()I

    .line 12
    .line 13
    .line 14
    move-result p0

    .line 15
    :goto_0
    return p0
.end method

.method public final b()Lorm;
    .locals 5

    .line 1
    sget-object v0, Lqsd;->c:Lxhg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lxhd;

    .line 8
    .line 9
    const/16 v1, 0xdc

    .line 10
    .line 11
    const-string v2, "SingleFileWithOffsetPartitionGfvLoader.java"

    .line 12
    .line 13
    const-string v3, "com/google/android/libraries/inputmethod/ondevicescam/SingleFileWithOffsetPartitionGfvLoader"

    .line 14
    .line 15
    const-string v4, "initialize"

    .line 16
    .line 17
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    check-cast v0, Lxhd;

    .line 22
    .line 23
    invoke-interface {v0, v4}, Lxhd;->t(Ljava/lang/String;)V

    .line 24
    .line 25
    .line 26
    invoke-direct {p0}, Lqsd;->h()Lorm;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    invoke-virtual {p0}, Lorm;->r()Lorm;

    .line 31
    .line 32
    .line 33
    move-result-object p0

    .line 34
    return-object p0
.end method

.method public final c(I)Lwyx;
    .locals 9

    .line 1
    invoke-direct {p0}, Lqsd;->i()Lqsc;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    if-eqz v0, :cond_4

    .line 6
    .line 7
    iget-object v1, v0, Lqsc;->b:Lwyx;

    .line 8
    .line 9
    invoke-virtual {v1}, Lwyx;->isEmpty()Z

    .line 10
    .line 11
    .line 12
    move-result v2

    .line 13
    if-nez v2, :cond_3

    .line 14
    .line 15
    invoke-virtual {v1}, Lwyx;->size()I

    .line 16
    .line 17
    .line 18
    move-result v1

    .line 19
    if-ge p1, v1, :cond_2

    .line 20
    .line 21
    iget-object v0, v0, Lqsc;->a:Ljava/io/File;

    .line 22
    .line 23
    invoke-direct {p0, v0, p1}, Lqsd;->g(Ljava/io/File;I)J

    .line 24
    .line 25
    .line 26
    move-result-wide v1

    .line 27
    add-int/lit8 v3, p1, 0x1

    .line 28
    .line 29
    invoke-direct {p0, v0, v3}, Lqsd;->g(Ljava/io/File;I)J

    .line 30
    .line 31
    .line 32
    move-result-wide v3

    .line 33
    cmp-long v5, v1, v3

    .line 34
    .line 35
    if-gez v5, :cond_1

    .line 36
    .line 37
    :try_start_0
    invoke-virtual {v0}, Ljava/io/File;->length()J

    .line 38
    .line 39
    .line 40
    move-result-wide v5

    .line 41
    cmp-long v5, v1, v5

    .line 42
    .line 43
    if-gtz v5, :cond_1

    .line 44
    .line 45
    invoke-virtual {v0}, Ljava/io/File;->length()J

    .line 46
    .line 47
    .line 48
    move-result-wide v5

    .line 49
    cmp-long v5, v3, v5

    .line 50
    .line 51
    if-gtz v5, :cond_1

    .line 52
    .line 53
    iget-boolean v5, p0, Lqsd;->e:Z

    .line 54
    .line 55
    if-eqz v5, :cond_0

    .line 56
    .line 57
    sget v5, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 58
    .line 59
    const/16 v6, 0x22

    .line 60
    .line 61
    if-lt v5, v6, :cond_0

    .line 62
    .line 63
    monitor-enter p0
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 64
    :try_start_1
    iget-object v5, p0, Lqsd;->i:Lorm;

    .line 65
    .line 66
    invoke-static {v5}, Lory;->f(Ljava/util/concurrent/Future;)V

    .line 67
    .line 68
    .line 69
    const/4 v5, 0x0

    .line 70
    iput-object v5, p0, Lqsd;->i:Lorm;

    .line 71
    .line 72
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_2

    .line 73
    :try_start_2
    invoke-direct {p0, v0}, Lqsd;->j(Ljava/io/File;)Ljava/nio/MappedByteBuffer;

    .line 74
    .line 75
    .line 76
    move-result-object v5

    .line 77
    sub-long v6, v3, v1

    .line 78
    .line 79
    long-to-int v8, v1

    .line 80
    long-to-int v6, v6

    .line 81
    invoke-static {v5, v8, v6}, Low$$ExternalSyntheticApiModelOutline1;->m(Ljava/nio/MappedByteBuffer;II)Ljava/nio/MappedByteBuffer;

    .line 82
    .line 83
    .line 84
    move-result-object v5

    .line 85
    new-instance v6, Lyzk;

    .line 86
    .line 87
    invoke-direct {v6, v5}, Lyzk;-><init>(Ljava/nio/ByteBuffer;)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 88
    .line 89
    .line 90
    :try_start_3
    invoke-static {v6}, Lqua;->c(Ljava/io/InputStream;)Lwyx;

    .line 91
    .line 92
    .line 93
    move-result-object v5
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 94
    :try_start_4
    invoke-direct {p0}, Lqsd;->k()V
    :try_end_4
    .catch Ljava/io/IOException; {:try_start_4 .. :try_end_4} :catch_0

    .line 95
    .line 96
    .line 97
    goto :goto_1

    .line 98
    :catchall_0
    move-exception v5

    .line 99
    :try_start_5
    throw v5
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_1

    .line 100
    :catchall_1
    move-exception v5

    .line 101
    :try_start_6
    invoke-direct {p0}, Lqsd;->k()V

    .line 102
    .line 103
    .line 104
    throw v5
    :try_end_6
    .catch Ljava/io/IOException; {:try_start_6 .. :try_end_6} :catch_0

    .line 105
    :goto_0
    :try_start_7
    monitor-exit p0
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_2

    .line 106
    :try_start_8
    throw v5

    .line 107
    :catchall_2
    move-exception v5

    .line 108
    goto :goto_0

    .line 109
    :cond_0
    new-instance p0, Ljava/io/FileInputStream;

    .line 110
    .line 111
    invoke-direct {p0, v0}, Ljava/io/FileInputStream;-><init>(Ljava/io/File;)V
    :try_end_8
    .catch Ljava/io/IOException; {:try_start_8 .. :try_end_8} :catch_0

    .line 112
    .line 113
    .line 114
    :try_start_9
    invoke-static {p0}, Lqua;->b(Ljava/io/FileInputStream;)Ljava/nio/channels/FileChannel;

    .line 115
    .line 116
    .line 117
    move-result-object v5

    .line 118
    invoke-virtual {v5, v1, v2}, Ljava/nio/channels/FileChannel;->position(J)Ljava/nio/channels/FileChannel;

    .line 119
    .line 120
    .line 121
    new-instance v5, Ljava/io/BufferedInputStream;

    .line 122
    .line 123
    sub-long v6, v3, v1

    .line 124
    .line 125
    sget v8, Lxns;->a:I

    .line 126
    .line 127
    new-instance v8, Lxnr;

    .line 128
    .line 129
    invoke-direct {v8, p0, v6, v7}, Lxnr;-><init>(Ljava/io/InputStream;J)V

    .line 130
    .line 131
    .line 132
    invoke-direct {v5, v8}, Ljava/io/BufferedInputStream;-><init>(Ljava/io/InputStream;)V
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_5

    .line 133
    .line 134
    .line 135
    :try_start_a
    invoke-static {v5}, Lqua;->c(Ljava/io/InputStream;)Lwyx;

    .line 136
    .line 137
    .line 138
    move-result-object v6
    :try_end_a
    .catchall {:try_start_a .. :try_end_a} :catchall_3

    .line 139
    :try_start_b
    invoke-virtual {v5}, Ljava/io/InputStream;->close()V
    :try_end_b
    .catchall {:try_start_b .. :try_end_b} :catchall_5

    .line 140
    .line 141
    .line 142
    :try_start_c
    invoke-virtual {p0}, Ljava/io/FileInputStream;->close()V
    :try_end_c
    .catch Ljava/io/IOException; {:try_start_c .. :try_end_c} :catch_0

    .line 143
    .line 144
    .line 145
    move-object v5, v6

    .line 146
    :goto_1
    return-object v5

    .line 147
    :catchall_3
    move-exception v6

    .line 148
    :try_start_d
    invoke-virtual {v5}, Ljava/io/InputStream;->close()V
    :try_end_d
    .catchall {:try_start_d .. :try_end_d} :catchall_4

    .line 149
    .line 150
    .line 151
    goto :goto_2

    .line 152
    :catchall_4
    move-exception v5

    .line 153
    :try_start_e
    invoke-virtual {v6, v5}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 154
    .line 155
    .line 156
    :goto_2
    throw v6
    :try_end_e
    .catchall {:try_start_e .. :try_end_e} :catchall_5

    .line 157
    :catchall_5
    move-exception v5

    .line 158
    :try_start_f
    invoke-virtual {p0}, Ljava/io/FileInputStream;->close()V
    :try_end_f
    .catchall {:try_start_f .. :try_end_f} :catchall_6

    .line 159
    .line 160
    .line 161
    goto :goto_3

    .line 162
    :catchall_6
    move-exception p0

    .line 163
    :try_start_10
    invoke-virtual {v5, p0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 164
    .line 165
    .line 166
    :goto_3
    throw v5

    .line 167
    :cond_1
    new-instance p0, Ljava/io/IOException;

    .line 168
    .line 169
    const-string v5, "byteStart or byteEnd is out of bounds"

    .line 170
    .line 171
    invoke-direct {p0, v5}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 172
    .line 173
    .line 174
    throw p0
    :try_end_10
    .catch Ljava/io/IOException; {:try_start_10 .. :try_end_10} :catch_0

    .line 175
    :catch_0
    move-exception p0

    .line 176
    new-instance v5, Ljava/lang/IllegalStateException;

    .line 177
    .line 178
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 179
    .line 180
    .line 181
    move-result-object p1

    .line 182
    const/4 v6, 0x4

    .line 183
    new-array v6, v6, [Ljava/lang/Object;

    .line 184
    .line 185
    const/4 v7, 0x0

    .line 186
    aput-object p1, v6, v7

    .line 187
    .line 188
    invoke-static {v1, v2}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 189
    .line 190
    .line 191
    move-result-object p1

    .line 192
    const/4 v1, 0x1

    .line 193
    aput-object p1, v6, v1

    .line 194
    .line 195
    invoke-static {v3, v4}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 196
    .line 197
    .line 198
    move-result-object p1

    .line 199
    const/4 v1, 0x2

    .line 200
    aput-object p1, v6, v1

    .line 201
    .line 202
    const/4 p1, 0x3

    .line 203
    aput-object v0, v6, p1

    .line 204
    .line 205
    const-string p1, "Failed to load GFV for partition %d from file from byte %d to byte %d: %s"

    .line 206
    .line 207
    invoke-static {p1, v6}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 208
    .line 209
    .line 210
    move-result-object p1

    .line 211
    invoke-direct {v5, p1, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 212
    .line 213
    .line 214
    throw v5

    .line 215
    :cond_2
    const-string p0, "partitionIndex is out of bounds: "

    .line 216
    .line 217
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 218
    .line 219
    invoke-static {p1, p0}, La;->cd(ILjava/lang/String;)Ljava/lang/String;

    .line 220
    .line 221
    .line 222
    move-result-object p0

    .line 223
    invoke-direct {v0, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 224
    .line 225
    .line 226
    throw v0

    .line 227
    :cond_3
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 228
    .line 229
    const-string p1, "partitionIndices is empty"

    .line 230
    .line 231
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 232
    .line 233
    .line 234
    throw p0

    .line 235
    :cond_4
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 236
    .line 237
    const-string p1, "loadedPartitionData is null"

    .line 238
    .line 239
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 240
    .line 241
    .line 242
    throw p0
.end method

.method public final declared-synchronized close()V
    .locals 5

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    sget-object v0, Lqsd;->c:Lxhg;

    .line 3
    .line 4
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    check-cast v0, Lxhd;

    .line 9
    .line 10
    const-string v1, "com/google/android/libraries/inputmethod/ondevicescam/SingleFileWithOffsetPartitionGfvLoader"

    .line 11
    .line 12
    const-string v2, "close"

    .line 13
    .line 14
    const-string v3, "SingleFileWithOffsetPartitionGfvLoader.java"

    .line 15
    .line 16
    const/16 v4, 0x11e

    .line 17
    .line 18
    invoke-interface {v0, v1, v2, v4, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    check-cast v0, Lxhd;

    .line 23
    .line 24
    const-string v1, "close"

    .line 25
    .line 26
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 27
    .line 28
    .line 29
    iget-object v0, p0, Lqsd;->h:Lorm;

    .line 30
    .line 31
    invoke-static {v0}, Lory;->f(Ljava/util/concurrent/Future;)V

    .line 32
    .line 33
    .line 34
    const/4 v0, 0x0

    .line 35
    iput-object v0, p0, Lqsd;->h:Lorm;

    .line 36
    .line 37
    iget-object v1, p0, Lqsd;->i:Lorm;

    .line 38
    .line 39
    invoke-static {v1}, Lory;->f(Ljava/util/concurrent/Future;)V

    .line 40
    .line 41
    .line 42
    iput-object v0, p0, Lqsd;->i:Lorm;

    .line 43
    .line 44
    iput-object v0, p0, Lqsd;->g:Ljava/nio/MappedByteBuffer;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 45
    .line 46
    monitor-exit p0

    .line 47
    return-void

    .line 48
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 49
    throw v0

    .line 50
    :catchall_0
    move-exception v0

    .line 51
    goto :goto_0
.end method

.method public final d()Ljava/io/File;
    .locals 0

    .line 1
    invoke-direct {p0}, Lqsd;->i()Lqsc;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    if-nez p0, :cond_0

    .line 6
    .line 7
    const/4 p0, 0x0

    .line 8
    goto :goto_0

    .line 9
    :cond_0
    iget-object p0, p0, Lqsc;->c:Ljava/io/File;

    .line 10
    .line 11
    :goto_0
    return-object p0
.end method

.method public final declared-synchronized e()V
    .locals 1

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    invoke-virtual {p0}, Lqsd;->f()V

    .line 3
    .line 4
    .line 5
    iget-object v0, p0, Lqsd;->i:Lorm;

    .line 6
    .line 7
    invoke-static {v0}, Lory;->f(Ljava/util/concurrent/Future;)V

    .line 8
    .line 9
    .line 10
    const/4 v0, 0x0

    .line 11
    iput-object v0, p0, Lqsd;->i:Lorm;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 12
    .line 13
    monitor-exit p0

    .line 14
    return-void

    .line 15
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 16
    throw v0

    .line 17
    :catchall_0
    move-exception v0

    .line 18
    goto :goto_0
.end method

.method public final declared-synchronized f()V
    .locals 5

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lqsd;->g:Ljava/nio/MappedByteBuffer;

    .line 3
    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    sget-object v0, Lqsd;->c:Lxhg;

    .line 7
    .line 8
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    check-cast v0, Lxhd;

    .line 13
    .line 14
    const-string v1, "com/google/android/libraries/inputmethod/ondevicescam/SingleFileWithOffsetPartitionGfvLoader"

    .line 15
    .line 16
    const-string v2, "unloadMappedByteBuffer"

    .line 17
    .line 18
    const-string v3, "SingleFileWithOffsetPartitionGfvLoader.java"

    .line 19
    .line 20
    const/16 v4, 0xd5

    .line 21
    .line 22
    invoke-interface {v0, v1, v2, v4, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 23
    .line 24
    .line 25
    move-result-object v0

    .line 26
    check-cast v0, Lxhd;

    .line 27
    .line 28
    const-string v1, "Unloading mapped byte buffer"

    .line 29
    .line 30
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 31
    .line 32
    .line 33
    const/4 v0, 0x0

    .line 34
    iput-object v0, p0, Lqsd;->g:Ljava/nio/MappedByteBuffer;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 35
    .line 36
    :cond_0
    monitor-exit p0

    .line 37
    return-void

    .line 38
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 39
    throw v0

    .line 40
    :catchall_0
    move-exception v0

    .line 41
    goto :goto_0
.end method
