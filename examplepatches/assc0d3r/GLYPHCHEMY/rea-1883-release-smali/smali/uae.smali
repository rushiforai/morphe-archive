.class public final synthetic Luae;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyah;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Z

.field public final synthetic b:Ljava/lang/Object;

.field public final synthetic c:Ljava/lang/Object;

.field public final synthetic d:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/util/List;ZLysr;Laawz;I)V
    .locals 0

    .line 1
    iput p5, p0, Luae;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Luae;->b:Ljava/lang/Object;

    .line 7
    .line 8
    iput-boolean p2, p0, Luae;->a:Z

    .line 9
    .line 10
    iput-object p3, p0, Luae;->d:Ljava/lang/Object;

    .line 11
    .line 12
    iput-object p4, p0, Luae;->c:Ljava/lang/Object;

    .line 13
    .line 14
    return-void
.end method

.method public synthetic constructor <init>(Lubv;Ltxx;ZLtxq;I)V
    .locals 0

    .line 15
    iput p5, p0, Luae;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Luae;->b:Ljava/lang/Object;

    iput-object p2, p0, Luae;->c:Ljava/lang/Object;

    iput-boolean p3, p0, Luae;->a:Z

    iput-object p4, p0, Luae;->d:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Lupv;ZLukl;Ljava/lang/Object;I)V
    .locals 0

    .line 16
    iput p5, p0, Luae;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Luae;->c:Ljava/lang/Object;

    iput-boolean p2, p0, Luae;->a:Z

    iput-object p3, p0, Luae;->d:Ljava/lang/Object;

    iput-object p4, p0, Luae;->b:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Lycb;
    .locals 18

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    iget v0, v1, Luae;->$cid:I

    .line 4
    .line 5
    const/4 v2, 0x1

    .line 6
    if-eqz v0, :cond_8

    .line 7
    .line 8
    const/4 v3, 0x0

    .line 9
    if-eq v0, v2, :cond_1

    .line 10
    .line 11
    move-object/from16 v0, p1

    .line 12
    .line 13
    check-cast v0, Ljava/lang/Throwable;

    .line 14
    .line 15
    iget-object v2, v1, Luae;->d:Ljava/lang/Object;

    .line 16
    .line 17
    iget-boolean v4, v1, Luae;->a:Z

    .line 18
    .line 19
    if-eqz v4, :cond_0

    .line 20
    .line 21
    iget-object v4, v1, Luae;->b:Ljava/lang/Object;

    .line 22
    .line 23
    iget-object v1, v1, Luae;->c:Ljava/lang/Object;

    .line 24
    .line 25
    check-cast v1, Lupv;

    .line 26
    .line 27
    move-object v5, v2

    .line 28
    check-cast v5, Lukl;

    .line 29
    .line 30
    invoke-virtual {v1, v5, v4}, Lupv;->a(Lukl;Ljava/lang/Object;)V

    .line 31
    .line 32
    .line 33
    :cond_0
    sget-object v1, Lujt;->a:Lxin;

    .line 34
    .line 35
    invoke-virtual {v1}, Lxgw;->c()Lxhu;

    .line 36
    .line 37
    .line 38
    move-result-object v1

    .line 39
    check-cast v1, Lxij;

    .line 40
    .line 41
    invoke-interface {v1, v0}, Lxij;->i(Ljava/lang/Throwable;)Lxhu;

    .line 42
    .line 43
    .line 44
    move-result-object v0

    .line 45
    check-cast v0, Lxij;

    .line 46
    .line 47
    const/16 v1, 0x73

    .line 48
    .line 49
    const-string v4, "DownloadJob.java"

    .line 50
    .line 51
    const-string v5, "com/google/android/libraries/micore/superpacks/scheduling/DownloadJob"

    .line 52
    .line 53
    const-string v6, "onStartJob"

    .line 54
    .line 55
    invoke-interface {v0, v5, v6, v1, v4}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 56
    .line 57
    .line 58
    move-result-object v0

    .line 59
    check-cast v0, Lxij;

    .line 60
    .line 61
    const-string v1, "DownloadJob#onStartJob: failure for %s"

    .line 62
    .line 63
    invoke-interface {v0, v1, v2}, Lxij;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 64
    .line 65
    .line 66
    invoke-static {v3}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 67
    .line 68
    .line 69
    move-result-object v0

    .line 70
    return-object v0

    .line 71
    :cond_1
    move-object/from16 v2, p1

    .line 72
    .line 73
    check-cast v2, Lwze;

    .line 74
    .line 75
    iget-object v0, v1, Luae;->b:Ljava/lang/Object;

    .line 76
    .line 77
    iget-object v4, v1, Luae;->d:Ljava/lang/Object;

    .line 78
    .line 79
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 80
    .line 81
    .line 82
    move-result-object v5

    .line 83
    :goto_0
    invoke-interface {v5}, Ljava/util/Iterator;->hasNext()Z

    .line 84
    .line 85
    .line 86
    move-result v0

    .line 87
    if-eqz v0, :cond_7

    .line 88
    .line 89
    invoke-interface {v5}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 90
    .line 91
    .line 92
    move-result-object v0

    .line 93
    check-cast v0, Ltxn;

    .line 94
    .line 95
    invoke-virtual {v2, v0}, Lwze;->containsKey(Ljava/lang/Object;)Z

    .line 96
    .line 97
    .line 98
    move-result v6

    .line 99
    if-nez v6, :cond_2

    .line 100
    .line 101
    invoke-static {}, Ltxe;->a()Ltxc;

    .line 102
    .line 103
    .line 104
    move-result-object v0

    .line 105
    sget-object v1, Ltxd;->A:Ltxd;

    .line 106
    .line 107
    iput-object v1, v0, Ltxc;->a:Ltxd;

    .line 108
    .line 109
    const-string v1, "getDataFileUris() resolved to null"

    .line 110
    .line 111
    iput-object v1, v0, Ltxc;->b:Ljava/lang/String;

    .line 112
    .line 113
    invoke-virtual {v0}, Ltxc;->a()Ltxe;

    .line 114
    .line 115
    .line 116
    move-result-object v0

    .line 117
    new-instance v1, Lyco;

    .line 118
    .line 119
    invoke-direct {v1, v0}, Lyco;-><init>(Ljava/lang/Throwable;)V

    .line 120
    .line 121
    .line 122
    move-object v0, v1

    .line 123
    return-object v0

    .line 124
    :cond_2
    invoke-virtual {v2, v0}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 125
    .line 126
    .line 127
    move-result-object v6

    .line 128
    check-cast v6, Landroid/net/Uri;

    .line 129
    .line 130
    :try_start_0
    invoke-static {v0}, Lvki;->Z(Ltxn;)Z

    .line 131
    .line 132
    .line 133
    move-result v7
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 134
    iget-object v8, v1, Luae;->c:Ljava/lang/Object;

    .line 135
    .line 136
    if-eqz v7, :cond_3

    .line 137
    .line 138
    iget-boolean v7, v1, Luae;->a:Z

    .line 139
    .line 140
    if-nez v7, :cond_3

    .line 141
    .line 142
    :try_start_1
    move-object v7, v4

    .line 143
    check-cast v7, Lysr;

    .line 144
    .line 145
    invoke-virtual {v7, v6}, Lysr;->o(Landroid/net/Uri;)Z

    .line 146
    .line 147
    .line 148
    move-result v7

    .line 149
    if-eqz v7, :cond_3

    .line 150
    .line 151
    invoke-virtual {v6}, Landroid/net/Uri;->getPath()Ljava/lang/String;

    .line 152
    .line 153
    .line 154
    move-result-object v0

    .line 155
    if-eqz v0, :cond_6

    .line 156
    .line 157
    move-object v7, v4

    .line 158
    check-cast v7, Lysr;

    .line 159
    .line 160
    invoke-static {v7, v6, v0}, Ltyt;->m(Lysr;Landroid/net/Uri;Ljava/lang/String;)Ljava/util/List;

    .line 161
    .line 162
    .line 163
    move-result-object v0

    .line 164
    move-object v7, v8

    .line 165
    check-cast v7, Laawz;

    .line 166
    .line 167
    invoke-virtual {v7}, Laawz;->O()V

    .line 168
    .line 169
    .line 170
    check-cast v8, Laawz;

    .line 171
    .line 172
    iget-object v7, v8, Laawz;->b:Laaxe;

    .line 173
    .line 174
    check-cast v7, Ltwi;

    .line 175
    .line 176
    sget-object v8, Ltwi;->a:Ltwi;

    .line 177
    .line 178
    invoke-virtual {v7}, Ltwi;->b()V

    .line 179
    .line 180
    .line 181
    iget-object v7, v7, Ltwi;->h:Laaxu;

    .line 182
    .line 183
    invoke-static {v0, v7}, Laavo;->C(Ljava/lang/Iterable;Ljava/util/List;)V

    .line 184
    .line 185
    .line 186
    goto :goto_2

    .line 187
    :cond_3
    iget-object v9, v0, Ltxn;->c:Ljava/lang/String;

    .line 188
    .line 189
    iget-wide v10, v0, Ltxn;->e:J

    .line 190
    .line 191
    iget-wide v12, v0, Ltxn;->j:J

    .line 192
    .line 193
    invoke-virtual {v6}, Landroid/net/Uri;->toString()Ljava/lang/String;

    .line 194
    .line 195
    .line 196
    move-result-object v14

    .line 197
    iget v7, v0, Ltxn;->b:I

    .line 198
    .line 199
    and-int/lit16 v7, v7, 0x2000

    .line 200
    .line 201
    if-eqz v7, :cond_5

    .line 202
    .line 203
    iget-object v7, v0, Ltxn;->q:Laavs;

    .line 204
    .line 205
    if-nez v7, :cond_4

    .line 206
    .line 207
    sget-object v7, Laavs;->a:Laavs;

    .line 208
    .line 209
    :cond_4
    move-object v15, v7

    .line 210
    goto :goto_1

    .line 211
    :cond_5
    move-object v15, v3

    .line 212
    :goto_1
    iget-object v0, v0, Ltxn;->g:Ljava/lang/String;

    .line 213
    .line 214
    const/16 v16, 0x1

    .line 215
    .line 216
    move-object/from16 v17, v0

    .line 217
    .line 218
    invoke-static/range {v9 .. v17}, Ltyt;->a(Ljava/lang/String;JJLjava/lang/String;Laavs;ZLjava/lang/String;)Ltwh;

    .line 219
    .line 220
    .line 221
    move-result-object v0

    .line 222
    check-cast v8, Laawz;

    .line 223
    .line 224
    invoke-virtual {v8, v0}, Laawz;->aX(Ltwh;)V
    :try_end_1
    .catch Ljava/io/IOException; {:try_start_1 .. :try_end_1} :catch_0

    .line 225
    .line 226
    .line 227
    goto :goto_2

    .line 228
    :catch_0
    move-exception v0

    .line 229
    invoke-static {v6}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 230
    .line 231
    .line 232
    move-result-object v6

    .line 233
    invoke-static {v6}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 234
    .line 235
    .line 236
    move-result-object v6

    .line 237
    const-string v7, "Failed to list files under directory:"

    .line 238
    .line 239
    invoke-virtual {v7, v6}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 240
    .line 241
    .line 242
    move-result-object v6

    .line 243
    invoke-static {v0, v6}, Lucy;->e(Ljava/lang/Throwable;Ljava/lang/String;)V

    .line 244
    .line 245
    .line 246
    :cond_6
    :goto_2
    goto/16 :goto_0

    .line 247
    .line 248
    :cond_7
    sget-object v0, Lybx;->a:Lycb;

    .line 249
    .line 250
    return-object v0

    .line 251
    :cond_8
    move-object/from16 v0, p1

    .line 252
    .line 253
    check-cast v0, Ljava/lang/Boolean;

    .line 254
    .line 255
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 256
    .line 257
    .line 258
    move-result v0

    .line 259
    iget-object v3, v1, Luae;->c:Ljava/lang/Object;

    .line 260
    .line 261
    const/4 v4, 0x2

    .line 262
    const/4 v5, 0x0

    .line 263
    const-string v6, "FileGroupManager"

    .line 264
    .line 265
    const/4 v7, 0x3

    .line 266
    if-nez v0, :cond_9

    .line 267
    .line 268
    check-cast v3, Ltxx;

    .line 269
    .line 270
    iget-object v0, v3, Ltxx;->c:Ljava/lang/String;

    .line 271
    .line 272
    iget-object v1, v3, Ltxx;->e:Ljava/lang/String;

    .line 273
    .line 274
    new-array v7, v7, [Ljava/lang/Object;

    .line 275
    .line 276
    aput-object v6, v7, v5

    .line 277
    .line 278
    aput-object v0, v7, v2

    .line 279
    .line 280
    aput-object v1, v7, v4

    .line 281
    .line 282
    const-string v0, "%s: Failed to remove the downloaded version for group: \'%s\'; account: \'%s\'"

    .line 283
    .line 284
    invoke-static {v0, v7}, Lucy;->d(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 285
    .line 286
    .line 287
    new-instance v0, Ljava/io/IOException;

    .line 288
    .line 289
    iget-object v1, v3, Ltxx;->c:Ljava/lang/String;

    .line 290
    .line 291
    invoke-static {v1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 292
    .line 293
    .line 294
    move-result-object v1

    .line 295
    const-string v2, "Failed to remove downloaded group: "

    .line 296
    .line 297
    invoke-virtual {v2, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 298
    .line 299
    .line 300
    move-result-object v1

    .line 301
    invoke-direct {v0, v1}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 302
    .line 303
    .line 304
    invoke-static {v0}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 305
    .line 306
    .line 307
    move-result-object v0

    .line 308
    goto :goto_4

    .line 309
    :cond_9
    iget-object v8, v1, Luae;->d:Ljava/lang/Object;

    .line 310
    .line 311
    iget-boolean v0, v1, Luae;->a:Z

    .line 312
    .line 313
    iget-object v1, v1, Luae;->b:Ljava/lang/Object;

    .line 314
    .line 315
    if-eqz v0, :cond_b

    .line 316
    .line 317
    move-object v0, v8

    .line 318
    check-cast v0, Ltxq;

    .line 319
    .line 320
    invoke-static {v0}, Lvki;->ab(Ltxq;)Z

    .line 321
    .line 322
    .line 323
    move-result v0

    .line 324
    if-eqz v0, :cond_a

    .line 325
    .line 326
    move-object v0, v1

    .line 327
    check-cast v0, Lubv;

    .line 328
    .line 329
    iget-object v0, v0, Lubv;->l:Ljava/lang/Object;

    .line 330
    .line 331
    invoke-interface {v0}, Ltxg;->x()V

    .line 332
    .line 333
    .line 334
    :try_start_2
    move-object v0, v1

    .line 335
    check-cast v0, Lubv;

    .line 336
    .line 337
    iget-object v0, v0, Lubv;->g:Ljava/lang/Object;

    .line 338
    .line 339
    move-object v9, v1

    .line 340
    check-cast v9, Lubv;

    .line 341
    .line 342
    iget-object v9, v9, Lubv;->k:Ljava/lang/Object;

    .line 343
    .line 344
    check-cast v1, Lubv;

    .line 345
    .line 346
    iget-object v1, v1, Lubv;->c:Ljava/lang/Object;

    .line 347
    .line 348
    check-cast v1, Lysr;

    .line 349
    .line 350
    check-cast v9, Lwrk;

    .line 351
    .line 352
    check-cast v0, Landroid/content/Context;

    .line 353
    .line 354
    move-object v10, v8

    .line 355
    check-cast v10, Ltxq;

    .line 356
    .line 357
    invoke-static {v0, v9, v10, v1}, Lvki;->au(Landroid/content/Context;Lwrk;Ltxq;Lysr;)V
    :try_end_2
    .catch Ljava/lang/IllegalArgumentException; {:try_start_2 .. :try_end_2} :catch_2
    .catch Ljava/io/IOException; {:try_start_2 .. :try_end_2} :catch_1

    .line 358
    .line 359
    .line 360
    goto :goto_3

    .line 361
    :catch_1
    move-exception v0

    .line 362
    check-cast v3, Ltxx;

    .line 363
    .line 364
    iget-object v1, v3, Ltxx;->c:Ljava/lang/String;

    .line 365
    .line 366
    iget-object v3, v3, Ltxx;->e:Ljava/lang/String;

    .line 367
    .line 368
    new-array v7, v7, [Ljava/lang/Object;

    .line 369
    .line 370
    aput-object v6, v7, v5

    .line 371
    .line 372
    aput-object v1, v7, v2

    .line 373
    .line 374
    aput-object v3, v7, v4

    .line 375
    .line 376
    const-string v1, "%s: Failed to remove isolated file structure for group: \'%s\'; account: \'%s\'"

    .line 377
    .line 378
    invoke-static {v0, v1, v7}, Lucy;->f(Ljava/lang/Throwable;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 379
    .line 380
    .line 381
    goto :goto_3

    .line 382
    :catch_2
    move-exception v0

    .line 383
    throw v0

    .line 384
    :cond_a
    :goto_3
    invoke-static {v8}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 385
    .line 386
    .line 387
    sget-object v0, Lybx;->a:Lycb;

    .line 388
    .line 389
    goto :goto_4

    .line 390
    :cond_b
    check-cast v1, Lubv;

    .line 391
    .line 392
    iget-object v0, v1, Lubv;->j:Ljava/lang/Object;

    .line 393
    .line 394
    check-cast v8, Ltxq;

    .line 395
    .line 396
    invoke-interface {v0, v8}, Luau;->a(Ltxq;)Lycb;

    .line 397
    .line 398
    .line 399
    move-result-object v0

    .line 400
    new-instance v2, Lsnv;

    .line 401
    .line 402
    const/16 v4, 0xc

    .line 403
    .line 404
    invoke-direct {v2, v3, v4}, Lsnv;-><init>(Ljava/lang/Object;I)V

    .line 405
    .line 406
    .line 407
    invoke-virtual {v1, v0, v2}, Lubv;->z(Lycb;Lyah;)Lycb;

    .line 408
    .line 409
    .line 410
    move-result-object v0

    .line 411
    :goto_4
    return-object v0
.end method
