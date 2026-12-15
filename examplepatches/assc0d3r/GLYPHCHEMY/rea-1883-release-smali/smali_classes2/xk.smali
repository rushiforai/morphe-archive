.class public final Lxk;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Ljava/lang/Object;

.field public final b:Lacul;

.field public c:Z

.field public d:Z

.field public e:Z

.field public final f:Ladbe;

.field private final g:Lsw;

.field private final h:Lsd;

.field private final i:Ladbe;

.field private final j:Ljava/util/Map;

.field private final k:Ljava/util/Map;

.field private final l:Ljava/util/Set;

.field private final m:Ljava/util/Set;

.field private n:Labh;

.field private o:Lyg;

.field private p:Lyh;

.field private q:Lyj;

.field private final r:Lxh;

.field private s:Ladby;


# direct methods
.method public constructor <init>(Lsw;Lsd;)V
    .locals 1

    .line 1
    const-string v0, "useCaseCameraContext"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object p1, p0, Lxk;->g:Lsw;

    .line 10
    .line 11
    iput-object p2, p0, Lxk;->h:Lsd;

    .line 12
    .line 13
    new-instance p1, Ljava/lang/Object;

    .line 14
    .line 15
    invoke-direct {p1}, Ljava/lang/Object;-><init>()V

    .line 16
    .line 17
    .line 18
    iput-object p1, p0, Lxk;->a:Ljava/lang/Object;

    .line 19
    .line 20
    sget-object p1, Ladbh;->a:Ladbh;

    .line 21
    .line 22
    new-instance p2, Ladbe;

    .line 23
    .line 24
    const/4 v0, 0x0

    .line 25
    invoke-direct {p2, v0, p1}, Ladbe;-><init>(ILacyz;)V

    .line 26
    .line 27
    .line 28
    iput-object p2, p0, Lxk;->i:Ladbe;

    .line 29
    .line 30
    new-instance p2, Lacul;

    .line 31
    .line 32
    invoke-direct {p2}, Lacul;-><init>()V

    .line 33
    .line 34
    .line 35
    iput-object p2, p0, Lxk;->b:Lacul;

    .line 36
    .line 37
    new-instance p2, Ljava/util/LinkedHashMap;

    .line 38
    .line 39
    invoke-direct {p2}, Ljava/util/LinkedHashMap;-><init>()V

    .line 40
    .line 41
    .line 42
    iput-object p2, p0, Lxk;->j:Ljava/util/Map;

    .line 43
    .line 44
    new-instance p2, Ljava/util/LinkedHashMap;

    .line 45
    .line 46
    invoke-direct {p2}, Ljava/util/LinkedHashMap;-><init>()V

    .line 47
    .line 48
    .line 49
    iput-object p2, p0, Lxk;->k:Ljava/util/Map;

    .line 50
    .line 51
    new-instance p2, Ljava/util/LinkedHashSet;

    .line 52
    .line 53
    invoke-direct {p2}, Ljava/util/LinkedHashSet;-><init>()V

    .line 54
    .line 55
    .line 56
    iput-object p2, p0, Lxk;->l:Ljava/util/Set;

    .line 57
    .line 58
    new-instance p2, Ljava/util/LinkedHashSet;

    .line 59
    .line 60
    invoke-direct {p2}, Ljava/util/LinkedHashSet;-><init>()V

    .line 61
    .line 62
    .line 63
    iput-object p2, p0, Lxk;->m:Ljava/util/Set;

    .line 64
    .line 65
    new-instance p2, Lxh;

    .line 66
    .line 67
    invoke-direct {p2, p0}, Lxh;-><init>(Lxk;)V

    .line 68
    .line 69
    .line 70
    iput-object p2, p0, Lxk;->r:Lxh;

    .line 71
    .line 72
    new-instance p2, Ladbe;

    .line 73
    .line 74
    invoke-direct {p2, v0, p1}, Ladbe;-><init>(ILacyz;)V

    .line 75
    .line 76
    .line 77
    iput-object p2, p0, Lxk;->f:Ladbe;

    .line 78
    .line 79
    return-void
.end method

