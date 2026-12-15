.class public final synthetic Lwv;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lacxs;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;

.field public final synthetic c:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Layg;Lala;Landroid/content/Context;I)V
    .locals 0

    .line 15
    iput p4, p0, Lwv;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lwv;->b:Ljava/lang/Object;

    iput-object p2, p0, Lwv;->a:Ljava/lang/Object;

    iput-object p3, p0, Lwv;->c:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Lcvl;Ljava/lang/String;I)V
    .locals 0

    .line 1
    iput p3, p0, Lwv;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    const-string p3, "UPDATE workspec SET output=? WHERE id=?"

    .line 7
    .line 8
    iput-object p3, p0, Lwv;->a:Ljava/lang/Object;

    .line 9
    .line 10
    iput-object p1, p0, Lwv;->c:Ljava/lang/Object;

    .line 11
    .line 12
    iput-object p2, p0, Lwv;->b:Ljava/lang/Object;

    .line 13
    .line 14
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;Ladco;I)V
    .locals 0

    .line 16
    iput p4, p0, Lwv;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lwv;->a:Ljava/lang/Object;

    iput-object p2, p0, Lwv;->c:Ljava/lang/Object;

    iput-object p3, p0, Lwv;->b:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 17
    iput p4, p0, Lwv;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lwv;->c:Ljava/lang/Object;

    iput-object p2, p0, Lwv;->a:Ljava/lang/Object;

    iput-object p3, p0, Lwv;->b:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[B)V
    .locals 0

    .line 18
    iput p4, p0, Lwv;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lwv;->a:Ljava/lang/Object;

    iput-object p2, p0, Lwv;->b:Ljava/lang/Object;

    iput-object p3, p0, Lwv;->c:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Lokz;Ljava/lang/String;Lqpc;I)V
    .locals 0

    .line 19
    iput p4, p0, Lwv;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lwv;->c:Ljava/lang/Object;

    iput-object p2, p0, Lwv;->b:Ljava/lang/Object;

    iput-object p3, p0, Lwv;->a:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 34

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget v1, v0, Lwv;->$cid:I

    .line 4
    .line 5
    packed-switch v1, :pswitch_data_0

    .line 6
    .line 7
    .line 8
    const/4 v2, 0x0

    .line 9
    move-object/from16 v1, p1

    .line 10
    .line 11
    check-cast v1, Ltaq;

    .line 12
    .line 13
    const-string v3, "it"

    .line 14
    .line 15
    invoke-static {v1, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 16
    .line 17
    .line 18
    iget-object v3, v1, Ltaq;->a:Ltjn;

    .line 19
    .line 20
    if-eqz v3, :cond_1d

    .line 21
    .line 22
    iget-object v3, v3, Ltjn;->h:Lkyd;

    .line 23
    .line 24
    goto/16 :goto_15

    .line 25
    .line 26
    :pswitch_0
    move-object/from16 v1, p1

    .line 27
    .line 28
    check-cast v1, Ljava/lang/Void;

    .line 29
    .line 30
    iget-object v1, v0, Lwv;->a:Ljava/lang/Object;

    .line 31
    .line 32
    iget-object v2, v0, Lwv;->b:Ljava/lang/Object;

    .line 33
    .line 34
    iget-object v0, v0, Lwv;->c:Ljava/lang/Object;

    .line 35
    .line 36
    check-cast v0, Lokz;

    .line 37
    .line 38
    check-cast v2, Ljava/lang/String;

    .line 39
    .line 40
    check-cast v1, Lqpc;

    .line 41
    .line 42
    invoke-virtual {v0, v2, v1}, Lokz;->c(Ljava/lang/String;Lqpc;)V

    .line 43
    .line 44
    .line 45
    sget-object v0, Lactx;->a:Lactx;

    .line 46
    .line 47
    return-object v0

    .line 48
    :pswitch_1
    iget-object v1, v0, Lwv;->b:Ljava/lang/Object;

    .line 49
    .line 50
    move-object/from16 v5, p1

    .line 51
    .line 52
    check-cast v5, Lclq;

    .line 53
    .line 54
    check-cast v1, Ljava/lang/String;

    .line 55
    .line 56
    invoke-virtual {v5, v1}, Lclq;->a(Ljava/lang/String;)Lckx;

    .line 57
    .line 58
    .line 59
    move-result-object v1

    .line 60
    iget-object v0, v0, Lwv;->c:Ljava/lang/Object;

    .line 61
    .line 62
    :try_start_0
    check-cast v0, Lgna;

    .line 63
    .line 64
    iget-object v0, v0, Lgna;->b:Ljava/lang/Object;

    .line 65
    .line 66
    invoke-interface {v0, v1}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 67
    .line 68
    .line 69
    new-instance v0, Lwys;

    .line 70
    .line 71
    const/4 v5, 0x4

    .line 72
    invoke-direct {v0, v5}, Lwym;-><init>(I)V

    .line 73
    .line 74
    .line 75
    :goto_0
    invoke-interface {v1}, Lckx;->m()Z

    .line 76
    .line 77
    .line 78
    move-result v5

    .line 79
    if-nez v5, :cond_0

    .line 80
    .line 81
    invoke-virtual {v0}, Lwys;->g()Lwyx;

    .line 82
    .line 83
    .line 84
    move-result-object v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 85
    invoke-interface {v1}, Lckx;->close()V

    .line 86
    .line 87
    .line 88
    return-object v0

    .line 89
    :cond_0
    :try_start_1
    const-string v5, "emoji_1"

    .line 90
    .line 91
    invoke-static {v1, v5}, Lccz;->o(Lckx;Ljava/lang/String;)I

    .line 92
    .line 93
    .line 94
    move-result v5

    .line 95
    const-string v6, "emoji_2"

    .line 96
    .line 97
    invoke-static {v1, v6}, Lccz;->o(Lckx;Ljava/lang/String;)I

    .line 98
    .line 99
    .line 100
    move-result v6

    .line 101
    const-string v7, "url"

    .line 102
    .line 103
    invoke-static {v1, v7}, Lccz;->o(Lckx;Ljava/lang/String;)I

    .line 104
    .line 105
    .line 106
    move-result v7

    .line 107
    const-string v8, "width"

    .line 108
    .line 109
    invoke-static {v1, v8}, Lccz;->o(Lckx;Ljava/lang/String;)I

    .line 110
    .line 111
    .line 112
    move-result v8

    .line 113
    const-string v9, "height"

    .line 114
    .line 115
    invoke-static {v1, v9}, Lccz;->o(Lckx;Ljava/lang/String;)I

    .line 116
    .line 117
    .line 118
    move-result v9

    .line 119
    const-string v10, "size"

    .line 120
    .line 121
    invoke-static {v1, v10}, Lccz;->o(Lckx;Ljava/lang/String;)I

    .line 122
    .line 123
    .line 124
    move-result v10

    .line 125
    const-string v11, "is_home_feed"

    .line 126
    .line 127
    invoke-static {v1, v11}, Lccz;->o(Lckx;Ljava/lang/String;)I

    .line 128
    .line 129
    .line 130
    move-result v11

    .line 131
    const-string v12, "is_primary_for_emoji_1"

    .line 132
    .line 133
    invoke-static {v1, v12}, Lccz;->o(Lckx;Ljava/lang/String;)I

    .line 134
    .line 135
    .line 136
    move-result v12

    .line 137
    const-string v13, "is_primary_for_emoji_2"

    .line 138
    .line 139
    invoke-static {v1, v13}, Lccz;->o(Lckx;Ljava/lang/String;)I

    .line 140
    .line 141
    .line 142
    move-result v13

    .line 143
    const-string v14, "is_curated"

    .line 144
    .line 145
    invoke-static {v1, v14}, Lccz;->o(Lckx;Ljava/lang/String;)I

    .line 146
    .line 147
    .line 148
    move-result v14

    .line 149
    const-string v15, "popularity"

    .line 150
    .line 151
    invoke-static {v1, v15}, Lccz;->o(Lckx;Ljava/lang/String;)I

    .line 152
    .line 153
    .line 154
    move-result v15

    .line 155
    const-string v3, "emotion_count"

    .line 156
    .line 157
    invoke-static {v1, v3}, Lccz;->o(Lckx;Ljava/lang/String;)I

    .line 158
    .line 159
    .line 160
    move-result v3

    .line 161
    const-string v4, "animal_count"

    .line 162
    .line 163
    invoke-static {v1, v4}, Lccz;->o(Lckx;Ljava/lang/String;)I

    .line 164
    .line 165
    .line 166
    move-result v4

    .line 167
    const-string v2, "object_count"

    .line 168
    .line 169
    invoke-static {v1, v2}, Lccz;->o(Lckx;Ljava/lang/String;)I

    .line 170
    .line 171
    .line 172
    move-result v2

    .line 173
    move-object/from16 p0, v0

    .line 174
    .line 175
    const-string v0, "visual_appeal"

    .line 176
    .line 177
    invoke-static {v1, v0}, Lccz;->o(Lckx;Ljava/lang/String;)I

    .line 178
    .line 179
    .line 180
    move-result v0

    .line 181
    move/from16 p1, v0

    .line 182
    .line 183
    const-string v0, "inappropriate_score"

    .line 184
    .line 185
    invoke-static {v1, v0}, Lccz;->o(Lckx;Ljava/lang/String;)I

    .line 186
    .line 187
    .line 188
    move-result v0

    .line 189
    move/from16 v16, v0

    .line 190
    .line 191
    const/4 v0, -0x1

    .line 192
    if-eq v5, v0, :cond_1

    .line 193
    .line 194
    invoke-interface {v1, v5}, Lckx;->l(I)Z

    .line 195
    .line 196
    .line 197
    move-result v17

    .line 198
    if-eqz v17, :cond_2

    .line 199
    .line 200
    :cond_1
    const/16 v18, 0x0

    .line 201
    .line 202
    goto :goto_1

    .line 203
    :cond_2
    invoke-interface {v1, v5}, Lckx;->e(I)Ljava/lang/String;

    .line 204
    .line 205
    .line 206
    move-result-object v5

    .line 207
    move-object/from16 v18, v5

    .line 208
    .line 209
    :goto_1
    if-eq v6, v0, :cond_3

    .line 210
    .line 211
    invoke-interface {v1, v6}, Lckx;->l(I)Z

    .line 212
    .line 213
    .line 214
    move-result v5

    .line 215
    if-eqz v5, :cond_4

    .line 216
    .line 217
    :cond_3
    const/16 v19, 0x0

    .line 218
    .line 219
    goto :goto_2

    .line 220
    :cond_4
    invoke-interface {v1, v6}, Lckx;->e(I)Ljava/lang/String;

    .line 221
    .line 222
    .line 223
    move-result-object v5

    .line 224
    move-object/from16 v19, v5

    .line 225
    .line 226
    :goto_2
    if-eq v7, v0, :cond_5

    .line 227
    .line 228
    invoke-interface {v1, v7}, Lckx;->l(I)Z

    .line 229
    .line 230
    .line 231
    move-result v5

    .line 232
    if-eqz v5, :cond_6

    .line 233
    .line 234
    :cond_5
    const/16 v20, 0x0

    .line 235
    .line 236
    goto :goto_3

    .line 237
    :cond_6
    invoke-interface {v1, v7}, Lckx;->e(I)Ljava/lang/String;

    .line 238
    .line 239
    .line 240
    move-result-object v5

    .line 241
    move-object/from16 v20, v5

    .line 242
    .line 243
    :goto_3
    if-ne v8, v0, :cond_7

    .line 244
    .line 245
    const/16 v21, 0x0

    .line 246
    .line 247
    goto :goto_4

    .line 248
    :cond_7
    invoke-interface {v1, v8}, Lckx;->c(I)J

    .line 249
    .line 250
    .line 251
    move-result-wide v5

    .line 252
    long-to-int v5, v5

    .line 253
    move/from16 v21, v5

    .line 254
    .line 255
    :goto_4
    if-ne v9, v0, :cond_8

    .line 256
    .line 257
    const/16 v22, 0x0

    .line 258
    .line 259
    goto :goto_5

    .line 260
    :cond_8
    invoke-interface {v1, v9}, Lckx;->c(I)J

    .line 261
    .line 262
    .line 263
    move-result-wide v5

    .line 264
    long-to-int v5, v5

    .line 265
    move/from16 v22, v5

    .line 266
    .line 267
    :goto_5
    if-ne v10, v0, :cond_9

    .line 268
    .line 269
    const/16 v23, 0x0

    .line 270
    .line 271
    goto :goto_6

    .line 272
    :cond_9
    invoke-interface {v1, v10}, Lckx;->c(I)J

    .line 273
    .line 274
    .line 275
    move-result-wide v5

    .line 276
    long-to-int v5, v5

    .line 277
    move/from16 v23, v5

    .line 278
    .line 279
    :goto_6
    if-eq v11, v0, :cond_a

    .line 280
    .line 281
    invoke-interface {v1, v11}, Lckx;->c(I)J

    .line 282
    .line 283
    .line 284
    move-result-wide v5

    .line 285
    long-to-int v5, v5

    .line 286
    if-eqz v5, :cond_a

    .line 287
    .line 288
    const/16 v24, 0x1

    .line 289
    .line 290
    goto :goto_7

    .line 291
    :cond_a
    const/16 v24, 0x0

    .line 292
    .line 293
    :goto_7
    if-eq v12, v0, :cond_b

    .line 294
    .line 295
    invoke-interface {v1, v12}, Lckx;->c(I)J

    .line 296
    .line 297
    .line 298
    move-result-wide v5

    .line 299
    long-to-int v5, v5

    .line 300
    if-eqz v5, :cond_b

    .line 301
    .line 302
    const/16 v25, 0x1

    .line 303
    .line 304
    goto :goto_8

    .line 305
    :cond_b
    const/16 v25, 0x0

    .line 306
    .line 307
    :goto_8
    if-eq v13, v0, :cond_c

    .line 308
    .line 309
    invoke-interface {v1, v13}, Lckx;->c(I)J

    .line 310
    .line 311
    .line 312
    move-result-wide v5

    .line 313
    long-to-int v5, v5

    .line 314
    if-eqz v5, :cond_c

    .line 315
    .line 316
    const/16 v26, 0x1

    .line 317
    .line 318
    goto :goto_9

    .line 319
    :cond_c
    const/16 v26, 0x0

    .line 320
    .line 321
    :goto_9
    if-eq v14, v0, :cond_d

    .line 322
    .line 323
    invoke-interface {v1, v14}, Lckx;->c(I)J

    .line 324
    .line 325
    .line 326
    move-result-wide v5

    .line 327
    long-to-int v5, v5

    .line 328
    if-eqz v5, :cond_d

    .line 329
    .line 330
    const/16 v27, 0x1

    .line 331
    .line 332
    goto :goto_a

    .line 333
    :cond_d
    const/16 v27, 0x0

    .line 334
    .line 335
    :goto_a
    const/4 v5, 0x0

    .line 336
    if-ne v15, v0, :cond_e

    .line 337
    .line 338
    move/from16 v28, v5

    .line 339
    .line 340
    goto :goto_b

    .line 341
    :cond_e
    invoke-interface {v1, v15}, Lckx;->a(I)D

    .line 342
    .line 343
    .line 344
    move-result-wide v6

    .line 345
    double-to-float v6, v6

    .line 346
    move/from16 v28, v6

    .line 347
    .line 348
    :goto_b
    if-ne v3, v0, :cond_f

    .line 349
    .line 350
    const/16 v29, 0x0

    .line 351
    .line 352
    goto :goto_c

    .line 353
    :cond_f
    invoke-interface {v1, v3}, Lckx;->c(I)J

    .line 354
    .line 355
    .line 356
    move-result-wide v6

    .line 357
    long-to-int v3, v6

    .line 358
    move/from16 v29, v3

    .line 359
    .line 360
    :goto_c
    if-ne v4, v0, :cond_10

    .line 361
    .line 362
    const/16 v30, 0x0

    .line 363
    .line 364
    goto :goto_d

    .line 365
    :cond_10
    invoke-interface {v1, v4}, Lckx;->c(I)J

    .line 366
    .line 367
    .line 368
    move-result-wide v3

    .line 369
    long-to-int v3, v3

    .line 370
    move/from16 v30, v3

    .line 371
    .line 372
    :goto_d
    if-ne v2, v0, :cond_11

    .line 373
    .line 374
    const/16 v31, 0x0

    .line 375
    .line 376
    goto :goto_e

    .line 377
    :cond_11
    invoke-interface {v1, v2}, Lckx;->c(I)J

    .line 378
    .line 379
    .line 380
    move-result-wide v2

    .line 381
    long-to-int v2, v2

    .line 382
    move/from16 v31, v2

    .line 383
    .line 384
    :goto_e
    move/from16 v2, p1

    .line 385
    .line 386
    if-ne v2, v0, :cond_12

    .line 387
    .line 388
    move/from16 v32, v5

    .line 389
    .line 390
    goto :goto_f

    .line 391
    :cond_12
    invoke-interface {v1, v2}, Lckx;->a(I)D

    .line 392
    .line 393
    .line 394
    move-result-wide v2

    .line 395
    double-to-float v2, v2

    .line 396
    move/from16 v32, v2

    .line 397
    .line 398
    :goto_f
    move/from16 v2, v16

    .line 399
    .line 400
    if-eq v2, v0, :cond_13

    .line 401
    .line 402
    invoke-interface {v1, v2}, Lckx;->a(I)D

    .line 403
    .line 404
    .line 405
    move-result-wide v2

    .line 406
    double-to-float v5, v2

    .line 407
    :cond_13
    move/from16 v33, v5

    .line 408
    .line 409
    new-instance v17, Lnur;

    .line 410
    .line 411
    invoke-direct/range {v17 .. v33}, Lnur;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;IIIZZZZFIIIFF)V

    .line 412
    .line 413
    .line 414
    move-object/from16 v0, v17

    .line 415
    .line 416
    move-object/from16 v2, p0

    .line 417
    .line 418
    invoke-virtual {v2, v0}, Lwys;->h(Ljava/lang/Object;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 419
    .line 420
    .line 421
    move-object v0, v2

    .line 422
    goto/16 :goto_0

    .line 423
    .line 424
    :catchall_0
    move-exception v0

    .line 425
    invoke-interface {v1}, Lckx;->close()V

    .line 426
    .line 427
    .line 428
    throw v0

    .line 429
    :pswitch_2
    move-object/from16 v1, p1

    .line 430
    .line 431
    check-cast v1, Ljava/lang/Throwable;

    .line 432
    .line 433
    instance-of v1, v1, Ljava/util/concurrent/CancellationException;

    .line 434
    .line 435
    if-eqz v1, :cond_14

    .line 436
    .line 437
    iget-object v1, v0, Lwv;->b:Ljava/lang/Object;

    .line 438
    .line 439
    iget-object v2, v0, Lwv;->c:Ljava/lang/Object;

    .line 440
    .line 441
    iget-object v0, v0, Lwv;->a:Ljava/lang/Object;

    .line 442
    .line 443
    new-instance v3, Lqk;

    .line 444
    .line 445
    check-cast v2, Lkwo;

    .line 446
    .line 447
    const/16 v4, 0xe

    .line 448
    .line 449
    const/4 v5, 0x0

    .line 450
    invoke-direct {v3, v2, v1, v5, v4}, Lqk;-><init>(Lkwo;Ladco;Lacvx;I)V

    .line 451
    .line 452
    .line 453
    check-cast v0, Lkxb;

    .line 454
    .line 455
    iget-object v0, v0, Lkxb;->c:Ladci;

    .line 456
    .line 457
    const/4 v1, 0x3

    .line 458
    const/4 v2, 0x0

    .line 459
    invoke-static {v0, v5, v2, v3, v1}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    .line 460
    .line 461
    .line 462
    :cond_14
    sget-object v0, Lactx;->a:Lactx;

    .line 463
    .line 464
    return-object v0

    .line 465
    :pswitch_3
    move-object/from16 v1, p1

    .line 466
    .line 467
    check-cast v1, Lclq;

    .line 468
    .line 469
    iget-object v2, v0, Lwv;->a:Ljava/lang/Object;

    .line 470
    .line 471
    check-cast v2, Ljava/lang/String;

    .line 472
    .line 473
    invoke-virtual {v1, v2}, Lclq;->a(Ljava/lang/String;)Lckx;

    .line 474
    .line 475
    .line 476
    move-result-object v1

    .line 477
    iget-object v2, v0, Lwv;->b:Ljava/lang/Object;

    .line 478
    .line 479
    iget-object v0, v0, Lwv;->c:Ljava/lang/Object;

    .line 480
    .line 481
    :try_start_2
    invoke-interface {v2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 482
    .line 483
    .line 484
    move-result-object v2

    .line 485
    const/4 v3, 0x1

    .line 486
    :goto_10
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 487
    .line 488
    .line 489
    move-result v4

    .line 490
    if-eqz v4, :cond_16

    .line 491
    .line 492
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 493
    .line 494
    .line 495
    move-result-object v4

    .line 496
    check-cast v4, Landroid/net/Uri;

    .line 497
    .line 498
    move-object v5, v0

    .line 499
    check-cast v5, Lguw;

    .line 500
    .line 501
    invoke-virtual {v5}, Lguw;->i()Lgui;

    .line 502
    .line 503
    .line 504
    move-result-object v5

    .line 505
    invoke-virtual {v5, v4}, Lgui;->h(Landroid/net/Uri;)Ljava/lang/String;

    .line 506
    .line 507
    .line 508
    move-result-object v4

    .line 509
    if-nez v4, :cond_15

    .line 510
    .line 511
    invoke-interface {v1, v3}, Lckx;->i(I)V

    .line 512
    .line 513
    .line 514
    goto :goto_11

    .line 515
    :cond_15
    invoke-interface {v1, v3, v4}, Lckx;->j(ILjava/lang/String;)V

    .line 516
    .line 517
    .line 518
    :goto_11
    add-int/lit8 v3, v3, 0x1

    .line 519
    .line 520
    goto :goto_10

    .line 521
    :cond_16
    invoke-interface {v1}, Lckx;->m()Z

    .line 522
    .line 523
    .line 524
    sget-object v0, Lactx;->a:Lactx;
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 525
    .line 526
    invoke-interface {v1}, Lckx;->close()V

    .line 527
    .line 528
    .line 529
    return-object v0

    .line 530
    :catchall_1
    move-exception v0

    .line 531
    invoke-interface {v1}, Lckx;->close()V

    .line 532
    .line 533
    .line 534
    throw v0

    .line 535
    :pswitch_4
    move-object/from16 v1, p1

    .line 536
    .line 537
    check-cast v1, Lclq;

    .line 538
    .line 539
    iget-object v2, v0, Lwv;->a:Ljava/lang/Object;

    .line 540
    .line 541
    check-cast v2, Ljava/lang/String;

    .line 542
    .line 543
    invoke-virtual {v1, v2}, Lclq;->a(Ljava/lang/String;)Lckx;

    .line 544
    .line 545
    .line 546
    move-result-object v2

    .line 547
    iget-object v3, v0, Lwv;->b:Ljava/lang/Object;

    .line 548
    .line 549
    iget-object v0, v0, Lwv;->c:Ljava/lang/Object;

    .line 550
    .line 551
    :try_start_3
    invoke-interface {v3}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 552
    .line 553
    .line 554
    move-result-object v3

    .line 555
    const/4 v4, 0x1

    .line 556
    :goto_12
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 557
    .line 558
    .line 559
    move-result v5

    .line 560
    if-eqz v5, :cond_18

    .line 561
    .line 562
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 563
    .line 564
    .line 565
    move-result-object v5

    .line 566
    check-cast v5, Landroid/net/Uri;

    .line 567
    .line 568
    move-object v6, v0

    .line 569
    check-cast v6, Lguw;

    .line 570
    .line 571
    invoke-virtual {v6}, Lguw;->i()Lgui;

    .line 572
    .line 573
    .line 574
    move-result-object v6

    .line 575
    invoke-virtual {v6, v5}, Lgui;->h(Landroid/net/Uri;)Ljava/lang/String;

    .line 576
    .line 577
    .line 578
    move-result-object v5

    .line 579
    if-nez v5, :cond_17

    .line 580
    .line 581
    invoke-interface {v2, v4}, Lckx;->i(I)V

    .line 582
    .line 583
    .line 584
    goto :goto_13

    .line 585
    :cond_17
    invoke-interface {v2, v4, v5}, Lckx;->j(ILjava/lang/String;)V

    .line 586
    .line 587
    .line 588
    :goto_13
    add-int/lit8 v4, v4, 0x1

    .line 589
    .line 590
    goto :goto_12

    .line 591
    :cond_18
    invoke-interface {v2}, Lckx;->m()Z

    .line 592
    .line 593
    .line 594
    invoke-static {v1}, Lccz;->r(Lclq;)I

    .line 595
    .line 596
    .line 597
    move-result v0

    .line 598
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 599
    .line 600
    .line 601
    move-result-object v0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_2

    .line 602
    invoke-interface {v2}, Lckx;->close()V

    .line 603
    .line 604
    .line 605
    return-object v0

    .line 606
    :catchall_2
    move-exception v0

    .line 607
    invoke-interface {v2}, Lckx;->close()V

    .line 608
    .line 609
    .line 610
    throw v0

    .line 611
    :pswitch_5
    move-object/from16 v1, p1

    .line 612
    .line 613
    check-cast v1, Lclq;

    .line 614
    .line 615
    iget-object v2, v0, Lwv;->b:Ljava/lang/Object;

    .line 616
    .line 617
    iget-object v3, v0, Lwv;->c:Ljava/lang/Object;

    .line 618
    .line 619
    if-nez v1, :cond_19

    .line 620
    .line 621
    const-string v4, "_connection"

    .line 622
    .line 623
    invoke-static {v4}, Lacyo;->i(Ljava/lang/String;)V

    .line 624
    .line 625
    .line 626
    :cond_19
    iget-object v0, v0, Lwv;->a:Ljava/lang/Object;

    .line 627
    .line 628
    check-cast v0, Ljava/lang/String;

    .line 629
    .line 630
    invoke-virtual {v1, v0}, Lclq;->a(Ljava/lang/String;)Lckx;

    .line 631
    .line 632
    .line 633
    move-result-object v1

    .line 634
    :try_start_4
    sget-object v0, Lcvl;->a:Lcvl;

    .line 635
    .line 636
    check-cast v3, Lcvl;

    .line 637
    .line 638
    invoke-static {v3}, Lbou;->Z(Lcvl;)[B

    .line 639
    .line 640
    .line 641
    move-result-object v0

    .line 642
    const/4 v3, 0x1

    .line 643
    invoke-interface {v1, v3, v0}, Lckx;->f(I[B)V

    .line 644
    .line 645
    .line 646
    check-cast v2, Ljava/lang/String;

    .line 647
    .line 648
    const/4 v0, 0x2

    .line 649
    invoke-interface {v1, v0, v2}, Lckx;->j(ILjava/lang/String;)V

    .line 650
    .line 651
    .line 652
    invoke-interface {v1}, Lckx;->m()Z
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_3

    .line 653
    .line 654
    .line 655
    invoke-interface {v1}, Lckx;->close()V

    .line 656
    .line 657
    .line 658
    sget-object v0, Lactx;->a:Lactx;

    .line 659
    .line 660
    return-object v0

    .line 661
    :catchall_3
    move-exception v0

    .line 662
    invoke-interface {v1}, Lckx;->close()V

    .line 663
    .line 664
    .line 665
    throw v0

    .line 666
    :pswitch_6
    move-object/from16 v1, p1

    .line 667
    .line 668
    check-cast v1, Ljava/lang/Void;

    .line 669
    .line 670
    iget-object v2, v0, Lwv;->c:Ljava/lang/Object;

    .line 671
    .line 672
    check-cast v2, Landroid/content/Context;

    .line 673
    .line 674
    invoke-static {v2}, Latu;->b(Landroid/content/Context;)Landroid/content/Context;

    .line 675
    .line 676
    .line 677
    move-result-object v2

    .line 678
    iget-object v3, v0, Lwv;->a:Ljava/lang/Object;

    .line 679
    .line 680
    iget-object v0, v0, Lwv;->b:Ljava/lang/Object;

    .line 681
    .line 682
    check-cast v0, Layg;

    .line 683
    .line 684
    check-cast v3, Lala;

    .line 685
    .line 686
    invoke-virtual {v0, v3, v2}, Layg;->d(Lala;Landroid/content/Context;)V

    .line 687
    .line 688
    .line 689
    move-object v0, v1

    .line 690
    return-object v0

    .line 691
    :pswitch_7
    move-object/from16 v1, p1

    .line 692
    .line 693
    check-cast v1, Ljava/lang/Throwable;

    .line 694
    .line 695
    iget-object v1, v0, Lwv;->a:Ljava/lang/Object;

    .line 696
    .line 697
    move-object v2, v1

    .line 698
    check-cast v2, Lrg;

    .line 699
    .line 700
    iget-object v3, v2, Lrg;->e:Ljava/lang/Object;

    .line 701
    .line 702
    iget-object v4, v0, Lwv;->b:Ljava/lang/Object;

    .line 703
    .line 704
    iget-object v0, v0, Lwv;->c:Ljava/lang/Object;

    .line 705
    .line 706
    monitor-enter v3

    .line 707
    :try_start_5
    move-object v5, v1

    .line 708
    check-cast v5, Lrg;

    .line 709
    .line 710
    iget-object v5, v5, Lrg;->f:Labc;

    .line 711
    .line 712
    if-ne v5, v0, :cond_1a

    .line 713
    .line 714
    move-object v5, v1

    .line 715
    check-cast v5, Lrg;

    .line 716
    .line 717
    const/4 v6, 0x0

    .line 718
    iput-object v6, v5, Lrg;->f:Labc;

    .line 719
    .line 720
    :cond_1a
    move-object v5, v1

    .line 721
    check-cast v5, Lrg;

    .line 722
    .line 723
    iget-object v5, v5, Lrg;->g:Ladby;

    .line 724
    .line 725
    if-ne v5, v4, :cond_1b

    .line 726
    .line 727
    check-cast v1, Lrg;

    .line 728
    .line 729
    const/4 v5, 0x0

    .line 730
    iput-object v5, v1, Lrg;->g:Ladby;
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_4

    .line 731
    .line 732
    :cond_1b
    monitor-exit v3

    .line 733
    iget-object v1, v2, Lrg;->a:Lup;

    .line 734
    .line 735
    invoke-virtual {v1, v0}, Lup;->p(Labc;)V

    .line 736
    .line 737
    .line 738
    sget-object v0, Lactx;->a:Lactx;

    .line 739
    .line 740
    return-object v0

    .line 741
    :catchall_4
    move-exception v0

    .line 742
    monitor-exit v3

    .line 743
    throw v0

    .line 744
    :pswitch_8
    move-object/from16 v1, p1

    .line 745
    .line 746
    check-cast v1, Ljava/lang/Throwable;

    .line 747
    .line 748
    iget-object v2, v0, Lwv;->c:Ljava/lang/Object;

    .line 749
    .line 750
    sget-object v3, Lxg;->j:Ladby;

    .line 751
    .line 752
    if-nez v1, :cond_1c

    .line 753
    .line 754
    iget-object v1, v0, Lwv;->a:Ljava/lang/Object;

    .line 755
    .line 756
    invoke-interface {v1}, Ladco;->b()Ljava/lang/Object;

    .line 757
    .line 758
    .line 759
    move-result-object v1

    .line 760
    check-cast v2, Ladef;

    .line 761
    .line 762
    invoke-virtual {v2, v1}, Ladef;->S(Ljava/lang/Object;)Z

    .line 763
    .line 764
    .line 765
    goto :goto_14

    .line 766
    :cond_1c
    check-cast v2, Ladby;

    .line 767
    .line 768
    invoke-static {v2, v1}, Ljz;->E(Ladby;Ljava/lang/Throwable;)V

    .line 769
    .line 770
    .line 771
    :goto_14
    iget-object v0, v0, Lwv;->b:Ljava/lang/Object;

    .line 772
    .line 773
    const/4 v5, 0x0

    .line 774
    invoke-interface {v0, v5}, Ladds;->t(Ljava/util/concurrent/CancellationException;)V

    .line 775
    .line 776
    .line 777
    sget-object v0, Lactx;->a:Lactx;

    .line 778
    .line 779
    return-object v0

    .line 780
    :cond_1d
    sget-object v3, Lkyd;->a:Lkyd;

    .line 781
    .line 782
    :goto_15
    iget-object v4, v0, Lwv;->a:Ljava/lang/Object;

    .line 783
    .line 784
    invoke-static {v3}, Lvki;->bf(Lkyd;)Z

    .line 785
    .line 786
    .line 787
    move-result v3

    .line 788
    check-cast v4, Letd;

    .line 789
    .line 790
    iget-object v5, v4, Letd;->c:Lesx;

    .line 791
    .line 792
    if-nez v5, :cond_1e

    .line 793
    .line 794
    sget-object v5, Lesx;->a:Lesx;

    .line 795
    .line 796
    :cond_1e
    iget-object v5, v5, Lesx;->c:Laaxu;

    .line 797
    .line 798
    invoke-interface {v5}, Laaxu;->size()I

    .line 799
    .line 800
    .line 801
    move-result v5

    .line 802
    if-nez v3, :cond_1f

    .line 803
    .line 804
    const/4 v3, 0x1

    .line 805
    if-gt v5, v3, :cond_20

    .line 806
    .line 807
    move v5, v2

    .line 808
    goto :goto_16

    .line 809
    :cond_1f
    const/4 v3, 0x1

    .line 810
    :cond_20
    move v5, v3

    .line 811
    :goto_16
    iget v6, v1, Ltaq;->f:I

    .line 812
    .line 813
    if-eqz v6, :cond_21

    .line 814
    .line 815
    iget-boolean v5, v1, Ltaq;->k:Z

    .line 816
    .line 817
    :cond_21
    move/from16 v27, v5

    .line 818
    .line 819
    add-int/lit8 v22, v6, 0x1

    .line 820
    .line 821
    new-instance v5, Ltao;

    .line 822
    .line 823
    iget-object v6, v4, Letd;->f:Letj;

    .line 824
    .line 825
    if-nez v6, :cond_22

    .line 826
    .line 827
    sget-object v6, Letj;->a:Letj;

    .line 828
    .line 829
    :cond_22
    const-string v7, "getContextBeforeCaret(...)"

    .line 830
    .line 831
    invoke-static {v6, v7}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 832
    .line 833
    .line 834
    invoke-static {v6}, Ltas;->p(Letj;)Z

    .line 835
    .line 836
    .line 837
    move-result v6

    .line 838
    iget-object v7, v4, Letd;->g:Letj;

    .line 839
    .line 840
    if-nez v7, :cond_23

    .line 841
    .line 842
    sget-object v7, Letj;->a:Letj;

    .line 843
    .line 844
    :cond_23
    iget-object v0, v0, Lwv;->c:Ljava/lang/Object;

    .line 845
    .line 846
    const-string v8, "getContextAfterCaret(...)"

    .line 847
    .line 848
    invoke-static {v7, v8}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 849
    .line 850
    .line 851
    invoke-static {v7}, Ltas;->p(Letj;)Z

    .line 852
    .line 853
    .line 854
    move-result v7

    .line 855
    iget v4, v4, Letd;->e:I

    .line 856
    .line 857
    if-gtz v4, :cond_24

    .line 858
    .line 859
    move v3, v2

    .line 860
    :cond_24
    check-cast v0, Letc;

    .line 861
    .line 862
    iget-boolean v0, v0, Letc;->b:Z

    .line 863
    .line 864
    invoke-direct {v5, v6, v7, v3, v0}, Ltao;-><init>(ZZZZ)V

    .line 865
    .line 866
    .line 867
    sget-object v0, Lkxw;->a:Lkxw;

    .line 868
    .line 869
    const-string v2, "getDefaultInstance(...)"

    .line 870
    .line 871
    invoke-static {v0, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 872
    .line 873
    .line 874
    new-instance v2, Ltan;

    .line 875
    .line 876
    const/4 v6, 0x0

    .line 877
    invoke-direct {v2, v6}, Ltan;-><init>([B)V

    .line 878
    .line 879
    .line 880
    const/16 v30, 0x0

    .line 881
    .line 882
    const/16 v31, 0x3a03

    .line 883
    .line 884
    const/16 v17, 0x0

    .line 885
    .line 886
    const/16 v18, 0x0

    .line 887
    .line 888
    const/16 v19, 0x0

    .line 889
    .line 890
    const/16 v21, 0x0

    .line 891
    .line 892
    const/16 v24, 0x0

    .line 893
    .line 894
    const/16 v26, 0x0

    .line 895
    .line 896
    const/16 v28, 0x0

    .line 897
    .line 898
    const/16 v29, 0x0

    .line 899
    .line 900
    move-object/from16 v23, v0

    .line 901
    .line 902
    move-object/from16 v16, v1

    .line 903
    .line 904
    move-object/from16 v25, v2

    .line 905
    .line 906
    move-object/from16 v20, v5

    .line 907
    .line 908
    invoke-static/range {v16 .. v31}, Ltaq;->f(Ltaq;Ltjn;Lycb;ZLtao;Lkyp;ILkxw;ZLtan;Lwyx;ZLkyi;Lj$/util/Optional;ZI)Ltaq;

    .line 909
    .line 910
    .line 911
    move-result-object v0

    .line 912
    return-object v0

    .line 913
    :pswitch_data_0
    .packed-switch 0x0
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
