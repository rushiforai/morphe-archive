.class public final synthetic Llxj;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 16
    iput p3, p0, Llxj;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Llxj;->a:Ljava/lang/Object;

    iput-object p2, p0, Llxj;->b:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V
    .locals 0

    .line 14
    iput p3, p0, Llxj;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Llxj;->b:Ljava/lang/Object;

    iput-object p2, p0, Llxj;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Lmgg;Lmgt;I)V
    .locals 0

    .line 1
    iput p3, p0, Llxj;->$cid:I

    .line 2
    .line 3
    iput-object p2, p0, Llxj;->b:Ljava/lang/Object;

    .line 4
    .line 5
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    iput-object p1, p0, Llxj;->a:Ljava/lang/Object;

    .line 9
    .line 10
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 11
    .line 12
    .line 13
    return-void
.end method

.method public constructor <init>(Lmgq;Lmgt;I)V
    .locals 0

    .line 17
    iput p3, p0, Llxj;->$cid:I

    iput-object p2, p0, Llxj;->b:Ljava/lang/Object;

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Llxj;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Lmgy;Ljava/util/concurrent/Callable;I)V
    .locals 0

    .line 15
    iput p3, p0, Llxj;->$cid:I

    iput-object p1, p0, Llxj;->a:Ljava/lang/Object;

    iput-object p2, p0, Llxj;->b:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public final run()V
    .locals 15

    .line 1
    iget v0, p0, Llxj;->$cid:I

    .line 2
    .line 3
    const-string v1, "com/google/android/libraries/assistant/apa/utils/grpc/stream/ThreadSafeStreamObserverImpl"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    const/4 v3, 0x0

    .line 7
    const/4 v4, 0x1

    .line 8
    packed-switch v0, :pswitch_data_0

    .line 9
    .line 10
    .line 11
    iget-object v0, p0, Llxj;->b:Ljava/lang/Object;

    .line 12
    .line 13
    check-cast v0, Lndw;

    .line 14
    .line 15
    invoke-virtual {v0}, Lndw;->f()Z

    .line 16
    .line 17
    .line 18
    move-result v1

    .line 19
    if-eqz v1, :cond_14

    .line 20
    .line 21
    iget-object p0, p0, Llxj;->a:Ljava/lang/Object;

    .line 22
    .line 23
    invoke-interface {p0}, Lndv;->dismiss()V

    .line 24
    .line 25
    .line 26
    sget-object p0, Lndw;->a:Lxhg;

    .line 27
    .line 28
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 29
    .line 30
    .line 31
    move-result-object p0

    .line 32
    check-cast p0, Lxhd;

    .line 33
    .line 34
    const/16 v1, 0x85

    .line 35
    .line 36
    const-string v2, "AlertDialogFragmentPeer.java"

    .line 37
    .line 38
    const-string v3, "com/google/android/libraries/inputmethod/alertdialog/AlertDialogFragmentPeer"

    .line 39
    .line 40
    const-string v4, "waitAlertDialogNotificationListener"

    .line 41
    .line 42
    invoke-interface {p0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 43
    .line 44
    .line 45
    move-result-object p0

    .line 46
    check-cast p0, Lxhd;

    .line 47
    .line 48
    iget-object v0, v0, Lndw;->b:Ljava/lang/String;

    .line 49
    .line 50
    const-string v1, "Auto dismiss dialog \'%s\' as it is not reshow in time"

    .line 51
    .line 52
    invoke-interface {p0, v1, v0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 53
    .line 54
    .line 55
    return-void

    .line 56
    :pswitch_0
    iget-object v0, p0, Llxj;->a:Ljava/lang/Object;

    .line 57
    .line 58
    check-cast v0, Lnas;

    .line 59
    .line 60
    iput-object v3, v0, Lnas;->d:Lbwe;

    .line 61
    .line 62
    iget-object p0, p0, Llxj;->b:Ljava/lang/Object;

    .line 63
    .line 64
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 65
    .line 66
    .line 67
    return-void

    .line 68
    :pswitch_1
    iget-object v0, p0, Llxj;->b:Ljava/lang/Object;

    .line 69
    .line 70
    check-cast v0, Lnao;

    .line 71
    .line 72
    iput-object v3, v0, Lnao;->d:Ljava/lang/Runnable;

    .line 73
    .line 74
    iget-object p0, p0, Llxj;->a:Ljava/lang/Object;

    .line 75
    .line 76
    if-eqz p0, :cond_0

    .line 77
    .line 78
    check-cast p0, Lnan;

    .line 79
    .line 80
    iget v1, p0, Lnan;->b:I

    .line 81
    .line 82
    iget v3, p0, Lnan;->a:I

    .line 83
    .line 84
    invoke-virtual {v0, v3, v1}, Lnao;->j(II)V

    .line 85
    .line 86
    .line 87
    iget p0, p0, Lnan;->c:I

    .line 88
    .line 89
    invoke-virtual {v0, v2, p0, v4}, Lnao;->k(IIZ)V

    .line 90
    .line 91
    .line 92
    goto :goto_0

    .line 93
    :cond_0
    invoke-virtual {v0, v2}, Lnao;->d(Z)V

    .line 94
    .line 95
    .line 96
    :goto_0
    iget-object p0, v0, Lnao;->i:Lnas;

    .line 97
    .line 98
    if-eqz p0, :cond_1

    .line 99
    .line 100
    iget-object p0, p0, Lnas;->a:Loxc;

    .line 101
    .line 102
    const/16 v1, 0xff

    .line 103
    .line 104
    invoke-virtual {p0, v1}, Loxc;->setAlpha(I)V

    .line 105
    .line 106
    .line 107
    :cond_1
    iget-object p0, v0, Lnao;->b:Ljava/lang/Runnable;

    .line 108
    .line 109
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 110
    .line 111
    .line 112
    return-void

    .line 113
    :pswitch_2
    iget-object v0, p0, Llxj;->a:Ljava/lang/Object;

    .line 114
    .line 115
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 116
    .line 117
    .line 118
    move-result-object v1

    .line 119
    check-cast v0, Lnag;

    .line 120
    .line 121
    iput-object v1, v0, Lnag;->b:Lj$/time/Instant;

    .line 122
    .line 123
    iget-object p0, p0, Llxj;->b:Ljava/lang/Object;

    .line 124
    .line 125
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 126
    .line 127
    .line 128
    return-void

    .line 129
    :pswitch_3
    iget-object v0, p0, Llxj;->b:Ljava/lang/Object;

    .line 130
    .line 131
    check-cast v0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;

    .line 132
    .line 133
    iput-object v3, v0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->h:Ljava/lang/String;

    .line 134
    .line 135
    iput-object v3, v0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->g:Ljava/lang/Runnable;

    .line 136
    .line 137
    iget-object v1, v0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->b:Lazo;

    .line 138
    .line 139
    iget-object p0, p0, Llxj;->a:Ljava/lang/Object;

    .line 140
    .line 141
    check-cast p0, Lmvd;

    .line 142
    .line 143
    iget-object p0, p0, Lmvd;->b:Ljava/lang/String;

    .line 144
    .line 145
    invoke-virtual {v1, p0}, Lbar;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 146
    .line 147
    .line 148
    move-result-object p0

    .line 149
    check-cast p0, Lmzu;

    .line 150
    .line 151
    if-eqz p0, :cond_14

    .line 152
    .line 153
    iget-object v1, p0, Lmzu;->a:Lmvd;

    .line 154
    .line 155
    iget-object p0, p0, Lmzu;->b:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 156
    .line 157
    invoke-virtual {v0, p0, v1, v2}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsBar;->H(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;Lmvd;Z)V

    .line 158
    .line 159
    .line 160
    return-void

    .line 161
    :pswitch_4
    iget-object v0, p0, Llxj;->b:Ljava/lang/Object;

    .line 162
    .line 163
    iget-object p0, p0, Llxj;->a:Ljava/lang/Object;

    .line 164
    .line 165
    check-cast p0, Lmyx;

    .line 166
    .line 167
    check-cast v0, Lxaf;

    .line 168
    .line 169
    invoke-virtual {p0, v0}, Lmyx;->u(Lxaf;)V

    .line 170
    .line 171
    .line 172
    return-void

    .line 173
    :pswitch_5
    iget-object v0, p0, Llxj;->b:Ljava/lang/Object;

    .line 174
    .line 175
    check-cast v0, Lmyu;

    .line 176
    .line 177
    iget-boolean v1, v0, Lmyu;->q:Z

    .line 178
    .line 179
    if-nez v1, :cond_14

    .line 180
    .line 181
    iget-object p0, p0, Llxj;->a:Ljava/lang/Object;

    .line 182
    .line 183
    iget-object v1, v0, Lmyu;->o:Lmyt;

    .line 184
    .line 185
    invoke-static {p0, v1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 186
    .line 187
    .line 188
    move-result v1

    .line 189
    if-eqz v1, :cond_14

    .line 190
    .line 191
    iget-object v1, v0, Lmyu;->s:Lnrb;

    .line 192
    .line 193
    check-cast p0, Lmyt;

    .line 194
    .line 195
    iget-object v4, p0, Lmyt;->a:Ljava/lang/String;

    .line 196
    .line 197
    invoke-virtual {v1, v4}, Lnrb;->g(Ljava/lang/String;)Z

    .line 198
    .line 199
    .line 200
    move-result v5

    .line 201
    const-string v6, "personalizeTopBar"

    .line 202
    .line 203
    const-string v7, "com/google/android/libraries/inputmethod/accesspoint/impl/CustomizedOrderPersonalizeTopBarHandler"

    .line 204
    .line 205
    const-string v8, "CustomizedOrderPersonalizeTopBarHandler.java"

    .line 206
    .line 207
    if-eqz v5, :cond_9

    .line 208
    .line 209
    new-instance v5, Lxad;

    .line 210
    .line 211
    invoke-direct {v5}, Lxad;-><init>()V

    .line 212
    .line 213
    .line 214
    invoke-virtual {v1}, Lnrb;->e()I

    .line 215
    .line 216
    .line 217
    move-result v9

    .line 218
    iget-object v10, v1, Lnrb;->b:Ljava/lang/Object;

    .line 219
    .line 220
    check-cast v10, Lmwv;

    .line 221
    .line 222
    invoke-static {v10}, Lmwv;->o(Lmwv;)Lwyx;

    .line 223
    .line 224
    .line 225
    move-result-object v10

    .line 226
    invoke-interface {v10}, Ljava/util/List;->size()I

    .line 227
    .line 228
    .line 229
    move-result v11

    .line 230
    move v12, v2

    .line 231
    :goto_1
    if-ge v2, v11, :cond_3

    .line 232
    .line 233
    invoke-interface {v10, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 234
    .line 235
    .line 236
    move-result-object v13

    .line 237
    check-cast v13, Ljava/lang/String;

    .line 238
    .line 239
    if-ge v12, v9, :cond_3

    .line 240
    .line 241
    invoke-virtual {v1, v13}, Lnrb;->g(Ljava/lang/String;)Z

    .line 242
    .line 243
    .line 244
    move-result v14

    .line 245
    if-eqz v14, :cond_2

    .line 246
    .line 247
    invoke-virtual {v5, v13}, Lxad;->h(Ljava/lang/Object;)V

    .line 248
    .line 249
    .line 250
    add-int/lit8 v12, v12, 0x1

    .line 251
    .line 252
    :cond_2
    add-int/lit8 v2, v2, 0x1

    .line 253
    .line 254
    goto :goto_1

    .line 255
    :cond_3
    invoke-virtual {v5}, Lxad;->g()Lxaf;

    .line 256
    .line 257
    .line 258
    move-result-object v1

    .line 259
    invoke-virtual {v1, v4}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 260
    .line 261
    .line 262
    move-result v2

    .line 263
    if-eqz v2, :cond_4

    .line 264
    .line 265
    sget-object v1, Lmyu;->m:Lxhg;

    .line 266
    .line 267
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 268
    .line 269
    .line 270
    move-result-object v1

    .line 271
    check-cast v1, Lxhd;

    .line 272
    .line 273
    const/16 v2, 0xb4

    .line 274
    .line 275
    invoke-interface {v1, v7, v6, v2, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 276
    .line 277
    .line 278
    move-result-object v1

    .line 279
    check-cast v1, Lxhd;

    .line 280
    .line 281
    const-string v2, "The feature is already on the top bar"

    .line 282
    .line 283
    invoke-interface {v1, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 284
    .line 285
    .line 286
    invoke-virtual {v0, p0}, Lmyu;->u(Lmyt;)V

    .line 287
    .line 288
    .line 289
    return-void

    .line 290
    :cond_4
    invoke-virtual {v1}, Lxaf;->size()I

    .line 291
    .line 292
    .line 293
    move-result v2

    .line 294
    const/4 v4, 0x3

    .line 295
    if-lt v2, v4, :cond_8

    .line 296
    .line 297
    iget-object v2, v0, Lmyu;->n:Lqzm;

    .line 298
    .line 299
    invoke-static {v2}, Lmvk;->a(Lqzm;)Ljava/util/Map;

    .line 300
    .line 301
    .line 302
    move-result-object v2

    .line 303
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 304
    .line 305
    .line 306
    move-result-object v4

    .line 307
    sget-object v5, Lmve;->i:Lomh;

    .line 308
    .line 309
    invoke-interface {v5}, Lomh;->g()Ljava/lang/Object;

    .line 310
    .line 311
    .line 312
    move-result-object v5

    .line 313
    check-cast v5, Ljava/lang/Long;

    .line 314
    .line 315
    invoke-virtual {v5}, Ljava/lang/Long;->longValue()J

    .line 316
    .line 317
    .line 318
    move-result-wide v9

    .line 319
    invoke-static {v9, v10}, Lj$/time/Duration;->ofDays(J)Lj$/time/Duration;

    .line 320
    .line 321
    .line 322
    move-result-object v5

    .line 323
    invoke-virtual {v1}, Lxaf;->k()Lxfo;

    .line 324
    .line 325
    .line 326
    move-result-object v1

    .line 327
    :goto_2
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 328
    .line 329
    .line 330
    move-result v9

    .line 331
    if-eqz v9, :cond_6

    .line 332
    .line 333
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 334
    .line 335
    .line 336
    move-result-object v9

    .line 337
    check-cast v9, Ljava/lang/String;

    .line 338
    .line 339
    invoke-interface {v2, v9}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 340
    .line 341
    .line 342
    move-result-object v10

    .line 343
    check-cast v10, Ljava/util/ArrayDeque;

    .line 344
    .line 345
    if-eqz v10, :cond_5

    .line 346
    .line 347
    invoke-virtual {v10}, Ljava/util/ArrayDeque;->peekLast()Ljava/lang/Object;

    .line 348
    .line 349
    .line 350
    move-result-object v10

    .line 351
    check-cast v10, Ljava/lang/Long;

    .line 352
    .line 353
    if-eqz v10, :cond_5

    .line 354
    .line 355
    invoke-virtual {v10}, Ljava/lang/Long;->longValue()J

    .line 356
    .line 357
    .line 358
    move-result-wide v10

    .line 359
    invoke-static {v10, v11}, Lj$/time/Instant;->ofEpochMilli(J)Lj$/time/Instant;

    .line 360
    .line 361
    .line 362
    move-result-object v10

    .line 363
    invoke-static {v10, v4}, Lj$/time/Duration;->between(Lj$/time/temporal/Temporal;Lj$/time/temporal/Temporal;)Lj$/time/Duration;

    .line 364
    .line 365
    .line 366
    move-result-object v10

    .line 367
    invoke-virtual {v10, v5}, Lj$/time/Duration;->compareTo(Lj$/time/Duration;)I

    .line 368
    .line 369
    .line 370
    move-result v10

    .line 371
    if-gez v10, :cond_5

    .line 372
    .line 373
    goto :goto_2

    .line 374
    :cond_5
    move-object v3, v9

    .line 375
    :cond_6
    if-eqz v3, :cond_7

    .line 376
    .line 377
    sget-object v1, Lmyu;->m:Lxhg;

    .line 378
    .line 379
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 380
    .line 381
    .line 382
    move-result-object v1

    .line 383
    check-cast v1, Lxhd;

    .line 384
    .line 385
    const/16 v2, 0xbe

    .line 386
    .line 387
    invoke-interface {v1, v7, v6, v2, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 388
    .line 389
    .line 390
    move-result-object v1

    .line 391
    check-cast v1, Lxhd;

    .line 392
    .line 393
    const-string v2, "Find unused feature on top bar %s"

    .line 394
    .line 395
    invoke-interface {v1, v2, v3}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 396
    .line 397
    .line 398
    invoke-virtual {v0, p0, v3}, Lmyu;->t(Lmyt;Ljava/lang/String;)V

    .line 399
    .line 400
    .line 401
    return-void

    .line 402
    :cond_7
    sget-object v1, Lmyu;->m:Lxhg;

    .line 403
    .line 404
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 405
    .line 406
    .line 407
    move-result-object v1

    .line 408
    check-cast v1, Lxhd;

    .line 409
    .line 410
    const/16 v2, 0xc1

    .line 411
    .line 412
    invoke-interface {v1, v7, v6, v2, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 413
    .line 414
    .line 415
    move-result-object v1

    .line 416
    check-cast v1, Lxhd;

    .line 417
    .line 418
    const-string v2, "No unused access point found on bar to replace, check next time"

    .line 419
    .line 420
    invoke-interface {v1, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 421
    .line 422
    .line 423
    invoke-virtual {v0, p0}, Lmyu;->v(Lmyt;)V

    .line 424
    .line 425
    .line 426
    return-void

    .line 427
    :cond_8
    sget-object v1, Lmyu;->m:Lxhg;

    .line 428
    .line 429
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 430
    .line 431
    .line 432
    move-result-object v1

    .line 433
    check-cast v1, Lxhd;

    .line 434
    .line 435
    const/16 v2, 0xb9

    .line 436
    .line 437
    invoke-interface {v1, v7, v6, v2, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 438
    .line 439
    .line 440
    move-result-object v1

    .line 441
    check-cast v1, Lxhd;

    .line 442
    .line 443
    const-string v2, "Less than 3 icons on top bar"

    .line 444
    .line 445
    invoke-interface {v1, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 446
    .line 447
    .line 448
    invoke-virtual {v0, p0, v3}, Lmyu;->t(Lmyt;Ljava/lang/String;)V

    .line 449
    .line 450
    .line 451
    return-void

    .line 452
    :cond_9
    sget-object p0, Lmyu;->m:Lxhg;

    .line 453
    .line 454
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 455
    .line 456
    .line 457
    move-result-object p0

    .line 458
    check-cast p0, Lxhd;

    .line 459
    .line 460
    const/16 v0, 0xad

    .line 461
    .line 462
    invoke-interface {p0, v7, v6, v0, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 463
    .line 464
    .line 465
    move-result-object p0

    .line 466
    check-cast p0, Lxhd;

    .line 467
    .line 468
    const-string v0, "The feature %s is not available"

    .line 469
    .line 470
    invoke-interface {p0, v0, v4}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 471
    .line 472
    .line 473
    return-void

    .line 474
    :pswitch_6
    iget-object v0, p0, Llxj;->a:Ljava/lang/Object;

    .line 475
    .line 476
    check-cast v0, Lnki;

    .line 477
    .line 478
    iget-object v1, v0, Lnki;->a:Landroid/content/Context;

    .line 479
    .line 480
    iget-object p0, p0, Llxj;->b:Ljava/lang/Object;

    .line 481
    .line 482
    const v2, 0x7f1404a7

    .line 483
    .line 484
    .line 485
    invoke-virtual {v1, v2}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 486
    .line 487
    .line 488
    move-result-object v1

    .line 489
    check-cast p0, Ljava/lang/String;

    .line 490
    .line 491
    invoke-virtual {p0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 492
    .line 493
    .line 494
    move-result p0

    .line 495
    if-eqz p0, :cond_14

    .line 496
    .line 497
    iget-object p0, v0, Lnki;->b:Ljava/lang/Object;

    .line 498
    .line 499
    check-cast p0, Lmyf;

    .line 500
    .line 501
    invoke-virtual {p0}, Lmyf;->u()Lmye;

    .line 502
    .line 503
    .line 504
    move-result-object p0

    .line 505
    const v0, -0x9c4d

    .line 506
    .line 507
    .line 508
    invoke-static {v0, v3}, Lojj;->e(ILjava/lang/Object;)Lojj;

    .line 509
    .line 510
    .line 511
    move-result-object v0

    .line 512
    invoke-interface {p0, v0}, Lmye;->l(Lojj;)V

    .line 513
    .line 514
    .line 515
    return-void

    .line 516
    :pswitch_7
    iget-object v0, p0, Llxj;->a:Ljava/lang/Object;

    .line 517
    .line 518
    check-cast v0, Lmwa;

    .line 519
    .line 520
    iget-boolean v0, v0, Lmwa;->a:Z

    .line 521
    .line 522
    if-eqz v0, :cond_a

    .line 523
    .line 524
    invoke-static {}, Lmug;->d()V

    .line 525
    .line 526
    .line 527
    goto :goto_4

    .line 528
    :cond_a
    new-instance v1, Lpjr;

    .line 529
    .line 530
    invoke-direct {v1}, Lpjq;-><init>()V

    .line 531
    .line 532
    .line 533
    const v0, 0x7f0b0088

    .line 534
    .line 535
    .line 536
    :try_start_0
    invoke-virtual {v1, v0}, Lpjq;->c(I)Landroid/view/View;

    .line 537
    .line 538
    .line 539
    move-result-object v0

    .line 540
    if-eqz v0, :cond_b

    .line 541
    .line 542
    const v3, 0x7f0b03c6

    .line 543
    .line 544
    .line 545
    invoke-virtual {v0, v3}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 546
    .line 547
    .line 548
    move-result-object v3

    .line 549
    :cond_b
    if-eqz v3, :cond_e

    .line 550
    .line 551
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 552
    .line 553
    const/16 v5, 0x24

    .line 554
    .line 555
    const v6, 0x7fffffff

    .line 556
    .line 557
    .line 558
    if-ge v0, v5, :cond_c

    .line 559
    .line 560
    const v0, 0x7f0b05e0

    .line 561
    .line 562
    .line 563
    invoke-virtual {v1, v0}, Lpjq;->c(I)Landroid/view/View;

    .line 564
    .line 565
    .line 566
    move-result-object v0

    .line 567
    if-eqz v0, :cond_c

    .line 568
    .line 569
    const/4 v5, 0x2

    .line 570
    new-array v6, v5, [I

    .line 571
    .line 572
    new-array v5, v5, [I

    .line 573
    .line 574
    invoke-virtual {v3}, Landroid/view/View;->getHeight()I

    .line 575
    .line 576
    .line 577
    move-result v7

    .line 578
    invoke-virtual {v3, v6}, Landroid/view/View;->getLocationOnScreen([I)V

    .line 579
    .line 580
    .line 581
    invoke-virtual {v0, v5}, Landroid/view/View;->getLocationOnScreen([I)V

    .line 582
    .line 583
    .line 584
    aget v5, v5, v4

    .line 585
    .line 586
    invoke-virtual {v0}, Landroid/view/View;->getHeight()I

    .line 587
    .line 588
    .line 589
    move-result v0

    .line 590
    add-int/2addr v5, v0

    .line 591
    aget v0, v6, v4

    .line 592
    .line 593
    div-int/lit8 v6, v7, 0x2

    .line 594
    .line 595
    add-int/2addr v0, v6

    .line 596
    sub-int/2addr v5, v0

    .line 597
    shl-int/2addr v5, v4

    .line 598
    if-le v5, v7, :cond_d

    .line 599
    .line 600
    move v2, v5

    .line 601
    goto :goto_3

    .line 602
    :cond_c
    move v2, v6

    .line 603
    :cond_d
    :goto_3
    if-lez v2, :cond_e

    .line 604
    .line 605
    const-string v0, "access_points_edit_button_hint_ripple"

    .line 606
    .line 607
    invoke-static {v0, v3, v2}, Loyg;->a(Ljava/lang/String;Landroid/view/View;I)Loyq;

    .line 608
    .line 609
    .line 610
    move-result-object v0

    .line 611
    invoke-virtual {v0}, Loyq;->a()Loyz;

    .line 612
    .line 613
    .line 614
    move-result-object v0

    .line 615
    invoke-static {v0}, Loyi;->a(Loyz;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 616
    .line 617
    .line 618
    :cond_e
    invoke-virtual {v1}, Lpjq;->close()V

    .line 619
    .line 620
    .line 621
    :goto_4
    iget-object p0, p0, Llxj;->b:Ljava/lang/Object;

    .line 622
    .line 623
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 624
    .line 625
    .line 626
    return-void

    .line 627
    :catchall_0
    move-exception v0

    .line 628
    move-object p0, v0

    .line 629
    :try_start_1
    invoke-virtual {v1}, Lpjq;->close()V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 630
    .line 631
    .line 632
    goto :goto_5

    .line 633
    :catchall_1
    move-exception v0

    .line 634
    invoke-virtual {p0, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 635
    .line 636
    .line 637
    :goto_5
    throw p0

    .line 638
    :pswitch_8
    const/16 v0, 0x80

    .line 639
    .line 640
    invoke-static {v0}, Landroid/view/accessibility/AccessibilityEvent;->obtain(I)Landroid/view/accessibility/AccessibilityEvent;

    .line 641
    .line 642
    .line 643
    move-result-object v0

    .line 644
    const-string v1, ""

    .line 645
    .line 646
    invoke-virtual {v0, v1}, Landroid/view/accessibility/AccessibilityEvent;->setClassName(Ljava/lang/CharSequence;)V

    .line 647
    .line 648
    .line 649
    iget-object v1, p0, Llxj;->a:Ljava/lang/Object;

    .line 650
    .line 651
    move-object v5, v1

    .line 652
    check-cast v5, Lmrb;

    .line 653
    .line 654
    iget-object v5, v5, Lmrb;->d:Landroid/content/Context;

    .line 655
    .line 656
    invoke-virtual {v5}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 657
    .line 658
    .line 659
    move-result-object v5

    .line 660
    invoke-virtual {v0, v5}, Landroid/view/accessibility/AccessibilityEvent;->setPackageName(Ljava/lang/CharSequence;)V

    .line 661
    .line 662
    .line 663
    invoke-virtual {v0, v4}, Landroid/view/accessibility/AccessibilityEvent;->setEnabled(Z)V

    .line 664
    .line 665
    .line 666
    iget-object p0, p0, Llxj;->b:Ljava/lang/Object;

    .line 667
    .line 668
    invoke-virtual {v0, p0}, Landroid/view/accessibility/AccessibilityEvent;->setContentDescription(Ljava/lang/CharSequence;)V

    .line 669
    .line 670
    .line 671
    invoke-virtual {v0}, Landroid/view/accessibility/AccessibilityEvent;->getText()Ljava/util/List;

    .line 672
    .line 673
    .line 674
    move-result-object v4

    .line 675
    invoke-interface {v4, p0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 676
    .line 677
    .line 678
    invoke-virtual {v0, v3}, Landroid/view/accessibility/AccessibilityEvent;->setSource(Landroid/view/View;)V

    .line 679
    .line 680
    .line 681
    :try_start_2
    check-cast v1, Lmrb;

    .line 682
    .line 683
    iget-object p0, v1, Lmrb;->c:Landroid/view/accessibility/AccessibilityManager;

    .line 684
    .line 685
    invoke-virtual {p0, v0}, Landroid/view/accessibility/AccessibilityManager;->sendAccessibilityEvent(Landroid/view/accessibility/AccessibilityEvent;)V
    :try_end_2
    .catch Ljava/lang/IllegalStateException; {:try_start_2 .. :try_end_2} :catch_0

    .line 686
    .line 687
    .line 688
    return-void

    .line 689
    :catch_0
    move-exception v0

    .line 690
    move-object p0, v0

    .line 691
    sget-object v0, Lmrb;->a:Lxhg;

    .line 692
    .line 693
    sget-object v1, Lood;->a:Lood;

    .line 694
    .line 695
    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 696
    .line 697
    .line 698
    move-result-object v0

    .line 699
    invoke-interface {v0, p0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 700
    .line 701
    .line 702
    move-result-object p0

    .line 703
    check-cast p0, Lxhd;

    .line 704
    .line 705
    const/16 v0, 0x30c

    .line 706
    .line 707
    const-string v1, "AccessibilityUtils.java"

    .line 708
    .line 709
    const-string v3, "com/google/android/libraries/inputmethod/accessibility/AccessibilityUtils"

    .line 710
    .line 711
    const-string v4, "announceImmediatelyInternal"

    .line 712
    .line 713
    invoke-interface {p0, v3, v4, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 714
    .line 715
    .line 716
    move-result-object p0

    .line 717
    check-cast p0, Lxhd;

    .line 718
    .line 719
    const-string v0, "accessibilityManager can\'t send event when accessibility is not enabled"

    .line 720
    .line 721
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 722
    .line 723
    .line 724
    invoke-static {}, Lqht;->b()Lqhw;

    .line 725
    .line 726
    .line 727
    move-result-object p0

    .line 728
    sget-object v0, Lmqw;->a:Lmqw;

    .line 729
    .line 730
    new-array v1, v2, [Ljava/lang/Object;

    .line 731
    .line 732
    invoke-interface {p0, v0, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 733
    .line 734
    .line 735
    return-void

    .line 736
    :pswitch_9
    sget-object v0, Lcom/google/android/libraries/assistant/soda/Soda;->a:Lxhg;

    .line 737
    .line 738
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 739
    .line 740
    .line 741
    move-result-object v0

    .line 742
    check-cast v0, Lxhd;

    .line 743
    .line 744
    const/16 v1, 0x514

    .line 745
    .line 746
    const-string v2, "Soda.java"

    .line 747
    .line 748
    const-string v3, "com/google/android/libraries/assistant/soda/Soda"

    .line 749
    .line 750
    const-string v4, "updateSharedResourcesTimeout"

    .line 751
    .line 752
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 753
    .line 754
    .line 755
    move-result-object v0

    .line 756
    check-cast v0, Lxhd;

    .line 757
    .line 758
    iget-object v1, p0, Llxj;->b:Ljava/lang/Object;

    .line 759
    .line 760
    check-cast v1, Laawq;

    .line 761
    .line 762
    const-string v2, "TTL (%d seconds) reached - destroy SodaSharedResources"

    .line 763
    .line 764
    iget-wide v3, v1, Laawq;->b:J

    .line 765
    .line 766
    invoke-interface {v0, v2, v3, v4}, Lxhd;->v(Ljava/lang/String;J)V

    .line 767
    .line 768
    .line 769
    iget-object p0, p0, Llxj;->a:Ljava/lang/Object;

    .line 770
    .line 771
    sget-object v0, Lablk;->e:Lablk;

    .line 772
    .line 773
    check-cast p0, Lcom/google/android/libraries/assistant/soda/Soda;

    .line 774
    .line 775
    invoke-virtual {p0, v0}, Lcom/google/android/libraries/assistant/soda/Soda;->g(Lablk;)V

    .line 776
    .line 777
    .line 778
    return-void

    .line 779
    :pswitch_a
    iget-object v2, p0, Llxj;->a:Ljava/lang/Object;

    .line 780
    .line 781
    move-object v3, v2

    .line 782
    check-cast v3, Lmou;

    .line 783
    .line 784
    iget-boolean v0, v3, Lmou;->c:Z

    .line 785
    .line 786
    iget-object p0, p0, Llxj;->b:Ljava/lang/Object;

    .line 787
    .line 788
    const-string v11, "ThreadSafeStreamObserverImpl.java"

    .line 789
    .line 790
    if-nez v0, :cond_f

    .line 791
    .line 792
    :try_start_3
    move-object v0, v2

    .line 793
    check-cast v0, Lmou;

    .line 794
    .line 795
    iget-object v0, v0, Lmou;->b:Lacsc;

    .line 796
    .line 797
    invoke-interface {v0, p0}, Lacsc;->c(Ljava/lang/Object;)V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_2

    .line 798
    .line 799
    .line 800
    return-void

    .line 801
    :catchall_2
    move-exception v0

    .line 802
    move-object p0, v0

    .line 803
    move-object v12, p0

    .line 804
    iput-boolean v4, v3, Lmou;->c:Z

    .line 805
    .line 806
    :try_start_4
    check-cast v2, Lmou;

    .line 807
    .line 808
    iget-object p0, v2, Lmou;->b:Lacsc;

    .line 809
    .line 810
    invoke-interface {p0, v12}, Lacsc;->b(Ljava/lang/Throwable;)V
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_3

    .line 811
    .line 812
    .line 813
    goto :goto_6

    .line 814
    :catchall_3
    move-exception v0

    .line 815
    move-object p0, v0

    .line 816
    invoke-virtual {v12, p0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 817
    .line 818
    .line 819
    :goto_6
    sget-object p0, Lmou;->a:Lxhg;

    .line 820
    .line 821
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 822
    .line 823
    .line 824
    move-result-object v5

    .line 825
    invoke-virtual {v12}, Ljava/lang/Throwable;->getMessage()Ljava/lang/String;

    .line 826
    .line 827
    .line 828
    move-result-object v7

    .line 829
    const-string v6, "%s"

    .line 830
    .line 831
    const/16 v10, 0x36

    .line 832
    .line 833
    const-string v8, "com/google/android/libraries/assistant/apa/utils/grpc/stream/ThreadSafeStreamObserverImpl"

    .line 834
    .line 835
    const-string v9, "onNext"

    .line 836
    .line 837
    invoke-static/range {v5 .. v12}, La;->cl(Lxhu;Ljava/lang/String;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 838
    .line 839
    .line 840
    return-void

    .line 841
    :cond_f
    sget-object p0, Lmou;->a:Lxhg;

    .line 842
    .line 843
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 844
    .line 845
    .line 846
    move-result-object p0

    .line 847
    check-cast p0, Lxhd;

    .line 848
    .line 849
    const-string v0, "onNext"

    .line 850
    .line 851
    const/16 v2, 0x39

    .line 852
    .line 853
    invoke-interface {p0, v1, v0, v2, v11}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 854
    .line 855
    .line 856
    move-result-object p0

    .line 857
    check-cast p0, Lxhd;

    .line 858
    .line 859
    const-string v0, "Received onNext after the stream has ended."

    .line 860
    .line 861
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 862
    .line 863
    .line 864
    return-void

    .line 865
    :pswitch_b
    iget-object v0, p0, Llxj;->a:Ljava/lang/Object;

    .line 866
    .line 867
    move-object v2, v0

    .line 868
    check-cast v2, Lmou;

    .line 869
    .line 870
    iget-boolean v3, v2, Lmou;->c:Z

    .line 871
    .line 872
    iget-object p0, p0, Llxj;->b:Ljava/lang/Object;

    .line 873
    .line 874
    const-string v11, "ThreadSafeStreamObserverImpl.java"

    .line 875
    .line 876
    if-nez v3, :cond_10

    .line 877
    .line 878
    iput-boolean v4, v2, Lmou;->c:Z

    .line 879
    .line 880
    :try_start_5
    check-cast v0, Lmou;

    .line 881
    .line 882
    iget-object v0, v0, Lmou;->b:Lacsc;

    .line 883
    .line 884
    check-cast p0, Ljava/lang/Throwable;

    .line 885
    .line 886
    invoke-interface {v0, p0}, Lacsc;->b(Ljava/lang/Throwable;)V
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_4

    .line 887
    .line 888
    .line 889
    return-void

    .line 890
    :catchall_4
    move-exception v0

    .line 891
    move-object p0, v0

    .line 892
    move-object v12, p0

    .line 893
    sget-object p0, Lmou;->a:Lxhg;

    .line 894
    .line 895
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 896
    .line 897
    .line 898
    move-result-object v5

    .line 899
    invoke-virtual {v12}, Ljava/lang/Throwable;->getMessage()Ljava/lang/String;

    .line 900
    .line 901
    .line 902
    move-result-object v7

    .line 903
    const-string v9, "onError"

    .line 904
    .line 905
    const/16 v10, 0x49

    .line 906
    .line 907
    const-string v6, "%s"

    .line 908
    .line 909
    const-string v8, "com/google/android/libraries/assistant/apa/utils/grpc/stream/ThreadSafeStreamObserverImpl"

    .line 910
    .line 911
    invoke-static/range {v5 .. v12}, La;->cl(Lxhu;Ljava/lang/String;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 912
    .line 913
    .line 914
    return-void

    .line 915
    :cond_10
    sget-object p0, Lmou;->a:Lxhg;

    .line 916
    .line 917
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 918
    .line 919
    .line 920
    move-result-object p0

    .line 921
    check-cast p0, Lxhd;

    .line 922
    .line 923
    const-string v0, "onError"

    .line 924
    .line 925
    const/16 v2, 0x4c

    .line 926
    .line 927
    invoke-interface {p0, v1, v0, v2, v11}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 928
    .line 929
    .line 930
    move-result-object p0

    .line 931
    check-cast p0, Lxhd;

    .line 932
    .line 933
    const-string v0, "Received onError after the stream has ended."

    .line 934
    .line 935
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 936
    .line 937
    .line 938
    return-void

    .line 939
    :pswitch_c
    :try_start_6
    iget-object v0, p0, Llxj;->a:Ljava/lang/Object;

    .line 940
    .line 941
    iget-object v1, p0, Llxj;->b:Ljava/lang/Object;

    .line 942
    .line 943
    invoke-interface {v1}, Ljava/util/concurrent/Callable;->call()Ljava/lang/Object;

    .line 944
    .line 945
    .line 946
    move-result-object v1

    .line 947
    check-cast v0, Lmgy;

    .line 948
    .line 949
    invoke-virtual {v0, v1}, Lmgy;->q(Ljava/lang/Object;)V
    :try_end_6
    .catch Ljava/lang/Exception; {:try_start_6 .. :try_end_6} :catch_1
    .catchall {:try_start_6 .. :try_end_6} :catchall_5

    .line 950
    .line 951
    .line 952
    return-void

    .line 953
    :catchall_5
    move-exception v0

    .line 954
    iget-object p0, p0, Llxj;->a:Ljava/lang/Object;

    .line 955
    .line 956
    new-instance v1, Ljava/lang/RuntimeException;

    .line 957
    .line 958
    invoke-direct {v1, v0}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/Throwable;)V

    .line 959
    .line 960
    .line 961
    check-cast p0, Lmgy;

    .line 962
    .line 963
    invoke-virtual {p0, v1}, Lmgy;->p(Ljava/lang/Exception;)V

    .line 964
    .line 965
    .line 966
    return-void

    .line 967
    :catch_1
    move-exception v0

    .line 968
    iget-object p0, p0, Llxj;->a:Ljava/lang/Object;

    .line 969
    .line 970
    check-cast p0, Lmgy;

    .line 971
    .line 972
    invoke-virtual {p0, v0}, Lmgy;->p(Ljava/lang/Exception;)V

    .line 973
    .line 974
    .line 975
    return-void

    .line 976
    :pswitch_d
    :try_start_7
    iget-object v0, p0, Llxj;->a:Ljava/lang/Object;

    .line 977
    .line 978
    check-cast v0, Lmgq;

    .line 979
    .line 980
    iget-object v0, v0, Lmgq;->a:Lmgs;

    .line 981
    .line 982
    iget-object v1, p0, Llxj;->b:Ljava/lang/Object;

    .line 983
    .line 984
    check-cast v1, Lmgt;

    .line 985
    .line 986
    invoke-virtual {v1}, Lmgt;->e()Ljava/lang/Object;

    .line 987
    .line 988
    .line 989
    move-result-object v1

    .line 990
    invoke-interface {v0, v1}, Lmgs;->a(Ljava/lang/Object;)Lmgt;

    .line 991
    .line 992
    .line 993
    move-result-object v0
    :try_end_7
    .catch Lmgr; {:try_start_7 .. :try_end_7} :catch_4
    .catch Ljava/util/concurrent/CancellationException; {:try_start_7 .. :try_end_7} :catch_3
    .catch Ljava/lang/Exception; {:try_start_7 .. :try_end_7} :catch_2

    .line 994
    iget-object p0, p0, Llxj;->a:Ljava/lang/Object;

    .line 995
    .line 996
    sget-object v1, Lmgw;->b:Ljava/util/concurrent/Executor;

    .line 997
    .line 998
    invoke-virtual {v0, v1, p0}, Lmgt;->k(Ljava/util/concurrent/Executor;Lmgp;)V

    .line 999
    .line 1000
    .line 1001
    invoke-virtual {v0, v1, p0}, Lmgt;->j(Ljava/util/concurrent/Executor;Lmgo;)V

    .line 1002
    .line 1003
    .line 1004
    invoke-virtual {v0, v1, p0}, Lmgt;->h(Ljava/util/concurrent/Executor;Lmgl;)V

    .line 1005
    .line 1006
    .line 1007
    return-void

    .line 1008
    :catch_2
    move-exception v0

    .line 1009
    iget-object p0, p0, Llxj;->a:Ljava/lang/Object;

    .line 1010
    .line 1011
    check-cast p0, Lmgq;

    .line 1012
    .line 1013
    invoke-virtual {p0, v0}, Lmgq;->d(Ljava/lang/Exception;)V

    .line 1014
    .line 1015
    .line 1016
    return-void

    .line 1017
    :catch_3
    iget-object p0, p0, Llxj;->a:Ljava/lang/Object;

    .line 1018
    .line 1019
    check-cast p0, Lmgq;

    .line 1020
    .line 1021
    invoke-virtual {p0}, Lmgq;->c()V

    .line 1022
    .line 1023
    .line 1024
    return-void

    .line 1025
    :catch_4
    move-exception v0

    .line 1026
    invoke-virtual {v0}, Lmgr;->getCause()Ljava/lang/Throwable;

    .line 1027
    .line 1028
    .line 1029
    move-result-object v1

    .line 1030
    instance-of v1, v1, Ljava/lang/Exception;

    .line 1031
    .line 1032
    iget-object p0, p0, Llxj;->a:Ljava/lang/Object;

    .line 1033
    .line 1034
    if-eqz v1, :cond_11

    .line 1035
    .line 1036
    invoke-virtual {v0}, Lmgr;->getCause()Ljava/lang/Throwable;

    .line 1037
    .line 1038
    .line 1039
    move-result-object v0

    .line 1040
    check-cast v0, Ljava/lang/Exception;

    .line 1041
    .line 1042
    check-cast p0, Lmgq;

    .line 1043
    .line 1044
    invoke-virtual {p0, v0}, Lmgq;->d(Ljava/lang/Exception;)V

    .line 1045
    .line 1046
    .line 1047
    return-void

    .line 1048
    :cond_11
    check-cast p0, Lmgq;

    .line 1049
    .line 1050
    invoke-virtual {p0, v0}, Lmgq;->d(Ljava/lang/Exception;)V

    .line 1051
    .line 1052
    .line 1053
    return-void

    .line 1054
    :pswitch_e
    iget-object v0, p0, Llxj;->b:Ljava/lang/Object;

    .line 1055
    .line 1056
    move-object v1, v0

    .line 1057
    check-cast v1, Lmgy;

    .line 1058
    .line 1059
    iget-boolean v1, v1, Lmgy;->c:Z

    .line 1060
    .line 1061
    if-eqz v1, :cond_12

    .line 1062
    .line 1063
    iget-object p0, p0, Llxj;->a:Ljava/lang/Object;

    .line 1064
    .line 1065
    check-cast p0, Lmgg;

    .line 1066
    .line 1067
    iget-object p0, p0, Lmgg;->b:Lmgy;

    .line 1068
    .line 1069
    invoke-virtual {p0}, Lmgy;->s()V

    .line 1070
    .line 1071
    .line 1072
    goto :goto_7

    .line 1073
    :cond_12
    :try_start_8
    iget-object v1, p0, Llxj;->a:Ljava/lang/Object;

    .line 1074
    .line 1075
    check-cast v1, Lmgg;

    .line 1076
    .line 1077
    iget-object v1, v1, Lmgg;->a:Lmgf;

    .line 1078
    .line 1079
    check-cast v0, Lmgt;

    .line 1080
    .line 1081
    invoke-interface {v1, v0}, Lmgf;->a(Lmgt;)Ljava/lang/Object;

    .line 1082
    .line 1083
    .line 1084
    move-result-object v0
    :try_end_8
    .catch Lmgr; {:try_start_8 .. :try_end_8} :catch_6
    .catch Ljava/lang/Exception; {:try_start_8 .. :try_end_8} :catch_5

    .line 1085
    iget-object p0, p0, Llxj;->a:Ljava/lang/Object;

    .line 1086
    .line 1087
    check-cast p0, Lmgg;

    .line 1088
    .line 1089
    iget-object p0, p0, Lmgg;->b:Lmgy;

    .line 1090
    .line 1091
    invoke-virtual {p0, v0}, Lmgy;->q(Ljava/lang/Object;)V

    .line 1092
    .line 1093
    .line 1094
    goto :goto_7

    .line 1095
    :catch_5
    move-exception v0

    .line 1096
    iget-object p0, p0, Llxj;->a:Ljava/lang/Object;

    .line 1097
    .line 1098
    check-cast p0, Lmgg;

    .line 1099
    .line 1100
    iget-object p0, p0, Lmgg;->b:Lmgy;

    .line 1101
    .line 1102
    invoke-virtual {p0, v0}, Lmgy;->p(Ljava/lang/Exception;)V

    .line 1103
    .line 1104
    .line 1105
    goto :goto_7

    .line 1106
    :catch_6
    move-exception v0

    .line 1107
    invoke-virtual {v0}, Lmgr;->getCause()Ljava/lang/Throwable;

    .line 1108
    .line 1109
    .line 1110
    move-result-object v1

    .line 1111
    instance-of v1, v1, Ljava/lang/Exception;

    .line 1112
    .line 1113
    iget-object p0, p0, Llxj;->a:Ljava/lang/Object;

    .line 1114
    .line 1115
    if-eqz v1, :cond_13

    .line 1116
    .line 1117
    invoke-virtual {v0}, Lmgr;->getCause()Ljava/lang/Throwable;

    .line 1118
    .line 1119
    .line 1120
    move-result-object v0

    .line 1121
    check-cast v0, Ljava/lang/Exception;

    .line 1122
    .line 1123
    check-cast p0, Lmgg;

    .line 1124
    .line 1125
    iget-object p0, p0, Lmgg;->b:Lmgy;

    .line 1126
    .line 1127
    invoke-virtual {p0, v0}, Lmgy;->p(Ljava/lang/Exception;)V

    .line 1128
    .line 1129
    .line 1130
    goto :goto_7

    .line 1131
    :cond_13
    check-cast p0, Lmgg;

    .line 1132
    .line 1133
    iget-object p0, p0, Lmgg;->b:Lmgy;

    .line 1134
    .line 1135
    invoke-virtual {p0, v0}, Lmgy;->p(Ljava/lang/Exception;)V

    .line 1136
    .line 1137
    .line 1138
    goto :goto_7

    .line 1139
    :pswitch_f
    iget-object v0, p0, Llxj;->a:Ljava/lang/Object;

    .line 1140
    .line 1141
    iget-object p0, p0, Llxj;->b:Ljava/lang/Object;

    .line 1142
    .line 1143
    invoke-static {p0, v0}, Lmbk;->b(Landroid/os/IBinder;Landroid/os/IBinder$DeathRecipient;)V

    .line 1144
    .line 1145
    .line 1146
    goto :goto_7

    .line 1147
    :pswitch_10
    iget-object v0, p0, Llxj;->a:Ljava/lang/Object;

    .line 1148
    .line 1149
    iget-object p0, p0, Llxj;->b:Ljava/lang/Object;

    .line 1150
    .line 1151
    check-cast p0, Lcom/google/android/gms/learning/internal/training/InAppJobService;

    .line 1152
    .line 1153
    check-cast v0, Landroid/app/job/JobParameters;

    .line 1154
    .line 1155
    invoke-static {p0, v0}, Lcom/google/android/gms/learning/internal/training/InAppJobService;->$r8$lambda$lnOyusCEWAMjLtfqi35AmRHQcnA(Lcom/google/android/gms/learning/internal/training/InAppJobService;Landroid/app/job/JobParameters;)V

    .line 1156
    .line 1157
    .line 1158
    goto :goto_7

    .line 1159
    :pswitch_11
    iget-object v0, p0, Llxj;->a:Ljava/lang/Object;

    .line 1160
    .line 1161
    iget-object p0, p0, Llxj;->b:Ljava/lang/Object;

    .line 1162
    .line 1163
    invoke-interface {p0, v0, v2}, Landroid/os/IBinder;->unlinkToDeath(Landroid/os/IBinder$DeathRecipient;I)Z

    .line 1164
    .line 1165
    .line 1166
    goto :goto_7

    .line 1167
    :pswitch_12
    iget-object v0, p0, Llxj;->a:Ljava/lang/Object;

    .line 1168
    .line 1169
    iget-object p0, p0, Llxj;->b:Ljava/lang/Object;

    .line 1170
    .line 1171
    check-cast p0, Llxo;

    .line 1172
    .line 1173
    check-cast v0, Llxn;

    .line 1174
    .line 1175
    invoke-virtual {p0, v0}, Llxo;->c(Llxn;)V

    .line 1176
    .line 1177
    .line 1178
    goto :goto_7

    .line 1179
    :pswitch_13
    iget-object v0, p0, Llxj;->b:Ljava/lang/Object;

    .line 1180
    .line 1181
    iget-object p0, p0, Llxj;->a:Ljava/lang/Object;

    .line 1182
    .line 1183
    check-cast p0, Llxo;

    .line 1184
    .line 1185
    iget-object p0, p0, Llxo;->c:Landroid/content/Context;

    .line 1186
    .line 1187
    invoke-static {v0, p0}, Llxo;->b(Lycb;Landroid/content/Context;)V

    .line 1188
    .line 1189
    .line 1190
    :cond_14
    :goto_7
    return-void

    .line 1191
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
