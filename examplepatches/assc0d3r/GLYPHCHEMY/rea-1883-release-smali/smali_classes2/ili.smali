.class public final synthetic Lili;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Limv;


# instance fields
.field public final synthetic a:Lcom/google/android/apps/inputmethod/libs/mozc/ime/SimpleJapaneseIme;


# direct methods
.method public synthetic constructor <init>(Lcom/google/android/apps/inputmethod/libs/mozc/ime/SimpleJapaneseIme;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lili;->a:Lcom/google/android/apps/inputmethod/libs/mozc/ime/SimpleJapaneseIme;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a(Lmkt;Lojj;)V
    .locals 21

    .line 1
    move-object/from16 v1, p1

    .line 2
    .line 3
    move-object/from16 v2, p2

    .line 4
    .line 5
    const-string v0, "Expected in UI thread, but not."

    .line 6
    .line 7
    invoke-static {v0}, Lpjh;->aC(Ljava/lang/String;)V

    .line 8
    .line 9
    .line 10
    if-nez v1, :cond_0

    .line 11
    .line 12
    sget-object v0, Lcom/google/android/apps/inputmethod/libs/mozc/ime/SimpleJapaneseIme;->a:Lxhg;

    .line 13
    .line 14
    sget-object v1, Lood;->a:Lood;

    .line 15
    .line 16
    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    const/16 v1, 0xf8

    .line 21
    .line 22
    const-string v2, "SimpleJapaneseIme.java"

    .line 23
    .line 24
    const-string v3, "com/google/android/apps/inputmethod/libs/mozc/ime/SimpleJapaneseIme"

    .line 25
    .line 26
    const-string v4, "onRenderResultCompleted"

    .line 27
    .line 28
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 29
    .line 30
    .line 31
    move-result-object v0

    .line 32
    check-cast v0, Lxhd;

    .line 33
    .line 34
    const-string v1, "command should not be null in onRenderResultCompleted."

    .line 35
    .line 36
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 37
    .line 38
    .line 39
    return-void

    .line 40
    :cond_0
    move-object/from16 v0, p0

    .line 41
    .line 42
    iget-object v9, v0, Lili;->a:Lcom/google/android/apps/inputmethod/libs/mozc/ime/SimpleJapaneseIme;

    .line 43
    .line 44
    iget-object v0, v9, Lcom/google/android/apps/inputmethod/libs/mozc/ime/SimpleJapaneseIme;->J:Landroid/view/inputmethod/EditorInfo;

    .line 45
    .line 46
    invoke-static {v0}, Lodi;->C(Landroid/view/inputmethod/EditorInfo;)Z

    .line 47
    .line 48
    .line 49
    move-result v3

    .line 50
    const/4 v11, 0x0

    .line 51
    if-eqz v3, :cond_1

    .line 52
    .line 53
    invoke-static {v0}, Lodi;->c(Landroid/view/inputmethod/EditorInfo;)I

    .line 54
    .line 55
    .line 56
    move-result v3

    .line 57
    const/16 v4, 0x60

    .line 58
    .line 59
    if-ne v3, v4, :cond_1

    .line 60
    .line 61
    iget-object v3, v9, Lcom/google/android/apps/inputmethod/libs/mozc/ime/SimpleJapaneseIme;->E:Landroid/content/Context;

    .line 62
    .line 63
    invoke-virtual {v3}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 64
    .line 65
    .line 66
    move-result-object v3

    .line 67
    const-string v4, "requestPhoneticOutput"

    .line 68
    .line 69
    invoke-static {v3, v4, v0}, Lodi;->x(Ljava/lang/String;Ljava/lang/String;Landroid/view/inputmethod/EditorInfo;)Z

    .line 70
    .line 71
    .line 72
    move-result v0

    .line 73
    if-eqz v0, :cond_1

    .line 74
    .line 75
    const/4 v0, 0x1

    .line 76
    goto :goto_0

    .line 77
    :cond_1
    move v0, v11

    .line 78
    :goto_0
    iget-object v3, v9, Lcom/google/android/apps/inputmethod/libs/mozc/ime/SimpleJapaneseIme;->H:Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 79
    .line 80
    iget-object v3, v3, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->q:Lqel;

    .line 81
    .line 82
    const v4, 0x7f0b02f5

    .line 83
    .line 84
    .line 85
    invoke-virtual {v3, v4, v11}, Lqel;->d(IZ)Z

    .line 86
    .line 87
    .line 88
    move-result v3

    .line 89
    if-nez v3, :cond_2

    .line 90
    .line 91
    iget-object v3, v9, Lcom/google/android/apps/inputmethod/libs/mozc/ime/SimpleJapaneseIme;->j:Lqge;

    .line 92
    .line 93
    sget-object v4, Lqge;->j:Lqge;

    .line 94
    .line 95
    if-eq v3, v4, :cond_2

    .line 96
    .line 97
    move v3, v11

    .line 98
    goto :goto_1

    .line 99
    :cond_2
    const/4 v3, 0x1

    .line 100
    :goto_1
    iget-object v4, v9, Lcom/google/android/apps/inputmethod/libs/mozc/ime/SimpleJapaneseIme;->d:Likp;

    .line 101
    .line 102
    iget-object v5, v9, Lcom/google/android/apps/inputmethod/libs/mozc/ime/SimpleJapaneseIme;->J:Landroid/view/inputmethod/EditorInfo;

    .line 103
    .line 104
    iget-object v6, v4, Likp;->c:Liko;

    .line 105
    .line 106
    move v7, v3

    .line 107
    iget-object v3, v6, Liko;->i:Ljava/lang/String;

    .line 108
    .line 109
    iget-object v8, v1, Lmkt;->d:Lmli;

    .line 110
    .line 111
    if-nez v8, :cond_3

    .line 112
    .line 113
    sget-object v8, Lmli;->a:Lmli;

    .line 114
    .line 115
    :cond_3
    iget-object v12, v6, Liko;->h:Lpac;

    .line 116
    .line 117
    iget-object v13, v8, Lmli;->f:Lmll;

    .line 118
    .line 119
    if-nez v13, :cond_4

    .line 120
    .line 121
    sget-object v13, Lmll;->a:Lmll;

    .line 122
    .line 123
    :cond_4
    iget-boolean v13, v13, Lmll;->d:Z

    .line 124
    .line 125
    if-nez v13, :cond_6

    .line 126
    .line 127
    iget-object v13, v8, Lmli;->h:Lmls;

    .line 128
    .line 129
    if-nez v13, :cond_5

    .line 130
    .line 131
    sget-object v13, Lmls;->a:Lmls;

    .line 132
    .line 133
    :cond_5
    iget-boolean v13, v13, Lmls;->d:Z

    .line 134
    .line 135
    if-nez v13, :cond_6

    .line 136
    .line 137
    move v13, v11

    .line 138
    goto :goto_2

    .line 139
    :cond_6
    const/4 v13, 0x1

    .line 140
    :goto_2
    const-wide/high16 v14, 0x10000000000000L

    .line 141
    .line 142
    invoke-interface {v12, v14, v15, v13}, Lpac;->gr(JZ)V

    .line 143
    .line 144
    .line 145
    invoke-interface {v12}, Lpac;->b()V

    .line 146
    .line 147
    .line 148
    :try_start_0
    iget v13, v8, Lmli;->b:I

    .line 149
    .line 150
    and-int/lit8 v14, v13, 0x4

    .line 151
    .line 152
    if-eqz v14, :cond_18

    .line 153
    .line 154
    iget-boolean v14, v8, Lmli;->d:Z

    .line 155
    .line 156
    if-eqz v14, :cond_18

    .line 157
    .line 158
    const-string v14, "CommandMessageRenderer.java"

    .line 159
    .line 160
    and-int/lit16 v13, v13, 0x2000

    .line 161
    .line 162
    if-eqz v13, :cond_a

    .line 163
    .line 164
    iget-object v13, v8, Lmli;->j:Lmkx;

    .line 165
    .line 166
    if-nez v13, :cond_7

    .line 167
    .line 168
    sget-object v13, Lmkx;->a:Lmkx;

    .line 169
    .line 170
    :cond_7
    const/16 v16, 0x2

    .line 171
    .line 172
    iget v15, v13, Lmkx;->b:I

    .line 173
    .line 174
    if-ltz v15, :cond_8

    .line 175
    .line 176
    sget-object v15, Liko;->a:Lxhg;

    .line 177
    .line 178
    invoke-virtual {v15}, Lxgw;->d()Lxhu;

    .line 179
    .line 180
    .line 181
    move-result-object v15

    .line 182
    check-cast v15, Lxhd;

    .line 183
    .line 184
    const-string v10, "com/google/android/apps/inputmethod/libs/mozc/ime/CommandMessageRenderer"

    .line 185
    .line 186
    const-string v11, "maybeDeleteSurroundingText"

    .line 187
    .line 188
    move-object/from16 v19, v3

    .line 189
    .line 190
    const/16 v3, 0x106

    .line 191
    .line 192
    invoke-interface {v15, v10, v11, v3, v14}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 193
    .line 194
    .line 195
    move-result-object v3

    .line 196
    check-cast v3, Lxhd;

    .line 197
    .line 198
    const-string v10, "Deletion range has unsupported parameters: %s"

    .line 199
    .line 200
    invoke-interface {v3, v10, v13}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 201
    .line 202
    .line 203
    goto :goto_4

    .line 204
    :cond_8
    move-object/from16 v19, v3

    .line 205
    .line 206
    invoke-static {v15}, Ljava/lang/Math;->abs(I)I

    .line 207
    .line 208
    .line 209
    move-result v3

    .line 210
    mul-int/lit8 v10, v3, 0xc

    .line 211
    .line 212
    invoke-interface {v12, v10}, Lpac;->gv(I)Ljava/lang/CharSequence;

    .line 213
    .line 214
    .line 215
    move-result-object v10

    .line 216
    invoke-interface {v10}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 217
    .line 218
    .line 219
    move-result-object v10

    .line 220
    invoke-static {}, La$$ExternalSyntheticApiModelOutline1;->m()Landroid/icu/text/BreakIterator;

    .line 221
    .line 222
    .line 223
    move-result-object v11

    .line 224
    invoke-static {v11, v10}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/icu/text/BreakIterator;Ljava/lang/String;)V

    .line 225
    .line 226
    .line 227
    invoke-static {v11}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/icu/text/BreakIterator;)I

    .line 228
    .line 229
    .line 230
    move-result v14

    .line 231
    neg-int v3, v3

    .line 232
    invoke-static {v11, v3}, Lk$$ExternalSyntheticApiModelOutline0;->m(Landroid/icu/text/BreakIterator;I)I

    .line 233
    .line 234
    .line 235
    move-result v3

    .line 236
    const/4 v11, -0x1

    .line 237
    if-ne v3, v11, :cond_9

    .line 238
    .line 239
    invoke-virtual {v10}, Ljava/lang/String;->length()I

    .line 240
    .line 241
    .line 242
    move-result v3

    .line 243
    goto :goto_3

    .line 244
    :cond_9
    sub-int v3, v14, v3

    .line 245
    .line 246
    :goto_3
    iget v10, v13, Lmkx;->c:I

    .line 247
    .line 248
    iget v11, v13, Lmkx;->b:I

    .line 249
    .line 250
    add-int/2addr v10, v11

    .line 251
    invoke-interface {v12, v3, v10}, Lpac;->g(II)V

    .line 252
    .line 253
    .line 254
    goto :goto_4

    .line 255
    :cond_a
    move-object/from16 v19, v3

    .line 256
    .line 257
    const/16 v16, 0x2

    .line 258
    .line 259
    :goto_4
    invoke-virtual {v6, v8, v0, v5}, Liko;->b(Lmli;ZLandroid/view/inputmethod/EditorInfo;)Ljava/lang/String;

    .line 260
    .line 261
    .line 262
    move-result-object v0

    .line 263
    iget-object v3, v1, Lmkt;->d:Lmli;

    .line 264
    .line 265
    if-nez v3, :cond_b

    .line 266
    .line 267
    sget-object v3, Lmli;->a:Lmli;

    .line 268
    .line 269
    :cond_b
    iget v8, v3, Lmli;->b:I

    .line 270
    .line 271
    and-int/lit8 v8, v8, 0x10

    .line 272
    .line 273
    if-eqz v8, :cond_16

    .line 274
    .line 275
    invoke-static {v3}, Liko;->a(Lmli;)Landroid/text/SpannableStringBuilder;

    .line 276
    .line 277
    .line 278
    move-result-object v8

    .line 279
    sget-object v10, Liko;->g:Landroid/text/style/CharacterStyle;

    .line 280
    .line 281
    invoke-virtual {v8}, Landroid/text/SpannableStringBuilder;->length()I

    .line 282
    .line 283
    .line 284
    move-result v11

    .line 285
    const/16 v13, 0x21

    .line 286
    .line 287
    const/4 v14, 0x0

    .line 288
    invoke-virtual {v8, v10, v14, v11, v13}, Landroid/text/SpannableStringBuilder;->setSpan(Ljava/lang/Object;III)V

    .line 289
    .line 290
    .line 291
    iget-object v10, v3, Lmli;->f:Lmll;

    .line 292
    .line 293
    if-nez v10, :cond_c

    .line 294
    .line 295
    sget-object v10, Lmll;->a:Lmll;

    .line 296
    .line 297
    :cond_c
    iget v11, v10, Lmll;->b:I

    .line 298
    .line 299
    iget-object v13, v3, Lmli;->i:Lmkk;

    .line 300
    .line 301
    if-nez v13, :cond_d

    .line 302
    .line 303
    sget-object v13, Lmkk;->a:Lmkk;

    .line 304
    .line 305
    :cond_d
    iget v13, v13, Lmkk;->b:I

    .line 306
    .line 307
    and-int/lit8 v13, v13, 0x2

    .line 308
    .line 309
    if-eqz v13, :cond_11

    .line 310
    .line 311
    iget-object v3, v3, Lmli;->i:Lmkk;

    .line 312
    .line 313
    if-nez v3, :cond_e

    .line 314
    .line 315
    sget-object v3, Lmkk;->a:Lmkk;

    .line 316
    .line 317
    :cond_e
    iget v3, v3, Lmkk;->e:I

    .line 318
    .line 319
    invoke-static {v3}, La;->aC(I)I

    .line 320
    .line 321
    .line 322
    move-result v3

    .line 323
    if-eqz v3, :cond_f

    .line 324
    .line 325
    const/4 v13, 0x1

    .line 326
    if-ne v3, v13, :cond_11

    .line 327
    .line 328
    :cond_f
    iget-object v3, v10, Lmll;->c:Laaxu;

    .line 329
    .line 330
    invoke-interface {v3}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 331
    .line 332
    .line 333
    move-result-object v3

    .line 334
    const/4 v10, 0x0

    .line 335
    :goto_5
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 336
    .line 337
    .line 338
    move-result v13

    .line 339
    if-eqz v13, :cond_14

    .line 340
    .line 341
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 342
    .line 343
    .line 344
    move-result-object v13

    .line 345
    check-cast v13, Lmlk;

    .line 346
    .line 347
    iget-object v15, v13, Lmlk;->c:Ljava/lang/String;

    .line 348
    .line 349
    invoke-virtual {v15}, Ljava/lang/String;->length()I

    .line 350
    .line 351
    .line 352
    move-result v15

    .line 353
    iget v13, v13, Lmlk;->b:I

    .line 354
    .line 355
    invoke-static {v13}, La;->at(I)I

    .line 356
    .line 357
    .line 358
    move-result v13

    .line 359
    if-eqz v13, :cond_10

    .line 360
    .line 361
    const/4 v14, 0x3

    .line 362
    if-ne v13, v14, :cond_10

    .line 363
    .line 364
    sget-object v13, Liko;->c:Landroid/text/style/CharacterStyle;

    .line 365
    .line 366
    goto :goto_6

    .line 367
    :cond_10
    new-instance v13, Landroid/text/style/BackgroundColorSpan;

    .line 368
    .line 369
    const v14, 0x19ef3566

    .line 370
    .line 371
    .line 372
    invoke-direct {v13, v14}, Landroid/text/style/BackgroundColorSpan;-><init>(I)V

    .line 373
    .line 374
    .line 375
    :goto_6
    add-int v14, v10, v15

    .line 376
    .line 377
    const/16 v15, 0x121

    .line 378
    .line 379
    invoke-virtual {v8, v13, v10, v14, v15}, Landroid/text/SpannableStringBuilder;->setSpan(Ljava/lang/Object;III)V

    .line 380
    .line 381
    .line 382
    move v10, v14

    .line 383
    goto :goto_5

    .line 384
    :cond_11
    invoke-virtual {v8}, Landroid/text/SpannableStringBuilder;->toString()Ljava/lang/String;

    .line 385
    .line 386
    .line 387
    move-result-object v3

    .line 388
    const/4 v14, 0x0

    .line 389
    invoke-virtual {v3, v14, v11}, Ljava/lang/String;->offsetByCodePoints(II)I

    .line 390
    .line 391
    .line 392
    move-result v3

    .line 393
    invoke-virtual {v8}, Landroid/text/SpannableStringBuilder;->length()I

    .line 394
    .line 395
    .line 396
    move-result v13

    .line 397
    if-eq v11, v13, :cond_12

    .line 398
    .line 399
    sget-object v13, Liko;->e:Landroid/text/style/CharacterStyle;

    .line 400
    .line 401
    invoke-virtual {v8}, Landroid/text/SpannableStringBuilder;->length()I

    .line 402
    .line 403
    .line 404
    move-result v14

    .line 405
    const/16 v15, 0x121

    .line 406
    .line 407
    invoke-virtual {v8, v13, v3, v14, v15}, Landroid/text/SpannableStringBuilder;->setSpan(Ljava/lang/Object;III)V

    .line 408
    .line 409
    .line 410
    :cond_12
    if-lez v11, :cond_14

    .line 411
    .line 412
    iget-boolean v10, v10, Lmll;->d:Z

    .line 413
    .line 414
    if-eqz v10, :cond_13

    .line 415
    .line 416
    invoke-virtual {v8}, Landroid/text/SpannableStringBuilder;->toString()Ljava/lang/String;

    .line 417
    .line 418
    .line 419
    move-result-object v10

    .line 420
    add-int/lit8 v13, v11, -0x1

    .line 421
    .line 422
    const/4 v14, 0x0

    .line 423
    invoke-virtual {v10, v14, v13}, Ljava/lang/String;->offsetByCodePoints(II)I

    .line 424
    .line 425
    .line 426
    move-result v10

    .line 427
    sget-object v13, Liko;->d:Landroid/text/style/CharacterStyle;

    .line 428
    .line 429
    const/16 v15, 0x121

    .line 430
    .line 431
    invoke-virtual {v8, v13, v14, v10, v15}, Landroid/text/SpannableStringBuilder;->setSpan(Ljava/lang/Object;III)V

    .line 432
    .line 433
    .line 434
    sget-object v13, Liko;->f:Landroid/text/style/CharacterStyle;

    .line 435
    .line 436
    invoke-virtual {v8, v13, v10, v3, v15}, Landroid/text/SpannableStringBuilder;->setSpan(Ljava/lang/Object;III)V

    .line 437
    .line 438
    .line 439
    goto :goto_7

    .line 440
    :cond_13
    sget-object v10, Liko;->d:Landroid/text/style/CharacterStyle;

    .line 441
    .line 442
    const/4 v14, 0x0

    .line 443
    const/16 v15, 0x121

    .line 444
    .line 445
    invoke-virtual {v8, v10, v14, v3, v15}, Landroid/text/SpannableStringBuilder;->setSpan(Ljava/lang/Object;III)V

    .line 446
    .line 447
    .line 448
    :cond_14
    :goto_7
    if-lez v11, :cond_15

    .line 449
    .line 450
    const/4 v3, 0x1

    .line 451
    goto :goto_8

    .line 452
    :cond_15
    const/4 v3, 0x0

    .line 453
    :goto_8
    invoke-virtual {v6, v8, v3}, Liko;->d(Ljava/lang/CharSequence;I)V

    .line 454
    .line 455
    .line 456
    goto :goto_9

    .line 457
    :cond_16
    invoke-static {v1}, Liko;->e(Lmkt;)Z

    .line 458
    .line 459
    .line 460
    move-result v3

    .line 461
    if-eqz v3, :cond_17

    .line 462
    .line 463
    const-string v3, ""

    .line 464
    .line 465
    const/4 v13, 0x1

    .line 466
    invoke-virtual {v6, v3, v13}, Liko;->d(Ljava/lang/CharSequence;I)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 467
    .line 468
    .line 469
    :cond_17
    :goto_9
    invoke-interface {v12}, Lpac;->i()V

    .line 470
    .line 471
    .line 472
    goto :goto_a

    .line 473
    :cond_18
    move-object/from16 v19, v3

    .line 474
    .line 475
    const/16 v16, 0x2

    .line 476
    .line 477
    :try_start_1
    invoke-virtual {v6, v8, v0, v5}, Liko;->b(Lmli;ZLandroid/view/inputmethod/EditorInfo;)Ljava/lang/String;

    .line 478
    .line 479
    .line 480
    move-result-object v0

    .line 481
    invoke-static {v2, v12}, Liko;->c(Lojj;Lpac;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 482
    .line 483
    .line 484
    iget-object v3, v6, Liko;->h:Lpac;

    .line 485
    .line 486
    invoke-interface {v3}, Lpac;->i()V

    .line 487
    .line 488
    .line 489
    :goto_a
    iget-object v3, v4, Likp;->c:Liko;

    .line 490
    .line 491
    iget-object v3, v3, Liko;->i:Ljava/lang/String;

    .line 492
    .line 493
    iget-object v10, v4, Likp;->d:Likn;

    .line 494
    .line 495
    iget-object v6, v10, Likn;->e:Lmkk;

    .line 496
    .line 497
    invoke-static {}, Lilz;->a()Lwyx;

    .line 498
    .line 499
    .line 500
    move-result-object v8

    .line 501
    iget v11, v1, Lmkt;->b:I

    .line 502
    .line 503
    and-int/lit8 v11, v11, 0x2

    .line 504
    .line 505
    const/16 v20, 0x0

    .line 506
    .line 507
    if-eqz v11, :cond_1a

    .line 508
    .line 509
    iget-object v11, v1, Lmkt;->d:Lmli;

    .line 510
    .line 511
    if-nez v11, :cond_19

    .line 512
    .line 513
    sget-object v11, Lmli;->a:Lmli;

    .line 514
    .line 515
    :cond_19
    iget-object v11, v11, Lmli;->i:Lmkk;

    .line 516
    .line 517
    if-nez v11, :cond_1b

    .line 518
    .line 519
    sget-object v11, Lmkk;->a:Lmkk;

    .line 520
    .line 521
    goto :goto_b

    .line 522
    :cond_1a
    move-object/from16 v11, v20

    .line 523
    .line 524
    :cond_1b
    :goto_b
    iget v12, v1, Lmkt;->b:I

    .line 525
    .line 526
    and-int/lit8 v12, v12, 0x2

    .line 527
    .line 528
    if-eqz v12, :cond_1d

    .line 529
    .line 530
    iget-object v12, v1, Lmkt;->d:Lmli;

    .line 531
    .line 532
    if-nez v12, :cond_1c

    .line 533
    .line 534
    sget-object v12, Lmli;->a:Lmli;

    .line 535
    .line 536
    :cond_1c
    iget-object v12, v12, Lmli;->g:Lmkl;

    .line 537
    .line 538
    if-nez v12, :cond_1e

    .line 539
    .line 540
    sget-object v12, Lmkl;->a:Lmkl;

    .line 541
    .line 542
    goto :goto_c

    .line 543
    :cond_1d
    move-object/from16 v12, v20

    .line 544
    .line 545
    :cond_1e
    :goto_c
    iget-object v13, v1, Lmkt;->d:Lmli;

    .line 546
    .line 547
    if-nez v13, :cond_1f

    .line 548
    .line 549
    sget-object v13, Lmli;->a:Lmli;

    .line 550
    .line 551
    :cond_1f
    iget-object v13, v13, Lmli;->i:Lmkk;

    .line 552
    .line 553
    if-nez v13, :cond_20

    .line 554
    .line 555
    sget-object v13, Lmkk;->a:Lmkk;

    .line 556
    .line 557
    :cond_20
    iget-object v13, v13, Lmkk;->d:Laaxu;

    .line 558
    .line 559
    invoke-interface {v13}, Laaxu;->size()I

    .line 560
    .line 561
    .line 562
    move-result v13

    .line 563
    if-lez v13, :cond_23

    .line 564
    .line 565
    if-eqz v7, :cond_22

    .line 566
    .line 567
    iget-object v7, v1, Lmkt;->d:Lmli;

    .line 568
    .line 569
    if-nez v7, :cond_21

    .line 570
    .line 571
    sget-object v7, Lmli;->a:Lmli;

    .line 572
    .line 573
    :cond_21
    iget v7, v7, Lmli;->b:I

    .line 574
    .line 575
    and-int/lit8 v7, v7, 0x20

    .line 576
    .line 577
    if-eqz v7, :cond_23

    .line 578
    .line 579
    :cond_22
    const/4 v13, 0x1

    .line 580
    goto :goto_d

    .line 581
    :cond_23
    const/4 v13, 0x0

    .line 582
    :goto_d
    iget-object v7, v1, Lmkt;->d:Lmli;

    .line 583
    .line 584
    if-nez v7, :cond_24

    .line 585
    .line 586
    sget-object v7, Lmli;->a:Lmli;

    .line 587
    .line 588
    :cond_24
    iget-object v7, v7, Lmli;->g:Lmkl;

    .line 589
    .line 590
    if-nez v7, :cond_25

    .line 591
    .line 592
    sget-object v7, Lmkl;->a:Lmkl;

    .line 593
    .line 594
    :cond_25
    iget v14, v7, Lmkl;->c:I

    .line 595
    .line 596
    invoke-static {v3}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 597
    .line 598
    .line 599
    move-result v15

    .line 600
    invoke-virtual/range {v10 .. v15}, Likn;->a(Lmkk;Lmkl;ZIZ)Z

    .line 601
    .line 602
    .line 603
    move-result v7

    .line 604
    invoke-static {v3}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 605
    .line 606
    .line 607
    move-result v11

    .line 608
    if-eqz v11, :cond_27

    .line 609
    .line 610
    iget-object v11, v4, Likp;->a:Lpac;

    .line 611
    .line 612
    invoke-static {v11, v4}, Lild;->a(Lpab;Likp;)Lilc;

    .line 613
    .line 614
    .line 615
    move-result-object v11

    .line 616
    iget-object v12, v4, Likp;->e:Likr;

    .line 617
    .line 618
    iget-object v13, v4, Likp;->f:Landroid/content/Context;

    .line 619
    .line 620
    iget-object v11, v11, Lilc;->a:Ljava/lang/String;

    .line 621
    .line 622
    invoke-interface {v12, v13, v5, v11}, Likr;->c(Landroid/content/Context;Landroid/view/inputmethod/EditorInfo;Ljava/lang/String;)Z

    .line 623
    .line 624
    .line 625
    move-result v5

    .line 626
    if-eqz v5, :cond_27

    .line 627
    .line 628
    iget-object v5, v4, Likp;->b:Lqhw;

    .line 629
    .line 630
    sget-object v11, Lime;->l:Lime;

    .line 631
    .line 632
    const/4 v14, 0x0

    .line 633
    new-array v12, v14, [Ljava/lang/Object;

    .line 634
    .line 635
    invoke-interface {v5, v11, v12}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 636
    .line 637
    .line 638
    iget-object v5, v10, Likn;->e:Lmkk;

    .line 639
    .line 640
    if-eqz v5, :cond_26

    .line 641
    .line 642
    invoke-virtual {v5}, Laaxe;->q()Laawz;

    .line 643
    .line 644
    .line 645
    move-result-object v5

    .line 646
    goto :goto_e

    .line 647
    :cond_26
    sget-object v5, Lmkk;->a:Lmkk;

    .line 648
    .line 649
    invoke-virtual {v5}, Laaxe;->n()Laawz;

    .line 650
    .line 651
    .line 652
    move-result-object v5

    .line 653
    :goto_e
    sget-object v11, Lmkn;->b:Lmkn;

    .line 654
    .line 655
    invoke-virtual {v11}, Laaxe;->n()Laawz;

    .line 656
    .line 657
    .line 658
    move-result-object v11

    .line 659
    invoke-virtual {v11}, Laawz;->O()V

    .line 660
    .line 661
    .line 662
    iget-object v12, v11, Laawz;->b:Laaxe;

    .line 663
    .line 664
    check-cast v12, Lmkn;

    .line 665
    .line 666
    const-string v13, "GenAi \ud83d\ude00\u2726"

    .line 667
    .line 668
    invoke-static {v13}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 669
    .line 670
    .line 671
    iget v14, v12, Lmkn;->c:I

    .line 672
    .line 673
    or-int/lit8 v14, v14, 0x8

    .line 674
    .line 675
    iput v14, v12, Lmkn;->c:I

    .line 676
    .line 677
    iput-object v13, v12, Lmkn;->g:Ljava/lang/String;

    .line 678
    .line 679
    invoke-virtual {v11}, Laawz;->O()V

    .line 680
    .line 681
    .line 682
    iget-object v12, v11, Laawz;->b:Laaxe;

    .line 683
    .line 684
    check-cast v12, Lmkn;

    .line 685
    .line 686
    iget v13, v12, Lmkn;->c:I

    .line 687
    .line 688
    const/16 v17, 0x1

    .line 689
    .line 690
    or-int/lit8 v13, v13, 0x1

    .line 691
    .line 692
    iput v13, v12, Lmkn;->c:I

    .line 693
    .line 694
    const/16 v13, -0x1e

    .line 695
    .line 696
    iput v13, v12, Lmkn;->d:I

    .line 697
    .line 698
    invoke-virtual {v11}, Laawz;->J()Laaxe;

    .line 699
    .line 700
    .line 701
    move-result-object v11

    .line 702
    check-cast v11, Lmkn;

    .line 703
    .line 704
    invoke-virtual {v5, v11}, Laawz;->ap(Lmkn;)V

    .line 705
    .line 706
    .line 707
    invoke-virtual {v5}, Laawz;->J()Laaxe;

    .line 708
    .line 709
    .line 710
    move-result-object v5

    .line 711
    move-object v11, v5

    .line 712
    check-cast v11, Lmkk;

    .line 713
    .line 714
    const/4 v14, 0x0

    .line 715
    const/4 v15, 0x1

    .line 716
    const/4 v12, 0x0

    .line 717
    const/4 v13, 0x1

    .line 718
    invoke-virtual/range {v10 .. v15}, Likn;->a(Lmkk;Lmkl;ZIZ)Z

    .line 719
    .line 720
    .line 721
    :cond_27
    iget-object v5, v10, Likn;->e:Lmkk;

    .line 722
    .line 723
    if-eqz v7, :cond_28

    .line 724
    .line 725
    if-eqz v2, :cond_28

    .line 726
    .line 727
    iget-wide v10, v2, Lojj;->j:J

    .line 728
    .line 729
    invoke-static {v10, v11}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 730
    .line 731
    .line 732
    move-result-object v7

    .line 733
    invoke-virtual {v4, v7}, Likp;->d(Lj$/time/Duration;)V

    .line 734
    .line 735
    .line 736
    :cond_28
    sget-object v7, Lhnl;->k:Lomh;

    .line 737
    .line 738
    invoke-interface {v7}, Lomh;->g()Ljava/lang/Object;

    .line 739
    .line 740
    .line 741
    move-result-object v7

    .line 742
    check-cast v7, Ljava/lang/Boolean;

    .line 743
    .line 744
    invoke-virtual {v7}, Ljava/lang/Boolean;->booleanValue()Z

    .line 745
    .line 746
    .line 747
    move-result v7

    .line 748
    if-eqz v7, :cond_35

    .line 749
    .line 750
    iget-object v7, v1, Lmkt;->d:Lmli;

    .line 751
    .line 752
    if-nez v7, :cond_29

    .line 753
    .line 754
    sget-object v10, Lmli;->a:Lmli;

    .line 755
    .line 756
    goto :goto_f

    .line 757
    :cond_29
    move-object v10, v7

    .line 758
    :goto_f
    iget v10, v10, Lmli;->b:I

    .line 759
    .line 760
    and-int/lit16 v10, v10, 0x800

    .line 761
    .line 762
    if-eqz v10, :cond_35

    .line 763
    .line 764
    if-nez v7, :cond_2a

    .line 765
    .line 766
    sget-object v10, Lmli;->a:Lmli;

    .line 767
    .line 768
    goto :goto_10

    .line 769
    :cond_2a
    move-object v10, v7

    .line 770
    :goto_10
    iget v10, v10, Lmli;->b:I

    .line 771
    .line 772
    and-int/lit8 v10, v10, 0x10

    .line 773
    .line 774
    if-nez v10, :cond_35

    .line 775
    .line 776
    if-nez v7, :cond_2b

    .line 777
    .line 778
    sget-object v7, Lmli;->a:Lmli;

    .line 779
    .line 780
    :cond_2b
    iget-object v7, v7, Lmli;->h:Lmls;

    .line 781
    .line 782
    if-nez v7, :cond_2c

    .line 783
    .line 784
    sget-object v7, Lmls;->a:Lmls;

    .line 785
    .line 786
    :cond_2c
    iget v10, v7, Lmls;->c:I

    .line 787
    .line 788
    invoke-static {v10}, La;->ay(I)I

    .line 789
    .line 790
    .line 791
    move-result v10

    .line 792
    if-nez v10, :cond_2d

    .line 793
    .line 794
    const/4 v13, 0x1

    .line 795
    goto :goto_11

    .line 796
    :cond_2d
    move v13, v10

    .line 797
    :goto_11
    iget-boolean v7, v7, Lmls;->b:Z

    .line 798
    .line 799
    iget-boolean v10, v4, Likp;->g:Z

    .line 800
    .line 801
    if-ne v7, v10, :cond_2e

    .line 802
    .line 803
    iget v10, v4, Likp;->h:I

    .line 804
    .line 805
    if-eq v13, v10, :cond_35

    .line 806
    .line 807
    :cond_2e
    add-int/lit8 v10, v13, -0x1

    .line 808
    .line 809
    if-eqz v10, :cond_33

    .line 810
    .line 811
    const/4 v11, 0x1

    .line 812
    if-eq v10, v11, :cond_32

    .line 813
    .line 814
    move/from16 v11, v16

    .line 815
    .line 816
    if-eq v10, v11, :cond_31

    .line 817
    .line 818
    const/4 v14, 0x3

    .line 819
    if-eq v10, v14, :cond_30

    .line 820
    .line 821
    const/4 v11, 0x4

    .line 822
    if-eq v10, v11, :cond_2f

    .line 823
    .line 824
    const/4 v11, 0x5

    .line 825
    if-ne v10, v11, :cond_34

    .line 826
    .line 827
    const-string v20, "\uff71"

    .line 828
    .line 829
    goto :goto_12

    .line 830
    :cond_2f
    const-string v20, "\uff21"

    .line 831
    .line 832
    goto :goto_12

    .line 833
    :cond_30
    const-string v20, "_A"

    .line 834
    .line 835
    goto :goto_12

    .line 836
    :cond_31
    const-string v20, "\u30a2"

    .line 837
    .line 838
    goto :goto_12

    .line 839
    :cond_32
    const-string v20, "\u3042"

    .line 840
    .line 841
    goto :goto_12

    .line 842
    :cond_33
    const-string v20, "A"

    .line 843
    .line 844
    :cond_34
    :goto_12
    move-object/from16 v10, v20

    .line 845
    .line 846
    if-eqz v10, :cond_35

    .line 847
    .line 848
    iget-object v11, v4, Likp;->a:Lpac;

    .line 849
    .line 850
    invoke-static {}, Lmse;->a()Lmsc;

    .line 851
    .line 852
    .line 853
    move-result-object v12

    .line 854
    invoke-virtual {v12, v10}, Lmsc;->e(Ljava/lang/String;)V

    .line 855
    .line 856
    .line 857
    sget-object v10, Lmsd;->c:Lmsd;

    .line 858
    .line 859
    iput-object v10, v12, Lmsc;->a:Lmsd;

    .line 860
    .line 861
    invoke-virtual {v12, v7}, Lmsc;->b(Z)V

    .line 862
    .line 863
    .line 864
    invoke-virtual {v12}, Lmsc;->a()Lmse;

    .line 865
    .line 866
    .line 867
    move-result-object v10

    .line 868
    const/16 v12, -0x27d7

    .line 869
    .line 870
    invoke-static {v12, v10}, Lojj;->e(ILjava/lang/Object;)Lojj;

    .line 871
    .line 872
    .line 873
    move-result-object v10

    .line 874
    invoke-interface {v11, v10}, Lpac;->h(Lojj;)V

    .line 875
    .line 876
    .line 877
    iput-boolean v7, v4, Likp;->g:Z

    .line 878
    .line 879
    iput v13, v4, Likp;->h:I

    .line 880
    .line 881
    :cond_35
    move-object v7, v6

    .line 882
    move-object v6, v5

    .line 883
    move-object v5, v7

    .line 884
    move-object v7, v0

    .line 885
    move-object v0, v4

    .line 886
    move-object v4, v3

    .line 887
    move-object/from16 v3, v19

    .line 888
    .line 889
    invoke-virtual/range {v0 .. v8}, Likp;->c(Lmkt;Lojj;Ljava/lang/String;Ljava/lang/String;Lmkk;Lmkk;Ljava/lang/String;Lwyx;)V

    .line 890
    .line 891
    .line 892
    iget-object v0, v9, Lcom/google/android/apps/inputmethod/libs/mozc/ime/SimpleJapaneseIme;->c:Lqhw;

    .line 893
    .line 894
    sget-object v1, Lsbl;->e:Lsbl;

    .line 895
    .line 896
    invoke-static/range {p1 .. p1}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 897
    .line 898
    .line 899
    move-result-object v2

    .line 900
    const/4 v13, 0x1

    .line 901
    new-array v3, v13, [Ljava/lang/Object;

    .line 902
    .line 903
    const/16 v18, 0x0

    .line 904
    .line 905
    aput-object v2, v3, v18

    .line 906
    .line 907
    invoke-interface {v0, v1, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 908
    .line 909
    .line 910
    return-void

    .line 911
    :catchall_0
    move-exception v0

    .line 912
    iget-object v1, v6, Liko;->h:Lpac;

    .line 913
    .line 914
    invoke-interface {v1}, Lpac;->i()V

    .line 915
    .line 916
    .line 917
    throw v0
.end method
