.class public final Limn;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lnik;

.field private static final c:Lxhg;


# instance fields
.field public final b:Landroid/content/Context;

.field private final d:Ljava/io/File;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/mozc/session/DataFileManager"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Limn;->c:Lxhg;

    .line 8
    .line 9
    new-instance v0, Lnik;

    .line 10
    .line 11
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 12
    .line 13
    .line 14
    sput-object v0, Limn;->a:Lnik;

    .line 15
    .line 16
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Limn;->b:Landroid/content/Context;

    .line 5
    .line 6
    const-string v0, "mozc_data_file"

    .line 7
    .line 8
    invoke-static {p1, v0}, Lniy;->a(Landroid/content/Context;Ljava/lang/String;)Lniv;

    .line 9
    .line 10
    .line 11
    move-result-object p1

    .line 12
    invoke-virtual {p1}, Lniv;->b()V

    .line 13
    .line 14
    .line 15
    invoke-virtual {p1}, Lniv;->d()V

    .line 16
    .line 17
    .line 18
    invoke-virtual {p1}, Lniv;->a()Lniy;

    .line 19
    .line 20
    .line 21
    move-result-object p1

    .line 22
    iget-object p1, p1, Lniy;->b:Ljava/io/File;

    .line 23
    .line 24
    iput-object p1, p0, Limn;->d:Ljava/io/File;

    .line 25
    .line 26
    return-void
.end method


# virtual methods
.method final a()Ljava/io/File;
    .locals 2

    .line 1
    new-instance v0, Ljava/io/File;

    .line 2
    .line 3
    iget-object p0, p0, Limn;->d:Ljava/io/File;

    .line 4
    .line 5
    const-string v1, "mozc.data"

    .line 6
    .line 7
    invoke-direct {v0, p0, v1}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 8
    .line 9
    .line 10
    return-object v0
.end method

