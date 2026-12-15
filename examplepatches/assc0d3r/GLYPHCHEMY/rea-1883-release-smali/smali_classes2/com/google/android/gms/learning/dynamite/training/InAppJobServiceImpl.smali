.class public Lcom/google/android/gms/learning/dynamite/training/InAppJobServiceImpl;
.super Llzg;
.source "PG"


# instance fields
.field private a:Llxo;


# direct methods
.method public constructor <init>()V
    .locals 0

    .line 1
    invoke-direct {p0}, Llzg;-><init>()V

    .line 2
    .line 3
    .line 4
    return-void
.end method


# virtual methods
.method public init(Llrp;Llrp;)Z
    .locals 1

    .line 1
    invoke-static {}, Lluz;->a()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lkpp;

    .line 5
    .line 6
    invoke-static {p1}, Llro;->b(Llrp;)Ljava/lang/Object;

    .line 7
    .line 8
    .line 9
    move-result-object p1

    .line 10
    check-cast p1, Landroid/app/job/JobService;

    .line 11
    .line 12
    invoke-direct {v0, p1}, Lkpp;-><init>(Ljava/lang/Object;)V

    .line 13
    .line 14
    .line 15
    invoke-static {p2}, Llro;->b(Llrp;)Ljava/lang/Object;

    .line 16
    .line 17
    .line 18
    move-result-object p1

    .line 19
    check-cast p1, Ljava/util/concurrent/ExecutorService;

    .line 20
    .line 21
    new-instance p2, Llxo;

    .line 22
    .line 23
    invoke-static {p1}, Lxku;->Z(Ljava/util/concurrent/ExecutorService;)Lyce;

    .line 24
    .line 25
    .line 26
    move-result-object p1

    .line 27
    invoke-direct {p2, v0, p1}, Llxo;-><init>(Lkpp;Lyce;)V

    .line 28
    .line 29
    .line 30
    iput-object p2, p0, Lcom/google/android/gms/learning/dynamite/training/InAppJobServiceImpl;->a:Llxo;

    .line 31
    .line 32
    const/4 p0, 0x1

    .line 33
    return p0
.end method

.method public onDestroy()V
    .locals 4

    .line 1
    iget-object p0, p0, Lcom/google/android/gms/learning/dynamite/training/InAppJobServiceImpl;->a:Llxo;

    .line 2
    .line 3
    :try_start_0
    sget-object v0, Lufj;->cd:Lufj;

    .line 4
    .line 5
    invoke-virtual {p0, v0}, Llxo;->e(Lufj;)V

    .line 6
    .line 7
    .line 8
    sget-object v0, Llxo;->b:Ljava/lang/Object;

    .line 9
    .line 10
    monitor-enter v0
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0

    .line 11
    :try_start_1
    iget-object v1, p0, Llxo;->d:Llxn;

    .line 12
    .line 13
    const/4 v2, 0x0

    .line 14
    if-eqz v1, :cond_0

    .line 15
    .line 16
    const/4 v3, 0x1

    .line 17
    invoke-virtual {p0, v1, v2, v3, v3}, Llxo;->d(Llxn;Lzrn;IZ)V

    .line 18
    .line 19
    .line 20
    :cond_0
    monitor-exit v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 21
    :try_start_2
    iget-object v0, p0, Llxo;->f:Luer;

    .line 22
    .line 23
    invoke-virtual {v0}, Luer;->close()V

    .line 24
    .line 25
    .line 26
    iput-object v2, p0, Llxo;->f:Luer;
    :try_end_2
    .catch Ljava/lang/RuntimeException; {:try_start_2 .. :try_end_2} :catch_0

    .line 27
    .line 28
    return-void

    .line 29
    :goto_0
    :try_start_3
    monitor-exit v0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 30
    :try_start_4
    throw v1
    :try_end_4
    .catch Ljava/lang/RuntimeException; {:try_start_4 .. :try_end_4} :catch_0

    .line 31
    :catchall_0
    move-exception v1

    .line 32
    goto :goto_0

    .line 33
    :catch_0
    move-exception v0

    .line 34
    sget-object v1, Lufj;->ce:Lufj;

    .line 35
    .line 36
    invoke-virtual {p0, v1}, Llxo;->e(Lufj;)V

    .line 37
    .line 38
    .line 39
    iget-object p0, p0, Llxo;->c:Landroid/content/Context;

    .line 40
    .line 41
    invoke-static {p0, v0}, Lotv;->w(Landroid/content/Context;Ljava/lang/Throwable;)V

    .line 42
    .line 43
    .line 44
    throw v0
