.class public final synthetic Lhnr;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Lhnr;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lhnr;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final run()V
    .locals 7

    .line 1
    iget v0, p0, Lhnr;->$cid:I

    .line 2
    .line 3
    const-string v1, "ja_shift_lock_hint_last_show_time"

    .line 4
    .line 5
    const-string v2, "ja_shift_lock_hint_show_count"

    .line 6
    .line 7
    const/4 v3, 0x0

    .line 8
    const/4 v4, 0x1

    .line 9
    const/4 v5, 0x0

    .line 10
    packed-switch v0, :pswitch_data_0

    .line 11
    .line 12
    .line 13
    sget v0, Lhre;->G:I

    .line 14
    .line 15
    iget-object p0, p0, Lhnr;->a:Ljava/lang/Object;

    .line 16
    .line 17
    check-cast p0, Lhre;

    .line 18
    .line 19
    invoke-virtual {p0, v5}, Lhre;->M(Z)V

    .line 20
    .line 21
    .line 22
    return-void

    .line 23
    :pswitch_0
    iget-object p0, p0, Lhnr;->a:Ljava/lang/Object;

    .line 24
    .line 25
    check-cast p0, Lhrf;

    .line 26
    .line 27
    invoke-virtual {p0}, Lhrf;->A()V

    .line 28
    .line 29
    .line 30
    return-void

    .line 31
    :pswitch_1
    iget-object p0, p0, Lhnr;->a:Ljava/lang/Object;

    .line 32
    .line 33
    check-cast p0, Lhrf;

    .line 34
    .line 35
    iget-object v0, p0, Lhrf;->t:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 36
    .line 37
    invoke-virtual {v0, v4}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 38
    .line 39
    .line 40
    iget-object v0, p0, Lhrf;->o:Landroid/support/v7/widget/RecyclerView;

    .line 41
    .line 42
    iget-object p0, p0, Lhrf;->g:Lhrn;

    .line 43
    .line 44
    invoke-virtual {p0, v0}, Lhrn;->b(Landroid/view/View;)V

    .line 45
    .line 46
    .line 47
    return-void

    .line 48
    :pswitch_2
    iget-object p0, p0, Lhnr;->a:Ljava/lang/Object;

    .line 49
    .line 50
    check-cast p0, Lhqs;

    .line 51
    .line 52
    iput-object v3, p0, Lhqs;->e:Ljava/lang/Runnable;

    .line 53
    .line 54
    iget-object v0, p0, Lhqs;->d:Ljava/lang/Runnable;

    .line 55
    .line 56
    if-eqz v0, :cond_4

    .line 57
    .line 58
    iput-object v3, p0, Lhqs;->d:Ljava/lang/Runnable;

    .line 59
    .line 60
    invoke-interface {v0}, Ljava/lang/Runnable;->run()V

    .line 61
    .line 62
    .line 63
    return-void

    .line 64
    :pswitch_3
    invoke-static {}, Lrbo;->a()Lrbn;

    .line 65
    .line 66
    .line 67
    move-result-object v0

    .line 68
    sget-object v1, Lrbq;->h:Lrbq;

    .line 69
    .line 70
    iput-object v1, v0, Lrbn;->a:Lrbq;

    .line 71
    .line 72
    const/high16 v1, 0x3f800000    # 1.0f

    .line 73
    .line 74
    invoke-virtual {v0, v1}, Lrbn;->e(F)V

    .line 75
    .line 76
    .line 77
    invoke-virtual {v0}, Lrbn;->a()Lrbo;

    .line 78
    .line 79
    .line 80
    move-result-object v0

    .line 81
    iget-object p0, p0, Lhnr;->a:Ljava/lang/Object;

    .line 82
    .line 83
    check-cast p0, Lhqg;

    .line 84
    .line 85
    invoke-virtual {p0, v0}, Lhqg;->e(Lrbo;)V

    .line 86
    .line 87
    .line 88
    return-void

    .line 89
    :pswitch_4
    iget-object p0, p0, Lhnr;->a:Ljava/lang/Object;

    .line 90
    .line 91
    check-cast p0, Lhqg;

    .line 92
    .line 93
    invoke-virtual {p0}, Lhqg;->b()V

    .line 94
    .line 95
    .line 96
    return-void

    .line 97
    :pswitch_5
    iget-object p0, p0, Lhnr;->a:Ljava/lang/Object;

    .line 98
    .line 99
    sget v0, Lhqd;->a:I

    .line 100
    .line 101
    check-cast p0, Loyz;

    .line 102
    .line 103
    invoke-static {p0}, Loyi;->a(Loyz;)V

    .line 104
    .line 105
    .line 106
    return-void

    .line 107
    :pswitch_6
    iget-object p0, p0, Lhnr;->a:Ljava/lang/Object;

    .line 108
    .line 109
    check-cast p0, Lhpz;

    .line 110
    .line 111
    invoke-virtual {p0}, Lhpz;->b()V

    .line 112
    .line 113
    .line 114
    return-void

    .line 115
    :pswitch_7
    iget-object p0, p0, Lhnr;->a:Ljava/lang/Object;

    .line 116
    .line 117
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/jarvis/JarvisKeyboard;

    .line 118
    .line 119
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/libs/jarvis/JarvisKeyboard;->k()V

    .line 120
    .line 121
    .line 122
    return-void

    .line 123
    :pswitch_8
    iget-object p0, p0, Lhnr;->a:Ljava/lang/Object;

    .line 124
    .line 125
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/jarvis/JarvisKeyboard;

    .line 126
    .line 127
    iget-object v0, p0, Lcom/google/android/apps/inputmethod/libs/jarvis/JarvisKeyboard;->e:Lhsa;

    .line 128
    .line 129
    if-eqz v0, :cond_0

    .line 130
    .line 131
    sget-object p0, Lhrz;->c:Lhrz;

    .line 132
    .line 133
    iput-object p0, v0, Lhsa;->n:Lhrz;

    .line 134
    .line 135
    invoke-virtual {v0}, Lhsa;->n()V

    .line 136
    .line 137
    .line 138
    return-void

    .line 139
    :cond_0
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/libs/jarvis/JarvisKeyboard;->f:Lhsn;

    .line 140
    .line 141
    if-eqz p0, :cond_4

    .line 142
    .line 143
    sget-object v0, Lhsm;->c:Lhsm;

    .line 144
    .line 145
    iput-object v0, p0, Lhsn;->l:Lhsm;

    .line 146
    .line 147
    invoke-virtual {p0}, Lhsn;->F()V

    .line 148
    .line 149
    .line 150
    return-void

    .line 151
    :pswitch_9
    iget-object p0, p0, Lhnr;->a:Ljava/lang/Object;

    .line 152
    .line 153
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/jarvis/JarvisKeyboard;

    .line 154
    .line 155
    iget-object v0, p0, Lcom/google/android/apps/inputmethod/libs/jarvis/JarvisKeyboard;->e:Lhsa;

    .line 156
    .line 157
    if-eqz v0, :cond_1

    .line 158
    .line 159
    invoke-virtual {v0}, Lhsa;->k()V

    .line 160
    .line 161
    .line 162
    return-void

    .line 163
    :cond_1
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/libs/jarvis/JarvisKeyboard;->f:Lhsn;

    .line 164
    .line 165
    if-eqz p0, :cond_4

    .line 166
    .line 167
    invoke-virtual {p0}, Lhsn;->z()V

    .line 168
    .line 169
    .line 170
    return-void

    .line 171
    :pswitch_a
    iget-object p0, p0, Lhnr;->a:Ljava/lang/Object;

    .line 172
    .line 173
    check-cast p0, Lhpn;

    .line 174
    .line 175
    iget-boolean v0, p0, Lhpn;->k:Z

    .line 176
    .line 177
    if-eqz v0, :cond_4

    .line 178
    .line 179
    iget-boolean v0, p0, Lhpn;->j:Z

    .line 180
    .line 181
    if-nez v0, :cond_4

    .line 182
    .line 183
    iget-boolean v0, p0, Lhpn;->i:Z

    .line 184
    .line 185
    if-nez v0, :cond_4

    .line 186
    .line 187
    sget-object v0, Lhpn;->a:Lxhg;

    .line 188
    .line 189
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 190
    .line 191
    .line 192
    move-result-object v0

    .line 193
    check-cast v0, Lxhd;

    .line 194
    .line 195
    const/16 v1, 0x123

    .line 196
    .line 197
    const-string v2, "JarvisExtension.java"

    .line 198
    .line 199
    const-string v4, "com/google/android/apps/inputmethod/libs/jarvis/JarvisExtension"

    .line 200
    .line 201
    const-string v6, "maybeDeactivateWritingToolsSession"

    .line 202
    .line 203
    invoke-interface {v0, v4, v6, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 204
    .line 205
    .line 206
    move-result-object v0

    .line 207
    check-cast v0, Lxhd;

    .line 208
    .line 209
    const-string v1, "Writing Tools session deactivated"

    .line 210
    .line 211
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 212
    .line 213
    .line 214
    iput-boolean v5, p0, Lhpn;->k:Z

    .line 215
    .line 216
    iput v5, p0, Lhpn;->l:I

    .line 217
    .line 218
    iget-object v0, p0, Lhpn;->d:Lotf;

    .line 219
    .line 220
    if-eqz v0, :cond_2

    .line 221
    .line 222
    invoke-interface {v0}, Lotf;->r()V

    .line 223
    .line 224
    .line 225
    :cond_2
    iget-object v0, p0, Lhpn;->t:Lhzh;

    .line 226
    .line 227
    if-eqz v0, :cond_4

    .line 228
    .line 229
    invoke-virtual {v0, v3}, Lhzh;->v(Landroid/graphics/Bitmap;)V

    .line 230
    .line 231
    .line 232
    iget-object p0, p0, Lhpn;->t:Lhzh;

    .line 233
    .line 234
    invoke-virtual {p0, v3}, Lhzh;->u(Lrmc;)V

    .line 235
    .line 236
    .line 237
    return-void

    .line 238
    :pswitch_b
    iget-object p0, p0, Lhnr;->a:Ljava/lang/Object;

    .line 239
    .line 240
    check-cast p0, Lhpn;

    .line 241
    .line 242
    iget-object p0, p0, Lhpn;->h:Ljava/util/Set;

    .line 243
    .line 244
    invoke-interface {p0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 245
    .line 246
    .line 247
    move-result-object p0

    .line 248
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 249
    .line 250
    .line 251
    move-result v0

    .line 252
    if-eqz v0, :cond_4

    .line 253
    .line 254
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 255
    .line 256
    .line 257
    move-result-object v0

    .line 258
    check-cast v0, Lhwd;

    .line 259
    .line 260
    invoke-interface {v0}, Lhwd;->q()V

    .line 261
    .line 262
    .line 263
    goto :goto_0

    .line 264
    :pswitch_c
    iget-object p0, p0, Lhnr;->a:Ljava/lang/Object;

    .line 265
    .line 266
    check-cast p0, Landroid/view/View;

    .line 267
    .line 268
    invoke-static {p0}, Lhpb;->c(Landroid/view/View;)V

    .line 269
    .line 270
    .line 271
    return-void

    .line 272
    :pswitch_d
    iget-object p0, p0, Lhnr;->a:Ljava/lang/Object;

    .line 273
    .line 274
    check-cast p0, Lhpc;

    .line 275
    .line 276
    iput-boolean v5, p0, Lhpc;->f:Z

    .line 277
    .line 278
    iput-object v3, p0, Lhpc;->g:Ljava/lang/Runnable;

    .line 279
    .line 280
    return-void

    .line 281
    :pswitch_e
    iget-object p0, p0, Lhnr;->a:Ljava/lang/Object;

    .line 282
    .line 283
    check-cast p0, Lhpc;

    .line 284
    .line 285
    iput-boolean v5, p0, Lhpc;->f:Z

    .line 286
    .line 287
    iget-object v0, p0, Lhpc;->g:Ljava/lang/Runnable;

    .line 288
    .line 289
    if-eqz v0, :cond_4

    .line 290
    .line 291
    iput-object v3, p0, Lhpc;->g:Ljava/lang/Runnable;

    .line 292
    .line 293
    invoke-interface {v0}, Ljava/lang/Runnable;->run()V

    .line 294
    .line 295
    .line 296
    return-void

    .line 297
    :pswitch_f
    iget-object p0, p0, Lhnr;->a:Ljava/lang/Object;

    .line 298
    .line 299
    check-cast p0, Lhor;

    .line 300
    .line 301
    invoke-virtual {p0}, Lhor;->z()V

    .line 302
    .line 303
    .line 304
    return-void

    .line 305
    :pswitch_10
    iget-object p0, p0, Lhnr;->a:Ljava/lang/Object;

    .line 306
    .line 307
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/japanese/keyboard/JapanesePrimeKeyboard;

    .line 308
    .line 309
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/libs/japanese/keyboard/JapanesePrimeKeyboard;->x:Lqzm;

    .line 310
    .line 311
    invoke-virtual {p0, v2, v5}, Lcgm;->b(Ljava/lang/String;I)I

    .line 312
    .line 313
    .line 314
    move-result v0

    .line 315
    add-int/2addr v0, v4

    .line 316
    invoke-virtual {p0, v2, v0}, Lcgm;->g(Ljava/lang/String;I)V

    .line 317
    .line 318
    .line 319
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 320
    .line 321
    .line 322
    move-result-object v0

    .line 323
    invoke-virtual {v0}, Lj$/time/Instant;->toEpochMilli()J

    .line 324
    .line 325
    .line 326
    move-result-wide v2

    .line 327
    invoke-virtual {p0, v1, v2, v3}, Lcgm;->h(Ljava/lang/String;J)V

    .line 328
    .line 329
    .line 330
    goto :goto_2

    .line 331
    :pswitch_11
    iget-object p0, p0, Lhnr;->a:Ljava/lang/Object;

    .line 332
    .line 333
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/japanese/keyboard/JapanesePrimeKeyboard;

    .line 334
    .line 335
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/libs/japanese/keyboard/JapanesePrimeKeyboard;->x:Lqzm;

    .line 336
    .line 337
    invoke-virtual {p0, v2, v5}, Lcgm;->b(Ljava/lang/String;I)I

    .line 338
    .line 339
    .line 340
    move-result v0

    .line 341
    add-int/2addr v0, v4

    .line 342
    invoke-virtual {p0, v2, v0}, Lcgm;->g(Ljava/lang/String;I)V

    .line 343
    .line 344
    .line 345
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 346
    .line 347
    .line 348
    move-result-object v0

    .line 349
    invoke-virtual {v0}, Lj$/time/Instant;->toEpochMilli()J

    .line 350
    .line 351
    .line 352
    move-result-wide v2

    .line 353
    invoke-virtual {p0, v1, v2, v3}, Lcgm;->h(Ljava/lang/String;J)V

    .line 354
    .line 355
    .line 356
    goto :goto_2

    .line 357
    :pswitch_12
    iget-object p0, p0, Lhnr;->a:Ljava/lang/Object;

    .line 358
    .line 359
    check-cast p0, Lhnu;

    .line 360
    .line 361
    iget-object v0, p0, Lhnu;->d:Lhoj;

    .line 362
    .line 363
    iget-object v1, v0, Lhoj;->e:Lwsj;

    .line 364
    .line 365
    iget-object p0, p0, Lhnu;->a:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 366
    .line 367
    invoke-static {}, Lqyi;->v()Lqye;

    .line 368
    .line 369
    .line 370
    move-result-object v2

    .line 371
    invoke-interface {v1}, Lwsj;->get()Ljava/lang/Object;

    .line 372
    .line 373
    .line 374
    move-result-object v1

    .line 375
    check-cast v1, Landroid/view/View;

    .line 376
    .line 377
    invoke-virtual {v2, v1}, Lqye;->F(Landroid/view/View;)V

    .line 378
    .line 379
    .line 380
    invoke-virtual {v2, p0}, Lqye;->e(Landroid/view/View;)V

    .line 381
    .line 382
    .line 383
    invoke-virtual {v2}, Lqye;->T()V

    .line 384
    .line 385
    .line 386
    invoke-virtual {v2, v5}, Lqye;->L(I)V

    .line 387
    .line 388
    .line 389
    invoke-virtual {v2, v4}, Lqye;->B(Z)V

    .line 390
    .line 391
    .line 392
    invoke-virtual {v2, v4}, Lqye;->o(Z)V

    .line 393
    .line 394
    .line 395
    iput-object v0, v2, Lqye;->d:Lqxc;

    .line 396
    .line 397
    invoke-virtual {v0, p0}, Lhoj;->o(Landroid/view/View;)Z

    .line 398
    .line 399
    .line 400
    move-result p0

    .line 401
    if-eqz p0, :cond_3

    .line 402
    .line 403
    invoke-virtual {v2}, Lqye;->V()V

    .line 404
    .line 405
    .line 406
    iget p0, v0, Lhoj;->d:I

    .line 407
    .line 408
    neg-int p0, p0

    .line 409
    invoke-virtual {v2, p0}, Lqye;->K(I)V

    .line 410
    .line 411
    .line 412
    goto :goto_1

    .line 413
    :cond_3
    invoke-virtual {v2}, Lqye;->W()V

    .line 414
    .line 415
    .line 416
    iget p0, v0, Lhoj;->d:I

    .line 417
    .line 418
    invoke-virtual {v2, p0}, Lqye;->K(I)V

    .line 419
    .line 420
    .line 421
    :goto_1
    iget-object p0, v0, Lhoj;->c:Lqxf;

    .line 422
    .line 423
    invoke-virtual {v2}, Lqye;->c()Lqyi;

    .line 424
    .line 425
    .line 426
    move-result-object v0

    .line 427
    invoke-interface {p0, v0}, Lqxf;->v(Lqyi;)V

    .line 428
    .line 429
    .line 430
    goto :goto_2

    .line 431
    :pswitch_13
    iget-object p0, p0, Lhnr;->a:Ljava/lang/Object;

    .line 432
    .line 433
    check-cast p0, Lhnu;

    .line 434
    .line 435
    iput-boolean v4, p0, Lhnu;->f:Z

    .line 436
    .line 437
    invoke-virtual {p0}, Lhnu;->k()V

    .line 438
    .line 439
    .line 440
    :cond_4
    :goto_2
    return-void

    .line 441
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
