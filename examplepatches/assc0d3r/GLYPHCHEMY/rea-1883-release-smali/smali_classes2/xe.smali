.class final Lxe;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxs;


# instance fields
.field a:Ljava/lang/Object;

.field b:I

.field final synthetic c:Laqz;

.field final synthetic d:Ljava/util/Set;

.field final synthetic e:Lxg;

.field final synthetic f:Ljava/util/Map;


# direct methods
.method public constructor <init>(Laqz;Ljava/util/Set;Lxg;Ljava/util/Map;Lacvx;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lxe;->c:Laqz;

    .line 2
    .line 3
    iput-object p2, p0, Lxe;->d:Ljava/util/Set;

    .line 4
    .line 5
    iput-object p3, p0, Lxe;->e:Lxg;

    .line 6
    .line 7
    iput-object p4, p0, Lxe;->f:Ljava/util/Map;

    .line 8
    .line 9
    const/4 p1, 0x1

    .line 10
    invoke-direct {p0, p1, p5}, Lacws;-><init>(ILacvx;)V

    .line 11
    .line 12
    .line 13
    return-void
.end method


# virtual methods
.method public final bridge synthetic a(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 0

    .line 1
    check-cast p1, Lacvx;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lacwm;->d(Lacvx;)Lacvx;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    sget-object p1, Lactx;->a:Lactx;

    .line 8
    .line 9
    check-cast p0, Lxe;

    .line 10
    .line 11
    invoke-virtual {p0, p1}, Lxe;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 20

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    sget-object v1, Lacwf;->a:Lacwf;

    .line 4
    .line 5
    iget v2, v0, Lxe;->b:I

    .line 6
    .line 7
    if-eqz v2, :cond_0

    .line 8
    .line 9
    iget-object v0, v0, Lxe;->a:Ljava/lang/Object;

    .line 10
    .line 11
    invoke-static/range {p1 .. p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 12
    .line 13
    .line 14
    move-object v1, v0

    .line 15
    goto/16 :goto_3

    .line 16
    .line 17
    :cond_0
    invoke-static/range {p1 .. p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 18
    .line 19
    .line 20
    const-string v2, "CXCP"

    .line 21
    .line 22
    const/4 v3, 0x3

    .line 23
    invoke-static {v2, v3}, Lamq;->f(Ljava/lang/String;I)Z

    .line 24
    .line 25
    .line 26
    iget-object v2, v0, Lxe;->c:Laqz;

    .line 27
    .line 28
    new-instance v3, Lsy;

    .line 29
    .line 30
    invoke-direct {v3, v2}, Lsy;-><init>(Laqz;)V

    .line 31
    .line 32
    .line 33
    new-instance v4, Ljava/util/LinkedHashSet;

    .line 34
    .line 35
    invoke-direct {v4}, Ljava/util/LinkedHashSet;-><init>()V

    .line 36
    .line 37
    .line 38
    invoke-virtual {v3}, Lsy;->h()Landroid/hardware/camera2/CameraCaptureSession$CaptureCallback;

    .line 39
    .line 40
    .line 41
    move-result-object v5

    .line 42
    if-eqz v5, :cond_1

    .line 43
    .line 44
    new-instance v6, Lpp;

    .line 45
    .line 46
    invoke-direct {v6, v5}, Lpp;-><init>(Landroid/hardware/camera2/CameraCaptureSession$CaptureCallback;)V

    .line 47
    .line 48
    .line 49
    invoke-static {v6}, Lzws;->aj(Ljava/lang/Object;)Ljava/util/List;

    .line 50
    .line 51
    .line 52
    move-result-object v5

    .line 53
    invoke-static {}, Laul;->a()Ljava/util/concurrent/Executor;

    .line 54
    .line 55
    .line 56
    move-result-object v6

    .line 57
    const-string v7, "directExecutor(...)"

    .line 58
    .line 59
    invoke-static {v6, v7}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 60
    .line 61
    .line 62
    invoke-static {v5, v6}, La;->bM(Ljava/util/Collection;Ljava/util/concurrent/Executor;)Lta;

    .line 63
    .line 64
    .line 65
    move-result-object v5

    .line 66
    invoke-interface {v4, v5}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 67
    .line 68
    .line 69
    :cond_1
    invoke-virtual {v3}, Lsy;->i()Landroid/hardware/camera2/CameraCaptureSession$CaptureCallback;

    .line 70
    .line 71
    .line 72
    move-result-object v5

    .line 73
    if-eqz v5, :cond_2

    .line 74
    .line 75
    new-instance v6, Lpp;

    .line 76
    .line 77
    invoke-direct {v6, v5}, Lpp;-><init>(Landroid/hardware/camera2/CameraCaptureSession$CaptureCallback;)V

    .line 78
    .line 79
    .line 80
    invoke-static {v6}, Lzws;->aj(Ljava/lang/Object;)Ljava/util/List;

    .line 81
    .line 82
    .line 83
    move-result-object v5

    .line 84
    invoke-static {}, Laul;->a()Ljava/util/concurrent/Executor;

    .line 85
    .line 86
    .line 87
    move-result-object v6

    .line 88
    const-string v7, "directExecutor(...)"

    .line 89
    .line 90
    invoke-static {v6, v7}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 91
    .line 92
    .line 93
    invoke-static {v5, v6}, La;->bM(Ljava/util/Collection;Ljava/util/concurrent/Executor;)Lta;

    .line 94
    .line 95
    .line 96
    move-result-object v5

    .line 97
    invoke-interface {v4, v5}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 98
    .line 99
    .line 100
    :cond_2
    iget-object v5, v0, Lxe;->d:Ljava/util/Set;

    .line 101
    .line 102
    invoke-interface {v5}, Ljava/util/Collection;->isEmpty()Z

    .line 103
    .line 104
    .line 105
    move-result v6

    .line 106
    if-nez v6, :cond_4

    .line 107
    .line 108
    new-instance v6, Lup;

    .line 109
    .line 110
    invoke-direct {v6}, Lup;-><init>()V

    .line 111
    .line 112
    .line 113
    iget-object v7, v0, Lxe;->e:Lxg;

    .line 114
    .line 115
    invoke-interface {v5}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 116
    .line 117
    .line 118
    move-result-object v5

    .line 119
    :goto_0
    invoke-interface {v5}, Ljava/util/Iterator;->hasNext()Z

    .line 120
    .line 121
    .line 122
    move-result v8

    .line 123
    if-eqz v8, :cond_3

    .line 124
    .line 125
    invoke-interface {v5}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 126
    .line 127
    .line 128
    move-result-object v8

    .line 129
    check-cast v8, Labc;

    .line 130
    .line 131
    iget-object v9, v7, Lxg;->m:Laalt;

    .line 132
    .line 133
    iget-object v9, v9, Laalt;->e:Ljava/lang/Object;

    .line 134
    .line 135
    invoke-virtual {v6, v8, v9}, Lup;->o(Labc;Ljava/util/concurrent/Executor;)V

    .line 136
    .line 137
    .line 138
    goto :goto_0

    .line 139
    :cond_3
    invoke-interface {v4, v6}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 140
    .line 141
    .line 142
    :cond_4
    sget-object v5, Lsy;->a:Laqw;

    .line 143
    .line 144
    invoke-static {v2, v5}, Lauh;->I(Lask;Laqw;)Z

    .line 145
    .line 146
    .line 147
    move-result v5

    .line 148
    const/4 v6, -0x1

    .line 149
    const/4 v7, 0x0

    .line 150
    if-eqz v5, :cond_5

    .line 151
    .line 152
    invoke-virtual {v3, v6}, Lsy;->a(I)I

    .line 153
    .line 154
    .line 155
    move-result v3

    .line 156
    new-instance v5, Labh;

    .line 157
    .line 158
    invoke-direct {v5, v3}, Labh;-><init>(I)V

    .line 159
    .line 160
    .line 161
    goto :goto_1

    .line 162
    :cond_5
    move-object v5, v7

    .line 163
    :goto_1
    iget-object v3, v0, Lxe;->e:Lxg;

    .line 164
    .line 165
    iget-object v8, v0, Lxe;->f:Ljava/util/Map;

    .line 166
    .line 167
    iget-boolean v9, v3, Lxg;->h:Z

    .line 168
    .line 169
    if-nez v9, :cond_c

    .line 170
    .line 171
    new-instance v9, Lacyx;

    .line 172
    .line 173
    invoke-direct {v9}, Ljava/lang/Object;-><init>()V

    .line 174
    .line 175
    .line 176
    new-instance v10, Lacyx;

    .line 177
    .line 178
    invoke-direct {v10}, Ljava/lang/Object;-><init>()V

    .line 179
    .line 180
    .line 181
    new-instance v11, Lacyx;

    .line 182
    .line 183
    invoke-direct {v11}, Ljava/lang/Object;-><init>()V

    .line 184
    .line 185
    .line 186
    iget-object v12, v3, Lxg;->i:Ljava/util/Map;

    .line 187
    .line 188
    monitor-enter v12

    .line 189
    :try_start_0
    sget-object v13, Lwt;->c:Lwt;

    .line 190
    .line 191
    new-instance v14, Lww;

    .line 192
    .line 193
    new-instance v15, Lsx;

    .line 194
    .line 195
    invoke-direct {v15}, Lsx;-><init>()V

    .line 196
    .line 197
    .line 198
    invoke-virtual {v15, v2}, Lsx;->b(Laqz;)V

    .line 199
    .line 200
    .line 201
    invoke-static {v8}, Lzws;->ag(Ljava/util/Map;)Ljava/util/Map;

    .line 202
    .line 203
    .line 204
    move-result-object v2

    .line 205
    invoke-direct {v14, v15, v2, v4, v5}, Lww;-><init>(Lsx;Ljava/util/Map;Ljava/util/Set;Labh;)V

    .line 206
    .line 207
    .line 208
    invoke-interface {v12, v13, v14}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 209
    .line 210
    .line 211
    invoke-static {v12}, Lxg;->r(Ljava/util/Map;)Lww;

    .line 212
    .line 213
    .line 214
    move-result-object v2

    .line 215
    iget-object v4, v2, Lww;->a:Lsx;

    .line 216
    .line 217
    invoke-virtual {v4}, Lsx;->a()Lsy;

    .line 218
    .line 219
    .line 220
    move-result-object v4

    .line 221
    invoke-static {v4}, La;->bO(Laqz;)Ljava/util/Map;

    .line 222
    .line 223
    .line 224
    move-result-object v4

    .line 225
    iput-object v4, v9, Lacyx;->a:Ljava/lang/Object;

    .line 226
    .line 227
    iget-object v4, v2, Lww;->d:Labh;

    .line 228
    .line 229
    invoke-static {v4}, Lacyo;->c(Ljava/lang/Object;)V

    .line 230
    .line 231
    .line 232
    iget v4, v4, Labh;->a:I

    .line 233
    .line 234
    const/4 v5, 0x1

    .line 235
    if-eq v4, v6, :cond_6

    .line 236
    .line 237
    iget-object v4, v2, Lww;->d:Labh;

    .line 238
    .line 239
    invoke-static {v4}, Lacyo;->c(Ljava/lang/Object;)V

    .line 240
    .line 241
    .line 242
    iget v4, v4, Labh;->a:I

    .line 243
    .line 244
    goto :goto_2

    .line 245
    :cond_6
    move v4, v5

    .line 246
    :goto_2
    invoke-virtual {v3}, Lxg;->a()Lti;

    .line 247
    .line 248
    .line 249
    move-result-object v6

    .line 250
    invoke-interface {v6, v4}, Lti;->b(I)V

    .line 251
    .line 252
    .line 253
    invoke-virtual {v3}, Lxg;->n()Lwb;

    .line 254
    .line 255
    .line 256
    move-result-object v6

    .line 257
    if-eqz v6, :cond_7

    .line 258
    .line 259
    invoke-virtual {v6}, Lwb;->e()I

    .line 260
    .line 261
    .line 262
    move-result v6

    .line 263
    if-eq v6, v4, :cond_8

    .line 264
    .line 265
    :cond_7
    new-instance v6, Ljava/lang/Integer;

    .line 266
    .line 267
    invoke-direct {v6, v4}, Ljava/lang/Integer;-><init>(I)V

    .line 268
    .line 269
    .line 270
    iput-object v6, v11, Lacyx;->a:Ljava/lang/Object;

    .line 271
    .line 272
    :cond_8
    invoke-virtual {v3}, Lxg;->o()Lxk;

    .line 273
    .line 274
    .line 275
    move-result-object v13

    .line 276
    iget-object v6, v9, Lacyx;->a:Ljava/lang/Object;

    .line 277
    .line 278
    move-object v14, v6

    .line 279
    check-cast v14, Ljava/util/Map;

    .line 280
    .line 281
    sget-object v6, Lwl;->a:Laka;

    .line 282
    .line 283
    invoke-static {v2}, Lxg;->s(Lww;)Latg;

    .line 284
    .line 285
    .line 286
    move-result-object v8

    .line 287
    new-instance v15, Lactk;

    .line 288
    .line 289
    invoke-direct {v15, v6, v8}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 290
    .line 291
    .line 292
    invoke-static {v15}, Lzws;->Z(Lactk;)Ljava/util/Map;

    .line 293
    .line 294
    .line 295
    move-result-object v15

    .line 296
    new-instance v6, Labh;

    .line 297
    .line 298
    invoke-direct {v6, v4}, Labh;-><init>(I)V

    .line 299
    .line 300
    .line 301
    iget-object v2, v2, Lww;->c:Ljava/util/Set;

    .line 302
    .line 303
    const/16 v16, 0x0

    .line 304
    .line 305
    const/16 v19, 0x0

    .line 306
    .line 307
    move-object/from16 v18, v2

    .line 308
    .line 309
    move-object/from16 v17, v6

    .line 310
    .line 311
    invoke-virtual/range {v13 .. v19}, Lxk;->c(Ljava/util/Map;Ljava/util/Map;Ljava/util/Set;Labh;Ljava/util/Set;Lahe;)Lactk;

    .line 312
    .line 313
    .line 314
    move-result-object v2

    .line 315
    iput-object v2, v10, Lacyx;->a:Ljava/lang/Object;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 316
    .line 317
    monitor-exit v12

    .line 318
    iget-object v2, v11, Lacyx;->a:Ljava/lang/Object;

    .line 319
    .line 320
    if-eqz v2, :cond_9

    .line 321
    .line 322
    invoke-virtual {v3}, Lxg;->n()Lwb;

    .line 323
    .line 324
    .line 325
    move-result-object v2

    .line 326
    if-eqz v2, :cond_9

    .line 327
    .line 328
    iget-object v4, v11, Lacyx;->a:Ljava/lang/Object;

    .line 329
    .line 330
    check-cast v4, Ljava/lang/Number;

    .line 331
    .line 332
    invoke-virtual {v4}, Ljava/lang/Number;->intValue()I

    .line 333
    .line 334
    .line 335
    move-result v4

    .line 336
    invoke-virtual {v2, v4}, Lwb;->j(I)V

    .line 337
    .line 338
    .line 339
    :cond_9
    iget-object v2, v3, Lxg;->f:Lalb;

    .line 340
    .line 341
    invoke-static {v2}, Lyc;->a(Lalb;)Lyb;

    .line 342
    .line 343
    .line 344
    move-result-object v2

    .line 345
    if-eqz v2, :cond_a

    .line 346
    .line 347
    iget-object v4, v9, Lacyx;->a:Ljava/lang/Object;

    .line 348
    .line 349
    check-cast v4, Ljava/util/Map;

    .line 350
    .line 351
    invoke-static {v4}, Lzws;->af(Ljava/util/Map;)Ljava/util/Map;

    .line 352
    .line 353
    .line 354
    move-result-object v4

    .line 355
    invoke-static {v2, v4}, Lyc;->b(Lyb;Ljava/util/Map;)V

    .line 356
    .line 357
    .line 358
    :cond_a
    iget-object v2, v10, Lacyx;->a:Ljava/lang/Object;

    .line 359
    .line 360
    check-cast v2, Lactk;

    .line 361
    .line 362
    iget-object v4, v2, Lactk;->a:Ljava/lang/Object;

    .line 363
    .line 364
    check-cast v4, Ladco;

    .line 365
    .line 366
    iget-object v2, v2, Lactk;->b:Ljava/lang/Object;

    .line 367
    .line 368
    check-cast v2, Ljava/lang/Boolean;

    .line 369
    .line 370
    invoke-virtual {v2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 371
    .line 372
    .line 373
    move-result v2

    .line 374
    if-eqz v2, :cond_b

    .line 375
    .line 376
    invoke-virtual {v3}, Lxg;->o()Lxk;

    .line 377
    .line 378
    .line 379
    move-result-object v2

    .line 380
    iput-object v4, v0, Lxe;->a:Ljava/lang/Object;

    .line 381
    .line 382
    iput v5, v0, Lxe;->b:I

    .line 383
    .line 384
    invoke-virtual {v2, v7, v0}, Lxk;->b(Lahe;Lacvx;)Ljava/lang/Object;

    .line 385
    .line 386
    .line 387
    move-result-object v0

    .line 388
    if-eq v0, v1, :cond_d

    .line 389
    .line 390
    :cond_b
    move-object v1, v4

    .line 391
    goto :goto_3

    .line 392
    :catchall_0
    move-exception v0

    .line 393
    monitor-exit v12

    .line 394
    throw v0

    .line 395
    :cond_c
    move-object v1, v7

    .line 396
    :goto_3
    if-nez v1, :cond_d

    .line 397
    .line 398
    sget-object v1, Lxg;->l:Ladby;

    .line 399
    .line 400
    :cond_d
    return-object v1
.end method

.method public final d(Lacvx;)Lacvx;
    .locals 6

    .line 1
    new-instance v0, Lxe;

    .line 2
    .line 3
    iget-object v1, p0, Lxe;->c:Laqz;

    .line 4
    .line 5
    iget-object v2, p0, Lxe;->d:Ljava/util/Set;

    .line 6
    .line 7
    iget-object v3, p0, Lxe;->e:Lxg;

    .line 8
    .line 9
    iget-object v4, p0, Lxe;->f:Ljava/util/Map;

    .line 10
    .line 11
    move-object v5, p1

    .line 12
    invoke-direct/range {v0 .. v5}, Lxe;-><init>(Laqz;Ljava/util/Set;Lxg;Ljava/util/Map;Lacvx;)V

    .line 13
    .line 14
    .line 15
    return-object v0
.end method
