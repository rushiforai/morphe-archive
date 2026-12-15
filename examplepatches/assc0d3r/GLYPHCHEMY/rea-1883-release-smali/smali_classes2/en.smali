.class public final Len;
.super Landroid/view/MenuInflater;
.source "PG"


# static fields
.field static final a:[Ljava/lang/Class;

.field static final b:[Ljava/lang/Class;


# instance fields
.field final c:[Ljava/lang/Object;

.field final d:[Ljava/lang/Object;

.field final e:Landroid/content/Context;

.field public f:Ljava/lang/Object;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    const/4 v0, 0x1

    .line 2
    new-array v0, v0, [Ljava/lang/Class;

    .line 3
    .line 4
    const-class v1, Landroid/content/Context;

    .line 5
    .line 6
    const/4 v2, 0x0

    .line 7
    aput-object v1, v0, v2

    .line 8
    .line 9
    sput-object v0, Len;->a:[Ljava/lang/Class;

    .line 10
    .line 11
    sput-object v0, Len;->b:[Ljava/lang/Class;

    .line 12
    .line 13
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;)V
    .locals 2

    .line 1
    invoke-direct {p0, p1}, Landroid/view/MenuInflater;-><init>(Landroid/content/Context;)V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Len;->e:Landroid/content/Context;

    .line 5
    .line 6
    const/4 v0, 0x1

    .line 7
    new-array v0, v0, [Ljava/lang/Object;

    .line 8
    .line 9
    const/4 v1, 0x0

    .line 10
    aput-object p1, v0, v1

    .line 11
    .line 12
    iput-object v0, p0, Len;->c:[Ljava/lang/Object;

    .line 13
    .line 14
    iput-object v0, p0, Len;->d:[Ljava/lang/Object;

    .line 15
    .line 16
    return-void
.end method

.method private final b(Lorg/xmlpull/v1/XmlPullParser;Landroid/util/AttributeSet;Landroid/view/Menu;)V
    .locals 16

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p2

    .line 4
    .line 5
    new-instance v2, Lem;

    .line 6
    .line 7
    move-object/from16 v3, p3

    .line 8
    .line 9
    invoke-direct {v2, v0, v3}, Lem;-><init>(Len;Landroid/view/Menu;)V

    .line 10
    .line 11
    .line 12
    invoke-interface/range {p1 .. p1}, Lorg/xmlpull/v1/XmlPullParser;->getEventType()I

    .line 13
    .line 14
    .line 15
    move-result v3

    .line 16
    :goto_0
    const-string v4, "menu"

    .line 17
    .line 18
    const/4 v5, 0x2

    .line 19
    const/4 v6, 0x1

    .line 20
    if-ne v3, v5, :cond_1

    .line 21
    .line 22
    invoke-interface/range {p1 .. p1}, Lorg/xmlpull/v1/XmlPullParser;->getName()Ljava/lang/String;

    .line 23
    .line 24
    .line 25
    move-result-object v3

    .line 26
    invoke-virtual {v3, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 27
    .line 28
    .line 29
    move-result v7

    .line 30
    if-eqz v7, :cond_0

    .line 31
    .line 32
    invoke-interface/range {p1 .. p1}, Lorg/xmlpull/v1/XmlPullParser;->next()I

    .line 33
    .line 34
    .line 35
    move-result v3

    .line 36
    goto :goto_1

    .line 37
    :cond_0
    invoke-static {v3}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 38
    .line 39
    .line 40
    move-result-object v0

    .line 41
    new-instance v1, Ljava/lang/RuntimeException;

    .line 42
    .line 43
    const-string v2, "Expecting menu, got "

    .line 44
    .line 45
    invoke-virtual {v2, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 46
    .line 47
    .line 48
    move-result-object v0

    .line 49
    invoke-direct {v1, v0}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;)V

    .line 50
    .line 51
    .line 52
    throw v1

    .line 53
    :cond_1
    invoke-interface/range {p1 .. p1}, Lorg/xmlpull/v1/XmlPullParser;->next()I

    .line 54
    .line 55
    .line 56
    move-result v3

    .line 57
    if-ne v3, v6, :cond_14

    .line 58
    .line 59
    :goto_1
    const/4 v7, 0x0

    .line 60
    const/4 v8, 0x0

    .line 61
    move-object v11, v7

    .line 62
    move v9, v8

    .line 63
    move v10, v9

    .line 64
    :goto_2
    if-nez v9, :cond_13

    .line 65
    .line 66
    if-eq v3, v6, :cond_12

    .line 67
    .line 68
    const-string v12, "item"

    .line 69
    .line 70
    const-string v13, "group"

    .line 71
    .line 72
    const/4 v14, 0x3

    .line 73
    if-eq v3, v5, :cond_8

    .line 74
    .line 75
    if-ne v3, v14, :cond_7

    .line 76
    .line 77
    invoke-interface/range {p1 .. p1}, Lorg/xmlpull/v1/XmlPullParser;->getName()Ljava/lang/String;

    .line 78
    .line 79
    .line 80
    move-result-object v3

    .line 81
    if-eqz v10, :cond_3

    .line 82
    .line 83
    invoke-virtual {v3, v11}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 84
    .line 85
    .line 86
    move-result v10

    .line 87
    if-eqz v10, :cond_2

    .line 88
    .line 89
    move-object/from16 v5, p1

    .line 90
    .line 91
    move-object v11, v7

    .line 92
    goto/16 :goto_a

    .line 93
    .line 94
    :cond_2
    move v10, v6

    .line 95
    goto :goto_3

    .line 96
    :cond_3
    move v10, v8

    .line 97
    :goto_3
    invoke-virtual {v3, v13}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 98
    .line 99
    .line 100
    move-result v13

    .line 101
    if-eqz v13, :cond_4

    .line 102
    .line 103
    invoke-virtual {v2}, Lem;->c()V

    .line 104
    .line 105
    .line 106
    goto :goto_4

    .line 107
    :cond_4
    invoke-virtual {v3, v12}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 108
    .line 109
    .line 110
    move-result v12

    .line 111
    if-eqz v12, :cond_6

    .line 112
    .line 113
    iget-boolean v3, v2, Lem;->h:Z

    .line 114
    .line 115
    if-nez v3, :cond_7

    .line 116
    .line 117
    iget-object v3, v2, Lem;->F:Lbon;

    .line 118
    .line 119
    if-eqz v3, :cond_5

    .line 120
    .line 121
    invoke-virtual {v3}, Lbon;->c()Z

    .line 122
    .line 123
    .line 124
    move-result v3

    .line 125
    if-eqz v3, :cond_5

    .line 126
    .line 127
    invoke-virtual {v2}, Lem;->a()Landroid/view/SubMenu;

    .line 128
    .line 129
    .line 130
    goto :goto_4

    .line 131
    :cond_5
    iput-boolean v6, v2, Lem;->h:Z

    .line 132
    .line 133
    iget-object v3, v2, Lem;->a:Landroid/view/Menu;

    .line 134
    .line 135
    iget v12, v2, Lem;->b:I

    .line 136
    .line 137
    iget v13, v2, Lem;->i:I

    .line 138
    .line 139
    iget v14, v2, Lem;->j:I

    .line 140
    .line 141
    iget-object v15, v2, Lem;->k:Ljava/lang/CharSequence;

    .line 142
    .line 143
    invoke-interface {v3, v12, v13, v14, v15}, Landroid/view/Menu;->add(IIILjava/lang/CharSequence;)Landroid/view/MenuItem;

    .line 144
    .line 145
    .line 146
    move-result-object v3

    .line 147
    invoke-virtual {v2, v3}, Lem;->d(Landroid/view/MenuItem;)V

    .line 148
    .line 149
    .line 150
    goto :goto_4

    .line 151
    :cond_6
    invoke-virtual {v3, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 152
    .line 153
    .line 154
    move-result v3

    .line 155
    if-eqz v3, :cond_7

    .line 156
    .line 157
    move-object/from16 v5, p1

    .line 158
    .line 159
    move v9, v6

    .line 160
    goto/16 :goto_c

    .line 161
    .line 162
    :cond_7
    :goto_4
    move-object/from16 v5, p1

    .line 163
    .line 164
    goto/16 :goto_c

    .line 165
    .line 166
    :cond_8
    if-eqz v10, :cond_9

    .line 167
    .line 168
    move-object/from16 v5, p1

    .line 169
    .line 170
    goto/16 :goto_b

    .line 171
    .line 172
    :cond_9
    invoke-interface/range {p1 .. p1}, Lorg/xmlpull/v1/XmlPullParser;->getName()Ljava/lang/String;

    .line 173
    .line 174
    .line 175
    move-result-object v3

    .line 176
    invoke-virtual {v3, v13}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 177
    .line 178
    .line 179
    move-result v10

    .line 180
    const/4 v13, 0x5

    .line 181
    const/4 v15, 0x4

    .line 182
    if-eqz v10, :cond_a

    .line 183
    .line 184
    iget-object v3, v2, Lem;->E:Len;

    .line 185
    .line 186
    iget-object v3, v3, Len;->e:Landroid/content/Context;

    .line 187
    .line 188
    sget-object v10, Ldo;->p:[I

    .line 189
    .line 190
    invoke-virtual {v3, v1, v10}, Landroid/content/Context;->obtainStyledAttributes(Landroid/util/AttributeSet;[I)Landroid/content/res/TypedArray;

    .line 191
    .line 192
    .line 193
    move-result-object v3

    .line 194
    invoke-virtual {v3, v6, v8}, Landroid/content/res/TypedArray;->getResourceId(II)I

    .line 195
    .line 196
    .line 197
    move-result v10

    .line 198
    iput v10, v2, Lem;->b:I

    .line 199
    .line 200
    invoke-virtual {v3, v14, v8}, Landroid/content/res/TypedArray;->getInt(II)I

    .line 201
    .line 202
    .line 203
    move-result v10

    .line 204
    iput v10, v2, Lem;->c:I

    .line 205
    .line 206
    invoke-virtual {v3, v15, v8}, Landroid/content/res/TypedArray;->getInt(II)I

    .line 207
    .line 208
    .line 209
    move-result v10

    .line 210
    iput v10, v2, Lem;->d:I

    .line 211
    .line 212
    invoke-virtual {v3, v13, v8}, Landroid/content/res/TypedArray;->getInt(II)I

    .line 213
    .line 214
    .line 215
    move-result v10

    .line 216
    iput v10, v2, Lem;->e:I

    .line 217
    .line 218
    invoke-virtual {v3, v5, v6}, Landroid/content/res/TypedArray;->getBoolean(IZ)Z

    .line 219
    .line 220
    .line 221
    move-result v10

    .line 222
    iput-boolean v10, v2, Lem;->f:Z

    .line 223
    .line 224
    invoke-virtual {v3, v8, v6}, Landroid/content/res/TypedArray;->getBoolean(IZ)Z

    .line 225
    .line 226
    .line 227
    move-result v10

    .line 228
    iput-boolean v10, v2, Lem;->g:Z

    .line 229
    .line 230
    invoke-virtual {v3}, Landroid/content/res/TypedArray;->recycle()V

    .line 231
    .line 232
    .line 233
    goto/16 :goto_9

    .line 234
    .line 235
    :cond_a
    invoke-virtual {v3, v12}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 236
    .line 237
    .line 238
    move-result v10

    .line 239
    if-eqz v10, :cond_10

    .line 240
    .line 241
    iget-object v3, v2, Lem;->E:Len;

    .line 242
    .line 243
    iget-object v10, v3, Len;->e:Landroid/content/Context;

    .line 244
    .line 245
    sget-object v12, Ldo;->q:[I

    .line 246
    .line 247
    invoke-static {v10, v1, v12}, Lyay;->A(Landroid/content/Context;Landroid/util/AttributeSet;[I)Lyay;

    .line 248
    .line 249
    .line 250
    move-result-object v10

    .line 251
    invoke-virtual {v10, v5, v8}, Lyay;->g(II)I

    .line 252
    .line 253
    .line 254
    move-result v12

    .line 255
    iput v12, v2, Lem;->i:I

    .line 256
    .line 257
    iget v12, v2, Lem;->c:I

    .line 258
    .line 259
    invoke-virtual {v10, v13, v12}, Lyay;->d(II)I

    .line 260
    .line 261
    .line 262
    move-result v12

    .line 263
    const/4 v13, 0x6

    .line 264
    iget v5, v2, Lem;->d:I

    .line 265
    .line 266
    invoke-virtual {v10, v13, v5}, Lyay;->d(II)I

    .line 267
    .line 268
    .line 269
    move-result v5

    .line 270
    const/high16 v13, -0x10000

    .line 271
    .line 272
    and-int/2addr v12, v13

    .line 273
    int-to-char v5, v5

    .line 274
    or-int/2addr v12, v5

    .line 275
    iput v12, v2, Lem;->j:I

    .line 276
    .line 277
    const/4 v5, 0x7

    .line 278
    invoke-virtual {v10, v5}, Lyay;->k(I)Ljava/lang/CharSequence;

    .line 279
    .line 280
    .line 281
    move-result-object v5

    .line 282
    iput-object v5, v2, Lem;->k:Ljava/lang/CharSequence;

    .line 283
    .line 284
    const/16 v5, 0x8

    .line 285
    .line 286
    invoke-virtual {v10, v5}, Lyay;->k(I)Ljava/lang/CharSequence;

    .line 287
    .line 288
    .line 289
    move-result-object v5

    .line 290
    iput-object v5, v2, Lem;->l:Ljava/lang/CharSequence;

    .line 291
    .line 292
    invoke-virtual {v10, v8, v8}, Lyay;->g(II)I

    .line 293
    .line 294
    .line 295
    move-result v5

    .line 296
    iput v5, v2, Lem;->m:I

    .line 297
    .line 298
    const/16 v5, 0x9

    .line 299
    .line 300
    invoke-virtual {v10, v5}, Lyay;->l(I)Ljava/lang/String;

    .line 301
    .line 302
    .line 303
    move-result-object v5

    .line 304
    invoke-static {v5}, Lem;->e(Ljava/lang/String;)C

    .line 305
    .line 306
    .line 307
    move-result v5

    .line 308
    iput-char v5, v2, Lem;->n:C

    .line 309
    .line 310
    const/16 v5, 0x10

    .line 311
    .line 312
    const/16 v12, 0x1000

    .line 313
    .line 314
    invoke-virtual {v10, v5, v12}, Lyay;->d(II)I

    .line 315
    .line 316
    .line 317
    move-result v5

    .line 318
    iput v5, v2, Lem;->o:I

    .line 319
    .line 320
    const/16 v5, 0xa

    .line 321
    .line 322
    invoke-virtual {v10, v5}, Lyay;->l(I)Ljava/lang/String;

    .line 323
    .line 324
    .line 325
    move-result-object v5

    .line 326
    invoke-static {v5}, Lem;->e(Ljava/lang/String;)C

    .line 327
    .line 328
    .line 329
    move-result v5

    .line 330
    iput-char v5, v2, Lem;->p:C

    .line 331
    .line 332
    const/16 v5, 0x14

    .line 333
    .line 334
    invoke-virtual {v10, v5, v12}, Lyay;->d(II)I

    .line 335
    .line 336
    .line 337
    move-result v5

    .line 338
    iput v5, v2, Lem;->q:I

    .line 339
    .line 340
    const/16 v5, 0xb

    .line 341
    .line 342
    invoke-virtual {v10, v5}, Lyay;->o(I)Z

    .line 343
    .line 344
    .line 345
    move-result v12

    .line 346
    if-eqz v12, :cond_b

    .line 347
    .line 348
    invoke-virtual {v10, v5, v8}, Lyay;->n(IZ)Z

    .line 349
    .line 350
    .line 351
    move-result v5

    .line 352
    iput v5, v2, Lem;->r:I

    .line 353
    .line 354
    goto :goto_5

    .line 355
    :cond_b
    iget v5, v2, Lem;->e:I

    .line 356
    .line 357
    iput v5, v2, Lem;->r:I

    .line 358
    .line 359
    :goto_5
    invoke-virtual {v10, v14, v8}, Lyay;->n(IZ)Z

    .line 360
    .line 361
    .line 362
    move-result v5

    .line 363
    iput-boolean v5, v2, Lem;->s:Z

    .line 364
    .line 365
    iget-boolean v5, v2, Lem;->f:Z

    .line 366
    .line 367
    invoke-virtual {v10, v15, v5}, Lyay;->n(IZ)Z

    .line 368
    .line 369
    .line 370
    move-result v5

    .line 371
    iput-boolean v5, v2, Lem;->t:Z

    .line 372
    .line 373
    iget-boolean v5, v2, Lem;->g:Z

    .line 374
    .line 375
    invoke-virtual {v10, v6, v5}, Lyay;->n(IZ)Z

    .line 376
    .line 377
    .line 378
    move-result v5

    .line 379
    iput-boolean v5, v2, Lem;->u:Z

    .line 380
    .line 381
    const/16 v5, 0x15

    .line 382
    .line 383
    const/4 v12, -0x1

    .line 384
    invoke-virtual {v10, v5, v12}, Lyay;->d(II)I

    .line 385
    .line 386
    .line 387
    move-result v5

    .line 388
    iput v5, v2, Lem;->v:I

    .line 389
    .line 390
    const/16 v5, 0xc

    .line 391
    .line 392
    invoke-virtual {v10, v5}, Lyay;->l(I)Ljava/lang/String;

    .line 393
    .line 394
    .line 395
    move-result-object v5

    .line 396
    iput-object v5, v2, Lem;->z:Ljava/lang/String;

    .line 397
    .line 398
    const/16 v5, 0xd

    .line 399
    .line 400
    invoke-virtual {v10, v5, v8}, Lyay;->g(II)I

    .line 401
    .line 402
    .line 403
    move-result v5

    .line 404
    iput v5, v2, Lem;->w:I

    .line 405
    .line 406
    const/16 v5, 0xf

    .line 407
    .line 408
    invoke-virtual {v10, v5}, Lyay;->l(I)Ljava/lang/String;

    .line 409
    .line 410
    .line 411
    move-result-object v5

    .line 412
    iput-object v5, v2, Lem;->x:Ljava/lang/String;

    .line 413
    .line 414
    const/16 v5, 0xe

    .line 415
    .line 416
    invoke-virtual {v10, v5}, Lyay;->l(I)Ljava/lang/String;

    .line 417
    .line 418
    .line 419
    move-result-object v5

    .line 420
    iput-object v5, v2, Lem;->y:Ljava/lang/String;

    .line 421
    .line 422
    iget-object v5, v2, Lem;->y:Ljava/lang/String;

    .line 423
    .line 424
    if-eqz v5, :cond_d

    .line 425
    .line 426
    iget v13, v2, Lem;->w:I

    .line 427
    .line 428
    if-nez v13, :cond_c

    .line 429
    .line 430
    iget-object v13, v2, Lem;->x:Ljava/lang/String;

    .line 431
    .line 432
    if-nez v13, :cond_c

    .line 433
    .line 434
    iget-object v3, v3, Len;->d:[Ljava/lang/Object;

    .line 435
    .line 436
    sget-object v13, Len;->b:[Ljava/lang/Class;

    .line 437
    .line 438
    invoke-virtual {v2, v5, v13, v3}, Lem;->b(Ljava/lang/String;[Ljava/lang/Class;[Ljava/lang/Object;)Ljava/lang/Object;

    .line 439
    .line 440
    .line 441
    move-result-object v3

    .line 442
    check-cast v3, Lbon;

    .line 443
    .line 444
    iput-object v3, v2, Lem;->F:Lbon;

    .line 445
    .line 446
    goto :goto_6

    .line 447
    :cond_c
    const-string v3, "SupportMenuInflater"

    .line 448
    .line 449
    const-string v5, "Ignoring attribute \'actionProviderClass\'. Action view already specified."

    .line 450
    .line 451
    invoke-static {v3, v5}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 452
    .line 453
    .line 454
    :cond_d
    iput-object v7, v2, Lem;->F:Lbon;

    .line 455
    .line 456
    :goto_6
    const/16 v3, 0x11

    .line 457
    .line 458
    invoke-virtual {v10, v3}, Lyay;->k(I)Ljava/lang/CharSequence;

    .line 459
    .line 460
    .line 461
    move-result-object v3

    .line 462
    iput-object v3, v2, Lem;->A:Ljava/lang/CharSequence;

    .line 463
    .line 464
    const/16 v3, 0x16

    .line 465
    .line 466
    invoke-virtual {v10, v3}, Lyay;->k(I)Ljava/lang/CharSequence;

    .line 467
    .line 468
    .line 469
    move-result-object v3

    .line 470
    iput-object v3, v2, Lem;->B:Ljava/lang/CharSequence;

    .line 471
    .line 472
    const/16 v3, 0x13

    .line 473
    .line 474
    invoke-virtual {v10, v3}, Lyay;->o(I)Z

    .line 475
    .line 476
    .line 477
    move-result v5

    .line 478
    if-eqz v5, :cond_e

    .line 479
    .line 480
    invoke-virtual {v10, v3, v12}, Lyay;->d(II)I

    .line 481
    .line 482
    .line 483
    move-result v3

    .line 484
    iget-object v5, v2, Lem;->D:Landroid/graphics/PorterDuff$Mode;

    .line 485
    .line 486
    sget-object v12, Lio;->a:Landroid/graphics/Rect;

    .line 487
    .line 488
    invoke-static {v3, v5}, La;->H(ILandroid/graphics/PorterDuff$Mode;)Landroid/graphics/PorterDuff$Mode;

    .line 489
    .line 490
    .line 491
    move-result-object v3

    .line 492
    iput-object v3, v2, Lem;->D:Landroid/graphics/PorterDuff$Mode;

    .line 493
    .line 494
    goto :goto_7

    .line 495
    :cond_e
    iput-object v7, v2, Lem;->D:Landroid/graphics/PorterDuff$Mode;

    .line 496
    .line 497
    :goto_7
    const/16 v3, 0x12

    .line 498
    .line 499
    invoke-virtual {v10, v3}, Lyay;->o(I)Z

    .line 500
    .line 501
    .line 502
    move-result v5

    .line 503
    if-eqz v5, :cond_f

    .line 504
    .line 505
    invoke-virtual {v10, v3}, Lyay;->h(I)Landroid/content/res/ColorStateList;

    .line 506
    .line 507
    .line 508
    move-result-object v3

    .line 509
    iput-object v3, v2, Lem;->C:Landroid/content/res/ColorStateList;

    .line 510
    .line 511
    goto :goto_8

    .line 512
    :cond_f
    iput-object v7, v2, Lem;->C:Landroid/content/res/ColorStateList;

    .line 513
    .line 514
    :goto_8
    invoke-virtual {v10}, Lyay;->m()V

    .line 515
    .line 516
    .line 517
    iput-boolean v8, v2, Lem;->h:Z

    .line 518
    .line 519
    :goto_9
    move-object/from16 v5, p1

    .line 520
    .line 521
    goto :goto_a

    .line 522
    :cond_10
    invoke-virtual {v3, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 523
    .line 524
    .line 525
    move-result v5

    .line 526
    if-eqz v5, :cond_11

    .line 527
    .line 528
    invoke-virtual {v2}, Lem;->a()Landroid/view/SubMenu;

    .line 529
    .line 530
    .line 531
    move-result-object v3

    .line 532
    move-object/from16 v5, p1

    .line 533
    .line 534
    invoke-direct {v0, v5, v1, v3}, Len;->b(Lorg/xmlpull/v1/XmlPullParser;Landroid/util/AttributeSet;Landroid/view/Menu;)V

    .line 535
    .line 536
    .line 537
    :goto_a
    move v10, v8

    .line 538
    goto :goto_c

    .line 539
    :cond_11
    move-object/from16 v5, p1

    .line 540
    .line 541
    move-object v11, v3

    .line 542
    :goto_b
    move v10, v6

    .line 543
    :goto_c
    invoke-interface {v5}, Lorg/xmlpull/v1/XmlPullParser;->next()I

    .line 544
    .line 545
    .line 546
    move-result v3

    .line 547
    const/4 v5, 0x2

    .line 548
    goto/16 :goto_2

    .line 549
    .line 550
    :cond_12
    new-instance v0, Ljava/lang/RuntimeException;

    .line 551
    .line 552
    const-string v1, "Unexpected end of document"

    .line 553
    .line 554
    invoke-direct {v0, v1}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;)V

    .line 555
    .line 556
    .line 557
    throw v0

    .line 558
    :cond_13
    return-void

    .line 559
    :cond_14
    goto/16 :goto_0
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 1

    .line 1
    instance-of v0, p1, Landroid/app/Activity;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    instance-of v0, p1, Landroid/content/ContextWrapper;

    .line 6
    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    check-cast p1, Landroid/content/ContextWrapper;

    .line 10
    .line 11
    invoke-virtual {p1}, Landroid/content/ContextWrapper;->getBaseContext()Landroid/content/Context;

    .line 12
    .line 13
    .line 14
    move-result-object p1

    .line 15
    invoke-virtual {p0, p1}, Len;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 16
    .line 17
    .line 18
    move-result-object p1

    .line 19
    :cond_0
    return-object p1
.end method

.method public final inflate(ILandroid/view/Menu;)V
    .locals 5

    .line 1
    const-string v0, "Error inflating menu XML"

    .line 2
    .line 3
    instance-of v1, p2, Lblm;

    .line 4
    .line 5
    if-eqz v1, :cond_4

    .line 6
    .line 7
    const/4 v1, 0x0

    .line 8
    const/4 v2, 0x0

    .line 9
    :try_start_0
    iget-object v3, p0, Len;->e:Landroid/content/Context;

    .line 10
    .line 11
    invoke-virtual {v3}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 12
    .line 13
    .line 14
    move-result-object v3

    .line 15
    invoke-virtual {v3, p1}, Landroid/content/res/Resources;->getLayout(I)Landroid/content/res/XmlResourceParser;

    .line 16
    .line 17
    .line 18
    move-result-object v1

    .line 19
    invoke-static {v1}, Landroid/util/Xml;->asAttributeSet(Lorg/xmlpull/v1/XmlPullParser;)Landroid/util/AttributeSet;

    .line 20
    .line 21
    .line 22
    move-result-object p1

    .line 23
    instance-of v3, p2, Lfe;

    .line 24
    .line 25
    if-eqz v3, :cond_0

    .line 26
    .line 27
    move-object v3, p2

    .line 28
    check-cast v3, Lfe;

    .line 29
    .line 30
    iget-boolean v4, v3, Lfe;->h:Z

    .line 31
    .line 32
    if-nez v4, :cond_0

    .line 33
    .line 34
    invoke-virtual {v3}, Lfe;->s()V

    .line 35
    .line 36
    .line 37
    const/4 v2, 0x1

    .line 38
    :cond_0
    invoke-direct {p0, v1, p1, p2}, Len;->b(Lorg/xmlpull/v1/XmlPullParser;Landroid/util/AttributeSet;Landroid/view/Menu;)V
    :try_end_0
    .catch Lorg/xmlpull/v1/XmlPullParserException; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 39
    .line 40
    .line 41
    if-eqz v2, :cond_1

    .line 42
    .line 43
    check-cast p2, Lfe;

    .line 44
    .line 45
    invoke-virtual {p2}, Lfe;->r()V

    .line 46
    .line 47
    .line 48
    :cond_1
    if-eqz v1, :cond_5

    .line 49
    .line 50
    invoke-interface {v1}, Landroid/content/res/XmlResourceParser;->close()V

    .line 51
    .line 52
    .line 53
    goto :goto_0

    .line 54
    :catch_0
    move-exception p0

    .line 55
    :try_start_1
    new-instance p1, Landroid/view/InflateException;

    .line 56
    .line 57
    invoke-direct {p1, v0, p0}, Landroid/view/InflateException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 58
    .line 59
    .line 60
    throw p1

    .line 61
    :catch_1
    move-exception p0

    .line 62
    new-instance p1, Landroid/view/InflateException;

    .line 63
    .line 64
    invoke-direct {p1, v0, p0}, Landroid/view/InflateException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 65
    .line 66
    .line 67
    throw p1
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 68
    :catchall_0
    move-exception p0

    .line 69
    if-eqz v2, :cond_2

    .line 70
    .line 71
    check-cast p2, Lfe;

    .line 72
    .line 73
    invoke-virtual {p2}, Lfe;->r()V

    .line 74
    .line 75
    .line 76
    :cond_2
    if-eqz v1, :cond_3

    .line 77
    .line 78
    invoke-interface {v1}, Landroid/content/res/XmlResourceParser;->close()V

    .line 79
    .line 80
    .line 81
    :cond_3
    throw p0

    .line 82
    :cond_4
    invoke-super {p0, p1, p2}, Landroid/view/MenuInflater;->inflate(ILandroid/view/Menu;)V

    .line 83
    .line 84
    .line 85
    :cond_5
    :goto_0
    return-void
.end method
