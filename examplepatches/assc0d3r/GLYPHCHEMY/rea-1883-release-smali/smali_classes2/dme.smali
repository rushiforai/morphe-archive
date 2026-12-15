.class final Ldme;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxw;


# instance fields
.field a:Ljava/lang/Object;

.field b:I

.field final synthetic c:Ldlr;

.field final synthetic d:Ldmf;

.field final synthetic e:Landroid/content/Context;

.field final synthetic f:Lacxx;

.field final synthetic g:Lacxs;

.field final synthetic h:Lacxs;

.field private synthetic i:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Ldlr;Ldmf;Landroid/content/Context;Lacxx;Lacxs;Lacxs;Lacvx;)V
    .locals 0

    .line 1
    iput-object p1, p0, Ldme;->c:Ldlr;

    .line 2
    .line 3
    iput-object p2, p0, Ldme;->d:Ldmf;

    .line 4
    .line 5
    iput-object p3, p0, Ldme;->e:Landroid/content/Context;

    .line 6
    .line 7
    iput-object p4, p0, Ldme;->f:Lacxx;

    .line 8
    .line 9
    iput-object p5, p0, Ldme;->g:Lacxs;

    .line 10
    .line 11
    iput-object p6, p0, Ldme;->h:Lacxs;

    .line 12
    .line 13
    const/4 p1, 0x2

    .line 14
    invoke-direct {p0, p1, p7}, Lacws;-><init>(ILacvx;)V

    .line 15
    .line 16
    .line 17
    return-void
.end method


