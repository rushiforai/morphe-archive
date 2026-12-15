.class public final Limq;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static final a:Lxhg;

.field private static final b:Ljava/lang/Object;


# instance fields
.field private final c:Ljava/io/File;

.field private final d:Limz;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/mozc/session/MozcUserDictionaryImporter"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Limq;->a:Lxhg;

    .line 8
    .line 9
    new-instance v0, Ljava/lang/Object;

    .line 10
    .line 11
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 12
    .line 13
    .line 14
    sput-object v0, Limq;->b:Ljava/lang/Object;

    .line 15
    .line 16
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Limz;)V
    .locals 2

    .line 1
    invoke-virtual {p1}, Landroid/content/Context;->getApplicationInfo()Landroid/content/pm/ApplicationInfo;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    iget-object p1, p1, Landroid/content/pm/ApplicationInfo;->dataDir:Ljava/lang/String;

    .line 6
    .line 7
    const-string v0, ".mozc"

    .line 8
    .line 9
    const-string v1, "user_dictionary.db"

    .line 10
    .line 11
    filled-new-array {v0, v1}, [Ljava/lang/String;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    invoke-static {p1, v0}, Lj$/nio/file/Paths;->get(Ljava/lang/String;[Ljava/lang/String;)Lj$/nio/file/Path;

    .line 16
    .line 17
    .line 18
    move-result-object p1

    .line 19
    invoke-interface {p1}, Lj$/nio/file/Path;->toFile()Ljava/io/File;

    .line 20
    .line 21
    .line 22
    move-result-object p1

    .line 23
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 24
    .line 25
    .line 26
    iput-object p1, p0, Limq;->c:Ljava/io/File;

    .line 27
    .line 28
    iput-object p2, p0, Limq;->d:Limz;

    .line 29
    .line 30
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/String;Ljava/util/List;)V
    .locals 13

    .line 1
    sget-object v0, Limq;->a:Lxhg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lxhd;

    .line 8
    .line 9
    const-string v1, "com/google/android/apps/inputmethod/libs/mozc/session/MozcUserDictionaryImporter"

    .line 10
    .line 11
    const-string v2, "importUserDictionary"

    .line 12
    .line 13
    const-string v3, "MozcUserDictionaryImporter.java"

    .line 14
    .line 15
    const/16 v4, 0x54

    .line 16
    .line 17
    invoke-interface {v0, v1, v2, v4, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    check-cast v0, Lxhd;

    .line 22
    .line 23
    move-object v1, p2

    .line 24
    check-cast v1, Lxed;

    .line 25
    .line 26
    iget v1, v1, Lxed;->d:I

    .line 27
    .line 28
    const-string v2, "Start importUserDictionary(): %s (%d entries)"

    .line 29
    .line 30
    invoke-interface {v0, v2, p1, v1}, Lxhd;->G(Ljava/lang/String;Ljava/lang/Object;I)V

    .line 31
    .line 32
    .line 33
    sget-object v1, Limq;->b:Ljava/lang/Object;

    .line 34
    .line 35
    monitor-enter v1

    .line 36
    :try_start_0
    const-string v10, "MozcUserDictionaryImporter.java"

    .line 37
    .line 38
    sget-object v0, Lmmd;->a:Lmmd;

    .line 39
    .line 40
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 41
    .line 42
    .line 43
    move-result-object v2

    .line 44
    iget-object v0, p0, Limq;->c:Ljava/io/File;

    .line 45
    .line 46
    invoke-virtual {v0}, Ljava/io/File;->exists()Z

    .line 47
    .line 48
    .line 49
    move-result v4
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_4

    .line 50
    const/4 v12, 0x0

    .line 51
    if-eqz v4, :cond_0

    .line 52
    .line 53
    :try_start_1
    new-instance v4, Ljava/io/FileInputStream;

    .line 54
    .line 55
    invoke-direct {v4, v0}, Ljava/io/FileInputStream;-><init>(Ljava/io/File;)V
    :try_end_1
    .catch Ljava/io/IOException; {:try_start_1 .. :try_end_1} :catch_0
    .catchall {:try_start_1 .. :try_end_1} :catchall_4

    .line 56
    .line 57
    .line 58
    :try_start_2
    invoke-static {}, Laawt;->a()Laawt;

    .line 59
    .line 60
    .line 61
    move-result-object v0

    .line 62
    invoke-virtual {v2, v4, v0}, Laavo;->F(Ljava/io/InputStream;Laawt;)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 63
    .line 64
    .line 65
    :try_start_3
    invoke-virtual {v4}, Ljava/io/FileInputStream;->close()V
    :try_end_3
    .catch Ljava/io/IOException; {:try_start_3 .. :try_end_3} :catch_0
    .catchall {:try_start_3 .. :try_end_3} :catchall_4

    .line 66
    .line 67
    .line 68
    goto :goto_1

    .line 69
    :catchall_0
    move-exception v0

    .line 70
    move-object v5, v0

    .line 71
    :try_start_4
    invoke-virtual {v4}, Ljava/io/FileInputStream;->close()V
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 72
    .line 73
    .line 74
    goto :goto_0

    .line 75
    :catchall_1
    move-exception v0

    .line 76
    :try_start_5
    invoke-virtual {v5, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 77
    .line 78
    .line 79
    :goto_0
    throw v5
    :try_end_5
    .catch Ljava/io/IOException; {:try_start_5 .. :try_end_5} :catch_0
    .catchall {:try_start_5 .. :try_end_5} :catchall_4

    .line 80
    :catch_0
    move-exception v0

    .line 81
    move-object v11, v0

    .line 82
    :try_start_6
    sget-object v0, Limq;->a:Lxhg;

    .line 83
    .line 84
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 85
    .line 86
    .line 87
    move-result-object v4

    .line 88
    const-string v7, "com/google/android/apps/inputmethod/libs/mozc/session/MozcUserDictionaryImporter"

    .line 89
    .line 90
    const-string v8, "updateUserDictionaryFile"

    .line 91
    .line 92
    const-string v5, "Failed to load existing user dictionary storage: %s"

    .line 93
    .line 94
    iget-object v0, p0, Limq;->c:Ljava/io/File;

    .line 95
    .line 96
    invoke-virtual {v0}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 97
    .line 98
    .line 99
    move-result-object v6

    .line 100
    const/16 v9, 0x65

    .line 101
    .line 102
    invoke-static/range {v4 .. v11}, La;->cl(Lxhu;Ljava/lang/String;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 103
    .line 104
    .line 105
    invoke-virtual {v2}, Laawz;->R()V

    .line 106
    .line 107
    .line 108
    :cond_0
    :goto_1
    iget-object v0, v2, Laawz;->b:Laaxe;

    .line 109
    .line 110
    check-cast v0, Lmmd;

    .line 111
    .line 112
    iget-object v0, v0, Lmmd;->b:Laaxu;

    .line 113
    .line 114
    invoke-interface {v0}, Laaxu;->size()I

    .line 115
    .line 116
    .line 117
    move-result v0

    .line 118
    if-ge v12, v0, :cond_1

    .line 119
    .line 120
    invoke-virtual {v2, v12}, Laawz;->as(I)Lmmc;

    .line 121
    .line 122
    .line 123
    move-result-object v0

    .line 124
    iget-object v0, v0, Lmmc;->c:Ljava/lang/String;

    .line 125
    .line 126
    invoke-virtual {p1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 127
    .line 128
    .line 129
    move-result v0

    .line 130
    if-nez v0, :cond_2

    .line 131
    .line 132
    add-int/lit8 v12, v12, 0x1

    .line 133
    .line 134
    goto :goto_1

    .line 135
    :cond_1
    const/4 v12, -0x1

    .line 136
    :cond_2
    invoke-interface {p2}, Ljava/util/List;->isEmpty()Z

    .line 137
    .line 138
    .line 139
    move-result v0

    .line 140
    if-eqz v0, :cond_3

    .line 141
    .line 142
    if-ltz v12, :cond_8

    .line 143
    .line 144
    invoke-virtual {v2}, Laawz;->O()V

    .line 145
    .line 146
    .line 147
    iget-object p2, v2, Laawz;->b:Laaxe;

    .line 148
    .line 149
    check-cast p2, Lmmd;

    .line 150
    .line 151
    invoke-virtual {p2}, Lmmd;->b()V

    .line 152
    .line 153
    .line 154
    iget-object p2, p2, Lmmd;->b:Laaxu;

    .line 155
    .line 156
    invoke-interface {p2, v12}, Laaxu;->remove(I)Ljava/lang/Object;

    .line 157
    .line 158
    .line 159
    goto :goto_2

    .line 160
    :cond_3
    sget-object v0, Lmmc;->a:Lmmc;

    .line 161
    .line 162
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 163
    .line 164
    .line 165
    move-result-object v0

    .line 166
    invoke-virtual {v0}, Laawz;->O()V

    .line 167
    .line 168
    .line 169
    iget-object v4, v0, Laawz;->b:Laaxe;

    .line 170
    .line 171
    check-cast v4, Lmmc;

    .line 172
    .line 173
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 174
    .line 175
    .line 176
    iget v5, v4, Lmmc;->b:I

    .line 177
    .line 178
    or-int/lit8 v5, v5, 0x2

    .line 179
    .line 180
    iput v5, v4, Lmmc;->b:I

    .line 181
    .line 182
    iput-object p1, v4, Lmmc;->c:Ljava/lang/String;

    .line 183
    .line 184
    invoke-static {p2}, Lxaf;->n(Ljava/util/Collection;)Lxaf;

    .line 185
    .line 186
    .line 187
    move-result-object p2

    .line 188
    invoke-virtual {v0}, Laawz;->O()V

    .line 189
    .line 190
    .line 191
    iget-object v4, v0, Laawz;->b:Laaxe;

    .line 192
    .line 193
    check-cast v4, Lmmc;

    .line 194
    .line 195
    iget-object v5, v4, Lmmc;->d:Laaxu;

    .line 196
    .line 197
    invoke-interface {v5}, Laaxu;->c()Z

    .line 198
    .line 199
    .line 200
    move-result v6

    .line 201
    if-nez v6, :cond_4

    .line 202
    .line 203
    invoke-static {v5}, Laaxe;->E(Laaxu;)Laaxu;

    .line 204
    .line 205
    .line 206
    move-result-object v5

    .line 207
    iput-object v5, v4, Lmmc;->d:Laaxu;

    .line 208
    .line 209
    :cond_4
    iget-object v4, v4, Lmmc;->d:Laaxu;

    .line 210
    .line 211
    invoke-static {p2, v4}, Laavo;->C(Ljava/lang/Iterable;Ljava/util/List;)V

    .line 212
    .line 213
    .line 214
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 215
    .line 216
    .line 217
    move-result-object p2

    .line 218
    check-cast p2, Lmmc;

    .line 219
    .line 220
    if-ltz v12, :cond_5

    .line 221
    .line 222
    invoke-virtual {v2, v12}, Laawz;->as(I)Lmmc;

    .line 223
    .line 224
    .line 225
    move-result-object v0

    .line 226
    iget-object v0, v0, Lmmc;->d:Laaxu;

    .line 227
    .line 228
    iget-object v4, p2, Lmmc;->d:Laaxu;

    .line 229
    .line 230
    invoke-interface {v0, v4}, Ljava/util/List;->equals(Ljava/lang/Object;)Z

    .line 231
    .line 232
    .line 233
    move-result v0

    .line 234
    if-nez v0, :cond_8

    .line 235
    .line 236
    invoke-virtual {v2}, Laawz;->O()V

    .line 237
    .line 238
    .line 239
    iget-object v0, v2, Laawz;->b:Laaxe;

    .line 240
    .line 241
    check-cast v0, Lmmd;

    .line 242
    .line 243
    invoke-static {p2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 244
    .line 245
    .line 246
    invoke-virtual {v0}, Lmmd;->b()V

    .line 247
    .line 248
    .line 249
    iget-object v0, v0, Lmmd;->b:Laaxu;

    .line 250
    .line 251
    invoke-interface {v0, v12, p2}, Laaxu;->set(ILjava/lang/Object;)Ljava/lang/Object;

    .line 252
    .line 253
    .line 254
    goto :goto_2

    .line 255
    :cond_5
    invoke-virtual {v2}, Laawz;->O()V

    .line 256
    .line 257
    .line 258
    iget-object v0, v2, Laawz;->b:Laaxe;

    .line 259
    .line 260
    check-cast v0, Lmmd;

    .line 261
    .line 262
    invoke-static {p2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 263
    .line 264
    .line 265
    invoke-virtual {v0}, Lmmd;->b()V

    .line 266
    .line 267
    .line 268
    iget-object v0, v0, Lmmd;->b:Laaxu;

    .line 269
    .line 270
    invoke-interface {v0, p2}, Laaxu;->add(Ljava/lang/Object;)Z

    .line 271
    .line 272
    .line 273
    :goto_2
    iget-object p2, p0, Limq;->c:Ljava/io/File;

    .line 274
    .line 275
    invoke-virtual {p2}, Ljava/io/File;->getParentFile()Ljava/io/File;

    .line 276
    .line 277
    .line 278
    move-result-object v0

    .line 279
    if-eqz v0, :cond_6

    .line 280
    .line 281
    invoke-virtual {v0}, Ljava/io/File;->exists()Z

    .line 282
    .line 283
    .line 284
    move-result v4

    .line 285
    if-nez v4, :cond_6

    .line 286
    .line 287
    invoke-virtual {v0}, Ljava/io/File;->mkdirs()Z

    .line 288
    .line 289
    .line 290
    move-result v4

    .line 291
    if-nez v4, :cond_6

    .line 292
    .line 293
    sget-object p0, Limq;->a:Lxhg;

    .line 294
    .line 295
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 296
    .line 297
    .line 298
    move-result-object p0

    .line 299
    check-cast p0, Lxhd;

    .line 300
    .line 301
    const-string p1, "com/google/android/apps/inputmethod/libs/mozc/session/MozcUserDictionaryImporter"

    .line 302
    .line 303
    const-string p2, "updateUserDictionaryFile"

    .line 304
    .line 305
    const/16 v2, 0x93

    .line 306
    .line 307
    invoke-interface {p0, p1, p2, v2, v10}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 308
    .line 309
    .line 310
    move-result-object p0

    .line 311
    check-cast p0, Lxhd;

    .line 312
    .line 313
    const-string p1, "Failed to create user profile directory: %s"

    .line 314
    .line 315
    invoke-virtual {v0}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 316
    .line 317
    .line 318
    move-result-object p2

    .line 319
    invoke-interface {p0, p1, p2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 320
    .line 321
    .line 322
    goto/16 :goto_4

    .line 323
    .line 324
    :cond_6
    new-instance v12, Ljava/io/File;

    .line 325
    .line 326
    invoke-virtual {p2}, Ljava/io/File;->getPath()Ljava/lang/String;

    .line 327
    .line 328
    .line 329
    move-result-object p2

    .line 330
    const-string v0, ".tmp"

    .line 331
    .line 332
    invoke-static {p2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 333
    .line 334
    .line 335
    move-result-object p2

    .line 336
    invoke-virtual {p2, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 337
    .line 338
    .line 339
    move-result-object p2

    .line 340
    invoke-direct {v12, p2}, Ljava/io/File;-><init>(Ljava/lang/String;)V
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_4

    .line 341
    .line 342
    .line 343
    :try_start_7
    new-instance p2, Ljava/io/FileOutputStream;

    .line 344
    .line 345
    invoke-direct {p2, v12}, Ljava/io/FileOutputStream;-><init>(Ljava/io/File;)V
    :try_end_7
    .catch Ljava/io/IOException; {:try_start_7 .. :try_end_7} :catch_1
    .catchall {:try_start_7 .. :try_end_7} :catchall_4

    .line 346
    .line 347
    .line 348
    :try_start_8
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 349
    .line 350
    .line 351
    move-result-object v0

    .line 352
    check-cast v0, Lmmd;

    .line 353
    .line 354
    invoke-virtual {v0, p2}, Laavp;->i(Ljava/io/OutputStream;)V
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_2

    .line 355
    .line 356
    .line 357
    :try_start_9
    invoke-virtual {p2}, Ljava/io/FileOutputStream;->close()V
    :try_end_9
    .catch Ljava/io/IOException; {:try_start_9 .. :try_end_9} :catch_1
    .catchall {:try_start_9 .. :try_end_9} :catchall_4

    .line 358
    .line 359
    .line 360
    :try_start_a
    iget-object p2, p0, Limq;->c:Ljava/io/File;

    .line 361
    .line 362
    invoke-virtual {v12, p2}, Ljava/io/File;->renameTo(Ljava/io/File;)Z

    .line 363
    .line 364
    .line 365
    move-result v0

    .line 366
    if-nez v0, :cond_7

    .line 367
    .line 368
    sget-object p0, Limq;->a:Lxhg;

    .line 369
    .line 370
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 371
    .line 372
    .line 373
    move-result-object p0

    .line 374
    check-cast p0, Lxhd;

    .line 375
    .line 376
    const-string p1, "com/google/android/apps/inputmethod/libs/mozc/session/MozcUserDictionaryImporter"

    .line 377
    .line 378
    const-string v0, "updateUserDictionaryFile"

    .line 379
    .line 380
    const/16 v2, 0xa4

    .line 381
    .line 382
    invoke-interface {p0, p1, v0, v2, v10}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 383
    .line 384
    .line 385
    move-result-object p0

    .line 386
    check-cast p0, Lxhd;

    .line 387
    .line 388
    const-string p1, "Failed to rename %s to %s"

    .line 389
    .line 390
    invoke-virtual {v12}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 391
    .line 392
    .line 393
    move-result-object v0

    .line 394
    invoke-virtual {p2}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 395
    .line 396
    .line 397
    move-result-object p2

    .line 398
    invoke-interface {p0, p1, v0, p2}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 399
    .line 400
    .line 401
    invoke-virtual {v12}, Ljava/io/File;->delete()Z

    .line 402
    .line 403
    .line 404
    goto :goto_4

    .line 405
    :cond_7
    monitor-exit v1
    :try_end_a
    .catchall {:try_start_a .. :try_end_a} :catchall_4

    .line 406
    iget-object p0, p0, Limq;->d:Limz;

    .line 407
    .line 408
    invoke-virtual {p0}, Limz;->h()V

    .line 409
    .line 410
    .line 411
    sget-object p0, Limq;->a:Lxhg;

    .line 412
    .line 413
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 414
    .line 415
    .line 416
    move-result-object p0

    .line 417
    check-cast p0, Lxhd;

    .line 418
    .line 419
    const-string p2, "com/google/android/apps/inputmethod/libs/mozc/session/MozcUserDictionaryImporter"

    .line 420
    .line 421
    const-string v0, "importUserDictionary"

    .line 422
    .line 423
    const/16 v1, 0x5c

    .line 424
    .line 425
    invoke-interface {p0, p2, v0, v1, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 426
    .line 427
    .line 428
    move-result-object p0

    .line 429
    check-cast p0, Lxhd;

    .line 430
    .line 431
    const-string p2, "Finished importUserDictionary(): %s"

    .line 432
    .line 433
    invoke-interface {p0, p2, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 434
    .line 435
    .line 436
    goto :goto_5

    .line 437
    :catchall_2
    move-exception v0

    .line 438
    move-object p0, v0

    .line 439
    :try_start_b
    invoke-virtual {p2}, Ljava/io/FileOutputStream;->close()V
    :try_end_b
    .catchall {:try_start_b .. :try_end_b} :catchall_3

    .line 440
    .line 441
    .line 442
    goto :goto_3

    .line 443
    :catchall_3
    move-exception v0

    .line 444
    move-object p1, v0

    .line 445
    :try_start_c
    invoke-virtual {p0, p1}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 446
    .line 447
    .line 448
    :goto_3
    throw p0
    :try_end_c
    .catch Ljava/io/IOException; {:try_start_c .. :try_end_c} :catch_1
    .catchall {:try_start_c .. :try_end_c} :catchall_4

    .line 449
    :catch_1
    move-exception v0

    .line 450
    move-object p0, v0

    .line 451
    move-object v11, p0

    .line 452
    :try_start_d
    sget-object p0, Limq;->a:Lxhg;

    .line 453
    .line 454
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 455
    .line 456
    .line 457
    move-result-object v4

    .line 458
    const-string v7, "com/google/android/apps/inputmethod/libs/mozc/session/MozcUserDictionaryImporter"

    .line 459
    .line 460
    const-string v8, "updateUserDictionaryFile"

    .line 461
    .line 462
    const-string v5, "Failed to write user dictionary to temp file: %s"

    .line 463
    .line 464
    invoke-virtual {v12}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 465
    .line 466
    .line 467
    move-result-object v6

    .line 468
    const/16 v9, 0x9c

    .line 469
    .line 470
    invoke-static/range {v4 .. v11}, La;->cl(Lxhu;Ljava/lang/String;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 471
    .line 472
    .line 473
    invoke-virtual {v12}, Ljava/io/File;->delete()Z

    .line 474
    .line 475
    .line 476
    :cond_8
    :goto_4
    monitor-exit v1

    .line 477
    :goto_5
    return-void

    .line 478
    :goto_6
    monitor-exit v1
    :try_end_d
    .catchall {:try_start_d .. :try_end_d} :catchall_4

    .line 479
    throw p0

    .line 480
    :catchall_4
    move-exception v0

    .line 481
    move-object p0, v0

    .line 482
    goto :goto_6
.end method
