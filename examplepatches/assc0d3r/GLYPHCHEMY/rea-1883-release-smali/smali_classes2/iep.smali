.class public final Liep;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/concurrent/Callable;


# instance fields
.field private final synthetic $cid:I

.field final synthetic a:Ljava/lang/Object;

.field final synthetic b:Ljava/lang/Object;

.field final synthetic c:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lieh;[BLjava/lang/String;I)V
    .locals 0

    .line 1
    iput p4, p0, Liep;->$cid:I

    .line 2
    .line 3
    iput-object p2, p0, Liep;->a:Ljava/lang/Object;

    .line 4
    .line 5
    iput-object p3, p0, Liep;->b:Ljava/lang/Object;

    .line 6
    .line 7
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    iput-object p1, p0, Liep;->c:Ljava/lang/Object;

    .line 11
    .line 12
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 13
    .line 14
    .line 15
    return-void
.end method

.method public constructor <init>(Lieq;[BLjava/lang/String;I)V
    .locals 0

    .line 16
    iput p4, p0, Liep;->$cid:I

    iput-object p2, p0, Liep;->a:Ljava/lang/Object;

    iput-object p3, p0, Liep;->b:Ljava/lang/Object;

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Liep;->c:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Liwa;Lskw;Lyxf;I)V
    .locals 0

    .line 17
    iput p4, p0, Liep;->$cid:I

    iput-object p2, p0, Liep;->b:Ljava/lang/Object;

    iput-object p3, p0, Liep;->a:Ljava/lang/Object;

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Liep;->c:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Liwf;Lskw;Lovu;I)V
    .locals 0

    .line 18
    iput p4, p0, Liep;->$cid:I

    iput-object p2, p0, Liep;->a:Ljava/lang/Object;

    iput-object p3, p0, Liep;->b:Ljava/lang/Object;

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Liep;->c:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public final synthetic call()Ljava/lang/Object;
    .locals 15

    .line 1
    iget v1, p0, Liep;->$cid:I

    .line 2
    .line 3
    if-eqz v1, :cond_e

    .line 4
    .line 5
    const/4 v2, 0x1

    .line 6
    if-eq v1, v2, :cond_d

    .line 7
    .line 8
    iget-object v3, p0, Liep;->c:Ljava/lang/Object;

    .line 9
    .line 10
    const-string v4, "Missing required properties:"

    .line 11
    .line 12
    const-string v5, " language"

    .line 13
    .line 14
    const-string v6, " context"

    .line 15
    .line 16
    const/4 v7, 0x3

    .line 17
    const-string v8, "Null context"

    .line 18
    .line 19
    const/4 v9, 0x0

    .line 20
    const/4 v10, 0x0

    .line 21
    const/4 v11, 0x2

    .line 22
    const-string v12, "Unsupported language: "

    .line 23
    .line 24
    if-eq v1, v11, :cond_6

    .line 25
    .line 26
    check-cast v3, Liwf;

    .line 27
    .line 28
    iget-object v1, v3, Liwf;->c:Livu;

    .line 29
    .line 30
    iget-object v3, p0, Liep;->a:Ljava/lang/Object;

    .line 31
    .line 32
    iget-object v0, p0, Liep;->b:Ljava/lang/Object;

    .line 33
    .line 34
    :try_start_0
    iget-object v13, v1, Livu;->c:Landroid/content/Context;

    .line 35
    .line 36
    new-instance v14, Lzye;

    .line 37
    .line 38
    invoke-direct {v14}, Ljava/lang/Object;-><init>()V

    .line 39
    .line 40
    .line 41
    invoke-virtual {v14, v2}, Lzye;->b(I)V

    .line 42
    .line 43
    .line 44
    invoke-virtual {v14, v10}, Lzye;->a(I)V

    .line 45
    .line 46
    .line 47
    if-eqz v13, :cond_5

    .line 48
    .line 49
    iput-object v13, v14, Lzye;->e:Ljava/lang/Object;

    .line 50
    .line 51
    sget-object v8, Livu;->b:Lwze;

    .line 52
    .line 53
    invoke-virtual {v8, v0}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 54
    .line 55
    .line 56
    move-result-object v8

    .line 57
    check-cast v8, Ljava/lang/Integer;

    .line 58
    .line 59
    if-eqz v8, :cond_4

    .line 60
    .line 61
    invoke-virtual {v8}, Ljava/lang/Integer;->intValue()I

    .line 62
    .line 63
    .line 64
    move-result v0

    .line 65
    invoke-virtual {v14, v0}, Lzye;->b(I)V

    .line 66
    .line 67
    .line 68
    check-cast v3, Lskw;

    .line 69
    .line 70
    invoke-static {v3}, Livu;->a(Lskw;)I

    .line 71
    .line 72
    .line 73
    move-result v0

    .line 74
    invoke-virtual {v14, v0}, Lzye;->a(I)V

    .line 75
    .line 76
    .line 77
    sget-object v0, Livs;->d:Lomh;

    .line 78
    .line 79
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 80
    .line 81
    .line 82
    move-result-object v0

    .line 83
    check-cast v0, Ljava/lang/Long;

    .line 84
    .line 85
    invoke-virtual {v0}, Ljava/lang/Long;->intValue()I

    .line 86
    .line 87
    .line 88
    move-result v0

    .line 89
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 90
    .line 91
    .line 92
    move-result-object v0

    .line 93
    iput-object v0, v14, Lzye;->d:Ljava/lang/Object;

    .line 94
    .line 95
    iget-byte v0, v14, Lzye;->c:B

    .line 96
    .line 97
    if-ne v0, v7, :cond_0

    .line 98
    .line 99
    iget-object v0, v14, Lzye;->e:Ljava/lang/Object;

    .line 100
    .line 101
    if-eqz v0, :cond_0

    .line 102
    .line 103
    new-instance v2, Lzyf;

    .line 104
    .line 105
    iget-object v3, v14, Lzye;->d:Ljava/lang/Object;

    .line 106
    .line 107
    iget v4, v14, Lzye;->a:I

    .line 108
    .line 109
    iget v5, v14, Lzye;->b:I

    .line 110
    .line 111
    check-cast v3, Ljava/lang/Integer;

    .line 112
    .line 113
    check-cast v0, Landroid/content/Context;

    .line 114
    .line 115
    invoke-direct {v2, v3, v0, v4, v5}, Lzyf;-><init>(Ljava/lang/Integer;Landroid/content/Context;II)V

    .line 116
    .line 117
    .line 118
    sget v0, Lzyd;->a:I

    .line 119
    .line 120
    iget v0, v2, Lzyf;->b:I

    .line 121
    .line 122
    packed-switch v0, :pswitch_data_0

    .line 123
    .line 124
    .line 125
    new-instance v2, Ljava/lang/IllegalArgumentException;

    .line 126
    .line 127
    goto :goto_1

    .line 128
    :pswitch_0
    const/16 v0, 0x27f

    .line 129
    .line 130
    goto :goto_0

    .line 131
    :pswitch_1
    const/16 v0, 0x271

    .line 132
    .line 133
    goto :goto_0

    .line 134
    :pswitch_2
    const/16 v0, 0x265

    .line 135
    .line 136
    goto :goto_0

    .line 137
    :pswitch_3
    const/16 v0, 0x264

    .line 138
    .line 139
    goto :goto_0

    .line 140
    :pswitch_4
    const/16 v0, 0x263

    .line 141
    .line 142
    goto :goto_0

    .line 143
    :pswitch_5
    const/16 v0, 0x262

    .line 144
    .line 145
    goto :goto_0

    .line 146
    :pswitch_6
    const/16 v0, 0x261

    .line 147
    .line 148
    goto :goto_0

    .line 149
    :pswitch_7
    const/16 v0, 0x260

    .line 150
    .line 151
    goto :goto_0

    .line 152
    :pswitch_8
    const/16 v0, 0x25f

    .line 153
    .line 154
    :goto_0
    new-instance v3, Lzyd;

    .line 155
    .line 156
    new-instance v4, Lzyk;

    .line 157
    .line 158
    invoke-direct {v4, v2, v10}, Lzyk;-><init>(Lzyf;I)V

    .line 159
    .line 160
    .line 161
    invoke-direct {v3, v2, v0, v4}, Lzyd;-><init>(Lzyf;ILzyk;)V

    .line 162
    .line 163
    .line 164
    move-object v9, v3

    .line 165
    goto :goto_2

    .line 166
    :goto_1
    new-instance v3, Ljava/lang/StringBuilder;

    .line 167
    .line 168
    invoke-direct {v3, v12}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 169
    .line 170
    .line 171
    invoke-virtual {v3, v0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 172
    .line 173
    .line 174
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 175
    .line 176
    .line 177
    move-result-object v0

    .line 178
    invoke-direct {v2, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 179
    .line 180
    .line 181
    throw v2

    .line 182
    :cond_0
    new-instance v0, Ljava/lang/StringBuilder;

    .line 183
    .line 184
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 185
    .line 186
    .line 187
    iget-object v3, v14, Lzye;->e:Ljava/lang/Object;

    .line 188
    .line 189
    if-nez v3, :cond_1

    .line 190
    .line 191
    invoke-virtual {v0, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 192
    .line 193
    .line 194
    :cond_1
    iget-byte v3, v14, Lzye;->c:B

    .line 195
    .line 196
    and-int/2addr v3, v2

    .line 197
    if-nez v3, :cond_2

    .line 198
    .line 199
    const-string v2, " outputType"

    .line 200
    .line 201
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 202
    .line 203
    .line 204
    :cond_2
    iget-byte v2, v14, Lzye;->c:B

    .line 205
    .line 206
    and-int/2addr v2, v11

    .line 207
    if-nez v2, :cond_3

    .line 208
    .line 209
    invoke-virtual {v0, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 210
    .line 211
    .line 212
    :cond_3
    new-instance v2, Ljava/lang/IllegalStateException;

    .line 213
    .line 214
    invoke-virtual {v0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 215
    .line 216
    .line 217
    move-result-object v0

    .line 218
    invoke-virtual {v4, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 219
    .line 220
    .line 221
    move-result-object v0

    .line 222
    invoke-direct {v2, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 223
    .line 224
    .line 225
    throw v2

    .line 226
    :cond_4
    new-instance v2, Ljava/lang/IllegalArgumentException;

    .line 227
    .line 228
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 229
    .line 230
    .line 231
    move-result-object v0

    .line 232
    const-string v3, "Sap does not support: "

    .line 233
    .line 234
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 235
    .line 236
    .line 237
    move-result-object v0

    .line 238
    invoke-virtual {v3, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 239
    .line 240
    .line 241
    move-result-object v0

    .line 242
    invoke-direct {v2, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 243
    .line 244
    .line 245
    throw v2

    .line 246
    :cond_5
    new-instance v0, Ljava/lang/NullPointerException;

    .line 247
    .line 248
    invoke-direct {v0, v8}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 249
    .line 250
    .line 251
    throw v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 252
    :catchall_0
    move-exception v0

    .line 253
    move-object v8, v0

    .line 254
    sget-object v0, Livu;->a:Lxhg;

    .line 255
    .line 256
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 257
    .line 258
    .line 259
    move-result-object v2

    .line 260
    const/16 v6, 0x98

    .line 261
    .line 262
    const-string v7, "SapiClientFactory.java"

    .line 263
    .line 264
    const-string v3, "Failed to create SAPI rewriter."

    .line 265
    .line 266
    const-string v4, "com/google/android/apps/inputmethod/libs/ondevicegenai/SapiClientFactory"

    .line 267
    .line 268
    const-string v5, "createRewriter"

    .line 269
    .line 270
    invoke-static/range {v2 .. v8}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 271
    .line 272
    .line 273
    iget-object v0, v1, Livu;->c:Landroid/content/Context;

    .line 274
    .line 275
    invoke-static {v8, v0}, Livd;->e(Ljava/lang/Throwable;Landroid/content/Context;)V

    .line 276
    .line 277
    .line 278
    :goto_2
    if-eqz v9, :cond_f

    .line 279
    .line 280
    sget-object v0, Liwf;->b:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 281
    .line 282
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicInteger;->incrementAndGet()I

    .line 283
    .line 284
    .line 285
    sget-object v1, Liwf;->a:Locc;

    .line 286
    .line 287
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicInteger;->get()I

    .line 288
    .line 289
    .line 290
    move-result v0

    .line 291
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 292
    .line 293
    .line 294
    move-result-object v0

    .line 295
    const-string v2, "Create rewriter, total: %d"

    .line 296
    .line 297
    invoke-virtual {v1, v2, v0}, Locc;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 298
    .line 299
    .line 300
    return-object v9

    .line 301
    :cond_6
    check-cast v3, Liwa;

    .line 302
    .line 303
    iget-object v1, v3, Liwa;->c:Livu;

    .line 304
    .line 305
    iget-object v3, p0, Liep;->b:Ljava/lang/Object;

    .line 306
    .line 307
    iget-object v0, p0, Liep;->a:Ljava/lang/Object;

    .line 308
    .line 309
    :try_start_1
    iget-object v13, v1, Livu;->c:Landroid/content/Context;

    .line 310
    .line 311
    new-instance v14, Lzye;

    .line 312
    .line 313
    invoke-direct {v14}, Ljava/lang/Object;-><init>()V

    .line 314
    .line 315
    .line 316
    invoke-virtual {v14, v2}, Lzye;->c(I)V

    .line 317
    .line 318
    .line 319
    invoke-virtual {v14, v10}, Lzye;->d(I)V

    .line 320
    .line 321
    .line 322
    if-eqz v13, :cond_c

    .line 323
    .line 324
    iput-object v13, v14, Lzye;->e:Ljava/lang/Object;

    .line 325
    .line 326
    check-cast v3, Lskw;

    .line 327
    .line 328
    invoke-static {v3}, Livu;->a(Lskw;)I

    .line 329
    .line 330
    .line 331
    move-result v3

    .line 332
    invoke-virtual {v14, v3}, Lzye;->d(I)V

    .line 333
    .line 334
    .line 335
    sget-object v3, Livs;->c:Lomh;

    .line 336
    .line 337
    invoke-interface {v3}, Lomh;->g()Ljava/lang/Object;

    .line 338
    .line 339
    .line 340
    move-result-object v3

    .line 341
    check-cast v3, Ljava/lang/Long;

    .line 342
    .line 343
    invoke-virtual {v3}, Ljava/lang/Long;->intValue()I

    .line 344
    .line 345
    .line 346
    move-result v3

    .line 347
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 348
    .line 349
    .line 350
    move-result-object v3

    .line 351
    iput-object v3, v14, Lzye;->d:Ljava/lang/Object;

    .line 352
    .line 353
    check-cast v0, Lyxf;

    .line 354
    .line 355
    invoke-virtual {v0}, Lyxf;->ordinal()I

    .line 356
    .line 357
    .line 358
    move-result v0

    .line 359
    if-eq v0, v11, :cond_7

    .line 360
    .line 361
    move v0, v2

    .line 362
    goto :goto_3

    .line 363
    :cond_7
    move v0, v11

    .line 364
    :goto_3
    invoke-virtual {v14, v0}, Lzye;->c(I)V

    .line 365
    .line 366
    .line 367
    iget-byte v0, v14, Lzye;->c:B

    .line 368
    .line 369
    if-ne v0, v7, :cond_8

    .line 370
    .line 371
    iget-object v0, v14, Lzye;->e:Ljava/lang/Object;

    .line 372
    .line 373
    if-eqz v0, :cond_8

    .line 374
    .line 375
    new-instance v3, Lzxy;

    .line 376
    .line 377
    iget-object v4, v14, Lzye;->d:Ljava/lang/Object;

    .line 378
    .line 379
    iget v5, v14, Lzye;->b:I

    .line 380
    .line 381
    iget v6, v14, Lzye;->a:I

    .line 382
    .line 383
    check-cast v4, Ljava/lang/Integer;

    .line 384
    .line 385
    check-cast v0, Landroid/content/Context;

    .line 386
    .line 387
    invoke-direct {v3, v4, v0, v5, v6}, Lzxy;-><init>(Ljava/lang/Integer;Landroid/content/Context;II)V

    .line 388
    .line 389
    .line 390
    sget v0, Lzxx;->a:I

    .line 391
    .line 392
    iget v0, v3, Lzxy;->b:I

    .line 393
    .line 394
    packed-switch v0, :pswitch_data_1

    .line 395
    .line 396
    .line 397
    new-instance v2, Ljava/lang/IllegalArgumentException;

    .line 398
    .line 399
    goto :goto_5

    .line 400
    :pswitch_9
    const/16 v0, 0x280

    .line 401
    .line 402
    goto :goto_4

    .line 403
    :pswitch_a
    const/16 v0, 0x272

    .line 404
    .line 405
    goto :goto_4

    .line 406
    :pswitch_b
    const/16 v0, 0x26c

    .line 407
    .line 408
    goto :goto_4

    .line 409
    :pswitch_c
    const/16 v0, 0x26b

    .line 410
    .line 411
    goto :goto_4

    .line 412
    :pswitch_d
    const/16 v0, 0x26a

    .line 413
    .line 414
    goto :goto_4

    .line 415
    :pswitch_e
    const/16 v0, 0x269

    .line 416
    .line 417
    goto :goto_4

    .line 418
    :pswitch_f
    const/16 v0, 0x268

    .line 419
    .line 420
    goto :goto_4

    .line 421
    :pswitch_10
    const/16 v0, 0x267

    .line 422
    .line 423
    goto :goto_4

    .line 424
    :pswitch_11
    const/16 v0, 0x266

    .line 425
    .line 426
    :goto_4
    new-instance v4, Lzxx;

    .line 427
    .line 428
    new-instance v5, Lzyk;

    .line 429
    .line 430
    invoke-direct {v5, v3, v2}, Lzyk;-><init>(Lzxy;I)V

    .line 431
    .line 432
    .line 433
    invoke-direct {v4, v3, v0, v5}, Lzxx;-><init>(Lzxy;ILzyk;)V

    .line 434
    .line 435
    .line 436
    move-object v9, v4

    .line 437
    goto :goto_6

    .line 438
    :goto_5
    new-instance v3, Ljava/lang/StringBuilder;

    .line 439
    .line 440
    invoke-direct {v3, v12}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 441
    .line 442
    .line 443
    invoke-virtual {v3, v0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 444
    .line 445
    .line 446
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 447
    .line 448
    .line 449
    move-result-object v0

    .line 450
    invoke-direct {v2, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 451
    .line 452
    .line 453
    throw v2

    .line 454
    :cond_8
    new-instance v0, Ljava/lang/StringBuilder;

    .line 455
    .line 456
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 457
    .line 458
    .line 459
    iget-object v3, v14, Lzye;->e:Ljava/lang/Object;

    .line 460
    .line 461
    if-nez v3, :cond_9

    .line 462
    .line 463
    invoke-virtual {v0, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 464
    .line 465
    .line 466
    :cond_9
    iget-byte v3, v14, Lzye;->c:B

    .line 467
    .line 468
    and-int/2addr v3, v2

    .line 469
    if-nez v3, :cond_a

    .line 470
    .line 471
    const-string v2, " inputType"

    .line 472
    .line 473
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 474
    .line 475
    .line 476
    :cond_a
    iget-byte v2, v14, Lzye;->c:B

    .line 477
    .line 478
    and-int/2addr v2, v11

    .line 479
    if-nez v2, :cond_b

    .line 480
    .line 481
    invoke-virtual {v0, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 482
    .line 483
    .line 484
    :cond_b
    new-instance v2, Ljava/lang/IllegalStateException;

    .line 485
    .line 486
    invoke-virtual {v0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 487
    .line 488
    .line 489
    move-result-object v0

    .line 490
    invoke-virtual {v4, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 491
    .line 492
    .line 493
    move-result-object v0

    .line 494
    invoke-direct {v2, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 495
    .line 496
    .line 497
    throw v2

    .line 498
    :cond_c
    new-instance v0, Ljava/lang/NullPointerException;

    .line 499
    .line 500
    invoke-direct {v0, v8}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 501
    .line 502
    .line 503
    throw v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 504
    :catchall_1
    move-exception v0

    .line 505
    move-object v8, v0

    .line 506
    sget-object v0, Livu;->a:Lxhg;

    .line 507
    .line 508
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 509
    .line 510
    .line 511
    move-result-object v2

    .line 512
    const/16 v6, 0xae

    .line 513
    .line 514
    const-string v7, "SapiClientFactory.java"

    .line 515
    .line 516
    const-string v3, "Failed to create SAPI proofreader."

    .line 517
    .line 518
    const-string v4, "com/google/android/apps/inputmethod/libs/ondevicegenai/SapiClientFactory"

    .line 519
    .line 520
    const-string v5, "createProofreader"

    .line 521
    .line 522
    invoke-static/range {v2 .. v8}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 523
    .line 524
    .line 525
    iget-object v0, v1, Livu;->c:Landroid/content/Context;

    .line 526
    .line 527
    invoke-static {v8, v0}, Livd;->e(Ljava/lang/Throwable;Landroid/content/Context;)V

    .line 528
    .line 529
    .line 530
    :goto_6
    if-eqz v9, :cond_f

    .line 531
    .line 532
    sget-object v0, Liwa;->b:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 533
    .line 534
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicInteger;->incrementAndGet()I

    .line 535
    .line 536
    .line 537
    sget-object v1, Liwa;->a:Locc;

    .line 538
    .line 539
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicInteger;->get()I

    .line 540
    .line 541
    .line 542
    move-result v0

    .line 543
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 544
    .line 545
    .line 546
    move-result-object v0

    .line 547
    const-string v2, "Create proofreader, total: %d"

    .line 548
    .line 549
    invoke-virtual {v1, v2, v0}, Locc;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 550
    .line 551
    .line 552
    goto :goto_7

    .line 553
    :cond_d
    iget-object v1, p0, Liep;->b:Ljava/lang/Object;

    .line 554
    .line 555
    iget-object v2, p0, Liep;->a:Ljava/lang/Object;

    .line 556
    .line 557
    iget-object v0, p0, Liep;->c:Ljava/lang/Object;

    .line 558
    .line 559
    check-cast v0, Lieh;

    .line 560
    .line 561
    iget-object v0, v0, Lieh;->d:Landroid/content/Context;

    .line 562
    .line 563
    check-cast v2, [B

    .line 564
    .line 565
    check-cast v1, Ljava/lang/String;

    .line 566
    .line 567
    invoke-static {v0, v2, v1}, Lieg;->a(Landroid/content/Context;[BLjava/lang/String;)Landroid/os/Bundle;

    .line 568
    .line 569
    .line 570
    move-result-object v9

    .line 571
    goto :goto_7

    .line 572
    :cond_e
    iget-object v1, p0, Liep;->b:Ljava/lang/Object;

    .line 573
    .line 574
    iget-object v2, p0, Liep;->a:Ljava/lang/Object;

    .line 575
    .line 576
    iget-object v0, p0, Liep;->c:Ljava/lang/Object;

    .line 577
    .line 578
    check-cast v0, Lieq;

    .line 579
    .line 580
    iget-object v0, v0, Lieq;->b:Landroid/content/Context;

    .line 581
    .line 582
    check-cast v2, [B

    .line 583
    .line 584
    check-cast v1, Ljava/lang/String;

    .line 585
    .line 586
    invoke-static {v0, v2, v1}, Lieg;->a(Landroid/content/Context;[BLjava/lang/String;)Landroid/os/Bundle;

    .line 587
    .line 588
    .line 589
    move-result-object v9

    .line 590
    :cond_f
    :goto_7
    return-object v9

    .line 591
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

    .line 592
    .line 593
    .line 594
    .line 595
    .line 596
    .line 597
    .line 598
    .line 599
    .line 600
    .line 601
    .line 602
    .line 603
    .line 604
    .line 605
    .line 606
    .line 607
    .line 608
    .line 609
    .line 610
    .line 611
    .line 612
    .line 613
    :pswitch_data_1
    .packed-switch 0x0
        :pswitch_11
        :pswitch_10
        :pswitch_f
        :pswitch_e
        :pswitch_d
        :pswitch_c
        :pswitch_b
        :pswitch_a
        :pswitch_9
    .end packed-switch
.end method
