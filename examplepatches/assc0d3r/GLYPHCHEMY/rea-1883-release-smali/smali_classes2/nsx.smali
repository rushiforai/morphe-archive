.class public final Lnsx;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lxhg;

.field public static final b:Lwsg;

.field private static final c:Lwsg;

.field private static final d:Lwsg;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/contentsuggestion/common/ContentSuggestionUtils"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lnsx;->a:Lxhg;

    .line 8
    .line 9
    const/16 v0, 0x5f

    .line 10
    .line 11
    invoke-static {v0}, Lwsg;->b(C)Lwsg;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    invoke-virtual {v0}, Lwsg;->a()Lwsg;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    sput-object v0, Lnsx;->b:Lwsg;

    .line 20
    .line 21
    const-string v0, "-"

    .line 22
    .line 23
    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    invoke-static {v0}, Lwsg;->e(Ljava/util/regex/Pattern;)Lwsg;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    invoke-virtual {v0}, Lwsg;->a()Lwsg;

    .line 32
    .line 33
    .line 34
    move-result-object v0

    .line 35
    sput-object v0, Lnsx;->c:Lwsg;

    .line 36
    .line 37
    const-string v0, "="

    .line 38
    .line 39
    invoke-static {v0}, Lwsg;->d(Ljava/lang/String;)Lwsg;

    .line 40
    .line 41
    .line 42
    move-result-object v0

    .line 43
    invoke-virtual {v0}, Lwsg;->a()Lwsg;

    .line 44
    .line 45
    .line 46
    move-result-object v0

    .line 47
    sput-object v0, Lnsx;->d:Lwsg;

    .line 48
    .line 49
    sget-object v0, Laauz;->a:Lwrg;

    .line 50
    .line 51
    return-void
.end method

