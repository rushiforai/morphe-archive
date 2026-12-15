.class public final Lsaa;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lrdd;


# instance fields
.field private final synthetic $cid:I

.field private final a:Laaxe;


# direct methods
.method public constructor <init>(Laaxe;I)V
    .locals 0

    .line 1
    iput p2, p0, Lsaa;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lsaa;->a:Laaxe;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/String;J)J
    .locals 0

    .line 1
    const-wide/16 p0, 0x0

    .line 2
    .line 3
    return-wide p0
.end method

.method public final b(Ljava/lang/String;Laawg;)Laawg;
    .locals 0

    .line 1
    return-object p2
.end method

.method public final c(Ljava/lang/String;Laayc;)Z
    .locals 4

    .line 1
    iget v0, p0, Lsaa;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/4 v2, 0x1

    .line 5
    packed-switch v0, :pswitch_data_0

    .line 6
    .line 7
    .line 8
    invoke-virtual {p1}, Ljava/lang/String;->hashCode()I

    .line 9
    .line 10
    .line 11
    move-result v0

    .line 12
    const v3, 0x3b52f22

    .line 13
    .line 14
    .line 15
    if-eq v0, v3, :cond_1

    .line 16
    .line 17
    const v3, 0x110f3af5

    .line 18
    .line 19
    .line 20
    if-eq v0, v3, :cond_0

    .line 21
    .line 22
    return v1

    .line 23
    :pswitch_0
    invoke-virtual {p1}, Ljava/lang/String;->hashCode()I

    .line 24
    .line 25
    .line 26
    move-result v0

    .line 27
    sparse-switch v0, :sswitch_data_0

    .line 28
    .line 29
    .line 30
    return v1

    .line 31
    :sswitch_0
    const-string v0, "experiment_ids"

    .line 32
    .line 33
    invoke-virtual {p1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 34
    .line 35
    .line 36
    move-result p1

    .line 37
    if-eqz p1, :cond_2

    .line 38
    .line 39
    sget-object p1, Laayc;->g:Laayc;

    .line 40
    .line 41
    if-ne p2, p1, :cond_2

    .line 42
    .line 43
    iget-object p0, p0, Lsaa;->a:Laaxe;

    .line 44
    .line 45
    check-cast p0, Lzli;

    .line 46
    .line 47
    iget-object p0, p0, Lzli;->v:Laaxu;

    .line 48
    .line 49
    invoke-interface {p0}, Laaxu;->size()I

    .line 50
    .line 51
    .line 52
    move-result p0

    .line 53
    if-eqz p0, :cond_2

    .line 54
    .line 55
    goto/16 :goto_0

    .line 56
    .line 57
    :sswitch_1
    const-string v0, "klp_versions"

    .line 58
    .line 59
    invoke-virtual {p1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 60
    .line 61
    .line 62
    move-result p1

    .line 63
    if-eqz p1, :cond_2

    .line 64
    .line 65
    sget-object p1, Laayc;->g:Laayc;

    .line 66
    .line 67
    if-ne p2, p1, :cond_2

    .line 68
    .line 69
    iget-object p0, p0, Lsaa;->a:Laaxe;

    .line 70
    .line 71
    check-cast p0, Lzli;

    .line 72
    .line 73
    iget-object p0, p0, Lzli;->t:Laaxo;

    .line 74
    .line 75
    invoke-interface {p0}, Laaxo;->size()I

    .line 76
    .line 77
    .line 78
    move-result p0

    .line 79
    if-eqz p0, :cond_2

    .line 80
    .line 81
    goto/16 :goto_0

    .line 82
    .line 83
    :sswitch_2
    const-string v0, "is_post_correction_triggered"

    .line 84
    .line 85
    invoke-virtual {p1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 86
    .line 87
    .line 88
    move-result p1

    .line 89
    if-eqz p1, :cond_2

    .line 90
    .line 91
    sget-object p1, Laayc;->f:Laayc;

    .line 92
    .line 93
    if-ne p2, p1, :cond_2

    .line 94
    .line 95
    iget-object p0, p0, Lsaa;->a:Laaxe;

    .line 96
    .line 97
    check-cast p0, Lzli;

    .line 98
    .line 99
    iget p0, p0, Lzli;->b:I

    .line 100
    .line 101
    const/high16 p1, 0x40000

    .line 102
    .line 103
    and-int/2addr p0, p1

    .line 104
    if-eqz p0, :cond_2

    .line 105
    .line 106
    goto/16 :goto_0

    .line 107
    .line 108
    :sswitch_3
    const-string v0, "gboard_version_code"

    .line 109
    .line 110
    invoke-virtual {p1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 111
    .line 112
    .line 113
    move-result p1

    .line 114
    if-eqz p1, :cond_2

    .line 115
    .line 116
    sget-object p1, Laayc;->b:Laayc;

    .line 117
    .line 118
    if-ne p2, p1, :cond_2

    .line 119
    .line 120
    iget-object p0, p0, Lsaa;->a:Laaxe;

    .line 121
    .line 122
    check-cast p0, Lzli;

    .line 123
    .line 124
    iget p0, p0, Lzli;->b:I

    .line 125
    .line 126
    and-int/lit16 p0, p0, 0x1000

    .line 127
    .line 128
    if-eqz p0, :cond_2

    .line 129
    .line 130
    goto/16 :goto_0

    .line 131
    .line 132
    :sswitch_4
    const-string v0, "writing_tools_context_opt_in"

    .line 133
    .line 134
    invoke-virtual {p1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 135
    .line 136
    .line 137
    move-result p1

    .line 138
    if-eqz p1, :cond_2

    .line 139
    .line 140
    sget-object p1, Laayc;->f:Laayc;

    .line 141
    .line 142
    if-ne p2, p1, :cond_2

    .line 143
    .line 144
    iget-object p0, p0, Lsaa;->a:Laaxe;

    .line 145
    .line 146
    check-cast p0, Lzli;

    .line 147
    .line 148
    iget p0, p0, Lzli;->b:I

    .line 149
    .line 150
    const/high16 p1, 0x80000

    .line 151
    .line 152
    and-int/2addr p0, p1

    .line 153
    if-eqz p0, :cond_2

    .line 154
    .line 155
    goto/16 :goto_0

    .line 156
    .line 157
    :sswitch_5
    const-string v0, "locales"

    .line 158
    .line 159
    invoke-virtual {p1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 160
    .line 161
    .line 162
    move-result p1

    .line 163
    if-eqz p1, :cond_2

    .line 164
    .line 165
    sget-object p1, Laayc;->g:Laayc;

    .line 166
    .line 167
    if-ne p2, p1, :cond_2

    .line 168
    .line 169
    iget-object p0, p0, Lsaa;->a:Laaxe;

    .line 170
    .line 171
    check-cast p0, Lzli;

    .line 172
    .line 173
    iget-object p0, p0, Lzli;->p:Laaxu;

    .line 174
    .line 175
    invoke-interface {p0}, Laaxu;->size()I

    .line 176
    .line 177
    .line 178
    move-result p0

    .line 179
    if-eqz p0, :cond_2

    .line 180
    .line 181
    goto/16 :goto_0

    .line 182
    .line 183
    :sswitch_6
    const-string v0, "keyboard_layout_variant"

    .line 184
    .line 185
    invoke-virtual {p1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 186
    .line 187
    .line 188
    move-result p1

    .line 189
    if-eqz p1, :cond_2

    .line 190
    .line 191
    sget-object p1, Laayc;->g:Laayc;

    .line 192
    .line 193
    if-ne p2, p1, :cond_2

    .line 194
    .line 195
    iget-object p0, p0, Lsaa;->a:Laaxe;

    .line 196
    .line 197
    check-cast p0, Lzli;

    .line 198
    .line 199
    iget p0, p0, Lzli;->b:I

    .line 200
    .line 201
    const/high16 p1, 0x200000

    .line 202
    .line 203
    and-int/2addr p0, p1

    .line 204
    if-eqz p0, :cond_2

    .line 205
    .line 206
    goto/16 :goto_0

    .line 207
    .line 208
    :sswitch_7
    const-string v0, "conversation_id"

    .line 209
    .line 210
    invoke-virtual {p1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 211
    .line 212
    .line 213
    move-result p1

    .line 214
    if-eqz p1, :cond_2

    .line 215
    .line 216
    sget-object p1, Laayc;->g:Laayc;

    .line 217
    .line 218
    if-ne p2, p1, :cond_2

    .line 219
    .line 220
    iget-object p0, p0, Lsaa;->a:Laaxe;

    .line 221
    .line 222
    check-cast p0, Lzli;

    .line 223
    .line 224
    iget p0, p0, Lzli;->b:I

    .line 225
    .line 226
    const/high16 p1, 0x10000

    .line 227
    .line 228
    and-int/2addr p0, p1

    .line 229
    if-eqz p0, :cond_2

    .line 230
    .line 231
    goto/16 :goto_0

    .line 232
    .line 233
    :sswitch_8
    const-string v0, "klp_locales"

    .line 234
    .line 235
    invoke-virtual {p1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 236
    .line 237
    .line 238
    move-result p1

    .line 239
    if-eqz p1, :cond_2

    .line 240
    .line 241
    sget-object p1, Laayc;->g:Laayc;

    .line 242
    .line 243
    if-ne p2, p1, :cond_2

    .line 244
    .line 245
    iget-object p0, p0, Lsaa;->a:Laaxe;

    .line 246
    .line 247
    check-cast p0, Lzli;

    .line 248
    .line 249
    iget-object p0, p0, Lzli;->s:Laaxu;

    .line 250
    .line 251
    invoke-interface {p0}, Laaxu;->size()I

    .line 252
    .line 253
    .line 254
    move-result p0

    .line 255
    if-eqz p0, :cond_2

    .line 256
    .line 257
    goto/16 :goto_0

    .line 258
    .line 259
    :sswitch_9
    const-string v0, "field_id"

    .line 260
    .line 261
    invoke-virtual {p1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 262
    .line 263
    .line 264
    move-result p1

    .line 265
    if-eqz p1, :cond_2

    .line 266
    .line 267
    sget-object p1, Laayc;->b:Laayc;

    .line 268
    .line 269
    if-ne p2, p1, :cond_2

    .line 270
    .line 271
    iget-object p0, p0, Lsaa;->a:Laaxe;

    .line 272
    .line 273
    check-cast p0, Lzli;

    .line 274
    .line 275
    iget p0, p0, Lzli;->b:I

    .line 276
    .line 277
    and-int/lit16 p0, p0, 0x80

    .line 278
    .line 279
    if-eqz p0, :cond_2

    .line 280
    .line 281
    goto/16 :goto_0

    .line 282
    .line 283
    :sswitch_a
    const-string v0, "text_from_rambler"

    .line 284
    .line 285
    invoke-virtual {p1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 286
    .line 287
    .line 288
    move-result p1

    .line 289
    if-eqz p1, :cond_2

    .line 290
    .line 291
    sget-object p1, Laayc;->f:Laayc;

    .line 292
    .line 293
    if-ne p2, p1, :cond_2

    .line 294
    .line 295
    iget-object p0, p0, Lsaa;->a:Laaxe;

    .line 296
    .line 297
    check-cast p0, Lzli;

    .line 298
    .line 299
    iget p0, p0, Lzli;->b:I

    .line 300
    .line 301
    const/high16 p1, 0x100000

    .line 302
    .line 303
    and-int/2addr p0, p1

    .line 304
    if-eqz p0, :cond_2

    .line 305
    .line 306
    goto/16 :goto_0

    .line 307
    .line 308
    :sswitch_b
    const-string v0, "keyboard_layout_mode"

    .line 309
    .line 310
    invoke-virtual {p1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 311
    .line 312
    .line 313
    move-result p1

    .line 314
    if-eqz p1, :cond_2

    .line 315
    .line 316
    sget-object p1, Laayc;->b:Laayc;

    .line 317
    .line 318
    if-ne p2, p1, :cond_2

    .line 319
    .line 320
    iget-object p0, p0, Lsaa;->a:Laaxe;

    .line 321
    .line 322
    check-cast p0, Lzli;

    .line 323
    .line 324
    iget p0, p0, Lzli;->b:I

    .line 325
    .line 326
    const/high16 p1, 0x400000

    .line 327
    .line 328
    and-int/2addr p0, p1

    .line 329
    if-eqz p0, :cond_2

    .line 330
    .line 331
    goto/16 :goto_0

    .line 332
    .line 333
    :sswitch_c
    const-string v0, "is_post_correction_eligible"

    .line 334
    .line 335
    invoke-virtual {p1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 336
    .line 337
    .line 338
    move-result p1

    .line 339
    if-eqz p1, :cond_2

    .line 340
    .line 341
    sget-object p1, Laayc;->f:Laayc;

    .line 342
    .line 343
    if-ne p2, p1, :cond_2

    .line 344
    .line 345
    iget-object p0, p0, Lsaa;->a:Laaxe;

    .line 346
    .line 347
    check-cast p0, Lzli;

    .line 348
    .line 349
    iget p0, p0, Lzli;->b:I

    .line 350
    .line 351
    const/high16 p1, 0x20000

    .line 352
    .line 353
    and-int/2addr p0, p1

    .line 354
    if-eqz p0, :cond_2

    .line 355
    .line 356
    goto/16 :goto_0

    .line 357
    .line 358
    :sswitch_d
    const-string v0, "package_name"

    .line 359
    .line 360
    invoke-virtual {p1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 361
    .line 362
    .line 363
    move-result p1

    .line 364
    if-eqz p1, :cond_2

    .line 365
    .line 366
    sget-object p1, Laayc;->g:Laayc;

    .line 367
    .line 368
    if-ne p2, p1, :cond_2

    .line 369
    .line 370
    iget-object p0, p0, Lsaa;->a:Laaxe;

    .line 371
    .line 372
    check-cast p0, Lzli;

    .line 373
    .line 374
    iget p0, p0, Lzli;->b:I

    .line 375
    .line 376
    and-int/lit16 p0, p0, 0x200

    .line 377
    .line 378
    if-eqz p0, :cond_2

    .line 379
    .line 380
    goto/16 :goto_0

    .line 381
    .line 382
    :pswitch_1
    invoke-virtual {p1}, Ljava/lang/String;->hashCode()I

    .line 383
    .line 384
    .line 385
    move-result v0

    .line 386
    sparse-switch v0, :sswitch_data_1

    .line 387
    .line 388
    .line 389
    return v1

    .line 390
    :sswitch_e
    const-string v0, "recognizer"

    .line 391
    .line 392
    invoke-virtual {p1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 393
    .line 394
    .line 395
    move-result p1

    .line 396
    if-eqz p1, :cond_2

    .line 397
    .line 398
    sget-object p1, Laayc;->i:Laayc;

    .line 399
    .line 400
    if-ne p2, p1, :cond_2

    .line 401
    .line 402
    iget-object p0, p0, Lsaa;->a:Laaxe;

    .line 403
    .line 404
    check-cast p0, Lzmy;

    .line 405
    .line 406
    iget p0, p0, Lzmy;->b:I

    .line 407
    .line 408
    and-int/lit16 p0, p0, 0x1000

    .line 409
    .line 410
    if-eqz p0, :cond_2

    .line 411
    .line 412
    goto/16 :goto_0

    .line 413
    .line 414
    :sswitch_f
    const-string v0, "user_intent"

    .line 415
    .line 416
    invoke-virtual {p1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 417
    .line 418
    .line 419
    move-result p1

    .line 420
    if-eqz p1, :cond_2

    .line 421
    .line 422
    sget-object p1, Laayc;->b:Laayc;

    .line 423
    .line 424
    if-ne p2, p1, :cond_2

    .line 425
    .line 426
    iget-object p0, p0, Lsaa;->a:Laaxe;

    .line 427
    .line 428
    check-cast p0, Lzmy;

    .line 429
    .line 430
    iget p0, p0, Lzmy;->b:I

    .line 431
    .line 432
    and-int/lit8 p0, p0, 0x4

    .line 433
    .line 434
    if-eqz p0, :cond_2

    .line 435
    .line 436
    goto/16 :goto_0

    .line 437
    .line 438
    :sswitch_10
    const-string v0, "locale"

    .line 439
    .line 440
    invoke-virtual {p1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 441
    .line 442
    .line 443
    move-result p1

    .line 444
    if-eqz p1, :cond_2

    .line 445
    .line 446
    sget-object p1, Laayc;->g:Laayc;

    .line 447
    .line 448
    if-ne p2, p1, :cond_2

    .line 449
    .line 450
    iget-object p0, p0, Lsaa;->a:Laaxe;

    .line 451
    .line 452
    check-cast p0, Lzmy;

    .line 453
    .line 454
    iget p0, p0, Lzmy;->b:I

    .line 455
    .line 456
    and-int/lit16 p0, p0, 0x400

    .line 457
    .line 458
    if-eqz p0, :cond_2

    .line 459
    .line 460
    goto/16 :goto_0

    .line 461
    .line 462
    :sswitch_11
    const-string v0, "retry_type"

    .line 463
    .line 464
    invoke-virtual {p1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 465
    .line 466
    .line 467
    move-result p1

    .line 468
    if-eqz p1, :cond_2

    .line 469
    .line 470
    sget-object p1, Laayc;->i:Laayc;

    .line 471
    .line 472
    if-ne p2, p1, :cond_2

    .line 473
    .line 474
    iget-object p0, p0, Lsaa;->a:Laaxe;

    .line 475
    .line 476
    check-cast p0, Lzmy;

    .line 477
    .line 478
    iget p0, p0, Lzmy;->b:I

    .line 479
    .line 480
    and-int/lit16 p0, p0, 0x2000

    .line 481
    .line 482
    if-eqz p0, :cond_2

    .line 483
    .line 484
    goto/16 :goto_0

    .line 485
    .line 486
    :pswitch_2
    invoke-virtual {p1}, Ljava/lang/String;->hashCode()I

    .line 487
    .line 488
    .line 489
    move-result v0

    .line 490
    const v3, -0x189ad58c

    .line 491
    .line 492
    .line 493
    if-ne v0, v3, :cond_2

    .line 494
    .line 495
    const-string v0, "language_code"

    .line 496
    .line 497
    invoke-virtual {p1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 498
    .line 499
    .line 500
    move-result p1

    .line 501
    if-eqz p1, :cond_2

    .line 502
    .line 503
    sget-object p1, Laayc;->g:Laayc;

    .line 504
    .line 505
    if-ne p2, p1, :cond_2

    .line 506
    .line 507
    iget-object p0, p0, Lsaa;->a:Laaxe;

    .line 508
    .line 509
    check-cast p0, Lzlu;

    .line 510
    .line 511
    iget p0, p0, Lzlu;->b:I

    .line 512
    .line 513
    and-int/lit8 p0, p0, 0x2

    .line 514
    .line 515
    if-eqz p0, :cond_2

    .line 516
    .line 517
    goto/16 :goto_0

    .line 518
    .line 519
    :pswitch_3
    invoke-virtual {p1}, Ljava/lang/String;->hashCode()I

    .line 520
    .line 521
    .line 522
    move-result v0

    .line 523
    sparse-switch v0, :sswitch_data_2

    .line 524
    .line 525
    .line 526
    return v1

    .line 527
    :sswitch_12
    const-string v0, "model_type"

    .line 528
    .line 529
    invoke-virtual {p1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 530
    .line 531
    .line 532
    move-result p1

    .line 533
    if-eqz p1, :cond_2

    .line 534
    .line 535
    sget-object p1, Laayc;->i:Laayc;

    .line 536
    .line 537
    if-ne p2, p1, :cond_2

    .line 538
    .line 539
    iget-object p0, p0, Lsaa;->a:Laaxe;

    .line 540
    .line 541
    check-cast p0, Lzkz;

    .line 542
    .line 543
    iget p0, p0, Lzkz;->b:I

    .line 544
    .line 545
    and-int/lit8 p0, p0, 0x20

    .line 546
    .line 547
    if-eqz p0, :cond_2

    .line 548
    .line 549
    goto/16 :goto_0

    .line 550
    .line 551
    :sswitch_13
    const-string v0, "expression_type"

    .line 552
    .line 553
    invoke-virtual {p1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 554
    .line 555
    .line 556
    move-result p1

    .line 557
    if-eqz p1, :cond_2

    .line 558
    .line 559
    sget-object p1, Laayc;->i:Laayc;

    .line 560
    .line 561
    if-ne p2, p1, :cond_2

    .line 562
    .line 563
    iget-object p0, p0, Lsaa;->a:Laaxe;

    .line 564
    .line 565
    check-cast p0, Lzkz;

    .line 566
    .line 567
    iget p0, p0, Lzkz;->b:I

    .line 568
    .line 569
    and-int/lit8 p0, p0, 0x4

    .line 570
    .line 571
    if-eqz p0, :cond_2

    .line 572
    .line 573
    goto/16 :goto_0

    .line 574
    .line 575
    :sswitch_14
    const-string v0, "tab_state"

    .line 576
    .line 577
    invoke-virtual {p1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 578
    .line 579
    .line 580
    move-result p1

    .line 581
    if-eqz p1, :cond_2

    .line 582
    .line 583
    sget-object p1, Laayc;->i:Laayc;

    .line 584
    .line 585
    if-ne p2, p1, :cond_2

    .line 586
    .line 587
    iget-object p0, p0, Lsaa;->a:Laaxe;

    .line 588
    .line 589
    check-cast p0, Lzkz;

    .line 590
    .line 591
    iget p0, p0, Lzkz;->b:I

    .line 592
    .line 593
    and-int/lit8 p0, p0, 0x10

    .line 594
    .line 595
    if-eqz p0, :cond_2

    .line 596
    .line 597
    goto :goto_0

    .line 598
    :sswitch_15
    const-string v0, "image_content_type"

    .line 599
    .line 600
    invoke-virtual {p1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 601
    .line 602
    .line 603
    move-result p1

    .line 604
    if-eqz p1, :cond_2

    .line 605
    .line 606
    sget-object p1, Laayc;->i:Laayc;

    .line 607
    .line 608
    if-ne p2, p1, :cond_2

    .line 609
    .line 610
    iget-object p0, p0, Lsaa;->a:Laaxe;

    .line 611
    .line 612
    check-cast p0, Lzkz;

    .line 613
    .line 614
    iget p0, p0, Lzkz;->b:I

    .line 615
    .line 616
    and-int/lit16 p0, p0, 0x80

    .line 617
    .line 618
    if-eqz p0, :cond_2

    .line 619
    .line 620
    goto :goto_0

    .line 621
    :sswitch_16
    const-string v0, "expression_tab"

    .line 622
    .line 623
    invoke-virtual {p1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 624
    .line 625
    .line 626
    move-result p1

    .line 627
    if-eqz p1, :cond_2

    .line 628
    .line 629
    sget-object p1, Laayc;->i:Laayc;

    .line 630
    .line 631
    if-ne p2, p1, :cond_2

    .line 632
    .line 633
    iget-object p0, p0, Lsaa;->a:Laaxe;

    .line 634
    .line 635
    check-cast p0, Lzkz;

    .line 636
    .line 637
    iget p0, p0, Lzkz;->b:I

    .line 638
    .line 639
    and-int/lit8 p0, p0, 0x8

    .line 640
    .line 641
    if-eqz p0, :cond_2

    .line 642
    .line 643
    goto :goto_0

    .line 644
    :cond_0
    const-string v0, "primary_ime_locale"

    .line 645
    .line 646
    invoke-virtual {p1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 647
    .line 648
    .line 649
    move-result p1

    .line 650
    if-eqz p1, :cond_2

    .line 651
    .line 652
    sget-object p1, Laayc;->g:Laayc;

    .line 653
    .line 654
    if-ne p2, p1, :cond_2

    .line 655
    .line 656
    iget-object p0, p0, Lsaa;->a:Laaxe;

    .line 657
    .line 658
    check-cast p0, Lzoj;

    .line 659
    .line 660
    iget p0, p0, Lzoj;->b:I

    .line 661
    .line 662
    and-int/lit8 p0, p0, 0x2

    .line 663
    .line 664
    if-eqz p0, :cond_2

    .line 665
    .line 666
    goto :goto_0

    .line 667
    :cond_1
    const-string v0, "active_ime_locales"

    .line 668
    .line 669
    invoke-virtual {p1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 670
    .line 671
    .line 672
    move-result p1

    .line 673
    if-eqz p1, :cond_2

    .line 674
    .line 675
    sget-object p1, Laayc;->g:Laayc;

    .line 676
    .line 677
    if-ne p2, p1, :cond_2

    .line 678
    .line 679
    iget-object p0, p0, Lsaa;->a:Laaxe;

    .line 680
    .line 681
    check-cast p0, Lzoj;

    .line 682
    .line 683
    iget-object p0, p0, Lzoj;->e:Laaxu;

    .line 684
    .line 685
    invoke-interface {p0}, Laaxu;->size()I

    .line 686
    .line 687
    .line 688
    move-result p0

    .line 689
    if-eqz p0, :cond_2

    .line 690
    .line 691
    :goto_0
    move v1, v2

    .line 692
    :cond_2
    :pswitch_4
    return v1

    .line 693
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_4
        :pswitch_4
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_4
        :pswitch_4
        :pswitch_4
        :pswitch_4
        :pswitch_4
        :pswitch_1
        :pswitch_0
        :pswitch_4
        :pswitch_4
        :pswitch_4
        :pswitch_4
        :pswitch_4
    .end packed-switch

    .line 694
    .line 695
    .line 696
    .line 697
    .line 698
    .line 699
    .line 700
    .line 701
    .line 702
    .line 703
    .line 704
    .line 705
    .line 706
    .line 707
    .line 708
    .line 709
    .line 710
    .line 711
    .line 712
    .line 713
    .line 714
    .line 715
    .line 716
    .line 717
    .line 718
    .line 719
    .line 720
    .line 721
    .line 722
    .line 723
    .line 724
    .line 725
    .line 726
    .line 727
    .line 728
    .line 729
    .line 730
    .line 731
    :sswitch_data_0
    .sparse-switch
        -0x6fe3451c -> :sswitch_d
        -0x5a23eb12 -> :sswitch_c
        -0x54036ec0 -> :sswitch_b
        -0x481d2e2e -> :sswitch_a
        -0x375f8980 -> :sswitch_9
        -0x36c19bb7 -> :sswitch_8
        -0x18fe5da9 -> :sswitch_7
        0x987b7c8 -> :sswitch_6
        0x142bbd59 -> :sswitch_5
        0x1dbd0d28 -> :sswitch_4
        0x2c264654 -> :sswitch_3
        0x34d55c20 -> :sswitch_2
        0x76f0b5ab -> :sswitch_1
        0x7a9e5b76 -> :sswitch_0
    .end sparse-switch

    .line 732
    .line 733
    .line 734
    .line 735
    .line 736
    .line 737
    .line 738
    .line 739
    .line 740
    .line 741
    .line 742
    .line 743
    .line 744
    .line 745
    .line 746
    .line 747
    .line 748
    .line 749
    .line 750
    .line 751
    .line 752
    .line 753
    .line 754
    .line 755
    .line 756
    .line 757
    .line 758
    .line 759
    .line 760
    .line 761
    .line 762
    .line 763
    .line 764
    .line 765
    .line 766
    .line 767
    .line 768
    .line 769
    .line 770
    .line 771
    .line 772
    .line 773
    .line 774
    .line 775
    .line 776
    .line 777
    .line 778
    .line 779
    .line 780
    .line 781
    .line 782
    .line 783
    .line 784
    .line 785
    .line 786
    .line 787
    .line 788
    .line 789
    :sswitch_data_1
    .sparse-switch
        -0x43d1718f -> :sswitch_11
        -0x4169f1a6 -> :sswitch_10
        -0x1a558270 -> :sswitch_f
        0x199f09a4 -> :sswitch_e
    .end sparse-switch

    .line 790
    .line 791
    .line 792
    .line 793
    .line 794
    .line 795
    .line 796
    .line 797
    .line 798
    .line 799
    .line 800
    .line 801
    .line 802
    .line 803
    .line 804
    .line 805
    .line 806
    .line 807
    :sswitch_data_2
    .sparse-switch
        -0x4e928a92 -> :sswitch_16
        0x686b03a4 -> :sswitch_15
        0x741e2367 -> :sswitch_14
        0x7c419481 -> :sswitch_13
        0x7d78de90 -> :sswitch_12
    .end sparse-switch
.end method

.method public final d(Ljava/lang/String;)Z
    .locals 3

    .line 1
    iget v0, p0, Lsaa;->$cid:I

    .line 2
    .line 3
    const/16 v1, 0xb

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    if-ne v0, v1, :cond_0

    .line 7
    .line 8
    invoke-virtual {p1}, Ljava/lang/String;->hashCode()I

    .line 9
    .line 10
    .line 11
    move-result v0

    .line 12
    sparse-switch v0, :sswitch_data_0

    .line 13
    .line 14
    .line 15
    goto :goto_0

    .line 16
    :sswitch_0
    const-string v0, "is_post_correction_triggered"

    .line 17
    .line 18
    invoke-virtual {p1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 19
    .line 20
    .line 21
    move-result p1

    .line 22
    if-eqz p1, :cond_0

    .line 23
    .line 24
    iget-object p0, p0, Lsaa;->a:Laaxe;

    .line 25
    .line 26
    check-cast p0, Lzli;

    .line 27
    .line 28
    iget p1, p0, Lzli;->b:I

    .line 29
    .line 30
    const/high16 v0, 0x40000

    .line 31
    .line 32
    and-int/2addr p1, v0

    .line 33
    if-eqz p1, :cond_0

    .line 34
    .line 35
    iget-boolean v2, p0, Lzli;->y:Z

    .line 36
    .line 37
    goto :goto_0

    .line 38
    :sswitch_1
    const-string v0, "writing_tools_context_opt_in"

    .line 39
    .line 40
    invoke-virtual {p1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 41
    .line 42
    .line 43
    move-result p1

    .line 44
    if-eqz p1, :cond_0

    .line 45
    .line 46
    iget-object p0, p0, Lsaa;->a:Laaxe;

    .line 47
    .line 48
    check-cast p0, Lzli;

    .line 49
    .line 50
    iget p1, p0, Lzli;->b:I

    .line 51
    .line 52
    const/high16 v0, 0x80000

    .line 53
    .line 54
    and-int/2addr p1, v0

    .line 55
    if-eqz p1, :cond_0

    .line 56
    .line 57
    iget-boolean v2, p0, Lzli;->z:Z

    .line 58
    .line 59
    goto :goto_0

    .line 60
    :sswitch_2
    const-string v0, "text_from_rambler"

    .line 61
    .line 62
    invoke-virtual {p1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 63
    .line 64
    .line 65
    move-result p1

    .line 66
    if-eqz p1, :cond_0

    .line 67
    .line 68
    iget-object p0, p0, Lsaa;->a:Laaxe;

    .line 69
    .line 70
    check-cast p0, Lzli;

    .line 71
    .line 72
    iget p1, p0, Lzli;->b:I

    .line 73
    .line 74
    const/high16 v0, 0x100000

    .line 75
    .line 76
    and-int/2addr p1, v0

    .line 77
    if-eqz p1, :cond_0

    .line 78
    .line 79
    iget-boolean v2, p0, Lzli;->A:Z

    .line 80
    .line 81
    goto :goto_0

    .line 82
    :sswitch_3
    const-string v0, "is_post_correction_eligible"

    .line 83
    .line 84
    invoke-virtual {p1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 85
    .line 86
    .line 87
    move-result p1

    .line 88
    if-eqz p1, :cond_0

    .line 89
    .line 90
    iget-object p0, p0, Lsaa;->a:Laaxe;

    .line 91
    .line 92
    check-cast p0, Lzli;

    .line 93
    .line 94
    iget p1, p0, Lzli;->b:I

    .line 95
    .line 96
    const/high16 v0, 0x20000

    .line 97
    .line 98
    and-int/2addr p1, v0

    .line 99
    if-eqz p1, :cond_0

    .line 100
    .line 101
    iget-boolean v2, p0, Lzli;->x:Z

    .line 102
    .line 103
    :cond_0
    :goto_0
    return v2

    .line 104
    nop

    .line 105
    :sswitch_data_0
    .sparse-switch
        -0x5a23eb12 -> :sswitch_3
        -0x481d2e2e -> :sswitch_2
        0x1dbd0d28 -> :sswitch_1
        0x34d55c20 -> :sswitch_0
    .end sparse-switch
.end method

.method public final e(Ljava/lang/String;)D
    .locals 0

    .line 1
    const-wide/16 p0, 0x0

    .line 2
    .line 3
    return-wide p0
.end method

.method public final f(Ljava/lang/String;)I
    .locals 4

    .line 1
    iget v0, p0, Lsaa;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x3

    .line 4
    const/4 v2, 0x1

    .line 5
    const/4 v3, 0x0

    .line 6
    if-eq v0, v1, :cond_3

    .line 7
    .line 8
    const/16 v1, 0xa

    .line 9
    .line 10
    if-ne v0, v1, :cond_8

    .line 11
    .line 12
    invoke-virtual {p1}, Ljava/lang/String;->hashCode()I

    .line 13
    .line 14
    .line 15
    move-result v0

    .line 16
    const v1, -0x43d1718f

    .line 17
    .line 18
    .line 19
    if-eq v0, v1, :cond_1

    .line 20
    .line 21
    const v1, 0x199f09a4

    .line 22
    .line 23
    .line 24
    if-ne v0, v1, :cond_8

    .line 25
    .line 26
    const-string v0, "recognizer"

    .line 27
    .line 28
    invoke-virtual {p1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 29
    .line 30
    .line 31
    move-result p1

    .line 32
    if-eqz p1, :cond_8

    .line 33
    .line 34
    iget-object p0, p0, Lsaa;->a:Laaxe;

    .line 35
    .line 36
    check-cast p0, Lzmy;

    .line 37
    .line 38
    iget p1, p0, Lzmy;->b:I

    .line 39
    .line 40
    and-int/lit16 p1, p1, 0x1000

    .line 41
    .line 42
    if-eqz p1, :cond_8

    .line 43
    .line 44
    iget p0, p0, Lzmy;->o:I

    .line 45
    .line 46
    invoke-static {p0}, La;->au(I)I

    .line 47
    .line 48
    .line 49
    move-result p0

    .line 50
    if-eqz p0, :cond_0

    .line 51
    .line 52
    move v2, p0

    .line 53
    :cond_0
    invoke-static {v2}, La;->ap(I)I

    .line 54
    .line 55
    .line 56
    move-result v3

    .line 57
    return v3

    .line 58
    :cond_1
    const-string v0, "retry_type"

    .line 59
    .line 60
    invoke-virtual {p1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 61
    .line 62
    .line 63
    move-result p1

    .line 64
    if-eqz p1, :cond_8

    .line 65
    .line 66
    iget-object p0, p0, Lsaa;->a:Laaxe;

    .line 67
    .line 68
    check-cast p0, Lzmy;

    .line 69
    .line 70
    iget p1, p0, Lzmy;->b:I

    .line 71
    .line 72
    and-int/lit16 p1, p1, 0x2000

    .line 73
    .line 74
    if-eqz p1, :cond_8

    .line 75
    .line 76
    iget p0, p0, Lzmy;->p:I

    .line 77
    .line 78
    invoke-static {p0}, La;->aA(I)I

    .line 79
    .line 80
    .line 81
    move-result p0

    .line 82
    if-eqz p0, :cond_2

    .line 83
    .line 84
    move v2, p0

    .line 85
    :cond_2
    invoke-static {v2}, La;->an(I)I

    .line 86
    .line 87
    .line 88
    move-result v3

    .line 89
    return v3

    .line 90
    :cond_3
    invoke-virtual {p1}, Ljava/lang/String;->hashCode()I

    .line 91
    .line 92
    .line 93
    move-result v0

    .line 94
    sparse-switch v0, :sswitch_data_0

    .line 95
    .line 96
    .line 97
    return v3

    .line 98
    :sswitch_0
    const-string v0, "model_type"

    .line 99
    .line 100
    invoke-virtual {p1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 101
    .line 102
    .line 103
    move-result p1

    .line 104
    if-eqz p1, :cond_8

    .line 105
    .line 106
    iget-object p0, p0, Lsaa;->a:Laaxe;

    .line 107
    .line 108
    check-cast p0, Lzkz;

    .line 109
    .line 110
    iget p1, p0, Lzkz;->b:I

    .line 111
    .line 112
    and-int/lit8 p1, p1, 0x20

    .line 113
    .line 114
    if-eqz p1, :cond_8

    .line 115
    .line 116
    iget p0, p0, Lzkz;->h:I

    .line 117
    .line 118
    invoke-static {p0}, La;->aG(I)I

    .line 119
    .line 120
    .line 121
    move-result p0

    .line 122
    if-nez p0, :cond_6

    .line 123
    .line 124
    goto/16 :goto_0

    .line 125
    .line 126
    :sswitch_1
    const-string v0, "expression_type"

    .line 127
    .line 128
    invoke-virtual {p1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 129
    .line 130
    .line 131
    move-result p1

    .line 132
    if-eqz p1, :cond_8

    .line 133
    .line 134
    iget-object p0, p0, Lsaa;->a:Laaxe;

    .line 135
    .line 136
    check-cast p0, Lzkz;

    .line 137
    .line 138
    iget p1, p0, Lzkz;->b:I

    .line 139
    .line 140
    and-int/lit8 p1, p1, 0x4

    .line 141
    .line 142
    if-eqz p1, :cond_8

    .line 143
    .line 144
    iget p0, p0, Lzkz;->e:I

    .line 145
    .line 146
    invoke-static {p0}, La;->aC(I)I

    .line 147
    .line 148
    .line 149
    move-result p0

    .line 150
    if-nez p0, :cond_6

    .line 151
    .line 152
    goto :goto_0

    .line 153
    :sswitch_2
    const-string v0, "tab_state"

    .line 154
    .line 155
    invoke-virtual {p1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 156
    .line 157
    .line 158
    move-result p1

    .line 159
    if-eqz p1, :cond_8

    .line 160
    .line 161
    iget-object p0, p0, Lsaa;->a:Laaxe;

    .line 162
    .line 163
    check-cast p0, Lzkz;

    .line 164
    .line 165
    iget p1, p0, Lzkz;->b:I

    .line 166
    .line 167
    and-int/lit8 p1, p1, 0x10

    .line 168
    .line 169
    if-eqz p1, :cond_8

    .line 170
    .line 171
    iget p0, p0, Lzkz;->g:I

    .line 172
    .line 173
    invoke-static {p0}, Lxqo;->b(I)Lxqo;

    .line 174
    .line 175
    .line 176
    move-result-object p0

    .line 177
    if-nez p0, :cond_4

    .line 178
    .line 179
    sget-object p0, Lxqo;->a:Lxqo;

    .line 180
    .line 181
    :cond_4
    iget v3, p0, Lxqo;->w:I

    .line 182
    .line 183
    goto :goto_1

    .line 184
    :sswitch_3
    const-string v0, "image_content_type"

    .line 185
    .line 186
    invoke-virtual {p1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 187
    .line 188
    .line 189
    move-result p1

    .line 190
    if-eqz p1, :cond_8

    .line 191
    .line 192
    iget-object p0, p0, Lsaa;->a:Laaxe;

    .line 193
    .line 194
    check-cast p0, Lzkz;

    .line 195
    .line 196
    iget p1, p0, Lzkz;->b:I

    .line 197
    .line 198
    and-int/lit16 p1, p1, 0x80

    .line 199
    .line 200
    if-eqz p1, :cond_8

    .line 201
    .line 202
    iget p0, p0, Lzkz;->j:I

    .line 203
    .line 204
    invoke-static {p0}, Lxri;->b(I)Lxri;

    .line 205
    .line 206
    .line 207
    move-result-object p0

    .line 208
    if-nez p0, :cond_5

    .line 209
    .line 210
    sget-object p0, Lxri;->a:Lxri;

    .line 211
    .line 212
    :cond_5
    iget v3, p0, Lxri;->s:I

    .line 213
    .line 214
    goto :goto_1

    .line 215
    :sswitch_4
    const-string v0, "expression_tab"

    .line 216
    .line 217
    invoke-virtual {p1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 218
    .line 219
    .line 220
    move-result p1

    .line 221
    if-eqz p1, :cond_8

    .line 222
    .line 223
    iget-object p0, p0, Lsaa;->a:Laaxe;

    .line 224
    .line 225
    check-cast p0, Lzkz;

    .line 226
    .line 227
    iget p1, p0, Lzkz;->b:I

    .line 228
    .line 229
    and-int/lit8 p1, p1, 0x8

    .line 230
    .line 231
    if-eqz p1, :cond_8

    .line 232
    .line 233
    iget p0, p0, Lzkz;->f:I

    .line 234
    .line 235
    invoke-static {p0}, Laakf;->c(I)I

    .line 236
    .line 237
    .line 238
    move-result p0

    .line 239
    if-eqz p0, :cond_7

    .line 240
    .line 241
    :cond_6
    move v2, p0

    .line 242
    :cond_7
    :goto_0
    add-int/lit8 v3, v2, -0x1

    .line 243
    .line 244
    :cond_8
    :goto_1
    return v3

    .line 245
    :sswitch_data_0
    .sparse-switch
        -0x4e928a92 -> :sswitch_4
        0x686b03a4 -> :sswitch_3
        0x741e2367 -> :sswitch_2
        0x7c419481 -> :sswitch_1
        0x7d78de90 -> :sswitch_0
    .end sparse-switch
.end method

.method public final g(Ljava/lang/String;)F
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final h(Ljava/lang/String;)I
    .locals 3

    .line 1
    iget v0, p0, Lsaa;->$cid:I

    .line 2
    .line 3
    const/16 v1, 0xa

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    if-eq v0, v1, :cond_2

    .line 7
    .line 8
    const/16 v1, 0xb

    .line 9
    .line 10
    if-ne v0, v1, :cond_3

    .line 11
    .line 12
    invoke-virtual {p1}, Ljava/lang/String;->hashCode()I

    .line 13
    .line 14
    .line 15
    move-result v0

    .line 16
    const v1, -0x54036ec0

    .line 17
    .line 18
    .line 19
    if-eq v0, v1, :cond_1

    .line 20
    .line 21
    const v1, -0x375f8980

    .line 22
    .line 23
    .line 24
    if-eq v0, v1, :cond_0

    .line 25
    .line 26
    const v1, 0x2c264654

    .line 27
    .line 28
    .line 29
    if-ne v0, v1, :cond_3

    .line 30
    .line 31
    const-string v0, "gboard_version_code"

    .line 32
    .line 33
    invoke-virtual {p1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 34
    .line 35
    .line 36
    move-result p1

    .line 37
    if-eqz p1, :cond_3

    .line 38
    .line 39
    iget-object p0, p0, Lsaa;->a:Laaxe;

    .line 40
    .line 41
    check-cast p0, Lzli;

    .line 42
    .line 43
    iget p1, p0, Lzli;->b:I

    .line 44
    .line 45
    and-int/lit16 p1, p1, 0x1000

    .line 46
    .line 47
    if-eqz p1, :cond_3

    .line 48
    .line 49
    iget v2, p0, Lzli;->o:I

    .line 50
    .line 51
    goto :goto_0

    .line 52
    :cond_0
    const-string v0, "field_id"

    .line 53
    .line 54
    invoke-virtual {p1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 55
    .line 56
    .line 57
    move-result p1

    .line 58
    if-eqz p1, :cond_3

    .line 59
    .line 60
    iget-object p0, p0, Lsaa;->a:Laaxe;

    .line 61
    .line 62
    check-cast p0, Lzli;

    .line 63
    .line 64
    iget p1, p0, Lzli;->b:I

    .line 65
    .line 66
    and-int/lit16 p1, p1, 0x80

    .line 67
    .line 68
    if-eqz p1, :cond_3

    .line 69
    .line 70
    iget v2, p0, Lzli;->j:I

    .line 71
    .line 72
    goto :goto_0

    .line 73
    :cond_1
    const-string v0, "keyboard_layout_mode"

    .line 74
    .line 75
    invoke-virtual {p1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 76
    .line 77
    .line 78
    move-result p1

    .line 79
    if-eqz p1, :cond_3

    .line 80
    .line 81
    iget-object p0, p0, Lsaa;->a:Laaxe;

    .line 82
    .line 83
    check-cast p0, Lzli;

    .line 84
    .line 85
    iget p1, p0, Lzli;->b:I

    .line 86
    .line 87
    const/high16 v0, 0x400000

    .line 88
    .line 89
    and-int/2addr p1, v0

    .line 90
    if-eqz p1, :cond_3

    .line 91
    .line 92
    iget v2, p0, Lzli;->C:I

    .line 93
    .line 94
    goto :goto_0

    .line 95
    :cond_2
    invoke-virtual {p1}, Ljava/lang/String;->hashCode()I

    .line 96
    .line 97
    .line 98
    move-result v0

    .line 99
    const v1, -0x1a558270

    .line 100
    .line 101
    .line 102
    if-ne v0, v1, :cond_3

    .line 103
    .line 104
    const-string v0, "user_intent"

    .line 105
    .line 106
    invoke-virtual {p1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 107
    .line 108
    .line 109
    move-result p1

    .line 110
    if-eqz p1, :cond_3

    .line 111
    .line 112
    iget-object p0, p0, Lsaa;->a:Laaxe;

    .line 113
    .line 114
    check-cast p0, Lzmy;

    .line 115
    .line 116
    iget p1, p0, Lzmy;->b:I

    .line 117
    .line 118
    and-int/lit8 p1, p1, 0x4

    .line 119
    .line 120
    if-eqz p1, :cond_3

    .line 121
    .line 122
    iget v2, p0, Lzmy;->e:I

    .line 123
    .line 124
    :cond_3
    :goto_0
    return v2
.end method

.method public final i(Ljava/lang/String;)Ljava/lang/String;
    .locals 4

    .line 1
    iget v0, p0, Lsaa;->$cid:I

    .line 2
    .line 3
    const/16 v1, 0x2c

    .line 4
    .line 5
    const-string v2, ""

    .line 6
    .line 7
    packed-switch v0, :pswitch_data_0

    .line 8
    .line 9
    .line 10
    invoke-virtual {p1}, Ljava/lang/String;->hashCode()I

    .line 11
    .line 12
    .line 13
    move-result v0

    .line 14
    const v3, 0x3b52f22

    .line 15
    .line 16
    .line 17
    if-eq v0, v3, :cond_1

    .line 18
    .line 19
    const v1, 0x110f3af5

    .line 20
    .line 21
    .line 22
    if-eq v0, v1, :cond_0

    .line 23
    .line 24
    return-object v2

    .line 25
    :pswitch_0
    invoke-virtual {p1}, Ljava/lang/String;->hashCode()I

    .line 26
    .line 27
    .line 28
    move-result v0

    .line 29
    sparse-switch v0, :sswitch_data_0

    .line 30
    .line 31
    .line 32
    return-object v2

    .line 33
    :sswitch_0
    const-string v0, "experiment_ids"

    .line 34
    .line 35
    invoke-virtual {p1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 36
    .line 37
    .line 38
    move-result p1

    .line 39
    if-eqz p1, :cond_2

    .line 40
    .line 41
    iget-object p0, p0, Lsaa;->a:Laaxe;

    .line 42
    .line 43
    check-cast p0, Lzli;

    .line 44
    .line 45
    iget-object p1, p0, Lzli;->v:Laaxu;

    .line 46
    .line 47
    invoke-interface {p1}, Laaxu;->size()I

    .line 48
    .line 49
    .line 50
    move-result p1

    .line 51
    if-eqz p1, :cond_2

    .line 52
    .line 53
    invoke-static {v1}, Lwrg;->d(C)Lwrg;

    .line 54
    .line 55
    .line 56
    move-result-object p1

    .line 57
    iget-object p0, p0, Lzli;->v:Laaxu;

    .line 58
    .line 59
    invoke-virtual {p1, p0}, Lwrg;->b(Ljava/lang/Iterable;)Ljava/lang/String;

    .line 60
    .line 61
    .line 62
    move-result-object v2

    .line 63
    return-object v2

    .line 64
    :sswitch_1
    const-string v0, "klp_versions"

    .line 65
    .line 66
    invoke-virtual {p1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 67
    .line 68
    .line 69
    move-result p1

    .line 70
    if-eqz p1, :cond_2

    .line 71
    .line 72
    iget-object p0, p0, Lsaa;->a:Laaxe;

    .line 73
    .line 74
    check-cast p0, Lzli;

    .line 75
    .line 76
    iget-object p1, p0, Lzli;->t:Laaxo;

    .line 77
    .line 78
    invoke-interface {p1}, Laaxo;->size()I

    .line 79
    .line 80
    .line 81
    move-result p1

    .line 82
    if-eqz p1, :cond_2

    .line 83
    .line 84
    invoke-static {v1}, Lwrg;->d(C)Lwrg;

    .line 85
    .line 86
    .line 87
    move-result-object p1

    .line 88
    iget-object p0, p0, Lzli;->t:Laaxo;

    .line 89
    .line 90
    invoke-virtual {p1, p0}, Lwrg;->b(Ljava/lang/Iterable;)Ljava/lang/String;

    .line 91
    .line 92
    .line 93
    move-result-object v2

    .line 94
    return-object v2

    .line 95
    :sswitch_2
    const-string v0, "locales"

    .line 96
    .line 97
    invoke-virtual {p1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 98
    .line 99
    .line 100
    move-result p1

    .line 101
    if-eqz p1, :cond_2

    .line 102
    .line 103
    iget-object p0, p0, Lsaa;->a:Laaxe;

    .line 104
    .line 105
    check-cast p0, Lzli;

    .line 106
    .line 107
    iget-object p1, p0, Lzli;->p:Laaxu;

    .line 108
    .line 109
    invoke-interface {p1}, Laaxu;->size()I

    .line 110
    .line 111
    .line 112
    move-result p1

    .line 113
    if-eqz p1, :cond_2

    .line 114
    .line 115
    invoke-static {v1}, Lwrg;->d(C)Lwrg;

    .line 116
    .line 117
    .line 118
    move-result-object p1

    .line 119
    iget-object p0, p0, Lzli;->p:Laaxu;

    .line 120
    .line 121
    invoke-virtual {p1, p0}, Lwrg;->b(Ljava/lang/Iterable;)Ljava/lang/String;

    .line 122
    .line 123
    .line 124
    move-result-object v2

    .line 125
    return-object v2

    .line 126
    :sswitch_3
    const-string v0, "keyboard_layout_variant"

    .line 127
    .line 128
    invoke-virtual {p1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 129
    .line 130
    .line 131
    move-result p1

    .line 132
    if-eqz p1, :cond_2

    .line 133
    .line 134
    iget-object p0, p0, Lsaa;->a:Laaxe;

    .line 135
    .line 136
    check-cast p0, Lzli;

    .line 137
    .line 138
    iget p1, p0, Lzli;->b:I

    .line 139
    .line 140
    const/high16 v0, 0x200000

    .line 141
    .line 142
    and-int/2addr p1, v0

    .line 143
    if-eqz p1, :cond_2

    .line 144
    .line 145
    iget-object v2, p0, Lzli;->B:Ljava/lang/String;

    .line 146
    .line 147
    return-object v2

    .line 148
    :sswitch_4
    const-string v0, "conversation_id"

    .line 149
    .line 150
    invoke-virtual {p1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 151
    .line 152
    .line 153
    move-result p1

    .line 154
    if-eqz p1, :cond_2

    .line 155
    .line 156
    iget-object p0, p0, Lsaa;->a:Laaxe;

    .line 157
    .line 158
    check-cast p0, Lzli;

    .line 159
    .line 160
    iget p1, p0, Lzli;->b:I

    .line 161
    .line 162
    const/high16 v0, 0x10000

    .line 163
    .line 164
    and-int/2addr p1, v0

    .line 165
    if-eqz p1, :cond_2

    .line 166
    .line 167
    iget-object v2, p0, Lzli;->w:Ljava/lang/String;

    .line 168
    .line 169
    return-object v2

    .line 170
    :sswitch_5
    const-string v0, "klp_locales"

    .line 171
    .line 172
    invoke-virtual {p1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 173
    .line 174
    .line 175
    move-result p1

    .line 176
    if-eqz p1, :cond_2

    .line 177
    .line 178
    iget-object p0, p0, Lsaa;->a:Laaxe;

    .line 179
    .line 180
    check-cast p0, Lzli;

    .line 181
    .line 182
    iget-object p1, p0, Lzli;->s:Laaxu;

    .line 183
    .line 184
    invoke-interface {p1}, Laaxu;->size()I

    .line 185
    .line 186
    .line 187
    move-result p1

    .line 188
    if-eqz p1, :cond_2

    .line 189
    .line 190
    invoke-static {v1}, Lwrg;->d(C)Lwrg;

    .line 191
    .line 192
    .line 193
    move-result-object p1

    .line 194
    iget-object p0, p0, Lzli;->s:Laaxu;

    .line 195
    .line 196
    invoke-virtual {p1, p0}, Lwrg;->b(Ljava/lang/Iterable;)Ljava/lang/String;

    .line 197
    .line 198
    .line 199
    move-result-object v2

    .line 200
    return-object v2

    .line 201
    :sswitch_6
    const-string v0, "package_name"

    .line 202
    .line 203
    invoke-virtual {p1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 204
    .line 205
    .line 206
    move-result p1

    .line 207
    if-eqz p1, :cond_2

    .line 208
    .line 209
    iget-object p0, p0, Lsaa;->a:Laaxe;

    .line 210
    .line 211
    check-cast p0, Lzli;

    .line 212
    .line 213
    iget p1, p0, Lzli;->b:I

    .line 214
    .line 215
    and-int/lit16 p1, p1, 0x200

    .line 216
    .line 217
    if-eqz p1, :cond_2

    .line 218
    .line 219
    iget-object v2, p0, Lzli;->l:Ljava/lang/String;

    .line 220
    .line 221
    goto :goto_0

    .line 222
    :pswitch_1
    invoke-virtual {p1}, Ljava/lang/String;->hashCode()I

    .line 223
    .line 224
    .line 225
    move-result v0

    .line 226
    const v1, -0x4169f1a6

    .line 227
    .line 228
    .line 229
    if-ne v0, v1, :cond_2

    .line 230
    .line 231
    const-string v0, "locale"

    .line 232
    .line 233
    invoke-virtual {p1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 234
    .line 235
    .line 236
    move-result p1

    .line 237
    if-eqz p1, :cond_2

    .line 238
    .line 239
    iget-object p0, p0, Lsaa;->a:Laaxe;

    .line 240
    .line 241
    check-cast p0, Lzmy;

    .line 242
    .line 243
    iget p1, p0, Lzmy;->b:I

    .line 244
    .line 245
    and-int/lit16 p1, p1, 0x400

    .line 246
    .line 247
    if-eqz p1, :cond_2

    .line 248
    .line 249
    iget-object v2, p0, Lzmy;->m:Ljava/lang/String;

    .line 250
    .line 251
    goto :goto_0

    .line 252
    :pswitch_2
    invoke-virtual {p1}, Ljava/lang/String;->hashCode()I

    .line 253
    .line 254
    .line 255
    move-result v0

    .line 256
    const v1, -0x189ad58c

    .line 257
    .line 258
    .line 259
    if-ne v0, v1, :cond_2

    .line 260
    .line 261
    const-string v0, "language_code"

    .line 262
    .line 263
    invoke-virtual {p1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 264
    .line 265
    .line 266
    move-result p1

    .line 267
    if-eqz p1, :cond_2

    .line 268
    .line 269
    iget-object p0, p0, Lsaa;->a:Laaxe;

    .line 270
    .line 271
    check-cast p0, Lzlu;

    .line 272
    .line 273
    iget p1, p0, Lzlu;->b:I

    .line 274
    .line 275
    and-int/lit8 p1, p1, 0x2

    .line 276
    .line 277
    if-eqz p1, :cond_2

    .line 278
    .line 279
    iget-object v2, p0, Lzlu;->c:Ljava/lang/String;

    .line 280
    .line 281
    goto :goto_0

    .line 282
    :cond_0
    const-string v0, "primary_ime_locale"

    .line 283
    .line 284
    invoke-virtual {p1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 285
    .line 286
    .line 287
    move-result p1

    .line 288
    if-eqz p1, :cond_2

    .line 289
    .line 290
    iget-object p0, p0, Lsaa;->a:Laaxe;

    .line 291
    .line 292
    check-cast p0, Lzoj;

    .line 293
    .line 294
    iget p1, p0, Lzoj;->b:I

    .line 295
    .line 296
    and-int/lit8 p1, p1, 0x2

    .line 297
    .line 298
    if-eqz p1, :cond_2

    .line 299
    .line 300
    iget-object v2, p0, Lzoj;->d:Ljava/lang/String;

    .line 301
    .line 302
    goto :goto_0

    .line 303
    :cond_1
    const-string v0, "active_ime_locales"

    .line 304
    .line 305
    invoke-virtual {p1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 306
    .line 307
    .line 308
    move-result p1

    .line 309
    if-eqz p1, :cond_2

    .line 310
    .line 311
    iget-object p0, p0, Lsaa;->a:Laaxe;

    .line 312
    .line 313
    check-cast p0, Lzoj;

    .line 314
    .line 315
    iget-object p1, p0, Lzoj;->e:Laaxu;

    .line 316
    .line 317
    invoke-interface {p1}, Laaxu;->size()I

    .line 318
    .line 319
    .line 320
    move-result p1

    .line 321
    if-eqz p1, :cond_2

    .line 322
    .line 323
    invoke-static {v1}, Lwrg;->d(C)Lwrg;

    .line 324
    .line 325
    .line 326
    move-result-object p1

    .line 327
    iget-object p0, p0, Lzoj;->e:Laaxu;

    .line 328
    .line 329
    invoke-virtual {p1, p0}, Lwrg;->b(Ljava/lang/Iterable;)Ljava/lang/String;

    .line 330
    .line 331
    .line 332
    move-result-object v2

    .line 333
    :cond_2
    :goto_0
    :pswitch_3
    return-object v2

    .line 334
    nop

    .line 335
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_3
        :pswitch_3
        :pswitch_3
        :pswitch_3
        :pswitch_2
        :pswitch_3
        :pswitch_3
        :pswitch_3
        :pswitch_3
        :pswitch_3
        :pswitch_1
        :pswitch_0
        :pswitch_3
        :pswitch_3
        :pswitch_3
        :pswitch_3
        :pswitch_3
    .end packed-switch

    .line 336
    .line 337
    .line 338
    .line 339
    .line 340
    .line 341
    .line 342
    .line 343
    .line 344
    .line 345
    .line 346
    .line 347
    .line 348
    .line 349
    .line 350
    .line 351
    .line 352
    .line 353
    .line 354
    .line 355
    .line 356
    .line 357
    .line 358
    .line 359
    .line 360
    .line 361
    .line 362
    .line 363
    .line 364
    .line 365
    .line 366
    .line 367
    .line 368
    .line 369
    .line 370
    .line 371
    .line 372
    .line 373
    :sswitch_data_0
    .sparse-switch
        -0x6fe3451c -> :sswitch_6
        -0x36c19bb7 -> :sswitch_5
        -0x18fe5da9 -> :sswitch_4
        0x987b7c8 -> :sswitch_3
        0x142bbd59 -> :sswitch_2
        0x76f0b5ab -> :sswitch_1
        0x7a9e5b76 -> :sswitch_0
    .end sparse-switch
.end method
