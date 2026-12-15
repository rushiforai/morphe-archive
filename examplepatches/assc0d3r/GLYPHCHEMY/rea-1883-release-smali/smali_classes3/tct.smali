.class public final Ltct;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ltcw;


# instance fields
.field public final a:Lsza;

.field public final b:Ltka;


# direct methods
.method public constructor <init>(Ltka;Lsza;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p2, p0, Ltct;->a:Lsza;

    .line 5
    .line 6
    iput-object p1, p0, Ltct;->b:Ltka;

    .line 7
    .line 8
    return-void
.end method

.method private final c(Ltbx;)Z
    .locals 0

    .line 1
    iget-object p1, p1, Ltbx;->c:Ltaq;

    .line 2
    .line 3
    iget-object p1, p1, Ltaq;->l:Lkyi;

    .line 4
    .line 5
    iget-object p0, p0, Ltct;->b:Ltka;

    .line 6
    .line 7
    invoke-virtual {p0}, Ltka;->d()Z

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    if-nez p0, :cond_0

    .line 12
    .line 13
    const/4 p0, 0x0

    .line 14
    goto :goto_0

    .line 15
    :cond_0
    iget-boolean p0, p1, Lkyi;->c:Z

    .line 16
    .line 17
    :goto_0
    return p0
.end method

.method private static d(Ltbx;)Z
    .locals 1

    .line 1
    iget-object p0, p0, Ltbx;->c:Ltaq;

    .line 2
    .line 3
    iget-object p0, p0, Ltaq;->l:Lkyi;

    .line 4
    .line 5
    iget p0, p0, Lkyi;->b:I

    .line 6
    .line 7
    invoke-static {p0}, Lkyh;->b(I)Lkyh;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    if-nez p0, :cond_0

    .line 12
    .line 13
    sget-object p0, Lkyh;->j:Lkyh;

    .line 14
    .line 15
    :cond_0
    sget-object v0, Lkyh;->i:Lkyh;

    .line 16
    .line 17
    if-ne p0, v0, :cond_1

    .line 18
    .line 19
    const/4 p0, 0x1

    .line 20
    goto :goto_0

    .line 21
    :cond_1
    const/4 p0, 0x0

    .line 22
    :goto_0
    return p0
.end method


# virtual methods
.method public final a(Ltbx;Ltau;)Z
    .locals 0

    .line 1
    iget-object p1, p1, Ltbx;->c:Ltaq;

    .line 2
    .line 3
    iget-object p0, p0, Ltct;->b:Ltka;

    .line 4
    .line 5
    iget-object p1, p1, Ltaq;->l:Lkyi;

    .line 6
    .line 7
    invoke-virtual {p0, p1}, Ltka;->a(Lkyi;)Z

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    if-nez p0, :cond_0

    .line 12
    .line 13
    const/4 p0, 0x1

    .line 14
    goto :goto_0

    .line 15
    :cond_0
    const/4 p0, 0x0

    .line 16
    :goto_0
    return p0
.end method

.method public final b(Ltbx;Lkxr;)I
    .locals 7

    .line 1
    invoke-virtual {p2}, Lkxr;->ordinal()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x3

    .line 6
    const/4 v2, 0x2

    .line 7
    const/4 v3, 0x1

    .line 8
    const/4 v4, 0x0

    .line 9
    const/4 v5, 0x6

    .line 10
    if-eq v0, v5, :cond_8

    .line 11
    .line 12
    const/4 v6, 0x7

    .line 13
    if-eq v0, v6, :cond_5

    .line 14
    .line 15
    invoke-virtual {p2}, Lkxr;->ordinal()I

    .line 16
    .line 17
    .line 18
    move-result p2

    .line 19
    packed-switch p2, :pswitch_data_0

    .line 20
    .line 21
    .line 22
    new-instance p0, Ljava/lang/RuntimeException;

    .line 23
    .line 24
    const/4 p1, 0x0

    .line 25
    invoke-direct {p0, p1, p1}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 26
    .line 27
    .line 28
    throw p0

    .line 29
    :pswitch_0
    sget-object p0, Lsnk;->j:Lomh;

    .line 30
    .line 31
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    check-cast p0, Ljava/lang/Boolean;

    .line 36
    .line 37
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 38
    .line 39
    .line 40
    move-result p0

    .line 41
    if-eqz p0, :cond_4

    .line 42
    .line 43
    iget-object p0, p1, Ltbx;->c:Ltaq;

    .line 44
    .line 45
    iget-object p0, p0, Ltaq;->l:Lkyi;

    .line 46
    .line 47
    iget p0, p0, Lkyi;->l:I

    .line 48
    .line 49
    invoke-static {p0}, La;->ba(I)I

    .line 50
    .line 51
    .line 52
    move-result p0

    .line 53
    if-eqz p0, :cond_4

    .line 54
    .line 55
    const/16 p1, 0x8

    .line 56
    .line 57
    if-ne p0, p1, :cond_4

    .line 58
    .line 59
    goto/16 :goto_0

    .line 60
    .line 61
    :pswitch_1
    sget-object p0, Lsnk;->j:Lomh;

    .line 62
    .line 63
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 64
    .line 65
    .line 66
    move-result-object p0

    .line 67
    check-cast p0, Ljava/lang/Boolean;

    .line 68
    .line 69
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 70
    .line 71
    .line 72
    move-result p0

    .line 73
    if-eqz p0, :cond_4

    .line 74
    .line 75
    iget-object p0, p1, Ltbx;->c:Ltaq;

    .line 76
    .line 77
    iget-object p0, p0, Ltaq;->l:Lkyi;

    .line 78
    .line 79
    iget p0, p0, Lkyi;->l:I

    .line 80
    .line 81
    invoke-static {p0}, La;->ba(I)I

    .line 82
    .line 83
    .line 84
    move-result p0

    .line 85
    if-eqz p0, :cond_4

    .line 86
    .line 87
    if-ne p0, v6, :cond_4

    .line 88
    .line 89
    goto/16 :goto_0

    .line 90
    .line 91
    :pswitch_2
    sget-object p0, Lsnk;->j:Lomh;

    .line 92
    .line 93
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 94
    .line 95
    .line 96
    move-result-object p0

    .line 97
    check-cast p0, Ljava/lang/Boolean;

    .line 98
    .line 99
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 100
    .line 101
    .line 102
    move-result p0

    .line 103
    if-eqz p0, :cond_4

    .line 104
    .line 105
    iget-object p0, p1, Ltbx;->c:Ltaq;

    .line 106
    .line 107
    iget-object p0, p0, Ltaq;->l:Lkyi;

    .line 108
    .line 109
    iget p0, p0, Lkyi;->l:I

    .line 110
    .line 111
    invoke-static {p0}, La;->ba(I)I

    .line 112
    .line 113
    .line 114
    move-result p0

    .line 115
    if-eqz p0, :cond_4

    .line 116
    .line 117
    if-ne p0, v5, :cond_4

    .line 118
    .line 119
    goto/16 :goto_0

    .line 120
    .line 121
    :pswitch_3
    sget-object p0, Lsnk;->j:Lomh;

    .line 122
    .line 123
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 124
    .line 125
    .line 126
    move-result-object p0

    .line 127
    check-cast p0, Ljava/lang/Boolean;

    .line 128
    .line 129
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 130
    .line 131
    .line 132
    move-result p0

    .line 133
    if-eqz p0, :cond_4

    .line 134
    .line 135
    iget-object p0, p1, Ltbx;->c:Ltaq;

    .line 136
    .line 137
    iget-object p0, p0, Ltaq;->l:Lkyi;

    .line 138
    .line 139
    iget p0, p0, Lkyi;->l:I

    .line 140
    .line 141
    invoke-static {p0}, La;->ba(I)I

    .line 142
    .line 143
    .line 144
    move-result p0

    .line 145
    if-eqz p0, :cond_4

    .line 146
    .line 147
    const/4 p1, 0x5

    .line 148
    if-ne p0, p1, :cond_4

    .line 149
    .line 150
    goto/16 :goto_0

    .line 151
    .line 152
    :pswitch_4
    sget-object p0, Lsnk;->j:Lomh;

    .line 153
    .line 154
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 155
    .line 156
    .line 157
    move-result-object p0

    .line 158
    check-cast p0, Ljava/lang/Boolean;

    .line 159
    .line 160
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 161
    .line 162
    .line 163
    move-result p0

    .line 164
    if-eqz p0, :cond_4

    .line 165
    .line 166
    iget-object p0, p1, Ltbx;->c:Ltaq;

    .line 167
    .line 168
    iget-object p0, p0, Ltaq;->l:Lkyi;

    .line 169
    .line 170
    iget p0, p0, Lkyi;->l:I

    .line 171
    .line 172
    invoke-static {p0}, La;->ba(I)I

    .line 173
    .line 174
    .line 175
    move-result p0

    .line 176
    if-eqz p0, :cond_4

    .line 177
    .line 178
    const/4 p1, 0x4

    .line 179
    if-ne p0, p1, :cond_4

    .line 180
    .line 181
    goto/16 :goto_0

    .line 182
    .line 183
    :pswitch_5
    sget-object p0, Lsnk;->j:Lomh;

    .line 184
    .line 185
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 186
    .line 187
    .line 188
    move-result-object p0

    .line 189
    check-cast p0, Ljava/lang/Boolean;

    .line 190
    .line 191
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 192
    .line 193
    .line 194
    move-result p0

    .line 195
    if-eqz p0, :cond_4

    .line 196
    .line 197
    iget-object p0, p1, Ltbx;->c:Ltaq;

    .line 198
    .line 199
    iget-object p0, p0, Ltaq;->l:Lkyi;

    .line 200
    .line 201
    iget p0, p0, Lkyi;->l:I

    .line 202
    .line 203
    invoke-static {p0}, La;->ba(I)I

    .line 204
    .line 205
    .line 206
    move-result p0

    .line 207
    if-eqz p0, :cond_4

    .line 208
    .line 209
    if-ne p0, v1, :cond_4

    .line 210
    .line 211
    goto/16 :goto_0

    .line 212
    .line 213
    :pswitch_6
    iget-object p0, p1, Ltbx;->c:Ltaq;

    .line 214
    .line 215
    iget-object p0, p0, Ltaq;->l:Lkyi;

    .line 216
    .line 217
    iget p0, p0, Lkyi;->k:I

    .line 218
    .line 219
    invoke-static {p0}, La;->aI(I)I

    .line 220
    .line 221
    .line 222
    move-result p0

    .line 223
    if-eqz p0, :cond_3

    .line 224
    .line 225
    if-ne p0, v2, :cond_3

    .line 226
    .line 227
    goto/16 :goto_1

    .line 228
    .line 229
    :pswitch_7
    iget-object p0, p1, Ltbx;->c:Ltaq;

    .line 230
    .line 231
    iget-object p0, p0, Ltaq;->l:Lkyi;

    .line 232
    .line 233
    iget-boolean p1, p0, Lkyi;->j:Z

    .line 234
    .line 235
    if-eqz p1, :cond_4

    .line 236
    .line 237
    iget p0, p0, Lkyi;->b:I

    .line 238
    .line 239
    invoke-static {p0}, Lkyh;->b(I)Lkyh;

    .line 240
    .line 241
    .line 242
    move-result-object p0

    .line 243
    if-nez p0, :cond_0

    .line 244
    .line 245
    sget-object p0, Lkyh;->j:Lkyh;

    .line 246
    .line 247
    :cond_0
    sget-object p1, Lkyh;->i:Lkyh;

    .line 248
    .line 249
    if-ne p0, p1, :cond_4

    .line 250
    .line 251
    goto/16 :goto_0

    .line 252
    .line 253
    :pswitch_8
    sget-object p0, Lsnk;->j:Lomh;

    .line 254
    .line 255
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 256
    .line 257
    .line 258
    move-result-object p0

    .line 259
    check-cast p0, Ljava/lang/Boolean;

    .line 260
    .line 261
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 262
    .line 263
    .line 264
    move-result p0

    .line 265
    if-eqz p0, :cond_4

    .line 266
    .line 267
    iget-object p0, p1, Ltbx;->c:Ltaq;

    .line 268
    .line 269
    iget-object p0, p0, Ltaq;->l:Lkyi;

    .line 270
    .line 271
    iget-boolean v4, p0, Lkyi;->i:Z

    .line 272
    .line 273
    goto/16 :goto_1

    .line 274
    .line 275
    :pswitch_9
    iget-object p2, p1, Ltbx;->c:Ltaq;

    .line 276
    .line 277
    iget-object p2, p2, Ltaq;->l:Lkyi;

    .line 278
    .line 279
    iget-object v0, p0, Ltct;->b:Ltka;

    .line 280
    .line 281
    invoke-virtual {v0}, Ltka;->d()Z

    .line 282
    .line 283
    .line 284
    move-result v0

    .line 285
    if-eqz v0, :cond_4

    .line 286
    .line 287
    iget-boolean v0, p2, Lkyi;->n:Z

    .line 288
    .line 289
    if-nez v0, :cond_4

    .line 290
    .line 291
    iget v0, p2, Lkyi;->b:I

    .line 292
    .line 293
    invoke-static {v0}, Lkyh;->b(I)Lkyh;

    .line 294
    .line 295
    .line 296
    move-result-object v0

    .line 297
    if-nez v0, :cond_1

    .line 298
    .line 299
    sget-object v0, Lkyh;->j:Lkyh;

    .line 300
    .line 301
    :cond_1
    sget-object v1, Lkyh;->f:Lkyh;

    .line 302
    .line 303
    if-eq v0, v1, :cond_4

    .line 304
    .line 305
    invoke-direct {p0, p1}, Ltct;->c(Ltbx;)Z

    .line 306
    .line 307
    .line 308
    move-result p0

    .line 309
    if-eqz p0, :cond_4

    .line 310
    .line 311
    iget-boolean p0, p2, Lkyi;->f:Z

    .line 312
    .line 313
    if-eqz p0, :cond_4

    .line 314
    .line 315
    goto :goto_0

    .line 316
    :pswitch_a
    iget-object p2, p1, Ltbx;->c:Ltaq;

    .line 317
    .line 318
    iget-object p2, p2, Ltaq;->l:Lkyi;

    .line 319
    .line 320
    iget-object p0, p0, Ltct;->b:Ltka;

    .line 321
    .line 322
    invoke-virtual {p0}, Ltka;->d()Z

    .line 323
    .line 324
    .line 325
    move-result v0

    .line 326
    if-eqz v0, :cond_4

    .line 327
    .line 328
    invoke-virtual {p0, p2}, Ltka;->e(Lkyi;)Z

    .line 329
    .line 330
    .line 331
    move-result p0

    .line 332
    if-nez p0, :cond_3

    .line 333
    .line 334
    iget-object p0, p1, Ltbx;->b:Ltbw;

    .line 335
    .line 336
    iget-boolean p0, p0, Ltbw;->a:Z

    .line 337
    .line 338
    if-eqz p0, :cond_4

    .line 339
    .line 340
    iget-boolean p0, p2, Lkyi;->d:Z

    .line 341
    .line 342
    if-eqz p0, :cond_4

    .line 343
    .line 344
    iget-boolean p0, p2, Lkyi;->i:Z

    .line 345
    .line 346
    if-nez p0, :cond_4

    .line 347
    .line 348
    iget p0, p2, Lkyi;->b:I

    .line 349
    .line 350
    invoke-static {p0}, Lkyh;->b(I)Lkyh;

    .line 351
    .line 352
    .line 353
    move-result-object p0

    .line 354
    if-nez p0, :cond_2

    .line 355
    .line 356
    sget-object p0, Lkyh;->j:Lkyh;

    .line 357
    .line 358
    :cond_2
    sget-object p1, Lkyh;->b:Lkyh;

    .line 359
    .line 360
    if-ne p0, p1, :cond_4

    .line 361
    .line 362
    goto :goto_0

    .line 363
    :pswitch_b
    invoke-direct {p0, p1}, Ltct;->c(Ltbx;)Z

    .line 364
    .line 365
    .line 366
    move-result p0

    .line 367
    if-nez p0, :cond_3

    .line 368
    .line 369
    iget-object p0, p1, Ltbx;->b:Ltbw;

    .line 370
    .line 371
    iget-boolean v4, p0, Ltbw;->b:Z

    .line 372
    .line 373
    goto :goto_1

    .line 374
    :pswitch_c
    iget-object p0, p1, Ltbx;->b:Ltbw;

    .line 375
    .line 376
    iget-boolean p1, p0, Ltbw;->d:Z

    .line 377
    .line 378
    if-eqz p1, :cond_4

    .line 379
    .line 380
    iget-boolean p1, p0, Ltbw;->a:Z

    .line 381
    .line 382
    if-eqz p1, :cond_4

    .line 383
    .line 384
    iget-boolean p0, p0, Ltbw;->e:Z

    .line 385
    .line 386
    if-nez p0, :cond_4

    .line 387
    .line 388
    goto :goto_0

    .line 389
    :pswitch_d
    iget-object p0, p1, Ltbx;->b:Ltbw;

    .line 390
    .line 391
    iget-boolean p1, p0, Ltbw;->c:Z

    .line 392
    .line 393
    if-eqz p1, :cond_4

    .line 394
    .line 395
    iget-boolean p1, p0, Ltbw;->a:Z

    .line 396
    .line 397
    if-eqz p1, :cond_4

    .line 398
    .line 399
    iget-boolean p0, p0, Ltbw;->e:Z

    .line 400
    .line 401
    if-nez p0, :cond_4

    .line 402
    .line 403
    :cond_3
    :goto_0
    move v4, v3

    .line 404
    goto :goto_1

    .line 405
    :pswitch_e
    iget-object p0, p1, Ltbx;->b:Ltbw;

    .line 406
    .line 407
    iget-boolean v4, p0, Ltbw;->a:Z

    .line 408
    .line 409
    :cond_4
    :goto_1
    if-eqz v4, :cond_b

    .line 410
    .line 411
    goto :goto_3

    .line 412
    :cond_5
    iget-object p0, p1, Ltbx;->c:Ltaq;

    .line 413
    .line 414
    iget-object p0, p0, Ltaq;->l:Lkyi;

    .line 415
    .line 416
    iget p2, p0, Lkyi;->h:I

    .line 417
    .line 418
    if-le p2, v3, :cond_6

    .line 419
    .line 420
    iget p0, p0, Lkyi;->m:I

    .line 421
    .line 422
    if-lez p0, :cond_6

    .line 423
    .line 424
    move v4, v3

    .line 425
    :cond_6
    invoke-static {p1}, Ltct;->d(Ltbx;)Z

    .line 426
    .line 427
    .line 428
    move-result p0

    .line 429
    if-eqz p0, :cond_7

    .line 430
    .line 431
    if-eq v3, v4, :cond_c

    .line 432
    .line 433
    goto :goto_4

    .line 434
    :cond_7
    iget-object p0, p1, Ltbx;->b:Ltbw;

    .line 435
    .line 436
    iget-boolean p0, p0, Ltbw;->a:Z

    .line 437
    .line 438
    if-eq v3, p0, :cond_c

    .line 439
    .line 440
    goto :goto_2

    .line 441
    :cond_8
    iget-object p0, p1, Ltbx;->c:Ltaq;

    .line 442
    .line 443
    iget-object p0, p0, Ltaq;->l:Lkyi;

    .line 444
    .line 445
    iget p2, p0, Lkyi;->h:I

    .line 446
    .line 447
    if-le p2, v3, :cond_9

    .line 448
    .line 449
    iget p0, p0, Lkyi;->m:I

    .line 450
    .line 451
    add-int/lit8 p2, p2, -0x1

    .line 452
    .line 453
    if-ge p0, p2, :cond_9

    .line 454
    .line 455
    move v4, v3

    .line 456
    :cond_9
    invoke-static {p1}, Ltct;->d(Ltbx;)Z

    .line 457
    .line 458
    .line 459
    move-result p0

    .line 460
    if-eqz p0, :cond_a

    .line 461
    .line 462
    if-eq v3, v4, :cond_c

    .line 463
    .line 464
    goto :goto_4

    .line 465
    :cond_a
    iget-object p0, p1, Ltbx;->b:Ltbw;

    .line 466
    .line 467
    iget-boolean p0, p0, Ltbw;->a:Z

    .line 468
    .line 469
    if-eq v3, p0, :cond_c

    .line 470
    .line 471
    :cond_b
    :goto_2
    :pswitch_f
    move v1, v3

    .line 472
    goto :goto_4

    .line 473
    :cond_c
    :goto_3
    :pswitch_10
    move v1, v2

    .line 474
    :goto_4
    return v1

    .line 475
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_f
        :pswitch_10
        :pswitch_e
        :pswitch_d
        :pswitch_c
        :pswitch_b
        :pswitch_f
        :pswitch_f
        :pswitch_f
        :pswitch_f
        :pswitch_f
        :pswitch_f
        :pswitch_f
        :pswitch_f
        :pswitch_10
        :pswitch_10
        :pswitch_10
        :pswitch_f
        :pswitch_f
        :pswitch_f
        :pswitch_f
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
        :pswitch_f
        :pswitch_f
        :pswitch_f
    .end packed-switch
.end method