# virtual methods
.method public final bridge synthetic a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 0

    .line 1
    check-cast p1, Ladci;

    .line 2
    .line 3
    check-cast p2, Lacvx;

    .line 4
    .line 5
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    sget-object p1, Lactx;->a:Lactx;

    .line 10
    .line 11
    check-cast p0, Ldme;

    .line 12
    .line 13
    invoke-virtual {p0, p1}, Ldme;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 16

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    const-string v0, "Client-lib client.publishHints("

    .line 4
    .line 5
    sget-object v2, Lacwf;->a:Lacwf;

    .line 6
    .line 7
    iget v3, v1, Ldme;->b:I

    .line 8
    .line 9
    const-string v4, ") [AceEmbeddedLifecycle]"

    .line 10
    .line 11
    const/4 v5, 0x2

    .line 12
    const/4 v6, 0x1

    .line 13
    const-string v7, "_client"

    .line 14
    .line 15
    const-string v8, "AceEmbeddedSessionImpl"

    .line 16
    .line 17
    const/4 v9, 0x0

    .line 18
    if-eqz v3, :cond_2

    .line 19
    .line 20
    if-eq v3, v6, :cond_1

    .line 21
    .line 22
    if-ne v3, v5, :cond_0

    .line 23
    .line 24
    iget-object v0, v1, Ldme;->i:Ljava/lang/Object;

    .line 25
    .line 26
    check-cast v0, Ladci;

    .line 27
    .line 28
    :try_start_0
    invoke-static/range {p1 .. p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 29
    .line 30
    .line 31
    move-object v6, v0

    .line 32
    move-object/from16 v0, p1

    .line 33
    .line 34
    goto/16 :goto_1

    .line 35
    .line 36
    :cond_0
    invoke-static/range {p1 .. p1}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 37
    .line 38
    .line 39
    goto/16 :goto_2

    .line 40
    .line 41
    :cond_1
    iget-object v3, v1, Ldme;->a:Ljava/lang/Object;

    .line 42
    .line 43
    iget-object v6, v1, Ldme;->i:Ljava/lang/Object;

    .line 44
    .line 45
    check-cast v6, Ladci;

    .line 46
    .line 47
    :try_start_1
    invoke-static/range {p1 .. p1}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 48
    .line 49
    .line 50
    goto/16 :goto_0

    .line 51
    .line 52
    :cond_2
    invoke-static/range {p1 .. p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 53
    .line 54
    .line 55
    iget-object v3, v1, Ldme;->i:Ljava/lang/Object;

    .line 56
    .line 57
    move-object v13, v3

    .line 58
    check-cast v13, Ladci;

    .line 59
    .line 60
    iget-object v3, v1, Ldme;->c:Ldlr;

    .line 61
    .line 62
    const-string v10, "Client-lib connect("

    .line 63
    .line 64
    invoke-static {v3, v10, v4}, La;->ce(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 65
    .line 66
    .line 67
    move-result-object v10

    .line 68
    invoke-static {v8, v10}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 69
    .line 70
    .line 71
    iget-object v11, v1, Ldme;->d:Ldmf;

    .line 72
    .line 73
    iget-object v10, v1, Ldme;->e:Landroid/content/Context;

    .line 74
    .line 75
    iput-object v10, v11, Ldmf;->d:Landroid/content/Context;

    .line 76
    .line 77
    invoke-virtual {v11}, Ldmf;->d()V

    .line 78
    .line 79
    .line 80
    iput-object v3, v11, Ldmf;->g:Ldlr;

    .line 81
    .line 82
    new-instance v12, Ladby;

    .line 83
    .line 84
    invoke-direct {v12}, Ladby;-><init>()V

    .line 85
    .line 86
    .line 87
    new-instance v14, Landroid/service/personalcontext/embedded/InsightSurfaceClient$Builder;

    .line 88
    .line 89
    invoke-direct {v14, v10}, Landroid/service/personalcontext/embedded/InsightSurfaceClient$Builder;-><init>(Landroid/content/Context;)V

    .line 90
    .line 91
    .line 92
    iget v15, v3, Ldlr;->b:I

    .line 93
    .line 94
    iget v5, v3, Ldlr;->c:I

    .line 95
    .line 96
    invoke-virtual {v14, v15, v5}, Landroid/service/personalcontext/embedded/InsightSurfaceClient$Builder;->setMeasureSpecs(II)Landroid/service/personalcontext/embedded/InsightSurfaceClient$Builder;

    .line 97
    .line 98
    .line 99
    move-result-object v5

    .line 100
    iget-object v14, v3, Ldlr;->d:Landroid/graphics/Color;

    .line 101
    .line 102
    invoke-virtual {v5, v14}, Landroid/service/personalcontext/embedded/InsightSurfaceClient$Builder;->setBackgroundColor(Landroid/graphics/Color;)Landroid/service/personalcontext/embedded/InsightSurfaceClient$Builder;

    .line 103
    .line 104
    .line 105
    move-result-object v5

    .line 106
    iget v14, v3, Ldlr;->e:I

    .line 107
    .line 108
    invoke-virtual {v5, v14}, Landroid/service/personalcontext/embedded/InsightSurfaceClient$Builder;->setNestedScrollAxes(I)Landroid/service/personalcontext/embedded/InsightSurfaceClient$Builder;

    .line 109
    .line 110
    .line 111
    move-result-object v5

    .line 112
    iget-boolean v14, v3, Ldlr;->f:Z

    .line 113
    .line 114
    invoke-virtual {v5, v14}, Landroid/service/personalcontext/embedded/InsightSurfaceClient$Builder;->setNestedScrollAxisLocked(Z)Landroid/service/personalcontext/embedded/InsightSurfaceClient$Builder;

    .line 115
    .line 116
    .line 117
    move-result-object v5

    .line 118
    iget-boolean v14, v3, Ldlr;->g:Z

    .line 119
    .line 120
    invoke-virtual {v5, v14}, Landroid/service/personalcontext/embedded/InsightSurfaceClient$Builder;->setShouldBlur(Z)Landroid/service/personalcontext/embedded/InsightSurfaceClient$Builder;

    .line 121
    .line 122
    .line 123
    move-result-object v5

    .line 124
    iget v14, v3, Ldlr;->h:I

    .line 125
    .line 126
    invoke-virtual {v5, v14}, Landroid/service/personalcontext/embedded/InsightSurfaceClient$Builder;->setThemeResourceId(I)Landroid/service/personalcontext/embedded/InsightSurfaceClient$Builder;

    .line 127
    .line 128
    .line 129
    move-result-object v5

    .line 130
    invoke-static {}, La;->ae()I

    .line 131
    .line 132
    .line 133
    move-result v14

    .line 134
    const v15, 0x387522

    .line 135
    .line 136
    .line 137
    if-lt v14, v15, :cond_3

    .line 138
    .line 139
    iget-object v3, v3, Ldlr;->i:Landroid/os/Bundle;

    .line 140
    .line 141
    invoke-virtual {v10}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 142
    .line 143
    .line 144
    move-result-object v14

    .line 145
    const-string v15, "getPackageName(...)"

    .line 146
    .line 147
    invoke-static {v14, v15}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 148
    .line 149
    .line 150
    invoke-static {v3, v14}, Lfhf;->X(Landroid/os/Bundle;Ljava/lang/String;)Landroid/os/Bundle;

    .line 151
    .line 152
    .line 153
    move-result-object v3

    .line 154
    invoke-virtual {v5, v3}, Landroid/service/personalcontext/embedded/InsightSurfaceClient$Builder;->setExtras(Landroid/os/Bundle;)Landroid/service/personalcontext/embedded/InsightSurfaceClient$Builder;

    .line 155
    .line 156
    .line 157
    move-result-object v5

    .line 158
    :cond_3
    iget-object v15, v1, Ldme;->g:Lacxs;

    .line 159
    .line 160
    new-instance v3, Ldmc;

    .line 161
    .line 162
    invoke-direct {v3, v15}, Ldmc;-><init>(Lacxs;)V

    .line 163
    .line 164
    .line 165
    invoke-virtual {v5, v3}, Landroid/service/personalcontext/embedded/InsightSurfaceClient$Builder;->addReceiver(Landroid/service/personalcontext/embedded/InsightSurfaceClient$InsightReceiver;)Landroid/service/personalcontext/embedded/InsightSurfaceClient$Builder;

    .line 166
    .line 167
    .line 168
    move-result-object v3

    .line 169
    invoke-virtual {v3}, Landroid/service/personalcontext/embedded/InsightSurfaceClient$Builder;->build()Landroid/service/personalcontext/embedded/InsightSurfaceClient;

    .line 170
    .line 171
    .line 172
    move-result-object v3

    .line 173
    const-string v5, "build(...)"

    .line 174
    .line 175
    invoke-static {v3, v5}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 176
    .line 177
    .line 178
    iput-object v3, v11, Ldmf;->e:Landroid/service/personalcontext/embedded/InsightSurfaceClient;

    .line 179
    .line 180
    new-instance v3, Ldmm;

    .line 181
    .line 182
    invoke-static {v10}, Lfe$$ExternalSyntheticApiModelOutline0;->m(Landroid/content/Context;)Ljava/util/concurrent/Executor;

    .line 183
    .line 184
    .line 185
    move-result-object v5

    .line 186
    const-string v10, "getMainExecutor(...)"

    .line 187
    .line 188
    invoke-static {v5, v10}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 189
    .line 190
    .line 191
    iget-object v10, v11, Ldmf;->c:Ljava/util/UUID;

    .line 192
    .line 193
    invoke-direct {v3, v5, v10}, Ldmm;-><init>(Ljava/util/concurrent/Executor;Ljava/util/UUID;)V

    .line 194
    .line 195
    .line 196
    :try_start_2
    const-string v5, "Client-lib client.register() [AceEmbeddedLifecycle]"

    .line 197
    .line 198
    invoke-static {v8, v5}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 199
    .line 200
    .line 201
    iget-object v5, v11, Ldmf;->e:Landroid/service/personalcontext/embedded/InsightSurfaceClient;

    .line 202
    .line 203
    if-nez v5, :cond_4

    .line 204
    .line 205
    invoke-static {v7}, Lacyo;->j(Ljava/lang/String;)V

    .line 206
    .line 207
    .line 208
    move-object v5, v9

    .line 209
    :cond_4
    new-instance v10, Ldmd;

    .line 210
    .line 211
    iget-object v14, v1, Ldme;->h:Lacxs;

    .line 212
    .line 213
    invoke-direct/range {v10 .. v15}, Ldmd;-><init>(Ldmf;Ladby;Ladci;Lacxs;Lacxs;)V

    .line 214
    .line 215
    .line 216
    invoke-virtual {v5, v3, v10}, Landroid/service/personalcontext/embedded/InsightSurfaceClient;->register(Ljava/util/concurrent/Executor;Landroid/service/personalcontext/embedded/InsightSurfaceClient$ClientCallback;)V

    .line 217
    .line 218
    .line 219
    sget v3, Ladba;->b:I

    .line 220
    .line 221
    sget-object v3, Ladbc;->c:Ladbc;

    .line 222
    .line 223
    const/16 v5, 0x14

    .line 224
    .line 225
    invoke-static {v5, v3}, Lacyo;->M(ILadbc;)J

    .line 226
    .line 227
    .line 228
    move-result-wide v10

    .line 229
    iput-object v13, v1, Ldme;->i:Ljava/lang/Object;

    .line 230
    .line 231
    iput-object v12, v1, Ldme;->a:Ljava/lang/Object;

    .line 232
    .line 233
    iput v6, v1, Ldme;->b:I

    .line 234
    .line 235
    invoke-static {v10, v11, v1}, Lacyo;->aU(JLacvx;)Ljava/lang/Object;

    .line 236
    .line 237
    .line 238
    move-result-object v3

    .line 239
    if-eq v3, v2, :cond_7

    .line 240
    .line 241
    move-object v3, v12

    .line 242
    move-object v6, v13

    .line 243
    :goto_0
    iget-object v5, v1, Ldme;->d:Ldmf;

    .line 244
    .line 245
    iget-object v10, v1, Ldme;->c:Ldlr;

    .line 246
    .line 247
    invoke-virtual {v5, v10}, Ldmf;->c(Ldlr;)Ljava/util/Set;

    .line 248
    .line 249
    .line 250
    move-result-object v10

    .line 251
    new-instance v11, Lcsk;

    .line 252
    .line 253
    const/16 v12, 0xd

    .line 254
    .line 255
    invoke-direct {v11, v12}, Lcsk;-><init>(I)V

    .line 256
    .line 257
    .line 258
    invoke-static {v10, v11}, Lfhf;->Y(Ljava/util/Collection;Lacxs;)Ljava/lang/String;

    .line 259
    .line 260
    .line 261
    move-result-object v11

    .line 262
    new-instance v12, Ljava/lang/StringBuilder;

    .line 263
    .line 264
    invoke-direct {v12, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 265
    .line 266
    .line 267
    invoke-virtual {v12, v11}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 268
    .line 269
    .line 270
    invoke-virtual {v12, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 271
    .line 272
    .line 273
    invoke-virtual {v12}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 274
    .line 275
    .line 276
    move-result-object v0

    .line 277
    invoke-static {v8, v0}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 278
    .line 279
    .line 280
    iget-object v0, v5, Ldmf;->e:Landroid/service/personalcontext/embedded/InsightSurfaceClient;

    .line 281
    .line 282
    if-nez v0, :cond_5

    .line 283
    .line 284
    invoke-static {v7}, Lacyo;->j(Ljava/lang/String;)V

    .line 285
    .line 286
    .line 287
    move-object v0, v9

    .line 288
    :cond_5
    invoke-virtual {v0, v10}, Landroid/service/personalcontext/embedded/InsightSurfaceClient;->publishHints(Ljava/util/Set;)V

    .line 289
    .line 290
    .line 291
    iget-wide v4, v5, Ldmf;->a:J

    .line 292
    .line 293
    new-instance v0, Laha;

    .line 294
    .line 295
    check-cast v3, Ladby;

    .line 296
    .line 297
    const/16 v10, 0xe

    .line 298
    .line 299
    invoke-direct {v0, v3, v9, v10}, Laha;-><init>(Ladby;Lacvx;I)V

    .line 300
    .line 301
    .line 302
    iput-object v6, v1, Ldme;->i:Ljava/lang/Object;

    .line 303
    .line 304
    iput-object v9, v1, Ldme;->a:Ljava/lang/Object;

    .line 305
    .line 306
    const/4 v3, 0x2

    .line 307
    iput v3, v1, Ldme;->b:I

    .line 308
    .line 309
    invoke-static {v4, v5, v0, v1}, Lzyx;->h(JLacxw;Lacvx;)Ljava/lang/Object;

    .line 310
    .line 311
    .line 312
    move-result-object v0

    .line 313
    if-eq v0, v2, :cond_7

    .line 314
    .line 315
    :goto_1
    invoke-static {v0}, La$$ExternalSyntheticApiModelOutline0;->m(Ljava/lang/Object;)Landroid/view/SurfaceControlViewHost$SurfacePackage;

    .line 316
    .line 317
    .line 318
    move-result-object v0

    .line 319
    if-eqz v0, :cond_6

    .line 320
    .line 321
    invoke-static {v0}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 322
    .line 323
    .line 324
    iget-object v3, v1, Ldme;->f:Lacxx;

    .line 325
    .line 326
    new-instance v4, Ldlv;

    .line 327
    .line 328
    iget-object v5, v1, Ldme;->d:Ldmf;

    .line 329
    .line 330
    invoke-direct {v4, v5, v6}, Ldlv;-><init>(Ldmf;Ladci;)V

    .line 331
    .line 332
    .line 333
    iput-object v9, v1, Ldme;->i:Ljava/lang/Object;

    .line 334
    .line 335
    const/4 v5, 0x3

    .line 336
    iput v5, v1, Ldme;->b:I

    .line 337
    .line 338
    invoke-interface {v3, v4, v0, v1}, Lacxx;->a(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 339
    .line 340
    .line 341
    move-result-object v0

    .line 342
    if-eq v0, v2, :cond_7

    .line 343
    .line 344
    :goto_2
    new-instance v0, Lactg;

    .line 345
    .line 346
    invoke-direct {v0}, Lactg;-><init>()V

    .line 347
    .line 348
    .line 349
    throw v0

    .line 350
    :cond_6
    new-instance v0, Ljava/util/concurrent/TimeoutException;

    .line 351
    .line 352
    const-string v2, "Timed out waiting for SurfacePackage."

    .line 353
    .line 354
    invoke-direct {v0, v2}, Ljava/util/concurrent/TimeoutException;-><init>(Ljava/lang/String;)V

    .line 355
    .line 356
    .line 357
    throw v0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 358
    :cond_7
    return-object v2

    .line 359
    :catchall_0
    move-exception v0

    .line 360
    iget-object v1, v1, Ldme;->d:Ldmf;

    .line 361
    .line 362
    iget-object v1, v1, Ldmf;->e:Landroid/service/personalcontext/embedded/InsightSurfaceClient;

    .line 363
    .line 364
    if-nez v1, :cond_8

    .line 365
    .line 366
    invoke-static {v7}, Lacyo;->j(Ljava/lang/String;)V

    .line 367
    .line 368
    .line 369
    goto :goto_3

    .line 370
    :cond_8
    move-object v9, v1

    .line 371
    :goto_3
    sget v1, Ladba;->b:I

    .line 372
    .line 373
    const/16 v1, 0x64

    .line 374
    .line 375
    sget-object v2, Ladbc;->c:Ladbc;

    .line 376
    .line 377
    invoke-static {v1, v2}, Lacyo;->M(ILadbc;)J

    .line 378
    .line 379
    .line 380
    const-string v1, "$this$unregisterGracefully"

    .line 381
    .line 382
    invoke-static {v9, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 383
    .line 384
    .line 385
    const-string v1, "Client-lib client.unregister() immediately [AceEmbeddedLifecycle]"

    .line 386
    .line 387
    invoke-static {v8, v1}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 388
    .line 389
    .line 390
    invoke-virtual {v9}, Landroid/service/personalcontext/embedded/InsightSurfaceClient;->unregister()V

    .line 391
    .line 392
    .line 393
    throw v0
.end method

.method public final c(Ljava/lang/Object;Lacvx;)Lacvx;
    .locals 8

    .line 1
    new-instance v0, Ldme;

    .line 2
    .line 3
    iget-object v1, p0, Ldme;->c:Ldlr;

    .line 4
    .line 5
    iget-object v2, p0, Ldme;->d:Ldmf;

    .line 6
    .line 7
    iget-object v3, p0, Ldme;->e:Landroid/content/Context;

    .line 8
    .line 9
    iget-object v4, p0, Ldme;->f:Lacxx;

    .line 10
    .line 11
    iget-object v5, p0, Ldme;->g:Lacxs;

    .line 12
    .line 13
    iget-object v6, p0, Ldme;->h:Lacxs;

    .line 14
    .line 15
    move-object v7, p2

    .line 16
    invoke-direct/range {v0 .. v7}, Ldme;-><init>(Ldlr;Ldmf;Landroid/content/Context;Lacxx;Lacxs;Lacxs;Lacvx;)V

    .line 17
    .line 18
    .line 19
    iput-object p1, v0, Ldme;->i:Ljava/lang/Object;

    .line 20
    .line 21
    return-object v0
.end method
