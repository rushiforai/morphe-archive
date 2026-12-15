.class public final synthetic Ljsj;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Loyv;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Ljsj;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Ljsj;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(Landroid/view/View;)Loyu;
    .locals 14

    .line 1
    iget v0, p0, Ljsj;->$cid:I

    .line 2
    .line 3
    const/16 v1, 0x13

    .line 4
    .line 5
    const v2, 0x7f070193

    .line 6
    .line 7
    .line 8
    const/4 v3, 0x0

    .line 9
    const/4 v4, 0x0

    .line 10
    if-eqz v0, :cond_14

    .line 11
    .line 12
    const/4 v5, 0x2

    .line 13
    const/4 v6, 0x1

    .line 14
    if-eq v0, v6, :cond_11

    .line 15
    .line 16
    if-eq v0, v5, :cond_10

    .line 17
    .line 18
    const/4 v1, 0x3

    .line 19
    if-eq v0, v1, :cond_f

    .line 20
    .line 21
    const/4 v2, 0x4

    .line 22
    if-eq v0, v2, :cond_1

    .line 23
    .line 24
    sget-object v0, Lprd;->a:Lj$/time/Duration;

    .line 25
    .line 26
    new-instance v0, Landroid/graphics/Rect;

    .line 27
    .line 28
    invoke-direct {v0}, Landroid/graphics/Rect;-><init>()V

    .line 29
    .line 30
    .line 31
    invoke-static {v0}, Ltsh;->A(Landroid/graphics/Rect;)V

    .line 32
    .line 33
    .line 34
    check-cast p1, Lcom/google/android/libraries/inputmethod/widgets/BubbleHintView;

    .line 35
    .line 36
    iget-object p0, p0, Ljsj;->a:Ljava/lang/Object;

    .line 37
    .line 38
    check-cast p0, Landroid/view/View;

    .line 39
    .line 40
    invoke-virtual {p1, p0, v0}, Lcom/google/android/libraries/inputmethod/widgets/BubbleHintView;->b(Landroid/view/View;Landroid/graphics/Rect;)V

    .line 41
    .line 42
    .line 43
    iget-boolean p0, p1, Lcom/google/android/libraries/inputmethod/widgets/BubbleHintView;->a:Z

    .line 44
    .line 45
    if-eq v6, p0, :cond_0

    .line 46
    .line 47
    const/16 p0, 0x10

    .line 48
    .line 49
    goto :goto_0

    .line 50
    :cond_0
    const/16 p0, 0x50

    .line 51
    .line 52
    :goto_0
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/widgets/BubbleHintView;->a()I

    .line 53
    .line 54
    .line 55
    move-result p1

    .line 56
    or-int/2addr p0, p1

    .line 57
    new-instance p1, Loyu;

    .line 58
    .line 59
    const v0, 0x9b00

    .line 60
    .line 61
    .line 62
    or-int/2addr p0, v0

    .line 63
    invoke-direct {p1, p0, v4, v4, v3}, Loyu;-><init>(IIILqxe;)V

    .line 64
    .line 65
    .line 66
    return-object p1

    .line 67
    :cond_1
    iget-object p0, p0, Ljsj;->a:Ljava/lang/Object;

    .line 68
    .line 69
    check-cast p0, Lnod;

    .line 70
    .line 71
    iget-object p0, p0, Lnod;->d:Landroid/view/View;

    .line 72
    .line 73
    sget-object v0, Lnoe;->a:Lj$/time/Duration;

    .line 74
    .line 75
    check-cast p1, Lcom/google/android/libraries/inputmethod/companionwidget/tooltip/WidgetTooltipView;

    .line 76
    .line 77
    new-instance v0, Landroid/graphics/Rect;

    .line 78
    .line 79
    invoke-direct {v0}, Landroid/graphics/Rect;-><init>()V

    .line 80
    .line 81
    .line 82
    invoke-static {p1, v0}, Lnoe;->c(Lcom/google/android/libraries/inputmethod/companionwidget/tooltip/WidgetTooltipView;Landroid/graphics/Rect;)V

    .line 83
    .line 84
    .line 85
    invoke-static {p0}, Lnoe;->a(Landroid/view/View;)Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 86
    .line 87
    .line 88
    move-result-object v7

    .line 89
    instance-of v8, v7, Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetSoftKeyboardView;

    .line 90
    .line 91
    if-eqz v8, :cond_2

    .line 92
    .line 93
    move-object v8, v7

    .line 94
    check-cast v8, Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetSoftKeyboardView;

    .line 95
    .line 96
    iget-boolean v8, v8, Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetSoftKeyboardView;->q:Z

    .line 97
    .line 98
    goto :goto_1

    .line 99
    :cond_2
    if-eqz v7, :cond_3

    .line 100
    .line 101
    invoke-virtual {v7}, Landroid/view/View;->getWidth()I

    .line 102
    .line 103
    .line 104
    move-result v8

    .line 105
    invoke-virtual {v7}, Landroid/view/View;->getHeight()I

    .line 106
    .line 107
    .line 108
    move-result v9

    .line 109
    if-ge v8, v9, :cond_3

    .line 110
    .line 111
    move v8, v6

    .line 112
    goto :goto_1

    .line 113
    :cond_3
    move v8, v4

    .line 114
    :goto_1
    iget-object v9, p1, Lcom/google/android/libraries/inputmethod/companionwidget/tooltip/WidgetTooltipView;->c:Landroid/view/View;

    .line 115
    .line 116
    if-eqz v9, :cond_8

    .line 117
    .line 118
    invoke-static {p1, v0}, Ltrw;->e(Landroid/view/View;Landroid/graphics/Rect;)Landroid/util/Size;

    .line 119
    .line 120
    .line 121
    move-result-object v10

    .line 122
    new-instance v11, Landroid/graphics/Rect;

    .line 123
    .line 124
    invoke-direct {v11}, Landroid/graphics/Rect;-><init>()V

    .line 125
    .line 126
    .line 127
    invoke-static {v9, v11}, Ltrw;->H(Landroid/view/View;Landroid/graphics/Rect;)V

    .line 128
    .line 129
    .line 130
    if-eqz v8, :cond_7

    .line 131
    .line 132
    invoke-virtual {v11}, Landroid/graphics/Rect;->centerX()I

    .line 133
    .line 134
    .line 135
    move-result v8

    .line 136
    invoke-virtual {v0}, Landroid/graphics/Rect;->centerX()I

    .line 137
    .line 138
    .line 139
    move-result v9

    .line 140
    if-ge v8, v9, :cond_4

    .line 141
    .line 142
    move v8, v6

    .line 143
    goto :goto_2

    .line 144
    :cond_4
    move v8, v4

    .line 145
    :goto_2
    if-eqz v8, :cond_5

    .line 146
    .line 147
    iget v9, v11, Landroid/graphics/Rect;->right:I

    .line 148
    .line 149
    invoke-virtual {v10}, Landroid/util/Size;->getWidth()I

    .line 150
    .line 151
    .line 152
    move-result v12

    .line 153
    add-int/2addr v9, v12

    .line 154
    iget v12, v0, Landroid/graphics/Rect;->right:I

    .line 155
    .line 156
    if-gt v9, v12, :cond_6

    .line 157
    .line 158
    goto :goto_3

    .line 159
    :cond_5
    iget v9, v11, Landroid/graphics/Rect;->left:I

    .line 160
    .line 161
    invoke-virtual {v10}, Landroid/util/Size;->getWidth()I

    .line 162
    .line 163
    .line 164
    move-result v12

    .line 165
    sub-int/2addr v9, v12

    .line 166
    iget v12, v0, Landroid/graphics/Rect;->left:I

    .line 167
    .line 168
    if-lt v9, v12, :cond_6

    .line 169
    .line 170
    :goto_3
    if-ne v6, v8, :cond_a

    .line 171
    .line 172
    move v2, v1

    .line 173
    goto :goto_5

    .line 174
    :cond_6
    iget v2, v11, Landroid/graphics/Rect;->top:I

    .line 175
    .line 176
    invoke-virtual {v10}, Landroid/util/Size;->getHeight()I

    .line 177
    .line 178
    .line 179
    move-result v8

    .line 180
    sub-int/2addr v2, v8

    .line 181
    iget v0, v0, Landroid/graphics/Rect;->top:I

    .line 182
    .line 183
    if-ge v2, v0, :cond_8

    .line 184
    .line 185
    goto :goto_4

    .line 186
    :cond_7
    iget v2, v11, Landroid/graphics/Rect;->top:I

    .line 187
    .line 188
    invoke-virtual {v10}, Landroid/util/Size;->getHeight()I

    .line 189
    .line 190
    .line 191
    move-result v8

    .line 192
    sub-int/2addr v2, v8

    .line 193
    iget v0, v0, Landroid/graphics/Rect;->top:I

    .line 194
    .line 195
    if-le v2, v0, :cond_9

    .line 196
    .line 197
    :cond_8
    move v2, v6

    .line 198
    goto :goto_5

    .line 199
    :cond_9
    :goto_4
    move v2, v5

    .line 200
    :cond_a
    :goto_5
    invoke-virtual {p1, v2}, Lcom/google/android/libraries/inputmethod/companionwidget/tooltip/WidgetTooltipView;->i(I)V

    .line 201
    .line 202
    .line 203
    if-eqz v7, :cond_b

    .line 204
    .line 205
    new-instance p1, Landroid/graphics/Rect;

    .line 206
    .line 207
    invoke-direct {p1}, Landroid/graphics/Rect;-><init>()V

    .line 208
    .line 209
    .line 210
    invoke-static {p0, v7, p1}, Ltrw;->G(Landroid/view/View;Landroid/view/View;Landroid/graphics/Rect;)V

    .line 211
    .line 212
    .line 213
    iget p0, p1, Landroid/graphics/Rect;->left:I

    .line 214
    .line 215
    iget v0, p1, Landroid/graphics/Rect;->top:I

    .line 216
    .line 217
    invoke-virtual {v7}, Landroid/view/View;->getWidth()I

    .line 218
    .line 219
    .line 220
    move-result v8

    .line 221
    iget v9, p1, Landroid/graphics/Rect;->right:I

    .line 222
    .line 223
    sub-int/2addr v8, v9

    .line 224
    invoke-virtual {v7}, Landroid/view/View;->getHeight()I

    .line 225
    .line 226
    .line 227
    move-result v7

    .line 228
    iget p1, p1, Landroid/graphics/Rect;->bottom:I

    .line 229
    .line 230
    sub-int/2addr v7, p1

    .line 231
    invoke-static {p0, v0, v8, v7}, Lbkz;->e(IIII)Lbkz;

    .line 232
    .line 233
    .line 234
    move-result-object p0

    .line 235
    goto :goto_6

    .line 236
    :cond_b
    sget-object p0, Lbkz;->a:Lbkz;

    .line 237
    .line 238
    :goto_6
    add-int/lit8 v2, v2, -0x1

    .line 239
    .line 240
    if-eq v2, v6, :cond_e

    .line 241
    .line 242
    if-eq v2, v5, :cond_d

    .line 243
    .line 244
    if-eq v2, v1, :cond_c

    .line 245
    .line 246
    iget p0, p0, Lbkz;->c:I

    .line 247
    .line 248
    neg-int p0, p0

    .line 249
    const p1, 0x8b13

    .line 250
    .line 251
    .line 252
    goto :goto_8

    .line 253
    :cond_c
    iget p0, p0, Lbkz;->b:I

    .line 254
    .line 255
    neg-int p0, p0

    .line 256
    const p1, 0x8b31

    .line 257
    .line 258
    .line 259
    goto :goto_7

    .line 260
    :cond_d
    iget p0, p0, Lbkz;->d:I

    .line 261
    .line 262
    const p1, 0x8b35

    .line 263
    .line 264
    .line 265
    :goto_7
    move v13, v4

    .line 266
    move v4, p0

    .line 267
    move p0, v13

    .line 268
    goto :goto_8

    .line 269
    :cond_e
    iget p0, p0, Lbkz;->e:I

    .line 270
    .line 271
    const p1, 0x8b53

    .line 272
    .line 273
    .line 274
    :goto_8
    new-instance v0, Loyu;

    .line 275
    .line 276
    invoke-direct {v0, p1, v4, p0, v3}, Loyu;-><init>(IIILqxe;)V

    .line 277
    .line 278
    .line 279
    goto :goto_9

    .line 280
    :cond_f
    iget-object p0, p0, Ljsj;->a:Ljava/lang/Object;

    .line 281
    .line 282
    check-cast p0, Landroid/content/Context;

    .line 283
    .line 284
    invoke-virtual {p0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 285
    .line 286
    .line 287
    move-result-object p1

    .line 288
    const v0, 0x7f0709fc

    .line 289
    .line 290
    .line 291
    invoke-virtual {p1, v0}, Landroid/content/res/Resources;->getDimensionPixelOffset(I)I

    .line 292
    .line 293
    .line 294
    move-result p1

    .line 295
    invoke-virtual {p0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 296
    .line 297
    .line 298
    move-result-object p0

    .line 299
    const v0, 0x7f0709fd

    .line 300
    .line 301
    .line 302
    invoke-virtual {p0, v0}, Landroid/content/res/Resources;->getDimensionPixelOffset(I)I

    .line 303
    .line 304
    .line 305
    move-result p0

    .line 306
    new-instance v0, Loyu;

    .line 307
    .line 308
    const v1, 0x8354

    .line 309
    .line 310
    .line 311
    invoke-direct {v0, v1, p1, p0, v3}, Loyu;-><init>(IIILqxe;)V

    .line 312
    .line 313
    .line 314
    :goto_9
    move-object p1, v0

    .line 315
    goto :goto_c

    .line 316
    :cond_10
    iget-object p0, p0, Ljsj;->a:Ljava/lang/Object;

    .line 317
    .line 318
    check-cast p0, Ljuf;

    .line 319
    .line 320
    iget-object p0, p0, Ljuf;->b:Landroid/content/Context;

    .line 321
    .line 322
    invoke-virtual {p0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 323
    .line 324
    .line 325
    move-result-object p0

    .line 326
    invoke-virtual {p0, v2}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 327
    .line 328
    .line 329
    move-result p0

    .line 330
    neg-int p0, p0

    .line 331
    new-instance p1, Loyu;

    .line 332
    .line 333
    invoke-direct {p1, v1, v4, p0, v3}, Loyu;-><init>(IIILqxe;)V

    .line 334
    .line 335
    .line 336
    goto :goto_c

    .line 337
    :cond_11
    iget-object p0, p0, Ljsj;->a:Ljava/lang/Object;

    .line 338
    .line 339
    check-cast p0, Lgge;

    .line 340
    .line 341
    iget-object p0, p0, Lgge;->d:Lrbk;

    .line 342
    .line 343
    if-eqz p0, :cond_13

    .line 344
    .line 345
    iget-object p0, p0, Lrbk;->e:Ljava/util/List;

    .line 346
    .line 347
    if-eqz p0, :cond_13

    .line 348
    .line 349
    invoke-interface {p0}, Ljava/util/List;->isEmpty()Z

    .line 350
    .line 351
    .line 352
    move-result p1

    .line 353
    if-nez p1, :cond_13

    .line 354
    .line 355
    new-array p1, v5, [I

    .line 356
    .line 357
    invoke-interface {p0, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 358
    .line 359
    .line 360
    move-result-object p0

    .line 361
    check-cast p0, Landroid/view/View;

    .line 362
    .line 363
    invoke-virtual {p0, p1}, Landroid/view/View;->getLocationOnScreen([I)V

    .line 364
    .line 365
    .line 366
    new-instance p1, Landroid/graphics/Rect;

    .line 367
    .line 368
    invoke-direct {p1}, Landroid/graphics/Rect;-><init>()V

    .line 369
    .line 370
    .line 371
    new-instance v0, Landroid/graphics/Rect;

    .line 372
    .line 373
    invoke-direct {v0}, Landroid/graphics/Rect;-><init>()V

    .line 374
    .line 375
    .line 376
    invoke-virtual {p0}, Landroid/view/View;->getRootView()Landroid/view/View;

    .line 377
    .line 378
    .line 379
    move-result-object v1

    .line 380
    const v2, 0x7f0b072a

    .line 381
    .line 382
    .line 383
    invoke-virtual {v1, v2}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 384
    .line 385
    .line 386
    move-result-object v1

    .line 387
    if-eqz v1, :cond_13

    .line 388
    .line 389
    invoke-static {p0, p1}, Ltrw;->H(Landroid/view/View;Landroid/graphics/Rect;)V

    .line 390
    .line 391
    .line 392
    invoke-static {v1, v0}, Ltrw;->H(Landroid/view/View;Landroid/graphics/Rect;)V

    .line 393
    .line 394
    .line 395
    invoke-virtual {p0}, Landroid/view/View;->getLayoutDirection()I

    .line 396
    .line 397
    .line 398
    move-result p0

    .line 399
    if-ne p0, v6, :cond_12

    .line 400
    .line 401
    iget p0, p1, Landroid/graphics/Rect;->right:I

    .line 402
    .line 403
    iget p1, v0, Landroid/graphics/Rect;->right:I

    .line 404
    .line 405
    goto :goto_a

    .line 406
    :cond_12
    iget p0, p1, Landroid/graphics/Rect;->left:I

    .line 407
    .line 408
    iget p1, v0, Landroid/graphics/Rect;->left:I

    .line 409
    .line 410
    :goto_a
    sub-int/2addr p0, p1

    .line 411
    goto :goto_b

    .line 412
    :cond_13
    move p0, v4

    .line 413
    :goto_b
    new-instance p1, Loyu;

    .line 414
    .line 415
    const/16 v0, 0xe17

    .line 416
    .line 417
    invoke-direct {p1, v0, p0, v4, v3}, Loyu;-><init>(IIILqxe;)V

    .line 418
    .line 419
    .line 420
    goto :goto_c

    .line 421
    :cond_14
    iget-object p0, p0, Ljsj;->a:Ljava/lang/Object;

    .line 422
    .line 423
    check-cast p0, Ljso;

    .line 424
    .line 425
    iget-object p0, p0, Ljso;->b:Landroid/content/Context;

    .line 426
    .line 427
    invoke-virtual {p0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 428
    .line 429
    .line 430
    move-result-object p0

    .line 431
    invoke-virtual {p0, v2}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 432
    .line 433
    .line 434
    move-result p0

    .line 435
    neg-int p0, p0

    .line 436
    new-instance p1, Loyu;

    .line 437
    .line 438
    invoke-direct {p1, v1, v4, p0, v3}, Loyu;-><init>(IIILqxe;)V

    .line 439
    .line 440
    .line 441
    :goto_c
    return-object p1
.end method
