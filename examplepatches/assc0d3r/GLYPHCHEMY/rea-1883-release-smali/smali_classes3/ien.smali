.class public final Lien;
.super Lqhj;
.source "PG"


# static fields
.field public static final a:[Lqic;

.field private static final f:Lxhg;


# instance fields
.field private final g:Liem;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    const/4 v0, 0x5

    .line 2
    new-array v0, v0, [Lqic;

    .line 3
    .line 4
    const/4 v1, 0x0

    .line 5
    sget-object v2, Lpjs;->f:Lpjs;

    .line 6
    .line 7
    aput-object v2, v0, v1

    .line 8
    .line 9
    const/4 v1, 0x1

    .line 10
    sget-object v2, Lrlj;->d:Lrlj;

    .line 11
    .line 12
    aput-object v2, v0, v1

    .line 13
    .line 14
    const/4 v1, 0x2

    .line 15
    sget-object v2, Lrlj;->c:Lrlj;

    .line 16
    .line 17
    aput-object v2, v0, v1

    .line 18
    .line 19
    const/4 v1, 0x3

    .line 20
    sget-object v2, Lrlj;->b:Lrlj;

    .line 21
    .line 22
    aput-object v2, v0, v1

    .line 23
    .line 24
    const/4 v1, 0x4

    .line 25
    sget-object v2, Lrlj;->a:Lrlj;

    .line 26
    .line 27
    aput-object v2, v0, v1

    .line 28
    .line 29
    sput-object v0, Lien;->a:[Lqic;

    .line 30
    .line 31
    const-string v0, "com/google/android/apps/inputmethod/libs/keyhound/StylusKeyhoundMetricsProcessorHelper"

    .line 32
    .line 33
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 34
    .line 35
    .line 36
    move-result-object v0

    .line 37
    sput-object v0, Lien;->f:Lxhg;

    .line 38
    .line 39
    return-void
.end method

.method public constructor <init>(Liem;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Lqhj;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lien;->g:Liem;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a()[Lqic;
    .locals 0

    .line 1
    sget-object p0, Lien;->a:[Lqic;

    .line 2
    .line 3
    return-object p0
.end method

.method protected final b(Lqic;[Ljava/lang/Object;)Z
    .locals 20

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    sget-object v2, Lpjs;->f:Lpjs;

    .line 6
    .line 7
    const/4 v3, 0x1

    .line 8
    const/4 v4, 0x0

    .line 9
    if-ne v2, v1, :cond_0

    .line 10
    .line 11
    iget-object v0, v0, Lien;->g:Liem;

    .line 12
    .line 13
    aget-object v1, p2, v4

    .line 14
    .line 15
    check-cast v1, Lxtk;

    .line 16
    .line 17
    invoke-virtual {v0}, Liem;->e()V

    .line 18
    .line 19
    .line 20
    goto/16 :goto_4

    .line 21
    .line 22
    :cond_0
    sget-object v2, Lrlj;->d:Lrlj;

    .line 23
    .line 24
    const-string v5, "the 4th argument is null!"

    .line 25
    .line 26
    const-string v6, "the 3th argument is null!"

    .line 27
    .line 28
    const/4 v7, 0x6

    .line 29
    const/4 v8, 0x5

    .line 30
    const/16 v9, 0x8

    .line 31
    .line 32
    const/4 v10, 0x3

    .line 33
    const/4 v11, 0x2

    .line 34
    const/4 v12, 0x4

    .line 35
    const-string v13, "doProcessMetrics"

    .line 36
    .line 37
    const-string v14, "com/google/android/apps/inputmethod/libs/keyhound/StylusKeyhoundMetricsProcessorHelper"

    .line 38
    .line 39
    const-string v15, "StylusKeyhoundMetricsProcessorHelper.java"

    .line 40
    .line 41
    if-ne v2, v1, :cond_10

    .line 42
    .line 43
    aget-object v1, p2, v3

    .line 44
    .line 45
    if-nez v1, :cond_1

    .line 46
    .line 47
    sget-object v0, Lien;->f:Lxhg;

    .line 48
    .line 49
    sget-object v1, Lood;->a:Lood;

    .line 50
    .line 51
    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 52
    .line 53
    .line 54
    move-result-object v0

    .line 55
    const/16 v1, 0x27

    .line 56
    .line 57
    invoke-interface {v0, v14, v13, v1, v15}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 58
    .line 59
    .line 60
    move-result-object v0

    .line 61
    check-cast v0, Lxhd;

    .line 62
    .line 63
    const-string v1, "the 1th argument is null!"

    .line 64
    .line 65
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 66
    .line 67
    .line 68
    goto :goto_0

    .line 69
    :cond_1
    aget-object v2, p2, v10

    .line 70
    .line 71
    if-nez v2, :cond_2

    .line 72
    .line 73
    sget-object v0, Lien;->f:Lxhg;

    .line 74
    .line 75
    sget-object v1, Lood;->a:Lood;

    .line 76
    .line 77
    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 78
    .line 79
    .line 80
    move-result-object v0

    .line 81
    const/16 v1, 0x2b

    .line 82
    .line 83
    invoke-interface {v0, v14, v13, v1, v15}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 84
    .line 85
    .line 86
    move-result-object v0

    .line 87
    check-cast v0, Lxhd;

    .line 88
    .line 89
    invoke-interface {v0, v6}, Lxhd;->t(Ljava/lang/String;)V

    .line 90
    .line 91
    .line 92
    goto :goto_0

    .line 93
    :cond_2
    aget-object v2, p2, v12

    .line 94
    .line 95
    if-nez v2, :cond_3

    .line 96
    .line 97
    sget-object v0, Lien;->f:Lxhg;

    .line 98
    .line 99
    sget-object v1, Lood;->a:Lood;

    .line 100
    .line 101
    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 102
    .line 103
    .line 104
    move-result-object v0

    .line 105
    const/16 v1, 0x2f

    .line 106
    .line 107
    invoke-interface {v0, v14, v13, v1, v15}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 108
    .line 109
    .line 110
    move-result-object v0

    .line 111
    check-cast v0, Lxhd;

    .line 112
    .line 113
    invoke-interface {v0, v5}, Lxhd;->t(Ljava/lang/String;)V

    .line 114
    .line 115
    .line 116
    goto :goto_0

    .line 117
    :cond_3
    aget-object v2, p2, v9

    .line 118
    .line 119
    if-nez v2, :cond_4

    .line 120
    .line 121
    sget-object v0, Lien;->f:Lxhg;

    .line 122
    .line 123
    sget-object v1, Lood;->a:Lood;

    .line 124
    .line 125
    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 126
    .line 127
    .line 128
    move-result-object v0

    .line 129
    const/16 v1, 0x33

    .line 130
    .line 131
    invoke-interface {v0, v14, v13, v1, v15}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 132
    .line 133
    .line 134
    move-result-object v0

    .line 135
    check-cast v0, Lxhd;

    .line 136
    .line 137
    const-string v1, "the 8th argument is null!"

    .line 138
    .line 139
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 140
    .line 141
    .line 142
    :goto_0
    move v3, v4

    .line 143
    return v3

    .line 144
    :cond_4
    iget-object v0, v0, Lien;->g:Liem;

    .line 145
    .line 146
    aget-object v2, p2, v4

    .line 147
    .line 148
    invoke-static {v2}, Laov$$ExternalSyntheticApiModelOutline0;->m(Ljava/lang/Object;)Landroid/view/inputmethod/HandwritingGesture;

    .line 149
    .line 150
    .line 151
    move-result-object v2

    .line 152
    check-cast v1, Ljava/lang/Number;

    .line 153
    .line 154
    invoke-virtual {v1}, Ljava/lang/Number;->intValue()I

    .line 155
    .line 156
    .line 157
    aget-object v1, p2, v11

    .line 158
    .line 159
    check-cast v1, Lmqo;

    .line 160
    .line 161
    aget-object v5, p2, v10

    .line 162
    .line 163
    check-cast v5, Ljava/lang/Boolean;

    .line 164
    .line 165
    invoke-virtual {v5}, Ljava/lang/Boolean;->booleanValue()Z

    .line 166
    .line 167
    .line 168
    move-result v5

    .line 169
    aget-object v6, p2, v12

    .line 170
    .line 171
    check-cast v6, Ljava/lang/Boolean;

    .line 172
    .line 173
    invoke-virtual {v6}, Ljava/lang/Boolean;->booleanValue()Z

    .line 174
    .line 175
    .line 176
    move-result v6

    .line 177
    aget-object v13, p2, v8

    .line 178
    .line 179
    check-cast v13, Ljava/util/ArrayList;

    .line 180
    .line 181
    aget-object v14, p2, v7

    .line 182
    .line 183
    check-cast v14, Lpgo;

    .line 184
    .line 185
    const/4 v14, 0x7

    .line 186
    aget-object v15, p2, v14

    .line 187
    .line 188
    check-cast v15, Lpgo;

    .line 189
    .line 190
    aget-object v15, p2, v9

    .line 191
    .line 192
    check-cast v15, Ljava/lang/Number;

    .line 193
    .line 194
    invoke-virtual {v15}, Ljava/lang/Number;->intValue()I

    .line 195
    .line 196
    .line 197
    iget-object v0, v0, Liem;->d:Laawz;

    .line 198
    .line 199
    if-eqz v0, :cond_f

    .line 200
    .line 201
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 202
    .line 203
    .line 204
    move-result v15

    .line 205
    move/from16 v16, v3

    .line 206
    .line 207
    move v3, v4

    .line 208
    :goto_1
    if-ge v3, v15, :cond_5

    .line 209
    .line 210
    invoke-interface {v1, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 211
    .line 212
    .line 213
    move-result-object v17

    .line 214
    check-cast v17, Lmqn;

    .line 215
    .line 216
    move/from16 v18, v4

    .line 217
    .line 218
    invoke-static/range {v17 .. v17}, Liem;->d(Lmqn;)Lzaj;

    .line 219
    .line 220
    .line 221
    move-result-object v4

    .line 222
    invoke-virtual {v0, v4}, Laawz;->bI(Lzaj;)V

    .line 223
    .line 224
    .line 225
    add-int/lit8 v3, v3, 0x1

    .line 226
    .line 227
    move/from16 v4, v18

    .line 228
    .line 229
    goto :goto_1

    .line 230
    :cond_5
    move/from16 v18, v4

    .line 231
    .line 232
    sget-object v1, Lzaf;->a:Lzaf;

    .line 233
    .line 234
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 235
    .line 236
    .line 237
    move-result-object v1

    .line 238
    invoke-static {v2}, Laov$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/inputmethod/HandwritingGesture;)Ljava/lang/String;

    .line 239
    .line 240
    .line 241
    move-result-object v3

    .line 242
    if-eqz v3, :cond_6

    .line 243
    .line 244
    invoke-virtual {v1}, Laawz;->O()V

    .line 245
    .line 246
    .line 247
    iget-object v4, v1, Laawz;->b:Laaxe;

    .line 248
    .line 249
    check-cast v4, Lzaf;

    .line 250
    .line 251
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 252
    .line 253
    .line 254
    iget v15, v4, Lzaf;->b:I

    .line 255
    .line 256
    or-int/2addr v15, v11

    .line 257
    iput v15, v4, Lzaf;->b:I

    .line 258
    .line 259
    iput-object v3, v4, Lzaf;->d:Ljava/lang/String;

    .line 260
    .line 261
    :cond_6
    invoke-interface {v13}, Ljava/util/List;->size()I

    .line 262
    .line 263
    .line 264
    move-result v3

    .line 265
    move/from16 v4, v18

    .line 266
    .line 267
    :goto_2
    if-ge v4, v3, :cond_8

    .line 268
    .line 269
    invoke-interface {v13, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 270
    .line 271
    .line 272
    move-result-object v15

    .line 273
    check-cast v15, Landroid/graphics/RectF;

    .line 274
    .line 275
    invoke-static {v15}, Liem;->c(Landroid/graphics/RectF;)Lzad;

    .line 276
    .line 277
    .line 278
    move-result-object v15

    .line 279
    invoke-virtual {v1}, Laawz;->O()V

    .line 280
    .line 281
    .line 282
    move/from16 v17, v7

    .line 283
    .line 284
    iget-object v7, v1, Laawz;->b:Laaxe;

    .line 285
    .line 286
    check-cast v7, Lzaf;

    .line 287
    .line 288
    invoke-static {v15}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 289
    .line 290
    .line 291
    move/from16 v19, v8

    .line 292
    .line 293
    iget-object v8, v7, Lzaf;->f:Laaxu;

    .line 294
    .line 295
    invoke-interface {v8}, Laaxu;->c()Z

    .line 296
    .line 297
    .line 298
    move-result v18

    .line 299
    if-nez v18, :cond_7

    .line 300
    .line 301
    invoke-static {v8}, Laaxe;->E(Laaxu;)Laaxu;

    .line 302
    .line 303
    .line 304
    move-result-object v8

    .line 305
    iput-object v8, v7, Lzaf;->f:Laaxu;

    .line 306
    .line 307
    :cond_7
    iget-object v7, v7, Lzaf;->f:Laaxu;

    .line 308
    .line 309
    invoke-interface {v7, v15}, Laaxu;->add(Ljava/lang/Object;)Z

    .line 310
    .line 311
    .line 312
    add-int/lit8 v4, v4, 0x1

    .line 313
    .line 314
    move/from16 v7, v17

    .line 315
    .line 316
    move/from16 v8, v19

    .line 317
    .line 318
    goto :goto_2

    .line 319
    :cond_8
    move/from16 v17, v7

    .line 320
    .line 321
    move/from16 v19, v8

    .line 322
    .line 323
    invoke-virtual {v1}, Laawz;->O()V

    .line 324
    .line 325
    .line 326
    iget-object v3, v1, Laawz;->b:Laaxe;

    .line 327
    .line 328
    check-cast v3, Lzaf;

    .line 329
    .line 330
    iget v4, v3, Lzaf;->b:I

    .line 331
    .line 332
    or-int/2addr v4, v12

    .line 333
    iput v4, v3, Lzaf;->b:I

    .line 334
    .line 335
    iput-boolean v5, v3, Lzaf;->e:Z

    .line 336
    .line 337
    invoke-static {v2}, Laov$$ExternalSyntheticApiModelOutline0;->m$3(Ljava/lang/Object;)Z

    .line 338
    .line 339
    .line 340
    move-result v3

    .line 341
    if-eqz v3, :cond_a

    .line 342
    .line 343
    invoke-static {v2}, Laov$$ExternalSyntheticApiModelOutline0;->m(Ljava/lang/Object;)Landroid/view/inputmethod/InsertGesture;

    .line 344
    .line 345
    .line 346
    move-result-object v2

    .line 347
    invoke-static {v2}, Laov$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/inputmethod/InsertGesture;)Ljava/lang/String;

    .line 348
    .line 349
    .line 350
    move-result-object v2

    .line 351
    const-string v3, "\n"

    .line 352
    .line 353
    invoke-virtual {v2, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 354
    .line 355
    .line 356
    move-result v2

    .line 357
    if-eqz v2, :cond_9

    .line 358
    .line 359
    move/from16 v7, v19

    .line 360
    .line 361
    goto :goto_3

    .line 362
    :cond_9
    move v7, v14

    .line 363
    goto :goto_3

    .line 364
    :cond_a
    invoke-static {v2}, Laov$$ExternalSyntheticApiModelOutline0;->m$4(Ljava/lang/Object;)Z

    .line 365
    .line 366
    .line 367
    move-result v3

    .line 368
    if-nez v3, :cond_e

    .line 369
    .line 370
    invoke-static {v2}, Laov$$ExternalSyntheticApiModelOutline0;->m$5(Ljava/lang/Object;)Z

    .line 371
    .line 372
    .line 373
    move-result v3

    .line 374
    if-nez v3, :cond_e

    .line 375
    .line 376
    invoke-static {v2}, Laov$$ExternalSyntheticApiModelOutline0;->m$6(Ljava/lang/Object;)Z

    .line 377
    .line 378
    .line 379
    move-result v3

    .line 380
    if-nez v3, :cond_d

    .line 381
    .line 382
    invoke-static {v2}, Laov$$ExternalSyntheticApiModelOutline0;->m(Ljava/lang/Object;)Z

    .line 383
    .line 384
    .line 385
    move-result v3

    .line 386
    if-nez v3, :cond_d

    .line 387
    .line 388
    invoke-static {v2}, Laov$$ExternalSyntheticApiModelOutline0;->m$1(Ljava/lang/Object;)Z

    .line 389
    .line 390
    .line 391
    move-result v3

    .line 392
    if-eqz v3, :cond_b

    .line 393
    .line 394
    move v7, v12

    .line 395
    goto :goto_3

    .line 396
    :cond_b
    invoke-static {v2}, Laov$$ExternalSyntheticApiModelOutline0;->m$2(Ljava/lang/Object;)Z

    .line 397
    .line 398
    .line 399
    move-result v2

    .line 400
    if-eqz v2, :cond_c

    .line 401
    .line 402
    move/from16 v7, v17

    .line 403
    .line 404
    goto :goto_3

    .line 405
    :cond_c
    move/from16 v7, v16

    .line 406
    .line 407
    goto :goto_3

    .line 408
    :cond_d
    move v7, v10

    .line 409
    goto :goto_3

    .line 410
    :cond_e
    move v7, v11

    .line 411
    :goto_3
    invoke-virtual {v1}, Laawz;->O()V

    .line 412
    .line 413
    .line 414
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 415
    .line 416
    check-cast v2, Lzaf;

    .line 417
    .line 418
    add-int/lit8 v7, v7, -0x1

    .line 419
    .line 420
    iput v7, v2, Lzaf;->c:I

    .line 421
    .line 422
    iget v3, v2, Lzaf;->b:I

    .line 423
    .line 424
    or-int/lit8 v3, v3, 0x1

    .line 425
    .line 426
    iput v3, v2, Lzaf;->b:I

    .line 427
    .line 428
    invoke-virtual {v1}, Laawz;->O()V

    .line 429
    .line 430
    .line 431
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 432
    .line 433
    check-cast v2, Lzaf;

    .line 434
    .line 435
    iget v3, v2, Lzaf;->b:I

    .line 436
    .line 437
    or-int/2addr v3, v9

    .line 438
    iput v3, v2, Lzaf;->b:I

    .line 439
    .line 440
    iput-boolean v6, v2, Lzaf;->g:Z

    .line 441
    .line 442
    invoke-virtual {v0}, Laawz;->O()V

    .line 443
    .line 444
    .line 445
    iget-object v0, v0, Laawz;->b:Laaxe;

    .line 446
    .line 447
    check-cast v0, Lzah;

    .line 448
    .line 449
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 450
    .line 451
    .line 452
    move-result-object v1

    .line 453
    check-cast v1, Lzaf;

    .line 454
    .line 455
    sget-object v2, Lzah;->a:Lzah;

    .line 456
    .line 457
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 458
    .line 459
    .line 460
    iput-object v1, v0, Lzah;->e:Lzaf;

    .line 461
    .line 462
    iget v1, v0, Lzah;->b:I

    .line 463
    .line 464
    or-int/2addr v1, v12

    .line 465
    iput v1, v0, Lzah;->b:I

    .line 466
    .line 467
    goto/16 :goto_7

    .line 468
    .line 469
    :cond_f
    :goto_4
    move/from16 v16, v3

    .line 470
    .line 471
    goto/16 :goto_7

    .line 472
    .line 473
    :cond_10
    move/from16 v16, v3

    .line 474
    .line 475
    move/from16 v18, v4

    .line 476
    .line 477
    move/from16 v17, v7

    .line 478
    .line 479
    move/from16 v19, v8

    .line 480
    .line 481
    sget-object v2, Lrlj;->c:Lrlj;

    .line 482
    .line 483
    const-string v3, "the 2th argument is null!"

    .line 484
    .line 485
    if-ne v2, v1, :cond_16

    .line 486
    .line 487
    aget-object v1, p2, v11

    .line 488
    .line 489
    if-nez v1, :cond_11

    .line 490
    .line 491
    sget-object v0, Lien;->f:Lxhg;

    .line 492
    .line 493
    sget-object v1, Lood;->a:Lood;

    .line 494
    .line 495
    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 496
    .line 497
    .line 498
    move-result-object v0

    .line 499
    const/16 v1, 0x3a

    .line 500
    .line 501
    invoke-interface {v0, v14, v13, v1, v15}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 502
    .line 503
    .line 504
    move-result-object v0

    .line 505
    check-cast v0, Lxhd;

    .line 506
    .line 507
    invoke-interface {v0, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 508
    .line 509
    .line 510
    goto/16 :goto_8

    .line 511
    .line 512
    :cond_11
    aget-object v2, p2, v12

    .line 513
    .line 514
    if-nez v2, :cond_12

    .line 515
    .line 516
    sget-object v0, Lien;->f:Lxhg;

    .line 517
    .line 518
    sget-object v1, Lood;->a:Lood;

    .line 519
    .line 520
    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 521
    .line 522
    .line 523
    move-result-object v0

    .line 524
    const/16 v1, 0x3e

    .line 525
    .line 526
    invoke-interface {v0, v14, v13, v1, v15}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 527
    .line 528
    .line 529
    move-result-object v0

    .line 530
    check-cast v0, Lxhd;

    .line 531
    .line 532
    invoke-interface {v0, v5}, Lxhd;->t(Ljava/lang/String;)V

    .line 533
    .line 534
    .line 535
    goto/16 :goto_8

    .line 536
    .line 537
    :cond_12
    iget-object v0, v0, Lien;->g:Liem;

    .line 538
    .line 539
    aget-object v2, p2, v18

    .line 540
    .line 541
    check-cast v2, Ljava/lang/String;

    .line 542
    .line 543
    aget-object v3, p2, v16

    .line 544
    .line 545
    check-cast v3, Lmqo;

    .line 546
    .line 547
    check-cast v1, Ljava/lang/Number;

    .line 548
    .line 549
    invoke-virtual {v1}, Ljava/lang/Number;->intValue()I

    .line 550
    .line 551
    .line 552
    move-result v1

    .line 553
    aget-object v4, p2, v10

    .line 554
    .line 555
    check-cast v4, Ljava/util/ArrayList;

    .line 556
    .line 557
    aget-object v5, p2, v12

    .line 558
    .line 559
    check-cast v5, Ljava/lang/Boolean;

    .line 560
    .line 561
    invoke-virtual {v5}, Ljava/lang/Boolean;->booleanValue()Z

    .line 562
    .line 563
    .line 564
    aget-object v5, p2, v19

    .line 565
    .line 566
    check-cast v5, Lpgo;

    .line 567
    .line 568
    aget-object v5, p2, v17

    .line 569
    .line 570
    check-cast v5, Ljava/util/ArrayList;

    .line 571
    .line 572
    iget-object v0, v0, Liem;->d:Laawz;

    .line 573
    .line 574
    if-eqz v0, :cond_1a

    .line 575
    .line 576
    iget-object v5, v0, Laawz;->b:Laaxe;

    .line 577
    .line 578
    check-cast v5, Lzah;

    .line 579
    .line 580
    iget-object v5, v5, Lzah;->c:Laaxu;

    .line 581
    .line 582
    invoke-interface {v5}, Laaxu;->size()I

    .line 583
    .line 584
    .line 585
    move-result v5

    .line 586
    sget-object v6, Lzae;->a:Lzae;

    .line 587
    .line 588
    invoke-virtual {v6}, Laaxe;->n()Laawz;

    .line 589
    .line 590
    .line 591
    move-result-object v6

    .line 592
    invoke-virtual {v6}, Laawz;->O()V

    .line 593
    .line 594
    .line 595
    iget-object v7, v6, Laawz;->b:Laaxe;

    .line 596
    .line 597
    check-cast v7, Lzae;

    .line 598
    .line 599
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 600
    .line 601
    .line 602
    iget v8, v7, Lzae;->b:I

    .line 603
    .line 604
    or-int/lit8 v8, v8, 0x1

    .line 605
    .line 606
    iput v8, v7, Lzae;->b:I

    .line 607
    .line 608
    iput-object v2, v7, Lzae;->c:Ljava/lang/String;

    .line 609
    .line 610
    invoke-virtual {v6}, Laawz;->O()V

    .line 611
    .line 612
    .line 613
    iget-object v2, v6, Laawz;->b:Laaxe;

    .line 614
    .line 615
    check-cast v2, Lzae;

    .line 616
    .line 617
    iget v7, v2, Lzae;->b:I

    .line 618
    .line 619
    or-int/2addr v7, v11

    .line 620
    iput v7, v2, Lzae;->b:I

    .line 621
    .line 622
    iput v5, v2, Lzae;->d:I

    .line 623
    .line 624
    add-int/2addr v5, v1

    .line 625
    invoke-virtual {v6}, Laawz;->O()V

    .line 626
    .line 627
    .line 628
    iget-object v2, v6, Laawz;->b:Laaxe;

    .line 629
    .line 630
    check-cast v2, Lzae;

    .line 631
    .line 632
    iget v7, v2, Lzae;->b:I

    .line 633
    .line 634
    or-int/2addr v7, v12

    .line 635
    iput v7, v2, Lzae;->b:I

    .line 636
    .line 637
    iput v5, v2, Lzae;->e:I

    .line 638
    .line 639
    invoke-interface {v4}, Ljava/util/List;->size()I

    .line 640
    .line 641
    .line 642
    move-result v2

    .line 643
    move/from16 v5, v18

    .line 644
    .line 645
    :goto_5
    if-ge v5, v2, :cond_14

    .line 646
    .line 647
    invoke-interface {v4, v5}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 648
    .line 649
    .line 650
    move-result-object v7

    .line 651
    check-cast v7, Landroid/graphics/RectF;

    .line 652
    .line 653
    invoke-static {v7}, Liem;->c(Landroid/graphics/RectF;)Lzad;

    .line 654
    .line 655
    .line 656
    move-result-object v7

    .line 657
    invoke-virtual {v6}, Laawz;->O()V

    .line 658
    .line 659
    .line 660
    iget-object v8, v6, Laawz;->b:Laaxe;

    .line 661
    .line 662
    check-cast v8, Lzae;

    .line 663
    .line 664
    invoke-static {v7}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 665
    .line 666
    .line 667
    iget-object v9, v8, Lzae;->f:Laaxu;

    .line 668
    .line 669
    invoke-interface {v9}, Laaxu;->c()Z

    .line 670
    .line 671
    .line 672
    move-result v10

    .line 673
    if-nez v10, :cond_13

    .line 674
    .line 675
    invoke-static {v9}, Laaxe;->E(Laaxu;)Laaxu;

    .line 676
    .line 677
    .line 678
    move-result-object v9

    .line 679
    iput-object v9, v8, Lzae;->f:Laaxu;

    .line 680
    .line 681
    :cond_13
    iget-object v8, v8, Lzae;->f:Laaxu;

    .line 682
    .line 683
    invoke-interface {v8, v7}, Laaxu;->add(Ljava/lang/Object;)Z

    .line 684
    .line 685
    .line 686
    add-int/lit8 v5, v5, 0x1

    .line 687
    .line 688
    goto :goto_5

    .line 689
    :cond_14
    invoke-virtual {v0}, Laawz;->O()V

    .line 690
    .line 691
    .line 692
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 693
    .line 694
    check-cast v2, Lzah;

    .line 695
    .line 696
    invoke-virtual {v6}, Laawz;->J()Laaxe;

    .line 697
    .line 698
    .line 699
    move-result-object v4

    .line 700
    check-cast v4, Lzae;

    .line 701
    .line 702
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 703
    .line 704
    .line 705
    iget-object v5, v2, Lzah;->d:Laaxu;

    .line 706
    .line 707
    invoke-interface {v5}, Laaxu;->c()Z

    .line 708
    .line 709
    .line 710
    move-result v6

    .line 711
    if-nez v6, :cond_15

    .line 712
    .line 713
    invoke-static {v5}, Laaxe;->E(Laaxu;)Laaxu;

    .line 714
    .line 715
    .line 716
    move-result-object v5

    .line 717
    iput-object v5, v2, Lzah;->d:Laaxu;

    .line 718
    .line 719
    :cond_15
    iget-object v2, v2, Lzah;->d:Laaxu;

    .line 720
    .line 721
    invoke-interface {v2, v4}, Laaxu;->add(Ljava/lang/Object;)Z

    .line 722
    .line 723
    .line 724
    move/from16 v4, v18

    .line 725
    .line 726
    :goto_6
    if-ge v4, v1, :cond_1a

    .line 727
    .line 728
    invoke-virtual {v3, v4}, Lmqo;->get(I)Ljava/lang/Object;

    .line 729
    .line 730
    .line 731
    move-result-object v2

    .line 732
    check-cast v2, Lmqn;

    .line 733
    .line 734
    invoke-static {v2}, Liem;->d(Lmqn;)Lzaj;

    .line 735
    .line 736
    .line 737
    move-result-object v2

    .line 738
    invoke-virtual {v0, v2}, Laawz;->bI(Lzaj;)V

    .line 739
    .line 740
    .line 741
    add-int/lit8 v4, v4, 0x1

    .line 742
    .line 743
    goto :goto_6

    .line 744
    :cond_16
    sget-object v2, Lrlj;->b:Lrlj;

    .line 745
    .line 746
    if-ne v2, v1, :cond_17

    .line 747
    .line 748
    iget-object v0, v0, Lien;->g:Liem;

    .line 749
    .line 750
    aget-object v1, p2, v18

    .line 751
    .line 752
    check-cast v1, Landroid/graphics/RectF;

    .line 753
    .line 754
    iget-object v0, v0, Liem;->d:Laawz;

    .line 755
    .line 756
    if-eqz v0, :cond_1a

    .line 757
    .line 758
    invoke-static {v1}, Liem;->c(Landroid/graphics/RectF;)Lzad;

    .line 759
    .line 760
    .line 761
    move-result-object v1

    .line 762
    invoke-virtual {v0}, Laawz;->O()V

    .line 763
    .line 764
    .line 765
    iget-object v0, v0, Laawz;->b:Laaxe;

    .line 766
    .line 767
    check-cast v0, Lzah;

    .line 768
    .line 769
    sget-object v2, Lzah;->a:Lzah;

    .line 770
    .line 771
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 772
    .line 773
    .line 774
    iput-object v1, v0, Lzah;->h:Lzad;

    .line 775
    .line 776
    iget v1, v0, Lzah;->b:I

    .line 777
    .line 778
    or-int/lit8 v1, v1, 0x20

    .line 779
    .line 780
    iput v1, v0, Lzah;->b:I

    .line 781
    .line 782
    goto/16 :goto_7

    .line 783
    .line 784
    :cond_17
    sget-object v2, Lrlj;->a:Lrlj;

    .line 785
    .line 786
    if-ne v2, v1, :cond_1b

    .line 787
    .line 788
    aget-object v1, p2, v11

    .line 789
    .line 790
    if-nez v1, :cond_18

    .line 791
    .line 792
    sget-object v0, Lien;->f:Lxhg;

    .line 793
    .line 794
    sget-object v1, Lood;->a:Lood;

    .line 795
    .line 796
    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 797
    .line 798
    .line 799
    move-result-object v0

    .line 800
    const/16 v1, 0x48

    .line 801
    .line 802
    invoke-interface {v0, v14, v13, v1, v15}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 803
    .line 804
    .line 805
    move-result-object v0

    .line 806
    check-cast v0, Lxhd;

    .line 807
    .line 808
    invoke-interface {v0, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 809
    .line 810
    .line 811
    goto/16 :goto_8

    .line 812
    .line 813
    :cond_18
    aget-object v2, p2, v10

    .line 814
    .line 815
    if-nez v2, :cond_19

    .line 816
    .line 817
    sget-object v0, Lien;->f:Lxhg;

    .line 818
    .line 819
    sget-object v1, Lood;->a:Lood;

    .line 820
    .line 821
    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 822
    .line 823
    .line 824
    move-result-object v0

    .line 825
    const/16 v1, 0x4c

    .line 826
    .line 827
    invoke-interface {v0, v14, v13, v1, v15}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 828
    .line 829
    .line 830
    move-result-object v0

    .line 831
    check-cast v0, Lxhd;

    .line 832
    .line 833
    invoke-interface {v0, v6}, Lxhd;->t(Ljava/lang/String;)V

    .line 834
    .line 835
    .line 836
    goto :goto_8

    .line 837
    :cond_19
    iget-object v0, v0, Lien;->g:Liem;

    .line 838
    .line 839
    aget-object v2, p2, v18

    .line 840
    .line 841
    check-cast v2, Landroid/view/inputmethod/EditorInfo;

    .line 842
    .line 843
    aget-object v3, p2, v16

    .line 844
    .line 845
    check-cast v3, Lpgo;

    .line 846
    .line 847
    check-cast v1, Ljava/lang/Number;

    .line 848
    .line 849
    invoke-virtual {v1}, Ljava/lang/Number;->intValue()I

    .line 850
    .line 851
    .line 852
    move-result v1

    .line 853
    aget-object v3, p2, v10

    .line 854
    .line 855
    check-cast v3, Ljava/lang/Number;

    .line 856
    .line 857
    invoke-virtual {v3}, Ljava/lang/Number;->intValue()I

    .line 858
    .line 859
    .line 860
    move-result v3

    .line 861
    invoke-virtual {v0}, Liem;->e()V

    .line 862
    .line 863
    .line 864
    iget-object v4, v0, Liem;->b:Landroid/content/Context;

    .line 865
    .line 866
    invoke-static {v4, v2}, Lieo;->b(Landroid/content/Context;Landroid/view/inputmethod/EditorInfo;)Z

    .line 867
    .line 868
    .line 869
    move-result v4

    .line 870
    if-eqz v4, :cond_1a

    .line 871
    .line 872
    const-string v4, "GET_INPUT_ACTION"

    .line 873
    .line 874
    invoke-static {v2, v4}, Lieo;->a(Landroid/view/inputmethod/EditorInfo;Ljava/lang/String;)Z

    .line 875
    .line 876
    .line 877
    move-result v2

    .line 878
    if-eqz v2, :cond_1a

    .line 879
    .line 880
    sget-object v2, Lzah;->a:Lzah;

    .line 881
    .line 882
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 883
    .line 884
    .line 885
    move-result-object v2

    .line 886
    int-to-float v1, v1

    .line 887
    invoke-virtual {v2}, Laawz;->O()V

    .line 888
    .line 889
    .line 890
    iget-object v4, v2, Laawz;->b:Laaxe;

    .line 891
    .line 892
    check-cast v4, Lzah;

    .line 893
    .line 894
    iget v5, v4, Lzah;->b:I

    .line 895
    .line 896
    or-int/2addr v5, v9

    .line 897
    iput v5, v4, Lzah;->b:I

    .line 898
    .line 899
    iput v1, v4, Lzah;->f:F

    .line 900
    .line 901
    int-to-float v1, v3

    .line 902
    invoke-virtual {v2}, Laawz;->O()V

    .line 903
    .line 904
    .line 905
    iget-object v3, v2, Laawz;->b:Laaxe;

    .line 906
    .line 907
    check-cast v3, Lzah;

    .line 908
    .line 909
    iget v4, v3, Lzah;->b:I

    .line 910
    .line 911
    or-int/lit8 v4, v4, 0x10

    .line 912
    .line 913
    iput v4, v3, Lzah;->b:I

    .line 914
    .line 915
    iput v1, v3, Lzah;->g:F

    .line 916
    .line 917
    iput-object v2, v0, Liem;->d:Laawz;

    .line 918
    .line 919
    new-instance v1, Lhzy;

    .line 920
    .line 921
    const/16 v2, 0x9

    .line 922
    .line 923
    invoke-direct {v1, v0, v2}, Lhzy;-><init>(Ljava/lang/Object;I)V

    .line 924
    .line 925
    .line 926
    sput-object v1, Liem;->a:Ljava/lang/Runnable;

    .line 927
    .line 928
    :cond_1a
    :goto_7
    move/from16 v3, v16

    .line 929
    .line 930
    goto :goto_9

    .line 931
    :cond_1b
    sget-object v0, Lien;->f:Lxhg;

    .line 932
    .line 933
    sget-object v2, Lood;->a:Lood;

    .line 934
    .line 935
    invoke-virtual {v0, v2}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 936
    .line 937
    .line 938
    move-result-object v0

    .line 939
    const/16 v2, 0x52

    .line 940
    .line 941
    invoke-interface {v0, v14, v13, v2, v15}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 942
    .line 943
    .line 944
    move-result-object v0

    .line 945
    check-cast v0, Lxhd;

    .line 946
    .line 947
    const-string v2, "unhandled metricsType: %s"

    .line 948
    .line 949
    invoke-interface {v0, v2, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 950
    .line 951
    .line 952
    :goto_8
    move/from16 v3, v18

    .line 953
    .line 954
    :goto_9
    return v3
.end method
