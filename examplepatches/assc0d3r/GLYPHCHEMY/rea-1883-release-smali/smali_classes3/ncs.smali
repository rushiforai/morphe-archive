.class public final synthetic Lncs;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:I

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lacgf;II)V
    .locals 0

    .line 1
    iput p3, p0, Lncs;->$cid:I

    .line 2
    .line 3
    iput p2, p0, Lncs;->a:I

    .line 4
    .line 5
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    iput-object p1, p0, Lncs;->b:Ljava/lang/Object;

    .line 9
    .line 10
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 11
    .line 12
    .line 13
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;II)V
    .locals 0

    .line 14
    iput p3, p0, Lncs;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lncs;->b:Ljava/lang/Object;

    iput p2, p0, Lncs;->a:I

    return-void
.end method


# virtual methods
.method public final run()V
    .locals 9

    .line 1
    iget v0, p0, Lncs;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    const/4 v2, 0x0

    .line 5
    const/4 v3, 0x0

    .line 6
    packed-switch v0, :pswitch_data_0

    .line 7
    .line 8
    .line 9
    :try_start_0
    sget v0, Lacso;->a:I
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_3

    .line 10
    .line 11
    goto/16 :goto_0

    .line 12
    .line 13
    :pswitch_0
    iget-object v0, p0, Lncs;->b:Ljava/lang/Object;

    .line 14
    .line 15
    check-cast v0, Lywc;

    .line 16
    .line 17
    iget-boolean v1, v0, Lywc;->h:Z

    .line 18
    .line 19
    if-nez v1, :cond_3

    .line 20
    .line 21
    iget p0, p0, Lncs;->a:I

    .line 22
    .line 23
    iget-object v1, v0, Lywc;->e:Lywb;

    .line 24
    .line 25
    iget v1, v1, Lywb;->e:I

    .line 26
    .line 27
    const/4 v2, 0x4

    .line 28
    if-ne v1, v2, :cond_0

    .line 29
    .line 30
    iget-object v0, v0, Lywc;->i:Lzwz;

    .line 31
    .line 32
    invoke-virtual {v0, p0}, Lzwz;->f(I)V

    .line 33
    .line 34
    .line 35
    return-void

    .line 36
    :cond_0
    iget v1, v0, Lywc;->d:I

    .line 37
    .line 38
    add-int/2addr v1, p0

    .line 39
    iput v1, v0, Lywc;->d:I

    .line 40
    .line 41
    return-void

    .line 42
    :pswitch_1
    iget-object v0, p0, Lncs;->b:Ljava/lang/Object;

    .line 43
    .line 44
    check-cast v0, Lyvr;

    .line 45
    .line 46
    iget-object v0, v0, Lyvr;->c:Lzwz;

    .line 47
    .line 48
    iget p0, p0, Lncs;->a:I

    .line 49
    .line 50
    invoke-virtual {v0, p0}, Lzwz;->f(I)V

    .line 51
    .line 52
    .line 53
    return-void

    .line 54
    :pswitch_2
    iget v0, p0, Lncs;->a:I

    .line 55
    .line 56
    iget-object p0, p0, Lncs;->b:Ljava/lang/Object;

    .line 57
    .line 58
    check-cast p0, Lcom/google/android/material/button/MaterialButton;

    .line 59
    .line 60
    invoke-virtual {p0, v0}, Lcom/google/android/material/button/MaterialButton;->q(I)V

    .line 61
    .line 62
    .line 63
    return-void

    .line 64
    :pswitch_3
    iget-object v0, p0, Lncs;->b:Ljava/lang/Object;

    .line 65
    .line 66
    check-cast v0, Lvsq;

    .line 67
    .line 68
    iget-object v1, v0, Lvsq;->a:Lvsp;

    .line 69
    .line 70
    if-eqz v1, :cond_3

    .line 71
    .line 72
    iget p0, p0, Lncs;->a:I

    .line 73
    .line 74
    invoke-interface {v1, p0}, Lvsp;->a(I)V

    .line 75
    .line 76
    .line 77
    iput-object v3, v0, Lvsq;->a:Lvsp;

    .line 78
    .line 79
    return-void

    .line 80
    :pswitch_4
    iget-object v0, p0, Lncs;->b:Ljava/lang/Object;

    .line 81
    .line 82
    check-cast v0, Lvsq;

    .line 83
    .line 84
    iget-object v1, v0, Lvsq;->a:Lvsp;

    .line 85
    .line 86
    if-eqz v1, :cond_3

    .line 87
    .line 88
    iget p0, p0, Lncs;->a:I

    .line 89
    .line 90
    invoke-interface {v1, p0}, Lvsp;->a(I)V

    .line 91
    .line 92
    .line 93
    iput-object v3, v0, Lvsq;->a:Lvsp;

    .line 94
    .line 95
    return-void

    .line 96
    :pswitch_5
    iget-object v0, p0, Lncs;->b:Ljava/lang/Object;

    .line 97
    .line 98
    check-cast v0, Lvsq;

    .line 99
    .line 100
    iget-object v1, v0, Lvsq;->a:Lvsp;

    .line 101
    .line 102
    if-eqz v1, :cond_3

    .line 103
    .line 104
    iget p0, p0, Lncs;->a:I

    .line 105
    .line 106
    invoke-interface {v1, p0}, Lvsp;->a(I)V

    .line 107
    .line 108
    .line 109
    iput-object v3, v0, Lvsq;->a:Lvsp;

    .line 110
    .line 111
    return-void

    .line 112
    :pswitch_6
    iget-object v0, p0, Lncs;->b:Ljava/lang/Object;

    .line 113
    .line 114
    check-cast v0, Lrxy;

    .line 115
    .line 116
    iget-object v0, v0, Lrxy;->c:Lryg;

    .line 117
    .line 118
    iget p0, p0, Lncs;->a:I

    .line 119
    .line 120
    invoke-interface {v0, p0}, Lryg;->b(I)V

    .line 121
    .line 122
    .line 123
    return-void

    .line 124
    :pswitch_7
    iget-object v0, p0, Lncs;->b:Ljava/lang/Object;

    .line 125
    .line 126
    check-cast v0, Lrjd;

    .line 127
    .line 128
    iget-object v1, v0, Lrjd;->h:Lwsj;

    .line 129
    .line 130
    invoke-interface {v1}, Lwsj;->get()Ljava/lang/Object;

    .line 131
    .line 132
    .line 133
    move-result-object v1

    .line 134
    check-cast v1, Landroid/hardware/display/DisplayManager;

    .line 135
    .line 136
    if-eqz v1, :cond_3

    .line 137
    .line 138
    iget p0, p0, Lncs;->a:I

    .line 139
    .line 140
    invoke-virtual {v1, p0}, Landroid/hardware/display/DisplayManager;->getDisplay(I)Landroid/view/Display;

    .line 141
    .line 142
    .line 143
    move-result-object v1

    .line 144
    if-eqz v1, :cond_3

    .line 145
    .line 146
    iget-object v0, v0, Lrjd;->i:Lj$/util/concurrent/ConcurrentHashMap;

    .line 147
    .line 148
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 149
    .line 150
    .line 151
    move-result-object p0

    .line 152
    invoke-virtual {v1}, Landroid/view/Display;->getRotation()I

    .line 153
    .line 154
    .line 155
    move-result v1

    .line 156
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 157
    .line 158
    .line 159
    move-result-object v1

    .line 160
    invoke-virtual {v0, p0, v1}, Lj$/util/concurrent/ConcurrentHashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 161
    .line 162
    .line 163
    return-void

    .line 164
    :pswitch_8
    iget v0, p0, Lncs;->a:I

    .line 165
    .line 166
    iget-object p0, p0, Lncs;->b:Ljava/lang/Object;

    .line 167
    .line 168
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 169
    .line 170
    .line 171
    move-result-object v0

    .line 172
    check-cast p0, Lrjd;

    .line 173
    .line 174
    iget-object p0, p0, Lrjd;->i:Lj$/util/concurrent/ConcurrentHashMap;

    .line 175
    .line 176
    invoke-virtual {p0, v0}, Lj$/util/concurrent/ConcurrentHashMap;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 177
    .line 178
    .line 179
    return-void

    .line 180
    :pswitch_9
    iget-object v0, p0, Lncs;->b:Ljava/lang/Object;

    .line 181
    .line 182
    check-cast v0, Lrjd;

    .line 183
    .line 184
    iget-object v1, v0, Lrjd;->h:Lwsj;

    .line 185
    .line 186
    invoke-interface {v1}, Lwsj;->get()Ljava/lang/Object;

    .line 187
    .line 188
    .line 189
    move-result-object v1

    .line 190
    check-cast v1, Landroid/hardware/display/DisplayManager;

    .line 191
    .line 192
    if-eqz v1, :cond_3

    .line 193
    .line 194
    iget p0, p0, Lncs;->a:I

    .line 195
    .line 196
    invoke-virtual {v1, p0}, Landroid/hardware/display/DisplayManager;->getDisplay(I)Landroid/view/Display;

    .line 197
    .line 198
    .line 199
    move-result-object v1

    .line 200
    if-eqz v1, :cond_3

    .line 201
    .line 202
    iget-object v0, v0, Lrjd;->i:Lj$/util/concurrent/ConcurrentHashMap;

    .line 203
    .line 204
    invoke-virtual {v1}, Landroid/view/Display;->getRotation()I

    .line 205
    .line 206
    .line 207
    move-result v1

    .line 208
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 209
    .line 210
    .line 211
    move-result-object v2

    .line 212
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 213
    .line 214
    .line 215
    move-result-object v3

    .line 216
    invoke-virtual {v0, v2, v3}, Lj$/util/concurrent/ConcurrentHashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 217
    .line 218
    .line 219
    move-result-object v0

    .line 220
    check-cast v0, Ljava/lang/Integer;

    .line 221
    .line 222
    if-eqz v0, :cond_3

    .line 223
    .line 224
    invoke-virtual {v0}, Ljava/lang/Integer;->intValue()I

    .line 225
    .line 226
    .line 227
    move-result v4

    .line 228
    if-eq v4, v1, :cond_3

    .line 229
    .line 230
    sget-object v4, Lrjd;->a:Lxhg;

    .line 231
    .line 232
    invoke-virtual {v4}, Lxgw;->b()Lxhu;

    .line 233
    .line 234
    .line 235
    move-result-object v4

    .line 236
    check-cast v4, Lxhd;

    .line 237
    .line 238
    const/16 v5, 0x1d3

    .line 239
    .line 240
    const-string v6, "DeviceStatusMonitor.java"

    .line 241
    .line 242
    const-string v7, "com/google/android/libraries/inputmethod/statusmonitors/DeviceStatusMonitor"

    .line 243
    .line 244
    const-string v8, "onDisplayChanged"

    .line 245
    .line 246
    invoke-interface {v4, v7, v8, v5, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 247
    .line 248
    .line 249
    move-result-object v4

    .line 250
    check-cast v4, Lxhd;

    .line 251
    .line 252
    const-string v5, "Display %d rotation changed: %d -> %d"

    .line 253
    .line 254
    invoke-interface {v4, v5, v2, v0, v3}, Lxhd;->O(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 255
    .line 256
    .line 257
    invoke-virtual {v0}, Ljava/lang/Integer;->intValue()I

    .line 258
    .line 259
    .line 260
    move-result v0

    .line 261
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 262
    .line 263
    .line 264
    move-result-object v2

    .line 265
    new-instance v3, Lrjm;

    .line 266
    .line 267
    invoke-direct {v3, p0, v0, v1}, Lrjm;-><init>(III)V

    .line 268
    .line 269
    .line 270
    const-string p0, "ScreenRotationNotification.notifyScreenRotation->NotificationCenter.notify"

    .line 271
    .line 272
    invoke-static {p0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 273
    .line 274
    .line 275
    :try_start_1
    invoke-virtual {v2, v3}, Lqpm;->k(Lqph;)Z
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 276
    .line 277
    .line 278
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 279
    .line 280
    .line 281
    return-void

    .line 282
    :catchall_0
    move-exception p0

    .line 283
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 284
    .line 285
    .line 286
    throw p0

    .line 287
    :pswitch_a
    iget v0, p0, Lncs;->a:I

    .line 288
    .line 289
    iget-object p0, p0, Lncs;->b:Ljava/lang/Object;

    .line 290
    .line 291
    check-cast p0, Landroid/support/v7/widget/RecyclerView;

    .line 292
    .line 293
    invoke-virtual {p0, v0}, Landroid/support/v7/widget/RecyclerView;->im(I)Lku;

    .line 294
    .line 295
    .line 296
    move-result-object p0

    .line 297
    check-cast p0, Lvto;

    .line 298
    .line 299
    if-eqz p0, :cond_3

    .line 300
    .line 301
    iget-object p0, p0, Lvto;->s:Landroid/view/View;

    .line 302
    .line 303
    check-cast p0, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 304
    .line 305
    invoke-virtual {p0, v1}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->setSelected(Z)V

    .line 306
    .line 307
    .line 308
    return-void

    .line 309
    :pswitch_b
    iget v0, p0, Lncs;->a:I

    .line 310
    .line 311
    iget-object p0, p0, Lncs;->b:Ljava/lang/Object;

    .line 312
    .line 313
    check-cast p0, Lpgw;

    .line 314
    .line 315
    invoke-virtual {p0, v0}, Lpgw;->c(I)V

    .line 316
    .line 317
    .line 318
    return-void

    .line 319
    :pswitch_c
    iget v0, p0, Lncs;->a:I

    .line 320
    .line 321
    iget-object p0, p0, Lncs;->b:Ljava/lang/Object;

    .line 322
    .line 323
    check-cast p0, Lpgw;

    .line 324
    .line 325
    invoke-virtual {p0, v0}, Lpgw;->a(I)V

    .line 326
    .line 327
    .line 328
    return-void

    .line 329
    :pswitch_d
    iget v0, p0, Lncs;->a:I

    .line 330
    .line 331
    iget-object p0, p0, Lncs;->b:Ljava/lang/Object;

    .line 332
    .line 333
    check-cast p0, Lpgw;

    .line 334
    .line 335
    invoke-virtual {p0, v0}, Lpgw;->b(I)V

    .line 336
    .line 337
    .line 338
    return-void

    .line 339
    :pswitch_e
    sget-object v0, Lpfp;->a:Lxhg;

    .line 340
    .line 341
    iget v0, p0, Lncs;->a:I

    .line 342
    .line 343
    sget-object v1, Lpfu;->a:Lxhg;

    .line 344
    .line 345
    const-string v1, "InputConnectionUtil.performContextMenuAction"

    .line 346
    .line 347
    invoke-static {v1}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 348
    .line 349
    .line 350
    iget-object p0, p0, Lncs;->b:Ljava/lang/Object;

    .line 351
    .line 352
    :try_start_2
    sget-object v1, Lpfu;->b:Locc;

    .line 353
    .line 354
    const-string v2, "performContextMenuAction(%d)"

    .line 355
    .line 356
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 357
    .line 358
    .line 359
    move-result-object v3

    .line 360
    invoke-virtual {v1, v2, v3}, Locc;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 361
    .line 362
    .line 363
    invoke-interface {p0, v0}, Landroid/view/inputmethod/InputConnection;->performContextMenuAction(I)Z
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 364
    .line 365
    .line 366
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 367
    .line 368
    .line 369
    return-void

    .line 370
    :catchall_1
    move-exception p0

    .line 371
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 372
    .line 373
    .line 374
    throw p0

    .line 375
    :pswitch_f
    iget-object v0, p0, Lncs;->b:Ljava/lang/Object;

    .line 376
    .line 377
    check-cast v0, Lnmb;

    .line 378
    .line 379
    iget-object v0, v0, Lnmb;->n:Lnrb;

    .line 380
    .line 381
    iget p0, p0, Lncs;->a:I

    .line 382
    .line 383
    invoke-virtual {v0, p0, v2}, Lnrb;->a(IZ)V

    .line 384
    .line 385
    .line 386
    return-void

    .line 387
    :pswitch_10
    iget-object v0, p0, Lncs;->b:Ljava/lang/Object;

    .line 388
    .line 389
    move-object v2, v0

    .line 390
    check-cast v2, Lcom/google/android/libraries/inputmethod/companionwidget/WidgetPopupMenuRecyclerView;

    .line 391
    .line 392
    iput-object v3, v2, Lcom/google/android/libraries/inputmethod/companionwidget/WidgetPopupMenuRecyclerView;->ac:Ljava/lang/Runnable;

    .line 393
    .line 394
    new-instance v3, Ltpw;

    .line 395
    .line 396
    invoke-virtual {v2}, Lcom/google/android/libraries/inputmethod/companionwidget/WidgetPopupMenuRecyclerView;->getContext()Landroid/content/Context;

    .line 397
    .line 398
    .line 399
    move-result-object v4

    .line 400
    const v5, 0x7f080233

    .line 401
    .line 402
    .line 403
    invoke-virtual {v4, v5}, Landroid/content/Context;->getDrawable(I)Landroid/graphics/drawable/Drawable;

    .line 404
    .line 405
    .line 406
    move-result-object v4

    .line 407
    invoke-virtual {v2}, Lcom/google/android/libraries/inputmethod/companionwidget/WidgetPopupMenuRecyclerView;->getContext()Landroid/content/Context;

    .line 408
    .line 409
    .line 410
    move-result-object v5

    .line 411
    const v6, 0x7f060bb1

    .line 412
    .line 413
    .line 414
    invoke-virtual {v5, v6}, Landroid/content/Context;->getColor(I)I

    .line 415
    .line 416
    .line 417
    move-result v5

    .line 418
    check-cast v0, Landroid/support/v7/widget/RecyclerView;

    .line 419
    .line 420
    invoke-direct {v3, v0, v4, v5}, Ltpw;-><init>(Landroid/support/v7/widget/RecyclerView;Landroid/graphics/drawable/Drawable;I)V

    .line 421
    .line 422
    .line 423
    iput-object v3, v2, Lcom/google/android/libraries/inputmethod/companionwidget/WidgetPopupMenuRecyclerView;->ab:Ltpw;

    .line 424
    .line 425
    iget-object v0, v2, Lcom/google/android/libraries/inputmethod/companionwidget/WidgetPopupMenuRecyclerView;->ab:Ltpw;

    .line 426
    .line 427
    iget-boolean v2, v0, Ltpw;->f:Z

    .line 428
    .line 429
    if-nez v2, :cond_3

    .line 430
    .line 431
    iget p0, p0, Lncs;->a:I

    .line 432
    .line 433
    const/4 v2, -0x1

    .line 434
    if-eq p0, v2, :cond_3

    .line 435
    .line 436
    iput-boolean v1, v0, Ltpw;->f:Z

    .line 437
    .line 438
    iput p0, v0, Ltpw;->g:I

    .line 439
    .line 440
    iget-object v1, v0, Ltpw;->a:Landroid/support/v7/widget/RecyclerView;

    .line 441
    .line 442
    invoke-virtual {v1, v0}, Landroid/support/v7/widget/RecyclerView;->hf(Lkf;)V

    .line 443
    .line 444
    .line 445
    invoke-virtual {v1, p0}, Landroid/support/v7/widget/RecyclerView;->im(I)Lku;

    .line 446
    .line 447
    .line 448
    move-result-object v2

    .line 449
    if-eqz v2, :cond_1

    .line 450
    .line 451
    iget-object p0, v2, Lku;->a:Landroid/view/View;

    .line 452
    .line 453
    invoke-virtual {v0, p0}, Ltpw;->a(Landroid/view/View;)V

    .line 454
    .line 455
    .line 456
    goto :goto_1

    .line 457
    :cond_1
    invoke-virtual {v1, p0}, Landroid/support/v7/widget/RecyclerView;->ak(I)V

    .line 458
    .line 459
    .line 460
    iget-object v0, v1, Landroid/support/v7/widget/RecyclerView;->k:Ljx;

    .line 461
    .line 462
    if-eqz v0, :cond_3

    .line 463
    .line 464
    invoke-virtual {v0, p0}, Ljx;->gP(I)V

    .line 465
    .line 466
    .line 467
    goto :goto_1

    .line 468
    :pswitch_11
    iget v0, p0, Lncs;->a:I

    .line 469
    .line 470
    iget-object p0, p0, Lncs;->b:Ljava/lang/Object;

    .line 471
    .line 472
    check-cast p0, Lnr;

    .line 473
    .line 474
    invoke-virtual {p0, v0, v2, v3}, Lnr;->g(IILandroid/content/Intent;)Z

    .line 475
    .line 476
    .line 477
    goto :goto_1

    .line 478
    :pswitch_12
    iget-object v0, p0, Lncs;->b:Ljava/lang/Object;

    .line 479
    .line 480
    check-cast v0, Lmtg;

    .line 481
    .line 482
    iput-object v3, v0, Lmtg;->m:Lycd;

    .line 483
    .line 484
    iget p0, p0, Lncs;->a:I

    .line 485
    .line 486
    invoke-virtual {v0, p0}, Lmtg;->m(I)V

    .line 487
    .line 488
    .line 489
    goto :goto_1

    .line 490
    :pswitch_13
    iget v0, p0, Lncs;->a:I

    .line 491
    .line 492
    iget-object p0, p0, Lncs;->b:Ljava/lang/Object;

    .line 493
    .line 494
    check-cast p0, Lnr;

    .line 495
    .line 496
    invoke-virtual {p0, v0, v2, v3}, Lnr;->g(IILandroid/content/Intent;)Z

    .line 497
    .line 498
    .line 499
    goto :goto_1

    .line 500
    :goto_0
    :try_start_3
    iget-object v0, p0, Lncs;->b:Ljava/lang/Object;

    .line 501
    .line 502
    check-cast v0, Lacgf;

    .line 503
    .line 504
    iget-object v0, v0, Lacgf;->j:Lachr;

    .line 505
    .line 506
    iget v3, p0, Lncs;->a:I

    .line 507
    .line 508
    const-string v4, "numMessages must be > 0"

    .line 509
    .line 510
    if-gtz v3, :cond_2

    .line 511
    .line 512
    move v1, v2

    .line 513
    :cond_2
    invoke-static {v1, v4}, Lwcs;->bi(ZLjava/lang/Object;)V

    .line 514
    .line 515
    .line 516
    move-object v1, v0

    .line 517
    check-cast v1, Lacll;

    .line 518
    .line 519
    invoke-virtual {v1}, Lacll;->b()Z

    .line 520
    .line 521
    .line 522
    move-result v1

    .line 523
    if-nez v1, :cond_3

    .line 524
    .line 525
    move-object v1, v0

    .line 526
    check-cast v1, Lacll;

    .line 527
    .line 528
    iget-wide v1, v1, Lacll;->e:J

    .line 529
    .line 530
    int-to-long v3, v3

    .line 531
    add-long/2addr v1, v3

    .line 532
    move-object v3, v0

    .line 533
    check-cast v3, Lacll;

    .line 534
    .line 535
    iput-wide v1, v3, Lacll;->e:J

    .line 536
    .line 537
    check-cast v0, Lacll;

    .line 538
    .line 539
    invoke-virtual {v0}, Lacll;->a()V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_2

    .line 540
    .line 541
    .line 542
    goto :goto_1

    .line 543
    :catchall_2
    move-exception v0

    .line 544
    :try_start_4
    throw v0
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_3

    .line 545
    :catchall_3
    move-exception v0

    .line 546
    iget-object p0, p0, Lncs;->b:Ljava/lang/Object;

    .line 547
    .line 548
    check-cast p0, Lacgf;

    .line 549
    .line 550
    invoke-virtual {p0, v0}, Lacgf;->b(Ljava/lang/Throwable;)V

    .line 551
    .line 552
    .line 553
    :cond_3
    :goto_1
    return-void

    .line 554
    nop

    .line 555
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
