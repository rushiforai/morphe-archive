.class public final Llsf;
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
    iput p1, p0, Llsf;->$cid:I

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
    iget p0, p0, Llsf;->$cid:I

    .line 2
    .line 3
    const/4 v0, 0x3

    .line 4
    const/4 v1, 0x4

    .line 5
    const/4 v2, 0x0

    .line 6
    const/4 v3, 0x2

    .line 7
    const/4 v4, 0x1

    .line 8
    const/4 v5, 0x0

    .line 9
    packed-switch p0, :pswitch_data_0

    .line 10
    .line 11
    .line 12
    invoke-static {p1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 13
    .line 14
    .line 15
    move-result p0

    .line 16
    goto/16 :goto_28

    .line 17
    .line 18
    :pswitch_0
    invoke-static {p1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 19
    .line 20
    .line 21
    move-result p0

    .line 22
    :goto_0
    invoke-virtual {p1}, Landroid/os/Parcel;->dataPosition()I

    .line 23
    .line 24
    .line 25
    move-result v0

    .line 26
    if-ge v0, p0, :cond_2

    .line 27
    .line 28
    invoke-virtual {p1}, Landroid/os/Parcel;->readInt()I

    .line 29
    .line 30
    .line 31
    move-result v0

    .line 32
    int-to-char v1, v0

    .line 33
    if-eq v1, v4, :cond_1

    .line 34
    .line 35
    if-eq v1, v3, :cond_0

    .line 36
    .line 37
    invoke-static {p1, v0}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 38
    .line 39
    .line 40
    goto :goto_1

    .line 41
    :cond_0
    invoke-static {p1, v0}, Llqe;->ah(Landroid/os/Parcel;I)[I

    .line 42
    .line 43
    .line 44
    move-result-object v0

    .line 45
    move-object v5, v0

    .line 46
    goto :goto_1

    .line 47
    :cond_1
    invoke-static {p1, v0}, Llqe;->af(Landroid/os/Parcel;I)Z

    .line 48
    .line 49
    .line 50
    move-result v0

    .line 51
    move v2, v0

    .line 52
    :goto_1
    goto :goto_0

    .line 53
    :cond_2
    invoke-static {p1, p0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 54
    .line 55
    .line 56
    new-instance p0, Lmcw;

    .line 57
    .line 58
    invoke-direct {p0, v2, v5}, Lmcw;-><init>(Z[I)V

    .line 59
    .line 60
    .line 61
    return-object p0

    .line 62
    :pswitch_1
    invoke-static {p1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 63
    .line 64
    .line 65
    move-result p0

    .line 66
    move-object v0, v5

    .line 67
    :goto_2
    invoke-virtual {p1}, Landroid/os/Parcel;->dataPosition()I

    .line 68
    .line 69
    .line 70
    move-result v1

    .line 71
    if-ge v1, p0, :cond_5

    .line 72
    .line 73
    invoke-virtual {p1}, Landroid/os/Parcel;->readInt()I

    .line 74
    .line 75
    .line 76
    move-result v1

    .line 77
    int-to-char v2, v1

    .line 78
    if-eq v2, v4, :cond_4

    .line 79
    .line 80
    if-eq v2, v3, :cond_3

    .line 81
    .line 82
    invoke-static {p1, v1}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 83
    .line 84
    .line 85
    goto :goto_3

    .line 86
    :cond_3
    invoke-static {p1, v1}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 87
    .line 88
    .line 89
    move-result-object v0

    .line 90
    goto :goto_3

    .line 91
    :cond_4
    sget-object v2, Lmdx;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 92
    .line 93
    invoke-static {p1, v1, v2}, Llqe;->aj(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)[Ljava/lang/Object;

    .line 94
    .line 95
    .line 96
    move-result-object v1

    .line 97
    check-cast v1, [Lmdx;

    .line 98
    .line 99
    move-object v5, v1

    .line 100
    :goto_3
    goto :goto_2

    .line 101
    :cond_5
    invoke-static {p1, p0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 102
    .line 103
    .line 104
    new-instance p0, Lmcv;

    .line 105
    .line 106
    invoke-direct {p0, v5, v0}, Lmcv;-><init>([Lmdx;Ljava/lang/String;)V

    .line 107
    .line 108
    .line 109
    return-object p0

    .line 110
    :pswitch_2
    invoke-static {p1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 111
    .line 112
    .line 113
    move-result p0

    .line 114
    move-object v6, v5

    .line 115
    move-object v7, v6

    .line 116
    move-object v8, v7

    .line 117
    move-object v9, v8

    .line 118
    move-object v10, v9

    .line 119
    :goto_4
    invoke-virtual {p1}, Landroid/os/Parcel;->dataPosition()I

    .line 120
    .line 121
    .line 122
    move-result v2

    .line 123
    if-ge v2, p0, :cond_b

    .line 124
    .line 125
    invoke-virtual {p1}, Landroid/os/Parcel;->readInt()I

    .line 126
    .line 127
    .line 128
    move-result v2

    .line 129
    int-to-char v5, v2

    .line 130
    if-eq v5, v4, :cond_a

    .line 131
    .line 132
    if-eq v5, v3, :cond_9

    .line 133
    .line 134
    if-eq v5, v0, :cond_8

    .line 135
    .line 136
    if-eq v5, v1, :cond_7

    .line 137
    .line 138
    const/4 v11, 0x5

    .line 139
    if-eq v5, v11, :cond_6

    .line 140
    .line 141
    invoke-static {p1, v2}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 142
    .line 143
    .line 144
    goto :goto_5

    .line 145
    :cond_6
    sget-object v5, Lmcv;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 146
    .line 147
    invoke-static {p1, v2, v5}, Llqe;->T(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 148
    .line 149
    .line 150
    move-result-object v2

    .line 151
    check-cast v2, Lmcv;

    .line 152
    .line 153
    move-object v10, v2

    .line 154
    goto :goto_5

    .line 155
    :cond_7
    sget-object v5, Lmdy;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 156
    .line 157
    invoke-static {p1, v2, v5}, Llqe;->aj(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)[Ljava/lang/Object;

    .line 158
    .line 159
    .line 160
    move-result-object v2

    .line 161
    check-cast v2, [Lmdy;

    .line 162
    .line 163
    move-object v9, v2

    .line 164
    goto :goto_5

    .line 165
    :cond_8
    sget-object v5, Landroid/graphics/Bitmap;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 166
    .line 167
    invoke-static {p1, v2, v5}, Llqe;->T(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 168
    .line 169
    .line 170
    move-result-object v2

    .line 171
    check-cast v2, Landroid/graphics/Bitmap;

    .line 172
    .line 173
    move-object v8, v2

    .line 174
    goto :goto_5

    .line 175
    :cond_9
    sget-object v5, Landroid/graphics/Bitmap;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 176
    .line 177
    invoke-static {p1, v2, v5}, Llqe;->T(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 178
    .line 179
    .line 180
    move-result-object v2

    .line 181
    check-cast v2, Landroid/graphics/Bitmap;

    .line 182
    .line 183
    move-object v7, v2

    .line 184
    goto :goto_5

    .line 185
    :cond_a
    sget-object v5, Lmdv;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 186
    .line 187
    invoke-static {p1, v2, v5}, Llqe;->aj(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)[Ljava/lang/Object;

    .line 188
    .line 189
    .line 190
    move-result-object v2

    .line 191
    check-cast v2, [Lmdv;

    .line 192
    .line 193
    move-object v6, v2

    .line 194
    :goto_5
    goto :goto_4

    .line 195
    :cond_b
    invoke-static {p1, p0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 196
    .line 197
    .line 198
    new-instance v5, Lmcu;

    .line 199
    .line 200
    invoke-direct/range {v5 .. v10}, Lmcu;-><init>([Lmdv;Landroid/graphics/Bitmap;Landroid/graphics/Bitmap;[Lmdy;Lmcv;)V

    .line 201
    .line 202
    .line 203
    move-object p0, v5

    .line 204
    return-object p0

    .line 205
    :pswitch_3
    invoke-static {p1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 206
    .line 207
    .line 208
    move-result p0

    .line 209
    :goto_6
    invoke-virtual {p1}, Landroid/os/Parcel;->dataPosition()I

    .line 210
    .line 211
    .line 212
    move-result v0

    .line 213
    if-ge v0, p0, :cond_d

    .line 214
    .line 215
    invoke-virtual {p1}, Landroid/os/Parcel;->readInt()I

    .line 216
    .line 217
    .line 218
    move-result v0

    .line 219
    int-to-char v1, v0

    .line 220
    if-eq v1, v4, :cond_c

    .line 221
    .line 222
    invoke-static {p1, v0}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 223
    .line 224
    .line 225
    goto :goto_7

    .line 226
    :cond_c
    sget-object v1, Lmdu;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 227
    .line 228
    invoke-static {p1, v0, v1}, Llqe;->aj(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)[Ljava/lang/Object;

    .line 229
    .line 230
    .line 231
    move-result-object v0

    .line 232
    check-cast v0, [Lmdu;

    .line 233
    .line 234
    move-object v5, v0

    .line 235
    :goto_7
    goto :goto_6

    .line 236
    :cond_d
    invoke-static {p1, p0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 237
    .line 238
    .line 239
    new-instance p0, Lmct;

    .line 240
    .line 241
    invoke-direct {p0, v5}, Lmct;-><init>([Lmdu;)V

    .line 242
    .line 243
    .line 244
    return-object p0

    .line 245
    :pswitch_4
    invoke-static {p1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 246
    .line 247
    .line 248
    move-result p0

    .line 249
    :goto_8
    invoke-virtual {p1}, Landroid/os/Parcel;->dataPosition()I

    .line 250
    .line 251
    .line 252
    move-result v0

    .line 253
    if-ge v0, p0, :cond_f

    .line 254
    .line 255
    invoke-virtual {p1}, Landroid/os/Parcel;->readInt()I

    .line 256
    .line 257
    .line 258
    move-result v0

    .line 259
    int-to-char v1, v0

    .line 260
    if-eq v1, v4, :cond_e

    .line 261
    .line 262
    invoke-static {p1, v0}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 263
    .line 264
    .line 265
    goto :goto_9

    .line 266
    :cond_e
    sget-object v1, Lmdq;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 267
    .line 268
    invoke-static {p1, v0, v1}, Llqe;->T(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 269
    .line 270
    .line 271
    move-result-object v0

    .line 272
    check-cast v0, Lmdq;

    .line 273
    .line 274
    move-object v5, v0

    .line 275
    :goto_9
    goto :goto_8

    .line 276
    :cond_f
    invoke-static {p1, p0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 277
    .line 278
    .line 279
    new-instance p0, Lmcs;

    .line 280
    .line 281
    invoke-direct {p0, v5}, Lmcs;-><init>(Lmdq;)V

    .line 282
    .line 283
    .line 284
    return-object p0

    .line 285
    :pswitch_5
    invoke-static {p1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 286
    .line 287
    .line 288
    move-result p0

    .line 289
    move-object v0, v5

    .line 290
    :goto_a
    invoke-virtual {p1}, Landroid/os/Parcel;->dataPosition()I

    .line 291
    .line 292
    .line 293
    move-result v6

    .line 294
    if-ge v6, p0, :cond_13

    .line 295
    .line 296
    invoke-virtual {p1}, Landroid/os/Parcel;->readInt()I

    .line 297
    .line 298
    .line 299
    move-result v6

    .line 300
    int-to-char v7, v6

    .line 301
    if-eq v7, v4, :cond_12

    .line 302
    .line 303
    if-eq v7, v3, :cond_11

    .line 304
    .line 305
    if-eq v7, v1, :cond_10

    .line 306
    .line 307
    invoke-static {p1, v6}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 308
    .line 309
    .line 310
    goto :goto_b

    .line 311
    :cond_10
    invoke-static {p1, v6}, Llqe;->al(Landroid/os/Parcel;I)[[B

    .line 312
    .line 313
    .line 314
    move-result-object v0

    .line 315
    goto :goto_b

    .line 316
    :cond_11
    sget-object v5, Landroid/app/PendingIntent;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 317
    .line 318
    invoke-static {p1, v6, v5}, Llqe;->T(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 319
    .line 320
    .line 321
    move-result-object v5

    .line 322
    check-cast v5, Landroid/app/PendingIntent;

    .line 323
    .line 324
    goto :goto_b

    .line 325
    :cond_12
    invoke-static {p1, v6}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 326
    .line 327
    .line 328
    move-result v2

    .line 329
    :goto_b
    goto :goto_a

    .line 330
    :cond_13
    invoke-static {p1, p0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 331
    .line 332
    .line 333
    new-instance p0, Lmcr;

    .line 334
    .line 335
    invoke-direct {p0, v2, v5, v0}, Lmcr;-><init>(ILandroid/app/PendingIntent;[[B)V

    .line 336
    .line 337
    .line 338
    return-object p0

    .line 339
    :pswitch_6
    invoke-static {p1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 340
    .line 341
    .line 342
    move-result p0

    .line 343
    :goto_c
    invoke-virtual {p1}, Landroid/os/Parcel;->dataPosition()I

    .line 344
    .line 345
    .line 346
    move-result v0

    .line 347
    if-ge v0, p0, :cond_16

    .line 348
    .line 349
    invoke-virtual {p1}, Landroid/os/Parcel;->readInt()I

    .line 350
    .line 351
    .line 352
    move-result v0

    .line 353
    int-to-char v1, v0

    .line 354
    if-eq v1, v4, :cond_15

    .line 355
    .line 356
    if-eq v1, v3, :cond_14

    .line 357
    .line 358
    invoke-static {p1, v0}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 359
    .line 360
    .line 361
    goto :goto_d

    .line 362
    :cond_14
    invoke-static {p1, v0}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 363
    .line 364
    .line 365
    move-result v0

    .line 366
    move v2, v0

    .line 367
    goto :goto_d

    .line 368
    :cond_15
    sget-object v1, Lmdl;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 369
    .line 370
    invoke-static {p1, v0, v1}, Llqe;->aj(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)[Ljava/lang/Object;

    .line 371
    .line 372
    .line 373
    move-result-object v0

    .line 374
    check-cast v0, [Lmdl;

    .line 375
    .line 376
    move-object v5, v0

    .line 377
    :goto_d
    goto :goto_c

    .line 378
    :cond_16
    invoke-static {p1, p0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 379
    .line 380
    .line 381
    new-instance p0, Lmcq;

    .line 382
    .line 383
    invoke-direct {p0, v5, v2}, Lmcq;-><init>([Lmdl;I)V

    .line 384
    .line 385
    .line 386
    return-object p0

    .line 387
    :pswitch_7
    invoke-static {p1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 388
    .line 389
    .line 390
    move-result p0

    .line 391
    :goto_e
    invoke-virtual {p1}, Landroid/os/Parcel;->dataPosition()I

    .line 392
    .line 393
    .line 394
    move-result v0

    .line 395
    if-ge v0, p0, :cond_18

    .line 396
    .line 397
    invoke-virtual {p1}, Landroid/os/Parcel;->readInt()I

    .line 398
    .line 399
    .line 400
    move-result v0

    .line 401
    int-to-char v1, v0

    .line 402
    if-eq v1, v3, :cond_17

    .line 403
    .line 404
    invoke-static {p1, v0}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 405
    .line 406
    .line 407
    goto :goto_f

    .line 408
    :cond_17
    sget-object v1, Lmdj;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 409
    .line 410
    invoke-static {p1, v0, v1}, Llqe;->aj(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)[Ljava/lang/Object;

    .line 411
    .line 412
    .line 413
    move-result-object v0

    .line 414
    check-cast v0, [Lmdj;

    .line 415
    .line 416
    move-object v5, v0

    .line 417
    :goto_f
    goto :goto_e

    .line 418
    :cond_18
    invoke-static {p1, p0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 419
    .line 420
    .line 421
    new-instance p0, Lmcp;

    .line 422
    .line 423
    invoke-direct {p0, v5}, Lmcp;-><init>([Lmdj;)V

    .line 424
    .line 425
    .line 426
    return-object p0

    .line 427
    :pswitch_8
    invoke-static {p1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 428
    .line 429
    .line 430
    move-result p0

    .line 431
    :goto_10
    invoke-virtual {p1}, Landroid/os/Parcel;->dataPosition()I

    .line 432
    .line 433
    .line 434
    move-result v0

    .line 435
    if-ge v0, p0, :cond_1a

    .line 436
    .line 437
    invoke-virtual {p1}, Landroid/os/Parcel;->readInt()I

    .line 438
    .line 439
    .line 440
    move-result v0

    .line 441
    int-to-char v1, v0

    .line 442
    if-eq v1, v4, :cond_19

    .line 443
    .line 444
    invoke-static {p1, v0}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 445
    .line 446
    .line 447
    goto :goto_11

    .line 448
    :cond_19
    sget-object v1, Lmdc;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 449
    .line 450
    invoke-static {p1, v0, v1}, Llqe;->aj(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)[Ljava/lang/Object;

    .line 451
    .line 452
    .line 453
    move-result-object v0

    .line 454
    check-cast v0, [Lmdc;

    .line 455
    .line 456
    move-object v5, v0

    .line 457
    :goto_11
    goto :goto_10

    .line 458
    :cond_1a
    invoke-static {p1, p0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 459
    .line 460
    .line 461
    new-instance p0, Lmco;

    .line 462
    .line 463
    invoke-direct {p0, v5}, Lmco;-><init>([Lmdc;)V

    .line 464
    .line 465
    .line 466
    return-object p0

    .line 467
    :pswitch_9
    invoke-static {p1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 468
    .line 469
    .line 470
    move-result p0

    .line 471
    const-wide/16 v0, 0x0

    .line 472
    .line 473
    :goto_12
    invoke-virtual {p1}, Landroid/os/Parcel;->dataPosition()I

    .line 474
    .line 475
    .line 476
    move-result v2

    .line 477
    if-ge v2, p0, :cond_1c

    .line 478
    .line 479
    invoke-virtual {p1}, Landroid/os/Parcel;->readInt()I

    .line 480
    .line 481
    .line 482
    move-result v2

    .line 483
    int-to-char v3, v2

    .line 484
    if-eq v3, v4, :cond_1b

    .line 485
    .line 486
    invoke-static {p1, v2}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 487
    .line 488
    .line 489
    goto :goto_13

    .line 490
    :cond_1b
    invoke-static {p1, v2}, Llqe;->Q(Landroid/os/Parcel;I)J

    .line 491
    .line 492
    .line 493
    move-result-wide v0

    .line 494
    :goto_13
    goto :goto_12

    .line 495
    :cond_1c
    invoke-static {p1, p0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 496
    .line 497
    .line 498
    new-instance p0, Lmcn;

    .line 499
    .line 500
    invoke-direct {p0, v0, v1}, Lmcn;-><init>(J)V

    .line 501
    .line 502
    .line 503
    return-object p0

    .line 504
    :pswitch_a
    invoke-static {p1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 505
    .line 506
    .line 507
    move-result p0

    .line 508
    :goto_14
    invoke-virtual {p1}, Landroid/os/Parcel;->dataPosition()I

    .line 509
    .line 510
    .line 511
    move-result v0

    .line 512
    if-ge v0, p0, :cond_1e

    .line 513
    .line 514
    invoke-virtual {p1}, Landroid/os/Parcel;->readInt()I

    .line 515
    .line 516
    .line 517
    move-result v0

    .line 518
    int-to-char v1, v0

    .line 519
    if-eq v1, v4, :cond_1d

    .line 520
    .line 521
    invoke-static {p1, v0}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 522
    .line 523
    .line 524
    goto :goto_15

    .line 525
    :cond_1d
    invoke-static {p1, v0}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 526
    .line 527
    .line 528
    move-result-object v0

    .line 529
    move-object v5, v0

    .line 530
    :goto_15
    goto :goto_14

    .line 531
    :cond_1e
    invoke-static {p1, p0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 532
    .line 533
    .line 534
    new-instance p0, Lmcm;

    .line 535
    .line 536
    invoke-direct {p0, v5}, Lmcm;-><init>(Ljava/lang/String;)V

    .line 537
    .line 538
    .line 539
    return-object p0

    .line 540
    :pswitch_b
    invoke-static {p1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 541
    .line 542
    .line 543
    move-result p0

    .line 544
    :goto_16
    invoke-virtual {p1}, Landroid/os/Parcel;->dataPosition()I

    .line 545
    .line 546
    .line 547
    move-result v0

    .line 548
    if-ge v0, p0, :cond_20

    .line 549
    .line 550
    invoke-virtual {p1}, Landroid/os/Parcel;->readInt()I

    .line 551
    .line 552
    .line 553
    move-result v0

    .line 554
    int-to-char v1, v0

    .line 555
    if-eq v1, v3, :cond_1f

    .line 556
    .line 557
    invoke-static {p1, v0}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 558
    .line 559
    .line 560
    goto :goto_17

    .line 561
    :cond_1f
    sget-object v1, Landroid/graphics/Bitmap;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 562
    .line 563
    invoke-static {p1, v0, v1}, Llqe;->aj(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)[Ljava/lang/Object;

    .line 564
    .line 565
    .line 566
    move-result-object v0

    .line 567
    check-cast v0, [Landroid/graphics/Bitmap;

    .line 568
    .line 569
    move-object v5, v0

    .line 570
    :goto_17
    goto :goto_16

    .line 571
    :cond_20
    invoke-static {p1, p0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 572
    .line 573
    .line 574
    new-instance p0, Lmcl;

    .line 575
    .line 576
    invoke-direct {p0, v5}, Lmcl;-><init>([Landroid/graphics/Bitmap;)V

    .line 577
    .line 578
    .line 579
    return-object p0

    .line 580
    :pswitch_c
    invoke-static {p1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 581
    .line 582
    .line 583
    move-result p0

    .line 584
    move v0, v2

    .line 585
    :goto_18
    invoke-virtual {p1}, Landroid/os/Parcel;->dataPosition()I

    .line 586
    .line 587
    .line 588
    move-result v1

    .line 589
    if-ge v1, p0, :cond_23

    .line 590
    .line 591
    invoke-virtual {p1}, Landroid/os/Parcel;->readInt()I

    .line 592
    .line 593
    .line 594
    move-result v1

    .line 595
    int-to-char v5, v1

    .line 596
    if-eq v5, v4, :cond_22

    .line 597
    .line 598
    if-eq v5, v3, :cond_21

    .line 599
    .line 600
    invoke-static {p1, v1}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 601
    .line 602
    .line 603
    goto :goto_19

    .line 604
    :cond_21
    invoke-static {p1, v1}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 605
    .line 606
    .line 607
    move-result v0

    .line 608
    goto :goto_19

    .line 609
    :cond_22
    invoke-static {p1, v1}, Llqe;->af(Landroid/os/Parcel;I)Z

    .line 610
    .line 611
    .line 612
    move-result v1

    .line 613
    move v2, v1

    .line 614
    :goto_19
    goto :goto_18

    .line 615
    :cond_23
    invoke-static {p1, p0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 616
    .line 617
    .line 618
    new-instance p0, Lmck;

    .line 619
    .line 620
    invoke-direct {p0, v2, v0}, Lmck;-><init>(ZI)V

    .line 621
    .line 622
    .line 623
    return-object p0

    .line 624
    :pswitch_d
    invoke-static {p1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 625
    .line 626
    .line 627
    move-result p0

    .line 628
    :goto_1a
    invoke-virtual {p1}, Landroid/os/Parcel;->dataPosition()I

    .line 629
    .line 630
    .line 631
    move-result v0

    .line 632
    if-ge v0, p0, :cond_25

    .line 633
    .line 634
    invoke-virtual {p1}, Landroid/os/Parcel;->readInt()I

    .line 635
    .line 636
    .line 637
    move-result v0

    .line 638
    int-to-char v1, v0

    .line 639
    if-eq v1, v4, :cond_24

    .line 640
    .line 641
    invoke-static {p1, v0}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 642
    .line 643
    .line 644
    goto :goto_1b

    .line 645
    :cond_24
    invoke-static {p1, v0}, Llqe;->ag(Landroid/os/Parcel;I)[B

    .line 646
    .line 647
    .line 648
    move-result-object v0

    .line 649
    move-object v5, v0

    .line 650
    :goto_1b
    goto :goto_1a

    .line 651
    :cond_25
    invoke-static {p1, p0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 652
    .line 653
    .line 654
    new-instance p0, Lmcj;

    .line 655
    .line 656
    invoke-direct {p0, v5}, Lmcj;-><init>([B)V

    .line 657
    .line 658
    .line 659
    return-object p0

    .line 660
    :pswitch_e
    invoke-static {p1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 661
    .line 662
    .line 663
    move-result p0

    .line 664
    :goto_1c
    invoke-virtual {p1}, Landroid/os/Parcel;->dataPosition()I

    .line 665
    .line 666
    .line 667
    move-result v0

    .line 668
    if-ge v0, p0, :cond_27

    .line 669
    .line 670
    invoke-virtual {p1}, Landroid/os/Parcel;->readInt()I

    .line 671
    .line 672
    .line 673
    move-result v0

    .line 674
    int-to-char v1, v0

    .line 675
    if-eq v1, v4, :cond_26

    .line 676
    .line 677
    invoke-static {p1, v0}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 678
    .line 679
    .line 680
    goto :goto_1d

    .line 681
    :cond_26
    invoke-static {p1, v0}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 682
    .line 683
    .line 684
    move-result v0

    .line 685
    move v2, v0

    .line 686
    :goto_1d
    goto :goto_1c

    .line 687
    :cond_27
    invoke-static {p1, p0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 688
    .line 689
    .line 690
    new-instance p0, Lmch;

    .line 691
    .line 692
    invoke-direct {p0, v2}, Lmch;-><init>(I)V

    .line 693
    .line 694
    .line 695
    return-object p0

    .line 696
    :pswitch_f
    invoke-static {p1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 697
    .line 698
    .line 699
    move-result p0

    .line 700
    move-object v1, v5

    .line 701
    :goto_1e
    invoke-virtual {p1}, Landroid/os/Parcel;->dataPosition()I

    .line 702
    .line 703
    .line 704
    move-result v6

    .line 705
    if-ge v6, p0, :cond_2b

    .line 706
    .line 707
    invoke-virtual {p1}, Landroid/os/Parcel;->readInt()I

    .line 708
    .line 709
    .line 710
    move-result v6

    .line 711
    int-to-char v7, v6

    .line 712
    if-eq v7, v4, :cond_2a

    .line 713
    .line 714
    if-eq v7, v3, :cond_29

    .line 715
    .line 716
    if-eq v7, v0, :cond_28

    .line 717
    .line 718
    invoke-static {p1, v6}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 719
    .line 720
    .line 721
    goto :goto_1f

    .line 722
    :cond_28
    invoke-static {p1, v6}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 723
    .line 724
    .line 725
    move-result-object v1

    .line 726
    goto :goto_1f

    .line 727
    :cond_29
    invoke-static {p1, v6}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 728
    .line 729
    .line 730
    move-result-object v5

    .line 731
    goto :goto_1f

    .line 732
    :cond_2a
    invoke-static {p1, v6}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 733
    .line 734
    .line 735
    move-result v2

    .line 736
    :goto_1f
    goto :goto_1e

    .line 737
    :cond_2b
    invoke-static {p1, p0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 738
    .line 739
    .line 740
    new-instance p0, Lmcg;

    .line 741
    .line 742
    invoke-direct {p0, v2, v5, v1}, Lmcg;-><init>(ILjava/lang/String;Ljava/lang/String;)V

    .line 743
    .line 744
    .line 745
    return-object p0

    .line 746
    :pswitch_10
    invoke-static {p1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 747
    .line 748
    .line 749
    move-result p0

    .line 750
    :goto_20
    invoke-virtual {p1}, Landroid/os/Parcel;->dataPosition()I

    .line 751
    .line 752
    .line 753
    move-result v0

    .line 754
    if-ge v0, p0, :cond_2d

    .line 755
    .line 756
    invoke-virtual {p1}, Landroid/os/Parcel;->readInt()I

    .line 757
    .line 758
    .line 759
    move-result v0

    .line 760
    int-to-char v1, v0

    .line 761
    if-eq v1, v4, :cond_2c

    .line 762
    .line 763
    invoke-static {p1, v0}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 764
    .line 765
    .line 766
    goto :goto_21

    .line 767
    :cond_2c
    invoke-static {p1, v0}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 768
    .line 769
    .line 770
    move-result v0

    .line 771
    move v2, v0

    .line 772
    :goto_21
    goto :goto_20

    .line 773
    :cond_2d
    invoke-static {p1, p0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 774
    .line 775
    .line 776
    new-instance p0, Lmcf;

    .line 777
    .line 778
    invoke-direct {p0, v2}, Lmcf;-><init>(I)V

    .line 779
    .line 780
    .line 781
    return-object p0

    .line 782
    :pswitch_11
    invoke-static {p1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 783
    .line 784
    .line 785
    move-result p0

    .line 786
    move-object v0, v5

    .line 787
    move-object v2, v0

    .line 788
    :goto_22
    invoke-virtual {p1}, Landroid/os/Parcel;->dataPosition()I

    .line 789
    .line 790
    .line 791
    move-result v6

    .line 792
    if-ge v6, p0, :cond_31

    .line 793
    .line 794
    invoke-virtual {p1}, Landroid/os/Parcel;->readInt()I

    .line 795
    .line 796
    .line 797
    move-result v6

    .line 798
    int-to-char v7, v6

    .line 799
    if-eq v7, v4, :cond_30

    .line 800
    .line 801
    if-eq v7, v3, :cond_2f

    .line 802
    .line 803
    if-eq v7, v1, :cond_2e

    .line 804
    .line 805
    invoke-static {p1, v6}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 806
    .line 807
    .line 808
    goto :goto_23

    .line 809
    :cond_2e
    sget-object v2, Lmcg;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 810
    .line 811
    invoke-static {p1, v6, v2}, Llqe;->T(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 812
    .line 813
    .line 814
    move-result-object v2

    .line 815
    check-cast v2, Lmcg;

    .line 816
    .line 817
    goto :goto_23

    .line 818
    :cond_2f
    sget-object v0, Lmdo;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 819
    .line 820
    invoke-static {p1, v6, v0}, Llqe;->T(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 821
    .line 822
    .line 823
    move-result-object v0

    .line 824
    check-cast v0, Lmdo;

    .line 825
    .line 826
    goto :goto_23

    .line 827
    :cond_30
    sget-object v5, Lmcf;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 828
    .line 829
    invoke-static {p1, v6, v5}, Llqe;->T(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 830
    .line 831
    .line 832
    move-result-object v5

    .line 833
    check-cast v5, Lmcf;

    .line 834
    .line 835
    :goto_23
    goto :goto_22

    .line 836
    :cond_31
    invoke-static {p1, p0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 837
    .line 838
    .line 839
    new-instance p0, Lmce;

    .line 840
    .line 841
    invoke-direct {p0, v5, v0, v2}, Lmce;-><init>(Lmcf;Lmdo;Lmcg;)V

    .line 842
    .line 843
    .line 844
    return-object p0

    .line 845
    :pswitch_12
    invoke-static {p1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 846
    .line 847
    .line 848
    move-result p0

    .line 849
    move-object v6, v5

    .line 850
    move-object v7, v6

    .line 851
    move v5, v2

    .line 852
    :goto_24
    invoke-virtual {p1}, Landroid/os/Parcel;->dataPosition()I

    .line 853
    .line 854
    .line 855
    move-result v8

    .line 856
    if-ge v8, p0, :cond_36

    .line 857
    .line 858
    invoke-virtual {p1}, Landroid/os/Parcel;->readInt()I

    .line 859
    .line 860
    .line 861
    move-result v8

    .line 862
    int-to-char v9, v8

    .line 863
    if-eq v9, v4, :cond_35

    .line 864
    .line 865
    if-eq v9, v3, :cond_34

    .line 866
    .line 867
    if-eq v9, v0, :cond_33

    .line 868
    .line 869
    if-eq v9, v1, :cond_32

    .line 870
    .line 871
    invoke-static {p1, v8}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 872
    .line 873
    .line 874
    goto :goto_25

    .line 875
    :cond_32
    invoke-static {p1, v8}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 876
    .line 877
    .line 878
    move-result-object v7

    .line 879
    goto :goto_25

    .line 880
    :cond_33
    invoke-static {p1, v8}, Llqe;->af(Landroid/os/Parcel;I)Z

    .line 881
    .line 882
    .line 883
    move-result v5

    .line 884
    goto :goto_25

    .line 885
    :cond_34
    invoke-static {p1, v8}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 886
    .line 887
    .line 888
    move-result-object v6

    .line 889
    goto :goto_25

    .line 890
    :cond_35
    invoke-static {p1, v8}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 891
    .line 892
    .line 893
    move-result v2

    .line 894
    :goto_25
    goto :goto_24

    .line 895
    :cond_36
    invoke-static {p1, p0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 896
    .line 897
    .line 898
    new-instance p0, Lmcd;

    .line 899
    .line 900
    invoke-direct {p0, v2, v6, v5, v7}, Lmcd;-><init>(ILjava/lang/String;ZLjava/lang/String;)V

    .line 901
    .line 902
    .line 903
    goto :goto_2a

    .line 904
    :pswitch_13
    invoke-static {p1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 905
    .line 906
    .line 907
    move-result p0

    .line 908
    move-object v1, v5

    .line 909
    move-object v2, v1

    .line 910
    move-object v3, v2

    .line 911
    move-object v4, v3

    .line 912
    move-object v6, v4

    .line 913
    :goto_26
    invoke-virtual {p1}, Landroid/os/Parcel;->dataPosition()I

    .line 914
    .line 915
    .line 916
    move-result v0

    .line 917
    if-ge v0, p0, :cond_37

    .line 918
    .line 919
    invoke-virtual {p1}, Landroid/os/Parcel;->readInt()I

    .line 920
    .line 921
    .line 922
    move-result v0

    .line 923
    int-to-char v7, v0

    .line 924
    packed-switch v7, :pswitch_data_1

    .line 925
    .line 926
    .line 927
    invoke-static {p1, v0}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 928
    .line 929
    .line 930
    goto :goto_27

    .line 931
    :pswitch_14
    invoke-static {p1, v0}, Llqe;->R(Landroid/os/Parcel;I)Landroid/os/Bundle;

    .line 932
    .line 933
    .line 934
    move-result-object v0

    .line 935
    move-object v6, v0

    .line 936
    goto :goto_27

    .line 937
    :pswitch_15
    invoke-static {p1, v0}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 938
    .line 939
    .line 940
    move-result-object v0

    .line 941
    move-object v5, v0

    .line 942
    goto :goto_27

    .line 943
    :pswitch_16
    invoke-static {p1, v0}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 944
    .line 945
    .line 946
    move-result-object v0

    .line 947
    move-object v4, v0

    .line 948
    goto :goto_27

    .line 949
    :pswitch_17
    invoke-static {p1, v0}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 950
    .line 951
    .line 952
    move-result-object v0

    .line 953
    move-object v3, v0

    .line 954
    goto :goto_27

    .line 955
    :pswitch_18
    invoke-static {p1, v0}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 956
    .line 957
    .line 958
    move-result-object v0

    .line 959
    move-object v2, v0

    .line 960
    goto :goto_27

    .line 961
    :pswitch_19
    invoke-static {p1, v0}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 962
    .line 963
    .line 964
    move-result-object v0

    .line 965
    move-object v1, v0

    .line 966
    :goto_27
    goto :goto_26

    .line 967
    :cond_37
    invoke-static {p1, p0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 968
    .line 969
    .line 970
    new-instance v0, Llse;

    .line 971
    .line 972
    invoke-direct/range {v0 .. v6}, Llse;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Landroid/os/Bundle;)V

    .line 973
    .line 974
    .line 975
    move-object p0, v0

    .line 976
    goto :goto_2a

    .line 977
    :goto_28
    invoke-virtual {p1}, Landroid/os/Parcel;->dataPosition()I

    .line 978
    .line 979
    .line 980
    move-result v0

    .line 981
    if-ge v0, p0, :cond_39

    .line 982
    .line 983
    invoke-virtual {p1}, Landroid/os/Parcel;->readInt()I

    .line 984
    .line 985
    .line 986
    move-result v0

    .line 987
    int-to-char v1, v0

    .line 988
    if-eq v1, v4, :cond_38

    .line 989
    .line 990
    invoke-static {p1, v0}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 991
    .line 992
    .line 993
    goto :goto_29

    .line 994
    :cond_38
    sget-object v1, Landroid/accounts/Account;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 995
    .line 996
    invoke-static {p1, v0, v1}, Llqe;->T(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 997
    .line 998
    .line 999
    move-result-object v0

    .line 1000
    check-cast v0, Landroid/accounts/Account;

    .line 1001
    .line 1002
    move-object v5, v0

    .line 1003
    :goto_29
    goto :goto_28

    .line 1004
    :cond_39
    invoke-static {p1, p0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 1005
    .line 1006
    .line 1007
    new-instance p0, Lmcx;

    .line 1008
    .line 1009
    invoke-direct {p0, v5}, Lmcx;-><init>(Landroid/accounts/Account;)V

    .line 1010
    .line 1011
    .line 1012
    :goto_2a
    return-object p0

    .line 1013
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

    .line 1014
    .line 1015
    .line 1016
    .line 1017
    .line 1018
    .line 1019
    .line 1020
    .line 1021
    .line 1022
    .line 1023
    .line 1024
    .line 1025
    .line 1026
    .line 1027
    .line 1028
    .line 1029
    .line 1030
    .line 1031
    .line 1032
    .line 1033
    .line 1034
    .line 1035
    .line 1036
    .line 1037
    .line 1038
    .line 1039
    .line 1040
    :pswitch_data_1
    .packed-switch 0x2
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
    iget p0, p0, Llsf;->$cid:I

    .line 2
    .line 3
    packed-switch p0, :pswitch_data_0

    .line 4
    .line 5
    .line 6
    new-array p0, p1, [Lmcx;

    .line 7
    .line 8
    return-object p0

    .line 9
    :pswitch_0
    new-array p0, p1, [Lmcw;

    .line 10
    .line 11
    return-object p0

    .line 12
    :pswitch_1
    new-array p0, p1, [Lmcv;

    .line 13
    .line 14
    return-object p0

    .line 15
    :pswitch_2
    new-array p0, p1, [Lmcu;

    .line 16
    .line 17
    return-object p0

    .line 18
    :pswitch_3
    new-array p0, p1, [Lmct;

    .line 19
    .line 20
    return-object p0

    .line 21
    :pswitch_4
    new-array p0, p1, [Lmcs;

    .line 22
    .line 23
    return-object p0

    .line 24
    :pswitch_5
    new-array p0, p1, [Lmcr;

    .line 25
    .line 26
    return-object p0

    .line 27
    :pswitch_6
    new-array p0, p1, [Lmcq;

    .line 28
    .line 29
    return-object p0

    .line 30
    :pswitch_7
    new-array p0, p1, [Lmcp;

    .line 31
    .line 32
    return-object p0

    .line 33
    :pswitch_8
    new-array p0, p1, [Lmco;

    .line 34
    .line 35
    return-object p0

    .line 36
    :pswitch_9
    new-array p0, p1, [Lmcn;

    .line 37
    .line 38
    return-object p0

    .line 39
    :pswitch_a
    new-array p0, p1, [Lmcm;

    .line 40
    .line 41
    return-object p0

    .line 42
    :pswitch_b
    new-array p0, p1, [Lmcl;

    .line 43
    .line 44
    return-object p0

    .line 45
    :pswitch_c
    new-array p0, p1, [Lmck;

    .line 46
    .line 47
    return-object p0

    .line 48
    :pswitch_d
    new-array p0, p1, [Lmcj;

    .line 49
    .line 50
    return-object p0

    .line 51
    :pswitch_e
    new-array p0, p1, [Lmch;

    .line 52
    .line 53
    return-object p0

    .line 54
    :pswitch_f
    new-array p0, p1, [Lmcg;

    .line 55
    .line 56
    return-object p0

    .line 57
    :pswitch_10
    new-array p0, p1, [Lmcf;

    .line 58
    .line 59
    return-object p0

    .line 60
    :pswitch_11
    new-array p0, p1, [Lmce;

    .line 61
    .line 62
    return-object p0

    .line 63
    :pswitch_12
    new-array p0, p1, [Lmcd;

    .line 64
    .line 65
    return-object p0

    .line 66
    :pswitch_13
    new-array p0, p1, [Llse;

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
