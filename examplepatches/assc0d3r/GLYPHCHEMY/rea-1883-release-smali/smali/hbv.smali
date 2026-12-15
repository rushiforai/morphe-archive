.class public final Lhbv;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lxhg;

.field public static final b:Lwrg;

.field public static final c:Lwrg;

.field private static final d:Lwsg;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/expression/tenoranimation/DynamicArtAnimationUtils"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lhbv;->a:Lxhg;

    .line 8
    .line 9
    const/16 v0, 0x3b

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
    invoke-virtual {v0}, Lwsg;->h()Lwsg;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    sput-object v0, Lhbv;->d:Lwsg;

    .line 24
    .line 25
    const/16 v0, 0x20

    .line 26
    .line 27
    invoke-static {v0}, Lwrg;->d(C)Lwrg;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    sput-object v0, Lhbv;->b:Lwrg;

    .line 32
    .line 33
    const/16 v0, 0x5f

    .line 34
    .line 35
    invoke-static {v0}, Lwrg;->d(C)Lwrg;

    .line 36
    .line 37
    .line 38
    move-result-object v0

    .line 39
    sput-object v0, Lhbv;->c:Lwrg;

    .line 40
    .line 41
    return-void
.end method

.method public static a(Ljava/util/Map;)Lwrk;
    .locals 15

    .line 1
    invoke-interface {p0}, Ljava/util/Map;->isEmpty()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_11

    .line 6
    .line 7
    const-string v0, "required-lines"

    .line 8
    .line 9
    invoke-static {p0, v0}, Lhbv;->d(Ljava/util/Map;Ljava/lang/Object;)Ljava/lang/Integer;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    if-eqz v0, :cond_11

    .line 14
    .line 15
    new-instance v1, Lwys;

    .line 16
    .line 17
    const/4 v2, 0x4

    .line 18
    invoke-direct {v1, v2}, Lwym;-><init>(I)V

    .line 19
    .line 20
    .line 21
    const/4 v3, 0x0

    .line 22
    move v4, v3

    .line 23
    :goto_0
    invoke-virtual {v0}, Ljava/lang/Integer;->intValue()I

    .line 24
    .line 25
    .line 26
    move-result v5

    .line 27
    if-ge v4, v5, :cond_0

    .line 28
    .line 29
    const-string v5, "line"

    .line 30
    .line 31
    invoke-static {v4, v5}, La;->cd(ILjava/lang/String;)Ljava/lang/String;

    .line 32
    .line 33
    .line 34
    move-result-object v5

    .line 35
    const-string v6, "-char-min"

    .line 36
    .line 37
    invoke-virtual {v5, v6}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 38
    .line 39
    .line 40
    move-result-object v6

    .line 41
    invoke-static {p0, v6}, Lhbv;->d(Ljava/util/Map;Ljava/lang/Object;)Ljava/lang/Integer;

    .line 42
    .line 43
    .line 44
    move-result-object v6

    .line 45
    const-string v7, "-char-max"

    .line 46
    .line 47
    invoke-virtual {v5, v7}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 48
    .line 49
    .line 50
    move-result-object v7

    .line 51
    invoke-static {p0, v7}, Lhbv;->d(Ljava/util/Map;Ljava/lang/Object;)Ljava/lang/Integer;

    .line 52
    .line 53
    .line 54
    move-result-object v7

    .line 55
    const-string v8, "-font-min"

    .line 56
    .line 57
    invoke-virtual {v5, v8}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 58
    .line 59
    .line 60
    move-result-object v8

    .line 61
    invoke-static {p0, v8}, Lhbv;->d(Ljava/util/Map;Ljava/lang/Object;)Ljava/lang/Integer;

    .line 62
    .line 63
    .line 64
    move-result-object v8

    .line 65
    const-string v9, "-font-max"

    .line 66
    .line 67
    invoke-virtual {v5, v9}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 68
    .line 69
    .line 70
    move-result-object v5

    .line 71
    invoke-static {p0, v5}, Lhbv;->d(Ljava/util/Map;Ljava/lang/Object;)Ljava/lang/Integer;

    .line 72
    .line 73
    .line 74
    move-result-object v5

    .line 75
    if-eqz v7, :cond_11

    .line 76
    .line 77
    if-eqz v6, :cond_11

    .line 78
    .line 79
    if-eqz v5, :cond_11

    .line 80
    .line 81
    if-eqz v8, :cond_11

    .line 82
    .line 83
    const-string v9, "_txt_"

    .line 84
    .line 85
    invoke-static {v4, v9}, La;->cd(ILjava/lang/String;)Ljava/lang/String;

    .line 86
    .line 87
    .line 88
    move-result-object v10

    .line 89
    invoke-virtual {v6}, Ljava/lang/Integer;->intValue()I

    .line 90
    .line 91
    .line 92
    move-result v11

    .line 93
    invoke-virtual {v7}, Ljava/lang/Integer;->intValue()I

    .line 94
    .line 95
    .line 96
    move-result v12

    .line 97
    invoke-virtual {v8}, Ljava/lang/Integer;->intValue()I

    .line 98
    .line 99
    .line 100
    move-result v13

    .line 101
    invoke-virtual {v5}, Ljava/lang/Integer;->intValue()I

    .line 102
    .line 103
    .line 104
    move-result v14

    .line 105
    new-instance v9, Lhby;

    .line 106
    .line 107
    invoke-direct/range {v9 .. v14}, Lhby;-><init>(Ljava/lang/String;IIII)V

    .line 108
    .line 109
    .line 110
    invoke-virtual {v1, v9}, Lwys;->h(Ljava/lang/Object;)V

    .line 111
    .line 112
    .line 113
    add-int/lit8 v4, v4, 0x1

    .line 114
    .line 115
    goto :goto_0

    .line 116
    :cond_0
    const-string v4, "alt-text"

    .line 117
    .line 118
    invoke-static {p0, v4}, Lhbv;->e(Ljava/util/Map;Ljava/lang/Object;)Ljava/lang/String;

    .line 119
    .line 120
    .line 121
    move-result-object v4

    .line 122
    const-string v5, "concept-map"

    .line 123
    .line 124
    invoke-static {p0, v5}, Lhbv;->e(Ljava/util/Map;Ljava/lang/Object;)Ljava/lang/String;

    .line 125
    .line 126
    .line 127
    move-result-object v5

    .line 128
    const-string v6, "keyword-map"

    .line 129
    .line 130
    invoke-static {p0, v6}, Lhbv;->e(Ljava/util/Map;Ljava/lang/Object;)Ljava/lang/String;

    .line 131
    .line 132
    .line 133
    move-result-object p0

    .line 134
    if-eqz v4, :cond_11

    .line 135
    .line 136
    if-eqz v5, :cond_11

    .line 137
    .line 138
    if-eqz p0, :cond_11

    .line 139
    .line 140
    invoke-virtual {v0}, Ljava/lang/Integer;->intValue()I

    .line 141
    .line 142
    .line 143
    move-result v0

    .line 144
    sget-object v6, Lhbv;->d:Lwsg;

    .line 145
    .line 146
    invoke-virtual {v6, v5}, Lwsg;->l(Ljava/lang/CharSequence;)Ljava/util/List;

    .line 147
    .line 148
    .line 149
    move-result-object v5

    .line 150
    invoke-virtual {v6, p0}, Lwsg;->l(Ljava/lang/CharSequence;)Ljava/util/List;

    .line 151
    .line 152
    .line 153
    move-result-object p0

    .line 154
    new-instance v6, Lwys;

    .line 155
    .line 156
    invoke-direct {v6, v2}, Lwym;-><init>(I)V

    .line 157
    .line 158
    .line 159
    new-instance v7, Lwys;

    .line 160
    .line 161
    invoke-direct {v7, v2}, Lwym;-><init>(I)V

    .line 162
    .line 163
    .line 164
    invoke-interface {v5}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 165
    .line 166
    .line 167
    move-result-object v2

    .line 168
    move v5, v3

    .line 169
    :goto_1
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 170
    .line 171
    .line 172
    move-result v8

    .line 173
    const-string v9, "*"

    .line 174
    .line 175
    const/4 v10, 0x1

    .line 176
    if-eqz v8, :cond_2

    .line 177
    .line 178
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 179
    .line 180
    .line 181
    move-result-object v8

    .line 182
    check-cast v8, Ljava/lang/String;

    .line 183
    .line 184
    invoke-virtual {v8}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 185
    .line 186
    .line 187
    move-result-object v11

    .line 188
    invoke-static {v9, v11}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 189
    .line 190
    .line 191
    move-result v9

    .line 192
    if-eqz v9, :cond_1

    .line 193
    .line 194
    move v5, v10

    .line 195
    goto :goto_2

    .line 196
    :cond_1
    invoke-virtual {v6, v8}, Lwys;->h(Ljava/lang/Object;)V

    .line 197
    .line 198
    .line 199
    :goto_2
    goto :goto_1

    .line 200
    :cond_2
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 201
    .line 202
    .line 203
    move-result-object p0

    .line 204
    move v2, v3

    .line 205
    :goto_3
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 206
    .line 207
    .line 208
    move-result v8

    .line 209
    if-eqz v8, :cond_4

    .line 210
    .line 211
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 212
    .line 213
    .line 214
    move-result-object v8

    .line 215
    check-cast v8, Ljava/lang/String;

    .line 216
    .line 217
    invoke-virtual {v8}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 218
    .line 219
    .line 220
    move-result-object v11

    .line 221
    invoke-static {v9, v11}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 222
    .line 223
    .line 224
    move-result v11

    .line 225
    if-eqz v11, :cond_3

    .line 226
    .line 227
    move v2, v10

    .line 228
    goto :goto_4

    .line 229
    :cond_3
    invoke-virtual {v7, v8}, Lwys;->h(Ljava/lang/Object;)V

    .line 230
    .line 231
    .line 232
    :goto_4
    goto :goto_3

    .line 233
    :cond_4
    new-instance p0, Lhbs;

    .line 234
    .line 235
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 236
    .line 237
    .line 238
    invoke-virtual {p0, v3}, Lhbs;->a(Z)V

    .line 239
    .line 240
    .line 241
    iput v0, p0, Lhbs;->a:I

    .line 242
    .line 243
    iget-byte v0, p0, Lhbs;->g:B

    .line 244
    .line 245
    or-int/2addr v0, v10

    .line 246
    int-to-byte v0, v0

    .line 247
    iput-byte v0, p0, Lhbs;->g:B

    .line 248
    .line 249
    if-nez v2, :cond_5

    .line 250
    .line 251
    if-eqz v5, :cond_6

    .line 252
    .line 253
    :cond_5
    move v3, v10

    .line 254
    :cond_6
    invoke-virtual {p0, v3}, Lhbs;->a(Z)V

    .line 255
    .line 256
    .line 257
    iput-object v4, p0, Lhbs;->e:Ljava/lang/String;

    .line 258
    .line 259
    invoke-virtual {v1}, Lwys;->g()Lwyx;

    .line 260
    .line 261
    .line 262
    move-result-object v0

    .line 263
    if-eqz v0, :cond_10

    .line 264
    .line 265
    iput-object v0, p0, Lhbs;->f:Lwyx;

    .line 266
    .line 267
    invoke-virtual {v6}, Lwys;->g()Lwyx;

    .line 268
    .line 269
    .line 270
    move-result-object v0

    .line 271
    if-eqz v0, :cond_f

    .line 272
    .line 273
    iput-object v0, p0, Lhbs;->c:Lwyx;

    .line 274
    .line 275
    invoke-virtual {v7}, Lwys;->g()Lwyx;

    .line 276
    .line 277
    .line 278
    move-result-object v0

    .line 279
    if-eqz v0, :cond_e

    .line 280
    .line 281
    iput-object v0, p0, Lhbs;->d:Lwyx;

    .line 282
    .line 283
    iget-byte v0, p0, Lhbs;->g:B

    .line 284
    .line 285
    const/4 v1, 0x3

    .line 286
    if-ne v0, v1, :cond_7

    .line 287
    .line 288
    iget-object v3, p0, Lhbs;->c:Lwyx;

    .line 289
    .line 290
    if-eqz v3, :cond_7

    .line 291
    .line 292
    iget-object v4, p0, Lhbs;->d:Lwyx;

    .line 293
    .line 294
    if-eqz v4, :cond_7

    .line 295
    .line 296
    iget-object v5, p0, Lhbs;->e:Ljava/lang/String;

    .line 297
    .line 298
    if-eqz v5, :cond_7

    .line 299
    .line 300
    iget-object v6, p0, Lhbs;->f:Lwyx;

    .line 301
    .line 302
    if-eqz v6, :cond_7

    .line 303
    .line 304
    new-instance v0, Lhbt;

    .line 305
    .line 306
    iget v1, p0, Lhbs;->a:I

    .line 307
    .line 308
    iget-boolean v2, p0, Lhbs;->b:Z

    .line 309
    .line 310
    invoke-direct/range {v0 .. v6}, Lhbt;-><init>(IZLwyx;Lwyx;Ljava/lang/String;Lwyx;)V

    .line 311
    .line 312
    .line 313
    new-instance p0, Lwrt;

    .line 314
    .line 315
    invoke-direct {p0, v0}, Lwrt;-><init>(Ljava/lang/Object;)V

    .line 316
    .line 317
    .line 318
    goto :goto_5

    .line 319
    :cond_7
    new-instance v0, Ljava/lang/StringBuilder;

    .line 320
    .line 321
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 322
    .line 323
    .line 324
    iget-byte v1, p0, Lhbs;->g:B

    .line 325
    .line 326
    and-int/2addr v1, v10

    .line 327
    if-nez v1, :cond_8

    .line 328
    .line 329
    const-string v1, " maxLines"

    .line 330
    .line 331
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 332
    .line 333
    .line 334
    :cond_8
    iget-byte v1, p0, Lhbs;->g:B

    .line 335
    .line 336
    and-int/lit8 v1, v1, 0x2

    .line 337
    .line 338
    if-nez v1, :cond_9

    .line 339
    .line 340
    const-string v1, " isGeneric"

    .line 341
    .line 342
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 343
    .line 344
    .line 345
    :cond_9
    iget-object v1, p0, Lhbs;->c:Lwyx;

    .line 346
    .line 347
    if-nez v1, :cond_a

    .line 348
    .line 349
    const-string v1, " concepts"

    .line 350
    .line 351
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 352
    .line 353
    .line 354
    :cond_a
    iget-object v1, p0, Lhbs;->d:Lwyx;

    .line 355
    .line 356
    if-nez v1, :cond_b

    .line 357
    .line 358
    const-string v1, " keywords"

    .line 359
    .line 360
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 361
    .line 362
    .line 363
    :cond_b
    iget-object v1, p0, Lhbs;->e:Ljava/lang/String;

    .line 364
    .line 365
    if-nez v1, :cond_c

    .line 366
    .line 367
    const-string v1, " altText"

    .line 368
    .line 369
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 370
    .line 371
    .line 372
    :cond_c
    iget-object p0, p0, Lhbs;->f:Lwyx;

    .line 373
    .line 374
    if-nez p0, :cond_d

    .line 375
    .line 376
    const-string p0, " linesInfo"

    .line 377
    .line 378
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 379
    .line 380
    .line 381
    :cond_d
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 382
    .line 383
    invoke-virtual {v0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 384
    .line 385
    .line 386
    move-result-object v0

    .line 387
    const-string v1, "Missing required properties:"

    .line 388
    .line 389
    invoke-virtual {v1, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 390
    .line 391
    .line 392
    move-result-object v0

    .line 393
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 394
    .line 395
    .line 396
    throw p0

    .line 397
    :cond_e
    new-instance p0, Ljava/lang/NullPointerException;

    .line 398
    .line 399
    const-string v0, "Null keywords"

    .line 400
    .line 401
    invoke-direct {p0, v0}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 402
    .line 403
    .line 404
    throw p0

    .line 405
    :cond_f
    new-instance p0, Ljava/lang/NullPointerException;

    .line 406
    .line 407
    const-string v0, "Null concepts"

    .line 408
    .line 409
    invoke-direct {p0, v0}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 410
    .line 411
    .line 412
    throw p0

    .line 413
    :cond_10
    new-instance p0, Ljava/lang/NullPointerException;

    .line 414
    .line 415
    const-string v0, "Null linesInfo"

    .line 416
    .line 417
    invoke-direct {p0, v0}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 418
    .line 419
    .line 420
    throw p0

    .line 421
    :cond_11
    sget-object p0, Lwpr;->a:Lwpr;

    .line 422
    .line 423
    :goto_5
    return-object p0
.end method

.method public static b(Landroid/util/JsonReader;)Ljava/util/Map;
    .locals 9

    .line 1
    new-instance v1, Ljava/util/HashMap;

    .line 2
    .line 3
    invoke-direct {v1}, Ljava/util/HashMap;-><init>()V

    .line 4
    .line 5
    .line 6
    const-string v7, "DynamicArtAnimationUtils.java"

    .line 7
    .line 8
    :try_start_0
    invoke-virtual {p0}, Landroid/util/JsonReader;->beginObject()V

    .line 9
    .line 10
    .line 11
    :goto_0
    invoke-virtual {p0}, Landroid/util/JsonReader;->hasNext()Z

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    if-eqz v0, :cond_2

    .line 16
    .line 17
    invoke-virtual {p0}, Landroid/util/JsonReader;->nextName()Ljava/lang/String;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    invoke-virtual {p0}, Landroid/util/JsonReader;->peek()Landroid/util/JsonToken;

    .line 22
    .line 23
    .line 24
    move-result-object v2

    .line 25
    sget-object v3, Lhbu;->a:[I

    .line 26
    .line 27
    invoke-virtual {v2}, Landroid/util/JsonToken;->ordinal()I

    .line 28
    .line 29
    .line 30
    move-result v2

    .line 31
    aget v2, v3, v2

    .line 32
    .line 33
    const/4 v3, 0x1

    .line 34
    if-eq v2, v3, :cond_1

    .line 35
    .line 36
    const/4 v3, 0x2

    .line 37
    if-eq v2, v3, :cond_0

    .line 38
    .line 39
    sget-object v0, Lhbv;->a:Lxhg;

    .line 40
    .line 41
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 42
    .line 43
    .line 44
    move-result-object v0

    .line 45
    check-cast v0, Lxhd;

    .line 46
    .line 47
    const-string v2, "com/google/android/apps/inputmethod/libs/expression/tenoranimation/DynamicArtAnimationUtils"

    .line 48
    .line 49
    const-string v3, "getNextMap"

    .line 50
    .line 51
    const/16 v4, 0x69

    .line 52
    .line 53
    invoke-interface {v0, v2, v3, v4, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 54
    .line 55
    .line 56
    move-result-object v0

    .line 57
    check-cast v0, Lxhd;

    .line 58
    .line 59
    const-string v2, "Not supported token"

    .line 60
    .line 61
    invoke-interface {v0, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 62
    .line 63
    .line 64
    goto :goto_1

    .line 65
    :cond_0
    invoke-virtual {p0}, Landroid/util/JsonReader;->nextInt()I

    .line 66
    .line 67
    .line 68
    move-result v2

    .line 69
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 70
    .line 71
    .line 72
    move-result-object v2

    .line 73
    invoke-interface {v1, v0, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 74
    .line 75
    .line 76
    goto :goto_1

    .line 77
    :cond_1
    invoke-virtual {p0}, Landroid/util/JsonReader;->nextString()Ljava/lang/String;

    .line 78
    .line 79
    .line 80
    move-result-object v2

    .line 81
    invoke-interface {v1, v0, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 82
    .line 83
    .line 84
    :goto_1
    goto :goto_0

    .line 85
    :cond_2
    invoke-virtual {p0}, Landroid/util/JsonReader;->endObject()V
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 86
    .line 87
    .line 88
    goto :goto_2

    .line 89
    :catch_0
    move-exception v0

    .line 90
    move-object p0, v0

    .line 91
    move-object v8, p0

    .line 92
    sget-object p0, Lhbv;->a:Lxhg;

    .line 93
    .line 94
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 95
    .line 96
    .line 97
    move-result-object v2

    .line 98
    const-string v5, "getNextMap"

    .line 99
    .line 100
    const/16 v6, 0x6e

    .line 101
    .line 102
    const-string v3, "Failed to get next map"

    .line 103
    .line 104
    const-string v4, "com/google/android/apps/inputmethod/libs/expression/tenoranimation/DynamicArtAnimationUtils"

    .line 105
    .line 106
    invoke-static/range {v2 .. v8}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 107
    .line 108
    .line 109
    :goto_2
    return-object v1
.end method

.method public static c(Ljava/lang/String;Lxag;Lwyx;)V
    .locals 2

    .line 1
    const/4 v0, 0x0

    .line 2
    :goto_0
    move-object v1, p2

    .line 3
    check-cast v1, Lxed;

    .line 4
    .line 5
    iget v1, v1, Lxed;->d:I

    .line 6
    .line 7
    if-ge v0, v1, :cond_0

    .line 8
    .line 9
    invoke-interface {p2, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    move-result-object v1

    .line 13
    check-cast v1, Ljava/lang/String;

    .line 14
    .line 15
    invoke-virtual {p1, v1, p0}, Lxag;->b(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 16
    .line 17
    .line 18
    add-int/lit8 v0, v0, 0x1

    .line 19
    .line 20
    goto :goto_0

    .line 21
    :cond_0
    return-void
.end method

.method private static d(Ljava/util/Map;Ljava/lang/Object;)Ljava/lang/Integer;
    .locals 0

    .line 1
    invoke-interface {p0, p1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    instance-of p1, p0, Ljava/lang/Integer;

    .line 6
    .line 7
    if-eqz p1, :cond_0

    .line 8
    .line 9
    check-cast p0, Ljava/lang/Integer;

    .line 10
    .line 11
    goto :goto_0

    .line 12
    :cond_0
    instance-of p1, p0, Ljava/lang/String;

    .line 13
    .line 14
    if-eqz p1, :cond_1

    .line 15
    .line 16
    check-cast p0, Ljava/lang/String;

    .line 17
    .line 18
    invoke-static {p0}, Lxku;->aI(Ljava/lang/String;)Ljava/lang/Integer;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    goto :goto_0

    .line 23
    :cond_1
    const/4 p0, 0x0

    .line 24
    :goto_0
    return-object p0
.end method

.method private static e(Ljava/util/Map;Ljava/lang/Object;)Ljava/lang/String;
    .locals 0

    .line 1
    invoke-interface {p0, p1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    instance-of p1, p0, Ljava/lang/String;

    .line 6
    .line 7
    if-eqz p1, :cond_0

    .line 8
    .line 9
    check-cast p0, Ljava/lang/String;

    .line 10
    .line 11
    goto :goto_0

    .line 12
    :cond_0
    const/4 p0, 0x0

    .line 13
    :goto_0
    return-object p0
.end method
