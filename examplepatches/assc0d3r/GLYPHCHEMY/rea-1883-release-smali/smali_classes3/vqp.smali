.class public final Lvqp;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;

.field public final synthetic c:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Layr;Layo;Laqf;)V
    .locals 0

    .line 16
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lvqp;->b:Ljava/lang/Object;

    iput-object p2, p0, Lvqp;->c:Ljava/lang/Object;

    iput-object p3, p0, Lvqp;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Lcom/google/android/libraries/inputmethod/companionwidget/WidgetDragToMoveMotionEventHandler;Landroid/content/Context;Lqml;)V
    .locals 0

    .line 18
    iput-object p2, p0, Lvqp;->b:Ljava/lang/Object;

    iput-object p3, p0, Lvqp;->a:Ljava/lang/Object;

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lvqp;->c:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Leqb;Lepi;Leqd;)V
    .locals 0

    .line 1
    iput-object p2, p0, Lvqp;->a:Ljava/lang/Object;

    .line 2
    .line 3
    iput-object p3, p0, Lvqp;->b:Ljava/lang/Object;

    .line 4
    .line 5
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    iput-object p1, p0, Lvqp;->c:Ljava/lang/Object;

    .line 9
    .line 10
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 11
    .line 12
    .line 13
    return-void
.end method

