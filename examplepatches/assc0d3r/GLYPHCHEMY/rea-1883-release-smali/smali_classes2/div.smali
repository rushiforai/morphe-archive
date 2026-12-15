.class public final Ldiv;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static final a:Lgna;

.field private static final b:Lgna;


# direct methods
.method static constructor <clinit>()V
    .locals 10

    .line 1
    const-string v8, "sk"

    .line 2
    .line 3
    const-string v9, "sa"

    .line 4
    .line 5
    const-string v0, "a"

    .line 6
    .line 7
    const-string v1, "p"

    .line 8
    .line 9
    const-string v2, "s"

    .line 10
    .line 11
    const-string v3, "rz"

    .line 12
    .line 13
    const-string v4, "r"

    .line 14
    .line 15
    const-string v5, "o"

    .line 16
    .line 17
    const-string v6, "so"

    .line 18
    .line 19
    const-string v7, "eo"

    .line 20
    .line 21
    filled-new-array/range {v0 .. v9}, [Ljava/lang/String;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    invoke-static {v0}, Lgna;->K([Ljava/lang/String;)Lgna;

    .line 26
    .line 27
    .line 28
    move-result-object v0

    .line 29
    sput-object v0, Ldiv;->a:Lgna;

    .line 30
    .line 31
    const-string v0, "k"

    .line 32
    .line 33
    filled-new-array {v0}, [Ljava/lang/String;

    .line 34
    .line 35
    .line 36
    move-result-object v0

    .line 37
    invoke-static {v0}, Lgna;->K([Ljava/lang/String;)Lgna;

    .line 38
    .line 39
    .line 40
    move-result-object v0

    .line 41
    sput-object v0, Ldiv;->b:Lgna;

    .line 42
    .line 43
    return-void
.end method

.method public static a(Ldka;Ldec;)Ldhk;
    .locals 24

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v2, p1

    .line 4
    .line 5
    invoke-virtual {v0}, Ldka;->p()I

    .line 6
    .line 7
    .line 8
    move-result v8

    .line 9
    const/4 v10, 0x3

    .line 10
    if-ne v8, v10, :cond_0

    .line 11
    .line 12
    invoke-virtual {v0}, Ldka;->h()V

    .line 13
    .line 14
    .line 15
    :cond_0
    const/4 v1, 0x0

    .line 16
    const/4 v11, 0x0

    .line 17
    const/4 v12, 0x0

    .line 18
    const/4 v13, 0x0

    .line 19
    const/4 v14, 0x0

    .line 20
    const/4 v15, 0x0

    .line 21
    const/16 v19, 0x0

    .line 22
    .line 23
    const/16 v20, 0x0

    .line 24
    .line 25
    const/16 v21, 0x0

    .line 26
    .line 27
    :goto_0
    invoke-virtual {v0}, Ldka;->n()Z

    .line 28
    .line 29
    .line 30
    move-result v3

    .line 31
    const/high16 v4, 0x3f800000    # 1.0f

    .line 32
    .line 33
    const/4 v5, 0x0

    .line 34
    const/4 v6, 0x0

    .line 35
    if-eqz v3, :cond_5

    .line 36
    .line 37
    sget-object v3, Ldiv;->a:Lgna;

    .line 38
    .line 39
    invoke-virtual {v0, v3}, Ldka;->q(Lgna;)I

    .line 40
    .line 41
    .line 42
    move-result v3

    .line 43
    packed-switch v3, :pswitch_data_0

    .line 44
    .line 45
    .line 46
    invoke-virtual {v0}, Ldka;->l()V

    .line 47
    .line 48
    .line 49
    invoke-virtual {v0}, Ldka;->m()V

    .line 50
    .line 51
    .line 52
    goto/16 :goto_4

    .line 53
    .line 54
    :pswitch_0
    invoke-static {v0, v2, v6}, Lfhf;->ao(Ldka;Ldec;Z)Ldhb;

    .line 55
    .line 56
    .line 57
    move-result-object v15

    .line 58
    goto/16 :goto_4

    .line 59
    .line 60
    :pswitch_1
    invoke-static {v0, v2, v6}, Lfhf;->ao(Ldka;Ldec;Z)Ldhb;

    .line 61
    .line 62
    .line 63
    move-result-object v14

    .line 64
    goto/16 :goto_4

    .line 65
    .line 66
    :pswitch_2
    invoke-static {v0, v2, v6}, Lfhf;->ao(Ldka;Ldec;Z)Ldhb;

    .line 67
    .line 68
    .line 69
    move-result-object v21

    .line 70
    goto/16 :goto_4

    .line 71
    .line 72
    :pswitch_3
    invoke-static {v0, v2, v6}, Lfhf;->ao(Ldka;Ldec;Z)Ldhb;

    .line 73
    .line 74
    .line 75
    move-result-object v20

    .line 76
    goto/16 :goto_4

    .line 77
    .line 78
    :pswitch_4
    new-instance v3, Ldhd;

    .line 79
    .line 80
    sget-object v5, Ldjb;->c:Ldjb;

    .line 81
    .line 82
    invoke-static {v0, v2, v4, v5, v6}, Ldjj;->a(Ldka;Ldec;FLdjx;Z)Ljava/util/List;

    .line 83
    .line 84
    .line 85
    move-result-object v4

    .line 86
    invoke-direct {v3, v4}, Ldhm;-><init>(Ljava/util/List;)V

    .line 87
    .line 88
    .line 89
    move-object/from16 v19, v3

    .line 90
    .line 91
    goto/16 :goto_4

    .line 92
    .line 93
    :pswitch_5
    const-string v1, "Lottie doesn\'t support 3D layers."

    .line 94
    .line 95
    invoke-virtual {v2, v1}, Ldec;->e(Ljava/lang/String;)V

    .line 96
    .line 97
    .line 98
    :pswitch_6
    invoke-static {v0, v2, v6}, Lfhf;->ao(Ldka;Ldec;Z)Ldhb;

    .line 99
    .line 100
    .line 101
    move-result-object v1

    .line 102
    iget-object v3, v1, Ldhm;->a:Ljava/util/List;

    .line 103
    .line 104
    invoke-interface {v3}, Ljava/util/List;->isEmpty()Z

    .line 105
    .line 106
    .line 107
    move-result v4

    .line 108
    if-eqz v4, :cond_1

    .line 109
    .line 110
    move-object v4, v1

    .line 111
    new-instance v1, Ldko;

    .line 112
    .line 113
    move-object v6, v3

    .line 114
    invoke-static {v5}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 115
    .line 116
    .line 117
    move-result-object v3

    .line 118
    iget v5, v2, Ldec;->k:F

    .line 119
    .line 120
    invoke-static {v5}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 121
    .line 122
    .line 123
    move-result-object v7

    .line 124
    const/4 v5, 0x0

    .line 125
    move-object/from16 v16, v6

    .line 126
    .line 127
    const/4 v6, 0x0

    .line 128
    move-object/from16 v17, v4

    .line 129
    .line 130
    move-object v4, v3

    .line 131
    move-object/from16 v9, v16

    .line 132
    .line 133
    invoke-direct/range {v1 .. v7}, Ldko;-><init>(Ldec;Ljava/lang/Object;Ljava/lang/Object;Landroid/view/animation/Interpolator;FLjava/lang/Float;)V

    .line 134
    .line 135
    .line 136
    invoke-interface {v9, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 137
    .line 138
    .line 139
    goto :goto_1

    .line 140
    :cond_1
    move-object/from16 v17, v1

    .line 141
    .line 142
    move-object v9, v3

    .line 143
    invoke-interface {v9, v6}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 144
    .line 145
    .line 146
    move-result-object v1

    .line 147
    check-cast v1, Ldko;

    .line 148
    .line 149
    iget-object v1, v1, Ldko;->b:Ljava/lang/Object;

    .line 150
    .line 151
    if-nez v1, :cond_2

    .line 152
    .line 153
    new-instance v1, Ldko;

    .line 154
    .line 155
    invoke-static {v5}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 156
    .line 157
    .line 158
    move-result-object v3

    .line 159
    iget v4, v2, Ldec;->k:F

    .line 160
    .line 161
    invoke-static {v4}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 162
    .line 163
    .line 164
    move-result-object v7

    .line 165
    const/4 v5, 0x0

    .line 166
    move v4, v6

    .line 167
    const/4 v6, 0x0

    .line 168
    move/from16 v18, v4

    .line 169
    .line 170
    move-object v4, v3

    .line 171
    move/from16 v10, v18

    .line 172
    .line 173
    invoke-direct/range {v1 .. v7}, Ldko;-><init>(Ldec;Ljava/lang/Object;Ljava/lang/Object;Landroid/view/animation/Interpolator;FLjava/lang/Float;)V

    .line 174
    .line 175
    .line 176
    invoke-interface {v9, v10, v1}, Ljava/util/List;->set(ILjava/lang/Object;)Ljava/lang/Object;

    .line 177
    .line 178
    .line 179
    :cond_2
    :goto_1
    move-object/from16 v1, v17

    .line 180
    .line 181
    goto :goto_4

    .line 182
    :pswitch_7
    move v10, v6

    .line 183
    new-instance v13, Ldhg;

    .line 184
    .line 185
    sget-object v3, Ldjb;->f:Ldjb;

    .line 186
    .line 187
    invoke-static {v0, v2, v4, v3, v10}, Ldjj;->a(Ldka;Ldec;FLdjx;Z)Ljava/util/List;

    .line 188
    .line 189
    .line 190
    move-result-object v3

    .line 191
    invoke-direct {v13, v3}, Ldhm;-><init>(Ljava/util/List;)V

    .line 192
    .line 193
    .line 194
    goto :goto_4

    .line 195
    :pswitch_8
    invoke-static/range {p0 .. p1}, Ldit;->b(Ldka;Ldec;)Ldhl;

    .line 196
    .line 197
    .line 198
    move-result-object v12

    .line 199
    goto :goto_4

    .line 200
    :pswitch_9
    invoke-virtual {v0}, Ldka;->h()V

    .line 201
    .line 202
    .line 203
    :goto_2
    invoke-virtual {v0}, Ldka;->n()Z

    .line 204
    .line 205
    .line 206
    move-result v3

    .line 207
    if-eqz v3, :cond_4

    .line 208
    .line 209
    sget-object v3, Ldiv;->b:Lgna;

    .line 210
    .line 211
    invoke-virtual {v0, v3}, Ldka;->q(Lgna;)I

    .line 212
    .line 213
    .line 214
    move-result v3

    .line 215
    if-eqz v3, :cond_3

    .line 216
    .line 217
    invoke-virtual {v0}, Ldka;->l()V

    .line 218
    .line 219
    .line 220
    invoke-virtual {v0}, Ldka;->m()V

    .line 221
    .line 222
    .line 223
    goto :goto_3

    .line 224
    :cond_3
    invoke-static/range {p0 .. p1}, Ldit;->a(Ldka;Ldec;)Ldhe;

    .line 225
    .line 226
    .line 227
    move-result-object v3

    .line 228
    move-object v11, v3

    .line 229
    :goto_3
    goto :goto_2

    .line 230
    :cond_4
    invoke-virtual {v0}, Ldka;->j()V

    .line 231
    .line 232
    .line 233
    :goto_4
    const/4 v10, 0x3

    .line 234
    goto/16 :goto_0

    .line 235
    .line 236
    :cond_5
    move v3, v10

    .line 237
    move v10, v6

    .line 238
    if-ne v8, v3, :cond_6

    .line 239
    .line 240
    invoke-virtual {v0}, Ldka;->j()V

    .line 241
    .line 242
    .line 243
    :cond_6
    if-eqz v11, :cond_7

    .line 244
    .line 245
    invoke-virtual {v11}, Ldhe;->c()Z

    .line 246
    .line 247
    .line 248
    move-result v0

    .line 249
    if-eqz v0, :cond_8

    .line 250
    .line 251
    iget-object v0, v11, Ldhe;->a:Ljava/util/List;

    .line 252
    .line 253
    invoke-interface {v0, v10}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 254
    .line 255
    .line 256
    move-result-object v0

    .line 257
    check-cast v0, Ldko;

    .line 258
    .line 259
    iget-object v0, v0, Ldko;->b:Ljava/lang/Object;

    .line 260
    .line 261
    check-cast v0, Landroid/graphics/PointF;

    .line 262
    .line 263
    invoke-virtual {v0, v5, v5}, Landroid/graphics/PointF;->equals(FF)Z

    .line 264
    .line 265
    .line 266
    move-result v0

    .line 267
    if-eqz v0, :cond_8

    .line 268
    .line 269
    :cond_7
    const/4 v11, 0x0

    .line 270
    :cond_8
    if-eqz v12, :cond_9

    .line 271
    .line 272
    instance-of v0, v12, Ldhi;

    .line 273
    .line 274
    if-nez v0, :cond_a

    .line 275
    .line 276
    invoke-interface {v12}, Ldhl;->c()Z

    .line 277
    .line 278
    .line 279
    move-result v0

    .line 280
    if-eqz v0, :cond_a

    .line 281
    .line 282
    invoke-interface {v12}, Ldhl;->b()Ljava/util/List;

    .line 283
    .line 284
    .line 285
    move-result-object v0

    .line 286
    invoke-interface {v0, v10}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 287
    .line 288
    .line 289
    move-result-object v0

    .line 290
    check-cast v0, Ldko;

    .line 291
    .line 292
    iget-object v0, v0, Ldko;->b:Ljava/lang/Object;

    .line 293
    .line 294
    check-cast v0, Landroid/graphics/PointF;

    .line 295
    .line 296
    invoke-virtual {v0, v5, v5}, Landroid/graphics/PointF;->equals(FF)Z

    .line 297
    .line 298
    .line 299
    move-result v0

    .line 300
    if-eqz v0, :cond_a

    .line 301
    .line 302
    :cond_9
    const/4 v12, 0x0

    .line 303
    :cond_a
    invoke-static {v1}, Ldiv;->b(Ldhb;)Z

    .line 304
    .line 305
    .line 306
    move-result v0

    .line 307
    const/4 v2, 0x1

    .line 308
    if-ne v2, v0, :cond_b

    .line 309
    .line 310
    const/16 v18, 0x0

    .line 311
    .line 312
    goto :goto_5

    .line 313
    :cond_b
    move-object/from16 v18, v1

    .line 314
    .line 315
    :goto_5
    if-eqz v13, :cond_d

    .line 316
    .line 317
    invoke-virtual {v13}, Ldhm;->c()Z

    .line 318
    .line 319
    .line 320
    move-result v0

    .line 321
    if-eqz v0, :cond_c

    .line 322
    .line 323
    iget-object v0, v13, Ldhm;->a:Ljava/util/List;

    .line 324
    .line 325
    invoke-interface {v0, v10}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 326
    .line 327
    .line 328
    move-result-object v0

    .line 329
    check-cast v0, Ldko;

    .line 330
    .line 331
    iget-object v0, v0, Ldko;->b:Ljava/lang/Object;

    .line 332
    .line 333
    check-cast v0, Ldkr;

    .line 334
    .line 335
    iget v1, v0, Ldkr;->a:F

    .line 336
    .line 337
    cmpl-float v1, v1, v4

    .line 338
    .line 339
    if-nez v1, :cond_c

    .line 340
    .line 341
    iget v0, v0, Ldkr;->b:F

    .line 342
    .line 343
    cmpl-float v0, v0, v4

    .line 344
    .line 345
    if-eqz v0, :cond_d

    .line 346
    .line 347
    :cond_c
    move-object/from16 v17, v13

    .line 348
    .line 349
    goto :goto_6

    .line 350
    :cond_d
    const/16 v17, 0x0

    .line 351
    .line 352
    :goto_6
    invoke-static {v14}, Ldiv;->b(Ldhb;)Z

    .line 353
    .line 354
    .line 355
    move-result v0

    .line 356
    if-ne v2, v0, :cond_e

    .line 357
    .line 358
    const/16 v22, 0x0

    .line 359
    .line 360
    goto :goto_7

    .line 361
    :cond_e
    move-object/from16 v22, v14

    .line 362
    .line 363
    :goto_7
    invoke-static {v15}, Ldiv;->b(Ldhb;)Z

    .line 364
    .line 365
    .line 366
    move-result v0

    .line 367
    if-ne v2, v0, :cond_f

    .line 368
    .line 369
    const/16 v23, 0x0

    .line 370
    .line 371
    goto :goto_8

    .line 372
    :cond_f
    move-object/from16 v23, v15

    .line 373
    .line 374
    :goto_8
    new-instance v14, Ldhk;

    .line 375
    .line 376
    move-object v15, v11

    .line 377
    move-object/from16 v16, v12

    .line 378
    .line 379
    invoke-direct/range {v14 .. v23}, Ldhk;-><init>(Ldhe;Ldhl;Ldhg;Ldhb;Ldhd;Ldhb;Ldhb;Ldhb;Ldhb;)V

    .line 380
    .line 381
    .line 382
    return-object v14

    .line 383
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_9
        :pswitch_8
        :pswitch_7
        :pswitch_5
        :pswitch_6
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method

.method private static synthetic b(Ldhb;)Z
    .locals 3

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eqz p0, :cond_1

    .line 3
    .line 4
    invoke-virtual {p0}, Ldhm;->c()Z

    .line 5
    .line 6
    .line 7
    move-result v1

    .line 8
    const/4 v2, 0x0

    .line 9
    if-eqz v1, :cond_0

    .line 10
    .line 11
    iget-object p0, p0, Ldhm;->a:Ljava/util/List;

    .line 12
    .line 13
    invoke-interface {p0, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    check-cast p0, Ldko;

    .line 18
    .line 19
    iget-object p0, p0, Ldko;->b:Ljava/lang/Object;

    .line 20
    .line 21
    check-cast p0, Ljava/lang/Float;

    .line 22
    .line 23
    invoke-virtual {p0}, Ljava/lang/Float;->floatValue()F

    .line 24
    .line 25
    .line 26
    move-result p0

    .line 27
    const/4 v1, 0x0

    .line 28
    cmpl-float p0, p0, v1

    .line 29
    .line 30
    if-eqz p0, :cond_1

    .line 31
    .line 32
    :cond_0
    move v0, v2

    .line 33
    :cond_1
    return v0
.end method
