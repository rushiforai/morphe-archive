.class public final synthetic Lgmm;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/function/BiFunction;


# instance fields
.field public final synthetic a:Lgmu;

.field public final synthetic b:I

.field public final synthetic c:Lxaf;

.field public final synthetic d:Z

.field public final synthetic e:I

.field public final synthetic f:Z

.field public final synthetic g:Z


# direct methods
.method public synthetic constructor <init>(Lgmu;ILxaf;ZIZZ)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lgmm;->a:Lgmu;

    .line 5
    .line 6
    iput p2, p0, Lgmm;->b:I

    .line 7
    .line 8
    iput-object p3, p0, Lgmm;->c:Lxaf;

    .line 9
    .line 10
    iput-boolean p4, p0, Lgmm;->d:Z

    .line 11
    .line 12
    iput p5, p0, Lgmm;->e:I

    .line 13
    .line 14
    iput-boolean p6, p0, Lgmm;->f:Z

    .line 15
    .line 16
    iput-boolean p7, p0, Lgmm;->g:Z

    .line 17
    .line 18
    return-void
.end method


# virtual methods
.method public final synthetic andThen(Ljava/util/function/Function;)Ljava/util/function/BiFunction;
    .locals 0

    .line 1
    invoke-static {p0, p1}, Lj$/util/function/BiFunction$-CC;->$default$andThen(Ljava/util/function/BiFunction;Ljava/util/function/Function;)Ljava/util/function/BiFunction;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final apply(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 17

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v3, p1

    .line 4
    .line 5
    check-cast v3, Ljava/lang/String;

    .line 6
    .line 7
    iget v7, v0, Lgmm;->b:I

    .line 8
    .line 9
    iget-object v8, v0, Lgmm;->a:Lgmu;

    .line 10
    .line 11
    iget v9, v0, Lgmm;->e:I

    .line 12
    .line 13
    iget-object v4, v0, Lgmm;->c:Lxaf;

    .line 14
    .line 15
    iget-boolean v10, v0, Lgmm;->d:Z

    .line 16
    .line 17
    move-object/from16 v6, p2

    .line 18
    .line 19
    check-cast v6, Lgmt;

    .line 20
    .line 21
    const/4 v11, 0x3

    .line 22
    const-string v1, "EmojiSuperpacksManager.java"

    .line 23
    .line 24
    const/4 v12, 0x2

    .line 25
    const/4 v13, 0x1

    .line 26
    const-string v2, "com/google/android/apps/inputmethod/libs/expression/data/emoji/search/EmojiSuperpacksManager"

    .line 27
    .line 28
    const/4 v14, 0x0

    .line 29
    if-eqz v6, :cond_1

    .line 30
    .line 31
    iget-object v5, v6, Lgmt;->d:Lorm;

    .line 32
    .line 33
    invoke-virtual {v5}, Lorm;->C()Z

    .line 34
    .line 35
    .line 36
    move-result v5

    .line 37
    if-nez v5, :cond_0

    .line 38
    .line 39
    iget-object v5, v6, Lgmt;->e:Lorm;

    .line 40
    .line 41
    invoke-virtual {v5}, Lorm;->C()Z

    .line 42
    .line 43
    .line 44
    move-result v5

    .line 45
    if-eqz v5, :cond_1

    .line 46
    .line 47
    :cond_0
    iget v5, v6, Lgmt;->a:I

    .line 48
    .line 49
    if-ne v5, v7, :cond_1

    .line 50
    .line 51
    iget-object v5, v6, Lgmt;->b:Lxaf;

    .line 52
    .line 53
    invoke-virtual {v5, v4}, Lxaf;->equals(Ljava/lang/Object;)Z

    .line 54
    .line 55
    .line 56
    move-result v5

    .line 57
    if-eqz v5, :cond_1

    .line 58
    .line 59
    iget-boolean v5, v6, Lgmt;->c:Z

    .line 60
    .line 61
    if-ne v5, v10, :cond_1

    .line 62
    .line 63
    sget-object v0, Lgmu;->a:Lxhg;

    .line 64
    .line 65
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 66
    .line 67
    .line 68
    move-result-object v0

    .line 69
    check-cast v0, Lxhd;

    .line 70
    .line 71
    const-string v5, "syncAndGetPacks"

    .line 72
    .line 73
    const/16 v15, 0x1a6

    .line 74
    .line 75
    invoke-interface {v0, v2, v5, v15, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 76
    .line 77
    .line 78
    move-result-object v0

    .line 79
    check-cast v0, Lxhd;

    .line 80
    .line 81
    move-object v2, v3

    .line 82
    invoke-static {v7}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 83
    .line 84
    .line 85
    move-result-object v3

    .line 86
    invoke-static {v10}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 87
    .line 88
    .line 89
    move-result-object v5

    .line 90
    const-string v1, "reusing in-flight sync: name=%s, version=%s, locales=%s, scriptAwareLocaleMatching=%s"

    .line 91
    .line 92
    invoke-interface/range {v0 .. v5}, Lxhd;->P(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 93
    .line 94
    .line 95
    move-object v0, v3

    .line 96
    move-object v15, v4

    .line 97
    move-object v3, v2

    .line 98
    new-array v1, v11, [Ljava/lang/Object;

    .line 99
    .line 100
    aput-object v0, v1, v14

    .line 101
    .line 102
    aput-object v5, v1, v12

    .line 103
    .line 104
    iget-object v0, v8, Lgmu;->l:Locc;

    .line 105
    .line 106
    invoke-static {v9}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 107
    .line 108
    .line 109
    move-result-object v2

    .line 110
    aput-object v15, v1, v13

    .line 111
    .line 112
    const-string v4, "reusing in-flight sync: #=%s, name=%s, version=%s, locales=%s, scriptAwareLocaleMatching=%s"

    .line 113
    .line 114
    invoke-virtual {v0, v4, v2, v3, v1}, Locc;->d(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;[Ljava/lang/Object;)V

    .line 115
    .line 116
    .line 117
    return-object v6

    .line 118
    :cond_1
    move-object v15, v4

    .line 119
    iget-object v4, v8, Lgmu;->k:Ljava/util/Map;

    .line 120
    .line 121
    invoke-interface {v4, v3}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 122
    .line 123
    .line 124
    move-result-object v4

    .line 125
    check-cast v4, Landroid/util/Pair;

    .line 126
    .line 127
    const-string v5, "sync"

    .line 128
    .line 129
    if-eqz v4, :cond_3

    .line 130
    .line 131
    iget-object v6, v4, Landroid/util/Pair;->first:Ljava/lang/Object;

    .line 132
    .line 133
    check-cast v6, Ljava/lang/Integer;

    .line 134
    .line 135
    move/from16 p1, v13

    .line 136
    .line 137
    invoke-virtual {v6}, Ljava/lang/Integer;->intValue()I

    .line 138
    .line 139
    .line 140
    move-result v13

    .line 141
    iget-object v4, v4, Landroid/util/Pair;->second:Ljava/lang/Object;

    .line 142
    .line 143
    check-cast v4, Lorm;

    .line 144
    .line 145
    move-object/from16 v16, v4

    .line 146
    .line 147
    move-object v4, v6

    .line 148
    invoke-virtual/range {v16 .. v16}, Lorm;->w()Lorw;

    .line 149
    .line 150
    .line 151
    move-result-object v6

    .line 152
    if-ne v13, v7, :cond_2

    .line 153
    .line 154
    sget-object v13, Lorw;->c:Lorw;

    .line 155
    .line 156
    if-eq v6, v13, :cond_2

    .line 157
    .line 158
    sget-object v13, Lorw;->b:Lorw;

    .line 159
    .line 160
    if-eq v6, v13, :cond_2

    .line 161
    .line 162
    sget-object v4, Lgmu;->a:Lxhg;

    .line 163
    .line 164
    invoke-virtual {v4}, Lxgw;->b()Lxhu;

    .line 165
    .line 166
    .line 167
    move-result-object v4

    .line 168
    check-cast v4, Lxhd;

    .line 169
    .line 170
    const/16 v11, 0x212

    .line 171
    .line 172
    invoke-interface {v4, v2, v5, v11, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 173
    .line 174
    .line 175
    move-result-object v1

    .line 176
    check-cast v1, Lxhd;

    .line 177
    .line 178
    invoke-static {v7}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 179
    .line 180
    .line 181
    move-result-object v2

    .line 182
    const-string v4, "reusing manifest: name=%s, version=%s, previousManifestState=%s"

    .line 183
    .line 184
    invoke-interface {v1, v4, v3, v2, v6}, Lxhd;->O(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 185
    .line 186
    .line 187
    new-array v1, v12, [Ljava/lang/Object;

    .line 188
    .line 189
    aput-object v2, v1, v14

    .line 190
    .line 191
    iget-object v2, v8, Lgmu;->l:Locc;

    .line 192
    .line 193
    invoke-static {v9}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 194
    .line 195
    .line 196
    move-result-object v4

    .line 197
    aput-object v6, v1, p1

    .line 198
    .line 199
    const-string v5, "reusing manifest: #=%s, name=%s, version=%s, previousManifestState=%s"

    .line 200
    .line 201
    invoke-virtual {v2, v5, v4, v3, v1}, Locc;->d(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;[Ljava/lang/Object;)V

    .line 202
    .line 203
    .line 204
    move-object/from16 v11, v16

    .line 205
    .line 206
    goto :goto_1

    .line 207
    :cond_2
    sget-object v13, Lgmu;->a:Lxhg;

    .line 208
    .line 209
    invoke-virtual {v13}, Lxgw;->b()Lxhu;

    .line 210
    .line 211
    .line 212
    move-result-object v13

    .line 213
    check-cast v13, Lxhd;

    .line 214
    .line 215
    move/from16 p2, v12

    .line 216
    .line 217
    const/16 v12, 0x204

    .line 218
    .line 219
    invoke-interface {v13, v2, v5, v12, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 220
    .line 221
    .line 222
    move-result-object v1

    .line 223
    check-cast v1, Lxhd;

    .line 224
    .line 225
    invoke-static {v7}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 226
    .line 227
    .line 228
    move-result-object v5

    .line 229
    const-string v2, "reregistering manifest: name=%s, pendingVersion=%s, newVersion=%s, previousManifestState=%s"

    .line 230
    .line 231
    invoke-interface/range {v1 .. v6}, Lxhd;->P(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 232
    .line 233
    .line 234
    new-array v1, v11, [Ljava/lang/Object;

    .line 235
    .line 236
    aput-object v5, v1, p1

    .line 237
    .line 238
    iget-object v2, v8, Lgmu;->l:Locc;

    .line 239
    .line 240
    invoke-static {v9}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 241
    .line 242
    .line 243
    move-result-object v5

    .line 244
    aput-object v4, v1, v14

    .line 245
    .line 246
    aput-object v6, v1, p2

    .line 247
    .line 248
    const-string v4, "reregistering manifest: #=%s, name=%s, pendingVersion=%s, newVersion=%s, previousManifestState=%s"

    .line 249
    .line 250
    invoke-virtual {v2, v4, v5, v3, v1}, Locc;->d(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;[Ljava/lang/Object;)V

    .line 251
    .line 252
    .line 253
    invoke-virtual {v8, v3, v7, v9}, Lgmu;->c(Ljava/lang/String;II)Lorm;

    .line 254
    .line 255
    .line 256
    move-result-object v4

    .line 257
    goto :goto_0

    .line 258
    :cond_3
    move/from16 p1, v13

    .line 259
    .line 260
    sget-object v4, Lgmu;->a:Lxhg;

    .line 261
    .line 262
    invoke-virtual {v4}, Lxgw;->b()Lxhu;

    .line 263
    .line 264
    .line 265
    move-result-object v4

    .line 266
    check-cast v4, Lxhd;

    .line 267
    .line 268
    const/16 v6, 0x21b

    .line 269
    .line 270
    invoke-interface {v4, v2, v5, v6, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 271
    .line 272
    .line 273
    move-result-object v1

    .line 274
    check-cast v1, Lxhd;

    .line 275
    .line 276
    const-string v2, "Registering manifest for %s"

    .line 277
    .line 278
    invoke-interface {v1, v2, v3}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 279
    .line 280
    .line 281
    invoke-virtual {v8, v3, v7, v9}, Lgmu;->c(Ljava/lang/String;II)Lorm;

    .line 282
    .line 283
    .line 284
    move-result-object v4

    .line 285
    :goto_0
    move-object v11, v4

    .line 286
    :goto_1
    iget-boolean v12, v0, Lgmm;->g:Z

    .line 287
    .line 288
    iget-boolean v5, v0, Lgmm;->f:Z

    .line 289
    .line 290
    sget-object v0, Lukc;->a:Lukc;

    .line 291
    .line 292
    new-instance v0, Labyt;

    .line 293
    .line 294
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 295
    .line 296
    .line 297
    new-array v1, v14, [Ljava/util/Locale;

    .line 298
    .line 299
    invoke-virtual {v15, v1}, Lwyn;->toArray([Ljava/lang/Object;)[Ljava/lang/Object;

    .line 300
    .line 301
    .line 302
    move-result-object v1

    .line 303
    const-string v2, "enabled_locales"

    .line 304
    .line 305
    invoke-virtual {v0, v2, v1}, Labyt;->h(Ljava/lang/String;Ljava/lang/Object;)V

    .line 306
    .line 307
    .line 308
    invoke-virtual {v0}, Labyt;->e()Lukc;

    .line 309
    .line 310
    .line 311
    move-result-object v6

    .line 312
    new-instance v0, Lgmn;

    .line 313
    .line 314
    move v4, v7

    .line 315
    move-object v1, v8

    .line 316
    move v2, v9

    .line 317
    invoke-direct/range {v0 .. v6}, Lgmn;-><init>(Lgmu;ILjava/lang/String;IZLukc;)V

    .line 318
    .line 319
    .line 320
    iget-object v6, v1, Lgmu;->f:Lyce;

    .line 321
    .line 322
    invoke-virtual {v11, v0, v6}, Lorm;->t(Lyah;Ljava/util/concurrent/Executor;)Lorm;

    .line 323
    .line 324
    .line 325
    move-result-object v7

    .line 326
    move-object v5, v0

    .line 327
    new-instance v0, Lgmo;

    .line 328
    .line 329
    invoke-direct/range {v0 .. v5}, Lgmo;-><init>(Lgmu;ILjava/lang/String;ILyah;)V

    .line 330
    .line 331
    .line 332
    const-class v5, Lujw;

    .line 333
    .line 334
    invoke-virtual {v7, v5, v0, v6}, Lorm;->d(Ljava/lang/Class;Lyah;Ljava/util/concurrent/Executor;)Lorm;

    .line 335
    .line 336
    .line 337
    move-result-object v8

    .line 338
    new-instance v0, Lgmq;

    .line 339
    .line 340
    invoke-direct {v0, v1, v3, v2, v14}, Lgmq;-><init>(Ljava/lang/Object;Ljava/lang/Object;II)V

    .line 341
    .line 342
    .line 343
    invoke-virtual {v8, v0, v6}, Lorm;->t(Lyah;Ljava/util/concurrent/Executor;)Lorm;

    .line 344
    .line 345
    .line 346
    move-result-object v0

    .line 347
    sget-object v5, Lwrs;->c:Lwrs;

    .line 348
    .line 349
    sget-object v7, Lyav;->a:Lyav;

    .line 350
    .line 351
    invoke-virtual {v0, v5, v7}, Lorm;->g(Lwrm;Ljava/util/concurrent/Executor;)Lorm;

    .line 352
    .line 353
    .line 354
    move-result-object v0

    .line 355
    new-instance v5, Lgmr;

    .line 356
    .line 357
    invoke-direct {v5, v1, v2, v12, v3}, Lgmr;-><init>(Lgmu;IZLjava/lang/String;)V

    .line 358
    .line 359
    .line 360
    invoke-virtual {v0, v5, v6}, Lorm;->s(Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 361
    .line 362
    .line 363
    move-result-object v9

    .line 364
    new-instance v0, Lorv;

    .line 365
    .line 366
    invoke-direct {v0}, Lorv;-><init>()V

    .line 367
    .line 368
    .line 369
    new-instance v3, Lgms;

    .line 370
    .line 371
    invoke-direct {v3, v1, v2, v14}, Lgms;-><init>(Ljava/lang/Object;II)V

    .line 372
    .line 373
    .line 374
    invoke-virtual {v0, v3}, Lorv;->c(Ljava/util/function/Consumer;)V

    .line 375
    .line 376
    .line 377
    new-instance v3, Lgms;

    .line 378
    .line 379
    move/from16 v5, p1

    .line 380
    .line 381
    invoke-direct {v3, v1, v2, v5}, Lgms;-><init>(Ljava/lang/Object;II)V

    .line 382
    .line 383
    .line 384
    invoke-virtual {v0, v3}, Lorv;->b(Ljava/util/function/Consumer;)V

    .line 385
    .line 386
    .line 387
    iput-object v6, v0, Lorv;->a:Ljava/util/concurrent/Executor;

    .line 388
    .line 389
    invoke-virtual {v0}, Lorv;->a()Lorh;

    .line 390
    .line 391
    .line 392
    move-result-object v0

    .line 393
    invoke-virtual {v9, v0}, Lorm;->E(Lorh;)V

    .line 394
    .line 395
    .line 396
    move v5, v4

    .line 397
    new-instance v4, Lgmt;

    .line 398
    .line 399
    move v7, v10

    .line 400
    move-object v6, v15

    .line 401
    invoke-direct/range {v4 .. v9}, Lgmt;-><init>(ILxaf;ZLorm;Lorm;)V

    .line 402
    .line 403
    .line 404
    move-object v6, v4

    .line 405
    return-object v6
.end method
