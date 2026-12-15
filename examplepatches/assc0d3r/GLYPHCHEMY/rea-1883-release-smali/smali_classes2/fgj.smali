.class public final synthetic Lfgj;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:J

.field public final synthetic b:Ljava/lang/Object;

.field public final synthetic c:Ljava/lang/Object;

.field public final synthetic d:Ljava/lang/Object;

.field public final synthetic e:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Laate;Laame;Ljava/lang/Object;JLacjv;I)V
    .locals 0

    .line 1
    iput p7, p0, Lfgj;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lfgj;->d:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Lfgj;->e:Ljava/lang/Object;

    .line 9
    .line 10
    iput-object p3, p0, Lfgj;->c:Ljava/lang/Object;

    .line 11
    .line 12
    iput-wide p4, p0, Lfgj;->a:J

    .line 13
    .line 14
    iput-object p6, p0, Lfgj;->b:Ljava/lang/Object;

    .line 15
    .line 16
    return-void
.end method

.method public synthetic constructor <init>(Laki;Landroid/hardware/camera2/CameraCaptureSession;Landroid/hardware/camera2/CaptureRequest;Landroid/view/Surface;JI)V
    .locals 0

    .line 17
    iput p7, p0, Lfgj;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lfgj;->c:Ljava/lang/Object;

    iput-object p2, p0, Lfgj;->e:Ljava/lang/Object;

    iput-object p3, p0, Lfgj;->d:Ljava/lang/Object;

    iput-object p4, p0, Lfgj;->b:Ljava/lang/Object;

    iput-wide p5, p0, Lfgj;->a:J

    return-void
.end method

.method public synthetic constructor <init>(Lvqp;Ljava/lang/String;JLffr;Landroid/content/Context;I)V
    .locals 0

    .line 18
    iput p7, p0, Lfgj;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lfgj;->b:Ljava/lang/Object;

    iput-object p2, p0, Lfgj;->c:Ljava/lang/Object;

    iput-wide p3, p0, Lfgj;->a:J

    iput-object p5, p0, Lfgj;->d:Ljava/lang/Object;

    iput-object p6, p0, Lfgj;->e:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Lwiy;JLjava/util/List;Ljava/util/List;Ljava/util/List;I)V
    .locals 0

    .line 19
    iput p7, p0, Lfgj;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lfgj;->e:Ljava/lang/Object;

    iput-wide p2, p0, Lfgj;->a:J

    iput-object p4, p0, Lfgj;->d:Ljava/lang/Object;

    iput-object p5, p0, Lfgj;->b:Ljava/lang/Object;

    iput-object p6, p0, Lfgj;->c:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Lwiy;Ljava/util/List;Ljava/util/List;Ljava/util/List;JI)V
    .locals 0

    .line 20
    iput p7, p0, Lfgj;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lfgj;->e:Ljava/lang/Object;

    iput-object p2, p0, Lfgj;->d:Ljava/lang/Object;

    iput-object p3, p0, Lfgj;->b:Ljava/lang/Object;

    iput-object p4, p0, Lfgj;->c:Ljava/lang/Object;

    iput-wide p5, p0, Lfgj;->a:J

    return-void
.end method


