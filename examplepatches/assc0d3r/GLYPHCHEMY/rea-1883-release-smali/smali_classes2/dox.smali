.class public final Ldox;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ldoo;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method public constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Ldox;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a(Landroid/os/Bundle;)Ldop;
    .locals 19

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    iget v0, v0, Ldox;->$cid:I

    .line 6
    .line 7
    const-string v2, "cardIds"

    .line 8
    .line 9
    const-string v3, "clientSessionId"

    .line 10
    .line 11
    const/4 v4, 0x1

    .line 12
    const/4 v5, 0x0

    .line 13
    const-string v6, ""

    .line 14
    .line 15
    const/4 v7, 0x0

    .line 16
    const-string v8, "bundle"

    .line 17
    .line 18
    packed-switch v0, :pswitch_data_0

    .line 19
    .line 20
    .line 21
    invoke-static {v1, v8}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 22
    .line 23
    .line 24
    invoke-virtual {v1, v3}, Landroid/os/Bundle;->getString(Ljava/lang/String;)Ljava/lang/String;

    .line 25
    .line 26
    .line 27
    move-result-object v0

    .line 28
    if-nez v0, :cond_2f

    .line 29
    .line 30
    goto/16 :goto_15

    .line 31
    .line 32
    :pswitch_0
    invoke-static {v1, v8}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 33
    .line 34
    .line 35
    const-class v0, Lcom/android/personalcontext/ace/client/prototype/richcard/RichCardError;

    .line 36
    .line 37
    invoke-virtual {v0}, Ljava/lang/Class;->getClassLoader()Ljava/lang/ClassLoader;

    .line 38
    .line 39
    .line 40
    move-result-object v4

    .line 41
    invoke-virtual {v1, v4}, Landroid/os/Bundle;->setClassLoader(Ljava/lang/ClassLoader;)V

    .line 42
    .line 43
    .line 44
    new-instance v7, Ldrk;

    .line 45
    .line 46
    invoke-virtual {v1, v3}, Landroid/os/Bundle;->getString(Ljava/lang/String;)Ljava/lang/String;

    .line 47
    .line 48
    .line 49
    move-result-object v3

    .line 50
    if-nez v3, :cond_0

    .line 51
    .line 52
    move-object v8, v6

    .line 53
    goto :goto_0

    .line 54
    :cond_0
    move-object v8, v3

    .line 55
    :goto_0
    invoke-virtual {v1, v2}, Landroid/os/Bundle;->getStringArrayList(Ljava/lang/String;)Ljava/util/ArrayList;

    .line 56
    .line 57
    .line 58
    move-result-object v2

    .line 59
    if-nez v2, :cond_1

    .line 60
    .line 61
    sget-object v2, Lacuo;->a:Lacuo;

    .line 62
    .line 63
    :cond_1
    move-object v9, v2

    .line 64
    const-string v2, "cardClientSessionId"

    .line 65
    .line 66
    invoke-virtual {v1, v2}, Landroid/os/Bundle;->getString(Ljava/lang/String;)Ljava/lang/String;

    .line 67
    .line 68
    .line 69
    move-result-object v10

    .line 70
    const-string v2, "error"

    .line 71
    .line 72
    invoke-static {v1, v2, v0}, Lbon;->t(Landroid/os/Bundle;Ljava/lang/String;Ljava/lang/Class;)Ljava/lang/Object;

    .line 73
    .line 74
    .line 75
    move-result-object v0

    .line 76
    move-object v11, v0

    .line 77
    check-cast v11, Lcom/android/personalcontext/ace/client/prototype/richcard/RichCardError;

    .line 78
    .line 79
    const-string v0, "bottomInsetPx"

    .line 80
    .line 81
    invoke-virtual {v1, v0, v5}, Landroid/os/Bundle;->getInt(Ljava/lang/String;I)I

    .line 82
    .line 83
    .line 84
    move-result v12

    .line 85
    invoke-direct/range {v7 .. v12}, Ldrk;-><init>(Ljava/lang/String;Ljava/util/List;Ljava/lang/String;Lcom/android/personalcontext/ace/client/prototype/richcard/RichCardError;I)V

    .line 86
    .line 87
    .line 88
    return-object v7

    .line 89
    :pswitch_1
    invoke-static {v1, v8}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 90
    .line 91
    .line 92
    new-instance v7, Ldrj;

    .line 93
    .line 94
    invoke-virtual {v1, v3}, Landroid/os/Bundle;->getString(Ljava/lang/String;)Ljava/lang/String;

    .line 95
    .line 96
    .line 97
    move-result-object v0

    .line 98
    if-nez v0, :cond_2

    .line 99
    .line 100
    move-object v0, v6

    .line 101
    :cond_2
    invoke-virtual {v1, v2}, Landroid/os/Bundle;->getStringArrayList(Ljava/lang/String;)Ljava/util/ArrayList;

    .line 102
    .line 103
    .line 104
    move-result-object v2

    .line 105
    if-nez v2, :cond_3

    .line 106
    .line 107
    sget-object v2, Lacuo;->a:Lacuo;

    .line 108
    .line 109
    :cond_3
    const-string v3, "message"

    .line 110
    .line 111
    invoke-virtual {v1, v3}, Landroid/os/Bundle;->getString(Ljava/lang/String;)Ljava/lang/String;

    .line 112
    .line 113
    .line 114
    move-result-object v3

    .line 115
    if-eqz v3, :cond_4

    .line 116
    .line 117
    move-object v6, v3

    .line 118
    :cond_4
    const-string v3, "exceptionName"

    .line 119
    .line 120
    invoke-virtual {v1, v3}, Landroid/os/Bundle;->getString(Ljava/lang/String;)Ljava/lang/String;

    .line 121
    .line 122
    .line 123
    move-result-object v1

    .line 124
    invoke-direct {v7, v0, v2, v6, v1}, Ldrj;-><init>(Ljava/lang/String;Ljava/util/List;Ljava/lang/String;Ljava/lang/String;)V

    .line 125
    .line 126
    .line 127
    return-object v7

    .line 128
    :pswitch_2
    invoke-static {v1, v8}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 129
    .line 130
    .line 131
    new-instance v7, Ldri;

    .line 132
    .line 133
    invoke-direct {v7}, Ldri;-><init>()V

    .line 134
    .line 135
    .line 136
    return-object v7

    .line 137
    :pswitch_3
    invoke-static {v1, v8}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 138
    .line 139
    .line 140
    const-class v0, Landroid/service/personalcontext/RenderToken;

    .line 141
    .line 142
    new-instance v7, Ldrf;

    .line 143
    .line 144
    const-string v2, "render_token"

    .line 145
    .line 146
    invoke-static {v1, v2, v0}, Lbon;->t(Landroid/os/Bundle;Ljava/lang/String;Ljava/lang/Class;)Ljava/lang/Object;

    .line 147
    .line 148
    .line 149
    move-result-object v0

    .line 150
    check-cast v0, Landroid/service/personalcontext/RenderToken;

    .line 151
    .line 152
    if-eqz v0, :cond_5

    .line 153
    .line 154
    invoke-direct {v7, v0}, Ldrf;-><init>(Landroid/service/personalcontext/RenderToken;)V

    .line 155
    .line 156
    .line 157
    return-object v7

    .line 158
    :cond_5
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 159
    .line 160
    const-string v1, "RenderToken is null"

    .line 161
    .line 162
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 163
    .line 164
    .line 165
    throw v0

    .line 166
    :pswitch_4
    invoke-static {v1, v8}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 167
    .line 168
    .line 169
    sget-object v0, Ldre;->c:Lacwt;

    .line 170
    .line 171
    const-string v2, "VISUAL_METADATA_HINT__VISUAL_STYLE_KEY"

    .line 172
    .line 173
    invoke-virtual {v1, v2}, Landroid/os/Bundle;->getInt(Ljava/lang/String;)I

    .line 174
    .line 175
    .line 176
    move-result v1

    .line 177
    invoke-interface {v0, v1}, Lacwt;->get(I)Ljava/lang/Object;

    .line 178
    .line 179
    .line 180
    move-result-object v0

    .line 181
    check-cast v0, Ldre;

    .line 182
    .line 183
    new-instance v7, Ldrd;

    .line 184
    .line 185
    invoke-direct {v7, v0}, Ldrd;-><init>(Ldre;)V

    .line 186
    .line 187
    .line 188
    return-object v7

    .line 189
    :pswitch_5
    invoke-static {v1, v8}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 190
    .line 191
    .line 192
    const-string v0, "suggestion_limit"

    .line 193
    .line 194
    invoke-virtual {v1, v0}, Landroid/os/Bundle;->getInt(Ljava/lang/String;)I

    .line 195
    .line 196
    .line 197
    move-result v9

    .line 198
    const-string v0, "last_author_phone_number"

    .line 199
    .line 200
    invoke-virtual {v1, v0}, Landroid/os/Bundle;->containsKey(Ljava/lang/String;)Z

    .line 201
    .line 202
    .line 203
    move-result v2

    .line 204
    if-eq v4, v2, :cond_6

    .line 205
    .line 206
    move-object v2, v7

    .line 207
    goto :goto_1

    .line 208
    :cond_6
    move-object v2, v1

    .line 209
    :goto_1
    if-eqz v2, :cond_7

    .line 210
    .line 211
    invoke-virtual {v2, v0}, Landroid/os/Bundle;->getString(Ljava/lang/String;)Ljava/lang/String;

    .line 212
    .line 213
    .line 214
    move-result-object v0

    .line 215
    if-eqz v0, :cond_7

    .line 216
    .line 217
    invoke-static {v0}, Lacyo;->am(Ljava/lang/CharSequence;)Z

    .line 218
    .line 219
    .line 220
    move-result v2

    .line 221
    if-eq v4, v2, :cond_7

    .line 222
    .line 223
    move-object v10, v0

    .line 224
    goto :goto_2

    .line 225
    :cond_7
    move-object v10, v7

    .line 226
    :goto_2
    const-string v0, "stroke_color"

    .line 227
    .line 228
    invoke-virtual {v1, v0}, Landroid/os/Bundle;->containsKey(Ljava/lang/String;)Z

    .line 229
    .line 230
    .line 231
    move-result v2

    .line 232
    if-eqz v2, :cond_8

    .line 233
    .line 234
    invoke-virtual {v1, v0}, Landroid/os/Bundle;->getInt(Ljava/lang/String;)I

    .line 235
    .line 236
    .line 237
    move-result v0

    .line 238
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 239
    .line 240
    .line 241
    move-result-object v0

    .line 242
    move-object v11, v0

    .line 243
    goto :goto_3

    .line 244
    :cond_8
    move-object v11, v7

    .line 245
    :goto_3
    const-string v0, "text_color"

    .line 246
    .line 247
    invoke-virtual {v1, v0}, Landroid/os/Bundle;->containsKey(Ljava/lang/String;)Z

    .line 248
    .line 249
    .line 250
    move-result v2

    .line 251
    if-eqz v2, :cond_9

    .line 252
    .line 253
    invoke-virtual {v1, v0}, Landroid/os/Bundle;->getInt(Ljava/lang/String;)I

    .line 254
    .line 255
    .line 256
    move-result v0

    .line 257
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 258
    .line 259
    .line 260
    move-result-object v0

    .line 261
    move-object v12, v0

    .line 262
    goto :goto_4

    .line 263
    :cond_9
    move-object v12, v7

    .line 264
    :goto_4
    const-string v0, "icon_color"

    .line 265
    .line 266
    invoke-virtual {v1, v0}, Landroid/os/Bundle;->containsKey(Ljava/lang/String;)Z

    .line 267
    .line 268
    .line 269
    move-result v2

    .line 270
    if-eqz v2, :cond_a

    .line 271
    .line 272
    invoke-virtual {v1, v0}, Landroid/os/Bundle;->getInt(Ljava/lang/String;)I

    .line 273
    .line 274
    .line 275
    move-result v0

    .line 276
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 277
    .line 278
    .line 279
    move-result-object v0

    .line 280
    move-object v13, v0

    .line 281
    goto :goto_5

    .line 282
    :cond_a
    move-object v13, v7

    .line 283
    :goto_5
    const-string v0, "suggestion_background_color"

    .line 284
    .line 285
    invoke-virtual {v1, v0}, Landroid/os/Bundle;->containsKey(Ljava/lang/String;)Z

    .line 286
    .line 287
    .line 288
    move-result v2

    .line 289
    if-eqz v2, :cond_b

    .line 290
    .line 291
    invoke-virtual {v1, v0}, Landroid/os/Bundle;->getInt(Ljava/lang/String;)I

    .line 292
    .line 293
    .line 294
    move-result v0

    .line 295
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 296
    .line 297
    .line 298
    move-result-object v0

    .line 299
    move-object v14, v0

    .line 300
    goto :goto_6

    .line 301
    :cond_b
    move-object v14, v7

    .line 302
    :goto_6
    const-string v0, "suggestion_corner_radius"

    .line 303
    .line 304
    invoke-virtual {v1, v0}, Landroid/os/Bundle;->containsKey(Ljava/lang/String;)Z

    .line 305
    .line 306
    .line 307
    move-result v2

    .line 308
    if-eqz v2, :cond_c

    .line 309
    .line 310
    invoke-virtual {v1, v0}, Landroid/os/Bundle;->getInt(Ljava/lang/String;)I

    .line 311
    .line 312
    .line 313
    move-result v0

    .line 314
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 315
    .line 316
    .line 317
    move-result-object v0

    .line 318
    move-object v15, v0

    .line 319
    goto :goto_7

    .line 320
    :cond_c
    move-object v15, v7

    .line 321
    :goto_7
    const-string v0, "disabled_actions"

    .line 322
    .line 323
    invoke-virtual {v1, v0}, Landroid/os/Bundle;->getIntegerArrayList(Ljava/lang/String;)Ljava/util/ArrayList;

    .line 324
    .line 325
    .line 326
    move-result-object v0

    .line 327
    if-eqz v0, :cond_e

    .line 328
    .line 329
    new-instance v2, Ljava/util/ArrayList;

    .line 330
    .line 331
    invoke-direct {v2}, Ljava/util/ArrayList;-><init>()V

    .line 332
    .line 333
    .line 334
    invoke-interface {v0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 335
    .line 336
    .line 337
    move-result-object v0

    .line 338
    :goto_8
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 339
    .line 340
    .line 341
    move-result v3

    .line 342
    if-eqz v3, :cond_f

    .line 343
    .line 344
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 345
    .line 346
    .line 347
    move-result-object v3

    .line 348
    check-cast v3, Ljava/lang/Integer;

    .line 349
    .line 350
    sget-object v4, Ldrb;->c:Lacwt;

    .line 351
    .line 352
    invoke-static {v3}, Lacyo;->c(Ljava/lang/Object;)V

    .line 353
    .line 354
    .line 355
    invoke-virtual {v3}, Ljava/lang/Integer;->intValue()I

    .line 356
    .line 357
    .line 358
    move-result v3

    .line 359
    invoke-static {v4, v3}, Lzws;->aP(Ljava/util/List;I)Ljava/lang/Object;

    .line 360
    .line 361
    .line 362
    move-result-object v3

    .line 363
    check-cast v3, Ldrb;

    .line 364
    .line 365
    if-eqz v3, :cond_d

    .line 366
    .line 367
    invoke-interface {v2, v3}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 368
    .line 369
    .line 370
    :cond_d
    goto :goto_8

    .line 371
    :cond_e
    sget-object v2, Lacuo;->a:Lacuo;

    .line 372
    .line 373
    :cond_f
    move-object/from16 v16, v2

    .line 374
    .line 375
    const-string v0, "conversation_id"

    .line 376
    .line 377
    invoke-virtual {v1, v0}, Landroid/os/Bundle;->containsKey(Ljava/lang/String;)Z

    .line 378
    .line 379
    .line 380
    move-result v2

    .line 381
    if-eqz v2, :cond_10

    .line 382
    .line 383
    invoke-virtual {v1, v0}, Landroid/os/Bundle;->getString(Ljava/lang/String;)Ljava/lang/String;

    .line 384
    .line 385
    .line 386
    move-result-object v7

    .line 387
    :cond_10
    move-object/from16 v17, v7

    .line 388
    .line 389
    new-instance v8, Ldrc;

    .line 390
    .line 391
    invoke-direct/range {v8 .. v17}, Ldrc;-><init>(ILjava/lang/String;Ljava/lang/Integer;Ljava/lang/Integer;Ljava/lang/Integer;Ljava/lang/Integer;Ljava/lang/Integer;Ljava/util/List;Ljava/lang/String;)V

    .line 392
    .line 393
    .line 394
    goto/16 :goto_11

    .line 395
    .line 396
    :pswitch_6
    invoke-static {v1, v8}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 397
    .line 398
    .line 399
    new-instance v7, Ldra;

    .line 400
    .line 401
    const-string v0, "lookup_id"

    .line 402
    .line 403
    invoke-virtual {v1, v0}, Landroid/os/Bundle;->getString(Ljava/lang/String;)Ljava/lang/String;

    .line 404
    .line 405
    .line 406
    move-result-object v0

    .line 407
    if-eqz v0, :cond_11

    .line 408
    .line 409
    move-object v6, v0

    .line 410
    :cond_11
    const-string v0, "lookup_type"

    .line 411
    .line 412
    invoke-virtual {v1, v0}, Landroid/os/Bundle;->getString(Ljava/lang/String;)Ljava/lang/String;

    .line 413
    .line 414
    .line 415
    move-result-object v0

    .line 416
    invoke-direct {v7, v6, v0}, Ldra;-><init>(Ljava/lang/String;Ljava/lang/String;)V

    .line 417
    .line 418
    .line 419
    return-object v7

    .line 420
    :pswitch_7
    invoke-static {v1, v8}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 421
    .line 422
    .line 423
    new-instance v7, Ldqv;

    .line 424
    .line 425
    const-string v0, "key_event"

    .line 426
    .line 427
    const-class v2, Landroid/view/KeyEvent;

    .line 428
    .line 429
    invoke-static {v1, v0, v2}, Lbon;->t(Landroid/os/Bundle;Ljava/lang/String;Ljava/lang/Class;)Ljava/lang/Object;

    .line 430
    .line 431
    .line 432
    move-result-object v0

    .line 433
    check-cast v0, Landroid/view/KeyEvent;

    .line 434
    .line 435
    if-eqz v0, :cond_12

    .line 436
    .line 437
    invoke-direct {v7, v0}, Ldqv;-><init>(Landroid/view/KeyEvent;)V

    .line 438
    .line 439
    .line 440
    return-object v7

    .line 441
    :cond_12
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 442
    .line 443
    const-string v1, "KeyEvent is null"

    .line 444
    .line 445
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 446
    .line 447
    .line 448
    throw v0

    .line 449
    :pswitch_8
    invoke-static {v1, v8}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 450
    .line 451
    .line 452
    new-instance v0, Ldqu;

    .line 453
    .line 454
    const-string v2, "user_input"

    .line 455
    .line 456
    invoke-virtual {v1, v2}, Landroid/os/Bundle;->getString(Ljava/lang/String;)Ljava/lang/String;

    .line 457
    .line 458
    .line 459
    move-result-object v2

    .line 460
    const-string v3, "user_query"

    .line 461
    .line 462
    invoke-virtual {v1, v3}, Landroid/os/Bundle;->getString(Ljava/lang/String;)Ljava/lang/String;

    .line 463
    .line 464
    .line 465
    move-result-object v3

    .line 466
    sget-object v4, Ldqt;->a:Ldqt;

    .line 467
    .line 468
    const-string v4, "query_category"

    .line 469
    .line 470
    invoke-virtual {v1, v4}, Landroid/os/Bundle;->getString(Ljava/lang/String;)Ljava/lang/String;

    .line 471
    .line 472
    .line 473
    move-result-object v4

    .line 474
    sget-object v5, Ldqt;->d:Lacwt;

    .line 475
    .line 476
    new-instance v6, Lacub;

    .line 477
    .line 478
    check-cast v5, Lacue;

    .line 479
    .line 480
    invoke-direct {v6, v5}, Lacub;-><init>(Lacue;)V

    .line 481
    .line 482
    .line 483
    :goto_9
    invoke-interface {v6}, Ljava/util/Iterator;->hasNext()Z

    .line 484
    .line 485
    .line 486
    move-result v5

    .line 487
    if-eqz v5, :cond_14

    .line 488
    .line 489
    invoke-interface {v6}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 490
    .line 491
    .line 492
    move-result-object v5

    .line 493
    move-object v8, v5

    .line 494
    check-cast v8, Ldqt;

    .line 495
    .line 496
    iget-object v8, v8, Ldqt;->e:Ljava/lang/String;

    .line 497
    .line 498
    invoke-static {v8, v4}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 499
    .line 500
    .line 501
    move-result v8

    .line 502
    if-eqz v8, :cond_13

    .line 503
    .line 504
    move-object v7, v5

    .line 505
    goto :goto_a

    .line 506
    :cond_13
    goto :goto_9

    .line 507
    :cond_14
    :goto_a
    check-cast v7, Ldqt;

    .line 508
    .line 509
    const-string v4, "input_field_metadata"

    .line 510
    .line 511
    invoke-virtual {v1, v4}, Landroid/os/Bundle;->getBundle(Ljava/lang/String;)Landroid/os/Bundle;

    .line 512
    .line 513
    .line 514
    move-result-object v4

    .line 515
    const-string v5, "extra_info"

    .line 516
    .line 517
    invoke-virtual {v1, v5}, Landroid/os/Bundle;->getBundle(Ljava/lang/String;)Landroid/os/Bundle;

    .line 518
    .line 519
    .line 520
    move-result-object v5

    .line 521
    move-object v1, v2

    .line 522
    move-object v2, v3

    .line 523
    move-object v3, v7

    .line 524
    invoke-direct/range {v0 .. v5}, Ldqu;-><init>(Ljava/lang/String;Ljava/lang/String;Ldqt;Landroid/os/Bundle;Landroid/os/Bundle;)V

    .line 525
    .line 526
    .line 527
    goto/16 :goto_e

    .line 528
    .line 529
    :pswitch_9
    invoke-static {v1, v8}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 530
    .line 531
    .line 532
    invoke-static {}, La;->ae()I

    .line 533
    .line 534
    .line 535
    move-result v0

    .line 536
    const v2, 0x387522

    .line 537
    .line 538
    .line 539
    if-lt v0, v2, :cond_15

    .line 540
    .line 541
    invoke-static {}, Lvj$$ExternalSyntheticApiModelOutline0;->m()Ljava/lang/Class;

    .line 542
    .line 543
    .line 544
    move-result-object v0

    .line 545
    new-instance v7, Ldqo;

    .line 546
    .line 547
    const-string v2, "key_feedback_request"

    .line 548
    .line 549
    invoke-static {v1, v2, v0}, Lbon;->t(Landroid/os/Bundle;Ljava/lang/String;Ljava/lang/Class;)Ljava/lang/Object;

    .line 550
    .line 551
    .line 552
    move-result-object v0

    .line 553
    invoke-static {v0}, Lvj$$ExternalSyntheticApiModelOutline0;->m(Ljava/lang/Object;)Landroid/app/personalcontext/understander/FeedbackRequest;

    .line 554
    .line 555
    .line 556
    move-result-object v0

    .line 557
    invoke-direct {v7, v0}, Ldqo;-><init>(Landroid/app/personalcontext/understander/FeedbackRequest;)V

    .line 558
    .line 559
    .line 560
    return-object v7

    .line 561
    :cond_15
    new-instance v0, Ldqo;

    .line 562
    .line 563
    invoke-direct {v0, v7}, Ldqo;-><init>(Landroid/app/personalcontext/understander/FeedbackRequest;)V

    .line 564
    .line 565
    .line 566
    goto/16 :goto_e

    .line 567
    .line 568
    :pswitch_a
    invoke-static {v1, v8}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 569
    .line 570
    .line 571
    new-instance v7, Ldql;

    .line 572
    .line 573
    const-string v0, "totalSpanCapacity"

    .line 574
    .line 575
    invoke-virtual {v1, v0}, Landroid/os/Bundle;->getInt(Ljava/lang/String;)I

    .line 576
    .line 577
    .line 578
    move-result v0

    .line 579
    invoke-direct {v7, v0}, Ldql;-><init>(I)V

    .line 580
    .line 581
    .line 582
    return-object v7

    .line 583
    :pswitch_b
    invoke-static {v1, v8}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 584
    .line 585
    .line 586
    new-instance v7, Ldqe;

    .line 587
    .line 588
    const-string v0, "DryRunHint__is_dry_run"

    .line 589
    .line 590
    invoke-virtual {v1, v0, v5}, Landroid/os/Bundle;->getBoolean(Ljava/lang/String;Z)Z

    .line 591
    .line 592
    .line 593
    move-result v0

    .line 594
    invoke-direct {v7, v0}, Ldqe;-><init>(Z)V

    .line 595
    .line 596
    .line 597
    return-object v7

    .line 598
    :pswitch_c
    invoke-static {v1, v8}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 599
    .line 600
    .line 601
    const-string v0, "[CallEmbedded] DialerMetadataHint#create init"

    .line 602
    .line 603
    const-string v2, "DialerMetadataHint"

    .line 604
    .line 605
    invoke-static {v2, v0}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 606
    .line 607
    .line 608
    const-string v0, "DialerMetadataHint__vertical"

    .line 609
    .line 610
    invoke-virtual {v1, v0}, Landroid/os/Bundle;->containsKey(Ljava/lang/String;)Z

    .line 611
    .line 612
    .line 613
    move-result v3

    .line 614
    const-string v6, "DialerMetadataHint__is_inferred_business"

    .line 615
    .line 616
    const-string v8, "DialerMetadataHint__display_all_cards"

    .line 617
    .line 618
    const-string v9, "DialerMetadataHint__display_general_cards"

    .line 619
    .line 620
    if-nez v3, :cond_1c

    .line 621
    .line 622
    invoke-virtual {v1, v9}, Landroid/os/Bundle;->containsKey(Ljava/lang/String;)Z

    .line 623
    .line 624
    .line 625
    move-result v3

    .line 626
    if-nez v3, :cond_1c

    .line 627
    .line 628
    invoke-virtual {v1, v8}, Landroid/os/Bundle;->containsKey(Ljava/lang/String;)Z

    .line 629
    .line 630
    .line 631
    move-result v3

    .line 632
    if-nez v3, :cond_1c

    .line 633
    .line 634
    invoke-virtual {v1, v6}, Landroid/os/Bundle;->containsKey(Ljava/lang/String;)Z

    .line 635
    .line 636
    .line 637
    move-result v3

    .line 638
    if-nez v3, :cond_1c

    .line 639
    .line 640
    const-string v0, "pixel_dialer_metadata"

    .line 641
    .line 642
    invoke-virtual {v1, v0}, Landroid/os/Bundle;->getByteArray(Ljava/lang/String;)[B

    .line 643
    .line 644
    .line 645
    move-result-object v0

    .line 646
    if-nez v0, :cond_16

    .line 647
    .line 648
    const-string v0, "[CallEmbedded] DialerMetadataHint#create failed to find KEY_PIXEL_DIALER_METADATA"

    .line 649
    .line 650
    invoke-static {v2, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 651
    .line 652
    .line 653
    new-instance v0, Ldqd;

    .line 654
    .line 655
    const/16 v1, 0xf

    .line 656
    .line 657
    invoke-direct {v0, v7, v5, v5, v1}, Ldqd;-><init>(Ldqc;ZZI)V

    .line 658
    .line 659
    .line 660
    goto/16 :goto_e

    .line 661
    .line 662
    :cond_16
    const-string v1, "[CallEmbedded] #parseFromBytes init. If you see this log, it means the sender is using legacy format."

    .line 663
    .line 664
    const-string v2, "LegacyProtoWireCompat"

    .line 665
    .line 666
    invoke-static {v2, v1}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 667
    .line 668
    .line 669
    invoke-static {v0}, Laawj;->J([B)Laawj;

    .line 670
    .line 671
    .line 672
    move-result-object v0

    .line 673
    sget-object v1, Ldqc;->a:Ldqc;

    .line 674
    .line 675
    move-object v3, v1

    .line 676
    :goto_b
    invoke-virtual {v0}, Laawj;->C()Z

    .line 677
    .line 678
    .line 679
    move-result v6

    .line 680
    const/16 v7, 0x8

    .line 681
    .line 682
    if-nez v6, :cond_1b

    .line 683
    .line 684
    invoke-virtual {v0}, Laawj;->n()I

    .line 685
    .line 686
    .line 687
    move-result v6

    .line 688
    if-eqz v6, :cond_1b

    .line 689
    .line 690
    if-eq v6, v7, :cond_19

    .line 691
    .line 692
    const/16 v7, 0x10

    .line 693
    .line 694
    if-eq v6, v7, :cond_18

    .line 695
    .line 696
    const/16 v7, 0x18

    .line 697
    .line 698
    if-eq v6, v7, :cond_17

    .line 699
    .line 700
    invoke-virtual {v0, v6}, Laawj;->E(I)Z

    .line 701
    .line 702
    .line 703
    goto :goto_d

    .line 704
    :cond_17
    invoke-virtual {v0}, Laawj;->D()Z

    .line 705
    .line 706
    .line 707
    move-result v5

    .line 708
    new-instance v6, Ljava/lang/StringBuilder;

    .line 709
    .line 710
    const-string v7, "[CallEmbedded] #parseFromBytes read displayAllCards: "

    .line 711
    .line 712
    invoke-direct {v6, v7}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 713
    .line 714
    .line 715
    invoke-virtual {v6, v5}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 716
    .line 717
    .line 718
    invoke-virtual {v6}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 719
    .line 720
    .line 721
    move-result-object v6

    .line 722
    invoke-static {v2, v6}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 723
    .line 724
    .line 725
    goto :goto_d

    .line 726
    :cond_18
    invoke-virtual {v0}, Laawj;->D()Z

    .line 727
    .line 728
    .line 729
    move-result v4

    .line 730
    new-instance v6, Ljava/lang/StringBuilder;

    .line 731
    .line 732
    const-string v7, "[CallEmbedded] #parseFromBytes read displayGeneralCards: "

    .line 733
    .line 734
    invoke-direct {v6, v7}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 735
    .line 736
    .line 737
    invoke-virtual {v6, v4}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 738
    .line 739
    .line 740
    invoke-virtual {v6}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 741
    .line 742
    .line 743
    move-result-object v6

    .line 744
    invoke-static {v2, v6}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 745
    .line 746
    .line 747
    goto :goto_d

    .line 748
    :cond_19
    move-object v3, v0

    .line 749
    check-cast v3, Laawh;

    .line 750
    .line 751
    invoke-virtual {v3}, Laawh;->k()I

    .line 752
    .line 753
    .line 754
    move-result v3

    .line 755
    if-ltz v3, :cond_1a

    .line 756
    .line 757
    sget-object v6, Ldqc;->h:Lacwt;

    .line 758
    .line 759
    move-object v7, v6

    .line 760
    check-cast v7, Lactz;

    .line 761
    .line 762
    invoke-virtual {v7}, Lactz;->a()I

    .line 763
    .line 764
    .line 765
    move-result v7

    .line 766
    if-ge v3, v7, :cond_1a

    .line 767
    .line 768
    invoke-interface {v6, v3}, Lacwt;->get(I)Ljava/lang/Object;

    .line 769
    .line 770
    .line 771
    move-result-object v3

    .line 772
    check-cast v3, Ldqc;

    .line 773
    .line 774
    goto :goto_c

    .line 775
    :cond_1a
    move-object v3, v1

    .line 776
    :goto_c
    invoke-static {v3}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 777
    .line 778
    .line 779
    invoke-static {v3}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 780
    .line 781
    .line 782
    move-result-object v6

    .line 783
    const-string v7, "[CallEmbedded] #parseFromBytes read vertical: "

    .line 784
    .line 785
    invoke-virtual {v7, v6}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 786
    .line 787
    .line 788
    move-result-object v6

    .line 789
    invoke-static {v2, v6}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 790
    .line 791
    .line 792
    :goto_d
    goto :goto_b

    .line 793
    :cond_1b
    new-instance v0, Ljava/lang/StringBuilder;

    .line 794
    .line 795
    const-string v1, "[CallEmbedded] #parseFromBytes Converted to: vertical: "

    .line 796
    .line 797
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 798
    .line 799
    .line 800
    invoke-virtual {v0, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 801
    .line 802
    .line 803
    const-string v1, ", displayGeneralCards: "

    .line 804
    .line 805
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 806
    .line 807
    .line 808
    invoke-virtual {v0, v4}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 809
    .line 810
    .line 811
    const-string v1, ", displayAllCards: "

    .line 812
    .line 813
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 814
    .line 815
    .line 816
    invoke-virtual {v0, v5}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 817
    .line 818
    .line 819
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 820
    .line 821
    .line 822
    move-result-object v0

    .line 823
    invoke-static {v2, v0}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 824
    .line 825
    .line 826
    new-instance v0, Ldqd;

    .line 827
    .line 828
    invoke-direct {v0, v3, v4, v5, v7}, Ldqd;-><init>(Ldqc;ZZI)V

    .line 829
    .line 830
    .line 831
    goto/16 :goto_e

    .line 832
    .line 833
    :cond_1c
    sget-object v3, Ldqc;->a:Ldqc;

    .line 834
    .line 835
    invoke-virtual {v3}, Ldqc;->ordinal()I

    .line 836
    .line 837
    .line 838
    move-result v7

    .line 839
    invoke-virtual {v1, v0, v7}, Landroid/os/Bundle;->getInt(Ljava/lang/String;I)I

    .line 840
    .line 841
    .line 842
    move-result v0

    .line 843
    if-ltz v0, :cond_1d

    .line 844
    .line 845
    sget-object v7, Ldqc;->h:Lacwt;

    .line 846
    .line 847
    move-object v10, v7

    .line 848
    check-cast v10, Lactz;

    .line 849
    .line 850
    invoke-virtual {v10}, Lactz;->a()I

    .line 851
    .line 852
    .line 853
    move-result v10

    .line 854
    if-ge v0, v10, :cond_1d

    .line 855
    .line 856
    invoke-interface {v7, v0}, Lacwt;->get(I)Ljava/lang/Object;

    .line 857
    .line 858
    .line 859
    move-result-object v0

    .line 860
    move-object v3, v0

    .line 861
    check-cast v3, Ldqc;

    .line 862
    .line 863
    :cond_1d
    new-instance v7, Ldqd;

    .line 864
    .line 865
    invoke-virtual {v1, v9, v4}, Landroid/os/Bundle;->getBoolean(Ljava/lang/String;Z)Z

    .line 866
    .line 867
    .line 868
    move-result v0

    .line 869
    invoke-virtual {v1, v8, v5}, Landroid/os/Bundle;->getBoolean(Ljava/lang/String;Z)Z

    .line 870
    .line 871
    .line 872
    move-result v4

    .line 873
    invoke-virtual {v1, v6, v5}, Landroid/os/Bundle;->getBoolean(Ljava/lang/String;Z)Z

    .line 874
    .line 875
    .line 876
    move-result v1

    .line 877
    invoke-direct {v7, v3, v0, v4, v1}, Ldqd;-><init>(Ldqc;ZZZ)V

    .line 878
    .line 879
    .line 880
    invoke-virtual {v7}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 881
    .line 882
    .line 883
    invoke-virtual {v7}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 884
    .line 885
    .line 886
    move-result-object v0

    .line 887
    const-string v1, "[CallEmbedded] DialerMetadataHint#create returning native DialerMetadataHint: "

    .line 888
    .line 889
    invoke-virtual {v1, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 890
    .line 891
    .line 892
    move-result-object v0

    .line 893
    invoke-static {v2, v0}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 894
    .line 895
    .line 896
    return-object v7

    .line 897
    :pswitch_d
    invoke-static {v1, v8}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 898
    .line 899
    .line 900
    new-instance v0, Ldqb;

    .line 901
    .line 902
    const-string v2, "action"

    .line 903
    .line 904
    invoke-virtual {v1, v2}, Landroid/os/Bundle;->getString(Ljava/lang/String;)Ljava/lang/String;

    .line 905
    .line 906
    .line 907
    move-result-object v2

    .line 908
    const-string v3, "packageName"

    .line 909
    .line 910
    invoke-virtual {v1, v3}, Landroid/os/Bundle;->getString(Ljava/lang/String;)Ljava/lang/String;

    .line 911
    .line 912
    .line 913
    move-result-object v3

    .line 914
    const-string v4, "data"

    .line 915
    .line 916
    const-class v5, Landroid/net/Uri;

    .line 917
    .line 918
    invoke-static {v1, v4, v5}, Lan$$ExternalSyntheticApiModelOutline0;->m(Landroid/os/Bundle;Ljava/lang/String;Ljava/lang/Class;)Ljava/lang/Object;

    .line 919
    .line 920
    .line 921
    move-result-object v4

    .line 922
    check-cast v4, Landroid/net/Uri;

    .line 923
    .line 924
    const-string v5, "type"

    .line 925
    .line 926
    invoke-virtual {v1, v5}, Landroid/os/Bundle;->getString(Ljava/lang/String;)Ljava/lang/String;

    .line 927
    .line 928
    .line 929
    move-result-object v5

    .line 930
    const-string v6, "extras"

    .line 931
    .line 932
    invoke-virtual {v1, v6}, Landroid/os/Bundle;->getBundle(Ljava/lang/String;)Landroid/os/Bundle;

    .line 933
    .line 934
    .line 935
    move-result-object v1

    .line 936
    move-object/from16 v18, v5

    .line 937
    .line 938
    move-object v5, v1

    .line 939
    move-object v1, v2

    .line 940
    move-object v2, v3

    .line 941
    move-object v3, v4

    .line 942
    move-object/from16 v4, v18

    .line 943
    .line 944
    invoke-direct/range {v0 .. v5}, Ldqb;-><init>(Ljava/lang/String;Ljava/lang/String;Landroid/net/Uri;Ljava/lang/String;Landroid/os/Bundle;)V

    .line 945
    .line 946
    .line 947
    :goto_e
    move-object v7, v0

    .line 948
    return-object v7

    .line 949
    :pswitch_e
    invoke-static {v1, v8}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 950
    .line 951
    .line 952
    const-string v0, "name"

    .line 953
    .line 954
    invoke-virtual {v1, v0}, Landroid/os/Bundle;->getString(Ljava/lang/String;)Ljava/lang/String;

    .line 955
    .line 956
    .line 957
    move-result-object v0

    .line 958
    if-nez v0, :cond_1e

    .line 959
    .line 960
    move-object v9, v6

    .line 961
    goto :goto_f

    .line 962
    :cond_1e
    move-object v9, v0

    .line 963
    :goto_f
    const-string v0, "phone_numbers"

    .line 964
    .line 965
    invoke-virtual {v1, v0}, Landroid/os/Bundle;->getStringArrayList(Ljava/lang/String;)Ljava/util/ArrayList;

    .line 966
    .line 967
    .line 968
    move-result-object v0

    .line 969
    if-nez v0, :cond_1f

    .line 970
    .line 971
    sget-object v0, Lacuo;->a:Lacuo;

    .line 972
    .line 973
    :cond_1f
    move-object v10, v0

    .line 974
    const-string v0, "lookup_key"

    .line 975
    .line 976
    invoke-virtual {v1, v0}, Landroid/os/Bundle;->getString(Ljava/lang/String;)Ljava/lang/String;

    .line 977
    .line 978
    .line 979
    move-result-object v0

    .line 980
    if-nez v0, :cond_20

    .line 981
    .line 982
    move-object v11, v6

    .line 983
    goto :goto_10

    .line 984
    :cond_20
    move-object v11, v0

    .line 985
    :goto_10
    const-string v0, "emails"

    .line 986
    .line 987
    invoke-virtual {v1, v0}, Landroid/os/Bundle;->getStringArrayList(Ljava/lang/String;)Ljava/util/ArrayList;

    .line 988
    .line 989
    .line 990
    move-result-object v0

    .line 991
    if-nez v0, :cond_21

    .line 992
    .line 993
    sget-object v0, Lacuo;->a:Lacuo;

    .line 994
    .line 995
    :cond_21
    move-object v12, v0

    .line 996
    const-string v0, "addresses"

    .line 997
    .line 998
    invoke-virtual {v1, v0}, Landroid/os/Bundle;->getStringArrayList(Ljava/lang/String;)Ljava/util/ArrayList;

    .line 999
    .line 1000
    .line 1001
    move-result-object v0

    .line 1002
    if-nez v0, :cond_22

    .line 1003
    .line 1004
    sget-object v0, Lacuo;->a:Lacuo;

    .line 1005
    .line 1006
    :cond_22
    move-object v13, v0

    .line 1007
    const-string v0, "birthday"

    .line 1008
    .line 1009
    invoke-virtual {v1, v0}, Landroid/os/Bundle;->getString(Ljava/lang/String;)Ljava/lang/String;

    .line 1010
    .line 1011
    .line 1012
    move-result-object v0

    .line 1013
    if-eqz v0, :cond_23

    .line 1014
    .line 1015
    invoke-static {v0}, Lj$/time/LocalDate;->parse(Ljava/lang/CharSequence;)Lj$/time/LocalDate;

    .line 1016
    .line 1017
    .line 1018
    move-result-object v7

    .line 1019
    :cond_23
    move-object v14, v7

    .line 1020
    new-instance v8, Ldqa;

    .line 1021
    .line 1022
    invoke-direct/range {v8 .. v14}, Ldqa;-><init>(Ljava/lang/String;Ljava/util/List;Ljava/lang/String;Ljava/util/List;Ljava/util/List;Lj$/time/LocalDate;)V

    .line 1023
    .line 1024
    .line 1025
    :goto_11
    move-object v7, v8

    .line 1026
    return-object v7

    .line 1027
    :pswitch_f
    invoke-static {v1, v8}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1028
    .line 1029
    .line 1030
    new-instance v7, Ldpw;

    .line 1031
    .line 1032
    sget-object v0, Ldpz;->b:Lacwt;

    .line 1033
    .line 1034
    const-string v2, "TYPE_KEY"

    .line 1035
    .line 1036
    invoke-virtual {v1, v2}, Landroid/os/Bundle;->getInt(Ljava/lang/String;)I

    .line 1037
    .line 1038
    .line 1039
    move-result v2

    .line 1040
    invoke-interface {v0, v2}, Lacwt;->get(I)Ljava/lang/Object;

    .line 1041
    .line 1042
    .line 1043
    move-result-object v0

    .line 1044
    check-cast v0, Ldpz;

    .line 1045
    .line 1046
    const-string v2, "DATA_KEY"

    .line 1047
    .line 1048
    invoke-virtual {v1, v2}, Landroid/os/Bundle;->getBoolean(Ljava/lang/String;)Z

    .line 1049
    .line 1050
    .line 1051
    move-result v1

    .line 1052
    invoke-direct {v7, v0, v1}, Ldpw;-><init>(Ldpz;Z)V

    .line 1053
    .line 1054
    .line 1055
    return-object v7

    .line 1056
    :pswitch_10
    invoke-static {v1, v8}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1057
    .line 1058
    .line 1059
    const-string v0, "surface"

    .line 1060
    .line 1061
    invoke-virtual {v1, v0}, Landroid/os/Bundle;->getString(Ljava/lang/String;)Ljava/lang/String;

    .line 1062
    .line 1063
    .line 1064
    move-result-object v0

    .line 1065
    const-string v2, "limit"

    .line 1066
    .line 1067
    invoke-virtual {v1, v2}, Landroid/os/Bundle;->containsKey(Ljava/lang/String;)Z

    .line 1068
    .line 1069
    .line 1070
    move-result v3

    .line 1071
    if-eqz v3, :cond_24

    .line 1072
    .line 1073
    invoke-virtual {v1, v2}, Landroid/os/Bundle;->getInt(Ljava/lang/String;)I

    .line 1074
    .line 1075
    .line 1076
    move-result v1

    .line 1077
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 1078
    .line 1079
    .line 1080
    move-result-object v1

    .line 1081
    goto :goto_12

    .line 1082
    :cond_24
    move-object v1, v7

    .line 1083
    :goto_12
    new-instance v2, Ldpc;

    .line 1084
    .line 1085
    sget-object v3, Ldpb;->d:Lacwt;

    .line 1086
    .line 1087
    new-instance v4, Lacub;

    .line 1088
    .line 1089
    check-cast v3, Lacue;

    .line 1090
    .line 1091
    invoke-direct {v4, v3}, Lacub;-><init>(Lacue;)V

    .line 1092
    .line 1093
    .line 1094
    :goto_13
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 1095
    .line 1096
    .line 1097
    move-result v3

    .line 1098
    if-eqz v3, :cond_26

    .line 1099
    .line 1100
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 1101
    .line 1102
    .line 1103
    move-result-object v3

    .line 1104
    move-object v5, v3

    .line 1105
    check-cast v5, Ldpb;

    .line 1106
    .line 1107
    iget-object v5, v5, Ldpb;->e:Ljava/lang/String;

    .line 1108
    .line 1109
    invoke-static {v5, v0}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 1110
    .line 1111
    .line 1112
    move-result v5

    .line 1113
    if-eqz v5, :cond_25

    .line 1114
    .line 1115
    move-object v7, v3

    .line 1116
    goto :goto_14

    .line 1117
    :cond_25
    goto :goto_13

    .line 1118
    :cond_26
    :goto_14
    check-cast v7, Ldpb;

    .line 1119
    .line 1120
    if-nez v7, :cond_27

    .line 1121
    .line 1122
    sget-object v7, Ldpb;->a:Ldpb;

    .line 1123
    .line 1124
    :cond_27
    invoke-direct {v2, v7, v1}, Ldpc;-><init>(Ldpb;Ljava/lang/Integer;)V

    .line 1125
    .line 1126
    .line 1127
    move-object v7, v2

    .line 1128
    return-object v7

    .line 1129
    :pswitch_11
    invoke-static {v1, v8}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1130
    .line 1131
    .line 1132
    const-string v0, "message_payload"

    .line 1133
    .line 1134
    invoke-virtual {v1, v0}, Landroid/os/Bundle;->getBundle(Ljava/lang/String;)Landroid/os/Bundle;

    .line 1135
    .line 1136
    .line 1137
    move-result-object v0

    .line 1138
    if-nez v0, :cond_28

    .line 1139
    .line 1140
    new-instance v0, Landroid/os/Bundle;

    .line 1141
    .line 1142
    invoke-direct {v0}, Landroid/os/Bundle;-><init>()V

    .line 1143
    .line 1144
    .line 1145
    :cond_28
    const-string v2, "text"

    .line 1146
    .line 1147
    invoke-virtual {v0, v2}, Landroid/os/Bundle;->getString(Ljava/lang/String;)Ljava/lang/String;

    .line 1148
    .line 1149
    .line 1150
    move-result-object v0

    .line 1151
    if-nez v0, :cond_29

    .line 1152
    .line 1153
    move-object v0, v6

    .line 1154
    :cond_29
    new-instance v2, Ldpa;

    .line 1155
    .line 1156
    invoke-direct {v2, v0}, Ldpa;-><init>(Ljava/lang/String;)V

    .line 1157
    .line 1158
    .line 1159
    const-string v0, "autofill_id"

    .line 1160
    .line 1161
    invoke-static {}, Lck$$ExternalSyntheticApiModelOutline1;->m$1()Ljava/lang/Class;

    .line 1162
    .line 1163
    .line 1164
    move-result-object v3

    .line 1165
    invoke-static {v1, v0, v3}, Lan$$ExternalSyntheticApiModelOutline0;->m(Landroid/os/Bundle;Ljava/lang/String;Ljava/lang/Class;)Ljava/lang/Object;

    .line 1166
    .line 1167
    .line 1168
    move-result-object v0

    .line 1169
    invoke-static {v0}, Lck$$ExternalSyntheticApiModelOutline1;->m(Ljava/lang/Object;)Landroid/view/autofill/AutofillId;

    .line 1170
    .line 1171
    .line 1172
    move-result-object v0

    .line 1173
    if-eqz v0, :cond_2c

    .line 1174
    .line 1175
    const-string v3, "activity_id"

    .line 1176
    .line 1177
    const-class v4, Landroid/app/assist/ActivityId;

    .line 1178
    .line 1179
    invoke-static {v1, v3, v4}, Lan$$ExternalSyntheticApiModelOutline0;->m(Landroid/os/Bundle;Ljava/lang/String;Ljava/lang/Class;)Ljava/lang/Object;

    .line 1180
    .line 1181
    .line 1182
    move-result-object v3

    .line 1183
    check-cast v3, Landroid/app/assist/ActivityId;

    .line 1184
    .line 1185
    if-eqz v3, :cond_2b

    .line 1186
    .line 1187
    const-string v4, "session_token"

    .line 1188
    .line 1189
    invoke-virtual {v1, v4}, Landroid/os/Bundle;->getString(Ljava/lang/String;)Ljava/lang/String;

    .line 1190
    .line 1191
    .line 1192
    move-result-object v1

    .line 1193
    if-eqz v1, :cond_2a

    .line 1194
    .line 1195
    move-object v6, v1

    .line 1196
    :cond_2a
    new-instance v7, Ldoz;

    .line 1197
    .line 1198
    invoke-direct {v7, v2, v0, v3, v6}, Ldoz;-><init>(Ldpa;Landroid/view/autofill/AutofillId;Landroid/app/assist/ActivityId;Ljava/lang/String;)V

    .line 1199
    .line 1200
    .line 1201
    goto :goto_17

    .line 1202
    :cond_2b
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 1203
    .line 1204
    const-string v1, "ActivityId is null"

    .line 1205
    .line 1206
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 1207
    .line 1208
    .line 1209
    throw v0

    .line 1210
    :cond_2c
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 1211
    .line 1212
    const-string v1, "AutofillId is null"

    .line 1213
    .line 1214
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 1215
    .line 1216
    .line 1217
    throw v0

    .line 1218
    :pswitch_12
    invoke-static {v1, v8}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1219
    .line 1220
    .line 1221
    new-instance v7, Ldow;

    .line 1222
    .line 1223
    const-string v0, "client_session_id"

    .line 1224
    .line 1225
    invoke-virtual {v1, v0}, Landroid/os/Bundle;->getString(Ljava/lang/String;)Ljava/lang/String;

    .line 1226
    .line 1227
    .line 1228
    move-result-object v0

    .line 1229
    if-eqz v0, :cond_2d

    .line 1230
    .line 1231
    move-object v6, v0

    .line 1232
    :cond_2d
    const-string v0, "data_source_block_list"

    .line 1233
    .line 1234
    invoke-virtual {v1, v0}, Landroid/os/Bundle;->getStringArrayList(Ljava/lang/String;)Ljava/util/ArrayList;

    .line 1235
    .line 1236
    .line 1237
    move-result-object v0

    .line 1238
    if-nez v0, :cond_2e

    .line 1239
    .line 1240
    sget-object v0, Lacuo;->a:Lacuo;

    .line 1241
    .line 1242
    :cond_2e
    invoke-direct {v7, v6, v0}, Ldow;-><init>(Ljava/lang/String;Ljava/util/List;)V

    .line 1243
    .line 1244
    .line 1245
    goto :goto_17

    .line 1246
    :pswitch_13
    invoke-static {v1, v8}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1247
    .line 1248
    .line 1249
    new-instance v7, Ldoy;

    .line 1250
    .line 1251
    invoke-direct {v7}, Ldoy;-><init>()V

    .line 1252
    .line 1253
    .line 1254
    goto :goto_17

    .line 1255
    :cond_2f
    move-object v6, v0

    .line 1256
    :goto_15
    const-string v0, "cardIdsToLiveDataResultBundle"

    .line 1257
    .line 1258
    invoke-virtual {v1, v0}, Landroid/os/Bundle;->getBundle(Ljava/lang/String;)Landroid/os/Bundle;

    .line 1259
    .line 1260
    .line 1261
    move-result-object v0

    .line 1262
    if-nez v0, :cond_30

    .line 1263
    .line 1264
    new-instance v0, Landroid/os/Bundle;

    .line 1265
    .line 1266
    invoke-direct {v0}, Landroid/os/Bundle;-><init>()V

    .line 1267
    .line 1268
    .line 1269
    :cond_30
    new-instance v1, Ljava/util/LinkedHashMap;

    .line 1270
    .line 1271
    invoke-direct {v1}, Ljava/util/LinkedHashMap;-><init>()V

    .line 1272
    .line 1273
    .line 1274
    invoke-virtual {v0}, Landroid/os/Bundle;->keySet()Ljava/util/Set;

    .line 1275
    .line 1276
    .line 1277
    move-result-object v2

    .line 1278
    invoke-interface {v2}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 1279
    .line 1280
    .line 1281
    move-result-object v2

    .line 1282
    :goto_16
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 1283
    .line 1284
    .line 1285
    move-result v3

    .line 1286
    if-eqz v3, :cond_31

    .line 1287
    .line 1288
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 1289
    .line 1290
    .line 1291
    move-result-object v3

    .line 1292
    check-cast v3, Ljava/lang/String;

    .line 1293
    .line 1294
    invoke-virtual {v0, v3}, Landroid/os/Bundle;->getBundle(Ljava/lang/String;)Landroid/os/Bundle;

    .line 1295
    .line 1296
    .line 1297
    move-result-object v4

    .line 1298
    invoke-interface {v1, v3, v4}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 1299
    .line 1300
    .line 1301
    goto :goto_16

    .line 1302
    :cond_31
    new-instance v7, Ldrl;

    .line 1303
    .line 1304
    invoke-direct {v7, v6, v1}, Ldrl;-><init>(Ljava/lang/String;Ljava/util/Map;)V

    .line 1305
    .line 1306
    .line 1307
    :goto_17
    return-object v7

    .line 1308
    nop

    .line 1309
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
