.class public final Lefj;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field private final synthetic $cid:I

.field final synthetic a:Z

.field final synthetic b:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lacif;ZI)V
    .locals 0

    .line 1
    iput p3, p0, Lefj;->$cid:I

    .line 2
    .line 3
    iput-boolean p2, p0, Lefj;->a:Z

    .line 4
    .line 5
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    iput-object p1, p0, Lefj;->b:Ljava/lang/Object;

    .line 9
    .line 10
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 11
    .line 12
    .line 13
    return-void
.end method

.method public constructor <init>(Lefk;ZI)V
    .locals 0

    .line 16
    iput p3, p0, Lefj;->$cid:I

    iput-boolean p2, p0, Lefj;->a:Z

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lefj;->b:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;ZI)V
    .locals 0

    .line 15
    iput p3, p0, Lefj;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lefj;->b:Ljava/lang/Object;

    iput-boolean p2, p0, Lefj;->a:Z

    return-void
.end method

.method public synthetic constructor <init>(Lpux;ZI)V
    .locals 0

    .line 14
    iput p3, p0, Lefj;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lefj;->b:Ljava/lang/Object;

    const/4 p1, 0x1

    iput-boolean p1, p0, Lefj;->a:Z

    return-void
.end method


# virtual methods
.method public final run()V
    .locals 15

    .line 1
    iget v0, p0, Lefj;->$cid:I

    .line 2
    .line 3
    const/16 v1, 0x8

    .line 4
    .line 5
    const/16 v2, 0x13

    .line 6
    .line 7
    const/4 v3, 0x0

    .line 8
    const/4 v4, 0x0

    .line 9
    const/4 v5, 0x1

    .line 10
    packed-switch v0, :pswitch_data_0

    .line 11
    .line 12
    .line 13
    iget-boolean v0, p0, Lefj;->a:Z

    .line 14
    .line 15
    if-eqz v0, :cond_10

    .line 16
    .line 17
    iget-object v0, p0, Lefj;->b:Ljava/lang/Object;

    .line 18
    .line 19
    check-cast v0, Lacif;

    .line 20
    .line 21
    iget-object v0, v0, Lacif;->a:Lacii;

    .line 22
    .line 23
    iput-boolean v5, v0, Lacii;->p:Z

    .line 24
    .line 25
    iget-wide v1, v0, Lacii;->l:J

    .line 26
    .line 27
    const-wide/16 v5, 0x0

    .line 28
    .line 29
    cmp-long v1, v1, v5

    .line 30
    .line 31
    if-lez v1, :cond_10

    .line 32
    .line 33
    iget-object v0, v0, Lacii;->o:Lwsi;

    .line 34
    .line 35
    invoke-virtual {v0}, Lwsi;->d()V

    .line 36
    .line 37
    .line 38
    invoke-virtual {v0}, Lwsi;->e()V

    .line 39
    .line 40
    .line 41
    goto/16 :goto_8

    .line 42
    .line 43
    :pswitch_0
    iget-boolean v0, p0, Lefj;->a:Z

    .line 44
    .line 45
    iget-object p0, p0, Lefj;->b:Ljava/lang/Object;

    .line 46
    .line 47
    check-cast p0, Ltli;

    .line 48
    .line 49
    invoke-virtual {p0, v0}, Ltli;->d(Z)V

    .line 50
    .line 51
    .line 52
    return-void

    .line 53
    :pswitch_1
    iget-object p0, p0, Lefj;->b:Ljava/lang/Object;

    .line 54
    .line 55
    check-cast p0, Lpux;

    .line 56
    .line 57
    iget-object v0, p0, Lpux;->v:Ljava/lang/Runnable;

    .line 58
    .line 59
    if-eqz v0, :cond_11

    .line 60
    .line 61
    iput-object v3, p0, Lpux;->v:Ljava/lang/Runnable;

    .line 62
    .line 63
    iget-object v0, p0, Lpux;->h:Landroid/view/View;

    .line 64
    .line 65
    if-eqz v0, :cond_11

    .line 66
    .line 67
    iget-boolean v0, p0, Lpux;->A:Z

    .line 68
    .line 69
    if-nez v0, :cond_11

    .line 70
    .line 71
    invoke-virtual {p0, v5}, Lpux;->I(Z)Lpta;

    .line 72
    .line 73
    .line 74
    move-result-object v0

    .line 75
    iput-object v0, p0, Lpux;->w:Lpta;

    .line 76
    .line 77
    iget-object p0, p0, Lpux;->w:Lpta;

    .line 78
    .line 79
    if-eqz p0, :cond_11

    .line 80
    .line 81
    invoke-virtual {p0}, Lpta;->t()V

    .line 82
    .line 83
    .line 84
    return-void

    .line 85
    :pswitch_2
    iget-object p0, p0, Lefj;->b:Ljava/lang/Object;

    .line 86
    .line 87
    check-cast p0, Lpsd;

    .line 88
    .line 89
    iget-object v0, p0, Lpsd;->v:Ljava/lang/Runnable;

    .line 90
    .line 91
    if-eqz v0, :cond_11

    .line 92
    .line 93
    iput-object v3, p0, Lpsd;->v:Ljava/lang/Runnable;

    .line 94
    .line 95
    invoke-virtual {p0}, Lpsd;->ab()Z

    .line 96
    .line 97
    .line 98
    move-result v0

    .line 99
    if-eqz v0, :cond_0

    .line 100
    .line 101
    invoke-virtual {p0, v5}, Lpsd;->G(Z)Lpry;

    .line 102
    .line 103
    .line 104
    move-result-object v0

    .line 105
    iput-object v0, p0, Lpsd;->w:Lpta;

    .line 106
    .line 107
    iget-object v0, p0, Lpsd;->w:Lpta;

    .line 108
    .line 109
    if-eqz v0, :cond_0

    .line 110
    .line 111
    invoke-virtual {v0}, Lpta;->t()V

    .line 112
    .line 113
    .line 114
    :cond_0
    sget-boolean v0, Lmqs;->a:Z

    .line 115
    .line 116
    if-nez v0, :cond_1

    .line 117
    .line 118
    iget-object v0, p0, Lpsd;->d:Lmrd;

    .line 119
    .line 120
    const v1, 0x7f140d0d

    .line 121
    .line 122
    .line 123
    invoke-interface {v0, v1}, Lmrd;->a(I)Lycb;

    .line 124
    .line 125
    .line 126
    :cond_1
    iput-boolean v4, p0, Lpsd;->r:Z

    .line 127
    .line 128
    return-void

    .line 129
    :pswitch_3
    iget-object v0, p0, Lefj;->b:Ljava/lang/Object;

    .line 130
    .line 131
    move-object v1, v0

    .line 132
    check-cast v1, Lpki;

    .line 133
    .line 134
    iput-object v3, v1, Lpki;->H:Lqpd;

    .line 135
    .line 136
    const-string v1, "GoogleInputMethodService.performUserUnlock"

    .line 137
    .line 138
    invoke-static {v1}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 139
    .line 140
    .line 141
    :try_start_0
    move-object v1, v0

    .line 142
    check-cast v1, Lpki;

    .line 143
    .line 144
    iget-boolean v1, v1, Lpki;->E:Z

    .line 145
    .line 146
    if-nez v1, :cond_3

    .line 147
    .line 148
    invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J

    .line 149
    .line 150
    .line 151
    move-result-wide v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 152
    iget-boolean p0, p0, Lefj;->a:Z

    .line 153
    .line 154
    if-nez p0, :cond_2

    .line 155
    .line 156
    :try_start_1
    move-object p0, v0

    .line 157
    check-cast p0, Lpki;

    .line 158
    .line 159
    invoke-virtual {p0, v5}, Lpki;->au(Z)V

    .line 160
    .line 161
    .line 162
    :cond_2
    check-cast v0, Lpki;

    .line 163
    .line 164
    iput-boolean v5, v0, Lpki;->C:Z

    .line 165
    .line 166
    invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J

    .line 167
    .line 168
    .line 169
    move-result-wide v3

    .line 170
    sget p0, Lqht;->a:I

    .line 171
    .line 172
    sget-object p0, Lqhw;->e:Ljava/util/concurrent/atomic/AtomicReference;

    .line 173
    .line 174
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 175
    .line 176
    .line 177
    move-result-object p0

    .line 178
    check-cast p0, Lqhw;

    .line 179
    .line 180
    sget-object v0, Lpjt;->c:Lpjt;

    .line 181
    .line 182
    sub-long/2addr v3, v1

    .line 183
    invoke-interface {p0, v0, v3, v4}, Lqhw;->p(Lqif;J)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 184
    .line 185
    .line 186
    :cond_3
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 187
    .line 188
    .line 189
    sget-object p0, Lpmd;->b:Lqpc;

    .line 190
    .line 191
    invoke-static {p0}, Lqpg;->g(Lqpc;)Z

    .line 192
    .line 193
    .line 194
    return-void

    .line 195
    :catchall_0
    move-exception v0

    .line 196
    move-object p0, v0

    .line 197
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 198
    .line 199
    .line 200
    throw p0

    .line 201
    :pswitch_4
    sget-object v0, Lpfp;->a:Lxhg;

    .line 202
    .line 203
    iget-boolean v0, p0, Lefj;->a:Z

    .line 204
    .line 205
    sget-object v1, Lpfu;->a:Lxhg;

    .line 206
    .line 207
    const-string v1, "InputConnectionUtil.setImeConsumesInput"

    .line 208
    .line 209
    invoke-static {v1}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 210
    .line 211
    .line 212
    iget-object p0, p0, Lefj;->b:Ljava/lang/Object;

    .line 213
    .line 214
    :try_start_2
    invoke-static {v0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 215
    .line 216
    .line 217
    move-result-object v1

    .line 218
    sget-object v2, Lpfu;->b:Locc;

    .line 219
    .line 220
    const-string v3, "setImeConsumesInput(%b)"

    .line 221
    .line 222
    invoke-virtual {v2, v3, v1}, Locc;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 223
    .line 224
    .line 225
    invoke-static {p0, v0}, Lht$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/inputmethod/InputConnection;Z)Z
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 226
    .line 227
    .line 228
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 229
    .line 230
    .line 231
    return-void

    .line 232
    :catchall_1
    move-exception v0

    .line 233
    move-object p0, v0

    .line 234
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 235
    .line 236
    .line 237
    throw p0

    .line 238
    :pswitch_5
    iget-boolean v0, p0, Lefj;->a:Z

    .line 239
    .line 240
    iget-object p0, p0, Lefj;->b:Ljava/lang/Object;

    .line 241
    .line 242
    check-cast p0, Lpaq;

    .line 243
    .line 244
    iget-object p0, p0, Lpaq;->a:Lpac;

    .line 245
    .line 246
    invoke-interface {p0, v0}, Lpac;->x(Z)V

    .line 247
    .line 248
    .line 249
    return-void

    .line 250
    :pswitch_6
    iget-boolean v0, p0, Lefj;->a:Z

    .line 251
    .line 252
    iget-object p0, p0, Lefj;->b:Ljava/lang/Object;

    .line 253
    .line 254
    check-cast p0, Lowd;

    .line 255
    .line 256
    invoke-virtual {p0, v0}, Lowd;->a(Z)V

    .line 257
    .line 258
    .line 259
    return-void

    .line 260
    :pswitch_7
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 261
    .line 262
    .line 263
    move-result-object v0

    .line 264
    const-class v1, Loyi;

    .line 265
    .line 266
    invoke-virtual {v0, v1}, Lqpm;->i(Ljava/lang/Class;)Z

    .line 267
    .line 268
    .line 269
    move-result v0

    .line 270
    if-eqz v0, :cond_5

    .line 271
    .line 272
    iget-boolean v0, p0, Lefj;->a:Z

    .line 273
    .line 274
    iget-object p0, p0, Lefj;->b:Ljava/lang/Object;

    .line 275
    .line 276
    new-array v1, v5, [Ljava/lang/Object;

    .line 277
    .line 278
    const-string v6, "[icon]"

    .line 279
    .line 280
    aput-object v6, v1, v4

    .line 281
    .line 282
    move-object v7, p0

    .line 283
    check-cast v7, Lkdm;

    .line 284
    .line 285
    iget-object v7, v7, Lkdm;->b:Landroid/content/Context;

    .line 286
    .line 287
    const v8, 0x7f1410be

    .line 288
    .line 289
    .line 290
    invoke-virtual {v7, v8, v1}, Landroid/content/Context;->getString(I[Ljava/lang/Object;)Ljava/lang/String;

    .line 291
    .line 292
    .line 293
    move-result-object v1

    .line 294
    const-string v8, "getString(...)"

    .line 295
    .line 296
    invoke-static {v1, v8}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 297
    .line 298
    .line 299
    if-eqz v0, :cond_4

    .line 300
    .line 301
    const v3, 0x7f1410bd

    .line 302
    .line 303
    .line 304
    invoke-virtual {v7, v3}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 305
    .line 306
    .line 307
    move-result-object v3

    .line 308
    new-instance v9, Lfep;

    .line 309
    .line 310
    invoke-direct {v9, v2}, Lfep;-><init>(I)V

    .line 311
    .line 312
    .line 313
    move-object v12, v3

    .line 314
    move-object v13, v9

    .line 315
    goto :goto_0

    .line 316
    :cond_4
    move-object v12, v3

    .line 317
    move-object v13, v12

    .line 318
    :goto_0
    const v3, 0x7f140ade

    .line 319
    .line 320
    .line 321
    invoke-virtual {v7, v3}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 322
    .line 323
    .line 324
    move-result-object v3

    .line 325
    invoke-static {v3, v8}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 326
    .line 327
    .line 328
    invoke-static {v1, v6, v3}, Lacyo;->av(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 329
    .line 330
    .line 331
    move-result-object v11

    .line 332
    const-string v10, ""

    .line 333
    .line 334
    const/4 v14, 0x0

    .line 335
    const-string v9, "super_insert_first_time_toast"

    .line 336
    .line 337
    invoke-static/range {v9 .. v14}, Lrxi;->b(Ljava/lang/String;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Landroid/view/View$OnClickListener;Landroid/view/View$OnClickListener;)Loyq;

    .line 338
    .line 339
    .line 340
    move-result-object v1

    .line 341
    invoke-virtual {v1, v5}, Loyq;->w(Z)V

    .line 342
    .line 343
    .line 344
    invoke-virtual {v1, v4}, Loyq;->l(Z)V

    .line 345
    .line 346
    .line 347
    invoke-virtual {v1, v4}, Loyq;->m(Z)V

    .line 348
    .line 349
    .line 350
    invoke-virtual {v1}, Loyq;->a()Loyz;

    .line 351
    .line 352
    .line 353
    move-result-object v3

    .line 354
    iget-object v3, v3, Loyz;->e:Loyy;

    .line 355
    .line 356
    new-instance v4, Lqqp;

    .line 357
    .line 358
    invoke-direct {v4, v3, p0, v0, v5}, Lqqp;-><init>(Ljava/lang/Object;Ljava/lang/Object;ZI)V

    .line 359
    .line 360
    .line 361
    iput-object v4, v1, Loyq;->b:Loyy;

    .line 362
    .line 363
    new-instance v0, Lqoy;

    .line 364
    .line 365
    invoke-direct {v0, v5}, Lqoy;-><init>(I)V

    .line 366
    .line 367
    .line 368
    iput-object v0, v1, Loyq;->m:Loyt;

    .line 369
    .line 370
    new-instance v0, Lkai;

    .line 371
    .line 372
    invoke-direct {v0, p0, v2}, Lkai;-><init>(Ljava/lang/Object;I)V

    .line 373
    .line 374
    .line 375
    iput-object v0, v1, Loyq;->k:Ljava/lang/Runnable;

    .line 376
    .line 377
    invoke-virtual {v1}, Loyq;->a()Loyz;

    .line 378
    .line 379
    .line 380
    move-result-object p0

    .line 381
    invoke-static {p0}, Loyi;->a(Loyz;)V

    .line 382
    .line 383
    .line 384
    return-void

    .line 385
    :cond_5
    sput-boolean v4, Lkdm;->a:Z

    .line 386
    .line 387
    return-void

    .line 388
    :pswitch_8
    iget-object v0, p0, Lefj;->b:Ljava/lang/Object;

    .line 389
    .line 390
    check-cast v0, Litq;

    .line 391
    .line 392
    iget-object v3, v0, Litq;->l:Liqf;

    .line 393
    .line 394
    invoke-virtual {v3}, Liqf;->a()Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;

    .line 395
    .line 396
    .line 397
    move-result-object v4

    .line 398
    if-eqz v4, :cond_6

    .line 399
    .line 400
    invoke-virtual {v4}, Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;->a()Litu;

    .line 401
    .line 402
    .line 403
    move-result-object v4

    .line 404
    new-instance v6, Litt;

    .line 405
    .line 406
    invoke-direct {v6, v4}, Litt;-><init>(Litu;)V

    .line 407
    .line 408
    .line 409
    iget-boolean v3, v3, Liqf;->n:Z

    .line 410
    .line 411
    invoke-virtual {v6, v3}, Litt;->b(Z)V

    .line 412
    .line 413
    .line 414
    invoke-virtual {v6}, Litt;->a()Litu;

    .line 415
    .line 416
    .line 417
    move-result-object v3

    .line 418
    goto :goto_1

    .line 419
    :cond_6
    sget-object v4, Litu;->a:Litu;

    .line 420
    .line 421
    new-instance v6, Litt;

    .line 422
    .line 423
    invoke-direct {v6, v4}, Litt;-><init>(Litu;)V

    .line 424
    .line 425
    .line 426
    iget-boolean v3, v3, Liqf;->n:Z

    .line 427
    .line 428
    invoke-virtual {v6, v3}, Litt;->b(Z)V

    .line 429
    .line 430
    .line 431
    invoke-virtual {v6}, Litt;->a()Litu;

    .line 432
    .line 433
    .line 434
    move-result-object v3

    .line 435
    :goto_1
    iget-object v7, v0, Litq;->d:Lite;

    .line 436
    .line 437
    sget-object v4, Letc;->a:Letc;

    .line 438
    .line 439
    invoke-virtual {v4}, Laaxe;->n()Laawz;

    .line 440
    .line 441
    .line 442
    move-result-object v4

    .line 443
    invoke-virtual {v4}, Laawz;->O()V

    .line 444
    .line 445
    .line 446
    iget-object v6, v4, Laawz;->b:Laaxe;

    .line 447
    .line 448
    check-cast v6, Letc;

    .line 449
    .line 450
    iget-boolean v8, v3, Litu;->f:Z

    .line 451
    .line 452
    iput-boolean v8, v6, Letc;->b:Z

    .line 453
    .line 454
    invoke-virtual {v4}, Laawz;->J()Laaxe;

    .line 455
    .line 456
    .line 457
    move-result-object v4

    .line 458
    check-cast v4, Letc;

    .line 459
    .line 460
    invoke-virtual {v7}, Lite;->a()Lesx;

    .line 461
    .line 462
    .line 463
    move-result-object v9

    .line 464
    sget-object v6, Letd;->a:Letd;

    .line 465
    .line 466
    invoke-virtual {v6}, Laaxe;->n()Laawz;

    .line 467
    .line 468
    .line 469
    move-result-object v8

    .line 470
    invoke-virtual {v8}, Laawz;->O()V

    .line 471
    .line 472
    .line 473
    iget-object v6, v8, Laawz;->b:Laaxe;

    .line 474
    .line 475
    check-cast v6, Letd;

    .line 476
    .line 477
    invoke-static {v9}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 478
    .line 479
    .line 480
    iput-object v9, v6, Letd;->c:Lesx;

    .line 481
    .line 482
    iget v10, v6, Letd;->b:I

    .line 483
    .line 484
    or-int/2addr v10, v5

    .line 485
    iput v10, v6, Letd;->b:I

    .line 486
    .line 487
    invoke-virtual {v8}, Laawz;->O()V

    .line 488
    .line 489
    .line 490
    iget-object v6, v8, Laawz;->b:Laaxe;

    .line 491
    .line 492
    check-cast v6, Letd;

    .line 493
    .line 494
    iget v10, v3, Litu;->g:I

    .line 495
    .line 496
    invoke-static {v10}, Ldtk;->l(I)I

    .line 497
    .line 498
    .line 499
    move-result v10

    .line 500
    iput v10, v6, Letd;->d:I

    .line 501
    .line 502
    iget-boolean v6, v3, Litu;->e:Z

    .line 503
    .line 504
    const/4 v12, 0x3

    .line 505
    const/4 v10, 0x4

    .line 506
    if-eq v5, v6, :cond_7

    .line 507
    .line 508
    move v6, v12

    .line 509
    goto :goto_2

    .line 510
    :cond_7
    move v6, v10

    .line 511
    :goto_2
    invoke-virtual {v8}, Laawz;->O()V

    .line 512
    .line 513
    .line 514
    iget-object v11, v8, Laawz;->b:Laaxe;

    .line 515
    .line 516
    check-cast v11, Letd;

    .line 517
    .line 518
    invoke-static {v6}, La;->ap(I)I

    .line 519
    .line 520
    .line 521
    move-result v6

    .line 522
    iput v6, v11, Letd;->j:I

    .line 523
    .line 524
    iget-object v6, v3, Litu;->c:Ljava/lang/String;

    .line 525
    .line 526
    invoke-virtual {v6}, Ljava/lang/String;->length()I

    .line 527
    .line 528
    .line 529
    move-result v11

    .line 530
    invoke-virtual {v8}, Laawz;->O()V

    .line 531
    .line 532
    .line 533
    iget-object v13, v8, Laawz;->b:Laaxe;

    .line 534
    .line 535
    check-cast v13, Letd;

    .line 536
    .line 537
    iput v11, v13, Letd;->e:I

    .line 538
    .line 539
    iget-object v11, v3, Litu;->b:Ljava/lang/String;

    .line 540
    .line 541
    invoke-static {v11}, Lite;->c(Ljava/lang/CharSequence;)Ljava/lang/String;

    .line 542
    .line 543
    .line 544
    move-result-object v11

    .line 545
    invoke-static {v11}, Lite;->b(Ljava/lang/String;)Letj;

    .line 546
    .line 547
    .line 548
    move-result-object v11

    .line 549
    invoke-virtual {v8}, Laawz;->O()V

    .line 550
    .line 551
    .line 552
    iget-object v13, v8, Laawz;->b:Laaxe;

    .line 553
    .line 554
    check-cast v13, Letd;

    .line 555
    .line 556
    invoke-static {v11}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 557
    .line 558
    .line 559
    iput-object v11, v13, Letd;->f:Letj;

    .line 560
    .line 561
    iget v11, v13, Letd;->b:I

    .line 562
    .line 563
    const/4 v14, 0x2

    .line 564
    or-int/2addr v11, v14

    .line 565
    iput v11, v13, Letd;->b:I

    .line 566
    .line 567
    iget-object v3, v3, Litu;->d:Ljava/lang/String;

    .line 568
    .line 569
    invoke-static {v3}, Lite;->b(Ljava/lang/String;)Letj;

    .line 570
    .line 571
    .line 572
    move-result-object v3

    .line 573
    invoke-virtual {v8}, Laawz;->O()V

    .line 574
    .line 575
    .line 576
    iget-object v11, v8, Laawz;->b:Laaxe;

    .line 577
    .line 578
    check-cast v11, Letd;

    .line 579
    .line 580
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 581
    .line 582
    .line 583
    iput-object v3, v11, Letd;->g:Letj;

    .line 584
    .line 585
    iget v3, v11, Letd;->b:I

    .line 586
    .line 587
    or-int/2addr v3, v10

    .line 588
    iput v3, v11, Letd;->b:I

    .line 589
    .line 590
    invoke-static {v6}, Lite;->b(Ljava/lang/String;)Letj;

    .line 591
    .line 592
    .line 593
    move-result-object v3

    .line 594
    invoke-virtual {v8}, Laawz;->O()V

    .line 595
    .line 596
    .line 597
    iget-object v10, v8, Laawz;->b:Laaxe;

    .line 598
    .line 599
    check-cast v10, Letd;

    .line 600
    .line 601
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 602
    .line 603
    .line 604
    iput-object v3, v10, Letd;->h:Letj;

    .line 605
    .line 606
    iget v3, v10, Letd;->b:I

    .line 607
    .line 608
    or-int/2addr v3, v1

    .line 609
    iput v3, v10, Letd;->b:I

    .line 610
    .line 611
    invoke-static {v6}, Lite;->c(Ljava/lang/CharSequence;)Ljava/lang/String;

    .line 612
    .line 613
    .line 614
    move-result-object v1

    .line 615
    invoke-static {v1}, Lite;->b(Ljava/lang/String;)Letj;

    .line 616
    .line 617
    .line 618
    move-result-object v1

    .line 619
    invoke-virtual {v8}, Laawz;->O()V

    .line 620
    .line 621
    .line 622
    iget-object v3, v8, Laawz;->b:Laaxe;

    .line 623
    .line 624
    check-cast v3, Letd;

    .line 625
    .line 626
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 627
    .line 628
    .line 629
    iput-object v1, v3, Letd;->i:Letj;

    .line 630
    .line 631
    iget v1, v3, Letd;->b:I

    .line 632
    .line 633
    or-int/lit8 v1, v1, 0x10

    .line 634
    .line 635
    iput v1, v3, Letd;->b:I

    .line 636
    .line 637
    iget-object v1, v7, Lite;->f:Ljava/util/concurrent/atomic/AtomicReference;

    .line 638
    .line 639
    invoke-virtual {v1}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 640
    .line 641
    .line 642
    move-result-object v1

    .line 643
    check-cast v1, Lzzx;

    .line 644
    .line 645
    if-eqz v1, :cond_8

    .line 646
    .line 647
    invoke-static {v1}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 648
    .line 649
    .line 650
    move-result-object v1

    .line 651
    goto :goto_3

    .line 652
    :cond_8
    new-instance v1, Ldef;

    .line 653
    .line 654
    invoke-direct {v1, v7, v2}, Ldef;-><init>(Ljava/lang/Object;I)V

    .line 655
    .line 656
    .line 657
    iget-object v2, v7, Lite;->c:Ljava/util/concurrent/Executor;

    .line 658
    .line 659
    invoke-static {v1, v2}, Lxku;->am(Ljava/util/concurrent/Callable;Ljava/util/concurrent/Executor;)Lycb;

    .line 660
    .line 661
    .line 662
    move-result-object v1

    .line 663
    new-instance v3, Lisx;

    .line 664
    .line 665
    invoke-direct {v3, v7, v14}, Lisx;-><init>(Ljava/lang/Object;I)V

    .line 666
    .line 667
    .line 668
    invoke-static {v1, v3, v2}, Lyab;->f(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 669
    .line 670
    .line 671
    move-result-object v1

    .line 672
    :goto_3
    iget-boolean p0, p0, Lefj;->a:Z

    .line 673
    .line 674
    invoke-static {v1}, Lybv;->v(Lycb;)Lybv;

    .line 675
    .line 676
    .line 677
    move-result-object v1

    .line 678
    new-instance v6, Lgql;

    .line 679
    .line 680
    const/4 v10, 0x7

    .line 681
    const/4 v11, 0x0

    .line 682
    invoke-direct/range {v6 .. v11}, Lgql;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[S)V

    .line 683
    .line 684
    .line 685
    iget-object v2, v7, Lite;->c:Ljava/util/concurrent/Executor;

    .line 686
    .line 687
    invoke-virtual {v1, v6, v2}, Lybv;->w(Lwqz;Ljava/util/concurrent/Executor;)Lybv;

    .line 688
    .line 689
    .line 690
    move-result-object v1

    .line 691
    new-instance v3, Lisx;

    .line 692
    .line 693
    invoke-direct {v3, v8, v12}, Lisx;-><init>(Ljava/lang/Object;I)V

    .line 694
    .line 695
    .line 696
    const-class v6, Ljava/lang/Throwable;

    .line 697
    .line 698
    invoke-virtual {v1, v6, v3, v2}, Lybv;->t(Ljava/lang/Class;Lwqz;Ljava/util/concurrent/Executor;)Lybv;

    .line 699
    .line 700
    .line 701
    move-result-object v1

    .line 702
    invoke-static {v1}, Lybv;->v(Lycb;)Lybv;

    .line 703
    .line 704
    .line 705
    move-result-object v1

    .line 706
    new-instance v2, Ltah;

    .line 707
    .line 708
    invoke-direct {v2, v0, p0, v4, v5}, Ltah;-><init>(Litq;ZLetc;I)V

    .line 709
    .line 710
    .line 711
    iget-object p0, v0, Litq;->g:Ljava/util/concurrent/Executor;

    .line 712
    .line 713
    invoke-virtual {v1, v2, p0}, Lybv;->w(Lwqz;Ljava/util/concurrent/Executor;)Lybv;

    .line 714
    .line 715
    .line 716
    move-result-object p0

    .line 717
    const-string v0, "Starting oration."

    .line 718
    .line 719
    invoke-static {v0, p0}, Lirp;->a(Ljava/lang/String;Lycb;)V

    .line 720
    .line 721
    .line 722
    return-void

    .line 723
    :pswitch_9
    iget-boolean v0, p0, Lefj;->a:Z

    .line 724
    .line 725
    if-eqz v0, :cond_11

    .line 726
    .line 727
    iget-object p0, p0, Lefj;->b:Ljava/lang/Object;

    .line 728
    .line 729
    check-cast p0, Lhtz;

    .line 730
    .line 731
    iget-object p0, p0, Lhtz;->a:Lqzm;

    .line 732
    .line 733
    const-string v0, "on_device_proofread_access_point_tooltip_shown"

    .line 734
    .line 735
    invoke-virtual {p0, v0, v5}, Lcgm;->f(Ljava/lang/String;Z)V

    .line 736
    .line 737
    .line 738
    return-void

    .line 739
    :pswitch_a
    iget-object v0, p0, Lefj;->b:Ljava/lang/Object;

    .line 740
    .line 741
    check-cast v0, Lhru;

    .line 742
    .line 743
    iget-object v2, v0, Lhru;->d:Lhsa;

    .line 744
    .line 745
    iget-object v3, v2, Lhsa;->b:Lhwf;

    .line 746
    .line 747
    if-eqz v3, :cond_11

    .line 748
    .line 749
    invoke-virtual {v2}, Lhsa;->b()Lovu;

    .line 750
    .line 751
    .line 752
    move-result-object v3

    .line 753
    iget-object v6, v0, Lhru;->b:Lovu;

    .line 754
    .line 755
    if-ne v3, v6, :cond_11

    .line 756
    .line 757
    iget-object v2, v2, Lhsa;->d:Lhrf;

    .line 758
    .line 759
    if-eqz v2, :cond_11

    .line 760
    .line 761
    iget-object v0, v0, Lhru;->a:Ljava/lang/StringBuilder;

    .line 762
    .line 763
    iget-object v3, v2, Lhrf;->f:Ljava/util/List;

    .line 764
    .line 765
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 766
    .line 767
    .line 768
    move-result-object v0

    .line 769
    iget-object v6, v2, Lhrf;->p:Lhre;

    .line 770
    .line 771
    invoke-interface {v3}, Ljava/util/List;->size()I

    .line 772
    .line 773
    .line 774
    move-result v3

    .line 775
    if-ne v3, v5, :cond_11

    .line 776
    .line 777
    if-eqz v6, :cond_11

    .line 778
    .line 779
    iget-boolean p0, p0, Lefj;->a:Z

    .line 780
    .line 781
    if-eqz p0, :cond_a

    .line 782
    .line 783
    iget p0, v6, Lhre;->A:I

    .line 784
    .line 785
    iget-object v3, v6, Lhre;->u:Lhxx;

    .line 786
    .line 787
    invoke-interface {v3, p0}, Lhxx;->v(I)V

    .line 788
    .line 789
    .line 790
    iget-boolean p0, v6, Lhre;->D:Z

    .line 791
    .line 792
    if-eqz p0, :cond_9

    .line 793
    .line 794
    new-instance p0, Lhnr;

    .line 795
    .line 796
    const/16 v7, 0x12

    .line 797
    .line 798
    invoke-direct {p0, v2, v7}, Lhnr;-><init>(Ljava/lang/Object;I)V

    .line 799
    .line 800
    .line 801
    invoke-interface {v3, p0}, Lhxx;->s(Ljava/lang/Runnable;)V

    .line 802
    .line 803
    .line 804
    :cond_9
    invoke-interface {v3, v0}, Lhxx;->n(Ljava/lang/CharSequence;)V

    .line 805
    .line 806
    .line 807
    invoke-virtual {v6, v1}, Lhre;->L(I)V

    .line 808
    .line 809
    .line 810
    iget-object p0, v6, Lhre;->F:Lhsl;

    .line 811
    .line 812
    iget-object p0, p0, Lhsl;->a:Landroid/view/View;

    .line 813
    .line 814
    invoke-virtual {p0, v1}, Landroid/view/View;->setVisibility(I)V

    .line 815
    .line 816
    .line 817
    iget-object p0, v6, Lhre;->s:Landroid/view/View;

    .line 818
    .line 819
    invoke-virtual {p0, v4}, Landroid/view/View;->setVisibility(I)V

    .line 820
    .line 821
    .line 822
    iget-object p0, v2, Lhrf;->d:Landroid/content/Context;

    .line 823
    .line 824
    invoke-virtual {p0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 825
    .line 826
    .line 827
    move-result-object p0

    .line 828
    const v1, 0x7f070a3a

    .line 829
    .line 830
    .line 831
    invoke-virtual {p0, v1}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 832
    .line 833
    .line 834
    move-result p0

    .line 835
    invoke-virtual {v6, p0}, Lhre;->J(I)V

    .line 836
    .line 837
    .line 838
    :cond_a
    iget-object p0, v6, Lhre;->t:Lcom/google/android/apps/inputmethod/libs/jarvis/miscs/ColorfulScrollbarScrollView;

    .line 839
    .line 840
    invoke-virtual {p0}, Landroidx/core/widget/NestedScrollView;->getScrollY()I

    .line 841
    .line 842
    .line 843
    move-result v1

    .line 844
    invoke-virtual {p0}, Landroidx/core/widget/NestedScrollView;->getViewTreeObserver()Landroid/view/ViewTreeObserver;

    .line 845
    .line 846
    .line 847
    move-result-object v3

    .line 848
    new-instance v4, Lhrh;

    .line 849
    .line 850
    invoke-direct {v4, v2, p0, v1, v5}, Lhrh;-><init>(Lhrf;Landroidx/core/widget/NestedScrollView;II)V

    .line 851
    .line 852
    .line 853
    invoke-virtual {v3, v4}, Landroid/view/ViewTreeObserver;->addOnPreDrawListener(Landroid/view/ViewTreeObserver$OnPreDrawListener;)V

    .line 854
    .line 855
    .line 856
    iget-object p0, v6, Lhre;->u:Lhxx;

    .line 857
    .line 858
    invoke-interface {p0, v0}, Lhxx;->n(Ljava/lang/CharSequence;)V

    .line 859
    .line 860
    .line 861
    return-void

    .line 862
    :pswitch_b
    iget-boolean v0, p0, Lefj;->a:Z

    .line 863
    .line 864
    iget-object p0, p0, Lefj;->b:Ljava/lang/Object;

    .line 865
    .line 866
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/chinese/ime/hmm/AbstractHmmChineseDecodeProcessor;

    .line 867
    .line 868
    invoke-virtual {p0, v0}, Lcom/google/android/apps/inputmethod/libs/chinese/ime/hmm/AbstractHmmChineseDecodeProcessor;->O(Z)V

    .line 869
    .line 870
    .line 871
    return-void

    .line 872
    :pswitch_c
    iget-object v0, p0, Lefj;->b:Ljava/lang/Object;

    .line 873
    .line 874
    move-object v1, v0

    .line 875
    check-cast v1, Lflt;

    .line 876
    .line 877
    iget-object v2, v1, Lflt;->e:Ljava/util/concurrent/atomic/AtomicReference;

    .line 878
    .line 879
    invoke-virtual {v2}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 880
    .line 881
    .line 882
    move-result-object v2

    .line 883
    sget-object v3, Lfmg;->a:Lfmg;

    .line 884
    .line 885
    if-eq v2, v3, :cond_11

    .line 886
    .line 887
    iget-boolean p0, p0, Lefj;->a:Z

    .line 888
    .line 889
    iget-object v2, v1, Lflt;->m:Loki;

    .line 890
    .line 891
    invoke-virtual {v2}, Loki;->j()Landroid/content/Context;

    .line 892
    .line 893
    .line 894
    move-result-object v2

    .line 895
    if-eqz p0, :cond_b

    .line 896
    .line 897
    const v3, 0x7f14057e

    .line 898
    .line 899
    .line 900
    goto :goto_4

    .line 901
    :cond_b
    const v3, 0x7f140580

    .line 902
    .line 903
    .line 904
    :goto_4
    invoke-virtual {v2, v3}, Landroid/content/Context;->getText(I)Ljava/lang/CharSequence;

    .line 905
    .line 906
    .line 907
    move-result-object v2

    .line 908
    iget-object v3, v1, Lflt;->d:Lfmf;

    .line 909
    .line 910
    if-eqz p0, :cond_c

    .line 911
    .line 912
    iget-object v0, v1, Lflt;->i:Ljava/util/function/Consumer;

    .line 913
    .line 914
    goto :goto_5

    .line 915
    :cond_c
    new-instance v1, Lfbg;

    .line 916
    .line 917
    const/16 v6, 0xd

    .line 918
    .line 919
    invoke-direct {v1, v0, v6}, Lfbg;-><init>(Ljava/lang/Object;I)V

    .line 920
    .line 921
    .line 922
    move-object v0, v1

    .line 923
    :goto_5
    instance-of v1, v2, Landroid/text/Spanned;

    .line 924
    .line 925
    if-eqz v1, :cond_f

    .line 926
    .line 927
    move-object v1, v2

    .line 928
    check-cast v1, Landroid/text/Spanned;

    .line 929
    .line 930
    invoke-interface {v1}, Landroid/text/Spanned;->length()I

    .line 931
    .line 932
    .line 933
    move-result v6

    .line 934
    const-class v7, Landroid/text/Annotation;

    .line 935
    .line 936
    invoke-interface {v1, v4, v6, v7}, Landroid/text/Spanned;->getSpans(IILjava/lang/Class;)[Ljava/lang/Object;

    .line 937
    .line 938
    .line 939
    move-result-object v6

    .line 940
    check-cast v6, [Landroid/text/Annotation;

    .line 941
    .line 942
    array-length v7, v6

    .line 943
    if-eqz v7, :cond_f

    .line 944
    .line 945
    new-instance v2, Landroid/text/SpannableStringBuilder;

    .line 946
    .line 947
    invoke-direct {v2, v1}, Landroid/text/SpannableStringBuilder;-><init>(Ljava/lang/CharSequence;)V

    .line 948
    .line 949
    .line 950
    :goto_6
    if-ge v4, v7, :cond_f

    .line 951
    .line 952
    aget-object v8, v6, v4

    .line 953
    .line 954
    invoke-virtual {v8}, Landroid/text/Annotation;->getKey()Ljava/lang/String;

    .line 955
    .line 956
    .line 957
    move-result-object v9

    .line 958
    const-string v10, "id"

    .line 959
    .line 960
    invoke-static {v9, v10}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 961
    .line 962
    .line 963
    move-result v9

    .line 964
    if-eqz v9, :cond_e

    .line 965
    .line 966
    if-eq v5, p0, :cond_d

    .line 967
    .line 968
    const-string v9, "offline_info"

    .line 969
    .line 970
    goto :goto_7

    .line 971
    :cond_d
    const-string v9, "quota_info"

    .line 972
    .line 973
    :goto_7
    invoke-virtual {v8}, Landroid/text/Annotation;->getValue()Ljava/lang/String;

    .line 974
    .line 975
    .line 976
    move-result-object v10

    .line 977
    invoke-static {v10, v9}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 978
    .line 979
    .line 980
    move-result v9

    .line 981
    if-eqz v9, :cond_e

    .line 982
    .line 983
    invoke-interface {v1, v8}, Landroid/text/Spanned;->getSpanStart(Ljava/lang/Object;)I

    .line 984
    .line 985
    .line 986
    move-result v9

    .line 987
    invoke-interface {v1, v8}, Landroid/text/Spanned;->getSpanEnd(Ljava/lang/Object;)I

    .line 988
    .line 989
    .line 990
    move-result v8

    .line 991
    new-instance v10, Lflo;

    .line 992
    .line 993
    invoke-direct {v10, v0}, Lflo;-><init>(Ljava/util/function/Consumer;)V

    .line 994
    .line 995
    .line 996
    const/16 v11, 0x21

    .line 997
    .line 998
    invoke-virtual {v2, v10, v9, v8, v11}, Landroid/text/SpannableStringBuilder;->setSpan(Ljava/lang/Object;III)V

    .line 999
    .line 1000
    .line 1001
    :cond_e
    add-int/lit8 v4, v4, 0x1

    .line 1002
    .line 1003
    goto :goto_6

    .line 1004
    :cond_f
    invoke-virtual {v3, v2, v5}, Lfmf;->d(Ljava/lang/CharSequence;Z)V

    .line 1005
    .line 1006
    .line 1007
    goto :goto_9

    .line 1008
    :pswitch_d
    iget-object v0, p0, Lefj;->b:Ljava/lang/Object;

    .line 1009
    .line 1010
    check-cast v0, Lfgp;

    .line 1011
    .line 1012
    iget-boolean v1, v0, Lfgp;->T:Z

    .line 1013
    .line 1014
    if-nez v1, :cond_11

    .line 1015
    .line 1016
    iget-boolean p0, p0, Lefj;->a:Z

    .line 1017
    .line 1018
    invoke-virtual {v0, p0, v5}, Lfgp;->r(ZZ)V

    .line 1019
    .line 1020
    .line 1021
    goto :goto_9

    .line 1022
    :pswitch_e
    iget-boolean v0, p0, Lefj;->a:Z

    .line 1023
    .line 1024
    iget-object p0, p0, Lefj;->b:Ljava/lang/Object;

    .line 1025
    .line 1026
    invoke-static {v0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 1027
    .line 1028
    .line 1029
    move-result-object v0

    .line 1030
    invoke-interface {p0, v0}, Lbmr;->accept(Ljava/lang/Object;)V

    .line 1031
    .line 1032
    .line 1033
    goto :goto_9

    .line 1034
    :pswitch_f
    invoke-static {}, Lehk;->f()V

    .line 1035
    .line 1036
    .line 1037
    iget-boolean v0, p0, Lefj;->a:Z

    .line 1038
    .line 1039
    iget-object p0, p0, Lefj;->b:Ljava/lang/Object;

    .line 1040
    .line 1041
    check-cast p0, Lefk;

    .line 1042
    .line 1043
    iget-object p0, p0, Lefk;->a:Lzxq;

    .line 1044
    .line 1045
    iget-boolean v1, p0, Lzxq;->b:Z

    .line 1046
    .line 1047
    iput-boolean v0, p0, Lzxq;->b:Z

    .line 1048
    .line 1049
    if-eq v1, v0, :cond_11

    .line 1050
    .line 1051
    iget-object p0, p0, Lzxq;->d:Ljava/lang/Object;

    .line 1052
    .line 1053
    invoke-interface {p0, v0}, Leeq;->a(Z)V

    .line 1054
    .line 1055
    .line 1056
    goto :goto_9

    .line 1057
    :cond_10
    :goto_8
    iget-object p0, p0, Lefj;->b:Ljava/lang/Object;

    .line 1058
    .line 1059
    check-cast p0, Lacif;

    .line 1060
    .line 1061
    iget-object p0, p0, Lacif;->a:Lacii;

    .line 1062
    .line 1063
    iput-boolean v4, p0, Lacii;->q:Z

    .line 1064
    .line 1065
    :cond_11
    :goto_9
    return-void

    .line 1066
    nop

    .line 1067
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
