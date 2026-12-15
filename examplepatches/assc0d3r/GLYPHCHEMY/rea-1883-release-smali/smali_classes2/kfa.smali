.class public final synthetic Lkfa;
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
    iput p2, p0, Lkfa;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lkfa;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final run()V
    .locals 13

    .line 1
    iget v0, p0, Lkfa;->$cid:I

    .line 2
    .line 3
    const v1, 0x7fffffff

    .line 4
    .line 5
    .line 6
    const-string v2, "system_globe_key_banner_shown_times"

    .line 7
    .line 8
    const/4 v3, 0x1

    .line 9
    const/4 v4, 0x0

    .line 10
    const/4 v5, 0x0

    .line 11
    packed-switch v0, :pswitch_data_0

    .line 12
    .line 13
    .line 14
    iget-object p0, p0, Lkfa;->a:Ljava/lang/Object;

    .line 15
    .line 16
    check-cast p0, Lkot;

    .line 17
    .line 18
    invoke-virtual {p0}, Lkot;->h()V

    .line 19
    .line 20
    .line 21
    return-void

    .line 22
    :pswitch_0
    iget-object p0, p0, Lkfa;->a:Ljava/lang/Object;

    .line 23
    .line 24
    check-cast p0, Lkot;

    .line 25
    .line 26
    invoke-virtual {p0}, Lkot;->g()V

    .line 27
    .line 28
    .line 29
    return-void

    .line 30
    :pswitch_1
    iget-object p0, p0, Lkfa;->a:Ljava/lang/Object;

    .line 31
    .line 32
    check-cast p0, Lkol;

    .line 33
    .line 34
    invoke-virtual {p0}, Lkol;->d()V

    .line 35
    .line 36
    .line 37
    return-void

    .line 38
    :pswitch_2
    iget-object p0, p0, Lkfa;->a:Ljava/lang/Object;

    .line 39
    .line 40
    sget-object v0, Lkok;->g:Lkok;

    .line 41
    .line 42
    check-cast p0, Lkol;

    .line 43
    .line 44
    invoke-virtual {p0, v0}, Lkol;->f(Lkok;)V

    .line 45
    .line 46
    .line 47
    invoke-virtual {p0}, Lkol;->e()V

    .line 48
    .line 49
    .line 50
    return-void

    .line 51
    :pswitch_3
    iget-object p0, p0, Lkfa;->a:Ljava/lang/Object;

    .line 52
    .line 53
    sget-object v0, Lkok;->f:Lkok;

    .line 54
    .line 55
    check-cast p0, Lkol;

    .line 56
    .line 57
    invoke-virtual {p0, v0}, Lkol;->f(Lkok;)V

    .line 58
    .line 59
    .line 60
    invoke-virtual {p0}, Lkol;->e()V

    .line 61
    .line 62
    .line 63
    return-void

    .line 64
    :pswitch_4
    iget-object p0, p0, Lkfa;->a:Ljava/lang/Object;

    .line 65
    .line 66
    check-cast p0, Lkol;

    .line 67
    .line 68
    invoke-virtual {p0}, Lkol;->e()V

    .line 69
    .line 70
    .line 71
    return-void

    .line 72
    :pswitch_5
    sget-object v0, Lkoi;->a:Lxhg;

    .line 73
    .line 74
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 75
    .line 76
    .line 77
    move-result-object v0

    .line 78
    check-cast v0, Lxhd;

    .line 79
    .line 80
    const/16 v2, 0x37

    .line 81
    .line 82
    const-string v3, "WritingToolsVoiceReportingController.java"

    .line 83
    .line 84
    const-string v4, "com/google/android/apps/inputmethod/libs/universaldictation/ui/WritingToolsVoiceReportingController"

    .line 85
    .line 86
    const-string v6, "onDynamicReportingButtonPressed"

    .line 87
    .line 88
    invoke-interface {v0, v4, v6, v2, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 89
    .line 90
    .line 91
    move-result-object v0

    .line 92
    check-cast v0, Lxhd;

    .line 93
    .line 94
    const-string v2, "Voice Writing Tools reporting menu button pressed"

    .line 95
    .line 96
    invoke-interface {v0, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 97
    .line 98
    .line 99
    new-instance v0, Lqey;

    .line 100
    .line 101
    const/16 v2, -0x27e0

    .line 102
    .line 103
    invoke-direct {v0, v2, v5, v5, v1}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 104
    .line 105
    .line 106
    invoke-static {v0}, Lojj;->d(Lqey;)Lojj;

    .line 107
    .line 108
    .line 109
    move-result-object v0

    .line 110
    iget-object p0, p0, Lkfa;->a:Ljava/lang/Object;

    .line 111
    .line 112
    check-cast p0, Lkoi;

    .line 113
    .line 114
    iget-object p0, p0, Lkoi;->b:Loki;

    .line 115
    .line 116
    invoke-virtual {p0, v0}, Loki;->O(Lojj;)V

    .line 117
    .line 118
    .line 119
    return-void

    .line 120
    :pswitch_6
    iget-object p0, p0, Lkfa;->a:Ljava/lang/Object;

    .line 121
    .line 122
    check-cast p0, Lknw;

    .line 123
    .line 124
    iget-object p0, p0, Lknw;->b:Landroid/content/Context;

    .line 125
    .line 126
    if-eqz p0, :cond_3

    .line 127
    .line 128
    const v0, 0x7f140049

    .line 129
    .line 130
    .line 131
    invoke-virtual {p0, v0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 132
    .line 133
    .line 134
    move-result-object v1

    .line 135
    const v0, 0x7f140817

    .line 136
    .line 137
    .line 138
    invoke-virtual {p0, v0}, Landroid/content/Context;->getText(I)Ljava/lang/CharSequence;

    .line 139
    .line 140
    .line 141
    move-result-object v0

    .line 142
    invoke-interface {v0}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 143
    .line 144
    .line 145
    move-result-object v3

    .line 146
    new-instance v4, Ljxq;

    .line 147
    .line 148
    const/16 v2, 0x9

    .line 149
    .line 150
    invoke-direct {v4, v0, p0, v2}, Ljxq;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 151
    .line 152
    .line 153
    const-string v0, "nga_diction_unavailable_toast"

    .line 154
    .line 155
    const/4 v5, 0x0

    .line 156
    move-object v2, v1

    .line 157
    invoke-static/range {v0 .. v5}, Lrxi;->b(Ljava/lang/String;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Landroid/view/View$OnClickListener;Landroid/view/View$OnClickListener;)Loyq;

    .line 158
    .line 159
    .line 160
    move-result-object p0

    .line 161
    invoke-virtual {p0}, Loyq;->a()Loyz;

    .line 162
    .line 163
    .line 164
    move-result-object p0

    .line 165
    invoke-static {p0}, Loyi;->a(Loyz;)V

    .line 166
    .line 167
    .line 168
    return-void

    .line 169
    :pswitch_7
    iget-object p0, p0, Lkfa;->a:Ljava/lang/Object;

    .line 170
    .line 171
    check-cast p0, Lkns;

    .line 172
    .line 173
    iget-object p0, p0, Lkns;->c:Ljava/lang/Runnable;

    .line 174
    .line 175
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 176
    .line 177
    .line 178
    return-void

    .line 179
    :pswitch_8
    iget-object p0, p0, Lkfa;->a:Ljava/lang/Object;

    .line 180
    .line 181
    check-cast p0, Lhec;

    .line 182
    .line 183
    invoke-virtual {p0}, Lhec;->ab()Loki;

    .line 184
    .line 185
    .line 186
    move-result-object p0

    .line 187
    const-class v0, Lcom/google/android/apps/inputmethod/libs/translate/ITranslateUiExtension;

    .line 188
    .line 189
    new-instance v2, Lqey;

    .line 190
    .line 191
    const/16 v3, -0x278c

    .line 192
    .line 193
    invoke-direct {v2, v3, v5, v0, v1}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 194
    .line 195
    .line 196
    invoke-static {v2}, Lojj;->d(Lqey;)Lojj;

    .line 197
    .line 198
    .line 199
    move-result-object v0

    .line 200
    invoke-virtual {p0, v0}, Loki;->O(Lojj;)V

    .line 201
    .line 202
    .line 203
    return-void

    .line 204
    :pswitch_9
    iget-object p0, p0, Lkfa;->a:Ljava/lang/Object;

    .line 205
    .line 206
    check-cast p0, Lkmb;

    .line 207
    .line 208
    const/4 v0, 0x4

    .line 209
    invoke-virtual {p0, v0}, Lkmb;->ag(I)V

    .line 210
    .line 211
    .line 212
    invoke-virtual {p0}, Lkmb;->G()Lcom/google/android/apps/inputmethod/libs/translate/TranslateKeyboard;

    .line 213
    .line 214
    .line 215
    move-result-object v1

    .line 216
    if-eqz v1, :cond_0

    .line 217
    .line 218
    const-string v2, ""

    .line 219
    .line 220
    invoke-virtual {v1, v2}, Lcom/google/android/apps/inputmethod/libs/translate/TranslateKeyboard;->D(Ljava/lang/String;)V

    .line 221
    .line 222
    .line 223
    :cond_0
    invoke-virtual {p0, v4}, Lkmb;->ao(Z)V

    .line 224
    .line 225
    .line 226
    iput v0, p0, Lkmb;->o:I

    .line 227
    .line 228
    invoke-virtual {p0}, Lkmb;->ai()V

    .line 229
    .line 230
    .line 231
    return-void

    .line 232
    :pswitch_a
    iget-object p0, p0, Lkfa;->a:Ljava/lang/Object;

    .line 233
    .line 234
    check-cast p0, Lkmb;

    .line 235
    .line 236
    iput-object v5, p0, Lkmb;->r:Lkku;

    .line 237
    .line 238
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 239
    .line 240
    .line 241
    move-result-object p0

    .line 242
    invoke-virtual {p0}, Lj$/time/Instant;->toEpochMilli()J

    .line 243
    .line 244
    .line 245
    move-result-wide v0

    .line 246
    sput-wide v0, Lkmb;->n:J

    .line 247
    .line 248
    return-void

    .line 249
    :pswitch_b
    sget-object v0, Lcom/google/android/apps/inputmethod/libs/translate/SystemTranslateProvider;->a:Lxhg;

    .line 250
    .line 251
    iget-object p0, p0, Lkfa;->a:Ljava/lang/Object;

    .line 252
    .line 253
    sget-object v0, Lxei;->b:Lwze;

    .line 254
    .line 255
    invoke-interface {p0, v0, v0}, Lkko;->a(Ljava/util/Map;Ljava/util/Map;)V

    .line 256
    .line 257
    .line 258
    return-void

    .line 259
    :pswitch_c
    iget-object p0, p0, Lkfa;->a:Ljava/lang/Object;

    .line 260
    .line 261
    move-object v0, p0

    .line 262
    check-cast v0, Lkhw;

    .line 263
    .line 264
    iget-object v0, v0, Lkhw;->b:Lkgi;

    .line 265
    .line 266
    invoke-interface {v0, p0}, Lkgi;->a(Lkgh;)V

    .line 267
    .line 268
    .line 269
    return-void

    .line 270
    :pswitch_d
    iget-object p0, p0, Lkfa;->a:Ljava/lang/Object;

    .line 271
    .line 272
    check-cast p0, Landroid/widget/HorizontalScrollView;

    .line 273
    .line 274
    const/16 v0, 0x42

    .line 275
    .line 276
    invoke-virtual {p0, v0}, Landroid/widget/HorizontalScrollView;->fullScroll(I)Z

    .line 277
    .line 278
    .line 279
    return-void

    .line 280
    :pswitch_e
    iget-object p0, p0, Lkfa;->a:Ljava/lang/Object;

    .line 281
    .line 282
    check-cast p0, Lmr;

    .line 283
    .line 284
    invoke-virtual {p0}, Lmr;->onBackPressed()V

    .line 285
    .line 286
    .line 287
    return-void

    .line 288
    :pswitch_f
    iget-object p0, p0, Lkfa;->a:Ljava/lang/Object;

    .line 289
    .line 290
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/theme/builder/ThemeBuilderActivity;

    .line 291
    .line 292
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/libs/theme/builder/ThemeBuilderActivity;->F()V

    .line 293
    .line 294
    .line 295
    return-void

    .line 296
    :pswitch_10
    iget-object p0, p0, Lkfa;->a:Ljava/lang/Object;

    .line 297
    .line 298
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/textediting/TextEditingKeyboard;

    .line 299
    .line 300
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/libs/textediting/TextEditingKeyboard;->E()V

    .line 301
    .line 302
    .line 303
    return-void

    .line 304
    :pswitch_11
    iget-object p0, p0, Lkfa;->a:Ljava/lang/Object;

    .line 305
    .line 306
    check-cast p0, Lkfb;

    .line 307
    .line 308
    iget-boolean v0, p0, Lkfb;->f:Z

    .line 309
    .line 310
    if-nez v0, :cond_3

    .line 311
    .line 312
    iget-object v0, p0, Lkfb;->a:Landroid/content/Context;

    .line 313
    .line 314
    invoke-static {v0}, Lrom;->j(Landroid/content/Context;)Lrom;

    .line 315
    .line 316
    .line 317
    move-result-object v1

    .line 318
    invoke-virtual {v1}, Lrom;->n()Z

    .line 319
    .line 320
    .line 321
    move-result v1

    .line 322
    if-nez v1, :cond_1

    .line 323
    .line 324
    invoke-static {}, Loaq;->f()Z

    .line 325
    .line 326
    .line 327
    move-result v1

    .line 328
    if-eqz v1, :cond_1

    .line 329
    .line 330
    invoke-static {}, Lriw;->f()Z

    .line 331
    .line 332
    .line 333
    move-result v1

    .line 334
    if-nez v1, :cond_3

    .line 335
    .line 336
    :cond_1
    iget-object v1, p0, Lkfb;->g:Lphq;

    .line 337
    .line 338
    invoke-interface {v1, v3}, Lphq;->p(Z)Z

    .line 339
    .line 340
    .line 341
    move-result v1

    .line 342
    if-eqz v1, :cond_3

    .line 343
    .line 344
    invoke-static {v0}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 345
    .line 346
    .line 347
    move-result-object v0

    .line 348
    invoke-virtual {v0, v2, v4}, Lcgm;->b(Ljava/lang/String;I)I

    .line 349
    .line 350
    .line 351
    move-result v0

    .line 352
    if-gtz v0, :cond_3

    .line 353
    .line 354
    iget-object p0, p0, Lkfb;->b:Loyz;

    .line 355
    .line 356
    invoke-static {p0}, Loyi;->a(Loyz;)V

    .line 357
    .line 358
    .line 359
    return-void

    .line 360
    :pswitch_12
    iget-object p0, p0, Lkfa;->a:Ljava/lang/Object;

    .line 361
    .line 362
    const-string v11, "QualityBugReporter.java"

    .line 363
    .line 364
    :try_start_0
    new-instance v0, Ljava/io/File;

    .line 365
    .line 366
    check-cast p0, Lkeh;

    .line 367
    .line 368
    iget-object p0, p0, Lkeh;->e:Landroid/content/Context;

    .line 369
    .line 370
    invoke-virtual {p0}, Landroid/content/Context;->getCacheDir()Ljava/io/File;

    .line 371
    .line 372
    .line 373
    move-result-object p0

    .line 374
    const-string v1, "swissarmyknife"

    .line 375
    .line 376
    invoke-direct {v0, p0, v1}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 377
    .line 378
    .line 379
    invoke-virtual {v0}, Ljava/io/File;->exists()Z

    .line 380
    .line 381
    .line 382
    move-result p0

    .line 383
    if-eqz p0, :cond_3

    .line 384
    .line 385
    invoke-virtual {v0}, Ljava/io/File;->isDirectory()Z

    .line 386
    .line 387
    .line 388
    move-result p0

    .line 389
    if-eqz p0, :cond_3

    .line 390
    .line 391
    invoke-virtual {v0}, Ljava/io/File;->canRead()Z

    .line 392
    .line 393
    .line 394
    move-result p0

    .line 395
    if-eqz p0, :cond_3

    .line 396
    .line 397
    sget-object p0, Lkeh;->a:Lxhg;

    .line 398
    .line 399
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 400
    .line 401
    .line 402
    move-result-object p0

    .line 403
    check-cast p0, Lxhd;

    .line 404
    .line 405
    const-string v1, "com/google/android/apps/inputmethod/libs/swissarmyknife/QualityBugReporter"

    .line 406
    .line 407
    const-string v2, "clearCache"

    .line 408
    .line 409
    const/16 v3, 0x25e

    .line 410
    .line 411
    invoke-interface {p0, v1, v2, v3, v11}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 412
    .line 413
    .line 414
    move-result-object p0

    .line 415
    check-cast p0, Lxhd;

    .line 416
    .line 417
    const-string v1, "Clear directory: %s"

    .line 418
    .line 419
    invoke-virtual {v0}, Ljava/io/File;->getAbsoluteFile()Ljava/io/File;

    .line 420
    .line 421
    .line 422
    move-result-object v2

    .line 423
    invoke-interface {p0, v1, v2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 424
    .line 425
    .line 426
    sget-object p0, Lskp;->b:Lskp;

    .line 427
    .line 428
    invoke-virtual {p0, v0, v5}, Lskp;->e(Ljava/io/File;Ljava/io/FileFilter;)Z
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0

    .line 429
    .line 430
    .line 431
    goto :goto_0

    .line 432
    :catch_0
    move-exception v0

    .line 433
    move-object p0, v0

    .line 434
    move-object v12, p0

    .line 435
    sget-object p0, Lkeh;->a:Lxhg;

    .line 436
    .line 437
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 438
    .line 439
    .line 440
    move-result-object v6

    .line 441
    const-string v9, "clearCache"

    .line 442
    .line 443
    const/16 v10, 0x262

    .line 444
    .line 445
    const-string v7, "Failed to clear cache"

    .line 446
    .line 447
    const-string v8, "com/google/android/apps/inputmethod/libs/swissarmyknife/QualityBugReporter"

    .line 448
    .line 449
    invoke-static/range {v6 .. v12}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 450
    .line 451
    .line 452
    goto :goto_0

    .line 453
    :pswitch_13
    iget-object p0, p0, Lkfa;->a:Ljava/lang/Object;

    .line 454
    .line 455
    check-cast p0, Lkfb;

    .line 456
    .line 457
    iput-boolean v3, p0, Lkfb;->f:Z

    .line 458
    .line 459
    iget-object v0, p0, Lkfb;->c:Lqzm;

    .line 460
    .line 461
    invoke-virtual {v0, v2, v4}, Lcgm;->b(Ljava/lang/String;I)I

    .line 462
    .line 463
    .line 464
    move-result v1

    .line 465
    add-int/2addr v1, v3

    .line 466
    invoke-virtual {v0, v2, v1}, Lcgm;->g(Ljava/lang/String;I)V

    .line 467
    .line 468
    .line 469
    iget-object v0, p0, Lkfb;->e:Lifm;

    .line 470
    .line 471
    if-eqz v0, :cond_2

    .line 472
    .line 473
    iget-object v1, p0, Lkfb;->a:Landroid/content/Context;

    .line 474
    .line 475
    invoke-virtual {v0, v1}, Lifm;->f(Landroid/content/Context;)V

    .line 476
    .line 477
    .line 478
    :cond_2
    iget-object p0, p0, Lkfb;->d:Lqhw;

    .line 479
    .line 480
    sget-object v0, Lkff;->a:Lkff;

    .line 481
    .line 482
    new-array v1, v4, [Ljava/lang/Object;

    .line 483
    .line 484
    invoke-interface {p0, v0, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 485
    .line 486
    .line 487
    :cond_3
    :goto_0
    return-void

    .line 488
    nop

    .line 489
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
