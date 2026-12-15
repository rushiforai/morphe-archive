.class public final Limd;
.super Lqhj;
.source "PG"


# static fields
.field public static final a:[Lqic;

.field private static final f:Lxhg;


# instance fields
.field private final g:Limc;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    const/16 v0, 0xc

    .line 2
    .line 3
    new-array v0, v0, [Lqic;

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    sget-object v2, Lime;->a:Lime;

    .line 7
    .line 8
    aput-object v2, v0, v1

    .line 9
    .line 10
    const/4 v1, 0x1

    .line 11
    sget-object v2, Lime;->b:Lime;

    .line 12
    .line 13
    aput-object v2, v0, v1

    .line 14
    .line 15
    const/4 v1, 0x2

    .line 16
    sget-object v2, Lime;->c:Lime;

    .line 17
    .line 18
    aput-object v2, v0, v1

    .line 19
    .line 20
    const/4 v1, 0x3

    .line 21
    sget-object v2, Lime;->i:Lime;

    .line 22
    .line 23
    aput-object v2, v0, v1

    .line 24
    .line 25
    const/4 v1, 0x4

    .line 26
    sget-object v2, Lime;->k:Lime;

    .line 27
    .line 28
    aput-object v2, v0, v1

    .line 29
    .line 30
    const/4 v1, 0x5

    .line 31
    sget-object v2, Lime;->l:Lime;

    .line 32
    .line 33
    aput-object v2, v0, v1

    .line 34
    .line 35
    const/4 v1, 0x6

    .line 36
    sget-object v2, Lime;->j:Lime;

    .line 37
    .line 38
    aput-object v2, v0, v1

    .line 39
    .line 40
    const/4 v1, 0x7

    .line 41
    sget-object v2, Lime;->h:Lime;

    .line 42
    .line 43
    aput-object v2, v0, v1

    .line 44
    .line 45
    const/16 v1, 0x8

    .line 46
    .line 47
    sget-object v2, Lime;->g:Lime;

    .line 48
    .line 49
    aput-object v2, v0, v1

    .line 50
    .line 51
    const/16 v1, 0x9

    .line 52
    .line 53
    sget-object v2, Lime;->e:Lime;

    .line 54
    .line 55
    aput-object v2, v0, v1

    .line 56
    .line 57
    const/16 v1, 0xa

    .line 58
    .line 59
    sget-object v2, Lime;->f:Lime;

    .line 60
    .line 61
    aput-object v2, v0, v1

    .line 62
    .line 63
    const/16 v1, 0xb

    .line 64
    .line 65
    sget-object v2, Lime;->d:Lime;

    .line 66
    .line 67
    aput-object v2, v0, v1

    .line 68
    .line 69
    sput-object v0, Limd;->a:[Lqic;

    .line 70
    .line 71
    const-string v0, "com/google/android/apps/inputmethod/libs/mozc/metrics/MozcClearcutMetricsProcessorHelper"

    .line 72
    .line 73
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 74
    .line 75
    .line 76
    move-result-object v0

    .line 77
    sput-object v0, Limd;->f:Lxhg;

    .line 78
    .line 79
    return-void
.end method

.method public constructor <init>(Limc;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Lqhj;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Limd;->g:Limc;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a()[Lqic;
    .locals 0

    .line 1
    sget-object p0, Limd;->a:[Lqic;

    .line 2
    .line 3
    return-object p0
.end method

.method protected final b(Lqic;[Ljava/lang/Object;)Z
    .locals 34

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    const-string v2, "MozcClearcutMetricsProcessorHelper.java"

    .line 6
    .line 7
    sget-object v3, Lime;->a:Lime;

    .line 8
    .line 9
    const/16 v11, 0x8

    .line 10
    .line 11
    const/4 v12, 0x5

    .line 12
    const/16 v14, 0x20

    .line 13
    .line 14
    const/4 v15, 0x4

    .line 15
    const/high16 v16, 0x8000000

    .line 16
    .line 17
    const/4 v6, 0x3

    .line 18
    const/high16 v17, 0x800000

    .line 19
    .line 20
    const/4 v7, 0x2

    .line 21
    const/high16 v18, -0x80000000

    .line 22
    .line 23
    const/4 v8, 0x0

    .line 24
    const/16 v19, 0x6

    .line 25
    .line 26
    const/4 v9, 0x1

    .line 27
    if-ne v3, v1, :cond_27

    .line 28
    .line 29
    aget-object v1, p2, v6

    .line 30
    .line 31
    if-nez v1, :cond_0

    .line 32
    .line 33
    sget-object v0, Limd;->f:Lxhg;

    .line 34
    .line 35
    sget-object v1, Lood;->a:Lood;

    .line 36
    .line 37
    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 38
    .line 39
    .line 40
    move-result-object v0

    .line 41
    const-string v1, "com/google/android/apps/inputmethod/libs/mozc/metrics/MozcClearcutMetricsProcessorHelper"

    .line 42
    .line 43
    const-string v3, "doProcessMetrics"

    .line 44
    .line 45
    invoke-interface {v0, v1, v3, v14, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 46
    .line 47
    .line 48
    move-result-object v0

    .line 49
    check-cast v0, Lxhd;

    .line 50
    .line 51
    const-string v1, "the 3th argument is null!"

    .line 52
    .line 53
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 54
    .line 55
    .line 56
    return v8

    .line 57
    :cond_0
    aget-object v3, p2, v19

    .line 58
    .line 59
    if-nez v3, :cond_1

    .line 60
    .line 61
    sget-object v0, Limd;->f:Lxhg;

    .line 62
    .line 63
    sget-object v1, Lood;->a:Lood;

    .line 64
    .line 65
    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 66
    .line 67
    .line 68
    move-result-object v0

    .line 69
    const-string v1, "com/google/android/apps/inputmethod/libs/mozc/metrics/MozcClearcutMetricsProcessorHelper"

    .line 70
    .line 71
    const-string v3, "doProcessMetrics"

    .line 72
    .line 73
    const/16 v4, 0x24

    .line 74
    .line 75
    invoke-interface {v0, v1, v3, v4, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 76
    .line 77
    .line 78
    move-result-object v0

    .line 79
    check-cast v0, Lxhd;

    .line 80
    .line 81
    const-string v1, "the 6th argument is null!"

    .line 82
    .line 83
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 84
    .line 85
    .line 86
    return v8

    .line 87
    :cond_1
    const/4 v3, 0x7

    .line 88
    aget-object v20, p2, v3

    .line 89
    .line 90
    if-nez v20, :cond_2

    .line 91
    .line 92
    sget-object v0, Limd;->f:Lxhg;

    .line 93
    .line 94
    sget-object v1, Lood;->a:Lood;

    .line 95
    .line 96
    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 97
    .line 98
    .line 99
    move-result-object v0

    .line 100
    const-string v1, "com/google/android/apps/inputmethod/libs/mozc/metrics/MozcClearcutMetricsProcessorHelper"

    .line 101
    .line 102
    const-string v3, "doProcessMetrics"

    .line 103
    .line 104
    const/16 v4, 0x28

    .line 105
    .line 106
    invoke-interface {v0, v1, v3, v4, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 107
    .line 108
    .line 109
    move-result-object v0

    .line 110
    check-cast v0, Lxhd;

    .line 111
    .line 112
    const-string v1, "the 7th argument is null!"

    .line 113
    .line 114
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 115
    .line 116
    .line 117
    return v8

    .line 118
    :cond_2
    aget-object v20, p2, v11

    .line 119
    .line 120
    if-nez v20, :cond_3

    .line 121
    .line 122
    sget-object v0, Limd;->f:Lxhg;

    .line 123
    .line 124
    sget-object v1, Lood;->a:Lood;

    .line 125
    .line 126
    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 127
    .line 128
    .line 129
    move-result-object v0

    .line 130
    const-string v1, "com/google/android/apps/inputmethod/libs/mozc/metrics/MozcClearcutMetricsProcessorHelper"

    .line 131
    .line 132
    const-string v3, "doProcessMetrics"

    .line 133
    .line 134
    const/16 v4, 0x2c

    .line 135
    .line 136
    invoke-interface {v0, v1, v3, v4, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 137
    .line 138
    .line 139
    move-result-object v0

    .line 140
    check-cast v0, Lxhd;

    .line 141
    .line 142
    const-string v1, "the 8th argument is null!"

    .line 143
    .line 144
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 145
    .line 146
    .line 147
    return v8

    .line 148
    :cond_3
    iget-object v2, v0, Limd;->g:Limc;

    .line 149
    .line 150
    aget-object v0, p2, v8

    .line 151
    .line 152
    check-cast v0, Limb;

    .line 153
    .line 154
    aget-object v20, p2, v9

    .line 155
    .line 156
    const/high16 v21, 0x4000000

    .line 157
    .line 158
    move-object/from16 v10, v20

    .line 159
    .line 160
    check-cast v10, Ljava/lang/String;

    .line 161
    .line 162
    aget-object v20, p2, v7

    .line 163
    .line 164
    move/from16 v22, v11

    .line 165
    .line 166
    move-object/from16 v11, v20

    .line 167
    .line 168
    check-cast v11, Lmkk;

    .line 169
    .line 170
    check-cast v1, Ljava/lang/Number;

    .line 171
    .line 172
    invoke-virtual {v1}, Ljava/lang/Number;->intValue()I

    .line 173
    .line 174
    .line 175
    move-result v1

    .line 176
    aget-object v20, p2, v15

    .line 177
    .line 178
    check-cast v20, Ljava/lang/String;

    .line 179
    .line 180
    aget-object v23, p2, v12

    .line 181
    .line 182
    check-cast v23, Ljava/lang/String;

    .line 183
    .line 184
    aget-object v19, p2, v19

    .line 185
    .line 186
    check-cast v19, Ljava/lang/Boolean;

    .line 187
    .line 188
    move/from16 v24, v12

    .line 189
    .line 190
    invoke-virtual/range {v19 .. v19}, Ljava/lang/Boolean;->booleanValue()Z

    .line 191
    .line 192
    .line 193
    move-result v12

    .line 194
    aget-object v19, p2, v3

    .line 195
    .line 196
    check-cast v19, Ljava/lang/Boolean;

    .line 197
    .line 198
    move/from16 v25, v14

    .line 199
    .line 200
    invoke-virtual/range {v19 .. v19}, Ljava/lang/Boolean;->booleanValue()Z

    .line 201
    .line 202
    .line 203
    move-result v14

    .line 204
    aget-object v19, p2, v22

    .line 205
    .line 206
    check-cast v19, Ljava/lang/Number;

    .line 207
    .line 208
    const-wide/16 v26, 0x0

    .line 209
    .line 210
    invoke-virtual/range {v19 .. v19}, Ljava/lang/Number;->longValue()J

    .line 211
    .line 212
    .line 213
    move-result-wide v4

    .line 214
    const/16 v19, 0x9

    .line 215
    .line 216
    aget-object v19, p2, v19

    .line 217
    .line 218
    const/16 v28, -0x1

    .line 219
    .line 220
    move-object/from16 v13, v19

    .line 221
    .line 222
    check-cast v13, Lwyx;

    .line 223
    .line 224
    const/16 v19, 0xa

    .line 225
    .line 226
    aget-object v19, p2, v19

    .line 227
    .line 228
    move-object/from16 v3, v19

    .line 229
    .line 230
    check-cast v3, Lxwg;

    .line 231
    .line 232
    invoke-static {v10}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 233
    .line 234
    .line 235
    move-result v19

    .line 236
    move/from16 v29, v7

    .line 237
    .line 238
    const-string v7, "MozcClearcutMetricsProcessor.java"

    .line 239
    .line 240
    if-eqz v19, :cond_4

    .line 241
    .line 242
    sget-object v0, Limc;->a:Lxhg;

    .line 243
    .line 244
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 245
    .line 246
    .line 247
    move-result-object v0

    .line 248
    check-cast v0, Lxhd;

    .line 249
    .line 250
    const-string v1, "com/google/android/apps/inputmethod/libs/mozc/metrics/MozcClearcutMetricsProcessor"

    .line 251
    .line 252
    const-string v2, "processCommitSuggestion"

    .line 253
    .line 254
    const/16 v3, 0xf3

    .line 255
    .line 256
    invoke-interface {v0, v1, v2, v3, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 257
    .line 258
    .line 259
    move-result-object v0

    .line 260
    check-cast v0, Lxhd;

    .line 261
    .line 262
    const-string v1, "COMMIT_SUGGESTION: committedText is empty."

    .line 263
    .line 264
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 265
    .line 266
    .line 267
    goto/16 :goto_b

    .line 268
    .line 269
    :cond_4
    move/from16 v30, v9

    .line 270
    .line 271
    if-eqz v11, :cond_5

    .line 272
    .line 273
    iget-object v9, v11, Lmkk;->d:Laaxu;

    .line 274
    .line 275
    invoke-interface {v9}, Laaxu;->size()I

    .line 276
    .line 277
    .line 278
    move-result v9

    .line 279
    if-eqz v9, :cond_5

    .line 280
    .line 281
    if-ltz v1, :cond_5

    .line 282
    .line 283
    iget-object v9, v11, Lmkk;->d:Laaxu;

    .line 284
    .line 285
    invoke-interface {v9}, Laaxu;->size()I

    .line 286
    .line 287
    .line 288
    move-result v9

    .line 289
    if-ge v1, v9, :cond_5

    .line 290
    .line 291
    iget-object v7, v11, Lmkk;->d:Laaxu;

    .line 292
    .line 293
    invoke-interface {v7, v1}, Laaxu;->get(I)Ljava/lang/Object;

    .line 294
    .line 295
    .line 296
    move-result-object v7

    .line 297
    check-cast v7, Lmkn;

    .line 298
    .line 299
    goto :goto_0

    .line 300
    :cond_5
    sget-object v9, Limc;->a:Lxhg;

    .line 301
    .line 302
    invoke-virtual {v9}, Lxgw;->d()Lxhu;

    .line 303
    .line 304
    .line 305
    move-result-object v9

    .line 306
    check-cast v9, Lxhd;

    .line 307
    .line 308
    const-string v15, "com/google/android/apps/inputmethod/libs/mozc/metrics/MozcClearcutMetricsProcessor"

    .line 309
    .line 310
    const-string v6, "processCommitSuggestion"

    .line 311
    .line 312
    const/16 v8, 0xfd

    .line 313
    .line 314
    invoke-interface {v9, v15, v6, v8, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 315
    .line 316
    .line 317
    move-result-object v6

    .line 318
    check-cast v6, Lxhd;

    .line 319
    .line 320
    const-string v7, "Candidates information is incomplete or inconsistent."

    .line 321
    .line 322
    invoke-interface {v6, v7}, Lxhd;->t(Ljava/lang/String;)V

    .line 323
    .line 324
    .line 325
    const/4 v7, 0x0

    .line 326
    :goto_0
    sget-object v6, Lxwu;->a:Lxwu;

    .line 327
    .line 328
    invoke-virtual {v6}, Laaxe;->n()Laawz;

    .line 329
    .line 330
    .line 331
    move-result-object v6

    .line 332
    invoke-static {}, Limc;->l()J

    .line 333
    .line 334
    .line 335
    move-result-wide v8

    .line 336
    invoke-virtual {v6}, Laawz;->O()V

    .line 337
    .line 338
    .line 339
    iget-object v15, v6, Laawz;->b:Laaxe;

    .line 340
    .line 341
    check-cast v15, Lxwu;

    .line 342
    .line 343
    move-object/from16 p0, v10

    .line 344
    .line 345
    iget v10, v15, Lxwu;->b:I

    .line 346
    .line 347
    or-int v10, v10, v18

    .line 348
    .line 349
    iput v10, v15, Lxwu;->b:I

    .line 350
    .line 351
    iput-wide v8, v15, Lxwu;->A:J

    .line 352
    .line 353
    invoke-static/range {v20 .. v20}, Limc;->c(Ljava/lang/String;)I

    .line 354
    .line 355
    .line 356
    move-result v8

    .line 357
    invoke-static/range {v23 .. v23}, Limc;->c(Ljava/lang/String;)I

    .line 358
    .line 359
    .line 360
    move-result v9

    .line 361
    sub-int/2addr v8, v9

    .line 362
    const/4 v9, 0x0

    .line 363
    invoke-static {v9, v8}, Ljava/lang/Math;->max(II)I

    .line 364
    .line 365
    .line 366
    move-result v8

    .line 367
    invoke-virtual {v6}, Laawz;->O()V

    .line 368
    .line 369
    .line 370
    iget-object v9, v6, Laawz;->b:Laaxe;

    .line 371
    .line 372
    check-cast v9, Lxwu;

    .line 373
    .line 374
    iget v10, v9, Lxwu;->b:I

    .line 375
    .line 376
    or-int/lit8 v10, v10, 0x1

    .line 377
    .line 378
    iput v10, v9, Lxwu;->b:I

    .line 379
    .line 380
    iput v8, v9, Lxwu;->d:I

    .line 381
    .line 382
    invoke-static/range {p0 .. p0}, Limc;->c(Ljava/lang/String;)I

    .line 383
    .line 384
    .line 385
    move-result v8

    .line 386
    invoke-virtual {v6}, Laawz;->O()V

    .line 387
    .line 388
    .line 389
    iget-object v9, v6, Laawz;->b:Laaxe;

    .line 390
    .line 391
    check-cast v9, Lxwu;

    .line 392
    .line 393
    iget v10, v9, Lxwu;->b:I

    .line 394
    .line 395
    or-int/lit8 v10, v10, 0x2

    .line 396
    .line 397
    iput v10, v9, Lxwu;->b:I

    .line 398
    .line 399
    iput v8, v9, Lxwu;->e:I

    .line 400
    .line 401
    invoke-static {v7, v1}, Limc;->d(Lmkn;I)Lxpk;

    .line 402
    .line 403
    .line 404
    move-result-object v8

    .line 405
    if-eqz v8, :cond_6

    .line 406
    .line 407
    invoke-virtual {v6}, Laawz;->O()V

    .line 408
    .line 409
    .line 410
    iget-object v9, v6, Laawz;->b:Laaxe;

    .line 411
    .line 412
    check-cast v9, Lxwu;

    .line 413
    .line 414
    invoke-static {v8}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 415
    .line 416
    .line 417
    iput-object v8, v9, Lxwu;->g:Lxpk;

    .line 418
    .line 419
    iget v10, v9, Lxwu;->b:I

    .line 420
    .line 421
    or-int/lit8 v10, v10, 0x20

    .line 422
    .line 423
    iput v10, v9, Lxwu;->b:I

    .line 424
    .line 425
    :cond_6
    sget-object v9, Lpag;->a:Lomh;

    .line 426
    .line 427
    invoke-interface {v9}, Lomh;->g()Ljava/lang/Object;

    .line 428
    .line 429
    .line 430
    move-result-object v9

    .line 431
    check-cast v9, Ljava/lang/Long;

    .line 432
    .line 433
    invoke-virtual {v9}, Ljava/lang/Long;->intValue()I

    .line 434
    .line 435
    .line 436
    move-result v9

    .line 437
    iget-object v10, v6, Laawz;->b:Laaxe;

    .line 438
    .line 439
    check-cast v10, Lxwu;

    .line 440
    .line 441
    iget v10, v10, Lxwu;->b:I

    .line 442
    .line 443
    and-int/lit8 v10, v10, 0x20

    .line 444
    .line 445
    if-eqz v10, :cond_7

    .line 446
    .line 447
    add-int/lit8 v9, v9, -0x1

    .line 448
    .line 449
    :cond_7
    invoke-static {v11, v1, v9}, Limc;->e(Lmkk;II)Ljava/util/List;

    .line 450
    .line 451
    .line 452
    move-result-object v9

    .line 453
    invoke-virtual {v6, v9}, Laawz;->bv(Ljava/lang/Iterable;)V

    .line 454
    .line 455
    .line 456
    invoke-virtual {v6}, Laawz;->O()V

    .line 457
    .line 458
    .line 459
    iget-object v9, v6, Laawz;->b:Laaxe;

    .line 460
    .line 461
    check-cast v9, Lxwu;

    .line 462
    .line 463
    iget v10, v9, Lxwu;->b:I

    .line 464
    .line 465
    or-int/lit16 v10, v10, 0x200

    .line 466
    .line 467
    iput v10, v9, Lxwu;->b:I

    .line 468
    .line 469
    iput-boolean v12, v9, Lxwu;->i:Z

    .line 470
    .line 471
    invoke-virtual {v6}, Laawz;->O()V

    .line 472
    .line 473
    .line 474
    iget-object v9, v6, Laawz;->b:Laaxe;

    .line 475
    .line 476
    check-cast v9, Lxwu;

    .line 477
    .line 478
    iget v10, v9, Lxwu;->b:I

    .line 479
    .line 480
    const/high16 v15, 0x80000

    .line 481
    .line 482
    or-int/2addr v10, v15

    .line 483
    iput v10, v9, Lxwu;->b:I

    .line 484
    .line 485
    iput-boolean v14, v9, Lxwu;->r:Z

    .line 486
    .line 487
    invoke-static/range {v20 .. v20}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 488
    .line 489
    .line 490
    move-result v9

    .line 491
    if-eqz v9, :cond_8

    .line 492
    .line 493
    const/4 v9, 0x4

    .line 494
    goto :goto_2

    .line 495
    :cond_8
    if-eqz v7, :cond_a

    .line 496
    .line 497
    new-instance v9, Laaxn;

    .line 498
    .line 499
    iget-object v10, v7, Lmkn;->i:Laaxl;

    .line 500
    .line 501
    sget-object v14, Lmkn;->a:Laaxm;

    .line 502
    .line 503
    invoke-direct {v9, v10, v14}, Laaxn;-><init>(Laaxl;Laaxm;)V

    .line 504
    .line 505
    .line 506
    invoke-interface {v9}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 507
    .line 508
    .line 509
    move-result-object v9

    .line 510
    :goto_1
    invoke-interface {v9}, Ljava/util/Iterator;->hasNext()Z

    .line 511
    .line 512
    .line 513
    move-result v10

    .line 514
    if-eqz v10, :cond_a

    .line 515
    .line 516
    invoke-interface {v9}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 517
    .line 518
    .line 519
    move-result-object v10

    .line 520
    check-cast v10, Lmkj;

    .line 521
    .line 522
    invoke-virtual {v10}, Lmkj;->ordinal()I

    .line 523
    .line 524
    .line 525
    move-result v10

    .line 526
    const/4 v14, 0x3

    .line 527
    if-eq v10, v14, :cond_9

    .line 528
    .line 529
    const/4 v14, 0x4

    .line 530
    if-eq v10, v14, :cond_9

    .line 531
    .line 532
    goto :goto_1

    .line 533
    :cond_9
    move/from16 v9, v24

    .line 534
    .line 535
    goto :goto_2

    .line 536
    :cond_a
    const/4 v9, 0x3

    .line 537
    :goto_2
    invoke-virtual {v6}, Laawz;->O()V

    .line 538
    .line 539
    .line 540
    iget-object v10, v6, Laawz;->b:Laaxe;

    .line 541
    .line 542
    check-cast v10, Lxwu;

    .line 543
    .line 544
    iget v14, v10, Lxwu;->b:I

    .line 545
    .line 546
    or-int v14, v14, v17

    .line 547
    .line 548
    iput v14, v10, Lxwu;->b:I

    .line 549
    .line 550
    iput v9, v10, Lxwu;->u:I

    .line 551
    .line 552
    sget-object v9, Limb;->b:Limb;

    .line 553
    .line 554
    if-ne v0, v9, :cond_b

    .line 555
    .line 556
    invoke-virtual {v6}, Laawz;->O()V

    .line 557
    .line 558
    .line 559
    iget-object v0, v6, Laawz;->b:Laaxe;

    .line 560
    .line 561
    check-cast v0, Lxwu;

    .line 562
    .line 563
    iget v9, v0, Lxwu;->c:I

    .line 564
    .line 565
    or-int/lit16 v9, v9, 0x100

    .line 566
    .line 567
    iput v9, v0, Lxwu;->c:I

    .line 568
    .line 569
    move/from16 v9, v30

    .line 570
    .line 571
    iput-boolean v9, v0, Lxwu;->C:Z

    .line 572
    .line 573
    :cond_b
    cmp-long v0, v4, v26

    .line 574
    .line 575
    if-lez v0, :cond_c

    .line 576
    .line 577
    invoke-virtual {v6}, Laawz;->O()V

    .line 578
    .line 579
    .line 580
    iget-object v0, v6, Laawz;->b:Laaxe;

    .line 581
    .line 582
    check-cast v0, Lxwu;

    .line 583
    .line 584
    iget v9, v0, Lxwu;->b:I

    .line 585
    .line 586
    const/high16 v10, 0x20000000

    .line 587
    .line 588
    or-int/2addr v9, v10

    .line 589
    iput v9, v0, Lxwu;->b:I

    .line 590
    .line 591
    long-to-int v4, v4

    .line 592
    iput v4, v0, Lxwu;->z:I

    .line 593
    .line 594
    :cond_c
    if-eqz v3, :cond_d

    .line 595
    .line 596
    invoke-virtual {v6}, Laawz;->O()V

    .line 597
    .line 598
    .line 599
    iget-object v0, v6, Laawz;->b:Laaxe;

    .line 600
    .line 601
    check-cast v0, Lxwu;

    .line 602
    .line 603
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 604
    .line 605
    .line 606
    iput-object v3, v0, Lxwu;->x:Lxwg;

    .line 607
    .line 608
    iget v3, v0, Lxwu;->b:I

    .line 609
    .line 610
    or-int v3, v3, v16

    .line 611
    .line 612
    iput v3, v0, Lxwu;->b:I

    .line 613
    .line 614
    :cond_d
    sget-object v0, Lxsn;->a:Lxsn;

    .line 615
    .line 616
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 617
    .line 618
    .line 619
    move-result-object v0

    .line 620
    invoke-virtual {v0}, Laawz;->O()V

    .line 621
    .line 622
    .line 623
    iget-object v3, v0, Laawz;->b:Laaxe;

    .line 624
    .line 625
    check-cast v3, Lxsn;

    .line 626
    .line 627
    iget v4, v3, Lxsn;->b:I

    .line 628
    .line 629
    const/16 v30, 0x1

    .line 630
    .line 631
    or-int/lit8 v4, v4, 0x1

    .line 632
    .line 633
    iput v4, v3, Lxsn;->b:I

    .line 634
    .line 635
    iput v1, v3, Lxsn;->c:I

    .line 636
    .line 637
    invoke-virtual {v0}, Laawz;->O()V

    .line 638
    .line 639
    .line 640
    iget-object v3, v0, Laawz;->b:Laaxe;

    .line 641
    .line 642
    check-cast v3, Lxsn;

    .line 643
    .line 644
    iget v4, v3, Lxsn;->b:I

    .line 645
    .line 646
    or-int/lit8 v4, v4, 0x2

    .line 647
    .line 648
    iput v4, v3, Lxsn;->b:I

    .line 649
    .line 650
    iput v1, v3, Lxsn;->d:I

    .line 651
    .line 652
    iget-object v3, v6, Laawz;->b:Laaxe;

    .line 653
    .line 654
    check-cast v3, Lxwu;

    .line 655
    .line 656
    iget v3, v3, Lxwu;->d:I

    .line 657
    .line 658
    invoke-virtual {v0}, Laawz;->O()V

    .line 659
    .line 660
    .line 661
    iget-object v4, v0, Laawz;->b:Laaxe;

    .line 662
    .line 663
    check-cast v4, Lxsn;

    .line 664
    .line 665
    iget v5, v4, Lxsn;->b:I

    .line 666
    .line 667
    const/16 v31, 0x4

    .line 668
    .line 669
    or-int/lit8 v5, v5, 0x4

    .line 670
    .line 671
    iput v5, v4, Lxsn;->b:I

    .line 672
    .line 673
    iput v3, v4, Lxsn;->e:I

    .line 674
    .line 675
    iget-object v3, v6, Laawz;->b:Laaxe;

    .line 676
    .line 677
    check-cast v3, Lxwu;

    .line 678
    .line 679
    iget v3, v3, Lxwu;->e:I

    .line 680
    .line 681
    invoke-virtual {v0}, Laawz;->O()V

    .line 682
    .line 683
    .line 684
    iget-object v4, v0, Laawz;->b:Laaxe;

    .line 685
    .line 686
    check-cast v4, Lxsn;

    .line 687
    .line 688
    iget v5, v4, Lxsn;->b:I

    .line 689
    .line 690
    or-int/lit8 v5, v5, 0x8

    .line 691
    .line 692
    iput v5, v4, Lxsn;->b:I

    .line 693
    .line 694
    iput v3, v4, Lxsn;->f:I

    .line 695
    .line 696
    iget-object v3, v6, Laawz;->b:Laaxe;

    .line 697
    .line 698
    check-cast v3, Lxwu;

    .line 699
    .line 700
    iget-object v3, v3, Lxwu;->h:Laaxu;

    .line 701
    .line 702
    invoke-static {v3}, Lj$/util/DesugarCollections;->unmodifiableList(Ljava/util/List;)Ljava/util/List;

    .line 703
    .line 704
    .line 705
    move-result-object v3

    .line 706
    invoke-virtual {v0, v3}, Laawz;->bq(Ljava/lang/Iterable;)V

    .line 707
    .line 708
    .line 709
    invoke-virtual {v0}, Laawz;->O()V

    .line 710
    .line 711
    .line 712
    iget-object v3, v0, Laawz;->b:Laaxe;

    .line 713
    .line 714
    check-cast v3, Lxsn;

    .line 715
    .line 716
    iget v4, v3, Lxsn;->b:I

    .line 717
    .line 718
    or-int/lit16 v4, v4, 0x200

    .line 719
    .line 720
    iput v4, v3, Lxsn;->b:I

    .line 721
    .line 722
    iput-boolean v12, v3, Lxsn;->j:Z

    .line 723
    .line 724
    iget-object v3, v6, Laawz;->b:Laaxe;

    .line 725
    .line 726
    check-cast v3, Lxwu;

    .line 727
    .line 728
    iget v4, v3, Lxwu;->b:I

    .line 729
    .line 730
    and-int/lit8 v4, v4, 0x20

    .line 731
    .line 732
    if-eqz v4, :cond_f

    .line 733
    .line 734
    iget-object v3, v3, Lxwu;->g:Lxpk;

    .line 735
    .line 736
    if-nez v3, :cond_e

    .line 737
    .line 738
    sget-object v3, Lxpk;->a:Lxpk;

    .line 739
    .line 740
    :cond_e
    invoke-virtual {v0}, Laawz;->O()V

    .line 741
    .line 742
    .line 743
    iget-object v4, v0, Laawz;->b:Laaxe;

    .line 744
    .line 745
    check-cast v4, Lxsn;

    .line 746
    .line 747
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 748
    .line 749
    .line 750
    iput-object v3, v4, Lxsn;->g:Lxpk;

    .line 751
    .line 752
    iget v3, v4, Lxsn;->b:I

    .line 753
    .line 754
    or-int/lit8 v3, v3, 0x40

    .line 755
    .line 756
    iput v3, v4, Lxsn;->b:I

    .line 757
    .line 758
    :cond_f
    sget-object v3, Lxwv;->a:Lxwv;

    .line 759
    .line 760
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    .line 761
    .line 762
    .line 763
    move-result-object v3

    .line 764
    invoke-virtual {v3}, Laawz;->O()V

    .line 765
    .line 766
    .line 767
    iget-object v4, v3, Laawz;->b:Laaxe;

    .line 768
    .line 769
    check-cast v4, Lxwv;

    .line 770
    .line 771
    const-string v5, "ja_JP"

    .line 772
    .line 773
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 774
    .line 775
    .line 776
    iget v9, v4, Lxwv;->b:I

    .line 777
    .line 778
    const/16 v30, 0x1

    .line 779
    .line 780
    or-int/lit8 v9, v9, 0x1

    .line 781
    .line 782
    iput v9, v4, Lxwv;->b:I

    .line 783
    .line 784
    iput-object v5, v4, Lxwv;->c:Ljava/lang/String;

    .line 785
    .line 786
    sget-object v4, Lxqz;->a:Lxqz;

    .line 787
    .line 788
    invoke-virtual {v4}, Laaxe;->n()Laawz;

    .line 789
    .line 790
    .line 791
    move-result-object v5

    .line 792
    invoke-virtual {v5}, Laawz;->O()V

    .line 793
    .line 794
    .line 795
    iget-object v9, v5, Laawz;->b:Laaxe;

    .line 796
    .line 797
    check-cast v9, Lxqz;

    .line 798
    .line 799
    invoke-virtual {v6}, Laawz;->J()Laaxe;

    .line 800
    .line 801
    .line 802
    move-result-object v10

    .line 803
    check-cast v10, Lxwu;

    .line 804
    .line 805
    invoke-static {v10}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 806
    .line 807
    .line 808
    iput-object v10, v9, Lxqz;->i:Lxwu;

    .line 809
    .line 810
    iget v10, v9, Lxqz;->b:I

    .line 811
    .line 812
    or-int/lit8 v10, v10, 0x2

    .line 813
    .line 814
    iput v10, v9, Lxqz;->b:I

    .line 815
    .line 816
    invoke-virtual {v5}, Laawz;->O()V

    .line 817
    .line 818
    .line 819
    iget-object v9, v5, Laawz;->b:Laaxe;

    .line 820
    .line 821
    check-cast v9, Lxqz;

    .line 822
    .line 823
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 824
    .line 825
    .line 826
    move-result-object v0

    .line 827
    check-cast v0, Lxsn;

    .line 828
    .line 829
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 830
    .line 831
    .line 832
    iput-object v0, v9, Lxqz;->j:Lxsn;

    .line 833
    .line 834
    iget v0, v9, Lxqz;->b:I

    .line 835
    .line 836
    or-int/lit8 v0, v0, 0x8

    .line 837
    .line 838
    iput v0, v9, Lxqz;->b:I

    .line 839
    .line 840
    invoke-virtual {v5}, Laawz;->O()V

    .line 841
    .line 842
    .line 843
    iget-object v0, v5, Laawz;->b:Laaxe;

    .line 844
    .line 845
    check-cast v0, Lxqz;

    .line 846
    .line 847
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 848
    .line 849
    .line 850
    move-result-object v3

    .line 851
    check-cast v3, Lxwv;

    .line 852
    .line 853
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 854
    .line 855
    .line 856
    iput-object v3, v0, Lxqz;->A:Lxwv;

    .line 857
    .line 858
    iget v3, v0, Lxqz;->b:I

    .line 859
    .line 860
    or-int v3, v3, v21

    .line 861
    .line 862
    iput v3, v0, Lxqz;->b:I

    .line 863
    .line 864
    if-eqz v8, :cond_10

    .line 865
    .line 866
    iget v0, v8, Lxpk;->g:I

    .line 867
    .line 868
    goto :goto_3

    .line 869
    :cond_10
    const/4 v0, 0x0

    .line 870
    :goto_3
    const/16 v3, 0x14

    .line 871
    .line 872
    const/4 v14, 0x3

    .line 873
    if-eq v0, v14, :cond_11

    .line 874
    .line 875
    if-ne v0, v3, :cond_14

    .line 876
    .line 877
    move v0, v3

    .line 878
    :cond_11
    sget-object v8, Lxui;->a:Lxui;

    .line 879
    .line 880
    invoke-virtual {v8}, Laaxe;->n()Laawz;

    .line 881
    .line 882
    .line 883
    move-result-object v8

    .line 884
    invoke-static/range {v20 .. v20}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 885
    .line 886
    .line 887
    move-result v9

    .line 888
    if-eqz v9, :cond_12

    .line 889
    .line 890
    invoke-virtual {v8}, Laawz;->O()V

    .line 891
    .line 892
    .line 893
    iget-object v9, v8, Laawz;->b:Laaxe;

    .line 894
    .line 895
    check-cast v9, Lxui;

    .line 896
    .line 897
    move/from16 v10, v29

    .line 898
    .line 899
    iput v10, v9, Lxui;->i:I

    .line 900
    .line 901
    iget v10, v9, Lxui;->b:I

    .line 902
    .line 903
    or-int/lit8 v10, v10, 0x40

    .line 904
    .line 905
    iput v10, v9, Lxui;->b:I

    .line 906
    .line 907
    const/4 v10, 0x1

    .line 908
    goto :goto_4

    .line 909
    :cond_12
    invoke-virtual {v8}, Laawz;->O()V

    .line 910
    .line 911
    .line 912
    iget-object v9, v8, Laawz;->b:Laaxe;

    .line 913
    .line 914
    check-cast v9, Lxui;

    .line 915
    .line 916
    const/4 v10, 0x1

    .line 917
    iput v10, v9, Lxui;->i:I

    .line 918
    .line 919
    iget v12, v9, Lxui;->b:I

    .line 920
    .line 921
    or-int/lit8 v12, v12, 0x40

    .line 922
    .line 923
    iput v12, v9, Lxui;->b:I

    .line 924
    .line 925
    :goto_4
    const/4 v14, 0x3

    .line 926
    if-ne v0, v14, :cond_13

    .line 927
    .line 928
    invoke-virtual {v8}, Laawz;->O()V

    .line 929
    .line 930
    .line 931
    iget-object v3, v8, Laawz;->b:Laaxe;

    .line 932
    .line 933
    check-cast v3, Lxui;

    .line 934
    .line 935
    iput v10, v3, Lxui;->c:I

    .line 936
    .line 937
    iget v9, v3, Lxui;->b:I

    .line 938
    .line 939
    or-int/2addr v9, v10

    .line 940
    iput v9, v3, Lxui;->b:I

    .line 941
    .line 942
    goto :goto_5

    .line 943
    :cond_13
    invoke-virtual {v8}, Laawz;->O()V

    .line 944
    .line 945
    .line 946
    iget-object v0, v8, Laawz;->b:Laaxe;

    .line 947
    .line 948
    check-cast v0, Lxui;

    .line 949
    .line 950
    const/4 v9, 0x2

    .line 951
    iput v9, v0, Lxui;->c:I

    .line 952
    .line 953
    iget v9, v0, Lxui;->b:I

    .line 954
    .line 955
    or-int/2addr v9, v10

    .line 956
    iput v9, v0, Lxui;->b:I

    .line 957
    .line 958
    move v0, v3

    .line 959
    :goto_5
    invoke-virtual {v4}, Laaxe;->n()Laawz;

    .line 960
    .line 961
    .line 962
    move-result-object v3

    .line 963
    sget-object v4, Lxqp;->a:Lxqp;

    .line 964
    .line 965
    invoke-virtual {v4}, Laaxe;->n()Laawz;

    .line 966
    .line 967
    .line 968
    move-result-object v4

    .line 969
    invoke-virtual {v4}, Laawz;->O()V

    .line 970
    .line 971
    .line 972
    iget-object v9, v4, Laawz;->b:Laaxe;

    .line 973
    .line 974
    check-cast v9, Lxqp;

    .line 975
    .line 976
    const/4 v12, 0x7

    .line 977
    iput v12, v9, Lxqp;->c:I

    .line 978
    .line 979
    iget v12, v9, Lxqp;->b:I

    .line 980
    .line 981
    or-int/2addr v12, v10

    .line 982
    iput v12, v9, Lxqp;->b:I

    .line 983
    .line 984
    sget-object v9, Lxqo;->j:Lxqo;

    .line 985
    .line 986
    invoke-virtual {v4}, Laawz;->O()V

    .line 987
    .line 988
    .line 989
    iget-object v10, v4, Laawz;->b:Laaxe;

    .line 990
    .line 991
    check-cast v10, Lxqp;

    .line 992
    .line 993
    iget v9, v9, Lxqo;->w:I

    .line 994
    .line 995
    iput v9, v10, Lxqp;->d:I

    .line 996
    .line 997
    iget v9, v10, Lxqp;->b:I

    .line 998
    .line 999
    const/16 v29, 0x2

    .line 1000
    .line 1001
    or-int/lit8 v9, v9, 0x2

    .line 1002
    .line 1003
    iput v9, v10, Lxqp;->b:I

    .line 1004
    .line 1005
    invoke-virtual {v8}, Laawz;->J()Laaxe;

    .line 1006
    .line 1007
    .line 1008
    move-result-object v8

    .line 1009
    check-cast v8, Lxui;

    .line 1010
    .line 1011
    invoke-virtual {v4}, Laawz;->O()V

    .line 1012
    .line 1013
    .line 1014
    iget-object v9, v4, Laawz;->b:Laaxe;

    .line 1015
    .line 1016
    check-cast v9, Lxqp;

    .line 1017
    .line 1018
    invoke-static {v8}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1019
    .line 1020
    .line 1021
    iput-object v8, v9, Lxqp;->m:Lxui;

    .line 1022
    .line 1023
    iget v8, v9, Lxqp;->b:I

    .line 1024
    .line 1025
    or-int/lit16 v8, v8, 0x800

    .line 1026
    .line 1027
    iput v8, v9, Lxqp;->b:I

    .line 1028
    .line 1029
    invoke-virtual {v4}, Laawz;->J()Laaxe;

    .line 1030
    .line 1031
    .line 1032
    move-result-object v4

    .line 1033
    check-cast v4, Lxqp;

    .line 1034
    .line 1035
    invoke-virtual {v3}, Laawz;->O()V

    .line 1036
    .line 1037
    .line 1038
    iget-object v8, v3, Laawz;->b:Laaxe;

    .line 1039
    .line 1040
    check-cast v8, Lxqz;

    .line 1041
    .line 1042
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1043
    .line 1044
    .line 1045
    iput-object v4, v8, Lxqz;->au:Lxqp;

    .line 1046
    .line 1047
    iget v4, v8, Lxqz;->e:I

    .line 1048
    .line 1049
    or-int/lit8 v4, v4, 0x40

    .line 1050
    .line 1051
    iput v4, v8, Lxqz;->e:I

    .line 1052
    .line 1053
    const/16 v4, 0xe4

    .line 1054
    .line 1055
    invoke-virtual {v2, v3, v4}, Limc;->k(Laawz;I)V

    .line 1056
    .line 1057
    .line 1058
    :cond_14
    invoke-static/range {v20 .. v20}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 1059
    .line 1060
    .line 1061
    move-result v3

    .line 1062
    if-eqz v3, :cond_15

    .line 1063
    .line 1064
    const/16 v3, 0x16

    .line 1065
    .line 1066
    invoke-virtual {v2, v5, v3}, Limc;->k(Laawz;I)V

    .line 1067
    .line 1068
    .line 1069
    const/4 v14, 0x3

    .line 1070
    if-ne v0, v14, :cond_16

    .line 1071
    .line 1072
    iget-object v0, v2, Limc;->b:Lqhs;

    .line 1073
    .line 1074
    const-string v3, "Mozc.EmojiZeroQuerySuggestionPicked"

    .line 1075
    .line 1076
    invoke-interface {v0, v3}, Lqhs;->c(Ljava/lang/String;)V

    .line 1077
    .line 1078
    .line 1079
    goto :goto_6

    .line 1080
    :cond_15
    const/4 v14, 0x4

    .line 1081
    invoke-virtual {v2, v5, v14}, Limc;->k(Laawz;I)V

    .line 1082
    .line 1083
    .line 1084
    :cond_16
    :goto_6
    invoke-virtual {v2, v6}, Limc;->j(Laawz;)V

    .line 1085
    .line 1086
    .line 1087
    const/4 v0, 0x0

    .line 1088
    :goto_7
    if-eqz v13, :cond_17

    .line 1089
    .line 1090
    invoke-virtual {v13}, Lwyx;->size()I

    .line 1091
    .line 1092
    .line 1093
    move-result v3

    .line 1094
    if-ge v0, v3, :cond_17

    .line 1095
    .line 1096
    invoke-virtual {v13, v0}, Lwyx;->get(I)Ljava/lang/Object;

    .line 1097
    .line 1098
    .line 1099
    move-result-object v3

    .line 1100
    check-cast v3, Lwyx;

    .line 1101
    .line 1102
    invoke-static {v3}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 1103
    .line 1104
    .line 1105
    move-result-object v3

    .line 1106
    new-instance v4, Lima;

    .line 1107
    .line 1108
    move-object/from16 v5, p0

    .line 1109
    .line 1110
    const/4 v9, 0x0

    .line 1111
    invoke-direct {v4, v5, v9}, Lima;-><init>(Ljava/lang/Object;I)V

    .line 1112
    .line 1113
    .line 1114
    invoke-interface {v3, v4}, Lj$/util/stream/Stream;->anyMatch(Ljava/util/function/Predicate;)Z

    .line 1115
    .line 1116
    .line 1117
    move-result v3

    .line 1118
    if-nez v3, :cond_18

    .line 1119
    .line 1120
    add-int/lit8 v0, v0, 0x1

    .line 1121
    .line 1122
    move-object/from16 p0, v5

    .line 1123
    .line 1124
    goto :goto_7

    .line 1125
    :cond_17
    move/from16 v0, v28

    .line 1126
    .line 1127
    :cond_18
    iget-object v3, v2, Limc;->b:Lqhs;

    .line 1128
    .line 1129
    const-string v4, "Mozc.CandidateSubmittedRow"

    .line 1130
    .line 1131
    invoke-interface {v3, v4, v0}, Lqhs;->d(Ljava/lang/String;I)V

    .line 1132
    .line 1133
    .line 1134
    if-gez v0, :cond_19

    .line 1135
    .line 1136
    move/from16 v12, v24

    .line 1137
    .line 1138
    goto :goto_8

    .line 1139
    :cond_19
    iget v0, v2, Limc;->d:I

    .line 1140
    .line 1141
    if-ge v1, v0, :cond_1a

    .line 1142
    .line 1143
    const/4 v12, 0x2

    .line 1144
    goto :goto_8

    .line 1145
    :cond_1a
    iget v0, v2, Limc;->e:I

    .line 1146
    .line 1147
    if-lez v0, :cond_1b

    .line 1148
    .line 1149
    iget v0, v2, Limc;->f:I

    .line 1150
    .line 1151
    if-gt v1, v0, :cond_1b

    .line 1152
    .line 1153
    const/4 v12, 0x3

    .line 1154
    goto :goto_8

    .line 1155
    :cond_1b
    const/4 v12, 0x4

    .line 1156
    :goto_8
    add-int/lit8 v12, v12, -0x1

    .line 1157
    .line 1158
    const-string v0, "Mozc.CandidateSubmitSource"

    .line 1159
    .line 1160
    invoke-interface {v3, v0, v12}, Lqhs;->d(Ljava/lang/String;I)V

    .line 1161
    .line 1162
    .line 1163
    if-eqz v7, :cond_1e

    .line 1164
    .line 1165
    if-eqz v11, :cond_1e

    .line 1166
    .line 1167
    new-instance v0, Laaxn;

    .line 1168
    .line 1169
    iget-object v1, v7, Lmkn;->i:Laaxl;

    .line 1170
    .line 1171
    sget-object v4, Lmkn;->a:Laaxm;

    .line 1172
    .line 1173
    invoke-direct {v0, v1, v4}, Laaxn;-><init>(Laaxl;Laaxm;)V

    .line 1174
    .line 1175
    .line 1176
    sget-object v1, Lmkj;->e:Lmkj;

    .line 1177
    .line 1178
    invoke-interface {v0, v1}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 1179
    .line 1180
    .line 1181
    move-result v0

    .line 1182
    if-eqz v0, :cond_1c

    .line 1183
    .line 1184
    const-string v0, "Mozc.AutoCorrectionSubmitStatus"

    .line 1185
    .line 1186
    const/4 v14, 0x3

    .line 1187
    invoke-interface {v3, v0, v14}, Lqhs;->d(Ljava/lang/String;I)V

    .line 1188
    .line 1189
    .line 1190
    goto :goto_9

    .line 1191
    :cond_1c
    iget-object v0, v11, Lmkk;->d:Laaxu;

    .line 1192
    .line 1193
    invoke-static {v0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 1194
    .line 1195
    .line 1196
    move-result-object v0

    .line 1197
    new-instance v1, Lgts;

    .line 1198
    .line 1199
    const/16 v4, 0x13

    .line 1200
    .line 1201
    invoke-direct {v1, v4}, Lgts;-><init>(I)V

    .line 1202
    .line 1203
    .line 1204
    invoke-interface {v0, v1}, Lj$/util/stream/Stream;->anyMatch(Ljava/util/function/Predicate;)Z

    .line 1205
    .line 1206
    .line 1207
    move-result v0

    .line 1208
    if-eqz v0, :cond_1d

    .line 1209
    .line 1210
    const-string v0, "Mozc.AutoCorrectionSubmitStatus"

    .line 1211
    .line 1212
    const/4 v9, 0x2

    .line 1213
    invoke-interface {v3, v0, v9}, Lqhs;->d(Ljava/lang/String;I)V

    .line 1214
    .line 1215
    .line 1216
    goto :goto_9

    .line 1217
    :cond_1d
    const-string v0, "Mozc.AutoCorrectionSubmitStatus"

    .line 1218
    .line 1219
    const/4 v9, 0x1

    .line 1220
    invoke-interface {v3, v0, v9}, Lqhs;->d(Ljava/lang/String;I)V

    .line 1221
    .line 1222
    .line 1223
    goto :goto_9

    .line 1224
    :cond_1e
    const-string v0, "Mozc.AutoCorrectionSubmitStatus"

    .line 1225
    .line 1226
    const/4 v9, 0x0

    .line 1227
    invoke-interface {v3, v0, v9}, Lqhs;->d(Ljava/lang/String;I)V

    .line 1228
    .line 1229
    .line 1230
    :goto_9
    monitor-enter v2

    .line 1231
    :try_start_0
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 1232
    .line 1233
    .line 1234
    move-result-object v0

    .line 1235
    invoke-virtual {v0}, Lj$/time/Instant;->toEpochMilli()J

    .line 1236
    .line 1237
    .line 1238
    move-result-wide v0

    .line 1239
    iget-wide v3, v2, Limc;->c:J

    .line 1240
    .line 1241
    sub-long/2addr v0, v3

    .line 1242
    monitor-exit v2
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 1243
    const/4 v9, 0x1

    .line 1244
    if-eq v12, v9, :cond_20

    .line 1245
    .line 1246
    const/4 v9, 0x2

    .line 1247
    if-eq v12, v9, :cond_1f

    .line 1248
    .line 1249
    const/4 v14, 0x3

    .line 1250
    if-ne v12, v14, :cond_21

    .line 1251
    .line 1252
    :cond_1f
    iget-object v3, v2, Limc;->i:Lqhw;

    .line 1253
    .line 1254
    sget-object v4, Limi;->c:Limi;

    .line 1255
    .line 1256
    invoke-interface {v3, v4, v0, v1}, Lqhw;->p(Lqif;J)V

    .line 1257
    .line 1258
    .line 1259
    goto :goto_a

    .line 1260
    :cond_20
    iget-object v3, v2, Limc;->i:Lqhw;

    .line 1261
    .line 1262
    sget-object v4, Limi;->b:Limi;

    .line 1263
    .line 1264
    invoke-interface {v3, v4, v0, v1}, Lqhw;->p(Lqif;J)V

    .line 1265
    .line 1266
    .line 1267
    :cond_21
    :goto_a
    if-eqz v7, :cond_22

    .line 1268
    .line 1269
    iget-object v3, v7, Lmkn;->g:Ljava/lang/String;

    .line 1270
    .line 1271
    invoke-static {v3}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 1272
    .line 1273
    .line 1274
    move-result v4

    .line 1275
    if-nez v4, :cond_22

    .line 1276
    .line 1277
    const/4 v9, 0x0

    .line 1278
    invoke-virtual {v3, v9}, Ljava/lang/String;->codePointAt(I)I

    .line 1279
    .line 1280
    .line 1281
    move-result v4

    .line 1282
    invoke-static {v4}, Ljava/lang/Character;->isIdeographic(I)Z

    .line 1283
    .line 1284
    .line 1285
    move-result v4

    .line 1286
    if-eqz v4, :cond_22

    .line 1287
    .line 1288
    invoke-static {}, La$$ExternalSyntheticApiModelOutline1;->m()Landroid/icu/text/BreakIterator;

    .line 1289
    .line 1290
    .line 1291
    move-result-object v4

    .line 1292
    invoke-static {v4, v3}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/icu/text/BreakIterator;Ljava/lang/String;)V

    .line 1293
    .line 1294
    .line 1295
    invoke-static {v4}, La$$ExternalSyntheticApiModelOutline1;->m$2(Landroid/icu/text/BreakIterator;)I

    .line 1296
    .line 1297
    .line 1298
    move-result v4

    .line 1299
    invoke-virtual {v3}, Ljava/lang/String;->length()I

    .line 1300
    .line 1301
    .line 1302
    move-result v3

    .line 1303
    if-ne v4, v3, :cond_22

    .line 1304
    .line 1305
    iget-object v3, v2, Limc;->i:Lqhw;

    .line 1306
    .line 1307
    sget-object v4, Limi;->d:Limi;

    .line 1308
    .line 1309
    invoke-interface {v3, v4, v0, v1}, Lqhw;->p(Lqif;J)V

    .line 1310
    .line 1311
    .line 1312
    :cond_22
    if-eqz v7, :cond_40

    .line 1313
    .line 1314
    iget v3, v7, Lmkn;->j:I

    .line 1315
    .line 1316
    const/4 v9, 0x1

    .line 1317
    if-ne v3, v9, :cond_26

    .line 1318
    .line 1319
    iget v3, v7, Lmkn;->d:I

    .line 1320
    .line 1321
    if-ltz v3, :cond_25

    .line 1322
    .line 1323
    iget-object v3, v7, Lmkn;->h:Lmki;

    .line 1324
    .line 1325
    if-nez v3, :cond_23

    .line 1326
    .line 1327
    sget-object v3, Lmki;->a:Lmki;

    .line 1328
    .line 1329
    :cond_23
    iget v3, v3, Lmki;->b:I

    .line 1330
    .line 1331
    const/16 v31, 0x4

    .line 1332
    .line 1333
    and-int/lit8 v3, v3, 0x4

    .line 1334
    .line 1335
    if-eqz v3, :cond_40

    .line 1336
    .line 1337
    iget-object v3, v7, Lmkn;->h:Lmki;

    .line 1338
    .line 1339
    if-nez v3, :cond_24

    .line 1340
    .line 1341
    sget-object v3, Lmki;->a:Lmki;

    .line 1342
    .line 1343
    :cond_24
    iget-object v3, v3, Lmki;->c:Ljava/lang/String;

    .line 1344
    .line 1345
    const-string v4, "["

    .line 1346
    .line 1347
    invoke-virtual {v3, v4}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 1348
    .line 1349
    .line 1350
    move-result v4

    .line 1351
    if-eqz v4, :cond_40

    .line 1352
    .line 1353
    const-string v4, "]"

    .line 1354
    .line 1355
    invoke-virtual {v3, v4}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z

    .line 1356
    .line 1357
    .line 1358
    move-result v3

    .line 1359
    if-eqz v3, :cond_40

    .line 1360
    .line 1361
    :cond_25
    iget-object v2, v2, Limc;->i:Lqhw;

    .line 1362
    .line 1363
    sget-object v3, Limi;->e:Limi;

    .line 1364
    .line 1365
    invoke-interface {v2, v3, v0, v1}, Lqhw;->p(Lqif;J)V

    .line 1366
    .line 1367
    .line 1368
    goto/16 :goto_11

    .line 1369
    .line 1370
    :cond_26
    :goto_b
    move/from16 v30, v9

    .line 1371
    .line 1372
    goto/16 :goto_12

    .line 1373
    .line 1374
    :goto_c
    :try_start_1
    monitor-exit v2
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 1375
    throw v0

    .line 1376
    :catchall_0
    move-exception v0

    .line 1377
    goto :goto_c

    .line 1378
    :cond_27
    move/from16 v22, v11

    .line 1379
    .line 1380
    move/from16 v24, v12

    .line 1381
    .line 1382
    move/from16 v25, v14

    .line 1383
    .line 1384
    const/high16 v21, 0x4000000

    .line 1385
    .line 1386
    const-wide/16 v26, 0x0

    .line 1387
    .line 1388
    const/16 v28, -0x1

    .line 1389
    .line 1390
    sget-object v3, Lime;->b:Lime;

    .line 1391
    .line 1392
    if-ne v3, v1, :cond_2f

    .line 1393
    .line 1394
    const/16 v32, 0x3

    .line 1395
    .line 1396
    aget-object v1, p2, v32

    .line 1397
    .line 1398
    if-nez v1, :cond_28

    .line 1399
    .line 1400
    sget-object v0, Limd;->f:Lxhg;

    .line 1401
    .line 1402
    sget-object v1, Lood;->a:Lood;

    .line 1403
    .line 1404
    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 1405
    .line 1406
    .line 1407
    move-result-object v0

    .line 1408
    const-string v1, "com/google/android/apps/inputmethod/libs/mozc/metrics/MozcClearcutMetricsProcessorHelper"

    .line 1409
    .line 1410
    const-string v3, "doProcessMetrics"

    .line 1411
    .line 1412
    const/16 v4, 0x33

    .line 1413
    .line 1414
    invoke-interface {v0, v1, v3, v4, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1415
    .line 1416
    .line 1417
    move-result-object v0

    .line 1418
    check-cast v0, Lxhd;

    .line 1419
    .line 1420
    const-string v1, "the 3th argument is null!"

    .line 1421
    .line 1422
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 1423
    .line 1424
    .line 1425
    goto/16 :goto_d

    .line 1426
    .line 1427
    :cond_28
    const/16 v31, 0x4

    .line 1428
    .line 1429
    aget-object v3, p2, v31

    .line 1430
    .line 1431
    if-nez v3, :cond_29

    .line 1432
    .line 1433
    sget-object v0, Limd;->f:Lxhg;

    .line 1434
    .line 1435
    sget-object v1, Lood;->a:Lood;

    .line 1436
    .line 1437
    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 1438
    .line 1439
    .line 1440
    move-result-object v0

    .line 1441
    const-string v1, "com/google/android/apps/inputmethod/libs/mozc/metrics/MozcClearcutMetricsProcessorHelper"

    .line 1442
    .line 1443
    const-string v3, "doProcessMetrics"

    .line 1444
    .line 1445
    const/16 v4, 0x37

    .line 1446
    .line 1447
    invoke-interface {v0, v1, v3, v4, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1448
    .line 1449
    .line 1450
    move-result-object v0

    .line 1451
    check-cast v0, Lxhd;

    .line 1452
    .line 1453
    const-string v1, "the 4th argument is null!"

    .line 1454
    .line 1455
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 1456
    .line 1457
    .line 1458
    goto/16 :goto_d

    .line 1459
    .line 1460
    :cond_29
    aget-object v3, p2, v24

    .line 1461
    .line 1462
    if-nez v3, :cond_2a

    .line 1463
    .line 1464
    sget-object v0, Limd;->f:Lxhg;

    .line 1465
    .line 1466
    sget-object v1, Lood;->a:Lood;

    .line 1467
    .line 1468
    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 1469
    .line 1470
    .line 1471
    move-result-object v0

    .line 1472
    const-string v1, "com/google/android/apps/inputmethod/libs/mozc/metrics/MozcClearcutMetricsProcessorHelper"

    .line 1473
    .line 1474
    const-string v3, "doProcessMetrics"

    .line 1475
    .line 1476
    const/16 v4, 0x3b

    .line 1477
    .line 1478
    invoke-interface {v0, v1, v3, v4, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1479
    .line 1480
    .line 1481
    move-result-object v0

    .line 1482
    check-cast v0, Lxhd;

    .line 1483
    .line 1484
    const-string v1, "the 5th argument is null!"

    .line 1485
    .line 1486
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 1487
    .line 1488
    .line 1489
    goto/16 :goto_d

    .line 1490
    .line 1491
    :cond_2a
    iget-object v0, v0, Limd;->g:Limc;

    .line 1492
    .line 1493
    const/16 v33, 0x0

    .line 1494
    .line 1495
    aget-object v2, p2, v33

    .line 1496
    .line 1497
    check-cast v2, Limb;

    .line 1498
    .line 1499
    const/16 v30, 0x1

    .line 1500
    .line 1501
    aget-object v3, p2, v30

    .line 1502
    .line 1503
    check-cast v3, Ljava/lang/String;

    .line 1504
    .line 1505
    const/16 v29, 0x2

    .line 1506
    .line 1507
    aget-object v4, p2, v29

    .line 1508
    .line 1509
    check-cast v4, Lmkk;

    .line 1510
    .line 1511
    check-cast v1, Ljava/lang/Boolean;

    .line 1512
    .line 1513
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 1514
    .line 1515
    .line 1516
    move-result v1

    .line 1517
    const/16 v31, 0x4

    .line 1518
    .line 1519
    aget-object v5, p2, v31

    .line 1520
    .line 1521
    check-cast v5, Ljava/lang/Boolean;

    .line 1522
    .line 1523
    invoke-virtual {v5}, Ljava/lang/Boolean;->booleanValue()Z

    .line 1524
    .line 1525
    .line 1526
    move-result v5

    .line 1527
    aget-object v6, p2, v24

    .line 1528
    .line 1529
    check-cast v6, Ljava/lang/Number;

    .line 1530
    .line 1531
    invoke-virtual {v6}, Ljava/lang/Number;->longValue()J

    .line 1532
    .line 1533
    .line 1534
    move-result-wide v6

    .line 1535
    aget-object v8, p2, v19

    .line 1536
    .line 1537
    check-cast v8, Lxwg;

    .line 1538
    .line 1539
    invoke-static {v3}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 1540
    .line 1541
    .line 1542
    move-result v9

    .line 1543
    if-eqz v9, :cond_2b

    .line 1544
    .line 1545
    sget-object v0, Limc;->a:Lxhg;

    .line 1546
    .line 1547
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 1548
    .line 1549
    .line 1550
    move-result-object v0

    .line 1551
    check-cast v0, Lxhd;

    .line 1552
    .line 1553
    const-string v1, "com/google/android/apps/inputmethod/libs/mozc/metrics/MozcClearcutMetricsProcessor"

    .line 1554
    .line 1555
    const-string v2, "processCommitText"

    .line 1556
    .line 1557
    const/16 v3, 0x21c

    .line 1558
    .line 1559
    const-string v4, "MozcClearcutMetricsProcessor.java"

    .line 1560
    .line 1561
    invoke-interface {v0, v1, v2, v3, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1562
    .line 1563
    .line 1564
    move-result-object v0

    .line 1565
    check-cast v0, Lxhd;

    .line 1566
    .line 1567
    const-string v1, "COMMIT_TEXT: committedText is empty."

    .line 1568
    .line 1569
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 1570
    .line 1571
    .line 1572
    goto/16 :goto_11

    .line 1573
    .line 1574
    :cond_2b
    invoke-static {v3}, Limc;->c(Ljava/lang/String;)I

    .line 1575
    .line 1576
    .line 1577
    move-result v9

    .line 1578
    sget-object v10, Lxpk;->a:Lxpk;

    .line 1579
    .line 1580
    invoke-virtual {v10}, Laaxe;->n()Laawz;

    .line 1581
    .line 1582
    .line 1583
    move-result-object v10

    .line 1584
    invoke-virtual {v10}, Laawz;->O()V

    .line 1585
    .line 1586
    .line 1587
    iget-object v11, v10, Laawz;->b:Laaxe;

    .line 1588
    .line 1589
    check-cast v11, Lxpk;

    .line 1590
    .line 1591
    iget v12, v11, Lxpk;->b:I

    .line 1592
    .line 1593
    or-int/lit8 v12, v12, 0x40

    .line 1594
    .line 1595
    iput v12, v11, Lxpk;->b:I

    .line 1596
    .line 1597
    iput v9, v11, Lxpk;->i:I

    .line 1598
    .line 1599
    invoke-virtual {v10}, Laawz;->O()V

    .line 1600
    .line 1601
    .line 1602
    iget-object v9, v10, Laawz;->b:Laaxe;

    .line 1603
    .line 1604
    check-cast v9, Lxpk;

    .line 1605
    .line 1606
    iget v11, v9, Lxpk;->b:I

    .line 1607
    .line 1608
    const/4 v12, 0x1

    .line 1609
    or-int/2addr v11, v12

    .line 1610
    iput v11, v9, Lxpk;->b:I

    .line 1611
    .line 1612
    iput v12, v9, Lxpk;->c:I

    .line 1613
    .line 1614
    invoke-virtual {v10}, Laawz;->O()V

    .line 1615
    .line 1616
    .line 1617
    iget-object v9, v10, Laawz;->b:Laaxe;

    .line 1618
    .line 1619
    check-cast v9, Lxpk;

    .line 1620
    .line 1621
    iget v11, v9, Lxpk;->b:I

    .line 1622
    .line 1623
    or-int/lit8 v11, v11, 0x8

    .line 1624
    .line 1625
    iput v11, v9, Lxpk;->b:I

    .line 1626
    .line 1627
    iput v12, v9, Lxpk;->g:I

    .line 1628
    .line 1629
    invoke-virtual {v10}, Laawz;->J()Laaxe;

    .line 1630
    .line 1631
    .line 1632
    move-result-object v9

    .line 1633
    check-cast v9, Lxpk;

    .line 1634
    .line 1635
    sget-object v10, Lxwu;->a:Lxwu;

    .line 1636
    .line 1637
    invoke-virtual {v10}, Laaxe;->n()Laawz;

    .line 1638
    .line 1639
    .line 1640
    move-result-object v10

    .line 1641
    invoke-static {}, Limc;->l()J

    .line 1642
    .line 1643
    .line 1644
    move-result-wide v11

    .line 1645
    invoke-virtual {v10}, Laawz;->O()V

    .line 1646
    .line 1647
    .line 1648
    iget-object v13, v10, Laawz;->b:Laaxe;

    .line 1649
    .line 1650
    check-cast v13, Lxwu;

    .line 1651
    .line 1652
    iget v14, v13, Lxwu;->b:I

    .line 1653
    .line 1654
    or-int v14, v14, v18

    .line 1655
    .line 1656
    iput v14, v13, Lxwu;->b:I

    .line 1657
    .line 1658
    iput-wide v11, v13, Lxwu;->A:J

    .line 1659
    .line 1660
    invoke-static {v3}, Limc;->c(Ljava/lang/String;)I

    .line 1661
    .line 1662
    .line 1663
    move-result v11

    .line 1664
    invoke-virtual {v10}, Laawz;->O()V

    .line 1665
    .line 1666
    .line 1667
    iget-object v12, v10, Laawz;->b:Laaxe;

    .line 1668
    .line 1669
    check-cast v12, Lxwu;

    .line 1670
    .line 1671
    iget v13, v12, Lxwu;->b:I

    .line 1672
    .line 1673
    const/16 v29, 0x2

    .line 1674
    .line 1675
    or-int/lit8 v13, v13, 0x2

    .line 1676
    .line 1677
    iput v13, v12, Lxwu;->b:I

    .line 1678
    .line 1679
    iput v11, v12, Lxwu;->e:I

    .line 1680
    .line 1681
    invoke-virtual {v10}, Laawz;->O()V

    .line 1682
    .line 1683
    .line 1684
    iget-object v11, v10, Laawz;->b:Laaxe;

    .line 1685
    .line 1686
    check-cast v11, Lxwu;

    .line 1687
    .line 1688
    invoke-static {v9}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1689
    .line 1690
    .line 1691
    iput-object v9, v11, Lxwu;->g:Lxpk;

    .line 1692
    .line 1693
    iget v9, v11, Lxwu;->b:I

    .line 1694
    .line 1695
    or-int/lit8 v9, v9, 0x20

    .line 1696
    .line 1697
    iput v9, v11, Lxwu;->b:I

    .line 1698
    .line 1699
    sget-object v9, Lpag;->a:Lomh;

    .line 1700
    .line 1701
    invoke-interface {v9}, Lomh;->g()Ljava/lang/Object;

    .line 1702
    .line 1703
    .line 1704
    move-result-object v9

    .line 1705
    check-cast v9, Ljava/lang/Long;

    .line 1706
    .line 1707
    invoke-virtual {v9}, Ljava/lang/Long;->intValue()I

    .line 1708
    .line 1709
    .line 1710
    move-result v9

    .line 1711
    move/from16 v11, v28

    .line 1712
    .line 1713
    invoke-static {v4, v11, v9}, Limc;->e(Lmkk;II)Ljava/util/List;

    .line 1714
    .line 1715
    .line 1716
    move-result-object v4

    .line 1717
    invoke-virtual {v10, v4}, Laawz;->bv(Ljava/lang/Iterable;)V

    .line 1718
    .line 1719
    .line 1720
    invoke-virtual {v10}, Laawz;->O()V

    .line 1721
    .line 1722
    .line 1723
    iget-object v4, v10, Laawz;->b:Laaxe;

    .line 1724
    .line 1725
    check-cast v4, Lxwu;

    .line 1726
    .line 1727
    iget v9, v4, Lxwu;->b:I

    .line 1728
    .line 1729
    or-int/lit16 v9, v9, 0x200

    .line 1730
    .line 1731
    iput v9, v4, Lxwu;->b:I

    .line 1732
    .line 1733
    iput-boolean v1, v4, Lxwu;->i:Z

    .line 1734
    .line 1735
    invoke-virtual {v10}, Laawz;->O()V

    .line 1736
    .line 1737
    .line 1738
    iget-object v1, v10, Laawz;->b:Laaxe;

    .line 1739
    .line 1740
    check-cast v1, Lxwu;

    .line 1741
    .line 1742
    iget v4, v1, Lxwu;->b:I

    .line 1743
    .line 1744
    const/high16 v9, 0x80000

    .line 1745
    .line 1746
    or-int/2addr v4, v9

    .line 1747
    iput v4, v1, Lxwu;->b:I

    .line 1748
    .line 1749
    iput-boolean v5, v1, Lxwu;->r:Z

    .line 1750
    .line 1751
    invoke-virtual {v10}, Laawz;->O()V

    .line 1752
    .line 1753
    .line 1754
    iget-object v1, v10, Laawz;->b:Laaxe;

    .line 1755
    .line 1756
    check-cast v1, Lxwu;

    .line 1757
    .line 1758
    iget v4, v1, Lxwu;->b:I

    .line 1759
    .line 1760
    or-int v4, v4, v17

    .line 1761
    .line 1762
    iput v4, v1, Lxwu;->b:I

    .line 1763
    .line 1764
    const/4 v9, 0x1

    .line 1765
    iput v9, v1, Lxwu;->u:I

    .line 1766
    .line 1767
    invoke-static {v3}, Limc;->c(Ljava/lang/String;)I

    .line 1768
    .line 1769
    .line 1770
    move-result v1

    .line 1771
    invoke-virtual {v10}, Laawz;->O()V

    .line 1772
    .line 1773
    .line 1774
    iget-object v3, v10, Laawz;->b:Laaxe;

    .line 1775
    .line 1776
    check-cast v3, Lxwu;

    .line 1777
    .line 1778
    iget v4, v3, Lxwu;->b:I

    .line 1779
    .line 1780
    or-int/2addr v4, v9

    .line 1781
    iput v4, v3, Lxwu;->b:I

    .line 1782
    .line 1783
    iput v1, v3, Lxwu;->d:I

    .line 1784
    .line 1785
    sget-object v1, Limb;->b:Limb;

    .line 1786
    .line 1787
    if-ne v2, v1, :cond_2c

    .line 1788
    .line 1789
    invoke-virtual {v10}, Laawz;->O()V

    .line 1790
    .line 1791
    .line 1792
    iget-object v1, v10, Laawz;->b:Laaxe;

    .line 1793
    .line 1794
    check-cast v1, Lxwu;

    .line 1795
    .line 1796
    iget v2, v1, Lxwu;->c:I

    .line 1797
    .line 1798
    or-int/lit16 v2, v2, 0x100

    .line 1799
    .line 1800
    iput v2, v1, Lxwu;->c:I

    .line 1801
    .line 1802
    iput-boolean v9, v1, Lxwu;->C:Z

    .line 1803
    .line 1804
    :cond_2c
    cmp-long v1, v6, v26

    .line 1805
    .line 1806
    if-lez v1, :cond_2d

    .line 1807
    .line 1808
    invoke-virtual {v10}, Laawz;->O()V

    .line 1809
    .line 1810
    .line 1811
    iget-object v1, v10, Laawz;->b:Laaxe;

    .line 1812
    .line 1813
    check-cast v1, Lxwu;

    .line 1814
    .line 1815
    iget v2, v1, Lxwu;->b:I

    .line 1816
    .line 1817
    const/high16 v3, 0x20000000

    .line 1818
    .line 1819
    or-int/2addr v2, v3

    .line 1820
    iput v2, v1, Lxwu;->b:I

    .line 1821
    .line 1822
    long-to-int v2, v6

    .line 1823
    iput v2, v1, Lxwu;->z:I

    .line 1824
    .line 1825
    :cond_2d
    if-eqz v8, :cond_2e

    .line 1826
    .line 1827
    invoke-virtual {v10}, Laawz;->O()V

    .line 1828
    .line 1829
    .line 1830
    iget-object v1, v10, Laawz;->b:Laaxe;

    .line 1831
    .line 1832
    check-cast v1, Lxwu;

    .line 1833
    .line 1834
    invoke-static {v8}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1835
    .line 1836
    .line 1837
    iput-object v8, v1, Lxwu;->x:Lxwg;

    .line 1838
    .line 1839
    iget v2, v1, Lxwu;->b:I

    .line 1840
    .line 1841
    or-int v2, v2, v16

    .line 1842
    .line 1843
    iput v2, v1, Lxwu;->b:I

    .line 1844
    .line 1845
    :cond_2e
    sget-object v1, Lxwv;->a:Lxwv;

    .line 1846
    .line 1847
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 1848
    .line 1849
    .line 1850
    move-result-object v1

    .line 1851
    invoke-virtual {v1}, Laawz;->O()V

    .line 1852
    .line 1853
    .line 1854
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 1855
    .line 1856
    check-cast v2, Lxwv;

    .line 1857
    .line 1858
    const-string v3, "ja_JP"

    .line 1859
    .line 1860
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1861
    .line 1862
    .line 1863
    iget v4, v2, Lxwv;->b:I

    .line 1864
    .line 1865
    const/16 v30, 0x1

    .line 1866
    .line 1867
    or-int/lit8 v4, v4, 0x1

    .line 1868
    .line 1869
    iput v4, v2, Lxwv;->b:I

    .line 1870
    .line 1871
    iput-object v3, v2, Lxwv;->c:Ljava/lang/String;

    .line 1872
    .line 1873
    sget-object v2, Lxqz;->a:Lxqz;

    .line 1874
    .line 1875
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 1876
    .line 1877
    .line 1878
    move-result-object v2

    .line 1879
    invoke-virtual {v2}, Laawz;->O()V

    .line 1880
    .line 1881
    .line 1882
    iget-object v3, v2, Laawz;->b:Laaxe;

    .line 1883
    .line 1884
    check-cast v3, Lxqz;

    .line 1885
    .line 1886
    invoke-virtual {v10}, Laawz;->J()Laaxe;

    .line 1887
    .line 1888
    .line 1889
    move-result-object v4

    .line 1890
    check-cast v4, Lxwu;

    .line 1891
    .line 1892
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1893
    .line 1894
    .line 1895
    iput-object v4, v3, Lxqz;->i:Lxwu;

    .line 1896
    .line 1897
    iget v4, v3, Lxqz;->b:I

    .line 1898
    .line 1899
    const/16 v29, 0x2

    .line 1900
    .line 1901
    or-int/lit8 v4, v4, 0x2

    .line 1902
    .line 1903
    iput v4, v3, Lxqz;->b:I

    .line 1904
    .line 1905
    invoke-virtual {v2}, Laawz;->O()V

    .line 1906
    .line 1907
    .line 1908
    iget-object v3, v2, Laawz;->b:Laaxe;

    .line 1909
    .line 1910
    check-cast v3, Lxqz;

    .line 1911
    .line 1912
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 1913
    .line 1914
    .line 1915
    move-result-object v1

    .line 1916
    check-cast v1, Lxwv;

    .line 1917
    .line 1918
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1919
    .line 1920
    .line 1921
    iput-object v1, v3, Lxqz;->A:Lxwv;

    .line 1922
    .line 1923
    iget v1, v3, Lxqz;->b:I

    .line 1924
    .line 1925
    or-int v1, v1, v21

    .line 1926
    .line 1927
    iput v1, v3, Lxqz;->b:I

    .line 1928
    .line 1929
    const/4 v14, 0x3

    .line 1930
    invoke-virtual {v0, v2, v14}, Limc;->k(Laawz;I)V

    .line 1931
    .line 1932
    .line 1933
    invoke-virtual {v0, v10}, Limc;->j(Laawz;)V

    .line 1934
    .line 1935
    .line 1936
    goto/16 :goto_11

    .line 1937
    .line 1938
    :cond_2f
    sget-object v3, Lime;->c:Lime;

    .line 1939
    .line 1940
    if-ne v3, v1, :cond_31

    .line 1941
    .line 1942
    iget-object v0, v0, Limd;->g:Limc;

    .line 1943
    .line 1944
    const/16 v33, 0x0

    .line 1945
    .line 1946
    aget-object v1, p2, v33

    .line 1947
    .line 1948
    check-cast v1, Ljava/lang/String;

    .line 1949
    .line 1950
    invoke-static {v1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 1951
    .line 1952
    .line 1953
    move-result v2

    .line 1954
    if-eqz v2, :cond_30

    .line 1955
    .line 1956
    sget-object v0, Limc;->a:Lxhg;

    .line 1957
    .line 1958
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 1959
    .line 1960
    .line 1961
    move-result-object v0

    .line 1962
    check-cast v0, Lxhd;

    .line 1963
    .line 1964
    const-string v1, "com/google/android/apps/inputmethod/libs/mozc/metrics/MozcClearcutMetricsProcessor"

    .line 1965
    .line 1966
    const-string v2, "processCommitVoice"

    .line 1967
    .line 1968
    const/16 v3, 0x2b3

    .line 1969
    .line 1970
    const-string v4, "MozcClearcutMetricsProcessor.java"

    .line 1971
    .line 1972
    invoke-interface {v0, v1, v2, v3, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1973
    .line 1974
    .line 1975
    move-result-object v0

    .line 1976
    check-cast v0, Lxhd;

    .line 1977
    .line 1978
    const-string v1, "COMMIT_VOICE: committedText is empty."

    .line 1979
    .line 1980
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 1981
    .line 1982
    .line 1983
    goto/16 :goto_11

    .line 1984
    .line 1985
    :cond_30
    sget-object v2, Lxwu;->a:Lxwu;

    .line 1986
    .line 1987
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 1988
    .line 1989
    .line 1990
    move-result-object v2

    .line 1991
    sget-object v3, Lxpk;->a:Lxpk;

    .line 1992
    .line 1993
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    .line 1994
    .line 1995
    .line 1996
    move-result-object v3

    .line 1997
    invoke-virtual {v3}, Laawz;->O()V

    .line 1998
    .line 1999
    .line 2000
    iget-object v4, v3, Laawz;->b:Laaxe;

    .line 2001
    .line 2002
    check-cast v4, Lxpk;

    .line 2003
    .line 2004
    iget v5, v4, Lxpk;->b:I

    .line 2005
    .line 2006
    or-int/lit16 v5, v5, 0x80

    .line 2007
    .line 2008
    iput v5, v4, Lxpk;->b:I

    .line 2009
    .line 2010
    const/4 v9, 0x0

    .line 2011
    iput v9, v4, Lxpk;->j:I

    .line 2012
    .line 2013
    invoke-virtual {v3}, Laawz;->O()V

    .line 2014
    .line 2015
    .line 2016
    iget-object v4, v3, Laawz;->b:Laaxe;

    .line 2017
    .line 2018
    check-cast v4, Lxpk;

    .line 2019
    .line 2020
    iget v5, v4, Lxpk;->b:I

    .line 2021
    .line 2022
    or-int/lit16 v5, v5, 0x100

    .line 2023
    .line 2024
    iput v5, v4, Lxpk;->b:I

    .line 2025
    .line 2026
    iput v9, v4, Lxpk;->k:I

    .line 2027
    .line 2028
    invoke-virtual {v2}, Laawz;->O()V

    .line 2029
    .line 2030
    .line 2031
    iget-object v4, v2, Laawz;->b:Laaxe;

    .line 2032
    .line 2033
    check-cast v4, Lxwu;

    .line 2034
    .line 2035
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 2036
    .line 2037
    .line 2038
    move-result-object v3

    .line 2039
    check-cast v3, Lxpk;

    .line 2040
    .line 2041
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2042
    .line 2043
    .line 2044
    iput-object v3, v4, Lxwu;->g:Lxpk;

    .line 2045
    .line 2046
    iget v3, v4, Lxwu;->b:I

    .line 2047
    .line 2048
    or-int/lit8 v3, v3, 0x20

    .line 2049
    .line 2050
    iput v3, v4, Lxwu;->b:I

    .line 2051
    .line 2052
    invoke-static {}, Limc;->l()J

    .line 2053
    .line 2054
    .line 2055
    move-result-wide v3

    .line 2056
    invoke-virtual {v2}, Laawz;->O()V

    .line 2057
    .line 2058
    .line 2059
    iget-object v5, v2, Laawz;->b:Laaxe;

    .line 2060
    .line 2061
    check-cast v5, Lxwu;

    .line 2062
    .line 2063
    iget v6, v5, Lxwu;->b:I

    .line 2064
    .line 2065
    or-int v6, v6, v18

    .line 2066
    .line 2067
    iput v6, v5, Lxwu;->b:I

    .line 2068
    .line 2069
    iput-wide v3, v5, Lxwu;->A:J

    .line 2070
    .line 2071
    invoke-static {v1}, Limc;->c(Ljava/lang/String;)I

    .line 2072
    .line 2073
    .line 2074
    move-result v1

    .line 2075
    invoke-virtual {v2}, Laawz;->O()V

    .line 2076
    .line 2077
    .line 2078
    iget-object v3, v2, Laawz;->b:Laaxe;

    .line 2079
    .line 2080
    check-cast v3, Lxwu;

    .line 2081
    .line 2082
    iget v4, v3, Lxwu;->b:I

    .line 2083
    .line 2084
    const/16 v29, 0x2

    .line 2085
    .line 2086
    or-int/lit8 v4, v4, 0x2

    .line 2087
    .line 2088
    iput v4, v3, Lxwu;->b:I

    .line 2089
    .line 2090
    iput v1, v3, Lxwu;->e:I

    .line 2091
    .line 2092
    invoke-virtual {v2}, Laawz;->O()V

    .line 2093
    .line 2094
    .line 2095
    iget-object v1, v2, Laawz;->b:Laaxe;

    .line 2096
    .line 2097
    check-cast v1, Lxwu;

    .line 2098
    .line 2099
    iget v3, v1, Lxwu;->b:I

    .line 2100
    .line 2101
    or-int v3, v3, v17

    .line 2102
    .line 2103
    iput v3, v1, Lxwu;->b:I

    .line 2104
    .line 2105
    const/16 v3, 0xe

    .line 2106
    .line 2107
    iput v3, v1, Lxwu;->u:I

    .line 2108
    .line 2109
    invoke-virtual {v2}, Laawz;->O()V

    .line 2110
    .line 2111
    .line 2112
    iget-object v1, v2, Laawz;->b:Laaxe;

    .line 2113
    .line 2114
    check-cast v1, Lxwu;

    .line 2115
    .line 2116
    iget v3, v1, Lxwu;->b:I

    .line 2117
    .line 2118
    or-int/lit16 v3, v3, 0x800

    .line 2119
    .line 2120
    iput v3, v1, Lxwu;->b:I

    .line 2121
    .line 2122
    const/4 v9, 0x1

    .line 2123
    iput-boolean v9, v1, Lxwu;->j:Z

    .line 2124
    .line 2125
    sget-object v1, Lxqz;->a:Lxqz;

    .line 2126
    .line 2127
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 2128
    .line 2129
    .line 2130
    move-result-object v1

    .line 2131
    invoke-virtual {v1}, Laawz;->O()V

    .line 2132
    .line 2133
    .line 2134
    iget-object v3, v1, Laawz;->b:Laaxe;

    .line 2135
    .line 2136
    check-cast v3, Lxqz;

    .line 2137
    .line 2138
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 2139
    .line 2140
    .line 2141
    move-result-object v4

    .line 2142
    check-cast v4, Lxwu;

    .line 2143
    .line 2144
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2145
    .line 2146
    .line 2147
    iput-object v4, v3, Lxqz;->i:Lxwu;

    .line 2148
    .line 2149
    iget v4, v3, Lxqz;->b:I

    .line 2150
    .line 2151
    const/16 v29, 0x2

    .line 2152
    .line 2153
    or-int/lit8 v4, v4, 0x2

    .line 2154
    .line 2155
    iput v4, v3, Lxqz;->b:I

    .line 2156
    .line 2157
    sget-object v3, Lxwv;->a:Lxwv;

    .line 2158
    .line 2159
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    .line 2160
    .line 2161
    .line 2162
    move-result-object v3

    .line 2163
    invoke-virtual {v3}, Laawz;->O()V

    .line 2164
    .line 2165
    .line 2166
    iget-object v4, v3, Laawz;->b:Laaxe;

    .line 2167
    .line 2168
    check-cast v4, Lxwv;

    .line 2169
    .line 2170
    const-string v5, "ja_JP"

    .line 2171
    .line 2172
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2173
    .line 2174
    .line 2175
    iget v6, v4, Lxwv;->b:I

    .line 2176
    .line 2177
    const/16 v30, 0x1

    .line 2178
    .line 2179
    or-int/lit8 v6, v6, 0x1

    .line 2180
    .line 2181
    iput v6, v4, Lxwv;->b:I

    .line 2182
    .line 2183
    iput-object v5, v4, Lxwv;->c:Ljava/lang/String;

    .line 2184
    .line 2185
    invoke-virtual {v1}, Laawz;->O()V

    .line 2186
    .line 2187
    .line 2188
    iget-object v4, v1, Laawz;->b:Laaxe;

    .line 2189
    .line 2190
    check-cast v4, Lxqz;

    .line 2191
    .line 2192
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 2193
    .line 2194
    .line 2195
    move-result-object v3

    .line 2196
    check-cast v3, Lxwv;

    .line 2197
    .line 2198
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2199
    .line 2200
    .line 2201
    iput-object v3, v4, Lxqz;->A:Lxwv;

    .line 2202
    .line 2203
    iget v3, v4, Lxqz;->b:I

    .line 2204
    .line 2205
    or-int v3, v3, v21

    .line 2206
    .line 2207
    iput v3, v4, Lxqz;->b:I

    .line 2208
    .line 2209
    const/4 v14, 0x3

    .line 2210
    invoke-virtual {v0, v1, v14}, Limc;->k(Laawz;I)V

    .line 2211
    .line 2212
    .line 2213
    invoke-virtual {v0, v2}, Limc;->j(Laawz;)V

    .line 2214
    .line 2215
    .line 2216
    goto/16 :goto_11

    .line 2217
    .line 2218
    :cond_31
    sget-object v3, Lime;->i:Lime;

    .line 2219
    .line 2220
    if-ne v3, v1, :cond_33

    .line 2221
    .line 2222
    const/16 v33, 0x0

    .line 2223
    .line 2224
    aget-object v1, p2, v33

    .line 2225
    .line 2226
    if-nez v1, :cond_32

    .line 2227
    .line 2228
    sget-object v0, Limd;->f:Lxhg;

    .line 2229
    .line 2230
    sget-object v1, Lood;->a:Lood;

    .line 2231
    .line 2232
    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 2233
    .line 2234
    .line 2235
    move-result-object v0

    .line 2236
    const-string v1, "com/google/android/apps/inputmethod/libs/mozc/metrics/MozcClearcutMetricsProcessorHelper"

    .line 2237
    .line 2238
    const-string v3, "doProcessMetrics"

    .line 2239
    .line 2240
    const/16 v4, 0x45

    .line 2241
    .line 2242
    invoke-interface {v0, v1, v3, v4, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 2243
    .line 2244
    .line 2245
    move-result-object v0

    .line 2246
    check-cast v0, Lxhd;

    .line 2247
    .line 2248
    const-string v1, "the 0th argument is null!"

    .line 2249
    .line 2250
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 2251
    .line 2252
    .line 2253
    :goto_d
    const/4 v8, 0x0

    .line 2254
    return v8

    .line 2255
    :cond_32
    iget-object v0, v0, Limd;->g:Limc;

    .line 2256
    .line 2257
    check-cast v1, Ljava/lang/Number;

    .line 2258
    .line 2259
    invoke-virtual {v1}, Ljava/lang/Number;->intValue()I

    .line 2260
    .line 2261
    .line 2262
    move-result v1

    .line 2263
    sget-object v2, Lxqz;->a:Lxqz;

    .line 2264
    .line 2265
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 2266
    .line 2267
    .line 2268
    move-result-object v2

    .line 2269
    sget-object v3, Lxtc;->a:Lxtc;

    .line 2270
    .line 2271
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    .line 2272
    .line 2273
    .line 2274
    move-result-object v3

    .line 2275
    int-to-long v4, v1

    .line 2276
    invoke-virtual {v3}, Laawz;->O()V

    .line 2277
    .line 2278
    .line 2279
    iget-object v1, v3, Laawz;->b:Laaxe;

    .line 2280
    .line 2281
    check-cast v1, Lxtc;

    .line 2282
    .line 2283
    iget v6, v1, Lxtc;->b:I

    .line 2284
    .line 2285
    const/16 v30, 0x1

    .line 2286
    .line 2287
    or-int/lit8 v6, v6, 0x1

    .line 2288
    .line 2289
    iput v6, v1, Lxtc;->b:I

    .line 2290
    .line 2291
    iput-wide v4, v1, Lxtc;->c:J

    .line 2292
    .line 2293
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 2294
    .line 2295
    .line 2296
    move-result-object v1

    .line 2297
    check-cast v1, Lxtc;

    .line 2298
    .line 2299
    invoke-virtual {v2}, Laawz;->O()V

    .line 2300
    .line 2301
    .line 2302
    iget-object v3, v2, Laawz;->b:Laaxe;

    .line 2303
    .line 2304
    check-cast v3, Lxqz;

    .line 2305
    .line 2306
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2307
    .line 2308
    .line 2309
    iput-object v1, v3, Lxqz;->aK:Lxtc;

    .line 2310
    .line 2311
    iget v1, v3, Lxqz;->e:I

    .line 2312
    .line 2313
    or-int v1, v1, v16

    .line 2314
    .line 2315
    iput v1, v3, Lxqz;->e:I

    .line 2316
    .line 2317
    const/16 v1, 0x126

    .line 2318
    .line 2319
    invoke-virtual {v0, v2, v1}, Limc;->k(Laawz;I)V

    .line 2320
    .line 2321
    .line 2322
    goto/16 :goto_11

    .line 2323
    .line 2324
    :cond_33
    sget-object v3, Lime;->k:Lime;

    .line 2325
    .line 2326
    if-ne v3, v1, :cond_34

    .line 2327
    .line 2328
    iget-object v0, v0, Limd;->g:Limc;

    .line 2329
    .line 2330
    iget-object v0, v0, Limc;->b:Lqhs;

    .line 2331
    .line 2332
    const-string v1, "Mozc.GenAiEmojiPicked"

    .line 2333
    .line 2334
    invoke-interface {v0, v1}, Lqhs;->c(Ljava/lang/String;)V

    .line 2335
    .line 2336
    .line 2337
    goto/16 :goto_11

    .line 2338
    .line 2339
    :cond_34
    sget-object v3, Lime;->l:Lime;

    .line 2340
    .line 2341
    if-ne v3, v1, :cond_35

    .line 2342
    .line 2343
    iget-object v0, v0, Limd;->g:Limc;

    .line 2344
    .line 2345
    iget-object v0, v0, Limc;->b:Lqhs;

    .line 2346
    .line 2347
    const-string v1, "Mozc.GenAiEmojiShown"

    .line 2348
    .line 2349
    invoke-interface {v0, v1}, Lqhs;->c(Ljava/lang/String;)V

    .line 2350
    .line 2351
    .line 2352
    goto/16 :goto_11

    .line 2353
    .line 2354
    :cond_35
    sget-object v3, Lime;->j:Lime;

    .line 2355
    .line 2356
    if-ne v3, v1, :cond_36

    .line 2357
    .line 2358
    iget-object v0, v0, Limd;->g:Limc;

    .line 2359
    .line 2360
    iget-object v0, v0, Limc;->b:Lqhs;

    .line 2361
    .line 2362
    const-string v1, "Mozc.GenAiEmojiTriggered"

    .line 2363
    .line 2364
    invoke-interface {v0, v1}, Lqhs;->c(Ljava/lang/String;)V

    .line 2365
    .line 2366
    .line 2367
    goto/16 :goto_11

    .line 2368
    .line 2369
    :cond_36
    sget-object v3, Lime;->h:Lime;

    .line 2370
    .line 2371
    if-ne v3, v1, :cond_37

    .line 2372
    .line 2373
    iget-object v0, v0, Limd;->g:Limc;

    .line 2374
    .line 2375
    iget-object v0, v0, Limc;->b:Lqhs;

    .line 2376
    .line 2377
    const-string v1, "Mozc.GeneratePhoneticOutput"

    .line 2378
    .line 2379
    invoke-interface {v0, v1}, Lqhs;->c(Ljava/lang/String;)V

    .line 2380
    .line 2381
    .line 2382
    goto/16 :goto_11

    .line 2383
    .line 2384
    :cond_37
    sget-object v3, Lime;->g:Lime;

    .line 2385
    .line 2386
    if-ne v3, v1, :cond_38

    .line 2387
    .line 2388
    iget-object v3, v0, Limd;->g:Limc;

    .line 2389
    .line 2390
    sget-object v0, Lxed;->a:Lwyx;

    .line 2391
    .line 2392
    invoke-static {v0}, Lilz;->c(Lwyx;)V

    .line 2393
    .line 2394
    .line 2395
    monitor-enter v3

    .line 2396
    move-wide/from16 v0, v26

    .line 2397
    .line 2398
    :try_start_2
    iput-wide v0, v3, Limc;->c:J

    .line 2399
    .line 2400
    monitor-exit v3
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 2401
    iget-object v0, v3, Limc;->g:Ljava/util/ArrayDeque;

    .line 2402
    .line 2403
    invoke-virtual {v0}, Ljava/util/ArrayDeque;->clear()V

    .line 2404
    .line 2405
    .line 2406
    goto/16 :goto_11

    .line 2407
    .line 2408
    :goto_e
    :try_start_3
    monitor-exit v3
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 2409
    throw v0

    .line 2410
    :catchall_1
    move-exception v0

    .line 2411
    goto :goto_e

    .line 2412
    :cond_38
    sget-object v3, Lime;->e:Lime;

    .line 2413
    .line 2414
    if-ne v3, v1, :cond_3c

    .line 2415
    .line 2416
    iget-object v0, v0, Limd;->g:Limc;

    .line 2417
    .line 2418
    const/16 v33, 0x0

    .line 2419
    .line 2420
    aget-object v1, p2, v33

    .line 2421
    .line 2422
    check-cast v1, Lmkk;

    .line 2423
    .line 2424
    if-nez v1, :cond_39

    .line 2425
    .line 2426
    const/4 v2, 0x0

    .line 2427
    goto :goto_f

    .line 2428
    :cond_39
    iget-object v2, v1, Lmkk;->d:Laaxu;

    .line 2429
    .line 2430
    invoke-interface {v2}, Laaxu;->size()I

    .line 2431
    .line 2432
    .line 2433
    move-result v2

    .line 2434
    :goto_f
    const/4 v11, -0x1

    .line 2435
    invoke-static {v1, v11, v2}, Limc;->e(Lmkk;II)Ljava/util/List;

    .line 2436
    .line 2437
    .line 2438
    move-result-object v1

    .line 2439
    invoke-static {v1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 2440
    .line 2441
    .line 2442
    move-result-object v2

    .line 2443
    new-instance v3, Lgts;

    .line 2444
    .line 2445
    const/16 v4, 0x12

    .line 2446
    .line 2447
    invoke-direct {v3, v4}, Lgts;-><init>(I)V

    .line 2448
    .line 2449
    .line 2450
    invoke-interface {v2, v3}, Lj$/util/stream/Stream;->anyMatch(Ljava/util/function/Predicate;)Z

    .line 2451
    .line 2452
    .line 2453
    move-result v2

    .line 2454
    if-eqz v2, :cond_3a

    .line 2455
    .line 2456
    iget-object v2, v0, Limc;->b:Lqhs;

    .line 2457
    .line 2458
    const-string v3, "Mozc.EmojiZeroQuerySuggestionProposed"

    .line 2459
    .line 2460
    invoke-interface {v2, v3}, Lqhs;->c(Ljava/lang/String;)V

    .line 2461
    .line 2462
    .line 2463
    :cond_3a
    sget-object v2, Lpag;->a:Lomh;

    .line 2464
    .line 2465
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    .line 2466
    .line 2467
    .line 2468
    move-result-object v2

    .line 2469
    check-cast v2, Ljava/lang/Long;

    .line 2470
    .line 2471
    invoke-virtual {v2}, Ljava/lang/Long;->intValue()I

    .line 2472
    .line 2473
    .line 2474
    move-result v2

    .line 2475
    sget-object v3, Lxsn;->a:Lxsn;

    .line 2476
    .line 2477
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    .line 2478
    .line 2479
    .line 2480
    move-result-object v3

    .line 2481
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 2482
    .line 2483
    .line 2484
    move-result v4

    .line 2485
    if-lt v4, v2, :cond_3b

    .line 2486
    .line 2487
    const/4 v9, 0x0

    .line 2488
    invoke-interface {v1, v9, v2}, Ljava/util/List;->subList(II)Ljava/util/List;

    .line 2489
    .line 2490
    .line 2491
    move-result-object v1

    .line 2492
    :cond_3b
    invoke-virtual {v3, v1}, Laawz;->bq(Ljava/lang/Iterable;)V

    .line 2493
    .line 2494
    .line 2495
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 2496
    .line 2497
    .line 2498
    move-result-object v1

    .line 2499
    check-cast v1, Lxsn;

    .line 2500
    .line 2501
    sget-object v2, Lxqz;->a:Lxqz;

    .line 2502
    .line 2503
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 2504
    .line 2505
    .line 2506
    move-result-object v2

    .line 2507
    invoke-virtual {v2}, Laawz;->O()V

    .line 2508
    .line 2509
    .line 2510
    iget-object v3, v2, Laawz;->b:Laaxe;

    .line 2511
    .line 2512
    check-cast v3, Lxqz;

    .line 2513
    .line 2514
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2515
    .line 2516
    .line 2517
    iput-object v1, v3, Lxqz;->k:Lxsn;

    .line 2518
    .line 2519
    iget v1, v3, Lxqz;->b:I

    .line 2520
    .line 2521
    or-int/lit8 v1, v1, 0x20

    .line 2522
    .line 2523
    iput v1, v3, Lxqz;->b:I

    .line 2524
    .line 2525
    const/16 v1, 0x29

    .line 2526
    .line 2527
    invoke-virtual {v0, v2, v1}, Limc;->k(Laawz;I)V

    .line 2528
    .line 2529
    .line 2530
    goto/16 :goto_11

    .line 2531
    .line 2532
    :cond_3c
    sget-object v3, Lime;->f:Lime;

    .line 2533
    .line 2534
    if-ne v3, v1, :cond_41

    .line 2535
    .line 2536
    iget-object v0, v0, Limd;->g:Limc;

    .line 2537
    .line 2538
    const/16 v33, 0x0

    .line 2539
    .line 2540
    aget-object v1, p2, v33

    .line 2541
    .line 2542
    check-cast v1, Limb;

    .line 2543
    .line 2544
    iget-object v2, v0, Limc;->g:Ljava/util/ArrayDeque;

    .line 2545
    .line 2546
    invoke-virtual {v2}, Ljava/util/ArrayDeque;->isEmpty()Z

    .line 2547
    .line 2548
    .line 2549
    move-result v3

    .line 2550
    if-eqz v3, :cond_3d

    .line 2551
    .line 2552
    const/4 v3, 0x0

    .line 2553
    goto :goto_10

    .line 2554
    :cond_3d
    invoke-virtual {v2}, Ljava/util/ArrayDeque;->getLast()Ljava/lang/Object;

    .line 2555
    .line 2556
    .line 2557
    move-result-object v3

    .line 2558
    check-cast v3, Lxwu;

    .line 2559
    .line 2560
    :goto_10
    if-eqz v3, :cond_40

    .line 2561
    .line 2562
    sget-object v4, Lxwv;->a:Lxwv;

    .line 2563
    .line 2564
    invoke-virtual {v4}, Laaxe;->n()Laawz;

    .line 2565
    .line 2566
    .line 2567
    move-result-object v4

    .line 2568
    invoke-virtual {v4}, Laawz;->O()V

    .line 2569
    .line 2570
    .line 2571
    iget-object v5, v4, Laawz;->b:Laaxe;

    .line 2572
    .line 2573
    check-cast v5, Lxwv;

    .line 2574
    .line 2575
    const-string v6, "ja_JP"

    .line 2576
    .line 2577
    invoke-static {v6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2578
    .line 2579
    .line 2580
    iget v7, v5, Lxwv;->b:I

    .line 2581
    .line 2582
    const/16 v30, 0x1

    .line 2583
    .line 2584
    or-int/lit8 v7, v7, 0x1

    .line 2585
    .line 2586
    iput v7, v5, Lxwv;->b:I

    .line 2587
    .line 2588
    iput-object v6, v5, Lxwv;->c:Ljava/lang/String;

    .line 2589
    .line 2590
    invoke-virtual {v3}, Laaxe;->q()Laawz;

    .line 2591
    .line 2592
    .line 2593
    move-result-object v5

    .line 2594
    sget-object v6, Lxpk;->a:Lxpk;

    .line 2595
    .line 2596
    invoke-virtual {v6}, Laaxe;->n()Laawz;

    .line 2597
    .line 2598
    .line 2599
    move-result-object v6

    .line 2600
    invoke-virtual {v6}, Laawz;->O()V

    .line 2601
    .line 2602
    .line 2603
    iget-object v7, v6, Laawz;->b:Laaxe;

    .line 2604
    .line 2605
    check-cast v7, Lxpk;

    .line 2606
    .line 2607
    iget v8, v7, Lxpk;->b:I

    .line 2608
    .line 2609
    or-int/lit16 v8, v8, 0x100

    .line 2610
    .line 2611
    iput v8, v7, Lxpk;->b:I

    .line 2612
    .line 2613
    const/4 v9, 0x0

    .line 2614
    iput v9, v7, Lxpk;->k:I

    .line 2615
    .line 2616
    invoke-virtual {v6}, Laawz;->O()V

    .line 2617
    .line 2618
    .line 2619
    iget-object v7, v6, Laawz;->b:Laaxe;

    .line 2620
    .line 2621
    check-cast v7, Lxpk;

    .line 2622
    .line 2623
    iget v8, v7, Lxpk;->b:I

    .line 2624
    .line 2625
    or-int/lit16 v8, v8, 0x80

    .line 2626
    .line 2627
    iput v8, v7, Lxpk;->b:I

    .line 2628
    .line 2629
    iput v9, v7, Lxpk;->j:I

    .line 2630
    .line 2631
    invoke-virtual {v5}, Laawz;->O()V

    .line 2632
    .line 2633
    .line 2634
    iget-object v7, v5, Laawz;->b:Laaxe;

    .line 2635
    .line 2636
    check-cast v7, Lxwu;

    .line 2637
    .line 2638
    invoke-virtual {v6}, Laawz;->J()Laaxe;

    .line 2639
    .line 2640
    .line 2641
    move-result-object v6

    .line 2642
    check-cast v6, Lxpk;

    .line 2643
    .line 2644
    invoke-static {v6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2645
    .line 2646
    .line 2647
    iput-object v6, v7, Lxwu;->g:Lxpk;

    .line 2648
    .line 2649
    iget v6, v7, Lxwu;->b:I

    .line 2650
    .line 2651
    or-int/lit8 v6, v6, 0x20

    .line 2652
    .line 2653
    iput v6, v7, Lxwu;->b:I

    .line 2654
    .line 2655
    invoke-virtual {v5}, Laawz;->I()Laawz;

    .line 2656
    .line 2657
    .line 2658
    move-result-object v6

    .line 2659
    invoke-virtual {v6}, Laawz;->O()V

    .line 2660
    .line 2661
    .line 2662
    iget-object v7, v6, Laawz;->b:Laaxe;

    .line 2663
    .line 2664
    check-cast v7, Lxwu;

    .line 2665
    .line 2666
    iget v8, v7, Lxwu;->b:I

    .line 2667
    .line 2668
    const/high16 v9, 0x40000

    .line 2669
    .line 2670
    or-int/2addr v8, v9

    .line 2671
    iput v8, v7, Lxwu;->b:I

    .line 2672
    .line 2673
    const/4 v9, 0x1

    .line 2674
    iput-boolean v9, v7, Lxwu;->q:Z

    .line 2675
    .line 2676
    iget v3, v3, Lxwu;->e:I

    .line 2677
    .line 2678
    const/16 v28, -0x1

    .line 2679
    .line 2680
    add-int/lit8 v3, v3, -0x1

    .line 2681
    .line 2682
    const/4 v9, 0x0

    .line 2683
    invoke-static {v9, v3}, Ljava/lang/Math;->max(II)I

    .line 2684
    .line 2685
    .line 2686
    move-result v3

    .line 2687
    invoke-virtual {v6}, Laawz;->O()V

    .line 2688
    .line 2689
    .line 2690
    iget-object v7, v6, Laawz;->b:Laaxe;

    .line 2691
    .line 2692
    check-cast v7, Lxwu;

    .line 2693
    .line 2694
    iget v8, v7, Lxwu;->b:I

    .line 2695
    .line 2696
    const/16 v29, 0x2

    .line 2697
    .line 2698
    or-int/lit8 v8, v8, 0x2

    .line 2699
    .line 2700
    iput v8, v7, Lxwu;->b:I

    .line 2701
    .line 2702
    iput v3, v7, Lxwu;->e:I

    .line 2703
    .line 2704
    sget-object v3, Limb;->b:Limb;

    .line 2705
    .line 2706
    if-ne v1, v3, :cond_3e

    .line 2707
    .line 2708
    invoke-virtual {v6}, Laawz;->O()V

    .line 2709
    .line 2710
    .line 2711
    iget-object v1, v6, Laawz;->b:Laaxe;

    .line 2712
    .line 2713
    check-cast v1, Lxwu;

    .line 2714
    .line 2715
    iget v3, v1, Lxwu;->c:I

    .line 2716
    .line 2717
    or-int/lit16 v3, v3, 0x100

    .line 2718
    .line 2719
    iput v3, v1, Lxwu;->c:I

    .line 2720
    .line 2721
    const/4 v9, 0x1

    .line 2722
    iput-boolean v9, v1, Lxwu;->C:Z

    .line 2723
    .line 2724
    :cond_3e
    sget-object v1, Lxqz;->a:Lxqz;

    .line 2725
    .line 2726
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 2727
    .line 2728
    .line 2729
    move-result-object v1

    .line 2730
    invoke-virtual {v1}, Laawz;->O()V

    .line 2731
    .line 2732
    .line 2733
    iget-object v3, v1, Laawz;->b:Laaxe;

    .line 2734
    .line 2735
    check-cast v3, Lxqz;

    .line 2736
    .line 2737
    invoke-virtual {v6}, Laawz;->J()Laaxe;

    .line 2738
    .line 2739
    .line 2740
    move-result-object v6

    .line 2741
    check-cast v6, Lxwu;

    .line 2742
    .line 2743
    invoke-static {v6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2744
    .line 2745
    .line 2746
    iput-object v6, v3, Lxqz;->i:Lxwu;

    .line 2747
    .line 2748
    iget v6, v3, Lxqz;->b:I

    .line 2749
    .line 2750
    const/16 v29, 0x2

    .line 2751
    .line 2752
    or-int/lit8 v6, v6, 0x2

    .line 2753
    .line 2754
    iput v6, v3, Lxqz;->b:I

    .line 2755
    .line 2756
    invoke-virtual {v1}, Laawz;->O()V

    .line 2757
    .line 2758
    .line 2759
    iget-object v3, v1, Laawz;->b:Laaxe;

    .line 2760
    .line 2761
    check-cast v3, Lxqz;

    .line 2762
    .line 2763
    invoke-virtual {v5}, Laawz;->J()Laaxe;

    .line 2764
    .line 2765
    .line 2766
    move-result-object v5

    .line 2767
    check-cast v5, Lxwu;

    .line 2768
    .line 2769
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2770
    .line 2771
    .line 2772
    iput-object v5, v3, Lxqz;->t:Lxwu;

    .line 2773
    .line 2774
    iget v5, v3, Lxqz;->b:I

    .line 2775
    .line 2776
    const/high16 v6, 0x40000

    .line 2777
    .line 2778
    or-int/2addr v5, v6

    .line 2779
    iput v5, v3, Lxqz;->b:I

    .line 2780
    .line 2781
    invoke-virtual {v1}, Laawz;->O()V

    .line 2782
    .line 2783
    .line 2784
    iget-object v3, v1, Laawz;->b:Laaxe;

    .line 2785
    .line 2786
    check-cast v3, Lxqz;

    .line 2787
    .line 2788
    invoke-virtual {v4}, Laawz;->J()Laaxe;

    .line 2789
    .line 2790
    .line 2791
    move-result-object v4

    .line 2792
    check-cast v4, Lxwv;

    .line 2793
    .line 2794
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2795
    .line 2796
    .line 2797
    iput-object v4, v3, Lxqz;->A:Lxwv;

    .line 2798
    .line 2799
    iget v4, v3, Lxqz;->b:I

    .line 2800
    .line 2801
    or-int v4, v4, v21

    .line 2802
    .line 2803
    iput v4, v3, Lxqz;->b:I

    .line 2804
    .line 2805
    const/16 v3, 0x1a

    .line 2806
    .line 2807
    invoke-virtual {v0, v1, v3}, Limc;->k(Laawz;I)V

    .line 2808
    .line 2809
    .line 2810
    iget-object v0, v1, Laawz;->b:Laaxe;

    .line 2811
    .line 2812
    check-cast v0, Lxqz;

    .line 2813
    .line 2814
    iget-object v0, v0, Lxqz;->i:Lxwu;

    .line 2815
    .line 2816
    if-nez v0, :cond_3f

    .line 2817
    .line 2818
    sget-object v0, Lxwu;->a:Lxwu;

    .line 2819
    .line 2820
    :cond_3f
    invoke-virtual {v2}, Ljava/util/ArrayDeque;->pollLast()Ljava/lang/Object;

    .line 2821
    .line 2822
    .line 2823
    iget v1, v0, Lxwu;->e:I

    .line 2824
    .line 2825
    if-eqz v1, :cond_40

    .line 2826
    .line 2827
    invoke-virtual {v2, v0}, Ljava/util/ArrayDeque;->addLast(Ljava/lang/Object;)V

    .line 2828
    .line 2829
    .line 2830
    :cond_40
    :goto_11
    const/16 v30, 0x1

    .line 2831
    .line 2832
    goto :goto_12

    .line 2833
    :cond_41
    sget-object v3, Lime;->d:Lime;

    .line 2834
    .line 2835
    const/16 v33, 0x0

    .line 2836
    .line 2837
    if-ne v3, v1, :cond_45

    .line 2838
    .line 2839
    aget-object v1, p2, v33

    .line 2840
    .line 2841
    if-nez v1, :cond_42

    .line 2842
    .line 2843
    sget-object v0, Limd;->f:Lxhg;

    .line 2844
    .line 2845
    sget-object v1, Lood;->a:Lood;

    .line 2846
    .line 2847
    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 2848
    .line 2849
    .line 2850
    move-result-object v0

    .line 2851
    const-string v1, "com/google/android/apps/inputmethod/libs/mozc/metrics/MozcClearcutMetricsProcessorHelper"

    .line 2852
    .line 2853
    const-string v3, "doProcessMetrics"

    .line 2854
    .line 2855
    const/16 v4, 0x61

    .line 2856
    .line 2857
    invoke-interface {v0, v1, v3, v4, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 2858
    .line 2859
    .line 2860
    move-result-object v0

    .line 2861
    check-cast v0, Lxhd;

    .line 2862
    .line 2863
    const-string v1, "the 0th argument is null!"

    .line 2864
    .line 2865
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 2866
    .line 2867
    .line 2868
    goto :goto_13

    .line 2869
    :cond_42
    const/16 v30, 0x1

    .line 2870
    .line 2871
    aget-object v3, p2, v30

    .line 2872
    .line 2873
    if-nez v3, :cond_43

    .line 2874
    .line 2875
    sget-object v0, Limd;->f:Lxhg;

    .line 2876
    .line 2877
    sget-object v1, Lood;->a:Lood;

    .line 2878
    .line 2879
    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 2880
    .line 2881
    .line 2882
    move-result-object v0

    .line 2883
    const-string v1, "com/google/android/apps/inputmethod/libs/mozc/metrics/MozcClearcutMetricsProcessorHelper"

    .line 2884
    .line 2885
    const-string v3, "doProcessMetrics"

    .line 2886
    .line 2887
    const/16 v4, 0x65

    .line 2888
    .line 2889
    invoke-interface {v0, v1, v3, v4, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 2890
    .line 2891
    .line 2892
    move-result-object v0

    .line 2893
    check-cast v0, Lxhd;

    .line 2894
    .line 2895
    const-string v1, "the 1th argument is null!"

    .line 2896
    .line 2897
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 2898
    .line 2899
    .line 2900
    goto :goto_13

    .line 2901
    :cond_43
    iget-object v0, v0, Limd;->g:Limc;

    .line 2902
    .line 2903
    check-cast v1, Ljava/lang/Number;

    .line 2904
    .line 2905
    invoke-virtual {v1}, Ljava/lang/Number;->intValue()I

    .line 2906
    .line 2907
    .line 2908
    move-result v1

    .line 2909
    const/16 v30, 0x1

    .line 2910
    .line 2911
    aget-object v2, p2, v30

    .line 2912
    .line 2913
    check-cast v2, Ljava/lang/Number;

    .line 2914
    .line 2915
    invoke-virtual {v2}, Ljava/lang/Number;->intValue()I

    .line 2916
    .line 2917
    .line 2918
    move-result v2

    .line 2919
    iput v1, v0, Limc;->e:I

    .line 2920
    .line 2921
    iput v2, v0, Limc;->f:I

    .line 2922
    .line 2923
    if-nez v1, :cond_44

    .line 2924
    .line 2925
    add-int/lit8 v2, v2, 0x1

    .line 2926
    .line 2927
    iput v2, v0, Limc;->d:I

    .line 2928
    .line 2929
    iget-object v0, v0, Limc;->b:Lqhs;

    .line 2930
    .line 2931
    const-string v1, "Mozc.CandOnDefaultVisibleRow"

    .line 2932
    .line 2933
    invoke-interface {v0, v1, v2}, Lqhs;->d(Ljava/lang/String;I)V

    .line 2934
    .line 2935
    .line 2936
    :cond_44
    :goto_12
    move/from16 v8, v30

    .line 2937
    .line 2938
    goto :goto_14

    .line 2939
    :cond_45
    sget-object v0, Limd;->f:Lxhg;

    .line 2940
    .line 2941
    sget-object v3, Lood;->a:Lood;

    .line 2942
    .line 2943
    invoke-virtual {v0, v3}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 2944
    .line 2945
    .line 2946
    move-result-object v0

    .line 2947
    const-string v3, "com/google/android/apps/inputmethod/libs/mozc/metrics/MozcClearcutMetricsProcessorHelper"

    .line 2948
    .line 2949
    const-string v4, "doProcessMetrics"

    .line 2950
    .line 2951
    const/16 v5, 0x6b

    .line 2952
    .line 2953
    invoke-interface {v0, v3, v4, v5, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 2954
    .line 2955
    .line 2956
    move-result-object v0

    .line 2957
    check-cast v0, Lxhd;

    .line 2958
    .line 2959
    const-string v2, "unhandled metricsType: %s"

    .line 2960
    .line 2961
    invoke-interface {v0, v2, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 2962
    .line 2963
    .line 2964
    :goto_13
    move/from16 v8, v33

    .line 2965
    .line 2966
    :goto_14
    return v8
.end method
