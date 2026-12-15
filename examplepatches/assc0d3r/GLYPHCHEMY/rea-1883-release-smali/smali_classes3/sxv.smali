.class public final synthetic Lsxv;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyag;


# instance fields
.field public final synthetic a:Lsxy;

.field public final synthetic b:Lkyo;


# direct methods
.method public synthetic constructor <init>(Lsxy;Lkyo;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lsxv;->a:Lsxy;

    .line 5
    .line 6
    iput-object p2, p0, Lsxv;->b:Lkyo;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a()Lycb;
    .locals 20

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget-object v1, v0, Lsxv;->b:Lkyo;

    .line 4
    .line 5
    iget v2, v1, Lkyo;->c:I

    .line 6
    .line 7
    invoke-static {v2}, Lkyf;->a(I)Lkyf;

    .line 8
    .line 9
    .line 10
    move-result-object v2

    .line 11
    invoke-virtual {v2}, Lkyf;->ordinal()I

    .line 12
    .line 13
    .line 14
    move-result v2

    .line 15
    iget-object v0, v0, Lsxv;->a:Lsxy;

    .line 16
    .line 17
    const/4 v3, 0x6

    .line 18
    const/16 v4, 0xd

    .line 19
    .line 20
    const/4 v5, 0x4

    .line 21
    const/4 v6, 0x7

    .line 22
    const/4 v7, 0x0

    .line 23
    const/4 v8, 0x3

    .line 24
    const/4 v9, 0x2

    .line 25
    const/4 v10, 0x0

    .line 26
    const-string v11, "KeyboardEventHandler.java"

    .line 27
    .line 28
    const-string v12, "com/google/android/libraries/inputmethod/voice/smartdictation/service/interaction/KeyboardEventHandler"

    .line 29
    .line 30
    const/4 v13, 0x1

    .line 31
    packed-switch v2, :pswitch_data_0

    .line 32
    .line 33
    .line 34
    new-instance v0, Ljava/lang/RuntimeException;

    .line 35
    .line 36
    invoke-direct {v0, v10, v10}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 37
    .line 38
    .line 39
    throw v0

    .line 40
    :pswitch_0
    sget-object v0, Lsxy;->a:Lxhg;

    .line 41
    .line 42
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 43
    .line 44
    .line 45
    move-result-object v0

    .line 46
    check-cast v0, Lxhd;

    .line 47
    .line 48
    const-string v1, "dispatchEvent"

    .line 49
    .line 50
    const/16 v2, 0xd7

    .line 51
    .line 52
    invoke-interface {v0, v12, v1, v2, v11}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 53
    .line 54
    .line 55
    move-result-object v0

    .line 56
    check-cast v0, Lxhd;

    .line 57
    .line 58
    const-string v1, "KeyboardEvent.event oneof not set [SD]"

    .line 59
    .line 60
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 61
    .line 62
    .line 63
    sget-object v0, Lybx;->a:Lycb;

    .line 64
    .line 65
    return-object v0

    .line 66
    :pswitch_1
    iget v2, v1, Lkyo;->c:I

    .line 67
    .line 68
    const/16 v3, 0xb

    .line 69
    .line 70
    if-ne v2, v3, :cond_0

    .line 71
    .line 72
    iget-object v1, v1, Lkyo;->d:Ljava/lang/Object;

    .line 73
    .line 74
    check-cast v1, Lkyi;

    .line 75
    .line 76
    goto :goto_0

    .line 77
    :cond_0
    sget-object v1, Lkyi;->a:Lkyi;

    .line 78
    .line 79
    :goto_0
    sget-object v2, Lsxy;->a:Lxhg;

    .line 80
    .line 81
    invoke-virtual {v2}, Lxgw;->b()Lxhu;

    .line 82
    .line 83
    .line 84
    move-result-object v2

    .line 85
    check-cast v2, Lxhd;

    .line 86
    .line 87
    const-string v3, "handleJarvisState"

    .line 88
    .line 89
    const/16 v4, 0x159

    .line 90
    .line 91
    invoke-interface {v2, v12, v3, v4, v11}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 92
    .line 93
    .line 94
    move-result-object v2

    .line 95
    move-object v11, v2

    .line 96
    check-cast v11, Lxhd;

    .line 97
    .line 98
    iget v2, v1, Lkyi;->b:I

    .line 99
    .line 100
    invoke-static {v2}, Lkyh;->b(I)Lkyh;

    .line 101
    .line 102
    .line 103
    move-result-object v2

    .line 104
    if-nez v2, :cond_1

    .line 105
    .line 106
    sget-object v2, Lkyh;->j:Lkyh;

    .line 107
    .line 108
    :cond_1
    new-instance v13, Luuk;

    .line 109
    .line 110
    invoke-direct {v13, v2}, Luuk;-><init>(Ljava/lang/Enum;)V

    .line 111
    .line 112
    .line 113
    iget-boolean v2, v1, Lkyi;->c:Z

    .line 114
    .line 115
    invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 116
    .line 117
    .line 118
    move-result-object v14

    .line 119
    iget-boolean v2, v1, Lkyi;->d:Z

    .line 120
    .line 121
    invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 122
    .line 123
    .line 124
    move-result-object v15

    .line 125
    iget-boolean v2, v1, Lkyi;->e:Z

    .line 126
    .line 127
    invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 128
    .line 129
    .line 130
    move-result-object v16

    .line 131
    iget-boolean v2, v1, Lkyi;->f:Z

    .line 132
    .line 133
    invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 134
    .line 135
    .line 136
    move-result-object v17

    .line 137
    iget-boolean v2, v1, Lkyi;->g:Z

    .line 138
    .line 139
    invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 140
    .line 141
    .line 142
    move-result-object v18

    .line 143
    iget v2, v1, Lkyi;->h:I

    .line 144
    .line 145
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 146
    .line 147
    .line 148
    move-result-object v19

    .line 149
    const-string v12, "Handling JarvisState. UiState=%s, undo_available=%s, can_show_proofread_suggestion=%s, can_be_activated=%s, more_fixes_available=%s, draft_selected_in_drafts_ui_session=%s, num_fixes_available=%s [SD]"

    .line 150
    .line 151
    invoke-interface/range {v11 .. v19}, Lxhd;->S(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 152
    .line 153
    .line 154
    iget-object v2, v0, Lsxy;->f:Ltad;

    .line 155
    .line 156
    invoke-interface {v2, v1}, Ltad;->j(Lkyi;)V

    .line 157
    .line 158
    .line 159
    new-instance v2, Lfyd;

    .line 160
    .line 161
    const/16 v3, 0xc

    .line 162
    .line 163
    invoke-direct {v2, v0, v1, v3, v10}, Lfyd;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 164
    .line 165
    .line 166
    new-instance v1, Ljuo;

    .line 167
    .line 168
    const/16 v3, 0x11

    .line 169
    .line 170
    invoke-direct {v1, v3}, Ljuo;-><init>(I)V

    .line 171
    .line 172
    .line 173
    invoke-virtual {v0, v2, v1}, Lsxy;->d(Lyah;Ljava/lang/Runnable;)Lycb;

    .line 174
    .line 175
    .line 176
    move-result-object v0

    .line 177
    return-object v0

    .line 178
    :pswitch_2
    iget v2, v1, Lkyo;->c:I

    .line 179
    .line 180
    const/16 v4, 0x9

    .line 181
    .line 182
    if-ne v2, v4, :cond_7

    .line 183
    .line 184
    iget-object v1, v1, Lkyo;->d:Ljava/lang/Object;

    .line 185
    .line 186
    check-cast v1, Ljava/lang/Integer;

    .line 187
    .line 188
    invoke-virtual {v1}, Ljava/lang/Integer;->intValue()I

    .line 189
    .line 190
    .line 191
    move-result v1

    .line 192
    if-eqz v1, :cond_6

    .line 193
    .line 194
    const/4 v2, 0x5

    .line 195
    if-eq v1, v2, :cond_5

    .line 196
    .line 197
    if-eq v1, v3, :cond_4

    .line 198
    .line 199
    if-eq v1, v6, :cond_3

    .line 200
    .line 201
    const/16 v2, 0x8

    .line 202
    .line 203
    if-eq v1, v2, :cond_2

    .line 204
    .line 205
    packed-switch v1, :pswitch_data_1

    .line 206
    .line 207
    .line 208
    goto :goto_1

    .line 209
    :pswitch_3
    sget-object v10, Lkyl;->d:Lkyl;

    .line 210
    .line 211
    goto :goto_1

    .line 212
    :pswitch_4
    sget-object v10, Lkyl;->c:Lkyl;

    .line 213
    .line 214
    goto :goto_1

    .line 215
    :pswitch_5
    sget-object v10, Lkyl;->k:Lkyl;

    .line 216
    .line 217
    goto :goto_1

    .line 218
    :pswitch_6
    sget-object v10, Lkyl;->j:Lkyl;

    .line 219
    .line 220
    goto :goto_1

    .line 221
    :pswitch_7
    sget-object v10, Lkyl;->i:Lkyl;

    .line 222
    .line 223
    goto :goto_1

    .line 224
    :pswitch_8
    sget-object v10, Lkyl;->b:Lkyl;

    .line 225
    .line 226
    goto :goto_1

    .line 227
    :cond_2
    sget-object v10, Lkyl;->h:Lkyl;

    .line 228
    .line 229
    goto :goto_1

    .line 230
    :cond_3
    sget-object v10, Lkyl;->g:Lkyl;

    .line 231
    .line 232
    goto :goto_1

    .line 233
    :cond_4
    sget-object v10, Lkyl;->f:Lkyl;

    .line 234
    .line 235
    goto :goto_1

    .line 236
    :cond_5
    sget-object v10, Lkyl;->e:Lkyl;

    .line 237
    .line 238
    goto :goto_1

    .line 239
    :cond_6
    sget-object v10, Lkyl;->a:Lkyl;

    .line 240
    .line 241
    :goto_1
    if-nez v10, :cond_8

    .line 242
    .line 243
    sget-object v10, Lkyl;->l:Lkyl;

    .line 244
    .line 245
    goto :goto_2

    .line 246
    :cond_7
    sget-object v10, Lkyl;->a:Lkyl;

    .line 247
    .line 248
    :cond_8
    :goto_2
    iget-object v1, v0, Lsxy;->p:Lkyd;

    .line 249
    .line 250
    invoke-static {v1}, Lvki;->bf(Lkyd;)Z

    .line 251
    .line 252
    .line 253
    move-result v1

    .line 254
    if-eqz v1, :cond_b

    .line 255
    .line 256
    iget-object v1, v0, Lsxy;->h:Labso;

    .line 257
    .line 258
    invoke-interface {v1}, Labso;->get()Ljava/lang/Object;

    .line 259
    .line 260
    .line 261
    move-result-object v1

    .line 262
    check-cast v1, Ltem;

    .line 263
    .line 264
    iget-object v2, v0, Lsxy;->t:Luci;

    .line 265
    .line 266
    invoke-virtual {v2}, Luci;->n()Lszc;

    .line 267
    .line 268
    .line 269
    move-result-object v2

    .line 270
    iget-object v2, v2, Lszc;->c:Lesx;

    .line 271
    .line 272
    iget-object v3, v0, Lsxy;->u:Llhc;

    .line 273
    .line 274
    iget-object v5, v3, Llhc;->a:Ljava/lang/Object;

    .line 275
    .line 276
    check-cast v5, Ljava/util/concurrent/atomic/AtomicReference;

    .line 277
    .line 278
    invoke-virtual {v5}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 279
    .line 280
    .line 281
    move-result-object v5

    .line 282
    check-cast v5, Lsyh;

    .line 283
    .line 284
    invoke-virtual {v3}, Llhc;->R()Ljava/util/Map;

    .line 285
    .line 286
    .line 287
    move-result-object v3

    .line 288
    const-string v5, "keyboardConfiguration"

    .line 289
    .line 290
    invoke-static {v2, v5}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 291
    .line 292
    .line 293
    invoke-virtual {v10}, Lkyl;->ordinal()I

    .line 294
    .line 295
    .line 296
    move-result v5

    .line 297
    const-string v6, "logKeyboardUiEvent"

    .line 298
    .line 299
    const-string v11, "com/google/android/libraries/inputmethod/voice/smartdictation/service/logging/KeyboardEventLoggerImpl"

    .line 300
    .line 301
    const-string v12, "KeyboardEventLoggerImpl.kt"

    .line 302
    .line 303
    packed-switch v5, :pswitch_data_2

    .line 304
    .line 305
    .line 306
    new-instance v0, Lacti;

    .line 307
    .line 308
    invoke-direct {v0}, Lacti;-><init>()V

    .line 309
    .line 310
    .line 311
    throw v0

    .line 312
    :pswitch_9
    sget-object v1, Ltem;->a:Lxhg;

    .line 313
    .line 314
    invoke-virtual {v1}, Lxgw;->d()Lxhu;

    .line 315
    .line 316
    .line 317
    move-result-object v1

    .line 318
    const/16 v2, 0x26

    .line 319
    .line 320
    invoke-interface {v1, v11, v6, v2, v12}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 321
    .line 322
    .line 323
    move-result-object v1

    .line 324
    check-cast v1, Lxhd;

    .line 325
    .line 326
    new-instance v2, Luuk;

    .line 327
    .line 328
    invoke-direct {v2, v10}, Luuk;-><init>(Ljava/lang/Enum;)V

    .line 329
    .line 330
    .line 331
    const-string v3, "Unexpected punctuation correction event: %s [SD]"

    .line 332
    .line 333
    invoke-interface {v1, v3, v2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 334
    .line 335
    .line 336
    goto/16 :goto_4

    .line 337
    .line 338
    :pswitch_a
    iget-object v1, v1, Ltem;->b:Lted;

    .line 339
    .line 340
    sget-object v2, Ladoc;->a:Ladoc;

    .line 341
    .line 342
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 343
    .line 344
    .line 345
    move-result-object v2

    .line 346
    iget-object v3, v1, Lted;->b:Lten;

    .line 347
    .line 348
    invoke-virtual {v10}, Lkyl;->ordinal()I

    .line 349
    .line 350
    .line 351
    move-result v3

    .line 352
    if-eq v3, v9, :cond_9

    .line 353
    .line 354
    if-eq v3, v8, :cond_a

    .line 355
    .line 356
    move v8, v13

    .line 357
    goto :goto_3

    .line 358
    :cond_9
    move v8, v9

    .line 359
    :cond_a
    :goto_3
    sget-object v3, Ladoo;->a:Ladoo;

    .line 360
    .line 361
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    .line 362
    .line 363
    .line 364
    move-result-object v3

    .line 365
    invoke-static {v3}, Lzzf;->b(Laawz;)Laaqg;

    .line 366
    .line 367
    .line 368
    move-result-object v3

    .line 369
    iget-object v5, v3, Laaqg;->a:Ljava/lang/Object;

    .line 370
    .line 371
    check-cast v5, Laawz;

    .line 372
    .line 373
    invoke-virtual {v5}, Laawz;->O()V

    .line 374
    .line 375
    .line 376
    iget-object v5, v5, Laawz;->b:Laaxe;

    .line 377
    .line 378
    check-cast v5, Ladoo;

    .line 379
    .line 380
    add-int/lit8 v8, v8, -0x1

    .line 381
    .line 382
    iput v8, v5, Ladoo;->c:I

    .line 383
    .line 384
    iget v6, v5, Ladoo;->b:I

    .line 385
    .line 386
    or-int/2addr v6, v13

    .line 387
    iput v6, v5, Ladoo;->b:I

    .line 388
    .line 389
    invoke-virtual {v3}, Laaqg;->a()Ladoo;

    .line 390
    .line 391
    .line 392
    move-result-object v3

    .line 393
    invoke-virtual {v2}, Laawz;->O()V

    .line 394
    .line 395
    .line 396
    iget-object v5, v2, Laawz;->b:Laaxe;

    .line 397
    .line 398
    check-cast v5, Ladoc;

    .line 399
    .line 400
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 401
    .line 402
    .line 403
    iput-object v3, v5, Ladoc;->r:Ladoo;

    .line 404
    .line 405
    iget v3, v5, Ladoc;->b:I

    .line 406
    .line 407
    const/high16 v6, 0x100000

    .line 408
    .line 409
    or-int/2addr v3, v6

    .line 410
    iput v3, v5, Ladoc;->b:I

    .line 411
    .line 412
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 413
    .line 414
    .line 415
    move-result-object v2

    .line 416
    check-cast v2, Ladoc;

    .line 417
    .line 418
    iget-object v3, v1, Lted;->n:Lqhw;

    .line 419
    .line 420
    sget-object v5, Lsni;->af:Lsni;

    .line 421
    .line 422
    iget-object v6, v1, Lted;->g:Ljava/lang/String;

    .line 423
    .line 424
    new-array v8, v9, [Ljava/lang/Object;

    .line 425
    .line 426
    aput-object v6, v8, v7

    .line 427
    .line 428
    aput-object v2, v8, v13

    .line 429
    .line 430
    invoke-interface {v3, v5, v8}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 431
    .line 432
    .line 433
    iget-object v1, v1, Lted;->i:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 434
    .line 435
    invoke-virtual {v1, v7}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 436
    .line 437
    .line 438
    goto :goto_4

    .line 439
    :pswitch_b
    iget-object v1, v1, Ltem;->c:Ltef;

    .line 440
    .line 441
    invoke-interface {v1, v2, v3}, Ltef;->b(Lesx;Ljava/util/Map;)V

    .line 442
    .line 443
    .line 444
    goto :goto_4

    .line 445
    :pswitch_c
    sget-object v1, Ltem;->a:Lxhg;

    .line 446
    .line 447
    invoke-virtual {v1}, Lxgw;->d()Lxhu;

    .line 448
    .line 449
    .line 450
    move-result-object v1

    .line 451
    const/16 v2, 0x3e

    .line 452
    .line 453
    invoke-interface {v1, v11, v6, v2, v12}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 454
    .line 455
    .line 456
    move-result-object v1

    .line 457
    check-cast v1, Lxhd;

    .line 458
    .line 459
    new-instance v2, Luuk;

    .line 460
    .line 461
    invoke-direct {v2, v10}, Luuk;-><init>(Ljava/lang/Enum;)V

    .line 462
    .line 463
    .line 464
    const-string v3, "Received unknown ui event: %s [SD]"

    .line 465
    .line 466
    invoke-interface {v1, v3, v2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 467
    .line 468
    .line 469
    :cond_b
    :goto_4
    :pswitch_d
    sget-object v1, Lkyl;->b:Lkyl;

    .line 470
    .line 471
    if-ne v10, v1, :cond_d

    .line 472
    .line 473
    iget-object v1, v0, Lsxy;->t:Luci;

    .line 474
    .line 475
    invoke-virtual {v1}, Luci;->n()Lszc;

    .line 476
    .line 477
    .line 478
    move-result-object v1

    .line 479
    iget-object v1, v1, Lszc;->c:Lesx;

    .line 480
    .line 481
    iget-object v1, v1, Lesx;->e:Ljava/lang/String;

    .line 482
    .line 483
    iget-object v2, v0, Lsxy;->u:Llhc;

    .line 484
    .line 485
    invoke-virtual {v2}, Llhc;->R()Ljava/util/Map;

    .line 486
    .line 487
    .line 488
    move-result-object v2

    .line 489
    if-nez v2, :cond_c

    .line 490
    .line 491
    sget-object v0, Lybx;->a:Lycb;

    .line 492
    .line 493
    return-object v0

    .line 494
    :cond_c
    invoke-static {v1}, Ljava/util/Locale;->forLanguageTag(Ljava/lang/String;)Ljava/util/Locale;

    .line 495
    .line 496
    .line 497
    move-result-object v3

    .line 498
    invoke-interface {v2, v3}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 499
    .line 500
    .line 501
    move-result-object v2

    .line 502
    check-cast v2, Lkxh;

    .line 503
    .line 504
    sget-object v3, Lkxh;->D:Lkxh;

    .line 505
    .line 506
    if-ne v2, v3, :cond_d

    .line 507
    .line 508
    iget-object v2, v0, Lsxy;->i:Labso;

    .line 509
    .line 510
    invoke-interface {v2}, Labso;->get()Ljava/lang/Object;

    .line 511
    .line 512
    .line 513
    move-result-object v2

    .line 514
    check-cast v2, Ltdk;

    .line 515
    .line 516
    sget-object v3, Ltee;->b:Ltee;

    .line 517
    .line 518
    new-instance v5, Lrvg;

    .line 519
    .line 520
    invoke-direct {v5, v0, v4}, Lrvg;-><init>(Ljava/lang/Object;I)V

    .line 521
    .line 522
    .line 523
    invoke-virtual {v2, v1, v3, v5}, Ltdk;->c(Ljava/lang/String;Ltee;Ljava/util/function/Consumer;)V

    .line 524
    .line 525
    .line 526
    :cond_d
    sget-object v0, Lybx;->a:Lycb;

    .line 527
    .line 528
    return-object v0

    .line 529
    :pswitch_e
    iget v2, v1, Lkyo;->c:I

    .line 530
    .line 531
    if-ne v2, v6, :cond_e

    .line 532
    .line 533
    iget-object v1, v1, Lkyo;->d:Ljava/lang/Object;

    .line 534
    .line 535
    check-cast v1, Lkyg;

    .line 536
    .line 537
    goto :goto_5

    .line 538
    :cond_e
    sget-object v1, Lkyg;->a:Lkyg;

    .line 539
    .line 540
    :goto_5
    sget-object v2, Lsxy;->a:Lxhg;

    .line 541
    .line 542
    invoke-virtual {v2}, Lxgw;->b()Lxhu;

    .line 543
    .line 544
    .line 545
    move-result-object v2

    .line 546
    check-cast v2, Lxhd;

    .line 547
    .line 548
    const-string v5, "handleFieldChangedEvent"

    .line 549
    .line 550
    const/16 v7, 0x1f4

    .line 551
    .line 552
    invoke-interface {v2, v12, v5, v7, v11}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 553
    .line 554
    .line 555
    move-result-object v2

    .line 556
    check-cast v2, Lxhd;

    .line 557
    .line 558
    iget-object v5, v1, Lkyg;->c:Lesx;

    .line 559
    .line 560
    if-nez v5, :cond_f

    .line 561
    .line 562
    sget-object v5, Lesx;->a:Lesx;

    .line 563
    .line 564
    :cond_f
    iget-object v5, v5, Lesx;->h:Ljava/lang/String;

    .line 565
    .line 566
    iget-object v7, v1, Lkyg;->c:Lesx;

    .line 567
    .line 568
    if-nez v7, :cond_10

    .line 569
    .line 570
    sget-object v7, Lesx;->a:Lesx;

    .line 571
    .line 572
    :cond_10
    iget v7, v7, Lesx;->g:I

    .line 573
    .line 574
    int-to-long v9, v7

    .line 575
    new-instance v7, Luug;

    .line 576
    .line 577
    invoke-direct {v7, v9, v10}, Luug;-><init>(J)V

    .line 578
    .line 579
    .line 580
    iget v9, v1, Lkyg;->d:I

    .line 581
    .line 582
    invoke-static {v9}, Lkyp;->b(I)Lkyp;

    .line 583
    .line 584
    .line 585
    move-result-object v9

    .line 586
    if-nez v9, :cond_11

    .line 587
    .line 588
    sget-object v9, Lkyp;->t:Lkyp;

    .line 589
    .line 590
    :cond_11
    new-instance v10, Luuk;

    .line 591
    .line 592
    invoke-direct {v10, v9}, Luuk;-><init>(Ljava/lang/Enum;)V

    .line 593
    .line 594
    .line 595
    const-string v9, "Handling FieldChangedEvent: fgPkg=%s, fieldType=%s, interactionType=%s [SD]"

    .line 596
    .line 597
    invoke-interface {v2, v9, v5, v7, v10}, Lxhd;->O(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 598
    .line 599
    .line 600
    iget-object v2, v0, Lsxy;->t:Luci;

    .line 601
    .line 602
    iget-object v5, v1, Lkyg;->c:Lesx;

    .line 603
    .line 604
    if-nez v5, :cond_12

    .line 605
    .line 606
    sget-object v5, Lesx;->a:Lesx;

    .line 607
    .line 608
    :cond_12
    invoke-virtual {v2, v5}, Luci;->p(Lesx;)V

    .line 609
    .line 610
    .line 611
    iget-object v2, v0, Lsxy;->f:Ltad;

    .line 612
    .line 613
    iget v5, v1, Lkyg;->d:I

    .line 614
    .line 615
    invoke-static {v5}, Lkyp;->b(I)Lkyp;

    .line 616
    .line 617
    .line 618
    move-result-object v5

    .line 619
    if-nez v5, :cond_13

    .line 620
    .line 621
    sget-object v5, Lkyp;->t:Lkyp;

    .line 622
    .line 623
    :cond_13
    invoke-interface {v2, v5}, Ltad;->k(Lkyp;)V

    .line 624
    .line 625
    .line 626
    sget-object v2, Lybx;->a:Lycb;

    .line 627
    .line 628
    iget v5, v1, Lkyg;->d:I

    .line 629
    .line 630
    invoke-static {v5}, Lkyp;->b(I)Lkyp;

    .line 631
    .line 632
    .line 633
    move-result-object v5

    .line 634
    if-nez v5, :cond_14

    .line 635
    .line 636
    sget-object v5, Lkyp;->t:Lkyp;

    .line 637
    .line 638
    :cond_14
    invoke-virtual {v5}, Lkyp;->ordinal()I

    .line 639
    .line 640
    .line 641
    move-result v5

    .line 642
    if-eq v5, v8, :cond_16

    .line 643
    .line 644
    if-eq v5, v6, :cond_15

    .line 645
    .line 646
    if-ne v5, v4, :cond_17

    .line 647
    .line 648
    :cond_15
    iget-object v2, v0, Lsxy;->q:Lsqi;

    .line 649
    .line 650
    invoke-virtual {v2}, Lsqi;->b()Lycb;

    .line 651
    .line 652
    .line 653
    move-result-object v2

    .line 654
    new-instance v3, Llbd;

    .line 655
    .line 656
    const/16 v4, 0xe

    .line 657
    .line 658
    invoke-direct {v3, v0, v1, v4}, Llbd;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 659
    .line 660
    .line 661
    iget-object v0, v0, Lsxy;->k:Lycf;

    .line 662
    .line 663
    sget v1, Lyab;->c:I

    .line 664
    .line 665
    new-instance v1, Lxzz;

    .line 666
    .line 667
    invoke-direct {v1, v2, v3}, Lxzz;-><init>(Lycb;Lyah;)V

    .line 668
    .line 669
    .line 670
    invoke-static {v0, v1}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 671
    .line 672
    .line 673
    move-result-object v0

    .line 674
    invoke-interface {v2, v1, v0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 675
    .line 676
    .line 677
    goto/16 :goto_c

    .line 678
    .line 679
    :cond_16
    iget-object v1, v0, Lsxy;->g:Ltea;

    .line 680
    .line 681
    iget-object v2, v0, Lsxy;->p:Lkyd;

    .line 682
    .line 683
    invoke-interface {v1, v2}, Ltea;->b(Lkyd;)V

    .line 684
    .line 685
    .line 686
    sget-object v1, Labat;->k:Labat;

    .line 687
    .line 688
    new-instance v2, Lsrt;

    .line 689
    .line 690
    invoke-direct {v2, v1, v3}, Lsrt;-><init>(Ljava/lang/Object;I)V

    .line 691
    .line 692
    .line 693
    new-instance v1, Ljuo;

    .line 694
    .line 695
    const/16 v3, 0x13

    .line 696
    .line 697
    invoke-direct {v1, v3}, Ljuo;-><init>(I)V

    .line 698
    .line 699
    .line 700
    invoke-virtual {v0, v2, v1}, Lsxy;->d(Lyah;Ljava/lang/Runnable;)Lycb;

    .line 701
    .line 702
    .line 703
    move-result-object v2

    .line 704
    :cond_17
    new-instance v1, Lsnv;

    .line 705
    .line 706
    invoke-direct {v1, v0, v8}, Lsnv;-><init>(Ljava/lang/Object;I)V

    .line 707
    .line 708
    .line 709
    iget-object v0, v0, Lsxy;->k:Lycf;

    .line 710
    .line 711
    sget v3, Lyab;->c:I

    .line 712
    .line 713
    new-instance v3, Lxzz;

    .line 714
    .line 715
    invoke-direct {v3, v2, v1}, Lxzz;-><init>(Lycb;Lyah;)V

    .line 716
    .line 717
    .line 718
    invoke-static {v0, v3}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 719
    .line 720
    .line 721
    move-result-object v0

    .line 722
    invoke-interface {v2, v3, v0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 723
    .line 724
    .line 725
    move-object v0, v3

    .line 726
    return-object v0

    .line 727
    :pswitch_f
    sget-object v1, Lsxy;->a:Lxhg;

    .line 728
    .line 729
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 730
    .line 731
    .line 732
    move-result-object v1

    .line 733
    check-cast v1, Lxhd;

    .line 734
    .line 735
    const-string v2, "handleDictationPause"

    .line 736
    .line 737
    const/16 v3, 0x1ea

    .line 738
    .line 739
    invoke-interface {v1, v12, v2, v3, v11}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 740
    .line 741
    .line 742
    move-result-object v1

    .line 743
    check-cast v1, Lxhd;

    .line 744
    .line 745
    const-string v2, "Handling DictationPauseRequest [SD]"

    .line 746
    .line 747
    invoke-interface {v1, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 748
    .line 749
    .line 750
    new-instance v1, Llax;

    .line 751
    .line 752
    const/16 v2, 0x12

    .line 753
    .line 754
    invoke-direct {v1, v2}, Llax;-><init>(I)V

    .line 755
    .line 756
    .line 757
    new-instance v2, Leux;

    .line 758
    .line 759
    invoke-direct {v2, v4}, Leux;-><init>(I)V

    .line 760
    .line 761
    .line 762
    invoke-virtual {v0, v1, v2}, Lsxy;->d(Lyah;Ljava/lang/Runnable;)Lycb;

    .line 763
    .line 764
    .line 765
    move-result-object v0

    .line 766
    return-object v0

    .line 767
    :pswitch_10
    sget-object v1, Lsxy;->a:Lxhg;

    .line 768
    .line 769
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 770
    .line 771
    .line 772
    move-result-object v1

    .line 773
    check-cast v1, Lxhd;

    .line 774
    .line 775
    const-string v2, "handleDictationEnd"

    .line 776
    .line 777
    const/16 v3, 0x1df

    .line 778
    .line 779
    invoke-interface {v1, v12, v2, v3, v11}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 780
    .line 781
    .line 782
    move-result-object v1

    .line 783
    check-cast v1, Lxhd;

    .line 784
    .line 785
    const-string v2, "Handling DictationEndRequest [SD]"

    .line 786
    .line 787
    invoke-interface {v1, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 788
    .line 789
    .line 790
    iget-object v1, v0, Lsxy;->p:Lkyd;

    .line 791
    .line 792
    sget-object v2, Lkyd;->a:Lkyd;

    .line 793
    .line 794
    iput-object v2, v0, Lsxy;->p:Lkyd;

    .line 795
    .line 796
    iget-object v2, v0, Lsxy;->g:Ltea;

    .line 797
    .line 798
    sget-object v3, Lkxc;->b:Lkxc;

    .line 799
    .line 800
    invoke-interface {v2, v3, v1}, Ltea;->z(Lkxc;Lkyd;)V

    .line 801
    .line 802
    .line 803
    sget-object v1, Labat;->c:Labat;

    .line 804
    .line 805
    invoke-virtual {v0, v1}, Lsxy;->a(Labat;)Lycb;

    .line 806
    .line 807
    .line 808
    move-result-object v0

    .line 809
    return-object v0

    .line 810
    :pswitch_11
    iget v2, v1, Lkyo;->c:I

    .line 811
    .line 812
    if-ne v2, v5, :cond_18

    .line 813
    .line 814
    iget-object v2, v1, Lkyo;->d:Ljava/lang/Object;

    .line 815
    .line 816
    check-cast v2, Lkye;

    .line 817
    .line 818
    goto :goto_6

    .line 819
    :cond_18
    sget-object v2, Lkye;->a:Lkye;

    .line 820
    .line 821
    :goto_6
    sget-object v3, Lkxc;->b:Lkxc;

    .line 822
    .line 823
    iget-object v1, v1, Lkyo;->e:Laawq;

    .line 824
    .line 825
    if-nez v1, :cond_19

    .line 826
    .line 827
    sget-object v1, Laawq;->a:Laawq;

    .line 828
    .line 829
    :cond_19
    invoke-static {v1}, Laatr;->h(Laawq;)Lj$/time/Duration;

    .line 830
    .line 831
    .line 832
    move-result-object v1

    .line 833
    invoke-virtual {v0, v2, v3, v1}, Lsxy;->b(Lkye;Lkxc;Lj$/time/Duration;)Lycb;

    .line 834
    .line 835
    .line 836
    move-result-object v0

    .line 837
    return-object v0

    .line 838
    :pswitch_12
    iget v2, v1, Lkyo;->c:I

    .line 839
    .line 840
    if-ne v2, v8, :cond_1a

    .line 841
    .line 842
    iget-object v1, v1, Lkyo;->d:Ljava/lang/Object;

    .line 843
    .line 844
    check-cast v1, Lkyb;

    .line 845
    .line 846
    goto :goto_7

    .line 847
    :cond_1a
    sget-object v1, Lkyb;->a:Lkyb;

    .line 848
    .line 849
    :goto_7
    iget v2, v1, Lkyb;->b:I

    .line 850
    .line 851
    and-int/2addr v2, v13

    .line 852
    if-eqz v2, :cond_21

    .line 853
    .line 854
    new-instance v2, Lwys;

    .line 855
    .line 856
    invoke-direct {v2, v5}, Lwym;-><init>(I)V

    .line 857
    .line 858
    .line 859
    iget-object v3, v1, Lkyb;->c:Laavs;

    .line 860
    .line 861
    if-nez v3, :cond_1b

    .line 862
    .line 863
    sget-object v3, Laavs;->a:Laavs;

    .line 864
    .line 865
    :cond_1b
    invoke-static {v3}, Ltjk;->a(Laavs;)Lkxr;

    .line 866
    .line 867
    .line 868
    move-result-object v3

    .line 869
    sget-object v4, Lsxy;->a:Lxhg;

    .line 870
    .line 871
    invoke-virtual {v4}, Lxgw;->b()Lxhu;

    .line 872
    .line 873
    .line 874
    move-result-object v4

    .line 875
    check-cast v4, Lxhd;

    .line 876
    .line 877
    const-string v5, "handleButtonPressedEvent"

    .line 878
    .line 879
    const/16 v6, 0x1b4

    .line 880
    .line 881
    invoke-interface {v4, v12, v5, v6, v11}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 882
    .line 883
    .line 884
    move-result-object v4

    .line 885
    check-cast v4, Lxhd;

    .line 886
    .line 887
    new-instance v5, Luuk;

    .line 888
    .line 889
    invoke-direct {v5, v3}, Luuk;-><init>(Ljava/lang/Enum;)V

    .line 890
    .line 891
    .line 892
    const-string v6, "Handling ButtonPressedEvent: %s [SD]"

    .line 893
    .line 894
    invoke-interface {v4, v6, v5}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 895
    .line 896
    .line 897
    sget-object v4, Lkxr;->b:Lkxr;

    .line 898
    .line 899
    invoke-virtual {v3, v4}, Lkxr;->equals(Ljava/lang/Object;)Z

    .line 900
    .line 901
    .line 902
    move-result v3

    .line 903
    if-eqz v3, :cond_1c

    .line 904
    .line 905
    iget-object v3, v0, Lsxy;->f:Ltad;

    .line 906
    .line 907
    sget-object v4, Labau;->i:Labau;

    .line 908
    .line 909
    invoke-interface {v3, v4}, Ltad;->b(Labau;)Lycb;

    .line 910
    .line 911
    .line 912
    move-result-object v3

    .line 913
    invoke-virtual {v2, v3}, Lwys;->h(Ljava/lang/Object;)V

    .line 914
    .line 915
    .line 916
    :cond_1c
    iget-object v3, v1, Lkyb;->c:Laavs;

    .line 917
    .line 918
    if-nez v3, :cond_1d

    .line 919
    .line 920
    sget-object v3, Laavs;->a:Laavs;

    .line 921
    .line 922
    :cond_1d
    invoke-static {v3}, Ltjb;->a(Laavs;)Lwoj;

    .line 923
    .line 924
    .line 925
    move-result-object v3

    .line 926
    if-eqz v3, :cond_20

    .line 927
    .line 928
    iget-object v4, v3, Lwoj;->c:Ljava/lang/String;

    .line 929
    .line 930
    const-string v5, "java.com.google.android.apps.gsa.nga.api.proto.OverlayLearningCenterButtonPayload"

    .line 931
    .line 932
    invoke-virtual {v4, v5}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 933
    .line 934
    .line 935
    move-result v4

    .line 936
    if-eqz v4, :cond_20

    .line 937
    .line 938
    sget-object v1, Lete;->a:Lete;

    .line 939
    .line 940
    const-class v1, Lete;

    .line 941
    .line 942
    invoke-static {v1}, Laaxe;->H(Ljava/lang/Class;)Laayo;

    .line 943
    .line 944
    .line 945
    move-result-object v1

    .line 946
    invoke-static {v3, v1, v5}, Ltjb;->c(Lwoj;Laayo;Ljava/lang/String;)Ljava/lang/Object;

    .line 947
    .line 948
    .line 949
    move-result-object v1

    .line 950
    check-cast v1, Lete;

    .line 951
    .line 952
    invoke-static {v1}, Lj$/util/Optional;->ofNullable(Ljava/lang/Object;)Lj$/util/Optional;

    .line 953
    .line 954
    .line 955
    move-result-object v1

    .line 956
    invoke-virtual {v1}, Lj$/util/Optional;->isPresent()Z

    .line 957
    .line 958
    .line 959
    move-result v3

    .line 960
    if-ne v13, v3, :cond_1f

    .line 961
    .line 962
    invoke-virtual {v1}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 963
    .line 964
    .line 965
    move-result-object v1

    .line 966
    check-cast v1, Lete;

    .line 967
    .line 968
    iget v1, v1, Lete;->b:I

    .line 969
    .line 970
    invoke-static {v1}, Lkxr;->b(I)Lkxr;

    .line 971
    .line 972
    .line 973
    move-result-object v1

    .line 974
    if-nez v1, :cond_1e

    .line 975
    .line 976
    sget-object v1, Lkxr;->I:Lkxr;

    .line 977
    .line 978
    :cond_1e
    invoke-static {v1}, Lj$/util/Optional;->ofNullable(Ljava/lang/Object;)Lj$/util/Optional;

    .line 979
    .line 980
    .line 981
    move-result-object v1

    .line 982
    :cond_1f
    sget-object v3, Lkxr;->a:Lkxr;

    .line 983
    .line 984
    invoke-virtual {v1, v3}, Lj$/util/Optional;->orElse(Ljava/lang/Object;)Ljava/lang/Object;

    .line 985
    .line 986
    .line 987
    move-result-object v1

    .line 988
    check-cast v1, Lkxr;

    .line 989
    .line 990
    iget-object v3, v0, Lsxy;->g:Ltea;

    .line 991
    .line 992
    invoke-interface {v3, v1}, Ltea;->x(Lkxr;)V

    .line 993
    .line 994
    .line 995
    iget-object v0, v0, Lsxy;->f:Ltad;

    .line 996
    .line 997
    invoke-interface {v0, v1}, Ltad;->s(Lkxr;)V

    .line 998
    .line 999
    .line 1000
    goto :goto_8

    .line 1001
    :cond_20
    iget-object v3, v0, Lsxy;->g:Ltea;

    .line 1002
    .line 1003
    invoke-interface {v3, v1}, Ltea;->k(Lkyb;)V

    .line 1004
    .line 1005
    .line 1006
    iget-object v0, v0, Lsxy;->q:Lsqi;

    .line 1007
    .line 1008
    new-instance v3, Lsqg;

    .line 1009
    .line 1010
    invoke-direct {v3, v0, v1, v7}, Lsqg;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 1011
    .line 1012
    .line 1013
    invoke-virtual {v0, v3}, Lsqi;->a(Ljava/lang/Runnable;)Lycb;

    .line 1014
    .line 1015
    .line 1016
    move-result-object v0

    .line 1017
    invoke-virtual {v2, v0}, Lwys;->h(Ljava/lang/Object;)V

    .line 1018
    .line 1019
    .line 1020
    :goto_8
    invoke-virtual {v2}, Lwys;->g()Lwyx;

    .line 1021
    .line 1022
    .line 1023
    move-result-object v0

    .line 1024
    invoke-static {v0}, Ltjs;->e(Ljava/lang/Iterable;)Lycb;

    .line 1025
    .line 1026
    .line 1027
    move-result-object v0

    .line 1028
    return-object v0

    .line 1029
    :cond_21
    sget-object v0, Lybx;->a:Lycb;

    .line 1030
    .line 1031
    return-object v0

    .line 1032
    :pswitch_13
    iget v2, v1, Lkyo;->c:I

    .line 1033
    .line 1034
    if-ne v2, v9, :cond_22

    .line 1035
    .line 1036
    iget-object v2, v1, Lkyo;->d:Ljava/lang/Object;

    .line 1037
    .line 1038
    check-cast v2, Ljava/lang/Integer;

    .line 1039
    .line 1040
    invoke-virtual {v2}, Ljava/lang/Integer;->intValue()I

    .line 1041
    .line 1042
    .line 1043
    move-result v2

    .line 1044
    packed-switch v2, :pswitch_data_3

    .line 1045
    .line 1046
    .line 1047
    goto/16 :goto_9

    .line 1048
    .line 1049
    :pswitch_14
    sget-object v10, Lkyk;->A:Lkyk;

    .line 1050
    .line 1051
    goto/16 :goto_9

    .line 1052
    .line 1053
    :pswitch_15
    sget-object v10, Lkyk;->z:Lkyk;

    .line 1054
    .line 1055
    goto :goto_9

    .line 1056
    :pswitch_16
    sget-object v10, Lkyk;->w:Lkyk;

    .line 1057
    .line 1058
    goto :goto_9

    .line 1059
    :pswitch_17
    sget-object v10, Lkyk;->y:Lkyk;

    .line 1060
    .line 1061
    goto :goto_9

    .line 1062
    :pswitch_18
    sget-object v10, Lkyk;->x:Lkyk;

    .line 1063
    .line 1064
    goto :goto_9

    .line 1065
    :pswitch_19
    sget-object v10, Lkyk;->v:Lkyk;

    .line 1066
    .line 1067
    goto :goto_9

    .line 1068
    :pswitch_1a
    sget-object v10, Lkyk;->u:Lkyk;

    .line 1069
    .line 1070
    goto :goto_9

    .line 1071
    :pswitch_1b
    sget-object v10, Lkyk;->t:Lkyk;

    .line 1072
    .line 1073
    goto :goto_9

    .line 1074
    :pswitch_1c
    sget-object v10, Lkyk;->s:Lkyk;

    .line 1075
    .line 1076
    goto :goto_9

    .line 1077
    :pswitch_1d
    sget-object v10, Lkyk;->r:Lkyk;

    .line 1078
    .line 1079
    goto :goto_9

    .line 1080
    :pswitch_1e
    sget-object v10, Lkyk;->q:Lkyk;

    .line 1081
    .line 1082
    goto :goto_9

    .line 1083
    :pswitch_1f
    sget-object v10, Lkyk;->p:Lkyk;

    .line 1084
    .line 1085
    goto :goto_9

    .line 1086
    :pswitch_20
    sget-object v10, Lkyk;->o:Lkyk;

    .line 1087
    .line 1088
    goto :goto_9

    .line 1089
    :pswitch_21
    sget-object v10, Lkyk;->n:Lkyk;

    .line 1090
    .line 1091
    goto :goto_9

    .line 1092
    :pswitch_22
    sget-object v10, Lkyk;->m:Lkyk;

    .line 1093
    .line 1094
    goto :goto_9

    .line 1095
    :pswitch_23
    sget-object v10, Lkyk;->l:Lkyk;

    .line 1096
    .line 1097
    goto :goto_9

    .line 1098
    :pswitch_24
    sget-object v10, Lkyk;->k:Lkyk;

    .line 1099
    .line 1100
    goto :goto_9

    .line 1101
    :pswitch_25
    sget-object v10, Lkyk;->j:Lkyk;

    .line 1102
    .line 1103
    goto :goto_9

    .line 1104
    :pswitch_26
    sget-object v10, Lkyk;->i:Lkyk;

    .line 1105
    .line 1106
    goto :goto_9

    .line 1107
    :pswitch_27
    sget-object v10, Lkyk;->h:Lkyk;

    .line 1108
    .line 1109
    goto :goto_9

    .line 1110
    :pswitch_28
    sget-object v10, Lkyk;->g:Lkyk;

    .line 1111
    .line 1112
    goto :goto_9

    .line 1113
    :pswitch_29
    sget-object v10, Lkyk;->f:Lkyk;

    .line 1114
    .line 1115
    goto :goto_9

    .line 1116
    :pswitch_2a
    sget-object v10, Lkyk;->e:Lkyk;

    .line 1117
    .line 1118
    goto :goto_9

    .line 1119
    :pswitch_2b
    sget-object v10, Lkyk;->d:Lkyk;

    .line 1120
    .line 1121
    goto :goto_9

    .line 1122
    :pswitch_2c
    sget-object v10, Lkyk;->c:Lkyk;

    .line 1123
    .line 1124
    goto :goto_9

    .line 1125
    :pswitch_2d
    sget-object v10, Lkyk;->b:Lkyk;

    .line 1126
    .line 1127
    goto :goto_9

    .line 1128
    :pswitch_2e
    sget-object v10, Lkyk;->a:Lkyk;

    .line 1129
    .line 1130
    :goto_9
    if-nez v10, :cond_23

    .line 1131
    .line 1132
    sget-object v10, Lkyk;->B:Lkyk;

    .line 1133
    .line 1134
    goto :goto_a

    .line 1135
    :cond_22
    sget-object v10, Lkyk;->a:Lkyk;

    .line 1136
    .line 1137
    :cond_23
    :goto_a
    iget-object v1, v1, Lkyo;->e:Laawq;

    .line 1138
    .line 1139
    if-nez v1, :cond_24

    .line 1140
    .line 1141
    sget-object v1, Laawq;->a:Laawq;

    .line 1142
    .line 1143
    :cond_24
    invoke-static {v1}, Laatr;->h(Laawq;)Lj$/time/Duration;

    .line 1144
    .line 1145
    .line 1146
    move-result-object v1

    .line 1147
    sget-object v2, Lsxy;->a:Lxhg;

    .line 1148
    .line 1149
    invoke-virtual {v2}, Lxgw;->b()Lxhu;

    .line 1150
    .line 1151
    .line 1152
    move-result-object v2

    .line 1153
    check-cast v2, Lxhd;

    .line 1154
    .line 1155
    const-string v3, "handleKeyboardTipEvent"

    .line 1156
    .line 1157
    const/16 v4, 0x172

    .line 1158
    .line 1159
    invoke-interface {v2, v12, v3, v4, v11}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1160
    .line 1161
    .line 1162
    move-result-object v2

    .line 1163
    check-cast v2, Lxhd;

    .line 1164
    .line 1165
    new-instance v3, Luuk;

    .line 1166
    .line 1167
    invoke-direct {v3, v10}, Luuk;-><init>(Ljava/lang/Enum;)V

    .line 1168
    .line 1169
    .line 1170
    const-string v4, "Handling KeyboardTipEvent: %s [SD]"

    .line 1171
    .line 1172
    invoke-interface {v2, v4, v3}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 1173
    .line 1174
    .line 1175
    iget-object v2, v0, Lsxy;->f:Ltad;

    .line 1176
    .line 1177
    invoke-interface {v2, v10}, Ltad;->o(Lkyk;)V

    .line 1178
    .line 1179
    .line 1180
    sget-object v2, Lybx;->a:Lycb;

    .line 1181
    .line 1182
    sget-object v3, Lkyk;->d:Lkyk;

    .line 1183
    .line 1184
    invoke-virtual {v10, v3}, Lkyk;->equals(Ljava/lang/Object;)Z

    .line 1185
    .line 1186
    .line 1187
    move-result v3

    .line 1188
    if-eqz v3, :cond_25

    .line 1189
    .line 1190
    sget-object v2, Lkye;->a:Lkye;

    .line 1191
    .line 1192
    sget-object v3, Lkxc;->c:Lkxc;

    .line 1193
    .line 1194
    invoke-virtual {v0, v2, v3, v1}, Lsxy;->b(Lkye;Lkxc;Lj$/time/Duration;)Lycb;

    .line 1195
    .line 1196
    .line 1197
    move-result-object v1

    .line 1198
    goto :goto_b

    .line 1199
    :cond_25
    move-object v1, v2

    .line 1200
    :goto_b
    iget-object v0, v0, Lsxy;->g:Ltea;

    .line 1201
    .line 1202
    invoke-interface {v0, v10}, Ltea;->w(Lkyk;)V

    .line 1203
    .line 1204
    .line 1205
    :goto_c
    move-object v0, v1

    .line 1206
    return-object v0

    .line 1207
    :pswitch_2f
    iget v2, v1, Lkyo;->c:I

    .line 1208
    .line 1209
    if-ne v2, v13, :cond_26

    .line 1210
    .line 1211
    iget-object v1, v1, Lkyo;->d:Ljava/lang/Object;

    .line 1212
    .line 1213
    check-cast v1, Lkyn;

    .line 1214
    .line 1215
    goto :goto_d

    .line 1216
    :cond_26
    sget-object v1, Lkyn;->a:Lkyn;

    .line 1217
    .line 1218
    :goto_d
    sget-object v2, Lsxy;->a:Lxhg;

    .line 1219
    .line 1220
    invoke-virtual {v2}, Lxgw;->b()Lxhu;

    .line 1221
    .line 1222
    .line 1223
    move-result-object v3

    .line 1224
    check-cast v3, Lxhd;

    .line 1225
    .line 1226
    const/16 v4, 0xdf

    .line 1227
    .line 1228
    const-string v5, "handleKeyboardVisibilityEvent"

    .line 1229
    .line 1230
    invoke-interface {v3, v12, v5, v4, v11}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1231
    .line 1232
    .line 1233
    move-result-object v3

    .line 1234
    check-cast v3, Lxhd;

    .line 1235
    .line 1236
    iget v4, v1, Lkyn;->b:I

    .line 1237
    .line 1238
    invoke-static {v4}, Lkym;->a(I)Lkym;

    .line 1239
    .line 1240
    .line 1241
    move-result-object v4

    .line 1242
    const-string v6, "Handling KeyboardVisibilityEvent: %s [SD]"

    .line 1243
    .line 1244
    invoke-interface {v3, v6, v4}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 1245
    .line 1246
    .line 1247
    iget v3, v1, Lkyn;->b:I

    .line 1248
    .line 1249
    invoke-static {v3}, Lkym;->a(I)Lkym;

    .line 1250
    .line 1251
    .line 1252
    move-result-object v3

    .line 1253
    invoke-virtual {v3}, Lkym;->ordinal()I

    .line 1254
    .line 1255
    .line 1256
    move-result v3

    .line 1257
    if-eqz v3, :cond_2a

    .line 1258
    .line 1259
    if-eq v3, v13, :cond_28

    .line 1260
    .line 1261
    if-ne v3, v9, :cond_27

    .line 1262
    .line 1263
    invoke-virtual {v2}, Lxgw;->d()Lxhu;

    .line 1264
    .line 1265
    .line 1266
    move-result-object v0

    .line 1267
    check-cast v0, Lxhd;

    .line 1268
    .line 1269
    const/16 v1, 0xee

    .line 1270
    .line 1271
    invoke-interface {v0, v12, v5, v1, v11}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1272
    .line 1273
    .line 1274
    move-result-object v0

    .line 1275
    check-cast v0, Lxhd;

    .line 1276
    .line 1277
    const-string v1, "KeyboardVisibilityEvent.visibility not set [SD]"

    .line 1278
    .line 1279
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 1280
    .line 1281
    .line 1282
    sget-object v0, Lybx;->a:Lycb;

    .line 1283
    .line 1284
    return-object v0

    .line 1285
    :cond_27
    new-instance v0, Ljava/lang/RuntimeException;

    .line 1286
    .line 1287
    invoke-direct {v0, v10, v10}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 1288
    .line 1289
    .line 1290
    throw v0

    .line 1291
    :cond_28
    sget-object v1, Lsnk;->X:Lomh;

    .line 1292
    .line 1293
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 1294
    .line 1295
    .line 1296
    move-result-object v1

    .line 1297
    check-cast v1, Ljava/lang/Boolean;

    .line 1298
    .line 1299
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 1300
    .line 1301
    .line 1302
    move-result v1

    .line 1303
    if-eqz v1, :cond_29

    .line 1304
    .line 1305
    invoke-virtual {v0}, Lsxy;->c()Lycb;

    .line 1306
    .line 1307
    .line 1308
    move-result-object v0

    .line 1309
    return-object v0

    .line 1310
    :cond_29
    iget-object v0, v0, Lsxy;->l:Lsxx;

    .line 1311
    .line 1312
    iget-object v1, v0, Lsxx;->c:Ljava/util/concurrent/atomic/AtomicLong;

    .line 1313
    .line 1314
    invoke-virtual {v1}, Ljava/util/concurrent/atomic/AtomicLong;->incrementAndGet()J

    .line 1315
    .line 1316
    .line 1317
    move-result-wide v1

    .line 1318
    iget-object v3, v0, Lsxx;->d:Ljava/util/concurrent/atomic/AtomicLong;

    .line 1319
    .line 1320
    invoke-virtual {v3, v1, v2}, Ljava/util/concurrent/atomic/AtomicLong;->set(J)V

    .line 1321
    .line 1322
    .line 1323
    new-instance v3, Lsxw;

    .line 1324
    .line 1325
    invoke-direct {v3, v0, v1, v2, v13}, Lsxw;-><init>(Lsxx;JI)V

    .line 1326
    .line 1327
    .line 1328
    iget-object v1, v0, Lsxx;->a:Lj$/time/Duration;

    .line 1329
    .line 1330
    iget-object v0, v0, Lsxx;->e:Lsxy;

    .line 1331
    .line 1332
    iget-object v0, v0, Lsxy;->k:Lycf;

    .line 1333
    .line 1334
    invoke-virtual {v1}, Lj$/time/Duration;->toNanos()J

    .line 1335
    .line 1336
    .line 1337
    move-result-wide v1

    .line 1338
    sget-object v4, Ljava/util/concurrent/TimeUnit;->NANOSECONDS:Ljava/util/concurrent/TimeUnit;

    .line 1339
    .line 1340
    sget v5, Lwnx;->a:I

    .line 1341
    .line 1342
    invoke-static {}, Lwmz;->b()Lwnp;

    .line 1343
    .line 1344
    .line 1345
    move-result-object v5

    .line 1346
    new-instance v6, Lybc;

    .line 1347
    .line 1348
    invoke-direct {v6, v5, v3, v13}, Lybc;-><init>(Lwnp;Lyag;I)V

    .line 1349
    .line 1350
    .line 1351
    invoke-static {v6, v1, v2, v4, v0}, Lxku;->ak(Lyag;JLjava/util/concurrent/TimeUnit;Ljava/util/concurrent/ScheduledExecutorService;)Lycb;

    .line 1352
    .line 1353
    .line 1354
    move-result-object v1

    .line 1355
    new-array v3, v7, [Ljava/lang/Object;

    .line 1356
    .line 1357
    new-instance v0, Lcyc;

    .line 1358
    .line 1359
    const/16 v4, 0x10

    .line 1360
    .line 1361
    const/4 v5, 0x0

    .line 1362
    const-string v2, "delayed keyboard event failed [SD]"

    .line 1363
    .line 1364
    invoke-direct/range {v0 .. v5}, Lcyc;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 1365
    .line 1366
    .line 1367
    sget-object v2, Lyav;->a:Lyav;

    .line 1368
    .line 1369
    invoke-interface {v1, v0, v2}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 1370
    .line 1371
    .line 1372
    sget-object v0, Lybx;->a:Lycb;

    .line 1373
    .line 1374
    goto :goto_f

    .line 1375
    :cond_2a
    iget v2, v1, Lkyn;->b:I

    .line 1376
    .line 1377
    if-ne v2, v13, :cond_2b

    .line 1378
    .line 1379
    iget-object v1, v1, Lkyn;->c:Ljava/lang/Object;

    .line 1380
    .line 1381
    check-cast v1, Lkyj;

    .line 1382
    .line 1383
    goto :goto_e

    .line 1384
    :cond_2b
    sget-object v1, Lkyj;->a:Lkyj;

    .line 1385
    .line 1386
    :goto_e
    iget-object v2, v0, Lsxy;->l:Lsxx;

    .line 1387
    .line 1388
    invoke-virtual {v2}, Lsxx;->a()Z

    .line 1389
    .line 1390
    .line 1391
    iget-object v2, v0, Lsxy;->t:Luci;

    .line 1392
    .line 1393
    invoke-virtual {v2}, Luci;->n()Lszc;

    .line 1394
    .line 1395
    .line 1396
    move-result-object v3

    .line 1397
    iget-boolean v3, v3, Lszc;->b:Z

    .line 1398
    .line 1399
    iget-object v1, v1, Lkyj;->c:Lesx;

    .line 1400
    .line 1401
    if-nez v1, :cond_2c

    .line 1402
    .line 1403
    sget-object v1, Lesx;->a:Lesx;

    .line 1404
    .line 1405
    :cond_2c
    iget-object v4, v0, Lsxy;->u:Llhc;

    .line 1406
    .line 1407
    new-instance v5, Lexu;

    .line 1408
    .line 1409
    const/16 v6, 0x10

    .line 1410
    .line 1411
    invoke-direct {v5, v4, v6}, Lexu;-><init>(Ljava/lang/Object;I)V

    .line 1412
    .line 1413
    .line 1414
    invoke-virtual {v4, v5}, Llhc;->U(Lacxs;)V

    .line 1415
    .line 1416
    .line 1417
    iget-boolean v5, v1, Lesx;->n:Z

    .line 1418
    .line 1419
    new-instance v6, Lsyf;

    .line 1420
    .line 1421
    invoke-direct {v6, v5}, Lsyf;-><init>(Z)V

    .line 1422
    .line 1423
    .line 1424
    invoke-virtual {v4, v6}, Llhc;->U(Lacxs;)V

    .line 1425
    .line 1426
    .line 1427
    invoke-virtual {v2, v1}, Luci;->p(Lesx;)V

    .line 1428
    .line 1429
    .line 1430
    iget-object v2, v0, Lsxy;->e:Lsxt;

    .line 1431
    .line 1432
    invoke-virtual {v2, v1}, Lsxt;->a(Lesx;)Lycb;

    .line 1433
    .line 1434
    .line 1435
    move-result-object v2

    .line 1436
    new-instance v4, Lsqd;

    .line 1437
    .line 1438
    invoke-direct {v4, v0, v3, v1, v9}, Lsqd;-><init>(Lsxy;ZLesx;I)V

    .line 1439
    .line 1440
    .line 1441
    iget-object v1, v0, Lsxy;->k:Lycf;

    .line 1442
    .line 1443
    sget v5, Lyab;->c:I

    .line 1444
    .line 1445
    new-instance v5, Lxzz;

    .line 1446
    .line 1447
    invoke-direct {v5, v2, v4}, Lxzz;-><init>(Lycb;Lyah;)V

    .line 1448
    .line 1449
    .line 1450
    invoke-static {v1, v5}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 1451
    .line 1452
    .line 1453
    move-result-object v4

    .line 1454
    invoke-interface {v2, v5, v4}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 1455
    .line 1456
    .line 1457
    new-instance v2, Lumj;

    .line 1458
    .line 1459
    invoke-direct {v2, v0, v3, v13}, Lumj;-><init>(Ljava/lang/Object;ZI)V

    .line 1460
    .line 1461
    .line 1462
    new-instance v0, Lyaa;

    .line 1463
    .line 1464
    invoke-direct {v0, v5, v2}, Lyaa;-><init>(Lycb;Lwqz;)V

    .line 1465
    .line 1466
    .line 1467
    invoke-static {v1, v0}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 1468
    .line 1469
    .line 1470
    move-result-object v1

    .line 1471
    invoke-interface {v5, v0, v1}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 1472
    .line 1473
    .line 1474
    :goto_f
    return-object v0

    .line 1475
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_2f
        :pswitch_13
        :pswitch_12
        :pswitch_11
        :pswitch_10
        :pswitch_f
        :pswitch_e
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch

    .line 1476
    .line 1477
    .line 1478
    .line 1479
    .line 1480
    .line 1481
    .line 1482
    .line 1483
    .line 1484
    .line 1485
    .line 1486
    .line 1487
    .line 1488
    .line 1489
    .line 1490
    .line 1491
    .line 1492
    .line 1493
    .line 1494
    .line 1495
    .line 1496
    .line 1497
    .line 1498
    .line 1499
    :pswitch_data_1
    .packed-switch 0xa
        :pswitch_8
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
    .end packed-switch

    .line 1500
    .line 1501
    .line 1502
    .line 1503
    .line 1504
    .line 1505
    .line 1506
    .line 1507
    .line 1508
    .line 1509
    .line 1510
    .line 1511
    .line 1512
    .line 1513
    .line 1514
    .line 1515
    :pswitch_data_2
    .packed-switch 0x0
        :pswitch_c
        :pswitch_b
        :pswitch_a
        :pswitch_a
        :pswitch_9
        :pswitch_9
        :pswitch_9
        :pswitch_9
        :pswitch_d
        :pswitch_d
        :pswitch_d
        :pswitch_c
    .end packed-switch

    .line 1516
    .line 1517
    .line 1518
    .line 1519
    .line 1520
    .line 1521
    .line 1522
    .line 1523
    .line 1524
    .line 1525
    .line 1526
    .line 1527
    .line 1528
    .line 1529
    .line 1530
    .line 1531
    .line 1532
    .line 1533
    .line 1534
    .line 1535
    .line 1536
    .line 1537
    .line 1538
    .line 1539
    .line 1540
    .line 1541
    .line 1542
    .line 1543
    :pswitch_data_3
    .packed-switch 0x0
        :pswitch_2e
        :pswitch_2d
        :pswitch_2c
        :pswitch_2b
        :pswitch_2a
        :pswitch_29
        :pswitch_28
        :pswitch_27
        :pswitch_26
        :pswitch_25
        :pswitch_24
        :pswitch_23
        :pswitch_22
        :pswitch_21
        :pswitch_20
        :pswitch_1f
        :pswitch_1e
        :pswitch_1d
        :pswitch_1c
        :pswitch_1b
        :pswitch_1a
        :pswitch_19
        :pswitch_18
        :pswitch_17
        :pswitch_16
        :pswitch_15
        :pswitch_14
    .end packed-switch
.end method