.method private final d(Lahe;Z)Ljava/util/List;
    .locals 12

    .line 1
    new-instance v0, Lacyx;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iget-object v1, p0, Lxk;->a:Ljava/lang/Object;

    .line 7
    .line 8
    monitor-enter v1

    .line 9
    :try_start_0
    iget-boolean v2, p0, Lxk;->d:Z

    .line 10
    .line 11
    const/4 v3, 0x0

    .line 12
    if-nez v2, :cond_12

    .line 13
    .line 14
    const/4 v2, 0x0

    .line 15
    if-eqz p2, :cond_0

    .line 16
    .line 17
    iput-boolean v2, p0, Lxk;->c:Z

    .line 18
    .line 19
    :cond_0
    iget-boolean p2, p0, Lxk;->e:Z

    .line 20
    .line 21
    if-eqz p2, :cond_12

    .line 22
    .line 23
    iput-boolean v2, p0, Lxk;->e:Z

    .line 24
    .line 25
    iget-object p2, p0, Lxk;->l:Ljava/util/Set;

    .line 26
    .line 27
    invoke-interface {p2}, Ljava/util/Set;->isEmpty()Z

    .line 28
    .line 29
    .line 30
    move-result v4

    .line 31
    if-eqz v4, :cond_1

    .line 32
    .line 33
    iput-object v3, v0, Lacyx;->a:Ljava/lang/Object;

    .line 34
    .line 35
    invoke-virtual {p0}, Lxk;->a()Ljava/util/List;

    .line 36
    .line 37
    .line 38
    move-result-object p2

    .line 39
    goto :goto_0

    .line 40
    :cond_1
    iget-object v4, p0, Lxk;->i:Ladbe;

    .line 41
    .line 42
    invoke-virtual {v4}, Ladbe;->c()I

    .line 43
    .line 44
    .line 45
    move-result v4

    .line 46
    iget-object v10, p0, Lxk;->n:Labh;

    .line 47
    .line 48
    invoke-static {p2}, Lzws;->bd(Ljava/lang/Iterable;)Ljava/util/List;

    .line 49
    .line 50
    .line 51
    move-result-object v6

    .line 52
    iget-object p2, p0, Lxk;->h:Lsd;

    .line 53
    .line 54
    iget-object v5, p0, Lxk;->n:Labh;

    .line 55
    .line 56
    invoke-interface {p2, v5}, Lsd;->a(Labh;)Ljava/util/Map;

    .line 57
    .line 58
    .line 59
    move-result-object p2

    .line 60
    iget-object v5, p0, Lxk;->j:Ljava/util/Map;

    .line 61
    .line 62
    invoke-static {v5}, Lzws;->af(Ljava/util/Map;)Ljava/util/Map;

    .line 63
    .line 64
    .line 65
    move-result-object v5

    .line 66
    invoke-static {p2, v5}, Lzws;->ac(Ljava/util/Map;Ljava/util/Map;)Ljava/util/Map;

    .line 67
    .line 68
    .line 69
    move-result-object v7

    .line 70
    iget-object p2, p0, Lxk;->k:Ljava/util/Map;

    .line 71
    .line 72
    invoke-static {p2}, Lzws;->ag(Ljava/util/Map;)Ljava/util/Map;

    .line 73
    .line 74
    .line 75
    move-result-object v8

    .line 76
    sget-object p2, Lwl;->b:Laka;

    .line 77
    .line 78
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 79
    .line 80
    .line 81
    move-result-object v5

    .line 82
    invoke-interface {v8, p2, v5}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 83
    .line 84
    .line 85
    iget-object p2, p0, Lxk;->m:Ljava/util/Set;

    .line 86
    .line 87
    invoke-static {p2}, Lzws;->bf(Ljava/util/Collection;)Ljava/util/List;

    .line 88
    .line 89
    .line 90
    move-result-object v9

    .line 91
    iget-object p2, p0, Lxk;->r:Lxh;

    .line 92
    .line 93
    invoke-interface {v9, p2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 94
    .line 95
    .line 96
    new-instance v5, Labd;

    .line 97
    .line 98
    const/16 v11, 0x20

    .line 99
    .line 100
    invoke-direct/range {v5 .. v11}, Labd;-><init>(Ljava/util/List;Ljava/util/Map;Ljava/util/Map;Ljava/util/List;Labh;I)V

    .line 101
    .line 102
    .line 103
    iput-object v5, v0, Lacyx;->a:Ljava/lang/Object;

    .line 104
    .line 105
    iget-object p2, p0, Lxk;->s:Ladby;

    .line 106
    .line 107
    if-eqz p2, :cond_2

    .line 108
    .line 109
    iget-object v5, p0, Lxk;->b:Lacul;

    .line 110
    .line 111
    new-instance v6, Lxi;

    .line 112
    .line 113
    invoke-direct {v6, v4, p2}, Lxi;-><init>(ILadby;)V

    .line 114
    .line 115
    .line 116
    invoke-virtual {v5, v6}, Lacul;->addLast(Ljava/lang/Object;)V

    .line 117
    .line 118
    .line 119
    iget-object p2, p0, Lxk;->f:Ladbe;

    .line 120
    .line 121
    invoke-virtual {p2}, Ladbe;->c()I

    .line 122
    .line 123
    .line 124
    :cond_2
    iput-object v3, p0, Lxk;->s:Ladby;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 125
    .line 126
    move-object p2, v3

    .line 127
    :goto_0
    monitor-exit v1

    .line 128
    iget-object v1, v0, Lacyx;->a:Ljava/lang/Object;

    .line 129
    .line 130
    if-nez v1, :cond_3

    .line 131
    .line 132
    invoke-virtual {p1}, Lahe;->d()V

    .line 133
    .line 134
    .line 135
    move-object v3, p2

    .line 136
    return-object v3

    .line 137
    :cond_3
    const-string p2, "CXCP"

    .line 138
    .line 139
    const/4 v1, 0x3

    .line 140
    invoke-static {p2, v1}, Lamq;->f(Ljava/lang/String;I)Z

    .line 141
    .line 142
    .line 143
    move-result p2

    .line 144
    if-eqz p2, :cond_4

    .line 145
    .line 146
    iget-object p2, v0, Lacyx;->a:Ljava/lang/Object;

    .line 147
    .line 148
    invoke-static {p2}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 149
    .line 150
    .line 151
    :cond_4
    iget-object p2, v0, Lacyx;->a:Ljava/lang/Object;

    .line 152
    .line 153
    check-cast p2, Labd;

    .line 154
    .line 155
    const-string v4, "request"

    .line 156
    .line 157
    invoke-static {p2, v4}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 158
    .line 159
    .line 160
    iget-object v4, p1, Lahe;->b:Lagy;

    .line 161
    .line 162
    invoke-interface {v4}, Lagy;->a()Z

    .line 163
    .line 164
    .line 165
    move-result v4

    .line 166
    if-nez v4, :cond_11

    .line 167
    .line 168
    iget-object v4, p1, Lahe;->d:Lahy;

    .line 169
    .line 170
    invoke-virtual {v4, p2}, Lahy;->c(Labd;)V

    .line 171
    .line 172
    .line 173
    iget-object p2, v0, Lacyx;->a:Ljava/lang/Object;

    .line 174
    .line 175
    check-cast p2, Labd;

    .line 176
    .line 177
    iget-object p2, p2, Labd;->b:Ljava/util/Map;

    .line 178
    .line 179
    sget-object v0, Landroid/hardware/camera2/CaptureRequest;->CONTROL_AE_MODE:Landroid/hardware/camera2/CaptureRequest$Key;

    .line 180
    .line 181
    const-string v4, "CONTROL_AE_MODE"

    .line 182
    .line 183
    invoke-static {v0, v4}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 184
    .line 185
    .line 186
    invoke-static {p2, v0}, Lxk;->e(Ljava/util/Map;Landroid/hardware/camera2/CaptureRequest$Key;)Ljava/lang/Integer;

    .line 187
    .line 188
    .line 189
    move-result-object v0

    .line 190
    if-eqz v0, :cond_5

    .line 191
    .line 192
    invoke-virtual {v0}, Ljava/lang/Number;->intValue()I

    .line 193
    .line 194
    .line 195
    move-result v0

    .line 196
    sget-object v4, Lyg;->a:Ljava/util/List;

    .line 197
    .line 198
    invoke-static {v0}, Ljz;->V(I)Lyg;

    .line 199
    .line 200
    .line 201
    move-result-object v0

    .line 202
    move-object v5, v0

    .line 203
    goto :goto_1

    .line 204
    :cond_5
    move-object v5, v3

    .line 205
    :goto_1
    sget-object v0, Landroid/hardware/camera2/CaptureRequest;->CONTROL_AF_MODE:Landroid/hardware/camera2/CaptureRequest$Key;

    .line 206
    .line 207
    const-string v4, "CONTROL_AF_MODE"

    .line 208
    .line 209
    invoke-static {v0, v4}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 210
    .line 211
    .line 212
    invoke-static {p2, v0}, Lxk;->e(Ljava/util/Map;Landroid/hardware/camera2/CaptureRequest$Key;)Ljava/lang/Integer;

    .line 213
    .line 214
    .line 215
    move-result-object v0

    .line 216
    if-eqz v0, :cond_6

    .line 217
    .line 218
    invoke-virtual {v0}, Ljava/lang/Number;->intValue()I

    .line 219
    .line 220
    .line 221
    move-result v0

    .line 222
    sget-object v4, Lyh;->a:Ljava/util/List;

    .line 223
    .line 224
    invoke-static {v0}, Ljz;->U(I)Lyh;

    .line 225
    .line 226
    .line 227
    move-result-object v0

    .line 228
    move-object v6, v0

    .line 229
    goto :goto_2

    .line 230
    :cond_6
    move-object v6, v3

    .line 231
    :goto_2
    sget-object v0, Landroid/hardware/camera2/CaptureRequest;->CONTROL_AWB_MODE:Landroid/hardware/camera2/CaptureRequest$Key;

    .line 232
    .line 233
    const-string v4, "CONTROL_AWB_MODE"

    .line 234
    .line 235
    invoke-static {v0, v4}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 236
    .line 237
    .line 238
    invoke-static {p2, v0}, Lxk;->e(Ljava/util/Map;Landroid/hardware/camera2/CaptureRequest$Key;)Ljava/lang/Integer;

    .line 239
    .line 240
    .line 241
    move-result-object p2

    .line 242
    if-eqz p2, :cond_9

    .line 243
    .line 244
    invoke-virtual {p2}, Ljava/lang/Number;->intValue()I

    .line 245
    .line 246
    .line 247
    move-result p2

    .line 248
    sget-object v0, Lyj;->a:Ljava/util/List;

    .line 249
    .line 250
    invoke-interface {v0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 251
    .line 252
    .line 253
    move-result-object v0

    .line 254
    :goto_3
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 255
    .line 256
    .line 257
    move-result v4

    .line 258
    if-eqz v4, :cond_7

    .line 259
    .line 260
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 261
    .line 262
    .line 263
    move-result-object v4

    .line 264
    move-object v7, v4

    .line 265
    check-cast v7, Lyj;

    .line 266
    .line 267
    iget v7, v7, Lyj;->b:I

    .line 268
    .line 269
    if-eq v7, p2, :cond_8

    .line 270
    .line 271
    goto :goto_3

    .line 272
    :cond_7
    move-object v4, v3

    .line 273
    :cond_8
    check-cast v4, Lyj;

    .line 274
    .line 275
    move-object v7, v4

    .line 276
    goto :goto_4

    .line 277
    :cond_9
    move-object v7, v3

    .line 278
    :goto_4
    const/4 p2, 0x1

    .line 279
    if-eqz v5, :cond_a

    .line 280
    .line 281
    iget-object v0, p0, Lxk;->o:Lyg;

    .line 282
    .line 283
    invoke-static {v5, v0}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 284
    .line 285
    .line 286
    move-result v0

    .line 287
    if-nez v0, :cond_a

    .line 288
    .line 289
    move v0, p2

    .line 290
    goto :goto_5

    .line 291
    :cond_a
    move v0, v2

    .line 292
    :goto_5
    if-eqz v6, :cond_b

    .line 293
    .line 294
    iget-object v4, p0, Lxk;->p:Lyh;

    .line 295
    .line 296
    invoke-static {v6, v4}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 297
    .line 298
    .line 299
    move-result v4

    .line 300
    if-nez v4, :cond_b

    .line 301
    .line 302
    move v4, p2

    .line 303
    goto :goto_6

    .line 304
    :cond_b
    move v4, v2

    .line 305
    :goto_6
    if-eqz v7, :cond_c

    .line 306
    .line 307
    iget-object v8, p0, Lxk;->q:Lyj;

    .line 308
    .line 309
    invoke-static {v7, v8}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 310
    .line 311
    .line 312
    move-result v8

    .line 313
    if-nez v8, :cond_c

    .line 314
    .line 315
    move v2, p2

    .line 316
    :cond_c
    if-nez v0, :cond_d

    .line 317
    .line 318
    if-nez v4, :cond_d

    .line 319
    .line 320
    if-eqz v2, :cond_13

    .line 321
    .line 322
    :cond_d
    const-string p2, "CXCP"

    .line 323
    .line 324
    invoke-static {p2, v1}, Lamq;->f(Ljava/lang/String;I)Z

    .line 325
    .line 326
    .line 327
    move-result p2

    .line 328
    if-eqz p2, :cond_e

    .line 329
    .line 330
    invoke-static {v5}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 331
    .line 332
    .line 333
    invoke-static {v6}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 334
    .line 335
    .line 336
    invoke-static {v7}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 337
    .line 338
    .line 339
    :cond_e
    sget p2, Lyx;->a:I

    .line 340
    .line 341
    const/4 v9, 0x0

    .line 342
    const/4 v10, 0x0

    .line 343
    const/4 v8, 0x0

    .line 344
    move-object v4, p1

    .line 345
    invoke-interface/range {v4 .. v10}, Lyz;->a(Lyg;Lyh;Lyj;Ljava/util/List;Ljava/util/List;Ljava/util/List;)Ladco;

    .line 346
    .line 347
    .line 348
    if-eqz v5, :cond_f

    .line 349
    .line 350
    iput-object v5, p0, Lxk;->o:Lyg;

    .line 351
    .line 352
    :cond_f
    if-eqz v6, :cond_10

    .line 353
    .line 354
    iput-object v6, p0, Lxk;->p:Lyh;

    .line 355
    .line 356
    :cond_10
    if-eqz v7, :cond_13

    .line 357
    .line 358
    iput-object v7, p0, Lxk;->q:Lyj;

    .line 359
    .line 360
    goto :goto_7

    .line 361
    :cond_11
    move-object v4, p1

    .line 362
    const-string p0, "Cannot call startRepeating on "

    .line 363
    .line 364
    const-string p1, " after close."

    .line 365
    .line 366
    invoke-static {v4, p0, p1}, La;->ce(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 367
    .line 368
    .line 369
    move-result-object p0

    .line 370
    new-instance p1, Ljava/lang/IllegalStateException;

    .line 371
    .line 372
    invoke-direct {p1, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 373
    .line 374
    .line 375
    throw p1

    .line 376
    :cond_12
    monitor-exit v1

    .line 377
    :cond_13
    :goto_7
    return-object v3

    .line 378
    :catchall_0
    move-exception v0

    .line 379
    move-object p0, v0

    .line 380
    monitor-exit v1

    .line 381
    throw p0
.end method

.method private static final e(Ljava/util/Map;Landroid/hardware/camera2/CaptureRequest$Key;)Ljava/lang/Integer;
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    if-eqz p0, :cond_0

    .line 3
    .line 4
    invoke-interface {p0, p1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 5
    .line 6
    .line 7
    move-result-object p0

    .line 8
    goto :goto_0

    .line 9
    :cond_0
    move-object p0, v0

    .line 10
    :goto_0
    instance-of p1, p0, Ljava/lang/Integer;

    .line 11
    .line 12
    if-eqz p1, :cond_1

    .line 13
    .line 14
    move-object v0, p0

    .line 15
    check-cast v0, Ljava/lang/Integer;

    .line 16
    .line 17
    :cond_1
    return-object v0
.end method


# virtual methods
.method public final a()Ljava/util/List;
    .locals 3

    .line 1
    new-instance v0, Lacvd;

    .line 2
    .line 3
    const/16 v1, 0xa

    .line 4
    .line 5
    invoke-direct {v0, v1}, Lacvd;-><init>(I)V

    .line 6
    .line 7
    .line 8
    :goto_0
    iget-object v1, p0, Lxk;->b:Lacul;

    .line 9
    .line 10
    invoke-interface {v1}, Ljava/util/Collection;->isEmpty()Z

    .line 11
    .line 12
    .line 13
    move-result v2

    .line 14
    if-nez v2, :cond_0

    .line 15
    .line 16
    invoke-virtual {v1}, Lacul;->removeFirst()Ljava/lang/Object;

    .line 17
    .line 18
    .line 19
    move-result-object v1

    .line 20
    check-cast v1, Lxi;

    .line 21
    .line 22
    iget-object v1, v1, Lxi;->b:Ladby;

    .line 23
    .line 24
    invoke-interface {v0, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 25
    .line 26
    .line 27
    iget-object v1, p0, Lxk;->f:Ladbe;

    .line 28
    .line 29
    invoke-virtual {v1}, Ladbe;->a()I

    .line 30
    .line 31
    .line 32
    goto :goto_0

    .line 33
    :cond_0
    invoke-virtual {v0}, Lacvd;->f()Ljava/util/List;

    .line 34
    .line 35
    .line 36
    move-result-object v0

    .line 37
    iget-object v1, p0, Lxk;->s:Ladby;

    .line 38
    .line 39
    invoke-static {v1}, Lzws;->am(Ljava/lang/Object;)Ljava/util/List;

    .line 40
    .line 41
    .line 42
    move-result-object v1

    .line 43
    const/4 v2, 0x0

    .line 44
    iput-object v2, p0, Lxk;->s:Ladby;

    .line 45
    .line 46
    invoke-static {v0, v1}, Lzws;->aW(Ljava/util/Collection;Ljava/lang/Iterable;)Ljava/util/List;

    .line 47
    .line 48
    .line 49
    move-result-object p0

    .line 50
    return-object p0
.end method

.method public final b(Lahe;Lacvx;)Ljava/lang/Object;
    .locals 6

    .line 1
    instance-of v0, p2, Lxj;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p2

    .line 6
    check-cast v0, Lxj;

    .line 7
    .line 8
    iget v1, v0, Lxj;->c:I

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
    iput v1, v0, Lxj;->c:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Lxj;

    .line 21
    .line 22
    invoke-direct {v0, p0, p2}, Lxj;-><init>(Lxk;Lacvx;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    iget-object p2, v0, Lxj;->a:Ljava/lang/Object;

    .line 26
    .line 27
    sget-object v1, Lacwf;->a:Lacwf;

    .line 28
    .line 29
    iget v2, v0, Lxj;->c:I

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
    iget-object p1, v0, Lxj;->d:Lacyx;

    .line 38
    .line 39
    :try_start_0
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_0
    .catch Ljava/util/concurrent/CancellationException; {:try_start_0 .. :try_end_0} :catch_1

    .line 40
    .line 41
    .line 42
    goto :goto_1

    .line 43
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 44
    .line 45
    const-string p1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 46
    .line 47
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 48
    .line 49
    .line 50
    throw p0

    .line 51
    :cond_2
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 52
    .line 53
    .line 54
    new-instance p2, Lacyx;

    .line 55
    .line 56
    invoke-direct {p2}, Ljava/lang/Object;-><init>()V

    .line 57
    .line 58
    .line 59
    if-eqz p1, :cond_3

    .line 60
    .line 61
    invoke-direct {p0, p1, v3}, Lxk;->d(Lahe;Z)Ljava/util/List;

    .line 62
    .line 63
    .line 64
    move-result-object p0

    .line 65
    iput-object p0, p2, Lacyx;->a:Ljava/lang/Object;

    .line 66
    .line 67
    goto :goto_3

    .line 68
    :cond_3
    :try_start_1
    iget-object p1, p0, Lxk;->g:Lsw;

    .line 69
    .line 70
    iput-object p2, v0, Lxj;->d:Lacyx;

    .line 71
    .line 72
    iput v4, v0, Lxj;->c:I

    .line 73
    .line 74
    invoke-virtual {p1, v0}, Lsw;->a(Lacvx;)Ljava/lang/Object;

    .line 75
    .line 76
    .line 77
    move-result-object p1
    :try_end_1
    .catch Ljava/util/concurrent/CancellationException; {:try_start_1 .. :try_end_1} :catch_0

    .line 78
    if-eq p1, v1, :cond_7

    .line 79
    .line 80
    move-object v5, p2

    .line 81
    move-object p2, p1

    .line 82
    move-object p1, v5

    .line 83
    :goto_1
    :try_start_2
    check-cast p2, Ljava/lang/AutoCloseable;
    :try_end_2
    .catch Ljava/util/concurrent/CancellationException; {:try_start_2 .. :try_end_2} :catch_1

    .line 84
    .line 85
    :try_start_3
    move-object v0, p2

    .line 86
    check-cast v0, Lahe;

    .line 87
    .line 88
    invoke-direct {p0, v0, v4}, Lxk;->d(Lahe;Z)Ljava/util/List;

    .line 89
    .line 90
    .line 91
    move-result-object v0

    .line 92
    iput-object v0, p1, Lacyx;->a:Ljava/lang/Object;
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 93
    .line 94
    const/4 v0, 0x0

    .line 95
    :try_start_4
    invoke-static {p2, v0}, Lzws;->w(Ljava/lang/AutoCloseable;Ljava/lang/Throwable;)V
    :try_end_4
    .catch Ljava/util/concurrent/CancellationException; {:try_start_4 .. :try_end_4} :catch_1

    .line 96
    .line 97
    .line 98
    goto :goto_2

    .line 99
    :catchall_0
    move-exception v0

    .line 100
    :try_start_5
    throw v0
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_1

    .line 101
    :catchall_1
    move-exception v1

    .line 102
    :try_start_6
    invoke-static {p2, v0}, Lzws;->w(Ljava/lang/AutoCloseable;Ljava/lang/Throwable;)V

    .line 103
    .line 104
    .line 105
    throw v1
    :try_end_6
    .catch Ljava/util/concurrent/CancellationException; {:try_start_6 .. :try_end_6} :catch_1

    .line 106
    :catch_0
    move-object p1, p2

    .line 107
    :catch_1
    const-string p2, "CXCP"

    .line 108
    .line 109
    const/4 v0, 0x3

    .line 110
    invoke-static {p2, v0}, Lamq;->f(Ljava/lang/String;I)Z

    .line 111
    .line 112
    .line 113
    move-result p2

    .line 114
    if-eqz p2, :cond_4

    .line 115
    .line 116
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 117
    .line 118
    .line 119
    :cond_4
    iget-object p2, p0, Lxk;->a:Ljava/lang/Object;

    .line 120
    .line 121
    monitor-enter p2

    .line 122
    :try_start_7
    iput-boolean v3, p0, Lxk;->c:Z

    .line 123
    .line 124
    iput-boolean v3, p0, Lxk;->e:Z

    .line 125
    .line 126
    iget-object v0, p1, Lacyx;->a:Ljava/lang/Object;

    .line 127
    .line 128
    check-cast v0, Ljava/util/List;

    .line 129
    .line 130
    if-nez v0, :cond_5

    .line 131
    .line 132
    sget-object v0, Lacuo;->a:Lacuo;

    .line 133
    .line 134
    :cond_5
    invoke-virtual {p0}, Lxk;->a()Ljava/util/List;

    .line 135
    .line 136
    .line 137
    move-result-object p0

    .line 138
    invoke-static {v0, p0}, Lzws;->aW(Ljava/util/Collection;Ljava/lang/Iterable;)Ljava/util/List;

    .line 139
    .line 140
    .line 141
    move-result-object p0

    .line 142
    iput-object p0, p1, Lacyx;->a:Ljava/lang/Object;
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_2

    .line 143
    .line 144
    monitor-exit p2

    .line 145
    :goto_2
    move-object p2, p1

    .line 146
    :goto_3
    iget-object p0, p2, Lacyx;->a:Ljava/lang/Object;

    .line 147
    .line 148
    check-cast p0, Ljava/util/List;

    .line 149
    .line 150
    if-eqz p0, :cond_6

    .line 151
    .line 152
    invoke-interface {p0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 153
    .line 154
    .line 155
    move-result-object p0

    .line 156
    :goto_4
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 157
    .line 158
    .line 159
    move-result p1

    .line 160
    if-eqz p1, :cond_6

    .line 161
    .line 162
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 163
    .line 164
    .line 165
    move-result-object p1

    .line 166
    check-cast p1, Ladby;

    .line 167
    .line 168
    sget-object p2, Lactx;->a:Lactx;

    .line 169
    .line 170
    invoke-virtual {p1, p2}, Ladef;->S(Ljava/lang/Object;)Z

    .line 171
    .line 172
    .line 173
    goto :goto_4

    .line 174
    :cond_6
    sget-object v1, Lactx;->a:Lactx;

    .line 175
    .line 176
    :cond_7
    return-object v1

    .line 177
    :catchall_2
    move-exception p0

    .line 178
    monitor-exit p2

    .line 179
    throw p0
.end method

.method public final c(Ljava/util/Map;Ljava/util/Map;Ljava/util/Set;Labh;Ljava/util/Set;Lahe;)Lactk;
    .locals 3

    .line 1
    iget-object v0, p0, Lxk;->a:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iget-boolean v1, p0, Lxk;->d:Z

    .line 5
    .line 6
    if-eqz v1, :cond_0

    .line 7
    .line 8
    new-instance p0, Ladby;

    .line 9
    .line 10
    invoke-direct {p0}, Ladby;-><init>()V

    .line 11
    .line 12
    .line 13
    new-instance p1, Ljava/util/concurrent/CancellationException;

    .line 14
    .line 15
    const-string p2, "UseCaseCameraState closed"

    .line 16
    .line 17
    invoke-direct {p1, p2}, Ljava/util/concurrent/CancellationException;-><init>(Ljava/lang/String;)V

    .line 18
    .line 19
    .line 20
    invoke-virtual {p0, p1}, Ladby;->c(Ljava/lang/Throwable;)Z

    .line 21
    .line 22
    .line 23
    sget-object p1, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 24
    .line 25
    new-instance p2, Lactk;

    .line 26
    .line 27
    invoke-direct {p2, p0, p1}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 28
    .line 29
    .line 30
    goto :goto_0

    .line 31
    :cond_0
    const-string v1, "CXCP"

    .line 32
    .line 33
    const/4 v2, 0x3

    .line 34
    invoke-static {v1, v2}, Lamq;->f(Ljava/lang/String;I)Z

    .line 35
    .line 36
    .line 37
    move-result v1

    .line 38
    if-eqz v1, :cond_1

    .line 39
    .line 40
    invoke-static {p1}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 41
    .line 42
    .line 43
    invoke-static {p2}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 44
    .line 45
    .line 46
    invoke-static {p3}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 47
    .line 48
    .line 49
    invoke-static {p4}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 50
    .line 51
    .line 52
    :cond_1
    if-eqz p1, :cond_2

    .line 53
    .line 54
    iget-object v1, p0, Lxk;->j:Ljava/util/Map;

    .line 55
    .line 56
    invoke-interface {v1}, Ljava/util/Map;->clear()V

    .line 57
    .line 58
    .line 59
    invoke-interface {v1, p1}, Ljava/util/Map;->putAll(Ljava/util/Map;)V

    .line 60
    .line 61
    .line 62
    :cond_2
    if-eqz p2, :cond_3

    .line 63
    .line 64
    iget-object p1, p0, Lxk;->k:Ljava/util/Map;

    .line 65
    .line 66
    invoke-interface {p1}, Ljava/util/Map;->clear()V

    .line 67
    .line 68
    .line 69
    invoke-interface {p1, p2}, Ljava/util/Map;->putAll(Ljava/util/Map;)V

    .line 70
    .line 71
    .line 72
    :cond_3
    if-eqz p3, :cond_4

    .line 73
    .line 74
    iget-object p1, p0, Lxk;->l:Ljava/util/Set;

    .line 75
    .line 76
    invoke-interface {p1}, Ljava/util/Set;->clear()V

    .line 77
    .line 78
    .line 79
    invoke-interface {p1, p3}, Ljava/util/Set;->addAll(Ljava/util/Collection;)Z

    .line 80
    .line 81
    .line 82
    :cond_4
    iput-object p4, p0, Lxk;->n:Labh;

    .line 83
    .line 84
    if-eqz p5, :cond_5

    .line 85
    .line 86
    iget-object p1, p0, Lxk;->m:Ljava/util/Set;

    .line 87
    .line 88
    invoke-interface {p1}, Ljava/util/Set;->clear()V

    .line 89
    .line 90
    .line 91
    invoke-interface {p1, p5}, Ljava/util/Set;->addAll(Ljava/util/Collection;)Z

    .line 92
    .line 93
    .line 94
    :cond_5
    iget-object p1, p0, Lxk;->s:Ladby;

    .line 95
    .line 96
    if-nez p1, :cond_6

    .line 97
    .line 98
    new-instance p1, Ladby;

    .line 99
    .line 100
    invoke-direct {p1}, Ladby;-><init>()V

    .line 101
    .line 102
    .line 103
    iput-object p1, p0, Lxk;->s:Ladby;

    .line 104
    .line 105
    :cond_6
    const/4 p1, 0x1

    .line 106
    iput-boolean p1, p0, Lxk;->e:Z

    .line 107
    .line 108
    if-nez p6, :cond_8

    .line 109
    .line 110
    iget-boolean p2, p0, Lxk;->c:Z

    .line 111
    .line 112
    if-eqz p2, :cond_7

    .line 113
    .line 114
    new-instance p2, Lactk;

    .line 115
    .line 116
    iget-object p0, p0, Lxk;->s:Ladby;

    .line 117
    .line 118
    invoke-static {p0}, Lacyo;->c(Ljava/lang/Object;)V

    .line 119
    .line 120
    .line 121
    sget-object p1, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 122
    .line 123
    invoke-direct {p2, p0, p1}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 124
    .line 125
    .line 126
    goto :goto_0

    .line 127
    :cond_7
    iput-boolean p1, p0, Lxk;->c:Z

    .line 128
    .line 129
    :cond_8
    new-instance p2, Lactk;

    .line 130
    .line 131
    iget-object p0, p0, Lxk;->s:Ladby;

    .line 132
    .line 133
    invoke-static {p0}, Lacyo;->c(Ljava/lang/Object;)V

    .line 134
    .line 135
    .line 136
    sget-object p1, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 137
    .line 138
    invoke-direct {p2, p0, p1}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 139
    .line 140
    .line 141
    :goto_0
    monitor-exit v0

    .line 142
    return-object p2

    .line 143
    :catchall_0
    move-exception p0

    .line 144
    monitor-exit v0

    .line 145
    throw p0
.end method
