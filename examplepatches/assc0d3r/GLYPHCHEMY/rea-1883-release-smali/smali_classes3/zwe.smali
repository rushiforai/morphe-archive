.class public final synthetic Lzwe;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Thread$UncaughtExceptionHandler;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p3, p0, Lzwe;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lzwe;->b:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Lzwe;->a:Ljava/lang/Object;

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final uncaughtException(Ljava/lang/Thread;Ljava/lang/Throwable;)V
    .locals 17

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    move-object/from16 v2, p2

    .line 6
    .line 7
    iget v3, v0, Lzwe;->$cid:I

    .line 8
    .line 9
    if-eqz v3, :cond_5

    .line 10
    .line 11
    iget-object v3, v0, Lzwe;->b:Ljava/lang/Object;

    .line 12
    .line 13
    iget-object v4, v0, Lzwe;->a:Ljava/lang/Object;

    .line 14
    .line 15
    const-string v5, "CuiMetricServiceImpl.java"

    .line 16
    .line 17
    :try_start_0
    invoke-static {v2}, Lwmv;->b(Ljava/lang/Throwable;)Lwin;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    if-eqz v0, :cond_3

    .line 22
    .line 23
    iget-object v0, v0, Lwin;->a:Ljava/lang/Object;

    .line 24
    .line 25
    move-object v6, v0

    .line 26
    check-cast v6, Lwns;

    .line 27
    .line 28
    iget-object v6, v6, Lwns;->b:Lwyx;

    .line 29
    .line 30
    invoke-static {v6}, Luxz;->b(Lwyx;)Luxz;

    .line 31
    .line 32
    .line 33
    move-result-object v6

    .line 34
    if-eqz v6, :cond_3

    .line 35
    .line 36
    invoke-virtual {v6}, Luxz;->a()Luxx;

    .line 37
    .line 38
    .line 39
    move-result-object v7

    .line 40
    if-eqz v7, :cond_3

    .line 41
    .line 42
    invoke-virtual {v6}, Luxz;->c()Z

    .line 43
    .line 44
    .line 45
    move-result v7

    .line 46
    if-nez v7, :cond_3

    .line 47
    .line 48
    move-object v7, v0

    .line 49
    check-cast v7, Lwns;

    .line 50
    .line 51
    iget-object v7, v7, Lwns;->c:Ljava/util/UUID;

    .line 52
    .line 53
    invoke-virtual {v7}, Ljava/util/UUID;->getMostSignificantBits()J

    .line 54
    .line 55
    .line 56
    move-result-wide v8

    .line 57
    invoke-virtual {v7}, Ljava/util/UUID;->getLeastSignificantBits()J

    .line 58
    .line 59
    .line 60
    move-result-wide v10

    .line 61
    xor-long/2addr v8, v10

    .line 62
    const-wide v10, 0x7fffffffffffffffL

    .line 63
    .line 64
    .line 65
    .line 66
    .line 67
    and-long/2addr v8, v10

    .line 68
    const-wide/16 v10, 0x0

    .line 69
    .line 70
    cmp-long v7, v8, v10

    .line 71
    .line 72
    if-nez v7, :cond_0

    .line 73
    .line 74
    const-wide/16 v8, 0x1

    .line 75
    .line 76
    :cond_0
    invoke-static {v8, v9}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 77
    .line 78
    .line 79
    move-result-object v7

    .line 80
    check-cast v0, Lwns;

    .line 81
    .line 82
    iget-wide v10, v0, Lwns;->d:J

    .line 83
    .line 84
    invoke-static {v10, v11}, Labai;->b(J)Laawq;

    .line 85
    .line 86
    .line 87
    move-result-object v0

    .line 88
    iget-object v10, v6, Luxz;->b:Ljava/util/Queue;

    .line 89
    .line 90
    invoke-static {v10}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 91
    .line 92
    .line 93
    move-result-object v10

    .line 94
    new-instance v11, Lutv;

    .line 95
    .line 96
    const/4 v12, 0x3

    .line 97
    invoke-direct {v11, v12}, Lutv;-><init>(I)V

    .line 98
    .line 99
    .line 100
    invoke-interface {v10, v11}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 101
    .line 102
    .line 103
    move-result-object v10

    .line 104
    iget-object v6, v6, Luxz;->a:Lj$/util/concurrent/ConcurrentHashMap;

    .line 105
    .line 106
    invoke-virtual {v6}, Lj$/util/concurrent/ConcurrentHashMap;->entrySet()Ljava/util/Set;

    .line 107
    .line 108
    .line 109
    move-result-object v6

    .line 110
    invoke-static {v6}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 111
    .line 112
    .line 113
    move-result-object v6

    .line 114
    new-instance v11, Lutv;

    .line 115
    .line 116
    const/4 v12, 0x4

    .line 117
    invoke-direct {v11, v12}, Lutv;-><init>(I)V

    .line 118
    .line 119
    .line 120
    invoke-interface {v6, v11}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 121
    .line 122
    .line 123
    move-result-object v6

    .line 124
    invoke-static {v10, v6}, Lj$/util/stream/Stream$-CC;->concat(Lj$/util/stream/Stream;Lj$/util/stream/Stream;)Lj$/util/stream/Stream;

    .line 125
    .line 126
    .line 127
    move-result-object v6

    .line 128
    sget-object v10, Lwwd;->a:Lj$/util/stream/Collector;

    .line 129
    .line 130
    invoke-interface {v6, v10}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 131
    .line 132
    .line 133
    move-result-object v6

    .line 134
    check-cast v6, Lwyx;

    .line 135
    .line 136
    sget-object v10, Ladpn;->a:Ladpn;

    .line 137
    .line 138
    invoke-virtual {v10}, Laaxe;->n()Laawz;

    .line 139
    .line 140
    .line 141
    move-result-object v10

    .line 142
    invoke-virtual {v10}, Laawz;->O()V

    .line 143
    .line 144
    .line 145
    iget-object v11, v10, Laawz;->b:Laaxe;

    .line 146
    .line 147
    check-cast v11, Ladpn;

    .line 148
    .line 149
    iget v13, v11, Ladpn;->b:I

    .line 150
    .line 151
    const/4 v14, 0x1

    .line 152
    or-int/2addr v13, v14

    .line 153
    iput v13, v11, Ladpn;->b:I

    .line 154
    .line 155
    const/4 v13, 0x0

    .line 156
    iput v13, v11, Ladpn;->c:I

    .line 157
    .line 158
    invoke-virtual {v10}, Laawz;->O()V

    .line 159
    .line 160
    .line 161
    iget-object v11, v10, Laawz;->b:Laaxe;

    .line 162
    .line 163
    check-cast v11, Ladpn;

    .line 164
    .line 165
    const/4 v13, 0x2

    .line 166
    iput v13, v11, Ladpn;->f:I

    .line 167
    .line 168
    iget v15, v11, Ladpn;->b:I

    .line 169
    .line 170
    or-int/lit8 v15, v15, 0x8

    .line 171
    .line 172
    iput v15, v11, Ladpn;->b:I

    .line 173
    .line 174
    invoke-virtual {v10}, Laawz;->O()V

    .line 175
    .line 176
    .line 177
    iget-object v11, v10, Laawz;->b:Laaxe;

    .line 178
    .line 179
    check-cast v11, Ladpn;

    .line 180
    .line 181
    iget-object v15, v11, Ladpn;->g:Laaxu;

    .line 182
    .line 183
    invoke-interface {v15}, Laaxu;->c()Z

    .line 184
    .line 185
    .line 186
    move-result v16

    .line 187
    if-nez v16, :cond_1

    .line 188
    .line 189
    invoke-static {v15}, Laaxe;->E(Laaxu;)Laaxu;

    .line 190
    .line 191
    .line 192
    move-result-object v15

    .line 193
    iput-object v15, v11, Ladpn;->g:Laaxu;

    .line 194
    .line 195
    :cond_1
    iget-object v11, v11, Ladpn;->g:Laaxu;

    .line 196
    .line 197
    invoke-static {v6, v11}, Laavo;->C(Ljava/lang/Iterable;Ljava/util/List;)V

    .line 198
    .line 199
    .line 200
    invoke-virtual {v7}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 201
    .line 202
    .line 203
    invoke-virtual {v10}, Laawz;->O()V

    .line 204
    .line 205
    .line 206
    iget-object v6, v10, Laawz;->b:Laaxe;

    .line 207
    .line 208
    check-cast v6, Ladpn;

    .line 209
    .line 210
    iget v7, v6, Ladpn;->b:I

    .line 211
    .line 212
    or-int/2addr v7, v12

    .line 213
    iput v7, v6, Ladpn;->b:I

    .line 214
    .line 215
    iput-wide v8, v6, Ladpn;->e:J

    .line 216
    .line 217
    if-eqz v0, :cond_2

    .line 218
    .line 219
    invoke-virtual {v10}, Laawz;->O()V

    .line 220
    .line 221
    .line 222
    iget-object v6, v10, Laawz;->b:Laaxe;

    .line 223
    .line 224
    check-cast v6, Ladpn;

    .line 225
    .line 226
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 227
    .line 228
    .line 229
    iput-object v0, v6, Ladpn;->d:Laawq;

    .line 230
    .line 231
    iget v0, v6, Ladpn;->b:I

    .line 232
    .line 233
    or-int/2addr v0, v13

    .line 234
    iput v0, v6, Ladpn;->b:I

    .line 235
    .line 236
    :cond_2
    invoke-virtual {v10}, Laawz;->J()Laaxe;

    .line 237
    .line 238
    .line 239
    move-result-object v0

    .line 240
    check-cast v0, Ladpn;

    .line 241
    .line 242
    move-object v6, v3

    .line 243
    check-cast v6, Luya;

    .line 244
    .line 245
    iget-object v6, v6, Luya;->b:Labso;

    .line 246
    .line 247
    invoke-interface {v6}, Labso;->get()Ljava/lang/Object;

    .line 248
    .line 249
    .line 250
    move-result-object v6

    .line 251
    check-cast v6, Luxw;

    .line 252
    .line 253
    check-cast v3, Luya;

    .line 254
    .line 255
    iget-object v3, v3, Luya;->a:Luwg;

    .line 256
    .line 257
    invoke-static {}, Luwd;->a()Luwc;

    .line 258
    .line 259
    .line 260
    move-result-object v6

    .line 261
    invoke-virtual {v6, v14}, Luwc;->e(Z)V

    .line 262
    .line 263
    .line 264
    sget-object v7, Ladrf;->a:Ladrf;

    .line 265
    .line 266
    invoke-virtual {v7}, Laaxe;->n()Laawz;

    .line 267
    .line 268
    .line 269
    move-result-object v7

    .line 270
    invoke-virtual {v7}, Laawz;->O()V

    .line 271
    .line 272
    .line 273
    iget-object v8, v7, Laawz;->b:Laaxe;

    .line 274
    .line 275
    check-cast v8, Ladrf;

    .line 276
    .line 277
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 278
    .line 279
    .line 280
    iput-object v0, v8, Ladrf;->n:Ladpn;

    .line 281
    .line 282
    iget v0, v8, Ladrf;->b:I

    .line 283
    .line 284
    const/high16 v9, 0x80000

    .line 285
    .line 286
    or-int/2addr v0, v9

    .line 287
    iput v0, v8, Ladrf;->b:I

    .line 288
    .line 289
    invoke-virtual {v7}, Laawz;->J()Laaxe;

    .line 290
    .line 291
    .line 292
    move-result-object v0

    .line 293
    check-cast v0, Ladrf;

    .line 294
    .line 295
    invoke-virtual {v6, v0}, Luwc;->g(Ladrf;)V

    .line 296
    .line 297
    .line 298
    const/4 v0, 0x0

    .line 299
    iput-object v0, v6, Luwc;->b:Ladpo;

    .line 300
    .line 301
    invoke-virtual {v6}, Luwc;->a()Luwd;

    .line 302
    .line 303
    .line 304
    move-result-object v0

    .line 305
    invoke-virtual {v3, v0}, Luwg;->a(Luwd;)Lycb;
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 306
    .line 307
    .line 308
    goto :goto_0

    .line 309
    :catch_0
    move-exception v0

    .line 310
    :try_start_1
    sget-object v3, Lusp;->a:Lxhg;

    .line 311
    .line 312
    invoke-virtual {v3}, Lxgw;->d()Lxhu;

    .line 313
    .line 314
    .line 315
    move-result-object v3

    .line 316
    check-cast v3, Lxhd;

    .line 317
    .line 318
    invoke-interface {v3, v0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 319
    .line 320
    .line 321
    move-result-object v0

    .line 322
    check-cast v0, Lxhd;

    .line 323
    .line 324
    const-string v3, "com/google/android/libraries/performance/primes/metrics/cui/CuiMetricServiceImpl"

    .line 325
    .line 326
    const-string v6, "onApplicationStartup"

    .line 327
    .line 328
    const/16 v7, 0x94

    .line 329
    .line 330
    invoke-interface {v0, v3, v6, v7, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 331
    .line 332
    .line 333
    move-result-object v0

    .line 334
    check-cast v0, Lxhd;

    .line 335
    .line 336
    const-string v3, "Failed to end CUI."

    .line 337
    .line 338
    invoke-interface {v0, v3}, Lxhd;->t(Ljava/lang/String;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 339
    .line 340
    .line 341
    :cond_3
    :goto_0
    if-eqz v4, :cond_6

    .line 342
    .line 343
    invoke-interface {v4, v1, v2}, Ljava/lang/Thread$UncaughtExceptionHandler;->uncaughtException(Ljava/lang/Thread;Ljava/lang/Throwable;)V

    .line 344
    .line 345
    .line 346
    goto :goto_1

    .line 347
    :catchall_0
    move-exception v0

    .line 348
    if-eqz v4, :cond_4

    .line 349
    .line 350
    invoke-interface {v4, v1, v2}, Ljava/lang/Thread$UncaughtExceptionHandler;->uncaughtException(Ljava/lang/Thread;Ljava/lang/Throwable;)V

    .line 351
    .line 352
    .line 353
    :cond_4
    throw v0

    .line 354
    :cond_5
    iget-object v1, v0, Lzwe;->a:Ljava/lang/Object;

    .line 355
    .line 356
    iget-object v0, v0, Lzwe;->b:Ljava/lang/Object;

    .line 357
    .line 358
    monitor-enter v1

    .line 359
    :try_start_2
    check-cast v0, Laaqm;

    .line 360
    .line 361
    iput-object v2, v0, Laaqm;->b:Ljava/lang/Object;

    .line 362
    .line 363
    invoke-virtual {v1}, Ljava/lang/Object;->notify()V

    .line 364
    .line 365
    .line 366
    monitor-exit v1

    .line 367
    :cond_6
    :goto_1
    return-void

    .line 368
    :goto_2
    monitor-exit v1
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 369
    throw v0

    .line 370
    :catchall_1
    move-exception v0

    .line 371
    goto :goto_2
.end method
