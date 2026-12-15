.class public final synthetic Lpai;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Lpai;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lpai;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final run()V
    .locals 14

    .line 1
    iget v0, p0, Lpai;->$cid:I

    .line 2
    .line 3
    const-string v1, "pref_key_inline_suggestion_rejected_count"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    const/4 v3, 0x1

    .line 7
    const/4 v4, 0x0

    .line 8
    packed-switch v0, :pswitch_data_0

    .line 9
    .line 10
    .line 11
    iget-object p0, p0, Lpai;->a:Ljava/lang/Object;

    .line 12
    .line 13
    check-cast p0, Lpiq;

    .line 14
    .line 15
    iput-object v2, p0, Lpiq;->B:Lqpd;

    .line 16
    .line 17
    iget-object v0, p0, Lpiq;->D:Lpio;

    .line 18
    .line 19
    if-nez v0, :cond_6

    .line 20
    .line 21
    iget-object v0, p0, Lpiq;->n:Lpid;

    .line 22
    .line 23
    invoke-virtual {v0}, Lpid;->c()Lxaf;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    invoke-virtual {v0}, Lxaf;->isEmpty()Z

    .line 28
    .line 29
    .line 30
    move-result v1

    .line 31
    if-eqz v1, :cond_5

    .line 32
    .line 33
    invoke-virtual {p0}, Lpiq;->af()V

    .line 34
    .line 35
    .line 36
    invoke-virtual {p0}, Lpiq;->K()Lxaf;

    .line 37
    .line 38
    .line 39
    move-result-object v0

    .line 40
    goto/16 :goto_0

    .line 41
    .line 42
    :pswitch_0
    iget-object p0, p0, Lpai;->a:Ljava/lang/Object;

    .line 43
    .line 44
    check-cast p0, Lpiq;

    .line 45
    .line 46
    invoke-virtual {p0}, Lpiq;->ab()V

    .line 47
    .line 48
    .line 49
    return-void

    .line 50
    :pswitch_1
    new-instance v0, Landroid/content/IntentFilter;

    .line 51
    .line 52
    const-string v1, "android.intent.action.LOCALE_CHANGED"

    .line 53
    .line 54
    invoke-direct {v0, v1}, Landroid/content/IntentFilter;-><init>(Ljava/lang/String;)V

    .line 55
    .line 56
    .line 57
    iget-object p0, p0, Lpai;->a:Ljava/lang/Object;

    .line 58
    .line 59
    check-cast p0, Lpiq;

    .line 60
    .line 61
    iget-object v1, p0, Lpiq;->V:Landroid/content/BroadcastReceiver;

    .line 62
    .line 63
    iget-object p0, p0, Lpiq;->k:Landroid/content/Context;

    .line 64
    .line 65
    invoke-static {p0, v1, v0, v4}, Lpjh;->aS(Landroid/content/Context;Landroid/content/BroadcastReceiver;Landroid/content/IntentFilter;Z)Landroid/content/Intent;

    .line 66
    .line 67
    .line 68
    return-void

    .line 69
    :pswitch_2
    iget-object p0, p0, Lpai;->a:Ljava/lang/Object;

    .line 70
    .line 71
    check-cast p0, Lpha;

    .line 72
    .line 73
    iget-boolean v0, p0, Lpha;->d:Z

    .line 74
    .line 75
    if-nez v0, :cond_6

    .line 76
    .line 77
    iget-object v0, p0, Lpha;->a:Landroid/companion/virtual/VirtualDeviceManager;

    .line 78
    .line 79
    if-eqz v0, :cond_6

    .line 80
    .line 81
    invoke-static {v0}, Low$$ExternalSyntheticApiModelOutline1;->m(Landroid/companion/virtual/VirtualDeviceManager;)Ljava/util/List;

    .line 82
    .line 83
    .line 84
    move-result-object v0

    .line 85
    invoke-static {v0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 86
    .line 87
    .line 88
    move-result-object v0

    .line 89
    new-instance v1, Lovl;

    .line 90
    .line 91
    const/4 v2, 0x4

    .line 92
    invoke-direct {v1, v2}, Lovl;-><init>(I)V

    .line 93
    .line 94
    .line 95
    invoke-interface {v0, v1}, Lj$/util/stream/Stream;->flatMapToInt(Ljava/util/function/Function;)Lj$/util/stream/IntStream;

    .line 96
    .line 97
    .line 98
    move-result-object v0

    .line 99
    invoke-interface {v0}, Lj$/util/stream/IntStream;->boxed()Lj$/util/stream/Stream;

    .line 100
    .line 101
    .line 102
    move-result-object v0

    .line 103
    sget-object v1, Lwwd;->b:Lj$/util/stream/Collector;

    .line 104
    .line 105
    invoke-interface {v0, v1}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 106
    .line 107
    .line 108
    move-result-object v0

    .line 109
    check-cast v0, Lxaf;

    .line 110
    .line 111
    iget-object v1, p0, Lpha;->c:Lxaf;

    .line 112
    .line 113
    invoke-virtual {v0, v1}, Lxaf;->equals(Ljava/lang/Object;)Z

    .line 114
    .line 115
    .line 116
    move-result v1

    .line 117
    if-nez v1, :cond_6

    .line 118
    .line 119
    iput-object v0, p0, Lpha;->c:Lxaf;

    .line 120
    .line 121
    iget-object p0, p0, Lpha;->b:Ljava/lang/Runnable;

    .line 122
    .line 123
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 124
    .line 125
    .line 126
    return-void

    .line 127
    :pswitch_3
    iget-object p0, p0, Lpai;->a:Ljava/lang/Object;

    .line 128
    .line 129
    check-cast p0, Lpgv;

    .line 130
    .line 131
    iget-object p0, p0, Lpgv;->a:Lpgw;

    .line 132
    .line 133
    invoke-virtual {p0, v4}, Lpgw;->e(I)V

    .line 134
    .line 135
    .line 136
    return-void

    .line 137
    :pswitch_4
    iget-object p0, p0, Lpai;->a:Ljava/lang/Object;

    .line 138
    .line 139
    check-cast p0, Lpgw;

    .line 140
    .line 141
    invoke-virtual {p0}, Lpgw;->d()V

    .line 142
    .line 143
    .line 144
    return-void

    .line 145
    :pswitch_5
    sget-object v0, Lpfp;->a:Lxhg;

    .line 146
    .line 147
    sget-object v0, Lpfu;->a:Lxhg;

    .line 148
    .line 149
    const-string v0, "InputConnectionUtil.performSpellCheck"

    .line 150
    .line 151
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 152
    .line 153
    .line 154
    iget-object v8, p0, Lpai;->a:Ljava/lang/Object;

    .line 155
    .line 156
    :try_start_0
    sget-object p0, Lpfu;->b:Locc;

    .line 157
    .line 158
    const-string v0, "performSpellCheck()"

    .line 159
    .line 160
    invoke-virtual {p0, v0}, Locc;->a(Ljava/lang/String;)V

    .line 161
    .line 162
    .line 163
    const-class v5, Landroid/view/inputmethod/InputConnection;

    .line 164
    .line 165
    const-string v6, "performSpellCheck"

    .line 166
    .line 167
    new-array v9, v4, [Ljava/lang/Object;

    .line 168
    .line 169
    new-array v10, v4, [Ljava/lang/Class;

    .line 170
    .line 171
    const/4 v7, 0x1

    .line 172
    invoke-static/range {v5 .. v10}, Lslw;->s(Ljava/lang/Class;Ljava/lang/String;ZLjava/lang/Object;[Ljava/lang/Object;[Ljava/lang/Class;)Ljava/lang/Object;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 173
    .line 174
    .line 175
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 176
    .line 177
    .line 178
    return-void

    .line 179
    :catchall_0
    move-exception v0

    .line 180
    move-object p0, v0

    .line 181
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 182
    .line 183
    .line 184
    throw p0

    .line 185
    :pswitch_6
    sget-object v0, Lpfp;->a:Lxhg;

    .line 186
    .line 187
    sget-object v0, Lpfu;->a:Lxhg;

    .line 188
    .line 189
    const-string v0, "InputConnectionUtil.finishComposingText"

    .line 190
    .line 191
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 192
    .line 193
    .line 194
    iget-object p0, p0, Lpai;->a:Ljava/lang/Object;

    .line 195
    .line 196
    :try_start_1
    sget-object v0, Lpfu;->b:Locc;

    .line 197
    .line 198
    const-string v1, "finishComposingText()"

    .line 199
    .line 200
    invoke-virtual {v0, v1}, Locc;->a(Ljava/lang/String;)V

    .line 201
    .line 202
    .line 203
    invoke-interface {p0}, Landroid/view/inputmethod/InputConnection;->finishComposingText()Z
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 204
    .line 205
    .line 206
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 207
    .line 208
    .line 209
    return-void

    .line 210
    :catchall_1
    move-exception v0

    .line 211
    move-object p0, v0

    .line 212
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 213
    .line 214
    .line 215
    throw p0

    .line 216
    :pswitch_7
    iget-object p0, p0, Lpai;->a:Ljava/lang/Object;

    .line 217
    .line 218
    sget-object v0, Lpfp;->a:Lxhg;

    .line 219
    .line 220
    const-string v0, ""

    .line 221
    .line 222
    invoke-static {p0, v0, v3, v2}, Lpfu;->h(Landroid/view/inputmethod/InputConnection;Ljava/lang/CharSequence;ILjava/lang/Object;)V

    .line 223
    .line 224
    .line 225
    invoke-static {p0, v4, v4}, Lpfu;->i(Landroid/view/inputmethod/InputConnection;II)V

    .line 226
    .line 227
    .line 228
    const v0, 0x7fffffff

    .line 229
    .line 230
    .line 231
    invoke-static {p0, v0, v0}, Lpfu;->g(Landroid/view/inputmethod/InputConnection;II)V

    .line 232
    .line 233
    .line 234
    return-void

    .line 235
    :pswitch_8
    iget-object p0, p0, Lpai;->a:Ljava/lang/Object;

    .line 236
    .line 237
    sget-object v0, Lpfp;->b:Landroid/view/inputmethod/ExtractedTextRequest;

    .line 238
    .line 239
    invoke-static {p0, v0, v3}, Lpfu;->a(Landroid/view/inputmethod/InputConnection;Landroid/view/inputmethod/ExtractedTextRequest;I)Landroid/view/inputmethod/ExtractedText;

    .line 240
    .line 241
    .line 242
    invoke-static {p0, v0, v4}, Lpfu;->a(Landroid/view/inputmethod/InputConnection;Landroid/view/inputmethod/ExtractedTextRequest;I)Landroid/view/inputmethod/ExtractedText;

    .line 243
    .line 244
    .line 245
    return-void

    .line 246
    :pswitch_9
    iget-object p0, p0, Lpai;->a:Ljava/lang/Object;

    .line 247
    .line 248
    check-cast p0, Lpdb;

    .line 249
    .line 250
    iput-boolean v4, p0, Lpdb;->r:Z

    .line 251
    .line 252
    iget-object v0, p0, Lpdb;->a:Ljava/lang/Runnable;

    .line 253
    .line 254
    iget-object v1, p0, Lpdb;->b:Landroid/os/Handler;

    .line 255
    .line 256
    invoke-virtual {v1, v0}, Landroid/os/Handler;->removeCallbacks(Ljava/lang/Runnable;)V

    .line 257
    .line 258
    .line 259
    invoke-virtual {p0}, Lpdb;->a()V

    .line 260
    .line 261
    .line 262
    return-void

    .line 263
    :pswitch_a
    iget-object p0, p0, Lpai;->a:Ljava/lang/Object;

    .line 264
    .line 265
    check-cast p0, Lpdb;

    .line 266
    .line 267
    iput-boolean v3, p0, Lpdb;->z:Z

    .line 268
    .line 269
    iput-boolean v3, p0, Lpdb;->r:Z

    .line 270
    .line 271
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 272
    .line 273
    .line 274
    iget-object v0, p0, Lpdb;->e:Lqzm;

    .line 275
    .line 276
    invoke-virtual {v0, v1}, Lqzm;->w(Ljava/lang/String;)V

    .line 277
    .line 278
    .line 279
    invoke-virtual {p0}, Lpdb;->l()V

    .line 280
    .line 281
    .line 282
    iget v0, p0, Lpdb;->A:I

    .line 283
    .line 284
    add-int/2addr v0, v3

    .line 285
    iput v0, p0, Lpdb;->A:I

    .line 286
    .line 287
    iget-object v1, p0, Lpdb;->e:Lqzm;

    .line 288
    .line 289
    const-string v2, "pref_key_inline_suggestion_swipe_on_space_promo_tooltip_shown_count"

    .line 290
    .line 291
    invoke-virtual {v1, v2, v0}, Lcgm;->g(Ljava/lang/String;I)V

    .line 292
    .line 293
    .line 294
    iget-object p0, p0, Lpdb;->e:Lqzm;

    .line 295
    .line 296
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 297
    .line 298
    .line 299
    move-result-object v0

    .line 300
    invoke-virtual {v0}, Lj$/time/Instant;->toEpochMilli()J

    .line 301
    .line 302
    .line 303
    move-result-wide v0

    .line 304
    const-string v2, "pref_key_inline_suggestion_swipe_on_space_promo_tooltip_last_shown_ms"

    .line 305
    .line 306
    invoke-virtual {p0, v2, v0, v1}, Lcgm;->h(Ljava/lang/String;J)V

    .line 307
    .line 308
    .line 309
    return-void

    .line 310
    :pswitch_b
    iget-object p0, p0, Lpai;->a:Ljava/lang/Object;

    .line 311
    .line 312
    check-cast p0, Lpdb;

    .line 313
    .line 314
    iget v0, p0, Lpdb;->B:I

    .line 315
    .line 316
    add-int/2addr v0, v3

    .line 317
    iput v0, p0, Lpdb;->B:I

    .line 318
    .line 319
    iget-object v2, p0, Lpdb;->e:Lqzm;

    .line 320
    .line 321
    const-string v3, "pref_key_inline_suggestion_swipe_on_space_animation_only_shown_count"

    .line 322
    .line 323
    invoke-virtual {v2, v3, v0}, Lcgm;->g(Ljava/lang/String;I)V

    .line 324
    .line 325
    .line 326
    iget-object v0, p0, Lpdb;->e:Lqzm;

    .line 327
    .line 328
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 329
    .line 330
    .line 331
    move-result-object v2

    .line 332
    invoke-virtual {v2}, Lj$/time/Instant;->toEpochMilli()J

    .line 333
    .line 334
    .line 335
    move-result-wide v2

    .line 336
    const-string v4, "pref_key_inline_suggestion_swipe_on_space_animation_only_last_shown_ms"

    .line 337
    .line 338
    invoke-virtual {v0, v4, v2, v3}, Lcgm;->h(Ljava/lang/String;J)V

    .line 339
    .line 340
    .line 341
    iget-object v0, p0, Lpdb;->e:Lqzm;

    .line 342
    .line 343
    invoke-virtual {v0, v1}, Lqzm;->w(Ljava/lang/String;)V

    .line 344
    .line 345
    .line 346
    invoke-virtual {p0}, Lpdb;->l()V

    .line 347
    .line 348
    .line 349
    return-void

    .line 350
    :pswitch_c
    iget-object p0, p0, Lpai;->a:Ljava/lang/Object;

    .line 351
    .line 352
    move-object v0, p0

    .line 353
    check-cast v0, Lpdb;

    .line 354
    .line 355
    iget-object v1, v0, Lpdb;->j:Landroid/widget/TextView;

    .line 356
    .line 357
    if-eqz v1, :cond_6

    .line 358
    .line 359
    iget-object v1, v0, Lpdb;->v:Lpdn;

    .line 360
    .line 361
    if-nez v1, :cond_0

    .line 362
    .line 363
    iget-object v1, v0, Lpdb;->y:Lqxf;

    .line 364
    .line 365
    new-instance v5, Lpdn;

    .line 366
    .line 367
    invoke-direct {v5, v1}, Lpdn;-><init>(Lqxf;)V

    .line 368
    .line 369
    .line 370
    iput-object v5, v0, Lpdb;->v:Lpdn;

    .line 371
    .line 372
    :cond_0
    iget-object v1, v0, Lpdb;->v:Lpdn;

    .line 373
    .line 374
    iget-object v5, v0, Lpdb;->d:Landroid/content/Context;

    .line 375
    .line 376
    iget-object v6, v0, Lpdb;->j:Landroid/widget/TextView;

    .line 377
    .line 378
    iget-object v7, v0, Lpdb;->c:[I

    .line 379
    .line 380
    iget-object v8, v0, Lpdb;->k:Landroid/graphics/Rect;

    .line 381
    .line 382
    iget-object v0, v0, Lpdb;->l:Landroid/graphics/Matrix;

    .line 383
    .line 384
    new-instance v9, Lpai;

    .line 385
    .line 386
    const/16 v10, 0x9

    .line 387
    .line 388
    invoke-direct {v9, p0, v10}, Lpai;-><init>(Ljava/lang/Object;I)V

    .line 389
    .line 390
    .line 391
    const v10, 0x7f140511

    .line 392
    .line 393
    .line 394
    invoke-virtual {v5, v10}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 395
    .line 396
    .line 397
    move-result-object v10

    .line 398
    new-instance v11, Lpai;

    .line 399
    .line 400
    const/16 v12, 0xa

    .line 401
    .line 402
    invoke-direct {v11, p0, v12}, Lpai;-><init>(Ljava/lang/Object;I)V

    .line 403
    .line 404
    .line 405
    invoke-static {}, Loyz;->a()Loyq;

    .line 406
    .line 407
    .line 408
    move-result-object p0

    .line 409
    const-string v12, "inline_suggestion_tooltip"

    .line 410
    .line 411
    invoke-virtual {p0, v12}, Loyq;->s(Ljava/lang/String;)V

    .line 412
    .line 413
    .line 414
    sget-object v12, Loyw;->a:Loyw;

    .line 415
    .line 416
    iput-object v12, p0, Loyq;->a:Loyw;

    .line 417
    .line 418
    const v12, 0x7f0e0180

    .line 419
    .line 420
    .line 421
    invoke-virtual {p0, v12}, Loyq;->A(I)V

    .line 422
    .line 423
    .line 424
    invoke-virtual {p0, v3}, Loyq;->r(Z)V

    .line 425
    .line 426
    .line 427
    invoke-virtual {v5}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 428
    .line 429
    .line 430
    move-result-object v12

    .line 431
    const v13, 0x7f0c0064

    .line 432
    .line 433
    .line 434
    invoke-virtual {v12, v13}, Landroid/content/res/Resources;->getInteger(I)I

    .line 435
    .line 436
    .line 437
    move-result v12

    .line 438
    int-to-long v12, v12

    .line 439
    invoke-static {v12, v13}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 440
    .line 441
    .line 442
    move-result-object v12

    .line 443
    invoke-virtual {p0, v12}, Loyq;->p(Lj$/time/Duration;)V

    .line 444
    .line 445
    .line 446
    const v12, 0x7f020031

    .line 447
    .line 448
    .line 449
    invoke-virtual {p0, v12}, Loyq;->o(I)V

    .line 450
    .line 451
    .line 452
    const v12, 0x7f020032

    .line 453
    .line 454
    .line 455
    invoke-virtual {p0, v12}, Loyq;->k(I)V

    .line 456
    .line 457
    .line 458
    invoke-virtual {p0, v3}, Loyq;->l(Z)V

    .line 459
    .line 460
    .line 461
    new-instance v3, Lkrb;

    .line 462
    .line 463
    const/4 v12, 0x7

    .line 464
    invoke-direct {v3, v10, v12}, Lkrb;-><init>(Ljava/lang/Object;I)V

    .line 465
    .line 466
    .line 467
    iput-object v3, p0, Loyq;->b:Loyy;

    .line 468
    .line 469
    const v3, 0x7f140512

    .line 470
    .line 471
    .line 472
    invoke-virtual {v5, v3}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 473
    .line 474
    .line 475
    move-result-object v3

    .line 476
    invoke-virtual {p0, v3}, Loyq;->h(Ljava/lang/CharSequence;)V

    .line 477
    .line 478
    .line 479
    iput-object v6, p0, Loyq;->d:Landroid/view/View;

    .line 480
    .line 481
    new-instance v3, Lpdl;

    .line 482
    .line 483
    invoke-direct {v3, v1, v7, v8, v4}, Lpdl;-><init>(Lpdn;[ILandroid/graphics/Rect;I)V

    .line 484
    .line 485
    .line 486
    iput-object v3, p0, Loyq;->e:Loyv;

    .line 487
    .line 488
    iput-object v9, p0, Loyq;->k:Ljava/lang/Runnable;

    .line 489
    .line 490
    new-instance v3, Lnwe;

    .line 491
    .line 492
    const/16 v4, 0xd

    .line 493
    .line 494
    invoke-direct {v3, v1, v11, v4, v2}, Lnwe;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 495
    .line 496
    .line 497
    iput-object v3, p0, Loyq;->j:Ljava/util/function/Consumer;

    .line 498
    .line 499
    invoke-virtual {p0}, Loyq;->a()Loyz;

    .line 500
    .line 501
    .line 502
    move-result-object p0

    .line 503
    invoke-static {p0}, Loyi;->a(Loyz;)V

    .line 504
    .line 505
    .line 506
    iput-object v0, v1, Lpdn;->e:Landroid/graphics/Matrix;

    .line 507
    .line 508
    return-void

    .line 509
    :pswitch_d
    iget-object p0, p0, Lpai;->a:Ljava/lang/Object;

    .line 510
    .line 511
    move-object v0, p0

    .line 512
    check-cast v0, Lpcu;

    .line 513
    .line 514
    iget-boolean v1, v0, Lpcu;->g:Z

    .line 515
    .line 516
    const-string v2, "showSwipeOnSpacePromoAnimation"

    .line 517
    .line 518
    const-string v4, "com/google/android/libraries/inputmethod/inlinesuggestion/AppSmartComposeSwipeSpaceExtension"

    .line 519
    .line 520
    const-string v5, "AppSmartComposeSwipeSpaceExtension.java"

    .line 521
    .line 522
    if-eqz v1, :cond_4

    .line 523
    .line 524
    move-object v1, p0

    .line 525
    check-cast v1, Lojv;

    .line 526
    .line 527
    iget-object v6, v1, Lojv;->O:Lpho;

    .line 528
    .line 529
    if-nez v6, :cond_1

    .line 530
    .line 531
    sget-object p0, Lpcu;->a:Lxhg;

    .line 532
    .line 533
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 534
    .line 535
    .line 536
    move-result-object p0

    .line 537
    check-cast p0, Lxhd;

    .line 538
    .line 539
    const/16 v0, 0x1b1

    .line 540
    .line 541
    invoke-interface {p0, v4, v2, v0, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 542
    .line 543
    .line 544
    move-result-object p0

    .line 545
    check-cast p0, Lxhd;

    .line 546
    .line 547
    const-string v0, "Extension is inactive."

    .line 548
    .line 549
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 550
    .line 551
    .line 552
    return-void

    .line 553
    :cond_1
    invoke-virtual {v0}, Lpcu;->e()Landroid/view/View;

    .line 554
    .line 555
    .line 556
    move-result-object v6

    .line 557
    if-eqz v6, :cond_6

    .line 558
    .line 559
    invoke-virtual {v1}, Lojv;->aj()Loki;

    .line 560
    .line 561
    .line 562
    move-result-object v2

    .line 563
    invoke-virtual {v2}, Loki;->E()Lqxf;

    .line 564
    .line 565
    .line 566
    move-result-object v4

    .line 567
    iget-object v2, v0, Lpcu;->c:Landroid/view/View;

    .line 568
    .line 569
    if-nez v2, :cond_2

    .line 570
    .line 571
    const v2, 0x7f0e0181

    .line 572
    .line 573
    .line 574
    invoke-interface {v4, v2}, Lqxf;->c(I)Landroid/view/View;

    .line 575
    .line 576
    .line 577
    move-result-object v2

    .line 578
    iput-object v2, v0, Lpcu;->c:Landroid/view/View;

    .line 579
    .line 580
    :cond_2
    iget-object v2, v0, Lpcu;->c:Landroid/view/View;

    .line 581
    .line 582
    const v5, 0x7f0b03f3

    .line 583
    .line 584
    .line 585
    invoke-virtual {v2, v5}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 586
    .line 587
    .line 588
    move-result-object v2

    .line 589
    check-cast v2, Lcom/airbnb/lottie/LottieAnimationView;

    .line 590
    .line 591
    const/4 v5, 0x0

    .line 592
    invoke-virtual {v2, v5, v3}, Lcom/airbnb/lottie/LottieAnimationView;->m(FZ)V

    .line 593
    .line 594
    .line 595
    iget-object v5, v0, Lpcu;->c:Landroid/view/View;

    .line 596
    .line 597
    if-eqz v5, :cond_6

    .line 598
    .line 599
    invoke-static {}, Lpcu;->w()Z

    .line 600
    .line 601
    .line 602
    move-result v0

    .line 603
    if-eqz v0, :cond_3

    .line 604
    .line 605
    const/high16 v0, 0x43340000    # 180.0f

    .line 606
    .line 607
    invoke-virtual {v5, v0}, Landroid/view/View;->setRotation(F)V

    .line 608
    .line 609
    .line 610
    :cond_3
    invoke-virtual {v1}, Lojv;->ag()Landroid/content/Context;

    .line 611
    .line 612
    .line 613
    move-result-object v0

    .line 614
    invoke-virtual {v0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 615
    .line 616
    .line 617
    move-result-object v0

    .line 618
    const v1, 0x7f070358

    .line 619
    .line 620
    .line 621
    invoke-virtual {v0, v1}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 622
    .line 623
    .line 624
    move-result v9

    .line 625
    const/4 v10, 0x0

    .line 626
    const/16 v7, 0x2a66

    .line 627
    .line 628
    const/4 v8, 0x0

    .line 629
    invoke-static/range {v4 .. v10}, Lrfl;->i(Lqxf;Landroid/view/View;Landroid/view/View;IIILandroid/animation/Animator;)V

    .line 630
    .line 631
    .line 632
    invoke-interface {v4, p0}, Lqxf;->p(Lqxj;)V

    .line 633
    .line 634
    .line 635
    goto :goto_1

    .line 636
    :cond_4
    sget-object p0, Lpcu;->a:Lxhg;

    .line 637
    .line 638
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 639
    .line 640
    .line 641
    move-result-object p0

    .line 642
    check-cast p0, Lxhd;

    .line 643
    .line 644
    const/16 v0, 0x1ad

    .line 645
    .line 646
    invoke-interface {p0, v4, v2, v0, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 647
    .line 648
    .line 649
    move-result-object p0

    .line 650
    check-cast p0, Lxhd;

    .line 651
    .line 652
    const-string v0, "Not show tooltip: internal input box."

    .line 653
    .line 654
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 655
    .line 656
    .line 657
    goto :goto_1

    .line 658
    :pswitch_e
    iget-object p0, p0, Lpai;->a:Ljava/lang/Object;

    .line 659
    .line 660
    check-cast p0, Lcom/google/android/libraries/inputmethod/ime/processor/AppCompletionsProcessor;

    .line 661
    .line 662
    iput-boolean v4, p0, Lcom/google/android/libraries/inputmethod/ime/processor/AppCompletionsProcessor;->a:Z

    .line 663
    .line 664
    invoke-virtual {p0, v2}, Lcom/google/android/libraries/inputmethod/ime/processor/AppCompletionsProcessor;->a(Lpbs;)V

    .line 665
    .line 666
    .line 667
    goto :goto_1

    .line 668
    :pswitch_f
    iget-object p0, p0, Lpai;->a:Ljava/lang/Object;

    .line 669
    .line 670
    invoke-interface {p0}, Lozz;->b()V

    .line 671
    .line 672
    .line 673
    goto :goto_1

    .line 674
    :pswitch_10
    iget-object p0, p0, Lpai;->a:Ljava/lang/Object;

    .line 675
    .line 676
    invoke-interface {p0}, Lozz;->f()V

    .line 677
    .line 678
    .line 679
    goto :goto_1

    .line 680
    :pswitch_11
    iget-object p0, p0, Lpai;->a:Ljava/lang/Object;

    .line 681
    .line 682
    invoke-interface {p0}, Lozz;->i()V

    .line 683
    .line 684
    .line 685
    goto :goto_1

    .line 686
    :pswitch_12
    iget-object p0, p0, Lpai;->a:Ljava/lang/Object;

    .line 687
    .line 688
    check-cast p0, Loxu;

    .line 689
    .line 690
    invoke-virtual {p0}, Loxu;->e()V

    .line 691
    .line 692
    .line 693
    goto :goto_1

    .line 694
    :pswitch_13
    iget-object p0, p0, Lpai;->a:Ljava/lang/Object;

    .line 695
    .line 696
    invoke-interface {p0}, Lozz;->I()V

    .line 697
    .line 698
    .line 699
    goto :goto_1

    .line 700
    :cond_5
    invoke-virtual {p0}, Lpiq;->ag()V

    .line 701
    .line 702
    .line 703
    :goto_0
    invoke-virtual {p0, v0}, Lpiq;->E(Lxaf;)Lpio;

    .line 704
    .line 705
    .line 706
    move-result-object v0

    .line 707
    iget-boolean v1, p0, Lpiq;->u:Z

    .line 708
    .line 709
    xor-int/2addr v1, v3

    .line 710
    invoke-virtual {p0, v0, v1}, Lpiq;->ai(Lpio;Z)V

    .line 711
    .line 712
    .line 713
    :cond_6
    :goto_1
    return-void

    .line 714
    nop

    .line 715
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
