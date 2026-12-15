.class public final Ledr;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ldwd;


# static fields
.field public static final a:Ldwa;

.field public static final b:Ldwa;

.field private static final c:Ljava/util/List;


# instance fields
.field private final d:Ledp;

.field private final e:Ldys;


# direct methods
.method static constructor <clinit>()V
    .locals 4

    .line 1
    const-wide/16 v0, -0x1

    .line 2
    .line 3
    invoke-static {v0, v1}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    new-instance v1, Ledm;

    .line 8
    .line 9
    const/4 v2, 0x1

    .line 10
    const/4 v3, 0x0

    .line 11
    invoke-direct {v1, v2, v3}, Ledm;-><init>(I[B)V

    .line 12
    .line 13
    .line 14
    new-instance v2, Ldwa;

    .line 15
    .line 16
    const-string v3, "com.bumptech.glide.load.resource.bitmap.VideoBitmapDecode.TargetFrame"

    .line 17
    .line 18
    invoke-direct {v2, v3, v0, v1}, Ldwa;-><init>(Ljava/lang/String;Ljava/lang/Object;Ldvz;)V

    .line 19
    .line 20
    .line 21
    sput-object v2, Ledr;->a:Ldwa;

    .line 22
    .line 23
    const/4 v0, 0x2

    .line 24
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 25
    .line 26
    .line 27
    move-result-object v0

    .line 28
    new-instance v1, Ledm;

    .line 29
    .line 30
    const/4 v2, 0x0

    .line 31
    invoke-direct {v1, v2}, Ledm;-><init>(I)V

    .line 32
    .line 33
    .line 34
    new-instance v2, Ldwa;

    .line 35
    .line 36
    const-string v3, "com.bumptech.glide.load.resource.bitmap.VideoBitmapDecode.FrameOption"

    .line 37
    .line 38
    invoke-direct {v2, v3, v0, v1}, Ldwa;-><init>(Ljava/lang/String;Ljava/lang/Object;Ldvz;)V

    .line 39
    .line 40
    .line 41
    sput-object v2, Ledr;->b:Ldwa;

    .line 42
    .line 43
    const-string v0, "TP1A"

    .line 44
    .line 45
    const-string v1, "TD1A.220804.031"

    .line 46
    .line 47
    filled-new-array {v0, v1}, [Ljava/lang/String;

    .line 48
    .line 49
    .line 50
    move-result-object v0

    .line 51
    invoke-static {v0}, Ljava/util/Arrays;->asList([Ljava/lang/Object;)Ljava/util/List;

    .line 52
    .line 53
    .line 54
    move-result-object v0

    .line 55
    invoke-static {v0}, Lj$/util/DesugarCollections;->unmodifiableList(Ljava/util/List;)Ljava/util/List;

    .line 56
    .line 57
    .line 58
    move-result-object v0

    .line 59
    sput-object v0, Ledr;->c:Ljava/util/List;

    .line 60
    .line 61
    return-void
.end method

.method public constructor <init>(Ldys;Ledp;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ledr;->e:Ldys;

    .line 5
    .line 6
    iput-object p2, p0, Ledr;->d:Ledp;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;IILdwb;)Ldyk;
    .locals 17

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    move/from16 v2, p2

    .line 6
    .line 7
    move/from16 v3, p3

    .line 8
    .line 9
    move-object/from16 v4, p4

    .line 10
    .line 11
    sget-object v5, Ledr;->a:Ldwa;

    .line 12
    .line 13
    invoke-virtual {v4, v5}, Ldwb;->b(Ldwa;)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object v5

    .line 17
    check-cast v5, Ljava/lang/Long;

    .line 18
    .line 19
    invoke-virtual {v5}, Ljava/lang/Long;->longValue()J

    .line 20
    .line 21
    .line 22
    move-result-wide v5

    .line 23
    const-wide/16 v7, 0x0

    .line 24
    .line 25
    cmp-long v7, v5, v7

    .line 26
    .line 27
    if-gez v7, :cond_0

    .line 28
    .line 29
    const-wide/16 v7, -0x1

    .line 30
    .line 31
    cmp-long v7, v5, v7

    .line 32
    .line 33
    if-eqz v7, :cond_0

    .line 34
    .line 35
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 36
    .line 37
    const-string v1, "Requested frame must be non-negative, or DEFAULT_FRAME, given: "

    .line 38
    .line 39
    invoke-static {v5, v6, v1}, La;->co(JLjava/lang/String;)Ljava/lang/String;

    .line 40
    .line 41
    .line 42
    move-result-object v1

    .line 43
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 44
    .line 45
    .line 46
    throw v0

    .line 47
    :cond_0
    sget-object v7, Ledr;->b:Ldwa;

    .line 48
    .line 49
    invoke-virtual {v4, v7}, Ldwb;->b(Ldwa;)Ljava/lang/Object;

    .line 50
    .line 51
    .line 52
    move-result-object v7

    .line 53
    check-cast v7, Ljava/lang/Integer;

    .line 54
    .line 55
    if-nez v7, :cond_1

    .line 56
    .line 57
    const/4 v7, 0x2

    .line 58
    invoke-static {v7}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 59
    .line 60
    .line 61
    move-result-object v7

    .line 62
    :cond_1
    sget-object v8, Lecl;->g:Ldwa;

    .line 63
    .line 64
    invoke-virtual {v4, v8}, Ldwb;->b(Ldwa;)Ljava/lang/Object;

    .line 65
    .line 66
    .line 67
    move-result-object v4

    .line 68
    check-cast v4, Lecl;

    .line 69
    .line 70
    if-nez v4, :cond_2

    .line 71
    .line 72
    sget-object v4, Lecl;->f:Lecl;

    .line 73
    .line 74
    :cond_2
    new-instance v8, Landroid/media/MediaMetadataRetriever;

    .line 75
    .line 76
    invoke-direct {v8}, Landroid/media/MediaMetadataRetriever;-><init>()V

    .line 77
    .line 78
    .line 79
    const/16 v9, 0x1d

    .line 80
    .line 81
    :try_start_0
    iget-object v10, v0, Ledr;->d:Ledp;

    .line 82
    .line 83
    invoke-interface {v10, v8, v1}, Ledp;->b(Landroid/media/MediaMetadataRetriever;Ljava/lang/Object;)V

    .line 84
    .line 85
    .line 86
    invoke-virtual {v7}, Ljava/lang/Integer;->intValue()I

    .line 87
    .line 88
    .line 89
    move-result v7

    .line 90
    sget-object v11, Landroid/os/Build;->DEVICE:Ljava/lang/String;

    .line 91
    .line 92
    const/4 v12, 0x0

    .line 93
    if-eqz v11, :cond_5

    .line 94
    .line 95
    sget-object v11, Landroid/os/Build;->DEVICE:Ljava/lang/String;

    .line 96
    .line 97
    const-string v13, ".+_cheets|cheets_.+"

    .line 98
    .line 99
    invoke-virtual {v11, v13}, Ljava/lang/String;->matches(Ljava/lang/String;)Z

    .line 100
    .line 101
    .line 102
    move-result v11
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_5

    .line 103
    if-eqz v11, :cond_5

    .line 104
    .line 105
    const/16 v11, 0xc

    .line 106
    .line 107
    :try_start_1
    invoke-virtual {v8, v11}, Landroid/media/MediaMetadataRetriever;->extractMetadata(I)Ljava/lang/String;

    .line 108
    .line 109
    .line 110
    move-result-object v11

    .line 111
    const-string v13, "video/webm"

    .line 112
    .line 113
    invoke-virtual {v13, v11}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 114
    .line 115
    .line 116
    move-result v11

    .line 117
    if-eqz v11, :cond_5

    .line 118
    .line 119
    new-instance v11, Landroid/media/MediaExtractor;

    .line 120
    .line 121
    invoke-direct {v11}, Landroid/media/MediaExtractor;-><init>()V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 122
    .line 123
    .line 124
    :try_start_2
    invoke-interface {v10, v11, v1}, Ledp;->a(Landroid/media/MediaExtractor;Ljava/lang/Object;)V

    .line 125
    .line 126
    .line 127
    invoke-virtual {v11}, Landroid/media/MediaExtractor;->getTrackCount()I

    .line 128
    .line 129
    .line 130
    move-result v1

    .line 131
    const/4 v10, 0x0

    .line 132
    :goto_0
    if-ge v10, v1, :cond_4

    .line 133
    .line 134
    invoke-virtual {v11, v10}, Landroid/media/MediaExtractor;->getTrackFormat(I)Landroid/media/MediaFormat;

    .line 135
    .line 136
    .line 137
    move-result-object v13

    .line 138
    const-string v14, "mime"

    .line 139
    .line 140
    invoke-virtual {v13, v14}, Landroid/media/MediaFormat;->getString(Ljava/lang/String;)Ljava/lang/String;

    .line 141
    .line 142
    .line 143
    move-result-object v13

    .line 144
    const-string v14, "video/x-vnd.on2.vp8"

    .line 145
    .line 146
    invoke-virtual {v14, v13}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 147
    .line 148
    .line 149
    move-result v13
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 150
    if-nez v13, :cond_3

    .line 151
    .line 152
    add-int/lit8 v10, v10, 0x1

    .line 153
    .line 154
    goto :goto_0

    .line 155
    :cond_3
    :try_start_3
    invoke-virtual {v11}, Landroid/media/MediaExtractor;->release()V

    .line 156
    .line 157
    .line 158
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 159
    .line 160
    const-string v1, "Cannot decode VP8 video on CrOS."

    .line 161
    .line 162
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 163
    .line 164
    .line 165
    throw v0

    .line 166
    :catchall_0
    move-object v11, v12

    .line 167
    :catchall_1
    if-eqz v11, :cond_5

    .line 168
    .line 169
    :cond_4
    invoke-virtual {v11}, Landroid/media/MediaExtractor;->release()V

    .line 170
    .line 171
    .line 172
    :cond_5
    sget v1, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 173
    .line 174
    const/16 v10, 0x1b

    .line 175
    .line 176
    const/16 v11, 0x18

    .line 177
    .line 178
    if-lt v1, v10, :cond_8

    .line 179
    .line 180
    const/high16 v1, -0x80000000

    .line 181
    .line 182
    if-eq v2, v1, :cond_8

    .line 183
    .line 184
    if-eq v3, v1, :cond_8

    .line 185
    .line 186
    sget-object v1, Lecl;->e:Lecl;
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_5

    .line 187
    .line 188
    if-eq v4, v1, :cond_8

    .line 189
    .line 190
    const/16 v1, 0x12

    .line 191
    .line 192
    :try_start_4
    invoke-virtual {v8, v1}, Landroid/media/MediaMetadataRetriever;->extractMetadata(I)Ljava/lang/String;

    .line 193
    .line 194
    .line 195
    move-result-object v1

    .line 196
    invoke-static {v1}, Ljava/lang/Integer;->parseInt(Ljava/lang/String;)I

    .line 197
    .line 198
    .line 199
    move-result v1

    .line 200
    const/16 v10, 0x13

    .line 201
    .line 202
    invoke-virtual {v8, v10}, Landroid/media/MediaMetadataRetriever;->extractMetadata(I)Ljava/lang/String;

    .line 203
    .line 204
    .line 205
    move-result-object v10

    .line 206
    invoke-static {v10}, Ljava/lang/Integer;->parseInt(Ljava/lang/String;)I

    .line 207
    .line 208
    .line 209
    move-result v10

    .line 210
    invoke-virtual {v8, v11}, Landroid/media/MediaMetadataRetriever;->extractMetadata(I)Ljava/lang/String;

    .line 211
    .line 212
    .line 213
    move-result-object v13

    .line 214
    invoke-static {v13}, Ljava/lang/Integer;->parseInt(Ljava/lang/String;)I

    .line 215
    .line 216
    .line 217
    move-result v13

    .line 218
    const/16 v14, 0x5a

    .line 219
    .line 220
    if-eq v13, v14, :cond_6

    .line 221
    .line 222
    const/16 v14, 0x10e

    .line 223
    .line 224
    if-ne v13, v14, :cond_7

    .line 225
    .line 226
    :cond_6
    move v15, v10

    .line 227
    move v10, v1

    .line 228
    move v1, v15

    .line 229
    :cond_7
    invoke-virtual {v4, v1, v10, v2, v3}, Lecl;->a(IIII)F

    .line 230
    .line 231
    .line 232
    move-result v2

    .line 233
    int-to-float v1, v1

    .line 234
    mul-float/2addr v1, v2

    .line 235
    invoke-static {v1}, Ljava/lang/Math;->round(F)I

    .line 236
    .line 237
    .line 238
    move-result v1

    .line 239
    int-to-float v3, v10

    .line 240
    mul-float/2addr v2, v3

    .line 241
    invoke-static {v2}, Ljava/lang/Math;->round(F)I

    .line 242
    .line 243
    .line 244
    move-result v2
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_2

    .line 245
    move-wide v15, v5

    .line 246
    move v6, v2

    .line 247
    move-wide v2, v15

    .line 248
    move v5, v1

    .line 249
    move v4, v7

    .line 250
    move-object v1, v8

    .line 251
    :try_start_5
    invoke-static/range {v1 .. v6}, Ledr$$ExternalSyntheticApiModelOutline0;->m(Landroid/media/MediaMetadataRetriever;JIII)Landroid/graphics/Bitmap;

    .line 252
    .line 253
    .line 254
    move-result-object v12
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_3

    .line 255
    goto :goto_1

    .line 256
    :catchall_2
    :cond_8
    move-wide v2, v5

    .line 257
    move v4, v7

    .line 258
    move-object v1, v8

    .line 259
    :catchall_3
    :goto_1
    if-nez v12, :cond_9

    .line 260
    .line 261
    :try_start_6
    invoke-virtual {v1, v2, v3, v4}, Landroid/media/MediaMetadataRetriever;->getFrameAtTime(JI)Landroid/graphics/Bitmap;

    .line 262
    .line 263
    .line 264
    move-result-object v12

    .line 265
    :cond_9
    move-object v2, v12

    .line 266
    sget-object v3, Landroid/os/Build;->MODEL:Ljava/lang/String;

    .line 267
    .line 268
    const-string v4, "Pixel"

    .line 269
    .line 270
    invoke-virtual {v3, v4}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 271
    .line 272
    .line 273
    move-result v3

    .line 274
    const/16 v4, 0x21

    .line 275
    .line 276
    if-eqz v3, :cond_a

    .line 277
    .line 278
    sget v3, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 279
    .line 280
    if-ne v3, v4, :cond_a

    .line 281
    .line 282
    sget-object v3, Ledr;->c:Ljava/util/List;

    .line 283
    .line 284
    invoke-interface {v3}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 285
    .line 286
    .line 287
    move-result-object v3

    .line 288
    :goto_2
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 289
    .line 290
    .line 291
    move-result v4

    .line 292
    if-eqz v4, :cond_d

    .line 293
    .line 294
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 295
    .line 296
    .line 297
    move-result-object v4

    .line 298
    check-cast v4, Ljava/lang/String;

    .line 299
    .line 300
    sget-object v5, Landroid/os/Build;->ID:Ljava/lang/String;

    .line 301
    .line 302
    invoke-virtual {v5, v4}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 303
    .line 304
    .line 305
    move-result v4

    .line 306
    if-nez v4, :cond_b

    .line 307
    .line 308
    goto :goto_2

    .line 309
    :cond_a
    sget v3, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 310
    .line 311
    const/16 v5, 0x1e

    .line 312
    .line 313
    if-lt v3, v5, :cond_d

    .line 314
    .line 315
    sget v3, Landroid/os/Build$VERSION;->SDK_INT:I
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_4

    .line 316
    .line 317
    if-ge v3, v4, :cond_d

    .line 318
    .line 319
    :cond_b
    const/16 v3, 0x24

    .line 320
    .line 321
    :try_start_7
    invoke-virtual {v1, v3}, Landroid/media/MediaMetadataRetriever;->extractMetadata(I)Ljava/lang/String;

    .line 322
    .line 323
    .line 324
    move-result-object v3

    .line 325
    const/16 v4, 0x23

    .line 326
    .line 327
    invoke-virtual {v1, v4}, Landroid/media/MediaMetadataRetriever;->extractMetadata(I)Ljava/lang/String;

    .line 328
    .line 329
    .line 330
    move-result-object v4

    .line 331
    invoke-static {v3}, Ljava/lang/Integer;->parseInt(Ljava/lang/String;)I

    .line 332
    .line 333
    .line 334
    move-result v3

    .line 335
    invoke-static {v4}, Ljava/lang/Integer;->parseInt(Ljava/lang/String;)I

    .line 336
    .line 337
    .line 338
    move-result v4

    .line 339
    const/4 v5, 0x7

    .line 340
    const/4 v6, 0x6

    .line 341
    if-eq v3, v5, :cond_c

    .line 342
    .line 343
    if-ne v3, v6, :cond_d

    .line 344
    .line 345
    :cond_c
    if-ne v4, v6, :cond_d

    .line 346
    .line 347
    invoke-virtual {v1, v11}, Landroid/media/MediaMetadataRetriever;->extractMetadata(I)Ljava/lang/String;

    .line 348
    .line 349
    .line 350
    move-result-object v3

    .line 351
    invoke-static {v3}, Ljava/lang/Integer;->parseInt(Ljava/lang/String;)I

    .line 352
    .line 353
    .line 354
    move-result v3

    .line 355
    invoke-static {v3}, Ljava/lang/Math;->abs(I)I

    .line 356
    .line 357
    .line 358
    move-result v3
    :try_end_7
    .catch Ljava/lang/NumberFormatException; {:try_start_7 .. :try_end_7} :catch_0
    .catchall {:try_start_7 .. :try_end_7} :catchall_4

    .line 359
    const/16 v4, 0xb4

    .line 360
    .line 361
    if-ne v3, v4, :cond_d

    .line 362
    .line 363
    :try_start_8
    new-instance v7, Landroid/graphics/Matrix;

    .line 364
    .line 365
    invoke-direct {v7}, Landroid/graphics/Matrix;-><init>()V

    .line 366
    .line 367
    .line 368
    invoke-virtual {v2}, Landroid/graphics/Bitmap;->getWidth()I

    .line 369
    .line 370
    .line 371
    move-result v3

    .line 372
    int-to-float v3, v3

    .line 373
    const/high16 v4, 0x40000000    # 2.0f

    .line 374
    .line 375
    div-float/2addr v3, v4

    .line 376
    invoke-virtual {v2}, Landroid/graphics/Bitmap;->getHeight()I

    .line 377
    .line 378
    .line 379
    move-result v5

    .line 380
    int-to-float v5, v5

    .line 381
    div-float/2addr v5, v4

    .line 382
    const/high16 v4, 0x43340000    # 180.0f

    .line 383
    .line 384
    invoke-virtual {v7, v4, v3, v5}, Landroid/graphics/Matrix;->postRotate(FFF)Z

    .line 385
    .line 386
    .line 387
    invoke-virtual {v2}, Landroid/graphics/Bitmap;->getWidth()I

    .line 388
    .line 389
    .line 390
    move-result v5

    .line 391
    invoke-virtual {v2}, Landroid/graphics/Bitmap;->getHeight()I

    .line 392
    .line 393
    .line 394
    move-result v6

    .line 395
    const/4 v8, 0x1

    .line 396
    const/4 v3, 0x0

    .line 397
    const/4 v4, 0x0

    .line 398
    invoke-static/range {v2 .. v8}, Landroid/graphics/Bitmap;->createBitmap(Landroid/graphics/Bitmap;IIIILandroid/graphics/Matrix;Z)Landroid/graphics/Bitmap;

    .line 399
    .line 400
    .line 401
    move-result-object v2
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_4

    .line 402
    :catch_0
    :cond_d
    if-eqz v2, :cond_f

    .line 403
    .line 404
    sget v3, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 405
    .line 406
    if-lt v3, v9, :cond_e

    .line 407
    .line 408
    invoke-interface {v1}, Ljava/lang/AutoCloseable;->close()V

    .line 409
    .line 410
    .line 411
    goto :goto_3

    .line 412
    :cond_e
    invoke-virtual {v1}, Landroid/media/MediaMetadataRetriever;->release()V

    .line 413
    .line 414
    .line 415
    :goto_3
    iget-object v0, v0, Ledr;->e:Ldys;

    .line 416
    .line 417
    invoke-static {v2, v0}, Ledc;->g(Landroid/graphics/Bitmap;Ldys;)Ledc;

    .line 418
    .line 419
    .line 420
    move-result-object v0

    .line 421
    return-object v0

    .line 422
    :cond_f
    :try_start_9
    new-instance v0, Ledq;

    .line 423
    .line 424
    invoke-direct {v0}, Ledq;-><init>()V

    .line 425
    .line 426
    .line 427
    throw v0
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_4

    .line 428
    :catchall_4
    move-exception v0

    .line 429
    goto :goto_4

    .line 430
    :catchall_5
    move-exception v0

    .line 431
    move-object v1, v8

    .line 432
    :goto_4
    sget v2, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 433
    .line 434
    if-lt v2, v9, :cond_10

    .line 435
    .line 436
    invoke-interface {v1}, Ljava/lang/AutoCloseable;->close()V

    .line 437
    .line 438
    .line 439
    goto :goto_5

    .line 440
    :cond_10
    invoke-virtual {v1}, Landroid/media/MediaMetadataRetriever;->release()V

    .line 441
    .line 442
    .line 443
    :goto_5
    throw v0
.end method

.method public final b(Ljava/lang/Object;Ldwb;)Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method
