.class public final Lmgh;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field private final synthetic $cid:I

.field final synthetic a:Ljava/lang/Object;

.field final synthetic b:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 15
    iput p3, p0, Lmgh;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lmgh;->b:Ljava/lang/Object;

    iput-object p2, p0, Lmgh;->a:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V
    .locals 0

    .line 14
    iput p3, p0, Lmgh;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lmgh;->a:Ljava/lang/Object;

    iput-object p2, p0, Lmgh;->b:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Llla;Llhx;I)V
    .locals 0

    .line 1
    iput p3, p0, Lmgh;->$cid:I

    .line 2
    .line 3
    iput-object p2, p0, Lmgh;->b:Ljava/lang/Object;

    .line 4
    .line 5
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    iput-object p1, p0, Lmgh;->a:Ljava/lang/Object;

    .line 9
    .line 10
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 11
    .line 12
    .line 13
    return-void
.end method

.method public constructor <init>(Lmgi;Lmgt;I)V
    .locals 0

    .line 16
    iput p3, p0, Lmgh;->$cid:I

    iput-object p2, p0, Lmgh;->a:Ljava/lang/Object;

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lmgh;->b:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Lmgn;Lmgt;I)V
    .locals 0

    .line 18
    iput p3, p0, Lmgh;->$cid:I

    iput-object p2, p0, Lmgh;->a:Ljava/lang/Object;

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lmgh;->b:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Lmgn;Lmgt;I[B)V
    .locals 0

    .line 17
    iput p3, p0, Lmgh;->$cid:I

    iput-object p2, p0, Lmgh;->a:Ljava/lang/Object;

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lmgh;->b:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Lmgn;Lmgt;I[C)V
    .locals 0

    .line 19
    iput p3, p0, Lmgh;->$cid:I

    iput-object p2, p0, Lmgh;->a:Ljava/lang/Object;

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lmgh;->b:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public final run()V
    .locals 11

    .line 1
    iget v0, p0, Lmgh;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/4 v2, 0x1

    .line 5
    const/4 v3, 0x0

    .line 6
    packed-switch v0, :pswitch_data_0

    .line 7
    .line 8
    .line 9
    iget-object v0, p0, Lmgh;->b:Ljava/lang/Object;

    .line 10
    .line 11
    check-cast v0, Lqip;

    .line 12
    .line 13
    iget-object v1, v0, Lqip;->e:Llgt;

    .line 14
    .line 15
    invoke-virtual {v1}, Llgt;->e()V

    .line 16
    .line 17
    .line 18
    iget-object v0, v1, Llgt;->d:Ljava/util/concurrent/locks/ReentrantReadWriteLock;

    .line 19
    .line 20
    invoke-virtual {v0}, Ljava/util/concurrent/locks/ReentrantReadWriteLock;->writeLock()Ljava/util/concurrent/locks/ReentrantReadWriteLock$WriteLock;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    invoke-virtual {v0}, Ljava/util/concurrent/locks/ReentrantReadWriteLock$WriteLock;->lock()V

    .line 25
    .line 26
    .line 27
    iget-object p0, p0, Lmgh;->a:Ljava/lang/Object;

    .line 28
    .line 29
    goto/16 :goto_5

    .line 30
    .line 31
    :pswitch_0
    sget-object v0, Lqfy;->a:Lxhg;

    .line 32
    .line 33
    iget-object v0, p0, Lmgh;->b:Ljava/lang/Object;

    .line 34
    .line 35
    if-nez v0, :cond_0

    .line 36
    .line 37
    invoke-static {}, Lacyo;->g()V

    .line 38
    .line 39
    .line 40
    :cond_0
    iget-object p0, p0, Lmgh;->a:Ljava/lang/Object;

    .line 41
    .line 42
    move-object v1, p0

    .line 43
    check-cast v1, Lqfx;

    .line 44
    .line 45
    check-cast v0, Landroid/content/Context;

    .line 46
    .line 47
    invoke-virtual {v1, v0}, Lqfx;->b(Landroid/content/Context;)Ljava/lang/String;

    .line 48
    .line 49
    .line 50
    move-result-object v0

    .line 51
    invoke-static {p0}, Ljava/lang/System;->identityHashCode(Ljava/lang/Object;)I

    .line 52
    .line 53
    .line 54
    move-result p0

    .line 55
    invoke-static {v0, p0}, Lrxk;->c(Ljava/lang/String;I)V

    .line 56
    .line 57
    .line 58
    return-void

    .line 59
    :pswitch_1
    iget-object v0, p0, Lmgh;->a:Ljava/lang/Object;

    .line 60
    .line 61
    check-cast v0, Llut;

    .line 62
    .line 63
    const/4 v1, 0x4

    .line 64
    invoke-virtual {v0, v1}, Llut;->i(I)V

    .line 65
    .line 66
    .line 67
    iget-object p0, p0, Lmgh;->b:Ljava/lang/Object;

    .line 68
    .line 69
    check-cast p0, Lptv;

    .line 70
    .line 71
    invoke-virtual {p0}, Lptv;->X()V

    .line 72
    .line 73
    .line 74
    return-void

    .line 75
    :pswitch_2
    iget-object v0, p0, Lmgh;->a:Ljava/lang/Object;

    .line 76
    .line 77
    check-cast v0, Llut;

    .line 78
    .line 79
    invoke-virtual {v0, v2}, Llut;->i(I)V

    .line 80
    .line 81
    .line 82
    iget-object p0, p0, Lmgh;->b:Ljava/lang/Object;

    .line 83
    .line 84
    check-cast p0, Lptv;

    .line 85
    .line 86
    invoke-virtual {p0}, Lptv;->Q()V

    .line 87
    .line 88
    .line 89
    return-void

    .line 90
    :pswitch_3
    iget-object v0, p0, Lmgh;->b:Ljava/lang/Object;

    .line 91
    .line 92
    iget-object p0, p0, Lmgh;->a:Ljava/lang/Object;

    .line 93
    .line 94
    check-cast p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;

    .line 95
    .line 96
    check-cast v0, Landroid/view/View;

    .line 97
    .line 98
    invoke-virtual {p0, v0}, Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;->removeView(Landroid/view/View;)V

    .line 99
    .line 100
    .line 101
    iput-object v3, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;->f:Ljava/lang/Runnable;

    .line 102
    .line 103
    return-void

    .line 104
    :pswitch_4
    iget-object v0, p0, Lmgh;->a:Ljava/lang/Object;

    .line 105
    .line 106
    iget-object p0, p0, Lmgh;->b:Ljava/lang/Object;

    .line 107
    .line 108
    check-cast p0, Lpiq;

    .line 109
    .line 110
    invoke-virtual {p0, v0}, Lpiq;->S(Ljava/util/Collection;)V

    .line 111
    .line 112
    .line 113
    return-void

    .line 114
    :pswitch_5
    iget-object v0, p0, Lmgh;->a:Ljava/lang/Object;

    .line 115
    .line 116
    iget-object p0, p0, Lmgh;->b:Ljava/lang/Object;

    .line 117
    .line 118
    check-cast p0, Lpiq;

    .line 119
    .line 120
    invoke-virtual {p0, v0}, Lpiq;->Z(Ljava/util/Collection;)V

    .line 121
    .line 122
    .line 123
    return-void

    .line 124
    :pswitch_6
    sget-object v0, Lpfp;->a:Lxhg;

    .line 125
    .line 126
    iget-object v0, p0, Lmgh;->a:Ljava/lang/Object;

    .line 127
    .line 128
    sget-object v2, Lpfu;->a:Lxhg;

    .line 129
    .line 130
    const-string v2, "InputConnectionUtil.beginBatchEdit"

    .line 131
    .line 132
    invoke-static {v2}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 133
    .line 134
    .line 135
    iget-object p0, p0, Lmgh;->b:Ljava/lang/Object;

    .line 136
    .line 137
    :try_start_0
    invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 138
    .line 139
    .line 140
    move-result v2

    .line 141
    if-nez v2, :cond_1

    .line 142
    .line 143
    check-cast v0, Ljava/lang/String;

    .line 144
    .line 145
    invoke-static {v0, v1}, Lrxk;->b(Ljava/lang/String;I)V

    .line 146
    .line 147
    .line 148
    :cond_1
    sget-object v0, Lpfu;->b:Locc;

    .line 149
    .line 150
    const-string v1, "beginBatchEdit()"

    .line 151
    .line 152
    invoke-virtual {v0, v1}, Locc;->a(Ljava/lang/String;)V

    .line 153
    .line 154
    .line 155
    invoke-interface {p0}, Landroid/view/inputmethod/InputConnection;->beginBatchEdit()Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 156
    .line 157
    .line 158
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 159
    .line 160
    .line 161
    return-void

    .line 162
    :catchall_0
    move-exception v0

    .line 163
    move-object p0, v0

    .line 164
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 165
    .line 166
    .line 167
    throw p0

    .line 168
    :pswitch_7
    iget-object v0, p0, Lmgh;->a:Ljava/lang/Object;

    .line 169
    .line 170
    iget-object p0, p0, Lmgh;->b:Ljava/lang/Object;

    .line 171
    .line 172
    check-cast p0, Lpaq;

    .line 173
    .line 174
    iget-object p0, p0, Lpaq;->a:Lpac;

    .line 175
    .line 176
    check-cast v0, Lqgf;

    .line 177
    .line 178
    invoke-interface {p0, v0}, Lpac;->O(Lqgf;)V

    .line 179
    .line 180
    .line 181
    return-void

    .line 182
    :pswitch_8
    new-instance v0, Lgbb;

    .line 183
    .line 184
    iget-object v1, p0, Lmgh;->b:Ljava/lang/Object;

    .line 185
    .line 186
    const/16 v2, 0x14

    .line 187
    .line 188
    invoke-direct {v0, v1, v2}, Lgbb;-><init>(Ljava/lang/Object;I)V

    .line 189
    .line 190
    .line 191
    iget-object p0, p0, Lmgh;->a:Ljava/lang/Object;

    .line 192
    .line 193
    invoke-static {p0, v0}, Lj$/lang/Iterable$-EL;->forEach(Ljava/lang/Iterable;Ljava/util/function/Consumer;)V

    .line 194
    .line 195
    .line 196
    return-void

    .line 197
    :pswitch_9
    iget-object v0, p0, Lmgh;->a:Ljava/lang/Object;

    .line 198
    .line 199
    :try_start_1
    invoke-interface {v0}, Ljava/lang/Runnable;->run()V
    :try_end_1
    .catch Ljava/lang/RuntimeException; {:try_start_1 .. :try_end_1} :catch_0

    .line 200
    .line 201
    .line 202
    return-void

    .line 203
    :catch_0
    move-exception v0

    .line 204
    iget-object p0, p0, Lmgh;->b:Ljava/lang/Object;

    .line 205
    .line 206
    new-instance v1, Lnme;

    .line 207
    .line 208
    const/4 v2, 0x6

    .line 209
    invoke-direct {v1, v0, v2}, Lnme;-><init>(Ljava/lang/Object;I)V

    .line 210
    .line 211
    .line 212
    check-cast p0, Lnpw;

    .line 213
    .line 214
    iget-object p0, p0, Lnpw;->a:Ljava/util/concurrent/ExecutorService;

    .line 215
    .line 216
    invoke-interface {p0, v1}, Ljava/util/concurrent/ExecutorService;->execute(Ljava/lang/Runnable;)V

    .line 217
    .line 218
    .line 219
    return-void

    .line 220
    :pswitch_a
    iget-object v0, p0, Lmgh;->a:Ljava/lang/Object;

    .line 221
    .line 222
    iget-object p0, p0, Lmgh;->b:Ljava/lang/Object;

    .line 223
    .line 224
    check-cast p0, Lybi;

    .line 225
    .line 226
    invoke-virtual {p0, v0}, Lybi;->execute(Ljava/lang/Runnable;)V

    .line 227
    .line 228
    .line 229
    return-void

    .line 230
    :pswitch_b
    iget-object v0, p0, Lmgh;->b:Ljava/lang/Object;

    .line 231
    .line 232
    check-cast v0, Lnpo;

    .line 233
    .line 234
    iget-boolean v1, v0, Lnpo;->d:Z

    .line 235
    .line 236
    if-nez v1, :cond_2

    .line 237
    .line 238
    iget-object p0, p0, Lmgh;->a:Ljava/lang/Object;

    .line 239
    .line 240
    invoke-virtual {v0, p0}, Lnpo;->c(Ljava/lang/Object;)V

    .line 241
    .line 242
    .line 243
    :cond_2
    invoke-virtual {v0}, Lnpo;->a()V

    .line 244
    .line 245
    .line 246
    return-void

    .line 247
    :pswitch_c
    iget-object v0, p0, Lmgh;->a:Ljava/lang/Object;

    .line 248
    .line 249
    check-cast v0, Lnlz;

    .line 250
    .line 251
    iput-object v3, v0, Lnlz;->i:Landroid/animation/Animator;

    .line 252
    .line 253
    iget-object v1, v0, Lnlz;->c:Lppl;

    .line 254
    .line 255
    invoke-virtual {v1}, Lppl;->b()Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 256
    .line 257
    .line 258
    move-result-object v1

    .line 259
    if-eqz v1, :cond_f

    .line 260
    .line 261
    iget-object p0, p0, Lmgh;->b:Ljava/lang/Object;

    .line 262
    .line 263
    iget-object v0, v0, Lnlz;->r:Lsqe;

    .line 264
    .line 265
    sget-object v3, Lmsa;->c:Lmsa;

    .line 266
    .line 267
    if-ne p0, v3, :cond_3

    .line 268
    .line 269
    invoke-virtual {v0, v1}, Lsqe;->p(Landroid/view/View;)V

    .line 270
    .line 271
    .line 272
    :cond_3
    iget-object p0, v0, Lsqe;->a:Ljava/lang/Object;

    .line 273
    .line 274
    check-cast p0, Lnls;

    .line 275
    .line 276
    iget-object v0, p0, Lnls;->i:Lnoa;

    .line 277
    .line 278
    invoke-virtual {v0, v2}, Lnoa;->e(Z)V

    .line 279
    .line 280
    .line 281
    invoke-virtual {p0}, Lnls;->l()V

    .line 282
    .line 283
    .line 284
    iget-object p0, p0, Lnls;->j:Lnok;

    .line 285
    .line 286
    iget-object v0, p0, Lnok;->b:Ljava/lang/Object;

    .line 287
    .line 288
    if-nez v0, :cond_4

    .line 289
    .line 290
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 291
    .line 292
    .line 293
    move-result-object v0

    .line 294
    iput-object v0, p0, Lnok;->b:Ljava/lang/Object;

    .line 295
    .line 296
    :cond_4
    iget-object v0, p0, Lnok;->c:Ljava/lang/Object;

    .line 297
    .line 298
    if-nez v0, :cond_5

    .line 299
    .line 300
    iget-object v0, p0, Lnok;->b:Ljava/lang/Object;

    .line 301
    .line 302
    iput-object v0, p0, Lnok;->c:Ljava/lang/Object;

    .line 303
    .line 304
    :cond_5
    iget-object p0, p0, Lnok;->a:Ljava/lang/Object;

    .line 305
    .line 306
    move-object v0, p0

    .line 307
    check-cast v0, Lqzm;

    .line 308
    .line 309
    const-string v1, "widget_view_first_show_timestamp"

    .line 310
    .line 311
    invoke-virtual {v0, v1}, Lqzm;->al(Ljava/lang/String;)Z

    .line 312
    .line 313
    .line 314
    move-result v0

    .line 315
    if-nez v0, :cond_f

    .line 316
    .line 317
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 318
    .line 319
    .line 320
    move-result-object v0

    .line 321
    invoke-virtual {v0}, Lj$/time/Instant;->toEpochMilli()J

    .line 322
    .line 323
    .line 324
    move-result-wide v0

    .line 325
    check-cast p0, Lcgm;

    .line 326
    .line 327
    const-string v2, "widget_view_first_show_timestamp"

    .line 328
    .line 329
    invoke-virtual {p0, v2, v0, v1}, Lcgm;->h(Ljava/lang/String;J)V

    .line 330
    .line 331
    .line 332
    return-void

    .line 333
    :pswitch_d
    iget-object v0, p0, Lmgh;->b:Ljava/lang/Object;

    .line 334
    .line 335
    iget-object p0, p0, Lmgh;->a:Ljava/lang/Object;

    .line 336
    .line 337
    check-cast p0, Lnli;

    .line 338
    .line 339
    check-cast v0, Lmsa;

    .line 340
    .line 341
    invoke-virtual {p0, v0}, Lnli;->h(Lmsa;)V

    .line 342
    .line 343
    .line 344
    return-void

    .line 345
    :pswitch_e
    iget-object v0, p0, Lmgh;->b:Ljava/lang/Object;

    .line 346
    .line 347
    move-object v4, v0

    .line 348
    check-cast v4, Lmrb;

    .line 349
    .line 350
    iget-boolean v5, v4, Lmrb;->f:Z

    .line 351
    .line 352
    if-eqz v5, :cond_f

    .line 353
    .line 354
    iget-object p0, p0, Lmgh;->a:Ljava/lang/Object;

    .line 355
    .line 356
    sget v5, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 357
    .line 358
    const/16 v6, 0x21

    .line 359
    .line 360
    if-lt v5, v6, :cond_6

    .line 361
    .line 362
    const/16 v5, 0x4000

    .line 363
    .line 364
    goto :goto_0

    .line 365
    :cond_6
    const/16 v5, 0x20

    .line 366
    .line 367
    :goto_0
    invoke-static {v5}, Landroid/view/accessibility/AccessibilityEvent;->obtain(I)Landroid/view/accessibility/AccessibilityEvent;

    .line 368
    .line 369
    .line 370
    move-result-object v5

    .line 371
    const-string v6, ""

    .line 372
    .line 373
    invoke-virtual {v5, v6}, Landroid/view/accessibility/AccessibilityEvent;->setClassName(Ljava/lang/CharSequence;)V

    .line 374
    .line 375
    .line 376
    iget-object v4, v4, Lmrb;->d:Landroid/content/Context;

    .line 377
    .line 378
    invoke-virtual {v4}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 379
    .line 380
    .line 381
    move-result-object v4

    .line 382
    invoke-virtual {v5, v4}, Landroid/view/accessibility/AccessibilityEvent;->setPackageName(Ljava/lang/CharSequence;)V

    .line 383
    .line 384
    .line 385
    invoke-virtual {v5, v2}, Landroid/view/accessibility/AccessibilityEvent;->setEnabled(Z)V

    .line 386
    .line 387
    .line 388
    invoke-virtual {v5, p0}, Landroid/view/accessibility/AccessibilityEvent;->setContentDescription(Ljava/lang/CharSequence;)V

    .line 389
    .line 390
    .line 391
    invoke-virtual {v5}, Landroid/view/accessibility/AccessibilityEvent;->getText()Ljava/util/List;

    .line 392
    .line 393
    .line 394
    move-result-object v2

    .line 395
    invoke-interface {v2, p0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 396
    .line 397
    .line 398
    invoke-virtual {v5, v3}, Landroid/view/accessibility/AccessibilityEvent;->setSource(Landroid/view/View;)V

    .line 399
    .line 400
    .line 401
    :try_start_2
    check-cast v0, Lmrb;

    .line 402
    .line 403
    iget-object p0, v0, Lmrb;->c:Landroid/view/accessibility/AccessibilityManager;

    .line 404
    .line 405
    invoke-virtual {p0, v5}, Landroid/view/accessibility/AccessibilityManager;->sendAccessibilityEvent(Landroid/view/accessibility/AccessibilityEvent;)V
    :try_end_2
    .catch Ljava/lang/IllegalStateException; {:try_start_2 .. :try_end_2} :catch_1

    .line 406
    .line 407
    .line 408
    return-void

    .line 409
    :catch_1
    move-exception v0

    .line 410
    move-object p0, v0

    .line 411
    sget-object v0, Lmrb;->a:Lxhg;

    .line 412
    .line 413
    sget-object v2, Lood;->a:Lood;

    .line 414
    .line 415
    invoke-virtual {v0, v2}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 416
    .line 417
    .line 418
    move-result-object v0

    .line 419
    invoke-interface {v0, p0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 420
    .line 421
    .line 422
    move-result-object p0

    .line 423
    check-cast p0, Lxhd;

    .line 424
    .line 425
    const-string v0, "com/google/android/libraries/inputmethod/accessibility/AccessibilityUtils"

    .line 426
    .line 427
    const-string v2, "announceInternal"

    .line 428
    .line 429
    const/16 v3, 0x2e8

    .line 430
    .line 431
    const-string v4, "AccessibilityUtils.java"

    .line 432
    .line 433
    invoke-interface {p0, v0, v2, v3, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 434
    .line 435
    .line 436
    move-result-object p0

    .line 437
    check-cast p0, Lxhd;

    .line 438
    .line 439
    const-string v0, "accessibilityManager can\'t send event when accessibility is not enabled"

    .line 440
    .line 441
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 442
    .line 443
    .line 444
    sget p0, Lqht;->a:I

    .line 445
    .line 446
    sget-object p0, Lqhw;->e:Ljava/util/concurrent/atomic/AtomicReference;

    .line 447
    .line 448
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 449
    .line 450
    .line 451
    move-result-object p0

    .line 452
    check-cast p0, Lqhw;

    .line 453
    .line 454
    sget-object v0, Lmqw;->a:Lmqw;

    .line 455
    .line 456
    new-array v1, v1, [Ljava/lang/Object;

    .line 457
    .line 458
    invoke-interface {p0, v0, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 459
    .line 460
    .line 461
    return-void

    .line 462
    :pswitch_f
    iget-object v0, p0, Lmgh;->b:Ljava/lang/Object;

    .line 463
    .line 464
    move-object v1, v0

    .line 465
    check-cast v1, Lmgn;

    .line 466
    .line 467
    iget-object v1, v1, Lmgn;->a:Ljava/lang/Object;

    .line 468
    .line 469
    monitor-enter v1

    .line 470
    :try_start_3
    check-cast v0, Lmgn;

    .line 471
    .line 472
    iget-object v0, v0, Lmgn;->b:Ljava/lang/Object;

    .line 473
    .line 474
    if-eqz v0, :cond_7

    .line 475
    .line 476
    iget-object p0, p0, Lmgh;->a:Ljava/lang/Object;

    .line 477
    .line 478
    check-cast p0, Lmgt;

    .line 479
    .line 480
    invoke-virtual {p0}, Lmgt;->e()Ljava/lang/Object;

    .line 481
    .line 482
    .line 483
    move-result-object p0

    .line 484
    invoke-interface {v0, p0}, Lmgp;->e(Ljava/lang/Object;)V

    .line 485
    .line 486
    .line 487
    :cond_7
    monitor-exit v1

    .line 488
    return-void

    .line 489
    :goto_1
    monitor-exit v1
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 490
    throw p0

    .line 491
    :catchall_1
    move-exception v0

    .line 492
    move-object p0, v0

    .line 493
    goto :goto_1

    .line 494
    :pswitch_10
    iget-object v0, p0, Lmgh;->b:Ljava/lang/Object;

    .line 495
    .line 496
    move-object v1, v0

    .line 497
    check-cast v1, Lmgn;

    .line 498
    .line 499
    iget-object v1, v1, Lmgn;->a:Ljava/lang/Object;

    .line 500
    .line 501
    monitor-enter v1

    .line 502
    :try_start_4
    check-cast v0, Lmgn;

    .line 503
    .line 504
    iget-object v0, v0, Lmgn;->b:Ljava/lang/Object;

    .line 505
    .line 506
    if-eqz v0, :cond_9

    .line 507
    .line 508
    iget-object p0, p0, Lmgh;->a:Ljava/lang/Object;

    .line 509
    .line 510
    check-cast p0, Lmgt;

    .line 511
    .line 512
    invoke-virtual {p0}, Lmgt;->d()Ljava/lang/Exception;

    .line 513
    .line 514
    .line 515
    move-result-object p0

    .line 516
    if-eqz p0, :cond_8

    .line 517
    .line 518
    invoke-interface {v0, p0}, Lmgo;->d(Ljava/lang/Exception;)V

    .line 519
    .line 520
    .line 521
    goto :goto_2

    .line 522
    :cond_8
    new-instance p0, Ljava/lang/NullPointerException;

    .line 523
    .line 524
    const-string v0, "null reference"

    .line 525
    .line 526
    invoke-direct {p0, v0}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 527
    .line 528
    .line 529
    throw p0

    .line 530
    :cond_9
    :goto_2
    monitor-exit v1

    .line 531
    return-void

    .line 532
    :goto_3
    monitor-exit v1
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_2

    .line 533
    throw p0

    .line 534
    :catchall_2
    move-exception v0

    .line 535
    move-object p0, v0

    .line 536
    goto :goto_3

    .line 537
    :pswitch_11
    iget-object v0, p0, Lmgh;->b:Ljava/lang/Object;

    .line 538
    .line 539
    move-object v1, v0

    .line 540
    check-cast v1, Lmgn;

    .line 541
    .line 542
    iget-object v1, v1, Lmgn;->a:Ljava/lang/Object;

    .line 543
    .line 544
    monitor-enter v1

    .line 545
    :try_start_5
    check-cast v0, Lmgn;

    .line 546
    .line 547
    iget-object v0, v0, Lmgn;->b:Ljava/lang/Object;

    .line 548
    .line 549
    if-eqz v0, :cond_a

    .line 550
    .line 551
    iget-object p0, p0, Lmgh;->a:Ljava/lang/Object;

    .line 552
    .line 553
    check-cast p0, Lmgt;

    .line 554
    .line 555
    invoke-interface {v0, p0}, Lmgm;->a(Lmgt;)V

    .line 556
    .line 557
    .line 558
    :cond_a
    monitor-exit v1

    .line 559
    return-void

    .line 560
    :goto_4
    monitor-exit v1
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_3

    .line 561
    throw p0

    .line 562
    :catchall_3
    move-exception v0

    .line 563
    move-object p0, v0

    .line 564
    goto :goto_4

    .line 565
    :pswitch_12
    iget-object v0, p0, Lmgh;->a:Ljava/lang/Object;

    .line 566
    .line 567
    check-cast v0, Llla;

    .line 568
    .line 569
    iget-object v1, v0, Llla;->b:Llkh;

    .line 570
    .line 571
    iget-object v4, v0, Llla;->e:Llld;

    .line 572
    .line 573
    iget-object v4, v4, Llld;->k:Ljava/util/Map;

    .line 574
    .line 575
    invoke-interface {v4, v1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 576
    .line 577
    .line 578
    move-result-object v1

    .line 579
    check-cast v1, Llky;

    .line 580
    .line 581
    if-eqz v1, :cond_f

    .line 582
    .line 583
    iget-object v4, p0, Lmgh;->b:Ljava/lang/Object;

    .line 584
    .line 585
    check-cast v4, Llhx;

    .line 586
    .line 587
    invoke-virtual {v4}, Llhx;->d()Z

    .line 588
    .line 589
    .line 590
    move-result v4

    .line 591
    if-eqz v4, :cond_c

    .line 592
    .line 593
    iput-boolean v2, v0, Llla;->d:Z

    .line 594
    .line 595
    iget-object v2, v0, Llla;->a:Llje;

    .line 596
    .line 597
    invoke-interface {v2}, Llje;->o()Z

    .line 598
    .line 599
    .line 600
    move-result v4

    .line 601
    if-nez v4, :cond_b

    .line 602
    .line 603
    :try_start_6
    invoke-interface {v2}, Llje;->j()Ljava/util/Set;

    .line 604
    .line 605
    .line 606
    move-result-object v0

    .line 607
    invoke-interface {v2, v3, v0}, Llje;->q(Llnl;Ljava/util/Set;)V
    :try_end_6
    .catch Ljava/lang/SecurityException; {:try_start_6 .. :try_end_6} :catch_2

    .line 608
    .line 609
    .line 610
    return-void

    .line 611
    :catch_2
    move-exception v0

    .line 612
    const-string v2, "GoogleApiManager"

    .line 613
    .line 614
    const-string v4, "Failed to get service from broker. "

    .line 615
    .line 616
    invoke-static {v2, v4, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 617
    .line 618
    .line 619
    iget-object p0, p0, Lmgh;->a:Ljava/lang/Object;

    .line 620
    .line 621
    check-cast p0, Llla;

    .line 622
    .line 623
    iget-object p0, p0, Llla;->a:Llje;

    .line 624
    .line 625
    const-string v0, "Failed to get service from broker."

    .line 626
    .line 627
    invoke-interface {p0, v0}, Llje;->l(Ljava/lang/String;)V

    .line 628
    .line 629
    .line 630
    new-instance v4, Llhx;

    .line 631
    .line 632
    const/4 v9, 0x0

    .line 633
    const/4 v10, 0x0

    .line 634
    const/4 v5, 0x1

    .line 635
    const/16 v6, 0xa

    .line 636
    .line 637
    const/4 v7, 0x0

    .line 638
    const/4 v8, 0x0

    .line 639
    invoke-direct/range {v4 .. v10}, Llhx;-><init>(IILandroid/app/PendingIntent;Ljava/lang/String;Ljava/lang/Integer;Landroid/os/Bundle;)V

    .line 640
    .line 641
    .line 642
    invoke-virtual {v1, v4, v3}, Llky;->k(Llhx;Ljava/lang/Exception;)V

    .line 643
    .line 644
    .line 645
    goto :goto_6

    .line 646
    :cond_b
    invoke-virtual {v0}, Llla;->c()V

    .line 647
    .line 648
    .line 649
    goto :goto_6

    .line 650
    :cond_c
    iget-object p0, p0, Lmgh;->b:Ljava/lang/Object;

    .line 651
    .line 652
    check-cast p0, Llhx;

    .line 653
    .line 654
    invoke-virtual {v1, p0, v3}, Llky;->k(Llhx;Ljava/lang/Exception;)V

    .line 655
    .line 656
    .line 657
    goto :goto_6

    .line 658
    :pswitch_13
    :try_start_7
    iget-object v0, p0, Lmgh;->b:Ljava/lang/Object;

    .line 659
    .line 660
    check-cast v0, Lmgi;

    .line 661
    .line 662
    iget-object v0, v0, Lmgi;->a:Lmgf;

    .line 663
    .line 664
    iget-object v1, p0, Lmgh;->a:Ljava/lang/Object;

    .line 665
    .line 666
    check-cast v1, Lmgt;

    .line 667
    .line 668
    invoke-interface {v0, v1}, Lmgf;->a(Lmgt;)Ljava/lang/Object;

    .line 669
    .line 670
    .line 671
    move-result-object v0

    .line 672
    check-cast v0, Lmgt;
    :try_end_7
    .catch Lmgr; {:try_start_7 .. :try_end_7} :catch_4
    .catch Ljava/lang/Exception; {:try_start_7 .. :try_end_7} :catch_3

    .line 673
    .line 674
    iget-object p0, p0, Lmgh;->b:Ljava/lang/Object;

    .line 675
    .line 676
    if-nez v0, :cond_d

    .line 677
    .line 678
    new-instance v0, Ljava/lang/NullPointerException;

    .line 679
    .line 680
    const-string v1, "Continuation returned null"

    .line 681
    .line 682
    invoke-direct {v0, v1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 683
    .line 684
    .line 685
    check-cast p0, Lmgi;

    .line 686
    .line 687
    invoke-virtual {p0, v0}, Lmgi;->d(Ljava/lang/Exception;)V

    .line 688
    .line 689
    .line 690
    goto :goto_6

    .line 691
    :cond_d
    sget-object v1, Lmgw;->b:Ljava/util/concurrent/Executor;

    .line 692
    .line 693
    invoke-virtual {v0, v1, p0}, Lmgt;->k(Ljava/util/concurrent/Executor;Lmgp;)V

    .line 694
    .line 695
    .line 696
    invoke-virtual {v0, v1, p0}, Lmgt;->j(Ljava/util/concurrent/Executor;Lmgo;)V

    .line 697
    .line 698
    .line 699
    invoke-virtual {v0, v1, p0}, Lmgt;->h(Ljava/util/concurrent/Executor;Lmgl;)V

    .line 700
    .line 701
    .line 702
    goto :goto_6

    .line 703
    :catch_3
    move-exception v0

    .line 704
    iget-object p0, p0, Lmgh;->b:Ljava/lang/Object;

    .line 705
    .line 706
    check-cast p0, Lmgi;

    .line 707
    .line 708
    iget-object p0, p0, Lmgi;->b:Lmgy;

    .line 709
    .line 710
    invoke-virtual {p0, v0}, Lmgy;->p(Ljava/lang/Exception;)V

    .line 711
    .line 712
    .line 713
    goto :goto_6

    .line 714
    :catch_4
    move-exception v0

    .line 715
    invoke-virtual {v0}, Lmgr;->getCause()Ljava/lang/Throwable;

    .line 716
    .line 717
    .line 718
    move-result-object v1

    .line 719
    instance-of v1, v1, Ljava/lang/Exception;

    .line 720
    .line 721
    iget-object p0, p0, Lmgh;->b:Ljava/lang/Object;

    .line 722
    .line 723
    if-eqz v1, :cond_e

    .line 724
    .line 725
    invoke-virtual {v0}, Lmgr;->getCause()Ljava/lang/Throwable;

    .line 726
    .line 727
    .line 728
    move-result-object v0

    .line 729
    check-cast v0, Ljava/lang/Exception;

    .line 730
    .line 731
    check-cast p0, Lmgi;

    .line 732
    .line 733
    iget-object p0, p0, Lmgi;->b:Lmgy;

    .line 734
    .line 735
    invoke-virtual {p0, v0}, Lmgy;->p(Ljava/lang/Exception;)V

    .line 736
    .line 737
    .line 738
    goto :goto_6

    .line 739
    :cond_e
    check-cast p0, Lmgi;

    .line 740
    .line 741
    iget-object p0, p0, Lmgi;->b:Lmgy;

    .line 742
    .line 743
    invoke-virtual {p0, v0}, Lmgy;->p(Ljava/lang/Exception;)V

    .line 744
    .line 745
    .line 746
    goto :goto_6

    .line 747
    :goto_5
    :try_start_8
    invoke-static {p0}, Llgo;->a(Laayi;)Llgo;

    .line 748
    .line 749
    .line 750
    move-result-object p0

    .line 751
    iput-object p0, v1, Llgt;->j:Llgo;
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_4

    .line 752
    .line 753
    iget-object p0, v1, Llgt;->d:Ljava/util/concurrent/locks/ReentrantReadWriteLock;

    .line 754
    .line 755
    invoke-virtual {p0}, Ljava/util/concurrent/locks/ReentrantReadWriteLock;->writeLock()Ljava/util/concurrent/locks/ReentrantReadWriteLock$WriteLock;

    .line 756
    .line 757
    .line 758
    move-result-object p0

    .line 759
    invoke-virtual {p0}, Ljava/util/concurrent/locks/ReentrantReadWriteLock$WriteLock;->unlock()V

    .line 760
    .line 761
    .line 762
    :cond_f
    :goto_6
    return-void

    .line 763
    :catchall_4
    move-exception v0

    .line 764
    move-object p0, v0

    .line 765
    iget-object v0, v1, Llgt;->d:Ljava/util/concurrent/locks/ReentrantReadWriteLock;

    .line 766
    .line 767
    invoke-virtual {v0}, Ljava/util/concurrent/locks/ReentrantReadWriteLock;->writeLock()Ljava/util/concurrent/locks/ReentrantReadWriteLock$WriteLock;

    .line 768
    .line 769
    .line 770
    move-result-object v0

    .line 771
    invoke-virtual {v0}, Ljava/util/concurrent/locks/ReentrantReadWriteLock$WriteLock;->unlock()V

    .line 772
    .line 773
    .line 774
    throw p0

    .line 775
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
