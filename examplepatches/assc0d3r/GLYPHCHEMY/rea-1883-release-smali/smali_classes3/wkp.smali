.class public final synthetic Lwkp;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lacxs;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method public synthetic constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Lwkp;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 10

    .line 1
    iget p0, p0, Lwkp;->$cid:I

    .line 2
    .line 3
    const/high16 v0, 0x42000000    # 32.0f

    .line 4
    .line 5
    const-wide/16 v1, 0x4b0

    .line 6
    .line 7
    const/high16 v3, 0x3fc00000    # 1.5f

    .line 8
    .line 9
    const/high16 v4, 0x3f000000    # 0.5f

    .line 10
    .line 11
    const/high16 v5, 0x41200000    # 10.0f

    .line 12
    .line 13
    const-string v6, "$this$transition"

    .line 14
    .line 15
    const/4 v7, 0x0

    .line 16
    const/high16 v8, 0x3f800000    # 1.0f

    .line 17
    .line 18
    const-string v9, "$this$copy"

    .line 19
    .line 20
    packed-switch p0, :pswitch_data_0

    .line 21
    .line 22
    .line 23
    check-cast p1, Lwlf;

    .line 24
    .line 25
    invoke-static {p1, v9}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 26
    .line 27
    .line 28
    const/high16 p0, 0x42800000    # 64.0f

    .line 29
    .line 30
    iput p0, p1, Lwlf;->a:F

    .line 31
    .line 32
    iput v0, p1, Lwlf;->b:F

    .line 33
    .line 34
    sget-object p0, Lactx;->a:Lactx;

    .line 35
    .line 36
    return-object p0

    .line 37
    :pswitch_0
    check-cast p1, Lwkl;

    .line 38
    .line 39
    invoke-static {p1}, Lwkm;->e(Lwkl;)Lactx;

    .line 40
    .line 41
    .line 42
    move-result-object p0

    .line 43
    return-object p0

    .line 44
    :pswitch_1
    check-cast p1, Lwkl;

    .line 45
    .line 46
    invoke-static {p1, v6}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 47
    .line 48
    .line 49
    iput-wide v1, p1, Lwkj;->a:J

    .line 50
    .line 51
    sget-object p0, Lbay;->b:Lbax;

    .line 52
    .line 53
    invoke-virtual {p1, p0}, Lwkj;->a(Lbax;)V

    .line 54
    .line 55
    .line 56
    sget-object p0, Lactx;->a:Lactx;

    .line 57
    .line 58
    return-object p0

    .line 59
    :pswitch_2
    check-cast p1, Lwlf;

    .line 60
    .line 61
    invoke-static {p1, v9}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 62
    .line 63
    .line 64
    const/high16 p0, 0x41c80000    # 25.0f

    .line 65
    .line 66
    iput p0, p1, Lwlf;->a:F

    .line 67
    .line 68
    const/high16 p0, 0x41000000    # 8.0f

    .line 69
    .line 70
    iput p0, p1, Lwlf;->b:F

    .line 71
    .line 72
    sget-object p0, Lactx;->a:Lactx;

    .line 73
    .line 74
    return-object p0

    .line 75
    :pswitch_3
    check-cast p1, Lwli;

    .line 76
    .line 77
    invoke-static {p1}, Lwkm;->c(Lwli;)Lactx;

    .line 78
    .line 79
    .line 80
    move-result-object p0

    .line 81
    return-object p0

    .line 82
    :pswitch_4
    check-cast p1, Lwkv;

    .line 83
    .line 84
    invoke-static {p1, v9}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 85
    .line 86
    .line 87
    iput v7, p1, Lwkv;->a:F

    .line 88
    .line 89
    const/high16 p0, 0x41900000    # 18.0f

    .line 90
    .line 91
    iput p0, p1, Lwkv;->d:F

    .line 92
    .line 93
    iput p0, p1, Lwkv;->e:F

    .line 94
    .line 95
    sget-object p0, Lactx;->a:Lactx;

    .line 96
    .line 97
    return-object p0

    .line 98
    :pswitch_5
    check-cast p1, Lwlh;

    .line 99
    .line 100
    invoke-static {p1, v9}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 101
    .line 102
    .line 103
    iput v7, p1, Lwlh;->a:F

    .line 104
    .line 105
    iput v7, p1, Lwlh;->f:F

    .line 106
    .line 107
    sget-object p0, Lactx;->a:Lactx;

    .line 108
    .line 109
    return-object p0

    .line 110
    :pswitch_6
    check-cast p1, Lwkm;

    .line 111
    .line 112
    invoke-static {p1, v9}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 113
    .line 114
    .line 115
    iput v4, p1, Lwkm;->j:F

    .line 116
    .line 117
    iput v3, p1, Lwkm;->e:F

    .line 118
    .line 119
    const p0, 0x3dcccccd    # 0.1f

    .line 120
    .line 121
    .line 122
    iput p0, p1, Lwkm;->c:F

    .line 123
    .line 124
    const/high16 p0, 0x3f400000    # 0.75f

    .line 125
    .line 126
    iput p0, p1, Lwkm;->d:F

    .line 127
    .line 128
    const/high16 p0, 0x40a00000    # 5.0f

    .line 129
    .line 130
    iput p0, p1, Lwkm;->a:F

    .line 131
    .line 132
    const/high16 p0, 0x41600000    # 14.0f

    .line 133
    .line 134
    iput p0, p1, Lwkm;->b:F

    .line 135
    .line 136
    iput v7, p1, Lwkm;->h:F

    .line 137
    .line 138
    sget-object p0, Lactx;->a:Lactx;

    .line 139
    .line 140
    return-object p0

    .line 141
    :pswitch_7
    check-cast p1, Lwky;

    .line 142
    .line 143
    invoke-static {p1, v9}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 144
    .line 145
    .line 146
    invoke-virtual {p1}, Lwky;->b()Lwjl;

    .line 147
    .line 148
    .line 149
    move-result-object p0

    .line 150
    new-instance v0, Lsnq;

    .line 151
    .line 152
    const/16 v1, 0x10

    .line 153
    .line 154
    invoke-direct {v0, v1}, Lsnq;-><init>(I)V

    .line 155
    .line 156
    .line 157
    invoke-static {p0, v0}, Lswn;->r(Lwjl;Lacxs;)Lwjl;

    .line 158
    .line 159
    .line 160
    move-result-object p0

    .line 161
    iput-object p0, p1, Lwky;->j:Lwjl;

    .line 162
    .line 163
    invoke-virtual {p1}, Lwky;->f()Lwkb;

    .line 164
    .line 165
    .line 166
    move-result-object p0

    .line 167
    new-instance v0, Lsnq;

    .line 168
    .line 169
    const/16 v1, 0x11

    .line 170
    .line 171
    invoke-direct {v0, v1}, Lsnq;-><init>(I)V

    .line 172
    .line 173
    .line 174
    invoke-static {p0, v0}, Lswn;->D(Lwkb;Lacxs;)Lwkb;

    .line 175
    .line 176
    .line 177
    move-result-object p0

    .line 178
    iput-object p0, p1, Lwky;->h:Lwkb;

    .line 179
    .line 180
    invoke-virtual {p1}, Lwky;->a()Lwjj;

    .line 181
    .line 182
    .line 183
    move-result-object p0

    .line 184
    new-instance v0, Lsnq;

    .line 185
    .line 186
    const/16 v1, 0x12

    .line 187
    .line 188
    invoke-direct {v0, v1}, Lsnq;-><init>(I)V

    .line 189
    .line 190
    .line 191
    invoke-static {p0, v0}, Lswn;->q(Lwjj;Lacxs;)Lwjj;

    .line 192
    .line 193
    .line 194
    move-result-object p0

    .line 195
    iput-object p0, p1, Lwky;->f:Lwjj;

    .line 196
    .line 197
    sget-object p0, Lactx;->a:Lactx;

    .line 198
    .line 199
    return-object p0

    .line 200
    :pswitch_8
    check-cast p1, Lwky;

    .line 201
    .line 202
    invoke-static {p1, v9}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 203
    .line 204
    .line 205
    iget-object p0, p1, Lwky;->a:Lwjw;

    .line 206
    .line 207
    new-instance v1, Lwkp;

    .line 208
    .line 209
    const/4 v2, 0x3

    .line 210
    invoke-direct {v1, v2}, Lwkp;-><init>(I)V

    .line 211
    .line 212
    .line 213
    const-string v2, "<this>"

    .line 214
    .line 215
    invoke-static {p0, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 216
    .line 217
    .line 218
    new-instance v2, Lwld;

    .line 219
    .line 220
    invoke-direct {v2, p0}, Lwld;-><init>(Lwjw;)V

    .line 221
    .line 222
    .line 223
    invoke-interface {v1, v2}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 224
    .line 225
    .line 226
    invoke-virtual {v2}, Lwld;->a()Lwjw;

    .line 227
    .line 228
    .line 229
    move-result-object p0

    .line 230
    invoke-virtual {p1, p0}, Lwky;->i(Lwjw;)V

    .line 231
    .line 232
    .line 233
    invoke-virtual {p1}, Lwky;->a()Lwjj;

    .line 234
    .line 235
    .line 236
    move-result-object p0

    .line 237
    new-instance v1, Lwkp;

    .line 238
    .line 239
    const/4 v2, 0x4

    .line 240
    invoke-direct {v1, v2}, Lwkp;-><init>(I)V

    .line 241
    .line 242
    .line 243
    invoke-static {p0, v1}, Lswn;->q(Lwjj;Lacxs;)Lwjj;

    .line 244
    .line 245
    .line 246
    move-result-object p0

    .line 247
    iput-object p0, p1, Lwky;->f:Lwjj;

    .line 248
    .line 249
    invoke-virtual {p1}, Lwky;->f()Lwkb;

    .line 250
    .line 251
    .line 252
    move-result-object p0

    .line 253
    new-instance v1, Lwkp;

    .line 254
    .line 255
    const/4 v2, 0x5

    .line 256
    invoke-direct {v1, v2}, Lwkp;-><init>(I)V

    .line 257
    .line 258
    .line 259
    invoke-static {p0, v1}, Lswn;->D(Lwkb;Lacxs;)Lwkb;

    .line 260
    .line 261
    .line 262
    move-result-object p0

    .line 263
    iput-object p0, p1, Lwky;->h:Lwkb;

    .line 264
    .line 265
    invoke-virtual {p1}, Lwky;->b()Lwjl;

    .line 266
    .line 267
    .line 268
    move-result-object p0

    .line 269
    new-instance v1, Lwkp;

    .line 270
    .line 271
    const/4 v2, 0x6

    .line 272
    invoke-direct {v1, v2}, Lwkp;-><init>(I)V

    .line 273
    .line 274
    .line 275
    invoke-static {p0, v1}, Lswn;->r(Lwjl;Lacxs;)Lwjl;

    .line 276
    .line 277
    .line 278
    move-result-object p0

    .line 279
    iput-object p0, p1, Lwky;->j:Lwjl;

    .line 280
    .line 281
    iget-object p0, p1, Lwky;->d:Lwka;

    .line 282
    .line 283
    if-nez p0, :cond_0

    .line 284
    .line 285
    new-instance p0, Lwka;

    .line 286
    .line 287
    const v1, 0x41bccccd    # 23.6f

    .line 288
    .line 289
    .line 290
    invoke-direct {p0, v1, v0, v8, v8}, Lwka;-><init>(FFFF)V

    .line 291
    .line 292
    .line 293
    :cond_0
    new-instance v0, Lwkp;

    .line 294
    .line 295
    const/16 v1, 0x8

    .line 296
    .line 297
    invoke-direct {v0, v1}, Lwkp;-><init>(I)V

    .line 298
    .line 299
    .line 300
    invoke-static {p0, v0}, Lswn;->C(Lwka;Lacxs;)Lwka;

    .line 301
    .line 302
    .line 303
    move-result-object p0

    .line 304
    iput-object p0, p1, Lwky;->d:Lwka;

    .line 305
    .line 306
    invoke-virtual {p1}, Lwky;->g()Lwkd;

    .line 307
    .line 308
    .line 309
    move-result-object p0

    .line 310
    new-instance v0, Lwkp;

    .line 311
    .line 312
    const/16 v1, 0x9

    .line 313
    .line 314
    invoke-direct {v0, v1}, Lwkp;-><init>(I)V

    .line 315
    .line 316
    .line 317
    invoke-static {p0, v0}, Lswn;->E(Lwkd;Lacxs;)Lwkd;

    .line 318
    .line 319
    .line 320
    move-result-object p0

    .line 321
    iput-object p0, p1, Lwky;->e:Lwkd;

    .line 322
    .line 323
    sget-object p0, Lactx;->a:Lactx;

    .line 324
    .line 325
    return-object p0

    .line 326
    :pswitch_9
    check-cast p1, Lwkl;

    .line 327
    .line 328
    invoke-static {p1, v6}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 329
    .line 330
    .line 331
    const-wide/16 v3, 0xaf0

    .line 332
    .line 333
    iput-wide v3, p1, Lwkj;->b:J

    .line 334
    .line 335
    iput-wide v1, p1, Lwkj;->a:J

    .line 336
    .line 337
    sget-object p0, Lactx;->a:Lactx;

    .line 338
    .line 339
    return-object p0

    .line 340
    :pswitch_a
    check-cast p1, Lwli;

    .line 341
    .line 342
    invoke-static {p1}, Lwkm;->c(Lwli;)Lactx;

    .line 343
    .line 344
    .line 345
    move-result-object p0

    .line 346
    goto :goto_0

    .line 347
    :pswitch_b
    check-cast p1, Lwli;

    .line 348
    .line 349
    invoke-static {p1, v9}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 350
    .line 351
    .line 352
    invoke-virtual {p1}, Lwli;->c()V

    .line 353
    .line 354
    .line 355
    sget-object p0, Lactx;->a:Lactx;

    .line 356
    .line 357
    goto :goto_0

    .line 358
    :pswitch_c
    check-cast p1, Lwkl;

    .line 359
    .line 360
    invoke-static {p1}, Lwkm;->e(Lwkl;)Lactx;

    .line 361
    .line 362
    .line 363
    move-result-object p0

    .line 364
    goto :goto_0

    .line 365
    :pswitch_d
    check-cast p1, Lwkv;

    .line 366
    .line 367
    invoke-static {p1, v9}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 368
    .line 369
    .line 370
    iput v8, p1, Lwkv;->a:F

    .line 371
    .line 372
    sget-object p0, Lactx;->a:Lactx;

    .line 373
    .line 374
    goto :goto_0

    .line 375
    :pswitch_e
    check-cast p1, Lwlh;

    .line 376
    .line 377
    invoke-static {p1, v9}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 378
    .line 379
    .line 380
    iput v8, p1, Lwlh;->a:F

    .line 381
    .line 382
    const/high16 p0, 0x40800000    # 4.0f

    .line 383
    .line 384
    iput p0, p1, Lwlh;->f:F

    .line 385
    .line 386
    sget-object p0, Lactx;->a:Lactx;

    .line 387
    .line 388
    goto :goto_0

    .line 389
    :pswitch_f
    check-cast p1, Lwkm;

    .line 390
    .line 391
    invoke-static {p1, v9}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 392
    .line 393
    .line 394
    iput v8, p1, Lwkm;->j:F

    .line 395
    .line 396
    const/high16 p0, 0x3e800000    # 0.25f

    .line 397
    .line 398
    iput p0, p1, Lwkm;->c:F

    .line 399
    .line 400
    iput v4, p1, Lwkm;->d:F

    .line 401
    .line 402
    iput v3, p1, Lwkm;->e:F

    .line 403
    .line 404
    const/high16 p0, 0x40c00000    # 6.0f

    .line 405
    .line 406
    iput p0, p1, Lwkm;->a:F

    .line 407
    .line 408
    iput v5, p1, Lwkm;->b:F

    .line 409
    .line 410
    iput v7, p1, Lwkm;->h:F

    .line 411
    .line 412
    sget-object p0, Lactx;->a:Lactx;

    .line 413
    .line 414
    goto :goto_0

    .line 415
    :pswitch_10
    check-cast p1, Lwld;

    .line 416
    .line 417
    invoke-static {p1, v9}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 418
    .line 419
    .line 420
    iput v5, p1, Lwld;->b:F

    .line 421
    .line 422
    sget-object p0, Lactx;->a:Lactx;

    .line 423
    .line 424
    goto :goto_0

    .line 425
    :pswitch_11
    check-cast p1, Lwkl;

    .line 426
    .line 427
    invoke-static {p1, v6}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 428
    .line 429
    .line 430
    sget-object p0, Lactx;->a:Lactx;

    .line 431
    .line 432
    goto :goto_0

    .line 433
    :pswitch_12
    check-cast p1, Lwld;

    .line 434
    .line 435
    const-string p0, "$this$layoutConfig"

    .line 436
    .line 437
    invoke-static {p1, p0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 438
    .line 439
    .line 440
    sget-object p0, Lwjw;->a:[F

    .line 441
    .line 442
    iput-object p0, p1, Lwld;->a:[F

    .line 443
    .line 444
    invoke-virtual {p1}, Lwld;->b()V

    .line 445
    .line 446
    .line 447
    invoke-virtual {p1}, Lwld;->c()V

    .line 448
    .line 449
    .line 450
    const/high16 p0, 0x41400000    # 12.0f

    .line 451
    .line 452
    iput p0, p1, Lwld;->b:F

    .line 453
    .line 454
    sget-object p0, Lactx;->a:Lactx;

    .line 455
    .line 456
    goto :goto_0

    .line 457
    :pswitch_13
    check-cast p1, Lwli;

    .line 458
    .line 459
    const-string p0, "$this$spotLightConfig"

    .line 460
    .line 461
    invoke-static {p1, p0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 462
    .line 463
    .line 464
    invoke-virtual {p1}, Lwli;->b()V

    .line 465
    .line 466
    .line 467
    sget-object p0, Lactx;->a:Lactx;

    .line 468
    .line 469
    :goto_0
    return-object p0

    .line 470
    nop

    .line 471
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
