.class final Lfiq;
.super Lpgl;
.source "PG"


# instance fields
.field final synthetic a:Lfiu;


# direct methods
.method public constructor <init>(Lfiu;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lfiq;->a:Lfiu;

    .line 5
    .line 6
    invoke-direct {p0}, Lpgl;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method protected final a(Lpfx;)V
    .locals 14

    .line 1
    iget-object v0, p1, Lpfx;->b:Lpgc;

    .line 2
    .line 3
    if-eqz v0, :cond_f

    .line 4
    .line 5
    iget-object p0, p0, Lfiq;->a:Lfiu;

    .line 6
    .line 7
    iget-object v1, p0, Lfiu;->n:Lfjr;

    .line 8
    .line 9
    iget-object v2, p0, Lfiu;->o:Lpfx;

    .line 10
    .line 11
    invoke-static {p1, v2}, Llut;->J(Lpfx;Lpfx;)Z

    .line 12
    .line 13
    .line 14
    move-result v2

    .line 15
    const/4 v3, 0x1

    .line 16
    const/4 v4, 0x0

    .line 17
    if-eqz v2, :cond_4

    .line 18
    .line 19
    iget-object v2, p0, Lfiu;->h:Landroid/view/inputmethod/EditorInfo;

    .line 20
    .line 21
    iget-object v5, p0, Lfiu;->p:Landroid/view/inputmethod/EditorInfo;

    .line 22
    .line 23
    invoke-static {v2, v5, v4}, Lodi;->ag(Landroid/view/inputmethod/EditorInfo;Landroid/view/inputmethod/EditorInfo;Z)Z

    .line 24
    .line 25
    .line 26
    move-result v2

    .line 27
    if-eqz v2, :cond_4

    .line 28
    .line 29
    sget-object v2, Lfiu;->a:Lxhg;

    .line 30
    .line 31
    invoke-virtual {v2}, Lxgw;->b()Lxhu;

    .line 32
    .line 33
    .line 34
    move-result-object v2

    .line 35
    check-cast v2, Lxhd;

    .line 36
    .line 37
    const/16 v5, 0x1f5

    .line 38
    .line 39
    const-string v6, "AgenticDictationExtension.java"

    .line 40
    .line 41
    const-string v7, "com/google/android/apps/inputmethod/libs/agenticdictation/extension/AgenticDictationExtension$4"

    .line 42
    .line 43
    const-string v8, "onAppInputContextChanged"

    .line 44
    .line 45
    invoke-interface {v2, v7, v8, v5, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 46
    .line 47
    .line 48
    move-result-object v2

    .line 49
    check-cast v2, Lxhd;

    .line 50
    .line 51
    iget-object v5, v0, Lpgc;->i:Lpgb;

    .line 52
    .line 53
    const-string v6, "InputContext cleared due to: %s"

    .line 54
    .line 55
    invoke-interface {v2, v6, v5}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 56
    .line 57
    .line 58
    if-eqz v1, :cond_6

    .line 59
    .line 60
    iget-object v2, p0, Lfiu;->o:Lpfx;

    .line 61
    .line 62
    const/4 v5, 0x0

    .line 63
    if-eqz v2, :cond_0

    .line 64
    .line 65
    invoke-virtual {v2}, Lpfx;->p()Z

    .line 66
    .line 67
    .line 68
    move-result v6

    .line 69
    if-eqz v6, :cond_0

    .line 70
    .line 71
    invoke-virtual {v2}, Lpfx;->i()Ljava/lang/CharSequence;

    .line 72
    .line 73
    .line 74
    move-result-object v5

    .line 75
    :cond_0
    sget-object v2, Lfkv;->f:Lfkv;

    .line 76
    .line 77
    new-array v6, v4, [Ljava/lang/Object;

    .line 78
    .line 79
    iget-object v7, v1, Lfjr;->b:Lqhw;

    .line 80
    .line 81
    invoke-interface {v7, v2, v6}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 82
    .line 83
    .line 84
    iget-boolean v2, v1, Lfjr;->c:Z

    .line 85
    .line 86
    if-eqz v2, :cond_3

    .line 87
    .line 88
    iget v2, v1, Lfjr;->f:I

    .line 89
    .line 90
    if-eqz v2, :cond_3

    .line 91
    .line 92
    iget-boolean v6, v1, Lfjr;->e:Z

    .line 93
    .line 94
    if-eqz v6, :cond_1

    .line 95
    .line 96
    sget-object v2, Lfkv;->k:Lfkv;

    .line 97
    .line 98
    iget-boolean v6, v1, Lfjr;->d:Z

    .line 99
    .line 100
    xor-int/2addr v6, v3

    .line 101
    invoke-static {v6}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 102
    .line 103
    .line 104
    move-result-object v6

    .line 105
    new-array v8, v3, [Ljava/lang/Object;

    .line 106
    .line 107
    aput-object v6, v8, v4

    .line 108
    .line 109
    invoke-interface {v7, v2, v8}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 110
    .line 111
    .line 112
    goto :goto_1

    .line 113
    :cond_1
    iget-boolean v6, v1, Lfjr;->d:Z

    .line 114
    .line 115
    if-eqz v6, :cond_2

    .line 116
    .line 117
    sget-object v6, Lfkv;->j:Lfkv;

    .line 118
    .line 119
    goto :goto_0

    .line 120
    :cond_2
    sget-object v6, Lfkv;->i:Lfkv;

    .line 121
    .line 122
    :goto_0
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 123
    .line 124
    .line 125
    move-result-object v2

    .line 126
    new-array v8, v3, [Ljava/lang/Object;

    .line 127
    .line 128
    aput-object v2, v8, v4

    .line 129
    .line 130
    invoke-interface {v7, v6, v8}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 131
    .line 132
    .line 133
    :cond_3
    :goto_1
    invoke-virtual {v1, v5}, Lfjr;->b(Ljava/lang/CharSequence;)V

    .line 134
    .line 135
    .line 136
    goto :goto_2

    .line 137
    :cond_4
    if-eqz v1, :cond_6

    .line 138
    .line 139
    invoke-virtual {p1}, Lpfx;->p()Z

    .line 140
    .line 141
    .line 142
    move-result v2

    .line 143
    if-eqz v2, :cond_6

    .line 144
    .line 145
    invoke-virtual {p1}, Lpfx;->i()Ljava/lang/CharSequence;

    .line 146
    .line 147
    .line 148
    move-result-object v2

    .line 149
    iget-boolean v5, v1, Lfjr;->c:Z

    .line 150
    .line 151
    if-eqz v5, :cond_6

    .line 152
    .line 153
    if-eqz v2, :cond_6

    .line 154
    .line 155
    iget-boolean v5, v1, Lfjr;->d:Z

    .line 156
    .line 157
    if-eqz v5, :cond_5

    .line 158
    .line 159
    iput-object v2, v1, Lfjr;->j:Ljava/lang/CharSequence;

    .line 160
    .line 161
    goto :goto_2

    .line 162
    :cond_5
    invoke-interface {v2}, Ljava/lang/CharSequence;->length()I

    .line 163
    .line 164
    .line 165
    move-result v5

    .line 166
    if-lez v5, :cond_6

    .line 167
    .line 168
    iput-object v2, v1, Lfjr;->i:Ljava/lang/CharSequence;

    .line 169
    .line 170
    :cond_6
    :goto_2
    iget-object v1, p0, Lfiu;->w:Lfmv;

    .line 171
    .line 172
    if-eqz v1, :cond_e

    .line 173
    .line 174
    iget-boolean v2, v1, Lfmv;->e:Z

    .line 175
    .line 176
    if-eqz v2, :cond_d

    .line 177
    .line 178
    iget-boolean v2, v1, Lfmv;->d:Z

    .line 179
    .line 180
    if-nez v2, :cond_d

    .line 181
    .line 182
    iget-object v2, v1, Lfmv;->k:Lnrb;

    .line 183
    .line 184
    invoke-virtual {v2}, Lnrb;->k()Z

    .line 185
    .line 186
    .line 187
    move-result v5

    .line 188
    if-eqz v5, :cond_d

    .line 189
    .line 190
    invoke-virtual {v2}, Lnrb;->j()Z

    .line 191
    .line 192
    .line 193
    move-result v2

    .line 194
    if-eqz v2, :cond_d

    .line 195
    .line 196
    iget-object v2, v1, Lfmv;->i:Lpfx;

    .line 197
    .line 198
    iput-object p1, v1, Lfmv;->i:Lpfx;

    .line 199
    .line 200
    invoke-static {p1, v2}, Llut;->J(Lpfx;Lpfx;)Z

    .line 201
    .line 202
    .line 203
    move-result v5

    .line 204
    const/16 v6, 0x8

    .line 205
    .line 206
    const-string v7, "handleAppInputContextChanged"

    .line 207
    .line 208
    const-string v8, "com/google/android/apps/inputmethod/libs/agenticdictation/ui/impl/DefaultAgenticDictationPromoManager"

    .line 209
    .line 210
    const-string v9, "DefaultAgenticDictationPromoManager.java"

    .line 211
    .line 212
    if-eqz v5, :cond_7

    .line 213
    .line 214
    invoke-virtual {v1}, Lfmv;->b()V

    .line 215
    .line 216
    .line 217
    invoke-static {v2}, Lfmv;->a(Lpfx;)I

    .line 218
    .line 219
    .line 220
    move-result v0

    .line 221
    sget-object v2, Lndf;->m:Lomh;

    .line 222
    .line 223
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    .line 224
    .line 225
    .line 226
    move-result-object v2

    .line 227
    check-cast v2, Ljava/lang/Long;

    .line 228
    .line 229
    invoke-virtual {v2}, Ljava/lang/Long;->longValue()J

    .line 230
    .line 231
    .line 232
    move-result-wide v4

    .line 233
    int-to-long v10, v0

    .line 234
    cmp-long v4, v10, v4

    .line 235
    .line 236
    not-int v5, v4

    .line 237
    ushr-int/lit8 v5, v5, 0x1f

    .line 238
    .line 239
    sget-object v10, Lfmv;->a:Lxhg;

    .line 240
    .line 241
    invoke-virtual {v10}, Lxgw;->b()Lxhu;

    .line 242
    .line 243
    .line 244
    move-result-object v11

    .line 245
    check-cast v11, Lxhd;

    .line 246
    .line 247
    const/16 v12, 0x11a

    .line 248
    .line 249
    invoke-interface {v11, v8, v7, v12, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 250
    .line 251
    .line 252
    move-result-object v11

    .line 253
    check-cast v11, Lxhd;

    .line 254
    .line 255
    invoke-static {v5}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 256
    .line 257
    .line 258
    move-result-object v5

    .line 259
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 260
    .line 261
    .line 262
    move-result-object v0

    .line 263
    const-string v12, "handleAppInputContextChanged (SEND): reachedMinBytes=%s (previousLength=%d, min=%d)"

    .line 264
    .line 265
    invoke-interface {v11, v12, v5, v0, v2}, Lxhd;->O(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 266
    .line 267
    .line 268
    if-ltz v4, :cond_e

    .line 269
    .line 270
    iput-boolean v3, v1, Lfmv;->h:Z

    .line 271
    .line 272
    invoke-virtual {v10}, Lxgw;->b()Lxhu;

    .line 273
    .line 274
    .line 275
    move-result-object v0

    .line 276
    check-cast v0, Lxhd;

    .line 277
    .line 278
    const/16 v2, 0x11f

    .line 279
    .line 280
    invoke-interface {v0, v8, v7, v2, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 281
    .line 282
    .line 283
    move-result-object v0

    .line 284
    check-cast v0, Lxhd;

    .line 285
    .line 286
    const-string v2, "Scheduling maybeShowPromoBanner on SEND in %d ms"

    .line 287
    .line 288
    const-wide/16 v3, 0x1f4

    .line 289
    .line 290
    invoke-interface {v0, v2, v3, v4}, Lxhd;->v(Ljava/lang/String;J)V

    .line 291
    .line 292
    .line 293
    sget-object v0, Lnqi;->a:Lnqi;

    .line 294
    .line 295
    new-instance v2, Lfll;

    .line 296
    .line 297
    invoke-direct {v2, v1, v6}, Lfll;-><init>(Ljava/lang/Object;I)V

    .line 298
    .line 299
    .line 300
    sget-object v5, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 301
    .line 302
    invoke-interface {v0, v2, v3, v4, v5}, Lycf;->a(Ljava/lang/Runnable;JLjava/util/concurrent/TimeUnit;)Lycd;

    .line 303
    .line 304
    .line 305
    move-result-object v0

    .line 306
    iput-object v0, v1, Lfmv;->g:Ljava/util/concurrent/ScheduledFuture;

    .line 307
    .line 308
    goto/16 :goto_4

    .line 309
    .line 310
    :cond_7
    iget-boolean v2, v1, Lfmv;->h:Z

    .line 311
    .line 312
    if-eqz v2, :cond_8

    .line 313
    .line 314
    invoke-virtual {p1}, Lpfx;->n()Z

    .line 315
    .line 316
    .line 317
    move-result v2

    .line 318
    if-nez v2, :cond_e

    .line 319
    .line 320
    :cond_8
    invoke-static {p1}, Lfmv;->a(Lpfx;)I

    .line 321
    .line 322
    .line 323
    move-result v2

    .line 324
    sget-object v5, Lndf;->m:Lomh;

    .line 325
    .line 326
    invoke-interface {v5}, Lomh;->g()Ljava/lang/Object;

    .line 327
    .line 328
    .line 329
    move-result-object v5

    .line 330
    check-cast v5, Ljava/lang/Long;

    .line 331
    .line 332
    invoke-virtual {v5}, Ljava/lang/Long;->longValue()J

    .line 333
    .line 334
    .line 335
    move-result-wide v10

    .line 336
    int-to-long v12, v2

    .line 337
    cmp-long v2, v12, v10

    .line 338
    .line 339
    if-gez v2, :cond_9

    .line 340
    .line 341
    invoke-virtual {v1}, Lfmv;->b()V

    .line 342
    .line 343
    .line 344
    goto/16 :goto_4

    .line 345
    .line 346
    :cond_9
    invoke-virtual {p1}, Lpfx;->k()Ljava/lang/CharSequence;

    .line 347
    .line 348
    .line 349
    move-result-object v2

    .line 350
    if-eqz v2, :cond_c

    .line 351
    .line 352
    invoke-interface {v2}, Ljava/lang/CharSequence;->length()I

    .line 353
    .line 354
    .line 355
    move-result v5

    .line 356
    if-eqz v5, :cond_c

    .line 357
    .line 358
    invoke-interface {v2}, Ljava/lang/CharSequence;->length()I

    .line 359
    .line 360
    .line 361
    move-result v5

    .line 362
    add-int/lit8 v10, v5, -0x3

    .line 363
    .line 364
    invoke-static {v4, v10}, Ljava/lang/Math;->max(II)I

    .line 365
    .line 366
    .line 367
    move-result v4

    .line 368
    add-int/lit8 v5, v5, -0x1

    .line 369
    .line 370
    :goto_3
    if-lt v5, v4, :cond_c

    .line 371
    .line 372
    invoke-interface {v2, v5}, Ljava/lang/CharSequence;->charAt(I)C

    .line 373
    .line 374
    .line 375
    move-result v10

    .line 376
    invoke-static {v10}, Ljava/lang/Character;->isWhitespace(C)Z

    .line 377
    .line 378
    .line 379
    move-result v10

    .line 380
    if-eqz v10, :cond_a

    .line 381
    .line 382
    add-int/lit8 v5, v5, -0x1

    .line 383
    .line 384
    goto :goto_3

    .line 385
    :cond_a
    add-int/2addr v5, v3

    .line 386
    invoke-static {v2, v5}, Ljava/lang/Character;->codePointBefore(Ljava/lang/CharSequence;I)I

    .line 387
    .line 388
    .line 389
    move-result v2

    .line 390
    const/16 v3, 0x23

    .line 391
    .line 392
    invoke-static {v2, v3}, La$$ExternalSyntheticApiModelOutline1;->m(II)Z

    .line 393
    .line 394
    .line 395
    move-result v2

    .line 396
    if-eqz v2, :cond_c

    .line 397
    .line 398
    iget-object v0, v0, Lpgc;->i:Lpgb;

    .line 399
    .line 400
    sget-object v2, Lpgb;->b:Lpgb;

    .line 401
    .line 402
    if-eq v0, v2, :cond_b

    .line 403
    .line 404
    sget-object v2, Lpgb;->c:Lpgb;

    .line 405
    .line 406
    if-ne v0, v2, :cond_e

    .line 407
    .line 408
    :cond_b
    invoke-virtual {v1}, Lfmv;->b()V

    .line 409
    .line 410
    .line 411
    sget-object v0, Lndf;->n:Lomh;

    .line 412
    .line 413
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 414
    .line 415
    .line 416
    move-result-object v0

    .line 417
    check-cast v0, Ljava/lang/Long;

    .line 418
    .line 419
    invoke-virtual {v0}, Ljava/lang/Long;->longValue()J

    .line 420
    .line 421
    .line 422
    move-result-wide v2

    .line 423
    sget-object v0, Lfmv;->a:Lxhg;

    .line 424
    .line 425
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 426
    .line 427
    .line 428
    move-result-object v0

    .line 429
    check-cast v0, Lxhd;

    .line 430
    .line 431
    const/16 v4, 0x147

    .line 432
    .line 433
    invoke-interface {v0, v8, v7, v4, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 434
    .line 435
    .line 436
    move-result-object v0

    .line 437
    check-cast v0, Lxhd;

    .line 438
    .line 439
    const-string v4, "Scheduling maybeShowPromoBanner in %d ms"

    .line 440
    .line 441
    invoke-interface {v0, v4, v2, v3}, Lxhd;->v(Ljava/lang/String;J)V

    .line 442
    .line 443
    .line 444
    sget-object v0, Lnqi;->a:Lnqi;

    .line 445
    .line 446
    new-instance v4, Lfll;

    .line 447
    .line 448
    invoke-direct {v4, v1, v6}, Lfll;-><init>(Ljava/lang/Object;I)V

    .line 449
    .line 450
    .line 451
    sget-object v5, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 452
    .line 453
    invoke-interface {v0, v4, v2, v3, v5}, Lycf;->a(Ljava/lang/Runnable;JLjava/util/concurrent/TimeUnit;)Lycd;

    .line 454
    .line 455
    .line 456
    move-result-object v0

    .line 457
    iput-object v0, v1, Lfmv;->g:Ljava/util/concurrent/ScheduledFuture;

    .line 458
    .line 459
    goto :goto_4

    .line 460
    :cond_c
    invoke-virtual {v1}, Lfmv;->b()V

    .line 461
    .line 462
    .line 463
    goto :goto_4

    .line 464
    :cond_d
    invoke-virtual {v1}, Lfmv;->b()V

    .line 465
    .line 466
    .line 467
    :cond_e
    :goto_4
    iput-object p1, p0, Lfiu;->o:Lpfx;

    .line 468
    .line 469
    iget-object p1, p0, Lfiu;->h:Landroid/view/inputmethod/EditorInfo;

    .line 470
    .line 471
    iput-object p1, p0, Lfiu;->p:Landroid/view/inputmethod/EditorInfo;

    .line 472
    .line 473
    :cond_f
    return-void
.end method
