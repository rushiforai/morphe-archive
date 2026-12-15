.class public final Lfpt;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public a:Ljava/lang/Object;

.field private final b:Ljava/lang/Object;


# direct methods
.method public constructor <init>()V
    .locals 1

    .line 43
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    new-instance v0, Ljava/util/HashSet;

    invoke-direct {v0}, Ljava/util/HashSet;-><init>()V

    iput-object v0, p0, Lfpt;->b:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lhmg;)V
    .locals 3

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const v0, 0x7f140863

    .line 5
    .line 6
    .line 7
    invoke-virtual {p1, v0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 8
    .line 9
    .line 10
    move-result-object p1

    .line 11
    iput-object p1, p0, Lfpt;->b:Ljava/lang/Object;

    .line 12
    .line 13
    const-string p1, "word_explanation"

    .line 14
    .line 15
    invoke-virtual {p2, p1}, Lhmg;->b(Ljava/lang/String;)Ljava/io/InputStream;

    .line 16
    .line 17
    .line 18
    move-result-object p1

    .line 19
    const-string v0, "token_character"

    .line 20
    .line 21
    invoke-virtual {p2, v0}, Lhmg;->b(Ljava/lang/String;)Ljava/io/InputStream;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    if-eqz p1, :cond_0

    .line 26
    .line 27
    if-eqz v0, :cond_0

    .line 28
    .line 29
    new-instance v1, Lfpy;

    .line 30
    .line 31
    const-string v2, "alternative_token"

    .line 32
    .line 33
    invoke-virtual {p2, v2}, Lhmg;->b(Ljava/lang/String;)Ljava/io/InputStream;

    .line 34
    .line 35
    .line 36
    move-result-object p2

    .line 37
    invoke-direct {v1, p1, v0, p2}, Lfpy;-><init>(Ljava/io/InputStream;Ljava/io/InputStream;Ljava/io/InputStream;)V

    .line 38
    .line 39
    .line 40
    iput-object v1, p0, Lfpt;->a:Ljava/lang/Object;

    .line 41
    .line 42
    :cond_0
    return-void
.end method

.method public static a([Ljava/lang/String;I)Z
    .locals 0

    .line 1
    if-eqz p0, :cond_0

    .line 2
    .line 3
    array-length p0, p0

    .line 4
    if-ne p0, p1, :cond_0

    .line 5
    .line 6
    const/4 p0, 0x1

    .line 7
    goto :goto_0

    .line 8
    :cond_0
    const/4 p0, 0x0

    .line 9
    :goto_0
    return p0
.end method

.method protected static final e(Landroid/content/Context;Ljava/lang/String;)Ljava/io/File;
    .locals 3

    .line 1
    invoke-static {p1}, Lfhf;->v(Ljava/lang/String;)Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    const/4 v0, 0x0

    .line 6
    invoke-static {v0}, Lfhf;->u(Ljava/lang/CharSequence;)Z

    .line 7
    .line 8
    .line 9
    move-result v0

    .line 10
    const/4 v1, 0x0

    .line 11
    const-string v2, "lib"

    .line 12
    .line 13
    if-eqz v0, :cond_0

    .line 14
    .line 15
    new-instance v0, Ljava/io/File;

    .line 16
    .line 17
    invoke-virtual {p0, v2, v1}, Landroid/content/Context;->getDir(Ljava/lang/String;I)Ljava/io/File;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    invoke-direct {v0, p0, p1}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 22
    .line 23
    .line 24
    goto :goto_0

    .line 25
    :cond_0
    new-instance v0, Ljava/io/File;

    .line 26
    .line 27
    invoke-virtual {p0, v2, v1}, Landroid/content/Context;->getDir(Ljava/lang/String;I)Ljava/io/File;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    invoke-static {p1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 32
    .line 33
    .line 34
    move-result-object p1

    .line 35
    const-string v1, ".null"

    .line 36
    .line 37
    invoke-virtual {p1, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 38
    .line 39
    .line 40
    move-result-object p1

    .line 41
    invoke-direct {v0, p0, p1}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 42
    .line 43
    .line 44
    :goto_0
    return-object v0
.end method

.method private final g(Landroid/content/Context;Ljava/lang/String;)V
    .locals 21

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    move-object/from16 v2, p2

    .line 4
    .line 5
    iget-object v0, v1, Lfpt;->b:Ljava/lang/Object;

    .line 6
    .line 7
    invoke-interface {v0, v2}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 8
    .line 9
    .line 10
    move-result v3

    .line 11
    const/4 v4, 0x0

    .line 12
    const/4 v5, 0x1

    .line 13
    if-nez v3, :cond_15

    .line 14
    .line 15
    const/4 v3, 0x2

    .line 16
    const/4 v6, 0x0

    .line 17
    :try_start_0
    invoke-static {v2}, Ljava/lang/System;->loadLibrary(Ljava/lang/String;)V

    .line 18
    .line 19
    .line 20
    invoke-interface {v0, v2}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 21
    .line 22
    .line 23
    const-string v0, "%s (%s) was loaded normally!"

    .line 24
    .line 25
    new-array v7, v3, [Ljava/lang/Object;

    .line 26
    .line 27
    aput-object v2, v7, v4

    .line 28
    .line 29
    aput-object v6, v7, v5

    .line 30
    .line 31
    invoke-virtual {v1, v0, v7}, Lfpt;->c(Ljava/lang/String;[Ljava/lang/Object;)V
    :try_end_0
    .catch Ljava/lang/UnsatisfiedLinkError; {:try_start_0 .. :try_end_0} :catch_0

    .line 32
    .line 33
    .line 34
    return-void

    .line 35
    :catch_0
    move-exception v0

    .line 36
    invoke-static {v0}, Landroid/util/Log;->getStackTraceString(Ljava/lang/Throwable;)Ljava/lang/String;

    .line 37
    .line 38
    .line 39
    move-result-object v0

    .line 40
    new-array v7, v5, [Ljava/lang/Object;

    .line 41
    .line 42
    aput-object v0, v7, v4

    .line 43
    .line 44
    const-string v0, "Loading the library normally failed: %s"

    .line 45
    .line 46
    invoke-virtual {v1, v0, v7}, Lfpt;->c(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 47
    .line 48
    .line 49
    new-array v0, v3, [Ljava/lang/Object;

    .line 50
    .line 51
    aput-object v2, v0, v4

    .line 52
    .line 53
    aput-object v6, v0, v5

    .line 54
    .line 55
    const-string v7, "%s (%s) was not loaded normally, re-linking..."

    .line 56
    .line 57
    invoke-virtual {v1, v7, v0}, Lfpt;->c(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 58
    .line 59
    .line 60
    invoke-static/range {p1 .. p2}, Lfpt;->e(Landroid/content/Context;Ljava/lang/String;)Ljava/io/File;

    .line 61
    .line 62
    .line 63
    move-result-object v0

    .line 64
    invoke-virtual {v0}, Ljava/io/File;->exists()Z

    .line 65
    .line 66
    .line 67
    move-result v7

    .line 68
    if-nez v7, :cond_14

    .line 69
    .line 70
    const-string v7, "lib"

    .line 71
    .line 72
    move-object/from16 v8, p1

    .line 73
    .line 74
    invoke-virtual {v8, v7, v4}, Landroid/content/Context;->getDir(Ljava/lang/String;I)Ljava/io/File;

    .line 75
    .line 76
    .line 77
    move-result-object v9

    .line 78
    invoke-static/range {p1 .. p2}, Lfpt;->e(Landroid/content/Context;Ljava/lang/String;)Ljava/io/File;

    .line 79
    .line 80
    .line 81
    move-result-object v10

    .line 82
    invoke-static {v2}, Lfhf;->v(Ljava/lang/String;)Ljava/lang/String;

    .line 83
    .line 84
    .line 85
    move-result-object v11

    .line 86
    new-instance v12, Lkjf;

    .line 87
    .line 88
    invoke-direct {v12, v1, v11, v5}, Lkjf;-><init>(Lfpt;Ljava/lang/String;I)V

    .line 89
    .line 90
    .line 91
    invoke-virtual {v9, v12}, Ljava/io/File;->listFiles(Ljava/io/FilenameFilter;)[Ljava/io/File;

    .line 92
    .line 93
    .line 94
    move-result-object v9

    .line 95
    if-eqz v9, :cond_1

    .line 96
    .line 97
    move v11, v4

    .line 98
    :goto_0
    array-length v12, v9

    .line 99
    if-ge v11, v12, :cond_1

    .line 100
    .line 101
    aget-object v12, v9, v11

    .line 102
    .line 103
    invoke-virtual {v12}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 104
    .line 105
    .line 106
    move-result-object v13

    .line 107
    invoke-virtual {v10}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 108
    .line 109
    .line 110
    move-result-object v14

    .line 111
    invoke-virtual {v13, v14}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 112
    .line 113
    .line 114
    move-result v13

    .line 115
    if-nez v13, :cond_0

    .line 116
    .line 117
    invoke-virtual {v12}, Ljava/io/File;->delete()Z

    .line 118
    .line 119
    .line 120
    :cond_0
    add-int/lit8 v11, v11, 0x1

    .line 121
    .line 122
    goto :goto_0

    .line 123
    :cond_1
    sget-object v9, Landroid/os/Build;->SUPPORTED_ABIS:[Ljava/lang/String;

    .line 124
    .line 125
    array-length v9, v9

    .line 126
    if-lez v9, :cond_2

    .line 127
    .line 128
    sget-object v9, Landroid/os/Build;->SUPPORTED_ABIS:[Ljava/lang/String;

    .line 129
    .line 130
    goto :goto_1

    .line 131
    :cond_2
    sget-object v9, Landroid/os/Build;->CPU_ABI2:Ljava/lang/String;

    .line 132
    .line 133
    invoke-static {v9}, Lfhf;->u(Ljava/lang/CharSequence;)Z

    .line 134
    .line 135
    .line 136
    move-result v9

    .line 137
    if-nez v9, :cond_3

    .line 138
    .line 139
    new-array v9, v3, [Ljava/lang/String;

    .line 140
    .line 141
    sget-object v10, Landroid/os/Build;->CPU_ABI:Ljava/lang/String;

    .line 142
    .line 143
    aput-object v10, v9, v4

    .line 144
    .line 145
    sget-object v10, Landroid/os/Build;->CPU_ABI2:Ljava/lang/String;

    .line 146
    .line 147
    aput-object v10, v9, v5

    .line 148
    .line 149
    goto :goto_1

    .line 150
    :cond_3
    new-array v9, v5, [Ljava/lang/String;

    .line 151
    .line 152
    sget-object v10, Landroid/os/Build;->CPU_ABI:Ljava/lang/String;

    .line 153
    .line 154
    aput-object v10, v9, v4

    .line 155
    .line 156
    :goto_1
    invoke-static {v2}, Lfhf;->v(Ljava/lang/String;)Ljava/lang/String;

    .line 157
    .line 158
    .line 159
    move-result-object v10

    .line 160
    :try_start_1
    invoke-static {v8}, Lfhf;->x(Landroid/content/Context;)[Ljava/lang/String;

    .line 161
    .line 162
    .line 163
    move-result-object v11

    .line 164
    array-length v12, v11

    .line 165
    move v13, v4

    .line 166
    :goto_2
    const/4 v14, 0x5

    .line 167
    if-ge v13, v12, :cond_9

    .line 168
    .line 169
    aget-object v15, v11, v13
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_6

    .line 170
    .line 171
    move-object/from16 v16, v6

    .line 172
    .line 173
    move v6, v4

    .line 174
    :goto_3
    if-ge v6, v14, :cond_4

    .line 175
    .line 176
    move/from16 v17, v4

    .line 177
    .line 178
    :try_start_2
    new-instance v4, Ljava/util/zip/ZipFile;

    .line 179
    .line 180
    new-instance v3, Ljava/io/File;

    .line 181
    .line 182
    invoke-direct {v3, v15}, Ljava/io/File;-><init>(Ljava/lang/String;)V

    .line 183
    .line 184
    .line 185
    invoke-direct {v4, v3, v5}, Ljava/util/zip/ZipFile;-><init>(Ljava/io/File;I)V
    :try_end_2
    .catch Ljava/io/IOException; {:try_start_2 .. :try_end_2} :catch_1
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 186
    .line 187
    .line 188
    goto :goto_4

    .line 189
    :catch_1
    add-int/lit8 v6, v6, 0x1

    .line 190
    .line 191
    move/from16 v4, v17

    .line 192
    .line 193
    goto :goto_3

    .line 194
    :cond_4
    move/from16 v17, v4

    .line 195
    .line 196
    move-object/from16 v4, v16

    .line 197
    .line 198
    :goto_4
    if-nez v4, :cond_5

    .line 199
    .line 200
    move/from16 v18, v5

    .line 201
    .line 202
    goto :goto_7

    .line 203
    :cond_5
    move/from16 v3, v17

    .line 204
    .line 205
    :goto_5
    add-int/lit8 v6, v3, 0x1

    .line 206
    .line 207
    if-ge v3, v14, :cond_8

    .line 208
    .line 209
    :try_start_3
    array-length v3, v9

    .line 210
    move/from16 v14, v17

    .line 211
    .line 212
    :goto_6
    if-ge v14, v3, :cond_7

    .line 213
    .line 214
    move/from16 v18, v5

    .line 215
    .line 216
    aget-object v5, v9, v14

    .line 217
    .line 218
    move/from16 v19, v3

    .line 219
    .line 220
    sget-char v3, Ljava/io/File;->separatorChar:C

    .line 221
    .line 222
    move/from16 v20, v6

    .line 223
    .line 224
    sget-char v6, Ljava/io/File;->separatorChar:C

    .line 225
    .line 226
    new-instance v8, Ljava/lang/StringBuilder;

    .line 227
    .line 228
    invoke-direct {v8}, Ljava/lang/StringBuilder;-><init>()V

    .line 229
    .line 230
    .line 231
    invoke-virtual {v8, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 232
    .line 233
    .line 234
    invoke-virtual {v8, v3}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 235
    .line 236
    .line 237
    invoke-virtual {v8, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 238
    .line 239
    .line 240
    invoke-virtual {v8, v6}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 241
    .line 242
    .line 243
    invoke-virtual {v8, v10}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 244
    .line 245
    .line 246
    invoke-virtual {v8}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 247
    .line 248
    .line 249
    move-result-object v3

    .line 250
    const-string v5, "Looking for %s in APK %s..."

    .line 251
    .line 252
    const/4 v6, 0x2

    .line 253
    new-array v8, v6, [Ljava/lang/Object;

    .line 254
    .line 255
    aput-object v3, v8, v17

    .line 256
    .line 257
    aput-object v15, v8, v18

    .line 258
    .line 259
    invoke-virtual {v1, v5, v8}, Lfpt;->c(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 260
    .line 261
    .line 262
    invoke-virtual {v4, v3}, Ljava/util/zip/ZipFile;->getEntry(Ljava/lang/String;)Ljava/util/zip/ZipEntry;

    .line 263
    .line 264
    .line 265
    move-result-object v3

    .line 266
    if-eqz v3, :cond_6

    .line 267
    .line 268
    new-instance v5, Lgna;

    .line 269
    .line 270
    invoke-direct {v5, v4, v3}, Lgna;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 271
    .line 272
    .line 273
    goto :goto_8

    .line 274
    :cond_6
    add-int/lit8 v14, v14, 0x1

    .line 275
    .line 276
    move/from16 v5, v18

    .line 277
    .line 278
    move/from16 v3, v19

    .line 279
    .line 280
    move/from16 v6, v20

    .line 281
    .line 282
    goto :goto_6

    .line 283
    :cond_7
    move/from16 v20, v6

    .line 284
    .line 285
    move/from16 v3, v20

    .line 286
    .line 287
    const/4 v14, 0x5

    .line 288
    goto :goto_5

    .line 289
    :cond_8
    move/from16 v18, v5

    .line 290
    .line 291
    :try_start_4
    invoke-virtual {v4}, Ljava/util/zip/ZipFile;->close()V
    :try_end_4
    .catch Ljava/io/IOException; {:try_start_4 .. :try_end_4} :catch_2
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    .line 292
    .line 293
    .line 294
    goto :goto_7

    .line 295
    :catchall_0
    move-exception v0

    .line 296
    goto/16 :goto_12

    .line 297
    .line 298
    :catch_2
    :goto_7
    add-int/lit8 v13, v13, 0x1

    .line 299
    .line 300
    move-object/from16 v6, v16

    .line 301
    .line 302
    move/from16 v4, v17

    .line 303
    .line 304
    move/from16 v5, v18

    .line 305
    .line 306
    goto/16 :goto_2

    .line 307
    .line 308
    :cond_9
    move/from16 v17, v4

    .line 309
    .line 310
    move/from16 v18, v5

    .line 311
    .line 312
    move-object/from16 v16, v6

    .line 313
    .line 314
    move-object/from16 v5, v16

    .line 315
    .line 316
    :goto_8
    if-nez v5, :cond_d

    .line 317
    .line 318
    :try_start_5
    sget-char v0, Ljava/io/File;->separatorChar:C

    .line 319
    .line 320
    sget-char v1, Ljava/io/File;->separatorChar:C

    .line 321
    .line 322
    sget-char v2, Ljava/io/File;->separatorChar:C

    .line 323
    .line 324
    new-instance v3, Ljava/lang/StringBuilder;

    .line 325
    .line 326
    invoke-direct {v3}, Ljava/lang/StringBuilder;-><init>()V

    .line 327
    .line 328
    .line 329
    invoke-virtual {v3, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 330
    .line 331
    .line 332
    invoke-virtual {v3, v0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 333
    .line 334
    .line 335
    const-string v0, "([^\\"

    .line 336
    .line 337
    invoke-virtual {v3, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 338
    .line 339
    .line 340
    invoke-virtual {v3, v1}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 341
    .line 342
    .line 343
    const-string v0, "]*)"

    .line 344
    .line 345
    invoke-virtual {v3, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 346
    .line 347
    .line 348
    invoke-virtual {v3, v2}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 349
    .line 350
    .line 351
    invoke-virtual {v3, v10}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 352
    .line 353
    .line 354
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 355
    .line 356
    .line 357
    move-result-object v0

    .line 358
    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    .line 359
    .line 360
    .line 361
    move-result-object v0

    .line 362
    new-instance v1, Ljava/util/HashSet;

    .line 363
    .line 364
    invoke-direct {v1}, Ljava/util/HashSet;-><init>()V

    .line 365
    .line 366
    .line 367
    invoke-static/range {p1 .. p1}, Lfhf;->x(Landroid/content/Context;)[Ljava/lang/String;

    .line 368
    .line 369
    .line 370
    move-result-object v2

    .line 371
    array-length v3, v2

    .line 372
    move/from16 v4, v17

    .line 373
    .line 374
    :goto_9
    if-ge v4, v3, :cond_c

    .line 375
    .line 376
    aget-object v6, v2, v4
    :try_end_5
    .catch Ljava/lang/Exception; {:try_start_5 .. :try_end_5} :catch_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_5

    .line 377
    .line 378
    :try_start_6
    new-instance v7, Ljava/util/zip/ZipFile;

    .line 379
    .line 380
    new-instance v8, Ljava/io/File;

    .line 381
    .line 382
    invoke-direct {v8, v6}, Ljava/io/File;-><init>(Ljava/lang/String;)V

    .line 383
    .line 384
    .line 385
    move/from16 v6, v18

    .line 386
    .line 387
    invoke-direct {v7, v8, v6}, Ljava/util/zip/ZipFile;-><init>(Ljava/io/File;I)V
    :try_end_6
    .catch Ljava/io/IOException; {:try_start_6 .. :try_end_6} :catch_4
    .catch Ljava/lang/Exception; {:try_start_6 .. :try_end_6} :catch_5
    .catchall {:try_start_6 .. :try_end_6} :catchall_5

    .line 388
    .line 389
    .line 390
    :try_start_7
    invoke-virtual {v7}, Ljava/util/zip/ZipFile;->entries()Ljava/util/Enumeration;

    .line 391
    .line 392
    .line 393
    move-result-object v6

    .line 394
    :goto_a
    invoke-interface {v6}, Ljava/util/Enumeration;->hasMoreElements()Z

    .line 395
    .line 396
    .line 397
    move-result v8

    .line 398
    if-eqz v8, :cond_b

    .line 399
    .line 400
    invoke-interface {v6}, Ljava/util/Enumeration;->nextElement()Ljava/lang/Object;

    .line 401
    .line 402
    .line 403
    move-result-object v8

    .line 404
    check-cast v8, Ljava/util/zip/ZipEntry;

    .line 405
    .line 406
    invoke-virtual {v8}, Ljava/util/zip/ZipEntry;->getName()Ljava/lang/String;

    .line 407
    .line 408
    .line 409
    move-result-object v8

    .line 410
    invoke-virtual {v0, v8}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    .line 411
    .line 412
    .line 413
    move-result-object v8

    .line 414
    invoke-virtual {v8}, Ljava/util/regex/Matcher;->matches()Z

    .line 415
    .line 416
    .line 417
    move-result v11

    .line 418
    if-eqz v11, :cond_a

    .line 419
    .line 420
    const/4 v11, 0x1

    .line 421
    invoke-virtual {v8, v11}, Ljava/util/regex/Matcher;->group(I)Ljava/lang/String;

    .line 422
    .line 423
    .line 424
    move-result-object v8

    .line 425
    invoke-interface {v1, v8}, Ljava/util/Set;->add(Ljava/lang/Object;)Z
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_1

    .line 426
    .line 427
    .line 428
    :cond_a
    goto :goto_a

    .line 429
    :cond_b
    :try_start_8
    invoke-virtual {v7}, Ljava/util/zip/ZipFile;->close()V
    :try_end_8
    .catch Ljava/io/IOException; {:try_start_8 .. :try_end_8} :catch_4
    .catch Ljava/lang/Exception; {:try_start_8 .. :try_end_8} :catch_5
    .catchall {:try_start_8 .. :try_end_8} :catchall_5

    .line 430
    .line 431
    .line 432
    goto :goto_b

    .line 433
    :catchall_1
    move-exception v0

    .line 434
    :try_start_9
    invoke-virtual {v7}, Ljava/util/zip/ZipFile;->close()V
    :try_end_9
    .catch Ljava/io/IOException; {:try_start_9 .. :try_end_9} :catch_3
    .catch Ljava/lang/Exception; {:try_start_9 .. :try_end_9} :catch_5
    .catchall {:try_start_9 .. :try_end_9} :catchall_5

    .line 435
    .line 436
    .line 437
    :catch_3
    :try_start_a
    throw v0

    .line 438
    :catch_4
    :goto_b
    add-int/lit8 v4, v4, 0x1

    .line 439
    .line 440
    const/16 v18, 0x1

    .line 441
    .line 442
    goto :goto_9

    .line 443
    :cond_c
    invoke-interface {v1}, Ljava/util/Set;->size()I

    .line 444
    .line 445
    .line 446
    move-result v0

    .line 447
    new-array v0, v0, [Ljava/lang/String;

    .line 448
    .line 449
    invoke-interface {v1, v0}, Ljava/util/Set;->toArray([Ljava/lang/Object;)[Ljava/lang/Object;

    .line 450
    .line 451
    .line 452
    move-result-object v0

    .line 453
    check-cast v0, [Ljava/lang/String;
    :try_end_a
    .catch Ljava/lang/Exception; {:try_start_a .. :try_end_a} :catch_5
    .catchall {:try_start_a .. :try_end_a} :catchall_5

    .line 454
    .line 455
    goto :goto_c

    .line 456
    :catch_5
    move-exception v0

    .line 457
    :try_start_b
    invoke-virtual {v0}, Ljava/lang/Exception;->toString()Ljava/lang/String;

    .line 458
    .line 459
    .line 460
    move-result-object v0

    .line 461
    filled-new-array {v0}, [Ljava/lang/String;

    .line 462
    .line 463
    .line 464
    move-result-object v0

    .line 465
    :goto_c
    new-instance v1, Lelf;

    .line 466
    .line 467
    invoke-direct {v1, v10, v9, v0}, Lelf;-><init>(Ljava/lang/String;[Ljava/lang/String;[Ljava/lang/String;)V

    .line 468
    .line 469
    .line 470
    throw v1

    .line 471
    :cond_d
    move/from16 v3, v17

    .line 472
    .line 473
    :goto_d
    add-int/lit8 v4, v3, 0x1

    .line 474
    .line 475
    const/4 v6, 0x5

    .line 476
    if-ge v3, v6, :cond_12

    .line 477
    .line 478
    const-string v3, "Found %s! Extracting..."

    .line 479
    .line 480
    const/4 v11, 0x1

    .line 481
    new-array v7, v11, [Ljava/lang/Object;

    .line 482
    .line 483
    aput-object v10, v7, v17

    .line 484
    .line 485
    invoke-virtual {v1, v3, v7}, Lfpt;->c(Ljava/lang/String;[Ljava/lang/Object;)V
    :try_end_b
    .catchall {:try_start_b .. :try_end_b} :catchall_5

    .line 486
    .line 487
    .line 488
    :try_start_c
    invoke-virtual {v0}, Ljava/io/File;->exists()Z

    .line 489
    .line 490
    .line 491
    move-result v3

    .line 492
    if-nez v3, :cond_e

    .line 493
    .line 494
    invoke-virtual {v0}, Ljava/io/File;->createNewFile()Z

    .line 495
    .line 496
    .line 497
    move-result v3
    :try_end_c
    .catch Ljava/io/IOException; {:try_start_c .. :try_end_c} :catch_9
    .catchall {:try_start_c .. :try_end_c} :catchall_5

    .line 498
    if-eqz v3, :cond_11

    .line 499
    .line 500
    :cond_e
    :try_start_d
    iget-object v3, v5, Lgna;->a:Ljava/lang/Object;

    .line 501
    .line 502
    iget-object v7, v5, Lgna;->b:Ljava/lang/Object;

    .line 503
    .line 504
    check-cast v7, Ljava/util/zip/ZipEntry;

    .line 505
    .line 506
    check-cast v3, Ljava/util/zip/ZipFile;

    .line 507
    .line 508
    invoke-virtual {v3, v7}, Ljava/util/zip/ZipFile;->getInputStream(Ljava/util/zip/ZipEntry;)Ljava/io/InputStream;

    .line 509
    .line 510
    .line 511
    move-result-object v3
    :try_end_d
    .catch Ljava/io/FileNotFoundException; {:try_start_d .. :try_end_d} :catch_7
    .catch Ljava/io/IOException; {:try_start_d .. :try_end_d} :catch_7
    .catchall {:try_start_d .. :try_end_d} :catchall_4

    .line 512
    :try_start_e
    new-instance v7, Ljava/io/FileOutputStream;

    .line 513
    .line 514
    invoke-direct {v7, v0}, Ljava/io/FileOutputStream;-><init>(Ljava/io/File;)V
    :try_end_e
    .catch Ljava/io/FileNotFoundException; {:try_start_e .. :try_end_e} :catch_6
    .catch Ljava/io/IOException; {:try_start_e .. :try_end_e} :catch_6
    .catchall {:try_start_e .. :try_end_e} :catchall_3

    .line 515
    .line 516
    .line 517
    const/16 v8, 0x1000

    .line 518
    .line 519
    :try_start_f
    new-array v8, v8, [B

    .line 520
    .line 521
    const-wide/16 v11, 0x0

    .line 522
    .line 523
    :goto_e
    invoke-virtual {v3, v8}, Ljava/io/InputStream;->read([B)I

    .line 524
    .line 525
    .line 526
    move-result v9

    .line 527
    const/4 v13, -0x1

    .line 528
    if-ne v9, v13, :cond_f

    .line 529
    .line 530
    invoke-virtual {v7}, Ljava/io/OutputStream;->flush()V

    .line 531
    .line 532
    .line 533
    invoke-virtual {v7}, Ljava/io/FileOutputStream;->getFD()Ljava/io/FileDescriptor;

    .line 534
    .line 535
    .line 536
    move-result-object v8

    .line 537
    invoke-virtual {v8}, Ljava/io/FileDescriptor;->sync()V

    .line 538
    .line 539
    .line 540
    invoke-virtual {v0}, Ljava/io/File;->length()J

    .line 541
    .line 542
    .line 543
    move-result-wide v8
    :try_end_f
    .catch Ljava/io/FileNotFoundException; {:try_start_f .. :try_end_f} :catch_8
    .catch Ljava/io/IOException; {:try_start_f .. :try_end_f} :catch_8
    .catchall {:try_start_f .. :try_end_f} :catchall_2

    .line 544
    cmp-long v8, v11, v8

    .line 545
    .line 546
    if-nez v8, :cond_10

    .line 547
    .line 548
    :try_start_10
    invoke-static {v3}, Lfhf;->w(Ljava/io/Closeable;)V

    .line 549
    .line 550
    .line 551
    invoke-static {v7}, Lfhf;->w(Ljava/io/Closeable;)V

    .line 552
    .line 553
    .line 554
    move/from16 v3, v17

    .line 555
    .line 556
    const/4 v11, 0x1

    .line 557
    invoke-virtual {v0, v11, v3}, Ljava/io/File;->setReadable(ZZ)Z

    .line 558
    .line 559
    .line 560
    invoke-virtual {v0, v11, v3}, Ljava/io/File;->setExecutable(ZZ)Z

    .line 561
    .line 562
    .line 563
    invoke-virtual {v0, v11}, Ljava/io/File;->setWritable(Z)Z
    :try_end_10
    .catchall {:try_start_10 .. :try_end_10} :catchall_5

    .line 564
    .line 565
    .line 566
    :try_start_11
    iget-object v3, v5, Lgna;->a:Ljava/lang/Object;

    .line 567
    .line 568
    check-cast v3, Ljava/util/zip/ZipFile;
    :try_end_11
    .catch Ljava/io/IOException; {:try_start_11 .. :try_end_11} :catch_b

    .line 569
    .line 570
    goto :goto_11

    .line 571
    :cond_f
    move/from16 v13, v17

    .line 572
    .line 573
    :try_start_12
    invoke-virtual {v7, v8, v13, v9}, Ljava/io/OutputStream;->write([BII)V
    :try_end_12
    .catch Ljava/io/FileNotFoundException; {:try_start_12 .. :try_end_12} :catch_8
    .catch Ljava/io/IOException; {:try_start_12 .. :try_end_12} :catch_8
    .catchall {:try_start_12 .. :try_end_12} :catchall_2

    .line 574
    .line 575
    .line 576
    int-to-long v13, v9

    .line 577
    add-long/2addr v11, v13

    .line 578
    const/16 v17, 0x0

    .line 579
    .line 580
    goto :goto_e

    .line 581
    :catchall_2
    move-exception v0

    .line 582
    move-object v6, v3

    .line 583
    move-object/from16 v16, v7

    .line 584
    .line 585
    goto :goto_f

    .line 586
    :catchall_3
    move-exception v0

    .line 587
    move-object v6, v3

    .line 588
    goto :goto_f

    .line 589
    :catch_6
    move-object/from16 v7, v16

    .line 590
    .line 591
    goto :goto_10

    .line 592
    :catchall_4
    move-exception v0

    .line 593
    move-object/from16 v6, v16

    .line 594
    .line 595
    :goto_f
    :try_start_13
    invoke-static {v6}, Lfhf;->w(Ljava/io/Closeable;)V

    .line 596
    .line 597
    .line 598
    invoke-static/range {v16 .. v16}, Lfhf;->w(Ljava/io/Closeable;)V

    .line 599
    .line 600
    .line 601
    throw v0

    .line 602
    :catch_7
    move-object/from16 v3, v16

    .line 603
    .line 604
    move-object v7, v3

    .line 605
    :catch_8
    :cond_10
    :goto_10
    invoke-static {v3}, Lfhf;->w(Ljava/io/Closeable;)V

    .line 606
    .line 607
    .line 608
    invoke-static {v7}, Lfhf;->w(Ljava/io/Closeable;)V

    .line 609
    .line 610
    .line 611
    :catch_9
    :cond_11
    move v3, v4

    .line 612
    const/16 v17, 0x0

    .line 613
    .line 614
    goto/16 :goto_d

    .line 615
    .line 616
    :cond_12
    const-string v3, "FATAL! Couldn\'t extract the library from the APK!"

    .line 617
    .line 618
    invoke-virtual {v1, v3}, Lfpt;->b(Ljava/lang/String;)V
    :try_end_13
    .catchall {:try_start_13 .. :try_end_13} :catchall_5

    .line 619
    .line 620
    .line 621
    :try_start_14
    iget-object v3, v5, Lgna;->a:Ljava/lang/Object;

    .line 622
    .line 623
    check-cast v3, Ljava/util/zip/ZipFile;

    .line 624
    .line 625
    :goto_11
    invoke-virtual {v3}, Ljava/util/zip/ZipFile;->close()V
    :try_end_14
    .catch Ljava/io/IOException; {:try_start_14 .. :try_end_14} :catch_b

    .line 626
    .line 627
    .line 628
    goto :goto_14

    .line 629
    :catchall_5
    move-exception v0

    .line 630
    move-object v6, v5

    .line 631
    goto :goto_13

    .line 632
    :catchall_6
    move-exception v0

    .line 633
    move-object/from16 v16, v6

    .line 634
    .line 635
    :goto_12
    move-object/from16 v6, v16

    .line 636
    .line 637
    :goto_13
    if-eqz v6, :cond_13

    .line 638
    .line 639
    :try_start_15
    iget-object v1, v6, Lgna;->a:Ljava/lang/Object;

    .line 640
    .line 641
    check-cast v1, Ljava/util/zip/ZipFile;

    .line 642
    .line 643
    invoke-virtual {v1}, Ljava/util/zip/ZipFile;->close()V
    :try_end_15
    .catch Ljava/io/IOException; {:try_start_15 .. :try_end_15} :catch_a

    .line 644
    .line 645
    .line 646
    :catch_a
    :cond_13
    throw v0

    .line 647
    :cond_14
    move-object/from16 v16, v6

    .line 648
    .line 649
    :catch_b
    :goto_14
    invoke-virtual {v0}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 650
    .line 651
    .line 652
    move-result-object v0

    .line 653
    invoke-static {v0}, Ljava/lang/System;->load(Ljava/lang/String;)V

    .line 654
    .line 655
    .line 656
    iget-object v0, v1, Lfpt;->b:Ljava/lang/Object;

    .line 657
    .line 658
    invoke-interface {v0, v2}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 659
    .line 660
    .line 661
    const/4 v6, 0x2

    .line 662
    new-array v0, v6, [Ljava/lang/Object;

    .line 663
    .line 664
    const/16 v17, 0x0

    .line 665
    .line 666
    aput-object v2, v0, v17

    .line 667
    .line 668
    const/4 v11, 0x1

    .line 669
    aput-object v16, v0, v11

    .line 670
    .line 671
    const-string v2, "%s (%s) was re-linked!"

    .line 672
    .line 673
    invoke-virtual {v1, v2, v0}, Lfpt;->c(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 674
    .line 675
    .line 676
    goto :goto_15

    .line 677
    :cond_15
    move/from16 v17, v4

    .line 678
    .line 679
    move v11, v5

    .line 680
    new-array v0, v11, [Ljava/lang/Object;

    .line 681
    .line 682
    aput-object v2, v0, v17

    .line 683
    .line 684
    const-string v2, "%s already loaded previously!"

    .line 685
    .line 686
    invoke-virtual {v1, v2, v0}, Lfpt;->c(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 687
    .line 688
    .line 689
    :goto_15
    return-void
.end method


# virtual methods
.method public final b(Ljava/lang/String;)V
    .locals 4

    .line 1
    iget-object p0, p0, Lfpt;->a:Ljava/lang/Object;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    sget-object p0, Lsnb;->a:Lxhg;

    .line 6
    .line 7
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    check-cast p0, Lxhd;

    .line 12
    .line 13
    const/16 v0, 0x1b

    .line 14
    .line 15
    const-string v1, "OggOpusEncoders.java"

    .line 16
    .line 17
    const-string v2, "com/google/android/libraries/inputmethod/voice/audio/OggOpusEncoders"

    .line 18
    .line 19
    const-string v3, "maybeLoadNativeLibrary"

    .line 20
    .line 21
    invoke-interface {p0, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    check-cast p0, Lxhd;

    .line 26
    .line 27
    const-string v0, "%s"

    .line 28
    .line 29
    invoke-interface {p0, v0, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 30
    .line 31
    .line 32
    :cond_0
    return-void
.end method

.method public final varargs c(Ljava/lang/String;[Ljava/lang/Object;)V
    .locals 1

    .line 1
    sget-object v0, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 2
    .line 3
    invoke-static {v0, p1, p2}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    invoke-virtual {p0, p1}, Lfpt;->b(Ljava/lang/String;)V

    .line 8
    .line 9
    .line 10
    return-void
.end method

.method public final d(Landroid/content/Context;Ljava/lang/String;)V
    .locals 2

    .line 1
    if-eqz p1, :cond_1

    .line 2
    .line 3
    invoke-static {p2}, Lfhf;->u(Ljava/lang/CharSequence;)Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-nez v0, :cond_0

    .line 8
    .line 9
    const/4 v0, 0x1

    .line 10
    new-array v0, v0, [Ljava/lang/Object;

    .line 11
    .line 12
    const/4 v1, 0x0

    .line 13
    aput-object p2, v0, v1

    .line 14
    .line 15
    const-string v1, "Beginning load of %s..."

    .line 16
    .line 17
    invoke-virtual {p0, v1, v0}, Lfpt;->c(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 18
    .line 19
    .line 20
    invoke-direct {p0, p1, p2}, Lfpt;->g(Landroid/content/Context;Ljava/lang/String;)V

    .line 21
    .line 22
    .line 23
    return-void

    .line 24
    :cond_0
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 25
    .line 26
    const-string p1, "Given library is either null or empty"

    .line 27
    .line 28
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 29
    .line 30
    .line 31
    throw p0

    .line 32
    :cond_1
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 33
    .line 34
    const-string p1, "Given context is null"

    .line 35
    .line 36
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 37
    .line 38
    .line 39
    throw p0
.end method

.method public final f(Ljava/lang/StringBuilder;Lryf;)V
    .locals 1

    .line 1
    iget-object v0, p2, Lryf;->c:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast v0, Ljava/lang/String;

    .line 4
    .line 5
    invoke-virtual {p1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 6
    .line 7
    .line 8
    iget-object p0, p0, Lfpt;->b:Ljava/lang/Object;

    .line 9
    .line 10
    check-cast p0, Ljava/lang/String;

    .line 11
    .line 12
    invoke-virtual {p1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 13
    .line 14
    .line 15
    iget-object p0, p2, Lryf;->b:Ljava/lang/Object;

    .line 16
    .line 17
    check-cast p0, Ljava/lang/String;

    .line 18
    .line 19
    invoke-virtual {p1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 20
    .line 21
    .line 22
    return-void
.end method
