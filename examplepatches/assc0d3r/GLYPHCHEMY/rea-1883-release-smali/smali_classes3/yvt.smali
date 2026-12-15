.class public final synthetic Lyvt;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lacxs;


# instance fields
.field public final synthetic a:Lyut;

.field public final synthetic b:Lyvu;

.field public final synthetic c:Lyvv;


# direct methods
.method public synthetic constructor <init>(Lyut;Lyvu;Lyvv;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lyvt;->a:Lyut;

    .line 5
    .line 6
    iput-object p2, p0, Lyvt;->b:Lyvu;

    .line 7
    .line 8
    iput-object p3, p0, Lyvt;->c:Lyvv;

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 21

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    check-cast v1, Lyvu;

    .line 6
    .line 7
    const-string v2, "it"

    .line 8
    .line 9
    invoke-static {v1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 10
    .line 11
    .line 12
    sget-wide v1, Lyvd;->a:J

    .line 13
    .line 14
    new-instance v1, Lacbm;

    .line 15
    .line 16
    const/4 v2, 0x1

    .line 17
    invoke-direct {v1, v2}, Lacbm;-><init>(I)V

    .line 18
    .line 19
    .line 20
    new-instance v3, Lyvc;

    .line 21
    .line 22
    invoke-direct {v3}, Ljava/lang/Object;-><init>()V

    .line 23
    .line 24
    .line 25
    invoke-virtual {v3, v1}, Lyvc;->d(Lwsj;)V

    .line 26
    .line 27
    .line 28
    const/high16 v1, 0x400000

    .line 29
    .line 30
    invoke-virtual {v3, v1}, Lyvc;->c(I)V

    .line 31
    .line 32
    .line 33
    const-wide v4, 0x7fffffffffffffffL

    .line 34
    .line 35
    .line 36
    .line 37
    .line 38
    invoke-virtual {v3, v4, v5}, Lyvc;->a(J)V

    .line 39
    .line 40
    .line 41
    sget-wide v4, Lyvd;->a:J

    .line 42
    .line 43
    invoke-virtual {v3, v4, v5}, Lyvc;->b(J)V

    .line 44
    .line 45
    .line 46
    sget-object v1, Lywi;->a:Lywi;

    .line 47
    .line 48
    invoke-virtual {v3, v1}, Lyvc;->e(Lywi;)V

    .line 49
    .line 50
    .line 51
    iget-object v1, v0, Lyvt;->a:Lyut;

    .line 52
    .line 53
    iget-object v4, v1, Lyut;->a:Landroid/content/Context;

    .line 54
    .line 55
    if-eqz v4, :cond_10

    .line 56
    .line 57
    iget-object v5, v0, Lyvt;->b:Lyvu;

    .line 58
    .line 59
    iput-object v4, v3, Lyvc;->a:Landroid/content/Context;

    .line 60
    .line 61
    iget-object v4, v5, Lyvu;->a:Ljava/net/URI;

    .line 62
    .line 63
    iput-object v4, v3, Lyvc;->b:Ljava/net/URI;

    .line 64
    .line 65
    iget-object v4, v5, Lyvu;->c:Ljava/lang/Integer;

    .line 66
    .line 67
    iput-object v4, v3, Lyvc;->g:Ljava/lang/Integer;

    .line 68
    .line 69
    iget-object v4, v5, Lyvu;->d:Ljava/lang/Integer;

    .line 70
    .line 71
    iput-object v4, v3, Lyvc;->h:Ljava/lang/Integer;

    .line 72
    .line 73
    iget-wide v6, v5, Lyvu;->b:J

    .line 74
    .line 75
    iput-wide v6, v3, Lyvc;->i:J

    .line 76
    .line 77
    iget-byte v4, v3, Lyvc;->n:B

    .line 78
    .line 79
    or-int/2addr v4, v2

    .line 80
    int-to-byte v4, v4

    .line 81
    iput-byte v4, v3, Lyvc;->n:B

    .line 82
    .line 83
    iget-object v4, v1, Lyut;->d:Ljava/util/concurrent/Executor;

    .line 84
    .line 85
    if-eqz v4, :cond_f

    .line 86
    .line 87
    iput-object v4, v3, Lyvc;->c:Ljava/util/concurrent/Executor;

    .line 88
    .line 89
    iget-object v4, v1, Lyut;->e:Ljava/util/concurrent/Executor;

    .line 90
    .line 91
    if-eqz v4, :cond_e

    .line 92
    .line 93
    iput-object v4, v3, Lyvc;->d:Ljava/util/concurrent/Executor;

    .line 94
    .line 95
    iget-object v4, v1, Lyut;->c:Ljava/util/concurrent/Executor;

    .line 96
    .line 97
    if-eqz v4, :cond_d

    .line 98
    .line 99
    iget-object v0, v0, Lyvt;->c:Lyvv;

    .line 100
    .line 101
    iput-object v4, v3, Lyvc;->e:Ljava/util/concurrent/Executor;

    .line 102
    .line 103
    iget-object v4, v1, Lyut;->f:Lwsj;

    .line 104
    .line 105
    invoke-virtual {v3, v4}, Lyvc;->d(Lwsj;)V

    .line 106
    .line 107
    .line 108
    iget-wide v6, v1, Lyut;->i:J

    .line 109
    .line 110
    invoke-virtual {v3, v6, v7}, Lyvc;->a(J)V

    .line 111
    .line 112
    .line 113
    iget-wide v6, v1, Lyut;->j:J

    .line 114
    .line 115
    invoke-virtual {v3, v6, v7}, Lyvc;->b(J)V

    .line 116
    .line 117
    .line 118
    iget-object v0, v0, Lyvv;->a:Lywi;

    .line 119
    .line 120
    invoke-virtual {v3, v0}, Lyvc;->e(Lywi;)V

    .line 121
    .line 122
    .line 123
    iget-object v0, v5, Lyvu;->e:Ljava/lang/Integer;

    .line 124
    .line 125
    if-eqz v0, :cond_0

    .line 126
    .line 127
    invoke-virtual {v0}, Ljava/lang/Integer;->intValue()I

    .line 128
    .line 129
    .line 130
    move-result v0

    .line 131
    invoke-virtual {v3, v0}, Lyvc;->c(I)V

    .line 132
    .line 133
    .line 134
    goto :goto_0

    .line 135
    :cond_0
    iget v0, v1, Lyut;->h:I

    .line 136
    .line 137
    invoke-virtual {v3, v0}, Lyvc;->c(I)V

    .line 138
    .line 139
    .line 140
    :goto_0
    iget-object v0, v1, Lyut;->b:Lyve;

    .line 141
    .line 142
    new-instance v1, Lyvs;

    .line 143
    .line 144
    iget-byte v4, v3, Lyvc;->n:B

    .line 145
    .line 146
    const/16 v5, 0xf

    .line 147
    .line 148
    if-ne v4, v5, :cond_1

    .line 149
    .line 150
    iget-object v5, v3, Lyvc;->a:Landroid/content/Context;

    .line 151
    .line 152
    if-eqz v5, :cond_1

    .line 153
    .line 154
    iget-object v6, v3, Lyvc;->b:Ljava/net/URI;

    .line 155
    .line 156
    if-eqz v6, :cond_1

    .line 157
    .line 158
    iget-object v7, v3, Lyvc;->c:Ljava/util/concurrent/Executor;

    .line 159
    .line 160
    if-eqz v7, :cond_1

    .line 161
    .line 162
    iget-object v8, v3, Lyvc;->d:Ljava/util/concurrent/Executor;

    .line 163
    .line 164
    if-eqz v8, :cond_1

    .line 165
    .line 166
    iget-object v9, v3, Lyvc;->e:Ljava/util/concurrent/Executor;

    .line 167
    .line 168
    if-eqz v9, :cond_1

    .line 169
    .line 170
    iget-object v10, v3, Lyvc;->f:Lwsj;

    .line 171
    .line 172
    if-eqz v10, :cond_1

    .line 173
    .line 174
    iget-object v4, v3, Lyvc;->m:Lywi;

    .line 175
    .line 176
    if-eqz v4, :cond_1

    .line 177
    .line 178
    move-object/from16 v20, v4

    .line 179
    .line 180
    new-instance v4, Lyvd;

    .line 181
    .line 182
    iget-object v11, v3, Lyvc;->g:Ljava/lang/Integer;

    .line 183
    .line 184
    iget-object v12, v3, Lyvc;->h:Ljava/lang/Integer;

    .line 185
    .line 186
    iget-wide v13, v3, Lyvc;->i:J

    .line 187
    .line 188
    iget v15, v3, Lyvc;->j:I

    .line 189
    .line 190
    move-object/from16 p0, v4

    .line 191
    .line 192
    move-object/from16 v16, v5

    .line 193
    .line 194
    iget-wide v4, v3, Lyvc;->k:J

    .line 195
    .line 196
    iget-wide v2, v3, Lyvc;->l:J

    .line 197
    .line 198
    move-wide/from16 v18, v4

    .line 199
    .line 200
    move-object/from16 v5, v16

    .line 201
    .line 202
    move-wide/from16 v16, v18

    .line 203
    .line 204
    move-object/from16 v4, p0

    .line 205
    .line 206
    move-wide/from16 v18, v2

    .line 207
    .line 208
    invoke-direct/range {v4 .. v20}, Lyvd;-><init>(Landroid/content/Context;Ljava/net/URI;Ljava/util/concurrent/Executor;Ljava/util/concurrent/Executor;Ljava/util/concurrent/Executor;Lwsj;Ljava/lang/Integer;Ljava/lang/Integer;JIJJLywi;)V

    .line 209
    .line 210
    .line 211
    invoke-direct {v1, v0, v4}, Lyvs;-><init>(Lyve;Lyvd;)V

    .line 212
    .line 213
    .line 214
    return-object v1

    .line 215
    :cond_1
    new-instance v0, Ljava/lang/StringBuilder;

    .line 216
    .line 217
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 218
    .line 219
    .line 220
    iget-object v1, v3, Lyvc;->a:Landroid/content/Context;

    .line 221
    .line 222
    if-nez v1, :cond_2

    .line 223
    .line 224
    const-string v1, " applicationContext"

    .line 225
    .line 226
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 227
    .line 228
    .line 229
    :cond_2
    iget-object v1, v3, Lyvc;->b:Ljava/net/URI;

    .line 230
    .line 231
    if-nez v1, :cond_3

    .line 232
    .line 233
    const-string v1, " uri"

    .line 234
    .line 235
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 236
    .line 237
    .line 238
    :cond_3
    iget-object v1, v3, Lyvc;->c:Ljava/util/concurrent/Executor;

    .line 239
    .line 240
    if-nez v1, :cond_4

    .line 241
    .line 242
    const-string v1, " backgroundExecutor"

    .line 243
    .line 244
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 245
    .line 246
    .line 247
    :cond_4
    iget-object v1, v3, Lyvc;->d:Ljava/util/concurrent/Executor;

    .line 248
    .line 249
    if-nez v1, :cond_5

    .line 250
    .line 251
    const-string v1, " blockingExecutor"

    .line 252
    .line 253
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 254
    .line 255
    .line 256
    :cond_5
    iget-object v1, v3, Lyvc;->e:Ljava/util/concurrent/Executor;

    .line 257
    .line 258
    if-nez v1, :cond_6

    .line 259
    .line 260
    const-string v1, " lightweightExecutor"

    .line 261
    .line 262
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 263
    .line 264
    .line 265
    :cond_6
    iget-object v1, v3, Lyvc;->f:Lwsj;

    .line 266
    .line 267
    if-nez v1, :cond_7

    .line 268
    .line 269
    const-string v1, " recordNetworkMetricsToPrimes"

    .line 270
    .line 271
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 272
    .line 273
    .line 274
    :cond_7
    iget-byte v1, v3, Lyvc;->n:B

    .line 275
    .line 276
    and-int/2addr v1, v2

    .line 277
    if-nez v1, :cond_8

    .line 278
    .line 279
    const-string v1, " grpcIdleTimeoutMillis"

    .line 280
    .line 281
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 282
    .line 283
    .line 284
    :cond_8
    iget-byte v1, v3, Lyvc;->n:B

    .line 285
    .line 286
    and-int/lit8 v1, v1, 0x2

    .line 287
    .line 288
    if-nez v1, :cond_9

    .line 289
    .line 290
    const-string v1, " maxMessageSize"

    .line 291
    .line 292
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 293
    .line 294
    .line 295
    :cond_9
    iget-byte v1, v3, Lyvc;->n:B

    .line 296
    .line 297
    and-int/lit8 v1, v1, 0x4

    .line 298
    .line 299
    if-nez v1, :cond_a

    .line 300
    .line 301
    const-string v1, " grpcKeepAliveTimeMillis"

    .line 302
    .line 303
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 304
    .line 305
    .line 306
    :cond_a
    iget-byte v1, v3, Lyvc;->n:B

    .line 307
    .line 308
    and-int/lit8 v1, v1, 0x8

    .line 309
    .line 310
    if-nez v1, :cond_b

    .line 311
    .line 312
    const-string v1, " grpcKeepAliveTimeoutMillis"

    .line 313
    .line 314
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 315
    .line 316
    .line 317
    :cond_b
    iget-object v1, v3, Lyvc;->m:Lywi;

    .line 318
    .line 319
    if-nez v1, :cond_c

    .line 320
    .line 321
    const-string v1, " streamzWrapper"

    .line 322
    .line 323
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 324
    .line 325
    .line 326
    :cond_c
    new-instance v1, Ljava/lang/IllegalStateException;

    .line 327
    .line 328
    invoke-virtual {v0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 329
    .line 330
    .line 331
    move-result-object v0

    .line 332
    const-string v2, "Missing required properties:"

    .line 333
    .line 334
    invoke-virtual {v2, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 335
    .line 336
    .line 337
    move-result-object v0

    .line 338
    invoke-direct {v1, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 339
    .line 340
    .line 341
    throw v1

    .line 342
    :cond_d
    new-instance v0, Ljava/lang/NullPointerException;

    .line 343
    .line 344
    const-string v1, "Null lightweightExecutor"

    .line 345
    .line 346
    invoke-direct {v0, v1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 347
    .line 348
    .line 349
    throw v0

    .line 350
    :cond_e
    new-instance v0, Ljava/lang/NullPointerException;

    .line 351
    .line 352
    const-string v1, "Null blockingExecutor"

    .line 353
    .line 354
    invoke-direct {v0, v1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 355
    .line 356
    .line 357
    throw v0

    .line 358
    :cond_f
    new-instance v0, Ljava/lang/NullPointerException;

    .line 359
    .line 360
    const-string v1, "Null backgroundExecutor"

    .line 361
    .line 362
    invoke-direct {v0, v1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 363
    .line 364
    .line 365
    throw v0

    .line 366
    :cond_10
    new-instance v0, Ljava/lang/NullPointerException;

    .line 367
    .line 368
    const-string v1, "Null applicationContext"

    .line 369
    .line 370
    invoke-direct {v0, v1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 371
    .line 372
    .line 373
    throw v0
.end method
