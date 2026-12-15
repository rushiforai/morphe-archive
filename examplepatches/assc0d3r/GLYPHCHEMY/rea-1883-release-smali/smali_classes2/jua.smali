.class public final synthetic Ljua;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/function/BiConsumer;


# instance fields
.field public final synthetic a:Ljuf;


# direct methods
.method public synthetic constructor <init>(Ljuf;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ljua;->a:Ljuf;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final accept(Ljava/lang/Object;Ljava/lang/Object;)V
    .locals 8

    .line 1
    check-cast p1, Ljsw;

    .line 2
    .line 3
    check-cast p2, Ljava/lang/Boolean;

    .line 4
    .line 5
    invoke-virtual {p2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 6
    .line 7
    .line 8
    move-result p2

    .line 9
    iget-object p0, p0, Ljua;->a:Ljuf;

    .line 10
    .line 11
    const/4 v0, 0x1

    .line 12
    iput-boolean v0, p0, Ljuf;->D:Z

    .line 13
    .line 14
    invoke-virtual {p1}, Ljsw;->e()Lhbk;

    .line 15
    .line 16
    .line 17
    move-result-object v1

    .line 18
    invoke-virtual {p1}, Ljsw;->b()Ljsv;

    .line 19
    .line 20
    .line 21
    move-result-object p1

    .line 22
    invoke-virtual {p1}, Ljsv;->ordinal()I

    .line 23
    .line 24
    .line 25
    move-result p1

    .line 26
    const/4 v2, 0x0

    .line 27
    const/4 v3, 0x2

    .line 28
    if-eqz p1, :cond_4

    .line 29
    .line 30
    if-eq p1, v0, :cond_1

    .line 31
    .line 32
    if-ne p1, v3, :cond_a

    .line 33
    .line 34
    iget-object p1, p0, Ljuf;->G:Ldis;

    .line 35
    .line 36
    invoke-virtual {p1, v1, p2}, Ldis;->m(Lhbk;Z)V

    .line 37
    .line 38
    .line 39
    iget-object v4, p0, Ljuf;->p:Lhbm;

    .line 40
    .line 41
    invoke-virtual {v4, p1}, Lhbm;->t(Ldis;)Lhbm;

    .line 42
    .line 43
    .line 44
    move-result-object p1

    .line 45
    iput-object p1, p0, Ljuf;->p:Lhbm;

    .line 46
    .line 47
    iget p1, p0, Ljuf;->r:I

    .line 48
    .line 49
    invoke-virtual {p0, p1}, Ljuf;->t(I)V

    .line 50
    .line 51
    .line 52
    iput-boolean v0, p0, Ljuf;->x:Z

    .line 53
    .line 54
    iget-object p0, p0, Ljuf;->j:Lqhw;

    .line 55
    .line 56
    sget-object p1, Lgyn;->i:Lgyn;

    .line 57
    .line 58
    sget-object v4, Lxqp;->a:Lxqp;

    .line 59
    .line 60
    invoke-virtual {v4}, Laaxe;->n()Laawz;

    .line 61
    .line 62
    .line 63
    move-result-object v4

    .line 64
    invoke-virtual {v4}, Laawz;->O()V

    .line 65
    .line 66
    .line 67
    iget-object v5, v4, Laawz;->b:Laaxe;

    .line 68
    .line 69
    check-cast v5, Lxqp;

    .line 70
    .line 71
    const/4 v6, 0x3

    .line 72
    iput v6, v5, Lxqp;->c:I

    .line 73
    .line 74
    iget v7, v5, Lxqp;->b:I

    .line 75
    .line 76
    or-int/2addr v7, v0

    .line 77
    iput v7, v5, Lxqp;->b:I

    .line 78
    .line 79
    sget-object v5, Lxqo;->f:Lxqo;

    .line 80
    .line 81
    invoke-virtual {v4}, Laawz;->O()V

    .line 82
    .line 83
    .line 84
    iget-object v7, v4, Laawz;->b:Laaxe;

    .line 85
    .line 86
    check-cast v7, Lxqp;

    .line 87
    .line 88
    iget v5, v5, Lxqo;->w:I

    .line 89
    .line 90
    iput v5, v7, Lxqp;->d:I

    .line 91
    .line 92
    iget v5, v7, Lxqp;->b:I

    .line 93
    .line 94
    or-int/2addr v5, v3

    .line 95
    iput v5, v7, Lxqp;->b:I

    .line 96
    .line 97
    sget-object v5, Lxqt;->a:Lxqt;

    .line 98
    .line 99
    invoke-virtual {v5}, Laaxe;->n()Laawz;

    .line 100
    .line 101
    .line 102
    move-result-object v5

    .line 103
    if-ne v0, p2, :cond_0

    .line 104
    .line 105
    move v6, v3

    .line 106
    :cond_0
    invoke-virtual {v5}, Laawz;->O()V

    .line 107
    .line 108
    .line 109
    iget-object p2, v5, Laawz;->b:Laaxe;

    .line 110
    .line 111
    check-cast p2, Lxqt;

    .line 112
    .line 113
    add-int/lit8 v6, v6, -0x1

    .line 114
    .line 115
    iput v6, p2, Lxqt;->d:I

    .line 116
    .line 117
    iget v6, p2, Lxqt;->b:I

    .line 118
    .line 119
    or-int/2addr v6, v3

    .line 120
    iput v6, p2, Lxqt;->b:I

    .line 121
    .line 122
    iget-object p2, v1, Lhbk;->b:Ljava/lang/String;

    .line 123
    .line 124
    invoke-virtual {v5}, Laawz;->O()V

    .line 125
    .line 126
    .line 127
    iget-object v1, v5, Laawz;->b:Laaxe;

    .line 128
    .line 129
    check-cast v1, Lxqt;

    .line 130
    .line 131
    invoke-static {p2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 132
    .line 133
    .line 134
    iget v3, v1, Lxqt;->b:I

    .line 135
    .line 136
    or-int/2addr v3, v0

    .line 137
    iput v3, v1, Lxqt;->b:I

    .line 138
    .line 139
    iput-object p2, v1, Lxqt;->c:Ljava/lang/String;

    .line 140
    .line 141
    invoke-virtual {v5}, Laawz;->J()Laaxe;

    .line 142
    .line 143
    .line 144
    move-result-object p2

    .line 145
    check-cast p2, Lxqt;

    .line 146
    .line 147
    invoke-virtual {v4}, Laawz;->O()V

    .line 148
    .line 149
    .line 150
    iget-object v1, v4, Laawz;->b:Laaxe;

    .line 151
    .line 152
    check-cast v1, Lxqp;

    .line 153
    .line 154
    invoke-static {p2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 155
    .line 156
    .line 157
    iput-object p2, v1, Lxqp;->k:Lxqt;

    .line 158
    .line 159
    iget p2, v1, Lxqp;->b:I

    .line 160
    .line 161
    or-int/lit16 p2, p2, 0x200

    .line 162
    .line 163
    iput p2, v1, Lxqp;->b:I

    .line 164
    .line 165
    invoke-virtual {v4}, Laawz;->J()Laaxe;

    .line 166
    .line 167
    .line 168
    move-result-object p2

    .line 169
    new-array v0, v0, [Ljava/lang/Object;

    .line 170
    .line 171
    aput-object p2, v0, v2

    .line 172
    .line 173
    invoke-interface {p0, p1, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 174
    .line 175
    .line 176
    return-void

    .line 177
    :cond_1
    if-eqz p2, :cond_2

    .line 178
    .line 179
    iget-object p1, p0, Ljuf;->b:Landroid/content/Context;

    .line 180
    .line 181
    const p2, 0x7f1403c2

    .line 182
    .line 183
    .line 184
    invoke-virtual {p1, p2}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 185
    .line 186
    .line 187
    move-result-object p1

    .line 188
    move p2, v0

    .line 189
    goto :goto_0

    .line 190
    :cond_2
    iget-object p1, p0, Ljuf;->b:Landroid/content/Context;

    .line 191
    .line 192
    const p2, 0x7f1403c4

    .line 193
    .line 194
    .line 195
    invoke-virtual {p1, p2}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 196
    .line 197
    .line 198
    move-result-object p1

    .line 199
    move p2, v2

    .line 200
    :goto_0
    invoke-static {}, Loyz;->a()Loyq;

    .line 201
    .line 202
    .line 203
    move-result-object v4

    .line 204
    sget-object v5, Loyw;->a:Loyw;

    .line 205
    .line 206
    iput-object v5, v4, Loyq;->a:Loyw;

    .line 207
    .line 208
    new-instance v5, Ljsi;

    .line 209
    .line 210
    invoke-direct {v5, p0, p1, v3}, Ljsi;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 211
    .line 212
    .line 213
    iput-object v5, v4, Loyq;->c:Loyy;

    .line 214
    .line 215
    const-string v5, "FEATURE_PACK_ACTION_TOOLTIP_ID"

    .line 216
    .line 217
    invoke-virtual {v4, v5}, Loyq;->s(Ljava/lang/String;)V

    .line 218
    .line 219
    .line 220
    iget-object v5, p0, Ljuf;->d:Landroid/view/View;

    .line 221
    .line 222
    iput-object v5, v4, Loyq;->d:Landroid/view/View;

    .line 223
    .line 224
    const v5, 0x7f0e0122

    .line 225
    .line 226
    .line 227
    invoke-virtual {v4, v5}, Loyq;->A(I)V

    .line 228
    .line 229
    .line 230
    invoke-virtual {v4, p1}, Loyq;->h(Ljava/lang/CharSequence;)V

    .line 231
    .line 232
    .line 233
    new-instance p1, Ljsj;

    .line 234
    .line 235
    invoke-direct {p1, p0, v3}, Ljsj;-><init>(Ljava/lang/Object;I)V

    .line 236
    .line 237
    .line 238
    iput-object p1, v4, Loyq;->e:Loyv;

    .line 239
    .line 240
    sget-object p1, Loyx;->b:Loyx;

    .line 241
    .line 242
    iput-object p1, v4, Loyq;->h:Loyx;

    .line 243
    .line 244
    sget-object p1, Lj$/time/Duration;->ZERO:Lj$/time/Duration;

    .line 245
    .line 246
    invoke-virtual {v4, p1}, Loyq;->v(Lj$/time/Duration;)V

    .line 247
    .line 248
    .line 249
    const-wide/16 v5, 0xdac

    .line 250
    .line 251
    invoke-static {v5, v6}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 252
    .line 253
    .line 254
    move-result-object p1

    .line 255
    invoke-virtual {v4, p1}, Loyq;->p(Lj$/time/Duration;)V

    .line 256
    .line 257
    .line 258
    invoke-virtual {v4}, Loyq;->a()Loyz;

    .line 259
    .line 260
    .line 261
    move-result-object p1

    .line 262
    invoke-static {p1}, Loyi;->a(Loyz;)V

    .line 263
    .line 264
    .line 265
    invoke-virtual {p0, v1, p2}, Ljuf;->k(Lhbk;Z)V

    .line 266
    .line 267
    .line 268
    iget-object p0, p0, Ljuf;->j:Lqhw;

    .line 269
    .line 270
    sget-object p1, Lgyq;->a:Lgyq;

    .line 271
    .line 272
    if-eqz p2, :cond_3

    .line 273
    .line 274
    sget-object p2, Lgys;->a:Lgys;

    .line 275
    .line 276
    goto :goto_1

    .line 277
    :cond_3
    sget-object p2, Lgys;->c:Lgys;

    .line 278
    .line 279
    :goto_1
    new-array v0, v0, [Ljava/lang/Object;

    .line 280
    .line 281
    aput-object p2, v0, v2

    .line 282
    .line 283
    invoke-interface {p0, p1, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 284
    .line 285
    .line 286
    return-void

    .line 287
    :cond_4
    iget-object p1, p0, Ljuf;->p:Lhbm;

    .line 288
    .line 289
    iget-object p1, p1, Lhbm;->e:Lwrk;

    .line 290
    .line 291
    invoke-virtual {p1}, Lwrk;->f()Z

    .line 292
    .line 293
    .line 294
    move-result p1

    .line 295
    if-eqz p1, :cond_5

    .line 296
    .line 297
    iget-object p1, v1, Lhbk;->b:Ljava/lang/String;

    .line 298
    .line 299
    iget-object p2, p0, Ljuf;->p:Lhbm;

    .line 300
    .line 301
    iget-object p2, p2, Lhbm;->e:Lwrk;

    .line 302
    .line 303
    invoke-virtual {p2}, Lwrk;->b()Ljava/lang/Object;

    .line 304
    .line 305
    .line 306
    move-result-object p2

    .line 307
    invoke-virtual {p1, p2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 308
    .line 309
    .line 310
    move-result p1

    .line 311
    if-eqz p1, :cond_5

    .line 312
    .line 313
    iget-object p1, p0, Ljuf;->j:Lqhw;

    .line 314
    .line 315
    sget-object p2, Lgyq;->a:Lgyq;

    .line 316
    .line 317
    new-array v4, v0, [Ljava/lang/Object;

    .line 318
    .line 319
    sget-object v5, Lgys;->d:Lgys;

    .line 320
    .line 321
    aput-object v5, v4, v2

    .line 322
    .line 323
    invoke-interface {p1, p2, v4}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 324
    .line 325
    .line 326
    :cond_5
    iget-object p1, p0, Ljuf;->G:Ldis;

    .line 327
    .line 328
    invoke-virtual {p1, v1, v2}, Ldis;->m(Lhbk;Z)V

    .line 329
    .line 330
    .line 331
    iget-object p2, p0, Ljuf;->p:Lhbm;

    .line 332
    .line 333
    iget-object v4, p2, Lhbm;->b:Lwyx;

    .line 334
    .line 335
    iget-object p2, p2, Lhbm;->e:Lwrk;

    .line 336
    .line 337
    invoke-virtual {p2}, Lwrk;->f()Z

    .line 338
    .line 339
    .line 340
    move-result p2

    .line 341
    if-eqz p2, :cond_6

    .line 342
    .line 343
    iget-object p2, v1, Lhbk;->b:Ljava/lang/String;

    .line 344
    .line 345
    iget-object v1, p0, Ljuf;->p:Lhbm;

    .line 346
    .line 347
    iget-object v1, v1, Lhbm;->e:Lwrk;

    .line 348
    .line 349
    invoke-virtual {v1}, Lwrk;->b()Ljava/lang/Object;

    .line 350
    .line 351
    .line 352
    move-result-object v1

    .line 353
    invoke-virtual {p2, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 354
    .line 355
    .line 356
    move-result v1

    .line 357
    if-eqz v1, :cond_6

    .line 358
    .line 359
    iget-object v1, p0, Ljuf;->l:Ljrt;

    .line 360
    .line 361
    invoke-virtual {v1, p2}, Ljrt;->c(Ljava/lang/String;)V

    .line 362
    .line 363
    .line 364
    :cond_6
    iget-object p2, p0, Ljuf;->p:Lhbm;

    .line 365
    .line 366
    new-instance v1, Lhbl;

    .line 367
    .line 368
    invoke-direct {v1, p2}, Lhbl;-><init>(Lhbm;)V

    .line 369
    .line 370
    .line 371
    invoke-virtual {v1, v4, p1}, Lhbl;->i(Ljava/util/List;Ldis;)V

    .line 372
    .line 373
    .line 374
    invoke-virtual {v1}, Lhbl;->a()Lhbm;

    .line 375
    .line 376
    .line 377
    move-result-object p1

    .line 378
    iput-object p1, p0, Ljuf;->p:Lhbm;

    .line 379
    .line 380
    iget-object p1, p0, Ljuf;->n:Ljue;

    .line 381
    .line 382
    sget-object p2, Ljue;->d:Ljue;

    .line 383
    .line 384
    if-ne p1, p2, :cond_b

    .line 385
    .line 386
    iget-object p1, p0, Ljuf;->y:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 387
    .line 388
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;->a()Lreh;

    .line 389
    .line 390
    .line 391
    move-result-object p2

    .line 392
    invoke-virtual {p0}, Ljuf;->g()I

    .line 393
    .line 394
    .line 395
    move-result v1

    .line 396
    invoke-virtual {p0}, Ljuf;->e()I

    .line 397
    .line 398
    .line 399
    move-result v4

    .line 400
    if-gt v4, v3, :cond_8

    .line 401
    .line 402
    sget-object p1, Ljue;->e:Ljue;

    .line 403
    .line 404
    invoke-virtual {p0, p1}, Ljuf;->p(Ljue;)V

    .line 405
    .line 406
    .line 407
    if-eqz p2, :cond_7

    .line 408
    .line 409
    sget-object p1, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 410
    .line 411
    invoke-virtual {p2, v2, p1}, Lreh;->M(ILjava/lang/Object;)V

    .line 412
    .line 413
    .line 414
    iput v2, p0, Ljuf;->r:I

    .line 415
    .line 416
    :cond_7
    iget-object p1, p0, Ljuf;->c:Lcom/google/android/apps/inputmethod/libs/search/widget/CategoryViewPager;

    .line 417
    .line 418
    invoke-virtual {p1, v2, v0, v3}, Lcom/google/android/apps/inputmethod/libs/search/widget/CategoryViewPager;->z(IZI)V

    .line 419
    .line 420
    .line 421
    invoke-virtual {p0, v2}, Ljuf;->h(I)Ljrz;

    .line 422
    .line 423
    .line 424
    move-result-object p1

    .line 425
    if-eqz p1, :cond_a

    .line 426
    .line 427
    invoke-virtual {p0, p1, v2, v3}, Ljuf;->u(Ljrz;II)V

    .line 428
    .line 429
    .line 430
    goto :goto_2

    .line 431
    :cond_8
    if-eqz p2, :cond_9

    .line 432
    .line 433
    sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 434
    .line 435
    invoke-virtual {p2, v1, v0}, Lreh;->M(ILjava/lang/Object;)V

    .line 436
    .line 437
    .line 438
    :cond_9
    invoke-virtual {p1, v1}, Landroid/support/v7/widget/RecyclerView;->ak(I)V

    .line 439
    .line 440
    .line 441
    iget-object p1, p0, Ljuf;->e:Ljwy;

    .line 442
    .line 443
    invoke-virtual {p1}, Lcqb;->k()V

    .line 444
    .line 445
    .line 446
    iget-object p1, p0, Ljuf;->c:Lcom/google/android/apps/inputmethod/libs/search/widget/CategoryViewPager;

    .line 447
    .line 448
    invoke-virtual {p1, v1, v2, v3}, Lcom/google/android/apps/inputmethod/libs/search/widget/CategoryViewPager;->z(IZI)V

    .line 449
    .line 450
    .line 451
    invoke-virtual {p0, v1}, Ljuf;->h(I)Ljrz;

    .line 452
    .line 453
    .line 454
    move-result-object p1

    .line 455
    if-eqz p1, :cond_a

    .line 456
    .line 457
    invoke-virtual {p0, p1, v1, v3}, Ljuf;->u(Ljrz;II)V

    .line 458
    .line 459
    .line 460
    :cond_a
    :goto_2
    return-void

    .line 461
    :cond_b
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 462
    .line 463
    const-string p1, "remove pack clicked from outside my packs"

    .line 464
    .line 465
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 466
    .line 467
    .line 468
    throw p0
.end method

.method public final synthetic andThen(Ljava/util/function/BiConsumer;)Ljava/util/function/BiConsumer;
    .locals 0

    .line 1
    invoke-static {p0, p1}, Lj$/util/function/BiConsumer$-CC;->$default$andThen(Ljava/util/function/BiConsumer;Ljava/util/function/BiConsumer;)Ljava/util/function/BiConsumer;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method
