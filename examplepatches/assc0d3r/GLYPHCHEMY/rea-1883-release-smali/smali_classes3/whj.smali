.class public final Lwhj;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field private final synthetic $cid:I

.field final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;

.field final synthetic c:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lachx;Lacdg;Lacca;I)V
    .locals 0

    .line 1
    iput p4, p0, Lwhj;->$cid:I

    .line 2
    .line 3
    iput-object p2, p0, Lwhj;->b:Ljava/lang/Object;

    .line 4
    .line 5
    iput-object p3, p0, Lwhj;->c:Ljava/lang/Object;

    .line 6
    .line 7
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    iput-object p1, p0, Lwhj;->a:Ljava/lang/Object;

    .line 11
    .line 12
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 13
    .line 14
    .line 15
    return-void
.end method

.method public constructor <init>(Lacnh;Lacnd;Lacni;I)V
    .locals 0

    .line 22
    iput p4, p0, Lwhj;->$cid:I

    iput-object p2, p0, Lwhj;->c:Ljava/lang/Object;

    iput-object p3, p0, Lwhj;->a:Ljava/lang/Object;

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lwhj;->b:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Ladng;Ljava/util/List;Lwhs;I)V
    .locals 0

    .line 21
    iput p4, p0, Lwhj;->$cid:I

    iput-object p2, p0, Lwhj;->a:Ljava/lang/Object;

    iput-object p3, p0, Lwhj;->b:Ljava/lang/Object;

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lwhj;->c:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public synthetic constructor <init>(Laeep;Lorg/chromium/net/UrlResponseInfo;Lorg/chromium/net/CronetException;I)V
    .locals 0

    .line 20
    iput p4, p0, Lwhj;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lwhj;->a:Ljava/lang/Object;

    iput-object p2, p0, Lwhj;->b:Ljava/lang/Object;

    iput-object p3, p0, Lwhj;->c:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 16
    iput p4, p0, Lwhj;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lwhj;->c:Ljava/lang/Object;

    iput-object p2, p0, Lwhj;->b:Ljava/lang/Object;

    iput-object p3, p0, Lwhj;->a:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[B)V
    .locals 0

    .line 17
    iput p4, p0, Lwhj;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lwhj;->c:Ljava/lang/Object;

    iput-object p2, p0, Lwhj;->a:Ljava/lang/Object;

    iput-object p3, p0, Lwhj;->b:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[C)V
    .locals 0

    .line 18
    iput p4, p0, Lwhj;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lwhj;->b:Ljava/lang/Object;

    iput-object p2, p0, Lwhj;->c:Ljava/lang/Object;

    iput-object p3, p0, Lwhj;->a:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[S)V
    .locals 0

    .line 19
    iput p4, p0, Lwhj;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lwhj;->a:Ljava/lang/Object;

    iput-object p2, p0, Lwhj;->c:Ljava/lang/Object;

    iput-object p3, p0, Lwhj;->b:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final run()V
    .locals 17

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    iget v0, v1, Lwhj;->$cid:I

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    const/4 v3, 0x3

    .line 7
    const/4 v4, 0x1

    .line 8
    const/4 v5, 0x0

    .line 9
    packed-switch v0, :pswitch_data_0

    .line 10
    .line 11
    .line 12
    iget-object v0, v1, Lwhj;->c:Ljava/lang/Object;

    .line 13
    .line 14
    iget-object v2, v1, Lwhj;->b:Ljava/lang/Object;

    .line 15
    .line 16
    iget-object v1, v1, Lwhj;->a:Ljava/lang/Object;

    .line 17
    .line 18
    goto/16 :goto_8

    .line 19
    .line 20
    :pswitch_0
    iget-object v0, v1, Lwhj;->a:Ljava/lang/Object;

    .line 21
    .line 22
    move-object v2, v0

    .line 23
    check-cast v2, Laeer;

    .line 24
    .line 25
    iget-object v4, v2, Laeer;->m:Ljava/lang/String;

    .line 26
    .line 27
    invoke-static {v4}, Ljava/net/URI;->create(Ljava/lang/String;)Ljava/net/URI;

    .line 28
    .line 29
    .line 30
    move-result-object v4

    .line 31
    iget-object v6, v1, Lwhj;->c:Ljava/lang/Object;

    .line 32
    .line 33
    check-cast v6, Ljava/lang/String;

    .line 34
    .line 35
    invoke-virtual {v4, v6}, Ljava/net/URI;->resolve(Ljava/lang/String;)Ljava/net/URI;

    .line 36
    .line 37
    .line 38
    move-result-object v4

    .line 39
    invoke-virtual {v4}, Ljava/net/URI;->toString()Ljava/lang/String;

    .line 40
    .line 41
    .line 42
    move-result-object v4

    .line 43
    iput-object v4, v2, Laeer;->p:Ljava/lang/String;

    .line 44
    .line 45
    iget-object v4, v2, Laeer;->p:Ljava/lang/String;

    .line 46
    .line 47
    iget-object v6, v2, Laeer;->f:Ljava/util/List;

    .line 48
    .line 49
    invoke-interface {v6, v4}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 50
    .line 51
    .line 52
    iget-object v1, v1, Lwhj;->b:Ljava/lang/Object;

    .line 53
    .line 54
    new-instance v4, Ladfo;

    .line 55
    .line 56
    const/4 v6, 0x7

    .line 57
    invoke-direct {v4, v0, v1, v6, v5}, Ladfo;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 58
    .line 59
    .line 60
    const/4 v0, 0x2

    .line 61
    invoke-virtual {v2, v0, v3, v4}, Laeer;->j(IILjava/lang/Runnable;)V

    .line 62
    .line 63
    .line 64
    return-void

    .line 65
    :pswitch_1
    new-instance v0, Ljava/lang/StringBuilder;

    .line 66
    .line 67
    const-string v3, "Cronet JavaUploadDataSinkBase#executeOnUploadExecutor "

    .line 68
    .line 69
    invoke-direct {v0, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 70
    .line 71
    .line 72
    iget-object v3, v1, Lwhj;->c:Ljava/lang/Object;

    .line 73
    .line 74
    check-cast v3, Ljava/lang/String;

    .line 75
    .line 76
    invoke-virtual {v0, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 77
    .line 78
    .line 79
    const-string v3, " running callback"

    .line 80
    .line 81
    invoke-virtual {v0, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 82
    .line 83
    .line 84
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 85
    .line 86
    .line 87
    move-result-object v0

    .line 88
    new-instance v3, Laecf;

    .line 89
    .line 90
    invoke-direct {v3, v0, v2}, Laecf;-><init>(Ljava/lang/String;I)V

    .line 91
    .line 92
    .line 93
    iget-object v0, v1, Lwhj;->a:Ljava/lang/Object;

    .line 94
    .line 95
    iget-object v1, v1, Lwhj;->b:Ljava/lang/Object;

    .line 96
    .line 97
    :try_start_0
    check-cast v1, Laeej;

    .line 98
    .line 99
    iget-object v1, v1, Laeej;->k:Laeer;

    .line 100
    .line 101
    new-instance v2, Ladfo;

    .line 102
    .line 103
    const/4 v3, 0x6

    .line 104
    invoke-direct {v2, v1, v0, v3}, Ladfo;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 105
    .line 106
    .line 107
    invoke-interface {v2}, Ljava/lang/Runnable;->run()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 108
    .line 109
    .line 110
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 111
    .line 112
    .line 113
    return-void

    .line 114
    :catchall_0
    move-exception v0

    .line 115
    move-object v1, v0

    .line 116
    :try_start_1
    invoke-static {}, Landroid/os/Trace;->endSection()V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 117
    .line 118
    .line 119
    goto :goto_0

    .line 120
    :catchall_1
    move-exception v0

    .line 121
    invoke-virtual {v1, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 122
    .line 123
    .line 124
    :goto_0
    throw v1

    .line 125
    :pswitch_2
    iget-object v0, v1, Lwhj;->c:Ljava/lang/Object;

    .line 126
    .line 127
    move-object v2, v0

    .line 128
    check-cast v2, Lacnd;

    .line 129
    .line 130
    iget-object v2, v2, Lacnd;->a:Ljava/lang/Object;

    .line 131
    .line 132
    monitor-enter v2

    .line 133
    :try_start_2
    move-object v3, v0

    .line 134
    check-cast v3, Lacnd;

    .line 135
    .line 136
    iget-boolean v3, v3, Lacnd;->b:Z

    .line 137
    .line 138
    if-eqz v3, :cond_0

    .line 139
    .line 140
    monitor-exit v2

    .line 141
    return-void

    .line 142
    :cond_0
    check-cast v0, Lacnd;

    .line 143
    .line 144
    invoke-virtual {v0}, Lacnd;->a()Ljava/util/concurrent/Future;

    .line 145
    .line 146
    .line 147
    monitor-exit v2
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_2

    .line 148
    iget-object v0, v1, Lwhj;->b:Ljava/lang/Object;

    .line 149
    .line 150
    iget-object v2, v1, Lwhj;->a:Ljava/lang/Object;

    .line 151
    .line 152
    new-instance v3, Lachu;

    .line 153
    .line 154
    check-cast v2, Lacni;

    .line 155
    .line 156
    const/16 v4, 0x12

    .line 157
    .line 158
    invoke-direct {v3, v1, v2, v4}, Lachu;-><init>(Lwhj;Lacni;I)V

    .line 159
    .line 160
    .line 161
    check-cast v0, Lacnh;

    .line 162
    .line 163
    iget-object v0, v0, Lacnh;->b:Lacnk;

    .line 164
    .line 165
    iget-object v0, v0, Lacnk;->g:Ljava/util/concurrent/Executor;

    .line 166
    .line 167
    invoke-interface {v0, v3}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 168
    .line 169
    .line 170
    return-void

    .line 171
    :goto_1
    :try_start_3
    monitor-exit v2
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_2

    .line 172
    throw v0

    .line 173
    :catchall_2
    move-exception v0

    .line 174
    goto :goto_1

    .line 175
    :pswitch_3
    iget-object v0, v1, Lwhj;->a:Ljava/lang/Object;

    .line 176
    .line 177
    move-object v2, v0

    .line 178
    check-cast v2, Lachx;

    .line 179
    .line 180
    iget-object v3, v2, Lachx;->b:Lacdg;

    .line 181
    .line 182
    iget-object v4, v1, Lwhj;->c:Ljava/lang/Object;

    .line 183
    .line 184
    iget-object v1, v1, Lwhj;->b:Ljava/lang/Object;

    .line 185
    .line 186
    if-eqz v3, :cond_1

    .line 187
    .line 188
    iget-object v1, v2, Lachx;->b:Lacdg;

    .line 189
    .line 190
    new-instance v4, Lacca;

    .line 191
    .line 192
    invoke-direct {v4}, Ljava/lang/Object;-><init>()V

    .line 193
    .line 194
    .line 195
    :cond_1
    :try_start_4
    check-cast v0, Lachx;

    .line 196
    .line 197
    iget-object v0, v0, Lachx;->d:Lzwz;

    .line 198
    .line 199
    check-cast v1, Lacdg;

    .line 200
    .line 201
    check-cast v4, Lacca;

    .line 202
    .line 203
    invoke-virtual {v0, v1, v4}, Lzwz;->a(Lacdg;Lacca;)V
    :try_end_4
    .catch Ljava/lang/RuntimeException; {:try_start_4 .. :try_end_4} :catch_0

    .line 204
    .line 205
    .line 206
    return-void

    .line 207
    :catch_0
    move-exception v0

    .line 208
    move-object v5, v0

    .line 209
    sget-object v0, Lachy;->a:Ljava/util/logging/Logger;

    .line 210
    .line 211
    sget-object v1, Ljava/util/logging/Level;->WARNING:Ljava/util/logging/Level;

    .line 212
    .line 213
    const-string v2, "io.grpc.internal.DelayedClientCall$DelayedListener$3"

    .line 214
    .line 215
    const-string v3, "run"

    .line 216
    .line 217
    const-string v4, "Exception thrown by onClose() in ClientCall"

    .line 218
    .line 219
    invoke-virtual/range {v0 .. v5}, Ljava/util/logging/Logger;->logp(Ljava/util/logging/Level;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 220
    .line 221
    .line 222
    return-void

    .line 223
    :pswitch_4
    iget-object v0, v1, Lwhj;->a:Ljava/lang/Object;

    .line 224
    .line 225
    check-cast v0, Lachy;

    .line 226
    .line 227
    iget-object v0, v0, Lachy;->g:Lzwz;

    .line 228
    .line 229
    iget-object v2, v1, Lwhj;->b:Ljava/lang/Object;

    .line 230
    .line 231
    iget-object v1, v1, Lwhj;->c:Ljava/lang/Object;

    .line 232
    .line 233
    check-cast v1, Lzwz;

    .line 234
    .line 235
    check-cast v2, Lacca;

    .line 236
    .line 237
    invoke-virtual {v0, v1, v2}, Lzwz;->b(Lzwz;Lacca;)V

    .line 238
    .line 239
    .line 240
    return-void

    .line 241
    :pswitch_5
    iget-object v0, v1, Lwhj;->b:Ljava/lang/Object;

    .line 242
    .line 243
    check-cast v0, Laate;

    .line 244
    .line 245
    iget-object v3, v0, Laate;->i:Ljava/util/Map;

    .line 246
    .line 247
    iget-object v4, v1, Lwhj;->c:Ljava/lang/Object;

    .line 248
    .line 249
    invoke-interface {v3, v4}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 250
    .line 251
    .line 252
    move-result-object v6

    .line 253
    check-cast v6, Lxbh;

    .line 254
    .line 255
    if-eqz v6, :cond_b

    .line 256
    .line 257
    invoke-interface {v6}, Lxbh;->i()Ljava/util/Set;

    .line 258
    .line 259
    .line 260
    move-result-object v7

    .line 261
    invoke-interface {v7}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 262
    .line 263
    .line 264
    move-result-object v7

    .line 265
    :goto_2
    invoke-interface {v7}, Ljava/util/Iterator;->hasNext()Z

    .line 266
    .line 267
    .line 268
    move-result v8

    .line 269
    if-eqz v8, :cond_4

    .line 270
    .line 271
    invoke-interface {v7}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 272
    .line 273
    .line 274
    move-result-object v8

    .line 275
    new-instance v9, Ljava/util/ArrayList;

    .line 276
    .line 277
    invoke-interface {v6, v8}, Lxbh;->d(Ljava/lang/Object;)Ljava/util/List;

    .line 278
    .line 279
    .line 280
    move-result-object v10

    .line 281
    invoke-direct {v9, v10}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 282
    .line 283
    .line 284
    invoke-static {v9}, Ljava/util/Collections;->sort(Ljava/util/List;)V

    .line 285
    .line 286
    .line 287
    new-instance v10, Laalg;

    .line 288
    .line 289
    invoke-direct {v10}, Ljava/lang/Object;-><init>()V

    .line 290
    .line 291
    .line 292
    invoke-interface {v9}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 293
    .line 294
    .line 295
    move-result-object v11

    .line 296
    const-wide/16 v12, 0x0

    .line 297
    .line 298
    :goto_3
    invoke-interface {v11}, Ljava/util/Iterator;->hasNext()Z

    .line 299
    .line 300
    .line 301
    move-result v14

    .line 302
    if-eqz v14, :cond_2

    .line 303
    .line 304
    invoke-interface {v11}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 305
    .line 306
    .line 307
    move-result-object v14

    .line 308
    check-cast v14, Ljava/lang/Long;

    .line 309
    .line 310
    invoke-virtual {v14}, Ljava/lang/Long;->longValue()J

    .line 311
    .line 312
    .line 313
    move-result-wide v14

    .line 314
    add-long/2addr v12, v14

    .line 315
    goto :goto_3

    .line 316
    :cond_2
    iget-object v11, v1, Lwhj;->a:Ljava/lang/Object;

    .line 317
    .line 318
    invoke-interface {v9}, Ljava/util/List;->size()I

    .line 319
    .line 320
    .line 321
    move-result v14

    .line 322
    int-to-long v14, v14

    .line 323
    div-long/2addr v12, v14

    .line 324
    invoke-static {v12, v13}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 325
    .line 326
    .line 327
    move-result-object v14

    .line 328
    invoke-virtual {v14}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 329
    .line 330
    .line 331
    const-wide v14, 0x7fffffffffffffffL

    .line 332
    .line 333
    .line 334
    .line 335
    .line 336
    and-long/2addr v12, v14

    .line 337
    invoke-static {v12, v13}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 338
    .line 339
    .line 340
    move-result-object v12

    .line 341
    iput-object v12, v10, Laalg;->c:Ljava/lang/Object;

    .line 342
    .line 343
    const-wide/high16 v12, 0x4059000000000000L    # 100.0

    .line 344
    .line 345
    invoke-static {v9, v12, v13}, Laate;->a(Ljava/util/List;D)J

    .line 346
    .line 347
    .line 348
    move-result-wide v12

    .line 349
    invoke-static {v12, v13}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 350
    .line 351
    .line 352
    move-result-object v16

    .line 353
    invoke-virtual/range {v16 .. v16}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 354
    .line 355
    .line 356
    and-long/2addr v12, v14

    .line 357
    invoke-static {v12, v13}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 358
    .line 359
    .line 360
    move-result-object v12

    .line 361
    iput-object v12, v10, Laalg;->a:Ljava/lang/Object;

    .line 362
    .line 363
    const-wide v12, 0x4052c00000000000L    # 75.0

    .line 364
    .line 365
    .line 366
    .line 367
    .line 368
    invoke-static {v9, v12, v13}, Laate;->a(Ljava/util/List;D)J

    .line 369
    .line 370
    .line 371
    move-result-wide v12

    .line 372
    invoke-static {v12, v13}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 373
    .line 374
    .line 375
    move-result-object v16

    .line 376
    invoke-virtual/range {v16 .. v16}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 377
    .line 378
    .line 379
    and-long/2addr v12, v14

    .line 380
    invoke-static {v12, v13}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 381
    .line 382
    .line 383
    move-result-object v12

    .line 384
    iput-object v12, v10, Laalg;->f:Ljava/lang/Object;

    .line 385
    .line 386
    const-wide/high16 v12, 0x4049000000000000L    # 50.0

    .line 387
    .line 388
    invoke-static {v9, v12, v13}, Laate;->a(Ljava/util/List;D)J

    .line 389
    .line 390
    .line 391
    move-result-wide v12

    .line 392
    invoke-static {v12, v13}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 393
    .line 394
    .line 395
    move-result-object v16

    .line 396
    invoke-virtual/range {v16 .. v16}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 397
    .line 398
    .line 399
    and-long/2addr v12, v14

    .line 400
    invoke-static {v12, v13}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 401
    .line 402
    .line 403
    move-result-object v12

    .line 404
    iput-object v12, v10, Laalg;->e:Ljava/lang/Object;

    .line 405
    .line 406
    const-wide/high16 v12, 0x4039000000000000L    # 25.0

    .line 407
    .line 408
    invoke-static {v9, v12, v13}, Laate;->a(Ljava/util/List;D)J

    .line 409
    .line 410
    .line 411
    move-result-wide v12

    .line 412
    invoke-static {v12, v13}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 413
    .line 414
    .line 415
    move-result-object v16

    .line 416
    invoke-virtual/range {v16 .. v16}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 417
    .line 418
    .line 419
    and-long/2addr v12, v14

    .line 420
    invoke-static {v12, v13}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 421
    .line 422
    .line 423
    move-result-object v12

    .line 424
    iput-object v12, v10, Laalg;->d:Ljava/lang/Object;

    .line 425
    .line 426
    const-wide/16 v12, 0x0

    .line 427
    .line 428
    invoke-static {v9, v12, v13}, Laate;->a(Ljava/util/List;D)J

    .line 429
    .line 430
    .line 431
    move-result-wide v12

    .line 432
    invoke-static {v12, v13}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 433
    .line 434
    .line 435
    move-result-object v16

    .line 436
    invoke-virtual/range {v16 .. v16}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 437
    .line 438
    .line 439
    and-long/2addr v12, v14

    .line 440
    invoke-static {v12, v13}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 441
    .line 442
    .line 443
    move-result-object v12

    .line 444
    iput-object v12, v10, Laalg;->b:Ljava/lang/Object;

    .line 445
    .line 446
    new-instance v12, Laalh;

    .line 447
    .line 448
    invoke-direct {v12, v10}, Laalh;-><init>(Laalg;)V

    .line 449
    .line 450
    .line 451
    invoke-interface {v9}, Ljava/util/List;->size()I

    .line 452
    .line 453
    .line 454
    move-result v9

    .line 455
    check-cast v8, Lzzw;

    .line 456
    .line 457
    new-instance v10, Laamg;

    .line 458
    .line 459
    invoke-direct {v10}, Ljava/lang/Object;-><init>()V

    .line 460
    .line 461
    .line 462
    check-cast v11, Lacjv;

    .line 463
    .line 464
    iget-object v11, v11, Lacjv;->a:Ljava/lang/Object;

    .line 465
    .line 466
    check-cast v11, Laaus;

    .line 467
    .line 468
    iget-object v11, v11, Laaus;->e:Laatw;

    .line 469
    .line 470
    invoke-interface {v11}, Laatw;->g()Z

    .line 471
    .line 472
    .line 473
    move-result v11

    .line 474
    if-eqz v11, :cond_3

    .line 475
    .line 476
    sget-object v11, Laamc;->c:Laamc;

    .line 477
    .line 478
    goto :goto_4

    .line 479
    :cond_3
    sget-object v11, Laamc;->b:Laamc;

    .line 480
    .line 481
    :goto_4
    iput-object v11, v10, Laamg;->c:Laamc;

    .line 482
    .line 483
    new-instance v11, Laavh;

    .line 484
    .line 485
    invoke-direct {v11, v5}, Laavh;-><init>([B)V

    .line 486
    .line 487
    .line 488
    invoke-static {v9}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 489
    .line 490
    .line 491
    move-result-object v13

    .line 492
    invoke-virtual {v13}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 493
    .line 494
    .line 495
    const v13, 0x7fffffff

    .line 496
    .line 497
    .line 498
    and-int/2addr v9, v13

    .line 499
    invoke-static {v9}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 500
    .line 501
    .line 502
    move-result-object v9

    .line 503
    iput-object v9, v11, Laavh;->a:Ljava/lang/Object;

    .line 504
    .line 505
    iput-object v8, v11, Laavh;->c:Ljava/lang/Object;

    .line 506
    .line 507
    iput-object v12, v11, Laavh;->b:Ljava/lang/Object;

    .line 508
    .line 509
    new-instance v8, Lzzx;

    .line 510
    .line 511
    invoke-direct {v8, v11, v5}, Lzzx;-><init>(Laavh;[B)V

    .line 512
    .line 513
    .line 514
    iput-object v8, v10, Laamg;->f:Lzzx;

    .line 515
    .line 516
    new-instance v8, Laatf;

    .line 517
    .line 518
    invoke-direct {v8, v10, v2}, Laatf;-><init>(Laamg;I)V

    .line 519
    .line 520
    .line 521
    move-object v9, v4

    .line 522
    check-cast v9, Laame;

    .line 523
    .line 524
    invoke-virtual {v0, v8, v9}, Laate;->d(Laatf;Laame;)V

    .line 525
    .line 526
    .line 527
    goto/16 :goto_2

    .line 528
    .line 529
    :cond_4
    invoke-interface {v3, v4}, Ljava/util/Map;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 530
    .line 531
    .line 532
    return-void

    .line 533
    :pswitch_6
    iget-object v0, v1, Lwhj;->b:Ljava/lang/Object;

    .line 534
    .line 535
    iget-object v2, v1, Lwhj;->a:Ljava/lang/Object;

    .line 536
    .line 537
    iget-object v1, v1, Lwhj;->c:Ljava/lang/Object;

    .line 538
    .line 539
    check-cast v1, Lywh;

    .line 540
    .line 541
    iget-object v1, v1, Lywh;->a:Lzwz;

    .line 542
    .line 543
    check-cast v2, Lacdg;

    .line 544
    .line 545
    check-cast v0, Lacca;

    .line 546
    .line 547
    invoke-virtual {v1, v2, v0}, Lzwz;->a(Lacdg;Lacca;)V

    .line 548
    .line 549
    .line 550
    return-void

    .line 551
    :pswitch_7
    iget-object v0, v1, Lwhj;->c:Ljava/lang/Object;

    .line 552
    .line 553
    move-object v2, v0

    .line 554
    check-cast v2, Lyvy;

    .line 555
    .line 556
    iget-boolean v3, v2, Lyvy;->a:Z

    .line 557
    .line 558
    iget-object v5, v1, Lwhj;->b:Ljava/lang/Object;

    .line 559
    .line 560
    iget-object v1, v1, Lwhj;->a:Ljava/lang/Object;

    .line 561
    .line 562
    if-nez v3, :cond_b

    .line 563
    .line 564
    :try_start_5
    check-cast v0, Lyvy;

    .line 565
    .line 566
    iget-object v0, v0, Lyvy;->c:Lzwz;

    .line 567
    .line 568
    check-cast v1, Lacdg;

    .line 569
    .line 570
    check-cast v5, Lacca;

    .line 571
    .line 572
    invoke-virtual {v0, v1, v5}, Lzwz;->a(Lacdg;Lacca;)V
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_3

    .line 573
    .line 574
    .line 575
    iput-boolean v4, v2, Lyvy;->a:Z

    .line 576
    .line 577
    iget-object v0, v2, Lyvy;->b:Lywc;

    .line 578
    .line 579
    iget-object v0, v0, Lywc;->g:Lywa;

    .line 580
    .line 581
    invoke-virtual {v0}, Lywa;->a()V

    .line 582
    .line 583
    .line 584
    return-void

    .line 585
    :catchall_3
    move-exception v0

    .line 586
    iput-boolean v4, v2, Lyvy;->a:Z

    .line 587
    .line 588
    iget-object v1, v2, Lyvy;->b:Lywc;

    .line 589
    .line 590
    iget-object v1, v1, Lywc;->g:Lywa;

    .line 591
    .line 592
    invoke-virtual {v1}, Lywa;->a()V

    .line 593
    .line 594
    .line 595
    throw v0

    .line 596
    :pswitch_8
    iget-object v0, v1, Lwhj;->c:Ljava/lang/Object;

    .line 597
    .line 598
    check-cast v0, Lywc;

    .line 599
    .line 600
    iget-object v2, v0, Lywc;->b:Ljava/util/Set;

    .line 601
    .line 602
    invoke-interface {v2}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 603
    .line 604
    .line 605
    move-result-object v2

    .line 606
    :goto_5
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 607
    .line 608
    .line 609
    move-result v3

    .line 610
    if-eqz v3, :cond_5

    .line 611
    .line 612
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 613
    .line 614
    .line 615
    move-result-object v3

    .line 616
    check-cast v3, Lycb;

    .line 617
    .line 618
    invoke-interface {v3, v4}, Lycb;->cancel(Z)Z

    .line 619
    .line 620
    .line 621
    goto :goto_5

    .line 622
    :cond_5
    iget-object v0, v0, Lywc;->i:Lzwz;

    .line 623
    .line 624
    if-eqz v0, :cond_b

    .line 625
    .line 626
    iget-object v2, v1, Lwhj;->a:Ljava/lang/Object;

    .line 627
    .line 628
    iget-object v1, v1, Lwhj;->b:Ljava/lang/Object;

    .line 629
    .line 630
    check-cast v1, Ljava/lang/String;

    .line 631
    .line 632
    check-cast v2, Ljava/lang/Throwable;

    .line 633
    .line 634
    invoke-virtual {v0, v1, v2}, Lzwz;->d(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 635
    .line 636
    .line 637
    return-void

    .line 638
    :pswitch_9
    iget-object v0, v1, Lwhj;->c:Ljava/lang/Object;

    .line 639
    .line 640
    check-cast v0, Lyvr;

    .line 641
    .line 642
    iget-object v0, v0, Lyvr;->c:Lzwz;

    .line 643
    .line 644
    iget-object v2, v1, Lwhj;->a:Ljava/lang/Object;

    .line 645
    .line 646
    iget-object v1, v1, Lwhj;->b:Ljava/lang/Object;

    .line 647
    .line 648
    check-cast v1, Ljava/lang/String;

    .line 649
    .line 650
    check-cast v2, Ljava/lang/Throwable;

    .line 651
    .line 652
    invoke-virtual {v0, v1, v2}, Lzwz;->d(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 653
    .line 654
    .line 655
    return-void

    .line 656
    :pswitch_a
    iget-object v0, v1, Lwhj;->b:Ljava/lang/Object;

    .line 657
    .line 658
    new-instance v2, Lysi;

    .line 659
    .line 660
    iget-object v3, v1, Lwhj;->a:Ljava/lang/Object;

    .line 661
    .line 662
    const/4 v4, 0x4

    .line 663
    invoke-direct {v2, v3, v0, v4, v5}, Lysi;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 664
    .line 665
    .line 666
    iget-object v0, v1, Lwhj;->c:Ljava/lang/Object;

    .line 667
    .line 668
    check-cast v0, Lysm;

    .line 669
    .line 670
    iget-object v0, v0, Lysm;->a:Ljava/util/concurrent/ExecutorService;

    .line 671
    .line 672
    invoke-interface {v0, v2}, Ljava/util/concurrent/ExecutorService;->execute(Ljava/lang/Runnable;)V

    .line 673
    .line 674
    .line 675
    return-void

    .line 676
    :pswitch_b
    iget-object v0, v1, Lwhj;->b:Ljava/lang/Object;

    .line 677
    .line 678
    new-instance v2, Lysi;

    .line 679
    .line 680
    iget-object v4, v1, Lwhj;->a:Ljava/lang/Object;

    .line 681
    .line 682
    invoke-direct {v2, v4, v0, v3, v5}, Lysi;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 683
    .line 684
    .line 685
    iget-object v0, v1, Lwhj;->c:Ljava/lang/Object;

    .line 686
    .line 687
    check-cast v0, Lysm;

    .line 688
    .line 689
    iget-object v0, v0, Lysm;->a:Ljava/util/concurrent/ExecutorService;

    .line 690
    .line 691
    invoke-interface {v0, v2}, Ljava/util/concurrent/ExecutorService;->execute(Ljava/lang/Runnable;)V

    .line 692
    .line 693
    .line 694
    return-void

    .line 695
    :pswitch_c
    iget-object v0, v1, Lwhj;->b:Ljava/lang/Object;

    .line 696
    .line 697
    new-instance v2, Lysi;

    .line 698
    .line 699
    iget-object v3, v1, Lwhj;->a:Ljava/lang/Object;

    .line 700
    .line 701
    const/4 v4, 0x5

    .line 702
    invoke-direct {v2, v3, v0, v4, v5}, Lysi;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 703
    .line 704
    .line 705
    iget-object v0, v1, Lwhj;->c:Ljava/lang/Object;

    .line 706
    .line 707
    check-cast v0, Lysm;

    .line 708
    .line 709
    iget-object v0, v0, Lysm;->a:Ljava/util/concurrent/ExecutorService;

    .line 710
    .line 711
    invoke-interface {v0, v2}, Ljava/util/concurrent/ExecutorService;->execute(Ljava/lang/Runnable;)V

    .line 712
    .line 713
    .line 714
    return-void

    .line 715
    :pswitch_d
    new-instance v9, Ljava/util/ArrayList;

    .line 716
    .line 717
    invoke-direct {v9}, Ljava/util/ArrayList;-><init>()V

    .line 718
    .line 719
    .line 720
    new-instance v10, Ljava/util/ArrayList;

    .line 721
    .line 722
    invoke-direct {v10}, Ljava/util/ArrayList;-><init>()V

    .line 723
    .line 724
    .line 725
    iget-object v0, v1, Lwhj;->b:Ljava/lang/Object;

    .line 726
    .line 727
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 728
    .line 729
    .line 730
    move-result-object v0

    .line 731
    :goto_6
    iget-object v2, v1, Lwhj;->c:Ljava/lang/Object;

    .line 732
    .line 733
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 734
    .line 735
    .line 736
    move-result v3

    .line 737
    if-eqz v3, :cond_6

    .line 738
    .line 739
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 740
    .line 741
    .line 742
    move-result-object v3

    .line 743
    check-cast v3, Ljava/io/File;

    .line 744
    .line 745
    invoke-static {v3}, Lwhw;->k(Ljava/io/File;)Ljava/lang/String;

    .line 746
    .line 747
    .line 748
    move-result-object v5

    .line 749
    invoke-static {v3}, Landroid/net/Uri;->fromFile(Ljava/io/File;)Landroid/net/Uri;

    .line 750
    .line 751
    .line 752
    move-result-object v6

    .line 753
    new-instance v7, Landroid/content/Intent;

    .line 754
    .line 755
    const-string v8, "android.intent.action.VIEW"

    .line 756
    .line 757
    invoke-direct {v7, v8}, Landroid/content/Intent;-><init>(Ljava/lang/String;)V

    .line 758
    .line 759
    .line 760
    check-cast v2, Lwiy;

    .line 761
    .line 762
    iget-object v2, v2, Lwiy;->b:Landroid/content/Context;

    .line 763
    .line 764
    invoke-virtual {v2}, Landroid/content/Context;->getContentResolver()Landroid/content/ContentResolver;

    .line 765
    .line 766
    .line 767
    move-result-object v2

    .line 768
    invoke-virtual {v2, v6}, Landroid/content/ContentResolver;->getType(Landroid/net/Uri;)Ljava/lang/String;

    .line 769
    .line 770
    .line 771
    move-result-object v2

    .line 772
    invoke-virtual {v7, v6, v2}, Landroid/content/Intent;->setDataAndType(Landroid/net/Uri;Ljava/lang/String;)Landroid/content/Intent;

    .line 773
    .line 774
    .line 775
    invoke-virtual {v7, v4}, Landroid/content/Intent;->addFlags(I)Landroid/content/Intent;

    .line 776
    .line 777
    .line 778
    invoke-static {v5}, Lwiy;->i(Ljava/lang/String;)Ljava/lang/String;

    .line 779
    .line 780
    .line 781
    move-result-object v2

    .line 782
    const-string v6, "module_name"

    .line 783
    .line 784
    invoke-virtual {v7, v6, v2}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;

    .line 785
    .line 786
    .line 787
    const-string v2, "split_id"

    .line 788
    .line 789
    invoke-virtual {v7, v2, v5}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;

    .line 790
    .line 791
    .line 792
    invoke-interface {v9, v7}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 793
    .line 794
    .line 795
    invoke-static {v3}, Lwhw;->k(Ljava/io/File;)Ljava/lang/String;

    .line 796
    .line 797
    .line 798
    move-result-object v2

    .line 799
    invoke-static {v2}, Lwiy;->i(Ljava/lang/String;)Ljava/lang/String;

    .line 800
    .line 801
    .line 802
    move-result-object v2

    .line 803
    invoke-interface {v10, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 804
    .line 805
    .line 806
    goto :goto_6

    .line 807
    :cond_6
    move-object v6, v2

    .line 808
    check-cast v6, Lwiy;

    .line 809
    .line 810
    invoke-virtual {v6}, Lwiy;->h()Lwim;

    .line 811
    .line 812
    .line 813
    move-result-object v0

    .line 814
    if-eqz v0, :cond_b

    .line 815
    .line 816
    iget-object v11, v1, Lwhj;->a:Ljava/lang/Object;

    .line 817
    .line 818
    iget-object v1, v6, Lwiy;->c:Ljava/util/concurrent/Executor;

    .line 819
    .line 820
    iget-wide v7, v0, Lwim;->e:J

    .line 821
    .line 822
    new-instance v5, Lfgj;

    .line 823
    .line 824
    const/4 v12, 0x2

    .line 825
    invoke-direct/range {v5 .. v12}, Lfgj;-><init>(Lwiy;JLjava/util/List;Ljava/util/List;Ljava/util/List;I)V

    .line 826
    .line 827
    .line 828
    invoke-interface {v1, v5}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 829
    .line 830
    .line 831
    return-void

    .line 832
    :pswitch_e
    iget-object v0, v1, Lwhj;->b:Ljava/lang/Object;

    .line 833
    .line 834
    iget-object v2, v1, Lwhj;->a:Ljava/lang/Object;

    .line 835
    .line 836
    iget-object v1, v1, Lwhj;->c:Ljava/lang/Object;

    .line 837
    .line 838
    check-cast v1, Lvrb;

    .line 839
    .line 840
    check-cast v2, Labek;

    .line 841
    .line 842
    check-cast v0, Ladnf;

    .line 843
    .line 844
    invoke-virtual {v1, v2, v0}, Lvrb;->j(Labek;Ladnf;)V

    .line 845
    .line 846
    .line 847
    return-void

    .line 848
    :pswitch_f
    :try_start_6
    iget-object v0, v1, Lwhj;->c:Ljava/lang/Object;

    .line 849
    .line 850
    move-object v2, v0

    .line 851
    check-cast v2, Ladng;

    .line 852
    .line 853
    iget-object v2, v2, Ladng;->b:Ljava/lang/Object;

    .line 854
    .line 855
    iget-object v3, v1, Lwhj;->a:Ljava/lang/Object;

    .line 856
    .line 857
    invoke-interface {v3}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 858
    .line 859
    .line 860
    move-result-object v3

    .line 861
    :goto_7
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 862
    .line 863
    .line 864
    move-result v5

    .line 865
    if-eqz v5, :cond_9

    .line 866
    .line 867
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 868
    .line 869
    .line 870
    move-result-object v5

    .line 871
    check-cast v5, Landroid/content/Intent;

    .line 872
    .line 873
    const-string v6, "split_id"

    .line 874
    .line 875
    invoke-virtual {v5, v6}, Landroid/content/Intent;->getStringExtra(Ljava/lang/String;)Ljava/lang/String;

    .line 876
    .line 877
    .line 878
    move-result-object v5

    .line 879
    move-object v6, v2

    .line 880
    check-cast v6, Lwhk;

    .line 881
    .line 882
    iget-object v6, v6, Lwhk;->a:Lwgz;

    .line 883
    .line 884
    invoke-virtual {v6, v5}, Lwgz;->f(Ljava/lang/String;)Ljava/io/File;

    .line 885
    .line 886
    .line 887
    move-result-object v5

    .line 888
    invoke-virtual {v5}, Ljava/io/File;->exists()Z

    .line 889
    .line 890
    .line 891
    move-result v5
    :try_end_6
    .catch Ljava/lang/Exception; {:try_start_6 .. :try_end_6} :catch_2

    .line 892
    if-nez v5, :cond_8

    .line 893
    .line 894
    iget-object v0, v1, Lwhj;->c:Ljava/lang/Object;

    .line 895
    .line 896
    iget-object v2, v1, Lwhj;->a:Ljava/lang/Object;

    .line 897
    .line 898
    iget-object v1, v1, Lwhj;->b:Ljava/lang/Object;

    .line 899
    .line 900
    check-cast v0, Ladng;

    .line 901
    .line 902
    invoke-virtual {v0, v2}, Ladng;->a(Ljava/util/List;)Ljava/lang/Integer;

    .line 903
    .line 904
    .line 905
    move-result-object v0

    .line 906
    if-eqz v0, :cond_b

    .line 907
    .line 908
    invoke-virtual {v0}, Ljava/lang/Integer;->intValue()I

    .line 909
    .line 910
    .line 911
    move-result v2

    .line 912
    if-nez v2, :cond_7

    .line 913
    .line 914
    invoke-interface {v1}, Lwhs;->c()V

    .line 915
    .line 916
    .line 917
    goto :goto_a

    .line 918
    :cond_7
    invoke-virtual {v0}, Ljava/lang/Integer;->intValue()I

    .line 919
    .line 920
    .line 921
    move-result v0

    .line 922
    invoke-interface {v1, v0}, Lwhs;->b(I)V

    .line 923
    .line 924
    .line 925
    goto :goto_a

    .line 926
    :cond_8
    goto :goto_7

    .line 927
    :cond_9
    iget-object v1, v1, Lwhj;->b:Ljava/lang/Object;

    .line 928
    .line 929
    const/16 v2, -0xc

    .line 930
    .line 931
    :try_start_7
    check-cast v0, Ladng;

    .line 932
    .line 933
    iget-object v0, v0, Ladng;->d:Ljava/lang/Object;

    .line 934
    .line 935
    check-cast v0, Landroid/content/Context;

    .line 936
    .line 937
    invoke-static {v0}, Lvzc;->f(Landroid/content/Context;)Landroid/content/Context;

    .line 938
    .line 939
    .line 940
    move-result-object v0

    .line 941
    invoke-static {v0, v4}, Lwhh;->b(Landroid/content/Context;Z)Z

    .line 942
    .line 943
    .line 944
    move-result v0
    :try_end_7
    .catch Ljava/lang/Exception; {:try_start_7 .. :try_end_7} :catch_1

    .line 945
    if-nez v0, :cond_a

    .line 946
    .line 947
    const-string v0, "SplitCompat"

    .line 948
    .line 949
    const-string v3, "Emulating splits failed."

    .line 950
    .line 951
    invoke-static {v0, v3}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 952
    .line 953
    .line 954
    invoke-interface {v1, v2}, Lwhs;->b(I)V

    .line 955
    .line 956
    .line 957
    goto :goto_a

    .line 958
    :cond_a
    const-string v0, "SplitCompat"

    .line 959
    .line 960
    const-string v2, "Splits installed."

    .line 961
    .line 962
    invoke-static {v0, v2}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 963
    .line 964
    .line 965
    invoke-interface {v1}, Lwhs;->a()V

    .line 966
    .line 967
    .line 968
    goto :goto_a

    .line 969
    :catch_1
    move-exception v0

    .line 970
    const-string v3, "SplitCompat"

    .line 971
    .line 972
    const-string v4, "Error emulating splits."

    .line 973
    .line 974
    invoke-static {v3, v4, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 975
    .line 976
    .line 977
    invoke-interface {v1, v2}, Lwhs;->b(I)V

    .line 978
    .line 979
    .line 980
    goto :goto_a

    .line 981
    :catch_2
    move-exception v0

    .line 982
    const-string v2, "SplitCompat"

    .line 983
    .line 984
    const-string v3, "Error checking verified files."

    .line 985
    .line 986
    invoke-static {v2, v3, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 987
    .line 988
    .line 989
    iget-object v0, v1, Lwhj;->b:Ljava/lang/Object;

    .line 990
    .line 991
    const/16 v1, -0xb

    .line 992
    .line 993
    invoke-interface {v0, v1}, Lwhs;->b(I)V

    .line 994
    .line 995
    .line 996
    goto :goto_a

    .line 997
    :goto_8
    :try_start_8
    move-object v3, v1

    .line 998
    check-cast v3, Laeep;

    .line 999
    .line 1000
    iget-object v3, v3, Laeep;->a:Laefd;

    .line 1001
    .line 1002
    move-object v4, v1

    .line 1003
    check-cast v4, Laeep;

    .line 1004
    .line 1005
    iget-object v4, v4, Laeep;->d:Laeer;

    .line 1006
    .line 1007
    check-cast v2, Lorg/chromium/net/UrlResponseInfo;

    .line 1008
    .line 1009
    check-cast v0, Lorg/chromium/net/CronetException;

    .line 1010
    .line 1011
    invoke-virtual {v3, v4, v2, v0}, Laefd;->onFailed(Lorg/chromium/net/UrlRequest;Lorg/chromium/net/UrlResponseInfo;Lorg/chromium/net/CronetException;)V
    :try_end_8
    .catch Ljava/lang/Exception; {:try_start_8 .. :try_end_8} :catch_3

    .line 1012
    .line 1013
    .line 1014
    goto :goto_9

    .line 1015
    :catch_3
    move-exception v0

    .line 1016
    move-object v2, v1

    .line 1017
    check-cast v2, Laeep;

    .line 1018
    .line 1019
    iget-object v2, v2, Laeep;->d:Laeer;

    .line 1020
    .line 1021
    const-string v3, "onFailed"

    .line 1022
    .line 1023
    invoke-virtual {v2, v3, v0}, Laeer;->i(Ljava/lang/String;Ljava/lang/Exception;)V

    .line 1024
    .line 1025
    .line 1026
    :goto_9
    check-cast v1, Laeep;

    .line 1027
    .line 1028
    invoke-virtual {v1}, Laeep;->c()V

    .line 1029
    .line 1030
    .line 1031
    iget-object v0, v1, Laeep;->d:Laeer;

    .line 1032
    .line 1033
    iget-object v0, v0, Laeer;->r:Laeee;

    .line 1034
    .line 1035
    invoke-virtual {v0}, Laeee;->a()V

    .line 1036
    .line 1037
    .line 1038
    :cond_b
    :goto_a
    return-void

    .line 1039
    :pswitch_data_0
    .packed-switch 0x0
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
