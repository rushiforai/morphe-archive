.class final Lacfu;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lacgb;


# instance fields
.field final synthetic a:Lacfw;


# direct methods
.method public constructor <init>(Lacfw;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lacfu;->a:Lacfw;

    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final a(Lacdg;)V
    .locals 4

    .line 1
    sget v0, Lacfv;->i:I

    .line 2
    .line 3
    iget-object p0, p0, Lacfu;->a:Lacfw;

    .line 4
    .line 5
    iget-object v0, p0, Lacfw;->p:Lacfv;

    .line 6
    .line 7
    iget-object v1, v0, Lacfv;->a:Ljava/lang/Object;

    .line 8
    .line 9
    monitor-enter v1

    .line 10
    :try_start_0
    iget-boolean v2, v0, Lacfv;->d:Z

    .line 11
    .line 12
    if-eqz v2, :cond_0

    .line 13
    .line 14
    monitor-exit v1

    .line 15
    goto :goto_2

    .line 16
    :cond_0
    const/4 v2, 0x1

    .line 17
    iput-boolean v2, v0, Lacfv;->d:Z

    .line 18
    .line 19
    iput-object p1, v0, Lacfv;->e:Lacdg;

    .line 20
    .line 21
    iget-object v0, v0, Lacfv;->b:Ljava/util/Collection;

    .line 22
    .line 23
    invoke-interface {v0}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 24
    .line 25
    .line 26
    move-result-object v2

    .line 27
    :goto_0
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 28
    .line 29
    .line 30
    move-result v3

    .line 31
    if-eqz v3, :cond_1

    .line 32
    .line 33
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 34
    .line 35
    .line 36
    move-result-object v3

    .line 37
    check-cast v3, Lacft;

    .line 38
    .line 39
    iget-object v3, v3, Lacft;->a:Ljava/nio/ByteBuffer;

    .line 40
    .line 41
    invoke-virtual {v3}, Ljava/nio/ByteBuffer;->clear()Ljava/nio/Buffer;

    .line 42
    .line 43
    .line 44
    goto :goto_0

    .line 45
    :cond_1
    invoke-interface {v0}, Ljava/util/Collection;->clear()V

    .line 46
    .line 47
    .line 48
    iget-object v0, p0, Lacfw;->l:Lorg/chromium/net/BidirectionalStream;

    .line 49
    .line 50
    if-eqz v0, :cond_2

    .line 51
    .line 52
    invoke-virtual {v0}, Lorg/chromium/net/BidirectionalStream;->cancel()V

    .line 53
    .line 54
    .line 55
    goto :goto_1

    .line 56
    :cond_2
    iget-object v0, p0, Lacfw;->j:Lacfy;

    .line 57
    .line 58
    invoke-virtual {v0, p0, p1}, Lacfy;->a(Lacfw;Lacdg;)V

    .line 59
    .line 60
    .line 61
    :goto_1
    monitor-exit v1

    .line 62
    :goto_2
    return-void

    .line 63
    :goto_3
    monitor-exit v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 64
    throw p0

    .line 65
    :catchall_0
    move-exception p0

    .line 66
    goto :goto_3
.end method

.method public final b(Lacon;ZZI)V
    .locals 2

    .line 1
    sget p4, Lacfv;->i:I

    .line 2
    .line 3
    iget-object p0, p0, Lacfu;->a:Lacfw;

    .line 4
    .line 5
    iget-object p4, p0, Lacfw;->p:Lacfv;

    .line 6
    .line 7
    iget-object v0, p4, Lacfv;->a:Ljava/lang/Object;

    .line 8
    .line 9
    monitor-enter v0

    .line 10
    :try_start_0
    iget-boolean v1, p4, Lacfv;->d:Z

    .line 11
    .line 12
    if-eqz v1, :cond_0

    .line 13
    .line 14
    monitor-exit v0

    .line 15
    goto :goto_2

    .line 16
    :cond_0
    if-eqz p1, :cond_1

    .line 17
    .line 18
    check-cast p1, Lacfz;

    .line 19
    .line 20
    iget-object p1, p1, Lacfz;->a:Ljava/nio/ByteBuffer;

    .line 21
    .line 22
    invoke-virtual {p1}, Ljava/nio/Buffer;->flip()Ljava/nio/Buffer;

    .line 23
    .line 24
    .line 25
    goto :goto_0

    .line 26
    :cond_1
    sget-object p1, Lacfw;->a:Ljava/nio/ByteBuffer;

    .line 27
    .line 28
    :goto_0
    invoke-virtual {p1}, Ljava/nio/ByteBuffer;->remaining()I

    .line 29
    .line 30
    .line 31
    move-result v1

    .line 32
    invoke-virtual {p0, v1}, Lacgg;->w(I)V

    .line 33
    .line 34
    .line 35
    iget-boolean v1, p4, Lacfv;->c:Z

    .line 36
    .line 37
    if-nez v1, :cond_2

    .line 38
    .line 39
    new-instance p0, Lacft;

    .line 40
    .line 41
    invoke-direct {p0, p1, p2, p3}, Lacft;-><init>(Ljava/nio/ByteBuffer;ZZ)V

    .line 42
    .line 43
    .line 44
    iget-object p1, p4, Lacfv;->b:Ljava/util/Collection;

    .line 45
    .line 46
    invoke-interface {p1, p0}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 47
    .line 48
    .line 49
    goto :goto_1

    .line 50
    :cond_2
    invoke-virtual {p0, p1, p2, p3}, Lacfw;->s(Ljava/nio/ByteBuffer;ZZ)V

    .line 51
    .line 52
    .line 53
    :goto_1
    monitor-exit v0

    .line 54
    :goto_2
    return-void

    .line 55
    :goto_3
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 56
    throw p0

    .line 57
    :catchall_0
    move-exception p0

    .line 58
    goto :goto_3
.end method

.method public final c(Lacca;)V
    .locals 8

    .line 1
    iget-object p0, p0, Lacfu;->a:Lacfw;

    .line 2
    .line 3
    iget-object p1, p0, Lacfw;->k:Ljava/lang/Runnable;

    .line 4
    .line 5
    invoke-interface {p1}, Ljava/lang/Runnable;->run()V

    .line 6
    .line 7
    .line 8
    iget-object p1, p0, Lacfw;->r:Lacfq;

    .line 9
    .line 10
    if-eqz p1, :cond_7

    .line 11
    .line 12
    new-instance p1, Lacfs;

    .line 13
    .line 14
    invoke-direct {p1, p0}, Lacfs;-><init>(Lacfw;)V

    .line 15
    .line 16
    .line 17
    iget-object v0, p0, Lacfw;->e:Ljava/lang/String;

    .line 18
    .line 19
    iget-object v1, p0, Lacfw;->r:Lacfq;

    .line 20
    .line 21
    iget-object v2, p0, Lacfw;->h:Ljava/util/concurrent/Executor;

    .line 22
    .line 23
    iget-boolean v3, v1, Lacfq;->b:Z

    .line 24
    .line 25
    iget-object v4, v1, Lacfq;->a:Lorg/chromium/net/CronetEngine;

    .line 26
    .line 27
    invoke-virtual {v4, v0, p1, v2}, Lorg/chromium/net/CronetEngine;->newBidirectionalStreamBuilder(Ljava/lang/String;Lorg/chromium/net/BidirectionalStream$Callback;Ljava/util/concurrent/Executor;)Lorg/chromium/net/BidirectionalStream$Builder;

    .line 28
    .line 29
    .line 30
    move-result-object p1

    .line 31
    if-eqz v3, :cond_0

    .line 32
    .line 33
    iget v0, v1, Lacfq;->c:I

    .line 34
    .line 35
    invoke-virtual {p1, v0}, Lorg/chromium/net/BidirectionalStream$Builder;->setTrafficStatsTag(I)Lorg/chromium/net/BidirectionalStream$Builder;

    .line 36
    .line 37
    .line 38
    :cond_0
    iget-boolean v0, v1, Lacfq;->d:Z

    .line 39
    .line 40
    if-eqz v0, :cond_1

    .line 41
    .line 42
    iget v0, v1, Lacfq;->e:I

    .line 43
    .line 44
    invoke-virtual {p1, v0}, Lorg/chromium/net/BidirectionalStream$Builder;->setTrafficStatsUid(I)Lorg/chromium/net/BidirectionalStream$Builder;

    .line 45
    .line 46
    .line 47
    :cond_1
    iget-boolean v0, p0, Lacfw;->m:Z

    .line 48
    .line 49
    if-eqz v0, :cond_2

    .line 50
    .line 51
    const/4 v0, 0x1

    .line 52
    invoke-virtual {p1, v0}, Lorg/chromium/net/BidirectionalStream$Builder;->delayRequestHeadersUntilFirstFlush(Z)Lorg/chromium/net/BidirectionalStream$Builder;

    .line 53
    .line 54
    .line 55
    :cond_2
    iget-object v0, p0, Lacfw;->n:Ljava/lang/Object;

    .line 56
    .line 57
    if-nez v0, :cond_3

    .line 58
    .line 59
    iget-object v0, p0, Lacfw;->o:Ljava/util/Collection;

    .line 60
    .line 61
    if-eqz v0, :cond_4

    .line 62
    .line 63
    goto :goto_0

    .line 64
    :cond_3
    invoke-virtual {p1, v0}, Lorg/chromium/net/BidirectionalStream$Builder;->addRequestAnnotation(Ljava/lang/Object;)Lorg/chromium/net/BidirectionalStream$Builder;

    .line 65
    .line 66
    .line 67
    :goto_0
    iget-object v0, p0, Lacfw;->o:Ljava/util/Collection;

    .line 68
    .line 69
    if-eqz v0, :cond_4

    .line 70
    .line 71
    invoke-interface {v0}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 72
    .line 73
    .line 74
    move-result-object v0

    .line 75
    :goto_1
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 76
    .line 77
    .line 78
    move-result v1

    .line 79
    if-eqz v1, :cond_4

    .line 80
    .line 81
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 82
    .line 83
    .line 84
    move-result-object v1

    .line 85
    invoke-virtual {p1, v1}, Lorg/chromium/net/BidirectionalStream$Builder;->addRequestAnnotation(Ljava/lang/Object;)Lorg/chromium/net/BidirectionalStream$Builder;

    .line 86
    .line 87
    .line 88
    goto :goto_1

    .line 89
    :cond_4
    sget-object v0, Lacjc;->i:Lacbv;

    .line 90
    .line 91
    iget-object v0, v0, Lacbv;->a:Ljava/lang/String;

    .line 92
    .line 93
    iget-object v1, p0, Lacfw;->f:Ljava/lang/String;

    .line 94
    .line 95
    invoke-virtual {p1, v0, v1}, Lorg/chromium/net/BidirectionalStream$Builder;->addHeader(Ljava/lang/String;Ljava/lang/String;)Lorg/chromium/net/BidirectionalStream$Builder;

    .line 96
    .line 97
    .line 98
    sget-object v1, Lacjc;->g:Lacbv;

    .line 99
    .line 100
    iget-object v1, v1, Lacbv;->a:Ljava/lang/String;

    .line 101
    .line 102
    const-string v2, "application/grpc"

    .line 103
    .line 104
    invoke-virtual {p1, v1, v2}, Lorg/chromium/net/BidirectionalStream$Builder;->addHeader(Ljava/lang/String;Ljava/lang/String;)Lorg/chromium/net/BidirectionalStream$Builder;

    .line 105
    .line 106
    .line 107
    const-string v2, "te"

    .line 108
    .line 109
    const-string v3, "trailers"

    .line 110
    .line 111
    invoke-virtual {p1, v2, v3}, Lorg/chromium/net/BidirectionalStream$Builder;->addHeader(Ljava/lang/String;Ljava/lang/String;)Lorg/chromium/net/BidirectionalStream$Builder;

    .line 112
    .line 113
    .line 114
    iget-object v2, p0, Lacfw;->i:Lacca;

    .line 115
    .line 116
    invoke-static {v2}, Lacoi;->a(Lacca;)[[B

    .line 117
    .line 118
    .line 119
    move-result-object v2

    .line 120
    const/4 v3, 0x0

    .line 121
    :goto_2
    array-length v4, v2

    .line 122
    if-ge v3, v4, :cond_6

    .line 123
    .line 124
    new-instance v4, Ljava/lang/String;

    .line 125
    .line 126
    aget-object v5, v2, v3

    .line 127
    .line 128
    sget-object v6, Ljava/nio/charset/StandardCharsets;->UTF_8:Ljava/nio/charset/Charset;

    .line 129
    .line 130
    invoke-direct {v4, v5, v6}, Ljava/lang/String;-><init>([BLjava/nio/charset/Charset;)V

    .line 131
    .line 132
    .line 133
    invoke-virtual {v1, v4}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z

    .line 134
    .line 135
    .line 136
    move-result v5

    .line 137
    if-nez v5, :cond_5

    .line 138
    .line 139
    invoke-virtual {v0, v4}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z

    .line 140
    .line 141
    .line 142
    move-result v5

    .line 143
    if-nez v5, :cond_5

    .line 144
    .line 145
    sget-object v5, Lacjc;->h:Lacbv;

    .line 146
    .line 147
    iget-object v5, v5, Lacbv;->a:Ljava/lang/String;

    .line 148
    .line 149
    invoke-virtual {v5, v4}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z

    .line 150
    .line 151
    .line 152
    move-result v5

    .line 153
    if-nez v5, :cond_5

    .line 154
    .line 155
    add-int/lit8 v5, v3, 0x1

    .line 156
    .line 157
    new-instance v6, Ljava/lang/String;

    .line 158
    .line 159
    aget-object v5, v2, v5

    .line 160
    .line 161
    sget-object v7, Ljava/nio/charset/StandardCharsets;->UTF_8:Ljava/nio/charset/Charset;

    .line 162
    .line 163
    invoke-direct {v6, v5, v7}, Ljava/lang/String;-><init>([BLjava/nio/charset/Charset;)V

    .line 164
    .line 165
    .line 166
    invoke-virtual {p1, v4, v6}, Lorg/chromium/net/BidirectionalStream$Builder;->addHeader(Ljava/lang/String;Ljava/lang/String;)Lorg/chromium/net/BidirectionalStream$Builder;

    .line 167
    .line 168
    .line 169
    :cond_5
    add-int/lit8 v3, v3, 0x2

    .line 170
    .line 171
    goto :goto_2

    .line 172
    :cond_6
    invoke-virtual {p1}, Lorg/chromium/net/BidirectionalStream$Builder;->build()Lorg/chromium/net/BidirectionalStream;

    .line 173
    .line 174
    .line 175
    move-result-object p1

    .line 176
    iput-object p1, p0, Lacfw;->l:Lorg/chromium/net/BidirectionalStream;

    .line 177
    .line 178
    iget-object p0, p0, Lacfw;->l:Lorg/chromium/net/BidirectionalStream;

    .line 179
    .line 180
    invoke-virtual {p0}, Lorg/chromium/net/BidirectionalStream;->start()V

    .line 181
    .line 182
    .line 183
    :cond_7
    return-void
.end method
