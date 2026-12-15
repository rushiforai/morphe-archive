.class public final Lyqs;
.super Lcom/google/fcp/client/http/HttpClientForNative$HttpRequestHandle;
.source "PG"


# instance fields
.field public final a:Lyqu;

.field public final b:Lyqq;

.field public final c:I

.field public final d:I

.field public final e:I

.field public final f:Z

.field public final g:Z

.field public h:Ljava/lang/Runnable;

.field public i:Ljava/util/concurrent/Future;

.field public volatile j:J

.field public volatile k:J

.field public volatile l:J

.field public volatile m:Z

.field public n:I

.field private final o:Ljava/util/concurrent/ExecutorService;

.field private final p:I

.field private final q:I

.field private final r:D

.field private volatile s:J

.field private final t:Lyum;


# direct methods
.method public constructor <init>(Lyqu;Lyum;Ljava/util/concurrent/ExecutorService;Lyqq;IIIIIZZD)V
    .locals 2

    .line 1
    invoke-direct {p0}, Lcom/google/fcp/client/http/HttpClientForNative$HttpRequestHandle;-><init>()V

    new-instance v0, Lvfh;

    const/4 v1, 0x3

    invoke-direct {v0, v1}, Lvfh;-><init>(I)V

    iput-object v0, p0, Lyqs;->h:Ljava/lang/Runnable;

    const/4 v0, 0x1

    iput v0, p0, Lyqs;->n:I

    const-wide/16 v0, 0x0

    iput-wide v0, p0, Lyqs;->s:J

    iput-wide v0, p0, Lyqs;->j:J

    iput-wide v0, p0, Lyqs;->k:J

    iput-wide v0, p0, Lyqs;->l:J

    const/4 v0, 0x0

    iput-boolean v0, p0, Lyqs;->m:Z

    iput-object p1, p0, Lyqs;->a:Lyqu;

    iput-object p2, p0, Lyqs;->t:Lyum;

    iput-object p3, p0, Lyqs;->o:Ljava/util/concurrent/ExecutorService;

    iput-object p4, p0, Lyqs;->b:Lyqq;

    iput p5, p0, Lyqs;->p:I

    iput p6, p0, Lyqs;->q:I

    iput p7, p0, Lyqs;->c:I

    iput p8, p0, Lyqs;->d:I

    iput p9, p0, Lyqs;->e:I

    iput-boolean p10, p0, Lyqs;->f:Z

    iput-boolean p11, p0, Lyqs;->g:Z

    iput-wide p12, p0, Lyqs;->r:D

    return-void
.end method

.method private final s(Z)V
    .locals 0

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    return-void

    .line 4
    :cond_0
    const/4 p1, 0x4

    .line 5
    iput p1, p0, Lyqs;->n:I

    .line 6
    .line 7
    new-instance p0, Lyqp;

    .line 8
    .line 9
    invoke-direct {p0}, Lyqp;-><init>()V

    .line 10
    .line 11
    .line 12
    throw p0
.end method


# virtual methods
.method public final close()V
    .locals 2

    .line 1
    new-instance v0, Lweo;

    .line 2
    .line 3
    const/16 v1, 0xc

    .line 4
    .line 5
    invoke-direct {v0, p0, v1}, Lweo;-><init>(Ljava/lang/Object;I)V

    .line 6
    .line 7
    .line 8
    iget-object p0, p0, Lyqs;->t:Lyum;

    .line 9
    .line 10
    invoke-virtual {p0, v0}, Lyum;->e(Ljava/lang/Runnable;)V

    .line 11
    .line 12
    .line 13
    return-void
.end method

