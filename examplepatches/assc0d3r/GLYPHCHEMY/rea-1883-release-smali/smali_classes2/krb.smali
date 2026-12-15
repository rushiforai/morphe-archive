.class public final synthetic Lkrb;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Loyy;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Lkrb;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lkrb;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(Landroid/view/View;)V
    .locals 5

    .line 1
    iget v0, p0, Lkrb;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/16 v2, 0xb

    .line 5
    .line 6
    const v3, 0x7f14050b

    .line 7
    .line 8
    .line 9
    packed-switch v0, :pswitch_data_0

    .line 10
    .line 11
    .line 12
    new-instance v0, Lrao;

    .line 13
    .line 14
    iget-object p0, p0, Lkrb;->a:Ljava/lang/Object;

    .line 15
    .line 16
    const/16 v1, 0xa

    .line 17
    .line 18
    invoke-direct {v0, p0, v1}, Lrao;-><init>(Ljava/lang/Object;I)V

    .line 19
    .line 20
    .line 21
    new-instance v1, Lrao;

    .line 22
    .line 23
    invoke-direct {v1, p0, v2}, Lrao;-><init>(Ljava/lang/Object;I)V

    .line 24
    .line 25
    .line 26
    new-instance p0, Loza;

    .line 27
    .line 28
    invoke-direct {p0}, Loza;-><init>()V

    .line 29
    .line 30
    .line 31
    const v2, 0x7f080466

    .line 32
    .line 33
    .line 34
    iput v2, p0, Loza;->a:I

    .line 35
    .line 36
    const v2, 0x7f140b06

    .line 37
    .line 38
    .line 39
    iput v2, p0, Loza;->b:I

    .line 40
    .line 41
    const v2, 0x7f1404fb

    .line 42
    .line 43
    .line 44
    invoke-virtual {p0, v2, v0}, Loza;->b(ILandroid/view/View$OnClickListener;)V

    .line 45
    .line 46
    .line 47
    iput-object v1, p0, Loza;->e:Landroid/view/View$OnClickListener;

    .line 48
    .line 49
    invoke-virtual {p0, p1}, Loza;->a(Landroid/view/View;)V

    .line 50
    .line 51
    .line 52
    return-void

    .line 53
    :pswitch_0
    sget-object v0, Lrob;->a:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 54
    .line 55
    new-instance v0, Loza;

    .line 56
    .line 57
    invoke-direct {v0}, Loza;-><init>()V

    .line 58
    .line 59
    .line 60
    const v1, 0x7f14006e

    .line 61
    .line 62
    .line 63
    iput v1, v0, Loza;->b:I

    .line 64
    .line 65
    new-instance v1, Lrao;

    .line 66
    .line 67
    iget-object p0, p0, Lkrb;->a:Ljava/lang/Object;

    .line 68
    .line 69
    const/16 v2, 0x9

    .line 70
    .line 71
    invoke-direct {v1, p0, v2}, Lrao;-><init>(Ljava/lang/Object;I)V

    .line 72
    .line 73
    .line 74
    invoke-virtual {v0, v3, v1}, Loza;->b(ILandroid/view/View$OnClickListener;)V

    .line 75
    .line 76
    .line 77
    new-instance p0, Lngg;

    .line 78
    .line 79
    const/4 v1, 0x6

    .line 80
    invoke-direct {p0, v1}, Lngg;-><init>(I)V

    .line 81
    .line 82
    .line 83
    iput-object p0, v0, Loza;->g:Landroid/view/View$OnClickListener;

    .line 84
    .line 85
    invoke-virtual {v0, p1}, Loza;->a(Landroid/view/View;)V

    .line 86
    .line 87
    .line 88
    return-void

    .line 89
    :pswitch_1
    sget-object v0, Lrht;->a:Lj$/time/Duration;

    .line 90
    .line 91
    new-instance v0, Loza;

    .line 92
    .line 93
    invoke-direct {v0}, Loza;-><init>()V

    .line 94
    .line 95
    .line 96
    const v1, 0x7f14083c

    .line 97
    .line 98
    .line 99
    iput v1, v0, Loza;->b:I

    .line 100
    .line 101
    const v1, 0x7f14121b

    .line 102
    .line 103
    .line 104
    iget-object p0, p0, Lkrb;->a:Ljava/lang/Object;

    .line 105
    .line 106
    invoke-virtual {v0, v1, p0}, Loza;->c(ILandroid/view/View$OnClickListener;)V

    .line 107
    .line 108
    .line 109
    invoke-virtual {v0, p1}, Loza;->a(Landroid/view/View;)V

    .line 110
    .line 111
    .line 112
    return-void

    .line 113
    :pswitch_2
    instance-of v0, p1, Lcom/google/android/libraries/inputmethod/widgets/BubbleHintView;

    .line 114
    .line 115
    if-eqz v0, :cond_5

    .line 116
    .line 117
    iget-object p0, p0, Lkrb;->a:Ljava/lang/Object;

    .line 118
    .line 119
    check-cast p1, Lcom/google/android/libraries/inputmethod/widgets/BubbleHintView;

    .line 120
    .line 121
    new-instance v0, Landroid/graphics/Rect;

    .line 122
    .line 123
    invoke-direct {v0}, Landroid/graphics/Rect;-><init>()V

    .line 124
    .line 125
    .line 126
    invoke-static {v0}, Ltsh;->A(Landroid/graphics/Rect;)V

    .line 127
    .line 128
    .line 129
    check-cast p0, Landroid/view/View;

    .line 130
    .line 131
    invoke-virtual {p1, p0, v0}, Lcom/google/android/libraries/inputmethod/widgets/BubbleHintView;->b(Landroid/view/View;Landroid/graphics/Rect;)V

    .line 132
    .line 133
    .line 134
    iget-boolean p0, p1, Lcom/google/android/libraries/inputmethod/widgets/BubbleHintView;->a:Z

    .line 135
    .line 136
    if-eqz p0, :cond_5

    .line 137
    .line 138
    const-string p0, "MIC_TOOLTIP_ID"

    .line 139
    .line 140
    const/4 p1, 0x1

    .line 141
    invoke-static {p0, v1, p1}, Loyh;->a(Ljava/lang/String;ZZ)V

    .line 142
    .line 143
    .line 144
    return-void

    .line 145
    :pswitch_3
    iget-object p0, p0, Lkrb;->a:Ljava/lang/Object;

    .line 146
    .line 147
    check-cast p0, Landroid/view/View;

    .line 148
    .line 149
    const v0, 0x7f1403e0

    .line 150
    .line 151
    .line 152
    invoke-static {p1, v1, v0, p0}, Lppj;->k(Landroid/view/View;IILandroid/view/View;)V

    .line 153
    .line 154
    .line 155
    return-void

    .line 156
    :pswitch_4
    sget-object v0, Lprd;->a:Lj$/time/Duration;

    .line 157
    .line 158
    check-cast p1, Lcom/google/android/libraries/inputmethod/widgets/BubbleHintView;

    .line 159
    .line 160
    const v0, 0x7f0b007e

    .line 161
    .line 162
    .line 163
    invoke-virtual {p1, v0}, Lcom/google/android/libraries/inputmethod/widgets/BubbleHintView;->findViewById(I)Landroid/view/View;

    .line 164
    .line 165
    .line 166
    move-result-object v0

    .line 167
    check-cast v0, Landroid/widget/TextView;

    .line 168
    .line 169
    if-eqz v0, :cond_0

    .line 170
    .line 171
    const v1, 0x7f14038f

    .line 172
    .line 173
    .line 174
    invoke-virtual {v0, v1}, Landroid/widget/TextView;->setText(I)V

    .line 175
    .line 176
    .line 177
    :cond_0
    iget-object p0, p0, Lkrb;->a:Ljava/lang/Object;

    .line 178
    .line 179
    new-instance v0, Landroid/graphics/Rect;

    .line 180
    .line 181
    invoke-direct {v0}, Landroid/graphics/Rect;-><init>()V

    .line 182
    .line 183
    .line 184
    invoke-static {v0}, Ltsh;->A(Landroid/graphics/Rect;)V

    .line 185
    .line 186
    .line 187
    check-cast p0, Landroid/view/View;

    .line 188
    .line 189
    invoke-virtual {p1, p0, v0}, Lcom/google/android/libraries/inputmethod/widgets/BubbleHintView;->b(Landroid/view/View;Landroid/graphics/Rect;)V

    .line 190
    .line 191
    .line 192
    return-void

    .line 193
    :pswitch_5
    iget-object p0, p0, Lkrb;->a:Ljava/lang/Object;

    .line 194
    .line 195
    if-eqz p0, :cond_5

    .line 196
    .line 197
    const v0, 0x7f0b29dc

    .line 198
    .line 199
    .line 200
    invoke-virtual {p1, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 201
    .line 202
    .line 203
    move-result-object p1

    .line 204
    check-cast p1, Landroid/widget/TextView;

    .line 205
    .line 206
    invoke-virtual {p1, p0}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 207
    .line 208
    .line 209
    return-void

    .line 210
    :pswitch_6
    sget v0, Lopl;->a:I

    .line 211
    .line 212
    const-string v0, "view"

    .line 213
    .line 214
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 215
    .line 216
    .line 217
    new-instance v0, Loza;

    .line 218
    .line 219
    invoke-direct {v0}, Loza;-><init>()V

    .line 220
    .line 221
    .line 222
    const v1, 0x7f0804fa

    .line 223
    .line 224
    .line 225
    iput v1, v0, Loza;->a:I

    .line 226
    .line 227
    const v1, 0x7f140408

    .line 228
    .line 229
    .line 230
    iput v1, v0, Loza;->b:I

    .line 231
    .line 232
    new-instance v1, Lnwq;

    .line 233
    .line 234
    iget-object p0, p0, Lkrb;->a:Ljava/lang/Object;

    .line 235
    .line 236
    const/16 v2, 0x11

    .line 237
    .line 238
    invoke-direct {v1, p0, v2}, Lnwq;-><init>(Ljava/lang/Object;I)V

    .line 239
    .line 240
    .line 241
    iput-object v1, v0, Loza;->e:Landroid/view/View$OnClickListener;

    .line 242
    .line 243
    new-instance p0, Lngg;

    .line 244
    .line 245
    const/4 v1, 0x5

    .line 246
    invoke-direct {p0, v1}, Lngg;-><init>(I)V

    .line 247
    .line 248
    .line 249
    iput-object p0, v0, Loza;->g:Landroid/view/View$OnClickListener;

    .line 250
    .line 251
    invoke-virtual {v0, p1}, Loza;->a(Landroid/view/View;)V

    .line 252
    .line 253
    .line 254
    return-void

    .line 255
    :pswitch_7
    iget-object p0, p0, Lkrb;->a:Ljava/lang/Object;

    .line 256
    .line 257
    sget-object v0, Lnoe;->a:Lj$/time/Duration;

    .line 258
    .line 259
    check-cast p1, Lcom/google/android/libraries/inputmethod/companionwidget/tooltip/WidgetTooltipView;

    .line 260
    .line 261
    new-instance v0, Landroid/graphics/Rect;

    .line 262
    .line 263
    invoke-direct {v0}, Landroid/graphics/Rect;-><init>()V

    .line 264
    .line 265
    .line 266
    invoke-static {p1, v0}, Lnoe;->c(Lcom/google/android/libraries/inputmethod/companionwidget/tooltip/WidgetTooltipView;Landroid/graphics/Rect;)V

    .line 267
    .line 268
    .line 269
    check-cast p0, Landroid/view/View;

    .line 270
    .line 271
    invoke-static {p1, p0, v0}, Lnoe;->b(Lcom/google/android/libraries/inputmethod/companionwidget/tooltip/WidgetTooltipView;Landroid/view/View;Landroid/graphics/Rect;)V

    .line 272
    .line 273
    .line 274
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/companionwidget/tooltip/WidgetTooltipView;->g()V

    .line 275
    .line 276
    .line 277
    return-void

    .line 278
    :pswitch_8
    iget-object p0, p0, Lkrb;->a:Ljava/lang/Object;

    .line 279
    .line 280
    check-cast p0, Lnod;

    .line 281
    .line 282
    iget v0, p0, Lnod;->e:I

    .line 283
    .line 284
    check-cast p1, Lcom/google/android/libraries/inputmethod/companionwidget/tooltip/WidgetTooltipView;

    .line 285
    .line 286
    invoke-virtual {p1, v0}, Lcom/google/android/libraries/inputmethod/companionwidget/tooltip/WidgetTooltipView;->b(I)V

    .line 287
    .line 288
    .line 289
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/companionwidget/tooltip/WidgetTooltipView;->getContext()Landroid/content/Context;

    .line 290
    .line 291
    .line 292
    move-result-object v0

    .line 293
    invoke-virtual {p0, v0}, Lnod;->b(Landroid/content/Context;)Ljava/lang/CharSequence;

    .line 294
    .line 295
    .line 296
    move-result-object v0

    .line 297
    invoke-virtual {p1, v0}, Lcom/google/android/libraries/inputmethod/companionwidget/tooltip/WidgetTooltipView;->c(Ljava/lang/CharSequence;)V

    .line 298
    .line 299
    .line 300
    iget v0, p0, Lnod;->f:I

    .line 301
    .line 302
    invoke-virtual {p1, v0}, Lcom/google/android/libraries/inputmethod/companionwidget/tooltip/WidgetTooltipView;->e(I)V

    .line 303
    .line 304
    .line 305
    iget-object v0, p0, Lnod;->h:Ljava/lang/Runnable;

    .line 306
    .line 307
    invoke-virtual {p1, v0}, Lcom/google/android/libraries/inputmethod/companionwidget/tooltip/WidgetTooltipView;->f(Ljava/lang/Runnable;)V

    .line 308
    .line 309
    .line 310
    iget v0, p0, Lnod;->i:I

    .line 311
    .line 312
    invoke-virtual {p1, v0}, Lcom/google/android/libraries/inputmethod/companionwidget/tooltip/WidgetTooltipView;->d(I)V

    .line 313
    .line 314
    .line 315
    iget-object v0, p1, Lcom/google/android/libraries/inputmethod/companionwidget/tooltip/WidgetTooltipView;->b:Landroid/widget/TextView;

    .line 316
    .line 317
    if-eqz v0, :cond_2

    .line 318
    .line 319
    iget-object v1, p0, Lnod;->k:Ljava/lang/Runnable;

    .line 320
    .line 321
    if-eqz v1, :cond_1

    .line 322
    .line 323
    new-instance v2, Lkhb;

    .line 324
    .line 325
    const/16 v3, 0xe

    .line 326
    .line 327
    invoke-direct {v2, v1, v3}, Lkhb;-><init>(Ljava/lang/Object;I)V

    .line 328
    .line 329
    .line 330
    goto :goto_0

    .line 331
    :cond_1
    const/4 v2, 0x0

    .line 332
    :goto_0
    invoke-virtual {v0, v2}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 333
    .line 334
    .line 335
    :cond_2
    iget-object v0, p0, Lnod;->d:Landroid/view/View;

    .line 336
    .line 337
    invoke-virtual {p1, v0}, Lcom/google/android/libraries/inputmethod/companionwidget/tooltip/WidgetTooltipView;->a(Landroid/view/View;)V

    .line 338
    .line 339
    .line 340
    iget-boolean v0, p0, Lnod;->g:Z

    .line 341
    .line 342
    if-eqz v0, :cond_3

    .line 343
    .line 344
    iget-object v0, p1, Lcom/google/android/libraries/inputmethod/companionwidget/tooltip/WidgetTooltipView;->a:Landroid/widget/TextView;

    .line 345
    .line 346
    invoke-static {v0}, Lswa;->m(Landroid/widget/TextView;)V

    .line 347
    .line 348
    .line 349
    :cond_3
    iget-boolean v0, p0, Lnod;->j:Z

    .line 350
    .line 351
    if-eqz v0, :cond_4

    .line 352
    .line 353
    iget-object v0, p1, Lcom/google/android/libraries/inputmethod/companionwidget/tooltip/WidgetTooltipView;->b:Landroid/widget/TextView;

    .line 354
    .line 355
    invoke-static {v0}, Lswa;->m(Landroid/widget/TextView;)V

    .line 356
    .line 357
    .line 358
    :cond_4
    iget v0, p0, Lnod;->q:I

    .line 359
    .line 360
    if-eqz v0, :cond_5

    .line 361
    .line 362
    invoke-virtual {p1, v0}, Lcom/google/android/libraries/inputmethod/companionwidget/tooltip/WidgetTooltipView;->findViewById(I)Landroid/view/View;

    .line 363
    .line 364
    .line 365
    move-result-object v0

    .line 366
    if-eqz v0, :cond_5

    .line 367
    .line 368
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/companionwidget/tooltip/WidgetTooltipView;->getContext()Landroid/content/Context;

    .line 369
    .line 370
    .line 371
    move-result-object p1

    .line 372
    invoke-virtual {p0, p1}, Lnod;->b(Landroid/content/Context;)Ljava/lang/CharSequence;

    .line 373
    .line 374
    .line 375
    move-result-object p0

    .line 376
    invoke-virtual {v0, p0}, Landroid/view/View;->setContentDescription(Ljava/lang/CharSequence;)V

    .line 377
    .line 378
    .line 379
    goto :goto_1

    .line 380
    :pswitch_9
    new-instance v0, Landroid/graphics/Rect;

    .line 381
    .line 382
    invoke-direct {v0}, Landroid/graphics/Rect;-><init>()V

    .line 383
    .line 384
    .line 385
    invoke-static {v0}, Ltsh;->A(Landroid/graphics/Rect;)V

    .line 386
    .line 387
    .line 388
    check-cast p1, Lcom/google/android/libraries/inputmethod/widgets/BubbleHintView;

    .line 389
    .line 390
    iget-object p0, p0, Lkrb;->a:Ljava/lang/Object;

    .line 391
    .line 392
    check-cast p0, Landroid/view/View;

    .line 393
    .line 394
    invoke-virtual {p1, p0, v0}, Lcom/google/android/libraries/inputmethod/widgets/BubbleHintView;->b(Landroid/view/View;Landroid/graphics/Rect;)V

    .line 395
    .line 396
    .line 397
    goto :goto_1

    .line 398
    :pswitch_a
    iget-object p0, p0, Lkrb;->a:Ljava/lang/Object;

    .line 399
    .line 400
    check-cast p0, Lmws;

    .line 401
    .line 402
    invoke-virtual {p0, p1}, Lmws;->c(Landroid/view/View;)V

    .line 403
    .line 404
    .line 405
    goto :goto_1

    .line 406
    :pswitch_b
    new-instance v0, Loza;

    .line 407
    .line 408
    invoke-direct {v0}, Loza;-><init>()V

    .line 409
    .line 410
    .line 411
    const v1, 0x7f14169f

    .line 412
    .line 413
    .line 414
    iput v1, v0, Loza;->b:I

    .line 415
    .line 416
    new-instance v1, Ljxq;

    .line 417
    .line 418
    iget-object p0, p0, Lkrb;->a:Ljava/lang/Object;

    .line 419
    .line 420
    const/16 v2, 0xd

    .line 421
    .line 422
    invoke-direct {v1, p0, p1, v2}, Ljxq;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 423
    .line 424
    .line 425
    iput-object v1, v0, Loza;->i:Landroid/view/View$OnClickListener;

    .line 426
    .line 427
    invoke-virtual {v0, p1}, Loza;->a(Landroid/view/View;)V

    .line 428
    .line 429
    .line 430
    goto :goto_1

    .line 431
    :pswitch_c
    invoke-virtual {p1}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 432
    .line 433
    .line 434
    move-result-object v0

    .line 435
    new-instance v1, Loza;

    .line 436
    .line 437
    invoke-direct {v1}, Loza;-><init>()V

    .line 438
    .line 439
    .line 440
    const v4, 0x7f1416b0

    .line 441
    .line 442
    .line 443
    iput v4, v1, Loza;->b:I

    .line 444
    .line 445
    new-instance v4, Ljxq;

    .line 446
    .line 447
    iget-object p0, p0, Lkrb;->a:Ljava/lang/Object;

    .line 448
    .line 449
    invoke-direct {v4, p0, v0, v2}, Ljxq;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 450
    .line 451
    .line 452
    invoke-virtual {v1, v3, v4}, Loza;->b(ILandroid/view/View$OnClickListener;)V

    .line 453
    .line 454
    .line 455
    new-instance v2, Ljxq;

    .line 456
    .line 457
    const/16 v3, 0xc

    .line 458
    .line 459
    invoke-direct {v2, p0, v0, v3}, Ljxq;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 460
    .line 461
    .line 462
    iput-object v2, v1, Loza;->g:Landroid/view/View$OnClickListener;

    .line 463
    .line 464
    const p0, 0x7f141696

    .line 465
    .line 466
    .line 467
    invoke-virtual {v0, p0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 468
    .line 469
    .line 470
    move-result-object p0

    .line 471
    iput-object p0, v1, Loza;->h:Ljava/lang/CharSequence;

    .line 472
    .line 473
    invoke-virtual {v1, p1}, Loza;->a(Landroid/view/View;)V

    .line 474
    .line 475
    .line 476
    :cond_5
    :goto_1
    return-void

    .line 477
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_c
        :pswitch_b
        :pswitch_a
        :pswitch_9
        :pswitch_8
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method
