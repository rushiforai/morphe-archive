.class public final synthetic Lgsg;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lvpx;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:J


# direct methods
.method public synthetic constructor <init>(JI)V
    .locals 0

    .line 1
    iput p3, p0, Lgsg;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-wide p1, p0, Lgsg;->a:J

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(Luci;)V
    .locals 23

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    iget v2, v0, Lgsg;->$cid:I

    .line 6
    .line 7
    const-string v3, "Removed %d rows from %s"

    .line 8
    .line 9
    const-string v4, "deleteDataBetween"

    .line 10
    .line 11
    const-string v5, "0"

    .line 12
    .line 13
    if-eqz v2, :cond_8

    .line 14
    .line 15
    const-string v6, "truncated_timestamp_millis >= ? AND truncated_timestamp_millis < ?"

    .line 16
    .line 17
    const/4 v7, 0x0

    .line 18
    const/4 v8, 0x1

    .line 19
    if-eq v2, v8, :cond_5

    .line 20
    .line 21
    const/4 v8, 0x2

    .line 22
    if-eq v2, v8, :cond_2

    .line 23
    .line 24
    new-instance v2, Ljava/lang/StringBuilder;

    .line 25
    .line 26
    invoke-direct {v2}, Ljava/lang/StringBuilder;-><init>()V

    .line 27
    .line 28
    .line 29
    new-instance v8, Ljava/util/ArrayList;

    .line 30
    .line 31
    invoke-direct {v8}, Ljava/util/ArrayList;-><init>()V

    .line 32
    .line 33
    .line 34
    const-string v9, "SELECT emoticon, -1 AS truncated_timestamp_millis, MAX(last_event_millis) AS last_event_millis, SUM(shares) AS shares FROM emoticon_shares WHERE truncated_timestamp_millis < ? GROUP BY emoticon"

    .line 35
    .line 36
    invoke-virtual {v2, v9}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 37
    .line 38
    .line 39
    iget-wide v9, v0, Lgsg;->a:J

    .line 40
    .line 41
    invoke-static {v9, v10}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 42
    .line 43
    .line 44
    move-result-object v0

    .line 45
    invoke-virtual {v8, v0}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 46
    .line 47
    .line 48
    invoke-static {v2, v8}, Lwcs;->x(Ljava/lang/StringBuilder;Ljava/util/ArrayList;)Luci;

    .line 49
    .line 50
    .line 51
    move-result-object v0

    .line 52
    sget v2, Lgsw;->e:I

    .line 53
    .line 54
    invoke-static {v1, v0}, Lkwf;->Y(Luci;Luci;)Lrin;

    .line 55
    .line 56
    .line 57
    move-result-object v2

    .line 58
    :try_start_0
    new-instance v0, Lgsh;

    .line 59
    .line 60
    const/4 v8, 0x7

    .line 61
    invoke-direct {v0, v8}, Lgsh;-><init>(I)V

    .line 62
    .line 63
    .line 64
    invoke-virtual {v2, v0}, Lrin;->a(Lwqz;)Lwyx;

    .line 65
    .line 66
    .line 67
    move-result-object v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 68
    invoke-virtual {v2}, Lrin;->close()V

    .line 69
    .line 70
    .line 71
    move-object v2, v0

    .line 72
    check-cast v2, Lxed;

    .line 73
    .line 74
    iget v2, v2, Lxed;->d:I

    .line 75
    .line 76
    :goto_0
    const-string v8, "emoticon_shares"

    .line 77
    .line 78
    if-ge v7, v2, :cond_1

    .line 79
    .line 80
    invoke-interface {v0, v7}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 81
    .line 82
    .line 83
    move-result-object v11

    .line 84
    check-cast v11, Lgsw;

    .line 85
    .line 86
    iget-object v12, v11, Lgsw;->a:Ljava/lang/String;

    .line 87
    .line 88
    iget-wide v13, v11, Lgsw;->c:J

    .line 89
    .line 90
    move-wide v15, v13

    .line 91
    iget-wide v13, v11, Lgsw;->b:J

    .line 92
    .line 93
    iget v11, v11, Lgsw;->d:I

    .line 94
    .line 95
    move-wide/from16 v19, v9

    .line 96
    .line 97
    int-to-long v9, v11

    .line 98
    new-instance v11, Ljava/lang/StringBuilder;

    .line 99
    .line 100
    invoke-direct {v11}, Ljava/lang/StringBuilder;-><init>()V

    .line 101
    .line 102
    .line 103
    move-object/from16 p0, v0

    .line 104
    .line 105
    new-instance v0, Ljava/util/ArrayList;

    .line 106
    .line 107
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 108
    .line 109
    .line 110
    move/from16 v21, v2

    .line 111
    .line 112
    const-string v2, "UPDATE OR IGNORE emoticon_shares SET shares = ?, last_event_millis = ? WHERE emoticon = ? AND truncated_timestamp_millis = ?"

    .line 113
    .line 114
    invoke-virtual {v11, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 115
    .line 116
    .line 117
    invoke-static {v9, v10}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 118
    .line 119
    .line 120
    move-result-object v2

    .line 121
    invoke-virtual {v0, v2}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 122
    .line 123
    .line 124
    invoke-static/range {v15 .. v16}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 125
    .line 126
    .line 127
    move-result-object v2

    .line 128
    invoke-virtual {v0, v2}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 129
    .line 130
    .line 131
    invoke-virtual {v0, v12}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 132
    .line 133
    .line 134
    invoke-static {v13, v14}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 135
    .line 136
    .line 137
    move-result-object v2

    .line 138
    invoke-virtual {v0, v2}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 139
    .line 140
    .line 141
    invoke-static {v11, v0}, Lwcs;->x(Ljava/lang/StringBuilder;Ljava/util/ArrayList;)Luci;

    .line 142
    .line 143
    .line 144
    move-result-object v0

    .line 145
    invoke-static {v1, v0}, Lkwf;->X(Luci;Luci;)I

    .line 146
    .line 147
    .line 148
    move-result v0

    .line 149
    if-nez v0, :cond_0

    .line 150
    .line 151
    move-wide/from16 v17, v9

    .line 152
    .line 153
    invoke-static/range {v12 .. v18}, Lgsv;->a(Ljava/lang/String;JJJ)Landroid/content/ContentValues;

    .line 154
    .line 155
    .line 156
    move-result-object v0

    .line 157
    invoke-static {v1, v8, v0}, Lkwf;->W(Luci;Ljava/lang/String;Landroid/content/ContentValues;)V

    .line 158
    .line 159
    .line 160
    :cond_0
    add-int/lit8 v7, v7, 0x1

    .line 161
    .line 162
    move-object/from16 v0, p0

    .line 163
    .line 164
    move-wide/from16 v9, v19

    .line 165
    .line 166
    move/from16 v2, v21

    .line 167
    .line 168
    goto :goto_0

    .line 169
    :cond_1
    move-wide/from16 v19, v9

    .line 170
    .line 171
    invoke-static/range {v19 .. v20}, Ljava/lang/String;->valueOf(J)Ljava/lang/String;

    .line 172
    .line 173
    .line 174
    move-result-object v0

    .line 175
    filled-new-array {v5, v0}, [Ljava/lang/String;

    .line 176
    .line 177
    .line 178
    move-result-object v0

    .line 179
    invoke-virtual {v1, v8, v6, v0}, Luci;->c(Ljava/lang/String;Ljava/lang/String;[Ljava/lang/String;)I

    .line 180
    .line 181
    .line 182
    move-result v0

    .line 183
    int-to-long v0, v0

    .line 184
    sget-object v2, Lgsv;->a:Lxhg;

    .line 185
    .line 186
    invoke-virtual {v2}, Lxgw;->b()Lxhu;

    .line 187
    .line 188
    .line 189
    move-result-object v2

    .line 190
    check-cast v2, Lxhd;

    .line 191
    .line 192
    const/16 v5, 0x17e

    .line 193
    .line 194
    const-string v6, "EmoticonSharesHistory.java"

    .line 195
    .line 196
    const-string v7, "com/google/android/apps/inputmethod/libs/expression/history/EmoticonSharesHistory"

    .line 197
    .line 198
    invoke-interface {v2, v7, v4, v5, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 199
    .line 200
    .line 201
    move-result-object v2

    .line 202
    check-cast v2, Lxhd;

    .line 203
    .line 204
    invoke-interface {v2, v3, v0, v1, v8}, Lxhd;->E(Ljava/lang/String;JLjava/lang/Object;)V

    .line 205
    .line 206
    .line 207
    return-void

    .line 208
    :catchall_0
    move-exception v0

    .line 209
    move-object v1, v0

    .line 210
    :try_start_1
    invoke-virtual {v2}, Lrin;->close()V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 211
    .line 212
    .line 213
    goto :goto_1

    .line 214
    :catchall_1
    move-exception v0

    .line 215
    invoke-virtual {v1, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 216
    .line 217
    .line 218
    :goto_1
    throw v1

    .line 219
    :cond_2
    new-instance v2, Ljava/lang/StringBuilder;

    .line 220
    .line 221
    invoke-direct {v2}, Ljava/lang/StringBuilder;-><init>()V

    .line 222
    .line 223
    .line 224
    new-instance v8, Ljava/util/ArrayList;

    .line 225
    .line 226
    invoke-direct {v8}, Ljava/util/ArrayList;-><init>()V

    .line 227
    .line 228
    .line 229
    const-string v9, "SELECT emoji, base_variant_emoji, -1 AS truncated_timestamp_millis, MAX(last_event_millis) AS last_event_millis, SUM(shares) AS shares FROM emoji_shares WHERE truncated_timestamp_millis < ? GROUP BY emoji, base_variant_emoji"

    .line 230
    .line 231
    invoke-virtual {v2, v9}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 232
    .line 233
    .line 234
    iget-wide v9, v0, Lgsg;->a:J

    .line 235
    .line 236
    invoke-static {v9, v10}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 237
    .line 238
    .line 239
    move-result-object v0

    .line 240
    invoke-virtual {v8, v0}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 241
    .line 242
    .line 243
    invoke-static {v2, v8}, Lwcs;->x(Ljava/lang/StringBuilder;Ljava/util/ArrayList;)Luci;

    .line 244
    .line 245
    .line 246
    move-result-object v0

    .line 247
    sget v2, Lgss;->f:I

    .line 248
    .line 249
    invoke-static {v1, v0}, Lkwf;->Y(Luci;Luci;)Lrin;

    .line 250
    .line 251
    .line 252
    move-result-object v2

    .line 253
    :try_start_2
    new-instance v0, Lgsh;

    .line 254
    .line 255
    const/4 v8, 0x3

    .line 256
    invoke-direct {v0, v8}, Lgsh;-><init>(I)V

    .line 257
    .line 258
    .line 259
    invoke-virtual {v2, v0}, Lrin;->a(Lwqz;)Lwyx;

    .line 260
    .line 261
    .line 262
    move-result-object v0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_2

    .line 263
    invoke-virtual {v2}, Lrin;->close()V

    .line 264
    .line 265
    .line 266
    move-object v2, v0

    .line 267
    check-cast v2, Lxed;

    .line 268
    .line 269
    iget v2, v2, Lxed;->d:I

    .line 270
    .line 271
    :goto_2
    const-string v8, "emoji_shares"

    .line 272
    .line 273
    if-ge v7, v2, :cond_4

    .line 274
    .line 275
    invoke-interface {v0, v7}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 276
    .line 277
    .line 278
    move-result-object v11

    .line 279
    check-cast v11, Lgss;

    .line 280
    .line 281
    iget-object v12, v11, Lgss;->a:Ljava/lang/String;

    .line 282
    .line 283
    iget-object v13, v11, Lgss;->b:Ljava/lang/String;

    .line 284
    .line 285
    iget-wide v14, v11, Lgss;->d:J

    .line 286
    .line 287
    move-wide/from16 v16, v14

    .line 288
    .line 289
    iget-wide v14, v11, Lgss;->c:J

    .line 290
    .line 291
    iget v11, v11, Lgss;->e:I

    .line 292
    .line 293
    move-wide/from16 v20, v9

    .line 294
    .line 295
    int-to-long v9, v11

    .line 296
    new-instance v11, Ljava/lang/StringBuilder;

    .line 297
    .line 298
    invoke-direct {v11}, Ljava/lang/StringBuilder;-><init>()V

    .line 299
    .line 300
    .line 301
    move-object/from16 p0, v0

    .line 302
    .line 303
    new-instance v0, Ljava/util/ArrayList;

    .line 304
    .line 305
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 306
    .line 307
    .line 308
    move/from16 v22, v2

    .line 309
    .line 310
    const-string v2, "UPDATE OR IGNORE emoji_shares SET shares = ?, last_event_millis = ? WHERE emoji = ? AND base_variant_emoji = ? AND truncated_timestamp_millis = ?"

    .line 311
    .line 312
    invoke-virtual {v11, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 313
    .line 314
    .line 315
    invoke-static {v9, v10}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 316
    .line 317
    .line 318
    move-result-object v2

    .line 319
    invoke-virtual {v0, v2}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 320
    .line 321
    .line 322
    invoke-static/range {v16 .. v17}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 323
    .line 324
    .line 325
    move-result-object v2

    .line 326
    invoke-virtual {v0, v2}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 327
    .line 328
    .line 329
    invoke-virtual {v0, v12}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 330
    .line 331
    .line 332
    invoke-virtual {v0, v13}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 333
    .line 334
    .line 335
    invoke-static {v14, v15}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 336
    .line 337
    .line 338
    move-result-object v2

    .line 339
    invoke-virtual {v0, v2}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 340
    .line 341
    .line 342
    invoke-static {v11, v0}, Lwcs;->x(Ljava/lang/StringBuilder;Ljava/util/ArrayList;)Luci;

    .line 343
    .line 344
    .line 345
    move-result-object v0

    .line 346
    invoke-static {v1, v0}, Lkwf;->X(Luci;Luci;)I

    .line 347
    .line 348
    .line 349
    move-result v0

    .line 350
    if-nez v0, :cond_3

    .line 351
    .line 352
    move-wide/from16 v18, v9

    .line 353
    .line 354
    invoke-static/range {v12 .. v19}, Lgsq;->a(Ljava/lang/String;Ljava/lang/String;JJJ)Landroid/content/ContentValues;

    .line 355
    .line 356
    .line 357
    move-result-object v0

    .line 358
    invoke-static {v1, v8, v0}, Lkwf;->W(Luci;Ljava/lang/String;Landroid/content/ContentValues;)V

    .line 359
    .line 360
    .line 361
    :cond_3
    add-int/lit8 v7, v7, 0x1

    .line 362
    .line 363
    move-object/from16 v0, p0

    .line 364
    .line 365
    move-wide/from16 v9, v20

    .line 366
    .line 367
    move/from16 v2, v22

    .line 368
    .line 369
    goto :goto_2

    .line 370
    :cond_4
    move-wide/from16 v20, v9

    .line 371
    .line 372
    invoke-static/range {v20 .. v21}, Ljava/lang/String;->valueOf(J)Ljava/lang/String;

    .line 373
    .line 374
    .line 375
    move-result-object v0

    .line 376
    filled-new-array {v5, v0}, [Ljava/lang/String;

    .line 377
    .line 378
    .line 379
    move-result-object v0

    .line 380
    invoke-virtual {v1, v8, v6, v0}, Luci;->c(Ljava/lang/String;Ljava/lang/String;[Ljava/lang/String;)I

    .line 381
    .line 382
    .line 383
    move-result v0

    .line 384
    int-to-long v0, v0

    .line 385
    sget-object v2, Lgsq;->a:Lxhg;

    .line 386
    .line 387
    invoke-virtual {v2}, Lxgw;->b()Lxhu;

    .line 388
    .line 389
    .line 390
    move-result-object v2

    .line 391
    check-cast v2, Lxhd;

    .line 392
    .line 393
    const/16 v5, 0x21d

    .line 394
    .line 395
    const-string v6, "EmojiSharesHistory.java"

    .line 396
    .line 397
    const-string v7, "com/google/android/apps/inputmethod/libs/expression/history/EmojiSharesHistory"

    .line 398
    .line 399
    invoke-interface {v2, v7, v4, v5, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 400
    .line 401
    .line 402
    move-result-object v2

    .line 403
    check-cast v2, Lxhd;

    .line 404
    .line 405
    invoke-interface {v2, v3, v0, v1, v8}, Lxhd;->E(Ljava/lang/String;JLjava/lang/Object;)V

    .line 406
    .line 407
    .line 408
    return-void

    .line 409
    :catchall_2
    move-exception v0

    .line 410
    move-object v1, v0

    .line 411
    :try_start_3
    invoke-virtual {v2}, Lrin;->close()V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_3

    .line 412
    .line 413
    .line 414
    goto :goto_3

    .line 415
    :catchall_3
    move-exception v0

    .line 416
    invoke-virtual {v1, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 417
    .line 418
    .line 419
    :goto_3
    throw v1

    .line 420
    :cond_5
    new-instance v2, Ljava/lang/StringBuilder;

    .line 421
    .line 422
    invoke-direct {v2}, Ljava/lang/StringBuilder;-><init>()V

    .line 423
    .line 424
    .line 425
    new-instance v9, Ljava/util/ArrayList;

    .line 426
    .line 427
    invoke-direct {v9}, Ljava/util/ArrayList;-><init>()V

    .line 428
    .line 429
    .line 430
    const-string v10, "SELECT animated_emoji, -1 AS truncated_timestamp_millis, MAX(last_event_millis) AS last_event_millis, SUM(usage) AS usage FROM animated_emoji_usage WHERE truncated_timestamp_millis < ? GROUP BY animated_emoji"

    .line 431
    .line 432
    invoke-virtual {v2, v10}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 433
    .line 434
    .line 435
    iget-wide v10, v0, Lgsg;->a:J

    .line 436
    .line 437
    invoke-static {v10, v11}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 438
    .line 439
    .line 440
    move-result-object v0

    .line 441
    invoke-virtual {v9, v0}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 442
    .line 443
    .line 444
    invoke-static {v2, v9}, Lwcs;->x(Ljava/lang/StringBuilder;Ljava/util/ArrayList;)Luci;

    .line 445
    .line 446
    .line 447
    move-result-object v0

    .line 448
    sget v2, Lgsf;->e:I

    .line 449
    .line 450
    invoke-static {v1, v0}, Lkwf;->Y(Luci;Luci;)Lrin;

    .line 451
    .line 452
    .line 453
    move-result-object v2

    .line 454
    :try_start_4
    new-instance v0, Lgsh;

    .line 455
    .line 456
    invoke-direct {v0, v8}, Lgsh;-><init>(I)V

    .line 457
    .line 458
    .line 459
    invoke-virtual {v2, v0}, Lrin;->a(Lwqz;)Lwyx;

    .line 460
    .line 461
    .line 462
    move-result-object v0
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_4

    .line 463
    invoke-virtual {v2}, Lrin;->close()V

    .line 464
    .line 465
    .line 466
    move-object v2, v0

    .line 467
    check-cast v2, Lxed;

    .line 468
    .line 469
    iget v2, v2, Lxed;->d:I

    .line 470
    .line 471
    :goto_4
    const-string v8, "animated_emoji_usage"

    .line 472
    .line 473
    if-ge v7, v2, :cond_7

    .line 474
    .line 475
    invoke-interface {v0, v7}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 476
    .line 477
    .line 478
    move-result-object v9

    .line 479
    check-cast v9, Lgsf;

    .line 480
    .line 481
    iget-object v12, v9, Lgsf;->a:Ljava/lang/String;

    .line 482
    .line 483
    iget-wide v13, v9, Lgsf;->c:J

    .line 484
    .line 485
    move-wide v15, v13

    .line 486
    iget-wide v13, v9, Lgsf;->b:J

    .line 487
    .line 488
    iget v9, v9, Lgsf;->d:I

    .line 489
    .line 490
    move-wide/from16 v19, v10

    .line 491
    .line 492
    int-to-long v9, v9

    .line 493
    new-instance v11, Ljava/lang/StringBuilder;

    .line 494
    .line 495
    invoke-direct {v11}, Ljava/lang/StringBuilder;-><init>()V

    .line 496
    .line 497
    .line 498
    move-object/from16 p0, v0

    .line 499
    .line 500
    new-instance v0, Ljava/util/ArrayList;

    .line 501
    .line 502
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 503
    .line 504
    .line 505
    move/from16 v21, v2

    .line 506
    .line 507
    const-string v2, "UPDATE OR IGNORE animated_emoji_usage SET usage = ?, last_event_millis = ? WHERE animated_emoji = ? AND truncated_timestamp_millis = ?"

    .line 508
    .line 509
    invoke-virtual {v11, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 510
    .line 511
    .line 512
    invoke-static {v9, v10}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 513
    .line 514
    .line 515
    move-result-object v2

    .line 516
    invoke-virtual {v0, v2}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 517
    .line 518
    .line 519
    invoke-static/range {v15 .. v16}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 520
    .line 521
    .line 522
    move-result-object v2

    .line 523
    invoke-virtual {v0, v2}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 524
    .line 525
    .line 526
    invoke-virtual {v0, v12}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 527
    .line 528
    .line 529
    invoke-static {v13, v14}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 530
    .line 531
    .line 532
    move-result-object v2

    .line 533
    invoke-virtual {v0, v2}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 534
    .line 535
    .line 536
    invoke-static {v11, v0}, Lwcs;->x(Ljava/lang/StringBuilder;Ljava/util/ArrayList;)Luci;

    .line 537
    .line 538
    .line 539
    move-result-object v0

    .line 540
    invoke-static {v1, v0}, Lkwf;->X(Luci;Luci;)I

    .line 541
    .line 542
    .line 543
    move-result v0

    .line 544
    if-nez v0, :cond_6

    .line 545
    .line 546
    move-wide/from16 v17, v9

    .line 547
    .line 548
    invoke-static/range {v12 .. v18}, Lgse;->a(Ljava/lang/String;JJJ)Landroid/content/ContentValues;

    .line 549
    .line 550
    .line 551
    move-result-object v0

    .line 552
    invoke-static {v1, v8, v0}, Lkwf;->W(Luci;Ljava/lang/String;Landroid/content/ContentValues;)V

    .line 553
    .line 554
    .line 555
    :cond_6
    add-int/lit8 v7, v7, 0x1

    .line 556
    .line 557
    move-object/from16 v0, p0

    .line 558
    .line 559
    move-wide/from16 v10, v19

    .line 560
    .line 561
    move/from16 v2, v21

    .line 562
    .line 563
    goto :goto_4

    .line 564
    :cond_7
    move-wide/from16 v19, v10

    .line 565
    .line 566
    invoke-static/range {v19 .. v20}, Ljava/lang/String;->valueOf(J)Ljava/lang/String;

    .line 567
    .line 568
    .line 569
    move-result-object v0

    .line 570
    filled-new-array {v5, v0}, [Ljava/lang/String;

    .line 571
    .line 572
    .line 573
    move-result-object v0

    .line 574
    invoke-virtual {v1, v8, v6, v0}, Luci;->c(Ljava/lang/String;Ljava/lang/String;[Ljava/lang/String;)I

    .line 575
    .line 576
    .line 577
    move-result v0

    .line 578
    int-to-long v0, v0

    .line 579
    sget-object v2, Lgse;->a:Lxhg;

    .line 580
    .line 581
    invoke-virtual {v2}, Lxgw;->b()Lxhu;

    .line 582
    .line 583
    .line 584
    move-result-object v2

    .line 585
    check-cast v2, Lxhd;

    .line 586
    .line 587
    const/16 v5, 0x150

    .line 588
    .line 589
    const-string v6, "AnimatedEmojiUsageHistory.java"

    .line 590
    .line 591
    const-string v7, "com/google/android/apps/inputmethod/libs/expression/history/AnimatedEmojiUsageHistory"

    .line 592
    .line 593
    invoke-interface {v2, v7, v4, v5, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 594
    .line 595
    .line 596
    move-result-object v2

    .line 597
    check-cast v2, Lxhd;

    .line 598
    .line 599
    invoke-interface {v2, v3, v0, v1, v8}, Lxhd;->E(Ljava/lang/String;JLjava/lang/Object;)V

    .line 600
    .line 601
    .line 602
    goto :goto_6

    .line 603
    :catchall_4
    move-exception v0

    .line 604
    move-object v1, v0

    .line 605
    :try_start_5
    invoke-virtual {v2}, Lrin;->close()V
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_5

    .line 606
    .line 607
    .line 608
    goto :goto_5

    .line 609
    :catchall_5
    move-exception v0

    .line 610
    invoke-virtual {v1, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 611
    .line 612
    .line 613
    :goto_5
    throw v1

    .line 614
    :cond_8
    iget-wide v6, v0, Lgsg;->a:J

    .line 615
    .line 616
    invoke-static {v6, v7}, Ljava/lang/String;->valueOf(J)Ljava/lang/String;

    .line 617
    .line 618
    .line 619
    move-result-object v0

    .line 620
    filled-new-array {v5, v0}, [Ljava/lang/String;

    .line 621
    .line 622
    .line 623
    move-result-object v0

    .line 624
    const-string v2, "last_event_millis >= ? AND last_event_millis < ?"

    .line 625
    .line 626
    const-string v5, "emoji_filters"

    .line 627
    .line 628
    invoke-virtual {v1, v5, v2, v0}, Luci;->c(Ljava/lang/String;Ljava/lang/String;[Ljava/lang/String;)I

    .line 629
    .line 630
    .line 631
    move-result v0

    .line 632
    int-to-long v0, v0

    .line 633
    sget-object v2, Lgsj;->a:Lxhg;

    .line 634
    .line 635
    invoke-virtual {v2}, Lxgw;->b()Lxhu;

    .line 636
    .line 637
    .line 638
    move-result-object v2

    .line 639
    check-cast v2, Lxhd;

    .line 640
    .line 641
    const/16 v6, 0xe2

    .line 642
    .line 643
    const-string v7, "EmojiFiltersHistory.java"

    .line 644
    .line 645
    const-string v8, "com/google/android/apps/inputmethod/libs/expression/history/EmojiFiltersHistory"

    .line 646
    .line 647
    invoke-interface {v2, v8, v4, v6, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 648
    .line 649
    .line 650
    move-result-object v2

    .line 651
    check-cast v2, Lxhd;

    .line 652
    .line 653
    invoke-interface {v2, v3, v0, v1, v5}, Lxhd;->E(Ljava/lang/String;JLjava/lang/Object;)V

    .line 654
    .line 655
    .line 656
    :goto_6
    return-void
.end method
