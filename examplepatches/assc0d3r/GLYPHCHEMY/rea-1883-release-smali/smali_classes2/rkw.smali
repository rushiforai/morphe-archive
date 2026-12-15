.class final Lrkw;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxw;


# instance fields
.field a:Ljava/lang/Object;

.field b:Ljava/lang/Object;

.field c:Ljava/lang/Object;

.field d:I

.field final synthetic e:Lrkx;


# direct methods
.method public constructor <init>(Lrkx;Lacvx;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lrkw;->e:Lrkx;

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
    check-cast p0, Lrkw;

    .line 12
    .line 13
    invoke-virtual {p0, p1}, Lrkw;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 24

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    sget-object v1, Lacwf;->a:Lacwf;

    .line 4
    .line 5
    iget v2, v0, Lrkw;->d:I

    .line 6
    .line 7
    const v3, 0x3f333333    # 0.7f

    .line 8
    .line 9
    .line 10
    const-wide/16 v4, 0x1f4

    .line 11
    .line 12
    const-wide/16 v6, 0x3e8

    .line 13
    .line 14
    const/4 v8, 0x0

    .line 15
    const/4 v9, 0x1

    .line 16
    const/4 v10, 0x0

    .line 17
    packed-switch v2, :pswitch_data_0

    .line 18
    .line 19
    .line 20
    invoke-static/range {p1 .. p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 21
    .line 22
    .line 23
    goto/16 :goto_a

    .line 24
    .line 25
    :pswitch_0
    iget-object v2, v0, Lrkw;->b:Ljava/lang/Object;

    .line 26
    .line 27
    check-cast v2, Lcom/google/android/libraries/inputmethod/stylus/education/StylusConstraintLayout;

    .line 28
    .line 29
    iget-object v3, v0, Lrkw;->a:Ljava/lang/Object;

    .line 30
    .line 31
    check-cast v3, Landroid/view/inputmethod/InputConnection;

    .line 32
    .line 33
    invoke-static/range {p1 .. p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 34
    .line 35
    .line 36
    goto/16 :goto_9

    .line 37
    .line 38
    :pswitch_1
    iget-object v2, v0, Lrkw;->b:Ljava/lang/Object;

    .line 39
    .line 40
    check-cast v2, Lcom/google/android/libraries/inputmethod/stylus/education/StylusConstraintLayout;

    .line 41
    .line 42
    iget-object v3, v0, Lrkw;->a:Ljava/lang/Object;

    .line 43
    .line 44
    check-cast v3, Landroid/view/inputmethod/InputConnection;

    .line 45
    .line 46
    invoke-static/range {p1 .. p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 47
    .line 48
    .line 49
    goto/16 :goto_8

    .line 50
    .line 51
    :pswitch_2
    iget-object v2, v0, Lrkw;->a:Ljava/lang/Object;

    .line 52
    .line 53
    check-cast v2, Landroid/view/inputmethod/InputConnection;

    .line 54
    .line 55
    invoke-static/range {p1 .. p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 56
    .line 57
    .line 58
    move/from16 v16, v3

    .line 59
    .line 60
    goto/16 :goto_7

    .line 61
    .line 62
    :pswitch_3
    iget-object v2, v0, Lrkw;->c:Ljava/lang/Object;

    .line 63
    .line 64
    iget-object v11, v0, Lrkw;->b:Ljava/lang/Object;

    .line 65
    .line 66
    check-cast v11, Landroid/view/inputmethod/InputConnection;

    .line 67
    .line 68
    iget-object v12, v0, Lrkw;->a:Ljava/lang/Object;

    .line 69
    .line 70
    check-cast v12, Ljava/lang/CharSequence;

    .line 71
    .line 72
    invoke-static/range {p1 .. p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 73
    .line 74
    .line 75
    move/from16 v16, v3

    .line 76
    .line 77
    goto/16 :goto_6

    .line 78
    .line 79
    :pswitch_4
    iget-object v2, v0, Lrkw;->c:Ljava/lang/Object;

    .line 80
    .line 81
    iget-object v11, v0, Lrkw;->b:Ljava/lang/Object;

    .line 82
    .line 83
    check-cast v11, Landroid/view/inputmethod/InputConnection;

    .line 84
    .line 85
    iget-object v12, v0, Lrkw;->a:Ljava/lang/Object;

    .line 86
    .line 87
    check-cast v12, Ljava/lang/CharSequence;

    .line 88
    .line 89
    invoke-static/range {p1 .. p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 90
    .line 91
    .line 92
    move/from16 v16, v3

    .line 93
    .line 94
    goto/16 :goto_5

    .line 95
    .line 96
    :pswitch_5
    iget-object v2, v0, Lrkw;->c:Ljava/lang/Object;

    .line 97
    .line 98
    iget-object v11, v0, Lrkw;->b:Ljava/lang/Object;

    .line 99
    .line 100
    check-cast v11, Landroid/view/inputmethod/InputConnection;

    .line 101
    .line 102
    iget-object v12, v0, Lrkw;->a:Ljava/lang/Object;

    .line 103
    .line 104
    check-cast v12, Ljava/lang/CharSequence;

    .line 105
    .line 106
    invoke-static/range {p1 .. p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 107
    .line 108
    .line 109
    move/from16 v16, v3

    .line 110
    .line 111
    goto/16 :goto_4

    .line 112
    .line 113
    :pswitch_6
    iget-object v2, v0, Lrkw;->b:Ljava/lang/Object;

    .line 114
    .line 115
    check-cast v2, Lcom/google/android/libraries/inputmethod/stylus/education/StylusConstraintLayout;

    .line 116
    .line 117
    iget-object v11, v0, Lrkw;->a:Ljava/lang/Object;

    .line 118
    .line 119
    check-cast v11, Ljava/lang/CharSequence;

    .line 120
    .line 121
    invoke-static/range {p1 .. p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 122
    .line 123
    .line 124
    goto/16 :goto_2

    .line 125
    .line 126
    :pswitch_7
    iget-object v2, v0, Lrkw;->b:Ljava/lang/Object;

    .line 127
    .line 128
    check-cast v2, Lcom/google/android/libraries/inputmethod/stylus/education/StylusConstraintLayout;

    .line 129
    .line 130
    iget-object v11, v0, Lrkw;->a:Ljava/lang/Object;

    .line 131
    .line 132
    check-cast v11, Ljava/lang/CharSequence;

    .line 133
    .line 134
    invoke-static/range {p1 .. p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 135
    .line 136
    .line 137
    goto/16 :goto_1

    .line 138
    .line 139
    :pswitch_8
    iget-object v2, v0, Lrkw;->a:Ljava/lang/Object;

    .line 140
    .line 141
    check-cast v2, Ljava/lang/CharSequence;

    .line 142
    .line 143
    invoke-static/range {p1 .. p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 144
    .line 145
    .line 146
    move-object v11, v2

    .line 147
    goto :goto_0

    .line 148
    :pswitch_9
    invoke-static/range {p1 .. p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 149
    .line 150
    .line 151
    iget-object v2, v0, Lrkw;->e:Lrkx;

    .line 152
    .line 153
    iget-object v11, v2, Lrkr;->a:Lcom/google/android/libraries/inputmethod/stylus/education/StylusConstraintLayout;

    .line 154
    .line 155
    invoke-virtual {v11}, Lcom/google/android/libraries/inputmethod/stylus/education/StylusConstraintLayout;->b()V

    .line 156
    .line 157
    .line 158
    iget-object v11, v2, Lrkr;->b:Landroid/widget/EditText;

    .line 159
    .line 160
    invoke-virtual {v2, v11, v8}, Lrkr;->h(Landroid/widget/TextView;Z)V

    .line 161
    .line 162
    .line 163
    invoke-virtual {v11, v9}, Landroid/widget/EditText;->setCursorVisible(Z)V

    .line 164
    .line 165
    .line 166
    iget-object v12, v2, Lrkx;->g:Landroid/text/Spanned;

    .line 167
    .line 168
    if-nez v12, :cond_0

    .line 169
    .line 170
    const-string v12, "spannedText"

    .line 171
    .line 172
    invoke-static {v12}, Lacyo;->j(Ljava/lang/String;)V

    .line 173
    .line 174
    .line 175
    move-object v12, v10

    .line 176
    :cond_0
    invoke-virtual {v12}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 177
    .line 178
    .line 179
    move-result-object v12

    .line 180
    invoke-virtual {v11, v12}, Landroid/widget/EditText;->setText(Ljava/lang/CharSequence;)V

    .line 181
    .line 182
    .line 183
    invoke-virtual {v11}, Landroid/widget/EditText;->getText()Landroid/text/Editable;

    .line 184
    .line 185
    .line 186
    move-result-object v12

    .line 187
    invoke-static {v12}, Lacyo;->c(Ljava/lang/Object;)V

    .line 188
    .line 189
    .line 190
    iget v13, v2, Lrkx;->h:I

    .line 191
    .line 192
    iget v14, v2, Lrkx;->i:I

    .line 193
    .line 194
    invoke-interface {v12, v13, v14}, Landroid/text/Editable;->subSequence(II)Ljava/lang/CharSequence;

    .line 195
    .line 196
    .line 197
    move-result-object v12

    .line 198
    invoke-virtual {v11}, Landroid/widget/EditText;->getText()Landroid/text/Editable;

    .line 199
    .line 200
    .line 201
    move-result-object v11

    .line 202
    invoke-static {v11}, Lacyo;->c(Ljava/lang/Object;)V

    .line 203
    .line 204
    .line 205
    iget v13, v2, Lrkx;->h:I

    .line 206
    .line 207
    iget v2, v2, Lrkx;->i:I

    .line 208
    .line 209
    invoke-interface {v11, v13, v2}, Landroid/text/Editable;->delete(II)Landroid/text/Editable;

    .line 210
    .line 211
    .line 212
    iput-object v12, v0, Lrkw;->a:Ljava/lang/Object;

    .line 213
    .line 214
    iput v9, v0, Lrkw;->d:I

    .line 215
    .line 216
    invoke-static {v6, v7, v0}, Lacyo;->aT(JLacvx;)Ljava/lang/Object;

    .line 217
    .line 218
    .line 219
    move-result-object v2

    .line 220
    if-eq v2, v1, :cond_6

    .line 221
    .line 222
    move-object v11, v12

    .line 223
    :goto_0
    iget-object v2, v0, Lrkw;->e:Lrkx;

    .line 224
    .line 225
    iget-object v12, v2, Lrkr;->a:Lcom/google/android/libraries/inputmethod/stylus/education/StylusConstraintLayout;

    .line 226
    .line 227
    new-instance v13, Lrkv;

    .line 228
    .line 229
    invoke-direct {v13, v12, v2, v9}, Lrkv;-><init>(Lcom/google/android/libraries/inputmethod/stylus/education/StylusConstraintLayout;Lrkx;I)V

    .line 230
    .line 231
    .line 232
    invoke-virtual {v12, v13}, Lcom/google/android/libraries/inputmethod/stylus/education/StylusConstraintLayout;->d(Lrlh;)V

    .line 233
    .line 234
    .line 235
    iget-object v2, v2, Lrkr;->b:Landroid/widget/EditText;

    .line 236
    .line 237
    invoke-virtual {v2}, Landroid/widget/EditText;->getHeight()I

    .line 238
    .line 239
    .line 240
    move-result v2

    .line 241
    int-to-float v2, v2

    .line 242
    mul-float/2addr v2, v3

    .line 243
    invoke-static {v2, v2, v9}, Lkwf;->T(FFZ)Lmqo;

    .line 244
    .line 245
    .line 246
    move-result-object v2

    .line 247
    invoke-virtual {v12, v2}, Lcom/google/android/libraries/inputmethod/stylus/education/StylusConstraintLayout;->c(Lmqo;)V

    .line 248
    .line 249
    .line 250
    iput-object v11, v0, Lrkw;->a:Ljava/lang/Object;

    .line 251
    .line 252
    iput-object v12, v0, Lrkw;->b:Ljava/lang/Object;

    .line 253
    .line 254
    const/4 v2, 0x2

    .line 255
    iput v2, v0, Lrkw;->d:I

    .line 256
    .line 257
    invoke-virtual {v12, v10, v0}, Lcom/google/android/libraries/inputmethod/stylus/education/StylusConstraintLayout;->a(Loxg;Lacvx;)Ljava/lang/Object;

    .line 258
    .line 259
    .line 260
    move-result-object v2

    .line 261
    if-eq v2, v1, :cond_6

    .line 262
    .line 263
    move-object v2, v12

    .line 264
    :goto_1
    iput-object v11, v0, Lrkw;->a:Ljava/lang/Object;

    .line 265
    .line 266
    iput-object v2, v0, Lrkw;->b:Ljava/lang/Object;

    .line 267
    .line 268
    const/4 v12, 0x3

    .line 269
    iput v12, v0, Lrkw;->d:I

    .line 270
    .line 271
    invoke-static {v4, v5, v0}, Lacyo;->aT(JLacvx;)Ljava/lang/Object;

    .line 272
    .line 273
    .line 274
    move-result-object v12

    .line 275
    if-eq v12, v1, :cond_6

    .line 276
    .line 277
    :goto_2
    move-object v12, v11

    .line 278
    invoke-virtual {v2}, Lcom/google/android/libraries/inputmethod/stylus/education/StylusConstraintLayout;->b()V

    .line 279
    .line 280
    .line 281
    iget-object v2, v0, Lrkw;->e:Lrkx;

    .line 282
    .line 283
    new-instance v11, Landroid/os/CancellationSignal;

    .line 284
    .line 285
    invoke-direct {v11}, Landroid/os/CancellationSignal;-><init>()V

    .line 286
    .line 287
    .line 288
    invoke-virtual {v2, v11}, Lrkx;->n(Landroid/os/CancellationSignal;)V

    .line 289
    .line 290
    .line 291
    invoke-virtual {v2}, Lrkr;->e()Landroid/view/inputmethod/InputConnection;

    .line 292
    .line 293
    .line 294
    move-result-object v11

    .line 295
    if-eqz v11, :cond_1

    .line 296
    .line 297
    new-instance v13, Landroid/view/inputmethod/InsertModeGesture$Builder;

    .line 298
    .line 299
    invoke-direct {v13}, Landroid/view/inputmethod/InsertModeGesture$Builder;-><init>()V

    .line 300
    .line 301
    .line 302
    iget-object v14, v2, Lrkx;->e:Landroid/graphics/RectF;

    .line 303
    .line 304
    new-instance v15, Landroid/graphics/PointF;

    .line 305
    .line 306
    move/from16 v16, v3

    .line 307
    .line 308
    invoke-virtual {v2, v14}, Lrkr;->a(Landroid/graphics/RectF;)F

    .line 309
    .line 310
    .line 311
    move-result v3

    .line 312
    invoke-virtual {v14}, Landroid/graphics/RectF;->centerY()F

    .line 313
    .line 314
    .line 315
    move-result v14

    .line 316
    invoke-direct {v15, v3, v14}, Landroid/graphics/PointF;-><init>(FF)V

    .line 317
    .line 318
    .line 319
    invoke-static {v13, v15}, Laov$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/inputmethod/InsertModeGesture$Builder;Landroid/graphics/PointF;)Landroid/view/inputmethod/InsertModeGesture$Builder;

    .line 320
    .line 321
    .line 322
    move-result-object v3

    .line 323
    iget-object v13, v2, Lrkx;->j:Landroid/os/CancellationSignal;

    .line 324
    .line 325
    invoke-static {v13}, Lacyo;->c(Ljava/lang/Object;)V

    .line 326
    .line 327
    .line 328
    invoke-static {v3, v13}, Laov$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/inputmethod/InsertModeGesture$Builder;Landroid/os/CancellationSignal;)Landroid/view/inputmethod/InsertModeGesture$Builder;

    .line 329
    .line 330
    .line 331
    move-result-object v3

    .line 332
    invoke-static {v3}, Laov$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/inputmethod/InsertModeGesture$Builder;)Landroid/view/inputmethod/InsertModeGesture;

    .line 333
    .line 334
    .line 335
    move-result-object v3

    .line 336
    invoke-static {v11, v3, v10, v10}, Low$$ExternalSyntheticApiModelOutline1;->m(Landroid/view/inputmethod/InputConnection;Landroid/view/inputmethod/HandwritingGesture;Ljava/util/concurrent/Executor;Ljava/util/function/IntConsumer;)V

    .line 337
    .line 338
    .line 339
    goto :goto_3

    .line 340
    :cond_1
    move/from16 v16, v3

    .line 341
    .line 342
    :goto_3
    iget-object v3, v2, Lrkr;->a:Lcom/google/android/libraries/inputmethod/stylus/education/StylusConstraintLayout;

    .line 343
    .line 344
    iget-object v13, v2, Lrkr;->b:Landroid/widget/EditText;

    .line 345
    .line 346
    invoke-virtual {v13}, Landroid/widget/EditText;->getContext()Landroid/content/Context;

    .line 347
    .line 348
    .line 349
    move-result-object v14

    .line 350
    const/high16 v15, 0x41400000    # 12.0f

    .line 351
    .line 352
    invoke-static {v14, v15, v9}, Lpjh;->aH(Landroid/content/Context;FI)F

    .line 353
    .line 354
    .line 355
    move-result v14

    .line 356
    iget v15, v2, Lrkx;->h:I

    .line 357
    .line 358
    invoke-static {v13, v15}, Lkwf;->N(Landroid/widget/TextView;I)F

    .line 359
    .line 360
    .line 361
    move-result v15

    .line 362
    invoke-static {v13, v8}, Lkwf;->N(Landroid/widget/TextView;I)F

    .line 363
    .line 364
    .line 365
    move-result v17

    .line 366
    sub-float v15, v15, v17

    .line 367
    .line 368
    iget-boolean v4, v2, Lrkr;->d:Z

    .line 369
    .line 370
    new-instance v18, Lmqm;

    .line 371
    .line 372
    if-eqz v4, :cond_2

    .line 373
    .line 374
    neg-float v14, v14

    .line 375
    :cond_2
    add-float v19, v15, v14

    .line 376
    .line 377
    const-wide/16 v21, 0x0

    .line 378
    .line 379
    const/16 v23, 0x0

    .line 380
    .line 381
    const/16 v20, 0x0

    .line 382
    .line 383
    invoke-direct/range {v18 .. v23}, Lmqm;-><init>(FFJF)V

    .line 384
    .line 385
    .line 386
    move-object/from16 v4, v18

    .line 387
    .line 388
    const v5, 0x3ecccccd    # 0.4f

    .line 389
    .line 390
    .line 391
    invoke-virtual {v3, v13, v4, v5, v9}, Lcom/google/android/libraries/inputmethod/stylus/education/StylusConstraintLayout;->e(Landroid/view/View;Lmqm;FZ)V

    .line 392
    .line 393
    .line 394
    invoke-virtual {v2}, Lrkr;->f()Loxj;

    .line 395
    .line 396
    .line 397
    move-result-object v2

    .line 398
    iget-object v2, v2, Loxj;->b:Lmqo;

    .line 399
    .line 400
    invoke-virtual {v3, v2}, Lcom/google/android/libraries/inputmethod/stylus/education/StylusConstraintLayout;->c(Lmqo;)V

    .line 401
    .line 402
    .line 403
    iput-object v12, v0, Lrkw;->a:Ljava/lang/Object;

    .line 404
    .line 405
    iput-object v11, v0, Lrkw;->b:Ljava/lang/Object;

    .line 406
    .line 407
    iput-object v3, v0, Lrkw;->c:Ljava/lang/Object;

    .line 408
    .line 409
    const/4 v2, 0x4

    .line 410
    iput v2, v0, Lrkw;->d:I

    .line 411
    .line 412
    invoke-static {v6, v7, v0}, Lacyo;->aT(JLacvx;)Ljava/lang/Object;

    .line 413
    .line 414
    .line 415
    move-result-object v2

    .line 416
    if-eq v2, v1, :cond_6

    .line 417
    .line 418
    move-object v2, v3

    .line 419
    :goto_4
    iput-object v12, v0, Lrkw;->a:Ljava/lang/Object;

    .line 420
    .line 421
    iput-object v11, v0, Lrkw;->b:Ljava/lang/Object;

    .line 422
    .line 423
    iput-object v2, v0, Lrkw;->c:Ljava/lang/Object;

    .line 424
    .line 425
    const/4 v3, 0x5

    .line 426
    iput v3, v0, Lrkw;->d:I

    .line 427
    .line 428
    move-object v3, v2

    .line 429
    check-cast v3, Lcom/google/android/libraries/inputmethod/stylus/education/StylusConstraintLayout;

    .line 430
    .line 431
    invoke-virtual {v3, v10, v0}, Lcom/google/android/libraries/inputmethod/stylus/education/StylusConstraintLayout;->a(Loxg;Lacvx;)Ljava/lang/Object;

    .line 432
    .line 433
    .line 434
    move-result-object v3

    .line 435
    if-eq v3, v1, :cond_6

    .line 436
    .line 437
    :goto_5
    iput-object v12, v0, Lrkw;->a:Ljava/lang/Object;

    .line 438
    .line 439
    iput-object v11, v0, Lrkw;->b:Ljava/lang/Object;

    .line 440
    .line 441
    iput-object v2, v0, Lrkw;->c:Ljava/lang/Object;

    .line 442
    .line 443
    const/4 v3, 0x6

    .line 444
    iput v3, v0, Lrkw;->d:I

    .line 445
    .line 446
    invoke-static {v6, v7, v0}, Lacyo;->aT(JLacvx;)Ljava/lang/Object;

    .line 447
    .line 448
    .line 449
    move-result-object v3

    .line 450
    if-eq v3, v1, :cond_6

    .line 451
    .line 452
    :goto_6
    check-cast v2, Lcom/google/android/libraries/inputmethod/stylus/education/StylusConstraintLayout;

    .line 453
    .line 454
    invoke-virtual {v2}, Lcom/google/android/libraries/inputmethod/stylus/education/StylusConstraintLayout;->b()V

    .line 455
    .line 456
    .line 457
    iget-object v2, v0, Lrkw;->e:Lrkx;

    .line 458
    .line 459
    invoke-virtual {v2, v10}, Lrkx;->n(Landroid/os/CancellationSignal;)V

    .line 460
    .line 461
    .line 462
    if-eqz v11, :cond_3

    .line 463
    .line 464
    new-instance v3, Landroid/view/inputmethod/InsertGesture$Builder;

    .line 465
    .line 466
    invoke-direct {v3}, Landroid/view/inputmethod/InsertGesture$Builder;-><init>()V

    .line 467
    .line 468
    .line 469
    iget-object v4, v2, Lrkx;->e:Landroid/graphics/RectF;

    .line 470
    .line 471
    new-instance v5, Landroid/graphics/PointF;

    .line 472
    .line 473
    invoke-virtual {v2, v4}, Lrkr;->a(Landroid/graphics/RectF;)F

    .line 474
    .line 475
    .line 476
    move-result v2

    .line 477
    invoke-virtual {v4}, Landroid/graphics/RectF;->centerY()F

    .line 478
    .line 479
    .line 480
    move-result v4

    .line 481
    invoke-direct {v5, v2, v4}, Landroid/graphics/PointF;-><init>(FF)V

    .line 482
    .line 483
    .line 484
    invoke-static {v3, v5}, Laov$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/inputmethod/InsertGesture$Builder;Landroid/graphics/PointF;)Landroid/view/inputmethod/InsertGesture$Builder;

    .line 485
    .line 486
    .line 487
    move-result-object v2

    .line 488
    invoke-virtual {v12}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 489
    .line 490
    .line 491
    move-result-object v3

    .line 492
    invoke-static {v2, v3}, Laov$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/inputmethod/InsertGesture$Builder;Ljava/lang/String;)Landroid/view/inputmethod/InsertGesture$Builder;

    .line 493
    .line 494
    .line 495
    move-result-object v2

    .line 496
    invoke-static {v2}, Laov$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/inputmethod/InsertGesture$Builder;)Landroid/view/inputmethod/InsertGesture;

    .line 497
    .line 498
    .line 499
    move-result-object v2

    .line 500
    invoke-static {v11, v2, v10, v10}, Low$$ExternalSyntheticApiModelOutline1;->m(Landroid/view/inputmethod/InputConnection;Landroid/view/inputmethod/HandwritingGesture;Ljava/util/concurrent/Executor;Ljava/util/function/IntConsumer;)V

    .line 501
    .line 502
    .line 503
    :cond_3
    iput-object v11, v0, Lrkw;->a:Ljava/lang/Object;

    .line 504
    .line 505
    iput-object v10, v0, Lrkw;->b:Ljava/lang/Object;

    .line 506
    .line 507
    iput-object v10, v0, Lrkw;->c:Ljava/lang/Object;

    .line 508
    .line 509
    const/4 v2, 0x7

    .line 510
    iput v2, v0, Lrkw;->d:I

    .line 511
    .line 512
    invoke-static {v6, v7, v0}, Lacyo;->aT(JLacvx;)Ljava/lang/Object;

    .line 513
    .line 514
    .line 515
    move-result-object v2

    .line 516
    if-eq v2, v1, :cond_6

    .line 517
    .line 518
    move-object v2, v11

    .line 519
    :goto_7
    iget-object v3, v0, Lrkw;->e:Lrkx;

    .line 520
    .line 521
    iget-object v4, v3, Lrkr;->a:Lcom/google/android/libraries/inputmethod/stylus/education/StylusConstraintLayout;

    .line 522
    .line 523
    new-instance v5, Lrkv;

    .line 524
    .line 525
    invoke-direct {v5, v4, v3, v8}, Lrkv;-><init>(Lcom/google/android/libraries/inputmethod/stylus/education/StylusConstraintLayout;Lrkx;I)V

    .line 526
    .line 527
    .line 528
    invoke-virtual {v4, v5}, Lcom/google/android/libraries/inputmethod/stylus/education/StylusConstraintLayout;->d(Lrlh;)V

    .line 529
    .line 530
    .line 531
    iget-object v3, v3, Lrkr;->b:Landroid/widget/EditText;

    .line 532
    .line 533
    invoke-virtual {v3}, Landroid/widget/EditText;->getHeight()I

    .line 534
    .line 535
    .line 536
    move-result v3

    .line 537
    int-to-float v3, v3

    .line 538
    mul-float v3, v3, v16

    .line 539
    .line 540
    invoke-static {v3, v3, v8}, Lkwf;->T(FFZ)Lmqo;

    .line 541
    .line 542
    .line 543
    move-result-object v3

    .line 544
    invoke-virtual {v4, v3}, Lcom/google/android/libraries/inputmethod/stylus/education/StylusConstraintLayout;->c(Lmqo;)V

    .line 545
    .line 546
    .line 547
    iput-object v2, v0, Lrkw;->a:Ljava/lang/Object;

    .line 548
    .line 549
    iput-object v4, v0, Lrkw;->b:Ljava/lang/Object;

    .line 550
    .line 551
    const/16 v3, 0x8

    .line 552
    .line 553
    iput v3, v0, Lrkw;->d:I

    .line 554
    .line 555
    invoke-virtual {v4, v10, v0}, Lcom/google/android/libraries/inputmethod/stylus/education/StylusConstraintLayout;->a(Loxg;Lacvx;)Ljava/lang/Object;

    .line 556
    .line 557
    .line 558
    move-result-object v3

    .line 559
    if-eq v3, v1, :cond_6

    .line 560
    .line 561
    move-object v3, v2

    .line 562
    move-object v2, v4

    .line 563
    :goto_8
    iput-object v3, v0, Lrkw;->a:Ljava/lang/Object;

    .line 564
    .line 565
    iput-object v2, v0, Lrkw;->b:Ljava/lang/Object;

    .line 566
    .line 567
    const/16 v4, 0x9

    .line 568
    .line 569
    iput v4, v0, Lrkw;->d:I

    .line 570
    .line 571
    const-wide/16 v4, 0x1f4

    .line 572
    .line 573
    invoke-static {v4, v5, v0}, Lacyo;->aT(JLacvx;)Ljava/lang/Object;

    .line 574
    .line 575
    .line 576
    move-result-object v6

    .line 577
    if-eq v6, v1, :cond_6

    .line 578
    .line 579
    :goto_9
    invoke-virtual {v2}, Lcom/google/android/libraries/inputmethod/stylus/education/StylusConstraintLayout;->b()V

    .line 580
    .line 581
    .line 582
    iget-object v2, v0, Lrkw;->e:Lrkx;

    .line 583
    .line 584
    new-instance v4, Landroid/os/CancellationSignal;

    .line 585
    .line 586
    invoke-direct {v4}, Landroid/os/CancellationSignal;-><init>()V

    .line 587
    .line 588
    .line 589
    invoke-virtual {v2, v4}, Lrkx;->n(Landroid/os/CancellationSignal;)V

    .line 590
    .line 591
    .line 592
    if-eqz v3, :cond_4

    .line 593
    .line 594
    new-instance v4, Landroid/view/inputmethod/InsertModeGesture$Builder;

    .line 595
    .line 596
    invoke-direct {v4}, Landroid/view/inputmethod/InsertModeGesture$Builder;-><init>()V

    .line 597
    .line 598
    .line 599
    iget-object v5, v2, Lrkx;->e:Landroid/graphics/RectF;

    .line 600
    .line 601
    new-instance v6, Landroid/graphics/PointF;

    .line 602
    .line 603
    invoke-virtual {v2, v5}, Lrkr;->a(Landroid/graphics/RectF;)F

    .line 604
    .line 605
    .line 606
    move-result v7

    .line 607
    invoke-virtual {v5}, Landroid/graphics/RectF;->centerY()F

    .line 608
    .line 609
    .line 610
    move-result v5

    .line 611
    invoke-direct {v6, v7, v5}, Landroid/graphics/PointF;-><init>(FF)V

    .line 612
    .line 613
    .line 614
    invoke-static {v4, v6}, Laov$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/inputmethod/InsertModeGesture$Builder;Landroid/graphics/PointF;)Landroid/view/inputmethod/InsertModeGesture$Builder;

    .line 615
    .line 616
    .line 617
    move-result-object v4

    .line 618
    iget-object v2, v2, Lrkx;->j:Landroid/os/CancellationSignal;

    .line 619
    .line 620
    invoke-static {v2}, Lacyo;->c(Ljava/lang/Object;)V

    .line 621
    .line 622
    .line 623
    invoke-static {v4, v2}, Laov$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/inputmethod/InsertModeGesture$Builder;Landroid/os/CancellationSignal;)Landroid/view/inputmethod/InsertModeGesture$Builder;

    .line 624
    .line 625
    .line 626
    move-result-object v2

    .line 627
    invoke-static {v2}, Laov$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/inputmethod/InsertModeGesture$Builder;)Landroid/view/inputmethod/InsertModeGesture;

    .line 628
    .line 629
    .line 630
    move-result-object v2

    .line 631
    invoke-static {v3, v2, v10, v10}, Low$$ExternalSyntheticApiModelOutline1;->m(Landroid/view/inputmethod/InputConnection;Landroid/view/inputmethod/HandwritingGesture;Ljava/util/concurrent/Executor;Ljava/util/function/IntConsumer;)V

    .line 632
    .line 633
    .line 634
    :cond_4
    iput-object v10, v0, Lrkw;->a:Ljava/lang/Object;

    .line 635
    .line 636
    iput-object v10, v0, Lrkw;->b:Ljava/lang/Object;

    .line 637
    .line 638
    const/16 v2, 0xa

    .line 639
    .line 640
    iput v2, v0, Lrkw;->d:I

    .line 641
    .line 642
    const-wide/16 v4, 0x1f4

    .line 643
    .line 644
    invoke-static {v4, v5, v0}, Lacyo;->aT(JLacvx;)Ljava/lang/Object;

    .line 645
    .line 646
    .line 647
    move-result-object v2

    .line 648
    if-eq v2, v1, :cond_6

    .line 649
    .line 650
    :goto_a
    iget-object v0, v0, Lrkw;->e:Lrkx;

    .line 651
    .line 652
    iget-object v1, v0, Lrkx;->j:Landroid/os/CancellationSignal;

    .line 653
    .line 654
    if-eqz v1, :cond_5

    .line 655
    .line 656
    invoke-virtual {v1}, Landroid/os/CancellationSignal;->cancel()V

    .line 657
    .line 658
    .line 659
    :cond_5
    iget-object v1, v0, Lrkr;->b:Landroid/widget/EditText;

    .line 660
    .line 661
    invoke-virtual {v1, v9}, Landroid/widget/EditText;->setCursorVisible(Z)V

    .line 662
    .line 663
    .line 664
    invoke-virtual {v0, v1, v9}, Lrkr;->h(Landroid/widget/TextView;Z)V

    .line 665
    .line 666
    .line 667
    sget-object v1, Lactx;->a:Lactx;

    .line 668
    .line 669
    :cond_6
    return-object v1

    .line 670
    nop

    .line 671
    :pswitch_data_0
    .packed-switch 0x0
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

.method public final c(Ljava/lang/Object;Lacvx;)Lacvx;
    .locals 0

    .line 1
    new-instance p1, Lrkw;

    .line 2
    .line 3
    iget-object p0, p0, Lrkw;->e:Lrkx;

    .line 4
    .line 5
    invoke-direct {p1, p0, p2}, Lrkw;-><init>(Lrkx;Lacvx;)V

    .line 6
    .line 7
    .line 8
    return-object p1
.end method
