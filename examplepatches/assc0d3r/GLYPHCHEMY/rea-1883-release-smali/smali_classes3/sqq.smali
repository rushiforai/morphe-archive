.class public final synthetic Lsqq;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field public final synthetic a:Lsqt;

.field public final synthetic b:Lsqe;

.field public final synthetic c:Lvgb;


# direct methods
.method public synthetic constructor <init>(Lsqt;Lsqe;Lvgb;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lsqq;->a:Lsqt;

    .line 5
    .line 6
    iput-object p2, p0, Lsqq;->b:Lsqe;

    .line 7
    .line 8
    iput-object p3, p0, Lsqq;->c:Lvgb;

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final run()V
    .locals 17

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    const-string v2, "readAudioChunkFromStream"

    .line 4
    .line 5
    sget-object v3, Lsqt;->a:Lxhg;

    .line 6
    .line 7
    invoke-virtual {v3}, Lxgw;->b()Lxhu;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    const-string v4, "com/google/android/libraries/inputmethod/voice/smartdictation/service/dictation/MicrophoneInputStreamWrapperImpl"

    .line 12
    .line 13
    const-string v5, "startListening$<anonymous>$<anonymous>"

    .line 14
    .line 15
    const/16 v6, 0x93

    .line 16
    .line 17
    const-string v7, "MicrophoneInputStreamWrapperImpl.kt"

    .line 18
    .line 19
    invoke-interface {v0, v4, v5, v6, v7}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    check-cast v0, Lxhd;

    .line 24
    .line 25
    iget-object v5, v1, Lsqq;->a:Lsqt;

    .line 26
    .line 27
    const-string v6, "Audio focus ready, starting capture loop for: %s [SD]"

    .line 28
    .line 29
    iget-object v8, v5, Lsqt;->h:Ljava/lang/String;

    .line 30
    .line 31
    invoke-interface {v0, v6, v8}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 32
    .line 33
    .line 34
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 35
    .line 36
    .line 37
    move-result-wide v8

    .line 38
    sget-object v0, Lsms;->B:Lomh;

    .line 39
    .line 40
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 41
    .line 42
    .line 43
    move-result-object v0

    .line 44
    check-cast v0, Ljava/lang/Boolean;

    .line 45
    .line 46
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 47
    .line 48
    .line 49
    move-result v0

    .line 50
    const/4 v6, 0x0

    .line 51
    const/4 v10, 0x1

    .line 52
    if-eqz v0, :cond_4

    .line 53
    .line 54
    iget-object v0, v5, Lsqt;->g:Ljava/io/InputStream;

    .line 55
    .line 56
    instance-of v11, v0, Labnj;

    .line 57
    .line 58
    if-eq v10, v11, :cond_0

    .line 59
    .line 60
    const/4 v0, 0x0

    .line 61
    :cond_0
    if-eqz v0, :cond_1

    .line 62
    .line 63
    check-cast v0, Labnj;

    .line 64
    .line 65
    invoke-virtual {v0}, Labnj;->a()I

    .line 66
    .line 67
    .line 68
    move-result v0

    .line 69
    goto :goto_0

    .line 70
    :cond_1
    move v0, v6

    .line 71
    :goto_0
    if-gtz v0, :cond_2

    .line 72
    .line 73
    invoke-virtual {v3}, Lxgw;->d()Lxhu;

    .line 74
    .line 75
    .line 76
    move-result-object v11

    .line 77
    const-string v12, "startSilenceMonitoring"

    .line 78
    .line 79
    const/16 v13, 0xfe

    .line 80
    .line 81
    invoke-interface {v11, v4, v12, v13, v7}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 82
    .line 83
    .line 84
    move-result-object v11

    .line 85
    check-cast v11, Lxhd;

    .line 86
    .line 87
    const-string v12, "Invalid audio session ID: %d; skipping silence monitoring [SD]"

    .line 88
    .line 89
    invoke-interface {v11, v12, v0}, Lxhd;->u(Ljava/lang/String;I)V

    .line 90
    .line 91
    .line 92
    goto :goto_1

    .line 93
    :cond_2
    iget-object v11, v5, Lsqt;->n:Lsmd;

    .line 94
    .line 95
    if-nez v11, :cond_3

    .line 96
    .line 97
    iget-object v11, v1, Lsqq;->b:Lsqe;

    .line 98
    .line 99
    iget-object v12, v5, Lsqt;->b:Landroid/content/Context;

    .line 100
    .line 101
    new-instance v13, Lsmd;

    .line 102
    .line 103
    new-instance v14, Lsqr;

    .line 104
    .line 105
    invoke-direct {v14, v5, v11}, Lsqr;-><init>(Lsqt;Lsqe;)V

    .line 106
    .line 107
    .line 108
    invoke-direct {v13, v12, v0, v14}, Lsmd;-><init>(Landroid/content/Context;ILsmb;)V

    .line 109
    .line 110
    .line 111
    iput-object v13, v5, Lsqt;->n:Lsmd;

    .line 112
    .line 113
    :cond_3
    iget-object v0, v5, Lsqt;->n:Lsmd;

    .line 114
    .line 115
    if-eqz v0, :cond_4

    .line 116
    .line 117
    invoke-virtual {v0}, Lsmd;->b()V

    .line 118
    .line 119
    .line 120
    :cond_4
    :goto_1
    iget-wide v11, v5, Lsqt;->l:J

    .line 121
    .line 122
    const-wide/16 v13, 0x0

    .line 123
    .line 124
    cmp-long v0, v11, v13

    .line 125
    .line 126
    if-lez v0, :cond_5

    .line 127
    .line 128
    iget-object v0, v5, Lsqt;->d:Lqhw;

    .line 129
    .line 130
    sget-object v11, Ltez;->v:Ltez;

    .line 131
    .line 132
    move-wide v15, v13

    .line 133
    iget-wide v13, v5, Lsqt;->l:J

    .line 134
    .line 135
    sub-long v13, v8, v13

    .line 136
    .line 137
    invoke-interface {v0, v11, v13, v14}, Lqhw;->p(Lqif;J)V

    .line 138
    .line 139
    .line 140
    goto :goto_2

    .line 141
    :cond_5
    move-wide v15, v13

    .line 142
    :goto_2
    iget-wide v11, v5, Lsqt;->m:J

    .line 143
    .line 144
    cmp-long v0, v11, v15

    .line 145
    .line 146
    if-lez v0, :cond_6

    .line 147
    .line 148
    iget-object v0, v5, Lsqt;->d:Lqhw;

    .line 149
    .line 150
    sget-object v11, Ltez;->w:Ltez;

    .line 151
    .line 152
    iget-wide v12, v5, Lsqt;->m:J

    .line 153
    .line 154
    sub-long/2addr v8, v12

    .line 155
    invoke-interface {v0, v11, v8, v9}, Lqhw;->p(Lqif;J)V

    .line 156
    .line 157
    .line 158
    :cond_6
    iget-object v0, v5, Lsqt;->j:Ljava/lang/Integer;

    .line 159
    .line 160
    const-string v8, "Required value was null."

    .line 161
    .line 162
    if-eqz v0, :cond_f

    .line 163
    .line 164
    invoke-virtual {v0}, Ljava/lang/Number;->intValue()I

    .line 165
    .line 166
    .line 167
    move-result v0

    .line 168
    mul-int/lit8 v0, v0, 0x28

    .line 169
    .line 170
    div-int/lit16 v9, v0, 0x3e8

    .line 171
    .line 172
    new-array v11, v9, [B

    .line 173
    .line 174
    :goto_3
    iget-object v0, v5, Lsqt;->i:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 175
    .line 176
    if-eqz v0, :cond_e

    .line 177
    .line 178
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 179
    .line 180
    .line 181
    move-result v0

    .line 182
    if-nez v0, :cond_d

    .line 183
    .line 184
    move v12, v6

    .line 185
    :goto_4
    if-ge v12, v9, :cond_a

    .line 186
    .line 187
    :try_start_0
    iget-object v0, v5, Lsqt;->g:Ljava/io/InputStream;
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 188
    .line 189
    const-string v13, "read"

    .line 190
    .line 191
    const/4 v14, -0x1

    .line 192
    if-nez v0, :cond_7

    .line 193
    .line 194
    :try_start_1
    invoke-virtual {v3}, Lxgw;->d()Lxhu;

    .line 195
    .line 196
    .line 197
    move-result-object v0

    .line 198
    const/16 v15, 0xe5

    .line 199
    .line 200
    invoke-interface {v0, v4, v13, v15, v7}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 201
    .line 202
    .line 203
    move-result-object v0

    .line 204
    check-cast v0, Lxhd;

    .line 205
    .line 206
    const-string v13, "inputStream is null, returning -1 [SD]"

    .line 207
    .line 208
    invoke-interface {v0, v13}, Lxhd;->t(Ljava/lang/String;)V

    .line 209
    .line 210
    .line 211
    goto :goto_5

    .line 212
    :cond_7
    sub-int v15, v9, v12

    .line 213
    .line 214
    invoke-virtual {v0, v11, v12, v15}, Ljava/io/InputStream;->read([BII)I

    .line 215
    .line 216
    .line 217
    move-result v0

    .line 218
    if-ne v0, v14, :cond_8

    .line 219
    .line 220
    invoke-virtual {v3}, Lxgw;->b()Lxhu;

    .line 221
    .line 222
    .line 223
    move-result-object v0

    .line 224
    const/16 v15, 0xea

    .line 225
    .line 226
    invoke-interface {v0, v4, v13, v15, v7}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 227
    .line 228
    .line 229
    move-result-object v0

    .line 230
    check-cast v0, Lxhd;

    .line 231
    .line 232
    const-string v13, "End of audio stream; read() returned -1 [SD]"

    .line 233
    .line 234
    invoke-interface {v0, v13}, Lxhd;->t(Ljava/lang/String;)V

    .line 235
    .line 236
    .line 237
    :goto_5
    move v0, v14

    .line 238
    :cond_8
    if-ne v0, v14, :cond_9

    .line 239
    .line 240
    invoke-virtual {v3}, Lxgw;->d()Lxhu;

    .line 241
    .line 242
    .line 243
    move-result-object v0

    .line 244
    const/16 v13, 0xcd

    .line 245
    .line 246
    invoke-interface {v0, v4, v2, v13, v7}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 247
    .line 248
    .line 249
    move-result-object v0

    .line 250
    check-cast v0, Lxhd;

    .line 251
    .line 252
    const-string v13, "MicrophoneInputStream.read() returned -1 [SD]"

    .line 253
    .line 254
    invoke-interface {v0, v13}, Lxhd;->t(Ljava/lang/String;)V
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_0

    .line 255
    .line 256
    .line 257
    goto :goto_6

    .line 258
    :cond_9
    add-int/2addr v12, v0

    .line 259
    goto :goto_4

    .line 260
    :catch_0
    move-exception v0

    .line 261
    sget-object v13, Lsqt;->a:Lxhg;

    .line 262
    .line 263
    invoke-virtual {v13}, Lxgw;->d()Lxhu;

    .line 264
    .line 265
    .line 266
    move-result-object v13

    .line 267
    check-cast v13, Lxhd;

    .line 268
    .line 269
    invoke-interface {v13, v0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 270
    .line 271
    .line 272
    move-result-object v0

    .line 273
    const/16 v13, 0xd4

    .line 274
    .line 275
    invoke-interface {v0, v4, v2, v13, v7}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 276
    .line 277
    .line 278
    move-result-object v0

    .line 279
    check-cast v0, Lxhd;

    .line 280
    .line 281
    const-string v13, "Failed to read from MicrophoneInputStream [SD]"

    .line 282
    .line 283
    invoke-interface {v0, v13}, Lxhd;->t(Ljava/lang/String;)V

    .line 284
    .line 285
    .line 286
    :goto_6
    move v0, v10

    .line 287
    goto :goto_7

    .line 288
    :cond_a
    move v0, v6

    .line 289
    :goto_7
    iget-object v13, v1, Lsqq;->c:Lvgb;

    .line 290
    .line 291
    new-instance v14, Lsqs;

    .line 292
    .line 293
    invoke-direct {v14, v12, v0}, Lsqs;-><init>(IZ)V

    .line 294
    .line 295
    .line 296
    iget v0, v14, Lsqs;->a:I

    .line 297
    .line 298
    const-string v12, "value"

    .line 299
    .line 300
    if-lez v0, :cond_b

    .line 301
    .line 302
    sget-object v15, Lvgj;->a:Lvgj;

    .line 303
    .line 304
    invoke-virtual {v15}, Laaxe;->n()Laawz;

    .line 305
    .line 306
    .line 307
    move-result-object v15

    .line 308
    invoke-static {v15}, Lvge;->h(Laawz;)Lcdy;

    .line 309
    .line 310
    .line 311
    move-result-object v15

    .line 312
    sget-object v16, Lvgi;->a:Lvgi;

    .line 313
    .line 314
    invoke-virtual/range {v16 .. v16}, Laaxe;->n()Laawz;

    .line 315
    .line 316
    .line 317
    move-result-object v16

    .line 318
    invoke-static/range {v16 .. v16}, Lvge;->g(Laawz;)Lcdy;

    .line 319
    .line 320
    .line 321
    move-result-object v10

    .line 322
    invoke-static {v11, v6, v0}, Laawg;->t([BII)Laawg;

    .line 323
    .line 324
    .line 325
    move-result-object v0

    .line 326
    const-string v6, "copyFrom(...)"

    .line 327
    .line 328
    invoke-static {v0, v6}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 329
    .line 330
    .line 331
    invoke-virtual {v10, v0}, Lcdy;->L(Laawg;)V

    .line 332
    .line 333
    .line 334
    invoke-virtual {v10}, Lcdy;->K()Lvgi;

    .line 335
    .line 336
    .line 337
    move-result-object v0

    .line 338
    invoke-static {v0, v12}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 339
    .line 340
    .line 341
    iget-object v6, v15, Lcdy;->a:Ljava/lang/Object;

    .line 342
    .line 343
    check-cast v6, Laawz;

    .line 344
    .line 345
    invoke-virtual {v6}, Laawz;->O()V

    .line 346
    .line 347
    .line 348
    iget-object v6, v6, Laawz;->b:Laaxe;

    .line 349
    .line 350
    check-cast v6, Lvgj;

    .line 351
    .line 352
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 353
    .line 354
    .line 355
    iput-object v0, v6, Lvgj;->c:Ljava/lang/Object;

    .line 356
    .line 357
    const/4 v10, 0x1

    .line 358
    iput v10, v6, Lvgj;->b:I

    .line 359
    .line 360
    invoke-virtual {v15}, Lcdy;->M()Lvgj;

    .line 361
    .line 362
    .line 363
    move-result-object v0

    .line 364
    invoke-virtual {v13, v0}, Lvgb;->b(Lvgj;)V

    .line 365
    .line 366
    .line 367
    :cond_b
    iget-boolean v0, v14, Lsqs;->b:Z

    .line 368
    .line 369
    if-eqz v0, :cond_c

    .line 370
    .line 371
    sget-object v0, Lvgj;->a:Lvgj;

    .line 372
    .line 373
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 374
    .line 375
    .line 376
    move-result-object v0

    .line 377
    invoke-static {v0}, Lvge;->h(Laawz;)Lcdy;

    .line 378
    .line 379
    .line 380
    move-result-object v0

    .line 381
    sget-object v1, Lvgl;->a:Lvgl;

    .line 382
    .line 383
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 384
    .line 385
    .line 386
    move-result-object v1

    .line 387
    const-string v2, "builder"

    .line 388
    .line 389
    invoke-static {v1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 390
    .line 391
    .line 392
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 393
    .line 394
    .line 395
    move-result-object v1

    .line 396
    const-string v2, "build(...)"

    .line 397
    .line 398
    invoke-static {v1, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 399
    .line 400
    .line 401
    check-cast v1, Lvgl;

    .line 402
    .line 403
    invoke-static {v1, v12}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 404
    .line 405
    .line 406
    iget-object v2, v0, Lcdy;->a:Ljava/lang/Object;

    .line 407
    .line 408
    check-cast v2, Laawz;

    .line 409
    .line 410
    invoke-virtual {v2}, Laawz;->O()V

    .line 411
    .line 412
    .line 413
    iget-object v2, v2, Laawz;->b:Laaxe;

    .line 414
    .line 415
    check-cast v2, Lvgj;

    .line 416
    .line 417
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 418
    .line 419
    .line 420
    iput-object v1, v2, Lvgj;->c:Ljava/lang/Object;

    .line 421
    .line 422
    const/4 v1, 0x2

    .line 423
    iput v1, v2, Lvgj;->b:I

    .line 424
    .line 425
    invoke-virtual {v0}, Lcdy;->M()Lvgj;

    .line 426
    .line 427
    .line 428
    move-result-object v0

    .line 429
    invoke-virtual {v13, v0}, Lvgb;->b(Lvgj;)V

    .line 430
    .line 431
    .line 432
    goto :goto_8

    .line 433
    :cond_c
    const/4 v6, 0x0

    .line 434
    goto/16 :goto_3

    .line 435
    .line 436
    :cond_d
    :goto_8
    return-void

    .line 437
    :cond_e
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 438
    .line 439
    invoke-direct {v0, v8}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 440
    .line 441
    .line 442
    throw v0

    .line 443
    :cond_f
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 444
    .line 445
    invoke-direct {v0, v8}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 446
    .line 447
    .line 448
    throw v0
.end method
