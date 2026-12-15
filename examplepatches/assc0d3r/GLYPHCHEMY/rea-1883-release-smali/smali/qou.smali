.class public final Lqou;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static final a:Lwyx;

.field private static final b:Landroid/util/SparseArray;


# direct methods
.method static constructor <clinit>()V
    .locals 21

    .line 1
    const/high16 v0, 0x41000000    # 8.0f

    .line 2
    .line 3
    invoke-static {v0}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    const/high16 v1, 0x41200000    # 10.0f

    .line 8
    .line 9
    invoke-static {v1}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 10
    .line 11
    .line 12
    move-result-object v1

    .line 13
    const/high16 v2, 0x41400000    # 12.0f

    .line 14
    .line 15
    invoke-static {v2}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 16
    .line 17
    .line 18
    move-result-object v2

    .line 19
    const/high16 v3, 0x41600000    # 14.0f

    .line 20
    .line 21
    invoke-static {v3}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 22
    .line 23
    .line 24
    move-result-object v3

    .line 25
    const/high16 v4, 0x41900000    # 18.0f

    .line 26
    .line 27
    invoke-static {v4}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 28
    .line 29
    .line 30
    move-result-object v4

    .line 31
    const/high16 v5, 0x41a00000    # 20.0f

    .line 32
    .line 33
    invoke-static {v5}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 34
    .line 35
    .line 36
    move-result-object v5

    .line 37
    const/high16 v6, 0x41c00000    # 24.0f

    .line 38
    .line 39
    invoke-static {v6}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 40
    .line 41
    .line 42
    move-result-object v6

    .line 43
    const/high16 v7, 0x41f00000    # 30.0f

    .line 44
    .line 45
    invoke-static {v7}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 46
    .line 47
    .line 48
    move-result-object v7

    .line 49
    const/high16 v8, 0x42c80000    # 100.0f

    .line 50
    .line 51
    invoke-static {v8}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 52
    .line 53
    .line 54
    move-result-object v8

    .line 55
    invoke-static/range {v0 .. v8}, Lwyx;->y(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lwyx;

    .line 56
    .line 57
    .line 58
    move-result-object v9

    .line 59
    sput-object v9, Lqou;->a:Lwyx;

    .line 60
    .line 61
    new-instance v9, Landroid/util/SparseArray;

    .line 62
    .line 63
    invoke-direct {v9}, Landroid/util/SparseArray;-><init>()V

    .line 64
    .line 65
    .line 66
    new-instance v10, Lqot;

    .line 67
    .line 68
    invoke-static/range {v0 .. v8}, Lwyx;->y(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lwyx;

    .line 69
    .line 70
    .line 71
    move-result-object v11

    .line 72
    const v12, 0x41133333    # 9.2f

    .line 73
    .line 74
    .line 75
    invoke-static {v12}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 76
    .line 77
    .line 78
    move-result-object v12

    .line 79
    const/high16 v13, 0x41380000    # 11.5f

    .line 80
    .line 81
    invoke-static {v13}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 82
    .line 83
    .line 84
    move-result-object v13

    .line 85
    const v14, 0x415ccccd    # 13.8f

    .line 86
    .line 87
    .line 88
    invoke-static {v14}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 89
    .line 90
    .line 91
    move-result-object v14

    .line 92
    const v15, 0x41833333    # 16.4f

    .line 93
    .line 94
    .line 95
    invoke-static {v15}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 96
    .line 97
    .line 98
    move-result-object v15

    .line 99
    const v16, 0x419e6666    # 19.8f

    .line 100
    .line 101
    .line 102
    invoke-static/range {v16 .. v16}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 103
    .line 104
    .line 105
    move-result-object v16

    .line 106
    const v17, 0x41ae6666    # 21.8f

    .line 107
    .line 108
    .line 109
    invoke-static/range {v17 .. v17}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 110
    .line 111
    .line 112
    move-result-object v17

    .line 113
    const v18, 0x41c9999a    # 25.2f

    .line 114
    .line 115
    .line 116
    invoke-static/range {v18 .. v18}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 117
    .line 118
    .line 119
    move-result-object v18

    .line 120
    move-object/from16 v19, v0

    .line 121
    .line 122
    move-object v0, v9

    .line 123
    move-object v9, v14

    .line 124
    move-object v14, v7

    .line 125
    move-object v7, v12

    .line 126
    move-object/from16 v12, v17

    .line 127
    .line 128
    move-object/from16 v17, v2

    .line 129
    .line 130
    move-object v2, v11

    .line 131
    move-object/from16 v11, v16

    .line 132
    .line 133
    move-object/from16 v16, v1

    .line 134
    .line 135
    move-object v1, v10

    .line 136
    move-object v10, v15

    .line 137
    move-object v15, v8

    .line 138
    move-object v8, v13

    .line 139
    move-object/from16 v13, v18

    .line 140
    .line 141
    invoke-static/range {v7 .. v15}, Lwyx;->y(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lwyx;

    .line 142
    .line 143
    .line 144
    move-result-object v7

    .line 145
    move-object v9, v14

    .line 146
    move-object v8, v15

    .line 147
    invoke-direct {v1, v2, v7}, Lqot;-><init>(Lwyx;Lwyx;)V

    .line 148
    .line 149
    .line 150
    const/16 v2, 0x73

    .line 151
    .line 152
    invoke-virtual {v0, v2, v1}, Landroid/util/SparseArray;->put(ILjava/lang/Object;)V

    .line 153
    .line 154
    .line 155
    new-instance v10, Lqot;

    .line 156
    .line 157
    move-object v7, v9

    .line 158
    move-object/from16 v1, v16

    .line 159
    .line 160
    move-object/from16 v2, v17

    .line 161
    .line 162
    move-object v9, v0

    .line 163
    move-object/from16 v0, v19

    .line 164
    .line 165
    invoke-static/range {v0 .. v8}, Lwyx;->y(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lwyx;

    .line 166
    .line 167
    .line 168
    move-result-object v11

    .line 169
    const v12, 0x41266666    # 10.4f

    .line 170
    .line 171
    .line 172
    invoke-static {v12}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 173
    .line 174
    .line 175
    move-result-object v12

    .line 176
    const/high16 v13, 0x41500000    # 13.0f

    .line 177
    .line 178
    invoke-static {v13}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 179
    .line 180
    .line 181
    move-result-object v13

    .line 182
    const v14, 0x4179999a    # 15.6f

    .line 183
    .line 184
    .line 185
    invoke-static {v14}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 186
    .line 187
    .line 188
    move-result-object v14

    .line 189
    const v15, 0x41966666    # 18.8f

    .line 190
    .line 191
    .line 192
    invoke-static {v15}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 193
    .line 194
    .line 195
    move-result-object v15

    .line 196
    const v16, 0x41accccd    # 21.6f

    .line 197
    .line 198
    .line 199
    invoke-static/range {v16 .. v16}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 200
    .line 201
    .line 202
    move-result-object v16

    .line 203
    const v17, 0x41bccccd    # 23.6f

    .line 204
    .line 205
    .line 206
    invoke-static/range {v17 .. v17}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 207
    .line 208
    .line 209
    move-result-object v17

    .line 210
    const v18, 0x41d33333    # 26.4f

    .line 211
    .line 212
    .line 213
    invoke-static/range {v18 .. v18}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 214
    .line 215
    .line 216
    move-result-object v18

    .line 217
    move-object v0, v9

    .line 218
    move-object v9, v14

    .line 219
    move-object v14, v7

    .line 220
    move-object v7, v12

    .line 221
    move-object/from16 v12, v17

    .line 222
    .line 223
    move-object/from16 v17, v2

    .line 224
    .line 225
    move-object v2, v11

    .line 226
    move-object/from16 v11, v16

    .line 227
    .line 228
    move-object/from16 v16, v1

    .line 229
    .line 230
    move-object v1, v10

    .line 231
    move-object v10, v15

    .line 232
    move-object v15, v8

    .line 233
    move-object v8, v13

    .line 234
    move-object/from16 v13, v18

    .line 235
    .line 236
    invoke-static/range {v7 .. v15}, Lwyx;->y(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lwyx;

    .line 237
    .line 238
    .line 239
    move-result-object v7

    .line 240
    move-object v9, v14

    .line 241
    move-object v8, v15

    .line 242
    invoke-direct {v1, v2, v7}, Lqot;-><init>(Lwyx;Lwyx;)V

    .line 243
    .line 244
    .line 245
    const/16 v2, 0x82

    .line 246
    .line 247
    invoke-virtual {v0, v2, v1}, Landroid/util/SparseArray;->put(ILjava/lang/Object;)V

    .line 248
    .line 249
    .line 250
    new-instance v12, Lqot;

    .line 251
    .line 252
    move-object v14, v0

    .line 253
    move-object v7, v9

    .line 254
    move-object/from16 v1, v16

    .line 255
    .line 256
    move-object/from16 v2, v17

    .line 257
    .line 258
    move-object/from16 v0, v19

    .line 259
    .line 260
    invoke-static/range {v0 .. v8}, Lwyx;->y(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lwyx;

    .line 261
    .line 262
    .line 263
    move-result-object v13

    .line 264
    move-object v15, v3

    .line 265
    move-object/from16 v16, v5

    .line 266
    .line 267
    const/high16 v3, 0x41700000    # 15.0f

    .line 268
    .line 269
    invoke-static {v3}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 270
    .line 271
    .line 272
    move-result-object v3

    .line 273
    const/high16 v5, 0x41b00000    # 22.0f

    .line 274
    .line 275
    invoke-static {v5}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 276
    .line 277
    .line 278
    move-result-object v5

    .line 279
    const/high16 v9, 0x41d00000    # 26.0f

    .line 280
    .line 281
    invoke-static {v9}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 282
    .line 283
    .line 284
    move-result-object v9

    .line 285
    const/high16 v10, 0x41e00000    # 28.0f

    .line 286
    .line 287
    invoke-static {v10}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 288
    .line 289
    .line 290
    move-result-object v10

    .line 291
    move-object/from16 v20, v9

    .line 292
    .line 293
    move-object v9, v7

    .line 294
    move-object/from16 v7, v20

    .line 295
    .line 296
    move-object/from16 v20, v10

    .line 297
    .line 298
    move-object v10, v8

    .line 299
    move-object/from16 v8, v20

    .line 300
    .line 301
    invoke-static/range {v2 .. v10}, Lwyx;->y(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lwyx;

    .line 302
    .line 303
    .line 304
    move-result-object v3

    .line 305
    move-object/from16 v17, v7

    .line 306
    .line 307
    move-object v7, v9

    .line 308
    move-object v8, v10

    .line 309
    invoke-direct {v12, v13, v3}, Lqot;-><init>(Lwyx;Lwyx;)V

    .line 310
    .line 311
    .line 312
    const/16 v3, 0x96

    .line 313
    .line 314
    invoke-virtual {v14, v3, v12}, Landroid/util/SparseArray;->put(ILjava/lang/Object;)V

    .line 315
    .line 316
    .line 317
    new-instance v13, Lqot;

    .line 318
    .line 319
    move-object v3, v15

    .line 320
    move-object/from16 v5, v16

    .line 321
    .line 322
    invoke-static/range {v0 .. v8}, Lwyx;->y(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lwyx;

    .line 323
    .line 324
    .line 325
    move-result-object v15

    .line 326
    move-object/from16 v18, v6

    .line 327
    .line 328
    move-object/from16 v19, v7

    .line 329
    .line 330
    const v5, 0x41666666    # 14.4f

    .line 331
    .line 332
    .line 333
    invoke-static {v5}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 334
    .line 335
    .line 336
    move-result-object v5

    .line 337
    const v6, 0x41c33333    # 24.4f

    .line 338
    .line 339
    .line 340
    invoke-static {v6}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 341
    .line 342
    .line 343
    move-result-object v7

    .line 344
    const v6, 0x41dccccd    # 27.6f

    .line 345
    .line 346
    .line 347
    invoke-static {v6}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 348
    .line 349
    .line 350
    move-result-object v6

    .line 351
    const v9, 0x41f66666    # 30.8f

    .line 352
    .line 353
    .line 354
    invoke-static {v9}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 355
    .line 356
    .line 357
    move-result-object v9

    .line 358
    const v10, 0x42033333    # 32.8f

    .line 359
    .line 360
    .line 361
    invoke-static {v10}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 362
    .line 363
    .line 364
    move-result-object v10

    .line 365
    const v12, 0x420b3333    # 34.8f

    .line 366
    .line 367
    .line 368
    invoke-static {v12}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 369
    .line 370
    .line 371
    move-result-object v12

    .line 372
    move-object/from16 v20, v5

    .line 373
    .line 374
    move-object v5, v4

    .line 375
    move-object/from16 v4, v20

    .line 376
    .line 377
    move-object/from16 v20, v8

    .line 378
    .line 379
    move-object v8, v6

    .line 380
    move-object v6, v11

    .line 381
    move-object v11, v12

    .line 382
    move-object/from16 v12, v20

    .line 383
    .line 384
    invoke-static/range {v4 .. v12}, Lwyx;->y(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lwyx;

    .line 385
    .line 386
    .line 387
    move-result-object v4

    .line 388
    move-object v8, v12

    .line 389
    invoke-direct {v13, v15, v4}, Lqot;-><init>(Lwyx;Lwyx;)V

    .line 390
    .line 391
    .line 392
    const/16 v4, 0xb4

    .line 393
    .line 394
    invoke-virtual {v14, v4, v13}, Landroid/util/SparseArray;->put(ILjava/lang/Object;)V

    .line 395
    .line 396
    .line 397
    new-instance v15, Lqot;

    .line 398
    .line 399
    move-object v4, v5

    .line 400
    move-object/from16 v5, v16

    .line 401
    .line 402
    move-object/from16 v6, v18

    .line 403
    .line 404
    move-object/from16 v7, v19

    .line 405
    .line 406
    invoke-static/range {v0 .. v8}, Lwyx;->y(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lwyx;

    .line 407
    .line 408
    .line 409
    move-result-object v0

    .line 410
    const/high16 v1, 0x41800000    # 16.0f

    .line 411
    .line 412
    invoke-static {v1}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 413
    .line 414
    .line 415
    move-result-object v1

    .line 416
    const/high16 v2, 0x42080000    # 34.0f

    .line 417
    .line 418
    invoke-static {v2}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 419
    .line 420
    .line 421
    move-result-object v10

    .line 422
    const/high16 v2, 0x42100000    # 36.0f

    .line 423
    .line 424
    invoke-static {v2}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 425
    .line 426
    .line 427
    move-result-object v11

    .line 428
    const/high16 v2, 0x42180000    # 38.0f

    .line 429
    .line 430
    invoke-static {v2}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 431
    .line 432
    .line 433
    move-result-object v12

    .line 434
    move-object v9, v7

    .line 435
    move-object v13, v8

    .line 436
    move-object/from16 v8, v17

    .line 437
    .line 438
    move-object v7, v6

    .line 439
    move-object v6, v5

    .line 440
    move-object v5, v1

    .line 441
    invoke-static/range {v5 .. v13}, Lwyx;->y(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lwyx;

    .line 442
    .line 443
    .line 444
    move-result-object v1

    .line 445
    invoke-direct {v15, v0, v1}, Lqot;-><init>(Lwyx;Lwyx;)V

    .line 446
    .line 447
    .line 448
    const/16 v0, 0xc8

    .line 449
    .line 450
    invoke-virtual {v14, v0, v15}, Landroid/util/SparseArray;->put(ILjava/lang/Object;)V

    .line 451
    .line 452
    .line 453
    sput-object v14, Lqou;->b:Landroid/util/SparseArray;

    .line 454
    .line 455
    return-void
.end method

.method public static a(Landroid/content/Context;)F
    .locals 2

    .line 1
    invoke-static {p0}, Lqov;->a(Landroid/content/Context;)F

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x0

    .line 6
    cmpl-float v1, v0, v1

    .line 7
    .line 8
    if-gtz v1, :cond_0

    .line 9
    .line 10
    invoke-virtual {p0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    invoke-virtual {p0}, Landroid/content/res/Resources;->getConfiguration()Landroid/content/res/Configuration;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    iget v0, p0, Landroid/content/res/Configuration;->fontScale:F

    .line 19
    .line 20
    :cond_0
    return v0
.end method

.method public static b(Landroid/content/Context;)Lqot;
    .locals 6

    .line 1
    invoke-static {p0}, Lqou;->a(Landroid/content/Context;)F

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    const/high16 v0, 0x3f800000    # 1.0f

    .line 6
    .line 7
    cmpl-float v1, p0, v0

    .line 8
    .line 9
    if-eqz v1, :cond_4

    .line 10
    .line 11
    const/high16 v1, 0x42c80000    # 100.0f

    .line 12
    .line 13
    mul-float/2addr v1, p0

    .line 14
    sget-object v2, Lqou;->b:Landroid/util/SparseArray;

    .line 15
    .line 16
    float-to-int v1, v1

    .line 17
    invoke-virtual {v2, v1}, Landroid/util/SparseArray;->get(I)Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object v3

    .line 21
    check-cast v3, Lqot;

    .line 22
    .line 23
    if-nez v3, :cond_5

    .line 24
    .line 25
    invoke-virtual {v2, v1}, Landroid/util/SparseArray;->indexOfKey(I)I

    .line 26
    .line 27
    .line 28
    move-result v1

    .line 29
    if-ltz v1, :cond_0

    .line 30
    .line 31
    invoke-virtual {v2, v1}, Landroid/util/SparseArray;->valueAt(I)Ljava/lang/Object;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    move-object v3, p0

    .line 36
    check-cast v3, Lqot;

    .line 37
    .line 38
    return-object v3

    .line 39
    :cond_0
    add-int/lit8 v1, v1, 0x1

    .line 40
    .line 41
    neg-int v1, v1

    .line 42
    add-int/lit8 v3, v1, -0x1

    .line 43
    .line 44
    if-gez v3, :cond_1

    .line 45
    .line 46
    new-instance v3, Lqot;

    .line 47
    .line 48
    invoke-static {v0}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 49
    .line 50
    .line 51
    move-result-object v0

    .line 52
    invoke-static {v0}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 53
    .line 54
    .line 55
    move-result-object v0

    .line 56
    invoke-static {p0}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 57
    .line 58
    .line 59
    move-result-object p0

    .line 60
    invoke-static {p0}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 61
    .line 62
    .line 63
    move-result-object p0

    .line 64
    invoke-direct {v3, v0, p0}, Lqot;-><init>(Lwyx;Lwyx;)V

    .line 65
    .line 66
    .line 67
    goto :goto_1

    .line 68
    :cond_1
    invoke-virtual {v2}, Landroid/util/SparseArray;->size()I

    .line 69
    .line 70
    .line 71
    move-result v0

    .line 72
    if-lt v1, v0, :cond_2

    .line 73
    .line 74
    invoke-virtual {v2}, Landroid/util/SparseArray;->size()I

    .line 75
    .line 76
    .line 77
    move-result p0

    .line 78
    add-int/lit8 p0, p0, -0x1

    .line 79
    .line 80
    invoke-virtual {v2, p0}, Landroid/util/SparseArray;->valueAt(I)Ljava/lang/Object;

    .line 81
    .line 82
    .line 83
    move-result-object p0

    .line 84
    move-object v3, p0

    .line 85
    check-cast v3, Lqot;

    .line 86
    .line 87
    goto :goto_1

    .line 88
    :cond_2
    invoke-virtual {v2, v3}, Landroid/util/SparseArray;->keyAt(I)I

    .line 89
    .line 90
    .line 91
    move-result v0

    .line 92
    invoke-static {v0}, Lqou;->c(I)F

    .line 93
    .line 94
    .line 95
    move-result v0

    .line 96
    invoke-virtual {v2, v1}, Landroid/util/SparseArray;->keyAt(I)I

    .line 97
    .line 98
    .line 99
    move-result v4

    .line 100
    invoke-static {v4}, Lqou;->c(I)F

    .line 101
    .line 102
    .line 103
    move-result v4

    .line 104
    invoke-static {v0, v4, p0}, Lswa;->o(FFF)F

    .line 105
    .line 106
    .line 107
    move-result p0

    .line 108
    invoke-virtual {v2, v3}, Landroid/util/SparseArray;->valueAt(I)Ljava/lang/Object;

    .line 109
    .line 110
    .line 111
    move-result-object v0

    .line 112
    check-cast v0, Lqot;

    .line 113
    .line 114
    invoke-virtual {v2, v1}, Landroid/util/SparseArray;->valueAt(I)Ljava/lang/Object;

    .line 115
    .line 116
    .line 117
    move-result-object v1

    .line 118
    check-cast v1, Lqot;

    .line 119
    .line 120
    new-instance v2, Ljava/util/ArrayList;

    .line 121
    .line 122
    invoke-direct {v2}, Ljava/util/ArrayList;-><init>()V

    .line 123
    .line 124
    .line 125
    const/4 v3, 0x0

    .line 126
    :goto_0
    sget-object v4, Lqou;->a:Lwyx;

    .line 127
    .line 128
    move-object v5, v4

    .line 129
    check-cast v5, Lxed;

    .line 130
    .line 131
    iget v5, v5, Lxed;->d:I

    .line 132
    .line 133
    if-ge v3, v5, :cond_3

    .line 134
    .line 135
    invoke-virtual {v4, v3}, Lwyx;->get(I)Ljava/lang/Object;

    .line 136
    .line 137
    .line 138
    move-result-object v4

    .line 139
    check-cast v4, Ljava/lang/Float;

    .line 140
    .line 141
    invoke-virtual {v4}, Ljava/lang/Float;->floatValue()F

    .line 142
    .line 143
    .line 144
    move-result v4

    .line 145
    invoke-virtual {v0, v4}, Lqot;->b(F)F

    .line 146
    .line 147
    .line 148
    move-result v5

    .line 149
    invoke-virtual {v1, v4}, Lqot;->b(F)F

    .line 150
    .line 151
    .line 152
    move-result v4

    .line 153
    sub-float/2addr v4, v5

    .line 154
    mul-float/2addr v4, p0

    .line 155
    add-float/2addr v5, v4

    .line 156
    invoke-static {v5}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 157
    .line 158
    .line 159
    move-result-object v4

    .line 160
    invoke-interface {v2, v4}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 161
    .line 162
    .line 163
    add-int/lit8 v3, v3, 0x1

    .line 164
    .line 165
    goto :goto_0

    .line 166
    :cond_3
    new-instance v3, Lqot;

    .line 167
    .line 168
    invoke-static {v2}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 169
    .line 170
    .line 171
    move-result-object p0

    .line 172
    invoke-direct {v3, v4, p0}, Lqot;-><init>(Lwyx;Lwyx;)V

    .line 173
    .line 174
    .line 175
    goto :goto_1

    .line 176
    :cond_4
    const/4 v3, 0x0

    .line 177
    :cond_5
    :goto_1
    return-object v3
.end method

.method private static c(I)F
    .locals 1

    .line 1
    int-to-float p0, p0

    .line 2
    const/high16 v0, 0x42c80000    # 100.0f

    .line 3
    .line 4
    div-float/2addr p0, v0

    .line 5
    return p0
.end method
