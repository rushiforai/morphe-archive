.class public final Lacll;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/io/Closeable;
.implements Lachr;


# instance fields
.field public a:Lacli;

.field public b:I

.field public c:Labzs;

.field public d:Lachm;

.field public e:J

.field public f:Z

.field public volatile g:Z

.field private final h:Lacoc;

.field private final i:Lacoj;

.field private j:I

.field private k:Z

.field private l:Lachm;

.field private m:Z

.field private n:I

.field private o:I

.field private p:I


# direct methods
.method public constructor <init>(Lacli;Labzs;ILacoc;Lacoj;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x1

    .line 5
    iput v0, p0, Lacll;->p:I

    .line 6
    .line 7
    const/4 v0, 0x5

    .line 8
    iput v0, p0, Lacll;->j:I

    .line 9
    .line 10
    new-instance v0, Lachm;

    .line 11
    .line 12
    invoke-direct {v0}, Lachm;-><init>()V

    .line 13
    .line 14
    .line 15
    iput-object v0, p0, Lacll;->d:Lachm;

    .line 16
    .line 17
    const/4 v0, 0x0

    .line 18
    iput-boolean v0, p0, Lacll;->m:Z

    .line 19
    .line 20
    const/4 v1, -0x1

    .line 21
    iput v1, p0, Lacll;->n:I

    .line 22
    .line 23
    iput-boolean v0, p0, Lacll;->f:Z

    .line 24
    .line 25
    iput-boolean v0, p0, Lacll;->g:Z

    .line 26
    .line 27
    iput-object p1, p0, Lacll;->a:Lacli;

    .line 28
    .line 29
    iput-object p2, p0, Lacll;->c:Labzs;

    .line 30
    .line 31
    iput p3, p0, Lacll;->b:I

    .line 32
    .line 33
    iput-object p4, p0, Lacll;->h:Lacoc;

    .line 34
    .line 35
    iput-object p5, p0, Lacll;->i:Lacoj;

    .line 36
    .line 37
    return-void
.end method


# virtual methods
.method public final a()V
    .locals 9

    .line 1
    iget-boolean v0, p0, Lacll;->m:Z

    .line 2
    .line 3
    if-nez v0, :cond_4

    .line 4
    .line 5
    const/4 v0, 0x1

    .line 6
    iput-boolean v0, p0, Lacll;->m:Z

    .line 7
    .line 8
    :goto_0
    const/4 v1, 0x0

    .line 9
    :try_start_0
    iget-wide v2, p0, Lacll;->e:J
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_2

    .line 10
    .line 11
    const-wide/16 v4, 0x0

    .line 12
    .line 13
    cmp-long v2, v2, v4

    .line 14
    .line 15
    if-lez v2, :cond_2

    .line 16
    .line 17
    const/4 v2, 0x2

    .line 18
    :try_start_1
    iget v3, p0, Lacll;->j:I

    .line 19
    .line 20
    if-lez v3, :cond_0

    .line 21
    .line 22
    iget-object v3, p0, Lacll;->d:Lachm;

    .line 23
    .line 24
    iget v3, v3, Lachm;->a:I

    .line 25
    .line 26
    if-eqz v3, :cond_2

    .line 27
    .line 28
    :cond_0
    iget-object v3, p0, Lacll;->l:Lachm;

    .line 29
    .line 30
    if-nez v3, :cond_1

    .line 31
    .line 32
    new-instance v3, Lachm;

    .line 33
    .line 34
    invoke-direct {v3}, Lachm;-><init>()V

    .line 35
    .line 36
    .line 37
    iput-object v3, p0, Lacll;->l:Lachm;
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 38
    .line 39
    :cond_1
    move v3, v1

    .line 40
    :goto_1
    :try_start_2
    iget v4, p0, Lacll;->j:I

    .line 41
    .line 42
    iget-object v5, p0, Lacll;->l:Lachm;

    .line 43
    .line 44
    iget v5, v5, Lachm;->a:I

    .line 45
    .line 46
    sub-int/2addr v4, v5

    .line 47
    if-lez v4, :cond_6

    .line 48
    .line 49
    iget-object v5, p0, Lacll;->d:Lachm;

    .line 50
    .line 51
    iget v5, v5, Lachm;->a:I
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 52
    .line 53
    if-nez v5, :cond_5

    .line 54
    .line 55
    if-lez v3, :cond_2

    .line 56
    .line 57
    :try_start_3
    iget-object v0, p0, Lacll;->a:Lacli;

    .line 58
    .line 59
    invoke-interface {v0, v3}, Lacli;->a(I)V

    .line 60
    .line 61
    .line 62
    iget v0, p0, Lacll;->p:I

    .line 63
    .line 64
    if-ne v0, v2, :cond_2

    .line 65
    .line 66
    iget-object v0, p0, Lacll;->h:Lacoc;

    .line 67
    .line 68
    int-to-long v4, v3

    .line 69
    invoke-virtual {v0, v4, v5}, Lacoc;->b(J)V

    .line 70
    .line 71
    .line 72
    iget v0, p0, Lacll;->o:I

    .line 73
    .line 74
    add-int/2addr v0, v3

    .line 75
    iput v0, p0, Lacll;->o:I

    .line 76
    .line 77
    :cond_2
    iget-boolean v0, p0, Lacll;->f:Z

    .line 78
    .line 79
    if-eqz v0, :cond_3

    .line 80
    .line 81
    invoke-virtual {p0}, Lacll;->c()Z

    .line 82
    .line 83
    .line 84
    move-result v0

    .line 85
    if-eqz v0, :cond_3

    .line 86
    .line 87
    invoke-virtual {p0}, Lacll;->close()V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_2

    .line 88
    .line 89
    .line 90
    :cond_3
    iput-boolean v1, p0, Lacll;->m:Z

    .line 91
    .line 92
    :cond_4
    return-void

    .line 93
    :cond_5
    :try_start_4
    invoke-static {v4, v5}, Ljava/lang/Math;->min(II)I

    .line 94
    .line 95
    .line 96
    move-result v4

    .line 97
    add-int/2addr v3, v4

    .line 98
    iget-object v5, p0, Lacll;->l:Lachm;

    .line 99
    .line 100
    iget-object v6, p0, Lacll;->d:Lachm;

    .line 101
    .line 102
    invoke-virtual {v6, v4}, Lachm;->g(I)Lacmj;

    .line 103
    .line 104
    .line 105
    move-result-object v4

    .line 106
    invoke-virtual {v5, v4}, Lachm;->h(Lacmj;)V
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    .line 107
    .line 108
    .line 109
    goto :goto_1

    .line 110
    :cond_6
    if-lez v3, :cond_7

    .line 111
    .line 112
    :try_start_5
    iget-object v4, p0, Lacll;->a:Lacli;

    .line 113
    .line 114
    invoke-interface {v4, v3}, Lacli;->a(I)V

    .line 115
    .line 116
    .line 117
    iget v4, p0, Lacll;->p:I

    .line 118
    .line 119
    if-ne v4, v2, :cond_7

    .line 120
    .line 121
    iget-object v4, p0, Lacll;->h:Lacoc;

    .line 122
    .line 123
    int-to-long v5, v3

    .line 124
    invoke-virtual {v4, v5, v6}, Lacoc;->b(J)V

    .line 125
    .line 126
    .line 127
    iget v4, p0, Lacll;->o:I

    .line 128
    .line 129
    add-int/2addr v4, v3

    .line 130
    iput v4, p0, Lacll;->o:I

    .line 131
    .line 132
    :cond_7
    iget v3, p0, Lacll;->p:I

    .line 133
    .line 134
    add-int/lit8 v4, v3, -0x1

    .line 135
    .line 136
    const/4 v5, 0x0

    .line 137
    if-eqz v3, :cond_10

    .line 138
    .line 139
    if-eqz v4, :cond_c

    .line 140
    .line 141
    if-eq v4, v0, :cond_9

    .line 142
    .line 143
    new-instance v2, Ljava/lang/AssertionError;

    .line 144
    .line 145
    if-eq v3, v0, :cond_8

    .line 146
    .line 147
    const-string v0, "BODY"

    .line 148
    .line 149
    goto :goto_2

    .line 150
    :cond_8
    const-string v0, "HEADER"

    .line 151
    .line 152
    :goto_2
    const-string v3, "Invalid state: "

    .line 153
    .line 154
    invoke-static {v0, v3}, La;->cn(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 155
    .line 156
    .line 157
    move-result-object v0

    .line 158
    invoke-direct {v2, v0}, Ljava/lang/AssertionError;-><init>(Ljava/lang/Object;)V

    .line 159
    .line 160
    .line 161
    throw v2

    .line 162
    :cond_9
    iget-object v2, p0, Lacll;->h:Lacoc;

    .line 163
    .line 164
    invoke-static {v2}, Lacoc;->g(Lacoc;)V

    .line 165
    .line 166
    .line 167
    iput v1, p0, Lacll;->o:I

    .line 168
    .line 169
    iget-boolean v3, p0, Lacll;->k:Z

    .line 170
    .line 171
    if-eqz v3, :cond_b

    .line 172
    .line 173
    iget-object v3, p0, Lacll;->c:Labzs;

    .line 174
    .line 175
    sget-object v4, Labzg;->a:Labzh;

    .line 176
    .line 177
    if-eq v3, v4, :cond_a

    .line 178
    .line 179
    new-instance v3, Laclh;

    .line 180
    .line 181
    iget-object v4, p0, Lacll;->l:Lachm;

    .line 182
    .line 183
    sget-object v6, Lacmn;->a:Lacmj;

    .line 184
    .line 185
    new-instance v6, Lacmk;

    .line 186
    .line 187
    invoke-direct {v6, v4}, Lacmk;-><init>(Lacmj;)V

    .line 188
    .line 189
    .line 190
    iget v4, p0, Lacll;->b:I

    .line 191
    .line 192
    iget-object v7, p0, Lacll;->c:Labzs;

    .line 193
    .line 194
    invoke-direct {v3, v6, v4, v2, v7}, Laclh;-><init>(Ljava/io/InputStream;ILacoc;Labzs;)V

    .line 195
    .line 196
    .line 197
    goto :goto_3

    .line 198
    :cond_a
    sget-object v0, Lacdg;->k:Lacdg;

    .line 199
    .line 200
    const-string v2, "Can\'t decode compressed gRPC message as compression not configured"

    .line 201
    .line 202
    invoke-virtual {v0, v2}, Lacdg;->e(Ljava/lang/String;)Lacdg;

    .line 203
    .line 204
    .line 205
    move-result-object v0

    .line 206
    new-instance v2, Lacdj;

    .line 207
    .line 208
    invoke-direct {v2, v0, v5}, Lacdj;-><init>(Lacdg;Lacca;)V

    .line 209
    .line 210
    .line 211
    throw v2

    .line 212
    :cond_b
    iget-object v3, p0, Lacll;->l:Lachm;

    .line 213
    .line 214
    iget v3, v3, Lachm;->a:I

    .line 215
    .line 216
    invoke-static {v2}, Lacoc;->g(Lacoc;)V

    .line 217
    .line 218
    .line 219
    iget-object v2, p0, Lacll;->l:Lachm;

    .line 220
    .line 221
    sget-object v3, Lacmn;->a:Lacmj;

    .line 222
    .line 223
    new-instance v3, Lacmk;

    .line 224
    .line 225
    invoke-direct {v3, v2}, Lacmk;-><init>(Lacmj;)V

    .line 226
    .line 227
    .line 228
    :goto_3
    iput-object v5, p0, Lacll;->l:Lachm;

    .line 229
    .line 230
    iget-object v2, p0, Lacll;->a:Lacli;

    .line 231
    .line 232
    new-instance v4, Laclj;

    .line 233
    .line 234
    invoke-direct {v4, v3}, Laclj;-><init>(Ljava/io/InputStream;)V

    .line 235
    .line 236
    .line 237
    invoke-interface {v2, v4}, Lacli;->g(Lacoe;)V

    .line 238
    .line 239
    .line 240
    iput v0, p0, Lacll;->p:I

    .line 241
    .line 242
    const/4 v2, 0x5

    .line 243
    iput v2, p0, Lacll;->j:I

    .line 244
    .line 245
    iget-wide v2, p0, Lacll;->e:J

    .line 246
    .line 247
    const-wide/16 v4, -0x1

    .line 248
    .line 249
    add-long/2addr v2, v4

    .line 250
    iput-wide v2, p0, Lacll;->e:J

    .line 251
    .line 252
    goto :goto_5

    .line 253
    :cond_c
    iget-object v3, p0, Lacll;->l:Lachm;

    .line 254
    .line 255
    invoke-virtual {v3}, Lachm;->e()I

    .line 256
    .line 257
    .line 258
    move-result v3

    .line 259
    and-int/lit16 v4, v3, 0xfe

    .line 260
    .line 261
    if-nez v4, :cond_f

    .line 262
    .line 263
    and-int/lit8 v3, v3, 0x1

    .line 264
    .line 265
    if-eq v0, v3, :cond_d

    .line 266
    .line 267
    move v3, v1

    .line 268
    goto :goto_4

    .line 269
    :cond_d
    move v3, v0

    .line 270
    :goto_4
    iput-boolean v3, p0, Lacll;->k:Z

    .line 271
    .line 272
    iget-object v3, p0, Lacll;->l:Lachm;

    .line 273
    .line 274
    const/4 v4, 0x4

    .line 275
    invoke-virtual {v3, v4}, Lacge;->a(I)V

    .line 276
    .line 277
    .line 278
    invoke-virtual {v3}, Lacge;->e()I

    .line 279
    .line 280
    .line 281
    move-result v4

    .line 282
    invoke-virtual {v3}, Lacge;->e()I

    .line 283
    .line 284
    .line 285
    move-result v6

    .line 286
    invoke-virtual {v3}, Lacge;->e()I

    .line 287
    .line 288
    .line 289
    move-result v7

    .line 290
    invoke-virtual {v3}, Lacge;->e()I

    .line 291
    .line 292
    .line 293
    move-result v3

    .line 294
    shl-int/lit8 v4, v4, 0x18

    .line 295
    .line 296
    shl-int/lit8 v6, v6, 0x10

    .line 297
    .line 298
    shl-int/lit8 v7, v7, 0x8

    .line 299
    .line 300
    or-int/2addr v4, v6

    .line 301
    or-int/2addr v4, v7

    .line 302
    or-int/2addr v4, v3

    .line 303
    iput v4, p0, Lacll;->j:I

    .line 304
    .line 305
    if-ltz v4, :cond_e

    .line 306
    .line 307
    iget v3, p0, Lacll;->b:I

    .line 308
    .line 309
    if-gt v4, v3, :cond_e

    .line 310
    .line 311
    iget v3, p0, Lacll;->n:I

    .line 312
    .line 313
    add-int/2addr v3, v0

    .line 314
    iput v3, p0, Lacll;->n:I

    .line 315
    .line 316
    iget-object v3, p0, Lacll;->h:Lacoc;

    .line 317
    .line 318
    invoke-static {v3}, Lacoc;->g(Lacoc;)V

    .line 319
    .line 320
    .line 321
    iget-object v3, p0, Lacll;->i:Lacoj;

    .line 322
    .line 323
    iget-object v4, v3, Lacoj;->g:Lacjz;

    .line 324
    .line 325
    invoke-interface {v4}, Lacjz;->a()V

    .line 326
    .line 327
    .line 328
    iget-object v4, v3, Lacoj;->a:Lacoh;

    .line 329
    .line 330
    invoke-interface {v4}, Lacoh;->a()J

    .line 331
    .line 332
    .line 333
    move-result-wide v4

    .line 334
    iput-wide v4, v3, Lacoj;->h:J

    .line 335
    .line 336
    iput v2, p0, Lacll;->p:I

    .line 337
    .line 338
    :goto_5
    goto/16 :goto_0

    .line 339
    .line 340
    :cond_e
    sget-object v3, Lacdg;->h:Lacdg;

    .line 341
    .line 342
    sget-object v4, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 343
    .line 344
    const-string v6, "gRPC message exceeds maximum size %d: %d"

    .line 345
    .line 346
    iget v7, p0, Lacll;->b:I

    .line 347
    .line 348
    invoke-static {v7}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 349
    .line 350
    .line 351
    move-result-object v7

    .line 352
    iget v8, p0, Lacll;->j:I

    .line 353
    .line 354
    invoke-static {v8}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 355
    .line 356
    .line 357
    move-result-object v8

    .line 358
    new-array v2, v2, [Ljava/lang/Object;

    .line 359
    .line 360
    aput-object v7, v2, v1

    .line 361
    .line 362
    aput-object v8, v2, v0

    .line 363
    .line 364
    invoke-static {v4, v6, v2}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 365
    .line 366
    .line 367
    move-result-object v0

    .line 368
    invoke-virtual {v3, v0}, Lacdg;->e(Ljava/lang/String;)Lacdg;

    .line 369
    .line 370
    .line 371
    move-result-object v0

    .line 372
    new-instance v2, Lacdj;

    .line 373
    .line 374
    invoke-direct {v2, v0, v5}, Lacdj;-><init>(Lacdg;Lacca;)V

    .line 375
    .line 376
    .line 377
    throw v2

    .line 378
    :cond_f
    sget-object v0, Lacdg;->k:Lacdg;

    .line 379
    .line 380
    const-string v2, "gRPC frame header malformed: reserved bits not zero"

    .line 381
    .line 382
    invoke-virtual {v0, v2}, Lacdg;->e(Ljava/lang/String;)Lacdg;

    .line 383
    .line 384
    .line 385
    move-result-object v0

    .line 386
    new-instance v2, Lacdj;

    .line 387
    .line 388
    invoke-direct {v2, v0, v5}, Lacdj;-><init>(Lacdg;Lacca;)V

    .line 389
    .line 390
    .line 391
    throw v2

    .line 392
    :cond_10
    throw v5

    .line 393
    :catchall_0
    move-exception v0

    .line 394
    goto :goto_6

    .line 395
    :catchall_1
    move-exception v0

    .line 396
    move v3, v1

    .line 397
    :goto_6
    if-lez v3, :cond_11

    .line 398
    .line 399
    iget-object v4, p0, Lacll;->a:Lacli;

    .line 400
    .line 401
    invoke-interface {v4, v3}, Lacli;->a(I)V

    .line 402
    .line 403
    .line 404
    iget v4, p0, Lacll;->p:I

    .line 405
    .line 406
    if-ne v4, v2, :cond_11

    .line 407
    .line 408
    iget-object v2, p0, Lacll;->h:Lacoc;

    .line 409
    .line 410
    int-to-long v4, v3

    .line 411
    invoke-virtual {v2, v4, v5}, Lacoc;->b(J)V

    .line 412
    .line 413
    .line 414
    iget v2, p0, Lacll;->o:I

    .line 415
    .line 416
    add-int/2addr v2, v3

    .line 417
    iput v2, p0, Lacll;->o:I

    .line 418
    .line 419
    :cond_11
    throw v0
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_2

    .line 420
    :catchall_2
    move-exception v0

    .line 421
    iput-boolean v1, p0, Lacll;->m:Z

    .line 422
    .line 423
    throw v0
.end method

.method public final b()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lacll;->d:Lachm;

    .line 2
    .line 3
    if-nez p0, :cond_0

    .line 4
    .line 5
    const/4 p0, 0x1

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    const/4 p0, 0x0

    .line 8
    :goto_0
    return p0
.end method

.method public final c()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lacll;->d:Lachm;

    .line 2
    .line 3
    iget p0, p0, Lachm;->a:I

    .line 4
    .line 5
    if-nez p0, :cond_0

    .line 6
    .line 7
    const/4 p0, 0x1

    .line 8
    goto :goto_0

    .line 9
    :cond_0
    const/4 p0, 0x0

    .line 10
    :goto_0
    return p0
.end method

.method public final close()V
    .locals 3

    .line 1
    invoke-virtual {p0}, Lacll;->b()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_3

    .line 6
    .line 7
    iget-object v0, p0, Lacll;->l:Lachm;

    .line 8
    .line 9
    const/4 v1, 0x0

    .line 10
    if-eqz v0, :cond_0

    .line 11
    .line 12
    iget v0, v0, Lachm;->a:I

    .line 13
    .line 14
    if-lez v0, :cond_0

    .line 15
    .line 16
    const/4 v1, 0x1

    .line 17
    :cond_0
    const/4 v0, 0x0

    .line 18
    :try_start_0
    iget-object v2, p0, Lacll;->d:Lachm;

    .line 19
    .line 20
    if-eqz v2, :cond_1

    .line 21
    .line 22
    invoke-virtual {v2}, Lacge;->close()V

    .line 23
    .line 24
    .line 25
    :cond_1
    iget-object v2, p0, Lacll;->l:Lachm;

    .line 26
    .line 27
    if-eqz v2, :cond_2

    .line 28
    .line 29
    invoke-virtual {v2}, Lacge;->close()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 30
    .line 31
    .line 32
    :cond_2
    iput-object v0, p0, Lacll;->d:Lachm;

    .line 33
    .line 34
    iput-object v0, p0, Lacll;->l:Lachm;

    .line 35
    .line 36
    iget-object p0, p0, Lacll;->a:Lacli;

    .line 37
    .line 38
    invoke-interface {p0, v1}, Lacli;->k(Z)V

    .line 39
    .line 40
    .line 41
    :cond_3
    return-void

    .line 42
    :catchall_0
    move-exception v1

    .line 43
    iput-object v0, p0, Lacll;->d:Lachm;

    .line 44
    .line 45
    iput-object v0, p0, Lacll;->l:Lachm;

    .line 46
    .line 47
    throw v1
.end method
