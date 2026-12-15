.class public final Laov;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Ljava/util/concurrent/Executor;

.field b:Laok;

.field public c:Laot;

.field public d:Lawj;

.field public e:Lawj;

.field public final f:Z

.field public final g:Lya;

.field private final h:Landroid/hardware/camera2/CameraCharacteristics;


# direct methods
.method public constructor <init>(Ljava/util/concurrent/Executor;Landroid/hardware/camera2/CameraCharacteristics;)V
    .locals 2

    .line 1
    sget-object v0, Lavv;->a:Lya;

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    const-class v1, Landroidx/camera/core/internal/compat/quirk/LowMemoryQuirk;

    .line 7
    .line 8
    invoke-static {v1}, Lavv;->a(Ljava/lang/Class;)Lase;

    .line 9
    .line 10
    .line 11
    move-result-object v1

    .line 12
    if-eqz v1, :cond_0

    .line 13
    .line 14
    new-instance v1, Laut;

    .line 15
    .line 16
    invoke-direct {v1, p1}, Laut;-><init>(Ljava/util/concurrent/Executor;)V

    .line 17
    .line 18
    .line 19
    iput-object v1, p0, Laov;->a:Ljava/util/concurrent/Executor;

    .line 20
    .line 21
    goto :goto_0

    .line 22
    :cond_0
    iput-object p1, p0, Laov;->a:Ljava/util/concurrent/Executor;

    .line 23
    .line 24
    :goto_0
    iput-object p2, p0, Laov;->h:Landroid/hardware/camera2/CameraCharacteristics;

    .line 25
    .line 26
    iput-object v0, p0, Laov;->g:Lya;

    .line 27
    .line 28
    const-class p1, Landroidx/camera/core/internal/compat/quirk/IncorrectJpegMetadataQuirk;

    .line 29
    .line 30
    invoke-virtual {v0, p1}, Lya;->m(Ljava/lang/Class;)Z

    .line 31
    .line 32
    .line 33
    move-result p1

    .line 34
    iput-boolean p1, p0, Laov;->f:Z

    .line 35
    .line 36
    return-void
.end method

.method private static final c(Laow;Lamf;)V
    .locals 3

    .line 1
    invoke-static {}, Laus;->a()Ljava/util/concurrent/ScheduledExecutorService;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    new-instance v1, Lvq;

    .line 6
    .line 7
    const/16 v2, 0x10

    .line 8
    .line 9
    invoke-direct {v1, p0, p1, v2}, Lvq;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 10
    .line 11
    .line 12
    invoke-interface {v0, v1}, Ljava/util/concurrent/ScheduledExecutorService;->execute(Ljava/lang/Runnable;)V

    .line 13
    .line 14
    .line 15
    return-void
.end method

