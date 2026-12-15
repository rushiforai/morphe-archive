.class public final Lftn;
.super Lqxi;
.source "PG"


# instance fields
.field public a:Lfqz;

.field public b:I

.field public c:Landroid/view/View;

.field public d:I

.field public e:I

.field public f:I

.field public g:Landroid/animation/Animator;

.field public h:Landroid/animation/AnimatorSet;

.field public i:Landroid/animation/AnimatorSet;

.field public j:J

.field public k:J

.field public final l:Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;

.field private final m:I

.field private final n:I


# direct methods
.method public constructor <init>(Landroid/content/Context;Lqxf;Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;IILmrd;)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2, p6}, Lqxi;-><init>(Landroid/content/Context;Lqxf;Lmrd;)V

    .line 2
    .line 3
    .line 4
    const-wide/16 p1, 0x0

    .line 5
    .line 6
    iput-wide p1, p0, Lftn;->j:J

    .line 7
    .line 8
    iput-wide p1, p0, Lftn;->k:J

    .line 9
    .line 10
    iput-object p3, p0, Lftn;->l:Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;

    .line 11
    .line 12
    iput p4, p0, Lftn;->m:I

    .line 13
    .line 14
    iput p5, p0, Lftn;->n:I

    .line 15
    .line 16
    return-void
.end method

.method private final d()V
    .locals 1

    .line 1
    iget-object v0, p0, Lftn;->i:Landroid/animation/AnimatorSet;

    .line 2
    .line 3
    invoke-static {v0}, Lftn;->h(Landroid/animation/Animator;)V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Lftn;->h:Landroid/animation/AnimatorSet;

    .line 7
    .line 8
    invoke-static {v0}, Lftn;->h(Landroid/animation/Animator;)V

    .line 9
    .line 10
    .line 11
    iget-object v0, p0, Lftn;->g:Landroid/animation/Animator;

    .line 12
    .line 13
    invoke-static {v0}, Lftn;->h(Landroid/animation/Animator;)V

    .line 14
    .line 15
    .line 16
    const/4 v0, 0x0

    .line 17
    iput-object v0, p0, Lftn;->i:Landroid/animation/AnimatorSet;

    .line 18
    .line 19
    iput-object v0, p0, Lftn;->h:Landroid/animation/AnimatorSet;

    .line 20
    .line 21
    iput-object v0, p0, Lftn;->g:Landroid/animation/Animator;

    .line 22
    .line 23
    return-void
.end method

.method private static h(Landroid/animation/Animator;)V
    .locals 1

    .line 1
    if-eqz p0, :cond_0

    .line 2
    .line 3
    invoke-virtual {p0}, Landroid/animation/Animator;->isRunning()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    invoke-virtual {p0}, Landroid/animation/Animator;->end()V

    .line 10
    .line 11
    .line 12
    :cond_0
    return-void
.end method

.method private final i()Z
    .locals 2

    .line 1
    iget v0, p0, Lftn;->e:I

    .line 2
    .line 3
    iget p0, p0, Lftn;->d:I

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    add-int/2addr p0, v1

    .line 7
    div-int/lit8 p0, p0, 0x2

    .line 8
    .line 9
    if-ge v0, p0, :cond_0

    .line 10
    .line 11
    const/4 v1, 0x0

    .line 12
    :cond_0
    return v1
.end method


# virtual methods
.method public final a()I
    .locals 0

    .line 1
    const p0, 0x7f140d09

    .line 2
    .line 3
    .line 4
    return p0
.end method

