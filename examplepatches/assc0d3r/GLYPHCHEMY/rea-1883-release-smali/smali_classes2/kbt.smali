.class public final synthetic Lkbt;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/Comparator;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Lkbt;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lkbt;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method

.method public constructor <init>(Ljava/lang/Object;I[B)V
    .locals 0

    .line 9
    iput p2, p0, Lkbt;->$cid:I

    iput-object p1, p0, Lkbt;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public final compare(Ljava/lang/Object;Ljava/lang/Object;)I
    .locals 4

    .line 1
    iget v0, p0, Lkbt;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const v2, 0x7fffffff

    .line 5
    .line 6
    .line 7
    const/4 v3, -0x1

    .line 8
    packed-switch v0, :pswitch_data_0

    .line 9
    .line 10
    .line 11
    check-cast p1, Lcom/google/android/material/button/MaterialButton;

    .line 12
    .line 13
    check-cast p2, Lcom/google/android/material/button/MaterialButton;

    .line 14
    .line 15
    iget-boolean v0, p1, Lcom/google/android/material/button/MaterialButton;->h:Z

    .line 16
    .line 17
    invoke-static {v0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    iget-boolean v1, p2, Lcom/google/android/material/button/MaterialButton;->h:Z

    .line 22
    .line 23
    invoke-static {v1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 24
    .line 25
    .line 26
    move-result-object v1

    .line 27
    invoke-virtual {v0, v1}, Ljava/lang/Boolean;->compareTo(Ljava/lang/Boolean;)I

    .line 28
    .line 29
    .line 30
    move-result v1

    .line 31
    if-eqz v1, :cond_b

    .line 32
    .line 33
    return v1

    .line 34
    :pswitch_0
    check-cast p1, Ljava/util/Locale;

    .line 35
    .line 36
    iget-object p0, p0, Lkbt;->a:Ljava/lang/Object;

    .line 37
    .line 38
    invoke-interface {p0, p1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 39
    .line 40
    .line 41
    move-result-object p1

    .line 42
    check-cast p1, Ljava/lang/Integer;

    .line 43
    .line 44
    check-cast p2, Ljava/util/Locale;

    .line 45
    .line 46
    invoke-interface {p0, p2}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 47
    .line 48
    .line 49
    move-result-object p0

    .line 50
    check-cast p0, Ljava/lang/Integer;

    .line 51
    .line 52
    invoke-static {p1, p0}, Lzws;->K(Ljava/lang/Comparable;Ljava/lang/Comparable;)I

    .line 53
    .line 54
    .line 55
    move-result v1

    .line 56
    return v1

    .line 57
    :pswitch_1
    check-cast p1, Ljava/lang/Integer;

    .line 58
    .line 59
    check-cast p2, Ljava/lang/Integer;

    .line 60
    .line 61
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 62
    .line 63
    .line 64
    move-result p1

    .line 65
    iget-object p0, p0, Lkbt;->a:Ljava/lang/Object;

    .line 66
    .line 67
    check-cast p0, Lqlx;

    .line 68
    .line 69
    iget-object p0, p0, Lqlx;->f:Ljava/util/ArrayList;

    .line 70
    .line 71
    invoke-virtual {p0, p1}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 72
    .line 73
    .line 74
    move-result-object p1

    .line 75
    check-cast p1, Ljava/lang/Float;

    .line 76
    .line 77
    invoke-virtual {p1}, Ljava/lang/Float;->floatValue()F

    .line 78
    .line 79
    .line 80
    move-result p1

    .line 81
    invoke-virtual {p2}, Ljava/lang/Integer;->intValue()I

    .line 82
    .line 83
    .line 84
    move-result p2

    .line 85
    invoke-virtual {p0, p2}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 86
    .line 87
    .line 88
    move-result-object p0

    .line 89
    check-cast p0, Ljava/lang/Float;

    .line 90
    .line 91
    invoke-virtual {p0}, Ljava/lang/Float;->floatValue()F

    .line 92
    .line 93
    .line 94
    move-result p0

    .line 95
    sub-float/2addr p1, p0

    .line 96
    const/4 p0, 0x0

    .line 97
    invoke-static {p0, p1}, Ljava/lang/Float;->compare(FF)I

    .line 98
    .line 99
    .line 100
    move-result v1

    .line 101
    return v1

    .line 102
    :pswitch_2
    iget-object p0, p0, Lkbt;->a:Ljava/lang/Object;

    .line 103
    .line 104
    invoke-interface {p0, p1, p2}, Ljava/util/Comparator;->compare(Ljava/lang/Object;Ljava/lang/Object;)I

    .line 105
    .line 106
    .line 107
    move-result v1

    .line 108
    if-nez v1, :cond_c

    .line 109
    .line 110
    check-cast p2, Lomh;

    .line 111
    .line 112
    invoke-interface {p2}, Lomh;->a()I

    .line 113
    .line 114
    .line 115
    move-result p0

    .line 116
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 117
    .line 118
    .line 119
    move-result-object p0

    .line 120
    check-cast p1, Lomh;

    .line 121
    .line 122
    invoke-interface {p1}, Lomh;->a()I

    .line 123
    .line 124
    .line 125
    move-result p1

    .line 126
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 127
    .line 128
    .line 129
    move-result-object p1

    .line 130
    invoke-static {p0, p1}, Lzws;->K(Ljava/lang/Comparable;Ljava/lang/Comparable;)I

    .line 131
    .line 132
    .line 133
    move-result v1

    .line 134
    return v1

    .line 135
    :pswitch_3
    iget-object p0, p0, Lkbt;->a:Ljava/lang/Object;

    .line 136
    .line 137
    invoke-interface {p0, p1, p2}, Ljava/util/Comparator;->compare(Ljava/lang/Object;Ljava/lang/Object;)I

    .line 138
    .line 139
    .line 140
    move-result v1

    .line 141
    if-nez v1, :cond_c

    .line 142
    .line 143
    check-cast p1, Lomh;

    .line 144
    .line 145
    invoke-interface {p1}, Lomh;->h()Ljava/lang/String;

    .line 146
    .line 147
    .line 148
    move-result-object p0

    .line 149
    check-cast p2, Lomh;

    .line 150
    .line 151
    invoke-interface {p2}, Lomh;->h()Ljava/lang/String;

    .line 152
    .line 153
    .line 154
    move-result-object p1

    .line 155
    invoke-static {p0, p1}, Lzws;->K(Ljava/lang/Comparable;Ljava/lang/Comparable;)I

    .line 156
    .line 157
    .line 158
    move-result v1

    .line 159
    return v1

    .line 160
    :pswitch_4
    check-cast p1, Lnur;

    .line 161
    .line 162
    iget-object v0, p1, Lnur;->a:Ljava/lang/String;

    .line 163
    .line 164
    iget-object p1, p1, Lnur;->b:Ljava/lang/String;

    .line 165
    .line 166
    check-cast p2, Lnur;

    .line 167
    .line 168
    sget-object v2, Lnva;->a:Lxhg;

    .line 169
    .line 170
    invoke-static {v0, p1}, Landroid/util/Pair;->create(Ljava/lang/Object;Ljava/lang/Object;)Landroid/util/Pair;

    .line 171
    .line 172
    .line 173
    move-result-object p1

    .line 174
    iget-object p0, p0, Lkbt;->a:Ljava/lang/Object;

    .line 175
    .line 176
    check-cast p0, Lwze;

    .line 177
    .line 178
    invoke-virtual {p0, p1}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 179
    .line 180
    .line 181
    move-result-object p1

    .line 182
    check-cast p1, Ljava/lang/Integer;

    .line 183
    .line 184
    iget-object v0, p2, Lnur;->a:Ljava/lang/String;

    .line 185
    .line 186
    iget-object p2, p2, Lnur;->b:Ljava/lang/String;

    .line 187
    .line 188
    invoke-static {v0, p2}, Landroid/util/Pair;->create(Ljava/lang/Object;Ljava/lang/Object;)Landroid/util/Pair;

    .line 189
    .line 190
    .line 191
    move-result-object p2

    .line 192
    invoke-virtual {p0, p2}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 193
    .line 194
    .line 195
    move-result-object p0

    .line 196
    check-cast p0, Ljava/lang/Integer;

    .line 197
    .line 198
    if-nez p1, :cond_0

    .line 199
    .line 200
    if-eqz p0, :cond_c

    .line 201
    .line 202
    const/4 v1, 0x1

    .line 203
    return v1

    .line 204
    :cond_0
    if-nez p0, :cond_1

    .line 205
    .line 206
    move v1, v3

    .line 207
    return v1

    .line 208
    :cond_1
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 209
    .line 210
    .line 211
    move-result p1

    .line 212
    invoke-virtual {p0}, Ljava/lang/Integer;->intValue()I

    .line 213
    .line 214
    .line 215
    move-result p0

    .line 216
    goto :goto_0

    .line 217
    :pswitch_5
    check-cast p1, Lozf;

    .line 218
    .line 219
    check-cast p2, Lozf;

    .line 220
    .line 221
    invoke-static {p1}, Lnsx;->f(Lozf;)Lwyx;

    .line 222
    .line 223
    .line 224
    move-result-object p1

    .line 225
    invoke-static {p2}, Lnsx;->f(Lozf;)Lwyx;

    .line 226
    .line 227
    .line 228
    move-result-object p2

    .line 229
    invoke-static {p1}, Lpjh;->aW(Ljava/util/List;)Ljava/lang/Object;

    .line 230
    .line 231
    .line 232
    move-result-object p1

    .line 233
    check-cast p1, Ljava/lang/String;

    .line 234
    .line 235
    invoke-static {p2}, Lpjh;->aW(Ljava/util/List;)Ljava/lang/Object;

    .line 236
    .line 237
    .line 238
    move-result-object p2

    .line 239
    check-cast p2, Ljava/lang/String;

    .line 240
    .line 241
    if-eqz p1, :cond_c

    .line 242
    .line 243
    if-eqz p2, :cond_c

    .line 244
    .line 245
    iget-object p0, p0, Lkbt;->a:Ljava/lang/Object;

    .line 246
    .line 247
    check-cast p0, Lwze;

    .line 248
    .line 249
    invoke-virtual {p0, p1}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 250
    .line 251
    .line 252
    move-result-object p1

    .line 253
    check-cast p1, Ljava/lang/Integer;

    .line 254
    .line 255
    invoke-virtual {p0, p2}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 256
    .line 257
    .line 258
    move-result-object p0

    .line 259
    check-cast p0, Ljava/lang/Integer;

    .line 260
    .line 261
    if-eqz p1, :cond_c

    .line 262
    .line 263
    if-eqz p0, :cond_c

    .line 264
    .line 265
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 266
    .line 267
    .line 268
    move-result p1

    .line 269
    invoke-virtual {p0}, Ljava/lang/Integer;->intValue()I

    .line 270
    .line 271
    .line 272
    move-result p0

    .line 273
    :goto_0
    sub-int v1, p1, p0

    .line 274
    .line 275
    return v1

    .line 276
    :pswitch_6
    check-cast p1, Ljava/lang/String;

    .line 277
    .line 278
    check-cast p2, Ljava/lang/String;

    .line 279
    .line 280
    iget-object p0, p0, Lkbt;->a:Ljava/lang/Object;

    .line 281
    .line 282
    const-wide/16 v0, 0x0

    .line 283
    .line 284
    invoke-static {v0, v1}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 285
    .line 286
    .line 287
    move-result-object v0

    .line 288
    invoke-static {p0, p1, v0}, Lj$/util/Map$-EL;->getOrDefault(Ljava/util/Map;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 289
    .line 290
    .line 291
    move-result-object p1

    .line 292
    check-cast p1, Ljava/lang/Long;

    .line 293
    .line 294
    invoke-virtual {p1}, Ljava/lang/Long;->longValue()J

    .line 295
    .line 296
    .line 297
    move-result-wide v1

    .line 298
    invoke-static {p0, p2, v0}, Lj$/util/Map$-EL;->getOrDefault(Ljava/util/Map;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 299
    .line 300
    .line 301
    move-result-object p0

    .line 302
    check-cast p0, Ljava/lang/Long;

    .line 303
    .line 304
    invoke-virtual {p0}, Ljava/lang/Long;->longValue()J

    .line 305
    .line 306
    .line 307
    move-result-wide p0

    .line 308
    invoke-static {p0, p1, v1, v2}, Ljava/lang/Long;->compare(JJ)I

    .line 309
    .line 310
    .line 311
    move-result v1

    .line 312
    return v1

    .line 313
    :pswitch_7
    check-cast p1, Landroid/os/UserHandle;

    .line 314
    .line 315
    check-cast p2, Landroid/os/UserHandle;

    .line 316
    .line 317
    iget-object p0, p0, Lkbt;->a:Ljava/lang/Object;

    .line 318
    .line 319
    check-cast p0, Landroid/os/UserManager;

    .line 320
    .line 321
    invoke-virtual {p0, p1}, Landroid/os/UserManager;->getSerialNumberForUser(Landroid/os/UserHandle;)J

    .line 322
    .line 323
    .line 324
    move-result-wide v0

    .line 325
    invoke-virtual {p0, p2}, Landroid/os/UserManager;->getSerialNumberForUser(Landroid/os/UserHandle;)J

    .line 326
    .line 327
    .line 328
    move-result-wide p0

    .line 329
    sub-long/2addr v0, p0

    .line 330
    long-to-int v1, v0

    .line 331
    return v1

    .line 332
    :pswitch_8
    check-cast p1, Lkbl;

    .line 333
    .line 334
    check-cast p2, Lkbl;

    .line 335
    .line 336
    iget-object p0, p0, Lkbt;->a:Ljava/lang/Object;

    .line 337
    .line 338
    check-cast p0, Lhec;

    .line 339
    .line 340
    invoke-virtual {p0}, Lhec;->B()Landroid/content/Context;

    .line 341
    .line 342
    .line 343
    move-result-object v0

    .line 344
    invoke-interface {p1, v0}, Lkbl;->d(Landroid/content/Context;)Lkbh;

    .line 345
    .line 346
    .line 347
    move-result-object p1

    .line 348
    iget-object p1, p1, Lkbh;->b:Ljava/lang/String;

    .line 349
    .line 350
    invoke-static {p1}, Lkcb;->G(Ljava/lang/String;)I

    .line 351
    .line 352
    .line 353
    move-result p1

    .line 354
    invoke-virtual {p0}, Lhec;->B()Landroid/content/Context;

    .line 355
    .line 356
    .line 357
    move-result-object p0

    .line 358
    invoke-interface {p2, p0}, Lkbl;->d(Landroid/content/Context;)Lkbh;

    .line 359
    .line 360
    .line 361
    move-result-object p0

    .line 362
    iget-object p0, p0, Lkbh;->b:Ljava/lang/String;

    .line 363
    .line 364
    invoke-static {p0}, Lkcb;->G(Ljava/lang/String;)I

    .line 365
    .line 366
    .line 367
    move-result p0

    .line 368
    invoke-static {p0, p1}, Ljava/lang/Integer;->compare(II)I

    .line 369
    .line 370
    .line 371
    move-result v1

    .line 372
    return v1

    .line 373
    :pswitch_9
    check-cast p1, Lmvd;

    .line 374
    .line 375
    iget-object p1, p1, Lmvd;->b:Ljava/lang/String;

    .line 376
    .line 377
    iget-object p0, p0, Lkbt;->a:Ljava/lang/Object;

    .line 378
    .line 379
    check-cast p2, Lmvd;

    .line 380
    .line 381
    sget v0, Lkbv;->e:I

    .line 382
    .line 383
    check-cast p0, Lwyx;

    .line 384
    .line 385
    invoke-virtual {p0, p1}, Lwyx;->indexOf(Ljava/lang/Object;)I

    .line 386
    .line 387
    .line 388
    move-result p1

    .line 389
    iget-object p2, p2, Lmvd;->b:Ljava/lang/String;

    .line 390
    .line 391
    invoke-virtual {p0, p2}, Lwyx;->indexOf(Ljava/lang/Object;)I

    .line 392
    .line 393
    .line 394
    move-result p0

    .line 395
    if-ne p1, v3, :cond_2

    .line 396
    .line 397
    move p1, v2

    .line 398
    :cond_2
    if-eq p0, v3, :cond_3

    .line 399
    .line 400
    move v2, p0

    .line 401
    :cond_3
    invoke-static {p1, v2}, Ljava/lang/Integer;->compare(II)I

    .line 402
    .line 403
    .line 404
    move-result v1

    .line 405
    return v1

    .line 406
    :pswitch_a
    check-cast p1, Laif;

    .line 407
    .line 408
    iget-object p1, p1, Laif;->n:Ljava/util/List;

    .line 409
    .line 410
    invoke-interface {p1}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 411
    .line 412
    .line 413
    move-result-object p1

    .line 414
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 415
    .line 416
    .line 417
    move-result v0

    .line 418
    if-eqz v0, :cond_8

    .line 419
    .line 420
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 421
    .line 422
    .line 423
    move-result-object v0

    .line 424
    check-cast v0, Lzt;

    .line 425
    .line 426
    iget-object p0, p0, Lkbt;->a:Ljava/lang/Object;

    .line 427
    .line 428
    check-cast p0, Laih;

    .line 429
    .line 430
    iget-object p0, p0, Laih;->m:Ljava/util/List;

    .line 431
    .line 432
    invoke-interface {p0, v0}, Ljava/util/List;->indexOf(Ljava/lang/Object;)I

    .line 433
    .line 434
    .line 435
    move-result v0

    .line 436
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 437
    .line 438
    .line 439
    move-result-object v0

    .line 440
    :goto_1
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 441
    .line 442
    .line 443
    move-result v1

    .line 444
    if-eqz v1, :cond_5

    .line 445
    .line 446
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 447
    .line 448
    .line 449
    move-result-object v1

    .line 450
    check-cast v1, Lzt;

    .line 451
    .line 452
    invoke-interface {p0, v1}, Ljava/util/List;->indexOf(Ljava/lang/Object;)I

    .line 453
    .line 454
    .line 455
    move-result v1

    .line 456
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 457
    .line 458
    .line 459
    move-result-object v1

    .line 460
    invoke-interface {v0, v1}, Ljava/lang/Comparable;->compareTo(Ljava/lang/Object;)I

    .line 461
    .line 462
    .line 463
    move-result v2

    .line 464
    if-lez v2, :cond_4

    .line 465
    .line 466
    move-object v0, v1

    .line 467
    :cond_4
    goto :goto_1

    .line 468
    :cond_5
    check-cast p2, Laif;

    .line 469
    .line 470
    iget-object p1, p2, Laif;->n:Ljava/util/List;

    .line 471
    .line 472
    invoke-interface {p1}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 473
    .line 474
    .line 475
    move-result-object p1

    .line 476
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 477
    .line 478
    .line 479
    move-result p2

    .line 480
    if-eqz p2, :cond_8

    .line 481
    .line 482
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 483
    .line 484
    .line 485
    move-result-object p2

    .line 486
    check-cast p2, Lzt;

    .line 487
    .line 488
    invoke-interface {p0, p2}, Ljava/util/List;->indexOf(Ljava/lang/Object;)I

    .line 489
    .line 490
    .line 491
    move-result p2

    .line 492
    invoke-static {p2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 493
    .line 494
    .line 495
    move-result-object p2

    .line 496
    :goto_2
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 497
    .line 498
    .line 499
    move-result v1

    .line 500
    if-eqz v1, :cond_7

    .line 501
    .line 502
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 503
    .line 504
    .line 505
    move-result-object v1

    .line 506
    check-cast v1, Lzt;

    .line 507
    .line 508
    invoke-interface {p0, v1}, Ljava/util/List;->indexOf(Ljava/lang/Object;)I

    .line 509
    .line 510
    .line 511
    move-result v1

    .line 512
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 513
    .line 514
    .line 515
    move-result-object v1

    .line 516
    invoke-interface {p2, v1}, Ljava/lang/Comparable;->compareTo(Ljava/lang/Object;)I

    .line 517
    .line 518
    .line 519
    move-result v2

    .line 520
    if-lez v2, :cond_6

    .line 521
    .line 522
    move-object p2, v1

    .line 523
    :cond_6
    goto :goto_2

    .line 524
    :cond_7
    invoke-static {v0, p2}, Lzws;->K(Ljava/lang/Comparable;Ljava/lang/Comparable;)I

    .line 525
    .line 526
    .line 527
    move-result v1

    .line 528
    goto :goto_3

    .line 529
    :cond_8
    new-instance p0, Ljava/util/NoSuchElementException;

    .line 530
    .line 531
    invoke-direct {p0}, Ljava/util/NoSuchElementException;-><init>()V

    .line 532
    .line 533
    .line 534
    throw p0

    .line 535
    :pswitch_b
    check-cast p1, Ljava/lang/String;

    .line 536
    .line 537
    check-cast p2, Ljava/lang/String;

    .line 538
    .line 539
    sget v0, Lkbv;->e:I

    .line 540
    .line 541
    iget-object p0, p0, Lkbt;->a:Ljava/lang/Object;

    .line 542
    .line 543
    check-cast p0, Lwyx;

    .line 544
    .line 545
    invoke-virtual {p0, p1}, Lwyx;->indexOf(Ljava/lang/Object;)I

    .line 546
    .line 547
    .line 548
    move-result p1

    .line 549
    invoke-virtual {p0, p2}, Lwyx;->indexOf(Ljava/lang/Object;)I

    .line 550
    .line 551
    .line 552
    move-result p0

    .line 553
    if-ne p1, v3, :cond_9

    .line 554
    .line 555
    move p1, v2

    .line 556
    :cond_9
    if-eq p0, v3, :cond_a

    .line 557
    .line 558
    move v2, p0

    .line 559
    :cond_a
    invoke-static {p1, v2}, Ljava/lang/Integer;->compare(II)I

    .line 560
    .line 561
    .line 562
    move-result v1

    .line 563
    goto :goto_3

    .line 564
    :cond_b
    invoke-virtual {p1}, Lcom/google/android/material/button/MaterialButton;->isPressed()Z

    .line 565
    .line 566
    .line 567
    move-result v0

    .line 568
    invoke-static {v0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 569
    .line 570
    .line 571
    move-result-object v0

    .line 572
    invoke-virtual {p2}, Lcom/google/android/material/button/MaterialButton;->isPressed()Z

    .line 573
    .line 574
    .line 575
    move-result v1

    .line 576
    invoke-static {v1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 577
    .line 578
    .line 579
    move-result-object v1

    .line 580
    invoke-virtual {v0, v1}, Ljava/lang/Boolean;->compareTo(Ljava/lang/Boolean;)I

    .line 581
    .line 582
    .line 583
    move-result v1

    .line 584
    if-nez v1, :cond_c

    .line 585
    .line 586
    iget-object p0, p0, Lkbt;->a:Ljava/lang/Object;

    .line 587
    .line 588
    check-cast p0, Lvwg;

    .line 589
    .line 590
    invoke-virtual {p0, p1}, Lvwg;->indexOfChild(Landroid/view/View;)I

    .line 591
    .line 592
    .line 593
    move-result p1

    .line 594
    invoke-virtual {p0, p2}, Lvwg;->indexOfChild(Landroid/view/View;)I

    .line 595
    .line 596
    .line 597
    move-result p0

    .line 598
    invoke-static {p1, p0}, Ljava/lang/Integer;->compare(II)I

    .line 599
    .line 600
    .line 601
    move-result v1

    .line 602
    :cond_c
    :goto_3
    return v1

    .line 603
    :pswitch_data_0
    .packed-switch 0x0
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
