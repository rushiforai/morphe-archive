.class public final synthetic Lpfn;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:I

.field public final synthetic b:Ljava/lang/Object;

.field public final synthetic c:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Landroid/content/Context;ILjava/lang/String;I)V
    .locals 0

    .line 19
    iput p4, p0, Lpfn;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lpfn;->b:Ljava/lang/Object;

    iput p2, p0, Lpfn;->a:I

    iput-object p3, p0, Lpfn;->c:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Lcom/google/android/material/bottomsheet/BottomSheetBehavior;Landroid/view/View;II)V
    .locals 0

    .line 1
    iput p4, p0, Lpfn;->$cid:I

    .line 2
    .line 3
    iput-object p2, p0, Lpfn;->b:Ljava/lang/Object;

    .line 4
    .line 5
    iput p3, p0, Lpfn;->a:I

    .line 6
    .line 7
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    iput-object p1, p0, Lpfn;->c:Ljava/lang/Object;

    .line 11
    .line 12
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 13
    .line 14
    .line 15
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;ILjava/lang/Object;I)V
    .locals 0

    .line 16
    iput p4, p0, Lpfn;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lpfn;->c:Ljava/lang/Object;

    iput p2, p0, Lpfn;->a:I

    iput-object p3, p0, Lpfn;->b:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;II)V
    .locals 0

    .line 17
    iput p4, p0, Lpfn;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lpfn;->b:Ljava/lang/Object;

    iput-object p2, p0, Lpfn;->c:Ljava/lang/Object;

    iput p3, p0, Lpfn;->a:I

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;II[B)V
    .locals 0

    .line 18
    iput p4, p0, Lpfn;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lpfn;->c:Ljava/lang/Object;

    iput-object p2, p0, Lpfn;->b:Ljava/lang/Object;

    iput p3, p0, Lpfn;->a:I

    return-void
.end method


