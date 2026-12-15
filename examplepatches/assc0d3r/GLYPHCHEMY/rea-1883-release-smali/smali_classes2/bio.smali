.class public final Lbio;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public a:I

.field public b:I

.field c:I

.field d:Lbhp;

.field e:Lbiy;

.field f:Landroid/content/Context;

.field public g:I

.field public h:I

.field public i:I

.field public j:I

.field private k:Z

.field private l:I

.field private m:I

.field private n:I

.field private o:I

.field private p:Ljava/lang/String;

.field private q:I

.field private r:Ljava/lang/String;

.field private s:I

.field private t:I

.field private u:I


# direct methods
.method public constructor <init>(Landroid/content/Context;Lorg/xmlpull/v1/XmlPullParser;)V
    .locals 16

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    move-object/from16 v2, p2

    .line 6
    .line 7
    const-string v3, "Error parsing XML resource"

    .line 8
    .line 9
    const-string v4, "ViewTransition"

    .line 10
    .line 11
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 12
    .line 13
    .line 14
    const/4 v5, -0x1

    .line 15
    iput v5, v0, Lbio;->b:I

    .line 16
    .line 17
    const/4 v6, 0x0

    .line 18
    iput-boolean v6, v0, Lbio;->k:Z

    .line 19
    .line 20
    iput v6, v0, Lbio;->l:I

    .line 21
    .line 22
    iput v5, v0, Lbio;->m:I

    .line 23
    .line 24
    iput v5, v0, Lbio;->n:I

    .line 25
    .line 26
    iput v6, v0, Lbio;->q:I

    .line 27
    .line 28
    const/4 v7, 0x0

    .line 29
    iput-object v7, v0, Lbio;->r:Ljava/lang/String;

    .line 30
    .line 31
    iput v5, v0, Lbio;->s:I

    .line 32
    .line 33
    iput v5, v0, Lbio;->g:I

    .line 34
    .line 35
    iput v5, v0, Lbio;->h:I

    .line 36
    .line 37
    iput v5, v0, Lbio;->t:I

    .line 38
    .line 39
    iput v5, v0, Lbio;->u:I

    .line 40
    .line 41
    iput v5, v0, Lbio;->i:I

    .line 42
    .line 43
    iput v5, v0, Lbio;->j:I

    .line 44
    .line 45
    iput-object v1, v0, Lbio;->f:Landroid/content/Context;

    .line 46
    .line 47
    :try_start_0
    invoke-interface {v2}, Lorg/xmlpull/v1/XmlPullParser;->getEventType()I

    .line 48
    .line 49
    .line 50
    move-result v7

    .line 51
    :goto_0
    const/4 v8, 0x1

    .line 52
    if-eq v7, v8, :cond_18

    .line 53
    .line 54
    const/4 v9, 0x2

    .line 55
    const/4 v10, 0x3

    .line 56
    if-eq v7, v9, :cond_0

    .line 57
    .line 58
    if-ne v7, v10, :cond_17

    .line 59
    .line 60
    invoke-interface {v2}, Lorg/xmlpull/v1/XmlPullParser;->getName()Ljava/lang/String;

    .line 61
    .line 62
    .line 63
    move-result-object v7

    .line 64
    invoke-virtual {v4, v7}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 65
    .line 66
    .line 67
    move-result v7

    .line 68
    if-eqz v7, :cond_17

    .line 69
    .line 70
    return-void

    .line 71
    :cond_0
    invoke-interface {v2}, Lorg/xmlpull/v1/XmlPullParser;->getName()Ljava/lang/String;

    .line 72
    .line 73
    .line 74
    move-result-object v7

    .line 75
    invoke-virtual {v7}, Ljava/lang/String;->hashCode()I

    .line 76
    .line 77
    .line 78
    move-result v11
    :try_end_0
    .catch Lorg/xmlpull/v1/XmlPullParserException; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 79
    sparse-switch v11, :sswitch_data_0

    .line 80
    .line 81
    .line 82
    goto/16 :goto_4

    .line 83
    .line 84
    :sswitch_0
    const-string v9, "CustomAttribute"

    .line 85
    .line 86
    invoke-virtual {v7, v9}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 87
    .line 88
    .line 89
    move-result v9

    .line 90
    if-eqz v9, :cond_16

    .line 91
    .line 92
    goto :goto_1

    .line 93
    :sswitch_1
    const-string v9, "CustomMethod"

    .line 94
    .line 95
    invoke-virtual {v7, v9}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 96
    .line 97
    .line 98
    move-result v9

    .line 99
    if-eqz v9, :cond_16

    .line 100
    .line 101
    :goto_1
    :try_start_1
    iget-object v7, v0, Lbio;->e:Lbiy;

    .line 102
    .line 103
    iget-object v7, v7, Lbiy;->g:Ljava/util/HashMap;

    .line 104
    .line 105
    invoke-static {v1, v2, v7}, Lbiq;->d(Landroid/content/Context;Lorg/xmlpull/v1/XmlPullParser;Ljava/util/HashMap;)V
    :try_end_1
    .catch Lorg/xmlpull/v1/XmlPullParserException; {:try_start_1 .. :try_end_1} :catch_1
    .catch Ljava/io/IOException; {:try_start_1 .. :try_end_1} :catch_0

    .line 106
    .line 107
    .line 108
    goto/16 :goto_5

    .line 109
    .line 110
    :sswitch_2
    invoke-virtual {v7, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 111
    .line 112
    .line 113
    move-result v11

    .line 114
    if-eqz v11, :cond_16

    .line 115
    .line 116
    :try_start_2
    invoke-static {v2}, Landroid/util/Xml;->asAttributeSet(Lorg/xmlpull/v1/XmlPullParser;)Landroid/util/AttributeSet;

    .line 117
    .line 118
    .line 119
    move-result-object v7

    .line 120
    sget-object v11, Lbjh;->v:[I

    .line 121
    .line 122
    invoke-virtual {v1, v7, v11}, Landroid/content/Context;->obtainStyledAttributes(Landroid/util/AttributeSet;[I)Landroid/content/res/TypedArray;

    .line 123
    .line 124
    .line 125
    move-result-object v7

    .line 126
    invoke-virtual {v7}, Landroid/content/res/TypedArray;->getIndexCount()I

    .line 127
    .line 128
    .line 129
    move-result v11

    .line 130
    move v12, v6

    .line 131
    :goto_2
    if-ge v12, v11, :cond_15

    .line 132
    .line 133
    invoke-virtual {v7, v12}, Landroid/content/res/TypedArray;->getIndex(I)I

    .line 134
    .line 135
    .line 136
    move-result v13

    .line 137
    if-nez v13, :cond_1

    .line 138
    .line 139
    iget v13, v0, Lbio;->a:I

    .line 140
    .line 141
    invoke-virtual {v7, v6, v13}, Landroid/content/res/TypedArray;->getResourceId(II)I

    .line 142
    .line 143
    .line 144
    move-result v13

    .line 145
    iput v13, v0, Lbio;->a:I

    .line 146
    .line 147
    goto/16 :goto_3

    .line 148
    .line 149
    :cond_1
    const/16 v14, 0x8

    .line 150
    .line 151
    if-ne v13, v14, :cond_4

    .line 152
    .line 153
    sget-boolean v13, Lbig;->a:Z

    .line 154
    .line 155
    if-eqz v13, :cond_2

    .line 156
    .line 157
    iget v13, v0, Lbio;->o:I

    .line 158
    .line 159
    invoke-virtual {v7, v14, v13}, Landroid/content/res/TypedArray;->getResourceId(II)I

    .line 160
    .line 161
    .line 162
    move-result v13

    .line 163
    iput v13, v0, Lbio;->o:I

    .line 164
    .line 165
    if-ne v13, v5, :cond_14

    .line 166
    .line 167
    invoke-virtual {v7, v14}, Landroid/content/res/TypedArray;->getString(I)Ljava/lang/String;

    .line 168
    .line 169
    .line 170
    move-result-object v13

    .line 171
    iput-object v13, v0, Lbio;->p:Ljava/lang/String;

    .line 172
    .line 173
    goto/16 :goto_3

    .line 174
    .line 175
    :cond_2
    invoke-virtual {v7, v14}, Landroid/content/res/TypedArray;->peekValue(I)Landroid/util/TypedValue;

    .line 176
    .line 177
    .line 178
    move-result-object v13

    .line 179
    iget v13, v13, Landroid/util/TypedValue;->type:I

    .line 180
    .line 181
    if-ne v13, v10, :cond_3

    .line 182
    .line 183
    invoke-virtual {v7, v14}, Landroid/content/res/TypedArray;->getString(I)Ljava/lang/String;

    .line 184
    .line 185
    .line 186
    move-result-object v13

    .line 187
    iput-object v13, v0, Lbio;->p:Ljava/lang/String;

    .line 188
    .line 189
    goto/16 :goto_3

    .line 190
    .line 191
    :cond_3
    iget v13, v0, Lbio;->o:I

    .line 192
    .line 193
    invoke-virtual {v7, v14, v13}, Landroid/content/res/TypedArray;->getResourceId(II)I

    .line 194
    .line 195
    .line 196
    move-result v13

    .line 197
    iput v13, v0, Lbio;->o:I

    .line 198
    .line 199
    goto/16 :goto_3

    .line 200
    .line 201
    :cond_4
    const/16 v14, 0x9

    .line 202
    .line 203
    if-ne v13, v14, :cond_5

    .line 204
    .line 205
    iget v13, v0, Lbio;->b:I

    .line 206
    .line 207
    invoke-virtual {v7, v14, v13}, Landroid/content/res/TypedArray;->getInt(II)I

    .line 208
    .line 209
    .line 210
    move-result v13

    .line 211
    iput v13, v0, Lbio;->b:I

    .line 212
    .line 213
    goto/16 :goto_3

    .line 214
    .line 215
    :cond_5
    const/16 v14, 0xc

    .line 216
    .line 217
    if-ne v13, v14, :cond_6

    .line 218
    .line 219
    iget-boolean v13, v0, Lbio;->k:Z

    .line 220
    .line 221
    invoke-virtual {v7, v14, v13}, Landroid/content/res/TypedArray;->getBoolean(IZ)Z

    .line 222
    .line 223
    .line 224
    move-result v13

    .line 225
    iput-boolean v13, v0, Lbio;->k:Z

    .line 226
    .line 227
    goto/16 :goto_3

    .line 228
    .line 229
    :cond_6
    const/16 v14, 0xa

    .line 230
    .line 231
    if-ne v13, v14, :cond_7

    .line 232
    .line 233
    iget v13, v0, Lbio;->l:I

    .line 234
    .line 235
    invoke-virtual {v7, v14, v13}, Landroid/content/res/TypedArray;->getInt(II)I

    .line 236
    .line 237
    .line 238
    move-result v13

    .line 239
    iput v13, v0, Lbio;->l:I

    .line 240
    .line 241
    goto/16 :goto_3

    .line 242
    .line 243
    :cond_7
    const/4 v14, 0x4

    .line 244
    if-ne v13, v14, :cond_8

    .line 245
    .line 246
    iget v13, v0, Lbio;->m:I

    .line 247
    .line 248
    invoke-virtual {v7, v14, v13}, Landroid/content/res/TypedArray;->getInt(II)I

    .line 249
    .line 250
    .line 251
    move-result v13

    .line 252
    iput v13, v0, Lbio;->m:I

    .line 253
    .line 254
    goto/16 :goto_3

    .line 255
    .line 256
    :cond_8
    const/16 v14, 0xd

    .line 257
    .line 258
    if-ne v13, v14, :cond_9

    .line 259
    .line 260
    iget v13, v0, Lbio;->n:I

    .line 261
    .line 262
    invoke-virtual {v7, v14, v13}, Landroid/content/res/TypedArray;->getInt(II)I

    .line 263
    .line 264
    .line 265
    move-result v13

    .line 266
    iput v13, v0, Lbio;->n:I

    .line 267
    .line 268
    goto/16 :goto_3

    .line 269
    .line 270
    :cond_9
    const/16 v14, 0xe

    .line 271
    .line 272
    if-ne v13, v14, :cond_a

    .line 273
    .line 274
    iget v13, v0, Lbio;->c:I

    .line 275
    .line 276
    invoke-virtual {v7, v14, v13}, Landroid/content/res/TypedArray;->getInt(II)I

    .line 277
    .line 278
    .line 279
    move-result v13

    .line 280
    iput v13, v0, Lbio;->c:I

    .line 281
    .line 282
    goto/16 :goto_3

    .line 283
    .line 284
    :cond_a
    const/4 v14, 0x7

    .line 285
    if-ne v13, v14, :cond_e

    .line 286
    .line 287
    invoke-virtual {v7, v14}, Landroid/content/res/TypedArray;->peekValue(I)Landroid/util/TypedValue;

    .line 288
    .line 289
    .line 290
    move-result-object v13

    .line 291
    iget v15, v13, Landroid/util/TypedValue;->type:I

    .line 292
    .line 293
    const/4 v6, -0x2

    .line 294
    if-ne v15, v8, :cond_b

    .line 295
    .line 296
    invoke-virtual {v7, v14, v5}, Landroid/content/res/TypedArray;->getResourceId(II)I

    .line 297
    .line 298
    .line 299
    move-result v13

    .line 300
    iput v13, v0, Lbio;->s:I

    .line 301
    .line 302
    if-eq v13, v5, :cond_14

    .line 303
    .line 304
    iput v6, v0, Lbio;->q:I

    .line 305
    .line 306
    goto/16 :goto_3

    .line 307
    .line 308
    :cond_b
    iget v13, v13, Landroid/util/TypedValue;->type:I

    .line 309
    .line 310
    if-ne v13, v10, :cond_d

    .line 311
    .line 312
    invoke-virtual {v7, v14}, Landroid/content/res/TypedArray;->getString(I)Ljava/lang/String;

    .line 313
    .line 314
    .line 315
    move-result-object v13

    .line 316
    iput-object v13, v0, Lbio;->r:Ljava/lang/String;

    .line 317
    .line 318
    if-eqz v13, :cond_c

    .line 319
    .line 320
    const-string v15, "/"

    .line 321
    .line 322
    invoke-virtual {v13, v15}, Ljava/lang/String;->indexOf(Ljava/lang/String;)I

    .line 323
    .line 324
    .line 325
    move-result v13

    .line 326
    if-lez v13, :cond_c

    .line 327
    .line 328
    invoke-virtual {v7, v14, v5}, Landroid/content/res/TypedArray;->getResourceId(II)I

    .line 329
    .line 330
    .line 331
    move-result v13

    .line 332
    iput v13, v0, Lbio;->s:I

    .line 333
    .line 334
    iput v6, v0, Lbio;->q:I

    .line 335
    .line 336
    goto :goto_3

    .line 337
    :cond_c
    iput v5, v0, Lbio;->q:I

    .line 338
    .line 339
    goto :goto_3

    .line 340
    :cond_d
    iget v6, v0, Lbio;->q:I

    .line 341
    .line 342
    invoke-virtual {v7, v14, v6}, Landroid/content/res/TypedArray;->getInteger(II)I

    .line 343
    .line 344
    .line 345
    move-result v6

    .line 346
    iput v6, v0, Lbio;->q:I

    .line 347
    .line 348
    goto :goto_3

    .line 349
    :cond_e
    const/16 v6, 0xb

    .line 350
    .line 351
    if-ne v13, v6, :cond_f

    .line 352
    .line 353
    iget v13, v0, Lbio;->g:I

    .line 354
    .line 355
    invoke-virtual {v7, v6, v13}, Landroid/content/res/TypedArray;->getResourceId(II)I

    .line 356
    .line 357
    .line 358
    move-result v6

    .line 359
    iput v6, v0, Lbio;->g:I

    .line 360
    .line 361
    goto :goto_3

    .line 362
    :cond_f
    if-ne v13, v10, :cond_10

    .line 363
    .line 364
    iget v6, v0, Lbio;->h:I

    .line 365
    .line 366
    invoke-virtual {v7, v10, v6}, Landroid/content/res/TypedArray;->getResourceId(II)I

    .line 367
    .line 368
    .line 369
    move-result v6

    .line 370
    iput v6, v0, Lbio;->h:I

    .line 371
    .line 372
    goto :goto_3

    .line 373
    :cond_10
    const/4 v6, 0x6

    .line 374
    if-ne v13, v6, :cond_11

    .line 375
    .line 376
    iget v13, v0, Lbio;->t:I

    .line 377
    .line 378
    invoke-virtual {v7, v6, v13}, Landroid/content/res/TypedArray;->getResourceId(II)I

    .line 379
    .line 380
    .line 381
    move-result v6

    .line 382
    iput v6, v0, Lbio;->t:I

    .line 383
    .line 384
    goto :goto_3

    .line 385
    :cond_11
    const/4 v6, 0x5

    .line 386
    if-ne v13, v6, :cond_12

    .line 387
    .line 388
    iget v13, v0, Lbio;->u:I

    .line 389
    .line 390
    invoke-virtual {v7, v6, v13}, Landroid/content/res/TypedArray;->getResourceId(II)I

    .line 391
    .line 392
    .line 393
    move-result v6

    .line 394
    iput v6, v0, Lbio;->u:I

    .line 395
    .line 396
    goto :goto_3

    .line 397
    :cond_12
    if-ne v13, v9, :cond_13

    .line 398
    .line 399
    iget v6, v0, Lbio;->j:I

    .line 400
    .line 401
    invoke-virtual {v7, v9, v6}, Landroid/content/res/TypedArray;->getResourceId(II)I

    .line 402
    .line 403
    .line 404
    move-result v6

    .line 405
    iput v6, v0, Lbio;->j:I

    .line 406
    .line 407
    goto :goto_3

    .line 408
    :cond_13
    if-ne v13, v8, :cond_14

    .line 409
    .line 410
    iget v6, v0, Lbio;->i:I

    .line 411
    .line 412
    invoke-virtual {v7, v8, v6}, Landroid/content/res/TypedArray;->getInteger(II)I

    .line 413
    .line 414
    .line 415
    move-result v6

    .line 416
    iput v6, v0, Lbio;->i:I

    .line 417
    .line 418
    :cond_14
    :goto_3
    add-int/lit8 v12, v12, 0x1

    .line 419
    .line 420
    const/4 v6, 0x0

    .line 421
    goto/16 :goto_2

    .line 422
    .line 423
    :cond_15
    invoke-virtual {v7}, Landroid/content/res/TypedArray;->recycle()V
    :try_end_2
    .catch Lorg/xmlpull/v1/XmlPullParserException; {:try_start_2 .. :try_end_2} :catch_1
    .catch Ljava/io/IOException; {:try_start_2 .. :try_end_2} :catch_0

    .line 424
    .line 425
    .line 426
    goto/16 :goto_5

    .line 427
    .line 428
    :sswitch_3
    const-string v6, "KeyFrameSet"

    .line 429
    .line 430
    invoke-virtual {v7, v6}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 431
    .line 432
    .line 433
    move-result v6

    .line 434
    if-eqz v6, :cond_16

    .line 435
    .line 436
    :try_start_3
    new-instance v6, Lbhp;

    .line 437
    .line 438
    invoke-direct {v6, v1, v2}, Lbhp;-><init>(Landroid/content/Context;Lorg/xmlpull/v1/XmlPullParser;)V

    .line 439
    .line 440
    .line 441
    iput-object v6, v0, Lbio;->d:Lbhp;
    :try_end_3
    .catch Lorg/xmlpull/v1/XmlPullParserException; {:try_start_3 .. :try_end_3} :catch_1
    .catch Ljava/io/IOException; {:try_start_3 .. :try_end_3} :catch_0

    .line 442
    .line 443
    goto/16 :goto_5

    .line 444
    .line 445
    :sswitch_4
    const-string v6, "ConstraintOverride"

    .line 446
    .line 447
    invoke-virtual {v7, v6}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 448
    .line 449
    .line 450
    move-result v6

    .line 451
    if-eqz v6, :cond_16

    .line 452
    .line 453
    :try_start_4
    sget-object v6, Lbjd;->a:[I

    .line 454
    .line 455
    invoke-static {v2}, Landroid/util/Xml;->asAttributeSet(Lorg/xmlpull/v1/XmlPullParser;)Landroid/util/AttributeSet;

    .line 456
    .line 457
    .line 458
    move-result-object v6

    .line 459
    new-instance v7, Lbiy;

    .line 460
    .line 461
    invoke-direct {v7}, Lbiy;-><init>()V

    .line 462
    .line 463
    .line 464
    sget-object v8, Lbjh;->c:[I

    .line 465
    .line 466
    invoke-virtual {v1, v6, v8}, Landroid/content/Context;->obtainStyledAttributes(Landroid/util/AttributeSet;[I)Landroid/content/res/TypedArray;

    .line 467
    .line 468
    .line 469
    move-result-object v6

    .line 470
    invoke-static {v7, v6}, Lbjd;->p(Lbiy;Landroid/content/res/TypedArray;)V

    .line 471
    .line 472
    .line 473
    invoke-virtual {v6}, Landroid/content/res/TypedArray;->recycle()V

    .line 474
    .line 475
    .line 476
    iput-object v7, v0, Lbio;->e:Lbiy;

    .line 477
    .line 478
    goto :goto_5

    .line 479
    :cond_16
    :goto_4
    new-instance v6, Ljava/lang/StringBuilder;

    .line 480
    .line 481
    invoke-direct {v6}, Ljava/lang/StringBuilder;-><init>()V

    .line 482
    .line 483
    .line 484
    new-instance v9, Ljava/lang/Throwable;

    .line 485
    .line 486
    invoke-direct {v9}, Ljava/lang/Throwable;-><init>()V

    .line 487
    .line 488
    .line 489
    invoke-virtual {v9}, Ljava/lang/Throwable;->getStackTrace()[Ljava/lang/StackTraceElement;

    .line 490
    .line 491
    .line 492
    move-result-object v9

    .line 493
    aget-object v8, v9, v8

    .line 494
    .line 495
    new-instance v9, Ljava/lang/StringBuilder;

    .line 496
    .line 497
    invoke-direct {v9}, Ljava/lang/StringBuilder;-><init>()V

    .line 498
    .line 499
    .line 500
    const-string v10, ".("

    .line 501
    .line 502
    invoke-virtual {v9, v10}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 503
    .line 504
    .line 505
    invoke-virtual {v8}, Ljava/lang/StackTraceElement;->getFileName()Ljava/lang/String;

    .line 506
    .line 507
    .line 508
    move-result-object v10

    .line 509
    invoke-virtual {v9, v10}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 510
    .line 511
    .line 512
    const/16 v10, 0x3a

    .line 513
    .line 514
    invoke-virtual {v9, v10}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 515
    .line 516
    .line 517
    invoke-virtual {v8}, Ljava/lang/StackTraceElement;->getLineNumber()I

    .line 518
    .line 519
    .line 520
    move-result v10

    .line 521
    invoke-virtual {v9, v10}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 522
    .line 523
    .line 524
    const-string v10, ") "

    .line 525
    .line 526
    invoke-virtual {v9, v10}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 527
    .line 528
    .line 529
    invoke-virtual {v8}, Ljava/lang/StackTraceElement;->getMethodName()Ljava/lang/String;

    .line 530
    .line 531
    .line 532
    move-result-object v8

    .line 533
    invoke-virtual {v9, v8}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 534
    .line 535
    .line 536
    const-string v8, "()"

    .line 537
    .line 538
    invoke-virtual {v9, v8}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 539
    .line 540
    .line 541
    invoke-virtual {v9}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 542
    .line 543
    .line 544
    move-result-object v8

    .line 545
    invoke-virtual {v6, v8}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 546
    .line 547
    .line 548
    const-string v8, " unknown tag "

    .line 549
    .line 550
    invoke-virtual {v6, v8}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 551
    .line 552
    .line 553
    invoke-virtual {v6, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 554
    .line 555
    .line 556
    invoke-virtual {v6}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 557
    .line 558
    .line 559
    move-result-object v6

    .line 560
    invoke-static {v4, v6}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 561
    .line 562
    .line 563
    new-instance v6, Ljava/lang/StringBuilder;

    .line 564
    .line 565
    invoke-direct {v6}, Ljava/lang/StringBuilder;-><init>()V

    .line 566
    .line 567
    .line 568
    const-string v7, ".xml:"

    .line 569
    .line 570
    invoke-virtual {v6, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 571
    .line 572
    .line 573
    invoke-interface {v2}, Lorg/xmlpull/v1/XmlPullParser;->getLineNumber()I

    .line 574
    .line 575
    .line 576
    move-result v7

    .line 577
    invoke-virtual {v6, v7}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 578
    .line 579
    .line 580
    invoke-virtual {v6}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 581
    .line 582
    .line 583
    move-result-object v6

    .line 584
    invoke-static {v4, v6}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 585
    .line 586
    .line 587
    :cond_17
    :goto_5
    invoke-interface {v2}, Lorg/xmlpull/v1/XmlPullParser;->next()I

    .line 588
    .line 589
    .line 590
    move-result v7
    :try_end_4
    .catch Lorg/xmlpull/v1/XmlPullParserException; {:try_start_4 .. :try_end_4} :catch_1
    .catch Ljava/io/IOException; {:try_start_4 .. :try_end_4} :catch_0

    .line 591
    const/4 v6, 0x0

    .line 592
    goto/16 :goto_0

    .line 593
    .line 594
    :catch_0
    move-exception v0

    .line 595
    invoke-static {v4, v3, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 596
    .line 597
    .line 598
    goto :goto_6

    .line 599
    :catch_1
    move-exception v0

    .line 600
    invoke-static {v4, v3, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 601
    .line 602
    .line 603
    :cond_18
    :goto_6
    return-void

    .line 604
    nop

    .line 605
    :sswitch_data_0
    .sparse-switch
        -0x74f4db17 -> :sswitch_4
        -0x49df9cec -> :sswitch_3
        0x3b205fa -> :sswitch_2
        0x15d883d2 -> :sswitch_1
        0x6acd460b -> :sswitch_0
    .end sparse-switch
.end method


# virtual methods
.method final varargs a(Lbip;Lbig;ILbjd;[Landroid/view/View;)V
    .locals 20

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p2

    .line 4
    .line 5
    move/from16 v2, p3

    .line 6
    .line 7
    move-object/from16 v3, p4

    .line 8
    .line 9
    move-object/from16 v4, p5

    .line 10
    .line 11
    iget-boolean v5, v0, Lbio;->k:Z

    .line 12
    .line 13
    if-nez v5, :cond_e

    .line 14
    .line 15
    iget v5, v0, Lbio;->c:I

    .line 16
    .line 17
    const/4 v6, 0x2

    .line 18
    const/4 v7, 0x0

    .line 19
    const/4 v8, -0x1

    .line 20
    const/4 v9, 0x0

    .line 21
    const/4 v10, 0x1

    .line 22
    if-ne v5, v6, :cond_1

    .line 23
    .line 24
    aget-object v2, v4, v9

    .line 25
    .line 26
    new-instance v13, Lbhy;

    .line 27
    .line 28
    invoke-direct {v13, v2}, Lbhy;-><init>(Landroid/view/View;)V

    .line 29
    .line 30
    .line 31
    iget-object v3, v13, Lbhy;->e:Lbih;

    .line 32
    .line 33
    const/4 v4, 0x0

    .line 34
    iput v4, v3, Lbih;->d:F

    .line 35
    .line 36
    iput v4, v3, Lbih;->e:F

    .line 37
    .line 38
    iput-boolean v10, v13, Lbhy;->B:Z

    .line 39
    .line 40
    invoke-virtual {v2}, Landroid/view/View;->getX()F

    .line 41
    .line 42
    .line 43
    move-result v4

    .line 44
    invoke-virtual {v2}, Landroid/view/View;->getY()F

    .line 45
    .line 46
    .line 47
    move-result v5

    .line 48
    invoke-virtual {v2}, Landroid/view/View;->getWidth()I

    .line 49
    .line 50
    .line 51
    move-result v9

    .line 52
    int-to-float v9, v9

    .line 53
    invoke-virtual {v2}, Landroid/view/View;->getHeight()I

    .line 54
    .line 55
    .line 56
    move-result v10

    .line 57
    int-to-float v10, v10

    .line 58
    invoke-virtual {v3, v4, v5, v9, v10}, Lbih;->c(FFFF)V

    .line 59
    .line 60
    .line 61
    iget-object v3, v13, Lbhy;->f:Lbih;

    .line 62
    .line 63
    invoke-virtual {v2}, Landroid/view/View;->getX()F

    .line 64
    .line 65
    .line 66
    move-result v4

    .line 67
    invoke-virtual {v2}, Landroid/view/View;->getY()F

    .line 68
    .line 69
    .line 70
    move-result v5

    .line 71
    invoke-virtual {v2}, Landroid/view/View;->getWidth()I

    .line 72
    .line 73
    .line 74
    move-result v9

    .line 75
    int-to-float v9, v9

    .line 76
    invoke-virtual {v2}, Landroid/view/View;->getHeight()I

    .line 77
    .line 78
    .line 79
    move-result v10

    .line 80
    int-to-float v10, v10

    .line 81
    invoke-virtual {v3, v4, v5, v9, v10}, Lbih;->c(FFFF)V

    .line 82
    .line 83
    .line 84
    iget-object v3, v13, Lbhy;->g:Lbhx;

    .line 85
    .line 86
    invoke-virtual {v3, v2}, Lbhx;->b(Landroid/view/View;)V

    .line 87
    .line 88
    .line 89
    iget-object v3, v13, Lbhy;->h:Lbhx;

    .line 90
    .line 91
    invoke-virtual {v3, v2}, Lbhx;->b(Landroid/view/View;)V

    .line 92
    .line 93
    .line 94
    iget-object v2, v0, Lbio;->d:Lbhp;

    .line 95
    .line 96
    iget-object v2, v2, Lbhp;->b:Ljava/util/HashMap;

    .line 97
    .line 98
    invoke-static {v8}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 99
    .line 100
    .line 101
    move-result-object v3

    .line 102
    invoke-virtual {v2, v3}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 103
    .line 104
    .line 105
    move-result-object v2

    .line 106
    check-cast v2, Ljava/util/ArrayList;

    .line 107
    .line 108
    if-eqz v2, :cond_0

    .line 109
    .line 110
    invoke-virtual {v13, v2}, Lbhy;->e(Ljava/util/ArrayList;)V

    .line 111
    .line 112
    .line 113
    :cond_0
    invoke-virtual {v1}, Lbig;->getWidth()I

    .line 114
    .line 115
    .line 116
    move-result v2

    .line 117
    invoke-virtual {v1}, Lbig;->getHeight()I

    .line 118
    .line 119
    .line 120
    move-result v3

    .line 121
    invoke-static {}, Ljava/lang/System;->nanoTime()J

    .line 122
    .line 123
    .line 124
    move-result-wide v4

    .line 125
    invoke-virtual {v13, v2, v3, v4, v5}, Lbhy;->i(IIJ)V

    .line 126
    .line 127
    .line 128
    new-instance v11, Lbin;

    .line 129
    .line 130
    iget v14, v0, Lbio;->m:I

    .line 131
    .line 132
    iget v15, v0, Lbio;->n:I

    .line 133
    .line 134
    iget v2, v0, Lbio;->b:I

    .line 135
    .line 136
    invoke-virtual {v1}, Lbig;->getContext()Landroid/content/Context;

    .line 137
    .line 138
    .line 139
    move-result-object v1

    .line 140
    iget v3, v0, Lbio;->q:I

    .line 141
    .line 142
    packed-switch v3, :pswitch_data_0

    .line 143
    .line 144
    .line 145
    goto :goto_0

    .line 146
    :pswitch_0
    new-instance v7, Landroid/view/animation/AnticipateInterpolator;

    .line 147
    .line 148
    invoke-direct {v7}, Landroid/view/animation/AnticipateInterpolator;-><init>()V

    .line 149
    .line 150
    .line 151
    goto :goto_0

    .line 152
    :pswitch_1
    new-instance v7, Landroid/view/animation/OvershootInterpolator;

    .line 153
    .line 154
    invoke-direct {v7}, Landroid/view/animation/OvershootInterpolator;-><init>()V

    .line 155
    .line 156
    .line 157
    goto :goto_0

    .line 158
    :pswitch_2
    new-instance v7, Landroid/view/animation/BounceInterpolator;

    .line 159
    .line 160
    invoke-direct {v7}, Landroid/view/animation/BounceInterpolator;-><init>()V

    .line 161
    .line 162
    .line 163
    goto :goto_0

    .line 164
    :pswitch_3
    new-instance v7, Landroid/view/animation/DecelerateInterpolator;

    .line 165
    .line 166
    invoke-direct {v7}, Landroid/view/animation/DecelerateInterpolator;-><init>()V

    .line 167
    .line 168
    .line 169
    goto :goto_0

    .line 170
    :pswitch_4
    new-instance v7, Landroid/view/animation/AccelerateInterpolator;

    .line 171
    .line 172
    invoke-direct {v7}, Landroid/view/animation/AccelerateInterpolator;-><init>()V

    .line 173
    .line 174
    .line 175
    goto :goto_0

    .line 176
    :pswitch_5
    new-instance v7, Landroid/view/animation/AccelerateDecelerateInterpolator;

    .line 177
    .line 178
    invoke-direct {v7}, Landroid/view/animation/AccelerateDecelerateInterpolator;-><init>()V

    .line 179
    .line 180
    .line 181
    goto :goto_0

    .line 182
    :pswitch_6
    iget-object v1, v0, Lbio;->r:Ljava/lang/String;

    .line 183
    .line 184
    invoke-static {v1}, Lbed;->c(Ljava/lang/String;)Lbed;

    .line 185
    .line 186
    .line 187
    move-result-object v1

    .line 188
    new-instance v7, Lbii;

    .line 189
    .line 190
    invoke-direct {v7, v1, v6}, Lbii;-><init>(Lbed;I)V

    .line 191
    .line 192
    .line 193
    goto :goto_0

    .line 194
    :pswitch_7
    iget v3, v0, Lbio;->s:I

    .line 195
    .line 196
    invoke-static {v1, v3}, Landroid/view/animation/AnimationUtils;->loadInterpolator(Landroid/content/Context;I)Landroid/view/animation/Interpolator;

    .line 197
    .line 198
    .line 199
    move-result-object v7

    .line 200
    :goto_0
    :pswitch_8
    move-object/from16 v17, v7

    .line 201
    .line 202
    iget v1, v0, Lbio;->g:I

    .line 203
    .line 204
    iget v0, v0, Lbio;->h:I

    .line 205
    .line 206
    move-object/from16 v12, p1

    .line 207
    .line 208
    move/from16 v19, v0

    .line 209
    .line 210
    move/from16 v18, v1

    .line 211
    .line 212
    move/from16 v16, v2

    .line 213
    .line 214
    invoke-direct/range {v11 .. v19}, Lbin;-><init>(Lbip;Lbhy;IIILandroid/view/animation/Interpolator;II)V

    .line 215
    .line 216
    .line 217
    return-void

    .line 218
    :cond_1
    if-ne v5, v10, :cond_5

    .line 219
    .line 220
    iget-object v5, v1, Lbig;->b:Lbil;

    .line 221
    .line 222
    if-eqz v5, :cond_2

    .line 223
    .line 224
    iget-object v5, v5, Lbil;->e:Landroid/util/SparseArray;

    .line 225
    .line 226
    invoke-virtual {v5}, Landroid/util/SparseArray;->size()I

    .line 227
    .line 228
    .line 229
    move-result v6

    .line 230
    new-array v7, v6, [I

    .line 231
    .line 232
    move v10, v9

    .line 233
    :goto_1
    if-ge v10, v6, :cond_2

    .line 234
    .line 235
    invoke-virtual {v5, v10}, Landroid/util/SparseArray;->keyAt(I)I

    .line 236
    .line 237
    .line 238
    move-result v11

    .line 239
    aput v11, v7, v10

    .line 240
    .line 241
    add-int/lit8 v10, v10, 0x1

    .line 242
    .line 243
    goto :goto_1

    .line 244
    :cond_2
    move v5, v9

    .line 245
    :goto_2
    array-length v6, v7

    .line 246
    if-ge v5, v6, :cond_5

    .line 247
    .line 248
    aget v6, v7, v5

    .line 249
    .line 250
    if-eq v6, v2, :cond_4

    .line 251
    .line 252
    invoke-virtual {v1, v6}, Lbig;->c(I)Lbjd;

    .line 253
    .line 254
    .line 255
    move-result-object v6

    .line 256
    array-length v10, v4

    .line 257
    move v11, v9

    .line 258
    :goto_3
    if-ge v11, v10, :cond_4

    .line 259
    .line 260
    aget-object v12, v4, v11

    .line 261
    .line 262
    invoke-virtual {v12}, Landroid/view/View;->getId()I

    .line 263
    .line 264
    .line 265
    move-result v12

    .line 266
    invoke-virtual {v6, v12}, Lbjd;->e(I)Lbiy;

    .line 267
    .line 268
    .line 269
    move-result-object v12

    .line 270
    iget-object v13, v0, Lbio;->e:Lbiy;

    .line 271
    .line 272
    if-eqz v13, :cond_3

    .line 273
    .line 274
    invoke-virtual {v13, v12}, Lbiy;->b(Lbiy;)V

    .line 275
    .line 276
    .line 277
    iget-object v12, v12, Lbiy;->g:Ljava/util/HashMap;

    .line 278
    .line 279
    iget-object v13, v0, Lbio;->e:Lbiy;

    .line 280
    .line 281
    iget-object v13, v13, Lbiy;->g:Ljava/util/HashMap;

    .line 282
    .line 283
    invoke-virtual {v12, v13}, Ljava/util/HashMap;->putAll(Ljava/util/Map;)V

    .line 284
    .line 285
    .line 286
    :cond_3
    add-int/lit8 v11, v11, 0x1

    .line 287
    .line 288
    goto :goto_3

    .line 289
    :cond_4
    add-int/lit8 v5, v5, 0x1

    .line 290
    .line 291
    goto :goto_2

    .line 292
    :cond_5
    new-instance v5, Lbjd;

    .line 293
    .line 294
    invoke-direct {v5}, Lbjd;-><init>()V

    .line 295
    .line 296
    .line 297
    iget-object v6, v5, Lbjd;->g:Ljava/util/HashMap;

    .line 298
    .line 299
    invoke-virtual {v6}, Ljava/util/HashMap;->clear()V

    .line 300
    .line 301
    .line 302
    iget-object v7, v3, Lbjd;->g:Ljava/util/HashMap;

    .line 303
    .line 304
    invoke-virtual {v7}, Ljava/util/HashMap;->keySet()Ljava/util/Set;

    .line 305
    .line 306
    .line 307
    move-result-object v10

    .line 308
    invoke-interface {v10}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 309
    .line 310
    .line 311
    move-result-object v10

    .line 312
    :goto_4
    invoke-interface {v10}, Ljava/util/Iterator;->hasNext()Z

    .line 313
    .line 314
    .line 315
    move-result v11

    .line 316
    if-eqz v11, :cond_7

    .line 317
    .line 318
    invoke-interface {v10}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 319
    .line 320
    .line 321
    move-result-object v11

    .line 322
    check-cast v11, Ljava/lang/Integer;

    .line 323
    .line 324
    invoke-virtual {v7, v11}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 325
    .line 326
    .line 327
    move-result-object v12

    .line 328
    check-cast v12, Lbiy;

    .line 329
    .line 330
    if-eqz v12, :cond_6

    .line 331
    .line 332
    invoke-virtual {v12}, Lbiy;->a()Lbiy;

    .line 333
    .line 334
    .line 335
    move-result-object v12

    .line 336
    invoke-virtual {v6, v11, v12}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 337
    .line 338
    .line 339
    :cond_6
    goto :goto_4

    .line 340
    :cond_7
    array-length v6, v4

    .line 341
    move v7, v9

    .line 342
    :goto_5
    if-ge v7, v6, :cond_9

    .line 343
    .line 344
    aget-object v10, v4, v7

    .line 345
    .line 346
    invoke-virtual {v10}, Landroid/view/View;->getId()I

    .line 347
    .line 348
    .line 349
    move-result v10

    .line 350
    invoke-virtual {v5, v10}, Lbjd;->e(I)Lbiy;

    .line 351
    .line 352
    .line 353
    move-result-object v10

    .line 354
    iget-object v11, v0, Lbio;->e:Lbiy;

    .line 355
    .line 356
    if-eqz v11, :cond_8

    .line 357
    .line 358
    invoke-virtual {v11, v10}, Lbiy;->b(Lbiy;)V

    .line 359
    .line 360
    .line 361
    iget-object v10, v10, Lbiy;->g:Ljava/util/HashMap;

    .line 362
    .line 363
    iget-object v11, v0, Lbio;->e:Lbiy;

    .line 364
    .line 365
    iget-object v11, v11, Lbiy;->g:Ljava/util/HashMap;

    .line 366
    .line 367
    invoke-virtual {v10, v11}, Ljava/util/HashMap;->putAll(Ljava/util/Map;)V

    .line 368
    .line 369
    .line 370
    :cond_8
    add-int/lit8 v7, v7, 0x1

    .line 371
    .line 372
    goto :goto_5

    .line 373
    :cond_9
    invoke-virtual {v1, v2, v5}, Lbig;->x(ILbjd;)V

    .line 374
    .line 375
    .line 376
    const v5, 0x7f0b2a23

    .line 377
    .line 378
    .line 379
    invoke-virtual {v1, v5, v3}, Lbig;->x(ILbjd;)V

    .line 380
    .line 381
    .line 382
    invoke-virtual {v1, v5}, Lbig;->A(I)V

    .line 383
    .line 384
    .line 385
    new-instance v3, Lbik;

    .line 386
    .line 387
    iget-object v5, v1, Lbig;->b:Lbil;

    .line 388
    .line 389
    invoke-direct {v3, v5, v2}, Lbik;-><init>(Lbil;I)V

    .line 390
    .line 391
    .line 392
    move v2, v9

    .line 393
    :goto_6
    if-ge v2, v6, :cond_d

    .line 394
    .line 395
    aget-object v5, v4, v2

    .line 396
    .line 397
    iget v7, v0, Lbio;->m:I

    .line 398
    .line 399
    if-eq v7, v8, :cond_a

    .line 400
    .line 401
    const/16 v10, 0x8

    .line 402
    .line 403
    invoke-static {v7, v10}, Ljava/lang/Math;->max(II)I

    .line 404
    .line 405
    .line 406
    move-result v7

    .line 407
    iput v7, v3, Lbik;->g:I

    .line 408
    .line 409
    :cond_a
    iget v7, v0, Lbio;->l:I

    .line 410
    .line 411
    iput v7, v3, Lbik;->o:I

    .line 412
    .line 413
    iget v7, v0, Lbio;->q:I

    .line 414
    .line 415
    iget-object v10, v0, Lbio;->r:Ljava/lang/String;

    .line 416
    .line 417
    iget v11, v0, Lbio;->s:I

    .line 418
    .line 419
    iput v7, v3, Lbik;->d:I

    .line 420
    .line 421
    iput-object v10, v3, Lbik;->e:Ljava/lang/String;

    .line 422
    .line 423
    iput v11, v3, Lbik;->f:I

    .line 424
    .line 425
    invoke-virtual {v5}, Landroid/view/View;->getId()I

    .line 426
    .line 427
    .line 428
    move-result v5

    .line 429
    iget-object v7, v0, Lbio;->d:Lbhp;

    .line 430
    .line 431
    if-eqz v7, :cond_c

    .line 432
    .line 433
    iget-object v7, v7, Lbhp;->b:Ljava/util/HashMap;

    .line 434
    .line 435
    invoke-static {v8}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 436
    .line 437
    .line 438
    move-result-object v10

    .line 439
    invoke-virtual {v7, v10}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 440
    .line 441
    .line 442
    move-result-object v7

    .line 443
    check-cast v7, Ljava/util/ArrayList;

    .line 444
    .line 445
    new-instance v10, Lbhp;

    .line 446
    .line 447
    invoke-direct {v10}, Lbhp;-><init>()V

    .line 448
    .line 449
    .line 450
    invoke-interface {v7}, Ljava/util/List;->size()I

    .line 451
    .line 452
    .line 453
    move-result v11

    .line 454
    move v12, v9

    .line 455
    :goto_7
    if-ge v12, v11, :cond_b

    .line 456
    .line 457
    invoke-interface {v7, v12}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 458
    .line 459
    .line 460
    move-result-object v13

    .line 461
    check-cast v13, Lbhk;

    .line 462
    .line 463
    invoke-virtual {v13}, Lbhk;->a()Lbhk;

    .line 464
    .line 465
    .line 466
    move-result-object v13

    .line 467
    iput v5, v13, Lbhk;->b:I

    .line 468
    .line 469
    invoke-virtual {v10, v13}, Lbhp;->b(Lbhk;)V

    .line 470
    .line 471
    .line 472
    add-int/lit8 v12, v12, 0x1

    .line 473
    .line 474
    goto :goto_7

    .line 475
    :cond_b
    iget-object v5, v3, Lbik;->j:Ljava/util/ArrayList;

    .line 476
    .line 477
    invoke-virtual {v5, v10}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 478
    .line 479
    .line 480
    :cond_c
    add-int/lit8 v2, v2, 0x1

    .line 481
    .line 482
    goto :goto_6

    .line 483
    :cond_d
    invoke-virtual {v1, v3}, Lbig;->r(Lbik;)V

    .line 484
    .line 485
    .line 486
    new-instance v2, Laqg;

    .line 487
    .line 488
    const/16 v3, 0x11

    .line 489
    .line 490
    invoke-direct {v2, v0, v4, v3}, Laqg;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 491
    .line 492
    .line 493
    const/high16 v0, 0x3f800000    # 1.0f

    .line 494
    .line 495
    invoke-virtual {v1, v0}, Lbig;->i(F)V

    .line 496
    .line 497
    .line 498
    iput-object v2, v1, Lbig;->J:Ljava/lang/Runnable;

    .line 499
    .line 500
    :cond_e
    return-void

    .line 501
    :pswitch_data_0
    .packed-switch -0x2
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_8
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method

.method final b(Landroid/view/View;)Z
    .locals 4

    .line 1
    iget v0, p0, Lbio;->t:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/4 v2, 0x1

    .line 5
    const/4 v3, -0x1

    .line 6
    if-eq v0, v3, :cond_0

    .line 7
    .line 8
    invoke-virtual {p1, v0}, Landroid/view/View;->getTag(I)Ljava/lang/Object;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    if-eqz v0, :cond_1

    .line 13
    .line 14
    :cond_0
    move v0, v2

    .line 15
    goto :goto_0

    .line 16
    :cond_1
    move v0, v1

    .line 17
    :goto_0
    iget p0, p0, Lbio;->u:I

    .line 18
    .line 19
    if-eq p0, v3, :cond_2

    .line 20
    .line 21
    invoke-virtual {p1, p0}, Landroid/view/View;->getTag(I)Ljava/lang/Object;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    if-nez p0, :cond_3

    .line 26
    .line 27
    :cond_2
    move p0, v2

    .line 28
    goto :goto_1

    .line 29
    :cond_3
    move p0, v1

    .line 30
    :goto_1
    if-eqz v0, :cond_4

    .line 31
    .line 32
    if-eqz p0, :cond_4

    .line 33
    .line 34
    move v1, v2

    .line 35
    :cond_4
    return v1
.end method

.method final c(Landroid/view/View;)Z
    .locals 4

    .line 1
    const/4 v0, 0x0

    .line 2
    if-eqz p1, :cond_2

    .line 3
    .line 4
    iget v1, p0, Lbio;->o:I

    .line 5
    .line 6
    const/4 v2, -0x1

    .line 7
    if-ne v1, v2, :cond_0

    .line 8
    .line 9
    iget-object v1, p0, Lbio;->p:Ljava/lang/String;

    .line 10
    .line 11
    if-eqz v1, :cond_2

    .line 12
    .line 13
    :cond_0
    invoke-virtual {p0, p1}, Lbio;->b(Landroid/view/View;)Z

    .line 14
    .line 15
    .line 16
    move-result v1

    .line 17
    if-eqz v1, :cond_2

    .line 18
    .line 19
    invoke-virtual {p1}, Landroid/view/View;->getId()I

    .line 20
    .line 21
    .line 22
    move-result v1

    .line 23
    iget v2, p0, Lbio;->o:I

    .line 24
    .line 25
    const/4 v3, 0x1

    .line 26
    if-eq v1, v2, :cond_1

    .line 27
    .line 28
    iget-object v1, p0, Lbio;->p:Ljava/lang/String;

    .line 29
    .line 30
    if-eqz v1, :cond_2

    .line 31
    .line 32
    invoke-virtual {p1}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 33
    .line 34
    .line 35
    move-result-object v1

    .line 36
    instance-of v1, v1, Lbit;

    .line 37
    .line 38
    if-eqz v1, :cond_2

    .line 39
    .line 40
    invoke-virtual {p1}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 41
    .line 42
    .line 43
    move-result-object p1

    .line 44
    check-cast p1, Lbit;

    .line 45
    .line 46
    iget-object p1, p1, Lbit;->ac:Ljava/lang/String;

    .line 47
    .line 48
    if-eqz p1, :cond_2

    .line 49
    .line 50
    iget-object p0, p0, Lbio;->p:Ljava/lang/String;

    .line 51
    .line 52
    invoke-virtual {p1, p0}, Ljava/lang/String;->matches(Ljava/lang/String;)Z

    .line 53
    .line 54
    .line 55
    move-result p0

    .line 56
    if-eqz p0, :cond_2

    .line 57
    .line 58
    :cond_1
    move v0, v3

    .line 59
    :cond_2
    return v0
.end method

.method public final toString()Ljava/lang/String;
    .locals 2

    .line 1
    new-instance v0, Ljava/lang/StringBuilder;

    .line 2
    .line 3
    const-string v1, "ViewTransition("

    .line 4
    .line 5
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    iget-object v1, p0, Lbio;->f:Landroid/content/Context;

    .line 9
    .line 10
    iget p0, p0, Lbio;->a:I

    .line 11
    .line 12
    invoke-static {v1, p0}, Lbhi;->c(Landroid/content/Context;I)Ljava/lang/String;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 17
    .line 18
    .line 19
    const/16 p0, 0x29

    .line 20
    .line 21
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 22
    .line 23
    .line 24
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    return-object p0
.end method
