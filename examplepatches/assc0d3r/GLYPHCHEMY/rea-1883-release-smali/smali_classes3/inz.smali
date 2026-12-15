.class public final Linz;
.super Ljava/io/InputStream;
.source "PG"

# interfaces
.implements Lj$/io/InputStreamRetargetInterface;


# static fields
.field private static final a:Lxhg;


# instance fields
.field private final b:Ljava/io/InputStream;

.field private final c:Landroid/content/Context;

.field private final d:I

.field private final e:I

.field private final f:Ljava/io/OutputStream;

.field private final g:Ljava/lang/Object;

.field private volatile h:Z

.field private i:Z

.field private j:Z

.field private final k:Ljava/util/concurrent/atomic/AtomicLong;

.field private l:Z

.field private final m:[B

.field private volatile n:I

.field private final o:Lcom/google/audio/hearing/common/OggOpusEncoder;

.field private final p:Lwow;

.field private final q:Lsnd;

.field private final r:Ljava/lang/Runnable;

.field private final s:Laeij;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/news3/recognition/OggOpusInputStream"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Linz;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Ljava/io/InputStream;ILsnd;Ljava/lang/Runnable;Ljava/io/OutputStream;)V
    .locals 3

    .line 1
    invoke-direct {p0}, Ljava/io/InputStream;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/lang/Object;

    .line 5
    .line 6
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Linz;->g:Ljava/lang/Object;

    .line 10
    .line 11
    const/4 v1, 0x0

    .line 12
    iput-boolean v1, p0, Linz;->h:Z

    .line 13
    .line 14
    iput-boolean v1, p0, Linz;->i:Z

    .line 15
    .line 16
    iput-boolean v1, p0, Linz;->j:Z

    .line 17
    .line 18
    new-instance v2, Ljava/util/concurrent/atomic/AtomicLong;

    .line 19
    .line 20
    invoke-direct {v2}, Ljava/util/concurrent/atomic/AtomicLong;-><init>()V

    .line 21
    .line 22
    .line 23
    iput-object v2, p0, Linz;->k:Ljava/util/concurrent/atomic/AtomicLong;

    .line 24
    .line 25
    const/4 v2, 0x1

    .line 26
    iput-boolean v2, p0, Linz;->l:Z

    .line 27
    .line 28
    iput v1, p0, Linz;->n:I

    .line 29
    .line 30
    iput-object p1, p0, Linz;->c:Landroid/content/Context;

    .line 31
    .line 32
    iput-object p2, p0, Linz;->b:Ljava/io/InputStream;

    .line 33
    .line 34
    const/16 p2, 0x800

    .line 35
    .line 36
    iput p2, p0, Linz;->d:I

    .line 37
    .line 38
    shl-int/lit8 p2, p3, 0x1

    .line 39
    .line 40
    const/4 v1, 0x2

    .line 41
    invoke-static {v1, p2}, Ljava/lang/Math;->max(II)I

    .line 42
    .line 43
    .line 44
    move-result p2

    .line 45
    iput p2, p0, Linz;->e:I

    .line 46
    .line 47
    new-array p2, p2, [B

    .line 48
    .line 49
    iput-object p2, p0, Linz;->m:[B

    .line 50
    .line 51
    iput-object p4, p0, Linz;->q:Lsnd;

    .line 52
    .line 53
    iput-object p5, p0, Linz;->r:Ljava/lang/Runnable;

    .line 54
    .line 55
    iput-object p6, p0, Linz;->f:Ljava/io/OutputStream;

    .line 56
    .line 57
    monitor-enter v0

    .line 58
    :try_start_0
    invoke-static {p1, p3}, Lsnb;->b(Landroid/content/Context;I)Lcom/google/audio/hearing/common/OggOpusEncoder;

    .line 59
    .line 60
    .line 61
    move-result-object p1

    .line 62
    iput-object p1, p0, Linz;->o:Lcom/google/audio/hearing/common/OggOpusEncoder;

    .line 63
    .line 64
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 65
    new-instance p1, Lwow;

    .line 66
    .line 67
    invoke-direct {p1}, Lwow;-><init>()V

    .line 68
    .line 69
    .line 70
    iput-object p1, p0, Linz;->p:Lwow;

    .line 71
    .line 72
    iget-object p2, p1, Lwow;->d:Ljava/util/ArrayList;

    .line 73
    .line 74
    monitor-enter p2

    .line 75
    :try_start_1
    new-instance p3, Laeij;

    .line 76
    .line 77
    invoke-direct {p3, p1}, Laeij;-><init>(Lwow;)V

    .line 78
    .line 79
    .line 80
    iget-object p1, p1, Lwow;->d:Ljava/util/ArrayList;

    .line 81
    .line 82
    invoke-virtual {p1, p3}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 83
    .line 84
    .line 85
    monitor-exit p2
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 86
    iput-object p3, p0, Linz;->s:Laeij;

    .line 87
    .line 88
    return-void

    .line 89
    :goto_0
    :try_start_2
    monitor-exit p2
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 90
    throw p0

    .line 91
    :catchall_0
    move-exception p0

    .line 92
    goto :goto_0

    .line 93
    :goto_1
    :try_start_3
    monitor-exit v0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 94
    throw p0

    .line 95
    :catchall_1
    move-exception p0

    .line 96
    goto :goto_1
.end method

.method private final a([B)V
    .locals 4

    .line 1
    array-length v0, p1

    .line 2
    iget-object p0, p0, Linz;->p:Lwow;

    .line 3
    .line 4
    invoke-virtual {p0, p1, v0}, Lwow;->b([BI)Z

    .line 5
    .line 6
    .line 7
    move-result p0

    .line 8
    if-nez p0, :cond_0

    .line 9
    .line 10
    sget-object p0, Linz;->a:Lxhg;

    .line 11
    .line 12
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    check-cast p0, Lxhd;

    .line 17
    .line 18
    const/16 p1, 0x73

    .line 19
    .line 20
    const-string v1, "OggOpusInputStream.java"

    .line 21
    .line 22
    const-string v2, "com/google/android/apps/inputmethod/libs/news3/recognition/OggOpusInputStream"

    .line 23
    .line 24
    const-string v3, "enqueueEncodedBytes"

    .line 25
    .line 26
    invoke-interface {p0, v2, v3, p1, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    check-cast p0, Lxhd;

    .line 31
    .line 32
    const-string p1, "OggOpus-encoded bytes are not being read quickly enough! Up to %s encoded bytes may be discarded. [news3]"

    .line 33
    .line 34
    invoke-interface {p0, p1, v0}, Lxhd;->u(Ljava/lang/String;I)V

    .line 35
    .line 36
    .line 37
    :cond_0
    return-void
.end method

.method private final b()V
    .locals 7

    .line 1
    const/4 v0, 0x1

    .line 2
    iput-boolean v0, p0, Linz;->h:Z

    .line 3
    .line 4
    const/4 v1, 0x0

    .line 5
    iput v1, p0, Linz;->n:I

    .line 6
    .line 7
    iget-object v2, p0, Linz;->g:Ljava/lang/Object;

    .line 8
    .line 9
    const-string v3, "OggOpusInputStream.java"

    .line 10
    .line 11
    monitor-enter v2

    .line 12
    :try_start_0
    iget-boolean v4, p0, Linz;->i:Z

    .line 13
    .line 14
    if-nez v4, :cond_1

    .line 15
    .line 16
    iput-boolean v0, p0, Linz;->i:Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 17
    .line 18
    :try_start_1
    iget-object v0, p0, Linz;->o:Lcom/google/audio/hearing/common/OggOpusEncoder;

    .line 19
    .line 20
    invoke-virtual {v0}, Lcom/google/audio/hearing/common/OggOpusEncoder;->a()[B

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    iget-boolean v4, p0, Linz;->j:Z

    .line 25
    .line 26
    if-nez v4, :cond_0

    .line 27
    .line 28
    new-array v0, v1, [B
    :try_end_1
    .catch Ljava/lang/RuntimeException; {:try_start_1 .. :try_end_1} :catch_0
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 29
    .line 30
    :cond_0
    :try_start_2
    monitor-exit v2

    .line 31
    goto :goto_0

    .line 32
    :catch_0
    move-exception v0

    .line 33
    sget-object v4, Linz;->a:Lxhg;

    .line 34
    .line 35
    invoke-virtual {v4}, Lxgw;->d()Lxhu;

    .line 36
    .line 37
    .line 38
    move-result-object v4

    .line 39
    check-cast v4, Lxhd;

    .line 40
    .line 41
    invoke-interface {v4, v0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 42
    .line 43
    .line 44
    move-result-object v0

    .line 45
    check-cast v0, Lxhd;

    .line 46
    .line 47
    const-string v4, "com/google/android/apps/inputmethod/libs/news3/recognition/OggOpusInputStream"

    .line 48
    .line 49
    const-string v5, "flushAndStopEncoder"

    .line 50
    .line 51
    const/16 v6, 0xe7

    .line 52
    .line 53
    invoke-interface {v0, v4, v5, v6, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 54
    .line 55
    .line 56
    move-result-object v0

    .line 57
    check-cast v0, Lxhd;

    .line 58
    .line 59
    const-string v3, "Error flushing OggOpus encoder. [news3]"

    .line 60
    .line 61
    invoke-interface {v0, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 62
    .line 63
    .line 64
    :cond_1
    new-array v0, v1, [B

    .line 65
    .line 66
    monitor-exit v2
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 67
    :goto_0
    invoke-direct {p0, v0}, Linz;->a([B)V

    .line 68
    .line 69
    .line 70
    return-void

    .line 71
    :goto_1
    :try_start_3
    monitor-exit v2
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 72
    throw p0

    .line 73
    :catchall_0
    move-exception p0

    .line 74
    goto :goto_1
.end method


# virtual methods
.method public final close()V
    .locals 0

    .line 1
    invoke-direct {p0}, Linz;->b()V

    .line 2
    .line 3
    .line 4
    iget-object p0, p0, Linz;->b:Ljava/io/InputStream;

    .line 5
    .line 6
    invoke-virtual {p0}, Ljava/io/InputStream;->close()V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public final read()I
    .locals 1

    .line 376
    new-instance p0, Ljava/lang/UnsupportedOperationException;

    const-string v0, "Single byte read not supported [news3]"

    invoke-direct {p0, v0}, Ljava/lang/UnsupportedOperationException;-><init>(Ljava/lang/String;)V

    throw p0
.end method

.method public final read([BII)I
    .locals 10

    .line 1
    const/4 v0, 0x0

    .line 2
    if-eqz p3, :cond_f

    .line 3
    .line 4
    iget v1, p0, Linz;->d:I

    .line 5
    .line 6
    iget v2, p0, Linz;->e:I

    .line 7
    .line 8
    invoke-static {v1, v2}, Ljava/lang/Math;->max(II)I

    .line 9
    .line 10
    .line 11
    move-result v1

    .line 12
    new-array v2, v1, [B

    .line 13
    .line 14
    :goto_0
    iget-object v3, p0, Linz;->s:Laeij;

    .line 15
    .line 16
    invoke-virtual {v3}, Laeij;->a()I

    .line 17
    .line 18
    .line 19
    move-result v3

    .line 20
    const/4 v4, -0x1

    .line 21
    if-nez v3, :cond_9

    .line 22
    .line 23
    iget-boolean v3, p0, Linz;->h:Z

    .line 24
    .line 25
    if-nez v3, :cond_9

    .line 26
    .line 27
    :try_start_0
    iget v3, p0, Linz;->n:I

    .line 28
    .line 29
    if-lez v3, :cond_0

    .line 30
    .line 31
    iget-object v3, p0, Linz;->m:[B

    .line 32
    .line 33
    iget v5, p0, Linz;->n:I

    .line 34
    .line 35
    invoke-static {v3, v0, v2, v0, v5}, Ljava/lang/System;->arraycopy(Ljava/lang/Object;ILjava/lang/Object;II)V

    .line 36
    .line 37
    .line 38
    :cond_0
    iget-object v3, p0, Linz;->b:Ljava/io/InputStream;

    .line 39
    .line 40
    iget v5, p0, Linz;->n:I

    .line 41
    .line 42
    iget v6, p0, Linz;->n:I

    .line 43
    .line 44
    sub-int v6, v1, v6

    .line 45
    .line 46
    invoke-virtual {v3, v2, v5, v6}, Ljava/io/InputStream;->read([BII)I

    .line 47
    .line 48
    .line 49
    move-result v3

    .line 50
    if-ne v3, v4, :cond_1

    .line 51
    .line 52
    iget-object v3, p0, Linz;->q:Lsnd;

    .line 53
    .line 54
    invoke-virtual {v3, v2, v4}, Lsnd;->a([BI)V

    .line 55
    .line 56
    .line 57
    invoke-direct {p0}, Linz;->b()V

    .line 58
    .line 59
    .line 60
    goto/16 :goto_6

    .line 61
    .line 62
    :cond_1
    iget v4, p0, Linz;->n:I

    .line 63
    .line 64
    add-int/2addr v4, v3

    .line 65
    iget-object v5, p0, Linz;->q:Lsnd;

    .line 66
    .line 67
    invoke-virtual {v5, v2, v4}, Lsnd;->a([BI)V
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_1

    .line 68
    .line 69
    .line 70
    const-string v5, "OggOpusInputStream.java"

    .line 71
    .line 72
    if-lez v3, :cond_2

    .line 73
    .line 74
    :try_start_1
    iget-object v6, p0, Linz;->f:Ljava/io/OutputStream;
    :try_end_1
    .catch Ljava/io/IOException; {:try_start_1 .. :try_end_1} :catch_1

    .line 75
    .line 76
    if-eqz v6, :cond_2

    .line 77
    .line 78
    :try_start_2
    iget v7, p0, Linz;->n:I

    .line 79
    .line 80
    invoke-virtual {v6, v2, v7, v3}, Ljava/io/OutputStream;->write([BII)V
    :try_end_2
    .catch Ljava/io/IOException; {:try_start_2 .. :try_end_2} :catch_0

    .line 81
    .line 82
    .line 83
    goto :goto_1

    .line 84
    :catch_0
    move-exception v6

    .line 85
    :try_start_3
    sget-object v7, Linz;->a:Lxhg;

    .line 86
    .line 87
    invoke-virtual {v7}, Lxgw;->c()Lxhu;

    .line 88
    .line 89
    .line 90
    move-result-object v7

    .line 91
    check-cast v7, Lxhd;

    .line 92
    .line 93
    invoke-interface {v7, v6}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 94
    .line 95
    .line 96
    move-result-object v6

    .line 97
    check-cast v6, Lxhd;

    .line 98
    .line 99
    const-string v7, "com/google/android/apps/inputmethod/libs/news3/recognition/OggOpusInputStream"

    .line 100
    .line 101
    const-string v8, "read"

    .line 102
    .line 103
    const/16 v9, 0x97

    .line 104
    .line 105
    invoke-interface {v6, v7, v8, v9, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 106
    .line 107
    .line 108
    move-result-object v6

    .line 109
    check-cast v6, Lxhd;

    .line 110
    .line 111
    const-string v7, "Failed to write to raw PCM output stream [news3]"

    .line 112
    .line 113
    invoke-interface {v6, v7}, Lxhd;->t(Ljava/lang/String;)V

    .line 114
    .line 115
    .line 116
    :cond_2
    :goto_1
    iget-object v6, p0, Linz;->k:Ljava/util/concurrent/atomic/AtomicLong;

    .line 117
    .line 118
    int-to-long v7, v3

    .line 119
    invoke-virtual {v6, v7, v8}, Ljava/util/concurrent/atomic/AtomicLong;->addAndGet(J)J

    .line 120
    .line 121
    .line 122
    move-result-wide v6

    .line 123
    iget v3, p0, Linz;->e:I

    .line 124
    .line 125
    rem-int v3, v4, v3

    .line 126
    .line 127
    sub-int v3, v4, v3

    .line 128
    .line 129
    sub-int/2addr v4, v3

    .line 130
    iput v4, p0, Linz;->n:I

    .line 131
    .line 132
    iget v4, p0, Linz;->n:I

    .line 133
    .line 134
    if-lez v4, :cond_3

    .line 135
    .line 136
    iget-object v4, p0, Linz;->m:[B

    .line 137
    .line 138
    iget v8, p0, Linz;->n:I

    .line 139
    .line 140
    invoke-static {v2, v3, v4, v0, v8}, Ljava/lang/System;->arraycopy(Ljava/lang/Object;ILjava/lang/Object;II)V

    .line 141
    .line 142
    .line 143
    :cond_3
    if-lez v3, :cond_8

    .line 144
    .line 145
    iget-boolean v4, p0, Linz;->l:Z

    .line 146
    .line 147
    if-eqz v4, :cond_5

    .line 148
    .line 149
    move v4, v0

    .line 150
    :goto_2
    if-ge v4, v3, :cond_5

    .line 151
    .line 152
    aget-byte v8, v2, v4

    .line 153
    .line 154
    if-eqz v8, :cond_4

    .line 155
    .line 156
    iput-boolean v0, p0, Linz;->l:Z

    .line 157
    .line 158
    goto :goto_3

    .line 159
    :cond_4
    add-int/lit8 v4, v4, 0x1

    .line 160
    .line 161
    goto :goto_2

    .line 162
    :cond_5
    :goto_3
    iget-object v4, p0, Linz;->c:Landroid/content/Context;

    .line 163
    .line 164
    invoke-static {v4}, Ltma;->c(Landroid/content/Context;)Z

    .line 165
    .line 166
    .line 167
    move-result v4

    .line 168
    if-nez v4, :cond_6

    .line 169
    .line 170
    iget-boolean v4, p0, Linz;->l:Z

    .line 171
    .line 172
    if-eqz v4, :cond_6

    .line 173
    .line 174
    const-wide/32 v8, 0x11940

    .line 175
    .line 176
    .line 177
    cmp-long v4, v6, v8

    .line 178
    .line 179
    if-ltz v4, :cond_6

    .line 180
    .line 181
    sget-object v4, Linz;->a:Lxhg;

    .line 182
    .line 183
    invoke-virtual {v4}, Lxgw;->b()Lxhu;

    .line 184
    .line 185
    .line 186
    move-result-object v4

    .line 187
    check-cast v4, Lxhd;

    .line 188
    .line 189
    const-string v6, "com/google/android/apps/inputmethod/libs/news3/recognition/OggOpusInputStream"

    .line 190
    .line 191
    const-string v7, "read"

    .line 192
    .line 193
    const/16 v8, 0xaf

    .line 194
    .line 195
    invoke-interface {v4, v6, v7, v8, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 196
    .line 197
    .line 198
    move-result-object v4

    .line 199
    check-cast v4, Lxhd;

    .line 200
    .line 201
    const-string v5, "Only zeros received from audio stream. [news3]"

    .line 202
    .line 203
    invoke-interface {v4, v5}, Lxhd;->t(Ljava/lang/String;)V

    .line 204
    .line 205
    .line 206
    iget-object v4, p0, Linz;->r:Ljava/lang/Runnable;

    .line 207
    .line 208
    invoke-interface {v4}, Ljava/lang/Runnable;->run()V

    .line 209
    .line 210
    .line 211
    :cond_6
    iget-object v4, p0, Linz;->g:Ljava/lang/Object;

    .line 212
    .line 213
    monitor-enter v4
    :try_end_3
    .catch Ljava/io/IOException; {:try_start_3 .. :try_end_3} :catch_1

    .line 214
    :try_start_4
    iget-boolean v5, p0, Linz;->i:Z

    .line 215
    .line 216
    if-nez v5, :cond_7

    .line 217
    .line 218
    iget-object v5, p0, Linz;->o:Lcom/google/audio/hearing/common/OggOpusEncoder;

    .line 219
    .line 220
    invoke-virtual {v5, v2, v0, v3}, Lcom/google/audio/hearing/common/OggOpusEncoder;->b([BII)[B

    .line 221
    .line 222
    .line 223
    move-result-object v3

    .line 224
    const/4 v5, 0x1

    .line 225
    iput-boolean v5, p0, Linz;->j:Z

    .line 226
    .line 227
    goto :goto_4

    .line 228
    :cond_7
    new-array v3, v0, [B

    .line 229
    .line 230
    :goto_4
    monitor-exit v4
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    .line 231
    :try_start_5
    invoke-direct {p0, v3}, Linz;->a([B)V
    :try_end_5
    .catch Ljava/io/IOException; {:try_start_5 .. :try_end_5} :catch_1

    .line 232
    .line 233
    .line 234
    goto :goto_6

    .line 235
    :goto_5
    :try_start_6
    monitor-exit v4
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_0

    .line 236
    :try_start_7
    throw p1
    :try_end_7
    .catch Ljava/io/IOException; {:try_start_7 .. :try_end_7} :catch_1

    .line 237
    :catchall_0
    move-exception p1

    .line 238
    goto :goto_5

    .line 239
    :cond_8
    :goto_6
    goto/16 :goto_0

    .line 240
    .line 241
    :catch_1
    move-exception p1

    .line 242
    invoke-direct {p0}, Linz;->b()V

    .line 243
    .line 244
    .line 245
    throw p1

    .line 246
    :cond_9
    iget-object v1, p0, Linz;->s:Laeij;

    .line 247
    .line 248
    invoke-virtual {v1}, Laeij;->a()I

    .line 249
    .line 250
    .line 251
    move-result v2

    .line 252
    invoke-static {p3, v2}, Ljava/lang/Math;->min(II)I

    .line 253
    .line 254
    .line 255
    move-result p3

    .line 256
    iget-boolean p0, p0, Linz;->h:Z

    .line 257
    .line 258
    if-eqz p0, :cond_a

    .line 259
    .line 260
    if-nez p3, :cond_a

    .line 261
    .line 262
    move v0, v4

    .line 263
    goto :goto_8

    .line 264
    :cond_a
    iget-object p0, v1, Laeij;->a:Ljava/lang/Object;

    .line 265
    .line 266
    check-cast p0, Lwow;

    .line 267
    .line 268
    iget-wide v2, p0, Lwow;->c:J

    .line 269
    .line 270
    iget-wide v4, v1, Laeij;->c:J

    .line 271
    .line 272
    sub-long/2addr v2, v4

    .line 273
    const-wide/32 v4, 0x2ee00

    .line 274
    .line 275
    .line 276
    cmp-long v6, v2, v4

    .line 277
    .line 278
    if-lez v6, :cond_b

    .line 279
    .line 280
    int-to-long v6, p3

    .line 281
    sub-long/2addr v2, v6

    .line 282
    rem-long v4, v2, v4

    .line 283
    .line 284
    long-to-int v4, v4

    .line 285
    invoke-virtual {v1, v4}, Laeij;->b(I)V

    .line 286
    .line 287
    .line 288
    iget-wide v4, v1, Laeij;->c:J

    .line 289
    .line 290
    add-long/2addr v4, v2

    .line 291
    iput-wide v4, v1, Laeij;->c:J

    .line 292
    .line 293
    sget-object v2, Lwow;->a:Lxhg;

    .line 294
    .line 295
    invoke-virtual {v2}, Lxgw;->c()Lxhu;

    .line 296
    .line 297
    .line 298
    move-result-object v2

    .line 299
    check-cast v2, Lxhd;

    .line 300
    .line 301
    const-string v3, "com/google/audio/hearing/common/CircularByteBuffer"

    .line 302
    .line 303
    const-string v4, "internalRead"

    .line 304
    .line 305
    const/16 v5, 0xdc

    .line 306
    .line 307
    const-string v6, "CircularByteBuffer.java"

    .line 308
    .line 309
    invoke-interface {v2, v3, v4, v5, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 310
    .line 311
    .line 312
    move-result-object v2

    .line 313
    check-cast v2, Lxhd;

    .line 314
    .line 315
    const-string v3, "We lost data before this read!"

    .line 316
    .line 317
    invoke-interface {v2, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 318
    .line 319
    .line 320
    :cond_b
    if-eqz p3, :cond_d

    .line 321
    .line 322
    if-ltz p3, :cond_e

    .line 323
    .line 324
    invoke-virtual {v1}, Laeij;->a()I

    .line 325
    .line 326
    .line 327
    move-result v2

    .line 328
    if-gt p3, v2, :cond_e

    .line 329
    .line 330
    iget v2, v1, Laeij;->b:I

    .line 331
    .line 332
    add-int v3, v2, p3

    .line 333
    .line 334
    const v4, 0x2ee00

    .line 335
    .line 336
    .line 337
    rem-int/2addr v3, v4

    .line 338
    if-ge v2, v3, :cond_c

    .line 339
    .line 340
    iget-object p0, p0, Lwow;->b:[B

    .line 341
    .line 342
    sub-int/2addr v3, v2

    .line 343
    invoke-static {p0, v2, p1, p2, v3}, Ljava/lang/System;->arraycopy(Ljava/lang/Object;ILjava/lang/Object;II)V

    .line 344
    .line 345
    .line 346
    goto :goto_7

    .line 347
    :cond_c
    iget-object p0, p0, Lwow;->b:[B

    .line 348
    .line 349
    sub-int v3, v4, v2

    .line 350
    .line 351
    invoke-static {p0, v2, p1, p2, v3}, Ljava/lang/System;->arraycopy(Ljava/lang/Object;ILjava/lang/Object;II)V

    .line 352
    .line 353
    .line 354
    iget v2, v1, Laeij;->b:I

    .line 355
    .line 356
    sub-int v3, v4, v2

    .line 357
    .line 358
    add-int/2addr p2, v4

    .line 359
    sub-int/2addr p2, v2

    .line 360
    sub-int v2, p3, v3

    .line 361
    .line 362
    invoke-static {p0, v0, p1, p2, v2}, Ljava/lang/System;->arraycopy(Ljava/lang/Object;ILjava/lang/Object;II)V

    .line 363
    .line 364
    .line 365
    :cond_d
    :goto_7
    int-to-long p0, p3

    .line 366
    invoke-virtual {v1, p3}, Laeij;->b(I)V

    .line 367
    .line 368
    .line 369
    iget-wide v2, v1, Laeij;->c:J

    .line 370
    .line 371
    add-long/2addr v2, p0

    .line 372
    iput-wide v2, v1, Laeij;->c:J

    .line 373
    .line 374
    :cond_e
    move v0, p3

    .line 375
    :cond_f
    :goto_8
    return v0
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
