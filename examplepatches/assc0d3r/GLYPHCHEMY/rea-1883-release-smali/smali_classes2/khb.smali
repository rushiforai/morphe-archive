.class public final synthetic Lkhb;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/view/View$OnClickListener;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(I)V
    .locals 0

    .line 13
    iput p1, p0, Lkhb;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    const-string p1, "ondevice_banner"

    iput-object p1, p0, Lkhb;->a:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 12
    iput p2, p0, Lkhb;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lkhb;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Lkgb;I)V
    .locals 0

    .line 1
    iput p2, p0, Lkhb;->$cid:I

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lkhb;->a:Ljava/lang/Object;

    .line 7
    .line 8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method public final onClick(Landroid/view/View;)V
    .locals 10

    .line 1
    iget p1, p0, Lkhb;->$cid:I

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    const/4 v1, 0x1

    .line 5
    packed-switch p1, :pswitch_data_0

    .line 6
    .line 7
    .line 8
    iget-object p0, p0, Lkhb;->a:Ljava/lang/Object;

    .line 9
    .line 10
    check-cast p0, Lnwo;

    .line 11
    .line 12
    iget-object p1, p0, Lnwo;->p:Lnsu;

    .line 13
    .line 14
    iget-object p0, p0, Lnwo;->s:Lnwj;

    .line 15
    .line 16
    invoke-virtual {p0, p1, v1}, Lnwj;->f(Lnsu;Z)V

    .line 17
    .line 18
    .line 19
    return-void

    .line 20
    :pswitch_0
    iget-object p0, p0, Lkhb;->a:Ljava/lang/Object;

    .line 21
    .line 22
    check-cast p0, Lnwo;

    .line 23
    .line 24
    iget-object p1, p0, Lnwo;->d:Landroid/content/Context;

    .line 25
    .line 26
    iget-object p0, p0, Lnwo;->m:Lnvu;

    .line 27
    .line 28
    invoke-virtual {p0}, Lnvu;->c()Ljava/util/function/Consumer;

    .line 29
    .line 30
    .line 31
    move-result-object p0

    .line 32
    invoke-static {p0, p1}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Consumer;Ljava/lang/Object;)V

    .line 33
    .line 34
    .line 35
    return-void

    .line 36
    :pswitch_1
    iget-object p0, p0, Lkhb;->a:Ljava/lang/Object;

    .line 37
    .line 38
    check-cast p0, Lnrx;

    .line 39
    .line 40
    invoke-virtual {p0, v1}, Lnrx;->c(Z)V

    .line 41
    .line 42
    .line 43
    return-void

    .line 44
    :pswitch_2
    iget-object p0, p0, Lkhb;->a:Ljava/lang/Object;

    .line 45
    .line 46
    check-cast p0, Lnrx;

    .line 47
    .line 48
    invoke-virtual {p0, v0}, Lnrx;->c(Z)V

    .line 49
    .line 50
    .line 51
    iget-object p0, p0, Lnrx;->b:Lnrb;

    .line 52
    .line 53
    iget-object p0, p0, Lnrb;->a:Ljava/lang/Object;

    .line 54
    .line 55
    invoke-interface {p0}, Lnrk;->c()V

    .line 56
    .line 57
    .line 58
    return-void

    .line 59
    :pswitch_3
    iget-object p0, p0, Lkhb;->a:Ljava/lang/Object;

    .line 60
    .line 61
    check-cast p0, Lnrx;

    .line 62
    .line 63
    invoke-virtual {p0, v1}, Lnrx;->c(Z)V

    .line 64
    .line 65
    .line 66
    return-void

    .line 67
    :pswitch_4
    iget-object p0, p0, Lkhb;->a:Ljava/lang/Object;

    .line 68
    .line 69
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 70
    .line 71
    .line 72
    return-void

    .line 73
    :pswitch_5
    iget-object p0, p0, Lkhb;->a:Ljava/lang/Object;

    .line 74
    .line 75
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 76
    .line 77
    .line 78
    return-void

    .line 79
    :pswitch_6
    iget-object p0, p0, Lkhb;->a:Ljava/lang/Object;

    .line 80
    .line 81
    check-cast p0, Lmws;

    .line 82
    .line 83
    invoke-virtual {p0}, Lmws;->b()V

    .line 84
    .line 85
    .line 86
    return-void

    .line 87
    :pswitch_7
    iget-object p0, p0, Lkhb;->a:Ljava/lang/Object;

    .line 88
    .line 89
    check-cast p0, Lmxx;

    .line 90
    .line 91
    invoke-virtual {p0}, Lmxx;->a()V

    .line 92
    .line 93
    .line 94
    return-void

    .line 95
    :pswitch_8
    iget-object p0, p0, Lkhb;->a:Ljava/lang/Object;

    .line 96
    .line 97
    check-cast p0, Lmws;

    .line 98
    .line 99
    invoke-virtual {p0}, Lmws;->b()V

    .line 100
    .line 101
    .line 102
    return-void

    .line 103
    :pswitch_9
    iget-object p0, p0, Lkhb;->a:Ljava/lang/Object;

    .line 104
    .line 105
    move-object p1, p0

    .line 106
    check-cast p1, Lmxf;

    .line 107
    .line 108
    iput-boolean v1, p1, Lmxf;->d:Z

    .line 109
    .line 110
    check-cast p0, Lmws;

    .line 111
    .line 112
    invoke-virtual {p0}, Lmws;->b()V

    .line 113
    .line 114
    .line 115
    return-void

    .line 116
    :pswitch_a
    iget-object p0, p0, Lkhb;->a:Ljava/lang/Object;

    .line 117
    .line 118
    check-cast p0, Lmwa;

    .line 119
    .line 120
    invoke-virtual {p0, v1}, Lmwa;->a(Z)V

    .line 121
    .line 122
    .line 123
    return-void

    .line 124
    :pswitch_b
    iget-object p0, p0, Lkhb;->a:Ljava/lang/Object;

    .line 125
    .line 126
    check-cast p0, Ljava/lang/String;

    .line 127
    .line 128
    invoke-static {p0, v0, v1}, Loyh;->a(Ljava/lang/String;ZZ)V

    .line 129
    .line 130
    .line 131
    return-void

    .line 132
    :pswitch_c
    iget-object p0, p0, Lkhb;->a:Ljava/lang/Object;

    .line 133
    .line 134
    check-cast p0, Lkot;

    .line 135
    .line 136
    invoke-virtual {p0}, Lkot;->h()V

    .line 137
    .line 138
    .line 139
    return-void

    .line 140
    :pswitch_d
    iget-object p0, p0, Lkhb;->a:Ljava/lang/Object;

    .line 141
    .line 142
    invoke-interface {p0}, Lkpl;->h()V

    .line 143
    .line 144
    .line 145
    return-void

    .line 146
    :pswitch_e
    sget-object p0, Lkmh;->d:Lktq;

    .line 147
    .line 148
    const-string p0, "undo_access_point_promotion_banner"

    .line 149
    .line 150
    invoke-static {p0, v1, v1}, Loyh;->a(Ljava/lang/String;ZZ)V

    .line 151
    .line 152
    .line 153
    return-void

    .line 154
    :pswitch_f
    iget-object p0, p0, Lkhb;->a:Ljava/lang/Object;

    .line 155
    .line 156
    sget-object p1, Lrvs;->k:Lrvs;

    .line 157
    .line 158
    new-array v0, v0, [Ljava/lang/Object;

    .line 159
    .line 160
    check-cast p0, Lkhe;

    .line 161
    .line 162
    iget-object v1, p0, Lkhe;->d:Lqhw;

    .line 163
    .line 164
    invoke-interface {v1, p1, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 165
    .line 166
    .line 167
    iget-object p1, p0, Lkhe;->h:Lkih;

    .line 168
    .line 169
    invoke-virtual {p1}, Lkih;->l()Ljava/lang/String;

    .line 170
    .line 171
    .line 172
    move-result-object p1

    .line 173
    if-eqz p1, :cond_0

    .line 174
    .line 175
    invoke-static {p1}, Lrsp;->h(Ljava/lang/String;)Z

    .line 176
    .line 177
    .line 178
    move-result v0

    .line 179
    if-eqz v0, :cond_0

    .line 180
    .line 181
    iget-object v0, p0, Lkhe;->b:Landroid/content/Context;

    .line 182
    .line 183
    invoke-static {v0, p1}, Lrsp;->d(Landroid/content/Context;Ljava/lang/String;)Ljava/io/File;

    .line 184
    .line 185
    .line 186
    move-result-object p1

    .line 187
    const-class v1, Lcom/google/android/apps/inputmethod/libs/theme/builder/ThemeEditorActivity;

    .line 188
    .line 189
    new-instance v2, Landroid/content/Intent;

    .line 190
    .line 191
    invoke-direct {v2, v0, v1}, Landroid/content/Intent;-><init>(Landroid/content/Context;Ljava/lang/Class;)V

    .line 192
    .line 193
    .line 194
    const-string v0, "android.intent.action.MAIN"

    .line 195
    .line 196
    invoke-virtual {v2, v0}, Landroid/content/Intent;->setAction(Ljava/lang/String;)Landroid/content/Intent;

    .line 197
    .line 198
    .line 199
    invoke-virtual {p1}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 200
    .line 201
    .line 202
    move-result-object p1

    .line 203
    const-string v0, "target_user_image_theme_file_name"

    .line 204
    .line 205
    invoke-virtual {v2, v0, p1}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;

    .line 206
    .line 207
    .line 208
    iget-object p0, p0, Lkhe;->n:Lnyp;

    .line 209
    .line 210
    new-instance p1, Landroid/os/Bundle;

    .line 211
    .line 212
    invoke-direct {p1}, Landroid/os/Bundle;-><init>()V

    .line 213
    .line 214
    .line 215
    const/16 v0, 0x65

    .line 216
    .line 217
    invoke-virtual {p0, v2, v0, p1}, Lnyp;->x(Landroid/content/Intent;ILandroid/os/Bundle;)V

    .line 218
    .line 219
    .line 220
    return-void

    .line 221
    :cond_0
    sget-object p0, Lkhe;->a:Lxhg;

    .line 222
    .line 223
    sget-object p1, Lood;->a:Lood;

    .line 224
    .line 225
    invoke-virtual {p0, p1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 226
    .line 227
    .line 228
    move-result-object p0

    .line 229
    const/16 p1, 0x1de

    .line 230
    .line 231
    const-string v0, "ThemeDetailsFragmentPeer.java"

    .line 232
    .line 233
    const-string v1, "com/google/android/apps/inputmethod/libs/theme/listing/ThemeDetailsFragmentPeer"

    .line 234
    .line 235
    const-string v2, "onEditThemeButtonClicked"

    .line 236
    .line 237
    invoke-interface {p0, v1, v2, p1, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 238
    .line 239
    .line 240
    move-result-object p0

    .line 241
    check-cast p0, Lxhd;

    .line 242
    .line 243
    const-string p1, "\'Edit theme\' button should be visible only for custom themes."

    .line 244
    .line 245
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 246
    .line 247
    .line 248
    return-void

    .line 249
    :pswitch_10
    iget-object p0, p0, Lkhb;->a:Ljava/lang/Object;

    .line 250
    .line 251
    check-cast p0, Lkhe;

    .line 252
    .line 253
    iget-object p0, p0, Lkhe;->b:Landroid/content/Context;

    .line 254
    .line 255
    sget-object p1, Lnds;->a:Lndt;

    .line 256
    .line 257
    const-string v0, "DeleteTheme"

    .line 258
    .line 259
    invoke-interface {p1, p0, v0}, Lndt;->a(Landroid/content/Context;Ljava/lang/String;)V

    .line 260
    .line 261
    .line 262
    return-void

    .line 263
    :pswitch_11
    iget-object p0, p0, Lkhb;->a:Ljava/lang/Object;

    .line 264
    .line 265
    check-cast p0, Lkhe;

    .line 266
    .line 267
    iget-object p0, p0, Lkhe;->n:Lnyp;

    .line 268
    .line 269
    invoke-virtual {p0}, Lnyp;->w()V

    .line 270
    .line 271
    .line 272
    return-void

    .line 273
    :pswitch_12
    sget-object p1, Lrgv;->a:Lomh;

    .line 274
    .line 275
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 276
    .line 277
    .line 278
    move-result-object p1

    .line 279
    check-cast p1, Ljava/lang/Boolean;

    .line 280
    .line 281
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 282
    .line 283
    .line 284
    move-result p1

    .line 285
    iget-object p0, p0, Lkhb;->a:Ljava/lang/Object;

    .line 286
    .line 287
    if-eqz p1, :cond_5

    .line 288
    .line 289
    sget-object p1, Lkgb;->a:Lomh;

    .line 290
    .line 291
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 292
    .line 293
    .line 294
    move-result-object p1

    .line 295
    check-cast p1, Ljava/lang/Boolean;

    .line 296
    .line 297
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 298
    .line 299
    .line 300
    move-result p1

    .line 301
    if-nez p1, :cond_5

    .line 302
    .line 303
    new-instance p1, Landroid/graphics/RectF;

    .line 304
    .line 305
    move-object v1, p0

    .line 306
    check-cast v1, Lkgb;

    .line 307
    .line 308
    invoke-virtual {v1}, Lkgb;->c()Landroid/graphics/Rect;

    .line 309
    .line 310
    .line 311
    move-result-object v2

    .line 312
    invoke-direct {p1, v2}, Landroid/graphics/RectF;-><init>(Landroid/graphics/Rect;)V

    .line 313
    .line 314
    .line 315
    iget-object v2, v1, Lkgb;->c:Landroid/widget/ImageView;

    .line 316
    .line 317
    invoke-virtual {v2}, Landroid/widget/ImageView;->getDrawable()Landroid/graphics/drawable/Drawable;

    .line 318
    .line 319
    .line 320
    move-result-object v3

    .line 321
    if-eqz v3, :cond_1

    .line 322
    .line 323
    invoke-virtual {v3}, Landroid/graphics/drawable/Drawable;->getIntrinsicWidth()I

    .line 324
    .line 325
    .line 326
    move-result v4

    .line 327
    invoke-virtual {v3}, Landroid/graphics/drawable/Drawable;->getIntrinsicHeight()I

    .line 328
    .line 329
    .line 330
    move-result v3

    .line 331
    goto :goto_0

    .line 332
    :cond_1
    move v3, v0

    .line 333
    move v4, v3

    .line 334
    :goto_0
    iget-object v5, v1, Lkgb;->b:Landroid/view/View;

    .line 335
    .line 336
    invoke-virtual {v2}, Landroid/widget/ImageView;->getImageMatrix()Landroid/graphics/Matrix;

    .line 337
    .line 338
    .line 339
    move-result-object v2

    .line 340
    invoke-virtual {v5}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 341
    .line 342
    .line 343
    move-result-object v5

    .line 344
    invoke-virtual {v5}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 345
    .line 346
    .line 347
    move-result-object v5

    .line 348
    invoke-virtual {v5}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 349
    .line 350
    .line 351
    move-result-object v5

    .line 352
    iget-object v1, v1, Lkgb;->d:Lkgf;

    .line 353
    .line 354
    new-instance v6, Landroid/graphics/Matrix;

    .line 355
    .line 356
    invoke-direct {v6}, Landroid/graphics/Matrix;-><init>()V

    .line 357
    .line 358
    .line 359
    invoke-virtual {v2, v6}, Landroid/graphics/Matrix;->invert(Landroid/graphics/Matrix;)Z

    .line 360
    .line 361
    .line 362
    move-result v2

    .line 363
    if-eqz v2, :cond_4

    .line 364
    .line 365
    new-instance v2, Landroid/graphics/RectF;

    .line 366
    .line 367
    invoke-direct {v2}, Landroid/graphics/RectF;-><init>()V

    .line 368
    .line 369
    .line 370
    invoke-virtual {v6, v2, p1}, Landroid/graphics/Matrix;->mapRect(Landroid/graphics/RectF;Landroid/graphics/RectF;)Z

    .line 371
    .line 372
    .line 373
    iget p1, v1, Lkgf;->f:I

    .line 374
    .line 375
    iget v6, v1, Lkgf;->g:I

    .line 376
    .line 377
    const/high16 v7, 0x3f800000    # 1.0f

    .line 378
    .line 379
    if-lez v4, :cond_2

    .line 380
    .line 381
    int-to-float p1, p1

    .line 382
    int-to-float v4, v4

    .line 383
    div-float/2addr p1, v4

    .line 384
    goto :goto_1

    .line 385
    :cond_2
    move p1, v7

    .line 386
    :goto_1
    if-lez v3, :cond_3

    .line 387
    .line 388
    int-to-float v4, v6

    .line 389
    int-to-float v3, v3

    .line 390
    div-float v7, v4, v3

    .line 391
    .line 392
    :cond_3
    iget v3, v2, Landroid/graphics/RectF;->left:F

    .line 393
    .line 394
    mul-float/2addr v3, p1

    .line 395
    invoke-static {v3}, Ljava/lang/Math;->round(F)I

    .line 396
    .line 397
    .line 398
    move-result v3

    .line 399
    iget v4, v2, Landroid/graphics/RectF;->top:F

    .line 400
    .line 401
    mul-float/2addr v4, v7

    .line 402
    invoke-static {v4}, Ljava/lang/Math;->round(F)I

    .line 403
    .line 404
    .line 405
    move-result v4

    .line 406
    iget v6, v2, Landroid/graphics/RectF;->right:F

    .line 407
    .line 408
    mul-float/2addr v6, p1

    .line 409
    invoke-static {v6}, Ljava/lang/Math;->round(F)I

    .line 410
    .line 411
    .line 412
    move-result v6

    .line 413
    iget v8, v2, Landroid/graphics/RectF;->bottom:F

    .line 414
    .line 415
    mul-float/2addr v8, v7

    .line 416
    invoke-static {v8}, Ljava/lang/Math;->round(F)I

    .line 417
    .line 418
    .line 419
    move-result v8

    .line 420
    new-instance v9, Landroid/graphics/Rect;

    .line 421
    .line 422
    invoke-direct {v9, v3, v0, v6, v8}, Landroid/graphics/Rect;-><init>(IIII)V

    .line 423
    .line 424
    .line 425
    new-instance v0, Landroid/graphics/Rect;

    .line 426
    .line 427
    invoke-direct {v0, v3, v4, v6, v8}, Landroid/graphics/Rect;-><init>(IIII)V

    .line 428
    .line 429
    .line 430
    invoke-virtual {v1, v9, v0}, Lkgf;->h(Landroid/graphics/Rect;Landroid/graphics/Rect;)V

    .line 431
    .line 432
    .line 433
    invoke-virtual {v2}, Landroid/graphics/RectF;->centerX()F

    .line 434
    .line 435
    .line 436
    move-result v0

    .line 437
    mul-float/2addr v0, p1

    .line 438
    invoke-virtual {v2}, Landroid/graphics/RectF;->centerY()F

    .line 439
    .line 440
    .line 441
    move-result p1

    .line 442
    mul-float/2addr p1, v7

    .line 443
    invoke-virtual {v1, v0, p1}, Lkgf;->g(FF)V

    .line 444
    .line 445
    .line 446
    iget p1, v5, Landroid/util/DisplayMetrics;->widthPixels:I

    .line 447
    .line 448
    int-to-float p1, p1

    .line 449
    sub-int/2addr v6, v3

    .line 450
    if-lez v6, :cond_6

    .line 451
    .line 452
    int-to-float v0, v6

    .line 453
    div-float/2addr p1, v0

    .line 454
    iput p1, v1, Lkgf;->i:F

    .line 455
    .line 456
    goto :goto_2

    .line 457
    :cond_4
    sget-object p1, Lkgf;->a:Lxhg;

    .line 458
    .line 459
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 460
    .line 461
    .line 462
    move-result-object p1

    .line 463
    check-cast p1, Lxhd;

    .line 464
    .line 465
    const/16 v2, 0x283

    .line 466
    .line 467
    const-string v3, "UserImageThemeBuilder.java"

    .line 468
    .line 469
    const-string v4, "com/google/android/apps/inputmethod/libs/theme/builder/UserImageThemeBuilder"

    .line 470
    .line 471
    const-string v5, "configureCroppingAndScale"

    .line 472
    .line 473
    invoke-interface {p1, v4, v5, v2, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 474
    .line 475
    .line 476
    move-result-object p1

    .line 477
    check-cast p1, Lxhd;

    .line 478
    .line 479
    const-string v2, "Matrix is not invertible, fallback to whole image."

    .line 480
    .line 481
    invoke-interface {p1, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 482
    .line 483
    .line 484
    iget p1, v1, Lkgf;->f:I

    .line 485
    .line 486
    iget v2, v1, Lkgf;->g:I

    .line 487
    .line 488
    new-instance v3, Landroid/graphics/Rect;

    .line 489
    .line 490
    invoke-direct {v3, v0, v0, p1, v2}, Landroid/graphics/Rect;-><init>(IIII)V

    .line 491
    .line 492
    .line 493
    invoke-virtual {v1, v3, v3}, Lkgf;->h(Landroid/graphics/Rect;Landroid/graphics/Rect;)V

    .line 494
    .line 495
    .line 496
    goto :goto_2

    .line 497
    :cond_5
    move-object p1, p0

    .line 498
    check-cast p1, Lkgb;

    .line 499
    .line 500
    invoke-virtual {p1}, Lkgb;->e()V

    .line 501
    .line 502
    .line 503
    :cond_6
    :goto_2
    check-cast p0, Lkgb;

    .line 504
    .line 505
    iget-object p0, p0, Lkgb;->e:Lkgc;

    .line 506
    .line 507
    invoke-interface {p0}, Lkgc;->x()V

    .line 508
    .line 509
    .line 510
    return-void

    .line 511
    :pswitch_13
    iget-object p0, p0, Lkhb;->a:Ljava/lang/Object;

    .line 512
    .line 513
    check-cast p0, Lkhe;

    .line 514
    .line 515
    iget-object p1, p0, Lkhe;->b:Landroid/content/Context;

    .line 516
    .line 517
    iget-object v2, p0, Lkhe;->h:Lkih;

    .line 518
    .line 519
    invoke-static {p1}, Lkih;->c(Landroid/content/Context;)Lkih;

    .line 520
    .line 521
    .line 522
    move-result-object v3

    .line 523
    invoke-virtual {v2, v3}, Lkih;->equals(Ljava/lang/Object;)Z

    .line 524
    .line 525
    .line 526
    move-result v2

    .line 527
    if-nez v2, :cond_7

    .line 528
    .line 529
    iget-object v2, p0, Lkhe;->d:Lqhw;

    .line 530
    .line 531
    sget-object v3, Lrvs;->o:Lrvs;

    .line 532
    .line 533
    iget-object v4, p0, Lkhe;->h:Lkih;

    .line 534
    .line 535
    invoke-virtual {v4, p1}, Lkih;->k(Landroid/content/Context;)Lrvt;

    .line 536
    .line 537
    .line 538
    move-result-object v4

    .line 539
    new-array v5, v1, [Ljava/lang/Object;

    .line 540
    .line 541
    aput-object v4, v5, v0

    .line 542
    .line 543
    invoke-interface {v2, v3, v5}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 544
    .line 545
    .line 546
    sget-object v3, Lrvs;->b:Lrvs;

    .line 547
    .line 548
    iget v4, p0, Lkhe;->g:I

    .line 549
    .line 550
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 551
    .line 552
    .line 553
    move-result-object v4

    .line 554
    new-array v5, v1, [Ljava/lang/Object;

    .line 555
    .line 556
    aput-object v4, v5, v0

    .line 557
    .line 558
    invoke-interface {v2, v3, v5}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 559
    .line 560
    .line 561
    :cond_7
    iget-object v2, p0, Lkhe;->h:Lkih;

    .line 562
    .line 563
    invoke-static {p1, v2}, Lkib;->d(Landroid/content/Context;Lkih;)Z

    .line 564
    .line 565
    .line 566
    move-result v3

    .line 567
    if-eqz v3, :cond_9

    .line 568
    .line 569
    new-instance v3, Ljava/util/ArrayList;

    .line 570
    .line 571
    invoke-static {p1, v1}, Lkib;->a(Landroid/content/Context;Z)Ljava/util/List;

    .line 572
    .line 573
    .line 574
    move-result-object v4

    .line 575
    invoke-direct {v3, v4}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 576
    .line 577
    .line 578
    invoke-interface {v3, v2}, Ljava/util/List;->remove(Ljava/lang/Object;)Z

    .line 579
    .line 580
    .line 581
    invoke-interface {v3, v0, v2}, Ljava/util/List;->add(ILjava/lang/Object;)V

    .line 582
    .line 583
    .line 584
    :goto_3
    invoke-interface {v3}, Ljava/util/List;->size()I

    .line 585
    .line 586
    .line 587
    move-result v2

    .line 588
    const/16 v4, 0xa

    .line 589
    .line 590
    if-le v2, v4, :cond_8

    .line 591
    .line 592
    invoke-interface {v3}, Ljava/util/List;->size()I

    .line 593
    .line 594
    .line 595
    move-result v2

    .line 596
    add-int/lit8 v2, v2, -0x1

    .line 597
    .line 598
    invoke-interface {v3, v2}, Ljava/util/List;->remove(I)Ljava/lang/Object;

    .line 599
    .line 600
    .line 601
    goto :goto_3

    .line 602
    :cond_8
    invoke-static {p1, v3}, Lkib;->c(Landroid/content/Context;Ljava/util/List;)V

    .line 603
    .line 604
    .line 605
    :cond_9
    iget-object v2, p0, Lkhe;->h:Lkih;

    .line 606
    .line 607
    invoke-virtual {v2}, Lkih;->n()V

    .line 608
    .line 609
    .line 610
    iget v2, p0, Lkhe;->j:I

    .line 611
    .line 612
    const/4 v3, 0x0

    .line 613
    invoke-static {p1, v3}, Lqzm;->H(Landroid/content/Context;Ljava/lang/String;)Lqzm;

    .line 614
    .line 615
    .line 616
    move-result-object v4

    .line 617
    const v5, 0x7f140acf

    .line 618
    .line 619
    .line 620
    invoke-virtual {v4, v5}, Lcgm;->v(I)V

    .line 621
    .line 622
    .line 623
    invoke-static {p1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 624
    .line 625
    .line 626
    move-result-object p1

    .line 627
    const v4, 0x7f140958

    .line 628
    .line 629
    .line 630
    invoke-static {v2}, Lpjh;->bK(I)Z

    .line 631
    .line 632
    .line 633
    move-result v5

    .line 634
    invoke-virtual {p1, v4, v5}, Lcgm;->q(IZ)V

    .line 635
    .line 636
    .line 637
    const v4, 0x7f140962

    .line 638
    .line 639
    .line 640
    if-eqz v2, :cond_b

    .line 641
    .line 642
    if-eq v2, v1, :cond_a

    .line 643
    .line 644
    const/4 v0, 0x2

    .line 645
    if-ne v2, v0, :cond_c

    .line 646
    .line 647
    invoke-virtual {p1, v4, v1}, Lcgm;->q(IZ)V

    .line 648
    .line 649
    .line 650
    goto :goto_4

    .line 651
    :cond_a
    invoke-virtual {p1, v4, v0}, Lcgm;->q(IZ)V

    .line 652
    .line 653
    .line 654
    goto :goto_4

    .line 655
    :cond_b
    invoke-virtual {p1, v4}, Lcgm;->v(I)V

    .line 656
    .line 657
    .line 658
    :cond_c
    :goto_4
    iget-object p1, p0, Lkhe;->m:Lkhk;

    .line 659
    .line 660
    iget-object v0, p0, Lkhe;->f:Ljava/lang/String;

    .line 661
    .line 662
    iget-object v2, p0, Lkhe;->h:Lkih;

    .line 663
    .line 664
    iget-object v4, p1, Lkhk;->n:Ljava/io/File;

    .line 665
    .line 666
    if-eqz v4, :cond_f

    .line 667
    .line 668
    iput-object v3, p1, Lkhk;->n:Ljava/io/File;

    .line 669
    .line 670
    iget-object v3, p1, Lkhk;->g:Lkht;

    .line 671
    .line 672
    iget v4, p1, Lkhk;->h:I

    .line 673
    .line 674
    invoke-virtual {v3, v4}, Lkht;->y(I)Lkhs;

    .line 675
    .line 676
    .line 677
    move-result-object v3

    .line 678
    new-instance v4, Lkho;

    .line 679
    .line 680
    invoke-direct {v4, v0, v2}, Lkho;-><init>(Ljava/lang/String;Lkih;)V

    .line 681
    .line 682
    .line 683
    iget-object v0, v3, Lkhs;->e:Ljava/util/List;

    .line 684
    .line 685
    invoke-interface {v0, v1, v4}, Ljava/util/List;->add(ILjava/lang/Object;)V

    .line 686
    .line 687
    .line 688
    iget-object v0, v3, Lkhs;->f:Ljava/util/List;

    .line 689
    .line 690
    sget-object v4, Lkhn;->a:Lkhn;

    .line 691
    .line 692
    invoke-interface {v0, v1, v4}, Ljava/util/List;->add(ILjava/lang/Object;)V

    .line 693
    .line 694
    .line 695
    iget v0, v3, Lkhs;->g:I

    .line 696
    .line 697
    if-le v0, v1, :cond_e

    .line 698
    .line 699
    iget v4, v3, Lkhs;->h:I

    .line 700
    .line 701
    if-ne v4, v0, :cond_d

    .line 702
    .line 703
    add-int/lit8 v4, v4, -0x1

    .line 704
    .line 705
    iput v4, v3, Lkhs;->h:I

    .line 706
    .line 707
    add-int/lit8 v0, v0, -0x1

    .line 708
    .line 709
    invoke-virtual {v3, v0}, Ljx;->n(I)V

    .line 710
    .line 711
    .line 712
    :cond_d
    iget v0, v3, Lkhs;->h:I

    .line 713
    .line 714
    add-int/2addr v0, v1

    .line 715
    iput v0, v3, Lkhs;->h:I

    .line 716
    .line 717
    invoke-virtual {v3, v1}, Ljx;->gR(I)V

    .line 718
    .line 719
    .line 720
    :cond_e
    iget v0, p1, Lkhk;->h:I

    .line 721
    .line 722
    iput v0, p1, Lkhk;->j:I

    .line 723
    .line 724
    :cond_f
    iget v0, p1, Lkhk;->j:I

    .line 725
    .line 726
    invoke-virtual {p1, v0, v2}, Lkhk;->m(ILkih;)V

    .line 727
    .line 728
    .line 729
    iget-boolean v0, p1, Lkhk;->e:Z

    .line 730
    .line 731
    if-eqz v0, :cond_10

    .line 732
    .line 733
    iget-object p1, p1, Lkhk;->t:Lnyp;

    .line 734
    .line 735
    iget-object p1, p1, Lnyp;->a:Ljava/lang/Object;

    .line 736
    .line 737
    sget-object v0, Lnqi;->b:Lnqi;

    .line 738
    .line 739
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 740
    .line 741
    .line 742
    new-instance v1, Lkfa;

    .line 743
    .line 744
    const/4 v2, 0x5

    .line 745
    invoke-direct {v1, p1, v2}, Lkfa;-><init>(Ljava/lang/Object;I)V

    .line 746
    .line 747
    .line 748
    invoke-interface {v0, v1}, Lycf;->hV(Ljava/lang/Runnable;)Lycb;

    .line 749
    .line 750
    .line 751
    :cond_10
    iget-object p0, p0, Lkhe;->n:Lnyp;

    .line 752
    .line 753
    invoke-virtual {p0}, Lnyp;->w()V

    .line 754
    .line 755
    .line 756
    return-void

    .line 757
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_13
        :pswitch_12
        :pswitch_11
        :pswitch_10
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
