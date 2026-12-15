.class public final synthetic Lzty;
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
    iput p1, p0, Lzty;->$cid:I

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
    .locals 8

    .line 1
    iget p0, p0, Lzty;->$cid:I

    .line 2
    .line 3
    const-string v0, "tableName"

    .line 4
    .line 5
    const-string v1, "ids"

    .line 6
    .line 7
    const/4 v2, 0x2

    .line 8
    const/4 v3, 0x0

    .line 9
    const-string v4, "<destruct>"

    .line 10
    .line 11
    const/4 v5, 0x0

    .line 12
    const/4 v6, 0x1

    .line 13
    const-string v7, "it"

    .line 14
    .line 15
    packed-switch p0, :pswitch_data_0

    .line 16
    .line 17
    .line 18
    check-cast p1, Laebb;

    .line 19
    .line 20
    sget-object p0, Laeaz;->c:Laeaa;

    .line 21
    .line 22
    const-string p0, "entry"

    .line 23
    .line 24
    invoke-static {p1, p0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 25
    .line 26
    .line 27
    iget-object p0, p1, Laebb;->a:Laeaa;

    .line 28
    .line 29
    invoke-static {p0}, Lzzp;->d(Laeaa;)Z

    .line 30
    .line 31
    .line 32
    move-result p0

    .line 33
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 34
    .line 35
    .line 36
    move-result-object p1

    .line 37
    return-object p1

    .line 38
    :pswitch_0
    check-cast p1, Ladvi;

    .line 39
    .line 40
    invoke-static {p1, v7}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 41
    .line 42
    .line 43
    instance-of p0, p1, Ladvh;

    .line 44
    .line 45
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 46
    .line 47
    .line 48
    move-result-object p1

    .line 49
    return-object p1

    .line 50
    :pswitch_1
    check-cast p1, Ladvi;

    .line 51
    .line 52
    invoke-static {p1, v7}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 53
    .line 54
    .line 55
    instance-of p0, p1, Ladvh;

    .line 56
    .line 57
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 58
    .line 59
    .line 60
    move-result-object p1

    .line 61
    return-object p1

    .line 62
    :pswitch_2
    check-cast p1, Ladtk;

    .line 63
    .line 64
    invoke-static {p1, v7}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 65
    .line 66
    .line 67
    iget-object p0, p1, Ladtk;->a:Laczr;

    .line 68
    .line 69
    iget-object p1, p1, Ladtk;->b:Ljava/lang/Object;

    .line 70
    .line 71
    new-instance v0, Ljava/lang/StringBuilder;

    .line 72
    .line 73
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 74
    .line 75
    .line 76
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 77
    .line 78
    .line 79
    const/16 p0, 0x3d

    .line 80
    .line 81
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 82
    .line 83
    .line 84
    invoke-virtual {v0, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 85
    .line 86
    .line 87
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 88
    .line 89
    .line 90
    move-result-object p1

    .line 91
    return-object p1

    .line 92
    :pswitch_3
    check-cast p1, Ladtk;

    .line 93
    .line 94
    invoke-static {p1, v7}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 95
    .line 96
    .line 97
    iget-object p0, p1, Ladtk;->c:Ladtl;

    .line 98
    .line 99
    instance-of p1, p0, Ladtk;

    .line 100
    .line 101
    if-eqz p1, :cond_0

    .line 102
    .line 103
    move-object p1, p0

    .line 104
    check-cast p1, Ladtk;

    .line 105
    .line 106
    return-object p1

    .line 107
    :pswitch_4
    check-cast p1, Ljava/lang/Throwable;

    .line 108
    .line 109
    sget p0, Ladln;->a:I

    .line 110
    .line 111
    :cond_0
    move-object p1, v3

    .line 112
    return-object p1

    .line 113
    :pswitch_5
    check-cast p1, Ljava/lang/String;

    .line 114
    .line 115
    const-string p0, "line"

    .line 116
    .line 117
    invoke-static {p1, p0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 118
    .line 119
    .line 120
    return-object p1

    .line 121
    :pswitch_6
    if-nez p1, :cond_1

    .line 122
    .line 123
    move v5, v6

    .line 124
    :cond_1
    invoke-static {v5}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 125
    .line 126
    .line 127
    move-result-object p1

    .line 128
    return-object p1

    .line 129
    :pswitch_7
    check-cast p1, Ladah;

    .line 130
    .line 131
    invoke-static {p1, v7}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 132
    .line 133
    .line 134
    invoke-interface {p1}, Ladah;->a()Ljava/util/Iterator;

    .line 135
    .line 136
    .line 137
    move-result-object p1

    .line 138
    return-object p1

    .line 139
    :pswitch_8
    invoke-static {p1, v7}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 140
    .line 141
    .line 142
    invoke-static {}, Lnr;->d()Ljava/lang/Integer;

    .line 143
    .line 144
    .line 145
    move-result-object p1

    .line 146
    return-object p1

    .line 147
    :pswitch_9
    check-cast p1, Ljava/lang/String;

    .line 148
    .line 149
    sget-object p0, Lzui;->a:Lzui;

    .line 150
    .line 151
    invoke-static {p1, v7}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 152
    .line 153
    .line 154
    sget-object p1, Lzsr;->a:Lzsr;

    .line 155
    .line 156
    return-object p1

    .line 157
    :pswitch_a
    check-cast p1, Lactk;

    .line 158
    .line 159
    sget-object p0, Lzui;->a:Lzui;

    .line 160
    .line 161
    invoke-static {p1, v4}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 162
    .line 163
    .line 164
    iget-object p0, p1, Lactk;->a:Ljava/lang/Object;

    .line 165
    .line 166
    check-cast p0, Lztb;

    .line 167
    .line 168
    iget-object p1, p1, Lactk;->b:Ljava/lang/Object;

    .line 169
    .line 170
    check-cast p1, Ljava/lang/String;

    .line 171
    .line 172
    if-eqz p1, :cond_8

    .line 173
    .line 174
    new-instance v0, Lzsp;

    .line 175
    .line 176
    invoke-direct {v0, p0, p1}, Lzsp;-><init>(Lztb;Ljava/lang/String;)V

    .line 177
    .line 178
    .line 179
    goto/16 :goto_1

    .line 180
    .line 181
    :pswitch_b
    check-cast p1, Lactk;

    .line 182
    .line 183
    sget-object p0, Lzui;->a:Lzui;

    .line 184
    .line 185
    invoke-static {p1, v4}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 186
    .line 187
    .line 188
    iget-object p0, p1, Lactk;->a:Ljava/lang/Object;

    .line 189
    .line 190
    check-cast p0, Lztb;

    .line 191
    .line 192
    iget-object p1, p1, Lactk;->b:Ljava/lang/Object;

    .line 193
    .line 194
    check-cast p1, Ljava/util/List;

    .line 195
    .line 196
    invoke-interface {p1}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 197
    .line 198
    .line 199
    move-result-object p1

    .line 200
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 201
    .line 202
    .line 203
    move-result v0

    .line 204
    if-eqz v0, :cond_8

    .line 205
    .line 206
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 207
    .line 208
    .line 209
    move-result-object v0

    .line 210
    check-cast v0, Lactk;

    .line 211
    .line 212
    iget-object v1, v0, Lactk;->a:Ljava/lang/Object;

    .line 213
    .line 214
    check-cast v1, Lzst;

    .line 215
    .line 216
    iget-object v0, v0, Lactk;->b:Ljava/lang/Object;

    .line 217
    .line 218
    check-cast v0, Lztb;

    .line 219
    .line 220
    new-instance v2, Lzss;

    .line 221
    .line 222
    invoke-direct {v2, p0, v0, v1}, Lzss;-><init>(Lztb;Lztb;Lzst;)V

    .line 223
    .line 224
    .line 225
    move-object p0, v2

    .line 226
    goto :goto_0

    .line 227
    :pswitch_c
    check-cast p1, Lactk;

    .line 228
    .line 229
    sget-object p0, Lzui;->a:Lzui;

    .line 230
    .line 231
    invoke-static {p1, v4}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 232
    .line 233
    .line 234
    iget-object p0, p1, Lactk;->a:Ljava/lang/Object;

    .line 235
    .line 236
    check-cast p0, Lzuo;

    .line 237
    .line 238
    iget-object p1, p1, Lactk;->b:Ljava/lang/Object;

    .line 239
    .line 240
    check-cast p1, Lztb;

    .line 241
    .line 242
    new-instance v0, Lzun;

    .line 243
    .line 244
    invoke-direct {v0, p1, p0}, Lzun;-><init>(Lztb;Lzuo;)V

    .line 245
    .line 246
    .line 247
    goto :goto_1

    .line 248
    :pswitch_d
    check-cast p1, Ljava/util/List;

    .line 249
    .line 250
    sget-object p0, Lzui;->a:Lzui;

    .line 251
    .line 252
    invoke-static {p1, v7}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 253
    .line 254
    .line 255
    new-instance p0, Lztd;

    .line 256
    .line 257
    invoke-direct {p0, p1}, Lztd;-><init>(Ljava/util/List;)V

    .line 258
    .line 259
    .line 260
    goto/16 :goto_2

    .line 261
    .line 262
    :pswitch_e
    check-cast p1, Ljava/lang/String;

    .line 263
    .line 264
    sget-object p0, Lzui;->a:Lzui;

    .line 265
    .line 266
    const-string p0, "name"

    .line 267
    .line 268
    invoke-static {p1, p0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 269
    .line 270
    .line 271
    new-instance p0, Lzsv;

    .line 272
    .line 273
    invoke-direct {p0, p1}, Lzsv;-><init>(Ljava/lang/String;)V

    .line 274
    .line 275
    .line 276
    goto/16 :goto_2

    .line 277
    .line 278
    :pswitch_f
    check-cast p1, Lactk;

    .line 279
    .line 280
    sget-object p0, Lzui;->a:Lzui;

    .line 281
    .line 282
    invoke-static {p1, v4}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 283
    .line 284
    .line 285
    iget-object p0, p1, Lactk;->a:Ljava/lang/Object;

    .line 286
    .line 287
    check-cast p0, Lztb;

    .line 288
    .line 289
    iget-object p1, p1, Lactk;->b:Ljava/lang/Object;

    .line 290
    .line 291
    check-cast p1, Lzuj;

    .line 292
    .line 293
    new-instance v0, Lzsw;

    .line 294
    .line 295
    invoke-direct {v0, p0, p1}, Lzsw;-><init>(Lztb;Lzuj;)V

    .line 296
    .line 297
    .line 298
    goto :goto_1

    .line 299
    :pswitch_10
    check-cast p1, Lactk;

    .line 300
    .line 301
    sget-object p0, Lzui;->a:Lzui;

    .line 302
    .line 303
    invoke-static {p1, v4}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 304
    .line 305
    .line 306
    iget-object p0, p1, Lactk;->a:Ljava/lang/Object;

    .line 307
    .line 308
    check-cast p0, Lzte;

    .line 309
    .line 310
    iget-object p1, p1, Lactk;->b:Ljava/lang/Object;

    .line 311
    .line 312
    check-cast p1, Ljava/util/List;

    .line 313
    .line 314
    new-instance v0, Lztf;

    .line 315
    .line 316
    if-nez p1, :cond_2

    .line 317
    .line 318
    sget-object p1, Lacuo;->a:Lacuo;

    .line 319
    .line 320
    :cond_2
    invoke-direct {v0, p0, p1}, Lztf;-><init>(Lzte;Ljava/util/List;)V

    .line 321
    .line 322
    .line 323
    :goto_1
    move-object p1, v0

    .line 324
    return-object p1

    .line 325
    :pswitch_11
    check-cast p1, Ljava/util/List;

    .line 326
    .line 327
    sget-object p0, Lzui;->a:Lzui;

    .line 328
    .line 329
    invoke-static {p1, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 330
    .line 331
    .line 332
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 333
    .line 334
    .line 335
    move-result p0

    .line 336
    if-eq p0, v6, :cond_5

    .line 337
    .line 338
    if-eq p0, v2, :cond_4

    .line 339
    .line 340
    const/4 v0, 0x3

    .line 341
    if-ne p0, v0, :cond_3

    .line 342
    .line 343
    new-instance p0, Lzsx;

    .line 344
    .line 345
    invoke-interface {p1, v5}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 346
    .line 347
    .line 348
    move-result-object v0

    .line 349
    check-cast v0, Ljava/lang/String;

    .line 350
    .line 351
    invoke-interface {p1, v6}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 352
    .line 353
    .line 354
    move-result-object v1

    .line 355
    check-cast v1, Ljava/lang/String;

    .line 356
    .line 357
    invoke-interface {p1, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 358
    .line 359
    .line 360
    move-result-object p1

    .line 361
    check-cast p1, Ljava/lang/String;

    .line 362
    .line 363
    invoke-direct {p0, v0, v1, p1}, Lzsx;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V

    .line 364
    .line 365
    .line 366
    goto :goto_2

    .line 367
    :cond_3
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 368
    .line 369
    const-string p1, "Invalid identifier component count."

    .line 370
    .line 371
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 372
    .line 373
    .line 374
    throw p0

    .line 375
    :cond_4
    new-instance p0, Lzsx;

    .line 376
    .line 377
    invoke-interface {p1, v5}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 378
    .line 379
    .line 380
    move-result-object v1

    .line 381
    check-cast v1, Ljava/lang/String;

    .line 382
    .line 383
    invoke-interface {p1, v6}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 384
    .line 385
    .line 386
    move-result-object p1

    .line 387
    check-cast p1, Ljava/lang/String;

    .line 388
    .line 389
    invoke-static {v1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 390
    .line 391
    .line 392
    const-string v0, "columnName"

    .line 393
    .line 394
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 395
    .line 396
    .line 397
    invoke-direct {p0, v3, v1, p1}, Lzsx;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V

    .line 398
    .line 399
    .line 400
    goto :goto_2

    .line 401
    :cond_5
    new-instance p0, Lzsx;

    .line 402
    .line 403
    invoke-interface {p1, v5}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 404
    .line 405
    .line 406
    move-result-object p1

    .line 407
    check-cast p1, Ljava/lang/String;

    .line 408
    .line 409
    invoke-direct {p0, p1}, Lzsx;-><init>(Ljava/lang/String;)V

    .line 410
    .line 411
    .line 412
    goto :goto_2

    .line 413
    :pswitch_12
    check-cast p1, Ljava/util/List;

    .line 414
    .line 415
    sget-object p0, Lzui;->a:Lzui;

    .line 416
    .line 417
    invoke-static {p1, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 418
    .line 419
    .line 420
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 421
    .line 422
    .line 423
    move-result p0

    .line 424
    if-eq p0, v6, :cond_7

    .line 425
    .line 426
    if-ne p0, v2, :cond_6

    .line 427
    .line 428
    new-instance p0, Lzum;

    .line 429
    .line 430
    invoke-interface {p1, v5}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 431
    .line 432
    .line 433
    move-result-object v0

    .line 434
    check-cast v0, Ljava/lang/String;

    .line 435
    .line 436
    invoke-interface {p1, v6}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 437
    .line 438
    .line 439
    move-result-object p1

    .line 440
    check-cast p1, Ljava/lang/String;

    .line 441
    .line 442
    invoke-direct {p0, v0, p1}, Lzum;-><init>(Ljava/lang/String;Ljava/lang/String;)V

    .line 443
    .line 444
    .line 445
    goto :goto_2

    .line 446
    :cond_6
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 447
    .line 448
    const-string p1, "Invalid identifier component count"

    .line 449
    .line 450
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 451
    .line 452
    .line 453
    throw p0

    .line 454
    :cond_7
    new-instance p0, Lzum;

    .line 455
    .line 456
    invoke-interface {p1, v5}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 457
    .line 458
    .line 459
    move-result-object p1

    .line 460
    check-cast p1, Ljava/lang/String;

    .line 461
    .line 462
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 463
    .line 464
    .line 465
    invoke-direct {p0, v3, p1}, Lzum;-><init>(Ljava/lang/String;Ljava/lang/String;)V

    .line 466
    .line 467
    .line 468
    :cond_8
    :goto_2
    move-object p1, p0

    .line 469
    :pswitch_13
    return-object p1

    .line 470
    nop

    .line 471
    :pswitch_data_0
    .packed-switch 0x0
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
        :pswitch_13
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method
