.class final Lbhx;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Comparable;


# instance fields
.field public a:F

.field b:I

.field c:I

.field final d:Ljava/util/LinkedHashMap;

.field public e:F

.field public f:F

.field public g:F

.field public h:F

.field public i:F

.field public j:F

.field public k:F

.field public l:F

.field public m:F

.field public n:F

.field public o:F

.field public p:F

.field public q:F

.field private r:F


# direct methods
.method public constructor <init>()V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput v0, p0, Lbhx;->a:F

    .line 6
    .line 7
    const/4 v1, 0x0

    .line 8
    iput v1, p0, Lbhx;->b:I

    .line 9
    .line 10
    new-instance v1, Ljava/util/LinkedHashMap;

    .line 11
    .line 12
    invoke-direct {v1}, Ljava/util/LinkedHashMap;-><init>()V

    .line 13
    .line 14
    .line 15
    iput-object v1, p0, Lbhx;->d:Ljava/util/LinkedHashMap;

    .line 16
    .line 17
    const/high16 v1, 0x3f800000    # 1.0f

    .line 18
    .line 19
    iput v1, p0, Lbhx;->e:F

    .line 20
    .line 21
    iput v0, p0, Lbhx;->f:F

    .line 22
    .line 23
    iput v0, p0, Lbhx;->g:F

    .line 24
    .line 25
    iput v0, p0, Lbhx;->h:F

    .line 26
    .line 27
    iput v1, p0, Lbhx;->i:F

    .line 28
    .line 29
    iput v1, p0, Lbhx;->j:F

    .line 30
    .line 31
    const/high16 v1, 0x7fc00000    # Float.NaN

    .line 32
    .line 33
    iput v1, p0, Lbhx;->k:F

    .line 34
    .line 35
    iput v1, p0, Lbhx;->l:F

    .line 36
    .line 37
    iput v0, p0, Lbhx;->m:F

    .line 38
    .line 39
    iput v0, p0, Lbhx;->n:F

    .line 40
    .line 41
    iput v0, p0, Lbhx;->o:F

    .line 42
    .line 43
    iput v1, p0, Lbhx;->p:F

    .line 44
    .line 45
    iput v1, p0, Lbhx;->q:F

    .line 46
    .line 47
    return-void
.end method


