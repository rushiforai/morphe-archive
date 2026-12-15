.class public Lcom/google/android/libraries/surveys/internal/view/EmbeddedSurveyFragment;
.super Lac;
.source "PG"

# interfaces
.implements Lvtf;
.implements Lvth;


# static fields
.field static final a:Lj$/time/Duration;


# instance fields
.field b:Lj$/time/Duration;

.field public c:Lvtj;

.field public d:Z

.field private final e:Landroid/os/Handler;

.field private f:Lvqn;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-wide/16 v0, 0x1

    .line 2
    .line 3
    invoke-static {v0, v1}, Lj$/time/Duration;->ofMinutes(J)Lj$/time/Duration;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lcom/google/android/libraries/surveys/internal/view/EmbeddedSurveyFragment;->a:Lj$/time/Duration;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>()V
    .locals 2

    .line 1
    invoke-direct {p0}, Lac;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Landroid/os/Handler;

    .line 5
    .line 6
    invoke-static {}, Landroid/os/Looper;->getMainLooper()Landroid/os/Looper;

    .line 7
    .line 8
    .line 9
    move-result-object v1

    .line 10
    invoke-direct {v0, v1}, Landroid/os/Handler;-><init>(Landroid/os/Looper;)V

    .line 11
    .line 12
    .line 13
    iput-object v0, p0, Lcom/google/android/libraries/surveys/internal/view/EmbeddedSurveyFragment;->e:Landroid/os/Handler;

    .line 14
    .line 15
    return-void
.end method


