.class public final Lmis;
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
    iput p1, p0, Lmis;->$cid:I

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
    .locals 14

    .line 1
    iget p0, p0, Lmis;->$cid:I

    .line 2
    .line 3
    const/4 v0, 0x6

    .line 4
    const/4 v1, 0x5

    .line 5
    const/4 v2, 0x0

    .line 6
    const/4 v3, 0x4

    .line 7
    const/4 v4, 0x1

    .line 8
    const/4 v5, 0x3

    .line 9
    const/4 v6, 0x2

    .line 10
    const/4 v7, 0x0

    .line 11
    const/4 v8, 0x0

    .line 12
    packed-switch p0, :pswitch_data_0

    .line 13
    .line 14
    .line 15
    new-instance p0, Lsfp;

    .line 16
    .line 17
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 18
    .line 19
    .line 20
    return-object p0

    .line 21
    :pswitch_0
    new-instance p0, Lsfn;

    .line 22
    .line 23
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 24
    .line 25
    .line 26
    return-object p0

    .line 27
    :pswitch_1
    new-instance p0, Lmqo;

    .line 28
    .line 29
    invoke-direct {p0, p1}, Lmqo;-><init>(Landroid/os/Parcel;)V

    .line 30
    .line 31
    .line 32
    return-object p0

    .line 33
    :pswitch_2
    new-instance p0, Lmqm;

    .line 34
    .line 35
    invoke-direct {p0, p1}, Lmqm;-><init>(Landroid/os/Parcel;)V

    .line 36
    .line 37
    .line 38
    return-object p0

    .line 39
    :pswitch_3
    new-instance p0, Lmqn;

    .line 40
    .line 41
    invoke-direct {p0, p1}, Lmqn;-><init>(Landroid/os/Parcel;)V

    .line 42
    .line 43
    .line 44
    return-object p0

    .line 45
    :pswitch_4
    new-instance p0, Lmql;

    .line 46
    .line 47
    invoke-direct {p0, p1}, Lmql;-><init>(Landroid/os/Parcel;)V

    .line 48
    .line 49
    .line 50
    return-object p0

    .line 51
    :pswitch_5
    new-instance p0, Lmqk;

    .line 52
    .line 53
    invoke-direct {p0, p1}, Lmqk;-><init>(Landroid/os/Parcel;)V

    .line 54
    .line 55
    .line 56
    return-object p0

    .line 57
    :pswitch_6
    new-instance p0, Lmqj;

    .line 58
    .line 59
    invoke-direct {p0, p1}, Lmqj;-><init>(Landroid/os/Parcel;)V

    .line 60
    .line 61
    .line 62
    return-object p0

    .line 63
    :pswitch_7
    new-instance p0, Lmqi;

    .line 64
    .line 65
    invoke-direct {p0, p1}, Lmqi;-><init>(Landroid/os/Parcel;)V

    .line 66
    .line 67
    .line 68
    return-object p0

    .line 69
    :pswitch_8
    new-instance p0, Lcom/google/android/libraries/handwriting/base/RecognitionResult;

    .line 70
    .line 71
    invoke-direct {p0, p1}, Lcom/google/android/libraries/handwriting/base/RecognitionResult;-><init>(Landroid/os/Parcel;)V

    .line 72
    .line 73
    .line 74
    return-object p0

    .line 75
    :pswitch_9
    invoke-static {p1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 76
    .line 77
    .line 78
    move-result p0

    .line 79
    move v5, v2

    .line 80
    move-object v1, v8

    .line 81
    move-object v2, v1

    .line 82
    move-object v3, v2

    .line 83
    move-object v4, v3

    .line 84
    move-object v6, v4

    .line 85
    :goto_0
    invoke-virtual {p1}, Landroid/os/Parcel;->dataPosition()I

    .line 86
    .line 87
    .line 88
    move-result v0

    .line 89
    if-ge v0, p0, :cond_0

    .line 90
    .line 91
    invoke-virtual {p1}, Landroid/os/Parcel;->readInt()I

    .line 92
    .line 93
    .line 94
    move-result v0

    .line 95
    int-to-char v8, v0

    .line 96
    packed-switch v8, :pswitch_data_1

    .line 97
    .line 98
    .line 99
    invoke-static {p1, v0}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 100
    .line 101
    .line 102
    goto :goto_1

    .line 103
    :pswitch_a
    invoke-static {p1, v0}, Llqe;->af(Landroid/os/Parcel;I)Z

    .line 104
    .line 105
    .line 106
    move-result v0

    .line 107
    move v7, v0

    .line 108
    goto :goto_1

    .line 109
    :pswitch_b
    invoke-static {p1, v0}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 110
    .line 111
    .line 112
    move-result-object v0

    .line 113
    move-object v6, v0

    .line 114
    goto :goto_1

    .line 115
    :pswitch_c
    invoke-static {p1, v0}, Llqe;->M(Landroid/os/Parcel;I)F

    .line 116
    .line 117
    .line 118
    move-result v0

    .line 119
    move v5, v0

    .line 120
    goto :goto_1

    .line 121
    :pswitch_d
    invoke-static {p1, v0}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 122
    .line 123
    .line 124
    move-result-object v0

    .line 125
    move-object v4, v0

    .line 126
    goto :goto_1

    .line 127
    :pswitch_e
    sget-object v3, Lmjr;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 128
    .line 129
    invoke-static {p1, v0, v3}, Llqe;->T(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 130
    .line 131
    .line 132
    move-result-object v0

    .line 133
    check-cast v0, Lmjr;

    .line 134
    .line 135
    move-object v3, v0

    .line 136
    goto :goto_1

    .line 137
    :pswitch_f
    sget-object v2, Lmjr;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 138
    .line 139
    invoke-static {p1, v0, v2}, Llqe;->T(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 140
    .line 141
    .line 142
    move-result-object v0

    .line 143
    check-cast v0, Lmjr;

    .line 144
    .line 145
    move-object v2, v0

    .line 146
    goto :goto_1

    .line 147
    :pswitch_10
    sget-object v1, Lmjv;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 148
    .line 149
    invoke-static {p1, v0, v1}, Llqe;->aj(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)[Ljava/lang/Object;

    .line 150
    .line 151
    .line 152
    move-result-object v0

    .line 153
    check-cast v0, [Lmjv;

    .line 154
    .line 155
    move-object v1, v0

    .line 156
    :goto_1
    goto :goto_0

    .line 157
    :cond_0
    invoke-static {p1, p0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 158
    .line 159
    .line 160
    new-instance v0, Lmjx;

    .line 161
    .line 162
    invoke-direct/range {v0 .. v7}, Lmjx;-><init>([Lmjv;Lmjr;Lmjr;Ljava/lang/String;FLjava/lang/String;Z)V

    .line 163
    .line 164
    .line 165
    goto/16 :goto_7

    .line 166
    .line 167
    :pswitch_11
    invoke-static {p1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 168
    .line 169
    .line 170
    move-result p0

    .line 171
    :goto_2
    invoke-virtual {p1}, Landroid/os/Parcel;->dataPosition()I

    .line 172
    .line 173
    .line 174
    move-result v0

    .line 175
    if-ge v0, p0, :cond_2

    .line 176
    .line 177
    invoke-virtual {p1}, Landroid/os/Parcel;->readInt()I

    .line 178
    .line 179
    .line 180
    move-result v0

    .line 181
    int-to-char v1, v0

    .line 182
    if-eq v1, v6, :cond_1

    .line 183
    .line 184
    invoke-static {p1, v0}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 185
    .line 186
    .line 187
    goto :goto_3

    .line 188
    :cond_1
    invoke-static {p1, v0}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 189
    .line 190
    .line 191
    move-result-object v0

    .line 192
    move-object v8, v0

    .line 193
    :goto_3
    goto :goto_2

    .line 194
    :cond_2
    invoke-static {p1, p0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 195
    .line 196
    .line 197
    new-instance p0, Lmjw;

    .line 198
    .line 199
    invoke-direct {p0, v8}, Lmjw;-><init>(Ljava/lang/String;)V

    .line 200
    .line 201
    .line 202
    return-object p0

    .line 203
    :pswitch_12
    invoke-static {p1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 204
    .line 205
    .line 206
    move-result p0

    .line 207
    :goto_4
    invoke-virtual {p1}, Landroid/os/Parcel;->dataPosition()I

    .line 208
    .line 209
    .line 210
    move-result v0

    .line 211
    if-ge v0, p0, :cond_3

    .line 212
    .line 213
    invoke-virtual {p1}, Landroid/os/Parcel;->readInt()I

    .line 214
    .line 215
    .line 216
    move-result v0

    .line 217
    invoke-static {p1, v0}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 218
    .line 219
    .line 220
    goto :goto_4

    .line 221
    :cond_3
    invoke-static {p1, p0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 222
    .line 223
    .line 224
    new-instance p0, Lmjv;

    .line 225
    .line 226
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 227
    .line 228
    .line 229
    return-object p0

    .line 230
    :pswitch_13
    invoke-static {p1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 231
    .line 232
    .line 233
    move-result p0

    .line 234
    move v6, v2

    .line 235
    move v9, v7

    .line 236
    move v10, v9

    .line 237
    move v11, v10

    .line 238
    move-object v1, v8

    .line 239
    move-object v2, v1

    .line 240
    move-object v3, v2

    .line 241
    move-object v4, v3

    .line 242
    move-object v5, v4

    .line 243
    move v8, v11

    .line 244
    move-object v7, v5

    .line 245
    :goto_5
    invoke-virtual {p1}, Landroid/os/Parcel;->dataPosition()I

    .line 246
    .line 247
    .line 248
    move-result v0

    .line 249
    if-ge v0, p0, :cond_4

    .line 250
    .line 251
    invoke-virtual {p1}, Landroid/os/Parcel;->readInt()I

    .line 252
    .line 253
    .line 254
    move-result v0

    .line 255
    int-to-char v12, v0

    .line 256
    packed-switch v12, :pswitch_data_2

    .line 257
    .line 258
    .line 259
    invoke-static {p1, v0}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 260
    .line 261
    .line 262
    goto :goto_6

    .line 263
    :pswitch_14
    invoke-static {p1, v0}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 264
    .line 265
    .line 266
    move-result v0

    .line 267
    move v11, v0

    .line 268
    goto :goto_6

    .line 269
    :pswitch_15
    invoke-static {p1, v0}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 270
    .line 271
    .line 272
    move-result v0

    .line 273
    move v10, v0

    .line 274
    goto :goto_6

    .line 275
    :pswitch_16
    invoke-static {p1, v0}, Llqe;->af(Landroid/os/Parcel;I)Z

    .line 276
    .line 277
    .line 278
    move-result v0

    .line 279
    move v9, v0

    .line 280
    goto :goto_6

    .line 281
    :pswitch_17
    invoke-static {p1, v0}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 282
    .line 283
    .line 284
    move-result v0

    .line 285
    move v8, v0

    .line 286
    goto :goto_6

    .line 287
    :pswitch_18
    invoke-static {p1, v0}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 288
    .line 289
    .line 290
    move-result-object v0

    .line 291
    move-object v7, v0

    .line 292
    goto :goto_6

    .line 293
    :pswitch_19
    invoke-static {p1, v0}, Llqe;->M(Landroid/os/Parcel;I)F

    .line 294
    .line 295
    .line 296
    move-result v0

    .line 297
    move v6, v0

    .line 298
    goto :goto_6

    .line 299
    :pswitch_1a
    invoke-static {p1, v0}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 300
    .line 301
    .line 302
    move-result-object v0

    .line 303
    move-object v5, v0

    .line 304
    goto :goto_6

    .line 305
    :pswitch_1b
    sget-object v4, Lmjr;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 306
    .line 307
    invoke-static {p1, v0, v4}, Llqe;->T(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 308
    .line 309
    .line 310
    move-result-object v0

    .line 311
    check-cast v0, Lmjr;

    .line 312
    .line 313
    move-object v4, v0

    .line 314
    goto :goto_6

    .line 315
    :pswitch_1c
    sget-object v3, Lmjr;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 316
    .line 317
    invoke-static {p1, v0, v3}, Llqe;->T(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 318
    .line 319
    .line 320
    move-result-object v0

    .line 321
    check-cast v0, Lmjr;

    .line 322
    .line 323
    move-object v3, v0

    .line 324
    goto :goto_6

    .line 325
    :pswitch_1d
    sget-object v2, Lmjr;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 326
    .line 327
    invoke-static {p1, v0, v2}, Llqe;->T(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 328
    .line 329
    .line 330
    move-result-object v0

    .line 331
    check-cast v0, Lmjr;

    .line 332
    .line 333
    move-object v2, v0

    .line 334
    goto :goto_6

    .line 335
    :pswitch_1e
    sget-object v1, Lmjx;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 336
    .line 337
    invoke-static {p1, v0, v1}, Llqe;->aj(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)[Ljava/lang/Object;

    .line 338
    .line 339
    .line 340
    move-result-object v0

    .line 341
    check-cast v0, [Lmjx;

    .line 342
    .line 343
    move-object v1, v0

    .line 344
    :goto_6
    goto :goto_5

    .line 345
    :cond_4
    invoke-static {p1, p0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 346
    .line 347
    .line 348
    new-instance v0, Lmju;

    .line 349
    .line 350
    invoke-direct/range {v0 .. v11}, Lmju;-><init>([Lmjx;Lmjr;Lmjr;Lmjr;Ljava/lang/String;FLjava/lang/String;IZII)V

    .line 351
    .line 352
    .line 353
    :goto_7
    move-object p0, v0

    .line 354
    return-object p0

    .line 355
    :pswitch_1f
    invoke-static {p1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 356
    .line 357
    .line 358
    move-result p0

    .line 359
    move v12, v2

    .line 360
    move v8, v7

    .line 361
    move v9, v8

    .line 362
    move v10, v9

    .line 363
    move v11, v10

    .line 364
    :goto_8
    invoke-virtual {p1}, Landroid/os/Parcel;->dataPosition()I

    .line 365
    .line 366
    .line 367
    move-result v2

    .line 368
    if-ge v2, p0, :cond_a

    .line 369
    .line 370
    invoke-virtual {p1}, Landroid/os/Parcel;->readInt()I

    .line 371
    .line 372
    .line 373
    move-result v2

    .line 374
    int-to-char v4, v2

    .line 375
    if-eq v4, v6, :cond_9

    .line 376
    .line 377
    if-eq v4, v5, :cond_8

    .line 378
    .line 379
    if-eq v4, v3, :cond_7

    .line 380
    .line 381
    if-eq v4, v1, :cond_6

    .line 382
    .line 383
    if-eq v4, v0, :cond_5

    .line 384
    .line 385
    invoke-static {p1, v2}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 386
    .line 387
    .line 388
    goto :goto_9

    .line 389
    :cond_5
    invoke-static {p1, v2}, Llqe;->M(Landroid/os/Parcel;I)F

    .line 390
    .line 391
    .line 392
    move-result v2

    .line 393
    move v12, v2

    .line 394
    goto :goto_9

    .line 395
    :cond_6
    invoke-static {p1, v2}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 396
    .line 397
    .line 398
    move-result v2

    .line 399
    move v11, v2

    .line 400
    goto :goto_9

    .line 401
    :cond_7
    invoke-static {p1, v2}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 402
    .line 403
    .line 404
    move-result v2

    .line 405
    move v10, v2

    .line 406
    goto :goto_9

    .line 407
    :cond_8
    invoke-static {p1, v2}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 408
    .line 409
    .line 410
    move-result v2

    .line 411
    move v9, v2

    .line 412
    goto :goto_9

    .line 413
    :cond_9
    invoke-static {p1, v2}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 414
    .line 415
    .line 416
    move-result v2

    .line 417
    move v8, v2

    .line 418
    :goto_9
    goto :goto_8

    .line 419
    :cond_a
    invoke-static {p1, p0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 420
    .line 421
    .line 422
    new-instance v7, Lmjr;

    .line 423
    .line 424
    invoke-direct/range {v7 .. v12}, Lmjr;-><init>(IIIIF)V

    .line 425
    .line 426
    .line 427
    goto/16 :goto_14

    .line 428
    .line 429
    :pswitch_20
    invoke-static {p1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 430
    .line 431
    .line 432
    move-result p0

    .line 433
    const-wide/16 v8, 0x0

    .line 434
    .line 435
    move v10, v7

    .line 436
    move v13, v10

    .line 437
    move-wide v11, v8

    .line 438
    move v8, v13

    .line 439
    move v9, v8

    .line 440
    :goto_a
    invoke-virtual {p1}, Landroid/os/Parcel;->dataPosition()I

    .line 441
    .line 442
    .line 443
    move-result v2

    .line 444
    if-ge v2, p0, :cond_10

    .line 445
    .line 446
    invoke-virtual {p1}, Landroid/os/Parcel;->readInt()I

    .line 447
    .line 448
    .line 449
    move-result v2

    .line 450
    int-to-char v4, v2

    .line 451
    if-eq v4, v6, :cond_f

    .line 452
    .line 453
    if-eq v4, v5, :cond_e

    .line 454
    .line 455
    if-eq v4, v3, :cond_d

    .line 456
    .line 457
    if-eq v4, v1, :cond_c

    .line 458
    .line 459
    if-eq v4, v0, :cond_b

    .line 460
    .line 461
    invoke-static {p1, v2}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 462
    .line 463
    .line 464
    goto :goto_b

    .line 465
    :cond_b
    invoke-static {p1, v2}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 466
    .line 467
    .line 468
    move-result v2

    .line 469
    move v13, v2

    .line 470
    goto :goto_b

    .line 471
    :cond_c
    invoke-static {p1, v2}, Llqe;->Q(Landroid/os/Parcel;I)J

    .line 472
    .line 473
    .line 474
    move-result-wide v11

    .line 475
    goto :goto_b

    .line 476
    :cond_d
    invoke-static {p1, v2}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 477
    .line 478
    .line 479
    move-result v2

    .line 480
    move v10, v2

    .line 481
    goto :goto_b

    .line 482
    :cond_e
    invoke-static {p1, v2}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 483
    .line 484
    .line 485
    move-result v2

    .line 486
    move v9, v2

    .line 487
    goto :goto_b

    .line 488
    :cond_f
    invoke-static {p1, v2}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 489
    .line 490
    .line 491
    move-result v2

    .line 492
    move v8, v2

    .line 493
    :goto_b
    goto :goto_a

    .line 494
    :cond_10
    invoke-static {p1, p0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 495
    .line 496
    .line 497
    new-instance v7, Lmjq;

    .line 498
    .line 499
    invoke-direct/range {v7 .. v13}, Lmjq;-><init>(IIIJI)V

    .line 500
    .line 501
    .line 502
    goto/16 :goto_14

    .line 503
    .line 504
    :pswitch_21
    invoke-static {p1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 505
    .line 506
    .line 507
    move-result p0

    .line 508
    move v0, v7

    .line 509
    move v1, v0

    .line 510
    :goto_c
    invoke-virtual {p1}, Landroid/os/Parcel;->dataPosition()I

    .line 511
    .line 512
    .line 513
    move-result v2

    .line 514
    if-ge v2, p0, :cond_14

    .line 515
    .line 516
    invoke-virtual {p1}, Landroid/os/Parcel;->readInt()I

    .line 517
    .line 518
    .line 519
    move-result v2

    .line 520
    int-to-char v4, v2

    .line 521
    if-eq v4, v6, :cond_13

    .line 522
    .line 523
    if-eq v4, v5, :cond_12

    .line 524
    .line 525
    if-eq v4, v3, :cond_11

    .line 526
    .line 527
    invoke-static {p1, v2}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 528
    .line 529
    .line 530
    goto :goto_d

    .line 531
    :cond_11
    invoke-static {p1, v2}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 532
    .line 533
    .line 534
    move-result v1

    .line 535
    goto :goto_d

    .line 536
    :cond_12
    invoke-static {p1, v2}, Llqe;->af(Landroid/os/Parcel;I)Z

    .line 537
    .line 538
    .line 539
    move-result v0

    .line 540
    goto :goto_d

    .line 541
    :cond_13
    invoke-static {p1, v2}, Llqe;->af(Landroid/os/Parcel;I)Z

    .line 542
    .line 543
    .line 544
    move-result v2

    .line 545
    move v7, v2

    .line 546
    :goto_d
    goto :goto_c

    .line 547
    :cond_14
    invoke-static {p1, p0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 548
    .line 549
    .line 550
    new-instance p0, Lmjb;

    .line 551
    .line 552
    invoke-direct {p0, v7, v0, v1}, Lmjb;-><init>(ZZI)V

    .line 553
    .line 554
    .line 555
    return-object p0

    .line 556
    :pswitch_22
    invoke-static {p1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 557
    .line 558
    .line 559
    move-result p0

    .line 560
    move v0, v7

    .line 561
    :goto_e
    invoke-virtual {p1}, Landroid/os/Parcel;->dataPosition()I

    .line 562
    .line 563
    .line 564
    move-result v1

    .line 565
    if-ge v1, p0, :cond_17

    .line 566
    .line 567
    invoke-virtual {p1}, Landroid/os/Parcel;->readInt()I

    .line 568
    .line 569
    .line 570
    move-result v1

    .line 571
    int-to-char v2, v1

    .line 572
    if-eq v2, v6, :cond_16

    .line 573
    .line 574
    if-eq v2, v5, :cond_15

    .line 575
    .line 576
    invoke-static {p1, v1}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 577
    .line 578
    .line 579
    goto :goto_f

    .line 580
    :cond_15
    invoke-static {p1, v1}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 581
    .line 582
    .line 583
    move-result v0

    .line 584
    goto :goto_f

    .line 585
    :cond_16
    invoke-static {p1, v1}, Llqe;->af(Landroid/os/Parcel;I)Z

    .line 586
    .line 587
    .line 588
    move-result v1

    .line 589
    move v7, v1

    .line 590
    :goto_f
    goto :goto_e

    .line 591
    :cond_17
    invoke-static {p1, p0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 592
    .line 593
    .line 594
    new-instance p0, Lmiv;

    .line 595
    .line 596
    invoke-direct {p0, v7, v0}, Lmiv;-><init>(ZI)V

    .line 597
    .line 598
    .line 599
    return-object p0

    .line 600
    :pswitch_23
    invoke-static {p1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 601
    .line 602
    .line 603
    move-result p0

    .line 604
    move v0, v7

    .line 605
    :goto_10
    invoke-virtual {p1}, Landroid/os/Parcel;->dataPosition()I

    .line 606
    .line 607
    .line 608
    move-result v1

    .line 609
    if-ge v1, p0, :cond_1b

    .line 610
    .line 611
    invoke-virtual {p1}, Landroid/os/Parcel;->readInt()I

    .line 612
    .line 613
    .line 614
    move-result v1

    .line 615
    int-to-char v2, v1

    .line 616
    if-eq v2, v4, :cond_1a

    .line 617
    .line 618
    if-eq v2, v6, :cond_19

    .line 619
    .line 620
    if-eq v2, v5, :cond_18

    .line 621
    .line 622
    invoke-static {p1, v1}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 623
    .line 624
    .line 625
    goto :goto_11

    .line 626
    :cond_18
    invoke-static {p1, v1}, Llqe;->af(Landroid/os/Parcel;I)Z

    .line 627
    .line 628
    .line 629
    move-result v0

    .line 630
    goto :goto_11

    .line 631
    :cond_19
    invoke-static {p1, v1}, Llqe;->af(Landroid/os/Parcel;I)Z

    .line 632
    .line 633
    .line 634
    move-result v1

    .line 635
    move v7, v1

    .line 636
    goto :goto_11

    .line 637
    :cond_1a
    sget-object v2, Lmit;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 638
    .line 639
    invoke-static {p1, v1, v2}, Llqe;->ab(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)Ljava/util/ArrayList;

    .line 640
    .line 641
    .line 642
    move-result-object v1

    .line 643
    move-object v8, v1

    .line 644
    :goto_11
    goto :goto_10

    .line 645
    :cond_1b
    invoke-static {p1, p0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 646
    .line 647
    .line 648
    new-instance p0, Lmiu;

    .line 649
    .line 650
    invoke-direct {p0, v8, v7, v0}, Lmiu;-><init>(Ljava/util/List;ZZ)V

    .line 651
    .line 652
    .line 653
    return-object p0

    .line 654
    :pswitch_24
    invoke-static {p1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 655
    .line 656
    .line 657
    move-result p0

    .line 658
    move-object v9, v8

    .line 659
    move-object v10, v9

    .line 660
    move-object v11, v10

    .line 661
    move-object v12, v11

    .line 662
    :goto_12
    invoke-virtual {p1}, Landroid/os/Parcel;->dataPosition()I

    .line 663
    .line 664
    .line 665
    move-result v0

    .line 666
    if-ge v0, p0, :cond_21

    .line 667
    .line 668
    invoke-virtual {p1}, Landroid/os/Parcel;->readInt()I

    .line 669
    .line 670
    .line 671
    move-result v0

    .line 672
    int-to-char v2, v0

    .line 673
    if-eq v2, v4, :cond_20

    .line 674
    .line 675
    if-eq v2, v6, :cond_1f

    .line 676
    .line 677
    if-eq v2, v5, :cond_1e

    .line 678
    .line 679
    if-eq v2, v3, :cond_1d

    .line 680
    .line 681
    if-eq v2, v1, :cond_1c

    .line 682
    .line 683
    invoke-static {p1, v0}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 684
    .line 685
    .line 686
    goto :goto_13

    .line 687
    :cond_1c
    sget-object v2, Lmhk;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 688
    .line 689
    invoke-static {p1, v0, v2}, Llqe;->ab(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)Ljava/util/ArrayList;

    .line 690
    .line 691
    .line 692
    move-result-object v0

    .line 693
    move-object v12, v0

    .line 694
    goto :goto_13

    .line 695
    :cond_1d
    sget-object v2, Lmhk;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 696
    .line 697
    invoke-static {p1, v0, v2}, Llqe;->ab(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)Ljava/util/ArrayList;

    .line 698
    .line 699
    .line 700
    move-result-object v0

    .line 701
    move-object v11, v0

    .line 702
    goto :goto_13

    .line 703
    :cond_1e
    sget-object v2, Lmhl;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 704
    .line 705
    invoke-static {p1, v0, v2}, Llqe;->T(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 706
    .line 707
    .line 708
    move-result-object v0

    .line 709
    check-cast v0, Lmhl;

    .line 710
    .line 711
    move-object v10, v0

    .line 712
    goto :goto_13

    .line 713
    :cond_1f
    sget-object v2, Lmhg;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 714
    .line 715
    invoke-static {p1, v0, v2}, Llqe;->T(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 716
    .line 717
    .line 718
    move-result-object v0

    .line 719
    check-cast v0, Lmhg;

    .line 720
    .line 721
    move-object v9, v0

    .line 722
    goto :goto_13

    .line 723
    :cond_20
    sget-object v2, Lmhf;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 724
    .line 725
    invoke-static {p1, v0, v2}, Llqe;->T(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 726
    .line 727
    .line 728
    move-result-object v0

    .line 729
    check-cast v0, Lmhf;

    .line 730
    .line 731
    move-object v8, v0

    .line 732
    :goto_13
    goto :goto_12

    .line 733
    :cond_21
    invoke-static {p1, p0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 734
    .line 735
    .line 736
    new-instance v7, Lmhm;

    .line 737
    .line 738
    invoke-direct/range {v7 .. v12}, Lmhm;-><init>(Lmhf;Lmhg;Lmhl;Ljava/util/List;Ljava/util/List;)V

    .line 739
    .line 740
    .line 741
    :goto_14
    move-object p0, v7

    .line 742
    goto :goto_18

    .line 743
    :pswitch_25
    invoke-static {p1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 744
    .line 745
    .line 746
    move-result p0

    .line 747
    move-object v0, v8

    .line 748
    move-object v1, v0

    .line 749
    move-object v2, v1

    .line 750
    :goto_15
    invoke-virtual {p1}, Landroid/os/Parcel;->dataPosition()I

    .line 751
    .line 752
    .line 753
    move-result v3

    .line 754
    if-ge v3, p0, :cond_27

    .line 755
    .line 756
    invoke-virtual {p1}, Landroid/os/Parcel;->readInt()I

    .line 757
    .line 758
    .line 759
    move-result v3

    .line 760
    int-to-char v9, v3

    .line 761
    if-eq v9, v4, :cond_26

    .line 762
    .line 763
    if-eq v9, v6, :cond_25

    .line 764
    .line 765
    if-eq v9, v5, :cond_22

    .line 766
    .line 767
    invoke-static {p1, v3}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 768
    .line 769
    .line 770
    goto :goto_17

    .line 771
    :cond_22
    invoke-static {p1, v3}, Llqe;->O(Landroid/os/Parcel;I)I

    .line 772
    .line 773
    .line 774
    move-result v2

    .line 775
    invoke-virtual {p1}, Landroid/os/Parcel;->dataPosition()I

    .line 776
    .line 777
    .line 778
    move-result v3

    .line 779
    if-nez v2, :cond_23

    .line 780
    .line 781
    move-object v2, v8

    .line 782
    goto :goto_17

    .line 783
    :cond_23
    new-instance v9, Ljava/util/ArrayList;

    .line 784
    .line 785
    invoke-direct {v9}, Ljava/util/ArrayList;-><init>()V

    .line 786
    .line 787
    .line 788
    invoke-virtual {p1}, Landroid/os/Parcel;->readInt()I

    .line 789
    .line 790
    .line 791
    move-result v10

    .line 792
    move v11, v7

    .line 793
    :goto_16
    if-ge v11, v10, :cond_24

    .line 794
    .line 795
    invoke-virtual {p1}, Landroid/os/Parcel;->readInt()I

    .line 796
    .line 797
    .line 798
    move-result v12

    .line 799
    invoke-static {v12}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 800
    .line 801
    .line 802
    move-result-object v12

    .line 803
    invoke-virtual {v9, v12}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 804
    .line 805
    .line 806
    add-int/lit8 v11, v11, 0x1

    .line 807
    .line 808
    goto :goto_16

    .line 809
    :cond_24
    add-int/2addr v3, v2

    .line 810
    invoke-virtual {p1, v3}, Landroid/os/Parcel;->setDataPosition(I)V

    .line 811
    .line 812
    .line 813
    move-object v2, v9

    .line 814
    goto :goto_17

    .line 815
    :cond_25
    invoke-static {p1, v3}, Llqe;->ag(Landroid/os/Parcel;I)[B

    .line 816
    .line 817
    .line 818
    move-result-object v1

    .line 819
    goto :goto_17

    .line 820
    :cond_26
    invoke-static {p1, v3}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 821
    .line 822
    .line 823
    move-result-object v0

    .line 824
    :goto_17
    goto :goto_15

    .line 825
    :cond_27
    invoke-static {p1, p0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 826
    .line 827
    .line 828
    new-instance p0, Lmit;

    .line 829
    .line 830
    invoke-direct {p0, v0, v1, v2}, Lmit;-><init>(Ljava/lang/String;[BLjava/util/List;)V

    .line 831
    .line 832
    .line 833
    :goto_18
    return-object p0

    .line 834
    nop

    .line 835
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_25
        :pswitch_24
        :pswitch_23
        :pswitch_22
        :pswitch_21
        :pswitch_20
        :pswitch_1f
        :pswitch_13
        :pswitch_12
        :pswitch_11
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

    .line 836
    .line 837
    .line 838
    .line 839
    .line 840
    .line 841
    .line 842
    .line 843
    .line 844
    .line 845
    .line 846
    .line 847
    .line 848
    .line 849
    .line 850
    .line 851
    .line 852
    .line 853
    .line 854
    .line 855
    .line 856
    .line 857
    .line 858
    .line 859
    .line 860
    .line 861
    .line 862
    .line 863
    .line 864
    .line 865
    .line 866
    .line 867
    .line 868
    .line 869
    .line 870
    .line 871
    .line 872
    .line 873
    .line 874
    .line 875
    .line 876
    .line 877
    .line 878
    .line 879
    :pswitch_data_1
    .packed-switch 0x2
        :pswitch_10
        :pswitch_f
        :pswitch_e
        :pswitch_d
        :pswitch_c
        :pswitch_b
        :pswitch_a
    .end packed-switch

    .line 880
    .line 881
    .line 882
    .line 883
    .line 884
    .line 885
    .line 886
    .line 887
    .line 888
    .line 889
    .line 890
    .line 891
    .line 892
    .line 893
    .line 894
    .line 895
    .line 896
    .line 897
    :pswitch_data_2
    .packed-switch 0x2
        :pswitch_1e
        :pswitch_1d
        :pswitch_1c
        :pswitch_1b
        :pswitch_1a
        :pswitch_19
        :pswitch_18
        :pswitch_17
        :pswitch_16
        :pswitch_15
        :pswitch_14
    .end packed-switch
.end method

.method public final synthetic newArray(I)[Ljava/lang/Object;
    .locals 0

    .line 1
    iget p0, p0, Lmis;->$cid:I

    .line 2
    .line 3
    packed-switch p0, :pswitch_data_0

    .line 4
    .line 5
    .line 6
    new-array p0, p1, [Lsfp;

    .line 7
    .line 8
    return-object p0

    .line 9
    :pswitch_0
    new-array p0, p1, [Lsfn;

    .line 10
    .line 11
    return-object p0

    .line 12
    :pswitch_1
    new-array p0, p1, [Lmqo;

    .line 13
    .line 14
    return-object p0

    .line 15
    :pswitch_2
    new-array p0, p1, [Lmqm;

    .line 16
    .line 17
    return-object p0

    .line 18
    :pswitch_3
    new-array p0, p1, [Lmqn;

    .line 19
    .line 20
    return-object p0

    .line 21
    :pswitch_4
    new-array p0, p1, [Lmql;

    .line 22
    .line 23
    return-object p0

    .line 24
    :pswitch_5
    new-array p0, p1, [Lmqk;

    .line 25
    .line 26
    return-object p0

    .line 27
    :pswitch_6
    new-array p0, p1, [Lmqj;

    .line 28
    .line 29
    return-object p0

    .line 30
    :pswitch_7
    new-array p0, p1, [Lmqi;

    .line 31
    .line 32
    return-object p0

    .line 33
    :pswitch_8
    new-array p0, p1, [Lcom/google/android/libraries/handwriting/base/RecognitionResult;

    .line 34
    .line 35
    return-object p0

    .line 36
    :pswitch_9
    new-array p0, p1, [Lmjx;

    .line 37
    .line 38
    return-object p0

    .line 39
    :pswitch_a
    new-array p0, p1, [Lmjw;

    .line 40
    .line 41
    return-object p0

    .line 42
    :pswitch_b
    new-array p0, p1, [Lmjv;

    .line 43
    .line 44
    return-object p0

    .line 45
    :pswitch_c
    new-array p0, p1, [Lmju;

    .line 46
    .line 47
    return-object p0

    .line 48
    :pswitch_d
    new-array p0, p1, [Lmjr;

    .line 49
    .line 50
    return-object p0

    .line 51
    :pswitch_e
    new-array p0, p1, [Lmjq;

    .line 52
    .line 53
    return-object p0

    .line 54
    :pswitch_f
    new-array p0, p1, [Lmjb;

    .line 55
    .line 56
    return-object p0

    .line 57
    :pswitch_10
    new-array p0, p1, [Lmiv;

    .line 58
    .line 59
    return-object p0

    .line 60
    :pswitch_11
    new-array p0, p1, [Lmiu;

    .line 61
    .line 62
    return-object p0

    .line 63
    :pswitch_12
    new-array p0, p1, [Lmhm;

    .line 64
    .line 65
    return-object p0

    .line 66
    :pswitch_13
    new-array p0, p1, [Lmit;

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
