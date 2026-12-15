.class public final synthetic Louh;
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
    iput p2, p0, Louh;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Louh;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final accept(Ljava/lang/Object;)V
    .locals 9

    .line 1
    iget v0, p0, Louh;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const-string v2, "DelegatedPartitionLoader.java"

    .line 5
    .line 6
    const-string v3, "com/google/android/libraries/inputmethod/ondevicescam/DelegatedPartitionLoader"

    .line 7
    .line 8
    const/4 v4, 0x1

    .line 9
    const/4 v5, 0x0

    .line 10
    packed-switch v0, :pswitch_data_0

    .line 11
    .line 12
    .line 13
    check-cast p1, Lwyx;

    .line 14
    .line 15
    iget-object p0, p0, Louh;->a:Ljava/lang/Object;

    .line 16
    .line 17
    check-cast p0, Lrlv;

    .line 18
    .line 19
    invoke-virtual {p0, p1}, Lrlv;->b(Lwyx;)V

    .line 20
    .line 21
    .line 22
    return-void

    .line 23
    :pswitch_0
    sget-object v0, Lres;->a:Lxhg;

    .line 24
    .line 25
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 26
    .line 27
    .line 28
    move-result-object v2

    .line 29
    const/16 v7, 0x8c

    .line 30
    .line 31
    const-string v8, "RecyclerViewInfiniteScrollFetcher.java"

    .line 32
    .line 33
    const-string v4, "Failed to fetch results"

    .line 34
    .line 35
    const-string v5, "com/google/android/libraries/inputmethod/recyclerview/RecyclerViewInfiniteScrollFetcher"

    .line 36
    .line 37
    const-string v6, "onFailure"

    .line 38
    .line 39
    move-object v3, p1

    .line 40
    invoke-static/range {v2 .. v8}, Ldkc;->h(Lxhu;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;)V

    .line 41
    .line 42
    .line 43
    iget-object p0, p0, Louh;->a:Ljava/lang/Object;

    .line 44
    .line 45
    check-cast p0, Lres;

    .line 46
    .line 47
    iput-object v1, p0, Lres;->d:Lorh;

    .line 48
    .line 49
    iget-object p1, p0, Lres;->f:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 50
    .line 51
    if-eqz p1, :cond_9

    .line 52
    .line 53
    iget-object p0, p0, Lres;->e:Lrer;

    .line 54
    .line 55
    if-eqz p0, :cond_9

    .line 56
    .line 57
    invoke-interface {p0, p1}, Lrer;->d(Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;)V

    .line 58
    .line 59
    .line 60
    return-void

    .line 61
    :pswitch_1
    check-cast p1, Lwyx;

    .line 62
    .line 63
    iget-object p0, p0, Louh;->a:Ljava/lang/Object;

    .line 64
    .line 65
    check-cast p0, Lres;

    .line 66
    .line 67
    iput-object v1, p0, Lres;->d:Lorh;

    .line 68
    .line 69
    iget-object v0, p0, Lres;->f:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 70
    .line 71
    if-eqz v0, :cond_0

    .line 72
    .line 73
    invoke-virtual {p0, v0}, Lres;->g(Landroid/support/v7/widget/RecyclerView;)Z

    .line 74
    .line 75
    .line 76
    move-result v0

    .line 77
    if-nez v0, :cond_1

    .line 78
    .line 79
    :cond_0
    move v4, v5

    .line 80
    :cond_1
    sget-object v0, Lres;->a:Lxhg;

    .line 81
    .line 82
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 83
    .line 84
    .line 85
    move-result-object v0

    .line 86
    check-cast v0, Lxhd;

    .line 87
    .line 88
    const/16 v1, 0x7c

    .line 89
    .line 90
    const-string v2, "RecyclerViewInfiniteScrollFetcher.java"

    .line 91
    .line 92
    const-string v3, "com/google/android/libraries/inputmethod/recyclerview/RecyclerViewInfiniteScrollFetcher"

    .line 93
    .line 94
    const-string v5, "onData"

    .line 95
    .line 96
    invoke-interface {v0, v3, v5, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 97
    .line 98
    .line 99
    move-result-object v0

    .line 100
    check-cast v0, Lxhd;

    .line 101
    .line 102
    invoke-virtual {p1}, Lwyx;->size()I

    .line 103
    .line 104
    .line 105
    move-result v1

    .line 106
    const-string v2, "Fetched %d results"

    .line 107
    .line 108
    invoke-interface {v0, v2, v1}, Lxhd;->u(Ljava/lang/String;I)V

    .line 109
    .line 110
    .line 111
    iget-object v0, p0, Lres;->f:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 112
    .line 113
    if-eqz v0, :cond_2

    .line 114
    .line 115
    iget-object v1, p0, Lres;->e:Lrer;

    .line 116
    .line 117
    if-eqz v1, :cond_2

    .line 118
    .line 119
    invoke-interface {v1, v0, p1}, Lrer;->c(Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;Lwyx;)V

    .line 120
    .line 121
    .line 122
    :cond_2
    invoke-virtual {p1}, Lwyx;->size()I

    .line 123
    .line 124
    .line 125
    move-result p1

    .line 126
    const/4 v0, 0x5

    .line 127
    if-gt p1, v0, :cond_3

    .line 128
    .line 129
    if-eqz v4, :cond_3

    .line 130
    .line 131
    invoke-virtual {p0}, Lres;->f()V

    .line 132
    .line 133
    .line 134
    return-void

    .line 135
    :cond_3
    iget-object p1, p0, Lres;->c:Lycb;

    .line 136
    .line 137
    invoke-static {p1}, Lory;->d(Ljava/util/concurrent/Future;)Z

    .line 138
    .line 139
    .line 140
    move-result p1

    .line 141
    if-nez p1, :cond_9

    .line 142
    .line 143
    iget-object p1, p0, Lres;->b:Lorn;

    .line 144
    .line 145
    invoke-static {p1}, Lpjh;->D(Lorn;)Z

    .line 146
    .line 147
    .line 148
    move-result p1

    .line 149
    if-nez p1, :cond_9

    .line 150
    .line 151
    iget-object p1, p0, Lres;->f:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 152
    .line 153
    if-eqz p1, :cond_9

    .line 154
    .line 155
    iget-object p0, p0, Lres;->e:Lrer;

    .line 156
    .line 157
    if-eqz p0, :cond_9

    .line 158
    .line 159
    invoke-interface {p0, p1}, Lrer;->b(Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;)V

    .line 160
    .line 161
    .line 162
    return-void

    .line 163
    :pswitch_2
    check-cast p1, Lqxf;

    .line 164
    .line 165
    iget-object p0, p0, Louh;->a:Ljava/lang/Object;

    .line 166
    .line 167
    check-cast p0, Lkar;

    .line 168
    .line 169
    invoke-interface {p1, p0}, Lqxf;->C(Lkar;)V

    .line 170
    .line 171
    .line 172
    return-void

    .line 173
    :pswitch_3
    check-cast p1, Lqxf;

    .line 174
    .line 175
    iget-object p0, p0, Louh;->a:Ljava/lang/Object;

    .line 176
    .line 177
    invoke-interface {p1, p0}, Lqxf;->f(Lqxc;)V

    .line 178
    .line 179
    .line 180
    return-void

    .line 181
    :pswitch_4
    check-cast p1, Lqxf;

    .line 182
    .line 183
    iget-object p0, p0, Louh;->a:Ljava/lang/Object;

    .line 184
    .line 185
    invoke-interface {p1, p0}, Lqxf;->q(Lqxc;)V

    .line 186
    .line 187
    .line 188
    return-void

    .line 189
    :pswitch_5
    check-cast p1, Lqxc;

    .line 190
    .line 191
    iget-object p0, p0, Louh;->a:Ljava/lang/Object;

    .line 192
    .line 193
    check-cast p0, Lqwy;

    .line 194
    .line 195
    iget-object p0, p0, Lqwy;->a:Lqyi;

    .line 196
    .line 197
    iget-object p0, p0, Lqyi;->b:Landroid/view/View;

    .line 198
    .line 199
    invoke-interface {p1, p0}, Lqxc;->f(Landroid/view/View;)V

    .line 200
    .line 201
    .line 202
    return-void

    .line 203
    :pswitch_6
    check-cast p1, Lqxc;

    .line 204
    .line 205
    iget-object p0, p0, Louh;->a:Ljava/lang/Object;

    .line 206
    .line 207
    check-cast p0, Lqwy;

    .line 208
    .line 209
    iget-object p0, p0, Lqwy;->a:Lqyi;

    .line 210
    .line 211
    iget-object p0, p0, Lqyi;->b:Landroid/view/View;

    .line 212
    .line 213
    invoke-interface {p1, p0}, Lqxc;->c(Landroid/view/View;)V

    .line 214
    .line 215
    .line 216
    return-void

    .line 217
    :pswitch_7
    check-cast p1, Lqxc;

    .line 218
    .line 219
    iget-object p0, p0, Louh;->a:Ljava/lang/Object;

    .line 220
    .line 221
    check-cast p0, Lqwy;

    .line 222
    .line 223
    iget-object p0, p0, Lqwy;->a:Lqyi;

    .line 224
    .line 225
    iget-object p0, p0, Lqyi;->b:Landroid/view/View;

    .line 226
    .line 227
    invoke-interface {p1, p0}, Lqxc;->d(Landroid/view/View;)V

    .line 228
    .line 229
    .line 230
    return-void

    .line 231
    :pswitch_8
    check-cast p1, Lqxc;

    .line 232
    .line 233
    iget-object p0, p0, Louh;->a:Ljava/lang/Object;

    .line 234
    .line 235
    check-cast p0, Lqwy;

    .line 236
    .line 237
    iget-object p0, p0, Lqwy;->a:Lqyi;

    .line 238
    .line 239
    iget-object p0, p0, Lqyi;->b:Landroid/view/View;

    .line 240
    .line 241
    invoke-interface {p1, p0}, Lqxc;->e(Landroid/view/View;)V

    .line 242
    .line 243
    .line 244
    return-void

    .line 245
    :pswitch_9
    check-cast p1, Lqxc;

    .line 246
    .line 247
    iget-object p0, p0, Louh;->a:Ljava/lang/Object;

    .line 248
    .line 249
    check-cast p0, Lqwy;

    .line 250
    .line 251
    iget-object p0, p0, Lqwy;->a:Lqyi;

    .line 252
    .line 253
    iget-object v0, p0, Lqyi;->b:Landroid/view/View;

    .line 254
    .line 255
    iget-object p0, p0, Lqyi;->o:Landroid/animation/Animator;

    .line 256
    .line 257
    invoke-interface {p1, v0}, Lqxc;->i(Landroid/view/View;)V

    .line 258
    .line 259
    .line 260
    return-void

    .line 261
    :pswitch_a
    check-cast p1, Loyr;

    .line 262
    .line 263
    iget-object p0, p0, Louh;->a:Ljava/lang/Object;

    .line 264
    .line 265
    check-cast p0, Lqvg;

    .line 266
    .line 267
    iput-boolean v5, p0, Lqvg;->i:Z

    .line 268
    .line 269
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 270
    .line 271
    .line 272
    move-result-object v0

    .line 273
    invoke-virtual {v0}, Lj$/time/Instant;->toEpochMilli()J

    .line 274
    .line 275
    .line 276
    move-result-wide v0

    .line 277
    iget-object v2, p0, Lqvg;->g:Lj$/time/Duration;

    .line 278
    .line 279
    if-eqz v2, :cond_4

    .line 280
    .line 281
    invoke-static {v0, v1}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 282
    .line 283
    .line 284
    move-result-object v3

    .line 285
    invoke-virtual {v3, v2}, Lj$/time/Duration;->minus(Lj$/time/Duration;)Lj$/time/Duration;

    .line 286
    .line 287
    .line 288
    move-result-object v2

    .line 289
    sget-object v3, Lqvg;->d:Lomh;

    .line 290
    .line 291
    invoke-interface {v3}, Lomh;->g()Ljava/lang/Object;

    .line 292
    .line 293
    .line 294
    move-result-object v3

    .line 295
    check-cast v3, Ljava/lang/Long;

    .line 296
    .line 297
    invoke-virtual {v3}, Ljava/lang/Long;->longValue()J

    .line 298
    .line 299
    .line 300
    move-result-wide v6

    .line 301
    invoke-static {v6, v7}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 302
    .line 303
    .line 304
    move-result-object v3

    .line 305
    invoke-virtual {v2, v3}, Lj$/time/Duration;->compareTo(Lj$/time/Duration;)I

    .line 306
    .line 307
    .line 308
    move-result v2

    .line 309
    if-ltz v2, :cond_4

    .line 310
    .line 311
    move v2, v5

    .line 312
    goto :goto_0

    .line 313
    :cond_4
    move v2, v4

    .line 314
    :goto_0
    sget-object v3, Loyr;->a:Loyr;

    .line 315
    .line 316
    if-eq p1, v3, :cond_5

    .line 317
    .line 318
    if-nez v2, :cond_9

    .line 319
    .line 320
    :cond_5
    iget-object p1, p0, Lqvg;->e:Lqzm;

    .line 321
    .line 322
    invoke-static {v0, v1}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 323
    .line 324
    .line 325
    move-result-object v0

    .line 326
    invoke-virtual {v0}, Lj$/time/Duration;->toMinutes()J

    .line 327
    .line 328
    .line 329
    move-result-wide v0

    .line 330
    const-string v2, "pk_simulator_banner_last_shown_time"

    .line 331
    .line 332
    invoke-virtual {p1, v2, v0, v1}, Lcgm;->h(Ljava/lang/String;J)V

    .line 333
    .line 334
    .line 335
    const-string v0, "pk_simulator_banner_shown_times_in_interval"

    .line 336
    .line 337
    invoke-virtual {p1, v0, v5}, Lcgm;->b(Ljava/lang/String;I)I

    .line 338
    .line 339
    .line 340
    move-result v1

    .line 341
    add-int/2addr v1, v4

    .line 342
    invoke-virtual {p1, v0, v1}, Lcgm;->g(Ljava/lang/String;I)V

    .line 343
    .line 344
    .line 345
    const-string v0, "pk_simulator_banner_total_shown_times"

    .line 346
    .line 347
    invoke-virtual {p1, v0, v5}, Lcgm;->b(Ljava/lang/String;I)I

    .line 348
    .line 349
    .line 350
    move-result v1

    .line 351
    add-int/2addr v1, v4

    .line 352
    invoke-virtual {p1, v0, v1}, Lcgm;->g(Ljava/lang/String;I)V

    .line 353
    .line 354
    .line 355
    iget-object p0, p0, Lqvg;->f:Lqhw;

    .line 356
    .line 357
    sget-object p1, Lqvs;->a:Lqvs;

    .line 358
    .line 359
    new-array v0, v5, [Ljava/lang/Object;

    .line 360
    .line 361
    invoke-interface {p0, p1, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 362
    .line 363
    .line 364
    return-void

    .line 365
    :pswitch_b
    check-cast p1, Ljava/lang/Throwable;

    .line 366
    .line 367
    sget-object v0, Lqro;->a:Lxhg;

    .line 368
    .line 369
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 370
    .line 371
    .line 372
    move-result-object v0

    .line 373
    check-cast v0, Lxhd;

    .line 374
    .line 375
    invoke-interface {v0, p1}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 376
    .line 377
    .line 378
    move-result-object p1

    .line 379
    check-cast p1, Lxhd;

    .line 380
    .line 381
    const-string v0, "initializeInternal"

    .line 382
    .line 383
    const/16 v1, 0xe4

    .line 384
    .line 385
    invoke-interface {p1, v3, v0, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 386
    .line 387
    .line 388
    move-result-object p1

    .line 389
    check-cast p1, Lxhd;

    .line 390
    .line 391
    iget-object p0, p0, Louh;->a:Ljava/lang/Object;

    .line 392
    .line 393
    check-cast p0, Lqro;

    .line 394
    .line 395
    iget-object p0, p0, Lqro;->f:Lqrz;

    .line 396
    .line 397
    const-string v0, "%s: Failed to initialize GFV loader"

    .line 398
    .line 399
    iget-object p0, p0, Lqrz;->a:Ljava/lang/String;

    .line 400
    .line 401
    invoke-interface {p1, v0, p0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 402
    .line 403
    .line 404
    return-void

    .line 405
    :pswitch_c
    check-cast p1, Ljava/lang/Throwable;

    .line 406
    .line 407
    sget-object v0, Lqro;->a:Lxhg;

    .line 408
    .line 409
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 410
    .line 411
    .line 412
    move-result-object v0

    .line 413
    check-cast v0, Lxhd;

    .line 414
    .line 415
    invoke-interface {v0, p1}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 416
    .line 417
    .line 418
    move-result-object p1

    .line 419
    check-cast p1, Lxhd;

    .line 420
    .line 421
    const-string v0, "initialize"

    .line 422
    .line 423
    const/16 v1, 0x113

    .line 424
    .line 425
    invoke-interface {p1, v3, v0, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 426
    .line 427
    .line 428
    move-result-object p1

    .line 429
    check-cast p1, Lxhd;

    .line 430
    .line 431
    iget-object p0, p0, Louh;->a:Ljava/lang/Object;

    .line 432
    .line 433
    check-cast p0, Lqro;

    .line 434
    .line 435
    iget-object p0, p0, Lqro;->f:Lqrz;

    .line 436
    .line 437
    const-string v0, "%s: Failed to initialize"

    .line 438
    .line 439
    iget-object p0, p0, Lqrz;->a:Ljava/lang/String;

    .line 440
    .line 441
    invoke-interface {p1, v0, p0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 442
    .line 443
    .line 444
    return-void

    .line 445
    :pswitch_d
    check-cast p1, Loyr;

    .line 446
    .line 447
    iget-object p0, p0, Louh;->a:Ljava/lang/Object;

    .line 448
    .line 449
    check-cast p0, Lqpa;

    .line 450
    .line 451
    iput-boolean v5, p0, Lqpa;->g:Z

    .line 452
    .line 453
    iget-object v0, p0, Lqpa;->e:Lj$/time/Duration;

    .line 454
    .line 455
    if-eqz v0, :cond_6

    .line 456
    .line 457
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 458
    .line 459
    .line 460
    move-result-object v1

    .line 461
    invoke-virtual {v1}, Lj$/time/Instant;->toEpochMilli()J

    .line 462
    .line 463
    .line 464
    move-result-wide v1

    .line 465
    invoke-static {v1, v2}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 466
    .line 467
    .line 468
    move-result-object v1

    .line 469
    invoke-virtual {v1, v0}, Lj$/time/Duration;->minus(Lj$/time/Duration;)Lj$/time/Duration;

    .line 470
    .line 471
    .line 472
    move-result-object v0

    .line 473
    sget-object v1, Lqpb;->c:Lomh;

    .line 474
    .line 475
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 476
    .line 477
    .line 478
    move-result-object v1

    .line 479
    check-cast v1, Ljava/lang/Long;

    .line 480
    .line 481
    invoke-virtual {v1}, Ljava/lang/Long;->longValue()J

    .line 482
    .line 483
    .line 484
    move-result-wide v1

    .line 485
    invoke-static {v1, v2}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 486
    .line 487
    .line 488
    move-result-object v1

    .line 489
    invoke-virtual {v0, v1}, Lj$/time/Duration;->compareTo(Lj$/time/Duration;)I

    .line 490
    .line 491
    .line 492
    move-result v0

    .line 493
    if-ltz v0, :cond_6

    .line 494
    .line 495
    move v0, v5

    .line 496
    goto :goto_1

    .line 497
    :cond_6
    move v0, v4

    .line 498
    :goto_1
    sget-object v1, Loyr;->a:Loyr;

    .line 499
    .line 500
    if-eq p1, v1, :cond_7

    .line 501
    .line 502
    if-nez v0, :cond_9

    .line 503
    .line 504
    :cond_7
    iget-object p1, p0, Lqpa;->c:Lqzm;

    .line 505
    .line 506
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 507
    .line 508
    .line 509
    move-result-object v0

    .line 510
    invoke-virtual {v0}, Lj$/time/Instant;->toEpochMilli()J

    .line 511
    .line 512
    .line 513
    move-result-wide v0

    .line 514
    invoke-static {v0, v1}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 515
    .line 516
    .line 517
    move-result-object v0

    .line 518
    invoke-virtual {v0}, Lj$/time/Duration;->toMinutes()J

    .line 519
    .line 520
    .line 521
    move-result-wide v0

    .line 522
    const-string v2, "font_size_banner_last_shown_time"

    .line 523
    .line 524
    invoke-virtual {p1, v2, v0, v1}, Lcgm;->h(Ljava/lang/String;J)V

    .line 525
    .line 526
    .line 527
    iget-object p1, p0, Lqpa;->c:Lqzm;

    .line 528
    .line 529
    const-string v0, "font_size_emoji_scaling_banner_shown_times"

    .line 530
    .line 531
    invoke-virtual {p1, v0, v5}, Lcgm;->b(Ljava/lang/String;I)I

    .line 532
    .line 533
    .line 534
    move-result v1

    .line 535
    add-int/2addr v1, v4

    .line 536
    invoke-virtual {p1, v0, v1}, Lcgm;->g(Ljava/lang/String;I)V

    .line 537
    .line 538
    .line 539
    iget-object p1, p0, Lqpa;->c:Lqzm;

    .line 540
    .line 541
    iget v0, p0, Lqpa;->f:F

    .line 542
    .line 543
    const-string v1, "font_size_banner_last_checking_font_scale"

    .line 544
    .line 545
    invoke-virtual {p1, v1, v0}, Lqzm;->W(Ljava/lang/String;F)V

    .line 546
    .line 547
    .line 548
    iget-object p1, p0, Lqpa;->d:Lqhw;

    .line 549
    .line 550
    sget-object v0, Lqow;->a:Lqow;

    .line 551
    .line 552
    invoke-virtual {p0}, Lqpa;->e()I

    .line 553
    .line 554
    .line 555
    move-result p0

    .line 556
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 557
    .line 558
    .line 559
    move-result-object p0

    .line 560
    new-array v1, v4, [Ljava/lang/Object;

    .line 561
    .line 562
    aput-object p0, v1, v5

    .line 563
    .line 564
    invoke-interface {p1, v0, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 565
    .line 566
    .line 567
    goto :goto_3

    .line 568
    :pswitch_e
    check-cast p1, Lpsv;

    .line 569
    .line 570
    iget-object p0, p0, Louh;->a:Ljava/lang/Object;

    .line 571
    .line 572
    check-cast p0, Landroid/view/View;

    .line 573
    .line 574
    invoke-interface {p1, p0}, Lpsv;->v(Landroid/view/View;)V

    .line 575
    .line 576
    .line 577
    invoke-interface {p1}, Lpsv;->x()Z

    .line 578
    .line 579
    .line 580
    move-result p0

    .line 581
    if-eqz p0, :cond_9

    .line 582
    .line 583
    invoke-interface {p1}, Lpsv;->t()V

    .line 584
    .line 585
    .line 586
    goto :goto_3

    .line 587
    :pswitch_f
    check-cast p1, Lqye;

    .line 588
    .line 589
    sget v0, Lpta;->ae:I

    .line 590
    .line 591
    iget-object p0, p0, Louh;->a:Ljava/lang/Object;

    .line 592
    .line 593
    check-cast p0, Landroid/view/View;

    .line 594
    .line 595
    invoke-virtual {p1, p0}, Lqye;->e(Landroid/view/View;)V

    .line 596
    .line 597
    .line 598
    goto :goto_3

    .line 599
    :pswitch_10
    check-cast p1, Landroid/view/inputmethod/CursorAnchorInfo;

    .line 600
    .line 601
    iget-object p0, p0, Louh;->a:Ljava/lang/Object;

    .line 602
    .line 603
    check-cast p0, Lpki;

    .line 604
    .line 605
    invoke-virtual {p0, p1}, Lpki;->onUpdateCursorAnchorInfo(Landroid/view/inputmethod/CursorAnchorInfo;)V

    .line 606
    .line 607
    .line 608
    goto :goto_3

    .line 609
    :pswitch_11
    check-cast p1, Ljava/lang/Throwable;

    .line 610
    .line 611
    iget-object p0, p0, Louh;->a:Ljava/lang/Object;

    .line 612
    .line 613
    invoke-interface {p0, p1}, Ljava/util/Deque;->push(Ljava/lang/Object;)V

    .line 614
    .line 615
    .line 616
    goto :goto_3

    .line 617
    :pswitch_12
    check-cast p1, Ljava/lang/String;

    .line 618
    .line 619
    iget-object p0, p0, Louh;->a:Ljava/lang/Object;

    .line 620
    .line 621
    check-cast p0, Lwys;

    .line 622
    .line 623
    invoke-virtual {p0, p1}, Lwys;->h(Ljava/lang/Object;)V

    .line 624
    .line 625
    .line 626
    goto :goto_3

    .line 627
    :pswitch_13
    check-cast p1, Lema;

    .line 628
    .line 629
    sget-object v0, Lcom/google/android/libraries/inputmethod/genai/conversational/ConversationalRewritePrompterImpl;->a:Lxhg;

    .line 630
    .line 631
    iget v0, p1, Lema;->b:I

    .line 632
    .line 633
    const/4 v1, 0x2

    .line 634
    if-ne v0, v1, :cond_8

    .line 635
    .line 636
    iget-object p1, p1, Lema;->c:Ljava/lang/Object;

    .line 637
    .line 638
    check-cast p1, Ljava/lang/String;

    .line 639
    .line 640
    goto :goto_2

    .line 641
    :cond_8
    const-string p1, ""

    .line 642
    .line 643
    :goto_2
    iget-object p0, p0, Louh;->a:Ljava/lang/Object;

    .line 644
    .line 645
    check-cast p0, Ljava/lang/StringBuilder;

    .line 646
    .line 647
    invoke-virtual {p0, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 648
    .line 649
    .line 650
    :cond_9
    :goto_3
    return-void

    .line 651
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
    iget v0, p0, Louh;->$cid:I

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
