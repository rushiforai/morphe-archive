.class public final Lpmp;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/view/View$OnClickListener;


# instance fields
.field private final synthetic $cid:I

.field final synthetic a:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lcom/google/android/libraries/inputmethod/inputview/KeyboardSideFrame;I)V
    .locals 0

    .line 13
    iput p2, p0, Lpmp;->$cid:I

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lpmp;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Lcom/google/android/libraries/inputmethod/inputview/KeyboardSideFrame;I[B)V
    .locals 0

    .line 1
    iput p2, p0, Lpmp;->$cid:I

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lpmp;->a:Ljava/lang/Object;

    .line 7
    .line 8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 12
    iput p2, p0, Lpmp;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lpmp;->a:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final onClick(Landroid/view/View;)V
    .locals 10

    .line 1
    iget v0, p0, Lpmp;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/4 v2, 0x0

    .line 5
    const/4 v3, 0x1

    .line 6
    packed-switch v0, :pswitch_data_0

    .line 7
    .line 8
    .line 9
    iget-object p0, p0, Lpmp;->a:Ljava/lang/Object;

    .line 10
    .line 11
    check-cast p0, Lcom/google/android/libraries/inputmethod/preferencewidgets/CustomSelectorWithWidgetPreference;

    .line 12
    .line 13
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/preferencewidgets/CustomSelectorWithWidgetPreference;->ap()V

    .line 14
    .line 15
    .line 16
    return-void

    .line 17
    :pswitch_0
    iget-object p0, p0, Lpmp;->a:Ljava/lang/Object;

    .line 18
    .line 19
    check-cast p0, Lqwg;

    .line 20
    .line 21
    iget-object v0, p0, Lqwg;->s:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 22
    .line 23
    if-eqz v0, :cond_0

    .line 24
    .line 25
    iget-object v4, v0, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->W:Landroid/view/View;

    .line 26
    .line 27
    if-eqz v4, :cond_0

    .line 28
    .line 29
    iget-object v4, v0, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->V:[F

    .line 30
    .line 31
    invoke-virtual {p1}, Landroid/view/View;->getWidth()I

    .line 32
    .line 33
    .line 34
    move-result v5

    .line 35
    int-to-float v5, v5

    .line 36
    const/high16 v6, 0x40000000    # 2.0f

    .line 37
    .line 38
    div-float/2addr v5, v6

    .line 39
    aput v5, v4, v2

    .line 40
    .line 41
    invoke-virtual {p1}, Landroid/view/View;->getHeight()I

    .line 42
    .line 43
    .line 44
    move-result v5

    .line 45
    int-to-float v5, v5

    .line 46
    div-float/2addr v5, v6

    .line 47
    aput v5, v4, v3

    .line 48
    .line 49
    invoke-static {v4, p1, v0}, Ltrw;->k([FLandroid/view/View;Landroid/view/View;)Landroid/view/View;

    .line 50
    .line 51
    .line 52
    aget p1, v4, v2

    .line 53
    .line 54
    aget v2, v4, v3

    .line 55
    .line 56
    invoke-virtual {v0, p1, v2, v3}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->M(FFI)V

    .line 57
    .line 58
    .line 59
    :cond_0
    iget-object p1, p0, Lqwg;->t:Ljava/lang/Runnable;

    .line 60
    .line 61
    if-eqz p1, :cond_5

    .line 62
    .line 63
    iput-object v1, p0, Lqwg;->t:Ljava/lang/Runnable;

    .line 64
    .line 65
    invoke-interface {p1}, Ljava/lang/Runnable;->run()V

    .line 66
    .line 67
    .line 68
    return-void

    .line 69
    :pswitch_1
    invoke-static {v3}, Lqvf;->a(Z)V

    .line 70
    .line 71
    .line 72
    iget-object p0, p0, Lpmp;->a:Ljava/lang/Object;

    .line 73
    .line 74
    sget-object p1, Lqvs;->d:Lqvs;

    .line 75
    .line 76
    new-array v0, v2, [Ljava/lang/Object;

    .line 77
    .line 78
    invoke-interface {p0, p1, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 79
    .line 80
    .line 81
    return-void

    .line 82
    :pswitch_2
    iget-object p0, p0, Lpmp;->a:Ljava/lang/Object;

    .line 83
    .line 84
    check-cast p0, Lcom/google/android/libraries/inputmethod/personaldictionary/preference/AbstractPersonalDictionaryWordEditFragment;

    .line 85
    .line 86
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/personaldictionary/preference/AbstractPersonalDictionaryWordEditFragment;->b:Landroid/widget/EditText;

    .line 87
    .line 88
    if-eqz p0, :cond_5

    .line 89
    .line 90
    invoke-virtual {p0}, Landroid/widget/EditText;->requestFocus()Z

    .line 91
    .line 92
    .line 93
    return-void

    .line 94
    :pswitch_3
    iget-object p0, p0, Lpmp;->a:Ljava/lang/Object;

    .line 95
    .line 96
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 97
    .line 98
    .line 99
    const-string p0, "font_size_banner"

    .line 100
    .line 101
    invoke-static {p0, v3, v3}, Loyh;->a(Ljava/lang/String;ZZ)V

    .line 102
    .line 103
    .line 104
    return-void

    .line 105
    :pswitch_4
    invoke-static {}, Lqht;->b()Lqhw;

    .line 106
    .line 107
    .line 108
    move-result-object p1

    .line 109
    sget-object v0, Lqit;->u:Lqit;

    .line 110
    .line 111
    new-array v1, v2, [Ljava/lang/Object;

    .line 112
    .line 113
    invoke-interface {p1, v0, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 114
    .line 115
    .line 116
    iget-object p0, p0, Lpmp;->a:Ljava/lang/Object;

    .line 117
    .line 118
    check-cast p0, Lpzd;

    .line 119
    .line 120
    invoke-virtual {p0}, Lpzd;->getContext()Landroid/content/Context;

    .line 121
    .line 122
    .line 123
    move-result-object p0

    .line 124
    check-cast p0, Lpzc;

    .line 125
    .line 126
    invoke-virtual {p0}, Lpzc;->finish()V

    .line 127
    .line 128
    .line 129
    return-void

    .line 130
    :pswitch_5
    iget-object p0, p0, Lpmp;->a:Ljava/lang/Object;

    .line 131
    .line 132
    check-cast p0, Lpzc;

    .line 133
    .line 134
    invoke-virtual {p0}, Lpzc;->finish()V

    .line 135
    .line 136
    .line 137
    return-void

    .line 138
    :pswitch_6
    iget-object p0, p0, Lpmp;->a:Ljava/lang/Object;

    .line 139
    .line 140
    check-cast p0, Lpzc;

    .line 141
    .line 142
    iget-object p1, p0, Lpzc;->r:Lcom/google/android/libraries/inputmethod/widgets/BidiViewPager;

    .line 143
    .line 144
    if-eqz p1, :cond_5

    .line 145
    .line 146
    invoke-virtual {p1}, Lcql;->a()I

    .line 147
    .line 148
    .line 149
    move-result p1

    .line 150
    iget-object v0, p0, Lpzc;->w:[I

    .line 151
    .line 152
    array-length v0, v0

    .line 153
    add-int/lit8 v0, v0, -0x1

    .line 154
    .line 155
    iget-object p0, p0, Lpzc;->r:Lcom/google/android/libraries/inputmethod/widgets/BidiViewPager;

    .line 156
    .line 157
    if-eq p1, v0, :cond_1

    .line 158
    .line 159
    add-int/lit8 v0, p1, 0x1

    .line 160
    .line 161
    :cond_1
    invoke-virtual {p0, v0}, Lcql;->l(I)V

    .line 162
    .line 163
    .line 164
    return-void

    .line 165
    :pswitch_7
    iget-object p0, p0, Lpmp;->a:Ljava/lang/Object;

    .line 166
    .line 167
    check-cast p0, Lpzc;

    .line 168
    .line 169
    invoke-virtual {p0}, Lpzc;->finish()V

    .line 170
    .line 171
    .line 172
    return-void

    .line 173
    :pswitch_8
    iget-object p0, p0, Lpmp;->a:Ljava/lang/Object;

    .line 174
    .line 175
    check-cast p0, Lpyy;

    .line 176
    .line 177
    iput-boolean v3, p0, Lpyy;->b:Z

    .line 178
    .line 179
    invoke-virtual {p0}, Lpyy;->b()V

    .line 180
    .line 181
    .line 182
    return-void

    .line 183
    :pswitch_9
    sget p1, Lpyi;->a:I

    .line 184
    .line 185
    iget-object p0, p0, Lpmp;->a:Ljava/lang/Object;

    .line 186
    .line 187
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 188
    .line 189
    .line 190
    return-void

    .line 191
    :pswitch_a
    iget-object p0, p0, Lpmp;->a:Ljava/lang/Object;

    .line 192
    .line 193
    check-cast p0, Lpup;

    .line 194
    .line 195
    iget-boolean p1, p0, Lpup;->b:Z

    .line 196
    .line 197
    xor-int/2addr p1, v3

    .line 198
    iput-boolean p1, p0, Lpup;->b:Z

    .line 199
    .line 200
    iget-object v0, p0, Lpup;->j:Lpsj;

    .line 201
    .line 202
    invoke-virtual {v0, p1}, Lpsj;->L(Z)V

    .line 203
    .line 204
    .line 205
    invoke-virtual {p0}, Lpup;->g()V

    .line 206
    .line 207
    .line 208
    return-void

    .line 209
    :pswitch_b
    invoke-static {}, Lpxk;->a()Lpxm;

    .line 210
    .line 211
    .line 212
    move-result-object p1

    .line 213
    invoke-interface {p1}, Lpxm;->h()Z

    .line 214
    .line 215
    .line 216
    move-result v0

    .line 217
    iget-object p0, p0, Lpmp;->a:Ljava/lang/Object;

    .line 218
    .line 219
    check-cast p0, Lpup;

    .line 220
    .line 221
    iget-object p0, p0, Lpup;->j:Lpsj;

    .line 222
    .line 223
    if-eqz v0, :cond_2

    .line 224
    .line 225
    iget-object v0, p0, Lpsj;->h:Landroid/view/View;

    .line 226
    .line 227
    invoke-interface {p1, v0, v2}, Lpxm;->d(Landroid/view/View;I)V

    .line 228
    .line 229
    .line 230
    :cond_2
    iget-object p0, p0, Lpsj;->l:Lptv;

    .line 231
    .line 232
    new-instance p1, Lqey;

    .line 233
    .line 234
    sget-object v0, Lqge;->b:Lqge;

    .line 235
    .line 236
    const v2, 0x7fffffff

    .line 237
    .line 238
    .line 239
    const/16 v3, -0x2785

    .line 240
    .line 241
    invoke-direct {p1, v3, v1, v0, v2}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 242
    .line 243
    .line 244
    invoke-static {p1}, Lojj;->d(Lqey;)Lojj;

    .line 245
    .line 246
    .line 247
    move-result-object p1

    .line 248
    invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J

    .line 249
    .line 250
    .line 251
    move-result-wide v0

    .line 252
    iput-wide v0, p1, Lojj;->j:J

    .line 253
    .line 254
    invoke-virtual {p0, p1}, Lptv;->P(Lojj;)V

    .line 255
    .line 256
    .line 257
    return-void

    .line 258
    :pswitch_c
    iget-object p0, p0, Lpmp;->a:Ljava/lang/Object;

    .line 259
    .line 260
    check-cast p0, Lpvk;

    .line 261
    .line 262
    iget-object p0, p0, Lpvk;->d:Ljava/lang/Runnable;

    .line 263
    .line 264
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 265
    .line 266
    .line 267
    return-void

    .line 268
    :pswitch_d
    iget-object p0, p0, Lpmp;->a:Ljava/lang/Object;

    .line 269
    .line 270
    check-cast p0, Lpvk;

    .line 271
    .line 272
    iget-object p0, p0, Lpvk;->d:Ljava/lang/Runnable;

    .line 273
    .line 274
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 275
    .line 276
    .line 277
    return-void

    .line 278
    :pswitch_e
    iget-object p0, p0, Lpmp;->a:Ljava/lang/Object;

    .line 279
    .line 280
    check-cast p0, Lpta;

    .line 281
    .line 282
    iget-object p0, p0, Lpta;->D:Lptd;

    .line 283
    .line 284
    invoke-interface {p0}, Lptd;->V()V

    .line 285
    .line 286
    .line 287
    return-void

    .line 288
    :pswitch_f
    iget-object p0, p0, Lpmp;->a:Ljava/lang/Object;

    .line 289
    .line 290
    check-cast p0, Lpta;

    .line 291
    .line 292
    invoke-virtual {p0}, Lpta;->k()V

    .line 293
    .line 294
    .line 295
    return-void

    .line 296
    :pswitch_10
    iget-object p0, p0, Lpmp;->a:Ljava/lang/Object;

    .line 297
    .line 298
    invoke-static {}, Lpxk;->a()Lpxm;

    .line 299
    .line 300
    .line 301
    move-result-object p1

    .line 302
    check-cast p0, Lprf;

    .line 303
    .line 304
    iget-object p0, p0, Lprf;->j:Lpsd;

    .line 305
    .line 306
    if-eqz p1, :cond_3

    .line 307
    .line 308
    invoke-interface {p1}, Lpxm;->h()Z

    .line 309
    .line 310
    .line 311
    move-result v0

    .line 312
    if-eqz v0, :cond_3

    .line 313
    .line 314
    iget-object v0, p0, Lpsd;->h:Landroid/view/View;

    .line 315
    .line 316
    invoke-interface {p1, v0, v2}, Lpxm;->d(Landroid/view/View;I)V

    .line 317
    .line 318
    .line 319
    :cond_3
    invoke-static {}, Lmtq;->a()Lmsa;

    .line 320
    .line 321
    .line 322
    move-result-object p1

    .line 323
    sget-object v0, Lmsa;->f:Lmsa;

    .line 324
    .line 325
    if-ne p1, v0, :cond_4

    .line 326
    .line 327
    invoke-static {}, Lmtq;->j()V

    .line 328
    .line 329
    .line 330
    goto :goto_0

    .line 331
    :cond_4
    iget-object p0, p0, Lpsd;->l:Lptv;

    .line 332
    .line 333
    invoke-static {}, Lplu;->a()V

    .line 334
    .line 335
    .line 336
    iget-object p0, p0, Lptv;->n:Lprd;

    .line 337
    .line 338
    invoke-virtual {p0}, Lprd;->b()V

    .line 339
    .line 340
    .line 341
    goto :goto_0

    .line 342
    :pswitch_11
    iget-object p0, p0, Lpmp;->a:Ljava/lang/Object;

    .line 343
    .line 344
    check-cast p0, Lprf;

    .line 345
    .line 346
    iget-object p0, p0, Lprf;->j:Lpsd;

    .line 347
    .line 348
    invoke-virtual {p0}, Lpux;->V()V

    .line 349
    .line 350
    .line 351
    goto :goto_0

    .line 352
    :pswitch_12
    iget-object p0, p0, Lpmp;->a:Ljava/lang/Object;

    .line 353
    .line 354
    check-cast p0, Lcom/google/android/libraries/inputmethod/inputview/KeyboardSideFrame;

    .line 355
    .line 356
    iget-object p1, p0, Lcom/google/android/libraries/inputmethod/inputview/KeyboardSideFrame;->f:Lpun;

    .line 357
    .line 358
    if-eqz p1, :cond_5

    .line 359
    .line 360
    invoke-virtual {p1, v3}, Lpux;->Y(Z)V

    .line 361
    .line 362
    .line 363
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/inputview/KeyboardSideFrame;->c:Landroid/view/View;

    .line 364
    .line 365
    if-eqz p0, :cond_5

    .line 366
    .line 367
    const/16 p1, 0x80

    .line 368
    .line 369
    invoke-virtual {p0, p1, v1}, Landroid/view/View;->performAccessibilityAction(ILandroid/os/Bundle;)Z

    .line 370
    .line 371
    .line 372
    goto :goto_0

    .line 373
    :pswitch_13
    iget-object p0, p0, Lpmp;->a:Ljava/lang/Object;

    .line 374
    .line 375
    check-cast p0, Lcom/google/android/libraries/inputmethod/inputview/KeyboardSideFrame;

    .line 376
    .line 377
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/inputview/KeyboardSideFrame;->f:Lpun;

    .line 378
    .line 379
    if-eqz p0, :cond_5

    .line 380
    .line 381
    iget-object p1, p0, Lpun;->l:Lptv;

    .line 382
    .line 383
    invoke-virtual {p1}, Lptv;->I()Landroid/content/Context;

    .line 384
    .line 385
    .line 386
    move-result-object p1

    .line 387
    iget p0, p0, Lpun;->p:I

    .line 388
    .line 389
    invoke-static {p1, p0}, Lcom/google/android/libraries/inputmethod/inputview/KeyboardSideFrame;->d(Landroid/content/Context;I)Ljava/lang/String;

    .line 390
    .line 391
    .line 392
    move-result-object v5

    .line 393
    const/4 v8, 0x0

    .line 394
    const/4 v9, 0x0

    .line 395
    const-string v4, "resize_disabled_toast"

    .line 396
    .line 397
    const/4 v7, 0x0

    .line 398
    move-object v6, v5

    .line 399
    invoke-static/range {v4 .. v9}, Lrxi;->b(Ljava/lang/String;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Landroid/view/View$OnClickListener;Landroid/view/View$OnClickListener;)Loyq;

    .line 400
    .line 401
    .line 402
    move-result-object p0

    .line 403
    const-wide/16 v0, 0x4

    .line 404
    .line 405
    invoke-static {v0, v1}, Lj$/time/Duration;->ofSeconds(J)Lj$/time/Duration;

    .line 406
    .line 407
    .line 408
    move-result-object p1

    .line 409
    invoke-virtual {p0, p1}, Loyq;->p(Lj$/time/Duration;)V

    .line 410
    .line 411
    .line 412
    invoke-virtual {p0, v3}, Loyq;->r(Z)V

    .line 413
    .line 414
    .line 415
    invoke-virtual {p0, v3}, Loyq;->m(Z)V

    .line 416
    .line 417
    .line 418
    invoke-virtual {p0, v3}, Loyq;->l(Z)V

    .line 419
    .line 420
    .line 421
    invoke-virtual {p0, v3}, Loyq;->q(Z)V

    .line 422
    .line 423
    .line 424
    invoke-virtual {p0}, Loyq;->a()Loyz;

    .line 425
    .line 426
    .line 427
    move-result-object p0

    .line 428
    invoke-static {p0}, Loyi;->a(Loyz;)V

    .line 429
    .line 430
    .line 431
    :cond_5
    :goto_0
    return-void

    .line 432
    nop

    .line 433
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
