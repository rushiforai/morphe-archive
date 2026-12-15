.class public final synthetic Lspc;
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
    iput p1, p0, Lspc;->$cid:I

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
    .locals 6

    .line 1
    iget p0, p0, Lspc;->$cid:I

    .line 2
    .line 3
    const/4 v0, 0x4

    .line 4
    const/4 v1, 0x0

    .line 5
    const/4 v2, 0x1

    .line 6
    packed-switch p0, :pswitch_data_0

    .line 7
    .line 8
    .line 9
    check-cast p1, Ljava/lang/Void;

    .line 10
    .line 11
    sget-object v1, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 12
    .line 13
    return-object v1

    .line 14
    :pswitch_0
    move-object v1, p1

    .line 15
    check-cast v1, Ltwi;

    .line 16
    .line 17
    if-eqz v1, :cond_a

    .line 18
    .line 19
    invoke-static {v1}, Ltyt;->b(Ltwi;)Lxyj;

    .line 20
    .line 21
    .line 22
    return-object v1

    .line 23
    :pswitch_1
    check-cast p1, Lwys;

    .line 24
    .line 25
    invoke-virtual {p1}, Lwys;->g()Lwyx;

    .line 26
    .line 27
    .line 28
    move-result-object v1

    .line 29
    return-object v1

    .line 30
    :pswitch_2
    check-cast p1, Ltwi;

    .line 31
    .line 32
    new-instance v1, Ltzx;

    .line 33
    .line 34
    invoke-direct {v1, p1}, Ltzx;-><init>(Ltwi;)V

    .line 35
    .line 36
    .line 37
    return-object v1

    .line 38
    :pswitch_3
    check-cast p1, Lmfm;

    .line 39
    .line 40
    sget p0, Ltvf;->a:I

    .line 41
    .line 42
    if-eqz p1, :cond_1

    .line 43
    .line 44
    iget-object p0, p1, Lmfm;->a:Ljava/lang/String;

    .line 45
    .line 46
    invoke-static {p0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 47
    .line 48
    .line 49
    move-result p1

    .line 50
    if-nez p1, :cond_0

    .line 51
    .line 52
    new-instance v1, Ltve;

    .line 53
    .line 54
    invoke-direct {v1, p0}, Ltve;-><init>(Ljava/lang/String;)V

    .line 55
    .line 56
    .line 57
    return-object v1

    .line 58
    :cond_0
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 59
    .line 60
    const-string p1, "getZwiebackFuture: token=<empty>"

    .line 61
    .line 62
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 63
    .line 64
    .line 65
    throw p0

    .line 66
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 67
    .line 68
    const-string p1, "getZwiebackFuture: token=null"

    .line 69
    .line 70
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 71
    .line 72
    .line 73
    throw p0

    .line 74
    :pswitch_4
    check-cast p1, Ltth;

    .line 75
    .line 76
    sget-object p0, Lttq;->a:Lxhg;

    .line 77
    .line 78
    iget-object v1, p1, Ltth;->a:[B

    .line 79
    .line 80
    return-object v1

    .line 81
    :pswitch_5
    check-cast p1, Lkze;

    .line 82
    .line 83
    sget-object p0, Lkzj;->a:Lkzj;

    .line 84
    .line 85
    invoke-virtual {p0}, Laaxe;->n()Laawz;

    .line 86
    .line 87
    .line 88
    move-result-object p0

    .line 89
    iget-object p1, p1, Lkze;->b:Laaxu;

    .line 90
    .line 91
    invoke-static {p1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 92
    .line 93
    .line 94
    move-result-object p1

    .line 95
    new-instance v0, Ltcj;

    .line 96
    .line 97
    invoke-direct {v0, v2}, Ltcj;-><init>(I)V

    .line 98
    .line 99
    .line 100
    invoke-interface {p1, v0}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 101
    .line 102
    .line 103
    move-result-object p1

    .line 104
    sget-object v0, Lwwd;->a:Lj$/util/stream/Collector;

    .line 105
    .line 106
    invoke-interface {p1, v0}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 107
    .line 108
    .line 109
    move-result-object p1

    .line 110
    check-cast p1, Ljava/lang/Iterable;

    .line 111
    .line 112
    invoke-virtual {p0, p1}, Laawz;->ao(Ljava/lang/Iterable;)V

    .line 113
    .line 114
    .line 115
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 116
    .line 117
    .line 118
    move-result-object p0

    .line 119
    move-object v1, p0

    .line 120
    check-cast v1, Lkzj;

    .line 121
    .line 122
    return-object v1

    .line 123
    :pswitch_6
    check-cast p1, Ljava/lang/Void;

    .line 124
    .line 125
    sget-object p0, Lszy;->a:Lxhg;

    .line 126
    .line 127
    sget-object v1, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 128
    .line 129
    return-object v1

    .line 130
    :pswitch_7
    check-cast p1, Lkzv;

    .line 131
    .line 132
    sget-object p0, Lszy;->a:Lxhg;

    .line 133
    .line 134
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 135
    .line 136
    .line 137
    move-result-object v1

    .line 138
    return-object v1

    .line 139
    :pswitch_8
    check-cast p1, Lkzu;

    .line 140
    .line 141
    invoke-virtual {p1}, Laaxe;->q()Laawz;

    .line 142
    .line 143
    .line 144
    move-result-object p0

    .line 145
    iget p1, p1, Lkzu;->d:I

    .line 146
    .line 147
    add-int/2addr p1, v2

    .line 148
    invoke-virtual {p0}, Laawz;->O()V

    .line 149
    .line 150
    .line 151
    iget-object v0, p0, Laawz;->b:Laaxe;

    .line 152
    .line 153
    check-cast v0, Lkzu;

    .line 154
    .line 155
    iput p1, v0, Lkzu;->d:I

    .line 156
    .line 157
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 158
    .line 159
    .line 160
    move-result-object p0

    .line 161
    move-object v1, p0

    .line 162
    check-cast v1, Lkzu;

    .line 163
    .line 164
    return-object v1

    .line 165
    :pswitch_9
    check-cast p1, Lkzu;

    .line 166
    .line 167
    invoke-virtual {p1}, Laaxe;->q()Laawz;

    .line 168
    .line 169
    .line 170
    move-result-object p0

    .line 171
    iget p1, p1, Lkzu;->b:I

    .line 172
    .line 173
    add-int/2addr p1, v2

    .line 174
    invoke-virtual {p0}, Laawz;->O()V

    .line 175
    .line 176
    .line 177
    iget-object v0, p0, Laawz;->b:Laaxe;

    .line 178
    .line 179
    check-cast v0, Lkzu;

    .line 180
    .line 181
    iput p1, v0, Lkzu;->b:I

    .line 182
    .line 183
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 184
    .line 185
    .line 186
    move-result-object p0

    .line 187
    move-object v1, p0

    .line 188
    check-cast v1, Lkzu;

    .line 189
    .line 190
    return-object v1

    .line 191
    :pswitch_a
    check-cast p1, Lkzu;

    .line 192
    .line 193
    invoke-virtual {p1}, Laaxe;->q()Laawz;

    .line 194
    .line 195
    .line 196
    move-result-object p0

    .line 197
    invoke-virtual {p0}, Laawz;->O()V

    .line 198
    .line 199
    .line 200
    iget-object p1, p0, Laawz;->b:Laaxe;

    .line 201
    .line 202
    check-cast p1, Lkzu;

    .line 203
    .line 204
    iput-boolean v2, p1, Lkzu;->c:Z

    .line 205
    .line 206
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 207
    .line 208
    .line 209
    move-result-object p0

    .line 210
    move-object v1, p0

    .line 211
    check-cast v1, Lkzu;

    .line 212
    .line 213
    return-object v1

    .line 214
    :pswitch_b
    check-cast p1, Ljava/util/List;

    .line 215
    .line 216
    const-string p0, "actions"

    .line 217
    .line 218
    invoke-static {p1, p0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 219
    .line 220
    .line 221
    const-string p0, "<this>"

    .line 222
    .line 223
    invoke-static {p1, p0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 224
    .line 225
    .line 226
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 227
    .line 228
    .line 229
    move-result-object p0

    .line 230
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 231
    .line 232
    .line 233
    move-result p1

    .line 234
    if-eqz p1, :cond_6

    .line 235
    .line 236
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 237
    .line 238
    .line 239
    move-result-object p1

    .line 240
    invoke-static {p1}, Ley$$ExternalSyntheticApiModelOutline0;->m(Ljava/lang/Object;)Landroid/app/DirectAction;

    .line 241
    .line 242
    .line 243
    move-result-object p1

    .line 244
    invoke-static {p1}, Ley$$ExternalSyntheticApiModelOutline0;->m(Landroid/app/DirectAction;)Ljava/lang/String;

    .line 245
    .line 246
    .line 247
    move-result-object v0

    .line 248
    const-string v3, "app_action"

    .line 249
    .line 250
    invoke-static {v0, v3}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 251
    .line 252
    .line 253
    move-result v0

    .line 254
    if-eqz v0, :cond_5

    .line 255
    .line 256
    invoke-static {p1}, Ley$$ExternalSyntheticApiModelOutline0;->m(Landroid/app/DirectAction;)Landroid/os/Bundle;

    .line 257
    .line 258
    .line 259
    move-result-object p1

    .line 260
    if-eqz p1, :cond_2

    .line 261
    .line 262
    const-string v0, "metadata"

    .line 263
    .line 264
    invoke-virtual {p1, v0}, Landroid/os/Bundle;->getBundle(Ljava/lang/String;)Landroid/os/Bundle;

    .line 265
    .line 266
    .line 267
    move-result-object p1

    .line 268
    goto :goto_1

    .line 269
    :cond_2
    move-object p1, v1

    .line 270
    :goto_1
    if-eqz p1, :cond_4

    .line 271
    .line 272
    const-string p0, "app_action_metadata"

    .line 273
    .line 274
    sget-object v0, Lwoo;->a:Lwoo;

    .line 275
    .line 276
    :try_start_0
    invoke-virtual {p1, p0}, Landroid/os/Bundle;->getByteArray(Ljava/lang/String;)[B

    .line 277
    .line 278
    .line 279
    move-result-object p0

    .line 280
    invoke-interface {v0}, Laayi;->I()Laayo;

    .line 281
    .line 282
    .line 283
    move-result-object p1

    .line 284
    if-eqz p0, :cond_3

    .line 285
    .line 286
    invoke-interface {p1, p0}, Laayo;->f([B)Ljava/lang/Object;

    .line 287
    .line 288
    .line 289
    move-result-object v0
    :try_end_0
    .catch Laaya; {:try_start_0 .. :try_end_0} :catch_0

    .line 290
    :cond_3
    move-object v1, v0

    .line 291
    check-cast v1, Lwoo;

    .line 292
    .line 293
    const-string p0, "also(...)"

    .line 294
    .line 295
    invoke-static {v0, p0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 296
    .line 297
    .line 298
    return-object v1

    .line 299
    :catch_0
    move-exception p0

    .line 300
    new-instance p1, Lwon;

    .line 301
    .line 302
    invoke-virtual {p0}, Laaya;->getMessage()Ljava/lang/String;

    .line 303
    .line 304
    .line 305
    move-result-object v0

    .line 306
    new-array v1, v2, [Ljava/lang/Object;

    .line 307
    .line 308
    const/4 v2, 0x0

    .line 309
    aput-object v0, v1, v2

    .line 310
    .line 311
    const-string v0, "Fail to deserialize proto param: %s"

    .line 312
    .line 313
    invoke-static {v0, v1}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 314
    .line 315
    .line 316
    move-result-object v0

    .line 317
    invoke-direct {p1, v0, p0}, Lwon;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 318
    .line 319
    .line 320
    throw p1

    .line 321
    :cond_4
    sget-object p1, Lsqx;->a:Lxhg;

    .line 322
    .line 323
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 324
    .line 325
    .line 326
    move-result-object p1

    .line 327
    const/16 v0, 0x1c

    .line 328
    .line 329
    const-string v3, "AppActionsParser.kt"

    .line 330
    .line 331
    const-string v4, "com/google/android/libraries/inputmethod/voice/smartdictation/service/directactions/AppActionsParserKt"

    .line 332
    .line 333
    const-string v5, "parseAppActionsContext"

    .line 334
    .line 335
    invoke-interface {p1, v4, v5, v0, v3}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 336
    .line 337
    .line 338
    move-result-object p1

    .line 339
    check-cast p1, Lxhd;

    .line 340
    .line 341
    const-string v0, "Missing metadata Bundle in the DirectAction extras [SD]"

    .line 342
    .line 343
    invoke-interface {p1, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 344
    .line 345
    .line 346
    :cond_5
    goto :goto_0

    .line 347
    :cond_6
    sget-object v1, Lwoo;->a:Lwoo;

    .line 348
    .line 349
    const-string p0, "getDefaultInstance(...)"

    .line 350
    .line 351
    invoke-static {v1, p0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 352
    .line 353
    .line 354
    goto :goto_3

    .line 355
    :pswitch_c
    check-cast p1, Ltbq;

    .line 356
    .line 357
    invoke-static {p1}, Lj$/util/Optional;->of(Ljava/lang/Object;)Lj$/util/Optional;

    .line 358
    .line 359
    .line 360
    move-result-object v1

    .line 361
    goto :goto_3

    .line 362
    :pswitch_d
    check-cast p1, Ljava/util/List;

    .line 363
    .line 364
    invoke-interface {p1}, Ljava/util/List;->isEmpty()Z

    .line 365
    .line 366
    .line 367
    move-result p0

    .line 368
    if-nez p0, :cond_7

    .line 369
    .line 370
    new-instance p0, Lstd;

    .line 371
    .line 372
    sget-object v1, Lstm;->a:Lstm;

    .line 373
    .line 374
    invoke-direct {p0, v0, p1, v1}, Lstd;-><init>(ILjava/util/List;Lssx;)V

    .line 375
    .line 376
    .line 377
    invoke-static {p0}, Lj$/util/Optional;->of(Ljava/lang/Object;)Lj$/util/Optional;

    .line 378
    .line 379
    .line 380
    move-result-object v1

    .line 381
    goto :goto_3

    .line 382
    :cond_7
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 383
    .line 384
    .line 385
    move-result-object v1

    .line 386
    goto :goto_3

    .line 387
    :pswitch_e
    check-cast p1, Ljava/util/List;

    .line 388
    .line 389
    invoke-interface {p1}, Ljava/util/List;->isEmpty()Z

    .line 390
    .line 391
    .line 392
    move-result p0

    .line 393
    if-nez p0, :cond_8

    .line 394
    .line 395
    new-instance p0, Lstd;

    .line 396
    .line 397
    const/4 v0, 0x3

    .line 398
    sget-object v1, Lstm;->a:Lstm;

    .line 399
    .line 400
    invoke-direct {p0, v0, p1, v1}, Lstd;-><init>(ILjava/util/List;Lssx;)V

    .line 401
    .line 402
    .line 403
    invoke-static {p0}, Lj$/util/Optional;->of(Ljava/lang/Object;)Lj$/util/Optional;

    .line 404
    .line 405
    .line 406
    move-result-object v1

    .line 407
    goto :goto_3

    .line 408
    :cond_8
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 409
    .line 410
    .line 411
    move-result-object v1

    .line 412
    goto :goto_3

    .line 413
    :pswitch_f
    invoke-static {p1}, Lj$/util/Optional;->of(Ljava/lang/Object;)Lj$/util/Optional;

    .line 414
    .line 415
    .line 416
    move-result-object v1

    .line 417
    goto :goto_3

    .line 418
    :pswitch_10
    check-cast p1, Lsql;

    .line 419
    .line 420
    sget p0, Lsqo;->c:I

    .line 421
    .line 422
    goto :goto_3

    .line 423
    :pswitch_11
    check-cast p1, Labmw;

    .line 424
    .line 425
    new-instance p0, Lwys;

    .line 426
    .line 427
    invoke-direct {p0, v0}, Lwym;-><init>(I)V

    .line 428
    .line 429
    .line 430
    iget-object p1, p1, Labmw;->b:Laaxu;

    .line 431
    .line 432
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 433
    .line 434
    .line 435
    move-result-object p1

    .line 436
    :goto_2
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 437
    .line 438
    .line 439
    move-result v0

    .line 440
    if-eqz v0, :cond_9

    .line 441
    .line 442
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 443
    .line 444
    .line 445
    move-result-object v0

    .line 446
    check-cast v0, Labmy;

    .line 447
    .line 448
    iget-object v0, v0, Labmy;->c:Laaxu;

    .line 449
    .line 450
    invoke-virtual {p0, v0}, Lwys;->j(Ljava/lang/Iterable;)V

    .line 451
    .line 452
    .line 453
    goto :goto_2

    .line 454
    :cond_9
    invoke-virtual {p0}, Lwys;->g()Lwyx;

    .line 455
    .line 456
    .line 457
    move-result-object v1

    .line 458
    goto :goto_3

    .line 459
    :pswitch_12
    check-cast p1, Labmw;

    .line 460
    .line 461
    :cond_a
    :goto_3
    :pswitch_13
    return-object v1

    .line 462
    nop

    .line 463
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
        :pswitch_6
        :pswitch_5
        :pswitch_13
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method
