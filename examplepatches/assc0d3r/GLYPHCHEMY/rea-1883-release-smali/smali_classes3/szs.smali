.class public final synthetic Lszs;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwqz;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Lszs;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lszs;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final apply(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 9

    .line 1
    iget v0, p0, Lszs;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    const/4 v2, 0x3

    .line 5
    const/4 v3, 0x4

    .line 6
    const/4 v4, 0x0

    .line 7
    const/4 v5, 0x0

    .line 8
    packed-switch v0, :pswitch_data_0

    .line 9
    .line 10
    .line 11
    check-cast p1, Landroid/net/Uri;

    .line 12
    .line 13
    if-eqz p1, :cond_d

    .line 14
    .line 15
    iget-object p0, p0, Lszs;->a:Ljava/lang/Object;

    .line 16
    .line 17
    invoke-interface {p0, p1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 18
    .line 19
    .line 20
    return-object v5

    .line 21
    :pswitch_0
    check-cast p1, Ltxq;

    .line 22
    .line 23
    iget-object p0, p0, Lszs;->a:Ljava/lang/Object;

    .line 24
    .line 25
    new-instance v5, Lucf;

    .line 26
    .line 27
    check-cast p0, Ltxq;

    .line 28
    .line 29
    invoke-direct {v5, p0, p1}, Lucf;-><init>(Ltxq;Ltxq;)V

    .line 30
    .line 31
    .line 32
    return-object v5

    .line 33
    :pswitch_1
    check-cast p1, Ljava/lang/Void;

    .line 34
    .line 35
    iget-object p0, p0, Lszs;->a:Ljava/lang/Object;

    .line 36
    .line 37
    check-cast p0, Ltsx;

    .line 38
    .line 39
    invoke-virtual {p0, v1, v5}, Ltsx;->g(ZLjava/lang/Throwable;)V

    .line 40
    .line 41
    .line 42
    return-object v5

    .line 43
    :pswitch_2
    check-cast p1, Ljava/lang/Exception;

    .line 44
    .line 45
    sget-object v0, Ltkn;->a:Lxhg;

    .line 46
    .line 47
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 48
    .line 49
    .line 50
    move-result-object v0

    .line 51
    check-cast v0, Lxhd;

    .line 52
    .line 53
    invoke-interface {v0, p1}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 54
    .line 55
    .line 56
    move-result-object p1

    .line 57
    check-cast p1, Lxhd;

    .line 58
    .line 59
    const-string v0, "com/google/android/libraries/inputmethod/voice/smartdictation/service/spelling/SpeechAlternativesCache"

    .line 60
    .line 61
    const-string v1, "loadAlternativesSpan"

    .line 62
    .line 63
    const/16 v2, 0x3b

    .line 64
    .line 65
    const-string v3, "SpeechAlternativesCache.java"

    .line 66
    .line 67
    invoke-interface {p1, v0, v1, v2, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 68
    .line 69
    .line 70
    move-result-object p1

    .line 71
    check-cast p1, Lxhd;

    .line 72
    .line 73
    const-string v0, "Loading speech alternatives for %s failed [SD]"

    .line 74
    .line 75
    iget-object p0, p0, Lszs;->a:Ljava/lang/Object;

    .line 76
    .line 77
    invoke-interface {p1, v0, p0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 78
    .line 79
    .line 80
    sget-object v5, Ltkm;->a:Ltkm;

    .line 81
    .line 82
    return-object v5

    .line 83
    :pswitch_3
    iget-object p0, p0, Lszs;->a:Ljava/lang/Object;

    .line 84
    .line 85
    invoke-interface {p0, p1}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 86
    .line 87
    .line 88
    move-result-object v5

    .line 89
    return-object v5

    .line 90
    :pswitch_4
    iget-object v5, p0, Lszs;->a:Ljava/lang/Object;

    .line 91
    .line 92
    return-object v5

    .line 93
    :pswitch_5
    check-cast p1, Lvkq;

    .line 94
    .line 95
    new-instance v0, Ljava/util/HashMap;

    .line 96
    .line 97
    invoke-direct {v0}, Ljava/util/HashMap;-><init>()V

    .line 98
    .line 99
    .line 100
    iget-object v1, p1, Lvkq;->d:Laaxu;

    .line 101
    .line 102
    invoke-interface {v1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 103
    .line 104
    .line 105
    move-result-object v1

    .line 106
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 107
    .line 108
    .line 109
    move-result v2

    .line 110
    if-eqz v2, :cond_1

    .line 111
    .line 112
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 113
    .line 114
    .line 115
    move-result-object v2

    .line 116
    check-cast v2, Lvkp;

    .line 117
    .line 118
    invoke-static {v2}, Ltip;->h(Lvkp;)Ljava/lang/String;

    .line 119
    .line 120
    .line 121
    move-result-object v2

    .line 122
    invoke-virtual {v2}, Ljava/lang/String;->isEmpty()Z

    .line 123
    .line 124
    .line 125
    move-result v5

    .line 126
    if-nez v5, :cond_0

    .line 127
    .line 128
    new-instance v5, Ltin;

    .line 129
    .line 130
    sget-object v6, Lkzh;->h:Lkzh;

    .line 131
    .line 132
    invoke-direct {v5, v6, v4, v4}, Ltin;-><init>(Lkzh;IZ)V

    .line 133
    .line 134
    .line 135
    invoke-interface {v0, v2, v5}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 136
    .line 137
    .line 138
    :cond_0
    goto :goto_0

    .line 139
    :cond_1
    iget-object v1, p1, Lvkq;->c:Laaxu;

    .line 140
    .line 141
    invoke-interface {v1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 142
    .line 143
    .line 144
    move-result-object v1

    .line 145
    :goto_1
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 146
    .line 147
    .line 148
    move-result v2

    .line 149
    if-eqz v2, :cond_3

    .line 150
    .line 151
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 152
    .line 153
    .line 154
    move-result-object v2

    .line 155
    check-cast v2, Lvkp;

    .line 156
    .line 157
    invoke-static {v2}, Ltip;->h(Lvkp;)Ljava/lang/String;

    .line 158
    .line 159
    .line 160
    move-result-object v2

    .line 161
    invoke-virtual {v2}, Ljava/lang/String;->isEmpty()Z

    .line 162
    .line 163
    .line 164
    move-result v5

    .line 165
    if-nez v5, :cond_2

    .line 166
    .line 167
    new-instance v5, Ltin;

    .line 168
    .line 169
    sget-object v6, Lkzh;->c:Lkzh;

    .line 170
    .line 171
    invoke-direct {v5, v6, v4, v4}, Ltin;-><init>(Lkzh;IZ)V

    .line 172
    .line 173
    .line 174
    invoke-interface {v0, v2, v5}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 175
    .line 176
    .line 177
    :cond_2
    goto :goto_1

    .line 178
    :cond_3
    iget-object p1, p1, Lvkq;->b:Laaxu;

    .line 179
    .line 180
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 181
    .line 182
    .line 183
    move-result-object p1

    .line 184
    :goto_2
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 185
    .line 186
    .line 187
    move-result v1

    .line 188
    if-eqz v1, :cond_9

    .line 189
    .line 190
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 191
    .line 192
    .line 193
    move-result-object v1

    .line 194
    check-cast v1, Lvkp;

    .line 195
    .line 196
    invoke-static {v1}, Ltip;->h(Lvkp;)Ljava/lang/String;

    .line 197
    .line 198
    .line 199
    move-result-object v2

    .line 200
    invoke-virtual {v2}, Ljava/lang/String;->isEmpty()Z

    .line 201
    .line 202
    .line 203
    move-result v4

    .line 204
    if-nez v4, :cond_8

    .line 205
    .line 206
    new-instance v4, Ltin;

    .line 207
    .line 208
    sget-object v5, Lkzh;->b:Lkzh;

    .line 209
    .line 210
    iget v6, v1, Lvkp;->c:I

    .line 211
    .line 212
    if-ne v6, v3, :cond_5

    .line 213
    .line 214
    if-ne v6, v3, :cond_4

    .line 215
    .line 216
    iget-object v6, v1, Lvkp;->d:Ljava/lang/Object;

    .line 217
    .line 218
    check-cast v6, Lvkm;

    .line 219
    .line 220
    goto :goto_3

    .line 221
    :cond_4
    sget-object v6, Lvkm;->b:Lvkm;

    .line 222
    .line 223
    :goto_3
    iget v6, v6, Lvkm;->d:I

    .line 224
    .line 225
    goto :goto_4

    .line 226
    :cond_5
    iget v6, v1, Lvkp;->f:I

    .line 227
    .line 228
    :goto_4
    iget v7, v1, Lvkp;->c:I

    .line 229
    .line 230
    if-ne v7, v3, :cond_7

    .line 231
    .line 232
    if-ne v7, v3, :cond_6

    .line 233
    .line 234
    iget-object v1, v1, Lvkp;->d:Ljava/lang/Object;

    .line 235
    .line 236
    check-cast v1, Lvkm;

    .line 237
    .line 238
    goto :goto_5

    .line 239
    :cond_6
    sget-object v1, Lvkm;->b:Lvkm;

    .line 240
    .line 241
    :goto_5
    new-instance v7, Laaxn;

    .line 242
    .line 243
    iget-object v1, v1, Lvkm;->e:Laaxl;

    .line 244
    .line 245
    sget-object v8, Lvkm;->a:Laaxm;

    .line 246
    .line 247
    invoke-direct {v7, v1, v8}, Laaxn;-><init>(Laaxl;Laaxm;)V

    .line 248
    .line 249
    .line 250
    goto :goto_6

    .line 251
    :cond_7
    new-instance v7, Laaxn;

    .line 252
    .line 253
    iget-object v1, v1, Lvkp;->g:Laaxl;

    .line 254
    .line 255
    sget-object v8, Lvkp;->a:Laaxm;

    .line 256
    .line 257
    invoke-direct {v7, v1, v8}, Laaxn;-><init>(Laaxl;Laaxm;)V

    .line 258
    .line 259
    .line 260
    :goto_6
    sget-object v1, Labbm;->c:Labbm;

    .line 261
    .line 262
    invoke-interface {v7, v1}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 263
    .line 264
    .line 265
    move-result v1

    .line 266
    invoke-direct {v4, v5, v6, v1}, Ltin;-><init>(Lkzh;IZ)V

    .line 267
    .line 268
    .line 269
    invoke-interface {v0, v2, v4}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 270
    .line 271
    .line 272
    :cond_8
    goto :goto_2

    .line 273
    :cond_9
    iget-object p0, p0, Lszs;->a:Ljava/lang/Object;

    .line 274
    .line 275
    new-instance v5, Ltio;

    .line 276
    .line 277
    invoke-static {v0}, Lwze;->i(Ljava/util/Map;)Lwze;

    .line 278
    .line 279
    .line 280
    move-result-object p1

    .line 281
    check-cast p0, Ltip;

    .line 282
    .line 283
    iget-object p0, p0, Ltip;->i:Lmph;

    .line 284
    .line 285
    invoke-interface {p0}, Lmph;->b()J

    .line 286
    .line 287
    .line 288
    move-result-wide v0

    .line 289
    invoke-direct {v5, p1, v0, v1}, Ltio;-><init>(Lwze;J)V

    .line 290
    .line 291
    .line 292
    return-object v5

    .line 293
    :pswitch_6
    iget-object p0, p0, Lszs;->a:Ljava/lang/Object;

    .line 294
    .line 295
    move-object p1, p0

    .line 296
    check-cast p1, Ltgj;

    .line 297
    .line 298
    iget-object v0, p1, Ltgj;->g:Ljava/lang/Object;

    .line 299
    .line 300
    monitor-enter v0

    .line 301
    :try_start_0
    move-object p1, p0

    .line 302
    check-cast p1, Ltgj;

    .line 303
    .line 304
    iget-object p1, p1, Ltgj;->i:Ltge;

    .line 305
    .line 306
    sget-object v1, Ltge;->d:Ltge;

    .line 307
    .line 308
    invoke-virtual {p1, v1}, Ltge;->equals(Ljava/lang/Object;)Z

    .line 309
    .line 310
    .line 311
    move-result p1

    .line 312
    if-eqz p1, :cond_a

    .line 313
    .line 314
    sget-object p1, Ltge;->e:Ltge;

    .line 315
    .line 316
    check-cast p0, Ltgj;

    .line 317
    .line 318
    iput-object p1, p0, Ltgj;->i:Ltge;

    .line 319
    .line 320
    monitor-exit v0

    .line 321
    return-object v5

    .line 322
    :cond_a
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 323
    .line 324
    invoke-direct {p0}, Ljava/lang/IllegalStateException;-><init>()V

    .line 325
    .line 326
    .line 327
    throw p0

    .line 328
    :goto_7
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 329
    throw p0

    .line 330
    :catchall_0
    move-exception p0

    .line 331
    goto :goto_7

    .line 332
    :pswitch_7
    check-cast p1, Ljava/lang/Void;

    .line 333
    .line 334
    iget-object p0, p0, Lszs;->a:Ljava/lang/Object;

    .line 335
    .line 336
    sget-object p1, Ltfy;->a:Ltfy;

    .line 337
    .line 338
    check-cast p0, Ltfz;

    .line 339
    .line 340
    iget-object p0, p0, Ltfz;->m:Ljava/util/concurrent/atomic/AtomicReference;

    .line 341
    .line 342
    invoke-virtual {p0, p1}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 343
    .line 344
    .line 345
    return-object v5

    .line 346
    :pswitch_8
    check-cast p1, Ljava/lang/Void;

    .line 347
    .line 348
    iget-object p0, p0, Lszs;->a:Ljava/lang/Object;

    .line 349
    .line 350
    sget-object p1, Ltfy;->b:Ltfy;

    .line 351
    .line 352
    check-cast p0, Ltfz;

    .line 353
    .line 354
    iget-object v0, p0, Ltfz;->m:Ljava/util/concurrent/atomic/AtomicReference;

    .line 355
    .line 356
    invoke-virtual {v0, p1}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 357
    .line 358
    .line 359
    invoke-virtual {p0}, Ltfz;->j()V

    .line 360
    .line 361
    .line 362
    return-object v5

    .line 363
    :pswitch_9
    check-cast p1, Ljava/lang/IllegalStateException;

    .line 364
    .line 365
    iget-object p0, p0, Lszs;->a:Ljava/lang/Object;

    .line 366
    .line 367
    check-cast p0, Ltfx;

    .line 368
    .line 369
    iget-boolean p0, p0, Ltfx;->p:Z

    .line 370
    .line 371
    if-nez p0, :cond_d

    .line 372
    .line 373
    throw p1

    .line 374
    :pswitch_a
    check-cast p1, Ljava/util/concurrent/CancellationException;

    .line 375
    .line 376
    iget-object p0, p0, Lszs;->a:Ljava/lang/Object;

    .line 377
    .line 378
    check-cast p0, Ltfx;

    .line 379
    .line 380
    iget-boolean p0, p0, Ltfx;->p:Z

    .line 381
    .line 382
    if-nez p0, :cond_d

    .line 383
    .line 384
    throw p1

    .line 385
    :pswitch_b
    check-cast p1, Ljava/lang/Exception;

    .line 386
    .line 387
    sget-object v0, Ltca;->a:Lxhg;

    .line 388
    .line 389
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 390
    .line 391
    .line 392
    move-result-object v0

    .line 393
    check-cast v0, Lxhd;

    .line 394
    .line 395
    invoke-interface {v0, p1}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 396
    .line 397
    .line 398
    move-result-object p1

    .line 399
    check-cast p1, Lxhd;

    .line 400
    .line 401
    const-string v0, "com/google/android/libraries/inputmethod/voice/smartdictation/service/keyboardui/suggestions/emoji/impl/EmojiPredictionServiceImpl"

    .line 402
    .line 403
    const-string v1, "predictEmojis"

    .line 404
    .line 405
    const/16 v3, 0x5d

    .line 406
    .line 407
    const-string v4, "EmojiPredictionServiceImpl.java"

    .line 408
    .line 409
    invoke-interface {p1, v0, v1, v3, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 410
    .line 411
    .line 412
    move-result-object p1

    .line 413
    check-cast p1, Lxhd;

    .line 414
    .line 415
    const-string v0, "Failed to retrieve predicted emojis from Gboard. [SD]"

    .line 416
    .line 417
    invoke-interface {p1, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 418
    .line 419
    .line 420
    iget-object p0, p0, Lszs;->a:Ljava/lang/Object;

    .line 421
    .line 422
    check-cast p0, Ltca;

    .line 423
    .line 424
    iget-object p0, p0, Ltca;->c:Ltea;

    .line 425
    .line 426
    invoke-interface {p0, v2}, Ltea;->I(I)V

    .line 427
    .line 428
    .line 429
    sget-object v5, Lkze;->a:Lkze;

    .line 430
    .line 431
    return-object v5

    .line 432
    :pswitch_c
    check-cast p1, Ljava/lang/Exception;

    .line 433
    .line 434
    sget-object v0, Ltca;->a:Lxhg;

    .line 435
    .line 436
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 437
    .line 438
    .line 439
    move-result-object v0

    .line 440
    check-cast v0, Lxhd;

    .line 441
    .line 442
    invoke-interface {v0, p1}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 443
    .line 444
    .line 445
    move-result-object p1

    .line 446
    check-cast p1, Lxhd;

    .line 447
    .line 448
    const-string v0, "com/google/android/libraries/inputmethod/voice/smartdictation/service/keyboardui/suggestions/emoji/impl/EmojiPredictionServiceImpl"

    .line 449
    .line 450
    const-string v1, "getConceptEmojis"

    .line 451
    .line 452
    const/16 v2, 0x7a

    .line 453
    .line 454
    const-string v4, "EmojiPredictionServiceImpl.java"

    .line 455
    .line 456
    invoke-interface {p1, v0, v1, v2, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 457
    .line 458
    .line 459
    move-result-object p1

    .line 460
    check-cast p1, Lxhd;

    .line 461
    .line 462
    const-string v0, "Failed to retrieve concept emojis from Gboard. [SD]"

    .line 463
    .line 464
    invoke-interface {p1, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 465
    .line 466
    .line 467
    iget-object p0, p0, Lszs;->a:Ljava/lang/Object;

    .line 468
    .line 469
    check-cast p0, Ltca;

    .line 470
    .line 471
    iget-object p0, p0, Ltca;->c:Ltea;

    .line 472
    .line 473
    invoke-interface {p0, v3}, Ltea;->I(I)V

    .line 474
    .line 475
    .line 476
    sget-object v5, Lkxu;->a:Lkxu;

    .line 477
    .line 478
    return-object v5

    .line 479
    :pswitch_d
    check-cast p1, Ljava/lang/Exception;

    .line 480
    .line 481
    sget-object v0, Ltca;->a:Lxhg;

    .line 482
    .line 483
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 484
    .line 485
    .line 486
    move-result-object v0

    .line 487
    check-cast v0, Lxhd;

    .line 488
    .line 489
    invoke-interface {v0, p1}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 490
    .line 491
    .line 492
    move-result-object p1

    .line 493
    check-cast p1, Lxhd;

    .line 494
    .line 495
    const-string v0, "com/google/android/libraries/inputmethod/voice/smartdictation/service/keyboardui/suggestions/emoji/impl/EmojiPredictionServiceImpl"

    .line 496
    .line 497
    const-string v1, "setEmojiPreferenceForConcept"

    .line 498
    .line 499
    const/16 v2, 0x98

    .line 500
    .line 501
    const-string v3, "EmojiPredictionServiceImpl.java"

    .line 502
    .line 503
    invoke-interface {p1, v0, v1, v2, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 504
    .line 505
    .line 506
    move-result-object p1

    .line 507
    check-cast p1, Lxhd;

    .line 508
    .line 509
    const-string v0, "Failed to set emoji concept preference in Gboard. [SD]"

    .line 510
    .line 511
    invoke-interface {p1, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 512
    .line 513
    .line 514
    iget-object p0, p0, Lszs;->a:Ljava/lang/Object;

    .line 515
    .line 516
    check-cast p0, Ltca;

    .line 517
    .line 518
    iget-object p0, p0, Ltca;->c:Ltea;

    .line 519
    .line 520
    const/4 p1, 0x5

    .line 521
    invoke-interface {p0, p1}, Ltea;->I(I)V

    .line 522
    .line 523
    .line 524
    sget-object v5, Laawr;->a:Laawr;

    .line 525
    .line 526
    return-object v5

    .line 527
    :pswitch_e
    iget-object p0, p0, Lszs;->a:Ljava/lang/Object;

    .line 528
    .line 529
    check-cast p0, Ltca;

    .line 530
    .line 531
    iget-object v0, p0, Ltca;->g:Lylb;

    .line 532
    .line 533
    move-object v5, p1

    .line 534
    check-cast v5, Laawr;

    .line 535
    .line 536
    invoke-virtual {v0}, Lylb;->p()V

    .line 537
    .line 538
    .line 539
    iget-object p1, p0, Ltca;->h:Lylb;

    .line 540
    .line 541
    invoke-virtual {p1}, Lylb;->p()V

    .line 542
    .line 543
    .line 544
    iget-object p0, p0, Ltca;->i:Lylb;

    .line 545
    .line 546
    invoke-virtual {p0}, Lylb;->p()V

    .line 547
    .line 548
    .line 549
    return-object v5

    .line 550
    :pswitch_f
    check-cast p1, Ljava/lang/Exception;

    .line 551
    .line 552
    sget-object v0, Ltca;->a:Lxhg;

    .line 553
    .line 554
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 555
    .line 556
    .line 557
    move-result-object v0

    .line 558
    check-cast v0, Lxhd;

    .line 559
    .line 560
    invoke-interface {v0, p1}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 561
    .line 562
    .line 563
    move-result-object p1

    .line 564
    check-cast p1, Lxhd;

    .line 565
    .line 566
    const-string v0, "com/google/android/libraries/inputmethod/voice/smartdictation/service/keyboardui/suggestions/emoji/impl/EmojiPredictionServiceImpl"

    .line 567
    .line 568
    const-string v1, "searchEmoji"

    .line 569
    .line 570
    const/16 v2, 0xb2

    .line 571
    .line 572
    const-string v3, "EmojiPredictionServiceImpl.java"

    .line 573
    .line 574
    invoke-interface {p1, v0, v1, v2, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 575
    .line 576
    .line 577
    move-result-object p1

    .line 578
    check-cast p1, Lxhd;

    .line 579
    .line 580
    const-string v0, "Failed to query emojis from Gboard. [SD]"

    .line 581
    .line 582
    invoke-interface {p1, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 583
    .line 584
    .line 585
    iget-object p0, p0, Lszs;->a:Ljava/lang/Object;

    .line 586
    .line 587
    check-cast p0, Ltca;

    .line 588
    .line 589
    iget-object p0, p0, Ltca;->c:Ltea;

    .line 590
    .line 591
    const/4 p1, 0x6

    .line 592
    invoke-interface {p0, p1}, Ltea;->I(I)V

    .line 593
    .line 594
    .line 595
    sget-object v5, Lkzj;->a:Lkzj;

    .line 596
    .line 597
    return-object v5

    .line 598
    :pswitch_10
    move-object v5, p1

    .line 599
    check-cast v5, Lj$/util/Optional;

    .line 600
    .line 601
    sget-object p1, Ltai;->a:Lxhg;

    .line 602
    .line 603
    invoke-virtual {v5}, Lj$/util/Optional;->isPresent()Z

    .line 604
    .line 605
    .line 606
    move-result p1

    .line 607
    if-eqz p1, :cond_d

    .line 608
    .line 609
    iget-object p0, p0, Lszs;->a:Ljava/lang/Object;

    .line 610
    .line 611
    invoke-virtual {v5}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 612
    .line 613
    .line 614
    move-result-object p1

    .line 615
    check-cast p1, Ltbq;

    .line 616
    .line 617
    iget-object p1, p1, Ltbq;->b:Ljava/util/List;

    .line 618
    .line 619
    invoke-static {p1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 620
    .line 621
    .line 622
    move-result-object p1

    .line 623
    new-instance v0, Lsqm;

    .line 624
    .line 625
    const/16 v1, 0x10

    .line 626
    .line 627
    invoke-direct {v0, v1}, Lsqm;-><init>(I)V

    .line 628
    .line 629
    .line 630
    invoke-interface {p1, v0}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 631
    .line 632
    .line 633
    move-result-object p1

    .line 634
    sget-object v0, Lwwd;->a:Lj$/util/stream/Collector;

    .line 635
    .line 636
    invoke-interface {p1, v0}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 637
    .line 638
    .line 639
    move-result-object p1

    .line 640
    check-cast p1, Lwyx;

    .line 641
    .line 642
    check-cast p0, Ltaq;

    .line 643
    .line 644
    iget-object p0, p0, Ltaq;->j:Lwyx;

    .line 645
    .line 646
    invoke-static {p0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 647
    .line 648
    .line 649
    move-result-object p0

    .line 650
    new-instance v2, Lsqm;

    .line 651
    .line 652
    invoke-direct {v2, v1}, Lsqm;-><init>(I)V

    .line 653
    .line 654
    .line 655
    invoke-interface {p0, v2}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 656
    .line 657
    .line 658
    move-result-object p0

    .line 659
    invoke-interface {p0, v0}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 660
    .line 661
    .line 662
    move-result-object p0

    .line 663
    check-cast p0, Lwyx;

    .line 664
    .line 665
    invoke-static {p1, p0}, Lwcs;->ae(Ljava/util/List;Ljava/lang/Object;)Z

    .line 666
    .line 667
    .line 668
    move-result p0

    .line 669
    if-eqz p0, :cond_d

    .line 670
    .line 671
    sget-object p0, Ltai;->a:Lxhg;

    .line 672
    .line 673
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 674
    .line 675
    .line 676
    move-result-object p0

    .line 677
    check-cast p0, Lxhd;

    .line 678
    .line 679
    const-string p1, "com/google/android/libraries/inputmethod/voice/smartdictation/service/keyboardui/KeyboardUiManagerImpl"

    .line 680
    .line 681
    const-string v0, "provideIdleUiData"

    .line 682
    .line 683
    const/16 v1, 0x340

    .line 684
    .line 685
    const-string v2, "KeyboardUiManagerImpl.java"

    .line 686
    .line 687
    invoke-interface {p0, p1, v0, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 688
    .line 689
    .line 690
    move-result-object p0

    .line 691
    check-cast p0, Lxhd;

    .line 692
    .line 693
    const-string p1, "Suppressing idle UI update with identical suggestions. [SD]"

    .line 694
    .line 695
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 696
    .line 697
    .line 698
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 699
    .line 700
    .line 701
    move-result-object v5

    .line 702
    return-object v5

    .line 703
    :pswitch_11
    check-cast p1, Lkzu;

    .line 704
    .line 705
    iget v0, p1, Lkzu;->d:I

    .line 706
    .line 707
    int-to-long v2, v0

    .line 708
    iget-object p0, p0, Lszs;->a:Ljava/lang/Object;

    .line 709
    .line 710
    check-cast p0, Lszu;

    .line 711
    .line 712
    iget-wide v5, p0, Lszu;->b:J

    .line 713
    .line 714
    cmp-long v0, v2, v5

    .line 715
    .line 716
    if-ltz v0, :cond_b

    .line 717
    .line 718
    iget-boolean v0, p1, Lkzu;->c:Z

    .line 719
    .line 720
    if-nez v0, :cond_b

    .line 721
    .line 722
    iget p1, p1, Lkzu;->b:I

    .line 723
    .line 724
    int-to-long v2, p1

    .line 725
    iget-wide p0, p0, Lszu;->c:J

    .line 726
    .line 727
    cmp-long p0, v2, p0

    .line 728
    .line 729
    if-ltz p0, :cond_c

    .line 730
    .line 731
    :cond_b
    move v1, v4

    .line 732
    :cond_c
    invoke-static {v1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 733
    .line 734
    .line 735
    move-result-object v5

    .line 736
    goto :goto_8

    .line 737
    :pswitch_12
    move-object v5, p1

    .line 738
    check-cast v5, Ljava/lang/Void;

    .line 739
    .line 740
    sget-object p1, Leta;->a:Leta;

    .line 741
    .line 742
    invoke-virtual {p1}, Laaxe;->n()Laawz;

    .line 743
    .line 744
    .line 745
    move-result-object p1

    .line 746
    sget-object v0, Leth;->a:Leth;

    .line 747
    .line 748
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 749
    .line 750
    .line 751
    move-result-object v0

    .line 752
    invoke-virtual {v0}, Laawz;->O()V

    .line 753
    .line 754
    .line 755
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 756
    .line 757
    check-cast v1, Leth;

    .line 758
    .line 759
    invoke-static {v2}, La;->ar(I)I

    .line 760
    .line 761
    .line 762
    move-result v2

    .line 763
    iput v2, v1, Leth;->b:I

    .line 764
    .line 765
    invoke-virtual {p1}, Laawz;->O()V

    .line 766
    .line 767
    .line 768
    iget-object v1, p1, Laawz;->b:Laaxe;

    .line 769
    .line 770
    check-cast v1, Leta;

    .line 771
    .line 772
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 773
    .line 774
    .line 775
    move-result-object v0

    .line 776
    check-cast v0, Leth;

    .line 777
    .line 778
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 779
    .line 780
    .line 781
    iput-object v0, v1, Leta;->c:Ljava/lang/Object;

    .line 782
    .line 783
    const/16 v0, 0xe

    .line 784
    .line 785
    iput v0, v1, Leta;->b:I

    .line 786
    .line 787
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 788
    .line 789
    .line 790
    move-result-object p1

    .line 791
    check-cast p1, Leta;

    .line 792
    .line 793
    iget-object p0, p0, Lszs;->a:Ljava/lang/Object;

    .line 794
    .line 795
    check-cast p0, Lsxy;

    .line 796
    .line 797
    iget-object p0, p0, Lsxy;->v:Llhc;

    .line 798
    .line 799
    invoke-virtual {p0, p1}, Llhc;->V(Leta;)V

    .line 800
    .line 801
    .line 802
    goto :goto_8

    .line 803
    :pswitch_13
    check-cast p1, Lkzv;

    .line 804
    .line 805
    iget-object p0, p0, Lszs;->a:Ljava/lang/Object;

    .line 806
    .line 807
    check-cast p0, Labau;

    .line 808
    .line 809
    invoke-virtual {p0}, Labau;->a()I

    .line 810
    .line 811
    .line 812
    move-result p0

    .line 813
    sget-object v5, Lkzu;->a:Lkzu;

    .line 814
    .line 815
    iget-object p1, p1, Lkzv;->b:Laayf;

    .line 816
    .line 817
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 818
    .line 819
    .line 820
    move-result-object p0

    .line 821
    invoke-interface {p1, p0}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 822
    .line 823
    .line 824
    move-result-object p0

    .line 825
    check-cast p0, Lkzu;

    .line 826
    .line 827
    if-eqz p0, :cond_d

    .line 828
    .line 829
    move-object v5, p0

    .line 830
    :cond_d
    :goto_8
    return-object v5

    .line 831
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_13
        :pswitch_12
        :pswitch_11
        :pswitch_10
        :pswitch_f
        :pswitch_e
        :pswitch_d
        :pswitch_c
        :pswitch_b
        :pswitch_a
        :pswitch_9
        :pswitch_8
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method
