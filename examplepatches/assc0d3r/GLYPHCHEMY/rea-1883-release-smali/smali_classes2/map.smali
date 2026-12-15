.class public final synthetic Lmap;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/function/Consumer;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Lmap;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lmap;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final accept(Ljava/lang/Object;)V
    .locals 10

    .line 1
    iget v0, p0, Lmap;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const-string v2, "Failed to fetch zero state results"

    .line 5
    .line 6
    const-string v3, "ContentSuggestionUiControllerImpl.java"

    .line 7
    .line 8
    const-string v4, "com/google/android/libraries/inputmethod/contentsuggestion/ui/ContentSuggestionUiControllerImpl"

    .line 9
    .line 10
    const/4 v5, 0x4

    .line 11
    const/4 v6, 0x1

    .line 12
    const/4 v7, 0x2

    .line 13
    const/4 v8, 0x3

    .line 14
    const/4 v9, 0x0

    .line 15
    packed-switch v0, :pswitch_data_0

    .line 16
    .line 17
    .line 18
    check-cast p1, Ljava/lang/String;

    .line 19
    .line 20
    iget-object p0, p0, Lmap;->a:Ljava/lang/Object;

    .line 21
    .line 22
    check-cast p0, Lwys;

    .line 23
    .line 24
    invoke-virtual {p0, p1}, Lwys;->h(Ljava/lang/Object;)V

    .line 25
    .line 26
    .line 27
    return-void

    .line 28
    :pswitch_0
    check-cast p1, Ljava/lang/Void;

    .line 29
    .line 30
    iget-object p0, p0, Lmap;->a:Ljava/lang/Object;

    .line 31
    .line 32
    check-cast p0, Lorg;

    .line 33
    .line 34
    iget-object p0, p0, Lorg;->a:Ljava/lang/Runnable;

    .line 35
    .line 36
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 37
    .line 38
    .line 39
    return-void

    .line 40
    :pswitch_1
    check-cast p1, Ljava/lang/String;

    .line 41
    .line 42
    iget-object p0, p0, Lmap;->a:Ljava/lang/Object;

    .line 43
    .line 44
    check-cast p0, Lylb;

    .line 45
    .line 46
    invoke-virtual {p0, p1}, Lylb;->d(Ljava/lang/String;)V

    .line 47
    .line 48
    .line 49
    return-void

    .line 50
    :pswitch_2
    check-cast p1, Loil;

    .line 51
    .line 52
    iget-object p0, p0, Lmap;->a:Ljava/lang/Object;

    .line 53
    .line 54
    check-cast p0, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;

    .line 55
    .line 56
    invoke-virtual {p0, p1}, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;->c(Loil;)V

    .line 57
    .line 58
    .line 59
    return-void

    .line 60
    :pswitch_3
    check-cast p1, Ljava/util/Map$Entry;

    .line 61
    .line 62
    sget v0, Lobs;->a:I

    .line 63
    .line 64
    invoke-interface {p1}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 65
    .line 66
    .line 67
    move-result-object v0

    .line 68
    new-array v1, v8, [Ljava/lang/Object;

    .line 69
    .line 70
    aput-object v0, v1, v9

    .line 71
    .line 72
    invoke-interface {p1}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 73
    .line 74
    .line 75
    move-result-object v0

    .line 76
    check-cast v0, Lobq;

    .line 77
    .line 78
    iget-wide v2, v0, Lobq;->a:J

    .line 79
    .line 80
    invoke-static {v2, v3}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 81
    .line 82
    .line 83
    move-result-object v0

    .line 84
    aput-object v0, v1, v6

    .line 85
    .line 86
    invoke-interface {p1}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 87
    .line 88
    .line 89
    move-result-object p1

    .line 90
    check-cast p1, Lobq;

    .line 91
    .line 92
    iget-wide v2, p1, Lobq;->b:J

    .line 93
    .line 94
    invoke-static {v2, v3}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 95
    .line 96
    .line 97
    move-result-object p1

    .line 98
    aput-object p1, v1, v7

    .line 99
    .line 100
    iget-object p0, p0, Lmap;->a:Ljava/lang/Object;

    .line 101
    .line 102
    const-string p1, "  %s/\t%,d\t%,d"

    .line 103
    .line 104
    invoke-static {p0, p1, v1}, Lobx;->c(Landroid/util/Printer;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 105
    .line 106
    .line 107
    return-void

    .line 108
    :pswitch_4
    check-cast p1, Ljava/lang/Throwable;

    .line 109
    .line 110
    sget-object p1, Lnwo;->b:Lxhg;

    .line 111
    .line 112
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 113
    .line 114
    .line 115
    move-result-object p1

    .line 116
    check-cast p1, Lxhd;

    .line 117
    .line 118
    const-string v0, "fetchZeroStateResults"

    .line 119
    .line 120
    const/16 v1, 0x2fd

    .line 121
    .line 122
    invoke-interface {p1, v4, v0, v1, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 123
    .line 124
    .line 125
    move-result-object p1

    .line 126
    check-cast p1, Lxhd;

    .line 127
    .line 128
    invoke-interface {p1, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 129
    .line 130
    .line 131
    iget-object p0, p0, Lmap;->a:Ljava/lang/Object;

    .line 132
    .line 133
    check-cast p0, Lnwo;

    .line 134
    .line 135
    invoke-virtual {p0}, Lnwo;->g()V

    .line 136
    .line 137
    .line 138
    return-void

    .line 139
    :pswitch_5
    check-cast p1, Lnvx;

    .line 140
    .line 141
    sget-object v0, Lnvx;->a:Lnvx;

    .line 142
    .line 143
    invoke-virtual {p1, v0}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 144
    .line 145
    .line 146
    move-result v0

    .line 147
    iget-object p0, p0, Lmap;->a:Ljava/lang/Object;

    .line 148
    .line 149
    if-nez v0, :cond_3

    .line 150
    .line 151
    iget-object v0, p1, Lnvx;->e:Lwrk;

    .line 152
    .line 153
    invoke-virtual {v0}, Lwrk;->f()Z

    .line 154
    .line 155
    .line 156
    move-result v1

    .line 157
    if-eqz v1, :cond_0

    .line 158
    .line 159
    invoke-virtual {v0}, Lwrk;->b()Ljava/lang/Object;

    .line 160
    .line 161
    .line 162
    move-result-object v1

    .line 163
    check-cast v1, Lnsv;

    .line 164
    .line 165
    iget-object v1, v1, Lnsv;->a:Lnsu;

    .line 166
    .line 167
    move-object v2, p0

    .line 168
    check-cast v2, Lnwo;

    .line 169
    .line 170
    iput-object v1, v2, Lnwo;->p:Lnsu;

    .line 171
    .line 172
    goto :goto_0

    .line 173
    :cond_0
    sget-object v1, Lnsu;->a:Lnsu;

    .line 174
    .line 175
    move-object v2, p0

    .line 176
    check-cast v2, Lnwo;

    .line 177
    .line 178
    iput-object v1, v2, Lnwo;->p:Lnsu;

    .line 179
    .line 180
    :goto_0
    check-cast p0, Lnwo;

    .line 181
    .line 182
    iget-object p0, p0, Lnwo;->r:Lnwi;

    .line 183
    .line 184
    invoke-virtual {v0}, Lwrk;->f()Z

    .line 185
    .line 186
    .line 187
    move-result v1

    .line 188
    if-nez v1, :cond_2

    .line 189
    .line 190
    iget-object v0, p0, Lnwi;->f:Lnvo;

    .line 191
    .line 192
    iget-object v1, v0, Lnvo;->b:Lwsj;

    .line 193
    .line 194
    invoke-interface {v1}, Lwsj;->get()Ljava/lang/Object;

    .line 195
    .line 196
    .line 197
    move-result-object v1

    .line 198
    check-cast v1, Ljava/lang/Boolean;

    .line 199
    .line 200
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 201
    .line 202
    .line 203
    move-result v1

    .line 204
    if-nez v1, :cond_1

    .line 205
    .line 206
    invoke-virtual {p0, p1, v9}, Lnwi;->g(Lnvx;Z)V

    .line 207
    .line 208
    .line 209
    return-void

    .line 210
    :cond_1
    iget-object v1, p0, Lnwi;->n:Lntb;

    .line 211
    .line 212
    invoke-static {v1, v0}, Lqua;->m(Lntb;Lnvo;)Lorm;

    .line 213
    .line 214
    .line 215
    move-result-object v0

    .line 216
    new-instance v1, Lorv;

    .line 217
    .line 218
    invoke-direct {v1}, Lorv;-><init>()V

    .line 219
    .line 220
    .line 221
    new-instance v2, Lnwe;

    .line 222
    .line 223
    invoke-direct {v2, p0, p1, v9}, Lnwe;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 224
    .line 225
    .line 226
    invoke-virtual {v1, v2}, Lorv;->d(Ljava/util/function/Consumer;)V

    .line 227
    .line 228
    .line 229
    new-instance v2, Lnwe;

    .line 230
    .line 231
    invoke-direct {v2, p0, p1, v7}, Lnwe;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 232
    .line 233
    .line 234
    invoke-virtual {v1, v2}, Lorv;->c(Ljava/util/function/Consumer;)V

    .line 235
    .line 236
    .line 237
    new-instance v2, Lnwe;

    .line 238
    .line 239
    invoke-direct {v2, p0, p1, v8}, Lnwe;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 240
    .line 241
    .line 242
    invoke-virtual {v1, v2}, Lorv;->b(Ljava/util/function/Consumer;)V

    .line 243
    .line 244
    .line 245
    iget-object p0, p0, Lnwi;->l:Lcdh;

    .line 246
    .line 247
    iput-object p0, v1, Lorv;->b:Lcdh;

    .line 248
    .line 249
    sget-object p0, Lcdb;->c:Lcdb;

    .line 250
    .line 251
    iput-object p0, v1, Lorv;->c:Lcdb;

    .line 252
    .line 253
    sget-object p0, Lnqi;->b:Lnqi;

    .line 254
    .line 255
    iput-object p0, v1, Lorv;->a:Ljava/util/concurrent/Executor;

    .line 256
    .line 257
    invoke-virtual {v1}, Lorv;->a()Lorh;

    .line 258
    .line 259
    .line 260
    move-result-object p0

    .line 261
    invoke-virtual {v0, p0}, Lorm;->E(Lorh;)V

    .line 262
    .line 263
    .line 264
    return-void

    .line 265
    :cond_2
    invoke-virtual {v0}, Lwrk;->b()Ljava/lang/Object;

    .line 266
    .line 267
    .line 268
    move-result-object p1

    .line 269
    check-cast p1, Lnsv;

    .line 270
    .line 271
    iget-object v0, p0, Lnwi;->l:Lcdh;

    .line 272
    .line 273
    invoke-virtual {p0, p1, v0}, Lnwi;->h(Lnsv;Lcdh;)V

    .line 274
    .line 275
    .line 276
    return-void

    .line 277
    :cond_3
    check-cast p0, Lnwo;

    .line 278
    .line 279
    invoke-virtual {p0}, Lnwo;->g()V

    .line 280
    .line 281
    .line 282
    return-void

    .line 283
    :pswitch_6
    check-cast p1, Ljava/lang/Throwable;

    .line 284
    .line 285
    sget-object p1, Lnwo;->b:Lxhg;

    .line 286
    .line 287
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 288
    .line 289
    .line 290
    move-result-object p1

    .line 291
    check-cast p1, Lxhd;

    .line 292
    .line 293
    const-string v0, "fetchZeroStateSearchResults"

    .line 294
    .line 295
    const/16 v1, 0x20c

    .line 296
    .line 297
    invoke-interface {p1, v4, v0, v1, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 298
    .line 299
    .line 300
    move-result-object p1

    .line 301
    check-cast p1, Lxhd;

    .line 302
    .line 303
    invoke-interface {p1, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 304
    .line 305
    .line 306
    iget-object p0, p0, Lmap;->a:Ljava/lang/Object;

    .line 307
    .line 308
    check-cast p0, Lnwo;

    .line 309
    .line 310
    invoke-virtual {p0}, Lnwo;->g()V

    .line 311
    .line 312
    .line 313
    return-void

    .line 314
    :pswitch_7
    check-cast p1, Lnst;

    .line 315
    .line 316
    iget-object v0, p1, Lnst;->a:Lozf;

    .line 317
    .line 318
    iget-object v1, v0, Lozf;->u:Lwze;

    .line 319
    .line 320
    iget-object p0, p0, Lmap;->a:Ljava/lang/Object;

    .line 321
    .line 322
    invoke-virtual {v1}, Lwze;->isEmpty()Z

    .line 323
    .line 324
    .line 325
    move-result v1

    .line 326
    if-nez v1, :cond_4

    .line 327
    .line 328
    check-cast p0, Lnwi;

    .line 329
    .line 330
    invoke-virtual {p0, p1}, Lnwi;->d(Lnst;)V

    .line 331
    .line 332
    .line 333
    return-void

    .line 334
    :cond_4
    check-cast p0, Lnwi;

    .line 335
    .line 336
    iget-object v1, p0, Lnwi;->b:Landroid/content/Context;

    .line 337
    .line 338
    iget-object v0, v0, Lozf;->t:Ljava/lang/Object;

    .line 339
    .line 340
    invoke-static {v1}, Lowi;->b(Landroid/content/Context;)Lduw;

    .line 341
    .line 342
    .line 343
    move-result-object v1

    .line 344
    invoke-virtual {v1, v0}, Lduw;->h(Ljava/lang/Object;)Ldut;

    .line 345
    .line 346
    .line 347
    move-result-object v0

    .line 348
    new-instance v1, Lyld;

    .line 349
    .line 350
    invoke-direct {v1, p0, p1}, Lyld;-><init>(Lnwi;Lnst;)V

    .line 351
    .line 352
    .line 353
    new-instance p1, Lown;

    .line 354
    .line 355
    invoke-direct {p1, v1, v9}, Lown;-><init>(Lyld;I)V

    .line 356
    .line 357
    .line 358
    invoke-virtual {v0, p1}, Ldut;->a(Legb;)Ldut;

    .line 359
    .line 360
    .line 361
    move-result-object p1

    .line 362
    iget-object v0, p1, Ldut;->a:Lduw;

    .line 363
    .line 364
    new-instance v1, Legm;

    .line 365
    .line 366
    invoke-direct {v1, v0}, Legm;-><init>(Lduw;)V

    .line 367
    .line 368
    .line 369
    invoke-virtual {p1, v1}, Ldut;->t(Legn;)V

    .line 370
    .line 371
    .line 372
    iput-object v1, p0, Lnwi;->j:Legn;

    .line 373
    .line 374
    return-void

    .line 375
    :pswitch_8
    check-cast p1, Lwrk;

    .line 376
    .line 377
    invoke-virtual {p1}, Lwrk;->f()Z

    .line 378
    .line 379
    .line 380
    move-result v0

    .line 381
    const-string v1, "onTextBeforeCursorChangedInternal"

    .line 382
    .line 383
    const-string v2, "com/google/android/libraries/inputmethod/contentsuggestion/data/ContentSuggestionQueriesDispatcher"

    .line 384
    .line 385
    const-string v3, "ContentSuggestionQueriesDispatcher.java"

    .line 386
    .line 387
    if-nez v0, :cond_5

    .line 388
    .line 389
    sget-object p0, Lnvl;->a:Lxhg;

    .line 390
    .line 391
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 392
    .line 393
    .line 394
    move-result-object p0

    .line 395
    check-cast p0, Lxhd;

    .line 396
    .line 397
    const/16 p1, 0x71

    .line 398
    .line 399
    invoke-interface {p0, v2, v1, p1, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 400
    .line 401
    .line 402
    move-result-object p0

    .line 403
    check-cast p0, Lxhd;

    .line 404
    .line 405
    const-string p1, "no invalid content suggestion queries"

    .line 406
    .line 407
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 408
    .line 409
    .line 410
    return-void

    .line 411
    :cond_5
    invoke-virtual {p1}, Lwrk;->b()Ljava/lang/Object;

    .line 412
    .line 413
    .line 414
    move-result-object p1

    .line 415
    check-cast p1, Lnsu;

    .line 416
    .line 417
    sget-object v0, Lnsu;->a:Lnsu;

    .line 418
    .line 419
    invoke-virtual {p1, v0}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 420
    .line 421
    .line 422
    move-result v0

    .line 423
    if-nez v0, :cond_11

    .line 424
    .line 425
    iget-object p0, p0, Lmap;->a:Ljava/lang/Object;

    .line 426
    .line 427
    check-cast p0, Lnvl;

    .line 428
    .line 429
    iget-boolean v0, p0, Lnvl;->c:Z

    .line 430
    .line 431
    if-nez v0, :cond_6

    .line 432
    .line 433
    sget-object p0, Lnvl;->a:Lxhg;

    .line 434
    .line 435
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 436
    .line 437
    .line 438
    move-result-object p0

    .line 439
    check-cast p0, Lxhd;

    .line 440
    .line 441
    const/16 p1, 0x78

    .line 442
    .line 443
    invoke-interface {p0, v2, v1, p1, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 444
    .line 445
    .line 446
    move-result-object p0

    .line 447
    check-cast p0, Lxhd;

    .line 448
    .line 449
    const-string p1, "Skipped dispatching query since this ContentSuggestionQueriesDispatcher has been deactivated."

    .line 450
    .line 451
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 452
    .line 453
    .line 454
    return-void

    .line 455
    :cond_6
    iget-object p0, p0, Lnvl;->d:Lnwj;

    .line 456
    .line 457
    invoke-virtual {p0, p1, v9}, Lnwj;->f(Lnsu;Z)V

    .line 458
    .line 459
    .line 460
    return-void

    .line 461
    :pswitch_9
    check-cast p1, Lnsv;

    .line 462
    .line 463
    iget-object p0, p0, Lmap;->a:Ljava/lang/Object;

    .line 464
    .line 465
    check-cast p0, Lnwj;

    .line 466
    .line 467
    iget-object p0, p0, Lnwj;->a:Lnwn;

    .line 468
    .line 469
    if-eqz p0, :cond_11

    .line 470
    .line 471
    iget-object v0, p1, Lnsv;->b:Lwyx;

    .line 472
    .line 473
    invoke-virtual {v0}, Lwyx;->isEmpty()Z

    .line 474
    .line 475
    .line 476
    move-result v0

    .line 477
    if-eqz v0, :cond_7

    .line 478
    .line 479
    sget-object p1, Lxuf;->d:Lxuf;

    .line 480
    .line 481
    invoke-interface {p0, p1}, Lnwn;->a(Lxuf;)V

    .line 482
    .line 483
    .line 484
    return-void

    .line 485
    :cond_7
    invoke-interface {p0, p1}, Lnwn;->e(Lnsv;)V

    .line 486
    .line 487
    .line 488
    return-void

    .line 489
    :pswitch_a
    check-cast p1, Landroid/view/View;

    .line 490
    .line 491
    iget-object p0, p0, Lmap;->a:Ljava/lang/Object;

    .line 492
    .line 493
    sget-object v0, Lnoe;->a:Lj$/time/Duration;

    .line 494
    .line 495
    check-cast p1, Lcom/google/android/libraries/inputmethod/companionwidget/tooltip/WidgetTooltipView;

    .line 496
    .line 497
    check-cast p0, Landroid/view/View;

    .line 498
    .line 499
    invoke-static {p0}, Lnoe;->a(Landroid/view/View;)Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 500
    .line 501
    .line 502
    move-result-object v0

    .line 503
    if-nez v0, :cond_8

    .line 504
    .line 505
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/companionwidget/tooltip/WidgetTooltipView;->g()V

    .line 506
    .line 507
    .line 508
    return-void

    .line 509
    :cond_8
    new-instance v2, Landroid/graphics/Rect;

    .line 510
    .line 511
    invoke-direct {v2}, Landroid/graphics/Rect;-><init>()V

    .line 512
    .line 513
    .line 514
    invoke-static {v0, v2}, Ltrw;->H(Landroid/view/View;Landroid/graphics/Rect;)V

    .line 515
    .line 516
    .line 517
    new-instance v0, Landroid/graphics/Rect;

    .line 518
    .line 519
    invoke-direct {v0}, Landroid/graphics/Rect;-><init>()V

    .line 520
    .line 521
    .line 522
    invoke-static {p1, v0}, Lnoe;->c(Lcom/google/android/libraries/inputmethod/companionwidget/tooltip/WidgetTooltipView;Landroid/graphics/Rect;)V

    .line 523
    .line 524
    .line 525
    new-instance v3, Landroid/graphics/Rect;

    .line 526
    .line 527
    invoke-direct {v3}, Landroid/graphics/Rect;-><init>()V

    .line 528
    .line 529
    .line 530
    invoke-static {v3}, Ltsh;->A(Landroid/graphics/Rect;)V

    .line 531
    .line 532
    .line 533
    invoke-static {p1, v3}, Ltrw;->e(Landroid/view/View;Landroid/graphics/Rect;)Landroid/util/Size;

    .line 534
    .line 535
    .line 536
    move-result-object v3

    .line 537
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/companionwidget/tooltip/WidgetTooltipView;->h()I

    .line 538
    .line 539
    .line 540
    move-result v4

    .line 541
    add-int/lit8 v9, v4, -0x1

    .line 542
    .line 543
    if-eqz v4, :cond_d

    .line 544
    .line 545
    if-eqz v9, :cond_b

    .line 546
    .line 547
    if-eq v9, v6, :cond_a

    .line 548
    .line 549
    if-eq v9, v7, :cond_9

    .line 550
    .line 551
    if-ne v9, v8, :cond_c

    .line 552
    .line 553
    invoke-virtual {v2}, Landroid/graphics/Rect;->centerX()I

    .line 554
    .line 555
    .line 556
    move-result v1

    .line 557
    invoke-virtual {v0}, Landroid/graphics/Rect;->centerX()I

    .line 558
    .line 559
    .line 560
    move-result v4

    .line 561
    if-ge v1, v4, :cond_c

    .line 562
    .line 563
    iget v1, v2, Landroid/graphics/Rect;->left:I

    .line 564
    .line 565
    iget v4, v0, Landroid/graphics/Rect;->left:I

    .line 566
    .line 567
    sub-int/2addr v1, v4

    .line 568
    invoke-virtual {v3}, Landroid/util/Size;->getWidth()I

    .line 569
    .line 570
    .line 571
    move-result v4

    .line 572
    if-ge v1, v4, :cond_c

    .line 573
    .line 574
    invoke-virtual {p1, v8}, Lcom/google/android/libraries/inputmethod/companionwidget/tooltip/WidgetTooltipView;->i(I)V

    .line 575
    .line 576
    .line 577
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/companionwidget/tooltip/WidgetTooltipView;->getTranslationX()F

    .line 578
    .line 579
    .line 580
    move-result v1

    .line 581
    invoke-virtual {v3}, Landroid/util/Size;->getWidth()I

    .line 582
    .line 583
    .line 584
    move-result v3

    .line 585
    int-to-float v3, v3

    .line 586
    add-float/2addr v1, v3

    .line 587
    invoke-virtual {v2}, Landroid/graphics/Rect;->width()I

    .line 588
    .line 589
    .line 590
    move-result v2

    .line 591
    int-to-float v2, v2

    .line 592
    add-float/2addr v1, v2

    .line 593
    invoke-virtual {p1, v1}, Lcom/google/android/libraries/inputmethod/companionwidget/tooltip/WidgetTooltipView;->setTranslationX(F)V

    .line 594
    .line 595
    .line 596
    goto/16 :goto_1

    .line 597
    .line 598
    :cond_9
    invoke-virtual {v2}, Landroid/graphics/Rect;->centerX()I

    .line 599
    .line 600
    .line 601
    move-result v1

    .line 602
    invoke-virtual {v0}, Landroid/graphics/Rect;->centerX()I

    .line 603
    .line 604
    .line 605
    move-result v4

    .line 606
    if-le v1, v4, :cond_c

    .line 607
    .line 608
    iget v1, v0, Landroid/graphics/Rect;->right:I

    .line 609
    .line 610
    iget v4, v2, Landroid/graphics/Rect;->right:I

    .line 611
    .line 612
    sub-int/2addr v1, v4

    .line 613
    invoke-virtual {v3}, Landroid/util/Size;->getWidth()I

    .line 614
    .line 615
    .line 616
    move-result v4

    .line 617
    if-ge v1, v4, :cond_c

    .line 618
    .line 619
    invoke-virtual {p1, v5}, Lcom/google/android/libraries/inputmethod/companionwidget/tooltip/WidgetTooltipView;->i(I)V

    .line 620
    .line 621
    .line 622
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/companionwidget/tooltip/WidgetTooltipView;->getTranslationX()F

    .line 623
    .line 624
    .line 625
    move-result v1

    .line 626
    invoke-virtual {v3}, Landroid/util/Size;->getWidth()I

    .line 627
    .line 628
    .line 629
    move-result v3

    .line 630
    invoke-virtual {v2}, Landroid/graphics/Rect;->width()I

    .line 631
    .line 632
    .line 633
    move-result v2

    .line 634
    add-int/2addr v3, v2

    .line 635
    int-to-float v2, v3

    .line 636
    sub-float/2addr v1, v2

    .line 637
    invoke-virtual {p1, v1}, Lcom/google/android/libraries/inputmethod/companionwidget/tooltip/WidgetTooltipView;->setTranslationX(F)V

    .line 638
    .line 639
    .line 640
    goto :goto_1

    .line 641
    :cond_a
    invoke-virtual {v2}, Landroid/graphics/Rect;->centerY()I

    .line 642
    .line 643
    .line 644
    move-result v1

    .line 645
    invoke-virtual {v0}, Landroid/graphics/Rect;->centerY()I

    .line 646
    .line 647
    .line 648
    move-result v4

    .line 649
    if-le v1, v4, :cond_c

    .line 650
    .line 651
    iget v1, v0, Landroid/graphics/Rect;->bottom:I

    .line 652
    .line 653
    iget v4, v2, Landroid/graphics/Rect;->bottom:I

    .line 654
    .line 655
    sub-int/2addr v1, v4

    .line 656
    invoke-virtual {v3}, Landroid/util/Size;->getHeight()I

    .line 657
    .line 658
    .line 659
    move-result v4

    .line 660
    if-ge v1, v4, :cond_c

    .line 661
    .line 662
    invoke-virtual {p1, v6}, Lcom/google/android/libraries/inputmethod/companionwidget/tooltip/WidgetTooltipView;->i(I)V

    .line 663
    .line 664
    .line 665
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/companionwidget/tooltip/WidgetTooltipView;->getTranslationY()F

    .line 666
    .line 667
    .line 668
    move-result v1

    .line 669
    invoke-virtual {v3}, Landroid/util/Size;->getHeight()I

    .line 670
    .line 671
    .line 672
    move-result v3

    .line 673
    invoke-virtual {v2}, Landroid/graphics/Rect;->height()I

    .line 674
    .line 675
    .line 676
    move-result v2

    .line 677
    add-int/2addr v3, v2

    .line 678
    int-to-float v2, v3

    .line 679
    sub-float/2addr v1, v2

    .line 680
    invoke-virtual {p1, v1}, Lcom/google/android/libraries/inputmethod/companionwidget/tooltip/WidgetTooltipView;->setTranslationY(F)V

    .line 681
    .line 682
    .line 683
    goto :goto_1

    .line 684
    :cond_b
    invoke-virtual {v2}, Landroid/graphics/Rect;->centerY()I

    .line 685
    .line 686
    .line 687
    move-result v1

    .line 688
    invoke-virtual {v0}, Landroid/graphics/Rect;->centerY()I

    .line 689
    .line 690
    .line 691
    move-result v4

    .line 692
    if-ge v1, v4, :cond_c

    .line 693
    .line 694
    iget v1, v2, Landroid/graphics/Rect;->top:I

    .line 695
    .line 696
    iget v4, v0, Landroid/graphics/Rect;->top:I

    .line 697
    .line 698
    sub-int/2addr v1, v4

    .line 699
    invoke-virtual {v3}, Landroid/util/Size;->getHeight()I

    .line 700
    .line 701
    .line 702
    move-result v4

    .line 703
    if-ge v1, v4, :cond_c

    .line 704
    .line 705
    invoke-virtual {p1, v7}, Lcom/google/android/libraries/inputmethod/companionwidget/tooltip/WidgetTooltipView;->i(I)V

    .line 706
    .line 707
    .line 708
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/companionwidget/tooltip/WidgetTooltipView;->getTranslationY()F

    .line 709
    .line 710
    .line 711
    move-result v1

    .line 712
    invoke-virtual {v3}, Landroid/util/Size;->getHeight()I

    .line 713
    .line 714
    .line 715
    move-result v3

    .line 716
    int-to-float v3, v3

    .line 717
    add-float/2addr v1, v3

    .line 718
    invoke-virtual {v2}, Landroid/graphics/Rect;->height()I

    .line 719
    .line 720
    .line 721
    move-result v2

    .line 722
    int-to-float v2, v2

    .line 723
    add-float/2addr v1, v2

    .line 724
    invoke-virtual {p1, v1}, Lcom/google/android/libraries/inputmethod/companionwidget/tooltip/WidgetTooltipView;->setTranslationY(F)V

    .line 725
    .line 726
    .line 727
    :cond_c
    :goto_1
    invoke-static {p1, p0, v0}, Lnoe;->b(Lcom/google/android/libraries/inputmethod/companionwidget/tooltip/WidgetTooltipView;Landroid/view/View;Landroid/graphics/Rect;)V

    .line 728
    .line 729
    .line 730
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/companionwidget/tooltip/WidgetTooltipView;->g()V

    .line 731
    .line 732
    .line 733
    return-void

    .line 734
    :cond_d
    throw v1

    .line 735
    :pswitch_b
    check-cast p1, Lqye;

    .line 736
    .line 737
    iget-object p0, p0, Lmap;->a:Ljava/lang/Object;

    .line 738
    .line 739
    check-cast p0, Landroid/animation/ValueAnimator;

    .line 740
    .line 741
    invoke-virtual {p0}, Landroid/animation/ValueAnimator;->getAnimatedValue()Ljava/lang/Object;

    .line 742
    .line 743
    .line 744
    move-result-object p0

    .line 745
    check-cast p0, Ljava/lang/Integer;

    .line 746
    .line 747
    invoke-virtual {p0}, Ljava/lang/Integer;->intValue()I

    .line 748
    .line 749
    .line 750
    move-result p0

    .line 751
    invoke-virtual {p1, p0}, Lqye;->L(I)V

    .line 752
    .line 753
    .line 754
    return-void

    .line 755
    :pswitch_c
    check-cast p1, Lojj;

    .line 756
    .line 757
    iget-object p0, p0, Lmap;->a:Ljava/lang/Object;

    .line 758
    .line 759
    check-cast p0, Lsqe;

    .line 760
    .line 761
    invoke-virtual {p0, p1}, Lsqe;->o(Lojj;)V

    .line 762
    .line 763
    .line 764
    return-void

    .line 765
    :pswitch_d
    check-cast p1, Lnes;

    .line 766
    .line 767
    iget-object p0, p0, Lmap;->a:Ljava/lang/Object;

    .line 768
    .line 769
    sget-object v0, Lnet;->a:Lnet;

    .line 770
    .line 771
    check-cast p0, Landroid/net/Uri;

    .line 772
    .line 773
    invoke-virtual {p1, p0, v0}, Lnes;->b(Landroid/net/Uri;Lnet;)V

    .line 774
    .line 775
    .line 776
    return-void

    .line 777
    :pswitch_e
    check-cast p1, Landroid/net/Uri;

    .line 778
    .line 779
    iget-object p0, p0, Lmap;->a:Ljava/lang/Object;

    .line 780
    .line 781
    sget-object v0, Lnet;->a:Lnet;

    .line 782
    .line 783
    check-cast p0, Lnes;

    .line 784
    .line 785
    invoke-virtual {p0, p1, v0}, Lnes;->b(Landroid/net/Uri;Lnet;)V

    .line 786
    .line 787
    .line 788
    return-void

    .line 789
    :pswitch_f
    check-cast p1, Lnes;

    .line 790
    .line 791
    iget-object p0, p0, Lmap;->a:Ljava/lang/Object;

    .line 792
    .line 793
    sget-object v0, Lnet;->b:Lnet;

    .line 794
    .line 795
    check-cast p0, Landroid/net/Uri;

    .line 796
    .line 797
    invoke-virtual {p1, p0, v0}, Lnes;->b(Landroid/net/Uri;Lnet;)V

    .line 798
    .line 799
    .line 800
    return-void

    .line 801
    :pswitch_10
    check-cast p1, Ljava/lang/Boolean;

    .line 802
    .line 803
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 804
    .line 805
    .line 806
    move-result p1

    .line 807
    iget-object p0, p0, Lmap;->a:Ljava/lang/Object;

    .line 808
    .line 809
    move-object v0, p0

    .line 810
    check-cast v0, Lmwu;

    .line 811
    .line 812
    invoke-virtual {v0}, Lmwu;->h()V

    .line 813
    .line 814
    .line 815
    if-nez p1, :cond_e

    .line 816
    .line 817
    iget-boolean v0, v0, Lmwu;->g:Z

    .line 818
    .line 819
    if-eqz v0, :cond_e

    .line 820
    .line 821
    move-object v0, p0

    .line 822
    check-cast v0, Lmyu;

    .line 823
    .line 824
    iget-object v0, v0, Lmyu;->s:Lnrb;

    .line 825
    .line 826
    iget-object v2, v0, Lnrb;->b:Ljava/lang/Object;

    .line 827
    .line 828
    move-object v3, v2

    .line 829
    check-cast v3, Lmwr;

    .line 830
    .line 831
    invoke-virtual {v3}, Lmwr;->d()Lwyx;

    .line 832
    .line 833
    .line 834
    move-result-object v4

    .line 835
    check-cast v2, Lmwv;

    .line 836
    .line 837
    invoke-virtual {v2, v4}, Lmwv;->j(Ljava/util/List;)V

    .line 838
    .line 839
    .line 840
    iget-object v4, v2, Lmwv;->c:Lqzm;

    .line 841
    .line 842
    iget-object v2, v2, Lmwv;->d:Loam;

    .line 843
    .line 844
    invoke-static {v2}, Lmxq;->a(Loam;)I

    .line 845
    .line 846
    .line 847
    move-result v2

    .line 848
    const/4 v5, -0x1

    .line 849
    invoke-virtual {v4, v2, v5}, Lcgm;->l(II)I

    .line 850
    .line 851
    .line 852
    move-result v5

    .line 853
    iget-object v0, v0, Lnrb;->a:Ljava/lang/Object;

    .line 854
    .line 855
    check-cast v0, Lnki;

    .line 856
    .line 857
    invoke-virtual {v0}, Lnki;->a()I

    .line 858
    .line 859
    .line 860
    move-result v0

    .line 861
    invoke-virtual {v3, v5, v0}, Lmwr;->a(II)I

    .line 862
    .line 863
    .line 864
    move-result v0

    .line 865
    invoke-virtual {v4, v2, v0}, Lcgm;->r(II)V

    .line 866
    .line 867
    .line 868
    :cond_e
    check-cast p0, Lmyu;

    .line 869
    .line 870
    iput-object v1, p0, Lmyu;->p:Lmys;

    .line 871
    .line 872
    if-eqz p1, :cond_f

    .line 873
    .line 874
    iget-object p1, p0, Lmyu;->s:Lnrb;

    .line 875
    .line 876
    invoke-virtual {p1}, Lnrb;->f()V

    .line 877
    .line 878
    .line 879
    :cond_f
    invoke-virtual {p0}, Lmyu;->r()V

    .line 880
    .line 881
    .line 882
    iget-object p0, p0, Lmyu;->s:Lnrb;

    .line 883
    .line 884
    iget-object p0, p0, Lnrb;->a:Ljava/lang/Object;

    .line 885
    .line 886
    check-cast p0, Lnki;

    .line 887
    .line 888
    iget-object p0, p0, Lnki;->b:Ljava/lang/Object;

    .line 889
    .line 890
    check-cast p0, Lmyf;

    .line 891
    .line 892
    iget-object p0, p0, Lmyf;->j:Lmuo;

    .line 893
    .line 894
    if-eqz p0, :cond_11

    .line 895
    .line 896
    invoke-interface {p0}, Lmuo;->d()V

    .line 897
    .line 898
    .line 899
    goto :goto_2

    .line 900
    :pswitch_11
    check-cast p1, Loyr;

    .line 901
    .line 902
    iget-object p0, p0, Lmap;->a:Ljava/lang/Object;

    .line 903
    .line 904
    check-cast p0, Lmws;

    .line 905
    .line 906
    invoke-virtual {p0}, Lmws;->d()V

    .line 907
    .line 908
    .line 909
    goto :goto_2

    .line 910
    :pswitch_12
    check-cast p1, Lwyx;

    .line 911
    .line 912
    iget-object p0, p0, Lmap;->a:Ljava/lang/Object;

    .line 913
    .line 914
    check-cast p0, Lkuq;

    .line 915
    .line 916
    invoke-virtual {p0, p1, v5}, Lkuq;->p(Lwyx;I)V

    .line 917
    .line 918
    .line 919
    invoke-virtual {p0, p1}, Lkuq;->o(Lwyx;)V

    .line 920
    .line 921
    .line 922
    goto :goto_2

    .line 923
    :pswitch_13
    check-cast p1, Ljava/lang/String;

    .line 924
    .line 925
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 926
    .line 927
    invoke-direct {v0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 928
    .line 929
    .line 930
    iget-object p0, p0, Lmap;->a:Ljava/lang/Object;

    .line 931
    .line 932
    check-cast p0, Ljava/util/concurrent/atomic/AtomicReference;

    .line 933
    .line 934
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 935
    .line 936
    .line 937
    move-result-object p1

    .line 938
    check-cast p1, Ljava/lang/IllegalStateException;

    .line 939
    .line 940
    if-nez p1, :cond_10

    .line 941
    .line 942
    invoke-virtual {p0, v0}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 943
    .line 944
    .line 945
    goto :goto_2

    .line 946
    :cond_10
    invoke-virtual {p1, v0}, Ljava/lang/IllegalStateException;->addSuppressed(Ljava/lang/Throwable;)V

    .line 947
    .line 948
    .line 949
    :cond_11
    :goto_2
    return-void

    .line 950
    nop

    .line 951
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

.method public final synthetic andThen(Ljava/util/function/Consumer;)Ljava/util/function/Consumer;
    .locals 1

    .line 1
    iget v0, p0, Lmap;->$cid:I

    .line 2
    .line 3
    packed-switch v0, :pswitch_data_0

    .line 4
    .line 5
    .line 6
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    goto :goto_0

    .line 11
    :pswitch_0
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    goto :goto_0

    .line 16
    :pswitch_1
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    goto :goto_0

    .line 21
    :pswitch_2
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    goto :goto_0

    .line 26
    :pswitch_3
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    goto :goto_0

    .line 31
    :pswitch_4
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    goto :goto_0

    .line 36
    :pswitch_5
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    goto :goto_0

    .line 41
    :pswitch_6
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 42
    .line 43
    .line 44
    move-result-object p0

    .line 45
    goto :goto_0

    .line 46
    :pswitch_7
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 47
    .line 48
    .line 49
    move-result-object p0

    .line 50
    goto :goto_0

    .line 51
    :pswitch_8
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 52
    .line 53
    .line 54
    move-result-object p0

    .line 55
    goto :goto_0

    .line 56
    :pswitch_9
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 57
    .line 58
    .line 59
    move-result-object p0

    .line 60
    goto :goto_0

    .line 61
    :pswitch_a
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 62
    .line 63
    .line 64
    move-result-object p0

    .line 65
    goto :goto_0

    .line 66
    :pswitch_b
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 67
    .line 68
    .line 69
    move-result-object p0

    .line 70
    goto :goto_0

    .line 71
    :pswitch_c
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 72
    .line 73
    .line 74
    move-result-object p0

    .line 75
    goto :goto_0

    .line 76
    :pswitch_d
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 77
    .line 78
    .line 79
    move-result-object p0

    .line 80
    goto :goto_0

    .line 81
    :pswitch_e
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 82
    .line 83
    .line 84
    move-result-object p0

    .line 85
    goto :goto_0

    .line 86
    :pswitch_f
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 87
    .line 88
    .line 89
    move-result-object p0

    .line 90
    goto :goto_0

    .line 91
    :pswitch_10
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 92
    .line 93
    .line 94
    move-result-object p0

    .line 95
    goto :goto_0

    .line 96
    :pswitch_11
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 97
    .line 98
    .line 99
    move-result-object p0

    .line 100
    goto :goto_0

    .line 101
    :pswitch_12
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 102
    .line 103
    .line 104
    move-result-object p0

    .line 105
    goto :goto_0

    .line 106
    :pswitch_13
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 107
    .line 108
    .line 109
    move-result-object p0

    .line 110
    :goto_0
    return-object p0

    .line 111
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