.method public final g(Ljava/lang/String;)Ljava/lang/String;
    .locals 2

    .line 1
    iget-object p0, p0, Lyqs;->a:Lyqu;

    .line 2
    .line 3
    iget-object p0, p0, Lyqu;->d:Laaxu;

    .line 4
    .line 5
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-eqz v0, :cond_1

    .line 14
    .line 15
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    check-cast v0, Lyqt;

    .line 20
    .line 21
    iget-object v1, v0, Lyqt;->b:Ljava/lang/String;

    .line 22
    .line 23
    invoke-static {p1, v1}, Lwcs;->B(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 24
    .line 25
    .line 26
    move-result v1

    .line 27
    if-eqz v1, :cond_0

    .line 28
    .line 29
    iget-object p0, v0, Lyqt;->c:Ljava/lang/String;

    .line 30
    .line 31
    goto :goto_1

    .line 32
    :cond_0
    goto :goto_0

    .line 33
    :cond_1
    const/4 p0, 0x0

    .line 34
    :goto_1
    return-object p0
.end method

.method public final getTotalSentReceivedBytes()[B
    .locals 7

    .line 1
    iget-boolean v0, p0, Lyqs;->m:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-wide v0, p0, Lyqs;->r:D

    .line 6
    .line 7
    goto :goto_0

    .line 8
    :cond_0
    const-wide/high16 v0, 0x3ff0000000000000L    # 1.0

    .line 9
    .line 10
    :goto_0
    sget-object v2, Lyqw;->a:Lyqw;

    .line 11
    .line 12
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 13
    .line 14
    .line 15
    move-result-object v2

    .line 16
    iget-wide v3, p0, Lyqs;->s:J

    .line 17
    .line 18
    long-to-double v3, v3

    .line 19
    iget-wide v5, p0, Lyqs;->j:J

    .line 20
    .line 21
    mul-double/2addr v3, v0

    .line 22
    double-to-long v3, v3

    .line 23
    add-long/2addr v3, v5

    .line 24
    invoke-virtual {v2}, Laawz;->O()V

    .line 25
    .line 26
    .line 27
    iget-object v5, v2, Laawz;->b:Laaxe;

    .line 28
    .line 29
    check-cast v5, Lyqw;

    .line 30
    .line 31
    iput-wide v3, v5, Lyqw;->b:J

    .line 32
    .line 33
    iget-wide v3, p0, Lyqs;->k:J

    .line 34
    .line 35
    long-to-double v3, v3

    .line 36
    iget-wide v5, p0, Lyqs;->l:J

    .line 37
    .line 38
    mul-double/2addr v3, v0

    .line 39
    double-to-long v0, v3

    .line 40
    add-long/2addr v0, v5

    .line 41
    invoke-virtual {v2}, Laawz;->O()V

    .line 42
    .line 43
    .line 44
    iget-object p0, v2, Laawz;->b:Laaxe;

    .line 45
    .line 46
    check-cast p0, Lyqw;

    .line 47
    .line 48
    iput-wide v0, p0, Lyqw;->c:J

    .line 49
    .line 50
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 51
    .line 52
    .line 53
    move-result-object p0

    .line 54
    check-cast p0, Lyqw;

    .line 55
    .line 56
    invoke-virtual {p0}, Laavp;->j()[B

    .line 57
    .line 58
    .line 59
    move-result-object p0

    .line 60
    return-object p0
.end method

.method public final declared-synchronized h()V
    .locals 2

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget v0, p0, Lyqs;->n:I
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 3
    .line 4
    const/4 v1, 0x4

    .line 5
    if-eq v0, v1, :cond_0

    .line 6
    .line 7
    monitor-exit p0

    .line 8
    return-void

    .line 9
    :cond_0
    :try_start_1
    new-instance v0, Lyqp;

    .line 10
    .line 11
    invoke-direct {v0}, Lyqp;-><init>()V

    .line 12
    .line 13
    .line 14
    throw v0

    .line 15
    :goto_0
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

.method public final i(Ljava/net/HttpURLConnection;JLjava/lang/String;)V
    .locals 7

    .line 1
    iget-object v0, p0, Lyqs;->a:Lyqu;

    .line 2
    .line 3
    iget v0, v0, Lyqu;->c:I

    .line 4
    .line 5
    invoke-static {v0}, La;->ba(I)I

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    const/4 v1, 0x1

    .line 10
    if-nez v0, :cond_0

    .line 11
    .line 12
    move v0, v1

    .line 13
    :cond_0
    add-int/lit8 v0, v0, -0x2

    .line 14
    .line 15
    const/4 v2, 0x0

    .line 16
    packed-switch v0, :pswitch_data_0

    .line 17
    .line 18
    .line 19
    new-instance p1, Lyqm;

    .line 20
    .line 21
    iget-object p0, p0, Lyqs;->a:Lyqu;

    .line 22
    .line 23
    iget p0, p0, Lyqu;->c:I

    .line 24
    .line 25
    invoke-static {p0}, La;->ba(I)I

    .line 26
    .line 27
    .line 28
    move-result p0

    .line 29
    if-nez p0, :cond_c

    .line 30
    .line 31
    move p0, v1

    .line 32
    goto/16 :goto_5

    .line 33
    .line 34
    :pswitch_0
    const-string v0, "DELETE"

    .line 35
    .line 36
    goto :goto_0

    .line 37
    :pswitch_1
    const-string v0, "PATCH"

    .line 38
    .line 39
    goto :goto_0

    .line 40
    :pswitch_2
    const-string v0, "PUT"

    .line 41
    .line 42
    goto :goto_0

    .line 43
    :pswitch_3
    const-string v0, "POST"

    .line 44
    .line 45
    goto :goto_0

    .line 46
    :pswitch_4
    const-string v0, "GET"

    .line 47
    .line 48
    goto :goto_0

    .line 49
    :pswitch_5
    const-string v0, "HEAD"

    .line 50
    .line 51
    :goto_0
    :try_start_0
    invoke-virtual {p1, v0}, Ljava/net/HttpURLConnection;->setRequestMethod(Ljava/lang/String;)V
    :try_end_0
    .catch Ljava/net/ProtocolException; {:try_start_0 .. :try_end_0} :catch_0

    .line 52
    .line 53
    .line 54
    iget-object v3, p0, Lyqs;->a:Lyqu;

    .line 55
    .line 56
    iget-object v4, v3, Lyqu;->d:Laaxu;

    .line 57
    .line 58
    invoke-interface {v4}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 59
    .line 60
    .line 61
    move-result-object v4

    .line 62
    :goto_1
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 63
    .line 64
    .line 65
    move-result v5

    .line 66
    if-eqz v5, :cond_1

    .line 67
    .line 68
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 69
    .line 70
    .line 71
    move-result-object v5

    .line 72
    check-cast v5, Lyqt;

    .line 73
    .line 74
    iget-object v6, v5, Lyqt;->b:Ljava/lang/String;

    .line 75
    .line 76
    iget-object v5, v5, Lyqt;->c:Ljava/lang/String;

    .line 77
    .line 78
    invoke-virtual {p1, v6, v5}, Ljava/net/HttpURLConnection;->addRequestProperty(Ljava/lang/String;Ljava/lang/String;)V

    .line 79
    .line 80
    .line 81
    goto :goto_1

    .line 82
    :cond_1
    iget-boolean v4, p0, Lyqs;->g:Z

    .line 83
    .line 84
    if-eqz v4, :cond_2

    .line 85
    .line 86
    if-nez p4, :cond_3

    .line 87
    .line 88
    const-string p4, "Accept-Encoding"

    .line 89
    .line 90
    const-string v4, "gzip"

    .line 91
    .line 92
    invoke-virtual {p1, p4, v4}, Ljava/net/HttpURLConnection;->setRequestProperty(Ljava/lang/String;Ljava/lang/String;)V

    .line 93
    .line 94
    .line 95
    goto :goto_2

    .line 96
    :cond_2
    if-nez p4, :cond_b

    .line 97
    .line 98
    :cond_3
    :goto_2
    iget p4, p0, Lyqs;->p:I

    .line 99
    .line 100
    if-ltz p4, :cond_4

    .line 101
    .line 102
    invoke-virtual {p1, p4}, Ljava/net/HttpURLConnection;->setConnectTimeout(I)V

    .line 103
    .line 104
    .line 105
    :cond_4
    iget p4, p0, Lyqs;->q:I

    .line 106
    .line 107
    if-ltz p4, :cond_5

    .line 108
    .line 109
    invoke-virtual {p1, p4}, Ljava/net/HttpURLConnection;->setReadTimeout(I)V

    .line 110
    .line 111
    .line 112
    :cond_5
    invoke-virtual {p1, v1}, Ljava/net/HttpURLConnection;->setDoInput(Z)V

    .line 113
    .line 114
    .line 115
    iget-boolean p4, v3, Lyqu;->e:Z

    .line 116
    .line 117
    const-wide/16 v4, 0x0

    .line 118
    .line 119
    if-eqz p4, :cond_7

    .line 120
    .line 121
    invoke-virtual {p1, v1}, Ljava/net/HttpURLConnection;->setDoOutput(Z)V

    .line 122
    .line 123
    .line 124
    cmp-long p4, p2, v4

    .line 125
    .line 126
    if-ltz p4, :cond_6

    .line 127
    .line 128
    invoke-virtual {p1, p2, p3}, Ljava/net/HttpURLConnection;->setFixedLengthStreamingMode(J)V

    .line 129
    .line 130
    .line 131
    goto :goto_3

    .line 132
    :cond_6
    iget p2, p0, Lyqs;->c:I

    .line 133
    .line 134
    invoke-virtual {p1, p2}, Ljava/net/HttpURLConnection;->setChunkedStreamingMode(I)V

    .line 135
    .line 136
    .line 137
    goto :goto_3

    .line 138
    :cond_7
    cmp-long p2, p2, v4

    .line 139
    .line 140
    if-gtz p2, :cond_a

    .line 141
    .line 142
    :goto_3
    invoke-virtual {p1, v2}, Ljava/net/HttpURLConnection;->setUseCaches(Z)V

    .line 143
    .line 144
    .line 145
    invoke-virtual {p1, v1}, Ljava/net/HttpURLConnection;->setInstanceFollowRedirects(Z)V

    .line 146
    .line 147
    .line 148
    invoke-static {}, Ljava/net/CookieHandler;->getDefault()Ljava/net/CookieHandler;

    .line 149
    .line 150
    .line 151
    move-result-object p1

    .line 152
    if-nez p1, :cond_9

    .line 153
    .line 154
    iget-wide p1, p0, Lyqs;->s:J

    .line 155
    .line 156
    invoke-virtual {v0}, Ljava/lang/String;->length()I

    .line 157
    .line 158
    .line 159
    move-result p3

    .line 160
    add-int/2addr p3, v1

    .line 161
    iget-object p4, v3, Lyqu;->b:Ljava/lang/String;

    .line 162
    .line 163
    invoke-virtual {p4}, Ljava/lang/String;->length()I

    .line 164
    .line 165
    .line 166
    move-result p4

    .line 167
    add-int/2addr p3, p4

    .line 168
    add-int/lit8 p3, p3, 0xb

    .line 169
    .line 170
    int-to-long p3, p3

    .line 171
    add-long/2addr p1, p3

    .line 172
    iput-wide p1, p0, Lyqs;->s:J

    .line 173
    .line 174
    iget-object p1, v3, Lyqu;->d:Laaxu;

    .line 175
    .line 176
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 177
    .line 178
    .line 179
    move-result-object p1

    .line 180
    :goto_4
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 181
    .line 182
    .line 183
    move-result p2

    .line 184
    if-eqz p2, :cond_8

    .line 185
    .line 186
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 187
    .line 188
    .line 189
    move-result-object p2

    .line 190
    check-cast p2, Lyqt;

    .line 191
    .line 192
    iget-wide p3, p0, Lyqs;->s:J

    .line 193
    .line 194
    iget-object v0, p2, Lyqt;->b:Ljava/lang/String;

    .line 195
    .line 196
    invoke-virtual {v0}, Ljava/lang/String;->length()I

    .line 197
    .line 198
    .line 199
    move-result v0

    .line 200
    add-int/lit8 v0, v0, 0x2

    .line 201
    .line 202
    iget-object p2, p2, Lyqt;->c:Ljava/lang/String;

    .line 203
    .line 204
    invoke-virtual {p2}, Ljava/lang/String;->length()I

    .line 205
    .line 206
    .line 207
    move-result p2

    .line 208
    add-int/2addr v0, p2

    .line 209
    add-int/lit8 v0, v0, 0x2

    .line 210
    .line 211
    int-to-long v0, v0

    .line 212
    add-long/2addr p3, v0

    .line 213
    iput-wide p3, p0, Lyqs;->s:J

    .line 214
    .line 215
    goto :goto_4

    .line 216
    :cond_8
    iget-wide p1, p0, Lyqs;->s:J

    .line 217
    .line 218
    const-wide/16 p3, 0x2

    .line 219
    .line 220
    add-long/2addr p1, p3

    .line 221
    iput-wide p1, p0, Lyqs;->s:J

    .line 222
    .line 223
    return-void

    .line 224
    :cond_9
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 225
    .line 226
    const-string p1, "must not set a CookieHandler"

    .line 227
    .line 228
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 229
    .line 230
    .line 231
    throw p0

    .line 232
    :cond_a
    new-instance p0, Lyqr;

    .line 233
    .line 234
    const-string p1, "Content-Length > 0 but no request body available"

    .line 235
    .line 236
    invoke-direct {p0, p1}, Lyqr;-><init>(Ljava/lang/String;)V

    .line 237
    .line 238
    .line 239
    throw p0

    .line 240
    :cond_b
    new-instance p0, Lyqr;

    .line 241
    .line 242
    const-string p1, "cannot support Accept-Encoding header"

    .line 243
    .line 244
    invoke-direct {p0, p1}, Lyqr;-><init>(Ljava/lang/String;)V

    .line 245
    .line 246
    .line 247
    throw p0

    .line 248
    :catch_0
    move-exception p0

    .line 249
    new-instance p1, Lyqm;

    .line 250
    .line 251
    const-string p2, "unexpected ProtocolException"

    .line 252
    .line 253
    invoke-direct {p1, p2, p0}, Lyqm;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 254
    .line 255
    .line 256
    throw p1

    .line 257
    :cond_c
    :goto_5
    invoke-static {p0}, La;->ao(I)I

    .line 258
    .line 259
    .line 260
    move-result p0

    .line 261
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 262
    .line 263
    .line 264
    move-result-object p0

    .line 265
    new-array p2, v1, [Ljava/lang/Object;

    .line 266
    .line 267
    aput-object p0, p2, v2

    .line 268
    .line 269
    const-string p0, "unexpected method: %s"

    .line 270
    .line 271
    invoke-static {p0, p2}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 272
    .line 273
    .line 274
    move-result-object p0

    .line 275
    invoke-direct {p1, p0}, Lyqm;-><init>(Ljava/lang/String;)V

    .line 276
    .line 277
    .line 278
    throw p1

    .line 279
    :pswitch_data_0
    .packed-switch 0x1
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method

.method public final declared-synchronized j(Ljava/lang/String;Ljava/lang/Exception;)V
    .locals 4

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget v0, p0, Lyqs;->n:I

    .line 3
    .line 4
    const/4 v1, 0x4

    .line 5
    iput v1, p0, Lyqs;->n:I

    .line 6
    .line 7
    instance-of v1, p2, Ljava/net/SocketTimeoutException;

    .line 8
    .line 9
    if-eqz v1, :cond_0

    .line 10
    .line 11
    const/4 v1, 0x6

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    instance-of v1, p2, Lyqr;

    .line 14
    .line 15
    if-eqz v1, :cond_1

    .line 16
    .line 17
    const/4 v1, 0x5

    .line 18
    goto :goto_0

    .line 19
    :cond_1
    const/16 v1, 0x10

    .line 20
    .line 21
    :goto_0
    const/4 v2, 0x2

    .line 22
    new-array v2, v2, [Ljava/lang/Object;

    .line 23
    .line 24
    const/4 v3, 0x0

    .line 25
    aput-object p1, v2, v3

    .line 26
    .line 27
    const/4 p1, 0x1

    .line 28
    aput-object p2, v2, p1

    .line 29
    .line 30
    const-string p1, "%s (%s)"

    .line 31
    .line 32
    invoke-static {p1, v2}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 33
    .line 34
    .line 35
    move-result-object p1

    .line 36
    invoke-virtual {p0, v1, p1, v0}, Lyqs;->r(ILjava/lang/String;I)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 37
    .line 38
    .line 39
    monitor-exit p0

    .line 40
    return-void

    .line 41
    :goto_1
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 42
    throw p1

    .line 43
    :catchall_0
    move-exception p1

    .line 44
    goto :goto_1
.end method

.method public final declared-synchronized k([BI)V
    .locals 1

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    invoke-virtual {p0}, Lyqs;->h()V

    .line 3
    .line 4
    .line 5
    const/4 v0, 0x0

    .line 6
    invoke-virtual {p0, p1, v0, p2}, Lcom/google/fcp/client/http/HttpClientForNative$HttpRequestHandle;->d([BII)Z

    .line 7
    .line 8
    .line 9
    move-result p1

    .line 10
    invoke-direct {p0, p1}, Lyqs;->s(Z)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 11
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
    throw p1

    .line 17
    :catchall_0
    move-exception p1

    .line 18
    goto :goto_0
.end method

.method public final declared-synchronized l(J)V
    .locals 4

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget v0, p0, Lyqs;->n:I

    .line 3
    .line 4
    const/4 v1, 0x4

    .line 5
    if-eq v0, v1, :cond_1

    .line 6
    .line 7
    const-wide/16 v2, -0x1

    .line 8
    .line 9
    cmp-long v0, p1, v2

    .line 10
    .line 11
    if-lez v0, :cond_0

    .line 12
    .line 13
    iput-wide p1, p0, Lyqs;->l:J

    .line 14
    .line 15
    :cond_0
    iput v1, p0, Lyqs;->n:I

    .line 16
    .line 17
    invoke-virtual {p0}, Lcom/google/fcp/client/http/HttpClientForNative$HttpRequestHandle;->b()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 18
    .line 19
    .line 20
    :cond_1
    monitor-exit p0

    .line 21
    return-void

    .line 22
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 23
    throw p1

    .line 24
    :catchall_0
    move-exception p1

    .line 25
    goto :goto_0
.end method

.method public final declared-synchronized m([B)V
    .locals 1

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    invoke-virtual {p0}, Lyqs;->h()V

    .line 3
    .line 4
    .line 5
    const/4 v0, 0x3

    .line 6
    iput v0, p0, Lyqs;->n:I

    .line 7
    .line 8
    invoke-virtual {p0, p1}, Lcom/google/fcp/client/http/HttpClientForNative$HttpRequestHandle;->e([B)Z

    .line 9
    .line 10
    .line 11
    move-result p1

    .line 12
    invoke-direct {p0, p1}, Lyqs;->s(Z)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 13
    .line 14
    .line 15
    monitor-exit p0

    .line 16
    return-void

    .line 17
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 18
    throw p1

    .line 19
    :catchall_0
    move-exception p1

    .line 20
    goto :goto_0
.end method

.method public final declared-synchronized n([BJ[I)V
    .locals 0

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    invoke-virtual {p0}, Lyqs;->h()V

    .line 3
    .line 4
    .line 5
    invoke-virtual {p0, p1, p2, p3, p4}, Lcom/google/fcp/client/http/HttpClientForNative$HttpRequestHandle;->f([BJ[I)Z

    .line 6
    .line 7
    .line 8
    move-result p1

    .line 9
    invoke-direct {p0, p1}, Lyqs;->s(Z)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 10
    .line 11
    .line 12
    monitor-exit p0

    .line 13
    return-void

    .line 14
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 15
    throw p1

    .line 16
    :catchall_0
    move-exception p1

    .line 17
    goto :goto_0
.end method

.method public final declared-synchronized o()V
    .locals 2

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget v0, p0, Lyqs;->n:I

    .line 3
    .line 4
    const/4 v1, 0x1

    .line 5
    if-ne v0, v1, :cond_0

    .line 6
    .line 7
    const/4 v0, 0x2

    .line 8
    iput v0, p0, Lyqs;->n:I

    .line 9
    .line 10
    iget-object v0, p0, Lyqs;->o:Ljava/util/concurrent/ExecutorService;

    .line 11
    .line 12
    new-instance v1, Lyqo;

    .line 13
    .line 14
    invoke-direct {v1, p0}, Lyqo;-><init>(Lyqs;)V

    .line 15
    .line 16
    .line 17
    invoke-interface {v0, v1}, Ljava/util/concurrent/ExecutorService;->submit(Ljava/lang/Runnable;)Ljava/util/concurrent/Future;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    iput-object v0, p0, Lyqs;->i:Ljava/util/concurrent/Future;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 22
    .line 23
    monitor-exit p0

    .line 24
    return-void

    .line 25
    :cond_0
    :try_start_1
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 26
    .line 27
    const-string v1, "must not call perform() more than once"

    .line 28
    .line 29
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 30
    .line 31
    .line 32
    throw v0

    .line 33
    :goto_0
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

.method public final p()V
    .locals 2

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lyqs;->i:Ljava/util/concurrent/Future;

    .line 3
    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    monitor-exit p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 7
    :try_start_1
    invoke-interface {v0}, Ljava/util/concurrent/Future;->get()Ljava/lang/Object;
    :try_end_1
    .catch Ljava/util/concurrent/ExecutionException; {:try_start_1 .. :try_end_1} :catch_2
    .catch Ljava/lang/InterruptedException; {:try_start_1 .. :try_end_1} :catch_1
    .catch Ljava/util/concurrent/CancellationException; {:try_start_1 .. :try_end_1} :catch_0

    .line 8
    .line 9
    .line 10
    :catch_0
    return-void

    .line 11
    :catch_1
    move-exception p0

    .line 12
    new-instance v0, Lyqm;

    .line 13
    .line 14
    const-string v1, "unexpected interruption"

    .line 15
    .line 16
    invoke-direct {v0, v1, p0}, Lyqm;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 17
    .line 18
    .line 19
    throw v0

    .line 20
    :catch_2
    move-exception p0

    .line 21
    new-instance v0, Lyqm;

    .line 22
    .line 23
    const-string v1, "unexpected exception"

    .line 24
    .line 25
    invoke-direct {v0, v1, p0}, Lyqm;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 26
    .line 27
    .line 28
    throw v0

    .line 29
    :cond_0
    :try_start_2
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 30
    .line 31
    const-string v1, "must not call waitForCompletion() before perform()"

    .line 32
    .line 33
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 34
    .line 35
    .line 36
    throw v0

    .line 37
    :goto_0
    monitor-exit p0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 38
    throw v0

    .line 39
    :catchall_0
    move-exception v0

    .line 40
    goto :goto_0
.end method

.method public final declared-synchronized q()Z
    .locals 2

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget v0, p0, Lyqs;->n:I
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 3
    .line 4
    const/4 v1, 0x4

    .line 5
    monitor-exit p0

    .line 6
    if-ne v0, v1, :cond_0

    .line 7
    .line 8
    const/4 p0, 0x1

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    const/4 p0, 0x0

    .line 11
    :goto_0
    return p0

    .line 12
    :goto_1
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 13
    throw v0

    .line 14
    :catchall_0
    move-exception v0

    .line 15
    goto :goto_1
.end method

.method public final r(ILjava/lang/String;I)V
    .locals 2

    .line 1
    sget-object v0, Labeh;->a:Labeh;

    .line 2
    .line 3
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-virtual {v0}, Laawz;->O()V

    .line 8
    .line 9
    .line 10
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 11
    .line 12
    check-cast v1, Labeh;

    .line 13
    .line 14
    add-int/lit8 p1, p1, -0x2

    .line 15
    .line 16
    iput p1, v1, Labeh;->b:I

    .line 17
    .line 18
    invoke-virtual {v0}, Laawz;->O()V

    .line 19
    .line 20
    .line 21
    iget-object p1, v0, Laawz;->b:Laaxe;

    .line 22
    .line 23
    check-cast p1, Labeh;

    .line 24
    .line 25
    invoke-static {p2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 26
    .line 27
    .line 28
    iput-object p2, p1, Labeh;->c:Ljava/lang/String;

    .line 29
    .line 30
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 31
    .line 32
    .line 33
    move-result-object p1

    .line 34
    check-cast p1, Labeh;

    .line 35
    .line 36
    invoke-virtual {p1}, Laavp;->j()[B

    .line 37
    .line 38
    .line 39
    move-result-object p1

    .line 40
    if-eqz p3, :cond_2

    .line 41
    .line 42
    add-int/lit8 p3, p3, -0x1

    .line 43
    .line 44
    const/4 p2, 0x1

    .line 45
    if-eq p3, p2, :cond_0

    .line 46
    .line 47
    const/4 p2, 0x2

    .line 48
    if-ne p3, p2, :cond_1

    .line 49
    .line 50
    invoke-virtual {p0, p1}, Lcom/google/fcp/client/http/HttpClientForNative$HttpRequestHandle;->a([B)V

    .line 51
    .line 52
    .line 53
    goto :goto_0

    .line 54
    :cond_0
    invoke-virtual {p0, p1}, Lcom/google/fcp/client/http/HttpClientForNative$HttpRequestHandle;->c([B)V

    .line 55
    .line 56
    .line 57
    :cond_1
    :goto_0
    return-void

    .line 58
    :cond_2
    const/4 p0, 0x0

    .line 59
    throw p0
.end method
