.class public final synthetic Lnle;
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
    iput p3, p0, Lnle;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lnle;->a:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Lnle;->b:Ljava/lang/Object;

    .line 9
    .line 10
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V
    .locals 0

    .line 11
    iput p3, p0, Lnle;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lnle;->b:Ljava/lang/Object;

    iput-object p2, p0, Lnle;->a:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final run()V
    .locals 10

    .line 1
    iget v0, p0, Lnle;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/4 v2, 0x0

    .line 5
    const/4 v3, 0x1

    .line 6
    packed-switch v0, :pswitch_data_0

    .line 7
    .line 8
    .line 9
    iget-object v0, p0, Lnle;->a:Ljava/lang/Object;

    .line 10
    .line 11
    iget-object p0, p0, Lnle;->b:Ljava/lang/Object;

    .line 12
    .line 13
    check-cast p0, Loaw;

    .line 14
    .line 15
    check-cast v0, Lozm;

    .line 16
    .line 17
    invoke-virtual {p0, v0}, Loaw;->a(Lozm;)V

    .line 18
    .line 19
    .line 20
    return-void

    .line 21
    :pswitch_0
    iget-object v0, p0, Lnle;->b:Ljava/lang/Object;

    .line 22
    .line 23
    check-cast v0, Landroid/view/View;

    .line 24
    .line 25
    const v1, 0x7f0b0271

    .line 26
    .line 27
    .line 28
    invoke-static {v0, v1}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    .line 29
    .line 30
    .line 31
    move-result-object v0

    .line 32
    check-cast v0, Lcom/google/android/material/button/MaterialButton;

    .line 33
    .line 34
    invoke-virtual {v0}, Lcom/google/android/material/button/MaterialButton;->requestFocus()Z

    .line 35
    .line 36
    .line 37
    iget-object p0, p0, Lnle;->a:Ljava/lang/Object;

    .line 38
    .line 39
    check-cast p0, Lnws;

    .line 40
    .line 41
    iget-object p0, p0, Lnws;->s:Lmrd;

    .line 42
    .line 43
    invoke-interface {p0, v0}, Lmrd;->l(Landroid/view/View;)V

    .line 44
    .line 45
    .line 46
    return-void

    .line 47
    :pswitch_1
    iget-object v0, p0, Lnle;->a:Ljava/lang/Object;

    .line 48
    .line 49
    check-cast v0, Lyld;

    .line 50
    .line 51
    iget-object v0, v0, Lyld;->b:Ljava/lang/Object;

    .line 52
    .line 53
    iget-object p0, p0, Lnle;->b:Ljava/lang/Object;

    .line 54
    .line 55
    check-cast p0, Lnst;

    .line 56
    .line 57
    check-cast v0, Lnwi;

    .line 58
    .line 59
    invoke-virtual {v0, p0}, Lnwi;->d(Lnst;)V

    .line 60
    .line 61
    .line 62
    return-void

    .line 63
    :pswitch_2
    iget-object v0, p0, Lnle;->a:Ljava/lang/Object;

    .line 64
    .line 65
    check-cast v0, Lnsa;

    .line 66
    .line 67
    invoke-static {v0}, Lnrt;->d(Lnsa;)Lxqd;

    .line 68
    .line 69
    .line 70
    move-result-object v0

    .line 71
    iget-object p0, p0, Lnle;->b:Ljava/lang/Object;

    .line 72
    .line 73
    check-cast p0, Lnrt;

    .line 74
    .line 75
    iget-object p0, p0, Lnrt;->q:Lacjv;

    .line 76
    .line 77
    invoke-virtual {p0, v0}, Lacjv;->P(Lxqd;)V

    .line 78
    .line 79
    .line 80
    return-void

    .line 81
    :pswitch_3
    iget-object v0, p0, Lnle;->a:Ljava/lang/Object;

    .line 82
    .line 83
    check-cast v0, Lnsa;

    .line 84
    .line 85
    invoke-static {v0}, Lnrt;->d(Lnsa;)Lxqd;

    .line 86
    .line 87
    .line 88
    move-result-object v0

    .line 89
    iget-object p0, p0, Lnle;->b:Ljava/lang/Object;

    .line 90
    .line 91
    check-cast p0, Lnrt;

    .line 92
    .line 93
    iget-object p0, p0, Lnrt;->q:Lacjv;

    .line 94
    .line 95
    invoke-virtual {p0, v0}, Lacjv;->P(Lxqd;)V

    .line 96
    .line 97
    .line 98
    return-void

    .line 99
    :pswitch_4
    iget-object v0, p0, Lnle;->a:Ljava/lang/Object;

    .line 100
    .line 101
    iget-object p0, p0, Lnle;->b:Ljava/lang/Object;

    .line 102
    .line 103
    check-cast p0, Lnpw;

    .line 104
    .line 105
    invoke-virtual {p0, v0}, Lnpw;->execute(Ljava/lang/Runnable;)V

    .line 106
    .line 107
    .line 108
    return-void

    .line 109
    :pswitch_5
    iget-object v0, p0, Lnle;->a:Ljava/lang/Object;

    .line 110
    .line 111
    iget-object p0, p0, Lnle;->b:Ljava/lang/Object;

    .line 112
    .line 113
    check-cast p0, Lnpw;

    .line 114
    .line 115
    invoke-virtual {p0, v0}, Lnpw;->execute(Ljava/lang/Runnable;)V

    .line 116
    .line 117
    .line 118
    return-void

    .line 119
    :pswitch_6
    iget-object v0, p0, Lnle;->a:Ljava/lang/Object;

    .line 120
    .line 121
    iget-object p0, p0, Lnle;->b:Ljava/lang/Object;

    .line 122
    .line 123
    check-cast p0, Lybi;

    .line 124
    .line 125
    invoke-virtual {p0, v0}, Lybi;->execute(Ljava/lang/Runnable;)V

    .line 126
    .line 127
    .line 128
    return-void

    .line 129
    :pswitch_7
    iget-object v0, p0, Lnle;->a:Ljava/lang/Object;

    .line 130
    .line 131
    move-object v1, v0

    .line 132
    check-cast v1, Ljava/util/concurrent/ExecutionException;

    .line 133
    .line 134
    invoke-virtual {v1}, Ljava/util/concurrent/ExecutionException;->getCause()Ljava/lang/Throwable;

    .line 135
    .line 136
    .line 137
    move-result-object v1

    .line 138
    if-eqz v1, :cond_0

    .line 139
    .line 140
    move-object v0, v1

    .line 141
    :cond_0
    sget-object v1, Lnpo;->a:Lxhg;

    .line 142
    .line 143
    invoke-virtual {v1}, Lxgw;->c()Lxhu;

    .line 144
    .line 145
    .line 146
    move-result-object v1

    .line 147
    check-cast v1, Lxhd;

    .line 148
    .line 149
    check-cast v0, Ljava/lang/Throwable;

    .line 150
    .line 151
    invoke-interface {v1, v0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 152
    .line 153
    .line 154
    move-result-object v0

    .line 155
    check-cast v0, Lxhd;

    .line 156
    .line 157
    const/16 v1, 0x81

    .line 158
    .line 159
    const-string v2, "AsyncTaskAdapter.java"

    .line 160
    .line 161
    const-string v3, "com/google/android/libraries/inputmethod/concurrent/AsyncTaskAdapter"

    .line 162
    .line 163
    const-string v4, "onFailure"

    .line 164
    .line 165
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 166
    .line 167
    .line 168
    move-result-object v0

    .line 169
    check-cast v0, Lxhd;

    .line 170
    .line 171
    const-string v1, "Caught exception during task execution"

    .line 172
    .line 173
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 174
    .line 175
    .line 176
    iget-object p0, p0, Lnle;->b:Ljava/lang/Object;

    .line 177
    .line 178
    check-cast p0, Lnpo;

    .line 179
    .line 180
    invoke-virtual {p0}, Lnpo;->a()V

    .line 181
    .line 182
    .line 183
    return-void

    .line 184
    :pswitch_8
    sget-object v0, Lnoe;->a:Lj$/time/Duration;

    .line 185
    .line 186
    iget-object v0, p0, Lnle;->a:Ljava/lang/Object;

    .line 187
    .line 188
    if-nez v0, :cond_1

    .line 189
    .line 190
    iget-object p0, p0, Lnle;->b:Ljava/lang/Object;

    .line 191
    .line 192
    check-cast p0, Lnod;

    .line 193
    .line 194
    iget-object p0, p0, Lnod;->n:Ljava/lang/Runnable;

    .line 195
    .line 196
    if-eqz p0, :cond_8

    .line 197
    .line 198
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 199
    .line 200
    .line 201
    return-void

    .line 202
    :cond_1
    invoke-interface {v0}, Ljava/lang/Runnable;->run()V

    .line 203
    .line 204
    .line 205
    return-void

    .line 206
    :pswitch_9
    iget-object v0, p0, Lnle;->b:Ljava/lang/Object;

    .line 207
    .line 208
    check-cast v0, Lnnz;

    .line 209
    .line 210
    iget-object v1, v0, Lnnz;->e:Lnod;

    .line 211
    .line 212
    iget-object p0, p0, Lnle;->a:Ljava/lang/Object;

    .line 213
    .line 214
    if-ne p0, v1, :cond_8

    .line 215
    .line 216
    check-cast p0, Lnod;

    .line 217
    .line 218
    invoke-virtual {v0, p0}, Lnnz;->f(Lnod;)V

    .line 219
    .line 220
    .line 221
    return-void

    .line 222
    :pswitch_a
    iget-object v0, p0, Lnle;->a:Ljava/lang/Object;

    .line 223
    .line 224
    iget-object p0, p0, Lnle;->b:Ljava/lang/Object;

    .line 225
    .line 226
    check-cast p0, Lnnz;

    .line 227
    .line 228
    iget-object v2, p0, Lnnz;->e:Lnod;

    .line 229
    .line 230
    if-ne v0, v2, :cond_2

    .line 231
    .line 232
    iput-object v1, p0, Lnnz;->e:Lnod;

    .line 233
    .line 234
    iput-object v1, p0, Lnnz;->c:Lcom/google/android/libraries/inputmethod/companionwidget/tooltip/WidgetTooltipView;

    .line 235
    .line 236
    :cond_2
    check-cast v0, Lnod;

    .line 237
    .line 238
    iget-object p0, v0, Lnod;->o:Ljava/lang/Runnable;

    .line 239
    .line 240
    if-eqz p0, :cond_8

    .line 241
    .line 242
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 243
    .line 244
    .line 245
    return-void

    .line 246
    :pswitch_b
    iget-object v0, p0, Lnle;->a:Ljava/lang/Object;

    .line 247
    .line 248
    iget-object p0, p0, Lnle;->b:Ljava/lang/Object;

    .line 249
    .line 250
    check-cast p0, Lnnz;

    .line 251
    .line 252
    iget-object v1, p0, Lnnz;->e:Lnod;

    .line 253
    .line 254
    if-ne v0, v1, :cond_8

    .line 255
    .line 256
    iget-object v1, p0, Lnnz;->f:Ljava/util/Set;

    .line 257
    .line 258
    check-cast v0, Lnod;

    .line 259
    .line 260
    iget-object v2, v0, Lnod;->a:Ljava/lang/String;

    .line 261
    .line 262
    invoke-interface {v1, v2}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 263
    .line 264
    .line 265
    iget-object p0, p0, Lnnz;->g:Ljava/util/Set;

    .line 266
    .line 267
    iget-object v1, v0, Lnod;->r:Lnoc;

    .line 268
    .line 269
    invoke-interface {p0, v1}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 270
    .line 271
    .line 272
    iget-object p0, v0, Lnod;->n:Ljava/lang/Runnable;

    .line 273
    .line 274
    if-eqz p0, :cond_8

    .line 275
    .line 276
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 277
    .line 278
    .line 279
    return-void

    .line 280
    :pswitch_c
    iget-object v0, p0, Lnle;->b:Ljava/lang/Object;

    .line 281
    .line 282
    check-cast v0, Lnng;

    .line 283
    .line 284
    iput-object v1, v0, Lnng;->g:Lnmo;

    .line 285
    .line 286
    iget-object p0, p0, Lnle;->a:Ljava/lang/Object;

    .line 287
    .line 288
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 289
    .line 290
    .line 291
    return-void

    .line 292
    :pswitch_d
    iget-object v0, p0, Lnle;->a:Ljava/lang/Object;

    .line 293
    .line 294
    check-cast v0, Lnmf;

    .line 295
    .line 296
    iget-boolean v1, v0, Lnmf;->g:Z

    .line 297
    .line 298
    if-eqz v1, :cond_8

    .line 299
    .line 300
    iget-object p0, p0, Lnle;->b:Ljava/lang/Object;

    .line 301
    .line 302
    iput-boolean v3, v0, Lnmf;->h:Z

    .line 303
    .line 304
    iget-object v1, v0, Lnmf;->e:Lnoi;

    .line 305
    .line 306
    if-eqz v1, :cond_3

    .line 307
    .line 308
    move-object v4, p0

    .line 309
    check-cast v4, Landroid/view/View;

    .line 310
    .line 311
    invoke-virtual {v1, v4}, Lnoi;->b(Landroid/view/View;)V

    .line 312
    .line 313
    .line 314
    :cond_3
    iget-boolean v1, v0, Lnmf;->d:Z

    .line 315
    .line 316
    iget-object v4, v0, Lnmf;->c:Lqzm;

    .line 317
    .line 318
    if-eq v3, v1, :cond_4

    .line 319
    .line 320
    const-string v5, "horizontal_tooltip_shown_times"

    .line 321
    .line 322
    goto :goto_0

    .line 323
    :cond_4
    const-string v5, "vertical_tooltip_shown_times"

    .line 324
    .line 325
    :goto_0
    invoke-virtual {v4, v5, v2}, Lcgm;->b(Ljava/lang/String;I)I

    .line 326
    .line 327
    .line 328
    move-result v6

    .line 329
    const v7, 0x7fffffff

    .line 330
    .line 331
    .line 332
    if-ge v6, v7, :cond_5

    .line 333
    .line 334
    add-int/lit8 v6, v6, 0x1

    .line 335
    .line 336
    :cond_5
    invoke-virtual {v4, v5, v6}, Lcgm;->g(Ljava/lang/String;I)V

    .line 337
    .line 338
    .line 339
    if-eqz v1, :cond_6

    .line 340
    .line 341
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 342
    .line 343
    .line 344
    move-result-object p0

    .line 345
    invoke-virtual {p0}, Lj$/time/Instant;->getEpochSecond()J

    .line 346
    .line 347
    .line 348
    move-result-wide v8

    .line 349
    const-string p0, "vertical_tooltip_shown_timestamp"

    .line 350
    .line 351
    invoke-virtual {v4, p0, v8, v9}, Lcgm;->h(Ljava/lang/String;J)V

    .line 352
    .line 353
    .line 354
    goto :goto_1

    .line 355
    :cond_6
    check-cast p0, Landroid/view/View;

    .line 356
    .line 357
    invoke-virtual {p0}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 358
    .line 359
    .line 360
    move-result-object p0

    .line 361
    invoke-static {p0}, Lnok;->a(Landroid/content/Context;)Lj$/time/Duration;

    .line 362
    .line 363
    .line 364
    move-result-object p0

    .line 365
    invoke-virtual {p0}, Lj$/time/Duration;->toMinutes()J

    .line 366
    .line 367
    .line 368
    move-result-wide v8

    .line 369
    const-string p0, "toolbar_shown_duration_on_horizontal_tooltip_shown"

    .line 370
    .line 371
    invoke-virtual {v4, p0, v8, v9}, Lcgm;->h(Ljava/lang/String;J)V

    .line 372
    .line 373
    .line 374
    :goto_1
    if-eq v6, v7, :cond_8

    .line 375
    .line 376
    iget-object p0, v0, Lnmf;->i:Lqhw;

    .line 377
    .line 378
    sget-object v0, Lnns;->e:Lnns;

    .line 379
    .line 380
    if-eq v3, v1, :cond_7

    .line 381
    .line 382
    const/4 v1, 0x4

    .line 383
    goto :goto_2

    .line 384
    :cond_7
    move v1, v3

    .line 385
    :goto_2
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 386
    .line 387
    .line 388
    move-result-object v1

    .line 389
    const/4 v4, 0x3

    .line 390
    new-array v4, v4, [Ljava/lang/Object;

    .line 391
    .line 392
    aput-object v1, v4, v3

    .line 393
    .line 394
    invoke-static {v6}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 395
    .line 396
    .line 397
    move-result-object v1

    .line 398
    sget-object v3, Lmsa;->b:Lmsa;

    .line 399
    .line 400
    aput-object v3, v4, v2

    .line 401
    .line 402
    const/4 v2, 0x2

    .line 403
    aput-object v1, v4, v2

    .line 404
    .line 405
    invoke-interface {p0, v0, v4}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 406
    .line 407
    .line 408
    return-void

    .line 409
    :pswitch_e
    iget-object v0, p0, Lnle;->b:Ljava/lang/Object;

    .line 410
    .line 411
    new-instance v1, Lnle;

    .line 412
    .line 413
    iget-object p0, p0, Lnle;->a:Ljava/lang/Object;

    .line 414
    .line 415
    const/4 v2, 0x6

    .line 416
    invoke-direct {v1, p0, v0, v2}, Lnle;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 417
    .line 418
    .line 419
    invoke-static {v1}, Lvmf;->e(Ljava/lang/Runnable;)V

    .line 420
    .line 421
    .line 422
    goto :goto_3

    .line 423
    :pswitch_f
    iget-object v0, p0, Lnle;->a:Ljava/lang/Object;

    .line 424
    .line 425
    move-object v1, v0

    .line 426
    check-cast v1, Lnmb;

    .line 427
    .line 428
    iget-object v2, v1, Lnmb;->b:Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetSoftKeyboardView;

    .line 429
    .line 430
    invoke-virtual {v2}, Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetSoftKeyboardView;->getHeight()I

    .line 431
    .line 432
    .line 433
    move-result v3

    .line 434
    check-cast v0, Lnkf;

    .line 435
    .line 436
    invoke-virtual {v0}, Lnkf;->b()F

    .line 437
    .line 438
    .line 439
    move-result v0

    .line 440
    invoke-virtual {v2}, Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetSoftKeyboardView;->getTranslationY()F

    .line 441
    .line 442
    .line 443
    move-result v2

    .line 444
    add-float/2addr v0, v2

    .line 445
    iget-object p0, p0, Lnle;->b:Ljava/lang/Object;

    .line 446
    .line 447
    check-cast p0, Landroid/content/Context;

    .line 448
    .line 449
    invoke-virtual {v1, p0, v3, v0}, Lnmb;->t(Landroid/content/Context;IF)Z

    .line 450
    .line 451
    .line 452
    move-result p0

    .line 453
    iget-boolean v0, v1, Lnmb;->g:Z

    .line 454
    .line 455
    if-eq v0, p0, :cond_8

    .line 456
    .line 457
    iput-boolean p0, v1, Lnmb;->g:Z

    .line 458
    .line 459
    invoke-virtual {v1, p0}, Lnmb;->s(Z)V

    .line 460
    .line 461
    .line 462
    goto :goto_3

    .line 463
    :pswitch_10
    iget-object p0, p0, Lnle;->b:Ljava/lang/Object;

    .line 464
    .line 465
    check-cast p0, Landroid/view/View;

    .line 466
    .line 467
    invoke-static {p0}, Lnlv;->i(Landroid/view/View;)V

    .line 468
    .line 469
    .line 470
    goto :goto_3

    .line 471
    :pswitch_11
    iget-object v0, p0, Lnle;->b:Ljava/lang/Object;

    .line 472
    .line 473
    check-cast v0, Lnlz;

    .line 474
    .line 475
    iget-object v0, v0, Lnlz;->r:Lsqe;

    .line 476
    .line 477
    invoke-virtual {v0, v3}, Lsqe;->q(Z)V

    .line 478
    .line 479
    .line 480
    iget-object p0, p0, Lnle;->a:Ljava/lang/Object;

    .line 481
    .line 482
    if-eqz p0, :cond_8

    .line 483
    .line 484
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 485
    .line 486
    .line 487
    goto :goto_3

    .line 488
    :pswitch_12
    iget-object v0, p0, Lnle;->b:Ljava/lang/Object;

    .line 489
    .line 490
    check-cast v0, Landroid/content/Context;

    .line 491
    .line 492
    invoke-static {v0}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 493
    .line 494
    .line 495
    move-result-object v0

    .line 496
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 497
    .line 498
    .line 499
    move-result-object v1

    .line 500
    invoke-virtual {v1}, Lj$/time/Instant;->toEpochMilli()J

    .line 501
    .line 502
    .line 503
    move-result-wide v3

    .line 504
    const-string v1, "autofill_access_point_tooltip_show_timestamp"

    .line 505
    .line 506
    invoke-virtual {v0, v1, v3, v4}, Lcgm;->h(Ljava/lang/String;J)V

    .line 507
    .line 508
    .line 509
    sget-object v0, Lngp;->a:Lpgl;

    .line 510
    .line 511
    sget-object v1, Lnqi;->b:Lnqi;

    .line 512
    .line 513
    invoke-virtual {v0, v1}, Lpgl;->h(Ljava/util/concurrent/Executor;)V

    .line 514
    .line 515
    .line 516
    iget-object p0, p0, Lnle;->a:Ljava/lang/Object;

    .line 517
    .line 518
    sget-object v0, Lngq;->a:Lngq;

    .line 519
    .line 520
    new-array v1, v2, [Ljava/lang/Object;

    .line 521
    .line 522
    invoke-interface {p0, v0, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 523
    .line 524
    .line 525
    goto :goto_3

    .line 526
    :pswitch_13
    iget-object v0, p0, Lnle;->b:Ljava/lang/Object;

    .line 527
    .line 528
    iget-object p0, p0, Lnle;->a:Ljava/lang/Object;

    .line 529
    .line 530
    check-cast p0, Lnli;

    .line 531
    .line 532
    check-cast v0, Lmsa;

    .line 533
    .line 534
    invoke-virtual {p0, v0}, Lnli;->h(Lmsa;)V

    .line 535
    .line 536
    .line 537
    :cond_8
    :goto_3
    return-void

    .line 538
    nop

    .line 539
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
