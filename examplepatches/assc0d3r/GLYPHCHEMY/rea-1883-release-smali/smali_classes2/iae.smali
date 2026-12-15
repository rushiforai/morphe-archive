.class public final synthetic Liae;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/function/Function;


# instance fields
.field public final synthetic a:Liaq;


# direct methods
.method public synthetic constructor <init>(Liaq;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Liae;->a:Liaq;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final synthetic andThen(Ljava/util/function/Function;)Ljava/util/function/Function;
    .locals 0

    .line 1
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$andThen(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final apply(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 12

    .line 1
    check-cast p1, Lwyx;

    .line 2
    .line 3
    new-instance v0, Lwys;

    .line 4
    .line 5
    const/4 v1, 0x4

    .line 6
    invoke-direct {v0, v1}, Lwym;-><init>(I)V

    .line 7
    .line 8
    .line 9
    sget-object v2, Lovw;->a:Lovw;

    .line 10
    .line 11
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 12
    .line 13
    .line 14
    move-result v3

    .line 15
    const/4 v4, 0x0

    .line 16
    move-object v6, v2

    .line 17
    move v5, v4

    .line 18
    :goto_0
    if-ge v5, v3, :cond_1

    .line 19
    .line 20
    invoke-interface {p1, v5}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    move-result-object v7

    .line 24
    check-cast v7, Lovc;

    .line 25
    .line 26
    iget-object v8, v7, Lovc;->a:Lwyx;

    .line 27
    .line 28
    invoke-virtual {v0, v8}, Lwys;->j(Ljava/lang/Iterable;)V

    .line 29
    .line 30
    .line 31
    iget-object v7, v7, Lovc;->b:Lovw;

    .line 32
    .line 33
    if-eq v7, v2, :cond_0

    .line 34
    .line 35
    move-object v6, v7

    .line 36
    :cond_0
    add-int/lit8 v5, v5, 0x1

    .line 37
    .line 38
    goto :goto_0

    .line 39
    :cond_1
    invoke-virtual {v0}, Lwys;->g()Lwyx;

    .line 40
    .line 41
    .line 42
    move-result-object v0

    .line 43
    sget-object v3, Loum;->N:Lomh;

    .line 44
    .line 45
    invoke-interface {v3}, Lomh;->g()Ljava/lang/Object;

    .line 46
    .line 47
    .line 48
    move-result-object v3

    .line 49
    check-cast v3, Ljava/lang/Boolean;

    .line 50
    .line 51
    invoke-virtual {v3}, Ljava/lang/Boolean;->booleanValue()Z

    .line 52
    .line 53
    .line 54
    move-result v3

    .line 55
    if-eqz v3, :cond_f

    .line 56
    .line 57
    iget-object p0, p0, Liae;->a:Liaq;

    .line 58
    .line 59
    iget-object v3, p0, Liaq;->D:Lian;

    .line 60
    .line 61
    sget-object v5, Lian;->a:Lian;

    .line 62
    .line 63
    if-eq v3, v5, :cond_2

    .line 64
    .line 65
    sget-object v7, Lian;->c:Lian;

    .line 66
    .line 67
    if-ne v3, v7, :cond_f

    .line 68
    .line 69
    :cond_2
    iget-object v3, p0, Liaq;->x:Lreh;

    .line 70
    .line 71
    if-eqz v3, :cond_f

    .line 72
    .line 73
    invoke-virtual {v0}, Lwyx;->isEmpty()Z

    .line 74
    .line 75
    .line 76
    move-result v3

    .line 77
    if-eqz v3, :cond_3

    .line 78
    .line 79
    iget-object v3, p0, Liaq;->D:Lian;

    .line 80
    .line 81
    sget-object v7, Lian;->c:Lian;

    .line 82
    .line 83
    if-eq v3, v7, :cond_3

    .line 84
    .line 85
    sget-object p0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 86
    .line 87
    return-object p0

    .line 88
    :cond_3
    iget-object v3, p0, Liaq;->x:Lreh;

    .line 89
    .line 90
    iget-object v7, p0, Liaq;->Q:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 91
    .line 92
    invoke-virtual {v7}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 93
    .line 94
    .line 95
    move-result v7

    .line 96
    if-eqz v7, :cond_5

    .line 97
    .line 98
    iget-object v7, p0, Liaq;->D:Lian;

    .line 99
    .line 100
    sget-object v8, Lian;->c:Lian;

    .line 101
    .line 102
    const-string v9, "getZeroStateConsumer"

    .line 103
    .line 104
    const-string v10, "com/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptPanelController"

    .line 105
    .line 106
    const-string v11, "JarvisPromptPanelController.java"

    .line 107
    .line 108
    if-eq v7, v8, :cond_4

    .line 109
    .line 110
    sget-object p0, Liaq;->a:Lxhg;

    .line 111
    .line 112
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 113
    .line 114
    .line 115
    move-result-object p0

    .line 116
    check-cast p0, Lxhd;

    .line 117
    .line 118
    const/16 p1, 0x36e

    .line 119
    .line 120
    invoke-interface {p0, v10, v9, p1, v11}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 121
    .line 122
    .line 123
    move-result-object p0

    .line 124
    check-cast p0, Lxhd;

    .line 125
    .line 126
    const-string p1, "Shouldn\'t call consumer, the future should be cancelled"

    .line 127
    .line 128
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 129
    .line 130
    .line 131
    sget-object p0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 132
    .line 133
    return-object p0

    .line 134
    :cond_4
    sget-object v7, Liaq;->a:Lxhg;

    .line 135
    .line 136
    invoke-virtual {v7}, Lxgw;->d()Lxhu;

    .line 137
    .line 138
    .line 139
    move-result-object v7

    .line 140
    check-cast v7, Lxhd;

    .line 141
    .line 142
    const/16 v8, 0x373

    .line 143
    .line 144
    invoke-interface {v7, v10, v9, v8, v11}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 145
    .line 146
    .line 147
    move-result-object v7

    .line 148
    check-cast v7, Lxhd;

    .line 149
    .line 150
    const-string v8, "The current status is in loading status, it shouldn\'t happen when zero state suggestion is forbidden"

    .line 151
    .line 152
    invoke-interface {v7, v8}, Lxhd;->t(Ljava/lang/String;)V

    .line 153
    .line 154
    .line 155
    :cond_5
    invoke-virtual {v0}, Lwyx;->isEmpty()Z

    .line 156
    .line 157
    .line 158
    move-result v7

    .line 159
    const/4 v8, 0x3

    .line 160
    const/4 v9, 0x0

    .line 161
    if-eqz v7, :cond_9

    .line 162
    .line 163
    invoke-virtual {p1}, Lwyx;->isEmpty()Z

    .line 164
    .line 165
    .line 166
    move-result v7

    .line 167
    if-nez v7, :cond_6

    .line 168
    .line 169
    invoke-static {p1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 170
    .line 171
    .line 172
    move-result-object p1

    .line 173
    new-instance v7, Lgts;

    .line 174
    .line 175
    const/16 v10, 0xc

    .line 176
    .line 177
    invoke-direct {v7, v10}, Lgts;-><init>(I)V

    .line 178
    .line 179
    .line 180
    invoke-interface {p1, v7}, Lj$/util/stream/Stream;->allMatch(Ljava/util/function/Predicate;)Z

    .line 181
    .line 182
    .line 183
    move-result p1

    .line 184
    if-eqz p1, :cond_6

    .line 185
    .line 186
    invoke-virtual {v3}, Lreh;->J()V

    .line 187
    .line 188
    .line 189
    invoke-virtual {p0, v5, v4, v9}, Liaq;->D(Lian;ZLxtv;)V

    .line 190
    .line 191
    .line 192
    iget-object p0, p0, Liaq;->ad:Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptKeyboard;

    .line 193
    .line 194
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptKeyboard;->o()V

    .line 195
    .line 196
    .line 197
    sget-object p0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 198
    .line 199
    return-object p0

    .line 200
    :cond_6
    if-ne v6, v2, :cond_7

    .line 201
    .line 202
    sget-object p1, Love;->c:Love;

    .line 203
    .line 204
    goto :goto_1

    .line 205
    :cond_7
    iget-boolean p1, p0, Liaq;->Y:Z

    .line 206
    .line 207
    if-nez p1, :cond_8

    .line 208
    .line 209
    sget-object p1, Love;->b:Love;

    .line 210
    .line 211
    goto :goto_1

    .line 212
    :cond_8
    sget-object p1, Love;->a:Love;

    .line 213
    .line 214
    :goto_1
    new-instance v2, Lovf;

    .line 215
    .line 216
    invoke-direct {v2, p1}, Lovf;-><init>(Love;)V

    .line 217
    .line 218
    .line 219
    invoke-static {v2}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 220
    .line 221
    .line 222
    move-result-object p1

    .line 223
    const-class v2, Lovf;

    .line 224
    .line 225
    invoke-virtual {v3, v2, p1}, Lreh;->T(Ljava/lang/Class;Ljava/util/Collection;)V

    .line 226
    .line 227
    .line 228
    goto :goto_4

    .line 229
    :cond_9
    invoke-static {}, Liaq;->O()Z

    .line 230
    .line 231
    .line 232
    move-result p1

    .line 233
    if-eqz p1, :cond_c

    .line 234
    .line 235
    move-object p1, v0

    .line 236
    check-cast p1, Lxed;

    .line 237
    .line 238
    iget p1, p1, Lxed;->d:I

    .line 239
    .line 240
    invoke-virtual {v3}, Lreh;->A()Lwyx;

    .line 241
    .line 242
    .line 243
    move-result-object v2

    .line 244
    move v5, v4

    .line 245
    :goto_2
    invoke-virtual {v2}, Lwyx;->size()I

    .line 246
    .line 247
    .line 248
    move-result v6

    .line 249
    if-ge v5, v6, :cond_a

    .line 250
    .line 251
    if-ge v5, p1, :cond_a

    .line 252
    .line 253
    invoke-virtual {v2, v5}, Lwyx;->get(I)Ljava/lang/Object;

    .line 254
    .line 255
    .line 256
    move-result-object v6

    .line 257
    instance-of v6, v6, Libn;

    .line 258
    .line 259
    if-eqz v6, :cond_a

    .line 260
    .line 261
    invoke-virtual {v0, v5}, Lwyx;->get(I)Ljava/lang/Object;

    .line 262
    .line 263
    .line 264
    move-result-object v6

    .line 265
    invoke-virtual {v3, v5, v6}, Lreh;->M(ILjava/lang/Object;)V

    .line 266
    .line 267
    .line 268
    add-int/lit8 v5, v5, 0x1

    .line 269
    .line 270
    goto :goto_2

    .line 271
    :cond_a
    invoke-virtual {v2}, Lwyx;->size()I

    .line 272
    .line 273
    .line 274
    move-result v2

    .line 275
    add-int/lit8 v2, v2, -0x1

    .line 276
    .line 277
    :goto_3
    if-lt v2, v5, :cond_b

    .line 278
    .line 279
    invoke-virtual {v3, v2}, Lreh;->O(I)V

    .line 280
    .line 281
    .line 282
    add-int/lit8 v2, v2, -0x1

    .line 283
    .line 284
    goto :goto_3

    .line 285
    :cond_b
    if-ge v5, p1, :cond_d

    .line 286
    .line 287
    invoke-virtual {v0, v5, p1}, Lwyx;->c(II)Lwyx;

    .line 288
    .line 289
    .line 290
    move-result-object p1

    .line 291
    invoke-static {p1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 292
    .line 293
    .line 294
    move-result-object p1

    .line 295
    new-instance v2, Liab;

    .line 296
    .line 297
    invoke-direct {v2, v8}, Liab;-><init>(I)V

    .line 298
    .line 299
    .line 300
    invoke-interface {p1, v2}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 301
    .line 302
    .line 303
    move-result-object p1

    .line 304
    sget-object v2, Lwwd;->a:Lj$/util/stream/Collector;

    .line 305
    .line 306
    invoke-interface {p1, v2}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 307
    .line 308
    .line 309
    move-result-object p1

    .line 310
    check-cast p1, Ljava/util/Collection;

    .line 311
    .line 312
    const-class v2, Libp;

    .line 313
    .line 314
    invoke-virtual {v3, v2, p1}, Lreh;->H(Ljava/lang/Class;Ljava/util/Collection;)V

    .line 315
    .line 316
    .line 317
    goto :goto_4

    .line 318
    :cond_c
    const-class p1, Lovd;

    .line 319
    .line 320
    invoke-virtual {v3, p1, v0}, Lreh;->T(Ljava/lang/Class;Ljava/util/Collection;)V

    .line 321
    .line 322
    .line 323
    :cond_d
    :goto_4
    sget-object p1, Lian;->d:Lian;

    .line 324
    .line 325
    invoke-virtual {p0, p1, v4, v9}, Liaq;->D(Lian;ZLxtv;)V

    .line 326
    .line 327
    .line 328
    iput-object v0, p0, Liaq;->G:Lwyx;

    .line 329
    .line 330
    invoke-virtual {v0}, Lwyx;->isEmpty()Z

    .line 331
    .line 332
    .line 333
    move-result p1

    .line 334
    if-eqz p1, :cond_e

    .line 335
    .line 336
    move p1, v4

    .line 337
    goto :goto_5

    .line 338
    :cond_e
    invoke-virtual {v0, v4}, Lwyx;->get(I)Ljava/lang/Object;

    .line 339
    .line 340
    .line 341
    move-result-object p1

    .line 342
    check-cast p1, Lovd;

    .line 343
    .line 344
    iget-boolean p1, p1, Lovd;->d:Z

    .line 345
    .line 346
    :goto_5
    iget-object v2, p0, Liaq;->f:Lqhw;

    .line 347
    .line 348
    sget-object v3, Louz;->j:Louz;

    .line 349
    .line 350
    invoke-virtual {p0}, Liaq;->b()Lrmc;

    .line 351
    .line 352
    .line 353
    move-result-object v5

    .line 354
    const/4 v6, 0x7

    .line 355
    new-array v6, v6, [Ljava/lang/Object;

    .line 356
    .line 357
    const/4 v7, 0x1

    .line 358
    aput-object v5, v6, v7

    .line 359
    .line 360
    invoke-virtual {p0}, Liaq;->L()Z

    .line 361
    .line 362
    .line 363
    move-result v5

    .line 364
    invoke-static {v5}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 365
    .line 366
    .line 367
    move-result-object v5

    .line 368
    const/4 v9, 0x2

    .line 369
    aput-object v5, v6, v9

    .line 370
    .line 371
    invoke-virtual {p0}, Liaq;->K()Z

    .line 372
    .line 373
    .line 374
    move-result v5

    .line 375
    invoke-static {v5}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 376
    .line 377
    .line 378
    move-result-object v5

    .line 379
    aput-object v5, v6, v8

    .line 380
    .line 381
    invoke-virtual {p0}, Liaq;->e()Ljava/lang/String;

    .line 382
    .line 383
    .line 384
    move-result-object v5

    .line 385
    aput-object v5, v6, v1

    .line 386
    .line 387
    invoke-virtual {p0, p1, v7}, Liaq;->h(ZZ)Ljava/lang/String;

    .line 388
    .line 389
    .line 390
    move-result-object p1

    .line 391
    const/4 v1, 0x5

    .line 392
    aput-object p1, v6, v1

    .line 393
    .line 394
    iget-object p0, p0, Liaq;->ac:Lhzh;

    .line 395
    .line 396
    invoke-virtual {p0}, Lhzh;->e()Lxup;

    .line 397
    .line 398
    .line 399
    move-result-object p0

    .line 400
    aput-object v0, v6, v4

    .line 401
    .line 402
    const/4 p1, 0x6

    .line 403
    aput-object p0, v6, p1

    .line 404
    .line 405
    invoke-interface {v2, v3, v6}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 406
    .line 407
    .line 408
    sget-object p0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 409
    .line 410
    goto :goto_6

    .line 411
    :cond_f
    sget-object p0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 412
    .line 413
    :goto_6
    return-object p0
.end method

.method public final synthetic compose(Ljava/util/function/Function;)Ljava/util/function/Function;
    .locals 0

    .line 1
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$compose(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method
