.class public final synthetic Lpl;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lacxs;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method public synthetic constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Lpl;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 18

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget v0, v0, Lpl;->$cid:I

    .line 4
    .line 5
    const-string v1, "entry"

    .line 6
    .line 7
    const/4 v2, 0x3

    .line 8
    const-string v3, "CXCP"

    .line 9
    .line 10
    const-string v4, "<unused var>"

    .line 11
    .line 12
    const/4 v5, 0x0

    .line 13
    const-string v6, "$this$dispatchToAll"

    .line 14
    .line 15
    const/4 v7, 0x1

    .line 16
    const-string v8, "it"

    .line 17
    .line 18
    const/4 v9, 0x0

    .line 19
    packed-switch v0, :pswitch_data_0

    .line 20
    .line 21
    .line 22
    move-object/from16 v0, p1

    .line 23
    .line 24
    check-cast v0, Lchi;

    .line 25
    .line 26
    const-string v1, "config"

    .line 27
    .line 28
    invoke-static {v0, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 29
    .line 30
    .line 31
    invoke-static {v0, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 32
    .line 33
    .line 34
    new-instance v0, Lactj;

    .line 35
    .line 36
    const-string v1, "An operation is not implemented."

    .line 37
    .line 38
    invoke-direct {v0, v1}, Lactj;-><init>(Ljava/lang/String;)V

    .line 39
    .line 40
    .line 41
    throw v0

    .line 42
    :pswitch_0
    move-object/from16 v0, p1

    .line 43
    .line 44
    check-cast v0, Lcet;

    .line 45
    .line 46
    const-string v1, "$this$initializer"

    .line 47
    .line 48
    invoke-static {v0, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 49
    .line 50
    .line 51
    new-instance v9, Lcdz;

    .line 52
    .line 53
    invoke-direct {v9}, Lcdz;-><init>()V

    .line 54
    .line 55
    .line 56
    return-object v9

    .line 57
    :pswitch_1
    move-object/from16 v0, p1

    .line 58
    .line 59
    check-cast v0, Lcbu;

    .line 60
    .line 61
    invoke-static {v0, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 62
    .line 63
    .line 64
    iget-boolean v0, v0, Lcbu;->b:Z

    .line 65
    .line 66
    invoke-static {v0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 67
    .line 68
    .line 69
    move-result-object v9

    .line 70
    return-object v9

    .line 71
    :pswitch_2
    move-object/from16 v0, p1

    .line 72
    .line 73
    check-cast v0, Lcbu;

    .line 74
    .line 75
    invoke-static {v0, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 76
    .line 77
    .line 78
    iget-object v0, v0, Lcbu;->a:Lcbw;

    .line 79
    .line 80
    if-eqz v0, :cond_0

    .line 81
    .line 82
    iget-object v0, v0, Lcbw;->a:Lcby;

    .line 83
    .line 84
    invoke-interface {v0}, Lcby;->getSignalTimeNanos()J

    .line 85
    .line 86
    .line 87
    move-result-wide v0

    .line 88
    const-wide v2, 0x7fffffffffffffffL

    .line 89
    .line 90
    .line 91
    .line 92
    .line 93
    cmp-long v0, v0, v2

    .line 94
    .line 95
    if-eqz v0, :cond_1

    .line 96
    .line 97
    :cond_0
    move v5, v7

    .line 98
    :cond_1
    invoke-static {v5}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 99
    .line 100
    .line 101
    move-result-object v9

    .line 102
    return-object v9

    .line 103
    :pswitch_3
    move-object/from16 v0, p1

    .line 104
    .line 105
    check-cast v0, Lcas;

    .line 106
    .line 107
    invoke-static {v0, v8}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 108
    .line 109
    .line 110
    new-instance v1, Ljava/lang/StringBuilder;

    .line 111
    .line 112
    const-string v2, "["

    .line 113
    .line 114
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 115
    .line 116
    .line 117
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 118
    .line 119
    .line 120
    const/16 v0, 0x5d

    .line 121
    .line 122
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 123
    .line 124
    .line 125
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 126
    .line 127
    .line 128
    move-result-object v9

    .line 129
    return-object v9

    .line 130
    :pswitch_4
    move-object/from16 v0, p1

    .line 131
    .line 132
    check-cast v0, Lcah;

    .line 133
    .line 134
    sget-object v1, Lbzy;->a:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 135
    .line 136
    const-string v1, "<this>"

    .line 137
    .line 138
    invoke-static {v0, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 139
    .line 140
    .line 141
    sget-object v1, Lcaf;->a:Lcaf;

    .line 142
    .line 143
    const-string v2, "configAttributes"

    .line 144
    .line 145
    invoke-static {v1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 146
    .line 147
    .line 148
    iget-object v0, v0, Lcah;->c:Lcaj;

    .line 149
    .line 150
    invoke-static {v1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 151
    .line 152
    .line 153
    new-array v13, v7, [Landroid/opengl/EGLConfig;

    .line 154
    .line 155
    invoke-static {}, Lcai;->b()Landroid/opengl/EGLDisplay;

    .line 156
    .line 157
    .line 158
    move-result-object v10

    .line 159
    filled-new-array {v7}, [I

    .line 160
    .line 161
    .line 162
    move-result-object v16

    .line 163
    iget-object v11, v1, Lcaf;->b:[I

    .line 164
    .line 165
    const/4 v15, 0x1

    .line 166
    const/16 v17, 0x0

    .line 167
    .line 168
    const/4 v12, 0x0

    .line 169
    const/4 v14, 0x0

    .line 170
    invoke-static/range {v10 .. v17}, Landroid/opengl/EGL14;->eglChooseConfig(Landroid/opengl/EGLDisplay;[II[Landroid/opengl/EGLConfig;II[II)Z

    .line 171
    .line 172
    .line 173
    move-result v0

    .line 174
    if-eqz v0, :cond_2

    .line 175
    .line 176
    aget-object v9, v13, v5

    .line 177
    .line 178
    :cond_2
    if-nez v9, :cond_9

    .line 179
    .line 180
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 181
    .line 182
    const-string v1, "Unable to obtain config for 8 bit EGL configuration"

    .line 183
    .line 184
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 185
    .line 186
    .line 187
    throw v0

    .line 188
    :pswitch_5
    move-object/from16 v0, p1

    .line 189
    .line 190
    check-cast v0, Ljava/lang/Void;

    .line 191
    .line 192
    sget-object v9, Layk;->a:Layk;

    .line 193
    .line 194
    return-object v9

    .line 195
    :pswitch_6
    move-object/from16 v9, p1

    .line 196
    .line 197
    check-cast v9, Latk;

    .line 198
    .line 199
    invoke-static {v9, v8}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 200
    .line 201
    .line 202
    return-object v9

    .line 203
    :pswitch_7
    move-object/from16 v9, p1

    .line 204
    .line 205
    check-cast v9, Latk;

    .line 206
    .line 207
    invoke-static {v9, v8}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 208
    .line 209
    .line 210
    return-object v9

    .line 211
    :pswitch_8
    move-object/from16 v0, p1

    .line 212
    .line 213
    check-cast v0, Lans;

    .line 214
    .line 215
    invoke-static {v0, v8}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 216
    .line 217
    .line 218
    iget-object v9, v0, Lans;->j:Latk;

    .line 219
    .line 220
    return-object v9

    .line 221
    :pswitch_9
    move-object/from16 v0, p1

    .line 222
    .line 223
    check-cast v0, Ljava/util/List;

    .line 224
    .line 225
    invoke-static {v0, v8}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 226
    .line 227
    .line 228
    sget-object v9, Lactx;->a:Lactx;

    .line 229
    .line 230
    return-object v9

    .line 231
    :pswitch_a
    invoke-static/range {p1 .. p1}, Lagq;->b(Ljava/lang/Object;)Ljava/lang/String;

    .line 232
    .line 233
    .line 234
    move-result-object v9

    .line 235
    return-object v9

    .line 236
    :pswitch_b
    move-object/from16 v0, p1

    .line 237
    .line 238
    check-cast v0, Lactx;

    .line 239
    .line 240
    invoke-static {v0, v4}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 241
    .line 242
    .line 243
    sget-object v9, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 244
    .line 245
    return-object v9

    .line 246
    :pswitch_c
    move-object/from16 v0, p1

    .line 247
    .line 248
    check-cast v0, Lapp;

    .line 249
    .line 250
    const-string v1, "result"

    .line 251
    .line 252
    invoke-static {v0, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 253
    .line 254
    .line 255
    sget v2, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 256
    .line 257
    const/16 v3, 0x1d

    .line 258
    .line 259
    if-lt v2, v3, :cond_9

    .line 260
    .line 261
    invoke-static {v0, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 262
    .line 263
    .line 264
    instance-of v1, v0, Lakd;

    .line 265
    .line 266
    if-eqz v1, :cond_3

    .line 267
    .line 268
    move-object v1, v0

    .line 269
    check-cast v1, Lakd;

    .line 270
    .line 271
    goto :goto_0

    .line 272
    :cond_3
    move-object v1, v9

    .line 273
    :goto_0
    if-eqz v1, :cond_4

    .line 274
    .line 275
    const-class v2, Laae;

    .line 276
    .line 277
    invoke-interface {v1, v2}, Lakd;->k(Ljava/lang/Class;)Ljava/lang/Object;

    .line 278
    .line 279
    .line 280
    move-result-object v2

    .line 281
    check-cast v2, Laae;

    .line 282
    .line 283
    if-eqz v2, :cond_4

    .line 284
    .line 285
    invoke-static {}, Ley$$ExternalSyntheticApiModelOutline0;->m()Landroid/hardware/camera2/CaptureResult$Key;

    .line 286
    .line 287
    .line 288
    move-result-object v3

    .line 289
    const-string v4, "LOGICAL_MULTI_CAMERA_ACTIVE_PHYSICAL_ID"

    .line 290
    .line 291
    invoke-static {v3, v4}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 292
    .line 293
    .line 294
    invoke-interface {v2, v3}, Laae;->b(Landroid/hardware/camera2/CaptureResult$Key;)Ljava/lang/Object;

    .line 295
    .line 296
    .line 297
    move-result-object v2

    .line 298
    check-cast v2, Ljava/lang/String;

    .line 299
    .line 300
    if-nez v2, :cond_7

    .line 301
    .line 302
    :cond_4
    if-eqz v1, :cond_5

    .line 303
    .line 304
    const-class v2, Landroid/hardware/camera2/CaptureResult;

    .line 305
    .line 306
    invoke-interface {v1, v2}, Lakd;->k(Ljava/lang/Class;)Ljava/lang/Object;

    .line 307
    .line 308
    .line 309
    move-result-object v1

    .line 310
    check-cast v1, Landroid/hardware/camera2/CaptureResult;

    .line 311
    .line 312
    if-eqz v1, :cond_5

    .line 313
    .line 314
    invoke-static {}, Ley$$ExternalSyntheticApiModelOutline0;->m()Landroid/hardware/camera2/CaptureResult$Key;

    .line 315
    .line 316
    .line 317
    move-result-object v2

    .line 318
    invoke-virtual {v1, v2}, Landroid/hardware/camera2/CaptureResult;->get(Landroid/hardware/camera2/CaptureResult$Key;)Ljava/lang/Object;

    .line 319
    .line 320
    .line 321
    move-result-object v1

    .line 322
    check-cast v1, Ljava/lang/String;

    .line 323
    .line 324
    move-object v2, v1

    .line 325
    goto :goto_1

    .line 326
    :cond_5
    move-object v2, v9

    .line 327
    :goto_1
    if-nez v2, :cond_7

    .line 328
    .line 329
    invoke-interface {v0}, Lapp;->b()Landroid/hardware/camera2/CaptureResult;

    .line 330
    .line 331
    .line 332
    move-result-object v0

    .line 333
    if-eqz v0, :cond_6

    .line 334
    .line 335
    invoke-static {}, Ley$$ExternalSyntheticApiModelOutline0;->m()Landroid/hardware/camera2/CaptureResult$Key;

    .line 336
    .line 337
    .line 338
    move-result-object v1

    .line 339
    invoke-virtual {v0, v1}, Landroid/hardware/camera2/CaptureResult;->get(Landroid/hardware/camera2/CaptureResult$Key;)Ljava/lang/Object;

    .line 340
    .line 341
    .line 342
    move-result-object v0

    .line 343
    move-object v2, v0

    .line 344
    check-cast v2, Ljava/lang/String;

    .line 345
    .line 346
    goto :goto_2

    .line 347
    :cond_6
    move-object v2, v9

    .line 348
    :cond_7
    :goto_2
    if-eqz v2, :cond_9

    .line 349
    .line 350
    invoke-interface {v2}, Ljava/lang/CharSequence;->length()I

    .line 351
    .line 352
    .line 353
    move-result v0

    .line 354
    if-eqz v0, :cond_9

    .line 355
    .line 356
    move-object v9, v2

    .line 357
    goto :goto_3

    .line 358
    :pswitch_d
    move-object/from16 v0, p1

    .line 359
    .line 360
    check-cast v0, Ljava/lang/Throwable;

    .line 361
    .line 362
    invoke-static {v3, v2}, Lamq;->f(Ljava/lang/String;I)Z

    .line 363
    .line 364
    .line 365
    sget-object v9, Lactx;->a:Lactx;

    .line 366
    .line 367
    goto :goto_3

    .line 368
    :pswitch_e
    move-object/from16 v0, p1

    .line 369
    .line 370
    check-cast v0, Ljava/lang/Throwable;

    .line 371
    .line 372
    invoke-static {v3, v2}, Lamq;->f(Ljava/lang/String;I)Z

    .line 373
    .line 374
    .line 375
    sget-object v9, Lactx;->a:Lactx;

    .line 376
    .line 377
    goto :goto_3

    .line 378
    :pswitch_f
    move-object/from16 v0, p1

    .line 379
    .line 380
    check-cast v0, Laad;

    .line 381
    .line 382
    invoke-static {v0, v4}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 383
    .line 384
    .line 385
    sget-object v9, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 386
    .line 387
    goto :goto_3

    .line 388
    :pswitch_10
    move-object/from16 v0, p1

    .line 389
    .line 390
    check-cast v0, Lauh;

    .line 391
    .line 392
    invoke-static {v0, v6}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 393
    .line 394
    .line 395
    sget-object v9, Lactx;->a:Lactx;

    .line 396
    .line 397
    goto :goto_3

    .line 398
    :pswitch_11
    move-object/from16 v0, p1

    .line 399
    .line 400
    check-cast v0, Lauh;

    .line 401
    .line 402
    invoke-static {v0, v6}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 403
    .line 404
    .line 405
    invoke-virtual {v0}, Lauh;->b()V

    .line 406
    .line 407
    .line 408
    sget-object v9, Lactx;->a:Lactx;

    .line 409
    .line 410
    goto :goto_3

    .line 411
    :pswitch_12
    move-object/from16 v0, p1

    .line 412
    .line 413
    check-cast v0, Landroid/content/res/Resources;

    .line 414
    .line 415
    const-string v1, "resources"

    .line 416
    .line 417
    invoke-static {v0, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 418
    .line 419
    .line 420
    invoke-virtual {v0}, Landroid/content/res/Resources;->getConfiguration()Landroid/content/res/Configuration;

    .line 421
    .line 422
    .line 423
    move-result-object v0

    .line 424
    iget v0, v0, Landroid/content/res/Configuration;->uiMode:I

    .line 425
    .line 426
    and-int/lit8 v0, v0, 0x30

    .line 427
    .line 428
    const/16 v1, 0x20

    .line 429
    .line 430
    if-ne v0, v1, :cond_8

    .line 431
    .line 432
    move v5, v7

    .line 433
    :cond_8
    invoke-static {v5}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 434
    .line 435
    .line 436
    move-result-object v9

    .line 437
    goto :goto_3

    .line 438
    :pswitch_13
    move-object/from16 v0, p1

    .line 439
    .line 440
    check-cast v0, Lauh;

    .line 441
    .line 442
    invoke-static {v0, v6}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 443
    .line 444
    .line 445
    invoke-virtual {v0}, Lauh;->a()V

    .line 446
    .line 447
    .line 448
    sget-object v9, Lactx;->a:Lactx;

    .line 449
    .line 450
    :cond_9
    :goto_3
    return-object v9

    .line 451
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
