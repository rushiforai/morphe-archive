.class public final synthetic Ltak;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lacxs;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Ltak;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Ltak;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 24

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget v1, v0, Ltak;->$cid:I

    .line 4
    .line 5
    const/high16 v2, 0x3f800000    # 1.0f

    .line 6
    .line 7
    const/4 v3, 0x0

    .line 8
    const/4 v4, 0x0

    .line 9
    const/4 v5, 0x1

    .line 10
    const-string v6, "Check failed."

    .line 11
    .line 12
    const-string v7, "it"

    .line 13
    .line 14
    packed-switch v1, :pswitch_data_0

    .line 15
    .line 16
    .line 17
    move-object/from16 v1, p1

    .line 18
    .line 19
    check-cast v1, [F

    .line 20
    .line 21
    invoke-static {v1, v7}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 22
    .line 23
    .line 24
    iget-object v0, v0, Ltak;->a:Ljava/lang/Object;

    .line 25
    .line 26
    check-cast v0, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;

    .line 27
    .line 28
    invoke-virtual {v0}, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;->a()F

    .line 29
    .line 30
    .line 31
    move-result v1

    .line 32
    iput v1, v0, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;->c:F

    .line 33
    .line 34
    sget-object v0, Lactx;->a:Lactx;

    .line 35
    .line 36
    return-object v0

    .line 37
    :pswitch_0
    move-object/from16 v1, p1

    .line 38
    .line 39
    check-cast v1, Ljava/lang/Boolean;

    .line 40
    .line 41
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 42
    .line 43
    .line 44
    iget-object v0, v0, Ltak;->a:Ljava/lang/Object;

    .line 45
    .line 46
    check-cast v0, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;

    .line 47
    .line 48
    invoke-virtual {v0}, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;->o()V

    .line 49
    .line 50
    .line 51
    sget-object v0, Lactx;->a:Lactx;

    .line 52
    .line 53
    return-object v0

    .line 54
    :pswitch_1
    move-object/from16 v1, p1

    .line 55
    .line 56
    check-cast v1, Ljava/lang/Float;

    .line 57
    .line 58
    invoke-virtual {v1}, Ljava/lang/Float;->floatValue()F

    .line 59
    .line 60
    .line 61
    move-result v1

    .line 62
    cmpl-float v1, v1, v4

    .line 63
    .line 64
    if-ltz v1, :cond_0

    .line 65
    .line 66
    iget-object v0, v0, Ltak;->a:Ljava/lang/Object;

    .line 67
    .line 68
    check-cast v0, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;

    .line 69
    .line 70
    iput-boolean v5, v0, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;->f:Z

    .line 71
    .line 72
    sget-object v0, Lactx;->a:Lactx;

    .line 73
    .line 74
    return-object v0

    .line 75
    :cond_0
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 76
    .line 77
    invoke-direct {v0, v6}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 78
    .line 79
    .line 80
    throw v0

    .line 81
    :pswitch_2
    move-object/from16 v1, p1

    .line 82
    .line 83
    check-cast v1, Lvgx;

    .line 84
    .line 85
    invoke-static {v1, v7}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 86
    .line 87
    .line 88
    iget-object v0, v0, Ltak;->a:Ljava/lang/Object;

    .line 89
    .line 90
    check-cast v0, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;

    .line 91
    .line 92
    iput-boolean v5, v0, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;->f:Z

    .line 93
    .line 94
    invoke-virtual {v0}, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;->o()V

    .line 95
    .line 96
    .line 97
    sget-object v0, Lactx;->a:Lactx;

    .line 98
    .line 99
    return-object v0

    .line 100
    :pswitch_3
    move-object/from16 v1, p1

    .line 101
    .line 102
    check-cast v1, Ljava/lang/Float;

    .line 103
    .line 104
    invoke-virtual {v1}, Ljava/lang/Float;->floatValue()F

    .line 105
    .line 106
    .line 107
    move-result v1

    .line 108
    cmpl-float v2, v1, v4

    .line 109
    .line 110
    if-ltz v2, :cond_2

    .line 111
    .line 112
    const/high16 v2, 0x43340000    # 180.0f

    .line 113
    .line 114
    cmpg-float v1, v1, v2

    .line 115
    .line 116
    if-gtz v1, :cond_1

    .line 117
    .line 118
    iget-object v0, v0, Ltak;->a:Ljava/lang/Object;

    .line 119
    .line 120
    check-cast v0, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;

    .line 121
    .line 122
    iput-boolean v5, v0, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;->f:Z

    .line 123
    .line 124
    invoke-virtual {v0}, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;->o()V

    .line 125
    .line 126
    .line 127
    sget-object v0, Lactx;->a:Lactx;

    .line 128
    .line 129
    return-object v0

    .line 130
    :cond_1
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 131
    .line 132
    invoke-direct {v0, v6}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 133
    .line 134
    .line 135
    throw v0

    .line 136
    :cond_2
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 137
    .line 138
    invoke-direct {v0, v6}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 139
    .line 140
    .line 141
    throw v0

    .line 142
    :pswitch_4
    move-object/from16 v1, p1

    .line 143
    .line 144
    check-cast v1, Ljava/lang/Float;

    .line 145
    .line 146
    invoke-virtual {v1}, Ljava/lang/Float;->floatValue()F

    .line 147
    .line 148
    .line 149
    move-result v1

    .line 150
    cmpl-float v1, v1, v4

    .line 151
    .line 152
    if-ltz v1, :cond_3

    .line 153
    .line 154
    iget-object v0, v0, Ltak;->a:Ljava/lang/Object;

    .line 155
    .line 156
    check-cast v0, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;

    .line 157
    .line 158
    iput-boolean v5, v0, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;->f:Z

    .line 159
    .line 160
    invoke-virtual {v0}, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;->o()V

    .line 161
    .line 162
    .line 163
    sget-object v0, Lactx;->a:Lactx;

    .line 164
    .line 165
    return-object v0

    .line 166
    :cond_3
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 167
    .line 168
    invoke-direct {v0, v6}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 169
    .line 170
    .line 171
    throw v0

    .line 172
    :pswitch_5
    move-object/from16 v1, p1

    .line 173
    .line 174
    check-cast v1, Ljava/lang/Float;

    .line 175
    .line 176
    invoke-virtual {v1}, Ljava/lang/Float;->floatValue()F

    .line 177
    .line 178
    .line 179
    move-result v1

    .line 180
    cmpl-float v1, v1, v4

    .line 181
    .line 182
    if-ltz v1, :cond_4

    .line 183
    .line 184
    iget-object v0, v0, Ltak;->a:Ljava/lang/Object;

    .line 185
    .line 186
    check-cast v0, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;

    .line 187
    .line 188
    invoke-virtual {v0}, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;->a()F

    .line 189
    .line 190
    .line 191
    move-result v1

    .line 192
    iput v1, v0, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;->c:F

    .line 193
    .line 194
    iput-boolean v5, v0, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;->f:Z

    .line 195
    .line 196
    invoke-virtual {v0}, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;->o()V

    .line 197
    .line 198
    .line 199
    sget-object v0, Lactx;->a:Lactx;

    .line 200
    .line 201
    return-object v0

    .line 202
    :cond_4
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 203
    .line 204
    invoke-direct {v0, v6}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 205
    .line 206
    .line 207
    throw v0

    .line 208
    :pswitch_6
    move-object/from16 v1, p1

    .line 209
    .line 210
    check-cast v1, Ljava/lang/Float;

    .line 211
    .line 212
    invoke-virtual {v1}, Ljava/lang/Float;->floatValue()F

    .line 213
    .line 214
    .line 215
    move-result v1

    .line 216
    cmpl-float v3, v1, v4

    .line 217
    .line 218
    if-ltz v3, :cond_6

    .line 219
    .line 220
    cmpg-float v1, v1, v2

    .line 221
    .line 222
    if-gtz v1, :cond_5

    .line 223
    .line 224
    iget-object v0, v0, Ltak;->a:Ljava/lang/Object;

    .line 225
    .line 226
    check-cast v0, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;

    .line 227
    .line 228
    iput-boolean v5, v0, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;->f:Z

    .line 229
    .line 230
    sget-object v0, Lactx;->a:Lactx;

    .line 231
    .line 232
    return-object v0

    .line 233
    :cond_5
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 234
    .line 235
    invoke-direct {v0, v6}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 236
    .line 237
    .line 238
    throw v0

    .line 239
    :cond_6
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 240
    .line 241
    invoke-direct {v0, v6}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 242
    .line 243
    .line 244
    throw v0

    .line 245
    :pswitch_7
    move-object/from16 v1, p1

    .line 246
    .line 247
    check-cast v1, Ljava/lang/Float;

    .line 248
    .line 249
    invoke-virtual {v1}, Ljava/lang/Float;->floatValue()F

    .line 250
    .line 251
    .line 252
    move-result v1

    .line 253
    cmpl-float v1, v1, v4

    .line 254
    .line 255
    if-ltz v1, :cond_7

    .line 256
    .line 257
    iget-object v0, v0, Ltak;->a:Ljava/lang/Object;

    .line 258
    .line 259
    check-cast v0, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;

    .line 260
    .line 261
    iput-boolean v5, v0, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;->f:Z

    .line 262
    .line 263
    sget-object v0, Lactx;->a:Lactx;

    .line 264
    .line 265
    return-object v0

    .line 266
    :cond_7
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 267
    .line 268
    invoke-direct {v0, v6}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 269
    .line 270
    .line 271
    throw v0

    .line 272
    :pswitch_8
    move-object/from16 v1, p1

    .line 273
    .line 274
    check-cast v1, Ljava/lang/Float;

    .line 275
    .line 276
    invoke-virtual {v1}, Ljava/lang/Float;->floatValue()F

    .line 277
    .line 278
    .line 279
    move-result v1

    .line 280
    cmpl-float v3, v1, v4

    .line 281
    .line 282
    if-ltz v3, :cond_9

    .line 283
    .line 284
    cmpg-float v1, v1, v2

    .line 285
    .line 286
    if-gtz v1, :cond_8

    .line 287
    .line 288
    iget-object v0, v0, Ltak;->a:Ljava/lang/Object;

    .line 289
    .line 290
    check-cast v0, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;

    .line 291
    .line 292
    iput-boolean v5, v0, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;->f:Z

    .line 293
    .line 294
    sget-object v0, Lactx;->a:Lactx;

    .line 295
    .line 296
    return-object v0

    .line 297
    :cond_8
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 298
    .line 299
    invoke-direct {v0, v6}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 300
    .line 301
    .line 302
    throw v0

    .line 303
    :cond_9
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 304
    .line 305
    invoke-direct {v0, v6}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 306
    .line 307
    .line 308
    throw v0

    .line 309
    :pswitch_9
    move-object/from16 v1, p1

    .line 310
    .line 311
    check-cast v1, Ljava/lang/Float;

    .line 312
    .line 313
    invoke-virtual {v1}, Ljava/lang/Float;->floatValue()F

    .line 314
    .line 315
    .line 316
    move-result v1

    .line 317
    cmpl-float v1, v1, v4

    .line 318
    .line 319
    if-ltz v1, :cond_a

    .line 320
    .line 321
    iget-object v0, v0, Ltak;->a:Ljava/lang/Object;

    .line 322
    .line 323
    check-cast v0, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;

    .line 324
    .line 325
    iput-boolean v5, v0, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;->f:Z

    .line 326
    .line 327
    sget-object v0, Lactx;->a:Lactx;

    .line 328
    .line 329
    return-object v0

    .line 330
    :cond_a
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 331
    .line 332
    invoke-direct {v0, v6}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 333
    .line 334
    .line 335
    throw v0

    .line 336
    :pswitch_a
    move-object/from16 v1, p1

    .line 337
    .line 338
    check-cast v1, Ljava/lang/Integer;

    .line 339
    .line 340
    invoke-virtual {v1}, Ljava/lang/Integer;->intValue()I

    .line 341
    .line 342
    .line 343
    move-result v1

    .line 344
    if-ltz v1, :cond_b

    .line 345
    .line 346
    const/16 v2, 0x65

    .line 347
    .line 348
    if-ge v1, v2, :cond_b

    .line 349
    .line 350
    iget-object v0, v0, Ltak;->a:Ljava/lang/Object;

    .line 351
    .line 352
    invoke-static {}, Lvmf;->c()V

    .line 353
    .line 354
    .line 355
    sget-object v1, Lvgw;->a:[Laczx;

    .line 356
    .line 357
    aget-object v1, v1, v3

    .line 358
    .line 359
    check-cast v0, Lvgw;

    .line 360
    .line 361
    iget-object v2, v0, Lvgw;->e:Lacze;

    .line 362
    .line 363
    invoke-interface {v2, v1}, Lacze;->a(Laczx;)Ljava/lang/Object;

    .line 364
    .line 365
    .line 366
    move-result-object v1

    .line 367
    check-cast v1, Ljava/lang/Number;

    .line 368
    .line 369
    invoke-virtual {v1}, Ljava/lang/Number;->intValue()I

    .line 370
    .line 371
    .line 372
    move-result v1

    .line 373
    sget-object v2, Lvhk;->a:[Laczx;

    .line 374
    .line 375
    aget-object v2, v2, v3

    .line 376
    .line 377
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 378
    .line 379
    .line 380
    move-result-object v1

    .line 381
    iget-object v0, v0, Lvgw;->g:Lvhk;

    .line 382
    .line 383
    iget-object v0, v0, Lvhk;->k:Lacze;

    .line 384
    .line 385
    invoke-interface {v0, v2, v1}, Lacze;->b(Laczx;Ljava/lang/Object;)V

    .line 386
    .line 387
    .line 388
    sget-object v0, Lactx;->a:Lactx;

    .line 389
    .line 390
    return-object v0

    .line 391
    :cond_b
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 392
    .line 393
    const-string v1, "The audioLevel data must be within 0 and 100."

    .line 394
    .line 395
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 396
    .line 397
    .line 398
    throw v0

    .line 399
    :pswitch_b
    move-object/from16 v8, p1

    .line 400
    .line 401
    check-cast v8, Ltaq;

    .line 402
    .line 403
    invoke-static {v8, v7}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 404
    .line 405
    .line 406
    iget-object v0, v0, Ltak;->a:Ljava/lang/Object;

    .line 407
    .line 408
    move-object/from16 v21, v0

    .line 409
    .line 410
    check-cast v21, Lj$/util/Optional;

    .line 411
    .line 412
    const/16 v22, 0x0

    .line 413
    .line 414
    const/16 v23, 0x2fff

    .line 415
    .line 416
    const/4 v9, 0x0

    .line 417
    const/4 v10, 0x0

    .line 418
    const/4 v11, 0x0

    .line 419
    const/4 v12, 0x0

    .line 420
    const/4 v13, 0x0

    .line 421
    const/4 v14, 0x0

    .line 422
    const/4 v15, 0x0

    .line 423
    const/16 v16, 0x0

    .line 424
    .line 425
    const/16 v17, 0x0

    .line 426
    .line 427
    const/16 v18, 0x0

    .line 428
    .line 429
    const/16 v19, 0x0

    .line 430
    .line 431
    const/16 v20, 0x0

    .line 432
    .line 433
    invoke-static/range {v8 .. v23}, Ltaq;->f(Ltaq;Ltjn;Lycb;ZLtao;Lkyp;ILkxw;ZLtan;Lwyx;ZLkyi;Lj$/util/Optional;ZI)Ltaq;

    .line 434
    .line 435
    .line 436
    move-result-object v0

    .line 437
    return-object v0

    .line 438
    :pswitch_c
    move-object/from16 v8, p1

    .line 439
    .line 440
    check-cast v8, Ltaq;

    .line 441
    .line 442
    invoke-static {v8, v7}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 443
    .line 444
    .line 445
    iget-object v10, v0, Ltak;->a:Ljava/lang/Object;

    .line 446
    .line 447
    const/16 v22, 0x0

    .line 448
    .line 449
    const/16 v23, 0x3ffd

    .line 450
    .line 451
    const/4 v9, 0x0

    .line 452
    const/4 v11, 0x0

    .line 453
    const/4 v12, 0x0

    .line 454
    const/4 v13, 0x0

    .line 455
    const/4 v14, 0x0

    .line 456
    const/4 v15, 0x0

    .line 457
    const/16 v16, 0x0

    .line 458
    .line 459
    const/16 v17, 0x0

    .line 460
    .line 461
    const/16 v18, 0x0

    .line 462
    .line 463
    const/16 v19, 0x0

    .line 464
    .line 465
    const/16 v20, 0x0

    .line 466
    .line 467
    const/16 v21, 0x0

    .line 468
    .line 469
    invoke-static/range {v8 .. v23}, Ltaq;->f(Ltaq;Ltjn;Lycb;ZLtao;Lkyp;ILkxw;ZLtan;Lwyx;ZLkyi;Lj$/util/Optional;ZI)Ltaq;

    .line 470
    .line 471
    .line 472
    move-result-object v0

    .line 473
    return-object v0

    .line 474
    :pswitch_d
    move-object/from16 v8, p1

    .line 475
    .line 476
    check-cast v8, Ltaq;

    .line 477
    .line 478
    invoke-static {v8, v7}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 479
    .line 480
    .line 481
    iget-object v0, v0, Ltak;->a:Ljava/lang/Object;

    .line 482
    .line 483
    move-object v9, v0

    .line 484
    check-cast v9, Ltjn;

    .line 485
    .line 486
    const/16 v22, 0x0

    .line 487
    .line 488
    const/16 v23, 0x3ffe

    .line 489
    .line 490
    const/4 v10, 0x0

    .line 491
    const/4 v11, 0x0

    .line 492
    const/4 v12, 0x0

    .line 493
    const/4 v13, 0x0

    .line 494
    const/4 v14, 0x0

    .line 495
    const/4 v15, 0x0

    .line 496
    const/16 v16, 0x0

    .line 497
    .line 498
    const/16 v17, 0x0

    .line 499
    .line 500
    const/16 v18, 0x0

    .line 501
    .line 502
    const/16 v19, 0x0

    .line 503
    .line 504
    const/16 v20, 0x0

    .line 505
    .line 506
    const/16 v21, 0x0

    .line 507
    .line 508
    invoke-static/range {v8 .. v23}, Ltaq;->f(Ltaq;Ltjn;Lycb;ZLtao;Lkyp;ILkxw;ZLtan;Lwyx;ZLkyi;Lj$/util/Optional;ZI)Ltaq;

    .line 509
    .line 510
    .line 511
    move-result-object v0

    .line 512
    return-object v0

    .line 513
    :pswitch_e
    move-object/from16 v1, p1

    .line 514
    .line 515
    check-cast v1, Ltaq;

    .line 516
    .line 517
    invoke-static {v1, v7}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 518
    .line 519
    .line 520
    iget-object v0, v0, Ltak;->a:Ljava/lang/Object;

    .line 521
    .line 522
    new-instance v1, Ltaq;

    .line 523
    .line 524
    check-cast v0, Ltas;

    .line 525
    .line 526
    invoke-virtual {v0}, Ltas;->d()Ltaq;

    .line 527
    .line 528
    .line 529
    move-result-object v0

    .line 530
    iget-object v0, v0, Ltaq;->l:Lkyi;

    .line 531
    .line 532
    const/16 v2, 0x37ff

    .line 533
    .line 534
    invoke-direct {v1, v0, v2}, Ltaq;-><init>(Lkyi;I)V

    .line 535
    .line 536
    .line 537
    move-object v0, v1

    .line 538
    return-object v0

    .line 539
    :pswitch_f
    move-object/from16 v8, p1

    .line 540
    .line 541
    check-cast v8, Ltaq;

    .line 542
    .line 543
    invoke-static {v8, v7}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 544
    .line 545
    .line 546
    iget-object v0, v0, Ltak;->a:Ljava/lang/Object;

    .line 547
    .line 548
    move-object v9, v0

    .line 549
    check-cast v9, Ltjn;

    .line 550
    .line 551
    const/16 v22, 0x0

    .line 552
    .line 553
    const/16 v23, 0x1fde

    .line 554
    .line 555
    const/4 v10, 0x0

    .line 556
    const/4 v11, 0x0

    .line 557
    const/4 v12, 0x0

    .line 558
    const/4 v13, 0x0

    .line 559
    const/4 v14, 0x0

    .line 560
    const/4 v15, 0x0

    .line 561
    const/16 v16, 0x0

    .line 562
    .line 563
    const/16 v17, 0x0

    .line 564
    .line 565
    const/16 v18, 0x0

    .line 566
    .line 567
    const/16 v19, 0x0

    .line 568
    .line 569
    const/16 v20, 0x0

    .line 570
    .line 571
    const/16 v21, 0x0

    .line 572
    .line 573
    invoke-static/range {v8 .. v23}, Ltaq;->f(Ltaq;Ltjn;Lycb;ZLtao;Lkyp;ILkxw;ZLtan;Lwyx;ZLkyi;Lj$/util/Optional;ZI)Ltaq;

    .line 574
    .line 575
    .line 576
    move-result-object v0

    .line 577
    return-object v0

    .line 578
    :pswitch_10
    move-object/from16 v8, p1

    .line 579
    .line 580
    check-cast v8, Ltaq;

    .line 581
    .line 582
    invoke-static {v8, v7}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 583
    .line 584
    .line 585
    iget-object v1, v8, Ltaq;->d:Ltao;

    .line 586
    .line 587
    iget-object v0, v0, Ltak;->a:Ljava/lang/Object;

    .line 588
    .line 589
    check-cast v0, Letc;

    .line 590
    .line 591
    iget-boolean v0, v0, Letc;->b:Z

    .line 592
    .line 593
    const/4 v2, 0x7

    .line 594
    invoke-static {v1, v3, v0, v2}, Ltao;->a(Ltao;ZZI)Ltao;

    .line 595
    .line 596
    .line 597
    move-result-object v12

    .line 598
    const/16 v22, 0x0

    .line 599
    .line 600
    const/16 v23, 0x3ff7

    .line 601
    .line 602
    const/4 v9, 0x0

    .line 603
    const/4 v10, 0x0

    .line 604
    const/4 v11, 0x0

    .line 605
    const/4 v13, 0x0

    .line 606
    const/4 v14, 0x0

    .line 607
    const/4 v15, 0x0

    .line 608
    const/16 v16, 0x0

    .line 609
    .line 610
    const/16 v17, 0x0

    .line 611
    .line 612
    const/16 v18, 0x0

    .line 613
    .line 614
    const/16 v19, 0x0

    .line 615
    .line 616
    const/16 v20, 0x0

    .line 617
    .line 618
    const/16 v21, 0x0

    .line 619
    .line 620
    invoke-static/range {v8 .. v23}, Ltaq;->f(Ltaq;Ltjn;Lycb;ZLtao;Lkyp;ILkxw;ZLtan;Lwyx;ZLkyi;Lj$/util/Optional;ZI)Ltaq;

    .line 621
    .line 622
    .line 623
    move-result-object v0

    .line 624
    goto :goto_0

    .line 625
    :pswitch_11
    move-object/from16 v8, p1

    .line 626
    .line 627
    check-cast v8, Ltaq;

    .line 628
    .line 629
    invoke-static {v8, v7}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 630
    .line 631
    .line 632
    iget-object v0, v0, Ltak;->a:Ljava/lang/Object;

    .line 633
    .line 634
    move-object/from16 v18, v0

    .line 635
    .line 636
    check-cast v18, Lwyx;

    .line 637
    .line 638
    const/16 v22, 0x0

    .line 639
    .line 640
    const/16 v23, 0x3dff

    .line 641
    .line 642
    const/4 v9, 0x0

    .line 643
    const/4 v10, 0x0

    .line 644
    const/4 v11, 0x0

    .line 645
    const/4 v12, 0x0

    .line 646
    const/4 v13, 0x0

    .line 647
    const/4 v14, 0x0

    .line 648
    const/4 v15, 0x0

    .line 649
    const/16 v16, 0x0

    .line 650
    .line 651
    const/16 v17, 0x0

    .line 652
    .line 653
    const/16 v19, 0x0

    .line 654
    .line 655
    const/16 v20, 0x0

    .line 656
    .line 657
    const/16 v21, 0x0

    .line 658
    .line 659
    invoke-static/range {v8 .. v23}, Ltaq;->f(Ltaq;Ltjn;Lycb;ZLtao;Lkyp;ILkxw;ZLtan;Lwyx;ZLkyi;Lj$/util/Optional;ZI)Ltaq;

    .line 660
    .line 661
    .line 662
    move-result-object v0

    .line 663
    goto :goto_0

    .line 664
    :pswitch_12
    move-object/from16 v8, p1

    .line 665
    .line 666
    check-cast v8, Ltaq;

    .line 667
    .line 668
    invoke-static {v8, v7}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 669
    .line 670
    .line 671
    iget-object v0, v0, Ltak;->a:Ljava/lang/Object;

    .line 672
    .line 673
    move-object v9, v0

    .line 674
    check-cast v9, Ltjn;

    .line 675
    .line 676
    const/16 v22, 0x0

    .line 677
    .line 678
    const/16 v23, 0x3ffe

    .line 679
    .line 680
    const/4 v10, 0x0

    .line 681
    const/4 v11, 0x0

    .line 682
    const/4 v12, 0x0

    .line 683
    const/4 v13, 0x0

    .line 684
    const/4 v14, 0x0

    .line 685
    const/4 v15, 0x0

    .line 686
    const/16 v16, 0x0

    .line 687
    .line 688
    const/16 v17, 0x0

    .line 689
    .line 690
    const/16 v18, 0x0

    .line 691
    .line 692
    const/16 v19, 0x0

    .line 693
    .line 694
    const/16 v20, 0x0

    .line 695
    .line 696
    const/16 v21, 0x0

    .line 697
    .line 698
    invoke-static/range {v8 .. v23}, Ltaq;->f(Ltaq;Ltjn;Lycb;ZLtao;Lkyp;ILkxw;ZLtan;Lwyx;ZLkyi;Lj$/util/Optional;ZI)Ltaq;

    .line 699
    .line 700
    .line 701
    move-result-object v0

    .line 702
    goto :goto_0

    .line 703
    :pswitch_13
    move-object/from16 v8, p1

    .line 704
    .line 705
    check-cast v8, Ltaq;

    .line 706
    .line 707
    invoke-static {v8, v7}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 708
    .line 709
    .line 710
    iget-object v0, v0, Ltak;->a:Ljava/lang/Object;

    .line 711
    .line 712
    move-object/from16 v20, v0

    .line 713
    .line 714
    check-cast v20, Lkyi;

    .line 715
    .line 716
    const/16 v22, 0x0

    .line 717
    .line 718
    const/16 v23, 0x37ff

    .line 719
    .line 720
    const/4 v9, 0x0

    .line 721
    const/4 v10, 0x0

    .line 722
    const/4 v11, 0x0

    .line 723
    const/4 v12, 0x0

    .line 724
    const/4 v13, 0x0

    .line 725
    const/4 v14, 0x0

    .line 726
    const/4 v15, 0x0

    .line 727
    const/16 v16, 0x0

    .line 728
    .line 729
    const/16 v17, 0x0

    .line 730
    .line 731
    const/16 v18, 0x0

    .line 732
    .line 733
    const/16 v19, 0x0

    .line 734
    .line 735
    const/16 v21, 0x0

    .line 736
    .line 737
    invoke-static/range {v8 .. v23}, Ltaq;->f(Ltaq;Ltjn;Lycb;ZLtao;Lkyp;ILkxw;ZLtan;Lwyx;ZLkyi;Lj$/util/Optional;ZI)Ltaq;

    .line 738
    .line 739
    .line 740
    move-result-object v0

    .line 741
    :goto_0
    return-object v0

    .line 742
    nop

    .line 743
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
