.class public final Lppx;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Labub;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method public constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Lppx;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public static a()Lqhw;
    .locals 2

    .line 1
    sget v0, Lqht;->a:I

    .line 2
    .line 3
    sget-object v0, Lqhw;->e:Ljava/util/concurrent/atomic/AtomicReference;

    .line 4
    .line 5
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    check-cast v0, Lqhw;

    .line 10
    .line 11
    const-string v1, "get(...)"

    .line 12
    .line 13
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    if-eqz v0, :cond_0

    .line 17
    .line 18
    return-object v0

    .line 19
    :cond_0
    new-instance v0, Ljava/lang/NullPointerException;

    .line 20
    .line 21
    const-string v1, "Cannot return null from a non-@Nullable @Provides method"

    .line 22
    .line 23
    invoke-direct {v0, v1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 24
    .line 25
    .line 26
    throw v0
.end method


# virtual methods
.method public final synthetic get()Ljava/lang/Object;
    .locals 7

    .line 1
    iget p0, p0, Lppx;->$cid:I

    .line 2
    .line 3
    const-string v0, "getValue(...)"

    .line 4
    .line 5
    const/4 v1, 0x2

    .line 6
    const/4 v2, 0x1

    .line 7
    const/4 v3, 0x3

    .line 8
    packed-switch p0, :pswitch_data_0

    .line 9
    .line 10
    .line 11
    new-instance p0, Lsok;

    .line 12
    .line 13
    invoke-direct {p0}, Lsok;-><init>()V

    .line 14
    .line 15
    .line 16
    return-object p0

    .line 17
    :pswitch_0
    new-instance p0, Lwcx;

    .line 18
    .line 19
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 20
    .line 21
    .line 22
    return-object p0

    .line 23
    :pswitch_1
    new-instance p0, Lvki;

    .line 24
    .line 25
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 26
    .line 27
    .line 28
    return-object p0

    .line 29
    :pswitch_2
    new-instance p0, Lpjh;

    .line 30
    .line 31
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 32
    .line 33
    .line 34
    return-object p0

    .line 35
    :pswitch_3
    invoke-static {}, Luwu;->d()Luwt;

    .line 36
    .line 37
    .line 38
    move-result-object p0

    .line 39
    iput v3, p0, Luwt;->d:I

    .line 40
    .line 41
    invoke-virtual {p0}, Luwt;->a()Luwu;

    .line 42
    .line 43
    .line 44
    move-result-object p0

    .line 45
    return-object p0

    .line 46
    :pswitch_4
    sget-object p0, Lrav;->a:Lrav;

    .line 47
    .line 48
    invoke-static {}, Lvaq;->d()Lvap;

    .line 49
    .line 50
    .line 51
    move-result-object p0

    .line 52
    invoke-virtual {p0}, Lvap;->b()V

    .line 53
    .line 54
    .line 55
    invoke-virtual {p0}, Lvap;->a()Lvaq;

    .line 56
    .line 57
    .line 58
    move-result-object p0

    .line 59
    return-object p0

    .line 60
    :pswitch_5
    sget-object p0, Lrav;->a:Lrav;

    .line 61
    .line 62
    invoke-static {}, Lvam;->d()Lval;

    .line 63
    .line 64
    .line 65
    move-result-object p0

    .line 66
    sget-object v4, Lrav;->e:Lomh;

    .line 67
    .line 68
    invoke-interface {v4}, Lomh;->g()Ljava/lang/Object;

    .line 69
    .line 70
    .line 71
    move-result-object v5

    .line 72
    invoke-static {v5, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 73
    .line 74
    .line 75
    check-cast v5, Ljava/lang/Boolean;

    .line 76
    .line 77
    invoke-virtual {v5}, Ljava/lang/Boolean;->booleanValue()Z

    .line 78
    .line 79
    .line 80
    move-result v5

    .line 81
    if-eq v2, v5, :cond_0

    .line 82
    .line 83
    move v5, v1

    .line 84
    goto :goto_0

    .line 85
    :cond_0
    move v5, v3

    .line 86
    :goto_0
    iput v5, p0, Lval;->b:I

    .line 87
    .line 88
    invoke-virtual {p0}, Lval;->b()V

    .line 89
    .line 90
    .line 91
    new-instance v5, Lvai;

    .line 92
    .line 93
    invoke-direct {v5}, Lvai;-><init>()V

    .line 94
    .line 95
    .line 96
    invoke-virtual {v5}, Lvai;->b()V

    .line 97
    .line 98
    .line 99
    iput v2, v5, Lvai;->f:I

    .line 100
    .line 101
    iget-byte v6, v5, Lvai;->e:B

    .line 102
    .line 103
    or-int/2addr v6, v1

    .line 104
    int-to-byte v6, v6

    .line 105
    iput-byte v6, v5, Lvai;->e:B

    .line 106
    .line 107
    invoke-interface {v4}, Lomh;->g()Ljava/lang/Object;

    .line 108
    .line 109
    .line 110
    move-result-object v4

    .line 111
    invoke-static {v4, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 112
    .line 113
    .line 114
    check-cast v4, Ljava/lang/Boolean;

    .line 115
    .line 116
    invoke-virtual {v4}, Ljava/lang/Boolean;->booleanValue()Z

    .line 117
    .line 118
    .line 119
    move-result v0

    .line 120
    if-eq v2, v0, :cond_1

    .line 121
    .line 122
    move v0, v1

    .line 123
    goto :goto_1

    .line 124
    :cond_1
    move v0, v3

    .line 125
    :goto_1
    iput v0, v5, Lvai;->f:I

    .line 126
    .line 127
    invoke-virtual {v5}, Lvai;->b()V

    .line 128
    .line 129
    .line 130
    const-string v0, "databases/[^/]+"

    .line 131
    .line 132
    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    .line 133
    .line 134
    .line 135
    move-result-object v0

    .line 136
    invoke-virtual {v5, v0}, Lvai;->a(Ljava/util/regex/Pattern;)V

    .line 137
    .line 138
    .line 139
    const-string v0, "files/.*"

    .line 140
    .line 141
    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    .line 142
    .line 143
    .line 144
    move-result-object v0

    .line 145
    invoke-virtual {v5, v0}, Lvai;->a(Ljava/util/regex/Pattern;)V

    .line 146
    .line 147
    .line 148
    iget-object v0, v5, Lvai;->b:Lwys;

    .line 149
    .line 150
    if-eqz v0, :cond_2

    .line 151
    .line 152
    invoke-virtual {v0}, Lwys;->g()Lwyx;

    .line 153
    .line 154
    .line 155
    move-result-object v0

    .line 156
    iput-object v0, v5, Lvai;->c:Lwyx;

    .line 157
    .line 158
    goto :goto_2

    .line 159
    :cond_2
    iget-object v0, v5, Lvai;->c:Lwyx;

    .line 160
    .line 161
    if-nez v0, :cond_3

    .line 162
    .line 163
    sget-object v0, Lxed;->a:Lwyx;

    .line 164
    .line 165
    iput-object v0, v5, Lvai;->c:Lwyx;

    .line 166
    .line 167
    :cond_3
    :goto_2
    iget-byte v0, v5, Lvai;->e:B

    .line 168
    .line 169
    if-ne v0, v3, :cond_4

    .line 170
    .line 171
    iget v0, v5, Lvai;->f:I

    .line 172
    .line 173
    if-eqz v0, :cond_4

    .line 174
    .line 175
    new-instance v1, Lvaj;

    .line 176
    .line 177
    iget v2, v5, Lvai;->a:I

    .line 178
    .line 179
    iget-object v3, v5, Lvai;->c:Lwyx;

    .line 180
    .line 181
    iget-object v4, v5, Lvai;->d:Lwrk;

    .line 182
    .line 183
    invoke-direct {v1, v0, v2, v3, v4}, Lvaj;-><init>(IILwyx;Lwrk;)V

    .line 184
    .line 185
    .line 186
    invoke-static {v1}, Lwrk;->i(Ljava/lang/Object;)Lwrk;

    .line 187
    .line 188
    .line 189
    move-result-object v0

    .line 190
    iput-object v0, p0, Lval;->c:Ljava/lang/Object;

    .line 191
    .line 192
    invoke-virtual {p0}, Lval;->a()Lvam;

    .line 193
    .line 194
    .line 195
    move-result-object p0

    .line 196
    return-object p0

    .line 197
    :cond_4
    new-instance p0, Ljava/lang/StringBuilder;

    .line 198
    .line 199
    invoke-direct {p0}, Ljava/lang/StringBuilder;-><init>()V

    .line 200
    .line 201
    .line 202
    iget v0, v5, Lvai;->f:I

    .line 203
    .line 204
    if-nez v0, :cond_5

    .line 205
    .line 206
    const-string v0, " enablement"

    .line 207
    .line 208
    invoke-virtual {p0, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 209
    .line 210
    .line 211
    :cond_5
    iget-byte v0, v5, Lvai;->e:B

    .line 212
    .line 213
    and-int/2addr v0, v2

    .line 214
    if-nez v0, :cond_6

    .line 215
    .line 216
    const-string v0, " maxFolderDepth"

    .line 217
    .line 218
    invoke-virtual {p0, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 219
    .line 220
    .line 221
    :cond_6
    iget-byte v0, v5, Lvai;->e:B

    .line 222
    .line 223
    and-int/2addr v0, v1

    .line 224
    if-nez v0, :cond_7

    .line 225
    .line 226
    const-string v0, " includeDeviceEncryptedStorage"

    .line 227
    .line 228
    invoke-virtual {p0, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 229
    .line 230
    .line 231
    :cond_7
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 232
    .line 233
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 234
    .line 235
    .line 236
    move-result-object p0

    .line 237
    const-string v1, "Missing required properties:"

    .line 238
    .line 239
    invoke-virtual {v1, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 240
    .line 241
    .line 242
    move-result-object p0

    .line 243
    invoke-direct {v0, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 244
    .line 245
    .line 246
    throw v0

    .line 247
    :pswitch_6
    sget-object p0, Lrav;->a:Lrav;

    .line 248
    .line 249
    invoke-static {}, Luzf;->d()Luze;

    .line 250
    .line 251
    .line 252
    move-result-object p0

    .line 253
    sget-object v4, Lrav;->b:Lomh;

    .line 254
    .line 255
    invoke-interface {v4}, Lomh;->g()Ljava/lang/Object;

    .line 256
    .line 257
    .line 258
    move-result-object v4

    .line 259
    invoke-static {v4, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 260
    .line 261
    .line 262
    check-cast v4, Ljava/lang/Boolean;

    .line 263
    .line 264
    invoke-virtual {v4}, Ljava/lang/Boolean;->booleanValue()Z

    .line 265
    .line 266
    .line 267
    move-result v4

    .line 268
    if-ne v2, v4, :cond_8

    .line 269
    .line 270
    move v1, v3

    .line 271
    :cond_8
    iput v1, p0, Luze;->e:I

    .line 272
    .line 273
    sget-object v1, Lrav;->c:Lomh;

    .line 274
    .line 275
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 276
    .line 277
    .line 278
    move-result-object v1

    .line 279
    invoke-static {v1, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 280
    .line 281
    .line 282
    check-cast v1, Ljava/lang/Boolean;

    .line 283
    .line 284
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 285
    .line 286
    .line 287
    move-result v0

    .line 288
    invoke-virtual {p0, v0}, Luze;->b(Z)V

    .line 289
    .line 290
    .line 291
    invoke-virtual {p0}, Luze;->a()Luzf;

    .line 292
    .line 293
    .line 294
    move-result-object p0

    .line 295
    return-object p0

    .line 296
    :pswitch_7
    sget-object p0, Lrav;->a:Lrav;

    .line 297
    .line 298
    invoke-static {}, Luyo;->d()Luyn;

    .line 299
    .line 300
    .line 301
    move-result-object p0

    .line 302
    iput v3, p0, Luyn;->c:I

    .line 303
    .line 304
    invoke-virtual {p0}, Luyn;->a()Luyo;

    .line 305
    .line 306
    .line 307
    move-result-object p0

    .line 308
    return-object p0

    .line 309
    :pswitch_8
    sget-object p0, Lrav;->a:Lrav;

    .line 310
    .line 311
    invoke-static {}, Luvk;->d()Lval;

    .line 312
    .line 313
    .line 314
    move-result-object p0

    .line 315
    sget-object v4, Lrav;->d:Lomh;

    .line 316
    .line 317
    invoke-interface {v4}, Lomh;->g()Ljava/lang/Object;

    .line 318
    .line 319
    .line 320
    move-result-object v4

    .line 321
    invoke-static {v4, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 322
    .line 323
    .line 324
    check-cast v4, Ljava/lang/Boolean;

    .line 325
    .line 326
    invoke-virtual {v4}, Ljava/lang/Boolean;->booleanValue()Z

    .line 327
    .line 328
    .line 329
    move-result v0

    .line 330
    if-ne v2, v0, :cond_9

    .line 331
    .line 332
    move v1, v3

    .line 333
    :cond_9
    iput v1, p0, Lval;->b:I

    .line 334
    .line 335
    invoke-virtual {p0}, Lval;->c()Luvk;

    .line 336
    .line 337
    .line 338
    move-result-object p0

    .line 339
    goto :goto_3

    .line 340
    :pswitch_9
    new-instance p0, Liis;

    .line 341
    .line 342
    const/4 v0, 0x7

    .line 343
    invoke-direct {p0, v0}, Liis;-><init>(I)V

    .line 344
    .line 345
    .line 346
    goto :goto_3

    .line 347
    :pswitch_a
    new-instance p0, Lkuy;

    .line 348
    .line 349
    const/16 v0, 0x10

    .line 350
    .line 351
    invoke-direct {p0, v0}, Lkuy;-><init>(I)V

    .line 352
    .line 353
    .line 354
    goto :goto_3

    .line 355
    :pswitch_b
    new-instance p0, Liis;

    .line 356
    .line 357
    const/4 v0, 0x6

    .line 358
    invoke-direct {p0, v0}, Liis;-><init>(I)V

    .line 359
    .line 360
    .line 361
    goto :goto_3

    .line 362
    :pswitch_c
    new-instance p0, Lkuy;

    .line 363
    .line 364
    const/16 v0, 0xf

    .line 365
    .line 366
    invoke-direct {p0, v0}, Lkuy;-><init>(I)V

    .line 367
    .line 368
    .line 369
    goto :goto_3

    .line 370
    :pswitch_d
    new-instance p0, Lkuy;

    .line 371
    .line 372
    const/16 v0, 0xe

    .line 373
    .line 374
    invoke-direct {p0, v0}, Lkuy;-><init>(I)V

    .line 375
    .line 376
    .line 377
    goto :goto_3

    .line 378
    :pswitch_e
    new-instance p0, Lkuy;

    .line 379
    .line 380
    const/16 v0, 0xd

    .line 381
    .line 382
    invoke-direct {p0, v0}, Lkuy;-><init>(I)V

    .line 383
    .line 384
    .line 385
    goto :goto_3

    .line 386
    :pswitch_f
    new-instance p0, Lkuy;

    .line 387
    .line 388
    const/16 v0, 0xc

    .line 389
    .line 390
    invoke-direct {p0, v0}, Lkuy;-><init>(I)V

    .line 391
    .line 392
    .line 393
    goto :goto_3

    .line 394
    :pswitch_10
    new-instance p0, Liis;

    .line 395
    .line 396
    const/4 v0, 0x5

    .line 397
    invoke-direct {p0, v0}, Liis;-><init>(I)V

    .line 398
    .line 399
    .line 400
    goto :goto_3

    .line 401
    :pswitch_11
    sget p0, Lqht;->a:I

    .line 402
    .line 403
    sget-object p0, Lqhw;->e:Ljava/util/concurrent/atomic/AtomicReference;

    .line 404
    .line 405
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 406
    .line 407
    .line 408
    move-result-object p0

    .line 409
    check-cast p0, Lqhw;

    .line 410
    .line 411
    const-string v0, "get(...)"

    .line 412
    .line 413
    invoke-static {p0, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 414
    .line 415
    .line 416
    if-nez p0, :cond_a

    .line 417
    .line 418
    new-instance p0, Ljava/lang/NullPointerException;

    .line 419
    .line 420
    const-string v0, "Cannot return null from a non-@Nullable @Provides method"

    .line 421
    .line 422
    invoke-direct {p0, v0}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 423
    .line 424
    .line 425
    throw p0

    .line 426
    :pswitch_12
    new-instance p0, Lfaf;

    .line 427
    .line 428
    const/16 v0, 0x13

    .line 429
    .line 430
    invoke-direct {p0, v0}, Lfaf;-><init>(I)V

    .line 431
    .line 432
    .line 433
    goto :goto_3

    .line 434
    :pswitch_13
    new-instance p0, Lfaf;

    .line 435
    .line 436
    const/16 v0, 0x12

    .line 437
    .line 438
    invoke-direct {p0, v0}, Lfaf;-><init>(I)V

    .line 439
    .line 440
    .line 441
    :cond_a
    :goto_3
    return-object p0

    .line 442
    nop

    .line 443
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
