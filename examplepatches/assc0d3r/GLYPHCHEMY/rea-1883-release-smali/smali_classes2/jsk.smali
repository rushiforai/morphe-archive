.class public final synthetic Ljsk;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/function/Consumer;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ldtk;

.field public final synthetic c:Ljava/lang/Object;

.field public final synthetic d:Ljava/lang/Object;

.field public final synthetic e:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljau;Lnst;Lnsu;Landroid/view/inputmethod/EditorInfo;Lnyp;I)V
    .locals 0

    .line 1
    iput p6, p0, Ljsk;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Ljsk;->a:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Ljsk;->b:Ldtk;

    .line 9
    .line 10
    iput-object p3, p0, Ljsk;->d:Ljava/lang/Object;

    .line 11
    .line 12
    iput-object p4, p0, Ljsk;->c:Ljava/lang/Object;

    .line 13
    .line 14
    iput-object p5, p0, Ljsk;->e:Ljava/lang/Object;

    .line 15
    .line 16
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Lozf;Ldtk;Ljava/lang/String;Lojw;I)V
    .locals 0

    .line 17
    iput p6, p0, Ljsk;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Ljsk;->a:Ljava/lang/Object;

    iput-object p2, p0, Ljsk;->b:Ldtk;

    iput-object p3, p0, Ljsk;->c:Ljava/lang/Object;

    iput-object p4, p0, Ljsk;->d:Ljava/lang/Object;

    iput-object p5, p0, Ljsk;->e:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final accept(Ljava/lang/Object;)V
    .locals 12

    .line 1
    iget v0, p0, Ljsk;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x3

    .line 4
    const/4 v2, -0x1

    .line 5
    const/4 v3, 0x0

    .line 6
    const/4 v4, 0x2

    .line 7
    const/4 v5, 0x1

    .line 8
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 9
    .line 10
    .line 11
    move-result-object v6

    .line 12
    if-eqz v0, :cond_8

    .line 13
    .line 14
    if-eq v0, v5, :cond_5

    .line 15
    .line 16
    iget-object v7, p0, Ljsk;->a:Ljava/lang/Object;

    .line 17
    .line 18
    if-eq v0, v4, :cond_2

    .line 19
    .line 20
    check-cast v7, Ljuf;

    .line 21
    .line 22
    iget-object v0, v7, Ljuf;->k:Lpnq;

    .line 23
    .line 24
    check-cast p1, Lgtl;

    .line 25
    .line 26
    invoke-interface {v0}, Lpnq;->dB()Lmrd;

    .line 27
    .line 28
    .line 29
    move-result-object v0

    .line 30
    iget-object v8, v7, Ljuf;->b:Landroid/content/Context;

    .line 31
    .line 32
    invoke-virtual {p1, v8, v0}, Lgtl;->b(Landroid/content/Context;Lmrd;)V

    .line 33
    .line 34
    .line 35
    iget-object v0, v7, Ljuf;->E:Lnyp;

    .line 36
    .line 37
    iget-object v8, p0, Ljsk;->b:Ldtk;

    .line 38
    .line 39
    check-cast v8, Lozf;

    .line 40
    .line 41
    invoke-virtual {v0, v8}, Lnyp;->b(Lozf;)V

    .line 42
    .line 43
    .line 44
    iget-object v0, v7, Ljuf;->f:Lgzw;

    .line 45
    .line 46
    invoke-interface {v0}, Lgzw;->eJ()Z

    .line 47
    .line 48
    .line 49
    move-result v0

    .line 50
    if-eqz v0, :cond_0

    .line 51
    .line 52
    iget-object v0, v7, Ljuf;->n:Ljue;

    .line 53
    .line 54
    sget-object v8, Ljue;->d:Ljue;

    .line 55
    .line 56
    if-ne v0, v8, :cond_0

    .line 57
    .line 58
    iget v0, v7, Ljuf;->r:I

    .line 59
    .line 60
    if-eq v0, v5, :cond_0

    .line 61
    .line 62
    iget-object v0, v7, Ljuf;->c:Lcom/google/android/apps/inputmethod/libs/search/widget/CategoryViewPager;

    .line 63
    .line 64
    invoke-virtual {v0, v6}, Lcom/google/android/apps/inputmethod/libs/search/widget/CategoryViewPager;->u(Ljava/lang/Integer;)Landroid/view/View;

    .line 65
    .line 66
    .line 67
    move-result-object v0

    .line 68
    if-eqz v0, :cond_0

    .line 69
    .line 70
    invoke-static {v0}, Ljuf;->i(Landroid/view/View;)Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 71
    .line 72
    .line 73
    move-result-object v0

    .line 74
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;->a()Lreh;

    .line 75
    .line 76
    .line 77
    move-result-object v0

    .line 78
    if-eqz v0, :cond_0

    .line 79
    .line 80
    invoke-virtual {v7}, Ljuf;->j()Ljava/util/List;

    .line 81
    .line 82
    .line 83
    move-result-object v6

    .line 84
    invoke-virtual {v0, v6}, Lreh;->S(Ljava/lang/Iterable;)V

    .line 85
    .line 86
    .line 87
    :cond_0
    iget-object v0, p0, Ljsk;->d:Ljava/lang/Object;

    .line 88
    .line 89
    iget-object v6, p0, Ljsk;->c:Ljava/lang/Object;

    .line 90
    .line 91
    iget-object v7, v7, Ljuf;->j:Lqhw;

    .line 92
    .line 93
    sget-object v8, Lgyn;->y:Lgyn;

    .line 94
    .line 95
    sget-object v9, Lxqp;->a:Lxqp;

    .line 96
    .line 97
    invoke-virtual {v9}, Laaxe;->n()Laawz;

    .line 98
    .line 99
    .line 100
    move-result-object v9

    .line 101
    invoke-virtual {v9}, Laawz;->O()V

    .line 102
    .line 103
    .line 104
    iget-object v10, v9, Laawz;->b:Laaxe;

    .line 105
    .line 106
    check-cast v10, Lxqp;

    .line 107
    .line 108
    iput v1, v10, Lxqp;->c:I

    .line 109
    .line 110
    iget v1, v10, Lxqp;->b:I

    .line 111
    .line 112
    or-int/2addr v1, v5

    .line 113
    iput v1, v10, Lxqp;->b:I

    .line 114
    .line 115
    invoke-virtual {v9}, Laawz;->O()V

    .line 116
    .line 117
    .line 118
    iget-object v1, v9, Laawz;->b:Laaxe;

    .line 119
    .line 120
    check-cast v1, Lxqp;

    .line 121
    .line 122
    check-cast v6, Ljuc;

    .line 123
    .line 124
    iget-object v10, v6, Ljuc;->b:Lxqo;

    .line 125
    .line 126
    iget v11, v10, Lxqo;->w:I

    .line 127
    .line 128
    iput v11, v1, Lxqp;->d:I

    .line 129
    .line 130
    iget v11, v1, Lxqp;->b:I

    .line 131
    .line 132
    or-int/2addr v11, v4

    .line 133
    iput v11, v1, Lxqp;->b:I

    .line 134
    .line 135
    invoke-virtual {p1}, Lgtl;->a()Lxrj;

    .line 136
    .line 137
    .line 138
    move-result-object v1

    .line 139
    invoke-virtual {v9}, Laawz;->O()V

    .line 140
    .line 141
    .line 142
    iget-object v11, v9, Laawz;->b:Laaxe;

    .line 143
    .line 144
    check-cast v11, Lxqp;

    .line 145
    .line 146
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 147
    .line 148
    .line 149
    iput-object v1, v11, Lxqp;->i:Lxrj;

    .line 150
    .line 151
    iget v1, v11, Lxqp;->b:I

    .line 152
    .line 153
    or-int/lit16 v1, v1, 0x80

    .line 154
    .line 155
    iput v1, v11, Lxqp;->b:I

    .line 156
    .line 157
    invoke-virtual {v9}, Laawz;->O()V

    .line 158
    .line 159
    .line 160
    iget-object v1, v9, Laawz;->b:Laaxe;

    .line 161
    .line 162
    check-cast v1, Lxqp;

    .line 163
    .line 164
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 165
    .line 166
    .line 167
    iget v11, v1, Lxqp;->b:I

    .line 168
    .line 169
    or-int/lit16 v11, v11, 0x400

    .line 170
    .line 171
    iput v11, v1, Lxqp;->b:I

    .line 172
    .line 173
    check-cast v0, Ljava/lang/String;

    .line 174
    .line 175
    iput-object v0, v1, Lxqp;->l:Ljava/lang/String;

    .line 176
    .line 177
    sget-object v0, Lxql;->a:Lxql;

    .line 178
    .line 179
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 180
    .line 181
    .line 182
    move-result-object v0

    .line 183
    invoke-virtual {v0}, Laawz;->O()V

    .line 184
    .line 185
    .line 186
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 187
    .line 188
    check-cast v1, Lxql;

    .line 189
    .line 190
    iget-object v6, v6, Ljuc;->a:Ljava/lang/String;

    .line 191
    .line 192
    invoke-static {v6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 193
    .line 194
    .line 195
    iget v11, v1, Lxql;->b:I

    .line 196
    .line 197
    or-int/2addr v11, v5

    .line 198
    iput v11, v1, Lxql;->b:I

    .line 199
    .line 200
    iput-object v6, v1, Lxql;->c:Ljava/lang/String;

    .line 201
    .line 202
    sget-object v1, Lxqo;->e:Lxqo;

    .line 203
    .line 204
    if-ne v10, v1, :cond_1

    .line 205
    .line 206
    sget-object v1, Lxqk;->b:Lxqk;

    .line 207
    .line 208
    goto :goto_0

    .line 209
    :cond_1
    sget-object v1, Lxqk;->a:Lxqk;

    .line 210
    .line 211
    :goto_0
    iget-object p0, p0, Ljsk;->e:Ljava/lang/Object;

    .line 212
    .line 213
    invoke-virtual {v0}, Laawz;->O()V

    .line 214
    .line 215
    .line 216
    iget-object v6, v0, Laawz;->b:Laaxe;

    .line 217
    .line 218
    check-cast v6, Lxql;

    .line 219
    .line 220
    iget v1, v1, Lxqk;->t:I

    .line 221
    .line 222
    iput v1, v6, Lxql;->f:I

    .line 223
    .line 224
    iget v1, v6, Lxql;->b:I

    .line 225
    .line 226
    or-int/lit8 v1, v1, 0x8

    .line 227
    .line 228
    iput v1, v6, Lxql;->b:I

    .line 229
    .line 230
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 231
    .line 232
    .line 233
    move-result-object v0

    .line 234
    check-cast v0, Lxql;

    .line 235
    .line 236
    invoke-virtual {v9}, Laawz;->O()V

    .line 237
    .line 238
    .line 239
    iget-object v1, v9, Laawz;->b:Laaxe;

    .line 240
    .line 241
    check-cast v1, Lxqp;

    .line 242
    .line 243
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 244
    .line 245
    .line 246
    iput-object v0, v1, Lxqp;->f:Lxql;

    .line 247
    .line 248
    iget v0, v1, Lxqp;->b:I

    .line 249
    .line 250
    or-int/lit8 v0, v0, 0x8

    .line 251
    .line 252
    iput v0, v1, Lxqp;->b:I

    .line 253
    .line 254
    check-cast p0, Lojw;

    .line 255
    .line 256
    invoke-static {p0}, Lgyo;->a(Lojw;)I

    .line 257
    .line 258
    .line 259
    move-result p0

    .line 260
    invoke-virtual {v9}, Laawz;->O()V

    .line 261
    .line 262
    .line 263
    iget-object v0, v9, Laawz;->b:Laaxe;

    .line 264
    .line 265
    check-cast v0, Lxqp;

    .line 266
    .line 267
    add-int/2addr p0, v2

    .line 268
    iput p0, v0, Lxqp;->e:I

    .line 269
    .line 270
    iget p0, v0, Lxqp;->b:I

    .line 271
    .line 272
    or-int/lit8 p0, p0, 0x4

    .line 273
    .line 274
    iput p0, v0, Lxqp;->b:I

    .line 275
    .line 276
    invoke-virtual {v9}, Laawz;->J()Laaxe;

    .line 277
    .line 278
    .line 279
    move-result-object p0

    .line 280
    new-array v0, v4, [Ljava/lang/Object;

    .line 281
    .line 282
    aput-object p0, v0, v3

    .line 283
    .line 284
    aput-object p1, v0, v5

    .line 285
    .line 286
    invoke-interface {v7, v8, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 287
    .line 288
    .line 289
    return-void

    .line 290
    :cond_2
    check-cast v7, Ljto;

    .line 291
    .line 292
    iget-object v0, v7, Ljto;->k:Lpnq;

    .line 293
    .line 294
    check-cast p1, Lgtl;

    .line 295
    .line 296
    invoke-interface {v0}, Lpnq;->dB()Lmrd;

    .line 297
    .line 298
    .line 299
    move-result-object v0

    .line 300
    iget-object v6, v7, Ljto;->b:Landroid/content/Context;

    .line 301
    .line 302
    invoke-virtual {p1, v6, v0}, Lgtl;->b(Landroid/content/Context;Lmrd;)V

    .line 303
    .line 304
    .line 305
    iget-object v0, v7, Ljto;->x:Lnyp;

    .line 306
    .line 307
    iget-object v6, p0, Ljsk;->b:Ldtk;

    .line 308
    .line 309
    check-cast v6, Lozf;

    .line 310
    .line 311
    invoke-virtual {v0, v6}, Lnyp;->b(Lozf;)V

    .line 312
    .line 313
    .line 314
    sget-object v0, Lxql;->a:Lxql;

    .line 315
    .line 316
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 317
    .line 318
    .line 319
    move-result-object v0

    .line 320
    invoke-virtual {v0}, Laawz;->O()V

    .line 321
    .line 322
    .line 323
    iget-object v6, v0, Laawz;->b:Laaxe;

    .line 324
    .line 325
    check-cast v6, Lxql;

    .line 326
    .line 327
    iget-object v8, p0, Ljsk;->c:Ljava/lang/Object;

    .line 328
    .line 329
    check-cast v8, Ljtm;

    .line 330
    .line 331
    iget-object v9, v8, Ljtm;->a:Ljava/lang/String;

    .line 332
    .line 333
    invoke-static {v9}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 334
    .line 335
    .line 336
    iget v10, v6, Lxql;->b:I

    .line 337
    .line 338
    or-int/2addr v10, v5

    .line 339
    iput v10, v6, Lxql;->b:I

    .line 340
    .line 341
    iput-object v9, v6, Lxql;->c:Ljava/lang/String;

    .line 342
    .line 343
    sget-object v6, Lxqo;->e:Lxqo;

    .line 344
    .line 345
    iget-object v9, v8, Ljtm;->c:Lxqo;

    .line 346
    .line 347
    if-ne v9, v6, :cond_3

    .line 348
    .line 349
    sget-object v6, Lxqk;->b:Lxqk;

    .line 350
    .line 351
    goto :goto_1

    .line 352
    :cond_3
    sget-object v6, Lxqk;->a:Lxqk;

    .line 353
    .line 354
    :goto_1
    invoke-virtual {v0}, Laawz;->O()V

    .line 355
    .line 356
    .line 357
    iget-object v10, v0, Laawz;->b:Laaxe;

    .line 358
    .line 359
    check-cast v10, Lxql;

    .line 360
    .line 361
    iget v6, v6, Lxqk;->t:I

    .line 362
    .line 363
    iput v6, v10, Lxql;->f:I

    .line 364
    .line 365
    iget v6, v10, Lxql;->b:I

    .line 366
    .line 367
    or-int/lit8 v6, v6, 0x8

    .line 368
    .line 369
    iput v6, v10, Lxql;->b:I

    .line 370
    .line 371
    iget v6, v8, Ljtm;->b:I

    .line 372
    .line 373
    if-eq v6, v2, :cond_4

    .line 374
    .line 375
    invoke-virtual {v0}, Laawz;->O()V

    .line 376
    .line 377
    .line 378
    iget-object v8, v0, Laawz;->b:Laaxe;

    .line 379
    .line 380
    check-cast v8, Lxql;

    .line 381
    .line 382
    iget v10, v8, Lxql;->b:I

    .line 383
    .line 384
    or-int/lit8 v10, v10, 0x4

    .line 385
    .line 386
    iput v10, v8, Lxql;->b:I

    .line 387
    .line 388
    iput v6, v8, Lxql;->e:I

    .line 389
    .line 390
    :cond_4
    iget-object v6, p0, Ljsk;->e:Ljava/lang/Object;

    .line 391
    .line 392
    iget-object p0, p0, Ljsk;->d:Ljava/lang/Object;

    .line 393
    .line 394
    iget-object v7, v7, Ljto;->j:Lqhw;

    .line 395
    .line 396
    sget-object v8, Lgyn;->y:Lgyn;

    .line 397
    .line 398
    sget-object v10, Lxqp;->a:Lxqp;

    .line 399
    .line 400
    invoke-virtual {v10}, Laaxe;->n()Laawz;

    .line 401
    .line 402
    .line 403
    move-result-object v10

    .line 404
    invoke-virtual {v10}, Laawz;->O()V

    .line 405
    .line 406
    .line 407
    iget-object v11, v10, Laawz;->b:Laaxe;

    .line 408
    .line 409
    check-cast v11, Lxqp;

    .line 410
    .line 411
    iput v1, v11, Lxqp;->c:I

    .line 412
    .line 413
    iget v1, v11, Lxqp;->b:I

    .line 414
    .line 415
    or-int/2addr v1, v5

    .line 416
    iput v1, v11, Lxqp;->b:I

    .line 417
    .line 418
    invoke-virtual {v10}, Laawz;->O()V

    .line 419
    .line 420
    .line 421
    iget-object v1, v10, Laawz;->b:Laaxe;

    .line 422
    .line 423
    check-cast v1, Lxqp;

    .line 424
    .line 425
    iget v9, v9, Lxqo;->w:I

    .line 426
    .line 427
    iput v9, v1, Lxqp;->d:I

    .line 428
    .line 429
    iget v9, v1, Lxqp;->b:I

    .line 430
    .line 431
    or-int/2addr v9, v4

    .line 432
    iput v9, v1, Lxqp;->b:I

    .line 433
    .line 434
    invoke-virtual {p1}, Lgtl;->a()Lxrj;

    .line 435
    .line 436
    .line 437
    move-result-object v1

    .line 438
    invoke-virtual {v10}, Laawz;->O()V

    .line 439
    .line 440
    .line 441
    iget-object v9, v10, Laawz;->b:Laaxe;

    .line 442
    .line 443
    check-cast v9, Lxqp;

    .line 444
    .line 445
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 446
    .line 447
    .line 448
    iput-object v1, v9, Lxqp;->i:Lxrj;

    .line 449
    .line 450
    iget v1, v9, Lxqp;->b:I

    .line 451
    .line 452
    or-int/lit16 v1, v1, 0x80

    .line 453
    .line 454
    iput v1, v9, Lxqp;->b:I

    .line 455
    .line 456
    invoke-virtual {v10}, Laawz;->O()V

    .line 457
    .line 458
    .line 459
    iget-object v1, v10, Laawz;->b:Laaxe;

    .line 460
    .line 461
    check-cast v1, Lxqp;

    .line 462
    .line 463
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 464
    .line 465
    .line 466
    iget v9, v1, Lxqp;->b:I

    .line 467
    .line 468
    or-int/lit16 v9, v9, 0x400

    .line 469
    .line 470
    iput v9, v1, Lxqp;->b:I

    .line 471
    .line 472
    check-cast p0, Ljava/lang/String;

    .line 473
    .line 474
    iput-object p0, v1, Lxqp;->l:Ljava/lang/String;

    .line 475
    .line 476
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 477
    .line 478
    .line 479
    move-result-object p0

    .line 480
    check-cast p0, Lxql;

    .line 481
    .line 482
    invoke-virtual {v10}, Laawz;->O()V

    .line 483
    .line 484
    .line 485
    iget-object v0, v10, Laawz;->b:Laaxe;

    .line 486
    .line 487
    check-cast v0, Lxqp;

    .line 488
    .line 489
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 490
    .line 491
    .line 492
    iput-object p0, v0, Lxqp;->f:Lxql;

    .line 493
    .line 494
    iget p0, v0, Lxqp;->b:I

    .line 495
    .line 496
    or-int/lit8 p0, p0, 0x8

    .line 497
    .line 498
    iput p0, v0, Lxqp;->b:I

    .line 499
    .line 500
    check-cast v6, Lojw;

    .line 501
    .line 502
    invoke-static {v6}, Lgyo;->a(Lojw;)I

    .line 503
    .line 504
    .line 505
    move-result p0

    .line 506
    invoke-virtual {v10}, Laawz;->O()V

    .line 507
    .line 508
    .line 509
    iget-object v0, v10, Laawz;->b:Laaxe;

    .line 510
    .line 511
    check-cast v0, Lxqp;

    .line 512
    .line 513
    add-int/2addr p0, v2

    .line 514
    iput p0, v0, Lxqp;->e:I

    .line 515
    .line 516
    iget p0, v0, Lxqp;->b:I

    .line 517
    .line 518
    or-int/lit8 p0, p0, 0x4

    .line 519
    .line 520
    iput p0, v0, Lxqp;->b:I

    .line 521
    .line 522
    invoke-virtual {v10}, Laawz;->J()Laaxe;

    .line 523
    .line 524
    .line 525
    move-result-object p0

    .line 526
    new-array v0, v4, [Ljava/lang/Object;

    .line 527
    .line 528
    aput-object p0, v0, v3

    .line 529
    .line 530
    aput-object p1, v0, v5

    .line 531
    .line 532
    invoke-interface {v7, v8, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 533
    .line 534
    .line 535
    return-void

    .line 536
    :cond_5
    iget-object v0, p0, Ljsk;->a:Ljava/lang/Object;

    .line 537
    .line 538
    check-cast v0, Ljau;

    .line 539
    .line 540
    iget-object v1, v0, Ljau;->b:Landroid/content/Context;

    .line 541
    .line 542
    check-cast p1, Lgtl;

    .line 543
    .line 544
    iget-object v2, v0, Ljau;->e:Lpnq;

    .line 545
    .line 546
    invoke-interface {v2}, Lpnq;->dB()Lmrd;

    .line 547
    .line 548
    .line 549
    move-result-object v2

    .line 550
    invoke-virtual {p1, v1, v2}, Lgtl;->b(Landroid/content/Context;Lmrd;)V

    .line 551
    .line 552
    .line 553
    iget-object v1, p1, Lgtl;->a:Lozf;

    .line 554
    .line 555
    iget-object v2, p0, Ljsk;->e:Ljava/lang/Object;

    .line 556
    .line 557
    check-cast v2, Lnyp;

    .line 558
    .line 559
    invoke-virtual {v2, v1}, Lnyp;->b(Lozf;)V

    .line 560
    .line 561
    .line 562
    sget-object v1, Lxqp;->a:Lxqp;

    .line 563
    .line 564
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 565
    .line 566
    .line 567
    move-result-object v1

    .line 568
    invoke-virtual {v1}, Laawz;->O()V

    .line 569
    .line 570
    .line 571
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 572
    .line 573
    check-cast v2, Lxqp;

    .line 574
    .line 575
    iput v5, v2, Lxqp;->c:I

    .line 576
    .line 577
    iget v6, v2, Lxqp;->b:I

    .line 578
    .line 579
    or-int/2addr v6, v5

    .line 580
    iput v6, v2, Lxqp;->b:I

    .line 581
    .line 582
    sget-object v2, Lxqo;->k:Lxqo;

    .line 583
    .line 584
    invoke-virtual {v1}, Laawz;->O()V

    .line 585
    .line 586
    .line 587
    iget-object v6, v1, Laawz;->b:Laaxe;

    .line 588
    .line 589
    check-cast v6, Lxqp;

    .line 590
    .line 591
    iget v2, v2, Lxqo;->w:I

    .line 592
    .line 593
    iput v2, v6, Lxqp;->d:I

    .line 594
    .line 595
    iget v2, v6, Lxqp;->b:I

    .line 596
    .line 597
    or-int/2addr v2, v4

    .line 598
    iput v2, v6, Lxqp;->b:I

    .line 599
    .line 600
    iget-object v2, p0, Ljsk;->b:Ldtk;

    .line 601
    .line 602
    check-cast v2, Lnst;

    .line 603
    .line 604
    iget-object v6, v2, Lnst;->c:Lwrk;

    .line 605
    .line 606
    invoke-virtual {v6}, Lwrk;->e()Ljava/lang/Object;

    .line 607
    .line 608
    .line 609
    move-result-object v6

    .line 610
    check-cast v6, Lntn;

    .line 611
    .line 612
    invoke-static {p1, v6}, Lfhf;->aX(Lgtl;Lntn;)Lxrj;

    .line 613
    .line 614
    .line 615
    move-result-object v6

    .line 616
    invoke-virtual {v1}, Laawz;->O()V

    .line 617
    .line 618
    .line 619
    iget-object v7, v1, Laawz;->b:Laaxe;

    .line 620
    .line 621
    check-cast v7, Lxqp;

    .line 622
    .line 623
    invoke-static {v6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 624
    .line 625
    .line 626
    iput-object v6, v7, Lxqp;->i:Lxrj;

    .line 627
    .line 628
    iget v6, v7, Lxqp;->b:I

    .line 629
    .line 630
    or-int/lit16 v6, v6, 0x80

    .line 631
    .line 632
    iput v6, v7, Lxqp;->b:I

    .line 633
    .line 634
    iget-object v6, p0, Ljsk;->d:Ljava/lang/Object;

    .line 635
    .line 636
    check-cast v6, Lnsu;

    .line 637
    .line 638
    iget-object v7, v6, Lnsu;->e:Lwrk;

    .line 639
    .line 640
    invoke-virtual {v7}, Lwrk;->f()Z

    .line 641
    .line 642
    .line 643
    move-result v8

    .line 644
    if-eqz v8, :cond_6

    .line 645
    .line 646
    invoke-virtual {v7}, Lwrk;->b()Ljava/lang/Object;

    .line 647
    .line 648
    .line 649
    move-result-object v7

    .line 650
    invoke-virtual {v1}, Laawz;->O()V

    .line 651
    .line 652
    .line 653
    iget-object v8, v1, Laawz;->b:Laaxe;

    .line 654
    .line 655
    check-cast v8, Lxqp;

    .line 656
    .line 657
    invoke-static {v7}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 658
    .line 659
    .line 660
    iget v9, v8, Lxqp;->b:I

    .line 661
    .line 662
    or-int/lit16 v9, v9, 0x400

    .line 663
    .line 664
    iput v9, v8, Lxqp;->b:I

    .line 665
    .line 666
    check-cast v7, Ljava/lang/String;

    .line 667
    .line 668
    iput-object v7, v8, Lxqp;->l:Ljava/lang/String;

    .line 669
    .line 670
    :cond_6
    iget-object v2, v2, Lnst;->b:Lnss;

    .line 671
    .line 672
    sget-object v7, Ljau;->a:Lwze;

    .line 673
    .line 674
    invoke-virtual {v7, v2}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 675
    .line 676
    .line 677
    move-result-object v7

    .line 678
    check-cast v7, Lxqk;

    .line 679
    .line 680
    if-eqz v7, :cond_7

    .line 681
    .line 682
    sget-object v8, Lxql;->a:Lxql;

    .line 683
    .line 684
    invoke-virtual {v8}, Laaxe;->n()Laawz;

    .line 685
    .line 686
    .line 687
    move-result-object v8

    .line 688
    invoke-virtual {v8}, Laawz;->O()V

    .line 689
    .line 690
    .line 691
    iget-object v9, v8, Laawz;->b:Laaxe;

    .line 692
    .line 693
    check-cast v9, Lxql;

    .line 694
    .line 695
    iget v7, v7, Lxqk;->t:I

    .line 696
    .line 697
    iput v7, v9, Lxql;->f:I

    .line 698
    .line 699
    iget v7, v9, Lxql;->b:I

    .line 700
    .line 701
    or-int/lit8 v7, v7, 0x8

    .line 702
    .line 703
    iput v7, v9, Lxql;->b:I

    .line 704
    .line 705
    invoke-virtual {v8}, Laawz;->J()Laaxe;

    .line 706
    .line 707
    .line 708
    move-result-object v7

    .line 709
    check-cast v7, Lxql;

    .line 710
    .line 711
    invoke-virtual {v1}, Laawz;->O()V

    .line 712
    .line 713
    .line 714
    iget-object v8, v1, Laawz;->b:Laaxe;

    .line 715
    .line 716
    check-cast v8, Lxqp;

    .line 717
    .line 718
    invoke-static {v7}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 719
    .line 720
    .line 721
    iput-object v7, v8, Lxqp;->f:Lxql;

    .line 722
    .line 723
    iget v7, v8, Lxqp;->b:I

    .line 724
    .line 725
    or-int/lit8 v7, v7, 0x8

    .line 726
    .line 727
    iput v7, v8, Lxqp;->b:I

    .line 728
    .line 729
    :cond_7
    iget-object v7, v0, Ljau;->d:Lqhw;

    .line 730
    .line 731
    sget-object v8, Lgyn;->y:Lgyn;

    .line 732
    .line 733
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 734
    .line 735
    .line 736
    move-result-object v1

    .line 737
    new-array v4, v4, [Ljava/lang/Object;

    .line 738
    .line 739
    aput-object v1, v4, v3

    .line 740
    .line 741
    aput-object p1, v4, v5

    .line 742
    .line 743
    invoke-interface {v7, v8, v4}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 744
    .line 745
    .line 746
    invoke-virtual {p1}, Lgtl;->c()Z

    .line 747
    .line 748
    .line 749
    move-result p1

    .line 750
    if-eqz p1, :cond_b

    .line 751
    .line 752
    iget-object p0, p0, Ljsk;->c:Ljava/lang/Object;

    .line 753
    .line 754
    iget-object p1, v0, Ljau;->c:Ljay;

    .line 755
    .line 756
    check-cast p0, Landroid/view/inputmethod/EditorInfo;

    .line 757
    .line 758
    iget-object v0, p1, Ljay;->b:Ljava/util/function/Consumer;

    .line 759
    .line 760
    iget-object p1, p1, Ljay;->a:Lrfe;

    .line 761
    .line 762
    invoke-static {p0, v6, p1, v2, v0}, Lhdu;->a(Landroid/view/inputmethod/EditorInfo;Lnsu;Lrfe;Lnss;Ljava/util/function/Consumer;)V

    .line 763
    .line 764
    .line 765
    return-void

    .line 766
    :cond_8
    iget-object v0, p0, Ljsk;->a:Ljava/lang/Object;

    .line 767
    .line 768
    check-cast v0, Ljso;

    .line 769
    .line 770
    iget-object v7, v0, Ljso;->l:Lpnq;

    .line 771
    .line 772
    check-cast p1, Lgtl;

    .line 773
    .line 774
    invoke-interface {v7}, Lpnq;->dB()Lmrd;

    .line 775
    .line 776
    .line 777
    move-result-object v7

    .line 778
    iget-object v8, v0, Ljso;->b:Landroid/content/Context;

    .line 779
    .line 780
    invoke-virtual {p1, v8, v7}, Lgtl;->b(Landroid/content/Context;Lmrd;)V

    .line 781
    .line 782
    .line 783
    iget-object v7, v0, Ljso;->x:Lnyp;

    .line 784
    .line 785
    iget-object v8, p0, Ljsk;->b:Ldtk;

    .line 786
    .line 787
    check-cast v8, Lozf;

    .line 788
    .line 789
    invoke-virtual {v7, v8}, Lnyp;->b(Lozf;)V

    .line 790
    .line 791
    .line 792
    iget-object v7, v0, Ljso;->f:Lgzw;

    .line 793
    .line 794
    invoke-interface {v7}, Lgzw;->eJ()Z

    .line 795
    .line 796
    .line 797
    move-result v7

    .line 798
    if-eqz v7, :cond_9

    .line 799
    .line 800
    iget-object v7, v0, Ljso;->o:Ljsn;

    .line 801
    .line 802
    sget-object v8, Ljsn;->d:Ljsn;

    .line 803
    .line 804
    if-ne v7, v8, :cond_9

    .line 805
    .line 806
    iget-object v7, v0, Ljso;->g:Ljrx;

    .line 807
    .line 808
    iget v7, v7, Ljrx;->p:I

    .line 809
    .line 810
    if-eq v7, v4, :cond_9

    .line 811
    .line 812
    iget-object v7, v0, Ljso;->c:Lcom/google/android/apps/inputmethod/libs/search/widget/CategoryViewPager;

    .line 813
    .line 814
    invoke-virtual {v7, v6}, Lcom/google/android/apps/inputmethod/libs/search/widget/CategoryViewPager;->u(Ljava/lang/Integer;)Landroid/view/View;

    .line 815
    .line 816
    .line 817
    move-result-object v6

    .line 818
    if-eqz v6, :cond_9

    .line 819
    .line 820
    invoke-static {v6}, Ljso;->e(Landroid/view/View;)Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 821
    .line 822
    .line 823
    move-result-object v6

    .line 824
    invoke-virtual {v6}, Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;->a()Lreh;

    .line 825
    .line 826
    .line 827
    move-result-object v6

    .line 828
    if-eqz v6, :cond_9

    .line 829
    .line 830
    invoke-virtual {v0}, Ljso;->f()Ljava/util/List;

    .line 831
    .line 832
    .line 833
    move-result-object v7

    .line 834
    invoke-virtual {v6, v7}, Lreh;->S(Ljava/lang/Iterable;)V

    .line 835
    .line 836
    .line 837
    :cond_9
    iget-object v6, p0, Ljsk;->d:Ljava/lang/Object;

    .line 838
    .line 839
    iget-object v7, p0, Ljsk;->c:Ljava/lang/Object;

    .line 840
    .line 841
    iget-object v0, v0, Ljso;->k:Lqhw;

    .line 842
    .line 843
    sget-object v8, Lgyn;->y:Lgyn;

    .line 844
    .line 845
    sget-object v9, Lxqp;->a:Lxqp;

    .line 846
    .line 847
    invoke-virtual {v9}, Laaxe;->n()Laawz;

    .line 848
    .line 849
    .line 850
    move-result-object v9

    .line 851
    invoke-virtual {v9}, Laawz;->O()V

    .line 852
    .line 853
    .line 854
    iget-object v10, v9, Laawz;->b:Laaxe;

    .line 855
    .line 856
    check-cast v10, Lxqp;

    .line 857
    .line 858
    iput v1, v10, Lxqp;->c:I

    .line 859
    .line 860
    iget v1, v10, Lxqp;->b:I

    .line 861
    .line 862
    or-int/2addr v1, v5

    .line 863
    iput v1, v10, Lxqp;->b:I

    .line 864
    .line 865
    invoke-virtual {v9}, Laawz;->O()V

    .line 866
    .line 867
    .line 868
    iget-object v1, v9, Laawz;->b:Laaxe;

    .line 869
    .line 870
    check-cast v1, Lxqp;

    .line 871
    .line 872
    check-cast v7, Ljsm;

    .line 873
    .line 874
    iget-object v10, v7, Ljsm;->b:Lxqo;

    .line 875
    .line 876
    iget v11, v10, Lxqo;->w:I

    .line 877
    .line 878
    iput v11, v1, Lxqp;->d:I

    .line 879
    .line 880
    iget v11, v1, Lxqp;->b:I

    .line 881
    .line 882
    or-int/2addr v11, v4

    .line 883
    iput v11, v1, Lxqp;->b:I

    .line 884
    .line 885
    invoke-virtual {p1}, Lgtl;->a()Lxrj;

    .line 886
    .line 887
    .line 888
    move-result-object v1

    .line 889
    invoke-virtual {v9}, Laawz;->O()V

    .line 890
    .line 891
    .line 892
    iget-object v11, v9, Laawz;->b:Laaxe;

    .line 893
    .line 894
    check-cast v11, Lxqp;

    .line 895
    .line 896
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 897
    .line 898
    .line 899
    iput-object v1, v11, Lxqp;->i:Lxrj;

    .line 900
    .line 901
    iget v1, v11, Lxqp;->b:I

    .line 902
    .line 903
    or-int/lit16 v1, v1, 0x80

    .line 904
    .line 905
    iput v1, v11, Lxqp;->b:I

    .line 906
    .line 907
    invoke-virtual {v9}, Laawz;->O()V

    .line 908
    .line 909
    .line 910
    iget-object v1, v9, Laawz;->b:Laaxe;

    .line 911
    .line 912
    check-cast v1, Lxqp;

    .line 913
    .line 914
    invoke-static {v6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 915
    .line 916
    .line 917
    iget v11, v1, Lxqp;->b:I

    .line 918
    .line 919
    or-int/lit16 v11, v11, 0x400

    .line 920
    .line 921
    iput v11, v1, Lxqp;->b:I

    .line 922
    .line 923
    check-cast v6, Ljava/lang/String;

    .line 924
    .line 925
    iput-object v6, v1, Lxqp;->l:Ljava/lang/String;

    .line 926
    .line 927
    sget-object v1, Lxql;->a:Lxql;

    .line 928
    .line 929
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 930
    .line 931
    .line 932
    move-result-object v1

    .line 933
    invoke-virtual {v1}, Laawz;->O()V

    .line 934
    .line 935
    .line 936
    iget-object v6, v1, Laawz;->b:Laaxe;

    .line 937
    .line 938
    check-cast v6, Lxql;

    .line 939
    .line 940
    iget-object v7, v7, Ljsm;->a:Ljava/lang/String;

    .line 941
    .line 942
    invoke-static {v7}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 943
    .line 944
    .line 945
    iget v11, v6, Lxql;->b:I

    .line 946
    .line 947
    or-int/2addr v11, v5

    .line 948
    iput v11, v6, Lxql;->b:I

    .line 949
    .line 950
    iput-object v7, v6, Lxql;->c:Ljava/lang/String;

    .line 951
    .line 952
    sget-object v6, Lxqo;->e:Lxqo;

    .line 953
    .line 954
    if-ne v10, v6, :cond_a

    .line 955
    .line 956
    sget-object v6, Lxqk;->b:Lxqk;

    .line 957
    .line 958
    goto :goto_2

    .line 959
    :cond_a
    sget-object v6, Lxqk;->a:Lxqk;

    .line 960
    .line 961
    :goto_2
    iget-object p0, p0, Ljsk;->e:Ljava/lang/Object;

    .line 962
    .line 963
    invoke-virtual {v1}, Laawz;->O()V

    .line 964
    .line 965
    .line 966
    iget-object v7, v1, Laawz;->b:Laaxe;

    .line 967
    .line 968
    check-cast v7, Lxql;

    .line 969
    .line 970
    iget v6, v6, Lxqk;->t:I

    .line 971
    .line 972
    iput v6, v7, Lxql;->f:I

    .line 973
    .line 974
    iget v6, v7, Lxql;->b:I

    .line 975
    .line 976
    or-int/lit8 v6, v6, 0x8

    .line 977
    .line 978
    iput v6, v7, Lxql;->b:I

    .line 979
    .line 980
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 981
    .line 982
    .line 983
    move-result-object v1

    .line 984
    check-cast v1, Lxql;

    .line 985
    .line 986
    invoke-virtual {v9}, Laawz;->O()V

    .line 987
    .line 988
    .line 989
    iget-object v6, v9, Laawz;->b:Laaxe;

    .line 990
    .line 991
    check-cast v6, Lxqp;

    .line 992
    .line 993
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 994
    .line 995
    .line 996
    iput-object v1, v6, Lxqp;->f:Lxql;

    .line 997
    .line 998
    iget v1, v6, Lxqp;->b:I

    .line 999
    .line 1000
    or-int/lit8 v1, v1, 0x8

    .line 1001
    .line 1002
    iput v1, v6, Lxqp;->b:I

    .line 1003
    .line 1004
    check-cast p0, Lojw;

    .line 1005
    .line 1006
    invoke-static {p0}, Lgyo;->a(Lojw;)I

    .line 1007
    .line 1008
    .line 1009
    move-result p0

    .line 1010
    invoke-virtual {v9}, Laawz;->O()V

    .line 1011
    .line 1012
    .line 1013
    iget-object v1, v9, Laawz;->b:Laaxe;

    .line 1014
    .line 1015
    check-cast v1, Lxqp;

    .line 1016
    .line 1017
    add-int/2addr p0, v2

    .line 1018
    iput p0, v1, Lxqp;->e:I

    .line 1019
    .line 1020
    iget p0, v1, Lxqp;->b:I

    .line 1021
    .line 1022
    or-int/lit8 p0, p0, 0x4

    .line 1023
    .line 1024
    iput p0, v1, Lxqp;->b:I

    .line 1025
    .line 1026
    invoke-virtual {v9}, Laawz;->J()Laaxe;

    .line 1027
    .line 1028
    .line 1029
    move-result-object p0

    .line 1030
    new-array v1, v4, [Ljava/lang/Object;

    .line 1031
    .line 1032
    aput-object p0, v1, v3

    .line 1033
    .line 1034
    aput-object p1, v1, v5

    .line 1035
    .line 1036
    invoke-interface {v0, v8, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 1037
    .line 1038
    .line 1039
    :cond_b
    return-void
.end method

.method public final synthetic andThen(Ljava/util/function/Consumer;)Ljava/util/function/Consumer;
    .locals 2

    .line 1
    iget v0, p0, Ljsk;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_2

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-eq v0, v1, :cond_1

    .line 7
    .line 8
    const/4 v1, 0x2

    .line 9
    if-eq v0, v1, :cond_0

    .line 10
    .line 11
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    goto :goto_0

    .line 16
    :cond_0
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    goto :goto_0

    .line 21
    :cond_1
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    goto :goto_0

    .line 26
    :cond_2
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    :goto_0
    return-object p0
.end method
