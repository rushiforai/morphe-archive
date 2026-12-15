.class public final Lidz;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lybn;


# instance fields
.field final synthetic a:Lqge;

.field final synthetic b:Lbdi;

.field final synthetic c:Liea;


# direct methods
.method public constructor <init>(Liea;Lqge;Lbdi;)V
    .locals 0

    .line 1
    iput-object p2, p0, Lidz;->a:Lqge;

    .line 2
    .line 3
    iput-object p3, p0, Lidz;->b:Lbdi;

    .line 4
    .line 5
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    iput-object p1, p0, Lidz;->c:Liea;

    .line 9
    .line 10
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 11
    .line 12
    .line 13
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Throwable;)V
    .locals 1

    .line 1
    :try_start_0
    iget-object v0, p0, Lidz;->b:Lbdi;

    .line 2
    .line 3
    invoke-virtual {v0, p1}, Lbdi;->d(Ljava/lang/Throwable;)Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Lidz;->c:Liea;

    .line 7
    .line 8
    invoke-virtual {p0}, Liea;->b()V

    .line 9
    .line 10
    .line 11
    return-void

    .line 12
    :catchall_0
    move-exception p1

    .line 13
    iget-object p0, p0, Lidz;->c:Liea;

    .line 14
    .line 15
    invoke-virtual {p0}, Liea;->b()V

    .line 16
    .line 17
    .line 18
    throw p1
.end method

