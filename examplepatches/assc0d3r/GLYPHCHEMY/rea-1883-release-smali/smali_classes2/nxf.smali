.class public final synthetic Lnxf;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/animation/ValueAnimator$AnimatorUpdateListener;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;I)V
    .locals 0

    .line 1
    iput p2, p0, Lnxf;->$cid:I

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lnxf;->a:Ljava/lang/Object;

    .line 7
    .line 8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public constructor <init>(Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;I[B)V
    .locals 0

    .line 14
    iput p2, p0, Lnxf;->$cid:I

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lnxf;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;I[C)V
    .locals 0

    .line 15
    iput p2, p0, Lnxf;->$cid:I

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lnxf;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;I[S)V
    .locals 0

    .line 16
    iput p2, p0, Lnxf;->$cid:I

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lnxf;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 12
    iput p2, p0, Lnxf;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lnxf;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Lpry;I[B)V
    .locals 0

    .line 13
    iput p2, p0, Lnxf;->$cid:I

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lnxf;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method private static final a(Landroid/view/View;F)V
    .locals 0

    .line 1
    if-eqz p0, :cond_0

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Landroid/view/View;->setScaleX(F)V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0, p1}, Landroid/view/View;->setScaleY(F)V

    .line 7
    .line 8
    .line 9
    :cond_0
    return-void
.end method


