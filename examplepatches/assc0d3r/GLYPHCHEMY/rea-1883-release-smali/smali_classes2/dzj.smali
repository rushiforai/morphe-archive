.class public final Ldzj;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ldzh;


# instance fields
.field private final a:Ljava/io/File;

.field private b:Ldvc;

.field private final c:Lgna;

.field private final d:Lgna;


# direct methods
.method public constructor <init>(Ljava/io/File;)V
    .locals 2
    .annotation runtime Ljava/lang/Deprecated;
    .end annotation

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lgna;

    .line 5
    .line 6
    const/4 v1, 0x0

    .line 7
    invoke-direct {v0, v1, v1, v1}, Lgna;-><init>([B[B[C)V

    .line 8
    .line 9
    .line 10
    iput-object v0, p0, Ldzj;->d:Lgna;

    .line 11
    .line 12
    iput-object p1, p0, Ldzj;->a:Ljava/io/File;

    .line 13
    .line 14
    new-instance p1, Lgna;

    .line 15
    .line 16
    invoke-direct {p1, v1, v1}, Lgna;-><init>([B[C)V

    .line 17
    .line 18
    .line 19
    iput-object p1, p0, Ldzj;->c:Lgna;

    .line 20
    .line 21
    return-void
.end method

.method private final declared-synchronized c()Ldvc;
    .locals 8

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Ldzj;->b:Ldvc;

    .line 3
    .line 4
    if-nez v0, :cond_5

    .line 5
    .line 6
    iget-object v0, p0, Ldzj;->a:Ljava/io/File;

    .line 7
    .line 8
    const-string v1, "journal.bkp"

    .line 9
    .line 10
    new-instance v2, Ljava/io/File;

    .line 11
    .line 12
    invoke-direct {v2, v0, v1}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 13
    .line 14
    .line 15
    invoke-virtual {v2}, Ljava/io/File;->exists()Z

    .line 16
    .line 17
    .line 18
    move-result v1

    .line 19
    if-eqz v1, :cond_1

    .line 20
    .line 21
    const-string v1, "journal"

    .line 22
    .line 23
    new-instance v3, Ljava/io/File;

    .line 24
    .line 25
    invoke-direct {v3, v0, v1}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 26
    .line 27
    .line 28
    invoke-virtual {v3}, Ljava/io/File;->exists()Z

    .line 29
    .line 30
    .line 31
    move-result v1

    .line 32
    if-eqz v1, :cond_0

    .line 33
    .line 34
    invoke-virtual {v2}, Ljava/io/File;->delete()Z

    .line 35
    .line 36
    .line 37
    goto :goto_0

    .line 38
    :cond_0
    const/4 v1, 0x0

    .line 39
    invoke-static {v2, v3, v1}, Ldvc;->e(Ljava/io/File;Ljava/io/File;Z)V

    .line 40
    .line 41
    .line 42
    :cond_1
    :goto_0
    new-instance v1, Ldvc;

    .line 43
    .line 44
    invoke-direct {v1, v0}, Ldvc;-><init>(Ljava/io/File;)V

    .line 45
    .line 46
    .line 47
    iget-object v2, v1, Ldvc;->b:Ljava/io/File;

    .line 48
    .line 49
    invoke-virtual {v2}, Ljava/io/File;->exists()Z

    .line 50
    .line 51
    .line 52
    move-result v2
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 53
    if-eqz v2, :cond_3

    .line 54
    .line 55
    :try_start_1
    invoke-virtual {v1}, Ldvc;->c()V

    .line 56
    .line 57
    .line 58
    iget-object v2, v1, Ldvc;->c:Ljava/io/File;

    .line 59
    .line 60
    invoke-static {v2}, Ldvc;->b(Ljava/io/File;)V

    .line 61
    .line 62
    .line 63
    iget-object v2, v1, Ldvc;->f:Ljava/util/LinkedHashMap;

    .line 64
    .line 65
    invoke-virtual {v2}, Ljava/util/LinkedHashMap;->values()Ljava/util/Collection;

    .line 66
    .line 67
    .line 68
    move-result-object v2

    .line 69
    invoke-interface {v2}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 70
    .line 71
    .line 72
    move-result-object v2

    .line 73
    :goto_1
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 74
    .line 75
    .line 76
    move-result v3

    .line 77
    if-eqz v3, :cond_4

    .line 78
    .line 79
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 80
    .line 81
    .line 82
    move-result-object v3

    .line 83
    check-cast v3, Ldvb;

    .line 84
    .line 85
    iget-object v4, v3, Ldvb;->d:Ldva;

    .line 86
    .line 87
    if-nez v4, :cond_2

    .line 88
    .line 89
    iget-wide v4, v1, Ldvc;->d:J

    .line 90
    .line 91
    iget-wide v6, v3, Ldvb;->b:J

    .line 92
    .line 93
    add-long/2addr v4, v6

    .line 94
    iput-wide v4, v1, Ldvc;->d:J

    .line 95
    .line 96
    goto :goto_2

    .line 97
    :cond_2
    const/4 v4, 0x0

    .line 98
    iput-object v4, v3, Ldvb;->d:Ldva;

    .line 99
    .line 100
    invoke-virtual {v3}, Ldvb;->a()Ljava/io/File;

    .line 101
    .line 102
    .line 103
    move-result-object v4

    .line 104
    invoke-static {v4}, Ldvc;->b(Ljava/io/File;)V

    .line 105
    .line 106
    .line 107
    invoke-virtual {v3}, Ldvb;->b()Ljava/io/File;

    .line 108
    .line 109
    .line 110
    move-result-object v3

    .line 111
    invoke-static {v3}, Ldvc;->b(Ljava/io/File;)V

    .line 112
    .line 113
    .line 114
    invoke-interface {v2}, Ljava/util/Iterator;->remove()V
    :try_end_1
    .catch Ljava/io/IOException; {:try_start_1 .. :try_end_1} :catch_0
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 115
    .line 116
    .line 117
    :goto_2
    goto :goto_1

    .line 118
    :catch_0
    move-exception v2

    .line 119
    :try_start_2
    sget-object v3, Ljava/lang/System;->out:Ljava/io/PrintStream;

    .line 120
    .line 121
    invoke-virtual {v0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 122
    .line 123
    .line 124
    move-result-object v4

    .line 125
    invoke-virtual {v2}, Ljava/io/IOException;->getMessage()Ljava/lang/String;

    .line 126
    .line 127
    .line 128
    move-result-object v2

    .line 129
    new-instance v5, Ljava/lang/StringBuilder;

    .line 130
    .line 131
    invoke-direct {v5}, Ljava/lang/StringBuilder;-><init>()V

    .line 132
    .line 133
    .line 134
    const-string v6, "DiskLruCache "

    .line 135
    .line 136
    invoke-virtual {v5, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 137
    .line 138
    .line 139
    invoke-virtual {v5, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 140
    .line 141
    .line 142
    const-string v4, " is corrupt: "

    .line 143
    .line 144
    invoke-virtual {v5, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 145
    .line 146
    .line 147
    invoke-virtual {v5, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 148
    .line 149
    .line 150
    const-string v2, ", removing"

    .line 151
    .line 152
    invoke-virtual {v5, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 153
    .line 154
    .line 155
    invoke-virtual {v5}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 156
    .line 157
    .line 158
    move-result-object v2

    .line 159
    invoke-virtual {v3, v2}, Ljava/io/PrintStream;->println(Ljava/lang/String;)V

    .line 160
    .line 161
    .line 162
    invoke-virtual {v1}, Ldvc;->close()V

    .line 163
    .line 164
    .line 165
    iget-object v1, v1, Ldvc;->a:Ljava/io/File;

    .line 166
    .line 167
    invoke-static {v1}, Ldvf;->b(Ljava/io/File;)V

    .line 168
    .line 169
    .line 170
    :cond_3
    invoke-virtual {v0}, Ljava/io/File;->mkdirs()Z

    .line 171
    .line 172
    .line 173
    new-instance v1, Ldvc;

    .line 174
    .line 175
    invoke-direct {v1, v0}, Ldvc;-><init>(Ljava/io/File;)V

    .line 176
    .line 177
    .line 178
    invoke-virtual {v1}, Ldvc;->d()V

    .line 179
    .line 180
    .line 181
    :cond_4
    move-object v0, v1

    .line 182
    iput-object v0, p0, Ldzj;->b:Ldvc;
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 183
    .line 184
    :cond_5
    monitor-exit p0

    .line 185
    return-object v0

    .line 186
    :goto_3
    :try_start_3
    monitor-exit p0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 187
    throw v0

    .line 188
    :catchall_0
    move-exception v0

    .line 189
    goto :goto_3
.end method


# virtual methods
.method public final a(Ldvx;)Ljava/io/File;
    .locals 3

    .line 1
    iget-object v0, p0, Ldzj;->c:Lgna;

    .line 2
    .line 3
    invoke-virtual {v0, p1}, Lgna;->B(Ldvx;)Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    const/4 v0, 0x0

    .line 8
    :try_start_0
    invoke-direct {p0}, Ldzj;->c()Ldvc;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    invoke-virtual {p0, p1}, Ldvc;->j(Ljava/lang/String;)Lixs;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    if-eqz p0, :cond_0

    .line 17
    .line 18
    new-instance p1, Ljava/io/File;

    .line 19
    .line 20
    iget-object v1, p0, Lixs;->b:Ljava/lang/Object;

    .line 21
    .line 22
    check-cast v1, Ldvc;

    .line 23
    .line 24
    iget-object v1, v1, Ldvc;->a:Ljava/io/File;

    .line 25
    .line 26
    iget-object p0, p0, Lixs;->a:Ljava/lang/Object;

    .line 27
    .line 28
    const-string v2, ".0"

    .line 29
    .line 30
    check-cast p0, Ljava/lang/String;

    .line 31
    .line 32
    invoke-virtual {p0, v2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 33
    .line 34
    .line 35
    move-result-object p0

    .line 36
    invoke-direct {p1, v1, p0}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 37
    .line 38
    .line 39
    move-object v0, p1

    .line 40
    goto :goto_0

    .line 41
    :catch_0
    move-exception p0

    .line 42
    const/4 p1, 0x5

    .line 43
    const-string v1, "DiskLruCacheWrapper"

    .line 44
    .line 45
    invoke-static {v1, p1}, Landroid/util/Log;->isLoggable(Ljava/lang/String;I)Z

    .line 46
    .line 47
    .line 48
    move-result p1

    .line 49
    if-eqz p1, :cond_0

    .line 50
    .line 51
    const-string p1, "Unable to get from disk cache"

    .line 52
    .line 53
    invoke-static {v1, p1, p0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 54
    .line 55
    .line 56
    :cond_0
    :goto_0
    return-object v0
.end method

.method public final b(Ldvx;Limy;)V
    .locals 6

    .line 1
    iget-object v0, p0, Ldzj;->c:Lgna;

    .line 2
    .line 3
    invoke-virtual {v0, p1}, Lgna;->B(Ldvx;)Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    iget-object v0, p0, Ldzj;->d:Lgna;

    .line 8
    .line 9
    monitor-enter v0

    .line 10
    :try_start_0
    iget-object v1, v0, Lgna;->a:Ljava/lang/Object;

    .line 11
    .line 12
    invoke-interface {v1, p1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 13
    .line 14
    .line 15
    move-result-object v1

    .line 16
    check-cast v1, Laejl;

    .line 17
    .line 18
    if-nez v1, :cond_1

    .line 19
    .line 20
    iget-object v1, v0, Lgna;->b:Ljava/lang/Object;

    .line 21
    .line 22
    check-cast v1, Ldis;

    .line 23
    .line 24
    iget-object v1, v1, Ldis;->a:Ljava/lang/Object;

    .line 25
    .line 26
    monitor-enter v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_4

    .line 27
    :try_start_1
    invoke-interface {v1}, Ljava/util/Queue;->poll()Ljava/lang/Object;

    .line 28
    .line 29
    .line 30
    move-result-object v2

    .line 31
    check-cast v2, Laejl;

    .line 32
    .line 33
    monitor-exit v1
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 34
    if-nez v2, :cond_0

    .line 35
    .line 36
    :try_start_2
    new-instance v1, Laejl;

    .line 37
    .line 38
    const/4 v2, 0x0

    .line 39
    invoke-direct {v1, v2}, Laejl;-><init>([C)V

    .line 40
    .line 41
    .line 42
    goto :goto_0

    .line 43
    :cond_0
    move-object v1, v2

    .line 44
    :goto_0
    iget-object v2, v0, Lgna;->a:Ljava/lang/Object;

    .line 45
    .line 46
    invoke-interface {v2, p1, v1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_4

    .line 47
    .line 48
    .line 49
    goto :goto_2

    .line 50
    :goto_1
    :try_start_3
    monitor-exit v1
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 51
    :try_start_4
    throw p0

    .line 52
    :catchall_0
    move-exception p0

    .line 53
    goto :goto_1

    .line 54
    :cond_1
    :goto_2
    iget v2, v1, Laejl;->a:I

    .line 55
    .line 56
    const/4 v3, 0x1

    .line 57
    add-int/2addr v2, v3

    .line 58
    iput v2, v1, Laejl;->a:I

    .line 59
    .line 60
    monitor-exit v0
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_4

    .line 61
    iget-object v0, v1, Laejl;->b:Ljava/lang/Object;

    .line 62
    .line 63
    invoke-interface {v0}, Ljava/util/concurrent/locks/Lock;->lock()V

    .line 64
    .line 65
    .line 66
    :try_start_5
    invoke-direct {p0}, Ldzj;->c()Ldvc;

    .line 67
    .line 68
    .line 69
    move-result-object v0

    .line 70
    invoke-virtual {v0, p1}, Ldvc;->j(Ljava/lang/String;)Lixs;

    .line 71
    .line 72
    .line 73
    move-result-object v1

    .line 74
    if-nez v1, :cond_6

    .line 75
    .line 76
    invoke-virtual {v0, p1}, Ldvc;->h(Ljava/lang/String;)Ldva;

    .line 77
    .line 78
    .line 79
    move-result-object v0
    :try_end_5
    .catch Ljava/io/IOException; {:try_start_5 .. :try_end_5} :catch_0
    .catchall {:try_start_5 .. :try_end_5} :catchall_3

    .line 80
    if-eqz v0, :cond_5

    .line 81
    .line 82
    :try_start_6
    iget-object v1, v0, Ldva;->d:Ldvc;

    .line 83
    .line 84
    monitor-enter v1
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_2

    .line 85
    :try_start_7
    iget-object v2, v0, Ldva;->a:Ldvb;

    .line 86
    .line 87
    iget-object v4, v2, Ldvb;->d:Ldva;

    .line 88
    .line 89
    if-ne v4, v0, :cond_4

    .line 90
    .line 91
    iget-boolean v4, v2, Ldvb;->c:Z

    .line 92
    .line 93
    if-nez v4, :cond_2

    .line 94
    .line 95
    iput-boolean v3, v0, Ldva;->b:Z

    .line 96
    .line 97
    :cond_2
    invoke-virtual {v2}, Ldvb;->b()Ljava/io/File;

    .line 98
    .line 99
    .line 100
    move-result-object v2

    .line 101
    iget-object v4, v1, Ldvc;->a:Ljava/io/File;

    .line 102
    .line 103
    invoke-virtual {v4}, Ljava/io/File;->mkdirs()Z

    .line 104
    .line 105
    .line 106
    monitor-exit v1
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_1

    .line 107
    :try_start_8
    iget-object v4, p2, Limy;->b:Ljava/lang/Object;

    .line 108
    .line 109
    iget-object v5, p2, Limy;->a:Ljava/lang/Object;

    .line 110
    .line 111
    iget-object p2, p2, Limy;->c:Ljava/lang/Object;

    .line 112
    .line 113
    check-cast p2, Ldwb;

    .line 114
    .line 115
    invoke-interface {v4, v5, v2, p2}, Ldvn;->a(Ljava/lang/Object;Ljava/io/File;Ldwb;)Z

    .line 116
    .line 117
    .line 118
    move-result p2

    .line 119
    if-eqz p2, :cond_3

    .line 120
    .line 121
    invoke-virtual {v1, v0, v3}, Ldvc;->a(Ldva;Z)V

    .line 122
    .line 123
    .line 124
    iput-boolean v3, v0, Ldva;->c:Z
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_2

    .line 125
    .line 126
    :cond_3
    :try_start_9
    invoke-virtual {v0}, Ldva;->b()V
    :try_end_9
    .catch Ljava/io/IOException; {:try_start_9 .. :try_end_9} :catch_0
    .catchall {:try_start_9 .. :try_end_9} :catchall_3

    .line 127
    .line 128
    .line 129
    goto :goto_4

    .line 130
    :cond_4
    :try_start_a
    new-instance p2, Ljava/lang/IllegalStateException;

    .line 131
    .line 132
    invoke-direct {p2}, Ljava/lang/IllegalStateException;-><init>()V

    .line 133
    .line 134
    .line 135
    throw p2

    .line 136
    :goto_3
    monitor-exit v1
    :try_end_a
    .catchall {:try_start_a .. :try_end_a} :catchall_1

    .line 137
    :try_start_b
    throw p2
    :try_end_b
    .catchall {:try_start_b .. :try_end_b} :catchall_2

    .line 138
    :catchall_1
    move-exception p2

    .line 139
    goto :goto_3

    .line 140
    :catchall_2
    move-exception p2

    .line 141
    :try_start_c
    invoke-virtual {v0}, Ldva;->b()V

    .line 142
    .line 143
    .line 144
    throw p2

    .line 145
    :cond_5
    new-instance p2, Ljava/lang/IllegalStateException;

    .line 146
    .line 147
    const-string v0, "Had two simultaneous puts for: "

    .line 148
    .line 149
    invoke-static {p1, v0}, La;->cn(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 150
    .line 151
    .line 152
    move-result-object v0

    .line 153
    invoke-direct {p2, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 154
    .line 155
    .line 156
    throw p2
    :try_end_c
    .catch Ljava/io/IOException; {:try_start_c .. :try_end_c} :catch_0
    .catchall {:try_start_c .. :try_end_c} :catchall_3

    .line 157
    :catch_0
    move-exception p2

    .line 158
    :try_start_d
    const-string v0, "DiskLruCacheWrapper"

    .line 159
    .line 160
    const/4 v1, 0x5

    .line 161
    invoke-static {v0, v1}, Landroid/util/Log;->isLoggable(Ljava/lang/String;I)Z

    .line 162
    .line 163
    .line 164
    move-result v0

    .line 165
    if-eqz v0, :cond_6

    .line 166
    .line 167
    const-string v0, "DiskLruCacheWrapper"

    .line 168
    .line 169
    const-string v1, "Unable to put to disk cache"

    .line 170
    .line 171
    invoke-static {v0, v1, p2}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I
    :try_end_d
    .catchall {:try_start_d .. :try_end_d} :catchall_3

    .line 172
    .line 173
    .line 174
    :cond_6
    :goto_4
    iget-object p0, p0, Ldzj;->d:Lgna;

    .line 175
    .line 176
    invoke-virtual {p0, p1}, Lgna;->C(Ljava/lang/String;)V

    .line 177
    .line 178
    .line 179
    return-void

    .line 180
    :catchall_3
    move-exception p2

    .line 181
    iget-object p0, p0, Ldzj;->d:Lgna;

    .line 182
    .line 183
    invoke-virtual {p0, p1}, Lgna;->C(Ljava/lang/String;)V

    .line 184
    .line 185
    .line 186
    throw p2

    .line 187
    :goto_5
    :try_start_e
    monitor-exit v0
    :try_end_e
    .catchall {:try_start_e .. :try_end_e} :catchall_4

    .line 188
    throw p0

    .line 189
    :catchall_4
    move-exception p0

    .line 190
    goto :goto_5
.end method
