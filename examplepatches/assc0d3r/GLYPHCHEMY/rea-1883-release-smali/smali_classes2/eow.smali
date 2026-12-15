.class public final Leow;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/os/Parcelable$Creator;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method public constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Leow;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final synthetic createFromParcel(Landroid/os/Parcel;)Ljava/lang/Object;
    .locals 18

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    iget v0, v0, Leow;->$cid:I

    .line 6
    .line 7
    const-string v2, "parcel"

    .line 8
    .line 9
    const/4 v3, 0x2

    .line 10
    const/4 v4, 0x1

    .line 11
    const/4 v5, 0x0

    .line 12
    const/4 v6, 0x0

    .line 13
    packed-switch v0, :pswitch_data_0

    .line 14
    .line 15
    .line 16
    invoke-static {v1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 17
    .line 18
    .line 19
    move-result v0

    .line 20
    move v8, v5

    .line 21
    move v10, v8

    .line 22
    move v13, v10

    .line 23
    move v15, v13

    .line 24
    move/from16 v16, v15

    .line 25
    .line 26
    move-object/from16 p0, v6

    .line 27
    .line 28
    move-object/from16 v3, p0

    .line 29
    .line 30
    move-object v4, v3

    .line 31
    move-object v5, v4

    .line 32
    move-object v7, v5

    .line 33
    move-object v9, v7

    .line 34
    move-object v11, v9

    .line 35
    move-object v12, v11

    .line 36
    move-object v14, v12

    .line 37
    goto/16 :goto_19

    .line 38
    .line 39
    :pswitch_0
    invoke-static {v1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 40
    .line 41
    .line 42
    move-result v0

    .line 43
    move v2, v5

    .line 44
    :goto_0
    invoke-virtual {v1}, Landroid/os/Parcel;->dataPosition()I

    .line 45
    .line 46
    .line 47
    move-result v6

    .line 48
    if-ge v6, v0, :cond_2

    .line 49
    .line 50
    invoke-virtual {v1}, Landroid/os/Parcel;->readInt()I

    .line 51
    .line 52
    .line 53
    move-result v6

    .line 54
    int-to-char v7, v6

    .line 55
    if-eq v7, v4, :cond_1

    .line 56
    .line 57
    if-eq v7, v3, :cond_0

    .line 58
    .line 59
    invoke-static {v1, v6}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 60
    .line 61
    .line 62
    goto :goto_1

    .line 63
    :cond_0
    invoke-static {v1, v6}, Llqe;->af(Landroid/os/Parcel;I)Z

    .line 64
    .line 65
    .line 66
    move-result v2

    .line 67
    goto :goto_1

    .line 68
    :cond_1
    invoke-static {v1, v6}, Llqe;->af(Landroid/os/Parcel;I)Z

    .line 69
    .line 70
    .line 71
    move-result v5

    .line 72
    :goto_1
    goto :goto_0

    .line 73
    :cond_2
    invoke-static {v1, v0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 74
    .line 75
    .line 76
    new-instance v0, Lcom/google/android/gms/auth/aang/ErrorDetails;

    .line 77
    .line 78
    invoke-direct {v0, v5, v2}, Lcom/google/android/gms/auth/aang/ErrorDetails;-><init>(ZZ)V

    .line 79
    .line 80
    .line 81
    return-object v0

    .line 82
    :pswitch_1
    invoke-static {v1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 83
    .line 84
    .line 85
    move-result v0

    .line 86
    move-object v7, v6

    .line 87
    move-object v8, v7

    .line 88
    move-object v9, v8

    .line 89
    move-object v10, v9

    .line 90
    :goto_2
    invoke-virtual {v1}, Landroid/os/Parcel;->dataPosition()I

    .line 91
    .line 92
    .line 93
    move-result v2

    .line 94
    if-ge v2, v0, :cond_8

    .line 95
    .line 96
    invoke-virtual {v1}, Landroid/os/Parcel;->readInt()I

    .line 97
    .line 98
    .line 99
    move-result v2

    .line 100
    int-to-char v3, v2

    .line 101
    if-eq v3, v4, :cond_7

    .line 102
    .line 103
    const/4 v5, 0x3

    .line 104
    if-eq v3, v5, :cond_6

    .line 105
    .line 106
    const/4 v5, 0x4

    .line 107
    if-eq v3, v5, :cond_5

    .line 108
    .line 109
    const/4 v5, 0x5

    .line 110
    if-eq v3, v5, :cond_4

    .line 111
    .line 112
    const/4 v5, 0x6

    .line 113
    if-eq v3, v5, :cond_3

    .line 114
    .line 115
    invoke-static {v1, v2}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 116
    .line 117
    .line 118
    goto :goto_3

    .line 119
    :cond_3
    invoke-static {v1, v2}, Llqe;->ag(Landroid/os/Parcel;I)[B

    .line 120
    .line 121
    .line 122
    move-result-object v2

    .line 123
    move-object v10, v2

    .line 124
    goto :goto_3

    .line 125
    :cond_4
    invoke-static {v1, v2}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 126
    .line 127
    .line 128
    move-result-object v2

    .line 129
    move-object v9, v2

    .line 130
    goto :goto_3

    .line 131
    :cond_5
    invoke-static {v1, v2}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 132
    .line 133
    .line 134
    move-result-object v2

    .line 135
    move-object v8, v2

    .line 136
    goto :goto_3

    .line 137
    :cond_6
    invoke-static {v1, v2}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 138
    .line 139
    .line 140
    move-result-object v2

    .line 141
    move-object v7, v2

    .line 142
    goto :goto_3

    .line 143
    :cond_7
    invoke-static {v1, v2}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 144
    .line 145
    .line 146
    move-result-object v2

    .line 147
    move-object v6, v2

    .line 148
    :goto_3
    goto :goto_2

    .line 149
    :cond_8
    invoke-static {v1, v0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 150
    .line 151
    .line 152
    new-instance v5, Llet;

    .line 153
    .line 154
    invoke-direct/range {v5 .. v10}, Llet;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;[B)V

    .line 155
    .line 156
    .line 157
    move-object v0, v5

    .line 158
    return-object v0

    .line 159
    :pswitch_2
    invoke-static {v1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 160
    .line 161
    .line 162
    move-result v0

    .line 163
    move-object v2, v6

    .line 164
    :goto_4
    invoke-virtual {v1}, Landroid/os/Parcel;->dataPosition()I

    .line 165
    .line 166
    .line 167
    move-result v5

    .line 168
    if-ge v5, v0, :cond_b

    .line 169
    .line 170
    invoke-virtual {v1}, Landroid/os/Parcel;->readInt()I

    .line 171
    .line 172
    .line 173
    move-result v5

    .line 174
    int-to-char v7, v5

    .line 175
    if-eq v7, v4, :cond_a

    .line 176
    .line 177
    if-eq v7, v3, :cond_9

    .line 178
    .line 179
    invoke-static {v1, v5}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 180
    .line 181
    .line 182
    goto :goto_5

    .line 183
    :cond_9
    sget-object v2, Llet;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 184
    .line 185
    invoke-static {v1, v5, v2}, Llqe;->T(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 186
    .line 187
    .line 188
    move-result-object v2

    .line 189
    check-cast v2, Llet;

    .line 190
    .line 191
    goto :goto_5

    .line 192
    :cond_a
    sget-object v6, Lleu;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 193
    .line 194
    invoke-static {v1, v5, v6}, Llqe;->T(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 195
    .line 196
    .line 197
    move-result-object v5

    .line 198
    check-cast v5, Lleu;

    .line 199
    .line 200
    move-object v6, v5

    .line 201
    :goto_5
    goto :goto_4

    .line 202
    :cond_b
    invoke-static {v1, v0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 203
    .line 204
    .line 205
    new-instance v0, Lles;

    .line 206
    .line 207
    invoke-direct {v0, v6, v2}, Lles;-><init>(Lleu;Llet;)V

    .line 208
    .line 209
    .line 210
    return-object v0

    .line 211
    :pswitch_3
    invoke-static {v1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 212
    .line 213
    .line 214
    move-result v0

    .line 215
    move-object v2, v6

    .line 216
    :goto_6
    invoke-virtual {v1}, Landroid/os/Parcel;->dataPosition()I

    .line 217
    .line 218
    .line 219
    move-result v5

    .line 220
    if-ge v5, v0, :cond_e

    .line 221
    .line 222
    invoke-virtual {v1}, Landroid/os/Parcel;->readInt()I

    .line 223
    .line 224
    .line 225
    move-result v5

    .line 226
    int-to-char v7, v5

    .line 227
    if-eq v7, v4, :cond_d

    .line 228
    .line 229
    if-eq v7, v3, :cond_c

    .line 230
    .line 231
    invoke-static {v1, v5}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 232
    .line 233
    .line 234
    goto :goto_7

    .line 235
    :cond_c
    sget-object v2, Lleu;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 236
    .line 237
    invoke-static {v1, v5, v2}, Llqe;->T(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 238
    .line 239
    .line 240
    move-result-object v2

    .line 241
    check-cast v2, Lleu;

    .line 242
    .line 243
    goto :goto_7

    .line 244
    :cond_d
    sget-object v6, Llfc;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 245
    .line 246
    invoke-static {v1, v5, v6}, Llqe;->T(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 247
    .line 248
    .line 249
    move-result-object v5

    .line 250
    check-cast v5, Llfc;

    .line 251
    .line 252
    move-object v6, v5

    .line 253
    :goto_7
    goto :goto_6

    .line 254
    :cond_e
    invoke-static {v1, v0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 255
    .line 256
    .line 257
    new-instance v0, Ller;

    .line 258
    .line 259
    invoke-direct {v0, v6, v2}, Ller;-><init>(Llfc;Lleu;)V

    .line 260
    .line 261
    .line 262
    return-object v0

    .line 263
    :pswitch_4
    invoke-static {v1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 264
    .line 265
    .line 266
    move-result v0

    .line 267
    move v2, v5

    .line 268
    :goto_8
    invoke-virtual {v1}, Landroid/os/Parcel;->dataPosition()I

    .line 269
    .line 270
    .line 271
    move-result v6

    .line 272
    if-ge v6, v0, :cond_11

    .line 273
    .line 274
    invoke-virtual {v1}, Landroid/os/Parcel;->readInt()I

    .line 275
    .line 276
    .line 277
    move-result v6

    .line 278
    int-to-char v7, v6

    .line 279
    if-eq v7, v4, :cond_10

    .line 280
    .line 281
    if-eq v7, v3, :cond_f

    .line 282
    .line 283
    invoke-static {v1, v6}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 284
    .line 285
    .line 286
    goto :goto_9

    .line 287
    :cond_f
    invoke-static {v1, v6}, Llqe;->af(Landroid/os/Parcel;I)Z

    .line 288
    .line 289
    .line 290
    move-result v2

    .line 291
    goto :goto_9

    .line 292
    :cond_10
    invoke-static {v1, v6}, Llqe;->af(Landroid/os/Parcel;I)Z

    .line 293
    .line 294
    .line 295
    move-result v5

    .line 296
    :goto_9
    goto :goto_8

    .line 297
    :cond_11
    invoke-static {v1, v0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 298
    .line 299
    .line 300
    new-instance v0, Lleu;

    .line 301
    .line 302
    invoke-direct {v0, v5, v2}, Lleu;-><init>(ZZ)V

    .line 303
    .line 304
    .line 305
    return-object v0

    .line 306
    :pswitch_5
    invoke-static {v1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 307
    .line 308
    .line 309
    move-result v0

    .line 310
    move v2, v5

    .line 311
    move-object v3, v6

    .line 312
    move-object v4, v3

    .line 313
    move-object v7, v4

    .line 314
    move-object v8, v7

    .line 315
    move v6, v2

    .line 316
    :goto_a
    invoke-virtual {v1}, Landroid/os/Parcel;->dataPosition()I

    .line 317
    .line 318
    .line 319
    move-result v9

    .line 320
    if-ge v9, v0, :cond_12

    .line 321
    .line 322
    invoke-virtual {v1}, Landroid/os/Parcel;->readInt()I

    .line 323
    .line 324
    .line 325
    move-result v9

    .line 326
    int-to-char v10, v9

    .line 327
    packed-switch v10, :pswitch_data_1

    .line 328
    .line 329
    .line 330
    invoke-static {v1, v9}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 331
    .line 332
    .line 333
    goto :goto_b

    .line 334
    :pswitch_6
    invoke-static {v1, v9}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 335
    .line 336
    .line 337
    move-result-object v8

    .line 338
    goto :goto_b

    .line 339
    :pswitch_7
    invoke-static {v1, v9}, Llqe;->aa(Landroid/os/Parcel;I)Ljava/util/ArrayList;

    .line 340
    .line 341
    .line 342
    move-result-object v7

    .line 343
    goto :goto_b

    .line 344
    :pswitch_8
    invoke-static {v1, v9}, Llqe;->af(Landroid/os/Parcel;I)Z

    .line 345
    .line 346
    .line 347
    move-result v6

    .line 348
    goto :goto_b

    .line 349
    :pswitch_9
    invoke-static {v1, v9}, Llqe;->af(Landroid/os/Parcel;I)Z

    .line 350
    .line 351
    .line 352
    move-result v5

    .line 353
    goto :goto_b

    .line 354
    :pswitch_a
    invoke-static {v1, v9}, Llqe;->X(Landroid/os/Parcel;I)Ljava/lang/Long;

    .line 355
    .line 356
    .line 357
    move-result-object v4

    .line 358
    goto :goto_b

    .line 359
    :pswitch_b
    invoke-static {v1, v9}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 360
    .line 361
    .line 362
    move-result-object v3

    .line 363
    goto :goto_b

    .line 364
    :pswitch_c
    invoke-static {v1, v9}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 365
    .line 366
    .line 367
    move-result v2

    .line 368
    :goto_b
    goto :goto_a

    .line 369
    :cond_12
    invoke-static {v1, v0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 370
    .line 371
    .line 372
    new-instance v1, Lcom/google/android/gms/auth/TokenData;

    .line 373
    .line 374
    invoke-direct/range {v1 .. v8}, Lcom/google/android/gms/auth/TokenData;-><init>(ILjava/lang/String;Ljava/lang/Long;ZZLjava/util/List;Ljava/lang/String;)V

    .line 375
    .line 376
    .line 377
    goto/16 :goto_1e

    .line 378
    .line 379
    :pswitch_d
    invoke-static {v1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 380
    .line 381
    .line 382
    move-result v0

    .line 383
    move v2, v5

    .line 384
    move v3, v2

    .line 385
    move-object v4, v6

    .line 386
    move-object v5, v4

    .line 387
    move-object v7, v5

    .line 388
    :goto_c
    invoke-virtual {v1}, Landroid/os/Parcel;->dataPosition()I

    .line 389
    .line 390
    .line 391
    move-result v8

    .line 392
    if-ge v8, v0, :cond_13

    .line 393
    .line 394
    invoke-virtual {v1}, Landroid/os/Parcel;->readInt()I

    .line 395
    .line 396
    .line 397
    move-result v8

    .line 398
    int-to-char v9, v8

    .line 399
    packed-switch v9, :pswitch_data_2

    .line 400
    .line 401
    .line 402
    invoke-static {v1, v8}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 403
    .line 404
    .line 405
    goto :goto_d

    .line 406
    :pswitch_e
    invoke-static {v1, v8}, Llqe;->ag(Landroid/os/Parcel;I)[B

    .line 407
    .line 408
    .line 409
    move-result-object v7

    .line 410
    goto :goto_d

    .line 411
    :pswitch_f
    invoke-static {v1, v8}, Llqe;->ag(Landroid/os/Parcel;I)[B

    .line 412
    .line 413
    .line 414
    move-result-object v6

    .line 415
    goto :goto_d

    .line 416
    :pswitch_10
    invoke-static {v1, v8}, Llqe;->al(Landroid/os/Parcel;I)[[B

    .line 417
    .line 418
    .line 419
    move-result-object v5

    .line 420
    goto :goto_d

    .line 421
    :pswitch_11
    invoke-static {v1, v8}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 422
    .line 423
    .line 424
    move-result-object v4

    .line 425
    goto :goto_d

    .line 426
    :pswitch_12
    invoke-static {v1, v8}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 427
    .line 428
    .line 429
    move-result v3

    .line 430
    goto :goto_d

    .line 431
    :pswitch_13
    invoke-static {v1, v8}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 432
    .line 433
    .line 434
    move-result v2

    .line 435
    :goto_d
    goto :goto_c

    .line 436
    :cond_13
    invoke-static {v1, v0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 437
    .line 438
    .line 439
    new-instance v1, Llei;

    .line 440
    .line 441
    invoke-direct/range {v1 .. v7}, Llei;-><init>(IILjava/lang/String;[[B[B[B)V

    .line 442
    .line 443
    .line 444
    goto/16 :goto_1e

    .line 445
    .line 446
    :pswitch_14
    new-instance v0, Lldh;

    .line 447
    .line 448
    invoke-direct {v0, v1}, Lldh;-><init>(Landroid/os/Parcel;)V

    .line 449
    .line 450
    .line 451
    return-object v0

    .line 452
    :pswitch_15
    new-instance v0, Lldf;

    .line 453
    .line 454
    invoke-direct {v0, v1}, Lldf;-><init>(Landroid/os/Parcel;)V

    .line 455
    .line 456
    .line 457
    return-object v0

    .line 458
    :pswitch_16
    new-instance v0, Llcz;

    .line 459
    .line 460
    invoke-direct {v0, v1}, Llcz;-><init>(Landroid/os/Parcel;)V

    .line 461
    .line 462
    .line 463
    return-object v0

    .line 464
    :pswitch_17
    new-instance v0, Llcy;

    .line 465
    .line 466
    invoke-direct {v0, v1}, Llcy;-><init>(Landroid/os/Parcel;)V

    .line 467
    .line 468
    .line 469
    return-object v0

    .line 470
    :pswitch_18
    new-instance v0, Llct;

    .line 471
    .line 472
    invoke-direct {v0, v1}, Llct;-><init>(Landroid/os/Parcel;)V

    .line 473
    .line 474
    .line 475
    return-object v0

    .line 476
    :pswitch_19
    invoke-static {v1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 477
    .line 478
    .line 479
    invoke-virtual {v1}, Landroid/os/Parcel;->readInt()I

    .line 480
    .line 481
    .line 482
    move-result v0

    .line 483
    new-instance v2, Ljava/util/ArrayList;

    .line 484
    .line 485
    invoke-direct {v2, v0}, Ljava/util/ArrayList;-><init>(I)V

    .line 486
    .line 487
    .line 488
    :goto_e
    if-eq v5, v0, :cond_14

    .line 489
    .line 490
    const-class v3, Lkwp;

    .line 491
    .line 492
    invoke-virtual {v3}, Ljava/lang/Class;->getClassLoader()Ljava/lang/ClassLoader;

    .line 493
    .line 494
    .line 495
    move-result-object v3

    .line 496
    invoke-virtual {v1, v3}, Landroid/os/Parcel;->readParcelable(Ljava/lang/ClassLoader;)Landroid/os/Parcelable;

    .line 497
    .line 498
    .line 499
    move-result-object v3

    .line 500
    invoke-virtual {v2, v3}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 501
    .line 502
    .line 503
    add-int/lit8 v5, v5, 0x1

    .line 504
    .line 505
    goto :goto_e

    .line 506
    :cond_14
    new-instance v0, Lkwp;

    .line 507
    .line 508
    invoke-direct {v0, v2}, Lkwp;-><init>(Ljava/util/List;)V

    .line 509
    .line 510
    .line 511
    return-object v0

    .line 512
    :pswitch_1a
    invoke-static {v1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 513
    .line 514
    .line 515
    new-instance v0, Lkwo;

    .line 516
    .line 517
    invoke-virtual {v1}, Landroid/os/Parcel;->readLong()J

    .line 518
    .line 519
    .line 520
    move-result-wide v2

    .line 521
    invoke-virtual {v1}, Landroid/os/Parcel;->readInt()I

    .line 522
    .line 523
    .line 524
    move-result v4

    .line 525
    invoke-virtual {v1}, Landroid/os/Parcel;->readInt()I

    .line 526
    .line 527
    .line 528
    move-result v5

    .line 529
    if-eqz v5, :cond_15

    .line 530
    .line 531
    invoke-virtual {v1}, Landroid/os/Parcel;->readInt()I

    .line 532
    .line 533
    .line 534
    move-result v1

    .line 535
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 536
    .line 537
    .line 538
    move-result-object v6

    .line 539
    :cond_15
    invoke-direct {v0, v2, v3, v4, v6}, Lkwo;-><init>(JILjava/lang/Integer;)V

    .line 540
    .line 541
    .line 542
    return-object v0

    .line 543
    :pswitch_1b
    invoke-static {v1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 544
    .line 545
    .line 546
    move-result v0

    .line 547
    move v2, v5

    .line 548
    move-object v3, v6

    .line 549
    move-object v4, v3

    .line 550
    move-object v5, v4

    .line 551
    move-object v7, v5

    .line 552
    :goto_f
    invoke-virtual {v1}, Landroid/os/Parcel;->dataPosition()I

    .line 553
    .line 554
    .line 555
    move-result v8

    .line 556
    if-ge v8, v0, :cond_16

    .line 557
    .line 558
    invoke-virtual {v1}, Landroid/os/Parcel;->readInt()I

    .line 559
    .line 560
    .line 561
    move-result v8

    .line 562
    int-to-char v9, v8

    .line 563
    packed-switch v9, :pswitch_data_3

    .line 564
    .line 565
    .line 566
    invoke-static {v1, v8}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 567
    .line 568
    .line 569
    goto :goto_10

    .line 570
    :pswitch_1c
    invoke-static {v1, v8}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 571
    .line 572
    .line 573
    move-result-object v7

    .line 574
    goto :goto_10

    .line 575
    :pswitch_1d
    invoke-static {v1, v8}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 576
    .line 577
    .line 578
    move-result-object v6

    .line 579
    goto :goto_10

    .line 580
    :pswitch_1e
    invoke-static {v1, v8}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 581
    .line 582
    .line 583
    move-result-object v5

    .line 584
    goto :goto_10

    .line 585
    :pswitch_1f
    invoke-static {v1, v8}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 586
    .line 587
    .line 588
    move-result-object v4

    .line 589
    goto :goto_10

    .line 590
    :pswitch_20
    invoke-static {v1, v8}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 591
    .line 592
    .line 593
    move-result-object v3

    .line 594
    goto :goto_10

    .line 595
    :pswitch_21
    invoke-static {v1, v8}, Llqe;->af(Landroid/os/Parcel;I)Z

    .line 596
    .line 597
    .line 598
    move-result v2

    .line 599
    :goto_10
    goto :goto_f

    .line 600
    :cond_16
    invoke-static {v1, v0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 601
    .line 602
    .line 603
    new-instance v1, Lkwa;

    .line 604
    .line 605
    invoke-direct/range {v1 .. v7}, Lkwa;-><init>(ZLjava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V

    .line 606
    .line 607
    .line 608
    goto/16 :goto_1e

    .line 609
    .line 610
    :pswitch_22
    invoke-static {v1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 611
    .line 612
    .line 613
    move-result v0

    .line 614
    move-object v2, v6

    .line 615
    :goto_11
    invoke-virtual {v1}, Landroid/os/Parcel;->dataPosition()I

    .line 616
    .line 617
    .line 618
    move-result v5

    .line 619
    if-ge v5, v0, :cond_19

    .line 620
    .line 621
    invoke-virtual {v1}, Landroid/os/Parcel;->readInt()I

    .line 622
    .line 623
    .line 624
    move-result v5

    .line 625
    int-to-char v7, v5

    .line 626
    if-eq v7, v4, :cond_18

    .line 627
    .line 628
    if-eq v7, v3, :cond_17

    .line 629
    .line 630
    invoke-static {v1, v5}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 631
    .line 632
    .line 633
    goto :goto_12

    .line 634
    :cond_17
    invoke-static {v1, v5}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 635
    .line 636
    .line 637
    move-result-object v2

    .line 638
    goto :goto_12

    .line 639
    :cond_18
    sget-object v6, Lkwa;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 640
    .line 641
    invoke-static {v1, v5, v6}, Llqe;->ab(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)Ljava/util/ArrayList;

    .line 642
    .line 643
    .line 644
    move-result-object v5

    .line 645
    move-object v6, v5

    .line 646
    :goto_12
    goto :goto_11

    .line 647
    :cond_19
    invoke-static {v1, v0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 648
    .line 649
    .line 650
    new-instance v0, Lkvt;

    .line 651
    .line 652
    invoke-direct {v0, v6, v2}, Lkvt;-><init>(Ljava/util/List;Ljava/lang/String;)V

    .line 653
    .line 654
    .line 655
    return-object v0

    .line 656
    :pswitch_23
    new-instance v0, Ligx;

    .line 657
    .line 658
    invoke-direct {v0, v1}, Ligx;-><init>(Landroid/os/Parcel;)V

    .line 659
    .line 660
    .line 661
    return-object v0

    .line 662
    :pswitch_24
    invoke-static {v1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 663
    .line 664
    .line 665
    move-result v0

    .line 666
    :goto_13
    invoke-virtual {v1}, Landroid/os/Parcel;->dataPosition()I

    .line 667
    .line 668
    .line 669
    move-result v2

    .line 670
    if-ge v2, v0, :cond_1b

    .line 671
    .line 672
    invoke-virtual {v1}, Landroid/os/Parcel;->readInt()I

    .line 673
    .line 674
    .line 675
    move-result v2

    .line 676
    int-to-char v3, v2

    .line 677
    if-eq v3, v4, :cond_1a

    .line 678
    .line 679
    invoke-static {v1, v2}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 680
    .line 681
    .line 682
    goto :goto_14

    .line 683
    :cond_1a
    invoke-static {v1, v2}, Llqe;->af(Landroid/os/Parcel;I)Z

    .line 684
    .line 685
    .line 686
    move-result v2

    .line 687
    move v5, v2

    .line 688
    :goto_14
    goto :goto_13

    .line 689
    :cond_1b
    invoke-static {v1, v0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 690
    .line 691
    .line 692
    new-instance v0, Leox;

    .line 693
    .line 694
    invoke-direct {v0, v5}, Leox;-><init>(Z)V

    .line 695
    .line 696
    .line 697
    return-object v0

    .line 698
    :pswitch_25
    invoke-static {v1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 699
    .line 700
    .line 701
    move-result v0

    .line 702
    :goto_15
    invoke-virtual {v1}, Landroid/os/Parcel;->dataPosition()I

    .line 703
    .line 704
    .line 705
    move-result v2

    .line 706
    if-ge v2, v0, :cond_1d

    .line 707
    .line 708
    invoke-virtual {v1}, Landroid/os/Parcel;->readInt()I

    .line 709
    .line 710
    .line 711
    move-result v2

    .line 712
    int-to-char v3, v2

    .line 713
    if-eq v3, v4, :cond_1c

    .line 714
    .line 715
    invoke-static {v1, v2}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 716
    .line 717
    .line 718
    goto :goto_16

    .line 719
    :cond_1c
    invoke-static {v1, v2}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 720
    .line 721
    .line 722
    move-result v2

    .line 723
    move v5, v2

    .line 724
    :goto_16
    goto :goto_15

    .line 725
    :cond_1d
    invoke-static {v1, v0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 726
    .line 727
    .line 728
    new-instance v0, Leou;

    .line 729
    .line 730
    invoke-direct {v0, v5}, Leou;-><init>(I)V

    .line 731
    .line 732
    .line 733
    return-object v0

    .line 734
    :pswitch_26
    invoke-static {v1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 735
    .line 736
    .line 737
    move-result v0

    .line 738
    :goto_17
    invoke-virtual {v1}, Landroid/os/Parcel;->dataPosition()I

    .line 739
    .line 740
    .line 741
    move-result v2

    .line 742
    if-ge v2, v0, :cond_1f

    .line 743
    .line 744
    invoke-virtual {v1}, Landroid/os/Parcel;->readInt()I

    .line 745
    .line 746
    .line 747
    move-result v2

    .line 748
    int-to-char v3, v2

    .line 749
    if-eq v3, v4, :cond_1e

    .line 750
    .line 751
    invoke-static {v1, v2}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 752
    .line 753
    .line 754
    goto :goto_18

    .line 755
    :cond_1e
    sget-object v3, Lemv;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 756
    .line 757
    invoke-static {v1, v2, v3}, Llqe;->T(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 758
    .line 759
    .line 760
    move-result-object v2

    .line 761
    check-cast v2, Lemv;

    .line 762
    .line 763
    move-object v6, v2

    .line 764
    :goto_18
    goto :goto_17

    .line 765
    :cond_1f
    invoke-static {v1, v0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 766
    .line 767
    .line 768
    new-instance v0, Leov;

    .line 769
    .line 770
    invoke-direct {v0, v6}, Leov;-><init>(Lemv;)V

    .line 771
    .line 772
    .line 773
    return-object v0

    .line 774
    :goto_19
    invoke-virtual {v1}, Landroid/os/Parcel;->dataPosition()I

    .line 775
    .line 776
    .line 777
    move-result v2

    .line 778
    if-ge v2, v0, :cond_20

    .line 779
    .line 780
    invoke-virtual {v1}, Landroid/os/Parcel;->readInt()I

    .line 781
    .line 782
    .line 783
    move-result v2

    .line 784
    move-object/from16 v17, v3

    .line 785
    .line 786
    int-to-char v3, v2

    .line 787
    packed-switch v3, :pswitch_data_4

    .line 788
    .line 789
    .line 790
    invoke-static {v1, v2}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 791
    .line 792
    .line 793
    move-object/from16 v2, p0

    .line 794
    .line 795
    goto/16 :goto_1c

    .line 796
    .line 797
    :pswitch_27
    invoke-static {v1, v2}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 798
    .line 799
    .line 800
    move-result v2

    .line 801
    move/from16 v16, v2

    .line 802
    .line 803
    goto :goto_1a

    .line 804
    :pswitch_28
    invoke-static {v1, v2}, Llqe;->af(Landroid/os/Parcel;I)Z

    .line 805
    .line 806
    .line 807
    move-result v2

    .line 808
    move v15, v2

    .line 809
    goto :goto_1a

    .line 810
    :pswitch_29
    sget-object v3, Landroid/net/Network;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 811
    .line 812
    invoke-static {v1, v2, v3}, Llqe;->T(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 813
    .line 814
    .line 815
    move-result-object v2

    .line 816
    check-cast v2, Landroid/net/Network;

    .line 817
    .line 818
    move-object v14, v2

    .line 819
    goto :goto_1a

    .line 820
    :pswitch_2a
    invoke-static {v1, v2}, Llqe;->af(Landroid/os/Parcel;I)Z

    .line 821
    .line 822
    .line 823
    move-result v2

    .line 824
    move v13, v2

    .line 825
    goto :goto_1a

    .line 826
    :pswitch_2b
    invoke-static {v1, v2}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 827
    .line 828
    .line 829
    move-result-object v2

    .line 830
    move-object v12, v2

    .line 831
    goto :goto_1a

    .line 832
    :pswitch_2c
    invoke-static {v1, v2}, Llqe;->ag(Landroid/os/Parcel;I)[B

    .line 833
    .line 834
    .line 835
    move-result-object v2

    .line 836
    move-object v11, v2

    .line 837
    goto :goto_1a

    .line 838
    :pswitch_2d
    invoke-static {v1, v2}, Llqe;->af(Landroid/os/Parcel;I)Z

    .line 839
    .line 840
    .line 841
    move-result v2

    .line 842
    move v10, v2

    .line 843
    goto :goto_1a

    .line 844
    :pswitch_2e
    invoke-static {v1, v2}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 845
    .line 846
    .line 847
    move-result-object v2

    .line 848
    move-object v9, v2

    .line 849
    goto :goto_1a

    .line 850
    :pswitch_2f
    invoke-static {v1, v2}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 851
    .line 852
    .line 853
    move-result v2

    .line 854
    move v8, v2

    .line 855
    goto :goto_1a

    .line 856
    :pswitch_30
    invoke-static {v1, v2}, Llqe;->aa(Landroid/os/Parcel;I)Ljava/util/ArrayList;

    .line 857
    .line 858
    .line 859
    move-result-object v2

    .line 860
    move-object v7, v2

    .line 861
    goto :goto_1a

    .line 862
    :pswitch_31
    invoke-static {v1, v2}, Llqe;->aa(Landroid/os/Parcel;I)Ljava/util/ArrayList;

    .line 863
    .line 864
    .line 865
    move-result-object v2

    .line 866
    move-object v6, v2

    .line 867
    goto :goto_1a

    .line 868
    :pswitch_32
    invoke-static {v1, v2}, Llqe;->aa(Landroid/os/Parcel;I)Ljava/util/ArrayList;

    .line 869
    .line 870
    .line 871
    move-result-object v2

    .line 872
    move-object v5, v2

    .line 873
    goto :goto_1a

    .line 874
    :pswitch_33
    invoke-static {v1, v2}, Llqe;->aa(Landroid/os/Parcel;I)Ljava/util/ArrayList;

    .line 875
    .line 876
    .line 877
    move-result-object v2

    .line 878
    move-object v4, v2

    .line 879
    :goto_1a
    move-object/from16 v3, v17

    .line 880
    .line 881
    goto :goto_1b

    .line 882
    :pswitch_34
    invoke-static {v1, v2}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 883
    .line 884
    .line 885
    move-result-object v2

    .line 886
    move-object v3, v2

    .line 887
    :goto_1b
    move-object/from16 v2, p0

    .line 888
    .line 889
    goto :goto_1d

    .line 890
    :pswitch_35
    sget-object v3, Llfc;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 891
    .line 892
    invoke-static {v1, v2, v3}, Llqe;->T(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 893
    .line 894
    .line 895
    move-result-object v2

    .line 896
    check-cast v2, Llfc;

    .line 897
    .line 898
    :goto_1c
    move-object/from16 v3, v17

    .line 899
    .line 900
    :goto_1d
    move-object/from16 p0, v2

    .line 901
    .line 902
    goto :goto_19

    .line 903
    :cond_20
    invoke-static {v1, v0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 904
    .line 905
    .line 906
    new-instance v1, Llfa;

    .line 907
    .line 908
    move-object/from16 v2, p0

    .line 909
    .line 910
    invoke-direct/range {v1 .. v16}, Llfa;-><init>(Llfc;Ljava/lang/String;Ljava/util/List;Ljava/util/List;Ljava/util/List;Ljava/util/List;ILjava/lang/String;Z[BLjava/lang/String;ZLandroid/net/Network;ZI)V

    .line 911
    .line 912
    .line 913
    :goto_1e
    move-object v0, v1

    .line 914
    return-object v0

    .line 915
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_26
        :pswitch_25
        :pswitch_24
        :pswitch_23
        :pswitch_22
        :pswitch_1b
        :pswitch_1a
        :pswitch_19
        :pswitch_18
        :pswitch_17
        :pswitch_16
        :pswitch_15
        :pswitch_14
        :pswitch_d
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch

    .line 916
    .line 917
    .line 918
    .line 919
    .line 920
    .line 921
    .line 922
    .line 923
    .line 924
    .line 925
    .line 926
    .line 927
    .line 928
    .line 929
    .line 930
    .line 931
    .line 932
    .line 933
    .line 934
    .line 935
    .line 936
    .line 937
    .line 938
    .line 939
    .line 940
    .line 941
    .line 942
    .line 943
    .line 944
    .line 945
    .line 946
    .line 947
    .line 948
    .line 949
    .line 950
    .line 951
    .line 952
    .line 953
    .line 954
    .line 955
    .line 956
    .line 957
    .line 958
    .line 959
    :pswitch_data_1
    .packed-switch 0x1
        :pswitch_c
        :pswitch_b
        :pswitch_a
        :pswitch_9
        :pswitch_8
        :pswitch_7
        :pswitch_6
    .end packed-switch

    .line 960
    .line 961
    .line 962
    .line 963
    .line 964
    .line 965
    .line 966
    .line 967
    .line 968
    .line 969
    .line 970
    .line 971
    .line 972
    .line 973
    .line 974
    .line 975
    .line 976
    .line 977
    :pswitch_data_2
    .packed-switch 0x1
        :pswitch_13
        :pswitch_12
        :pswitch_11
        :pswitch_10
        :pswitch_f
        :pswitch_e
    .end packed-switch

    .line 978
    .line 979
    .line 980
    .line 981
    .line 982
    .line 983
    .line 984
    .line 985
    .line 986
    .line 987
    .line 988
    .line 989
    .line 990
    .line 991
    .line 992
    .line 993
    :pswitch_data_3
    .packed-switch 0x1
        :pswitch_21
        :pswitch_20
        :pswitch_1f
        :pswitch_1e
        :pswitch_1d
        :pswitch_1c
    .end packed-switch

    .line 994
    .line 995
    .line 996
    .line 997
    .line 998
    .line 999
    .line 1000
    .line 1001
    .line 1002
    .line 1003
    .line 1004
    .line 1005
    .line 1006
    .line 1007
    .line 1008
    .line 1009
    :pswitch_data_4
    .packed-switch 0x1
        :pswitch_35
        :pswitch_34
        :pswitch_33
        :pswitch_32
        :pswitch_31
        :pswitch_30
        :pswitch_2f
        :pswitch_2e
        :pswitch_2d
        :pswitch_2c
        :pswitch_2b
        :pswitch_2a
        :pswitch_29
        :pswitch_28
        :pswitch_27
    .end packed-switch
.end method

.method public final synthetic newArray(I)[Ljava/lang/Object;
    .locals 0

    .line 1
    iget p0, p0, Leow;->$cid:I

    .line 2
    .line 3
    packed-switch p0, :pswitch_data_0

    .line 4
    .line 5
    .line 6
    new-array p0, p1, [Llfa;

    .line 7
    .line 8
    return-object p0

    .line 9
    :pswitch_0
    new-array p0, p1, [Lcom/google/android/gms/auth/aang/ErrorDetails;

    .line 10
    .line 11
    return-object p0

    .line 12
    :pswitch_1
    new-array p0, p1, [Llet;

    .line 13
    .line 14
    return-object p0

    .line 15
    :pswitch_2
    new-array p0, p1, [Lles;

    .line 16
    .line 17
    return-object p0

    .line 18
    :pswitch_3
    new-array p0, p1, [Ller;

    .line 19
    .line 20
    return-object p0

    .line 21
    :pswitch_4
    new-array p0, p1, [Lleu;

    .line 22
    .line 23
    return-object p0

    .line 24
    :pswitch_5
    new-array p0, p1, [Lcom/google/android/gms/auth/TokenData;

    .line 25
    .line 26
    return-object p0

    .line 27
    :pswitch_6
    new-array p0, p1, [Llei;

    .line 28
    .line 29
    return-object p0

    .line 30
    :pswitch_7
    new-array p0, p1, [Lldh;

    .line 31
    .line 32
    return-object p0

    .line 33
    :pswitch_8
    new-array p0, p1, [Lldf;

    .line 34
    .line 35
    return-object p0

    .line 36
    :pswitch_9
    new-array p0, p1, [Llcz;

    .line 37
    .line 38
    return-object p0

    .line 39
    :pswitch_a
    new-array p0, p1, [Llcy;

    .line 40
    .line 41
    return-object p0

    .line 42
    :pswitch_b
    new-array p0, p1, [Llct;

    .line 43
    .line 44
    return-object p0

    .line 45
    :pswitch_c
    new-array p0, p1, [Lkwp;

    .line 46
    .line 47
    return-object p0

    .line 48
    :pswitch_d
    new-array p0, p1, [Lkwo;

    .line 49
    .line 50
    return-object p0

    .line 51
    :pswitch_e
    new-array p0, p1, [Lkwa;

    .line 52
    .line 53
    return-object p0

    .line 54
    :pswitch_f
    new-array p0, p1, [Lkvt;

    .line 55
    .line 56
    return-object p0

    .line 57
    :pswitch_10
    new-array p0, p1, [Ligx;

    .line 58
    .line 59
    return-object p0

    .line 60
    :pswitch_11
    new-array p0, p1, [Leox;

    .line 61
    .line 62
    return-object p0

    .line 63
    :pswitch_12
    new-array p0, p1, [Leou;

    .line 64
    .line 65
    return-object p0

    .line 66
    :pswitch_13
    new-array p0, p1, [Leov;

    .line 67
    .line 68
    return-object p0

    .line 69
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
