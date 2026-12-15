.class public final Luj;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lti;


# instance fields
.field public final a:Lwn;

.field public final b:Lth;

.field public final c:Lactd;

.field public final d:Lsw;

.field public final e:Lvp;

.field public final f:Lacth;

.field public g:I

.field public final h:Laalt;

.field private final i:Lvk;

.field private final j:Lxs;

.field private final k:Lup;

.field private final l:Lsh;

.field private final m:Lacth;

.field private n:Laae;

.field private final o:Lvql;


# direct methods
.method public constructor <init>(Lvql;Lvk;Lwn;Lxs;Laalt;Lup;Lsh;Lth;Lactd;Lsw;Lvp;)V
    .locals 1

    .line 1
    const-string v0, "configAdapter"

    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v0, "flashControl"

    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v0, "torchControl"

    invoke-static {p3, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v0, "videoUsageControl"

    invoke-static {p4, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v0, "threads"

    invoke-static {p5, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v0, "requestListener"

    invoke-static {p6, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v0, "cameraProperties"

    invoke-static {p8, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v0, "useCaseCameraContext"

    invoke-static {p10, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Luj;->o:Lvql;

    iput-object p2, p0, Luj;->i:Lvk;

    iput-object p3, p0, Luj;->a:Lwn;

    iput-object p4, p0, Luj;->j:Lxs;

    iput-object p5, p0, Luj;->h:Laalt;

    iput-object p6, p0, Luj;->k:Lup;

    iput-object p7, p0, Luj;->l:Lsh;

    iput-object p8, p0, Luj;->b:Lth;

    iput-object p9, p0, Luj;->c:Lactd;

    iput-object p10, p0, Luj;->d:Lsw;

    iput-object p11, p0, Luj;->e:Lvp;

    new-instance p1, Lsu;

    const/4 p2, 0x2

    invoke-direct {p1, p0, p2}, Lsu;-><init>(Ljava/lang/Object;I)V

    new-instance p2, Lacto;

    invoke-direct {p2, p1}, Lacto;-><init>(Lacxh;)V

    iput-object p2, p0, Luj;->m:Lacth;

    new-instance p1, Lsu;

    const/4 p2, 0x3

    invoke-direct {p1, p0, p2}, Lsu;-><init>(Ljava/lang/Object;I)V

    new-instance p2, Lacto;

    invoke-direct {p2, p1}, Lacto;-><init>(Lacxh;)V

    iput-object p2, p0, Luj;->f:Lacth;

    const/4 p1, 0x1

    iput p1, p0, Luj;->g:I

    return-void
.end method

.method public static final q(Lahe;JLacvx;)Ljava/lang/Object;
    .locals 8

    .line 1
    sget-object v0, Ljava/util/concurrent/TimeUnit;->NANOSECONDS:Ljava/util/concurrent/TimeUnit;

    .line 2
    .line 3
    const-wide/32 v0, 0xf4240

    .line 4
    .line 5
    .line 6
    div-long v0, p1, v0

    .line 7
    .line 8
    const-wide/16 v2, 0x1f4

    .line 9
    .line 10
    add-long/2addr v0, v2

    .line 11
    new-instance v2, Lvf;

    .line 12
    .line 13
    const/4 v3, 0x0

    .line 14
    const/4 v7, 0x1

    .line 15
    move-object v4, p0

    .line 16
    move-wide v5, p1

    .line 17
    invoke-direct/range {v2 .. v7}, Lvf;-><init>(Lacvx;Lahe;JI)V

    .line 18
    .line 19
    .line 20
    invoke-static {v0, v1, v2, p3}, Lzyx;->g(JLacxw;Lacvx;)Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    return-object p0
.end method

.method private final r()Z
    .locals 0

    .line 1
    iget-object p0, p0, Luj;->m:Lacth;

    .line 2
    .line 3
    invoke-interface {p0}, Lacth;->a()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Ljava/lang/Boolean;

    .line 8
    .line 9
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
    return p0
.end method

.method private final s(Lahe;JZLacvx;)Ljava/lang/Object;
    .locals 9

    .line 1
    sget-wide v0, Luk;->b:J

    .line 2
    .line 3
    add-long/2addr v0, p2

    .line 4
    sget-object v2, Ljava/util/concurrent/TimeUnit;->NANOSECONDS:Ljava/util/concurrent/TimeUnit;

    .line 5
    .line 6
    const-wide/32 v2, 0xf4240

    .line 7
    .line 8
    .line 9
    div-long/2addr v0, v2

    .line 10
    const-wide/16 v2, 0x1f4

    .line 11
    .line 12
    add-long/2addr v0, v2

    .line 13
    new-instance v2, Lua;

    .line 14
    .line 15
    const/4 v3, 0x0

    .line 16
    move-object v5, p0

    .line 17
    move-object v4, p1

    .line 18
    move-wide v7, p2

    .line 19
    move v6, p4

    .line 20
    invoke-direct/range {v2 .. v8}, Lua;-><init>(Lacvx;Lahe;Luj;ZJ)V

    .line 21
    .line 22
    .line 23
    invoke-static {v0, v1, v2, p5}, Lzyx;->g(JLacxw;Lacvx;)Ljava/lang/Object;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    return-object p0
.end method

.method private final t(Lahe;Ltj;)Lactk;
    .locals 24

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    move-object/from16 v2, p1

    .line 4
    .line 5
    move-object/from16 v3, p2

    .line 6
    .line 7
    const-string v4, "CXCP"

    .line 8
    .line 9
    const/4 v5, 0x3

    .line 10
    invoke-static {v4, v5}, Lamq;->f(Ljava/lang/String;I)Z

    .line 11
    .line 12
    .line 13
    move-result v0

    .line 14
    if-eqz v0, :cond_0

    .line 15
    .line 16
    iget-object v0, v3, Ltj;->a:Ljava/util/List;

    .line 17
    .line 18
    invoke-static {v0}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 19
    .line 20
    .line 21
    :cond_0
    new-instance v6, Ljava/util/ArrayList;

    .line 22
    .line 23
    invoke-direct {v6}, Ljava/util/ArrayList;-><init>()V

    .line 24
    .line 25
    .line 26
    iget-object v0, v3, Ltj;->a:Ljava/util/List;

    .line 27
    .line 28
    new-instance v7, Ljava/util/ArrayList;

    .line 29
    .line 30
    invoke-direct {v7}, Ljava/util/ArrayList;-><init>()V

    .line 31
    .line 32
    .line 33
    invoke-interface {v0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 34
    .line 35
    .line 36
    move-result-object v8

    .line 37
    :goto_0
    invoke-interface {v8}, Ljava/util/Iterator;->hasNext()Z

    .line 38
    .line 39
    .line 40
    move-result v0

    .line 41
    if-eqz v0, :cond_13

    .line 42
    .line 43
    invoke-interface {v8}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 44
    .line 45
    .line 46
    move-result-object v0

    .line 47
    check-cast v0, Laqv;

    .line 48
    .line 49
    new-instance v11, Ladby;

    .line 50
    .line 51
    invoke-direct {v11}, Ladby;-><init>()V

    .line 52
    .line 53
    .line 54
    invoke-interface {v6, v11}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 55
    .line 56
    .line 57
    :try_start_0
    iget-object v12, v1, Luj;->o:Lvql;

    .line 58
    .line 59
    iget v13, v3, Ltj;->b:I

    .line 60
    .line 61
    iget-object v14, v3, Ltj;->c:Laqz;

    .line 62
    .line 63
    new-instance v15, Lud;

    .line 64
    .line 65
    invoke-direct {v15, v11}, Lud;-><init>(Ladby;)V

    .line 66
    .line 67
    .line 68
    invoke-static {v15}, Lzws;->aj(Ljava/lang/Object;)Ljava/util/List;

    .line 69
    .line 70
    .line 71
    move-result-object v15

    .line 72
    const-string v5, "captureConfig"

    .line 73
    .line 74
    invoke-static {v0, v5}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 75
    .line 76
    .line 77
    const-string v5, "sessionConfigOptions"

    .line 78
    .line 79
    invoke-static {v14, v5}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 80
    .line 81
    .line 82
    const-string v5, "additionalListeners"

    .line 83
    .line 84
    invoke-static {v15, v5}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 85
    .line 86
    .line 87
    invoke-virtual {v0}, Laqv;->d()Ljava/util/List;

    .line 88
    .line 89
    .line 90
    move-result-object v5

    .line 91
    const-string v9, "getSurfaces(...)"

    .line 92
    .line 93
    invoke-static {v5, v9}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 94
    .line 95
    .line 96
    invoke-interface {v5}, Ljava/util/Collection;->isEmpty()Z

    .line 97
    .line 98
    .line 99
    move-result v9

    .line 100
    if-nez v9, :cond_10

    .line 101
    .line 102
    new-instance v9, Ljava/util/ArrayList;

    .line 103
    .line 104
    const/16 v10, 0xa

    .line 105
    .line 106
    invoke-static {v5, v10}, Lzws;->aw(Ljava/lang/Iterable;I)I

    .line 107
    .line 108
    .line 109
    move-result v3

    .line 110
    invoke-direct {v9, v3}, Ljava/util/ArrayList;-><init>(I)V

    .line 111
    .line 112
    .line 113
    invoke-interface {v5}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 114
    .line 115
    .line 116
    move-result-object v3

    .line 117
    :goto_1
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 118
    .line 119
    .line 120
    move-result v5

    .line 121
    if-eqz v5, :cond_2

    .line 122
    .line 123
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 124
    .line 125
    .line 126
    move-result-object v5

    .line 127
    check-cast v5, Lard;

    .line 128
    .line 129
    iget-object v10, v12, Lvql;->d:Ljava/lang/Object;

    .line 130
    .line 131
    check-cast v10, Lsw;

    .line 132
    .line 133
    invoke-virtual {v10}, Lsw;->b()Ljava/util/Map;

    .line 134
    .line 135
    .line 136
    move-result-object v10

    .line 137
    invoke-interface {v10, v5}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 138
    .line 139
    .line 140
    move-result-object v10

    .line 141
    if-eqz v10, :cond_1

    .line 142
    .line 143
    check-cast v10, Labm;

    .line 144
    .line 145
    iget v5, v10, Labm;->a:I

    .line 146
    .line 147
    new-instance v10, Labm;

    .line 148
    .line 149
    invoke-direct {v10, v5}, Labm;-><init>(I)V

    .line 150
    .line 151
    .line 152
    invoke-interface {v9, v10}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 153
    .line 154
    .line 155
    goto :goto_1

    .line 156
    :cond_1
    const-string v0, "Attempted to issue a capture with an unrecognized surface: "

    .line 157
    .line 158
    invoke-static {v5}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 159
    .line 160
    .line 161
    invoke-static {v5}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 162
    .line 163
    .line 164
    move-result-object v3

    .line 165
    invoke-virtual {v0, v3}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 166
    .line 167
    .line 168
    move-result-object v0

    .line 169
    new-instance v3, Ljava/lang/IllegalStateException;

    .line 170
    .line 171
    invoke-direct {v3, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 172
    .line 173
    .line 174
    throw v3

    .line 175
    :cond_2
    iget-object v3, v0, Laqv;->e:Laqz;

    .line 176
    .line 177
    const-string v5, "getImplementationOptions(...)"

    .line 178
    .line 179
    invoke-static {v3, v5}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 180
    .line 181
    .line 182
    new-instance v5, Lsx;

    .line 183
    .line 184
    invoke-direct {v5}, Lsx;-><init>()V

    .line 185
    .line 186
    .line 187
    invoke-virtual {v5, v14}, Lsx;->b(Laqz;)V

    .line 188
    .line 189
    .line 190
    invoke-virtual {v5, v3}, Lsx;->b(Laqz;)V

    .line 191
    .line 192
    .line 193
    invoke-virtual {v5}, Lsx;->a()Lsy;

    .line 194
    .line 195
    .line 196
    move-result-object v10

    .line 197
    sget-object v14, Lsy;->l:Laqw;
    :try_end_0
    .catch Ljava/lang/IllegalStateException; {:try_start_0 .. :try_end_0} :catch_1

    .line 198
    .line 199
    move-object/from16 v23, v8

    .line 200
    .line 201
    const/4 v8, 0x0

    .line 202
    :try_start_1
    invoke-static {v10, v14, v8}, Lauh;->E(Lask;Laqw;Ljava/lang/Object;)Ljava/lang/Object;

    .line 203
    .line 204
    .line 205
    move-result-object v10

    .line 206
    check-cast v10, Landroid/hardware/camera2/CameraCaptureSession$CaptureCallback;

    .line 207
    .line 208
    new-instance v14, Lta;

    .line 209
    .line 210
    invoke-direct {v14}, Lta;-><init>()V

    .line 211
    .line 212
    .line 213
    iget-object v8, v0, Laqv;->g:Ljava/util/List;

    .line 214
    .line 215
    move-object/from16 v17, v9

    .line 216
    .line 217
    const-string v9, "getCameraCaptureCallbacks(...)"

    .line 218
    .line 219
    invoke-static {v8, v9}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 220
    .line 221
    .line 222
    invoke-interface {v8}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 223
    .line 224
    .line 225
    move-result-object v8

    .line 226
    :goto_2
    invoke-interface {v8}, Ljava/util/Iterator;->hasNext()Z

    .line 227
    .line 228
    .line 229
    move-result v9

    .line 230
    if-eqz v9, :cond_3

    .line 231
    .line 232
    invoke-interface {v8}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 233
    .line 234
    .line 235
    move-result-object v9

    .line 236
    check-cast v9, Laki;

    .line 237
    .line 238
    invoke-static {v9}, Lacyo;->c(Ljava/lang/Object;)V

    .line 239
    .line 240
    .line 241
    move-object/from16 v18, v8

    .line 242
    .line 243
    iget-object v8, v12, Lvql;->c:Ljava/lang/Object;

    .line 244
    .line 245
    check-cast v8, Laalt;

    .line 246
    .line 247
    iget-object v8, v8, Laalt;->e:Ljava/lang/Object;

    .line 248
    .line 249
    invoke-virtual {v14, v9, v8}, Lta;->p(Laki;Ljava/util/concurrent/Executor;)V

    .line 250
    .line 251
    .line 252
    move-object/from16 v8, v18

    .line 253
    .line 254
    goto :goto_2

    .line 255
    :cond_3
    if-eqz v10, :cond_4

    .line 256
    .line 257
    new-instance v8, Lpp;

    .line 258
    .line 259
    invoke-direct {v8, v10}, Lpp;-><init>(Landroid/hardware/camera2/CameraCaptureSession$CaptureCallback;)V

    .line 260
    .line 261
    .line 262
    iget-object v9, v12, Lvql;->c:Ljava/lang/Object;

    .line 263
    .line 264
    check-cast v9, Laalt;

    .line 265
    .line 266
    iget-object v9, v9, Laalt;->e:Ljava/lang/Object;

    .line 267
    .line 268
    invoke-virtual {v14, v8, v9}, Lta;->p(Laki;Ljava/util/concurrent/Executor;)V

    .line 269
    .line 270
    .line 271
    :cond_4
    sget-object v8, Laqv;->a:Laqw;

    .line 272
    .line 273
    invoke-interface {v3, v8}, Laqz;->v(Laqw;)Z

    .line 274
    .line 275
    .line 276
    move-result v9

    .line 277
    if-eqz v9, :cond_5

    .line 278
    .line 279
    sget-object v9, Landroid/hardware/camera2/CaptureRequest;->JPEG_ORIENTATION:Landroid/hardware/camera2/CaptureRequest$Key;

    .line 280
    .line 281
    const-string v10, "JPEG_ORIENTATION"

    .line 282
    .line 283
    invoke-static {v9, v10}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 284
    .line 285
    .line 286
    invoke-interface {v3, v8}, Laqz;->m(Laqw;)Ljava/lang/Object;

    .line 287
    .line 288
    .line 289
    move-result-object v8

    .line 290
    invoke-static {v8}, Lacyo;->c(Ljava/lang/Object;)V

    .line 291
    .line 292
    .line 293
    invoke-virtual {v5, v9, v8}, Lsx;->c(Landroid/hardware/camera2/CaptureRequest$Key;Ljava/lang/Object;)V

    .line 294
    .line 295
    .line 296
    :cond_5
    sget-object v8, Laqv;->b:Laqw;

    .line 297
    .line 298
    invoke-interface {v3, v8}, Laqz;->v(Laqw;)Z

    .line 299
    .line 300
    .line 301
    move-result v9

    .line 302
    if-eqz v9, :cond_6

    .line 303
    .line 304
    sget-object v9, Landroid/hardware/camera2/CaptureRequest;->JPEG_QUALITY:Landroid/hardware/camera2/CaptureRequest$Key;

    .line 305
    .line 306
    const-string v10, "JPEG_QUALITY"

    .line 307
    .line 308
    invoke-static {v9, v10}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 309
    .line 310
    .line 311
    invoke-interface {v3, v8}, Laqz;->m(Laqw;)Ljava/lang/Object;

    .line 312
    .line 313
    .line 314
    move-result-object v3

    .line 315
    invoke-static {v3}, Lacyo;->c(Ljava/lang/Object;)V

    .line 316
    .line 317
    .line 318
    check-cast v3, Ljava/lang/Number;

    .line 319
    .line 320
    invoke-virtual {v3}, Ljava/lang/Number;->intValue()I

    .line 321
    .line 322
    .line 323
    move-result v3

    .line 324
    int-to-byte v3, v3

    .line 325
    invoke-static {v3}, Ljava/lang/Byte;->valueOf(B)Ljava/lang/Byte;

    .line 326
    .line 327
    .line 328
    move-result-object v3

    .line 329
    invoke-virtual {v5, v9, v3}, Lsx;->c(Landroid/hardware/camera2/CaptureRequest$Key;Ljava/lang/Object;)V

    .line 330
    .line 331
    .line 332
    :cond_6
    iget v3, v0, Laqv;->f:I

    .line 333
    .line 334
    const/4 v8, 0x5

    .line 335
    if-ne v3, v8, :cond_d

    .line 336
    .line 337
    iget-object v3, v12, Lvql;->b:Ljava/lang/Object;

    .line 338
    .line 339
    invoke-interface {v3}, Lqu;->h()Z

    .line 340
    .line 341
    .line 342
    move-result v9

    .line 343
    if-nez v9, :cond_c

    .line 344
    .line 345
    invoke-interface {v3}, Lqu;->g()Z

    .line 346
    .line 347
    .line 348
    move-result v9

    .line 349
    if-nez v9, :cond_c

    .line 350
    .line 351
    invoke-interface {v3}, Lqu;->a()Lamm;

    .line 352
    .line 353
    .line 354
    move-result-object v3
    :try_end_1
    .catch Ljava/lang/IllegalStateException; {:try_start_1 .. :try_end_1} :catch_0

    .line 355
    if-eqz v3, :cond_c

    .line 356
    .line 357
    :try_start_2
    invoke-interface {v3}, Lamm;->e()Lamg;

    .line 358
    .line 359
    .line 360
    move-result-object v9

    .line 361
    invoke-static {v9}, Lauh;->Q(Lamg;)Lapp;

    .line 362
    .line 363
    .line 364
    move-result-object v9

    .line 365
    if-eqz v9, :cond_a

    .line 366
    .line 367
    instance-of v10, v9, Lpv;

    .line 368
    .line 369
    if-eqz v10, :cond_9

    .line 370
    .line 371
    new-instance v10, Lajh;

    .line 372
    .line 373
    invoke-interface {v3}, Lamm;->d()Landroid/media/Image;

    .line 374
    .line 375
    .line 376
    move-result-object v8
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 377
    move-object/from16 v19, v5

    .line 378
    .line 379
    const-string v5, "Required value was null."

    .line 380
    .line 381
    if-eqz v8, :cond_8

    .line 382
    .line 383
    :try_start_3
    invoke-direct {v10, v8}, Lajh;-><init>(Landroid/media/Image;)V

    .line 384
    .line 385
    .line 386
    check-cast v9, Lakd;

    .line 387
    .line 388
    const-class v8, Laad;

    .line 389
    .line 390
    invoke-interface {v9, v8}, Lakd;->k(Ljava/lang/Class;)Ljava/lang/Object;

    .line 391
    .line 392
    .line 393
    move-result-object v8

    .line 394
    if-eqz v8, :cond_7

    .line 395
    .line 396
    check-cast v8, Laad;

    .line 397
    .line 398
    new-instance v5, Laal;

    .line 399
    .line 400
    invoke-direct {v5, v10, v8}, Laal;-><init>(Lajz;Laad;)V

    .line 401
    .line 402
    .line 403
    new-instance v8, Ljava/util/concurrent/atomic/AtomicReference;

    .line 404
    .line 405
    invoke-direct {v8, v3}, Ljava/util/concurrent/atomic/AtomicReference;-><init>(Ljava/lang/Object;)V

    .line 406
    .line 407
    .line 408
    new-instance v9, Lpu;

    .line 409
    .line 410
    invoke-direct {v9, v8}, Lpu;-><init>(Ljava/util/concurrent/atomic/AtomicReference;)V

    .line 411
    .line 412
    .line 413
    goto :goto_3

    .line 414
    :cond_7
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 415
    .line 416
    invoke-direct {v0, v5}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 417
    .line 418
    .line 419
    throw v0

    .line 420
    :cond_8
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 421
    .line 422
    invoke-direct {v0, v5}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 423
    .line 424
    .line 425
    throw v0

    .line 426
    :cond_9
    invoke-virtual {v9}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 427
    .line 428
    .line 429
    move-result-object v0

    .line 430
    new-instance v5, Ljava/lang/StringBuilder;

    .line 431
    .line 432
    invoke-direct {v5}, Ljava/lang/StringBuilder;-><init>()V

    .line 433
    .line 434
    .line 435
    const-string v8, "Unexpected capture result type: "

    .line 436
    .line 437
    invoke-virtual {v5, v8}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 438
    .line 439
    .line 440
    invoke-virtual {v5, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 441
    .line 442
    .line 443
    invoke-virtual {v5}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 444
    .line 445
    .line 446
    move-result-object v0

    .line 447
    new-instance v5, Ljava/lang/IllegalStateException;

    .line 448
    .line 449
    invoke-direct {v5, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 450
    .line 451
    .line 452
    throw v5
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 453
    :cond_a
    move-object/from16 v19, v5

    .line 454
    .line 455
    const/4 v5, 0x0

    .line 456
    const/4 v9, 0x0

    .line 457
    :goto_3
    if-nez v9, :cond_b

    .line 458
    .line 459
    :try_start_4
    invoke-interface {v3}, Lamm;->close()V

    .line 460
    .line 461
    .line 462
    :cond_b
    move-object/from16 v22, v5

    .line 463
    .line 464
    const/4 v3, 0x5

    .line 465
    goto :goto_5

    .line 466
    :catchall_0
    move-exception v0

    .line 467
    invoke-interface {v3}, Lamm;->close()V

    .line 468
    .line 469
    .line 470
    throw v0

    .line 471
    :cond_c
    move-object/from16 v19, v5

    .line 472
    .line 473
    const/4 v3, 0x5

    .line 474
    goto :goto_4

    .line 475
    :cond_d
    move-object/from16 v19, v5

    .line 476
    .line 477
    :goto_4
    const/4 v9, 0x0

    .line 478
    const/16 v22, 0x0

    .line 479
    .line 480
    :goto_5
    if-nez v22, :cond_e

    .line 481
    .line 482
    iget-boolean v3, v12, Lvql;->a:Z

    .line 483
    .line 484
    invoke-static {v0, v13, v3}, Lkz;->o(Laqv;IZ)I

    .line 485
    .line 486
    .line 487
    move-result v3

    .line 488
    :cond_e
    iget-object v5, v12, Lvql;->e:Ljava/lang/Object;

    .line 489
    .line 490
    new-instance v8, Labh;

    .line 491
    .line 492
    invoke-direct {v8, v3}, Labh;-><init>(I)V

    .line 493
    .line 494
    .line 495
    invoke-interface {v5, v8}, Lsd;->a(Labh;)Ljava/util/Map;

    .line 496
    .line 497
    .line 498
    move-result-object v5

    .line 499
    invoke-virtual/range {v19 .. v19}, Lsx;->a()Lsy;

    .line 500
    .line 501
    .line 502
    move-result-object v8

    .line 503
    invoke-static {v8}, La;->bO(Laqz;)Ljava/util/Map;

    .line 504
    .line 505
    .line 506
    move-result-object v8

    .line 507
    invoke-static {v5, v8}, Lzws;->ac(Ljava/util/Map;Ljava/util/Map;)Ljava/util/Map;

    .line 508
    .line 509
    .line 510
    move-result-object v18

    .line 511
    new-instance v5, Lacvd;

    .line 512
    .line 513
    const/16 v8, 0xa

    .line 514
    .line 515
    invoke-direct {v5, v8}, Lacvd;-><init>(I)V

    .line 516
    .line 517
    .line 518
    invoke-interface {v5, v14}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 519
    .line 520
    .line 521
    if-eqz v9, :cond_f

    .line 522
    .line 523
    invoke-interface {v5, v9}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 524
    .line 525
    .line 526
    :cond_f
    invoke-interface {v5, v15}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 527
    .line 528
    .line 529
    invoke-virtual {v5}, Lacvd;->f()Ljava/util/List;

    .line 530
    .line 531
    .line 532
    move-result-object v20

    .line 533
    sget-object v5, Lwl;->a:Laka;

    .line 534
    .line 535
    iget-object v0, v0, Laqv;->h:Latg;

    .line 536
    .line 537
    new-instance v8, Lactk;

    .line 538
    .line 539
    invoke-direct {v8, v5, v0}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 540
    .line 541
    .line 542
    invoke-static {v8}, Lzws;->Z(Lactk;)Ljava/util/Map;

    .line 543
    .line 544
    .line 545
    move-result-object v19

    .line 546
    new-instance v16, Labd;

    .line 547
    .line 548
    new-instance v0, Labh;

    .line 549
    .line 550
    invoke-direct {v0, v3}, Labh;-><init>(I)V

    .line 551
    .line 552
    .line 553
    move-object/from16 v21, v0

    .line 554
    .line 555
    invoke-direct/range {v16 .. v22}, Labd;-><init>(Ljava/util/List;Ljava/util/Map;Ljava/util/Map;Ljava/util/List;Labh;Laal;)V

    .line 556
    .line 557
    .line 558
    move-object/from16 v10, v16

    .line 559
    .line 560
    goto :goto_7

    .line 561
    :cond_10
    move-object/from16 v23, v8

    .line 562
    .line 563
    const-string v3, "Attempted to issue a capture without surfaces using "

    .line 564
    .line 565
    invoke-static {v0}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 566
    .line 567
    .line 568
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 569
    .line 570
    .line 571
    move-result-object v0

    .line 572
    invoke-virtual {v3, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 573
    .line 574
    .line 575
    move-result-object v0

    .line 576
    new-instance v3, Ljava/lang/IllegalStateException;

    .line 577
    .line 578
    invoke-direct {v3, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 579
    .line 580
    .line 581
    throw v3
    :try_end_4
    .catch Ljava/lang/IllegalStateException; {:try_start_4 .. :try_end_4} :catch_0

    .line 582
    :catch_0
    move-exception v0

    .line 583
    goto :goto_6

    .line 584
    :catch_1
    move-exception v0

    .line 585
    move-object/from16 v23, v8

    .line 586
    .line 587
    :goto_6
    const/4 v3, 0x4

    .line 588
    invoke-static {v4, v3}, Lamq;->f(Ljava/lang/String;I)Z

    .line 589
    .line 590
    .line 591
    move-result v3

    .line 592
    if-eqz v3, :cond_11

    .line 593
    .line 594
    const-string v3, "CapturePipeline#submitRequestInternal: configAdapter.mapToRequest failed!"

    .line 595
    .line 596
    invoke-static {v4, v3, v0}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 597
    .line 598
    .line 599
    :cond_11
    new-instance v3, Lamf;

    .line 600
    .line 601
    invoke-virtual {v0}, Ljava/lang/IllegalStateException;->getMessage()Ljava/lang/String;

    .line 602
    .line 603
    .line 604
    move-result-object v5

    .line 605
    invoke-static {v5}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 606
    .line 607
    .line 608
    move-result-object v5

    .line 609
    const-string v8, "Capture request failed with reason "

    .line 610
    .line 611
    invoke-virtual {v8, v5}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 612
    .line 613
    .line 614
    move-result-object v5

    .line 615
    const/4 v8, 0x2

    .line 616
    invoke-direct {v3, v8, v5, v0}, Lamf;-><init>(ILjava/lang/String;Ljava/lang/Throwable;)V

    .line 617
    .line 618
    .line 619
    invoke-virtual {v11, v3}, Ladby;->c(Ljava/lang/Throwable;)Z

    .line 620
    .line 621
    .line 622
    const/4 v10, 0x0

    .line 623
    :goto_7
    if-eqz v10, :cond_12

    .line 624
    .line 625
    invoke-interface {v7, v10}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 626
    .line 627
    .line 628
    :cond_12
    move-object/from16 v3, p2

    .line 629
    .line 630
    move-object/from16 v8, v23

    .line 631
    .line 632
    goto/16 :goto_0

    .line 633
    .line 634
    :cond_13
    invoke-interface {v7}, Ljava/util/List;->isEmpty()Z

    .line 635
    .line 636
    .line 637
    move-result v0

    .line 638
    if-eqz v0, :cond_14

    .line 639
    .line 640
    new-instance v0, Lactk;

    .line 641
    .line 642
    sget-object v1, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 643
    .line 644
    invoke-direct {v0, v6, v1}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 645
    .line 646
    .line 647
    return-object v0

    .line 648
    :cond_14
    iget-object v0, v1, Luj;->b:Lth;

    .line 649
    .line 650
    iget-object v1, v1, Luj;->d:Lsw;

    .line 651
    .line 652
    invoke-interface {v0}, Lth;->b()Ljava/lang/String;

    .line 653
    .line 654
    .line 655
    move-result-object v0

    .line 656
    invoke-virtual {v1}, Lsw;->b()Ljava/util/Map;

    .line 657
    .line 658
    .line 659
    move-result-object v1

    .line 660
    invoke-interface {v1}, Ljava/util/Map;->size()I

    .line 661
    .line 662
    .line 663
    move-result v1

    .line 664
    sget-object v3, Lro;->a:Lya;

    .line 665
    .line 666
    const-class v3, Landroidx/camera/camera2/compat/quirk/StillCaptureFlashStopRepeatingQuirk;

    .line 667
    .line 668
    invoke-static {v3}, Lro;->a(Ljava/lang/Class;)Lase;

    .line 669
    .line 670
    .line 671
    move-result-object v3

    .line 672
    check-cast v3, Landroidx/camera/camera2/compat/quirk/StillCaptureFlashStopRepeatingQuirk;

    .line 673
    .line 674
    const/4 v5, 0x0

    .line 675
    if-eqz v3, :cond_1e

    .line 676
    .line 677
    invoke-interface {v7}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 678
    .line 679
    .line 680
    move-result-object v3

    .line 681
    move v8, v5

    .line 682
    move v9, v8

    .line 683
    move v10, v9

    .line 684
    :goto_8
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 685
    .line 686
    .line 687
    move-result v11

    .line 688
    const/4 v12, 0x1

    .line 689
    if-eqz v11, :cond_1b

    .line 690
    .line 691
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 692
    .line 693
    .line 694
    move-result-object v11

    .line 695
    check-cast v11, Labd;

    .line 696
    .line 697
    iget-object v13, v11, Labd;->e:Labh;

    .line 698
    .line 699
    if-eqz v13, :cond_15

    .line 700
    .line 701
    iget v13, v13, Labh;->a:I

    .line 702
    .line 703
    const/4 v14, 0x2

    .line 704
    if-ne v13, v14, :cond_15

    .line 705
    .line 706
    move v8, v12

    .line 707
    :cond_15
    sget-object v13, Landroid/hardware/camera2/CaptureRequest;->CONTROL_AE_MODE:Landroid/hardware/camera2/CaptureRequest$Key;

    .line 708
    .line 709
    const-string v14, "CONTROL_AE_MODE"

    .line 710
    .line 711
    invoke-static {v13, v14}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 712
    .line 713
    .line 714
    invoke-virtual {v11, v13}, Labd;->a(Landroid/hardware/camera2/CaptureRequest$Key;)Ljava/lang/Object;

    .line 715
    .line 716
    .line 717
    move-result-object v13

    .line 718
    check-cast v13, Ljava/lang/Integer;

    .line 719
    .line 720
    if-eqz v13, :cond_17

    .line 721
    .line 722
    invoke-virtual {v13}, Ljava/lang/Integer;->intValue()I

    .line 723
    .line 724
    .line 725
    move-result v14

    .line 726
    const/4 v15, 0x2

    .line 727
    if-eq v14, v15, :cond_16

    .line 728
    .line 729
    invoke-virtual {v13}, Ljava/lang/Integer;->intValue()I

    .line 730
    .line 731
    .line 732
    move-result v13

    .line 733
    const/4 v14, 0x3

    .line 734
    if-ne v13, v14, :cond_17

    .line 735
    .line 736
    :cond_16
    move v9, v12

    .line 737
    :cond_17
    sget-object v13, Landroid/hardware/camera2/CaptureRequest;->SCALER_CROP_REGION:Landroid/hardware/camera2/CaptureRequest$Key;

    .line 738
    .line 739
    const-string v14, "SCALER_CROP_REGION"

    .line 740
    .line 741
    invoke-static {v13, v14}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 742
    .line 743
    .line 744
    invoke-virtual {v11, v13}, Labd;->a(Landroid/hardware/camera2/CaptureRequest$Key;)Ljava/lang/Object;

    .line 745
    .line 746
    .line 747
    move-result-object v13

    .line 748
    if-nez v13, :cond_19

    .line 749
    .line 750
    sget v13, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 751
    .line 752
    const/16 v14, 0x1e

    .line 753
    .line 754
    if-lt v13, v14, :cond_1a

    .line 755
    .line 756
    invoke-static {}, Lqy$$ExternalSyntheticApiModelOutline0;->m()Landroid/hardware/camera2/CaptureRequest$Key;

    .line 757
    .line 758
    .line 759
    move-result-object v13

    .line 760
    const-string v14, "CONTROL_ZOOM_RATIO"

    .line 761
    .line 762
    invoke-static {v13, v14}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 763
    .line 764
    .line 765
    invoke-virtual {v11, v13}, Labd;->a(Landroid/hardware/camera2/CaptureRequest$Key;)Ljava/lang/Object;

    .line 766
    .line 767
    .line 768
    move-result-object v11

    .line 769
    check-cast v11, Ljava/lang/Float;

    .line 770
    .line 771
    const/high16 v13, 0x3f800000    # 1.0f

    .line 772
    .line 773
    if-eqz v11, :cond_18

    .line 774
    .line 775
    invoke-virtual {v11}, Ljava/lang/Float;->floatValue()F

    .line 776
    .line 777
    .line 778
    move-result v11

    .line 779
    goto :goto_9

    .line 780
    :cond_18
    move v11, v13

    .line 781
    :goto_9
    cmpl-float v11, v11, v13

    .line 782
    .line 783
    if-lez v11, :cond_1a

    .line 784
    .line 785
    :cond_19
    move v10, v12

    .line 786
    :cond_1a
    goto :goto_8

    .line 787
    :cond_1b
    if-eqz v8, :cond_1e

    .line 788
    .line 789
    invoke-static {}, La;->bX()Z

    .line 790
    .line 791
    .line 792
    move-result v3

    .line 793
    if-eqz v3, :cond_1c

    .line 794
    .line 795
    if-nez v9, :cond_1d

    .line 796
    .line 797
    :cond_1c
    invoke-static {}, La;->bW()Z

    .line 798
    .line 799
    .line 800
    move-result v3

    .line 801
    if-eqz v3, :cond_1e

    .line 802
    .line 803
    const-string v3, "1"

    .line 804
    .line 805
    invoke-static {v0, v3}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 806
    .line 807
    .line 808
    move-result v0

    .line 809
    if-eqz v0, :cond_1e

    .line 810
    .line 811
    const/4 v14, 0x2

    .line 812
    if-le v1, v14, :cond_1e

    .line 813
    .line 814
    if-eqz v10, :cond_1e

    .line 815
    .line 816
    :cond_1d
    move v5, v12

    .line 817
    :cond_1e
    if-eqz v5, :cond_1f

    .line 818
    .line 819
    invoke-virtual {v2}, Lahe;->d()V

    .line 820
    .line 821
    .line 822
    :cond_1f
    const/4 v14, 0x3

    .line 823
    invoke-static {v4, v14}, Lamq;->f(Ljava/lang/String;I)Z

    .line 824
    .line 825
    .line 826
    move-result v0

    .line 827
    if-eqz v0, :cond_20

    .line 828
    .line 829
    invoke-virtual {v7}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 830
    .line 831
    .line 832
    :cond_20
    iget-object v0, v2, Lahe;->b:Lagy;

    .line 833
    .line 834
    invoke-interface {v0}, Lagy;->a()Z

    .line 835
    .line 836
    .line 837
    move-result v0

    .line 838
    if-nez v0, :cond_26

    .line 839
    .line 840
    invoke-interface {v7}, Ljava/util/Collection;->isEmpty()Z

    .line 841
    .line 842
    .line 843
    move-result v0

    .line 844
    if-nez v0, :cond_25

    .line 845
    .line 846
    iget-object v0, v2, Lahe;->d:Lahy;

    .line 847
    .line 848
    invoke-interface {v7}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 849
    .line 850
    .line 851
    move-result-object v1

    .line 852
    :goto_a
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 853
    .line 854
    .line 855
    move-result v2

    .line 856
    if-eqz v2, :cond_22

    .line 857
    .line 858
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 859
    .line 860
    .line 861
    move-result-object v2

    .line 862
    move-object v3, v2

    .line 863
    check-cast v3, Labd;

    .line 864
    .line 865
    iget-object v3, v3, Labd;->f:Laal;

    .line 866
    .line 867
    if-eqz v3, :cond_21

    .line 868
    .line 869
    move-object v10, v2

    .line 870
    goto :goto_b

    .line 871
    :cond_21
    goto :goto_a

    .line 872
    :cond_22
    const/4 v10, 0x0

    .line 873
    :goto_b
    check-cast v10, Labd;

    .line 874
    .line 875
    if-eqz v10, :cond_23

    .line 876
    .line 877
    iget-object v1, v0, Lahy;->a:Lzb;

    .line 878
    .line 879
    iget-object v1, v1, Lzb;->d:Ljava/util/List;

    .line 880
    .line 881
    if-nez v1, :cond_23

    .line 882
    .line 883
    new-instance v1, Ljava/lang/StringBuilder;

    .line 884
    .line 885
    const-string v2, "Cannot submit "

    .line 886
    .line 887
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 888
    .line 889
    .line 890
    invoke-virtual {v1, v10}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 891
    .line 892
    .line 893
    const-string v2, " with input request "

    .line 894
    .line 895
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 896
    .line 897
    .line 898
    iget-object v2, v10, Labd;->f:Laal;

    .line 899
    .line 900
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 901
    .line 902
    .line 903
    const-string v2, " to "

    .line 904
    .line 905
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 906
    .line 907
    .line 908
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 909
    .line 910
    .line 911
    const-string v0, " because CameraGraph was not configured to support reprocessing"

    .line 912
    .line 913
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 914
    .line 915
    .line 916
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 917
    .line 918
    .line 919
    move-result-object v0

    .line 920
    new-instance v1, Ljava/lang/IllegalStateException;

    .line 921
    .line 922
    invoke-direct {v1, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 923
    .line 924
    .line 925
    throw v1

    .line 926
    :cond_23
    iget-object v0, v0, Lahy;->b:Lahw;

    .line 927
    .line 928
    iget-object v1, v0, Lahw;->l:Lmbk;

    .line 929
    .line 930
    new-instance v2, Lahk;

    .line 931
    .line 932
    invoke-direct {v2, v7}, Lahk;-><init>(Ljava/util/List;)V

    .line 933
    .line 934
    .line 935
    invoke-virtual {v1, v2}, Lmbk;->w(Ljava/lang/Object;)Z

    .line 936
    .line 937
    .line 938
    move-result v1

    .line 939
    if-nez v1, :cond_24

    .line 940
    .line 941
    invoke-virtual {v0, v7}, Lahw;->d(Ljava/util/List;)V

    .line 942
    .line 943
    .line 944
    :cond_24
    new-instance v0, Lactk;

    .line 945
    .line 946
    invoke-static {v5}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 947
    .line 948
    .line 949
    move-result-object v1

    .line 950
    invoke-direct {v0, v6, v1}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 951
    .line 952
    .line 953
    return-object v0

    .line 954
    :cond_25
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 955
    .line 956
    const-string v1, "Cannot call submit with an empty list of Requests!"

    .line 957
    .line 958
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 959
    .line 960
    .line 961
    throw v0

    .line 962
    :cond_26
    const-string v0, "Cannot call submit on "

    .line 963
    .line 964
    const-string v1, " after close."

    .line 965
    .line 966
    invoke-static {v2, v0, v1}, La;->ce(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 967
    .line 968
    .line 969
    move-result-object v0

    .line 970
    new-instance v1, Ljava/lang/IllegalStateException;

    .line 971
    .line 972
    invoke-direct {v1, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 973
    .line 974
    .line 975
    throw v1
.end method


# virtual methods
.method public final a(Ljava/util/List;ILaqz;IIILacvx;)Ljava/lang/Object;
    .locals 9

    .line 1
    const/4 v7, 0x0

    .line 2
    move-object v0, p0

    .line 3
    move-object v1, p1

    .line 4
    move v2, p2

    .line 5
    move-object v3, p3

    .line 6
    move v4, p4

    .line 7
    move v5, p5

    .line 8
    move v6, p6

    .line 9
    move-object/from16 v8, p7

    .line 10
    .line 11
    invoke-virtual/range {v0 .. v8}, Luj;->k(Ljava/util/List;ILaqz;IIIZLacvx;)Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    return-object p0
.end method

.method public final b(I)V
    .locals 0

    .line 1
    iput p1, p0, Luj;->g:I

    .line 2
    .line 3
    return-void
.end method

.method public final c(II)Ljava/lang/Object;
    .locals 1

    .line 1
    new-instance v0, Ltr;

    .line 2
    .line 3
    invoke-direct {v0, p0, p1, p2}, Ltr;-><init>(Luj;II)V

    .line 4
    .line 5
    .line 6
    return-object v0
.end method

.method public final d(Ltj;JILjava/util/List;ZZLacvx;)Ljava/lang/Object;
    .locals 23

    move-object/from16 v0, p0

    move-object/from16 v1, p1

    move/from16 v2, p4

    move/from16 v3, p6

    move/from16 v4, p7

    move-object/from16 v5, p8

    instance-of v6, v5, Ltl;

    if-eqz v6, :cond_0

    move-object v6, v5

    check-cast v6, Ltl;

    .line 1
    iget v7, v6, Ltl;->j:I

    const/high16 v8, -0x80000000

    and-int v9, v7, v8

    if-eqz v9, :cond_0

    sub-int/2addr v7, v8

    iput v7, v6, Ltl;->j:I

    goto :goto_0

    .line 2
    :cond_0
    new-instance v6, Ltl;

    invoke-direct {v6, v0, v5}, Ltl;-><init>(Luj;Lacvx;)V

    .line 3
    :goto_0
    iget-object v5, v6, Ltl;->h:Ljava/lang/Object;

    sget-object v7, Lacwf;->a:Lacwf;

    iget v8, v6, Ltl;->j:I

    const/4 v9, 0x5

    const/4 v10, 0x2

    const/4 v12, 0x4

    const/4 v13, 0x1

    const-string v14, "CXCP"

    const/4 v15, 0x3

    if-eqz v8, :cond_6

    if-eq v8, v13, :cond_5

    if-eq v8, v10, :cond_4

    if-eq v8, v15, :cond_3

    if-eq v8, v12, :cond_2

    if-ne v8, v9, :cond_1

    .line 4
    iget-object v1, v6, Ltl;->p:Lahe;

    .line 5
    :try_start_0
    invoke-static {v5}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_4

    move-object v0, v14

    move v7, v15

    goto/16 :goto_b

    .line 6
    :cond_1
    new-instance v0, Ljava/lang/IllegalStateException;

    const-string v1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 7
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    throw v0

    :cond_2
    iget-boolean v0, v6, Ltl;->g:Z

    iget v1, v6, Ltl;->d:I

    iget-boolean v2, v6, Ltl;->f:Z

    iget-boolean v3, v6, Ltl;->e:Z

    iget v4, v6, Ltl;->c:I

    iget-wide v9, v6, Ltl;->b:J

    iget-object v8, v6, Ltl;->p:Lahe;

    iget-object v12, v6, Ltl;->o:Lahe;

    iget-object v11, v6, Ltl;->n:Ltm;

    iget-object v13, v6, Ltl;->m:Ltj;

    iget-object v15, v6, Ltl;->a:Ljava/lang/Object;

    move/from16 p0, v0

    iget-object v0, v6, Ltl;->l:Luj;

    :try_start_1
    invoke-static {v5}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_5

    move-object v5, v14

    move v14, v4

    move v4, v3

    move v3, v1

    move-object v1, v7

    move/from16 v7, p0

    move-object/from16 p0, v0

    goto/16 :goto_8

    :cond_3
    iget-boolean v1, v6, Ltl;->g:Z

    iget v2, v6, Ltl;->d:I

    iget-boolean v3, v6, Ltl;->f:Z

    iget-boolean v4, v6, Ltl;->e:Z

    iget v8, v6, Ltl;->c:I

    iget-wide v9, v6, Ltl;->b:J

    iget-object v11, v6, Ltl;->q:Lahe;

    iget-object v12, v6, Ltl;->p:Lahe;

    iget-object v13, v6, Ltl;->o:Lahe;

    iget-object v15, v6, Ltl;->n:Ltm;

    move/from16 p1, v1

    iget-object v1, v6, Ltl;->m:Ltj;

    move-object/from16 p2, v1

    iget-object v1, v6, Ltl;->a:Ljava/lang/Object;

    move-object/from16 p3, v1

    iget-object v1, v6, Ltl;->l:Luj;

    move-object/from16 p4, v1

    iget-object v1, v6, Ltl;->k:Ltj;

    :try_start_2
    invoke-static {v5}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    move-object/from16 v5, p4

    move v0, v2

    move-object/from16 v18, v14

    move-object/from16 v16, v15

    move/from16 v2, p1

    move-object v15, v11

    move-object v14, v13

    move-object/from16 v13, p2

    move-wide/from16 v20, v9

    move-object/from16 v10, p3

    move-object v9, v12

    move-wide/from16 v11, v20

    goto/16 :goto_4

    :catchall_0
    move-exception v0

    move-object v1, v0

    move-object v8, v12

    goto/16 :goto_f

    .line 8
    :cond_4
    iget-object v0, v6, Ltl;->o:Lahe;

    .line 9
    check-cast v0, Ljava/util/concurrent/CancellationException;

    invoke-static {v5}, Lacsp;->P(Ljava/lang/Object;)V

    move-object v0, v14

    const/4 v1, 0x0

    goto/16 :goto_14

    :cond_5
    iget-boolean v1, v6, Ltl;->g:Z

    iget v2, v6, Ltl;->d:I

    iget-boolean v3, v6, Ltl;->f:Z

    iget-boolean v4, v6, Ltl;->e:Z

    iget v8, v6, Ltl;->c:I

    iget-wide v11, v6, Ltl;->b:J

    iget-object v9, v6, Ltl;->n:Ltm;

    iget-object v13, v6, Ltl;->m:Ltj;

    iget-object v15, v6, Ltl;->a:Ljava/lang/Object;

    iget-object v10, v6, Ltl;->l:Luj;

    move/from16 p1, v1

    iget-object v1, v6, Ltl;->k:Ltj;

    :try_start_3
    invoke-static {v5}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_3
    .catch Ljava/util/concurrent/CancellationException; {:try_start_3 .. :try_end_3} :catch_0

    move/from16 v20, v2

    move/from16 v2, p1

    move/from16 p1, v20

    move/from16 v20, v4

    move v4, v3

    move/from16 v3, v20

    move-object/from16 v20, v15

    move-object v15, v5

    move-object v5, v10

    move-object/from16 v10, v20

    goto/16 :goto_2

    :catch_0
    move v0, v4

    move v4, v3

    move v3, v0

    move v5, v2

    move-object v0, v14

    move-object v10, v15

    const/4 v1, 0x4

    const/4 v14, 0x1

    move/from16 v2, p1

    goto/16 :goto_13

    :cond_6
    invoke-static {v5}, Lacsp;->P(Ljava/lang/Object;)V

    const/4 v5, 0x3

    .line 10
    invoke-static {v14, v5}, Lamq;->f(Ljava/lang/String;I)Z

    if-eqz v3, :cond_7

    iget-object v5, v0, Luj;->e:Lvp;

    if-eqz v5, :cond_7

    iget-boolean v5, v5, Lvp;->d:Z

    const/4 v8, 0x1

    if-ne v5, v8, :cond_7

    const/4 v5, 0x1

    goto :goto_1

    :cond_7
    const/4 v5, 0x0

    :goto_1
    new-instance v9, Ltm;

    const/4 v8, 0x0

    .line 11
    invoke-direct {v9, v2, v5, v0, v8}, Ltm;-><init>(IZLuj;Lacvx;)V

    const/4 v8, 0x3

    .line 12
    invoke-static {v14, v8}, Lamq;->f(Ljava/lang/String;I)Z

    move-result v10

    if-eqz v10, :cond_8

    .line 13
    invoke-static/range {p5 .. p5}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    :cond_8
    :try_start_4
    iget-object v8, v0, Luj;->d:Lsw;

    iput-object v1, v6, Ltl;->k:Ltj;

    iput-object v0, v6, Ltl;->l:Luj;
    :try_end_4
    .catch Ljava/util/concurrent/CancellationException; {:try_start_4 .. :try_end_4} :catch_4

    move-object/from16 v10, p5

    :try_start_5
    iput-object v10, v6, Ltl;->a:Ljava/lang/Object;

    iput-object v1, v6, Ltl;->m:Ltj;

    iput-object v9, v6, Ltl;->n:Ltm;
    :try_end_5
    .catch Ljava/util/concurrent/CancellationException; {:try_start_5 .. :try_end_5} :catch_3

    move-wide/from16 v11, p2

    :try_start_6
    iput-wide v11, v6, Ltl;->b:J

    iput v2, v6, Ltl;->c:I

    iput-boolean v3, v6, Ltl;->e:Z

    iput-boolean v4, v6, Ltl;->f:Z

    iput v5, v6, Ltl;->d:I

    iput-boolean v4, v6, Ltl;->g:Z
    :try_end_6
    .catch Ljava/util/concurrent/CancellationException; {:try_start_6 .. :try_end_6} :catch_5

    const/4 v13, 0x1

    :try_start_7
    iput v13, v6, Ltl;->j:I
    :try_end_7
    .catch Ljava/util/concurrent/CancellationException; {:try_start_7 .. :try_end_7} :catch_2

    .line 14
    :try_start_8
    invoke-virtual {v8, v6}, Lsw;->a(Lacvx;)Ljava/lang/Object;

    move-result-object v8
    :try_end_8
    .catch Ljava/util/concurrent/CancellationException; {:try_start_8 .. :try_end_8} :catch_5

    if-eq v8, v7, :cond_1a

    move-object v13, v1

    move/from16 p1, v5

    move-object v15, v8

    move-object v5, v0

    move v8, v2

    move v2, v4

    .line 15
    :goto_2
    :try_start_9
    check-cast v15, Lahe;
    :try_end_9
    .catch Ljava/util/concurrent/CancellationException; {:try_start_9 .. :try_end_9} :catch_1

    move-object/from16 v17, v7

    :try_start_a
    sget-object v7, Ltk;->a:Ltk;

    .line 16
    invoke-interface {v10, v7}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    move-result v7

    if-eqz v7, :cond_d

    const/4 v7, 0x3

    .line 17
    invoke-static {v14, v7}, Lamq;->f(Ljava/lang/String;I)Z

    if-eqz p1, :cond_c

    .line 18
    invoke-static {v14, v7}, Lamq;->f(Ljava/lang/String;I)Z

    iget-object v7, v0, Luj;->e:Lvp;

    if-eqz v7, :cond_a

    move-object/from16 v18, v14

    iget-object v14, v0, Luj;->d:Lsw;

    iget-boolean v14, v14, Lsw;->e:Z

    const/4 v0, 0x1

    if-eq v0, v14, :cond_9

    move-object v0, v15

    goto :goto_3

    :cond_9
    const/4 v0, 0x0

    .line 19
    :goto_3
    invoke-virtual {v7, v0}, Lvp;->h(Lahe;)Ladco;

    move-result-object v0

    iput-object v1, v6, Ltl;->k:Ltj;

    iput-object v5, v6, Ltl;->l:Luj;

    iput-object v10, v6, Ltl;->a:Ljava/lang/Object;

    iput-object v13, v6, Ltl;->m:Ltj;

    iput-object v9, v6, Ltl;->n:Ltm;

    iput-object v15, v6, Ltl;->o:Lahe;

    iput-object v15, v6, Ltl;->p:Lahe;

    iput-object v15, v6, Ltl;->q:Lahe;

    iput-wide v11, v6, Ltl;->b:J

    iput v8, v6, Ltl;->c:I

    iput-boolean v3, v6, Ltl;->e:Z

    iput-boolean v4, v6, Ltl;->f:Z

    const/4 v7, 0x1

    iput v7, v6, Ltl;->d:I

    iput-boolean v2, v6, Ltl;->g:Z

    const/4 v7, 0x3

    iput v7, v6, Ltl;->j:I

    .line 20
    invoke-interface {v0, v6}, Ladco;->o(Lacvx;)Ljava/lang/Object;

    move-result-object v0
    :try_end_a
    .catchall {:try_start_a .. :try_end_a} :catchall_6

    move-object/from16 v7, v17

    if-eq v0, v7, :cond_1a

    move v0, v4

    move v4, v3

    move v3, v0

    move/from16 v0, p1

    move-object/from16 v16, v9

    move-object v9, v15

    move-object v14, v9

    :goto_4
    move/from16 p1, v4

    move v4, v3

    move/from16 v3, p1

    move-object/from16 p1, v15

    move-object v15, v14

    move-object/from16 v14, p1

    move/from16 p1, v0

    move-object/from16 v0, v18

    goto :goto_5

    :cond_a
    move-object/from16 v7, v17

    move-object/from16 v16, v9

    move-object v0, v14

    move-object v9, v15

    move-object v14, v9

    :goto_5
    move/from16 p2, v2

    const/4 v2, 0x3

    .line 21
    :try_start_b
    invoke-static {v0, v2}, Lamq;->f(Ljava/lang/String;I)Z

    if-eqz v1, :cond_b

    move-object/from16 v2, p0

    iget-object v2, v2, Luj;->e:Lvp;

    .line 22
    invoke-virtual {v2}, Lvp;->c()I

    move-result v2

    move/from16 p3, v3

    new-instance v3, Lsx;

    .line 23
    invoke-direct {v3}, Lsx;-><init>()V

    move/from16 p4, v4

    iget-object v4, v1, Ltj;->c:Laqz;

    .line 24
    invoke-virtual {v3, v4}, Lsx;->b(Laqz;)V

    .line 25
    sget-object v4, Landroid/hardware/camera2/CaptureRequest;->CONTROL_AE_MODE:Landroid/hardware/camera2/CaptureRequest$Key;

    move-object/from16 p5, v5

    const-string v5, "CONTROL_AE_MODE"

    invoke-static {v4, v5}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    new-instance v5, Ljava/lang/Integer;

    .line 26
    invoke-direct {v5, v2}, Ljava/lang/Integer;-><init>(I)V

    .line 27
    invoke-virtual {v3, v4, v5}, Lsx;->c(Landroid/hardware/camera2/CaptureRequest$Key;Ljava/lang/Object;)V

    .line 28
    invoke-virtual {v3}, Lsx;->a()Lsy;

    move-result-object v2

    iput-object v2, v1, Ltj;->c:Laqz;
    :try_end_b
    .catchall {:try_start_b .. :try_end_b} :catchall_1

    goto :goto_6

    :cond_b
    move/from16 p3, v3

    move/from16 p4, v4

    move-object/from16 p5, v5

    :goto_6
    move/from16 v2, p2

    move/from16 v4, p4

    move-object/from16 v5, p5

    move/from16 p2, v8

    move-object v1, v9

    move-object v9, v10

    move-object/from16 v10, v16

    move/from16 v8, p3

    move/from16 v3, p1

    move-wide/from16 p4, v11

    const/4 v11, 0x3

    goto :goto_7

    :catchall_1
    move-exception v0

    move-object v1, v0

    move-object v8, v9

    goto/16 :goto_f

    :cond_c
    move-object v0, v14

    move-object/from16 v7, v17

    move-object/from16 p2, v10

    move-object v10, v9

    move-object/from16 v9, p2

    move/from16 p2, v8

    move-object v1, v15

    move-object v14, v1

    move v8, v3

    move-wide/from16 p4, v11

    const/4 v11, 0x3

    move/from16 v3, p1

    .line 29
    :goto_7
    :try_start_c
    invoke-static {v0, v11}, Lamq;->f(Ljava/lang/String;I)Z

    sget-object v11, Ljava/util/concurrent/TimeUnit;->NANOSECONDS:Ljava/util/concurrent/TimeUnit;

    const-wide/32 v11, 0xf4240

    .line 30
    div-long v11, p4, v11

    const-wide/16 v16, 0x1f4

    add-long v11, v11, v16

    new-instance v16, Lug;

    const/16 v17, 0x1

    const/16 v18, 0x0

    const/16 v19, 0x0

    move-object/from16 p3, v14

    move-object/from16 p0, v16

    move/from16 p6, v17

    move-object/from16 p7, v18

    move-object/from16 p1, v19

    invoke-direct/range {p0 .. p7}, Lug;-><init>(Lacvx;ILahe;JI[B)V

    move/from16 v14, p2

    move-object/from16 v18, v0

    move-object/from16 v0, p0

    move-wide/from16 p0, v11

    move-wide/from16 v11, p4

    move-object/from16 v17, v7

    const/4 v7, 0x0

    iput-object v7, v6, Ltl;->k:Ltj;

    iput-object v5, v6, Ltl;->l:Luj;

    iput-object v9, v6, Ltl;->a:Ljava/lang/Object;

    iput-object v13, v6, Ltl;->m:Ltj;

    iput-object v10, v6, Ltl;->n:Ltm;

    iput-object v15, v6, Ltl;->o:Lahe;

    iput-object v1, v6, Ltl;->p:Lahe;

    const/4 v7, 0x0

    iput-object v7, v6, Ltl;->q:Lahe;

    iput-wide v11, v6, Ltl;->b:J

    iput v14, v6, Ltl;->c:I

    iput-boolean v8, v6, Ltl;->e:Z

    iput-boolean v4, v6, Ltl;->f:Z

    iput v3, v6, Ltl;->d:I

    iput-boolean v2, v6, Ltl;->g:Z

    const/4 v7, 0x4

    iput v7, v6, Ltl;->j:I
    :try_end_c
    .catchall {:try_start_c .. :try_end_c} :catchall_3

    move-object/from16 v16, v1

    move v7, v2

    move-wide/from16 v1, p0

    :try_start_d
    invoke-static {v1, v2, v0, v6}, Lzyx;->g(JLacxw;Lacvx;)Ljava/lang/Object;

    move-result-object v0
    :try_end_d
    .catchall {:try_start_d .. :try_end_d} :catchall_2

    move-object/from16 v1, v17

    if-eq v0, v1, :cond_f

    move v2, v4

    move-object/from16 p0, v5

    move v4, v8

    move-object/from16 v8, v16

    move-object/from16 v5, v18

    move-object/from16 v20, v15

    move-object v15, v9

    move-wide/from16 v21, v11

    move-object v11, v10

    move-wide/from16 v9, v21

    move-object/from16 v12, v20

    :goto_8
    const/4 v0, 0x3

    .line 31
    :try_start_e
    invoke-static {v5, v0}, Lamq;->f(Ljava/lang/String;I)Z

    .line 32
    invoke-static {v5, v0}, Lamq;->f(Ljava/lang/String;I)Z

    move v0, v4

    move v4, v2

    move v2, v3

    move v3, v0

    move-object v0, v5

    move-object/from16 v5, p0

    move-wide/from16 v20, v9

    move-object v9, v11

    move-object v10, v15

    move-object v15, v12

    move-wide/from16 v11, v20

    goto :goto_a

    :catchall_2
    move-exception v0

    goto :goto_9

    :catchall_3
    move-exception v0

    move-object/from16 v16, v1

    :goto_9
    move-object v1, v0

    move-object/from16 v8, v16

    goto/16 :goto_f

    :cond_d
    move-object v0, v14

    move-object/from16 v1, v17

    move v7, v2

    move v14, v8

    move-object v8, v15

    move/from16 v2, p1

    :goto_a
    move-object/from16 p0, v13

    sget-object v13, Ltk;->b:Ltk;

    .line 33
    invoke-interface {v10, v13}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    move-result v13

    if-nez v13, :cond_11

    sget-object v13, Ltk;->c:Ltk;

    .line 34
    invoke-interface {v10, v13}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    move-result v10

    if-eqz v10, :cond_10

    if-eqz v9, :cond_10

    const/4 v10, 0x3

    .line 35
    invoke-static {v0, v10}, Lamq;->f(Ljava/lang/String;I)Z

    .line 36
    iget-object v5, v5, Luj;->d:Lsw;

    iget-boolean v5, v5, Lsw;->e:Z

    const/4 v13, 0x1

    if-ne v13, v5, :cond_e

    const/4 v15, 0x0

    :cond_e
    const/4 v5, 0x0

    iput-object v5, v6, Ltl;->k:Ltj;

    iput-object v5, v6, Ltl;->l:Luj;

    iput-object v5, v6, Ltl;->a:Ljava/lang/Object;

    iput-object v5, v6, Ltl;->m:Ltj;

    iput-object v5, v6, Ltl;->n:Ltm;

    iput-object v5, v6, Ltl;->o:Lahe;

    iput-object v8, v6, Ltl;->p:Lahe;

    iput-object v5, v6, Ltl;->q:Lahe;

    iput-wide v11, v6, Ltl;->b:J

    iput v14, v6, Ltl;->c:I

    iput-boolean v3, v6, Ltl;->e:Z

    iput-boolean v4, v6, Ltl;->f:Z

    iput v2, v6, Ltl;->d:I

    iput-boolean v7, v6, Ltl;->g:Z

    const/4 v2, 0x5

    iput v2, v6, Ltl;->j:I

    .line 37
    invoke-interface {v9, v15, v6}, Lacxw;->a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v2
    :try_end_e
    .catchall {:try_start_e .. :try_end_e} :catchall_5

    if-eq v2, v1, :cond_f

    move-object v1, v8

    const/4 v7, 0x3

    .line 38
    :goto_b
    :try_start_f
    invoke-static {v0, v7}, Lamq;->f(Ljava/lang/String;I)Z

    goto :goto_c

    :cond_f
    move-object v7, v1

    return-object v7

    :cond_10
    move-object v1, v8

    :goto_c
    const/4 v7, 0x0

    .line 39
    invoke-static {v7}, Ladcl;->q(Ljava/lang/Object;)Ladby;

    move-result-object v0

    .line 40
    invoke-static {v0}, Lzws;->aj(Ljava/lang/Object;)Ljava/util/List;

    move-result-object v0
    :try_end_f
    .catchall {:try_start_f .. :try_end_f} :catchall_4

    invoke-static {v1, v7}, Lzws;->w(Ljava/lang/AutoCloseable;Ljava/lang/Throwable;)V

    goto/16 :goto_18

    :catchall_4
    move-exception v0

    move-object v8, v1

    goto :goto_e

    :cond_11
    const/4 v11, 0x3

    .line 41
    :try_start_10
    invoke-static {v0, v11}, Lamq;->f(Ljava/lang/String;I)Z

    if-eqz p0, :cond_14

    move-object/from16 v13, p0

    .line 42
    invoke-direct {v5, v15, v13}, Luj;->t(Lahe;Ltj;)Lactk;

    move-result-object v1

    .line 43
    invoke-static {v0, v11}, Lamq;->f(Ljava/lang/String;I)Z
    :try_end_10
    .catchall {:try_start_10 .. :try_end_10} :catchall_5

    const/4 v0, 0x0

    .line 44
    invoke-static {v8, v0}, Lzws;->w(Ljava/lang/AutoCloseable;Ljava/lang/Throwable;)V

    iget-object v0, v1, Lactk;->a:Ljava/lang/Object;

    iget-object v1, v1, Lactk;->b:Ljava/lang/Object;

    check-cast v0, Ljava/util/List;

    check-cast v1, Ljava/lang/Boolean;

    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    move-result v1

    if-nez v1, :cond_13

    sget-object v2, Ltk;->c:Ltk;

    .line 45
    invoke-interface {v10, v2}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    move-result v2

    if-eqz v2, :cond_12

    if-nez v9, :cond_13

    :cond_12
    if-eqz v7, :cond_19

    const/4 v8, 0x1

    goto :goto_d

    :cond_13
    move v8, v7

    .line 46
    :goto_d
    iget-object v2, v5, Luj;->h:Laalt;

    iget-object v2, v2, Laalt;->b:Ljava/lang/Object;

    new-instance v3, Ltu;

    const/4 v4, 0x0

    move-object/from16 p1, v0

    move/from16 p3, v1

    move-object/from16 p0, v3

    move-object/from16 p7, v4

    move-object/from16 p2, v5

    move/from16 p6, v8

    move-object/from16 p5, v9

    move-object/from16 p4, v10

    .line 47
    invoke-direct/range {p0 .. p7}, Ltu;-><init>(Ljava/util/List;Luj;ZLjava/util/List;Lacxw;ZLacvx;)V

    move-object/from16 v0, p0

    move-object/from16 v7, p1

    const/4 v1, 0x4

    const/4 v8, 0x0

    const/4 v14, 0x1

    .line 48
    invoke-static {v2, v8, v1, v0, v14}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    return-object v7

    .line 49
    :cond_14
    :try_start_11
    const-string v0, "Required value was null."

    new-instance v1, Ljava/lang/IllegalStateException;

    .line 50
    invoke-direct {v1, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    throw v1
    :try_end_11
    .catchall {:try_start_11 .. :try_end_11} :catchall_5

    :catchall_5
    move-exception v0

    :goto_e
    move-object v1, v0

    goto :goto_f

    :catchall_6
    move-exception v0

    move-object v1, v0

    move-object v8, v15

    .line 51
    :goto_f
    :try_start_12
    throw v1
    :try_end_12
    .catchall {:try_start_12 .. :try_end_12} :catchall_7

    :catchall_7
    move-exception v0

    invoke-static {v8, v1}, Lzws;->w(Ljava/lang/AutoCloseable;Ljava/lang/Throwable;)V

    throw v0

    :catch_1
    move-object v0, v14

    const/4 v14, 0x1

    move/from16 v5, p1

    goto :goto_12

    :catch_2
    move-object v0, v14

    move v14, v13

    goto :goto_11

    :catch_3
    move-wide/from16 v11, p2

    goto :goto_10

    :catch_4
    move-wide/from16 v11, p2

    move-object/from16 v10, p5

    :catch_5
    :goto_10
    move-object v0, v14

    const/4 v14, 0x1

    :goto_11
    move-object v13, v1

    move v8, v2

    move v2, v4

    :goto_12
    const/4 v1, 0x4

    .line 52
    :goto_13
    invoke-static {v0, v1}, Lamq;->f(Ljava/lang/String;I)Z

    move-result v1

    if-eqz v1, :cond_15

    const-string v1, "CapturePipeline#List<PipelineTask>.invoke: CameraGraph.Session could not be acquired, requests may need re-submission"

    .line 53
    invoke-static {v0, v1}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    :cond_15
    sget-object v1, Ltk;->a:Ltk;

    .line 54
    invoke-interface {v10, v1}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    move-result v1

    if-nez v1, :cond_17

    sget-object v1, Ltk;->b:Ltk;

    invoke-interface {v10, v1}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    move-result v1

    if-nez v1, :cond_17

    sget-object v1, Ltk;->c:Ltk;

    invoke-interface {v10, v1}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    move-result v1

    if-eqz v1, :cond_17

    if-eqz v9, :cond_16

    const/4 v10, 0x3

    .line 55
    invoke-static {v0, v10}, Lamq;->f(Ljava/lang/String;I)Z

    const/4 v1, 0x0

    iput-object v1, v6, Ltl;->k:Ltj;

    iput-object v1, v6, Ltl;->l:Luj;

    iput-object v1, v6, Ltl;->a:Ljava/lang/Object;

    iput-object v1, v6, Ltl;->m:Ltj;

    iput-object v1, v6, Ltl;->n:Ltm;

    iput-object v1, v6, Ltl;->o:Lahe;

    iput-wide v11, v6, Ltl;->b:J

    iput v8, v6, Ltl;->c:I

    iput-boolean v3, v6, Ltl;->e:Z

    iput-boolean v4, v6, Ltl;->f:Z

    iput v5, v6, Ltl;->d:I

    iput-boolean v2, v6, Ltl;->g:Z

    const/4 v2, 0x2

    iput v2, v6, Ltl;->j:I

    .line 56
    invoke-interface {v9, v1, v6}, Lacxw;->a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v2

    if-eq v2, v7, :cond_1a

    :goto_14
    const/4 v7, 0x3

    .line 57
    invoke-static {v0, v7}, Lamq;->f(Ljava/lang/String;I)Z

    goto :goto_15

    :cond_16
    const/4 v1, 0x0

    .line 58
    :goto_15
    invoke-static {v1}, Ladcl;->q(Ljava/lang/Object;)Ladby;

    move-result-object v0

    invoke-static {v0}, Lzws;->aj(Ljava/lang/Object;)Ljava/util/List;

    move-result-object v0

    goto :goto_18

    :cond_17
    if-eqz v13, :cond_18

    .line 59
    iget-object v0, v13, Ltj;->a:Ljava/util/List;

    .line 60
    invoke-interface {v0}, Ljava/util/List;->size()I

    move-result v13

    goto :goto_16

    :cond_18
    move v13, v14

    :goto_16
    new-instance v0, Ljava/util/ArrayList;

    .line 61
    invoke-direct {v0, v13}, Ljava/util/ArrayList;-><init>(I)V

    const/4 v11, 0x0

    :goto_17
    if-ge v11, v13, :cond_19

    new-instance v1, Ladby;

    .line 62
    invoke-direct {v1}, Ladby;-><init>()V

    new-instance v2, Lamf;

    .line 63
    const-string v3, "Capture request is cancelled because camera is closed"

    const/4 v7, 0x3

    const/4 v8, 0x0

    invoke-direct {v2, v7, v3, v8}, Lamf;-><init>(ILjava/lang/String;Ljava/lang/Throwable;)V

    .line 64
    invoke-virtual {v1, v2}, Ladby;->c(Ljava/lang/Throwable;)Z

    .line 65
    invoke-virtual {v0, v1}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    add-int/lit8 v11, v11, 0x1

    goto :goto_17

    :cond_19
    :goto_18
    move-object v7, v0

    :cond_1a
    return-object v7
.end method

.method public final e(Ltj;IILjava/util/List;ZLacvx;)Ljava/lang/Object;
    .locals 16

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move/from16 v2, p2

    .line 4
    .line 5
    move/from16 v1, p3

    .line 6
    .line 7
    move/from16 v4, p5

    .line 8
    .line 9
    move-object/from16 v3, p6

    .line 10
    .line 11
    instance-of v5, v3, Ltn;

    .line 12
    .line 13
    if-eqz v5, :cond_0

    .line 14
    .line 15
    move-object v5, v3

    .line 16
    check-cast v5, Ltn;

    .line 17
    .line 18
    iget v6, v5, Ltn;->g:I

    .line 19
    .line 20
    const/high16 v7, -0x80000000

    .line 21
    .line 22
    and-int v8, v6, v7

    .line 23
    .line 24
    if-eqz v8, :cond_0

    .line 25
    .line 26
    sub-int/2addr v6, v7

    .line 27
    iput v6, v5, Ltn;->g:I

    .line 28
    .line 29
    goto :goto_0

    .line 30
    :cond_0
    new-instance v5, Ltn;

    .line 31
    .line 32
    invoke-direct {v5, v0, v3}, Ltn;-><init>(Luj;Lacvx;)V

    .line 33
    .line 34
    .line 35
    :goto_0
    iget-object v3, v5, Ltn;->e:Ljava/lang/Object;

    .line 36
    .line 37
    sget-object v9, Lacwf;->a:Lacwf;

    .line 38
    .line 39
    iget v6, v5, Ltn;->g:I

    .line 40
    .line 41
    const/4 v7, 0x4

    .line 42
    const/4 v8, 0x3

    .line 43
    const/4 v10, 0x2

    .line 44
    const/4 v11, 0x1

    .line 45
    const/4 v12, 0x0

    .line 46
    if-eqz v6, :cond_3

    .line 47
    .line 48
    if-eq v6, v11, :cond_2

    .line 49
    .line 50
    if-eq v6, v10, :cond_1

    .line 51
    .line 52
    if-eq v6, v8, :cond_1

    .line 53
    .line 54
    if-eq v6, v7, :cond_1

    .line 55
    .line 56
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 57
    .line 58
    const-string v1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 59
    .line 60
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 61
    .line 62
    .line 63
    throw v0

    .line 64
    :cond_1
    invoke-static {v3}, Lacsp;->P(Ljava/lang/Object;)V

    .line 65
    .line 66
    .line 67
    return-object v3

    .line 68
    :cond_2
    iget-boolean v1, v5, Ltn;->d:Z

    .line 69
    .line 70
    iget v2, v5, Ltn;->c:I

    .line 71
    .line 72
    iget v4, v5, Ltn;->b:I

    .line 73
    .line 74
    iget-object v6, v5, Ltn;->a:Ljava/lang/Object;

    .line 75
    .line 76
    iget-object v7, v5, Ltn;->h:Ltj;

    .line 77
    .line 78
    invoke-static {v3}, Lacsp;->P(Ljava/lang/Object;)V

    .line 79
    .line 80
    .line 81
    move-object v15, v7

    .line 82
    move v7, v1

    .line 83
    move-object v1, v15

    .line 84
    goto :goto_1

    .line 85
    :cond_3
    invoke-static {v3}, Lacsp;->P(Ljava/lang/Object;)V

    .line 86
    .line 87
    .line 88
    invoke-direct {v0}, Luj;->r()Z

    .line 89
    .line 90
    .line 91
    move-result v3

    .line 92
    if-eqz v3, :cond_6

    .line 93
    .line 94
    move-object/from16 v3, p1

    .line 95
    .line 96
    iput-object v3, v5, Ltn;->h:Ltj;

    .line 97
    .line 98
    move-object/from16 v6, p4

    .line 99
    .line 100
    iput-object v6, v5, Ltn;->a:Ljava/lang/Object;

    .line 101
    .line 102
    iput v2, v5, Ltn;->b:I

    .line 103
    .line 104
    iput v1, v5, Ltn;->c:I

    .line 105
    .line 106
    iput-boolean v4, v5, Ltn;->d:Z

    .line 107
    .line 108
    iput v11, v5, Ltn;->g:I

    .line 109
    .line 110
    invoke-virtual {v0, v1, v5}, Luj;->i(ILacvx;)Ljava/lang/Object;

    .line 111
    .line 112
    .line 113
    move-result-object v7

    .line 114
    if-eq v7, v9, :cond_7

    .line 115
    .line 116
    move v15, v2

    .line 117
    move v2, v1

    .line 118
    move-object v1, v3

    .line 119
    move-object v3, v7

    .line 120
    move v7, v4

    .line 121
    move v4, v15

    .line 122
    :goto_1
    check-cast v3, Ljava/lang/Boolean;

    .line 123
    .line 124
    invoke-virtual {v3}, Ljava/lang/Boolean;->booleanValue()Z

    .line 125
    .line 126
    .line 127
    move-result v3

    .line 128
    if-eqz v3, :cond_4

    .line 129
    .line 130
    sget-wide v13, Luk;->c:J

    .line 131
    .line 132
    goto :goto_2

    .line 133
    :cond_4
    sget-wide v13, Luk;->b:J

    .line 134
    .line 135
    :goto_2
    if-nez v3, :cond_5

    .line 136
    .line 137
    if-eqz v4, :cond_5

    .line 138
    .line 139
    iput-object v12, v5, Ltn;->h:Ltj;

    .line 140
    .line 141
    iput-object v12, v5, Ltn;->a:Ljava/lang/Object;

    .line 142
    .line 143
    iput v4, v5, Ltn;->b:I

    .line 144
    .line 145
    iput v2, v5, Ltn;->c:I

    .line 146
    .line 147
    iput-boolean v7, v5, Ltn;->d:Z

    .line 148
    .line 149
    iput v8, v5, Ltn;->g:I

    .line 150
    .line 151
    move-object/from16 p1, v0

    .line 152
    .line 153
    move-object/from16 p2, v1

    .line 154
    .line 155
    move/from16 p3, v4

    .line 156
    .line 157
    move-object/from16 p6, v5

    .line 158
    .line 159
    move-object/from16 p4, v6

    .line 160
    .line 161
    move/from16 p5, v7

    .line 162
    .line 163
    invoke-virtual/range {p1 .. p6}, Luj;->f(Ltj;ILjava/util/List;ZLacvx;)Ljava/lang/Object;

    .line 164
    .line 165
    .line 166
    move-result-object v3

    .line 167
    if-ne v3, v9, :cond_8

    .line 168
    .line 169
    goto :goto_3

    .line 170
    :cond_5
    iput-object v12, v5, Ltn;->h:Ltj;

    .line 171
    .line 172
    iput-object v12, v5, Ltn;->a:Ljava/lang/Object;

    .line 173
    .line 174
    iput v4, v5, Ltn;->b:I

    .line 175
    .line 176
    iput v2, v5, Ltn;->c:I

    .line 177
    .line 178
    iput-boolean v7, v5, Ltn;->d:Z

    .line 179
    .line 180
    iput v10, v5, Ltn;->g:I

    .line 181
    .line 182
    move-object/from16 v0, p0

    .line 183
    .line 184
    move-object v8, v5

    .line 185
    move-object v5, v6

    .line 186
    move v6, v3

    .line 187
    move-wide v2, v13

    .line 188
    invoke-virtual/range {v0 .. v8}, Luj;->d(Ltj;JILjava/util/List;ZZLacvx;)Ljava/lang/Object;

    .line 189
    .line 190
    .line 191
    move-result-object v3

    .line 192
    if-ne v3, v9, :cond_8

    .line 193
    .line 194
    goto :goto_3

    .line 195
    :cond_6
    move-object/from16 v3, p1

    .line 196
    .line 197
    move-object/from16 v6, p4

    .line 198
    .line 199
    iput-object v12, v5, Ltn;->h:Ltj;

    .line 200
    .line 201
    iput-object v12, v5, Ltn;->a:Ljava/lang/Object;

    .line 202
    .line 203
    iput v2, v5, Ltn;->b:I

    .line 204
    .line 205
    iput v1, v5, Ltn;->c:I

    .line 206
    .line 207
    iput-boolean v4, v5, Ltn;->d:Z

    .line 208
    .line 209
    iput v7, v5, Ltn;->g:I

    .line 210
    .line 211
    move-object/from16 v0, p0

    .line 212
    .line 213
    move-object v1, v3

    .line 214
    move-object v3, v6

    .line 215
    invoke-virtual/range {v0 .. v5}, Luj;->f(Ltj;ILjava/util/List;ZLacvx;)Ljava/lang/Object;

    .line 216
    .line 217
    .line 218
    move-result-object v3

    .line 219
    if-ne v3, v9, :cond_8

    .line 220
    .line 221
    :cond_7
    :goto_3
    move-object v3, v9

    .line 222
    :cond_8
    return-object v3
.end method

.method public final f(Ltj;ILjava/util/List;ZLacvx;)Ljava/lang/Object;
    .locals 26

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move/from16 v1, p2

    .line 4
    .line 5
    move/from16 v2, p4

    .line 6
    .line 7
    move-object/from16 v3, p5

    .line 8
    .line 9
    instance-of v4, v3, Lto;

    .line 10
    .line 11
    if-eqz v4, :cond_0

    .line 12
    .line 13
    move-object v4, v3

    .line 14
    check-cast v4, Lto;

    .line 15
    .line 16
    iget v5, v4, Lto;->h:I

    .line 17
    .line 18
    const/high16 v6, -0x80000000

    .line 19
    .line 20
    and-int v7, v5, v6

    .line 21
    .line 22
    if-eqz v7, :cond_0

    .line 23
    .line 24
    sub-int/2addr v5, v6

    .line 25
    iput v5, v4, Lto;->h:I

    .line 26
    .line 27
    goto :goto_0

    .line 28
    :cond_0
    new-instance v4, Lto;

    .line 29
    .line 30
    invoke-direct {v4, v0, v3}, Lto;-><init>(Luj;Lacvx;)V

    .line 31
    .line 32
    .line 33
    :goto_0
    move-object v5, v4

    .line 34
    iget-object v3, v5, Lto;->f:Ljava/lang/Object;

    .line 35
    .line 36
    sget-object v6, Lacwf;->a:Lacwf;

    .line 37
    .line 38
    iget v4, v5, Lto;->h:I

    .line 39
    .line 40
    const/4 v8, 0x2

    .line 41
    const/4 v9, 0x4

    .line 42
    const/4 v10, 0x1

    .line 43
    const-string v11, "CXCP"

    .line 44
    .line 45
    const/4 v12, 0x3

    .line 46
    const/4 v13, 0x0

    .line 47
    if-eqz v4, :cond_5

    .line 48
    .line 49
    if-eq v4, v10, :cond_4

    .line 50
    .line 51
    if-eq v4, v8, :cond_3

    .line 52
    .line 53
    if-eq v4, v12, :cond_2

    .line 54
    .line 55
    if-ne v4, v9, :cond_1

    .line 56
    .line 57
    iget-object v1, v5, Lto;->l:Lahe;

    .line 58
    .line 59
    :try_start_0
    invoke-static {v3}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 60
    .line 61
    .line 62
    goto/16 :goto_7

    .line 63
    .line 64
    :cond_1
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 65
    .line 66
    const-string v1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 67
    .line 68
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 69
    .line 70
    .line 71
    throw v0

    .line 72
    :cond_2
    iget-boolean v0, v5, Lto;->e:Z

    .line 73
    .line 74
    iget v1, v5, Lto;->c:I

    .line 75
    .line 76
    iget-boolean v2, v5, Lto;->d:Z

    .line 77
    .line 78
    iget v4, v5, Lto;->b:I

    .line 79
    .line 80
    iget-object v7, v5, Lto;->l:Lahe;

    .line 81
    .line 82
    iget-object v8, v5, Lto;->k:Lahe;

    .line 83
    .line 84
    iget-object v14, v5, Lto;->m:Laco;

    .line 85
    .line 86
    iget-object v15, v5, Lto;->j:Ltj;

    .line 87
    .line 88
    iget-object v9, v5, Lto;->a:Ljava/lang/Object;

    .line 89
    .line 90
    iget-object v10, v5, Lto;->i:Luj;

    .line 91
    .line 92
    :try_start_1
    invoke-static {v3}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 93
    .line 94
    .line 95
    move/from16 v17, v1

    .line 96
    .line 97
    move-object v1, v7

    .line 98
    goto/16 :goto_4

    .line 99
    .line 100
    :catchall_0
    move-exception v0

    .line 101
    move-object v1, v0

    .line 102
    move-object v2, v7

    .line 103
    goto/16 :goto_c

    .line 104
    .line 105
    :cond_3
    iget-object v0, v5, Lto;->k:Lahe;

    .line 106
    .line 107
    check-cast v0, Ljava/util/concurrent/CancellationException;

    .line 108
    .line 109
    invoke-static {v3}, Lacsp;->P(Ljava/lang/Object;)V

    .line 110
    .line 111
    .line 112
    goto/16 :goto_11

    .line 113
    .line 114
    :cond_4
    iget-boolean v1, v5, Lto;->e:Z

    .line 115
    .line 116
    iget v2, v5, Lto;->c:I

    .line 117
    .line 118
    iget-boolean v4, v5, Lto;->d:Z

    .line 119
    .line 120
    iget v9, v5, Lto;->b:I

    .line 121
    .line 122
    iget-object v10, v5, Lto;->m:Laco;

    .line 123
    .line 124
    iget-object v14, v5, Lto;->j:Ltj;

    .line 125
    .line 126
    iget-object v15, v5, Lto;->a:Ljava/lang/Object;

    .line 127
    .line 128
    iget-object v7, v5, Lto;->i:Luj;

    .line 129
    .line 130
    :try_start_2
    invoke-static {v3}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_2
    .catch Ljava/util/concurrent/CancellationException; {:try_start_2 .. :try_end_2} :catch_0

    .line 131
    .line 132
    .line 133
    move-object/from16 v17, v7

    .line 134
    .line 135
    move v7, v1

    .line 136
    move-object/from16 v1, v17

    .line 137
    .line 138
    move/from16 v17, v2

    .line 139
    .line 140
    move-object v2, v10

    .line 141
    move v10, v4

    .line 142
    goto :goto_3

    .line 143
    :catch_0
    move-object v0, v10

    .line 144
    const/4 v3, 0x4

    .line 145
    move v10, v4

    .line 146
    const/4 v4, 0x1

    .line 147
    goto/16 :goto_10

    .line 148
    .line 149
    :cond_5
    invoke-static {v3}, Lacsp;->P(Ljava/lang/Object;)V

    .line 150
    .line 151
    .line 152
    invoke-static {v11, v12}, Lamq;->f(Ljava/lang/String;I)Z

    .line 153
    .line 154
    .line 155
    if-nez v1, :cond_6

    .line 156
    .line 157
    const/4 v3, 0x1

    .line 158
    goto :goto_1

    .line 159
    :cond_6
    const/4 v3, 0x0

    .line 160
    :goto_1
    if-eqz v3, :cond_7

    .line 161
    .line 162
    new-instance v4, Laco;

    .line 163
    .line 164
    const/4 v7, 0x1

    .line 165
    invoke-direct {v4, v0, v13, v7}, Laco;-><init>(Luj;Lacvx;I)V

    .line 166
    .line 167
    .line 168
    move-object v10, v4

    .line 169
    goto :goto_2

    .line 170
    :cond_7
    move-object v10, v13

    .line 171
    :goto_2
    invoke-static {v11, v12}, Lamq;->f(Ljava/lang/String;I)Z

    .line 172
    .line 173
    .line 174
    move-result v4

    .line 175
    if-eqz v4, :cond_8

    .line 176
    .line 177
    invoke-static/range {p3 .. p3}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 178
    .line 179
    .line 180
    :cond_8
    :try_start_3
    iget-object v4, v0, Luj;->d:Lsw;

    .line 181
    .line 182
    iput-object v0, v5, Lto;->i:Luj;
    :try_end_3
    .catch Ljava/util/concurrent/CancellationException; {:try_start_3 .. :try_end_3} :catch_4

    .line 183
    .line 184
    move-object/from16 v7, p3

    .line 185
    .line 186
    :try_start_4
    iput-object v7, v5, Lto;->a:Ljava/lang/Object;
    :try_end_4
    .catch Ljava/util/concurrent/CancellationException; {:try_start_4 .. :try_end_4} :catch_3

    .line 187
    .line 188
    move-object/from16 v9, p1

    .line 189
    .line 190
    :try_start_5
    iput-object v9, v5, Lto;->j:Ltj;

    .line 191
    .line 192
    iput-object v10, v5, Lto;->m:Laco;

    .line 193
    .line 194
    iput v1, v5, Lto;->b:I

    .line 195
    .line 196
    iput-boolean v2, v5, Lto;->d:Z

    .line 197
    .line 198
    iput v3, v5, Lto;->c:I

    .line 199
    .line 200
    iput-boolean v2, v5, Lto;->e:Z
    :try_end_5
    .catch Ljava/util/concurrent/CancellationException; {:try_start_5 .. :try_end_5} :catch_5

    .line 201
    .line 202
    const/4 v14, 0x1

    .line 203
    :try_start_6
    iput v14, v5, Lto;->h:I
    :try_end_6
    .catch Ljava/util/concurrent/CancellationException; {:try_start_6 .. :try_end_6} :catch_2

    .line 204
    .line 205
    :try_start_7
    invoke-virtual {v4, v5}, Lsw;->a(Lacvx;)Ljava/lang/Object;

    .line 206
    .line 207
    .line 208
    move-result-object v4
    :try_end_7
    .catch Ljava/util/concurrent/CancellationException; {:try_start_7 .. :try_end_7} :catch_5

    .line 209
    if-eq v4, v6, :cond_17

    .line 210
    .line 211
    move/from16 v17, v3

    .line 212
    .line 213
    move-object v3, v4

    .line 214
    move-object v15, v7

    .line 215
    move-object v14, v9

    .line 216
    move v9, v1

    .line 217
    move v7, v2

    .line 218
    move-object v1, v0

    .line 219
    move-object v2, v10

    .line 220
    move v10, v7

    .line 221
    :goto_3
    :try_start_8
    check-cast v3, Lahe;
    :try_end_8
    .catch Ljava/util/concurrent/CancellationException; {:try_start_8 .. :try_end_8} :catch_1

    .line 222
    .line 223
    :try_start_9
    sget-object v4, Ltk;->a:Ltk;

    .line 224
    .line 225
    invoke-interface {v15, v4}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 226
    .line 227
    .line 228
    move-result v4

    .line 229
    if-eqz v4, :cond_a

    .line 230
    .line 231
    invoke-static {v11, v12}, Lamq;->f(Ljava/lang/String;I)Z

    .line 232
    .line 233
    .line 234
    if-eqz v17, :cond_9

    .line 235
    .line 236
    invoke-static {v11, v12}, Lamq;->f(Ljava/lang/String;I)Z

    .line 237
    .line 238
    .line 239
    sget-wide v18, Luk;->b:J

    .line 240
    .line 241
    iput-object v1, v5, Lto;->i:Luj;

    .line 242
    .line 243
    iput-object v15, v5, Lto;->a:Ljava/lang/Object;

    .line 244
    .line 245
    iput-object v14, v5, Lto;->j:Ltj;

    .line 246
    .line 247
    iput-object v2, v5, Lto;->m:Laco;

    .line 248
    .line 249
    iput-object v3, v5, Lto;->k:Lahe;

    .line 250
    .line 251
    iput-object v3, v5, Lto;->l:Lahe;

    .line 252
    .line 253
    iput v9, v5, Lto;->b:I

    .line 254
    .line 255
    iput-boolean v10, v5, Lto;->d:Z

    .line 256
    .line 257
    const/4 v4, 0x1

    .line 258
    iput v4, v5, Lto;->c:I

    .line 259
    .line 260
    iput-boolean v7, v5, Lto;->e:Z

    .line 261
    .line 262
    iput v12, v5, Lto;->h:I
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_3

    .line 263
    .line 264
    const/4 v4, 0x0

    .line 265
    move-object v8, v1

    .line 266
    move-object v1, v3

    .line 267
    move-wide/from16 v24, v18

    .line 268
    .line 269
    move-object/from16 v18, v2

    .line 270
    .line 271
    move-wide/from16 v2, v24

    .line 272
    .line 273
    :try_start_a
    invoke-direct/range {v0 .. v5}, Luj;->s(Lahe;JZLacvx;)Ljava/lang/Object;

    .line 274
    .line 275
    .line 276
    move-result-object v0

    .line 277
    if-eq v0, v6, :cond_17

    .line 278
    .line 279
    move v0, v7

    .line 280
    move v4, v9

    .line 281
    move v2, v10

    .line 282
    move-object v9, v15

    .line 283
    move-object v10, v8

    .line 284
    move-object v15, v14

    .line 285
    move-object/from16 v14, v18

    .line 286
    .line 287
    move-object v8, v1

    .line 288
    :goto_4
    invoke-static {v11, v12}, Lamq;->f(Ljava/lang/String;I)Z

    .line 289
    .line 290
    .line 291
    move v7, v0

    .line 292
    move v0, v2

    .line 293
    move-object v3, v8

    .line 294
    move-object v2, v14

    .line 295
    move-object v14, v15

    .line 296
    move-object v15, v9

    .line 297
    move v9, v4

    .line 298
    goto :goto_5

    .line 299
    :cond_9
    move-object v8, v1

    .line 300
    move-object v1, v3

    .line 301
    move v0, v10

    .line 302
    move-object v10, v8

    .line 303
    :goto_5
    invoke-static {v11, v12}, Lamq;->f(Ljava/lang/String;I)Z
    :try_end_a
    .catchall {:try_start_a .. :try_end_a} :catchall_1

    .line 304
    .line 305
    .line 306
    move-object v4, v10

    .line 307
    move v10, v0

    .line 308
    move-object v0, v2

    .line 309
    move-object v2, v1

    .line 310
    move-object v1, v4

    .line 311
    goto :goto_6

    .line 312
    :cond_a
    move-object v8, v1

    .line 313
    move-object/from16 v18, v2

    .line 314
    .line 315
    move-object v1, v3

    .line 316
    move-object v2, v1

    .line 317
    move-object v3, v2

    .line 318
    move-object v1, v8

    .line 319
    move-object/from16 v0, v18

    .line 320
    .line 321
    :goto_6
    move/from16 v4, v17

    .line 322
    .line 323
    :try_start_b
    sget-object v8, Ltk;->b:Ltk;

    .line 324
    .line 325
    invoke-interface {v15, v8}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 326
    .line 327
    .line 328
    move-result v8

    .line 329
    if-nez v8, :cond_d

    .line 330
    .line 331
    sget-object v8, Ltk;->c:Ltk;

    .line 332
    .line 333
    invoke-interface {v15, v8}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 334
    .line 335
    .line 336
    move-result v8

    .line 337
    if-eqz v8, :cond_c

    .line 338
    .line 339
    if-eqz v0, :cond_c

    .line 340
    .line 341
    invoke-static {v11, v12}, Lamq;->f(Ljava/lang/String;I)Z

    .line 342
    .line 343
    .line 344
    iget-object v1, v1, Luj;->d:Lsw;

    .line 345
    .line 346
    iget-boolean v1, v1, Lsw;->e:Z

    .line 347
    .line 348
    const/4 v14, 0x1

    .line 349
    if-ne v14, v1, :cond_b

    .line 350
    .line 351
    move-object v3, v13

    .line 352
    :cond_b
    iput-object v13, v5, Lto;->i:Luj;

    .line 353
    .line 354
    iput-object v13, v5, Lto;->a:Ljava/lang/Object;

    .line 355
    .line 356
    iput-object v13, v5, Lto;->j:Ltj;

    .line 357
    .line 358
    iput-object v13, v5, Lto;->m:Laco;

    .line 359
    .line 360
    iput-object v13, v5, Lto;->k:Lahe;

    .line 361
    .line 362
    iput-object v2, v5, Lto;->l:Lahe;

    .line 363
    .line 364
    iput v9, v5, Lto;->b:I

    .line 365
    .line 366
    iput-boolean v10, v5, Lto;->d:Z

    .line 367
    .line 368
    iput v4, v5, Lto;->c:I

    .line 369
    .line 370
    iput-boolean v7, v5, Lto;->e:Z

    .line 371
    .line 372
    const/4 v1, 0x4

    .line 373
    iput v1, v5, Lto;->h:I

    .line 374
    .line 375
    invoke-interface {v0, v3, v5}, Lacxw;->a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 376
    .line 377
    .line 378
    move-result-object v0
    :try_end_b
    .catchall {:try_start_b .. :try_end_b} :catchall_2

    .line 379
    if-eq v0, v6, :cond_17

    .line 380
    .line 381
    move-object v1, v2

    .line 382
    :goto_7
    :try_start_c
    invoke-static {v11, v12}, Lamq;->f(Ljava/lang/String;I)Z

    .line 383
    .line 384
    .line 385
    goto :goto_8

    .line 386
    :cond_c
    move-object v1, v2

    .line 387
    :goto_8
    invoke-static {v13}, Ladcl;->q(Ljava/lang/Object;)Ladby;

    .line 388
    .line 389
    .line 390
    move-result-object v0

    .line 391
    invoke-static {v0}, Lzws;->aj(Ljava/lang/Object;)Ljava/util/List;

    .line 392
    .line 393
    .line 394
    move-result-object v6
    :try_end_c
    .catchall {:try_start_c .. :try_end_c} :catchall_1

    .line 395
    invoke-static {v1, v13}, Lzws;->w(Ljava/lang/AutoCloseable;Ljava/lang/Throwable;)V

    .line 396
    .line 397
    .line 398
    return-object v6

    .line 399
    :catchall_1
    move-exception v0

    .line 400
    goto :goto_a

    .line 401
    :cond_d
    :try_start_d
    invoke-static {v11, v12}, Lamq;->f(Ljava/lang/String;I)Z

    .line 402
    .line 403
    .line 404
    if-eqz v14, :cond_11

    .line 405
    .line 406
    invoke-direct {v1, v3, v14}, Luj;->t(Lahe;Ltj;)Lactk;

    .line 407
    .line 408
    .line 409
    move-result-object v3

    .line 410
    invoke-static {v11, v12}, Lamq;->f(Ljava/lang/String;I)Z
    :try_end_d
    .catchall {:try_start_d .. :try_end_d} :catchall_2

    .line 411
    .line 412
    .line 413
    invoke-static {v2, v13}, Lzws;->w(Ljava/lang/AutoCloseable;Ljava/lang/Throwable;)V

    .line 414
    .line 415
    .line 416
    iget-object v2, v3, Lactk;->a:Ljava/lang/Object;

    .line 417
    .line 418
    iget-object v3, v3, Lactk;->b:Ljava/lang/Object;

    .line 419
    .line 420
    move-object/from16 v17, v2

    .line 421
    .line 422
    check-cast v17, Ljava/util/List;

    .line 423
    .line 424
    check-cast v3, Ljava/lang/Boolean;

    .line 425
    .line 426
    invoke-virtual {v3}, Ljava/lang/Boolean;->booleanValue()Z

    .line 427
    .line 428
    .line 429
    move-result v19

    .line 430
    if-nez v19, :cond_f

    .line 431
    .line 432
    sget-object v2, Ltk;->c:Ltk;

    .line 433
    .line 434
    invoke-interface {v15, v2}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 435
    .line 436
    .line 437
    move-result v2

    .line 438
    if-eqz v2, :cond_e

    .line 439
    .line 440
    if-nez v0, :cond_f

    .line 441
    .line 442
    :cond_e
    if-eqz v7, :cond_10

    .line 443
    .line 444
    const/16 v22, 0x1

    .line 445
    .line 446
    goto :goto_9

    .line 447
    :cond_f
    move/from16 v22, v7

    .line 448
    .line 449
    :goto_9
    iget-object v2, v1, Luj;->h:Laalt;

    .line 450
    .line 451
    iget-object v2, v2, Laalt;->b:Ljava/lang/Object;

    .line 452
    .line 453
    new-instance v16, Ltu;

    .line 454
    .line 455
    const/16 v23, 0x0

    .line 456
    .line 457
    move-object/from16 v21, v0

    .line 458
    .line 459
    move-object/from16 v18, v1

    .line 460
    .line 461
    move-object/from16 v20, v15

    .line 462
    .line 463
    invoke-direct/range {v16 .. v23}, Ltu;-><init>(Ljava/util/List;Luj;ZLjava/util/List;Lacxw;ZLacvx;)V

    .line 464
    .line 465
    .line 466
    move-object/from16 v0, v16

    .line 467
    .line 468
    const/4 v1, 0x4

    .line 469
    const/4 v4, 0x1

    .line 470
    invoke-static {v2, v13, v1, v0, v4}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    .line 471
    .line 472
    .line 473
    :cond_10
    move-object/from16 v6, v17

    .line 474
    .line 475
    return-object v6

    .line 476
    :cond_11
    :try_start_e
    const-string v0, "Required value was null."

    .line 477
    .line 478
    new-instance v1, Ljava/lang/IllegalStateException;

    .line 479
    .line 480
    invoke-direct {v1, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 481
    .line 482
    .line 483
    throw v1
    :try_end_e
    .catchall {:try_start_e .. :try_end_e} :catchall_2

    .line 484
    :catchall_2
    move-exception v0

    .line 485
    goto :goto_b

    .line 486
    :catchall_3
    move-exception v0

    .line 487
    move-object v1, v3

    .line 488
    :goto_a
    move-object v2, v1

    .line 489
    :goto_b
    move-object v1, v0

    .line 490
    :goto_c
    :try_start_f
    throw v1
    :try_end_f
    .catchall {:try_start_f .. :try_end_f} :catchall_4

    .line 491
    :catchall_4
    move-exception v0

    .line 492
    invoke-static {v2, v1}, Lzws;->w(Ljava/lang/AutoCloseable;Ljava/lang/Throwable;)V

    .line 493
    .line 494
    .line 495
    throw v0

    .line 496
    :catch_1
    move-object/from16 v18, v2

    .line 497
    .line 498
    const/4 v4, 0x1

    .line 499
    move v1, v7

    .line 500
    move/from16 v2, v17

    .line 501
    .line 502
    move-object/from16 v0, v18

    .line 503
    .line 504
    goto :goto_f

    .line 505
    :catch_2
    move v4, v14

    .line 506
    goto :goto_e

    .line 507
    :catch_3
    move-object/from16 v9, p1

    .line 508
    .line 509
    goto :goto_d

    .line 510
    :catch_4
    move-object/from16 v9, p1

    .line 511
    .line 512
    move-object/from16 v7, p3

    .line 513
    .line 514
    :catch_5
    :goto_d
    const/4 v4, 0x1

    .line 515
    :goto_e
    move-object v15, v7

    .line 516
    move-object v14, v9

    .line 517
    move-object v0, v10

    .line 518
    move v9, v1

    .line 519
    move v1, v2

    .line 520
    move v10, v1

    .line 521
    move v2, v3

    .line 522
    :goto_f
    const/4 v3, 0x4

    .line 523
    :goto_10
    invoke-static {v11, v3}, Lamq;->f(Ljava/lang/String;I)Z

    .line 524
    .line 525
    .line 526
    move-result v3

    .line 527
    if-eqz v3, :cond_12

    .line 528
    .line 529
    const-string v3, "CapturePipeline#List<PipelineTask>.invoke: CameraGraph.Session could not be acquired, requests may need re-submission"

    .line 530
    .line 531
    invoke-static {v11, v3}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 532
    .line 533
    .line 534
    :cond_12
    sget-object v3, Ltk;->a:Ltk;

    .line 535
    .line 536
    invoke-interface {v15, v3}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 537
    .line 538
    .line 539
    move-result v3

    .line 540
    if-nez v3, :cond_14

    .line 541
    .line 542
    sget-object v3, Ltk;->b:Ltk;

    .line 543
    .line 544
    invoke-interface {v15, v3}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 545
    .line 546
    .line 547
    move-result v3

    .line 548
    if-nez v3, :cond_14

    .line 549
    .line 550
    sget-object v3, Ltk;->c:Ltk;

    .line 551
    .line 552
    invoke-interface {v15, v3}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 553
    .line 554
    .line 555
    move-result v3

    .line 556
    if-eqz v3, :cond_14

    .line 557
    .line 558
    if-eqz v0, :cond_13

    .line 559
    .line 560
    invoke-static {v11, v12}, Lamq;->f(Ljava/lang/String;I)Z

    .line 561
    .line 562
    .line 563
    iput-object v13, v5, Lto;->i:Luj;

    .line 564
    .line 565
    iput-object v13, v5, Lto;->a:Ljava/lang/Object;

    .line 566
    .line 567
    iput-object v13, v5, Lto;->j:Ltj;

    .line 568
    .line 569
    iput-object v13, v5, Lto;->m:Laco;

    .line 570
    .line 571
    iput-object v13, v5, Lto;->k:Lahe;

    .line 572
    .line 573
    iput v9, v5, Lto;->b:I

    .line 574
    .line 575
    iput-boolean v10, v5, Lto;->d:Z

    .line 576
    .line 577
    iput v2, v5, Lto;->c:I

    .line 578
    .line 579
    iput-boolean v1, v5, Lto;->e:Z

    .line 580
    .line 581
    iput v8, v5, Lto;->h:I

    .line 582
    .line 583
    invoke-interface {v0, v13, v5}, Lacxw;->a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 584
    .line 585
    .line 586
    move-result-object v0

    .line 587
    if-eq v0, v6, :cond_17

    .line 588
    .line 589
    :goto_11
    invoke-static {v11, v12}, Lamq;->f(Ljava/lang/String;I)Z

    .line 590
    .line 591
    .line 592
    :cond_13
    invoke-static {v13}, Ladcl;->q(Ljava/lang/Object;)Ladby;

    .line 593
    .line 594
    .line 595
    move-result-object v0

    .line 596
    invoke-static {v0}, Lzws;->aj(Ljava/lang/Object;)Ljava/util/List;

    .line 597
    .line 598
    .line 599
    move-result-object v0

    .line 600
    goto :goto_14

    .line 601
    :cond_14
    if-eqz v14, :cond_15

    .line 602
    .line 603
    iget-object v0, v14, Ltj;->a:Ljava/util/List;

    .line 604
    .line 605
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 606
    .line 607
    .line 608
    move-result v10

    .line 609
    goto :goto_12

    .line 610
    :cond_15
    move v10, v4

    .line 611
    :goto_12
    new-instance v0, Ljava/util/ArrayList;

    .line 612
    .line 613
    invoke-direct {v0, v10}, Ljava/util/ArrayList;-><init>(I)V

    .line 614
    .line 615
    .line 616
    const/4 v7, 0x0

    .line 617
    :goto_13
    if-ge v7, v10, :cond_16

    .line 618
    .line 619
    new-instance v1, Ladby;

    .line 620
    .line 621
    invoke-direct {v1}, Ladby;-><init>()V

    .line 622
    .line 623
    .line 624
    new-instance v2, Lamf;

    .line 625
    .line 626
    const-string v3, "Capture request is cancelled because camera is closed"

    .line 627
    .line 628
    invoke-direct {v2, v12, v3, v13}, Lamf;-><init>(ILjava/lang/String;Ljava/lang/Throwable;)V

    .line 629
    .line 630
    .line 631
    invoke-virtual {v1, v2}, Ladby;->c(Ljava/lang/Throwable;)Z

    .line 632
    .line 633
    .line 634
    invoke-virtual {v0, v1}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 635
    .line 636
    .line 637
    add-int/lit8 v7, v7, 0x1

    .line 638
    .line 639
    goto :goto_13

    .line 640
    :cond_16
    :goto_14
    move-object v6, v0

    .line 641
    :cond_17
    return-object v6
.end method

.method public final g(Lacvx;)Ljava/lang/Object;
    .locals 8

    .line 1
    instance-of v0, p1, Lts;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p1

    .line 6
    check-cast v0, Lts;

    .line 7
    .line 8
    iget v1, v0, Lts;->c:I

    .line 9
    .line 10
    const/high16 v2, -0x80000000

    .line 11
    .line 12
    and-int v3, v1, v2

    .line 13
    .line 14
    if-eqz v3, :cond_0

    .line 15
    .line 16
    sub-int/2addr v1, v2

    .line 17
    iput v1, v0, Lts;->c:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Lts;

    .line 21
    .line 22
    invoke-direct {v0, p0, p1}, Lts;-><init>(Luj;Lacvx;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    iget-object p1, v0, Lts;->a:Ljava/lang/Object;

    .line 26
    .line 27
    sget-object v1, Lacwf;->a:Lacwf;

    .line 28
    .line 29
    iget v2, v0, Lts;->c:I

    .line 30
    .line 31
    const/4 v3, 0x3

    .line 32
    const-string v4, "CXCP"

    .line 33
    .line 34
    const/4 v5, 0x1

    .line 35
    if-eqz v2, :cond_2

    .line 36
    .line 37
    if-ne v2, v5, :cond_1

    .line 38
    .line 39
    iget-object v0, v0, Lts;->d:Luj;

    .line 40
    .line 41
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 42
    .line 43
    .line 44
    goto :goto_1

    .line 45
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 46
    .line 47
    const-string p1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 48
    .line 49
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 50
    .line 51
    .line 52
    throw p0

    .line 53
    :cond_2
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 54
    .line 55
    .line 56
    iget-object p1, p0, Luj;->n:Laae;

    .line 57
    .line 58
    if-nez p1, :cond_4

    .line 59
    .line 60
    invoke-static {v4, v3}, Lamq;->f(Ljava/lang/String;I)Z

    .line 61
    .line 62
    .line 63
    sget-wide v6, Luk;->a:J

    .line 64
    .line 65
    iput-object p0, v0, Lts;->d:Luj;

    .line 66
    .line 67
    iput v5, v0, Lts;->c:I

    .line 68
    .line 69
    new-instance p1, Lpl;

    .line 70
    .line 71
    const/4 v2, 0x4

    .line 72
    invoke-direct {p1, v2}, Lpl;-><init>(I)V

    .line 73
    .line 74
    .line 75
    invoke-virtual {p0, v6, v7, p1, v0}, Luj;->n(JLacxs;Lacvx;)Ljava/lang/Object;

    .line 76
    .line 77
    .line 78
    move-result-object p1

    .line 79
    if-eq p1, v1, :cond_6

    .line 80
    .line 81
    move-object v0, p0

    .line 82
    :goto_1
    check-cast p1, Laad;

    .line 83
    .line 84
    if-eqz p1, :cond_3

    .line 85
    .line 86
    invoke-interface {p1}, Laad;->a()Laae;

    .line 87
    .line 88
    .line 89
    move-result-object p1

    .line 90
    goto :goto_2

    .line 91
    :cond_3
    const/4 p1, 0x0

    .line 92
    :goto_2
    iput-object p1, v0, Luj;->n:Laae;

    .line 93
    .line 94
    :cond_4
    invoke-static {v4, v3}, Lamq;->f(Ljava/lang/String;I)Z

    .line 95
    .line 96
    .line 97
    move-result p1

    .line 98
    if-eqz p1, :cond_5

    .line 99
    .line 100
    iget-object p1, p0, Luj;->n:Laae;

    .line 101
    .line 102
    invoke-static {p1}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 103
    .line 104
    .line 105
    :cond_5
    iget-object v1, p0, Luj;->n:Laae;

    .line 106
    .line 107
    :cond_6
    return-object v1
.end method

.method public final h(Ljava/util/List;IIILtj;ZLacvx;)Ljava/lang/Object;
    .locals 16

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v3, p1

    .line 4
    .line 5
    move/from16 v2, p2

    .line 6
    .line 7
    move/from16 v1, p3

    .line 8
    .line 9
    move/from16 v4, p4

    .line 10
    .line 11
    move/from16 v5, p6

    .line 12
    .line 13
    move-object/from16 v6, p7

    .line 14
    .line 15
    instance-of v7, v6, Ltv;

    .line 16
    .line 17
    if-eqz v7, :cond_0

    .line 18
    .line 19
    move-object v7, v6

    .line 20
    check-cast v7, Ltv;

    .line 21
    .line 22
    iget v8, v7, Ltv;->h:I

    .line 23
    .line 24
    const/high16 v9, -0x80000000

    .line 25
    .line 26
    and-int v10, v8, v9

    .line 27
    .line 28
    if-eqz v10, :cond_0

    .line 29
    .line 30
    sub-int/2addr v8, v9

    .line 31
    iput v8, v7, Ltv;->h:I

    .line 32
    .line 33
    goto :goto_0

    .line 34
    :cond_0
    new-instance v7, Ltv;

    .line 35
    .line 36
    invoke-direct {v7, v0, v6}, Ltv;-><init>(Luj;Lacvx;)V

    .line 37
    .line 38
    .line 39
    :goto_0
    iget-object v6, v7, Ltv;->f:Ljava/lang/Object;

    .line 40
    .line 41
    sget-object v8, Lacwf;->a:Lacwf;

    .line 42
    .line 43
    iget v9, v7, Ltv;->h:I

    .line 44
    .line 45
    const/4 v10, 0x4

    .line 46
    const/4 v11, 0x2

    .line 47
    const/4 v12, 0x1

    .line 48
    const/4 v13, 0x3

    .line 49
    const/4 v14, 0x0

    .line 50
    if-eqz v9, :cond_3

    .line 51
    .line 52
    if-eq v9, v12, :cond_2

    .line 53
    .line 54
    if-eq v9, v11, :cond_1

    .line 55
    .line 56
    if-eq v9, v13, :cond_2

    .line 57
    .line 58
    if-eq v9, v10, :cond_2

    .line 59
    .line 60
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 61
    .line 62
    const-string v1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 63
    .line 64
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 65
    .line 66
    .line 67
    throw v0

    .line 68
    :cond_1
    iget-boolean v1, v7, Ltv;->e:Z

    .line 69
    .line 70
    iget v2, v7, Ltv;->d:I

    .line 71
    .line 72
    iget v3, v7, Ltv;->c:I

    .line 73
    .line 74
    iget v4, v7, Ltv;->b:I

    .line 75
    .line 76
    iget-object v5, v7, Ltv;->i:Ltj;

    .line 77
    .line 78
    iget-object v9, v7, Ltv;->a:Ljava/lang/Object;

    .line 79
    .line 80
    invoke-static {v6}, Lacsp;->P(Ljava/lang/Object;)V

    .line 81
    .line 82
    .line 83
    move-object v15, v6

    .line 84
    move v6, v1

    .line 85
    move v1, v3

    .line 86
    move-object v3, v15

    .line 87
    move v15, v4

    .line 88
    move v4, v2

    .line 89
    move v2, v15

    .line 90
    goto/16 :goto_2

    .line 91
    .line 92
    :cond_2
    invoke-static {v6}, Lacsp;->P(Ljava/lang/Object;)V

    .line 93
    .line 94
    .line 95
    return-object v6

    .line 96
    :cond_3
    invoke-static {v6}, Lacsp;->P(Ljava/lang/Object;)V

    .line 97
    .line 98
    .line 99
    const-string v6, "CXCP"

    .line 100
    .line 101
    invoke-static {v6, v13}, Lamq;->f(Ljava/lang/String;I)Z

    .line 102
    .line 103
    .line 104
    move-result v6

    .line 105
    if-eqz v6, :cond_4

    .line 106
    .line 107
    invoke-static {v3}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 108
    .line 109
    .line 110
    :cond_4
    iput-object v14, v0, Luj;->n:Laae;

    .line 111
    .line 112
    sget-object v6, Ltk;->b:Ltk;

    .line 113
    .line 114
    invoke-interface {v3, v6}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 115
    .line 116
    .line 117
    move-result v6

    .line 118
    if-eqz v6, :cond_5

    .line 119
    .line 120
    if-nez p5, :cond_5

    .line 121
    .line 122
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 123
    .line 124
    const-string v1, "Must not be null for PipelineType.MAIN_CAPTURE"

    .line 125
    .line 126
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 127
    .line 128
    .line 129
    throw v0

    .line 130
    :cond_5
    if-ne v1, v13, :cond_6

    .line 131
    .line 132
    iput-object v14, v7, Ltv;->a:Ljava/lang/Object;

    .line 133
    .line 134
    iput-object v14, v7, Ltv;->i:Ltj;

    .line 135
    .line 136
    iput v2, v7, Ltv;->b:I

    .line 137
    .line 138
    iput v13, v7, Ltv;->c:I

    .line 139
    .line 140
    iput v4, v7, Ltv;->d:I

    .line 141
    .line 142
    iput-boolean v5, v7, Ltv;->e:Z

    .line 143
    .line 144
    iput v12, v7, Ltv;->h:I

    .line 145
    .line 146
    move-object/from16 v1, p5

    .line 147
    .line 148
    move v4, v5

    .line 149
    move-object v5, v7

    .line 150
    invoke-virtual/range {v0 .. v5}, Luj;->j(Ltj;ILjava/util/List;ZLacvx;)Ljava/lang/Object;

    .line 151
    .line 152
    .line 153
    move-result-object v6

    .line 154
    if-ne v6, v8, :cond_a

    .line 155
    .line 156
    goto/16 :goto_3

    .line 157
    .line 158
    :cond_6
    move v6, v5

    .line 159
    move-object/from16 v5, p5

    .line 160
    .line 161
    iput-object v3, v7, Ltv;->a:Ljava/lang/Object;

    .line 162
    .line 163
    iput-object v5, v7, Ltv;->i:Ltj;

    .line 164
    .line 165
    iput v2, v7, Ltv;->b:I

    .line 166
    .line 167
    iput v1, v7, Ltv;->c:I

    .line 168
    .line 169
    iput v4, v7, Ltv;->d:I

    .line 170
    .line 171
    iput-boolean v6, v7, Ltv;->e:Z

    .line 172
    .line 173
    iput v11, v7, Ltv;->h:I

    .line 174
    .line 175
    iget v9, v0, Luj;->g:I

    .line 176
    .line 177
    if-eq v9, v13, :cond_7

    .line 178
    .line 179
    if-eq v4, v12, :cond_7

    .line 180
    .line 181
    iget-object v9, v0, Luj;->l:Lsh;

    .line 182
    .line 183
    new-instance v11, Ladd;

    .line 184
    .line 185
    invoke-direct {v11, v0, v14, v12}, Ladd;-><init>(Luj;Lacvx;I)V

    .line 186
    .line 187
    .line 188
    invoke-interface {v9, v11, v7}, Lsh;->a(Lacxs;Lacvx;)Ljava/lang/Object;

    .line 189
    .line 190
    .line 191
    move-result-object v9

    .line 192
    goto :goto_1

    .line 193
    :cond_7
    sget-object v9, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 194
    .line 195
    :goto_1
    if-eq v9, v8, :cond_9

    .line 196
    .line 197
    move-object v15, v9

    .line 198
    move-object v9, v3

    .line 199
    move-object v3, v15

    .line 200
    :goto_2
    check-cast v3, Ljava/lang/Boolean;

    .line 201
    .line 202
    invoke-virtual {v3}, Ljava/lang/Boolean;->booleanValue()Z

    .line 203
    .line 204
    .line 205
    move-result v3

    .line 206
    if-eqz v3, :cond_8

    .line 207
    .line 208
    iput-object v14, v7, Ltv;->a:Ljava/lang/Object;

    .line 209
    .line 210
    iput-object v14, v7, Ltv;->i:Ltj;

    .line 211
    .line 212
    iput v2, v7, Ltv;->b:I

    .line 213
    .line 214
    iput v1, v7, Ltv;->c:I

    .line 215
    .line 216
    iput v4, v7, Ltv;->d:I

    .line 217
    .line 218
    iput-boolean v6, v7, Ltv;->e:Z

    .line 219
    .line 220
    iput v13, v7, Ltv;->h:I

    .line 221
    .line 222
    move-object/from16 p1, v0

    .line 223
    .line 224
    move/from16 p4, v1

    .line 225
    .line 226
    move/from16 p3, v2

    .line 227
    .line 228
    move-object/from16 p2, v5

    .line 229
    .line 230
    move/from16 p6, v6

    .line 231
    .line 232
    move-object/from16 p7, v7

    .line 233
    .line 234
    move-object/from16 p5, v9

    .line 235
    .line 236
    invoke-virtual/range {p1 .. p7}, Luj;->m(Ltj;IILjava/util/List;ZLacvx;)Ljava/lang/Object;

    .line 237
    .line 238
    .line 239
    move-result-object v6

    .line 240
    if-ne v6, v8, :cond_a

    .line 241
    .line 242
    goto :goto_3

    .line 243
    :cond_8
    move-object v0, v5

    .line 244
    move-object v5, v7

    .line 245
    iput-object v14, v5, Ltv;->a:Ljava/lang/Object;

    .line 246
    .line 247
    iput-object v14, v5, Ltv;->i:Ltj;

    .line 248
    .line 249
    iput v2, v5, Ltv;->b:I

    .line 250
    .line 251
    iput v1, v5, Ltv;->c:I

    .line 252
    .line 253
    iput v4, v5, Ltv;->d:I

    .line 254
    .line 255
    iput-boolean v6, v5, Ltv;->e:Z

    .line 256
    .line 257
    iput v10, v5, Ltv;->h:I

    .line 258
    .line 259
    move-object/from16 p1, p0

    .line 260
    .line 261
    move-object/from16 p2, v0

    .line 262
    .line 263
    move/from16 p4, v1

    .line 264
    .line 265
    move/from16 p3, v2

    .line 266
    .line 267
    move-object/from16 p7, v5

    .line 268
    .line 269
    move/from16 p6, v6

    .line 270
    .line 271
    move-object/from16 p5, v9

    .line 272
    .line 273
    invoke-virtual/range {p1 .. p7}, Luj;->e(Ltj;IILjava/util/List;ZLacvx;)Ljava/lang/Object;

    .line 274
    .line 275
    .line 276
    move-result-object v6

    .line 277
    if-ne v6, v8, :cond_a

    .line 278
    .line 279
    :cond_9
    :goto_3
    move-object v6, v8

    .line 280
    :cond_a
    return-object v6
.end method

.method public final i(ILacvx;)Ljava/lang/Object;
    .locals 5

    .line 1
    instance-of v0, p2, Ltz;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p2

    .line 6
    check-cast v0, Ltz;

    .line 7
    .line 8
    iget v1, v0, Ltz;->c:I

    .line 9
    .line 10
    const/high16 v2, -0x80000000

    .line 11
    .line 12
    and-int v3, v1, v2

    .line 13
    .line 14
    if-eqz v3, :cond_0

    .line 15
    .line 16
    sub-int/2addr v1, v2

    .line 17
    iput v1, v0, Ltz;->c:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Ltz;

    .line 21
    .line 22
    invoke-direct {v0, p0, p2}, Ltz;-><init>(Luj;Lacvx;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    iget-object p2, v0, Ltz;->a:Ljava/lang/Object;

    .line 26
    .line 27
    sget-object v1, Lacwf;->a:Lacwf;

    .line 28
    .line 29
    iget v2, v0, Ltz;->c:I

    .line 30
    .line 31
    const/4 v3, 0x0

    .line 32
    const/4 v4, 0x1

    .line 33
    if-eqz v2, :cond_2

    .line 34
    .line 35
    if-ne v2, v4, :cond_1

    .line 36
    .line 37
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 38
    .line 39
    .line 40
    goto :goto_1

    .line 41
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 42
    .line 43
    const-string p1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 44
    .line 45
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 46
    .line 47
    .line 48
    throw p0

    .line 49
    :cond_2
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 50
    .line 51
    .line 52
    if-eqz p1, :cond_3

    .line 53
    .line 54
    if-eq p1, v4, :cond_4

    .line 55
    .line 56
    const/4 p0, 0x2

    .line 57
    if-eq p1, p0, :cond_5

    .line 58
    .line 59
    const/4 p0, 0x3

    .line 60
    if-eq p1, p0, :cond_5

    .line 61
    .line 62
    new-instance p0, Ljava/lang/AssertionError;

    .line 63
    .line 64
    invoke-direct {p0, p1}, Ljava/lang/AssertionError;-><init>(I)V

    .line 65
    .line 66
    .line 67
    throw p0

    .line 68
    :cond_3
    iput v4, v0, Ltz;->c:I

    .line 69
    .line 70
    invoke-virtual {p0, v0}, Luj;->g(Lacvx;)Ljava/lang/Object;

    .line 71
    .line 72
    .line 73
    move-result-object p2

    .line 74
    if-eq p2, v1, :cond_6

    .line 75
    .line 76
    :goto_1
    check-cast p2, Laae;

    .line 77
    .line 78
    if-eqz p2, :cond_5

    .line 79
    .line 80
    sget-object p0, Landroid/hardware/camera2/CaptureResult;->CONTROL_AE_STATE:Landroid/hardware/camera2/CaptureResult$Key;

    .line 81
    .line 82
    const-string p1, "CONTROL_AE_STATE"

    .line 83
    .line 84
    invoke-static {p0, p1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 85
    .line 86
    .line 87
    invoke-interface {p2, p0}, Laae;->b(Landroid/hardware/camera2/CaptureResult$Key;)Ljava/lang/Object;

    .line 88
    .line 89
    .line 90
    move-result-object p0

    .line 91
    check-cast p0, Ljava/lang/Integer;

    .line 92
    .line 93
    if-eqz p0, :cond_5

    .line 94
    .line 95
    invoke-virtual {p0}, Ljava/lang/Integer;->intValue()I

    .line 96
    .line 97
    .line 98
    move-result p0

    .line 99
    const/4 p1, 0x4

    .line 100
    if-ne p0, p1, :cond_5

    .line 101
    .line 102
    :cond_4
    move v3, v4

    .line 103
    :cond_5
    invoke-static {v3}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 104
    .line 105
    .line 106
    move-result-object v1

    .line 107
    :cond_6
    return-object v1
.end method

.method public final j(Ltj;ILjava/util/List;ZLacvx;)Ljava/lang/Object;
    .locals 23

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move/from16 v1, p2

    .line 4
    .line 5
    move/from16 v2, p4

    .line 6
    .line 7
    move-object/from16 v3, p5

    .line 8
    .line 9
    instance-of v4, v3, Lub;

    .line 10
    .line 11
    if-eqz v4, :cond_0

    .line 12
    .line 13
    move-object v4, v3

    .line 14
    check-cast v4, Lub;

    .line 15
    .line 16
    iget v5, v4, Lub;->g:I

    .line 17
    .line 18
    const/high16 v6, -0x80000000

    .line 19
    .line 20
    and-int v7, v5, v6

    .line 21
    .line 22
    if-eqz v7, :cond_0

    .line 23
    .line 24
    sub-int/2addr v5, v6

    .line 25
    iput v5, v4, Lub;->g:I

    .line 26
    .line 27
    goto :goto_0

    .line 28
    :cond_0
    new-instance v4, Lub;

    .line 29
    .line 30
    invoke-direct {v4, v0, v3}, Lub;-><init>(Luj;Lacvx;)V

    .line 31
    .line 32
    .line 33
    :goto_0
    iget-object v3, v4, Lub;->e:Ljava/lang/Object;

    .line 34
    .line 35
    sget-object v5, Lacwf;->a:Lacwf;

    .line 36
    .line 37
    iget v6, v4, Lub;->g:I

    .line 38
    .line 39
    const/4 v7, 0x0

    .line 40
    const/4 v8, 0x2

    .line 41
    const/4 v9, 0x4

    .line 42
    const/4 v10, 0x1

    .line 43
    const-string v11, "CXCP"

    .line 44
    .line 45
    const/4 v12, 0x3

    .line 46
    const/4 v13, 0x0

    .line 47
    if-eqz v6, :cond_5

    .line 48
    .line 49
    if-eq v6, v10, :cond_4

    .line 50
    .line 51
    if-eq v6, v8, :cond_3

    .line 52
    .line 53
    if-eq v6, v12, :cond_2

    .line 54
    .line 55
    if-ne v6, v9, :cond_1

    .line 56
    .line 57
    iget-object v1, v4, Lub;->l:Lahe;

    .line 58
    .line 59
    :try_start_0
    invoke-static {v3}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 60
    .line 61
    .line 62
    goto/16 :goto_4

    .line 63
    .line 64
    :cond_1
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 65
    .line 66
    const-string v1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 67
    .line 68
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 69
    .line 70
    .line 71
    throw v0

    .line 72
    :cond_2
    iget-boolean v0, v4, Lub;->d:Z

    .line 73
    .line 74
    iget-boolean v1, v4, Lub;->c:Z

    .line 75
    .line 76
    iget v2, v4, Lub;->b:I

    .line 77
    .line 78
    iget-object v6, v4, Lub;->l:Lahe;

    .line 79
    .line 80
    iget-object v7, v4, Lub;->k:Lahe;

    .line 81
    .line 82
    iget-object v8, v4, Lub;->j:Luc;

    .line 83
    .line 84
    iget-object v14, v4, Lub;->i:Ltj;

    .line 85
    .line 86
    iget-object v15, v4, Lub;->a:Ljava/lang/Object;

    .line 87
    .line 88
    iget-object v9, v4, Lub;->h:Luj;

    .line 89
    .line 90
    :try_start_1
    invoke-static {v3}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 91
    .line 92
    .line 93
    move v3, v1

    .line 94
    move-object v1, v6

    .line 95
    goto/16 :goto_2

    .line 96
    .line 97
    :cond_3
    iget-object v0, v4, Lub;->k:Lahe;

    .line 98
    .line 99
    check-cast v0, Ljava/util/concurrent/CancellationException;

    .line 100
    .line 101
    invoke-static {v3}, Lacsp;->P(Ljava/lang/Object;)V

    .line 102
    .line 103
    .line 104
    goto/16 :goto_9

    .line 105
    .line 106
    :cond_4
    iget-boolean v1, v4, Lub;->d:Z

    .line 107
    .line 108
    iget-boolean v2, v4, Lub;->c:Z

    .line 109
    .line 110
    iget v6, v4, Lub;->b:I

    .line 111
    .line 112
    iget-object v9, v4, Lub;->j:Luc;

    .line 113
    .line 114
    iget-object v14, v4, Lub;->i:Ltj;

    .line 115
    .line 116
    iget-object v15, v4, Lub;->a:Ljava/lang/Object;

    .line 117
    .line 118
    iget-object v8, v4, Lub;->h:Luj;

    .line 119
    .line 120
    :try_start_2
    invoke-static {v3}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_2
    .catch Ljava/util/concurrent/CancellationException; {:try_start_2 .. :try_end_2} :catch_0

    .line 121
    .line 122
    .line 123
    move/from16 v22, v2

    .line 124
    .line 125
    move v2, v1

    .line 126
    move v1, v6

    .line 127
    move-object v6, v3

    .line 128
    move/from16 v3, v22

    .line 129
    .line 130
    move-object/from16 v22, v9

    .line 131
    .line 132
    move-object v9, v8

    .line 133
    move-object/from16 v8, v22

    .line 134
    .line 135
    goto :goto_1

    .line 136
    :catch_0
    move v0, v1

    .line 137
    move v1, v6

    .line 138
    goto/16 :goto_8

    .line 139
    .line 140
    :cond_5
    invoke-static {v3}, Lacsp;->P(Ljava/lang/Object;)V

    .line 141
    .line 142
    .line 143
    invoke-static {v11, v12}, Lamq;->f(Ljava/lang/String;I)Z

    .line 144
    .line 145
    .line 146
    new-instance v9, Luc;

    .line 147
    .line 148
    invoke-direct {v9, v0, v1, v13, v7}, Luc;-><init>(Luj;ILacvx;I)V

    .line 149
    .line 150
    .line 151
    invoke-static {v11, v12}, Lamq;->f(Ljava/lang/String;I)Z

    .line 152
    .line 153
    .line 154
    move-result v3

    .line 155
    if-eqz v3, :cond_6

    .line 156
    .line 157
    invoke-static/range {p3 .. p3}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 158
    .line 159
    .line 160
    :cond_6
    :try_start_3
    iget-object v3, v0, Luj;->d:Lsw;

    .line 161
    .line 162
    iput-object v0, v4, Lub;->h:Luj;
    :try_end_3
    .catch Ljava/util/concurrent/CancellationException; {:try_start_3 .. :try_end_3} :catch_3

    .line 163
    .line 164
    move-object/from16 v6, p3

    .line 165
    .line 166
    :try_start_4
    iput-object v6, v4, Lub;->a:Ljava/lang/Object;
    :try_end_4
    .catch Ljava/util/concurrent/CancellationException; {:try_start_4 .. :try_end_4} :catch_2

    .line 167
    .line 168
    move-object/from16 v8, p1

    .line 169
    .line 170
    :try_start_5
    iput-object v8, v4, Lub;->i:Ltj;

    .line 171
    .line 172
    iput-object v9, v4, Lub;->j:Luc;

    .line 173
    .line 174
    iput v1, v4, Lub;->b:I

    .line 175
    .line 176
    iput-boolean v2, v4, Lub;->c:Z

    .line 177
    .line 178
    iput-boolean v2, v4, Lub;->d:Z

    .line 179
    .line 180
    iput v10, v4, Lub;->g:I

    .line 181
    .line 182
    invoke-virtual {v3, v4}, Lsw;->a(Lacvx;)Ljava/lang/Object;

    .line 183
    .line 184
    .line 185
    move-result-object v3
    :try_end_5
    .catch Ljava/util/concurrent/CancellationException; {:try_start_5 .. :try_end_5} :catch_4

    .line 186
    if-eq v3, v5, :cond_13

    .line 187
    .line 188
    move-object v15, v6

    .line 189
    move-object v14, v8

    .line 190
    move-object v8, v9

    .line 191
    move-object v9, v0

    .line 192
    move-object v6, v3

    .line 193
    move v3, v2

    .line 194
    :goto_1
    :try_start_6
    check-cast v6, Lahe;
    :try_end_6
    .catch Ljava/util/concurrent/CancellationException; {:try_start_6 .. :try_end_6} :catch_1

    .line 195
    .line 196
    :try_start_7
    sget-object v7, Ltk;->a:Ltk;

    .line 197
    .line 198
    invoke-interface {v15, v7}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 199
    .line 200
    .line 201
    move-result v7

    .line 202
    if-eqz v7, :cond_7

    .line 203
    .line 204
    invoke-static {v11, v12}, Lamq;->f(Ljava/lang/String;I)Z

    .line 205
    .line 206
    .line 207
    iput-object v9, v4, Lub;->h:Luj;

    .line 208
    .line 209
    iput-object v15, v4, Lub;->a:Ljava/lang/Object;

    .line 210
    .line 211
    iput-object v14, v4, Lub;->i:Ltj;

    .line 212
    .line 213
    iput-object v8, v4, Lub;->j:Luc;

    .line 214
    .line 215
    iput-object v6, v4, Lub;->k:Lahe;

    .line 216
    .line 217
    iput-object v6, v4, Lub;->l:Lahe;

    .line 218
    .line 219
    iput v1, v4, Lub;->b:I

    .line 220
    .line 221
    iput-boolean v3, v4, Lub;->c:Z

    .line 222
    .line 223
    iput-boolean v2, v4, Lub;->d:Z

    .line 224
    .line 225
    iput v12, v4, Lub;->g:I

    .line 226
    .line 227
    invoke-virtual {v0, v1, v6, v4}, Luj;->p(ILahe;Lacvx;)Ljava/lang/Object;

    .line 228
    .line 229
    .line 230
    move-result-object v0
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_1

    .line 231
    if-eq v0, v5, :cond_13

    .line 232
    .line 233
    move v0, v2

    .line 234
    move-object v7, v6

    .line 235
    move v2, v1

    .line 236
    move-object v1, v7

    .line 237
    :goto_2
    :try_start_8
    invoke-static {v11, v12}, Lamq;->f(Ljava/lang/String;I)Z

    .line 238
    .line 239
    .line 240
    move-object v6, v7

    .line 241
    goto :goto_3

    .line 242
    :cond_7
    move v0, v2

    .line 243
    move v2, v1

    .line 244
    move-object v1, v6

    .line 245
    :goto_3
    sget-object v7, Ltk;->b:Ltk;

    .line 246
    .line 247
    invoke-interface {v15, v7}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 248
    .line 249
    .line 250
    move-result v7

    .line 251
    if-nez v7, :cond_a

    .line 252
    .line 253
    sget-object v7, Ltk;->c:Ltk;

    .line 254
    .line 255
    invoke-interface {v15, v7}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 256
    .line 257
    .line 258
    move-result v7

    .line 259
    if-eqz v7, :cond_9

    .line 260
    .line 261
    if-eqz v8, :cond_9

    .line 262
    .line 263
    invoke-static {v11, v12}, Lamq;->f(Ljava/lang/String;I)Z

    .line 264
    .line 265
    .line 266
    iget-object v7, v9, Luj;->d:Lsw;

    .line 267
    .line 268
    iget-boolean v7, v7, Lsw;->e:Z

    .line 269
    .line 270
    if-ne v10, v7, :cond_8

    .line 271
    .line 272
    move-object v6, v13

    .line 273
    :cond_8
    iput-object v13, v4, Lub;->h:Luj;

    .line 274
    .line 275
    iput-object v13, v4, Lub;->a:Ljava/lang/Object;

    .line 276
    .line 277
    iput-object v13, v4, Lub;->i:Ltj;

    .line 278
    .line 279
    iput-object v13, v4, Lub;->j:Luc;

    .line 280
    .line 281
    iput-object v13, v4, Lub;->k:Lahe;

    .line 282
    .line 283
    iput-object v1, v4, Lub;->l:Lahe;

    .line 284
    .line 285
    iput v2, v4, Lub;->b:I

    .line 286
    .line 287
    iput-boolean v3, v4, Lub;->c:Z

    .line 288
    .line 289
    iput-boolean v0, v4, Lub;->d:Z

    .line 290
    .line 291
    const/4 v0, 0x4

    .line 292
    iput v0, v4, Lub;->g:I

    .line 293
    .line 294
    invoke-interface {v8, v6, v4}, Lacxw;->a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 295
    .line 296
    .line 297
    move-result-object v0

    .line 298
    if-eq v0, v5, :cond_13

    .line 299
    .line 300
    :goto_4
    invoke-static {v11, v12}, Lamq;->f(Ljava/lang/String;I)Z

    .line 301
    .line 302
    .line 303
    :cond_9
    invoke-static {v13}, Ladcl;->q(Ljava/lang/Object;)Ladby;

    .line 304
    .line 305
    .line 306
    move-result-object v0

    .line 307
    invoke-static {v0}, Lzws;->aj(Ljava/lang/Object;)Ljava/util/List;

    .line 308
    .line 309
    .line 310
    move-result-object v5
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_0

    .line 311
    invoke-static {v1, v13}, Lzws;->w(Ljava/lang/AutoCloseable;Ljava/lang/Throwable;)V

    .line 312
    .line 313
    .line 314
    return-object v5

    .line 315
    :cond_a
    :try_start_9
    invoke-static {v11, v12}, Lamq;->f(Ljava/lang/String;I)Z

    .line 316
    .line 317
    .line 318
    if-eqz v14, :cond_d

    .line 319
    .line 320
    invoke-direct {v9, v6, v14}, Luj;->t(Lahe;Ltj;)Lactk;

    .line 321
    .line 322
    .line 323
    move-result-object v2

    .line 324
    invoke-static {v11, v12}, Lamq;->f(Ljava/lang/String;I)Z
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_0

    .line 325
    .line 326
    .line 327
    invoke-static {v1, v13}, Lzws;->w(Ljava/lang/AutoCloseable;Ljava/lang/Throwable;)V

    .line 328
    .line 329
    .line 330
    iget-object v1, v2, Lactk;->a:Ljava/lang/Object;

    .line 331
    .line 332
    iget-object v2, v2, Lactk;->b:Ljava/lang/Object;

    .line 333
    .line 334
    move-object v5, v1

    .line 335
    check-cast v5, Ljava/util/List;

    .line 336
    .line 337
    check-cast v2, Ljava/lang/Boolean;

    .line 338
    .line 339
    invoke-virtual {v2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 340
    .line 341
    .line 342
    move-result v17

    .line 343
    if-nez v17, :cond_c

    .line 344
    .line 345
    sget-object v1, Ltk;->c:Ltk;

    .line 346
    .line 347
    invoke-interface {v15, v1}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 348
    .line 349
    .line 350
    move-result v1

    .line 351
    if-eqz v1, :cond_b

    .line 352
    .line 353
    if-nez v8, :cond_c

    .line 354
    .line 355
    :cond_b
    if-eqz v0, :cond_13

    .line 356
    .line 357
    move/from16 v20, v10

    .line 358
    .line 359
    goto :goto_5

    .line 360
    :cond_c
    move/from16 v20, v0

    .line 361
    .line 362
    :goto_5
    iget-object v0, v9, Luj;->h:Laalt;

    .line 363
    .line 364
    iget-object v0, v0, Laalt;->b:Ljava/lang/Object;

    .line 365
    .line 366
    new-instance v14, Ltu;

    .line 367
    .line 368
    const/16 v21, 0x0

    .line 369
    .line 370
    move-object/from16 v19, v8

    .line 371
    .line 372
    move-object/from16 v16, v9

    .line 373
    .line 374
    move-object/from16 v18, v15

    .line 375
    .line 376
    move-object v15, v5

    .line 377
    invoke-direct/range {v14 .. v21}, Ltu;-><init>(Ljava/util/List;Luj;ZLjava/util/List;Lacxw;ZLacvx;)V

    .line 378
    .line 379
    .line 380
    const/4 v1, 0x4

    .line 381
    invoke-static {v0, v13, v1, v14, v10}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    .line 382
    .line 383
    .line 384
    return-object v5

    .line 385
    :cond_d
    :try_start_a
    const-string v0, "Required value was null."

    .line 386
    .line 387
    new-instance v2, Ljava/lang/IllegalStateException;

    .line 388
    .line 389
    invoke-direct {v2, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 390
    .line 391
    .line 392
    throw v2
    :try_end_a
    .catchall {:try_start_a .. :try_end_a} :catchall_0

    .line 393
    :catchall_0
    move-exception v0

    .line 394
    move-object v6, v1

    .line 395
    goto :goto_6

    .line 396
    :catchall_1
    move-exception v0

    .line 397
    :goto_6
    move-object v1, v0

    .line 398
    :try_start_b
    throw v1
    :try_end_b
    .catchall {:try_start_b .. :try_end_b} :catchall_2

    .line 399
    :catchall_2
    move-exception v0

    .line 400
    invoke-static {v6, v1}, Lzws;->w(Ljava/lang/AutoCloseable;Ljava/lang/Throwable;)V

    .line 401
    .line 402
    .line 403
    throw v0

    .line 404
    :catch_1
    move v0, v2

    .line 405
    move v2, v3

    .line 406
    move-object v9, v8

    .line 407
    goto :goto_8

    .line 408
    :catch_2
    move-object/from16 v8, p1

    .line 409
    .line 410
    goto :goto_7

    .line 411
    :catch_3
    move-object/from16 v8, p1

    .line 412
    .line 413
    move-object/from16 v6, p3

    .line 414
    .line 415
    :catch_4
    :goto_7
    move v0, v2

    .line 416
    move-object v15, v6

    .line 417
    move-object v14, v8

    .line 418
    :goto_8
    const/4 v3, 0x4

    .line 419
    invoke-static {v11, v3}, Lamq;->f(Ljava/lang/String;I)Z

    .line 420
    .line 421
    .line 422
    move-result v3

    .line 423
    if-eqz v3, :cond_e

    .line 424
    .line 425
    const-string v3, "CapturePipeline#List<PipelineTask>.invoke: CameraGraph.Session could not be acquired, requests may need re-submission"

    .line 426
    .line 427
    invoke-static {v11, v3}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 428
    .line 429
    .line 430
    :cond_e
    sget-object v3, Ltk;->a:Ltk;

    .line 431
    .line 432
    invoke-interface {v15, v3}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 433
    .line 434
    .line 435
    move-result v3

    .line 436
    if-nez v3, :cond_10

    .line 437
    .line 438
    sget-object v3, Ltk;->b:Ltk;

    .line 439
    .line 440
    invoke-interface {v15, v3}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 441
    .line 442
    .line 443
    move-result v3

    .line 444
    if-nez v3, :cond_10

    .line 445
    .line 446
    sget-object v3, Ltk;->c:Ltk;

    .line 447
    .line 448
    invoke-interface {v15, v3}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 449
    .line 450
    .line 451
    move-result v3

    .line 452
    if-eqz v3, :cond_10

    .line 453
    .line 454
    if-eqz v9, :cond_f

    .line 455
    .line 456
    invoke-static {v11, v12}, Lamq;->f(Ljava/lang/String;I)Z

    .line 457
    .line 458
    .line 459
    iput-object v13, v4, Lub;->h:Luj;

    .line 460
    .line 461
    iput-object v13, v4, Lub;->a:Ljava/lang/Object;

    .line 462
    .line 463
    iput-object v13, v4, Lub;->i:Ltj;

    .line 464
    .line 465
    iput-object v13, v4, Lub;->j:Luc;

    .line 466
    .line 467
    iput-object v13, v4, Lub;->k:Lahe;

    .line 468
    .line 469
    iput v1, v4, Lub;->b:I

    .line 470
    .line 471
    iput-boolean v2, v4, Lub;->c:Z

    .line 472
    .line 473
    iput-boolean v0, v4, Lub;->d:Z

    .line 474
    .line 475
    const/4 v0, 0x2

    .line 476
    iput v0, v4, Lub;->g:I

    .line 477
    .line 478
    invoke-interface {v9, v13, v4}, Lacxw;->a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 479
    .line 480
    .line 481
    move-result-object v0

    .line 482
    if-eq v0, v5, :cond_13

    .line 483
    .line 484
    :goto_9
    invoke-static {v11, v12}, Lamq;->f(Ljava/lang/String;I)Z

    .line 485
    .line 486
    .line 487
    :cond_f
    invoke-static {v13}, Ladcl;->q(Ljava/lang/Object;)Ladby;

    .line 488
    .line 489
    .line 490
    move-result-object v0

    .line 491
    invoke-static {v0}, Lzws;->aj(Ljava/lang/Object;)Ljava/util/List;

    .line 492
    .line 493
    .line 494
    move-result-object v0

    .line 495
    goto :goto_b

    .line 496
    :cond_10
    if-eqz v14, :cond_11

    .line 497
    .line 498
    iget-object v0, v14, Ltj;->a:Ljava/util/List;

    .line 499
    .line 500
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 501
    .line 502
    .line 503
    move-result v10

    .line 504
    :cond_11
    new-instance v0, Ljava/util/ArrayList;

    .line 505
    .line 506
    invoke-direct {v0, v10}, Ljava/util/ArrayList;-><init>(I)V

    .line 507
    .line 508
    .line 509
    :goto_a
    if-ge v7, v10, :cond_12

    .line 510
    .line 511
    new-instance v1, Ladby;

    .line 512
    .line 513
    invoke-direct {v1}, Ladby;-><init>()V

    .line 514
    .line 515
    .line 516
    new-instance v2, Lamf;

    .line 517
    .line 518
    const-string v3, "Capture request is cancelled because camera is closed"

    .line 519
    .line 520
    invoke-direct {v2, v12, v3, v13}, Lamf;-><init>(ILjava/lang/String;Ljava/lang/Throwable;)V

    .line 521
    .line 522
    .line 523
    invoke-virtual {v1, v2}, Ladby;->c(Ljava/lang/Throwable;)Z

    .line 524
    .line 525
    .line 526
    invoke-virtual {v0, v1}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 527
    .line 528
    .line 529
    add-int/lit8 v7, v7, 0x1

    .line 530
    .line 531
    goto :goto_a

    .line 532
    :cond_12
    :goto_b
    move-object v5, v0

    .line 533
    :cond_13
    return-object v5
.end method

.method public final k(Ljava/util/List;ILaqz;IIIZLacvx;)Ljava/lang/Object;
    .locals 3

    .line 1
    const/4 v0, 0x3

    .line 2
    new-array v0, v0, [Ltk;

    .line 3
    .line 4
    const/4 v1, 0x0

    .line 5
    sget-object v2, Ltk;->a:Ltk;

    .line 6
    .line 7
    aput-object v2, v0, v1

    .line 8
    .line 9
    const/4 v1, 0x1

    .line 10
    sget-object v2, Ltk;->b:Ltk;

    .line 11
    .line 12
    aput-object v2, v0, v1

    .line 13
    .line 14
    const/4 v1, 0x2

    .line 15
    sget-object v2, Ltk;->c:Ltk;

    .line 16
    .line 17
    aput-object v2, v0, v1

    .line 18
    .line 19
    invoke-static {v0}, Lzws;->al([Ljava/lang/Object;)Ljava/util/List;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    move v1, p2

    .line 24
    move p2, p4

    .line 25
    move p4, p5

    .line 26
    new-instance p5, Ltj;

    .line 27
    .line 28
    invoke-direct {p5, p1, v1, p3}, Ltj;-><init>(Ljava/util/List;ILaqz;)V

    .line 29
    .line 30
    .line 31
    move p3, p6

    .line 32
    move p6, p7

    .line 33
    move-object p7, p8

    .line 34
    move-object p1, v0

    .line 35
    invoke-virtual/range {p0 .. p7}, Luj;->h(Ljava/util/List;IIILtj;ZLacvx;)Ljava/lang/Object;

    .line 36
    .line 37
    .line 38
    move-result-object p0

    .line 39
    return-object p0
.end method

.method public final l(Ltj;IJLjava/util/List;ZZLacvx;)Ljava/lang/Object;
    .locals 28

    move-object/from16 v2, p0

    move-object/from16 v8, p1

    move/from16 v9, p7

    move-object/from16 v0, p8

    instance-of v1, v0, Lue;

    if-eqz v1, :cond_0

    move-object v1, v0

    check-cast v1, Lue;

    .line 1
    iget v3, v1, Lue;->l:I

    const/high16 v4, -0x80000000

    and-int v5, v3, v4

    if-eqz v5, :cond_0

    sub-int/2addr v3, v4

    iput v3, v1, Lue;->l:I

    goto :goto_0

    .line 2
    :cond_0
    new-instance v1, Lue;

    invoke-direct {v1, v2, v0}, Lue;-><init>(Luj;Lacvx;)V

    :goto_0
    move-object v10, v1

    .line 3
    iget-object v0, v10, Lue;->j:Ljava/lang/Object;

    sget-object v11, Lacwf;->a:Lacwf;

    iget v1, v10, Lue;->l:I

    const-string v4, "CXCP"

    packed-switch v1, :pswitch_data_0

    .line 4
    new-instance v0, Ljava/lang/IllegalStateException;

    const-string v1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 5
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    throw v0

    .line 6
    :pswitch_0
    iget-object v1, v10, Lue;->r:Lahe;

    .line 7
    :try_start_0
    invoke-static {v0}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_4

    move-object v12, v1

    move-object v1, v4

    goto/16 :goto_15

    :pswitch_1
    iget-boolean v1, v10, Lue;->i:Z

    iget v2, v10, Lue;->e:I

    iget v6, v10, Lue;->d:I

    iget v7, v10, Lue;->c:I

    iget-boolean v8, v10, Lue;->h:Z

    iget-boolean v9, v10, Lue;->g:Z

    move v12, v6

    iget-wide v5, v10, Lue;->f:J

    iget v14, v10, Lue;->b:I

    iget-object v13, v10, Lue;->r:Lahe;

    iget-object v15, v10, Lue;->q:Lahe;

    iget-object v3, v10, Lue;->p:Luf;

    move-object/from16 v17, v0

    iget-object v0, v10, Lue;->o:Ltj;

    move-object/from16 p0, v0

    iget-object v0, v10, Lue;->a:Ljava/lang/Object;

    move-object/from16 p1, v0

    iget-object v0, v10, Lue;->n:Luj;

    :try_start_1
    invoke-static/range {v17 .. v17}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    move/from16 v17, v2

    move-object v2, v11

    move v11, v14

    move-object v14, v10

    move v10, v9

    move v9, v8

    move-object/from16 v8, p0

    move-object/from16 p0, p1

    move-object/from16 p1, v13

    move-object/from16 v24, v4

    move-object v4, v0

    move-object/from16 v25, v3

    move v3, v1

    move-object/from16 v1, v24

    move-wide/from16 v26, v5

    move-object/from16 v5, v25

    move v6, v12

    move-wide/from16 v12, v26

    goto/16 :goto_10

    :catchall_0
    move-exception v0

    move-object v1, v0

    move-object v12, v13

    goto/16 :goto_18

    :pswitch_2
    move-object/from16 v17, v0

    iget-boolean v0, v10, Lue;->i:Z

    iget v1, v10, Lue;->e:I

    iget v2, v10, Lue;->d:I

    iget v3, v10, Lue;->c:I

    iget-boolean v5, v10, Lue;->h:Z

    iget-boolean v6, v10, Lue;->g:Z

    iget-wide v7, v10, Lue;->f:J

    iget v9, v10, Lue;->b:I

    iget-object v12, v10, Lue;->r:Lahe;

    iget-object v13, v10, Lue;->q:Lahe;

    iget-object v14, v10, Lue;->p:Luf;

    iget-object v15, v10, Lue;->o:Ltj;

    move/from16 p0, v0

    iget-object v0, v10, Lue;->a:Ljava/lang/Object;

    move-object/from16 p1, v0

    iget-object v0, v10, Lue;->n:Luj;

    :try_start_2
    invoke-static/range {v17 .. v17}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_5

    move/from16 v17, v1

    move-object v1, v4

    move/from16 v19, v9

    move-object v4, v0

    move/from16 v24, v3

    move/from16 v3, p0

    move-object/from16 p0, p1

    move/from16 v25, v6

    move v6, v2

    move-object v2, v11

    move-object v11, v14

    move-object v14, v10

    move-wide v9, v7

    move/from16 v7, v24

    move/from16 v8, v25

    goto/16 :goto_f

    :pswitch_3
    move-object/from16 v17, v0

    iget-boolean v0, v10, Lue;->i:Z

    iget v1, v10, Lue;->e:I

    iget v2, v10, Lue;->d:I

    iget v3, v10, Lue;->c:I

    iget-boolean v5, v10, Lue;->h:Z

    iget-boolean v6, v10, Lue;->g:Z

    iget-wide v7, v10, Lue;->f:J

    iget v9, v10, Lue;->b:I

    iget-object v12, v10, Lue;->r:Lahe;

    iget-object v13, v10, Lue;->q:Lahe;

    iget-object v14, v10, Lue;->p:Luf;

    iget-object v15, v10, Lue;->o:Ltj;

    move/from16 p0, v0

    iget-object v0, v10, Lue;->a:Ljava/lang/Object;

    move-object/from16 p1, v0

    iget-object v0, v10, Lue;->n:Luj;

    :try_start_3
    invoke-static/range {v17 .. v17}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_5

    move-object/from16 v22, v4

    move-object v4, v0

    move-object/from16 v0, v17

    move-wide/from16 v17, v7

    move v7, v3

    move v8, v6

    move/from16 v3, p0

    move v6, v2

    move-object v2, v11

    move-object v11, v14

    move v14, v1

    move-object/from16 v1, p1

    goto/16 :goto_e

    :pswitch_4
    move-object/from16 v17, v0

    iget-boolean v0, v10, Lue;->i:Z

    iget v1, v10, Lue;->e:I

    iget v3, v10, Lue;->d:I

    iget v5, v10, Lue;->c:I

    iget-boolean v6, v10, Lue;->h:Z

    iget-boolean v7, v10, Lue;->g:Z

    iget-wide v8, v10, Lue;->f:J

    iget v12, v10, Lue;->b:I

    iget-object v13, v10, Lue;->s:Lahe;

    iget-object v15, v10, Lue;->r:Lahe;

    iget-object v14, v10, Lue;->q:Lahe;

    move/from16 p1, v0

    iget-object v0, v10, Lue;->p:Luf;

    move-object/from16 p2, v0

    iget-object v0, v10, Lue;->o:Ltj;

    move-object/from16 p3, v0

    iget-object v0, v10, Lue;->a:Ljava/lang/Object;

    move-object/from16 p4, v0

    iget-object v0, v10, Lue;->n:Luj;

    :try_start_4
    invoke-static/range {v17 .. v17}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_3

    move/from16 v22, p1

    move-object/from16 p1, p4

    move v2, v3

    move-object v3, v11

    move-object v11, v13

    move-object/from16 v17, v14

    move v14, v1

    move-object v1, v4

    move-object v4, v0

    move-wide/from16 v24, v8

    move-object/from16 v8, p3

    move v9, v12

    move-wide/from16 v12, v24

    goto/16 :goto_c

    :pswitch_5
    move-object/from16 v17, v0

    iget-boolean v0, v10, Lue;->i:Z

    iget v1, v10, Lue;->e:I

    iget v3, v10, Lue;->d:I

    iget v5, v10, Lue;->c:I

    iget-boolean v6, v10, Lue;->h:Z

    iget-boolean v7, v10, Lue;->g:Z

    iget-wide v8, v10, Lue;->f:J

    iget v13, v10, Lue;->b:I

    iget-object v14, v10, Lue;->s:Lahe;

    iget-object v15, v10, Lue;->r:Lahe;

    iget-object v12, v10, Lue;->q:Lahe;

    move/from16 p1, v0

    iget-object v0, v10, Lue;->p:Luf;

    move-object/from16 p2, v0

    iget-object v0, v10, Lue;->o:Ltj;

    move-object/from16 p3, v0

    iget-object v0, v10, Lue;->a:Ljava/lang/Object;

    move-object/from16 p4, v0

    iget-object v0, v10, Lue;->n:Luj;

    move-object/from16 p5, v0

    iget-object v0, v10, Lue;->m:Ltj;

    :try_start_5
    invoke-static/range {v17 .. v17}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_3

    move-object/from16 v22, v4

    move-object v2, v11

    move-object v11, v12

    move/from16 v17, v13

    move-object/from16 v20, v14

    move-object/from16 v21, v15

    move/from16 v14, p1

    move-object/from16 v4, p5

    move v15, v7

    move-wide v12, v8

    move-object/from16 v8, p3

    move-object/from16 v7, p4

    move v9, v6

    move v6, v3

    move-object/from16 v3, p2

    goto/16 :goto_7

    :pswitch_6
    move-object/from16 v17, v0

    .line 8
    iget-object v0, v10, Lue;->q:Lahe;

    .line 9
    check-cast v0, Ljava/util/concurrent/CancellationException;

    invoke-static/range {v17 .. v17}, Lacsp;->P(Ljava/lang/Object;)V

    move-object v1, v4

    const/4 v3, 0x0

    goto/16 :goto_1b

    :pswitch_7
    move-object/from16 v17, v0

    iget-boolean v0, v10, Lue;->i:Z

    iget v1, v10, Lue;->e:I

    iget v3, v10, Lue;->d:I

    iget v5, v10, Lue;->c:I

    iget-boolean v6, v10, Lue;->h:Z

    iget-boolean v7, v10, Lue;->g:Z

    iget-wide v8, v10, Lue;->f:J

    iget v12, v10, Lue;->b:I

    iget-object v13, v10, Lue;->p:Luf;

    iget-object v14, v10, Lue;->o:Ltj;

    iget-object v15, v10, Lue;->a:Ljava/lang/Object;

    move/from16 p1, v0

    iget-object v0, v10, Lue;->n:Luj;

    move-object/from16 p2, v0

    iget-object v0, v10, Lue;->m:Ltj;

    :try_start_6
    invoke-static/range {v17 .. v17}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_6
    .catch Ljava/util/concurrent/CancellationException; {:try_start_6 .. :try_end_6} :catch_0

    move-object/from16 v20, v15

    move v15, v7

    move-object/from16 v7, v20

    move/from16 v20, v5

    move-object/from16 v21, v11

    move v11, v12

    move v5, v1

    move-object/from16 v24, v4

    move-object/from16 v4, p2

    move/from16 v25, v6

    move v6, v3

    move-object v3, v13

    move-wide v12, v8

    move-object v8, v14

    move-object/from16 v14, v24

    move/from16 v9, v25

    goto/16 :goto_5

    :catch_0
    move v0, v5

    move v5, v1

    move-object v1, v4

    move v4, v0

    move-object v0, v15

    move v15, v7

    move-object v7, v0

    move-object v2, v11

    move v11, v12

    move-object v0, v13

    move-wide v12, v8

    move-object v8, v14

    move v9, v6

    move-object v14, v10

    move/from16 v10, p1

    move v6, v3

    goto/16 :goto_1a

    :pswitch_8
    move-object/from16 v17, v0

    invoke-static/range {v17 .. v17}, Lacsp;->P(Ljava/lang/Object;)V

    const/4 v0, 0x3

    .line 10
    invoke-static {v4, v0}, Lamq;->f(Ljava/lang/String;I)Z

    iget-object v1, v2, Luj;->e:Lvp;

    if-eqz v1, :cond_1

    iget-boolean v1, v1, Lvp;->d:Z

    const/4 v3, 0x1

    if-ne v1, v3, :cond_1

    const/4 v6, 0x1

    goto :goto_1

    :cond_1
    const/4 v6, 0x0

    :goto_1
    iget-object v1, v2, Luj;->a:Lwn;

    iget-object v1, v1, Lwn;->a:Lcdr;

    .line 11
    invoke-virtual {v1}, Lcdo;->c()Ljava/lang/Object;

    move-result-object v1

    check-cast v1, Ljava/lang/Integer;

    if-eqz v1, :cond_2

    invoke-virtual {v1}, Ljava/lang/Integer;->intValue()I

    move-result v1

    if-nez v1, :cond_2

    const/4 v1, 0x1

    goto :goto_2

    :cond_2
    const/4 v1, 0x0

    :goto_2
    if-nez v1, :cond_4

    if-nez p2, :cond_3

    move/from16 v16, v0

    const/4 v3, 0x0

    goto :goto_3

    :cond_3
    move/from16 v3, p2

    move/from16 v16, v0

    const/4 v5, 0x0

    goto :goto_4

    :cond_4
    move/from16 v3, p2

    move/from16 v16, v0

    :goto_3
    const/4 v5, 0x1

    :goto_4
    new-instance v0, Luf;

    const/4 v7, 0x0

    move-object v14, v4

    move/from16 v13, v16

    move v4, v3

    move/from16 v3, p6

    .line 12
    invoke-direct/range {v0 .. v7}, Luf;-><init>(ZLuj;ZIZZLacvx;)V

    .line 13
    invoke-static {v14, v13}, Lamq;->f(Ljava/lang/String;I)Z

    move-result v3

    if-eqz v3, :cond_5

    .line 14
    invoke-static/range {p5 .. p5}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    :cond_5
    :try_start_7
    iget-object v3, v2, Luj;->d:Lsw;

    iput-object v8, v10, Lue;->m:Ltj;

    iput-object v2, v10, Lue;->n:Luj;
    :try_end_7
    .catch Ljava/util/concurrent/CancellationException; {:try_start_7 .. :try_end_7} :catch_3

    move-object/from16 v7, p5

    :try_start_8
    iput-object v7, v10, Lue;->a:Ljava/lang/Object;

    iput-object v8, v10, Lue;->o:Ltj;

    iput-object v0, v10, Lue;->p:Luf;

    iput v4, v10, Lue;->b:I
    :try_end_8
    .catch Ljava/util/concurrent/CancellationException; {:try_start_8 .. :try_end_8} :catch_2

    move-wide/from16 v12, p3

    :try_start_9
    iput-wide v12, v10, Lue;->f:J
    :try_end_9
    .catch Ljava/util/concurrent/CancellationException; {:try_start_9 .. :try_end_9} :catch_4

    move/from16 v15, p6

    :try_start_a
    iput-boolean v15, v10, Lue;->g:Z

    iput-boolean v9, v10, Lue;->h:Z

    iput v6, v10, Lue;->c:I

    iput v1, v10, Lue;->d:I

    iput v5, v10, Lue;->e:I

    iput-boolean v9, v10, Lue;->i:Z
    :try_end_a
    .catch Ljava/util/concurrent/CancellationException; {:try_start_a .. :try_end_a} :catch_5

    move-object/from16 v17, v0

    const/4 v0, 0x1

    :try_start_b
    iput v0, v10, Lue;->l:I

    .line 15
    invoke-virtual {v3, v10}, Lsw;->a(Lacvx;)Ljava/lang/Object;

    move-result-object v0
    :try_end_b
    .catch Ljava/util/concurrent/CancellationException; {:try_start_b .. :try_end_b} :catch_6

    if-eq v0, v11, :cond_1f

    move/from16 v20, v6

    move/from16 p1, v9

    move-object/from16 v21, v11

    move-object/from16 v3, v17

    move-object/from16 v17, v0

    move v6, v1

    move v11, v4

    move-object v0, v8

    move-object v4, v2

    .line 16
    :goto_5
    :try_start_c
    move-object/from16 v1, v17

    check-cast v1, Lahe;
    :try_end_c
    .catch Ljava/util/concurrent/CancellationException; {:try_start_c .. :try_end_c} :catch_1

    move/from16 v17, v5

    :try_start_d
    sget-object v5, Ltk;->a:Ltk;

    .line 17
    invoke-interface {v7, v5}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    move-result v5

    if-eqz v5, :cond_11

    const/4 v5, 0x3

    .line 18
    invoke-static {v14, v5}, Lamq;->f(Ljava/lang/String;I)Z

    if-eqz v20, :cond_9

    .line 19
    invoke-static {v14, v5}, Lamq;->f(Ljava/lang/String;I)Z

    iget-object v5, v2, Luj;->e:Lvp;

    if-eqz v5, :cond_7

    move-object/from16 v22, v14

    iget-object v14, v2, Luj;->d:Lsw;

    iget-boolean v14, v14, Lsw;->e:Z

    const/4 v2, 0x1

    if-eq v2, v14, :cond_6

    move-object v2, v1

    goto :goto_6

    :cond_6
    const/4 v2, 0x0

    .line 20
    :goto_6
    invoke-virtual {v5, v2}, Lvp;->h(Lahe;)Ladco;

    move-result-object v2

    iput-object v0, v10, Lue;->m:Ltj;

    iput-object v4, v10, Lue;->n:Luj;

    iput-object v7, v10, Lue;->a:Ljava/lang/Object;

    iput-object v8, v10, Lue;->o:Ltj;

    iput-object v3, v10, Lue;->p:Luf;

    iput-object v1, v10, Lue;->q:Lahe;

    iput-object v1, v10, Lue;->r:Lahe;

    iput-object v1, v10, Lue;->s:Lahe;

    iput v11, v10, Lue;->b:I

    iput-wide v12, v10, Lue;->f:J

    iput-boolean v15, v10, Lue;->g:Z

    iput-boolean v9, v10, Lue;->h:Z

    const/4 v5, 0x1

    iput v5, v10, Lue;->c:I

    iput v6, v10, Lue;->d:I

    move/from16 v5, v17

    iput v5, v10, Lue;->e:I

    move/from16 v14, p1

    iput-boolean v14, v10, Lue;->i:Z

    move-object/from16 v17, v0

    const/4 v0, 0x3

    iput v0, v10, Lue;->l:I

    .line 21
    invoke-interface {v2, v10}, Ladco;->o(Lacvx;)Ljava/lang/Object;

    move-result-object v0
    :try_end_d
    .catchall {:try_start_d .. :try_end_d} :catchall_6

    move-object/from16 v2, v21

    if-eq v0, v2, :cond_19

    move-object/from16 v21, v1

    move-object/from16 v0, v17

    move v1, v5

    move/from16 v17, v11

    move/from16 v5, v20

    move-object/from16 v11, v21

    move-object/from16 v20, v11

    :goto_7
    move-object/from16 p1, v21

    move/from16 v21, v5

    move v5, v1

    goto :goto_8

    :cond_7
    move-object/from16 v22, v14

    move/from16 v5, v17

    move-object/from16 v2, v21

    move/from16 v14, p1

    move-object/from16 p1, v1

    move/from16 v21, v20

    move-object/from16 v20, p1

    move/from16 v17, v11

    move-object/from16 v11, v20

    :goto_8
    move-object/from16 p2, v3

    move-object/from16 v3, v22

    const/4 v1, 0x3

    .line 22
    :try_start_e
    invoke-static {v3, v1}, Lamq;->f(Ljava/lang/String;I)Z

    if-eqz v0, :cond_8

    move-object/from16 v1, p0

    move-object/from16 p3, v4

    iget-object v4, v1, Luj;->e:Lvp;

    .line 23
    invoke-virtual {v4}, Lvp;->c()I

    move-result v4

    new-instance v1, Lsx;

    .line 24
    invoke-direct {v1}, Lsx;-><init>()V

    move/from16 p4, v5

    iget-object v5, v0, Ltj;->c:Laqz;

    .line 25
    invoke-virtual {v1, v5}, Lsx;->b(Laqz;)V

    .line 26
    sget-object v5, Landroid/hardware/camera2/CaptureRequest;->CONTROL_AE_MODE:Landroid/hardware/camera2/CaptureRequest$Key;

    move/from16 p5, v6

    const-string v6, "CONTROL_AE_MODE"

    invoke-static {v5, v6}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    new-instance v6, Ljava/lang/Integer;

    .line 27
    invoke-direct {v6, v4}, Ljava/lang/Integer;-><init>(I)V

    .line 28
    invoke-virtual {v1, v5, v6}, Lsx;->c(Landroid/hardware/camera2/CaptureRequest$Key;Ljava/lang/Object;)V

    .line 29
    invoke-virtual {v1}, Lsx;->a()Lsy;

    move-result-object v1

    iput-object v1, v0, Ltj;->c:Laqz;
    :try_end_e
    .catchall {:try_start_e .. :try_end_e} :catchall_2

    goto :goto_9

    :cond_8
    move-object/from16 p3, v4

    move/from16 p4, v5

    move/from16 p5, v6

    :goto_9
    move/from16 v0, v21

    move-object/from16 v21, v2

    move-object v2, v11

    move-object/from16 v11, v20

    move/from16 v20, v9

    move/from16 v9, v17

    move/from16 v17, v0

    move-object/from16 v0, p0

    move-object/from16 v6, p1

    move-object/from16 v1, p2

    move-object/from16 v4, p3

    move/from16 v5, p4

    move/from16 p1, p5

    goto :goto_a

    :cond_9
    move-object v0, v2

    move/from16 v5, v17

    move-object/from16 v17, v3

    move-object v3, v14

    move/from16 v14, p1

    move-object v2, v1

    move/from16 p1, v6

    move-object v6, v2

    move-object/from16 v1, v17

    move/from16 v17, v20

    move/from16 v20, v9

    move v9, v11

    move-object v11, v6

    :goto_a
    if-eqz p1, :cond_c

    move/from16 v22, v14

    const/4 v14, 0x3

    .line 30
    :try_start_f
    invoke-static {v3, v14}, Lamq;->f(Ljava/lang/String;I)Z

    iget-object v14, v0, Luj;->a:Lwn;

    move-object/from16 v23, v3

    iget-object v3, v0, Luj;->d:Lsw;

    iget-boolean v3, v3, Lsw;->e:Z

    const/4 v0, 0x1

    if-eq v0, v3, :cond_a

    move-object v3, v11

    goto :goto_b

    :cond_a
    const/4 v3, 0x0

    :goto_b
    move/from16 v19, v5

    move/from16 p2, v15

    const/4 v5, 0x2

    const/4 v15, 0x0

    .line 31
    invoke-virtual {v14, v5, v0, v15, v3}, Lwn;->c(IZZLahe;)Ladco;

    move-result-object v3

    const/4 v0, 0x0

    iput-object v0, v10, Lue;->m:Ltj;

    iput-object v4, v10, Lue;->n:Luj;

    iput-object v7, v10, Lue;->a:Ljava/lang/Object;

    iput-object v8, v10, Lue;->o:Ltj;

    iput-object v1, v10, Lue;->p:Luf;

    iput-object v2, v10, Lue;->q:Lahe;

    iput-object v6, v10, Lue;->r:Lahe;

    iput-object v11, v10, Lue;->s:Lahe;

    iput v9, v10, Lue;->b:I

    iput-wide v12, v10, Lue;->f:J

    move/from16 v15, p2

    iput-boolean v15, v10, Lue;->g:Z

    move/from16 v0, v20

    iput-boolean v0, v10, Lue;->h:Z

    move/from16 v5, v17

    iput v5, v10, Lue;->c:I

    const/4 v14, 0x1

    iput v14, v10, Lue;->d:I

    move/from16 v14, v19

    iput v14, v10, Lue;->e:I

    move/from16 v17, v0

    move/from16 v0, v22

    iput-boolean v0, v10, Lue;->i:Z

    move/from16 v22, v0

    const/4 v0, 0x4

    iput v0, v10, Lue;->l:I

    .line 32
    invoke-interface {v3, v10}, Ladco;->o(Lacvx;)Ljava/lang/Object;

    move-result-object v0
    :try_end_f
    .catchall {:try_start_f .. :try_end_f} :catchall_1

    move-object/from16 v3, v21

    if-eq v0, v3, :cond_b

    move-object/from16 p2, v2

    move/from16 v2, p1

    move-object/from16 p1, v7

    move v7, v15

    move-object v15, v6

    move/from16 v6, v17

    move-object/from16 v17, p2

    move-object/from16 p2, v1

    move-object/from16 v1, v23

    :goto_c
    const/4 v0, 0x3

    .line 33
    :try_start_10
    invoke-static {v1, v0}, Lamq;->f(Ljava/lang/String;I)Z

    move-object/from16 v0, p1

    move/from16 p7, v7

    move-wide/from16 v19, v12

    move v7, v5

    move v12, v9

    move-object v13, v11

    move-object/from16 v11, v17

    move-object/from16 v5, p2

    move v9, v6

    move v6, v2

    goto :goto_d

    :cond_b
    move-object v11, v3

    return-object v11

    :catchall_1
    move-exception v0

    move-object v1, v0

    move-object v12, v6

    goto/16 :goto_18

    :cond_c
    move-object v0, v1

    move-object v1, v3

    move/from16 v22, v14

    move-object/from16 v3, v21

    move v14, v5

    move/from16 v5, v17

    move/from16 v17, v20

    move/from16 p7, v5

    move-object v5, v0

    move-object v0, v7

    move/from16 v7, p7

    move-wide/from16 v19, v12

    move/from16 p7, v15

    move-object v15, v6

    move v12, v9

    move-object v13, v11

    move/from16 v9, v17

    move/from16 v6, p1

    move-object v11, v2

    :goto_d
    move/from16 v2, v22

    if-eqz p7, :cond_e

    move/from16 p2, v12

    const/4 v12, 0x3

    .line 34
    invoke-static {v1, v12}, Lamq;->f(Ljava/lang/String;I)Z

    sget-object v12, Ljava/util/concurrent/TimeUnit;->NANOSECONDS:Ljava/util/concurrent/TimeUnit;

    const-wide/32 v17, 0xf4240

    .line 35
    div-long v17, v19, v17

    const-wide/16 v21, 0x1f4

    move-object/from16 p3, v13

    add-long v12, v17, v21

    new-instance v17, Lug;

    const/16 v18, 0x0

    const/16 v21, 0x0

    move-object/from16 p0, v17

    move-object/from16 p1, v18

    move-wide/from16 p4, v19

    move/from16 p6, v21

    invoke-direct/range {p0 .. p6}, Lug;-><init>(Lacvx;ILahe;JI)V

    move-object/from16 v22, v1

    move-object/from16 v21, v3

    move-wide/from16 v17, v12

    move/from16 v1, p2

    move-wide/from16 v12, p4

    const/4 v3, 0x0

    iput-object v3, v10, Lue;->m:Ltj;

    iput-object v4, v10, Lue;->n:Luj;

    iput-object v0, v10, Lue;->a:Ljava/lang/Object;

    iput-object v8, v10, Lue;->o:Ltj;

    iput-object v5, v10, Lue;->p:Luf;

    iput-object v11, v10, Lue;->q:Lahe;

    iput-object v15, v10, Lue;->r:Lahe;

    const/4 v3, 0x0

    iput-object v3, v10, Lue;->s:Lahe;

    iput v1, v10, Lue;->b:I

    iput-wide v12, v10, Lue;->f:J

    const/4 v3, 0x1

    iput-boolean v3, v10, Lue;->g:Z

    iput-boolean v9, v10, Lue;->h:Z

    iput v7, v10, Lue;->c:I

    iput v6, v10, Lue;->d:I

    iput v14, v10, Lue;->e:I

    iput-boolean v2, v10, Lue;->i:Z

    const/4 v3, 0x5

    iput v3, v10, Lue;->l:I

    move-object/from16 v3, p0

    move/from16 v19, v1

    move/from16 p1, v2

    move-wide/from16 v1, v17

    invoke-static {v1, v2, v3, v10}, Lzyx;->g(JLacxw;Lacvx;)Ljava/lang/Object;

    move-result-object v1
    :try_end_10
    .catchall {:try_start_10 .. :try_end_10} :catchall_3

    move-object/from16 v2, v21

    if-eq v1, v2, :cond_19

    move-object v3, v1

    move-object v1, v0

    move-object v0, v3

    move/from16 v3, p1

    move-wide/from16 v17, v12

    move-object v12, v15

    move-object v15, v8

    move-object v13, v11

    move/from16 v8, p7

    move-object v11, v5

    move v5, v9

    move/from16 v9, v19

    .line 36
    :goto_e
    :try_start_11
    check-cast v0, Labj;

    move-object/from16 p0, v0

    move-object/from16 p1, v1

    move-object/from16 v1, v22

    const/4 v0, 0x3

    .line 37
    invoke-static {v1, v0}, Lamq;->f(Ljava/lang/String;I)Z

    move-result v19

    if-eqz v19, :cond_d

    .line 38
    invoke-static/range {p0 .. p0}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;
    :try_end_11
    .catchall {:try_start_11 .. :try_end_11} :catchall_5

    :cond_d
    move-object v0, v15

    move v15, v8

    move-object v8, v0

    move/from16 v20, v7

    move v0, v9

    move-object/from16 v7, p1

    move v9, v5

    move v5, v14

    move-object v14, v10

    goto/16 :goto_11

    :cond_e
    move/from16 p1, v2

    move-object v2, v3

    move-object v3, v13

    move-wide/from16 v24, v19

    move/from16 v19, v12

    move-wide/from16 v12, v24

    if-eqz v14, :cond_10

    if-nez v19, :cond_f

    move-object/from16 p3, v3

    const/4 v3, 0x3

    .line 39
    :try_start_12
    invoke-static {v1, v3}, Lamq;->f(Ljava/lang/String;I)Z

    const/4 v3, 0x0

    iput-object v3, v10, Lue;->m:Ltj;

    iput-object v4, v10, Lue;->n:Luj;

    iput-object v0, v10, Lue;->a:Ljava/lang/Object;

    iput-object v8, v10, Lue;->o:Ltj;

    iput-object v5, v10, Lue;->p:Luf;

    iput-object v11, v10, Lue;->q:Lahe;

    iput-object v15, v10, Lue;->r:Lahe;

    const/4 v3, 0x0

    iput-object v3, v10, Lue;->s:Lahe;

    const/4 v3, 0x0

    iput v3, v10, Lue;->b:I

    iput-wide v12, v10, Lue;->f:J

    iput-boolean v3, v10, Lue;->g:Z

    iput-boolean v9, v10, Lue;->h:Z

    iput v7, v10, Lue;->c:I

    iput v6, v10, Lue;->d:I

    const/4 v3, 0x1

    iput v3, v10, Lue;->e:I

    move/from16 v3, p1

    iput-boolean v3, v10, Lue;->i:Z

    move-wide/from16 p4, v12

    const/4 v12, 0x6

    iput v12, v10, Lue;->l:I

    const/4 v12, 0x1

    move-object/from16 p1, p0

    move-object/from16 p2, p3

    move-wide/from16 p3, p4

    move-object/from16 p6, v10

    move/from16 p5, v12

    .line 40
    invoke-direct/range {p1 .. p6}, Luj;->s(Lahe;JZLacvx;)Ljava/lang/Object;

    move-result-object v10
    :try_end_12
    .catchall {:try_start_12 .. :try_end_12} :catchall_3

    move-wide/from16 v12, p3

    move/from16 v17, v14

    move-object/from16 v14, p6

    if-eq v10, v2, :cond_19

    move-object/from16 p0, v11

    move-object v11, v5

    move v5, v9

    move-wide v9, v12

    move-object/from16 v13, p0

    move-object/from16 p0, v0

    move-object v12, v15

    move-object v15, v8

    move/from16 v8, p7

    :goto_f
    const/4 v0, 0x3

    .line 41
    :try_start_13
    invoke-static {v1, v0}, Lamq;->f(Ljava/lang/String;I)Z
    :try_end_13
    .catchall {:try_start_13 .. :try_end_13} :catchall_5

    move-wide/from16 v24, v9

    move v9, v5

    move/from16 v5, v17

    move-wide/from16 v17, v24

    move-object v0, v15

    move v15, v8

    move-object v8, v0

    move/from16 v20, v7

    move/from16 v0, v19

    const/4 v10, 0x3

    move-object/from16 v7, p0

    goto/16 :goto_12

    :cond_f
    move/from16 v3, p1

    move-object/from16 v21, v2

    move/from16 v17, v14

    const/4 v2, 0x3

    move-object v14, v10

    move-object/from16 v10, p0

    .line 42
    :try_start_14
    invoke-static {v1, v2}, Lamq;->f(Ljava/lang/String;I)Z

    sget-object v2, Lwq;->b:Lwq;

    move-object/from16 v22, v1

    const/4 v1, 0x0

    iput-object v1, v14, Lue;->m:Ltj;

    iput-object v4, v14, Lue;->n:Luj;

    iput-object v0, v14, Lue;->a:Ljava/lang/Object;

    iput-object v8, v14, Lue;->o:Ltj;

    iput-object v5, v14, Lue;->p:Luf;

    iput-object v11, v14, Lue;->q:Lahe;

    iput-object v15, v14, Lue;->r:Lahe;

    const/4 v1, 0x0

    iput-object v1, v14, Lue;->s:Lahe;

    move/from16 v1, v19

    iput v1, v14, Lue;->b:I

    iput-wide v12, v14, Lue;->f:J

    move-object/from16 v19, v0

    const/4 v0, 0x0

    iput-boolean v0, v14, Lue;->g:Z

    iput-boolean v9, v14, Lue;->h:Z

    iput v7, v14, Lue;->c:I

    iput v6, v14, Lue;->d:I

    const/4 v0, 0x1

    iput v0, v14, Lue;->e:I

    iput-boolean v3, v14, Lue;->i:Z

    const/4 v0, 0x7

    iput v0, v14, Lue;->l:I

    .line 43
    invoke-virtual {v10, v12, v13, v2, v14}, Luj;->n(JLacxs;Lacvx;)Ljava/lang/Object;

    move-result-object v0
    :try_end_14
    .catchall {:try_start_14 .. :try_end_14} :catchall_3

    move-object/from16 v2, v21

    if-eq v0, v2, :cond_19

    move/from16 v10, p7

    move-object/from16 p1, v15

    move-object/from16 p0, v19

    move-object v15, v11

    move v11, v1

    move-object/from16 v1, v22

    :goto_10
    const/4 v0, 0x3

    .line 44
    :try_start_15
    invoke-static {v1, v0}, Lamq;->f(Ljava/lang/String;I)Z
    :try_end_15
    .catchall {:try_start_15 .. :try_end_15} :catchall_2

    move/from16 v20, v7

    move v0, v11

    move-object/from16 v7, p0

    move-object v11, v5

    move/from16 v5, v17

    move-wide/from16 v17, v12

    move-object v13, v15

    move-object/from16 v12, p1

    move v15, v10

    :goto_11
    const/4 v10, 0x3

    goto :goto_12

    :catchall_2
    move-exception v0

    move-object/from16 v12, p1

    goto/16 :goto_17

    :catchall_3
    move-exception v0

    move-object v1, v0

    move-object v12, v15

    goto/16 :goto_18

    :cond_10
    move/from16 v3, v19

    move-object/from16 v19, v0

    move v0, v3

    move/from16 v3, p1

    move/from16 v17, v14

    move-object v14, v10

    move-object v10, v11

    move-object v11, v5

    move/from16 v5, v17

    move-wide/from16 v17, v12

    move-object v13, v10

    move/from16 v20, v7

    move-object v12, v15

    move-object/from16 v7, v19

    const/4 v10, 0x3

    move/from16 v15, p7

    .line 45
    :goto_12
    :try_start_16
    invoke-static {v1, v10}, Lamq;->f(Ljava/lang/String;I)Z

    move-object/from16 v21, v2

    move v10, v3

    move-object/from16 p5, v11

    move-wide/from16 v2, v17

    move v11, v0

    move-object/from16 v17, v13

    goto :goto_13

    :cond_11
    move/from16 v5, v17

    move-object/from16 v17, v3

    move-object v3, v1

    move-object v1, v14

    move-object v14, v10

    move/from16 v10, p1

    move-object/from16 p5, v17

    move-object/from16 v17, v3

    move-wide v2, v12

    move-object/from16 v12, v17

    :goto_13
    move v0, v5

    move/from16 v13, v20

    sget-object v5, Ltk;->b:Ltk;

    .line 46
    invoke-interface {v7, v5}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    move-result v5

    if-nez v5, :cond_14

    sget-object v5, Ltk;->c:Ltk;

    .line 47
    invoke-interface {v7, v5}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    move-result v5

    if-eqz v5, :cond_13

    if-eqz p5, :cond_13

    const/4 v5, 0x3

    .line 48
    invoke-static {v1, v5}, Lamq;->f(Ljava/lang/String;I)Z

    .line 49
    iget-object v4, v4, Luj;->d:Lsw;

    iget-boolean v4, v4, Lsw;->e:Z

    const/4 v5, 0x1

    if-ne v5, v4, :cond_12

    const/4 v5, 0x0

    goto :goto_14

    :cond_12
    move-object/from16 v5, v17

    :goto_14
    const/4 v4, 0x0

    iput-object v4, v14, Lue;->m:Ltj;

    iput-object v4, v14, Lue;->n:Luj;

    iput-object v4, v14, Lue;->a:Ljava/lang/Object;

    iput-object v4, v14, Lue;->o:Ltj;

    iput-object v4, v14, Lue;->p:Luf;

    iput-object v4, v14, Lue;->q:Lahe;

    iput-object v12, v14, Lue;->r:Lahe;

    iput-object v4, v14, Lue;->s:Lahe;

    iput v11, v14, Lue;->b:I

    iput-wide v2, v14, Lue;->f:J

    iput-boolean v15, v14, Lue;->g:Z

    iput-boolean v9, v14, Lue;->h:Z

    iput v13, v14, Lue;->c:I

    iput v6, v14, Lue;->d:I

    iput v0, v14, Lue;->e:I

    iput-boolean v10, v14, Lue;->i:Z

    const/16 v0, 0x8

    iput v0, v14, Lue;->l:I

    move-object/from16 v11, p5

    .line 50
    invoke-interface {v11, v5, v14}, Lacxw;->a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v0

    move-object/from16 v2, v21

    if-eq v0, v2, :cond_19

    :goto_15
    const/4 v0, 0x3

    .line 51
    invoke-static {v1, v0}, Lamq;->f(Ljava/lang/String;I)Z
    :try_end_16
    .catchall {:try_start_16 .. :try_end_16} :catchall_5

    :cond_13
    move-object v1, v12

    const/4 v3, 0x0

    .line 52
    :try_start_17
    invoke-static {v3}, Ladcl;->q(Ljava/lang/Object;)Ladby;

    move-result-object v0

    .line 53
    invoke-static {v0}, Lzws;->aj(Ljava/lang/Object;)Ljava/util/List;

    move-result-object v11
    :try_end_17
    .catchall {:try_start_17 .. :try_end_17} :catchall_4

    invoke-static {v1, v3}, Lzws;->w(Ljava/lang/AutoCloseable;Ljava/lang/Throwable;)V

    return-object v11

    :catchall_4
    move-exception v0

    move-object v12, v1

    goto :goto_17

    :cond_14
    move-object/from16 v11, p5

    const/4 v0, 0x3

    .line 54
    :try_start_18
    invoke-static {v1, v0}, Lamq;->f(Ljava/lang/String;I)Z

    if-eqz v8, :cond_17

    move-object/from16 v13, v17

    .line 55
    invoke-direct {v4, v13, v8}, Luj;->t(Lahe;Ltj;)Lactk;

    move-result-object v2

    .line 56
    invoke-static {v1, v0}, Lamq;->f(Ljava/lang/String;I)Z
    :try_end_18
    .catchall {:try_start_18 .. :try_end_18} :catchall_5

    const/4 v3, 0x0

    .line 57
    invoke-static {v12, v3}, Lzws;->w(Ljava/lang/AutoCloseable;Ljava/lang/Throwable;)V

    iget-object v0, v2, Lactk;->a:Ljava/lang/Object;

    iget-object v1, v2, Lactk;->b:Ljava/lang/Object;

    check-cast v0, Ljava/util/List;

    check-cast v1, Ljava/lang/Boolean;

    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    move-result v1

    if-nez v1, :cond_16

    sget-object v2, Ltk;->c:Ltk;

    .line 58
    invoke-interface {v7, v2}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    move-result v2

    if-eqz v2, :cond_15

    if-nez v11, :cond_16

    :cond_15
    if-eqz v10, :cond_1e

    const/4 v3, 0x1

    goto :goto_16

    :cond_16
    move v3, v10

    .line 59
    :goto_16
    iget-object v2, v4, Luj;->h:Laalt;

    iget-object v2, v2, Laalt;->b:Ljava/lang/Object;

    new-instance v5, Ltu;

    const/4 v6, 0x0

    move-object/from16 p1, v0

    move/from16 p3, v1

    move/from16 p6, v3

    move-object/from16 p2, v4

    move-object/from16 p0, v5

    move-object/from16 p7, v6

    move-object/from16 p4, v7

    move-object/from16 p5, v11

    .line 60
    invoke-direct/range {p0 .. p7}, Ltu;-><init>(Ljava/util/List;Luj;ZLjava/util/List;Lacxw;ZLacvx;)V

    move-object/from16 v0, p0

    move-object/from16 v11, p1

    const/4 v1, 0x4

    const/4 v3, 0x1

    const/4 v12, 0x0

    .line 61
    invoke-static {v2, v12, v1, v0, v3}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    return-object v11

    .line 62
    :cond_17
    :try_start_19
    const-string v0, "Required value was null."

    new-instance v1, Ljava/lang/IllegalStateException;

    .line 63
    invoke-direct {v1, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    throw v1
    :try_end_19
    .catchall {:try_start_19 .. :try_end_19} :catchall_5

    :catchall_5
    move-exception v0

    :goto_17
    move-object v1, v0

    goto :goto_18

    :catchall_6
    move-exception v0

    move-object v3, v1

    move-object v1, v0

    move-object v12, v3

    .line 64
    :goto_18
    :try_start_1a
    throw v1
    :try_end_1a
    .catchall {:try_start_1a .. :try_end_1a} :catchall_7

    :catchall_7
    move-exception v0

    invoke-static {v12, v1}, Lzws;->w(Ljava/lang/AutoCloseable;Ljava/lang/Throwable;)V

    throw v0

    :catch_1
    move-object/from16 v17, v3

    move-object v1, v14

    move-object/from16 v2, v21

    move-object v14, v10

    move/from16 v10, p1

    move-object/from16 v0, v17

    move/from16 v4, v20

    goto :goto_1a

    :catch_2
    move-wide/from16 v12, p3

    goto :goto_19

    :catch_3
    move-wide/from16 v12, p3

    move-object/from16 v7, p5

    :catch_4
    :goto_19
    move/from16 v15, p6

    :catch_5
    move-object/from16 v17, v0

    :catch_6
    move/from16 v18, v1

    move-object v2, v11

    move-object v1, v14

    move-object v14, v10

    move v11, v4

    move v4, v6

    move v10, v9

    move-object/from16 v0, v17

    move/from16 v6, v18

    :goto_1a
    const/4 v3, 0x4

    .line 65
    invoke-static {v1, v3}, Lamq;->f(Ljava/lang/String;I)Z

    move-result v3

    if-eqz v3, :cond_18

    const-string v3, "CapturePipeline#List<PipelineTask>.invoke: CameraGraph.Session could not be acquired, requests may need re-submission"

    .line 66
    invoke-static {v1, v3}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    :cond_18
    sget-object v3, Ltk;->a:Ltk;

    .line 67
    invoke-interface {v7, v3}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    move-result v3

    if-nez v3, :cond_1c

    sget-object v3, Ltk;->b:Ltk;

    invoke-interface {v7, v3}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    move-result v3

    if-nez v3, :cond_1c

    sget-object v3, Ltk;->c:Ltk;

    invoke-interface {v7, v3}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    move-result v3

    if-eqz v3, :cond_1c

    if-eqz v0, :cond_1b

    const/4 v3, 0x3

    .line 68
    invoke-static {v1, v3}, Lamq;->f(Ljava/lang/String;I)Z

    const/4 v3, 0x0

    iput-object v3, v14, Lue;->m:Ltj;

    iput-object v3, v14, Lue;->n:Luj;

    iput-object v3, v14, Lue;->a:Ljava/lang/Object;

    iput-object v3, v14, Lue;->o:Ltj;

    iput-object v3, v14, Lue;->p:Luf;

    iput-object v3, v14, Lue;->q:Lahe;

    iput v11, v14, Lue;->b:I

    iput-wide v12, v14, Lue;->f:J

    iput-boolean v15, v14, Lue;->g:Z

    iput-boolean v9, v14, Lue;->h:Z

    iput v4, v14, Lue;->c:I

    iput v6, v14, Lue;->d:I

    iput v5, v14, Lue;->e:I

    iput-boolean v10, v14, Lue;->i:Z

    const/4 v5, 0x2

    iput v5, v14, Lue;->l:I

    .line 69
    invoke-interface {v0, v3, v14}, Lacxw;->a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v0

    if-ne v0, v2, :cond_1a

    :cond_19
    move-object v11, v2

    goto :goto_20

    :cond_1a
    :goto_1b
    const/4 v0, 0x3

    .line 70
    invoke-static {v1, v0}, Lamq;->f(Ljava/lang/String;I)Z

    goto :goto_1c

    :cond_1b
    const/4 v3, 0x0

    .line 71
    :goto_1c
    invoke-static {v3}, Ladcl;->q(Ljava/lang/Object;)Ladby;

    move-result-object v0

    invoke-static {v0}, Lzws;->aj(Ljava/lang/Object;)Ljava/util/List;

    move-result-object v0

    goto :goto_1f

    :cond_1c
    if-eqz v8, :cond_1d

    .line 72
    iget-object v0, v8, Ltj;->a:Ljava/util/List;

    .line 73
    invoke-interface {v0}, Ljava/util/List;->size()I

    move-result v15

    goto :goto_1d

    :cond_1d
    const/4 v15, 0x1

    :goto_1d
    new-instance v0, Ljava/util/ArrayList;

    .line 74
    invoke-direct {v0, v15}, Ljava/util/ArrayList;-><init>(I)V

    const/4 v14, 0x0

    :goto_1e
    if-ge v14, v15, :cond_1e

    new-instance v1, Ladby;

    .line 75
    invoke-direct {v1}, Ladby;-><init>()V

    new-instance v2, Lamf;

    .line 76
    const-string v3, "Capture request is cancelled because camera is closed"

    const/4 v5, 0x3

    const/4 v12, 0x0

    invoke-direct {v2, v5, v3, v12}, Lamf;-><init>(ILjava/lang/String;Ljava/lang/Throwable;)V

    .line 77
    invoke-virtual {v1, v2}, Ladby;->c(Ljava/lang/Throwable;)Z

    .line 78
    invoke-virtual {v0, v1}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    add-int/lit8 v14, v14, 0x1

    goto :goto_1e

    :cond_1e
    :goto_1f
    move-object v11, v0

    :cond_1f
    :goto_20
    return-object v11

    nop

    :pswitch_data_0
    .packed-switch 0x0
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

.method public final m(Ltj;IILjava/util/List;ZLacvx;)Ljava/lang/Object;
    .locals 18

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move/from16 v1, p3

    .line 4
    .line 5
    move-object/from16 v2, p6

    .line 6
    .line 7
    instance-of v3, v2, Luh;

    .line 8
    .line 9
    if-eqz v3, :cond_0

    .line 10
    .line 11
    move-object v3, v2

    .line 12
    check-cast v3, Luh;

    .line 13
    .line 14
    iget v4, v3, Luh;->g:I

    .line 15
    .line 16
    const/high16 v5, -0x80000000

    .line 17
    .line 18
    and-int v6, v4, v5

    .line 19
    .line 20
    if-eqz v6, :cond_0

    .line 21
    .line 22
    sub-int/2addr v4, v5

    .line 23
    iput v4, v3, Luh;->g:I

    .line 24
    .line 25
    goto :goto_0

    .line 26
    :cond_0
    new-instance v3, Luh;

    .line 27
    .line 28
    invoke-direct {v3, v0, v2}, Luh;-><init>(Luj;Lacvx;)V

    .line 29
    .line 30
    .line 31
    :goto_0
    move-object v8, v3

    .line 32
    iget-object v2, v8, Luh;->e:Ljava/lang/Object;

    .line 33
    .line 34
    sget-object v9, Lacwf;->a:Lacwf;

    .line 35
    .line 36
    iget v3, v8, Luh;->g:I

    .line 37
    .line 38
    const-string v4, "CXCP"

    .line 39
    .line 40
    const/4 v5, 0x2

    .line 41
    const/4 v6, 0x1

    .line 42
    const/4 v7, 0x0

    .line 43
    const/4 v10, 0x3

    .line 44
    if-eqz v3, :cond_3

    .line 45
    .line 46
    if-eq v3, v6, :cond_2

    .line 47
    .line 48
    if-eq v3, v5, :cond_1

    .line 49
    .line 50
    if-eq v3, v10, :cond_1

    .line 51
    .line 52
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 53
    .line 54
    const-string v1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 55
    .line 56
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 57
    .line 58
    .line 59
    throw v0

    .line 60
    :cond_1
    invoke-static {v2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 61
    .line 62
    .line 63
    return-object v2

    .line 64
    :cond_2
    iget-boolean v1, v8, Luh;->d:Z

    .line 65
    .line 66
    iget v3, v8, Luh;->c:I

    .line 67
    .line 68
    iget v11, v8, Luh;->b:I

    .line 69
    .line 70
    iget-object v12, v8, Luh;->a:Ljava/lang/Object;

    .line 71
    .line 72
    iget-object v13, v8, Luh;->h:Ltj;

    .line 73
    .line 74
    invoke-static {v2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 75
    .line 76
    .line 77
    move/from16 v17, v11

    .line 78
    .line 79
    move v11, v1

    .line 80
    move-object v1, v13

    .line 81
    move-object v13, v2

    .line 82
    move/from16 v2, v17

    .line 83
    .line 84
    goto :goto_1

    .line 85
    :cond_3
    invoke-static {v2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 86
    .line 87
    .line 88
    invoke-static {v4, v10}, Lamq;->f(Ljava/lang/String;I)Z

    .line 89
    .line 90
    .line 91
    invoke-direct {v0}, Luj;->r()Z

    .line 92
    .line 93
    .line 94
    move-result v2

    .line 95
    if-eqz v2, :cond_7

    .line 96
    .line 97
    move-object/from16 v2, p1

    .line 98
    .line 99
    iput-object v2, v8, Luh;->h:Ltj;

    .line 100
    .line 101
    move-object/from16 v3, p4

    .line 102
    .line 103
    iput-object v3, v8, Luh;->a:Ljava/lang/Object;

    .line 104
    .line 105
    move/from16 v11, p2

    .line 106
    .line 107
    iput v11, v8, Luh;->b:I

    .line 108
    .line 109
    iput v1, v8, Luh;->c:I

    .line 110
    .line 111
    move/from16 v12, p5

    .line 112
    .line 113
    iput-boolean v12, v8, Luh;->d:Z

    .line 114
    .line 115
    iput v6, v8, Luh;->g:I

    .line 116
    .line 117
    invoke-virtual {v0, v1, v8}, Luj;->i(ILacvx;)Ljava/lang/Object;

    .line 118
    .line 119
    .line 120
    move-result-object v13

    .line 121
    if-eq v13, v9, :cond_8

    .line 122
    .line 123
    move-object/from16 v17, v3

    .line 124
    .line 125
    move v3, v1

    .line 126
    move-object v1, v2

    .line 127
    move v2, v11

    .line 128
    move v11, v12

    .line 129
    move-object/from16 v12, v17

    .line 130
    .line 131
    :goto_1
    check-cast v13, Ljava/lang/Boolean;

    .line 132
    .line 133
    invoke-virtual {v13}, Ljava/lang/Boolean;->booleanValue()Z

    .line 134
    .line 135
    .line 136
    move-result v13

    .line 137
    if-eqz v13, :cond_6

    .line 138
    .line 139
    iget-object v13, v0, Luj;->l:Lsh;

    .line 140
    .line 141
    sget-wide v14, Luk;->c:J

    .line 142
    .line 143
    invoke-interface {v13}, Lsh;->b()Z

    .line 144
    .line 145
    .line 146
    move-result v13

    .line 147
    const/16 v16, 0x0

    .line 148
    .line 149
    if-nez v13, :cond_4

    .line 150
    .line 151
    iget-object v13, v0, Luj;->j:Lxs;

    .line 152
    .line 153
    iget-object v13, v13, Lxs;->a:Ladbe;

    .line 154
    .line 155
    iget v13, v13, Ladbe;->b:I

    .line 156
    .line 157
    invoke-static {v4, v10}, Lamq;->f(Ljava/lang/String;I)Z

    .line 158
    .line 159
    .line 160
    if-lez v13, :cond_5

    .line 161
    .line 162
    :cond_4
    move/from16 v6, v16

    .line 163
    .line 164
    :cond_5
    iput-object v7, v8, Luh;->h:Ltj;

    .line 165
    .line 166
    iput-object v7, v8, Luh;->a:Ljava/lang/Object;

    .line 167
    .line 168
    iput v2, v8, Luh;->b:I

    .line 169
    .line 170
    iput v3, v8, Luh;->c:I

    .line 171
    .line 172
    iput-boolean v11, v8, Luh;->d:Z

    .line 173
    .line 174
    iput v5, v8, Luh;->g:I

    .line 175
    .line 176
    move v7, v11

    .line 177
    move-object v5, v12

    .line 178
    move-wide v3, v14

    .line 179
    invoke-virtual/range {v0 .. v8}, Luj;->l(Ltj;IJLjava/util/List;ZZLacvx;)Ljava/lang/Object;

    .line 180
    .line 181
    .line 182
    move-result-object v2

    .line 183
    if-ne v2, v9, :cond_9

    .line 184
    .line 185
    goto :goto_3

    .line 186
    :cond_6
    move-object v5, v12

    .line 187
    move v12, v11

    .line 188
    move v11, v2

    .line 189
    goto :goto_2

    .line 190
    :cond_7
    move-object/from16 v2, p1

    .line 191
    .line 192
    move/from16 v11, p2

    .line 193
    .line 194
    move-object/from16 v3, p4

    .line 195
    .line 196
    move/from16 v12, p5

    .line 197
    .line 198
    move-object v5, v3

    .line 199
    move v3, v1

    .line 200
    move-object v1, v2

    .line 201
    :goto_2
    iput-object v7, v8, Luh;->h:Ltj;

    .line 202
    .line 203
    iput-object v7, v8, Luh;->a:Ljava/lang/Object;

    .line 204
    .line 205
    iput v11, v8, Luh;->b:I

    .line 206
    .line 207
    iput v3, v8, Luh;->c:I

    .line 208
    .line 209
    iput-boolean v12, v8, Luh;->d:Z

    .line 210
    .line 211
    iput v10, v8, Luh;->g:I

    .line 212
    .line 213
    move-object/from16 p1, p0

    .line 214
    .line 215
    move-object/from16 p2, v1

    .line 216
    .line 217
    move-object/from16 p4, v5

    .line 218
    .line 219
    move-object/from16 p6, v8

    .line 220
    .line 221
    move/from16 p3, v11

    .line 222
    .line 223
    move/from16 p5, v12

    .line 224
    .line 225
    invoke-virtual/range {p1 .. p6}, Luj;->f(Ltj;ILjava/util/List;ZLacvx;)Ljava/lang/Object;

    .line 226
    .line 227
    .line 228
    move-result-object v2

    .line 229
    if-ne v2, v9, :cond_9

    .line 230
    .line 231
    :cond_8
    :goto_3
    move-object v2, v9

    .line 232
    :cond_9
    return-object v2
.end method

.method public final n(JLacxs;Lacvx;)Ljava/lang/Object;
    .locals 7

    .line 1
    instance-of v0, p4, Lui;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p4

    .line 6
    check-cast v0, Lui;

    .line 7
    .line 8
    iget v1, v0, Lui;->c:I

    .line 9
    .line 10
    const/high16 v2, -0x80000000

    .line 11
    .line 12
    and-int v3, v1, v2

    .line 13
    .line 14
    if-eqz v3, :cond_0

    .line 15
    .line 16
    sub-int/2addr v1, v2

    .line 17
    iput v1, v0, Lui;->c:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Lui;

    .line 21
    .line 22
    invoke-direct {v0, p0, p4}, Lui;-><init>(Luj;Lacvx;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    iget-object p4, v0, Lui;->a:Ljava/lang/Object;

    .line 26
    .line 27
    sget-object v1, Lacwf;->a:Lacwf;

    .line 28
    .line 29
    iget v2, v0, Lui;->c:I

    .line 30
    .line 31
    const/4 v3, 0x1

    .line 32
    if-eqz v2, :cond_2

    .line 33
    .line 34
    if-ne v2, v3, :cond_1

    .line 35
    .line 36
    iget-object p1, v0, Lui;->d:Lvz;

    .line 37
    .line 38
    :try_start_0
    invoke-static {p4}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 39
    .line 40
    .line 41
    goto :goto_1

    .line 42
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 43
    .line 44
    const-string p1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 45
    .line 46
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 47
    .line 48
    .line 49
    throw p0

    .line 50
    :cond_2
    invoke-static {p4}, Lacsp;->P(Ljava/lang/Object;)V

    .line 51
    .line 52
    .line 53
    new-instance p4, Lvz;

    .line 54
    .line 55
    invoke-direct {p4, p1, p2, p3}, Lvz;-><init>(JLacxs;)V

    .line 56
    .line 57
    .line 58
    iget-object p3, p0, Luj;->k:Lup;

    .line 59
    .line 60
    iget-object v2, p0, Luj;->h:Laalt;

    .line 61
    .line 62
    iget-object v2, v2, Laalt;->e:Ljava/lang/Object;

    .line 63
    .line 64
    invoke-virtual {p3, p4, v2}, Lup;->o(Labc;Ljava/util/concurrent/Executor;)V

    .line 65
    .line 66
    .line 67
    :try_start_1
    sget-object p3, Ljava/util/concurrent/TimeUnit;->NANOSECONDS:Ljava/util/concurrent/TimeUnit;

    .line 68
    .line 69
    const-wide/32 v4, 0xf4240

    .line 70
    .line 71
    .line 72
    div-long/2addr p1, v4

    .line 73
    new-instance p3, Lpi;

    .line 74
    .line 75
    const/4 v2, 0x0

    .line 76
    const/4 v4, 0x3

    .line 77
    invoke-direct {p3, p4, v2, v4}, Lpi;-><init>(Lvz;Lacvx;I)V

    .line 78
    .line 79
    .line 80
    iput-object p4, v0, Lui;->d:Lvz;

    .line 81
    .line 82
    iput v3, v0, Lui;->c:I

    .line 83
    .line 84
    invoke-static {p1, p2, p3, v0}, Lzyx;->g(JLacxw;Lacvx;)Ljava/lang/Object;

    .line 85
    .line 86
    .line 87
    move-result-object p1
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 88
    if-eq p1, v1, :cond_3

    .line 89
    .line 90
    move-object v6, p4

    .line 91
    move-object p4, p1

    .line 92
    move-object p1, v6

    .line 93
    :goto_1
    :try_start_2
    move-object v1, p4

    .line 94
    check-cast v1, Laad;
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 95
    .line 96
    iget-object p0, p0, Luj;->k:Lup;

    .line 97
    .line 98
    invoke-virtual {p0, p1}, Lup;->p(Labc;)V

    .line 99
    .line 100
    .line 101
    invoke-virtual {p1}, Lvz;->o()V

    .line 102
    .line 103
    .line 104
    goto :goto_2

    .line 105
    :catchall_0
    move-exception p2

    .line 106
    goto :goto_3

    .line 107
    :cond_3
    :goto_2
    return-object v1

    .line 108
    :catchall_1
    move-exception p1

    .line 109
    move-object p2, p1

    .line 110
    move-object p1, p4

    .line 111
    :goto_3
    iget-object p0, p0, Luj;->k:Lup;

    .line 112
    .line 113
    invoke-virtual {p0, p1}, Lup;->p(Labc;)V

    .line 114
    .line 115
    .line 116
    invoke-virtual {p1}, Lvz;->o()V

    .line 117
    .line 118
    .line 119
    throw p2
.end method

.method public final o(ILahe;Lacvx;)Ljava/lang/Object;
    .locals 10

    .line 1
    instance-of v0, p3, Ltw;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p3

    .line 6
    check-cast v0, Ltw;

    .line 7
    .line 8
    iget v1, v0, Ltw;->e:I

    .line 9
    .line 10
    const/high16 v2, -0x80000000

    .line 11
    .line 12
    and-int v3, v1, v2

    .line 13
    .line 14
    if-eqz v3, :cond_0

    .line 15
    .line 16
    sub-int/2addr v1, v2

    .line 17
    iput v1, v0, Ltw;->e:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Ltw;

    .line 21
    .line 22
    invoke-direct {v0, p0, p3}, Ltw;-><init>(Luj;Lacvx;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    iget-object p3, v0, Ltw;->c:Ljava/lang/Object;

    .line 26
    .line 27
    sget-object v1, Lacwf;->a:Lacwf;

    .line 28
    .line 29
    iget v2, v0, Ltw;->e:I

    .line 30
    .line 31
    const-string v3, "CXCP"

    .line 32
    .line 33
    const/4 v4, 0x4

    .line 34
    const/4 v5, 0x2

    .line 35
    const/4 v6, 0x1

    .line 36
    const/4 v7, 0x3

    .line 37
    const/4 v8, 0x0

    .line 38
    if-eqz v2, :cond_5

    .line 39
    .line 40
    if-eq v2, v6, :cond_4

    .line 41
    .line 42
    if-eq v2, v5, :cond_3

    .line 43
    .line 44
    if-eq v2, v7, :cond_2

    .line 45
    .line 46
    if-ne v2, v4, :cond_1

    .line 47
    .line 48
    iget-object p0, v0, Ltw;->b:Ljava/lang/Object;

    .line 49
    .line 50
    :try_start_0
    invoke-static {p3}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 51
    .line 52
    .line 53
    goto/16 :goto_4

    .line 54
    .line 55
    :catchall_0
    move-exception p1

    .line 56
    goto/16 :goto_5

    .line 57
    .line 58
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 59
    .line 60
    const-string p1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 61
    .line 62
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 63
    .line 64
    .line 65
    throw p0

    .line 66
    :cond_2
    iget p0, v0, Ltw;->a:I

    .line 67
    .line 68
    iget-object p1, v0, Ltw;->g:Ltx;

    .line 69
    .line 70
    :try_start_1
    invoke-static {p3}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_1
    .catch Ljava/util/concurrent/CancellationException; {:try_start_1 .. :try_end_1} :catch_0

    .line 71
    .line 72
    .line 73
    goto :goto_3

    .line 74
    :cond_3
    invoke-static {p3}, Lacsp;->P(Ljava/lang/Object;)V

    .line 75
    .line 76
    .line 77
    goto/16 :goto_6

    .line 78
    .line 79
    :cond_4
    iget p1, v0, Ltw;->a:I

    .line 80
    .line 81
    iget-object p2, v0, Ltw;->f:Lahe;

    .line 82
    .line 83
    invoke-static {p3}, Lacsp;->P(Ljava/lang/Object;)V

    .line 84
    .line 85
    .line 86
    goto :goto_2

    .line 87
    :cond_5
    invoke-static {p3}, Lacsp;->P(Ljava/lang/Object;)V

    .line 88
    .line 89
    .line 90
    iget-object p3, p0, Luj;->i:Lvk;

    .line 91
    .line 92
    iget-object v2, p0, Luj;->d:Lsw;

    .line 93
    .line 94
    iget-boolean v2, v2, Lsw;->e:Z

    .line 95
    .line 96
    if-eq v6, v2, :cond_6

    .line 97
    .line 98
    move-object v2, p2

    .line 99
    goto :goto_1

    .line 100
    :cond_6
    move-object v2, v8

    .line 101
    :goto_1
    iput-object p2, v0, Ltw;->f:Lahe;

    .line 102
    .line 103
    iput p1, v0, Ltw;->a:I

    .line 104
    .line 105
    iput v6, v0, Ltw;->e:I

    .line 106
    .line 107
    invoke-virtual {p3, v2, v0}, Lvk;->f(Lahe;Lacvx;)Ljava/lang/Object;

    .line 108
    .line 109
    .line 110
    move-result-object p3

    .line 111
    if-eq p3, v1, :cond_9

    .line 112
    .line 113
    :goto_2
    new-instance p3, Ltx;

    .line 114
    .line 115
    invoke-direct {p3, p1, v8}, Ltx;-><init>(ILacvx;)V

    .line 116
    .line 117
    .line 118
    if-eqz p2, :cond_7

    .line 119
    .line 120
    iput-object v8, v0, Ltw;->f:Lahe;

    .line 121
    .line 122
    iput-object v8, v0, Ltw;->g:Ltx;

    .line 123
    .line 124
    iput p1, v0, Ltw;->a:I

    .line 125
    .line 126
    iput v5, v0, Ltw;->e:I

    .line 127
    .line 128
    invoke-interface {p3, p2, v0}, Lacxw;->a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 129
    .line 130
    .line 131
    move-result-object p0

    .line 132
    if-ne p0, v1, :cond_8

    .line 133
    .line 134
    goto :goto_7

    .line 135
    :cond_7
    invoke-static {v3, v7}, Lamq;->f(Ljava/lang/String;I)Z

    .line 136
    .line 137
    .line 138
    :try_start_2
    iget-object p0, p0, Luj;->d:Lsw;

    .line 139
    .line 140
    iput-object v8, v0, Ltw;->f:Lahe;

    .line 141
    .line 142
    iput-object p3, v0, Ltw;->g:Ltx;

    .line 143
    .line 144
    iput p1, v0, Ltw;->a:I

    .line 145
    .line 146
    iput v7, v0, Ltw;->e:I

    .line 147
    .line 148
    invoke-virtual {p0, v0}, Lsw;->a(Lacvx;)Ljava/lang/Object;

    .line 149
    .line 150
    .line 151
    move-result-object p0

    .line 152
    if-eq p0, v1, :cond_9

    .line 153
    .line 154
    move-object v9, p3

    .line 155
    move-object p3, p0

    .line 156
    move p0, p1

    .line 157
    move-object p1, v9

    .line 158
    :goto_3
    move-object p2, p3

    .line 159
    check-cast p2, Ljava/lang/AutoCloseable;
    :try_end_2
    .catch Ljava/util/concurrent/CancellationException; {:try_start_2 .. :try_end_2} :catch_0

    .line 160
    .line 161
    :try_start_3
    move-object p3, p2

    .line 162
    check-cast p3, Lahe;

    .line 163
    .line 164
    iput-object v8, v0, Ltw;->f:Lahe;

    .line 165
    .line 166
    iput-object v8, v0, Ltw;->g:Ltx;

    .line 167
    .line 168
    iput-object p2, v0, Ltw;->b:Ljava/lang/Object;

    .line 169
    .line 170
    iput p0, v0, Ltw;->a:I

    .line 171
    .line 172
    iput v4, v0, Ltw;->e:I

    .line 173
    .line 174
    invoke-interface {p1, p3, v0}, Lacxw;->a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 175
    .line 176
    .line 177
    move-result-object p0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 178
    if-eq p0, v1, :cond_9

    .line 179
    .line 180
    move-object p0, p2

    .line 181
    :goto_4
    :try_start_4
    invoke-static {p0, v8}, Lzws;->w(Ljava/lang/AutoCloseable;Ljava/lang/Throwable;)V
    :try_end_4
    .catch Ljava/util/concurrent/CancellationException; {:try_start_4 .. :try_end_4} :catch_0

    .line 182
    .line 183
    .line 184
    goto :goto_6

    .line 185
    :catchall_1
    move-exception p0

    .line 186
    move-object p1, p0

    .line 187
    move-object p0, p2

    .line 188
    :goto_5
    :try_start_5
    throw p1
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_2

    .line 189
    :catchall_2
    move-exception p2

    .line 190
    :try_start_6
    invoke-static {p0, p1}, Lzws;->w(Ljava/lang/AutoCloseable;Ljava/lang/Throwable;)V

    .line 191
    .line 192
    .line 193
    throw p2
    :try_end_6
    .catch Ljava/util/concurrent/CancellationException; {:try_start_6 .. :try_end_6} :catch_0

    .line 194
    :catch_0
    invoke-static {v3, v7}, Lamq;->f(Ljava/lang/String;I)Z

    .line 195
    .line 196
    .line 197
    :cond_8
    :goto_6
    sget-object v1, Lactx;->a:Lactx;

    .line 198
    .line 199
    :cond_9
    :goto_7
    return-object v1
.end method

.method public final p(ILahe;Lacvx;)Ljava/lang/Object;
    .locals 14

    .line 1
    move-object/from16 v0, p3

    .line 2
    .line 3
    instance-of v2, v0, Lty;

    .line 4
    .line 5
    if-eqz v2, :cond_0

    .line 6
    .line 7
    move-object v2, v0

    .line 8
    check-cast v2, Lty;

    .line 9
    .line 10
    iget v3, v2, Lty;->e:I

    .line 11
    .line 12
    const/high16 v4, -0x80000000

    .line 13
    .line 14
    and-int v5, v3, v4

    .line 15
    .line 16
    if-eqz v5, :cond_0

    .line 17
    .line 18
    sub-int/2addr v3, v4

    .line 19
    iput v3, v2, Lty;->e:I

    .line 20
    .line 21
    goto :goto_0

    .line 22
    :cond_0
    new-instance v2, Lty;

    .line 23
    .line 24
    invoke-direct {v2, p0, v0}, Lty;-><init>(Luj;Lacvx;)V

    .line 25
    .line 26
    .line 27
    :goto_0
    move-object v6, v2

    .line 28
    iget-object v0, v6, Lty;->c:Ljava/lang/Object;

    .line 29
    .line 30
    sget-object v7, Lacwf;->a:Lacwf;

    .line 31
    .line 32
    iget v2, v6, Lty;->e:I

    .line 33
    .line 34
    const/4 v8, 0x4

    .line 35
    const/4 v9, 0x3

    .line 36
    const/4 v10, 0x2

    .line 37
    const/4 v3, 0x1

    .line 38
    const/4 v11, 0x0

    .line 39
    if-eqz v2, :cond_5

    .line 40
    .line 41
    if-eq v2, v3, :cond_4

    .line 42
    .line 43
    if-eq v2, v10, :cond_3

    .line 44
    .line 45
    if-eq v2, v9, :cond_2

    .line 46
    .line 47
    if-ne v2, v8, :cond_1

    .line 48
    .line 49
    iget-object v1, v6, Lty;->b:Ljava/lang/Object;

    .line 50
    .line 51
    :try_start_0
    invoke-static {v0}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 52
    .line 53
    .line 54
    goto/16 :goto_5

    .line 55
    .line 56
    :catchall_0
    move-exception v0

    .line 57
    move-object v3, v1

    .line 58
    goto/16 :goto_6

    .line 59
    .line 60
    :cond_1
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 61
    .line 62
    const-string v1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 63
    .line 64
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 65
    .line 66
    .line 67
    throw v0

    .line 68
    :cond_2
    iget v1, v6, Lty;->a:I

    .line 69
    .line 70
    iget-object v2, v6, Lty;->g:Luc;

    .line 71
    .line 72
    invoke-static {v0}, Lacsp;->P(Ljava/lang/Object;)V

    .line 73
    .line 74
    .line 75
    goto/16 :goto_4

    .line 76
    .line 77
    :cond_3
    invoke-static {v0}, Lacsp;->P(Ljava/lang/Object;)V

    .line 78
    .line 79
    .line 80
    goto :goto_3

    .line 81
    :cond_4
    iget v2, v6, Lty;->a:I

    .line 82
    .line 83
    iget-object v3, v6, Lty;->f:Lahe;

    .line 84
    .line 85
    invoke-static {v0}, Lacsp;->P(Ljava/lang/Object;)V

    .line 86
    .line 87
    .line 88
    move-object v12, v3

    .line 89
    goto :goto_2

    .line 90
    :cond_5
    invoke-static {v0}, Lacsp;->P(Ljava/lang/Object;)V

    .line 91
    .line 92
    .line 93
    iget-object v0, p0, Luj;->i:Lvk;

    .line 94
    .line 95
    iget-object v2, p0, Luj;->d:Lsw;

    .line 96
    .line 97
    iget-boolean v2, v2, Lsw;->e:Z

    .line 98
    .line 99
    if-eq v3, v2, :cond_6

    .line 100
    .line 101
    move-object/from16 v2, p2

    .line 102
    .line 103
    move-object v4, v2

    .line 104
    goto :goto_1

    .line 105
    :cond_6
    move-object/from16 v2, p2

    .line 106
    .line 107
    move-object v4, v11

    .line 108
    :goto_1
    iput-object v2, v6, Lty;->f:Lahe;

    .line 109
    .line 110
    iput p1, v6, Lty;->a:I

    .line 111
    .line 112
    iput v3, v6, Lty;->e:I

    .line 113
    .line 114
    invoke-virtual {v0, v4, v6}, Lvk;->e(Lahe;Lacvx;)Ljava/lang/Object;

    .line 115
    .line 116
    .line 117
    move-result-object v0

    .line 118
    if-eq v0, v7, :cond_8

    .line 119
    .line 120
    move-object v12, v2

    .line 121
    move v2, p1

    .line 122
    :goto_2
    new-instance v0, Luc;

    .line 123
    .line 124
    const/4 v4, 0x1

    .line 125
    const/4 v5, 0x0

    .line 126
    const/4 v3, 0x0

    .line 127
    move-object v1, p0

    .line 128
    invoke-direct/range {v0 .. v5}, Luc;-><init>(Luj;ILacvx;I[B)V

    .line 129
    .line 130
    .line 131
    if-eqz v12, :cond_7

    .line 132
    .line 133
    iput-object v11, v6, Lty;->f:Lahe;

    .line 134
    .line 135
    iput-object v11, v6, Lty;->g:Luc;

    .line 136
    .line 137
    iput v2, v6, Lty;->a:I

    .line 138
    .line 139
    iput v10, v6, Lty;->e:I

    .line 140
    .line 141
    invoke-interface {v0, v12, v6}, Lacxw;->a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 142
    .line 143
    .line 144
    move-result-object v0

    .line 145
    if-eq v0, v7, :cond_8

    .line 146
    .line 147
    :goto_3
    sget-object v7, Lactx;->a:Lactx;

    .line 148
    .line 149
    goto :goto_7

    .line 150
    :cond_7
    iget-object v1, p0, Luj;->d:Lsw;

    .line 151
    .line 152
    iput-object v11, v6, Lty;->f:Lahe;

    .line 153
    .line 154
    iput-object v0, v6, Lty;->g:Luc;

    .line 155
    .line 156
    iput v2, v6, Lty;->a:I

    .line 157
    .line 158
    iput v9, v6, Lty;->e:I

    .line 159
    .line 160
    invoke-virtual {v1, v6}, Lsw;->a(Lacvx;)Ljava/lang/Object;

    .line 161
    .line 162
    .line 163
    move-result-object v1

    .line 164
    if-eq v1, v7, :cond_8

    .line 165
    .line 166
    move v13, v2

    .line 167
    move-object v2, v0

    .line 168
    move-object v0, v1

    .line 169
    move v1, v13

    .line 170
    :goto_4
    move-object v3, v0

    .line 171
    check-cast v3, Ljava/lang/AutoCloseable;

    .line 172
    .line 173
    :try_start_1
    move-object v0, v3

    .line 174
    check-cast v0, Lahe;

    .line 175
    .line 176
    iput-object v11, v6, Lty;->f:Lahe;

    .line 177
    .line 178
    iput-object v11, v6, Lty;->g:Luc;

    .line 179
    .line 180
    iput-object v3, v6, Lty;->b:Ljava/lang/Object;

    .line 181
    .line 182
    iput v1, v6, Lty;->a:I

    .line 183
    .line 184
    iput v8, v6, Lty;->e:I

    .line 185
    .line 186
    invoke-interface {v2, v0, v6}, Lacxw;->a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 187
    .line 188
    .line 189
    move-result-object v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 190
    if-eq v0, v7, :cond_8

    .line 191
    .line 192
    move-object v1, v3

    .line 193
    :goto_5
    invoke-static {v1, v11}, Lzws;->w(Ljava/lang/AutoCloseable;Ljava/lang/Throwable;)V

    .line 194
    .line 195
    .line 196
    sget-object v7, Lactx;->a:Lactx;

    .line 197
    .line 198
    goto :goto_7

    .line 199
    :catchall_1
    move-exception v0

    .line 200
    :goto_6
    move-object v1, v0

    .line 201
    :try_start_2
    throw v1
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_2

    .line 202
    :catchall_2
    move-exception v0

    .line 203
    invoke-static {v3, v1}, Lzws;->w(Ljava/lang/AutoCloseable;Ljava/lang/Throwable;)V

    .line 204
    .line 205
    .line 206
    throw v0

    .line 207
    :cond_8
    :goto_7
    return-object v7
.end method
