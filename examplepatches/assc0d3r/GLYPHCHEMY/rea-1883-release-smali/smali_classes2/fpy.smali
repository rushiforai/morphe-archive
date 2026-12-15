.class public final Lfpy;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final synthetic j:I

.field private static final k:Lxhg;

.field private static final l:Lwsg;

.field private static final m:Lwsg;


# instance fields
.field public a:Landroid/util/SparseIntArray;

.field public b:[Ljava/lang/String;

.field public c:[I

.field d:[Ljava/lang/String;

.field e:[Ljava/lang/String;

.field f:[Ljava/lang/String;

.field g:[Ljava/lang/String;

.field public h:[I

.field public i:[I


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/chinese/WordExplanationMap"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lfpy;->k:Lxhg;

    .line 8
    .line 9
    const/16 v0, 0x2c

    .line 10
    .line 11
    invoke-static {v0}, Lwsg;->b(C)Lwsg;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    sput-object v0, Lfpy;->l:Lwsg;

    .line 16
    .line 17
    const-string v0, "\\s+"

    .line 18
    .line 19
    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    invoke-static {v0}, Lwsg;->e(Ljava/util/regex/Pattern;)Lwsg;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    sput-object v0, Lfpy;->m:Lwsg;

    .line 28
    .line 29
    return-void
.end method

.method public constructor <init>(Ljava/io/InputStream;Ljava/io/InputStream;Ljava/io/InputStream;)V
    .locals 21

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    const-string v2, "loadIntermediateWordExplanationData"

    .line 4
    .line 5
    const-string v3, "com/google/android/apps/inputmethod/libs/chinese/WordExplanationMap"

    .line 6
    .line 7
    invoke-direct {v1}, Ljava/lang/Object;-><init>()V

    .line 8
    .line 9
    .line 10
    invoke-static/range {p2 .. p2}, Lfpy;->g(Ljava/io/InputStream;)Ljava/util/SortedMap;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    invoke-static/range {p3 .. p3}, Lfpy;->g(Ljava/io/InputStream;)Ljava/util/SortedMap;

    .line 15
    .line 16
    .line 17
    move-result-object v4

    .line 18
    new-instance v5, Ljava/util/TreeMap;

    .line 19
    .line 20
    invoke-direct {v5}, Ljava/util/TreeMap;-><init>()V

    .line 21
    .line 22
    .line 23
    const-string v6, "WordExplanationMap.java"

    .line 24
    .line 25
    const/4 v8, 0x2

    .line 26
    const/4 v9, 0x1

    .line 27
    const/4 v10, 0x0

    .line 28
    :try_start_0
    new-instance v11, Ljava/io/BufferedReader;

    .line 29
    .line 30
    new-instance v12, Ljava/io/InputStreamReader;

    .line 31
    .line 32
    move-object/from16 v13, p1

    .line 33
    .line 34
    invoke-direct {v12, v13}, Ljava/io/InputStreamReader;-><init>(Ljava/io/InputStream;)V

    .line 35
    .line 36
    .line 37
    invoke-direct {v11, v12}, Ljava/io/BufferedReader;-><init>(Ljava/io/Reader;)V
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_1

    .line 38
    .line 39
    .line 40
    const/4 v12, 0x3

    .line 41
    :try_start_1
    new-array v12, v12, [Ljava/lang/String;

    .line 42
    .line 43
    :goto_0
    invoke-virtual {v11}, Ljava/io/BufferedReader;->readLine()Ljava/lang/String;

    .line 44
    .line 45
    .line 46
    move-result-object v13

    .line 47
    if-eqz v13, :cond_9

    .line 48
    .line 49
    sget-object v14, Lfpy;->l:Lwsg;

    .line 50
    .line 51
    invoke-static {v14, v13, v12}, Lfpy;->f(Lwsg;Ljava/lang/String;[Ljava/lang/String;)Z

    .line 52
    .line 53
    .line 54
    move-result v14
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_2

    .line 55
    if-nez v14, :cond_0

    .line 56
    .line 57
    :try_start_2
    sget-object v14, Lfpy;->k:Lxhg;

    .line 58
    .line 59
    invoke-virtual {v14}, Lxgw;->c()Lxhu;

    .line 60
    .line 61
    .line 62
    move-result-object v14

    .line 63
    check-cast v14, Lxhd;

    .line 64
    .line 65
    const/16 v15, 0x108

    .line 66
    .line 67
    invoke-interface {v14, v3, v2, v15, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 68
    .line 69
    .line 70
    move-result-object v14

    .line 71
    check-cast v14, Lxhd;

    .line 72
    .line 73
    const-string v15, "Invalid word explanation entry: %s"

    .line 74
    .line 75
    invoke-interface {v14, v15, v13}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 76
    .line 77
    .line 78
    goto/16 :goto_5

    .line 79
    .line 80
    :cond_0
    :try_start_3
    aget-object v13, v12, v10

    .line 81
    .line 82
    invoke-virtual {v13}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 83
    .line 84
    .line 85
    move-result-object v13

    .line 86
    invoke-virtual {v13}, Ljava/lang/String;->intern()Ljava/lang/String;

    .line 87
    .line 88
    .line 89
    move-result-object v14

    .line 90
    aget-object v13, v12, v9

    .line 91
    .line 92
    invoke-virtual {v13}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 93
    .line 94
    .line 95
    move-result-object v13

    .line 96
    aget-object v15, v12, v8

    .line 97
    .line 98
    invoke-virtual {v15}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 99
    .line 100
    .line 101
    move-result-object v15

    .line 102
    invoke-static {v14}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 103
    .line 104
    .line 105
    move-result v16

    .line 106
    if-nez v16, :cond_8

    .line 107
    .line 108
    invoke-static {v15}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 109
    .line 110
    .line 111
    move-result v16

    .line 112
    if-nez v16, :cond_8

    .line 113
    .line 114
    sget-object v7, Lfpy;->m:Lwsg;

    .line 115
    .line 116
    invoke-static {v7, v13}, Lfpy;->e(Lwsg;Ljava/lang/String;)[Ljava/lang/String;

    .line 117
    .line 118
    .line 119
    move-result-object v13

    .line 120
    invoke-static {v7, v15}, Lfpy;->e(Lwsg;Ljava/lang/String;)[Ljava/lang/String;

    .line 121
    .line 122
    .line 123
    move-result-object v15

    .line 124
    new-instance v7, Lfoh;

    .line 125
    .line 126
    const/4 v9, 0x5

    .line 127
    invoke-direct {v7, v9}, Lfoh;-><init>(I)V

    .line 128
    .line 129
    .line 130
    invoke-static {v5, v14, v7}, Lj$/util/Map$-EL;->computeIfAbsent(Ljava/util/Map;Ljava/lang/Object;Ljava/util/function/Function;)Ljava/lang/Object;

    .line 131
    .line 132
    .line 133
    move-result-object v7

    .line 134
    check-cast v7, Ljava/util/List;
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_2

    .line 135
    .line 136
    if-eqz v4, :cond_1

    .line 137
    .line 138
    :try_start_4
    array-length v9, v13

    .line 139
    new-array v9, v9, [Ljava/lang/String;
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    .line 140
    .line 141
    move-object/from16 v17, v9

    .line 142
    .line 143
    goto :goto_1

    .line 144
    :catchall_0
    move-exception v0

    .line 145
    move-object v4, v0

    .line 146
    move-object/from16 v19, v5

    .line 147
    .line 148
    goto/16 :goto_8

    .line 149
    .line 150
    :cond_1
    const/16 v17, 0x0

    .line 151
    .line 152
    :goto_1
    :try_start_5
    array-length v9, v13

    .line 153
    new-array v9, v9, [Ljava/lang/String;

    .line 154
    .line 155
    invoke-virtual {v14}, Ljava/lang/String;->length()I

    .line 156
    .line 157
    .line 158
    move-result v8

    .line 159
    invoke-virtual {v14, v10, v8}, Ljava/lang/String;->codePointCount(II)I

    .line 160
    .line 161
    .line 162
    move-result v8
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_2

    .line 163
    move-object/from16 v19, v5

    .line 164
    .line 165
    :goto_2
    :try_start_6
    array-length v5, v13

    .line 166
    if-ge v10, v5, :cond_7

    .line 167
    .line 168
    if-nez v0, :cond_2

    .line 169
    .line 170
    move-object/from16 v18, v9

    .line 171
    .line 172
    const/4 v9, 0x0

    .line 173
    goto :goto_3

    .line 174
    :cond_2
    move-object/from16 v18, v9

    .line 175
    .line 176
    aget-object v9, v13, v10

    .line 177
    .line 178
    invoke-interface {v0, v9}, Ljava/util/SortedMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 179
    .line 180
    .line 181
    move-result-object v9

    .line 182
    check-cast v9, Ljava/lang/String;

    .line 183
    .line 184
    :goto_3
    if-eqz v9, :cond_3

    .line 185
    .line 186
    aput-object v9, v18, v10

    .line 187
    .line 188
    move-object/from16 v20, v0

    .line 189
    .line 190
    goto :goto_4

    .line 191
    :cond_3
    if-ne v5, v8, :cond_4

    .line 192
    .line 193
    new-instance v5, Ljava/lang/String;

    .line 194
    .line 195
    move-object/from16 v20, v0

    .line 196
    .line 197
    const/4 v9, 0x0

    .line 198
    invoke-virtual {v14, v9, v10}, Ljava/lang/String;->offsetByCodePoints(II)I

    .line 199
    .line 200
    .line 201
    move-result v0

    .line 202
    invoke-virtual {v14, v0}, Ljava/lang/String;->codePointAt(I)I

    .line 203
    .line 204
    .line 205
    move-result v0

    .line 206
    invoke-static {v0}, Ljava/lang/Character;->toChars(I)[C

    .line 207
    .line 208
    .line 209
    move-result-object v0

    .line 210
    invoke-direct {v5, v0}, Ljava/lang/String;-><init>([C)V

    .line 211
    .line 212
    .line 213
    aput-object v5, v18, v10

    .line 214
    .line 215
    goto :goto_4

    .line 216
    :cond_4
    move-object/from16 v20, v0

    .line 217
    .line 218
    aget-object v0, v13, v10

    .line 219
    .line 220
    aput-object v0, v18, v10

    .line 221
    .line 222
    :goto_4
    if-eqz v4, :cond_6

    .line 223
    .line 224
    aget-object v0, v13, v10

    .line 225
    .line 226
    invoke-interface {v4, v0}, Ljava/util/SortedMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 227
    .line 228
    .line 229
    move-result-object v0

    .line 230
    check-cast v0, Ljava/lang/String;

    .line 231
    .line 232
    if-nez v0, :cond_5

    .line 233
    .line 234
    const-string v0, ""

    .line 235
    .line 236
    :cond_5
    aput-object v0, v17, v10

    .line 237
    .line 238
    :cond_6
    add-int/lit8 v10, v10, 0x1

    .line 239
    .line 240
    move-object/from16 v9, v18

    .line 241
    .line 242
    move-object/from16 v0, v20

    .line 243
    .line 244
    goto :goto_2

    .line 245
    :cond_7
    move-object/from16 v20, v0

    .line 246
    .line 247
    move-object/from16 v18, v9

    .line 248
    .line 249
    move-object/from16 v16, v13

    .line 250
    .line 251
    new-instance v13, Lmbk;

    .line 252
    .line 253
    invoke-direct/range {v13 .. v18}, Lmbk;-><init>(Ljava/lang/String;[Ljava/lang/String;[Ljava/lang/String;[Ljava/lang/String;[Ljava/lang/String;)V

    .line 254
    .line 255
    .line 256
    invoke-interface {v7, v13}, Ljava/util/List;->add(Ljava/lang/Object;)Z
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_1

    .line 257
    .line 258
    .line 259
    goto :goto_6

    .line 260
    :catchall_1
    move-exception v0

    .line 261
    goto :goto_7

    .line 262
    :cond_8
    :goto_5
    move-object/from16 v20, v0

    .line 263
    .line 264
    move-object/from16 v19, v5

    .line 265
    .line 266
    :goto_6
    move-object/from16 v5, v19

    .line 267
    .line 268
    move-object/from16 v0, v20

    .line 269
    .line 270
    const/4 v8, 0x2

    .line 271
    const/4 v9, 0x1

    .line 272
    const/4 v10, 0x0

    .line 273
    goto/16 :goto_0

    .line 274
    .line 275
    :cond_9
    move-object/from16 v19, v5

    .line 276
    .line 277
    :try_start_7
    invoke-virtual {v11}, Ljava/io/BufferedReader;->close()V
    :try_end_7
    .catch Ljava/io/IOException; {:try_start_7 .. :try_end_7} :catch_0

    .line 278
    .line 279
    .line 280
    goto :goto_b

    .line 281
    :catchall_2
    move-exception v0

    .line 282
    move-object/from16 v19, v5

    .line 283
    .line 284
    :goto_7
    move-object v4, v0

    .line 285
    :goto_8
    :try_start_8
    invoke-virtual {v11}, Ljava/io/BufferedReader;->close()V
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_3

    .line 286
    .line 287
    .line 288
    goto :goto_9

    .line 289
    :catchall_3
    move-exception v0

    .line 290
    :try_start_9
    invoke-virtual {v4, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 291
    .line 292
    .line 293
    :goto_9
    throw v4
    :try_end_9
    .catch Ljava/io/IOException; {:try_start_9 .. :try_end_9} :catch_0

    .line 294
    :catch_0
    move-exception v0

    .line 295
    goto :goto_a

    .line 296
    :catch_1
    move-exception v0

    .line 297
    move-object/from16 v19, v5

    .line 298
    .line 299
    :goto_a
    sget-object v4, Lfpy;->k:Lxhg;

    .line 300
    .line 301
    invoke-virtual {v4}, Lxgw;->c()Lxhu;

    .line 302
    .line 303
    .line 304
    move-result-object v4

    .line 305
    check-cast v4, Lxhd;

    .line 306
    .line 307
    const/16 v5, 0x137

    .line 308
    .line 309
    invoke-interface {v4, v3, v2, v5, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 310
    .line 311
    .line 312
    move-result-object v2

    .line 313
    check-cast v2, Lxhd;

    .line 314
    .line 315
    const-string v3, "Read file exception: %s"

    .line 316
    .line 317
    invoke-virtual {v0}, Ljava/io/IOException;->getMessage()Ljava/lang/String;

    .line 318
    .line 319
    .line 320
    move-result-object v0

    .line 321
    invoke-interface {v2, v3, v0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 322
    .line 323
    .line 324
    :goto_b
    new-instance v0, Ljava/util/ArrayList;

    .line 325
    .line 326
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 327
    .line 328
    .line 329
    new-instance v2, Lnij;

    .line 330
    .line 331
    const/4 v3, 0x2

    .line 332
    invoke-direct {v2, v3}, Lnij;-><init>(I)V

    .line 333
    .line 334
    .line 335
    new-instance v3, Ljava/util/ArrayList;

    .line 336
    .line 337
    invoke-direct {v3}, Ljava/util/ArrayList;-><init>()V

    .line 338
    .line 339
    .line 340
    new-instance v4, Ljava/util/ArrayList;

    .line 341
    .line 342
    invoke-direct {v4}, Ljava/util/ArrayList;-><init>()V

    .line 343
    .line 344
    .line 345
    new-instance v5, Ljava/util/ArrayList;

    .line 346
    .line 347
    invoke-direct {v5}, Ljava/util/ArrayList;-><init>()V

    .line 348
    .line 349
    .line 350
    if-eqz p3, :cond_a

    .line 351
    .line 352
    new-instance v6, Ljava/util/ArrayList;

    .line 353
    .line 354
    invoke-direct {v6}, Ljava/util/ArrayList;-><init>()V

    .line 355
    .line 356
    .line 357
    goto :goto_c

    .line 358
    :cond_a
    const/4 v6, 0x0

    .line 359
    :goto_c
    new-instance v7, Lnij;

    .line 360
    .line 361
    const/4 v8, 0x2

    .line 362
    invoke-direct {v7, v8}, Lnij;-><init>(I)V

    .line 363
    .line 364
    .line 365
    new-instance v9, Lnij;

    .line 366
    .line 367
    invoke-direct {v9, v8}, Lnij;-><init>(I)V

    .line 368
    .line 369
    .line 370
    new-instance v8, Landroid/util/SparseIntArray;

    .line 371
    .line 372
    invoke-direct {v8}, Landroid/util/SparseIntArray;-><init>()V

    .line 373
    .line 374
    .line 375
    iput-object v8, v1, Lfpy;->a:Landroid/util/SparseIntArray;

    .line 376
    .line 377
    invoke-interface/range {v19 .. v19}, Ljava/util/SortedMap;->entrySet()Ljava/util/Set;

    .line 378
    .line 379
    .line 380
    move-result-object v8

    .line 381
    invoke-interface {v8}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 382
    .line 383
    .line 384
    move-result-object v8

    .line 385
    :goto_d
    invoke-interface {v8}, Ljava/util/Iterator;->hasNext()Z

    .line 386
    .line 387
    .line 388
    move-result v10

    .line 389
    if-eqz v10, :cond_10

    .line 390
    .line 391
    invoke-interface {v8}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 392
    .line 393
    .line 394
    move-result-object v10

    .line 395
    check-cast v10, Ljava/util/Map$Entry;

    .line 396
    .line 397
    invoke-interface {v10}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 398
    .line 399
    .line 400
    move-result-object v11

    .line 401
    check-cast v11, Ljava/lang/String;

    .line 402
    .line 403
    invoke-interface {v10}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 404
    .line 405
    .line 406
    move-result-object v10

    .line 407
    check-cast v10, Ljava/util/List;

    .line 408
    .line 409
    invoke-interface {v10}, Ljava/util/List;->size()I

    .line 410
    .line 411
    .line 412
    move-result v12

    .line 413
    const/4 v13, 0x1

    .line 414
    if-ne v12, v13, :cond_b

    .line 415
    .line 416
    const/4 v12, 0x0

    .line 417
    invoke-interface {v10, v12}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 418
    .line 419
    .line 420
    move-result-object v10

    .line 421
    check-cast v10, Lmbk;

    .line 422
    .line 423
    invoke-static {v10, v3}, Lfpy;->h(Lmbk;Ljava/util/List;)I

    .line 424
    .line 425
    .line 426
    move-result v10

    .line 427
    goto/16 :goto_10

    .line 428
    .line 429
    :cond_b
    invoke-interface {v10}, Ljava/util/List;->size()I

    .line 430
    .line 431
    .line 432
    move-result v12

    .line 433
    const/16 v13, 0xf

    .line 434
    .line 435
    invoke-static {v12, v13}, Ljava/lang/Math;->min(II)I

    .line 436
    .line 437
    .line 438
    move-result v12

    .line 439
    iget v13, v7, Lnij;->b:I

    .line 440
    .line 441
    shl-int/lit8 v13, v13, 0x4

    .line 442
    .line 443
    const/high16 v14, -0x80000000

    .line 444
    .line 445
    or-int/2addr v13, v14

    .line 446
    or-int/2addr v13, v12

    .line 447
    const/4 v14, 0x0

    .line 448
    :goto_e
    if-ge v14, v12, :cond_e

    .line 449
    .line 450
    invoke-interface {v10, v14}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 451
    .line 452
    .line 453
    move-result-object v15

    .line 454
    check-cast v15, Lmbk;

    .line 455
    .line 456
    move-object/from16 p1, v8

    .line 457
    .line 458
    iget-object v8, v15, Lmbk;->e:Ljava/lang/Object;

    .line 459
    .line 460
    check-cast v8, [Ljava/lang/String;

    .line 461
    .line 462
    array-length v8, v8

    .line 463
    move-object/from16 p3, v10

    .line 464
    .line 465
    const/16 v10, 0xff

    .line 466
    .line 467
    invoke-static {v8, v10}, Ljava/lang/Math;->min(II)I

    .line 468
    .line 469
    .line 470
    move-result v8

    .line 471
    invoke-interface {v4}, Ljava/util/List;->size()I

    .line 472
    .line 473
    .line 474
    move-result v10

    .line 475
    shl-int/lit8 v10, v10, 0x8

    .line 476
    .line 477
    or-int/2addr v10, v8

    .line 478
    move/from16 v16, v12

    .line 479
    .line 480
    const/4 v12, 0x0

    .line 481
    :goto_f
    if-ge v12, v8, :cond_d

    .line 482
    .line 483
    move/from16 v17, v8

    .line 484
    .line 485
    iget-object v8, v15, Lmbk;->e:Ljava/lang/Object;

    .line 486
    .line 487
    check-cast v8, [Ljava/lang/String;

    .line 488
    .line 489
    aget-object v8, v8, v12

    .line 490
    .line 491
    invoke-interface {v4, v8}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 492
    .line 493
    .line 494
    if-eqz v6, :cond_c

    .line 495
    .line 496
    iget-object v8, v15, Lmbk;->d:Ljava/lang/Object;

    .line 497
    .line 498
    if-eqz v8, :cond_c

    .line 499
    .line 500
    check-cast v8, [Ljava/lang/String;

    .line 501
    .line 502
    aget-object v8, v8, v12

    .line 503
    .line 504
    invoke-interface {v6, v8}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 505
    .line 506
    .line 507
    :cond_c
    iget-object v8, v15, Lmbk;->c:Ljava/lang/Object;

    .line 508
    .line 509
    check-cast v8, [Ljava/lang/String;

    .line 510
    .line 511
    aget-object v8, v8, v12

    .line 512
    .line 513
    invoke-interface {v5, v8}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 514
    .line 515
    .line 516
    add-int/lit8 v12, v12, 0x1

    .line 517
    .line 518
    move/from16 v8, v17

    .line 519
    .line 520
    goto :goto_f

    .line 521
    :cond_d
    invoke-virtual {v7, v10}, Lnij;->b(I)V

    .line 522
    .line 523
    .line 524
    invoke-static {v15, v3}, Lfpy;->h(Lmbk;Ljava/util/List;)I

    .line 525
    .line 526
    .line 527
    move-result v8

    .line 528
    invoke-virtual {v9, v8}, Lnij;->b(I)V

    .line 529
    .line 530
    .line 531
    add-int/lit8 v14, v14, 0x1

    .line 532
    .line 533
    move-object/from16 v8, p1

    .line 534
    .line 535
    move-object/from16 v10, p3

    .line 536
    .line 537
    move/from16 v12, v16

    .line 538
    .line 539
    goto :goto_e

    .line 540
    :cond_e
    move v10, v13

    .line 541
    :goto_10
    move-object/from16 p1, v8

    .line 542
    .line 543
    invoke-virtual {v11}, Ljava/lang/String;->length()I

    .line 544
    .line 545
    .line 546
    move-result v8

    .line 547
    const/4 v12, 0x0

    .line 548
    invoke-virtual {v11, v12, v8}, Ljava/lang/String;->codePointCount(II)I

    .line 549
    .line 550
    .line 551
    move-result v8

    .line 552
    const/4 v13, 0x1

    .line 553
    if-ne v8, v13, :cond_f

    .line 554
    .line 555
    iget-object v8, v1, Lfpy;->a:Landroid/util/SparseIntArray;

    .line 556
    .line 557
    invoke-virtual {v11, v12}, Ljava/lang/String;->codePointAt(I)I

    .line 558
    .line 559
    .line 560
    move-result v11

    .line 561
    invoke-virtual {v8, v11, v10}, Landroid/util/SparseIntArray;->put(II)V

    .line 562
    .line 563
    .line 564
    goto :goto_11

    .line 565
    :cond_f
    invoke-interface {v0, v11}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 566
    .line 567
    .line 568
    invoke-virtual {v2, v10}, Lnij;->b(I)V

    .line 569
    .line 570
    .line 571
    :goto_11
    move-object/from16 v8, p1

    .line 572
    .line 573
    goto/16 :goto_d

    .line 574
    .line 575
    :cond_10
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 576
    .line 577
    .line 578
    move-result v8

    .line 579
    new-array v8, v8, [Ljava/lang/String;

    .line 580
    .line 581
    invoke-interface {v0, v8}, Ljava/util/List;->toArray([Ljava/lang/Object;)[Ljava/lang/Object;

    .line 582
    .line 583
    .line 584
    move-result-object v0

    .line 585
    check-cast v0, [Ljava/lang/String;

    .line 586
    .line 587
    iput-object v0, v1, Lfpy;->b:[Ljava/lang/String;

    .line 588
    .line 589
    invoke-virtual {v2}, Lnij;->g()[I

    .line 590
    .line 591
    .line 592
    move-result-object v0

    .line 593
    iput-object v0, v1, Lfpy;->c:[I

    .line 594
    .line 595
    invoke-interface {v3}, Ljava/util/List;->size()I

    .line 596
    .line 597
    .line 598
    move-result v0

    .line 599
    new-array v0, v0, [Ljava/lang/String;

    .line 600
    .line 601
    invoke-interface {v3, v0}, Ljava/util/List;->toArray([Ljava/lang/Object;)[Ljava/lang/Object;

    .line 602
    .line 603
    .line 604
    move-result-object v0

    .line 605
    check-cast v0, [Ljava/lang/String;

    .line 606
    .line 607
    iput-object v0, v1, Lfpy;->g:[Ljava/lang/String;

    .line 608
    .line 609
    invoke-interface {v4}, Ljava/util/List;->size()I

    .line 610
    .line 611
    .line 612
    move-result v0

    .line 613
    new-array v0, v0, [Ljava/lang/String;

    .line 614
    .line 615
    invoke-interface {v4, v0}, Ljava/util/List;->toArray([Ljava/lang/Object;)[Ljava/lang/Object;

    .line 616
    .line 617
    .line 618
    move-result-object v0

    .line 619
    check-cast v0, [Ljava/lang/String;

    .line 620
    .line 621
    iput-object v0, v1, Lfpy;->d:[Ljava/lang/String;

    .line 622
    .line 623
    if-eqz v6, :cond_11

    .line 624
    .line 625
    invoke-interface {v6}, Ljava/util/List;->size()I

    .line 626
    .line 627
    .line 628
    move-result v0

    .line 629
    new-array v0, v0, [Ljava/lang/String;

    .line 630
    .line 631
    invoke-interface {v6, v0}, Ljava/util/List;->toArray([Ljava/lang/Object;)[Ljava/lang/Object;

    .line 632
    .line 633
    .line 634
    move-result-object v0

    .line 635
    check-cast v0, [Ljava/lang/String;

    .line 636
    .line 637
    goto :goto_12

    .line 638
    :cond_11
    const/4 v0, 0x0

    .line 639
    :goto_12
    iput-object v0, v1, Lfpy;->e:[Ljava/lang/String;

    .line 640
    .line 641
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 642
    .line 643
    .line 644
    move-result v0

    .line 645
    new-array v0, v0, [Ljava/lang/String;

    .line 646
    .line 647
    invoke-interface {v5, v0}, Ljava/util/List;->toArray([Ljava/lang/Object;)[Ljava/lang/Object;

    .line 648
    .line 649
    .line 650
    move-result-object v0

    .line 651
    check-cast v0, [Ljava/lang/String;

    .line 652
    .line 653
    iput-object v0, v1, Lfpy;->f:[Ljava/lang/String;

    .line 654
    .line 655
    invoke-virtual {v7}, Lnij;->g()[I

    .line 656
    .line 657
    .line 658
    move-result-object v0

    .line 659
    iput-object v0, v1, Lfpy;->h:[I

    .line 660
    .line 661
    invoke-virtual {v9}, Lnij;->g()[I

    .line 662
    .line 663
    .line 664
    move-result-object v0

    .line 665
    iput-object v0, v1, Lfpy;->i:[I

    .line 666
    .line 667
    return-void
.end method

.method private static d(I[Ljava/lang/String;[Ljava/lang/String;)Z
    .locals 7

    .line 1
    const/4 v0, 0x0

    .line 2
    if-eqz p2, :cond_2

    .line 3
    .line 4
    and-int/lit16 v1, p0, 0xff

    .line 5
    .line 6
    array-length v2, p1

    .line 7
    if-ne v1, v2, :cond_2

    .line 8
    .line 9
    move v2, v0

    .line 10
    :goto_0
    if-ge v2, v1, :cond_1

    .line 11
    .line 12
    shr-int/lit8 v3, p0, 0x8

    .line 13
    .line 14
    add-int/2addr v3, v2

    .line 15
    aget-object v3, p2, v3

    .line 16
    .line 17
    aget-object v4, p1, v2

    .line 18
    .line 19
    invoke-virtual {v3}, Ljava/lang/String;->length()I

    .line 20
    .line 21
    .line 22
    move-result v5

    .line 23
    invoke-virtual {v4}, Ljava/lang/String;->length()I

    .line 24
    .line 25
    .line 26
    move-result v6

    .line 27
    if-eq v5, v6, :cond_0

    .line 28
    .line 29
    add-int/lit8 v6, v6, 0x1

    .line 30
    .line 31
    if-ne v5, v6, :cond_2

    .line 32
    .line 33
    :cond_0
    invoke-virtual {v3, v4}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 34
    .line 35
    .line 36
    move-result v3

    .line 37
    if-eqz v3, :cond_2

    .line 38
    .line 39
    add-int/lit8 v2, v2, 0x1

    .line 40
    .line 41
    goto :goto_0

    .line 42
    :cond_1
    const/4 v0, 0x1

    .line 43
    :cond_2
    return v0
.end method

.method private static final e(Lwsg;Ljava/lang/String;)[Ljava/lang/String;
    .locals 2

    .line 1
    invoke-virtual {p0, p1}, Lwsg;->j(Ljava/lang/CharSequence;)Ljava/lang/Iterable;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    new-instance p1, Ljava/util/LinkedList;

    .line 6
    .line 7
    invoke-direct {p1}, Ljava/util/LinkedList;-><init>()V

    .line 8
    .line 9
    .line 10
    invoke-static {p1, p0}, Lwcs;->aD(Ljava/util/Collection;Ljava/lang/Iterable;)Z

    .line 11
    .line 12
    .line 13
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 14
    .line 15
    .line 16
    move-result p0

    .line 17
    new-array p0, p0, [Ljava/lang/String;

    .line 18
    .line 19
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 20
    .line 21
    .line 22
    move-result-object p1

    .line 23
    const/4 v0, 0x0

    .line 24
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 25
    .line 26
    .line 27
    move-result v1

    .line 28
    if-eqz v1, :cond_0

    .line 29
    .line 30
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 31
    .line 32
    .line 33
    move-result-object v1

    .line 34
    check-cast v1, Ljava/lang/String;

    .line 35
    .line 36
    invoke-virtual {v1}, Ljava/lang/String;->intern()Ljava/lang/String;

    .line 37
    .line 38
    .line 39
    move-result-object v1

    .line 40
    aput-object v1, p0, v0

    .line 41
    .line 42
    add-int/lit8 v0, v0, 0x1

    .line 43
    .line 44
    goto :goto_0

    .line 45
    :cond_0
    return-object p0
.end method

.method private static final f(Lwsg;Ljava/lang/String;[Ljava/lang/String;)Z
    .locals 2

    .line 1
    invoke-virtual {p0, p1}, Lwsg;->j(Ljava/lang/CharSequence;)Ljava/lang/Iterable;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-interface {p0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    const/4 p1, 0x0

    .line 10
    move v0, p1

    .line 11
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 12
    .line 13
    .line 14
    move-result v1

    .line 15
    if-eqz v1, :cond_0

    .line 16
    .line 17
    array-length v1, p2

    .line 18
    if-ge v0, v1, :cond_0

    .line 19
    .line 20
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    move-result-object v1

    .line 24
    check-cast v1, Ljava/lang/String;

    .line 25
    .line 26
    aput-object v1, p2, v0

    .line 27
    .line 28
    add-int/lit8 v0, v0, 0x1

    .line 29
    .line 30
    goto :goto_0

    .line 31
    :cond_0
    array-length p2, p2

    .line 32
    if-ne v0, p2, :cond_1

    .line 33
    .line 34
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 35
    .line 36
    .line 37
    move-result p0

    .line 38
    if-nez p0, :cond_1

    .line 39
    .line 40
    const/4 p1, 0x1

    .line 41
    :cond_1
    return p1
.end method

.method private static final g(Ljava/io/InputStream;)Ljava/util/SortedMap;
    .locals 8

    .line 1
    const-string v0, "loadTwoPartLineFile"

    .line 2
    .line 3
    const-string v1, "com/google/android/apps/inputmethod/libs/chinese/WordExplanationMap"

    .line 4
    .line 5
    const-string v2, "WordExplanationMap.java"

    .line 6
    .line 7
    if-nez p0, :cond_0

    .line 8
    .line 9
    const/4 p0, 0x0

    .line 10
    return-object p0

    .line 11
    :cond_0
    new-instance v3, Ljava/util/TreeMap;

    .line 12
    .line 13
    invoke-direct {v3}, Ljava/util/TreeMap;-><init>()V

    .line 14
    .line 15
    .line 16
    :try_start_0
    new-instance v4, Ljava/io/BufferedReader;

    .line 17
    .line 18
    new-instance v5, Ljava/io/InputStreamReader;

    .line 19
    .line 20
    invoke-direct {v5, p0}, Ljava/io/InputStreamReader;-><init>(Ljava/io/InputStream;)V

    .line 21
    .line 22
    .line 23
    invoke-direct {v4, v5}, Ljava/io/BufferedReader;-><init>(Ljava/io/Reader;)V
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 24
    .line 25
    .line 26
    const/4 p0, 0x2

    .line 27
    :try_start_1
    new-array p0, p0, [Ljava/lang/String;

    .line 28
    .line 29
    :goto_0
    invoke-virtual {v4}, Ljava/io/BufferedReader;->readLine()Ljava/lang/String;

    .line 30
    .line 31
    .line 32
    move-result-object v5

    .line 33
    if-eqz v5, :cond_3

    .line 34
    .line 35
    sget-object v6, Lfpy;->l:Lwsg;

    .line 36
    .line 37
    invoke-static {v6, v5, p0}, Lfpy;->f(Lwsg;Ljava/lang/String;[Ljava/lang/String;)Z

    .line 38
    .line 39
    .line 40
    move-result v6

    .line 41
    if-nez v6, :cond_1

    .line 42
    .line 43
    sget-object v6, Lfpy;->k:Lxhg;

    .line 44
    .line 45
    invoke-virtual {v6}, Lxgw;->c()Lxhu;

    .line 46
    .line 47
    .line 48
    move-result-object v6

    .line 49
    check-cast v6, Lxhd;

    .line 50
    .line 51
    const/16 v7, 0xeb

    .line 52
    .line 53
    invoke-interface {v6, v1, v0, v7, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 54
    .line 55
    .line 56
    move-result-object v6

    .line 57
    check-cast v6, Lxhd;

    .line 58
    .line 59
    const-string v7, "Invalid entry: %s"

    .line 60
    .line 61
    invoke-interface {v6, v7, v5}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 62
    .line 63
    .line 64
    goto :goto_1

    .line 65
    :cond_1
    const/4 v5, 0x0

    .line 66
    aget-object v5, p0, v5

    .line 67
    .line 68
    invoke-virtual {v5}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 69
    .line 70
    .line 71
    move-result-object v5

    .line 72
    invoke-virtual {v5}, Ljava/lang/String;->intern()Ljava/lang/String;

    .line 73
    .line 74
    .line 75
    move-result-object v5

    .line 76
    const/4 v6, 0x1

    .line 77
    aget-object v6, p0, v6

    .line 78
    .line 79
    invoke-virtual {v6}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 80
    .line 81
    .line 82
    move-result-object v6

    .line 83
    invoke-virtual {v6}, Ljava/lang/String;->intern()Ljava/lang/String;

    .line 84
    .line 85
    .line 86
    move-result-object v6

    .line 87
    invoke-static {v5}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 88
    .line 89
    .line 90
    move-result v7

    .line 91
    if-nez v7, :cond_2

    .line 92
    .line 93
    invoke-static {v6}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 94
    .line 95
    .line 96
    move-result v7

    .line 97
    if-nez v7, :cond_2

    .line 98
    .line 99
    invoke-interface {v3, v5, v6}, Ljava/util/SortedMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 100
    .line 101
    .line 102
    :cond_2
    :goto_1
    goto :goto_0

    .line 103
    :cond_3
    :try_start_2
    invoke-virtual {v4}, Ljava/io/BufferedReader;->close()V
    :try_end_2
    .catch Ljava/io/IOException; {:try_start_2 .. :try_end_2} :catch_0

    .line 104
    .line 105
    .line 106
    goto :goto_3

    .line 107
    :catchall_0
    move-exception p0

    .line 108
    :try_start_3
    invoke-virtual {v4}, Ljava/io/BufferedReader;->close()V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 109
    .line 110
    .line 111
    goto :goto_2

    .line 112
    :catchall_1
    move-exception v4

    .line 113
    :try_start_4
    invoke-virtual {p0, v4}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 114
    .line 115
    .line 116
    :goto_2
    throw p0
    :try_end_4
    .catch Ljava/io/IOException; {:try_start_4 .. :try_end_4} :catch_0

    .line 117
    :catch_0
    move-exception p0

    .line 118
    sget-object v4, Lfpy;->k:Lxhg;

    .line 119
    .line 120
    invoke-virtual {v4}, Lxgw;->c()Lxhu;

    .line 121
    .line 122
    .line 123
    move-result-object v4

    .line 124
    check-cast v4, Lxhd;

    .line 125
    .line 126
    const/16 v5, 0xf6

    .line 127
    .line 128
    invoke-interface {v4, v1, v0, v5, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 129
    .line 130
    .line 131
    move-result-object v0

    .line 132
    check-cast v0, Lxhd;

    .line 133
    .line 134
    const-string v1, "Read file exception: %s"

    .line 135
    .line 136
    invoke-virtual {p0}, Ljava/io/IOException;->getMessage()Ljava/lang/String;

    .line 137
    .line 138
    .line 139
    move-result-object p0

    .line 140
    invoke-interface {v0, v1, p0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 141
    .line 142
    .line 143
    :goto_3
    move-object p0, v3

    .line 144
    return-object p0
.end method

.method private static final h(Lmbk;Ljava/util/List;)I
    .locals 6

    .line 1
    iget-object v0, p0, Lmbk;->b:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast v0, [Ljava/lang/String;

    .line 4
    .line 5
    array-length v1, v0

    .line 6
    const/4 v2, 0x7

    .line 7
    invoke-static {v1, v2}, Ljava/lang/Math;->min(II)I

    .line 8
    .line 9
    .line 10
    move-result v1

    .line 11
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 12
    .line 13
    .line 14
    move-result v2

    .line 15
    shl-int/lit8 v2, v2, 0x3

    .line 16
    .line 17
    or-int/2addr v2, v1

    .line 18
    const/4 v3, 0x0

    .line 19
    move v4, v3

    .line 20
    :goto_0
    if-ge v3, v1, :cond_1

    .line 21
    .line 22
    iget-object v5, p0, Lmbk;->a:Ljava/lang/Object;

    .line 23
    .line 24
    check-cast v5, [Z

    .line 25
    .line 26
    aget-boolean v5, v5, v3

    .line 27
    .line 28
    if-eqz v5, :cond_0

    .line 29
    .line 30
    const/4 v5, 0x1

    .line 31
    shl-int/2addr v5, v3

    .line 32
    or-int/2addr v4, v5

    .line 33
    :cond_0
    aget-object v5, v0, v3

    .line 34
    .line 35
    invoke-interface {p1, v5}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 36
    .line 37
    .line 38
    add-int/lit8 v3, v3, 0x1

    .line 39
    .line 40
    goto :goto_0

    .line 41
    :cond_1
    shl-int/lit8 v4, v4, 0x18

    .line 42
    .line 43
    or-int/2addr v2, v4

    .line 44
    return v2
.end method


# virtual methods
.method public final a(I[Ljava/lang/String;)I
    .locals 5

    .line 1
    const v0, 0x7ffffff0

    .line 2
    .line 3
    .line 4
    and-int/2addr v0, p1

    .line 5
    shr-int/lit8 v0, v0, 0x4

    .line 6
    .line 7
    if-eqz p2, :cond_1

    .line 8
    .line 9
    const/4 v1, 0x0

    .line 10
    :goto_0
    and-int/lit8 v2, p1, 0xf

    .line 11
    .line 12
    if-ge v1, v2, :cond_1

    .line 13
    .line 14
    iget-object v2, p0, Lfpy;->h:[I

    .line 15
    .line 16
    add-int v3, v0, v1

    .line 17
    .line 18
    aget v2, v2, v3

    .line 19
    .line 20
    iget-object v4, p0, Lfpy;->d:[Ljava/lang/String;

    .line 21
    .line 22
    invoke-static {v2, p2, v4}, Lfpy;->d(I[Ljava/lang/String;[Ljava/lang/String;)Z

    .line 23
    .line 24
    .line 25
    move-result v4

    .line 26
    if-nez v4, :cond_0

    .line 27
    .line 28
    iget-object v4, p0, Lfpy;->e:[Ljava/lang/String;

    .line 29
    .line 30
    invoke-static {v2, p2, v4}, Lfpy;->d(I[Ljava/lang/String;[Ljava/lang/String;)Z

    .line 31
    .line 32
    .line 33
    move-result v2

    .line 34
    if-nez v2, :cond_0

    .line 35
    .line 36
    add-int/lit8 v1, v1, 0x1

    .line 37
    .line 38
    goto :goto_0

    .line 39
    :cond_0
    move v0, v3

    .line 40
    :cond_1
    return v0
.end method

.method public final b(I)Ljava/lang/String;
    .locals 4

    .line 1
    new-instance v0, Ljava/lang/StringBuilder;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 4
    .line 5
    .line 6
    const/4 v1, 0x0

    .line 7
    :goto_0
    and-int/lit16 v2, p1, 0xff

    .line 8
    .line 9
    if-ge v1, v2, :cond_0

    .line 10
    .line 11
    shr-int/lit8 v2, p1, 0x8

    .line 12
    .line 13
    iget-object v3, p0, Lfpy;->f:[Ljava/lang/String;

    .line 14
    .line 15
    add-int/2addr v2, v1

    .line 16
    aget-object v2, v3, v2

    .line 17
    .line 18
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 19
    .line 20
    .line 21
    add-int/lit8 v1, v1, 0x1

    .line 22
    .line 23
    goto :goto_0

    .line 24
    :cond_0
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    return-object p0
.end method

.method public final c(ILjava/lang/String;Ljava/lang/String;)Lryf;
    .locals 5

    .line 1
    const/4 v0, 0x0

    .line 2
    move v1, v0

    .line 3
    :goto_0
    const v2, 0xfffff8

    .line 4
    .line 5
    .line 6
    and-int/2addr v2, p1

    .line 7
    and-int/lit8 v3, p1, 0x7

    .line 8
    .line 9
    shr-int/lit8 v2, v2, 0x3

    .line 10
    .line 11
    if-ge v1, v3, :cond_0

    .line 12
    .line 13
    iget-object v3, p0, Lfpy;->g:[Ljava/lang/String;

    .line 14
    .line 15
    add-int v4, v2, v1

    .line 16
    .line 17
    aget-object v3, v3, v4

    .line 18
    .line 19
    invoke-virtual {v3, p2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 20
    .line 21
    .line 22
    move-result v3

    .line 23
    if-eqz v3, :cond_1

    .line 24
    .line 25
    add-int/lit8 v1, v1, 0x1

    .line 26
    .line 27
    goto :goto_0

    .line 28
    :cond_0
    move v1, v0

    .line 29
    :cond_1
    shr-int/lit8 p1, p1, 0x18

    .line 30
    .line 31
    new-instance p2, Lryf;

    .line 32
    .line 33
    iget-object p0, p0, Lfpy;->g:[Ljava/lang/String;

    .line 34
    .line 35
    add-int/2addr v2, v1

    .line 36
    aget-object p0, p0, v2

    .line 37
    .line 38
    and-int/lit8 p1, p1, 0x7f

    .line 39
    .line 40
    shr-int/2addr p1, v1

    .line 41
    const/4 v1, 0x1

    .line 42
    and-int/2addr p1, v1

    .line 43
    if-ne v1, p1, :cond_2

    .line 44
    .line 45
    move v0, v1

    .line 46
    :cond_2
    invoke-direct {p2, p0, v0, p3}, Lryf;-><init>(Ljava/lang/String;ZLjava/lang/String;)V

    .line 47
    .line 48
    .line 49
    return-object p2
.end method