# virtual methods
.method public final a(Ljava/util/HashMap;I)V
    .locals 7

    .line 1
    invoke-virtual {p1}, Ljava/util/HashMap;->keySet()Ljava/util/Set;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-interface {v0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 10
    .line 11
    .line 12
    move-result v1

    .line 13
    if-eqz v1, :cond_12

    .line 14
    .line 15
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 16
    .line 17
    .line 18
    move-result-object v1

    .line 19
    check-cast v1, Ljava/lang/String;

    .line 20
    .line 21
    invoke-virtual {p1, v1}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 22
    .line 23
    .line 24
    move-result-object v2

    .line 25
    check-cast v2, Lbel;

    .line 26
    .line 27
    if-eqz v2, :cond_11

    .line 28
    .line 29
    invoke-virtual {v1}, Ljava/lang/String;->hashCode()I

    .line 30
    .line 31
    .line 32
    move-result v3

    .line 33
    const/high16 v4, 0x3f800000    # 1.0f

    .line 34
    .line 35
    const/4 v5, 0x0

    .line 36
    sparse-switch v3, :sswitch_data_0

    .line 37
    .line 38
    .line 39
    goto/16 :goto_1

    .line 40
    .line 41
    :sswitch_0
    const-string v3, "alpha"

    .line 42
    .line 43
    invoke-virtual {v1, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 44
    .line 45
    .line 46
    move-result v3

    .line 47
    if-eqz v3, :cond_e

    .line 48
    .line 49
    iget v1, p0, Lbhx;->e:F

    .line 50
    .line 51
    invoke-static {v1}, Ljava/lang/Float;->isNaN(F)Z

    .line 52
    .line 53
    .line 54
    move-result v1

    .line 55
    if-nez v1, :cond_0

    .line 56
    .line 57
    iget v4, p0, Lbhx;->e:F

    .line 58
    .line 59
    :cond_0
    invoke-virtual {v2, p2, v4}, Lbel;->b(IF)V

    .line 60
    .line 61
    .line 62
    goto/16 :goto_2

    .line 63
    .line 64
    :sswitch_1
    const-string v3, "transitionPathRotate"

    .line 65
    .line 66
    invoke-virtual {v1, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 67
    .line 68
    .line 69
    move-result v3

    .line 70
    if-eqz v3, :cond_e

    .line 71
    .line 72
    iget v1, p0, Lbhx;->p:F

    .line 73
    .line 74
    invoke-static {v1}, Ljava/lang/Float;->isNaN(F)Z

    .line 75
    .line 76
    .line 77
    move-result v1

    .line 78
    if-nez v1, :cond_1

    .line 79
    .line 80
    iget v5, p0, Lbhx;->p:F

    .line 81
    .line 82
    :cond_1
    invoke-virtual {v2, p2, v5}, Lbel;->b(IF)V

    .line 83
    .line 84
    .line 85
    goto/16 :goto_2

    .line 86
    .line 87
    :sswitch_2
    const-string v3, "elevation"

    .line 88
    .line 89
    invoke-virtual {v1, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 90
    .line 91
    .line 92
    move-result v3

    .line 93
    if-eqz v3, :cond_e

    .line 94
    .line 95
    iget v1, p0, Lbhx;->f:F

    .line 96
    .line 97
    invoke-static {v1}, Ljava/lang/Float;->isNaN(F)Z

    .line 98
    .line 99
    .line 100
    move-result v1

    .line 101
    if-nez v1, :cond_2

    .line 102
    .line 103
    iget v5, p0, Lbhx;->f:F

    .line 104
    .line 105
    :cond_2
    invoke-virtual {v2, p2, v5}, Lbel;->b(IF)V

    .line 106
    .line 107
    .line 108
    goto/16 :goto_2

    .line 109
    .line 110
    :sswitch_3
    const-string v3, "rotation"

    .line 111
    .line 112
    invoke-virtual {v1, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 113
    .line 114
    .line 115
    move-result v3

    .line 116
    if-eqz v3, :cond_e

    .line 117
    .line 118
    iget v1, p0, Lbhx;->g:F

    .line 119
    .line 120
    invoke-static {v1}, Ljava/lang/Float;->isNaN(F)Z

    .line 121
    .line 122
    .line 123
    move-result v1

    .line 124
    if-nez v1, :cond_3

    .line 125
    .line 126
    iget v5, p0, Lbhx;->g:F

    .line 127
    .line 128
    :cond_3
    invoke-virtual {v2, p2, v5}, Lbel;->b(IF)V

    .line 129
    .line 130
    .line 131
    goto/16 :goto_2

    .line 132
    .line 133
    :sswitch_4
    const-string v3, "transformPivotY"

    .line 134
    .line 135
    invoke-virtual {v1, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 136
    .line 137
    .line 138
    move-result v3

    .line 139
    if-eqz v3, :cond_e

    .line 140
    .line 141
    iget v1, p0, Lbhx;->l:F

    .line 142
    .line 143
    invoke-static {v1}, Ljava/lang/Float;->isNaN(F)Z

    .line 144
    .line 145
    .line 146
    move-result v1

    .line 147
    if-nez v1, :cond_4

    .line 148
    .line 149
    iget v5, p0, Lbhx;->l:F

    .line 150
    .line 151
    :cond_4
    invoke-virtual {v2, p2, v5}, Lbel;->b(IF)V

    .line 152
    .line 153
    .line 154
    goto/16 :goto_2

    .line 155
    .line 156
    :sswitch_5
    const-string v3, "transformPivotX"

    .line 157
    .line 158
    invoke-virtual {v1, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 159
    .line 160
    .line 161
    move-result v3

    .line 162
    if-eqz v3, :cond_e

    .line 163
    .line 164
    iget v1, p0, Lbhx;->k:F

    .line 165
    .line 166
    invoke-static {v1}, Ljava/lang/Float;->isNaN(F)Z

    .line 167
    .line 168
    .line 169
    move-result v1

    .line 170
    if-nez v1, :cond_5

    .line 171
    .line 172
    iget v5, p0, Lbhx;->k:F

    .line 173
    .line 174
    :cond_5
    invoke-virtual {v2, p2, v5}, Lbel;->b(IF)V

    .line 175
    .line 176
    .line 177
    goto/16 :goto_2

    .line 178
    .line 179
    :sswitch_6
    const-string v3, "scaleY"

    .line 180
    .line 181
    invoke-virtual {v1, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 182
    .line 183
    .line 184
    move-result v3

    .line 185
    if-eqz v3, :cond_e

    .line 186
    .line 187
    iget v1, p0, Lbhx;->j:F

    .line 188
    .line 189
    invoke-static {v1}, Ljava/lang/Float;->isNaN(F)Z

    .line 190
    .line 191
    .line 192
    move-result v1

    .line 193
    if-nez v1, :cond_6

    .line 194
    .line 195
    iget v4, p0, Lbhx;->j:F

    .line 196
    .line 197
    :cond_6
    invoke-virtual {v2, p2, v4}, Lbel;->b(IF)V

    .line 198
    .line 199
    .line 200
    goto/16 :goto_2

    .line 201
    .line 202
    :sswitch_7
    const-string v3, "scaleX"

    .line 203
    .line 204
    invoke-virtual {v1, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 205
    .line 206
    .line 207
    move-result v3

    .line 208
    if-eqz v3, :cond_e

    .line 209
    .line 210
    iget v1, p0, Lbhx;->i:F

    .line 211
    .line 212
    invoke-static {v1}, Ljava/lang/Float;->isNaN(F)Z

    .line 213
    .line 214
    .line 215
    move-result v1

    .line 216
    if-nez v1, :cond_7

    .line 217
    .line 218
    iget v4, p0, Lbhx;->i:F

    .line 219
    .line 220
    :cond_7
    invoke-virtual {v2, p2, v4}, Lbel;->b(IF)V

    .line 221
    .line 222
    .line 223
    goto/16 :goto_2

    .line 224
    .line 225
    :sswitch_8
    const-string v3, "progress"

    .line 226
    .line 227
    invoke-virtual {v1, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 228
    .line 229
    .line 230
    move-result v3

    .line 231
    if-eqz v3, :cond_e

    .line 232
    .line 233
    iget v1, p0, Lbhx;->q:F

    .line 234
    .line 235
    invoke-static {v1}, Ljava/lang/Float;->isNaN(F)Z

    .line 236
    .line 237
    .line 238
    move-result v1

    .line 239
    if-nez v1, :cond_8

    .line 240
    .line 241
    iget v5, p0, Lbhx;->q:F

    .line 242
    .line 243
    :cond_8
    invoke-virtual {v2, p2, v5}, Lbel;->b(IF)V

    .line 244
    .line 245
    .line 246
    goto/16 :goto_2

    .line 247
    .line 248
    :sswitch_9
    const-string v3, "translationZ"

    .line 249
    .line 250
    invoke-virtual {v1, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 251
    .line 252
    .line 253
    move-result v3

    .line 254
    if-eqz v3, :cond_e

    .line 255
    .line 256
    iget v1, p0, Lbhx;->o:F

    .line 257
    .line 258
    invoke-static {v1}, Ljava/lang/Float;->isNaN(F)Z

    .line 259
    .line 260
    .line 261
    move-result v1

    .line 262
    if-nez v1, :cond_9

    .line 263
    .line 264
    iget v5, p0, Lbhx;->o:F

    .line 265
    .line 266
    :cond_9
    invoke-virtual {v2, p2, v5}, Lbel;->b(IF)V

    .line 267
    .line 268
    .line 269
    goto/16 :goto_2

    .line 270
    .line 271
    :sswitch_a
    const-string v3, "translationY"

    .line 272
    .line 273
    invoke-virtual {v1, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 274
    .line 275
    .line 276
    move-result v3

    .line 277
    if-eqz v3, :cond_e

    .line 278
    .line 279
    iget v1, p0, Lbhx;->n:F

    .line 280
    .line 281
    invoke-static {v1}, Ljava/lang/Float;->isNaN(F)Z

    .line 282
    .line 283
    .line 284
    move-result v1

    .line 285
    if-nez v1, :cond_a

    .line 286
    .line 287
    iget v5, p0, Lbhx;->n:F

    .line 288
    .line 289
    :cond_a
    invoke-virtual {v2, p2, v5}, Lbel;->b(IF)V

    .line 290
    .line 291
    .line 292
    goto/16 :goto_2

    .line 293
    .line 294
    :sswitch_b
    const-string v3, "translationX"

    .line 295
    .line 296
    invoke-virtual {v1, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 297
    .line 298
    .line 299
    move-result v3

    .line 300
    if-eqz v3, :cond_e

    .line 301
    .line 302
    iget v1, p0, Lbhx;->m:F

    .line 303
    .line 304
    invoke-static {v1}, Ljava/lang/Float;->isNaN(F)Z

    .line 305
    .line 306
    .line 307
    move-result v1

    .line 308
    if-nez v1, :cond_b

    .line 309
    .line 310
    iget v5, p0, Lbhx;->m:F

    .line 311
    .line 312
    :cond_b
    invoke-virtual {v2, p2, v5}, Lbel;->b(IF)V

    .line 313
    .line 314
    .line 315
    goto/16 :goto_2

    .line 316
    .line 317
    :sswitch_c
    const-string v3, "rotationY"

    .line 318
    .line 319
    invoke-virtual {v1, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 320
    .line 321
    .line 322
    move-result v3

    .line 323
    if-eqz v3, :cond_e

    .line 324
    .line 325
    iget v1, p0, Lbhx;->a:F

    .line 326
    .line 327
    invoke-static {v1}, Ljava/lang/Float;->isNaN(F)Z

    .line 328
    .line 329
    .line 330
    move-result v1

    .line 331
    if-nez v1, :cond_c

    .line 332
    .line 333
    iget v5, p0, Lbhx;->a:F

    .line 334
    .line 335
    :cond_c
    invoke-virtual {v2, p2, v5}, Lbel;->b(IF)V

    .line 336
    .line 337
    .line 338
    goto/16 :goto_2

    .line 339
    .line 340
    :sswitch_d
    const-string v3, "rotationX"

    .line 341
    .line 342
    invoke-virtual {v1, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 343
    .line 344
    .line 345
    move-result v3

    .line 346
    if-eqz v3, :cond_e

    .line 347
    .line 348
    iget v1, p0, Lbhx;->h:F

    .line 349
    .line 350
    invoke-static {v1}, Ljava/lang/Float;->isNaN(F)Z

    .line 351
    .line 352
    .line 353
    move-result v1

    .line 354
    if-nez v1, :cond_d

    .line 355
    .line 356
    iget v5, p0, Lbhx;->h:F

    .line 357
    .line 358
    :cond_d
    invoke-virtual {v2, p2, v5}, Lbel;->b(IF)V

    .line 359
    .line 360
    .line 361
    goto :goto_2

    .line 362
    :cond_e
    :goto_1
    const-string v3, "CUSTOM"

    .line 363
    .line 364
    invoke-virtual {v1, v3}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 365
    .line 366
    .line 367
    move-result v3

    .line 368
    const-string v4, "MotionPaths"

    .line 369
    .line 370
    if-eqz v3, :cond_10

    .line 371
    .line 372
    const-string v3, ","

    .line 373
    .line 374
    invoke-virtual {v1, v3}, Ljava/lang/String;->split(Ljava/lang/String;)[Ljava/lang/String;

    .line 375
    .line 376
    .line 377
    move-result-object v3

    .line 378
    const/4 v5, 0x1

    .line 379
    aget-object v3, v3, v5

    .line 380
    .line 381
    iget-object v5, p0, Lbhx;->d:Ljava/util/LinkedHashMap;

    .line 382
    .line 383
    invoke-virtual {v5, v3}, Ljava/util/LinkedHashMap;->containsKey(Ljava/lang/Object;)Z

    .line 384
    .line 385
    .line 386
    move-result v6

    .line 387
    if-eqz v6, :cond_11

    .line 388
    .line 389
    invoke-virtual {v5, v3}, Ljava/util/LinkedHashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 390
    .line 391
    .line 392
    move-result-object v3

    .line 393
    check-cast v3, Lbiq;

    .line 394
    .line 395
    instance-of v5, v2, Lbgh;

    .line 396
    .line 397
    if-eqz v5, :cond_f

    .line 398
    .line 399
    check-cast v2, Lbgh;

    .line 400
    .line 401
    invoke-virtual {v2, p2, v3}, Lbgh;->e(ILbiq;)V

    .line 402
    .line 403
    .line 404
    goto :goto_2

    .line 405
    :cond_f
    new-instance v5, Ljava/lang/StringBuilder;

    .line 406
    .line 407
    invoke-direct {v5}, Ljava/lang/StringBuilder;-><init>()V

    .line 408
    .line 409
    .line 410
    invoke-virtual {v5, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 411
    .line 412
    .line 413
    const-string v1, " ViewSpline not a CustomSet frame = "

    .line 414
    .line 415
    invoke-virtual {v5, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 416
    .line 417
    .line 418
    invoke-virtual {v5, p2}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 419
    .line 420
    .line 421
    const-string v1, ", value"

    .line 422
    .line 423
    invoke-virtual {v5, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 424
    .line 425
    .line 426
    invoke-virtual {v3}, Lbiq;->a()F

    .line 427
    .line 428
    .line 429
    move-result v1

    .line 430
    invoke-virtual {v5, v1}, Ljava/lang/StringBuilder;->append(F)Ljava/lang/StringBuilder;

    .line 431
    .line 432
    .line 433
    invoke-virtual {v5, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 434
    .line 435
    .line 436
    invoke-virtual {v5}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 437
    .line 438
    .line 439
    move-result-object v1

    .line 440
    invoke-static {v4, v1}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 441
    .line 442
    .line 443
    goto :goto_2

    .line 444
    :cond_10
    invoke-static {v1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 445
    .line 446
    .line 447
    move-result-object v1

    .line 448
    const-string v2, "UNKNOWN spline "

    .line 449
    .line 450
    invoke-virtual {v2, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 451
    .line 452
    .line 453
    move-result-object v1

    .line 454
    invoke-static {v4, v1}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 455
    .line 456
    .line 457
    :cond_11
    :goto_2
    goto/16 :goto_0

    .line 458
    .line 459
    :cond_12
    return-void

    .line 460
    nop

    .line 461
    :sswitch_data_0
    .sparse-switch
        -0x4a771f66 -> :sswitch_d
        -0x4a771f65 -> :sswitch_c
        -0x490b9c39 -> :sswitch_b
        -0x490b9c38 -> :sswitch_a
        -0x490b9c37 -> :sswitch_9
        -0x3bab3dd3 -> :sswitch_8
        -0x3621dfb2 -> :sswitch_7
        -0x3621dfb1 -> :sswitch_6
        -0x2d5a2d1e -> :sswitch_5
        -0x2d5a2d1d -> :sswitch_4
        -0x266f082 -> :sswitch_3
        -0x42d1a3 -> :sswitch_2
        0x2382115 -> :sswitch_1
        0x589b15e -> :sswitch_0
    .end sparse-switch
.end method

.method public final b(Landroid/view/View;)V
    .locals 1

    .line 1
    invoke-virtual {p1}, Landroid/view/View;->getX()F

    .line 2
    .line 3
    .line 4
    invoke-virtual {p1}, Landroid/view/View;->getY()F

    .line 5
    .line 6
    .line 7
    invoke-virtual {p1}, Landroid/view/View;->getWidth()I

    .line 8
    .line 9
    .line 10
    invoke-virtual {p1}, Landroid/view/View;->getHeight()I

    .line 11
    .line 12
    .line 13
    invoke-virtual {p1}, Landroid/view/View;->getVisibility()I

    .line 14
    .line 15
    .line 16
    move-result v0

    .line 17
    iput v0, p0, Lbhx;->c:I

    .line 18
    .line 19
    invoke-virtual {p1}, Landroid/view/View;->getVisibility()I

    .line 20
    .line 21
    .line 22
    move-result v0

    .line 23
    if-eqz v0, :cond_0

    .line 24
    .line 25
    const/4 v0, 0x0

    .line 26
    goto :goto_0

    .line 27
    :cond_0
    invoke-virtual {p1}, Landroid/view/View;->getAlpha()F

    .line 28
    .line 29
    .line 30
    move-result v0

    .line 31
    :goto_0
    iput v0, p0, Lbhx;->e:F

    .line 32
    .line 33
    invoke-virtual {p1}, Landroid/view/View;->getElevation()F

    .line 34
    .line 35
    .line 36
    move-result v0

    .line 37
    iput v0, p0, Lbhx;->f:F

    .line 38
    .line 39
    invoke-virtual {p1}, Landroid/view/View;->getRotation()F

    .line 40
    .line 41
    .line 42
    move-result v0

    .line 43
    iput v0, p0, Lbhx;->g:F

    .line 44
    .line 45
    invoke-virtual {p1}, Landroid/view/View;->getRotationX()F

    .line 46
    .line 47
    .line 48
    move-result v0

    .line 49
    iput v0, p0, Lbhx;->h:F

    .line 50
    .line 51
    invoke-virtual {p1}, Landroid/view/View;->getRotationY()F

    .line 52
    .line 53
    .line 54
    move-result v0

    .line 55
    iput v0, p0, Lbhx;->a:F

    .line 56
    .line 57
    invoke-virtual {p1}, Landroid/view/View;->getScaleX()F

    .line 58
    .line 59
    .line 60
    move-result v0

    .line 61
    iput v0, p0, Lbhx;->i:F

    .line 62
    .line 63
    invoke-virtual {p1}, Landroid/view/View;->getScaleY()F

    .line 64
    .line 65
    .line 66
    move-result v0

    .line 67
    iput v0, p0, Lbhx;->j:F

    .line 68
    .line 69
    invoke-virtual {p1}, Landroid/view/View;->getPivotX()F

    .line 70
    .line 71
    .line 72
    move-result v0

    .line 73
    iput v0, p0, Lbhx;->k:F

    .line 74
    .line 75
    invoke-virtual {p1}, Landroid/view/View;->getPivotY()F

    .line 76
    .line 77
    .line 78
    move-result v0

    .line 79
    iput v0, p0, Lbhx;->l:F

    .line 80
    .line 81
    invoke-virtual {p1}, Landroid/view/View;->getTranslationX()F

    .line 82
    .line 83
    .line 84
    move-result v0

    .line 85
    iput v0, p0, Lbhx;->m:F

    .line 86
    .line 87
    invoke-virtual {p1}, Landroid/view/View;->getTranslationY()F

    .line 88
    .line 89
    .line 90
    move-result v0

    .line 91
    iput v0, p0, Lbhx;->n:F

    .line 92
    .line 93
    invoke-virtual {p1}, Landroid/view/View;->getTranslationZ()F

    .line 94
    .line 95
    .line 96
    move-result p1

    .line 97
    iput p1, p0, Lbhx;->o:F

    .line 98
    .line 99
    return-void
.end method

.method public final c(Landroid/graphics/Rect;Lbjd;II)V
    .locals 2

    .line 1
    iget v0, p1, Landroid/graphics/Rect;->left:I

    .line 2
    .line 3
    iget v0, p1, Landroid/graphics/Rect;->top:I

    .line 4
    .line 5
    invoke-virtual {p1}, Landroid/graphics/Rect;->width()I

    .line 6
    .line 7
    .line 8
    invoke-virtual {p1}, Landroid/graphics/Rect;->height()I

    .line 9
    .line 10
    .line 11
    invoke-virtual {p2, p4}, Lbjd;->d(I)Lbiy;

    .line 12
    .line 13
    .line 14
    move-result-object p1

    .line 15
    iget-object p2, p1, Lbiy;->c:Lbjb;

    .line 16
    .line 17
    iget p4, p2, Lbjb;->c:I

    .line 18
    .line 19
    iput p4, p0, Lbhx;->b:I

    .line 20
    .line 21
    iget v0, p2, Lbjb;->b:I

    .line 22
    .line 23
    iput v0, p0, Lbhx;->c:I

    .line 24
    .line 25
    if-eqz v0, :cond_0

    .line 26
    .line 27
    if-nez p4, :cond_0

    .line 28
    .line 29
    const/4 p4, 0x0

    .line 30
    goto :goto_0

    .line 31
    :cond_0
    iget p4, p2, Lbjb;->d:F

    .line 32
    .line 33
    :goto_0
    iput p4, p0, Lbhx;->e:F

    .line 34
    .line 35
    iget-object p4, p1, Lbiy;->f:Lbjc;

    .line 36
    .line 37
    iget v0, p4, Lbjc;->o:F

    .line 38
    .line 39
    iput v0, p0, Lbhx;->f:F

    .line 40
    .line 41
    iget v0, p4, Lbjc;->c:F

    .line 42
    .line 43
    iput v0, p0, Lbhx;->g:F

    .line 44
    .line 45
    iget v0, p4, Lbjc;->d:F

    .line 46
    .line 47
    iput v0, p0, Lbhx;->h:F

    .line 48
    .line 49
    iget v0, p4, Lbjc;->e:F

    .line 50
    .line 51
    iput v0, p0, Lbhx;->a:F

    .line 52
    .line 53
    iget v0, p4, Lbjc;->f:F

    .line 54
    .line 55
    iput v0, p0, Lbhx;->i:F

    .line 56
    .line 57
    iget v0, p4, Lbjc;->g:F

    .line 58
    .line 59
    iput v0, p0, Lbhx;->j:F

    .line 60
    .line 61
    iget v0, p4, Lbjc;->h:F

    .line 62
    .line 63
    iput v0, p0, Lbhx;->k:F

    .line 64
    .line 65
    iget v0, p4, Lbjc;->i:F

    .line 66
    .line 67
    iput v0, p0, Lbhx;->l:F

    .line 68
    .line 69
    iget v0, p4, Lbjc;->k:F

    .line 70
    .line 71
    iput v0, p0, Lbhx;->m:F

    .line 72
    .line 73
    iget v0, p4, Lbjc;->l:F

    .line 74
    .line 75
    iput v0, p0, Lbhx;->n:F

    .line 76
    .line 77
    iget p4, p4, Lbjc;->m:F

    .line 78
    .line 79
    iput p4, p0, Lbhx;->o:F

    .line 80
    .line 81
    iget-object p4, p1, Lbiy;->d:Lbja;

    .line 82
    .line 83
    iget-object v0, p4, Lbja;->e:Ljava/lang/String;

    .line 84
    .line 85
    invoke-static {v0}, Lbed;->c(Ljava/lang/String;)Lbed;

    .line 86
    .line 87
    .line 88
    iget p4, p4, Lbja;->j:F

    .line 89
    .line 90
    iput p4, p0, Lbhx;->p:F

    .line 91
    .line 92
    iget p2, p2, Lbjb;->e:F

    .line 93
    .line 94
    iput p2, p0, Lbhx;->q:F

    .line 95
    .line 96
    iget-object p2, p1, Lbiy;->g:Ljava/util/HashMap;

    .line 97
    .line 98
    invoke-virtual {p2}, Ljava/util/HashMap;->keySet()Ljava/util/Set;

    .line 99
    .line 100
    .line 101
    move-result-object p2

    .line 102
    invoke-interface {p2}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 103
    .line 104
    .line 105
    move-result-object p2

    .line 106
    :goto_1
    invoke-interface {p2}, Ljava/util/Iterator;->hasNext()Z

    .line 107
    .line 108
    .line 109
    move-result p4

    .line 110
    if-eqz p4, :cond_2

    .line 111
    .line 112
    invoke-interface {p2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 113
    .line 114
    .line 115
    move-result-object p4

    .line 116
    check-cast p4, Ljava/lang/String;

    .line 117
    .line 118
    iget-object v0, p1, Lbiy;->g:Ljava/util/HashMap;

    .line 119
    .line 120
    invoke-virtual {v0, p4}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 121
    .line 122
    .line 123
    move-result-object v0

    .line 124
    check-cast v0, Lbiq;

    .line 125
    .line 126
    invoke-virtual {v0}, Lbiq;->g()Z

    .line 127
    .line 128
    .line 129
    move-result v1

    .line 130
    if-eqz v1, :cond_1

    .line 131
    .line 132
    iget-object v1, p0, Lbhx;->d:Ljava/util/LinkedHashMap;

    .line 133
    .line 134
    invoke-virtual {v1, p4, v0}, Ljava/util/LinkedHashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 135
    .line 136
    .line 137
    :cond_1
    goto :goto_1

    .line 138
    :cond_2
    const/4 p1, 0x1

    .line 139
    if-eq p3, p1, :cond_4

    .line 140
    .line 141
    const/4 p1, 0x2

    .line 142
    if-eq p3, p1, :cond_3

    .line 143
    .line 144
    const/4 p1, 0x3

    .line 145
    if-eq p3, p1, :cond_4

    .line 146
    .line 147
    const/4 p1, 0x4

    .line 148
    if-ne p3, p1, :cond_5

    .line 149
    .line 150
    :cond_3
    iget p1, p0, Lbhx;->g:F

    .line 151
    .line 152
    const/high16 p2, 0x42b40000    # 90.0f

    .line 153
    .line 154
    add-float/2addr p1, p2

    .line 155
    iput p1, p0, Lbhx;->g:F

    .line 156
    .line 157
    const/high16 p2, 0x43340000    # 180.0f

    .line 158
    .line 159
    cmpl-float p2, p1, p2

    .line 160
    .line 161
    if-lez p2, :cond_5

    .line 162
    .line 163
    const/high16 p2, -0x3c4c0000    # -360.0f

    .line 164
    .line 165
    goto :goto_2

    .line 166
    :cond_4
    iget p1, p0, Lbhx;->g:F

    .line 167
    .line 168
    const/high16 p2, -0x3d4c0000    # -90.0f

    .line 169
    .line 170
    :goto_2
    add-float/2addr p1, p2

    .line 171
    iput p1, p0, Lbhx;->g:F

    .line 172
    .line 173
    :cond_5
    return-void
.end method

.method public final bridge synthetic compareTo(Ljava/lang/Object;)I
    .locals 0

    .line 1
    check-cast p1, Lbhx;

    .line 2
    .line 3
    iget p0, p1, Lbhx;->r:F

    .line 4
    .line 5
    const/4 p0, 0x0

    .line 6
    return p0
.end method
