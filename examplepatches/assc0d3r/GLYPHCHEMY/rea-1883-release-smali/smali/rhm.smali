.class public final synthetic Lrhm;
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
    iput p1, p0, Lrhm;->$cid:I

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
    .locals 7

    .line 1
    iget p0, p0, Lrhm;->$cid:I

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    const-string v1, ""

    .line 5
    .line 6
    const/4 v2, 0x0

    .line 7
    packed-switch p0, :pswitch_data_0

    .line 8
    .line 9
    .line 10
    check-cast p1, Landroid/content/Context;

    .line 11
    .line 12
    invoke-static {p1}, Labvd;->a(Landroid/content/Context;)Ljava/lang/String;

    .line 13
    .line 14
    .line 15
    move-result-object v1

    .line 16
    return-object v1

    .line 17
    :pswitch_0
    check-cast p1, Landroid/content/Context;

    .line 18
    .line 19
    sget-object p0, Lvfa;->a:Lvev;

    .line 20
    .line 21
    return-object v1

    .line 22
    :pswitch_1
    check-cast p1, Ljava/lang/String;

    .line 23
    .line 24
    invoke-static {p1}, Ljava/lang/Integer;->parseInt(Ljava/lang/String;)I

    .line 25
    .line 26
    .line 27
    move-result p0

    .line 28
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 29
    .line 30
    .line 31
    move-result-object v1

    .line 32
    return-object v1

    .line 33
    :pswitch_2
    check-cast p1, Ljava/lang/RuntimeException;

    .line 34
    .line 35
    sget-object p0, Lusp;->a:Lxhg;

    .line 36
    .line 37
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 38
    .line 39
    .line 40
    move-result-object p0

    .line 41
    check-cast p0, Lxhd;

    .line 42
    .line 43
    invoke-interface {p0, p1}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 44
    .line 45
    .line 46
    move-result-object p0

    .line 47
    check-cast p0, Lxhd;

    .line 48
    .line 49
    const/16 p1, 0x196

    .line 50
    .line 51
    const-string v0, "MemoryMetricServiceImpl.java"

    .line 52
    .line 53
    const-string v1, "com/google/android/libraries/performance/primes/metrics/memory/MemoryMetricServiceImpl"

    .line 54
    .line 55
    const-string v3, "record"

    .line 56
    .line 57
    invoke-interface {p0, v1, v3, p1, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 58
    .line 59
    .line 60
    move-result-object p0

    .line 61
    check-cast p0, Lxhd;

    .line 62
    .line 63
    const-string p1, "Metric extension provider failed."

    .line 64
    .line 65
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 66
    .line 67
    .line 68
    goto/16 :goto_0

    .line 69
    .line 70
    :pswitch_3
    check-cast p1, Landroid/app/ActivityManager$RunningAppProcessInfo;

    .line 71
    .line 72
    iget-object p0, p1, Landroid/app/ActivityManager$RunningAppProcessInfo;->importanceReasonComponent:Landroid/content/ComponentName;

    .line 73
    .line 74
    invoke-static {p0}, Lwrk;->h(Ljava/lang/Object;)Lwrk;

    .line 75
    .line 76
    .line 77
    move-result-object v1

    .line 78
    return-object v1

    .line 79
    :pswitch_4
    check-cast p1, Ljava/io/File;

    .line 80
    .line 81
    invoke-virtual {p1}, Ljava/io/File;->getParentFile()Ljava/io/File;

    .line 82
    .line 83
    .line 84
    move-result-object p0

    .line 85
    if-eqz p0, :cond_8

    .line 86
    .line 87
    invoke-virtual {p0}, Ljava/io/File;->getName()Ljava/lang/String;

    .line 88
    .line 89
    .line 90
    move-result-object v1

    .line 91
    return-object v1

    .line 92
    :pswitch_5
    sget-object p0, Lulc;->a:Ljava/util/Set;

    .line 93
    .line 94
    if-eqz p1, :cond_8

    .line 95
    .line 96
    invoke-virtual {p1}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 97
    .line 98
    .line 99
    move-result-object v1

    .line 100
    return-object v1

    .line 101
    :pswitch_6
    check-cast p1, Lwrl;

    .line 102
    .line 103
    invoke-virtual {p1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 104
    .line 105
    .line 106
    iget-object v1, p1, Lwrl;->a:Ljava/lang/Object;

    .line 107
    .line 108
    return-object v1

    .line 109
    :pswitch_7
    check-cast p1, Lulo;

    .line 110
    .line 111
    if-eqz p1, :cond_0

    .line 112
    .line 113
    invoke-virtual {p1}, Lulo;->o()Lukd;

    .line 114
    .line 115
    .line 116
    move-result-object p0

    .line 117
    invoke-virtual {p0, v0}, Lukd;->e(Z)Ljava/lang/String;

    .line 118
    .line 119
    .line 120
    move-result-object v1

    .line 121
    return-object v1

    .line 122
    :cond_0
    const-string v1, "null"

    .line 123
    .line 124
    return-object v1

    .line 125
    :pswitch_8
    check-cast p1, Ljava/lang/Void;

    .line 126
    .line 127
    sget-boolean p0, Lubk;->a:Z

    .line 128
    .line 129
    sget-object v1, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 130
    .line 131
    return-object v1

    .line 132
    :pswitch_9
    move-object v6, p1

    .line 133
    check-cast v6, Ljava/lang/Throwable;

    .line 134
    .line 135
    sget-object p0, Ltip;->a:Lxhg;

    .line 136
    .line 137
    instance-of p0, v6, Ljava/util/concurrent/TimeoutException;

    .line 138
    .line 139
    const-string v5, "SbgChecker.java"

    .line 140
    .line 141
    if-eqz p0, :cond_1

    .line 142
    .line 143
    sget-object p0, Ltip;->a:Lxhg;

    .line 144
    .line 145
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 146
    .line 147
    .line 148
    move-result-object v0

    .line 149
    const-string v3, "wrapInNonPropagatingTimeoutWithCatch"

    .line 150
    .line 151
    const/16 v4, 0x1dc

    .line 152
    .line 153
    const-string v1, "Wrapped SbG availability check timed out. [SD]"

    .line 154
    .line 155
    const-string v2, "com/google/android/libraries/inputmethod/voice/smartdictation/service/sbg/SbgChecker"

    .line 156
    .line 157
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 158
    .line 159
    .line 160
    sget-object v1, Lkzh;->e:Lkzh;

    .line 161
    .line 162
    return-object v1

    .line 163
    :cond_1
    sget-object p0, Ltip;->a:Lxhg;

    .line 164
    .line 165
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 166
    .line 167
    .line 168
    move-result-object v0

    .line 169
    const-string v3, "wrapInNonPropagatingTimeoutWithCatch"

    .line 170
    .line 171
    const/16 v4, 0x1e0

    .line 172
    .line 173
    const-string v1, "Wrapped SbG availability check failed. [SD]"

    .line 174
    .line 175
    const-string v2, "com/google/android/libraries/inputmethod/voice/smartdictation/service/sbg/SbgChecker"

    .line 176
    .line 177
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 178
    .line 179
    .line 180
    sget-object v1, Lkzh;->g:Lkzh;

    .line 181
    .line 182
    return-object v1

    .line 183
    :pswitch_a
    check-cast p1, Lkzv;

    .line 184
    .line 185
    goto :goto_0

    .line 186
    :pswitch_b
    check-cast p1, Lkzu;

    .line 187
    .line 188
    invoke-virtual {p1}, Laaxe;->q()Laawz;

    .line 189
    .line 190
    .line 191
    move-result-object p0

    .line 192
    invoke-virtual {p0}, Laawz;->O()V

    .line 193
    .line 194
    .line 195
    iget-object p1, p0, Laawz;->b:Laaxe;

    .line 196
    .line 197
    check-cast p1, Lkzu;

    .line 198
    .line 199
    iput v0, p1, Lkzu;->d:I

    .line 200
    .line 201
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 202
    .line 203
    .line 204
    move-result-object p0

    .line 205
    move-object v1, p0

    .line 206
    check-cast v1, Lkzu;

    .line 207
    .line 208
    return-object v1

    .line 209
    :pswitch_c
    check-cast p1, Lsql;

    .line 210
    .line 211
    sget p0, Lsqo;->c:I

    .line 212
    .line 213
    iget p0, p1, Lsql;->b:I

    .line 214
    .line 215
    and-int/lit8 p0, p0, 0x1

    .line 216
    .line 217
    if-eqz p0, :cond_3

    .line 218
    .line 219
    iget-object p0, p1, Lsql;->e:Lsqk;

    .line 220
    .line 221
    if-nez p0, :cond_2

    .line 222
    .line 223
    sget-object p0, Lsqk;->a:Lsqk;

    .line 224
    .line 225
    :cond_2
    invoke-static {p0}, Lj$/util/Optional;->of(Ljava/lang/Object;)Lj$/util/Optional;

    .line 226
    .line 227
    .line 228
    move-result-object v1

    .line 229
    return-object v1

    .line 230
    :cond_3
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 231
    .line 232
    .line 233
    move-result-object v1

    .line 234
    return-object v1

    .line 235
    :pswitch_d
    check-cast p1, Ljava/lang/String;

    .line 236
    .line 237
    invoke-static {p1}, Lskz;->c(Ljava/lang/String;)Ljava/util/Locale;

    .line 238
    .line 239
    .line 240
    move-result-object v1

    .line 241
    return-object v1

    .line 242
    :pswitch_e
    move-object v1, p1

    .line 243
    check-cast v1, Lscn;

    .line 244
    .line 245
    return-object v1

    .line 246
    :pswitch_f
    check-cast p1, Lzma;

    .line 247
    .line 248
    sget-object p0, Lsay;->a:Lxhg;

    .line 249
    .line 250
    :goto_0
    move-object v1, v2

    .line 251
    return-object v1

    .line 252
    :pswitch_10
    check-cast p1, Lzma;

    .line 253
    .line 254
    const-string p0, "nebulae-lc-sideloaded-artifacts"

    .line 255
    .line 256
    invoke-static {p1, p0}, Lsay;->a(Lzma;Ljava/lang/String;)Ltwu;

    .line 257
    .line 258
    .line 259
    move-result-object v1

    .line 260
    return-object v1

    .line 261
    :pswitch_11
    check-cast p1, Lzlz;

    .line 262
    .line 263
    sget-object p0, Lsay;->a:Lxhg;

    .line 264
    .line 265
    sget-object p0, Ltwt;->a:Ltwt;

    .line 266
    .line 267
    invoke-virtual {p0}, Laaxe;->n()Laawz;

    .line 268
    .line 269
    .line 270
    move-result-object p0

    .line 271
    check-cast p0, Laaxb;

    .line 272
    .line 273
    iget-object v0, p1, Lzlz;->c:Ljava/lang/String;

    .line 274
    .line 275
    invoke-virtual {p0}, Laawz;->O()V

    .line 276
    .line 277
    .line 278
    iget-object v1, p0, Laaxb;->b:Laaxe;

    .line 279
    .line 280
    check-cast v1, Ltwt;

    .line 281
    .line 282
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 283
    .line 284
    .line 285
    iget v2, v1, Ltwt;->b:I

    .line 286
    .line 287
    or-int/lit8 v2, v2, 0x1

    .line 288
    .line 289
    iput v2, v1, Ltwt;->b:I

    .line 290
    .line 291
    iput-object v0, v1, Ltwt;->c:Ljava/lang/String;

    .line 292
    .line 293
    iget-object v0, p1, Lzlz;->f:Lzly;

    .line 294
    .line 295
    if-nez v0, :cond_4

    .line 296
    .line 297
    sget-object v0, Lzly;->a:Lzly;

    .line 298
    .line 299
    :cond_4
    iget-object v0, v0, Lzly;->c:Ljava/lang/String;

    .line 300
    .line 301
    invoke-virtual {p0}, Laawz;->O()V

    .line 302
    .line 303
    .line 304
    iget-object v1, p0, Laaxb;->b:Laaxe;

    .line 305
    .line 306
    check-cast v1, Ltwt;

    .line 307
    .line 308
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 309
    .line 310
    .line 311
    iget v2, v1, Ltwt;->b:I

    .line 312
    .line 313
    or-int/lit8 v2, v2, 0x10

    .line 314
    .line 315
    iput v2, v1, Ltwt;->b:I

    .line 316
    .line 317
    iput-object v0, v1, Ltwt;->g:Ljava/lang/String;

    .line 318
    .line 319
    iget-object v0, p1, Lzlz;->f:Lzly;

    .line 320
    .line 321
    if-nez v0, :cond_5

    .line 322
    .line 323
    sget-object v0, Lzly;->a:Lzly;

    .line 324
    .line 325
    :cond_5
    iget-object v0, v0, Lzly;->b:Ljava/lang/String;

    .line 326
    .line 327
    invoke-virtual {p0}, Laawz;->O()V

    .line 328
    .line 329
    .line 330
    iget-object v1, p0, Laaxb;->b:Laaxe;

    .line 331
    .line 332
    check-cast v1, Ltwt;

    .line 333
    .line 334
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 335
    .line 336
    .line 337
    iget v2, v1, Ltwt;->b:I

    .line 338
    .line 339
    or-int/lit8 v2, v2, 0x2

    .line 340
    .line 341
    iput v2, v1, Ltwt;->b:I

    .line 342
    .line 343
    iput-object v0, v1, Ltwt;->d:Ljava/lang/String;

    .line 344
    .line 345
    iget-object v0, p1, Lzlz;->f:Lzly;

    .line 346
    .line 347
    if-nez v0, :cond_6

    .line 348
    .line 349
    sget-object v0, Lzly;->a:Lzly;

    .line 350
    .line 351
    :cond_6
    iget v0, v0, Lzly;->d:I

    .line 352
    .line 353
    int-to-long v0, v0

    .line 354
    invoke-virtual {p0}, Laawz;->O()V

    .line 355
    .line 356
    .line 357
    iget-object v2, p0, Laaxb;->b:Laaxe;

    .line 358
    .line 359
    check-cast v2, Ltwt;

    .line 360
    .line 361
    iget v3, v2, Ltwt;->b:I

    .line 362
    .line 363
    or-int/lit8 v3, v3, 0x4

    .line 364
    .line 365
    iput v3, v2, Ltwt;->b:I

    .line 366
    .line 367
    iput-wide v0, v2, Ltwt;->e:J

    .line 368
    .line 369
    sget-object v0, Laavs;->a:Laavs;

    .line 370
    .line 371
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 372
    .line 373
    .line 374
    move-result-object v0

    .line 375
    invoke-virtual {v0}, Laawz;->O()V

    .line 376
    .line 377
    .line 378
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 379
    .line 380
    check-cast v1, Laavs;

    .line 381
    .line 382
    const-string v2, "type.googleapis.com/keyboard.nebulae.LocalComputationArtifacts"

    .line 383
    .line 384
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 385
    .line 386
    .line 387
    iput-object v2, v1, Laavs;->b:Ljava/lang/String;

    .line 388
    .line 389
    iget-object p1, p1, Lzlz;->f:Lzly;

    .line 390
    .line 391
    if-nez p1, :cond_7

    .line 392
    .line 393
    sget-object p1, Lzly;->a:Lzly;

    .line 394
    .line 395
    :cond_7
    invoke-virtual {p1}, Laavp;->h()Laawg;

    .line 396
    .line 397
    .line 398
    move-result-object p1

    .line 399
    invoke-virtual {v0}, Laawz;->O()V

    .line 400
    .line 401
    .line 402
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 403
    .line 404
    check-cast v1, Laavs;

    .line 405
    .line 406
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 407
    .line 408
    .line 409
    iput-object p1, v1, Laavs;->c:Laawg;

    .line 410
    .line 411
    invoke-virtual {p0}, Laawz;->O()V

    .line 412
    .line 413
    .line 414
    iget-object p1, p0, Laaxb;->b:Laaxe;

    .line 415
    .line 416
    check-cast p1, Ltwt;

    .line 417
    .line 418
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 419
    .line 420
    .line 421
    move-result-object v0

    .line 422
    check-cast v0, Laavs;

    .line 423
    .line 424
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 425
    .line 426
    .line 427
    iput-object v0, p1, Ltwt;->m:Laavs;

    .line 428
    .line 429
    iget v0, p1, Ltwt;->b:I

    .line 430
    .line 431
    or-int/lit16 v0, v0, 0x2000

    .line 432
    .line 433
    iput v0, p1, Ltwt;->b:I

    .line 434
    .line 435
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 436
    .line 437
    .line 438
    move-result-object p0

    .line 439
    move-object v1, p0

    .line 440
    check-cast v1, Ltwt;

    .line 441
    .line 442
    goto :goto_1

    .line 443
    :pswitch_12
    check-cast p1, Lpho;

    .line 444
    .line 445
    invoke-interface {p1}, Lpho;->i()Lskw;

    .line 446
    .line 447
    .line 448
    move-result-object v1

    .line 449
    goto :goto_1

    .line 450
    :pswitch_13
    check-cast p1, Lrhn;

    .line 451
    .line 452
    sget-object v1, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 453
    .line 454
    :cond_8
    :goto_1
    return-object v1

    .line 455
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
