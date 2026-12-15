.class public final Ladus;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field public volatile a:Ljava/util/concurrent/atomic/AtomicInteger;

.field public final synthetic b:Laduv;

.field private final c:Ladsa;


# direct methods
.method public constructor <init>(Laduv;Ladsa;)V
    .locals 0

    .line 1
    iput-object p1, p0, Ladus;->b:Laduv;

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p2, p0, Ladus;->c:Ladsa;

    .line 7
    .line 8
    new-instance p1, Ljava/util/concurrent/atomic/AtomicInteger;

    .line 9
    .line 10
    const/4 p2, 0x0

    .line 11
    invoke-direct {p1, p2}, Ljava/util/concurrent/atomic/AtomicInteger;-><init>(I)V

    .line 12
    .line 13
    .line 14
    iput-object p1, p0, Ladus;->a:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 15
    .line 16
    return-void
.end method


# virtual methods
.method public final a()Ljava/lang/String;
    .locals 0

    .line 1
    iget-object p0, p0, Ladus;->b:Laduv;

    .line 2
    .line 3
    iget-object p0, p0, Laduv;->b:Ladsz;

    .line 4
    .line 5
    iget-object p0, p0, Ladsz;->a:Ladss;

    .line 6
    .line 7
    iget-object p0, p0, Ladss;->b:Ljava/lang/String;

    .line 8
    .line 9
    return-object p0
.end method

