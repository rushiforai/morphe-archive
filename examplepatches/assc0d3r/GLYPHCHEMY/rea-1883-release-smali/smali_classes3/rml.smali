.class public final synthetic Lrml;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lacxs;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p3, p0, Lrml;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lrml;->a:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Lrml;->b:Ljava/lang/Object;

    .line 9
    .line 10
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V
    .locals 0

    .line 11
    iput p3, p0, Lrml;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lrml;->b:Ljava/lang/Object;

    iput-object p2, p0, Lrml;->a:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 21

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget v1, v0, Lrml;->$cid:I

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    const/4 v3, 0x2

    .line 7
    const/4 v4, 0x1

    .line 8
    packed-switch v1, :pswitch_data_0

    .line 9
    .line 10
    .line 11
    move-object/from16 v1, p1

    .line 12
    .line 13
    check-cast v1, Ljava/io/IOException;

    .line 14
    .line 15
    const-string v2, "it"

    .line 16
    .line 17
    invoke-static {v1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 18
    .line 19
    .line 20
    iget-object v1, v0, Lrml;->b:Ljava/lang/Object;

    .line 21
    .line 22
    iget-object v2, v0, Lrml;->a:Ljava/lang/Object;

    .line 23
    .line 24
    monitor-enter v2

    .line 25
    goto/16 :goto_7

    .line 26
    .line 27
    :pswitch_0
    move-object/from16 v1, p1

    .line 28
    .line 29
    check-cast v1, Ljava/lang/Throwable;

    .line 30
    .line 31
    iget-object v2, v0, Lrml;->a:Ljava/lang/Object;

    .line 32
    .line 33
    if-nez v1, :cond_0

    .line 34
    .line 35
    iget-object v0, v0, Lrml;->b:Ljava/lang/Object;

    .line 36
    .line 37
    invoke-interface {v0}, Ladco;->b()Ljava/lang/Object;

    .line 38
    .line 39
    .line 40
    move-result-object v0

    .line 41
    check-cast v2, Ladkt;

    .line 42
    .line 43
    invoke-virtual {v2, v0}, Ladkt;->a(Ljava/lang/Object;)V

    .line 44
    .line 45
    .line 46
    goto :goto_0

    .line 47
    :cond_0
    check-cast v2, Ladkt;

    .line 48
    .line 49
    invoke-virtual {v2, v1}, Ladkt;->c(Ljava/lang/Throwable;)V

    .line 50
    .line 51
    .line 52
    :goto_0
    sget-object v0, Lactx;->a:Lactx;

    .line 53
    .line 54
    return-object v0

    .line 55
    :pswitch_1
    move-object/from16 v1, p1

    .line 56
    .line 57
    check-cast v1, Ljava/lang/Throwable;

    .line 58
    .line 59
    iget-object v1, v0, Lrml;->a:Ljava/lang/Object;

    .line 60
    .line 61
    check-cast v1, Ladfp;

    .line 62
    .line 63
    iget-object v1, v1, Ladfp;->a:Landroid/os/Handler;

    .line 64
    .line 65
    iget-object v0, v0, Lrml;->b:Ljava/lang/Object;

    .line 66
    .line 67
    invoke-virtual {v1, v0}, Landroid/os/Handler;->removeCallbacks(Ljava/lang/Runnable;)V

    .line 68
    .line 69
    .line 70
    sget-object v0, Lactx;->a:Lactx;

    .line 71
    .line 72
    return-object v0

    .line 73
    :pswitch_2
    move-object/from16 v1, p1

    .line 74
    .line 75
    check-cast v1, Lwkh;

    .line 76
    .line 77
    const-string v3, "$this$keyframeSequence"

    .line 78
    .line 79
    invoke-static {v1, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 80
    .line 81
    .line 82
    iget-object v3, v0, Lrml;->b:Ljava/lang/Object;

    .line 83
    .line 84
    move-object v4, v3

    .line 85
    check-cast v4, Lwkg;

    .line 86
    .line 87
    iget-object v5, v4, Lwkg;->b:Lswn;

    .line 88
    .line 89
    iput-object v2, v1, Lwkg;->b:Lswn;

    .line 90
    .line 91
    iget-boolean v4, v4, Lwkg;->a:Z

    .line 92
    .line 93
    iput-boolean v4, v1, Lwkg;->a:Z

    .line 94
    .line 95
    check-cast v3, Lwkh;

    .line 96
    .line 97
    invoke-virtual {v3}, Lwkh;->a()Ljava/util/List;

    .line 98
    .line 99
    .line 100
    move-result-object v3

    .line 101
    invoke-interface {v3}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 102
    .line 103
    .line 104
    move-result-object v3

    .line 105
    :goto_1
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 106
    .line 107
    .line 108
    move-result v4

    .line 109
    if-eqz v4, :cond_1

    .line 110
    .line 111
    iget-object v4, v0, Lrml;->a:Ljava/lang/Object;

    .line 112
    .line 113
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 114
    .line 115
    .line 116
    move-result-object v5

    .line 117
    check-cast v5, Lwkl;

    .line 118
    .line 119
    iget-wide v7, v5, Lwkj;->a:J

    .line 120
    .line 121
    iget-wide v9, v5, Lwkj;->b:J

    .line 122
    .line 123
    iget-object v11, v5, Lwkj;->c:Lbax;

    .line 124
    .line 125
    new-instance v12, Lrml;

    .line 126
    .line 127
    const/4 v6, 0x6

    .line 128
    invoke-direct {v12, v5, v4, v6, v2}, Lrml;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 129
    .line 130
    .line 131
    const-string v4, "easing"

    .line 132
    .line 133
    invoke-static {v11, v4}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 134
    .line 135
    .line 136
    new-instance v6, Lwkk;

    .line 137
    .line 138
    invoke-direct/range {v6 .. v11}, Lwkk;-><init>(JJLbax;)V

    .line 139
    .line 140
    .line 141
    invoke-interface {v12, v6}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 142
    .line 143
    .line 144
    iget-object v4, v1, Lwkh;->c:Ljava/util/List;

    .line 145
    .line 146
    new-instance v7, Lwki;

    .line 147
    .line 148
    iget-wide v8, v6, Lwkj;->a:J

    .line 149
    .line 150
    iget-wide v10, v6, Lwkj;->b:J

    .line 151
    .line 152
    iget-object v12, v6, Lwkj;->c:Lbax;

    .line 153
    .line 154
    iget-object v13, v6, Lwkk;->d:Ljava/util/List;

    .line 155
    .line 156
    invoke-direct/range {v7 .. v13}, Lwki;-><init>(JJLbax;Ljava/util/List;)V

    .line 157
    .line 158
    .line 159
    invoke-interface {v4, v7}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 160
    .line 161
    .line 162
    goto :goto_1

    .line 163
    :cond_1
    sget-object v0, Lactx;->a:Lactx;

    .line 164
    .line 165
    return-object v0

    .line 166
    :pswitch_3
    move-object/from16 v1, p1

    .line 167
    .line 168
    check-cast v1, Lwkk;

    .line 169
    .line 170
    const-string v2, "$this$transition"

    .line 171
    .line 172
    invoke-static {v1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 173
    .line 174
    .line 175
    iget-object v2, v0, Lrml;->b:Ljava/lang/Object;

    .line 176
    .line 177
    check-cast v2, Lwkl;

    .line 178
    .line 179
    iget-object v3, v2, Lwkl;->e:Lwjn;

    .line 180
    .line 181
    invoke-virtual {v3}, Lwjn;->a()Ljava/util/Map;

    .line 182
    .line 183
    .line 184
    move-result-object v3

    .line 185
    new-instance v5, Ljava/util/LinkedHashMap;

    .line 186
    .line 187
    invoke-direct {v5}, Ljava/util/LinkedHashMap;-><init>()V

    .line 188
    .line 189
    .line 190
    invoke-interface {v3}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 191
    .line 192
    .line 193
    move-result-object v3

    .line 194
    invoke-interface {v3}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 195
    .line 196
    .line 197
    move-result-object v3

    .line 198
    :goto_2
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 199
    .line 200
    .line 201
    move-result v6

    .line 202
    if-eqz v6, :cond_4

    .line 203
    .line 204
    iget-object v6, v0, Lrml;->a:Ljava/lang/Object;

    .line 205
    .line 206
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 207
    .line 208
    .line 209
    move-result-object v7

    .line 210
    check-cast v7, Ljava/util/Map$Entry;

    .line 211
    .line 212
    if-eqz v6, :cond_2

    .line 213
    .line 214
    invoke-interface {v7}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 215
    .line 216
    .line 217
    move-result-object v8

    .line 218
    invoke-interface {v6, v8}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 219
    .line 220
    .line 221
    move-result v6

    .line 222
    goto :goto_3

    .line 223
    :cond_2
    move v6, v4

    .line 224
    :goto_3
    if-eqz v6, :cond_3

    .line 225
    .line 226
    invoke-interface {v7}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 227
    .line 228
    .line 229
    move-result-object v6

    .line 230
    invoke-interface {v7}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 231
    .line 232
    .line 233
    move-result-object v7

    .line 234
    invoke-interface {v5, v6, v7}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 235
    .line 236
    .line 237
    :cond_3
    goto :goto_2

    .line 238
    :cond_4
    new-instance v0, Ljava/util/ArrayList;

    .line 239
    .line 240
    invoke-interface {v5}, Ljava/util/Map;->size()I

    .line 241
    .line 242
    .line 243
    move-result v3

    .line 244
    invoke-direct {v0, v3}, Ljava/util/ArrayList;-><init>(I)V

    .line 245
    .line 246
    .line 247
    invoke-interface {v5}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 248
    .line 249
    .line 250
    move-result-object v3

    .line 251
    invoke-interface {v3}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 252
    .line 253
    .line 254
    move-result-object v3

    .line 255
    :goto_4
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 256
    .line 257
    .line 258
    move-result v4

    .line 259
    if-eqz v4, :cond_6

    .line 260
    .line 261
    iget-object v4, v2, Lwkl;->f:Ljava/util/Map;

    .line 262
    .line 263
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 264
    .line 265
    .line 266
    move-result-object v5

    .line 267
    check-cast v5, Ljava/util/Map$Entry;

    .line 268
    .line 269
    invoke-interface {v5}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 270
    .line 271
    .line 272
    move-result-object v6

    .line 273
    invoke-interface {v4, v6}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 274
    .line 275
    .line 276
    move-result-object v4

    .line 277
    check-cast v4, Lbax;

    .line 278
    .line 279
    if-nez v4, :cond_5

    .line 280
    .line 281
    sget-object v6, Lwly;->a:Lwlp;

    .line 282
    .line 283
    sget-object v6, Lwly;->bC:Ljava/util/Set;

    .line 284
    .line 285
    invoke-interface {v5}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 286
    .line 287
    .line 288
    move-result-object v7

    .line 289
    invoke-static {v6, v7}, Lzws;->bl(Ljava/lang/Iterable;Ljava/lang/Object;)Z

    .line 290
    .line 291
    .line 292
    move-result v6

    .line 293
    if-eqz v6, :cond_5

    .line 294
    .line 295
    sget-object v4, Lwkl;->d:Lbax;

    .line 296
    .line 297
    :cond_5
    new-instance v6, Lwke;

    .line 298
    .line 299
    invoke-interface {v5}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 300
    .line 301
    .line 302
    move-result-object v7

    .line 303
    const-string v8, "null cannot be cast to non-null type com.google.android.shaderlib.energyeffects.shader.Uniform<kotlin.Any>"

    .line 304
    .line 305
    invoke-static {v7, v8}, Lacyo;->d(Ljava/lang/Object;Ljava/lang/String;)V

    .line 306
    .line 307
    .line 308
    check-cast v7, Lwma;

    .line 309
    .line 310
    invoke-interface {v5}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 311
    .line 312
    .line 313
    move-result-object v5

    .line 314
    const-string v8, "null cannot be cast to non-null type kotlin.Any"

    .line 315
    .line 316
    invoke-static {v5, v8}, Lacyo;->d(Ljava/lang/Object;Ljava/lang/String;)V

    .line 317
    .line 318
    .line 319
    invoke-direct {v6, v7, v5, v4}, Lwke;-><init>(Lwma;Ljava/lang/Object;Lbax;)V

    .line 320
    .line 321
    .line 322
    invoke-interface {v0, v6}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 323
    .line 324
    .line 325
    goto :goto_4

    .line 326
    :cond_6
    iget-object v1, v1, Lwkk;->d:Ljava/util/List;

    .line 327
    .line 328
    invoke-interface {v1, v0}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 329
    .line 330
    .line 331
    sget-object v0, Lactx;->a:Lactx;

    .line 332
    .line 333
    return-object v0

    .line 334
    :pswitch_4
    move-object/from16 v1, p1

    .line 335
    .line 336
    check-cast v1, Lvgu;

    .line 337
    .line 338
    const-string v2, "it"

    .line 339
    .line 340
    invoke-static {v1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 341
    .line 342
    .line 343
    invoke-static {}, Lvmf;->c()V

    .line 344
    .line 345
    .line 346
    invoke-virtual {v1}, Lvgu;->ordinal()I

    .line 347
    .line 348
    .line 349
    move-result v2

    .line 350
    iget-object v5, v0, Lrml;->b:Ljava/lang/Object;

    .line 351
    .line 352
    if-eqz v2, :cond_9

    .line 353
    .line 354
    if-eq v2, v4, :cond_9

    .line 355
    .line 356
    if-eq v2, v3, :cond_8

    .line 357
    .line 358
    const/4 v3, 0x3

    .line 359
    if-ne v2, v3, :cond_7

    .line 360
    .line 361
    move-object v2, v5

    .line 362
    check-cast v2, Lvgw;

    .line 363
    .line 364
    iget-object v2, v2, Lvgw;->d:Lj$/time/Duration;

    .line 365
    .line 366
    goto :goto_5

    .line 367
    :cond_7
    new-instance v0, Lacti;

    .line 368
    .line 369
    invoke-direct {v0}, Lacti;-><init>()V

    .line 370
    .line 371
    .line 372
    throw v0

    .line 373
    :cond_8
    move-object v2, v5

    .line 374
    check-cast v2, Lvgw;

    .line 375
    .line 376
    iget-object v2, v2, Lvgw;->c:Lj$/time/Duration;

    .line 377
    .line 378
    goto :goto_5

    .line 379
    :cond_9
    move-object v2, v5

    .line 380
    check-cast v2, Lvgw;

    .line 381
    .line 382
    iget-object v2, v2, Lvgw;->b:Lj$/time/Duration;

    .line 383
    .line 384
    :goto_5
    iget-object v0, v0, Lrml;->a:Ljava/lang/Object;

    .line 385
    .line 386
    const-string v3, "<set-?>"

    .line 387
    .line 388
    invoke-static {v2, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 389
    .line 390
    .line 391
    check-cast v0, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;

    .line 392
    .line 393
    iput-object v2, v0, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;->g:Lj$/time/Duration;

    .line 394
    .line 395
    check-cast v5, Lvgw;

    .line 396
    .line 397
    iget-object v0, v5, Lvgw;->f:Lvgu;

    .line 398
    .line 399
    invoke-virtual {v5, v0, v1}, Lvgw;->d(Lvgu;Lvgu;)V

    .line 400
    .line 401
    .line 402
    iput-object v1, v5, Lvgw;->f:Lvgu;

    .line 403
    .line 404
    sget-object v0, Lactx;->a:Lactx;

    .line 405
    .line 406
    return-object v0

    .line 407
    :pswitch_5
    move-object/from16 v1, p1

    .line 408
    .line 409
    check-cast v1, Ladas;

    .line 410
    .line 411
    const-string v2, "matchResult"

    .line 412
    .line 413
    invoke-static {v1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 414
    .line 415
    .line 416
    invoke-interface {v1}, Ladas;->a()Ljava/lang/String;

    .line 417
    .line 418
    .line 419
    move-result-object v1

    .line 420
    iget-object v2, v0, Lrml;->a:Ljava/lang/Object;

    .line 421
    .line 422
    iget-object v0, v0, Lrml;->b:Ljava/lang/Object;

    .line 423
    .line 424
    check-cast v0, Ljava/lang/String;

    .line 425
    .line 426
    check-cast v2, Ljava/lang/String;

    .line 427
    .line 428
    invoke-static {v1, v0, v2}, Lacyo;->av(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 429
    .line 430
    .line 431
    move-result-object v0

    .line 432
    return-object v0

    .line 433
    :pswitch_6
    move-object/from16 v5, p1

    .line 434
    .line 435
    check-cast v5, Ltaq;

    .line 436
    .line 437
    const-string v1, "it"

    .line 438
    .line 439
    invoke-static {v5, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 440
    .line 441
    .line 442
    iget-object v6, v5, Ltaq;->i:Ltan;

    .line 443
    .line 444
    iget-object v1, v0, Lrml;->b:Ljava/lang/Object;

    .line 445
    .line 446
    move-object v10, v1

    .line 447
    check-cast v10, Ltar;

    .line 448
    .line 449
    const/4 v11, 0x7

    .line 450
    const/4 v7, 0x0

    .line 451
    const/4 v8, 0x0

    .line 452
    const/4 v9, 0x0

    .line 453
    invoke-static/range {v6 .. v11}, Ltan;->a(Ltan;ZZZLtar;I)Ltan;

    .line 454
    .line 455
    .line 456
    move-result-object v14

    .line 457
    iget-object v0, v0, Lrml;->a:Ljava/lang/Object;

    .line 458
    .line 459
    check-cast v0, Ltas;

    .line 460
    .line 461
    invoke-virtual {v0}, Ltas;->a()Lkxw;

    .line 462
    .line 463
    .line 464
    move-result-object v0

    .line 465
    invoke-virtual {v0}, Laaxe;->q()Laawz;

    .line 466
    .line 467
    .line 468
    move-result-object v0

    .line 469
    sget-object v1, Labib;->a:Labib;

    .line 470
    .line 471
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 472
    .line 473
    .line 474
    move-result-object v2

    .line 475
    invoke-virtual {v2}, Laawz;->O()V

    .line 476
    .line 477
    .line 478
    iget-object v6, v2, Laawz;->b:Laaxe;

    .line 479
    .line 480
    check-cast v6, Labib;

    .line 481
    .line 482
    const-string v7, " "

    .line 483
    .line 484
    invoke-static {v7}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 485
    .line 486
    .line 487
    iget v8, v6, Labib;->b:I

    .line 488
    .line 489
    or-int/2addr v8, v4

    .line 490
    iput v8, v6, Labib;->b:I

    .line 491
    .line 492
    iput-object v7, v6, Labib;->c:Ljava/lang/String;

    .line 493
    .line 494
    invoke-virtual {v2}, Laawz;->O()V

    .line 495
    .line 496
    .line 497
    iget-object v6, v2, Laawz;->b:Laaxe;

    .line 498
    .line 499
    check-cast v6, Labib;

    .line 500
    .line 501
    iget v7, v6, Labib;->b:I

    .line 502
    .line 503
    or-int/2addr v7, v3

    .line 504
    iput v7, v6, Labib;->b:I

    .line 505
    .line 506
    iput-boolean v4, v6, Labib;->d:Z

    .line 507
    .line 508
    invoke-virtual {v0, v2}, Laawz;->dk(Laawz;)V

    .line 509
    .line 510
    .line 511
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 512
    .line 513
    .line 514
    move-result-object v1

    .line 515
    invoke-virtual {v1}, Laawz;->O()V

    .line 516
    .line 517
    .line 518
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 519
    .line 520
    check-cast v2, Labib;

    .line 521
    .line 522
    iget-object v6, v10, Ltar;->a:Ljava/lang/String;

    .line 523
    .line 524
    invoke-static {v6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 525
    .line 526
    .line 527
    iget v7, v2, Labib;->b:I

    .line 528
    .line 529
    or-int/2addr v7, v4

    .line 530
    iput v7, v2, Labib;->b:I

    .line 531
    .line 532
    iput-object v6, v2, Labib;->c:Ljava/lang/String;

    .line 533
    .line 534
    invoke-virtual {v1}, Laawz;->O()V

    .line 535
    .line 536
    .line 537
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 538
    .line 539
    check-cast v2, Labib;

    .line 540
    .line 541
    iget v6, v2, Labib;->b:I

    .line 542
    .line 543
    or-int/2addr v6, v3

    .line 544
    iput v6, v2, Labib;->b:I

    .line 545
    .line 546
    iput-boolean v4, v2, Labib;->d:Z

    .line 547
    .line 548
    invoke-virtual {v0, v1}, Laawz;->dk(Laawz;)V

    .line 549
    .line 550
    .line 551
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 552
    .line 553
    .line 554
    move-result-object v0

    .line 555
    const-string v1, "build(...)"

    .line 556
    .line 557
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 558
    .line 559
    .line 560
    move-object v12, v0

    .line 561
    check-cast v12, Lkxw;

    .line 562
    .line 563
    const/16 v19, 0x0

    .line 564
    .line 565
    const/16 v20, 0x3ebf

    .line 566
    .line 567
    const/4 v6, 0x0

    .line 568
    const/4 v7, 0x0

    .line 569
    const/4 v8, 0x0

    .line 570
    const/4 v9, 0x0

    .line 571
    const/4 v10, 0x0

    .line 572
    const/4 v11, 0x0

    .line 573
    const/4 v13, 0x0

    .line 574
    const/4 v15, 0x0

    .line 575
    const/16 v16, 0x0

    .line 576
    .line 577
    const/16 v17, 0x0

    .line 578
    .line 579
    const/16 v18, 0x0

    .line 580
    .line 581
    invoke-static/range {v5 .. v20}, Ltaq;->f(Ltaq;Ltjn;Lycb;ZLtao;Lkyp;ILkxw;ZLtan;Lwyx;ZLkyi;Lj$/util/Optional;ZI)Ltaq;

    .line 582
    .line 583
    .line 584
    move-result-object v0

    .line 585
    return-object v0

    .line 586
    :pswitch_7
    move-object/from16 v1, p1

    .line 587
    .line 588
    check-cast v1, Ljava/lang/Integer;

    .line 589
    .line 590
    invoke-virtual {v1}, Ljava/lang/Integer;->intValue()I

    .line 591
    .line 592
    .line 593
    move-result v1

    .line 594
    if-eq v1, v3, :cond_b

    .line 595
    .line 596
    iget-object v1, v0, Lrml;->a:Ljava/lang/Object;

    .line 597
    .line 598
    check-cast v1, Lrmo;

    .line 599
    .line 600
    iget-object v2, v1, Lrmo;->b:Lrmn;

    .line 601
    .line 602
    invoke-interface {v2}, Lrmn;->k()Z

    .line 603
    .line 604
    .line 605
    move-result v5

    .line 606
    const/4 v6, 0x0

    .line 607
    if-eqz v5, :cond_a

    .line 608
    .line 609
    iget v5, v1, Lrmo;->j:I

    .line 610
    .line 611
    if-nez v5, :cond_a

    .line 612
    .line 613
    invoke-interface {v2}, Lrmn;->m()I

    .line 614
    .line 615
    .line 616
    move-result v2

    .line 617
    if-ne v2, v3, :cond_a

    .line 618
    .line 619
    iget-object v1, v1, Lrmo;->g:Landroid/view/View;

    .line 620
    .line 621
    if-eqz v1, :cond_a

    .line 622
    .line 623
    iget-object v0, v0, Lrml;->b:Ljava/lang/Object;

    .line 624
    .line 625
    invoke-static {v1, v0}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 626
    .line 627
    .line 628
    move-result v0

    .line 629
    if-nez v0, :cond_b

    .line 630
    .line 631
    :cond_a
    move v4, v6

    .line 632
    :cond_b
    invoke-static {v4}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 633
    .line 634
    .line 635
    move-result-object v0

    .line 636
    return-object v0

    .line 637
    :pswitch_8
    move-object/from16 v1, p1

    .line 638
    .line 639
    check-cast v1, Lrmc;

    .line 640
    .line 641
    const-string v3, "superIconConversationData"

    .line 642
    .line 643
    invoke-static {v1, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 644
    .line 645
    .line 646
    iget-object v3, v0, Lrml;->a:Ljava/lang/Object;

    .line 647
    .line 648
    check-cast v3, Lrmo;

    .line 649
    .line 650
    iget-object v3, v3, Lrmo;->b:Lrmn;

    .line 651
    .line 652
    invoke-interface {v3}, Lrmn;->a()Landroid/view/inputmethod/EditorInfo;

    .line 653
    .line 654
    .line 655
    move-result-object v4

    .line 656
    if-eqz v4, :cond_c

    .line 657
    .line 658
    iget-object v2, v4, Landroid/view/inputmethod/EditorInfo;->packageName:Ljava/lang/String;

    .line 659
    .line 660
    :cond_c
    iget-object v4, v1, Lrmc;->b:Ljava/lang/String;

    .line 661
    .line 662
    invoke-static {v2}, Lpjh;->bW(Ljava/lang/String;)Z

    .line 663
    .line 664
    .line 665
    move-result v5

    .line 666
    invoke-static {v2, v4}, Lpjh;->bX(Ljava/lang/String;Ljava/lang/String;)Z

    .line 667
    .line 668
    .line 669
    move-result v2

    .line 670
    if-eqz v5, :cond_d

    .line 671
    .line 672
    if-eqz v2, :cond_d

    .line 673
    .line 674
    invoke-static {v1}, Lj$/util/Optional;->of(Ljava/lang/Object;)Lj$/util/Optional;

    .line 675
    .line 676
    .line 677
    move-result-object v1

    .line 678
    invoke-static {v1}, Lacyo;->c(Ljava/lang/Object;)V

    .line 679
    .line 680
    .line 681
    goto :goto_6

    .line 682
    :cond_d
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 683
    .line 684
    .line 685
    move-result-object v1

    .line 686
    invoke-static {v1}, Lacyo;->c(Ljava/lang/Object;)V

    .line 687
    .line 688
    .line 689
    :goto_6
    iget-object v0, v0, Lrml;->b:Ljava/lang/Object;

    .line 690
    .line 691
    check-cast v0, Landroid/content/Context;

    .line 692
    .line 693
    invoke-interface {v3, v0, v1}, Lrmn;->h(Landroid/content/Context;Lj$/util/Optional;)V

    .line 694
    .line 695
    .line 696
    sget-object v0, Lactx;->a:Lactx;

    .line 697
    .line 698
    goto :goto_8

    .line 699
    :pswitch_9
    move-object/from16 v1, p1

    .line 700
    .line 701
    check-cast v1, Landroid/graphics/Bitmap;

    .line 702
    .line 703
    const-string v3, "screenshot"

    .line 704
    .line 705
    invoke-static {v1, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 706
    .line 707
    .line 708
    iget-object v3, v0, Lrml;->a:Ljava/lang/Object;

    .line 709
    .line 710
    check-cast v3, Lrmo;

    .line 711
    .line 712
    iget-boolean v4, v3, Lrmo;->k:Z

    .line 713
    .line 714
    if-nez v4, :cond_e

    .line 715
    .line 716
    iget-object v3, v3, Lrmo;->b:Lrmn;

    .line 717
    .line 718
    invoke-interface {v3}, Lrmn;->k()Z

    .line 719
    .line 720
    .line 721
    move-result v4

    .line 722
    if-eqz v4, :cond_e

    .line 723
    .line 724
    iget-object v0, v0, Lrml;->b:Ljava/lang/Object;

    .line 725
    .line 726
    check-cast v0, Landroid/content/Context;

    .line 727
    .line 728
    invoke-static {v0}, Loum;->b(Landroid/content/Context;)Z

    .line 729
    .line 730
    .line 731
    move-result v0

    .line 732
    if-eqz v0, :cond_e

    .line 733
    .line 734
    sget-object v0, Lrmo;->a:Lxhg;

    .line 735
    .line 736
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 737
    .line 738
    .line 739
    move-result-object v0

    .line 740
    const-string v4, "com/google/android/libraries/inputmethod/supericon/impl/RemoteAccessPointHelper"

    .line 741
    .line 742
    const-string v5, "requestSuperIconInternal$<anonymous>"

    .line 743
    .line 744
    const/16 v6, 0x201

    .line 745
    .line 746
    const-string v7, "RemoteAccessPointHelper.kt"

    .line 747
    .line 748
    invoke-interface {v0, v4, v5, v6, v7}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 749
    .line 750
    .line 751
    move-result-object v0

    .line 752
    check-cast v0, Lxhd;

    .line 753
    .line 754
    const-string v4, "RemoteAccessPointHelper: Received async screenshot, dispatching event"

    .line 755
    .line 756
    invoke-interface {v0, v4}, Lxhd;->t(Ljava/lang/String;)V

    .line 757
    .line 758
    .line 759
    new-instance v0, Lqey;

    .line 760
    .line 761
    const v4, -0x9c4e

    .line 762
    .line 763
    .line 764
    const v5, 0x7fffffff

    .line 765
    .line 766
    .line 767
    invoke-direct {v0, v4, v2, v1, v5}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 768
    .line 769
    .line 770
    invoke-static {v0}, Lojj;->d(Lqey;)Lojj;

    .line 771
    .line 772
    .line 773
    move-result-object v0

    .line 774
    invoke-interface {v3, v0}, Lrmn;->c(Lojj;)V

    .line 775
    .line 776
    .line 777
    :cond_e
    sget-object v0, Lactx;->a:Lactx;

    .line 778
    .line 779
    goto :goto_8

    .line 780
    :goto_7
    :try_start_0
    check-cast v1, Ladtu;

    .line 781
    .line 782
    invoke-virtual {v1}, Ladtu;->d()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 783
    .line 784
    .line 785
    monitor-exit v2

    .line 786
    sget-object v0, Lactx;->a:Lactx;

    .line 787
    .line 788
    :goto_8
    return-object v0

    .line 789
    :catchall_0
    move-exception v0

    .line 790
    monitor-exit v2

    .line 791
    throw v0

    .line 792
    nop

    .line 793
    :pswitch_data_0
    .packed-switch 0x0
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
