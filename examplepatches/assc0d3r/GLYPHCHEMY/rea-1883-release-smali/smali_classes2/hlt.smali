.class public final Lhlt;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lnqq;


# static fields
.field private static final a:Lxhg;


# instance fields
.field private final b:Lhkn;

.field private final c:Ljava/util/ArrayList;

.field private d:[B

.field private final e:Lhls;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/hmm/ShortcutsDictionaryImporter"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lhlt;->a:Lxhg;

    .line 8
    .line 9
    sget v0, Lxmf;->a:I

    .line 10
    .line 11
    sget-object v0, Lxmp;->a:Lxmc;

    .line 12
    .line 13
    return-void
.end method

.method public constructor <init>(Lhkn;Lhls;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/util/ArrayList;

    .line 5
    .line 6
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lhlt;->c:Ljava/util/ArrayList;

    .line 10
    .line 11
    iput-object p1, p0, Lhlt;->b:Lhkn;

    .line 12
    .line 13
    iput-object p2, p0, Lhlt;->e:Lhls;

    .line 14
    .line 15
    return-void
.end method


# virtual methods
.method public final b()V
    .locals 0

    .line 1
    iget-object p0, p0, Lhlt;->c:Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-virtual {p0}, Ljava/util/ArrayList;->clear()V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0}, Ljava/util/ArrayList;->trimToSize()V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public final c()V
    .locals 22

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    :try_start_0
    iget-object v0, v1, Lhlt;->c:Ljava/util/ArrayList;

    .line 4
    .line 5
    new-instance v2, Lxmo;

    .line 6
    .line 7
    invoke-direct {v2}, Lxmo;-><init>()V

    .line 8
    .line 9
    .line 10
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 11
    .line 12
    .line 13
    move-result v3

    .line 14
    invoke-interface {v2, v3}, Lxmd;->j(I)V

    .line 15
    .line 16
    .line 17
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 18
    .line 19
    .line 20
    move-result-object v3

    .line 21
    :goto_0
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 22
    .line 23
    .line 24
    move-result v4

    .line 25
    const/4 v5, 0x0

    .line 26
    if-eqz v4, :cond_6

    .line 27
    .line 28
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 29
    .line 30
    .line 31
    move-result-object v4

    .line 32
    check-cast v4, Lhll;

    .line 33
    .line 34
    iget-object v6, v4, Lhll;->a:[Ljava/lang/String;

    .line 35
    .line 36
    const/4 v7, -0x1

    .line 37
    if-eqz v6, :cond_1

    .line 38
    .line 39
    array-length v8, v6

    .line 40
    invoke-interface {v2, v8}, Lxmd;->j(I)V

    .line 41
    .line 42
    .line 43
    move v9, v5

    .line 44
    :goto_1
    if-ge v9, v8, :cond_2

    .line 45
    .line 46
    aget-object v10, v6, v9

    .line 47
    .line 48
    if-eqz v10, :cond_0

    .line 49
    .line 50
    invoke-virtual {v10}, Ljava/lang/String;->length()I

    .line 51
    .line 52
    .line 53
    move-result v11

    .line 54
    invoke-interface {v2, v11}, Lxmd;->j(I)V

    .line 55
    .line 56
    .line 57
    invoke-interface {v2, v10}, Lxmd;->m(Ljava/lang/CharSequence;)V

    .line 58
    .line 59
    .line 60
    goto :goto_2

    .line 61
    :cond_0
    invoke-interface {v2, v7}, Lxmd;->j(I)V

    .line 62
    .line 63
    .line 64
    :goto_2
    add-int/lit8 v9, v9, 0x1

    .line 65
    .line 66
    goto :goto_1

    .line 67
    :cond_1
    invoke-interface {v2, v7}, Lxmd;->j(I)V

    .line 68
    .line 69
    .line 70
    :cond_2
    iget-object v6, v4, Lhll;->b:[I

    .line 71
    .line 72
    if-eqz v6, :cond_3

    .line 73
    .line 74
    array-length v8, v6

    .line 75
    invoke-interface {v2, v8}, Lxmd;->j(I)V

    .line 76
    .line 77
    .line 78
    move v9, v5

    .line 79
    :goto_3
    if-ge v9, v8, :cond_4

    .line 80
    .line 81
    aget v10, v6, v9

    .line 82
    .line 83
    invoke-interface {v2, v10}, Lxmd;->j(I)V

    .line 84
    .line 85
    .line 86
    add-int/lit8 v9, v9, 0x1

    .line 87
    .line 88
    goto :goto_3

    .line 89
    :cond_3
    invoke-interface {v2, v7}, Lxmd;->j(I)V

    .line 90
    .line 91
    .line 92
    :cond_4
    iget-object v6, v4, Lhll;->c:Ljava/lang/String;

    .line 93
    .line 94
    if-eqz v6, :cond_5

    .line 95
    .line 96
    invoke-virtual {v6}, Ljava/lang/String;->length()I

    .line 97
    .line 98
    .line 99
    move-result v7

    .line 100
    invoke-interface {v2, v7}, Lxmd;->j(I)V

    .line 101
    .line 102
    .line 103
    invoke-interface {v2, v6}, Lxmd;->m(Ljava/lang/CharSequence;)V

    .line 104
    .line 105
    .line 106
    goto :goto_4

    .line 107
    :cond_5
    invoke-interface {v2, v7}, Lxmd;->j(I)V

    .line 108
    .line 109
    .line 110
    :goto_4
    iget v6, v4, Lhll;->d:I

    .line 111
    .line 112
    invoke-interface {v2, v6}, Lxmd;->j(I)V

    .line 113
    .line 114
    .line 115
    iget-boolean v6, v4, Lhll;->e:Z

    .line 116
    .line 117
    invoke-virtual {v2, v5}, Lxlu;->d(B)V

    .line 118
    .line 119
    .line 120
    iget v4, v4, Lhll;->f:I

    .line 121
    .line 122
    invoke-interface {v2, v5}, Lxmd;->j(I)V

    .line 123
    .line 124
    .line 125
    goto :goto_0

    .line 126
    :cond_6
    invoke-interface {v2}, Lxmd;->p()Lxmb;

    .line 127
    .line 128
    .line 129
    move-result-object v2

    .line 130
    invoke-virtual {v2}, Lxmb;->e()[B

    .line 131
    .line 132
    .line 133
    move-result-object v2

    .line 134
    invoke-virtual {v0}, Ljava/util/ArrayList;->isEmpty()Z

    .line 135
    .line 136
    .line 137
    move-result v0

    .line 138
    const-string v11, "ShortcutsDictionaryImporter.java"

    .line 139
    .line 140
    iget-object v3, v1, Lhlt;->b:Lhkn;

    .line 141
    .line 142
    const/4 v4, 0x4

    .line 143
    invoke-virtual {v3, v4}, Lhkn;->I(I)Ljava/lang/String;

    .line 144
    .line 145
    .line 146
    move-result-object v6

    .line 147
    invoke-static {v6}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 148
    .line 149
    .line 150
    move-result v7
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_6

    .line 151
    const-string v13, ".meta"

    .line 152
    .line 153
    if-nez v7, :cond_a

    .line 154
    .line 155
    :try_start_1
    iget-object v3, v3, Lhkn;->j:Landroid/app/Application;

    .line 156
    .line 157
    if-eqz v3, :cond_a

    .line 158
    .line 159
    invoke-virtual {v3, v6}, Landroid/app/Application;->getFileStreamPath(Ljava/lang/String;)Ljava/io/File;

    .line 160
    .line 161
    .line 162
    move-result-object v7

    .line 163
    if-nez v0, :cond_7

    .line 164
    .line 165
    invoke-virtual {v7}, Ljava/io/File;->exists()Z

    .line 166
    .line 167
    .line 168
    move-result v0

    .line 169
    if-eqz v0, :cond_b

    .line 170
    .line 171
    :cond_7
    iget-object v0, v1, Lhlt;->d:[B

    .line 172
    .line 173
    if-eqz v0, :cond_8

    .line 174
    .line 175
    invoke-static {v2, v0}, Ljava/util/Arrays;->equals([B[B)Z

    .line 176
    .line 177
    .line 178
    move-result v0

    .line 179
    goto :goto_5

    .line 180
    :cond_8
    invoke-static {v6}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 181
    .line 182
    .line 183
    move-result-object v0

    .line 184
    invoke-virtual {v0, v13}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 185
    .line 186
    .line 187
    move-result-object v0

    .line 188
    invoke-virtual {v3, v0}, Landroid/app/Application;->getFileStreamPath(Ljava/lang/String;)Ljava/io/File;

    .line 189
    .line 190
    .line 191
    move-result-object v0

    .line 192
    invoke-virtual {v0}, Ljava/io/File;->exists()Z

    .line 193
    .line 194
    .line 195
    move-result v3

    .line 196
    if-eqz v3, :cond_b

    .line 197
    .line 198
    invoke-virtual {v0}, Ljava/io/File;->length()J

    .line 199
    .line 200
    .line 201
    move-result-wide v6

    .line 202
    const-wide/16 v8, 0x10

    .line 203
    .line 204
    cmp-long v3, v6, v8

    .line 205
    .line 206
    if-nez v3, :cond_b

    .line 207
    .line 208
    const/16 v3, 0x10

    .line 209
    .line 210
    new-array v6, v3, [B
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_6

    .line 211
    .line 212
    :try_start_2
    new-instance v7, Ljava/io/FileInputStream;

    .line 213
    .line 214
    invoke-direct {v7, v0}, Ljava/io/FileInputStream;-><init>(Ljava/io/File;)V
    :try_end_2
    .catch Ljava/io/IOException; {:try_start_2 .. :try_end_2} :catch_0
    .catchall {:try_start_2 .. :try_end_2} :catchall_6

    .line 215
    .line 216
    .line 217
    :try_start_3
    invoke-virtual {v7, v6}, Ljava/io/FileInputStream;->read([B)I

    .line 218
    .line 219
    .line 220
    move-result v0

    .line 221
    if-ne v0, v3, :cond_9

    .line 222
    .line 223
    iput-object v6, v1, Lhlt;->d:[B

    .line 224
    .line 225
    invoke-static {v2, v6}, Ljava/util/Arrays;->equals([B[B)Z

    .line 226
    .line 227
    .line 228
    move-result v0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 229
    :try_start_4
    invoke-virtual {v7}, Ljava/io/FileInputStream;->close()V

    .line 230
    .line 231
    .line 232
    :goto_5
    if-eqz v0, :cond_b

    .line 233
    .line 234
    goto/16 :goto_d

    .line 235
    .line 236
    :cond_9
    invoke-virtual {v7}, Ljava/io/FileInputStream;->close()V
    :try_end_4
    .catch Ljava/io/IOException; {:try_start_4 .. :try_end_4} :catch_0
    .catchall {:try_start_4 .. :try_end_4} :catchall_6

    .line 237
    .line 238
    .line 239
    goto :goto_7

    .line 240
    :catchall_0
    move-exception v0

    .line 241
    move-object v3, v0

    .line 242
    :try_start_5
    invoke-virtual {v7}, Ljava/io/FileInputStream;->close()V
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_1

    .line 243
    .line 244
    .line 245
    goto :goto_6

    .line 246
    :catchall_1
    move-exception v0

    .line 247
    :try_start_6
    invoke-virtual {v3, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 248
    .line 249
    .line 250
    :goto_6
    throw v3
    :try_end_6
    .catch Ljava/io/IOException; {:try_start_6 .. :try_end_6} :catch_0
    .catchall {:try_start_6 .. :try_end_6} :catchall_6

    .line 251
    :catch_0
    move-exception v0

    .line 252
    move-object v12, v0

    .line 253
    :try_start_7
    sget-object v0, Lhlt;->a:Lxhg;

    .line 254
    .line 255
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 256
    .line 257
    .line 258
    move-result-object v6

    .line 259
    const-string v8, "com/google/android/apps/inputmethod/libs/hmm/ShortcutsDictionaryImporter"

    .line 260
    .line 261
    const-string v9, "isUnchanged"

    .line 262
    .line 263
    const-string v7, "Failed to read shortcuts dictionary fingerprint"

    .line 264
    .line 265
    const/16 v10, 0xd8

    .line 266
    .line 267
    invoke-static/range {v6 .. v12}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 268
    .line 269
    .line 270
    goto :goto_7

    .line 271
    :cond_a
    iget-object v0, v1, Lhlt;->d:[B

    .line 272
    .line 273
    if-eqz v0, :cond_b

    .line 274
    .line 275
    invoke-static {v2, v0}, Ljava/util/Arrays;->equals([B[B)Z

    .line 276
    .line 277
    .line 278
    move-result v0

    .line 279
    if-nez v0, :cond_13

    .line 280
    .line 281
    :cond_b
    :goto_7
    new-instance v3, Lhks;

    .line 282
    .line 283
    iget-object v0, v1, Lhlt;->b:Lhkn;

    .line 284
    .line 285
    invoke-direct {v3, v0, v4}, Lhks;-><init>(Lhkn;I)V
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_6

    .line 286
    .line 287
    .line 288
    :try_start_8
    invoke-virtual {v3}, Lhks;->a()Z

    .line 289
    .line 290
    .line 291
    move-result v6

    .line 292
    if-eqz v6, :cond_12

    .line 293
    .line 294
    iget-object v6, v1, Lhlt;->c:Ljava/util/ArrayList;

    .line 295
    .line 296
    invoke-virtual {v6}, Ljava/util/ArrayList;->iterator()Ljava/util/Iterator;

    .line 297
    .line 298
    .line 299
    move-result-object v6

    .line 300
    :goto_8
    invoke-interface {v6}, Ljava/util/Iterator;->hasNext()Z

    .line 301
    .line 302
    .line 303
    move-result v7

    .line 304
    if-eqz v7, :cond_10

    .line 305
    .line 306
    invoke-interface {v6}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 307
    .line 308
    .line 309
    move-result-object v7

    .line 310
    check-cast v7, Lhll;

    .line 311
    .line 312
    iget-object v8, v7, Lhll;->a:[Ljava/lang/String;

    .line 313
    .line 314
    if-eqz v8, :cond_e

    .line 315
    .line 316
    iget-object v9, v3, Lhks;->a:Lcom/google/android/apps/inputmethod/libs/hmm/MutableDictionaryAccessorImpl;

    .line 317
    .line 318
    if-nez v9, :cond_c

    .line 319
    .line 320
    move v8, v5

    .line 321
    goto :goto_a

    .line 322
    :cond_c
    iget v10, v7, Lhll;->f:I

    .line 323
    .line 324
    array-length v10, v8

    .line 325
    if-lez v10, :cond_d

    .line 326
    .line 327
    const/4 v10, 0x1

    .line 328
    move/from16 v21, v10

    .line 329
    .line 330
    goto :goto_9

    .line 331
    :cond_d
    move/from16 v21, v5

    .line 332
    .line 333
    :goto_9
    iget-object v10, v7, Lhll;->b:[I

    .line 334
    .line 335
    iget-object v11, v7, Lhll;->c:Ljava/lang/String;

    .line 336
    .line 337
    iget v12, v7, Lhll;->d:I

    .line 338
    .line 339
    iget-boolean v14, v7, Lhll;->e:Z

    .line 340
    .line 341
    iget-object v9, v9, Lcom/google/android/apps/inputmethod/libs/hmm/MutableDictionaryAccessorImpl;->a:Lnjw;

    .line 342
    .line 343
    invoke-virtual {v9}, Lnjw;->a()J

    .line 344
    .line 345
    .line 346
    move-result-wide v14

    .line 347
    const/16 v20, 0x0

    .line 348
    .line 349
    move-object/from16 v16, v8

    .line 350
    .line 351
    move-object/from16 v17, v10

    .line 352
    .line 353
    move-object/from16 v18, v11

    .line 354
    .line 355
    move/from16 v19, v12

    .line 356
    .line 357
    invoke-static/range {v14 .. v21}, Lcom/google/android/apps/inputmethod/libs/hmm/MutableDictionaryAccessorImpl;->nativeInsertOrUpdate(J[Ljava/lang/String;[ILjava/lang/String;IZZ)Z

    .line 358
    .line 359
    .line 360
    move-result v8

    .line 361
    goto :goto_a

    .line 362
    :cond_e
    iget-object v8, v7, Lhll;->c:Ljava/lang/String;

    .line 363
    .line 364
    iget v9, v7, Lhll;->d:I

    .line 365
    .line 366
    invoke-virtual {v3, v8, v9}, Lhks;->c(Ljava/lang/String;I)Z

    .line 367
    .line 368
    .line 369
    move-result v8

    .line 370
    :goto_a
    if-nez v8, :cond_f

    .line 371
    .line 372
    iget-object v7, v7, Lhll;->c:Ljava/lang/String;

    .line 373
    .line 374
    :cond_f
    goto :goto_8

    .line 375
    :cond_10
    invoke-virtual {v3}, Lhks;->b()Z

    .line 376
    .line 377
    .line 378
    move-result v5

    .line 379
    if-eqz v5, :cond_12

    .line 380
    .line 381
    iput-object v2, v1, Lhlt;->d:[B

    .line 382
    .line 383
    const-string v10, "ShortcutsDictionaryImporter.java"

    .line 384
    .line 385
    invoke-virtual {v0, v4}, Lhkn;->I(I)Ljava/lang/String;

    .line 386
    .line 387
    .line 388
    move-result-object v5

    .line 389
    invoke-static {v5}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 390
    .line 391
    .line 392
    move-result v6

    .line 393
    if-nez v6, :cond_11

    .line 394
    .line 395
    iget-object v0, v0, Lhkn;->j:Landroid/app/Application;

    .line 396
    .line 397
    if-eqz v0, :cond_11

    .line 398
    .line 399
    invoke-static {v5}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 400
    .line 401
    .line 402
    move-result-object v5

    .line 403
    invoke-virtual {v5, v13}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 404
    .line 405
    .line 406
    move-result-object v5

    .line 407
    invoke-virtual {v0, v5}, Landroid/app/Application;->getFileStreamPath(Ljava/lang/String;)Ljava/io/File;

    .line 408
    .line 409
    .line 410
    move-result-object v0
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_4

    .line 411
    :try_start_9
    new-instance v5, Ljava/io/FileOutputStream;

    .line 412
    .line 413
    invoke-direct {v5, v0}, Ljava/io/FileOutputStream;-><init>(Ljava/io/File;)V
    :try_end_9
    .catch Ljava/io/IOException; {:try_start_9 .. :try_end_9} :catch_1
    .catchall {:try_start_9 .. :try_end_9} :catchall_4

    .line 414
    .line 415
    .line 416
    :try_start_a
    invoke-virtual {v5, v2}, Ljava/io/FileOutputStream;->write([B)V
    :try_end_a
    .catchall {:try_start_a .. :try_end_a} :catchall_2

    .line 417
    .line 418
    .line 419
    :try_start_b
    invoke-virtual {v5}, Ljava/io/FileOutputStream;->close()V
    :try_end_b
    .catch Ljava/io/IOException; {:try_start_b .. :try_end_b} :catch_1
    .catchall {:try_start_b .. :try_end_b} :catchall_4

    .line 420
    .line 421
    .line 422
    goto :goto_c

    .line 423
    :catchall_2
    move-exception v0

    .line 424
    move-object v2, v0

    .line 425
    :try_start_c
    invoke-virtual {v5}, Ljava/io/FileOutputStream;->close()V
    :try_end_c
    .catchall {:try_start_c .. :try_end_c} :catchall_3

    .line 426
    .line 427
    .line 428
    goto :goto_b

    .line 429
    :catchall_3
    move-exception v0

    .line 430
    :try_start_d
    invoke-virtual {v2, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 431
    .line 432
    .line 433
    :goto_b
    throw v2
    :try_end_d
    .catch Ljava/io/IOException; {:try_start_d .. :try_end_d} :catch_1
    .catchall {:try_start_d .. :try_end_d} :catchall_4

    .line 434
    :catch_1
    move-exception v0

    .line 435
    move-object v11, v0

    .line 436
    :try_start_e
    sget-object v0, Lhlt;->a:Lxhg;

    .line 437
    .line 438
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 439
    .line 440
    .line 441
    move-result-object v5

    .line 442
    const-string v7, "com/google/android/apps/inputmethod/libs/hmm/ShortcutsDictionaryImporter"

    .line 443
    .line 444
    const-string v8, "writeFingerprintToDisk"

    .line 445
    .line 446
    const-string v6, "Failed to write shortcuts dictionary fingerprint"

    .line 447
    .line 448
    const/16 v9, 0xe8

    .line 449
    .line 450
    invoke-static/range {v5 .. v11}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 451
    .line 452
    .line 453
    :cond_11
    :goto_c
    iget-object v0, v1, Lhlt;->b:Lhkn;

    .line 454
    .line 455
    invoke-virtual {v0, v4}, Lhkn;->J(I)V
    :try_end_e
    .catchall {:try_start_e .. :try_end_e} :catchall_4

    .line 456
    .line 457
    .line 458
    :cond_12
    :try_start_f
    invoke-virtual {v3}, Lhks;->close()V
    :try_end_f
    .catchall {:try_start_f .. :try_end_f} :catchall_6

    .line 459
    .line 460
    .line 461
    :cond_13
    :goto_d
    iget-object v0, v1, Lhlt;->c:Ljava/util/ArrayList;

    .line 462
    .line 463
    invoke-virtual {v0}, Ljava/util/ArrayList;->clear()V

    .line 464
    .line 465
    .line 466
    invoke-virtual {v0}, Ljava/util/ArrayList;->trimToSize()V

    .line 467
    .line 468
    .line 469
    return-void

    .line 470
    :catchall_4
    move-exception v0

    .line 471
    move-object v2, v0

    .line 472
    :try_start_10
    invoke-virtual {v3}, Lhks;->close()V
    :try_end_10
    .catchall {:try_start_10 .. :try_end_10} :catchall_5

    .line 473
    .line 474
    .line 475
    goto :goto_e

    .line 476
    :catchall_5
    move-exception v0

    .line 477
    :try_start_11
    invoke-virtual {v2, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 478
    .line 479
    .line 480
    :goto_e
    throw v2
    :try_end_11
    .catchall {:try_start_11 .. :try_end_11} :catchall_6

    .line 481
    :catchall_6
    move-exception v0

    .line 482
    iget-object v1, v1, Lhlt;->c:Ljava/util/ArrayList;

    .line 483
    .line 484
    invoke-virtual {v1}, Ljava/util/ArrayList;->clear()V

    .line 485
    .line 486
    .line 487
    invoke-virtual {v1}, Ljava/util/ArrayList;->trimToSize()V

    .line 488
    .line 489
    .line 490
    throw v0
.end method

.method public final d([Ljava/lang/Object;)V
    .locals 5

    .line 1
    iget-object v0, p0, Lhlt;->c:Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/util/ArrayList;->size()I

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    const/16 v2, 0x2710

    .line 8
    .line 9
    if-ge v1, v2, :cond_1

    .line 10
    .line 11
    invoke-static {p1}, Lnqz;->y([Ljava/lang/Object;)Ljava/lang/String;

    .line 12
    .line 13
    .line 14
    move-result-object v1

    .line 15
    invoke-static {p1}, Lnqz;->z([Ljava/lang/Object;)Ljava/lang/String;

    .line 16
    .line 17
    .line 18
    move-result-object v2

    .line 19
    const/4 v3, 0x1

    .line 20
    aget-object v3, p1, v3

    .line 21
    .line 22
    instance-of v4, v3, Ljava/lang/Number;

    .line 23
    .line 24
    if-eqz v4, :cond_0

    .line 25
    .line 26
    check-cast v3, Ljava/lang/Number;

    .line 27
    .line 28
    invoke-virtual {v3}, Ljava/lang/Number;->intValue()I

    .line 29
    .line 30
    .line 31
    move-result v3

    .line 32
    goto :goto_0

    .line 33
    :cond_0
    const/4 v3, 0x0

    .line 34
    :goto_0
    invoke-static {p1}, Lnqz;->x([Ljava/lang/Object;)Ljava/lang/String;

    .line 35
    .line 36
    .line 37
    move-result-object p1

    .line 38
    iget-object p0, p0, Lhlt;->e:Lhls;

    .line 39
    .line 40
    invoke-interface {p0, p1, v1, v2, v3}, Lhls;->a(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;I)Lhll;

    .line 41
    .line 42
    .line 43
    move-result-object p0

    .line 44
    if-eqz p0, :cond_1

    .line 45
    .line 46
    invoke-virtual {v0, p0}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 47
    .line 48
    .line 49
    :cond_1
    return-void
.end method

.method public final equals(Ljava/lang/Object;)Z
    .locals 1

    .line 1
    if-ne p0, p1, :cond_0

    .line 2
    .line 3
    const/4 p0, 0x1

    .line 4
    goto :goto_0

    .line 5
    :cond_0
    instance-of v0, p1, Lhlt;

    .line 6
    .line 7
    if-eqz v0, :cond_1

    .line 8
    .line 9
    check-cast p1, Lhlt;

    .line 10
    .line 11
    iget-object p0, p0, Lhlt;->b:Lhkn;

    .line 12
    .line 13
    iget-object p1, p1, Lhlt;->b:Lhkn;

    .line 14
    .line 15
    invoke-static {p0, p1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 16
    .line 17
    .line 18
    move-result p0

    .line 19
    goto :goto_0

    .line 20
    :cond_1
    const/4 p0, 0x0

    .line 21
    :goto_0
    return p0
.end method

.method public final g()V
    .locals 0

    .line 1
    iget-object p0, p0, Lhlt;->c:Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-virtual {p0}, Ljava/util/ArrayList;->clear()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final hashCode()I
    .locals 0

    .line 1
    iget-object p0, p0, Lhlt;->b:Lhkn;

    .line 2
    .line 3
    invoke-static {p0}, Lj$/util/Objects;->hashCode(Ljava/lang/Object;)I

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method
