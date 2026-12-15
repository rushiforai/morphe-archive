.class public final synthetic Lfld;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lbms;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Lfld;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lfld;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 5

    .line 1
    iget v0, p0, Lfld;->$cid:I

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
    iget-object p0, p0, Lfld;->a:Ljava/lang/Object;

    .line 9
    .line 10
    check-cast p0, Lspd;

    .line 11
    .line 12
    iget-object p0, p0, Lspd;->b:Lj$/util/Optional;

    .line 13
    .line 14
    check-cast p1, Labmw;

    .line 15
    .line 16
    invoke-static {p0, p1}, Lsoz;->a(Lj$/util/Optional;Labmw;)Labmw;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    return-object p0

    .line 21
    :pswitch_0
    check-cast p1, Laayi;

    .line 22
    .line 23
    iget-object p0, p0, Lfld;->a:Ljava/lang/Object;

    .line 24
    .line 25
    invoke-interface {p0, p1}, Lwqz;->apply(Ljava/lang/Object;)Ljava/lang/Object;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    check-cast p0, Laayi;

    .line 30
    .line 31
    return-object p0

    .line 32
    :pswitch_1
    check-cast p1, Lour;

    .line 33
    .line 34
    iget-object p0, p0, Lfld;->a:Ljava/lang/Object;

    .line 35
    .line 36
    move-object v0, p0

    .line 37
    check-cast v0, Lous;

    .line 38
    .line 39
    iget-object v0, v0, Lous;->c:Ljava/lang/String;

    .line 40
    .line 41
    iget-object v1, p1, Lour;->b:Laaxu;

    .line 42
    .line 43
    invoke-interface {v1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 44
    .line 45
    .line 46
    move-result-object v1

    .line 47
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 48
    .line 49
    .line 50
    move-result v3

    .line 51
    if-eqz v3, :cond_1

    .line 52
    .line 53
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 54
    .line 55
    .line 56
    move-result-object v3

    .line 57
    check-cast v3, Lous;

    .line 58
    .line 59
    iget-object v3, v3, Lous;->c:Ljava/lang/String;

    .line 60
    .line 61
    invoke-virtual {v3, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 62
    .line 63
    .line 64
    move-result v3

    .line 65
    if-eqz v3, :cond_0

    .line 66
    .line 67
    sget-object p0, Lout;->a:Lxhg;

    .line 68
    .line 69
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 70
    .line 71
    .line 72
    move-result-object p0

    .line 73
    check-cast p0, Lxhd;

    .line 74
    .line 75
    const/16 v1, 0x3d

    .line 76
    .line 77
    const-string v2, "SavedWritingInfoProtoStore.java"

    .line 78
    .line 79
    const-string v3, "com/google/android/libraries/inputmethod/genai/conversational/SavedWritingInfoProtoStore"

    .line 80
    .line 81
    const-string v4, "addSavedWritingInfoItem"

    .line 82
    .line 83
    invoke-interface {p0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 84
    .line 85
    .line 86
    move-result-object p0

    .line 87
    check-cast p0, Lxhd;

    .line 88
    .line 89
    const-string v1, "Ignoring duplicate saved writing info item: %s"

    .line 90
    .line 91
    invoke-interface {p0, v1, v0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 92
    .line 93
    .line 94
    goto/16 :goto_3

    .line 95
    .line 96
    :cond_0
    goto :goto_0

    .line 97
    :cond_1
    check-cast p0, Laaxe;

    .line 98
    .line 99
    invoke-virtual {p0}, Laaxe;->q()Laawz;

    .line 100
    .line 101
    .line 102
    move-result-object p0

    .line 103
    invoke-virtual {p0}, Laawz;->O()V

    .line 104
    .line 105
    .line 106
    iget-object v1, p0, Laawz;->b:Laaxe;

    .line 107
    .line 108
    check-cast v1, Lous;

    .line 109
    .line 110
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 111
    .line 112
    .line 113
    iget v3, v1, Lous;->b:I

    .line 114
    .line 115
    or-int/2addr v3, v2

    .line 116
    iput v3, v1, Lous;->b:I

    .line 117
    .line 118
    iput-object v0, v1, Lous;->c:Ljava/lang/String;

    .line 119
    .line 120
    invoke-static {}, Labak;->d()Laazg;

    .line 121
    .line 122
    .line 123
    move-result-object v0

    .line 124
    invoke-virtual {p0}, Laawz;->O()V

    .line 125
    .line 126
    .line 127
    iget-object v1, p0, Laawz;->b:Laaxe;

    .line 128
    .line 129
    check-cast v1, Lous;

    .line 130
    .line 131
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 132
    .line 133
    .line 134
    iput-object v0, v1, Lous;->d:Laazg;

    .line 135
    .line 136
    iget v0, v1, Lous;->b:I

    .line 137
    .line 138
    or-int/lit8 v0, v0, 0x2

    .line 139
    .line 140
    iput v0, v1, Lous;->b:I

    .line 141
    .line 142
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 143
    .line 144
    .line 145
    move-result-object p0

    .line 146
    check-cast p0, Lous;

    .line 147
    .line 148
    invoke-virtual {p1}, Laaxe;->q()Laawz;

    .line 149
    .line 150
    .line 151
    move-result-object p1

    .line 152
    invoke-virtual {p1}, Laawz;->O()V

    .line 153
    .line 154
    .line 155
    iget-object v0, p1, Laawz;->b:Laaxe;

    .line 156
    .line 157
    check-cast v0, Lour;

    .line 158
    .line 159
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 160
    .line 161
    .line 162
    iget-object v1, v0, Lour;->b:Laaxu;

    .line 163
    .line 164
    invoke-interface {v1}, Laaxu;->c()Z

    .line 165
    .line 166
    .line 167
    move-result v2

    .line 168
    if-nez v2, :cond_2

    .line 169
    .line 170
    invoke-static {v1}, Laaxe;->E(Laaxu;)Laaxu;

    .line 171
    .line 172
    .line 173
    move-result-object v1

    .line 174
    iput-object v1, v0, Lour;->b:Laaxu;

    .line 175
    .line 176
    :cond_2
    iget-object v0, v0, Lour;->b:Laaxu;

    .line 177
    .line 178
    invoke-interface {v0, p0}, Laaxu;->add(Ljava/lang/Object;)Z

    .line 179
    .line 180
    .line 181
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 182
    .line 183
    .line 184
    move-result-object p0

    .line 185
    check-cast p0, Lour;

    .line 186
    .line 187
    return-object p0

    .line 188
    :pswitch_2
    check-cast p1, Loei;

    .line 189
    .line 190
    iget-object p0, p0, Lfld;->a:Ljava/lang/Object;

    .line 191
    .line 192
    return-object p0

    .line 193
    :pswitch_3
    check-cast p1, Lmos;

    .line 194
    .line 195
    invoke-virtual {p1}, Laaxe;->q()Laawz;

    .line 196
    .line 197
    .line 198
    move-result-object p1

    .line 199
    :goto_1
    iget-object v0, p0, Lfld;->a:Ljava/lang/Object;

    .line 200
    .line 201
    iget-object v2, p1, Laawz;->b:Laaxe;

    .line 202
    .line 203
    check-cast v2, Lmos;

    .line 204
    .line 205
    iget-object v2, v2, Lmos;->b:Laaxu;

    .line 206
    .line 207
    invoke-interface {v2}, Laaxu;->size()I

    .line 208
    .line 209
    .line 210
    move-result v2

    .line 211
    if-ge v1, v2, :cond_4

    .line 212
    .line 213
    iget-object v2, p1, Laawz;->b:Laaxe;

    .line 214
    .line 215
    check-cast v2, Lmos;

    .line 216
    .line 217
    iget-object v2, v2, Lmos;->b:Laaxu;

    .line 218
    .line 219
    invoke-interface {v2, v1}, Laaxu;->get(I)Ljava/lang/Object;

    .line 220
    .line 221
    .line 222
    move-result-object v2

    .line 223
    check-cast v2, Lmoq;

    .line 224
    .line 225
    iget-object v2, v2, Lmoq;->d:Ljava/lang/String;

    .line 226
    .line 227
    move-object v3, v0

    .line 228
    check-cast v3, Lmoq;

    .line 229
    .line 230
    iget-object v3, v3, Lmoq;->d:Ljava/lang/String;

    .line 231
    .line 232
    invoke-virtual {v2, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 233
    .line 234
    .line 235
    move-result v2

    .line 236
    if-eqz v2, :cond_3

    .line 237
    .line 238
    invoke-virtual {p1}, Laawz;->O()V

    .line 239
    .line 240
    .line 241
    iget-object p0, p1, Laawz;->b:Laaxe;

    .line 242
    .line 243
    check-cast p0, Lmos;

    .line 244
    .line 245
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 246
    .line 247
    .line 248
    invoke-virtual {p0}, Lmos;->b()V

    .line 249
    .line 250
    .line 251
    iget-object p0, p0, Lmos;->b:Laaxu;

    .line 252
    .line 253
    invoke-interface {p0, v1, v0}, Laaxu;->set(ILjava/lang/Object;)Ljava/lang/Object;

    .line 254
    .line 255
    .line 256
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 257
    .line 258
    .line 259
    move-result-object p0

    .line 260
    check-cast p0, Lmos;

    .line 261
    .line 262
    return-object p0

    .line 263
    :cond_3
    add-int/lit8 v1, v1, 0x1

    .line 264
    .line 265
    goto :goto_1

    .line 266
    :cond_4
    invoke-virtual {p1}, Laawz;->O()V

    .line 267
    .line 268
    .line 269
    iget-object p0, p1, Laawz;->b:Laaxe;

    .line 270
    .line 271
    check-cast p0, Lmos;

    .line 272
    .line 273
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 274
    .line 275
    .line 276
    invoke-virtual {p0}, Lmos;->b()V

    .line 277
    .line 278
    .line 279
    iget-object p0, p0, Lmos;->b:Laaxu;

    .line 280
    .line 281
    invoke-interface {p0, v0}, Laaxu;->add(Ljava/lang/Object;)Z

    .line 282
    .line 283
    .line 284
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 285
    .line 286
    .line 287
    move-result-object p0

    .line 288
    check-cast p0, Lmos;

    .line 289
    .line 290
    return-object p0

    .line 291
    :pswitch_4
    check-cast p1, Louo;

    .line 292
    .line 293
    iget-object p0, p0, Lfld;->a:Ljava/lang/Object;

    .line 294
    .line 295
    return-object p0

    .line 296
    :pswitch_5
    check-cast p1, Lhgb;

    .line 297
    .line 298
    move v0, v1

    .line 299
    :goto_2
    iget-object v2, p1, Lhgb;->b:Laaxu;

    .line 300
    .line 301
    invoke-interface {v2}, Laaxu;->size()I

    .line 302
    .line 303
    .line 304
    move-result v2

    .line 305
    if-ge v0, v2, :cond_7

    .line 306
    .line 307
    iget-object v2, p1, Lhgb;->b:Laaxu;

    .line 308
    .line 309
    invoke-interface {v2, v0}, Laaxu;->get(I)Ljava/lang/Object;

    .line 310
    .line 311
    .line 312
    move-result-object v2

    .line 313
    check-cast v2, Lhga;

    .line 314
    .line 315
    iget v3, v2, Lhga;->c:I

    .line 316
    .line 317
    invoke-static {v3}, Lhfz;->b(I)Lhfz;

    .line 318
    .line 319
    .line 320
    move-result-object v3

    .line 321
    if-nez v3, :cond_5

    .line 322
    .line 323
    sget-object v3, Lhfz;->a:Lhfz;

    .line 324
    .line 325
    :cond_5
    iget-object v4, p0, Lfld;->a:Ljava/lang/Object;

    .line 326
    .line 327
    invoke-virtual {v3, v4}, Lhfz;->equals(Ljava/lang/Object;)Z

    .line 328
    .line 329
    .line 330
    move-result v3

    .line 331
    if-eqz v3, :cond_6

    .line 332
    .line 333
    invoke-virtual {p1}, Laaxe;->q()Laawz;

    .line 334
    .line 335
    .line 336
    move-result-object p0

    .line 337
    invoke-virtual {p0, v0}, Laawz;->ac(I)V

    .line 338
    .line 339
    .line 340
    invoke-virtual {v2}, Laaxe;->q()Laawz;

    .line 341
    .line 342
    .line 343
    move-result-object p1

    .line 344
    invoke-virtual {p1}, Laawz;->O()V

    .line 345
    .line 346
    .line 347
    iget-object v0, p1, Laawz;->b:Laaxe;

    .line 348
    .line 349
    check-cast v0, Lhga;

    .line 350
    .line 351
    iget v2, v0, Lhga;->b:I

    .line 352
    .line 353
    or-int/lit8 v2, v2, 0x10

    .line 354
    .line 355
    iput v2, v0, Lhga;->b:I

    .line 356
    .line 357
    iput v1, v0, Lhga;->f:I

    .line 358
    .line 359
    invoke-virtual {p1}, Laawz;->O()V

    .line 360
    .line 361
    .line 362
    iget-object v0, p1, Laawz;->b:Laaxe;

    .line 363
    .line 364
    check-cast v0, Lhga;

    .line 365
    .line 366
    iget v2, v0, Lhga;->b:I

    .line 367
    .line 368
    or-int/lit8 v2, v2, 0x20

    .line 369
    .line 370
    iput v2, v0, Lhga;->b:I

    .line 371
    .line 372
    iput v1, v0, Lhga;->g:I

    .line 373
    .line 374
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 375
    .line 376
    .line 377
    move-result-object p1

    .line 378
    check-cast p1, Lhga;

    .line 379
    .line 380
    invoke-virtual {p0, p1}, Laawz;->aa(Lhga;)V

    .line 381
    .line 382
    .line 383
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 384
    .line 385
    .line 386
    move-result-object p0

    .line 387
    check-cast p0, Lhgb;

    .line 388
    .line 389
    return-object p0

    .line 390
    :cond_6
    add-int/lit8 v0, v0, 0x1

    .line 391
    .line 392
    goto :goto_2

    .line 393
    :cond_7
    :goto_3
    move-object p0, p1

    .line 394
    return-object p0

    .line 395
    :pswitch_6
    check-cast p1, Lhgb;

    .line 396
    .line 397
    :goto_4
    iget-object v0, p0, Lfld;->a:Ljava/lang/Object;

    .line 398
    .line 399
    iget-object v3, p1, Lhgb;->b:Laaxu;

    .line 400
    .line 401
    invoke-interface {v3}, Laaxu;->size()I

    .line 402
    .line 403
    .line 404
    move-result v3

    .line 405
    if-ge v1, v3, :cond_a

    .line 406
    .line 407
    iget-object v3, p1, Lhgb;->b:Laaxu;

    .line 408
    .line 409
    invoke-interface {v3, v1}, Laaxu;->get(I)Ljava/lang/Object;

    .line 410
    .line 411
    .line 412
    move-result-object v3

    .line 413
    check-cast v3, Lhga;

    .line 414
    .line 415
    iget v4, v3, Lhga;->c:I

    .line 416
    .line 417
    invoke-static {v4}, Lhfz;->b(I)Lhfz;

    .line 418
    .line 419
    .line 420
    move-result-object v4

    .line 421
    if-nez v4, :cond_8

    .line 422
    .line 423
    sget-object v4, Lhfz;->a:Lhfz;

    .line 424
    .line 425
    :cond_8
    invoke-virtual {v4, v0}, Lhfz;->equals(Ljava/lang/Object;)Z

    .line 426
    .line 427
    .line 428
    move-result v0

    .line 429
    if-eqz v0, :cond_9

    .line 430
    .line 431
    invoke-virtual {p1}, Laaxe;->q()Laawz;

    .line 432
    .line 433
    .line 434
    move-result-object p0

    .line 435
    invoke-virtual {p0, v1}, Laawz;->ac(I)V

    .line 436
    .line 437
    .line 438
    invoke-virtual {v3}, Laaxe;->q()Laawz;

    .line 439
    .line 440
    .line 441
    move-result-object p1

    .line 442
    iget v0, v3, Lhga;->g:I

    .line 443
    .line 444
    add-int/2addr v0, v2

    .line 445
    invoke-virtual {p1}, Laawz;->O()V

    .line 446
    .line 447
    .line 448
    iget-object v1, p1, Laawz;->b:Laaxe;

    .line 449
    .line 450
    check-cast v1, Lhga;

    .line 451
    .line 452
    iget v2, v1, Lhga;->b:I

    .line 453
    .line 454
    or-int/lit8 v2, v2, 0x20

    .line 455
    .line 456
    iput v2, v1, Lhga;->b:I

    .line 457
    .line 458
    iput v0, v1, Lhga;->g:I

    .line 459
    .line 460
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 461
    .line 462
    .line 463
    move-result-object p1

    .line 464
    check-cast p1, Lhga;

    .line 465
    .line 466
    invoke-virtual {p0, p1}, Laawz;->aa(Lhga;)V

    .line 467
    .line 468
    .line 469
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 470
    .line 471
    .line 472
    move-result-object p0

    .line 473
    check-cast p0, Lhgb;

    .line 474
    .line 475
    return-object p0

    .line 476
    :cond_9
    add-int/lit8 v1, v1, 0x1

    .line 477
    .line 478
    goto :goto_4

    .line 479
    :cond_a
    sget-object p0, Lhga;->a:Lhga;

    .line 480
    .line 481
    invoke-virtual {p0}, Laaxe;->n()Laawz;

    .line 482
    .line 483
    .line 484
    move-result-object p0

    .line 485
    invoke-virtual {p0}, Laawz;->O()V

    .line 486
    .line 487
    .line 488
    iget-object v1, p0, Laawz;->b:Laaxe;

    .line 489
    .line 490
    check-cast v1, Lhga;

    .line 491
    .line 492
    check-cast v0, Lhfz;

    .line 493
    .line 494
    iget v0, v0, Lhfz;->m:I

    .line 495
    .line 496
    iput v0, v1, Lhga;->c:I

    .line 497
    .line 498
    iget v0, v1, Lhga;->b:I

    .line 499
    .line 500
    or-int/2addr v0, v2

    .line 501
    iput v0, v1, Lhga;->b:I

    .line 502
    .line 503
    invoke-virtual {p0}, Laawz;->O()V

    .line 504
    .line 505
    .line 506
    iget-object v0, p0, Laawz;->b:Laaxe;

    .line 507
    .line 508
    check-cast v0, Lhga;

    .line 509
    .line 510
    iget v1, v0, Lhga;->b:I

    .line 511
    .line 512
    or-int/lit8 v1, v1, 0x20

    .line 513
    .line 514
    iput v1, v0, Lhga;->b:I

    .line 515
    .line 516
    iput v2, v0, Lhga;->g:I

    .line 517
    .line 518
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 519
    .line 520
    .line 521
    move-result-object p0

    .line 522
    check-cast p0, Lhga;

    .line 523
    .line 524
    invoke-virtual {p1}, Laaxe;->q()Laawz;

    .line 525
    .line 526
    .line 527
    move-result-object p1

    .line 528
    invoke-virtual {p1, p0}, Laawz;->aa(Lhga;)V

    .line 529
    .line 530
    .line 531
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 532
    .line 533
    .line 534
    move-result-object p0

    .line 535
    check-cast p0, Lhgb;

    .line 536
    .line 537
    goto :goto_5

    .line 538
    :pswitch_7
    check-cast p1, Lndg;

    .line 539
    .line 540
    invoke-virtual {p1}, Laaxe;->q()Laawz;

    .line 541
    .line 542
    .line 543
    move-result-object p1

    .line 544
    invoke-virtual {p1}, Laawz;->O()V

    .line 545
    .line 546
    .line 547
    iget-object v0, p1, Laawz;->b:Laaxe;

    .line 548
    .line 549
    check-cast v0, Lndg;

    .line 550
    .line 551
    iget-object p0, p0, Lfld;->a:Ljava/lang/Object;

    .line 552
    .line 553
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 554
    .line 555
    .line 556
    iget-object v1, v0, Lndg;->e:Laaxu;

    .line 557
    .line 558
    invoke-interface {v1}, Laaxu;->c()Z

    .line 559
    .line 560
    .line 561
    move-result v2

    .line 562
    if-nez v2, :cond_b

    .line 563
    .line 564
    invoke-static {v1}, Laaxe;->E(Laaxu;)Laaxu;

    .line 565
    .line 566
    .line 567
    move-result-object v1

    .line 568
    iput-object v1, v0, Lndg;->e:Laaxu;

    .line 569
    .line 570
    :cond_b
    iget-object v0, v0, Lndg;->e:Laaxu;

    .line 571
    .line 572
    invoke-interface {v0, p0}, Laaxu;->add(Ljava/lang/Object;)Z

    .line 573
    .line 574
    .line 575
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 576
    .line 577
    .line 578
    move-result-object p0

    .line 579
    check-cast p0, Lndg;

    .line 580
    .line 581
    goto :goto_5

    .line 582
    :pswitch_8
    check-cast p1, Lndh;

    .line 583
    .line 584
    iget-object p0, p0, Lfld;->a:Ljava/lang/Object;

    .line 585
    .line 586
    sget-object v0, Lflf;->a:Lxhg;

    .line 587
    .line 588
    invoke-virtual {p1}, Laaxe;->q()Laawz;

    .line 589
    .line 590
    .line 591
    move-result-object p1

    .line 592
    invoke-virtual {p1}, Laawz;->O()V

    .line 593
    .line 594
    .line 595
    iget-object v0, p1, Laawz;->b:Laaxe;

    .line 596
    .line 597
    check-cast v0, Lndh;

    .line 598
    .line 599
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 600
    .line 601
    .line 602
    check-cast p0, Laazg;

    .line 603
    .line 604
    iput-object p0, v0, Lndh;->c:Laazg;

    .line 605
    .line 606
    iget p0, v0, Lndh;->b:I

    .line 607
    .line 608
    or-int/2addr p0, v2

    .line 609
    iput p0, v0, Lndh;->b:I

    .line 610
    .line 611
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 612
    .line 613
    .line 614
    move-result-object p0

    .line 615
    check-cast p0, Lndh;

    .line 616
    .line 617
    :goto_5
    return-object p0

    .line 618
    nop

    .line 619
    :pswitch_data_0
    .packed-switch 0x0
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
