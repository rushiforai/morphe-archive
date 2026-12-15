.class public final synthetic Lnwe;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/function/Consumer;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p3, p0, Lnwe;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lnwe;->a:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Lnwe;->b:Ljava/lang/Object;

    .line 9
    .line 10
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V
    .locals 0

    .line 11
    iput p3, p0, Lnwe;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lnwe;->b:Ljava/lang/Object;

    iput-object p2, p0, Lnwe;->a:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final accept(Ljava/lang/Object;)V
    .locals 11

    .line 1
    iget v0, p0, Lnwe;->$cid:I

    .line 2
    .line 3
    const-string v1, "OnDeviceScamScorer.java"

    .line 4
    .line 5
    const-string v2, "com/google/android/libraries/inputmethod/ondevicescam/OnDeviceScamScorer"

    .line 6
    .line 7
    const-string v3, "initializeInternal"

    .line 8
    .line 9
    const-string v4, "it"

    .line 10
    .line 11
    const/4 v5, 0x2

    .line 12
    const-string v6, "DelegatedPartitionLoader.java"

    .line 13
    .line 14
    const-string v7, "com/google/android/libraries/inputmethod/ondevicescam/DelegatedPartitionLoader"

    .line 15
    .line 16
    const/4 v8, 0x0

    .line 17
    const/4 v9, 0x1

    .line 18
    const/4 v10, 0x0

    .line 19
    packed-switch v0, :pswitch_data_0

    .line 20
    .line 21
    .line 22
    check-cast p1, Lwyx;

    .line 23
    .line 24
    sget-object p1, Lqrw;->a:Lxhg;

    .line 25
    .line 26
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 27
    .line 28
    .line 29
    move-result-object p1

    .line 30
    check-cast p1, Lxhd;

    .line 31
    .line 32
    const-string v0, "findMostSimilarInternal"

    .line 33
    .line 34
    const/16 v3, 0xae

    .line 35
    .line 36
    invoke-interface {p1, v2, v0, v3, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 37
    .line 38
    .line 39
    move-result-object p1

    .line 40
    check-cast p1, Lxhd;

    .line 41
    .line 42
    iget-object v0, p0, Lnwe;->b:Ljava/lang/Object;

    .line 43
    .line 44
    check-cast v0, Lqrw;

    .line 45
    .line 46
    iget-object v0, v0, Lqrw;->b:Lmph;

    .line 47
    .line 48
    iget-object p0, p0, Lnwe;->a:Ljava/lang/Object;

    .line 49
    .line 50
    invoke-interface {v0}, Lmph;->e()Lj$/time/Instant;

    .line 51
    .line 52
    .line 53
    move-result-object v0

    .line 54
    invoke-static {p0, v0}, Lj$/time/Duration;->between(Lj$/time/temporal/Temporal;Lj$/time/temporal/Temporal;)Lj$/time/Duration;

    .line 55
    .line 56
    .line 57
    move-result-object p0

    .line 58
    invoke-virtual {p0}, Lj$/time/Duration;->toMillis()J

    .line 59
    .line 60
    .line 61
    move-result-wide v0

    .line 62
    const-string p0, "Time used to findMostSimilar: %d"

    .line 63
    .line 64
    invoke-interface {p1, p0, v0, v1}, Lxhd;->v(Ljava/lang/String;J)V

    .line 65
    .line 66
    .line 67
    return-void

    .line 68
    :pswitch_0
    check-cast p1, Lqrv;

    .line 69
    .line 70
    sget-object p1, Lqrw;->a:Lxhg;

    .line 71
    .line 72
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 73
    .line 74
    .line 75
    move-result-object p1

    .line 76
    check-cast p1, Lxhd;

    .line 77
    .line 78
    const/16 v0, 0x4b

    .line 79
    .line 80
    invoke-interface {p1, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 81
    .line 82
    .line 83
    move-result-object p1

    .line 84
    check-cast p1, Lxhd;

    .line 85
    .line 86
    iget-object v0, p0, Lnwe;->b:Ljava/lang/Object;

    .line 87
    .line 88
    check-cast v0, Lqrw;

    .line 89
    .line 90
    iget-object v0, v0, Lqrw;->b:Lmph;

    .line 91
    .line 92
    iget-object p0, p0, Lnwe;->a:Ljava/lang/Object;

    .line 93
    .line 94
    invoke-interface {v0}, Lmph;->e()Lj$/time/Instant;

    .line 95
    .line 96
    .line 97
    move-result-object v0

    .line 98
    invoke-static {p0, v0}, Lj$/time/Duration;->between(Lj$/time/temporal/Temporal;Lj$/time/temporal/Temporal;)Lj$/time/Duration;

    .line 99
    .line 100
    .line 101
    move-result-object p0

    .line 102
    invoke-virtual {p0}, Lj$/time/Duration;->toMillis()J

    .line 103
    .line 104
    .line 105
    move-result-wide v0

    .line 106
    const-string p0, "Time used to initialize OnDeviceScamScorer: %d"

    .line 107
    .line 108
    invoke-interface {p1, p0, v0, v1}, Lxhd;->v(Ljava/lang/String;J)V

    .line 109
    .line 110
    .line 111
    return-void

    .line 112
    :pswitch_1
    check-cast p1, Ljava/lang/Void;

    .line 113
    .line 114
    sget-object p1, Lqro;->a:Lxhg;

    .line 115
    .line 116
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 117
    .line 118
    .line 119
    move-result-object p1

    .line 120
    check-cast p1, Lxhd;

    .line 121
    .line 122
    const-string v0, "maybePreloadPartitions"

    .line 123
    .line 124
    const/16 v1, 0xcc

    .line 125
    .line 126
    invoke-interface {p1, v7, v0, v1, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 127
    .line 128
    .line 129
    move-result-object p1

    .line 130
    check-cast p1, Lxhd;

    .line 131
    .line 132
    iget-object v0, p0, Lnwe;->b:Ljava/lang/Object;

    .line 133
    .line 134
    check-cast v0, Lqro;

    .line 135
    .line 136
    iget-object v1, v0, Lqro;->c:Lmph;

    .line 137
    .line 138
    iget-object p0, p0, Lnwe;->a:Ljava/lang/Object;

    .line 139
    .line 140
    invoke-interface {v1}, Lmph;->e()Lj$/time/Instant;

    .line 141
    .line 142
    .line 143
    move-result-object v1

    .line 144
    invoke-static {p0, v1}, Lj$/time/Duration;->between(Lj$/time/temporal/Temporal;Lj$/time/temporal/Temporal;)Lj$/time/Duration;

    .line 145
    .line 146
    .line 147
    move-result-object p0

    .line 148
    invoke-virtual {p0}, Lj$/time/Duration;->toMillis()J

    .line 149
    .line 150
    .line 151
    move-result-wide v1

    .line 152
    invoke-static {v1, v2}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 153
    .line 154
    .line 155
    move-result-object p0

    .line 156
    iget-object v0, v0, Lqro;->f:Lqrz;

    .line 157
    .line 158
    iget-object v1, v0, Lqrz;->a:Ljava/lang/String;

    .line 159
    .line 160
    iget-boolean v0, v0, Lqrz;->e:Z

    .line 161
    .line 162
    invoke-static {v0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 163
    .line 164
    .line 165
    move-result-object v0

    .line 166
    const-string v2, "%s: Time used to preload partitions: %d, in parallel: %s"

    .line 167
    .line 168
    invoke-interface {p1, v2, v1, p0, v0}, Lxhd;->O(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 169
    .line 170
    .line 171
    return-void

    .line 172
    :pswitch_2
    check-cast p1, Ljava/lang/Integer;

    .line 173
    .line 174
    iget-object v0, p0, Lnwe;->a:Ljava/lang/Object;

    .line 175
    .line 176
    check-cast v0, Lwze;

    .line 177
    .line 178
    invoke-virtual {v0, p1}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 179
    .line 180
    .line 181
    move-result-object v0

    .line 182
    if-eqz v0, :cond_7

    .line 183
    .line 184
    iget-object p0, p0, Lnwe;->b:Ljava/lang/Object;

    .line 185
    .line 186
    check-cast p0, Lwza;

    .line 187
    .line 188
    invoke-virtual {p0, p1, v0}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 189
    .line 190
    .line 191
    return-void

    .line 192
    :pswitch_3
    check-cast p1, Ljava/lang/Void;

    .line 193
    .line 194
    sget-object p1, Lqro;->a:Lxhg;

    .line 195
    .line 196
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 197
    .line 198
    .line 199
    move-result-object p1

    .line 200
    check-cast p1, Lxhd;

    .line 201
    .line 202
    const/16 v0, 0xde

    .line 203
    .line 204
    invoke-interface {p1, v7, v3, v0, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 205
    .line 206
    .line 207
    move-result-object p1

    .line 208
    check-cast p1, Lxhd;

    .line 209
    .line 210
    iget-object v0, p0, Lnwe;->b:Ljava/lang/Object;

    .line 211
    .line 212
    check-cast v0, Lqro;

    .line 213
    .line 214
    iget-object v1, v0, Lqro;->c:Lmph;

    .line 215
    .line 216
    iget-object p0, p0, Lnwe;->a:Ljava/lang/Object;

    .line 217
    .line 218
    invoke-interface {v1}, Lmph;->e()Lj$/time/Instant;

    .line 219
    .line 220
    .line 221
    move-result-object v1

    .line 222
    invoke-static {p0, v1}, Lj$/time/Duration;->between(Lj$/time/temporal/Temporal;Lj$/time/temporal/Temporal;)Lj$/time/Duration;

    .line 223
    .line 224
    .line 225
    move-result-object p0

    .line 226
    invoke-virtual {p0}, Lj$/time/Duration;->toMillis()J

    .line 227
    .line 228
    .line 229
    move-result-wide v1

    .line 230
    iget-object p0, v0, Lqro;->f:Lqrz;

    .line 231
    .line 232
    const-string v0, "%s: Time used to initialize GFV loader: %d"

    .line 233
    .line 234
    iget-object p0, p0, Lqrz;->a:Ljava/lang/String;

    .line 235
    .line 236
    invoke-interface {p1, v0, p0, v1, v2}, Lxhd;->H(Ljava/lang/String;Ljava/lang/Object;J)V

    .line 237
    .line 238
    .line 239
    return-void

    .line 240
    :pswitch_4
    check-cast p1, Ljava/lang/Void;

    .line 241
    .line 242
    sget-object p1, Lqro;->a:Lxhg;

    .line 243
    .line 244
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 245
    .line 246
    .line 247
    move-result-object p1

    .line 248
    check-cast p1, Lxhd;

    .line 249
    .line 250
    const-string v0, "initialize"

    .line 251
    .line 252
    const/16 v1, 0x10c

    .line 253
    .line 254
    invoke-interface {p1, v7, v0, v1, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 255
    .line 256
    .line 257
    move-result-object p1

    .line 258
    check-cast p1, Lxhd;

    .line 259
    .line 260
    iget-object v0, p0, Lnwe;->b:Ljava/lang/Object;

    .line 261
    .line 262
    check-cast v0, Lqro;

    .line 263
    .line 264
    iget-object v1, v0, Lqro;->c:Lmph;

    .line 265
    .line 266
    iget-object p0, p0, Lnwe;->a:Ljava/lang/Object;

    .line 267
    .line 268
    invoke-interface {v1}, Lmph;->e()Lj$/time/Instant;

    .line 269
    .line 270
    .line 271
    move-result-object v1

    .line 272
    invoke-static {p0, v1}, Lj$/time/Duration;->between(Lj$/time/temporal/Temporal;Lj$/time/temporal/Temporal;)Lj$/time/Duration;

    .line 273
    .line 274
    .line 275
    move-result-object p0

    .line 276
    invoke-virtual {p0}, Lj$/time/Duration;->toMillis()J

    .line 277
    .line 278
    .line 279
    move-result-wide v1

    .line 280
    invoke-static {v1, v2}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 281
    .line 282
    .line 283
    move-result-object p0

    .line 284
    iget-object v1, v0, Lqro;->e:Ljava/util/Map;

    .line 285
    .line 286
    invoke-interface {v1}, Ljava/util/Map;->size()I

    .line 287
    .line 288
    .line 289
    move-result v1

    .line 290
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 291
    .line 292
    .line 293
    move-result-object v1

    .line 294
    iget-object v0, v0, Lqro;->f:Lqrz;

    .line 295
    .line 296
    const-string v2, "%s: Time used to initialize in total: %d, load partitions count: %d"

    .line 297
    .line 298
    iget-object v0, v0, Lqrz;->a:Ljava/lang/String;

    .line 299
    .line 300
    invoke-interface {p1, v2, v0, p0, v1}, Lxhd;->O(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 301
    .line 302
    .line 303
    return-void

    .line 304
    :pswitch_5
    check-cast p1, Loyr;

    .line 305
    .line 306
    invoke-static {p1, v4}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 307
    .line 308
    .line 309
    iget-object p0, p0, Lnwe;->b:Ljava/lang/Object;

    .line 310
    .line 311
    check-cast p0, Landroid/view/View;

    .line 312
    .line 313
    invoke-static {p0, v10}, Lqqs;->d(Landroid/view/View;Z)V

    .line 314
    .line 315
    .line 316
    invoke-virtual {p0, v9}, Landroid/view/View;->setEnabled(Z)V

    .line 317
    .line 318
    .line 319
    return-void

    .line 320
    :pswitch_6
    check-cast p1, Loyr;

    .line 321
    .line 322
    iget-object p1, p0, Lnwe;->a:Ljava/lang/Object;

    .line 323
    .line 324
    invoke-interface {p1}, Ljava/lang/Runnable;->run()V

    .line 325
    .line 326
    .line 327
    iget-object p0, p0, Lnwe;->b:Ljava/lang/Object;

    .line 328
    .line 329
    check-cast p0, Lpdn;

    .line 330
    .line 331
    iput-object v8, p0, Lpdn;->c:Landroid/view/View;

    .line 332
    .line 333
    iput-object v8, p0, Lpdn;->b:Landroid/view/View;

    .line 334
    .line 335
    iput-object v8, p0, Lpdn;->e:Landroid/graphics/Matrix;

    .line 336
    .line 337
    return-void

    .line 338
    :pswitch_7
    check-cast p1, Lqnx;

    .line 339
    .line 340
    iget-object v0, p0, Lnwe;->a:Ljava/lang/Object;

    .line 341
    .line 342
    check-cast v0, Lows;

    .line 343
    .line 344
    iput-object v8, v0, Lows;->b:Lorm;

    .line 345
    .line 346
    invoke-static {p1}, Lpjh;->cm(Lqnx;)Z

    .line 347
    .line 348
    .line 349
    move-result v1

    .line 350
    iget-object p0, p0, Lnwe;->b:Ljava/lang/Object;

    .line 351
    .line 352
    if-nez v1, :cond_1

    .line 353
    .line 354
    iget-object v0, p1, Lqnx;->d:Ljava/lang/Exception;

    .line 355
    .line 356
    if-nez v0, :cond_0

    .line 357
    .line 358
    iget p1, p1, Lqnx;->b:I

    .line 359
    .line 360
    new-instance v0, Ljava/io/IOException;

    .line 361
    .line 362
    sget-object v1, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 363
    .line 364
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 365
    .line 366
    .line 367
    move-result-object p1

    .line 368
    new-array v2, v9, [Ljava/lang/Object;

    .line 369
    .line 370
    aput-object p1, v2, v10

    .line 371
    .line 372
    const-string p1, "Request failed with response code %d"

    .line 373
    .line 374
    invoke-static {v1, p1, v2}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 375
    .line 376
    .line 377
    move-result-object p1

    .line 378
    invoke-direct {v0, p1}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 379
    .line 380
    .line 381
    :cond_0
    invoke-interface {p0, v0}, Ldwj;->e(Ljava/lang/Exception;)V

    .line 382
    .line 383
    .line 384
    return-void

    .line 385
    :cond_1
    iget-object v0, v0, Lows;->a:Lwqz;

    .line 386
    .line 387
    iget-object p1, p1, Lqnx;->e:Laawg;

    .line 388
    .line 389
    invoke-virtual {p1}, Laawg;->j()Ljava/nio/ByteBuffer;

    .line 390
    .line 391
    .line 392
    move-result-object p1

    .line 393
    invoke-interface {v0, p1}, Lwqz;->apply(Ljava/lang/Object;)Ljava/lang/Object;

    .line 394
    .line 395
    .line 396
    move-result-object p1

    .line 397
    invoke-interface {p0, p1}, Ldwj;->b(Ljava/lang/Object;)V

    .line 398
    .line 399
    .line 400
    return-void

    .line 401
    :pswitch_8
    check-cast p1, Ljava/lang/Throwable;

    .line 402
    .line 403
    iget-object v0, p0, Lnwe;->a:Ljava/lang/Object;

    .line 404
    .line 405
    check-cast v0, Lows;

    .line 406
    .line 407
    iput-object v8, v0, Lows;->b:Lorm;

    .line 408
    .line 409
    instance-of v0, p1, Ljava/lang/Exception;

    .line 410
    .line 411
    iget-object p0, p0, Lnwe;->b:Ljava/lang/Object;

    .line 412
    .line 413
    if-eqz v0, :cond_2

    .line 414
    .line 415
    check-cast p1, Ljava/lang/Exception;

    .line 416
    .line 417
    invoke-interface {p0, p1}, Ldwj;->e(Ljava/lang/Exception;)V

    .line 418
    .line 419
    .line 420
    return-void

    .line 421
    :cond_2
    new-instance v0, Ljava/lang/RuntimeException;

    .line 422
    .line 423
    invoke-direct {v0, p1}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/Throwable;)V

    .line 424
    .line 425
    .line 426
    invoke-interface {p0, v0}, Ldwj;->e(Ljava/lang/Exception;)V

    .line 427
    .line 428
    .line 429
    return-void

    .line 430
    :pswitch_9
    invoke-static {p1}, Low$$ExternalSyntheticApiModelOutline1;->m(Ljava/lang/Object;)Landroid/view/inputmethod/TextBoundsInfoResult;

    .line 431
    .line 432
    .line 433
    move-result-object p1

    .line 434
    const-string v0, "result"

    .line 435
    .line 436
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 437
    .line 438
    .line 439
    invoke-static {p1}, Low$$ExternalSyntheticApiModelOutline1;->m(Landroid/view/inputmethod/TextBoundsInfoResult;)I

    .line 440
    .line 441
    .line 442
    move-result v0

    .line 443
    if-ne v0, v9, :cond_7

    .line 444
    .line 445
    invoke-static {p1}, Low$$ExternalSyntheticApiModelOutline1;->m(Landroid/view/inputmethod/TextBoundsInfoResult;)Landroid/view/inputmethod/TextBoundsInfo;

    .line 446
    .line 447
    .line 448
    move-result-object p1

    .line 449
    if-eqz p1, :cond_7

    .line 450
    .line 451
    iget-object v0, p0, Lnwe;->b:Ljava/lang/Object;

    .line 452
    .line 453
    new-instance v1, Landroid/graphics/Matrix;

    .line 454
    .line 455
    invoke-direct {v1}, Landroid/graphics/Matrix;-><init>()V

    .line 456
    .line 457
    .line 458
    invoke-static {p1, v1}, Low$$ExternalSyntheticApiModelOutline1;->m(Landroid/view/inputmethod/TextBoundsInfo;Landroid/graphics/Matrix;)V

    .line 459
    .line 460
    .line 461
    new-instance v2, Landroid/graphics/Matrix;

    .line 462
    .line 463
    invoke-direct {v2}, Landroid/graphics/Matrix;-><init>()V

    .line 464
    .line 465
    .line 466
    check-cast v0, Landroid/graphics/PointF;

    .line 467
    .line 468
    iget v3, v0, Landroid/graphics/PointF;->x:F

    .line 469
    .line 470
    iget v0, v0, Landroid/graphics/PointF;->y:F

    .line 471
    .line 472
    new-array v4, v5, [F

    .line 473
    .line 474
    aput v3, v4, v10

    .line 475
    .line 476
    aput v0, v4, v9

    .line 477
    .line 478
    invoke-virtual {v1, v2}, Landroid/graphics/Matrix;->invert(Landroid/graphics/Matrix;)Z

    .line 479
    .line 480
    .line 481
    move-result v0

    .line 482
    if-eqz v0, :cond_3

    .line 483
    .line 484
    invoke-virtual {v2, v4}, Landroid/graphics/Matrix;->mapPoints([F)V

    .line 485
    .line 486
    .line 487
    :cond_3
    aget v0, v4, v10

    .line 488
    .line 489
    aget v1, v4, v9

    .line 490
    .line 491
    invoke-static {p1, v0, v1}, Low$$ExternalSyntheticApiModelOutline1;->m(Landroid/view/inputmethod/TextBoundsInfo;FF)I

    .line 492
    .line 493
    .line 494
    move-result p1

    .line 495
    if-ltz p1, :cond_7

    .line 496
    .line 497
    iget-object p0, p0, Lnwe;->a:Ljava/lang/Object;

    .line 498
    .line 499
    check-cast p0, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;

    .line 500
    .line 501
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;->p:Lpfg;

    .line 502
    .line 503
    if-eqz p0, :cond_7

    .line 504
    .line 505
    invoke-interface {p0, p1, p1}, Lpfg;->F(II)V

    .line 506
    .line 507
    .line 508
    return-void

    .line 509
    :pswitch_a
    check-cast p1, Loyr;

    .line 510
    .line 511
    invoke-static {p1, v4}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 512
    .line 513
    .line 514
    iget-object p1, p0, Lnwe;->a:Ljava/lang/Object;

    .line 515
    .line 516
    iget-object p0, p0, Lnwe;->b:Ljava/lang/Object;

    .line 517
    .line 518
    check-cast p0, Loot;

    .line 519
    .line 520
    iget-object p0, p0, Loot;->h:Loki;

    .line 521
    .line 522
    invoke-virtual {p0}, Loki;->E()Lqxf;

    .line 523
    .line 524
    .line 525
    move-result-object p0

    .line 526
    check-cast p1, Landroid/view/View;

    .line 527
    .line 528
    invoke-interface {p0, p1, v8, v10}, Lqxf;->i(Landroid/view/View;Landroid/animation/Animator;Z)V

    .line 529
    .line 530
    .line 531
    return-void

    .line 532
    :pswitch_b
    check-cast p1, Ljava/lang/Boolean;

    .line 533
    .line 534
    iget-object v0, p0, Lnwe;->a:Ljava/lang/Object;

    .line 535
    .line 536
    check-cast v0, Lcom/google/android/material/button/MaterialButton;

    .line 537
    .line 538
    invoke-virtual {v0, v10}, Lcom/google/android/material/button/MaterialButton;->setVisibility(I)V

    .line 539
    .line 540
    .line 541
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 542
    .line 543
    .line 544
    move-result p1

    .line 545
    iget-object p0, p0, Lnwe;->b:Ljava/lang/Object;

    .line 546
    .line 547
    move-object v1, p0

    .line 548
    check-cast v1, Lnws;

    .line 549
    .line 550
    invoke-virtual {v1, p1}, Lnws;->d(Z)V

    .line 551
    .line 552
    .line 553
    new-instance p1, Lokr;

    .line 554
    .line 555
    new-instance v1, Lnwq;

    .line 556
    .line 557
    invoke-direct {v1, p0, v9}, Lnwq;-><init>(Ljava/lang/Object;I)V

    .line 558
    .line 559
    .line 560
    invoke-direct {p1, v1, v5}, Lokr;-><init>(Ljava/lang/Object;I)V

    .line 561
    .line 562
    .line 563
    invoke-virtual {v0, p1}, Lcom/google/android/material/button/MaterialButton;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 564
    .line 565
    .line 566
    return-void

    .line 567
    :pswitch_c
    check-cast p1, Lwyx;

    .line 568
    .line 569
    invoke-virtual {p1}, Lwyx;->isEmpty()Z

    .line 570
    .line 571
    .line 572
    move-result v0

    .line 573
    iget-object v1, p0, Lnwe;->b:Ljava/lang/Object;

    .line 574
    .line 575
    if-eqz v0, :cond_4

    .line 576
    .line 577
    check-cast v1, Lnwo;

    .line 578
    .line 579
    invoke-virtual {v1}, Lnwo;->g()V

    .line 580
    .line 581
    .line 582
    return-void

    .line 583
    :cond_4
    iget-object p0, p0, Lnwe;->a:Ljava/lang/Object;

    .line 584
    .line 585
    sget-object v0, Lnsu;->a:Lnsu;

    .line 586
    .line 587
    new-instance v0, Lnsu;

    .line 588
    .line 589
    sget-object v2, Lwpr;->a:Lwpr;

    .line 590
    .line 591
    invoke-static {p0}, Lwrk;->i(Ljava/lang/Object;)Lwrk;

    .line 592
    .line 593
    .line 594
    move-result-object p0

    .line 595
    const-string v3, ""

    .line 596
    .line 597
    invoke-direct {v0, v3, v2, v2, p0}, Lnsu;-><init>(Ljava/lang/String;Lwrk;Lwrk;Lwrk;)V

    .line 598
    .line 599
    .line 600
    new-instance p0, Lnsv;

    .line 601
    .line 602
    invoke-direct {p0, v0, p1, v2, v2}, Lnsv;-><init>(Lnsu;Lwyx;Lwrk;Lwrk;)V

    .line 603
    .line 604
    .line 605
    check-cast v1, Lnwo;

    .line 606
    .line 607
    iput-object v0, v1, Lnwo;->p:Lnsu;

    .line 608
    .line 609
    invoke-virtual {v1, p0}, Lnwo;->e(Lnsv;)V

    .line 610
    .line 611
    .line 612
    return-void

    .line 613
    :pswitch_d
    check-cast p1, Ljava/lang/Throwable;

    .line 614
    .line 615
    iget-object p1, p0, Lnwe;->a:Ljava/lang/Object;

    .line 616
    .line 617
    iget-object p0, p0, Lnwe;->b:Ljava/lang/Object;

    .line 618
    .line 619
    check-cast p0, Lnwo;

    .line 620
    .line 621
    invoke-virtual {p0, p1, v10}, Lnwo;->f(Ljava/lang/Object;Z)V

    .line 622
    .line 623
    .line 624
    return-void

    .line 625
    :pswitch_e
    check-cast p1, Ljava/lang/Boolean;

    .line 626
    .line 627
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 628
    .line 629
    .line 630
    move-result p1

    .line 631
    iget-object v0, p0, Lnwe;->a:Ljava/lang/Object;

    .line 632
    .line 633
    iget-object p0, p0, Lnwe;->b:Ljava/lang/Object;

    .line 634
    .line 635
    check-cast p0, Lnwo;

    .line 636
    .line 637
    invoke-virtual {p0, v0, p1}, Lnwo;->f(Ljava/lang/Object;Z)V

    .line 638
    .line 639
    .line 640
    return-void

    .line 641
    :pswitch_f
    check-cast p1, Ljava/lang/Throwable;

    .line 642
    .line 643
    iget-object v0, p0, Lnwe;->b:Ljava/lang/Object;

    .line 644
    .line 645
    new-instance v1, Lnwf;

    .line 646
    .line 647
    iget-object p0, p0, Lnwe;->a:Ljava/lang/Object;

    .line 648
    .line 649
    invoke-direct {v1, p0, p1, v0, v10}, Lnwf;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 650
    .line 651
    .line 652
    check-cast p0, Lnwi;

    .line 653
    .line 654
    iget-object p0, p0, Lnwi;->k:Lnxo;

    .line 655
    .line 656
    invoke-virtual {p0, v1}, Lnxo;->a(Ljava/lang/Runnable;)V

    .line 657
    .line 658
    .line 659
    return-void

    .line 660
    :pswitch_10
    sget-object v0, Lnwi;->a:Lxhg;

    .line 661
    .line 662
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 663
    .line 664
    .line 665
    move-result-object v0

    .line 666
    const/16 v5, 0x24a

    .line 667
    .line 668
    const-string v6, "ContentSuggestionConsumer.java"

    .line 669
    .line 670
    const-string v2, "Cancelled to check if emojiKitchenBrowseEntryPointEligible"

    .line 671
    .line 672
    const-string v3, "com/google/android/libraries/inputmethod/contentsuggestion/ui/ContentSuggestionConsumer"

    .line 673
    .line 674
    const-string v4, "showNonEmojiContextResults"

    .line 675
    .line 676
    move-object v1, p1

    .line 677
    invoke-static/range {v0 .. v6}, Ldkc;->h(Lxhu;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;)V

    .line 678
    .line 679
    .line 680
    iget-object p1, p0, Lnwe;->b:Ljava/lang/Object;

    .line 681
    .line 682
    iget-object p0, p0, Lnwe;->a:Ljava/lang/Object;

    .line 683
    .line 684
    check-cast p0, Lnwi;

    .line 685
    .line 686
    check-cast p1, Lnvx;

    .line 687
    .line 688
    invoke-virtual {p0, p1, v10}, Lnwi;->g(Lnvx;Z)V

    .line 689
    .line 690
    .line 691
    goto :goto_0

    .line 692
    :pswitch_11
    move-object v1, p1

    .line 693
    sget-object p1, Lnwi;->a:Lxhg;

    .line 694
    .line 695
    invoke-virtual {p1}, Lxgw;->c()Lxhu;

    .line 696
    .line 697
    .line 698
    move-result-object v0

    .line 699
    const/16 v5, 0x243

    .line 700
    .line 701
    const-string v6, "ContentSuggestionConsumer.java"

    .line 702
    .line 703
    const-string v2, "Failed to check if emojiKitchenBrowseEntryPointEligible"

    .line 704
    .line 705
    const-string v3, "com/google/android/libraries/inputmethod/contentsuggestion/ui/ContentSuggestionConsumer"

    .line 706
    .line 707
    const-string v4, "showNonEmojiContextResults"

    .line 708
    .line 709
    invoke-static/range {v0 .. v6}, Ldkc;->h(Lxhu;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;)V

    .line 710
    .line 711
    .line 712
    iget-object p1, p0, Lnwe;->b:Ljava/lang/Object;

    .line 713
    .line 714
    iget-object p0, p0, Lnwe;->a:Ljava/lang/Object;

    .line 715
    .line 716
    check-cast p0, Lnwi;

    .line 717
    .line 718
    check-cast p1, Lnvx;

    .line 719
    .line 720
    invoke-virtual {p0, p1, v10}, Lnwi;->g(Lnvx;Z)V

    .line 721
    .line 722
    .line 723
    goto :goto_0

    .line 724
    :pswitch_12
    move-object v6, p1

    .line 725
    check-cast v6, Ljava/lang/Throwable;

    .line 726
    .line 727
    instance-of p1, v6, Lnvi;

    .line 728
    .line 729
    iget-object p0, p0, Lnwe;->a:Ljava/lang/Object;

    .line 730
    .line 731
    if-eqz p1, :cond_6

    .line 732
    .line 733
    check-cast p0, Lnvk;

    .line 734
    .line 735
    iget-object p1, p0, Lnvk;->d:Lnwj;

    .line 736
    .line 737
    iget-object p1, p1, Lnwj;->a:Lnwn;

    .line 738
    .line 739
    if-eqz p1, :cond_5

    .line 740
    .line 741
    sget-object v0, Lxuf;->d:Lxuf;

    .line 742
    .line 743
    invoke-interface {p1, v0}, Lnwn;->a(Lxuf;)V

    .line 744
    .line 745
    .line 746
    :cond_5
    sget-object p1, Lnsu;->a:Lnsu;

    .line 747
    .line 748
    iput-object p1, p0, Lnvk;->b:Lnsu;

    .line 749
    .line 750
    goto :goto_0

    .line 751
    :cond_6
    sget-object p1, Lnvk;->a:Lxhg;

    .line 752
    .line 753
    invoke-virtual {p1}, Lxgw;->c()Lxhu;

    .line 754
    .line 755
    .line 756
    move-result-object v0

    .line 757
    const/16 v4, 0x59

    .line 758
    .line 759
    const-string v5, "ContentSuggestionProvider.java"

    .line 760
    .line 761
    const-string v1, "Fail to fetch content for content suggestion with Throwable"

    .line 762
    .line 763
    const-string v2, "com/google/android/libraries/inputmethod/contentsuggestion/data/ContentSuggestionProvider"

    .line 764
    .line 765
    const-string v3, "tryFetchContentSuggestions"

    .line 766
    .line 767
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 768
    .line 769
    .line 770
    sget-object p1, Lnsu;->a:Lnsu;

    .line 771
    .line 772
    check-cast p0, Lnvk;

    .line 773
    .line 774
    iput-object p1, p0, Lnvk;->b:Lnsu;

    .line 775
    .line 776
    iget-object p0, p0, Lnvk;->d:Lnwj;

    .line 777
    .line 778
    iget-object p0, p0, Lnwj;->a:Lnwn;

    .line 779
    .line 780
    if-eqz p0, :cond_7

    .line 781
    .line 782
    sget-object p1, Lxuf;->e:Lxuf;

    .line 783
    .line 784
    invoke-interface {p0, p1}, Lnwn;->a(Lxuf;)V

    .line 785
    .line 786
    .line 787
    goto :goto_0

    .line 788
    :pswitch_13
    check-cast p1, Ljava/lang/Boolean;

    .line 789
    .line 790
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 791
    .line 792
    .line 793
    move-result p1

    .line 794
    iget-object v0, p0, Lnwe;->b:Ljava/lang/Object;

    .line 795
    .line 796
    iget-object p0, p0, Lnwe;->a:Ljava/lang/Object;

    .line 797
    .line 798
    check-cast p0, Lnwi;

    .line 799
    .line 800
    check-cast v0, Lnvx;

    .line 801
    .line 802
    invoke-virtual {p0, v0, p1}, Lnwi;->g(Lnvx;Z)V

    .line 803
    .line 804
    .line 805
    :cond_7
    :goto_0
    return-void

    .line 806
    nop

    .line 807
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

.method public final synthetic andThen(Ljava/util/function/Consumer;)Ljava/util/function/Consumer;
    .locals 1

    .line 1
    iget v0, p0, Lnwe;->$cid:I

    .line 2
    .line 3
    packed-switch v0, :pswitch_data_0

    .line 4
    .line 5
    .line 6
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    goto :goto_0

    .line 11
    :pswitch_0
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    goto :goto_0

    .line 16
    :pswitch_1
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    goto :goto_0

    .line 21
    :pswitch_2
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    goto :goto_0

    .line 26
    :pswitch_3
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    goto :goto_0

    .line 31
    :pswitch_4
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    goto :goto_0

    .line 36
    :pswitch_5
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    goto :goto_0

    .line 41
    :pswitch_6
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 42
    .line 43
    .line 44
    move-result-object p0

    .line 45
    goto :goto_0

    .line 46
    :pswitch_7
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 47
    .line 48
    .line 49
    move-result-object p0

    .line 50
    goto :goto_0

    .line 51
    :pswitch_8
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 52
    .line 53
    .line 54
    move-result-object p0

    .line 55
    goto :goto_0

    .line 56
    :pswitch_9
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 57
    .line 58
    .line 59
    move-result-object p0

    .line 60
    goto :goto_0

    .line 61
    :pswitch_a
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 62
    .line 63
    .line 64
    move-result-object p0

    .line 65
    goto :goto_0

    .line 66
    :pswitch_b
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 67
    .line 68
    .line 69
    move-result-object p0

    .line 70
    goto :goto_0

    .line 71
    :pswitch_c
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 72
    .line 73
    .line 74
    move-result-object p0

    .line 75
    goto :goto_0

    .line 76
    :pswitch_d
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 77
    .line 78
    .line 79
    move-result-object p0

    .line 80
    goto :goto_0

    .line 81
    :pswitch_e
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 82
    .line 83
    .line 84
    move-result-object p0

    .line 85
    goto :goto_0

    .line 86
    :pswitch_f
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 87
    .line 88
    .line 89
    move-result-object p0

    .line 90
    goto :goto_0

    .line 91
    :pswitch_10
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 92
    .line 93
    .line 94
    move-result-object p0

    .line 95
    goto :goto_0

    .line 96
    :pswitch_11
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 97
    .line 98
    .line 99
    move-result-object p0

    .line 100
    goto :goto_0

    .line 101
    :pswitch_12
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 102
    .line 103
    .line 104
    move-result-object p0

    .line 105
    goto :goto_0

    .line 106
    :pswitch_13
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 107
    .line 108
    .line 109
    move-result-object p0

    .line 110
    :goto_0
    return-object p0

    .line 111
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
