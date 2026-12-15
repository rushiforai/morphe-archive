.class public final synthetic Lqsb;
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
    iput p2, p0, Lqsb;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lqsb;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final run()V
    .locals 5

    .line 1
    iget v0, p0, Lqsb;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/4 v2, 0x1

    .line 5
    packed-switch v0, :pswitch_data_0

    .line 6
    .line 7
    .line 8
    iget-object p0, p0, Lqsb;->a:Ljava/lang/Object;

    .line 9
    .line 10
    check-cast p0, Lrxy;

    .line 11
    .line 12
    iget-object p0, p0, Lrxy;->c:Lryg;

    .line 13
    .line 14
    invoke-static {p0}, Lnia;->a(Ljava/lang/AutoCloseable;)V

    .line 15
    .line 16
    .line 17
    return-void

    .line 18
    :pswitch_0
    iget-object p0, p0, Lqsb;->a:Ljava/lang/Object;

    .line 19
    .line 20
    check-cast p0, Lrwg;

    .line 21
    .line 22
    iget-object p0, p0, Lrwg;->d:Lqzm;

    .line 23
    .line 24
    const v0, 0x7f140aaa

    .line 25
    .line 26
    .line 27
    invoke-virtual {p0, v0, v2}, Lcgm;->q(IZ)V

    .line 28
    .line 29
    .line 30
    return-void

    .line 31
    :pswitch_1
    iget-object p0, p0, Lqsb;->a:Ljava/lang/Object;

    .line 32
    .line 33
    check-cast p0, Lcom/google/android/libraries/inputmethod/survey/SurveyActivity;

    .line 34
    .line 35
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/survey/SurveyActivity;->finish()V

    .line 36
    .line 37
    .line 38
    invoke-static {}, Lplv;->d()V

    .line 39
    .line 40
    .line 41
    return-void

    .line 42
    :pswitch_2
    iget-object p0, p0, Lqsb;->a:Ljava/lang/Object;

    .line 43
    .line 44
    if-eqz p0, :cond_7

    .line 45
    .line 46
    invoke-interface {p0}, Lacxh;->a()Ljava/lang/Object;

    .line 47
    .line 48
    .line 49
    return-void

    .line 50
    :pswitch_3
    iget-object p0, p0, Lqsb;->a:Ljava/lang/Object;

    .line 51
    .line 52
    new-array v0, v1, [Landroid/view/inputmethod/InputMethodSubtype;

    .line 53
    .line 54
    check-cast p0, Lrlv;

    .line 55
    .line 56
    iget-object p0, p0, Lrlv;->b:Lskr;

    .line 57
    .line 58
    invoke-virtual {p0, v0}, Lskr;->i([Landroid/view/inputmethod/InputMethodSubtype;)V

    .line 59
    .line 60
    .line 61
    return-void

    .line 62
    :pswitch_4
    iget-object p0, p0, Lqsb;->a:Ljava/lang/Object;

    .line 63
    .line 64
    check-cast p0, Lrko;

    .line 65
    .line 66
    iget-object p0, p0, Lrko;->b:Landroid/content/Context;

    .line 67
    .line 68
    invoke-static {p0}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 69
    .line 70
    .line 71
    move-result-object p0

    .line 72
    const-string v0, "stylus_first_time_education"

    .line 73
    .line 74
    invoke-virtual {p0, v0, v2}, Lcgm;->f(Ljava/lang/String;Z)V

    .line 75
    .line 76
    .line 77
    return-void

    .line 78
    :pswitch_5
    iget-object p0, p0, Lqsb;->a:Ljava/lang/Object;

    .line 79
    .line 80
    move-object v0, p0

    .line 81
    check-cast v0, Lrko;

    .line 82
    .line 83
    iget-object v2, v0, Lrko;->c:Ljava/lang/Runnable;

    .line 84
    .line 85
    const-string v3, "StylusEducationPopupDialog.kt"

    .line 86
    .line 87
    if-eqz v2, :cond_0

    .line 88
    .line 89
    sget-object p0, Lrko;->a:Lxhg;

    .line 90
    .line 91
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 92
    .line 93
    .line 94
    move-result-object p0

    .line 95
    const-string v0, "com/google/android/libraries/inputmethod/stylus/education/StylusEducationPopupDialog"

    .line 96
    .line 97
    const-string v1, "showFirstTimeEducation"

    .line 98
    .line 99
    const/16 v2, 0x5e

    .line 100
    .line 101
    invoke-interface {p0, v0, v1, v2, v3}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 102
    .line 103
    .line 104
    move-result-object p0

    .line 105
    check-cast p0, Lxhd;

    .line 106
    .line 107
    const-string v0, "First time education not shown as dialog is already showing"

    .line 108
    .line 109
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 110
    .line 111
    .line 112
    return-void

    .line 113
    :cond_0
    invoke-static {}, Lmtq;->a()Lmsa;

    .line 114
    .line 115
    .line 116
    move-result-object v2

    .line 117
    sget-object v4, Lmsa;->a:Lmsa;

    .line 118
    .line 119
    if-eq v2, v4, :cond_1

    .line 120
    .line 121
    sget-object p0, Lrko;->a:Lxhg;

    .line 122
    .line 123
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 124
    .line 125
    .line 126
    move-result-object p0

    .line 127
    const-string v0, "com/google/android/libraries/inputmethod/stylus/education/StylusEducationPopupDialog"

    .line 128
    .line 129
    const-string v1, "showFirstTimeEducation"

    .line 130
    .line 131
    const/16 v4, 0x63

    .line 132
    .line 133
    invoke-interface {p0, v0, v1, v4, v3}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 134
    .line 135
    .line 136
    move-result-object p0

    .line 137
    check-cast p0, Lxhd;

    .line 138
    .line 139
    const-string v0, "First time education not shown for %s"

    .line 140
    .line 141
    invoke-interface {p0, v0, v2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 142
    .line 143
    .line 144
    return-void

    .line 145
    :cond_1
    new-instance v2, Lqsb;

    .line 146
    .line 147
    const/16 v3, 0xf

    .line 148
    .line 149
    invoke-direct {v2, p0, v3}, Lqsb;-><init>(Ljava/lang/Object;I)V

    .line 150
    .line 151
    .line 152
    invoke-virtual {v0, v1, v2}, Lrko;->e(ZLjava/lang/Runnable;)Ljava/lang/Runnable;

    .line 153
    .line 154
    .line 155
    move-result-object p0

    .line 156
    iput-object p0, v0, Lrko;->c:Ljava/lang/Runnable;

    .line 157
    .line 158
    return-void

    .line 159
    :pswitch_6
    iget-object p0, p0, Lqsb;->a:Ljava/lang/Object;

    .line 160
    .line 161
    check-cast p0, Lq;

    .line 162
    .line 163
    iget-object p0, p0, Lq;->e:Landroid/app/Dialog;

    .line 164
    .line 165
    if-eqz p0, :cond_7

    .line 166
    .line 167
    invoke-virtual {p0}, Landroid/app/Dialog;->dismiss()V

    .line 168
    .line 169
    .line 170
    return-void

    .line 171
    :pswitch_7
    iget-object p0, p0, Lqsb;->a:Ljava/lang/Object;

    .line 172
    .line 173
    check-cast p0, Landroid/content/Context;

    .line 174
    .line 175
    const-string v0, "com.google.android.as.oss"

    .line 176
    .line 177
    invoke-static {p0, v0}, Lsle;->a(Landroid/content/Context;Ljava/lang/String;)J

    .line 178
    .line 179
    .line 180
    return-void

    .line 181
    :pswitch_8
    iget-object p0, p0, Lqsb;->a:Ljava/lang/Object;

    .line 182
    .line 183
    check-cast p0, Lrag;

    .line 184
    .line 185
    iget-object v0, p0, Lrag;->a:Lcgs;

    .line 186
    .line 187
    iget-object v1, v0, Lcgs;->c:Landroid/support/v7/widget/RecyclerView;

    .line 188
    .line 189
    if-eqz v1, :cond_7

    .line 190
    .line 191
    invoke-virtual {v0}, Lcgs;->n()Landroidx/preference/PreferenceScreen;

    .line 192
    .line 193
    .line 194
    move-result-object v3

    .line 195
    iget-boolean v4, p0, Lrag;->d:Z

    .line 196
    .line 197
    if-nez v4, :cond_7

    .line 198
    .line 199
    if-eqz v3, :cond_7

    .line 200
    .line 201
    new-instance v4, Ljava/util/concurrent/atomic/AtomicInteger;

    .line 202
    .line 203
    invoke-direct {v4}, Ljava/util/concurrent/atomic/AtomicInteger;-><init>()V

    .line 204
    .line 205
    .line 206
    invoke-virtual {p0, v3, v4}, Lrag;->a(Landroidx/preference/PreferenceGroup;Ljava/util/concurrent/atomic/AtomicInteger;)I

    .line 207
    .line 208
    .line 209
    move-result v3

    .line 210
    const/4 v4, -0x1

    .line 211
    if-eq v3, v4, :cond_7

    .line 212
    .line 213
    iput-boolean v2, p0, Lrag;->d:Z

    .line 214
    .line 215
    invoke-virtual {v1, v3}, Landroid/support/v7/widget/RecyclerView;->ak(I)V

    .line 216
    .line 217
    .line 218
    iput v3, p0, Lrag;->e:I

    .line 219
    .line 220
    invoke-virtual {v1, v3}, Landroid/support/v7/widget/RecyclerView;->im(I)Lku;

    .line 221
    .line 222
    .line 223
    move-result-object v2

    .line 224
    if-eqz v2, :cond_2

    .line 225
    .line 226
    iget-object v1, v2, Lku;->a:Landroid/view/View;

    .line 227
    .line 228
    invoke-virtual {p0, v1}, Lrag;->c(Landroid/view/View;)V

    .line 229
    .line 230
    .line 231
    goto :goto_0

    .line 232
    :cond_2
    iget-object p0, v1, Landroid/support/v7/widget/RecyclerView;->k:Ljx;

    .line 233
    .line 234
    if-eqz p0, :cond_3

    .line 235
    .line 236
    invoke-virtual {p0, v3}, Ljx;->gP(I)V

    .line 237
    .line 238
    .line 239
    :cond_3
    :goto_0
    invoke-static {v0}, Lrag;->b(Lcgs;)Landroid/content/Intent;

    .line 240
    .line 241
    .line 242
    move-result-object p0

    .line 243
    if-eqz p0, :cond_7

    .line 244
    .line 245
    const-string v0, ":settings:fragment_args_key"

    .line 246
    .line 247
    invoke-virtual {p0, v0}, Landroid/content/Intent;->removeExtra(Ljava/lang/String;)V

    .line 248
    .line 249
    .line 250
    return-void

    .line 251
    :pswitch_9
    iget-object p0, p0, Lqsb;->a:Ljava/lang/Object;

    .line 252
    .line 253
    sget-object v0, Lqaw;->b:Lqaw;

    .line 254
    .line 255
    new-array v1, v1, [Ljava/lang/Object;

    .line 256
    .line 257
    move-object v2, p0

    .line 258
    check-cast v2, Lqzu;

    .line 259
    .line 260
    iget-object v3, v2, Lqzu;->r:Lqhw;

    .line 261
    .line 262
    invoke-interface {v3, v0, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 263
    .line 264
    .line 265
    invoke-virtual {v2}, Lqzu;->finish()V

    .line 266
    .line 267
    .line 268
    new-instance v0, Landroid/content/Intent;

    .line 269
    .line 270
    move-object v1, p0

    .line 271
    check-cast v1, Landroid/content/Context;

    .line 272
    .line 273
    invoke-virtual {p0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 274
    .line 275
    .line 276
    move-result-object v2

    .line 277
    invoke-direct {v0, v1, v2}, Landroid/content/Intent;-><init>(Landroid/content/Context;Ljava/lang/Class;)V

    .line 278
    .line 279
    .line 280
    check-cast p0, Lpmw;

    .line 281
    .line 282
    invoke-virtual {p0, v0}, Lpmw;->startActivity(Landroid/content/Intent;)V

    .line 283
    .line 284
    .line 285
    return-void

    .line 286
    :pswitch_a
    iget-object p0, p0, Lqsb;->a:Ljava/lang/Object;

    .line 287
    .line 288
    check-cast p0, Lqyc;

    .line 289
    .line 290
    iget-object v0, p0, Lqyc;->f:Landroid/view/View;

    .line 291
    .line 292
    if-eqz v0, :cond_7

    .line 293
    .line 294
    invoke-virtual {v0}, Landroid/view/View;->getWindowToken()Landroid/os/IBinder;

    .line 295
    .line 296
    .line 297
    move-result-object v0

    .line 298
    if-eqz v0, :cond_7

    .line 299
    .line 300
    iget-object v0, p0, Lqyc;->j:Lazq;

    .line 301
    .line 302
    new-instance v1, Lazp;

    .line 303
    .line 304
    invoke-direct {v1, v0}, Lazp;-><init>(Lazq;)V

    .line 305
    .line 306
    .line 307
    :goto_1
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 308
    .line 309
    .line 310
    move-result v2

    .line 311
    if-eqz v2, :cond_4

    .line 312
    .line 313
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 314
    .line 315
    .line 316
    move-result-object v2

    .line 317
    check-cast v2, Lqyi;

    .line 318
    .line 319
    invoke-virtual {p0, v2}, Lqyc;->G(Lqyi;)Lqxf;

    .line 320
    .line 321
    .line 322
    move-result-object v3

    .line 323
    invoke-virtual {p0, v2, v3}, Lqyc;->J(Lqyi;Lqxf;)V

    .line 324
    .line 325
    .line 326
    goto :goto_1

    .line 327
    :cond_4
    invoke-virtual {v0}, Lazq;->clear()V

    .line 328
    .line 329
    .line 330
    return-void

    .line 331
    :pswitch_b
    iget-object p0, p0, Lqsb;->a:Ljava/lang/Object;

    .line 332
    .line 333
    sget-object v0, Lqwz;->c:Lqwz;

    .line 334
    .line 335
    check-cast p0, Lqwy;

    .line 336
    .line 337
    invoke-virtual {p0, v0}, Lqwy;->b(Lqwz;)V

    .line 338
    .line 339
    .line 340
    return-void

    .line 341
    :pswitch_c
    iget-object p0, p0, Lqsb;->a:Ljava/lang/Object;

    .line 342
    .line 343
    check-cast p0, Lqvk;

    .line 344
    .line 345
    const/4 v0, 0x0

    .line 346
    iput-object v0, p0, Lqvk;->d:Lycb;

    .line 347
    .line 348
    iget-boolean v0, p0, Lqvk;->b:Z

    .line 349
    .line 350
    if-eqz v0, :cond_7

    .line 351
    .line 352
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 353
    .line 354
    .line 355
    move-result-object v0

    .line 356
    new-instance v1, Lmtw;

    .line 357
    .line 358
    invoke-direct {v1, v2}, Lmtw;-><init>(Z)V

    .line 359
    .line 360
    .line 361
    const-string v2, "ForceShowVkNotification.enableForceVk->NotificationCenter.notify"

    .line 362
    .line 363
    invoke-static {v2}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 364
    .line 365
    .line 366
    :try_start_0
    invoke-virtual {v0, v1}, Lqpm;->k(Lqph;)Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 367
    .line 368
    .line 369
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 370
    .line 371
    .line 372
    invoke-static {}, Lmtq;->e()V

    .line 373
    .line 374
    .line 375
    iget-boolean p0, p0, Lqvk;->a:Z

    .line 376
    .line 377
    if-nez p0, :cond_7

    .line 378
    .line 379
    invoke-static {}, Lplv;->a()V

    .line 380
    .line 381
    .line 382
    return-void

    .line 383
    :catchall_0
    move-exception p0

    .line 384
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 385
    .line 386
    .line 387
    throw p0

    .line 388
    :pswitch_d
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 389
    .line 390
    .line 391
    move-result-object v0

    .line 392
    invoke-virtual {v0}, Lj$/time/Instant;->toEpochMilli()J

    .line 393
    .line 394
    .line 395
    move-result-wide v0

    .line 396
    invoke-static {v0, v1}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 397
    .line 398
    .line 399
    move-result-object v0

    .line 400
    iget-object p0, p0, Lqsb;->a:Ljava/lang/Object;

    .line 401
    .line 402
    check-cast p0, Lqvg;

    .line 403
    .line 404
    iput-object v0, p0, Lqvg;->g:Lj$/time/Duration;

    .line 405
    .line 406
    return-void

    .line 407
    :pswitch_e
    iget-object p0, p0, Lqsb;->a:Ljava/lang/Object;

    .line 408
    .line 409
    check-cast p0, Loyz;

    .line 410
    .line 411
    invoke-static {p0}, Loyi;->a(Loyz;)V

    .line 412
    .line 413
    .line 414
    goto :goto_4

    .line 415
    :pswitch_f
    iget-object p0, p0, Lqsb;->a:Ljava/lang/Object;

    .line 416
    .line 417
    check-cast p0, Lacbh;

    .line 418
    .line 419
    invoke-virtual {p0}, Lacbh;->f()V

    .line 420
    .line 421
    .line 422
    goto :goto_4

    .line 423
    :pswitch_10
    iget-object p0, p0, Lqsb;->a:Ljava/lang/Object;

    .line 424
    .line 425
    check-cast p0, Lqva;

    .line 426
    .line 427
    iget-object v0, p0, Lqva;->j:Ljava/util/ArrayDeque;

    .line 428
    .line 429
    monitor-enter v0

    .line 430
    :try_start_1
    invoke-virtual {v0}, Ljava/util/ArrayDeque;->iterator()Ljava/util/Iterator;

    .line 431
    .line 432
    .line 433
    move-result-object v1

    .line 434
    :goto_2
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 435
    .line 436
    .line 437
    move-result v2

    .line 438
    if-eqz v2, :cond_6

    .line 439
    .line 440
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 441
    .line 442
    .line 443
    move-result-object v2

    .line 444
    check-cast v2, Lqus;

    .line 445
    .line 446
    iget-boolean v2, v2, Lqus;->e:Z

    .line 447
    .line 448
    if-eqz v2, :cond_5

    .line 449
    .line 450
    monitor-exit v0

    .line 451
    goto :goto_4

    .line 452
    :cond_5
    goto :goto_2

    .line 453
    :cond_6
    monitor-exit v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 454
    sget-object v0, Lqva;->a:Lxhg;

    .line 455
    .line 456
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 457
    .line 458
    .line 459
    move-result-object v0

    .line 460
    check-cast v0, Lxhd;

    .line 461
    .line 462
    const-string v1, "com/google/android/libraries/inputmethod/phenotype/PhenotypeModule"

    .line 463
    .line 464
    const-string v2, "reFetchForCreate"

    .line 465
    .line 466
    const/16 v3, 0xe0

    .line 467
    .line 468
    const-string v4, "PhenotypeModule.java"

    .line 469
    .line 470
    invoke-interface {v0, v1, v2, v3, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 471
    .line 472
    .line 473
    move-result-object v0

    .line 474
    check-cast v0, Lxhd;

    .line 475
    .line 476
    const-string v1, "Trigger force re-fetch"

    .line 477
    .line 478
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 479
    .line 480
    .line 481
    sget-object v0, Lqup;->g:Lqup;

    .line 482
    .line 483
    invoke-virtual {p0, v0}, Lqva;->a(Lqup;)Lycb;

    .line 484
    .line 485
    .line 486
    goto :goto_4

    .line 487
    :goto_3
    :try_start_2
    monitor-exit v0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 488
    throw p0

    .line 489
    :catchall_1
    move-exception p0

    .line 490
    goto :goto_3

    .line 491
    :pswitch_11
    iget-object p0, p0, Lqsb;->a:Ljava/lang/Object;

    .line 492
    .line 493
    check-cast p0, Landroid/app/Activity;

    .line 494
    .line 495
    invoke-virtual {p0}, Landroid/app/Activity;->finish()V

    .line 496
    .line 497
    .line 498
    goto :goto_4

    .line 499
    :pswitch_12
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 500
    .line 501
    .line 502
    move-result-object v0

    .line 503
    invoke-virtual {v0}, Lj$/time/Instant;->toEpochMilli()J

    .line 504
    .line 505
    .line 506
    move-result-wide v0

    .line 507
    invoke-static {v0, v1}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 508
    .line 509
    .line 510
    move-result-object v0

    .line 511
    iget-object p0, p0, Lqsb;->a:Ljava/lang/Object;

    .line 512
    .line 513
    check-cast p0, Lqpa;

    .line 514
    .line 515
    iput-object v0, p0, Lqpa;->e:Lj$/time/Duration;

    .line 516
    .line 517
    iget-object v0, p0, Lqpa;->b:Landroid/content/Context;

    .line 518
    .line 519
    invoke-virtual {v0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 520
    .line 521
    .line 522
    move-result-object v0

    .line 523
    invoke-virtual {v0}, Landroid/content/res/Resources;->getConfiguration()Landroid/content/res/Configuration;

    .line 524
    .line 525
    .line 526
    move-result-object v0

    .line 527
    iget v0, v0, Landroid/content/res/Configuration;->fontScale:F

    .line 528
    .line 529
    iput v0, p0, Lqpa;->f:F

    .line 530
    .line 531
    goto :goto_4

    .line 532
    :pswitch_13
    iget-object p0, p0, Lqsb;->a:Ljava/lang/Object;

    .line 533
    .line 534
    check-cast p0, Lqsd;

    .line 535
    .line 536
    invoke-virtual {p0}, Lqsd;->f()V

    .line 537
    .line 538
    .line 539
    :cond_7
    :goto_4
    return-void

    .line 540
    nop

    .line 541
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
