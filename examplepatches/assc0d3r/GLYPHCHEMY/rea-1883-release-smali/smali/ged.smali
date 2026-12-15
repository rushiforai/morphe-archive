.class public final Lged;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lnqq;


# static fields
.field public static final a:Lxhg;

.field private static final b:Lxaf;

.field private static final c:Lxaf;


# instance fields
.field private final d:Ljava/util/Map;

.field private final e:Ljava/util/Set;

.field private final f:Lgef;

.field private final g:Lphq;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/delight5/personaldictionary/PersonalDictionaryDataHandler"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lged;->a:Lxhg;

    .line 8
    .line 9
    const-string v0, "ko"

    .line 10
    .line 11
    const-string v1, "zh"

    .line 12
    .line 13
    const-string v2, "ja"

    .line 14
    .line 15
    invoke-static {v2, v0, v1}, Lxaf;->r(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lxaf;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    sput-object v0, Lged;->b:Lxaf;

    .line 20
    .line 21
    new-instance v0, Lxev;

    .line 22
    .line 23
    const-string v1, "handwriting"

    .line 24
    .line 25
    invoke-direct {v0, v1}, Lxev;-><init>(Ljava/lang/Object;)V

    .line 26
    .line 27
    .line 28
    sput-object v0, Lged;->c:Lxaf;

    .line 29
    .line 30
    return-void
.end method

.method public constructor <init>(Lgef;Lphq;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/util/HashMap;

    .line 5
    .line 6
    invoke-direct {v0}, Ljava/util/HashMap;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lged;->d:Ljava/util/Map;

    .line 10
    .line 11
    new-instance v0, Ljava/util/HashSet;

    .line 12
    .line 13
    invoke-direct {v0}, Ljava/util/HashSet;-><init>()V

    .line 14
    .line 15
    .line 16
    iput-object v0, p0, Lged;->e:Ljava/util/Set;

    .line 17
    .line 18
    iput-object p1, p0, Lged;->f:Lgef;

    .line 19
    .line 20
    iput-object p2, p0, Lged;->g:Lphq;

    .line 21
    .line 22
    return-void
.end method


# virtual methods
.method public final b()V
    .locals 1

    .line 1
    iget-object v0, p0, Lged;->d:Ljava/util/Map;

    .line 2
    .line 3
    invoke-interface {v0}, Ljava/util/Map;->clear()V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Lged;->e:Ljava/util/Set;

    .line 7
    .line 8
    invoke-interface {p0}, Ljava/util/Set;->clear()V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public final c()V
    .locals 19

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    new-instance v2, Ljava/util/ArrayList;

    .line 4
    .line 5
    invoke-direct {v2}, Ljava/util/ArrayList;-><init>()V

    .line 6
    .line 7
    .line 8
    iget-object v0, v1, Lged;->d:Ljava/util/Map;

    .line 9
    .line 10
    invoke-interface {v0}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    invoke-interface {v0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 15
    .line 16
    .line 17
    move-result-object v3

    .line 18
    const/4 v5, 0x0

    .line 19
    const/4 v6, 0x0

    .line 20
    :goto_0
    iget-object v7, v1, Lged;->f:Lgef;

    .line 21
    .line 22
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 23
    .line 24
    .line 25
    move-result v0

    .line 26
    if-eqz v0, :cond_8

    .line 27
    .line 28
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 29
    .line 30
    .line 31
    move-result-object v0

    .line 32
    check-cast v0, Ljava/util/Map$Entry;

    .line 33
    .line 34
    invoke-interface {v0}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 35
    .line 36
    .line 37
    move-result-object v8

    .line 38
    move-object v10, v8

    .line 39
    check-cast v10, Ljava/util/Locale;

    .line 40
    .line 41
    invoke-interface {v0}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 42
    .line 43
    .line 44
    move-result-object v0

    .line 45
    move-object v8, v0

    .line 46
    check-cast v8, Lgec;

    .line 47
    .line 48
    sget v0, Lxmf;->a:I

    .line 49
    .line 50
    sget-object v0, Lxmp;->a:Lxmc;

    .line 51
    .line 52
    iget-object v9, v8, Lgec;->b:Ljava/util/Set;

    .line 53
    .line 54
    invoke-interface {v9}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 55
    .line 56
    .line 57
    move-result-object v9

    .line 58
    const-wide/16 v11, 0x0

    .line 59
    .line 60
    move-wide v13, v11

    .line 61
    :goto_1
    invoke-interface {v9}, Ljava/util/Iterator;->hasNext()Z

    .line 62
    .line 63
    .line 64
    move-result v15

    .line 65
    if-eqz v15, :cond_0

    .line 66
    .line 67
    invoke-interface {v9}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 68
    .line 69
    .line 70
    move-result-object v15

    .line 71
    check-cast v15, Ljava/lang/String;

    .line 72
    .line 73
    sget-object v4, Ljava/nio/charset/StandardCharsets;->UTF_8:Ljava/nio/charset/Charset;

    .line 74
    .line 75
    invoke-interface {v0, v15, v4}, Lxmc;->b(Ljava/lang/CharSequence;Ljava/nio/charset/Charset;)Lxmb;

    .line 76
    .line 77
    .line 78
    move-result-object v4

    .line 79
    invoke-virtual {v4}, Lxmb;->e()[B

    .line 80
    .line 81
    .line 82
    move-result-object v4

    .line 83
    invoke-static {v4}, Ljava/nio/ByteBuffer;->wrap([B)Ljava/nio/ByteBuffer;

    .line 84
    .line 85
    .line 86
    move-result-object v4

    .line 87
    sget-object v15, Ljava/nio/ByteOrder;->LITTLE_ENDIAN:Ljava/nio/ByteOrder;

    .line 88
    .line 89
    invoke-virtual {v4, v15}, Ljava/nio/ByteBuffer;->order(Ljava/nio/ByteOrder;)Ljava/nio/ByteBuffer;

    .line 90
    .line 91
    .line 92
    move-result-object v4

    .line 93
    invoke-virtual {v4}, Ljava/nio/ByteBuffer;->getLong()J

    .line 94
    .line 95
    .line 96
    move-result-wide v16

    .line 97
    add-long v13, v13, v16

    .line 98
    .line 99
    invoke-virtual {v4}, Ljava/nio/ByteBuffer;->getLong()J

    .line 100
    .line 101
    .line 102
    move-result-wide v16

    .line 103
    add-long v11, v11, v16

    .line 104
    .line 105
    goto :goto_1

    .line 106
    :cond_0
    iget-object v0, v8, Lgec;->a:Ljava/util/Map;

    .line 107
    .line 108
    invoke-interface {v0}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 109
    .line 110
    .line 111
    move-result-object v0

    .line 112
    invoke-interface {v0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 113
    .line 114
    .line 115
    move-result-object v0

    .line 116
    :goto_2
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 117
    .line 118
    .line 119
    move-result v4

    .line 120
    if-eqz v4, :cond_1

    .line 121
    .line 122
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 123
    .line 124
    .line 125
    move-result-object v4

    .line 126
    check-cast v4, Ljava/util/Map$Entry;

    .line 127
    .line 128
    new-instance v9, Lxmo;

    .line 129
    .line 130
    invoke-direct {v9}, Lxmo;-><init>()V

    .line 131
    .line 132
    .line 133
    invoke-interface {v4}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 134
    .line 135
    .line 136
    move-result-object v15

    .line 137
    check-cast v15, Ljava/lang/String;

    .line 138
    .line 139
    invoke-virtual {v15}, Ljava/lang/String;->length()I

    .line 140
    .line 141
    .line 142
    move-result v15

    .line 143
    invoke-interface {v9, v15}, Lxmd;->j(I)V

    .line 144
    .line 145
    .line 146
    invoke-interface {v4}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 147
    .line 148
    .line 149
    move-result-object v15

    .line 150
    check-cast v15, Ljava/lang/CharSequence;

    .line 151
    .line 152
    invoke-interface {v9, v15}, Lxmd;->m(Ljava/lang/CharSequence;)V

    .line 153
    .line 154
    .line 155
    invoke-interface {v4}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 156
    .line 157
    .line 158
    move-result-object v15

    .line 159
    check-cast v15, Ljava/lang/String;

    .line 160
    .line 161
    invoke-virtual {v15}, Ljava/lang/String;->length()I

    .line 162
    .line 163
    .line 164
    move-result v15

    .line 165
    invoke-interface {v9, v15}, Lxmd;->j(I)V

    .line 166
    .line 167
    .line 168
    invoke-interface {v4}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 169
    .line 170
    .line 171
    move-result-object v4

    .line 172
    check-cast v4, Ljava/lang/CharSequence;

    .line 173
    .line 174
    invoke-interface {v9, v4}, Lxmd;->m(Ljava/lang/CharSequence;)V

    .line 175
    .line 176
    .line 177
    invoke-interface {v9}, Lxmd;->p()Lxmb;

    .line 178
    .line 179
    .line 180
    move-result-object v4

    .line 181
    invoke-virtual {v4}, Lxmb;->e()[B

    .line 182
    .line 183
    .line 184
    move-result-object v4

    .line 185
    invoke-static {v4}, Ljava/nio/ByteBuffer;->wrap([B)Ljava/nio/ByteBuffer;

    .line 186
    .line 187
    .line 188
    move-result-object v4

    .line 189
    sget-object v9, Ljava/nio/ByteOrder;->LITTLE_ENDIAN:Ljava/nio/ByteOrder;

    .line 190
    .line 191
    invoke-virtual {v4, v9}, Ljava/nio/ByteBuffer;->order(Ljava/nio/ByteOrder;)Ljava/nio/ByteBuffer;

    .line 192
    .line 193
    .line 194
    move-result-object v4

    .line 195
    invoke-virtual {v4}, Ljava/nio/ByteBuffer;->getLong()J

    .line 196
    .line 197
    .line 198
    move-result-wide v16

    .line 199
    add-long v13, v13, v16

    .line 200
    .line 201
    invoke-virtual {v4}, Ljava/nio/ByteBuffer;->getLong()J

    .line 202
    .line 203
    .line 204
    move-result-wide v16

    .line 205
    add-long v11, v11, v16

    .line 206
    .line 207
    goto :goto_2

    .line 208
    :cond_1
    const/16 v0, 0x10

    .line 209
    .line 210
    invoke-static {v0}, Ljava/nio/ByteBuffer;->allocate(I)Ljava/nio/ByteBuffer;

    .line 211
    .line 212
    .line 213
    move-result-object v4

    .line 214
    sget-object v9, Ljava/nio/ByteOrder;->LITTLE_ENDIAN:Ljava/nio/ByteOrder;

    .line 215
    .line 216
    invoke-virtual {v4, v9}, Ljava/nio/ByteBuffer;->order(Ljava/nio/ByteOrder;)Ljava/nio/ByteBuffer;

    .line 217
    .line 218
    .line 219
    move-result-object v4

    .line 220
    invoke-virtual {v4, v13, v14}, Ljava/nio/ByteBuffer;->putLong(J)Ljava/nio/ByteBuffer;

    .line 221
    .line 222
    .line 223
    move-result-object v4

    .line 224
    invoke-virtual {v4, v11, v12}, Ljava/nio/ByteBuffer;->putLong(J)Ljava/nio/ByteBuffer;

    .line 225
    .line 226
    .line 227
    move-result-object v4

    .line 228
    invoke-virtual {v4}, Ljava/nio/ByteBuffer;->array()[B

    .line 229
    .line 230
    .line 231
    move-result-object v4

    .line 232
    iget-object v9, v7, Lgef;->d:Ljava/util/Map;

    .line 233
    .line 234
    invoke-interface {v9, v10}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 235
    .line 236
    .line 237
    move-result-object v11

    .line 238
    check-cast v11, [B

    .line 239
    .line 240
    if-nez v11, :cond_2

    .line 241
    .line 242
    invoke-virtual {v7, v10}, Lgef;->c(Ljava/util/Locale;)Ljava/io/File;

    .line 243
    .line 244
    .line 245
    move-result-object v11

    .line 246
    invoke-virtual {v7, v10}, Lgef;->d(Ljava/util/Locale;)Ljava/io/File;

    .line 247
    .line 248
    .line 249
    move-result-object v12

    .line 250
    invoke-virtual {v11}, Ljava/io/File;->exists()Z

    .line 251
    .line 252
    .line 253
    move-result v11

    .line 254
    const/16 v16, 0x0

    .line 255
    .line 256
    if-eqz v11, :cond_4

    .line 257
    .line 258
    invoke-virtual {v12}, Ljava/io/File;->exists()Z

    .line 259
    .line 260
    .line 261
    move-result v11

    .line 262
    if-eqz v11, :cond_4

    .line 263
    .line 264
    invoke-virtual {v12}, Ljava/io/File;->length()J

    .line 265
    .line 266
    .line 267
    move-result-wide v13

    .line 268
    const-wide/16 v17, 0x10

    .line 269
    .line 270
    cmp-long v11, v13, v17

    .line 271
    .line 272
    if-nez v11, :cond_4

    .line 273
    .line 274
    new-array v11, v0, [B

    .line 275
    .line 276
    :try_start_0
    new-instance v13, Ljava/io/FileInputStream;

    .line 277
    .line 278
    invoke-direct {v13, v12}, Ljava/io/FileInputStream;-><init>(Ljava/io/File;)V
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 279
    .line 280
    .line 281
    :try_start_1
    invoke-virtual {v13, v11}, Ljava/io/FileInputStream;->read([B)I

    .line 282
    .line 283
    .line 284
    move-result v12

    .line 285
    if-ne v12, v0, :cond_3

    .line 286
    .line 287
    invoke-interface {v9, v10, v11}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 288
    .line 289
    .line 290
    :try_start_2
    invoke-virtual {v13}, Ljava/io/FileInputStream;->close()V

    .line 291
    .line 292
    .line 293
    :cond_2
    move-object/from16 v17, v3

    .line 294
    .line 295
    move-object v3, v8

    .line 296
    goto :goto_6

    .line 297
    :cond_3
    invoke-virtual {v13}, Ljava/io/FileInputStream;->close()V
    :try_end_2
    .catch Ljava/io/IOException; {:try_start_2 .. :try_end_2} :catch_0

    .line 298
    .line 299
    .line 300
    goto :goto_4

    .line 301
    :catchall_0
    move-exception v0

    .line 302
    move-object v9, v0

    .line 303
    :try_start_3
    invoke-virtual {v13}, Ljava/io/FileInputStream;->close()V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 304
    .line 305
    .line 306
    goto :goto_3

    .line 307
    :catchall_1
    move-exception v0

    .line 308
    :try_start_4
    invoke-virtual {v9, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 309
    .line 310
    .line 311
    :goto_3
    throw v9
    :try_end_4
    .catch Ljava/io/IOException; {:try_start_4 .. :try_end_4} :catch_0

    .line 312
    :catch_0
    move-exception v0

    .line 313
    move-object v15, v0

    .line 314
    sget-object v0, Lgef;->a:Lxhg;

    .line 315
    .line 316
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 317
    .line 318
    .line 319
    move-result-object v0

    .line 320
    const/16 v13, 0xb7

    .line 321
    .line 322
    const-string v14, "PersonalLanguageModelUpdater.java"

    .line 323
    .line 324
    const-string v9, "Failed to read personal LM fingerprint for %s"

    .line 325
    .line 326
    const-string v11, "com/google/android/apps/inputmethod/libs/delight5/personaldictionary/PersonalLanguageModelUpdater"

    .line 327
    .line 328
    const-string v12, "getFingerprintForLocale"

    .line 329
    .line 330
    move-object/from16 v17, v3

    .line 331
    .line 332
    move-object v3, v8

    .line 333
    move-object v8, v0

    .line 334
    invoke-static/range {v8 .. v15}, La;->cl(Lxhu;Ljava/lang/String;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 335
    .line 336
    .line 337
    goto :goto_5

    .line 338
    :cond_4
    :goto_4
    move-object/from16 v17, v3

    .line 339
    .line 340
    move-object v3, v8

    .line 341
    :goto_5
    move-object/from16 v11, v16

    .line 342
    .line 343
    :goto_6
    if-eqz v11, :cond_6

    .line 344
    .line 345
    invoke-static {v4, v11}, Ljava/util/Arrays;->equals([B[B)Z

    .line 346
    .line 347
    .line 348
    move-result v0

    .line 349
    if-eqz v0, :cond_6

    .line 350
    .line 351
    iget-object v0, v7, Lgef;->c:Ljava/util/Map;

    .line 352
    .line 353
    invoke-interface {v0, v10}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z

    .line 354
    .line 355
    .line 356
    move-result v4

    .line 357
    if-nez v4, :cond_5

    .line 358
    .line 359
    new-instance v4, Ljava/util/HashMap;

    .line 360
    .line 361
    iget-object v3, v3, Lgec;->a:Ljava/util/Map;

    .line 362
    .line 363
    invoke-direct {v4, v3}, Ljava/util/HashMap;-><init>(Ljava/util/Map;)V

    .line 364
    .line 365
    .line 366
    invoke-interface {v0, v10, v4}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 367
    .line 368
    .line 369
    const/4 v6, 0x1

    .line 370
    :cond_5
    invoke-interface {v2, v10}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 371
    .line 372
    .line 373
    goto :goto_8

    .line 374
    :cond_6
    new-instance v0, Lgee;

    .line 375
    .line 376
    invoke-direct {v0, v3}, Lgee;-><init>(Lgec;)V

    .line 377
    .line 378
    .line 379
    iget-object v8, v7, Lgef;->b:Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;

    .line 380
    .line 381
    invoke-virtual {v7, v10}, Lgef;->a(Ljava/util/Locale;)Lzin;

    .line 382
    .line 383
    .line 384
    move-result-object v9

    .line 385
    invoke-virtual {v0, v8, v9}, Lgbt;->b(Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;Lzin;)Z

    .line 386
    .line 387
    .line 388
    move-result v0

    .line 389
    or-int/2addr v5, v0

    .line 390
    iget-object v8, v7, Lgef;->c:Ljava/util/Map;

    .line 391
    .line 392
    new-instance v9, Ljava/util/HashMap;

    .line 393
    .line 394
    iget-object v3, v3, Lgec;->a:Ljava/util/Map;

    .line 395
    .line 396
    invoke-direct {v9, v3}, Ljava/util/HashMap;-><init>(Ljava/util/Map;)V

    .line 397
    .line 398
    .line 399
    invoke-interface {v8, v10, v9}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 400
    .line 401
    .line 402
    if-eqz v0, :cond_7

    .line 403
    .line 404
    iget-object v0, v7, Lgef;->d:Ljava/util/Map;

    .line 405
    .line 406
    invoke-interface {v0, v10, v4}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 407
    .line 408
    .line 409
    :try_start_5
    new-instance v3, Ljava/io/FileOutputStream;

    .line 410
    .line 411
    invoke-virtual {v7, v10}, Lgef;->d(Ljava/util/Locale;)Ljava/io/File;

    .line 412
    .line 413
    .line 414
    move-result-object v0

    .line 415
    invoke-direct {v3, v0}, Ljava/io/FileOutputStream;-><init>(Ljava/io/File;)V
    :try_end_5
    .catch Ljava/io/IOException; {:try_start_5 .. :try_end_5} :catch_1

    .line 416
    .line 417
    .line 418
    :try_start_6
    invoke-virtual {v3, v4}, Ljava/io/FileOutputStream;->write([B)V
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_2

    .line 419
    .line 420
    .line 421
    :try_start_7
    invoke-virtual {v3}, Ljava/io/FileOutputStream;->close()V
    :try_end_7
    .catch Ljava/io/IOException; {:try_start_7 .. :try_end_7} :catch_1

    .line 422
    .line 423
    .line 424
    goto :goto_8

    .line 425
    :catchall_2
    move-exception v0

    .line 426
    move-object v4, v0

    .line 427
    :try_start_8
    invoke-virtual {v3}, Ljava/io/FileOutputStream;->close()V
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_3

    .line 428
    .line 429
    .line 430
    goto :goto_7

    .line 431
    :catchall_3
    move-exception v0

    .line 432
    :try_start_9
    invoke-virtual {v4, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 433
    .line 434
    .line 435
    :goto_7
    throw v4
    :try_end_9
    .catch Ljava/io/IOException; {:try_start_9 .. :try_end_9} :catch_1

    .line 436
    :catch_1
    move-exception v0

    .line 437
    move-object v15, v0

    .line 438
    sget-object v0, Lgef;->a:Lxhg;

    .line 439
    .line 440
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 441
    .line 442
    .line 443
    move-result-object v8

    .line 444
    const/16 v13, 0xc0

    .line 445
    .line 446
    const-string v14, "PersonalLanguageModelUpdater.java"

    .line 447
    .line 448
    const-string v9, "Failed to write personal LM fingerprint for %s"

    .line 449
    .line 450
    const-string v11, "com/google/android/apps/inputmethod/libs/delight5/personaldictionary/PersonalLanguageModelUpdater"

    .line 451
    .line 452
    const-string v12, "writeFingerprintToDisk"

    .line 453
    .line 454
    invoke-static/range {v8 .. v15}, La;->cl(Lxhu;Ljava/lang/String;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 455
    .line 456
    .line 457
    :cond_7
    :goto_8
    move-object/from16 v3, v17

    .line 458
    .line 459
    goto/16 :goto_0

    .line 460
    .line 461
    :cond_8
    if-nez v5, :cond_9

    .line 462
    .line 463
    if-eqz v6, :cond_b

    .line 464
    .line 465
    :cond_9
    invoke-interface {v2}, Ljava/util/List;->size()I

    .line 466
    .line 467
    .line 468
    move-result v0

    .line 469
    const/4 v4, 0x0

    .line 470
    :goto_9
    if-ge v4, v0, :cond_a

    .line 471
    .line 472
    invoke-interface {v2, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 473
    .line 474
    .line 475
    move-result-object v3

    .line 476
    check-cast v3, Ljava/util/Locale;

    .line 477
    .line 478
    iget-object v5, v7, Lgef;->b:Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;

    .line 479
    .line 480
    invoke-virtual {v7, v3}, Lgef;->a(Ljava/util/Locale;)Lzin;

    .line 481
    .line 482
    .line 483
    move-result-object v3

    .line 484
    invoke-virtual {v5, v3}, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;->H(Lzin;)V

    .line 485
    .line 486
    .line 487
    add-int/lit8 v4, v4, 0x1

    .line 488
    .line 489
    goto :goto_9

    .line 490
    :cond_a
    iget-object v0, v7, Lgef;->b:Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;

    .line 491
    .line 492
    iget-object v2, v0, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;->s:Lwyx;

    .line 493
    .line 494
    invoke-virtual {v7, v2}, Lgef;->b(Ljava/util/List;)Lzjl;

    .line 495
    .line 496
    .line 497
    move-result-object v2

    .line 498
    iget-object v0, v0, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;->k:Lgba;

    .line 499
    .line 500
    invoke-virtual {v0, v2}, Lgba;->d(Lzjl;)Lycb;

    .line 501
    .line 502
    .line 503
    :cond_b
    iget-object v0, v1, Lged;->d:Ljava/util/Map;

    .line 504
    .line 505
    invoke-interface {v0}, Ljava/util/Map;->clear()V

    .line 506
    .line 507
    .line 508
    iget-object v0, v1, Lged;->e:Ljava/util/Set;

    .line 509
    .line 510
    invoke-interface {v0}, Ljava/util/Set;->clear()V

    .line 511
    .line 512
    .line 513
    return-void
.end method

.method public final d([Ljava/lang/Object;)V
    .locals 8

    .line 1
    invoke-static {p1}, Lnqz;->x([Ljava/lang/Object;)Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    sget-object v1, Lskw;->d:Lskw;

    .line 6
    .line 7
    :try_start_0
    invoke-static {v0}, Lskw;->f(Ljava/lang/String;)Lskw;

    .line 8
    .line 9
    .line 10
    move-result-object v1
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0

    .line 11
    goto :goto_0

    .line 12
    :catch_0
    move-exception v0

    .line 13
    move-object v7, v0

    .line 14
    sget-object v0, Lged;->a:Lxhg;

    .line 15
    .line 16
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 17
    .line 18
    .line 19
    move-result-object v2

    .line 20
    const/16 v5, 0xae

    .line 21
    .line 22
    const-string v6, "PersonalDictionaryDataHandler.java"

    .line 23
    .line 24
    const-string v3, "com/google/android/apps/inputmethod/libs/delight5/personaldictionary/PersonalDictionaryDataHandler"

    .line 25
    .line 26
    const-string v4, "handleOneRecord"

    .line 27
    .line 28
    invoke-static/range {v2 .. v7}, Ldkc;->g(Lxhu;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 29
    .line 30
    .line 31
    :goto_0
    sget-object v0, Lskw;->d:Lskw;

    .line 32
    .line 33
    invoke-virtual {v0, v1}, Lskw;->equals(Ljava/lang/Object;)Z

    .line 34
    .line 35
    .line 36
    move-result v0

    .line 37
    if-nez v0, :cond_0

    .line 38
    .line 39
    iget-object v0, p0, Lged;->e:Ljava/util/Set;

    .line 40
    .line 41
    invoke-virtual {v1, v0}, Lskw;->j(Ljava/util/Collection;)Lskw;

    .line 42
    .line 43
    .line 44
    move-result-object v0

    .line 45
    if-eqz v0, :cond_4

    .line 46
    .line 47
    iget-object v1, p0, Lged;->d:Ljava/util/Map;

    .line 48
    .line 49
    invoke-virtual {v0}, Lskw;->t()Ljava/util/Locale;

    .line 50
    .line 51
    .line 52
    move-result-object v0

    .line 53
    invoke-interface {v1, v0}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 54
    .line 55
    .line 56
    move-result-object v0

    .line 57
    check-cast v0, Lgec;

    .line 58
    .line 59
    goto :goto_1

    .line 60
    :cond_0
    const/4 v0, 0x0

    .line 61
    :goto_1
    invoke-static {p1}, Lnqz;->z([Ljava/lang/Object;)Ljava/lang/String;

    .line 62
    .line 63
    .line 64
    move-result-object v1

    .line 65
    if-eqz v1, :cond_4

    .line 66
    .line 67
    invoke-virtual {v1}, Ljava/lang/String;->length()I

    .line 68
    .line 69
    .line 70
    move-result v2

    .line 71
    const/16 v3, 0x100

    .line 72
    .line 73
    if-gt v2, v3, :cond_4

    .line 74
    .line 75
    if-eqz v0, :cond_1

    .line 76
    .line 77
    invoke-virtual {v0, v1}, Lgec;->b(Ljava/lang/String;)V

    .line 78
    .line 79
    .line 80
    goto :goto_3

    .line 81
    :cond_1
    iget-object v2, p0, Lged;->d:Ljava/util/Map;

    .line 82
    .line 83
    invoke-interface {v2}, Ljava/util/Map;->values()Ljava/util/Collection;

    .line 84
    .line 85
    .line 86
    move-result-object v2

    .line 87
    invoke-interface {v2}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 88
    .line 89
    .line 90
    move-result-object v2

    .line 91
    :goto_2
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 92
    .line 93
    .line 94
    move-result v4

    .line 95
    if-eqz v4, :cond_2

    .line 96
    .line 97
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 98
    .line 99
    .line 100
    move-result-object v4

    .line 101
    check-cast v4, Lgec;

    .line 102
    .line 103
    invoke-virtual {v4, v1}, Lgec;->b(Ljava/lang/String;)V

    .line 104
    .line 105
    .line 106
    goto :goto_2

    .line 107
    :cond_2
    :goto_3
    invoke-static {p1}, Lnqz;->y([Ljava/lang/Object;)Ljava/lang/String;

    .line 108
    .line 109
    .line 110
    move-result-object p1

    .line 111
    if-eqz p1, :cond_4

    .line 112
    .line 113
    invoke-virtual {p1}, Ljava/lang/String;->length()I

    .line 114
    .line 115
    .line 116
    move-result v2

    .line 117
    if-gt v2, v3, :cond_4

    .line 118
    .line 119
    if-eqz v0, :cond_3

    .line 120
    .line 121
    invoke-virtual {v0, p1, v1}, Lgec;->a(Ljava/lang/String;Ljava/lang/String;)V

    .line 122
    .line 123
    .line 124
    goto :goto_5

    .line 125
    :cond_3
    iget-object p0, p0, Lged;->d:Ljava/util/Map;

    .line 126
    .line 127
    invoke-interface {p0}, Ljava/util/Map;->values()Ljava/util/Collection;

    .line 128
    .line 129
    .line 130
    move-result-object p0

    .line 131
    invoke-interface {p0}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 132
    .line 133
    .line 134
    move-result-object p0

    .line 135
    :goto_4
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 136
    .line 137
    .line 138
    move-result v0

    .line 139
    if-eqz v0, :cond_4

    .line 140
    .line 141
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 142
    .line 143
    .line 144
    move-result-object v0

    .line 145
    check-cast v0, Lgec;

    .line 146
    .line 147
    invoke-virtual {v0, p1, v1}, Lgec;->a(Ljava/lang/String;Ljava/lang/String;)V

    .line 148
    .line 149
    .line 150
    goto :goto_4

    .line 151
    :cond_4
    :goto_5
    return-void
.end method

.method public final g()V
    .locals 7

    .line 1
    iget-object v0, p0, Lged;->e:Ljava/util/Set;

    .line 2
    .line 3
    invoke-interface {v0}, Ljava/util/Set;->clear()V

    .line 4
    .line 5
    .line 6
    invoke-static {}, Lphn;->a()Lwyx;

    .line 7
    .line 8
    .line 9
    move-result-object v1

    .line 10
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 11
    .line 12
    .line 13
    move-result v2

    .line 14
    const/4 v3, 0x0

    .line 15
    :goto_0
    if-ge v3, v2, :cond_1

    .line 16
    .line 17
    invoke-interface {v1, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object v4

    .line 21
    check-cast v4, Lpho;

    .line 22
    .line 23
    sget-object v5, Lged;->b:Lxaf;

    .line 24
    .line 25
    invoke-interface {v4}, Lpho;->h()Lskw;

    .line 26
    .line 27
    .line 28
    move-result-object v6

    .line 29
    iget-object v6, v6, Lskw;->g:Ljava/lang/String;

    .line 30
    .line 31
    invoke-virtual {v5, v6}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 32
    .line 33
    .line 34
    move-result v5

    .line 35
    if-nez v5, :cond_0

    .line 36
    .line 37
    sget-object v5, Lged;->c:Lxaf;

    .line 38
    .line 39
    invoke-interface {v4}, Lpho;->q()Ljava/lang/String;

    .line 40
    .line 41
    .line 42
    move-result-object v6

    .line 43
    invoke-virtual {v5, v6}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 44
    .line 45
    .line 46
    move-result v5

    .line 47
    if-nez v5, :cond_0

    .line 48
    .line 49
    invoke-interface {v4}, Lpho;->h()Lskw;

    .line 50
    .line 51
    .line 52
    move-result-object v4

    .line 53
    invoke-interface {v0, v4}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 54
    .line 55
    .line 56
    :cond_0
    add-int/lit8 v3, v3, 0x1

    .line 57
    .line 58
    goto :goto_0

    .line 59
    :cond_1
    sget-object v1, Lged;->a:Lxhg;

    .line 60
    .line 61
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 62
    .line 63
    .line 64
    move-result-object v1

    .line 65
    check-cast v1, Lxhd;

    .line 66
    .line 67
    const/16 v2, 0x95

    .line 68
    .line 69
    const-string v3, "PersonalDictionaryDataHandler.java"

    .line 70
    .line 71
    const-string v4, "com/google/android/apps/inputmethod/libs/delight5/personaldictionary/PersonalDictionaryDataHandler"

    .line 72
    .line 73
    const-string v5, "beginProcess"

    .line 74
    .line 75
    invoke-interface {v1, v4, v5, v2, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 76
    .line 77
    .line 78
    move-result-object v1

    .line 79
    check-cast v1, Lxhd;

    .line 80
    .line 81
    const-string v2, "LanguageTags = %s"

    .line 82
    .line 83
    invoke-interface {v1, v2, v0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 84
    .line 85
    .line 86
    iget-object p0, p0, Lged;->d:Ljava/util/Map;

    .line 87
    .line 88
    invoke-interface {p0}, Ljava/util/Map;->clear()V

    .line 89
    .line 90
    .line 91
    invoke-interface {v0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 92
    .line 93
    .line 94
    move-result-object v0

    .line 95
    :goto_1
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 96
    .line 97
    .line 98
    move-result v1

    .line 99
    if-eqz v1, :cond_3

    .line 100
    .line 101
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 102
    .line 103
    .line 104
    move-result-object v1

    .line 105
    check-cast v1, Lskw;

    .line 106
    .line 107
    invoke-virtual {v1}, Lskw;->t()Ljava/util/Locale;

    .line 108
    .line 109
    .line 110
    move-result-object v1

    .line 111
    sget-object v2, Ljava/util/Locale;->ROOT:Ljava/util/Locale;

    .line 112
    .line 113
    invoke-virtual {v2, v1}, Ljava/util/Locale;->equals(Ljava/lang/Object;)Z

    .line 114
    .line 115
    .line 116
    move-result v2

    .line 117
    if-nez v2, :cond_2

    .line 118
    .line 119
    new-instance v2, Lgec;

    .line 120
    .line 121
    invoke-direct {v2, v1}, Lgec;-><init>(Ljava/util/Locale;)V

    .line 122
    .line 123
    .line 124
    invoke-interface {p0, v1, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 125
    .line 126
    .line 127
    :cond_2
    goto :goto_1

    .line 128
    :cond_3
    return-void
.end method