# virtual methods
.method public final run()V
    .locals 23

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget v1, v0, Lfgj;->$cid:I

    .line 4
    .line 5
    const/16 v2, 0x9

    .line 6
    .line 7
    const/4 v3, 0x0

    .line 8
    const/4 v4, 0x0

    .line 9
    if-eqz v1, :cond_7

    .line 10
    .line 11
    const/4 v5, 0x1

    .line 12
    if-eq v1, v5, :cond_6

    .line 13
    .line 14
    const/4 v5, 0x2

    .line 15
    const/4 v6, 0x3

    .line 16
    if-eq v1, v5, :cond_4

    .line 17
    .line 18
    if-eq v1, v6, :cond_1

    .line 19
    .line 20
    iget-object v6, v0, Lfgj;->d:Ljava/lang/Object;

    .line 21
    .line 22
    move-object v1, v6

    .line 23
    check-cast v1, Laate;

    .line 24
    .line 25
    iget-object v2, v1, Laate;->i:Ljava/util/Map;

    .line 26
    .line 27
    iget-object v7, v0, Lfgj;->e:Ljava/lang/Object;

    .line 28
    .line 29
    invoke-interface {v2, v7}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z

    .line 30
    .line 31
    .line 32
    move-result v3

    .line 33
    if-nez v3, :cond_0

    .line 34
    .line 35
    new-instance v3, Lwvx;

    .line 36
    .line 37
    invoke-direct {v3, v4}, Lwvx;-><init>([B)V

    .line 38
    .line 39
    .line 40
    invoke-interface {v2, v7, v3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 41
    .line 42
    .line 43
    :cond_0
    iget-wide v3, v0, Lfgj;->a:J

    .line 44
    .line 45
    iget-object v5, v0, Lfgj;->c:Ljava/lang/Object;

    .line 46
    .line 47
    invoke-interface {v2, v7}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 48
    .line 49
    .line 50
    move-result-object v2

    .line 51
    check-cast v2, Lxbh;

    .line 52
    .line 53
    invoke-static {v3, v4}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 54
    .line 55
    .line 56
    move-result-object v3

    .line 57
    invoke-interface {v2, v5, v3}, Lxbh;->l(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 58
    .line 59
    .line 60
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 61
    .line 62
    .line 63
    move-result-wide v2

    .line 64
    move-object v4, v7

    .line 65
    check-cast v4, Laame;

    .line 66
    .line 67
    invoke-virtual {v1, v4, v2, v3}, Laate;->e(Laame;J)Z

    .line 68
    .line 69
    .line 70
    move-result v4

    .line 71
    if-eqz v4, :cond_10

    .line 72
    .line 73
    iget-object v8, v0, Lfgj;->b:Ljava/lang/Object;

    .line 74
    .line 75
    iget-object v0, v1, Laate;->h:Ljava/util/Map;

    .line 76
    .line 77
    invoke-static {v2, v3}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 78
    .line 79
    .line 80
    move-result-object v1

    .line 81
    invoke-interface {v0, v7, v1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 82
    .line 83
    .line 84
    sget-object v0, Lzxe;->a:Lzxe;

    .line 85
    .line 86
    new-instance v5, Lwhj;

    .line 87
    .line 88
    const/16 v9, 0xa

    .line 89
    .line 90
    const/4 v10, 0x0

    .line 91
    invoke-direct/range {v5 .. v10}, Lwhj;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[C)V

    .line 92
    .line 93
    .line 94
    invoke-interface {v0, v5}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 95
    .line 96
    .line 97
    return-void

    .line 98
    :cond_1
    iget-object v1, v0, Lfgj;->e:Ljava/lang/Object;

    .line 99
    .line 100
    check-cast v1, Lwiy;

    .line 101
    .line 102
    iget-object v2, v1, Lwiy;->e:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 103
    .line 104
    invoke-virtual {v2}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 105
    .line 106
    .line 107
    move-result v2

    .line 108
    if-eqz v2, :cond_2

    .line 109
    .line 110
    const/4 v6, 0x0

    .line 111
    const/4 v7, 0x0

    .line 112
    move-object v0, v1

    .line 113
    const/4 v1, 0x6

    .line 114
    const/4 v2, -0x6

    .line 115
    const/4 v3, 0x0

    .line 116
    const/4 v4, 0x0

    .line 117
    const/4 v5, 0x0

    .line 118
    invoke-virtual/range {v0 .. v7}, Lwiy;->l(IILjava/lang/Long;Ljava/lang/Long;Ljava/util/List;Ljava/lang/Integer;Ljava/util/List;)V

    .line 119
    .line 120
    .line 121
    return-void

    .line 122
    :cond_2
    iget-wide v4, v0, Lfgj;->a:J

    .line 123
    .line 124
    iget-object v3, v0, Lfgj;->c:Ljava/lang/Object;

    .line 125
    .line 126
    iget-object v2, v0, Lfgj;->b:Ljava/lang/Object;

    .line 127
    .line 128
    iget-object v6, v1, Lwiy;->d:Lwht;

    .line 129
    .line 130
    invoke-interface {v6}, Lwht;->a()Ladng;

    .line 131
    .line 132
    .line 133
    move-result-object v6

    .line 134
    if-eqz v6, :cond_3

    .line 135
    .line 136
    move-object v6, v1

    .line 137
    iget-object v1, v0, Lfgj;->d:Ljava/lang/Object;

    .line 138
    .line 139
    move-object v0, v6

    .line 140
    const/4 v6, 0x0

    .line 141
    invoke-virtual/range {v0 .. v6}, Lwiy;->j(Ljava/util/List;Ljava/util/List;Ljava/util/List;JZ)V

    .line 142
    .line 143
    .line 144
    return-void

    .line 145
    :cond_3
    move-object v0, v1

    .line 146
    invoke-virtual {v0, v2, v3, v4, v5}, Lwiy;->k(Ljava/util/List;Ljava/util/List;J)V

    .line 147
    .line 148
    .line 149
    return-void

    .line 150
    :cond_4
    const-wide/16 v4, 0x0

    .line 151
    .line 152
    :goto_0
    iget-wide v12, v0, Lfgj;->a:J

    .line 153
    .line 154
    iget-object v1, v0, Lfgj;->e:Ljava/lang/Object;

    .line 155
    .line 156
    if-ge v3, v6, :cond_5

    .line 157
    .line 158
    const-wide/16 v7, 0x3

    .line 159
    .line 160
    div-long v7, v12, v7

    .line 161
    .line 162
    add-long/2addr v4, v7

    .line 163
    invoke-static {v12, v13, v4, v5}, Ljava/lang/Math;->min(JJ)J

    .line 164
    .line 165
    .line 166
    move-result-wide v4

    .line 167
    invoke-static {v4, v5}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 168
    .line 169
    .line 170
    move-result-object v17

    .line 171
    invoke-static {v12, v13}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 172
    .line 173
    .line 174
    move-result-object v18

    .line 175
    move-object v14, v1

    .line 176
    check-cast v14, Lwiy;

    .line 177
    .line 178
    const/16 v20, 0x0

    .line 179
    .line 180
    const/16 v21, 0x0

    .line 181
    .line 182
    const/4 v15, 0x2

    .line 183
    const/16 v16, 0x0

    .line 184
    .line 185
    const/16 v19, 0x0

    .line 186
    .line 187
    invoke-virtual/range {v14 .. v21}, Lwiy;->l(IILjava/lang/Long;Ljava/lang/Long;Ljava/util/List;Ljava/lang/Integer;Ljava/util/List;)V

    .line 188
    .line 189
    .line 190
    sget-wide v7, Lwiy;->a:J

    .line 191
    .line 192
    invoke-static {v7, v8}, Landroid/os/SystemClock;->sleep(J)V

    .line 193
    .line 194
    .line 195
    invoke-virtual {v14}, Lwiy;->h()Lwim;

    .line 196
    .line 197
    .line 198
    move-result-object v1

    .line 199
    iget v1, v1, Lwim;->b:I

    .line 200
    .line 201
    if-eq v1, v2, :cond_10

    .line 202
    .line 203
    const/4 v7, 0x7

    .line 204
    if-eq v1, v7, :cond_10

    .line 205
    .line 206
    const/4 v7, 0x6

    .line 207
    if-eq v1, v7, :cond_10

    .line 208
    .line 209
    add-int/lit8 v3, v3, 0x1

    .line 210
    .line 211
    goto :goto_0

    .line 212
    :cond_5
    iget-object v11, v0, Lfgj;->c:Ljava/lang/Object;

    .line 213
    .line 214
    iget-object v10, v0, Lfgj;->b:Ljava/lang/Object;

    .line 215
    .line 216
    iget-object v9, v0, Lfgj;->d:Ljava/lang/Object;

    .line 217
    .line 218
    move-object v8, v1

    .line 219
    check-cast v8, Lwiy;

    .line 220
    .line 221
    iget-object v0, v8, Lwiy;->c:Ljava/util/concurrent/Executor;

    .line 222
    .line 223
    new-instance v7, Lfgj;

    .line 224
    .line 225
    const/4 v14, 0x3

    .line 226
    invoke-direct/range {v7 .. v14}, Lfgj;-><init>(Lwiy;Ljava/util/List;Ljava/util/List;Ljava/util/List;JI)V

    .line 227
    .line 228
    .line 229
    invoke-interface {v0, v7}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 230
    .line 231
    .line 232
    return-void

    .line 233
    :cond_6
    iget-object v1, v0, Lfgj;->c:Ljava/lang/Object;

    .line 234
    .line 235
    check-cast v1, Lpp;

    .line 236
    .line 237
    iget-object v1, v1, Lpp;->a:Landroid/hardware/camera2/CameraCaptureSession$CaptureCallback;

    .line 238
    .line 239
    iget-object v2, v0, Lfgj;->e:Ljava/lang/Object;

    .line 240
    .line 241
    iget-object v3, v0, Lfgj;->d:Ljava/lang/Object;

    .line 242
    .line 243
    iget-object v4, v0, Lfgj;->b:Ljava/lang/Object;

    .line 244
    .line 245
    move-object v6, v4

    .line 246
    iget-wide v4, v0, Lfgj;->a:J

    .line 247
    .line 248
    move-object v0, v6

    .line 249
    check-cast v0, Landroid/view/Surface;

    .line 250
    .line 251
    check-cast v3, Landroid/hardware/camera2/CaptureRequest;

    .line 252
    .line 253
    check-cast v2, Landroid/hardware/camera2/CameraCaptureSession;

    .line 254
    .line 255
    move-object/from16 v22, v3

    .line 256
    .line 257
    move-object v3, v0

    .line 258
    move-object v0, v1

    .line 259
    move-object v1, v2

    .line 260
    move-object/from16 v2, v22

    .line 261
    .line 262
    invoke-static/range {v0 .. v5}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/hardware/camera2/CameraCaptureSession$CaptureCallback;Landroid/hardware/camera2/CameraCaptureSession;Landroid/hardware/camera2/CaptureRequest;Landroid/view/Surface;J)V

    .line 263
    .line 264
    .line 265
    return-void

    .line 266
    :cond_7
    iget-object v1, v0, Lfgj;->b:Ljava/lang/Object;

    .line 267
    .line 268
    move-object v5, v1

    .line 269
    check-cast v5, Lvqp;

    .line 270
    .line 271
    iget-object v5, v5, Lvqp;->b:Ljava/lang/Object;

    .line 272
    .line 273
    move-object v6, v5

    .line 274
    check-cast v6, Lfgp;

    .line 275
    .line 276
    iget-object v7, v6, Lfgp;->M:Ljava/util/concurrent/atomic/AtomicLong;

    .line 277
    .line 278
    invoke-virtual {v7}, Ljava/util/concurrent/atomic/AtomicLong;->get()J

    .line 279
    .line 280
    .line 281
    move-result-wide v7

    .line 282
    iget-wide v9, v0, Lfgj;->a:J

    .line 283
    .line 284
    cmp-long v7, v7, v9

    .line 285
    .line 286
    if-eqz v7, :cond_8

    .line 287
    .line 288
    sget-object v0, Lfgp;->a:Lxhg;

    .line 289
    .line 290
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 291
    .line 292
    .line 293
    move-result-object v0

    .line 294
    check-cast v0, Lxhd;

    .line 295
    .line 296
    const/16 v1, 0x210

    .line 297
    .line 298
    const-string v2, "SignboardPopup.java"

    .line 299
    .line 300
    const-string v3, "com/google/android/apps/inputmethod/latin/signboard/SignboardPopup$3"

    .line 301
    .line 302
    const-string v4, "showTranscription"

    .line 303
    .line 304
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 305
    .line 306
    .line 307
    move-result-object v0

    .line 308
    check-cast v0, Lxhd;

    .line 309
    .line 310
    const-string v1, "ignoring out of date results"

    .line 311
    .line 312
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 313
    .line 314
    .line 315
    return-void

    .line 316
    :cond_8
    iget-object v7, v0, Lfgj;->d:Ljava/lang/Object;

    .line 317
    .line 318
    sget-object v8, Lpvy;->b:Lpvy;

    .line 319
    .line 320
    check-cast v7, Lffr;

    .line 321
    .line 322
    invoke-virtual {v7, v8}, Lffr;->A(Lpvy;)V

    .line 323
    .line 324
    .line 325
    invoke-virtual {v6}, Lfgp;->z()Z

    .line 326
    .line 327
    .line 328
    move-result v7

    .line 329
    if-eqz v7, :cond_f

    .line 330
    .line 331
    iget-object v7, v0, Lfgj;->e:Ljava/lang/Object;

    .line 332
    .line 333
    iget-object v0, v0, Lfgj;->c:Ljava/lang/Object;

    .line 334
    .line 335
    iget-object v8, v6, Lfgp;->R:Lfhb;

    .line 336
    .line 337
    new-instance v9, Lfbg;

    .line 338
    .line 339
    const/16 v10, 0x8

    .line 340
    .line 341
    invoke-direct {v9, v1, v10}, Lfbg;-><init>(Ljava/lang/Object;I)V

    .line 342
    .line 343
    .line 344
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 345
    .line 346
    .line 347
    new-instance v1, Lfbg;

    .line 348
    .line 349
    invoke-direct {v1, v5, v2}, Lfbg;-><init>(Ljava/lang/Object;I)V

    .line 350
    .line 351
    .line 352
    sget-object v2, Lfhb;->b:Lomh;

    .line 353
    .line 354
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    .line 355
    .line 356
    .line 357
    move-result-object v2

    .line 358
    check-cast v2, Ljava/lang/Boolean;

    .line 359
    .line 360
    invoke-virtual {v2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 361
    .line 362
    .line 363
    move-result v2

    .line 364
    if-eqz v2, :cond_e

    .line 365
    .line 366
    move-object v2, v0

    .line 367
    check-cast v2, Ljava/lang/String;

    .line 368
    .line 369
    move-object v5, v7

    .line 370
    check-cast v5, Landroid/content/Context;

    .line 371
    .line 372
    const v10, 0x7f140641

    .line 373
    .line 374
    .line 375
    invoke-static {v2, v5, v10}, Lfhb;->e(Ljava/lang/String;Landroid/content/Context;I)Z

    .line 376
    .line 377
    .line 378
    move-result v10

    .line 379
    const v11, 0x7fffffff

    .line 380
    .line 381
    .line 382
    if-eqz v10, :cond_9

    .line 383
    .line 384
    new-instance v0, Lqey;

    .line 385
    .line 386
    const/16 v2, -0x2724

    .line 387
    .line 388
    invoke-direct {v0, v2, v4, v4, v11}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 389
    .line 390
    .line 391
    invoke-static {v0}, Lojj;->f(Lqey;)Lojj;

    .line 392
    .line 393
    .line 394
    move-result-object v0

    .line 395
    invoke-static {v1, v0}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Consumer;Ljava/lang/Object;)V

    .line 396
    .line 397
    .line 398
    goto/16 :goto_1

    .line 399
    .line 400
    :cond_9
    invoke-virtual {v8}, Lfhb;->f()Z

    .line 401
    .line 402
    .line 403
    move-result v10

    .line 404
    if-eqz v10, :cond_a

    .line 405
    .line 406
    invoke-virtual {v8}, Lfhb;->a()I

    .line 407
    .line 408
    .line 409
    move-result v10

    .line 410
    invoke-static {v2, v5, v10}, Lfhb;->e(Ljava/lang/String;Landroid/content/Context;I)Z

    .line 411
    .line 412
    .line 413
    move-result v10

    .line 414
    if-eqz v10, :cond_a

    .line 415
    .line 416
    new-instance v0, Lqey;

    .line 417
    .line 418
    const/16 v2, -0x2722

    .line 419
    .line 420
    invoke-direct {v0, v2, v4, v4, v11}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 421
    .line 422
    .line 423
    invoke-static {v0}, Lojj;->f(Lqey;)Lojj;

    .line 424
    .line 425
    .line 426
    move-result-object v0

    .line 427
    invoke-static {v1, v0}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Consumer;Ljava/lang/Object;)V

    .line 428
    .line 429
    .line 430
    goto/16 :goto_1

    .line 431
    .line 432
    :cond_a
    const v10, 0x7f140d25

    .line 433
    .line 434
    .line 435
    invoke-static {v2, v5, v10}, Lfhb;->e(Ljava/lang/String;Landroid/content/Context;I)Z

    .line 436
    .line 437
    .line 438
    move-result v10

    .line 439
    if-eqz v10, :cond_b

    .line 440
    .line 441
    new-instance v0, Lqey;

    .line 442
    .line 443
    const/16 v2, -0x2795

    .line 444
    .line 445
    invoke-direct {v0, v2, v4, v4, v11}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 446
    .line 447
    .line 448
    invoke-static {v0}, Lojj;->f(Lqey;)Lojj;

    .line 449
    .line 450
    .line 451
    move-result-object v0

    .line 452
    invoke-static {v1, v0}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Consumer;Ljava/lang/Object;)V

    .line 453
    .line 454
    .line 455
    goto/16 :goto_1

    .line 456
    .line 457
    :cond_b
    const v10, 0x7f140d24

    .line 458
    .line 459
    .line 460
    invoke-static {v2, v5, v10}, Lfhb;->e(Ljava/lang/String;Landroid/content/Context;I)Z

    .line 461
    .line 462
    .line 463
    move-result v10

    .line 464
    if-eqz v10, :cond_c

    .line 465
    .line 466
    new-instance v0, Lqey;

    .line 467
    .line 468
    const/16 v2, -0x2797

    .line 469
    .line 470
    invoke-direct {v0, v2, v4, v4, v11}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 471
    .line 472
    .line 473
    invoke-static {v0}, Lojj;->f(Lqey;)Lojj;

    .line 474
    .line 475
    .line 476
    move-result-object v0

    .line 477
    invoke-static {v1, v0}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Consumer;Ljava/lang/Object;)V

    .line 478
    .line 479
    .line 480
    goto :goto_1

    .line 481
    :cond_c
    const v10, 0x7f140d23

    .line 482
    .line 483
    .line 484
    invoke-static {v2, v5, v10}, Lfhb;->e(Ljava/lang/String;Landroid/content/Context;I)Z

    .line 485
    .line 486
    .line 487
    move-result v10

    .line 488
    if-eqz v10, :cond_d

    .line 489
    .line 490
    new-instance v0, Lqey;

    .line 491
    .line 492
    const/16 v2, -0x274c

    .line 493
    .line 494
    invoke-direct {v0, v2, v4, v4, v11}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 495
    .line 496
    .line 497
    invoke-static {v0}, Lojj;->f(Lqey;)Lojj;

    .line 498
    .line 499
    .line 500
    move-result-object v0

    .line 501
    invoke-static {v1, v0}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Consumer;Ljava/lang/Object;)V

    .line 502
    .line 503
    .line 504
    goto :goto_1

    .line 505
    :cond_d
    const v10, 0x7f140d26

    .line 506
    .line 507
    .line 508
    invoke-static {v2, v5, v10}, Lfhb;->e(Ljava/lang/String;Landroid/content/Context;I)Z

    .line 509
    .line 510
    .line 511
    move-result v2

    .line 512
    if-eqz v2, :cond_e

    .line 513
    .line 514
    new-instance v0, Lqey;

    .line 515
    .line 516
    const/16 v2, -0x273d

    .line 517
    .line 518
    invoke-direct {v0, v2, v4, v4, v11}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 519
    .line 520
    .line 521
    invoke-static {v0}, Lojj;->f(Lqey;)Lojj;

    .line 522
    .line 523
    .line 524
    move-result-object v0

    .line 525
    invoke-static {v1, v0}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Consumer;Ljava/lang/Object;)V

    .line 526
    .line 527
    .line 528
    goto :goto_1

    .line 529
    :cond_e
    iget-object v2, v8, Lfhb;->e:Lmbk;

    .line 530
    .line 531
    sget-object v4, Lkzd;->a:Lkzd;

    .line 532
    .line 533
    invoke-virtual {v4}, Laaxe;->n()Laawz;

    .line 534
    .line 535
    .line 536
    move-result-object v4

    .line 537
    invoke-virtual {v4}, Laawz;->O()V

    .line 538
    .line 539
    .line 540
    iget-object v5, v4, Laawz;->b:Laaxe;

    .line 541
    .line 542
    check-cast v5, Lkzd;

    .line 543
    .line 544
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 545
    .line 546
    .line 547
    check-cast v0, Ljava/lang/String;

    .line 548
    .line 549
    iput-object v0, v5, Lkzd;->b:Ljava/lang/String;

    .line 550
    .line 551
    invoke-virtual {v4}, Laawz;->J()Laaxe;

    .line 552
    .line 553
    .line 554
    move-result-object v4

    .line 555
    check-cast v4, Lkzd;

    .line 556
    .line 557
    invoke-virtual {v2, v4}, Lmbk;->l(Lkzd;)Lycb;

    .line 558
    .line 559
    .line 560
    move-result-object v2

    .line 561
    new-instance v4, Lfgz;

    .line 562
    .line 563
    check-cast v7, Landroid/content/Context;

    .line 564
    .line 565
    invoke-direct {v4, v8, v7, v1, v9}, Lfgz;-><init>(Lfhb;Landroid/content/Context;Ljava/util/function/Consumer;Ljava/util/function/Consumer;)V

    .line 566
    .line 567
    .line 568
    sget-object v1, Lyav;->a:Lyav;

    .line 569
    .line 570
    invoke-static {v2, v4, v1}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 571
    .line 572
    .line 573
    invoke-virtual {v6, v0, v3}, Lfgp;->n(Ljava/lang/String;Z)V

    .line 574
    .line 575
    .line 576
    :cond_f
    :goto_1
    iget-object v0, v6, Lfgp;->e:Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;

    .line 577
    .line 578
    if-eqz v0, :cond_10

    .line 579
    .line 580
    invoke-virtual {v0, v3}, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->d(I)V

    .line 581
    .line 582
    .line 583
    :cond_10
    return-void
.end method
