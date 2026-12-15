.class final Lfjs;
.super Ljava/io/FilterInputStream;
.source "PG"

# interfaces
.implements Lj$/io/InputStreamRetargetInterface;


# static fields
.field private static final a:Lxhg;


# instance fields
.field private final b:Ljava/io/OutputStream;

.field private final c:Lcom/google/audio/hearing/common/OggOpusEncoder;

.field private final d:Ljava/io/OutputStream;

.field private final e:Ljava/lang/Runnable;

.field private f:B

.field private g:Z

.field private volatile h:Z

.field private i:Z


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/agenticdictation/lite/CachingInputStream"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lfjs;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Ljava/io/InputStream;Ljava/io/OutputStream;Ljava/io/OutputStream;Ljava/lang/Runnable;)V
    .locals 7

    .line 1
    invoke-direct {p0, p2}, Ljava/io/FilterInputStream;-><init>(Ljava/io/InputStream;)V

    .line 2
    .line 3
    .line 4
    const/4 p2, 0x0

    .line 5
    iput-boolean p2, p0, Lfjs;->g:Z

    .line 6
    .line 7
    iput-boolean p2, p0, Lfjs;->h:Z

    .line 8
    .line 9
    iput-boolean p2, p0, Lfjs;->i:Z

    .line 10
    .line 11
    iput-object p3, p0, Lfjs;->b:Ljava/io/OutputStream;

    .line 12
    .line 13
    iput-object p4, p0, Lfjs;->d:Ljava/io/OutputStream;

    .line 14
    .line 15
    iput-object p5, p0, Lfjs;->e:Ljava/lang/Runnable;

    .line 16
    .line 17
    const/4 p2, 0x0

    .line 18
    if-eqz p3, :cond_0

    .line 19
    .line 20
    const/4 p3, 0x1

    .line 21
    :try_start_0
    invoke-static {p1, p3}, Lsnb;->b(Landroid/content/Context;I)Lcom/google/audio/hearing/common/OggOpusEncoder;

    .line 22
    .line 23
    .line 24
    move-result-object p2
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 25
    goto :goto_0

    .line 26
    :catchall_0
    move-exception v0

    .line 27
    move-object v6, v0

    .line 28
    sget-object p1, Lfjs;->a:Lxhg;

    .line 29
    .line 30
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 31
    .line 32
    .line 33
    move-result-object v0

    .line 34
    const/16 v4, 0x39

    .line 35
    .line 36
    const-string v5, "CachingInputStream.java"

    .line 37
    .line 38
    const-string v1, "Failed to initialize OggOpusEncoder [Lite]"

    .line 39
    .line 40
    const-string v2, "com/google/android/apps/inputmethod/libs/agenticdictation/lite/CachingInputStream"

    .line 41
    .line 42
    const-string v3, "createEncoder"

    .line 43
    .line 44
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 45
    .line 46
    .line 47
    :cond_0
    :goto_0
    iput-object p2, p0, Lfjs;->c:Lcom/google/audio/hearing/common/OggOpusEncoder;

    .line 48
    .line 49
    return-void
.end method

