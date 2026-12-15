.class public final Liix;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lhgs;


# static fields
.field private static final a:[Lqdz;

.field private static final b:Lxhg;

.field private static final c:Locc;


# instance fields
.field private d:Z

.field private e:Ljava/util/List;

.field private f:Ljava/util/List;

.field private g:Laawz;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    const/4 v0, 0x3

    .line 2
    new-array v0, v0, [Lqdz;

    .line 3
    .line 4
    const/4 v1, 0x0

    .line 5
    sget-object v2, Lqdz;->a:Lqdz;

    .line 6
    .line 7
    aput-object v2, v0, v1

    .line 8
    .line 9
    const/4 v1, 0x1

    .line 10
    sget-object v2, Lqdz;->g:Lqdz;

    .line 11
    .line 12
    aput-object v2, v0, v1

    .line 13
    .line 14
    const/4 v1, 0x2

    .line 15
    sget-object v2, Lqdz;->b:Lqdz;

    .line 16
    .line 17
    aput-object v2, v0, v1

    .line 18
    .line 19
    sput-object v0, Liix;->a:[Lqdz;

    .line 20
    .line 21
    const-string v0, "com/google/android/apps/inputmethod/libs/latin5/handler/LatinMultiKeyProtoExtractor"

    .line 22
    .line 23
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    sput-object v0, Liix;->b:Lxhg;

    .line 28
    .line 29
    new-instance v0, Locc;

    .line 30
    .line 31
    const-string v1, "LatinMultiKeyProtoExtractor"

    .line 32
    .line 33
    invoke-direct {v0, v1}, Locc;-><init>(Ljava/lang/String;)V

    .line 34
    .line 35
    .line 36
    sput-object v0, Liix;->c:Locc;

    .line 37
    .line 38
    return-void
.end method

.method public constructor <init>()V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    return-void
.end method


# virtual methods
.method public final a(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;Laawz;Ljava/util/List;Ljava/util/List;)V
    .locals 18

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    move-object/from16 v2, p2

    .line 6
    .line 7
    iput-object v2, v0, Liix;->g:Laawz;

    .line 8
    .line 9
    move-object/from16 v2, p3

    .line 10
    .line 11
    iput-object v2, v0, Liix;->e:Ljava/util/List;

    .line 12
    .line 13
    move-object/from16 v2, p4

    .line 14
    .line 15
    iput-object v2, v0, Liix;->f:Ljava/util/List;

    .line 16
    .line 17
    sget-object v2, Liix;->a:[Lqdz;

    .line 18
    .line 19
    const/4 v3, 0x0

    .line 20
    move v4, v3

    .line 21
    move v5, v4

    .line 22
    :goto_0
    const/4 v6, 0x3

    .line 23
    const/4 v7, 0x1

    .line 24
    if-ge v4, v6, :cond_1

    .line 25
    .line 26
    aget-object v8, v2, v4

    .line 27
    .line 28
    invoke-virtual {v1, v8}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->f(Lqdz;)Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 29
    .line 30
    .line 31
    move-result-object v8

    .line 32
    if-eqz v8, :cond_0

    .line 33
    .line 34
    add-int/lit8 v5, v5, 0x1

    .line 35
    .line 36
    if-le v5, v7, :cond_0

    .line 37
    .line 38
    move v4, v7

    .line 39
    goto :goto_1

    .line 40
    :cond_0
    add-int/lit8 v4, v4, 0x1

    .line 41
    .line 42
    goto :goto_0

    .line 43
    :cond_1
    move v4, v3

    .line 44
    :goto_1
    iput-boolean v4, v0, Liix;->d:Z

    .line 45
    .line 46
    move v4, v3

    .line 47
    :goto_2
    if-ge v4, v6, :cond_12

    .line 48
    .line 49
    aget-object v5, v2, v4

    .line 50
    .line 51
    invoke-virtual {v1, v5}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->f(Lqdz;)Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 52
    .line 53
    .line 54
    move-result-object v5

    .line 55
    if-eqz v5, :cond_11

    .line 56
    .line 57
    iget-object v8, v5, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->d:Lwyx;

    .line 58
    .line 59
    invoke-interface {v8}, Ljava/util/List;->size()I

    .line 60
    .line 61
    .line 62
    move-result v9

    .line 63
    move v10, v3

    .line 64
    :goto_3
    if-ge v10, v9, :cond_11

    .line 65
    .line 66
    invoke-interface {v8, v10}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 67
    .line 68
    .line 69
    move-result-object v11

    .line 70
    check-cast v11, Lqey;

    .line 71
    .line 72
    iget-object v12, v5, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->c:Lqdz;

    .line 73
    .line 74
    if-eqz v11, :cond_f

    .line 75
    .line 76
    iget-object v13, v11, Lqey;->e:Ljava/lang/Object;

    .line 77
    .line 78
    const-string v14, ""

    .line 79
    .line 80
    const/16 v6, 0x8

    .line 81
    .line 82
    const/16 p3, 0x10

    .line 83
    .line 84
    if-nez v13, :cond_2

    .line 85
    .line 86
    iget v15, v11, Lqey;->c:I

    .line 87
    .line 88
    const/16 v7, 0x3b

    .line 89
    .line 90
    if-ne v15, v7, :cond_2

    .line 91
    .line 92
    iget-object v7, v0, Liix;->g:Laawz;

    .line 93
    .line 94
    invoke-virtual {v7}, Laawz;->O()V

    .line 95
    .line 96
    .line 97
    iget-object v7, v7, Laawz;->b:Laaxe;

    .line 98
    .line 99
    check-cast v7, Lzdh;

    .line 100
    .line 101
    sget-object v12, Lzdh;->a:Lzdh;

    .line 102
    .line 103
    iget v12, v7, Lzdh;->b:I

    .line 104
    .line 105
    or-int/lit8 v12, v12, 0x2

    .line 106
    .line 107
    iput v12, v7, Lzdh;->b:I

    .line 108
    .line 109
    const/16 v12, -0x2730

    .line 110
    .line 111
    iput v12, v7, Lzdh;->d:I

    .line 112
    .line 113
    iget-object v7, v0, Liix;->g:Laawz;

    .line 114
    .line 115
    invoke-virtual {v7}, Laawz;->O()V

    .line 116
    .line 117
    .line 118
    iget-object v7, v7, Laawz;->b:Laaxe;

    .line 119
    .line 120
    check-cast v7, Lzdh;

    .line 121
    .line 122
    invoke-static {v14}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 123
    .line 124
    .line 125
    iget v12, v7, Lzdh;->b:I

    .line 126
    .line 127
    or-int/2addr v12, v6

    .line 128
    iput v12, v7, Lzdh;->b:I

    .line 129
    .line 130
    iput-object v14, v7, Lzdh;->f:Ljava/lang/String;

    .line 131
    .line 132
    iget-object v6, v0, Liix;->g:Laawz;

    .line 133
    .line 134
    invoke-virtual {v6}, Laawz;->O()V

    .line 135
    .line 136
    .line 137
    iget-object v6, v6, Laawz;->b:Laaxe;

    .line 138
    .line 139
    check-cast v6, Lzdh;

    .line 140
    .line 141
    iget v7, v6, Lzdh;->b:I

    .line 142
    .line 143
    or-int/lit8 v7, v7, 0x10

    .line 144
    .line 145
    iput v7, v6, Lzdh;->b:I

    .line 146
    .line 147
    iput-boolean v3, v6, Lzdh;->g:Z

    .line 148
    .line 149
    iget-object v6, v0, Liix;->e:Ljava/util/List;

    .line 150
    .line 151
    iget-object v7, v0, Liix;->g:Laawz;

    .line 152
    .line 153
    invoke-virtual {v7}, Laawz;->J()Laaxe;

    .line 154
    .line 155
    .line 156
    move-result-object v7

    .line 157
    check-cast v7, Lzdh;

    .line 158
    .line 159
    invoke-interface {v6, v7}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 160
    .line 161
    .line 162
    goto/16 :goto_7

    .line 163
    .line 164
    :cond_2
    sget-object v7, Lqdz;->a:Lqdz;

    .line 165
    .line 166
    if-ne v12, v7, :cond_9

    .line 167
    .line 168
    iget v7, v11, Lqey;->c:I

    .line 169
    .line 170
    const/16 v15, -0x271b

    .line 171
    .line 172
    if-eq v7, v15, :cond_8

    .line 173
    .line 174
    const/16 v15, -0x272e

    .line 175
    .line 176
    if-eq v7, v15, :cond_8

    .line 177
    .line 178
    const/16 v15, -0x274a

    .line 179
    .line 180
    if-ne v7, v15, :cond_3

    .line 181
    .line 182
    move/from16 v16, v6

    .line 183
    .line 184
    move v7, v15

    .line 185
    goto/16 :goto_5

    .line 186
    .line 187
    :cond_3
    iget v7, v11, Lqey;->c:I

    .line 188
    .line 189
    const/16 v15, 0x43

    .line 190
    .line 191
    if-ne v7, v15, :cond_4

    .line 192
    .line 193
    iget-object v7, v0, Liix;->g:Laawz;

    .line 194
    .line 195
    invoke-virtual {v7}, Laawz;->O()V

    .line 196
    .line 197
    .line 198
    iget-object v7, v7, Laawz;->b:Laaxe;

    .line 199
    .line 200
    check-cast v7, Lzdh;

    .line 201
    .line 202
    sget-object v12, Lzdh;->a:Lzdh;

    .line 203
    .line 204
    iget v12, v7, Lzdh;->b:I

    .line 205
    .line 206
    or-int/lit8 v12, v12, 0x2

    .line 207
    .line 208
    iput v12, v7, Lzdh;->b:I

    .line 209
    .line 210
    iput v6, v7, Lzdh;->d:I

    .line 211
    .line 212
    iget-object v7, v0, Liix;->g:Laawz;

    .line 213
    .line 214
    invoke-virtual {v7}, Laawz;->O()V

    .line 215
    .line 216
    .line 217
    iget-object v7, v7, Laawz;->b:Laaxe;

    .line 218
    .line 219
    check-cast v7, Lzdh;

    .line 220
    .line 221
    invoke-static {v14}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 222
    .line 223
    .line 224
    iget v12, v7, Lzdh;->b:I

    .line 225
    .line 226
    or-int/2addr v12, v6

    .line 227
    iput v12, v7, Lzdh;->b:I

    .line 228
    .line 229
    iput-object v14, v7, Lzdh;->f:Ljava/lang/String;

    .line 230
    .line 231
    iget-object v6, v0, Liix;->g:Laawz;

    .line 232
    .line 233
    invoke-virtual {v6}, Laawz;->O()V

    .line 234
    .line 235
    .line 236
    iget-object v6, v6, Laawz;->b:Laaxe;

    .line 237
    .line 238
    check-cast v6, Lzdh;

    .line 239
    .line 240
    iget v7, v6, Lzdh;->b:I

    .line 241
    .line 242
    or-int/lit8 v7, v7, 0x10

    .line 243
    .line 244
    iput v7, v6, Lzdh;->b:I

    .line 245
    .line 246
    const/4 v7, 0x1

    .line 247
    iput-boolean v7, v6, Lzdh;->g:Z

    .line 248
    .line 249
    iget-object v6, v0, Liix;->e:Ljava/util/List;

    .line 250
    .line 251
    iget-object v7, v0, Liix;->g:Laawz;

    .line 252
    .line 253
    invoke-virtual {v7}, Laawz;->J()Laaxe;

    .line 254
    .line 255
    .line 256
    move-result-object v7

    .line 257
    check-cast v7, Lzdh;

    .line 258
    .line 259
    invoke-interface {v6, v7}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 260
    .line 261
    .line 262
    iget-object v6, v0, Liix;->f:Ljava/util/List;

    .line 263
    .line 264
    iget-object v7, v0, Liix;->g:Laawz;

    .line 265
    .line 266
    invoke-virtual {v7}, Laawz;->J()Laaxe;

    .line 267
    .line 268
    .line 269
    move-result-object v7

    .line 270
    check-cast v7, Lzdh;

    .line 271
    .line 272
    invoke-interface {v6, v7}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 273
    .line 274
    .line 275
    goto/16 :goto_7

    .line 276
    .line 277
    :cond_4
    iget v7, v11, Lqey;->c:I

    .line 278
    .line 279
    const/16 v15, 0x42

    .line 280
    .line 281
    move/from16 v16, v6

    .line 282
    .line 283
    const/16 v6, -0x2722

    .line 284
    .line 285
    if-eq v7, v15, :cond_6

    .line 286
    .line 287
    if-ne v7, v6, :cond_5

    .line 288
    .line 289
    move v7, v6

    .line 290
    goto :goto_4

    .line 291
    :cond_5
    iget v6, v11, Lqey;->c:I

    .line 292
    .line 293
    const/16 v7, 0x73

    .line 294
    .line 295
    if-ne v6, v7, :cond_a

    .line 296
    .line 297
    iget-object v6, v0, Liix;->g:Laawz;

    .line 298
    .line 299
    invoke-virtual {v6}, Laawz;->O()V

    .line 300
    .line 301
    .line 302
    iget-object v6, v6, Laawz;->b:Laaxe;

    .line 303
    .line 304
    check-cast v6, Lzdh;

    .line 305
    .line 306
    sget-object v7, Lzdh;->a:Lzdh;

    .line 307
    .line 308
    iget v7, v6, Lzdh;->b:I

    .line 309
    .line 310
    or-int/lit8 v7, v7, 0x2

    .line 311
    .line 312
    iput v7, v6, Lzdh;->b:I

    .line 313
    .line 314
    const/16 v7, -0x27bc

    .line 315
    .line 316
    iput v7, v6, Lzdh;->d:I

    .line 317
    .line 318
    iget-object v6, v0, Liix;->g:Laawz;

    .line 319
    .line 320
    invoke-virtual {v6}, Laawz;->O()V

    .line 321
    .line 322
    .line 323
    iget-object v6, v6, Laawz;->b:Laaxe;

    .line 324
    .line 325
    check-cast v6, Lzdh;

    .line 326
    .line 327
    invoke-static {v14}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 328
    .line 329
    .line 330
    iget v7, v6, Lzdh;->b:I

    .line 331
    .line 332
    or-int/lit8 v7, v7, 0x8

    .line 333
    .line 334
    iput v7, v6, Lzdh;->b:I

    .line 335
    .line 336
    iput-object v14, v6, Lzdh;->f:Ljava/lang/String;

    .line 337
    .line 338
    iget-object v6, v0, Liix;->g:Laawz;

    .line 339
    .line 340
    invoke-virtual {v6}, Laawz;->O()V

    .line 341
    .line 342
    .line 343
    iget-object v6, v6, Laawz;->b:Laaxe;

    .line 344
    .line 345
    check-cast v6, Lzdh;

    .line 346
    .line 347
    iget v7, v6, Lzdh;->b:I

    .line 348
    .line 349
    or-int/lit8 v7, v7, 0x10

    .line 350
    .line 351
    iput v7, v6, Lzdh;->b:I

    .line 352
    .line 353
    const/4 v7, 0x1

    .line 354
    iput-boolean v7, v6, Lzdh;->g:Z

    .line 355
    .line 356
    iget-object v6, v0, Liix;->e:Ljava/util/List;

    .line 357
    .line 358
    iget-object v7, v0, Liix;->g:Laawz;

    .line 359
    .line 360
    invoke-virtual {v7}, Laawz;->J()Laaxe;

    .line 361
    .line 362
    .line 363
    move-result-object v7

    .line 364
    check-cast v7, Lzdh;

    .line 365
    .line 366
    invoke-interface {v6, v7}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 367
    .line 368
    .line 369
    iget-object v6, v0, Liix;->f:Ljava/util/List;

    .line 370
    .line 371
    iget-object v7, v0, Liix;->g:Laawz;

    .line 372
    .line 373
    invoke-virtual {v7}, Laawz;->J()Laaxe;

    .line 374
    .line 375
    .line 376
    move-result-object v7

    .line 377
    check-cast v7, Lzdh;

    .line 378
    .line 379
    invoke-interface {v6, v7}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 380
    .line 381
    .line 382
    goto/16 :goto_7

    .line 383
    .line 384
    :cond_6
    :goto_4
    iget-object v12, v0, Liix;->g:Laawz;

    .line 385
    .line 386
    invoke-virtual {v12}, Laawz;->O()V

    .line 387
    .line 388
    .line 389
    iget-object v12, v12, Laawz;->b:Laaxe;

    .line 390
    .line 391
    check-cast v12, Lzdh;

    .line 392
    .line 393
    sget-object v13, Lzdh;->a:Lzdh;

    .line 394
    .line 395
    iget v13, v12, Lzdh;->b:I

    .line 396
    .line 397
    or-int/lit8 v13, v13, 0x2

    .line 398
    .line 399
    iput v13, v12, Lzdh;->b:I

    .line 400
    .line 401
    const/16 v13, 0xa

    .line 402
    .line 403
    iput v13, v12, Lzdh;->d:I

    .line 404
    .line 405
    iget-object v12, v0, Liix;->g:Laawz;

    .line 406
    .line 407
    invoke-virtual {v12}, Laawz;->O()V

    .line 408
    .line 409
    .line 410
    iget-object v12, v12, Laawz;->b:Laaxe;

    .line 411
    .line 412
    check-cast v12, Lzdh;

    .line 413
    .line 414
    invoke-static {v14}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 415
    .line 416
    .line 417
    iget v13, v12, Lzdh;->b:I

    .line 418
    .line 419
    or-int/lit8 v13, v13, 0x8

    .line 420
    .line 421
    iput v13, v12, Lzdh;->b:I

    .line 422
    .line 423
    iput-object v14, v12, Lzdh;->f:Ljava/lang/String;

    .line 424
    .line 425
    iget-object v12, v0, Liix;->g:Laawz;

    .line 426
    .line 427
    invoke-virtual {v12}, Laawz;->O()V

    .line 428
    .line 429
    .line 430
    iget-object v12, v12, Laawz;->b:Laaxe;

    .line 431
    .line 432
    check-cast v12, Lzdh;

    .line 433
    .line 434
    iget v13, v12, Lzdh;->b:I

    .line 435
    .line 436
    or-int/lit8 v13, v13, 0x10

    .line 437
    .line 438
    iput v13, v12, Lzdh;->b:I

    .line 439
    .line 440
    const/4 v15, 0x1

    .line 441
    iput-boolean v15, v12, Lzdh;->g:Z

    .line 442
    .line 443
    iget-object v12, v0, Liix;->e:Ljava/util/List;

    .line 444
    .line 445
    iget-object v13, v0, Liix;->g:Laawz;

    .line 446
    .line 447
    invoke-virtual {v13}, Laawz;->J()Laaxe;

    .line 448
    .line 449
    .line 450
    move-result-object v13

    .line 451
    check-cast v13, Lzdh;

    .line 452
    .line 453
    invoke-interface {v12, v13}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 454
    .line 455
    .line 456
    if-ne v7, v6, :cond_7

    .line 457
    .line 458
    iget-object v7, v0, Liix;->g:Laawz;

    .line 459
    .line 460
    invoke-virtual {v7}, Laawz;->O()V

    .line 461
    .line 462
    .line 463
    iget-object v7, v7, Laawz;->b:Laaxe;

    .line 464
    .line 465
    check-cast v7, Lzdh;

    .line 466
    .line 467
    iget v12, v7, Lzdh;->b:I

    .line 468
    .line 469
    or-int/lit8 v12, v12, 0x2

    .line 470
    .line 471
    iput v12, v7, Lzdh;->b:I

    .line 472
    .line 473
    iput v6, v7, Lzdh;->d:I

    .line 474
    .line 475
    :cond_7
    iget-object v6, v0, Liix;->f:Ljava/util/List;

    .line 476
    .line 477
    iget-object v7, v0, Liix;->g:Laawz;

    .line 478
    .line 479
    invoke-virtual {v7}, Laawz;->J()Laaxe;

    .line 480
    .line 481
    .line 482
    move-result-object v7

    .line 483
    check-cast v7, Lzdh;

    .line 484
    .line 485
    invoke-interface {v6, v7}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 486
    .line 487
    .line 488
    goto/16 :goto_7

    .line 489
    .line 490
    :cond_8
    move/from16 v16, v6

    .line 491
    .line 492
    :goto_5
    iget-object v6, v0, Liix;->g:Laawz;

    .line 493
    .line 494
    invoke-virtual {v6}, Laawz;->O()V

    .line 495
    .line 496
    .line 497
    iget-object v6, v6, Laawz;->b:Laaxe;

    .line 498
    .line 499
    check-cast v6, Lzdh;

    .line 500
    .line 501
    sget-object v12, Lzdh;->a:Lzdh;

    .line 502
    .line 503
    iget v12, v6, Lzdh;->b:I

    .line 504
    .line 505
    or-int/lit8 v12, v12, 0x2

    .line 506
    .line 507
    iput v12, v6, Lzdh;->b:I

    .line 508
    .line 509
    iput v7, v6, Lzdh;->d:I

    .line 510
    .line 511
    iget-object v6, v0, Liix;->g:Laawz;

    .line 512
    .line 513
    invoke-virtual {v6}, Laawz;->O()V

    .line 514
    .line 515
    .line 516
    iget-object v6, v6, Laawz;->b:Laaxe;

    .line 517
    .line 518
    check-cast v6, Lzdh;

    .line 519
    .line 520
    invoke-static {v14}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 521
    .line 522
    .line 523
    iget v7, v6, Lzdh;->b:I

    .line 524
    .line 525
    or-int/lit8 v7, v7, 0x8

    .line 526
    .line 527
    iput v7, v6, Lzdh;->b:I

    .line 528
    .line 529
    iput-object v14, v6, Lzdh;->f:Ljava/lang/String;

    .line 530
    .line 531
    iget-object v6, v0, Liix;->g:Laawz;

    .line 532
    .line 533
    invoke-virtual {v6}, Laawz;->O()V

    .line 534
    .line 535
    .line 536
    iget-object v6, v6, Laawz;->b:Laaxe;

    .line 537
    .line 538
    check-cast v6, Lzdh;

    .line 539
    .line 540
    iget v7, v6, Lzdh;->b:I

    .line 541
    .line 542
    or-int/lit8 v7, v7, 0x10

    .line 543
    .line 544
    iput v7, v6, Lzdh;->b:I

    .line 545
    .line 546
    iput-boolean v3, v6, Lzdh;->g:Z

    .line 547
    .line 548
    iget-object v6, v0, Liix;->e:Ljava/util/List;

    .line 549
    .line 550
    iget-object v7, v0, Liix;->g:Laawz;

    .line 551
    .line 552
    invoke-virtual {v7}, Laawz;->J()Laaxe;

    .line 553
    .line 554
    .line 555
    move-result-object v7

    .line 556
    check-cast v7, Lzdh;

    .line 557
    .line 558
    invoke-interface {v6, v7}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 559
    .line 560
    .line 561
    goto/16 :goto_7

    .line 562
    .line 563
    :cond_9
    move/from16 v16, v6

    .line 564
    .line 565
    :cond_a
    const/4 v15, 0x1

    .line 566
    instance-of v6, v13, Ljava/lang/String;

    .line 567
    .line 568
    if-eqz v6, :cond_f

    .line 569
    .line 570
    iget v6, v11, Lqey;->c:I

    .line 571
    .line 572
    if-gtz v6, :cond_b

    .line 573
    .line 574
    sget-object v7, Lqfa;->a:Lqez;

    .line 575
    .line 576
    invoke-static {v6}, Lqez;->e(I)Z

    .line 577
    .line 578
    .line 579
    move-result v7

    .line 580
    if-eqz v7, :cond_f

    .line 581
    .line 582
    :cond_b
    check-cast v13, Ljava/lang/String;

    .line 583
    .line 584
    invoke-static {v13}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 585
    .line 586
    .line 587
    move-result v7

    .line 588
    if-nez v7, :cond_f

    .line 589
    .line 590
    iget-object v7, v0, Liix;->g:Laawz;

    .line 591
    .line 592
    invoke-virtual {v13, v3}, Ljava/lang/String;->codePointAt(I)I

    .line 593
    .line 594
    .line 595
    move-result v14

    .line 596
    invoke-virtual {v7}, Laawz;->O()V

    .line 597
    .line 598
    .line 599
    iget-object v7, v7, Laawz;->b:Laaxe;

    .line 600
    .line 601
    check-cast v7, Lzdh;

    .line 602
    .line 603
    sget-object v17, Lzdh;->a:Lzdh;

    .line 604
    .line 605
    move/from16 p4, v3

    .line 606
    .line 607
    iget v3, v7, Lzdh;->b:I

    .line 608
    .line 609
    or-int/lit8 v3, v3, 0x2

    .line 610
    .line 611
    iput v3, v7, Lzdh;->b:I

    .line 612
    .line 613
    iput v14, v7, Lzdh;->d:I

    .line 614
    .line 615
    iget-object v3, v0, Liix;->g:Laawz;

    .line 616
    .line 617
    invoke-virtual {v3}, Laawz;->O()V

    .line 618
    .line 619
    .line 620
    iget-object v3, v3, Laawz;->b:Laaxe;

    .line 621
    .line 622
    check-cast v3, Lzdh;

    .line 623
    .line 624
    invoke-static {v13}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 625
    .line 626
    .line 627
    iget v7, v3, Lzdh;->b:I

    .line 628
    .line 629
    or-int/lit8 v7, v7, 0x8

    .line 630
    .line 631
    iput v7, v3, Lzdh;->b:I

    .line 632
    .line 633
    iput-object v13, v3, Lzdh;->f:Ljava/lang/String;

    .line 634
    .line 635
    const/4 v3, 0x7

    .line 636
    if-lt v6, v3, :cond_c

    .line 637
    .line 638
    move/from16 v3, p3

    .line 639
    .line 640
    if-le v6, v3, :cond_e

    .line 641
    .line 642
    :cond_c
    iget-object v3, v0, Liix;->g:Laawz;

    .line 643
    .line 644
    iget-boolean v6, v0, Liix;->d:Z

    .line 645
    .line 646
    if-eqz v6, :cond_d

    .line 647
    .line 648
    aget-object v6, v2, p4

    .line 649
    .line 650
    if-eq v12, v6, :cond_d

    .line 651
    .line 652
    move v7, v15

    .line 653
    goto :goto_6

    .line 654
    :cond_d
    move/from16 v7, p4

    .line 655
    .line 656
    :goto_6
    invoke-virtual {v3}, Laawz;->O()V

    .line 657
    .line 658
    .line 659
    iget-object v3, v3, Laawz;->b:Laaxe;

    .line 660
    .line 661
    check-cast v3, Lzdh;

    .line 662
    .line 663
    iget v6, v3, Lzdh;->b:I

    .line 664
    .line 665
    const/16 v12, 0x10

    .line 666
    .line 667
    or-int/2addr v6, v12

    .line 668
    iput v6, v3, Lzdh;->b:I

    .line 669
    .line 670
    iput-boolean v7, v3, Lzdh;->g:Z

    .line 671
    .line 672
    :cond_e
    iget-object v3, v0, Liix;->e:Ljava/util/List;

    .line 673
    .line 674
    iget-object v6, v0, Liix;->g:Laawz;

    .line 675
    .line 676
    invoke-virtual {v6}, Laawz;->J()Laaxe;

    .line 677
    .line 678
    .line 679
    move-result-object v6

    .line 680
    check-cast v6, Lzdh;

    .line 681
    .line 682
    invoke-interface {v3, v6}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 683
    .line 684
    .line 685
    goto :goto_8

    .line 686
    :cond_f
    :goto_7
    move/from16 p4, v3

    .line 687
    .line 688
    :goto_8
    iget-object v3, v1, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->e:Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 689
    .line 690
    iget v6, v11, Lqey;->c:I

    .line 691
    .line 692
    const/16 v7, 0x20

    .line 693
    .line 694
    if-ne v6, v7, :cond_10

    .line 695
    .line 696
    if-eqz v3, :cond_10

    .line 697
    .line 698
    sget-object v6, Liix;->b:Lxhg;

    .line 699
    .line 700
    invoke-virtual {v6}, Lxgw;->b()Lxhu;

    .line 701
    .line 702
    .line 703
    move-result-object v6

    .line 704
    check-cast v6, Lxhd;

    .line 705
    .line 706
    const/16 v7, 0x49

    .line 707
    .line 708
    const-string v11, "LatinMultiKeyProtoExtractor.java"

    .line 709
    .line 710
    const-string v12, "com/google/android/apps/inputmethod/libs/latin5/handler/LatinMultiKeyProtoExtractor"

    .line 711
    .line 712
    const-string v13, "extractKeys"

    .line 713
    .line 714
    invoke-interface {v6, v12, v13, v7, v11}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 715
    .line 716
    .line 717
    move-result-object v6

    .line 718
    check-cast v6, Lxhd;

    .line 719
    .line 720
    invoke-virtual {v3}, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->e()Ljava/lang/String;

    .line 721
    .line 722
    .line 723
    move-result-object v7

    .line 724
    const-string v11, "Extract Spacebar: %s"

    .line 725
    .line 726
    invoke-interface {v6, v11, v7}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 727
    .line 728
    .line 729
    sget-object v6, Liix;->c:Locc;

    .line 730
    .line 731
    invoke-virtual {v3}, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->e()Ljava/lang/String;

    .line 732
    .line 733
    .line 734
    move-result-object v3

    .line 735
    invoke-virtual {v6, v11, v3}, Locc;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 736
    .line 737
    .line 738
    :cond_10
    add-int/lit8 v10, v10, 0x1

    .line 739
    .line 740
    move/from16 v3, p4

    .line 741
    .line 742
    goto/16 :goto_3

    .line 743
    .line 744
    :cond_11
    move/from16 p4, v3

    .line 745
    .line 746
    add-int/lit8 v4, v4, 0x1

    .line 747
    .line 748
    move/from16 v3, p4

    .line 749
    .line 750
    const/4 v6, 0x3

    .line 751
    goto/16 :goto_2

    .line 752
    .line 753
    :cond_12
    return-void
.end method