.method private final d(Lawk;Lamb;I)V
    .locals 16

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move/from16 v1, p3

    .line 4
    .line 5
    iget-object v0, v0, Laov;->e:Lawj;

    .line 6
    .line 7
    new-instance v2, Laol;

    .line 8
    .line 9
    move-object/from16 v3, p1

    .line 10
    .line 11
    invoke-direct {v2, v3, v1}, Laol;-><init>(Lawk;I)V

    .line 12
    .line 13
    .line 14
    invoke-interface {v0, v2}, Lawj;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 15
    .line 16
    .line 17
    move-result-object v0

    .line 18
    move-object v2, v0

    .line 19
    check-cast v2, Lawk;

    .line 20
    .line 21
    iget-object v3, v2, Lawk;->e:Landroid/graphics/Rect;

    .line 22
    .line 23
    iget-object v4, v2, Lawk;->d:Landroid/util/Size;

    .line 24
    .line 25
    invoke-static {v3, v4}, Lauk;->i(Landroid/graphics/Rect;Landroid/util/Size;)Z

    .line 26
    .line 27
    .line 28
    move-result v3

    .line 29
    const/4 v4, 0x0

    .line 30
    const/4 v5, 0x1

    .line 31
    const/4 v6, 0x0

    .line 32
    if-eqz v3, :cond_1

    .line 33
    .line 34
    iget v0, v2, Lawk;->c:I

    .line 35
    .line 36
    invoke-static {v0}, Laus;->B(I)Z

    .line 37
    .line 38
    .line 39
    move-result v0

    .line 40
    invoke-static {v0, v4}, Lbou;->i(ZLjava/lang/String;)V

    .line 41
    .line 42
    .line 43
    iget-object v0, v2, Lawk;->a:Ljava/lang/Object;

    .line 44
    .line 45
    check-cast v0, [B

    .line 46
    .line 47
    :try_start_0
    array-length v3, v0

    .line 48
    invoke-static {v0, v6, v3, v6}, Landroid/graphics/BitmapRegionDecoder;->newInstance([BIIZ)Landroid/graphics/BitmapRegionDecoder;

    .line 49
    .line 50
    .line 51
    move-result-object v0
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 52
    iget-object v3, v2, Lawk;->e:Landroid/graphics/Rect;

    .line 53
    .line 54
    new-instance v7, Landroid/graphics/BitmapFactory$Options;

    .line 55
    .line 56
    invoke-direct {v7}, Landroid/graphics/BitmapFactory$Options;-><init>()V

    .line 57
    .line 58
    .line 59
    invoke-virtual {v0, v3, v7}, Landroid/graphics/BitmapRegionDecoder;->decodeRegion(Landroid/graphics/Rect;Landroid/graphics/BitmapFactory$Options;)Landroid/graphics/Bitmap;

    .line 60
    .line 61
    .line 62
    move-result-object v8

    .line 63
    iget-object v0, v2, Lawk;->b:Laty;

    .line 64
    .line 65
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 66
    .line 67
    .line 68
    move-result-object v0

    .line 69
    move-object v9, v0

    .line 70
    check-cast v9, Laty;

    .line 71
    .line 72
    new-instance v12, Landroid/graphics/Rect;

    .line 73
    .line 74
    invoke-virtual {v8}, Landroid/graphics/Bitmap;->getWidth()I

    .line 75
    .line 76
    .line 77
    move-result v0

    .line 78
    invoke-virtual {v8}, Landroid/graphics/Bitmap;->getHeight()I

    .line 79
    .line 80
    .line 81
    move-result v7

    .line 82
    invoke-direct {v12, v6, v6, v0, v7}, Landroid/graphics/Rect;-><init>(IIII)V

    .line 83
    .line 84
    .line 85
    iget v13, v2, Lawk;->f:I

    .line 86
    .line 87
    iget-object v0, v2, Lawk;->g:Landroid/graphics/Matrix;

    .line 88
    .line 89
    iget-object v15, v2, Lawk;->h:Lapp;

    .line 90
    .line 91
    invoke-static {v0, v3}, Lauk;->d(Landroid/graphics/Matrix;Landroid/graphics/Rect;)Landroid/graphics/Matrix;

    .line 92
    .line 93
    .line 94
    move-result-object v14

    .line 95
    new-instance v7, Lawk;

    .line 96
    .line 97
    new-instance v11, Landroid/util/Size;

    .line 98
    .line 99
    invoke-virtual {v8}, Landroid/graphics/Bitmap;->getWidth()I

    .line 100
    .line 101
    .line 102
    move-result v0

    .line 103
    invoke-virtual {v8}, Landroid/graphics/Bitmap;->getHeight()I

    .line 104
    .line 105
    .line 106
    move-result v2

    .line 107
    invoke-direct {v11, v0, v2}, Landroid/util/Size;-><init>(II)V

    .line 108
    .line 109
    .line 110
    const/16 v10, 0x2a

    .line 111
    .line 112
    invoke-direct/range {v7 .. v15}, Lawk;-><init>(Ljava/lang/Object;Laty;ILandroid/util/Size;Landroid/graphics/Rect;ILandroid/graphics/Matrix;Lapp;)V

    .line 113
    .line 114
    .line 115
    new-instance v0, Laoe;

    .line 116
    .line 117
    invoke-direct {v0, v7, v1}, Laoe;-><init>(Lawk;I)V

    .line 118
    .line 119
    .line 120
    iget-object v1, v0, Laoe;->a:Lawk;

    .line 121
    .line 122
    new-instance v2, Ljava/io/ByteArrayOutputStream;

    .line 123
    .line 124
    invoke-direct {v2}, Ljava/io/ByteArrayOutputStream;-><init>()V

    .line 125
    .line 126
    .line 127
    iget v0, v0, Laoe;->b:I

    .line 128
    .line 129
    iget-object v3, v1, Lawk;->a:Ljava/lang/Object;

    .line 130
    .line 131
    check-cast v3, Landroid/graphics/Bitmap;

    .line 132
    .line 133
    sget-object v7, Landroid/graphics/Bitmap$CompressFormat;->JPEG:Landroid/graphics/Bitmap$CompressFormat;

    .line 134
    .line 135
    invoke-virtual {v3, v7, v0, v2}, Landroid/graphics/Bitmap;->compress(Landroid/graphics/Bitmap$CompressFormat;ILjava/io/OutputStream;)Z

    .line 136
    .line 137
    .line 138
    invoke-virtual {v2}, Ljava/io/ByteArrayOutputStream;->toByteArray()[B

    .line 139
    .line 140
    .line 141
    move-result-object v8

    .line 142
    iget-object v0, v1, Lawk;->b:Laty;

    .line 143
    .line 144
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 145
    .line 146
    .line 147
    move-result-object v0

    .line 148
    move-object v9, v0

    .line 149
    check-cast v9, Laty;

    .line 150
    .line 151
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 152
    .line 153
    const/16 v2, 0x22

    .line 154
    .line 155
    const/16 v7, 0x100

    .line 156
    .line 157
    if-lt v0, v2, :cond_0

    .line 158
    .line 159
    invoke-static {v3}, Laov$$ExternalSyntheticApiModelOutline0;->m(Landroid/graphics/Bitmap;)Z

    .line 160
    .line 161
    .line 162
    move-result v0

    .line 163
    if-eqz v0, :cond_0

    .line 164
    .line 165
    const/16 v7, 0x1005

    .line 166
    .line 167
    :cond_0
    move v10, v7

    .line 168
    iget-object v11, v1, Lawk;->d:Landroid/util/Size;

    .line 169
    .line 170
    iget-object v12, v1, Lawk;->e:Landroid/graphics/Rect;

    .line 171
    .line 172
    iget v13, v1, Lawk;->f:I

    .line 173
    .line 174
    iget-object v14, v1, Lawk;->g:Landroid/graphics/Matrix;

    .line 175
    .line 176
    iget-object v15, v1, Lawk;->h:Lapp;

    .line 177
    .line 178
    new-instance v7, Lawk;

    .line 179
    .line 180
    invoke-direct/range {v7 .. v15}, Lawk;-><init>(Ljava/lang/Object;Laty;ILandroid/util/Size;Landroid/graphics/Rect;ILandroid/graphics/Matrix;Lapp;)V

    .line 181
    .line 182
    .line 183
    move-object v0, v7

    .line 184
    goto :goto_0

    .line 185
    :catch_0
    move-exception v0

    .line 186
    new-instance v1, Lamf;

    .line 187
    .line 188
    const-string v2, "Failed to decode JPEG."

    .line 189
    .line 190
    invoke-direct {v1, v5, v2, v0}, Lamf;-><init>(ILjava/lang/String;Ljava/lang/Throwable;)V

    .line 191
    .line 192
    .line 193
    throw v1

    .line 194
    :cond_1
    :goto_0
    invoke-static/range {p2 .. p2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 195
    .line 196
    .line 197
    move-result-object v1

    .line 198
    check-cast v1, Lamb;

    .line 199
    .line 200
    new-instance v2, Laoo;

    .line 201
    .line 202
    check-cast v0, Lawk;

    .line 203
    .line 204
    invoke-direct {v2, v0, v1}, Laoo;-><init>(Lawk;Lamb;)V

    .line 205
    .line 206
    .line 207
    iget-object v0, v2, Laoo;->a:Lawk;

    .line 208
    .line 209
    invoke-static {}, Laki;->o()Ljava/io/File;

    .line 210
    .line 211
    .line 212
    move-result-object v1

    .line 213
    iget-object v2, v0, Lawk;->a:Ljava/lang/Object;

    .line 214
    .line 215
    check-cast v2, [B

    .line 216
    .line 217
    :try_start_1
    new-instance v3, Ljava/io/FileOutputStream;

    .line 218
    .line 219
    invoke-direct {v3, v1}, Ljava/io/FileOutputStream;-><init>(Ljava/io/File;)V
    :try_end_1
    .catch Ljava/io/IOException; {:try_start_1 .. :try_end_1} :catch_2

    .line 220
    .line 221
    .line 222
    :try_start_2
    const-class v7, Landroidx/camera/core/internal/compat/quirk/LargeJpegImageQuirk;

    .line 223
    .line 224
    invoke-static {v7}, Lavv;->a(Ljava/lang/Class;)Lase;

    .line 225
    .line 226
    .line 227
    move-result-object v7

    .line 228
    check-cast v7, Landroidx/camera/core/internal/compat/quirk/LargeJpegImageQuirk;

    .line 229
    .line 230
    if-eqz v7, :cond_6

    .line 231
    .line 232
    const-string v7, "Samsung"

    .line 233
    .line 234
    sget-object v8, Landroid/os/Build;->BRAND:Ljava/lang/String;

    .line 235
    .line 236
    invoke-virtual {v7, v8}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z

    .line 237
    .line 238
    .line 239
    move-result v7

    .line 240
    if-eqz v7, :cond_2

    .line 241
    .line 242
    sget-object v7, Landroidx/camera/core/internal/compat/quirk/LargeJpegImageQuirk;->a:Ljava/util/Set;

    .line 243
    .line 244
    sget-object v8, Landroid/os/Build;->MODEL:Ljava/lang/String;

    .line 245
    .line 246
    sget-object v9, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 247
    .line 248
    invoke-virtual {v8, v9}, Ljava/lang/String;->toUpperCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 249
    .line 250
    .line 251
    move-result-object v8

    .line 252
    invoke-interface {v7, v8}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 253
    .line 254
    .line 255
    move-result v7

    .line 256
    if-nez v7, :cond_3

    .line 257
    .line 258
    :cond_2
    invoke-static {}, Landroidx/camera/core/internal/compat/quirk/LargeJpegImageQuirk;->a()Z

    .line 259
    .line 260
    .line 261
    move-result v7

    .line 262
    if-nez v7, :cond_3

    .line 263
    .line 264
    array-length v7, v2

    .line 265
    const v8, 0x989680

    .line 266
    .line 267
    .line 268
    if-le v7, v8, :cond_6

    .line 269
    .line 270
    :cond_3
    invoke-static {v2, v6}, Laus;->D([BI)I

    .line 271
    .line 272
    .line 273
    move-result v7

    .line 274
    :goto_1
    const/4 v8, -0x1

    .line 275
    if-eq v7, v8, :cond_4

    .line 276
    .line 277
    array-length v9, v2

    .line 278
    add-int/lit8 v10, v7, 0x2

    .line 279
    .line 280
    if-gt v10, v9, :cond_5

    .line 281
    .line 282
    aget-byte v9, v2, v7

    .line 283
    .line 284
    if-ne v9, v8, :cond_5

    .line 285
    .line 286
    add-int/lit8 v9, v7, 0x1

    .line 287
    .line 288
    aget-byte v9, v2, v9

    .line 289
    .line 290
    const/16 v10, -0x28

    .line 291
    .line 292
    if-ne v9, v10, :cond_5

    .line 293
    .line 294
    invoke-static {v2, v7}, Laus;->D([BI)I

    .line 295
    .line 296
    .line 297
    move-result v7

    .line 298
    if-eq v7, v8, :cond_4

    .line 299
    .line 300
    goto :goto_1

    .line 301
    :cond_4
    move v7, v8

    .line 302
    :cond_5
    if-ne v7, v8, :cond_7

    .line 303
    .line 304
    array-length v7, v2

    .line 305
    goto :goto_2

    .line 306
    :cond_6
    array-length v7, v2

    .line 307
    :cond_7
    :goto_2
    invoke-virtual {v3, v2, v6, v7}, Ljava/io/FileOutputStream;->write([BII)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 308
    .line 309
    .line 310
    :try_start_3
    invoke-virtual {v3}, Ljava/io/FileOutputStream;->close()V
    :try_end_3
    .catch Ljava/io/IOException; {:try_start_3 .. :try_end_3} :catch_2

    .line 311
    .line 312
    .line 313
    iget-object v2, v0, Lawk;->b:Laty;

    .line 314
    .line 315
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 316
    .line 317
    .line 318
    move-result-object v2

    .line 319
    check-cast v2, Laty;

    .line 320
    .line 321
    iget v0, v0, Lawk;->f:I

    .line 322
    .line 323
    :try_start_4
    sget-object v3, Laty;->a:Ljava/lang/String;

    .line 324
    .line 325
    invoke-virtual {v1}, Ljava/io/File;->toString()Ljava/lang/String;

    .line 326
    .line 327
    .line 328
    move-result-object v1

    .line 329
    new-instance v3, Laty;

    .line 330
    .line 331
    new-instance v7, Lbyp;

    .line 332
    .line 333
    invoke-direct {v7, v1}, Lbyp;-><init>(Ljava/lang/String;)V

    .line 334
    .line 335
    .line 336
    invoke-direct {v3, v7}, Laty;-><init>(Lbyp;)V

    .line 337
    .line 338
    .line 339
    new-instance v1, Ljava/util/ArrayList;

    .line 340
    .line 341
    sget-object v7, Laty;->b:Ljava/util/List;

    .line 342
    .line 343
    invoke-direct {v1, v7}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 344
    .line 345
    .line 346
    sget-object v7, Laty;->c:Ljava/util/List;

    .line 347
    .line 348
    invoke-interface {v1, v7}, Ljava/util/List;->removeAll(Ljava/util/Collection;)Z

    .line 349
    .line 350
    .line 351
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 352
    .line 353
    .line 354
    move-result v7

    .line 355
    move v8, v6

    .line 356
    :goto_3
    if-ge v8, v7, :cond_9

    .line 357
    .line 358
    invoke-interface {v1, v8}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 359
    .line 360
    .line 361
    move-result-object v9

    .line 362
    check-cast v9, Ljava/lang/String;

    .line 363
    .line 364
    iget-object v10, v2, Laty;->d:Lbyp;

    .line 365
    .line 366
    invoke-virtual {v10, v9}, Lbyp;->d(Ljava/lang/String;)Ljava/lang/String;

    .line 367
    .line 368
    .line 369
    move-result-object v10

    .line 370
    iget-object v11, v3, Laty;->d:Lbyp;

    .line 371
    .line 372
    invoke-virtual {v11, v9}, Lbyp;->d(Ljava/lang/String;)Ljava/lang/String;

    .line 373
    .line 374
    .line 375
    move-result-object v12

    .line 376
    if-eqz v10, :cond_8

    .line 377
    .line 378
    invoke-static {v10, v12}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 379
    .line 380
    .line 381
    move-result v12

    .line 382
    if-nez v12, :cond_8

    .line 383
    .line 384
    invoke-virtual {v11, v9, v10}, Lbyp;->e(Ljava/lang/String;Ljava/lang/String;)V

    .line 385
    .line 386
    .line 387
    :cond_8
    add-int/lit8 v8, v8, 0x1

    .line 388
    .line 389
    goto :goto_3

    .line 390
    :cond_9
    invoke-virtual {v3}, Laty;->b()I

    .line 391
    .line 392
    .line 393
    move-result v1

    .line 394
    if-nez v1, :cond_d

    .line 395
    .line 396
    if-eqz v0, :cond_d

    .line 397
    .line 398
    const-string v1, "0"

    .line 399
    .line 400
    rem-int/lit8 v2, v0, 0x5a
    :try_end_4
    .catch Ljava/io/IOException; {:try_start_4 .. :try_end_4} :catch_1

    .line 401
    .line 402
    const-string v7, "Orientation"

    .line 403
    .line 404
    if-nez v2, :cond_c

    .line 405
    .line 406
    :try_start_5
    rem-int/lit16 v0, v0, 0x168

    .line 407
    .line 408
    invoke-virtual {v3}, Laty;->a()I

    .line 409
    .line 410
    .line 411
    move-result v1

    .line 412
    :goto_4
    const/16 v2, 0x8

    .line 413
    .line 414
    const/4 v6, 0x4

    .line 415
    const/4 v8, 0x7

    .line 416
    const/4 v9, 0x5

    .line 417
    const/4 v10, 0x6

    .line 418
    const/4 v11, 0x2

    .line 419
    if-gez v0, :cond_a

    .line 420
    .line 421
    add-int/lit8 v0, v0, 0x5a

    .line 422
    .line 423
    packed-switch v1, :pswitch_data_0

    .line 424
    .line 425
    .line 426
    move v1, v2

    .line 427
    goto :goto_5

    .line 428
    :pswitch_0
    move v1, v11

    .line 429
    goto :goto_5

    .line 430
    :pswitch_1
    move v1, v5

    .line 431
    goto :goto_5

    .line 432
    :pswitch_2
    move v1, v6

    .line 433
    goto :goto_5

    .line 434
    :pswitch_3
    move v1, v8

    .line 435
    goto :goto_5

    .line 436
    :pswitch_4
    move v1, v10

    .line 437
    goto :goto_5

    .line 438
    :pswitch_5
    move v1, v9

    .line 439
    :goto_5
    goto :goto_4

    .line 440
    :cond_a
    :goto_6
    if-lez v0, :cond_b

    .line 441
    .line 442
    add-int/lit8 v0, v0, -0x5a

    .line 443
    .line 444
    packed-switch v1, :pswitch_data_1

    .line 445
    .line 446
    .line 447
    move v1, v10

    .line 448
    goto :goto_7

    .line 449
    :pswitch_6
    move v1, v5

    .line 450
    goto :goto_7

    .line 451
    :pswitch_7
    move v1, v6

    .line 452
    goto :goto_7

    .line 453
    :pswitch_8
    const/4 v1, 0x3

    .line 454
    goto :goto_7

    .line 455
    :pswitch_9
    move v1, v11

    .line 456
    goto :goto_7

    .line 457
    :pswitch_a
    move v1, v9

    .line 458
    goto :goto_7

    .line 459
    :pswitch_b
    move v1, v2

    .line 460
    goto :goto_7

    .line 461
    :pswitch_c
    move v1, v8

    .line 462
    :goto_7
    goto :goto_6

    .line 463
    :cond_b
    iget-object v0, v3, Laty;->d:Lbyp;

    .line 464
    .line 465
    invoke-static {v1}, Ljava/lang/String;->valueOf(I)Ljava/lang/String;

    .line 466
    .line 467
    .line 468
    move-result-object v1

    .line 469
    invoke-virtual {v0, v7, v1}, Lbyp;->e(Ljava/lang/String;Ljava/lang/String;)V

    .line 470
    .line 471
    .line 472
    goto :goto_8

    .line 473
    :cond_c
    sget-object v2, Laty;->a:Ljava/lang/String;

    .line 474
    .line 475
    sget-object v8, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 476
    .line 477
    const-string v9, "Can only rotate in right angles (eg. 0, 90, 180, 270). %d is unsupported."

    .line 478
    .line 479
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 480
    .line 481
    .line 482
    move-result-object v0

    .line 483
    new-array v10, v5, [Ljava/lang/Object;

    .line 484
    .line 485
    aput-object v0, v10, v6

    .line 486
    .line 487
    invoke-static {v8, v9, v10}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 488
    .line 489
    .line 490
    move-result-object v0

    .line 491
    invoke-static {v2, v0}, Lamq;->d(Ljava/lang/String;Ljava/lang/String;)V

    .line 492
    .line 493
    .line 494
    iget-object v0, v3, Laty;->d:Lbyp;

    .line 495
    .line 496
    invoke-virtual {v0, v7, v1}, Lbyp;->e(Ljava/lang/String;Ljava/lang/String;)V

    .line 497
    .line 498
    .line 499
    :cond_d
    :goto_8
    throw v4
    :try_end_5
    .catch Ljava/io/IOException; {:try_start_5 .. :try_end_5} :catch_1

    .line 500
    :catch_1
    move-exception v0

    .line 501
    new-instance v1, Lamf;

    .line 502
    .line 503
    const-string v2, "Failed to update Exif data"

    .line 504
    .line 505
    invoke-direct {v1, v5, v2, v0}, Lamf;-><init>(ILjava/lang/String;Ljava/lang/Throwable;)V

    .line 506
    .line 507
    .line 508
    throw v1

    .line 509
    :catchall_0
    move-exception v0

    .line 510
    move-object v1, v0

    .line 511
    :try_start_6
    invoke-virtual {v3}, Ljava/io/FileOutputStream;->close()V
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_1

    .line 512
    .line 513
    .line 514
    goto :goto_9

    .line 515
    :catchall_1
    move-exception v0

    .line 516
    :try_start_7
    invoke-virtual {v1, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 517
    .line 518
    .line 519
    :goto_9
    throw v1
    :try_end_7
    .catch Ljava/io/IOException; {:try_start_7 .. :try_end_7} :catch_2

    .line 520
    :catch_2
    move-exception v0

    .line 521
    new-instance v1, Lamf;

    .line 522
    .line 523
    const-string v2, "Failed to write to temp file"

    .line 524
    .line 525
    invoke-direct {v1, v5, v2, v0}, Lamf;-><init>(ILjava/lang/String;Ljava/lang/Throwable;)V

    .line 526
    .line 527
    .line 528
    throw v1

    .line 529
    :pswitch_data_0
    .packed-switch 0x2
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
        :pswitch_4
    .end packed-switch

    .line 530
    .line 531
    .line 532
    .line 533
    .line 534
    .line 535
    .line 536
    .line 537
    .line 538
    .line 539
    .line 540
    .line 541
    .line 542
    .line 543
    .line 544
    .line 545
    .line 546
    .line 547
    :pswitch_data_1
    .packed-switch 0x2
        :pswitch_c
        :pswitch_b
        :pswitch_a
        :pswitch_9
        :pswitch_8
        :pswitch_7
        :pswitch_6
    .end packed-switch
.end method

.method private final e(Lawk;Lamb;)V
    .locals 6

    .line 1
    iget-object v0, p0, Laov;->b:Laok;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/4 v2, 0x0

    .line 5
    if-nez v0, :cond_1

    .line 6
    .line 7
    iget-object v0, p0, Laov;->h:Landroid/hardware/camera2/CameraCharacteristics;

    .line 8
    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    new-instance v3, Laok;

    .line 12
    .line 13
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    check-cast v0, Landroid/hardware/camera2/CameraCharacteristics;

    .line 18
    .line 19
    invoke-direct {v3, v0}, Laok;-><init>(Landroid/hardware/camera2/CameraCharacteristics;)V

    .line 20
    .line 21
    .line 22
    iput-object v3, p0, Laov;->b:Laok;

    .line 23
    .line 24
    goto :goto_0

    .line 25
    :cond_0
    new-instance p0, Lamf;

    .line 26
    .line 27
    const-string p1, "CameraCharacteristics is null, DngCreator cannot be created"

    .line 28
    .line 29
    invoke-direct {p0, v2, p1, v1}, Lamf;-><init>(ILjava/lang/String;Ljava/lang/Throwable;)V

    .line 30
    .line 31
    .line 32
    throw p0

    .line 33
    :cond_1
    :goto_0
    iget-object v0, p1, Lawk;->h:Lapp;

    .line 34
    .line 35
    invoke-interface {v0}, Lapp;->b()Landroid/hardware/camera2/CaptureResult;

    .line 36
    .line 37
    .line 38
    move-result-object v0

    .line 39
    if-eqz v0, :cond_6

    .line 40
    .line 41
    iget-object p0, p0, Laov;->b:Laok;

    .line 42
    .line 43
    iget-object v3, p1, Lawk;->a:Ljava/lang/Object;

    .line 44
    .line 45
    iget p1, p1, Lawk;->f:I

    .line 46
    .line 47
    check-cast v3, Lamm;

    .line 48
    .line 49
    invoke-static {p2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 50
    .line 51
    .line 52
    move-result-object p2

    .line 53
    check-cast p2, Lamb;

    .line 54
    .line 55
    new-instance v4, Laoj;

    .line 56
    .line 57
    invoke-direct {v4, v3, v0, p1, p2}, Laoj;-><init>(Lamm;Landroid/hardware/camera2/CaptureResult;ILamb;)V

    .line 58
    .line 59
    .line 60
    iget-object p1, v4, Laoj;->a:Lamm;

    .line 61
    .line 62
    iget p2, v4, Laoj;->c:I

    .line 63
    .line 64
    iget-object v0, v4, Laoj;->b:Landroid/hardware/camera2/CaptureResult;

    .line 65
    .line 66
    invoke-static {}, Laki;->o()Ljava/io/File;

    .line 67
    .line 68
    .line 69
    move-result-object v3

    .line 70
    const/4 v4, 0x1

    .line 71
    :try_start_0
    iget-object p0, p0, Laok;->a:Loo;

    .line 72
    .line 73
    invoke-interface {p0, v0}, Loo;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 74
    .line 75
    .line 76
    move-result-object p0
    :try_end_0
    .catch Ljava/lang/IllegalArgumentException; {:try_start_0 .. :try_end_0} :catch_3
    .catch Ljava/lang/IllegalStateException; {:try_start_0 .. :try_end_0} :catch_2
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_1
    .catchall {:try_start_0 .. :try_end_0} :catchall_5

    .line 77
    :try_start_1
    new-instance v0, Ljava/io/FileOutputStream;

    .line 78
    .line 79
    invoke-direct {v0, v3}, Ljava/io/FileOutputStream;-><init>(Ljava/io/File;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_3

    .line 80
    .line 81
    .line 82
    if-eqz p2, :cond_4

    .line 83
    .line 84
    const/16 v5, 0x5a

    .line 85
    .line 86
    if-eq p2, v5, :cond_3

    .line 87
    .line 88
    const/16 v5, 0xb4

    .line 89
    .line 90
    if-eq p2, v5, :cond_2

    .line 91
    .line 92
    const/16 v5, 0x10e

    .line 93
    .line 94
    if-ne p2, v5, :cond_5

    .line 95
    .line 96
    const/16 v2, 0x8

    .line 97
    .line 98
    goto :goto_1

    .line 99
    :cond_2
    const/4 v2, 0x3

    .line 100
    goto :goto_1

    .line 101
    :cond_3
    const/4 v2, 0x6

    .line 102
    goto :goto_1

    .line 103
    :cond_4
    move v2, v4

    .line 104
    :cond_5
    :goto_1
    :try_start_2
    move-object p2, p0

    .line 105
    check-cast p2, Landroid/hardware/camera2/DngCreator;

    .line 106
    .line 107
    invoke-virtual {p2, v2}, Landroid/hardware/camera2/DngCreator;->setOrientation(I)Landroid/hardware/camera2/DngCreator;

    .line 108
    .line 109
    .line 110
    invoke-interface {p1}, Lamm;->d()Landroid/media/Image;

    .line 111
    .line 112
    .line 113
    move-result-object p2

    .line 114
    move-object v2, p0

    .line 115
    check-cast v2, Landroid/hardware/camera2/DngCreator;

    .line 116
    .line 117
    invoke-virtual {v2, v0, p2}, Landroid/hardware/camera2/DngCreator;->writeImage(Ljava/io/OutputStream;Landroid/media/Image;)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 118
    .line 119
    .line 120
    :try_start_3
    invoke-virtual {v0}, Ljava/io/FileOutputStream;->close()V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_3

    .line 121
    .line 122
    .line 123
    :try_start_4
    check-cast p0, Landroid/hardware/camera2/DngCreator;

    .line 124
    .line 125
    invoke-virtual {p0}, Landroid/hardware/camera2/DngCreator;->close()V
    :try_end_4
    .catch Ljava/lang/IllegalArgumentException; {:try_start_4 .. :try_end_4} :catch_3
    .catch Ljava/lang/IllegalStateException; {:try_start_4 .. :try_end_4} :catch_2
    .catch Ljava/io/IOException; {:try_start_4 .. :try_end_4} :catch_1
    .catchall {:try_start_4 .. :try_end_4} :catchall_5

    .line 126
    .line 127
    .line 128
    invoke-interface {p1}, Lamm;->close()V

    .line 129
    .line 130
    .line 131
    :try_start_5
    throw v1
    :try_end_5
    .catch Ljava/io/IOException; {:try_start_5 .. :try_end_5} :catch_0
    .catchall {:try_start_5 .. :try_end_5} :catchall_0

    .line 132
    :catch_0
    move-exception p0

    .line 133
    :try_start_6
    new-instance p1, Lamf;

    .line 134
    .line 135
    const-string p2, "Failed to write to OutputStream."

    .line 136
    .line 137
    invoke-direct {p1, v4, p2, p0}, Lamf;-><init>(ILjava/lang/String;Ljava/lang/Throwable;)V

    .line 138
    .line 139
    .line 140
    throw p1
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_0

    .line 141
    :catchall_0
    move-exception p0

    .line 142
    invoke-virtual {v3}, Ljava/io/File;->delete()Z

    .line 143
    .line 144
    .line 145
    throw p0

    .line 146
    :catchall_1
    move-exception p2

    .line 147
    :try_start_7
    invoke-virtual {v0}, Ljava/io/FileOutputStream;->close()V
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_2

    .line 148
    .line 149
    .line 150
    goto :goto_2

    .line 151
    :catchall_2
    move-exception v0

    .line 152
    :try_start_8
    invoke-virtual {p2, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 153
    .line 154
    .line 155
    :goto_2
    throw p2
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_3

    .line 156
    :catchall_3
    move-exception p2

    .line 157
    :try_start_9
    check-cast p0, Landroid/hardware/camera2/DngCreator;

    .line 158
    .line 159
    invoke-virtual {p0}, Landroid/hardware/camera2/DngCreator;->close()V
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_4

    .line 160
    .line 161
    .line 162
    goto :goto_3

    .line 163
    :catchall_4
    move-exception p0

    .line 164
    :try_start_a
    invoke-virtual {p2, p0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 165
    .line 166
    .line 167
    :goto_3
    throw p2
    :try_end_a
    .catch Ljava/lang/IllegalArgumentException; {:try_start_a .. :try_end_a} :catch_3
    .catch Ljava/lang/IllegalStateException; {:try_start_a .. :try_end_a} :catch_2
    .catch Ljava/io/IOException; {:try_start_a .. :try_end_a} :catch_1
    .catchall {:try_start_a .. :try_end_a} :catchall_5

    .line 168
    :catch_1
    move-exception p0

    .line 169
    :try_start_b
    new-instance p2, Lamf;

    .line 170
    .line 171
    const-string v0, "Failed to write to temp file"

    .line 172
    .line 173
    invoke-direct {p2, v4, v0, p0}, Lamf;-><init>(ILjava/lang/String;Ljava/lang/Throwable;)V

    .line 174
    .line 175
    .line 176
    throw p2

    .line 177
    :catch_2
    move-exception p0

    .line 178
    new-instance p2, Lamf;

    .line 179
    .line 180
    const-string v0, "Not enough metadata information has been set to write a well-formatted DNG file"

    .line 181
    .line 182
    invoke-direct {p2, v4, v0, p0}, Lamf;-><init>(ILjava/lang/String;Ljava/lang/Throwable;)V

    .line 183
    .line 184
    .line 185
    throw p2

    .line 186
    :catch_3
    move-exception p0

    .line 187
    new-instance p2, Lamf;

    .line 188
    .line 189
    const-string v0, "Image with an unsupported format was used"

    .line 190
    .line 191
    invoke-direct {p2, v4, v0, p0}, Lamf;-><init>(ILjava/lang/String;Ljava/lang/Throwable;)V

    .line 192
    .line 193
    .line 194
    throw p2
    :try_end_b
    .catchall {:try_start_b .. :try_end_b} :catchall_5

    .line 195
    :catchall_5
    move-exception p0

    .line 196
    invoke-interface {p1}, Lamm;->close()V

    .line 197
    .line 198
    .line 199
    throw p0

    .line 200
    :cond_6
    iget-object p0, p1, Lawk;->a:Ljava/lang/Object;

    .line 201
    .line 202
    check-cast p0, Lamm;

    .line 203
    .line 204
    invoke-interface {p0}, Lamm;->close()V

    .line 205
    .line 206
    .line 207
    new-instance p0, Lamf;

    .line 208
    .line 209
    const-string p1, "CameraCaptureResult is null, DngCreator cannot be created"

    .line 210
    .line 211
    invoke-direct {p0, v2, p1, v1}, Lamf;-><init>(ILjava/lang/String;Ljava/lang/Throwable;)V

    .line 212
    .line 213
    .line 214
    throw p0
.end method


# virtual methods
.method public final synthetic a(Laou;)V
    .locals 14

    .line 1
    iget-object v1, p1, Laou;->a:Laow;

    .line 2
    .line 3
    const/4 v2, 0x0

    .line 4
    :try_start_0
    iget-object v0, v1, Laow;->b:Lamb;
    :try_end_0
    .catch Lamf; {:try_start_0 .. :try_end_0} :catch_2
    .catch Ljava/lang/OutOfMemoryError; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0

    .line 5
    .line 6
    const/4 v3, 0x3

    .line 7
    const-string v4, "ProcessingNode"

    .line 8
    .line 9
    const/4 v5, 0x0

    .line 10
    const/4 v6, 0x1

    .line 11
    if-nez v0, :cond_6

    .line 12
    .line 13
    :try_start_1
    iget-object v7, v1, Laow;->c:Lamb;

    .line 14
    .line 15
    if-nez v7, :cond_6

    .line 16
    .line 17
    invoke-static {v4, v3}, Lamq;->f(Ljava/lang/String;I)Z

    .line 18
    .line 19
    .line 20
    iget-object v0, p0, Laov;->d:Lawj;

    .line 21
    .line 22
    invoke-interface {v0, p1}, Lawj;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 23
    .line 24
    .line 25
    move-result-object v0

    .line 26
    iget-object v3, p0, Laov;->c:Laot;

    .line 27
    .line 28
    iget-object v3, v3, Laot;->d:Ljava/util/List;

    .line 29
    .line 30
    invoke-interface {v3}, Ljava/util/List;->isEmpty()Z

    .line 31
    .line 32
    .line 33
    move-result v4

    .line 34
    xor-int/2addr v4, v6

    .line 35
    invoke-static {v4}, Lbou;->g(Z)V

    .line 36
    .line 37
    .line 38
    invoke-interface {v3, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 39
    .line 40
    .line 41
    move-result-object v4

    .line 42
    check-cast v4, Ljava/lang/Integer;

    .line 43
    .line 44
    invoke-virtual {v4}, Ljava/lang/Integer;->intValue()I

    .line 45
    .line 46
    .line 47
    move-result v4

    .line 48
    move-object v7, v0

    .line 49
    check-cast v7, Lawk;

    .line 50
    .line 51
    iget v7, v7, Lawk;->c:I

    .line 52
    .line 53
    const/16 v8, 0x23

    .line 54
    .line 55
    if-eq v7, v8, :cond_0

    .line 56
    .line 57
    iget-boolean v7, p0, Laov;->f:Z

    .line 58
    .line 59
    if-eqz v7, :cond_4

    .line 60
    .line 61
    :cond_0
    const/16 v7, 0x100

    .line 62
    .line 63
    if-ne v4, v7, :cond_4

    .line 64
    .line 65
    iget-object p0, p0, Laov;->e:Lawj;

    .line 66
    .line 67
    iget v4, v1, Laow;->f:I

    .line 68
    .line 69
    new-instance v8, Laol;

    .line 70
    .line 71
    check-cast v0, Lawk;

    .line 72
    .line 73
    invoke-direct {v8, v0, v4}, Laol;-><init>(Lawk;I)V

    .line 74
    .line 75
    .line 76
    invoke-interface {p0, v8}, Lawj;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 77
    .line 78
    .line 79
    move-result-object p0

    .line 80
    new-instance v0, Lane;

    .line 81
    .line 82
    move-object v4, p0

    .line 83
    check-cast v4, Lawk;

    .line 84
    .line 85
    iget-object v4, v4, Lawk;->d:Landroid/util/Size;

    .line 86
    .line 87
    invoke-virtual {v4}, Landroid/util/Size;->getWidth()I

    .line 88
    .line 89
    .line 90
    move-result v8

    .line 91
    invoke-virtual {v4}, Landroid/util/Size;->getHeight()I

    .line 92
    .line 93
    .line 94
    move-result v9

    .line 95
    const/4 v11, 0x2

    .line 96
    const-wide/16 v12, 0x0

    .line 97
    .line 98
    const/16 v10, 0x100

    .line 99
    .line 100
    invoke-static/range {v8 .. v13}, Laki;->p(IIIIJ)Lars;

    .line 101
    .line 102
    .line 103
    move-result-object v4

    .line 104
    invoke-direct {v0, v4}, Lane;-><init>(Lars;)V

    .line 105
    .line 106
    .line 107
    move-object v4, p0

    .line 108
    check-cast v4, Lawk;

    .line 109
    .line 110
    iget-object v4, v4, Lawk;->a:Ljava/lang/Object;

    .line 111
    .line 112
    check-cast v4, [B

    .line 113
    .line 114
    sget v8, Landroidx/camera/core/ImageProcessingUtil;->a:I

    .line 115
    .line 116
    invoke-interface {v0}, Lars;->b()I

    .line 117
    .line 118
    .line 119
    move-result v8

    .line 120
    if-ne v8, v7, :cond_1

    .line 121
    .line 122
    move v7, v6

    .line 123
    goto :goto_0

    .line 124
    :cond_1
    move v7, v2

    .line 125
    :goto_0
    invoke-static {v7}, Lbou;->g(Z)V

    .line 126
    .line 127
    .line 128
    invoke-interface {v0}, Lars;->e()Landroid/view/Surface;

    .line 129
    .line 130
    .line 131
    move-result-object v7

    .line 132
    invoke-static {v7}, Lbou;->m(Ljava/lang/Object;)V

    .line 133
    .line 134
    .line 135
    invoke-static {v4, v7}, Landroidx/camera/core/ImageProcessingUtil;->nativeWriteJpegToSurface([BLandroid/view/Surface;)I

    .line 136
    .line 137
    .line 138
    move-result v4
    :try_end_1
    .catch Lamf; {:try_start_1 .. :try_end_1} :catch_2
    .catch Ljava/lang/OutOfMemoryError; {:try_start_1 .. :try_end_1} :catch_1
    .catch Ljava/lang/RuntimeException; {:try_start_1 .. :try_end_1} :catch_0

    .line 139
    const-string v7, "ImageProcessingUtil"

    .line 140
    .line 141
    if-eqz v4, :cond_2

    .line 142
    .line 143
    :try_start_2
    const-string v4, "Failed to enqueue JPEG image."

    .line 144
    .line 145
    invoke-static {v7, v4}, Lamq;->a(Ljava/lang/String;Ljava/lang/String;)V

    .line 146
    .line 147
    .line 148
    move-object v4, v5

    .line 149
    goto :goto_1

    .line 150
    :cond_2
    invoke-interface {v0}, Lars;->f()Lamm;

    .line 151
    .line 152
    .line 153
    move-result-object v4

    .line 154
    if-nez v4, :cond_3

    .line 155
    .line 156
    const-string v8, "Failed to get acquire JPEG image."

    .line 157
    .line 158
    invoke-static {v7, v8}, Lamq;->a(Ljava/lang/String;Ljava/lang/String;)V

    .line 159
    .line 160
    .line 161
    :cond_3
    :goto_1
    invoke-virtual {v0}, Lane;->k()V

    .line 162
    .line 163
    .line 164
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 165
    .line 166
    .line 167
    move-result-object v0

    .line 168
    move-object v7, v0

    .line 169
    check-cast v7, Lamm;

    .line 170
    .line 171
    move-object v0, p0

    .line 172
    check-cast v0, Lawk;

    .line 173
    .line 174
    iget-object v0, v0, Lawk;->b:Laty;

    .line 175
    .line 176
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 177
    .line 178
    .line 179
    move-result-object v0

    .line 180
    move-object v8, v0

    .line 181
    check-cast v8, Laty;

    .line 182
    .line 183
    move-object v0, p0

    .line 184
    check-cast v0, Lawk;

    .line 185
    .line 186
    iget-object v9, v0, Lawk;->e:Landroid/graphics/Rect;

    .line 187
    .line 188
    move-object v0, p0

    .line 189
    check-cast v0, Lawk;

    .line 190
    .line 191
    iget v10, v0, Lawk;->f:I

    .line 192
    .line 193
    move-object v0, p0

    .line 194
    check-cast v0, Lawk;

    .line 195
    .line 196
    iget-object v11, v0, Lawk;->g:Landroid/graphics/Matrix;

    .line 197
    .line 198
    check-cast p0, Lawk;

    .line 199
    .line 200
    iget-object v12, p0, Lawk;->h:Lapp;

    .line 201
    .line 202
    invoke-static/range {v7 .. v12}, Lawk;->a(Lamm;Laty;Landroid/graphics/Rect;ILandroid/graphics/Matrix;Lapp;)Lawk;

    .line 203
    .line 204
    .line 205
    move-result-object v0

    .line 206
    :cond_4
    move-object p0, v0

    .line 207
    check-cast p0, Lawk;

    .line 208
    .line 209
    iget-object p0, p0, Lawk;->a:Ljava/lang/Object;

    .line 210
    .line 211
    check-cast p0, Lamm;

    .line 212
    .line 213
    invoke-interface {p0}, Lamm;->e()Lamg;

    .line 214
    .line 215
    .line 216
    move-result-object v4

    .line 217
    invoke-interface {v4}, Lamg;->d()Latg;

    .line 218
    .line 219
    .line 220
    move-result-object v8

    .line 221
    invoke-interface {p0}, Lamm;->e()Lamg;

    .line 222
    .line 223
    .line 224
    move-result-object v4

    .line 225
    invoke-interface {v4}, Lamg;->c()J

    .line 226
    .line 227
    .line 228
    move-result-wide v9

    .line 229
    move-object v4, v0

    .line 230
    check-cast v4, Lawk;

    .line 231
    .line 232
    iget v11, v4, Lawk;->f:I

    .line 233
    .line 234
    move-object v4, v0

    .line 235
    check-cast v4, Lawk;

    .line 236
    .line 237
    iget-object v12, v4, Lawk;->g:Landroid/graphics/Matrix;

    .line 238
    .line 239
    invoke-interface {p0}, Lamm;->e()Lamg;

    .line 240
    .line 241
    .line 242
    move-result-object v4

    .line 243
    invoke-interface {v4}, Lamg;->a()I

    .line 244
    .line 245
    .line 246
    move-result v13

    .line 247
    new-instance v7, Lamo;

    .line 248
    .line 249
    invoke-direct/range {v7 .. v13}, Lamo;-><init>(Latg;JILandroid/graphics/Matrix;I)V

    .line 250
    .line 251
    .line 252
    new-instance v4, Lang;

    .line 253
    .line 254
    move-object v8, v0

    .line 255
    check-cast v8, Lawk;

    .line 256
    .line 257
    iget-object v8, v8, Lawk;->d:Landroid/util/Size;

    .line 258
    .line 259
    invoke-direct {v4, p0, v8, v7}, Lang;-><init>(Lamm;Landroid/util/Size;Lamg;)V

    .line 260
    .line 261
    .line 262
    check-cast v0, Lawk;

    .line 263
    .line 264
    iget-object p0, v0, Lawk;->e:Landroid/graphics/Rect;

    .line 265
    .line 266
    invoke-interface {v4, p0}, Lamm;->g(Landroid/graphics/Rect;)V

    .line 267
    .line 268
    .line 269
    invoke-interface {v3}, Ljava/util/List;->size()I

    .line 270
    .line 271
    .line 272
    move-result p0

    .line 273
    if-gt p0, v6, :cond_5

    .line 274
    .line 275
    invoke-static {}, Laus;->a()Ljava/util/concurrent/ScheduledExecutorService;

    .line 276
    .line 277
    .line 278
    move-result-object p0

    .line 279
    new-instance v0, Lvq;

    .line 280
    .line 281
    const/16 v3, 0x11

    .line 282
    .line 283
    invoke-direct {v0, v1, v4, v3}, Lvq;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 284
    .line 285
    .line 286
    invoke-interface {p0, v0}, Ljava/util/concurrent/ScheduledExecutorService;->execute(Ljava/lang/Runnable;)V

    .line 287
    .line 288
    .line 289
    return-void

    .line 290
    :cond_5
    throw v5

    .line 291
    :cond_6
    invoke-static {v4, v3}, Lamq;->f(Ljava/lang/String;I)Z

    .line 292
    .line 293
    .line 294
    iget-object v3, p0, Laov;->c:Laot;

    .line 295
    .line 296
    iget-object v3, v3, Laot;->d:Ljava/util/List;

    .line 297
    .line 298
    invoke-interface {v3}, Ljava/util/List;->isEmpty()Z

    .line 299
    .line 300
    .line 301
    move-result v4

    .line 302
    xor-int/2addr v4, v6

    .line 303
    invoke-static {v4}, Lbou;->g(Z)V

    .line 304
    .line 305
    .line 306
    invoke-interface {v3, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 307
    .line 308
    .line 309
    move-result-object v4

    .line 310
    check-cast v4, Ljava/lang/Integer;

    .line 311
    .line 312
    invoke-virtual {v4}, Ljava/lang/Integer;->intValue()I

    .line 313
    .line 314
    .line 315
    move-result v7

    .line 316
    invoke-static {v7}, Laus;->B(I)Z

    .line 317
    .line 318
    .line 319
    move-result v8

    .line 320
    if-nez v8, :cond_7

    .line 321
    .line 322
    invoke-static {v7}, Laus;->C(I)Z

    .line 323
    .line 324
    .line 325
    move-result v8

    .line 326
    if-nez v8, :cond_7

    .line 327
    .line 328
    move v8, v2

    .line 329
    goto :goto_2

    .line 330
    :cond_7
    move v8, v6

    .line 331
    :goto_2
    const-string v9, "On-disk capture only support JPEG and JPEG/R and RAW output formats. Output format: %s"

    .line 332
    .line 333
    new-array v10, v6, [Ljava/lang/Object;

    .line 334
    .line 335
    aput-object v4, v10, v2

    .line 336
    .line 337
    invoke-static {v9, v10}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 338
    .line 339
    .line 340
    move-result-object v4

    .line 341
    invoke-static {v8, v4}, Lbou;->h(ZLjava/lang/Object;)V

    .line 342
    .line 343
    .line 344
    if-eqz v0, :cond_8

    .line 345
    .line 346
    move v4, v6

    .line 347
    goto :goto_3

    .line 348
    :cond_8
    move v4, v2

    .line 349
    :goto_3
    const-string v8, "OutputFileOptions cannot be empty"

    .line 350
    .line 351
    invoke-static {v4, v8}, Lbou;->h(ZLjava/lang/Object;)V

    .line 352
    .line 353
    .line 354
    iget-object v4, p0, Laov;->d:Lawj;

    .line 355
    .line 356
    invoke-interface {v4, p1}, Lawj;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 357
    .line 358
    .line 359
    move-result-object v4

    .line 360
    invoke-interface {v3}, Ljava/util/List;->size()I

    .line 361
    .line 362
    .line 363
    move-result v3

    .line 364
    const/16 v8, 0x20

    .line 365
    .line 366
    if-le v3, v6, :cond_c

    .line 367
    .line 368
    if-eqz v0, :cond_9

    .line 369
    .line 370
    iget-object v3, v1, Laow;->c:Lamb;

    .line 371
    .line 372
    if-nez v3, :cond_a

    .line 373
    .line 374
    move v6, v2

    .line 375
    goto :goto_4

    .line 376
    :cond_9
    move v6, v2

    .line 377
    move-object v0, v5

    .line 378
    :cond_a
    :goto_4
    const-string v3, "The number of OutputFileOptions for simultaneous capture should be at least two"

    .line 379
    .line 380
    invoke-static {v6, v3}, Lbou;->h(ZLjava/lang/Object;)V

    .line 381
    .line 382
    .line 383
    move-object v3, v4

    .line 384
    check-cast v3, Lawk;

    .line 385
    .line 386
    iget v3, v3, Lawk;->c:I

    .line 387
    .line 388
    if-eq v3, v8, :cond_b

    .line 389
    .line 390
    iget-object v0, v1, Laow;->c:Lamb;

    .line 391
    .line 392
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 393
    .line 394
    .line 395
    move-result-object v0

    .line 396
    check-cast v0, Lamb;

    .line 397
    .line 398
    iget v3, v1, Laow;->f:I

    .line 399
    .line 400
    check-cast v4, Lawk;

    .line 401
    .line 402
    invoke-direct {p0, v4, v0, v3}, Laov;->d(Lawk;Lamb;I)V

    .line 403
    .line 404
    .line 405
    throw v5

    .line 406
    :cond_b
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 407
    .line 408
    .line 409
    move-result-object v0

    .line 410
    check-cast v0, Lamb;

    .line 411
    .line 412
    check-cast v4, Lawk;

    .line 413
    .line 414
    invoke-direct {p0, v4, v0}, Laov;->e(Lawk;Lamb;)V

    .line 415
    .line 416
    .line 417
    throw v5

    .line 418
    :cond_c
    if-eq v7, v8, :cond_d

    .line 419
    .line 420
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 421
    .line 422
    .line 423
    move-result-object v0

    .line 424
    check-cast v0, Lamb;

    .line 425
    .line 426
    iget v3, v1, Laow;->f:I

    .line 427
    .line 428
    check-cast v4, Lawk;

    .line 429
    .line 430
    invoke-direct {p0, v4, v0, v3}, Laov;->d(Lawk;Lamb;I)V

    .line 431
    .line 432
    .line 433
    goto :goto_5

    .line 434
    :cond_d
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 435
    .line 436
    .line 437
    move-result-object v0

    .line 438
    check-cast v0, Lamb;

    .line 439
    .line 440
    check-cast v4, Lawk;

    .line 441
    .line 442
    invoke-direct {p0, v4, v0}, Laov;->e(Lawk;Lamb;)V

    .line 443
    .line 444
    .line 445
    :goto_5
    invoke-static {}, Laus;->a()Ljava/util/concurrent/ScheduledExecutorService;

    .line 446
    .line 447
    .line 448
    move-result-object p0

    .line 449
    new-instance v0, Laos;

    .line 450
    .line 451
    invoke-direct {v0, v1, v2}, Laos;-><init>(Ljava/lang/Object;I)V

    .line 452
    .line 453
    .line 454
    invoke-interface {p0, v0}, Ljava/util/concurrent/ScheduledExecutorService;->execute(Ljava/lang/Runnable;)V
    :try_end_2
    .catch Lamf; {:try_start_2 .. :try_end_2} :catch_2
    .catch Ljava/lang/OutOfMemoryError; {:try_start_2 .. :try_end_2} :catch_1
    .catch Ljava/lang/RuntimeException; {:try_start_2 .. :try_end_2} :catch_0

    .line 455
    .line 456
    .line 457
    goto :goto_6

    .line 458
    :catch_0
    move-exception v0

    .line 459
    move-object p0, v0

    .line 460
    iget-object p1, p1, Laou;->b:Lamm;

    .line 461
    .line 462
    invoke-interface {p1}, Lamm;->close()V

    .line 463
    .line 464
    .line 465
    new-instance p1, Lamf;

    .line 466
    .line 467
    const-string v0, "Processing failed."

    .line 468
    .line 469
    invoke-direct {p1, v2, v0, p0}, Lamf;-><init>(ILjava/lang/String;Ljava/lang/Throwable;)V

    .line 470
    .line 471
    .line 472
    invoke-static {v1, p1}, Laov;->c(Laow;Lamf;)V

    .line 473
    .line 474
    .line 475
    goto :goto_6

    .line 476
    :catch_1
    move-exception v0

    .line 477
    move-object p0, v0

    .line 478
    iget-object p1, p1, Laou;->b:Lamm;

    .line 479
    .line 480
    invoke-interface {p1}, Lamm;->close()V

    .line 481
    .line 482
    .line 483
    new-instance p1, Lamf;

    .line 484
    .line 485
    const-string v0, "Processing failed due to low memory."

    .line 486
    .line 487
    invoke-direct {p1, v2, v0, p0}, Lamf;-><init>(ILjava/lang/String;Ljava/lang/Throwable;)V

    .line 488
    .line 489
    .line 490
    invoke-static {v1, p1}, Laov;->c(Laow;Lamf;)V

    .line 491
    .line 492
    .line 493
    goto :goto_6

    .line 494
    :catch_2
    move-exception v0

    .line 495
    move-object p0, v0

    .line 496
    iget-object p1, p1, Laou;->b:Lamm;

    .line 497
    .line 498
    invoke-interface {p1}, Lamm;->close()V

    .line 499
    .line 500
    .line 501
    invoke-static {v1, p0}, Laov;->c(Laow;Lamf;)V

    .line 502
    .line 503
    .line 504
    :goto_6
    return-void
.end method

.method public final b(Laou;)V
    .locals 6

    .line 1
    iget-object v0, p1, Laou;->a:Laow;

    .line 2
    .line 3
    :try_start_0
    iget-object p0, p0, Laov;->d:Lawj;

    .line 4
    .line 5
    invoke-interface {p0, p1}, Lawj;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    move-object v1, p0

    .line 10
    check-cast v1, Lawk;

    .line 11
    .line 12
    iget v1, v1, Lawk;->c:I

    .line 13
    .line 14
    const/16 v2, 0x23

    .line 15
    .line 16
    const/4 v3, 0x0

    .line 17
    const/4 v4, 0x1

    .line 18
    if-eq v1, v2, :cond_1

    .line 19
    .line 20
    const/16 v2, 0x100

    .line 21
    .line 22
    if-eq v1, v2, :cond_1

    .line 23
    .line 24
    const/16 v2, 0x1005

    .line 25
    .line 26
    if-ne v1, v2, :cond_0

    .line 27
    .line 28
    move v1, v2

    .line 29
    goto :goto_0

    .line 30
    :cond_0
    move v2, v3

    .line 31
    goto :goto_1

    .line 32
    :cond_1
    :goto_0
    move v2, v4

    .line 33
    :goto_1
    const-string v5, "Postview only supports to convert YUV, JPEG and JPEG_R format image to the postview output bitmap. Image format: %s"

    .line 34
    .line 35
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 36
    .line 37
    .line 38
    move-result-object v1

    .line 39
    new-array v4, v4, [Ljava/lang/Object;

    .line 40
    .line 41
    aput-object v1, v4, v3

    .line 42
    .line 43
    invoke-static {v5, v4}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 44
    .line 45
    .line 46
    move-result-object v1

    .line 47
    invoke-static {v2, v1}, Lbou;->h(ZLjava/lang/Object;)V

    .line 48
    .line 49
    .line 50
    check-cast p0, Lawk;

    .line 51
    .line 52
    invoke-static {p0}, Laor;->b(Lawk;)V

    .line 53
    .line 54
    .line 55
    invoke-static {}, Laus;->a()Ljava/util/concurrent/ScheduledExecutorService;

    .line 56
    .line 57
    .line 58
    move-result-object p0

    .line 59
    new-instance v1, Laos;

    .line 60
    .line 61
    const/4 v2, 0x2

    .line 62
    invoke-direct {v1, v0, v2}, Laos;-><init>(Ljava/lang/Object;I)V

    .line 63
    .line 64
    .line 65
    invoke-interface {p0, v1}, Ljava/util/concurrent/ScheduledExecutorService;->execute(Ljava/lang/Runnable;)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/lang/OutOfMemoryError; {:try_start_0 .. :try_end_0} :catch_0

    .line 66
    .line 67
    .line 68
    goto :goto_3

    .line 69
    :catch_0
    move-exception p0

    .line 70
    goto :goto_2

    .line 71
    :catch_1
    move-exception p0

    .line 72
    :goto_2
    iget-object p1, p1, Laou;->b:Lamm;

    .line 73
    .line 74
    invoke-interface {p1}, Lamm;->close()V

    .line 75
    .line 76
    .line 77
    const-string p1, "ProcessingNode"

    .line 78
    .line 79
    const-string v0, "process postview input packet failed."

    .line 80
    .line 81
    invoke-static {p1, v0, p0}, Lamq;->b(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 82
    .line 83
    .line 84
    :goto_3
    return-void
.end method
