.class public final synthetic Lftq;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/concurrent/Callable;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;

.field public final synthetic c:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p4, p0, Lftq;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lftq;->a:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Lftq;->b:Ljava/lang/Object;

    .line 9
    .line 10
    iput-object p3, p0, Lftq;->c:Ljava/lang/Object;

    .line 11
    .line 12
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[B)V
    .locals 0

    .line 13
    iput p4, p0, Lftq;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lftq;->a:Ljava/lang/Object;

    iput-object p2, p0, Lftq;->c:Ljava/lang/Object;

    iput-object p3, p0, Lftq;->b:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[C)V
    .locals 0

    .line 14
    iput p4, p0, Lftq;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lftq;->c:Ljava/lang/Object;

    iput-object p2, p0, Lftq;->a:Ljava/lang/Object;

    iput-object p3, p0, Lftq;->b:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[S)V
    .locals 0

    .line 15
    iput p4, p0, Lftq;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lftq;->b:Ljava/lang/Object;

    iput-object p2, p0, Lftq;->a:Ljava/lang/Object;

    iput-object p3, p0, Lftq;->c:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final call()Ljava/lang/Object;
    .locals 14

    .line 1
    iget v0, p0, Lftq;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x7

    .line 4
    const/4 v2, 0x4

    .line 5
    const/4 v3, 0x3

    .line 6
    const/4 v4, 0x0

    .line 7
    const/4 v5, 0x1

    .line 8
    const/4 v6, 0x0

    .line 9
    packed-switch v0, :pswitch_data_0

    .line 10
    .line 11
    .line 12
    iget-object v0, p0, Lftq;->b:Ljava/lang/Object;

    .line 13
    .line 14
    new-instance v1, Lysi;

    .line 15
    .line 16
    iget-object v2, p0, Lftq;->c:Ljava/lang/Object;

    .line 17
    .line 18
    const/4 v3, 0x2

    .line 19
    invoke-direct {v1, v2, v0, v3, v6}, Lysi;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 20
    .line 21
    .line 22
    iget-object p0, p0, Lftq;->a:Ljava/lang/Object;

    .line 23
    .line 24
    check-cast p0, Lysm;

    .line 25
    .line 26
    iget-object p0, p0, Lysm;->a:Ljava/util/concurrent/ExecutorService;

    .line 27
    .line 28
    invoke-interface {p0, v1}, Ljava/util/concurrent/ExecutorService;->submit(Ljava/lang/Runnable;)Ljava/util/concurrent/Future;

    .line 29
    .line 30
    .line 31
    move-result-object v6

    .line 32
    return-object v6

    .line 33
    :pswitch_0
    iget-object v0, p0, Lftq;->c:Ljava/lang/Object;

    .line 34
    .line 35
    iget-object v1, p0, Lftq;->a:Ljava/lang/Object;

    .line 36
    .line 37
    iget-object p0, p0, Lftq;->b:Ljava/lang/Object;

    .line 38
    .line 39
    check-cast p0, Lylb;

    .line 40
    .line 41
    iget-object p0, p0, Lylb;->b:Ljava/lang/Object;

    .line 42
    .line 43
    check-cast p0, Lysr;

    .line 44
    .line 45
    check-cast v1, Landroid/net/Uri;

    .line 46
    .line 47
    invoke-virtual {p0, v1, v0}, Lysr;->i(Landroid/net/Uri;Lvmj;)Ljava/lang/Object;

    .line 48
    .line 49
    .line 50
    move-result-object v6

    .line 51
    return-object v6

    .line 52
    :pswitch_1
    sget-object v0, Lpfp;->a:Lxhg;

    .line 53
    .line 54
    sget-object v0, Lpfu;->b:Locc;

    .line 55
    .line 56
    const-string v1, "commitContent(...)"

    .line 57
    .line 58
    invoke-virtual {v0, v1}, Locc;->a(Ljava/lang/String;)V

    .line 59
    .line 60
    .line 61
    iget-object v0, p0, Lftq;->c:Ljava/lang/Object;

    .line 62
    .line 63
    check-cast v0, Lcdy;

    .line 64
    .line 65
    invoke-virtual {v0}, Lcdy;->f()Ljava/lang/Object;

    .line 66
    .line 67
    .line 68
    move-result-object v0

    .line 69
    iget-object p0, p0, Lftq;->b:Ljava/lang/Object;

    .line 70
    .line 71
    invoke-static {v0}, Lgx$$ExternalSyntheticApiModelOutline1;->m(Ljava/lang/Object;)Landroid/view/inputmethod/InputContentInfo;

    .line 72
    .line 73
    .line 74
    move-result-object v0

    .line 75
    invoke-static {p0, v0, v5, v6}, Lgx$$ExternalSyntheticApiModelOutline1;->m(Landroid/view/inputmethod/InputConnection;Landroid/view/inputmethod/InputContentInfo;ILandroid/os/Bundle;)Z

    .line 76
    .line 77
    .line 78
    move-result p0

    .line 79
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 80
    .line 81
    .line 82
    move-result-object v6

    .line 83
    return-object v6

    .line 84
    :pswitch_2
    iget-object v0, p0, Lftq;->a:Ljava/lang/Object;

    .line 85
    .line 86
    iget-object v1, p0, Lftq;->c:Ljava/lang/Object;

    .line 87
    .line 88
    check-cast v1, Loin;

    .line 89
    .line 90
    iget-object v2, v1, Loin;->b:Landroid/text/TextPaint;

    .line 91
    .line 92
    check-cast v0, Landroid/graphics/Paint;

    .line 93
    .line 94
    invoke-virtual {v2, v0}, Landroid/text/TextPaint;->set(Landroid/graphics/Paint;)V

    .line 95
    .line 96
    .line 97
    sget-object v0, Lohu;->instance:Lohu;

    .line 98
    .line 99
    iget-object v3, v0, Lohu;->i:Lohs;

    .line 100
    .line 101
    invoke-virtual {v0}, Lohu;->i()Z

    .line 102
    .line 103
    .line 104
    move-result v5

    .line 105
    iget-object p0, p0, Lftq;->b:Ljava/lang/Object;

    .line 106
    .line 107
    check-cast p0, Loij;

    .line 108
    .line 109
    iget-object v7, p0, Loij;->b:Ljava/lang/String;

    .line 110
    .line 111
    if-eqz v5, :cond_0

    .line 112
    .line 113
    invoke-virtual {v3}, Lohs;->b()Z

    .line 114
    .line 115
    .line 116
    move-result v5

    .line 117
    if-eqz v5, :cond_0

    .line 118
    .line 119
    invoke-interface {v7}, Ljava/lang/CharSequence;->length()I

    .line 120
    .line 121
    .line 122
    move-result v5

    .line 123
    iget-boolean v3, v3, Lohs;->c:Z

    .line 124
    .line 125
    invoke-virtual {v0, v7, v5, v5, v3}, Lohu;->j(Ljava/lang/CharSequence;IIZ)Ljava/lang/CharSequence;

    .line 126
    .line 127
    .line 128
    move-result-object v7

    .line 129
    :cond_0
    instance-of v0, v7, Landroid/text/Spanned;

    .line 130
    .line 131
    if-eqz v0, :cond_4

    .line 132
    .line 133
    iget-object v0, v1, Loin;->g:Landroid/graphics/Typeface;

    .line 134
    .line 135
    if-eqz v0, :cond_1

    .line 136
    .line 137
    invoke-virtual {v2, v0}, Landroid/text/TextPaint;->setTypeface(Landroid/graphics/Typeface;)Landroid/graphics/Typeface;

    .line 138
    .line 139
    .line 140
    :cond_1
    invoke-static {v7, v2}, Loin;->c(Ljava/lang/CharSequence;Landroid/text/TextPaint;)Landroid/text/StaticLayout;

    .line 141
    .line 142
    .line 143
    move-result-object v0

    .line 144
    invoke-virtual {v0}, Landroid/text/StaticLayout;->getWidth()I

    .line 145
    .line 146
    .line 147
    move-result v3

    .line 148
    invoke-virtual {v0}, Landroid/text/StaticLayout;->getHeight()I

    .line 149
    .line 150
    .line 151
    move-result v4

    .line 152
    iget v5, p0, Loij;->c:I

    .line 153
    .line 154
    int-to-float v8, v3

    .line 155
    invoke-static {v5, v8}, Loin;->b(IF)I

    .line 156
    .line 157
    .line 158
    move-result v8

    .line 159
    iget v9, p0, Loij;->d:I

    .line 160
    .line 161
    int-to-float v10, v4

    .line 162
    invoke-static {v9, v10}, Loin;->b(IF)I

    .line 163
    .line 164
    .line 165
    move-result v10

    .line 166
    invoke-virtual {v2}, Landroid/text/TextPaint;->getTextSize()F

    .line 167
    .line 168
    .line 169
    move-result v11

    .line 170
    :goto_0
    iget v12, v1, Loin;->e:F

    .line 171
    .line 172
    cmpl-float v12, v11, v12

    .line 173
    .line 174
    if-lez v12, :cond_3

    .line 175
    .line 176
    if-gt v3, v8, :cond_2

    .line 177
    .line 178
    if-le v4, v10, :cond_3

    .line 179
    .line 180
    :cond_2
    int-to-float v0, v8

    .line 181
    int-to-float v3, v3

    .line 182
    int-to-float v8, v10

    .line 183
    int-to-float v4, v4

    .line 184
    div-float/2addr v0, v3

    .line 185
    div-float/2addr v8, v4

    .line 186
    invoke-static {v0, v8}, Ljava/lang/Math;->min(FF)F

    .line 187
    .line 188
    .line 189
    move-result v0

    .line 190
    invoke-virtual {v1, v11, v0}, Loin;->a(FF)F

    .line 191
    .line 192
    .line 193
    move-result v11

    .line 194
    invoke-virtual {v2, v11}, Landroid/text/TextPaint;->setTextSize(F)V

    .line 195
    .line 196
    .line 197
    invoke-static {v7, v2}, Loin;->c(Ljava/lang/CharSequence;Landroid/text/TextPaint;)Landroid/text/StaticLayout;

    .line 198
    .line 199
    .line 200
    move-result-object v0

    .line 201
    invoke-virtual {v0}, Landroid/text/StaticLayout;->getWidth()I

    .line 202
    .line 203
    .line 204
    move-result v3

    .line 205
    invoke-virtual {v0}, Landroid/text/StaticLayout;->getHeight()I

    .line 206
    .line 207
    .line 208
    move-result v4

    .line 209
    int-to-float v8, v3

    .line 210
    invoke-static {v5, v8}, Loin;->b(IF)I

    .line 211
    .line 212
    .line 213
    move-result v8

    .line 214
    int-to-float v10, v4

    .line 215
    invoke-static {v9, v10}, Loin;->b(IF)I

    .line 216
    .line 217
    .line 218
    move-result v10

    .line 219
    goto :goto_0

    .line 220
    :cond_3
    iget-object v2, v1, Loin;->d:Ldys;

    .line 221
    .line 222
    sget-object v3, Landroid/graphics/Bitmap$Config;->ARGB_8888:Landroid/graphics/Bitmap$Config;

    .line 223
    .line 224
    invoke-interface {v2, v8, v10, v3}, Ldys;->a(IILandroid/graphics/Bitmap$Config;)Landroid/graphics/Bitmap;

    .line 225
    .line 226
    .line 227
    move-result-object v2

    .line 228
    iget-object v3, v1, Loin;->a:Landroid/graphics/Canvas;

    .line 229
    .line 230
    invoke-virtual {v3, v2}, Landroid/graphics/Canvas;->setBitmap(Landroid/graphics/Bitmap;)V

    .line 231
    .line 232
    .line 233
    invoke-virtual {v0, v3}, Landroid/text/StaticLayout;->draw(Landroid/graphics/Canvas;)V

    .line 234
    .line 235
    .line 236
    invoke-virtual {v3, v6}, Landroid/graphics/Canvas;->setBitmap(Landroid/graphics/Bitmap;)V

    .line 237
    .line 238
    .line 239
    iput v8, v1, Loin;->h:I

    .line 240
    .line 241
    new-instance v6, Loil;

    .line 242
    .line 243
    invoke-direct {v6, p0, v2}, Loil;-><init>(Loij;Landroid/graphics/Bitmap;)V

    .line 244
    .line 245
    .line 246
    return-object v6

    .line 247
    :cond_4
    sget-object v0, Landroid/graphics/Paint$Align;->LEFT:Landroid/graphics/Paint$Align;

    .line 248
    .line 249
    invoke-virtual {v2, v0}, Landroid/text/TextPaint;->setTextAlign(Landroid/graphics/Paint$Align;)V

    .line 250
    .line 251
    .line 252
    invoke-interface {v7}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 253
    .line 254
    .line 255
    move-result-object v0

    .line 256
    invoke-virtual {v0}, Ljava/lang/String;->length()I

    .line 257
    .line 258
    .line 259
    move-result v3

    .line 260
    iget-object v5, v1, Loin;->f:Landroid/graphics/Rect;

    .line 261
    .line 262
    invoke-virtual {v2, v0, v4, v3, v5}, Landroid/text/TextPaint;->getTextBounds(Ljava/lang/String;IILandroid/graphics/Rect;)V

    .line 263
    .line 264
    .line 265
    iget v3, p0, Loij;->c:I

    .line 266
    .line 267
    invoke-virtual {v5}, Landroid/graphics/Rect;->width()I

    .line 268
    .line 269
    .line 270
    move-result v7

    .line 271
    int-to-float v8, v7

    .line 272
    invoke-virtual {v5}, Landroid/graphics/Rect;->height()I

    .line 273
    .line 274
    .line 275
    move-result v9

    .line 276
    invoke-static {v3, v8}, Loin;->b(IF)I

    .line 277
    .line 278
    .line 279
    move-result v8

    .line 280
    iget v10, p0, Loij;->d:I

    .line 281
    .line 282
    int-to-float v11, v9

    .line 283
    invoke-static {v10, v11}, Loin;->b(IF)I

    .line 284
    .line 285
    .line 286
    move-result v11

    .line 287
    invoke-virtual {v2}, Landroid/text/TextPaint;->getTextSize()F

    .line 288
    .line 289
    .line 290
    move-result v12

    .line 291
    :goto_1
    iget v13, v1, Loin;->e:F

    .line 292
    .line 293
    cmpl-float v13, v12, v13

    .line 294
    .line 295
    if-lez v13, :cond_6

    .line 296
    .line 297
    if-gt v7, v8, :cond_5

    .line 298
    .line 299
    if-le v9, v11, :cond_6

    .line 300
    .line 301
    :cond_5
    invoke-static {}, Loin;->d()V

    .line 302
    .line 303
    .line 304
    int-to-float v8, v8

    .line 305
    int-to-float v7, v7

    .line 306
    int-to-float v11, v11

    .line 307
    int-to-float v9, v9

    .line 308
    div-float/2addr v8, v7

    .line 309
    div-float/2addr v11, v9

    .line 310
    invoke-static {v8, v11}, Ljava/lang/Math;->min(FF)F

    .line 311
    .line 312
    .line 313
    move-result v7

    .line 314
    invoke-virtual {v1, v12, v7}, Loin;->a(FF)F

    .line 315
    .line 316
    .line 317
    move-result v12

    .line 318
    invoke-virtual {v2, v12}, Landroid/text/TextPaint;->setTextSize(F)V

    .line 319
    .line 320
    .line 321
    invoke-virtual {v0}, Ljava/lang/String;->length()I

    .line 322
    .line 323
    .line 324
    move-result v7

    .line 325
    invoke-virtual {v2, v0, v4, v7, v5}, Landroid/text/TextPaint;->getTextBounds(Ljava/lang/String;IILandroid/graphics/Rect;)V

    .line 326
    .line 327
    .line 328
    invoke-virtual {v5}, Landroid/graphics/Rect;->width()I

    .line 329
    .line 330
    .line 331
    move-result v7

    .line 332
    invoke-virtual {v5}, Landroid/graphics/Rect;->height()I

    .line 333
    .line 334
    .line 335
    move-result v9

    .line 336
    int-to-float v8, v7

    .line 337
    invoke-static {v3, v8}, Loin;->b(IF)I

    .line 338
    .line 339
    .line 340
    move-result v8

    .line 341
    int-to-float v11, v9

    .line 342
    invoke-static {v10, v11}, Loin;->b(IF)I

    .line 343
    .line 344
    .line 345
    move-result v11

    .line 346
    goto :goto_1

    .line 347
    :cond_6
    int-to-float v3, v8

    .line 348
    const/high16 v4, 0x40000000    # 2.0f

    .line 349
    .line 350
    div-float/2addr v3, v4

    .line 351
    invoke-virtual {v5}, Landroid/graphics/Rect;->exactCenterX()F

    .line 352
    .line 353
    .line 354
    move-result v7

    .line 355
    sub-float/2addr v3, v7

    .line 356
    int-to-float v7, v11

    .line 357
    div-float/2addr v7, v4

    .line 358
    invoke-virtual {v5}, Landroid/graphics/Rect;->exactCenterY()F

    .line 359
    .line 360
    .line 361
    move-result v4

    .line 362
    sub-float/2addr v7, v4

    .line 363
    invoke-static {}, Loin;->d()V

    .line 364
    .line 365
    .line 366
    iget-object v4, v1, Loin;->d:Ldys;

    .line 367
    .line 368
    sget-object v5, Landroid/graphics/Bitmap$Config;->ARGB_8888:Landroid/graphics/Bitmap$Config;

    .line 369
    .line 370
    invoke-interface {v4, v8, v11, v5}, Ldys;->a(IILandroid/graphics/Bitmap$Config;)Landroid/graphics/Bitmap;

    .line 371
    .line 372
    .line 373
    move-result-object v4

    .line 374
    iget-object v5, v1, Loin;->a:Landroid/graphics/Canvas;

    .line 375
    .line 376
    invoke-virtual {v5, v4}, Landroid/graphics/Canvas;->setBitmap(Landroid/graphics/Bitmap;)V

    .line 377
    .line 378
    .line 379
    invoke-virtual {v5, v0, v3, v7, v2}, Landroid/graphics/Canvas;->drawText(Ljava/lang/String;FFLandroid/graphics/Paint;)V

    .line 380
    .line 381
    .line 382
    invoke-virtual {v5, v6}, Landroid/graphics/Canvas;->setBitmap(Landroid/graphics/Bitmap;)V

    .line 383
    .line 384
    .line 385
    iput v8, v1, Loin;->h:I

    .line 386
    .line 387
    new-instance v6, Loil;

    .line 388
    .line 389
    invoke-direct {v6, p0, v4}, Loil;-><init>(Loij;Landroid/graphics/Bitmap;)V

    .line 390
    .line 391
    .line 392
    return-object v6

    .line 393
    :pswitch_3
    iget-object v0, p0, Lftq;->a:Ljava/lang/Object;

    .line 394
    .line 395
    check-cast v0, Lmox;

    .line 396
    .line 397
    iget v1, v0, Lmox;->d:I

    .line 398
    .line 399
    iget-object v2, v0, Lmox;->f:Lyco;

    .line 400
    .line 401
    if-eqz v1, :cond_7

    .line 402
    .line 403
    iget v3, v0, Lmox;->e:I

    .line 404
    .line 405
    const/16 v7, 0x1f40

    .line 406
    .line 407
    if-lt v3, v7, :cond_7

    .line 408
    .line 409
    const v7, 0x5dc00

    .line 410
    .line 411
    .line 412
    if-gt v3, v7, :cond_7

    .line 413
    .line 414
    shl-int/2addr v1, v5

    .line 415
    div-int/lit16 v3, v3, 0x3e8

    .line 416
    .line 417
    mul-int/2addr v1, v3

    .line 418
    mul-int/lit8 v4, v1, 0xa

    .line 419
    .line 420
    goto :goto_2

    .line 421
    :cond_7
    sget-object v1, Lmox;->a:Lxhg;

    .line 422
    .line 423
    invoke-virtual {v1}, Lxgw;->c()Lxhu;

    .line 424
    .line 425
    .line 426
    move-result-object v1

    .line 427
    check-cast v1, Lxhd;

    .line 428
    .line 429
    const-string v3, "com/google/android/libraries/assistant/soda/SodaAudioPusher"

    .line 430
    .line 431
    const-string v5, "getAudioReadSize"

    .line 432
    .line 433
    const/16 v7, 0x45

    .line 434
    .line 435
    const-string v8, "SodaAudioPusher.java"

    .line 436
    .line 437
    invoke-interface {v1, v3, v5, v7, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 438
    .line 439
    .line 440
    move-result-object v1

    .line 441
    check-cast v1, Lxhd;

    .line 442
    .line 443
    const-string v3, "Incorrect Format set"

    .line 444
    .line 445
    invoke-interface {v1, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 446
    .line 447
    .line 448
    :goto_2
    iget-object v0, v0, Lmox;->c:Lcom/google/android/libraries/assistant/soda/Soda;

    .line 449
    .line 450
    iget-object p0, p0, Lftq;->c:Ljava/lang/Object;

    .line 451
    .line 452
    check-cast p0, Ljava/io/InputStream;

    .line 453
    .line 454
    invoke-static {v0, p0, v2, v4}, Lmox;->b(Lcom/google/android/libraries/assistant/soda/Soda;Ljava/io/InputStream;Lyco;I)V

    .line 455
    .line 456
    .line 457
    return-object v6

    .line 458
    :pswitch_4
    iget-object v0, p0, Lftq;->a:Ljava/lang/Object;

    .line 459
    .line 460
    check-cast v0, Lmny;

    .line 461
    .line 462
    iget-object v1, v0, Lmny;->e:Lmnv;

    .line 463
    .line 464
    iget-object v2, p0, Lftq;->c:Ljava/lang/Object;

    .line 465
    .line 466
    iget-object p0, p0, Lftq;->b:Ljava/lang/Object;

    .line 467
    .line 468
    check-cast p0, Lmoa;

    .line 469
    .line 470
    check-cast v2, Lnyp;

    .line 471
    .line 472
    invoke-virtual {v0, p0, v2, v1}, Lmny;->b(Lmoa;Lnyp;Lmnv;)Lmnx;

    .line 473
    .line 474
    .line 475
    move-result-object v6

    .line 476
    return-object v6

    .line 477
    :pswitch_5
    iget-object v0, p0, Lftq;->b:Ljava/lang/Object;

    .line 478
    .line 479
    iget-object v1, p0, Lftq;->a:Ljava/lang/Object;

    .line 480
    .line 481
    iget-object p0, p0, Lftq;->c:Ljava/lang/Object;

    .line 482
    .line 483
    check-cast p0, Lrig;

    .line 484
    .line 485
    check-cast v1, Landroid/content/Context;

    .line 486
    .line 487
    check-cast v0, Lldi;

    .line 488
    .line 489
    invoke-virtual {p0, v1, v0}, Lrig;->k(Landroid/content/Context;Lldi;)Z

    .line 490
    .line 491
    .line 492
    move-result p0

    .line 493
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 494
    .line 495
    .line 496
    move-result-object v6

    .line 497
    return-object v6

    .line 498
    :pswitch_6
    iget-object v0, p0, Lftq;->b:Ljava/lang/Object;

    .line 499
    .line 500
    check-cast v0, Lorm;

    .line 501
    .line 502
    invoke-virtual {v0}, Lorm;->y()Ljava/lang/Object;

    .line 503
    .line 504
    .line 505
    move-result-object v0

    .line 506
    check-cast v0, Lwyx;

    .line 507
    .line 508
    iget-object v1, p0, Lftq;->c:Ljava/lang/Object;

    .line 509
    .line 510
    check-cast v1, Lorm;

    .line 511
    .line 512
    invoke-virtual {v1}, Lorm;->y()Ljava/lang/Object;

    .line 513
    .line 514
    .line 515
    move-result-object v1

    .line 516
    check-cast v1, Lhbc;

    .line 517
    .line 518
    sget-object v2, Lhbm;->a:Lhbm;

    .line 519
    .line 520
    new-instance v2, Lhbl;

    .line 521
    .line 522
    invoke-direct {v2}, Lhbl;-><init>()V

    .line 523
    .line 524
    .line 525
    iget-object p0, p0, Lftq;->a:Ljava/lang/Object;

    .line 526
    .line 527
    check-cast p0, Ljty;

    .line 528
    .line 529
    iget-object v3, p0, Ljty;->h:Ldis;

    .line 530
    .line 531
    invoke-virtual {v2, v0, v3}, Lhbl;->i(Ljava/util/List;Ldis;)V

    .line 532
    .line 533
    .line 534
    iget-object v0, v1, Lhbc;->b:Lwrk;

    .line 535
    .line 536
    iget-object p0, p0, Ljty;->d:Ljrt;

    .line 537
    .line 538
    invoke-virtual {p0, v0}, Ljrt;->d(Lwrk;)Z

    .line 539
    .line 540
    .line 541
    move-result p0

    .line 542
    invoke-virtual {v2, p0}, Lhbl;->g(Z)V

    .line 543
    .line 544
    .line 545
    invoke-virtual {v2, v0}, Lhbl;->f(Lwrk;)V

    .line 546
    .line 547
    .line 548
    iget-object p0, v1, Lhbc;->c:Lwrk;

    .line 549
    .line 550
    invoke-virtual {v2, p0}, Lhbl;->e(Lwrk;)V

    .line 551
    .line 552
    .line 553
    invoke-virtual {v2}, Lhbl;->a()Lhbm;

    .line 554
    .line 555
    .line 556
    move-result-object v6

    .line 557
    return-object v6

    .line 558
    :pswitch_7
    iget-object v0, p0, Lftq;->b:Ljava/lang/Object;

    .line 559
    .line 560
    check-cast v0, Lorm;

    .line 561
    .line 562
    invoke-virtual {v0}, Lorm;->y()Ljava/lang/Object;

    .line 563
    .line 564
    .line 565
    move-result-object v0

    .line 566
    check-cast v0, Lwyx;

    .line 567
    .line 568
    iget-object v1, p0, Lftq;->c:Ljava/lang/Object;

    .line 569
    .line 570
    check-cast v1, Lorm;

    .line 571
    .line 572
    invoke-virtual {v1}, Lorm;->y()Ljava/lang/Object;

    .line 573
    .line 574
    .line 575
    move-result-object v1

    .line 576
    check-cast v1, Lhbc;

    .line 577
    .line 578
    new-instance v3, Lwys;

    .line 579
    .line 580
    invoke-direct {v3, v2}, Lwym;-><init>(I)V

    .line 581
    .line 582
    .line 583
    invoke-virtual {v3, v0}, Lwys;->j(Ljava/lang/Iterable;)V

    .line 584
    .line 585
    .line 586
    sget-object v0, Lhbm;->a:Lhbm;

    .line 587
    .line 588
    new-instance v0, Lhbl;

    .line 589
    .line 590
    invoke-direct {v0}, Lhbl;-><init>()V

    .line 591
    .line 592
    .line 593
    iget-object v2, v1, Lhbc;->b:Lwrk;

    .line 594
    .line 595
    iget-object p0, p0, Lftq;->a:Ljava/lang/Object;

    .line 596
    .line 597
    check-cast p0, Ljte;

    .line 598
    .line 599
    iget-object v4, p0, Ljte;->e:Ljrt;

    .line 600
    .line 601
    invoke-virtual {v4, v2}, Ljrt;->d(Lwrk;)Z

    .line 602
    .line 603
    .line 604
    move-result v4

    .line 605
    invoke-virtual {v0, v4}, Lhbl;->g(Z)V

    .line 606
    .line 607
    .line 608
    invoke-virtual {v0, v2}, Lhbl;->f(Lwrk;)V

    .line 609
    .line 610
    .line 611
    iget-object v1, v1, Lhbc;->c:Lwrk;

    .line 612
    .line 613
    invoke-virtual {v0, v1}, Lhbl;->e(Lwrk;)V

    .line 614
    .line 615
    .line 616
    invoke-virtual {v3}, Lwys;->g()Lwyx;

    .line 617
    .line 618
    .line 619
    move-result-object v1

    .line 620
    iget-object p0, p0, Ljte;->i:Ldis;

    .line 621
    .line 622
    invoke-virtual {v0, v1, p0}, Lhbl;->i(Ljava/util/List;Ldis;)V

    .line 623
    .line 624
    .line 625
    invoke-virtual {v0}, Lhbl;->a()Lhbm;

    .line 626
    .line 627
    .line 628
    move-result-object v6

    .line 629
    return-object v6

    .line 630
    :pswitch_8
    iget-object v0, p0, Lftq;->b:Ljava/lang/Object;

    .line 631
    .line 632
    invoke-static {v0}, Lxku;->as(Ljava/util/concurrent/Future;)Ljava/lang/Object;

    .line 633
    .line 634
    .line 635
    move-result-object v0

    .line 636
    check-cast v0, Lwyx;

    .line 637
    .line 638
    if-nez v0, :cond_8

    .line 639
    .line 640
    sget-object v0, Lxed;->a:Lwyx;

    .line 641
    .line 642
    :cond_8
    iget-object v2, p0, Lftq;->c:Ljava/lang/Object;

    .line 643
    .line 644
    iget-object p0, p0, Lftq;->a:Ljava/lang/Object;

    .line 645
    .line 646
    sget-object v3, Lxed;->a:Lwyx;

    .line 647
    .line 648
    check-cast v2, Lorm;

    .line 649
    .line 650
    invoke-virtual {v2, v3}, Lorm;->z(Ljava/lang/Object;)Ljava/lang/Object;

    .line 651
    .line 652
    .line 653
    move-result-object v2

    .line 654
    check-cast v2, Lwyx;

    .line 655
    .line 656
    check-cast p0, Ljfi;

    .line 657
    .line 658
    iget-object p0, p0, Ljfi;->d:Lorm;

    .line 659
    .line 660
    sget-object v3, Lxej;->a:Lxej;

    .line 661
    .line 662
    invoke-virtual {p0, v3}, Lorm;->z(Ljava/lang/Object;)Ljava/lang/Object;

    .line 663
    .line 664
    .line 665
    move-result-object p0

    .line 666
    check-cast p0, Lxaf;

    .line 667
    .line 668
    invoke-static {v2}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 669
    .line 670
    .line 671
    move-result-object v2

    .line 672
    new-instance v3, Lima;

    .line 673
    .line 674
    const/16 v4, 0x11

    .line 675
    .line 676
    invoke-direct {v3, p0, v4}, Lima;-><init>(Ljava/lang/Object;I)V

    .line 677
    .line 678
    .line 679
    invoke-interface {v2, v3}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 680
    .line 681
    .line 682
    move-result-object v2

    .line 683
    sget-object v3, Lwwd;->b:Lj$/util/stream/Collector;

    .line 684
    .line 685
    invoke-interface {v2, v3}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 686
    .line 687
    .line 688
    move-result-object v2

    .line 689
    check-cast v2, Lxaf;

    .line 690
    .line 691
    invoke-static {v0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 692
    .line 693
    .line 694
    move-result-object v0

    .line 695
    new-instance v3, Lhsr;

    .line 696
    .line 697
    invoke-direct {v3, p0, v2, v1}, Lhsr;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 698
    .line 699
    .line 700
    invoke-interface {v0, v3}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 701
    .line 702
    .line 703
    move-result-object p0

    .line 704
    sget-object v0, Lwwd;->a:Lj$/util/stream/Collector;

    .line 705
    .line 706
    invoke-interface {p0, v0}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 707
    .line 708
    .line 709
    move-result-object p0

    .line 710
    move-object v6, p0

    .line 711
    check-cast v6, Lwyx;

    .line 712
    .line 713
    return-object v6

    .line 714
    :pswitch_9
    iget-object v0, p0, Lftq;->a:Ljava/lang/Object;

    .line 715
    .line 716
    check-cast v0, Litj;

    .line 717
    .line 718
    iget-object v1, v0, Litj;->g:Ljava/util/concurrent/atomic/AtomicReference;

    .line 719
    .line 720
    iget-object v2, p0, Lftq;->c:Ljava/lang/Object;

    .line 721
    .line 722
    invoke-virtual {v1}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 723
    .line 724
    .line 725
    move-result-object v3

    .line 726
    if-eqz v3, :cond_9

    .line 727
    .line 728
    invoke-virtual {v1}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 729
    .line 730
    .line 731
    move-result-object v3

    .line 732
    check-cast v3, Lj$/util/Optional;

    .line 733
    .line 734
    invoke-virtual {v3}, Lj$/util/Optional;->isPresent()Z

    .line 735
    .line 736
    .line 737
    move-result v3

    .line 738
    if-eqz v3, :cond_9

    .line 739
    .line 740
    sget-object v3, Litj;->a:Lxhg;

    .line 741
    .line 742
    invoke-virtual {v3}, Lxgw;->b()Lxhu;

    .line 743
    .line 744
    .line 745
    move-result-object v3

    .line 746
    check-cast v3, Lxhd;

    .line 747
    .line 748
    const-string v4, "com/google/android/apps/inputmethod/libs/nga/impl/service/NgaDataShareClient"

    .line 749
    .line 750
    const-string v5, "processInputContextSnapshotInternal"

    .line 751
    .line 752
    const/16 v7, 0x178

    .line 753
    .line 754
    const-string v8, "NgaDataShareClient.java"

    .line 755
    .line 756
    invoke-interface {v3, v4, v5, v7, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 757
    .line 758
    .line 759
    move-result-object v3

    .line 760
    check-cast v3, Lxhd;

    .line 761
    .line 762
    const-string v4, "Sending inputContextBeforeClearing to correctionsController [SDG]"

    .line 763
    .line 764
    invoke-interface {v3, v4}, Lxhd;->t(Ljava/lang/String;)V

    .line 765
    .line 766
    .line 767
    iget-object v3, v0, Litj;->j:Labso;

    .line 768
    .line 769
    invoke-interface {v3}, Labso;->get()Ljava/lang/Object;

    .line 770
    .line 771
    .line 772
    move-result-object v3

    .line 773
    check-cast v3, Lcom/google/android/apps/inputmethod/libs/nga/impl/corrections/CorrectionsControllerNative;

    .line 774
    .line 775
    invoke-virtual {v1}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 776
    .line 777
    .line 778
    move-result-object v4

    .line 779
    check-cast v4, Lj$/util/Optional;

    .line 780
    .line 781
    invoke-virtual {v4}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 782
    .line 783
    .line 784
    move-result-object v4

    .line 785
    check-cast v4, Lpfx;

    .line 786
    .line 787
    sget-object v5, Labna;->k:Labna;

    .line 788
    .line 789
    move-object v7, v2

    .line 790
    check-cast v7, Ljava/lang/String;

    .line 791
    .line 792
    invoke-static {v4, v5, v7}, Litj;->h(Lpfx;Labna;Ljava/lang/String;)Labnb;

    .line 793
    .line 794
    .line 795
    move-result-object v4

    .line 796
    invoke-virtual {v0, v7}, Litj;->e(Ljava/lang/String;)Ljava/lang/String;

    .line 797
    .line 798
    .line 799
    move-result-object v5

    .line 800
    invoke-virtual {v3, v4, v5}, Lcom/google/android/apps/inputmethod/libs/nga/impl/corrections/CorrectionsControllerNative;->a(Labnb;Ljava/lang/String;)V

    .line 801
    .line 802
    .line 803
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 804
    .line 805
    .line 806
    move-result-object v3

    .line 807
    invoke-virtual {v1, v3}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 808
    .line 809
    .line 810
    :cond_9
    iget-object p0, p0, Lftq;->b:Ljava/lang/Object;

    .line 811
    .line 812
    move-object v1, p0

    .line 813
    check-cast v1, Labna;

    .line 814
    .line 815
    invoke-virtual {v0, v1}, Litj;->g(Labna;)Z

    .line 816
    .line 817
    .line 818
    move-result v3

    .line 819
    if-eqz v3, :cond_16

    .line 820
    .line 821
    invoke-virtual {v1}, Labna;->name()Ljava/lang/String;

    .line 822
    .line 823
    .line 824
    iget-object v3, v0, Litj;->j:Labso;

    .line 825
    .line 826
    invoke-interface {v3}, Labso;->get()Ljava/lang/Object;

    .line 827
    .line 828
    .line 829
    move-result-object v3

    .line 830
    check-cast v3, Lcom/google/android/apps/inputmethod/libs/nga/impl/corrections/CorrectionsControllerNative;

    .line 831
    .line 832
    iget-object v4, v0, Litj;->f:Ljava/util/concurrent/atomic/AtomicReference;

    .line 833
    .line 834
    invoke-virtual {v4}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 835
    .line 836
    .line 837
    move-result-object v4

    .line 838
    check-cast v4, Lpfx;

    .line 839
    .line 840
    move-object v5, v2

    .line 841
    check-cast v5, Ljava/lang/String;

    .line 842
    .line 843
    invoke-static {v4, v1, v5}, Litj;->h(Lpfx;Labna;Ljava/lang/String;)Labnb;

    .line 844
    .line 845
    .line 846
    move-result-object v1

    .line 847
    invoke-virtual {v0, v5}, Litj;->e(Ljava/lang/String;)Ljava/lang/String;

    .line 848
    .line 849
    .line 850
    move-result-object v4

    .line 851
    invoke-virtual {v3, v1, v4}, Lcom/google/android/apps/inputmethod/libs/nga/impl/corrections/CorrectionsControllerNative;->a(Labnb;Ljava/lang/String;)V

    .line 852
    .line 853
    .line 854
    iget-object v1, v0, Litj;->e:Ljava/util/concurrent/atomic/AtomicReference;

    .line 855
    .line 856
    invoke-virtual {v1, p0}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 857
    .line 858
    .line 859
    iget-object p0, v0, Litj;->d:Ljava/util/concurrent/atomic/AtomicReference;

    .line 860
    .line 861
    invoke-virtual {p0, v2}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 862
    .line 863
    .line 864
    return-object v6

    .line 865
    :pswitch_a
    iget-object v0, p0, Lftq;->c:Ljava/lang/Object;

    .line 866
    .line 867
    check-cast v0, Lrco;

    .line 868
    .line 869
    iget-object v0, v0, Lrco;->d:Lrqj;

    .line 870
    .line 871
    iget-object v1, p0, Lftq;->b:Ljava/lang/Object;

    .line 872
    .line 873
    check-cast v1, Lpgo;

    .line 874
    .line 875
    iget-object v1, v1, Lpgo;->b:Ljava/lang/CharSequence;

    .line 876
    .line 877
    iget-object p0, p0, Lftq;->a:Ljava/lang/Object;

    .line 878
    .line 879
    check-cast p0, Liqx;

    .line 880
    .line 881
    iget-object p0, p0, Liqx;->h:Landroid/content/Context;

    .line 882
    .line 883
    invoke-static {p0, v1, v0}, Lhpo;->c(Landroid/content/Context;Ljava/lang/CharSequence;Lrqj;)Lrqj;

    .line 884
    .line 885
    .line 886
    move-result-object v6

    .line 887
    return-object v6

    .line 888
    :pswitch_b
    iget-object v0, p0, Lftq;->c:Ljava/lang/Object;

    .line 889
    .line 890
    check-cast v0, Lrco;

    .line 891
    .line 892
    iget-object v0, v0, Lrco;->d:Lrqj;

    .line 893
    .line 894
    iget-object v1, p0, Lftq;->b:Ljava/lang/Object;

    .line 895
    .line 896
    check-cast v1, Lpgo;

    .line 897
    .line 898
    iget-object v1, v1, Lpgo;->b:Ljava/lang/CharSequence;

    .line 899
    .line 900
    iget-object p0, p0, Lftq;->a:Ljava/lang/Object;

    .line 901
    .line 902
    check-cast p0, Lhqg;

    .line 903
    .line 904
    iget-object p0, p0, Lhqg;->f:Landroid/content/Context;

    .line 905
    .line 906
    invoke-static {p0, v1, v0}, Lhpo;->c(Landroid/content/Context;Ljava/lang/CharSequence;Lrqj;)Lrqj;

    .line 907
    .line 908
    .line 909
    move-result-object v6

    .line 910
    return-object v6

    .line 911
    :pswitch_c
    iget-object v0, p0, Lftq;->b:Ljava/lang/Object;

    .line 912
    .line 913
    invoke-static {v0}, Lxku;->as(Ljava/util/concurrent/Future;)Ljava/lang/Object;

    .line 914
    .line 915
    .line 916
    move-result-object v0

    .line 917
    check-cast v0, Ljava/io/File;

    .line 918
    .line 919
    iget-object v1, p0, Lftq;->c:Ljava/lang/Object;

    .line 920
    .line 921
    invoke-static {v1}, Lxku;->as(Ljava/util/concurrent/Future;)Ljava/lang/Object;

    .line 922
    .line 923
    .line 924
    move-result-object v1

    .line 925
    check-cast v1, Ljava/io/File;

    .line 926
    .line 927
    iget-object p0, p0, Lftq;->a:Ljava/lang/Object;

    .line 928
    .line 929
    const-string v2, "MobileBertIntentClassifier.java"

    .line 930
    .line 931
    if-nez v0, :cond_a

    .line 932
    .line 933
    sget-object p0, Lcom/google/android/apps/inputmethod/libs/genaivoice/smartedit/MobileBertIntentClassifier;->a:Lxhg;

    .line 934
    .line 935
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 936
    .line 937
    .line 938
    move-result-object p0

    .line 939
    check-cast p0, Lxhd;

    .line 940
    .line 941
    const-string v0, "com/google/android/apps/inputmethod/libs/genaivoice/smartedit/MobileBertIntentClassifier"

    .line 942
    .line 943
    const-string v1, "initializeNow"

    .line 944
    .line 945
    const/16 v3, 0x8b

    .line 946
    .line 947
    invoke-interface {p0, v0, v1, v3, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 948
    .line 949
    .line 950
    move-result-object p0

    .line 951
    check-cast p0, Lxhd;

    .line 952
    .line 953
    const-string v0, "SmartEdit: Failed to download vocab file."

    .line 954
    .line 955
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 956
    .line 957
    .line 958
    sget-object v6, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 959
    .line 960
    return-object v6

    .line 961
    :cond_a
    if-nez v1, :cond_b

    .line 962
    .line 963
    sget-object p0, Lcom/google/android/apps/inputmethod/libs/genaivoice/smartedit/MobileBertIntentClassifier;->a:Lxhg;

    .line 964
    .line 965
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 966
    .line 967
    .line 968
    move-result-object p0

    .line 969
    check-cast p0, Lxhd;

    .line 970
    .line 971
    const-string v0, "com/google/android/apps/inputmethod/libs/genaivoice/smartedit/MobileBertIntentClassifier"

    .line 972
    .line 973
    const-string v1, "initializeNow"

    .line 974
    .line 975
    const/16 v3, 0x8f

    .line 976
    .line 977
    invoke-interface {p0, v0, v1, v3, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 978
    .line 979
    .line 980
    move-result-object p0

    .line 981
    check-cast p0, Lxhd;

    .line 982
    .line 983
    const-string v0, "SmartEdit: Failed to download model file."

    .line 984
    .line 985
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 986
    .line 987
    .line 988
    sget-object v6, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 989
    .line 990
    return-object v6

    .line 991
    :cond_b
    move-object v2, p0

    .line 992
    check-cast v2, Lcom/google/android/apps/inputmethod/libs/genaivoice/smartedit/MobileBertIntentClassifier;

    .line 993
    .line 994
    iget-object v7, v2, Lcom/google/android/apps/inputmethod/libs/genaivoice/smartedit/MobileBertIntentClassifier;->b:Ljava/lang/Object;

    .line 995
    .line 996
    monitor-enter v7

    .line 997
    :try_start_0
    const-string v2, "MobileBertIntentClassifier.java"

    .line 998
    .line 999
    invoke-virtual {v1}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 1000
    .line 1001
    .line 1002
    move-result-object v1

    .line 1003
    sget-object v4, Lcom/google/android/apps/inputmethod/libs/genaivoice/smartedit/MobileBertIntentClassifier;->a:Lxhg;

    .line 1004
    .line 1005
    invoke-virtual {v4}, Lxgw;->b()Lxhu;

    .line 1006
    .line 1007
    .line 1008
    move-result-object v6

    .line 1009
    check-cast v6, Lxhd;

    .line 1010
    .line 1011
    const-string v8, "com/google/android/apps/inputmethod/libs/genaivoice/smartedit/MobileBertIntentClassifier"

    .line 1012
    .line 1013
    const-string v9, "initModelFromFiles"

    .line 1014
    .line 1015
    const/16 v10, 0x72

    .line 1016
    .line 1017
    invoke-interface {v6, v8, v9, v10, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1018
    .line 1019
    .line 1020
    move-result-object v6

    .line 1021
    check-cast v6, Lxhd;

    .line 1022
    .line 1023
    const-string v8, "Loading SmartEdit TFLite model from %s [SDG]"

    .line 1024
    .line 1025
    invoke-interface {v6, v8, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 1026
    .line 1027
    .line 1028
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 1029
    .line 1030
    .line 1031
    move-result-object v6

    .line 1032
    invoke-static {v1}, Lcom/google/android/apps/inputmethod/libs/genaivoice/smartedit/MobileBertIntentClassifier;->nativeCreateMobileBertTfLiteModel(Ljava/lang/String;)J

    .line 1033
    .line 1034
    .line 1035
    move-result-wide v8

    .line 1036
    move-object v1, p0

    .line 1037
    check-cast v1, Lcom/google/android/apps/inputmethod/libs/genaivoice/smartedit/MobileBertIntentClassifier;

    .line 1038
    .line 1039
    iput-wide v8, v1, Lcom/google/android/apps/inputmethod/libs/genaivoice/smartedit/MobileBertIntentClassifier;->c:J

    .line 1040
    .line 1041
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 1042
    .line 1043
    .line 1044
    move-result-object v1

    .line 1045
    invoke-virtual {v4}, Lxgw;->b()Lxhu;

    .line 1046
    .line 1047
    .line 1048
    move-result-object v8

    .line 1049
    check-cast v8, Lxhd;

    .line 1050
    .line 1051
    const-string v9, "com/google/android/apps/inputmethod/libs/genaivoice/smartedit/MobileBertIntentClassifier"

    .line 1052
    .line 1053
    const-string v10, "initModelFromFiles"

    .line 1054
    .line 1055
    const/16 v11, 0x77

    .line 1056
    .line 1057
    invoke-interface {v8, v9, v10, v11, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1058
    .line 1059
    .line 1060
    move-result-object v8

    .line 1061
    check-cast v8, Lxhd;

    .line 1062
    .line 1063
    const-string v9, "Loaded SmartEdit TFLite model in %d ms [SDG]"

    .line 1064
    .line 1065
    invoke-static {v6, v1}, Lj$/time/Duration;->between(Lj$/time/temporal/Temporal;Lj$/time/temporal/Temporal;)Lj$/time/Duration;

    .line 1066
    .line 1067
    .line 1068
    move-result-object v1

    .line 1069
    invoke-virtual {v1}, Lj$/time/Duration;->toMillis()J

    .line 1070
    .line 1071
    .line 1072
    move-result-wide v10

    .line 1073
    invoke-interface {v8, v9, v10, v11}, Lxhd;->v(Ljava/lang/String;J)V

    .line 1074
    .line 1075
    .line 1076
    move-object v1, p0

    .line 1077
    check-cast v1, Lcom/google/android/apps/inputmethod/libs/genaivoice/smartedit/MobileBertIntentClassifier;

    .line 1078
    .line 1079
    iget-wide v8, v1, Lcom/google/android/apps/inputmethod/libs/genaivoice/smartedit/MobileBertIntentClassifier;->c:J

    .line 1080
    .line 1081
    invoke-virtual {v0}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 1082
    .line 1083
    .line 1084
    move-result-object v0

    .line 1085
    invoke-static {v8, v9, v0}, Lcom/google/android/apps/inputmethod/libs/genaivoice/smartedit/MobileBertIntentClassifier;->nativeLoadVocabulary(JLjava/lang/String;)V

    .line 1086
    .line 1087
    .line 1088
    invoke-virtual {v4}, Lxgw;->b()Lxhu;

    .line 1089
    .line 1090
    .line 1091
    move-result-object v0

    .line 1092
    check-cast v0, Lxhd;

    .line 1093
    .line 1094
    const-string v1, "com/google/android/apps/inputmethod/libs/genaivoice/smartedit/MobileBertIntentClassifier"

    .line 1095
    .line 1096
    const-string v4, "initModelFromFiles"

    .line 1097
    .line 1098
    const/16 v6, 0x7d

    .line 1099
    .line 1100
    invoke-interface {v0, v1, v4, v6, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1101
    .line 1102
    .line 1103
    move-result-object v0

    .line 1104
    check-cast v0, Lxhd;

    .line 1105
    .line 1106
    const-string v1, "SmartEdit TFLite model ready = %s [SDG]"

    .line 1107
    .line 1108
    move-object v2, p0

    .line 1109
    check-cast v2, Lcom/google/android/apps/inputmethod/libs/genaivoice/smartedit/MobileBertIntentClassifier;

    .line 1110
    .line 1111
    iget-wide v8, v2, Lcom/google/android/apps/inputmethod/libs/genaivoice/smartedit/MobileBertIntentClassifier;->c:J

    .line 1112
    .line 1113
    invoke-static {v8, v9}, Lcom/google/android/apps/inputmethod/libs/genaivoice/smartedit/MobileBertIntentClassifier;->nativeIsReady(J)Z

    .line 1114
    .line 1115
    .line 1116
    move-result v2

    .line 1117
    invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 1118
    .line 1119
    .line 1120
    move-result-object v2

    .line 1121
    invoke-interface {v0, v1, v2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 1122
    .line 1123
    .line 1124
    move-object v0, p0

    .line 1125
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/genaivoice/smartedit/MobileBertIntentClassifier;

    .line 1126
    .line 1127
    iget-wide v0, v0, Lcom/google/android/apps/inputmethod/libs/genaivoice/smartedit/MobileBertIntentClassifier;->c:J

    .line 1128
    .line 1129
    invoke-static {v0, v1}, Lcom/google/android/apps/inputmethod/libs/genaivoice/smartedit/MobileBertIntentClassifier;->nativeIsReady(J)Z

    .line 1130
    .line 1131
    .line 1132
    move-result v0

    .line 1133
    if-eqz v0, :cond_c

    .line 1134
    .line 1135
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/genaivoice/smartedit/MobileBertIntentClassifier;

    .line 1136
    .line 1137
    iput v3, p0, Lcom/google/android/apps/inputmethod/libs/genaivoice/smartedit/MobileBertIntentClassifier;->h:I

    .line 1138
    .line 1139
    goto :goto_3

    .line 1140
    :cond_c
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/genaivoice/smartedit/MobileBertIntentClassifier;

    .line 1141
    .line 1142
    iput v5, p0, Lcom/google/android/apps/inputmethod/libs/genaivoice/smartedit/MobileBertIntentClassifier;->h:I

    .line 1143
    .line 1144
    :goto_3
    monitor-exit v7
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 1145
    sget-object v6, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 1146
    .line 1147
    return-object v6

    .line 1148
    :goto_4
    :try_start_1
    monitor-exit v7
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 1149
    throw p0

    .line 1150
    :catchall_0
    move-exception v0

    .line 1151
    move-object p0, v0

    .line 1152
    goto :goto_4

    .line 1153
    :pswitch_d
    iget-object v0, p0, Lftq;->b:Ljava/lang/Object;

    .line 1154
    .line 1155
    new-instance v1, Loze;

    .line 1156
    .line 1157
    move-object v3, v0

    .line 1158
    check-cast v3, Lgtk;

    .line 1159
    .line 1160
    iget-object v0, v3, Lgtk;->a:Lozf;

    .line 1161
    .line 1162
    invoke-direct {v1, v0}, Loze;-><init>(Lozf;)V

    .line 1163
    .line 1164
    .line 1165
    new-instance v5, Ljava/util/LinkedHashMap;

    .line 1166
    .line 1167
    invoke-direct {v5}, Ljava/util/LinkedHashMap;-><init>()V

    .line 1168
    .line 1169
    .line 1170
    iget-object v7, v0, Lozf;->v:Lwze;

    .line 1171
    .line 1172
    invoke-interface {v5, v7}, Ljava/util/Map;->putAll(Ljava/util/Map;)V

    .line 1173
    .line 1174
    .line 1175
    iget-object v8, v0, Lozf;->u:Lwze;

    .line 1176
    .line 1177
    new-instance v9, Lwza;

    .line 1178
    .line 1179
    invoke-direct {v9, v2}, Lwza;-><init>(I)V

    .line 1180
    .line 1181
    .line 1182
    invoke-virtual {v8}, Lwze;->js()Lxaf;

    .line 1183
    .line 1184
    .line 1185
    move-result-object v2

    .line 1186
    invoke-virtual {v2}, Lxaf;->k()Lxfo;

    .line 1187
    .line 1188
    .line 1189
    move-result-object v2

    .line 1190
    :goto_5
    iget-object v10, p0, Lftq;->a:Ljava/lang/Object;

    .line 1191
    .line 1192
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 1193
    .line 1194
    .line 1195
    move-result v11

    .line 1196
    if-eqz v11, :cond_e

    .line 1197
    .line 1198
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 1199
    .line 1200
    .line 1201
    move-result-object v11

    .line 1202
    check-cast v11, Ljava/util/Map$Entry;

    .line 1203
    .line 1204
    invoke-interface {v11}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 1205
    .line 1206
    .line 1207
    move-result-object v12

    .line 1208
    check-cast v12, Ljava/io/File;

    .line 1209
    .line 1210
    invoke-virtual {v12}, Ljava/io/File;->exists()Z

    .line 1211
    .line 1212
    .line 1213
    move-result v12

    .line 1214
    if-nez v12, :cond_d

    .line 1215
    .line 1216
    check-cast v10, Lmmr;

    .line 1217
    .line 1218
    iget-object v10, v10, Lmmr;->c:Ljava/lang/Object;

    .line 1219
    .line 1220
    sget-object v11, Lgti;->c:Lgti;

    .line 1221
    .line 1222
    new-array v12, v4, [Ljava/lang/Object;

    .line 1223
    .line 1224
    invoke-interface {v10, v11, v12}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 1225
    .line 1226
    .line 1227
    goto :goto_6

    .line 1228
    :cond_d
    invoke-virtual {v9, v11}, Lwza;->g(Ljava/util/Map$Entry;)V

    .line 1229
    .line 1230
    .line 1231
    :goto_6
    goto :goto_5

    .line 1232
    :cond_e
    invoke-virtual {v9, v4}, Lwza;->f(Z)Lwze;

    .line 1233
    .line 1234
    .line 1235
    move-result-object v2

    .line 1236
    invoke-virtual {v1, v2}, Loze;->n(Lwze;)V

    .line 1237
    .line 1238
    .line 1239
    invoke-virtual {v2}, Lwze;->js()Lxaf;

    .line 1240
    .line 1241
    .line 1242
    move-result-object v4

    .line 1243
    invoke-virtual {v4}, Lxaf;->k()Lxfo;

    .line 1244
    .line 1245
    .line 1246
    move-result-object v4

    .line 1247
    :goto_7
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 1248
    .line 1249
    .line 1250
    move-result v9

    .line 1251
    if-eqz v9, :cond_f

    .line 1252
    .line 1253
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 1254
    .line 1255
    .line 1256
    move-result-object v9

    .line 1257
    check-cast v9, Ljava/util/Map$Entry;

    .line 1258
    .line 1259
    invoke-interface {v9}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 1260
    .line 1261
    .line 1262
    move-result-object v11

    .line 1263
    check-cast v11, Ljava/lang/String;

    .line 1264
    .line 1265
    new-instance v12, Lfqu;

    .line 1266
    .line 1267
    const/16 v13, 0xb

    .line 1268
    .line 1269
    invoke-direct {v12, v10, v9, v13, v6}, Lfqu;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 1270
    .line 1271
    .line 1272
    invoke-static {v5, v11, v12}, Lj$/util/Map$-EL;->computeIfAbsent(Ljava/util/Map;Ljava/lang/Object;Ljava/util/function/Function;)Ljava/lang/Object;

    .line 1273
    .line 1274
    .line 1275
    goto :goto_7

    .line 1276
    :cond_f
    iget-object p0, p0, Lftq;->c:Ljava/lang/Object;

    .line 1277
    .line 1278
    move-object v4, p0

    .line 1279
    check-cast v4, Ljava/io/File;

    .line 1280
    .line 1281
    invoke-static {v4}, Lsld;->e(Ljava/io/File;)Ljava/lang/String;

    .line 1282
    .line 1283
    .line 1284
    move-result-object v9

    .line 1285
    invoke-virtual {v2, v9}, Lwze;->containsKey(Ljava/lang/Object;)Z

    .line 1286
    .line 1287
    .line 1288
    move-result v2

    .line 1289
    if-nez v2, :cond_10

    .line 1290
    .line 1291
    invoke-virtual {v1, v4}, Loze;->c(Ljava/io/File;)V

    .line 1292
    .line 1293
    .line 1294
    :cond_10
    new-instance v2, Lfqu;

    .line 1295
    .line 1296
    const/16 v11, 0xc

    .line 1297
    .line 1298
    invoke-direct {v2, v10, p0, v11, v6}, Lfqu;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 1299
    .line 1300
    .line 1301
    invoke-static {v5, v9, v2}, Lj$/util/Map$-EL;->computeIfAbsent(Ljava/util/Map;Ljava/lang/Object;Ljava/util/function/Function;)Ljava/lang/Object;

    .line 1302
    .line 1303
    .line 1304
    const-string v2, "image/webp.wasticker"

    .line 1305
    .line 1306
    invoke-virtual {v8, v2}, Lwze;->containsKey(Ljava/lang/Object;)Z

    .line 1307
    .line 1308
    .line 1309
    move-result v2

    .line 1310
    if-nez v2, :cond_12

    .line 1311
    .line 1312
    const-string v2, "image/webp.wasticker"

    .line 1313
    .line 1314
    invoke-virtual {v7, v2}, Lwze;->containsKey(Ljava/lang/Object;)Z

    .line 1315
    .line 1316
    .line 1317
    move-result v2

    .line 1318
    if-nez v2, :cond_12

    .line 1319
    .line 1320
    invoke-static {v4}, Lsld;->e(Ljava/io/File;)Ljava/lang/String;

    .line 1321
    .line 1322
    .line 1323
    move-result-object v2

    .line 1324
    const-string v7, "image/webp.wasticker"

    .line 1325
    .line 1326
    invoke-virtual {v2, v7}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 1327
    .line 1328
    .line 1329
    move-result v2

    .line 1330
    if-nez v2, :cond_12

    .line 1331
    .line 1332
    iget-object v2, v3, Lgtk;->c:Landroid/view/inputmethod/EditorInfo;

    .line 1333
    .line 1334
    invoke-static {v2}, Lgty;->b(Landroid/view/inputmethod/EditorInfo;)Z

    .line 1335
    .line 1336
    .line 1337
    move-result v2

    .line 1338
    if-eqz v2, :cond_12

    .line 1339
    .line 1340
    iget-object v2, v0, Lozf;->p:Ljava/lang/String;

    .line 1341
    .line 1342
    invoke-static {v4}, Lsld;->e(Ljava/io/File;)Ljava/lang/String;

    .line 1343
    .line 1344
    .line 1345
    move-result-object v4

    .line 1346
    sget-object v7, Lozf;->d:Lxaf;

    .line 1347
    .line 1348
    invoke-virtual {v7, v2}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 1349
    .line 1350
    .line 1351
    move-result v7

    .line 1352
    if-eqz v7, :cond_12

    .line 1353
    .line 1354
    sget-object v7, Lgty;->c:Lxaf;

    .line 1355
    .line 1356
    invoke-virtual {v7, v4}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 1357
    .line 1358
    .line 1359
    move-result v4

    .line 1360
    if-eqz v4, :cond_12

    .line 1361
    .line 1362
    check-cast v10, Lmmr;

    .line 1363
    .line 1364
    iget-object v4, v10, Lmmr;->b:Ljava/lang/Object;

    .line 1365
    .line 1366
    const-string v7, "WhatsAppWebpShareHelper.java"

    .line 1367
    .line 1368
    :try_start_2
    move-object v8, v4

    .line 1369
    check-cast v8, Lgub;

    .line 1370
    .line 1371
    iget-object v8, v8, Lgub;->c:Lgty;

    .line 1372
    .line 1373
    check-cast p0, Ljava/io/File;

    .line 1374
    .line 1375
    invoke-virtual {v8, p0, v2}, Lgty;->a(Ljava/io/File;Ljava/lang/String;)Ljava/io/File;

    .line 1376
    .line 1377
    .line 1378
    move-result-object p0

    .line 1379
    check-cast v4, Lgub;

    .line 1380
    .line 1381
    iget-object v2, v4, Lgub;->b:Landroid/content/Context;

    .line 1382
    .line 1383
    invoke-static {v2, p0}, Lgtv;->a(Landroid/content/Context;Ljava/io/File;)Landroid/net/Uri;

    .line 1384
    .line 1385
    .line 1386
    move-result-object v2

    .line 1387
    sget-object v4, Lgub;->a:Lxhg;

    .line 1388
    .line 1389
    invoke-virtual {v4}, Lxgw;->b()Lxhu;

    .line 1390
    .line 1391
    .line 1392
    move-result-object v4

    .line 1393
    check-cast v4, Lxhd;

    .line 1394
    .line 1395
    const-string v8, "com/google/android/apps/inputmethod/libs/expression/image/WhatsAppWebpShareHelper"

    .line 1396
    .line 1397
    const-string v10, "createWhatsAppWebpFile"

    .line 1398
    .line 1399
    const/16 v11, 0x43

    .line 1400
    .line 1401
    invoke-interface {v4, v8, v10, v11, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1402
    .line 1403
    .line 1404
    move-result-object v4

    .line 1405
    check-cast v4, Lxhd;

    .line 1406
    .line 1407
    const-string v8, "Created webp for %s"

    .line 1408
    .line 1409
    iget-object v0, v0, Lozf;->j:Landroid/net/Uri;

    .line 1410
    .line 1411
    invoke-interface {v4, v8, v0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 1412
    .line 1413
    .line 1414
    new-instance v0, Lgua;

    .line 1415
    .line 1416
    invoke-direct {v0, v2, p0}, Lgua;-><init>(Landroid/net/Uri;Ljava/io/File;)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 1417
    .line 1418
    .line 1419
    move-object v6, v0

    .line 1420
    goto :goto_8

    .line 1421
    :catchall_1
    move-exception v0

    .line 1422
    move-object p0, v0

    .line 1423
    sget-object v0, Lgub;->a:Lxhg;

    .line 1424
    .line 1425
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 1426
    .line 1427
    .line 1428
    move-result-object v0

    .line 1429
    check-cast v0, Lxhd;

    .line 1430
    .line 1431
    invoke-interface {v0, p0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 1432
    .line 1433
    .line 1434
    move-result-object p0

    .line 1435
    check-cast p0, Lxhd;

    .line 1436
    .line 1437
    const-string v0, "com/google/android/apps/inputmethod/libs/expression/image/WhatsAppWebpShareHelper"

    .line 1438
    .line 1439
    const-string v2, "createWhatsAppWebpFile"

    .line 1440
    .line 1441
    const/16 v4, 0x46

    .line 1442
    .line 1443
    invoke-interface {p0, v0, v2, v4, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1444
    .line 1445
    .line 1446
    move-result-object p0

    .line 1447
    check-cast p0, Lxhd;

    .line 1448
    .line 1449
    iget-object v0, v3, Lgtk;->a:Lozf;

    .line 1450
    .line 1451
    const-string v2, "Failed to create webp for %s"

    .line 1452
    .line 1453
    iget-object v0, v0, Lozf;->j:Landroid/net/Uri;

    .line 1454
    .line 1455
    invoke-interface {p0, v2, v0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 1456
    .line 1457
    .line 1458
    :goto_8
    if-eqz v6, :cond_11

    .line 1459
    .line 1460
    iget-object p0, v6, Lgua;->b:Ljava/io/File;

    .line 1461
    .line 1462
    invoke-virtual {v1, p0}, Loze;->c(Ljava/io/File;)V

    .line 1463
    .line 1464
    .line 1465
    iget-object p0, v6, Lgua;->a:Landroid/net/Uri;

    .line 1466
    .line 1467
    invoke-static {p0}, Lwrk;->i(Ljava/lang/Object;)Lwrk;

    .line 1468
    .line 1469
    .line 1470
    move-result-object p0

    .line 1471
    goto :goto_9

    .line 1472
    :cond_11
    sget-object p0, Lwpr;->a:Lwpr;

    .line 1473
    .line 1474
    :goto_9
    invoke-virtual {p0}, Lwrk;->f()Z

    .line 1475
    .line 1476
    .line 1477
    move-result v0

    .line 1478
    if-eqz v0, :cond_12

    .line 1479
    .line 1480
    invoke-virtual {p0}, Lwrk;->b()Ljava/lang/Object;

    .line 1481
    .line 1482
    .line 1483
    move-result-object p0

    .line 1484
    const-string v0, "image/webp.wasticker"

    .line 1485
    .line 1486
    invoke-interface {v5, v0, p0}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 1487
    .line 1488
    .line 1489
    :cond_12
    invoke-static {v5}, Lwze;->i(Ljava/util/Map;)Lwze;

    .line 1490
    .line 1491
    .line 1492
    move-result-object p0

    .line 1493
    invoke-virtual {v1, p0}, Loze;->r(Lwze;)V

    .line 1494
    .line 1495
    .line 1496
    new-instance p0, Lgtj;

    .line 1497
    .line 1498
    invoke-direct {p0, v3}, Lgtj;-><init>(Lgtk;)V

    .line 1499
    .line 1500
    .line 1501
    invoke-virtual {v1}, Loze;->a()Lozf;

    .line 1502
    .line 1503
    .line 1504
    move-result-object v0

    .line 1505
    invoke-virtual {p0, v0}, Lgtj;->f(Lozf;)V

    .line 1506
    .line 1507
    .line 1508
    invoke-static {v9}, Lj$/util/Optional;->of(Ljava/lang/Object;)Lj$/util/Optional;

    .line 1509
    .line 1510
    .line 1511
    move-result-object v0

    .line 1512
    iput-object v0, p0, Lgtj;->b:Lj$/util/Optional;

    .line 1513
    .line 1514
    invoke-virtual {p0}, Lgtj;->a()Lgtk;

    .line 1515
    .line 1516
    .line 1517
    move-result-object v6

    .line 1518
    return-object v6

    .line 1519
    :pswitch_e
    iget-object v0, p0, Lftq;->c:Ljava/lang/Object;

    .line 1520
    .line 1521
    iget-object v1, p0, Lftq;->b:Ljava/lang/Object;

    .line 1522
    .line 1523
    iget-object p0, p0, Lftq;->a:Ljava/lang/Object;

    .line 1524
    .line 1525
    check-cast p0, Landroid/content/Context;

    .line 1526
    .line 1527
    check-cast v1, Ljava/lang/String;

    .line 1528
    .line 1529
    check-cast v0, Ljava/lang/String;

    .line 1530
    .line 1531
    invoke-static {p0, v1, v0}, Ldeg;->a(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;)Ldet;

    .line 1532
    .line 1533
    .line 1534
    move-result-object v6

    .line 1535
    return-object v6

    .line 1536
    :pswitch_f
    iget-object v0, p0, Lftq;->a:Ljava/lang/Object;

    .line 1537
    .line 1538
    move-object v2, v0

    .line 1539
    check-cast v2, Lftr;

    .line 1540
    .line 1541
    iget-boolean v7, v2, Lftr;->e:Z

    .line 1542
    .line 1543
    iget-object v8, p0, Lftq;->b:Ljava/lang/Object;

    .line 1544
    .line 1545
    iget-object p0, p0, Lftq;->c:Ljava/lang/Object;

    .line 1546
    .line 1547
    if-eqz v7, :cond_16

    .line 1548
    .line 1549
    iput-boolean v4, v2, Lftr;->e:Z

    .line 1550
    .line 1551
    :try_start_3
    invoke-static {v8}, Lxku;->as(Ljava/util/concurrent/Future;)Ljava/lang/Object;

    .line 1552
    .line 1553
    .line 1554
    move-result-object v7

    .line 1555
    check-cast v7, Lsft;

    .line 1556
    .line 1557
    invoke-static {p0}, Lxku;->as(Ljava/util/concurrent/Future;)Ljava/lang/Object;

    .line 1558
    .line 1559
    .line 1560
    move-result-object p0

    .line 1561
    check-cast p0, Lsft;
    :try_end_3
    .catch Ljava/util/concurrent/ExecutionException; {:try_start_3 .. :try_end_3} :catch_0

    .line 1562
    .line 1563
    if-nez p0, :cond_15

    .line 1564
    .line 1565
    if-eqz v7, :cond_13

    .line 1566
    .line 1567
    invoke-virtual {v7}, Lsft;->b()I

    .line 1568
    .line 1569
    .line 1570
    move-result p0

    .line 1571
    if-ge p0, v3, :cond_15

    .line 1572
    .line 1573
    :cond_13
    iput-boolean v5, v2, Lftr;->f:Z

    .line 1574
    .line 1575
    iget-object p0, v2, Lftr;->d:Loyz;

    .line 1576
    .line 1577
    if-nez p0, :cond_14

    .line 1578
    .line 1579
    invoke-static {}, Lnrp;->I()Loyq;

    .line 1580
    .line 1581
    .line 1582
    move-result-object p0

    .line 1583
    const-string v7, "quick_paste_plain_text_chip_banner"

    .line 1584
    .line 1585
    invoke-virtual {p0, v7}, Loyq;->s(Ljava/lang/String;)V

    .line 1586
    .line 1587
    .line 1588
    const v7, 0x7f140897

    .line 1589
    .line 1590
    .line 1591
    invoke-virtual {p0, v7}, Loyq;->i(I)V

    .line 1592
    .line 1593
    .line 1594
    invoke-virtual {p0, v5}, Loyq;->l(Z)V

    .line 1595
    .line 1596
    .line 1597
    invoke-virtual {p0, v5}, Loyq;->m(Z)V

    .line 1598
    .line 1599
    .line 1600
    new-instance v7, Lffj;

    .line 1601
    .line 1602
    invoke-direct {v7, v0, v1}, Lffj;-><init>(Ljava/lang/Object;I)V

    .line 1603
    .line 1604
    .line 1605
    iput-object v7, p0, Loyq;->b:Loyy;

    .line 1606
    .line 1607
    new-instance v1, Lfss;

    .line 1608
    .line 1609
    invoke-direct {v1, v0, v3}, Lfss;-><init>(Ljava/lang/Object;I)V

    .line 1610
    .line 1611
    .line 1612
    iput-object v1, p0, Loyq;->k:Ljava/lang/Runnable;

    .line 1613
    .line 1614
    new-instance v1, Lfts;

    .line 1615
    .line 1616
    invoke-direct {v1, v0, v5}, Lfts;-><init>(Ljava/lang/Object;I)V

    .line 1617
    .line 1618
    .line 1619
    iput-object v1, p0, Loyq;->j:Ljava/util/function/Consumer;

    .line 1620
    .line 1621
    new-instance v1, Lftp;

    .line 1622
    .line 1623
    invoke-direct {v1, v0, v4}, Lftp;-><init>(Ljava/lang/Object;I)V

    .line 1624
    .line 1625
    .line 1626
    iput-object v1, p0, Loyq;->m:Loyt;

    .line 1627
    .line 1628
    invoke-virtual {p0}, Loyq;->a()Loyz;

    .line 1629
    .line 1630
    .line 1631
    move-result-object p0

    .line 1632
    iput-object p0, v2, Lftr;->d:Loyz;

    .line 1633
    .line 1634
    :cond_14
    iget-object p0, v2, Lftr;->d:Loyz;

    .line 1635
    .line 1636
    invoke-static {p0}, Loyi;->a(Loyz;)V

    .line 1637
    .line 1638
    .line 1639
    goto :goto_a

    .line 1640
    :cond_15
    iput-boolean v5, v2, Lftr;->g:Z

    .line 1641
    .line 1642
    goto :goto_a

    .line 1643
    :catch_0
    move-exception v0

    .line 1644
    move-object p0, v0

    .line 1645
    move-object v13, p0

    .line 1646
    sget-object p0, Lftr;->a:Lxhg;

    .line 1647
    .line 1648
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 1649
    .line 1650
    .line 1651
    move-result-object v7

    .line 1652
    const-string v8, "Failed to read the usage of the plain text chip banner"

    .line 1653
    .line 1654
    const-string v9, "com/google/android/apps/inputmethod/libs/clipboard/PlainTextChipBanner"

    .line 1655
    .line 1656
    const-string v10, "onUsageLoaded"

    .line 1657
    .line 1658
    const/16 v11, 0x75

    .line 1659
    .line 1660
    const-string v12, "PlainTextChipBanner.java"

    .line 1661
    .line 1662
    invoke-static/range {v7 .. v13}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 1663
    .line 1664
    .line 1665
    :cond_16
    :goto_a
    return-object v6

    .line 1666
    nop

    .line 1667
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_f
        :pswitch_e
        :pswitch_d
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
