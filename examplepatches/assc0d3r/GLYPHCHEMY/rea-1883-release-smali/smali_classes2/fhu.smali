.class public final synthetic Lfhu;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lbms;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:I


# direct methods
.method public synthetic constructor <init>(II)V
    .locals 0

    .line 1
    iput p2, p0, Lfhu;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput p1, p0, Lfhu;->a:I

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 7

    .line 1
    iget v0, p0, Lfhu;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 5
    .line 6
    .line 7
    move-result-object v1

    .line 8
    const-string v2, "AgenticDictationOnboardingProtoStore.java"

    .line 9
    .line 10
    const-string v3, "com/google/android/apps/inputmethod/libs/agenticdictation/AgenticDictationOnboardingProtoStore"

    .line 11
    .line 12
    packed-switch v0, :pswitch_data_0

    .line 13
    .line 14
    .line 15
    check-cast p1, Loul;

    .line 16
    .line 17
    invoke-virtual {p1}, Laaxe;->q()Laawz;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    iget-object p1, p1, Loul;->b:Laayf;

    .line 22
    .line 23
    invoke-static {p1}, Lj$/util/DesugarCollections;->unmodifiableMap(Ljava/util/Map;)Ljava/util/Map;

    .line 24
    .line 25
    .line 26
    move-result-object p1

    .line 27
    iget p0, p0, Lfhu;->a:I

    .line 28
    .line 29
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 30
    .line 31
    .line 32
    move-result-object p0

    .line 33
    invoke-static {p1, p0, v1}, Lj$/util/Map$-EL;->getOrDefault(Ljava/util/Map;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 34
    .line 35
    .line 36
    move-result-object p1

    .line 37
    check-cast p1, Ljava/lang/Integer;

    .line 38
    .line 39
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 40
    .line 41
    .line 42
    move-result p1

    .line 43
    add-int/lit8 p1, p1, 0x1

    .line 44
    .line 45
    invoke-virtual {v0}, Laawz;->O()V

    .line 46
    .line 47
    .line 48
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 49
    .line 50
    check-cast v1, Loul;

    .line 51
    .line 52
    iget-object v2, v1, Loul;->b:Laayf;

    .line 53
    .line 54
    iget-boolean v3, v2, Laayf;->b:Z

    .line 55
    .line 56
    if-nez v3, :cond_2

    .line 57
    .line 58
    invoke-virtual {v2}, Laayf;->a()Laayf;

    .line 59
    .line 60
    .line 61
    move-result-object v2

    .line 62
    iput-object v2, v1, Loul;->b:Laayf;

    .line 63
    .line 64
    goto/16 :goto_0

    .line 65
    .line 66
    :pswitch_0
    check-cast p1, Loul;

    .line 67
    .line 68
    invoke-virtual {p1}, Laaxe;->q()Laawz;

    .line 69
    .line 70
    .line 71
    move-result-object v0

    .line 72
    iget-object p1, p1, Loul;->c:Laayf;

    .line 73
    .line 74
    invoke-static {p1}, Lj$/util/DesugarCollections;->unmodifiableMap(Ljava/util/Map;)Ljava/util/Map;

    .line 75
    .line 76
    .line 77
    move-result-object p1

    .line 78
    iget p0, p0, Lfhu;->a:I

    .line 79
    .line 80
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 81
    .line 82
    .line 83
    move-result-object p0

    .line 84
    invoke-static {p1, p0, v1}, Lj$/util/Map$-EL;->getOrDefault(Ljava/util/Map;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 85
    .line 86
    .line 87
    move-result-object p1

    .line 88
    check-cast p1, Ljava/lang/Integer;

    .line 89
    .line 90
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 91
    .line 92
    .line 93
    move-result p1

    .line 94
    add-int/lit8 p1, p1, 0x1

    .line 95
    .line 96
    invoke-virtual {v0}, Laawz;->O()V

    .line 97
    .line 98
    .line 99
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 100
    .line 101
    check-cast v1, Loul;

    .line 102
    .line 103
    iget-object v2, v1, Loul;->c:Laayf;

    .line 104
    .line 105
    iget-boolean v3, v2, Laayf;->b:Z

    .line 106
    .line 107
    if-nez v3, :cond_0

    .line 108
    .line 109
    invoke-virtual {v2}, Laayf;->a()Laayf;

    .line 110
    .line 111
    .line 112
    move-result-object v2

    .line 113
    iput-object v2, v1, Loul;->c:Laayf;

    .line 114
    .line 115
    :cond_0
    iget-object v1, v1, Loul;->c:Laayf;

    .line 116
    .line 117
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 118
    .line 119
    .line 120
    move-result-object p1

    .line 121
    invoke-interface {v1, p0, p1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 122
    .line 123
    .line 124
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 125
    .line 126
    .line 127
    move-result-object p0

    .line 128
    check-cast p0, Loul;

    .line 129
    .line 130
    return-object p0

    .line 131
    :pswitch_1
    check-cast p1, Lndg;

    .line 132
    .line 133
    iget-object v0, p1, Lndg;->c:Laayf;

    .line 134
    .line 135
    invoke-static {v0}, Lj$/util/DesugarCollections;->unmodifiableMap(Ljava/util/Map;)Ljava/util/Map;

    .line 136
    .line 137
    .line 138
    move-result-object v0

    .line 139
    iget p0, p0, Lfhu;->a:I

    .line 140
    .line 141
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 142
    .line 143
    .line 144
    move-result-object v4

    .line 145
    invoke-static {v0, v4, v1}, Lj$/util/Map$-EL;->getOrDefault(Ljava/util/Map;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 146
    .line 147
    .line 148
    move-result-object v0

    .line 149
    check-cast v0, Ljava/lang/Integer;

    .line 150
    .line 151
    invoke-virtual {v0}, Ljava/lang/Integer;->intValue()I

    .line 152
    .line 153
    .line 154
    move-result v0

    .line 155
    add-int/lit8 v0, v0, 0x1

    .line 156
    .line 157
    sget-object v1, Lfhx;->a:Lxhg;

    .line 158
    .line 159
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 160
    .line 161
    .line 162
    move-result-object v1

    .line 163
    check-cast v1, Lxhd;

    .line 164
    .line 165
    const-string v5, "recordOnboardingShown"

    .line 166
    .line 167
    const/16 v6, 0x5c

    .line 168
    .line 169
    invoke-interface {v1, v3, v5, v6, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 170
    .line 171
    .line 172
    move-result-object v1

    .line 173
    check-cast v1, Lxhd;

    .line 174
    .line 175
    const-string v2, "recordOnboardingShown: version=%d, newCount=%d"

    .line 176
    .line 177
    invoke-interface {v1, v2, p0, v0}, Lxhd;->z(Ljava/lang/String;II)V

    .line 178
    .line 179
    .line 180
    invoke-virtual {p1}, Laaxe;->q()Laawz;

    .line 181
    .line 182
    .line 183
    move-result-object p0

    .line 184
    invoke-virtual {p0}, Laawz;->O()V

    .line 185
    .line 186
    .line 187
    iget-object p1, p0, Laawz;->b:Laaxe;

    .line 188
    .line 189
    check-cast p1, Lndg;

    .line 190
    .line 191
    invoke-virtual {p1}, Lndg;->f()Laayf;

    .line 192
    .line 193
    .line 194
    move-result-object p1

    .line 195
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 196
    .line 197
    .line 198
    move-result-object v0

    .line 199
    invoke-interface {p1, v4, v0}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 200
    .line 201
    .line 202
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 203
    .line 204
    .line 205
    move-result-object p0

    .line 206
    check-cast p0, Lndg;

    .line 207
    .line 208
    return-object p0

    .line 209
    :pswitch_2
    check-cast p1, Lndg;

    .line 210
    .line 211
    iget p0, p0, Lfhu;->a:I

    .line 212
    .line 213
    invoke-static {p1, p0}, Lfhx;->a(Lndg;I)I

    .line 214
    .line 215
    .line 216
    move-result v0

    .line 217
    add-int/lit8 v0, v0, 0x1

    .line 218
    .line 219
    sget-object v1, Lfhx;->a:Lxhg;

    .line 220
    .line 221
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 222
    .line 223
    .line 224
    move-result-object v1

    .line 225
    check-cast v1, Lxhd;

    .line 226
    .line 227
    const-string v4, "recordOnboardingDismissed"

    .line 228
    .line 229
    const/16 v5, 0x6e

    .line 230
    .line 231
    invoke-interface {v1, v3, v4, v5, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 232
    .line 233
    .line 234
    move-result-object v1

    .line 235
    check-cast v1, Lxhd;

    .line 236
    .line 237
    const-string v2, "recordOnboardingDismissed: version=%d, newCount=%d"

    .line 238
    .line 239
    invoke-interface {v1, v2, p0, v0}, Lxhd;->z(Ljava/lang/String;II)V

    .line 240
    .line 241
    .line 242
    invoke-virtual {p1}, Laaxe;->q()Laawz;

    .line 243
    .line 244
    .line 245
    move-result-object p1

    .line 246
    invoke-virtual {p1}, Laawz;->O()V

    .line 247
    .line 248
    .line 249
    iget-object v1, p1, Laawz;->b:Laaxe;

    .line 250
    .line 251
    check-cast v1, Lndg;

    .line 252
    .line 253
    invoke-virtual {v1}, Lndg;->e()Laayf;

    .line 254
    .line 255
    .line 256
    move-result-object v1

    .line 257
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 258
    .line 259
    .line 260
    move-result-object p0

    .line 261
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 262
    .line 263
    .line 264
    move-result-object v0

    .line 265
    invoke-interface {v1, p0, v0}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 266
    .line 267
    .line 268
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 269
    .line 270
    .line 271
    move-result-object p0

    .line 272
    check-cast p0, Lndg;

    .line 273
    .line 274
    return-object p0

    .line 275
    :pswitch_3
    check-cast p1, Lndg;

    .line 276
    .line 277
    sget-object v0, Lfhx;->a:Lxhg;

    .line 278
    .line 279
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 280
    .line 281
    .line 282
    move-result-object v0

    .line 283
    check-cast v0, Lxhd;

    .line 284
    .line 285
    const-string v1, "recordOnboardingCompleted"

    .line 286
    .line 287
    const/16 v4, 0x4d

    .line 288
    .line 289
    invoke-interface {v0, v3, v1, v4, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 290
    .line 291
    .line 292
    move-result-object v0

    .line 293
    check-cast v0, Lxhd;

    .line 294
    .line 295
    iget p0, p0, Lfhu;->a:I

    .line 296
    .line 297
    const-string v1, "recordOnboardingCompleted: version=%d"

    .line 298
    .line 299
    invoke-interface {v0, v1, p0}, Lxhd;->u(Ljava/lang/String;I)V

    .line 300
    .line 301
    .line 302
    invoke-virtual {p1}, Laaxe;->q()Laawz;

    .line 303
    .line 304
    .line 305
    move-result-object p1

    .line 306
    invoke-virtual {p1}, Laawz;->O()V

    .line 307
    .line 308
    .line 309
    iget-object v0, p1, Laawz;->b:Laaxe;

    .line 310
    .line 311
    check-cast v0, Lndg;

    .line 312
    .line 313
    invoke-virtual {v0}, Lndg;->b()Laayf;

    .line 314
    .line 315
    .line 316
    move-result-object v0

    .line 317
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 318
    .line 319
    .line 320
    move-result-object p0

    .line 321
    sget-object v1, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 322
    .line 323
    invoke-interface {v0, p0, v1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 324
    .line 325
    .line 326
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 327
    .line 328
    .line 329
    move-result-object p0

    .line 330
    check-cast p0, Lndg;

    .line 331
    .line 332
    return-object p0

    .line 333
    :pswitch_4
    check-cast p1, Lndg;

    .line 334
    .line 335
    iget-object v0, p1, Lndg;->g:Laayf;

    .line 336
    .line 337
    invoke-static {v0}, Lj$/util/DesugarCollections;->unmodifiableMap(Ljava/util/Map;)Ljava/util/Map;

    .line 338
    .line 339
    .line 340
    move-result-object v0

    .line 341
    iget p0, p0, Lfhu;->a:I

    .line 342
    .line 343
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 344
    .line 345
    .line 346
    move-result-object v4

    .line 347
    invoke-static {v0, v4, v1}, Lj$/util/Map$-EL;->getOrDefault(Ljava/util/Map;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 348
    .line 349
    .line 350
    move-result-object v0

    .line 351
    check-cast v0, Ljava/lang/Integer;

    .line 352
    .line 353
    invoke-virtual {v0}, Ljava/lang/Integer;->intValue()I

    .line 354
    .line 355
    .line 356
    move-result v0

    .line 357
    add-int/lit8 v0, v0, 0x1

    .line 358
    .line 359
    sget-object v1, Lfhx;->a:Lxhg;

    .line 360
    .line 361
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 362
    .line 363
    .line 364
    move-result-object v1

    .line 365
    check-cast v1, Lxhd;

    .line 366
    .line 367
    const-string v5, "recordPromoBannerShown"

    .line 368
    .line 369
    const/16 v6, 0x98

    .line 370
    .line 371
    invoke-interface {v1, v3, v5, v6, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 372
    .line 373
    .line 374
    move-result-object v1

    .line 375
    check-cast v1, Lxhd;

    .line 376
    .line 377
    const-string v2, "recordPromoBannerShown: version=%d, newCount=%d"

    .line 378
    .line 379
    invoke-interface {v1, v2, p0, v0}, Lxhd;->z(Ljava/lang/String;II)V

    .line 380
    .line 381
    .line 382
    invoke-virtual {p1}, Laaxe;->q()Laawz;

    .line 383
    .line 384
    .line 385
    move-result-object p0

    .line 386
    invoke-virtual {p0}, Laawz;->O()V

    .line 387
    .line 388
    .line 389
    iget-object p1, p0, Laawz;->b:Laaxe;

    .line 390
    .line 391
    check-cast p1, Lndg;

    .line 392
    .line 393
    invoke-virtual {p1}, Lndg;->d()Laayf;

    .line 394
    .line 395
    .line 396
    move-result-object p1

    .line 397
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 398
    .line 399
    .line 400
    move-result-object v0

    .line 401
    invoke-interface {p1, v4, v0}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 402
    .line 403
    .line 404
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 405
    .line 406
    .line 407
    move-result-object p0

    .line 408
    check-cast p0, Lndg;

    .line 409
    .line 410
    return-object p0

    .line 411
    :pswitch_5
    check-cast p1, Lndg;

    .line 412
    .line 413
    sget-object v0, Lfhx;->a:Lxhg;

    .line 414
    .line 415
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 416
    .line 417
    .line 418
    move-result-object v0

    .line 419
    check-cast v0, Lxhd;

    .line 420
    .line 421
    const-string v1, "recordPromoBannerAccepted"

    .line 422
    .line 423
    const/16 v4, 0xa7

    .line 424
    .line 425
    invoke-interface {v0, v3, v1, v4, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 426
    .line 427
    .line 428
    move-result-object v0

    .line 429
    check-cast v0, Lxhd;

    .line 430
    .line 431
    iget p0, p0, Lfhu;->a:I

    .line 432
    .line 433
    const-string v1, "recordPromoBannerAccepted: version=%d"

    .line 434
    .line 435
    invoke-interface {v0, v1, p0}, Lxhd;->u(Ljava/lang/String;I)V

    .line 436
    .line 437
    .line 438
    invoke-virtual {p1}, Laaxe;->q()Laawz;

    .line 439
    .line 440
    .line 441
    move-result-object p1

    .line 442
    invoke-virtual {p1}, Laawz;->O()V

    .line 443
    .line 444
    .line 445
    iget-object v0, p1, Laawz;->b:Laaxe;

    .line 446
    .line 447
    check-cast v0, Lndg;

    .line 448
    .line 449
    invoke-virtual {v0}, Lndg;->c()Laayf;

    .line 450
    .line 451
    .line 452
    move-result-object v0

    .line 453
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 454
    .line 455
    .line 456
    move-result-object p0

    .line 457
    sget-object v1, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 458
    .line 459
    invoke-interface {v0, p0, v1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 460
    .line 461
    .line 462
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 463
    .line 464
    .line 465
    move-result-object p0

    .line 466
    check-cast p0, Lndg;

    .line 467
    .line 468
    goto :goto_1

    .line 469
    :pswitch_6
    check-cast p1, Lndg;

    .line 470
    .line 471
    iget-object v0, p1, Lndg;->h:Laayf;

    .line 472
    .line 473
    invoke-static {v0}, Lj$/util/DesugarCollections;->unmodifiableMap(Ljava/util/Map;)Ljava/util/Map;

    .line 474
    .line 475
    .line 476
    move-result-object v0

    .line 477
    iget p0, p0, Lfhu;->a:I

    .line 478
    .line 479
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 480
    .line 481
    .line 482
    move-result-object v4

    .line 483
    invoke-static {v0, v4, v1}, Lj$/util/Map$-EL;->getOrDefault(Ljava/util/Map;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 484
    .line 485
    .line 486
    move-result-object v0

    .line 487
    check-cast v0, Ljava/lang/Integer;

    .line 488
    .line 489
    invoke-virtual {v0}, Ljava/lang/Integer;->intValue()I

    .line 490
    .line 491
    .line 492
    move-result v0

    .line 493
    add-int/lit8 v0, v0, 0x1

    .line 494
    .line 495
    sget-object v1, Lfhx;->a:Lxhg;

    .line 496
    .line 497
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 498
    .line 499
    .line 500
    move-result-object v1

    .line 501
    check-cast v1, Lxhd;

    .line 502
    .line 503
    const-string v5, "recordEditsInSituEduShown"

    .line 504
    .line 505
    const/16 v6, 0xe3

    .line 506
    .line 507
    invoke-interface {v1, v3, v5, v6, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 508
    .line 509
    .line 510
    move-result-object v1

    .line 511
    check-cast v1, Lxhd;

    .line 512
    .line 513
    const-string v2, "recordEditsInSituEduShown: version=%d, newCount=%d"

    .line 514
    .line 515
    invoke-interface {v1, v2, p0, v0}, Lxhd;->z(Ljava/lang/String;II)V

    .line 516
    .line 517
    .line 518
    invoke-virtual {p1}, Laaxe;->q()Laawz;

    .line 519
    .line 520
    .line 521
    move-result-object p0

    .line 522
    invoke-virtual {p0}, Laawz;->O()V

    .line 523
    .line 524
    .line 525
    iget-object p1, p0, Laawz;->b:Laaxe;

    .line 526
    .line 527
    check-cast p1, Lndg;

    .line 528
    .line 529
    iget-object v1, p1, Lndg;->h:Laayf;

    .line 530
    .line 531
    iget-boolean v2, v1, Laayf;->b:Z

    .line 532
    .line 533
    if-nez v2, :cond_1

    .line 534
    .line 535
    invoke-virtual {v1}, Laayf;->a()Laayf;

    .line 536
    .line 537
    .line 538
    move-result-object v1

    .line 539
    iput-object v1, p1, Lndg;->h:Laayf;

    .line 540
    .line 541
    :cond_1
    iget-object p1, p1, Lndg;->h:Laayf;

    .line 542
    .line 543
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 544
    .line 545
    .line 546
    move-result-object v0

    .line 547
    invoke-interface {p1, v4, v0}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 548
    .line 549
    .line 550
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 551
    .line 552
    .line 553
    move-result-object p0

    .line 554
    check-cast p0, Lndg;

    .line 555
    .line 556
    goto :goto_1

    .line 557
    :cond_2
    :goto_0
    iget-object v1, v1, Loul;->b:Laayf;

    .line 558
    .line 559
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 560
    .line 561
    .line 562
    move-result-object p1

    .line 563
    invoke-interface {v1, p0, p1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 564
    .line 565
    .line 566
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 567
    .line 568
    .line 569
    move-result-object p0

    .line 570
    check-cast p0, Loul;

    .line 571
    .line 572
    :goto_1
    return-object p0

    .line 573
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method
