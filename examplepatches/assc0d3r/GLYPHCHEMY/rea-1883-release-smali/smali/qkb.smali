.class public final Lqkb;
.super Lqhj;
.source "PG"


# static fields
.field public static final a:[Lqic;

.field private static final f:Lxhg;


# instance fields
.field private final g:Lqka;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    const/16 v0, 0x9

    .line 2
    .line 3
    new-array v0, v0, [Lqic;

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    sget-object v2, Lnfh;->a:Lnfh;

    .line 7
    .line 8
    aput-object v2, v0, v1

    .line 9
    .line 10
    const/4 v1, 0x1

    .line 11
    sget-object v2, Lnfh;->b:Lnfh;

    .line 12
    .line 13
    aput-object v2, v0, v1

    .line 14
    .line 15
    const/4 v1, 0x2

    .line 16
    sget-object v2, Lpjs;->b:Lpjs;

    .line 17
    .line 18
    aput-object v2, v0, v1

    .line 19
    .line 20
    const/4 v1, 0x3

    .line 21
    sget-object v2, Lpjs;->a:Lpjs;

    .line 22
    .line 23
    aput-object v2, v0, v1

    .line 24
    .line 25
    const/4 v1, 0x4

    .line 26
    sget-object v2, Lpjs;->i:Lpjs;

    .line 27
    .line 28
    aput-object v2, v0, v1

    .line 29
    .line 30
    const/4 v1, 0x5

    .line 31
    sget-object v2, Lpjs;->g:Lpjs;

    .line 32
    .line 33
    aput-object v2, v0, v1

    .line 34
    .line 35
    const/4 v1, 0x6

    .line 36
    sget-object v2, Lpjs;->c:Lpjs;

    .line 37
    .line 38
    aput-object v2, v0, v1

    .line 39
    .line 40
    const/4 v1, 0x7

    .line 41
    sget-object v2, Lpjs;->e:Lpjs;

    .line 42
    .line 43
    aput-object v2, v0, v1

    .line 44
    .line 45
    const/16 v1, 0x8

    .line 46
    .line 47
    sget-object v2, Lpjs;->l:Lpjs;

    .line 48
    .line 49
    aput-object v2, v0, v1

    .line 50
    .line 51
    sput-object v0, Lqkb;->a:[Lqic;

    .line 52
    .line 53
    const-string v0, "com/google/android/libraries/inputmethod/metricstracker/metricsprocessor/StartupMetricsProcessorHelper"

    .line 54
    .line 55
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 56
    .line 57
    .line 58
    move-result-object v0

    .line 59
    sput-object v0, Lqkb;->f:Lxhg;

    .line 60
    .line 61
    return-void
.end method

.method public constructor <init>(Lqka;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Lqhj;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lqkb;->g:Lqka;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a()[Lqic;
    .locals 0

    .line 1
    sget-object p0, Lqkb;->a:[Lqic;

    .line 2
    .line 3
    return-object p0
.end method

.method protected final b(Lqic;[Ljava/lang/Object;)Z
    .locals 19

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    sget-object v2, Lnfh;->a:Lnfh;

    .line 6
    .line 7
    const-string v3, "the 0th argument is null!"

    .line 8
    .line 9
    const-string v4, "doProcessMetrics"

    .line 10
    .line 11
    const-string v5, "com/google/android/libraries/inputmethod/metricstracker/metricsprocessor/StartupMetricsProcessorHelper"

    .line 12
    .line 13
    const/4 v6, 0x1

    .line 14
    const/4 v7, 0x0

    .line 15
    const-string v8, "StartupMetricsProcessorHelper.java"

    .line 16
    .line 17
    if-ne v2, v1, :cond_1

    .line 18
    .line 19
    aget-object v1, p2, v7

    .line 20
    .line 21
    if-nez v1, :cond_0

    .line 22
    .line 23
    sget-object v0, Lqkb;->f:Lxhg;

    .line 24
    .line 25
    sget-object v1, Lood;->a:Lood;

    .line 26
    .line 27
    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    const/16 v1, 0x1c

    .line 32
    .line 33
    invoke-interface {v0, v5, v4, v1, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 34
    .line 35
    .line 36
    move-result-object v0

    .line 37
    check-cast v0, Lxhd;

    .line 38
    .line 39
    invoke-interface {v0, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 40
    .line 41
    .line 42
    goto/16 :goto_0

    .line 43
    .line 44
    :cond_0
    iget-object v0, v0, Lqkb;->g:Lqka;

    .line 45
    .line 46
    check-cast v1, Ljava/lang/Number;

    .line 47
    .line 48
    invoke-virtual {v1}, Ljava/lang/Number;->longValue()J

    .line 49
    .line 50
    .line 51
    move-result-wide v1

    .line 52
    invoke-virtual {v0}, Lqka;->d()V

    .line 53
    .line 54
    .line 55
    iput-wide v1, v0, Lqka;->j:J

    .line 56
    .line 57
    iput-wide v1, v0, Lqka;->k:J

    .line 58
    .line 59
    iput-boolean v6, v0, Lqka;->f:Z

    .line 60
    .line 61
    goto/16 :goto_7

    .line 62
    .line 63
    :cond_1
    sget-object v2, Lnfh;->b:Lnfh;

    .line 64
    .line 65
    const-string v9, "the 1th argument is null!"

    .line 66
    .line 67
    const-wide/16 v10, 0x0

    .line 68
    .line 69
    if-ne v2, v1, :cond_4

    .line 70
    .line 71
    aget-object v1, p2, v7

    .line 72
    .line 73
    if-nez v1, :cond_2

    .line 74
    .line 75
    sget-object v0, Lqkb;->f:Lxhg;

    .line 76
    .line 77
    sget-object v1, Lood;->a:Lood;

    .line 78
    .line 79
    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 80
    .line 81
    .line 82
    move-result-object v0

    .line 83
    const/16 v1, 0x23

    .line 84
    .line 85
    invoke-interface {v0, v5, v4, v1, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 86
    .line 87
    .line 88
    move-result-object v0

    .line 89
    check-cast v0, Lxhd;

    .line 90
    .line 91
    invoke-interface {v0, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 92
    .line 93
    .line 94
    goto/16 :goto_0

    .line 95
    .line 96
    :cond_2
    aget-object v2, p2, v6

    .line 97
    .line 98
    if-nez v2, :cond_3

    .line 99
    .line 100
    sget-object v0, Lqkb;->f:Lxhg;

    .line 101
    .line 102
    sget-object v1, Lood;->a:Lood;

    .line 103
    .line 104
    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 105
    .line 106
    .line 107
    move-result-object v0

    .line 108
    const/16 v1, 0x27

    .line 109
    .line 110
    invoke-interface {v0, v5, v4, v1, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 111
    .line 112
    .line 113
    move-result-object v0

    .line 114
    check-cast v0, Lxhd;

    .line 115
    .line 116
    invoke-interface {v0, v9}, Lxhd;->t(Ljava/lang/String;)V

    .line 117
    .line 118
    .line 119
    goto/16 :goto_0

    .line 120
    .line 121
    :cond_3
    iget-object v12, v0, Lqkb;->g:Lqka;

    .line 122
    .line 123
    check-cast v1, Ljava/lang/Number;

    .line 124
    .line 125
    invoke-virtual {v1}, Ljava/lang/Number;->longValue()J

    .line 126
    .line 127
    .line 128
    move-result-wide v14

    .line 129
    aget-object v0, p2, v6

    .line 130
    .line 131
    check-cast v0, Ljava/lang/Number;

    .line 132
    .line 133
    invoke-virtual {v0}, Ljava/lang/Number;->longValue()J

    .line 134
    .line 135
    .line 136
    move-result-wide v16

    .line 137
    iget-wide v0, v12, Lqka;->j:J

    .line 138
    .line 139
    cmp-long v0, v0, v10

    .line 140
    .line 141
    if-lez v0, :cond_26

    .line 142
    .line 143
    iget-wide v0, v12, Lqka;->k:J

    .line 144
    .line 145
    cmp-long v0, v0, v10

    .line 146
    .line 147
    if-lez v0, :cond_26

    .line 148
    .line 149
    sget-object v13, Lxwd;->k:Lxwd;

    .line 150
    .line 151
    invoke-virtual/range {v12 .. v17}, Lqka;->c(Lxwd;JJ)V

    .line 152
    .line 153
    .line 154
    goto/16 :goto_7

    .line 155
    .line 156
    :cond_4
    sget-object v2, Lpjs;->b:Lpjs;

    .line 157
    .line 158
    if-ne v2, v1, :cond_7

    .line 159
    .line 160
    aget-object v1, p2, v7

    .line 161
    .line 162
    if-nez v1, :cond_5

    .line 163
    .line 164
    sget-object v0, Lqkb;->f:Lxhg;

    .line 165
    .line 166
    sget-object v1, Lood;->a:Lood;

    .line 167
    .line 168
    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 169
    .line 170
    .line 171
    move-result-object v0

    .line 172
    const/16 v1, 0x2e

    .line 173
    .line 174
    invoke-interface {v0, v5, v4, v1, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 175
    .line 176
    .line 177
    move-result-object v0

    .line 178
    check-cast v0, Lxhd;

    .line 179
    .line 180
    invoke-interface {v0, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 181
    .line 182
    .line 183
    goto/16 :goto_0

    .line 184
    .line 185
    :cond_5
    aget-object v2, p2, v6

    .line 186
    .line 187
    if-nez v2, :cond_6

    .line 188
    .line 189
    sget-object v0, Lqkb;->f:Lxhg;

    .line 190
    .line 191
    sget-object v1, Lood;->a:Lood;

    .line 192
    .line 193
    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 194
    .line 195
    .line 196
    move-result-object v0

    .line 197
    const/16 v1, 0x32

    .line 198
    .line 199
    invoke-interface {v0, v5, v4, v1, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 200
    .line 201
    .line 202
    move-result-object v0

    .line 203
    check-cast v0, Lxhd;

    .line 204
    .line 205
    invoke-interface {v0, v9}, Lxhd;->t(Ljava/lang/String;)V

    .line 206
    .line 207
    .line 208
    goto/16 :goto_0

    .line 209
    .line 210
    :cond_6
    iget-object v0, v0, Lqkb;->g:Lqka;

    .line 211
    .line 212
    check-cast v1, Ljava/lang/Number;

    .line 213
    .line 214
    invoke-virtual {v1}, Ljava/lang/Number;->longValue()J

    .line 215
    .line 216
    .line 217
    move-result-wide v1

    .line 218
    aget-object v3, p2, v6

    .line 219
    .line 220
    check-cast v3, Ljava/lang/Number;

    .line 221
    .line 222
    invoke-virtual {v3}, Ljava/lang/Number;->longValue()J

    .line 223
    .line 224
    .line 225
    move-result-wide v3

    .line 226
    iput-boolean v6, v0, Lqka;->g:Z

    .line 227
    .line 228
    invoke-virtual {v0, v1, v2, v3, v4}, Lqka;->e(JJ)V

    .line 229
    .line 230
    .line 231
    goto/16 :goto_7

    .line 232
    .line 233
    :cond_7
    sget-object v2, Lpjs;->a:Lpjs;

    .line 234
    .line 235
    if-ne v2, v1, :cond_a

    .line 236
    .line 237
    aget-object v1, p2, v7

    .line 238
    .line 239
    if-nez v1, :cond_8

    .line 240
    .line 241
    sget-object v0, Lqkb;->f:Lxhg;

    .line 242
    .line 243
    sget-object v1, Lood;->a:Lood;

    .line 244
    .line 245
    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 246
    .line 247
    .line 248
    move-result-object v0

    .line 249
    const/16 v1, 0x39

    .line 250
    .line 251
    invoke-interface {v0, v5, v4, v1, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 252
    .line 253
    .line 254
    move-result-object v0

    .line 255
    check-cast v0, Lxhd;

    .line 256
    .line 257
    invoke-interface {v0, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 258
    .line 259
    .line 260
    goto/16 :goto_0

    .line 261
    .line 262
    :cond_8
    aget-object v2, p2, v6

    .line 263
    .line 264
    if-nez v2, :cond_9

    .line 265
    .line 266
    sget-object v0, Lqkb;->f:Lxhg;

    .line 267
    .line 268
    sget-object v1, Lood;->a:Lood;

    .line 269
    .line 270
    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 271
    .line 272
    .line 273
    move-result-object v0

    .line 274
    const/16 v1, 0x3d

    .line 275
    .line 276
    invoke-interface {v0, v5, v4, v1, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 277
    .line 278
    .line 279
    move-result-object v0

    .line 280
    check-cast v0, Lxhd;

    .line 281
    .line 282
    invoke-interface {v0, v9}, Lxhd;->t(Ljava/lang/String;)V

    .line 283
    .line 284
    .line 285
    goto/16 :goto_0

    .line 286
    .line 287
    :cond_9
    iget-object v0, v0, Lqkb;->g:Lqka;

    .line 288
    .line 289
    check-cast v1, Ljava/lang/Number;

    .line 290
    .line 291
    invoke-virtual {v1}, Ljava/lang/Number;->longValue()J

    .line 292
    .line 293
    .line 294
    move-result-wide v1

    .line 295
    aget-object v3, p2, v6

    .line 296
    .line 297
    check-cast v3, Ljava/lang/Number;

    .line 298
    .line 299
    invoke-virtual {v3}, Ljava/lang/Number;->longValue()J

    .line 300
    .line 301
    .line 302
    move-result-wide v3

    .line 303
    iput-boolean v7, v0, Lqka;->g:Z

    .line 304
    .line 305
    invoke-virtual {v0, v1, v2, v3, v4}, Lqka;->e(JJ)V

    .line 306
    .line 307
    .line 308
    goto/16 :goto_7

    .line 309
    .line 310
    :cond_a
    sget-object v2, Lpjs;->i:Lpjs;

    .line 311
    .line 312
    if-ne v2, v1, :cond_b

    .line 313
    .line 314
    iget-object v0, v0, Lqkb;->g:Lqka;

    .line 315
    .line 316
    invoke-virtual {v0}, Lqka;->d()V

    .line 317
    .line 318
    .line 319
    goto/16 :goto_7

    .line 320
    .line 321
    :cond_b
    sget-object v2, Lpjs;->g:Lpjs;

    .line 322
    .line 323
    const/4 v12, 0x2

    .line 324
    if-ne v2, v1, :cond_f

    .line 325
    .line 326
    aget-object v1, p2, v7

    .line 327
    .line 328
    if-nez v1, :cond_c

    .line 329
    .line 330
    sget-object v0, Lqkb;->f:Lxhg;

    .line 331
    .line 332
    sget-object v1, Lood;->a:Lood;

    .line 333
    .line 334
    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 335
    .line 336
    .line 337
    move-result-object v0

    .line 338
    const/16 v1, 0x47

    .line 339
    .line 340
    invoke-interface {v0, v5, v4, v1, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 341
    .line 342
    .line 343
    move-result-object v0

    .line 344
    check-cast v0, Lxhd;

    .line 345
    .line 346
    invoke-interface {v0, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 347
    .line 348
    .line 349
    goto/16 :goto_0

    .line 350
    .line 351
    :cond_c
    aget-object v2, p2, v6

    .line 352
    .line 353
    if-nez v2, :cond_d

    .line 354
    .line 355
    sget-object v0, Lqkb;->f:Lxhg;

    .line 356
    .line 357
    sget-object v1, Lood;->a:Lood;

    .line 358
    .line 359
    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 360
    .line 361
    .line 362
    move-result-object v0

    .line 363
    const/16 v1, 0x4b

    .line 364
    .line 365
    invoke-interface {v0, v5, v4, v1, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 366
    .line 367
    .line 368
    move-result-object v0

    .line 369
    check-cast v0, Lxhd;

    .line 370
    .line 371
    invoke-interface {v0, v9}, Lxhd;->t(Ljava/lang/String;)V

    .line 372
    .line 373
    .line 374
    goto/16 :goto_0

    .line 375
    .line 376
    :cond_d
    aget-object v2, p2, v12

    .line 377
    .line 378
    if-nez v2, :cond_e

    .line 379
    .line 380
    sget-object v0, Lqkb;->f:Lxhg;

    .line 381
    .line 382
    sget-object v1, Lood;->a:Lood;

    .line 383
    .line 384
    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 385
    .line 386
    .line 387
    move-result-object v0

    .line 388
    const/16 v1, 0x4f

    .line 389
    .line 390
    invoke-interface {v0, v5, v4, v1, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 391
    .line 392
    .line 393
    move-result-object v0

    .line 394
    check-cast v0, Lxhd;

    .line 395
    .line 396
    const-string v1, "the 2th argument is null!"

    .line 397
    .line 398
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 399
    .line 400
    .line 401
    goto/16 :goto_0

    .line 402
    .line 403
    :cond_e
    iget-object v13, v0, Lqkb;->g:Lqka;

    .line 404
    .line 405
    check-cast v1, Ljava/lang/Boolean;

    .line 406
    .line 407
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 408
    .line 409
    .line 410
    aget-object v0, p2, v6

    .line 411
    .line 412
    check-cast v0, Ljava/lang/Number;

    .line 413
    .line 414
    invoke-virtual {v0}, Ljava/lang/Number;->longValue()J

    .line 415
    .line 416
    .line 417
    move-result-wide v15

    .line 418
    aget-object v0, p2, v12

    .line 419
    .line 420
    check-cast v0, Ljava/lang/Number;

    .line 421
    .line 422
    invoke-virtual {v0}, Ljava/lang/Number;->longValue()J

    .line 423
    .line 424
    .line 425
    move-result-wide v17

    .line 426
    iget-wide v0, v13, Lqka;->j:J

    .line 427
    .line 428
    cmp-long v0, v0, v10

    .line 429
    .line 430
    if-lez v0, :cond_26

    .line 431
    .line 432
    iget-wide v0, v13, Lqka;->k:J

    .line 433
    .line 434
    cmp-long v0, v0, v10

    .line 435
    .line 436
    if-lez v0, :cond_26

    .line 437
    .line 438
    sget-object v14, Lxwd;->m:Lxwd;

    .line 439
    .line 440
    invoke-virtual/range {v13 .. v18}, Lqka;->c(Lxwd;JJ)V

    .line 441
    .line 442
    .line 443
    goto/16 :goto_7

    .line 444
    .line 445
    :cond_f
    sget-object v2, Lpjs;->c:Lpjs;

    .line 446
    .line 447
    if-ne v2, v1, :cond_12

    .line 448
    .line 449
    aget-object v1, p2, v7

    .line 450
    .line 451
    if-nez v1, :cond_10

    .line 452
    .line 453
    sget-object v0, Lqkb;->f:Lxhg;

    .line 454
    .line 455
    sget-object v1, Lood;->a:Lood;

    .line 456
    .line 457
    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 458
    .line 459
    .line 460
    move-result-object v0

    .line 461
    const/16 v1, 0x56

    .line 462
    .line 463
    invoke-interface {v0, v5, v4, v1, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 464
    .line 465
    .line 466
    move-result-object v0

    .line 467
    check-cast v0, Lxhd;

    .line 468
    .line 469
    invoke-interface {v0, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 470
    .line 471
    .line 472
    goto :goto_0

    .line 473
    :cond_10
    aget-object v2, p2, v6

    .line 474
    .line 475
    if-nez v2, :cond_11

    .line 476
    .line 477
    sget-object v0, Lqkb;->f:Lxhg;

    .line 478
    .line 479
    sget-object v1, Lood;->a:Lood;

    .line 480
    .line 481
    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 482
    .line 483
    .line 484
    move-result-object v0

    .line 485
    const/16 v1, 0x5a

    .line 486
    .line 487
    invoke-interface {v0, v5, v4, v1, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 488
    .line 489
    .line 490
    move-result-object v0

    .line 491
    check-cast v0, Lxhd;

    .line 492
    .line 493
    invoke-interface {v0, v9}, Lxhd;->t(Ljava/lang/String;)V

    .line 494
    .line 495
    .line 496
    goto :goto_0

    .line 497
    :cond_11
    iget-object v12, v0, Lqkb;->g:Lqka;

    .line 498
    .line 499
    check-cast v1, Ljava/lang/Number;

    .line 500
    .line 501
    invoke-virtual {v1}, Ljava/lang/Number;->longValue()J

    .line 502
    .line 503
    .line 504
    move-result-wide v14

    .line 505
    aget-object v0, p2, v6

    .line 506
    .line 507
    check-cast v0, Ljava/lang/Number;

    .line 508
    .line 509
    invoke-virtual {v0}, Ljava/lang/Number;->longValue()J

    .line 510
    .line 511
    .line 512
    move-result-wide v16

    .line 513
    iget-wide v0, v12, Lqka;->j:J

    .line 514
    .line 515
    cmp-long v0, v0, v10

    .line 516
    .line 517
    if-lez v0, :cond_26

    .line 518
    .line 519
    iget-wide v0, v12, Lqka;->k:J

    .line 520
    .line 521
    cmp-long v0, v0, v10

    .line 522
    .line 523
    if-lez v0, :cond_26

    .line 524
    .line 525
    sget-object v13, Lxwd;->n:Lxwd;

    .line 526
    .line 527
    invoke-virtual/range {v12 .. v17}, Lqka;->c(Lxwd;JJ)V

    .line 528
    .line 529
    .line 530
    goto/16 :goto_7

    .line 531
    .line 532
    :cond_12
    sget-object v2, Lpjs;->e:Lpjs;

    .line 533
    .line 534
    if-ne v2, v1, :cond_16

    .line 535
    .line 536
    aget-object v1, p2, v7

    .line 537
    .line 538
    if-nez v1, :cond_13

    .line 539
    .line 540
    sget-object v0, Lqkb;->f:Lxhg;

    .line 541
    .line 542
    sget-object v1, Lood;->a:Lood;

    .line 543
    .line 544
    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 545
    .line 546
    .line 547
    move-result-object v0

    .line 548
    const/16 v1, 0x61

    .line 549
    .line 550
    invoke-interface {v0, v5, v4, v1, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 551
    .line 552
    .line 553
    move-result-object v0

    .line 554
    check-cast v0, Lxhd;

    .line 555
    .line 556
    invoke-interface {v0, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 557
    .line 558
    .line 559
    goto :goto_0

    .line 560
    :cond_13
    aget-object v2, p2, v6

    .line 561
    .line 562
    if-nez v2, :cond_14

    .line 563
    .line 564
    sget-object v0, Lqkb;->f:Lxhg;

    .line 565
    .line 566
    sget-object v1, Lood;->a:Lood;

    .line 567
    .line 568
    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 569
    .line 570
    .line 571
    move-result-object v0

    .line 572
    const/16 v1, 0x65

    .line 573
    .line 574
    invoke-interface {v0, v5, v4, v1, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 575
    .line 576
    .line 577
    move-result-object v0

    .line 578
    check-cast v0, Lxhd;

    .line 579
    .line 580
    invoke-interface {v0, v9}, Lxhd;->t(Ljava/lang/String;)V

    .line 581
    .line 582
    .line 583
    :goto_0
    move v6, v7

    .line 584
    return v6

    .line 585
    :cond_14
    iget-object v12, v0, Lqkb;->g:Lqka;

    .line 586
    .line 587
    check-cast v1, Ljava/lang/Number;

    .line 588
    .line 589
    invoke-virtual {v1}, Ljava/lang/Number;->longValue()J

    .line 590
    .line 591
    .line 592
    move-result-wide v14

    .line 593
    aget-object v0, p2, v6

    .line 594
    .line 595
    check-cast v0, Ljava/lang/Number;

    .line 596
    .line 597
    invoke-virtual {v0}, Ljava/lang/Number;->longValue()J

    .line 598
    .line 599
    .line 600
    move-result-wide v16

    .line 601
    iget-wide v0, v12, Lqka;->j:J

    .line 602
    .line 603
    cmp-long v0, v0, v10

    .line 604
    .line 605
    if-lez v0, :cond_15

    .line 606
    .line 607
    iget-wide v0, v12, Lqka;->k:J

    .line 608
    .line 609
    cmp-long v0, v0, v10

    .line 610
    .line 611
    if-lez v0, :cond_15

    .line 612
    .line 613
    sget-object v13, Lxwd;->o:Lxwd;

    .line 614
    .line 615
    invoke-virtual/range {v12 .. v17}, Lqka;->c(Lxwd;JJ)V

    .line 616
    .line 617
    .line 618
    :cond_15
    move-wide/from16 v0, v16

    .line 619
    .line 620
    iget-object v2, v12, Lqka;->d:Lqhs;

    .line 621
    .line 622
    const-string v3, "IMS.startInputView-time"

    .line 623
    .line 624
    invoke-interface {v2, v3, v0, v1}, Lqhs;->e(Ljava/lang/String;J)V

    .line 625
    .line 626
    .line 627
    goto/16 :goto_7

    .line 628
    .line 629
    :cond_16
    sget-object v2, Lpjs;->l:Lpjs;

    .line 630
    .line 631
    if-ne v2, v1, :cond_27

    .line 632
    .line 633
    iget-object v0, v0, Lqkb;->g:Lqka;

    .line 634
    .line 635
    iget-boolean v1, v0, Lqka;->g:Z

    .line 636
    .line 637
    if-eqz v1, :cond_18

    .line 638
    .line 639
    iget-object v1, v0, Lqka;->h:Ljava/util/ArrayList;

    .line 640
    .line 641
    invoke-virtual {v1}, Ljava/util/ArrayList;->isEmpty()Z

    .line 642
    .line 643
    .line 644
    move-result v2

    .line 645
    if-nez v2, :cond_18

    .line 646
    .line 647
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 648
    .line 649
    .line 650
    move-result v2

    .line 651
    move v3, v7

    .line 652
    :goto_1
    if-ge v3, v2, :cond_17

    .line 653
    .line 654
    invoke-interface {v1, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 655
    .line 656
    .line 657
    move-result-object v4

    .line 658
    check-cast v4, Lxvu;

    .line 659
    .line 660
    invoke-virtual {v0, v4}, Lqka;->j(Lxvu;)V

    .line 661
    .line 662
    .line 663
    add-int/lit8 v3, v3, 0x1

    .line 664
    .line 665
    goto :goto_1

    .line 666
    :cond_17
    invoke-virtual {v1}, Ljava/util/ArrayList;->clear()V

    .line 667
    .line 668
    .line 669
    invoke-virtual {v1}, Ljava/util/ArrayList;->trimToSize()V

    .line 670
    .line 671
    .line 672
    :cond_18
    iget-wide v1, v0, Lqka;->j:J

    .line 673
    .line 674
    cmp-long v1, v1, v10

    .line 675
    .line 676
    if-lez v1, :cond_26

    .line 677
    .line 678
    iget-wide v2, v0, Lqka;->k:J

    .line 679
    .line 680
    cmp-long v1, v2, v10

    .line 681
    .line 682
    if-lez v1, :cond_26

    .line 683
    .line 684
    sget-object v1, Lxwd;->j:Lxwd;

    .line 685
    .line 686
    iget-wide v4, v0, Lqka;->e:J

    .line 687
    .line 688
    sub-long/2addr v4, v2

    .line 689
    invoke-virtual/range {v0 .. v5}, Lqka;->c(Lxwd;JJ)V

    .line 690
    .line 691
    .line 692
    iget-wide v1, v0, Lqka;->j:J

    .line 693
    .line 694
    cmp-long v1, v1, v10

    .line 695
    .line 696
    if-lez v1, :cond_26

    .line 697
    .line 698
    iget-wide v1, v0, Lqka;->k:J

    .line 699
    .line 700
    cmp-long v1, v1, v10

    .line 701
    .line 702
    if-lez v1, :cond_26

    .line 703
    .line 704
    iget-object v1, v0, Lqka;->i:Ljava/util/ArrayList;

    .line 705
    .line 706
    invoke-virtual {v1}, Ljava/util/ArrayList;->isEmpty()Z

    .line 707
    .line 708
    .line 709
    move-result v2

    .line 710
    if-nez v2, :cond_26

    .line 711
    .line 712
    iget-boolean v2, v0, Lqka;->f:Z

    .line 713
    .line 714
    const/4 v3, 0x4

    .line 715
    if-nez v2, :cond_19

    .line 716
    .line 717
    const/4 v2, 0x5

    .line 718
    move v15, v6

    .line 719
    goto :goto_3

    .line 720
    :cond_19
    iget-object v2, v0, Lqka;->a:Lqzm;

    .line 721
    .line 722
    const-string v4, "app_last_started_version_name"

    .line 723
    .line 724
    invoke-virtual {v2, v4, v10, v11}, Lcgm;->c(Ljava/lang/String;J)J

    .line 725
    .line 726
    .line 727
    move-result-wide v8

    .line 728
    cmp-long v5, v8, v10

    .line 729
    .line 730
    const-string v13, ""

    .line 731
    .line 732
    const-string v14, "app_last_started_os_version_name"

    .line 733
    .line 734
    invoke-virtual {v2, v14, v13}, Lcgm;->d(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 735
    .line 736
    .line 737
    move-result-object v13

    .line 738
    move v15, v6

    .line 739
    if-nez v5, :cond_1a

    .line 740
    .line 741
    move v5, v12

    .line 742
    goto :goto_2

    .line 743
    :cond_1a
    iget-wide v6, v0, Lqka;->b:J

    .line 744
    .line 745
    cmp-long v5, v8, v6

    .line 746
    .line 747
    if-eqz v5, :cond_1b

    .line 748
    .line 749
    const/4 v5, 0x3

    .line 750
    goto :goto_2

    .line 751
    :cond_1b
    invoke-static {v13}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 752
    .line 753
    .line 754
    move-result v5

    .line 755
    if-nez v5, :cond_1c

    .line 756
    .line 757
    iget-object v5, v0, Lqka;->c:Ljava/lang/String;

    .line 758
    .line 759
    invoke-static {v13, v5}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 760
    .line 761
    .line 762
    move-result v5

    .line 763
    if-nez v5, :cond_1c

    .line 764
    .line 765
    const/4 v5, 0x6

    .line 766
    goto :goto_2

    .line 767
    :cond_1c
    move v5, v3

    .line 768
    :goto_2
    iget-wide v6, v0, Lqka;->b:J

    .line 769
    .line 770
    cmp-long v8, v8, v6

    .line 771
    .line 772
    if-eqz v8, :cond_1d

    .line 773
    .line 774
    invoke-virtual {v2, v4, v6, v7}, Lcgm;->h(Ljava/lang/String;J)V

    .line 775
    .line 776
    .line 777
    :cond_1d
    iget-object v4, v0, Lqka;->c:Ljava/lang/String;

    .line 778
    .line 779
    invoke-static {v13, v4}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 780
    .line 781
    .line 782
    move-result v6

    .line 783
    if-nez v6, :cond_1e

    .line 784
    .line 785
    invoke-virtual {v2, v14, v4}, Lcgm;->i(Ljava/lang/String;Ljava/lang/String;)V

    .line 786
    .line 787
    .line 788
    :cond_1e
    move v2, v5

    .line 789
    :goto_3
    sget-object v4, Lxvu;->a:Lxvu;

    .line 790
    .line 791
    invoke-virtual {v4}, Laaxe;->n()Laawz;

    .line 792
    .line 793
    .line 794
    move-result-object v4

    .line 795
    iget-boolean v5, v0, Lqka;->g:Z

    .line 796
    .line 797
    invoke-virtual {v4}, Laawz;->O()V

    .line 798
    .line 799
    .line 800
    iget-object v6, v4, Laawz;->b:Laaxe;

    .line 801
    .line 802
    check-cast v6, Lxvu;

    .line 803
    .line 804
    iget v7, v6, Lxvu;->b:I

    .line 805
    .line 806
    or-int/2addr v7, v12

    .line 807
    iput v7, v6, Lxvu;->b:I

    .line 808
    .line 809
    iput-boolean v5, v6, Lxvu;->d:Z

    .line 810
    .line 811
    invoke-virtual {v4}, Laawz;->O()V

    .line 812
    .line 813
    .line 814
    iget-object v5, v4, Laawz;->b:Laaxe;

    .line 815
    .line 816
    check-cast v5, Lxvu;

    .line 817
    .line 818
    add-int/lit8 v2, v2, -0x1

    .line 819
    .line 820
    iput v2, v5, Lxvu;->c:I

    .line 821
    .line 822
    iget v2, v5, Lxvu;->b:I

    .line 823
    .line 824
    or-int/2addr v2, v15

    .line 825
    iput v2, v5, Lxvu;->b:I

    .line 826
    .line 827
    new-instance v2, Ljava/util/HashSet;

    .line 828
    .line 829
    invoke-direct {v2}, Ljava/util/HashSet;-><init>()V

    .line 830
    .line 831
    .line 832
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 833
    .line 834
    .line 835
    move-result v5

    .line 836
    move-wide v8, v10

    .line 837
    move-wide v12, v8

    .line 838
    const/4 v7, 0x0

    .line 839
    :goto_4
    if-ge v7, v5, :cond_24

    .line 840
    .line 841
    invoke-interface {v1, v7}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 842
    .line 843
    .line 844
    move-result-object v6

    .line 845
    check-cast v6, Lxwe;

    .line 846
    .line 847
    invoke-virtual {v4}, Laawz;->O()V

    .line 848
    .line 849
    .line 850
    iget-object v8, v4, Laawz;->b:Laaxe;

    .line 851
    .line 852
    check-cast v8, Lxvu;

    .line 853
    .line 854
    invoke-static {v6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 855
    .line 856
    .line 857
    iget-object v9, v8, Lxvu;->f:Laaxu;

    .line 858
    .line 859
    invoke-interface {v9}, Laaxu;->c()Z

    .line 860
    .line 861
    .line 862
    move-result v14

    .line 863
    if-nez v14, :cond_1f

    .line 864
    .line 865
    invoke-interface {v9}, Laaxu;->size()I

    .line 866
    .line 867
    .line 868
    move-result v14

    .line 869
    shl-int/2addr v14, v15

    .line 870
    invoke-interface {v9, v14}, Laaxu;->e(I)Laaxu;

    .line 871
    .line 872
    .line 873
    move-result-object v9

    .line 874
    iput-object v9, v8, Lxvu;->f:Laaxu;

    .line 875
    .line 876
    :cond_1f
    iget-object v8, v8, Lxvu;->f:Laaxu;

    .line 877
    .line 878
    invoke-interface {v8, v6}, Laaxu;->add(Ljava/lang/Object;)Z

    .line 879
    .line 880
    .line 881
    iget v8, v6, Lxwe;->c:I

    .line 882
    .line 883
    invoke-static {v8}, Lxwd;->b(I)Lxwd;

    .line 884
    .line 885
    .line 886
    move-result-object v8

    .line 887
    if-nez v8, :cond_20

    .line 888
    .line 889
    sget-object v8, Lxwd;->a:Lxwd;

    .line 890
    .line 891
    :cond_20
    sget-object v9, Lxwd;->o:Lxwd;

    .line 892
    .line 893
    if-ne v8, v9, :cond_21

    .line 894
    .line 895
    iget v8, v6, Lxwe;->f:I

    .line 896
    .line 897
    goto :goto_5

    .line 898
    :cond_21
    invoke-interface {v2, v8}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 899
    .line 900
    .line 901
    move-result v8

    .line 902
    if-eqz v8, :cond_22

    .line 903
    .line 904
    iget v8, v6, Lxwe;->f:I

    .line 905
    .line 906
    :goto_5
    int-to-long v8, v8

    .line 907
    add-long/2addr v10, v8

    .line 908
    :cond_22
    iget v8, v6, Lxwe;->g:I

    .line 909
    .line 910
    int-to-long v8, v8

    .line 911
    const-wide/16 v16, 0x32

    .line 912
    .line 913
    cmp-long v8, v8, v16

    .line 914
    .line 915
    if-lez v8, :cond_23

    .line 916
    .line 917
    iget v8, v6, Lxwe;->e:I

    .line 918
    .line 919
    int-to-long v8, v8

    .line 920
    iget v12, v6, Lxwe;->f:I

    .line 921
    .line 922
    int-to-long v12, v12

    .line 923
    sub-long/2addr v8, v12

    .line 924
    move-wide v12, v8

    .line 925
    :cond_23
    iget v6, v6, Lxwe;->e:I

    .line 926
    .line 927
    int-to-long v8, v6

    .line 928
    add-int/lit8 v7, v7, 0x1

    .line 929
    .line 930
    goto :goto_4

    .line 931
    :cond_24
    long-to-int v1, v10

    .line 932
    invoke-virtual {v4}, Laawz;->O()V

    .line 933
    .line 934
    .line 935
    iget-object v2, v4, Laawz;->b:Laaxe;

    .line 936
    .line 937
    check-cast v2, Lxvu;

    .line 938
    .line 939
    iget v5, v2, Lxvu;->b:I

    .line 940
    .line 941
    or-int/2addr v5, v3

    .line 942
    iput v5, v2, Lxvu;->b:I

    .line 943
    .line 944
    iput v1, v2, Lxvu;->e:I

    .line 945
    .line 946
    sub-long/2addr v8, v12

    .line 947
    invoke-virtual {v4}, Laawz;->O()V

    .line 948
    .line 949
    .line 950
    iget-object v1, v4, Laawz;->b:Laaxe;

    .line 951
    .line 952
    check-cast v1, Lxvu;

    .line 953
    .line 954
    iget v2, v1, Lxvu;->b:I

    .line 955
    .line 956
    or-int/lit8 v2, v2, 0x8

    .line 957
    .line 958
    iput v2, v1, Lxvu;->b:I

    .line 959
    .line 960
    long-to-int v2, v8

    .line 961
    iput v2, v1, Lxvu;->g:I

    .line 962
    .line 963
    invoke-virtual {v4}, Laawz;->J()Laaxe;

    .line 964
    .line 965
    .line 966
    move-result-object v1

    .line 967
    check-cast v1, Lxvu;

    .line 968
    .line 969
    iget-boolean v2, v0, Lqka;->g:Z

    .line 970
    .line 971
    if-nez v2, :cond_25

    .line 972
    .line 973
    iget-object v2, v0, Lqka;->h:Ljava/util/ArrayList;

    .line 974
    .line 975
    invoke-virtual {v2, v1}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 976
    .line 977
    .line 978
    goto :goto_6

    .line 979
    :cond_25
    invoke-virtual {v0, v1}, Lqka;->j(Lxvu;)V

    .line 980
    .line 981
    .line 982
    :goto_6
    invoke-virtual {v0}, Lqka;->d()V

    .line 983
    .line 984
    .line 985
    goto :goto_8

    .line 986
    :cond_26
    :goto_7
    move v15, v6

    .line 987
    :goto_8
    move v6, v15

    .line 988
    goto :goto_9

    .line 989
    :cond_27
    sget-object v0, Lqkb;->f:Lxhg;

    .line 990
    .line 991
    sget-object v2, Lood;->a:Lood;

    .line 992
    .line 993
    invoke-virtual {v0, v2}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 994
    .line 995
    .line 996
    move-result-object v0

    .line 997
    const/16 v2, 0x6e

    .line 998
    .line 999
    invoke-interface {v0, v5, v4, v2, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1000
    .line 1001
    .line 1002
    move-result-object v0

    .line 1003
    check-cast v0, Lxhd;

    .line 1004
    .line 1005
    const-string v2, "unhandled metricsType: %s"

    .line 1006
    .line 1007
    invoke-interface {v0, v2, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 1008
    .line 1009
    .line 1010
    const/4 v6, 0x0

    .line 1011
    :goto_9
    return v6
.end method
