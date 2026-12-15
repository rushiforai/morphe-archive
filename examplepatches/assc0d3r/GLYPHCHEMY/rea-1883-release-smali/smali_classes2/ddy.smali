.class public final Lddy;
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
    iput p1, p0, Lddy;->$cid:I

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
    .locals 12

    .line 1
    iget p0, p0, Lddy;->$cid:I

    .line 2
    .line 3
    const/4 v0, 0x4

    .line 4
    const/4 v1, 0x3

    .line 5
    const/4 v2, 0x2

    .line 6
    const-string v3, "parcel"

    .line 7
    .line 8
    const/4 v4, 0x1

    .line 9
    const/4 v5, 0x0

    .line 10
    const/4 v6, 0x0

    .line 11
    packed-switch p0, :pswitch_data_0

    .line 12
    .line 13
    .line 14
    invoke-static {p1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 15
    .line 16
    .line 17
    move-result p0

    .line 18
    goto/16 :goto_15

    .line 19
    .line 20
    :pswitch_0
    invoke-static {p1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 21
    .line 22
    .line 23
    move-result p0

    .line 24
    move-object v0, v6

    .line 25
    move-object v3, v0

    .line 26
    :goto_0
    invoke-virtual {p1}, Landroid/os/Parcel;->dataPosition()I

    .line 27
    .line 28
    .line 29
    move-result v5

    .line 30
    if-ge v5, p0, :cond_3

    .line 31
    .line 32
    invoke-virtual {p1}, Landroid/os/Parcel;->readInt()I

    .line 33
    .line 34
    .line 35
    move-result v5

    .line 36
    int-to-char v7, v5

    .line 37
    if-eq v7, v4, :cond_2

    .line 38
    .line 39
    if-eq v7, v2, :cond_1

    .line 40
    .line 41
    if-eq v7, v1, :cond_0

    .line 42
    .line 43
    invoke-static {p1, v5}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 44
    .line 45
    .line 46
    goto :goto_1

    .line 47
    :cond_0
    invoke-static {p1, v5}, Llqe;->R(Landroid/os/Parcel;I)Landroid/os/Bundle;

    .line 48
    .line 49
    .line 50
    move-result-object v3

    .line 51
    goto :goto_1

    .line 52
    :cond_1
    invoke-static {p1, v5}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 53
    .line 54
    .line 55
    move-result-object v0

    .line 56
    goto :goto_1

    .line 57
    :cond_2
    invoke-static {p1, v5}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 58
    .line 59
    .line 60
    move-result-object v5

    .line 61
    move-object v6, v5

    .line 62
    :goto_1
    goto :goto_0

    .line 63
    :cond_3
    invoke-static {p1, p0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 64
    .line 65
    .line 66
    new-instance p0, Lemx;

    .line 67
    .line 68
    invoke-direct {p0, v6, v0, v3}, Lemx;-><init>(Ljava/lang/String;Ljava/lang/String;Landroid/os/Bundle;)V

    .line 69
    .line 70
    .line 71
    return-object p0

    .line 72
    :pswitch_1
    invoke-static {p1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 73
    .line 74
    .line 75
    move-result p0

    .line 76
    move-object v3, v6

    .line 77
    move-object v5, v3

    .line 78
    move-object v7, v5

    .line 79
    :goto_2
    invoke-virtual {p1}, Landroid/os/Parcel;->dataPosition()I

    .line 80
    .line 81
    .line 82
    move-result v8

    .line 83
    if-ge v8, p0, :cond_8

    .line 84
    .line 85
    invoke-virtual {p1}, Landroid/os/Parcel;->readInt()I

    .line 86
    .line 87
    .line 88
    move-result v8

    .line 89
    int-to-char v9, v8

    .line 90
    if-eq v9, v4, :cond_7

    .line 91
    .line 92
    if-eq v9, v2, :cond_6

    .line 93
    .line 94
    if-eq v9, v1, :cond_5

    .line 95
    .line 96
    if-eq v9, v0, :cond_4

    .line 97
    .line 98
    invoke-static {p1, v8}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 99
    .line 100
    .line 101
    goto :goto_3

    .line 102
    :cond_4
    sget-object v7, Leol;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 103
    .line 104
    invoke-static {p1, v8, v7}, Llqe;->T(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 105
    .line 106
    .line 107
    move-result-object v7

    .line 108
    check-cast v7, Leol;

    .line 109
    .line 110
    goto :goto_3

    .line 111
    :cond_5
    sget-object v5, Leol;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 112
    .line 113
    invoke-static {p1, v8, v5}, Llqe;->T(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 114
    .line 115
    .line 116
    move-result-object v5

    .line 117
    check-cast v5, Leol;

    .line 118
    .line 119
    goto :goto_3

    .line 120
    :cond_6
    invoke-static {p1, v8}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 121
    .line 122
    .line 123
    move-result-object v3

    .line 124
    goto :goto_3

    .line 125
    :cond_7
    invoke-static {p1, v8}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 126
    .line 127
    .line 128
    move-result-object v6

    .line 129
    :goto_3
    goto :goto_2

    .line 130
    :cond_8
    invoke-static {p1, p0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 131
    .line 132
    .line 133
    new-instance p0, Lemw;

    .line 134
    .line 135
    invoke-direct {p0, v6, v3, v5, v7}, Lemw;-><init>(Ljava/lang/String;Ljava/lang/String;Leol;Leol;)V

    .line 136
    .line 137
    .line 138
    return-object p0

    .line 139
    :pswitch_2
    invoke-static {p1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 140
    .line 141
    .line 142
    move-result p0

    .line 143
    :goto_4
    invoke-virtual {p1}, Landroid/os/Parcel;->dataPosition()I

    .line 144
    .line 145
    .line 146
    move-result v0

    .line 147
    if-ge v0, p0, :cond_b

    .line 148
    .line 149
    invoke-virtual {p1}, Landroid/os/Parcel;->readInt()I

    .line 150
    .line 151
    .line 152
    move-result v0

    .line 153
    int-to-char v1, v0

    .line 154
    if-eq v1, v4, :cond_a

    .line 155
    .line 156
    if-eq v1, v2, :cond_9

    .line 157
    .line 158
    invoke-static {p1, v0}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 159
    .line 160
    .line 161
    goto :goto_5

    .line 162
    :cond_9
    invoke-static {p1, v0}, Llqe;->aa(Landroid/os/Parcel;I)Ljava/util/ArrayList;

    .line 163
    .line 164
    .line 165
    move-result-object v0

    .line 166
    move-object v6, v0

    .line 167
    goto :goto_5

    .line 168
    :cond_a
    invoke-static {p1, v0}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 169
    .line 170
    .line 171
    move-result v0

    .line 172
    move v5, v0

    .line 173
    :goto_5
    goto :goto_4

    .line 174
    :cond_b
    invoke-static {p1, p0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 175
    .line 176
    .line 177
    new-instance p0, Lemv;

    .line 178
    .line 179
    invoke-direct {p0, v5, v6}, Lemv;-><init>(ILjava/util/List;)V

    .line 180
    .line 181
    .line 182
    return-object p0

    .line 183
    :pswitch_3
    invoke-static {p1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 184
    .line 185
    .line 186
    move-result p0

    .line 187
    move-object v3, v6

    .line 188
    move-object v5, v3

    .line 189
    move-object v7, v5

    .line 190
    :goto_6
    invoke-virtual {p1}, Landroid/os/Parcel;->dataPosition()I

    .line 191
    .line 192
    .line 193
    move-result v8

    .line 194
    if-ge v8, p0, :cond_10

    .line 195
    .line 196
    invoke-virtual {p1}, Landroid/os/Parcel;->readInt()I

    .line 197
    .line 198
    .line 199
    move-result v8

    .line 200
    int-to-char v9, v8

    .line 201
    if-eq v9, v4, :cond_f

    .line 202
    .line 203
    if-eq v9, v2, :cond_e

    .line 204
    .line 205
    if-eq v9, v1, :cond_d

    .line 206
    .line 207
    if-eq v9, v0, :cond_c

    .line 208
    .line 209
    invoke-static {p1, v8}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 210
    .line 211
    .line 212
    goto :goto_7

    .line 213
    :cond_c
    invoke-static {p1, v8}, Llqe;->ag(Landroid/os/Parcel;I)[B

    .line 214
    .line 215
    .line 216
    move-result-object v7

    .line 217
    goto :goto_7

    .line 218
    :cond_d
    invoke-static {p1, v8}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 219
    .line 220
    .line 221
    move-result-object v5

    .line 222
    goto :goto_7

    .line 223
    :cond_e
    invoke-static {p1, v8}, Llqe;->R(Landroid/os/Parcel;I)Landroid/os/Bundle;

    .line 224
    .line 225
    .line 226
    move-result-object v3

    .line 227
    goto :goto_7

    .line 228
    :cond_f
    invoke-static {p1, v8}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 229
    .line 230
    .line 231
    move-result-object v6

    .line 232
    :goto_7
    goto :goto_6

    .line 233
    :cond_10
    invoke-static {p1, p0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 234
    .line 235
    .line 236
    new-instance p0, Lemu;

    .line 237
    .line 238
    invoke-direct {p0, v6, v3, v5, v7}, Lemu;-><init>(Ljava/lang/String;Landroid/os/Bundle;Ljava/lang/String;[B)V

    .line 239
    .line 240
    .line 241
    return-object p0

    .line 242
    :pswitch_4
    invoke-static {p1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 243
    .line 244
    .line 245
    move-result p0

    .line 246
    const-wide/16 v0, 0x0

    .line 247
    .line 248
    const-wide/16 v2, 0x0

    .line 249
    .line 250
    move-wide v8, v0

    .line 251
    move v1, v5

    .line 252
    move v4, v1

    .line 253
    move-object v7, v6

    .line 254
    move-object v10, v7

    .line 255
    move-wide v5, v2

    .line 256
    move v3, v4

    .line 257
    move-object v2, v10

    .line 258
    :goto_8
    invoke-virtual {p1}, Landroid/os/Parcel;->dataPosition()I

    .line 259
    .line 260
    .line 261
    move-result v0

    .line 262
    if-ge v0, p0, :cond_11

    .line 263
    .line 264
    invoke-virtual {p1}, Landroid/os/Parcel;->readInt()I

    .line 265
    .line 266
    .line 267
    move-result v0

    .line 268
    int-to-char v11, v0

    .line 269
    packed-switch v11, :pswitch_data_1

    .line 270
    .line 271
    .line 272
    invoke-static {p1, v0}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 273
    .line 274
    .line 275
    goto :goto_9

    .line 276
    :pswitch_5
    invoke-static {p1, v0}, Llqe;->R(Landroid/os/Parcel;I)Landroid/os/Bundle;

    .line 277
    .line 278
    .line 279
    move-result-object v0

    .line 280
    move-object v10, v0

    .line 281
    goto :goto_9

    .line 282
    :pswitch_6
    invoke-static {p1, v0}, Llqe;->Q(Landroid/os/Parcel;I)J

    .line 283
    .line 284
    .line 285
    move-result-wide v8

    .line 286
    goto :goto_9

    .line 287
    :pswitch_7
    sget-object v7, Lemt;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 288
    .line 289
    invoke-static {p1, v0, v7}, Llqe;->ab(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)Ljava/util/ArrayList;

    .line 290
    .line 291
    .line 292
    move-result-object v0

    .line 293
    move-object v7, v0

    .line 294
    goto :goto_9

    .line 295
    :pswitch_8
    invoke-static {p1, v0}, Llqe;->L(Landroid/os/Parcel;I)D

    .line 296
    .line 297
    .line 298
    move-result-wide v5

    .line 299
    goto :goto_9

    .line 300
    :pswitch_9
    invoke-static {p1, v0}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 301
    .line 302
    .line 303
    move-result v0

    .line 304
    move v4, v0

    .line 305
    goto :goto_9

    .line 306
    :pswitch_a
    invoke-static {p1, v0}, Llqe;->af(Landroid/os/Parcel;I)Z

    .line 307
    .line 308
    .line 309
    move-result v0

    .line 310
    move v3, v0

    .line 311
    goto :goto_9

    .line 312
    :pswitch_b
    invoke-static {p1, v0}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 313
    .line 314
    .line 315
    move-result-object v0

    .line 316
    move-object v2, v0

    .line 317
    goto :goto_9

    .line 318
    :pswitch_c
    invoke-static {p1, v0}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 319
    .line 320
    .line 321
    move-result v0

    .line 322
    move v1, v0

    .line 323
    :goto_9
    goto :goto_8

    .line 324
    :cond_11
    invoke-static {p1, p0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 325
    .line 326
    .line 327
    new-instance v0, Lemt;

    .line 328
    .line 329
    invoke-direct/range {v0 .. v10}, Lemt;-><init>(ILjava/lang/String;ZIDLjava/util/List;JLandroid/os/Bundle;)V

    .line 330
    .line 331
    .line 332
    goto/16 :goto_14

    .line 333
    .line 334
    :pswitch_d
    invoke-static {p1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 335
    .line 336
    .line 337
    move-result p0

    .line 338
    move-object v0, v6

    .line 339
    :goto_a
    invoke-virtual {p1}, Landroid/os/Parcel;->dataPosition()I

    .line 340
    .line 341
    .line 342
    move-result v3

    .line 343
    if-ge v3, p0, :cond_15

    .line 344
    .line 345
    invoke-virtual {p1}, Landroid/os/Parcel;->readInt()I

    .line 346
    .line 347
    .line 348
    move-result v3

    .line 349
    int-to-char v7, v3

    .line 350
    if-eq v7, v4, :cond_14

    .line 351
    .line 352
    if-eq v7, v2, :cond_13

    .line 353
    .line 354
    if-eq v7, v1, :cond_12

    .line 355
    .line 356
    invoke-static {p1, v3}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 357
    .line 358
    .line 359
    goto :goto_b

    .line 360
    :cond_12
    sget-object v0, Lemo;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 361
    .line 362
    invoke-static {p1, v3, v0}, Llqe;->T(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 363
    .line 364
    .line 365
    move-result-object v0

    .line 366
    check-cast v0, Lemo;

    .line 367
    .line 368
    goto :goto_b

    .line 369
    :cond_13
    sget-object v6, Lenw;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 370
    .line 371
    invoke-static {p1, v3, v6}, Llqe;->T(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 372
    .line 373
    .line 374
    move-result-object v3

    .line 375
    check-cast v3, Lenw;

    .line 376
    .line 377
    move-object v6, v3

    .line 378
    goto :goto_b

    .line 379
    :cond_14
    invoke-static {p1, v3}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 380
    .line 381
    .line 382
    move-result v3

    .line 383
    move v5, v3

    .line 384
    :goto_b
    goto :goto_a

    .line 385
    :cond_15
    invoke-static {p1, p0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 386
    .line 387
    .line 388
    new-instance p0, Lems;

    .line 389
    .line 390
    invoke-direct {p0, v5, v6, v0}, Lems;-><init>(ILenw;Lemo;)V

    .line 391
    .line 392
    .line 393
    return-object p0

    .line 394
    :pswitch_e
    invoke-static {p1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 395
    .line 396
    .line 397
    move-result p0

    .line 398
    move v3, v5

    .line 399
    move-object v7, v6

    .line 400
    :goto_c
    invoke-virtual {p1}, Landroid/os/Parcel;->dataPosition()I

    .line 401
    .line 402
    .line 403
    move-result v8

    .line 404
    if-ge v8, p0, :cond_1a

    .line 405
    .line 406
    invoke-virtual {p1}, Landroid/os/Parcel;->readInt()I

    .line 407
    .line 408
    .line 409
    move-result v8

    .line 410
    int-to-char v9, v8

    .line 411
    if-eq v9, v4, :cond_19

    .line 412
    .line 413
    if-eq v9, v2, :cond_18

    .line 414
    .line 415
    if-eq v9, v1, :cond_17

    .line 416
    .line 417
    if-eq v9, v0, :cond_16

    .line 418
    .line 419
    invoke-static {p1, v8}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 420
    .line 421
    .line 422
    goto :goto_d

    .line 423
    :cond_16
    invoke-static {p1, v8}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 424
    .line 425
    .line 426
    move-result-object v7

    .line 427
    goto :goto_d

    .line 428
    :cond_17
    invoke-static {p1, v8}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 429
    .line 430
    .line 431
    move-result-object v6

    .line 432
    goto :goto_d

    .line 433
    :cond_18
    invoke-static {p1, v8}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 434
    .line 435
    .line 436
    move-result v3

    .line 437
    goto :goto_d

    .line 438
    :cond_19
    invoke-static {p1, v8}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 439
    .line 440
    .line 441
    move-result v5

    .line 442
    :goto_d
    goto :goto_c

    .line 443
    :cond_1a
    invoke-static {p1, p0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 444
    .line 445
    .line 446
    new-instance p0, Lemr;

    .line 447
    .line 448
    invoke-direct {p0, v5, v3, v6, v7}, Lemr;-><init>(IILjava/lang/String;Ljava/lang/String;)V

    .line 449
    .line 450
    .line 451
    return-object p0

    .line 452
    :pswitch_f
    invoke-static {p1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 453
    .line 454
    .line 455
    move-result p0

    .line 456
    :goto_e
    invoke-virtual {p1}, Landroid/os/Parcel;->dataPosition()I

    .line 457
    .line 458
    .line 459
    move-result v0

    .line 460
    if-ge v0, p0, :cond_1c

    .line 461
    .line 462
    invoke-virtual {p1}, Landroid/os/Parcel;->readInt()I

    .line 463
    .line 464
    .line 465
    move-result v0

    .line 466
    int-to-char v1, v0

    .line 467
    if-eq v1, v4, :cond_1b

    .line 468
    .line 469
    invoke-static {p1, v0}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 470
    .line 471
    .line 472
    goto :goto_f

    .line 473
    :cond_1b
    sget-object v1, Lemr;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 474
    .line 475
    invoke-static {p1, v0, v1}, Llqe;->ab(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)Ljava/util/ArrayList;

    .line 476
    .line 477
    .line 478
    move-result-object v0

    .line 479
    move-object v6, v0

    .line 480
    :goto_f
    goto :goto_e

    .line 481
    :cond_1c
    invoke-static {p1, p0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 482
    .line 483
    .line 484
    new-instance p0, Lemq;

    .line 485
    .line 486
    invoke-direct {p0, v6}, Lemq;-><init>(Ljava/util/List;)V

    .line 487
    .line 488
    .line 489
    return-object p0

    .line 490
    :pswitch_10
    invoke-static {p1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 491
    .line 492
    .line 493
    move-result p0

    .line 494
    move v7, v5

    .line 495
    move-object v8, v6

    .line 496
    move-object v9, v8

    .line 497
    move-object v10, v9

    .line 498
    move v6, v7

    .line 499
    :goto_10
    invoke-virtual {p1}, Landroid/os/Parcel;->dataPosition()I

    .line 500
    .line 501
    .line 502
    move-result v3

    .line 503
    if-ge v3, p0, :cond_22

    .line 504
    .line 505
    invoke-virtual {p1}, Landroid/os/Parcel;->readInt()I

    .line 506
    .line 507
    .line 508
    move-result v3

    .line 509
    int-to-char v5, v3

    .line 510
    if-eq v5, v4, :cond_21

    .line 511
    .line 512
    if-eq v5, v2, :cond_20

    .line 513
    .line 514
    if-eq v5, v1, :cond_1f

    .line 515
    .line 516
    if-eq v5, v0, :cond_1e

    .line 517
    .line 518
    const/4 v11, 0x5

    .line 519
    if-eq v5, v11, :cond_1d

    .line 520
    .line 521
    invoke-static {p1, v3}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 522
    .line 523
    .line 524
    goto :goto_11

    .line 525
    :cond_1d
    sget-object v5, Lenu;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 526
    .line 527
    invoke-static {p1, v3, v5}, Llqe;->T(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 528
    .line 529
    .line 530
    move-result-object v3

    .line 531
    check-cast v3, Lenu;

    .line 532
    .line 533
    move-object v10, v3

    .line 534
    goto :goto_11

    .line 535
    :cond_1e
    sget-object v5, Leon;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 536
    .line 537
    invoke-static {p1, v3, v5}, Llqe;->T(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 538
    .line 539
    .line 540
    move-result-object v3

    .line 541
    check-cast v3, Leon;

    .line 542
    .line 543
    move-object v9, v3

    .line 544
    goto :goto_11

    .line 545
    :cond_1f
    invoke-static {p1, v3}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 546
    .line 547
    .line 548
    move-result-object v3

    .line 549
    move-object v8, v3

    .line 550
    goto :goto_11

    .line 551
    :cond_20
    invoke-static {p1, v3}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 552
    .line 553
    .line 554
    move-result v3

    .line 555
    move v7, v3

    .line 556
    goto :goto_11

    .line 557
    :cond_21
    invoke-static {p1, v3}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 558
    .line 559
    .line 560
    move-result v3

    .line 561
    move v6, v3

    .line 562
    :goto_11
    goto :goto_10

    .line 563
    :cond_22
    invoke-static {p1, p0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 564
    .line 565
    .line 566
    new-instance v5, Lemo;

    .line 567
    .line 568
    invoke-direct/range {v5 .. v10}, Lemo;-><init>(IILjava/lang/String;Leon;Lenu;)V

    .line 569
    .line 570
    .line 571
    move-object p0, v5

    .line 572
    return-object p0

    .line 573
    :pswitch_11
    invoke-static {p1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 574
    .line 575
    .line 576
    move-result p0

    .line 577
    move v3, v5

    .line 578
    move v4, v3

    .line 579
    move v7, v4

    .line 580
    move v9, v7

    .line 581
    move-object v1, v6

    .line 582
    move-object v2, v1

    .line 583
    move-object v8, v2

    .line 584
    move v6, v9

    .line 585
    :goto_12
    invoke-virtual {p1}, Landroid/os/Parcel;->dataPosition()I

    .line 586
    .line 587
    .line 588
    move-result v0

    .line 589
    if-ge v0, p0, :cond_23

    .line 590
    .line 591
    invoke-virtual {p1}, Landroid/os/Parcel;->readInt()I

    .line 592
    .line 593
    .line 594
    move-result v0

    .line 595
    int-to-char v10, v0

    .line 596
    packed-switch v10, :pswitch_data_2

    .line 597
    .line 598
    .line 599
    invoke-static {p1, v0}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 600
    .line 601
    .line 602
    goto :goto_13

    .line 603
    :pswitch_12
    invoke-static {p1, v0}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 604
    .line 605
    .line 606
    move-result v0

    .line 607
    move v9, v0

    .line 608
    goto :goto_13

    .line 609
    :pswitch_13
    invoke-static {p1, v0}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 610
    .line 611
    .line 612
    move-result-object v0

    .line 613
    move-object v8, v0

    .line 614
    goto :goto_13

    .line 615
    :pswitch_14
    invoke-static {p1, v0}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 616
    .line 617
    .line 618
    move-result v0

    .line 619
    move v7, v0

    .line 620
    goto :goto_13

    .line 621
    :pswitch_15
    invoke-static {p1, v0}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 622
    .line 623
    .line 624
    move-result v0

    .line 625
    move v6, v0

    .line 626
    goto :goto_13

    .line 627
    :pswitch_16
    invoke-static {p1, v0}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 628
    .line 629
    .line 630
    move-result v0

    .line 631
    move v5, v0

    .line 632
    goto :goto_13

    .line 633
    :pswitch_17
    invoke-static {p1, v0}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 634
    .line 635
    .line 636
    move-result v0

    .line 637
    move v4, v0

    .line 638
    goto :goto_13

    .line 639
    :pswitch_18
    invoke-static {p1, v0}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 640
    .line 641
    .line 642
    move-result v0

    .line 643
    move v3, v0

    .line 644
    goto :goto_13

    .line 645
    :pswitch_19
    invoke-static {p1, v0}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 646
    .line 647
    .line 648
    move-result-object v0

    .line 649
    move-object v2, v0

    .line 650
    goto :goto_13

    .line 651
    :pswitch_1a
    invoke-static {p1, v0}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 652
    .line 653
    .line 654
    move-result-object v0

    .line 655
    move-object v1, v0

    .line 656
    :goto_13
    goto :goto_12

    .line 657
    :cond_23
    invoke-static {p1, p0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 658
    .line 659
    .line 660
    new-instance v0, Lemn;

    .line 661
    .line 662
    invoke-direct/range {v0 .. v9}, Lemn;-><init>(Ljava/lang/String;Ljava/lang/String;IIIIILjava/lang/String;I)V

    .line 663
    .line 664
    .line 665
    :goto_14
    move-object p0, v0

    .line 666
    return-object p0

    .line 667
    :pswitch_1b
    new-instance p0, Ldsn;

    .line 668
    .line 669
    invoke-direct {p0, p1}, Ldsn;-><init>(Landroid/os/Parcel;)V

    .line 670
    .line 671
    .line 672
    return-object p0

    .line 673
    :pswitch_1c
    invoke-static {p1, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 674
    .line 675
    .line 676
    new-instance p0, Lcom/android/personalcontext/ace/client/prototype/richcard/RichCardError;

    .line 677
    .line 678
    invoke-virtual {p1}, Landroid/os/Parcel;->readString()Ljava/lang/String;

    .line 679
    .line 680
    .line 681
    move-result-object v0

    .line 682
    invoke-virtual {p1}, Landroid/os/Parcel;->readString()Ljava/lang/String;

    .line 683
    .line 684
    .line 685
    move-result-object p1

    .line 686
    invoke-direct {p0, v0, p1}, Lcom/android/personalcontext/ace/client/prototype/richcard/RichCardError;-><init>(Ljava/lang/String;Ljava/lang/String;)V

    .line 687
    .line 688
    .line 689
    return-object p0

    .line 690
    :pswitch_1d
    invoke-static {p1, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 691
    .line 692
    .line 693
    invoke-virtual {p1}, Landroid/os/Parcel;->readInt()I

    .line 694
    .line 695
    .line 696
    new-instance p0, Lcom/android/personalcontext/ace/client/prototype/clientaction/UnknownParams;

    .line 697
    .line 698
    invoke-direct {p0}, Lcom/android/personalcontext/ace/client/prototype/clientaction/UnknownParams;-><init>()V

    .line 699
    .line 700
    .line 701
    return-object p0

    .line 702
    :pswitch_1e
    invoke-static {p1, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 703
    .line 704
    .line 705
    new-instance p0, Lcom/android/personalcontext/ace/client/prototype/clientaction/TextPasteParams;

    .line 706
    .line 707
    invoke-virtual {p1}, Landroid/os/Parcel;->readString()Ljava/lang/String;

    .line 708
    .line 709
    .line 710
    move-result-object p1

    .line 711
    invoke-direct {p0, p1}, Lcom/android/personalcontext/ace/client/prototype/clientaction/TextPasteParams;-><init>(Ljava/lang/String;)V

    .line 712
    .line 713
    .line 714
    goto :goto_17

    .line 715
    :pswitch_1f
    invoke-static {p1, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 716
    .line 717
    .line 718
    new-instance p0, Lcom/android/personalcontext/ace/client/prototype/clientaction/ShowCardsParams;

    .line 719
    .line 720
    invoke-virtual {p1}, Landroid/os/Parcel;->readString()Ljava/lang/String;

    .line 721
    .line 722
    .line 723
    move-result-object v0

    .line 724
    invoke-virtual {p1}, Landroid/os/Parcel;->createStringArrayList()Ljava/util/ArrayList;

    .line 725
    .line 726
    .line 727
    move-result-object v1

    .line 728
    const-class v2, Lcom/android/personalcontext/ace/client/prototype/clientaction/ShowCardsParams;

    .line 729
    .line 730
    invoke-virtual {v2}, Ljava/lang/Class;->getClassLoader()Ljava/lang/ClassLoader;

    .line 731
    .line 732
    .line 733
    move-result-object v3

    .line 734
    invoke-virtual {p1, v3}, Landroid/os/Parcel;->readBundle(Ljava/lang/ClassLoader;)Landroid/os/Bundle;

    .line 735
    .line 736
    .line 737
    move-result-object v3

    .line 738
    invoke-virtual {v2}, Ljava/lang/Class;->getClassLoader()Ljava/lang/ClassLoader;

    .line 739
    .line 740
    .line 741
    move-result-object v2

    .line 742
    invoke-virtual {p1, v2}, Landroid/os/Parcel;->readParcelable(Ljava/lang/ClassLoader;)Landroid/os/Parcelable;

    .line 743
    .line 744
    .line 745
    move-result-object p1

    .line 746
    check-cast p1, Landroid/app/PendingIntent;

    .line 747
    .line 748
    invoke-direct {p0, v0, v1, v3, p1}, Lcom/android/personalcontext/ace/client/prototype/clientaction/ShowCardsParams;-><init>(Ljava/lang/String;Ljava/util/List;Landroid/os/Bundle;Landroid/app/PendingIntent;)V

    .line 749
    .line 750
    .line 751
    goto :goto_17

    .line 752
    :pswitch_20
    invoke-static {p1, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 753
    .line 754
    .line 755
    new-instance p0, Lcom/android/personalcontext/ace/client/prototype/clientaction/SharePhotoParams;

    .line 756
    .line 757
    invoke-virtual {p1}, Landroid/os/Parcel;->readString()Ljava/lang/String;

    .line 758
    .line 759
    .line 760
    move-result-object p1

    .line 761
    invoke-direct {p0, p1}, Lcom/android/personalcontext/ace/client/prototype/clientaction/SharePhotoParams;-><init>(Ljava/lang/String;)V

    .line 762
    .line 763
    .line 764
    goto :goto_17

    .line 765
    :pswitch_21
    invoke-static {p1, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 766
    .line 767
    .line 768
    invoke-virtual {p1}, Landroid/os/Parcel;->readInt()I

    .line 769
    .line 770
    .line 771
    new-instance p0, Lcom/android/personalcontext/ace/client/prototype/clientaction/ShareLiveLocationParams;

    .line 772
    .line 773
    invoke-direct {p0}, Lcom/android/personalcontext/ace/client/prototype/clientaction/ShareLiveLocationParams;-><init>()V

    .line 774
    .line 775
    .line 776
    goto :goto_17

    .line 777
    :pswitch_22
    invoke-static {p1, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 778
    .line 779
    .line 780
    invoke-virtual {p1}, Landroid/os/Parcel;->readInt()I

    .line 781
    .line 782
    .line 783
    new-instance p0, Lcom/android/personalcontext/ace/client/prototype/clientaction/FullScreenRequestParams;

    .line 784
    .line 785
    invoke-direct {p0}, Lcom/android/personalcontext/ace/client/prototype/clientaction/FullScreenRequestParams;-><init>()V

    .line 786
    .line 787
    .line 788
    goto :goto_17

    .line 789
    :pswitch_23
    new-instance p0, Landroidx/versionedparcelable/ParcelImpl;

    .line 790
    .line 791
    invoke-direct {p0, p1}, Landroidx/versionedparcelable/ParcelImpl;-><init>(Landroid/os/Parcel;)V

    .line 792
    .line 793
    .line 794
    goto :goto_17

    .line 795
    :pswitch_24
    new-instance p0, Lddz;

    .line 796
    .line 797
    invoke-direct {p0, p1}, Lddz;-><init>(Landroid/os/Parcel;)V

    .line 798
    .line 799
    .line 800
    goto :goto_17

    .line 801
    :goto_15
    invoke-virtual {p1}, Landroid/os/Parcel;->dataPosition()I

    .line 802
    .line 803
    .line 804
    move-result v0

    .line 805
    if-ge v0, p0, :cond_25

    .line 806
    .line 807
    invoke-virtual {p1}, Landroid/os/Parcel;->readInt()I

    .line 808
    .line 809
    .line 810
    move-result v0

    .line 811
    int-to-char v1, v0

    .line 812
    if-eq v1, v4, :cond_24

    .line 813
    .line 814
    invoke-static {p1, v0}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 815
    .line 816
    .line 817
    goto :goto_16

    .line 818
    :cond_24
    sget-object v1, Lemw;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 819
    .line 820
    invoke-static {p1, v0, v1}, Llqe;->ab(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)Ljava/util/ArrayList;

    .line 821
    .line 822
    .line 823
    move-result-object v0

    .line 824
    move-object v6, v0

    .line 825
    :goto_16
    goto :goto_15

    .line 826
    :cond_25
    invoke-static {p1, p0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 827
    .line 828
    .line 829
    new-instance p0, Lemy;

    .line 830
    .line 831
    invoke-direct {p0, v6}, Lemy;-><init>(Ljava/util/List;)V

    .line 832
    .line 833
    .line 834
    :goto_17
    return-object p0

    .line 835
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_24
        :pswitch_23
        :pswitch_22
        :pswitch_21
        :pswitch_20
        :pswitch_1f
        :pswitch_1e
        :pswitch_1d
        :pswitch_1c
        :pswitch_1b
        :pswitch_11
        :pswitch_10
        :pswitch_f
        :pswitch_e
        :pswitch_d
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
    .packed-switch 0x1
        :pswitch_c
        :pswitch_b
        :pswitch_a
        :pswitch_9
        :pswitch_8
        :pswitch_7
        :pswitch_6
        :pswitch_5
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
    .line 898
    .line 899
    :pswitch_data_2
    .packed-switch 0x1
        :pswitch_1a
        :pswitch_19
        :pswitch_18
        :pswitch_17
        :pswitch_16
        :pswitch_15
        :pswitch_14
        :pswitch_13
        :pswitch_12
    .end packed-switch
.end method

.method public final synthetic newArray(I)[Ljava/lang/Object;
    .locals 0

    .line 1
    iget p0, p0, Lddy;->$cid:I

    .line 2
    .line 3
    packed-switch p0, :pswitch_data_0

    .line 4
    .line 5
    .line 6
    new-array p0, p1, [Lemy;

    .line 7
    .line 8
    return-object p0

    .line 9
    :pswitch_0
    new-array p0, p1, [Lemx;

    .line 10
    .line 11
    return-object p0

    .line 12
    :pswitch_1
    new-array p0, p1, [Lemw;

    .line 13
    .line 14
    return-object p0

    .line 15
    :pswitch_2
    new-array p0, p1, [Lemv;

    .line 16
    .line 17
    return-object p0

    .line 18
    :pswitch_3
    new-array p0, p1, [Lemu;

    .line 19
    .line 20
    return-object p0

    .line 21
    :pswitch_4
    new-array p0, p1, [Lemt;

    .line 22
    .line 23
    return-object p0

    .line 24
    :pswitch_5
    new-array p0, p1, [Lems;

    .line 25
    .line 26
    return-object p0

    .line 27
    :pswitch_6
    new-array p0, p1, [Lemr;

    .line 28
    .line 29
    return-object p0

    .line 30
    :pswitch_7
    new-array p0, p1, [Lemq;

    .line 31
    .line 32
    return-object p0

    .line 33
    :pswitch_8
    new-array p0, p1, [Lemo;

    .line 34
    .line 35
    return-object p0

    .line 36
    :pswitch_9
    new-array p0, p1, [Lemn;

    .line 37
    .line 38
    return-object p0

    .line 39
    :pswitch_a
    new-array p0, p1, [Ldsn;

    .line 40
    .line 41
    return-object p0

    .line 42
    :pswitch_b
    new-array p0, p1, [Lcom/android/personalcontext/ace/client/prototype/richcard/RichCardError;

    .line 43
    .line 44
    return-object p0

    .line 45
    :pswitch_c
    new-array p0, p1, [Lcom/android/personalcontext/ace/client/prototype/clientaction/UnknownParams;

    .line 46
    .line 47
    return-object p0

    .line 48
    :pswitch_d
    new-array p0, p1, [Lcom/android/personalcontext/ace/client/prototype/clientaction/TextPasteParams;

    .line 49
    .line 50
    return-object p0

    .line 51
    :pswitch_e
    new-array p0, p1, [Lcom/android/personalcontext/ace/client/prototype/clientaction/ShowCardsParams;

    .line 52
    .line 53
    return-object p0

    .line 54
    :pswitch_f
    new-array p0, p1, [Lcom/android/personalcontext/ace/client/prototype/clientaction/SharePhotoParams;

    .line 55
    .line 56
    return-object p0

    .line 57
    :pswitch_10
    new-array p0, p1, [Lcom/android/personalcontext/ace/client/prototype/clientaction/ShareLiveLocationParams;

    .line 58
    .line 59
    return-object p0

    .line 60
    :pswitch_11
    new-array p0, p1, [Lcom/android/personalcontext/ace/client/prototype/clientaction/FullScreenRequestParams;

    .line 61
    .line 62
    return-object p0

    .line 63
    :pswitch_12
    new-array p0, p1, [Landroidx/versionedparcelable/ParcelImpl;

    .line 64
    .line 65
    return-object p0

    .line 66
    :pswitch_13
    new-array p0, p1, [Lddz;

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