.method final declared-synchronized b()V
    .locals 14

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    const-string v0, "DataFileManager.prepareDataFileIfNeeded"

    .line 3
    .line 4
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 5
    .line 6
    .line 7
    :try_start_1
    invoke-virtual {p0}, Limn;->a()Ljava/io/File;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    invoke-virtual {v0}, Ljava/io/File;->isFile()Z

    .line 12
    .line 13
    .line 14
    move-result v1
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 15
    :try_start_2
    const-string v2, "DataFileManager.java"
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 16
    .line 17
    :try_start_3
    sget-object v3, Limn;->c:Lxhg;

    .line 18
    .line 19
    if-eqz v1, :cond_0

    .line 20
    .line 21
    invoke-virtual {v3}, Lxgw;->b()Lxhu;

    .line 22
    .line 23
    .line 24
    move-result-object v1

    .line 25
    check-cast v1, Lxhd;

    .line 26
    .line 27
    const-string v3, "com/google/android/apps/inputmethod/libs/mozc/session/DataFileManager"

    .line 28
    .line 29
    const-string v4, "prepareDataFileIfNeeded"

    .line 30
    .line 31
    const/16 v5, 0x6d

    .line 32
    .line 33
    invoke-interface {v1, v3, v4, v5, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 34
    .line 35
    .line 36
    move-result-object v1

    .line 37
    check-cast v1, Lxhd;

    .line 38
    .line 39
    const-string v2, "Mozc data file has already been ready at %s"

    .line 40
    .line 41
    invoke-virtual {v0}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 42
    .line 43
    .line 44
    move-result-object v0

    .line 45
    invoke-interface {v1, v2, v0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 46
    .line 47
    .line 48
    goto/16 :goto_4

    .line 49
    .line 50
    :cond_0
    invoke-virtual {v3}, Lxgw;->b()Lxhu;

    .line 51
    .line 52
    .line 53
    move-result-object v1

    .line 54
    check-cast v1, Lxhd;

    .line 55
    .line 56
    const-string v4, "com/google/android/apps/inputmethod/libs/mozc/session/DataFileManager"

    .line 57
    .line 58
    const-string v5, "prepareDataFileIfNeeded"

    .line 59
    .line 60
    const/16 v6, 0x71

    .line 61
    .line 62
    invoke-interface {v1, v4, v5, v6, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 63
    .line 64
    .line 65
    move-result-object v1

    .line 66
    check-cast v1, Lxhd;

    .line 67
    .line 68
    const-string v4, "Mozc data file doesn\'t exist at %s"

    .line 69
    .line 70
    invoke-virtual {v0}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 71
    .line 72
    .line 73
    move-result-object v5

    .line 74
    invoke-interface {v1, v4, v5}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 75
    .line 76
    .line 77
    const-string v1, "DataFileManager.java"
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 78
    .line 79
    :try_start_4
    iget-object v4, p0, Limn;->b:Landroid/content/Context;

    .line 80
    .line 81
    invoke-virtual {v4}, Landroid/content/Context;->getAssets()Landroid/content/res/AssetManager;

    .line 82
    .line 83
    .line 84
    move-result-object v4

    .line 85
    const-string v5, ""

    .line 86
    .line 87
    invoke-virtual {v4, v5}, Landroid/content/res/AssetManager;->list(Ljava/lang/String;)[Ljava/lang/String;

    .line 88
    .line 89
    .line 90
    move-result-object v4

    .line 91
    invoke-static {v4}, Ljava/util/Arrays;->asList([Ljava/lang/Object;)Ljava/util/List;

    .line 92
    .line 93
    .line 94
    move-result-object v4

    .line 95
    const-string v5, "mozc.data"

    .line 96
    .line 97
    invoke-interface {v4, v5}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 98
    .line 99
    .line 100
    move-result v4

    .line 101
    if-eqz v4, :cond_1

    .line 102
    .line 103
    invoke-virtual {v3}, Lxgw;->b()Lxhu;

    .line 104
    .line 105
    .line 106
    move-result-object v3

    .line 107
    check-cast v3, Lxhd;

    .line 108
    .line 109
    const-string v4, "com/google/android/apps/inputmethod/libs/mozc/session/DataFileManager"

    .line 110
    .line 111
    const-string v5, "getDataFileByteSource"

    .line 112
    .line 113
    const/16 v6, 0xa2

    .line 114
    .line 115
    invoke-interface {v3, v4, v5, v6, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 116
    .line 117
    .line 118
    move-result-object v3

    .line 119
    check-cast v3, Lxhd;

    .line 120
    .line 121
    const-string v4, "%s is found in asset file."

    .line 122
    .line 123
    const-string v5, "mozc.data"

    .line 124
    .line 125
    invoke-interface {v3, v4, v5}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 126
    .line 127
    .line 128
    new-instance v3, Limm;

    .line 129
    .line 130
    invoke-direct {v3, p0}, Limm;-><init>(Limn;)V
    :try_end_4
    .catch Ljava/io/IOException; {:try_start_4 .. :try_end_4} :catch_0
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    .line 131
    .line 132
    .line 133
    goto :goto_0

    .line 134
    :catch_0
    :cond_1
    :try_start_5
    new-instance v3, Ljava/io/File;

    .line 135
    .line 136
    const-string v4, "/system/usr/share/ime/google/d3_lms"

    .line 137
    .line 138
    invoke-static {v4}, Lpxw;->a(Ljava/lang/String;)Ljava/lang/String;

    .line 139
    .line 140
    .line 141
    move-result-object v4

    .line 142
    const-string v5, "mozc.data"

    .line 143
    .line 144
    invoke-direct {v3, v4, v5}, Ljava/io/File;-><init>(Ljava/lang/String;Ljava/lang/String;)V

    .line 145
    .line 146
    .line 147
    invoke-virtual {v3}, Ljava/io/File;->isFile()Z

    .line 148
    .line 149
    .line 150
    move-result v4

    .line 151
    sget-object v5, Limn;->c:Lxhg;

    .line 152
    .line 153
    if-eqz v4, :cond_2

    .line 154
    .line 155
    invoke-virtual {v5}, Lxgw;->b()Lxhu;

    .line 156
    .line 157
    .line 158
    move-result-object v4

    .line 159
    check-cast v4, Lxhd;

    .line 160
    .line 161
    const-string v5, "com/google/android/apps/inputmethod/libs/mozc/session/DataFileManager"

    .line 162
    .line 163
    const-string v6, "getDataFileByteSource"

    .line 164
    .line 165
    const/16 v7, 0xb1

    .line 166
    .line 167
    invoke-interface {v4, v5, v6, v7, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 168
    .line 169
    .line 170
    move-result-object v1

    .line 171
    check-cast v1, Lxhd;

    .line 172
    .line 173
    const-string v4, "%s is found through system property."

    .line 174
    .line 175
    invoke-interface {v1, v4, v3}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 176
    .line 177
    .line 178
    new-instance v1, Lxnx;

    .line 179
    .line 180
    invoke-direct {v1, v3}, Lxnx;-><init>(Ljava/io/File;)V

    .line 181
    .line 182
    .line 183
    move-object v3, v1

    .line 184
    goto :goto_0

    .line 185
    :cond_2
    invoke-virtual {v5}, Lxgw;->b()Lxhu;

    .line 186
    .line 187
    .line 188
    move-result-object v3

    .line 189
    check-cast v3, Lxhd;

    .line 190
    .line 191
    const-string v4, "com/google/android/apps/inputmethod/libs/mozc/session/DataFileManager"

    .line 192
    .line 193
    const-string v5, "getDataFileByteSource"

    .line 194
    .line 195
    const/16 v6, 0xb4

    .line 196
    .line 197
    invoke-interface {v3, v4, v5, v6, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 198
    .line 199
    .line 200
    move-result-object v1

    .line 201
    check-cast v1, Lxhd;

    .line 202
    .line 203
    const-string v3, "No Japanese LM is found."

    .line 204
    .line 205
    invoke-interface {v1, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 206
    .line 207
    .line 208
    const/4 v3, 0x0

    .line 209
    :goto_0
    if-eqz v3, :cond_7

    .line 210
    .line 211
    iget-object v1, p0, Limn;->b:Landroid/content/Context;

    .line 212
    .line 213
    const-string v4, "DataFileManager.java"

    .line 214
    .line 215
    invoke-static {}, Lskh;->a()Z

    .line 216
    .line 217
    .line 218
    move-result v5

    .line 219
    if-nez v5, :cond_3

    .line 220
    .line 221
    invoke-static {v1}, Lslw;->o(Landroid/content/Context;)Landroid/content/Context;

    .line 222
    .line 223
    .line 224
    move-result-object v1

    .line 225
    :cond_3
    new-instance v5, Ljava/util/ArrayList;

    .line 226
    .line 227
    invoke-direct {v5}, Ljava/util/ArrayList;-><init>()V

    .line 228
    .line 229
    .line 230
    invoke-virtual {v1}, Landroid/content/Context;->getCacheDir()Ljava/io/File;

    .line 231
    .line 232
    .line 233
    move-result-object v6

    .line 234
    invoke-interface {v5, v6}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 235
    .line 236
    .line 237
    invoke-virtual {v1}, Landroid/content/Context;->getFilesDir()Ljava/io/File;

    .line 238
    .line 239
    .line 240
    move-result-object v1

    .line 241
    invoke-interface {v5, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 242
    .line 243
    .line 244
    new-instance v1, Ljava/util/ArrayList;

    .line 245
    .line 246
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 247
    .line 248
    .line 249
    move-result v6

    .line 250
    invoke-direct {v1, v6}, Ljava/util/ArrayList;-><init>(I)V

    .line 251
    .line 252
    .line 253
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 254
    .line 255
    .line 256
    move-result v6

    .line 257
    const/4 v7, 0x0

    .line 258
    move v8, v7

    .line 259
    :goto_1
    if-ge v8, v6, :cond_5

    .line 260
    .line 261
    invoke-interface {v5, v8}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 262
    .line 263
    .line 264
    move-result-object v9

    .line 265
    check-cast v9, Ljava/io/File;

    .line 266
    .line 267
    if-eqz v9, :cond_4

    .line 268
    .line 269
    sget-object v10, Limn;->c:Lxhg;

    .line 270
    .line 271
    invoke-virtual {v10}, Lxgw;->b()Lxhu;

    .line 272
    .line 273
    .line 274
    move-result-object v10

    .line 275
    check-cast v10, Lxhd;

    .line 276
    .line 277
    const-string v11, "com/google/android/apps/inputmethod/libs/mozc/session/DataFileManager"

    .line 278
    .line 279
    const-string v12, "getAvailableCacheDirs"

    .line 280
    .line 281
    const/16 v13, 0xd3

    .line 282
    .line 283
    invoke-interface {v10, v11, v12, v13, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 284
    .line 285
    .line 286
    move-result-object v10

    .line 287
    check-cast v10, Lxhd;

    .line 288
    .line 289
    const-string v11, "Available directory %s"

    .line 290
    .line 291
    invoke-interface {v10, v11, v9}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 292
    .line 293
    .line 294
    invoke-interface {v1, v9}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 295
    .line 296
    .line 297
    :cond_4
    add-int/lit8 v8, v8, 0x1

    .line 298
    .line 299
    goto :goto_1

    .line 300
    :cond_5
    invoke-interface {v1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 301
    .line 302
    .line 303
    move-result-object v1

    .line 304
    :goto_2
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 305
    .line 306
    .line 307
    move-result v4

    .line 308
    if-eqz v4, :cond_6

    .line 309
    .line 310
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 311
    .line 312
    .line 313
    move-result-object v4

    .line 314
    check-cast v4, Ljava/io/File;

    .line 315
    .line 316
    new-instance v5, Ljava/io/File;

    .line 317
    .line 318
    const-string v6, "unzipping.mozc.data.tmp"

    .line 319
    .line 320
    invoke-direct {v5, v4, v6}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_0

    .line 321
    .line 322
    .line 323
    :try_start_6
    new-array v4, v7, [Lxnw;

    .line 324
    .line 325
    new-instance v6, Lxno;

    .line 326
    .line 327
    invoke-direct {v6, v5, v4}, Lxno;-><init>(Ljava/io/File;[Lxnw;)V

    .line 328
    .line 329
    .line 330
    invoke-virtual {v3, v6}, Lxnp;->e(Lxno;)V
    :try_end_6
    .catch Ljava/io/IOException; {:try_start_6 .. :try_end_6} :catch_2
    .catchall {:try_start_6 .. :try_end_6} :catchall_0

    .line 331
    .line 332
    .line 333
    :try_start_7
    invoke-virtual {v0}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_0

    .line 334
    .line 335
    .line 336
    :try_start_8
    sget-object v4, Lskp;->b:Lskp;

    .line 337
    .line 338
    iget-object v6, p0, Limn;->d:Ljava/io/File;

    .line 339
    .line 340
    invoke-virtual {v4, v6}, Lskp;->g(Ljava/io/File;)Z

    .line 341
    .line 342
    .line 343
    invoke-static {v5, v0}, Lxku;->K(Ljava/io/File;Ljava/io/File;)V
    :try_end_8
    .catch Ljava/io/IOException; {:try_start_8 .. :try_end_8} :catch_1
    .catchall {:try_start_8 .. :try_end_8} :catchall_0

    .line 344
    .line 345
    .line 346
    :try_start_9
    sget-object v1, Limn;->c:Lxhg;

    .line 347
    .line 348
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 349
    .line 350
    .line 351
    move-result-object v1

    .line 352
    check-cast v1, Lxhd;

    .line 353
    .line 354
    const-string v3, "com/google/android/apps/inputmethod/libs/mozc/session/DataFileManager"

    .line 355
    .line 356
    const-string v4, "prepareDataFileIfNeeded"

    .line 357
    .line 358
    const/16 v5, 0x8d

    .line 359
    .line 360
    invoke-interface {v1, v3, v4, v5, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 361
    .line 362
    .line 363
    move-result-object v1

    .line 364
    check-cast v1, Lxhd;

    .line 365
    .line 366
    const-string v2, "Data file is unzipped into %s"

    .line 367
    .line 368
    invoke-virtual {v0}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 369
    .line 370
    .line 371
    move-result-object v0

    .line 372
    invoke-interface {v1, v2, v0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 373
    .line 374
    .line 375
    goto :goto_4

    .line 376
    :catch_1
    move-exception v4

    .line 377
    sget-object v6, Limn;->c:Lxhg;

    .line 378
    .line 379
    invoke-virtual {v6}, Lxgw;->d()Lxhu;

    .line 380
    .line 381
    .line 382
    move-result-object v6

    .line 383
    check-cast v6, Lxhd;

    .line 384
    .line 385
    invoke-interface {v6, v4}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 386
    .line 387
    .line 388
    move-result-object v4

    .line 389
    check-cast v4, Lxhd;

    .line 390
    .line 391
    const-string v6, "com/google/android/apps/inputmethod/libs/mozc/session/DataFileManager"

    .line 392
    .line 393
    const-string v8, "prepareDataFileIfNeeded"

    .line 394
    .line 395
    const/16 v9, 0x89

    .line 396
    .line 397
    invoke-interface {v4, v6, v8, v9, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 398
    .line 399
    .line 400
    move-result-object v4

    .line 401
    check-cast v4, Lxhd;

    .line 402
    .line 403
    const-string v6, "Moving data file fails: %s -> %s"

    .line 404
    .line 405
    invoke-interface {v4, v6, v5, v0}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 406
    .line 407
    .line 408
    goto :goto_3

    .line 409
    :catch_2
    sget-object v4, Limn;->c:Lxhg;

    .line 410
    .line 411
    invoke-virtual {v4}, Lxgw;->d()Lxhu;

    .line 412
    .line 413
    .line 414
    move-result-object v4

    .line 415
    check-cast v4, Lxhd;

    .line 416
    .line 417
    const-string v6, "com/google/android/apps/inputmethod/libs/mozc/session/DataFileManager"

    .line 418
    .line 419
    const-string v8, "prepareDataFileIfNeeded"

    .line 420
    .line 421
    const/16 v9, 0x7c

    .line 422
    .line 423
    invoke-interface {v4, v6, v8, v9, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 424
    .line 425
    .line 426
    move-result-object v4

    .line 427
    check-cast v4, Lxhd;

    .line 428
    .line 429
    const-string v6, "Data extraction failed (%s -> %s)"

    .line 430
    .line 431
    const-string v8, "mozc.data"

    .line 432
    .line 433
    invoke-interface {v4, v6, v8, v5}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 434
    .line 435
    .line 436
    :goto_3
    goto/16 :goto_2

    .line 437
    .line 438
    :cond_6
    sget-object v0, Limn;->c:Lxhg;

    .line 439
    .line 440
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 441
    .line 442
    .line 443
    move-result-object v0

    .line 444
    check-cast v0, Lxhd;

    .line 445
    .line 446
    const-string v1, "com/google/android/apps/inputmethod/libs/mozc/session/DataFileManager"

    .line 447
    .line 448
    const-string v3, "prepareDataFileIfNeeded"

    .line 449
    .line 450
    const/16 v4, 0x97

    .line 451
    .line 452
    invoke-interface {v0, v1, v3, v4, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 453
    .line 454
    .line 455
    move-result-object v0

    .line 456
    check-cast v0, Lxhd;

    .line 457
    .line 458
    const-string v1, "No Japanese LM is found. lock state is %s"

    .line 459
    .line 460
    invoke-static {}, Lskh;->a()Z

    .line 461
    .line 462
    .line 463
    move-result v2

    .line 464
    invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 465
    .line 466
    .line 467
    move-result-object v2

    .line 468
    invoke-interface {v0, v1, v2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_0

    .line 469
    .line 470
    .line 471
    :cond_7
    :goto_4
    :try_start_a
    invoke-static {}, Landroid/os/Trace;->endSection()V
    :try_end_a
    .catchall {:try_start_a .. :try_end_a} :catchall_1

    .line 472
    .line 473
    .line 474
    monitor-exit p0

    .line 475
    return-void

    .line 476
    :catchall_0
    move-exception v0

    .line 477
    :try_start_b
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 478
    .line 479
    .line 480
    throw v0

    .line 481
    :goto_5
    monitor-exit p0
    :try_end_b
    .catchall {:try_start_b .. :try_end_b} :catchall_1

    .line 482
    throw v0

    .line 483
    :catchall_1
    move-exception v0

    .line 484
    goto :goto_5
.end method