.method private final declared-synchronized a([BII)V
    .locals 7

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-boolean v0, p0, Lfjs;->h:Z

    .line 3
    .line 4
    if-nez v0, :cond_2

    .line 5
    .line 6
    iget-object v0, p0, Lfjs;->c:Lcom/google/audio/hearing/common/OggOpusEncoder;

    .line 7
    .line 8
    if-eqz v0, :cond_2

    .line 9
    .line 10
    iget-object v1, p0, Lfjs;->b:Ljava/io/OutputStream;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 11
    .line 12
    if-eqz v1, :cond_2

    .line 13
    .line 14
    :try_start_1
    iget-boolean v1, p0, Lfjs;->g:Z

    .line 15
    .line 16
    const/4 v2, 0x1

    .line 17
    if-eqz v1, :cond_0

    .line 18
    .line 19
    iget-byte v1, p0, Lfjs;->f:B

    .line 20
    .line 21
    aget-byte v3, p1, p2

    .line 22
    .line 23
    const/4 v4, 0x2

    .line 24
    new-array v5, v4, [B

    .line 25
    .line 26
    const/4 v6, 0x0

    .line 27
    aput-byte v1, v5, v6

    .line 28
    .line 29
    aput-byte v3, v5, v2

    .line 30
    .line 31
    iput-boolean v6, p0, Lfjs;->g:Z

    .line 32
    .line 33
    add-int/lit8 p2, p2, 0x1

    .line 34
    .line 35
    add-int/lit8 p3, p3, -0x1

    .line 36
    .line 37
    invoke-virtual {v0, v5, v6, v4}, Lcom/google/audio/hearing/common/OggOpusEncoder;->b([BII)[B

    .line 38
    .line 39
    .line 40
    move-result-object v1

    .line 41
    invoke-direct {p0, v1}, Lfjs;->e([B)V

    .line 42
    .line 43
    .line 44
    :cond_0
    and-int/lit8 v1, p3, -0x2

    .line 45
    .line 46
    if-lez v1, :cond_1

    .line 47
    .line 48
    invoke-virtual {v0, p1, p2, v1}, Lcom/google/audio/hearing/common/OggOpusEncoder;->b([BII)[B

    .line 49
    .line 50
    .line 51
    move-result-object v0

    .line 52
    invoke-direct {p0, v0}, Lfjs;->e([B)V

    .line 53
    .line 54
    .line 55
    :cond_1
    and-int/2addr p3, v2

    .line 56
    if-eqz p3, :cond_2

    .line 57
    .line 58
    add-int/2addr p2, v1

    .line 59
    aget-byte p1, p1, p2

    .line 60
    .line 61
    iput-byte p1, p0, Lfjs;->f:B

    .line 62
    .line 63
    iput-boolean v2, p0, Lfjs;->g:Z
    :try_end_1
    .catch Ljava/io/IOException; {:try_start_1 .. :try_end_1} :catch_1
    .catch Ljava/lang/RuntimeException; {:try_start_1 .. :try_end_1} :catch_0
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 64
    .line 65
    goto :goto_1

    .line 66
    :catch_0
    move-exception v0

    .line 67
    goto :goto_0

    .line 68
    :catch_1
    move-exception v0

    .line 69
    :goto_0
    move-object p1, v0

    .line 70
    move-object v6, p1

    .line 71
    :try_start_2
    sget-object p1, Lfjs;->a:Lxhg;

    .line 72
    .line 73
    invoke-virtual {p1}, Lxgw;->c()Lxhu;

    .line 74
    .line 75
    .line 76
    move-result-object v0

    .line 77
    const-string v1, "Failed to encode audio for caching [Lite]"

    .line 78
    .line 79
    const-string v2, "com/google/android/apps/inputmethod/libs/agenticdictation/lite/CachingInputStream"

    .line 80
    .line 81
    const-string v3, "encodeBytes"

    .line 82
    .line 83
    const-string v5, "CachingInputStream.java"

    .line 84
    .line 85
    const/16 v4, 0x81

    .line 86
    .line 87
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 88
    .line 89
    .line 90
    invoke-direct {p0}, Lfjs;->c()V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 91
    .line 92
    .line 93
    monitor-exit p0

    .line 94
    goto :goto_2

    .line 95
    :cond_2
    :goto_1
    monitor-exit p0

    .line 96
    :goto_2
    return-void

    .line 97
    :goto_3
    :try_start_3
    monitor-exit p0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 98
    throw p1

    .line 99
    :catchall_0
    move-exception v0

    .line 100
    move-object p1, v0

    .line 101
    goto :goto_3
.end method

.method private final declared-synchronized b()V
    .locals 7

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-boolean v0, p0, Lfjs;->h:Z

    .line 3
    .line 4
    if-nez v0, :cond_0

    .line 5
    .line 6
    const/4 v0, 0x1

    .line 7
    iput-boolean v0, p0, Lfjs;->h:Z

    .line 8
    .line 9
    const/4 v0, 0x0

    .line 10
    iput-boolean v0, p0, Lfjs;->g:Z

    .line 11
    .line 12
    iget-object v0, p0, Lfjs;->c:Lcom/google/audio/hearing/common/OggOpusEncoder;

    .line 13
    .line 14
    if-eqz v0, :cond_0

    .line 15
    .line 16
    iget-object v1, p0, Lfjs;->b:Ljava/io/OutputStream;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 17
    .line 18
    if-eqz v1, :cond_0

    .line 19
    .line 20
    :try_start_1
    invoke-virtual {v0}, Lcom/google/audio/hearing/common/OggOpusEncoder;->a()[B

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    invoke-direct {p0, v0}, Lfjs;->e([B)V
    :try_end_1
    .catch Ljava/io/IOException; {:try_start_1 .. :try_end_1} :catch_1
    .catch Ljava/lang/RuntimeException; {:try_start_1 .. :try_end_1} :catch_0
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 25
    .line 26
    .line 27
    goto :goto_1

    .line 28
    :catch_0
    move-exception v0

    .line 29
    goto :goto_0

    .line 30
    :catch_1
    move-exception v0

    .line 31
    :goto_0
    move-object v6, v0

    .line 32
    :try_start_2
    sget-object v0, Lfjs;->a:Lxhg;

    .line 33
    .line 34
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 35
    .line 36
    .line 37
    move-result-object v0

    .line 38
    const-string v1, "Failed to flush audio encoder [Lite]"

    .line 39
    .line 40
    const-string v2, "com/google/android/apps/inputmethod/libs/agenticdictation/lite/CachingInputStream"

    .line 41
    .line 42
    const-string v3, "finishEncoding"

    .line 43
    .line 44
    const-string v5, "CachingInputStream.java"

    .line 45
    .line 46
    const/16 v4, 0xa6

    .line 47
    .line 48
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 49
    .line 50
    .line 51
    monitor-exit p0

    .line 52
    goto :goto_2

    .line 53
    :cond_0
    :goto_1
    monitor-exit p0

    .line 54
    :goto_2
    return-void

    .line 55
    :goto_3
    :try_start_3
    monitor-exit p0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 56
    throw v0

    .line 57
    :catchall_0
    move-exception v0

    .line 58
    goto :goto_3
.end method

.method private final declared-synchronized c()V
    .locals 7

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-boolean v0, p0, Lfjs;->h:Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 3
    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    monitor-exit p0

    .line 7
    goto :goto_1

    .line 8
    :cond_0
    const/4 v0, 0x1

    .line 9
    :try_start_1
    iput-boolean v0, p0, Lfjs;->h:Z

    .line 10
    .line 11
    const/4 v0, 0x0

    .line 12
    iput-boolean v0, p0, Lfjs;->g:Z

    .line 13
    .line 14
    iget-object v0, p0, Lfjs;->c:Lcom/google/audio/hearing/common/OggOpusEncoder;
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 15
    .line 16
    if-eqz v0, :cond_1

    .line 17
    .line 18
    :try_start_2
    invoke-virtual {v0}, Lcom/google/audio/hearing/common/OggOpusEncoder;->a()[B
    :try_end_2
    .catch Ljava/lang/RuntimeException; {:try_start_2 .. :try_end_2} :catch_0
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 19
    .line 20
    .line 21
    goto :goto_0

    .line 22
    :catch_0
    move-exception v0

    .line 23
    move-object v6, v0

    .line 24
    :try_start_3
    sget-object v0, Lfjs;->a:Lxhg;

    .line 25
    .line 26
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 27
    .line 28
    .line 29
    move-result-object v0

    .line 30
    const-string v1, "Failed to stop audio encoder after error [Lite]"

    .line 31
    .line 32
    const-string v2, "com/google/android/apps/inputmethod/libs/agenticdictation/lite/CachingInputStream"

    .line 33
    .line 34
    const-string v3, "handleCacheWriteError"

    .line 35
    .line 36
    const-string v5, "CachingInputStream.java"

    .line 37
    .line 38
    const/16 v4, 0x90

    .line 39
    .line 40
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 41
    .line 42
    .line 43
    :cond_1
    :goto_0
    iget-object v0, p0, Lfjs;->e:Ljava/lang/Runnable;

    .line 44
    .line 45
    invoke-interface {v0}, Ljava/lang/Runnable;->run()V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 46
    .line 47
    .line 48
    monitor-exit p0

    .line 49
    :goto_1
    return-void

    .line 50
    :goto_2
    :try_start_4
    monitor-exit p0
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    .line 51
    throw v0

    .line 52
    :catchall_0
    move-exception v0

    .line 53
    goto :goto_2
.end method

.method private final d([BII)V
    .locals 7

    .line 1
    iget-boolean v0, p0, Lfjs;->h:Z

    .line 2
    .line 3
    if-nez v0, :cond_1

    .line 4
    .line 5
    iget-object v0, p0, Lfjs;->d:Ljava/io/OutputStream;

    .line 6
    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    :try_start_0
    invoke-virtual {v0, p1, p2, p3}, Ljava/io/OutputStream;->write([BII)V
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 10
    .line 11
    .line 12
    goto :goto_0

    .line 13
    :catch_0
    move-exception v0

    .line 14
    move-object v6, v0

    .line 15
    sget-object p1, Lfjs;->a:Lxhg;

    .line 16
    .line 17
    invoke-virtual {p1}, Lxgw;->c()Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    const/16 v4, 0x62

    .line 22
    .line 23
    const-string v5, "CachingInputStream.java"

    .line 24
    .line 25
    const-string v1, "Failed to write to cached PCM audio stream [Lite]"

    .line 26
    .line 27
    const-string v2, "com/google/android/apps/inputmethod/libs/agenticdictation/lite/CachingInputStream"

    .line 28
    .line 29
    const-string v3, "processBytes"

    .line 30
    .line 31
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 32
    .line 33
    .line 34
    invoke-direct {p0}, Lfjs;->c()V

    .line 35
    .line 36
    .line 37
    goto :goto_1

    .line 38
    :cond_0
    :goto_0
    iget-object v0, p0, Lfjs;->c:Lcom/google/audio/hearing/common/OggOpusEncoder;

    .line 39
    .line 40
    if-eqz v0, :cond_1

    .line 41
    .line 42
    iget-object v0, p0, Lfjs;->b:Ljava/io/OutputStream;

    .line 43
    .line 44
    if-eqz v0, :cond_1

    .line 45
    .line 46
    invoke-direct {p0, p1, p2, p3}, Lfjs;->a([BII)V

    .line 47
    .line 48
    .line 49
    :cond_1
    :goto_1
    return-void
.end method

.method private final e([B)V
    .locals 1

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    array-length v0, p1

    .line 4
    if-lez v0, :cond_0

    .line 5
    .line 6
    iget-object p0, p0, Lfjs;->b:Ljava/io/OutputStream;

    .line 7
    .line 8
    if-eqz p0, :cond_0

    .line 9
    .line 10
    invoke-virtual {p0, p1}, Ljava/io/OutputStream;->write([B)V

    .line 11
    .line 12
    .line 13
    :cond_0
    return-void
.end method


# virtual methods
.method public final close()V
    .locals 1

    .line 1
    iget-boolean v0, p0, Lfjs;->i:Z

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    const/4 v0, 0x1

    .line 6
    iput-boolean v0, p0, Lfjs;->i:Z

    .line 7
    .line 8
    :try_start_0
    invoke-direct {p0}, Lfjs;->b()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 9
    .line 10
    .line 11
    invoke-super {p0}, Ljava/io/FilterInputStream;->close()V

    .line 12
    .line 13
    .line 14
    goto :goto_0

    .line 15
    :catchall_0
    move-exception v0

    .line 16
    invoke-super {p0}, Ljava/io/FilterInputStream;->close()V

    .line 17
    .line 18
    .line 19
    throw v0

    .line 20
    :cond_0
    :goto_0
    return-void
.end method

.method public final read()I
    .locals 5

    .line 1
    invoke-super {p0}, Ljava/io/FilterInputStream;->read()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, -0x1

    .line 6
    if-eq v0, v1, :cond_0

    .line 7
    .line 8
    int-to-byte v1, v0

    .line 9
    const/4 v2, 0x1

    .line 10
    new-array v3, v2, [B

    .line 11
    .line 12
    const/4 v4, 0x0

    .line 13
    aput-byte v1, v3, v4

    .line 14
    .line 15
    invoke-direct {p0, v3, v4, v2}, Lfjs;->d([BII)V

    .line 16
    .line 17
    .line 18
    goto :goto_0

    .line 19
    :cond_0
    invoke-direct {p0}, Lfjs;->b()V

    .line 20
    .line 21
    .line 22
    :goto_0
    return v0
.end method

.method public final read([B)I
    .locals 2

    const/4 v0, 0x0

    .line 23
    array-length v1, p1

    invoke-virtual {p0, p1, v0, v1}, Lfjs;->read([BII)I

    move-result p0

    return p0
.end method

.method public final read([BII)I
    .locals 0

    .line 24
    invoke-super {p0, p1, p2, p3}, Ljava/io/FilterInputStream;->read([BII)I

    move-result p3

    if-lez p3, :cond_0

    .line 25
    invoke-direct {p0, p1, p2, p3}, Lfjs;->d([BII)V

    goto :goto_0

    :cond_0
    const/4 p1, -0x1

    if-ne p3, p1, :cond_1

    .line 26
    invoke-direct {p0}, Lfjs;->b()V

    move p3, p1

    :cond_1
    :goto_0
    return p3
.end method

.method public final synthetic transferTo(Ljava/io/OutputStream;)J
    .locals 0

    .line 1
    invoke-static {p0, p1}, Lj$/io/DesugarInputStream;->transferTo(Ljava/io/InputStream;Ljava/io/OutputStream;)J

    .line 2
    .line 3
    .line 4
    move-result-wide p0

    .line 5
    return-wide p0
.end method