.method public final synthetic b(Ljava/lang/Object;)V
    .locals 18

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    move-object/from16 v2, p1

    .line 4
    .line 5
    check-cast v2, Lpnp;

    .line 6
    .line 7
    :try_start_0
    iget-object v0, v1, Lidz;->c:Liea;

    .line 8
    .line 9
    iget-boolean v3, v0, Liea;->e:Z

    .line 10
    .line 11
    if-nez v3, :cond_d

    .line 12
    .line 13
    if-eqz v2, :cond_c

    .line 14
    .line 15
    iget-object v3, v0, Liea;->f:Lieb;

    .line 16
    .line 17
    iget-object v4, v1, Lidz;->a:Lqge;

    .line 18
    .line 19
    iget v5, v3, Lieb;->e:I

    .line 20
    .line 21
    iget-object v6, v3, Lieb;->a:Landroid/content/Context;

    .line 22
    .line 23
    invoke-static {v6}, Landroid/view/LayoutInflater;->from(Landroid/content/Context;)Landroid/view/LayoutInflater;

    .line 24
    .line 25
    .line 26
    move-result-object v7

    .line 27
    new-instance v8, Landroid/widget/FrameLayout;

    .line 28
    .line 29
    invoke-direct {v8, v6}, Landroid/widget/FrameLayout;-><init>(Landroid/content/Context;)V

    .line 30
    .line 31
    .line 32
    const v6, 0x7f0e066e

    .line 33
    .line 34
    .line 35
    const/4 v9, 0x1

    .line 36
    invoke-virtual {v7, v6, v8, v9}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;Z)Landroid/view/View;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_5

    .line 37
    .line 38
    .line 39
    const/4 v7, 0x0

    .line 40
    :try_start_1
    invoke-interface {v2}, Lpnp;->af()V

    .line 41
    .line 42
    .line 43
    iget-object v10, v3, Lieb;->k:[Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;

    .line 44
    .line 45
    sget-object v11, Lqgi;->a:Lqgi;

    .line 46
    .line 47
    invoke-virtual {v11}, Lqgi;->ordinal()I

    .line 48
    .line 49
    .line 50
    move-result v12

    .line 51
    const v13, 0x7f0b05df

    .line 52
    .line 53
    .line 54
    invoke-virtual {v8, v13}, Landroid/widget/FrameLayout;->findViewById(I)Landroid/view/View;

    .line 55
    .line 56
    .line 57
    move-result-object v13

    .line 58
    check-cast v13, Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;

    .line 59
    .line 60
    aput-object v13, v10, v12

    .line 61
    .line 62
    sget-object v12, Lqgi;->b:Lqgi;

    .line 63
    .line 64
    invoke-virtual {v12}, Lqgi;->ordinal()I

    .line 65
    .line 66
    .line 67
    move-result v13

    .line 68
    const v14, 0x7f0b05be

    .line 69
    .line 70
    .line 71
    invoke-virtual {v8, v14}, Landroid/widget/FrameLayout;->findViewById(I)Landroid/view/View;

    .line 72
    .line 73
    .line 74
    move-result-object v14

    .line 75
    check-cast v14, Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;

    .line 76
    .line 77
    aput-object v14, v10, v13

    .line 78
    .line 79
    const/4 v13, 0x2

    .line 80
    new-array v14, v13, [Lqgi;

    .line 81
    .line 82
    aput-object v11, v14, v7

    .line 83
    .line 84
    aput-object v12, v14, v9

    .line 85
    .line 86
    move v12, v7

    .line 87
    :goto_0
    const/high16 v15, 0x40000000    # 2.0f

    .line 88
    .line 89
    move/from16 p1, v13

    .line 90
    .line 91
    if-ge v12, v13, :cond_1

    .line 92
    .line 93
    aget-object v13, v14, v12

    .line 94
    .line 95
    invoke-virtual {v13}, Lqgi;->ordinal()I

    .line 96
    .line 97
    .line 98
    move-result v16

    .line 99
    aget-object v9, v10, v16

    .line 100
    .line 101
    invoke-interface {v2, v13}, Lpnp;->ey(Lqgi;)Landroid/view/View;

    .line 102
    .line 103
    .line 104
    move-result-object v13

    .line 105
    if-eqz v9, :cond_0

    .line 106
    .line 107
    if-eqz v13, :cond_0

    .line 108
    .line 109
    iget v6, v3, Lieb;->d:I

    .line 110
    .line 111
    iput v6, v9, Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;->j:I

    .line 112
    .line 113
    invoke-virtual {v9, v7}, Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;->i(Z)V

    .line 114
    .line 115
    .line 116
    invoke-static {v5, v15}, Landroid/view/View$MeasureSpec;->makeMeasureSpec(II)I

    .line 117
    .line 118
    .line 119
    move-result v6

    .line 120
    invoke-virtual {v13, v6, v7}, Landroid/view/View;->measure(II)V

    .line 121
    .line 122
    .line 123
    invoke-virtual {v13}, Landroid/view/View;->getMeasuredWidth()I

    .line 124
    .line 125
    .line 126
    move-result v6

    .line 127
    invoke-virtual {v13}, Landroid/view/View;->getMeasuredHeight()I

    .line 128
    .line 129
    .line 130
    move-result v15

    .line 131
    invoke-virtual {v13, v7, v7, v6, v15}, Landroid/view/View;->layout(IIII)V

    .line 132
    .line 133
    .line 134
    const/4 v6, 0x0

    .line 135
    invoke-virtual {v9, v6, v6, v13, v6}, Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;->j(Lqge;Lqgi;Landroid/view/View;Ljava/lang/String;)V

    .line 136
    .line 137
    .line 138
    invoke-virtual {v9, v7}, Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;->setVisibility(I)V

    .line 139
    .line 140
    .line 141
    :cond_0
    add-int/lit8 v12, v12, 0x1

    .line 142
    .line 143
    move/from16 v13, p1

    .line 144
    .line 145
    goto :goto_0

    .line 146
    :cond_1
    iget-object v6, v3, Lieb;->l:Landroid/view/inputmethod/EditorInfo;

    .line 147
    .line 148
    const/4 v9, 0x0

    .line 149
    invoke-interface {v2, v6, v9}, Lpnp;->e(Landroid/view/inputmethod/EditorInfo;Ljava/lang/Object;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_4

    .line 150
    .line 151
    .line 152
    :try_start_2
    iget-boolean v6, v3, Lieb;->i:Z

    .line 153
    .line 154
    const-wide v12, 0x1000000000L

    .line 155
    .line 156
    .line 157
    .line 158
    .line 159
    invoke-interface {v2, v12, v13, v6}, Lpnp;->eE(JZ)V

    .line 160
    .line 161
    .line 162
    iget-boolean v6, v3, Lieb;->j:Z

    .line 163
    .line 164
    const-wide/16 v12, 0x400

    .line 165
    .line 166
    invoke-interface {v2, v12, v13, v6}, Lpnp;->eE(JZ)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_3

    .line 167
    .line 168
    .line 169
    const-wide v12, 0x200000000L

    .line 170
    .line 171
    .line 172
    .line 173
    .line 174
    const/4 v6, 0x1

    .line 175
    :try_start_3
    invoke-interface {v2, v12, v13, v6}, Lpnp;->eE(JZ)V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_2

    .line 176
    .line 177
    .line 178
    :try_start_4
    invoke-virtual {v11}, Lqgi;->ordinal()I

    .line 179
    .line 180
    .line 181
    move-result v6

    .line 182
    aget-object v6, v10, v6

    .line 183
    .line 184
    if-eqz v6, :cond_6

    .line 185
    .line 186
    iget-object v6, v6, Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;->b:Landroid/view/View;

    .line 187
    .line 188
    if-eqz v6, :cond_6

    .line 189
    .line 190
    invoke-virtual {v6}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 191
    .line 192
    .line 193
    move-result-object v9

    .line 194
    invoke-virtual {v9}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 195
    .line 196
    .line 197
    move-result-object v9

    .line 198
    const v10, 0x7f030081

    .line 199
    .line 200
    .line 201
    invoke-virtual {v9, v10}, Landroid/content/res/Resources;->obtainTypedArray(I)Landroid/content/res/TypedArray;

    .line 202
    .line 203
    .line 204
    move-result-object v9
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_3

    .line 205
    move v10, v7

    .line 206
    :goto_1
    :try_start_5
    invoke-virtual {v9}, Landroid/content/res/TypedArray;->length()I

    .line 207
    .line 208
    .line 209
    move-result v11

    .line 210
    if-ge v10, v11, :cond_3

    .line 211
    .line 212
    invoke-virtual {v9, v10, v7}, Landroid/content/res/TypedArray;->getResourceId(II)I

    .line 213
    .line 214
    .line 215
    move-result v11

    .line 216
    invoke-virtual {v6, v11}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 217
    .line 218
    .line 219
    move-result-object v11

    .line 220
    if-eqz v11, :cond_2

    .line 221
    .line 222
    invoke-static {v11}, Lcom/google/android/libraries/inputmethod/widgets/ManagedFrameLayout;->g(Landroid/view/View;)Z

    .line 223
    .line 224
    .line 225
    move-result v12

    .line 226
    if-eqz v12, :cond_2

    .line 227
    .line 228
    invoke-virtual {v11}, Landroid/view/View;->getParent()Landroid/view/ViewParent;

    .line 229
    .line 230
    .line 231
    move-result-object v12

    .line 232
    instance-of v13, v12, Lcom/google/android/libraries/inputmethod/widgets/ManagedFrameLayout;

    .line 233
    .line 234
    if-eqz v13, :cond_2

    .line 235
    .line 236
    check-cast v12, Lcom/google/android/libraries/inputmethod/widgets/ManagedFrameLayout;

    .line 237
    .line 238
    new-instance v10, Liec;

    .line 239
    .line 240
    const/4 v13, 0x1

    .line 241
    invoke-direct {v10, v13}, Liec;-><init>(I)V

    .line 242
    .line 243
    .line 244
    invoke-virtual {v12, v11, v10}, Lcom/google/android/libraries/inputmethod/widgets/ManagedFrameLayout;->e(Landroid/view/View;Ljava/util/function/Consumer;)V
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_0

    .line 245
    .line 246
    .line 247
    goto :goto_2

    .line 248
    :cond_2
    add-int/lit8 v10, v10, 0x1

    .line 249
    .line 250
    goto :goto_1

    .line 251
    :cond_3
    :goto_2
    :try_start_6
    invoke-virtual {v9}, Landroid/content/res/TypedArray;->recycle()V

    .line 252
    .line 253
    .line 254
    const v9, 0x7f0b04f8

    .line 255
    .line 256
    .line 257
    invoke-virtual {v6, v9}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 258
    .line 259
    .line 260
    move-result-object v9

    .line 261
    instance-of v10, v9, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 262
    .line 263
    const v11, 0x7f0b03c6

    .line 264
    .line 265
    .line 266
    if-eqz v10, :cond_4

    .line 267
    .line 268
    check-cast v9, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 269
    .line 270
    new-instance v10, Lqgs;

    .line 271
    .line 272
    invoke-direct {v10}, Lqgs;-><init>()V

    .line 273
    .line 274
    .line 275
    const v12, 0x7f0e070d

    .line 276
    .line 277
    .line 278
    iput v12, v10, Lqgs;->h:I

    .line 279
    .line 280
    const v12, 0x7f080567

    .line 281
    .line 282
    .line 283
    invoke-virtual {v10, v11, v12}, Lqgs;->z(II)V

    .line 284
    .line 285
    .line 286
    invoke-virtual {v10}, Lqgs;->b()Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 287
    .line 288
    .line 289
    move-result-object v10

    .line 290
    invoke-virtual {v9, v10}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->c(Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;)V

    .line 291
    .line 292
    .line 293
    invoke-static {v9}, Lieb;->e(Landroid/view/View;)V

    .line 294
    .line 295
    .line 296
    :cond_4
    iget-object v9, v3, Lieb;->a:Landroid/content/Context;

    .line 297
    .line 298
    iget-boolean v10, v3, Lieb;->h:Z

    .line 299
    .line 300
    xor-int/lit8 v12, v10, 0x1

    .line 301
    .line 302
    const-wide/16 v13, 0x6000

    .line 303
    .line 304
    invoke-interface {v2, v13, v14, v12}, Lpnp;->eE(JZ)V

    .line 305
    .line 306
    .line 307
    if-eqz v10, :cond_6

    .line 308
    .line 309
    const v10, 0x7f0b04ff

    .line 310
    .line 311
    .line 312
    invoke-virtual {v6, v10}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 313
    .line 314
    .line 315
    move-result-object v6

    .line 316
    instance-of v10, v6, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 317
    .line 318
    if-eqz v10, :cond_6

    .line 319
    .line 320
    check-cast v6, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 321
    .line 322
    invoke-static {v9}, Lieb;->f(Landroid/content/Context;)Z

    .line 323
    .line 324
    .line 325
    move-result v9

    .line 326
    const/4 v13, 0x1

    .line 327
    if-eq v13, v9, :cond_5

    .line 328
    .line 329
    const v9, 0x7f0805bf

    .line 330
    .line 331
    .line 332
    goto :goto_3

    .line 333
    :cond_5
    const v9, 0x7f0805ee

    .line 334
    .line 335
    .line 336
    :goto_3
    new-instance v10, Lqgs;

    .line 337
    .line 338
    invoke-direct {v10}, Lqgs;-><init>()V

    .line 339
    .line 340
    .line 341
    const v12, 0x7f0e070e

    .line 342
    .line 343
    .line 344
    iput v12, v10, Lqgs;->h:I

    .line 345
    .line 346
    invoke-virtual {v10, v11, v9}, Lqgs;->z(II)V

    .line 347
    .line 348
    .line 349
    invoke-virtual {v10}, Lqgs;->b()Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 350
    .line 351
    .line 352
    move-result-object v9

    .line 353
    invoke-virtual {v6, v9}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->c(Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;)V

    .line 354
    .line 355
    .line 356
    invoke-static {v6}, Lieb;->e(Landroid/view/View;)V

    .line 357
    .line 358
    .line 359
    goto :goto_4

    .line 360
    :catchall_0
    move-exception v0

    .line 361
    invoke-virtual {v9}, Landroid/content/res/TypedArray;->recycle()V

    .line 362
    .line 363
    .line 364
    throw v0

    .line 365
    :cond_6
    :goto_4
    invoke-static {v5, v15}, Landroid/view/View$MeasureSpec;->makeMeasureSpec(II)I

    .line 366
    .line 367
    .line 368
    move-result v5

    .line 369
    invoke-virtual {v8, v5, v7}, Landroid/widget/FrameLayout;->measure(II)V

    .line 370
    .line 371
    .line 372
    invoke-virtual {v8}, Landroid/widget/FrameLayout;->getMeasuredWidth()I

    .line 373
    .line 374
    .line 375
    move-result v5

    .line 376
    invoke-virtual {v8}, Landroid/widget/FrameLayout;->getMeasuredHeight()I

    .line 377
    .line 378
    .line 379
    move-result v6

    .line 380
    invoke-virtual {v8, v7, v7, v5, v6}, Landroid/widget/FrameLayout;->layout(IIII)V

    .line 381
    .line 382
    .line 383
    if-lez v5, :cond_7

    .line 384
    .line 385
    if-lez v6, :cond_7

    .line 386
    .line 387
    iget v9, v3, Lieb;->c:F

    .line 388
    .line 389
    const/4 v10, 0x0

    .line 390
    cmpl-float v9, v9, v10

    .line 391
    .line 392
    if-lez v9, :cond_7

    .line 393
    .line 394
    const/4 v9, 0x1

    .line 395
    goto :goto_5

    .line 396
    :cond_7
    move v9, v7

    .line 397
    :goto_5
    const-string v10, "w:%d, h:%d, scale:%f"

    .line 398
    .line 399
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 400
    .line 401
    .line 402
    move-result-object v11

    .line 403
    invoke-static {v6}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 404
    .line 405
    .line 406
    move-result-object v12

    .line 407
    iget v13, v3, Lieb;->c:F

    .line 408
    .line 409
    invoke-static {v13}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 410
    .line 411
    .line 412
    move-result-object v14

    .line 413
    const/4 v15, 0x3

    .line 414
    new-array v15, v15, [Ljava/lang/Object;

    .line 415
    .line 416
    aput-object v11, v15, v7
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_3

    .line 417
    .line 418
    const/16 v17, 0x1

    .line 419
    .line 420
    :try_start_7
    aput-object v12, v15, v17

    .line 421
    .line 422
    aput-object v14, v15, p1

    .line 423
    .line 424
    invoke-static {v9, v10, v15}, Lskj;->g(ZLjava/lang/String;[Ljava/lang/Object;)V
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_1

    .line 425
    .line 426
    .line 427
    if-nez v9, :cond_8

    .line 428
    .line 429
    :try_start_8
    invoke-interface {v2}, Lpnp;->f()V

    .line 430
    .line 431
    .line 432
    invoke-static {v8}, Lieb;->d(Landroid/view/View;)V

    .line 433
    .line 434
    .line 435
    iget-object v2, v3, Lieb;->k:[Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;

    .line 436
    .line 437
    const/4 v6, 0x0

    .line 438
    invoke-static {v2, v6}, Ljava/util/Arrays;->fill([Ljava/lang/Object;Ljava/lang/Object;)V
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_5

    .line 439
    .line 440
    .line 441
    const/4 v6, 0x0

    .line 442
    goto :goto_6

    .line 443
    :cond_8
    :try_start_9
    iget-object v7, v3, Lieb;->a:Landroid/content/Context;

    .line 444
    .line 445
    invoke-virtual {v7}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 446
    .line 447
    .line 448
    move-result-object v7

    .line 449
    invoke-virtual {v7}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 450
    .line 451
    .line 452
    move-result-object v7

    .line 453
    int-to-float v5, v5

    .line 454
    mul-float/2addr v5, v13

    .line 455
    int-to-float v6, v6

    .line 456
    mul-float/2addr v6, v13

    .line 457
    sget-object v9, Landroid/graphics/Bitmap$Config;->ARGB_8888:Landroid/graphics/Bitmap$Config;

    .line 458
    .line 459
    float-to-int v6, v6

    .line 460
    float-to-int v5, v5

    .line 461
    invoke-static {v7, v5, v6, v9}, Landroid/graphics/Bitmap;->createBitmap(Landroid/util/DisplayMetrics;IILandroid/graphics/Bitmap$Config;)Landroid/graphics/Bitmap;

    .line 462
    .line 463
    .line 464
    move-result-object v6

    .line 465
    new-instance v5, Landroid/graphics/Canvas;

    .line 466
    .line 467
    invoke-direct {v5, v6}, Landroid/graphics/Canvas;-><init>(Landroid/graphics/Bitmap;)V

    .line 468
    .line 469
    .line 470
    invoke-virtual {v5, v13, v13}, Landroid/graphics/Canvas;->scale(FF)V

    .line 471
    .line 472
    .line 473
    invoke-virtual {v8, v5}, Landroid/widget/FrameLayout;->draw(Landroid/graphics/Canvas;)V
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_1

    .line 474
    .line 475
    .line 476
    :try_start_a
    invoke-interface {v2}, Lpnp;->f()V

    .line 477
    .line 478
    .line 479
    invoke-static {v8}, Lieb;->d(Landroid/view/View;)V

    .line 480
    .line 481
    .line 482
    iget-object v2, v3, Lieb;->k:[Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;

    .line 483
    .line 484
    const/4 v9, 0x0

    .line 485
    invoke-static {v2, v9}, Ljava/util/Arrays;->fill([Ljava/lang/Object;Ljava/lang/Object;)V

    .line 486
    .line 487
    .line 488
    :goto_6
    if-nez v6, :cond_9

    .line 489
    .line 490
    const/4 v6, 0x0

    .line 491
    goto :goto_7

    .line 492
    :cond_9
    iget-object v2, v3, Lieb;->g:Lnja;

    .line 493
    .line 494
    invoke-virtual {v3, v0, v4}, Lieb;->c(Liea;Lqge;)Ljava/lang/String;

    .line 495
    .line 496
    .line 497
    move-result-object v0

    .line 498
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 499
    .line 500
    .line 501
    move-result-object v3

    .line 502
    iget-object v3, v3, Lnqa;->d:Lycf;

    .line 503
    .line 504
    invoke-virtual {v2, v0, v6, v3}, Lnja;->c(Ljava/lang/String;Ljava/lang/Object;Lyce;)Lycb;

    .line 505
    .line 506
    .line 507
    :goto_7
    iget-object v0, v1, Lidz;->b:Lbdi;

    .line 508
    .line 509
    if-eqz v6, :cond_a

    .line 510
    .line 511
    new-instance v2, Landroid/graphics/drawable/BitmapDrawable;

    .line 512
    .line 513
    iget-object v3, v1, Lidz;->c:Liea;

    .line 514
    .line 515
    iget-object v3, v3, Liea;->f:Lieb;

    .line 516
    .line 517
    iget-object v3, v3, Lieb;->a:Landroid/content/Context;

    .line 518
    .line 519
    invoke-virtual {v3}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 520
    .line 521
    .line 522
    move-result-object v3

    .line 523
    invoke-direct {v2, v3, v6}, Landroid/graphics/drawable/BitmapDrawable;-><init>(Landroid/content/res/Resources;Landroid/graphics/Bitmap;)V

    .line 524
    .line 525
    .line 526
    invoke-virtual {v0, v2}, Lbdi;->b(Ljava/lang/Object;)Z

    .line 527
    .line 528
    .line 529
    goto :goto_a

    .line 530
    :cond_a
    new-instance v2, Ljava/lang/IllegalStateException;

    .line 531
    .line 532
    const-string v3, "Preview bitmap is null"

    .line 533
    .line 534
    invoke-direct {v2, v3}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 535
    .line 536
    .line 537
    invoke-virtual {v0, v2}, Lbdi;->d(Ljava/lang/Throwable;)Z

    .line 538
    .line 539
    .line 540
    goto :goto_a

    .line 541
    :catchall_1
    move-exception v0

    .line 542
    goto :goto_8

    .line 543
    :catchall_2
    move-exception v0

    .line 544
    move/from16 v17, v6

    .line 545
    .line 546
    goto :goto_8

    .line 547
    :catchall_3
    move-exception v0

    .line 548
    const/16 v17, 0x1

    .line 549
    .line 550
    :goto_8
    move/from16 v9, v17

    .line 551
    .line 552
    goto :goto_9

    .line 553
    :catchall_4
    move-exception v0

    .line 554
    move v9, v7

    .line 555
    :goto_9
    if-eqz v9, :cond_b

    .line 556
    .line 557
    invoke-interface {v2}, Lpnp;->f()V

    .line 558
    .line 559
    .line 560
    :cond_b
    invoke-static {v8}, Lieb;->d(Landroid/view/View;)V

    .line 561
    .line 562
    .line 563
    iget-object v2, v3, Lieb;->k:[Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;

    .line 564
    .line 565
    const/4 v6, 0x0

    .line 566
    invoke-static {v2, v6}, Ljava/util/Arrays;->fill([Ljava/lang/Object;Ljava/lang/Object;)V

    .line 567
    .line 568
    .line 569
    throw v0

    .line 570
    :cond_c
    iget-object v0, v1, Lidz;->b:Lbdi;

    .line 571
    .line 572
    new-instance v2, Ljava/lang/IllegalStateException;

    .line 573
    .line 574
    const-string v3, "Keyboard is null"

    .line 575
    .line 576
    invoke-direct {v2, v3}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 577
    .line 578
    .line 579
    invoke-virtual {v0, v2}, Lbdi;->d(Ljava/lang/Throwable;)Z
    :try_end_a
    .catchall {:try_start_a .. :try_end_a} :catchall_5

    .line 580
    .line 581
    .line 582
    :cond_d
    :goto_a
    iget-object v0, v1, Lidz;->c:Liea;

    .line 583
    .line 584
    invoke-virtual {v0}, Liea;->b()V

    .line 585
    .line 586
    .line 587
    return-void

    .line 588
    :catchall_5
    move-exception v0

    .line 589
    iget-object v1, v1, Lidz;->c:Liea;

    .line 590
    .line 591
    invoke-virtual {v1}, Liea;->b()V

    .line 592
    .line 593
    .line 594
    throw v0
.end method
