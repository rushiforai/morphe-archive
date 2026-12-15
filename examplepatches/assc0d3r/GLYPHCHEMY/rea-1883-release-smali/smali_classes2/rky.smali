.class final Lrky;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxw;


# instance fields
.field a:Ljava/lang/Object;

.field b:Ljava/lang/Object;

.field c:I

.field d:F

.field e:F

.field f:I

.field final synthetic g:Lrkz;


# direct methods
.method public constructor <init>(Lrkz;Lacvx;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lrky;->g:Lrkz;

    .line 2
    .line 3
    const/4 p1, 0x2

    .line 4
    invoke-direct {p0, p1, p2}, Lacws;-><init>(ILacvx;)V

    .line 5
    .line 6
    .line 7
    return-void
.end method


# virtual methods
.method public final bridge synthetic a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 0

    .line 1
    check-cast p1, Ladci;

    .line 2
    .line 3
    check-cast p2, Lacvx;

    .line 4
    .line 5
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    sget-object p1, Lactx;->a:Lactx;

    .line 10
    .line 11
    check-cast p0, Lrky;

    .line 12
    .line 13
    invoke-virtual {p0, p1}, Lrky;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 21

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    sget-object v1, Lacwf;->a:Lacwf;

    .line 4
    .line 5
    iget v2, v0, Lrky;->f:I

    .line 6
    .line 7
    const-wide/16 v3, 0x320

    .line 8
    .line 9
    const-string v5, " "

    .line 10
    .line 11
    const/4 v8, 0x2

    .line 12
    const/4 v9, 0x0

    .line 13
    const/4 v10, 0x1

    .line 14
    const/4 v11, 0x0

    .line 15
    packed-switch v2, :pswitch_data_0

    .line 16
    .line 17
    .line 18
    move/from16 v18, v10

    .line 19
    .line 20
    iget v2, v0, Lrky;->c:I

    .line 21
    .line 22
    invoke-static/range {p1 .. p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 23
    .line 24
    .line 25
    goto/16 :goto_6

    .line 26
    .line 27
    :pswitch_0
    iget v2, v0, Lrky;->c:I

    .line 28
    .line 29
    invoke-static/range {p1 .. p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 30
    .line 31
    .line 32
    move/from16 v18, v10

    .line 33
    .line 34
    goto/16 :goto_5

    .line 35
    .line 36
    :pswitch_1
    iget v2, v0, Lrky;->e:F

    .line 37
    .line 38
    iget v3, v0, Lrky;->d:F

    .line 39
    .line 40
    iget-object v4, v0, Lrky;->b:Ljava/lang/Object;

    .line 41
    .line 42
    iget-object v8, v0, Lrky;->a:Ljava/lang/Object;

    .line 43
    .line 44
    invoke-static/range {p1 .. p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 45
    .line 46
    .line 47
    move/from16 v18, v10

    .line 48
    .line 49
    goto/16 :goto_4

    .line 50
    .line 51
    :pswitch_2
    iget v2, v0, Lrky;->e:F

    .line 52
    .line 53
    iget v3, v0, Lrky;->d:F

    .line 54
    .line 55
    iget-object v4, v0, Lrky;->b:Ljava/lang/Object;

    .line 56
    .line 57
    iget-object v8, v0, Lrky;->a:Ljava/lang/Object;

    .line 58
    .line 59
    invoke-static/range {p1 .. p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 60
    .line 61
    .line 62
    move/from16 v18, v10

    .line 63
    .line 64
    goto/16 :goto_3

    .line 65
    .line 66
    :pswitch_3
    iget v2, v0, Lrky;->e:F

    .line 67
    .line 68
    iget v8, v0, Lrky;->d:F

    .line 69
    .line 70
    iget v12, v0, Lrky;->c:I

    .line 71
    .line 72
    iget-object v13, v0, Lrky;->b:Ljava/lang/Object;

    .line 73
    .line 74
    iget-object v14, v0, Lrky;->a:Ljava/lang/Object;

    .line 75
    .line 76
    invoke-static/range {p1 .. p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 77
    .line 78
    .line 79
    move/from16 v18, v10

    .line 80
    .line 81
    goto/16 :goto_2

    .line 82
    .line 83
    :pswitch_4
    iget v2, v0, Lrky;->e:F

    .line 84
    .line 85
    iget v8, v0, Lrky;->d:F

    .line 86
    .line 87
    iget v12, v0, Lrky;->c:I

    .line 88
    .line 89
    iget-object v13, v0, Lrky;->b:Ljava/lang/Object;

    .line 90
    .line 91
    iget-object v14, v0, Lrky;->a:Ljava/lang/Object;

    .line 92
    .line 93
    invoke-static/range {p1 .. p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 94
    .line 95
    .line 96
    move/from16 v18, v10

    .line 97
    .line 98
    goto/16 :goto_1

    .line 99
    .line 100
    :pswitch_5
    iget v2, v0, Lrky;->e:F

    .line 101
    .line 102
    iget v12, v0, Lrky;->d:F

    .line 103
    .line 104
    iget v13, v0, Lrky;->c:I

    .line 105
    .line 106
    iget-object v14, v0, Lrky;->b:Ljava/lang/Object;

    .line 107
    .line 108
    iget-object v15, v0, Lrky;->a:Ljava/lang/Object;

    .line 109
    .line 110
    invoke-static/range {p1 .. p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 111
    .line 112
    .line 113
    move-object/from16 v18, v14

    .line 114
    .line 115
    move v14, v2

    .line 116
    move v2, v12

    .line 117
    move v12, v13

    .line 118
    move-object/from16 v13, v18

    .line 119
    .line 120
    goto :goto_0

    .line 121
    :pswitch_6
    invoke-static/range {p1 .. p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 122
    .line 123
    .line 124
    iget-object v2, v0, Lrky;->g:Lrkz;

    .line 125
    .line 126
    iget-object v12, v2, Lrkr;->a:Lcom/google/android/libraries/inputmethod/stylus/education/StylusConstraintLayout;

    .line 127
    .line 128
    invoke-virtual {v12}, Lcom/google/android/libraries/inputmethod/stylus/education/StylusConstraintLayout;->b()V

    .line 129
    .line 130
    .line 131
    iget-object v12, v2, Lrkr;->b:Landroid/widget/EditText;

    .line 132
    .line 133
    invoke-virtual {v2, v12, v11}, Lrkr;->h(Landroid/widget/TextView;Z)V

    .line 134
    .line 135
    .line 136
    invoke-virtual {v12, v11}, Landroid/widget/EditText;->setCursorVisible(Z)V

    .line 137
    .line 138
    .line 139
    invoke-virtual {v12}, Landroid/widget/EditText;->getContext()Landroid/content/Context;

    .line 140
    .line 141
    .line 142
    move-result-object v2

    .line 143
    const v13, 0x7f140dc3

    .line 144
    .line 145
    .line 146
    invoke-virtual {v2, v13}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 147
    .line 148
    .line 149
    move-result-object v2

    .line 150
    invoke-static {v2}, Landroid/text/Html;->fromHtml(Ljava/lang/String;)Landroid/text/Spanned;

    .line 151
    .line 152
    .line 153
    move-result-object v15

    .line 154
    invoke-interface {v15}, Landroid/text/Spanned;->length()I

    .line 155
    .line 156
    .line 157
    move-result v2

    .line 158
    const-class v13, Ljava/lang/Object;

    .line 159
    .line 160
    invoke-interface {v15, v11, v2, v13}, Landroid/text/Spanned;->getSpans(IILjava/lang/Class;)[Ljava/lang/Object;

    .line 161
    .line 162
    .line 163
    move-result-object v14

    .line 164
    array-length v2, v14

    .line 165
    if-ne v2, v8, :cond_0

    .line 166
    .line 167
    aget-object v2, v14, v11

    .line 168
    .line 169
    invoke-interface {v15, v2}, Landroid/text/Spanned;->getSpanStart(Ljava/lang/Object;)I

    .line 170
    .line 171
    .line 172
    move-result v2

    .line 173
    aget-object v13, v14, v11

    .line 174
    .line 175
    invoke-interface {v15, v13}, Landroid/text/Spanned;->getSpanEnd(Ljava/lang/Object;)I

    .line 176
    .line 177
    .line 178
    move-result v13

    .line 179
    add-int/2addr v2, v13

    .line 180
    div-int/lit8 v13, v2, 0x2

    .line 181
    .line 182
    invoke-virtual {v15}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 183
    .line 184
    .line 185
    move-result-object v2

    .line 186
    invoke-virtual {v12, v2}, Landroid/widget/EditText;->setText(Ljava/lang/CharSequence;)V

    .line 187
    .line 188
    .line 189
    invoke-virtual {v12}, Landroid/widget/EditText;->getText()Landroid/text/Editable;

    .line 190
    .line 191
    .line 192
    move-result-object v2

    .line 193
    invoke-static {v2}, Lacyo;->c(Ljava/lang/Object;)V

    .line 194
    .line 195
    .line 196
    invoke-interface {v2, v13, v5}, Landroid/text/Editable;->insert(ILjava/lang/CharSequence;)Landroid/text/Editable;

    .line 197
    .line 198
    .line 199
    invoke-virtual {v12}, Landroid/widget/EditText;->getContext()Landroid/content/Context;

    .line 200
    .line 201
    .line 202
    move-result-object v2

    .line 203
    const/high16 v12, 0x40400000    # 3.0f

    .line 204
    .line 205
    invoke-static {v2, v12, v10}, Lpjh;->aH(Landroid/content/Context;FI)F

    .line 206
    .line 207
    .line 208
    move-result v2

    .line 209
    iput-object v15, v0, Lrky;->a:Ljava/lang/Object;

    .line 210
    .line 211
    iput-object v14, v0, Lrky;->b:Ljava/lang/Object;

    .line 212
    .line 213
    iput v13, v0, Lrky;->c:I

    .line 214
    .line 215
    const/high16 v12, 0x3f400000    # 0.75f

    .line 216
    .line 217
    iput v12, v0, Lrky;->d:F

    .line 218
    .line 219
    iput v2, v0, Lrky;->e:F

    .line 220
    .line 221
    iput v10, v0, Lrky;->f:I

    .line 222
    .line 223
    invoke-static {v3, v4, v0}, Lacyo;->aT(JLacvx;)Ljava/lang/Object;

    .line 224
    .line 225
    .line 226
    move-result-object v12

    .line 227
    if-eq v12, v1, :cond_2

    .line 228
    .line 229
    move v12, v13

    .line 230
    move-object v13, v14

    .line 231
    move v14, v2

    .line 232
    const/high16 v2, 0x3f400000    # 0.75f

    .line 233
    .line 234
    :goto_0
    move/from16 v18, v10

    .line 235
    .line 236
    iget-object v10, v0, Lrky;->g:Lrkz;

    .line 237
    .line 238
    iget-object v3, v10, Lrkr;->b:Landroid/widget/EditText;

    .line 239
    .line 240
    new-instance v4, Lmqm;

    .line 241
    .line 242
    move-object/from16 v16, v13

    .line 243
    .line 244
    invoke-static {v3, v12}, Lkwf;->M(Landroid/widget/TextView;I)F

    .line 245
    .line 246
    .line 247
    move-result v13

    .line 248
    move-object/from16 v17, v15

    .line 249
    .line 250
    move-object/from16 v19, v16

    .line 251
    .line 252
    const-wide/16 v15, 0x0

    .line 253
    .line 254
    move-object/from16 v20, v17

    .line 255
    .line 256
    const/16 v17, 0x0

    .line 257
    .line 258
    move v6, v12

    .line 259
    move-object v12, v4

    .line 260
    move v4, v6

    .line 261
    move-object/from16 v7, v19

    .line 262
    .line 263
    move-object/from16 v6, v20

    .line 264
    .line 265
    invoke-direct/range {v12 .. v17}, Lmqm;-><init>(FFJF)V

    .line 266
    .line 267
    .line 268
    iget-object v10, v10, Lrkr;->a:Lcom/google/android/libraries/inputmethod/stylus/education/StylusConstraintLayout;

    .line 269
    .line 270
    invoke-virtual {v10, v3, v12, v2, v11}, Lcom/google/android/libraries/inputmethod/stylus/education/StylusConstraintLayout;->e(Landroid/view/View;Lmqm;FZ)V

    .line 271
    .line 272
    .line 273
    iput-object v6, v0, Lrky;->a:Ljava/lang/Object;

    .line 274
    .line 275
    iput-object v7, v0, Lrky;->b:Ljava/lang/Object;

    .line 276
    .line 277
    iput v4, v0, Lrky;->c:I

    .line 278
    .line 279
    iput v2, v0, Lrky;->d:F

    .line 280
    .line 281
    iput v14, v0, Lrky;->e:F

    .line 282
    .line 283
    iput v8, v0, Lrky;->f:I

    .line 284
    .line 285
    invoke-virtual {v10, v9, v0}, Lcom/google/android/libraries/inputmethod/stylus/education/StylusConstraintLayout;->a(Loxg;Lacvx;)Ljava/lang/Object;

    .line 286
    .line 287
    .line 288
    move-result-object v3

    .line 289
    if-eq v3, v1, :cond_2

    .line 290
    .line 291
    move v8, v2

    .line 292
    move v12, v4

    .line 293
    move-object v13, v7

    .line 294
    move v2, v14

    .line 295
    move-object v14, v6

    .line 296
    :goto_1
    iget-object v3, v0, Lrky;->g:Lrkz;

    .line 297
    .line 298
    iget-object v3, v3, Lrkr;->a:Lcom/google/android/libraries/inputmethod/stylus/education/StylusConstraintLayout;

    .line 299
    .line 300
    invoke-virtual {v3}, Lcom/google/android/libraries/inputmethod/stylus/education/StylusConstraintLayout;->b()V

    .line 301
    .line 302
    .line 303
    iput-object v14, v0, Lrky;->a:Ljava/lang/Object;

    .line 304
    .line 305
    iput-object v13, v0, Lrky;->b:Ljava/lang/Object;

    .line 306
    .line 307
    iput v12, v0, Lrky;->c:I

    .line 308
    .line 309
    iput v8, v0, Lrky;->d:F

    .line 310
    .line 311
    iput v2, v0, Lrky;->e:F

    .line 312
    .line 313
    const/4 v3, 0x3

    .line 314
    iput v3, v0, Lrky;->f:I

    .line 315
    .line 316
    const-wide/16 v3, 0x64

    .line 317
    .line 318
    invoke-static {v3, v4, v0}, Lacyo;->aT(JLacvx;)Ljava/lang/Object;

    .line 319
    .line 320
    .line 321
    move-result-object v6

    .line 322
    if-eq v6, v1, :cond_2

    .line 323
    .line 324
    :goto_2
    iget-object v3, v0, Lrky;->g:Lrkz;

    .line 325
    .line 326
    iget-object v3, v3, Lrkr;->b:Landroid/widget/EditText;

    .line 327
    .line 328
    invoke-virtual {v3}, Landroid/widget/EditText;->getText()Landroid/text/Editable;

    .line 329
    .line 330
    .line 331
    move-result-object v3

    .line 332
    invoke-static {v3}, Lacyo;->c(Ljava/lang/Object;)V

    .line 333
    .line 334
    .line 335
    add-int/lit8 v4, v12, 0x1

    .line 336
    .line 337
    invoke-interface {v3, v12, v4}, Landroid/text/Editable;->delete(II)Landroid/text/Editable;

    .line 338
    .line 339
    .line 340
    iput-object v14, v0, Lrky;->a:Ljava/lang/Object;

    .line 341
    .line 342
    iput-object v13, v0, Lrky;->b:Ljava/lang/Object;

    .line 343
    .line 344
    iput v8, v0, Lrky;->d:F

    .line 345
    .line 346
    iput v2, v0, Lrky;->e:F

    .line 347
    .line 348
    const/4 v3, 0x4

    .line 349
    iput v3, v0, Lrky;->f:I

    .line 350
    .line 351
    const-wide/16 v3, 0x320

    .line 352
    .line 353
    invoke-static {v3, v4, v0}, Lacyo;->aT(JLacvx;)Ljava/lang/Object;

    .line 354
    .line 355
    .line 356
    move-result-object v3

    .line 357
    if-eq v3, v1, :cond_2

    .line 358
    .line 359
    move v3, v8

    .line 360
    move-object v4, v13

    .line 361
    move-object v8, v14

    .line 362
    :goto_3
    iget-object v6, v0, Lrky;->g:Lrkz;

    .line 363
    .line 364
    iget-object v6, v6, Lrkr;->b:Landroid/widget/EditText;

    .line 365
    .line 366
    invoke-static {v6}, Lkwf;->R(Landroid/widget/EditText;)V

    .line 367
    .line 368
    .line 369
    iput-object v8, v0, Lrky;->a:Ljava/lang/Object;

    .line 370
    .line 371
    iput-object v4, v0, Lrky;->b:Ljava/lang/Object;

    .line 372
    .line 373
    iput v3, v0, Lrky;->d:F

    .line 374
    .line 375
    iput v2, v0, Lrky;->e:F

    .line 376
    .line 377
    const/4 v6, 0x5

    .line 378
    iput v6, v0, Lrky;->f:I

    .line 379
    .line 380
    const-wide/16 v6, 0x64

    .line 381
    .line 382
    invoke-static {v6, v7, v0}, Lacyo;->aT(JLacvx;)Ljava/lang/Object;

    .line 383
    .line 384
    .line 385
    move-result-object v10

    .line 386
    if-eq v10, v1, :cond_2

    .line 387
    .line 388
    :goto_4
    move v14, v2

    .line 389
    check-cast v4, [Ljava/lang/Object;

    .line 390
    .line 391
    aget-object v2, v4, v18

    .line 392
    .line 393
    invoke-interface {v8, v2}, Landroid/text/Spanned;->getSpanStart(Ljava/lang/Object;)I

    .line 394
    .line 395
    .line 396
    move-result v2

    .line 397
    iget-object v4, v0, Lrky;->g:Lrkz;

    .line 398
    .line 399
    iget-object v6, v4, Lrkr;->b:Landroid/widget/EditText;

    .line 400
    .line 401
    new-instance v12, Lmqm;

    .line 402
    .line 403
    invoke-static {v6, v2}, Lkwf;->N(Landroid/widget/TextView;I)F

    .line 404
    .line 405
    .line 406
    move-result v13

    .line 407
    const-wide/16 v15, 0x0

    .line 408
    .line 409
    const/16 v17, 0x0

    .line 410
    .line 411
    invoke-direct/range {v12 .. v17}, Lmqm;-><init>(FFJF)V

    .line 412
    .line 413
    .line 414
    iget-object v4, v4, Lrkr;->a:Lcom/google/android/libraries/inputmethod/stylus/education/StylusConstraintLayout;

    .line 415
    .line 416
    invoke-virtual {v4, v6, v12, v3, v11}, Lcom/google/android/libraries/inputmethod/stylus/education/StylusConstraintLayout;->e(Landroid/view/View;Lmqm;FZ)V

    .line 417
    .line 418
    .line 419
    iput-object v9, v0, Lrky;->a:Ljava/lang/Object;

    .line 420
    .line 421
    iput-object v9, v0, Lrky;->b:Ljava/lang/Object;

    .line 422
    .line 423
    iput v2, v0, Lrky;->c:I

    .line 424
    .line 425
    const/4 v3, 0x6

    .line 426
    iput v3, v0, Lrky;->f:I

    .line 427
    .line 428
    invoke-virtual {v4, v9, v0}, Lcom/google/android/libraries/inputmethod/stylus/education/StylusConstraintLayout;->a(Loxg;Lacvx;)Ljava/lang/Object;

    .line 429
    .line 430
    .line 431
    move-result-object v3

    .line 432
    if-eq v3, v1, :cond_2

    .line 433
    .line 434
    :goto_5
    iget-object v3, v0, Lrky;->g:Lrkz;

    .line 435
    .line 436
    iget-object v3, v3, Lrkr;->a:Lcom/google/android/libraries/inputmethod/stylus/education/StylusConstraintLayout;

    .line 437
    .line 438
    invoke-virtual {v3}, Lcom/google/android/libraries/inputmethod/stylus/education/StylusConstraintLayout;->b()V

    .line 439
    .line 440
    .line 441
    iput v2, v0, Lrky;->c:I

    .line 442
    .line 443
    const/4 v3, 0x7

    .line 444
    iput v3, v0, Lrky;->f:I

    .line 445
    .line 446
    const-wide/16 v3, 0x64

    .line 447
    .line 448
    invoke-static {v3, v4, v0}, Lacyo;->aT(JLacvx;)Ljava/lang/Object;

    .line 449
    .line 450
    .line 451
    move-result-object v3

    .line 452
    if-ne v3, v1, :cond_1

    .line 453
    .line 454
    goto :goto_7

    .line 455
    :cond_0
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 456
    .line 457
    const-string v1, "Check failed."

    .line 458
    .line 459
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 460
    .line 461
    .line 462
    throw v0

    .line 463
    :cond_1
    :goto_6
    iget-object v0, v0, Lrky;->g:Lrkz;

    .line 464
    .line 465
    iget-object v1, v0, Lrkr;->b:Landroid/widget/EditText;

    .line 466
    .line 467
    invoke-virtual {v1}, Landroid/widget/EditText;->getText()Landroid/text/Editable;

    .line 468
    .line 469
    .line 470
    move-result-object v3

    .line 471
    invoke-static {v3}, Lacyo;->c(Ljava/lang/Object;)V

    .line 472
    .line 473
    .line 474
    invoke-interface {v3, v2, v5}, Landroid/text/Editable;->insert(ILjava/lang/CharSequence;)Landroid/text/Editable;

    .line 475
    .line 476
    .line 477
    move/from16 v2, v18

    .line 478
    .line 479
    invoke-virtual {v1, v2}, Landroid/widget/EditText;->setCursorVisible(Z)V

    .line 480
    .line 481
    .line 482
    invoke-virtual {v0, v1, v2}, Lrkr;->h(Landroid/widget/TextView;Z)V

    .line 483
    .line 484
    .line 485
    sget-object v1, Lactx;->a:Lactx;

    .line 486
    .line 487
    :cond_2
    :goto_7
    return-object v1

    .line 488
    nop

    .line 489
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

.method public final c(Ljava/lang/Object;Lacvx;)Lacvx;
    .locals 0

    .line 1
    new-instance p1, Lrky;

    .line 2
    .line 3
    iget-object p0, p0, Lrky;->g:Lrkz;

    .line 4
    .line 5
    invoke-direct {p1, p0, p2}, Lrky;-><init>(Lrkz;Lacvx;)V

    .line 6
    .line 7
    .line 8
    return-object p1
.end method