.method public final b(Ljava/util/concurrent/ExecutorService;)V
    .locals 2

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    const-string v0, "executorService"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    iget-object v0, p0, Ladus;->b:Laduv;

    .line 9
    .line 10
    sget-object v1, Ladtq;->a:Ljava/util/TimeZone;

    .line 11
    .line 12
    iget-object v0, v0, Laduv;->a:Ladsw;

    .line 13
    .line 14
    iget-object v0, v0, Ladsw;->c:Ladsk;

    .line 15
    .line 16
    if-nez v0, :cond_1

    .line 17
    .line 18
    const-string v0, "<this>"

    .line 19
    .line 20
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 21
    .line 22
    .line 23
    :cond_1
    const/4 v0, 0x0

    .line 24
    :try_start_0
    invoke-interface {p1, p0}, Ljava/util/concurrent/ExecutorService;->execute(Ljava/lang/Runnable;)V
    :try_end_0
    .catch Ljava/util/concurrent/RejectedExecutionException; {:try_start_0 .. :try_end_0} :catch_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 25
    .line 26
    .line 27
    goto :goto_0

    .line 28
    :catch_0
    move-exception p1

    .line 29
    :try_start_1
    invoke-virtual {p0, p1}, Ladus;->c(Ljava/util/concurrent/RejectedExecutionException;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 30
    .line 31
    .line 32
    iget-object p1, p0, Ladus;->b:Laduv;

    .line 33
    .line 34
    iget-object p1, p1, Laduv;->a:Ladsw;

    .line 35
    .line 36
    iget-object p1, p1, Ladsw;->c:Ladsk;

    .line 37
    .line 38
    invoke-virtual {p1, v0, v0, p0}, Ladsk;->c(Ladus;Laduv;Ladus;)V

    .line 39
    .line 40
    .line 41
    :goto_0
    return-void

    .line 42
    :catchall_0
    move-exception p1

    .line 43
    iget-object v1, p0, Ladus;->b:Laduv;

    .line 44
    .line 45
    iget-object v1, v1, Laduv;->a:Ladsw;

    .line 46
    .line 47
    iget-object v1, v1, Ladsw;->c:Ladsk;

    .line 48
    .line 49
    invoke-virtual {v1, v0, v0, p0}, Ladsk;->c(Ladus;Laduv;Ladus;)V

    .line 50
    .line 51
    .line 52
    throw p1
.end method

.method public final c(Ljava/util/concurrent/RejectedExecutionException;)V
    .locals 2

    .line 1
    new-instance v0, Ljava/io/InterruptedIOException;

    .line 2
    .line 3
    const-string v1, "executor rejected"

    .line 4
    .line 5
    invoke-direct {v0, v1}, Ljava/io/InterruptedIOException;-><init>(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    invoke-virtual {v0, p1}, Ljava/io/InterruptedIOException;->initCause(Ljava/lang/Throwable;)Ljava/lang/Throwable;

    .line 9
    .line 10
    .line 11
    iget-object p1, p0, Ladus;->b:Laduv;

    .line 12
    .line 13
    invoke-virtual {p1, v0}, Laduv;->d(Ljava/io/IOException;)Ljava/io/IOException;

    .line 14
    .line 15
    .line 16
    iget-object p0, p0, Ladus;->c:Ladsa;

    .line 17
    .line 18
    invoke-interface {p0, v0}, Ladsa;->a(Ljava/io/IOException;)V

    .line 19
    .line 20
    .line 21
    return-void
.end method

.method public final run()V
    .locals 11

    .line 1
    const-string v0, "call to "

    .line 2
    .line 3
    const-string v1, "canceled due to "

    .line 4
    .line 5
    iget-object v2, p0, Ladus;->b:Laduv;

    .line 6
    .line 7
    invoke-virtual {v2}, Laduv;->e()Ljava/lang/String;

    .line 8
    .line 9
    .line 10
    move-result-object v3

    .line 11
    invoke-static {}, Ljava/lang/Thread;->currentThread()Ljava/lang/Thread;

    .line 12
    .line 13
    .line 14
    move-result-object v4

    .line 15
    invoke-virtual {v4}, Ljava/lang/Thread;->getName()Ljava/lang/String;

    .line 16
    .line 17
    .line 18
    move-result-object v5

    .line 19
    const-string v6, "OkHttp "

    .line 20
    .line 21
    invoke-virtual {v6, v3}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 22
    .line 23
    .line 24
    move-result-object v3

    .line 25
    invoke-virtual {v4, v3}, Ljava/lang/Thread;->setName(Ljava/lang/String;)V

    .line 26
    .line 27
    .line 28
    :try_start_0
    iget-object v3, v2, Laduv;->d:Laduu;

    .line 29
    .line 30
    invoke-virtual {v3}, Ladzd;->d()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_3

    .line 31
    .line 32
    .line 33
    const/4 v3, 0x0

    .line 34
    const/4 v6, 0x1

    .line 35
    const/4 v7, 0x0

    .line 36
    :try_start_1
    invoke-virtual {v2}, Laduv;->g()Ladtd;

    .line 37
    .line 38
    .line 39
    move-result-object v3
    :try_end_1
    .catch Ljava/io/IOException; {:try_start_1 .. :try_end_1} :catch_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 40
    :try_start_2
    iget-object v8, p0, Ladus;->c:Ladsa;

    .line 41
    .line 42
    invoke-interface {v8, v3}, Ladsa;->b(Ladtd;)V
    :try_end_2
    .catch Ljava/io/IOException; {:try_start_2 .. :try_end_2} :catch_0
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 43
    .line 44
    .line 45
    :try_start_3
    iget-object v0, v2, Laduv;->a:Ladsw;

    .line 46
    .line 47
    iget-object v0, v0, Ladsw;->c:Ladsk;
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_3

    .line 48
    .line 49
    goto/16 :goto_3

    .line 50
    .line 51
    :catchall_0
    move-exception v0

    .line 52
    move v3, v6

    .line 53
    goto :goto_0

    .line 54
    :catch_0
    move-exception v1

    .line 55
    move v3, v6

    .line 56
    goto :goto_1

    .line 57
    :catchall_1
    move-exception v0

    .line 58
    :goto_0
    :try_start_4
    invoke-virtual {v2}, Laduv;->a()V

    .line 59
    .line 60
    .line 61
    if-nez v3, :cond_0

    .line 62
    .line 63
    new-instance v3, Ljava/io/IOException;

    .line 64
    .line 65
    new-instance v6, Ljava/lang/StringBuilder;

    .line 66
    .line 67
    invoke-direct {v6, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 68
    .line 69
    .line 70
    invoke-virtual {v6, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 71
    .line 72
    .line 73
    invoke-virtual {v6}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 74
    .line 75
    .line 76
    move-result-object v1

    .line 77
    invoke-direct {v3, v1}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 78
    .line 79
    .line 80
    invoke-virtual {v3, v0}, Ljava/io/IOException;->initCause(Ljava/lang/Throwable;)Ljava/lang/Throwable;

    .line 81
    .line 82
    .line 83
    iget-object v1, p0, Ladus;->c:Ladsa;

    .line 84
    .line 85
    invoke-interface {v1, v3}, Ladsa;->a(Ljava/io/IOException;)V

    .line 86
    .line 87
    .line 88
    :cond_0
    instance-of v1, v0, Ljava/lang/InterruptedException;

    .line 89
    .line 90
    if-eqz v1, :cond_1

    .line 91
    .line 92
    invoke-static {}, Ljava/lang/Thread;->currentThread()Ljava/lang/Thread;

    .line 93
    .line 94
    .line 95
    move-result-object v0

    .line 96
    invoke-virtual {v0}, Ljava/lang/Thread;->interrupt()V
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_2

    .line 97
    .line 98
    .line 99
    :try_start_5
    iget-object v0, v2, Laduv;->a:Ladsw;

    .line 100
    .line 101
    iget-object v0, v0, Ladsw;->c:Ladsk;
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_3

    .line 102
    .line 103
    goto :goto_3

    .line 104
    :cond_1
    :try_start_6
    throw v0

    .line 105
    :catch_1
    move-exception v1

    .line 106
    :goto_1
    if-eqz v3, :cond_3

    .line 107
    .line 108
    sget-object v3, Ladxs;->c:Ladxs;

    .line 109
    .line 110
    iget-boolean v8, v2, Laduv;->n:Z

    .line 111
    .line 112
    const-string v9, "canceled "

    .line 113
    .line 114
    const-string v10, ""

    .line 115
    .line 116
    if-eq v6, v8, :cond_2

    .line 117
    .line 118
    move-object v9, v10

    .line 119
    :cond_2
    invoke-virtual {v2}, Laduv;->e()Ljava/lang/String;

    .line 120
    .line 121
    .line 122
    move-result-object v6

    .line 123
    new-instance v8, Ljava/lang/StringBuilder;

    .line 124
    .line 125
    invoke-direct {v8}, Ljava/lang/StringBuilder;-><init>()V

    .line 126
    .line 127
    .line 128
    invoke-virtual {v8, v9}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 129
    .line 130
    .line 131
    invoke-virtual {v8, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 132
    .line 133
    .line 134
    invoke-virtual {v8, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 135
    .line 136
    .line 137
    invoke-virtual {v8}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 138
    .line 139
    .line 140
    move-result-object v0

    .line 141
    const-string v6, "Callback failure for "

    .line 142
    .line 143
    invoke-static {v0, v6}, La;->cn(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 144
    .line 145
    .line 146
    move-result-object v0

    .line 147
    const/4 v6, 0x4

    .line 148
    invoke-virtual {v3, v0, v6, v1}, Ladxs;->h(Ljava/lang/String;ILjava/lang/Throwable;)V

    .line 149
    .line 150
    .line 151
    goto :goto_2

    .line 152
    :cond_3
    iget-object v0, p0, Ladus;->c:Ladsa;

    .line 153
    .line 154
    invoke-interface {v0, v1}, Ladsa;->a(Ljava/io/IOException;)V
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_2

    .line 155
    .line 156
    .line 157
    :goto_2
    :try_start_7
    iget-object v0, v2, Laduv;->a:Ladsw;

    .line 158
    .line 159
    iget-object v0, v0, Ladsw;->c:Ladsk;

    .line 160
    .line 161
    :goto_3
    invoke-virtual {v0, v7, v7, p0}, Ladsk;->c(Ladus;Laduv;Ladus;)V
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_3

    .line 162
    .line 163
    .line 164
    invoke-virtual {v4, v5}, Ljava/lang/Thread;->setName(Ljava/lang/String;)V

    .line 165
    .line 166
    .line 167
    return-void

    .line 168
    :catchall_2
    move-exception v0

    .line 169
    :try_start_8
    iget-object v1, v2, Laduv;->a:Ladsw;

    .line 170
    .line 171
    iget-object v1, v1, Ladsw;->c:Ladsk;

    .line 172
    .line 173
    invoke-virtual {v1, v7, v7, p0}, Ladsk;->c(Ladus;Laduv;Ladus;)V

    .line 174
    .line 175
    .line 176
    throw v0
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_3

    .line 177
    :catchall_3
    move-exception p0

    .line 178
    invoke-virtual {v4, v5}, Ljava/lang/Thread;->setName(Ljava/lang/String;)V

    .line 179
    .line 180
    .line 181
    throw p0
.end method
