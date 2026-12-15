.class public final synthetic Lfmk;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p3, p0, Lfmk;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lfmk;->b:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Lfmk;->a:Ljava/lang/Object;

    .line 9
    .line 10
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V
    .locals 0

    .line 11
    iput p3, p0, Lfmk;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lfmk;->a:Ljava/lang/Object;

    iput-object p2, p0, Lfmk;->b:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final run()V
    .locals 13

    .line 1
    iget v0, p0, Lfmk;->$cid:I

    .line 2
    .line 3
    const/high16 v1, 0x3f800000    # 1.0f

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    const/4 v3, 0x1

    .line 7
    packed-switch v0, :pswitch_data_0

    .line 8
    .line 9
    .line 10
    iget-object v0, p0, Lfmk;->a:Ljava/lang/Object;

    .line 11
    .line 12
    sget-object v1, Lgyk;->a:Lgyk;

    .line 13
    .line 14
    new-array v3, v3, [Ljava/lang/Object;

    .line 15
    .line 16
    aput-object v0, v3, v2

    .line 17
    .line 18
    iget-object p0, p0, Lfmk;->b:Ljava/lang/Object;

    .line 19
    .line 20
    check-cast p0, Lgnv;

    .line 21
    .line 22
    iget-object p0, p0, Lgnv;->b:Lqhw;

    .line 23
    .line 24
    invoke-interface {p0, v1, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 25
    .line 26
    .line 27
    return-void

    .line 28
    :pswitch_0
    iget-object v0, p0, Lfmk;->b:Ljava/lang/Object;

    .line 29
    .line 30
    move-object v1, v0

    .line 31
    check-cast v1, Lghv;

    .line 32
    .line 33
    iput-boolean v3, v1, Lghv;->h:Z

    .line 34
    .line 35
    iget-object p0, p0, Lfmk;->a:Ljava/lang/Object;

    .line 36
    .line 37
    iget-object v4, v1, Lghv;->l:Lnrb;

    .line 38
    .line 39
    if-ne v4, p0, :cond_0

    .line 40
    .line 41
    check-cast p0, Lnrb;

    .line 42
    .line 43
    invoke-virtual {p0, v2}, Lnrb;->d(Z)V

    .line 44
    .line 45
    .line 46
    :cond_0
    move-object p0, v0

    .line 47
    check-cast p0, Lojv;

    .line 48
    .line 49
    invoke-virtual {p0}, Lojv;->ag()Landroid/content/Context;

    .line 50
    .line 51
    .line 52
    move-result-object v4

    .line 53
    iget-object v5, v1, Lghv;->e:Landroid/view/View;

    .line 54
    .line 55
    if-eqz v5, :cond_3

    .line 56
    .line 57
    if-eqz v4, :cond_3

    .line 58
    .line 59
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 60
    .line 61
    .line 62
    move-result-object v6

    .line 63
    invoke-virtual {v6}, Loki;->E()Lqxf;

    .line 64
    .line 65
    .line 66
    move-result-object v6

    .line 67
    const v7, 0x7f0e00d6

    .line 68
    .line 69
    .line 70
    invoke-interface {v6, v4, v7}, Lqxf;->d(Landroid/content/Context;I)Landroid/view/View;

    .line 71
    .line 72
    .line 73
    move-result-object v4

    .line 74
    check-cast v4, Lcom/google/android/libraries/inputmethod/widgets/RingAnimationView;

    .line 75
    .line 76
    iput-object v4, v1, Lghv;->i:Lcom/google/android/libraries/inputmethod/widgets/RingAnimationView;

    .line 77
    .line 78
    iget-object v7, v1, Lghv;->i:Lcom/google/android/libraries/inputmethod/widgets/RingAnimationView;

    .line 79
    .line 80
    const v4, 0x7f0b05ae

    .line 81
    .line 82
    .line 83
    invoke-virtual {v5, v4}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 84
    .line 85
    .line 86
    move-result-object v4

    .line 87
    const v5, 0x7f0b03c6

    .line 88
    .line 89
    .line 90
    invoke-virtual {v4, v5}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 91
    .line 92
    .line 93
    move-result-object v8

    .line 94
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 95
    .line 96
    .line 97
    move-result-object p0

    .line 98
    invoke-virtual {p0}, Loki;->l()Landroid/view/View;

    .line 99
    .line 100
    .line 101
    move-result-object p0

    .line 102
    const/4 v4, -0x1

    .line 103
    if-eqz p0, :cond_1

    .line 104
    .line 105
    const/4 v5, 0x2

    .line 106
    new-array v9, v5, [I

    .line 107
    .line 108
    new-array v5, v5, [I

    .line 109
    .line 110
    invoke-virtual {v8}, Landroid/view/View;->getHeight()I

    .line 111
    .line 112
    .line 113
    move-result v10

    .line 114
    invoke-virtual {v8, v9}, Landroid/view/View;->getLocationOnScreen([I)V

    .line 115
    .line 116
    .line 117
    invoke-virtual {p0, v5}, Landroid/view/View;->getLocationOnScreen([I)V

    .line 118
    .line 119
    .line 120
    aget v5, v5, v3

    .line 121
    .line 122
    invoke-virtual {p0}, Landroid/view/View;->getHeight()I

    .line 123
    .line 124
    .line 125
    move-result p0

    .line 126
    add-int/2addr v5, p0

    .line 127
    aget p0, v9, v3

    .line 128
    .line 129
    div-int/lit8 v9, v10, 0x2

    .line 130
    .line 131
    add-int/2addr p0, v9

    .line 132
    sub-int/2addr v5, p0

    .line 133
    shl-int/lit8 p0, v5, 0x1

    .line 134
    .line 135
    if-le p0, v10, :cond_1

    .line 136
    .line 137
    move v4, v5

    .line 138
    :cond_1
    shl-int/2addr v4, v3

    .line 139
    if-lez v4, :cond_2

    .line 140
    .line 141
    invoke-virtual {v7}, Lcom/google/android/libraries/inputmethod/widgets/RingAnimationView;->b()I

    .line 142
    .line 143
    .line 144
    move-result p0

    .line 145
    if-ge v4, p0, :cond_2

    .line 146
    .line 147
    invoke-virtual {v7}, Lcom/google/android/libraries/inputmethod/widgets/RingAnimationView;->c()I

    .line 148
    .line 149
    .line 150
    move-result p0

    .line 151
    mul-int/2addr p0, v4

    .line 152
    invoke-virtual {v7}, Lcom/google/android/libraries/inputmethod/widgets/RingAnimationView;->b()I

    .line 153
    .line 154
    .line 155
    move-result v3

    .line 156
    div-int/2addr p0, v3

    .line 157
    invoke-virtual {v7, p0, v4}, Lcom/google/android/libraries/inputmethod/widgets/RingAnimationView;->d(II)V

    .line 158
    .line 159
    .line 160
    :cond_2
    const/4 v11, 0x0

    .line 161
    const/4 v12, 0x0

    .line 162
    const v9, 0x8b33

    .line 163
    .line 164
    .line 165
    const/4 v10, 0x0

    .line 166
    invoke-static/range {v6 .. v12}, Lrfl;->i(Lqxf;Landroid/view/View;Landroid/view/View;IIILandroid/animation/Animator;)V

    .line 167
    .line 168
    .line 169
    invoke-virtual {v7}, Lcom/google/android/libraries/inputmethod/widgets/RingAnimationView;->f()V

    .line 170
    .line 171
    .line 172
    const p0, 0x7f0b0775

    .line 173
    .line 174
    .line 175
    invoke-virtual {v7, p0}, Lcom/google/android/libraries/inputmethod/widgets/RingAnimationView;->findViewById(I)Landroid/view/View;

    .line 176
    .line 177
    .line 178
    move-result-object p0

    .line 179
    if-eqz p0, :cond_3

    .line 180
    .line 181
    new-instance v3, Lghs;

    .line 182
    .line 183
    invoke-direct {v3, v0, v2}, Lghs;-><init>(Ljava/lang/Object;I)V

    .line 184
    .line 185
    .line 186
    invoke-virtual {p0, v3}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 187
    .line 188
    .line 189
    :cond_3
    iget-object p0, v1, Lghv;->k:Lsgf;

    .line 190
    .line 191
    const-string v0, "emoji_mistap_banner_shown"

    .line 192
    .line 193
    invoke-virtual {p0, v0}, Lsgf;->c(Ljava/lang/String;)Lycb;

    .line 194
    .line 195
    .line 196
    iget-object p0, v1, Lghv;->j:Lqhw;

    .line 197
    .line 198
    sget-object v0, Lghr;->a:Lghr;

    .line 199
    .line 200
    new-array v1, v2, [Ljava/lang/Object;

    .line 201
    .line 202
    invoke-interface {p0, v0, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 203
    .line 204
    .line 205
    return-void

    .line 206
    :pswitch_1
    iget-object v0, p0, Lfmk;->a:Ljava/lang/Object;

    .line 207
    .line 208
    iget-object p0, p0, Lfmk;->b:Ljava/lang/Object;

    .line 209
    .line 210
    check-cast p0, Lghd;

    .line 211
    .line 212
    check-cast v0, Lpgc;

    .line 213
    .line 214
    invoke-virtual {p0, v0}, Lghd;->l(Lpgc;)V

    .line 215
    .line 216
    .line 217
    return-void

    .line 218
    :pswitch_2
    iget-object v0, p0, Lfmk;->a:Ljava/lang/Object;

    .line 219
    .line 220
    check-cast v0, Lggw;

    .line 221
    .line 222
    iget-boolean v1, v0, Lggw;->h:Z

    .line 223
    .line 224
    if-eqz v1, :cond_6

    .line 225
    .line 226
    iget-object p0, p0, Lfmk;->b:Ljava/lang/Object;

    .line 227
    .line 228
    if-eqz p0, :cond_6

    .line 229
    .line 230
    check-cast p0, Landroid/view/SurfaceView;

    .line 231
    .line 232
    const/16 v1, 0x8

    .line 233
    .line 234
    invoke-virtual {p0, v1}, Landroid/view/SurfaceView;->setVisibility(I)V

    .line 235
    .line 236
    .line 237
    iput-boolean v2, v0, Lggw;->h:Z

    .line 238
    .line 239
    return-void

    .line 240
    :pswitch_3
    iget-object v0, p0, Lfmk;->a:Ljava/lang/Object;

    .line 241
    .line 242
    check-cast v0, Lcgm;

    .line 243
    .line 244
    const-string v1, "pref_device_intelligence_onboarding_displayed"

    .line 245
    .line 246
    invoke-virtual {v0, v1, v3}, Lcgm;->f(Ljava/lang/String;Z)V

    .line 247
    .line 248
    .line 249
    iget-object p0, p0, Lfmk;->b:Ljava/lang/Object;

    .line 250
    .line 251
    check-cast p0, Lgge;

    .line 252
    .line 253
    iput-boolean v3, p0, Lgge;->c:Z

    .line 254
    .line 255
    sget-object p0, Lgge;->a:Lxhg;

    .line 256
    .line 257
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 258
    .line 259
    .line 260
    move-result-object p0

    .line 261
    check-cast p0, Lxhd;

    .line 262
    .line 263
    const/16 v0, 0x372

    .line 264
    .line 265
    const-string v1, "DeviceIntelligenceExtension.java"

    .line 266
    .line 267
    const-string v2, "com/google/android/apps/inputmethod/libs/deviceintelligence/impl/DeviceIntelligenceExtension"

    .line 268
    .line 269
    const-string v3, "maybeShowAutofillOnboarding"

    .line 270
    .line 271
    invoke-interface {p0, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 272
    .line 273
    .line 274
    move-result-object p0

    .line 275
    check-cast p0, Lxhd;

    .line 276
    .line 277
    const-string v0, "device intelligence onboarding displayed"

    .line 278
    .line 279
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 280
    .line 281
    .line 282
    return-void

    .line 283
    :pswitch_4
    iget-object v0, p0, Lfmk;->b:Ljava/lang/Object;

    .line 284
    .line 285
    check-cast v0, Lgcm;

    .line 286
    .line 287
    iget-object v0, v0, Lgcm;->b:Lpac;

    .line 288
    .line 289
    iget-object p0, p0, Lfmk;->a:Ljava/lang/Object;

    .line 290
    .line 291
    check-cast p0, Lojj;

    .line 292
    .line 293
    invoke-interface {v0, p0}, Lpac;->h(Lojj;)V

    .line 294
    .line 295
    .line 296
    return-void

    .line 297
    :pswitch_5
    iget-object v0, p0, Lfmk;->a:Ljava/lang/Object;

    .line 298
    .line 299
    new-array v1, v3, [Ljava/lang/Object;

    .line 300
    .line 301
    aput-object v0, v1, v2

    .line 302
    .line 303
    iget-object p0, p0, Lfmk;->b:Ljava/lang/Object;

    .line 304
    .line 305
    check-cast p0, Landroid/content/Context;

    .line 306
    .line 307
    const v0, 0x7f14083d

    .line 308
    .line 309
    .line 310
    invoke-virtual {p0, v0, v1}, Landroid/content/Context;->getString(I[Ljava/lang/Object;)Ljava/lang/String;

    .line 311
    .line 312
    .line 313
    move-result-object v1

    .line 314
    const v0, 0x7f14018e

    .line 315
    .line 316
    .line 317
    invoke-virtual {p0, v0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 318
    .line 319
    .line 320
    move-result-object v2

    .line 321
    const v0, 0x7f1404f3

    .line 322
    .line 323
    .line 324
    invoke-virtual {p0, v0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 325
    .line 326
    .line 327
    move-result-object v3

    .line 328
    new-instance v4, Lfep;

    .line 329
    .line 330
    const/4 p0, 0x4

    .line 331
    invoke-direct {v4, p0}, Lfep;-><init>(I)V

    .line 332
    .line 333
    .line 334
    const-string v0, "image_paste_failed_toast"

    .line 335
    .line 336
    const/4 v5, 0x0

    .line 337
    invoke-static/range {v0 .. v5}, Lrxi;->b(Ljava/lang/String;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Landroid/view/View$OnClickListener;Landroid/view/View$OnClickListener;)Loyq;

    .line 338
    .line 339
    .line 340
    move-result-object p0

    .line 341
    invoke-virtual {p0}, Loyq;->a()Loyz;

    .line 342
    .line 343
    .line 344
    move-result-object p0

    .line 345
    invoke-static {p0}, Loyi;->a(Loyz;)V

    .line 346
    .line 347
    .line 348
    return-void

    .line 349
    :pswitch_6
    iget-object v0, p0, Lfmk;->b:Ljava/lang/Object;

    .line 350
    .line 351
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;

    .line 352
    .line 353
    iget-object v0, v0, Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;->y:Landroid/content/Context;

    .line 354
    .line 355
    iget-object p0, p0, Lfmk;->a:Ljava/lang/Object;

    .line 356
    .line 357
    invoke-static {v0, p0}, Lfsg;->i(Landroid/content/Context;Ljava/util/Collection;)V

    .line 358
    .line 359
    .line 360
    return-void

    .line 361
    :pswitch_7
    sget-object v0, Lfsg;->a:Lxhg;

    .line 362
    .line 363
    iget-object v0, p0, Lfmk;->a:Ljava/lang/Object;

    .line 364
    .line 365
    new-instance v1, Ljava/util/ArrayList;

    .line 366
    .line 367
    invoke-interface {v0}, Ljava/util/Collection;->size()I

    .line 368
    .line 369
    .line 370
    move-result v2

    .line 371
    invoke-direct {v1, v2}, Ljava/util/ArrayList;-><init>(I)V

    .line 372
    .line 373
    .line 374
    invoke-interface {v0}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 375
    .line 376
    .line 377
    move-result-object v0

    .line 378
    :goto_0
    iget-object v2, p0, Lfmk;->b:Ljava/lang/Object;

    .line 379
    .line 380
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 381
    .line 382
    .line 383
    move-result v4

    .line 384
    check-cast v2, Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;

    .line 385
    .line 386
    iget-object v2, v2, Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;->y:Landroid/content/Context;

    .line 387
    .line 388
    if-eqz v4, :cond_4

    .line 389
    .line 390
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 391
    .line 392
    .line 393
    move-result-object v4

    .line 394
    check-cast v4, Lfqz;

    .line 395
    .line 396
    iget-wide v5, v4, Lfqz;->d:J

    .line 397
    .line 398
    invoke-static {v2, v3, v5, v6}, Lfsg;->d(Landroid/content/Context;IJ)Landroid/net/Uri;

    .line 399
    .line 400
    .line 401
    move-result-object v2

    .line 402
    invoke-static {v2, v4}, Lfsg;->b(Landroid/net/Uri;Lfqz;)Landroid/content/ContentProviderOperation;

    .line 403
    .line 404
    .line 405
    move-result-object v2

    .line 406
    invoke-virtual {v1, v2}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 407
    .line 408
    .line 409
    goto :goto_0

    .line 410
    :cond_4
    :try_start_0
    invoke-virtual {v2}, Landroid/content/Context;->getContentResolver()Landroid/content/ContentResolver;

    .line 411
    .line 412
    .line 413
    move-result-object p0

    .line 414
    const-string v0, ".clipboard_content"

    .line 415
    .line 416
    invoke-static {v2, v0}, Lslw;->u(Landroid/content/Context;Ljava/lang/String;)Ljava/lang/String;

    .line 417
    .line 418
    .line 419
    move-result-object v0

    .line 420
    invoke-virtual {p0, v0, v1}, Landroid/content/ContentResolver;->applyBatch(Ljava/lang/String;Ljava/util/ArrayList;)[Landroid/content/ContentProviderResult;
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 421
    .line 422
    .line 423
    return-void

    .line 424
    :catch_0
    move-exception v0

    .line 425
    move-object p0, v0

    .line 426
    sget-object v0, Lfsg;->a:Lxhg;

    .line 427
    .line 428
    sget-object v1, Lood;->a:Lood;

    .line 429
    .line 430
    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 431
    .line 432
    .line 433
    move-result-object v0

    .line 434
    invoke-interface {v0, p0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 435
    .line 436
    .line 437
    move-result-object p0

    .line 438
    check-cast p0, Lxhd;

    .line 439
    .line 440
    const/16 v0, 0x90

    .line 441
    .line 442
    const-string v1, "ClipboardContentProviderUtils.java"

    .line 443
    .line 444
    const-string v2, "com/google/android/apps/inputmethod/libs/clipboard/ClipboardContentProviderUtils"

    .line 445
    .line 446
    const-string v3, "updateItems"

    .line 447
    .line 448
    invoke-interface {p0, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 449
    .line 450
    .line 451
    move-result-object p0

    .line 452
    check-cast p0, Lxhd;

    .line 453
    .line 454
    const-string v0, "pin failed."

    .line 455
    .line 456
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 457
    .line 458
    .line 459
    return-void

    .line 460
    :pswitch_8
    iget-object v0, p0, Lfmk;->a:Ljava/lang/Object;

    .line 461
    .line 462
    iget-object p0, p0, Lfmk;->b:Ljava/lang/Object;

    .line 463
    .line 464
    check-cast p0, Lfsl;

    .line 465
    .line 466
    check-cast v0, Ljava/lang/String;

    .line 467
    .line 468
    invoke-virtual {p0, v0}, Lfsl;->i(Ljava/lang/String;)V

    .line 469
    .line 470
    .line 471
    return-void

    .line 472
    :pswitch_9
    iget-object v0, p0, Lfmk;->b:Ljava/lang/Object;

    .line 473
    .line 474
    check-cast v0, Lfsl;

    .line 475
    .line 476
    iget-object v1, v0, Lfsl;->k:Lfqx;

    .line 477
    .line 478
    iget-object p0, p0, Lfmk;->a:Ljava/lang/Object;

    .line 479
    .line 480
    if-eqz v1, :cond_5

    .line 481
    .line 482
    move-object v3, p0

    .line 483
    check-cast v3, Ljava/lang/String;

    .line 484
    .line 485
    invoke-virtual {v1, v3}, Lfqx;->l(Ljava/lang/String;)V

    .line 486
    .line 487
    .line 488
    :cond_5
    iget-object v0, v0, Lfsl;->v:Ljava/util/ArrayList;

    .line 489
    .line 490
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 491
    .line 492
    .line 493
    move-result v1

    .line 494
    :goto_1
    if-ge v2, v1, :cond_6

    .line 495
    .line 496
    invoke-interface {v0, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 497
    .line 498
    .line 499
    move-result-object v3

    .line 500
    check-cast v3, Lfte;

    .line 501
    .line 502
    move-object v4, p0

    .line 503
    check-cast v4, Ljava/lang/String;

    .line 504
    .line 505
    invoke-interface {v3, v4}, Lfte;->a(Ljava/lang/String;)V

    .line 506
    .line 507
    .line 508
    add-int/lit8 v2, v2, 0x1

    .line 509
    .line 510
    goto :goto_1

    .line 511
    :pswitch_a
    iget-object v0, p0, Lfmk;->b:Ljava/lang/Object;

    .line 512
    .line 513
    iget-object p0, p0, Lfmk;->a:Ljava/lang/Object;

    .line 514
    .line 515
    :try_start_1
    check-cast p0, Lfsl;

    .line 516
    .line 517
    iget-object p0, p0, Lfsl;->b:Landroid/content/Context;

    .line 518
    .line 519
    invoke-virtual {p0}, Landroid/content/Context;->getContentResolver()Landroid/content/ContentResolver;

    .line 520
    .line 521
    .line 522
    move-result-object p0

    .line 523
    sget-object v1, Landroid/provider/MediaStore$Images$Media;->EXTERNAL_CONTENT_URI:Landroid/net/Uri;

    .line 524
    .line 525
    check-cast v0, Landroid/database/ContentObserver;

    .line 526
    .line 527
    invoke-virtual {p0, v1, v3, v0}, Landroid/content/ContentResolver;->registerContentObserver(Landroid/net/Uri;ZLandroid/database/ContentObserver;)V
    :try_end_1
    .catch Ljava/lang/SecurityException; {:try_start_1 .. :try_end_1} :catch_1

    .line 528
    .line 529
    .line 530
    return-void

    .line 531
    :catch_1
    move-exception v0

    .line 532
    move-object p0, v0

    .line 533
    move-object v6, p0

    .line 534
    sget-object p0, Lfsl;->a:Lxhg;

    .line 535
    .line 536
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 537
    .line 538
    .line 539
    move-result-object v0

    .line 540
    const/16 v4, 0x16c

    .line 541
    .line 542
    const-string v5, "ClipboardDataHandler.java"

    .line 543
    .line 544
    const-string v1, "Failed to register screenshots content observer"

    .line 545
    .line 546
    const-string v2, "com/google/android/apps/inputmethod/libs/clipboard/ClipboardDataHandler"

    .line 547
    .line 548
    const-string v3, "registerScreenshotsContentObserver"

    .line 549
    .line 550
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 551
    .line 552
    .line 553
    return-void

    .line 554
    :pswitch_b
    iget-object v0, p0, Lfmk;->a:Ljava/lang/Object;

    .line 555
    .line 556
    move-object v2, v0

    .line 557
    check-cast v2, Lfmo;

    .line 558
    .line 559
    invoke-virtual {v2}, Lfmo;->Q()V

    .line 560
    .line 561
    .line 562
    check-cast v0, Lfnm;

    .line 563
    .line 564
    iget-object v2, v0, Lfnm;->p:Landroid/view/ViewGroup;

    .line 565
    .line 566
    invoke-virtual {v0, v2, v3}, Lfnm;->aj(Landroid/view/ViewGroup;Z)V

    .line 567
    .line 568
    .line 569
    iget-object p0, p0, Lfmk;->b:Ljava/lang/Object;

    .line 570
    .line 571
    check-cast p0, Landroid/view/View;

    .line 572
    .line 573
    invoke-virtual {p0, v1}, Landroid/view/View;->setAlpha(F)V

    .line 574
    .line 575
    .line 576
    goto :goto_2

    .line 577
    :pswitch_c
    iget-object v0, p0, Lfmk;->b:Ljava/lang/Object;

    .line 578
    .line 579
    iget-object p0, p0, Lfmk;->a:Ljava/lang/Object;

    .line 580
    .line 581
    check-cast p0, Lfnm;

    .line 582
    .line 583
    check-cast v0, Landroid/view/View;

    .line 584
    .line 585
    invoke-virtual {p0, v0}, Lfnm;->ak(Landroid/view/View;)V

    .line 586
    .line 587
    .line 588
    goto :goto_2

    .line 589
    :pswitch_d
    iget-object v0, p0, Lfmk;->b:Ljava/lang/Object;

    .line 590
    .line 591
    iget-object p0, p0, Lfmk;->a:Ljava/lang/Object;

    .line 592
    .line 593
    check-cast p0, Lfmv;

    .line 594
    .line 595
    check-cast v0, Landroid/view/View;

    .line 596
    .line 597
    invoke-virtual {p0, v0}, Lfmv;->f(Landroid/view/View;)V

    .line 598
    .line 599
    .line 600
    goto :goto_2

    .line 601
    :pswitch_e
    iget-object v0, p0, Lfmk;->a:Ljava/lang/Object;

    .line 602
    .line 603
    check-cast v0, Lfmo;

    .line 604
    .line 605
    invoke-virtual {v0}, Lfmo;->z()I

    .line 606
    .line 607
    .line 608
    move-result v0

    .line 609
    iget-object p0, p0, Lfmk;->b:Ljava/lang/Object;

    .line 610
    .line 611
    check-cast p0, Landroid/view/View;

    .line 612
    .line 613
    invoke-virtual {p0, v0}, Landroid/view/View;->setVisibility(I)V

    .line 614
    .line 615
    .line 616
    goto :goto_2

    .line 617
    :pswitch_f
    iget-object v0, p0, Lfmk;->a:Ljava/lang/Object;

    .line 618
    .line 619
    check-cast v0, Lfmo;

    .line 620
    .line 621
    invoke-virtual {v0}, Lfmo;->x()I

    .line 622
    .line 623
    .line 624
    move-result v0

    .line 625
    iget-object p0, p0, Lfmk;->b:Ljava/lang/Object;

    .line 626
    .line 627
    check-cast p0, Landroid/view/View;

    .line 628
    .line 629
    invoke-virtual {p0, v0}, Landroid/view/View;->setVisibility(I)V

    .line 630
    .line 631
    .line 632
    goto :goto_2

    .line 633
    :pswitch_10
    iget-object v0, p0, Lfmk;->a:Ljava/lang/Object;

    .line 634
    .line 635
    check-cast v0, Lfmo;

    .line 636
    .line 637
    iget-object v0, v0, Lfmo;->b:Ljava/util/function/Consumer;

    .line 638
    .line 639
    iget-object p0, p0, Lfmk;->b:Ljava/lang/Object;

    .line 640
    .line 641
    invoke-static {v0, p0}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Consumer;Ljava/lang/Object;)V

    .line 642
    .line 643
    .line 644
    goto :goto_2

    .line 645
    :pswitch_11
    iget-object v0, p0, Lfmk;->b:Ljava/lang/Object;

    .line 646
    .line 647
    check-cast v0, Landroid/view/View;

    .line 648
    .line 649
    invoke-virtual {v0, v1}, Landroid/view/View;->setAlpha(F)V

    .line 650
    .line 651
    .line 652
    iget-object p0, p0, Lfmk;->a:Ljava/lang/Object;

    .line 653
    .line 654
    check-cast p0, Lfmo;

    .line 655
    .line 656
    iget-object v0, p0, Lfmo;->f:Lfmg;

    .line 657
    .line 658
    sget-object v1, Lfmg;->f:Lfmg;

    .line 659
    .line 660
    if-ne v0, v1, :cond_6

    .line 661
    .line 662
    invoke-virtual {p0}, Lfmo;->i()V

    .line 663
    .line 664
    .line 665
    goto :goto_2

    .line 666
    :pswitch_12
    iget-object v0, p0, Lfmk;->b:Ljava/lang/Object;

    .line 667
    .line 668
    check-cast v0, Lfmf;

    .line 669
    .line 670
    iget-object v1, v0, Lfmf;->e:Lfmg;

    .line 671
    .line 672
    sget-object v2, Lfmg;->d:Lfmg;

    .line 673
    .line 674
    if-ne v1, v2, :cond_6

    .line 675
    .line 676
    iget-object p0, p0, Lfmk;->a:Ljava/lang/Object;

    .line 677
    .line 678
    invoke-virtual {v0}, Lfmf;->a()Lflz;

    .line 679
    .line 680
    .line 681
    move-result-object v0

    .line 682
    invoke-interface {v0, p0}, Lflz;->p(Ljava/lang/CharSequence;)V

    .line 683
    .line 684
    .line 685
    goto :goto_2

    .line 686
    :pswitch_13
    iget-object v0, p0, Lfmk;->a:Ljava/lang/Object;

    .line 687
    .line 688
    check-cast v0, Lfmo;

    .line 689
    .line 690
    iget-object v1, v0, Lfmo;->i:Llxg;

    .line 691
    .line 692
    iget-object p0, p0, Lfmk;->b:Ljava/lang/Object;

    .line 693
    .line 694
    if-ne v1, p0, :cond_6

    .line 695
    .line 696
    invoke-virtual {v0}, Lfmo;->N()V

    .line 697
    .line 698
    .line 699
    :cond_6
    :goto_2
    return-void

    .line 700
    nop

    .line 701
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