# virtual methods
.method public final J(Landroid/view/LayoutInflater;Landroid/view/ViewGroup;Landroid/os/Bundle;)Landroid/view/View;
    .locals 35

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p3

    .line 4
    .line 5
    iget-object v2, v0, Lac;->n:Landroid/os/Bundle;

    .line 6
    .line 7
    const-string v3, "Answer"

    .line 8
    .line 9
    if-eqz v1, :cond_0

    .line 10
    .line 11
    invoke-virtual {v1, v3}, Landroid/os/Bundle;->getParcelable(Ljava/lang/String;)Landroid/os/Parcelable;

    .line 12
    .line 13
    .line 14
    move-result-object v3

    .line 15
    check-cast v3, Lvqt;

    .line 16
    .line 17
    move-object v5, v1

    .line 18
    goto :goto_0

    .line 19
    :cond_0
    invoke-virtual {v2, v3}, Landroid/os/Bundle;->getParcelable(Ljava/lang/String;)Landroid/os/Parcelable;

    .line 20
    .line 21
    .line 22
    move-result-object v3

    .line 23
    check-cast v3, Lvqt;

    .line 24
    .line 25
    const/4 v5, 0x0

    .line 26
    :goto_0
    const-string v6, "TriggerId"

    .line 27
    .line 28
    invoke-virtual {v2, v6}, Landroid/os/Bundle;->getString(Ljava/lang/String;)Ljava/lang/String;

    .line 29
    .line 30
    .line 31
    move-result-object v6

    .line 32
    const-string v7, "SurveyPayload"

    .line 33
    .line 34
    invoke-virtual {v2, v7}, Landroid/os/Bundle;->getByteArray(Ljava/lang/String;)[B

    .line 35
    .line 36
    .line 37
    move-result-object v7

    .line 38
    if-eqz v7, :cond_1

    .line 39
    .line 40
    sget-object v8, Labfp;->a:Labfp;

    .line 41
    .line 42
    invoke-static {v8, v7}, Lvrk;->c(Laayi;[B)Laayi;

    .line 43
    .line 44
    .line 45
    move-result-object v7

    .line 46
    check-cast v7, Labfp;

    .line 47
    .line 48
    goto :goto_1

    .line 49
    :cond_1
    const/4 v7, 0x0

    .line 50
    :goto_1
    const-string v8, "SurveySession"

    .line 51
    .line 52
    invoke-virtual {v2, v8}, Landroid/os/Bundle;->getByteArray(Ljava/lang/String;)[B

    .line 53
    .line 54
    .line 55
    move-result-object v8

    .line 56
    if-eqz v8, :cond_2

    .line 57
    .line 58
    sget-object v9, Labge;->a:Labge;

    .line 59
    .line 60
    invoke-static {v9, v8}, Lvrk;->c(Laayi;[B)Laayi;

    .line 61
    .line 62
    .line 63
    move-result-object v8

    .line 64
    check-cast v8, Labge;

    .line 65
    .line 66
    goto :goto_2

    .line 67
    :cond_2
    const/4 v8, 0x0

    .line 68
    :goto_2
    const/4 v10, 0x2

    .line 69
    const/4 v11, 0x1

    .line 70
    const/4 v12, 0x0

    .line 71
    if-eqz v6, :cond_1b

    .line 72
    .line 73
    if-eqz v7, :cond_1b

    .line 74
    .line 75
    iget-object v13, v7, Labfp;->g:Laaxu;

    .line 76
    .line 77
    invoke-interface {v13}, Laaxu;->size()I

    .line 78
    .line 79
    .line 80
    move-result v13

    .line 81
    if-eqz v13, :cond_1b

    .line 82
    .line 83
    if-eqz v3, :cond_1b

    .line 84
    .line 85
    if-nez v8, :cond_3

    .line 86
    .line 87
    move/from16 v31, v10

    .line 88
    .line 89
    move/from16 v30, v11

    .line 90
    .line 91
    const/4 v14, 0x0

    .line 92
    const/16 v33, 0x8

    .line 93
    .line 94
    goto/16 :goto_5

    .line 95
    .line 96
    :cond_3
    new-instance v13, Lvti;

    .line 97
    .line 98
    invoke-direct {v13}, Ljava/lang/Object;-><init>()V

    .line 99
    .line 100
    .line 101
    iget-byte v14, v13, Lvti;->p:B

    .line 102
    .line 103
    or-int/2addr v14, v10

    .line 104
    int-to-byte v14, v14

    .line 105
    iput-byte v14, v13, Lvti;->p:B

    .line 106
    .line 107
    invoke-virtual {v13, v12}, Lvti;->c(Z)V

    .line 108
    .line 109
    .line 110
    invoke-virtual {v13, v12}, Lvti;->d(Z)V

    .line 111
    .line 112
    .line 113
    invoke-virtual {v13, v12}, Lvti;->f(I)V

    .line 114
    .line 115
    .line 116
    invoke-virtual {v13, v12}, Lvti;->e(Z)V

    .line 117
    .line 118
    .line 119
    new-instance v14, Landroid/os/Bundle;

    .line 120
    .line 121
    invoke-direct {v14}, Landroid/os/Bundle;-><init>()V

    .line 122
    .line 123
    .line 124
    iput-object v14, v13, Lvti;->m:Landroid/os/Bundle;

    .line 125
    .line 126
    invoke-virtual {v13, v12}, Lvti;->b(I)V

    .line 127
    .line 128
    .line 129
    invoke-virtual {v13, v11}, Lvti;->a(Z)V

    .line 130
    .line 131
    .line 132
    iput-object v7, v13, Lvti;->a:Labfp;

    .line 133
    .line 134
    iput-object v3, v13, Lvti;->b:Lvqt;

    .line 135
    .line 136
    iput-object v8, v13, Lvti;->f:Labge;

    .line 137
    .line 138
    iput-object v6, v13, Lvti;->e:Ljava/lang/String;

    .line 139
    .line 140
    const-string v3, "IsSubmitting"

    .line 141
    .line 142
    if-eqz v5, :cond_4

    .line 143
    .line 144
    invoke-virtual {v5, v3}, Landroid/os/Bundle;->getBoolean(Ljava/lang/String;)Z

    .line 145
    .line 146
    .line 147
    move-result v3

    .line 148
    goto :goto_3

    .line 149
    :cond_4
    invoke-virtual {v2, v3, v12}, Landroid/os/Bundle;->getBoolean(Ljava/lang/String;Z)Z

    .line 150
    .line 151
    .line 152
    move-result v3

    .line 153
    :goto_3
    invoke-virtual {v13, v3}, Lvti;->d(Z)V

    .line 154
    .line 155
    .line 156
    const-string v3, "LogoResId"

    .line 157
    .line 158
    invoke-virtual {v2, v3}, Landroid/os/Bundle;->containsKey(Ljava/lang/String;)Z

    .line 159
    .line 160
    .line 161
    move-result v6

    .line 162
    if-eqz v6, :cond_5

    .line 163
    .line 164
    invoke-virtual {v2, v3, v12}, Landroid/os/Bundle;->getInt(Ljava/lang/String;I)I

    .line 165
    .line 166
    .line 167
    move-result v3

    .line 168
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 169
    .line 170
    .line 171
    move-result-object v3

    .line 172
    iput-object v3, v13, Lvti;->d:Ljava/lang/Integer;

    .line 173
    .line 174
    :cond_5
    const-string v3, "keepNextButtonForLastQuestion"

    .line 175
    .line 176
    invoke-virtual {v2, v3}, Landroid/os/Bundle;->containsKey(Ljava/lang/String;)Z

    .line 177
    .line 178
    .line 179
    move-result v6

    .line 180
    if-eqz v6, :cond_6

    .line 181
    .line 182
    invoke-virtual {v2, v3, v12}, Landroid/os/Bundle;->getBoolean(Ljava/lang/String;Z)Z

    .line 183
    .line 184
    .line 185
    move-result v3

    .line 186
    invoke-virtual {v13, v3}, Lvti;->e(Z)V

    .line 187
    .line 188
    .line 189
    :cond_6
    const-string v3, "EmbeddedSurveyThemeOverlay"

    .line 190
    .line 191
    invoke-virtual {v2, v3}, Landroid/os/Bundle;->containsKey(Ljava/lang/String;)Z

    .line 192
    .line 193
    .line 194
    move-result v6

    .line 195
    if-eqz v6, :cond_7

    .line 196
    .line 197
    invoke-virtual {v2, v3, v12}, Landroid/os/Bundle;->getInt(Ljava/lang/String;I)I

    .line 198
    .line 199
    .line 200
    move-result v3

    .line 201
    invoke-virtual {v13, v3}, Lvti;->b(I)V

    .line 202
    .line 203
    .line 204
    :cond_7
    if-eqz v5, :cond_8

    .line 205
    .line 206
    const-string v3, "CurrentQuestionIndexForViewPager"

    .line 207
    .line 208
    invoke-virtual {v5, v3}, Landroid/os/Bundle;->getInt(Ljava/lang/String;)I

    .line 209
    .line 210
    .line 211
    move-result v3

    .line 212
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 213
    .line 214
    .line 215
    move-result-object v3

    .line 216
    goto :goto_4

    .line 217
    :cond_8
    const/4 v3, 0x0

    .line 218
    :goto_4
    iput-object v3, v13, Lvti;->h:Ljava/lang/Integer;

    .line 219
    .line 220
    if-eqz v5, :cond_a

    .line 221
    .line 222
    const-string v3, "SingleSelectOrdinalAnswerMappings"

    .line 223
    .line 224
    invoke-virtual {v5, v3}, Landroid/os/Bundle;->getBundle(Ljava/lang/String;)Landroid/os/Bundle;

    .line 225
    .line 226
    .line 227
    move-result-object v3

    .line 228
    if-nez v3, :cond_9

    .line 229
    .line 230
    new-instance v3, Landroid/os/Bundle;

    .line 231
    .line 232
    invoke-direct {v3}, Landroid/os/Bundle;-><init>()V

    .line 233
    .line 234
    .line 235
    :cond_9
    iput-object v3, v13, Lvti;->m:Landroid/os/Bundle;

    .line 236
    .line 237
    :cond_a
    const-string v3, "SurveyCompletionCode"

    .line 238
    .line 239
    const-class v5, Lvqh;

    .line 240
    .line 241
    invoke-static {v2, v3, v5}, Lbon;->s(Landroid/os/Bundle;Ljava/lang/String;Ljava/lang/Class;)Ljava/io/Serializable;

    .line 242
    .line 243
    .line 244
    move-result-object v3

    .line 245
    check-cast v3, Lvqh;

    .line 246
    .line 247
    if-eqz v3, :cond_1a

    .line 248
    .line 249
    iput-object v3, v13, Lvti;->i:Lvqh;

    .line 250
    .line 251
    invoke-virtual {v13, v11}, Lvti;->c(Z)V

    .line 252
    .line 253
    .line 254
    sget-object v3, Lvqw;->a:Lvqw;

    .line 255
    .line 256
    iput-object v3, v13, Lvti;->l:Lvqw;

    .line 257
    .line 258
    const-string v3, "StartingQuestionIndex"

    .line 259
    .line 260
    invoke-virtual {v2, v3}, Landroid/os/Bundle;->getInt(Ljava/lang/String;)I

    .line 261
    .line 262
    .line 263
    move-result v3

    .line 264
    invoke-virtual {v13, v3}, Lvti;->f(I)V

    .line 265
    .line 266
    .line 267
    const-string v3, "EmbeddedSurveyCardElevationEnabled"

    .line 268
    .line 269
    invoke-virtual {v2, v3, v11}, Landroid/os/Bundle;->getBoolean(Ljava/lang/String;Z)Z

    .line 270
    .line 271
    .line 272
    move-result v2

    .line 273
    invoke-virtual {v13, v2}, Lvti;->a(Z)V

    .line 274
    .line 275
    .line 276
    iget-byte v2, v13, Lvti;->p:B

    .line 277
    .line 278
    const/16 v3, 0x7f

    .line 279
    .line 280
    if-ne v2, v3, :cond_b

    .line 281
    .line 282
    iget-object v15, v13, Lvti;->a:Labfp;

    .line 283
    .line 284
    if-eqz v15, :cond_b

    .line 285
    .line 286
    iget-object v2, v13, Lvti;->b:Lvqt;

    .line 287
    .line 288
    if-eqz v2, :cond_b

    .line 289
    .line 290
    iget-object v3, v13, Lvti;->e:Ljava/lang/String;

    .line 291
    .line 292
    if-eqz v3, :cond_b

    .line 293
    .line 294
    iget-object v5, v13, Lvti;->f:Labge;

    .line 295
    .line 296
    if-eqz v5, :cond_b

    .line 297
    .line 298
    iget-object v6, v13, Lvti;->i:Lvqh;

    .line 299
    .line 300
    if-eqz v6, :cond_b

    .line 301
    .line 302
    iget-object v7, v13, Lvti;->l:Lvqw;

    .line 303
    .line 304
    if-eqz v7, :cond_b

    .line 305
    .line 306
    iget-object v8, v13, Lvti;->m:Landroid/os/Bundle;

    .line 307
    .line 308
    if-eqz v8, :cond_b

    .line 309
    .line 310
    new-instance v14, Lvtj;

    .line 311
    .line 312
    iget-boolean v4, v13, Lvti;->c:Z

    .line 313
    .line 314
    move/from16 v30, v11

    .line 315
    .line 316
    iget-object v11, v13, Lvti;->d:Ljava/lang/Integer;

    .line 317
    .line 318
    move/from16 v31, v10

    .line 319
    .line 320
    iget v10, v13, Lvti;->g:I

    .line 321
    .line 322
    iget-object v12, v13, Lvti;->h:Ljava/lang/Integer;

    .line 323
    .line 324
    const/16 v33, 0x8

    .line 325
    .line 326
    iget-boolean v9, v13, Lvti;->j:Z

    .line 327
    .line 328
    move-object/from16 v16, v2

    .line 329
    .line 330
    iget-boolean v2, v13, Lvti;->k:Z

    .line 331
    .line 332
    move/from16 v25, v2

    .line 333
    .line 334
    iget v2, v13, Lvti;->n:I

    .line 335
    .line 336
    iget-boolean v13, v13, Lvti;->o:Z

    .line 337
    .line 338
    move/from16 v28, v2

    .line 339
    .line 340
    move-object/from16 v19, v3

    .line 341
    .line 342
    move/from16 v17, v4

    .line 343
    .line 344
    move-object/from16 v20, v5

    .line 345
    .line 346
    move-object/from16 v23, v6

    .line 347
    .line 348
    move-object/from16 v26, v7

    .line 349
    .line 350
    move-object/from16 v27, v8

    .line 351
    .line 352
    move/from16 v24, v9

    .line 353
    .line 354
    move/from16 v21, v10

    .line 355
    .line 356
    move-object/from16 v18, v11

    .line 357
    .line 358
    move-object/from16 v22, v12

    .line 359
    .line 360
    move/from16 v29, v13

    .line 361
    .line 362
    invoke-direct/range {v14 .. v29}, Lvtj;-><init>(Labfp;Lvqt;ZLjava/lang/Integer;Ljava/lang/String;Labge;ILjava/lang/Integer;Lvqh;ZZLvqw;Landroid/os/Bundle;IZ)V

    .line 363
    .line 364
    .line 365
    goto/16 :goto_5

    .line 366
    .line 367
    :cond_b
    move/from16 v31, v10

    .line 368
    .line 369
    move/from16 v30, v11

    .line 370
    .line 371
    const/16 v33, 0x8

    .line 372
    .line 373
    new-instance v0, Ljava/lang/StringBuilder;

    .line 374
    .line 375
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 376
    .line 377
    .line 378
    iget-object v1, v13, Lvti;->a:Labfp;

    .line 379
    .line 380
    if-nez v1, :cond_c

    .line 381
    .line 382
    const-string v1, " surveyPayload"

    .line 383
    .line 384
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 385
    .line 386
    .line 387
    :cond_c
    iget-object v1, v13, Lvti;->b:Lvqt;

    .line 388
    .line 389
    if-nez v1, :cond_d

    .line 390
    .line 391
    const-string v1, " answer"

    .line 392
    .line 393
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 394
    .line 395
    .line 396
    :cond_d
    iget-byte v1, v13, Lvti;->p:B

    .line 397
    .line 398
    and-int/lit8 v1, v1, 0x1

    .line 399
    .line 400
    if-nez v1, :cond_e

    .line 401
    .line 402
    const-string v1, " isSubmitting"

    .line 403
    .line 404
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 405
    .line 406
    .line 407
    :cond_e
    iget-byte v1, v13, Lvti;->p:B

    .line 408
    .line 409
    and-int/lit8 v1, v1, 0x2

    .line 410
    .line 411
    if-nez v1, :cond_f

    .line 412
    .line 413
    const-string v1, " ignoreFirstQuestion"

    .line 414
    .line 415
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 416
    .line 417
    .line 418
    :cond_f
    iget-object v1, v13, Lvti;->e:Ljava/lang/String;

    .line 419
    .line 420
    if-nez v1, :cond_10

    .line 421
    .line 422
    const-string v1, " triggerId"

    .line 423
    .line 424
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 425
    .line 426
    .line 427
    :cond_10
    iget-object v1, v13, Lvti;->f:Labge;

    .line 428
    .line 429
    if-nez v1, :cond_11

    .line 430
    .line 431
    const-string v1, " surveySession"

    .line 432
    .line 433
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 434
    .line 435
    .line 436
    :cond_11
    iget-byte v1, v13, Lvti;->p:B

    .line 437
    .line 438
    and-int/lit8 v1, v1, 0x4

    .line 439
    .line 440
    if-nez v1, :cond_12

    .line 441
    .line 442
    const-string v1, " startingQuestionIndex"

    .line 443
    .line 444
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 445
    .line 446
    .line 447
    :cond_12
    iget-object v1, v13, Lvti;->i:Lvqh;

    .line 448
    .line 449
    if-nez v1, :cond_13

    .line 450
    .line 451
    const-string v1, " surveyCompletionStyle"

    .line 452
    .line 453
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 454
    .line 455
    .line 456
    :cond_13
    iget-byte v1, v13, Lvti;->p:B

    .line 457
    .line 458
    and-int/lit8 v1, v1, 0x8

    .line 459
    .line 460
    if-nez v1, :cond_14

    .line 461
    .line 462
    const-string v1, " hideCloseButton"

    .line 463
    .line 464
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 465
    .line 466
    .line 467
    :cond_14
    iget-byte v1, v13, Lvti;->p:B

    .line 468
    .line 469
    and-int/lit8 v1, v1, 0x10

    .line 470
    .line 471
    if-nez v1, :cond_15

    .line 472
    .line 473
    const-string v1, " keepNextButtonForLastQuestion"

    .line 474
    .line 475
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 476
    .line 477
    .line 478
    :cond_15
    iget-object v1, v13, Lvti;->l:Lvqw;

    .line 479
    .line 480
    if-nez v1, :cond_16

    .line 481
    .line 482
    const-string v1, " surveyStyle"

    .line 483
    .line 484
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 485
    .line 486
    .line 487
    :cond_16
    iget-object v1, v13, Lvti;->m:Landroid/os/Bundle;

    .line 488
    .line 489
    if-nez v1, :cond_17

    .line 490
    .line 491
    const-string v1, " singleSelectOrdinalAnswerMappings"

    .line 492
    .line 493
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 494
    .line 495
    .line 496
    :cond_17
    iget-byte v1, v13, Lvti;->p:B

    .line 497
    .line 498
    and-int/lit8 v1, v1, 0x20

    .line 499
    .line 500
    if-nez v1, :cond_18

    .line 501
    .line 502
    const-string v1, " embeddedThemeOverlay"

    .line 503
    .line 504
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 505
    .line 506
    .line 507
    :cond_18
    iget-byte v1, v13, Lvti;->p:B

    .line 508
    .line 509
    and-int/lit8 v1, v1, 0x40

    .line 510
    .line 511
    if-nez v1, :cond_19

    .line 512
    .line 513
    const-string v1, " embeddedCardElevationEnabled"

    .line 514
    .line 515
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 516
    .line 517
    .line 518
    :cond_19
    new-instance v1, Ljava/lang/IllegalStateException;

    .line 519
    .line 520
    invoke-virtual {v0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 521
    .line 522
    .line 523
    move-result-object v0

    .line 524
    const-string v2, "Missing required properties:"

    .line 525
    .line 526
    invoke-virtual {v2, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 527
    .line 528
    .line 529
    move-result-object v0

    .line 530
    invoke-direct {v1, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 531
    .line 532
    .line 533
    throw v1

    .line 534
    :cond_1a
    new-instance v0, Ljava/lang/NullPointerException;

    .line 535
    .line 536
    const-string v1, "Null surveyCompletionStyle"

    .line 537
    .line 538
    invoke-direct {v0, v1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 539
    .line 540
    .line 541
    throw v0

    .line 542
    :cond_1b
    move/from16 v31, v10

    .line 543
    .line 544
    move/from16 v30, v11

    .line 545
    .line 546
    const/16 v33, 0x8

    .line 547
    .line 548
    const/4 v14, 0x0

    .line 549
    :goto_5
    iput-object v14, v0, Lcom/google/android/libraries/surveys/internal/view/EmbeddedSurveyFragment;->c:Lvtj;

    .line 550
    .line 551
    if-eqz v14, :cond_36

    .line 552
    .line 553
    invoke-virtual {v0}, Lac;->F()Laz;

    .line 554
    .line 555
    .line 556
    move-result-object v2

    .line 557
    iget-object v3, v0, Lcom/google/android/libraries/surveys/internal/view/EmbeddedSurveyFragment;->c:Lvtj;

    .line 558
    .line 559
    new-instance v4, Lvqn;

    .line 560
    .line 561
    move-object/from16 v5, p1

    .line 562
    .line 563
    invoke-direct {v4, v5, v2, v0, v3}, Lvqn;-><init>(Landroid/view/LayoutInflater;Laz;Lvtf;Lvtj;)V

    .line 564
    .line 565
    .line 566
    iput-object v4, v0, Lcom/google/android/libraries/surveys/internal/view/EmbeddedSurveyFragment;->f:Lvqn;

    .line 567
    .line 568
    iget-object v2, v4, Lvqn;->b:Ljava/util/Set;

    .line 569
    .line 570
    invoke-interface {v2, v0}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 571
    .line 572
    .line 573
    iget-object v2, v0, Lcom/google/android/libraries/surveys/internal/view/EmbeddedSurveyFragment;->f:Lvqn;

    .line 574
    .line 575
    iget-boolean v3, v2, Lvqn;->j:Z

    .line 576
    .line 577
    const v4, 0x7f0b2937

    .line 578
    .line 579
    .line 580
    if-eqz v3, :cond_1d

    .line 581
    .line 582
    iget-object v3, v2, Lvqn;->k:Lvtj;

    .line 583
    .line 584
    iget-object v5, v3, Lvtj;->l:Lvqw;

    .line 585
    .line 586
    sget-object v6, Lvqw;->a:Lvqw;

    .line 587
    .line 588
    if-ne v5, v6, :cond_1d

    .line 589
    .line 590
    iget-object v3, v3, Lvtj;->i:Lvqh;

    .line 591
    .line 592
    sget-object v5, Lvqh;->b:Lvqh;

    .line 593
    .line 594
    if-eq v3, v5, :cond_1c

    .line 595
    .line 596
    sget-object v5, Lvqh;->c:Lvqh;

    .line 597
    .line 598
    if-ne v3, v5, :cond_1d

    .line 599
    .line 600
    :cond_1c
    invoke-virtual {v2, v4}, Lvqn;->b(I)Landroid/view/View;

    .line 601
    .line 602
    .line 603
    move-result-object v2

    .line 604
    move/from16 v3, v33

    .line 605
    .line 606
    invoke-virtual {v2, v3}, Landroid/view/View;->setVisibility(I)V

    .line 607
    .line 608
    .line 609
    goto/16 :goto_e

    .line 610
    .line 611
    :cond_1d
    iget-object v5, v2, Lvqn;->k:Lvtj;

    .line 612
    .line 613
    iget-object v6, v5, Lvtj;->l:Lvqw;

    .line 614
    .line 615
    sget-object v7, Lvqw;->a:Lvqw;

    .line 616
    .line 617
    if-ne v6, v7, :cond_1e

    .line 618
    .line 619
    iget-object v8, v5, Lvtj;->h:Ljava/lang/Integer;

    .line 620
    .line 621
    if-nez v8, :cond_1e

    .line 622
    .line 623
    move/from16 v8, v30

    .line 624
    .line 625
    goto :goto_6

    .line 626
    :cond_1e
    const/4 v8, 0x0

    .line 627
    :goto_6
    iget-object v11, v2, Lvqn;->c:Labfp;

    .line 628
    .line 629
    iget-object v9, v11, Labfp;->c:Labfl;

    .line 630
    .line 631
    if-nez v9, :cond_1f

    .line 632
    .line 633
    sget-object v9, Labfl;->a:Labfl;

    .line 634
    .line 635
    :cond_1f
    iget-boolean v9, v9, Labfl;->b:Z

    .line 636
    .line 637
    invoke-virtual {v2}, Lvqn;->e()Lvqs;

    .line 638
    .line 639
    .line 640
    move-result-object v10

    .line 641
    if-eqz v9, :cond_20

    .line 642
    .line 643
    if-eqz v8, :cond_21

    .line 644
    .line 645
    :cond_20
    sget-object v8, Lswj;->a:Lacjv;

    .line 646
    .line 647
    invoke-virtual {v8, v10}, Lacjv;->k(Lvqs;)V

    .line 648
    .line 649
    .line 650
    :cond_21
    if-ne v6, v7, :cond_24

    .line 651
    .line 652
    iget-boolean v8, v5, Lvtj;->o:Z

    .line 653
    .line 654
    const v9, 0x7f0b033d

    .line 655
    .line 656
    .line 657
    invoke-virtual {v2, v9}, Lvqn;->b(I)Landroid/view/View;

    .line 658
    .line 659
    .line 660
    move-result-object v9

    .line 661
    check-cast v9, Landroid/widget/FrameLayout;

    .line 662
    .line 663
    const/4 v10, 0x0

    .line 664
    invoke-virtual {v9, v10}, Landroid/widget/FrameLayout;->setClipToPadding(Z)V

    .line 665
    .line 666
    .line 667
    invoke-virtual {v9, v10}, Landroid/widget/FrameLayout;->setClipChildren(Z)V

    .line 668
    .line 669
    .line 670
    if-eqz v8, :cond_22

    .line 671
    .line 672
    iget-object v12, v2, Lvqn;->a:Landroid/view/View;

    .line 673
    .line 674
    invoke-virtual {v12}, Landroid/view/View;->getResources()Landroid/content/res/Resources;

    .line 675
    .line 676
    .line 677
    move-result-object v12

    .line 678
    const v13, 0x7f0700ae

    .line 679
    .line 680
    .line 681
    invoke-virtual {v12, v13}, Landroid/content/res/Resources;->getDimensionPixelOffset(I)I

    .line 682
    .line 683
    .line 684
    move-result v32

    .line 685
    move/from16 v12, v32

    .line 686
    .line 687
    goto :goto_7

    .line 688
    :cond_22
    move v12, v10

    .line 689
    :goto_7
    invoke-virtual {v9, v10, v12, v10, v10}, Landroid/widget/FrameLayout;->setPadding(IIII)V

    .line 690
    .line 691
    .line 692
    if-nez v8, :cond_23

    .line 693
    .line 694
    iget-object v8, v2, Lvqn;->h:Lcom/google/android/material/card/MaterialCardView;

    .line 695
    .line 696
    const/4 v9, 0x0

    .line 697
    invoke-virtual {v8, v9}, Landroidx/cardview/widget/CardView;->d(F)V

    .line 698
    .line 699
    .line 700
    :cond_23
    iget-object v8, v2, Lvqn;->h:Lcom/google/android/material/card/MaterialCardView;

    .line 701
    .line 702
    invoke-virtual {v8}, Lcom/google/android/material/card/MaterialCardView;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 703
    .line 704
    .line 705
    move-result-object v9

    .line 706
    check-cast v9, Landroid/widget/FrameLayout$LayoutParams;

    .line 707
    .line 708
    const/4 v10, -0x1

    .line 709
    iput v10, v9, Landroid/widget/FrameLayout$LayoutParams;->width:I

    .line 710
    .line 711
    const v10, 0x800033

    .line 712
    .line 713
    .line 714
    iput v10, v9, Landroid/widget/FrameLayout$LayoutParams;->gravity:I

    .line 715
    .line 716
    invoke-virtual {v8, v9}, Lcom/google/android/material/card/MaterialCardView;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 717
    .line 718
    .line 719
    :cond_24
    if-eq v6, v7, :cond_26

    .line 720
    .line 721
    iget-object v8, v2, Lvqn;->h:Lcom/google/android/material/card/MaterialCardView;

    .line 722
    .line 723
    invoke-virtual {v8}, Lcom/google/android/material/card/MaterialCardView;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 724
    .line 725
    .line 726
    move-result-object v9

    .line 727
    check-cast v9, Landroid/widget/FrameLayout$LayoutParams;

    .line 728
    .line 729
    invoke-virtual {v8}, Lcom/google/android/material/card/MaterialCardView;->getContext()Landroid/content/Context;

    .line 730
    .line 731
    .line 732
    move-result-object v10

    .line 733
    invoke-static {v10}, Lvrc;->d(Landroid/content/Context;)Z

    .line 734
    .line 735
    .line 736
    move-result v10

    .line 737
    if-eqz v10, :cond_25

    .line 738
    .line 739
    const/4 v10, -0x2

    .line 740
    iput v10, v9, Landroid/widget/FrameLayout$LayoutParams;->width:I

    .line 741
    .line 742
    goto :goto_8

    .line 743
    :cond_25
    invoke-virtual {v8}, Lcom/google/android/material/card/MaterialCardView;->getContext()Landroid/content/Context;

    .line 744
    .line 745
    .line 746
    move-result-object v10

    .line 747
    invoke-static {v10}, Lvrc;->a(Landroid/content/Context;)I

    .line 748
    .line 749
    .line 750
    move-result v10

    .line 751
    iput v10, v9, Landroid/widget/FrameLayout$LayoutParams;->width:I

    .line 752
    .line 753
    :goto_8
    invoke-virtual {v8, v9}, Lcom/google/android/material/card/MaterialCardView;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 754
    .line 755
    .line 756
    :cond_26
    iget-object v8, v2, Lvqn;->f:Lvqt;

    .line 757
    .line 758
    iget-object v9, v8, Lvqt;->b:Ljava/lang/String;

    .line 759
    .line 760
    invoke-static {v9}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 761
    .line 762
    .line 763
    move-result v9

    .line 764
    if-eqz v9, :cond_27

    .line 765
    .line 766
    const/4 v9, 0x0

    .line 767
    goto :goto_9

    .line 768
    :cond_27
    iget-object v9, v8, Lvqt;->b:Ljava/lang/String;

    .line 769
    .line 770
    :goto_9
    const v10, 0x7f0b2930

    .line 771
    .line 772
    .line 773
    invoke-virtual {v2, v10}, Lvqn;->b(I)Landroid/view/View;

    .line 774
    .line 775
    .line 776
    move-result-object v12

    .line 777
    check-cast v12, Landroid/widget/ImageButton;

    .line 778
    .line 779
    invoke-virtual {v2}, Lvqn;->a()Landroid/content/Context;

    .line 780
    .line 781
    .line 782
    move-result-object v13

    .line 783
    invoke-static {v13}, Lswj;->v(Landroid/content/Context;)Landroid/graphics/drawable/Drawable;

    .line 784
    .line 785
    .line 786
    move-result-object v13

    .line 787
    invoke-virtual {v12, v13}, Landroid/widget/ImageButton;->setImageDrawable(Landroid/graphics/drawable/Drawable;)V

    .line 788
    .line 789
    .line 790
    new-instance v13, Lvtk;

    .line 791
    .line 792
    const/4 v14, 0x0

    .line 793
    invoke-direct {v13, v2, v9, v14}, Lvtk;-><init>(Ljava/lang/Object;Ljava/lang/String;I)V

    .line 794
    .line 795
    .line 796
    invoke-virtual {v12, v13}, Landroid/widget/ImageButton;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 797
    .line 798
    .line 799
    invoke-virtual {v2, v4}, Lvqn;->b(I)Landroid/view/View;

    .line 800
    .line 801
    .line 802
    move-result-object v4

    .line 803
    invoke-virtual {v4, v14}, Landroid/view/View;->setFocusable(Z)V

    .line 804
    .line 805
    .line 806
    invoke-virtual {v2}, Lvqn;->l()Z

    .line 807
    .line 808
    .line 809
    move-result v4

    .line 810
    iget-object v12, v2, Lvqn;->d:Landroid/view/LayoutInflater;

    .line 811
    .line 812
    iget-object v13, v2, Lvqn;->i:Landroid/widget/LinearLayout;

    .line 813
    .line 814
    const v14, 0x7f0e07c0

    .line 815
    .line 816
    .line 817
    invoke-virtual {v12, v14, v13}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;)Landroid/view/View;

    .line 818
    .line 819
    .line 820
    sget-object v12, Lvri;->c:Lswj;

    .line 821
    .line 822
    sget-object v12, Lvri;->b:Landroid/content/Context;

    .line 823
    .line 824
    invoke-static {v12}, Labyd;->b(Landroid/content/Context;)Z

    .line 825
    .line 826
    .line 827
    move-result v12

    .line 828
    invoke-static {v12}, Lvri;->b(Z)Z

    .line 829
    .line 830
    .line 831
    move-result v12

    .line 832
    if-eqz v12, :cond_28

    .line 833
    .line 834
    invoke-virtual {v2, v4}, Lvqn;->j(Z)V

    .line 835
    .line 836
    .line 837
    goto :goto_a

    .line 838
    :cond_28
    if-nez v4, :cond_29

    .line 839
    .line 840
    const/4 v14, 0x0

    .line 841
    invoke-virtual {v2, v14}, Lvqn;->j(Z)V

    .line 842
    .line 843
    .line 844
    :cond_29
    :goto_a
    if-ne v6, v7, :cond_2b

    .line 845
    .line 846
    iget-object v6, v5, Lvtj;->h:Ljava/lang/Integer;

    .line 847
    .line 848
    if-eqz v6, :cond_2a

    .line 849
    .line 850
    invoke-virtual {v6}, Ljava/lang/Integer;->intValue()I

    .line 851
    .line 852
    .line 853
    move-result v6

    .line 854
    if-eqz v6, :cond_2a

    .line 855
    .line 856
    invoke-virtual {v2}, Lvqn;->n()V

    .line 857
    .line 858
    .line 859
    goto :goto_b

    .line 860
    :cond_2a
    invoke-virtual {v2, v9}, Lvqn;->i(Ljava/lang/String;)V

    .line 861
    .line 862
    .line 863
    goto :goto_b

    .line 864
    :cond_2b
    iget-object v6, v11, Labfp;->c:Labfl;

    .line 865
    .line 866
    if-nez v6, :cond_2c

    .line 867
    .line 868
    sget-object v6, Labfl;->a:Labfl;

    .line 869
    .line 870
    :cond_2c
    iget-boolean v6, v6, Labfl;->b:Z

    .line 871
    .line 872
    if-nez v6, :cond_2d

    .line 873
    .line 874
    invoke-virtual {v2, v9}, Lvqn;->i(Ljava/lang/String;)V

    .line 875
    .line 876
    .line 877
    goto :goto_b

    .line 878
    :cond_2d
    invoke-virtual {v2}, Lvqn;->n()V

    .line 879
    .line 880
    .line 881
    :goto_b
    iget-object v6, v5, Lvtj;->h:Ljava/lang/Integer;

    .line 882
    .line 883
    iget-object v15, v5, Lvtj;->i:Lvqh;

    .line 884
    .line 885
    move-object v7, v9

    .line 886
    new-instance v9, Lvtm;

    .line 887
    .line 888
    move v12, v10

    .line 889
    iget-object v10, v2, Lvqn;->m:Laz;

    .line 890
    .line 891
    move v14, v12

    .line 892
    iget-object v12, v5, Lvtj;->d:Ljava/lang/Integer;

    .line 893
    .line 894
    const/4 v3, 0x0

    .line 895
    invoke-static {v3, v11, v8}, Lvxv;->o(ZLabfp;Lvqt;)Z

    .line 896
    .line 897
    .line 898
    move-result v8

    .line 899
    iget v3, v5, Lvtj;->g:I

    .line 900
    .line 901
    move-object/from16 v16, v13

    .line 902
    .line 903
    const/4 v13, 0x0

    .line 904
    move-object/from16 v34, v16

    .line 905
    .line 906
    move/from16 v16, v3

    .line 907
    .line 908
    move-object/from16 v3, v34

    .line 909
    .line 910
    move/from16 v34, v14

    .line 911
    .line 912
    move v14, v8

    .line 913
    move/from16 v8, v34

    .line 914
    .line 915
    invoke-direct/range {v9 .. v16}, Lvtm;-><init>(Laz;Labfp;Ljava/lang/Integer;ZZLvqh;I)V

    .line 916
    .line 917
    .line 918
    const v10, 0x7f0b2962

    .line 919
    .line 920
    .line 921
    invoke-virtual {v2, v10}, Lvqn;->b(I)Landroid/view/View;

    .line 922
    .line 923
    .line 924
    move-result-object v10

    .line 925
    check-cast v10, Lcom/google/android/libraries/surveys/internal/view/SurveyViewPager;

    .line 926
    .line 927
    iput-object v10, v2, Lvqn;->e:Lcom/google/android/libraries/surveys/internal/view/SurveyViewPager;

    .line 928
    .line 929
    iget-object v10, v2, Lvqn;->e:Lcom/google/android/libraries/surveys/internal/view/SurveyViewPager;

    .line 930
    .line 931
    iget-object v12, v2, Lvqn;->l:Lvtf;

    .line 932
    .line 933
    iput-object v12, v10, Lcom/google/android/libraries/surveys/internal/view/SurveyViewPager;->h:Lvtf;

    .line 934
    .line 935
    invoke-virtual {v10, v9}, Lcql;->k(Lcqb;)V

    .line 936
    .line 937
    .line 938
    iget-object v9, v2, Lvqn;->e:Lcom/google/android/libraries/surveys/internal/view/SurveyViewPager;

    .line 939
    .line 940
    move/from16 v10, v31

    .line 941
    .line 942
    invoke-virtual {v9, v10}, Lcom/google/android/libraries/surveys/internal/view/SurveyViewPager;->setImportantForAccessibility(I)V

    .line 943
    .line 944
    .line 945
    if-eqz v6, :cond_2e

    .line 946
    .line 947
    iget-object v9, v2, Lvqn;->e:Lcom/google/android/libraries/surveys/internal/view/SurveyViewPager;

    .line 948
    .line 949
    invoke-virtual {v6}, Ljava/lang/Integer;->intValue()I

    .line 950
    .line 951
    .line 952
    move-result v6

    .line 953
    invoke-virtual {v9, v6}, Lcql;->l(I)V

    .line 954
    .line 955
    .line 956
    :cond_2e
    if-eqz v4, :cond_2f

    .line 957
    .line 958
    invoke-virtual {v2}, Lvqn;->k()V

    .line 959
    .line 960
    .line 961
    :cond_2f
    const/4 v14, 0x0

    .line 962
    invoke-virtual {v3, v14}, Landroid/widget/LinearLayout;->setVisibility(I)V

    .line 963
    .line 964
    .line 965
    invoke-virtual {v3}, Landroid/widget/LinearLayout;->forceLayout()V

    .line 966
    .line 967
    .line 968
    if-eqz v4, :cond_30

    .line 969
    .line 970
    const v3, 0x7f0b293b

    .line 971
    .line 972
    .line 973
    invoke-virtual {v2, v3}, Lvqn;->b(I)Landroid/view/View;

    .line 974
    .line 975
    .line 976
    move-result-object v3

    .line 977
    check-cast v3, Lcom/google/android/material/button/MaterialButton;

    .line 978
    .line 979
    new-instance v4, Lvtk;

    .line 980
    .line 981
    const/4 v10, 0x2

    .line 982
    invoke-direct {v4, v2, v7, v10}, Lvtk;-><init>(Ljava/lang/Object;Ljava/lang/String;I)V

    .line 983
    .line 984
    .line 985
    invoke-virtual {v3, v4}, Lcom/google/android/material/button/MaterialButton;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 986
    .line 987
    .line 988
    :cond_30
    invoke-virtual {v2}, Lvqn;->c()Ljava/util/Set;

    .line 989
    .line 990
    .line 991
    move-result-object v3

    .line 992
    invoke-interface {v3}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 993
    .line 994
    .line 995
    move-result-object v3

    .line 996
    :goto_c
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 997
    .line 998
    .line 999
    move-result v4

    .line 1000
    if-eqz v4, :cond_31

    .line 1001
    .line 1002
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 1003
    .line 1004
    .line 1005
    move-result-object v4

    .line 1006
    check-cast v4, Lvth;

    .line 1007
    .line 1008
    invoke-interface {v4}, Lvth;->aD()V

    .line 1009
    .line 1010
    .line 1011
    goto :goto_c

    .line 1012
    :cond_31
    invoke-virtual {v2, v8}, Lvqn;->b(I)Landroid/view/View;

    .line 1013
    .line 1014
    .line 1015
    move-result-object v3

    .line 1016
    iget-boolean v4, v5, Lvtj;->j:Z

    .line 1017
    .line 1018
    move/from16 v5, v30

    .line 1019
    .line 1020
    if-eq v5, v4, :cond_32

    .line 1021
    .line 1022
    const/4 v9, 0x0

    .line 1023
    goto :goto_d

    .line 1024
    :cond_32
    const/16 v9, 0x8

    .line 1025
    .line 1026
    :goto_d
    invoke-virtual {v3, v9}, Landroid/view/View;->setVisibility(I)V

    .line 1027
    .line 1028
    .line 1029
    iget-object v3, v2, Lvqn;->e:Lcom/google/android/libraries/surveys/internal/view/SurveyViewPager;

    .line 1030
    .line 1031
    if-eqz v3, :cond_34

    .line 1032
    .line 1033
    invoke-virtual {v3}, Lcom/google/android/libraries/surveys/internal/view/SurveyViewPager;->z()Z

    .line 1034
    .line 1035
    .line 1036
    move-result v3

    .line 1037
    if-eqz v3, :cond_34

    .line 1038
    .line 1039
    iget-object v3, v11, Labfp;->c:Labfl;

    .line 1040
    .line 1041
    if-nez v3, :cond_33

    .line 1042
    .line 1043
    sget-object v3, Labfl;->a:Labfl;

    .line 1044
    .line 1045
    :cond_33
    iget-boolean v3, v3, Labfl;->b:Z

    .line 1046
    .line 1047
    if-nez v3, :cond_34

    .line 1048
    .line 1049
    const/4 v10, 0x2

    .line 1050
    invoke-virtual {v2, v10}, Lvqn;->m(I)V

    .line 1051
    .line 1052
    .line 1053
    :cond_34
    :goto_e
    if-eqz v1, :cond_35

    .line 1054
    .line 1055
    const-string v2, "STATE_IS_AUTO_CLOSE_PENDING"

    .line 1056
    .line 1057
    const/4 v14, 0x0

    .line 1058
    invoke-virtual {v1, v2, v14}, Landroid/os/Bundle;->getBoolean(Ljava/lang/String;Z)Z

    .line 1059
    .line 1060
    .line 1061
    move-result v1

    .line 1062
    if-eqz v1, :cond_35

    .line 1063
    .line 1064
    invoke-virtual {v0}, Lcom/google/android/libraries/surveys/internal/view/EmbeddedSurveyFragment;->n()V

    .line 1065
    .line 1066
    .line 1067
    :cond_35
    iget-object v0, v0, Lcom/google/android/libraries/surveys/internal/view/EmbeddedSurveyFragment;->f:Lvqn;

    .line 1068
    .line 1069
    iget-object v4, v0, Lvqn;->a:Landroid/view/View;

    .line 1070
    .line 1071
    goto :goto_f

    .line 1072
    :cond_36
    const-string v0, "EmbeddedSurveyFragment"

    .line 1073
    .line 1074
    const-string v1, "Required EXTRAS not found in the intent, bailing out."

    .line 1075
    .line 1076
    invoke-static {v0, v1}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 1077
    .line 1078
    .line 1079
    const/4 v4, 0x0

    .line 1080
    :goto_f
    return-object v4
.end method

.method public final Z()V
    .locals 2

    .line 1
    iget-object v0, p0, Lcom/google/android/libraries/surveys/internal/view/EmbeddedSurveyFragment;->e:Landroid/os/Handler;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-virtual {v0, v1}, Landroid/os/Handler;->removeCallbacksAndMessages(Ljava/lang/Object;)V

    .line 5
    .line 6
    .line 7
    invoke-super {p0}, Lac;->Z()V

    .line 8
    .line 9
    .line 10
    return-void
.end method

.method public final aA()V
    .locals 0

    .line 1
    return-void
.end method

.method public final aB(Z)V
    .locals 0

    .line 1
    iget-object p0, p0, Lcom/google/android/libraries/surveys/internal/view/EmbeddedSurveyFragment;->f:Lvqn;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lvqn;->h(Z)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final aC(Ljava/lang/String;)V
    .locals 2

    .line 1
    invoke-virtual {p0}, Lac;->E()Laf;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-virtual {p0}, Laf;->getWindow()Landroid/view/Window;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    const v0, 0x1020002

    .line 10
    .line 11
    .line 12
    invoke-virtual {p0, v0}, Landroid/view/Window;->findViewById(I)Landroid/view/View;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    const/4 v0, -0x1

    .line 17
    const/4 v1, 0x0

    .line 18
    invoke-static {v1, p0, p1, v0}, Lweu;->k(Landroid/content/Context;Landroid/view/View;Ljava/lang/CharSequence;I)Lweu;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    invoke-virtual {p0}, Lwes;->f()V

    .line 23
    .line 24
    .line 25
    return-void
.end method

.method public final aD()V
    .locals 0

    .line 1
    return-void
.end method

.method public final aE()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final aF()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lcom/google/android/libraries/surveys/internal/view/EmbeddedSurveyFragment;->f:Lvqn;

    .line 2
    .line 3
    invoke-virtual {p0}, Lvqn;->l()Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method public final aG()V
    .locals 1

    .line 1
    iget-object p0, p0, Lcom/google/android/libraries/surveys/internal/view/EmbeddedSurveyFragment;->f:Lvqn;

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    invoke-virtual {p0, v0}, Lvqn;->j(Z)V

    .line 5
    .line 6
    .line 7
    return-void
.end method

.method public final ay(ZLac;)V
    .locals 1

    .line 1
    iget-object p0, p0, Lcom/google/android/libraries/surveys/internal/view/EmbeddedSurveyFragment;->f:Lvqn;

    .line 2
    .line 3
    iget-boolean v0, p0, Lvqn;->j:Z

    .line 4
    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    invoke-static {p2}, Lvtm;->m(Lac;)I

    .line 8
    .line 9
    .line 10
    move-result p2

    .line 11
    iget-object v0, p0, Lvqn;->e:Lcom/google/android/libraries/surveys/internal/view/SurveyViewPager;

    .line 12
    .line 13
    invoke-virtual {v0}, Lcql;->a()I

    .line 14
    .line 15
    .line 16
    move-result v0

    .line 17
    if-ne p2, v0, :cond_0

    .line 18
    .line 19
    iget-object p2, p0, Lvqn;->k:Lvtj;

    .line 20
    .line 21
    iget-boolean p2, p2, Lvtj;->k:Z

    .line 22
    .line 23
    if-nez p2, :cond_0

    .line 24
    .line 25
    invoke-virtual {p0, p1}, Lvqn;->h(Z)V

    .line 26
    .line 27
    .line 28
    :cond_0
    return-void
.end method

.method public final az()V
    .locals 0

    .line 1
    return-void
.end method

.method public final e(Landroid/os/Bundle;)V
    .locals 2

    .line 1
    invoke-super {p0, p1}, Lac;->e(Landroid/os/Bundle;)V

    .line 2
    .line 3
    .line 4
    iget-object p1, p0, Lac;->n:Landroid/os/Bundle;

    .line 5
    .line 6
    if-eqz p1, :cond_1

    .line 7
    .line 8
    const-string v0, "EmbeddedSurveyAutoCloseDelay"

    .line 9
    .line 10
    invoke-virtual {p1, v0}, Landroid/os/Bundle;->containsKey(Ljava/lang/String;)Z

    .line 11
    .line 12
    .line 13
    move-result v1

    .line 14
    if-eqz v1, :cond_1

    .line 15
    .line 16
    invoke-virtual {p1, v0}, Landroid/os/Bundle;->getSerializable(Ljava/lang/String;)Ljava/io/Serializable;

    .line 17
    .line 18
    .line 19
    move-result-object p1

    .line 20
    instance-of v0, p1, Lj$/time/Duration;

    .line 21
    .line 22
    if-eqz v0, :cond_1

    .line 23
    .line 24
    check-cast p1, Lj$/time/Duration;

    .line 25
    .line 26
    invoke-virtual {p1}, Lj$/time/Duration;->isNegative()Z

    .line 27
    .line 28
    .line 29
    move-result v0

    .line 30
    if-nez v0, :cond_1

    .line 31
    .line 32
    sget-object v0, Lcom/google/android/libraries/surveys/internal/view/EmbeddedSurveyFragment;->a:Lj$/time/Duration;

    .line 33
    .line 34
    invoke-interface {p1, v0}, Ljava/lang/Comparable;->compareTo(Ljava/lang/Object;)I

    .line 35
    .line 36
    .line 37
    move-result v1

    .line 38
    if-lez v1, :cond_0

    .line 39
    .line 40
    move-object p1, v0

    .line 41
    :cond_0
    iput-object p1, p0, Lcom/google/android/libraries/surveys/internal/view/EmbeddedSurveyFragment;->b:Lj$/time/Duration;

    .line 42
    .line 43
    :cond_1
    return-void
.end method

.method public final fw()Laz;
    .locals 0

    .line 1
    invoke-virtual {p0}, Lac;->F()Laz;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final h(Landroid/os/Bundle;)V
    .locals 2

    .line 1
    iget-object v0, p0, Lcom/google/android/libraries/surveys/internal/view/EmbeddedSurveyFragment;->f:Lvqn;

    .line 2
    .line 3
    iget-object v0, v0, Lvqn;->e:Lcom/google/android/libraries/surveys/internal/view/SurveyViewPager;

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {v0}, Lcql;->a()I

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    goto :goto_0

    .line 12
    :cond_0
    const/4 v0, 0x0

    .line 13
    :goto_0
    const-string v1, "CurrentQuestionIndexForViewPager"

    .line 14
    .line 15
    invoke-virtual {p1, v1, v0}, Landroid/os/Bundle;->putInt(Ljava/lang/String;I)V

    .line 16
    .line 17
    .line 18
    iget-object v0, p0, Lcom/google/android/libraries/surveys/internal/view/EmbeddedSurveyFragment;->f:Lvqn;

    .line 19
    .line 20
    iget-boolean v0, v0, Lvqn;->j:Z

    .line 21
    .line 22
    const-string v1, "IsSubmitting"

    .line 23
    .line 24
    invoke-virtual {p1, v1, v0}, Landroid/os/Bundle;->putBoolean(Ljava/lang/String;Z)V

    .line 25
    .line 26
    .line 27
    iget-object v0, p0, Lcom/google/android/libraries/surveys/internal/view/EmbeddedSurveyFragment;->f:Lvqn;

    .line 28
    .line 29
    iget-object v0, v0, Lvqn;->f:Lvqt;

    .line 30
    .line 31
    const-string v1, "Answer"

    .line 32
    .line 33
    invoke-virtual {p1, v1, v0}, Landroid/os/Bundle;->putParcelable(Ljava/lang/String;Landroid/os/Parcelable;)V

    .line 34
    .line 35
    .line 36
    iget-object v0, p0, Lcom/google/android/libraries/surveys/internal/view/EmbeddedSurveyFragment;->f:Lvqn;

    .line 37
    .line 38
    iget-object v0, v0, Lvqn;->g:Landroid/os/Bundle;

    .line 39
    .line 40
    const-string v1, "SingleSelectOrdinalAnswerMappings"

    .line 41
    .line 42
    invoke-virtual {p1, v1, v0}, Landroid/os/Bundle;->putBundle(Ljava/lang/String;Landroid/os/Bundle;)V

    .line 43
    .line 44
    .line 45
    iget-boolean p0, p0, Lcom/google/android/libraries/surveys/internal/view/EmbeddedSurveyFragment;->d:Z

    .line 46
    .line 47
    const-string v0, "STATE_IS_AUTO_CLOSE_PENDING"

    .line 48
    .line 49
    invoke-virtual {p1, v0, p0}, Landroid/os/Bundle;->putBoolean(Ljava/lang/String;Z)V

    .line 50
    .line 51
    .line 52
    return-void
.end method

.method public final bridge synthetic m()Landroid/app/Activity;
    .locals 0

    .line 1
    invoke-super {p0}, Lac;->D()Laf;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final n()V
    .locals 4

    .line 1
    iget-object v0, p0, Lcom/google/android/libraries/surveys/internal/view/EmbeddedSurveyFragment;->b:Lj$/time/Duration;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    const/4 v0, 0x1

    .line 6
    iput-boolean v0, p0, Lcom/google/android/libraries/surveys/internal/view/EmbeddedSurveyFragment;->d:Z

    .line 7
    .line 8
    iget-object v0, p0, Lcom/google/android/libraries/surveys/internal/view/EmbeddedSurveyFragment;->e:Landroid/os/Handler;

    .line 9
    .line 10
    const/4 v1, 0x0

    .line 11
    invoke-virtual {v0, v1}, Landroid/os/Handler;->removeCallbacksAndMessages(Ljava/lang/Object;)V

    .line 12
    .line 13
    .line 14
    new-instance v1, Lviy;

    .line 15
    .line 16
    const/16 v2, 0x9

    .line 17
    .line 18
    invoke-direct {v1, p0, v2}, Lviy;-><init>(Ljava/lang/Object;I)V

    .line 19
    .line 20
    .line 21
    iget-object p0, p0, Lcom/google/android/libraries/surveys/internal/view/EmbeddedSurveyFragment;->b:Lj$/time/Duration;

    .line 22
    .line 23
    invoke-virtual {p0}, Lj$/time/Duration;->toMillis()J

    .line 24
    .line 25
    .line 26
    move-result-wide v2

    .line 27
    invoke-virtual {v0, v1, v2, v3}, Landroid/os/Handler;->postDelayed(Ljava/lang/Runnable;J)Z

    .line 28
    .line 29
    .line 30
    :cond_0
    return-void
.end method

.method public final o()V
    .locals 1

    .line 1
    iget-object p0, p0, Lcom/google/android/libraries/surveys/internal/view/EmbeddedSurveyFragment;->f:Lvqn;

    .line 2
    .line 3
    const v0, 0x7f0b2930

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0, v0}, Lvqn;->b(I)Landroid/view/View;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    check-cast p0, Landroid/widget/ImageButton;

    .line 11
    .line 12
    if-eqz p0, :cond_0

    .line 13
    .line 14
    const/16 v0, 0x8

    .line 15
    .line 16
    invoke-virtual {p0, v0}, Landroid/widget/ImageButton;->setVisibility(I)V

    .line 17
    .line 18
    .line 19
    :cond_0
    return-void
.end method

.method public final p()V
    .locals 0

    .line 1
    iget-object p0, p0, Lcom/google/android/libraries/surveys/internal/view/EmbeddedSurveyFragment;->f:Lvqn;

    .line 2
    .line 3
    invoke-virtual {p0}, Lvqn;->g()V

    .line 4
    .line 5
    .line 6
    return-void
.end method