.method public constructor <init>(Lfgp;Lffr;Landroid/content/Context;)V
    .locals 0

    .line 19
    iput-object p2, p0, Lvqp;->c:Ljava/lang/Object;

    iput-object p3, p0, Lvqp;->a:Ljava/lang/Object;

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lvqp;->b:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V
    .locals 0

    .line 14
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lvqp;->c:Ljava/lang/Object;

    iput-object p2, p0, Lvqp;->b:Ljava/lang/Object;

    iput-object p3, p0, Lvqp;->a:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/util/Map$Entry;Ljava/util/concurrent/ExecutorService;Lugg;)V
    .locals 0

    .line 15
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lvqp;->b:Ljava/lang/Object;

    iput-object p2, p0, Lvqp;->a:Ljava/lang/Object;

    iput-object p3, p0, Lvqp;->c:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Lmyf;Lmvd;Ljava/lang/String;)V
    .locals 0

    .line 17
    iput-object p2, p0, Lvqp;->b:Ljava/lang/Object;

    iput-object p3, p0, Lvqp;->a:Ljava/lang/Object;

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lvqp;->c:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Lvqq;Lvql;Lvrb;)V
    .locals 0

    .line 20
    iput-object p2, p0, Lvqp;->a:Ljava/lang/Object;

    iput-object p3, p0, Lvqp;->b:Ljava/lang/Object;

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lvqp;->c:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public final a(II)V
    .locals 9

    .line 1
    iget-object p0, p0, Lvqp;->c:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Lcom/google/android/libraries/inputmethod/companionwidget/WidgetDragToMoveMotionEventHandler;

    .line 4
    .line 5
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/companionwidget/WidgetDragToMoveMotionEventHandler;->a:Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetSoftKeyboardView;

    .line 6
    .line 7
    const/4 v1, 0x0

    .line 8
    if-eqz v0, :cond_1

    .line 9
    .line 10
    iget-object v0, v0, Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetSoftKeyboardView;->r:Lnmb;

    .line 11
    .line 12
    if-eqz v0, :cond_1

    .line 13
    .line 14
    iget v2, v0, Lnmb;->j:I

    .line 15
    .line 16
    sub-int v2, p1, v2

    .line 17
    .line 18
    iget v3, v0, Lnmb;->k:I

    .line 19
    .line 20
    sub-int v3, p2, v3

    .line 21
    .line 22
    if-nez v2, :cond_0

    .line 23
    .line 24
    if-eqz v3, :cond_1

    .line 25
    .line 26
    move v2, v1

    .line 27
    :cond_0
    iput p1, v0, Lnmb;->j:I

    .line 28
    .line 29
    iput p2, v0, Lnmb;->k:I

    .line 30
    .line 31
    invoke-virtual {v0}, Lnkf;->a()F

    .line 32
    .line 33
    .line 34
    move-result v4

    .line 35
    int-to-float v2, v2

    .line 36
    add-float/2addr v4, v2

    .line 37
    invoke-virtual {v0}, Lnkf;->b()F

    .line 38
    .line 39
    .line 40
    move-result v2

    .line 41
    int-to-float v3, v3

    .line 42
    add-float/2addr v2, v3

    .line 43
    iget v3, v0, Lnmb;->f:F

    .line 44
    .line 45
    const/high16 v5, 0x3f000000    # 0.5f

    .line 46
    .line 47
    invoke-virtual {v0, v4, v2, v3, v5}, Lnkf;->k(FFFF)V

    .line 48
    .line 49
    .line 50
    :cond_1
    iget-object v3, p0, Lcom/google/android/libraries/inputmethod/companionwidget/WidgetDragToMoveMotionEventHandler;->c:Lnlq;

    .line 51
    .line 52
    if-eqz v3, :cond_c

    .line 53
    .line 54
    iget v0, v3, Lnlq;->o:I

    .line 55
    .line 56
    invoke-static {v0}, Lpjh;->ao(I)Z

    .line 57
    .line 58
    .line 59
    move-result v0

    .line 60
    iget v2, v3, Lnlq;->d:I

    .line 61
    .line 62
    add-int/2addr v2, p1

    .line 63
    iget p1, v3, Lnlq;->e:I

    .line 64
    .line 65
    add-int/2addr p1, p2

    .line 66
    iget-object p2, v3, Lnlq;->c:Landroid/view/View;

    .line 67
    .line 68
    iget-object v4, v3, Lnlq;->h:Landroid/util/Size;

    .line 69
    .line 70
    invoke-virtual {p2}, Landroid/view/View;->getWidth()I

    .line 71
    .line 72
    .line 73
    move-result v5

    .line 74
    invoke-virtual {p2}, Landroid/view/View;->getHeight()I

    .line 75
    .line 76
    .line 77
    move-result p2

    .line 78
    invoke-virtual {v4}, Landroid/util/Size;->getWidth()I

    .line 79
    .line 80
    .line 81
    move-result v6

    .line 82
    const/4 v7, 0x1

    .line 83
    if-eqz v6, :cond_3

    .line 84
    .line 85
    invoke-virtual {v4}, Landroid/util/Size;->getHeight()I

    .line 86
    .line 87
    .line 88
    move-result v6

    .line 89
    if-eqz v6, :cond_3

    .line 90
    .line 91
    iget-object v6, v3, Lnlq;->m:Landroid/graphics/Rect;

    .line 92
    .line 93
    iget v8, v6, Landroid/graphics/Rect;->left:I

    .line 94
    .line 95
    if-ge v2, v8, :cond_2

    .line 96
    .line 97
    int-to-float p2, p2

    .line 98
    int-to-float p1, p1

    .line 99
    iget-object v1, v3, Lnlq;->l:Landroid/graphics/Rect;

    .line 100
    .line 101
    iget v2, v3, Lnlq;->g:F

    .line 102
    .line 103
    iget v5, v1, Landroid/graphics/Rect;->left:I

    .line 104
    .line 105
    int-to-float v5, v5

    .line 106
    invoke-virtual {v4}, Landroid/util/Size;->getWidth()I

    .line 107
    .line 108
    .line 109
    move-result v6

    .line 110
    int-to-float v6, v6

    .line 111
    iget v8, v3, Lnlq;->f:F

    .line 112
    .line 113
    mul-float/2addr p2, v2

    .line 114
    add-float/2addr p1, p2

    .line 115
    float-to-int p1, p1

    .line 116
    invoke-virtual {v3, v1, p1}, Lnlq;->b(Landroid/graphics/Rect;I)I

    .line 117
    .line 118
    .line 119
    move-result p1

    .line 120
    mul-float/2addr v6, v8

    .line 121
    add-float/2addr v5, v6

    .line 122
    float-to-int p2, v5

    .line 123
    invoke-virtual {v3, v4, p2, p1}, Lnlq;->e(Landroid/util/Size;II)V

    .line 124
    .line 125
    .line 126
    iput v7, v3, Lnlq;->o:I

    .line 127
    .line 128
    goto/16 :goto_1

    .line 129
    .line 130
    :cond_2
    add-int v8, v2, v5

    .line 131
    .line 132
    iget v6, v6, Landroid/graphics/Rect;->right:I

    .line 133
    .line 134
    if-ge v6, v8, :cond_3

    .line 135
    .line 136
    int-to-float p2, p2

    .line 137
    int-to-float p1, p1

    .line 138
    iget-object v1, v3, Lnlq;->l:Landroid/graphics/Rect;

    .line 139
    .line 140
    iget v2, v3, Lnlq;->g:F

    .line 141
    .line 142
    iget v5, v1, Landroid/graphics/Rect;->right:I

    .line 143
    .line 144
    int-to-float v5, v5

    .line 145
    invoke-virtual {v4}, Landroid/util/Size;->getWidth()I

    .line 146
    .line 147
    .line 148
    move-result v6

    .line 149
    int-to-float v6, v6

    .line 150
    iget v7, v3, Lnlq;->f:F

    .line 151
    .line 152
    mul-float/2addr p2, v2

    .line 153
    add-float/2addr p1, p2

    .line 154
    float-to-int p1, p1

    .line 155
    invoke-virtual {v3, v1, p1}, Lnlq;->b(Landroid/graphics/Rect;I)I

    .line 156
    .line 157
    .line 158
    move-result p1

    .line 159
    const/high16 p2, 0x3f800000    # 1.0f

    .line 160
    .line 161
    sub-float/2addr p2, v7

    .line 162
    mul-float/2addr v6, p2

    .line 163
    sub-float/2addr v5, v6

    .line 164
    float-to-int p2, v5

    .line 165
    invoke-virtual {v3, v4, p2, p1}, Lnlq;->e(Landroid/util/Size;II)V

    .line 166
    .line 167
    .line 168
    const/4 p1, 0x2

    .line 169
    iput p1, v3, Lnlq;->o:I

    .line 170
    .line 171
    goto/16 :goto_1

    .line 172
    .line 173
    :cond_3
    iget-object v4, v3, Lnlq;->k:Landroid/graphics/Rect;

    .line 174
    .line 175
    iget v6, v3, Lnlq;->j:I

    .line 176
    .line 177
    iget v8, v4, Landroid/graphics/Rect;->bottom:I

    .line 178
    .line 179
    sub-int/2addr v8, v6

    .line 180
    add-int/2addr p1, p2

    .line 181
    sub-int/2addr v8, p1

    .line 182
    if-gez v8, :cond_a

    .line 183
    .line 184
    int-to-float p1, v2

    .line 185
    int-to-float p2, v5

    .line 186
    iget v2, v3, Lnlq;->f:F

    .line 187
    .line 188
    iget-object v5, v3, Lnlq;->a:Landroid/content/Context;

    .line 189
    .line 190
    invoke-virtual {v4}, Landroid/graphics/Rect;->centerX()I

    .line 191
    .line 192
    .line 193
    move-result v6

    .line 194
    mul-float/2addr p2, v2

    .line 195
    add-float/2addr p1, p2

    .line 196
    float-to-int p1, p1

    .line 197
    int-to-float p2, p1

    .line 198
    invoke-static {v5, v6, p2}, Lpjh;->V(Landroid/content/Context;IF)F

    .line 199
    .line 200
    .line 201
    move-result p2

    .line 202
    float-to-int p2, p2

    .line 203
    invoke-virtual {v4}, Landroid/graphics/Rect;->centerX()I

    .line 204
    .line 205
    .line 206
    move-result v2

    .line 207
    if-ne p2, v2, :cond_4

    .line 208
    .line 209
    move v1, v7

    .line 210
    :cond_4
    const/4 v2, 0x4

    .line 211
    if-eqz v1, :cond_5

    .line 212
    .line 213
    iget v5, v3, Lnlq;->o:I

    .line 214
    .line 215
    if-eq v5, v2, :cond_b

    .line 216
    .line 217
    :cond_5
    iget v5, v3, Lnlq;->o:I

    .line 218
    .line 219
    const/4 v6, 0x3

    .line 220
    if-eq v7, v1, :cond_6

    .line 221
    .line 222
    move v2, v6

    .line 223
    :cond_6
    iput v2, v3, Lnlq;->o:I

    .line 224
    .line 225
    invoke-virtual {v3, v4, p2}, Lnlq;->a(Landroid/graphics/Rect;I)I

    .line 226
    .line 227
    .line 228
    move-result p2

    .line 229
    iget v1, v4, Landroid/graphics/Rect;->bottom:I

    .line 230
    .line 231
    iget-object v2, v3, Lnlq;->i:Landroid/util/Size;

    .line 232
    .line 233
    iget v7, v3, Lnlq;->g:F

    .line 234
    .line 235
    invoke-virtual {v2}, Landroid/util/Size;->getHeight()I

    .line 236
    .line 237
    .line 238
    move-result v8

    .line 239
    invoke-static {v1, v8, v7}, Lpjh;->W(IIF)I

    .line 240
    .line 241
    .line 242
    move-result v7

    .line 243
    iget v1, v3, Lnlq;->o:I

    .line 244
    .line 245
    if-eq v5, v1, :cond_8

    .line 246
    .line 247
    invoke-static {v5}, Lpjh;->ao(I)Z

    .line 248
    .line 249
    .line 250
    move-result v1

    .line 251
    if-eqz v1, :cond_8

    .line 252
    .line 253
    if-ne v5, v6, :cond_7

    .line 254
    .line 255
    invoke-virtual {v3, v4, p1}, Lnlq;->a(Landroid/graphics/Rect;I)I

    .line 256
    .line 257
    .line 258
    move-result p1

    .line 259
    goto :goto_0

    .line 260
    :cond_7
    invoke-virtual {v4}, Landroid/graphics/Rect;->centerX()I

    .line 261
    .line 262
    .line 263
    move-result p1

    .line 264
    :goto_0
    invoke-virtual {v3}, Lnlq;->c()V

    .line 265
    .line 266
    .line 267
    invoke-virtual {v2}, Landroid/util/Size;->getWidth()I

    .line 268
    .line 269
    .line 270
    move-result v1

    .line 271
    invoke-virtual {v2}, Landroid/util/Size;->getHeight()I

    .line 272
    .line 273
    .line 274
    move-result v2

    .line 275
    invoke-virtual {v3, v1, v2}, Lnlq;->f(II)Z

    .line 276
    .line 277
    .line 278
    move-result v4

    .line 279
    iget-object v5, v3, Lnlq;->n:Landroid/view/View;

    .line 280
    .line 281
    filled-new-array {p1, p2}, [I

    .line 282
    .line 283
    .line 284
    move-result-object p1

    .line 285
    invoke-static {p1}, Landroid/animation/ValueAnimator;->ofInt([I)Landroid/animation/ValueAnimator;

    .line 286
    .line 287
    .line 288
    move-result-object p1

    .line 289
    new-instance v1, Lnlo;

    .line 290
    .line 291
    invoke-direct {v1, v3, v5, p1, v7}, Lnlo;-><init>(Lnlq;Landroid/view/View;Landroid/animation/ValueAnimator;I)V

    .line 292
    .line 293
    .line 294
    invoke-virtual {p1, v1}, Landroid/animation/ValueAnimator;->addUpdateListener(Landroid/animation/ValueAnimator$AnimatorUpdateListener;)V

    .line 295
    .line 296
    .line 297
    new-instance v2, Lnlp;

    .line 298
    .line 299
    move v6, p2

    .line 300
    invoke-direct/range {v2 .. v7}, Lnlp;-><init>(Lnlq;ZLandroid/view/View;II)V

    .line 301
    .line 302
    .line 303
    invoke-virtual {p1, v2}, Landroid/animation/ValueAnimator;->addListener(Landroid/animation/Animator$AnimatorListener;)V

    .line 304
    .line 305
    .line 306
    iput-object p1, v3, Lnlq;->p:Landroid/animation/ValueAnimator;

    .line 307
    .line 308
    invoke-virtual {p1}, Landroid/animation/ValueAnimator;->start()V

    .line 309
    .line 310
    .line 311
    goto :goto_1

    .line 312
    :cond_8
    move v6, p2

    .line 313
    iget-object p1, v3, Lnlq;->p:Landroid/animation/ValueAnimator;

    .line 314
    .line 315
    if-eqz p1, :cond_9

    .line 316
    .line 317
    invoke-virtual {v4}, Landroid/graphics/Rect;->centerX()I

    .line 318
    .line 319
    .line 320
    move-result p2

    .line 321
    filled-new-array {p2, v6}, [I

    .line 322
    .line 323
    .line 324
    move-result-object p2

    .line 325
    invoke-virtual {p1, p2}, Landroid/animation/ValueAnimator;->setIntValues([I)V

    .line 326
    .line 327
    .line 328
    goto :goto_1

    .line 329
    :cond_9
    invoke-virtual {v3, v2, v6, v7}, Lnlq;->e(Landroid/util/Size;II)V

    .line 330
    .line 331
    .line 332
    goto :goto_1

    .line 333
    :cond_a
    iput v1, v3, Lnlq;->o:I

    .line 334
    .line 335
    invoke-virtual {v3}, Lnlq;->d()V

    .line 336
    .line 337
    .line 338
    :cond_b
    :goto_1
    iget p1, v3, Lnlq;->o:I

    .line 339
    .line 340
    invoke-static {p1}, Lpjh;->ao(I)Z

    .line 341
    .line 342
    .line 343
    move-result p1

    .line 344
    if-eq v0, p1, :cond_c

    .line 345
    .line 346
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/companionwidget/WidgetDragToMoveMotionEventHandler;->p:Lqml;

    .line 347
    .line 348
    new-instance p2, Lqey;

    .line 349
    .line 350
    invoke-static {p1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 351
    .line 352
    .line 353
    move-result-object p1

    .line 354
    const v0, 0x7fffffff

    .line 355
    .line 356
    .line 357
    const v1, -0x927c8

    .line 358
    .line 359
    .line 360
    const/4 v2, 0x0

    .line 361
    invoke-direct {p2, v1, v2, p1, v0}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 362
    .line 363
    .line 364
    invoke-static {p2}, Lojj;->d(Lqey;)Lojj;

    .line 365
    .line 366
    .line 367
    move-result-object p1

    .line 368
    invoke-interface {p0, p1}, Lqml;->o(Lojj;)V

    .line 369
    .line 370
    .line 371
    :cond_c
    return-void
.end method

.method public final b(FF)V
    .locals 23

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget-object v0, v0, Lvqp;->c:Ljava/lang/Object;

    .line 4
    .line 5
    check-cast v0, Lcom/google/android/libraries/inputmethod/companionwidget/WidgetDragToMoveMotionEventHandler;

    .line 6
    .line 7
    iget-object v1, v0, Lcom/google/android/libraries/inputmethod/companionwidget/WidgetDragToMoveMotionEventHandler;->c:Lnlq;

    .line 8
    .line 9
    const/4 v2, 0x0

    .line 10
    if-eqz v1, :cond_0

    .line 11
    .line 12
    iget v1, v1, Lnlq;->o:I

    .line 13
    .line 14
    goto :goto_0

    .line 15
    :cond_0
    move v1, v2

    .line 16
    :goto_0
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/companionwidget/WidgetDragToMoveMotionEventHandler;->c()V

    .line 17
    .line 18
    .line 19
    iget-object v0, v0, Lcom/google/android/libraries/inputmethod/companionwidget/WidgetDragToMoveMotionEventHandler;->a:Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetSoftKeyboardView;

    .line 20
    .line 21
    if-eqz v0, :cond_1c

    .line 22
    .line 23
    iget-object v4, v0, Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetSoftKeyboardView;->r:Lnmb;

    .line 24
    .line 25
    if-eqz v4, :cond_1c

    .line 26
    .line 27
    iget-boolean v8, v4, Lnkf;->c:Z

    .line 28
    .line 29
    if-eqz v8, :cond_1

    .line 30
    .line 31
    invoke-static {v1}, Lpjh;->ap(I)Z

    .line 32
    .line 33
    .line 34
    move-result v3

    .line 35
    if-nez v3, :cond_2

    .line 36
    .line 37
    invoke-static {v1}, Lpjh;->aq(I)Z

    .line 38
    .line 39
    .line 40
    move-result v3

    .line 41
    if-nez v3, :cond_2

    .line 42
    .line 43
    goto/16 :goto_f

    .line 44
    .line 45
    :cond_1
    invoke-static {v1}, Lpjh;->ap(I)Z

    .line 46
    .line 47
    .line 48
    move-result v3

    .line 49
    if-nez v3, :cond_1b

    .line 50
    .line 51
    invoke-static {v1}, Lpjh;->aq(I)Z

    .line 52
    .line 53
    .line 54
    move-result v3

    .line 55
    if-nez v3, :cond_1b

    .line 56
    .line 57
    :cond_2
    invoke-virtual {v4}, Lnkf;->a()F

    .line 58
    .line 59
    .line 60
    move-result v3

    .line 61
    iget v5, v4, Lnmb;->j:I

    .line 62
    .line 63
    int-to-float v5, v5

    .line 64
    sub-float/2addr v3, v5

    .line 65
    invoke-virtual {v4}, Lnkf;->b()F

    .line 66
    .line 67
    .line 68
    move-result v5

    .line 69
    iget v6, v4, Lnmb;->k:I

    .line 70
    .line 71
    int-to-float v6, v6

    .line 72
    sub-float v12, v5, v6

    .line 73
    .line 74
    iput v2, v4, Lnmb;->j:I

    .line 75
    .line 76
    iput v2, v4, Lnmb;->k:I

    .line 77
    .line 78
    new-instance v13, Lncs;

    .line 79
    .line 80
    const/4 v14, 0x4

    .line 81
    invoke-direct {v13, v4, v1, v14}, Lncs;-><init>(Ljava/lang/Object;II)V

    .line 82
    .line 83
    .line 84
    invoke-virtual {v4}, Lnmb;->q()V

    .line 85
    .line 86
    .line 87
    iget-object v6, v4, Lnmb;->b:Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetSoftKeyboardView;

    .line 88
    .line 89
    invoke-virtual {v6}, Lcom/google/android/libraries/inputmethod/companionwidget/widget/WidgetSoftKeyboardView;->getContext()Landroid/content/Context;

    .line 90
    .line 91
    .line 92
    move-result-object v1

    .line 93
    new-instance v5, Lnng;

    .line 94
    .line 95
    iget-object v7, v4, Lnkf;->d:Landroid/graphics/Rect;

    .line 96
    .line 97
    iget v11, v4, Lnmb;->f:F

    .line 98
    .line 99
    move/from16 v9, p1

    .line 100
    .line 101
    move/from16 v10, p2

    .line 102
    .line 103
    invoke-direct/range {v5 .. v11}, Lnng;-><init>(Landroid/view/View;Landroid/graphics/Rect;ZFFF)V

    .line 104
    .line 105
    .line 106
    iput-object v5, v4, Lnmb;->m:Lnng;

    .line 107
    .line 108
    iget-object v15, v4, Lnmb;->m:Lnng;

    .line 109
    .line 110
    new-instance v9, Landroid/graphics/PointF;

    .line 111
    .line 112
    invoke-virtual {v4}, Lnkf;->a()F

    .line 113
    .line 114
    .line 115
    move-result v5

    .line 116
    invoke-virtual {v4}, Lnkf;->b()F

    .line 117
    .line 118
    .line 119
    move-result v6

    .line 120
    invoke-direct {v9, v5, v6}, Landroid/graphics/PointF;-><init>(FF)V

    .line 121
    .line 122
    .line 123
    new-instance v10, Lnle;

    .line 124
    .line 125
    invoke-direct {v10, v4, v1, v14}, Lnle;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 126
    .line 127
    .line 128
    move v7, v3

    .line 129
    new-instance v3, Lnma;

    .line 130
    .line 131
    move-object v5, v1

    .line 132
    move v8, v12

    .line 133
    move-object v6, v13

    .line 134
    invoke-direct/range {v3 .. v8}, Lnma;-><init>(Lnmb;Landroid/content/Context;Ljava/lang/Runnable;FF)V

    .line 135
    .line 136
    .line 137
    invoke-virtual {v15}, Lnng;->b()V

    .line 138
    .line 139
    .line 140
    iget-object v1, v15, Lnng;->b:Landroid/graphics/Rect;

    .line 141
    .line 142
    iget v4, v15, Lnng;->d:F

    .line 143
    .line 144
    iget v5, v15, Lnng;->e:F

    .line 145
    .line 146
    invoke-static {}, Lskm;->h()Z

    .line 147
    .line 148
    .line 149
    move-result v6

    .line 150
    if-nez v6, :cond_3

    .line 151
    .line 152
    iget v1, v9, Landroid/graphics/PointF;->x:F

    .line 153
    .line 154
    iget v4, v9, Landroid/graphics/PointF;->y:F

    .line 155
    .line 156
    invoke-virtual {v15, v1, v4}, Lnng;->a(FF)Landroid/graphics/PointF;

    .line 157
    .line 158
    .line 159
    move-result-object v1

    .line 160
    iget-object v4, v15, Lnng;->a:Landroid/view/View;

    .line 161
    .line 162
    iget v5, v1, Landroid/graphics/PointF;->x:F

    .line 163
    .line 164
    iget v6, v9, Landroid/graphics/PointF;->x:F

    .line 165
    .line 166
    sub-float/2addr v5, v6

    .line 167
    invoke-virtual {v4, v5}, Landroid/view/View;->setTranslationX(F)V

    .line 168
    .line 169
    .line 170
    iget v1, v1, Landroid/graphics/PointF;->y:F

    .line 171
    .line 172
    iget v5, v9, Landroid/graphics/PointF;->y:F

    .line 173
    .line 174
    sub-float/2addr v1, v5

    .line 175
    invoke-virtual {v4, v1}, Landroid/view/View;->setTranslationY(F)V

    .line 176
    .line 177
    .line 178
    const/16 p0, 0x0

    .line 179
    .line 180
    goto/16 :goto_b

    .line 181
    .line 182
    :cond_3
    float-to-double v11, v4

    .line 183
    float-to-double v13, v5

    .line 184
    invoke-static {v11, v12, v13, v14}, Ljava/lang/Math;->hypot(DD)D

    .line 185
    .line 186
    .line 187
    move-result-wide v11

    .line 188
    double-to-float v6, v11

    .line 189
    new-instance v11, Lnmo;

    .line 190
    .line 191
    iget-object v12, v15, Lnng;->a:Landroid/view/View;

    .line 192
    .line 193
    invoke-direct {v11, v12}, Lnmo;-><init>(Ljava/lang/Object;)V

    .line 194
    .line 195
    .line 196
    new-instance v13, Landroid/graphics/PointF;

    .line 197
    .line 198
    const/high16 v14, 0x7fc00000    # Float.NaN

    .line 199
    .line 200
    invoke-direct {v13, v14, v14}, Landroid/graphics/PointF;-><init>(FF)V

    .line 201
    .line 202
    .line 203
    const/high16 v16, 0x43fa0000    # 500.0f

    .line 204
    .line 205
    cmpg-float v6, v6, v16

    .line 206
    .line 207
    const/16 p0, 0x0

    .line 208
    .line 209
    const/high16 v8, 0x3f000000    # 0.5f

    .line 210
    .line 211
    if-gez v6, :cond_4

    .line 212
    .line 213
    iget v4, v9, Landroid/graphics/PointF;->x:F

    .line 214
    .line 215
    iget v5, v9, Landroid/graphics/PointF;->y:F

    .line 216
    .line 217
    invoke-virtual {v15, v4, v5}, Lnng;->a(FF)Landroid/graphics/PointF;

    .line 218
    .line 219
    .line 220
    move-result-object v4

    .line 221
    invoke-virtual {v13, v4}, Landroid/graphics/PointF;->set(Landroid/graphics/PointF;)V

    .line 222
    .line 223
    .line 224
    move/from16 v5, p0

    .line 225
    .line 226
    move/from16 v18, v5

    .line 227
    .line 228
    goto :goto_3

    .line 229
    :cond_4
    iget-boolean v6, v15, Lnng;->c:Z

    .line 230
    .line 231
    if-eqz v6, :cond_5

    .line 232
    .line 233
    invoke-virtual {v12}, Landroid/view/View;->getWidth()I

    .line 234
    .line 235
    .line 236
    move-result v6

    .line 237
    iget v2, v15, Lnng;->f:F

    .line 238
    .line 239
    iget v0, v9, Landroid/graphics/PointF;->x:F

    .line 240
    .line 241
    invoke-static {v1, v6, v2, v0}, Lpjh;->R(Landroid/graphics/Rect;IFF)F

    .line 242
    .line 243
    .line 244
    move-result v0

    .line 245
    iput v0, v13, Landroid/graphics/PointF;->x:F

    .line 246
    .line 247
    iput v14, v13, Landroid/graphics/PointF;->y:F

    .line 248
    .line 249
    goto :goto_2

    .line 250
    :cond_5
    const v0, 0x41499999    # 12.599999f

    .line 251
    .line 252
    .line 253
    div-float v2, v5, v0

    .line 254
    .line 255
    invoke-virtual {v12}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 256
    .line 257
    .line 258
    move-result-object v6

    .line 259
    move/from16 p1, v0

    .line 260
    .line 261
    iget v0, v1, Landroid/graphics/Rect;->bottom:I

    .line 262
    .line 263
    iget v7, v9, Landroid/graphics/PointF;->y:F

    .line 264
    .line 265
    invoke-virtual {v12}, Landroid/view/View;->getHeight()I

    .line 266
    .line 267
    .line 268
    move-result v14

    .line 269
    int-to-float v14, v14

    .line 270
    mul-float/2addr v14, v8

    .line 271
    add-float/2addr v7, v14

    .line 272
    add-float/2addr v7, v2

    .line 273
    float-to-int v2, v7

    .line 274
    invoke-static {v6, v0, v2}, Lpjh;->au(Landroid/content/Context;II)Z

    .line 275
    .line 276
    .line 277
    move-result v0

    .line 278
    if-eqz v0, :cond_7

    .line 279
    .line 280
    iget v0, v9, Landroid/graphics/PointF;->x:F

    .line 281
    .line 282
    div-float v2, v4, p1

    .line 283
    .line 284
    add-float/2addr v0, v2

    .line 285
    invoke-virtual {v12}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 286
    .line 287
    .line 288
    move-result-object v2

    .line 289
    invoke-virtual {v1}, Landroid/graphics/Rect;->centerX()I

    .line 290
    .line 291
    .line 292
    move-result v6

    .line 293
    invoke-static {v2, v6, v0}, Lpjh;->V(Landroid/content/Context;IF)F

    .line 294
    .line 295
    .line 296
    move-result v2

    .line 297
    cmpl-float v0, v0, v2

    .line 298
    .line 299
    if-eqz v0, :cond_6

    .line 300
    .line 301
    move v14, v2

    .line 302
    goto :goto_1

    .line 303
    :cond_6
    const/high16 v14, 0x7fc00000    # Float.NaN

    .line 304
    .line 305
    :goto_1
    iput v14, v13, Landroid/graphics/PointF;->x:F

    .line 306
    .line 307
    iget v0, v1, Landroid/graphics/Rect;->bottom:I

    .line 308
    .line 309
    invoke-virtual {v12}, Landroid/view/View;->getHeight()I

    .line 310
    .line 311
    .line 312
    move-result v2

    .line 313
    invoke-static {v0, v2, v8}, Lpjh;->W(IIF)I

    .line 314
    .line 315
    .line 316
    move-result v0

    .line 317
    int-to-float v0, v0

    .line 318
    iput v0, v13, Landroid/graphics/PointF;->y:F

    .line 319
    .line 320
    goto :goto_2

    .line 321
    :cond_7
    const/high16 v0, 0x7fc00000    # Float.NaN

    .line 322
    .line 323
    iput v0, v13, Landroid/graphics/PointF;->x:F

    .line 324
    .line 325
    iput v0, v13, Landroid/graphics/PointF;->y:F

    .line 326
    .line 327
    :goto_2
    move/from16 v18, v4

    .line 328
    .line 329
    :goto_3
    iget v0, v9, Landroid/graphics/PointF;->x:F

    .line 330
    .line 331
    invoke-virtual {v12}, Landroid/view/View;->getWidth()I

    .line 332
    .line 333
    .line 334
    move-result v2

    .line 335
    int-to-float v2, v2

    .line 336
    iget v4, v15, Lnng;->f:F

    .line 337
    .line 338
    mul-float/2addr v2, v4

    .line 339
    sub-float/2addr v0, v2

    .line 340
    iget v2, v9, Landroid/graphics/PointF;->y:F

    .line 341
    .line 342
    invoke-virtual {v12}, Landroid/view/View;->getHeight()I

    .line 343
    .line 344
    .line 345
    move-result v4

    .line 346
    int-to-float v4, v4

    .line 347
    mul-float/2addr v4, v8

    .line 348
    sub-float/2addr v2, v4

    .line 349
    cmpl-float v4, v18, p0

    .line 350
    .line 351
    const v6, 0x7f7fffff    # Float.MAX_VALUE

    .line 352
    .line 353
    .line 354
    const v7, -0x800001

    .line 355
    .line 356
    .line 357
    if-nez v4, :cond_8

    .line 358
    .line 359
    move/from16 v22, v6

    .line 360
    .line 361
    goto :goto_5

    .line 362
    :cond_8
    iget v8, v13, Landroid/graphics/PointF;->x:F

    .line 363
    .line 364
    if-lez v4, :cond_a

    .line 365
    .line 366
    invoke-static {v8}, Ljava/lang/Float;->isNaN(F)Z

    .line 367
    .line 368
    .line 369
    move-result v4

    .line 370
    if-eqz v4, :cond_9

    .line 371
    .line 372
    iget v4, v1, Landroid/graphics/Rect;->right:I

    .line 373
    .line 374
    int-to-float v4, v4

    .line 375
    sub-float/2addr v4, v0

    .line 376
    invoke-virtual {v12}, Landroid/view/View;->getWidth()I

    .line 377
    .line 378
    .line 379
    move-result v0

    .line 380
    int-to-float v0, v0

    .line 381
    sub-float/2addr v4, v0

    .line 382
    goto :goto_4

    .line 383
    :cond_9
    iget v0, v13, Landroid/graphics/PointF;->x:F

    .line 384
    .line 385
    iget v4, v9, Landroid/graphics/PointF;->x:F

    .line 386
    .line 387
    sub-float v4, v0, v4

    .line 388
    .line 389
    :goto_4
    move/from16 v22, v4

    .line 390
    .line 391
    :goto_5
    move/from16 v21, v7

    .line 392
    .line 393
    goto :goto_7

    .line 394
    :cond_a
    invoke-static {v8}, Ljava/lang/Float;->isNaN(F)Z

    .line 395
    .line 396
    .line 397
    move-result v4

    .line 398
    if-eqz v4, :cond_b

    .line 399
    .line 400
    iget v4, v1, Landroid/graphics/Rect;->left:I

    .line 401
    .line 402
    int-to-float v4, v4

    .line 403
    sub-float/2addr v4, v0

    .line 404
    goto :goto_6

    .line 405
    :cond_b
    iget v0, v13, Landroid/graphics/PointF;->x:F

    .line 406
    .line 407
    iget v4, v9, Landroid/graphics/PointF;->x:F

    .line 408
    .line 409
    sub-float v4, v0, v4

    .line 410
    .line 411
    :goto_6
    move/from16 v21, v4

    .line 412
    .line 413
    move/from16 v22, v6

    .line 414
    .line 415
    :goto_7
    cmpl-float v0, v5, p0

    .line 416
    .line 417
    if-eqz v0, :cond_f

    .line 418
    .line 419
    iget v4, v13, Landroid/graphics/PointF;->y:F

    .line 420
    .line 421
    if-lez v0, :cond_d

    .line 422
    .line 423
    invoke-static {v4}, Ljava/lang/Float;->isNaN(F)Z

    .line 424
    .line 425
    .line 426
    move-result v0

    .line 427
    if-eqz v0, :cond_c

    .line 428
    .line 429
    iget v0, v1, Landroid/graphics/Rect;->bottom:I

    .line 430
    .line 431
    int-to-float v0, v0

    .line 432
    sub-float/2addr v0, v2

    .line 433
    invoke-virtual {v12}, Landroid/view/View;->getHeight()I

    .line 434
    .line 435
    .line 436
    move-result v1

    .line 437
    int-to-float v1, v1

    .line 438
    goto :goto_8

    .line 439
    :cond_c
    iget v0, v13, Landroid/graphics/PointF;->y:F

    .line 440
    .line 441
    iget v1, v9, Landroid/graphics/PointF;->y:F

    .line 442
    .line 443
    :goto_8
    sub-float/2addr v0, v1

    .line 444
    move v6, v0

    .line 445
    goto :goto_a

    .line 446
    :cond_d
    invoke-static {v4}, Ljava/lang/Float;->isNaN(F)Z

    .line 447
    .line 448
    .line 449
    move-result v0

    .line 450
    if-eqz v0, :cond_e

    .line 451
    .line 452
    iget v0, v1, Landroid/graphics/Rect;->top:I

    .line 453
    .line 454
    int-to-float v0, v0

    .line 455
    sub-float/2addr v0, v2

    .line 456
    goto :goto_9

    .line 457
    :cond_e
    iget v0, v13, Landroid/graphics/PointF;->y:F

    .line 458
    .line 459
    iget v1, v9, Landroid/graphics/PointF;->y:F

    .line 460
    .line 461
    sub-float/2addr v0, v1

    .line 462
    :goto_9
    move v7, v0

    .line 463
    :cond_f
    :goto_a
    sget-object v17, Lbvz;->a:Lbvy;

    .line 464
    .line 465
    iget v0, v9, Landroid/graphics/PointF;->x:F

    .line 466
    .line 467
    iget v1, v13, Landroid/graphics/PointF;->x:F

    .line 468
    .line 469
    move/from16 v19, v0

    .line 470
    .line 471
    move/from16 v20, v1

    .line 472
    .line 473
    move-object/from16 v16, v11

    .line 474
    .line 475
    invoke-virtual/range {v15 .. v22}, Lnng;->c(Lnmo;Lbwb;FFFFF)Z

    .line 476
    .line 477
    .line 478
    move-result v0

    .line 479
    sget-object v17, Lbvz;->b:Lbvy;

    .line 480
    .line 481
    iget v1, v9, Landroid/graphics/PointF;->y:F

    .line 482
    .line 483
    iget v2, v13, Landroid/graphics/PointF;->y:F

    .line 484
    .line 485
    move/from16 v19, v1

    .line 486
    .line 487
    move/from16 v20, v2

    .line 488
    .line 489
    move/from16 v18, v5

    .line 490
    .line 491
    move/from16 v22, v6

    .line 492
    .line 493
    move/from16 v21, v7

    .line 494
    .line 495
    invoke-virtual/range {v15 .. v22}, Lnng;->c(Lnmo;Lbwb;FFFFF)Z

    .line 496
    .line 497
    .line 498
    move-result v1

    .line 499
    if-nez v0, :cond_10

    .line 500
    .line 501
    if-nez v1, :cond_10

    .line 502
    .line 503
    :goto_b
    const/4 v11, 0x0

    .line 504
    goto :goto_c

    .line 505
    :cond_10
    move-object/from16 v11, v16

    .line 506
    .line 507
    :goto_c
    iput-object v11, v15, Lnng;->g:Lnmo;

    .line 508
    .line 509
    if-eqz v11, :cond_1a

    .line 510
    .line 511
    new-instance v0, Lacjv;

    .line 512
    .line 513
    invoke-direct {v0, v10}, Lacjv;-><init>(Ljava/lang/Object;)V

    .line 514
    .line 515
    .line 516
    iget-object v1, v11, Lnmo;->g:Ljava/util/List;

    .line 517
    .line 518
    invoke-interface {v1, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 519
    .line 520
    .line 521
    new-instance v0, Lnle;

    .line 522
    .line 523
    const/4 v2, 0x7

    .line 524
    const/4 v4, 0x0

    .line 525
    invoke-direct {v0, v15, v3, v2, v4}, Lnle;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 526
    .line 527
    .line 528
    iget-object v2, v11, Lnmo;->i:Ljava/util/List;

    .line 529
    .line 530
    invoke-interface {v2, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 531
    .line 532
    .line 533
    sget-object v0, Lnmo;->a:Lxhg;

    .line 534
    .line 535
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 536
    .line 537
    .line 538
    move-result-object v0

    .line 539
    check-cast v0, Lxhd;

    .line 540
    .line 541
    const/16 v3, 0x158

    .line 542
    .line 543
    const-string v4, "PhysicsAnimator.java"

    .line 544
    .line 545
    const-string v5, "com/google/android/libraries/inputmethod/companionwidget/animation/PhysicsAnimator"

    .line 546
    .line 547
    const-string v6, "start"

    .line 548
    .line 549
    invoke-interface {v0, v5, v6, v3, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 550
    .line 551
    .line 552
    move-result-object v0

    .line 553
    check-cast v0, Lxhd;

    .line 554
    .line 555
    iget-object v3, v11, Lnmo;->f:Ljava/util/Map;

    .line 556
    .line 557
    iget-object v4, v11, Lnmo;->e:Ljava/util/Map;

    .line 558
    .line 559
    invoke-interface {v3}, Ljava/util/Map;->size()I

    .line 560
    .line 561
    .line 562
    move-result v5

    .line 563
    invoke-interface {v4}, Ljava/util/Map;->size()I

    .line 564
    .line 565
    .line 566
    move-result v6

    .line 567
    const-string v7, "flingConfigs size %d, springConfig size %d"

    .line 568
    .line 569
    invoke-interface {v0, v7, v5, v6}, Lxhd;->z(Ljava/lang/String;II)V

    .line 570
    .line 571
    .line 572
    invoke-interface {v3}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 573
    .line 574
    .line 575
    move-result-object v0

    .line 576
    invoke-interface {v0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 577
    .line 578
    .line 579
    move-result-object v0

    .line 580
    :goto_d
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 581
    .line 582
    .line 583
    move-result v5

    .line 584
    if-eqz v5, :cond_14

    .line 585
    .line 586
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 587
    .line 588
    .line 589
    move-result-object v5

    .line 590
    check-cast v5, Ljava/util/Map$Entry;

    .line 591
    .line 592
    invoke-interface {v5}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 593
    .line 594
    .line 595
    move-result-object v6

    .line 596
    check-cast v6, Lbwb;

    .line 597
    .line 598
    iget-object v7, v11, Lnmo;->d:Ljava/util/HashMap;

    .line 599
    .line 600
    invoke-virtual {v7, v6}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 601
    .line 602
    .line 603
    move-result-object v8

    .line 604
    check-cast v8, Lbwa;

    .line 605
    .line 606
    if-nez v8, :cond_11

    .line 607
    .line 608
    iget-object v8, v11, Lnmo;->b:Ljava/lang/Object;

    .line 609
    .line 610
    new-instance v9, Lbwa;

    .line 611
    .line 612
    invoke-direct {v9, v8, v6}, Lbwa;-><init>(Ljava/lang/Object;Lbwb;)V

    .line 613
    .line 614
    .line 615
    invoke-virtual {v7, v6, v9}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 616
    .line 617
    .line 618
    move-object v8, v9

    .line 619
    :cond_11
    invoke-interface {v5}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 620
    .line 621
    .line 622
    move-result-object v5

    .line 623
    check-cast v5, Lnmk;

    .line 624
    .line 625
    iget-boolean v7, v8, Lbvz;->q:Z

    .line 626
    .line 627
    if-eqz v7, :cond_12

    .line 628
    .line 629
    invoke-virtual {v8}, Lbvz;->d()V

    .line 630
    .line 631
    .line 632
    :cond_12
    iget-object v7, v11, Lnmo;->b:Ljava/lang/Object;

    .line 633
    .line 634
    invoke-virtual {v6, v7}, Lbwb;->a(Ljava/lang/Object;)F

    .line 635
    .line 636
    .line 637
    move-result v7

    .line 638
    const/4 v9, 0x1

    .line 639
    invoke-virtual {v11, v6, v8, v9}, Lnmo;->c(Lbwb;Lbvz;Z)V

    .line 640
    .line 641
    .line 642
    iget v6, v5, Lnmk;->a:F

    .line 643
    .line 644
    cmpg-float v9, v7, v6

    .line 645
    .line 646
    if-lez v9, :cond_13

    .line 647
    .line 648
    iget v9, v5, Lnmk;->b:F

    .line 649
    .line 650
    cmpl-float v7, v7, v9

    .line 651
    .line 652
    if-gez v7, :cond_13

    .line 653
    .line 654
    iget v5, v5, Lnmk;->c:F

    .line 655
    .line 656
    iput v5, v8, Lbvz;->l:F

    .line 657
    .line 658
    const/high16 v5, 0x40400000    # 3.0f

    .line 659
    .line 660
    invoke-virtual {v8, v5}, Lbwa;->p(F)V

    .line 661
    .line 662
    .line 663
    iput v6, v8, Lbvz;->s:F

    .line 664
    .line 665
    iput v9, v8, Lbvz;->r:F

    .line 666
    .line 667
    invoke-virtual {v8}, Lbvz;->j()V

    .line 668
    .line 669
    .line 670
    :cond_13
    goto :goto_d

    .line 671
    :cond_14
    invoke-interface {v4}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 672
    .line 673
    .line 674
    move-result-object v0

    .line 675
    invoke-interface {v0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 676
    .line 677
    .line 678
    move-result-object v0

    .line 679
    :goto_e
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 680
    .line 681
    .line 682
    move-result v5

    .line 683
    if-eqz v5, :cond_19

    .line 684
    .line 685
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 686
    .line 687
    .line 688
    move-result-object v5

    .line 689
    check-cast v5, Ljava/util/Map$Entry;

    .line 690
    .line 691
    invoke-interface {v5}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 692
    .line 693
    .line 694
    move-result-object v6

    .line 695
    check-cast v6, Lbwb;

    .line 696
    .line 697
    invoke-virtual {v11, v6}, Lnmo;->a(Lbwb;)Lbwe;

    .line 698
    .line 699
    .line 700
    move-result-object v7

    .line 701
    const/4 v8, 0x0

    .line 702
    invoke-virtual {v11, v6, v7, v8}, Lnmo;->c(Lbwb;Lbvz;Z)V

    .line 703
    .line 704
    .line 705
    invoke-interface {v5}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 706
    .line 707
    .line 708
    move-result-object v5

    .line 709
    check-cast v5, Lnmn;

    .line 710
    .line 711
    invoke-virtual {v5, v7}, Lnmn;->a(Lbwe;)V

    .line 712
    .line 713
    .line 714
    invoke-interface {v3, v6}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 715
    .line 716
    .line 717
    move-result-object v8

    .line 718
    check-cast v8, Lnmk;

    .line 719
    .line 720
    if-eqz v8, :cond_17

    .line 721
    .line 722
    iget-object v9, v11, Lnmo;->b:Ljava/lang/Object;

    .line 723
    .line 724
    invoke-virtual {v6, v9}, Lbwb;->a(Ljava/lang/Object;)F

    .line 725
    .line 726
    .line 727
    move-result v9

    .line 728
    iget v10, v8, Lnmk;->a:F

    .line 729
    .line 730
    cmpg-float v12, v9, v10

    .line 731
    .line 732
    if-lez v12, :cond_15

    .line 733
    .line 734
    iget v12, v8, Lnmk;->b:F

    .line 735
    .line 736
    cmpl-float v9, v9, v12

    .line 737
    .line 738
    if-ltz v9, :cond_18

    .line 739
    .line 740
    :cond_15
    iget v9, v8, Lnmk;->c:F

    .line 741
    .line 742
    iput v9, v5, Lnmn;->a:F

    .line 743
    .line 744
    cmpg-float v9, v9, p0

    .line 745
    .line 746
    if-ltz v9, :cond_16

    .line 747
    .line 748
    iget v10, v8, Lnmk;->b:F

    .line 749
    .line 750
    :cond_16
    iput v10, v5, Lnmn;->b:F

    .line 751
    .line 752
    invoke-interface {v3, v6}, Ljava/util/Map;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 753
    .line 754
    .line 755
    :cond_17
    iget v5, v5, Lnmn;->b:F

    .line 756
    .line 757
    invoke-virtual {v7, v5}, Lbwe;->p(F)V

    .line 758
    .line 759
    .line 760
    :cond_18
    goto :goto_e

    .line 761
    :cond_19
    invoke-interface {v4}, Ljava/util/Map;->clear()V

    .line 762
    .line 763
    .line 764
    invoke-interface {v3}, Ljava/util/Map;->clear()V

    .line 765
    .line 766
    .line 767
    invoke-interface {v1}, Ljava/util/List;->clear()V

    .line 768
    .line 769
    .line 770
    iget-object v0, v11, Lnmo;->h:Ljava/util/List;

    .line 771
    .line 772
    invoke-interface {v0}, Ljava/util/List;->clear()V

    .line 773
    .line 774
    .line 775
    invoke-interface {v2}, Ljava/util/List;->clear()V

    .line 776
    .line 777
    .line 778
    goto :goto_10

    .line 779
    :cond_1a
    invoke-interface {v10}, Ljava/lang/Runnable;->run()V

    .line 780
    .line 781
    .line 782
    invoke-interface {v3}, Ljava/lang/Runnable;->run()V

    .line 783
    .line 784
    .line 785
    goto :goto_10

    .line 786
    :cond_1b
    :goto_f
    move v8, v2

    .line 787
    iput v8, v4, Lnmb;->j:I

    .line 788
    .line 789
    iput v8, v4, Lnmb;->k:I

    .line 790
    .line 791
    iget-object v0, v4, Lnmb;->n:Lnrb;

    .line 792
    .line 793
    const/4 v9, 0x1

    .line 794
    invoke-virtual {v0, v1, v9}, Lnrb;->a(IZ)V

    .line 795
    .line 796
    .line 797
    :cond_1c
    :goto_10
    return-void
.end method

.method public final c()V
    .locals 5

    .line 1
    iget-object v0, p0, Lvqp;->b:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast v0, Lfgp;

    .line 4
    .line 5
    iget-object v0, v0, Lfgp;->M:Ljava/util/concurrent/atomic/AtomicLong;

    .line 6
    .line 7
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicLong;->get()J

    .line 8
    .line 9
    .line 10
    move-result-wide v0

    .line 11
    sget-object v2, Lnqi;->a:Lnqi;

    .line 12
    .line 13
    new-instance v3, Leqf;

    .line 14
    .line 15
    const/4 v4, 0x2

    .line 16
    invoke-direct {v3, p0, v0, v1, v4}, Leqf;-><init>(Ljava/lang/Object;JI)V

    .line 17
    .line 18
    .line 19
    invoke-interface {v2, v3}, Lycf;->execute(Ljava/lang/Runnable;)V

    .line 20
    .line 21
    .line 22
    return-void
.end method

.method public final d()V
    .locals 4

    .line 1
    iget-object v0, p0, Lvqp;->b:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast v0, Layr;

    .line 4
    .line 5
    iget-object v0, v0, Layr;->a:Landroidx/camera/view/PreviewView;

    .line 6
    .line 7
    iget-object v0, v0, Landroidx/camera/view/PreviewView;->f:Ljava/util/concurrent/atomic/AtomicReference;

    .line 8
    .line 9
    iget-object v1, p0, Lvqp;->c:Ljava/lang/Object;

    .line 10
    .line 11
    invoke-static {v0, v1}, La;->y(Ljava/util/concurrent/atomic/AtomicReference;Ljava/lang/Object;)Z

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    if-eqz v0, :cond_0

    .line 16
    .line 17
    sget-object v0, Layt;->a:Layt;

    .line 18
    .line 19
    move-object v2, v1

    .line 20
    check-cast v2, Layo;

    .line 21
    .line 22
    invoke-virtual {v2, v0}, Layo;->c(Layt;)V

    .line 23
    .line 24
    .line 25
    :cond_0
    iget-object p0, p0, Lvqp;->a:Ljava/lang/Object;

    .line 26
    .line 27
    move-object v0, v1

    .line 28
    check-cast v0, Layo;

    .line 29
    .line 30
    invoke-virtual {v0}, Layo;->b()V

    .line 31
    .line 32
    .line 33
    invoke-interface {p0}, Laqf;->e()Lasb;

    .line 34
    .line 35
    .line 36
    move-result-object p0

    .line 37
    move-object v0, p0

    .line 38
    check-cast v0, Larx;

    .line 39
    .line 40
    iget-object v0, v0, Larx;->b:Ljava/util/Map;

    .line 41
    .line 42
    monitor-enter v0

    .line 43
    :try_start_0
    invoke-interface {v0, v1}, Ljava/util/Map;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 44
    .line 45
    .line 46
    invoke-interface {v0}, Ljava/util/Map;->isEmpty()Z

    .line 47
    .line 48
    .line 49
    move-result v1

    .line 50
    if-eqz v1, :cond_1

    .line 51
    .line 52
    invoke-static {}, Laus;->a()Ljava/util/concurrent/ScheduledExecutorService;

    .line 53
    .line 54
    .line 55
    move-result-object v1

    .line 56
    new-instance v2, Laos;

    .line 57
    .line 58
    const/16 v3, 0x9

    .line 59
    .line 60
    invoke-direct {v2, p0, v3}, Laos;-><init>(Ljava/lang/Object;I)V

    .line 61
    .line 62
    .line 63
    invoke-interface {v1, v2}, Ljava/util/concurrent/ScheduledExecutorService;->execute(Ljava/lang/Runnable;)V

    .line 64
    .line 65
    .line 66
    :cond_1
    monitor-exit v0

    .line 67
    return-void

    .line 68
    :goto_0
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 69
    throw p0

    .line 70
    :catchall_0
    move-exception p0

    .line 71
    goto :goto_0
.end method
