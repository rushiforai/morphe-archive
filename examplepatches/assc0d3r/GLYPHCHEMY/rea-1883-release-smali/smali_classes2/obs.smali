.class public final Lobs;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lobz;


# static fields
.field public static final synthetic a:I

.field private static final b:Lxaf;


# instance fields
.field private final c:Landroid/content/Context;


# direct methods
.method static constructor <clinit>()V
    .locals 4

    .line 1
    const-string v0, "okhttp3_cache"

    .line 2
    .line 3
    const-string v1, "image_manager_disk_cache"

    .line 4
    .line 5
    const-string v2, "share_content"

    .line 6
    .line 7
    const-string v3, "cronet_cache"

    .line 8
    .line 9
    invoke-static {v2, v3, v0, v1}, Lxaf;->s(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lxaf;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    sput-object v0, Lobs;->b:Lxaf;

    .line 14
    .line 15
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lobs;->c:Landroid/content/Context;

    .line 5
    .line 6
    return-void
.end method

.method private static a(Landroid/util/Printer;Ljava/io/File;ZJLobr;)Lobq;
    .locals 36

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    move-object/from16 v6, p5

    .line 4
    .line 5
    invoke-virtual {v6, v1}, Lobr;->a(Landroid/util/Printer;)Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    const-wide/16 v7, 0x0

    .line 10
    .line 11
    if-nez v0, :cond_16

    .line 12
    .line 13
    invoke-virtual {v6, v1}, Lobr;->b(Landroid/util/Printer;)Z

    .line 14
    .line 15
    .line 16
    move-result v0

    .line 17
    if-nez v0, :cond_16

    .line 18
    .line 19
    invoke-virtual/range {p1 .. p1}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    const-string v2, "Calculating content in directory: "

    .line 28
    .line 29
    invoke-virtual {v2, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 30
    .line 31
    .line 32
    move-result-object v0

    .line 33
    invoke-interface {v1, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 34
    .line 35
    .line 36
    const-string v9, ""

    .line 37
    .line 38
    invoke-interface {v1, v9}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 39
    .line 40
    .line 41
    invoke-virtual/range {p1 .. p1}, Ljava/io/File;->listFiles()[Ljava/io/File;

    .line 42
    .line 43
    .line 44
    move-result-object v2

    .line 45
    if-eqz v2, :cond_15

    .line 46
    .line 47
    array-length v3, v2

    .line 48
    if-eqz v3, :cond_15

    .line 49
    .line 50
    invoke-static {v2}, Ljava/util/Arrays;->sort([Ljava/lang/Object;)V

    .line 51
    .line 52
    .line 53
    new-instance v10, Ljava/util/ArrayList;

    .line 54
    .line 55
    invoke-direct {v10}, Ljava/util/ArrayList;-><init>()V

    .line 56
    .line 57
    .line 58
    new-instance v4, Ljava/util/ArrayList;

    .line 59
    .line 60
    invoke-direct {v4}, Ljava/util/ArrayList;-><init>()V

    .line 61
    .line 62
    .line 63
    const/4 v11, 0x0

    .line 64
    move v5, v11

    .line 65
    :goto_0
    const/4 v12, 0x2

    .line 66
    const/4 v13, 0x1

    .line 67
    if-ge v5, v3, :cond_4

    .line 68
    .line 69
    aget-object v14, v2, v5

    .line 70
    .line 71
    if-eqz v14, :cond_1

    .line 72
    .line 73
    invoke-virtual {v6, v1}, Lobr;->b(Landroid/util/Printer;)Z

    .line 74
    .line 75
    .line 76
    move-result v0

    .line 77
    if-nez v0, :cond_4

    .line 78
    .line 79
    invoke-static {v14}, Lj$/io/FileRetargetClass;->toPath(Ljava/io/File;)Lj$/nio/file/Path;

    .line 80
    .line 81
    .line 82
    move-result-object v0

    .line 83
    :try_start_0
    invoke-static {v0}, Lj$/nio/file/Files;->isSymbolicLink(Lj$/nio/file/Path;)Z

    .line 84
    .line 85
    .line 86
    move-result v15

    .line 87
    if-eqz v15, :cond_2

    .line 88
    .line 89
    invoke-static {v0}, Lj$/nio/file/Files;->readSymbolicLink(Lj$/nio/file/Path;)Lj$/nio/file/Path;

    .line 90
    .line 91
    .line 92
    move-result-object v0

    .line 93
    const-string v15, "<unknown>"

    .line 94
    .line 95
    if-eqz v0, :cond_0

    .line 96
    .line 97
    invoke-interface {v0}, Lj$/nio/file/Path;->getFileName()Lj$/nio/file/Path;

    .line 98
    .line 99
    .line 100
    move-result-object v16

    .line 101
    if-eqz v16, :cond_0

    .line 102
    .line 103
    invoke-interface {v0}, Lj$/nio/file/Path;->getFileName()Lj$/nio/file/Path;

    .line 104
    .line 105
    .line 106
    move-result-object v0

    .line 107
    invoke-interface {v0}, Lj$/nio/file/Path;->toString()Ljava/lang/String;

    .line 108
    .line 109
    .line 110
    move-result-object v15

    .line 111
    :cond_0
    const-string v0, "  Skipping symbolic link: %s, target: %s"

    .line 112
    .line 113
    invoke-virtual {v14}, Ljava/io/File;->getName()Ljava/lang/String;

    .line 114
    .line 115
    .line 116
    move-result-object v16

    .line 117
    new-array v12, v12, [Ljava/lang/Object;

    .line 118
    .line 119
    aput-object v16, v12, v11

    .line 120
    .line 121
    aput-object v15, v12, v13

    .line 122
    .line 123
    invoke-static {v1, v0, v12}, Lobx;->c(Landroid/util/Printer;Ljava/lang/String;[Ljava/lang/Object;)V
    :try_end_0
    .catch Ljava/lang/SecurityException; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 124
    .line 125
    .line 126
    :cond_1
    move/from16 v16, v11

    .line 127
    .line 128
    goto :goto_3

    .line 129
    :cond_2
    move/from16 v16, v11

    .line 130
    .line 131
    goto :goto_2

    .line 132
    :catch_0
    move-exception v0

    .line 133
    goto :goto_1

    .line 134
    :catch_1
    move-exception v0

    .line 135
    :goto_1
    invoke-virtual {v14}, Ljava/io/File;->getName()Ljava/lang/String;

    .line 136
    .line 137
    .line 138
    move-result-object v12

    .line 139
    invoke-virtual {v0}, Ljava/lang/Exception;->getMessage()Ljava/lang/String;

    .line 140
    .line 141
    .line 142
    move-result-object v0

    .line 143
    new-instance v15, Ljava/lang/StringBuilder;

    .line 144
    .line 145
    move/from16 v16, v11

    .line 146
    .line 147
    const-string v11, "  Error checking symbolic link status for "

    .line 148
    .line 149
    invoke-direct {v15, v11}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 150
    .line 151
    .line 152
    invoke-virtual {v15, v12}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 153
    .line 154
    .line 155
    const-string v11, ": "

    .line 156
    .line 157
    invoke-virtual {v15, v11}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 158
    .line 159
    .line 160
    invoke-virtual {v15, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 161
    .line 162
    .line 163
    invoke-virtual {v15}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 164
    .line 165
    .line 166
    move-result-object v0

    .line 167
    invoke-interface {v1, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 168
    .line 169
    .line 170
    :goto_2
    invoke-virtual {v14}, Ljava/io/File;->isDirectory()Z

    .line 171
    .line 172
    .line 173
    move-result v0

    .line 174
    if-eqz v0, :cond_3

    .line 175
    .line 176
    invoke-interface {v10, v14}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 177
    .line 178
    .line 179
    goto :goto_3

    .line 180
    :cond_3
    iget v0, v6, Lobr;->b:I

    .line 181
    .line 182
    add-int/2addr v0, v13

    .line 183
    iput v0, v6, Lobr;->b:I

    .line 184
    .line 185
    invoke-interface {v4, v14}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 186
    .line 187
    .line 188
    :goto_3
    add-int/lit8 v5, v5, 0x1

    .line 189
    .line 190
    move/from16 v11, v16

    .line 191
    .line 192
    goto :goto_0

    .line 193
    :cond_4
    move/from16 v16, v11

    .line 194
    .line 195
    new-instance v11, Lobq;

    .line 196
    .line 197
    invoke-direct {v11, v7, v8, v7, v8}, Lobq;-><init>(JJ)V

    .line 198
    .line 199
    .line 200
    invoke-interface {v4}, Ljava/util/List;->isEmpty()Z

    .line 201
    .line 202
    .line 203
    move-result v0

    .line 204
    if-nez v0, :cond_10

    .line 205
    .line 206
    const-string v0, "  Name | Logical Size | On-Disk Size"

    .line 207
    .line 208
    invoke-interface {v1, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 209
    .line 210
    .line 211
    invoke-interface {v4}, Ljava/util/List;->size()I

    .line 212
    .line 213
    .line 214
    move-result v0

    .line 215
    const/4 v2, 0x0

    .line 216
    const/16 v3, 0x32

    .line 217
    .line 218
    if-nez p2, :cond_5

    .line 219
    .line 220
    if-le v0, v3, :cond_5

    .line 221
    .line 222
    new-instance v2, Ljava/util/PriorityQueue;

    .line 223
    .line 224
    sget-object v0, Lobp;->a:Ljava/util/Comparator;

    .line 225
    .line 226
    invoke-direct {v2, v3, v0}, Ljava/util/PriorityQueue;-><init>(ILjava/util/Comparator;)V

    .line 227
    .line 228
    .line 229
    :cond_5
    invoke-interface {v4}, Ljava/util/List;->size()I

    .line 230
    .line 231
    .line 232
    move-result v5

    .line 233
    move-wide/from16 v18, v7

    .line 234
    .line 235
    move-wide/from16 v20, v18

    .line 236
    .line 237
    move-wide/from16 v23, v20

    .line 238
    .line 239
    move-wide/from16 v25, v23

    .line 240
    .line 241
    move/from16 v27, v12

    .line 242
    .line 243
    move/from16 v15, v16

    .line 244
    .line 245
    move/from16 v17, v15

    .line 246
    .line 247
    move/from16 v22, v17

    .line 248
    .line 249
    :goto_4
    const-string v12, "  %s\t%,d\t%,d\t"

    .line 250
    .line 251
    if-ge v15, v5, :cond_c

    .line 252
    .line 253
    invoke-interface {v4, v15}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 254
    .line 255
    .line 256
    move-result-object v0

    .line 257
    move-object/from16 v28, v0

    .line 258
    .line 259
    check-cast v28, Ljava/io/File;

    .line 260
    .line 261
    invoke-virtual {v6, v1}, Lobr;->a(Landroid/util/Printer;)Z

    .line 262
    .line 263
    .line 264
    move-result v0

    .line 265
    if-nez v0, :cond_12

    .line 266
    .line 267
    invoke-static/range {v28 .. v28}, Lj$/io/FileRetargetClass;->toPath(Ljava/io/File;)Lj$/nio/file/Path;

    .line 268
    .line 269
    .line 270
    move-result-object v0

    .line 271
    :try_start_1
    const-class v14, Lj$/nio/file/attribute/BasicFileAttributes;

    .line 272
    .line 273
    new-array v3, v13, [Lj$/nio/file/LinkOption;

    .line 274
    .line 275
    sget-object v29, Lj$/nio/file/LinkOption;->NOFOLLOW_LINKS:Lj$/nio/file/LinkOption;

    .line 276
    .line 277
    aput-object v29, v3, v16

    .line 278
    .line 279
    invoke-static {v0, v14, v3}, Lj$/nio/file/Files;->readAttributes(Lj$/nio/file/Path;Ljava/lang/Class;[Lj$/nio/file/LinkOption;)Lj$/nio/file/attribute/BasicFileAttributes;

    .line 280
    .line 281
    .line 282
    move-result-object v0

    .line 283
    invoke-interface {v0}, Lj$/nio/file/attribute/BasicFileAttributes;->fileKey()Ljava/lang/Object;

    .line 284
    .line 285
    .line 286
    move-result-object v0

    .line 287
    if-eqz v0, :cond_6

    .line 288
    .line 289
    iget-object v3, v6, Lobr;->a:Ljava/util/Set;

    .line 290
    .line 291
    invoke-interface {v3, v0}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 292
    .line 293
    .line 294
    move-result v0
    :try_end_1
    .catch Ljava/io/IOException; {:try_start_1 .. :try_end_1} :catch_4
    .catch Ljava/lang/SecurityException; {:try_start_1 .. :try_end_1} :catch_3
    .catch Ljava/lang/UnsupportedOperationException; {:try_start_1 .. :try_end_1} :catch_2

    .line 295
    if-nez v0, :cond_6

    .line 296
    .line 297
    invoke-virtual/range {v28 .. v28}, Ljava/io/File;->getName()Ljava/lang/String;

    .line 298
    .line 299
    .line 300
    move-result-object v0

    .line 301
    new-array v3, v13, [Ljava/lang/Object;

    .line 302
    .line 303
    aput-object v0, v3, v16

    .line 304
    .line 305
    const-string v0, "  %s\t0\t0\t(Hard link, already counted)"

    .line 306
    .line 307
    invoke-static {v1, v0, v3}, Lobx;->c(Landroid/util/Printer;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 308
    .line 309
    .line 310
    move/from16 v29, v13

    .line 311
    .line 312
    goto/16 :goto_8

    .line 313
    .line 314
    :catch_2
    invoke-virtual/range {v28 .. v28}, Ljava/io/File;->getName()Ljava/lang/String;

    .line 315
    .line 316
    .line 317
    move-result-object v0

    .line 318
    new-instance v3, Ljava/lang/StringBuilder;

    .line 319
    .line 320
    const-string v14, "  FileKey not supported for: "

    .line 321
    .line 322
    invoke-direct {v3, v14}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 323
    .line 324
    .line 325
    invoke-virtual {v3, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 326
    .line 327
    .line 328
    const-string v0, " (filesystem limitation)"

    .line 329
    .line 330
    invoke-virtual {v3, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 331
    .line 332
    .line 333
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 334
    .line 335
    .line 336
    move-result-object v0

    .line 337
    invoke-interface {v1, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 338
    .line 339
    .line 340
    :cond_6
    move/from16 v29, v13

    .line 341
    .line 342
    goto :goto_6

    .line 343
    :catch_3
    move-exception v0

    .line 344
    goto :goto_5

    .line 345
    :catch_4
    move-exception v0

    .line 346
    :goto_5
    invoke-virtual/range {v28 .. v28}, Ljava/io/File;->getName()Ljava/lang/String;

    .line 347
    .line 348
    .line 349
    move-result-object v3

    .line 350
    invoke-virtual {v0}, Ljava/lang/Exception;->getMessage()Ljava/lang/String;

    .line 351
    .line 352
    .line 353
    move-result-object v0

    .line 354
    new-instance v14, Ljava/lang/StringBuilder;

    .line 355
    .line 356
    move/from16 v29, v13

    .line 357
    .line 358
    const-string v13, "  Could not get attributes for: "

    .line 359
    .line 360
    invoke-direct {v14, v13}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 361
    .line 362
    .line 363
    invoke-virtual {v14, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 364
    .line 365
    .line 366
    const-string v3, " - "

    .line 367
    .line 368
    invoke-virtual {v14, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 369
    .line 370
    .line 371
    invoke-virtual {v14, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 372
    .line 373
    .line 374
    invoke-virtual {v14}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 375
    .line 376
    .line 377
    move-result-object v0

    .line 378
    invoke-interface {v1, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 379
    .line 380
    .line 381
    :goto_6
    add-int/lit8 v17, v17, 0x1

    .line 382
    .line 383
    invoke-virtual/range {v28 .. v28}, Ljava/io/File;->length()J

    .line 384
    .line 385
    .line 386
    move-result-wide v32

    .line 387
    cmp-long v0, v32, v18

    .line 388
    .line 389
    if-nez v0, :cond_7

    .line 390
    .line 391
    move-wide/from16 v34, v18

    .line 392
    .line 393
    goto :goto_7

    .line 394
    :cond_7
    add-long v13, v32, p3

    .line 395
    .line 396
    const-wide/16 v30, -0x1

    .line 397
    .line 398
    add-long v13, v13, v30

    .line 399
    .line 400
    div-long v13, v13, p3

    .line 401
    .line 402
    mul-long v13, v13, p3

    .line 403
    .line 404
    move-wide/from16 v34, v13

    .line 405
    .line 406
    :goto_7
    add-long v7, v7, v32

    .line 407
    .line 408
    move-wide/from16 v13, v20

    .line 409
    .line 410
    add-long v20, v13, v34

    .line 411
    .line 412
    if-nez p2, :cond_b

    .line 413
    .line 414
    if-eqz v2, :cond_a

    .line 415
    .line 416
    new-instance v30, Lobp;

    .line 417
    .line 418
    invoke-virtual/range {v28 .. v28}, Ljava/io/File;->getName()Ljava/lang/String;

    .line 419
    .line 420
    .line 421
    move-result-object v31

    .line 422
    invoke-direct/range {v30 .. v35}, Lobp;-><init>(Ljava/lang/String;JJ)V

    .line 423
    .line 424
    .line 425
    move-object/from16 v0, v30

    .line 426
    .line 427
    invoke-virtual {v2}, Ljava/util/PriorityQueue;->size()I

    .line 428
    .line 429
    .line 430
    move-result v3

    .line 431
    const/16 v13, 0x32

    .line 432
    .line 433
    if-ge v3, v13, :cond_8

    .line 434
    .line 435
    invoke-virtual {v2, v0}, Ljava/util/PriorityQueue;->offer(Ljava/lang/Object;)Z

    .line 436
    .line 437
    .line 438
    goto :goto_8

    .line 439
    :cond_8
    add-int/lit8 v22, v22, 0x1

    .line 440
    .line 441
    invoke-virtual {v2}, Ljava/util/PriorityQueue;->peek()Ljava/lang/Object;

    .line 442
    .line 443
    .line 444
    move-result-object v3

    .line 445
    check-cast v3, Lobp;

    .line 446
    .line 447
    if-eqz v3, :cond_9

    .line 448
    .line 449
    sget-object v12, Lobp;->a:Ljava/util/Comparator;

    .line 450
    .line 451
    invoke-interface {v12, v0, v3}, Ljava/util/Comparator;->compare(Ljava/lang/Object;Ljava/lang/Object;)I

    .line 452
    .line 453
    .line 454
    move-result v12

    .line 455
    if-lez v12, :cond_9

    .line 456
    .line 457
    invoke-virtual {v2}, Ljava/util/PriorityQueue;->poll()Ljava/lang/Object;

    .line 458
    .line 459
    .line 460
    invoke-virtual {v2, v0}, Ljava/util/PriorityQueue;->offer(Ljava/lang/Object;)Z

    .line 461
    .line 462
    .line 463
    iget-wide v13, v3, Lobp;->d:J

    .line 464
    .line 465
    add-long v23, v23, v13

    .line 466
    .line 467
    iget-wide v12, v3, Lobp;->e:J

    .line 468
    .line 469
    add-long v25, v25, v12

    .line 470
    .line 471
    goto :goto_8

    .line 472
    :cond_9
    add-long v23, v23, v32

    .line 473
    .line 474
    add-long v25, v25, v34

    .line 475
    .line 476
    goto :goto_8

    .line 477
    :cond_a
    invoke-virtual/range {v28 .. v28}, Ljava/io/File;->getName()Ljava/lang/String;

    .line 478
    .line 479
    .line 480
    move-result-object v0

    .line 481
    const/4 v3, 0x3

    .line 482
    new-array v13, v3, [Ljava/lang/Object;

    .line 483
    .line 484
    aput-object v0, v13, v16

    .line 485
    .line 486
    invoke-static/range {v32 .. v33}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 487
    .line 488
    .line 489
    move-result-object v0

    .line 490
    aput-object v0, v13, v29

    .line 491
    .line 492
    invoke-static/range {v34 .. v35}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 493
    .line 494
    .line 495
    move-result-object v0

    .line 496
    aput-object v0, v13, v27

    .line 497
    .line 498
    invoke-static {v1, v12, v13}, Lobx;->c(Landroid/util/Printer;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 499
    .line 500
    .line 501
    :cond_b
    :goto_8
    add-int/lit8 v15, v15, 0x1

    .line 502
    .line 503
    move/from16 v13, v29

    .line 504
    .line 505
    goto/16 :goto_4

    .line 506
    .line 507
    :cond_c
    move/from16 v29, v13

    .line 508
    .line 509
    move-wide/from16 v13, v20

    .line 510
    .line 511
    if-eqz v2, :cond_e

    .line 512
    .line 513
    new-instance v0, Ljava/util/ArrayList;

    .line 514
    .line 515
    invoke-direct {v0, v2}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 516
    .line 517
    .line 518
    sget-object v2, Lobp;->b:Ljava/util/Comparator;

    .line 519
    .line 520
    invoke-static {v0, v2}, Lj$/util/List$-EL;->sort(Ljava/util/List;Ljava/util/Comparator;)V

    .line 521
    .line 522
    .line 523
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 524
    .line 525
    .line 526
    move-result v2

    .line 527
    move/from16 v3, v16

    .line 528
    .line 529
    :goto_9
    if-ge v3, v2, :cond_d

    .line 530
    .line 531
    invoke-interface {v0, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 532
    .line 533
    .line 534
    move-result-object v5

    .line 535
    check-cast v5, Lobp;

    .line 536
    .line 537
    iget-object v15, v5, Lobp;->c:Ljava/lang/String;

    .line 538
    .line 539
    move/from16 v20, v2

    .line 540
    .line 541
    move/from16 v21, v3

    .line 542
    .line 543
    iget-wide v2, v5, Lobp;->d:J

    .line 544
    .line 545
    invoke-static {v2, v3}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 546
    .line 547
    .line 548
    move-result-object v2

    .line 549
    move-object/from16 v28, v0

    .line 550
    .line 551
    const/4 v3, 0x3

    .line 552
    new-array v0, v3, [Ljava/lang/Object;

    .line 553
    .line 554
    aput-object v2, v0, v29

    .line 555
    .line 556
    move-object v2, v4

    .line 557
    iget-wide v3, v5, Lobp;->e:J

    .line 558
    .line 559
    invoke-static {v3, v4}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 560
    .line 561
    .line 562
    move-result-object v3

    .line 563
    aput-object v15, v0, v16

    .line 564
    .line 565
    aput-object v3, v0, v27

    .line 566
    .line 567
    invoke-static {v1, v12, v0}, Lobx;->c(Landroid/util/Printer;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 568
    .line 569
    .line 570
    add-int/lit8 v3, v21, 0x1

    .line 571
    .line 572
    move-object v4, v2

    .line 573
    move/from16 v2, v20

    .line 574
    .line 575
    move-object/from16 v0, v28

    .line 576
    .line 577
    goto :goto_9

    .line 578
    :cond_d
    move-object v2, v4

    .line 579
    invoke-static/range {v22 .. v22}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 580
    .line 581
    .line 582
    move-result-object v0

    .line 583
    const/4 v3, 0x3

    .line 584
    new-array v4, v3, [Ljava/lang/Object;

    .line 585
    .line 586
    aput-object v0, v4, v16

    .line 587
    .line 588
    invoke-static/range {v23 .. v24}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 589
    .line 590
    .line 591
    move-result-object v0

    .line 592
    aput-object v0, v4, v29

    .line 593
    .line 594
    invoke-static/range {v25 .. v26}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 595
    .line 596
    .line 597
    move-result-object v0

    .line 598
    aput-object v0, v4, v27

    .line 599
    .line 600
    const-string v0, "  ... (%d more files omitted, logical: %,d, on-disk: %,d)"

    .line 601
    .line 602
    invoke-static {v1, v0, v4}, Lobx;->c(Landroid/util/Printer;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 603
    .line 604
    .line 605
    goto :goto_a

    .line 606
    :cond_e
    move-object v2, v4

    .line 607
    :goto_a
    new-instance v0, Lobq;

    .line 608
    .line 609
    invoke-direct {v0, v7, v8, v13, v14}, Lobq;-><init>(JJ)V

    .line 610
    .line 611
    .line 612
    invoke-virtual {v11, v0}, Lobq;->a(Lobq;)V

    .line 613
    .line 614
    .line 615
    if-eqz p2, :cond_f

    .line 616
    .line 617
    if-lez v17, :cond_f

    .line 618
    .line 619
    invoke-static/range {v17 .. v17}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 620
    .line 621
    .line 622
    move-result-object v0

    .line 623
    move/from16 v3, v29

    .line 624
    .line 625
    new-array v4, v3, [Ljava/lang/Object;

    .line 626
    .line 627
    aput-object v0, v4, v16

    .line 628
    .line 629
    const-string v0, "  (%d files masked)"

    .line 630
    .line 631
    invoke-static {v1, v0, v4}, Lobx;->c(Landroid/util/Printer;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 632
    .line 633
    .line 634
    goto :goto_b

    .line 635
    :cond_f
    move/from16 v3, v29

    .line 636
    .line 637
    :goto_b
    invoke-static {v7, v8}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 638
    .line 639
    .line 640
    move-result-object v0

    .line 641
    move/from16 v4, v27

    .line 642
    .line 643
    new-array v5, v4, [Ljava/lang/Object;

    .line 644
    .line 645
    aput-object v0, v5, v16

    .line 646
    .line 647
    invoke-static {v13, v14}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 648
    .line 649
    .line 650
    move-result-object v0

    .line 651
    aput-object v0, v5, v3

    .line 652
    .line 653
    const-string v0, "  <Subtotal files>\t%,d\t%,d"

    .line 654
    .line 655
    invoke-static {v1, v0, v5}, Lobx;->c(Landroid/util/Printer;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 656
    .line 657
    .line 658
    goto :goto_c

    .line 659
    :cond_10
    move-object v2, v4

    .line 660
    move-wide/from16 v18, v7

    .line 661
    .line 662
    :goto_c
    invoke-interface {v2}, Ljava/util/List;->clear()V

    .line 663
    .line 664
    .line 665
    invoke-interface {v1, v9}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 666
    .line 667
    .line 668
    new-instance v0, Ljava/util/HashMap;

    .line 669
    .line 670
    invoke-direct {v0}, Ljava/util/HashMap;-><init>()V

    .line 671
    .line 672
    .line 673
    invoke-interface {v10}, Ljava/util/List;->isEmpty()Z

    .line 674
    .line 675
    .line 676
    move-result v2

    .line 677
    if-nez v2, :cond_13

    .line 678
    .line 679
    invoke-virtual/range {p1 .. p1}, Ljava/io/File;->getName()Ljava/lang/String;

    .line 680
    .line 681
    .line 682
    move-result-object v2

    .line 683
    new-instance v3, Ljava/lang/StringBuilder;

    .line 684
    .line 685
    const-string v4, "  Subdirectories in "

    .line 686
    .line 687
    invoke-direct {v3, v4}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 688
    .line 689
    .line 690
    invoke-virtual {v3, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 691
    .line 692
    .line 693
    const/16 v2, 0x3a

    .line 694
    .line 695
    invoke-virtual {v3, v2}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 696
    .line 697
    .line 698
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 699
    .line 700
    .line 701
    move-result-object v2

    .line 702
    invoke-interface {v1, v2}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 703
    .line 704
    .line 705
    invoke-interface {v10}, Ljava/util/List;->size()I

    .line 706
    .line 707
    .line 708
    move-result v7

    .line 709
    move/from16 v8, v16

    .line 710
    .line 711
    :goto_d
    if-ge v8, v7, :cond_13

    .line 712
    .line 713
    invoke-interface {v10, v8}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 714
    .line 715
    .line 716
    move-result-object v2

    .line 717
    check-cast v2, Ljava/io/File;

    .line 718
    .line 719
    invoke-virtual {v6, v1}, Lobr;->b(Landroid/util/Printer;)Z

    .line 720
    .line 721
    .line 722
    move-result v3

    .line 723
    if-nez v3, :cond_13

    .line 724
    .line 725
    invoke-virtual {v2}, Ljava/io/File;->getName()Ljava/lang/String;

    .line 726
    .line 727
    .line 728
    move-result-object v3

    .line 729
    new-instance v4, Ljava/lang/StringBuilder;

    .line 730
    .line 731
    const-string v5, "  "

    .line 732
    .line 733
    invoke-direct {v4, v5}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 734
    .line 735
    .line 736
    invoke-virtual {v4, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 737
    .line 738
    .line 739
    const/16 v3, 0x2f

    .line 740
    .line 741
    invoke-virtual {v4, v3}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 742
    .line 743
    .line 744
    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 745
    .line 746
    .line 747
    move-result-object v3

    .line 748
    invoke-interface {v1, v3}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 749
    .line 750
    .line 751
    if-nez p2, :cond_11

    .line 752
    .line 753
    sget-object v3, Lobs;->b:Lxaf;

    .line 754
    .line 755
    invoke-virtual {v2}, Ljava/io/File;->getName()Ljava/lang/String;

    .line 756
    .line 757
    .line 758
    move-result-object v4

    .line 759
    invoke-virtual {v3, v4}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 760
    .line 761
    .line 762
    move-result v3

    .line 763
    if-nez v3, :cond_11

    .line 764
    .line 765
    move-wide/from16 v4, p3

    .line 766
    .line 767
    move/from16 v3, v16

    .line 768
    .line 769
    goto :goto_e

    .line 770
    :cond_11
    move-wide/from16 v4, p3

    .line 771
    .line 772
    const/4 v3, 0x1

    .line 773
    :goto_e
    invoke-static/range {v1 .. v6}, Lobs;->a(Landroid/util/Printer;Ljava/io/File;ZJLobr;)Lobq;

    .line 774
    .line 775
    .line 776
    move-result-object v3

    .line 777
    invoke-virtual {v6, v1}, Lobr;->a(Landroid/util/Printer;)Z

    .line 778
    .line 779
    .line 780
    move-result v4

    .line 781
    if-nez v4, :cond_12

    .line 782
    .line 783
    invoke-virtual {v11, v3}, Lobq;->a(Lobq;)V

    .line 784
    .line 785
    .line 786
    invoke-virtual {v2}, Ljava/io/File;->getName()Ljava/lang/String;

    .line 787
    .line 788
    .line 789
    move-result-object v2

    .line 790
    invoke-interface {v0, v2, v3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 791
    .line 792
    .line 793
    add-int/lit8 v8, v8, 0x1

    .line 794
    .line 795
    goto :goto_d

    .line 796
    :cond_12
    move-wide/from16 v1, v18

    .line 797
    .line 798
    goto/16 :goto_f

    .line 799
    .line 800
    :cond_13
    invoke-interface {v1, v9}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 801
    .line 802
    .line 803
    invoke-interface {v0}, Ljava/util/Map;->isEmpty()Z

    .line 804
    .line 805
    .line 806
    move-result v2

    .line 807
    if-nez v2, :cond_14

    .line 808
    .line 809
    invoke-virtual/range {p1 .. p1}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 810
    .line 811
    .line 812
    move-result-object v2

    .line 813
    new-instance v3, Ljava/lang/StringBuilder;

    .line 814
    .line 815
    const-string v4, "Subdirectory sizes in "

    .line 816
    .line 817
    invoke-direct {v3, v4}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 818
    .line 819
    .line 820
    invoke-virtual {v3, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 821
    .line 822
    .line 823
    const-string v2, " ranked by on-disk size:"

    .line 824
    .line 825
    invoke-virtual {v3, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 826
    .line 827
    .line 828
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 829
    .line 830
    .line 831
    move-result-object v2

    .line 832
    invoke-interface {v1, v2}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 833
    .line 834
    .line 835
    invoke-interface {v0}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 836
    .line 837
    .line 838
    move-result-object v0

    .line 839
    invoke-static {v0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 840
    .line 841
    .line 842
    move-result-object v0

    .line 843
    new-instance v2, Lica;

    .line 844
    .line 845
    const/16 v3, 0x8

    .line 846
    .line 847
    invoke-direct {v2, v3}, Lica;-><init>(I)V

    .line 848
    .line 849
    .line 850
    invoke-interface {v0, v2}, Lj$/util/stream/Stream;->sorted(Ljava/util/Comparator;)Lj$/util/stream/Stream;

    .line 851
    .line 852
    .line 853
    move-result-object v0

    .line 854
    new-instance v2, Lmap;

    .line 855
    .line 856
    const/16 v3, 0x10

    .line 857
    .line 858
    invoke-direct {v2, v1, v3}, Lmap;-><init>(Ljava/lang/Object;I)V

    .line 859
    .line 860
    .line 861
    invoke-interface {v0, v2}, Lj$/util/stream/Stream;->forEach(Ljava/util/function/Consumer;)V

    .line 862
    .line 863
    .line 864
    invoke-interface {v1, v9}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 865
    .line 866
    .line 867
    :cond_14
    invoke-virtual/range {p1 .. p1}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 868
    .line 869
    .line 870
    move-result-object v0

    .line 871
    const/4 v3, 0x3

    .line 872
    new-array v2, v3, [Ljava/lang/Object;

    .line 873
    .line 874
    aput-object v0, v2, v16

    .line 875
    .line 876
    iget-wide v3, v11, Lobq;->a:J

    .line 877
    .line 878
    invoke-static {v3, v4}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 879
    .line 880
    .line 881
    move-result-object v0

    .line 882
    const/16 v29, 0x1

    .line 883
    .line 884
    aput-object v0, v2, v29

    .line 885
    .line 886
    iget-wide v3, v11, Lobq;->b:J

    .line 887
    .line 888
    invoke-static {v3, v4}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 889
    .line 890
    .line 891
    move-result-object v0

    .line 892
    const/16 v27, 0x2

    .line 893
    .line 894
    aput-object v0, v2, v27

    .line 895
    .line 896
    const-string v0, "<Total for %s/>\t%,d\t%,d"

    .line 897
    .line 898
    invoke-static {v1, v0, v2}, Lobx;->c(Landroid/util/Printer;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 899
    .line 900
    .line 901
    const-string v0, "------------------------------------"

    .line 902
    .line 903
    invoke-interface {v1, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 904
    .line 905
    .line 906
    invoke-interface {v1, v9}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 907
    .line 908
    .line 909
    goto :goto_10

    .line 910
    :cond_15
    move-wide/from16 v18, v7

    .line 911
    .line 912
    const-string v0, "  No files or subdirectories found."

    .line 913
    .line 914
    invoke-interface {v1, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 915
    .line 916
    .line 917
    invoke-interface {v1, v9}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 918
    .line 919
    .line 920
    new-instance v11, Lobq;

    .line 921
    .line 922
    move-wide/from16 v1, v18

    .line 923
    .line 924
    invoke-direct {v11, v1, v2, v1, v2}, Lobq;-><init>(JJ)V

    .line 925
    .line 926
    .line 927
    goto :goto_10

    .line 928
    :cond_16
    move-wide v1, v7

    .line 929
    :goto_f
    new-instance v11, Lobq;

    .line 930
    .line 931
    invoke-direct {v11, v1, v2, v1, v2}, Lobq;-><init>(JJ)V

    .line 932
    .line 933
    .line 934
    :goto_10
    return-object v11
.end method

.method private static b(Landroid/content/Context;J)Ljava/lang/String;
    .locals 3

    .line 1
    sget-object v0, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 2
    .line 3
    invoke-static {p0, p1, p2}, Landroid/text/format/Formatter;->formatFileSize(Landroid/content/Context;J)Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    const/4 v1, 0x2

    .line 8
    new-array v1, v1, [Ljava/lang/Object;

    .line 9
    .line 10
    const/4 v2, 0x0

    .line 11
    aput-object p0, v1, v2

    .line 12
    .line 13
    invoke-static {p1, p2}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    const/4 p1, 0x1

    .line 18
    aput-object p0, v1, p1

    .line 19
    .line 20
    const-string p0, "%s (%d bytes)"

    .line 21
    .line 22
    invoke-static {v0, p0, v1}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    return-object p0
.end method

.method private static c(Landroid/content/Context;Ljava/io/File;Landroid/util/Printer;)V
    .locals 9

    .line 1
    const/4 v1, 0x0

    .line 2
    const/4 v2, 0x1

    .line 3
    if-eqz p1, :cond_0

    .line 4
    .line 5
    invoke-virtual {p1}, Ljava/io/File;->exists()Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    :try_start_0
    new-instance v0, Landroid/os/StatFs;

    .line 12
    .line 13
    invoke-virtual {p1}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 14
    .line 15
    .line 16
    move-result-object v3

    .line 17
    invoke-direct {v0, v3}, Landroid/os/StatFs;-><init>(Ljava/lang/String;)V

    .line 18
    .line 19
    .line 20
    invoke-virtual {v0}, Landroid/os/StatFs;->getBlockSizeLong()J

    .line 21
    .line 22
    .line 23
    move-result-wide v3
    :try_end_0
    .catch Ljava/lang/IllegalArgumentException; {:try_start_0 .. :try_end_0} :catch_0

    .line 24
    goto :goto_0

    .line 25
    :catch_0
    move-exception v0

    .line 26
    invoke-virtual {v0}, Ljava/lang/IllegalArgumentException;->printStackTrace()V

    .line 27
    .line 28
    .line 29
    const-wide/16 v3, 0x1000

    .line 30
    .line 31
    :goto_0
    move-wide v6, v3

    .line 32
    invoke-virtual {p1}, Ljava/io/File;->getPath()Ljava/lang/String;

    .line 33
    .line 34
    .line 35
    move-result-object v0

    .line 36
    new-instance v3, Ljava/lang/StringBuilder;

    .line 37
    .line 38
    const-string v4, "Detected block size: "

    .line 39
    .line 40
    invoke-direct {v3, v4}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 41
    .line 42
    .line 43
    invoke-virtual {v3, v6, v7}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    .line 44
    .line 45
    .line 46
    const-string v4, " bytes for "

    .line 47
    .line 48
    invoke-virtual {v3, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 49
    .line 50
    .line 51
    invoke-virtual {v3, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 52
    .line 53
    .line 54
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 55
    .line 56
    .line 57
    move-result-object v0

    .line 58
    invoke-interface {p2, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 59
    .line 60
    .line 61
    const-string v0, "===================================="

    .line 62
    .line 63
    invoke-interface {p2, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 64
    .line 65
    .line 66
    new-instance v3, Ljava/util/HashSet;

    .line 67
    .line 68
    invoke-direct {v3}, Ljava/util/HashSet;-><init>()V

    .line 69
    .line 70
    .line 71
    new-instance v8, Lobr;

    .line 72
    .line 73
    invoke-direct {v8, v3}, Lobr;-><init>(Ljava/util/Set;)V

    .line 74
    .line 75
    .line 76
    const/4 v5, 0x0

    .line 77
    move-object v4, p1

    .line 78
    move-object v3, p2

    .line 79
    invoke-static/range {v3 .. v8}, Lobs;->a(Landroid/util/Printer;Ljava/io/File;ZJLobr;)Lobq;

    .line 80
    .line 81
    .line 82
    move-result-object p1

    .line 83
    invoke-virtual {v4}, Ljava/io/File;->getName()Ljava/lang/String;

    .line 84
    .line 85
    .line 86
    move-result-object p2

    .line 87
    const/4 v4, 0x3

    .line 88
    new-array v4, v4, [Ljava/lang/Object;

    .line 89
    .line 90
    aput-object p2, v4, v1

    .line 91
    .line 92
    iget-wide v5, p1, Lobq;->b:J

    .line 93
    .line 94
    invoke-static {p0, v5, v6}, Lobs;->b(Landroid/content/Context;J)Ljava/lang/String;

    .line 95
    .line 96
    .line 97
    move-result-object p2

    .line 98
    aput-object p2, v4, v2

    .line 99
    .line 100
    iget-wide p1, p1, Lobq;->a:J

    .line 101
    .line 102
    invoke-static {p0, p1, p2}, Lobs;->b(Landroid/content/Context;J)Ljava/lang/String;

    .line 103
    .line 104
    .line 105
    move-result-object p0

    .line 106
    const/4 p1, 0x2

    .line 107
    aput-object p0, v4, p1

    .line 108
    .line 109
    const-string p0, "Grand Total estimated on-disk size for %s: %s, logical: %s"

    .line 110
    .line 111
    invoke-static {v3, p0, v4}, Lobx;->c(Landroid/util/Printer;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 112
    .line 113
    .line 114
    invoke-interface {v3, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 115
    .line 116
    .line 117
    goto :goto_2

    .line 118
    :cond_0
    move-object v4, p1

    .line 119
    move-object v3, p2

    .line 120
    if-eqz v4, :cond_1

    .line 121
    .line 122
    invoke-virtual {v4}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 123
    .line 124
    .line 125
    move-result-object p0

    .line 126
    goto :goto_1

    .line 127
    :cond_1
    const-string p0, "null"

    .line 128
    .line 129
    :goto_1
    new-array p1, v2, [Ljava/lang/Object;

    .line 130
    .line 131
    aput-object p0, p1, v1

    .line 132
    .line 133
    const-string p0, "%s not found or not accessible."

    .line 134
    .line 135
    invoke-static {v3, p0, p1}, Lobx;->c(Landroid/util/Printer;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 136
    .line 137
    .line 138
    :goto_2
    return-void
.end method


# virtual methods
.method public final dump(Landroid/util/Printer;Z)V
    .locals 12

    .line 1
    if-nez p2, :cond_3

    .line 2
    .line 3
    iget-object p0, p0, Lobs;->c:Landroid/content/Context;

    .line 4
    .line 5
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 6
    .line 7
    .line 8
    move-result-wide v0

    .line 9
    invoke-static {p0}, Lk$$ExternalSyntheticApiModelOutline0;->m(Landroid/content/Context;)Ljava/io/File;

    .line 10
    .line 11
    .line 12
    move-result-object p2

    .line 13
    invoke-static {p0, p2, p1}, Lobs;->c(Landroid/content/Context;Ljava/io/File;Landroid/util/Printer;)V

    .line 14
    .line 15
    .line 16
    invoke-static {}, Ljava/lang/Thread;->currentThread()Ljava/lang/Thread;

    .line 17
    .line 18
    .line 19
    move-result-object p2

    .line 20
    invoke-virtual {p2}, Ljava/lang/Thread;->isInterrupted()Z

    .line 21
    .line 22
    .line 23
    move-result p2

    .line 24
    if-nez p2, :cond_0

    .line 25
    .line 26
    const/4 p2, 0x0

    .line 27
    invoke-virtual {p0, p2}, Landroid/content/Context;->getExternalFilesDir(Ljava/lang/String;)Ljava/io/File;

    .line 28
    .line 29
    .line 30
    move-result-object p2

    .line 31
    invoke-static {p0, p2, p1}, Lobs;->c(Landroid/content/Context;Ljava/io/File;Landroid/util/Printer;)V

    .line 32
    .line 33
    .line 34
    :cond_0
    invoke-static {}, Ljava/lang/Thread;->currentThread()Ljava/lang/Thread;

    .line 35
    .line 36
    .line 37
    move-result-object p2

    .line 38
    invoke-virtual {p2}, Ljava/lang/Thread;->isInterrupted()Z

    .line 39
    .line 40
    .line 41
    move-result p2

    .line 42
    if-nez p2, :cond_2

    .line 43
    .line 44
    const-string p2, "storagestats"

    .line 45
    .line 46
    invoke-virtual {p0, p2}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    .line 47
    .line 48
    .line 49
    move-result-object p2

    .line 50
    invoke-static {p2}, Lk$$ExternalSyntheticApiModelOutline1;->m(Ljava/lang/Object;)Landroid/app/usage/StorageStatsManager;

    .line 51
    .line 52
    .line 53
    move-result-object p2

    .line 54
    if-nez p2, :cond_1

    .line 55
    .line 56
    const-string p0, "StorageStatsManager is null"

    .line 57
    .line 58
    invoke-interface {p1, p0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 59
    .line 60
    .line 61
    goto/16 :goto_0

    .line 62
    .line 63
    :cond_1
    invoke-virtual {p0}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 64
    .line 65
    .line 66
    move-result-object v2

    .line 67
    :try_start_0
    invoke-static {}, Lk$$ExternalSyntheticApiModelOutline1;->m()Ljava/util/UUID;

    .line 68
    .line 69
    .line 70
    move-result-object v3

    .line 71
    invoke-static {}, Landroid/os/Process;->myUserHandle()Landroid/os/UserHandle;

    .line 72
    .line 73
    .line 74
    move-result-object v4

    .line 75
    invoke-static {p2, v3, v2, v4}, Lk$$ExternalSyntheticApiModelOutline1;->m(Landroid/app/usage/StorageStatsManager;Ljava/util/UUID;Ljava/lang/String;Landroid/os/UserHandle;)Landroid/app/usage/StorageStats;

    .line 76
    .line 77
    .line 78
    move-result-object p2

    .line 79
    invoke-static {p2}, Lk$$ExternalSyntheticApiModelOutline1;->m(Landroid/app/usage/StorageStats;)J

    .line 80
    .line 81
    .line 82
    move-result-wide v2

    .line 83
    invoke-static {p2}, Lk$$ExternalSyntheticApiModelOutline1;->m$1(Landroid/app/usage/StorageStats;)J

    .line 84
    .line 85
    .line 86
    move-result-wide v4

    .line 87
    invoke-static {p2}, Lk$$ExternalSyntheticApiModelOutline1;->m$2(Landroid/app/usage/StorageStats;)J

    .line 88
    .line 89
    .line 90
    move-result-wide v6

    .line 91
    sub-long v8, v4, v6

    .line 92
    .line 93
    const-string p2, "App Size: %s"

    .line 94
    .line 95
    invoke-static {p0, v2, v3}, Lobs;->b(Landroid/content/Context;J)Ljava/lang/String;

    .line 96
    .line 97
    .line 98
    move-result-object v2

    .line 99
    const/4 v3, 0x1

    .line 100
    new-array v10, v3, [Ljava/lang/Object;

    .line 101
    .line 102
    const/4 v11, 0x0

    .line 103
    aput-object v2, v10, v11

    .line 104
    .line 105
    invoke-static {p1, p2, v10}, Lobx;->c(Landroid/util/Printer;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 106
    .line 107
    .line 108
    const-string p2, "User Data: %s"

    .line 109
    .line 110
    invoke-static {p0, v8, v9}, Lobs;->b(Landroid/content/Context;J)Ljava/lang/String;

    .line 111
    .line 112
    .line 113
    move-result-object v2

    .line 114
    new-array v8, v3, [Ljava/lang/Object;

    .line 115
    .line 116
    aput-object v2, v8, v11

    .line 117
    .line 118
    invoke-static {p1, p2, v8}, Lobx;->c(Landroid/util/Printer;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 119
    .line 120
    .line 121
    const-string p2, "Cache Size: %s"

    .line 122
    .line 123
    invoke-static {p0, v6, v7}, Lobs;->b(Landroid/content/Context;J)Ljava/lang/String;

    .line 124
    .line 125
    .line 126
    move-result-object v2

    .line 127
    new-array v6, v3, [Ljava/lang/Object;

    .line 128
    .line 129
    aput-object v2, v6, v11

    .line 130
    .line 131
    invoke-static {p1, p2, v6}, Lobx;->c(Landroid/util/Printer;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 132
    .line 133
    .line 134
    const-string p2, "Total Data: %s"

    .line 135
    .line 136
    invoke-static {p0, v4, v5}, Lobs;->b(Landroid/content/Context;J)Ljava/lang/String;

    .line 137
    .line 138
    .line 139
    move-result-object p0

    .line 140
    new-array v2, v3, [Ljava/lang/Object;

    .line 141
    .line 142
    aput-object p0, v2, v11

    .line 143
    .line 144
    invoke-static {p1, p2, v2}, Lobx;->c(Landroid/util/Printer;Ljava/lang/String;[Ljava/lang/Object;)V
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_2
    .catch Landroid/content/pm/PackageManager$NameNotFoundException; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/lang/SecurityException; {:try_start_0 .. :try_end_0} :catch_0

    .line 145
    .line 146
    .line 147
    goto :goto_0

    .line 148
    :catch_0
    move-exception p0

    .line 149
    invoke-virtual {p0}, Ljava/lang/SecurityException;->getMessage()Ljava/lang/String;

    .line 150
    .line 151
    .line 152
    move-result-object p0

    .line 153
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 154
    .line 155
    .line 156
    move-result-object p0

    .line 157
    const-string p2, "SecurityException: "

    .line 158
    .line 159
    invoke-virtual {p2, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 160
    .line 161
    .line 162
    move-result-object p0

    .line 163
    invoke-interface {p1, p0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 164
    .line 165
    .line 166
    goto :goto_0

    .line 167
    :catch_1
    move-exception p0

    .line 168
    invoke-virtual {p0}, Landroid/content/pm/PackageManager$NameNotFoundException;->getMessage()Ljava/lang/String;

    .line 169
    .line 170
    .line 171
    move-result-object p0

    .line 172
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 173
    .line 174
    .line 175
    move-result-object p0

    .line 176
    const-string p2, "NameNotFoundException: "

    .line 177
    .line 178
    invoke-virtual {p2, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 179
    .line 180
    .line 181
    move-result-object p0

    .line 182
    invoke-interface {p1, p0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 183
    .line 184
    .line 185
    goto :goto_0

    .line 186
    :catch_2
    move-exception p0

    .line 187
    invoke-virtual {p0}, Ljava/io/IOException;->getMessage()Ljava/lang/String;

    .line 188
    .line 189
    .line 190
    move-result-object p0

    .line 191
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 192
    .line 193
    .line 194
    move-result-object p0

    .line 195
    const-string p2, "IOException: "

    .line 196
    .line 197
    invoke-virtual {p2, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 198
    .line 199
    .line 200
    move-result-object p0

    .line 201
    invoke-interface {p1, p0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 202
    .line 203
    .line 204
    :cond_2
    :goto_0
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 205
    .line 206
    .line 207
    move-result-wide v2

    .line 208
    sub-long/2addr v2, v0

    .line 209
    new-instance p0, Ljava/lang/StringBuilder;

    .line 210
    .line 211
    const-string p2, "DiskUsageDumper completed in "

    .line 212
    .line 213
    invoke-direct {p0, p2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 214
    .line 215
    .line 216
    invoke-virtual {p0, v2, v3}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    .line 217
    .line 218
    .line 219
    invoke-virtual {p0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 220
    .line 221
    .line 222
    move-result-object p0

    .line 223
    invoke-interface {p1, p0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 224
    .line 225
    .line 226
    :cond_3
    return-void
.end method

.method public final synthetic dump(Loby;Landroid/util/Printer;Z)V
    .locals 0

    const/4 p1, 0x0

    .line 227
    invoke-interface {p0, p2, p1}, Lobz;->dump(Landroid/util/Printer;Z)V

    return-void
.end method

.method public final getDumpableTag()Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, "DiskUsageDumper"

    .line 2
    .line 3
    return-object p0
.end method

.method public final supportDumpOnWorkerThread()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method