.method protected final b(Landroid/view/View;)Landroid/view/View;
    .locals 13

    .line 1
    invoke-direct {p0}, Lftn;->i()Z

    .line 2
    .line 3
    .line 4
    move-result p1

    .line 5
    const/4 v0, 0x1

    .line 6
    if-eq v0, p1, :cond_0

    .line 7
    .line 8
    const p1, 0x7f0e0183

    .line 9
    .line 10
    .line 11
    goto :goto_0

    .line 12
    :cond_0
    const p1, 0x7f0e0186

    .line 13
    .line 14
    .line 15
    :goto_0
    iget v1, p0, Lftn;->n:I

    .line 16
    .line 17
    iget-object v2, p0, Lftn;->p:Landroid/content/Context;

    .line 18
    .line 19
    iget-object v3, p0, Lftn;->r:Lqxf;

    .line 20
    .line 21
    invoke-interface {v3, v2, p1}, Lqxf;->d(Landroid/content/Context;I)Landroid/view/View;

    .line 22
    .line 23
    .line 24
    move-result-object p1

    .line 25
    iget v3, p0, Lftn;->f:I

    .line 26
    .line 27
    iget v4, p0, Lftn;->m:I

    .line 28
    .line 29
    const/4 v5, 0x0

    .line 30
    invoke-virtual {p1, v4, v3, v1, v5}, Landroid/view/View;->setPadding(IIII)V

    .line 31
    .line 32
    .line 33
    sget-object v1, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 34
    .line 35
    const v3, 0x7f0b0699

    .line 36
    .line 37
    .line 38
    invoke-virtual {p1, v3, v1}, Landroid/view/View;->setTag(ILjava/lang/Object;)V

    .line 39
    .line 40
    .line 41
    const v4, 0x7f0b069a

    .line 42
    .line 43
    .line 44
    invoke-virtual {p1, v4, v1}, Landroid/view/View;->setTag(ILjava/lang/Object;)V

    .line 45
    .line 46
    .line 47
    new-instance v4, Lfmp;

    .line 48
    .line 49
    const/4 v6, 0x2

    .line 50
    invoke-direct {v4, p0, v6}, Lfmp;-><init>(Lftn;I)V

    .line 51
    .line 52
    .line 53
    iput-object v4, p0, Lqxi;->v:Lqxg;

    .line 54
    .line 55
    const v4, 0x7f0b0416

    .line 56
    .line 57
    .line 58
    invoke-virtual {p1, v4}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 59
    .line 60
    .line 61
    move-result-object v4

    .line 62
    invoke-virtual {v4, v0}, Landroid/view/View;->setClickable(Z)V

    .line 63
    .line 64
    .line 65
    new-instance v6, Lfnf;

    .line 66
    .line 67
    const/4 v7, 0x7

    .line 68
    invoke-direct {v6, p0, v7}, Lfnf;-><init>(Ljava/lang/Object;I)V

    .line 69
    .line 70
    .line 71
    invoke-virtual {v4, v6}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 72
    .line 73
    .line 74
    invoke-virtual {v4, v3, v1}, Landroid/view/View;->setTag(ILjava/lang/Object;)V

    .line 75
    .line 76
    .line 77
    const v1, 0x7f0b0406

    .line 78
    .line 79
    .line 80
    invoke-virtual {p1, v1}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 81
    .line 82
    .line 83
    move-result-object v1

    .line 84
    invoke-virtual {v1}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 85
    .line 86
    .line 87
    move-result-object v3

    .line 88
    check-cast v3, Landroid/view/ViewGroup$MarginLayoutParams;

    .line 89
    .line 90
    if-eqz v3, :cond_2

    .line 91
    .line 92
    iget-object v4, p0, Lftn;->c:Landroid/view/View;

    .line 93
    .line 94
    if-eqz v4, :cond_2

    .line 95
    .line 96
    invoke-virtual {v4}, Landroid/view/View;->getWidth()I

    .line 97
    .line 98
    .line 99
    move-result v4

    .line 100
    invoke-direct {p0}, Lftn;->i()Z

    .line 101
    .line 102
    .line 103
    move-result v6

    .line 104
    if-eqz v6, :cond_1

    .line 105
    .line 106
    iget v6, p0, Lftn;->d:I

    .line 107
    .line 108
    add-int/lit8 v6, v6, -0x1

    .line 109
    .line 110
    iget v7, p0, Lftn;->e:I

    .line 111
    .line 112
    sub-int/2addr v6, v7

    .line 113
    mul-int/2addr v4, v6

    .line 114
    invoke-virtual {v3, v4}, Landroid/view/ViewGroup$MarginLayoutParams;->setMarginEnd(I)V

    .line 115
    .line 116
    .line 117
    goto :goto_1

    .line 118
    :cond_1
    iget v6, p0, Lftn;->e:I

    .line 119
    .line 120
    mul-int/2addr v4, v6

    .line 121
    invoke-virtual {v3, v4}, Landroid/view/ViewGroup$MarginLayoutParams;->setMarginStart(I)V

    .line 122
    .line 123
    .line 124
    :goto_1
    invoke-virtual {v1, v3}, Landroid/view/View;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 125
    .line 126
    .line 127
    :cond_2
    iget-object v1, p0, Lftn;->a:Lfqz;

    .line 128
    .line 129
    invoke-virtual {v1}, Lfqz;->d()I

    .line 130
    .line 131
    .line 132
    move-result v1

    .line 133
    if-eqz v1, :cond_3

    .line 134
    .line 135
    iget-object v1, p0, Lftn;->a:Lfqz;

    .line 136
    .line 137
    invoke-virtual {v1}, Lfqz;->b()I

    .line 138
    .line 139
    .line 140
    move-result v1

    .line 141
    if-eqz v1, :cond_3

    .line 142
    .line 143
    iget-object v1, p0, Lftn;->a:Lfqz;

    .line 144
    .line 145
    invoke-virtual {v1}, Lfqz;->c()I

    .line 146
    .line 147
    .line 148
    move-result v1

    .line 149
    if-eqz v1, :cond_3

    .line 150
    .line 151
    move v1, v0

    .line 152
    goto :goto_2

    .line 153
    :cond_3
    move v1, v5

    .line 154
    :goto_2
    invoke-virtual {p1}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 155
    .line 156
    .line 157
    move-result-object v3

    .line 158
    invoke-static {v3}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 159
    .line 160
    .line 161
    move-result-object v3

    .line 162
    const v4, 0x7f0b0413

    .line 163
    .line 164
    .line 165
    invoke-virtual {p1, v4}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 166
    .line 167
    .line 168
    move-result-object v4

    .line 169
    const v6, 0x7f0b0414

    .line 170
    .line 171
    .line 172
    invoke-virtual {p1, v6}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 173
    .line 174
    .line 175
    move-result-object v6

    .line 176
    const-wide/16 v7, 0x0

    .line 177
    .line 178
    const-string v9, "entity_notice_shown_count"

    .line 179
    .line 180
    invoke-virtual {v3, v9, v7, v8}, Lcgm;->c(Ljava/lang/String;J)J

    .line 181
    .line 182
    .line 183
    move-result-wide v7

    .line 184
    const/16 v10, 0x8

    .line 185
    .line 186
    if-eqz v1, :cond_5

    .line 187
    .line 188
    const-wide/16 v11, 0x3

    .line 189
    .line 190
    cmp-long v11, v7, v11

    .line 191
    .line 192
    if-gez v11, :cond_5

    .line 193
    .line 194
    invoke-virtual {v4, v5}, Landroid/view/View;->setVisibility(I)V

    .line 195
    .line 196
    .line 197
    invoke-virtual {v6, v10}, Landroid/view/View;->setVisibility(I)V

    .line 198
    .line 199
    .line 200
    const v6, 0x7f0b040c

    .line 201
    .line 202
    .line 203
    invoke-virtual {v4, v6}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 204
    .line 205
    .line 206
    move-result-object v6

    .line 207
    check-cast v6, Landroid/widget/TextView;

    .line 208
    .line 209
    if-eqz v6, :cond_4

    .line 210
    .line 211
    invoke-static {}, Landroid/text/method/ScrollingMovementMethod;->getInstance()Landroid/text/method/MovementMethod;

    .line 212
    .line 213
    .line 214
    move-result-object v11

    .line 215
    invoke-virtual {v6, v11}, Landroid/widget/TextView;->setMovementMethod(Landroid/text/method/MovementMethod;)V

    .line 216
    .line 217
    .line 218
    :cond_4
    const-wide/16 v11, 0x1

    .line 219
    .line 220
    add-long/2addr v7, v11

    .line 221
    invoke-virtual {v3, v9, v7, v8}, Lcgm;->h(Ljava/lang/String;J)V

    .line 222
    .line 223
    .line 224
    goto :goto_3

    .line 225
    :cond_5
    invoke-virtual {v4, v10}, Landroid/view/View;->setVisibility(I)V

    .line 226
    .line 227
    .line 228
    invoke-virtual {v6, v5}, Landroid/view/View;->setVisibility(I)V

    .line 229
    .line 230
    .line 231
    move-object v4, v6

    .line 232
    :goto_3
    const v3, 0x7f0b0412

    .line 233
    .line 234
    .line 235
    invoke-virtual {v4, v3}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 236
    .line 237
    .line 238
    move-result-object v3

    .line 239
    check-cast v3, Landroid/widget/TextView;

    .line 240
    .line 241
    invoke-static {}, Landroid/text/method/ScrollingMovementMethod;->getInstance()Landroid/text/method/MovementMethod;

    .line 242
    .line 243
    .line 244
    move-result-object v6

    .line 245
    invoke-virtual {v3, v6}, Landroid/widget/TextView;->setMovementMethod(Landroid/text/method/MovementMethod;)V

    .line 246
    .line 247
    .line 248
    invoke-virtual {v3, v5}, Landroid/widget/TextView;->setClickable(Z)V

    .line 249
    .line 250
    .line 251
    invoke-virtual {v3, v5}, Landroid/widget/TextView;->setLongClickable(Z)V

    .line 252
    .line 253
    .line 254
    iget-object v6, p0, Lftn;->a:Lfqz;

    .line 255
    .line 256
    invoke-virtual {v6}, Lfqz;->o()Z

    .line 257
    .line 258
    .line 259
    move-result v6

    .line 260
    iget-object v7, p0, Lftn;->a:Lfqz;

    .line 261
    .line 262
    if-eqz v6, :cond_6

    .line 263
    .line 264
    invoke-virtual {v7}, Lfqz;->f()I

    .line 265
    .line 266
    .line 267
    move-result v0

    .line 268
    invoke-virtual {v3, v0}, Landroid/widget/TextView;->setText(I)V

    .line 269
    .line 270
    .line 271
    iget-object v0, p0, Lftn;->a:Lfqz;

    .line 272
    .line 273
    invoke-virtual {v3}, Landroid/widget/TextView;->getText()Ljava/lang/CharSequence;

    .line 274
    .line 275
    .line 276
    move-result-object v1

    .line 277
    iput-object v1, v0, Lfqz;->f:Ljava/lang/CharSequence;

    .line 278
    .line 279
    goto/16 :goto_4

    .line 280
    .line 281
    :cond_6
    invoke-virtual {v7}, Lfqz;->i()Ljava/lang/String;

    .line 282
    .line 283
    .line 284
    move-result-object v6

    .line 285
    invoke-static {v6}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 286
    .line 287
    .line 288
    move-result v7

    .line 289
    if-nez v7, :cond_7

    .line 290
    .line 291
    invoke-virtual {v3, v6}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 292
    .line 293
    .line 294
    if-eqz v1, :cond_8

    .line 295
    .line 296
    const v0, 0x7f0b040b

    .line 297
    .line 298
    .line 299
    invoke-virtual {v4, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 300
    .line 301
    .line 302
    move-result-object v0

    .line 303
    check-cast v0, Landroid/widget/ImageView;

    .line 304
    .line 305
    iget-object v1, p0, Lftn;->a:Lfqz;

    .line 306
    .line 307
    invoke-virtual {v1}, Lfqz;->b()I

    .line 308
    .line 309
    .line 310
    move-result v1

    .line 311
    invoke-virtual {v2, v1}, Landroid/content/Context;->getDrawable(I)Landroid/graphics/drawable/Drawable;

    .line 312
    .line 313
    .line 314
    move-result-object v1

    .line 315
    invoke-virtual {v0, v1}, Landroid/widget/ImageView;->setImageDrawable(Landroid/graphics/drawable/Drawable;)V

    .line 316
    .line 317
    .line 318
    const v0, 0x7f0b040d

    .line 319
    .line 320
    .line 321
    invoke-virtual {v4, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 322
    .line 323
    .line 324
    move-result-object v0

    .line 325
    check-cast v0, Landroid/widget/TextView;

    .line 326
    .line 327
    iget-object v1, p0, Lftn;->a:Lfqz;

    .line 328
    .line 329
    invoke-virtual {v1}, Lfqz;->c()I

    .line 330
    .line 331
    .line 332
    move-result v1

    .line 333
    invoke-virtual {v2, v1}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 334
    .line 335
    .line 336
    move-result-object v1

    .line 337
    invoke-virtual {v0, v1}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 338
    .line 339
    .line 340
    invoke-virtual {v0, v1}, Landroid/widget/TextView;->setContentDescription(Ljava/lang/CharSequence;)V

    .line 341
    .line 342
    .line 343
    const v0, 0x7f0b040e

    .line 344
    .line 345
    .line 346
    invoke-virtual {v4, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 347
    .line 348
    .line 349
    move-result-object v0

    .line 350
    invoke-virtual {v0, v5}, Landroid/view/View;->setVisibility(I)V

    .line 351
    .line 352
    .line 353
    goto :goto_4

    .line 354
    :cond_7
    iget-object v1, p0, Lftn;->a:Lfqz;

    .line 355
    .line 356
    invoke-virtual {v1}, Lfqz;->j()Ljava/lang/String;

    .line 357
    .line 358
    .line 359
    move-result-object v1

    .line 360
    const v3, 0x7f0b040f

    .line 361
    .line 362
    .line 363
    invoke-virtual {p1, v3}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 364
    .line 365
    .line 366
    move-result-object v3

    .line 367
    check-cast v3, Landroid/widget/ImageView;

    .line 368
    .line 369
    invoke-static {v2}, Lowi;->b(Landroid/content/Context;)Lduw;

    .line 370
    .line 371
    .line 372
    move-result-object v6

    .line 373
    invoke-virtual {v6, v1}, Lduw;->i(Ljava/lang/String;)Ldut;

    .line 374
    .line 375
    .line 376
    move-result-object v1

    .line 377
    invoke-virtual {v1, v3}, Ldut;->r(Landroid/widget/ImageView;)V

    .line 378
    .line 379
    .line 380
    new-instance v1, Lfto;

    .line 381
    .line 382
    const v6, 0x7f040073

    .line 383
    .line 384
    .line 385
    invoke-static {v2, v6, v5}, Lslw;->g(Landroid/content/Context;II)I

    .line 386
    .line 387
    .line 388
    move-result v2

    .line 389
    invoke-direct {v1, v2}, Lfto;-><init>(I)V

    .line 390
    .line 391
    .line 392
    invoke-virtual {v3, v1}, Landroid/widget/ImageView;->setOutlineProvider(Landroid/view/ViewOutlineProvider;)V

    .line 393
    .line 394
    .line 395
    invoke-virtual {v3, v0}, Landroid/widget/ImageView;->setClipToOutline(Z)V

    .line 396
    .line 397
    .line 398
    new-instance v0, Lfep;

    .line 399
    .line 400
    const/4 v1, 0x5

    .line 401
    invoke-direct {v0, v1}, Lfep;-><init>(I)V

    .line 402
    .line 403
    .line 404
    invoke-virtual {v3, v0}, Landroid/widget/ImageView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 405
    .line 406
    .line 407
    iget-object v0, p0, Lftn;->l:Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;

    .line 408
    .line 409
    iget-object v1, p0, Lftn;->a:Lfqz;

    .line 410
    .line 411
    iget-object v1, v1, Lfqz;->e:Lj$/time/Instant;

    .line 412
    .line 413
    const v2, 0x7f1404e7

    .line 414
    .line 415
    .line 416
    invoke-virtual {v0, v1, v2}, Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;->z(Lj$/time/Instant;I)Ljava/lang/CharSequence;

    .line 417
    .line 418
    .line 419
    move-result-object v0

    .line 420
    invoke-virtual {v3, v0}, Landroid/widget/ImageView;->setContentDescription(Ljava/lang/CharSequence;)V

    .line 421
    .line 422
    .line 423
    invoke-virtual {v3, v5}, Landroid/widget/ImageView;->setVisibility(I)V

    .line 424
    .line 425
    .line 426
    const/4 v0, 0x4

    .line 427
    invoke-virtual {v4, v0}, Landroid/view/View;->setVisibility(I)V

    .line 428
    .line 429
    .line 430
    :cond_8
    :goto_4
    const v0, 0x7f0b0410

    .line 431
    .line 432
    .line 433
    invoke-virtual {p1, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 434
    .line 435
    .line 436
    move-result-object v0

    .line 437
    new-instance v1, Lfnf;

    .line 438
    .line 439
    const/16 v2, 0xb

    .line 440
    .line 441
    invoke-direct {v1, p0, v2}, Lfnf;-><init>(Ljava/lang/Object;I)V

    .line 442
    .line 443
    .line 444
    invoke-virtual {v0, v1}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 445
    .line 446
    .line 447
    const v0, 0x7f0b040a

    .line 448
    .line 449
    .line 450
    invoke-virtual {p1, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 451
    .line 452
    .line 453
    move-result-object v0

    .line 454
    iget-object v1, p0, Lftn;->a:Lfqz;

    .line 455
    .line 456
    invoke-virtual {v1}, Lfqz;->i()Ljava/lang/String;

    .line 457
    .line 458
    .line 459
    move-result-object v1

    .line 460
    invoke-static {v1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 461
    .line 462
    .line 463
    move-result v1

    .line 464
    if-nez v1, :cond_9

    .line 465
    .line 466
    iget-object v1, p0, Lftn;->a:Lfqz;

    .line 467
    .line 468
    invoke-virtual {v1}, Lfqz;->o()Z

    .line 469
    .line 470
    .line 471
    move-result v1

    .line 472
    if-nez v1, :cond_9

    .line 473
    .line 474
    iget-object v1, p0, Lftn;->l:Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;

    .line 475
    .line 476
    invoke-virtual {v1}, Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;->U()Z

    .line 477
    .line 478
    .line 479
    move-result v1

    .line 480
    if-eqz v1, :cond_9

    .line 481
    .line 482
    invoke-virtual {v0, v5}, Landroid/view/View;->setVisibility(I)V

    .line 483
    .line 484
    .line 485
    new-instance v1, Lfnf;

    .line 486
    .line 487
    invoke-direct {v1, p0, v10}, Lfnf;-><init>(Ljava/lang/Object;I)V

    .line 488
    .line 489
    .line 490
    invoke-virtual {v0, v1}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 491
    .line 492
    .line 493
    goto :goto_5

    .line 494
    :cond_9
    invoke-virtual {v0, v10}, Landroid/view/View;->setVisibility(I)V

    .line 495
    .line 496
    .line 497
    :goto_5
    const v0, 0x7f0b0409

    .line 498
    .line 499
    .line 500
    invoke-virtual {p1, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 501
    .line 502
    .line 503
    move-result-object v0

    .line 504
    new-instance v1, Lfnf;

    .line 505
    .line 506
    const/16 v2, 0x9

    .line 507
    .line 508
    invoke-direct {v1, p0, v2}, Lfnf;-><init>(Ljava/lang/Object;I)V

    .line 509
    .line 510
    .line 511
    invoke-virtual {v0, v1}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 512
    .line 513
    .line 514
    const v0, 0x7f0b0411

    .line 515
    .line 516
    .line 517
    invoke-virtual {p1, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 518
    .line 519
    .line 520
    move-result-object v0

    .line 521
    const v1, 0x7f0b0415

    .line 522
    .line 523
    .line 524
    invoke-virtual {p1, v1}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 525
    .line 526
    .line 527
    move-result-object v1

    .line 528
    iget-object v2, p0, Lftn;->a:Lfqz;

    .line 529
    .line 530
    invoke-virtual {v2}, Lfqz;->n()Z

    .line 531
    .line 532
    .line 533
    move-result v2

    .line 534
    if-eqz v2, :cond_a

    .line 535
    .line 536
    invoke-virtual {v0, v10}, Landroid/view/View;->setVisibility(I)V

    .line 537
    .line 538
    .line 539
    invoke-virtual {v1, v5}, Landroid/view/View;->setVisibility(I)V

    .line 540
    .line 541
    .line 542
    goto :goto_6

    .line 543
    :cond_a
    invoke-virtual {v0, v5}, Landroid/view/View;->setVisibility(I)V

    .line 544
    .line 545
    .line 546
    invoke-virtual {v1, v10}, Landroid/view/View;->setVisibility(I)V

    .line 547
    .line 548
    .line 549
    :goto_6
    new-instance v2, Lfnf;

    .line 550
    .line 551
    const/16 v3, 0xa

    .line 552
    .line 553
    invoke-direct {v2, p0, v3}, Lfnf;-><init>(Ljava/lang/Object;I)V

    .line 554
    .line 555
    .line 556
    invoke-virtual {v0, v2}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 557
    .line 558
    .line 559
    invoke-virtual {v1, v2}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 560
    .line 561
    .line 562
    return-object p1
.end method

.method public final c()V
    .locals 0

    .line 1
    invoke-direct {p0}, Lftn;->d()V

    .line 2
    .line 3
    .line 4
    invoke-super {p0}, Lqxi;->l()V

    .line 5
    .line 6
    .line 7
    return-void
.end method

.method public final e(Landroid/view/View;)V
    .locals 3

    .line 1
    iget-object v0, p0, Lftn;->g:Landroid/animation/Animator;

    .line 2
    .line 3
    invoke-static {v0}, Lftn;->h(Landroid/animation/Animator;)V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Lftn;->h:Landroid/animation/AnimatorSet;

    .line 7
    .line 8
    invoke-static {v0}, Lftn;->h(Landroid/animation/Animator;)V

    .line 9
    .line 10
    .line 11
    iget-object v0, p0, Lftn;->i:Landroid/animation/AnimatorSet;

    .line 12
    .line 13
    if-eqz v0, :cond_0

    .line 14
    .line 15
    invoke-virtual {v0}, Landroid/animation/AnimatorSet;->isRunning()Z

    .line 16
    .line 17
    .line 18
    move-result v0

    .line 19
    if-nez v0, :cond_1

    .line 20
    .line 21
    :cond_0
    iget-object v0, p0, Lftn;->r:Lqxf;

    .line 22
    .line 23
    iget-object v1, p0, Lftn;->i:Landroid/animation/AnimatorSet;

    .line 24
    .line 25
    const/4 v2, 0x1

    .line 26
    invoke-interface {v0, p1, v1, v2}, Lqxf;->i(Landroid/view/View;Landroid/animation/Animator;Z)V

    .line 27
    .line 28
    .line 29
    iget-object p1, p0, Lftn;->i:Landroid/animation/AnimatorSet;

    .line 30
    .line 31
    if-nez p1, :cond_1

    .line 32
    .line 33
    iget-object p1, p0, Lftn;->l:Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;

    .line 34
    .line 35
    iget p0, p0, Lftn;->b:I

    .line 36
    .line 37
    invoke-virtual {p1, p0}, Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;->K(I)V

    .line 38
    .line 39
    .line 40
    :cond_1
    return-void
.end method

.method protected final g(Landroid/view/View;Landroid/view/View;)V
    .locals 3

    .line 1
    invoke-static {}, Lskm;->h()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    iget-object v0, p0, Lftn;->c:Landroid/view/View;

    .line 8
    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    const v0, 0x7f0b0408

    .line 12
    .line 13
    .line 14
    invoke-virtual {p1, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 15
    .line 16
    .line 17
    move-result-object v0

    .line 18
    const v1, 0x7f0b0407

    .line 19
    .line 20
    .line 21
    invoke-virtual {p1, v1}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 22
    .line 23
    .line 24
    move-result-object v1

    .line 25
    if-eqz v0, :cond_0

    .line 26
    .line 27
    if-eqz v1, :cond_0

    .line 28
    .line 29
    const/4 v2, 0x0

    .line 30
    invoke-virtual {v0, v2}, Landroid/view/View;->setAlpha(F)V

    .line 31
    .line 32
    .line 33
    invoke-virtual {v1, v2}, Landroid/view/View;->setAlpha(F)V

    .line 34
    .line 35
    .line 36
    invoke-direct {p0}, Lftn;->d()V

    .line 37
    .line 38
    .line 39
    iget-object v0, p0, Lftn;->p:Landroid/content/Context;

    .line 40
    .line 41
    const v1, 0x7f020033

    .line 42
    .line 43
    .line 44
    invoke-static {v0, v1}, Landroid/animation/AnimatorInflater;->loadAnimator(Landroid/content/Context;I)Landroid/animation/Animator;

    .line 45
    .line 46
    .line 47
    move-result-object v0

    .line 48
    iput-object v0, p0, Lftn;->g:Landroid/animation/Animator;

    .line 49
    .line 50
    invoke-virtual {v0, p1}, Landroid/animation/Animator;->setTarget(Ljava/lang/Object;)V

    .line 51
    .line 52
    .line 53
    iget-object v0, p0, Lftn;->g:Landroid/animation/Animator;

    .line 54
    .line 55
    new-instance v1, Lftm;

    .line 56
    .line 57
    invoke-direct {v1, p0, p1}, Lftm;-><init>(Lftn;Landroid/view/View;)V

    .line 58
    .line 59
    .line 60
    invoke-virtual {v0, v1}, Landroid/animation/Animator;->addListener(Landroid/animation/Animator$AnimatorListener;)V

    .line 61
    .line 62
    .line 63
    :cond_0
    iget-object v0, p0, Lftn;->r:Lqxf;

    .line 64
    .line 65
    invoke-static {}, Lqyi;->v()Lqye;

    .line 66
    .line 67
    .line 68
    move-result-object v1

    .line 69
    invoke-virtual {v1, p1}, Lqye;->F(Landroid/view/View;)V

    .line 70
    .line 71
    .line 72
    invoke-virtual {v1, p2}, Lqye;->e(Landroid/view/View;)V

    .line 73
    .line 74
    .line 75
    const/16 p1, 0x266

    .line 76
    .line 77
    invoke-virtual {v1, p1}, Lqye;->w(I)V

    .line 78
    .line 79
    .line 80
    const/4 p1, 0x0

    .line 81
    invoke-virtual {v1, p1}, Lqye;->K(I)V

    .line 82
    .line 83
    .line 84
    invoke-virtual {v1, p1}, Lqye;->L(I)V

    .line 85
    .line 86
    .line 87
    iget-object p1, p0, Lftn;->g:Landroid/animation/Animator;

    .line 88
    .line 89
    iput-object p1, v1, Lqye;->c:Landroid/animation/Animator;

    .line 90
    .line 91
    iget-object p1, p0, Lftn;->v:Lqxg;

    .line 92
    .line 93
    iput-object p1, v1, Lqye;->h:Lqxg;

    .line 94
    .line 95
    invoke-virtual {v1}, Lqye;->c()Lqyi;

    .line 96
    .line 97
    .line 98
    move-result-object p1

    .line 99
    invoke-interface {v0, p1}, Lqxf;->v(Lqyi;)V

    .line 100
    .line 101
    .line 102
    iget-object p1, p0, Lftn;->g:Landroid/animation/Animator;

    .line 103
    .line 104
    if-nez p1, :cond_1

    .line 105
    .line 106
    iget-object p1, p0, Lftn;->l:Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;

    .line 107
    .line 108
    iget p0, p0, Lftn;->b:I

    .line 109
    .line 110
    invoke-virtual {p1, p0}, Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardKeyboard;->L(I)V

    .line 111
    .line 112
    .line 113
    :cond_1
    return-void
.end method

.method public final j()Z
    .locals 0

    .line 1
    sget-boolean p0, Lmqs;->a:Z

    .line 2
    .line 3
    if-nez p0, :cond_0

    .line 4
    .line 5
    const/4 p0, 0x1

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    const/4 p0, 0x0

    .line 8
    :goto_0
    return p0
.end method