.end method

.method public onRebind(Landroid/content/Intent;)V
    .locals 0

    .line 1
    return-void
.end method

.method public onStartCommand(Landroid/content/Intent;II)I
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public onStartJob(Landroid/app/job/JobParameters;)Z
    .locals 12

    .line 1
    iget-object p0, p0, Lcom/google/android/gms/learning/dynamite/training/InAppJobServiceImpl;->a:Llxo;

    .line 2
    .line 3
    invoke-virtual {p1}, Landroid/app/job/JobParameters;->getJobId()I

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    :try_start_0
    iget-object v0, p0, Llxo;->i:Llug;

    .line 8
    .line 9
    sget-object v2, Lufj;->cf:Lufj;

    .line 10
    .line 11
    invoke-interface {v0, v2}, Llug;->e(Lufj;)V

    .line 12
    .line 13
    .line 14
    iget-object v0, p0, Llxo;->h:Lmaw;

    .line 15
    .line 16
    invoke-virtual {v0, v1}, Lmaw;->g(I)Lycb;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    invoke-static {v0}, Lxku;->at(Ljava/util/concurrent/Future;)Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    move-object v4, v0

    .line 25
    check-cast v4, Lufm;

    .line 26
    .line 27
    const/4 v7, 0x0

    .line 28
    if-eqz v4, :cond_15

    .line 29
    .line 30
    iget v0, v4, Lufm;->c:I

    .line 31
    .line 32
    const/16 v2, 0xd

    .line 33
    .line 34
    if-ne v0, v2, :cond_4

    .line 35
    .line 36
    if-ne v0, v2, :cond_0

    .line 37
    .line 38
    iget-object v0, v4, Lufm;->d:Ljava/lang/Object;

    .line 39
    .line 40
    check-cast v0, Lufi;

    .line 41
    .line 42
    goto :goto_0

    .line 43
    :cond_0
    sget-object v0, Lufi;->a:Lufi;

    .line 44
    .line 45
    :goto_0
    iget-object v0, v0, Lufi;->d:Ljava/lang/String;

    .line 46
    .line 47
    invoke-virtual {v0}, Ljava/lang/String;->isEmpty()Z

    .line 48
    .line 49
    .line 50
    move-result v0

    .line 51
    if-eqz v0, :cond_3

    .line 52
    .line 53
    iget v0, v4, Lufm;->c:I

    .line 54
    .line 55
    if-ne v0, v2, :cond_1

    .line 56
    .line 57
    iget-object v0, v4, Lufm;->d:Ljava/lang/Object;

    .line 58
    .line 59
    check-cast v0, Lufi;

    .line 60
    .line 61
    goto :goto_1

    .line 62
    :cond_1
    sget-object v0, Lufi;->a:Lufi;

    .line 63
    .line 64
    :goto_1
    iget-object v0, v0, Lufi;->g:Ljava/lang/String;

    .line 65
    .line 66
    invoke-virtual {v0}, Ljava/lang/String;->isEmpty()Z

    .line 67
    .line 68
    .line 69
    move-result v0

    .line 70
    if-eqz v0, :cond_4

    .line 71
    .line 72
    iget v0, v4, Lufm;->c:I

    .line 73
    .line 74
    if-ne v0, v2, :cond_2

    .line 75
    .line 76
    iget-object v0, v4, Lufm;->d:Ljava/lang/Object;

    .line 77
    .line 78
    check-cast v0, Lufi;

    .line 79
    .line 80
    goto :goto_2

    .line 81
    :cond_2
    sget-object v0, Lufi;->a:Lufi;

    .line 82
    .line 83
    :goto_2
    iget-object v0, v0, Lufi;->h:Laaxu;

    .line 84
    .line 85
    invoke-interface {v0}, Ljava/util/List;->isEmpty()Z

    .line 86
    .line 87
    .line 88
    move-result v0

    .line 89
    if-eqz v0, :cond_4

    .line 90
    .line 91
    :cond_3
    iget-object p1, p0, Llxo;->i:Llug;

    .line 92
    .line 93
    sget-object v0, Lufj;->dH:Lufj;

    .line 94
    .line 95
    invoke-interface {p1, v0}, Llug;->e(Lufj;)V

    .line 96
    .line 97
    .line 98
    return v7

    .line 99
    :cond_4
    sget-object v0, Lxxx;->a:Lxxx;

    .line 100
    .line 101
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 102
    .line 103
    .line 104
    move-result-object v0

    .line 105
    iget-object v2, v4, Lufm;->f:Ljava/lang/String;

    .line 106
    .line 107
    invoke-virtual {v0}, Laawz;->O()V

    .line 108
    .line 109
    .line 110
    iget-object v3, v0, Laawz;->b:Laaxe;

    .line 111
    .line 112
    check-cast v3, Lxxx;

    .line 113
    .line 114
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 115
    .line 116
    .line 117
    iget v5, v3, Lxxx;->b:I

    .line 118
    .line 119
    const/4 v8, 0x1

    .line 120
    or-int/2addr v5, v8

    .line 121
    iput v5, v3, Lxxx;->b:I

    .line 122
    .line 123
    iput-object v2, v3, Lxxx;->g:Ljava/lang/String;

    .line 124
    .line 125
    sget-object v2, Lxxv;->a:Lxxv;

    .line 126
    .line 127
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 128
    .line 129
    .line 130
    move-result-object v2

    .line 131
    iget-object v3, p0, Llxo;->j:Luev;

    .line 132
    .line 133
    invoke-interface {v3}, Luev;->a()J

    .line 134
    .line 135
    .line 136
    move-result-wide v5

    .line 137
    const-wide/16 v9, 0x3e8

    .line 138
    .line 139
    div-long/2addr v5, v9

    .line 140
    invoke-virtual {v2}, Laawz;->O()V

    .line 141
    .line 142
    .line 143
    iget-object v3, v2, Laawz;->b:Laaxe;

    .line 144
    .line 145
    check-cast v3, Lxxv;

    .line 146
    .line 147
    iget v9, v3, Lxxv;->b:I

    .line 148
    .line 149
    const/4 v10, 0x4

    .line 150
    or-int/2addr v9, v10

    .line 151
    iput v9, v3, Lxxv;->b:I

    .line 152
    .line 153
    iput-wide v5, v3, Lxxv;->e:J

    .line 154
    .line 155
    iget-object v3, v4, Lufm;->l:Laazg;

    .line 156
    .line 157
    if-nez v3, :cond_5

    .line 158
    .line 159
    sget-object v3, Laazg;->a:Laazg;

    .line 160
    .line 161
    :cond_5
    iget-wide v5, v3, Laazg;->b:J

    .line 162
    .line 163
    invoke-virtual {v2}, Laawz;->O()V

    .line 164
    .line 165
    .line 166
    iget-object v3, v2, Laawz;->b:Laaxe;

    .line 167
    .line 168
    check-cast v3, Lxxv;

    .line 169
    .line 170
    iget v9, v3, Lxxv;->b:I

    .line 171
    .line 172
    const/4 v11, 0x2

    .line 173
    or-int/2addr v9, v11

    .line 174
    iput v9, v3, Lxxv;->b:I

    .line 175
    .line 176
    iput-wide v5, v3, Lxxv;->d:J

    .line 177
    .line 178
    iget-object v3, v4, Lufm;->k:Laazg;

    .line 179
    .line 180
    if-nez v3, :cond_6

    .line 181
    .line 182
    sget-object v3, Laazg;->a:Laazg;

    .line 183
    .line 184
    :cond_6
    iget-wide v5, v3, Laazg;->b:J

    .line 185
    .line 186
    invoke-virtual {v2}, Laawz;->O()V

    .line 187
    .line 188
    .line 189
    iget-object v3, v2, Laawz;->b:Laaxe;

    .line 190
    .line 191
    check-cast v3, Lxxv;

    .line 192
    .line 193
    iget v9, v3, Lxxv;->b:I

    .line 194
    .line 195
    or-int/2addr v9, v8

    .line 196
    iput v9, v3, Lxxv;->b:I

    .line 197
    .line 198
    iput-wide v5, v3, Lxxv;->c:J

    .line 199
    .line 200
    iget v3, v4, Lufm;->o:I

    .line 201
    .line 202
    invoke-static {v3}, La;->aA(I)I

    .line 203
    .line 204
    .line 205
    move-result v3

    .line 206
    if-nez v3, :cond_7

    .line 207
    .line 208
    move v3, v8

    .line 209
    :cond_7
    add-int/lit8 v5, v3, -0x2

    .line 210
    .line 211
    const/4 v6, 0x3

    .line 212
    if-eqz v5, :cond_c

    .line 213
    .line 214
    if-eq v5, v8, :cond_b

    .line 215
    .line 216
    if-eq v5, v11, :cond_a

    .line 217
    .line 218
    if-eq v5, v6, :cond_9

    .line 219
    .line 220
    const/4 v9, 0x5

    .line 221
    if-eq v5, v10, :cond_d

    .line 222
    .line 223
    if-ne v5, v9, :cond_8

    .line 224
    .line 225
    const/4 v9, 0x6

    .line 226
    goto :goto_3

    .line 227
    :cond_8
    new-instance p1, Ljava/lang/UnsupportedOperationException;

    .line 228
    .line 229
    invoke-static {v3}, La;->an(I)I

    .line 230
    .line 231
    .line 232
    move-result v0

    .line 233
    const-string v1, "Unsupported SchedulingReason: "

    .line 234
    .line 235
    invoke-static {v0, v1}, La;->cd(ILjava/lang/String;)Ljava/lang/String;

    .line 236
    .line 237
    .line 238
    move-result-object v0

    .line 239
    invoke-direct {p1, v0}, Ljava/lang/UnsupportedOperationException;-><init>(Ljava/lang/String;)V

    .line 240
    .line 241
    .line 242
    throw p1

    .line 243
    :cond_9
    move v9, v10

    .line 244
    goto :goto_3

    .line 245
    :cond_a
    move v9, v6

    .line 246
    goto :goto_3

    .line 247
    :cond_b
    move v9, v11

    .line 248
    goto :goto_3

    .line 249
    :cond_c
    move v9, v8

    .line 250
    :cond_d
    :goto_3
    invoke-virtual {v2}, Laawz;->O()V

    .line 251
    .line 252
    .line 253
    iget-object v3, v2, Laawz;->b:Laaxe;

    .line 254
    .line 255
    check-cast v3, Lxxv;

    .line 256
    .line 257
    add-int/lit8 v9, v9, -0x1

    .line 258
    .line 259
    iput v9, v3, Lxxv;->f:I

    .line 260
    .line 261
    iget v5, v3, Lxxv;->b:I

    .line 262
    .line 263
    or-int/lit8 v5, v5, 0x10

    .line 264
    .line 265
    iput v5, v3, Lxxv;->b:I

    .line 266
    .line 267
    invoke-virtual {v0}, Laawz;->O()V

    .line 268
    .line 269
    .line 270
    iget-object v3, v0, Laawz;->b:Laaxe;

    .line 271
    .line 272
    check-cast v3, Lxxx;

    .line 273
    .line 274
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 275
    .line 276
    .line 277
    move-result-object v2

    .line 278
    check-cast v2, Lxxv;

    .line 279
    .line 280
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 281
    .line 282
    .line 283
    iput-object v2, v3, Lxxx;->f:Ljava/lang/Object;

    .line 284
    .line 285
    iput v6, v3, Lxxx;->e:I

    .line 286
    .line 287
    iget v2, v4, Lufm;->c:I

    .line 288
    .line 289
    if-ne v2, v10, :cond_f

    .line 290
    .line 291
    sget-object v2, Lxxu;->a:Lxxu;

    .line 292
    .line 293
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 294
    .line 295
    .line 296
    move-result-object v2

    .line 297
    iget v3, v4, Lufm;->c:I

    .line 298
    .line 299
    if-ne v3, v10, :cond_e

    .line 300
    .line 301
    iget-object v3, v4, Lufm;->d:Ljava/lang/Object;

    .line 302
    .line 303
    check-cast v3, Lufg;

    .line 304
    .line 305
    goto :goto_4

    .line 306
    :cond_e
    sget-object v3, Lufg;->a:Lufg;

    .line 307
    .line 308
    :goto_4
    iget-object v3, v3, Lufg;->c:Ljava/lang/String;

    .line 309
    .line 310
    invoke-virtual {v2}, Laawz;->O()V

    .line 311
    .line 312
    .line 313
    iget-object v5, v2, Laawz;->b:Laaxe;

    .line 314
    .line 315
    check-cast v5, Lxxu;

    .line 316
    .line 317
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 318
    .line 319
    .line 320
    iget v6, v5, Lxxu;->b:I

    .line 321
    .line 322
    or-int/2addr v6, v8

    .line 323
    iput v6, v5, Lxxu;->b:I

    .line 324
    .line 325
    iput-object v3, v5, Lxxu;->c:Ljava/lang/String;

    .line 326
    .line 327
    invoke-virtual {v0}, Laawz;->O()V

    .line 328
    .line 329
    .line 330
    iget-object v3, v0, Laawz;->b:Laaxe;

    .line 331
    .line 332
    check-cast v3, Lxxx;

    .line 333
    .line 334
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 335
    .line 336
    .line 337
    move-result-object v2

    .line 338
    check-cast v2, Lxxu;

    .line 339
    .line 340
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 341
    .line 342
    .line 343
    iput-object v2, v3, Lxxx;->d:Ljava/lang/Object;

    .line 344
    .line 345
    iput v8, v3, Lxxx;->c:I

    .line 346
    .line 347
    goto :goto_5

    .line 348
    :cond_f
    sget-object v2, Lxxw;->a:Lxxw;

    .line 349
    .line 350
    invoke-virtual {v0}, Laawz;->O()V

    .line 351
    .line 352
    .line 353
    iget-object v3, v0, Laawz;->b:Laaxe;

    .line 354
    .line 355
    check-cast v3, Lxxx;

    .line 356
    .line 357
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 358
    .line 359
    .line 360
    iput-object v2, v3, Lxxx;->d:Ljava/lang/Object;

    .line 361
    .line 362
    iput v11, v3, Lxxx;->c:I

    .line 363
    .line 364
    :goto_5
    iget-object v2, p0, Llxo;->i:Llug;

    .line 365
    .line 366
    sget-object v3, Lxxl;->a:Lxxl;

    .line 367
    .line 368
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    .line 369
    .line 370
    .line 371
    move-result-object v3

    .line 372
    invoke-virtual {v3}, Laawz;->O()V

    .line 373
    .line 374
    .line 375
    iget-object v5, v3, Laawz;->b:Laaxe;

    .line 376
    .line 377
    check-cast v5, Lxxl;

    .line 378
    .line 379
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 380
    .line 381
    .line 382
    move-result-object v0

    .line 383
    check-cast v0, Lxxx;

    .line 384
    .line 385
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 386
    .line 387
    .line 388
    iput-object v0, v5, Lxxl;->h:Lxxx;

    .line 389
    .line 390
    iget v0, v5, Lxxl;->b:I

    .line 391
    .line 392
    or-int/lit16 v0, v0, 0x2000

    .line 393
    .line 394
    iput v0, v5, Lxxl;->b:I

    .line 395
    .line 396
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 397
    .line 398
    .line 399
    move-result-object v0

    .line 400
    check-cast v0, Lxxl;

    .line 401
    .line 402
    invoke-interface {v2, v0}, Llug;->h(Lxxl;)V

    .line 403
    .line 404
    .line 405
    iget-object v2, v4, Lufm;->f:Ljava/lang/String;

    .line 406
    .line 407
    invoke-static {v4}, Llxo;->a(Lufm;)Llxp;

    .line 408
    .line 409
    .line 410
    move-result-object v3

    .line 411
    iget v0, v4, Lufm;->c:I

    .line 412
    .line 413
    if-ne v0, v10, :cond_10

    .line 414
    .line 415
    move v0, v8

    .line 416
    goto :goto_6

    .line 417
    :cond_10
    move v0, v7

    .line 418
    :goto_6
    iget-object v5, p0, Llxo;->c:Landroid/content/Context;

    .line 419
    .line 420
    invoke-virtual {v5}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 421
    .line 422
    .line 423
    move-result-object v5

    .line 424
    new-instance v6, Ljava/lang/StringBuilder;

    .line 425
    .line 426
    invoke-direct {v6}, Ljava/lang/StringBuilder;-><init>()V

    .line 427
    .line 428
    .line 429
    invoke-virtual {v6, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 430
    .line 431
    .line 432
    const/16 v5, 0x2f

    .line 433
    .line 434
    invoke-virtual {v6, v5}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 435
    .line 436
    .line 437
    invoke-virtual {v6, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 438
    .line 439
    .line 440
    invoke-virtual {v6}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 441
    .line 442
    .line 443
    move-result-object v5

    .line 444
    if-eqz v0, :cond_11

    .line 445
    .line 446
    invoke-virtual {v3}, Llxp;->a()Lufg;

    .line 447
    .line 448
    .line 449
    move-result-object v6

    .line 450
    iget-object v6, v6, Lufg;->c:Ljava/lang/String;

    .line 451
    .line 452
    goto :goto_7

    .line 453
    :cond_11
    const-string v6, ""

    .line 454
    .line 455
    :goto_7
    invoke-static {v5, v6}, Lvki;->G(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 456
    .line 457
    .line 458
    move-result-object v5

    .line 459
    iget-object v6, v4, Lufm;->n:Lufk;

    .line 460
    .line 461
    if-nez v6, :cond_12

    .line 462
    .line 463
    sget-object v6, Lufk;->a:Lufk;

    .line 464
    .line 465
    :cond_12
    invoke-virtual {p0, v0, v5, v6}, Llxo;->f(ZLjava/lang/String;Lufk;)Z

    .line 466
    .line 467
    .line 468
    move-result v0

    .line 469
    if-nez v0, :cond_13

    .line 470
    .line 471
    iget-object v0, p0, Llxo;->h:Lmaw;

    .line 472
    .line 473
    const/4 v4, 0x0

    .line 474
    const/4 v5, 0x1

    .line 475
    invoke-virtual/range {v0 .. v5}, Lmaw;->f(ILjava/lang/String;Llxp;Lzrn;I)Lycb;

    .line 476
    .line 477
    .line 478
    move-result-object p1

    .line 479
    invoke-static {p1}, Lxku;->at(Ljava/util/concurrent/Future;)Ljava/lang/Object;

    .line 480
    .line 481
    .line 482
    goto :goto_8

    .line 483
    :cond_13
    sget-object v9, Llxo;->b:Ljava/lang/Object;

    .line 484
    .line 485
    monitor-enter v9
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 486
    :try_start_1
    iget-object v0, p0, Llxo;->d:Llxn;

    .line 487
    .line 488
    if-eqz v0, :cond_14

    .line 489
    .line 490
    iget-object p1, p0, Llxo;->i:Llug;

    .line 491
    .line 492
    sget-object v0, Lufj;->cE:Lufj;

    .line 493
    .line 494
    invoke-interface {p1, v0}, Llug;->e(Lufj;)V

    .line 495
    .line 496
    .line 497
    iget-object v0, p0, Llxo;->h:Lmaw;

    .line 498
    .line 499
    const/4 v4, 0x0

    .line 500
    const/4 v5, 0x1

    .line 501
    invoke-virtual/range {v0 .. v5}, Lmaw;->f(ILjava/lang/String;Llxp;Lzrn;I)Lycb;

    .line 502
    .line 503
    .line 504
    move-result-object p1

    .line 505
    invoke-static {p1}, Lxku;->at(Ljava/util/concurrent/Future;)Ljava/lang/Object;

    .line 506
    .line 507
    .line 508
    monitor-exit v9

    .line 509
    goto :goto_8

    .line 510
    :cond_14
    new-instance v0, Ljava/security/SecureRandom;

    .line 511
    .line 512
    invoke-direct {v0}, Ljava/security/SecureRandom;-><init>()V

    .line 513
    .line 514
    .line 515
    invoke-virtual {v0}, Ljava/security/SecureRandom;->nextLong()J

    .line 516
    .line 517
    .line 518
    move-result-wide v2

    .line 519
    new-instance v6, Llul;

    .line 520
    .line 521
    iget-object v0, p0, Llxo;->g:Llty;

    .line 522
    .line 523
    iget-object v5, p0, Llxo;->i:Llug;

    .line 524
    .line 525
    invoke-direct {v6, v0, v5, v2, v3}, Llul;-><init>(Llty;Llug;J)V

    .line 526
    .line 527
    .line 528
    new-instance v0, Llxn;

    .line 529
    .line 530
    move-object v5, p1

    .line 531
    invoke-direct/range {v0 .. v6}, Llxn;-><init>(IJLufm;Ljava/lang/Object;Llug;)V

    .line 532
    .line 533
    .line 534
    iget-object p1, p0, Llxo;->e:Lyce;

    .line 535
    .line 536
    new-instance v1, Llxj;

    .line 537
    .line 538
    const/4 v2, 0x0

    .line 539
    invoke-direct {v1, p0, v0, v8, v2}, Llxj;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 540
    .line 541
    .line 542
    invoke-interface {p1, v1}, Lyce;->hV(Ljava/lang/Runnable;)Lycb;

    .line 543
    .line 544
    .line 545
    move-result-object p1

    .line 546
    iput-object p1, v0, Llxn;->f:Lycb;

    .line 547
    .line 548
    iput-object v0, p0, Llxo;->d:Llxn;

    .line 549
    .line 550
    iget-object v0, p0, Llxo;->e:Lyce;

    .line 551
    .line 552
    new-instance v1, Llxj;

    .line 553
    .line 554
    invoke-direct {v1, p0, p1, v7}, Llxj;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 555
    .line 556
    .line 557
    invoke-interface {v0, v1}, Lyce;->execute(Ljava/lang/Runnable;)V

    .line 558
    .line 559
    .line 560
    monitor-exit v9

    .line 561
    move v7, v8

    .line 562
    :cond_15
    :goto_8
    return v7

    .line 563
    :goto_9
    monitor-exit v9
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 564
    :try_start_2
    throw p1
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 565
    :catchall_0
    move-exception v0

    .line 566
    move-object p1, v0

    .line 567
    goto :goto_9

    .line 568
    :catchall_1
    move-exception v0

    .line 569
    move-object p1, v0

    .line 570
    iget-object v0, p0, Llxo;->i:Llug;

    .line 571
    .line 572
    sget-object v1, Lufj;->cg:Lufj;

    .line 573
    .line 574
    invoke-interface {v0, v1}, Llug;->e(Lufj;)V

    .line 575
    .line 576
    .line 577
    iget-object p0, p0, Llxo;->c:Landroid/content/Context;

    .line 578
    .line 579
    invoke-static {p0, p1}, Lotv;->w(Landroid/content/Context;Ljava/lang/Throwable;)V

    .line 580
    .line 581
    .line 582
    throw p1
.end method

.method public onStopJob(Landroid/app/job/JobParameters;)Z
    .locals 3

    .line 1
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 2
    .line 3
    iget-object p0, p0, Lcom/google/android/gms/learning/dynamite/training/InAppJobServiceImpl;->a:Llxo;

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    const/16 v2, 0x1f

    .line 7
    .line 8
    if-lt v0, v2, :cond_0

    .line 9
    .line 10
    invoke-static {p1}, Lht$$ExternalSyntheticApiModelOutline0;->m(Landroid/app/job/JobParameters;)I

    .line 11
    .line 12
    .line 13
    move-result p1

    .line 14
    invoke-virtual {p0, p1}, Llxo;->g(I)V

    .line 15
    .line 16
    .line 17
    goto :goto_0

    .line 18
    :cond_0
    invoke-virtual {p0, v1}, Llxo;->g(I)V

    .line 19
    .line 20
    .line 21
    :goto_0
    return v1
.end method

.method public onTrimMemory(I)V
    .locals 0

    .line 1
    return-void
.end method

.method public onUnbind(Landroid/content/Intent;)Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method
