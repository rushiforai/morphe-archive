.class public final synthetic Lgev;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwqz;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method public synthetic constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Lgev;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final apply(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 10

    .line 1
    iget p0, p0, Lgev;->$cid:I

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    const/4 v1, 0x1

    .line 5
    const/4 v2, 0x0

    .line 6
    packed-switch p0, :pswitch_data_0

    .line 7
    .line 8
    .line 9
    check-cast p1, Luer;

    .line 10
    .line 11
    new-instance v2, Lluj;

    .line 12
    .line 13
    invoke-virtual {p1}, Luer;->a()Landroid/content/Context;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    const-class v0, Llug;

    .line 18
    .line 19
    invoke-virtual {p1, v0}, Luer;->c(Ljava/lang/Class;)Ljava/lang/Object;

    .line 20
    .line 21
    .line 22
    move-result-object p1

    .line 23
    check-cast p1, Llug;

    .line 24
    .line 25
    sget-object v0, Lluz;->a:Luey;

    .line 26
    .line 27
    invoke-direct {v2, p0, p1, v0}, Lluj;-><init>(Landroid/content/Context;Llug;Luey;)V

    .line 28
    .line 29
    .line 30
    return-object v2

    .line 31
    :pswitch_0
    check-cast p1, Luer;

    .line 32
    .line 33
    sget-object v2, Lwpq;->a:Lwsp;

    .line 34
    .line 35
    return-object v2

    .line 36
    :pswitch_1
    check-cast p1, Luer;

    .line 37
    .line 38
    new-instance v2, Lluu;

    .line 39
    .line 40
    invoke-virtual {p1}, Luer;->a()Landroid/content/Context;

    .line 41
    .line 42
    .line 43
    move-result-object p0

    .line 44
    invoke-direct {v2, p0}, Lluu;-><init>(Landroid/content/Context;)V

    .line 45
    .line 46
    .line 47
    return-object v2

    .line 48
    :pswitch_2
    check-cast p1, Luer;

    .line 49
    .line 50
    sget-object p0, Lltw;->a:Ljava/lang/Object;

    .line 51
    .line 52
    monitor-enter p0

    .line 53
    :try_start_0
    monitor-exit p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 54
    invoke-virtual {p1}, Luer;->a()Landroid/content/Context;

    .line 55
    .line 56
    .line 57
    move-result-object p0

    .line 58
    const-class v0, Llty;

    .line 59
    .line 60
    invoke-virtual {p1, v0}, Luer;->c(Ljava/lang/Class;)Ljava/lang/Object;

    .line 61
    .line 62
    .line 63
    move-result-object v0

    .line 64
    check-cast v0, Llty;

    .line 65
    .line 66
    const-class v1, Luev;

    .line 67
    .line 68
    invoke-virtual {p1, v1}, Luer;->c(Ljava/lang/Class;)Ljava/lang/Object;

    .line 69
    .line 70
    .line 71
    move-result-object p1

    .line 72
    check-cast p1, Luev;

    .line 73
    .line 74
    sget v1, Lmac;->c:I

    .line 75
    .line 76
    invoke-interface {v0}, Llty;->aD()Z

    .line 77
    .line 78
    .line 79
    move-result v1

    .line 80
    if-eqz v1, :cond_0

    .line 81
    .line 82
    new-instance v2, Lacjv;

    .line 83
    .line 84
    invoke-direct {v2, p0}, Lacjv;-><init>(Ljava/lang/Object;)V

    .line 85
    .line 86
    .line 87
    :cond_0
    new-instance v1, Lmac;

    .line 88
    .line 89
    invoke-direct {v1, p0, v0, p1, v2}, Lmac;-><init>(Landroid/content/Context;Llty;Luev;Lacjv;)V

    .line 90
    .line 91
    .line 92
    move-object v2, v1

    .line 93
    return-object v2

    .line 94
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 95
    throw p1

    .line 96
    :catchall_0
    move-exception v0

    .line 97
    move-object p1, v0

    .line 98
    goto :goto_0

    .line 99
    :pswitch_3
    check-cast p1, Luer;

    .line 100
    .line 101
    const-string p0, ""

    .line 102
    .line 103
    invoke-static {p0}, Lues;->a(Ljava/lang/String;)Luey;

    .line 104
    .line 105
    .line 106
    move-result-object v2

    .line 107
    return-object v2

    .line 108
    :pswitch_4
    check-cast p1, Luer;

    .line 109
    .line 110
    sget-object v2, Lluv;->a:Lluv;

    .line 111
    .line 112
    return-object v2

    .line 113
    :pswitch_5
    check-cast p1, Luer;

    .line 114
    .line 115
    const-class p0, Luev;

    .line 116
    .line 117
    new-instance v0, Lugk;

    .line 118
    .line 119
    invoke-virtual {p1, p0}, Luer;->c(Ljava/lang/Class;)Ljava/lang/Object;

    .line 120
    .line 121
    .line 122
    move-result-object p0

    .line 123
    move-object v1, p0

    .line 124
    check-cast v1, Luev;

    .line 125
    .line 126
    const-class p0, Luey;

    .line 127
    .line 128
    invoke-virtual {p1, p0}, Luer;->c(Ljava/lang/Class;)Ljava/lang/Object;

    .line 129
    .line 130
    .line 131
    move-result-object p0

    .line 132
    move-object v2, p0

    .line 133
    check-cast v2, Luey;

    .line 134
    .line 135
    const-class p0, Llty;

    .line 136
    .line 137
    invoke-virtual {p1, p0}, Luer;->c(Ljava/lang/Class;)Ljava/lang/Object;

    .line 138
    .line 139
    .line 140
    move-result-object v3

    .line 141
    check-cast v3, Llty;

    .line 142
    .line 143
    const-class v4, Llug;

    .line 144
    .line 145
    invoke-virtual {p1, v4}, Luer;->c(Ljava/lang/Class;)Ljava/lang/Object;

    .line 146
    .line 147
    .line 148
    move-result-object v5

    .line 149
    check-cast v5, Llug;

    .line 150
    .line 151
    const-class v6, Llyl;

    .line 152
    .line 153
    invoke-virtual {p1, v6}, Luer;->c(Ljava/lang/Class;)Ljava/lang/Object;

    .line 154
    .line 155
    .line 156
    move-result-object v6

    .line 157
    check-cast v6, Llyl;

    .line 158
    .line 159
    const-class v7, Lufc;

    .line 160
    .line 161
    invoke-virtual {p1, v7}, Luer;->c(Ljava/lang/Class;)Ljava/lang/Object;

    .line 162
    .line 163
    .line 164
    move-result-object v7

    .line 165
    check-cast v7, Lufc;

    .line 166
    .line 167
    move-object v8, v4

    .line 168
    move-object v4, v5

    .line 169
    move-object v5, v6

    .line 170
    move-object v6, v7

    .line 171
    new-instance v7, Lueq;

    .line 172
    .line 173
    invoke-virtual {p1}, Luer;->a()Landroid/content/Context;

    .line 174
    .line 175
    .line 176
    move-result-object v9

    .line 177
    invoke-virtual {p1, v8}, Luer;->c(Ljava/lang/Class;)Ljava/lang/Object;

    .line 178
    .line 179
    .line 180
    move-result-object v8

    .line 181
    check-cast v8, Llug;

    .line 182
    .line 183
    invoke-virtual {p1, p0}, Luer;->c(Ljava/lang/Class;)Ljava/lang/Object;

    .line 184
    .line 185
    .line 186
    move-result-object p0

    .line 187
    check-cast p0, Llty;

    .line 188
    .line 189
    invoke-interface {p0}, Llty;->r()I

    .line 190
    .line 191
    .line 192
    move-result p0

    .line 193
    invoke-direct {v7, v9, v8, p0}, Lueq;-><init>(Landroid/content/Context;Llug;I)V

    .line 194
    .line 195
    .line 196
    invoke-direct/range {v0 .. v7}, Lugk;-><init>(Luev;Luey;Llty;Llug;Llyl;Lufc;Lueq;)V

    .line 197
    .line 198
    .line 199
    goto :goto_1

    .line 200
    :pswitch_6
    check-cast p1, Luer;

    .line 201
    .line 202
    new-instance v0, Lugj;

    .line 203
    .line 204
    invoke-virtual {p1}, Luer;->a()Landroid/content/Context;

    .line 205
    .line 206
    .line 207
    move-result-object v1

    .line 208
    const-class p0, Llty;

    .line 209
    .line 210
    invoke-virtual {p1, p0}, Luer;->c(Ljava/lang/Class;)Ljava/lang/Object;

    .line 211
    .line 212
    .line 213
    move-result-object p0

    .line 214
    move-object v2, p0

    .line 215
    check-cast v2, Llty;

    .line 216
    .line 217
    const-class p0, Llug;

    .line 218
    .line 219
    invoke-virtual {p1, p0}, Luer;->c(Ljava/lang/Class;)Ljava/lang/Object;

    .line 220
    .line 221
    .line 222
    move-result-object p0

    .line 223
    move-object v3, p0

    .line 224
    check-cast v3, Llug;

    .line 225
    .line 226
    const-class p0, Llyl;

    .line 227
    .line 228
    invoke-virtual {p1, p0}, Luer;->c(Ljava/lang/Class;)Ljava/lang/Object;

    .line 229
    .line 230
    .line 231
    move-result-object p0

    .line 232
    move-object v4, p0

    .line 233
    check-cast v4, Llyl;

    .line 234
    .line 235
    const-class p0, Lufc;

    .line 236
    .line 237
    invoke-virtual {p1, p0}, Luer;->c(Ljava/lang/Class;)Ljava/lang/Object;

    .line 238
    .line 239
    .line 240
    move-result-object p0

    .line 241
    move-object v5, p0

    .line 242
    check-cast v5, Lufc;

    .line 243
    .line 244
    const-class p0, Luez;

    .line 245
    .line 246
    invoke-virtual {p1, p0}, Luer;->c(Ljava/lang/Class;)Ljava/lang/Object;

    .line 247
    .line 248
    .line 249
    move-result-object p0

    .line 250
    move-object v6, p0

    .line 251
    check-cast v6, Luez;

    .line 252
    .line 253
    invoke-direct/range {v0 .. v6}, Lugj;-><init>(Landroid/content/Context;Llty;Llug;Llyl;Lufc;Luez;)V

    .line 254
    .line 255
    .line 256
    :goto_1
    move-object v2, v0

    .line 257
    return-object v2

    .line 258
    :pswitch_7
    check-cast p1, Luer;

    .line 259
    .line 260
    new-instance v2, Lueu;

    .line 261
    .line 262
    invoke-virtual {p1}, Luer;->a()Landroid/content/Context;

    .line 263
    .line 264
    .line 265
    move-result-object p0

    .line 266
    invoke-direct {v2, p0}, Lueu;-><init>(Landroid/content/Context;)V

    .line 267
    .line 268
    .line 269
    return-object v2

    .line 270
    :pswitch_8
    check-cast p1, Luer;

    .line 271
    .line 272
    new-instance v2, Luet;

    .line 273
    .line 274
    invoke-direct {v2}, Ljava/lang/Object;-><init>()V

    .line 275
    .line 276
    .line 277
    return-object v2

    .line 278
    :pswitch_9
    check-cast p1, Luer;

    .line 279
    .line 280
    sget-object p0, Lltw;->a:Ljava/lang/Object;

    .line 281
    .line 282
    monitor-enter p0

    .line 283
    :try_start_2
    monitor-exit p0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 284
    invoke-virtual {p1}, Luer;->a()Landroid/content/Context;

    .line 285
    .line 286
    .line 287
    move-result-object p0

    .line 288
    invoke-static {p0}, Llva;->a(Landroid/content/Context;)V

    .line 289
    .line 290
    .line 291
    new-instance v2, Llus;

    .line 292
    .line 293
    invoke-direct {v2}, Ljava/lang/Object;-><init>()V

    .line 294
    .line 295
    .line 296
    return-object v2

    .line 297
    :goto_2
    :try_start_3
    monitor-exit p0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 298
    throw p1

    .line 299
    :catchall_1
    move-exception v0

    .line 300
    move-object p1, v0

    .line 301
    goto :goto_2

    .line 302
    :pswitch_a
    check-cast p1, Lzin;

    .line 303
    .line 304
    iget-wide p0, p1, Lzin;->l:J

    .line 305
    .line 306
    invoke-static {p0, p1}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 307
    .line 308
    .line 309
    move-result-object v2

    .line 310
    goto :goto_3

    .line 311
    :pswitch_b
    check-cast p1, Lzin;

    .line 312
    .line 313
    sget-object p0, Lkis;->a:Lxhg;

    .line 314
    .line 315
    new-instance p0, Ljava/util/Locale$Builder;

    .line 316
    .line 317
    invoke-direct {p0}, Ljava/util/Locale$Builder;-><init>()V

    .line 318
    .line 319
    .line 320
    iget-object v0, p1, Lzin;->i:Ljava/lang/String;

    .line 321
    .line 322
    invoke-virtual {p0, v0}, Ljava/util/Locale$Builder;->setLanguage(Ljava/lang/String;)Ljava/util/Locale$Builder;

    .line 323
    .line 324
    .line 325
    move-result-object p0

    .line 326
    iget-object p1, p1, Lzin;->j:Ljava/lang/String;

    .line 327
    .line 328
    invoke-virtual {p0, p1}, Ljava/util/Locale$Builder;->setRegion(Ljava/lang/String;)Ljava/util/Locale$Builder;

    .line 329
    .line 330
    .line 331
    move-result-object p0

    .line 332
    invoke-virtual {p0}, Ljava/util/Locale$Builder;->build()Ljava/util/Locale;

    .line 333
    .line 334
    .line 335
    move-result-object p0

    .line 336
    invoke-virtual {p0}, Ljava/util/Locale;->toLanguageTag()Ljava/lang/String;

    .line 337
    .line 338
    .line 339
    move-result-object v2

    .line 340
    goto :goto_3

    .line 341
    :pswitch_c
    check-cast p1, Lzhy;

    .line 342
    .line 343
    iget-object v2, p1, Lzhy;->b:Laawg;

    .line 344
    .line 345
    goto :goto_3

    .line 346
    :pswitch_d
    check-cast p1, Lwyx;

    .line 347
    .line 348
    sget p0, Ljkw;->n:I

    .line 349
    .line 350
    if-nez p1, :cond_1

    .line 351
    .line 352
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 353
    .line 354
    .line 355
    move-result-object v2

    .line 356
    goto :goto_3

    .line 357
    :cond_1
    invoke-virtual {p1}, Lwyx;->size()I

    .line 358
    .line 359
    .line 360
    invoke-virtual {p1}, Lwyx;->size()I

    .line 361
    .line 362
    .line 363
    move-result p0

    .line 364
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 365
    .line 366
    .line 367
    move-result-object v2

    .line 368
    goto :goto_3

    .line 369
    :pswitch_e
    new-instance v2, Lgss;

    .line 370
    .line 371
    check-cast p1, Lrin;

    .line 372
    .line 373
    invoke-direct {v2, p1}, Lgss;-><init>(Lrin;)V

    .line 374
    .line 375
    .line 376
    goto :goto_3

    .line 377
    :pswitch_f
    check-cast p1, Lrin;

    .line 378
    .line 379
    invoke-virtual {p1, v1}, Lrin;->getInt(I)I

    .line 380
    .line 381
    .line 382
    move-result p0

    .line 383
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 384
    .line 385
    .line 386
    move-result-object v2

    .line 387
    goto :goto_3

    .line 388
    :pswitch_10
    check-cast p1, Lrin;

    .line 389
    .line 390
    invoke-virtual {p1, v0}, Lrin;->c(I)Ljava/lang/String;

    .line 391
    .line 392
    .line 393
    move-result-object v2

    .line 394
    goto :goto_3

    .line 395
    :pswitch_11
    check-cast p1, [B

    .line 396
    .line 397
    if-nez p1, :cond_2

    .line 398
    .line 399
    sget-object v2, Lwpr;->a:Lwpr;

    .line 400
    .line 401
    goto :goto_3

    .line 402
    :cond_2
    new-instance p0, Landroid/graphics/BitmapFactory$Options;

    .line 403
    .line 404
    invoke-direct {p0}, Landroid/graphics/BitmapFactory$Options;-><init>()V

    .line 405
    .line 406
    .line 407
    iput-boolean v1, p0, Landroid/graphics/BitmapFactory$Options;->inJustDecodeBounds:Z

    .line 408
    .line 409
    array-length v1, p1

    .line 410
    invoke-static {p1, v0, v1, p0}, Landroid/graphics/BitmapFactory;->decodeByteArray([BIILandroid/graphics/BitmapFactory$Options;)Landroid/graphics/Bitmap;

    .line 411
    .line 412
    .line 413
    invoke-static {p0}, Lgtg;->r(Landroid/graphics/BitmapFactory$Options;)Lwrk;

    .line 414
    .line 415
    .line 416
    move-result-object v2

    .line 417
    goto :goto_3

    .line 418
    :pswitch_12
    check-cast p1, Ljava/util/List;

    .line 419
    .line 420
    goto :goto_3

    .line 421
    :pswitch_13
    check-cast p1, Ljava/lang/Exception;

    .line 422
    .line 423
    sget-object p0, Lgey;->a:Lomh;

    .line 424
    .line 425
    sget-object p0, Lxed;->a:Lwyx;

    .line 426
    .line 427
    invoke-static {p0, p0, v2, v2, v1}, Luiu;->h(Ljava/util/Collection;Ljava/util/Collection;[B[BZ)Luiu;

    .line 428
    .line 429
    .line 430
    move-result-object v2

    .line 431
    :goto_3
    return-object v2

    .line 432
    nop

    .line 433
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
