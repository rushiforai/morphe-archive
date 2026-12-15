.class final Ladys;
.super Ljava/net/HttpURLConnection;
.source "PG"

# interfaces
.implements Ladsa;


# instance fields
.field a:Ladsw;

.field final b:Ladyr;

.field c:Ladsq;

.field d:Z

.field e:Ladrz;

.field f:J

.field public final g:Ljava/lang/Object;

.field h:Ladtd;

.field i:Z

.field j:Ljava/net/Proxy;

.field k:Ladsp;

.field final l:Lzxb;

.field private m:Ladtd;

.field private n:Ljava/lang/Throwable;


# direct methods
.method public constructor <init>(Ljava/net/URL;Ladsw;)V
    .locals 2

    .line 1
    invoke-direct {p0, p1}, Ljava/net/HttpURLConnection;-><init>(Ljava/net/URL;)V

    .line 2
    .line 3
    .line 4
    new-instance p1, Ladyr;

    .line 5
    .line 6
    invoke-direct {p1, p0}, Ladyr;-><init>(Ladys;)V

    .line 7
    .line 8
    .line 9
    iput-object p1, p0, Ladys;->b:Ladyr;

    .line 10
    .line 11
    new-instance p1, Lzxb;

    .line 12
    .line 13
    const/4 v0, 0x0

    .line 14
    invoke-direct {p1, v0, v0}, Lzxb;-><init>([B[B)V

    .line 15
    .line 16
    .line 17
    iput-object p1, p0, Ladys;->l:Lzxb;

    .line 18
    .line 19
    const-wide/16 v0, -0x1

    .line 20
    .line 21
    iput-wide v0, p0, Ladys;->f:J

    .line 22
    .line 23
    new-instance p1, Ljava/lang/Object;

    .line 24
    .line 25
    invoke-direct {p1}, Ljava/lang/Object;-><init>()V

    .line 26
    .line 27
    .line 28
    iput-object p1, p0, Ladys;->g:Ljava/lang/Object;

    .line 29
    .line 30
    const/4 p1, 0x1

    .line 31
    iput-boolean p1, p0, Ladys;->i:Z

    .line 32
    .line 33
    iput-object p2, p0, Ladys;->a:Ladsw;

    .line 34
    .line 35
    return-void
.end method

.method static synthetic d(Ladys;Ljava/net/URL;)V
    .locals 0

    .line 1
    iput-object p1, p0, Ladys;->url:Ljava/net/URL;

    .line 2
    .line 3
    return-void
.end method

.method private final e()Ladrz;
    .locals 13

    .line 1
    iget-object v0, p0, Ladys;->e:Ladrz;

    .line 2
    .line 3
    if-nez v0, :cond_f

    .line 4
    .line 5
    const/4 v0, 0x1

    .line 6
    iput-boolean v0, p0, Ladys;->connected:Z

    .line 7
    .line 8
    iget-boolean v1, p0, Ladys;->doOutput:Z

    .line 9
    .line 10
    if-eqz v1, :cond_1

    .line 11
    .line 12
    iget-object v1, p0, Ladys;->method:Ljava/lang/String;

    .line 13
    .line 14
    const-string v2, "GET"

    .line 15
    .line 16
    invoke-virtual {v1, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 17
    .line 18
    .line 19
    move-result v1

    .line 20
    if-eqz v1, :cond_0

    .line 21
    .line 22
    const-string v1, "POST"

    .line 23
    .line 24
    iput-object v1, p0, Ladys;->method:Ljava/lang/String;

    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_0
    iget-object v1, p0, Ladys;->method:Ljava/lang/String;

    .line 28
    .line 29
    invoke-static {v1}, Ladyy;->f(Ljava/lang/String;)Z

    .line 30
    .line 31
    .line 32
    move-result v1

    .line 33
    if-nez v1, :cond_1

    .line 34
    .line 35
    new-instance v0, Ljava/net/ProtocolException;

    .line 36
    .line 37
    iget-object p0, p0, Ladys;->method:Ljava/lang/String;

    .line 38
    .line 39
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 40
    .line 41
    .line 42
    move-result-object p0

    .line 43
    const-string v1, " does not support writing"

    .line 44
    .line 45
    invoke-virtual {p0, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 46
    .line 47
    .line 48
    move-result-object p0

    .line 49
    invoke-direct {v0, p0}, Ljava/net/ProtocolException;-><init>(Ljava/lang/String;)V

    .line 50
    .line 51
    .line 52
    throw v0

    .line 53
    :cond_1
    :goto_0
    iget-object v1, p0, Ladys;->l:Lzxb;

    .line 54
    .line 55
    const-string v2, "User-Agent"

    .line 56
    .line 57
    invoke-virtual {v1, v2}, Lzxb;->H(Ljava/lang/String;)Ljava/lang/String;

    .line 58
    .line 59
    .line 60
    move-result-object v3

    .line 61
    const/4 v4, 0x0

    .line 62
    if-nez v3, :cond_7

    .line 63
    .line 64
    invoke-static {}, Ladyy;->g()Ljava/lang/String;

    .line 65
    .line 66
    .line 67
    move-result-object v3

    .line 68
    if-eqz v3, :cond_5

    .line 69
    .line 70
    move v5, v4

    .line 71
    :goto_1
    invoke-virtual {v3}, Ljava/lang/String;->length()I

    .line 72
    .line 73
    .line 74
    move-result v6

    .line 75
    if-ge v5, v6, :cond_6

    .line 76
    .line 77
    invoke-virtual {v3, v5}, Ljava/lang/String;->codePointAt(I)I

    .line 78
    .line 79
    .line 80
    move-result v7

    .line 81
    const/16 v8, 0x7f

    .line 82
    .line 83
    const/16 v9, 0x1f

    .line 84
    .line 85
    if-le v7, v9, :cond_2

    .line 86
    .line 87
    if-ge v7, v8, :cond_2

    .line 88
    .line 89
    invoke-static {v7}, Ljava/lang/Character;->charCount(I)I

    .line 90
    .line 91
    .line 92
    move-result v6

    .line 93
    add-int/2addr v5, v6

    .line 94
    goto :goto_1

    .line 95
    :cond_2
    new-instance v10, Ladzg;

    .line 96
    .line 97
    invoke-direct {v10}, Ljava/lang/Object;-><init>()V

    .line 98
    .line 99
    .line 100
    invoke-virtual {v10, v3, v4, v5}, Ladzg;->S(Ljava/lang/String;II)V

    .line 101
    .line 102
    .line 103
    const/16 v11, 0x3f

    .line 104
    .line 105
    invoke-virtual {v10, v11}, Ladzg;->T(I)V

    .line 106
    .line 107
    .line 108
    invoke-static {v7}, Ljava/lang/Character;->charCount(I)I

    .line 109
    .line 110
    .line 111
    move-result v7

    .line 112
    add-int/2addr v5, v7

    .line 113
    :goto_2
    if-ge v5, v6, :cond_4

    .line 114
    .line 115
    invoke-virtual {v3, v5}, Ljava/lang/String;->codePointAt(I)I

    .line 116
    .line 117
    .line 118
    move-result v7

    .line 119
    if-le v7, v9, :cond_3

    .line 120
    .line 121
    if-ge v7, v8, :cond_3

    .line 122
    .line 123
    move v12, v7

    .line 124
    goto :goto_3

    .line 125
    :cond_3
    move v12, v11

    .line 126
    :goto_3
    invoke-virtual {v10, v12}, Ladzg;->T(I)V

    .line 127
    .line 128
    .line 129
    invoke-static {v7}, Ljava/lang/Character;->charCount(I)I

    .line 130
    .line 131
    .line 132
    move-result v7

    .line 133
    add-int/2addr v5, v7

    .line 134
    goto :goto_2

    .line 135
    :cond_4
    invoke-virtual {v10}, Ladzg;->p()Ljava/lang/String;

    .line 136
    .line 137
    .line 138
    move-result-object v3

    .line 139
    goto :goto_4

    .line 140
    :cond_5
    const-string v3, "ObsoleteUrlFactory"

    .line 141
    .line 142
    :cond_6
    :goto_4
    invoke-virtual {v1, v2, v3}, Lzxb;->L(Ljava/lang/String;Ljava/lang/String;)V

    .line 143
    .line 144
    .line 145
    :cond_7
    iget-object v2, p0, Ladys;->method:Ljava/lang/String;

    .line 146
    .line 147
    invoke-static {v2}, Ladyy;->f(Ljava/lang/String;)Z

    .line 148
    .line 149
    .line 150
    move-result v2

    .line 151
    const/4 v3, 0x0

    .line 152
    if-eqz v2, :cond_d

    .line 153
    .line 154
    const-string v2, "Content-Type"

    .line 155
    .line 156
    invoke-virtual {v1, v2}, Lzxb;->H(Ljava/lang/String;)Ljava/lang/String;

    .line 157
    .line 158
    .line 159
    move-result-object v5

    .line 160
    if-nez v5, :cond_8

    .line 161
    .line 162
    const-string v5, "application/x-www-form-urlencoded"

    .line 163
    .line 164
    invoke-virtual {v1, v2, v5}, Lzxb;->L(Ljava/lang/String;Ljava/lang/String;)V

    .line 165
    .line 166
    .line 167
    :cond_8
    iget-wide v5, p0, Ladys;->f:J

    .line 168
    .line 169
    const-wide/16 v7, -0x1

    .line 170
    .line 171
    cmp-long v2, v5, v7

    .line 172
    .line 173
    if-nez v2, :cond_9

    .line 174
    .line 175
    iget v2, p0, Ladys;->chunkLength:I

    .line 176
    .line 177
    if-gtz v2, :cond_9

    .line 178
    .line 179
    move v0, v4

    .line 180
    :cond_9
    const-string v2, "Content-Length"

    .line 181
    .line 182
    invoke-virtual {v1, v2}, Lzxb;->H(Ljava/lang/String;)Ljava/lang/String;

    .line 183
    .line 184
    .line 185
    move-result-object v1

    .line 186
    iget-wide v4, p0, Ladys;->f:J

    .line 187
    .line 188
    cmp-long v2, v4, v7

    .line 189
    .line 190
    if-eqz v2, :cond_a

    .line 191
    .line 192
    move-wide v7, v4

    .line 193
    goto :goto_5

    .line 194
    :cond_a
    if-eqz v1, :cond_b

    .line 195
    .line 196
    invoke-static {v1}, Ljava/lang/Long;->parseLong(Ljava/lang/String;)J

    .line 197
    .line 198
    .line 199
    move-result-wide v7

    .line 200
    :cond_b
    :goto_5
    if-eqz v0, :cond_c

    .line 201
    .line 202
    new-instance v0, Ladyv;

    .line 203
    .line 204
    invoke-direct {v0, v7, v8}, Ladyv;-><init>(J)V

    .line 205
    .line 206
    .line 207
    goto :goto_6

    .line 208
    :cond_c
    new-instance v0, Ladyp;

    .line 209
    .line 210
    invoke-direct {v0, v7, v8}, Ladyp;-><init>(J)V

    .line 211
    .line 212
    .line 213
    :goto_6
    iget-object v1, v0, Ladyu;->c:Laeaq;

    .line 214
    .line 215
    iget-object v2, p0, Ladys;->a:Ladsw;

    .line 216
    .line 217
    iget v2, v2, Ladsw;->y:I

    .line 218
    .line 219
    int-to-long v4, v2

    .line 220
    sget-object v2, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 221
    .line 222
    invoke-virtual {v1, v4, v5, v2}, Laeaq;->f(JLjava/util/concurrent/TimeUnit;)Laeaq;

    .line 223
    .line 224
    .line 225
    goto :goto_7

    .line 226
    :cond_d
    move-object v0, v3

    .line 227
    :goto_7
    :try_start_0
    invoke-virtual {p0}, Ladys;->getURL()Ljava/net/URL;

    .line 228
    .line 229
    .line 230
    move-result-object v1

    .line 231
    invoke-virtual {v1}, Ljava/net/URL;->toString()Ljava/lang/String;

    .line 232
    .line 233
    .line 234
    move-result-object v1

    .line 235
    invoke-static {v1}, Laeib;->h(Ljava/lang/String;)Ladss;

    .line 236
    .line 237
    .line 238
    move-result-object v1
    :try_end_0
    .catch Ljava/lang/IllegalArgumentException; {:try_start_0 .. :try_end_0} :catch_0

    .line 239
    new-instance v2, Ladsy;

    .line 240
    .line 241
    invoke-direct {v2}, Ladsy;-><init>()V

    .line 242
    .line 243
    .line 244
    iput-object v1, v2, Ladsy;->a:Ljava/lang/Object;

    .line 245
    .line 246
    iget-object v1, p0, Ladys;->l:Lzxb;

    .line 247
    .line 248
    invoke-static {v1}, Ladcl;->I(Lzxb;)Ladsq;

    .line 249
    .line 250
    .line 251
    move-result-object v1

    .line 252
    invoke-virtual {v2, v1}, Ladsy;->c(Ladsq;)V

    .line 253
    .line 254
    .line 255
    iget-object v1, p0, Ladys;->method:Ljava/lang/String;

    .line 256
    .line 257
    invoke-virtual {v2, v1, v0}, Ladsy;->d(Ljava/lang/String;Ladtb;)V

    .line 258
    .line 259
    .line 260
    new-instance v0, Ladsz;

    .line 261
    .line 262
    invoke-direct {v0, v2}, Ladsz;-><init>(Ladsy;)V

    .line 263
    .line 264
    .line 265
    iget-object v1, p0, Ladys;->a:Ladsw;

    .line 266
    .line 267
    new-instance v2, Ladsv;

    .line 268
    .line 269
    invoke-direct {v2, v1}, Ladsv;-><init>(Ladsw;)V

    .line 270
    .line 271
    .line 272
    iget-object v1, v2, Ladsv;->b:Ljava/util/List;

    .line 273
    .line 274
    invoke-interface {v1}, Ljava/util/List;->clear()V

    .line 275
    .line 276
    .line 277
    sget-object v4, Ladyx;->a:Ladst;

    .line 278
    .line 279
    invoke-interface {v1, v4}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 280
    .line 281
    .line 282
    iget-object v1, v2, Ladsv;->c:Ljava/util/List;

    .line 283
    .line 284
    invoke-interface {v1}, Ljava/util/List;->clear()V

    .line 285
    .line 286
    .line 287
    iget-object v4, p0, Ladys;->b:Ladyr;

    .line 288
    .line 289
    invoke-interface {v1, v4}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 290
    .line 291
    .line 292
    new-instance v1, Ladsk;

    .line 293
    .line 294
    iget-object v4, p0, Ladys;->a:Ladsw;

    .line 295
    .line 296
    iget-object v4, v4, Ladsw;->c:Ladsk;

    .line 297
    .line 298
    invoke-virtual {v4}, Ladsk;->b()Ljava/util/concurrent/ExecutorService;

    .line 299
    .line 300
    .line 301
    move-result-object v4

    .line 302
    invoke-direct {v1, v4}, Ladsk;-><init>(Ljava/util/concurrent/ExecutorService;)V

    .line 303
    .line 304
    .line 305
    iput-object v1, v2, Ladsv;->a:Ladsk;

    .line 306
    .line 307
    invoke-virtual {p0}, Ladys;->getUseCaches()Z

    .line 308
    .line 309
    .line 310
    move-result v1

    .line 311
    if-nez v1, :cond_e

    .line 312
    .line 313
    iput-object v3, v2, Ladsv;->h:Ladrx;

    .line 314
    .line 315
    :cond_e
    new-instance v1, Ladsw;

    .line 316
    .line 317
    invoke-direct {v1, v2}, Ladsw;-><init>(Ladsv;)V

    .line 318
    .line 319
    .line 320
    new-instance v2, Laduv;

    .line 321
    .line 322
    invoke-direct {v2, v1, v0}, Laduv;-><init>(Ladsw;Ladsz;)V

    .line 323
    .line 324
    .line 325
    iput-object v2, p0, Ladys;->e:Ladrz;

    .line 326
    .line 327
    move-object v0, v2

    .line 328
    :cond_f
    return-object v0

    .line 329
    :catch_0
    move-exception p0

    .line 330
    new-instance v0, Ljava/net/MalformedURLException;

    .line 331
    .line 332
    invoke-direct {v0}, Ljava/net/MalformedURLException;-><init>()V

    .line 333
    .line 334
    .line 335
    invoke-virtual {v0, p0}, Ljava/net/MalformedURLException;->initCause(Ljava/lang/Throwable;)Ljava/lang/Throwable;

    .line 336
    .line 337
    .line 338
    throw v0
.end method

.method private final f(Z)Ladtd;
    .locals 3

    .line 1
    iget-object v0, p0, Ladys;->g:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iget-object v1, p0, Ladys;->m:Ladtd;

    .line 5
    .line 6
    if-eqz v1, :cond_0

    .line 7
    .line 8
    monitor-exit v0

    .line 9
    return-object v1

    .line 10
    :cond_0
    iget-object v1, p0, Ladys;->n:Ljava/lang/Throwable;

    .line 11
    .line 12
    if-eqz v1, :cond_2

    .line 13
    .line 14
    if-eqz p1, :cond_1

    .line 15
    .line 16
    iget-object p0, p0, Ladys;->h:Ladtd;

    .line 17
    .line 18
    if-eqz p0, :cond_1

    .line 19
    .line 20
    monitor-exit v0

    .line 21
    move-object v1, p0

    .line 22
    return-object v1

    .line 23
    :cond_1
    invoke-static {v1}, Ladyy;->a(Ljava/lang/Throwable;)Ljava/io/IOException;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    throw p0

    .line 28
    :cond_2
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_3

    .line 29
    invoke-direct {p0}, Ladys;->e()Ladrz;

    .line 30
    .line 31
    .line 32
    move-result-object p1

    .line 33
    iget-object v0, p0, Ladys;->b:Ladyr;

    .line 34
    .line 35
    invoke-virtual {v0}, Ladyr;->b()V

    .line 36
    .line 37
    .line 38
    move-object v0, p1

    .line 39
    check-cast v0, Laduv;

    .line 40
    .line 41
    iget-object v0, v0, Laduv;->b:Ladsz;

    .line 42
    .line 43
    iget-object v0, v0, Ladsz;->d:Ladtb;

    .line 44
    .line 45
    if-eqz v0, :cond_3

    .line 46
    .line 47
    check-cast v0, Ladyu;

    .line 48
    .line 49
    iget-object v0, v0, Ladyu;->e:Ljava/io/OutputStream;

    .line 50
    .line 51
    invoke-virtual {v0}, Ljava/io/OutputStream;->close()V

    .line 52
    .line 53
    .line 54
    :cond_3
    iget-boolean v0, p0, Ladys;->d:Z

    .line 55
    .line 56
    if-eqz v0, :cond_5

    .line 57
    .line 58
    iget-object v0, p0, Ladys;->g:Ljava/lang/Object;

    .line 59
    .line 60
    monitor-enter v0

    .line 61
    :goto_0
    :try_start_1
    iget-object p1, p0, Ladys;->m:Ladtd;

    .line 62
    .line 63
    if-nez p1, :cond_4

    .line 64
    .line 65
    iget-object p1, p0, Ladys;->n:Ljava/lang/Throwable;

    .line 66
    .line 67
    if-nez p1, :cond_4

    .line 68
    .line 69
    invoke-virtual {v0}, Ljava/lang/Object;->wait()V
    :try_end_1
    .catch Ljava/lang/InterruptedException; {:try_start_1 .. :try_end_1} :catch_0
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 70
    .line 71
    .line 72
    goto :goto_0

    .line 73
    :cond_4
    :try_start_2
    monitor-exit v0

    .line 74
    goto :goto_2

    .line 75
    :catch_0
    invoke-static {}, Ljava/lang/Thread;->currentThread()Ljava/lang/Thread;

    .line 76
    .line 77
    .line 78
    move-result-object p0

    .line 79
    invoke-virtual {p0}, Ljava/lang/Thread;->interrupt()V

    .line 80
    .line 81
    .line 82
    new-instance p0, Ljava/io/InterruptedIOException;

    .line 83
    .line 84
    invoke-direct {p0}, Ljava/io/InterruptedIOException;-><init>()V

    .line 85
    .line 86
    .line 87
    throw p0

    .line 88
    :goto_1
    monitor-exit v0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 89
    throw p0

    .line 90
    :catchall_0
    move-exception p0

    .line 91
    goto :goto_1

    .line 92
    :cond_5
    const/4 v0, 0x1

    .line 93
    iput-boolean v0, p0, Ladys;->d:Z

    .line 94
    .line 95
    :try_start_3
    move-object v1, p1

    .line 96
    check-cast v1, Laduv;

    .line 97
    .line 98
    iget-object v1, v1, Laduv;->e:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 99
    .line 100
    const/4 v2, 0x0

    .line 101
    invoke-virtual {v1, v2, v0}, Ljava/util/concurrent/atomic/AtomicBoolean;->compareAndSet(ZZ)Z

    .line 102
    .line 103
    .line 104
    move-result v0

    .line 105
    if-eqz v0, :cond_6

    .line 106
    .line 107
    move-object v0, p1

    .line 108
    check-cast v0, Laduv;

    .line 109
    .line 110
    iget-object v0, v0, Laduv;->d:Laduu;

    .line 111
    .line 112
    invoke-virtual {v0}, Ladzd;->d()V

    .line 113
    .line 114
    .line 115
    move-object v0, p1

    .line 116
    check-cast v0, Laduv;

    .line 117
    .line 118
    invoke-virtual {v0}, Laduv;->i()V
    :try_end_3
    .catch Ljava/io/IOException; {:try_start_3 .. :try_end_3} :catch_1

    .line 119
    .line 120
    .line 121
    const/4 v0, 0x0

    .line 122
    :try_start_4
    move-object v1, p1

    .line 123
    check-cast v1, Laduv;

    .line 124
    .line 125
    iget-object v1, v1, Laduv;->a:Ladsw;

    .line 126
    .line 127
    iget-object v1, v1, Ladsw;->c:Ladsk;

    .line 128
    .line 129
    move-object v2, p1

    .line 130
    check-cast v2, Laduv;

    .line 131
    .line 132
    invoke-virtual {v1, v2}, Ladsk;->d(Laduv;)V

    .line 133
    .line 134
    .line 135
    move-object v1, p1

    .line 136
    check-cast v1, Laduv;

    .line 137
    .line 138
    invoke-virtual {v1}, Laduv;->g()Ladtd;

    .line 139
    .line 140
    .line 141
    move-result-object v1
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 142
    :try_start_5
    move-object v2, p1

    .line 143
    check-cast v2, Laduv;

    .line 144
    .line 145
    iget-object v2, v2, Laduv;->a:Ladsw;

    .line 146
    .line 147
    iget-object v2, v2, Ladsw;->c:Ladsk;

    .line 148
    .line 149
    check-cast p1, Laduv;

    .line 150
    .line 151
    invoke-virtual {v2, v0, p1, v0}, Ladsk;->c(Ladus;Laduv;Ladus;)V

    .line 152
    .line 153
    .line 154
    invoke-virtual {p0, v1}, Ladys;->b(Ladtd;)V

    .line 155
    .line 156
    .line 157
    goto :goto_2

    .line 158
    :catchall_1
    move-exception v1

    .line 159
    move-object v2, p1

    .line 160
    check-cast v2, Laduv;

    .line 161
    .line 162
    iget-object v2, v2, Laduv;->a:Ladsw;

    .line 163
    .line 164
    iget-object v2, v2, Ladsw;->c:Ladsk;

    .line 165
    .line 166
    check-cast p1, Laduv;

    .line 167
    .line 168
    invoke-virtual {v2, v0, p1, v0}, Ladsk;->c(Ladus;Laduv;Ladus;)V

    .line 169
    .line 170
    .line 171
    throw v1

    .line 172
    :cond_6
    new-instance p1, Ljava/lang/IllegalStateException;

    .line 173
    .line 174
    const-string v0, "Already Executed"

    .line 175
    .line 176
    invoke-direct {p1, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 177
    .line 178
    .line 179
    throw p1
    :try_end_5
    .catch Ljava/io/IOException; {:try_start_5 .. :try_end_5} :catch_1

    .line 180
    :catch_1
    move-exception p1

    .line 181
    invoke-virtual {p0, p1}, Ladys;->a(Ljava/io/IOException;)V

    .line 182
    .line 183
    .line 184
    :goto_2
    iget-object p1, p0, Ladys;->g:Ljava/lang/Object;

    .line 185
    .line 186
    monitor-enter p1

    .line 187
    :try_start_6
    iget-object v0, p0, Ladys;->n:Ljava/lang/Throwable;

    .line 188
    .line 189
    if-nez v0, :cond_8

    .line 190
    .line 191
    iget-object v1, p0, Ladys;->m:Ladtd;

    .line 192
    .line 193
    if-eqz v1, :cond_7

    .line 194
    .line 195
    monitor-exit p1

    .line 196
    return-object v1

    .line 197
    :cond_7
    monitor-exit p1
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_2

    .line 198
    new-instance p0, Ljava/lang/AssertionError;

    .line 199
    .line 200
    invoke-direct {p0}, Ljava/lang/AssertionError;-><init>()V

    .line 201
    .line 202
    .line 203
    throw p0

    .line 204
    :cond_8
    :try_start_7
    invoke-static {v0}, Ladyy;->a(Ljava/lang/Throwable;)Ljava/io/IOException;

    .line 205
    .line 206
    .line 207
    move-result-object p0

    .line 208
    throw p0

    .line 209
    :goto_3
    monitor-exit p1
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_2

    .line 210
    throw p0

    .line 211
    :catchall_2
    move-exception p0

    .line 212
    goto :goto_3

    .line 213
    :goto_4
    :try_start_8
    monitor-exit v0
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_3

    .line 214
    throw p0

    .line 215
    :catchall_3
    move-exception p0

    .line 216
    goto :goto_4
.end method


# virtual methods
.method public final a(Ljava/io/IOException;)V
    .locals 2

    .line 1
    iget-object v0, p0, Ladys;->g:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    instance-of v1, p1, Ladyx;

    .line 5
    .line 6
    if-eqz v1, :cond_0

    .line 7
    .line 8
    invoke-virtual {p1}, Ljava/io/IOException;->getCause()Ljava/lang/Throwable;

    .line 9
    .line 10
    .line 11
    move-result-object p1

    .line 12
    :cond_0
    iput-object p1, p0, Ladys;->n:Ljava/lang/Throwable;

    .line 13
    .line 14
    invoke-virtual {v0}, Ljava/lang/Object;->notifyAll()V

    .line 15
    .line 16
    .line 17
    monitor-exit v0

    .line 18
    return-void

    .line 19
    :goto_0
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 20
    throw p0

    .line 21
    :catchall_0
    move-exception p0

    .line 22
    goto :goto_0
.end method

.method public final addRequestProperty(Ljava/lang/String;Ljava/lang/String;)V
    .locals 1

    .line 1
    iget-boolean v0, p0, Ladys;->connected:Z

    .line 2
    .line 3
    if-nez v0, :cond_2

    .line 4
    .line 5
    if-eqz p1, :cond_1

    .line 6
    .line 7
    if-eqz p2, :cond_0

    .line 8
    .line 9
    iget-object p0, p0, Ladys;->l:Lzxb;

    .line 10
    .line 11
    invoke-virtual {p0, p1, p2}, Lzxb;->L(Ljava/lang/String;Ljava/lang/String;)V

    .line 12
    .line 13
    .line 14
    :cond_0
    return-void

    .line 15
    :cond_1
    new-instance p0, Ljava/lang/NullPointerException;

    .line 16
    .line 17
    const-string p1, "field == null"

    .line 18
    .line 19
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 20
    .line 21
    .line 22
    throw p0

    .line 23
    :cond_2
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 24
    .line 25
    const-string p1, "Cannot add request property after connection is made"

    .line 26
    .line 27
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 28
    .line 29
    .line 30
    throw p0
.end method

.method public final b(Ladtd;)V
    .locals 2

    .line 1
    iget-object v0, p0, Ladys;->g:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iput-object p1, p0, Ladys;->m:Ladtd;

    .line 5
    .line 6
    iget-object v1, p1, Ladtd;->e:Ladsp;

    .line 7
    .line 8
    iput-object v1, p0, Ladys;->k:Ladsp;

    .line 9
    .line 10
    iget-object p1, p1, Ladtd;->a:Ladsz;

    .line 11
    .line 12
    iget-object p1, p1, Ladsz;->a:Ladss;

    .line 13
    .line 14
    invoke-virtual {p1}, Ladss;->g()Ljava/net/URL;

    .line 15
    .line 16
    .line 17
    move-result-object p1

    .line 18
    iput-object p1, p0, Ladys;->url:Ljava/net/URL;

    .line 19
    .line 20
    invoke-virtual {v0}, Ljava/lang/Object;->notifyAll()V

    .line 21
    .line 22
    .line 23
    monitor-exit v0

    .line 24
    return-void

    .line 25
    :goto_0
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 26
    throw p0

    .line 27
    :catchall_0
    move-exception p0

    .line 28
    goto :goto_0
.end method

.method final c()Ladsq;
    .locals 4

    .line 1
    iget-object v0, p0, Ladys;->c:Ladsq;

    .line 2
    .line 3
    if-nez v0, :cond_3

    .line 4
    .line 5
    const/4 v0, 0x1

    .line 6
    invoke-direct {p0, v0}, Ladys;->f(Z)Ladtd;

    .line 7
    .line 8
    .line 9
    move-result-object v0

    .line 10
    iget-object v1, v0, Ladtd;->f:Ladsq;

    .line 11
    .line 12
    new-instance v2, Lzxb;

    .line 13
    .line 14
    const/4 v3, 0x0

    .line 15
    invoke-direct {v2, v3, v3}, Lzxb;-><init>([B[B)V

    .line 16
    .line 17
    .line 18
    iget-object v3, v2, Lzxb;->a:Ljava/lang/Object;

    .line 19
    .line 20
    iget-object v1, v1, Ladsq;->b:[Ljava/lang/String;

    .line 21
    .line 22
    invoke-static {v3, v1}, Lzws;->aD(Ljava/util/Collection;[Ljava/lang/Object;)V

    .line 23
    .line 24
    .line 25
    iget-object v1, v0, Ladtd;->b:Ladsx;

    .line 26
    .line 27
    const-string v3, "ObsoleteUrlFactory-Selected-Protocol"

    .line 28
    .line 29
    iget-object v1, v1, Ladsx;->h:Ljava/lang/String;

    .line 30
    .line 31
    invoke-virtual {v2, v3, v1}, Lzxb;->L(Ljava/lang/String;Ljava/lang/String;)V

    .line 32
    .line 33
    .line 34
    iget-object v1, v0, Ladtd;->i:Ladtd;

    .line 35
    .line 36
    sget v3, Ladyy;->e:I

    .line 37
    .line 38
    if-nez v1, :cond_1

    .line 39
    .line 40
    iget-object v1, v0, Ladtd;->j:Ladtd;

    .line 41
    .line 42
    if-nez v1, :cond_0

    .line 43
    .line 44
    const-string v0, "NONE"

    .line 45
    .line 46
    goto :goto_0

    .line 47
    :cond_0
    iget v0, v0, Ladtd;->d:I

    .line 48
    .line 49
    new-instance v1, Ljava/lang/StringBuilder;

    .line 50
    .line 51
    const-string v3, "CACHE "

    .line 52
    .line 53
    invoke-direct {v1, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 54
    .line 55
    .line 56
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 57
    .line 58
    .line 59
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 60
    .line 61
    .line 62
    move-result-object v0

    .line 63
    goto :goto_0

    .line 64
    :cond_1
    iget-object v3, v0, Ladtd;->j:Ladtd;

    .line 65
    .line 66
    if-nez v3, :cond_2

    .line 67
    .line 68
    iget v0, v0, Ladtd;->d:I

    .line 69
    .line 70
    new-instance v1, Ljava/lang/StringBuilder;

    .line 71
    .line 72
    const-string v3, "NETWORK "

    .line 73
    .line 74
    invoke-direct {v1, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 75
    .line 76
    .line 77
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 78
    .line 79
    .line 80
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 81
    .line 82
    .line 83
    move-result-object v0

    .line 84
    goto :goto_0

    .line 85
    :cond_2
    iget v0, v1, Ladtd;->d:I

    .line 86
    .line 87
    new-instance v1, Ljava/lang/StringBuilder;

    .line 88
    .line 89
    const-string v3, "CONDITIONAL_CACHE "

    .line 90
    .line 91
    invoke-direct {v1, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 92
    .line 93
    .line 94
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 95
    .line 96
    .line 97
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 98
    .line 99
    .line 100
    move-result-object v0

    .line 101
    :goto_0
    const-string v1, "ObsoleteUrlFactory-Response-Source"

    .line 102
    .line 103
    invoke-virtual {v2, v1, v0}, Lzxb;->L(Ljava/lang/String;Ljava/lang/String;)V

    .line 104
    .line 105
    .line 106
    invoke-static {v2}, Ladcl;->I(Lzxb;)Ladsq;

    .line 107
    .line 108
    .line 109
    move-result-object v0

    .line 110
    iput-object v0, p0, Ladys;->c:Ladsq;

    .line 111
    .line 112
    :cond_3
    return-object v0
.end method

.method public final connect()V
    .locals 2

    .line 1
    iget-boolean v0, p0, Ladys;->d:Z

    .line 2
    .line 3
    if-nez v0, :cond_1

    .line 4
    .line 5
    invoke-direct {p0}, Ladys;->e()Ladrz;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    const/4 v1, 0x1

    .line 10
    iput-boolean v1, p0, Ladys;->d:Z

    .line 11
    .line 12
    invoke-interface {v0, p0}, Ladrz;->b(Ladsa;)V

    .line 13
    .line 14
    .line 15
    iget-object v0, p0, Ladys;->g:Ljava/lang/Object;

    .line 16
    .line 17
    monitor-enter v0

    .line 18
    :goto_0
    :try_start_0
    iget-boolean v1, p0, Ladys;->i:Z

    .line 19
    .line 20
    if-eqz v1, :cond_0

    .line 21
    .line 22
    iget-object v1, p0, Ladys;->m:Ladtd;

    .line 23
    .line 24
    if-nez v1, :cond_0

    .line 25
    .line 26
    iget-object v1, p0, Ladys;->n:Ljava/lang/Throwable;

    .line 27
    .line 28
    if-nez v1, :cond_0

    .line 29
    .line 30
    invoke-virtual {v0}, Ljava/lang/Object;->wait()V

    .line 31
    .line 32
    .line 33
    goto :goto_0

    .line 34
    :cond_0
    iget-object p0, p0, Ladys;->n:Ljava/lang/Throwable;
    :try_end_0
    .catch Ljava/lang/InterruptedException; {:try_start_0 .. :try_end_0} :catch_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 35
    .line 36
    if-nez p0, :cond_2

    .line 37
    .line 38
    :try_start_1
    monitor-exit v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 39
    :cond_1
    return-void

    .line 40
    :cond_2
    :try_start_2
    invoke-static {p0}, Ladyy;->a(Ljava/lang/Throwable;)Ljava/io/IOException;

    .line 41
    .line 42
    .line 43
    move-result-object p0

    .line 44
    throw p0
    :try_end_2
    .catch Ljava/lang/InterruptedException; {:try_start_2 .. :try_end_2} :catch_0
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 45
    :catch_0
    :try_start_3
    invoke-static {}, Ljava/lang/Thread;->currentThread()Ljava/lang/Thread;

    .line 46
    .line 47
    .line 48
    move-result-object p0

    .line 49
    invoke-virtual {p0}, Ljava/lang/Thread;->interrupt()V

    .line 50
    .line 51
    .line 52
    new-instance p0, Ljava/io/InterruptedIOException;

    .line 53
    .line 54
    invoke-direct {p0}, Ljava/io/InterruptedIOException;-><init>()V

    .line 55
    .line 56
    .line 57
    throw p0

    .line 58
    :goto_1
    monitor-exit v0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 59
    throw p0

    .line 60
    :catchall_0
    move-exception p0

    .line 61
    goto :goto_1
.end method

.method public final disconnect()V
    .locals 1

    .line 1
    iget-object v0, p0, Ladys;->e:Ladrz;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v0, p0, Ladys;->b:Ladyr;

    .line 6
    .line 7
    invoke-virtual {v0}, Ladyr;->b()V

    .line 8
    .line 9
    .line 10
    iget-object p0, p0, Ladys;->e:Ladrz;

    .line 11
    .line 12
    invoke-interface {p0}, Ladrz;->a()V

    .line 13
    .line 14
    .line 15
    :cond_0
    return-void
.end method

.method public final getConnectTimeout()I
    .locals 0

    .line 1
    iget-object p0, p0, Ladys;->a:Ladsw;

    .line 2
    .line 3
    iget p0, p0, Ladsw;->w:I

    .line 4
    .line 5
    return p0
.end method

.method public final getErrorStream()Ljava/io/InputStream;
    .locals 6

    .line 1
    const/4 v0, 0x1

    .line 2
    const/4 v1, 0x0

    .line 3
    :try_start_0
    invoke-direct {p0, v0}, Ladys;->f(Z)Ladtd;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    sget v0, Ladyy;->e:I

    .line 8
    .line 9
    iget-object v0, p0, Ladtd;->a:Ladsz;

    .line 10
    .line 11
    iget-object v0, v0, Ladsz;->b:Ljava/lang/String;

    .line 12
    .line 13
    const-string v2, "HEAD"

    .line 14
    .line 15
    invoke-virtual {v0, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 16
    .line 17
    .line 18
    move-result v0

    .line 19
    if-nez v0, :cond_4

    .line 20
    .line 21
    iget v0, p0, Ladtd;->d:I

    .line 22
    .line 23
    const/16 v2, 0x64

    .line 24
    .line 25
    if-lt v0, v2, :cond_0

    .line 26
    .line 27
    const/16 v2, 0xc8

    .line 28
    .line 29
    if-lt v0, v2, :cond_1

    .line 30
    .line 31
    :cond_0
    const/16 v2, 0xcc

    .line 32
    .line 33
    if-eq v0, v2, :cond_1

    .line 34
    .line 35
    const/16 v2, 0x130

    .line 36
    .line 37
    if-ne v0, v2, :cond_3

    .line 38
    .line 39
    :cond_1
    iget-object v0, p0, Ladtd;->f:Ladsq;

    .line 40
    .line 41
    const-string v2, "Content-Length"

    .line 42
    .line 43
    invoke-virtual {v0, v2}, Ladsq;->b(Ljava/lang/String;)Ljava/lang/String;

    .line 44
    .line 45
    .line 46
    move-result-object v0
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_1

    .line 47
    const-wide/16 v2, -0x1

    .line 48
    .line 49
    if-eqz v0, :cond_2

    .line 50
    .line 51
    :try_start_1
    invoke-static {v0}, Ljava/lang/Long;->parseLong(Ljava/lang/String;)J

    .line 52
    .line 53
    .line 54
    move-result-wide v4
    :try_end_1
    .catch Ljava/lang/NumberFormatException; {:try_start_1 .. :try_end_1} :catch_0
    .catch Ljava/io/IOException; {:try_start_1 .. :try_end_1} :catch_1

    .line 55
    goto :goto_0

    .line 56
    :catch_0
    :cond_2
    move-wide v4, v2

    .line 57
    :goto_0
    cmp-long v0, v4, v2

    .line 58
    .line 59
    if-nez v0, :cond_3

    .line 60
    .line 61
    :try_start_2
    const-string v0, "chunked"

    .line 62
    .line 63
    const-string v2, "Transfer-Encoding"

    .line 64
    .line 65
    invoke-virtual {p0, v2}, Ladtd;->b(Ljava/lang/String;)Ljava/lang/String;

    .line 66
    .line 67
    .line 68
    move-result-object v2

    .line 69
    invoke-virtual {v0, v2}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z

    .line 70
    .line 71
    .line 72
    move-result v0

    .line 73
    if-eqz v0, :cond_4

    .line 74
    .line 75
    :cond_3
    iget v0, p0, Ladtd;->d:I

    .line 76
    .line 77
    const/16 v2, 0x190

    .line 78
    .line 79
    if-lt v0, v2, :cond_4

    .line 80
    .line 81
    iget-object p0, p0, Ladtd;->g:Ladtf;

    .line 82
    .line 83
    invoke-virtual {p0}, Ladtf;->d()Ljava/io/InputStream;

    .line 84
    .line 85
    .line 86
    move-result-object v1
    :try_end_2
    .catch Ljava/io/IOException; {:try_start_2 .. :try_end_2} :catch_1

    .line 87
    :catch_1
    :cond_4
    return-object v1
.end method

.method public final getHeaderField(I)Ljava/lang/String;
    .locals 2

    const/4 v0, 0x0

    .line 24
    :try_start_0
    invoke-virtual {p0}, Ladys;->c()Ladsq;

    move-result-object p0

    if-ltz p1, :cond_0

    .line 25
    invoke-virtual {p0}, Ladsq;->a()I

    move-result v1

    if-ge p1, v1, :cond_0

    .line 26
    invoke-static {p0, p1}, Ladcl;->D(Ladsq;I)Ljava/lang/String;

    move-result-object v0
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    :catch_0
    :cond_0
    return-object v0
.end method

.method public final getHeaderField(Ljava/lang/String;)Ljava/lang/String;
    .locals 0

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    const/4 p1, 0x1

    .line 4
    :try_start_0
    invoke-direct {p0, p1}, Ladys;->f(Z)Ladtd;

    .line 5
    .line 6
    .line 7
    move-result-object p0

    .line 8
    invoke-static {p0}, Ladyy;->b(Ladtd;)Ljava/lang/String;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    invoke-virtual {p0}, Ladys;->c()Ladsq;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    invoke-virtual {p0, p1}, Ladsq;->b(Ljava/lang/String;)Ljava/lang/String;

    .line 18
    .line 19
    .line 20
    move-result-object p0
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 21
    goto :goto_0

    .line 22
    :catch_0
    const/4 p0, 0x0

    .line 23
    :goto_0
    return-object p0
.end method

.method public final getHeaderFieldKey(I)Ljava/lang/String;
    .locals 2

    .line 1
    const/4 v0, 0x0

    .line 2
    :try_start_0
    invoke-virtual {p0}, Ladys;->c()Ladsq;

    .line 3
    .line 4
    .line 5
    move-result-object p0

    .line 6
    if-ltz p1, :cond_0

    .line 7
    .line 8
    invoke-virtual {p0}, Ladsq;->a()I

    .line 9
    .line 10
    .line 11
    move-result v1

    .line 12
    if-ge p1, v1, :cond_0

    .line 13
    .line 14
    invoke-static {p0, p1}, Ladcl;->C(Ladsq;I)Ljava/lang/String;

    .line 15
    .line 16
    .line 17
    move-result-object v0
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 18
    :catch_0
    :cond_0
    return-object v0
.end method

.method public final getHeaderFields()Ljava/util/Map;
    .locals 2

    .line 1
    :try_start_0
    invoke-virtual {p0}, Ladys;->c()Ladsq;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const/4 v1, 0x1

    .line 6
    invoke-direct {p0, v1}, Ladys;->f(Z)Ladtd;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    invoke-static {p0}, Ladyy;->b(Ladtd;)Ljava/lang/String;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    invoke-static {v0, p0}, Ladyy;->e(Ladsq;Ljava/lang/String;)Ljava/util/Map;

    .line 15
    .line 16
    .line 17
    move-result-object p0
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 18
    goto :goto_0

    .line 19
    :catch_0
    sget-object p0, Ljava/util/Collections;->EMPTY_MAP:Ljava/util/Map;

    .line 20
    .line 21
    :goto_0
    return-object p0
.end method

.method public final getInputStream()Ljava/io/InputStream;
    .locals 3

    .line 1
    iget-boolean v0, p0, Ladys;->doInput:Z

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    const/4 v0, 0x0

    .line 6
    invoke-direct {p0, v0}, Ladys;->f(Z)Ladtd;

    .line 7
    .line 8
    .line 9
    move-result-object v0

    .line 10
    iget v1, v0, Ladtd;->d:I

    .line 11
    .line 12
    const/16 v2, 0x190

    .line 13
    .line 14
    if-ge v1, v2, :cond_0

    .line 15
    .line 16
    iget-object p0, v0, Ladtd;->g:Ladtf;

    .line 17
    .line 18
    invoke-virtual {p0}, Ladtf;->d()Ljava/io/InputStream;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    return-object p0

    .line 23
    :cond_0
    new-instance v0, Ljava/io/FileNotFoundException;

    .line 24
    .line 25
    iget-object p0, p0, Ladys;->url:Ljava/net/URL;

    .line 26
    .line 27
    invoke-virtual {p0}, Ljava/net/URL;->toString()Ljava/lang/String;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    invoke-direct {v0, p0}, Ljava/io/FileNotFoundException;-><init>(Ljava/lang/String;)V

    .line 32
    .line 33
    .line 34
    throw v0

    .line 35
    :cond_1
    new-instance p0, Ljava/net/ProtocolException;

    .line 36
    .line 37
    const-string v0, "This protocol does not support input"

    .line 38
    .line 39
    invoke-direct {p0, v0}, Ljava/net/ProtocolException;-><init>(Ljava/lang/String;)V

    .line 40
    .line 41
    .line 42
    throw p0
.end method

.method public final getInstanceFollowRedirects()Z
    .locals 0

    .line 1
    iget-object p0, p0, Ladys;->a:Ladsw;

    .line 2
    .line 3
    iget-boolean p0, p0, Ladsw;->h:Z

    .line 4
    .line 5
    return p0
.end method

.method public final getOutputStream()Ljava/io/OutputStream;
    .locals 2

    .line 1
    invoke-direct {p0}, Ladys;->e()Ladrz;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    check-cast v0, Laduv;

    .line 6
    .line 7
    iget-object v0, v0, Laduv;->b:Ladsz;

    .line 8
    .line 9
    iget-object v0, v0, Ladsz;->d:Ladtb;

    .line 10
    .line 11
    if-eqz v0, :cond_2

    .line 12
    .line 13
    instance-of v1, v0, Ladyv;

    .line 14
    .line 15
    if-eqz v1, :cond_0

    .line 16
    .line 17
    invoke-virtual {p0}, Ladys;->connect()V

    .line 18
    .line 19
    .line 20
    iget-object p0, p0, Ladys;->b:Ladyr;

    .line 21
    .line 22
    invoke-virtual {p0}, Ladyr;->b()V

    .line 23
    .line 24
    .line 25
    :cond_0
    check-cast v0, Ladyu;

    .line 26
    .line 27
    iget-boolean p0, v0, Ladyu;->f:Z

    .line 28
    .line 29
    if-nez p0, :cond_1

    .line 30
    .line 31
    iget-object p0, v0, Ladyu;->e:Ljava/io/OutputStream;

    .line 32
    .line 33
    return-object p0

    .line 34
    :cond_1
    new-instance p0, Ljava/net/ProtocolException;

    .line 35
    .line 36
    const-string v0, "cannot write request body after response has been read"

    .line 37
    .line 38
    invoke-direct {p0, v0}, Ljava/net/ProtocolException;-><init>(Ljava/lang/String;)V

    .line 39
    .line 40
    .line 41
    throw p0

    .line 42
    :cond_2
    new-instance v0, Ljava/net/ProtocolException;

    .line 43
    .line 44
    iget-object p0, p0, Ladys;->method:Ljava/lang/String;

    .line 45
    .line 46
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 47
    .line 48
    .line 49
    move-result-object p0

    .line 50
    const-string v1, "method does not support a request body: "

    .line 51
    .line 52
    invoke-virtual {v1, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 53
    .line 54
    .line 55
    move-result-object p0

    .line 56
    invoke-direct {v0, p0}, Ljava/net/ProtocolException;-><init>(Ljava/lang/String;)V

    .line 57
    .line 58
    .line 59
    throw v0
.end method

.method public final getPermission()Ljava/security/Permission;
    .locals 4

    .line 1
    invoke-virtual {p0}, Ladys;->getURL()Ljava/net/URL;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {v0}, Ljava/net/URL;->getHost()Ljava/lang/String;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    invoke-virtual {v0}, Ljava/net/URL;->getPort()I

    .line 10
    .line 11
    .line 12
    move-result v2

    .line 13
    const/4 v3, -0x1

    .line 14
    if-eq v2, v3, :cond_0

    .line 15
    .line 16
    invoke-virtual {v0}, Ljava/net/URL;->getPort()I

    .line 17
    .line 18
    .line 19
    move-result v0

    .line 20
    goto :goto_0

    .line 21
    :cond_0
    invoke-virtual {v0}, Ljava/net/URL;->getProtocol()Ljava/lang/String;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    invoke-static {v0}, Laeib;->g(Ljava/lang/String;)I

    .line 26
    .line 27
    .line 28
    move-result v0

    .line 29
    :goto_0
    invoke-virtual {p0}, Ladys;->usingProxy()Z

    .line 30
    .line 31
    .line 32
    move-result v2

    .line 33
    if-eqz v2, :cond_1

    .line 34
    .line 35
    iget-object p0, p0, Ladys;->a:Ladsw;

    .line 36
    .line 37
    iget-object p0, p0, Ladsw;->l:Ljava/net/Proxy;

    .line 38
    .line 39
    invoke-virtual {p0}, Ljava/net/Proxy;->address()Ljava/net/SocketAddress;

    .line 40
    .line 41
    .line 42
    move-result-object p0

    .line 43
    check-cast p0, Ljava/net/InetSocketAddress;

    .line 44
    .line 45
    invoke-virtual {p0}, Ljava/net/InetSocketAddress;->getHostName()Ljava/lang/String;

    .line 46
    .line 47
    .line 48
    move-result-object v1

    .line 49
    invoke-virtual {p0}, Ljava/net/InetSocketAddress;->getPort()I

    .line 50
    .line 51
    .line 52
    move-result v0

    .line 53
    :cond_1
    new-instance p0, Ljava/net/SocketPermission;

    .line 54
    .line 55
    new-instance v2, Ljava/lang/StringBuilder;

    .line 56
    .line 57
    invoke-direct {v2}, Ljava/lang/StringBuilder;-><init>()V

    .line 58
    .line 59
    .line 60
    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 61
    .line 62
    .line 63
    const/16 v1, 0x3a

    .line 64
    .line 65
    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 66
    .line 67
    .line 68
    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 69
    .line 70
    .line 71
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 72
    .line 73
    .line 74
    move-result-object v0

    .line 75
    const-string v1, "connect, resolve"

    .line 76
    .line 77
    invoke-direct {p0, v0, v1}, Ljava/net/SocketPermission;-><init>(Ljava/lang/String;Ljava/lang/String;)V

    .line 78
    .line 79
    .line 80
    return-object p0
.end method

.method public final getReadTimeout()I
    .locals 0

    .line 1
    iget-object p0, p0, Ladys;->a:Ladsw;

    .line 2
    .line 3
    iget p0, p0, Ladsw;->x:I

    .line 4
    .line 5
    return p0
.end method

.method public final getRequestProperties()Ljava/util/Map;
    .locals 1

    .line 1
    iget-boolean v0, p0, Ladys;->connected:Z

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    iget-object p0, p0, Ladys;->l:Lzxb;

    .line 6
    .line 7
    invoke-static {p0}, Ladcl;->I(Lzxb;)Ladsq;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    const/4 v0, 0x0

    .line 12
    invoke-static {p0, v0}, Ladyy;->e(Ladsq;Ljava/lang/String;)Ljava/util/Map;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    return-object p0

    .line 17
    :cond_0
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 18
    .line 19
    const-string v0, "Cannot access request header fields after connection is set"

    .line 20
    .line 21
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 22
    .line 23
    .line 24
    throw p0
.end method

.method public final getRequestProperty(Ljava/lang/String;)Ljava/lang/String;
    .locals 0

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    const/4 p0, 0x0

    .line 4
    goto :goto_0

    .line 5
    :cond_0
    iget-object p0, p0, Ladys;->l:Lzxb;

    .line 6
    .line 7
    invoke-virtual {p0, p1}, Lzxb;->H(Ljava/lang/String;)Ljava/lang/String;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    :goto_0
    return-object p0
.end method

.method public final getResponseCode()I
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    invoke-direct {p0, v0}, Ladys;->f(Z)Ladtd;

    .line 3
    .line 4
    .line 5
    move-result-object p0

    .line 6
    iget p0, p0, Ladtd;->d:I

    .line 7
    .line 8
    return p0
.end method

.method public final getResponseMessage()Ljava/lang/String;
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    invoke-direct {p0, v0}, Ladys;->f(Z)Ladtd;

    .line 3
    .line 4
    .line 5
    move-result-object p0

    .line 6
    iget-object p0, p0, Ladtd;->c:Ljava/lang/String;

    .line 7
    .line 8
    return-object p0
.end method

.method public final setConnectTimeout(I)V
    .locals 4

    .line 1
    iget-object v0, p0, Ladys;->a:Ladsw;

    .line 2
    .line 3
    new-instance v1, Ladsv;

    .line 4
    .line 5
    invoke-direct {v1, v0}, Ladsv;-><init>(Ladsw;)V

    .line 6
    .line 7
    .line 8
    int-to-long v2, p1

    .line 9
    sget-object p1, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 10
    .line 11
    invoke-virtual {v1, v2, v3, p1}, Ladsv;->a(JLjava/util/concurrent/TimeUnit;)V

    .line 12
    .line 13
    .line 14
    new-instance p1, Ladsw;

    .line 15
    .line 16
    invoke-direct {p1, v1}, Ladsw;-><init>(Ladsv;)V

    .line 17
    .line 18
    .line 19
    iput-object p1, p0, Ladys;->a:Ladsw;

    .line 20
    .line 21
    return-void
.end method

.method public final setFixedLengthStreamingMode(I)V
    .locals 2

    int-to-long v0, p1

    .line 52
    invoke-virtual {p0, v0, v1}, Ladys;->setFixedLengthStreamingMode(J)V

    return-void
.end method

.method public final setFixedLengthStreamingMode(J)V
    .locals 2

    .line 1
    iget-boolean v0, p0, Ljava/net/HttpURLConnection;->connected:Z

    .line 2
    .line 3
    if-nez v0, :cond_2

    .line 4
    .line 5
    iget v0, p0, Ladys;->chunkLength:I

    .line 6
    .line 7
    if-gtz v0, :cond_1

    .line 8
    .line 9
    const-wide/16 v0, 0x0

    .line 10
    .line 11
    cmp-long v0, p1, v0

    .line 12
    .line 13
    if-ltz v0, :cond_0

    .line 14
    .line 15
    iput-wide p1, p0, Ladys;->f:J

    .line 16
    .line 17
    const-wide/32 v0, 0x7fffffff

    .line 18
    .line 19
    .line 20
    invoke-static {p1, p2, v0, v1}, Ljava/lang/Math;->min(JJ)J

    .line 21
    .line 22
    .line 23
    move-result-wide p1

    .line 24
    long-to-int p1, p1

    .line 25
    iput p1, p0, Ljava/net/HttpURLConnection;->fixedContentLength:I

    .line 26
    .line 27
    return-void

    .line 28
    :cond_0
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 29
    .line 30
    const-string p1, "contentLength < 0"

    .line 31
    .line 32
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 33
    .line 34
    .line 35
    throw p0

    .line 36
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 37
    .line 38
    const-string p1, "Already in chunked mode"

    .line 39
    .line 40
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 41
    .line 42
    .line 43
    throw p0

    .line 44
    :cond_2
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 45
    .line 46
    const-string p1, "Already connected"

    .line 47
    .line 48
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 49
    .line 50
    .line 51
    throw p0
.end method

.method public final setIfModifiedSince(J)V
    .locals 3

    .line 1
    invoke-super {p0, p1, p2}, Ljava/net/HttpURLConnection;->setIfModifiedSince(J)V

    .line 2
    .line 3
    .line 4
    iget-wide p1, p0, Ladys;->ifModifiedSince:J

    .line 5
    .line 6
    const-wide/16 v0, 0x0

    .line 7
    .line 8
    cmp-long p1, p1, v0

    .line 9
    .line 10
    iget-object p2, p0, Ladys;->l:Lzxb;

    .line 11
    .line 12
    const-string v0, "If-Modified-Since"

    .line 13
    .line 14
    if-eqz p1, :cond_0

    .line 15
    .line 16
    new-instance p1, Ljava/util/Date;

    .line 17
    .line 18
    iget-wide v1, p0, Ladys;->ifModifiedSince:J

    .line 19
    .line 20
    invoke-direct {p1, v1, v2}, Ljava/util/Date;-><init>(J)V

    .line 21
    .line 22
    .line 23
    sget-object p0, Ladyy;->c:Ljava/lang/ThreadLocal;

    .line 24
    .line 25
    invoke-virtual {p0}, Ljava/lang/ThreadLocal;->get()Ljava/lang/Object;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    check-cast p0, Ljava/text/DateFormat;

    .line 30
    .line 31
    invoke-virtual {p0, p1}, Ljava/text/DateFormat;->format(Ljava/util/Date;)Ljava/lang/String;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    invoke-virtual {p2, v0, p0}, Lzxb;->K(Ljava/lang/String;Ljava/lang/String;)V

    .line 36
    .line 37
    .line 38
    goto :goto_0

    .line 39
    :cond_0
    invoke-virtual {p2, v0}, Lzxb;->M(Ljava/lang/String;)V

    .line 40
    .line 41
    .line 42
    :goto_0
    return-void
.end method

.method public final setInstanceFollowRedirects(Z)V
    .locals 2

    .line 1
    iget-object v0, p0, Ladys;->a:Ladsw;

    .line 2
    .line 3
    new-instance v1, Ladsv;

    .line 4
    .line 5
    invoke-direct {v1, v0}, Ladsv;-><init>(Ladsw;)V

    .line 6
    .line 7
    .line 8
    iput-boolean p1, v1, Ladsv;->f:Z

    .line 9
    .line 10
    new-instance p1, Ladsw;

    .line 11
    .line 12
    invoke-direct {p1, v1}, Ladsw;-><init>(Ladsv;)V

    .line 13
    .line 14
    .line 15
    iput-object p1, p0, Ladys;->a:Ladsw;

    .line 16
    .line 17
    return-void
.end method

.method public final setReadTimeout(I)V
    .locals 4

    .line 1
    iget-object v0, p0, Ladys;->a:Ladsw;

    .line 2
    .line 3
    new-instance v1, Ladsv;

    .line 4
    .line 5
    invoke-direct {v1, v0}, Ladsv;-><init>(Ladsw;)V

    .line 6
    .line 7
    .line 8
    int-to-long v2, p1

    .line 9
    sget-object p1, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 10
    .line 11
    invoke-virtual {v1, v2, v3, p1}, Ladsv;->b(JLjava/util/concurrent/TimeUnit;)V

    .line 12
    .line 13
    .line 14
    new-instance p1, Ladsw;

    .line 15
    .line 16
    invoke-direct {p1, v1}, Ladsw;-><init>(Ladsv;)V

    .line 17
    .line 18
    .line 19
    iput-object p1, p0, Ladys;->a:Ladsw;

    .line 20
    .line 21
    return-void
.end method

.method public final setRequestMethod(Ljava/lang/String;)V
    .locals 3

    .line 1
    sget-object v0, Ladyy;->a:Ljava/util/Set;

    .line 2
    .line 3
    invoke-interface {v0, p1}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    iput-object p1, p0, Ladys;->method:Ljava/lang/String;

    .line 10
    .line 11
    return-void

    .line 12
    :cond_0
    new-instance p0, Ljava/net/ProtocolException;

    .line 13
    .line 14
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 15
    .line 16
    .line 17
    move-result-object v0

    .line 18
    new-instance v1, Ljava/lang/StringBuilder;

    .line 19
    .line 20
    const-string v2, "Expected one of "

    .line 21
    .line 22
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 23
    .line 24
    .line 25
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 26
    .line 27
    .line 28
    const-string v0, " but was "

    .line 29
    .line 30
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 31
    .line 32
    .line 33
    invoke-virtual {v1, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 34
    .line 35
    .line 36
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 37
    .line 38
    .line 39
    move-result-object p1

    .line 40
    invoke-direct {p0, p1}, Ljava/net/ProtocolException;-><init>(Ljava/lang/String;)V

    .line 41
    .line 42
    .line 43
    throw p0
.end method

.method public final setRequestProperty(Ljava/lang/String;Ljava/lang/String;)V
    .locals 1

    .line 1
    iget-boolean v0, p0, Ladys;->connected:Z

    .line 2
    .line 3
    if-nez v0, :cond_2

    .line 4
    .line 5
    if-eqz p1, :cond_1

    .line 6
    .line 7
    if-eqz p2, :cond_0

    .line 8
    .line 9
    iget-object p0, p0, Ladys;->l:Lzxb;

    .line 10
    .line 11
    invoke-virtual {p0, p1, p2}, Lzxb;->K(Ljava/lang/String;Ljava/lang/String;)V

    .line 12
    .line 13
    .line 14
    :cond_0
    return-void

    .line 15
    :cond_1
    new-instance p0, Ljava/lang/NullPointerException;

    .line 16
    .line 17
    const-string p1, "field == null"

    .line 18
    .line 19
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 20
    .line 21
    .line 22
    throw p0

    .line 23
    :cond_2
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 24
    .line 25
    const-string p1, "Cannot set request property after connection is made"

    .line 26
    .line 27
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 28
    .line 29
    .line 30
    throw p0
.end method

.method public final usingProxy()Z
    .locals 2

    .line 1
    iget-object v0, p0, Ladys;->j:Ljava/net/Proxy;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    if-nez v0, :cond_1

    .line 5
    .line 6
    iget-object p0, p0, Ladys;->a:Ladsw;

    .line 7
    .line 8
    iget-object p0, p0, Ladsw;->l:Ljava/net/Proxy;

    .line 9
    .line 10
    if-eqz p0, :cond_0

    .line 11
    .line 12
    invoke-virtual {p0}, Ljava/net/Proxy;->type()Ljava/net/Proxy$Type;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    sget-object v0, Ljava/net/Proxy$Type;->DIRECT:Ljava/net/Proxy$Type;

    .line 17
    .line 18
    if-ne p0, v0, :cond_1

    .line 19
    .line 20
    :cond_0
    const/4 v1, 0x0

    .line 21
    :cond_1
    return v1
.end method
