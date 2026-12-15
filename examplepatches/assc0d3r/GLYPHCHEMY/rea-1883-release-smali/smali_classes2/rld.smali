.class final Lrld;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxw;


# instance fields
.field private final synthetic $cid:I

.field a:Ljava/lang/Object;

.field b:I

.field final synthetic c:Lrkr;


# direct methods
.method public constructor <init>(Lrla;Lacvx;I)V
    .locals 0

    .line 1
    iput p3, p0, Lrld;->$cid:I

    .line 2
    .line 3
    iput-object p1, p0, Lrld;->c:Lrkr;

    .line 4
    .line 5
    const/4 p1, 0x2

    .line 6
    invoke-direct {p0, p1, p2}, Lacws;-><init>(ILacvx;)V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Lrlf;Lacvx;I)V
    .locals 0

    .line 10
    iput p3, p0, Lrld;->$cid:I

    iput-object p1, p0, Lrld;->c:Lrkr;

    const/4 p1, 0x2

    invoke-direct {p0, p1, p2}, Lacws;-><init>(ILacvx;)V

    return-void
.end method


# virtual methods
.method public final synthetic a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 1

    .line 1
    iget v0, p0, Lrld;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    check-cast p1, Ladci;

    .line 6
    .line 7
    check-cast p2, Lacvx;

    .line 8
    .line 9
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    sget-object p1, Lactx;->a:Lactx;

    .line 14
    .line 15
    check-cast p0, Lrld;

    .line 16
    .line 17
    invoke-virtual {p0, p1}, Lrld;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    goto :goto_0

    .line 22
    :cond_0
    check-cast p1, Ladci;

    .line 23
    .line 24
    check-cast p2, Lacvx;

    .line 25
    .line 26
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    sget-object p1, Lactx;->a:Lactx;

    .line 31
    .line 32
    check-cast p0, Lrld;

    .line 33
    .line 34
    invoke-virtual {p0, p1}, Lrld;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 35
    .line 36
    .line 37
    move-result-object p0

    .line 38
    :goto_0
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 18

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget v1, v0, Lrld;->$cid:I

    .line 4
    .line 5
    const-string v2, "spannedText"

    .line 6
    .line 7
    const/4 v3, 0x4

    .line 8
    const/4 v4, 0x3

    .line 9
    const/4 v5, 0x2

    .line 10
    const/4 v6, 0x0

    .line 11
    const/4 v7, 0x0

    .line 12
    const/4 v8, 0x1

    .line 13
    if-eqz v1, :cond_8

    .line 14
    .line 15
    sget-object v1, Lacwf;->a:Lacwf;

    .line 16
    .line 17
    iget v9, v0, Lrld;->b:I

    .line 18
    .line 19
    if-eqz v9, :cond_3

    .line 20
    .line 21
    if-eq v9, v8, :cond_2

    .line 22
    .line 23
    if-eq v9, v5, :cond_1

    .line 24
    .line 25
    if-eq v9, v4, :cond_0

    .line 26
    .line 27
    invoke-static/range {p1 .. p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 28
    .line 29
    .line 30
    goto/16 :goto_5

    .line 31
    .line 32
    :cond_0
    iget-object v4, v0, Lrld;->a:Ljava/lang/Object;

    .line 33
    .line 34
    invoke-static/range {p1 .. p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 35
    .line 36
    .line 37
    goto/16 :goto_3

    .line 38
    .line 39
    :cond_1
    iget-object v5, v0, Lrld;->a:Ljava/lang/Object;

    .line 40
    .line 41
    invoke-static/range {p1 .. p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 42
    .line 43
    .line 44
    goto/16 :goto_2

    .line 45
    .line 46
    :cond_2
    invoke-static/range {p1 .. p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 47
    .line 48
    .line 49
    goto :goto_0

    .line 50
    :cond_3
    invoke-static/range {p1 .. p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 51
    .line 52
    .line 53
    iget-object v9, v0, Lrld;->c:Lrkr;

    .line 54
    .line 55
    iget-object v10, v9, Lrkr;->a:Lcom/google/android/libraries/inputmethod/stylus/education/StylusConstraintLayout;

    .line 56
    .line 57
    invoke-virtual {v10}, Lcom/google/android/libraries/inputmethod/stylus/education/StylusConstraintLayout;->b()V

    .line 58
    .line 59
    .line 60
    iget-object v10, v9, Lrkr;->b:Landroid/widget/EditText;

    .line 61
    .line 62
    invoke-virtual {v9, v10, v6}, Lrkr;->h(Landroid/widget/TextView;Z)V

    .line 63
    .line 64
    .line 65
    invoke-virtual {v10, v6}, Landroid/widget/EditText;->setCursorVisible(Z)V

    .line 66
    .line 67
    .line 68
    move-object v11, v9

    .line 69
    check-cast v11, Lrla;

    .line 70
    .line 71
    iget-object v11, v11, Lrla;->e:Landroid/text/Spanned;

    .line 72
    .line 73
    if-nez v11, :cond_4

    .line 74
    .line 75
    invoke-static {v2}, Lacyo;->j(Ljava/lang/String;)V

    .line 76
    .line 77
    .line 78
    move-object v11, v7

    .line 79
    :cond_4
    invoke-virtual {v11}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 80
    .line 81
    .line 82
    move-result-object v11

    .line 83
    invoke-virtual {v10, v11}, Landroid/widget/EditText;->setText(Ljava/lang/CharSequence;)V

    .line 84
    .line 85
    .line 86
    iput v8, v0, Lrld;->b:I

    .line 87
    .line 88
    invoke-virtual {v9, v0}, Lrkr;->g(Lacvx;)Ljava/lang/Object;

    .line 89
    .line 90
    .line 91
    move-result-object v9

    .line 92
    if-eq v9, v1, :cond_10

    .line 93
    .line 94
    :goto_0
    iget-object v9, v0, Lrld;->c:Lrkr;

    .line 95
    .line 96
    iget-object v10, v9, Lrkr;->b:Landroid/widget/EditText;

    .line 97
    .line 98
    invoke-virtual {v10}, Landroid/widget/EditText;->getText()Landroid/text/Editable;

    .line 99
    .line 100
    .line 101
    move-result-object v11

    .line 102
    invoke-static {v11}, Lacyo;->c(Ljava/lang/Object;)V

    .line 103
    .line 104
    .line 105
    move-object v12, v9

    .line 106
    check-cast v12, Lrla;

    .line 107
    .line 108
    iget v13, v12, Lrla;->f:I

    .line 109
    .line 110
    invoke-interface {v11}, Landroid/text/Editable;->length()I

    .line 111
    .line 112
    .line 113
    move-result v14

    .line 114
    if-ge v13, v14, :cond_5

    .line 115
    .line 116
    iget v13, v12, Lrla;->f:I

    .line 117
    .line 118
    invoke-interface {v11, v13}, Landroid/text/Editable;->charAt(I)C

    .line 119
    .line 120
    .line 121
    move-result v13

    .line 122
    invoke-static {v13}, Lacyz;->f(C)Z

    .line 123
    .line 124
    .line 125
    move-result v13

    .line 126
    if-eqz v13, :cond_5

    .line 127
    .line 128
    iget v12, v12, Lrla;->f:I

    .line 129
    .line 130
    invoke-static {v10, v12}, Lkwf;->M(Landroid/widget/TextView;I)F

    .line 131
    .line 132
    .line 133
    move-result v12

    .line 134
    goto :goto_1

    .line 135
    :cond_5
    iget v12, v12, Lrla;->f:I

    .line 136
    .line 137
    invoke-static {v10, v12}, Lkwf;->N(Landroid/widget/TextView;I)F

    .line 138
    .line 139
    .line 140
    move-result v12

    .line 141
    :goto_1
    move v13, v12

    .line 142
    iget-object v9, v9, Lrkr;->a:Lcom/google/android/libraries/inputmethod/stylus/education/StylusConstraintLayout;

    .line 143
    .line 144
    new-instance v12, Lmqm;

    .line 145
    .line 146
    const-wide/16 v15, 0x0

    .line 147
    .line 148
    const/16 v17, 0x0

    .line 149
    .line 150
    const/4 v14, 0x0

    .line 151
    invoke-direct/range {v12 .. v17}, Lmqm;-><init>(FFJF)V

    .line 152
    .line 153
    .line 154
    const v13, 0x3f19999a    # 0.6f

    .line 155
    .line 156
    .line 157
    invoke-virtual {v9, v10, v12, v13, v6}, Lcom/google/android/libraries/inputmethod/stylus/education/StylusConstraintLayout;->e(Landroid/view/View;Lmqm;FZ)V

    .line 158
    .line 159
    .line 160
    iput-object v11, v0, Lrld;->a:Ljava/lang/Object;

    .line 161
    .line 162
    iput v5, v0, Lrld;->b:I

    .line 163
    .line 164
    invoke-virtual {v9, v7, v0}, Lcom/google/android/libraries/inputmethod/stylus/education/StylusConstraintLayout;->a(Loxg;Lacvx;)Ljava/lang/Object;

    .line 165
    .line 166
    .line 167
    move-result-object v5

    .line 168
    if-eq v5, v1, :cond_10

    .line 169
    .line 170
    move-object v5, v11

    .line 171
    :goto_2
    iput-object v5, v0, Lrld;->a:Ljava/lang/Object;

    .line 172
    .line 173
    iput v4, v0, Lrld;->b:I

    .line 174
    .line 175
    const-wide/16 v9, 0x12c

    .line 176
    .line 177
    invoke-static {v9, v10, v0}, Lacyo;->aT(JLacvx;)Ljava/lang/Object;

    .line 178
    .line 179
    .line 180
    move-result-object v4

    .line 181
    if-eq v4, v1, :cond_10

    .line 182
    .line 183
    move-object v4, v5

    .line 184
    :goto_3
    iget-object v5, v0, Lrld;->c:Lrkr;

    .line 185
    .line 186
    iget-object v6, v5, Lrkr;->a:Lcom/google/android/libraries/inputmethod/stylus/education/StylusConstraintLayout;

    .line 187
    .line 188
    invoke-virtual {v6}, Lcom/google/android/libraries/inputmethod/stylus/education/StylusConstraintLayout;->b()V

    .line 189
    .line 190
    .line 191
    check-cast v5, Lrla;

    .line 192
    .line 193
    iget v5, v5, Lrla;->f:I

    .line 194
    .line 195
    :goto_4
    invoke-interface {v4}, Landroid/text/Editable;->length()I

    .line 196
    .line 197
    .line 198
    move-result v6

    .line 199
    if-ge v5, v6, :cond_6

    .line 200
    .line 201
    invoke-interface {v4, v5}, Landroid/text/Editable;->charAt(I)C

    .line 202
    .line 203
    .line 204
    move-result v6

    .line 205
    invoke-static {v6}, Lacyz;->f(C)Z

    .line 206
    .line 207
    .line 208
    move-result v6

    .line 209
    if-eqz v6, :cond_6

    .line 210
    .line 211
    add-int/lit8 v5, v5, 0x1

    .line 212
    .line 213
    goto :goto_4

    .line 214
    :cond_6
    const-string v6, "\n"

    .line 215
    .line 216
    invoke-interface {v4, v5, v6}, Landroid/text/Editable;->insert(ILjava/lang/CharSequence;)Landroid/text/Editable;

    .line 217
    .line 218
    .line 219
    iput-object v7, v0, Lrld;->a:Ljava/lang/Object;

    .line 220
    .line 221
    iput v3, v0, Lrld;->b:I

    .line 222
    .line 223
    const-wide/16 v3, 0x3e8

    .line 224
    .line 225
    invoke-static {v3, v4, v0}, Lacyo;->aT(JLacvx;)Ljava/lang/Object;

    .line 226
    .line 227
    .line 228
    move-result-object v3

    .line 229
    if-eq v3, v1, :cond_10

    .line 230
    .line 231
    :goto_5
    iget-object v0, v0, Lrld;->c:Lrkr;

    .line 232
    .line 233
    move-object v1, v0

    .line 234
    check-cast v1, Lrla;

    .line 235
    .line 236
    iget-object v1, v1, Lrla;->e:Landroid/text/Spanned;

    .line 237
    .line 238
    if-nez v1, :cond_7

    .line 239
    .line 240
    invoke-static {v2}, Lacyo;->j(Ljava/lang/String;)V

    .line 241
    .line 242
    .line 243
    goto :goto_6

    .line 244
    :cond_7
    move-object v7, v1

    .line 245
    :goto_6
    iget-object v1, v0, Lrkr;->b:Landroid/widget/EditText;

    .line 246
    .line 247
    invoke-virtual {v7}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 248
    .line 249
    .line 250
    move-result-object v2

    .line 251
    invoke-virtual {v1, v2}, Landroid/widget/EditText;->setText(Ljava/lang/CharSequence;)V

    .line 252
    .line 253
    .line 254
    invoke-static {v1}, Lkwf;->R(Landroid/widget/EditText;)V

    .line 255
    .line 256
    .line 257
    invoke-virtual {v1, v8}, Landroid/widget/EditText;->setCursorVisible(Z)V

    .line 258
    .line 259
    .line 260
    invoke-virtual {v0, v1, v8}, Lrkr;->h(Landroid/widget/TextView;Z)V

    .line 261
    .line 262
    .line 263
    sget-object v1, Lactx;->a:Lactx;

    .line 264
    .line 265
    return-object v1

    .line 266
    :cond_8
    sget-object v1, Lacwf;->a:Lacwf;

    .line 267
    .line 268
    iget v9, v0, Lrld;->b:I

    .line 269
    .line 270
    const-wide/16 v10, 0x64

    .line 271
    .line 272
    if-eqz v9, :cond_d

    .line 273
    .line 274
    if-eq v9, v8, :cond_c

    .line 275
    .line 276
    if-eq v9, v5, :cond_b

    .line 277
    .line 278
    if-eq v9, v4, :cond_a

    .line 279
    .line 280
    if-eq v9, v3, :cond_9

    .line 281
    .line 282
    invoke-static/range {p1 .. p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 283
    .line 284
    .line 285
    goto/16 :goto_b

    .line 286
    .line 287
    :cond_9
    iget-object v2, v0, Lrld;->a:Ljava/lang/Object;

    .line 288
    .line 289
    invoke-static/range {p1 .. p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 290
    .line 291
    .line 292
    goto/16 :goto_a

    .line 293
    .line 294
    :cond_a
    iget-object v2, v0, Lrld;->a:Ljava/lang/Object;

    .line 295
    .line 296
    invoke-static/range {p1 .. p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 297
    .line 298
    .line 299
    goto :goto_9

    .line 300
    :cond_b
    iget-object v2, v0, Lrld;->a:Ljava/lang/Object;

    .line 301
    .line 302
    invoke-static/range {p1 .. p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 303
    .line 304
    .line 305
    goto :goto_8

    .line 306
    :cond_c
    invoke-static/range {p1 .. p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 307
    .line 308
    .line 309
    goto :goto_7

    .line 310
    :cond_d
    invoke-static/range {p1 .. p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 311
    .line 312
    .line 313
    iget-object v9, v0, Lrld;->c:Lrkr;

    .line 314
    .line 315
    iget-object v12, v9, Lrkr;->a:Lcom/google/android/libraries/inputmethod/stylus/education/StylusConstraintLayout;

    .line 316
    .line 317
    invoke-virtual {v12}, Lcom/google/android/libraries/inputmethod/stylus/education/StylusConstraintLayout;->b()V

    .line 318
    .line 319
    .line 320
    iget-object v12, v9, Lrkr;->b:Landroid/widget/EditText;

    .line 321
    .line 322
    invoke-virtual {v9, v12, v6}, Lrkr;->h(Landroid/widget/TextView;Z)V

    .line 323
    .line 324
    .line 325
    invoke-virtual {v12, v6}, Landroid/widget/EditText;->setCursorVisible(Z)V

    .line 326
    .line 327
    .line 328
    check-cast v9, Lrlf;

    .line 329
    .line 330
    iget-object v6, v9, Lrlf;->h:Landroid/text/Spanned;

    .line 331
    .line 332
    if-nez v6, :cond_e

    .line 333
    .line 334
    invoke-static {v2}, Lacyo;->j(Ljava/lang/String;)V

    .line 335
    .line 336
    .line 337
    move-object v6, v7

    .line 338
    :cond_e
    invoke-virtual {v6}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 339
    .line 340
    .line 341
    move-result-object v2

    .line 342
    invoke-virtual {v12, v2}, Landroid/widget/EditText;->setText(Ljava/lang/CharSequence;)V

    .line 343
    .line 344
    .line 345
    iput v8, v0, Lrld;->b:I

    .line 346
    .line 347
    const-wide/16 v12, 0xc8

    .line 348
    .line 349
    invoke-static {v12, v13, v0}, Lacyo;->aT(JLacvx;)Ljava/lang/Object;

    .line 350
    .line 351
    .line 352
    move-result-object v2

    .line 353
    if-eq v2, v1, :cond_10

    .line 354
    .line 355
    :goto_7
    iget-object v2, v0, Lrld;->c:Lrkr;

    .line 356
    .line 357
    invoke-virtual {v2}, Lrkr;->e()Landroid/view/inputmethod/InputConnection;

    .line 358
    .line 359
    .line 360
    move-result-object v6

    .line 361
    new-instance v9, Lrlc;

    .line 362
    .line 363
    move-object v12, v2

    .line 364
    check-cast v12, Lrlf;

    .line 365
    .line 366
    invoke-direct {v9, v12, v6}, Lrlc;-><init>(Lrlf;Landroid/view/inputmethod/InputConnection;)V

    .line 367
    .line 368
    .line 369
    iput-object v6, v0, Lrld;->a:Ljava/lang/Object;

    .line 370
    .line 371
    iput v5, v0, Lrld;->b:I

    .line 372
    .line 373
    iget-object v2, v2, Lrkr;->a:Lcom/google/android/libraries/inputmethod/stylus/education/StylusConstraintLayout;

    .line 374
    .line 375
    invoke-virtual {v2, v9, v0}, Lcom/google/android/libraries/inputmethod/stylus/education/StylusConstraintLayout;->a(Loxg;Lacvx;)Ljava/lang/Object;

    .line 376
    .line 377
    .line 378
    move-result-object v2

    .line 379
    if-eq v2, v1, :cond_10

    .line 380
    .line 381
    move-object v2, v6

    .line 382
    :goto_8
    iput-object v2, v0, Lrld;->a:Ljava/lang/Object;

    .line 383
    .line 384
    iput v4, v0, Lrld;->b:I

    .line 385
    .line 386
    invoke-static {v10, v11, v0}, Lacyo;->aT(JLacvx;)Ljava/lang/Object;

    .line 387
    .line 388
    .line 389
    move-result-object v4

    .line 390
    if-eq v4, v1, :cond_10

    .line 391
    .line 392
    :goto_9
    iget-object v4, v0, Lrld;->c:Lrkr;

    .line 393
    .line 394
    iget-object v4, v4, Lrkr;->a:Lcom/google/android/libraries/inputmethod/stylus/education/StylusConstraintLayout;

    .line 395
    .line 396
    invoke-virtual {v4}, Lcom/google/android/libraries/inputmethod/stylus/education/StylusConstraintLayout;->b()V

    .line 397
    .line 398
    .line 399
    iput-object v2, v0, Lrld;->a:Ljava/lang/Object;

    .line 400
    .line 401
    iput v3, v0, Lrld;->b:I

    .line 402
    .line 403
    invoke-static {v10, v11, v0}, Lacyo;->aT(JLacvx;)Ljava/lang/Object;

    .line 404
    .line 405
    .line 406
    move-result-object v3

    .line 407
    if-eq v3, v1, :cond_10

    .line 408
    .line 409
    :goto_a
    if-eqz v2, :cond_f

    .line 410
    .line 411
    iget-object v3, v0, Lrld;->c:Lrkr;

    .line 412
    .line 413
    check-cast v3, Lrlf;

    .line 414
    .line 415
    iget-object v3, v3, Lrlf;->g:Landroid/graphics/RectF;

    .line 416
    .line 417
    invoke-static {v3}, Lrlf;->n(Landroid/graphics/RectF;)Landroid/view/inputmethod/SelectGesture;

    .line 418
    .line 419
    .line 420
    move-result-object v3

    .line 421
    invoke-static {v2, v3, v7, v7}, Low$$ExternalSyntheticApiModelOutline1;->m(Landroid/view/inputmethod/InputConnection;Landroid/view/inputmethod/HandwritingGesture;Ljava/util/concurrent/Executor;Ljava/util/function/IntConsumer;)V

    .line 422
    .line 423
    .line 424
    :cond_f
    iput-object v7, v0, Lrld;->a:Ljava/lang/Object;

    .line 425
    .line 426
    const/4 v2, 0x5

    .line 427
    iput v2, v0, Lrld;->b:I

    .line 428
    .line 429
    const-wide/16 v2, 0x7d0

    .line 430
    .line 431
    invoke-static {v2, v3, v0}, Lacyo;->aT(JLacvx;)Ljava/lang/Object;

    .line 432
    .line 433
    .line 434
    move-result-object v2

    .line 435
    if-eq v2, v1, :cond_10

    .line 436
    .line 437
    :goto_b
    iget-object v0, v0, Lrld;->c:Lrkr;

    .line 438
    .line 439
    iget-object v1, v0, Lrkr;->b:Landroid/widget/EditText;

    .line 440
    .line 441
    invoke-static {v1}, Lkwf;->R(Landroid/widget/EditText;)V

    .line 442
    .line 443
    .line 444
    invoke-virtual {v1, v8}, Landroid/widget/EditText;->setCursorVisible(Z)V

    .line 445
    .line 446
    .line 447
    invoke-virtual {v0, v1, v8}, Lrkr;->h(Landroid/widget/TextView;Z)V

    .line 448
    .line 449
    .line 450
    sget-object v1, Lactx;->a:Lactx;

    .line 451
    .line 452
    :cond_10
    return-object v1
.end method

.method public final c(Ljava/lang/Object;Lacvx;)Lacvx;
    .locals 1

    .line 1
    iget p1, p0, Lrld;->$cid:I

    .line 2
    .line 3
    iget-object p0, p0, Lrld;->c:Lrkr;

    .line 4
    .line 5
    if-eqz p1, :cond_0

    .line 6
    .line 7
    new-instance p1, Lrld;

    .line 8
    .line 9
    check-cast p0, Lrla;

    .line 10
    .line 11
    const/4 v0, 0x1

    .line 12
    invoke-direct {p1, p0, p2, v0}, Lrld;-><init>(Lrla;Lacvx;I)V

    .line 13
    .line 14
    .line 15
    goto :goto_0

    .line 16
    :cond_0
    new-instance p1, Lrld;

    .line 17
    .line 18
    check-cast p0, Lrlf;

    .line 19
    .line 20
    const/4 v0, 0x0

    .line 21
    invoke-direct {p1, p0, p2, v0}, Lrld;-><init>(Lrlf;Lacvx;I)V

    .line 22
    .line 23
    .line 24
    :goto_0
    return-object p1
.end method