.method public static a(Landroid/content/Context;Landroid/icu/text/BreakIterator;Loen;Ljava/lang/String;ZLjava/util/concurrent/Executor;)Lorm;
    .locals 1

    .line 1
    invoke-static {p0}, Lodz;->a(Landroid/content/Context;)Lodz;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-virtual {p0}, Lodz;->b()Lorm;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    new-instance v0, Lnsw;

    .line 10
    .line 11
    invoke-direct {v0, p1, p2, p3, p4}, Lnsw;-><init>(Landroid/icu/text/BreakIterator;Loen;Ljava/lang/String;Z)V

    .line 12
    .line 13
    .line 14
    invoke-virtual {p0, v0, p5}, Lorm;->s(Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    return-object p0
.end method

.method public static b(Landroid/content/Context;Lwyx;Ljava/util/concurrent/Executor;)Lorm;
    .locals 2

    .line 1
    invoke-static {p0}, Lodz;->a(Landroid/content/Context;)Lodz;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-virtual {p0}, Lodz;->b()Lorm;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    new-instance v0, Ljzj;

    .line 10
    .line 11
    const/16 v1, 0xc

    .line 12
    .line 13
    invoke-direct {v0, p1, v1}, Ljzj;-><init>(Ljava/lang/Object;I)V

    .line 14
    .line 15
    .line 16
    invoke-virtual {p0, v0, p2}, Lorm;->s(Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    return-object p0
.end method

.method public static c(Lozf;)Lozf;
    .locals 18

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    sget-object v0, Lnvz;->a:Lomh;

    .line 4
    .line 5
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    check-cast v0, Ljava/lang/Boolean;

    .line 10
    .line 11
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    if-eqz v0, :cond_2c

    .line 16
    .line 17
    :try_start_0
    new-instance v0, Laavh;

    .line 18
    .line 19
    invoke-direct {v0}, Laavh;-><init>()V

    .line 20
    .line 21
    .line 22
    sget-object v2, Lnvz;->b:Lomh;

    .line 23
    .line 24
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    .line 25
    .line 26
    .line 27
    move-result-object v2

    .line 28
    check-cast v2, Ljava/lang/String;

    .line 29
    .line 30
    invoke-virtual {v2}, Ljava/lang/String;->isEmpty()Z

    .line 31
    .line 32
    .line 33
    move-result v3

    .line 34
    const/4 v5, 0x1

    .line 35
    if-eqz v3, :cond_0

    .line 36
    .line 37
    sget-object v3, Lxei;->b:Lwze;

    .line 38
    .line 39
    move/from16 v16, v5

    .line 40
    .line 41
    goto/16 :goto_8

    .line 42
    .line 43
    :cond_0
    new-instance v3, Ljava/util/EnumMap;

    .line 44
    .line 45
    const-class v7, Laavd;

    .line 46
    .line 47
    invoke-direct {v3, v7}, Ljava/util/EnumMap;-><init>(Ljava/lang/Class;)V

    .line 48
    .line 49
    .line 50
    const/4 v7, 0x0

    .line 51
    const/4 v8, 0x0

    .line 52
    :goto_0
    invoke-virtual {v2}, Ljava/lang/String;->length()I

    .line 53
    .line 54
    .line 55
    move-result v9

    .line 56
    if-ge v7, v9, :cond_13

    .line 57
    .line 58
    invoke-virtual {v2, v7}, Ljava/lang/String;->charAt(I)C

    .line 59
    .line 60
    .line 61
    move-result v9

    .line 62
    const/16 v10, 0x2d

    .line 63
    .line 64
    if-eq v9, v10, :cond_12

    .line 65
    .line 66
    invoke-virtual {v2, v7}, Ljava/lang/String;->charAt(I)C

    .line 67
    .line 68
    .line 69
    move-result v9

    .line 70
    invoke-static {v9}, Ljava/lang/Character;->isUpperCase(C)Z

    .line 71
    .line 72
    .line 73
    move-result v9

    .line 74
    const/4 v11, -0x1

    .line 75
    move v12, v5

    .line 76
    move v13, v11

    .line 77
    const/4 v14, 0x0

    .line 78
    :goto_1
    const/4 v15, 0x3

    .line 79
    if-gt v12, v15, :cond_4

    .line 80
    .line 81
    add-int v15, v7, v12

    .line 82
    .line 83
    invoke-virtual {v2}, Ljava/lang/String;->length()I

    .line 84
    .line 85
    .line 86
    move-result v4

    .line 87
    if-gt v15, v4, :cond_4

    .line 88
    .line 89
    add-int/lit8 v4, v15, -0x1

    .line 90
    .line 91
    invoke-virtual {v2, v4}, Ljava/lang/String;->charAt(I)C

    .line 92
    .line 93
    .line 94
    move-result v4

    .line 95
    if-eq v4, v10, :cond_4

    .line 96
    .line 97
    invoke-virtual {v2, v7, v15}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 98
    .line 99
    .line 100
    move-result-object v4

    .line 101
    if-eqz v9, :cond_1

    .line 102
    .line 103
    invoke-static {v4}, Lwcs;->z(Ljava/lang/String;)Ljava/lang/String;

    .line 104
    .line 105
    .line 106
    move-result-object v4

    .line 107
    :cond_1
    sget-object v15, Laavb;->a:Ljava/util/Map;

    .line 108
    .line 109
    invoke-interface {v15, v4}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z

    .line 110
    .line 111
    .line 112
    move-result v15
    :try_end_0
    .catch Ljava/lang/IllegalArgumentException; {:try_start_0 .. :try_end_0} :catch_3
    .catch Laavg; {:try_start_0 .. :try_end_0} :catch_2
    .catch Lmqq; {:try_start_0 .. :try_end_0} :catch_1

    .line 113
    if-ne v5, v15, :cond_2

    .line 114
    .line 115
    move-object v14, v4

    .line 116
    :cond_2
    if-ne v5, v15, :cond_3

    .line 117
    .line 118
    move v13, v12

    .line 119
    :cond_3
    add-int/lit8 v12, v12, 0x1

    .line 120
    .line 121
    goto :goto_1

    .line 122
    :cond_4
    const-string v4, ": "

    .line 123
    .line 124
    if-eq v13, v11, :cond_11

    .line 125
    .line 126
    :try_start_1
    new-instance v10, Laave;

    .line 127
    .line 128
    invoke-direct {v10}, Ljava/lang/Object;-><init>()V

    .line 129
    .line 130
    .line 131
    iput-object v14, v10, Laave;->e:Ljava/lang/Object;

    .line 132
    .line 133
    iput v7, v10, Laave;->a:I

    .line 134
    .line 135
    iput v13, v10, Laave;->b:I

    .line 136
    .line 137
    iput-boolean v9, v10, Laave;->d:Z

    .line 138
    .line 139
    sget-object v9, Laavb;->a:Ljava/util/Map;

    .line 140
    .line 141
    iget-object v11, v10, Laave;->e:Ljava/lang/Object;

    .line 142
    .line 143
    invoke-interface {v9, v11}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 144
    .line 145
    .line 146
    move-result-object v9

    .line 147
    check-cast v9, Ljava/util/List;

    .line 148
    .line 149
    invoke-interface {v9}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 150
    .line 151
    .line 152
    move-result-object v9

    .line 153
    const/4 v11, 0x0

    .line 154
    :goto_2
    invoke-interface {v9}, Ljava/util/Iterator;->hasNext()Z

    .line 155
    .line 156
    .line 157
    move-result v12

    .line 158
    if-eqz v12, :cond_f

    .line 159
    .line 160
    invoke-interface {v9}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 161
    .line 162
    .line 163
    move-result-object v11

    .line 164
    check-cast v11, Laava;

    .line 165
    .line 166
    iget v12, v10, Laave;->b:I

    .line 167
    .line 168
    add-int/2addr v12, v7

    .line 169
    invoke-static {v2, v12}, Lzyx;->a(Ljava/lang/String;I)I

    .line 170
    .line 171
    .line 172
    move-result v12

    .line 173
    sub-int v13, v12, v7

    .line 174
    .line 175
    iput v13, v10, Laave;->c:I

    .line 176
    .line 177
    iget-object v13, v11, Laava;->b:Laavc;

    .line 178
    .line 179
    invoke-virtual {v2}, Ljava/lang/String;->length()I

    .line 180
    .line 181
    .line 182
    move-result v14

    .line 183
    if-ge v12, v14, :cond_8

    .line 184
    .line 185
    iget-boolean v14, v10, Laave;->d:Z

    .line 186
    .line 187
    if-eqz v14, :cond_5

    .line 188
    .line 189
    sget-object v14, Laavc;->a:Laavc;

    .line 190
    .line 191
    if-ne v13, v14, :cond_5

    .line 192
    .line 193
    add-int/lit8 v14, v12, 0x1

    .line 194
    .line 195
    invoke-static {v2, v14}, Lzyx;->a(Ljava/lang/String;I)I

    .line 196
    .line 197
    .line 198
    move-result v14

    .line 199
    :goto_3
    invoke-virtual {v2}, Ljava/lang/String;->length()I

    .line 200
    .line 201
    .line 202
    move-result v15

    .line 203
    if-ge v12, v15, :cond_8

    .line 204
    .line 205
    iget v15, v10, Laave;->c:I

    .line 206
    .line 207
    move/from16 v16, v5

    .line 208
    .line 209
    iget v5, v10, Laave;->b:I

    .line 210
    .line 211
    sub-int/2addr v15, v5

    .line 212
    sub-int v5, v14, v12

    .line 213
    .line 214
    add-int/2addr v15, v5

    .line 215
    const/16 v5, 0xc

    .line 216
    .line 217
    if-gt v15, v5, :cond_9

    .line 218
    .line 219
    add-int/lit8 v5, v14, 0x1

    .line 220
    .line 221
    invoke-static {v2, v5}, Lzyx;->a(Ljava/lang/String;I)I

    .line 222
    .line 223
    .line 224
    move-result v5

    .line 225
    sub-int v12, v14, v7

    .line 226
    .line 227
    iput v12, v10, Laave;->c:I

    .line 228
    .line 229
    move v12, v14

    .line 230
    move v14, v5

    .line 231
    move/from16 v5, v16

    .line 232
    .line 233
    goto :goto_3

    .line 234
    :cond_5
    move/from16 v16, v5

    .line 235
    .line 236
    sget-object v5, Laavc;->f:Laavc;

    .line 237
    .line 238
    if-ne v13, v5, :cond_9

    .line 239
    .line 240
    add-int/lit8 v5, v12, 0x1

    .line 241
    .line 242
    invoke-static {v2, v5}, Lzyx;->a(Ljava/lang/String;I)I

    .line 243
    .line 244
    .line 245
    move-result v5

    .line 246
    :goto_4
    add-int/lit8 v12, v12, 0x1

    .line 247
    .line 248
    invoke-virtual {v2}, Ljava/lang/String;->length()I

    .line 249
    .line 250
    .line 251
    move-result v14

    .line 252
    if-ge v12, v14, :cond_9

    .line 253
    .line 254
    invoke-virtual {v2, v12}, Ljava/lang/String;->charAt(I)C

    .line 255
    .line 256
    .line 257
    move-result v14

    .line 258
    invoke-virtual {v2, v12}, Ljava/lang/String;->charAt(I)C

    .line 259
    .line 260
    .line 261
    move-result v15

    .line 262
    const/16 v6, 0x30

    .line 263
    .line 264
    if-lt v15, v6, :cond_6

    .line 265
    .line 266
    invoke-virtual {v2, v12}, Ljava/lang/String;->charAt(I)C

    .line 267
    .line 268
    .line 269
    move-result v6

    .line 270
    const/16 v12, 0x39

    .line 271
    .line 272
    if-gt v6, v12, :cond_6

    .line 273
    .line 274
    move/from16 v6, v16

    .line 275
    .line 276
    goto :goto_5

    .line 277
    :cond_6
    const/4 v6, 0x0

    .line 278
    :goto_5
    const/16 v12, 0x2e

    .line 279
    .line 280
    if-eq v14, v12, :cond_7

    .line 281
    .line 282
    if-eqz v6, :cond_9

    .line 283
    .line 284
    :cond_7
    add-int/lit8 v6, v5, 0x1

    .line 285
    .line 286
    invoke-static {v2, v6}, Lzyx;->a(Ljava/lang/String;I)I

    .line 287
    .line 288
    .line 289
    move-result v6

    .line 290
    sub-int v12, v5, v7

    .line 291
    .line 292
    iput v12, v10, Laave;->c:I

    .line 293
    .line 294
    move v12, v5

    .line 295
    move v5, v6

    .line 296
    goto :goto_4

    .line 297
    :cond_8
    move/from16 v16, v5

    .line 298
    .line 299
    :cond_9
    sget-object v5, Laavc;->a:Laavc;

    .line 300
    .line 301
    if-ne v13, v5, :cond_a

    .line 302
    .line 303
    iget v5, v10, Laave;->c:I

    .line 304
    .line 305
    iget v6, v10, Laave;->b:I

    .line 306
    .line 307
    sub-int/2addr v5, v6

    .line 308
    if-eqz v5, :cond_c

    .line 309
    .line 310
    :cond_a
    sget-object v5, Laavc;->f:Laavc;

    .line 311
    .line 312
    if-ne v13, v5, :cond_b

    .line 313
    .line 314
    iget v5, v10, Laave;->c:I

    .line 315
    .line 316
    iget v6, v10, Laave;->b:I

    .line 317
    .line 318
    sub-int/2addr v5, v6

    .line 319
    if-eqz v5, :cond_c

    .line 320
    .line 321
    :cond_b
    sget-object v5, Laavc;->b:Laavc;

    .line 322
    .line 323
    if-ne v13, v5, :cond_d

    .line 324
    .line 325
    iget v5, v10, Laave;->c:I

    .line 326
    .line 327
    iget v6, v10, Laave;->b:I

    .line 328
    .line 329
    sub-int/2addr v5, v6

    .line 330
    if-lez v5, :cond_d

    .line 331
    .line 332
    :cond_c
    const/4 v5, 0x0

    .line 333
    goto :goto_6

    .line 334
    :cond_d
    move/from16 v5, v16

    .line 335
    .line 336
    :goto_6
    if-eqz v5, :cond_e

    .line 337
    .line 338
    move-object v8, v11

    .line 339
    move v11, v5

    .line 340
    goto :goto_7

    .line 341
    :cond_e
    move v11, v5

    .line 342
    move/from16 v5, v16

    .line 343
    .line 344
    goto/16 :goto_2

    .line 345
    .line 346
    :cond_f
    move/from16 v16, v5

    .line 347
    .line 348
    :goto_7
    if-eqz v11, :cond_10

    .line 349
    .line 350
    iget-object v4, v8, Laava;->a:Laavd;

    .line 351
    .line 352
    invoke-interface {v3, v4, v10}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 353
    .line 354
    .line 355
    iget v4, v10, Laave;->c:I

    .line 356
    .line 357
    add-int/2addr v7, v4

    .line 358
    add-int/lit8 v7, v7, 0x1

    .line 359
    .line 360
    move/from16 v5, v16

    .line 361
    .line 362
    goto/16 :goto_0

    .line 363
    .line 364
    :cond_10
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 365
    .line 366
    new-instance v3, Ljava/lang/StringBuilder;

    .line 367
    .line 368
    invoke-direct {v3}, Ljava/lang/StringBuilder;-><init>()V

    .line 369
    .line 370
    .line 371
    const-string v5, "Could not parse option at index "

    .line 372
    .line 373
    invoke-virtual {v3, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 374
    .line 375
    .line 376
    invoke-virtual {v3, v7}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 377
    .line 378
    .line 379
    invoke-virtual {v3, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 380
    .line 381
    .line 382
    invoke-virtual {v3, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 383
    .line 384
    .line 385
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 386
    .line 387
    .line 388
    move-result-object v2

    .line 389
    invoke-direct {v0, v2}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 390
    .line 391
    .line 392
    throw v0

    .line 393
    :cond_11
    new-instance v0, Laavg;

    .line 394
    .line 395
    new-instance v3, Ljava/lang/StringBuilder;

    .line 396
    .line 397
    invoke-direct {v3}, Ljava/lang/StringBuilder;-><init>()V

    .line 398
    .line 399
    .line 400
    const-string v5, "Unrecognized url option at index "

    .line 401
    .line 402
    invoke-virtual {v3, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 403
    .line 404
    .line 405
    invoke-virtual {v3, v7}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 406
    .line 407
    .line 408
    invoke-virtual {v3, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 409
    .line 410
    .line 411
    invoke-virtual {v3, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 412
    .line 413
    .line 414
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 415
    .line 416
    .line 417
    move-result-object v2

    .line 418
    invoke-direct {v0, v2}, Laavg;-><init>(Ljava/lang/String;)V

    .line 419
    .line 420
    .line 421
    throw v0

    .line 422
    :cond_12
    new-instance v0, Laavg;

    .line 423
    .line 424
    const-string v2, "Token of zero length found at index "

    .line 425
    .line 426
    invoke-static {v7, v2}, La;->cd(ILjava/lang/String;)Ljava/lang/String;

    .line 427
    .line 428
    .line 429
    move-result-object v2

    .line 430
    invoke-direct {v0, v2}, Laavg;-><init>(Ljava/lang/String;)V

    .line 431
    .line 432
    .line 433
    throw v0

    .line 434
    :cond_13
    move/from16 v16, v5

    .line 435
    .line 436
    invoke-static {v3}, Lwcs;->T(Ljava/util/Map;)Lwze;

    .line 437
    .line 438
    .line 439
    move-result-object v3

    .line 440
    :goto_8
    new-instance v4, Ljava/util/EnumMap;

    .line 441
    .line 442
    const-class v5, Laavd;

    .line 443
    .line 444
    invoke-direct {v4, v5}, Ljava/util/EnumMap;-><init>(Ljava/lang/Class;)V

    .line 445
    .line 446
    .line 447
    invoke-virtual {v4, v3}, Ljava/util/EnumMap;->putAll(Ljava/util/Map;)V

    .line 448
    .line 449
    .line 450
    invoke-virtual {v0, v2, v4}, Laavh;->b(Ljava/lang/String;Ljava/util/EnumMap;)V

    .line 451
    .line 452
    .line 453
    new-instance v2, Lzzx;

    .line 454
    .line 455
    invoke-direct {v2, v0}, Lzzx;-><init>(Laavh;)V

    .line 456
    .line 457
    .line 458
    sget-object v0, Laavd;->b:Laavd;

    .line 459
    .line 460
    invoke-virtual {v2, v0}, Lzzx;->a(Laavd;)Lj$/util/Optional;

    .line 461
    .line 462
    .line 463
    move-result-object v3

    .line 464
    invoke-static {v3}, Lwrk;->g(Lj$/util/Optional;)Lwrk;

    .line 465
    .line 466
    .line 467
    move-result-object v3

    .line 468
    sget-object v4, Laavd;->e:Laavd;

    .line 469
    .line 470
    invoke-virtual {v2, v4}, Lzzx;->a(Laavd;)Lj$/util/Optional;

    .line 471
    .line 472
    .line 473
    move-result-object v6

    .line 474
    invoke-static {v6}, Lwrk;->g(Lj$/util/Optional;)Lwrk;

    .line 475
    .line 476
    .line 477
    move-result-object v6

    .line 478
    new-instance v7, Laavh;

    .line 479
    .line 480
    invoke-direct {v7, v2}, Laavh;-><init>(Lzzx;)V

    .line 481
    .line 482
    .line 483
    invoke-virtual {v7, v0}, Laavh;->a(Laavd;)V

    .line 484
    .line 485
    .line 486
    invoke-virtual {v7, v4}, Laavh;->a(Laavd;)V

    .line 487
    .line 488
    .line 489
    new-instance v0, Lzzx;

    .line 490
    .line 491
    invoke-direct {v0, v7}, Lzzx;-><init>(Laavh;)V

    .line 492
    .line 493
    .line 494
    invoke-virtual {v3}, Lwrk;->f()Z

    .line 495
    .line 496
    .line 497
    move-result v4

    .line 498
    if-eqz v4, :cond_17

    .line 499
    .line 500
    invoke-virtual {v6}, Lwrk;->f()Z

    .line 501
    .line 502
    .line 503
    move-result v4

    .line 504
    if-eqz v4, :cond_17

    .line 505
    .line 506
    iget v4, v1, Lozf;->f:I

    .line 507
    .line 508
    invoke-virtual {v3}, Lwrk;->b()Ljava/lang/Object;

    .line 509
    .line 510
    .line 511
    move-result-object v7

    .line 512
    check-cast v7, Ljava/lang/Integer;

    .line 513
    .line 514
    invoke-virtual {v7}, Ljava/lang/Integer;->intValue()I

    .line 515
    .line 516
    .line 517
    move-result v7

    .line 518
    if-ne v4, v7, :cond_17

    .line 519
    .line 520
    iget v4, v1, Lozf;->g:I

    .line 521
    .line 522
    invoke-virtual {v6}, Lwrk;->b()Ljava/lang/Object;

    .line 523
    .line 524
    .line 525
    move-result-object v7

    .line 526
    check-cast v7, Ljava/lang/Integer;

    .line 527
    .line 528
    invoke-virtual {v7}, Ljava/lang/Integer;->intValue()I

    .line 529
    .line 530
    .line 531
    move-result v7

    .line 532
    if-ne v4, v7, :cond_17

    .line 533
    .line 534
    iget-object v4, v0, Lzzx;->c:Ljava/lang/Object;

    .line 535
    .line 536
    iget-object v0, v0, Lzzx;->b:Ljava/lang/Object;

    .line 537
    .line 538
    invoke-static {v5}, Ljava/util/EnumSet;->noneOf(Ljava/lang/Class;)Ljava/util/EnumSet;

    .line 539
    .line 540
    .line 541
    move-result-object v5

    .line 542
    invoke-interface {v4}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 543
    .line 544
    .line 545
    move-result-object v4

    .line 546
    invoke-interface {v4}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 547
    .line 548
    .line 549
    move-result-object v4

    .line 550
    :goto_9
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 551
    .line 552
    .line 553
    move-result v7

    .line 554
    if-eqz v7, :cond_15

    .line 555
    .line 556
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 557
    .line 558
    .line 559
    move-result-object v7

    .line 560
    check-cast v7, Ljava/util/Map$Entry;

    .line 561
    .line 562
    invoke-interface {v7}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 563
    .line 564
    .line 565
    move-result-object v7

    .line 566
    check-cast v7, Laavd;

    .line 567
    .line 568
    invoke-interface {v0, v7}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z

    .line 569
    .line 570
    .line 571
    move-result v8

    .line 572
    if-nez v8, :cond_14

    .line 573
    .line 574
    invoke-virtual {v5, v7}, Ljava/util/EnumSet;->add(Ljava/lang/Object;)Z

    .line 575
    .line 576
    .line 577
    :cond_14
    goto :goto_9

    .line 578
    :cond_15
    invoke-interface {v0}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 579
    .line 580
    .line 581
    move-result-object v0

    .line 582
    invoke-interface {v0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 583
    .line 584
    .line 585
    move-result-object v0

    .line 586
    :goto_a
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 587
    .line 588
    .line 589
    move-result v4

    .line 590
    if-eqz v4, :cond_16

    .line 591
    .line 592
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 593
    .line 594
    .line 595
    move-result-object v4

    .line 596
    check-cast v4, Ljava/util/Map$Entry;

    .line 597
    .line 598
    invoke-interface {v4}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 599
    .line 600
    .line 601
    move-result-object v7

    .line 602
    check-cast v7, Laavd;

    .line 603
    .line 604
    invoke-interface {v4}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 605
    .line 606
    .line 607
    move-result-object v4

    .line 608
    check-cast v4, Laaqg;

    .line 609
    .line 610
    iget-object v4, v4, Laaqg;->a:Ljava/lang/Object;

    .line 611
    .line 612
    goto :goto_a

    .line 613
    :cond_16
    invoke-interface {v5}, Ljava/util/Set;->size()I

    .line 614
    .line 615
    .line 616
    move-result v0

    .line 617
    if-lez v0, :cond_2c

    .line 618
    .line 619
    :cond_17
    new-instance v0, Loze;

    .line 620
    .line 621
    invoke-direct {v0, v1}, Loze;-><init>(Lozf;)V

    .line 622
    .line 623
    .line 624
    invoke-virtual {v3}, Lwrk;->f()Z

    .line 625
    .line 626
    .line 627
    move-result v4

    .line 628
    if-eqz v4, :cond_18

    .line 629
    .line 630
    invoke-virtual {v3}, Lwrk;->b()Ljava/lang/Object;

    .line 631
    .line 632
    .line 633
    move-result-object v3

    .line 634
    check-cast v3, Ljava/lang/Integer;

    .line 635
    .line 636
    invoke-virtual {v3}, Ljava/lang/Integer;->intValue()I

    .line 637
    .line 638
    .line 639
    move-result v3

    .line 640
    invoke-virtual {v0, v3}, Loze;->v(I)V

    .line 641
    .line 642
    .line 643
    :cond_18
    invoke-virtual {v6}, Lwrk;->f()Z

    .line 644
    .line 645
    .line 646
    move-result v3

    .line 647
    if-eqz v3, :cond_19

    .line 648
    .line 649
    invoke-virtual {v6}, Lwrk;->b()Ljava/lang/Object;

    .line 650
    .line 651
    .line 652
    move-result-object v3

    .line 653
    check-cast v3, Ljava/lang/Integer;

    .line 654
    .line 655
    invoke-virtual {v3}, Ljava/lang/Integer;->intValue()I

    .line 656
    .line 657
    .line 658
    move-result v3

    .line 659
    invoke-virtual {v0, v3}, Loze;->j(I)V

    .line 660
    .line 661
    .line 662
    :cond_19
    sget-object v3, Lnsx;->d:Lwsg;

    .line 663
    .line 664
    iget-object v4, v1, Lozf;->j:Landroid/net/Uri;

    .line 665
    .line 666
    invoke-virtual {v4}, Landroid/net/Uri;->toString()Ljava/lang/String;

    .line 667
    .line 668
    .line 669
    move-result-object v4

    .line 670
    invoke-virtual {v3, v4}, Lwsg;->l(Ljava/lang/CharSequence;)Ljava/util/List;

    .line 671
    .line 672
    .line 673
    move-result-object v3

    .line 674
    const/4 v4, 0x0

    .line 675
    invoke-interface {v3, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 676
    .line 677
    .line 678
    move-result-object v3

    .line 679
    check-cast v3, Ljava/lang/String;

    .line 680
    .line 681
    sget-object v4, Laavf;->a:Lwrg;

    .line 682
    .line 683
    new-instance v4, Laavh;

    .line 684
    .line 685
    invoke-direct {v4, v2}, Laavh;-><init>(Lzzx;)V

    .line 686
    .line 687
    .line 688
    invoke-static {v3}, Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;

    .line 689
    .line 690
    .line 691
    move-result-object v2
    :try_end_1
    .catch Ljava/lang/IllegalArgumentException; {:try_start_1 .. :try_end_1} :catch_3
    .catch Laavg; {:try_start_1 .. :try_end_1} :catch_2
    .catch Lmqq; {:try_start_1 .. :try_end_1} :catch_1

    .line 692
    :try_start_2
    invoke-static {v2}, Lotv;->t(Landroid/net/Uri;)Ljava/lang/String;

    .line 693
    .line 694
    .line 695
    move-result-object v3

    .line 696
    if-eqz v3, :cond_1a

    .line 697
    .line 698
    move/from16 v3, v16

    .line 699
    .line 700
    goto :goto_b

    .line 701
    :cond_1a
    const/4 v3, 0x0

    .line 702
    :goto_b
    const-string v5, "url path is null"

    .line 703
    .line 704
    invoke-static {v3, v5}, Lwcs;->bi(ZLjava/lang/Object;)V

    .line 705
    .line 706
    .line 707
    invoke-static {v2}, Lotv;->t(Landroid/net/Uri;)Ljava/lang/String;

    .line 708
    .line 709
    .line 710
    move-result-object v3

    .line 711
    const-string v5, "="

    .line 712
    .line 713
    invoke-virtual {v3, v5}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    .line 714
    .line 715
    .line 716
    move-result v5

    .line 717
    if-nez v5, :cond_2b

    .line 718
    .line 719
    iget-object v5, v4, Laavh;->a:Ljava/lang/Object;

    .line 720
    .line 721
    iget-object v6, v4, Laavh;->b:Ljava/lang/Object;

    .line 722
    .line 723
    iget-object v4, v4, Laavh;->c:Ljava/lang/Object;

    .line 724
    .line 725
    invoke-interface {v4}, Ljava/util/Map;->size()I

    .line 726
    .line 727
    .line 728
    move-result v7
    :try_end_2
    .catch Laaux; {:try_start_2 .. :try_end_2} :catch_0
    .catch Ljava/lang/IllegalArgumentException; {:try_start_2 .. :try_end_2} :catch_3
    .catch Laavg; {:try_start_2 .. :try_end_2} :catch_2
    .catch Lmqq; {:try_start_2 .. :try_end_2} :catch_1

    .line 729
    const-string v8, ""

    .line 730
    .line 731
    if-nez v7, :cond_1b

    .line 732
    .line 733
    :try_start_3
    move-object v4, v5

    .line 734
    check-cast v4, Ljava/lang/String;

    .line 735
    .line 736
    invoke-virtual {v4}, Ljava/lang/String;->isEmpty()Z

    .line 737
    .line 738
    .line 739
    move-result v4

    .line 740
    if-nez v4, :cond_1f

    .line 741
    .line 742
    invoke-static {v5}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 743
    .line 744
    .line 745
    move-result-object v4

    .line 746
    invoke-virtual {v8, v4}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 747
    .line 748
    .line 749
    move-result-object v8

    .line 750
    goto :goto_e

    .line 751
    :cond_1b
    new-instance v7, Ljava/util/ArrayList;

    .line 752
    .line 753
    invoke-direct {v7}, Ljava/util/ArrayList;-><init>()V

    .line 754
    .line 755
    .line 756
    invoke-interface {v6}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 757
    .line 758
    .line 759
    move-result-object v6

    .line 760
    invoke-interface {v6}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 761
    .line 762
    .line 763
    move-result-object v6

    .line 764
    invoke-interface {v4}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 765
    .line 766
    .line 767
    move-result-object v4

    .line 768
    invoke-interface {v4}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 769
    .line 770
    .line 771
    move-result-object v4

    .line 772
    invoke-interface {v6}, Ljava/util/Iterator;->hasNext()Z

    .line 773
    .line 774
    .line 775
    move-result v9

    .line 776
    if-eqz v9, :cond_1c

    .line 777
    .line 778
    invoke-interface {v6}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 779
    .line 780
    .line 781
    move-result-object v9

    .line 782
    check-cast v9, Ljava/util/Map$Entry;

    .line 783
    .line 784
    goto :goto_c

    .line 785
    :cond_1c
    const/4 v9, 0x0

    .line 786
    :goto_c
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 787
    .line 788
    .line 789
    move-result v10

    .line 790
    if-eqz v10, :cond_1d

    .line 791
    .line 792
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 793
    .line 794
    .line 795
    move-result-object v10

    .line 796
    check-cast v10, Ljava/util/Map$Entry;

    .line 797
    .line 798
    move-object v12, v9

    .line 799
    move-object v13, v10

    .line 800
    const/4 v9, 0x0

    .line 801
    const/4 v10, 0x0

    .line 802
    const/4 v11, 0x0

    .line 803
    goto :goto_d

    .line 804
    :cond_1d
    move-object v12, v9

    .line 805
    const/4 v9, 0x0

    .line 806
    const/4 v10, 0x0

    .line 807
    const/4 v11, 0x0

    .line 808
    const/4 v13, 0x0

    .line 809
    :goto_d
    if-nez v12, :cond_21

    .line 810
    .line 811
    if-nez v13, :cond_21

    .line 812
    .line 813
    if-eqz v9, :cond_1e

    .line 814
    .line 815
    check-cast v5, Ljava/lang/String;

    .line 816
    .line 817
    invoke-virtual {v5, v10, v11}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 818
    .line 819
    .line 820
    move-result-object v4

    .line 821
    invoke-interface {v7, v4}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 822
    .line 823
    .line 824
    :cond_1e
    invoke-interface {v7}, Ljava/util/List;->isEmpty()Z

    .line 825
    .line 826
    .line 827
    move-result v4

    .line 828
    if-nez v4, :cond_1f

    .line 829
    .line 830
    sget-object v4, Laavf;->a:Lwrg;

    .line 831
    .line 832
    invoke-virtual {v4, v7}, Lwrg;->b(Ljava/lang/Iterable;)Ljava/lang/String;

    .line 833
    .line 834
    .line 835
    move-result-object v4

    .line 836
    invoke-virtual {v8, v4}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 837
    .line 838
    .line 839
    move-result-object v8

    .line 840
    :cond_1f
    :goto_e
    invoke-virtual {v8}, Ljava/lang/String;->isEmpty()Z

    .line 841
    .line 842
    .line 843
    move-result v4

    .line 844
    if-nez v4, :cond_20

    .line 845
    .line 846
    sget-object v4, Laauz;->b:Lwrg;

    .line 847
    .line 848
    const/4 v14, 0x0

    .line 849
    new-array v5, v14, [Ljava/lang/Object;

    .line 850
    .line 851
    invoke-virtual {v4, v3, v8, v5}, Lwrg;->g(Ljava/lang/Object;Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/String;

    .line 852
    .line 853
    .line 854
    move-result-object v3

    .line 855
    :cond_20
    invoke-virtual {v2}, Landroid/net/Uri;->buildUpon()Landroid/net/Uri$Builder;

    .line 856
    .line 857
    .line 858
    move-result-object v2

    .line 859
    invoke-virtual {v2, v3}, Landroid/net/Uri$Builder;->encodedPath(Ljava/lang/String;)Landroid/net/Uri$Builder;

    .line 860
    .line 861
    .line 862
    move-result-object v2

    .line 863
    invoke-virtual {v2}, Landroid/net/Uri$Builder;->build()Landroid/net/Uri;

    .line 864
    .line 865
    .line 866
    move-result-object v2
    :try_end_3
    .catch Laaux; {:try_start_3 .. :try_end_3} :catch_0
    .catch Ljava/lang/IllegalArgumentException; {:try_start_3 .. :try_end_3} :catch_3
    .catch Laavg; {:try_start_3 .. :try_end_3} :catch_2
    .catch Lmqq; {:try_start_3 .. :try_end_3} :catch_1

    .line 867
    :try_start_4
    sget-object v3, Lqnz;->u:Lqnz;

    .line 868
    .line 869
    invoke-static {v2, v3}, Lowi;->c(Landroid/net/Uri;Lqnz;)Ljava/lang/Object;

    .line 870
    .line 871
    .line 872
    move-result-object v2

    .line 873
    invoke-virtual {v0, v2}, Loze;->i(Ljava/lang/Object;)V

    .line 874
    .line 875
    .line 876
    sget-object v2, Lxei;->b:Lwze;

    .line 877
    .line 878
    invoke-virtual {v0, v2}, Loze;->n(Lwze;)V

    .line 879
    .line 880
    .line 881
    invoke-virtual {v0}, Loze;->a()Lozf;

    .line 882
    .line 883
    .line 884
    move-result-object v0
    :try_end_4
    .catch Ljava/lang/IllegalArgumentException; {:try_start_4 .. :try_end_4} :catch_3
    .catch Laavg; {:try_start_4 .. :try_end_4} :catch_2
    .catch Lmqq; {:try_start_4 .. :try_end_4} :catch_1

    .line 885
    move-object v1, v0

    .line 886
    return-object v1

    .line 887
    :cond_21
    const/4 v14, 0x0

    .line 888
    if-nez v13, :cond_22

    .line 889
    .line 890
    move/from16 v15, v16

    .line 891
    .line 892
    goto :goto_f

    .line 893
    :cond_22
    if-nez v12, :cond_23

    .line 894
    .line 895
    move v15, v14

    .line 896
    goto :goto_f

    .line 897
    :cond_23
    :try_start_5
    invoke-interface {v12}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 898
    .line 899
    .line 900
    move-result-object v15

    .line 901
    check-cast v15, Laavd;

    .line 902
    .line 903
    invoke-interface {v13}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 904
    .line 905
    .line 906
    move-result-object v17

    .line 907
    move-object/from16 v14, v17

    .line 908
    .line 909
    check-cast v14, Laavd;

    .line 910
    .line 911
    invoke-virtual {v15, v14}, Laavd;->compareTo(Ljava/lang/Enum;)I

    .line 912
    .line 913
    .line 914
    move-result v14

    .line 915
    ushr-int/lit8 v15, v14, 0x1f

    .line 916
    .line 917
    if-nez v14, :cond_24

    .line 918
    .line 919
    const/4 v12, 0x0

    .line 920
    :cond_24
    :goto_f
    if-eqz v15, :cond_27

    .line 921
    .line 922
    invoke-interface {v12}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 923
    .line 924
    .line 925
    move-result-object v12

    .line 926
    check-cast v12, Laave;

    .line 927
    .line 928
    if-nez v9, :cond_25

    .line 929
    .line 930
    iget v10, v12, Laave;->a:I

    .line 931
    .line 932
    iget v9, v12, Laave;->c:I

    .line 933
    .line 934
    goto :goto_10

    .line 935
    :cond_25
    iget v9, v12, Laave;->a:I

    .line 936
    .line 937
    add-int/lit8 v14, v11, 0x1

    .line 938
    .line 939
    if-ne v9, v14, :cond_26

    .line 940
    .line 941
    iget v11, v12, Laave;->c:I

    .line 942
    .line 943
    add-int/2addr v9, v11

    .line 944
    goto :goto_11

    .line 945
    :cond_26
    move-object v9, v5

    .line 946
    check-cast v9, Ljava/lang/String;

    .line 947
    .line 948
    invoke-virtual {v9, v10, v11}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 949
    .line 950
    .line 951
    move-result-object v9

    .line 952
    invoke-interface {v7, v9}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 953
    .line 954
    .line 955
    iget v10, v12, Laave;->a:I

    .line 956
    .line 957
    iget v9, v12, Laave;->c:I

    .line 958
    .line 959
    :goto_10
    add-int/2addr v9, v10

    .line 960
    :goto_11
    move v11, v9

    .line 961
    move/from16 v9, v16

    .line 962
    .line 963
    const/4 v12, 0x0

    .line 964
    goto :goto_12

    .line 965
    :cond_27
    invoke-interface {v13}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 966
    .line 967
    .line 968
    move-result-object v14

    .line 969
    check-cast v14, Laavd;

    .line 970
    .line 971
    invoke-interface {v13}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 972
    .line 973
    .line 974
    move-result-object v13

    .line 975
    check-cast v13, Laaqg;

    .line 976
    .line 977
    if-eqz v9, :cond_28

    .line 978
    .line 979
    move-object v9, v5

    .line 980
    check-cast v9, Ljava/lang/String;

    .line 981
    .line 982
    invoke-virtual {v9, v10, v11}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 983
    .line 984
    .line 985
    move-result-object v9

    .line 986
    invoke-interface {v7, v9}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 987
    .line 988
    .line 989
    :cond_28
    iget-object v9, v13, Laaqg;->a:Ljava/lang/Object;

    .line 990
    .line 991
    const/4 v9, 0x0

    .line 992
    const/4 v13, 0x0

    .line 993
    :goto_12
    if-nez v12, :cond_29

    .line 994
    .line 995
    invoke-interface {v6}, Ljava/util/Iterator;->hasNext()Z

    .line 996
    .line 997
    .line 998
    move-result v14

    .line 999
    if-eqz v14, :cond_29

    .line 1000
    .line 1001
    invoke-interface {v6}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 1002
    .line 1003
    .line 1004
    move-result-object v12

    .line 1005
    check-cast v12, Ljava/util/Map$Entry;

    .line 1006
    .line 1007
    :cond_29
    if-nez v13, :cond_2a

    .line 1008
    .line 1009
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 1010
    .line 1011
    .line 1012
    move-result v14

    .line 1013
    if-eqz v14, :cond_2a

    .line 1014
    .line 1015
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 1016
    .line 1017
    .line 1018
    move-result-object v13

    .line 1019
    check-cast v13, Ljava/util/Map$Entry;

    .line 1020
    .line 1021
    :cond_2a
    goto/16 :goto_d

    .line 1022
    .line 1023
    :cond_2b
    new-instance v0, Laaux;

    .line 1024
    .line 1025
    invoke-direct {v0}, Laaux;-><init>()V

    .line 1026
    .line 1027
    .line 1028
    throw v0
    :try_end_5
    .catch Laaux; {:try_start_5 .. :try_end_5} :catch_0
    .catch Ljava/lang/IllegalArgumentException; {:try_start_5 .. :try_end_5} :catch_3
    .catch Laavg; {:try_start_5 .. :try_end_5} :catch_2
    .catch Lmqq; {:try_start_5 .. :try_end_5} :catch_1

    .line 1029
    :catch_0
    move-exception v0

    .line 1030
    :try_start_6
    new-instance v2, Lmqq;

    .line 1031
    .line 1032
    invoke-direct {v2, v0}, Lmqq;-><init>(Laaux;)V

    .line 1033
    .line 1034
    .line 1035
    throw v2
    :try_end_6
    .catch Ljava/lang/IllegalArgumentException; {:try_start_6 .. :try_end_6} :catch_3
    .catch Laavg; {:try_start_6 .. :try_end_6} :catch_2
    .catch Lmqq; {:try_start_6 .. :try_end_6} :catch_1

    .line 1036
    :catch_1
    move-exception v0

    .line 1037
    goto :goto_13

    .line 1038
    :catch_2
    move-exception v0

    .line 1039
    goto :goto_13

    .line 1040
    :catch_3
    move-exception v0

    .line 1041
    :goto_13
    move-object v9, v0

    .line 1042
    sget-object v0, Lnsx;->a:Lxhg;

    .line 1043
    .line 1044
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 1045
    .line 1046
    .line 1047
    move-result-object v2

    .line 1048
    sget-object v0, Lnvz;->b:Lomh;

    .line 1049
    .line 1050
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 1051
    .line 1052
    .line 1053
    move-result-object v4

    .line 1054
    const/16 v7, 0xdb

    .line 1055
    .line 1056
    const-string v8, "ContentSuggestionUtils.java"

    .line 1057
    .line 1058
    const-string v3, "Failed to rewrite image URI with FIFE options since the option string is invalid: %s"

    .line 1059
    .line 1060
    const-string v5, "com/google/android/libraries/inputmethod/contentsuggestion/common/ContentSuggestionUtils"

    .line 1061
    .line 1062
    const-string v6, "maybeRewriteImageUriWithFifeOptions"

    .line 1063
    .line 1064
    invoke-static/range {v2 .. v9}, La;->cl(Lxhu;Ljava/lang/String;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 1065
    .line 1066
    .line 1067
    :cond_2c
    return-object v1
.end method

.method public static d(Landroid/content/Context;Lozf;)Lozf;
    .locals 1

    .line 1
    new-instance v0, Loze;

    .line 2
    .line 3
    invoke-direct {v0, p1}, Loze;-><init>(Lozf;)V

    .line 4
    .line 5
    .line 6
    invoke-static {p0, p1}, Lnsx;->h(Landroid/content/Context;Lozf;)Ljava/lang/String;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    iput-object p0, v0, Loze;->e:Ljava/lang/String;

    .line 11
    .line 12
    invoke-virtual {v0}, Loze;->a()Lozf;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    return-object p0
.end method

.method public static e(Ljava/lang/String;)Lwrk;
    .locals 5

    .line 1
    const-string v0, "u"

    .line 2
    .line 3
    const-string v1, ""

    .line 4
    .line 5
    invoke-virtual {p0, v0, v1}, Ljava/lang/String;->replace(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Ljava/lang/String;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    new-instance v0, Ljava/lang/StringBuilder;

    .line 10
    .line 11
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 12
    .line 13
    .line 14
    sget-object v1, Lnsx;->c:Lwsg;

    .line 15
    .line 16
    invoke-virtual {v1, p0}, Lwsg;->j(Ljava/lang/CharSequence;)Ljava/lang/Iterable;

    .line 17
    .line 18
    .line 19
    move-result-object v1

    .line 20
    invoke-interface {v1}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 21
    .line 22
    .line 23
    move-result-object v1

    .line 24
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 25
    .line 26
    .line 27
    move-result v2

    .line 28
    if-eqz v2, :cond_0

    .line 29
    .line 30
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 31
    .line 32
    .line 33
    move-result-object v2

    .line 34
    check-cast v2, Ljava/lang/String;

    .line 35
    .line 36
    :try_start_0
    new-instance v3, Ljava/lang/String;

    .line 37
    .line 38
    const/16 v4, 0x10

    .line 39
    .line 40
    invoke-static {v2, v4}, Ljava/lang/Integer;->parseInt(Ljava/lang/String;I)I

    .line 41
    .line 42
    .line 43
    move-result v2

    .line 44
    invoke-static {v2}, Ljava/lang/Character;->toChars(I)[C

    .line 45
    .line 46
    .line 47
    move-result-object v2

    .line 48
    invoke-direct {v3, v2}, Ljava/lang/String;-><init>([C)V

    .line 49
    .line 50
    .line 51
    invoke-virtual {v0, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    :try_end_0
    .catch Ljava/lang/IllegalArgumentException; {:try_start_0 .. :try_end_0} :catch_0

    .line 52
    .line 53
    .line 54
    goto :goto_0

    .line 55
    :catch_0
    sget-object p0, Lwpr;->a:Lwpr;

    .line 56
    .line 57
    goto :goto_1

    .line 58
    :cond_0
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 59
    .line 60
    .line 61
    move-result-object v0

    .line 62
    invoke-virtual {v0}, Ljava/lang/String;->isEmpty()Z

    .line 63
    .line 64
    .line 65
    move-result v1

    .line 66
    if-eqz v1, :cond_1

    .line 67
    .line 68
    sget-object v0, Lnsx;->a:Lxhg;

    .line 69
    .line 70
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 71
    .line 72
    .line 73
    move-result-object v0

    .line 74
    check-cast v0, Lxhd;

    .line 75
    .line 76
    const/16 v1, 0x123

    .line 77
    .line 78
    const-string v2, "ContentSuggestionUtils.java"

    .line 79
    .line 80
    const-string v3, "com/google/android/libraries/inputmethod/contentsuggestion/common/ContentSuggestionUtils"

    .line 81
    .line 82
    const-string v4, "codePointsToEmoji"

    .line 83
    .line 84
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 85
    .line 86
    .line 87
    move-result-object v0

    .line 88
    check-cast v0, Lxhd;

    .line 89
    .line 90
    const-string v1, "Empty emoji result string for codePoints: %s"

    .line 91
    .line 92
    invoke-interface {v0, v1, p0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 93
    .line 94
    .line 95
    sget-object p0, Lwpr;->a:Lwpr;

    .line 96
    .line 97
    goto :goto_1

    .line 98
    :cond_1
    invoke-static {v0}, Lwrk;->i(Ljava/lang/Object;)Lwrk;

    .line 99
    .line 100
    .line 101
    move-result-object p0

    .line 102
    :goto_1
    return-object p0
.end method

.method public static f(Lozf;)Lwyx;
    .locals 3

    .line 1
    iget-object v0, p0, Lozf;->x:Lwyx;

    .line 2
    .line 3
    invoke-virtual {v0}, Lwyx;->size()I

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    const/4 v2, 0x2

    .line 8
    if-ge v1, v2, :cond_0

    .line 9
    .line 10
    iget-object p0, p0, Lozf;->j:Landroid/net/Uri;

    .line 11
    .line 12
    invoke-static {p0}, Lnsx;->g(Landroid/net/Uri;)Lwyx;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    :cond_0
    return-object v0
.end method

.method public static g(Landroid/net/Uri;)Lwyx;
    .locals 5

    .line 1
    invoke-virtual {p0}, Landroid/net/Uri;->getLastPathSegment()Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    if-nez p0, :cond_0

    .line 6
    .line 7
    sget-object p0, Lxed;->a:Lwyx;

    .line 8
    .line 9
    goto :goto_1

    .line 10
    :cond_0
    invoke-static {p0}, Lxku;->H(Ljava/lang/String;)Ljava/lang/String;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    sget-object v0, Lnsx;->b:Lwsg;

    .line 15
    .line 16
    invoke-virtual {v0, p0}, Lwsg;->j(Ljava/lang/CharSequence;)Ljava/lang/Iterable;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    invoke-static {p0}, Lwyx;->j(Ljava/lang/Iterable;)Lwyx;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    new-instance v0, Lwys;

    .line 25
    .line 26
    const/4 v1, 0x4

    .line 27
    invoke-direct {v0, v1}, Lwym;-><init>(I)V

    .line 28
    .line 29
    .line 30
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 31
    .line 32
    .line 33
    move-result v1

    .line 34
    const/4 v2, 0x0

    .line 35
    :goto_0
    if-ge v2, v1, :cond_2

    .line 36
    .line 37
    invoke-interface {p0, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 38
    .line 39
    .line 40
    move-result-object v3

    .line 41
    check-cast v3, Ljava/lang/String;

    .line 42
    .line 43
    invoke-static {v3}, Lnsx;->e(Ljava/lang/String;)Lwrk;

    .line 44
    .line 45
    .line 46
    move-result-object v3

    .line 47
    invoke-virtual {v3}, Lwrk;->f()Z

    .line 48
    .line 49
    .line 50
    move-result v4

    .line 51
    if-nez v4, :cond_1

    .line 52
    .line 53
    sget-object p0, Lxed;->a:Lwyx;

    .line 54
    .line 55
    goto :goto_1

    .line 56
    :cond_1
    invoke-virtual {v3}, Lwrk;->b()Ljava/lang/Object;

    .line 57
    .line 58
    .line 59
    move-result-object v3

    .line 60
    invoke-virtual {v0, v3}, Lwys;->h(Ljava/lang/Object;)V

    .line 61
    .line 62
    .line 63
    add-int/lit8 v2, v2, 0x1

    .line 64
    .line 65
    goto :goto_0

    .line 66
    :cond_2
    invoke-virtual {v0}, Lwys;->g()Lwyx;

    .line 67
    .line 68
    .line 69
    move-result-object p0

    .line 70
    :goto_1
    return-object p0
.end method

.method public static h(Landroid/content/Context;Lozf;)Ljava/lang/String;
    .locals 5

    .line 1
    invoke-static {p1}, Lnsx;->f(Lozf;)Lwyx;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    iget-object p1, p1, Lozf;->q:Lxri;

    .line 6
    .line 7
    sget-object v1, Lxri;->l:Lxri;

    .line 8
    .line 9
    invoke-virtual {p1, v1}, Lxri;->equals(Ljava/lang/Object;)Z

    .line 10
    .line 11
    .line 12
    move-result p1

    .line 13
    const/4 v1, 0x0

    .line 14
    if-eqz p1, :cond_1

    .line 15
    .line 16
    invoke-virtual {v0}, Lwyx;->isEmpty()Z

    .line 17
    .line 18
    .line 19
    move-result p0

    .line 20
    if-nez p0, :cond_0

    .line 21
    .line 22
    invoke-virtual {v0, v1}, Lwyx;->get(I)Ljava/lang/Object;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    check-cast p0, Ljava/lang/String;

    .line 27
    .line 28
    new-instance p1, Ljava/lang/StringBuilder;

    .line 29
    .line 30
    const-string v0, "Animated Emoji sticker for "

    .line 31
    .line 32
    invoke-direct {p1, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 33
    .line 34
    .line 35
    invoke-virtual {p1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 36
    .line 37
    .line 38
    const-string p0, " emoji"

    .line 39
    .line 40
    invoke-virtual {p1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 41
    .line 42
    .line 43
    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 44
    .line 45
    .line 46
    move-result-object p0

    .line 47
    goto :goto_0

    .line 48
    :cond_0
    const-string p0, "Animated Emoji sticker"

    .line 49
    .line 50
    goto :goto_0

    .line 51
    :cond_1
    invoke-virtual {v0}, Lwyx;->size()I

    .line 52
    .line 53
    .line 54
    move-result p1

    .line 55
    const v2, 0x7f140308

    .line 56
    .line 57
    .line 58
    const/4 v3, 0x2

    .line 59
    const/4 v4, 0x1

    .line 60
    if-lt p1, v3, :cond_2

    .line 61
    .line 62
    invoke-virtual {v0, v1}, Lwyx;->get(I)Ljava/lang/Object;

    .line 63
    .line 64
    .line 65
    move-result-object p1

    .line 66
    new-array v3, v3, [Ljava/lang/Object;

    .line 67
    .line 68
    aput-object p1, v3, v1

    .line 69
    .line 70
    invoke-virtual {v0, v4}, Lwyx;->get(I)Ljava/lang/Object;

    .line 71
    .line 72
    .line 73
    move-result-object p1

    .line 74
    aput-object p1, v3, v4

    .line 75
    .line 76
    invoke-virtual {p0, v2, v3}, Landroid/content/Context;->getString(I[Ljava/lang/Object;)Ljava/lang/String;

    .line 77
    .line 78
    .line 79
    move-result-object p0

    .line 80
    goto :goto_0

    .line 81
    :cond_2
    invoke-virtual {v0}, Lwyx;->size()I

    .line 82
    .line 83
    .line 84
    move-result p1

    .line 85
    if-ne p1, v4, :cond_3

    .line 86
    .line 87
    invoke-virtual {v0, v1}, Lwyx;->get(I)Ljava/lang/Object;

    .line 88
    .line 89
    .line 90
    move-result-object p1

    .line 91
    new-array v3, v3, [Ljava/lang/Object;

    .line 92
    .line 93
    aput-object p1, v3, v1

    .line 94
    .line 95
    invoke-virtual {v0, v1}, Lwyx;->get(I)Ljava/lang/Object;

    .line 96
    .line 97
    .line 98
    move-result-object p1

    .line 99
    aput-object p1, v3, v4

    .line 100
    .line 101
    invoke-virtual {p0, v2, v3}, Landroid/content/Context;->getString(I[Ljava/lang/Object;)Ljava/lang/String;

    .line 102
    .line 103
    .line 104
    move-result-object p0

    .line 105
    goto :goto_0

    .line 106
    :cond_3
    const p1, 0x7f140307

    .line 107
    .line 108
    .line 109
    invoke-virtual {p0, p1}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 110
    .line 111
    .line 112
    move-result-object p0

    .line 113
    :goto_0
    return-object p0
.end method

.method public static i(Landroid/content/Context;Lwyx;)V
    .locals 4

    .line 1
    new-instance v0, Landroid/util/TypedValue;

    .line 2
    .line 3
    invoke-direct {v0}, Landroid/util/TypedValue;-><init>()V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    const v1, 0x7f0400d8

    .line 11
    .line 12
    .line 13
    const/4 v2, 0x1

    .line 14
    invoke-virtual {p0, v1, v0, v2}, Landroid/content/res/Resources$Theme;->resolveAttribute(ILandroid/util/TypedValue;Z)Z

    .line 15
    .line 16
    .line 17
    move-result p0

    .line 18
    if-eqz p0, :cond_0

    .line 19
    .line 20
    iget p0, v0, Landroid/util/TypedValue;->data:I

    .line 21
    .line 22
    move-object v0, p1

    .line 23
    check-cast v0, Lxed;

    .line 24
    .line 25
    iget v0, v0, Lxed;->d:I

    .line 26
    .line 27
    const/4 v1, 0x0

    .line 28
    :goto_0
    if-ge v1, v0, :cond_0

    .line 29
    .line 30
    invoke-interface {p1, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 31
    .line 32
    .line 33
    move-result-object v2

    .line 34
    check-cast v2, Landroid/widget/ImageView;

    .line 35
    .line 36
    sget-object v3, Landroid/graphics/PorterDuff$Mode;->SRC_IN:Landroid/graphics/PorterDuff$Mode;

    .line 37
    .line 38
    invoke-virtual {v2, p0, v3}, Landroid/widget/ImageView;->setColorFilter(ILandroid/graphics/PorterDuff$Mode;)V

    .line 39
    .line 40
    .line 41
    add-int/lit8 v1, v1, 0x1

    .line 42
    .line 43
    goto :goto_0

    .line 44
    :cond_0
    return-void
.end method