# virtual methods
.method public final run()V
    .locals 9

    .line 1
    iget v0, p0, Lpfn;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x3

    .line 4
    const/4 v2, 0x0

    .line 5
    const/4 v3, 0x1

    .line 6
    packed-switch v0, :pswitch_data_0

    .line 7
    .line 8
    .line 9
    iget-object v0, p0, Lpfn;->b:Ljava/lang/Object;

    .line 10
    .line 11
    iget v1, p0, Lpfn;->a:I

    .line 12
    .line 13
    iget-object p0, p0, Lpfn;->c:Ljava/lang/Object;

    .line 14
    .line 15
    goto/16 :goto_1

    .line 16
    .line 17
    :pswitch_0
    iget v0, p0, Lpfn;->a:I

    .line 18
    .line 19
    iget-object v1, p0, Lpfn;->b:Ljava/lang/Object;

    .line 20
    .line 21
    iget-object p0, p0, Lpfn;->c:Ljava/lang/Object;

    .line 22
    .line 23
    check-cast p0, Lcom/google/android/material/bottomsheet/BottomSheetBehavior;

    .line 24
    .line 25
    check-cast v1, Landroid/view/View;

    .line 26
    .line 27
    invoke-virtual {p0, v1, v0, v2}, Lcom/google/android/material/bottomsheet/BottomSheetBehavior;->aa(Landroid/view/View;IZ)V

    .line 28
    .line 29
    .line 30
    return-void

    .line 31
    :pswitch_1
    iget v0, p0, Lpfn;->a:I

    .line 32
    .line 33
    iget-object v2, p0, Lpfn;->c:Ljava/lang/Object;

    .line 34
    .line 35
    new-instance v3, Lni;

    .line 36
    .line 37
    invoke-interface {v2, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 38
    .line 39
    .line 40
    move-result-object v4

    .line 41
    check-cast v4, Labem;

    .line 42
    .line 43
    iget-object v4, v4, Labem;->e:Ljava/lang/String;

    .line 44
    .line 45
    invoke-interface {v2, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 46
    .line 47
    .line 48
    move-result-object v0

    .line 49
    check-cast v0, Labem;

    .line 50
    .line 51
    iget v0, v0, Labem;->d:I

    .line 52
    .line 53
    invoke-direct {v3, v1, v4, v0}, Lni;-><init>(ILjava/lang/String;I)V

    .line 54
    .line 55
    .line 56
    iget-object p0, p0, Lpfn;->b:Ljava/lang/Object;

    .line 57
    .line 58
    check-cast p0, Lvta;

    .line 59
    .line 60
    iget-object p0, p0, Lvta;->a:Lvsz;

    .line 61
    .line 62
    invoke-interface {p0, v3}, Lvsz;->a(Lni;)V

    .line 63
    .line 64
    .line 65
    sget-wide v0, Lvrk;->a:J

    .line 66
    .line 67
    return-void

    .line 68
    :pswitch_2
    iget-object v0, p0, Lpfn;->c:Ljava/lang/Object;

    .line 69
    .line 70
    check-cast v0, Lck;

    .line 71
    .line 72
    const v1, 0x7f0b0629

    .line 73
    .line 74
    .line 75
    invoke-virtual {v0, v1}, Lck;->findViewById(I)Landroid/view/View;

    .line 76
    .line 77
    .line 78
    move-result-object v0

    .line 79
    check-cast v0, Landroid/widget/TextView;

    .line 80
    .line 81
    invoke-virtual {v0}, Landroid/widget/TextView;->getLayout()Landroid/text/Layout;

    .line 82
    .line 83
    .line 84
    move-result-object v0

    .line 85
    if-eqz v0, :cond_6

    .line 86
    .line 87
    iget-object v1, p0, Lpfn;->b:Ljava/lang/Object;

    .line 88
    .line 89
    iget p0, p0, Lpfn;->a:I

    .line 90
    .line 91
    invoke-virtual {v0, p0}, Landroid/text/Layout;->getLineForOffset(I)I

    .line 92
    .line 93
    .line 94
    move-result p0

    .line 95
    invoke-virtual {v0, p0}, Landroid/text/Layout;->getLineTop(I)I

    .line 96
    .line 97
    .line 98
    move-result p0

    .line 99
    check-cast v1, Landroid/widget/ScrollView;

    .line 100
    .line 101
    invoke-virtual {v1, v2, p0}, Landroid/widget/ScrollView;->scrollTo(II)V

    .line 102
    .line 103
    .line 104
    return-void

    .line 105
    :pswitch_3
    iget-object v0, p0, Lpfn;->b:Ljava/lang/Object;

    .line 106
    .line 107
    move-object v1, v0

    .line 108
    check-cast v1, Ltli;

    .line 109
    .line 110
    iget-object v2, v1, Ltli;->j:Ljava/io/OutputStream;

    .line 111
    .line 112
    iget v4, p0, Lpfn;->a:I

    .line 113
    .line 114
    iget-object p0, p0, Lpfn;->c:Ljava/lang/Object;

    .line 115
    .line 116
    if-eqz v2, :cond_6

    .line 117
    .line 118
    :try_start_0
    check-cast p0, [B

    .line 119
    .line 120
    invoke-virtual {v2, p0}, Ljava/io/OutputStream;->write([B)V

    .line 121
    .line 122
    .line 123
    move-object p0, v0

    .line 124
    check-cast p0, Ltli;

    .line 125
    .line 126
    iget-wide v5, p0, Ltli;->n:J

    .line 127
    .line 128
    int-to-long v7, v4

    .line 129
    add-long/2addr v5, v7

    .line 130
    check-cast v0, Ltli;

    .line 131
    .line 132
    iput-wide v5, v0, Ltli;->n:J
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 133
    .line 134
    return-void

    .line 135
    :catch_0
    move-exception v0

    .line 136
    move-object p0, v0

    .line 137
    sget-object v0, Ltli;->a:Lxhg;

    .line 138
    .line 139
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 140
    .line 141
    .line 142
    move-result-object v0

    .line 143
    check-cast v0, Lxhd;

    .line 144
    .line 145
    invoke-interface {v0, p0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 146
    .line 147
    .line 148
    move-result-object p0

    .line 149
    const/16 v0, 0xf3

    .line 150
    .line 151
    const-string v2, "DictationDebugAudioDumper.kt"

    .line 152
    .line 153
    const-string v4, "com/google/android/libraries/inputmethod/voice/utils/DictationDebugAudioDumper"

    .line 154
    .line 155
    const-string v5, "onAudio$<anonymous>"

    .line 156
    .line 157
    invoke-interface {p0, v4, v5, v0, v2}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 158
    .line 159
    .line 160
    move-result-object p0

    .line 161
    check-cast p0, Lxhd;

    .line 162
    .line 163
    const-string v0, "Failed to write audio."

    .line 164
    .line 165
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 166
    .line 167
    .line 168
    invoke-virtual {v1, v3}, Ltli;->d(Z)V

    .line 169
    .line 170
    .line 171
    return-void

    .line 172
    :pswitch_4
    iget-object v0, p0, Lpfn;->b:Ljava/lang/Object;

    .line 173
    .line 174
    check-cast v0, Ltii;

    .line 175
    .line 176
    iget-boolean v4, v0, Ltii;->d:Z

    .line 177
    .line 178
    if-nez v4, :cond_6

    .line 179
    .line 180
    iget v4, p0, Lpfn;->a:I

    .line 181
    .line 182
    iget-object p0, p0, Lpfn;->c:Ljava/lang/Object;

    .line 183
    .line 184
    add-int/lit8 v4, v4, -0x1

    .line 185
    .line 186
    const/4 v5, 0x2

    .line 187
    const-string v6, "handleEndpointEvent"

    .line 188
    .line 189
    const-string v7, "com/google/android/libraries/inputmethod/voice/smartdictation/service/sbg/SbgAsrRunner"

    .line 190
    .line 191
    const-string v8, "SbgAsrRunner.java"

    .line 192
    .line 193
    if-eq v4, v5, :cond_0

    .line 194
    .line 195
    if-ne v4, v1, :cond_6

    .line 196
    .line 197
    sget-object v1, Ltil;->a:Lxhg;

    .line 198
    .line 199
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 200
    .line 201
    .line 202
    move-result-object v1

    .line 203
    check-cast v1, Lxhd;

    .line 204
    .line 205
    const/16 v4, 0x5d0

    .line 206
    .line 207
    invoke-interface {v1, v7, v6, v4, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 208
    .line 209
    .line 210
    move-result-object v1

    .line 211
    check-cast v1, Lxhd;

    .line 212
    .line 213
    const-string v4, "Received endpoint: END_OF_SPEECH, updating thinking state [SD]"

    .line 214
    .line 215
    invoke-interface {v1, v4}, Lxhd;->t(Ljava/lang/String;)V

    .line 216
    .line 217
    .line 218
    iget-object v0, v0, Ltii;->m:Lacjv;

    .line 219
    .line 220
    check-cast p0, Ltil;

    .line 221
    .line 222
    invoke-virtual {p0, v0, v3}, Ltil;->i(Lacjv;Z)V

    .line 223
    .line 224
    .line 225
    iput-boolean v2, p0, Ltil;->J:Z

    .line 226
    .line 227
    if-eqz v0, :cond_6

    .line 228
    .line 229
    invoke-virtual {v0}, Lacjv;->w()V

    .line 230
    .line 231
    .line 232
    return-void

    .line 233
    :cond_0
    sget-object v1, Ltil;->a:Lxhg;

    .line 234
    .line 235
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 236
    .line 237
    .line 238
    move-result-object v1

    .line 239
    check-cast v1, Lxhd;

    .line 240
    .line 241
    const/16 v3, 0x5bb

    .line 242
    .line 243
    invoke-interface {v1, v7, v6, v3, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 244
    .line 245
    .line 246
    move-result-object v1

    .line 247
    check-cast v1, Lxhd;

    .line 248
    .line 249
    const-string v3, "Received endpoint: START_OF_SPEECH, updating thinking state [SD]"

    .line 250
    .line 251
    invoke-interface {v1, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 252
    .line 253
    .line 254
    check-cast p0, Ltil;

    .line 255
    .line 256
    iget-object v1, p0, Ltil;->z:Ljava/util/concurrent/atomic/AtomicReference;

    .line 257
    .line 258
    invoke-virtual {v1}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 259
    .line 260
    .line 261
    move-result-object v3

    .line 262
    sget-object v4, Ltij;->c:Ltij;

    .line 263
    .line 264
    if-ne v3, v4, :cond_1

    .line 265
    .line 266
    sget-object v3, Ltij;->d:Ltij;

    .line 267
    .line 268
    invoke-virtual {v1, v3}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 269
    .line 270
    .line 271
    :cond_1
    iget-object v0, v0, Ltii;->m:Lacjv;

    .line 272
    .line 273
    iget-object v1, p0, Ltil;->N:Lvon;

    .line 274
    .line 275
    invoke-virtual {v1}, Lvon;->g()Z

    .line 276
    .line 277
    .line 278
    move-result v1

    .line 279
    if-eqz v1, :cond_2

    .line 280
    .line 281
    iget-boolean v1, p0, Ltil;->s:Z

    .line 282
    .line 283
    if-eqz v1, :cond_2

    .line 284
    .line 285
    iget-object v1, p0, Ltil;->L:Labkn;

    .line 286
    .line 287
    sget-object v3, Labkn;->d:Labkn;

    .line 288
    .line 289
    if-ne v1, v3, :cond_2

    .line 290
    .line 291
    if-eqz v0, :cond_2

    .line 292
    .line 293
    const-string p0, ""

    .line 294
    .line 295
    invoke-static {p0}, Lj$/util/Optional;->of(Ljava/lang/Object;)Lj$/util/Optional;

    .line 296
    .line 297
    .line 298
    move-result-object p0

    .line 299
    invoke-virtual {v0, v2, p0}, Lacjv;->z(ZLj$/util/Optional;)V

    .line 300
    .line 301
    .line 302
    goto :goto_0

    .line 303
    :cond_2
    invoke-virtual {p0, v0, v2}, Ltil;->i(Lacjv;Z)V

    .line 304
    .line 305
    .line 306
    :goto_0
    if-eqz v0, :cond_6

    .line 307
    .line 308
    invoke-virtual {v0}, Lacjv;->x()V

    .line 309
    .line 310
    .line 311
    return-void

    .line 312
    :pswitch_5
    iget-object v0, p0, Lpfn;->b:Ljava/lang/Object;

    .line 313
    .line 314
    check-cast v0, Ltai;

    .line 315
    .line 316
    invoke-virtual {v0}, Ltai;->F()V

    .line 317
    .line 318
    .line 319
    invoke-virtual {v0}, Ltai;->J()Z

    .line 320
    .line 321
    .line 322
    move-result v4

    .line 323
    iget-object v5, p0, Lpfn;->c:Ljava/lang/Object;

    .line 324
    .line 325
    if-eqz v4, :cond_3

    .line 326
    .line 327
    iget p0, p0, Lpfn;->a:I

    .line 328
    .line 329
    iget-object v4, v0, Ltai;->j:Labso;

    .line 330
    .line 331
    invoke-interface {v4}, Labso;->get()Ljava/lang/Object;

    .line 332
    .line 333
    .line 334
    move-result-object v4

    .line 335
    check-cast v4, Lszv;

    .line 336
    .line 337
    new-instance v6, Lezn;

    .line 338
    .line 339
    const/4 v7, 0x7

    .line 340
    invoke-direct {v6, v4, p0, v7}, Lezn;-><init>(Ljava/lang/Object;II)V

    .line 341
    .line 342
    .line 343
    invoke-static {v5, v6}, Lj$/lang/Iterable$-EL;->forEach(Ljava/lang/Iterable;Ljava/util/function/Consumer;)V

    .line 344
    .line 345
    .line 346
    :cond_3
    iget-object p0, v0, Ltai;->i:Ltas;

    .line 347
    .line 348
    invoke-virtual {p0}, Ltas;->c()Ltan;

    .line 349
    .line 350
    .line 351
    move-result-object v4

    .line 352
    iget-boolean v4, v4, Ltan;->c:Z

    .line 353
    .line 354
    if-eqz v4, :cond_4

    .line 355
    .line 356
    invoke-static {v5}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 357
    .line 358
    .line 359
    move-result-object v4

    .line 360
    new-instance v5, Lsqm;

    .line 361
    .line 362
    const/16 v6, 0x12

    .line 363
    .line 364
    invoke-direct {v5, v6}, Lsqm;-><init>(I)V

    .line 365
    .line 366
    .line 367
    invoke-interface {v4, v5}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 368
    .line 369
    .line 370
    move-result-object v4

    .line 371
    new-instance v5, Lncd;

    .line 372
    .line 373
    invoke-direct {v5, v6}, Lncd;-><init>(I)V

    .line 374
    .line 375
    .line 376
    invoke-interface {v4, v5}, Lj$/util/stream/Stream;->allMatch(Ljava/util/function/Predicate;)Z

    .line 377
    .line 378
    .line 379
    move-result v4

    .line 380
    if-eqz v4, :cond_4

    .line 381
    .line 382
    move v2, v3

    .line 383
    :cond_4
    xor-int/lit8 v4, v2, 0x1

    .line 384
    .line 385
    new-instance v5, Ltaj;

    .line 386
    .line 387
    invoke-direct {v5, v4, v1}, Ltaj;-><init>(ZI)V

    .line 388
    .line 389
    .line 390
    invoke-virtual {p0, v5}, Ltas;->j(Lacxs;)V

    .line 391
    .line 392
    .line 393
    if-nez v2, :cond_6

    .line 394
    .line 395
    invoke-virtual {v0, v3}, Ltai;->E(Z)V

    .line 396
    .line 397
    .line 398
    return-void

    .line 399
    :pswitch_6
    iget-object v0, p0, Lpfn;->b:Ljava/lang/Object;

    .line 400
    .line 401
    check-cast v0, Ltai;

    .line 402
    .line 403
    invoke-virtual {v0}, Ltai;->F()V

    .line 404
    .line 405
    .line 406
    invoke-virtual {v0}, Ltai;->J()Z

    .line 407
    .line 408
    .line 409
    move-result v2

    .line 410
    if-eqz v2, :cond_5

    .line 411
    .line 412
    iget v2, p0, Lpfn;->a:I

    .line 413
    .line 414
    iget-object p0, p0, Lpfn;->c:Ljava/lang/Object;

    .line 415
    .line 416
    iget-object v3, v0, Ltai;->j:Labso;

    .line 417
    .line 418
    invoke-interface {v3}, Labso;->get()Ljava/lang/Object;

    .line 419
    .line 420
    .line 421
    move-result-object v3

    .line 422
    check-cast v3, Lszv;

    .line 423
    .line 424
    new-instance v4, Lezn;

    .line 425
    .line 426
    const/4 v5, 0x6

    .line 427
    invoke-direct {v4, v3, v2, v5}, Lezn;-><init>(Ljava/lang/Object;II)V

    .line 428
    .line 429
    .line 430
    invoke-static {p0, v4}, Lj$/lang/Iterable$-EL;->forEach(Ljava/lang/Iterable;Ljava/util/function/Consumer;)V

    .line 431
    .line 432
    .line 433
    :cond_5
    iget-object p0, v0, Ltai;->i:Ltas;

    .line 434
    .line 435
    new-instance v2, Lsnq;

    .line 436
    .line 437
    invoke-direct {v2, v1}, Lsnq;-><init>(I)V

    .line 438
    .line 439
    .line 440
    invoke-virtual {p0, v2}, Ltas;->j(Lacxs;)V

    .line 441
    .line 442
    .line 443
    invoke-virtual {v0}, Ltai;->H()V

    .line 444
    .line 445
    .line 446
    goto :goto_2

    .line 447
    :pswitch_7
    iget-object v0, p0, Lpfn;->c:Ljava/lang/Object;

    .line 448
    .line 449
    iget-object v1, p0, Lpfn;->b:Ljava/lang/Object;

    .line 450
    .line 451
    check-cast v1, Landroid/content/Context;

    .line 452
    .line 453
    invoke-static {v1, v0}, Lslt;->c(Landroid/content/Context;Ljava/lang/CharSequence;)Ljava/lang/CharSequence;

    .line 454
    .line 455
    .line 456
    move-result-object v0

    .line 457
    iget p0, p0, Lpfn;->a:I

    .line 458
    .line 459
    invoke-static {v1, p0, v0, v3}, Lnrp;->ak(Landroid/content/Context;ILjava/lang/CharSequence;Z)V

    .line 460
    .line 461
    .line 462
    goto :goto_2

    .line 463
    :pswitch_8
    iget v0, p0, Lpfn;->a:I

    .line 464
    .line 465
    iget-object v1, p0, Lpfn;->c:Ljava/lang/Object;

    .line 466
    .line 467
    iget-object p0, p0, Lpfn;->b:Ljava/lang/Object;

    .line 468
    .line 469
    check-cast p0, Lrql;

    .line 470
    .line 471
    invoke-virtual {p0, v1, v0}, Lrql;->S(Ljava/lang/CharSequence;I)V

    .line 472
    .line 473
    .line 474
    goto :goto_2

    .line 475
    :pswitch_9
    iget v0, p0, Lpfn;->a:I

    .line 476
    .line 477
    iget-object v1, p0, Lpfn;->b:Ljava/lang/Object;

    .line 478
    .line 479
    iget-object p0, p0, Lpfn;->c:Ljava/lang/Object;

    .line 480
    .line 481
    check-cast p0, Lpmw;

    .line 482
    .line 483
    check-cast v1, Landroid/content/Intent;

    .line 484
    .line 485
    invoke-virtual {p0, v1, v0}, Lpmw;->Y(Landroid/content/Intent;I)V

    .line 486
    .line 487
    .line 488
    goto :goto_2

    .line 489
    :pswitch_a
    iget v0, p0, Lpfn;->a:I

    .line 490
    .line 491
    iget-object v1, p0, Lpfn;->b:Ljava/lang/Object;

    .line 492
    .line 493
    sget-object v2, Lpfp;->a:Lxhg;

    .line 494
    .line 495
    iget-object p0, p0, Lpfn;->c:Ljava/lang/Object;

    .line 496
    .line 497
    const/4 v2, 0x0

    .line 498
    invoke-static {v1, p0, v3, v2}, Lpfu;->h(Landroid/view/inputmethod/InputConnection;Ljava/lang/CharSequence;ILjava/lang/Object;)V

    .line 499
    .line 500
    .line 501
    invoke-static {v1, v0, v0}, Lpfu;->i(Landroid/view/inputmethod/InputConnection;II)V

    .line 502
    .line 503
    .line 504
    goto :goto_2

    .line 505
    :pswitch_b
    sget-object v0, Lpfp;->a:Lxhg;

    .line 506
    .line 507
    iget v0, p0, Lpfn;->a:I

    .line 508
    .line 509
    iget-object v1, p0, Lpfn;->c:Ljava/lang/Object;

    .line 510
    .line 511
    iget-object p0, p0, Lpfn;->b:Ljava/lang/Object;

    .line 512
    .line 513
    invoke-static {p0, v1, v0}, Lpfu;->f(Landroid/view/inputmethod/InputConnection;Ljava/lang/CharSequence;I)V

    .line 514
    .line 515
    .line 516
    goto :goto_2

    .line 517
    :goto_1
    :try_start_1
    check-cast p0, Lacfb;

    .line 518
    .line 519
    check-cast v0, Landroid/os/Parcel;

    .line 520
    .line 521
    invoke-virtual {p0, v1, v0}, Lacfb;->b(ILandroid/os/Parcel;)Z

    .line 522
    .line 523
    .line 524
    move-result p0

    .line 525
    if-nez p0, :cond_6

    .line 526
    .line 527
    sget-object p0, Lacez;->a:Ljava/util/logging/Logger;

    .line 528
    .line 529
    sget-object v0, Ljava/util/logging/Level;->FINEST:Ljava/util/logging/Level;

    .line 530
    .line 531
    const-string v1, "io.grpc.binder.internal.OneWayBinderProxy$InProcessImpl"

    .line 532
    .line 533
    const-string v2, "transact"

    .line 534
    .line 535
    const-string v3, "A oneway transaction was not understood - ignoring"

    .line 536
    .line 537
    invoke-virtual {p0, v0, v1, v2, v3}, Ljava/util/logging/Logger;->logp(Ljava/util/logging/Level;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_1

    .line 538
    .line 539
    .line 540
    goto :goto_2

    .line 541
    :catch_1
    move-exception v0

    .line 542
    move-object p0, v0

    .line 543
    move-object v5, p0

    .line 544
    sget-object v0, Lacez;->a:Ljava/util/logging/Logger;

    .line 545
    .line 546
    sget-object v1, Ljava/util/logging/Level;->FINEST:Ljava/util/logging/Level;

    .line 547
    .line 548
    const-string v3, "transact"

    .line 549
    .line 550
    const-string v4, "A oneway transaction threw - ignoring"

    .line 551
    .line 552
    const-string v2, "io.grpc.binder.internal.OneWayBinderProxy$InProcessImpl"

    .line 553
    .line 554
    invoke-virtual/range {v0 .. v5}, Ljava/util/logging/Logger;->logp(Ljava/util/logging/Level;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 555
    .line 556
    .line 557
    :cond_6
    :goto_2
    return-void

    .line 558
    nop

    .line 559
    :pswitch_data_0
    .packed-switch 0x0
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
