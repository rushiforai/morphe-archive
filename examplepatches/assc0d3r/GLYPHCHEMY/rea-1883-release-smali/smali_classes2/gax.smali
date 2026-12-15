.class public final synthetic Lgax;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field public final synthetic a:Lgba;

.field public final synthetic b:Lzin;

.field public final synthetic c:Lqii;

.field public final synthetic d:I

.field public final synthetic e:Lgct;


# direct methods
.method public synthetic constructor <init>(Lgba;Lzin;Lqii;ILgct;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lgax;->a:Lgba;

    .line 5
    .line 6
    iput-object p2, p0, Lgax;->b:Lzin;

    .line 7
    .line 8
    iput-object p3, p0, Lgax;->c:Lqii;

    .line 9
    .line 10
    iput p4, p0, Lgax;->d:I

    .line 11
    .line 12
    iput-object p5, p0, Lgax;->e:Lgct;

    .line 13
    .line 14
    return-void
.end method


# virtual methods
.method public final run()V
    .locals 13

    .line 1
    iget-object v0, p0, Lgax;->a:Lgba;

    .line 2
    .line 3
    iget-object v1, p0, Lgax;->b:Lzin;

    .line 4
    .line 5
    iget v2, p0, Lgax;->d:I

    .line 6
    .line 7
    :try_start_0
    const-string v3, "Delight5DecoderWrapper.java"

    .line 8
    .line 9
    invoke-virtual {v0, v2}, Lgba;->v(I)Z

    .line 10
    .line 11
    .line 12
    move-result v4

    .line 13
    if-nez v4, :cond_18

    .line 14
    .line 15
    sget-object v4, Lgba;->a:Lxin;

    .line 16
    .line 17
    invoke-virtual {v4}, Lxgw;->b()Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v5

    .line 21
    check-cast v5, Lxij;

    .line 22
    .line 23
    const-string v6, "com/google/android/apps/inputmethod/libs/delight5/Delight5DecoderWrapper"

    .line 24
    .line 25
    const-string v7, "loadLanguageModel"

    .line 26
    .line 27
    const/16 v8, 0x3df

    .line 28
    .line 29
    invoke-interface {v5, v6, v7, v8, v3}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 30
    .line 31
    .line 32
    move-result-object v5

    .line 33
    check-cast v5, Lxij;

    .line 34
    .line 35
    const-string v6, "loadLanguageModel() : %s, version [%s]"

    .line 36
    .line 37
    iget v7, v1, Lzin;->e:I

    .line 38
    .line 39
    invoke-static {v7}, Lzim;->b(I)Lzim;

    .line 40
    .line 41
    .line 42
    move-result-object v8

    .line 43
    if-nez v8, :cond_0

    .line 44
    .line 45
    sget-object v8, Lzim;->a:Lzim;

    .line 46
    .line 47
    :cond_0
    invoke-static {v7}, Lzim;->b(I)Lzim;

    .line 48
    .line 49
    .line 50
    move-result-object v7

    .line 51
    if-nez v7, :cond_1

    .line 52
    .line 53
    sget-object v7, Lzim;->a:Lzim;

    .line 54
    .line 55
    :cond_1
    sget-object v9, Lzim;->b:Lzim;

    .line 56
    .line 57
    if-ne v7, v9, :cond_2

    .line 58
    .line 59
    iget-wide v10, v1, Lzin;->l:J

    .line 60
    .line 61
    invoke-static {v10, v11}, Ljava/lang/String;->valueOf(J)Ljava/lang/String;

    .line 62
    .line 63
    .line 64
    move-result-object v7

    .line 65
    goto :goto_0

    .line 66
    :cond_2
    const-string v7, "n/a"

    .line 67
    .line 68
    :goto_0
    invoke-interface {v5, v6, v8, v7}, Lxij;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 69
    .line 70
    .line 71
    iget v5, v1, Lzin;->e:I

    .line 72
    .line 73
    invoke-static {v5}, Lzim;->b(I)Lzim;

    .line 74
    .line 75
    .line 76
    move-result-object v5

    .line 77
    if-nez v5, :cond_3

    .line 78
    .line 79
    sget-object v5, Lzim;->a:Lzim;

    .line 80
    .line 81
    :cond_3
    if-ne v5, v9, :cond_4

    .line 82
    .line 83
    iget-object v5, v1, Lzin;->i:Ljava/lang/String;

    .line 84
    .line 85
    invoke-virtual {v0, v5}, Lgba;->s(Ljava/lang/String;)Z

    .line 86
    .line 87
    .line 88
    move-result v5

    .line 89
    if-eqz v5, :cond_4

    .line 90
    .line 91
    sget-object p0, Lgba;->a:Lxin;

    .line 92
    .line 93
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 94
    .line 95
    .line 96
    move-result-object p0

    .line 97
    check-cast p0, Lxij;

    .line 98
    .line 99
    const-string v2, "com/google/android/apps/inputmethod/libs/delight5/Delight5DecoderWrapper"

    .line 100
    .line 101
    const-string v4, "loadLanguageModel"

    .line 102
    .line 103
    const/16 v5, 0x3e7

    .line 104
    .line 105
    invoke-interface {p0, v2, v4, v5, v3}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 106
    .line 107
    .line 108
    move-result-object p0

    .line 109
    check-cast p0, Lxij;

    .line 110
    .line 111
    const-string v2, "Main LM for locale already loaded %s-%s-%d"

    .line 112
    .line 113
    iget-object v3, v1, Lzin;->i:Ljava/lang/String;

    .line 114
    .line 115
    iget-object v4, v1, Lzin;->j:Ljava/lang/String;

    .line 116
    .line 117
    iget-wide v5, v1, Lzin;->l:J

    .line 118
    .line 119
    invoke-static {v5, v6}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 120
    .line 121
    .line 122
    move-result-object v5

    .line 123
    invoke-interface {p0, v2, v3, v4, v5}, Lxij;->O(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 124
    .line 125
    .line 126
    goto/16 :goto_7

    .line 127
    .line 128
    :cond_4
    iget v5, v1, Lzin;->e:I

    .line 129
    .line 130
    invoke-static {v5}, Lzim;->b(I)Lzim;

    .line 131
    .line 132
    .line 133
    move-result-object v5

    .line 134
    if-nez v5, :cond_5

    .line 135
    .line 136
    sget-object v5, Lzim;->a:Lzim;

    .line 137
    .line 138
    :cond_5
    const-string v6, "Delight5DecoderWrapper.java"

    .line 139
    .line 140
    invoke-virtual {v5}, Lzim;->ordinal()I

    .line 141
    .line 142
    .line 143
    move-result v7

    .line 144
    const/4 v8, 0x1

    .line 145
    if-eq v7, v8, :cond_c

    .line 146
    .line 147
    const/4 v10, 0x2

    .line 148
    if-eq v7, v10, :cond_b

    .line 149
    .line 150
    const/4 v10, 0x3

    .line 151
    if-eq v7, v10, :cond_a

    .line 152
    .line 153
    const/4 v10, 0x4

    .line 154
    if-eq v7, v10, :cond_9

    .line 155
    .line 156
    const/4 v10, 0x7

    .line 157
    if-eq v7, v10, :cond_8

    .line 158
    .line 159
    const/16 v10, 0x8

    .line 160
    .line 161
    if-eq v7, v10, :cond_7

    .line 162
    .line 163
    const/16 v10, 0x9

    .line 164
    .line 165
    if-eq v7, v10, :cond_6

    .line 166
    .line 167
    invoke-virtual {v4}, Lxgw;->d()Lxhu;

    .line 168
    .line 169
    .line 170
    move-result-object v7

    .line 171
    check-cast v7, Lxij;

    .line 172
    .line 173
    const-string v10, "com/google/android/apps/inputmethod/libs/delight5/Delight5DecoderWrapper"

    .line 174
    .line 175
    const-string v11, "getTimerTypeForLoadLanguageModule"

    .line 176
    .line 177
    const/16 v12, 0x4cf

    .line 178
    .line 179
    invoke-interface {v7, v10, v11, v12, v6}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 180
    .line 181
    .line 182
    move-result-object v6

    .line 183
    check-cast v6, Lxij;

    .line 184
    .line 185
    const-string v7, "Cannot find timer type for loading language model %d"

    .line 186
    .line 187
    iget v5, v5, Lzim;->x:I

    .line 188
    .line 189
    invoke-interface {v6, v7, v5}, Lxij;->u(Ljava/lang/String;I)V

    .line 190
    .line 191
    .line 192
    sget-object v5, Lgbl;->J:Lgbl;

    .line 193
    .line 194
    goto :goto_1

    .line 195
    :cond_6
    sget-object v5, Lgbl;->E:Lgbl;

    .line 196
    .line 197
    goto :goto_1

    .line 198
    :cond_7
    sget-object v5, Lgbl;->I:Lgbl;

    .line 199
    .line 200
    goto :goto_1

    .line 201
    :cond_8
    sget-object v5, Lgbl;->C:Lgbl;

    .line 202
    .line 203
    goto :goto_1

    .line 204
    :cond_9
    sget-object v5, Lgbl;->G:Lgbl;

    .line 205
    .line 206
    goto :goto_1

    .line 207
    :cond_a
    sget-object v5, Lgbl;->H:Lgbl;

    .line 208
    .line 209
    goto :goto_1

    .line 210
    :cond_b
    sget-object v5, Lgbl;->D:Lgbl;

    .line 211
    .line 212
    goto :goto_1

    .line 213
    :cond_c
    sget-object v5, Lgbl;->F:Lgbl;

    .line 214
    .line 215
    :goto_1
    iget v6, v1, Lzin;->e:I

    .line 216
    .line 217
    invoke-static {v6}, Lzim;->b(I)Lzim;

    .line 218
    .line 219
    .line 220
    move-result-object v6

    .line 221
    if-nez v6, :cond_d

    .line 222
    .line 223
    sget-object v6, Lzim;->a:Lzim;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_4

    .line 224
    .line 225
    :cond_d
    iget-object p0, p0, Lgax;->c:Lqii;

    .line 226
    .line 227
    const/4 v7, 0x0

    .line 228
    if-ne v6, v9, :cond_13

    .line 229
    .line 230
    :try_start_1
    iget-object v6, v0, Lgba;->v:Lzcd;

    .line 231
    .line 232
    if-eqz v6, :cond_e

    .line 233
    .line 234
    invoke-virtual {v1}, Laaxe;->q()Laawz;

    .line 235
    .line 236
    .line 237
    move-result-object v9

    .line 238
    invoke-virtual {v9}, Laawz;->O()V

    .line 239
    .line 240
    .line 241
    iget-object v10, v9, Laawz;->b:Laaxe;

    .line 242
    .line 243
    check-cast v10, Lzin;

    .line 244
    .line 245
    invoke-static {v6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 246
    .line 247
    .line 248
    iput-object v6, v10, Lzin;->d:Ljava/lang/Object;

    .line 249
    .line 250
    const/16 v6, 0xf

    .line 251
    .line 252
    iput v6, v10, Lzin;->c:I

    .line 253
    .line 254
    invoke-virtual {v9}, Laawz;->J()Laaxe;

    .line 255
    .line 256
    .line 257
    move-result-object v6

    .line 258
    check-cast v6, Lzin;

    .line 259
    .line 260
    goto :goto_2

    .line 261
    :cond_e
    move-object v6, v1

    .line 262
    :goto_2
    iget-object v9, v0, Lgba;->e:Ljava/lang/Object;

    .line 263
    .line 264
    monitor-enter v9
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_4

    .line 265
    :try_start_2
    invoke-virtual {v0, v2}, Lgba;->v(I)Z

    .line 266
    .line 267
    .line 268
    move-result v2

    .line 269
    if-eqz v2, :cond_f

    .line 270
    .line 271
    monitor-exit v9

    .line 272
    goto/16 :goto_7

    .line 273
    .line 274
    :cond_f
    iget-object v2, v0, Lgba;->g:Lgct;

    .line 275
    .line 276
    invoke-virtual {v2, v6, v5, p0}, Lgct;->g(Lzin;Lqif;Lqii;)Z

    .line 277
    .line 278
    .line 279
    move-result p0

    .line 280
    if-eqz p0, :cond_11

    .line 281
    .line 282
    iget-object p0, v0, Lgba;->b:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 283
    .line 284
    monitor-enter p0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_2

    .line 285
    :try_start_3
    invoke-virtual {v4}, Lxgw;->b()Lxhu;

    .line 286
    .line 287
    .line 288
    move-result-object v2

    .line 289
    check-cast v2, Lxij;

    .line 290
    .line 291
    const-string v4, "com/google/android/apps/inputmethod/libs/delight5/Delight5DecoderWrapper"

    .line 292
    .line 293
    const-string v5, "loadLanguageModel"

    .line 294
    .line 295
    const/16 v6, 0x40f

    .line 296
    .line 297
    invoke-interface {v2, v4, v5, v6, v3}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 298
    .line 299
    .line 300
    move-result-object v2

    .line 301
    check-cast v2, Lxij;

    .line 302
    .line 303
    const-string v3, "Loaded main LM %s.%s"

    .line 304
    .line 305
    iget v4, v1, Lzin;->e:I

    .line 306
    .line 307
    invoke-static {v4}, Lzim;->b(I)Lzim;

    .line 308
    .line 309
    .line 310
    move-result-object v4

    .line 311
    if-nez v4, :cond_10

    .line 312
    .line 313
    sget-object v4, Lzim;->a:Lzim;

    .line 314
    .line 315
    :cond_10
    iget-object v5, v1, Lzin;->i:Ljava/lang/String;

    .line 316
    .line 317
    invoke-interface {v2, v3, v4, v5}, Lxij;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 318
    .line 319
    .line 320
    iget-object v2, v0, Lgba;->f:Ljava/util/List;

    .line 321
    .line 322
    invoke-interface {v2, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 323
    .line 324
    .line 325
    invoke-virtual {p0, v8}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 326
    .line 327
    .line 328
    invoke-virtual {p0}, Ljava/lang/Object;->notifyAll()V

    .line 329
    .line 330
    .line 331
    monitor-exit p0

    .line 332
    goto :goto_4

    .line 333
    :goto_3
    monitor-exit p0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 334
    :try_start_4
    throw v2

    .line 335
    :catchall_0
    move-exception v2

    .line 336
    goto :goto_3

    .line 337
    :cond_11
    iget-object p0, v0, Lgba;->o:Ljava/lang/Object;

    .line 338
    .line 339
    monitor-enter p0
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_2

    .line 340
    :try_start_5
    sget-object v2, Lgba;->a:Lxin;

    .line 341
    .line 342
    invoke-virtual {v2}, Lxgw;->d()Lxhu;

    .line 343
    .line 344
    .line 345
    move-result-object v2

    .line 346
    check-cast v2, Lxij;

    .line 347
    .line 348
    const-string v4, "com/google/android/apps/inputmethod/libs/delight5/Delight5DecoderWrapper"

    .line 349
    .line 350
    const-string v5, "loadLanguageModel"

    .line 351
    .line 352
    const/16 v6, 0x41f

    .line 353
    .line 354
    invoke-interface {v2, v4, v5, v6, v3}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 355
    .line 356
    .line 357
    move-result-object v2

    .line 358
    check-cast v2, Lxij;

    .line 359
    .line 360
    const-string v3, "Failed to load main LM %d.%s"

    .line 361
    .line 362
    iget v4, v1, Lzin;->e:I

    .line 363
    .line 364
    invoke-static {v4}, Lzim;->b(I)Lzim;

    .line 365
    .line 366
    .line 367
    move-result-object v4

    .line 368
    if-nez v4, :cond_12

    .line 369
    .line 370
    sget-object v4, Lzim;->a:Lzim;

    .line 371
    .line 372
    :cond_12
    iget v4, v4, Lzim;->x:I

    .line 373
    .line 374
    iget-object v5, v1, Lzin;->i:Ljava/lang/String;

    .line 375
    .line 376
    invoke-interface {v2, v3, v4, v5}, Lxij;->B(Ljava/lang/String;ILjava/lang/Object;)V

    .line 377
    .line 378
    .line 379
    iput-boolean v8, v0, Lgba;->p:Z

    .line 380
    .line 381
    iget-object v2, v0, Lgba;->h:Lqhw;

    .line 382
    .line 383
    sget-object v3, Lgbi;->e:Lgbi;

    .line 384
    .line 385
    new-array v4, v7, [Ljava/lang/Object;

    .line 386
    .line 387
    invoke-interface {v2, v3, v4}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 388
    .line 389
    .line 390
    iget-object v2, v0, Lgba;->q:Ljava/util/List;

    .line 391
    .line 392
    iget-object v3, v1, Lzin;->i:Ljava/lang/String;

    .line 393
    .line 394
    iget-object v4, v1, Lzin;->j:Ljava/lang/String;

    .line 395
    .line 396
    invoke-static {v3, v4}, Lsla;->b(Ljava/lang/String;Ljava/lang/String;)Ljava/util/Locale;

    .line 397
    .line 398
    .line 399
    move-result-object v3

    .line 400
    invoke-interface {v2, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 401
    .line 402
    .line 403
    monitor-exit p0
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_1

    .line 404
    :goto_4
    :try_start_6
    monitor-exit v9
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_2

    .line 405
    goto/16 :goto_7

    .line 406
    .line 407
    :goto_5
    :try_start_7
    monitor-exit p0
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_1

    .line 408
    :try_start_8
    throw v2

    .line 409
    :catchall_1
    move-exception v2

    .line 410
    goto :goto_5

    .line 411
    :goto_6
    monitor-exit v9
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_2

    .line 412
    :try_start_9
    throw p0

    .line 413
    :catchall_2
    move-exception p0

    .line 414
    goto :goto_6

    .line 415
    :cond_13
    invoke-virtual {v0, v2}, Lgba;->v(I)Z

    .line 416
    .line 417
    .line 418
    move-result v2

    .line 419
    if-nez v2, :cond_18

    .line 420
    .line 421
    iget-object v2, v0, Lgba;->g:Lgct;

    .line 422
    .line 423
    invoke-virtual {v2, v1, v5, p0}, Lgct;->g(Lzin;Lqif;Lqii;)Z

    .line 424
    .line 425
    .line 426
    move-result p0

    .line 427
    if-eqz p0, :cond_16

    .line 428
    .line 429
    sget-object p0, Lgba;->a:Lxin;

    .line 430
    .line 431
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 432
    .line 433
    .line 434
    move-result-object p0

    .line 435
    check-cast p0, Lxij;

    .line 436
    .line 437
    const-string v2, "com/google/android/apps/inputmethod/libs/delight5/Delight5DecoderWrapper"

    .line 438
    .line 439
    const-string v4, "loadLanguageModel"

    .line 440
    .line 441
    const/16 v5, 0x43a

    .line 442
    .line 443
    invoke-interface {p0, v2, v4, v5, v3}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 444
    .line 445
    .line 446
    move-result-object p0

    .line 447
    check-cast p0, Lxij;

    .line 448
    .line 449
    const-string v2, "Loaded dynamic LM %s.%s"

    .line 450
    .line 451
    iget v3, v1, Lzin;->e:I

    .line 452
    .line 453
    invoke-static {v3}, Lzim;->b(I)Lzim;

    .line 454
    .line 455
    .line 456
    move-result-object v3

    .line 457
    if-nez v3, :cond_14

    .line 458
    .line 459
    sget-object v3, Lzim;->a:Lzim;

    .line 460
    .line 461
    :cond_14
    iget-object v4, v1, Lzin;->i:Ljava/lang/String;

    .line 462
    .line 463
    invoke-interface {p0, v2, v3, v4}, Lxij;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 464
    .line 465
    .line 466
    iget p0, v1, Lzin;->e:I

    .line 467
    .line 468
    invoke-static {p0}, Lzim;->b(I)Lzim;

    .line 469
    .line 470
    .line 471
    move-result-object p0

    .line 472
    if-nez p0, :cond_15

    .line 473
    .line 474
    sget-object p0, Lzim;->a:Lzim;

    .line 475
    .line 476
    :cond_15
    sget-object v2, Lzim;->d:Lzim;

    .line 477
    .line 478
    if-ne p0, v2, :cond_18

    .line 479
    .line 480
    invoke-static {v1}, Lgcq;->a(Lzin;)J

    .line 481
    .line 482
    .line 483
    move-result-wide v2

    .line 484
    iget-object p0, v0, Lgba;->h:Lqhw;

    .line 485
    .line 486
    sget-object v4, Lgbi;->i:Lgbi;

    .line 487
    .line 488
    invoke-static {v2, v3}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 489
    .line 490
    .line 491
    move-result-object v2

    .line 492
    new-array v3, v8, [Ljava/lang/Object;

    .line 493
    .line 494
    aput-object v2, v3, v7

    .line 495
    .line 496
    invoke-interface {p0, v4, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 497
    .line 498
    .line 499
    goto :goto_7

    .line 500
    :cond_16
    sget-object p0, Lgba;->a:Lxin;

    .line 501
    .line 502
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 503
    .line 504
    .line 505
    move-result-object p0

    .line 506
    check-cast p0, Lxij;

    .line 507
    .line 508
    const-string v2, "com/google/android/apps/inputmethod/libs/delight5/Delight5DecoderWrapper"

    .line 509
    .line 510
    const-string v4, "loadLanguageModel"

    .line 511
    .line 512
    const/16 v5, 0x441

    .line 513
    .line 514
    invoke-interface {p0, v2, v4, v5, v3}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 515
    .line 516
    .line 517
    move-result-object p0

    .line 518
    check-cast p0, Lxij;

    .line 519
    .line 520
    const-string v2, "Failed to load dynamic LM %d.%s"

    .line 521
    .line 522
    iget v3, v1, Lzin;->e:I

    .line 523
    .line 524
    invoke-static {v3}, Lzim;->b(I)Lzim;

    .line 525
    .line 526
    .line 527
    move-result-object v3

    .line 528
    if-nez v3, :cond_17

    .line 529
    .line 530
    sget-object v3, Lzim;->a:Lzim;

    .line 531
    .line 532
    :cond_17
    iget v3, v3, Lzim;->x:I

    .line 533
    .line 534
    iget-object v4, v1, Lzin;->i:Ljava/lang/String;

    .line 535
    .line 536
    invoke-interface {p0, v2, v3, v4}, Lxij;->B(Ljava/lang/String;ILjava/lang/Object;)V
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_4

    .line 537
    .line 538
    .line 539
    :cond_18
    :goto_7
    iget p0, v1, Lzin;->e:I

    .line 540
    .line 541
    invoke-static {p0}, Lzim;->b(I)Lzim;

    .line 542
    .line 543
    .line 544
    move-result-object p0

    .line 545
    if-nez p0, :cond_19

    .line 546
    .line 547
    sget-object p0, Lzim;->a:Lzim;

    .line 548
    .line 549
    :cond_19
    sget-object v1, Lzim;->b:Lzim;

    .line 550
    .line 551
    if-ne p0, v1, :cond_1a

    .line 552
    .line 553
    iget-object p0, v0, Lgba;->c:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 554
    .line 555
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicInteger;->decrementAndGet()I

    .line 556
    .line 557
    .line 558
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicInteger;->get()I

    .line 559
    .line 560
    .line 561
    iget-object p0, v0, Lgba;->b:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 562
    .line 563
    monitor-enter p0

    .line 564
    :try_start_a
    invoke-virtual {p0}, Ljava/lang/Object;->notifyAll()V

    .line 565
    .line 566
    .line 567
    monitor-exit p0

    .line 568
    goto :goto_9

    .line 569
    :goto_8
    monitor-exit p0
    :try_end_a
    .catchall {:try_start_a .. :try_end_a} :catchall_3

    .line 570
    throw v0

    .line 571
    :catchall_3
    move-exception v0

    .line 572
    goto :goto_8

    .line 573
    :cond_1a
    :goto_9
    return-void

    .line 574
    :catchall_4
    move-exception p0

    .line 575
    iget v1, v1, Lzin;->e:I

    .line 576
    .line 577
    invoke-static {v1}, Lzim;->b(I)Lzim;

    .line 578
    .line 579
    .line 580
    move-result-object v1

    .line 581
    if-nez v1, :cond_1b

    .line 582
    .line 583
    sget-object v1, Lzim;->a:Lzim;

    .line 584
    .line 585
    :cond_1b
    sget-object v2, Lzim;->b:Lzim;

    .line 586
    .line 587
    if-ne v1, v2, :cond_1c

    .line 588
    .line 589
    iget-object v1, v0, Lgba;->c:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 590
    .line 591
    invoke-virtual {v1}, Ljava/util/concurrent/atomic/AtomicInteger;->decrementAndGet()I

    .line 592
    .line 593
    .line 594
    invoke-virtual {v1}, Ljava/util/concurrent/atomic/AtomicInteger;->get()I

    .line 595
    .line 596
    .line 597
    iget-object v0, v0, Lgba;->b:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 598
    .line 599
    monitor-enter v0

    .line 600
    :try_start_b
    invoke-virtual {v0}, Ljava/lang/Object;->notifyAll()V

    .line 601
    .line 602
    .line 603
    monitor-exit v0

    .line 604
    goto :goto_b

    .line 605
    :goto_a
    monitor-exit v0
    :try_end_b
    .catchall {:try_start_b .. :try_end_b} :catchall_5

    .line 606
    throw p0

    .line 607
    :catchall_5
    move-exception p0

    .line 608
    goto :goto_a

    .line 609
    :cond_1c
    :goto_b
    throw p0
.end method
