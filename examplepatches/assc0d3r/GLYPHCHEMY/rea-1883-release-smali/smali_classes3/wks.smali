.class public final synthetic Lwks;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lacxs;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Lwks;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    const-string p1, "    "

    .line 7
    .line 8
    iput-object p1, p0, Lwks;->a:Ljava/lang/Object;

    .line 9
    .line 10
    return-void
.end method

.method public synthetic constructor <init>(I[B)V
    .locals 0

    .line 11
    iput p1, p0, Lwks;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    const-string p1, ""

    iput-object p1, p0, Lwks;->a:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 12
    iput p2, p0, Lwks;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lwks;->a:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 8

    .line 1
    iget v0, p0, Lwks;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    const/16 v2, 0xd

    .line 5
    .line 6
    const-string v3, "$this$copy"

    .line 7
    .line 8
    const/4 v4, 0x0

    .line 9
    const/4 v5, 0x0

    .line 10
    const/high16 v6, 0x3f800000    # 1.0f

    .line 11
    .line 12
    const-string v7, "it"

    .line 13
    .line 14
    packed-switch v0, :pswitch_data_0

    .line 15
    .line 16
    .line 17
    check-cast p1, Ljava/lang/Throwable;

    .line 18
    .line 19
    sget v0, Ladln;->a:I

    .line 20
    .line 21
    iget-object p0, p0, Lwks;->a:Ljava/lang/Object;

    .line 22
    .line 23
    goto/16 :goto_2

    .line 24
    .line 25
    :pswitch_0
    check-cast p1, Ljava/lang/String;

    .line 26
    .line 27
    const-string v0, "line"

    .line 28
    .line 29
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 30
    .line 31
    .line 32
    invoke-static {p1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 33
    .line 34
    .line 35
    move-result-object p1

    .line 36
    iget-object p0, p0, Lwks;->a:Ljava/lang/Object;

    .line 37
    .line 38
    check-cast p0, Ljava/lang/String;

    .line 39
    .line 40
    invoke-virtual {p0, p1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 41
    .line 42
    .line 43
    move-result-object p0

    .line 44
    return-object p0

    .line 45
    :pswitch_1
    check-cast p1, Ljava/lang/String;

    .line 46
    .line 47
    invoke-static {p1, v7}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 48
    .line 49
    .line 50
    invoke-static {p1}, Lacyo;->am(Ljava/lang/CharSequence;)Z

    .line 51
    .line 52
    .line 53
    move-result v0

    .line 54
    iget-object p0, p0, Lwks;->a:Ljava/lang/Object;

    .line 55
    .line 56
    if-eqz v0, :cond_0

    .line 57
    .line 58
    invoke-virtual {p1}, Ljava/lang/String;->length()I

    .line 59
    .line 60
    .line 61
    move-result v0

    .line 62
    const/4 v1, 0x4

    .line 63
    if-lt v0, v1, :cond_d

    .line 64
    .line 65
    goto/16 :goto_0

    .line 66
    .line 67
    :cond_0
    invoke-static {p1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 68
    .line 69
    .line 70
    move-result-object p1

    .line 71
    check-cast p0, Ljava/lang/String;

    .line 72
    .line 73
    invoke-virtual {p0, p1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 74
    .line 75
    .line 76
    move-result-object p0

    .line 77
    return-object p0

    .line 78
    :pswitch_2
    check-cast p1, Ljava/lang/Integer;

    .line 79
    .line 80
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 81
    .line 82
    .line 83
    move-result p1

    .line 84
    iget-object p0, p0, Lwks;->a:Ljava/lang/Object;

    .line 85
    .line 86
    check-cast p0, Ladau;

    .line 87
    .line 88
    invoke-virtual {p0, p1}, Ladau;->b(I)Ladar;

    .line 89
    .line 90
    .line 91
    move-result-object p0

    .line 92
    return-object p0

    .line 93
    :pswitch_3
    iget-object p0, p0, Lwks;->a:Ljava/lang/Object;

    .line 94
    .line 95
    if-ne p1, p0, :cond_1

    .line 96
    .line 97
    const-string p0, "(this Collection)"

    .line 98
    .line 99
    return-object p0

    .line 100
    :cond_1
    invoke-static {p1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 101
    .line 102
    .line 103
    move-result-object p0

    .line 104
    return-object p0

    .line 105
    :pswitch_4
    check-cast p1, Lactx;

    .line 106
    .line 107
    sget-object v0, Lzui;->a:Lzui;

    .line 108
    .line 109
    invoke-static {p1, v7}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 110
    .line 111
    .line 112
    iget-object p0, p0, Lwks;->a:Ljava/lang/Object;

    .line 113
    .line 114
    return-object p0

    .line 115
    :pswitch_5
    check-cast p1, Lactx;

    .line 116
    .line 117
    sget-object v0, Lzui;->a:Lzui;

    .line 118
    .line 119
    invoke-static {p1, v7}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 120
    .line 121
    .line 122
    iget-object p0, p0, Lwks;->a:Ljava/lang/Object;

    .line 123
    .line 124
    return-object p0

    .line 125
    :pswitch_6
    check-cast p1, Ljava/lang/String;

    .line 126
    .line 127
    sget-object v0, Lzui;->a:Lzui;

    .line 128
    .line 129
    invoke-static {p1, v7}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 130
    .line 131
    .line 132
    iget-object p0, p0, Lwks;->a:Ljava/lang/Object;

    .line 133
    .line 134
    return-object p0

    .line 135
    :pswitch_7
    check-cast p1, Lzsf;

    .line 136
    .line 137
    invoke-static {p1, v7}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 138
    .line 139
    .line 140
    iget-object p0, p0, Lwks;->a:Ljava/lang/Object;

    .line 141
    .line 142
    check-cast p0, Lzsh;

    .line 143
    .line 144
    invoke-virtual {p1, p0}, Lzsf;->a(Lzsh;)Lzsf;

    .line 145
    .line 146
    .line 147
    move-result-object p0

    .line 148
    return-object p0

    .line 149
    :pswitch_8
    check-cast p1, Lzsf;

    .line 150
    .line 151
    invoke-static {p1, v7}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 152
    .line 153
    .line 154
    iget-object p0, p0, Lwks;->a:Ljava/lang/Object;

    .line 155
    .line 156
    check-cast p0, Lzsh;

    .line 157
    .line 158
    invoke-virtual {p1, p0}, Lzsf;->a(Lzsh;)Lzsf;

    .line 159
    .line 160
    .line 161
    move-result-object p0

    .line 162
    return-object p0

    .line 163
    :pswitch_9
    check-cast p1, Ljava/lang/String;

    .line 164
    .line 165
    sget-object v0, Lzsj;->a:Lzry;

    .line 166
    .line 167
    const-string v0, "input"

    .line 168
    .line 169
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 170
    .line 171
    .line 172
    iget-object p0, p0, Lwks;->a:Ljava/lang/Object;

    .line 173
    .line 174
    sget-object v0, Lzsl;->a:Lzsl;

    .line 175
    .line 176
    check-cast p0, Lzsh;

    .line 177
    .line 178
    invoke-virtual {p0, p1, v0}, Lzsh;->b(Ljava/lang/String;Lzsl;)Lzvx;

    .line 179
    .line 180
    .line 181
    move-result-object p0

    .line 182
    invoke-static {p0}, Lzvx;->h(Ljava/lang/Object;)I

    .line 183
    .line 184
    .line 185
    move-result v0

    .line 186
    if-eqz v0, :cond_3

    .line 187
    .line 188
    if-eq v0, v1, :cond_2

    .line 189
    .line 190
    new-instance p0, Lacti;

    .line 191
    .line 192
    invoke-direct {p0}, Lacti;-><init>()V

    .line 193
    .line 194
    .line 195
    throw p0

    .line 196
    :cond_2
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 197
    .line 198
    new-instance v1, Ljava/lang/StringBuilder;

    .line 199
    .line 200
    const-string v2, "Parse Failed:\n"

    .line 201
    .line 202
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 203
    .line 204
    .line 205
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 206
    .line 207
    .line 208
    const-string p0, "\n\nquery:\n"

    .line 209
    .line 210
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 211
    .line 212
    .line 213
    invoke-virtual {v1, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 214
    .line 215
    .line 216
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 217
    .line 218
    .line 219
    move-result-object p0

    .line 220
    invoke-direct {v0, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 221
    .line 222
    .line 223
    throw v0

    .line 224
    :cond_3
    check-cast p0, Lzsg;

    .line 225
    .line 226
    iget-object p0, p0, Lzsg;->a:Ljava/lang/Object;

    .line 227
    .line 228
    return-object p0

    .line 229
    :pswitch_a
    check-cast p1, Lzsf;

    .line 230
    .line 231
    invoke-static {p1, v7}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 232
    .line 233
    .line 234
    iget-object p0, p0, Lwks;->a:Ljava/lang/Object;

    .line 235
    .line 236
    check-cast p0, Lzsh;

    .line 237
    .line 238
    invoke-virtual {p1, p0}, Lzsf;->a(Lzsh;)Lzsf;

    .line 239
    .line 240
    .line 241
    move-result-object p0

    .line 242
    return-object p0

    .line 243
    :pswitch_b
    check-cast p1, Lzsf;

    .line 244
    .line 245
    invoke-static {p1, v7}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 246
    .line 247
    .line 248
    iget-object p0, p0, Lwks;->a:Ljava/lang/Object;

    .line 249
    .line 250
    new-instance p1, Lzsg;

    .line 251
    .line 252
    check-cast p0, Lzsl;

    .line 253
    .line 254
    invoke-direct {p1, v4, p0, p0}, Lzsg;-><init>(Ljava/lang/Object;Lzsl;Lzsl;)V

    .line 255
    .line 256
    .line 257
    :goto_0
    move-object p0, p1

    .line 258
    return-object p0

    .line 259
    :pswitch_c
    check-cast p1, Landroid/graphics/Bitmap;

    .line 260
    .line 261
    const-string v0, "cachedTexture"

    .line 262
    .line 263
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 264
    .line 265
    .line 266
    iget-object p0, p0, Lwks;->a:Ljava/lang/Object;

    .line 267
    .line 268
    check-cast p0, Lwmh;

    .line 269
    .line 270
    iget-object v0, p0, Lwmh;->a:Lwjn;

    .line 271
    .line 272
    iget-object v0, v0, Lwjn;->j:Lwjl;

    .line 273
    .line 274
    if-eqz v0, :cond_4

    .line 275
    .line 276
    iget-object p0, p0, Lwmh;->h:Lwln;

    .line 277
    .line 278
    const-string v0, "bitmap"

    .line 279
    .line 280
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 281
    .line 282
    .line 283
    new-instance v0, Landroid/graphics/BitmapShader;

    .line 284
    .line 285
    sget-object v1, Landroid/graphics/Shader$TileMode;->CLAMP:Landroid/graphics/Shader$TileMode;

    .line 286
    .line 287
    sget-object v2, Landroid/graphics/Shader$TileMode;->CLAMP:Landroid/graphics/Shader$TileMode;

    .line 288
    .line 289
    invoke-direct {v0, p1, v1, v2}, Landroid/graphics/BitmapShader;-><init>(Landroid/graphics/Bitmap;Landroid/graphics/Shader$TileMode;Landroid/graphics/Shader$TileMode;)V

    .line 290
    .line 291
    .line 292
    const-string p1, "inCachedNoiseTexture"

    .line 293
    .line 294
    invoke-static {p0, p1, v0}, Lan$$ExternalSyntheticApiModelOutline0;->m(Lwln;Ljava/lang/String;Landroid/graphics/Shader;)V

    .line 295
    .line 296
    .line 297
    :cond_4
    sget-object p0, Lactx;->a:Lactx;

    .line 298
    .line 299
    return-object p0

    .line 300
    :pswitch_d
    check-cast p1, Lwky;

    .line 301
    .line 302
    invoke-static {p1, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 303
    .line 304
    .line 305
    const-string p0, "<this>"

    .line 306
    .line 307
    invoke-static {p1, p0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 308
    .line 309
    .line 310
    iput-object v4, p1, Lwky;->e:Lwkd;

    .line 311
    .line 312
    invoke-virtual {p1}, Lwky;->d()Lwjp;

    .line 313
    .line 314
    .line 315
    move-result-object p0

    .line 316
    new-instance v0, Lwkz;

    .line 317
    .line 318
    const/4 v1, 0x0

    .line 319
    invoke-direct {v0, v1}, Lwkz;-><init>(I)V

    .line 320
    .line 321
    .line 322
    invoke-static {p0, v0}, Lswn;->v(Lwjp;Lacxs;)Lwjp;

    .line 323
    .line 324
    .line 325
    move-result-object p0

    .line 326
    iput-object p0, p1, Lwky;->i:Lwjp;

    .line 327
    .line 328
    invoke-virtual {p1}, Lwky;->b()Lwjl;

    .line 329
    .line 330
    .line 331
    move-result-object p0

    .line 332
    new-instance v0, Lwkz;

    .line 333
    .line 334
    const/4 v1, 0x2

    .line 335
    invoke-direct {v0, v1}, Lwkz;-><init>(I)V

    .line 336
    .line 337
    .line 338
    invoke-static {p0, v0}, Lswn;->r(Lwjl;Lacxs;)Lwjl;

    .line 339
    .line 340
    .line 341
    move-result-object p0

    .line 342
    iput-object p0, p1, Lwky;->j:Lwjl;

    .line 343
    .line 344
    sget-object p0, Lactx;->a:Lactx;

    .line 345
    .line 346
    return-object p0

    .line 347
    :pswitch_e
    check-cast p1, Lwkh;

    .line 348
    .line 349
    const-string v0, "$this$configKeyframeSequence"

    .line 350
    .line 351
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 352
    .line 353
    .line 354
    iget-object p0, p0, Lwks;->a:Ljava/lang/Object;

    .line 355
    .line 356
    check-cast p0, Lwkt;

    .line 357
    .line 358
    invoke-virtual {p0}, Lwkt;->b()Lwjn;

    .line 359
    .line 360
    .line 361
    move-result-object v0

    .line 362
    new-instance v1, Lwkz;

    .line 363
    .line 364
    const/16 v3, 0xc

    .line 365
    .line 366
    invoke-direct {v1, v3}, Lwkz;-><init>(I)V

    .line 367
    .line 368
    .line 369
    invoke-virtual {p1, v0, v1}, Lwkh;->b(Lwjn;Lacxs;)V

    .line 370
    .line 371
    .line 372
    invoke-virtual {p0}, Lwkt;->g()Lwjn;

    .line 373
    .line 374
    .line 375
    move-result-object p0

    .line 376
    new-instance v0, Lwkz;

    .line 377
    .line 378
    invoke-direct {v0, v2}, Lwkz;-><init>(I)V

    .line 379
    .line 380
    .line 381
    invoke-virtual {p1, p0, v0}, Lwkh;->b(Lwjn;Lacxs;)V

    .line 382
    .line 383
    .line 384
    sget-object p0, Lactx;->a:Lactx;

    .line 385
    .line 386
    return-object p0

    .line 387
    :pswitch_f
    check-cast p1, Lwky;

    .line 388
    .line 389
    invoke-static {p1, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 390
    .line 391
    .line 392
    invoke-virtual {p1}, Lwky;->a()Lwjj;

    .line 393
    .line 394
    .line 395
    move-result-object v0

    .line 396
    new-instance v1, Lwko;

    .line 397
    .line 398
    iget-object p0, p0, Lwks;->a:Ljava/lang/Object;

    .line 399
    .line 400
    const/16 v3, 0x12

    .line 401
    .line 402
    invoke-direct {v1, p0, v3}, Lwko;-><init>(Ljava/lang/Object;I)V

    .line 403
    .line 404
    .line 405
    invoke-static {v0, v1}, Lswn;->q(Lwjj;Lacxs;)Lwjj;

    .line 406
    .line 407
    .line 408
    move-result-object p0

    .line 409
    iput-object p0, p1, Lwky;->f:Lwjj;

    .line 410
    .line 411
    invoke-virtual {p1}, Lwky;->b()Lwjl;

    .line 412
    .line 413
    .line 414
    move-result-object p0

    .line 415
    new-instance v0, Lwkr;

    .line 416
    .line 417
    invoke-direct {v0, v2}, Lwkr;-><init>(I)V

    .line 418
    .line 419
    .line 420
    invoke-static {p0, v0}, Lswn;->r(Lwjl;Lacxs;)Lwjl;

    .line 421
    .line 422
    .line 423
    move-result-object p0

    .line 424
    iput-object p0, p1, Lwky;->j:Lwjl;

    .line 425
    .line 426
    invoke-virtual {p1}, Lwky;->g()Lwkd;

    .line 427
    .line 428
    .line 429
    move-result-object p0

    .line 430
    new-instance v0, Lwkr;

    .line 431
    .line 432
    const/16 v1, 0xe

    .line 433
    .line 434
    invoke-direct {v0, v1}, Lwkr;-><init>(I)V

    .line 435
    .line 436
    .line 437
    invoke-static {p0, v0}, Lswn;->E(Lwkd;Lacxs;)Lwkd;

    .line 438
    .line 439
    .line 440
    move-result-object p0

    .line 441
    iput-object p0, p1, Lwky;->e:Lwkd;

    .line 442
    .line 443
    sget-object p0, Lactx;->a:Lactx;

    .line 444
    .line 445
    return-object p0

    .line 446
    :pswitch_10
    check-cast p1, Lwkv;

    .line 447
    .line 448
    const-string v0, "$this$dotsConfig"

    .line 449
    .line 450
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 451
    .line 452
    .line 453
    const-string v0, "return blurredSdfMask;"

    .line 454
    .line 455
    iput-object v0, p1, Lwkv;->f:Ljava/lang/String;

    .line 456
    .line 457
    iput v6, p1, Lwkv;->a:F

    .line 458
    .line 459
    const/high16 v0, 0x41700000    # 15.0f

    .line 460
    .line 461
    iput v0, p1, Lwkv;->d:F

    .line 462
    .line 463
    iput v0, p1, Lwkv;->e:F

    .line 464
    .line 465
    iput v6, p1, Lwkv;->c:F

    .line 466
    .line 467
    iget-object p0, p0, Lwks;->a:Ljava/lang/Object;

    .line 468
    .line 469
    check-cast p0, Lwku;

    .line 470
    .line 471
    iget-object p0, p0, Lwku;->e:Lwmj;

    .line 472
    .line 473
    if-eqz p0, :cond_5

    .line 474
    .line 475
    iget p0, p0, Lwmj;->c:I

    .line 476
    .line 477
    iput p0, p1, Lwkv;->b:I

    .line 478
    .line 479
    :cond_5
    sget-object p0, Lactx;->a:Lactx;

    .line 480
    .line 481
    return-object p0

    .line 482
    :pswitch_11
    check-cast p1, Lwkm;

    .line 483
    .line 484
    const-string v0, "$this$borderLightConfig"

    .line 485
    .line 486
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 487
    .line 488
    .line 489
    iget-object p0, p0, Lwks;->a:Ljava/lang/Object;

    .line 490
    .line 491
    sget-object v0, Lwkn;->b:Lwkn;

    .line 492
    .line 493
    move-object v1, p0

    .line 494
    check-cast v1, Lwkt;

    .line 495
    .line 496
    iget-object v1, v1, Lwkt;->c:Lwkn;

    .line 497
    .line 498
    const/high16 v2, 0x41000000    # 8.0f

    .line 499
    .line 500
    const/high16 v3, 0x42200000    # 40.0f

    .line 501
    .line 502
    if-ne v1, v0, :cond_6

    .line 503
    .line 504
    iput v2, p1, Lwkm;->a:F

    .line 505
    .line 506
    iput v3, p1, Lwkm;->b:F

    .line 507
    .line 508
    iput v6, p1, Lwkm;->c:F

    .line 509
    .line 510
    iput v5, p1, Lwkm;->d:F

    .line 511
    .line 512
    goto :goto_1

    .line 513
    :cond_6
    iput v3, p1, Lwkm;->a:F

    .line 514
    .line 515
    iput v2, p1, Lwkm;->b:F

    .line 516
    .line 517
    iput v5, p1, Lwkm;->c:F

    .line 518
    .line 519
    iput v6, p1, Lwkm;->d:F

    .line 520
    .line 521
    :goto_1
    iput v6, p1, Lwkm;->e:F

    .line 522
    .line 523
    const/high16 v0, 0x3f000000    # 0.5f

    .line 524
    .line 525
    iput v0, p1, Lwkm;->j:F

    .line 526
    .line 527
    check-cast p0, Lwku;

    .line 528
    .line 529
    iget-object p0, p0, Lwku;->e:Lwmj;

    .line 530
    .line 531
    if-eqz p0, :cond_7

    .line 532
    .line 533
    iget p0, p0, Lwmj;->b:I

    .line 534
    .line 535
    iput p0, p1, Lwkm;->i:I

    .line 536
    .line 537
    :cond_7
    sget-object p0, Lactx;->a:Lactx;

    .line 538
    .line 539
    goto :goto_4

    .line 540
    :pswitch_12
    check-cast p1, Lwlf;

    .line 541
    .line 542
    const-string v0, "$this$panelConfig"

    .line 543
    .line 544
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 545
    .line 546
    .line 547
    iput v5, p1, Lwlf;->a:F

    .line 548
    .line 549
    iput v5, p1, Lwlf;->b:F

    .line 550
    .line 551
    iput v6, p1, Lwlf;->d:F

    .line 552
    .line 553
    iget-object p0, p0, Lwks;->a:Ljava/lang/Object;

    .line 554
    .line 555
    check-cast p0, Lwku;

    .line 556
    .line 557
    iget-object p0, p0, Lwku;->d:Ljava/lang/Integer;

    .line 558
    .line 559
    if-eqz p0, :cond_8

    .line 560
    .line 561
    invoke-virtual {p0}, Ljava/lang/Number;->intValue()I

    .line 562
    .line 563
    .line 564
    move-result p0

    .line 565
    iput p0, p1, Lwlf;->c:I

    .line 566
    .line 567
    :cond_8
    sget-object p0, Lactx;->a:Lactx;

    .line 568
    .line 569
    goto :goto_4

    .line 570
    :pswitch_13
    check-cast p1, Lwlg;

    .line 571
    .line 572
    const-string v0, "$this$radialGradientConfig"

    .line 573
    .line 574
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 575
    .line 576
    .line 577
    const/high16 v0, 0x42700000    # 60.0f

    .line 578
    .line 579
    iput v0, p1, Lwlg;->a:F

    .line 580
    .line 581
    invoke-virtual {p1}, Lwlg;->c()V

    .line 582
    .line 583
    .line 584
    iget-object p0, p0, Lwks;->a:Ljava/lang/Object;

    .line 585
    .line 586
    move-object v0, p0

    .line 587
    check-cast v0, Lwku;

    .line 588
    .line 589
    iget-object v0, v0, Lwku;->e:Lwmj;

    .line 590
    .line 591
    if-eqz v0, :cond_9

    .line 592
    .line 593
    iget v1, v0, Lwmj;->a:I

    .line 594
    .line 595
    iput v1, p1, Lwlg;->c:I

    .line 596
    .line 597
    iget v0, v0, Lwmj;->b:I

    .line 598
    .line 599
    iput v0, p1, Lwlg;->d:I

    .line 600
    .line 601
    :cond_9
    check-cast p0, Lwkt;

    .line 602
    .line 603
    iget-object p0, p0, Lwkt;->c:Lwkn;

    .line 604
    .line 605
    sget-object v0, Lwkn;->b:Lwkn;

    .line 606
    .line 607
    if-ne p0, v0, :cond_a

    .line 608
    .line 609
    const/4 p0, -0x1

    .line 610
    iput p0, p1, Lwlg;->b:I

    .line 611
    .line 612
    :cond_a
    sget-object p0, Lactx;->a:Lactx;

    .line 613
    .line 614
    goto :goto_4

    .line 615
    :goto_2
    :try_start_0
    invoke-interface {p0, p1}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 616
    .line 617
    .line 618
    move-result-object p0

    .line 619
    check-cast p0, Ljava/lang/Throwable;

    .line 620
    .line 621
    invoke-virtual {p1}, Ljava/lang/Throwable;->getMessage()Ljava/lang/String;

    .line 622
    .line 623
    .line 624
    move-result-object v0

    .line 625
    invoke-virtual {p0}, Ljava/lang/Throwable;->getMessage()Ljava/lang/String;

    .line 626
    .line 627
    .line 628
    move-result-object v2

    .line 629
    invoke-static {v0, v2}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 630
    .line 631
    .line 632
    move-result v0

    .line 633
    if-nez v0, :cond_b

    .line 634
    .line 635
    invoke-virtual {p0}, Ljava/lang/Throwable;->getMessage()Ljava/lang/String;

    .line 636
    .line 637
    .line 638
    move-result-object v0

    .line 639
    invoke-virtual {p1}, Ljava/lang/Throwable;->toString()Ljava/lang/String;

    .line 640
    .line 641
    .line 642
    move-result-object p1

    .line 643
    invoke-static {v0, p1}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 644
    .line 645
    .line 646
    move-result p1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 647
    if-nez p1, :cond_b

    .line 648
    .line 649
    move-object p0, v4

    .line 650
    goto :goto_3

    .line 651
    :catchall_0
    move-exception p0

    .line 652
    invoke-static {p0}, Lacsp;->O(Ljava/lang/Throwable;)Ljava/lang/Object;

    .line 653
    .line 654
    .line 655
    move-result-object p0

    .line 656
    :cond_b
    :goto_3
    instance-of p1, p0, Lactl;

    .line 657
    .line 658
    if-eq v1, p1, :cond_c

    .line 659
    .line 660
    move-object v4, p0

    .line 661
    :cond_c
    move-object p0, v4

    .line 662
    check-cast p0, Ljava/lang/Throwable;

    .line 663
    .line 664
    :cond_d
    :goto_4
    return-object p0

    .line 665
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
