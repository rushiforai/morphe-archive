.class final Lijx;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lybn;


# instance fields
.field final synthetic a:Loab;

.field final synthetic b:Z

.field final synthetic c:Landroid/view/Window;

.field final synthetic d:Landroid/os/IBinder;

.field final synthetic e:Lijy;


# direct methods
.method public constructor <init>(Lijy;Loab;ZLandroid/view/Window;Landroid/os/IBinder;)V
    .locals 0

    .line 1
    iput-object p2, p0, Lijx;->a:Loab;

    .line 2
    .line 3
    iput-boolean p3, p0, Lijx;->b:Z

    .line 4
    .line 5
    iput-object p4, p0, Lijx;->c:Landroid/view/Window;

    .line 6
    .line 7
    iput-object p5, p0, Lijx;->d:Landroid/os/IBinder;

    .line 8
    .line 9
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    iput-object p1, p0, Lijx;->e:Lijy;

    .line 13
    .line 14
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 15
    .line 16
    .line 17
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Throwable;)V
    .locals 7

    .line 1
    sget-object p0, Lijy;->a:Lxhg;

    .line 2
    .line 3
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    const/16 v4, 0x72

    .line 8
    .line 9
    const-string v5, "MigrationHelper.java"

    .line 10
    .line 11
    const-string v1, "Failed to get method getInputMethodEntry future callback."

    .line 12
    .line 13
    const-string v2, "com/google/android/apps/inputmethod/libs/migration/MigrationHelper$1"

    .line 14
    .line 15
    const-string v3, "onFailure"

    .line 16
    .line 17
    move-object v6, p1

    .line 18
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 19
    .line 20
    .line 21
    return-void
.end method

