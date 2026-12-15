.class public final Ldtn;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/content/ComponentCallbacks2;


# static fields
.field private static volatile f:Ldtn;

.field private static volatile g:Z


# instance fields
.field public final a:Ldys;

.field public final b:Lduh;

.field public final c:Ljava/util/List;

.field public final d:Ldyz;

.field public final e:Ldtk;

.field private final h:Ldzl;

.field private final i:Lefe;


# direct methods
.method public constructor <init>(Landroid/content/Context;Luww;Ldzl;Ldys;Ldyz;Lefe;Ldtk;Ljava/util/Map;Ljava/util/List;Ljava/util/List;Lefn;Llhc;)V
    .locals 9

    .line 1
    move-object/from16 v8, p12

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    new-instance v0, Ljava/util/ArrayList;

    .line 7
    .line 8
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 9
    .line 10
    .line 11
    iput-object v0, p0, Ldtn;->c:Ljava/util/List;

    .line 12
    .line 13
    sget-object v0, Lduj;->a:Lduj;

    .line 14
    .line 15
    iput-object p4, p0, Ldtn;->a:Ldys;

    .line 16
    .line 17
    iput-object p5, p0, Ldtn;->d:Ldyz;

    .line 18
    .line 19
    iput-object p3, p0, Ldtn;->h:Ldzl;

    .line 20
    .line 21
    iput-object p6, p0, Ldtn;->i:Lefe;

    .line 22
    .line 23
    move-object/from16 p3, p7

    .line 24
    .line 25
    iput-object p3, p0, Ldtn;->e:Ldtk;

    .line 26
    .line 27
    iget-object p3, v8, Llhc;->a:Ljava/lang/Object;

    .line 28
    .line 29
    const-class p4, Ldtw;

    .line 30
    .line 31
    invoke-interface {p3, p4}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 32
    .line 33
    .line 34
    move-result-object p3

    .line 35
    check-cast p3, Ldui;

    .line 36
    .line 37
    check-cast p3, Ldtw;

    .line 38
    .line 39
    const/4 p4, 0x0

    .line 40
    if-nez p3, :cond_0

    .line 41
    .line 42
    const-class p3, Ldtt;

    .line 43
    .line 44
    invoke-virtual {v8, p3}, Llhc;->s(Ljava/lang/Class;)Z

    .line 45
    .line 46
    .line 47
    new-instance v3, Ldur;

    .line 48
    .line 49
    move-object/from16 p3, p10

    .line 50
    .line 51
    move-object/from16 p6, p11

    .line 52
    .line 53
    invoke-direct {v3, p0, p3, p6}, Ldur;-><init>(Ldtn;Ljava/util/List;Lefn;)V

    .line 54
    .line 55
    .line 56
    new-instance v4, Ldtk;

    .line 57
    .line 58
    invoke-direct {v4, p4}, Ldtk;-><init>([B)V

    .line 59
    .line 60
    .line 61
    new-instance v0, Lduh;

    .line 62
    .line 63
    move-object v1, p1

    .line 64
    move-object v7, p2

    .line 65
    move-object v2, p5

    .line 66
    move-object/from16 v5, p8

    .line 67
    .line 68
    move-object/from16 v6, p9

    .line 69
    .line 70
    invoke-direct/range {v0 .. v8}, Lduh;-><init>(Landroid/content/Context;Ldyz;Lehe;Ldtk;Ljava/util/Map;Ljava/util/List;Luww;Llhc;)V

    .line 71
    .line 72
    .line 73
    iput-object v0, p0, Ldtn;->b:Lduh;

    .line 74
    .line 75
    return-void

    .line 76
    :cond_0
    throw p4
.end method

.method public static b(Landroid/content/Context;)Ldtn;
    .locals 15

    .line 1
    sget-object v0, Ldtn;->f:Ldtn;

    .line 2
    .line 3
    if-nez v0, :cond_17

    .line 4
    .line 5
    invoke-virtual {p0}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    invoke-static {v0}, Ldtn;->g(Landroid/content/Context;)Lcom/bumptech/glide/GeneratedAppGlideModule;

    .line 10
    .line 11
    .line 12
    move-result-object v11

    .line 13
    const-class v13, Ldtn;

    .line 14
    .line 15
    monitor-enter v13

    .line 16
    :try_start_0
    sget-object v0, Ldtn;->f:Ldtn;

    .line 17
    .line 18
    if-nez v0, :cond_15

    .line 19
    .line 20
    sget-boolean v0, Ldtn;->g:Z

    .line 21
    .line 22
    if-nez v0, :cond_16

    .line 23
    .line 24
    const/4 v1, 0x1

    .line 25
    sput-boolean v1, Ldtn;->g:Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 26
    .line 27
    const/4 v14, 0x0

    .line 28
    :try_start_1
    new-instance v2, Ldug;

    .line 29
    .line 30
    invoke-direct {v2}, Ldug;-><init>()V

    .line 31
    .line 32
    .line 33
    invoke-virtual {p0}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 34
    .line 35
    .line 36
    move-result-object p0

    .line 37
    sget-object v0, Ljava/util/Collections;->EMPTY_LIST:Ljava/util/List;

    .line 38
    .line 39
    if-eqz v11, :cond_0

    .line 40
    .line 41
    invoke-virtual {v11}, Lefn;->d()Z

    .line 42
    .line 43
    .line 44
    move-result v3

    .line 45
    if-nez v3, :cond_0

    .line 46
    .line 47
    move-object v10, v0

    .line 48
    goto :goto_1

    .line 49
    :cond_0
    new-instance v3, Ljava/util/ArrayList;

    .line 50
    .line 51
    invoke-direct {v3}, Ljava/util/ArrayList;-><init>()V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 52
    .line 53
    .line 54
    :try_start_2
    invoke-virtual {p0}, Landroid/content/Context;->getPackageManager()Landroid/content/pm/PackageManager;

    .line 55
    .line 56
    .line 57
    move-result-object v0

    .line 58
    invoke-virtual {p0}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 59
    .line 60
    .line 61
    move-result-object v4

    .line 62
    const/16 v5, 0x80

    .line 63
    .line 64
    invoke-virtual {v0, v4, v5}, Landroid/content/pm/PackageManager;->getApplicationInfo(Ljava/lang/String;I)Landroid/content/pm/ApplicationInfo;

    .line 65
    .line 66
    .line 67
    move-result-object v0

    .line 68
    if-eqz v0, :cond_2

    .line 69
    .line 70
    iget-object v4, v0, Landroid/content/pm/ApplicationInfo;->metaData:Landroid/os/Bundle;

    .line 71
    .line 72
    if-eqz v4, :cond_2

    .line 73
    .line 74
    iget-object v4, v0, Landroid/content/pm/ApplicationInfo;->metaData:Landroid/os/Bundle;

    .line 75
    .line 76
    invoke-virtual {v4}, Landroid/os/Bundle;->keySet()Ljava/util/Set;

    .line 77
    .line 78
    .line 79
    move-result-object v4

    .line 80
    invoke-interface {v4}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 81
    .line 82
    .line 83
    move-result-object v4

    .line 84
    :goto_0
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 85
    .line 86
    .line 87
    move-result v5

    .line 88
    if-eqz v5, :cond_2

    .line 89
    .line 90
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 91
    .line 92
    .line 93
    move-result-object v5

    .line 94
    check-cast v5, Ljava/lang/String;

    .line 95
    .line 96
    const-string v6, "GlideModule"

    .line 97
    .line 98
    iget-object v7, v0, Landroid/content/pm/ApplicationInfo;->metaData:Landroid/os/Bundle;

    .line 99
    .line 100
    invoke-virtual {v7, v5}, Landroid/os/Bundle;->get(Ljava/lang/String;)Ljava/lang/Object;

    .line 101
    .line 102
    .line 103
    move-result-object v7

    .line 104
    invoke-virtual {v6, v7}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 105
    .line 106
    .line 107
    move-result v6

    .line 108
    if-eqz v6, :cond_1

    .line 109
    .line 110
    invoke-static {v5}, Lefr;->a(Ljava/lang/String;)Lefp;

    .line 111
    .line 112
    .line 113
    move-result-object v5

    .line 114
    invoke-interface {v3, v5}, Ljava/util/List;->add(Ljava/lang/Object;)Z
    :try_end_2
    .catch Landroid/content/pm/PackageManager$NameNotFoundException; {:try_start_2 .. :try_end_2} :catch_0
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 115
    .line 116
    .line 117
    :cond_1
    goto :goto_0

    .line 118
    :catch_0
    move-exception v0

    .line 119
    :try_start_3
    const-string v4, "ManifestParser"

    .line 120
    .line 121
    const/4 v5, 0x6

    .line 122
    invoke-static {v4, v5}, Landroid/util/Log;->isLoggable(Ljava/lang/String;I)Z

    .line 123
    .line 124
    .line 125
    move-result v4

    .line 126
    if-eqz v4, :cond_2

    .line 127
    .line 128
    const-string v4, "ManifestParser"

    .line 129
    .line 130
    const-string v5, "Failed to parse glide modules"

    .line 131
    .line 132
    invoke-static {v4, v5, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 133
    .line 134
    .line 135
    :cond_2
    move-object v10, v3

    .line 136
    :goto_1
    if-eqz v11, :cond_4

    .line 137
    .line 138
    invoke-virtual {v11}, Lcom/bumptech/glide/GeneratedAppGlideModule;->b()Ljava/util/Set;

    .line 139
    .line 140
    .line 141
    move-result-object v0

    .line 142
    invoke-interface {v0}, Ljava/util/Set;->isEmpty()Z

    .line 143
    .line 144
    .line 145
    move-result v0

    .line 146
    if-nez v0, :cond_4

    .line 147
    .line 148
    invoke-virtual {v11}, Lcom/bumptech/glide/GeneratedAppGlideModule;->b()Ljava/util/Set;

    .line 149
    .line 150
    .line 151
    move-result-object v0

    .line 152
    invoke-interface {v10}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 153
    .line 154
    .line 155
    move-result-object v3

    .line 156
    :goto_2
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 157
    .line 158
    .line 159
    move-result v4

    .line 160
    if-eqz v4, :cond_4

    .line 161
    .line 162
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 163
    .line 164
    .line 165
    move-result-object v4

    .line 166
    check-cast v4, Lefp;

    .line 167
    .line 168
    invoke-virtual {v4}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 169
    .line 170
    .line 171
    move-result-object v4

    .line 172
    invoke-interface {v0, v4}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 173
    .line 174
    .line 175
    move-result v4

    .line 176
    if-eqz v4, :cond_3

    .line 177
    .line 178
    invoke-interface {v3}, Ljava/util/Iterator;->remove()V

    .line 179
    .line 180
    .line 181
    :cond_3
    goto :goto_2

    .line 182
    :cond_4
    const/4 v0, 0x0

    .line 183
    if-eqz v11, :cond_5

    .line 184
    .line 185
    invoke-virtual {v11}, Lcom/bumptech/glide/GeneratedAppGlideModule;->a()Lefd;

    .line 186
    .line 187
    .line 188
    move-result-object v3

    .line 189
    goto :goto_3

    .line 190
    :cond_5
    move-object v3, v0

    .line 191
    :goto_3
    iput-object v3, v2, Ldug;->h:Lefd;

    .line 192
    .line 193
    invoke-interface {v10}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 194
    .line 195
    .line 196
    move-result-object v3

    .line 197
    :goto_4
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 198
    .line 199
    .line 200
    move-result v4

    .line 201
    if-eqz v4, :cond_6

    .line 202
    .line 203
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 204
    .line 205
    .line 206
    move-result-object v4

    .line 207
    check-cast v4, Lefp;

    .line 208
    .line 209
    invoke-interface {v4, p0, v2}, Lefp;->c(Landroid/content/Context;Ldug;)V

    .line 210
    .line 211
    .line 212
    goto :goto_4

    .line 213
    :cond_6
    if-eqz v11, :cond_7

    .line 214
    .line 215
    invoke-virtual {v11, p0, v2}, Lefn;->c(Landroid/content/Context;Ldug;)V

    .line 216
    .line 217
    .line 218
    :cond_7
    iget-object v3, v2, Ldug;->d:Ldzu;

    .line 219
    .line 220
    if-nez v3, :cond_8

    .line 221
    .line 222
    invoke-static {}, Ldzu;->d()Ldzq;

    .line 223
    .line 224
    .line 225
    move-result-object v3

    .line 226
    invoke-virtual {v3}, Ldzq;->a()Ldzu;

    .line 227
    .line 228
    .line 229
    move-result-object v3

    .line 230
    iput-object v3, v2, Ldug;->d:Ldzu;

    .line 231
    .line 232
    :cond_8
    iget-object v3, v2, Ldug;->e:Ldzu;

    .line 233
    .line 234
    if-nez v3, :cond_9

    .line 235
    .line 236
    invoke-static {}, Ldzu;->c()Ldzq;

    .line 237
    .line 238
    .line 239
    move-result-object v3

    .line 240
    invoke-virtual {v3}, Ldzq;->a()Ldzu;

    .line 241
    .line 242
    .line 243
    move-result-object v3

    .line 244
    iput-object v3, v2, Ldug;->e:Ldzu;

    .line 245
    .line 246
    :cond_9
    iget-object v3, v2, Ldug;->i:Ldzu;

    .line 247
    .line 248
    if-nez v3, :cond_a

    .line 249
    .line 250
    invoke-static {}, Ldzu;->b()Ldzq;

    .line 251
    .line 252
    .line 253
    move-result-object v3

    .line 254
    invoke-virtual {v3}, Ldzq;->a()Ldzu;

    .line 255
    .line 256
    .line 257
    move-result-object v3

    .line 258
    iput-object v3, v2, Ldug;->i:Ldzu;

    .line 259
    .line 260
    :cond_a
    iget-object v3, v2, Ldug;->f:Ldzu;

    .line 261
    .line 262
    if-nez v3, :cond_b

    .line 263
    .line 264
    sget-wide v3, Ldzu;->a:J

    .line 265
    .line 266
    new-instance v3, Ldzq;

    .line 267
    .line 268
    invoke-direct {v3, v14, v1}, Ldzq;-><init>(ZZ)V

    .line 269
    .line 270
    .line 271
    sget-wide v4, Ldzu;->a:J

    .line 272
    .line 273
    iput-wide v4, v3, Ldzq;->b:J

    .line 274
    .line 275
    const-string v1, "source-unlimited"

    .line 276
    .line 277
    iput-object v1, v3, Ldzq;->a:Ljava/lang/String;

    .line 278
    .line 279
    invoke-virtual {v3}, Ldzq;->a()Ldzu;

    .line 280
    .line 281
    .line 282
    move-result-object v1

    .line 283
    iput-object v1, v2, Ldug;->f:Ldzu;

    .line 284
    .line 285
    :cond_b
    iget-object v1, v2, Ldug;->g:Ldzn;

    .line 286
    .line 287
    if-nez v1, :cond_c

    .line 288
    .line 289
    new-instance v1, Ldzm;

    .line 290
    .line 291
    invoke-direct {v1, p0}, Ldzm;-><init>(Landroid/content/Context;)V

    .line 292
    .line 293
    .line 294
    new-instance v3, Ldzn;

    .line 295
    .line 296
    invoke-direct {v3, v1}, Ldzn;-><init>(Ldzm;)V

    .line 297
    .line 298
    .line 299
    iput-object v3, v2, Ldug;->g:Ldzn;

    .line 300
    .line 301
    :cond_c
    iget-object v1, v2, Ldug;->l:Ldtk;

    .line 302
    .line 303
    if-nez v1, :cond_d

    .line 304
    .line 305
    new-instance v1, Ldtk;

    .line 306
    .line 307
    invoke-direct {v1, v0}, Ldtk;-><init>([B)V

    .line 308
    .line 309
    .line 310
    iput-object v1, v2, Ldug;->l:Ldtk;

    .line 311
    .line 312
    :cond_d
    iget-object v1, v2, Ldug;->b:Ldys;

    .line 313
    .line 314
    if-nez v1, :cond_f

    .line 315
    .line 316
    iget-object v1, v2, Ldug;->g:Ldzn;

    .line 317
    .line 318
    iget v1, v1, Ldzn;->a:I

    .line 319
    .line 320
    if-lez v1, :cond_e

    .line 321
    .line 322
    new-instance v3, Ldza;

    .line 323
    .line 324
    int-to-long v4, v1

    .line 325
    invoke-direct {v3, v4, v5}, Ldza;-><init>(J)V

    .line 326
    .line 327
    .line 328
    iput-object v3, v2, Ldug;->b:Ldys;

    .line 329
    .line 330
    goto :goto_5

    .line 331
    :cond_e
    new-instance v1, Ldyt;

    .line 332
    .line 333
    invoke-direct {v1}, Ljava/lang/Object;-><init>()V

    .line 334
    .line 335
    .line 336
    iput-object v1, v2, Ldug;->b:Ldys;

    .line 337
    .line 338
    :cond_f
    :goto_5
    iget-object v1, v2, Ldug;->k:Ldyz;

    .line 339
    .line 340
    if-nez v1, :cond_10

    .line 341
    .line 342
    new-instance v1, Ldyz;

    .line 343
    .line 344
    iget-object v3, v2, Ldug;->g:Ldzn;

    .line 345
    .line 346
    iget v3, v3, Ldzn;->c:I

    .line 347
    .line 348
    invoke-direct {v1, v3}, Ldyz;-><init>(I)V

    .line 349
    .line 350
    .line 351
    iput-object v1, v2, Ldug;->k:Ldyz;

    .line 352
    .line 353
    :cond_10
    iget-object v1, v2, Ldug;->c:Ldzl;

    .line 354
    .line 355
    if-nez v1, :cond_11

    .line 356
    .line 357
    new-instance v1, Ldzk;

    .line 358
    .line 359
    iget-object v3, v2, Ldug;->g:Ldzn;

    .line 360
    .line 361
    iget v3, v3, Ldzn;->b:I

    .line 362
    .line 363
    int-to-long v3, v3

    .line 364
    invoke-direct {v1, v3, v4}, Lehg;-><init>(J)V

    .line 365
    .line 366
    .line 367
    iput-object v1, v2, Ldug;->c:Ldzl;

    .line 368
    .line 369
    :cond_11
    iget-object v1, v2, Ldug;->o:Llhc;

    .line 370
    .line 371
    if-nez v1, :cond_12

    .line 372
    .line 373
    new-instance v1, Llhc;

    .line 374
    .line 375
    invoke-direct {v1, p0, v0, v0}, Llhc;-><init>(Landroid/content/Context;[B[B)V

    .line 376
    .line 377
    .line 378
    iput-object v1, v2, Ldug;->o:Llhc;

    .line 379
    .line 380
    :cond_12
    iget-object v1, v2, Ldug;->m:Luww;

    .line 381
    .line 382
    if-nez v1, :cond_13

    .line 383
    .line 384
    new-instance v3, Luww;

    .line 385
    .line 386
    iget-object v4, v2, Ldug;->c:Ldzl;

    .line 387
    .line 388
    iget-object v5, v2, Ldug;->o:Llhc;

    .line 389
    .line 390
    iget-object v6, v2, Ldug;->e:Ldzu;

    .line 391
    .line 392
    iget-object v7, v2, Ldug;->d:Ldzu;

    .line 393
    .line 394
    iget-object v8, v2, Ldug;->f:Ldzu;

    .line 395
    .line 396
    iget-object v9, v2, Ldug;->i:Ldzu;

    .line 397
    .line 398
    invoke-direct/range {v3 .. v9}, Luww;-><init>(Ldzl;Llhc;Ldzu;Ldzu;Ldzu;Ldzu;)V

    .line 399
    .line 400
    .line 401
    iput-object v3, v2, Ldug;->m:Luww;

    .line 402
    .line 403
    :cond_13
    iget-object v1, v2, Ldug;->j:Ljava/util/List;

    .line 404
    .line 405
    if-nez v1, :cond_14

    .line 406
    .line 407
    sget-object v1, Ljava/util/Collections;->EMPTY_LIST:Ljava/util/List;

    .line 408
    .line 409
    iput-object v1, v2, Ldug;->j:Ljava/util/List;

    .line 410
    .line 411
    goto :goto_6

    .line 412
    :cond_14
    invoke-static {v1}, Lj$/util/DesugarCollections;->unmodifiableList(Ljava/util/List;)Ljava/util/List;

    .line 413
    .line 414
    .line 415
    move-result-object v1

    .line 416
    iput-object v1, v2, Ldug;->j:Ljava/util/List;

    .line 417
    .line 418
    :goto_6
    iget-object v1, v2, Ldug;->p:Llhc;

    .line 419
    .line 420
    new-instance v12, Llhc;

    .line 421
    .line 422
    invoke-direct {v12, v1, v0}, Llhc;-><init>(Llhc;[B)V

    .line 423
    .line 424
    .line 425
    new-instance v6, Lefe;

    .line 426
    .line 427
    iget-object v0, v2, Ldug;->h:Lefd;

    .line 428
    .line 429
    invoke-direct {v6, v0}, Lefe;-><init>(Lefd;)V

    .line 430
    .line 431
    .line 432
    new-instance v0, Ldtn;

    .line 433
    .line 434
    move-object v1, v2

    .line 435
    iget-object v2, v1, Ldug;->m:Luww;

    .line 436
    .line 437
    iget-object v3, v1, Ldug;->c:Ldzl;

    .line 438
    .line 439
    iget-object v4, v1, Ldug;->b:Ldys;

    .line 440
    .line 441
    iget-object v5, v1, Ldug;->k:Ldyz;

    .line 442
    .line 443
    iget-object v7, v1, Ldug;->l:Ldtk;

    .line 444
    .line 445
    iget-object v8, v1, Ldug;->a:Ljava/util/Map;

    .line 446
    .line 447
    iget-object v9, v1, Ldug;->j:Ljava/util/List;

    .line 448
    .line 449
    move-object v1, p0

    .line 450
    invoke-direct/range {v0 .. v12}, Ldtn;-><init>(Landroid/content/Context;Luww;Ldzl;Ldys;Ldyz;Lefe;Ldtk;Ljava/util/Map;Ljava/util/List;Ljava/util/List;Lefn;Llhc;)V

    .line 451
    .line 452
    .line 453
    invoke-virtual {v1, v0}, Landroid/content/Context;->registerComponentCallbacks(Landroid/content/ComponentCallbacks;)V

    .line 454
    .line 455
    .line 456
    sput-object v0, Ldtn;->f:Ldtn;
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 457
    .line 458
    :try_start_4
    sput-boolean v14, Ldtn;->g:Z

    .line 459
    .line 460
    :cond_15
    monitor-exit v13

    .line 461
    goto :goto_8

    .line 462
    :catchall_0
    move-exception v0

    .line 463
    move-object p0, v0

    .line 464
    sput-boolean v14, Ldtn;->g:Z

    .line 465
    .line 466
    throw p0

    .line 467
    :cond_16
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 468
    .line 469
    const-string v0, "Glide has been called recursively, this is probably an internal library error!"

    .line 470
    .line 471
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 472
    .line 473
    .line 474
    throw p0

    .line 475
    :goto_7
    monitor-exit v13
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 476
    throw p0

    .line 477
    :catchall_1
    move-exception v0

    .line 478
    move-object p0, v0

    .line 479
    goto :goto_7

    .line 480
    :cond_17
    :goto_8
    sget-object p0, Ldtn;->f:Ldtn;

    .line 481
    .line 482
    return-object p0
.end method

.method public static d(Landroid/content/Context;)Lduw;
    .locals 1

    .line 1
    const-string v0, "You cannot start a load on a not yet attached View or a Fragment where getActivity() returns null (which usually occurs when getActivity() is called before the Fragment is attached or after the Fragment is destroyed)."

    .line 2
    .line 3
    invoke-static {p0, v0}, La;->al(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-static {p0}, Ldtn;->b(Landroid/content/Context;)Ldtn;

    .line 7
    .line 8
    .line 9
    move-result-object v0

    .line 10
    iget-object v0, v0, Ldtn;->i:Lefe;

    .line 11
    .line 12
    invoke-virtual {v0, p0}, Lefe;->a(Landroid/content/Context;)Lduw;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    return-object p0
.end method

.method private static g(Landroid/content/Context;)Lcom/bumptech/glide/GeneratedAppGlideModule;
    .locals 6

    .line 1
    const/4 v0, 0x0

    .line 2
    :try_start_0
    const-string v1, "com.bumptech.glide.GeneratedAppGlideModuleImpl"

    .line 3
    .line 4
    invoke-static {v1}, Ljava/lang/Class;->forName(Ljava/lang/String;)Ljava/lang/Class;

    .line 5
    .line 6
    .line 7
    move-result-object v1

    .line 8
    const/4 v2, 0x1

    .line 9
    new-array v3, v2, [Ljava/lang/Class;

    .line 10
    .line 11
    const-class v4, Landroid/content/Context;

    .line 12
    .line 13
    const/4 v5, 0x0

    .line 14
    aput-object v4, v3, v5

    .line 15
    .line 16
    invoke-virtual {v1, v3}, Ljava/lang/Class;->getDeclaredConstructor([Ljava/lang/Class;)Ljava/lang/reflect/Constructor;

    .line 17
    .line 18
    .line 19
    move-result-object v1

    .line 20
    invoke-virtual {p0}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    new-array v2, v2, [Ljava/lang/Object;

    .line 25
    .line 26
    aput-object p0, v2, v5

    .line 27
    .line 28
    invoke-virtual {v1, v2}, Ljava/lang/reflect/Constructor;->newInstance([Ljava/lang/Object;)Ljava/lang/Object;

    .line 29
    .line 30
    .line 31
    move-result-object p0

    .line 32
    check-cast p0, Lcom/bumptech/glide/GeneratedAppGlideModule;
    :try_end_0
    .catch Ljava/lang/ClassNotFoundException; {:try_start_0 .. :try_end_0} :catch_4
    .catch Ljava/lang/InstantiationException; {:try_start_0 .. :try_end_0} :catch_3
    .catch Ljava/lang/IllegalAccessException; {:try_start_0 .. :try_end_0} :catch_2
    .catch Ljava/lang/NoSuchMethodException; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/lang/reflect/InvocationTargetException; {:try_start_0 .. :try_end_0} :catch_0

    .line 33
    .line 34
    move-object v0, p0

    .line 35
    goto :goto_0

    .line 36
    :catch_0
    move-exception p0

    .line 37
    invoke-static {p0}, Ldtn;->h(Ljava/lang/Exception;)V

    .line 38
    .line 39
    .line 40
    goto :goto_0

    .line 41
    :catch_1
    move-exception p0

    .line 42
    invoke-static {p0}, Ldtn;->h(Ljava/lang/Exception;)V

    .line 43
    .line 44
    .line 45
    goto :goto_0

    .line 46
    :catch_2
    move-exception p0

    .line 47
    invoke-static {p0}, Ldtn;->h(Ljava/lang/Exception;)V

    .line 48
    .line 49
    .line 50
    goto :goto_0

    .line 51
    :catch_3
    move-exception p0

    .line 52
    invoke-static {p0}, Ldtn;->h(Ljava/lang/Exception;)V

    .line 53
    .line 54
    .line 55
    goto :goto_0

    .line 56
    :catch_4
    const/4 p0, 0x5

    .line 57
    const-string v1, "Glide"

    .line 58
    .line 59
    invoke-static {v1, p0}, Landroid/util/Log;->isLoggable(Ljava/lang/String;I)Z

    .line 60
    .line 61
    .line 62
    move-result p0

    .line 63
    if-eqz p0, :cond_0

    .line 64
    .line 65
    const-string p0, "Failed to find GeneratedAppGlideModule. You should include an annotationProcessor compile dependency on com.github.bumptech.glide:compiler in your application and a @GlideModule annotated AppGlideModule implementation or LibraryGlideModules will be silently ignored"

    .line 66
    .line 67
    invoke-static {v1, p0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 68
    .line 69
    .line 70
    :cond_0
    :goto_0
    return-object v0
.end method

.method private static h(Ljava/lang/Exception;)V
    .locals 2

    .line 1
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 2
    .line 3
    const-string v1, "GeneratedAppGlideModuleImpl is implemented incorrectly. If you\'ve manually implemented this class, remove your implementation. The Annotation processor will generate a correct implementation."

    .line 4
    .line 5
    invoke-direct {v0, v1, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 6
    .line 7
    .line 8
    throw v0
.end method


# virtual methods
.method public final a()Landroid/content/Context;
    .locals 0

    .line 1
    iget-object p0, p0, Ldtn;->b:Lduh;

    .line 2
    .line 3
    invoke-virtual {p0}, Lduh;->getBaseContext()Landroid/content/Context;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final c()Lduq;
    .locals 0

    .line 1
    iget-object p0, p0, Ldtn;->b:Lduh;

    .line 2
    .line 3
    invoke-virtual {p0}, Lduh;->a()Lduq;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final e()V
    .locals 3

    .line 1
    invoke-static {}, Lehk;->f()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Ldtn;->h:Ldzl;

    .line 5
    .line 6
    check-cast v0, Lehg;

    .line 7
    .line 8
    const-wide/16 v1, 0x0

    .line 9
    .line 10
    invoke-virtual {v0, v1, v2}, Lehg;->j(J)V

    .line 11
    .line 12
    .line 13
    iget-object v0, p0, Ldtn;->a:Ldys;

    .line 14
    .line 15
    invoke-interface {v0}, Ldys;->c()V

    .line 16
    .line 17
    .line 18
    iget-object p0, p0, Ldtn;->d:Ldyz;

    .line 19
    .line 20
    invoke-virtual {p0}, Ldyz;->b()V

    .line 21
    .line 22
    .line 23
    return-void
.end method

.method public final f(Lduj;)V
    .locals 1

    .line 1
    invoke-static {}, Lehk;->f()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Ldtn;->h:Ldzl;

    .line 5
    .line 6
    iget p1, p1, Lduj;->e:F

    .line 7
    .line 8
    invoke-interface {v0, p1}, Ldzl;->e(F)V

    .line 9
    .line 10
    .line 11
    iget-object p0, p0, Ldtn;->a:Ldys;

    .line 12
    .line 13
    invoke-interface {p0, p1}, Ldys;->e(F)V

    .line 14
    .line 15
    .line 16
    return-void
.end method

.method public final onConfigurationChanged(Landroid/content/res/Configuration;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final onLowMemory()V
    .locals 0

    .line 1
    invoke-virtual {p0}, Ldtn;->e()V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public final onTrimMemory(I)V
    .locals 5

    .line 1
    invoke-static {}, Lehk;->f()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Ldtn;->c:Ljava/util/List;

    .line 5
    .line 6
    monitor-enter v0

    .line 7
    :try_start_0
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 8
    .line 9
    .line 10
    move-result-object v1

    .line 11
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 12
    .line 13
    .line 14
    move-result v2

    .line 15
    if-eqz v2, :cond_0

    .line 16
    .line 17
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object v2

    .line 21
    check-cast v2, Lduw;

    .line 22
    .line 23
    goto :goto_0

    .line 24
    :cond_0
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 25
    iget-object v0, p0, Ldtn;->h:Ldzl;

    .line 26
    .line 27
    const/16 v1, 0x28

    .line 28
    .line 29
    if-lt p1, v1, :cond_1

    .line 30
    .line 31
    check-cast v0, Lehg;

    .line 32
    .line 33
    const-wide/16 v1, 0x0

    .line 34
    .line 35
    invoke-virtual {v0, v1, v2}, Lehg;->j(J)V

    .line 36
    .line 37
    .line 38
    goto :goto_1

    .line 39
    :cond_1
    const/16 v1, 0x14

    .line 40
    .line 41
    if-ge p1, v1, :cond_2

    .line 42
    .line 43
    const/16 v1, 0xf

    .line 44
    .line 45
    if-ne p1, v1, :cond_3

    .line 46
    .line 47
    :cond_2
    check-cast v0, Lehg;

    .line 48
    .line 49
    invoke-virtual {v0}, Lehg;->f()J

    .line 50
    .line 51
    .line 52
    move-result-wide v1

    .line 53
    const-wide/16 v3, 0x2

    .line 54
    .line 55
    div-long/2addr v1, v3

    .line 56
    invoke-virtual {v0, v1, v2}, Lehg;->j(J)V

    .line 57
    .line 58
    .line 59
    :cond_3
    :goto_1
    iget-object v0, p0, Ldtn;->a:Ldys;

    .line 60
    .line 61
    invoke-interface {v0, p1}, Ldys;->f(I)V

    .line 62
    .line 63
    .line 64
    iget-object p0, p0, Ldtn;->d:Ldyz;

    .line 65
    .line 66
    invoke-virtual {p0, p1}, Ldyz;->d(I)V

    .line 67
    .line 68
    .line 69
    return-void

    .line 70
    :goto_2
    :try_start_1
    monitor-exit v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 71
    throw p0

    .line 72
    :catchall_0
    move-exception p0

    .line 73
    goto :goto_2
.end method
