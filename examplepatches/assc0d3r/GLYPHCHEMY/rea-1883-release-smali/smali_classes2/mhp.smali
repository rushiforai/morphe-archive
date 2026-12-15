.class public final synthetic Lmhp;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lmgf;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Lmhp;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lmhp;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(Lmgt;)Ljava/lang/Object;
    .locals 5

    .line 1
    iget v0, p0, Lmhp;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_e

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-eq v0, v1, :cond_c

    .line 7
    .line 8
    const/4 v1, 0x2

    .line 9
    if-eq v0, v1, :cond_a

    .line 10
    .line 11
    const/4 v1, 0x3

    .line 12
    if-eq v0, v1, :cond_7

    .line 13
    .line 14
    const/4 v1, 0x4

    .line 15
    if-eq v0, v1, :cond_3

    .line 16
    .line 17
    invoke-virtual {p1}, Lmgt;->g()Z

    .line 18
    .line 19
    .line 20
    move-result v0

    .line 21
    iget-object p0, p0, Lmhp;->a:Ljava/lang/Object;

    .line 22
    .line 23
    if-eqz v0, :cond_2

    .line 24
    .line 25
    invoke-virtual {p1}, Lmgt;->e()Ljava/lang/Object;

    .line 26
    .line 27
    .line 28
    move-result-object p1

    .line 29
    check-cast p1, Lmhr;

    .line 30
    .line 31
    move-object v0, p0

    .line 32
    check-cast v0, Lmhs;

    .line 33
    .line 34
    iget-object v0, v0, Lmhs;->a:Ljava/lang/Object;

    .line 35
    .line 36
    monitor-enter v0

    .line 37
    :try_start_0
    iget-object v1, p1, Lmhr;->b:Ljava/lang/Object;

    .line 38
    .line 39
    if-nez v1, :cond_0

    .line 40
    .line 41
    invoke-virtual {p1}, Lmhr;->a()V

    .line 42
    .line 43
    .line 44
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 45
    .line 46
    const-string p1, "taskChainState.timeSignalSupplier unexpectedly null"

    .line 47
    .line 48
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 49
    .line 50
    .line 51
    invoke-static {p0}, Lpjh;->br(Ljava/lang/Exception;)Lmgt;

    .line 52
    .line 53
    .line 54
    move-result-object p0

    .line 55
    monitor-exit v0

    .line 56
    return-object p0

    .line 57
    :cond_0
    check-cast p0, Lmhs;

    .line 58
    .line 59
    iget-boolean p0, p0, Lmhs;->l:Z

    .line 60
    .line 61
    if-eqz p0, :cond_1

    .line 62
    .line 63
    invoke-virtual {p1}, Lmhr;->a()V

    .line 64
    .line 65
    .line 66
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 67
    .line 68
    const-string p1, "dispose() called"

    .line 69
    .line 70
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 71
    .line 72
    .line 73
    invoke-static {p0}, Lpjh;->br(Ljava/lang/Exception;)Lmgt;

    .line 74
    .line 75
    .line 76
    move-result-object p0

    .line 77
    monitor-exit v0

    .line 78
    return-object p0

    .line 79
    :cond_1
    invoke-static {v1}, Lpjh;->bs(Ljava/lang/Object;)Lmgt;

    .line 80
    .line 81
    .line 82
    move-result-object p0

    .line 83
    monitor-exit v0

    .line 84
    return-object p0

    .line 85
    :goto_0
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 86
    throw p0

    .line 87
    :catchall_0
    move-exception p0

    .line 88
    goto :goto_0

    .line 89
    :cond_2
    invoke-static {p1}, Lkwf;->n(Lmgt;)Lmgt;

    .line 90
    .line 91
    .line 92
    move-result-object p0

    .line 93
    return-object p0

    .line 94
    :cond_3
    invoke-virtual {p1}, Lmgt;->g()Z

    .line 95
    .line 96
    .line 97
    move-result v0

    .line 98
    iget-object p0, p0, Lmhp;->a:Ljava/lang/Object;

    .line 99
    .line 100
    if-eqz v0, :cond_6

    .line 101
    .line 102
    invoke-virtual {p1}, Lmgt;->e()Ljava/lang/Object;

    .line 103
    .line 104
    .line 105
    move-result-object p1

    .line 106
    check-cast p1, Lmhr;

    .line 107
    .line 108
    move-object v0, p0

    .line 109
    check-cast v0, Lmhs;

    .line 110
    .line 111
    iget-object v0, v0, Lmhs;->a:Ljava/lang/Object;

    .line 112
    .line 113
    monitor-enter v0

    .line 114
    :try_start_1
    check-cast p0, Lmhs;

    .line 115
    .line 116
    iget-boolean p0, p0, Lmhs;->l:Z

    .line 117
    .line 118
    if-eqz p0, :cond_4

    .line 119
    .line 120
    invoke-virtual {p1}, Lmhr;->a()V

    .line 121
    .line 122
    .line 123
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 124
    .line 125
    const-string p1, "dispose() called"

    .line 126
    .line 127
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 128
    .line 129
    .line 130
    invoke-static {p0}, Lpjh;->br(Ljava/lang/Exception;)Lmgt;

    .line 131
    .line 132
    .line 133
    move-result-object p0

    .line 134
    monitor-exit v0

    .line 135
    return-object p0

    .line 136
    :cond_4
    iget-object p0, p1, Lmhr;->b:Ljava/lang/Object;

    .line 137
    .line 138
    if-nez p0, :cond_5

    .line 139
    .line 140
    invoke-virtual {p1}, Lmhr;->a()V

    .line 141
    .line 142
    .line 143
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 144
    .line 145
    const-string p1, "taskChainState.timeSignalSupplier unexpectedly null"

    .line 146
    .line 147
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 148
    .line 149
    .line 150
    invoke-static {p0}, Lpjh;->br(Ljava/lang/Exception;)Lmgt;

    .line 151
    .line 152
    .line 153
    move-result-object p0

    .line 154
    monitor-exit v0

    .line 155
    return-object p0

    .line 156
    :cond_5
    move-object v1, p0

    .line 157
    check-cast v1, Lmho;

    .line 158
    .line 159
    iget-object v1, v1, Lmho;->a:Lmil;

    .line 160
    .line 161
    new-instance v2, Lgw;

    .line 162
    .line 163
    const/16 v3, 0xa

    .line 164
    .line 165
    invoke-direct {v2, p0, v3}, Lgw;-><init>(Ljava/lang/Object;I)V

    .line 166
    .line 167
    .line 168
    invoke-interface {v1, v2}, Lmil;->b(Lbmr;)V

    .line 169
    .line 170
    .line 171
    invoke-static {p1}, Lpjh;->bs(Ljava/lang/Object;)Lmgt;

    .line 172
    .line 173
    .line 174
    move-result-object p0

    .line 175
    monitor-exit v0

    .line 176
    return-object p0

    .line 177
    :goto_1
    monitor-exit v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 178
    throw p0

    .line 179
    :catchall_1
    move-exception p0

    .line 180
    goto :goto_1

    .line 181
    :cond_6
    invoke-static {p1}, Lkwf;->n(Lmgt;)Lmgt;

    .line 182
    .line 183
    .line 184
    move-result-object p0

    .line 185
    return-object p0

    .line 186
    :cond_7
    invoke-virtual {p1}, Lmgt;->g()Z

    .line 187
    .line 188
    .line 189
    move-result v0

    .line 190
    if-eqz v0, :cond_9

    .line 191
    .line 192
    invoke-virtual {p1}, Lmgt;->e()Ljava/lang/Object;

    .line 193
    .line 194
    .line 195
    move-result-object p1

    .line 196
    check-cast p1, Lmhr;

    .line 197
    .line 198
    iget-object v0, p1, Lmhr;->a:Ljava/lang/Object;

    .line 199
    .line 200
    if-nez v0, :cond_8

    .line 201
    .line 202
    invoke-virtual {p1}, Lmhr;->a()V

    .line 203
    .line 204
    .line 205
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 206
    .line 207
    const-string p1, "taskChainState.globalState unexpectedly null"

    .line 208
    .line 209
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 210
    .line 211
    .line 212
    invoke-static {p0}, Lpjh;->br(Ljava/lang/Exception;)Lmgt;

    .line 213
    .line 214
    .line 215
    move-result-object p0

    .line 216
    return-object p0

    .line 217
    :cond_8
    iget-object p0, p0, Lmhp;->a:Ljava/lang/Object;

    .line 218
    .line 219
    move-object v1, p0

    .line 220
    check-cast v1, Lljl;

    .line 221
    .line 222
    iget-object v1, v1, Lljl;->b:Landroid/content/Context;

    .line 223
    .line 224
    invoke-static {v1}, Lbkj;->e(Landroid/content/Context;)Ljava/util/concurrent/Executor;

    .line 225
    .line 226
    .line 227
    move-result-object v2

    .line 228
    new-instance v3, Lmho;

    .line 229
    .line 230
    check-cast v0, Lmhj;

    .line 231
    .line 232
    invoke-direct {v3, v1, p0, v0, v2}, Lmho;-><init>(Landroid/content/Context;Lmhv;Lmhj;Ljava/util/concurrent/Executor;)V

    .line 233
    .line 234
    .line 235
    iput-object v3, p1, Lmhr;->b:Ljava/lang/Object;

    .line 236
    .line 237
    invoke-static {p1}, Lpjh;->bs(Ljava/lang/Object;)Lmgt;

    .line 238
    .line 239
    .line 240
    move-result-object p0

    .line 241
    return-object p0

    .line 242
    :cond_9
    invoke-static {p1}, Lkwf;->n(Lmgt;)Lmgt;

    .line 243
    .line 244
    .line 245
    move-result-object p0

    .line 246
    return-object p0

    .line 247
    :cond_a
    sget v0, Lmhs;->n:I

    .line 248
    .line 249
    invoke-virtual {p1}, Lmgt;->g()Z

    .line 250
    .line 251
    .line 252
    move-result v0

    .line 253
    iget-object p0, p0, Lmhp;->a:Ljava/lang/Object;

    .line 254
    .line 255
    if-eqz v0, :cond_b

    .line 256
    .line 257
    invoke-virtual {p1}, Lmgt;->e()Ljava/lang/Object;

    .line 258
    .line 259
    .line 260
    move-result-object p1

    .line 261
    check-cast p1, Lmhj;

    .line 262
    .line 263
    move-object v0, p0

    .line 264
    check-cast v0, Lmhr;

    .line 265
    .line 266
    iput-object p1, v0, Lmhr;->a:Ljava/lang/Object;

    .line 267
    .line 268
    invoke-static {p0}, Lpjh;->bs(Ljava/lang/Object;)Lmgt;

    .line 269
    .line 270
    .line 271
    move-result-object p0

    .line 272
    return-object p0

    .line 273
    :cond_b
    check-cast p0, Lmhr;

    .line 274
    .line 275
    invoke-virtual {p0}, Lmhr;->a()V

    .line 276
    .line 277
    .line 278
    invoke-static {p1}, Lkwf;->n(Lmgt;)Lmgt;

    .line 279
    .line 280
    .line 281
    move-result-object p0

    .line 282
    goto :goto_2

    .line 283
    :cond_c
    invoke-virtual {p1}, Lmgt;->g()Z

    .line 284
    .line 285
    .line 286
    move-result v0

    .line 287
    if-eqz v0, :cond_d

    .line 288
    .line 289
    iget-object p0, p0, Lmhp;->a:Ljava/lang/Object;

    .line 290
    .line 291
    invoke-virtual {p1}, Lmgt;->e()Ljava/lang/Object;

    .line 292
    .line 293
    .line 294
    move-result-object p1

    .line 295
    check-cast p1, Lmia;

    .line 296
    .line 297
    new-instance v0, Lmir;

    .line 298
    .line 299
    invoke-direct {v0, p1}, Lmir;-><init>(Lmia;)V

    .line 300
    .line 301
    .line 302
    new-instance p1, Lmio;

    .line 303
    .line 304
    check-cast p0, Landroid/content/Context;

    .line 305
    .line 306
    invoke-static {p0}, Lbkj;->e(Landroid/content/Context;)Ljava/util/concurrent/Executor;

    .line 307
    .line 308
    .line 309
    move-result-object v1

    .line 310
    new-instance v2, Lmhn;

    .line 311
    .line 312
    new-instance v3, Lusg;

    .line 313
    .line 314
    const-string v4, "TrustedTimeClientAdapter"

    .line 315
    .line 316
    invoke-direct {v3, v4}, Lusg;-><init>(Ljava/lang/String;)V

    .line 317
    .line 318
    .line 319
    invoke-direct {v2, v1, v3}, Lmic;-><init>(Ljava/util/concurrent/Executor;Lusg;)V

    .line 320
    .line 321
    .line 322
    invoke-direct {p1, v0, v2}, Lmio;-><init>(Lmia;Lmhn;)V

    .line 323
    .line 324
    .line 325
    new-instance v0, Lmii;

    .line 326
    .line 327
    new-instance v1, Lnyp;

    .line 328
    .line 329
    const/4 v2, 0x0

    .line 330
    invoke-direct {v1, p0, v2}, Lnyp;-><init>(Landroid/content/Context;[B)V

    .line 331
    .line 332
    .line 333
    invoke-direct {v0, p1, v1}, Lmii;-><init>(Lmhe;Lnyp;)V

    .line 334
    .line 335
    .line 336
    invoke-static {v0}, Lpjh;->bs(Ljava/lang/Object;)Lmgt;

    .line 337
    .line 338
    .line 339
    move-result-object p0

    .line 340
    goto :goto_2

    .line 341
    :cond_d
    invoke-static {p1}, Lkwf;->n(Lmgt;)Lmgt;

    .line 342
    .line 343
    .line 344
    move-result-object p0

    .line 345
    goto :goto_2

    .line 346
    :cond_e
    iget-object p0, p0, Lmhp;->a:Ljava/lang/Object;

    .line 347
    .line 348
    sget v0, Lmhs;->n:I

    .line 349
    .line 350
    invoke-virtual {p1}, Lmgt;->g()Z

    .line 351
    .line 352
    .line 353
    move-result v0

    .line 354
    if-eqz v0, :cond_11

    .line 355
    .line 356
    move-object v0, p0

    .line 357
    check-cast v0, Lmhr;

    .line 358
    .line 359
    iget-object v1, v0, Lmhr;->b:Ljava/lang/Object;

    .line 360
    .line 361
    if-nez v1, :cond_f

    .line 362
    .line 363
    invoke-virtual {v0}, Lmhr;->a()V

    .line 364
    .line 365
    .line 366
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 367
    .line 368
    const-string p1, "taskChainState.timeSignalSupplier unexpectedly null"

    .line 369
    .line 370
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 371
    .line 372
    .line 373
    invoke-static {p0}, Lpjh;->br(Ljava/lang/Exception;)Lmgt;

    .line 374
    .line 375
    .line 376
    move-result-object p0

    .line 377
    goto :goto_2

    .line 378
    :cond_f
    invoke-virtual {p1}, Lmgt;->e()Ljava/lang/Object;

    .line 379
    .line 380
    .line 381
    move-result-object p1

    .line 382
    check-cast p1, Lmhm;

    .line 383
    .line 384
    if-eqz p1, :cond_10

    .line 385
    .line 386
    check-cast v1, Lmho;

    .line 387
    .line 388
    invoke-virtual {v1, p1}, Lmho;->c(Lmhm;)V

    .line 389
    .line 390
    .line 391
    :cond_10
    invoke-static {p0}, Lpjh;->bs(Ljava/lang/Object;)Lmgt;

    .line 392
    .line 393
    .line 394
    move-result-object p0

    .line 395
    goto :goto_2

    .line 396
    :cond_11
    check-cast p0, Lmhr;

    .line 397
    .line 398
    invoke-virtual {p0}, Lmhr;->a()V

    .line 399
    .line 400
    .line 401
    invoke-static {p1}, Lkwf;->n(Lmgt;)Lmgt;

    .line 402
    .line 403
    .line 404
    move-result-object p0

    .line 405
    :goto_2
    return-object p0
.end method
