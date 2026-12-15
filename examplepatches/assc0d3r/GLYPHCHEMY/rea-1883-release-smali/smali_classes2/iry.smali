.class public final Liry;
.super Lqhj;
.source "PG"


# static fields
.field public static final a:[Lqic;

.field private static final f:Lxhg;


# instance fields
.field private final g:Lirx;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    const/4 v0, 0x7

    .line 2
    new-array v0, v0, [Lqic;

    .line 3
    .line 4
    const/4 v1, 0x0

    .line 5
    sget-object v2, Lisb;->c:Lisb;

    .line 6
    .line 7
    aput-object v2, v0, v1

    .line 8
    .line 9
    const/4 v1, 0x1

    .line 10
    sget-object v2, Lisb;->b:Lisb;

    .line 11
    .line 12
    aput-object v2, v0, v1

    .line 13
    .line 14
    const/4 v1, 0x2

    .line 15
    sget-object v2, Lisb;->a:Lisb;

    .line 16
    .line 17
    aput-object v2, v0, v1

    .line 18
    .line 19
    const/4 v1, 0x3

    .line 20
    sget-object v2, Lisb;->d:Lisb;

    .line 21
    .line 22
    aput-object v2, v0, v1

    .line 23
    .line 24
    const/4 v1, 0x4

    .line 25
    sget-object v2, Lisb;->e:Lisb;

    .line 26
    .line 27
    aput-object v2, v0, v1

    .line 28
    .line 29
    const/4 v1, 0x5

    .line 30
    sget-object v2, Lisb;->f:Lisb;

    .line 31
    .line 32
    aput-object v2, v0, v1

    .line 33
    .line 34
    const/4 v1, 0x6

    .line 35
    sget-object v2, Lisb;->g:Lisb;

    .line 36
    .line 37
    aput-object v2, v0, v1

    .line 38
    .line 39
    sput-object v0, Liry;->a:[Lqic;

    .line 40
    .line 41
    const-string v0, "com/google/android/apps/inputmethod/libs/nga/impl/logging/RewriteMetricsProcessorHelper"

    .line 42
    .line 43
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 44
    .line 45
    .line 46
    move-result-object v0

    .line 47
    sput-object v0, Liry;->f:Lxhg;

    .line 48
    .line 49
    return-void
.end method

.method public constructor <init>(Lirx;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Lqhj;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Liry;->g:Lirx;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a()[Lqic;
    .locals 0

    .line 1
    sget-object p0, Liry;->a:[Lqic;

    .line 2
    .line 3
    return-object p0
.end method

.method protected final b(Lqic;[Ljava/lang/Object;)Z
    .locals 16

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    sget-object v2, Lisb;->c:Lisb;

    .line 6
    .line 7
    const/16 v3, 0x20

    .line 8
    .line 9
    const-string v4, "the 4th argument is null!"

    .line 10
    .line 11
    const-string v5, "the 3th argument is null!"

    .line 12
    .line 13
    const-string v6, "the 0th argument is null!"

    .line 14
    .line 15
    const/high16 v7, 0x2000000

    .line 16
    .line 17
    const/4 v8, 0x2

    .line 18
    const/4 v9, 0x3

    .line 19
    const/4 v10, 0x4

    .line 20
    const-string v11, "doProcessMetrics"

    .line 21
    .line 22
    const-string v12, "com/google/android/apps/inputmethod/libs/nga/impl/logging/RewriteMetricsProcessorHelper"

    .line 23
    .line 24
    const/4 v13, 0x1

    .line 25
    const/4 v14, 0x0

    .line 26
    const-string v15, "RewriteMetricsProcessorHelper.java"

    .line 27
    .line 28
    if-ne v2, v1, :cond_3

    .line 29
    .line 30
    aget-object v1, p2, v14

    .line 31
    .line 32
    if-nez v1, :cond_0

    .line 33
    .line 34
    sget-object v0, Liry;->f:Lxhg;

    .line 35
    .line 36
    sget-object v1, Lood;->a:Lood;

    .line 37
    .line 38
    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 39
    .line 40
    .line 41
    move-result-object v0

    .line 42
    invoke-interface {v0, v12, v11, v3, v15}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 43
    .line 44
    .line 45
    move-result-object v0

    .line 46
    check-cast v0, Lxhd;

    .line 47
    .line 48
    invoke-interface {v0, v6}, Lxhd;->t(Ljava/lang/String;)V

    .line 49
    .line 50
    .line 51
    goto/16 :goto_0

    .line 52
    .line 53
    :cond_0
    aget-object v2, p2, v9

    .line 54
    .line 55
    if-nez v2, :cond_1

    .line 56
    .line 57
    sget-object v0, Liry;->f:Lxhg;

    .line 58
    .line 59
    sget-object v1, Lood;->a:Lood;

    .line 60
    .line 61
    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 62
    .line 63
    .line 64
    move-result-object v0

    .line 65
    const/16 v1, 0x24

    .line 66
    .line 67
    invoke-interface {v0, v12, v11, v1, v15}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 68
    .line 69
    .line 70
    move-result-object v0

    .line 71
    check-cast v0, Lxhd;

    .line 72
    .line 73
    invoke-interface {v0, v5}, Lxhd;->t(Ljava/lang/String;)V

    .line 74
    .line 75
    .line 76
    goto/16 :goto_0

    .line 77
    .line 78
    :cond_1
    aget-object v2, p2, v10

    .line 79
    .line 80
    if-nez v2, :cond_2

    .line 81
    .line 82
    sget-object v0, Liry;->f:Lxhg;

    .line 83
    .line 84
    sget-object v1, Lood;->a:Lood;

    .line 85
    .line 86
    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 87
    .line 88
    .line 89
    move-result-object v0

    .line 90
    const/16 v1, 0x28

    .line 91
    .line 92
    invoke-interface {v0, v12, v11, v1, v15}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 93
    .line 94
    .line 95
    move-result-object v0

    .line 96
    check-cast v0, Lxhd;

    .line 97
    .line 98
    invoke-interface {v0, v4}, Lxhd;->t(Ljava/lang/String;)V

    .line 99
    .line 100
    .line 101
    goto/16 :goto_0

    .line 102
    .line 103
    :cond_2
    iget-object v0, v0, Liry;->g:Lirx;

    .line 104
    .line 105
    check-cast v1, Ljava/lang/Boolean;

    .line 106
    .line 107
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 108
    .line 109
    .line 110
    move-result v1

    .line 111
    aget-object v2, p2, v13

    .line 112
    .line 113
    check-cast v2, Ljava/lang/String;

    .line 114
    .line 115
    aget-object v3, p2, v8

    .line 116
    .line 117
    check-cast v3, Labbe;

    .line 118
    .line 119
    aget-object v4, p2, v9

    .line 120
    .line 121
    check-cast v4, Ljava/lang/Number;

    .line 122
    .line 123
    invoke-virtual {v4}, Ljava/lang/Number;->intValue()I

    .line 124
    .line 125
    .line 126
    move-result v4

    .line 127
    aget-object v5, p2, v10

    .line 128
    .line 129
    check-cast v5, Ljava/lang/Number;

    .line 130
    .line 131
    invoke-virtual {v5}, Ljava/lang/Number;->intValue()I

    .line 132
    .line 133
    .line 134
    move-result v5

    .line 135
    sget-object v6, Lxwt;->a:Lxwt;

    .line 136
    .line 137
    invoke-virtual {v6}, Laaxe;->n()Laawz;

    .line 138
    .line 139
    .line 140
    move-result-object v6

    .line 141
    invoke-virtual {v6}, Laawz;->O()V

    .line 142
    .line 143
    .line 144
    iget-object v8, v6, Laawz;->b:Laaxe;

    .line 145
    .line 146
    check-cast v8, Lxwt;

    .line 147
    .line 148
    iput v10, v8, Lxwt;->c:I

    .line 149
    .line 150
    iget v9, v8, Lxwt;->b:I

    .line 151
    .line 152
    or-int/2addr v9, v13

    .line 153
    iput v9, v8, Lxwt;->b:I

    .line 154
    .line 155
    invoke-virtual {v6}, Laawz;->O()V

    .line 156
    .line 157
    .line 158
    iget-object v8, v6, Laawz;->b:Laaxe;

    .line 159
    .line 160
    check-cast v8, Lxwt;

    .line 161
    .line 162
    iget v9, v8, Lxwt;->b:I

    .line 163
    .line 164
    or-int/2addr v9, v10

    .line 165
    iput v9, v8, Lxwt;->b:I

    .line 166
    .line 167
    iput-boolean v1, v8, Lxwt;->d:Z

    .line 168
    .line 169
    invoke-virtual {v6}, Laawz;->O()V

    .line 170
    .line 171
    .line 172
    iget-object v1, v6, Laawz;->b:Laaxe;

    .line 173
    .line 174
    check-cast v1, Lxwt;

    .line 175
    .line 176
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 177
    .line 178
    .line 179
    iget v8, v1, Lxwt;->b:I

    .line 180
    .line 181
    or-int/lit16 v8, v8, 0x100

    .line 182
    .line 183
    iput v8, v1, Lxwt;->b:I

    .line 184
    .line 185
    iput-object v2, v1, Lxwt;->j:Ljava/lang/String;

    .line 186
    .line 187
    invoke-virtual {v6}, Laawz;->O()V

    .line 188
    .line 189
    .line 190
    iget-object v1, v6, Laawz;->b:Laaxe;

    .line 191
    .line 192
    check-cast v1, Lxwt;

    .line 193
    .line 194
    iget v2, v3, Labbe;->m:I

    .line 195
    .line 196
    iput v2, v1, Lxwt;->e:I

    .line 197
    .line 198
    iget v2, v1, Lxwt;->b:I

    .line 199
    .line 200
    or-int/lit8 v2, v2, 0x8

    .line 201
    .line 202
    iput v2, v1, Lxwt;->b:I

    .line 203
    .line 204
    invoke-virtual {v6}, Laawz;->O()V

    .line 205
    .line 206
    .line 207
    iget-object v1, v6, Laawz;->b:Laaxe;

    .line 208
    .line 209
    check-cast v1, Lxwt;

    .line 210
    .line 211
    iget v2, v1, Lxwt;->b:I

    .line 212
    .line 213
    or-int/lit8 v2, v2, 0x10

    .line 214
    .line 215
    iput v2, v1, Lxwt;->b:I

    .line 216
    .line 217
    iput v4, v1, Lxwt;->f:I

    .line 218
    .line 219
    invoke-virtual {v6}, Laawz;->O()V

    .line 220
    .line 221
    .line 222
    iget-object v1, v6, Laawz;->b:Laaxe;

    .line 223
    .line 224
    check-cast v1, Lxwt;

    .line 225
    .line 226
    iget v2, v1, Lxwt;->b:I

    .line 227
    .line 228
    or-int/lit16 v2, v2, 0x80

    .line 229
    .line 230
    iput v2, v1, Lxwt;->b:I

    .line 231
    .line 232
    iput v5, v1, Lxwt;->i:I

    .line 233
    .line 234
    iget-object v1, v0, Lirx;->a:Laawz;

    .line 235
    .line 236
    invoke-virtual {v1}, Laawz;->O()V

    .line 237
    .line 238
    .line 239
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 240
    .line 241
    check-cast v2, Lxqz;

    .line 242
    .line 243
    invoke-virtual {v6}, Laawz;->J()Laaxe;

    .line 244
    .line 245
    .line 246
    move-result-object v3

    .line 247
    check-cast v3, Lxwt;

    .line 248
    .line 249
    sget-object v4, Lxqz;->a:Lxqz;

    .line 250
    .line 251
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 252
    .line 253
    .line 254
    iput-object v3, v2, Lxqz;->bi:Lxwt;

    .line 255
    .line 256
    iget v3, v2, Lxqz;->f:I

    .line 257
    .line 258
    or-int/2addr v3, v7

    .line 259
    iput v3, v2, Lxqz;->f:I

    .line 260
    .line 261
    const/16 v2, 0x182

    .line 262
    .line 263
    invoke-virtual {v0, v1, v2}, Lirx;->c(Laawz;I)V

    .line 264
    .line 265
    .line 266
    return v13

    .line 267
    :cond_3
    sget-object v2, Lisb;->b:Lisb;

    .line 268
    .line 269
    if-ne v2, v1, :cond_7

    .line 270
    .line 271
    aget-object v1, p2, v14

    .line 272
    .line 273
    if-nez v1, :cond_4

    .line 274
    .line 275
    sget-object v0, Liry;->f:Lxhg;

    .line 276
    .line 277
    sget-object v1, Lood;->a:Lood;

    .line 278
    .line 279
    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 280
    .line 281
    .line 282
    move-result-object v0

    .line 283
    const/16 v1, 0x2f

    .line 284
    .line 285
    invoke-interface {v0, v12, v11, v1, v15}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 286
    .line 287
    .line 288
    move-result-object v0

    .line 289
    check-cast v0, Lxhd;

    .line 290
    .line 291
    invoke-interface {v0, v6}, Lxhd;->t(Ljava/lang/String;)V

    .line 292
    .line 293
    .line 294
    goto/16 :goto_0

    .line 295
    .line 296
    :cond_4
    aget-object v2, p2, v9

    .line 297
    .line 298
    if-nez v2, :cond_5

    .line 299
    .line 300
    sget-object v0, Liry;->f:Lxhg;

    .line 301
    .line 302
    sget-object v1, Lood;->a:Lood;

    .line 303
    .line 304
    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 305
    .line 306
    .line 307
    move-result-object v0

    .line 308
    const/16 v1, 0x33

    .line 309
    .line 310
    invoke-interface {v0, v12, v11, v1, v15}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 311
    .line 312
    .line 313
    move-result-object v0

    .line 314
    check-cast v0, Lxhd;

    .line 315
    .line 316
    invoke-interface {v0, v5}, Lxhd;->t(Ljava/lang/String;)V

    .line 317
    .line 318
    .line 319
    goto/16 :goto_0

    .line 320
    .line 321
    :cond_5
    aget-object v2, p2, v10

    .line 322
    .line 323
    if-nez v2, :cond_6

    .line 324
    .line 325
    sget-object v0, Liry;->f:Lxhg;

    .line 326
    .line 327
    sget-object v1, Lood;->a:Lood;

    .line 328
    .line 329
    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 330
    .line 331
    .line 332
    move-result-object v0

    .line 333
    const/16 v1, 0x37

    .line 334
    .line 335
    invoke-interface {v0, v12, v11, v1, v15}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 336
    .line 337
    .line 338
    move-result-object v0

    .line 339
    check-cast v0, Lxhd;

    .line 340
    .line 341
    invoke-interface {v0, v4}, Lxhd;->t(Ljava/lang/String;)V

    .line 342
    .line 343
    .line 344
    goto/16 :goto_0

    .line 345
    .line 346
    :cond_6
    iget-object v0, v0, Liry;->g:Lirx;

    .line 347
    .line 348
    check-cast v1, Ljava/lang/Boolean;

    .line 349
    .line 350
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 351
    .line 352
    .line 353
    move-result v1

    .line 354
    aget-object v2, p2, v13

    .line 355
    .line 356
    check-cast v2, Ljava/lang/String;

    .line 357
    .line 358
    aget-object v3, p2, v8

    .line 359
    .line 360
    check-cast v3, Labbe;

    .line 361
    .line 362
    aget-object v4, p2, v9

    .line 363
    .line 364
    check-cast v4, Ljava/lang/Number;

    .line 365
    .line 366
    invoke-virtual {v4}, Ljava/lang/Number;->intValue()I

    .line 367
    .line 368
    .line 369
    move-result v4

    .line 370
    aget-object v5, p2, v10

    .line 371
    .line 372
    check-cast v5, Ljava/lang/Number;

    .line 373
    .line 374
    invoke-virtual {v5}, Ljava/lang/Number;->intValue()I

    .line 375
    .line 376
    .line 377
    move-result v5

    .line 378
    sget-object v6, Lxwt;->a:Lxwt;

    .line 379
    .line 380
    invoke-virtual {v6}, Laaxe;->n()Laawz;

    .line 381
    .line 382
    .line 383
    move-result-object v6

    .line 384
    invoke-virtual {v6}, Laawz;->O()V

    .line 385
    .line 386
    .line 387
    iget-object v8, v6, Laawz;->b:Laaxe;

    .line 388
    .line 389
    check-cast v8, Lxwt;

    .line 390
    .line 391
    iput v9, v8, Lxwt;->c:I

    .line 392
    .line 393
    iget v9, v8, Lxwt;->b:I

    .line 394
    .line 395
    or-int/2addr v9, v13

    .line 396
    iput v9, v8, Lxwt;->b:I

    .line 397
    .line 398
    invoke-virtual {v6}, Laawz;->O()V

    .line 399
    .line 400
    .line 401
    iget-object v8, v6, Laawz;->b:Laaxe;

    .line 402
    .line 403
    check-cast v8, Lxwt;

    .line 404
    .line 405
    iget v9, v8, Lxwt;->b:I

    .line 406
    .line 407
    or-int/2addr v9, v10

    .line 408
    iput v9, v8, Lxwt;->b:I

    .line 409
    .line 410
    iput-boolean v1, v8, Lxwt;->d:Z

    .line 411
    .line 412
    invoke-virtual {v6}, Laawz;->O()V

    .line 413
    .line 414
    .line 415
    iget-object v1, v6, Laawz;->b:Laaxe;

    .line 416
    .line 417
    check-cast v1, Lxwt;

    .line 418
    .line 419
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 420
    .line 421
    .line 422
    iget v8, v1, Lxwt;->b:I

    .line 423
    .line 424
    or-int/lit16 v8, v8, 0x100

    .line 425
    .line 426
    iput v8, v1, Lxwt;->b:I

    .line 427
    .line 428
    iput-object v2, v1, Lxwt;->j:Ljava/lang/String;

    .line 429
    .line 430
    invoke-virtual {v6}, Laawz;->O()V

    .line 431
    .line 432
    .line 433
    iget-object v1, v6, Laawz;->b:Laaxe;

    .line 434
    .line 435
    check-cast v1, Lxwt;

    .line 436
    .line 437
    iget v2, v3, Labbe;->m:I

    .line 438
    .line 439
    iput v2, v1, Lxwt;->e:I

    .line 440
    .line 441
    iget v2, v1, Lxwt;->b:I

    .line 442
    .line 443
    or-int/lit8 v2, v2, 0x8

    .line 444
    .line 445
    iput v2, v1, Lxwt;->b:I

    .line 446
    .line 447
    invoke-virtual {v6}, Laawz;->O()V

    .line 448
    .line 449
    .line 450
    iget-object v1, v6, Laawz;->b:Laaxe;

    .line 451
    .line 452
    check-cast v1, Lxwt;

    .line 453
    .line 454
    iget v2, v1, Lxwt;->b:I

    .line 455
    .line 456
    or-int/lit8 v2, v2, 0x10

    .line 457
    .line 458
    iput v2, v1, Lxwt;->b:I

    .line 459
    .line 460
    iput v4, v1, Lxwt;->f:I

    .line 461
    .line 462
    invoke-virtual {v6}, Laawz;->O()V

    .line 463
    .line 464
    .line 465
    iget-object v1, v6, Laawz;->b:Laaxe;

    .line 466
    .line 467
    check-cast v1, Lxwt;

    .line 468
    .line 469
    iget v2, v1, Lxwt;->b:I

    .line 470
    .line 471
    or-int/lit16 v2, v2, 0x80

    .line 472
    .line 473
    iput v2, v1, Lxwt;->b:I

    .line 474
    .line 475
    iput v5, v1, Lxwt;->i:I

    .line 476
    .line 477
    iget-object v1, v0, Lirx;->a:Laawz;

    .line 478
    .line 479
    invoke-virtual {v1}, Laawz;->O()V

    .line 480
    .line 481
    .line 482
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 483
    .line 484
    check-cast v2, Lxqz;

    .line 485
    .line 486
    invoke-virtual {v6}, Laawz;->J()Laaxe;

    .line 487
    .line 488
    .line 489
    move-result-object v3

    .line 490
    check-cast v3, Lxwt;

    .line 491
    .line 492
    sget-object v4, Lxqz;->a:Lxqz;

    .line 493
    .line 494
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 495
    .line 496
    .line 497
    iput-object v3, v2, Lxqz;->bi:Lxwt;

    .line 498
    .line 499
    iget v3, v2, Lxqz;->f:I

    .line 500
    .line 501
    or-int/2addr v3, v7

    .line 502
    iput v3, v2, Lxqz;->f:I

    .line 503
    .line 504
    const/16 v2, 0x181

    .line 505
    .line 506
    invoke-virtual {v0, v1, v2}, Lirx;->c(Laawz;I)V

    .line 507
    .line 508
    .line 509
    return v13

    .line 510
    :cond_7
    sget-object v2, Lisb;->a:Lisb;

    .line 511
    .line 512
    if-ne v2, v1, :cond_b

    .line 513
    .line 514
    aget-object v1, p2, v14

    .line 515
    .line 516
    if-nez v1, :cond_8

    .line 517
    .line 518
    sget-object v0, Liry;->f:Lxhg;

    .line 519
    .line 520
    sget-object v1, Lood;->a:Lood;

    .line 521
    .line 522
    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 523
    .line 524
    .line 525
    move-result-object v0

    .line 526
    const/16 v1, 0x3e

    .line 527
    .line 528
    invoke-interface {v0, v12, v11, v1, v15}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 529
    .line 530
    .line 531
    move-result-object v0

    .line 532
    check-cast v0, Lxhd;

    .line 533
    .line 534
    invoke-interface {v0, v6}, Lxhd;->t(Ljava/lang/String;)V

    .line 535
    .line 536
    .line 537
    goto/16 :goto_0

    .line 538
    .line 539
    :cond_8
    aget-object v2, p2, v9

    .line 540
    .line 541
    if-nez v2, :cond_9

    .line 542
    .line 543
    sget-object v0, Liry;->f:Lxhg;

    .line 544
    .line 545
    sget-object v1, Lood;->a:Lood;

    .line 546
    .line 547
    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 548
    .line 549
    .line 550
    move-result-object v0

    .line 551
    const/16 v1, 0x42

    .line 552
    .line 553
    invoke-interface {v0, v12, v11, v1, v15}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 554
    .line 555
    .line 556
    move-result-object v0

    .line 557
    check-cast v0, Lxhd;

    .line 558
    .line 559
    invoke-interface {v0, v5}, Lxhd;->t(Ljava/lang/String;)V

    .line 560
    .line 561
    .line 562
    goto/16 :goto_0

    .line 563
    .line 564
    :cond_9
    aget-object v2, p2, v10

    .line 565
    .line 566
    if-nez v2, :cond_a

    .line 567
    .line 568
    sget-object v0, Liry;->f:Lxhg;

    .line 569
    .line 570
    sget-object v1, Lood;->a:Lood;

    .line 571
    .line 572
    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 573
    .line 574
    .line 575
    move-result-object v0

    .line 576
    const/16 v1, 0x46

    .line 577
    .line 578
    invoke-interface {v0, v12, v11, v1, v15}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 579
    .line 580
    .line 581
    move-result-object v0

    .line 582
    check-cast v0, Lxhd;

    .line 583
    .line 584
    invoke-interface {v0, v4}, Lxhd;->t(Ljava/lang/String;)V

    .line 585
    .line 586
    .line 587
    goto/16 :goto_0

    .line 588
    .line 589
    :cond_a
    iget-object v0, v0, Liry;->g:Lirx;

    .line 590
    .line 591
    check-cast v1, Ljava/lang/Boolean;

    .line 592
    .line 593
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 594
    .line 595
    .line 596
    move-result v1

    .line 597
    aget-object v2, p2, v13

    .line 598
    .line 599
    check-cast v2, Ljava/lang/String;

    .line 600
    .line 601
    aget-object v3, p2, v8

    .line 602
    .line 603
    check-cast v3, Labbe;

    .line 604
    .line 605
    aget-object v4, p2, v9

    .line 606
    .line 607
    check-cast v4, Ljava/lang/Number;

    .line 608
    .line 609
    invoke-virtual {v4}, Ljava/lang/Number;->intValue()I

    .line 610
    .line 611
    .line 612
    move-result v4

    .line 613
    aget-object v5, p2, v10

    .line 614
    .line 615
    check-cast v5, Ljava/lang/Number;

    .line 616
    .line 617
    invoke-virtual {v5}, Ljava/lang/Number;->intValue()I

    .line 618
    .line 619
    .line 620
    move-result v5

    .line 621
    sget-object v6, Lxwt;->a:Lxwt;

    .line 622
    .line 623
    invoke-virtual {v6}, Laaxe;->n()Laawz;

    .line 624
    .line 625
    .line 626
    move-result-object v6

    .line 627
    invoke-virtual {v6}, Laawz;->O()V

    .line 628
    .line 629
    .line 630
    iget-object v8, v6, Laawz;->b:Laaxe;

    .line 631
    .line 632
    check-cast v8, Lxwt;

    .line 633
    .line 634
    iput v13, v8, Lxwt;->c:I

    .line 635
    .line 636
    iget v9, v8, Lxwt;->b:I

    .line 637
    .line 638
    or-int/2addr v9, v13

    .line 639
    iput v9, v8, Lxwt;->b:I

    .line 640
    .line 641
    invoke-virtual {v6}, Laawz;->O()V

    .line 642
    .line 643
    .line 644
    iget-object v8, v6, Laawz;->b:Laaxe;

    .line 645
    .line 646
    check-cast v8, Lxwt;

    .line 647
    .line 648
    iget v9, v8, Lxwt;->b:I

    .line 649
    .line 650
    or-int/2addr v9, v10

    .line 651
    iput v9, v8, Lxwt;->b:I

    .line 652
    .line 653
    iput-boolean v1, v8, Lxwt;->d:Z

    .line 654
    .line 655
    invoke-virtual {v6}, Laawz;->O()V

    .line 656
    .line 657
    .line 658
    iget-object v1, v6, Laawz;->b:Laaxe;

    .line 659
    .line 660
    check-cast v1, Lxwt;

    .line 661
    .line 662
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 663
    .line 664
    .line 665
    iget v8, v1, Lxwt;->b:I

    .line 666
    .line 667
    or-int/lit16 v8, v8, 0x100

    .line 668
    .line 669
    iput v8, v1, Lxwt;->b:I

    .line 670
    .line 671
    iput-object v2, v1, Lxwt;->j:Ljava/lang/String;

    .line 672
    .line 673
    invoke-virtual {v6}, Laawz;->O()V

    .line 674
    .line 675
    .line 676
    iget-object v1, v6, Laawz;->b:Laaxe;

    .line 677
    .line 678
    check-cast v1, Lxwt;

    .line 679
    .line 680
    iget v2, v3, Labbe;->m:I

    .line 681
    .line 682
    iput v2, v1, Lxwt;->e:I

    .line 683
    .line 684
    iget v2, v1, Lxwt;->b:I

    .line 685
    .line 686
    or-int/lit8 v2, v2, 0x8

    .line 687
    .line 688
    iput v2, v1, Lxwt;->b:I

    .line 689
    .line 690
    invoke-virtual {v6}, Laawz;->O()V

    .line 691
    .line 692
    .line 693
    iget-object v1, v6, Laawz;->b:Laaxe;

    .line 694
    .line 695
    check-cast v1, Lxwt;

    .line 696
    .line 697
    iget v2, v1, Lxwt;->b:I

    .line 698
    .line 699
    or-int/lit8 v2, v2, 0x10

    .line 700
    .line 701
    iput v2, v1, Lxwt;->b:I

    .line 702
    .line 703
    iput v4, v1, Lxwt;->f:I

    .line 704
    .line 705
    invoke-virtual {v6}, Laawz;->O()V

    .line 706
    .line 707
    .line 708
    iget-object v1, v6, Laawz;->b:Laaxe;

    .line 709
    .line 710
    check-cast v1, Lxwt;

    .line 711
    .line 712
    iget v2, v1, Lxwt;->b:I

    .line 713
    .line 714
    or-int/lit16 v2, v2, 0x80

    .line 715
    .line 716
    iput v2, v1, Lxwt;->b:I

    .line 717
    .line 718
    iput v5, v1, Lxwt;->i:I

    .line 719
    .line 720
    iget-object v1, v0, Lirx;->a:Laawz;

    .line 721
    .line 722
    invoke-virtual {v1}, Laawz;->O()V

    .line 723
    .line 724
    .line 725
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 726
    .line 727
    check-cast v2, Lxqz;

    .line 728
    .line 729
    invoke-virtual {v6}, Laawz;->J()Laaxe;

    .line 730
    .line 731
    .line 732
    move-result-object v3

    .line 733
    check-cast v3, Lxwt;

    .line 734
    .line 735
    sget-object v4, Lxqz;->a:Lxqz;

    .line 736
    .line 737
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 738
    .line 739
    .line 740
    iput-object v3, v2, Lxqz;->bi:Lxwt;

    .line 741
    .line 742
    iget v3, v2, Lxqz;->f:I

    .line 743
    .line 744
    or-int/2addr v3, v7

    .line 745
    iput v3, v2, Lxqz;->f:I

    .line 746
    .line 747
    const/16 v2, 0x17f

    .line 748
    .line 749
    invoke-virtual {v0, v1, v2}, Lirx;->c(Laawz;I)V

    .line 750
    .line 751
    .line 752
    return v13

    .line 753
    :cond_b
    sget-object v2, Lisb;->d:Lisb;

    .line 754
    .line 755
    if-ne v2, v1, :cond_c

    .line 756
    .line 757
    iget-object v0, v0, Liry;->g:Lirx;

    .line 758
    .line 759
    aget-object v1, p2, v14

    .line 760
    .line 761
    check-cast v1, Labbe;

    .line 762
    .line 763
    sget-object v2, Lxwt;->a:Lxwt;

    .line 764
    .line 765
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 766
    .line 767
    .line 768
    move-result-object v2

    .line 769
    invoke-virtual {v2}, Laawz;->O()V

    .line 770
    .line 771
    .line 772
    iget-object v3, v2, Laawz;->b:Laaxe;

    .line 773
    .line 774
    check-cast v3, Lxwt;

    .line 775
    .line 776
    iput v8, v3, Lxwt;->c:I

    .line 777
    .line 778
    iget v4, v3, Lxwt;->b:I

    .line 779
    .line 780
    or-int/2addr v4, v13

    .line 781
    iput v4, v3, Lxwt;->b:I

    .line 782
    .line 783
    invoke-virtual {v2}, Laawz;->O()V

    .line 784
    .line 785
    .line 786
    iget-object v3, v2, Laawz;->b:Laaxe;

    .line 787
    .line 788
    check-cast v3, Lxwt;

    .line 789
    .line 790
    iget v1, v1, Labbe;->m:I

    .line 791
    .line 792
    iput v1, v3, Lxwt;->e:I

    .line 793
    .line 794
    iget v1, v3, Lxwt;->b:I

    .line 795
    .line 796
    or-int/lit8 v1, v1, 0x8

    .line 797
    .line 798
    iput v1, v3, Lxwt;->b:I

    .line 799
    .line 800
    iget-object v1, v0, Lirx;->a:Laawz;

    .line 801
    .line 802
    invoke-virtual {v1}, Laawz;->O()V

    .line 803
    .line 804
    .line 805
    iget-object v3, v1, Laawz;->b:Laaxe;

    .line 806
    .line 807
    check-cast v3, Lxqz;

    .line 808
    .line 809
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 810
    .line 811
    .line 812
    move-result-object v2

    .line 813
    check-cast v2, Lxwt;

    .line 814
    .line 815
    sget-object v4, Lxqz;->a:Lxqz;

    .line 816
    .line 817
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 818
    .line 819
    .line 820
    iput-object v2, v3, Lxqz;->bi:Lxwt;

    .line 821
    .line 822
    iget v2, v3, Lxqz;->f:I

    .line 823
    .line 824
    or-int/2addr v2, v7

    .line 825
    iput v2, v3, Lxqz;->f:I

    .line 826
    .line 827
    const/16 v2, 0x180

    .line 828
    .line 829
    invoke-virtual {v0, v1, v2}, Lirx;->c(Laawz;I)V

    .line 830
    .line 831
    .line 832
    return v13

    .line 833
    :cond_c
    sget-object v2, Lisb;->e:Lisb;

    .line 834
    .line 835
    if-ne v2, v1, :cond_e

    .line 836
    .line 837
    aget-object v1, p2, v13

    .line 838
    .line 839
    if-nez v1, :cond_d

    .line 840
    .line 841
    sget-object v0, Liry;->f:Lxhg;

    .line 842
    .line 843
    sget-object v1, Lood;->a:Lood;

    .line 844
    .line 845
    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 846
    .line 847
    .line 848
    move-result-object v0

    .line 849
    const/16 v1, 0x50

    .line 850
    .line 851
    invoke-interface {v0, v12, v11, v1, v15}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 852
    .line 853
    .line 854
    move-result-object v0

    .line 855
    check-cast v0, Lxhd;

    .line 856
    .line 857
    const-string v1, "the 1th argument is null!"

    .line 858
    .line 859
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 860
    .line 861
    .line 862
    goto/16 :goto_0

    .line 863
    .line 864
    :cond_d
    iget-object v0, v0, Liry;->g:Lirx;

    .line 865
    .line 866
    aget-object v2, p2, v14

    .line 867
    .line 868
    check-cast v2, Labbe;

    .line 869
    .line 870
    check-cast v1, Ljava/lang/Number;

    .line 871
    .line 872
    invoke-virtual {v1}, Ljava/lang/Number;->intValue()I

    .line 873
    .line 874
    .line 875
    move-result v1

    .line 876
    aget-object v4, p2, v8

    .line 877
    .line 878
    check-cast v4, Lj$/time/Duration;

    .line 879
    .line 880
    sget-object v5, Lxwt;->a:Lxwt;

    .line 881
    .line 882
    invoke-virtual {v5}, Laaxe;->n()Laawz;

    .line 883
    .line 884
    .line 885
    move-result-object v5

    .line 886
    invoke-virtual {v5}, Laawz;->O()V

    .line 887
    .line 888
    .line 889
    iget-object v6, v5, Laawz;->b:Laaxe;

    .line 890
    .line 891
    check-cast v6, Lxwt;

    .line 892
    .line 893
    const/4 v8, 0x5

    .line 894
    iput v8, v6, Lxwt;->c:I

    .line 895
    .line 896
    iget v8, v6, Lxwt;->b:I

    .line 897
    .line 898
    or-int/2addr v8, v13

    .line 899
    iput v8, v6, Lxwt;->b:I

    .line 900
    .line 901
    invoke-virtual {v5}, Laawz;->O()V

    .line 902
    .line 903
    .line 904
    iget-object v6, v5, Laawz;->b:Laaxe;

    .line 905
    .line 906
    check-cast v6, Lxwt;

    .line 907
    .line 908
    iget v2, v2, Labbe;->m:I

    .line 909
    .line 910
    iput v2, v6, Lxwt;->e:I

    .line 911
    .line 912
    iget v2, v6, Lxwt;->b:I

    .line 913
    .line 914
    or-int/lit8 v2, v2, 0x8

    .line 915
    .line 916
    iput v2, v6, Lxwt;->b:I

    .line 917
    .line 918
    invoke-virtual {v5}, Laawz;->O()V

    .line 919
    .line 920
    .line 921
    iget-object v2, v5, Laawz;->b:Laaxe;

    .line 922
    .line 923
    check-cast v2, Lxwt;

    .line 924
    .line 925
    iget v6, v2, Lxwt;->b:I

    .line 926
    .line 927
    or-int/2addr v6, v3

    .line 928
    iput v6, v2, Lxwt;->b:I

    .line 929
    .line 930
    iput v1, v2, Lxwt;->g:I

    .line 931
    .line 932
    invoke-virtual {v4}, Lj$/time/Duration;->toMillis()J

    .line 933
    .line 934
    .line 935
    move-result-wide v1

    .line 936
    invoke-virtual {v5}, Laawz;->O()V

    .line 937
    .line 938
    .line 939
    iget-object v3, v5, Laawz;->b:Laaxe;

    .line 940
    .line 941
    check-cast v3, Lxwt;

    .line 942
    .line 943
    iget v4, v3, Lxwt;->b:I

    .line 944
    .line 945
    or-int/lit8 v4, v4, 0x40

    .line 946
    .line 947
    iput v4, v3, Lxwt;->b:I

    .line 948
    .line 949
    iput-wide v1, v3, Lxwt;->h:J

    .line 950
    .line 951
    iget-object v1, v0, Lirx;->a:Laawz;

    .line 952
    .line 953
    invoke-virtual {v1}, Laawz;->O()V

    .line 954
    .line 955
    .line 956
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 957
    .line 958
    check-cast v2, Lxqz;

    .line 959
    .line 960
    invoke-virtual {v5}, Laawz;->J()Laaxe;

    .line 961
    .line 962
    .line 963
    move-result-object v3

    .line 964
    check-cast v3, Lxwt;

    .line 965
    .line 966
    sget-object v4, Lxqz;->a:Lxqz;

    .line 967
    .line 968
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 969
    .line 970
    .line 971
    iput-object v3, v2, Lxqz;->bi:Lxwt;

    .line 972
    .line 973
    iget v3, v2, Lxqz;->f:I

    .line 974
    .line 975
    or-int/2addr v3, v7

    .line 976
    iput v3, v2, Lxqz;->f:I

    .line 977
    .line 978
    const/16 v2, 0x185

    .line 979
    .line 980
    invoke-virtual {v0, v1, v2}, Lirx;->c(Laawz;I)V

    .line 981
    .line 982
    .line 983
    return v13

    .line 984
    :cond_e
    sget-object v2, Lisb;->f:Lisb;

    .line 985
    .line 986
    const/high16 v3, 0x1000000

    .line 987
    .line 988
    if-ne v2, v1, :cond_f

    .line 989
    .line 990
    iget-object v0, v0, Liry;->g:Lirx;

    .line 991
    .line 992
    aget-object v1, p2, v14

    .line 993
    .line 994
    check-cast v1, Lhfz;

    .line 995
    .line 996
    sget-object v2, Lxvl;->a:Lxvl;

    .line 997
    .line 998
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 999
    .line 1000
    .line 1001
    move-result-object v2

    .line 1002
    invoke-virtual {v2}, Laawz;->O()V

    .line 1003
    .line 1004
    .line 1005
    iget-object v4, v2, Laawz;->b:Laaxe;

    .line 1006
    .line 1007
    check-cast v4, Lxvl;

    .line 1008
    .line 1009
    iget v1, v1, Lhfz;->m:I

    .line 1010
    .line 1011
    iput v1, v4, Lxvl;->c:I

    .line 1012
    .line 1013
    iget v1, v4, Lxvl;->b:I

    .line 1014
    .line 1015
    or-int/2addr v1, v13

    .line 1016
    iput v1, v4, Lxvl;->b:I

    .line 1017
    .line 1018
    iget-object v1, v0, Lirx;->a:Laawz;

    .line 1019
    .line 1020
    invoke-virtual {v1}, Laawz;->O()V

    .line 1021
    .line 1022
    .line 1023
    iget-object v4, v1, Laawz;->b:Laaxe;

    .line 1024
    .line 1025
    check-cast v4, Lxqz;

    .line 1026
    .line 1027
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 1028
    .line 1029
    .line 1030
    move-result-object v2

    .line 1031
    check-cast v2, Lxvl;

    .line 1032
    .line 1033
    sget-object v5, Lxqz;->a:Lxqz;

    .line 1034
    .line 1035
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1036
    .line 1037
    .line 1038
    iput-object v2, v4, Lxqz;->bh:Lxvl;

    .line 1039
    .line 1040
    iget v2, v4, Lxqz;->f:I

    .line 1041
    .line 1042
    or-int/2addr v2, v3

    .line 1043
    iput v2, v4, Lxqz;->f:I

    .line 1044
    .line 1045
    const/16 v2, 0x186

    .line 1046
    .line 1047
    invoke-virtual {v0, v1, v2}, Lirx;->c(Laawz;I)V

    .line 1048
    .line 1049
    .line 1050
    goto :goto_1

    .line 1051
    :cond_f
    sget-object v2, Lisb;->g:Lisb;

    .line 1052
    .line 1053
    if-ne v2, v1, :cond_10

    .line 1054
    .line 1055
    iget-object v0, v0, Liry;->g:Lirx;

    .line 1056
    .line 1057
    aget-object v1, p2, v14

    .line 1058
    .line 1059
    check-cast v1, Lhfz;

    .line 1060
    .line 1061
    aget-object v2, p2, v13

    .line 1062
    .line 1063
    check-cast v2, Lxvj;

    .line 1064
    .line 1065
    sget-object v4, Lxvl;->a:Lxvl;

    .line 1066
    .line 1067
    invoke-virtual {v4}, Laaxe;->n()Laawz;

    .line 1068
    .line 1069
    .line 1070
    move-result-object v4

    .line 1071
    invoke-virtual {v4}, Laawz;->O()V

    .line 1072
    .line 1073
    .line 1074
    iget-object v5, v4, Laawz;->b:Laaxe;

    .line 1075
    .line 1076
    check-cast v5, Lxvl;

    .line 1077
    .line 1078
    iget v1, v1, Lhfz;->m:I

    .line 1079
    .line 1080
    iput v1, v5, Lxvl;->c:I

    .line 1081
    .line 1082
    iget v1, v5, Lxvl;->b:I

    .line 1083
    .line 1084
    or-int/2addr v1, v13

    .line 1085
    iput v1, v5, Lxvl;->b:I

    .line 1086
    .line 1087
    invoke-virtual {v4}, Laawz;->O()V

    .line 1088
    .line 1089
    .line 1090
    iget-object v1, v4, Laawz;->b:Laaxe;

    .line 1091
    .line 1092
    check-cast v1, Lxvl;

    .line 1093
    .line 1094
    iget v2, v2, Lxvj;->k:I

    .line 1095
    .line 1096
    iput v2, v1, Lxvl;->d:I

    .line 1097
    .line 1098
    iget v2, v1, Lxvl;->b:I

    .line 1099
    .line 1100
    or-int/2addr v2, v8

    .line 1101
    iput v2, v1, Lxvl;->b:I

    .line 1102
    .line 1103
    iget-object v1, v0, Lirx;->a:Laawz;

    .line 1104
    .line 1105
    invoke-virtual {v1}, Laawz;->O()V

    .line 1106
    .line 1107
    .line 1108
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 1109
    .line 1110
    check-cast v2, Lxqz;

    .line 1111
    .line 1112
    invoke-virtual {v4}, Laawz;->J()Laaxe;

    .line 1113
    .line 1114
    .line 1115
    move-result-object v4

    .line 1116
    check-cast v4, Lxvl;

    .line 1117
    .line 1118
    sget-object v5, Lxqz;->a:Lxqz;

    .line 1119
    .line 1120
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1121
    .line 1122
    .line 1123
    iput-object v4, v2, Lxqz;->bh:Lxvl;

    .line 1124
    .line 1125
    iget v4, v2, Lxqz;->f:I

    .line 1126
    .line 1127
    or-int/2addr v4, v3

    .line 1128
    iput v4, v2, Lxqz;->f:I

    .line 1129
    .line 1130
    const/16 v2, 0x187

    .line 1131
    .line 1132
    invoke-virtual {v0, v1, v2}, Lirx;->c(Laawz;I)V

    .line 1133
    .line 1134
    .line 1135
    goto :goto_1

    .line 1136
    :cond_10
    sget-object v0, Liry;->f:Lxhg;

    .line 1137
    .line 1138
    sget-object v2, Lood;->a:Lood;

    .line 1139
    .line 1140
    invoke-virtual {v0, v2}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 1141
    .line 1142
    .line 1143
    move-result-object v0

    .line 1144
    const/16 v2, 0x5c

    .line 1145
    .line 1146
    invoke-interface {v0, v12, v11, v2, v15}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1147
    .line 1148
    .line 1149
    move-result-object v0

    .line 1150
    check-cast v0, Lxhd;

    .line 1151
    .line 1152
    const-string v2, "unhandled metricsType: %s"

    .line 1153
    .line 1154
    invoke-interface {v0, v2, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 1155
    .line 1156
    .line 1157
    :goto_0
    move v13, v14

    .line 1158
    :goto_1
    return v13
.end method
