.class final Lacfs;
.super Lorg/chromium/net/BidirectionalStream$Callback;
.source "PG"


# instance fields
.field final synthetic a:Lacfw;

.field private b:Ljava/util/List;


# direct methods
.method public constructor <init>(Lacfw;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lacfs;->a:Lacfw;

    .line 5
    .line 6
    invoke-direct {p0}, Lorg/chromium/net/BidirectionalStream$Callback;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method private final a(Ljava/util/List;Z)V
    .locals 5

    .line 1
    new-instance v0, Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 4
    .line 5
    .line 6
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 7
    .line 8
    .line 9
    move-result-object p1

    .line 10
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 11
    .line 12
    .line 13
    move-result v1

    .line 14
    if-eqz v1, :cond_0

    .line 15
    .line 16
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 17
    .line 18
    .line 19
    move-result-object v1

    .line 20
    check-cast v1, Ljava/util/Map$Entry;

    .line 21
    .line 22
    invoke-interface {v1}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 23
    .line 24
    .line 25
    move-result-object v2

    .line 26
    check-cast v2, Ljava/lang/String;

    .line 27
    .line 28
    invoke-interface {v0, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 29
    .line 30
    .line 31
    invoke-interface {v1}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 32
    .line 33
    .line 34
    move-result-object v1

    .line 35
    check-cast v1, Ljava/lang/String;

    .line 36
    .line 37
    invoke-interface {v0, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 38
    .line 39
    .line 40
    goto :goto_0

    .line 41
    :cond_0
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 42
    .line 43
    .line 44
    move-result p1

    .line 45
    new-array p1, p1, [[B

    .line 46
    .line 47
    const/4 v1, 0x0

    .line 48
    :goto_1
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 49
    .line 50
    .line 51
    move-result v2

    .line 52
    if-ge v1, v2, :cond_1

    .line 53
    .line 54
    invoke-interface {v0, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 55
    .line 56
    .line 57
    move-result-object v2

    .line 58
    check-cast v2, Ljava/lang/String;

    .line 59
    .line 60
    sget-object v3, Ljava/nio/charset/StandardCharsets;->UTF_8:Ljava/nio/charset/Charset;

    .line 61
    .line 62
    invoke-virtual {v2, v3}, Ljava/lang/String;->getBytes(Ljava/nio/charset/Charset;)[B

    .line 63
    .line 64
    .line 65
    move-result-object v2

    .line 66
    aput-object v2, p1, v1

    .line 67
    .line 68
    add-int/lit8 v2, v1, 0x1

    .line 69
    .line 70
    invoke-interface {v0, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 71
    .line 72
    .line 73
    move-result-object v3

    .line 74
    check-cast v3, Ljava/lang/String;

    .line 75
    .line 76
    sget-object v4, Ljava/nio/charset/StandardCharsets;->UTF_8:Ljava/nio/charset/Charset;

    .line 77
    .line 78
    invoke-virtual {v3, v4}, Ljava/lang/String;->getBytes(Ljava/nio/charset/Charset;)[B

    .line 79
    .line 80
    .line 81
    move-result-object v3

    .line 82
    aput-object v3, p1, v2

    .line 83
    .line 84
    add-int/lit8 v1, v1, 0x2

    .line 85
    .line 86
    goto :goto_1

    .line 87
    :cond_1
    invoke-static {p1}, Lacoi;->b([[B)[[B

    .line 88
    .line 89
    .line 90
    move-result-object p1

    .line 91
    sget-object v0, Lacam;->a:Ljava/nio/charset/Charset;

    .line 92
    .line 93
    new-instance v0, Lacca;

    .line 94
    .line 95
    invoke-direct {v0, p1}, Lacca;-><init>([[B)V

    .line 96
    .line 97
    .line 98
    iget-object p0, p0, Lacfs;->a:Lacfw;

    .line 99
    .line 100
    sget p1, Lacfv;->i:I

    .line 101
    .line 102
    iget-object p0, p0, Lacfw;->p:Lacfv;

    .line 103
    .line 104
    iget-object p1, p0, Lacfv;->a:Ljava/lang/Object;

    .line 105
    .line 106
    monitor-enter p1

    .line 107
    if-eqz p2, :cond_2

    .line 108
    .line 109
    :try_start_0
    invoke-virtual {p0, v0}, Lacjf;->p(Lacca;)V

    .line 110
    .line 111
    .line 112
    goto :goto_2

    .line 113
    :cond_2
    invoke-virtual {p0, v0}, Lacjf;->o(Lacca;)V

    .line 114
    .line 115
    .line 116
    :goto_2
    monitor-exit p1

    .line 117
    return-void

    .line 118
    :goto_3
    monitor-exit p1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 119
    throw p0

    .line 120
    :catchall_0
    move-exception p0

    .line 121
    goto :goto_3
.end method

.method private static final b(Lorg/chromium/net/UrlResponseInfo;)Lacdg;
    .locals 0

    .line 1
    invoke-virtual {p0}, Lorg/chromium/net/UrlResponseInfo;->getHttpStatusCode()I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    invoke-static {p0}, Lacjc;->a(I)Lacdg;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    return-object p0
.end method


# virtual methods
.method public final onCanceled(Lorg/chromium/net/BidirectionalStream;Lorg/chromium/net/UrlResponseInfo;)V
    .locals 1

    .line 1
    sget p1, Lacfv;->i:I

    .line 2
    .line 3
    iget-object p1, p0, Lacfs;->a:Lacfw;

    .line 4
    .line 5
    iget-object p1, p1, Lacfw;->p:Lacfv;

    .line 6
    .line 7
    iget-object v0, p1, Lacfv;->a:Ljava/lang/Object;

    .line 8
    .line 9
    monitor-enter v0

    .line 10
    :try_start_0
    iget-object p1, p1, Lacfv;->e:Lacdg;

    .line 11
    .line 12
    if-nez p1, :cond_1

    .line 13
    .line 14
    if-eqz p2, :cond_0

    .line 15
    .line 16
    invoke-static {p2}, Lacfs;->b(Lorg/chromium/net/UrlResponseInfo;)Lacdg;

    .line 17
    .line 18
    .line 19
    move-result-object p1

    .line 20
    goto :goto_0

    .line 21
    :cond_0
    sget-object p1, Lacdg;->c:Lacdg;

    .line 22
    .line 23
    const-string p2, "stream cancelled without reason"

    .line 24
    .line 25
    invoke-virtual {p1, p2}, Lacdg;->e(Ljava/lang/String;)Lacdg;

    .line 26
    .line 27
    .line 28
    move-result-object p1

    .line 29
    :cond_1
    :goto_0
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 30
    iget-object p0, p0, Lacfs;->a:Lacfw;

    .line 31
    .line 32
    invoke-virtual {p0, p1}, Lacfw;->r(Lacdg;)V

    .line 33
    .line 34
    .line 35
    return-void

    .line 36
    :goto_1
    :try_start_1
    monitor-exit v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 37
    throw p0

    .line 38
    :catchall_0
    move-exception p0

    .line 39
    goto :goto_1
.end method

.method public final onFailed(Lorg/chromium/net/BidirectionalStream;Lorg/chromium/net/UrlResponseInfo;Lorg/chromium/net/CronetException;)V
    .locals 0

    .line 1
    sget-object p1, Lacdg;->l:Lacdg;

    .line 2
    .line 3
    invoke-virtual {p1, p3}, Lacdg;->d(Ljava/lang/Throwable;)Lacdg;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    iget-object p0, p0, Lacfs;->a:Lacfw;

    .line 8
    .line 9
    invoke-virtual {p0, p1}, Lacfw;->r(Lacdg;)V

    .line 10
    .line 11
    .line 12
    return-void
.end method

.method public final onReadCompleted(Lorg/chromium/net/BidirectionalStream;Lorg/chromium/net/UrlResponseInfo;Ljava/nio/ByteBuffer;Z)V
    .locals 1

    .line 1
    invoke-virtual {p3}, Ljava/nio/Buffer;->flip()Ljava/nio/Buffer;

    .line 2
    .line 3
    .line 4
    sget p1, Lacfv;->i:I

    .line 5
    .line 6
    iget-object p1, p0, Lacfs;->a:Lacfw;

    .line 7
    .line 8
    iget-object p1, p1, Lacfw;->p:Lacfv;

    .line 9
    .line 10
    iget-object p2, p1, Lacfv;->a:Ljava/lang/Object;

    .line 11
    .line 12
    monitor-enter p2

    .line 13
    :try_start_0
    iput-boolean p4, p1, Lacfv;->f:Z

    .line 14
    .line 15
    invoke-virtual {p3}, Ljava/nio/ByteBuffer;->remaining()I

    .line 16
    .line 17
    .line 18
    move-result v0

    .line 19
    if-eqz v0, :cond_0

    .line 20
    .line 21
    invoke-virtual {p1, p3}, Lacfv;->f(Ljava/nio/ByteBuffer;)V

    .line 22
    .line 23
    .line 24
    :cond_0
    monitor-exit p2
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 25
    if-eqz p4, :cond_1

    .line 26
    .line 27
    iget-object p1, p0, Lacfs;->b:Ljava/util/List;

    .line 28
    .line 29
    if-eqz p1, :cond_1

    .line 30
    .line 31
    const/4 p2, 0x1

    .line 32
    invoke-direct {p0, p1, p2}, Lacfs;->a(Ljava/util/List;Z)V

    .line 33
    .line 34
    .line 35
    :cond_1
    return-void

    .line 36
    :goto_0
    :try_start_1
    monitor-exit p2
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 37
    throw p0

    .line 38
    :catchall_0
    move-exception p0

    .line 39
    goto :goto_0
.end method

.method public final onResponseHeadersReceived(Lorg/chromium/net/BidirectionalStream;Lorg/chromium/net/UrlResponseInfo;)V
    .locals 1

    .line 1
    invoke-virtual {p2}, Lorg/chromium/net/UrlResponseInfo;->getAllHeadersAsList()Ljava/util/List;

    .line 2
    .line 3
    .line 4
    move-result-object p2

    .line 5
    const/4 v0, 0x0

    .line 6
    invoke-direct {p0, p2, v0}, Lacfs;->a(Ljava/util/List;Z)V

    .line 7
    .line 8
    .line 9
    iget-object p0, p0, Lacfs;->a:Lacfw;

    .line 10
    .line 11
    iget p0, p0, Lacfw;->q:I

    .line 12
    .line 13
    invoke-static {p0}, Ljava/nio/ByteBuffer;->allocateDirect(I)Ljava/nio/ByteBuffer;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    invoke-virtual {p1, p0}, Lorg/chromium/net/BidirectionalStream;->read(Ljava/nio/ByteBuffer;)V

    .line 18
    .line 19
    .line 20
    return-void
.end method

.method public final onResponseTrailersReceived(Lorg/chromium/net/BidirectionalStream;Lorg/chromium/net/UrlResponseInfo;Lorg/chromium/net/UrlResponseInfo$HeaderBlock;)V
    .locals 0

    .line 1
    invoke-virtual {p3}, Lorg/chromium/net/UrlResponseInfo$HeaderBlock;->getAsList()Ljava/util/List;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    iput-object p1, p0, Lacfs;->b:Ljava/util/List;

    .line 6
    .line 7
    sget p2, Lacfv;->i:I

    .line 8
    .line 9
    iget-object p2, p0, Lacfs;->a:Lacfw;

    .line 10
    .line 11
    iget-object p2, p2, Lacfw;->p:Lacfv;

    .line 12
    .line 13
    iget-object p3, p2, Lacfv;->a:Ljava/lang/Object;

    .line 14
    .line 15
    monitor-enter p3

    .line 16
    :try_start_0
    iget-boolean p2, p2, Lacfv;->f:Z

    .line 17
    .line 18
    monitor-exit p3
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 19
    if-eqz p2, :cond_0

    .line 20
    .line 21
    const/4 p2, 0x1

    .line 22
    invoke-direct {p0, p1, p2}, Lacfs;->a(Ljava/util/List;Z)V

    .line 23
    .line 24
    .line 25
    :cond_0
    return-void

    .line 26
    :goto_0
    :try_start_1
    monitor-exit p3
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 27
    throw p0

    .line 28
    :catchall_0
    move-exception p0

    .line 29
    goto :goto_0
.end method

.method public final onStreamReady(Lorg/chromium/net/BidirectionalStream;)V
    .locals 6

    .line 1
    sget p1, Lacfv;->i:I

    .line 2
    .line 3
    iget-object p0, p0, Lacfs;->a:Lacfw;

    .line 4
    .line 5
    iget-object p0, p0, Lacfw;->p:Lacfv;

    .line 6
    .line 7
    iget-object p1, p0, Lacfv;->a:Ljava/lang/Object;

    .line 8
    .line 9
    monitor-enter p1

    .line 10
    :try_start_0
    invoke-virtual {p0}, Lacfv;->d()V

    .line 11
    .line 12
    .line 13
    const/4 v0, 0x1

    .line 14
    iput-boolean v0, p0, Lacfv;->c:Z

    .line 15
    .line 16
    iget-object v0, p0, Lacfv;->b:Ljava/util/Collection;

    .line 17
    .line 18
    invoke-interface {v0}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 19
    .line 20
    .line 21
    move-result-object v1

    .line 22
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 23
    .line 24
    .line 25
    move-result v2

    .line 26
    if-eqz v2, :cond_0

    .line 27
    .line 28
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 29
    .line 30
    .line 31
    move-result-object v2

    .line 32
    check-cast v2, Lacft;

    .line 33
    .line 34
    iget-object v3, p0, Lacfv;->h:Lacfw;

    .line 35
    .line 36
    iget-object v4, v2, Lacft;->a:Ljava/nio/ByteBuffer;

    .line 37
    .line 38
    iget-boolean v5, v2, Lacft;->b:Z

    .line 39
    .line 40
    iget-boolean v2, v2, Lacft;->c:Z

    .line 41
    .line 42
    invoke-virtual {v3, v4, v5, v2}, Lacfw;->s(Ljava/nio/ByteBuffer;ZZ)V

    .line 43
    .line 44
    .line 45
    goto :goto_0

    .line 46
    :cond_0
    invoke-interface {v0}, Ljava/util/Collection;->clear()V

    .line 47
    .line 48
    .line 49
    monitor-exit p1

    .line 50
    return-void

    .line 51
    :goto_1
    monitor-exit p1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 52
    throw p0

    .line 53
    :catchall_0
    move-exception p0

    .line 54
    goto :goto_1
.end method

.method public final onSucceeded(Lorg/chromium/net/BidirectionalStream;Lorg/chromium/net/UrlResponseInfo;)V
    .locals 4

    .line 1
    sget p1, Lacfv;->i:I

    .line 2
    .line 3
    iget-object p1, p0, Lacfs;->a:Lacfw;

    .line 4
    .line 5
    iget-object p1, p1, Lacfw;->p:Lacfv;

    .line 6
    .line 7
    iget-object v0, p1, Lacfv;->a:Ljava/lang/Object;

    .line 8
    .line 9
    monitor-enter v0

    .line 10
    :try_start_0
    iget-object v1, p0, Lacfs;->b:Ljava/util/List;

    .line 11
    .line 12
    const/4 v2, 0x0

    .line 13
    const/4 v3, 0x1

    .line 14
    if-eqz v1, :cond_0

    .line 15
    .line 16
    iget-boolean p1, p1, Lacfv;->f:Z

    .line 17
    .line 18
    if-eqz p1, :cond_0

    .line 19
    .line 20
    move v2, v3

    .line 21
    :cond_0
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 22
    if-nez v2, :cond_3

    .line 23
    .line 24
    iget-object p1, p0, Lacfs;->b:Ljava/util/List;

    .line 25
    .line 26
    if-eqz p1, :cond_1

    .line 27
    .line 28
    invoke-direct {p0, p1, v3}, Lacfs;->a(Ljava/util/List;Z)V

    .line 29
    .line 30
    .line 31
    goto :goto_0

    .line 32
    :cond_1
    if-eqz p2, :cond_2

    .line 33
    .line 34
    invoke-virtual {p2}, Lorg/chromium/net/UrlResponseInfo;->getAllHeadersAsList()Ljava/util/List;

    .line 35
    .line 36
    .line 37
    move-result-object p1

    .line 38
    invoke-direct {p0, p1, v3}, Lacfs;->a(Ljava/util/List;Z)V

    .line 39
    .line 40
    .line 41
    goto :goto_0

    .line 42
    :cond_2
    new-instance p0, Ljava/lang/AssertionError;

    .line 43
    .line 44
    const-string p1, "No response header or trailer"

    .line 45
    .line 46
    invoke-direct {p0, p1}, Ljava/lang/AssertionError;-><init>(Ljava/lang/Object;)V

    .line 47
    .line 48
    .line 49
    throw p0

    .line 50
    :cond_3
    :goto_0
    iget-object p0, p0, Lacfs;->a:Lacfw;

    .line 51
    .line 52
    invoke-static {p2}, Lacfs;->b(Lorg/chromium/net/UrlResponseInfo;)Lacdg;

    .line 53
    .line 54
    .line 55
    move-result-object p1

    .line 56
    invoke-virtual {p0, p1}, Lacfw;->r(Lacdg;)V

    .line 57
    .line 58
    .line 59
    return-void

    .line 60
    :goto_1
    :try_start_1
    monitor-exit v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 61
    throw p0

    .line 62
    :catchall_0
    move-exception p0

    .line 63
    goto :goto_1
.end method

.method public final onWriteCompleted(Lorg/chromium/net/BidirectionalStream;Lorg/chromium/net/UrlResponseInfo;Ljava/nio/ByteBuffer;Z)V
    .locals 0

    .line 1
    sget p1, Lacfv;->i:I

    .line 2
    .line 3
    iget-object p0, p0, Lacfs;->a:Lacfw;

    .line 4
    .line 5
    iget-object p1, p0, Lacfw;->p:Lacfv;

    .line 6
    .line 7
    iget-object p2, p1, Lacfv;->a:Ljava/lang/Object;

    .line 8
    .line 9
    monitor-enter p2

    .line 10
    :try_start_0
    iget-boolean p4, p1, Lacfv;->g:Z

    .line 11
    .line 12
    if-nez p4, :cond_0

    .line 13
    .line 14
    const/4 p4, 0x1

    .line 15
    iput-boolean p4, p1, Lacfv;->g:Z

    .line 16
    .line 17
    iget-object p0, p0, Lacfw;->g:Lacoc;

    .line 18
    .line 19
    invoke-virtual {p0}, Lacoc;->a()V

    .line 20
    .line 21
    .line 22
    :cond_0
    invoke-virtual {p3}, Ljava/nio/ByteBuffer;->position()I

    .line 23
    .line 24
    .line 25
    move-result p0

    .line 26
    invoke-virtual {p1, p0}, Lacgf;->h(I)V

    .line 27
    .line 28
    .line 29
    monitor-exit p2

    .line 30
    return-void

    .line 31
    :goto_0
    monitor-exit p2
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 32
    throw p0

    .line 33
    :catchall_0
    move-exception p0

    .line 34
    goto :goto_0
.end method
