.class public final Llff;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/os/Parcelable$Creator;


# static fields
.field public static final a:Llff;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Llff;

    .line 2
    .line 3
    const/16 v1, 0x9

    .line 4
    .line 5
    invoke-direct {v0, v1}, Llff;-><init>(I)V

    .line 6
    .line 7
    .line 8
    sput-object v0, Llff;->a:Llff;

    .line 9
    .line 10
    return-void
.end method

.method public constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Llff;->$cid:I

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
    iget p0, p0, Llff;->$cid:I

    .line 2
    .line 3
    const/4 v0, 0x5

    .line 4
    const-wide/16 v1, 0x0

    .line 5
    .line 6
    const/4 v3, 0x4

    .line 7
    const/4 v4, 0x3

    .line 8
    const/4 v5, 0x2

    .line 9
    const/4 v6, 0x1

    .line 10
    const/4 v7, 0x0

    .line 11
    const/4 v8, 0x0

    .line 12
    packed-switch p0, :pswitch_data_0

    .line 13
    .line 14
    .line 15
    invoke-static {p1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 16
    .line 17
    .line 18
    move-result p0

    .line 19
    move v11, v7

    .line 20
    move v12, v11

    .line 21
    move-object v9, v8

    .line 22
    move-object v10, v9

    .line 23
    move v8, v12

    .line 24
    goto/16 :goto_2b

    .line 25
    .line 26
    :pswitch_0
    invoke-static {p1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 27
    .line 28
    .line 29
    move-result p0

    .line 30
    move v0, v7

    .line 31
    move-object v1, v8

    .line 32
    :goto_0
    invoke-virtual {p1}, Landroid/os/Parcel;->dataPosition()I

    .line 33
    .line 34
    .line 35
    move-result v2

    .line 36
    if-ge v2, p0, :cond_4

    .line 37
    .line 38
    invoke-virtual {p1}, Landroid/os/Parcel;->readInt()I

    .line 39
    .line 40
    .line 41
    move-result v2

    .line 42
    int-to-char v9, v2

    .line 43
    if-eq v9, v6, :cond_3

    .line 44
    .line 45
    if-eq v9, v5, :cond_2

    .line 46
    .line 47
    if-eq v9, v4, :cond_1

    .line 48
    .line 49
    if-eq v9, v3, :cond_0

    .line 50
    .line 51
    invoke-static {p1, v2}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 52
    .line 53
    .line 54
    goto :goto_1

    .line 55
    :cond_0
    sget-object v1, Lcom/google/android/gms/auth/api/signin/GoogleSignInAccount;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 56
    .line 57
    invoke-static {p1, v2, v1}, Llqe;->T(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 58
    .line 59
    .line 60
    move-result-object v1

    .line 61
    check-cast v1, Lcom/google/android/gms/auth/api/signin/GoogleSignInAccount;

    .line 62
    .line 63
    goto :goto_1

    .line 64
    :cond_1
    invoke-static {p1, v2}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 65
    .line 66
    .line 67
    move-result v0

    .line 68
    goto :goto_1

    .line 69
    :cond_2
    sget-object v8, Landroid/accounts/Account;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 70
    .line 71
    invoke-static {p1, v2, v8}, Llqe;->T(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 72
    .line 73
    .line 74
    move-result-object v2

    .line 75
    check-cast v2, Landroid/accounts/Account;

    .line 76
    .line 77
    move-object v8, v2

    .line 78
    goto :goto_1

    .line 79
    :cond_3
    invoke-static {p1, v2}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 80
    .line 81
    .line 82
    move-result v2

    .line 83
    move v7, v2

    .line 84
    :goto_1
    goto :goto_0

    .line 85
    :cond_4
    invoke-static {p1, p0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 86
    .line 87
    .line 88
    new-instance p0, Llny;

    .line 89
    .line 90
    invoke-direct {p0, v7, v8, v0, v1}, Llny;-><init>(ILandroid/accounts/Account;ILcom/google/android/gms/auth/api/signin/GoogleSignInAccount;)V

    .line 91
    .line 92
    .line 93
    return-object p0

    .line 94
    :pswitch_1
    invoke-static {p1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 95
    .line 96
    .line 97
    move-result p0

    .line 98
    move v2, v7

    .line 99
    move v3, v2

    .line 100
    move v5, v3

    .line 101
    move-object v1, v8

    .line 102
    move-object v4, v1

    .line 103
    move-object v6, v4

    .line 104
    :goto_2
    invoke-virtual {p1}, Landroid/os/Parcel;->dataPosition()I

    .line 105
    .line 106
    .line 107
    move-result v0

    .line 108
    if-ge v0, p0, :cond_5

    .line 109
    .line 110
    invoke-virtual {p1}, Landroid/os/Parcel;->readInt()I

    .line 111
    .line 112
    .line 113
    move-result v0

    .line 114
    int-to-char v7, v0

    .line 115
    packed-switch v7, :pswitch_data_1

    .line 116
    .line 117
    .line 118
    invoke-static {p1, v0}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 119
    .line 120
    .line 121
    goto :goto_3

    .line 122
    :pswitch_2
    invoke-static {p1, v0}, Llqe;->ah(Landroid/os/Parcel;I)[I

    .line 123
    .line 124
    .line 125
    move-result-object v0

    .line 126
    move-object v6, v0

    .line 127
    goto :goto_3

    .line 128
    :pswitch_3
    invoke-static {p1, v0}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 129
    .line 130
    .line 131
    move-result v0

    .line 132
    move v5, v0

    .line 133
    goto :goto_3

    .line 134
    :pswitch_4
    invoke-static {p1, v0}, Llqe;->ah(Landroid/os/Parcel;I)[I

    .line 135
    .line 136
    .line 137
    move-result-object v0

    .line 138
    move-object v4, v0

    .line 139
    goto :goto_3

    .line 140
    :pswitch_5
    invoke-static {p1, v0}, Llqe;->af(Landroid/os/Parcel;I)Z

    .line 141
    .line 142
    .line 143
    move-result v0

    .line 144
    move v3, v0

    .line 145
    goto :goto_3

    .line 146
    :pswitch_6
    invoke-static {p1, v0}, Llqe;->af(Landroid/os/Parcel;I)Z

    .line 147
    .line 148
    .line 149
    move-result v0

    .line 150
    move v2, v0

    .line 151
    goto :goto_3

    .line 152
    :pswitch_7
    sget-object v1, Llob;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 153
    .line 154
    invoke-static {p1, v0, v1}, Llqe;->T(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 155
    .line 156
    .line 157
    move-result-object v0

    .line 158
    check-cast v0, Llob;

    .line 159
    .line 160
    move-object v1, v0

    .line 161
    :goto_3
    goto :goto_2

    .line 162
    :cond_5
    invoke-static {p1, p0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 163
    .line 164
    .line 165
    new-instance v0, Llmt;

    .line 166
    .line 167
    invoke-direct/range {v0 .. v6}, Llmt;-><init>(Llob;ZZ[II[I)V

    .line 168
    .line 169
    .line 170
    goto/16 :goto_24

    .line 171
    .line 172
    :pswitch_8
    invoke-static {p1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 173
    .line 174
    .line 175
    move-result p0

    .line 176
    :goto_4
    invoke-virtual {p1}, Landroid/os/Parcel;->dataPosition()I

    .line 177
    .line 178
    .line 179
    move-result v0

    .line 180
    if-ge v0, p0, :cond_7

    .line 181
    .line 182
    invoke-virtual {p1}, Landroid/os/Parcel;->readInt()I

    .line 183
    .line 184
    .line 185
    move-result v0

    .line 186
    int-to-char v1, v0

    .line 187
    if-eq v1, v6, :cond_6

    .line 188
    .line 189
    invoke-static {p1, v0}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 190
    .line 191
    .line 192
    goto :goto_5

    .line 193
    :cond_6
    sget-object v1, Llmp;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 194
    .line 195
    invoke-static {p1, v0, v1}, Llqe;->ab(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)Ljava/util/ArrayList;

    .line 196
    .line 197
    .line 198
    move-result-object v0

    .line 199
    move-object v8, v0

    .line 200
    :goto_5
    goto :goto_4

    .line 201
    :cond_7
    invoke-static {p1, p0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 202
    .line 203
    .line 204
    new-instance p0, Llmq;

    .line 205
    .line 206
    invoke-direct {p0, v8}, Llmq;-><init>(Ljava/util/List;)V

    .line 207
    .line 208
    .line 209
    return-object p0

    .line 210
    :pswitch_9
    invoke-static {p1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 211
    .line 212
    .line 213
    move-result p0

    .line 214
    move v1, v6

    .line 215
    move v0, v7

    .line 216
    :goto_6
    invoke-virtual {p1}, Landroid/os/Parcel;->dataPosition()I

    .line 217
    .line 218
    .line 219
    move-result v2

    .line 220
    if-ge v2, p0, :cond_c

    .line 221
    .line 222
    invoke-virtual {p1}, Landroid/os/Parcel;->readInt()I

    .line 223
    .line 224
    .line 225
    move-result v2

    .line 226
    int-to-char v9, v2

    .line 227
    if-eq v9, v6, :cond_b

    .line 228
    .line 229
    if-eq v9, v5, :cond_a

    .line 230
    .line 231
    if-eq v9, v4, :cond_9

    .line 232
    .line 233
    if-eq v9, v3, :cond_8

    .line 234
    .line 235
    invoke-static {p1, v2}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 236
    .line 237
    .line 238
    goto :goto_7

    .line 239
    :cond_8
    invoke-static {p1, v2}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 240
    .line 241
    .line 242
    move-result v1

    .line 243
    goto :goto_7

    .line 244
    :cond_9
    invoke-static {p1, v2}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 245
    .line 246
    .line 247
    move-result v0

    .line 248
    goto :goto_7

    .line 249
    :cond_a
    invoke-static {p1, v2}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 250
    .line 251
    .line 252
    move-result-object v2

    .line 253
    move-object v8, v2

    .line 254
    goto :goto_7

    .line 255
    :cond_b
    invoke-static {p1, v2}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 256
    .line 257
    .line 258
    move-result v2

    .line 259
    move v7, v2

    .line 260
    :goto_7
    goto :goto_6

    .line 261
    :cond_c
    invoke-static {p1, p0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 262
    .line 263
    .line 264
    new-instance p0, Llmp;

    .line 265
    .line 266
    invoke-direct {p0, v7, v8, v0, v1}, Llmp;-><init>(ILjava/lang/String;II)V

    .line 267
    .line 268
    .line 269
    return-object p0

    .line 270
    :pswitch_a
    invoke-static {p1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 271
    .line 272
    .line 273
    move-result p0

    .line 274
    move-wide v10, v1

    .line 275
    move v12, v7

    .line 276
    move v13, v12

    .line 277
    move-object v9, v8

    .line 278
    move v8, v13

    .line 279
    :goto_8
    invoke-virtual {p1}, Landroid/os/Parcel;->dataPosition()I

    .line 280
    .line 281
    .line 282
    move-result v1

    .line 283
    if-ge v1, p0, :cond_12

    .line 284
    .line 285
    invoke-virtual {p1}, Landroid/os/Parcel;->readInt()I

    .line 286
    .line 287
    .line 288
    move-result v1

    .line 289
    int-to-char v2, v1

    .line 290
    if-eq v2, v6, :cond_11

    .line 291
    .line 292
    if-eq v2, v5, :cond_10

    .line 293
    .line 294
    if-eq v2, v4, :cond_f

    .line 295
    .line 296
    if-eq v2, v3, :cond_e

    .line 297
    .line 298
    if-eq v2, v0, :cond_d

    .line 299
    .line 300
    invoke-static {p1, v1}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 301
    .line 302
    .line 303
    goto :goto_9

    .line 304
    :cond_d
    invoke-static {p1, v1}, Llqe;->af(Landroid/os/Parcel;I)Z

    .line 305
    .line 306
    .line 307
    move-result v1

    .line 308
    move v13, v1

    .line 309
    goto :goto_9

    .line 310
    :cond_e
    invoke-static {p1, v1}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 311
    .line 312
    .line 313
    move-result v1

    .line 314
    move v12, v1

    .line 315
    goto :goto_9

    .line 316
    :cond_f
    invoke-static {p1, v1}, Llqe;->Q(Landroid/os/Parcel;I)J

    .line 317
    .line 318
    .line 319
    move-result-wide v1

    .line 320
    move-wide v10, v1

    .line 321
    goto :goto_9

    .line 322
    :cond_10
    invoke-static {p1, v1}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 323
    .line 324
    .line 325
    move-result-object v1

    .line 326
    move-object v9, v1

    .line 327
    goto :goto_9

    .line 328
    :cond_11
    invoke-static {p1, v1}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 329
    .line 330
    .line 331
    move-result v1

    .line 332
    move v8, v1

    .line 333
    :goto_9
    goto :goto_8

    .line 334
    :cond_12
    invoke-static {p1, p0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 335
    .line 336
    .line 337
    new-instance v7, Llmk;

    .line 338
    .line 339
    invoke-direct/range {v7 .. v13}, Llmk;-><init>(ILjava/lang/String;JIZ)V

    .line 340
    .line 341
    .line 342
    goto/16 :goto_2d

    .line 343
    .line 344
    :pswitch_b
    invoke-static {p1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 345
    .line 346
    .line 347
    move-result p0

    .line 348
    move v9, v7

    .line 349
    move v12, v9

    .line 350
    move-object v10, v8

    .line 351
    move-object v11, v10

    .line 352
    move-object v13, v11

    .line 353
    :goto_a
    invoke-virtual {p1}, Landroid/os/Parcel;->dataPosition()I

    .line 354
    .line 355
    .line 356
    move-result v0

    .line 357
    if-ge v0, p0, :cond_18

    .line 358
    .line 359
    invoke-virtual {p1}, Landroid/os/Parcel;->readInt()I

    .line 360
    .line 361
    .line 362
    move-result v0

    .line 363
    int-to-char v1, v0

    .line 364
    if-eq v1, v6, :cond_17

    .line 365
    .line 366
    if-eq v1, v5, :cond_16

    .line 367
    .line 368
    if-eq v1, v4, :cond_15

    .line 369
    .line 370
    if-eq v1, v3, :cond_14

    .line 371
    .line 372
    const/16 v2, 0x3e8

    .line 373
    .line 374
    if-eq v1, v2, :cond_13

    .line 375
    .line 376
    invoke-static {p1, v0}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 377
    .line 378
    .line 379
    goto :goto_b

    .line 380
    :cond_13
    invoke-static {p1, v0}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 381
    .line 382
    .line 383
    move-result v9

    .line 384
    goto :goto_b

    .line 385
    :cond_14
    invoke-static {p1, v0}, Llqe;->R(Landroid/os/Parcel;I)Landroid/os/Bundle;

    .line 386
    .line 387
    .line 388
    move-result-object v0

    .line 389
    move-object v13, v0

    .line 390
    goto :goto_b

    .line 391
    :cond_15
    invoke-static {p1, v0}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 392
    .line 393
    .line 394
    move-result v12

    .line 395
    goto :goto_b

    .line 396
    :cond_16
    sget-object v1, Landroid/database/CursorWindow;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 397
    .line 398
    invoke-static {p1, v0, v1}, Llqe;->aj(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)[Ljava/lang/Object;

    .line 399
    .line 400
    .line 401
    move-result-object v0

    .line 402
    check-cast v0, [Landroid/database/CursorWindow;

    .line 403
    .line 404
    move-object v11, v0

    .line 405
    goto :goto_b

    .line 406
    :cond_17
    invoke-static {p1, v0}, Llqe;->ak(Landroid/os/Parcel;I)[Ljava/lang/String;

    .line 407
    .line 408
    .line 409
    move-result-object v0

    .line 410
    move-object v10, v0

    .line 411
    :goto_b
    goto :goto_a

    .line 412
    :cond_18
    invoke-static {p1, p0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 413
    .line 414
    .line 415
    new-instance v8, Lcom/google/android/gms/common/data/DataHolder;

    .line 416
    .line 417
    invoke-direct/range {v8 .. v13}, Lcom/google/android/gms/common/data/DataHolder;-><init>(I[Ljava/lang/String;[Landroid/database/CursorWindow;ILandroid/os/Bundle;)V

    .line 418
    .line 419
    .line 420
    new-instance p0, Landroid/os/Bundle;

    .line 421
    .line 422
    invoke-direct {p0}, Landroid/os/Bundle;-><init>()V

    .line 423
    .line 424
    .line 425
    iput-object p0, v8, Lcom/google/android/gms/common/data/DataHolder;->c:Landroid/os/Bundle;

    .line 426
    .line 427
    move p0, v7

    .line 428
    :goto_c
    iget-object p1, v8, Lcom/google/android/gms/common/data/DataHolder;->b:[Ljava/lang/String;

    .line 429
    .line 430
    array-length v0, p1

    .line 431
    if-ge p0, v0, :cond_19

    .line 432
    .line 433
    iget-object v0, v8, Lcom/google/android/gms/common/data/DataHolder;->c:Landroid/os/Bundle;

    .line 434
    .line 435
    aget-object p1, p1, p0

    .line 436
    .line 437
    invoke-virtual {v0, p1, p0}, Landroid/os/Bundle;->putInt(Ljava/lang/String;I)V

    .line 438
    .line 439
    .line 440
    add-int/lit8 p0, p0, 0x1

    .line 441
    .line 442
    goto :goto_c

    .line 443
    :cond_19
    iget-object p0, v8, Lcom/google/android/gms/common/data/DataHolder;->d:[Landroid/database/CursorWindow;

    .line 444
    .line 445
    array-length p1, p0

    .line 446
    new-array v0, p1, [I

    .line 447
    .line 448
    iput-object v0, v8, Lcom/google/android/gms/common/data/DataHolder;->g:[I

    .line 449
    .line 450
    move v0, v7

    .line 451
    :goto_d
    if-ge v7, p1, :cond_1a

    .line 452
    .line 453
    iget-object v1, v8, Lcom/google/android/gms/common/data/DataHolder;->g:[I

    .line 454
    .line 455
    aput v0, v1, v7

    .line 456
    .line 457
    aget-object v1, p0, v7

    .line 458
    .line 459
    invoke-virtual {v1}, Landroid/database/CursorWindow;->getStartPosition()I

    .line 460
    .line 461
    .line 462
    move-result v1

    .line 463
    sub-int v1, v0, v1

    .line 464
    .line 465
    aget-object v2, p0, v7

    .line 466
    .line 467
    invoke-virtual {v2}, Landroid/database/CursorWindow;->getNumRows()I

    .line 468
    .line 469
    .line 470
    move-result v2

    .line 471
    sub-int/2addr v2, v1

    .line 472
    add-int/2addr v0, v2

    .line 473
    add-int/lit8 v7, v7, 0x1

    .line 474
    .line 475
    goto :goto_d

    .line 476
    :cond_1a
    move-object p0, v8

    .line 477
    return-object p0

    .line 478
    :pswitch_c
    invoke-static {p1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 479
    .line 480
    .line 481
    move-result p0

    .line 482
    move v0, v7

    .line 483
    :goto_e
    invoke-virtual {p1}, Landroid/os/Parcel;->dataPosition()I

    .line 484
    .line 485
    .line 486
    move-result v1

    .line 487
    if-ge v1, p0, :cond_1e

    .line 488
    .line 489
    invoke-virtual {p1}, Landroid/os/Parcel;->readInt()I

    .line 490
    .line 491
    .line 492
    move-result v1

    .line 493
    int-to-char v2, v1

    .line 494
    if-eq v2, v6, :cond_1d

    .line 495
    .line 496
    if-eq v2, v5, :cond_1c

    .line 497
    .line 498
    if-eq v2, v4, :cond_1b

    .line 499
    .line 500
    invoke-static {p1, v1}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 501
    .line 502
    .line 503
    goto :goto_f

    .line 504
    :cond_1b
    invoke-static {p1, v1}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 505
    .line 506
    .line 507
    move-result v0

    .line 508
    goto :goto_f

    .line 509
    :cond_1c
    sget-object v2, Landroid/os/ParcelFileDescriptor;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 510
    .line 511
    invoke-static {p1, v1, v2}, Llqe;->T(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 512
    .line 513
    .line 514
    move-result-object v1

    .line 515
    check-cast v1, Landroid/os/ParcelFileDescriptor;

    .line 516
    .line 517
    move-object v8, v1

    .line 518
    goto :goto_f

    .line 519
    :cond_1d
    invoke-static {p1, v1}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 520
    .line 521
    .line 522
    move-result v1

    .line 523
    move v7, v1

    .line 524
    :goto_f
    goto :goto_e

    .line 525
    :cond_1e
    invoke-static {p1, p0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 526
    .line 527
    .line 528
    new-instance p0, Lcom/google/android/gms/common/data/BitmapTeleporter;

    .line 529
    .line 530
    invoke-direct {p0, v7, v8, v0}, Lcom/google/android/gms/common/data/BitmapTeleporter;-><init>(ILandroid/os/ParcelFileDescriptor;I)V

    .line 531
    .line 532
    .line 533
    return-object p0

    .line 534
    :pswitch_d
    invoke-static {p1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 535
    .line 536
    .line 537
    move-result p0

    .line 538
    :goto_10
    invoke-virtual {p1}, Landroid/os/Parcel;->dataPosition()I

    .line 539
    .line 540
    .line 541
    move-result v0

    .line 542
    if-ge v0, p0, :cond_20

    .line 543
    .line 544
    invoke-virtual {p1}, Landroid/os/Parcel;->readInt()I

    .line 545
    .line 546
    .line 547
    move-result v0

    .line 548
    int-to-char v3, v0

    .line 549
    if-eq v3, v6, :cond_1f

    .line 550
    .line 551
    invoke-static {p1, v0}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 552
    .line 553
    .line 554
    goto :goto_11

    .line 555
    :cond_1f
    invoke-static {p1, v0}, Llqe;->Q(Landroid/os/Parcel;I)J

    .line 556
    .line 557
    .line 558
    move-result-wide v0

    .line 559
    move-wide v1, v0

    .line 560
    :goto_11
    goto :goto_10

    .line 561
    :cond_20
    invoke-static {p1, p0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 562
    .line 563
    .line 564
    new-instance p0, Lljx;

    .line 565
    .line 566
    invoke-direct {p0, v1, v2}, Lljx;-><init>(J)V

    .line 567
    .line 568
    .line 569
    return-object p0

    .line 570
    :pswitch_e
    invoke-static {p1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 571
    .line 572
    .line 573
    move-result p0

    .line 574
    :goto_12
    invoke-virtual {p1}, Landroid/os/Parcel;->dataPosition()I

    .line 575
    .line 576
    .line 577
    move-result v0

    .line 578
    if-ge v0, p0, :cond_23

    .line 579
    .line 580
    invoke-virtual {p1}, Landroid/os/Parcel;->readInt()I

    .line 581
    .line 582
    .line 583
    move-result v0

    .line 584
    int-to-char v1, v0

    .line 585
    if-eq v1, v6, :cond_22

    .line 586
    .line 587
    if-eq v1, v5, :cond_21

    .line 588
    .line 589
    invoke-static {p1, v0}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 590
    .line 591
    .line 592
    goto :goto_13

    .line 593
    :cond_21
    invoke-static {p1, v0}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 594
    .line 595
    .line 596
    move-result-object v0

    .line 597
    move-object v8, v0

    .line 598
    goto :goto_13

    .line 599
    :cond_22
    invoke-static {p1, v0}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 600
    .line 601
    .line 602
    move-result v0

    .line 603
    move v7, v0

    .line 604
    :goto_13
    goto :goto_12

    .line 605
    :cond_23
    invoke-static {p1, p0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 606
    .line 607
    .line 608
    new-instance p0, Lcom/google/android/gms/common/api/Scope;

    .line 609
    .line 610
    invoke-direct {p0, v7, v8}, Lcom/google/android/gms/common/api/Scope;-><init>(ILjava/lang/String;)V

    .line 611
    .line 612
    .line 613
    return-object p0

    .line 614
    :pswitch_f
    invoke-static {p1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 615
    .line 616
    .line 617
    move-result p0

    .line 618
    move v2, v6

    .line 619
    move v0, v7

    .line 620
    move v1, v0

    .line 621
    :goto_14
    invoke-virtual {p1}, Landroid/os/Parcel;->dataPosition()I

    .line 622
    .line 623
    .line 624
    move-result v8

    .line 625
    if-ge v8, p0, :cond_28

    .line 626
    .line 627
    invoke-virtual {p1}, Landroid/os/Parcel;->readInt()I

    .line 628
    .line 629
    .line 630
    move-result v8

    .line 631
    int-to-char v9, v8

    .line 632
    if-eq v9, v6, :cond_27

    .line 633
    .line 634
    if-eq v9, v5, :cond_26

    .line 635
    .line 636
    if-eq v9, v4, :cond_25

    .line 637
    .line 638
    if-eq v9, v3, :cond_24

    .line 639
    .line 640
    invoke-static {p1, v8}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 641
    .line 642
    .line 643
    goto :goto_15

    .line 644
    :cond_24
    invoke-static {p1, v8}, Llqe;->af(Landroid/os/Parcel;I)Z

    .line 645
    .line 646
    .line 647
    move-result v2

    .line 648
    goto :goto_15

    .line 649
    :cond_25
    invoke-static {p1, v8}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 650
    .line 651
    .line 652
    move-result v1

    .line 653
    goto :goto_15

    .line 654
    :cond_26
    invoke-static {p1, v8}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 655
    .line 656
    .line 657
    move-result v0

    .line 658
    goto :goto_15

    .line 659
    :cond_27
    invoke-static {p1, v8}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 660
    .line 661
    .line 662
    move-result v7

    .line 663
    :goto_15
    goto :goto_14

    .line 664
    :cond_28
    invoke-static {p1, p0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 665
    .line 666
    .line 667
    new-instance p0, Llji;

    .line 668
    .line 669
    invoke-direct {p0, v7, v0, v1, v2}, Llji;-><init>(IIIZ)V

    .line 670
    .line 671
    .line 672
    return-object p0

    .line 673
    :pswitch_10
    invoke-virtual {p1}, Landroid/os/Parcel;->dataPosition()I

    .line 674
    .line 675
    .line 676
    move-result p0

    .line 677
    invoke-virtual {p1}, Landroid/os/Parcel;->readInt()I

    .line 678
    .line 679
    .line 680
    move-result v0

    .line 681
    const v1, -0xc2a5d3a

    .line 682
    .line 683
    .line 684
    if-ne v0, v1, :cond_2d

    .line 685
    .line 686
    invoke-static {p1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 687
    .line 688
    .line 689
    move-result p0

    .line 690
    move-object v0, v8

    .line 691
    :goto_16
    invoke-virtual {p1}, Landroid/os/Parcel;->dataPosition()I

    .line 692
    .line 693
    .line 694
    move-result v1

    .line 695
    if-ge v1, p0, :cond_2c

    .line 696
    .line 697
    invoke-virtual {p1}, Landroid/os/Parcel;->readInt()I

    .line 698
    .line 699
    .line 700
    move-result v1

    .line 701
    int-to-char v2, v1

    .line 702
    if-eq v2, v6, :cond_2b

    .line 703
    .line 704
    if-eq v2, v5, :cond_2a

    .line 705
    .line 706
    if-eq v2, v4, :cond_29

    .line 707
    .line 708
    invoke-static {p1, v1}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 709
    .line 710
    .line 711
    goto :goto_17

    .line 712
    :cond_29
    sget-object v0, Lljx;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 713
    .line 714
    invoke-static {p1, v1, v0}, Llqe;->T(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 715
    .line 716
    .line 717
    move-result-object v0

    .line 718
    check-cast v0, Lljx;

    .line 719
    .line 720
    goto :goto_17

    .line 721
    :cond_2a
    invoke-static {p1, v1}, Llqe;->af(Landroid/os/Parcel;I)Z

    .line 722
    .line 723
    .line 724
    move-result v1

    .line 725
    move v7, v1

    .line 726
    goto :goto_17

    .line 727
    :cond_2b
    sget-object v2, Llji;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 728
    .line 729
    invoke-static {p1, v1, v2}, Llqe;->T(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 730
    .line 731
    .line 732
    move-result-object v1

    .line 733
    check-cast v1, Llji;

    .line 734
    .line 735
    move-object v8, v1

    .line 736
    :goto_17
    goto :goto_16

    .line 737
    :cond_2c
    invoke-static {p1, p0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 738
    .line 739
    .line 740
    new-instance p0, Lljg;

    .line 741
    .line 742
    invoke-direct {p0, v8, v7, v0}, Lljg;-><init>(Llji;ZLljx;)V

    .line 743
    .line 744
    .line 745
    return-object p0

    .line 746
    :cond_2d
    add-int/lit8 p0, p0, -0x4

    .line 747
    .line 748
    invoke-virtual {p1, p0}, Landroid/os/Parcel;->setDataPosition(I)V

    .line 749
    .line 750
    .line 751
    sget-object p0, Lljg;->a:Lljg;

    .line 752
    .line 753
    return-object p0

    .line 754
    :pswitch_11
    invoke-static {p1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 755
    .line 756
    .line 757
    move-result p0

    .line 758
    move v0, v7

    .line 759
    move-object v1, v8

    .line 760
    :goto_18
    invoke-virtual {p1}, Landroid/os/Parcel;->dataPosition()I

    .line 761
    .line 762
    .line 763
    move-result v2

    .line 764
    if-ge v2, p0, :cond_32

    .line 765
    .line 766
    invoke-virtual {p1}, Landroid/os/Parcel;->readInt()I

    .line 767
    .line 768
    .line 769
    move-result v2

    .line 770
    int-to-char v9, v2

    .line 771
    if-eq v9, v6, :cond_31

    .line 772
    .line 773
    if-eq v9, v5, :cond_30

    .line 774
    .line 775
    if-eq v9, v4, :cond_2f

    .line 776
    .line 777
    if-eq v9, v3, :cond_2e

    .line 778
    .line 779
    invoke-static {p1, v2}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 780
    .line 781
    .line 782
    goto :goto_19

    .line 783
    :cond_2e
    invoke-static {p1, v2}, Llqe;->af(Landroid/os/Parcel;I)Z

    .line 784
    .line 785
    .line 786
    move-result v0

    .line 787
    goto :goto_19

    .line 788
    :cond_2f
    invoke-static {p1, v2}, Llqe;->af(Landroid/os/Parcel;I)Z

    .line 789
    .line 790
    .line 791
    move-result v2

    .line 792
    move v7, v2

    .line 793
    goto :goto_19

    .line 794
    :cond_30
    invoke-static {p1, v2}, Llqe;->S(Landroid/os/Parcel;I)Landroid/os/IBinder;

    .line 795
    .line 796
    .line 797
    move-result-object v1

    .line 798
    goto :goto_19

    .line 799
    :cond_31
    invoke-static {p1, v2}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 800
    .line 801
    .line 802
    move-result-object v2

    .line 803
    move-object v8, v2

    .line 804
    :goto_19
    goto :goto_18

    .line 805
    :cond_32
    invoke-static {p1, p0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 806
    .line 807
    .line 808
    new-instance p0, Lliq;

    .line 809
    .line 810
    invoke-direct {p0, v8, v1, v7, v0}, Lliq;-><init>(Ljava/lang/String;Landroid/os/IBinder;ZZ)V

    .line 811
    .line 812
    .line 813
    return-object p0

    .line 814
    :pswitch_12
    invoke-static {p1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 815
    .line 816
    .line 817
    move-result p0

    .line 818
    const-wide/16 v1, -0x1

    .line 819
    .line 820
    move-wide v12, v1

    .line 821
    move v10, v7

    .line 822
    move v11, v10

    .line 823
    move-object v9, v8

    .line 824
    move v8, v11

    .line 825
    :goto_1a
    invoke-virtual {p1}, Landroid/os/Parcel;->dataPosition()I

    .line 826
    .line 827
    .line 828
    move-result v1

    .line 829
    if-ge v1, p0, :cond_38

    .line 830
    .line 831
    invoke-virtual {p1}, Landroid/os/Parcel;->readInt()I

    .line 832
    .line 833
    .line 834
    move-result v1

    .line 835
    int-to-char v2, v1

    .line 836
    if-eq v2, v6, :cond_37

    .line 837
    .line 838
    if-eq v2, v5, :cond_36

    .line 839
    .line 840
    if-eq v2, v4, :cond_35

    .line 841
    .line 842
    if-eq v2, v3, :cond_34

    .line 843
    .line 844
    if-eq v2, v0, :cond_33

    .line 845
    .line 846
    invoke-static {p1, v1}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 847
    .line 848
    .line 849
    goto :goto_1b

    .line 850
    :cond_33
    invoke-static {p1, v1}, Llqe;->Q(Landroid/os/Parcel;I)J

    .line 851
    .line 852
    .line 853
    move-result-wide v1

    .line 854
    move-wide v12, v1

    .line 855
    goto :goto_1b

    .line 856
    :cond_34
    invoke-static {p1, v1}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 857
    .line 858
    .line 859
    move-result v1

    .line 860
    move v11, v1

    .line 861
    goto :goto_1b

    .line 862
    :cond_35
    invoke-static {p1, v1}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 863
    .line 864
    .line 865
    move-result v1

    .line 866
    move v10, v1

    .line 867
    goto :goto_1b

    .line 868
    :cond_36
    invoke-static {p1, v1}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 869
    .line 870
    .line 871
    move-result-object v1

    .line 872
    move-object v9, v1

    .line 873
    goto :goto_1b

    .line 874
    :cond_37
    invoke-static {p1, v1}, Llqe;->af(Landroid/os/Parcel;I)Z

    .line 875
    .line 876
    .line 877
    move-result v1

    .line 878
    move v8, v1

    .line 879
    :goto_1b
    goto :goto_1a

    .line 880
    :cond_38
    invoke-static {p1, p0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 881
    .line 882
    .line 883
    new-instance v7, Llip;

    .line 884
    .line 885
    invoke-direct/range {v7 .. v13}, Llip;-><init>(ZLjava/lang/String;IIJ)V

    .line 886
    .line 887
    .line 888
    goto/16 :goto_2d

    .line 889
    .line 890
    :pswitch_13
    invoke-static {p1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 891
    .line 892
    .line 893
    move-result p0

    .line 894
    move v2, v7

    .line 895
    move v3, v2

    .line 896
    move v5, v3

    .line 897
    move v6, v5

    .line 898
    move-object v1, v8

    .line 899
    move-object v4, v1

    .line 900
    :goto_1c
    invoke-virtual {p1}, Landroid/os/Parcel;->dataPosition()I

    .line 901
    .line 902
    .line 903
    move-result v0

    .line 904
    if-ge v0, p0, :cond_39

    .line 905
    .line 906
    invoke-virtual {p1}, Landroid/os/Parcel;->readInt()I

    .line 907
    .line 908
    .line 909
    move-result v0

    .line 910
    int-to-char v8, v0

    .line 911
    packed-switch v8, :pswitch_data_2

    .line 912
    .line 913
    .line 914
    :pswitch_14
    invoke-static {p1, v0}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 915
    .line 916
    .line 917
    goto :goto_1d

    .line 918
    :pswitch_15
    invoke-static {p1, v0}, Llqe;->af(Landroid/os/Parcel;I)Z

    .line 919
    .line 920
    .line 921
    move-result v0

    .line 922
    move v7, v0

    .line 923
    goto :goto_1d

    .line 924
    :pswitch_16
    invoke-static {p1, v0}, Llqe;->af(Landroid/os/Parcel;I)Z

    .line 925
    .line 926
    .line 927
    move-result v0

    .line 928
    move v6, v0

    .line 929
    goto :goto_1d

    .line 930
    :pswitch_17
    invoke-static {p1, v0}, Llqe;->af(Landroid/os/Parcel;I)Z

    .line 931
    .line 932
    .line 933
    move-result v0

    .line 934
    move v5, v0

    .line 935
    goto :goto_1d

    .line 936
    :pswitch_18
    invoke-static {p1, v0}, Llqe;->S(Landroid/os/Parcel;I)Landroid/os/IBinder;

    .line 937
    .line 938
    .line 939
    move-result-object v0

    .line 940
    move-object v4, v0

    .line 941
    goto :goto_1d

    .line 942
    :pswitch_19
    invoke-static {p1, v0}, Llqe;->af(Landroid/os/Parcel;I)Z

    .line 943
    .line 944
    .line 945
    move-result v0

    .line 946
    move v3, v0

    .line 947
    goto :goto_1d

    .line 948
    :pswitch_1a
    invoke-static {p1, v0}, Llqe;->af(Landroid/os/Parcel;I)Z

    .line 949
    .line 950
    .line 951
    move-result v0

    .line 952
    move v2, v0

    .line 953
    goto :goto_1d

    .line 954
    :pswitch_1b
    invoke-static {p1, v0}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 955
    .line 956
    .line 957
    move-result-object v0

    .line 958
    move-object v1, v0

    .line 959
    :goto_1d
    goto :goto_1c

    .line 960
    :cond_39
    invoke-static {p1, p0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 961
    .line 962
    .line 963
    new-instance v0, Llio;

    .line 964
    .line 965
    invoke-direct/range {v0 .. v7}, Llio;-><init>(Ljava/lang/String;ZZLandroid/os/IBinder;ZZZ)V

    .line 966
    .line 967
    .line 968
    goto/16 :goto_24

    .line 969
    .line 970
    :pswitch_1c
    invoke-static {p1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 971
    .line 972
    .line 973
    move-result p0

    .line 974
    move v0, v7

    .line 975
    move v1, v0

    .line 976
    :goto_1e
    invoke-virtual {p1}, Landroid/os/Parcel;->dataPosition()I

    .line 977
    .line 978
    .line 979
    move-result v2

    .line 980
    if-ge v2, p0, :cond_3d

    .line 981
    .line 982
    invoke-virtual {p1}, Landroid/os/Parcel;->readInt()I

    .line 983
    .line 984
    .line 985
    move-result v2

    .line 986
    int-to-char v3, v2

    .line 987
    if-eq v3, v6, :cond_3c

    .line 988
    .line 989
    if-eq v3, v5, :cond_3b

    .line 990
    .line 991
    if-eq v3, v4, :cond_3a

    .line 992
    .line 993
    invoke-static {p1, v2}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 994
    .line 995
    .line 996
    goto :goto_1f

    .line 997
    :cond_3a
    invoke-static {p1, v2}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 998
    .line 999
    .line 1000
    move-result v1

    .line 1001
    goto :goto_1f

    .line 1002
    :cond_3b
    invoke-static {p1, v2}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 1003
    .line 1004
    .line 1005
    move-result v0

    .line 1006
    goto :goto_1f

    .line 1007
    :cond_3c
    invoke-static {p1, v2}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 1008
    .line 1009
    .line 1010
    move-result v2

    .line 1011
    move v7, v2

    .line 1012
    :goto_1f
    goto :goto_1e

    .line 1013
    :cond_3d
    invoke-static {p1, p0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 1014
    .line 1015
    .line 1016
    new-instance p0, Llhj;

    .line 1017
    .line 1018
    invoke-direct {p0, v7, v0, v1}, Llhj;-><init>(III)V

    .line 1019
    .line 1020
    .line 1021
    return-object p0

    .line 1022
    :pswitch_1d
    invoke-static {p1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 1023
    .line 1024
    .line 1025
    move-result p0

    .line 1026
    move-object v0, v8

    .line 1027
    :goto_20
    invoke-virtual {p1}, Landroid/os/Parcel;->dataPosition()I

    .line 1028
    .line 1029
    .line 1030
    move-result v1

    .line 1031
    if-ge v1, p0, :cond_40

    .line 1032
    .line 1033
    invoke-virtual {p1}, Landroid/os/Parcel;->readInt()I

    .line 1034
    .line 1035
    .line 1036
    move-result v1

    .line 1037
    int-to-char v2, v1

    .line 1038
    if-eq v2, v6, :cond_3f

    .line 1039
    .line 1040
    if-eq v2, v5, :cond_3e

    .line 1041
    .line 1042
    invoke-static {p1, v1}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 1043
    .line 1044
    .line 1045
    goto :goto_21

    .line 1046
    :cond_3e
    sget-object v0, Llhe;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 1047
    .line 1048
    invoke-static {p1, v1, v0}, Llqe;->T(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 1049
    .line 1050
    .line 1051
    move-result-object v0

    .line 1052
    check-cast v0, Llhe;

    .line 1053
    .line 1054
    goto :goto_21

    .line 1055
    :cond_3f
    sget-object v2, Llgy;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 1056
    .line 1057
    invoke-static {p1, v1, v2}, Llqe;->ab(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)Ljava/util/ArrayList;

    .line 1058
    .line 1059
    .line 1060
    move-result-object v1

    .line 1061
    move-object v8, v1

    .line 1062
    :goto_21
    goto :goto_20

    .line 1063
    :cond_40
    invoke-static {p1, p0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 1064
    .line 1065
    .line 1066
    new-instance p0, Llfy;

    .line 1067
    .line 1068
    invoke-direct {p0, v8, v0}, Llfy;-><init>(Ljava/util/List;Llhe;)V

    .line 1069
    .line 1070
    .line 1071
    return-object p0

    .line 1072
    :pswitch_1e
    invoke-static {p1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 1073
    .line 1074
    .line 1075
    move-result p0

    .line 1076
    move-object v3, v8

    .line 1077
    move-object v4, v3

    .line 1078
    move-object v5, v4

    .line 1079
    move-object v6, v5

    .line 1080
    move-object v9, v6

    .line 1081
    move-object v10, v9

    .line 1082
    move-object v11, v10

    .line 1083
    move-object v12, v11

    .line 1084
    move-wide v7, v1

    .line 1085
    move-object v1, v12

    .line 1086
    move-object v2, v1

    .line 1087
    :goto_22
    invoke-virtual {p1}, Landroid/os/Parcel;->dataPosition()I

    .line 1088
    .line 1089
    .line 1090
    move-result v0

    .line 1091
    if-ge v0, p0, :cond_41

    .line 1092
    .line 1093
    invoke-virtual {p1}, Landroid/os/Parcel;->readInt()I

    .line 1094
    .line 1095
    .line 1096
    move-result v0

    .line 1097
    int-to-char v13, v0

    .line 1098
    packed-switch v13, :pswitch_data_3

    .line 1099
    .line 1100
    .line 1101
    invoke-static {p1, v0}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 1102
    .line 1103
    .line 1104
    goto :goto_23

    .line 1105
    :pswitch_1f
    invoke-static {p1, v0}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 1106
    .line 1107
    .line 1108
    move-result-object v0

    .line 1109
    move-object v12, v0

    .line 1110
    goto :goto_23

    .line 1111
    :pswitch_20
    invoke-static {p1, v0}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 1112
    .line 1113
    .line 1114
    move-result-object v0

    .line 1115
    move-object v11, v0

    .line 1116
    goto :goto_23

    .line 1117
    :pswitch_21
    sget-object v10, Lcom/google/android/gms/common/api/Scope;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 1118
    .line 1119
    invoke-static {p1, v0, v10}, Llqe;->ab(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)Ljava/util/ArrayList;

    .line 1120
    .line 1121
    .line 1122
    move-result-object v0

    .line 1123
    move-object v10, v0

    .line 1124
    goto :goto_23

    .line 1125
    :pswitch_22
    invoke-static {p1, v0}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 1126
    .line 1127
    .line 1128
    move-result-object v0

    .line 1129
    move-object v9, v0

    .line 1130
    goto :goto_23

    .line 1131
    :pswitch_23
    invoke-static {p1, v0}, Llqe;->Q(Landroid/os/Parcel;I)J

    .line 1132
    .line 1133
    .line 1134
    move-result-wide v7

    .line 1135
    goto :goto_23

    .line 1136
    :pswitch_24
    invoke-static {p1, v0}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 1137
    .line 1138
    .line 1139
    move-result-object v0

    .line 1140
    move-object v6, v0

    .line 1141
    goto :goto_23

    .line 1142
    :pswitch_25
    sget-object v5, Landroid/net/Uri;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 1143
    .line 1144
    invoke-static {p1, v0, v5}, Llqe;->T(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 1145
    .line 1146
    .line 1147
    move-result-object v0

    .line 1148
    check-cast v0, Landroid/net/Uri;

    .line 1149
    .line 1150
    move-object v5, v0

    .line 1151
    goto :goto_23

    .line 1152
    :pswitch_26
    invoke-static {p1, v0}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 1153
    .line 1154
    .line 1155
    move-result-object v0

    .line 1156
    move-object v4, v0

    .line 1157
    goto :goto_23

    .line 1158
    :pswitch_27
    invoke-static {p1, v0}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 1159
    .line 1160
    .line 1161
    move-result-object v0

    .line 1162
    move-object v3, v0

    .line 1163
    goto :goto_23

    .line 1164
    :pswitch_28
    invoke-static {p1, v0}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 1165
    .line 1166
    .line 1167
    move-result-object v0

    .line 1168
    move-object v2, v0

    .line 1169
    goto :goto_23

    .line 1170
    :pswitch_29
    invoke-static {p1, v0}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 1171
    .line 1172
    .line 1173
    move-result-object v0

    .line 1174
    move-object v1, v0

    .line 1175
    :goto_23
    goto :goto_22

    .line 1176
    :cond_41
    invoke-static {p1, p0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 1177
    .line 1178
    .line 1179
    new-instance v0, Lcom/google/android/gms/auth/api/signin/GoogleSignInAccount;

    .line 1180
    .line 1181
    invoke-direct/range {v0 .. v12}, Lcom/google/android/gms/auth/api/signin/GoogleSignInAccount;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Landroid/net/Uri;Ljava/lang/String;JLjava/lang/String;Ljava/util/List;Ljava/lang/String;Ljava/lang/String;)V

    .line 1182
    .line 1183
    .line 1184
    :goto_24
    move-object p0, v0

    .line 1185
    return-object p0

    .line 1186
    :pswitch_2a
    invoke-static {p1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 1187
    .line 1188
    .line 1189
    move-result p0

    .line 1190
    move-object v0, v8

    .line 1191
    :goto_25
    invoke-virtual {p1}, Landroid/os/Parcel;->dataPosition()I

    .line 1192
    .line 1193
    .line 1194
    move-result v1

    .line 1195
    if-ge v1, p0, :cond_44

    .line 1196
    .line 1197
    invoke-virtual {p1}, Landroid/os/Parcel;->readInt()I

    .line 1198
    .line 1199
    .line 1200
    move-result v1

    .line 1201
    int-to-char v2, v1

    .line 1202
    if-eq v2, v6, :cond_43

    .line 1203
    .line 1204
    if-eq v2, v5, :cond_42

    .line 1205
    .line 1206
    invoke-static {p1, v1}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 1207
    .line 1208
    .line 1209
    goto :goto_26

    .line 1210
    :cond_42
    invoke-static {p1, v1}, Llqe;->aa(Landroid/os/Parcel;I)Ljava/util/ArrayList;

    .line 1211
    .line 1212
    .line 1213
    move-result-object v0

    .line 1214
    goto :goto_26

    .line 1215
    :cond_43
    invoke-static {p1, v1}, Llqe;->X(Landroid/os/Parcel;I)Ljava/lang/Long;

    .line 1216
    .line 1217
    .line 1218
    move-result-object v1

    .line 1219
    move-object v8, v1

    .line 1220
    :goto_26
    goto :goto_25

    .line 1221
    :cond_44
    invoke-static {p1, p0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 1222
    .line 1223
    .line 1224
    new-instance p0, Llfg;

    .line 1225
    .line 1226
    invoke-direct {p0, v8, v0}, Llfg;-><init>(Ljava/lang/Long;Ljava/util/List;)V

    .line 1227
    .line 1228
    .line 1229
    return-object p0

    .line 1230
    :pswitch_2b
    invoke-static {p1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 1231
    .line 1232
    .line 1233
    move-result p0

    .line 1234
    move-object v0, v8

    .line 1235
    :goto_27
    invoke-virtual {p1}, Landroid/os/Parcel;->dataPosition()I

    .line 1236
    .line 1237
    .line 1238
    move-result v1

    .line 1239
    if-ge v1, p0, :cond_47

    .line 1240
    .line 1241
    invoke-virtual {p1}, Landroid/os/Parcel;->readInt()I

    .line 1242
    .line 1243
    .line 1244
    move-result v1

    .line 1245
    int-to-char v2, v1

    .line 1246
    if-eq v2, v6, :cond_46

    .line 1247
    .line 1248
    if-eq v2, v5, :cond_45

    .line 1249
    .line 1250
    invoke-static {p1, v1}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 1251
    .line 1252
    .line 1253
    goto :goto_28

    .line 1254
    :cond_45
    sget-object v0, Llfg;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 1255
    .line 1256
    invoke-static {p1, v1, v0}, Llqe;->T(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 1257
    .line 1258
    .line 1259
    move-result-object v0

    .line 1260
    check-cast v0, Llfg;

    .line 1261
    .line 1262
    goto :goto_28

    .line 1263
    :cond_46
    invoke-static {p1, v1}, Llqe;->Y(Landroid/os/Parcel;I)Ljava/lang/String;

    .line 1264
    .line 1265
    .line 1266
    move-result-object v1

    .line 1267
    move-object v8, v1

    .line 1268
    :goto_28
    goto :goto_27

    .line 1269
    :cond_47
    invoke-static {p1, p0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 1270
    .line 1271
    .line 1272
    new-instance p0, Llfb;

    .line 1273
    .line 1274
    invoke-direct {p0, v8, v0}, Llfb;-><init>(Ljava/lang/String;Llfg;)V

    .line 1275
    .line 1276
    .line 1277
    goto :goto_2e

    .line 1278
    :pswitch_2c
    invoke-static {p1}, Llqe;->P(Landroid/os/Parcel;)I

    .line 1279
    .line 1280
    .line 1281
    move-result p0

    .line 1282
    move-object v0, v8

    .line 1283
    :goto_29
    invoke-virtual {p1}, Landroid/os/Parcel;->dataPosition()I

    .line 1284
    .line 1285
    .line 1286
    move-result v1

    .line 1287
    if-ge v1, p0, :cond_4a

    .line 1288
    .line 1289
    invoke-virtual {p1}, Landroid/os/Parcel;->readInt()I

    .line 1290
    .line 1291
    .line 1292
    move-result v1

    .line 1293
    int-to-char v2, v1

    .line 1294
    if-eq v2, v6, :cond_49

    .line 1295
    .line 1296
    if-eq v2, v5, :cond_48

    .line 1297
    .line 1298
    invoke-static {p1, v1}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 1299
    .line 1300
    .line 1301
    goto :goto_2a

    .line 1302
    :cond_48
    invoke-static {p1, v1}, Llqe;->aa(Landroid/os/Parcel;I)Ljava/util/ArrayList;

    .line 1303
    .line 1304
    .line 1305
    move-result-object v0

    .line 1306
    goto :goto_2a

    .line 1307
    :cond_49
    sget-object v2, Llfc;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 1308
    .line 1309
    invoke-static {p1, v1, v2}, Llqe;->T(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 1310
    .line 1311
    .line 1312
    move-result-object v1

    .line 1313
    check-cast v1, Llfc;

    .line 1314
    .line 1315
    move-object v8, v1

    .line 1316
    :goto_2a
    goto :goto_29

    .line 1317
    :cond_4a
    invoke-static {p1, p0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 1318
    .line 1319
    .line 1320
    new-instance p0, Llfe;

    .line 1321
    .line 1322
    invoke-direct {p0, v8, v0}, Llfe;-><init>(Llfc;Ljava/util/List;)V

    .line 1323
    .line 1324
    .line 1325
    goto :goto_2e

    .line 1326
    :goto_2b
    invoke-virtual {p1}, Landroid/os/Parcel;->dataPosition()I

    .line 1327
    .line 1328
    .line 1329
    move-result v1

    .line 1330
    if-ge v1, p0, :cond_50

    .line 1331
    .line 1332
    invoke-virtual {p1}, Landroid/os/Parcel;->readInt()I

    .line 1333
    .line 1334
    .line 1335
    move-result v1

    .line 1336
    int-to-char v2, v1

    .line 1337
    if-eq v2, v6, :cond_4f

    .line 1338
    .line 1339
    if-eq v2, v5, :cond_4e

    .line 1340
    .line 1341
    if-eq v2, v4, :cond_4d

    .line 1342
    .line 1343
    if-eq v2, v3, :cond_4c

    .line 1344
    .line 1345
    if-eq v2, v0, :cond_4b

    .line 1346
    .line 1347
    invoke-static {p1, v1}, Llqe;->ae(Landroid/os/Parcel;I)V

    .line 1348
    .line 1349
    .line 1350
    goto :goto_2c

    .line 1351
    :cond_4b
    invoke-static {p1, v1}, Llqe;->af(Landroid/os/Parcel;I)Z

    .line 1352
    .line 1353
    .line 1354
    move-result v1

    .line 1355
    move v12, v1

    .line 1356
    goto :goto_2c

    .line 1357
    :cond_4c
    invoke-static {p1, v1}, Llqe;->af(Landroid/os/Parcel;I)Z

    .line 1358
    .line 1359
    .line 1360
    move-result v1

    .line 1361
    move v11, v1

    .line 1362
    goto :goto_2c

    .line 1363
    :cond_4d
    sget-object v2, Llhx;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 1364
    .line 1365
    invoke-static {p1, v1, v2}, Llqe;->T(Landroid/os/Parcel;ILandroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 1366
    .line 1367
    .line 1368
    move-result-object v1

    .line 1369
    check-cast v1, Llhx;

    .line 1370
    .line 1371
    move-object v10, v1

    .line 1372
    goto :goto_2c

    .line 1373
    :cond_4e
    invoke-static {p1, v1}, Llqe;->S(Landroid/os/Parcel;I)Landroid/os/IBinder;

    .line 1374
    .line 1375
    .line 1376
    move-result-object v1

    .line 1377
    move-object v9, v1

    .line 1378
    goto :goto_2c

    .line 1379
    :cond_4f
    invoke-static {p1, v1}, Llqe;->N(Landroid/os/Parcel;I)I

    .line 1380
    .line 1381
    .line 1382
    move-result v1

    .line 1383
    move v8, v1

    .line 1384
    :goto_2c
    goto :goto_2b

    .line 1385
    :cond_50
    invoke-static {p1, p0}, Llqe;->ac(Landroid/os/Parcel;I)V

    .line 1386
    .line 1387
    .line 1388
    new-instance v7, Llnz;

    .line 1389
    .line 1390
    invoke-direct/range {v7 .. v12}, Llnz;-><init>(ILandroid/os/IBinder;Llhx;ZZ)V

    .line 1391
    .line 1392
    .line 1393
    :goto_2d
    move-object p0, v7

    .line 1394
    :goto_2e
    return-object p0

    .line 1395
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_2c
        :pswitch_2b
        :pswitch_2a
        :pswitch_1e
        :pswitch_1d
        :pswitch_1c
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
        :pswitch_1
        :pswitch_0
    .end packed-switch

    .line 1396
    .line 1397
    .line 1398
    .line 1399
    .line 1400
    .line 1401
    .line 1402
    .line 1403
    .line 1404
    .line 1405
    .line 1406
    .line 1407
    .line 1408
    .line 1409
    .line 1410
    .line 1411
    .line 1412
    .line 1413
    .line 1414
    .line 1415
    .line 1416
    .line 1417
    .line 1418
    .line 1419
    .line 1420
    .line 1421
    .line 1422
    .line 1423
    .line 1424
    .line 1425
    .line 1426
    .line 1427
    .line 1428
    .line 1429
    .line 1430
    .line 1431
    .line 1432
    .line 1433
    .line 1434
    .line 1435
    .line 1436
    .line 1437
    .line 1438
    .line 1439
    :pswitch_data_1
    .packed-switch 0x1
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
    .end packed-switch

    .line 1440
    .line 1441
    .line 1442
    .line 1443
    .line 1444
    .line 1445
    .line 1446
    .line 1447
    .line 1448
    .line 1449
    .line 1450
    .line 1451
    .line 1452
    .line 1453
    .line 1454
    .line 1455
    :pswitch_data_2
    .packed-switch 0x1
        :pswitch_1b
        :pswitch_1a
        :pswitch_19
        :pswitch_18
        :pswitch_17
        :pswitch_16
        :pswitch_14
        :pswitch_15
    .end packed-switch

    .line 1456
    .line 1457
    .line 1458
    .line 1459
    .line 1460
    .line 1461
    .line 1462
    .line 1463
    .line 1464
    .line 1465
    .line 1466
    .line 1467
    .line 1468
    .line 1469
    .line 1470
    .line 1471
    .line 1472
    .line 1473
    .line 1474
    .line 1475
    :pswitch_data_3
    .packed-switch 0x2
        :pswitch_29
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
    .end packed-switch
.end method

.method public final synthetic newArray(I)[Ljava/lang/Object;
    .locals 0

    .line 1
    iget p0, p0, Llff;->$cid:I

    .line 2
    .line 3
    packed-switch p0, :pswitch_data_0

    .line 4
    .line 5
    .line 6
    new-array p0, p1, [Llnz;

    .line 7
    .line 8
    return-object p0

    .line 9
    :pswitch_0
    new-array p0, p1, [Llny;

    .line 10
    .line 11
    return-object p0

    .line 12
    :pswitch_1
    new-array p0, p1, [Llmt;

    .line 13
    .line 14
    return-object p0

    .line 15
    :pswitch_2
    new-array p0, p1, [Llmq;

    .line 16
    .line 17
    return-object p0

    .line 18
    :pswitch_3
    new-array p0, p1, [Llmp;

    .line 19
    .line 20
    return-object p0

    .line 21
    :pswitch_4
    new-array p0, p1, [Llmk;

    .line 22
    .line 23
    return-object p0

    .line 24
    :pswitch_5
    new-array p0, p1, [Lcom/google/android/gms/common/data/DataHolder;

    .line 25
    .line 26
    return-object p0

    .line 27
    :pswitch_6
    new-array p0, p1, [Lcom/google/android/gms/common/data/BitmapTeleporter;

    .line 28
    .line 29
    return-object p0

    .line 30
    :pswitch_7
    new-array p0, p1, [Lljx;

    .line 31
    .line 32
    return-object p0

    .line 33
    :pswitch_8
    new-array p0, p1, [Lcom/google/android/gms/common/api/Scope;

    .line 34
    .line 35
    return-object p0

    .line 36
    :pswitch_9
    new-array p0, p1, [Llji;

    .line 37
    .line 38
    return-object p0

    .line 39
    :pswitch_a
    new-array p0, p1, [Lljg;

    .line 40
    .line 41
    return-object p0

    .line 42
    :pswitch_b
    new-array p0, p1, [Lliq;

    .line 43
    .line 44
    return-object p0

    .line 45
    :pswitch_c
    new-array p0, p1, [Llip;

    .line 46
    .line 47
    return-object p0

    .line 48
    :pswitch_d
    new-array p0, p1, [Llio;

    .line 49
    .line 50
    return-object p0

    .line 51
    :pswitch_e
    new-array p0, p1, [Llhj;

    .line 52
    .line 53
    return-object p0

    .line 54
    :pswitch_f
    new-array p0, p1, [Llfy;

    .line 55
    .line 56
    return-object p0

    .line 57
    :pswitch_10
    new-array p0, p1, [Lcom/google/android/gms/auth/api/signin/GoogleSignInAccount;

    .line 58
    .line 59
    return-object p0

    .line 60
    :pswitch_11
    new-array p0, p1, [Llfg;

    .line 61
    .line 62
    return-object p0

    .line 63
    :pswitch_12
    new-array p0, p1, [Llfb;

    .line 64
    .line 65
    return-object p0

    .line 66
    :pswitch_13
    new-array p0, p1, [Llfe;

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