# virtual methods
.method public final onAnimationUpdate(Landroid/animation/ValueAnimator;)V
    .locals 5

    .line 1
    iget v0, p0, Lnxf;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    const/high16 v2, 0x3f800000    # 1.0f

    .line 5
    .line 6
    packed-switch v0, :pswitch_data_0

    .line 7
    .line 8
    .line 9
    invoke-virtual {p1}, Landroid/animation/ValueAnimator;->getAnimatedValue()Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    move-result-object p1

    .line 13
    check-cast p1, Ljava/lang/Float;

    .line 14
    .line 15
    invoke-virtual {p1}, Ljava/lang/Float;->floatValue()F

    .line 16
    .line 17
    .line 18
    move-result p1

    .line 19
    iget-object p0, p0, Lnxf;->a:Ljava/lang/Object;

    .line 20
    .line 21
    check-cast p0, Lwfb;

    .line 22
    .line 23
    iget-object p0, p0, Lwfb;->h:Lcom/google/android/material/internal/CheckableImageButton;

    .line 24
    .line 25
    invoke-virtual {p0, p1}, Lcom/google/android/material/internal/CheckableImageButton;->setAlpha(F)V

    .line 26
    .line 27
    .line 28
    return-void

    .line 29
    :pswitch_0
    invoke-virtual {p1}, Landroid/animation/ValueAnimator;->getAnimatedValue()Ljava/lang/Object;

    .line 30
    .line 31
    .line 32
    move-result-object p1

    .line 33
    check-cast p1, Ljava/lang/Float;

    .line 34
    .line 35
    invoke-virtual {p1}, Ljava/lang/Float;->floatValue()F

    .line 36
    .line 37
    .line 38
    move-result p1

    .line 39
    iget-object p0, p0, Lnxf;->a:Ljava/lang/Object;

    .line 40
    .line 41
    check-cast p0, Lwee;

    .line 42
    .line 43
    iget-object v0, p0, Lwee;->d:Ljava/util/List;

    .line 44
    .line 45
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 46
    .line 47
    .line 48
    move-result-object v0

    .line 49
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 50
    .line 51
    .line 52
    move-result v1

    .line 53
    if-eqz v1, :cond_0

    .line 54
    .line 55
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 56
    .line 57
    .line 58
    move-result-object v1

    .line 59
    check-cast v1, Lwgg;

    .line 60
    .line 61
    iput p1, v1, Lwgg;->j:F

    .line 62
    .line 63
    iput p1, v1, Lwgg;->k:F

    .line 64
    .line 65
    const/4 v3, 0x0

    .line 66
    const v4, 0x3e428f5c    # 0.19f

    .line 67
    .line 68
    .line 69
    invoke-static {v3, v2, v4, v2, p1}, Lvtz;->a(FFFFF)F

    .line 70
    .line 71
    .line 72
    move-result v3

    .line 73
    iput v3, v1, Lwgg;->n:F

    .line 74
    .line 75
    invoke-virtual {v1}, Lwcw;->invalidateSelf()V

    .line 76
    .line 77
    .line 78
    goto :goto_0

    .line 79
    :cond_0
    invoke-virtual {p0}, Lwee;->postInvalidateOnAnimation()V

    .line 80
    .line 81
    .line 82
    return-void

    .line 83
    :pswitch_1
    iget-object p0, p0, Lnxf;->a:Ljava/lang/Object;

    .line 84
    .line 85
    check-cast p0, Lwbi;

    .line 86
    .line 87
    iget-object p1, p0, Lwbi;->e:Landroid/animation/TimeInterpolator;

    .line 88
    .line 89
    iget-object v0, p0, Lwbi;->d:Landroid/animation/ValueAnimator;

    .line 90
    .line 91
    invoke-virtual {v0}, Landroid/animation/ValueAnimator;->getAnimatedFraction()F

    .line 92
    .line 93
    .line 94
    move-result v0

    .line 95
    invoke-interface {p1, v0}, Landroid/animation/TimeInterpolator;->getInterpolation(F)F

    .line 96
    .line 97
    .line 98
    move-result p1

    .line 99
    iget-object p0, p0, Lwbi;->b:Lwbn;

    .line 100
    .line 101
    iput p1, p0, Lwbn;->e:F

    .line 102
    .line 103
    return-void

    .line 104
    :pswitch_2
    invoke-virtual {p1}, Landroid/animation/ValueAnimator;->getAnimatedValue()Ljava/lang/Object;

    .line 105
    .line 106
    .line 107
    move-result-object p1

    .line 108
    check-cast p1, Ljava/lang/Float;

    .line 109
    .line 110
    invoke-virtual {p1}, Ljava/lang/Float;->floatValue()F

    .line 111
    .line 112
    .line 113
    move-result p1

    .line 114
    const/high16 v0, 0x437f0000    # 255.0f

    .line 115
    .line 116
    mul-float/2addr v0, p1

    .line 117
    iget-object p0, p0, Lnxf;->a:Ljava/lang/Object;

    .line 118
    .line 119
    check-cast p0, Lvwm;

    .line 120
    .line 121
    iget-object v1, p0, Lvwm;->l:Landroid/graphics/drawable/Drawable;

    .line 122
    .line 123
    float-to-int v0, v0

    .line 124
    invoke-virtual {v1, v0}, Landroid/graphics/drawable/Drawable;->setAlpha(I)V

    .line 125
    .line 126
    .line 127
    iput p1, p0, Lvwm;->v:F

    .line 128
    .line 129
    return-void

    .line 130
    :pswitch_3
    invoke-virtual {p1}, Landroid/animation/ValueAnimator;->getAnimatedValue()Ljava/lang/Object;

    .line 131
    .line 132
    .line 133
    move-result-object p1

    .line 134
    check-cast p1, Ljava/lang/Float;

    .line 135
    .line 136
    invoke-virtual {p1}, Ljava/lang/Float;->floatValue()F

    .line 137
    .line 138
    .line 139
    move-result p1

    .line 140
    iget-object p0, p0, Lnxf;->a:Ljava/lang/Object;

    .line 141
    .line 142
    check-cast p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;

    .line 143
    .line 144
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->c:Landroid/widget/ImageView;

    .line 145
    .line 146
    invoke-virtual {v0, p1}, Landroid/widget/ImageView;->setScaleX(F)V

    .line 147
    .line 148
    .line 149
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->c:Landroid/widget/ImageView;

    .line 150
    .line 151
    invoke-virtual {p0, p1}, Landroid/widget/ImageView;->setScaleY(F)V

    .line 152
    .line 153
    .line 154
    return-void

    .line 155
    :pswitch_4
    iget-object p0, p0, Lnxf;->a:Ljava/lang/Object;

    .line 156
    .line 157
    check-cast p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;

    .line 158
    .line 159
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->e:Ltou;

    .line 160
    .line 161
    invoke-virtual {p1}, Landroid/animation/ValueAnimator;->getAnimatedValue()Ljava/lang/Object;

    .line 162
    .line 163
    .line 164
    move-result-object p1

    .line 165
    check-cast p1, Ljava/lang/Float;

    .line 166
    .line 167
    invoke-virtual {p1}, Ljava/lang/Float;->floatValue()F

    .line 168
    .line 169
    .line 170
    move-result p1

    .line 171
    iput p1, v0, Ltou;->d:F

    .line 172
    .line 173
    iget-object p1, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->e:Ltou;

    .line 174
    .line 175
    invoke-virtual {p1}, Ltou;->a()Landroid/graphics/Rect;

    .line 176
    .line 177
    .line 178
    move-result-object p1

    .line 179
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->d:Ltot;

    .line 180
    .line 181
    invoke-virtual {p0, p1}, Ltot;->setBounds(Landroid/graphics/Rect;)V

    .line 182
    .line 183
    .line 184
    return-void

    .line 185
    :pswitch_5
    iget-object p0, p0, Lnxf;->a:Ljava/lang/Object;

    .line 186
    .line 187
    check-cast p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;

    .line 188
    .line 189
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->e:Ltou;

    .line 190
    .line 191
    invoke-virtual {p1}, Landroid/animation/ValueAnimator;->getAnimatedValue()Ljava/lang/Object;

    .line 192
    .line 193
    .line 194
    move-result-object p1

    .line 195
    check-cast p1, Ljava/lang/Float;

    .line 196
    .line 197
    invoke-virtual {p1}, Ljava/lang/Float;->floatValue()F

    .line 198
    .line 199
    .line 200
    move-result p1

    .line 201
    iput p1, v0, Ltou;->e:F

    .line 202
    .line 203
    iget-object p1, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->e:Ltou;

    .line 204
    .line 205
    invoke-virtual {p1}, Ltou;->a()Landroid/graphics/Rect;

    .line 206
    .line 207
    .line 208
    move-result-object p1

    .line 209
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->d:Ltot;

    .line 210
    .line 211
    invoke-virtual {p0, p1}, Ltot;->setBounds(Landroid/graphics/Rect;)V

    .line 212
    .line 213
    .line 214
    return-void

    .line 215
    :pswitch_6
    iget-object p0, p0, Lnxf;->a:Ljava/lang/Object;

    .line 216
    .line 217
    check-cast p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;

    .line 218
    .line 219
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->e:Ltou;

    .line 220
    .line 221
    invoke-virtual {p1}, Landroid/animation/ValueAnimator;->getAnimatedValue()Ljava/lang/Object;

    .line 222
    .line 223
    .line 224
    move-result-object p1

    .line 225
    check-cast p1, Ljava/lang/Float;

    .line 226
    .line 227
    invoke-virtual {p1}, Ljava/lang/Float;->floatValue()F

    .line 228
    .line 229
    .line 230
    move-result p1

    .line 231
    iput p1, v0, Ltou;->f:F

    .line 232
    .line 233
    iget-object p1, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->e:Ltou;

    .line 234
    .line 235
    invoke-virtual {p1}, Ltou;->a()Landroid/graphics/Rect;

    .line 236
    .line 237
    .line 238
    move-result-object p1

    .line 239
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/widgets/DragConfirmationPopupView;->d:Ltot;

    .line 240
    .line 241
    invoke-virtual {p0, p1}, Ltot;->setBounds(Landroid/graphics/Rect;)V

    .line 242
    .line 243
    .line 244
    return-void

    .line 245
    :pswitch_7
    sget-object v0, Lrtj;->a:Lj$/time/Duration;

    .line 246
    .line 247
    invoke-virtual {p1}, Landroid/animation/ValueAnimator;->getAnimatedValue()Ljava/lang/Object;

    .line 248
    .line 249
    .line 250
    move-result-object p1

    .line 251
    check-cast p1, Ljava/lang/Integer;

    .line 252
    .line 253
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 254
    .line 255
    .line 256
    move-result p1

    .line 257
    iget-object p0, p0, Lnxf;->a:Ljava/lang/Object;

    .line 258
    .line 259
    check-cast p0, Lrtk;

    .line 260
    .line 261
    invoke-virtual {p0, p1}, Lrtk;->b(I)V

    .line 262
    .line 263
    .line 264
    return-void

    .line 265
    :pswitch_8
    sget-object v0, Lrtj;->a:Lj$/time/Duration;

    .line 266
    .line 267
    invoke-virtual {p1}, Landroid/animation/ValueAnimator;->getAnimatedValue()Ljava/lang/Object;

    .line 268
    .line 269
    .line 270
    move-result-object p1

    .line 271
    check-cast p1, Ljava/lang/Float;

    .line 272
    .line 273
    invoke-virtual {p1}, Ljava/lang/Float;->floatValue()F

    .line 274
    .line 275
    .line 276
    move-result p1

    .line 277
    iget-object p0, p0, Lnxf;->a:Ljava/lang/Object;

    .line 278
    .line 279
    check-cast p0, Lrtk;

    .line 280
    .line 281
    iput p1, p0, Lrtk;->i:F

    .line 282
    .line 283
    iput-boolean v1, p0, Lrtk;->j:Z

    .line 284
    .line 285
    invoke-virtual {p0}, Lrtk;->invalidateSelf()V

    .line 286
    .line 287
    .line 288
    return-void

    .line 289
    :pswitch_9
    sget-object v0, Lrtj;->a:Lj$/time/Duration;

    .line 290
    .line 291
    invoke-virtual {p1}, Landroid/animation/ValueAnimator;->getAnimatedValue()Ljava/lang/Object;

    .line 292
    .line 293
    .line 294
    move-result-object p1

    .line 295
    check-cast p1, Ljava/lang/Integer;

    .line 296
    .line 297
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 298
    .line 299
    .line 300
    move-result p1

    .line 301
    iget-object p0, p0, Lnxf;->a:Ljava/lang/Object;

    .line 302
    .line 303
    check-cast p0, Lrtk;

    .line 304
    .line 305
    invoke-virtual {p0, p1}, Lrtk;->b(I)V

    .line 306
    .line 307
    .line 308
    return-void

    .line 309
    :pswitch_a
    invoke-virtual {p1}, Landroid/animation/ValueAnimator;->getAnimatedValue()Ljava/lang/Object;

    .line 310
    .line 311
    .line 312
    move-result-object p1

    .line 313
    check-cast p1, Ljava/lang/Integer;

    .line 314
    .line 315
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 316
    .line 317
    .line 318
    move-result p1

    .line 319
    iget-object p0, p0, Lnxf;->a:Ljava/lang/Object;

    .line 320
    .line 321
    check-cast p0, Landroid/graphics/drawable/ColorDrawable;

    .line 322
    .line 323
    invoke-virtual {p0, p1}, Landroid/graphics/drawable/ColorDrawable;->setColor(I)V

    .line 324
    .line 325
    .line 326
    return-void

    .line 327
    :pswitch_b
    invoke-virtual {p1}, Landroid/animation/ValueAnimator;->getAnimatedValue()Ljava/lang/Object;

    .line 328
    .line 329
    .line 330
    move-result-object p1

    .line 331
    check-cast p1, Ljava/lang/Integer;

    .line 332
    .line 333
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 334
    .line 335
    .line 336
    move-result p1

    .line 337
    iget-object p0, p0, Lnxf;->a:Ljava/lang/Object;

    .line 338
    .line 339
    check-cast p0, Landroid/graphics/drawable/ColorDrawable;

    .line 340
    .line 341
    invoke-virtual {p0, p1}, Landroid/graphics/drawable/ColorDrawable;->setColor(I)V

    .line 342
    .line 343
    .line 344
    return-void

    .line 345
    :pswitch_c
    invoke-virtual {p1}, Landroid/animation/ValueAnimator;->getAnimatedValue()Ljava/lang/Object;

    .line 346
    .line 347
    .line 348
    move-result-object p1

    .line 349
    check-cast p1, Ljava/lang/Float;

    .line 350
    .line 351
    invoke-virtual {p1}, Ljava/lang/Float;->floatValue()F

    .line 352
    .line 353
    .line 354
    move-result p1

    .line 355
    iget-object p0, p0, Lnxf;->a:Ljava/lang/Object;

    .line 356
    .line 357
    check-cast p0, Lprx;

    .line 358
    .line 359
    iget v0, p0, Lprx;->a:F

    .line 360
    .line 361
    iget v1, p0, Lprx;->c:I

    .line 362
    .line 363
    int-to-float v1, v1

    .line 364
    sub-float/2addr v1, v0

    .line 365
    mul-float/2addr v1, p1

    .line 366
    add-float/2addr v0, v1

    .line 367
    iget v1, p0, Lprx;->b:F

    .line 368
    .line 369
    iget v2, p0, Lprx;->d:I

    .line 370
    .line 371
    int-to-float v2, v2

    .line 372
    sub-float/2addr v2, v1

    .line 373
    mul-float/2addr p1, v2

    .line 374
    add-float/2addr v1, p1

    .line 375
    const/4 p1, 0x0

    .line 376
    invoke-virtual {p0, v0, v1, p1}, Lprx;->a(FFZ)V

    .line 377
    .line 378
    .line 379
    return-void

    .line 380
    :pswitch_d
    invoke-virtual {p1}, Landroid/animation/ValueAnimator;->getAnimatedValue()Ljava/lang/Object;

    .line 381
    .line 382
    .line 383
    move-result-object p1

    .line 384
    check-cast p1, Ljava/lang/Float;

    .line 385
    .line 386
    invoke-virtual {p1}, Ljava/lang/Float;->floatValue()F

    .line 387
    .line 388
    .line 389
    move-result p1

    .line 390
    iget-object p0, p0, Lnxf;->a:Ljava/lang/Object;

    .line 391
    .line 392
    check-cast p0, Lpry;

    .line 393
    .line 394
    iget-object v0, p0, Lpry;->S:Landroid/view/View;

    .line 395
    .line 396
    invoke-static {v0, p1}, Lnxf;->a(Landroid/view/View;F)V

    .line 397
    .line 398
    .line 399
    iget-object v0, p0, Lpry;->R:Landroid/view/View;

    .line 400
    .line 401
    invoke-static {v0, p1}, Lnxf;->a(Landroid/view/View;F)V

    .line 402
    .line 403
    .line 404
    iget-object v0, p0, Lpry;->U:Landroid/view/View;

    .line 405
    .line 406
    invoke-static {v0, p1}, Lnxf;->a(Landroid/view/View;F)V

    .line 407
    .line 408
    .line 409
    iget-object v0, p0, Lpry;->T:Landroid/view/View;

    .line 410
    .line 411
    invoke-static {v0, p1}, Lnxf;->a(Landroid/view/View;F)V

    .line 412
    .line 413
    .line 414
    iget-object p0, p0, Lpry;->D:Lptd;

    .line 415
    .line 416
    invoke-interface {p0}, Lptd;->E()Landroid/view/View;

    .line 417
    .line 418
    .line 419
    move-result-object v0

    .line 420
    invoke-static {v0, p1}, Lpry;->s(Landroid/view/View;F)V

    .line 421
    .line 422
    .line 423
    sub-float/2addr v2, p1

    .line 424
    invoke-interface {p0}, Lptd;->F()Landroid/view/View;

    .line 425
    .line 426
    .line 427
    move-result-object p1

    .line 428
    invoke-static {p1, v2}, Lpry;->s(Landroid/view/View;F)V

    .line 429
    .line 430
    .line 431
    invoke-interface {p0}, Lptd;->D()Landroid/view/View;

    .line 432
    .line 433
    .line 434
    move-result-object p0

    .line 435
    invoke-static {p0, v2}, Lpry;->s(Landroid/view/View;F)V

    .line 436
    .line 437
    .line 438
    return-void

    .line 439
    :pswitch_e
    invoke-virtual {p1}, Landroid/animation/ValueAnimator;->getAnimatedValue()Ljava/lang/Object;

    .line 440
    .line 441
    .line 442
    move-result-object p1

    .line 443
    check-cast p1, Ljava/lang/Float;

    .line 444
    .line 445
    invoke-virtual {p1}, Ljava/lang/Float;->floatValue()F

    .line 446
    .line 447
    .line 448
    move-result p1

    .line 449
    iget-object p0, p0, Lnxf;->a:Ljava/lang/Object;

    .line 450
    .line 451
    check-cast p0, Lpry;

    .line 452
    .line 453
    iget-object v0, p0, Lpry;->M:Landroid/view/View;

    .line 454
    .line 455
    invoke-static {v0, p1}, Lpry;->s(Landroid/view/View;F)V

    .line 456
    .line 457
    .line 458
    iget-object p0, p0, Lpry;->D:Lptd;

    .line 459
    .line 460
    invoke-interface {p0}, Lptd;->E()Landroid/view/View;

    .line 461
    .line 462
    .line 463
    move-result-object v0

    .line 464
    invoke-static {v0, p1}, Lpry;->s(Landroid/view/View;F)V

    .line 465
    .line 466
    .line 467
    sub-float/2addr v2, p1

    .line 468
    invoke-interface {p0}, Lptd;->F()Landroid/view/View;

    .line 469
    .line 470
    .line 471
    move-result-object p1

    .line 472
    invoke-static {p1, v2}, Lpry;->s(Landroid/view/View;F)V

    .line 473
    .line 474
    .line 475
    invoke-interface {p0}, Lptd;->D()Landroid/view/View;

    .line 476
    .line 477
    .line 478
    move-result-object p0

    .line 479
    invoke-static {p0, v2}, Lpry;->s(Landroid/view/View;F)V

    .line 480
    .line 481
    .line 482
    goto :goto_1

    .line 483
    :pswitch_f
    const-string v0, "it"

    .line 484
    .line 485
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 486
    .line 487
    .line 488
    invoke-virtual {p1}, Landroid/animation/ValueAnimator;->getAnimatedValue()Ljava/lang/Object;

    .line 489
    .line 490
    .line 491
    move-result-object p1

    .line 492
    const-string v0, "null cannot be cast to non-null type kotlin.Float"

    .line 493
    .line 494
    invoke-static {p1, v0}, Lacyo;->d(Ljava/lang/Object;Ljava/lang/String;)V

    .line 495
    .line 496
    .line 497
    check-cast p1, Ljava/lang/Float;

    .line 498
    .line 499
    invoke-virtual {p1}, Ljava/lang/Float;->floatValue()F

    .line 500
    .line 501
    .line 502
    move-result p1

    .line 503
    iget-object p0, p0, Lnxf;->a:Ljava/lang/Object;

    .line 504
    .line 505
    check-cast p0, Loon;

    .line 506
    .line 507
    iget-object v0, p0, Loon;->c:Lool;

    .line 508
    .line 509
    invoke-virtual {v0, p1}, Lool;->b(F)V

    .line 510
    .line 511
    .line 512
    invoke-virtual {p0}, Loon;->invalidate()V

    .line 513
    .line 514
    .line 515
    goto :goto_1

    .line 516
    :pswitch_10
    invoke-virtual {p1}, Landroid/animation/ValueAnimator;->getAnimatedValue()Ljava/lang/Object;

    .line 517
    .line 518
    .line 519
    move-result-object p1

    .line 520
    check-cast p1, Ljava/lang/Float;

    .line 521
    .line 522
    invoke-virtual {p1}, Ljava/lang/Float;->floatValue()F

    .line 523
    .line 524
    .line 525
    move-result p1

    .line 526
    iget-object p0, p0, Lnxf;->a:Ljava/lang/Object;

    .line 527
    .line 528
    check-cast p0, Lnxk;

    .line 529
    .line 530
    iget-object p0, p0, Lnxk;->G:Lcom/google/android/libraries/inputmethod/animatedview/AnimatedImageView;

    .line 531
    .line 532
    invoke-static {p0, p1}, Ltrw;->C(Landroid/view/View;F)V

    .line 533
    .line 534
    .line 535
    goto :goto_1

    .line 536
    :pswitch_11
    invoke-virtual {p1}, Landroid/animation/ValueAnimator;->getAnimatedValue()Ljava/lang/Object;

    .line 537
    .line 538
    .line 539
    move-result-object p1

    .line 540
    check-cast p1, Ljava/lang/Float;

    .line 541
    .line 542
    invoke-virtual {p1}, Ljava/lang/Float;->floatValue()F

    .line 543
    .line 544
    .line 545
    move-result p1

    .line 546
    iget-object p0, p0, Lnxf;->a:Ljava/lang/Object;

    .line 547
    .line 548
    check-cast p0, Lnxk;

    .line 549
    .line 550
    iget-object p0, p0, Lnxk;->F:Lcom/airbnb/lottie/LottieAnimationView;

    .line 551
    .line 552
    invoke-virtual {p0, p1, v1}, Lcom/airbnb/lottie/LottieAnimationView;->m(FZ)V

    .line 553
    .line 554
    .line 555
    goto :goto_1

    .line 556
    :pswitch_12
    invoke-virtual {p1}, Landroid/animation/ValueAnimator;->getAnimatedValue()Ljava/lang/Object;

    .line 557
    .line 558
    .line 559
    move-result-object p1

    .line 560
    check-cast p1, Ljava/lang/Integer;

    .line 561
    .line 562
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 563
    .line 564
    .line 565
    move-result p1

    .line 566
    int-to-float p1, p1

    .line 567
    iget-object p0, p0, Lnxf;->a:Ljava/lang/Object;

    .line 568
    .line 569
    check-cast p0, Landroid/view/View;

    .line 570
    .line 571
    invoke-virtual {p0, p1}, Landroid/view/View;->setTranslationY(F)V

    .line 572
    .line 573
    .line 574
    goto :goto_1

    .line 575
    :pswitch_13
    invoke-virtual {p1}, Landroid/animation/ValueAnimator;->getAnimatedValue()Ljava/lang/Object;

    .line 576
    .line 577
    .line 578
    move-result-object p1

    .line 579
    check-cast p1, Ljava/lang/Float;

    .line 580
    .line 581
    invoke-virtual {p1}, Ljava/lang/Float;->floatValue()F

    .line 582
    .line 583
    .line 584
    move-result p1

    .line 585
    iget-object p0, p0, Lnxf;->a:Ljava/lang/Object;

    .line 586
    .line 587
    check-cast p0, Lnxk;

    .line 588
    .line 589
    iget-object v0, p0, Lnxk;->B:Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;

    .line 590
    .line 591
    invoke-static {v0, p1}, Ltrw;->C(Landroid/view/View;F)V

    .line 592
    .line 593
    .line 594
    iget-object p0, p0, Lnxk;->C:Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;

    .line 595
    .line 596
    invoke-static {p0, p1}, Ltrw;->C(Landroid/view/View;F)V

    .line 597
    .line 598
    .line 599
    :goto_1
    return-void

    .line 600
    nop

    .line 601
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
