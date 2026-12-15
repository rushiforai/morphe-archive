.class public final Ltsr;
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
    iput p1, p0, Ltsr;->$cid:I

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
    .locals 13

    .line 1
    iget p0, p0, Ltsr;->$cid:I

    .line 2
    .line 3
    const/4 v0, 0x5

    .line 4
    const/4 v1, 0x4

    .line 5
    const/4 v2, 0x3

    .line 6
    const/4 v3, 0x1

    .line 7
    const/4 v4, 0x2

    .line 8
    const/4 v5, 0x0

    .line 9
    const/4 v6, 0x0

    .line 10
    const/4 v7, 0x0

    .line 11
    packed-switch p0, :pswitch_data_0

    .line 12
    .line 13
    .line 14
    invoke-virtual {p1}, Landroid/os/Parcel;->readInt()I

    .line 15
    .line 16
    .line 17
    move-result p0

    .line 18
    new-array p0, p0, [B

    .line 19
    .line 20
    invoke-virtual {p1, p0}, Landroid/os/Parcel;->readByteArray([B)V

    .line 21
    .line 22
    .line 23
    new-instance v5, Lcom/google/protobuf/contrib/android/ProtoParsers$InternalDontUse;

    .line 24
    .line 25
    invoke-direct {v5, p0, v7}, Lcom/google/protobuf/contrib/android/ProtoParsers$InternalDontUse;-><init>([BLaayi;)V

    .line 26
    .line 27
    .line 28
    return-object v5

    .line 29
    :pswitch_0
    invoke-static {p1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 30
    .line 31
    .line 32
    move-result p0

    .line 33
    move v9, v5

    .line 34
    move v10, v9

    .line 35
    move-object v6, v7

    .line 36
    move-object v8, v6

    .line 37
    :goto_0
    invoke-virtual {p1}, Landroid/os/Parcel;->dataPosition()I

    .line 38
    .line 39
    .line 40
    move-result v5

    .line 41
    if-ge v5, p0, :cond_5

    .line 42
    .line 43
    invoke-virtual {p1}, Landroid/os/Parcel;->readInt()I

    .line 44
    .line 45
    .line 46
    move-result v5

    .line 47
    int-to-char v11, v5

    .line 48
    if-eq v11, v3, :cond_4

    .line 49
    .line 50
    if-eq v11, v4, :cond_3

    .line 51
    .line 52
    if-eq v11, v2, :cond_2

    .line 53
    .line 54
    if-eq v11, v1, :cond_1

    .line 55
    .line 56
    if-eq v11, v0, :cond_0

    .line 57
    .line 58
    invoke-static {p1, v5}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 59
    .line 60
    .line 61
    goto :goto_1

    .line 62
    :cond_0
    invoke-static {p1, v5}, Llqe;->M(Landroid/os/Parcel;I)F

    .line 63
    .line 64
    .line 65
    move-result v5

    .line 66
    move v10, v5

    .line 67
    goto :goto_1

    .line 68
    :cond_1
    invoke-static {p1, v5}, Llqe;->M(Landroid/os/Parcel;I)F

    .line 69
    .line 70
    .line 71
    move-result v5

    .line 72
    move v9, v5

    .line 73
    goto :goto_1

    .line 74
    :cond_2
    sget-object v8, Landroid/graphics/Point;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 75
    .line 76
    invoke-static {p1, v5, v8}, Llqe;->ab(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)Ljava/util/ArrayList;

    .line 77
    .line 78
    .line 79
    move-result-object v5

    .line 80
    move-object v8, v5

    .line 81
    goto :goto_1

    .line 82
    :cond_3
    sget-object v7, Landroid/graphics/Rect;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 83
    .line 84
    invoke-static {p1, v5, v7}, Llqe;->T(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 85
    .line 86
    .line 87
    move-result-object v5

    .line 88
    check-cast v5, Landroid/graphics/Rect;

    .line 89
    .line 90
    move-object v7, v5

    .line 91
    goto :goto_1

    .line 92
    :cond_4
    invoke-static {p1, v5}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 93
    .line 94
    .line 95
    move-result-object v5

    .line 96
    move-object v6, v5

    .line 97
    :goto_1
    goto :goto_0

    .line 98
    :cond_5
    invoke-static {p1, p0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 99
    .line 100
    .line 101
    new-instance v5, Laauf;

    .line 102
    .line 103
    invoke-direct/range {v5 .. v10}, Laauf;-><init>(Ljava/lang/String;Landroid/graphics/Rect;Ljava/util/List;FF)V

    .line 104
    .line 105
    .line 106
    return-object v5

    .line 107
    :pswitch_1
    invoke-static {p1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 108
    .line 109
    .line 110
    move-result p0

    .line 111
    move v4, v6

    .line 112
    move v5, v4

    .line 113
    move-object v1, v7

    .line 114
    move-object v2, v1

    .line 115
    move-object v3, v2

    .line 116
    move v7, v5

    .line 117
    move-object v6, v3

    .line 118
    :goto_2
    invoke-virtual {p1}, Landroid/os/Parcel;->dataPosition()I

    .line 119
    .line 120
    .line 121
    move-result v0

    .line 122
    if-ge v0, p0, :cond_6

    .line 123
    .line 124
    invoke-virtual {p1}, Landroid/os/Parcel;->readInt()I

    .line 125
    .line 126
    .line 127
    move-result v0

    .line 128
    int-to-char v8, v0

    .line 129
    packed-switch v8, :pswitch_data_1

    .line 130
    .line 131
    .line 132
    invoke-static {p1, v0}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 133
    .line 134
    .line 135
    goto :goto_3

    .line 136
    :pswitch_2
    invoke-static {p1, v0}, Llqe;->af(Landroid/os/Parcel;I)Z

    .line 137
    .line 138
    .line 139
    move-result v0

    .line 140
    move v7, v0

    .line 141
    goto :goto_3

    .line 142
    :pswitch_3
    invoke-static {p1, v0}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 143
    .line 144
    .line 145
    move-result-object v0

    .line 146
    move-object v6, v0

    .line 147
    goto :goto_3

    .line 148
    :pswitch_4
    invoke-static {p1, v0}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 149
    .line 150
    .line 151
    move-result v0

    .line 152
    move v5, v0

    .line 153
    goto :goto_3

    .line 154
    :pswitch_5
    invoke-static {p1, v0}, Llqe;->af(Landroid/os/Parcel;I)Z

    .line 155
    .line 156
    .line 157
    move-result v0

    .line 158
    move v4, v0

    .line 159
    goto :goto_3

    .line 160
    :pswitch_6
    invoke-static {p1, v0}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 161
    .line 162
    .line 163
    move-result-object v0

    .line 164
    move-object v3, v0

    .line 165
    goto :goto_3

    .line 166
    :pswitch_7
    invoke-static {p1, v0}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 167
    .line 168
    .line 169
    move-result-object v0

    .line 170
    move-object v2, v0

    .line 171
    goto :goto_3

    .line 172
    :pswitch_8
    invoke-static {p1, v0}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 173
    .line 174
    .line 175
    move-result-object v0

    .line 176
    move-object v1, v0

    .line 177
    :goto_3
    goto :goto_2

    .line 178
    :cond_6
    invoke-static {p1, p0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 179
    .line 180
    .line 181
    new-instance v0, Laaue;

    .line 182
    .line 183
    invoke-direct/range {v0 .. v7}, Laaue;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;ZILjava/lang/String;Z)V

    .line 184
    .line 185
    .line 186
    goto/16 :goto_a

    .line 187
    .line 188
    :pswitch_9
    invoke-static {p1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 189
    .line 190
    .line 191
    move-result p0

    .line 192
    move-object v0, v7

    .line 193
    :goto_4
    invoke-virtual {p1}, Landroid/os/Parcel;->dataPosition()I

    .line 194
    .line 195
    .line 196
    move-result v1

    .line 197
    if-ge v1, p0, :cond_9

    .line 198
    .line 199
    invoke-virtual {p1}, Landroid/os/Parcel;->readInt()I

    .line 200
    .line 201
    .line 202
    move-result v1

    .line 203
    int-to-char v2, v1

    .line 204
    if-eq v2, v3, :cond_8

    .line 205
    .line 206
    if-eq v2, v4, :cond_7

    .line 207
    .line 208
    invoke-static {p1, v1}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 209
    .line 210
    .line 211
    goto :goto_5

    .line 212
    :cond_7
    sget-object v0, Laaua;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 213
    .line 214
    invoke-static {p1, v1, v0}, Llqe;->ab(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)Ljava/util/ArrayList;

    .line 215
    .line 216
    .line 217
    move-result-object v0

    .line 218
    goto :goto_5

    .line 219
    :cond_8
    invoke-static {p1, v1}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 220
    .line 221
    .line 222
    move-result-object v1

    .line 223
    move-object v7, v1

    .line 224
    :goto_5
    goto :goto_4

    .line 225
    :cond_9
    invoke-static {p1, p0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 226
    .line 227
    .line 228
    new-instance v5, Laaud;

    .line 229
    .line 230
    invoke-direct {v5, v7, v0}, Laaud;-><init>(Ljava/lang/String;Ljava/util/List;)V

    .line 231
    .line 232
    .line 233
    return-object v5

    .line 234
    :pswitch_a
    invoke-static {p1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 235
    .line 236
    .line 237
    move-result p0

    .line 238
    move v6, v5

    .line 239
    move-object v1, v7

    .line 240
    move-object v2, v1

    .line 241
    move-object v3, v2

    .line 242
    move-object v4, v3

    .line 243
    move v7, v6

    .line 244
    move-object v5, v4

    .line 245
    :goto_6
    invoke-virtual {p1}, Landroid/os/Parcel;->dataPosition()I

    .line 246
    .line 247
    .line 248
    move-result v0

    .line 249
    if-ge v0, p0, :cond_a

    .line 250
    .line 251
    invoke-virtual {p1}, Landroid/os/Parcel;->readInt()I

    .line 252
    .line 253
    .line 254
    move-result v0

    .line 255
    int-to-char v8, v0

    .line 256
    packed-switch v8, :pswitch_data_2

    .line 257
    .line 258
    .line 259
    invoke-static {p1, v0}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 260
    .line 261
    .line 262
    goto :goto_7

    .line 263
    :pswitch_b
    invoke-static {p1, v0}, Llqe;->M(Landroid/os/Parcel;I)F

    .line 264
    .line 265
    .line 266
    move-result v0

    .line 267
    move v7, v0

    .line 268
    goto :goto_7

    .line 269
    :pswitch_c
    invoke-static {p1, v0}, Llqe;->M(Landroid/os/Parcel;I)F

    .line 270
    .line 271
    .line 272
    move-result v0

    .line 273
    move v6, v0

    .line 274
    goto :goto_7

    .line 275
    :pswitch_d
    sget-object v5, Laaub;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 276
    .line 277
    invoke-static {p1, v0, v5}, Llqe;->ab(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)Ljava/util/ArrayList;

    .line 278
    .line 279
    .line 280
    move-result-object v0

    .line 281
    move-object v5, v0

    .line 282
    goto :goto_7

    .line 283
    :pswitch_e
    invoke-static {p1, v0}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 284
    .line 285
    .line 286
    move-result-object v0

    .line 287
    move-object v4, v0

    .line 288
    goto :goto_7

    .line 289
    :pswitch_f
    sget-object v3, Landroid/graphics/Point;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 290
    .line 291
    invoke-static {p1, v0, v3}, Llqe;->ab(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)Ljava/util/ArrayList;

    .line 292
    .line 293
    .line 294
    move-result-object v0

    .line 295
    move-object v3, v0

    .line 296
    goto :goto_7

    .line 297
    :pswitch_10
    sget-object v2, Landroid/graphics/Rect;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 298
    .line 299
    invoke-static {p1, v0, v2}, Llqe;->T(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 300
    .line 301
    .line 302
    move-result-object v0

    .line 303
    check-cast v0, Landroid/graphics/Rect;

    .line 304
    .line 305
    move-object v2, v0

    .line 306
    goto :goto_7

    .line 307
    :pswitch_11
    invoke-static {p1, v0}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 308
    .line 309
    .line 310
    move-result-object v0

    .line 311
    move-object v1, v0

    .line 312
    :goto_7
    goto :goto_6

    .line 313
    :cond_a
    invoke-static {p1, p0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 314
    .line 315
    .line 316
    new-instance v0, Laauc;

    .line 317
    .line 318
    invoke-direct/range {v0 .. v7}, Laauc;-><init>(Ljava/lang/String;Landroid/graphics/Rect;Ljava/util/List;Ljava/lang/String;Ljava/util/List;FF)V

    .line 319
    .line 320
    .line 321
    goto/16 :goto_a

    .line 322
    .line 323
    :pswitch_12
    invoke-static {p1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 324
    .line 325
    .line 326
    move-result p0

    .line 327
    move v6, v5

    .line 328
    move-object v1, v7

    .line 329
    move-object v2, v1

    .line 330
    move-object v3, v2

    .line 331
    move-object v4, v3

    .line 332
    :goto_8
    invoke-virtual {p1}, Landroid/os/Parcel;->dataPosition()I

    .line 333
    .line 334
    .line 335
    move-result v0

    .line 336
    if-ge v0, p0, :cond_b

    .line 337
    .line 338
    invoke-virtual {p1}, Landroid/os/Parcel;->readInt()I

    .line 339
    .line 340
    .line 341
    move-result v0

    .line 342
    int-to-char v8, v0

    .line 343
    packed-switch v8, :pswitch_data_3

    .line 344
    .line 345
    .line 346
    invoke-static {p1, v0}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 347
    .line 348
    .line 349
    goto :goto_9

    .line 350
    :pswitch_13
    sget-object v7, Laauf;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 351
    .line 352
    invoke-static {p1, v0, v7}, Llqe;->ab(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)Ljava/util/ArrayList;

    .line 353
    .line 354
    .line 355
    move-result-object v0

    .line 356
    move-object v7, v0

    .line 357
    goto :goto_9

    .line 358
    :pswitch_14
    invoke-static {p1, v0}, Llqe;->M(Landroid/os/Parcel;I)F

    .line 359
    .line 360
    .line 361
    move-result v0

    .line 362
    move v6, v0

    .line 363
    goto :goto_9

    .line 364
    :pswitch_15
    invoke-static {p1, v0}, Llqe;->M(Landroid/os/Parcel;I)F

    .line 365
    .line 366
    .line 367
    move-result v0

    .line 368
    move v5, v0

    .line 369
    goto :goto_9

    .line 370
    :pswitch_16
    invoke-static {p1, v0}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 371
    .line 372
    .line 373
    move-result-object v0

    .line 374
    move-object v4, v0

    .line 375
    goto :goto_9

    .line 376
    :pswitch_17
    sget-object v3, Landroid/graphics/Point;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 377
    .line 378
    invoke-static {p1, v0, v3}, Llqe;->ab(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)Ljava/util/ArrayList;

    .line 379
    .line 380
    .line 381
    move-result-object v0

    .line 382
    move-object v3, v0

    .line 383
    goto :goto_9

    .line 384
    :pswitch_18
    sget-object v2, Landroid/graphics/Rect;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 385
    .line 386
    invoke-static {p1, v0, v2}, Llqe;->T(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 387
    .line 388
    .line 389
    move-result-object v0

    .line 390
    check-cast v0, Landroid/graphics/Rect;

    .line 391
    .line 392
    move-object v2, v0

    .line 393
    goto :goto_9

    .line 394
    :pswitch_19
    invoke-static {p1, v0}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 395
    .line 396
    .line 397
    move-result-object v0

    .line 398
    move-object v1, v0

    .line 399
    :goto_9
    goto :goto_8

    .line 400
    :cond_b
    invoke-static {p1, p0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 401
    .line 402
    .line 403
    new-instance v0, Laaub;

    .line 404
    .line 405
    invoke-direct/range {v0 .. v7}, Laaub;-><init>(Ljava/lang/String;Landroid/graphics/Rect;Ljava/util/List;Ljava/lang/String;FFLjava/util/List;)V

    .line 406
    .line 407
    .line 408
    :goto_a
    move-object v5, v0

    .line 409
    return-object v5

    .line 410
    :pswitch_1a
    invoke-static {p1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 411
    .line 412
    .line 413
    move-result p0

    .line 414
    move-object v6, v7

    .line 415
    move-object v8, v6

    .line 416
    move-object v9, v8

    .line 417
    move-object v10, v9

    .line 418
    :goto_b
    invoke-virtual {p1}, Landroid/os/Parcel;->dataPosition()I

    .line 419
    .line 420
    .line 421
    move-result v5

    .line 422
    if-ge v5, p0, :cond_11

    .line 423
    .line 424
    invoke-virtual {p1}, Landroid/os/Parcel;->readInt()I

    .line 425
    .line 426
    .line 427
    move-result v5

    .line 428
    int-to-char v11, v5

    .line 429
    if-eq v11, v3, :cond_10

    .line 430
    .line 431
    if-eq v11, v4, :cond_f

    .line 432
    .line 433
    if-eq v11, v2, :cond_e

    .line 434
    .line 435
    if-eq v11, v1, :cond_d

    .line 436
    .line 437
    if-eq v11, v0, :cond_c

    .line 438
    .line 439
    invoke-static {p1, v5}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 440
    .line 441
    .line 442
    goto :goto_c

    .line 443
    :cond_c
    sget-object v10, Laauc;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 444
    .line 445
    invoke-static {p1, v5, v10}, Llqe;->ab(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)Ljava/util/ArrayList;

    .line 446
    .line 447
    .line 448
    move-result-object v5

    .line 449
    move-object v10, v5

    .line 450
    goto :goto_c

    .line 451
    :cond_d
    invoke-static {p1, v5}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 452
    .line 453
    .line 454
    move-result-object v5

    .line 455
    move-object v9, v5

    .line 456
    goto :goto_c

    .line 457
    :cond_e
    sget-object v8, Landroid/graphics/Point;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 458
    .line 459
    invoke-static {p1, v5, v8}, Llqe;->ab(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)Ljava/util/ArrayList;

    .line 460
    .line 461
    .line 462
    move-result-object v5

    .line 463
    move-object v8, v5

    .line 464
    goto :goto_c

    .line 465
    :cond_f
    sget-object v7, Landroid/graphics/Rect;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 466
    .line 467
    invoke-static {p1, v5, v7}, Llqe;->T(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 468
    .line 469
    .line 470
    move-result-object v5

    .line 471
    check-cast v5, Landroid/graphics/Rect;

    .line 472
    .line 473
    move-object v7, v5

    .line 474
    goto :goto_c

    .line 475
    :cond_10
    invoke-static {p1, v5}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 476
    .line 477
    .line 478
    move-result-object v5

    .line 479
    move-object v6, v5

    .line 480
    :goto_c
    goto :goto_b

    .line 481
    :cond_11
    invoke-static {p1, p0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 482
    .line 483
    .line 484
    new-instance v5, Laaua;

    .line 485
    .line 486
    invoke-direct/range {v5 .. v10}, Laaua;-><init>(Ljava/lang/String;Landroid/graphics/Rect;Ljava/util/List;Ljava/lang/String;Ljava/util/List;)V

    .line 487
    .line 488
    .line 489
    return-object v5

    .line 490
    :pswitch_1b
    invoke-static {p1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 491
    .line 492
    .line 493
    move-result p0

    .line 494
    const-wide/16 v7, 0x0

    .line 495
    .line 496
    move v9, v6

    .line 497
    move-wide v10, v7

    .line 498
    move v7, v9

    .line 499
    move v8, v7

    .line 500
    :goto_d
    invoke-virtual {p1}, Landroid/os/Parcel;->dataPosition()I

    .line 501
    .line 502
    .line 503
    move-result v5

    .line 504
    if-ge v5, p0, :cond_17

    .line 505
    .line 506
    invoke-virtual {p1}, Landroid/os/Parcel;->readInt()I

    .line 507
    .line 508
    .line 509
    move-result v5

    .line 510
    int-to-char v12, v5

    .line 511
    if-eq v12, v3, :cond_16

    .line 512
    .line 513
    if-eq v12, v4, :cond_15

    .line 514
    .line 515
    if-eq v12, v2, :cond_14

    .line 516
    .line 517
    if-eq v12, v1, :cond_13

    .line 518
    .line 519
    if-eq v12, v0, :cond_12

    .line 520
    .line 521
    invoke-static {p1, v5}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 522
    .line 523
    .line 524
    goto :goto_e

    .line 525
    :cond_12
    invoke-static {p1, v5}, Llqe;->Q(Landroid/os/Parcel;I)J

    .line 526
    .line 527
    .line 528
    move-result-wide v10

    .line 529
    goto :goto_e

    .line 530
    :cond_13
    invoke-static {p1, v5}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 531
    .line 532
    .line 533
    move-result v5

    .line 534
    move v9, v5

    .line 535
    goto :goto_e

    .line 536
    :cond_14
    invoke-static {p1, v5}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 537
    .line 538
    .line 539
    move-result v5

    .line 540
    move v8, v5

    .line 541
    goto :goto_e

    .line 542
    :cond_15
    invoke-static {p1, v5}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 543
    .line 544
    .line 545
    move-result v5

    .line 546
    move v7, v5

    .line 547
    goto :goto_e

    .line 548
    :cond_16
    invoke-static {p1, v5}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 549
    .line 550
    .line 551
    move-result v5

    .line 552
    move v6, v5

    .line 553
    :goto_e
    goto :goto_d

    .line 554
    :cond_17
    invoke-static {p1, p0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 555
    .line 556
    .line 557
    new-instance v5, Laatq;

    .line 558
    .line 559
    invoke-direct/range {v5 .. v11}, Laatq;-><init>(IIIIJ)V

    .line 560
    .line 561
    .line 562
    return-object v5

    .line 563
    :pswitch_1c
    invoke-static {p1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 564
    .line 565
    .line 566
    move-result p0

    .line 567
    :goto_f
    invoke-virtual {p1}, Landroid/os/Parcel;->dataPosition()I

    .line 568
    .line 569
    .line 570
    move-result v0

    .line 571
    if-ge v0, p0, :cond_19

    .line 572
    .line 573
    invoke-virtual {p1}, Landroid/os/Parcel;->readInt()I

    .line 574
    .line 575
    .line 576
    move-result v0

    .line 577
    int-to-char v1, v0

    .line 578
    if-eq v1, v4, :cond_18

    .line 579
    .line 580
    invoke-static {p1, v0}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 581
    .line 582
    .line 583
    goto :goto_10

    .line 584
    :cond_18
    invoke-static {p1, v0}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 585
    .line 586
    .line 587
    move-result-object v0

    .line 588
    move-object v7, v0

    .line 589
    :goto_10
    goto :goto_f

    .line 590
    :cond_19
    invoke-static {p1, p0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 591
    .line 592
    .line 593
    new-instance v5, Lytc;

    .line 594
    .line 595
    invoke-direct {v5, v7}, Lytc;-><init>(Ljava/lang/String;)V

    .line 596
    .line 597
    .line 598
    return-object v5

    .line 599
    :pswitch_1d
    invoke-static {p1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 600
    .line 601
    .line 602
    move-result p0

    .line 603
    move-object v0, v7

    .line 604
    move-object v1, v0

    .line 605
    :goto_11
    invoke-virtual {p1}, Landroid/os/Parcel;->dataPosition()I

    .line 606
    .line 607
    .line 608
    move-result v5

    .line 609
    if-ge v5, p0, :cond_1d

    .line 610
    .line 611
    invoke-virtual {p1}, Landroid/os/Parcel;->readInt()I

    .line 612
    .line 613
    .line 614
    move-result v5

    .line 615
    int-to-char v6, v5

    .line 616
    if-eq v6, v3, :cond_1c

    .line 617
    .line 618
    if-eq v6, v4, :cond_1b

    .line 619
    .line 620
    if-eq v6, v2, :cond_1a

    .line 621
    .line 622
    invoke-static {p1, v5}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 623
    .line 624
    .line 625
    goto :goto_12

    .line 626
    :cond_1a
    sget-object v1, Lytc;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 627
    .line 628
    invoke-static {p1, v5, v1}, Llqe;->ab(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)Ljava/util/ArrayList;

    .line 629
    .line 630
    .line 631
    move-result-object v1

    .line 632
    goto :goto_12

    .line 633
    :cond_1b
    sget-object v0, Landroid/net/Uri;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 634
    .line 635
    invoke-static {p1, v5, v0}, Llqe;->T(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 636
    .line 637
    .line 638
    move-result-object v0

    .line 639
    check-cast v0, Landroid/net/Uri;

    .line 640
    .line 641
    goto :goto_12

    .line 642
    :cond_1c
    sget-object v6, Landroid/net/Uri;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 643
    .line 644
    invoke-static {p1, v5, v6}, Llqe;->T(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 645
    .line 646
    .line 647
    move-result-object v5

    .line 648
    check-cast v5, Landroid/net/Uri;

    .line 649
    .line 650
    move-object v7, v5

    .line 651
    :goto_12
    goto :goto_11

    .line 652
    :cond_1d
    invoke-static {p1, p0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 653
    .line 654
    .line 655
    new-instance v5, Lytd;

    .line 656
    .line 657
    invoke-direct {v5, v7, v0, v1}, Lytd;-><init>(Landroid/net/Uri;Landroid/net/Uri;Ljava/util/List;)V

    .line 658
    .line 659
    .line 660
    goto :goto_13

    .line 661
    :pswitch_1e
    new-instance v5, Lvwq;

    .line 662
    .line 663
    invoke-direct {v5, p1}, Lvwq;-><init>(Landroid/os/Parcel;)V

    .line 664
    .line 665
    .line 666
    goto :goto_13

    .line 667
    :pswitch_1f
    :try_start_0
    new-instance v5, Lvqv;

    .line 668
    .line 669
    invoke-direct {v5, p1}, Lvqv;-><init>(Landroid/os/Parcel;)V
    :try_end_0
    .catch Laaya; {:try_start_0 .. :try_end_0} :catch_0

    .line 670
    .line 671
    .line 672
    goto :goto_13

    .line 673
    :catch_0
    move-exception v0

    .line 674
    move-object p0, v0

    .line 675
    new-instance p1, Landroid/os/BadParcelableException;

    .line 676
    .line 677
    invoke-direct {p1, p0}, Landroid/os/BadParcelableException;-><init>(Ljava/lang/Exception;)V

    .line 678
    .line 679
    .line 680
    throw p1

    .line 681
    :pswitch_20
    new-instance v5, Lvqu;

    .line 682
    .line 683
    invoke-direct {v5, p1}, Lvqu;-><init>(Landroid/os/Parcel;)V

    .line 684
    .line 685
    .line 686
    goto :goto_13

    .line 687
    :pswitch_21
    new-instance v5, Lvqt;

    .line 688
    .line 689
    invoke-direct {v5, p1}, Lvqt;-><init>(Landroid/os/Parcel;)V

    .line 690
    .line 691
    .line 692
    goto :goto_13

    .line 693
    :pswitch_22
    new-instance v5, Lvjk;

    .line 694
    .line 695
    invoke-direct {v5, p1}, Lvjk;-><init>(Landroid/os/Parcel;)V

    .line 696
    .line 697
    .line 698
    goto :goto_13

    .line 699
    :pswitch_23
    new-instance v5, Lttn;

    .line 700
    .line 701
    invoke-direct {v5}, Ljava/lang/Object;-><init>()V

    .line 702
    .line 703
    .line 704
    goto :goto_13

    .line 705
    :pswitch_24
    new-instance v5, Lttj;

    .line 706
    .line 707
    invoke-direct {v5, p1}, Lttj;-><init>(Landroid/os/Parcel;)V

    .line 708
    .line 709
    .line 710
    goto :goto_13

    .line 711
    :pswitch_25
    new-instance v5, Ltth;

    .line 712
    .line 713
    invoke-direct {v5, p1}, Ltth;-><init>(Landroid/os/Parcel;)V

    .line 714
    .line 715
    .line 716
    goto :goto_13

    .line 717
    :pswitch_26
    new-instance v5, Ltsu;

    .line 718
    .line 719
    invoke-direct {v5}, Ljava/lang/Object;-><init>()V

    .line 720
    .line 721
    .line 722
    goto :goto_13

    .line 723
    :pswitch_27
    new-instance v5, Lsgg;

    .line 724
    .line 725
    invoke-direct {v5}, Ljava/lang/Object;-><init>()V

    .line 726
    .line 727
    .line 728
    goto :goto_13

    .line 729
    :pswitch_28
    new-instance v5, Ltss;

    .line 730
    .line 731
    invoke-direct {v5, p1}, Ltss;-><init>(Landroid/os/Parcel;)V

    .line 732
    .line 733
    .line 734
    :goto_13
    return-object v5

    .line 735
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_28
        :pswitch_27
        :pswitch_26
        :pswitch_25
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
        :pswitch_1a
        :pswitch_12
        :pswitch_a
        :pswitch_9
        :pswitch_1
        :pswitch_0
    .end packed-switch

    .line 736
    .line 737
    .line 738
    .line 739
    .line 740
    .line 741
    .line 742
    .line 743
    .line 744
    .line 745
    .line 746
    .line 747
    .line 748
    .line 749
    .line 750
    .line 751
    .line 752
    .line 753
    .line 754
    .line 755
    .line 756
    .line 757
    .line 758
    .line 759
    .line 760
    .line 761
    .line 762
    .line 763
    .line 764
    .line 765
    .line 766
    .line 767
    .line 768
    .line 769
    .line 770
    .line 771
    .line 772
    .line 773
    .line 774
    .line 775
    .line 776
    .line 777
    .line 778
    .line 779
    :pswitch_data_1
    .packed-switch 0x1
        :pswitch_8
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
    .end packed-switch

    .line 780
    .line 781
    .line 782
    .line 783
    .line 784
    .line 785
    .line 786
    .line 787
    .line 788
    .line 789
    .line 790
    .line 791
    .line 792
    .line 793
    .line 794
    .line 795
    .line 796
    .line 797
    :pswitch_data_2
    .packed-switch 0x1
        :pswitch_11
        :pswitch_10
        :pswitch_f
        :pswitch_e
        :pswitch_d
        :pswitch_c
        :pswitch_b
    .end packed-switch

    .line 798
    .line 799
    .line 800
    .line 801
    .line 802
    .line 803
    .line 804
    .line 805
    .line 806
    .line 807
    .line 808
    .line 809
    .line 810
    .line 811
    .line 812
    .line 813
    .line 814
    .line 815
    :pswitch_data_3
    .packed-switch 0x1
        :pswitch_19
        :pswitch_18
        :pswitch_17
        :pswitch_16
        :pswitch_15
        :pswitch_14
        :pswitch_13
    .end packed-switch
.end method

.method public final synthetic newArray(I)[Ljava/lang/Object;
    .locals 0

    .line 1
    iget p0, p0, Ltsr;->$cid:I

    .line 2
    .line 3
    packed-switch p0, :pswitch_data_0

    .line 4
    .line 5
    .line 6
    new-array p0, p1, [Lcom/google/protobuf/contrib/android/ProtoParsers$InternalDontUse;

    .line 7
    .line 8
    return-object p0

    .line 9
    :pswitch_0
    new-array p0, p1, [Laauf;

    .line 10
    .line 11
    return-object p0

    .line 12
    :pswitch_1
    new-array p0, p1, [Laaue;

    .line 13
    .line 14
    return-object p0

    .line 15
    :pswitch_2
    new-array p0, p1, [Laaud;

    .line 16
    .line 17
    return-object p0

    .line 18
    :pswitch_3
    new-array p0, p1, [Laauc;

    .line 19
    .line 20
    return-object p0

    .line 21
    :pswitch_4
    new-array p0, p1, [Laaub;

    .line 22
    .line 23
    return-object p0

    .line 24
    :pswitch_5
    new-array p0, p1, [Laaua;

    .line 25
    .line 26
    return-object p0

    .line 27
    :pswitch_6
    new-array p0, p1, [Laatq;

    .line 28
    .line 29
    return-object p0

    .line 30
    :pswitch_7
    new-array p0, p1, [Lytc;

    .line 31
    .line 32
    return-object p0

    .line 33
    :pswitch_8
    new-array p0, p1, [Lytd;

    .line 34
    .line 35
    return-object p0

    .line 36
    :pswitch_9
    new-array p0, p1, [Lvwq;

    .line 37
    .line 38
    return-object p0

    .line 39
    :pswitch_a
    new-array p0, p1, [Lvqv;

    .line 40
    .line 41
    return-object p0

    .line 42
    :pswitch_b
    new-array p0, p1, [Lvqu;

    .line 43
    .line 44
    return-object p0

    .line 45
    :pswitch_c
    new-array p0, p1, [Lvqt;

    .line 46
    .line 47
    return-object p0

    .line 48
    :pswitch_d
    new-array p0, p1, [Lvjk;

    .line 49
    .line 50
    return-object p0

    .line 51
    :pswitch_e
    new-array p0, p1, [Lttn;

    .line 52
    .line 53
    return-object p0

    .line 54
    :pswitch_f
    new-array p0, p1, [Lttj;

    .line 55
    .line 56
    return-object p0

    .line 57
    :pswitch_10
    new-array p0, p1, [Ltth;

    .line 58
    .line 59
    return-object p0

    .line 60
    :pswitch_11
    new-array p0, p1, [Ltsu;

    .line 61
    .line 62
    return-object p0

    .line 63
    :pswitch_12
    new-array p0, p1, [Lsgg;

    .line 64
    .line 65
    return-object p0

    .line 66
    :pswitch_13
    new-array p0, p1, [Ltss;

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