.method public final bridge synthetic b(Ljava/lang/Object;)V
    .locals 26

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    const-string v1, "pref_key_key_long_press_delay has invalid value %s"

    .line 4
    .line 5
    const-string v2, "verifyHandleLongPressDelay"

    .line 6
    .line 7
    move-object/from16 v3, p1

    .line 8
    .line 9
    check-cast v3, Ljava/util/List;

    .line 10
    .line 11
    iget-object v4, v0, Lijx;->a:Loab;

    .line 12
    .line 13
    const v6, 0x7f140527

    .line 14
    .line 15
    .line 16
    const/4 v8, 0x0

    .line 17
    if-eqz v4, :cond_16

    .line 18
    .line 19
    iget-object v9, v0, Lijx;->e:Lijy;

    .line 20
    .line 21
    iget-object v10, v9, Lijy;->d:Landroid/content/Context;

    .line 22
    .line 23
    invoke-static {v10}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 24
    .line 25
    .line 26
    move-result-object v11

    .line 27
    iget-object v12, v4, Loab;->f:Ljava/lang/String;

    .line 28
    .line 29
    invoke-interface {v3}, Ljava/util/List;->isEmpty()Z

    .line 30
    .line 31
    .line 32
    move-result v13

    .line 33
    const/4 v14, 0x5

    .line 34
    if-nez v13, :cond_4

    .line 35
    .line 36
    invoke-static {}, Lphn;->a()Lwyx;

    .line 37
    .line 38
    .line 39
    move-result-object v13

    .line 40
    invoke-virtual {v9, v3, v14}, Loag;->b(Ljava/util/Collection;I)V

    .line 41
    .line 42
    .line 43
    invoke-virtual {v10, v6}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 44
    .line 45
    .line 46
    move-result-object v15

    .line 47
    invoke-virtual {v15, v12}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 48
    .line 49
    .line 50
    move-result v12

    .line 51
    if-eqz v12, :cond_4

    .line 52
    .line 53
    iget-object v9, v9, Lijy;->f:Lphq;

    .line 54
    .line 55
    invoke-interface {v3, v8}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 56
    .line 57
    .line 58
    move-result-object v12

    .line 59
    check-cast v12, Lpho;

    .line 60
    .line 61
    invoke-static {v9, v12}, Lppj;->h(Lphq;Lpho;)V

    .line 62
    .line 63
    .line 64
    new-instance v12, Ljava/util/HashSet;

    .line 65
    .line 66
    invoke-direct {v12}, Ljava/util/HashSet;-><init>()V

    .line 67
    .line 68
    .line 69
    invoke-interface {v3}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 70
    .line 71
    .line 72
    move-result-object v15

    .line 73
    :goto_0
    invoke-interface {v15}, Ljava/util/Iterator;->hasNext()Z

    .line 74
    .line 75
    .line 76
    move-result v16

    .line 77
    if-eqz v16, :cond_0

    .line 78
    .line 79
    invoke-interface {v15}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 80
    .line 81
    .line 82
    move-result-object v16

    .line 83
    check-cast v16, Lpho;

    .line 84
    .line 85
    invoke-interface/range {v16 .. v16}, Lpho;->i()Lskw;

    .line 86
    .line 87
    .line 88
    move-result-object v6

    .line 89
    invoke-interface {v12, v6}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 90
    .line 91
    .line 92
    goto :goto_0

    .line 93
    :cond_0
    new-instance v6, Ljava/util/LinkedHashSet;

    .line 94
    .line 95
    invoke-direct {v6, v3}, Ljava/util/LinkedHashSet;-><init>(Ljava/util/Collection;)V

    .line 96
    .line 97
    .line 98
    invoke-interface {v13}, Ljava/util/List;->size()I

    .line 99
    .line 100
    .line 101
    move-result v15

    .line 102
    move v14, v8

    .line 103
    :goto_1
    if-ge v14, v15, :cond_3

    .line 104
    .line 105
    invoke-interface {v13, v14}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 106
    .line 107
    .line 108
    move-result-object v17

    .line 109
    move-object/from16 v5, v17

    .line 110
    .line 111
    check-cast v5, Lpho;

    .line 112
    .line 113
    invoke-static {v10, v5}, Lpjh;->b(Landroid/content/Context;Lpho;)I

    .line 114
    .line 115
    .line 116
    move-result v8

    .line 117
    invoke-interface {v5}, Lpho;->i()Lskw;

    .line 118
    .line 119
    .line 120
    move-result-object v7

    .line 121
    invoke-interface {v12, v7}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 122
    .line 123
    .line 124
    move-result v7

    .line 125
    if-eqz v7, :cond_1

    .line 126
    .line 127
    const/4 v7, 0x1

    .line 128
    if-eq v8, v7, :cond_2

    .line 129
    .line 130
    if-eqz v8, :cond_2

    .line 131
    .line 132
    :cond_1
    invoke-interface {v6, v5}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 133
    .line 134
    .line 135
    :cond_2
    add-int/lit8 v14, v14, 0x1

    .line 136
    .line 137
    goto :goto_1

    .line 138
    :cond_3
    invoke-static {v6}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 139
    .line 140
    .line 141
    move-result-object v5

    .line 142
    invoke-interface {v9, v5}, Lphq;->m(Ljava/util/Collection;)V

    .line 143
    .line 144
    .line 145
    const-string v5, "ja-JP"

    .line 146
    .line 147
    invoke-static {v5}, Lskw;->g(Ljava/lang/String;)Lskw;

    .line 148
    .line 149
    .line 150
    move-result-object v5

    .line 151
    invoke-interface {v12, v5}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 152
    .line 153
    .line 154
    move-result v5

    .line 155
    if-eqz v5, :cond_4

    .line 156
    .line 157
    const-string v5, "japanese_first_time_user"

    .line 158
    .line 159
    const/4 v6, 0x0

    .line 160
    invoke-virtual {v11, v5, v6}, Lcgm;->f(Ljava/lang/String;Z)V

    .line 161
    .line 162
    .line 163
    :cond_4
    iget-object v4, v4, Loab;->d:Laaxu;

    .line 164
    .line 165
    sget-object v5, Likg;->b:Lomh;

    .line 166
    .line 167
    invoke-interface {v5}, Lomh;->g()Ljava/lang/Object;

    .line 168
    .line 169
    .line 170
    move-result-object v5

    .line 171
    check-cast v5, Ljava/lang/Boolean;

    .line 172
    .line 173
    invoke-virtual {v5}, Ljava/lang/Boolean;->booleanValue()Z

    .line 174
    .line 175
    .line 176
    move-result v5

    .line 177
    const-string v6, "PreferenceDataMigrator.java"

    .line 178
    .line 179
    const-string v7, "doMigration"

    .line 180
    .line 181
    const-string v8, "com/google/android/apps/inputmethod/libs/migration/PreferenceDataMigrator"

    .line 182
    .line 183
    if-nez v5, :cond_5

    .line 184
    .line 185
    sget-object v1, Likg;->a:Lxin;

    .line 186
    .line 187
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 188
    .line 189
    .line 190
    move-result-object v1

    .line 191
    check-cast v1, Lxij;

    .line 192
    .line 193
    const/16 v2, 0x35

    .line 194
    .line 195
    invoke-interface {v1, v8, v7, v2, v6}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 196
    .line 197
    .line 198
    move-result-object v1

    .line 199
    check-cast v1, Lxij;

    .line 200
    .line 201
    const-string v2, "Preference data migration is disabled."

    .line 202
    .line 203
    invoke-interface {v1, v2}, Lxij;->t(Ljava/lang/String;)V

    .line 204
    .line 205
    .line 206
    goto/16 :goto_9

    .line 207
    .line 208
    :cond_5
    invoke-interface {v4}, Ljava/util/List;->size()I

    .line 209
    .line 210
    .line 211
    move-result v5

    .line 212
    const/16 v9, 0x3e8

    .line 213
    .line 214
    if-le v5, v9, :cond_6

    .line 215
    .line 216
    sget-object v1, Likg;->a:Lxin;

    .line 217
    .line 218
    invoke-virtual {v1}, Lxgw;->c()Lxhu;

    .line 219
    .line 220
    .line 221
    move-result-object v1

    .line 222
    check-cast v1, Lxij;

    .line 223
    .line 224
    const/16 v2, 0x39

    .line 225
    .line 226
    invoke-interface {v1, v8, v7, v2, v6}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 227
    .line 228
    .line 229
    move-result-object v1

    .line 230
    check-cast v1, Lxij;

    .line 231
    .line 232
    invoke-interface {v4}, Ljava/util/List;->size()I

    .line 233
    .line 234
    .line 235
    move-result v2

    .line 236
    const-string v4, "Too many (%s) preferences"

    .line 237
    .line 238
    invoke-interface {v1, v4, v2}, Lxij;->u(Ljava/lang/String;I)V

    .line 239
    .line 240
    .line 241
    goto/16 :goto_9

    .line 242
    .line 243
    :cond_6
    const v5, 0x7f1409ac

    .line 244
    .line 245
    .line 246
    invoke-virtual {v10, v5}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 247
    .line 248
    .line 249
    move-result-object v19

    .line 250
    const v5, 0x7f1409a7

    .line 251
    .line 252
    .line 253
    invoke-virtual {v10, v5}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 254
    .line 255
    .line 256
    move-result-object v20

    .line 257
    const v12, 0x7f140a8c

    .line 258
    .line 259
    .line 260
    invoke-virtual {v10, v12}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 261
    .line 262
    .line 263
    move-result-object v21

    .line 264
    const v12, 0x7f140977

    .line 265
    .line 266
    .line 267
    invoke-virtual {v10, v12}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 268
    .line 269
    .line 270
    move-result-object v22

    .line 271
    const v12, 0x7f140974

    .line 272
    .line 273
    .line 274
    invoke-virtual {v10, v12}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 275
    .line 276
    .line 277
    move-result-object v23

    .line 278
    const v12, 0x7f140979

    .line 279
    .line 280
    .line 281
    invoke-virtual {v10, v12}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 282
    .line 283
    .line 284
    move-result-object v24

    .line 285
    invoke-virtual {v10, v5}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 286
    .line 287
    .line 288
    move-result-object v5

    .line 289
    const v12, 0x7f1409a5

    .line 290
    .line 291
    .line 292
    invoke-virtual {v10, v12}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 293
    .line 294
    .line 295
    move-result-object v12

    .line 296
    const v13, 0x7f140a3d

    .line 297
    .line 298
    .line 299
    invoke-virtual {v10, v13}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 300
    .line 301
    .line 302
    move-result-object v14

    .line 303
    filled-new-array {v5, v12, v14}, [Ljava/lang/String;

    .line 304
    .line 305
    .line 306
    move-result-object v25

    .line 307
    invoke-static/range {v19 .. v25}, Lxaf;->u(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;[Ljava/lang/Object;)Lxaf;

    .line 308
    .line 309
    .line 310
    move-result-object v5

    .line 311
    invoke-interface {v4}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 312
    .line 313
    .line 314
    move-result-object v4

    .line 315
    :goto_2
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 316
    .line 317
    .line 318
    move-result v12

    .line 319
    if-eqz v12, :cond_16

    .line 320
    .line 321
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 322
    .line 323
    .line 324
    move-result-object v12

    .line 325
    check-cast v12, Loae;

    .line 326
    .line 327
    iget-object v14, v12, Loae;->d:Ljava/lang/String;

    .line 328
    .line 329
    invoke-static {v14}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 330
    .line 331
    .line 332
    move-result v15

    .line 333
    if-eqz v15, :cond_7

    .line 334
    .line 335
    sget-object v12, Likg;->a:Lxin;

    .line 336
    .line 337
    invoke-virtual {v12}, Lxgw;->c()Lxhu;

    .line 338
    .line 339
    .line 340
    move-result-object v12

    .line 341
    check-cast v12, Lxij;

    .line 342
    .line 343
    const/16 v14, 0x4a

    .line 344
    .line 345
    invoke-interface {v12, v8, v7, v14, v6}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 346
    .line 347
    .line 348
    move-result-object v12

    .line 349
    check-cast v12, Lxij;

    .line 350
    .line 351
    const-string v14, "empty key is found"

    .line 352
    .line 353
    invoke-interface {v12, v14}, Lxij;->t(Ljava/lang/String;)V

    .line 354
    .line 355
    .line 356
    goto/16 :goto_8

    .line 357
    .line 358
    :cond_7
    iget v15, v12, Loae;->b:I

    .line 359
    .line 360
    invoke-static {v15}, Load;->a(I)Load;

    .line 361
    .line 362
    .line 363
    move-result-object v15

    .line 364
    invoke-virtual {v15}, Load;->ordinal()I

    .line 365
    .line 366
    .line 367
    move-result v15

    .line 368
    const/4 v13, 0x3

    .line 369
    if-eq v15, v13, :cond_c

    .line 370
    .line 371
    const/4 v13, 0x4

    .line 372
    if-eq v15, v13, :cond_8

    .line 373
    .line 374
    sget-object v13, Likg;->a:Lxin;

    .line 375
    .line 376
    invoke-virtual {v13}, Lxgw;->c()Lxhu;

    .line 377
    .line 378
    .line 379
    move-result-object v13

    .line 380
    check-cast v13, Lxij;

    .line 381
    .line 382
    const/16 v15, 0x73

    .line 383
    .line 384
    invoke-interface {v13, v8, v7, v15, v6}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 385
    .line 386
    .line 387
    move-result-object v13

    .line 388
    check-cast v13, Lxij;

    .line 389
    .line 390
    iget v12, v12, Loae;->b:I

    .line 391
    .line 392
    invoke-static {v12}, Load;->a(I)Load;

    .line 393
    .line 394
    .line 395
    move-result-object v12

    .line 396
    const-string v15, "Type %s for %s is not supported"

    .line 397
    .line 398
    invoke-interface {v13, v15, v12, v14}, Lxij;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 399
    .line 400
    .line 401
    goto/16 :goto_8

    .line 402
    .line 403
    :cond_8
    iget v13, v12, Loae;->b:I

    .line 404
    .line 405
    const/4 v15, 0x6

    .line 406
    if-ne v13, v15, :cond_b

    .line 407
    .line 408
    if-ne v13, v15, :cond_9

    .line 409
    .line 410
    iget-object v12, v12, Loae;->c:Ljava/lang/Object;

    .line 411
    .line 412
    check-cast v12, Ljava/lang/Boolean;

    .line 413
    .line 414
    invoke-virtual {v12}, Ljava/lang/Boolean;->booleanValue()Z

    .line 415
    .line 416
    .line 417
    move-result v12

    .line 418
    goto :goto_3

    .line 419
    :cond_9
    const/4 v12, 0x0

    .line 420
    :goto_3
    invoke-virtual {v5, v14}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 421
    .line 422
    .line 423
    move-result v13

    .line 424
    if-eqz v13, :cond_a

    .line 425
    .line 426
    invoke-virtual {v11, v14, v12}, Lcgm;->f(Ljava/lang/String;Z)V

    .line 427
    .line 428
    .line 429
    goto/16 :goto_8

    .line 430
    .line 431
    :cond_a
    sget-object v13, Likg;->a:Lxin;

    .line 432
    .line 433
    invoke-virtual {v13}, Lxgw;->c()Lxhu;

    .line 434
    .line 435
    .line 436
    move-result-object v13

    .line 437
    check-cast v13, Lxij;

    .line 438
    .line 439
    const/16 v15, 0x58

    .line 440
    .line 441
    invoke-interface {v13, v8, v7, v15, v6}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 442
    .line 443
    .line 444
    move-result-object v13

    .line 445
    check-cast v13, Lxij;

    .line 446
    .line 447
    const-string v15, "boolean preference (%s, %s) is not supported"

    .line 448
    .line 449
    invoke-interface {v13, v15, v14, v12}, Lxij;->J(Ljava/lang/String;Ljava/lang/Object;Z)V

    .line 450
    .line 451
    .line 452
    goto/16 :goto_8

    .line 453
    .line 454
    :cond_b
    sget-object v12, Likg;->a:Lxin;

    .line 455
    .line 456
    invoke-virtual {v12}, Lxgw;->c()Lxhu;

    .line 457
    .line 458
    .line 459
    move-result-object v12

    .line 460
    check-cast v12, Lxij;

    .line 461
    .line 462
    const/16 v13, 0x50

    .line 463
    .line 464
    invoke-interface {v12, v8, v7, v13, v6}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 465
    .line 466
    .line 467
    move-result-object v12

    .line 468
    check-cast v12, Lxij;

    .line 469
    .line 470
    const-string v13, "boolean value for %s is missing"

    .line 471
    .line 472
    invoke-interface {v12, v13, v14}, Lxij;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 473
    .line 474
    .line 475
    goto/16 :goto_8

    .line 476
    .line 477
    :cond_c
    iget v13, v12, Loae;->b:I

    .line 478
    .line 479
    const/4 v15, 0x5

    .line 480
    if-ne v13, v15, :cond_14

    .line 481
    .line 482
    if-ne v13, v15, :cond_d

    .line 483
    .line 484
    iget-object v12, v12, Loae;->c:Ljava/lang/Object;

    .line 485
    .line 486
    check-cast v12, Ljava/lang/String;

    .line 487
    .line 488
    goto :goto_4

    .line 489
    :cond_d
    const-string v12, ""

    .line 490
    .line 491
    :goto_4
    const v13, 0x7f1409b6

    .line 492
    .line 493
    .line 494
    invoke-virtual {v10, v13}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 495
    .line 496
    .line 497
    move-result-object v13

    .line 498
    invoke-virtual {v13, v14}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 499
    .line 500
    .line 501
    move-result v13

    .line 502
    if-eqz v13, :cond_10

    .line 503
    .line 504
    :try_start_0
    invoke-static {v12}, Ljava/lang/Integer;->parseInt(Ljava/lang/String;)I

    .line 505
    .line 506
    .line 507
    move-result v13

    .line 508
    const/16 v15, 0x32

    .line 509
    .line 510
    if-lt v13, v15, :cond_e

    .line 511
    .line 512
    if-gt v13, v9, :cond_e

    .line 513
    .line 514
    const/4 v13, 0x1

    .line 515
    goto :goto_5

    .line 516
    :cond_e
    const/4 v13, 0x0

    .line 517
    :goto_5
    if-nez v13, :cond_f

    .line 518
    .line 519
    sget-object v15, Likg;->a:Lxin;

    .line 520
    .line 521
    invoke-virtual {v15}, Lxgw;->c()Lxhu;

    .line 522
    .line 523
    .line 524
    move-result-object v15

    .line 525
    check-cast v15, Lxij;

    .line 526
    .line 527
    const/16 v9, 0x7e

    .line 528
    .line 529
    invoke-interface {v15, v8, v2, v9, v6}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 530
    .line 531
    .line 532
    move-result-object v9

    .line 533
    check-cast v9, Lxij;

    .line 534
    .line 535
    invoke-interface {v9, v1, v12}, Lxij;->w(Ljava/lang/String;Ljava/lang/Object;)V
    :try_end_0
    .catch Ljava/lang/NumberFormatException; {:try_start_0 .. :try_end_0} :catch_0

    .line 536
    .line 537
    .line 538
    goto :goto_6

    .line 539
    :catch_0
    sget-object v9, Likg;->a:Lxin;

    .line 540
    .line 541
    invoke-virtual {v9}, Lxgw;->c()Lxhu;

    .line 542
    .line 543
    .line 544
    move-result-object v9

    .line 545
    check-cast v9, Lxij;

    .line 546
    .line 547
    const/16 v13, 0x82

    .line 548
    .line 549
    invoke-interface {v9, v8, v2, v13, v6}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 550
    .line 551
    .line 552
    move-result-object v9

    .line 553
    check-cast v9, Lxij;

    .line 554
    .line 555
    invoke-interface {v9, v1, v12}, Lxij;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 556
    .line 557
    .line 558
    const/4 v13, 0x0

    .line 559
    :cond_f
    :goto_6
    if-eqz v13, :cond_15

    .line 560
    .line 561
    invoke-virtual {v11, v14, v12}, Lcgm;->i(Ljava/lang/String;Ljava/lang/String;)V

    .line 562
    .line 563
    .line 564
    goto/16 :goto_8

    .line 565
    .line 566
    :cond_10
    const v9, 0x7f140a3d

    .line 567
    .line 568
    .line 569
    invoke-virtual {v10, v9}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 570
    .line 571
    .line 572
    move-result-object v13

    .line 573
    invoke-virtual {v13, v14}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 574
    .line 575
    .line 576
    move-result v13

    .line 577
    if-eqz v13, :cond_13

    .line 578
    .line 579
    const v13, 0x7f1408de

    .line 580
    .line 581
    .line 582
    invoke-virtual {v10, v13}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 583
    .line 584
    .line 585
    move-result-object v13

    .line 586
    invoke-virtual {v13, v12}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 587
    .line 588
    .line 589
    move-result v13

    .line 590
    if-nez v13, :cond_11

    .line 591
    .line 592
    const v13, 0x7f1408e0

    .line 593
    .line 594
    .line 595
    invoke-virtual {v10, v13}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 596
    .line 597
    .line 598
    move-result-object v13

    .line 599
    invoke-virtual {v13, v12}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 600
    .line 601
    .line 602
    move-result v13

    .line 603
    if-nez v13, :cond_11

    .line 604
    .line 605
    const v13, 0x7f1408dd

    .line 606
    .line 607
    .line 608
    invoke-virtual {v10, v13}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 609
    .line 610
    .line 611
    move-result-object v13

    .line 612
    invoke-virtual {v13, v12}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 613
    .line 614
    .line 615
    move-result v13

    .line 616
    if-nez v13, :cond_11

    .line 617
    .line 618
    const/4 v13, 0x0

    .line 619
    goto :goto_7

    .line 620
    :cond_11
    const/4 v13, 0x1

    .line 621
    :goto_7
    if-nez v13, :cond_12

    .line 622
    .line 623
    sget-object v13, Likg;->a:Lxin;

    .line 624
    .line 625
    invoke-virtual {v13}, Lxgw;->c()Lxhu;

    .line 626
    .line 627
    .line 628
    move-result-object v13

    .line 629
    check-cast v13, Lxij;

    .line 630
    .line 631
    const-string v14, "verifyHandleOnehandedMode"

    .line 632
    .line 633
    const/16 v15, 0x8d

    .line 634
    .line 635
    invoke-interface {v13, v8, v14, v15, v6}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 636
    .line 637
    .line 638
    move-result-object v13

    .line 639
    check-cast v13, Lxij;

    .line 640
    .line 641
    const-string v14, "pref_key_one_handed_mode has invalid value %s"

    .line 642
    .line 643
    invoke-interface {v13, v14, v12}, Lxij;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 644
    .line 645
    .line 646
    goto :goto_8

    .line 647
    :cond_12
    invoke-virtual {v11, v14, v12}, Lcgm;->i(Ljava/lang/String;Ljava/lang/String;)V

    .line 648
    .line 649
    .line 650
    goto :goto_8

    .line 651
    :cond_13
    sget-object v13, Likg;->a:Lxin;

    .line 652
    .line 653
    invoke-virtual {v13}, Lxgw;->c()Lxhu;

    .line 654
    .line 655
    .line 656
    move-result-object v13

    .line 657
    check-cast v13, Lxij;

    .line 658
    .line 659
    const/16 v15, 0x6f

    .line 660
    .line 661
    invoke-interface {v13, v8, v7, v15, v6}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 662
    .line 663
    .line 664
    move-result-object v13

    .line 665
    check-cast v13, Lxij;

    .line 666
    .line 667
    const-string v15, "string preference (%s, %s) is not supported"

    .line 668
    .line 669
    invoke-interface {v13, v15, v14, v12}, Lxij;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 670
    .line 671
    .line 672
    goto :goto_8

    .line 673
    :cond_14
    sget-object v12, Likg;->a:Lxin;

    .line 674
    .line 675
    invoke-virtual {v12}, Lxgw;->c()Lxhu;

    .line 676
    .line 677
    .line 678
    move-result-object v12

    .line 679
    check-cast v12, Lxij;

    .line 680
    .line 681
    const/16 v13, 0x5f

    .line 682
    .line 683
    invoke-interface {v12, v8, v7, v13, v6}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 684
    .line 685
    .line 686
    move-result-object v12

    .line 687
    check-cast v12, Lxij;

    .line 688
    .line 689
    const-string v13, "String value for %s is missing"

    .line 690
    .line 691
    invoke-interface {v12, v13, v14}, Lxij;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 692
    .line 693
    .line 694
    :cond_15
    :goto_8
    const/16 v9, 0x3e8

    .line 695
    .line 696
    goto/16 :goto_2

    .line 697
    .line 698
    :cond_16
    :goto_9
    iget-object v1, v0, Lijx;->a:Loab;

    .line 699
    .line 700
    if-eqz v1, :cond_1a

    .line 701
    .line 702
    iget-object v2, v0, Lijx;->e:Lijy;

    .line 703
    .line 704
    iget-object v1, v1, Loab;->f:Ljava/lang/String;

    .line 705
    .line 706
    iget-object v2, v2, Lijy;->d:Landroid/content/Context;

    .line 707
    .line 708
    const v4, 0x7f14046e

    .line 709
    .line 710
    .line 711
    invoke-virtual {v2, v4}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 712
    .line 713
    .line 714
    move-result-object v4

    .line 715
    invoke-virtual {v1, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 716
    .line 717
    .line 718
    move-result v4

    .line 719
    if-eqz v4, :cond_17

    .line 720
    .line 721
    sget-object v1, Lxta;->b:Lxta;

    .line 722
    .line 723
    goto :goto_a

    .line 724
    :cond_17
    const v4, 0x7f140527

    .line 725
    .line 726
    .line 727
    invoke-virtual {v2, v4}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 728
    .line 729
    .line 730
    move-result-object v4

    .line 731
    invoke-virtual {v1, v4}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 732
    .line 733
    .line 734
    move-result v4

    .line 735
    if-eqz v4, :cond_18

    .line 736
    .line 737
    sget-object v1, Lxta;->c:Lxta;

    .line 738
    .line 739
    goto :goto_a

    .line 740
    :cond_18
    const v4, 0x7f14050f

    .line 741
    .line 742
    .line 743
    invoke-virtual {v2, v4}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 744
    .line 745
    .line 746
    move-result-object v2

    .line 747
    invoke-virtual {v1, v2}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 748
    .line 749
    .line 750
    move-result v2

    .line 751
    if-eqz v2, :cond_19

    .line 752
    .line 753
    sget-object v1, Lxta;->d:Lxta;

    .line 754
    .line 755
    goto :goto_a

    .line 756
    :cond_19
    sget-object v2, Lijy;->a:Lxhg;

    .line 757
    .line 758
    sget-object v4, Lood;->a:Lood;

    .line 759
    .line 760
    invoke-virtual {v2, v4}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 761
    .line 762
    .line 763
    move-result-object v2

    .line 764
    const/16 v4, 0xf4

    .line 765
    .line 766
    const-string v5, "MigrationHelper.java"

    .line 767
    .line 768
    const-string v6, "com/google/android/apps/inputmethod/libs/migration/MigrationHelper"

    .line 769
    .line 770
    const-string v7, "getSourceImeName"

    .line 771
    .line 772
    invoke-interface {v2, v6, v7, v4, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 773
    .line 774
    .line 775
    move-result-object v2

    .line 776
    check-cast v2, Lxhd;

    .line 777
    .line 778
    const-string v4, "Unknown packageName %s."

    .line 779
    .line 780
    invoke-interface {v2, v4, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 781
    .line 782
    .line 783
    :cond_1a
    sget-object v1, Lxta;->a:Lxta;

    .line 784
    .line 785
    :goto_a
    move-object v10, v1

    .line 786
    iget-object v1, v0, Lijx;->e:Lijy;

    .line 787
    .line 788
    sget-object v2, Lqkg;->a:Lqkg;

    .line 789
    .line 790
    iget-boolean v8, v0, Lijx;->b:Z

    .line 791
    .line 792
    if-eqz v8, :cond_1b

    .line 793
    .line 794
    sget-object v4, Lxsz;->c:Lxsz;

    .line 795
    .line 796
    goto :goto_b

    .line 797
    :cond_1b
    sget-object v4, Lxsz;->b:Lxsz;

    .line 798
    .line 799
    :goto_b
    iget-object v5, v1, Lijy;->c:Lqhw;

    .line 800
    .line 801
    const/4 v13, 0x3

    .line 802
    new-array v6, v13, [Ljava/lang/Object;

    .line 803
    .line 804
    const/16 v17, 0x0

    .line 805
    .line 806
    aput-object v4, v6, v17

    .line 807
    .line 808
    const/16 v18, 0x1

    .line 809
    .line 810
    aput-object v10, v6, v18

    .line 811
    .line 812
    const/4 v4, 0x2

    .line 813
    aput-object v3, v6, v4

    .line 814
    .line 815
    invoke-interface {v5, v2, v6}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 816
    .line 817
    .line 818
    iget-object v2, v1, Lijy;->d:Landroid/content/Context;

    .line 819
    .line 820
    invoke-static {v2}, Lrhc;->c(Landroid/content/Context;)V

    .line 821
    .line 822
    .line 823
    iget-object v2, v0, Lijx;->c:Landroid/view/Window;

    .line 824
    .line 825
    iget-object v6, v0, Lijx;->d:Landroid/os/IBinder;

    .line 826
    .line 827
    invoke-static {}, Lphn;->a()Lwyx;

    .line 828
    .line 829
    .line 830
    move-result-object v9

    .line 831
    if-eqz v2, :cond_1c

    .line 832
    .line 833
    invoke-virtual {v2}, Landroid/view/Window;->getDecorView()Landroid/view/View;

    .line 834
    .line 835
    .line 836
    move-result-object v0

    .line 837
    new-instance v2, Landroid/graphics/Rect;

    .line 838
    .line 839
    invoke-direct {v2}, Landroid/graphics/Rect;-><init>()V

    .line 840
    .line 841
    .line 842
    invoke-virtual {v0, v2}, Landroid/view/View;->getWindowVisibleDisplayFrame(Landroid/graphics/Rect;)V

    .line 843
    .line 844
    .line 845
    new-instance v4, Lijw;

    .line 846
    .line 847
    invoke-virtual {v0}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 848
    .line 849
    .line 850
    move-result-object v5

    .line 851
    invoke-virtual {v2}, Landroid/graphics/Rect;->height()I

    .line 852
    .line 853
    .line 854
    move-result v7

    .line 855
    invoke-direct/range {v4 .. v10}, Lijw;-><init>(Landroid/content/Context;Landroid/os/IBinder;IZLjava/util/List;Lxta;)V

    .line 856
    .line 857
    .line 858
    iput-object v4, v1, Lijy;->b:Lijw;

    .line 859
    .line 860
    iget-object v0, v1, Lijy;->b:Lijw;

    .line 861
    .line 862
    invoke-virtual {v0}, Ltoq;->show()V

    .line 863
    .line 864
    .line 865
    :cond_1c
    return-void
.end method
