.class public final Lwhh;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Ljava/util/concurrent/atomic/AtomicReference;


# instance fields
.field public final b:Lwgz;

.field public final c:Ljava/util/Set;

.field private final d:Lwin;

.field private final e:Lvxw;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Ljava/util/concurrent/atomic/AtomicReference;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-direct {v0, v1}, Ljava/util/concurrent/atomic/AtomicReference;-><init>(Ljava/lang/Object;)V

    .line 5
    .line 6
    .line 7
    sput-object v0, Lwhh;->a:Ljava/util/concurrent/atomic/AtomicReference;

    .line 8
    .line 9
    return-void
.end method

.method private constructor <init>(Landroid/content/Context;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/util/HashSet;

    .line 5
    .line 6
    invoke-direct {v0}, Ljava/util/HashSet;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lwhh;->c:Ljava/util/Set;

    .line 10
    .line 11
    :try_start_0
    new-instance v0, Lwgz;

    .line 12
    .line 13
    invoke-direct {v0, p1}, Lwgz;-><init>(Landroid/content/Context;)V

    .line 14
    .line 15
    .line 16
    iput-object v0, p0, Lwhh;->b:Lwgz;
    :try_end_0
    .catch Landroid/content/pm/PackageManager$NameNotFoundException; {:try_start_0 .. :try_end_0} :catch_0

    .line 17
    .line 18
    new-instance v0, Lvxw;

    .line 19
    .line 20
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 21
    .line 22
    .line 23
    iput-object v0, p0, Lwhh;->e:Lvxw;

    .line 24
    .line 25
    new-instance v0, Lwin;

    .line 26
    .line 27
    invoke-direct {v0, p1}, Lwin;-><init>(Landroid/content/Context;)V

    .line 28
    .line 29
    .line 30
    iput-object v0, p0, Lwhh;->d:Lwin;

    .line 31
    .line 32
    return-void

    .line 33
    :catch_0
    move-exception p0

    .line 34
    new-instance p1, Lwhp;

    .line 35
    .line 36
    invoke-direct {p1, p0}, Lwhp;-><init>(Ljava/lang/Throwable;)V

    .line 37
    .line 38
    .line 39
    throw p1
.end method

.method public static b(Landroid/content/Context;Z)Z
    .locals 5

    .line 1
    sget-object v0, Lwhh;->a:Ljava/util/concurrent/atomic/AtomicReference;

    .line 2
    .line 3
    new-instance v1, Lwhh;

    .line 4
    .line 5
    invoke-direct {v1, p0}, Lwhh;-><init>(Landroid/content/Context;)V

    .line 6
    .line 7
    .line 8
    invoke-static {v0, v1}, La;->x(Ljava/util/concurrent/atomic/AtomicReference;Ljava/lang/Object;)Z

    .line 9
    .line 10
    .line 11
    move-result v1

    .line 12
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    check-cast v0, Lwhh;

    .line 17
    .line 18
    if-eqz v1, :cond_0

    .line 19
    .line 20
    sget-object v1, Lwhx;->a:Lwhx;

    .line 21
    .line 22
    new-instance v1, Ladng;

    .line 23
    .line 24
    invoke-static {}, Lwhw;->e()Ljava/util/concurrent/Executor;

    .line 25
    .line 26
    .line 27
    move-result-object v2

    .line 28
    new-instance v3, Lwhk;

    .line 29
    .line 30
    iget-object v4, v0, Lwhh;->b:Lwgz;

    .line 31
    .line 32
    invoke-direct {v3, p0, v4}, Lwhk;-><init>(Landroid/content/Context;Lwgz;)V

    .line 33
    .line 34
    .line 35
    invoke-direct {v1, p0, v2, v3, v4}, Ladng;-><init>(Landroid/content/Context;Ljava/util/concurrent/Executor;Lwhk;Lwgz;)V

    .line 36
    .line 37
    .line 38
    sget-object v2, Lwhx;->b:Ljava/util/concurrent/atomic/AtomicReference;

    .line 39
    .line 40
    invoke-virtual {v2, v1}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 41
    .line 42
    .line 43
    new-instance v1, Lacjv;

    .line 44
    .line 45
    const/4 v2, 0x0

    .line 46
    invoke-direct {v1, v0, v2}, Lacjv;-><init>(Ljava/lang/Object;[B)V

    .line 47
    .line 48
    .line 49
    sget-object v2, Lwhy;->a:Ljava/util/concurrent/atomic/AtomicReference;

    .line 50
    .line 51
    invoke-static {v2, v1}, La;->x(Ljava/util/concurrent/atomic/AtomicReference;Ljava/lang/Object;)Z

    .line 52
    .line 53
    .line 54
    invoke-static {}, Lwhw;->e()Ljava/util/concurrent/Executor;

    .line 55
    .line 56
    .line 57
    move-result-object v1

    .line 58
    new-instance v2, Lweo;

    .line 59
    .line 60
    const/4 v3, 0x7

    .line 61
    invoke-direct {v2, p0, v3}, Lweo;-><init>(Ljava/lang/Object;I)V

    .line 62
    .line 63
    .line 64
    invoke-interface {v1, v2}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 65
    .line 66
    .line 67
    :cond_0
    :try_start_0
    invoke-direct {v0, p0, p1}, Lwhh;->c(Landroid/content/Context;Z)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 68
    .line 69
    .line 70
    const/4 p0, 0x1

    .line 71
    goto :goto_0

    .line 72
    :catch_0
    move-exception p0

    .line 73
    const-string p1, "SplitCompat"

    .line 74
    .line 75
    const-string v0, "Error installing additional splits"

    .line 76
    .line 77
    invoke-static {p1, v0, p0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 78
    .line 79
    .line 80
    const/4 p0, 0x0

    .line 81
    :goto_0
    return p0
.end method

.method private final declared-synchronized c(Landroid/content/Context;Z)V
    .locals 23

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    move/from16 v0, p2

    .line 4
    .line 5
    monitor-enter p0

    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    :try_start_0
    iget-object v2, v1, Lwhh;->b:Lwgz;

    .line 9
    .line 10
    invoke-virtual {v2}, Lwgz;->j()V

    .line 11
    .line 12
    .line 13
    goto :goto_0

    .line 14
    :cond_0
    invoke-static {}, Lwhw;->e()Ljava/util/concurrent/Executor;

    .line 15
    .line 16
    .line 17
    move-result-object v2

    .line 18
    new-instance v3, Lweo;

    .line 19
    .line 20
    const/16 v4, 0x8

    .line 21
    .line 22
    invoke-direct {v3, v1, v4}, Lweo;-><init>(Lwhh;I)V

    .line 23
    .line 24
    .line 25
    invoke-interface {v2, v3}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 26
    .line 27
    .line 28
    :goto_0
    invoke-virtual/range {p1 .. p1}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 29
    .line 30
    .line 31
    move-result-object v2
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 32
    const/4 v3, 0x1

    .line 33
    const/4 v4, 0x0

    .line 34
    :try_start_1
    invoke-virtual/range {p1 .. p1}, Landroid/content/Context;->getPackageManager()Landroid/content/pm/PackageManager;

    .line 35
    .line 36
    .line 37
    move-result-object v5

    .line 38
    invoke-virtual {v5, v2, v4}, Landroid/content/pm/PackageManager;->getPackageInfo(Ljava/lang/String;I)Landroid/content/pm/PackageInfo;

    .line 39
    .line 40
    .line 41
    move-result-object v5

    .line 42
    iget-object v6, v5, Landroid/content/pm/PackageInfo;->splitNames:[Ljava/lang/String;

    .line 43
    .line 44
    if-nez v6, :cond_1

    .line 45
    .line 46
    new-instance v5, Ljava/util/ArrayList;

    .line 47
    .line 48
    invoke-direct {v5}, Ljava/util/ArrayList;-><init>()V

    .line 49
    .line 50
    .line 51
    goto :goto_1

    .line 52
    :cond_1
    iget-object v5, v5, Landroid/content/pm/PackageInfo;->splitNames:[Ljava/lang/String;

    .line 53
    .line 54
    invoke-static {v5}, Ljava/util/Arrays;->asList([Ljava/lang/Object;)Ljava/util/List;

    .line 55
    .line 56
    .line 57
    move-result-object v5
    :try_end_1
    .catch Landroid/content/pm/PackageManager$NameNotFoundException; {:try_start_1 .. :try_end_1} :catch_3
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 58
    :goto_1
    :try_start_2
    iget-object v2, v1, Lwhh;->b:Lwgz;

    .line 59
    .line 60
    iget-object v6, v1, Lwhh;->d:Lwin;

    .line 61
    .line 62
    invoke-virtual {v2}, Lwgz;->i()Ljava/util/Set;

    .line 63
    .line 64
    .line 65
    move-result-object v7

    .line 66
    invoke-virtual {v6}, Lwin;->b()Ljava/util/Set;

    .line 67
    .line 68
    .line 69
    move-result-object v6

    .line 70
    new-instance v8, Ljava/util/HashSet;

    .line 71
    .line 72
    invoke-direct {v8}, Ljava/util/HashSet;-><init>()V

    .line 73
    .line 74
    .line 75
    invoke-interface {v7}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 76
    .line 77
    .line 78
    move-result-object v9

    .line 79
    :goto_2
    invoke-interface {v9}, Ljava/util/Iterator;->hasNext()Z

    .line 80
    .line 81
    .line 82
    move-result v10

    .line 83
    if-eqz v10, :cond_4

    .line 84
    .line 85
    invoke-interface {v9}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 86
    .line 87
    .line 88
    move-result-object v10

    .line 89
    check-cast v10, Lwhi;

    .line 90
    .line 91
    iget-object v10, v10, Lwhi;->b:Ljava/lang/String;

    .line 92
    .line 93
    invoke-interface {v5, v10}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 94
    .line 95
    .line 96
    move-result v11

    .line 97
    if-nez v11, :cond_2

    .line 98
    .line 99
    invoke-static {v10}, Lwia;->a(Ljava/lang/String;)Ljava/lang/String;

    .line 100
    .line 101
    .line 102
    move-result-object v11

    .line 103
    invoke-interface {v6, v11}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 104
    .line 105
    .line 106
    move-result v11

    .line 107
    if-eqz v11, :cond_3

    .line 108
    .line 109
    :cond_2
    invoke-interface {v8, v10}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 110
    .line 111
    .line 112
    invoke-interface {v9}, Ljava/util/Iterator;->remove()V

    .line 113
    .line 114
    .line 115
    :cond_3
    goto :goto_2

    .line 116
    :cond_4
    if-eqz v0, :cond_5

    .line 117
    .line 118
    invoke-virtual {v1, v8}, Lwhh;->a(Ljava/util/Set;)V

    .line 119
    .line 120
    .line 121
    goto :goto_3

    .line 122
    :cond_5
    invoke-interface {v8}, Ljava/util/Set;->isEmpty()Z

    .line 123
    .line 124
    .line 125
    move-result v6

    .line 126
    if-nez v6, :cond_6

    .line 127
    .line 128
    invoke-static {}, Lwhw;->e()Ljava/util/concurrent/Executor;

    .line 129
    .line 130
    .line 131
    move-result-object v6

    .line 132
    new-instance v9, Luzi;

    .line 133
    .line 134
    const/16 v10, 0x11

    .line 135
    .line 136
    invoke-direct {v9, v1, v8, v10}, Luzi;-><init>(Lwhh;Ljava/util/Set;I)V

    .line 137
    .line 138
    .line 139
    invoke-interface {v6, v9}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 140
    .line 141
    .line 142
    :cond_6
    :goto_3
    new-instance v6, Ljava/util/HashSet;

    .line 143
    .line 144
    invoke-direct {v6}, Ljava/util/HashSet;-><init>()V

    .line 145
    .line 146
    .line 147
    invoke-interface {v7}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 148
    .line 149
    .line 150
    move-result-object v8

    .line 151
    :goto_4
    invoke-interface {v8}, Ljava/util/Iterator;->hasNext()Z

    .line 152
    .line 153
    .line 154
    move-result v9

    .line 155
    if-eqz v9, :cond_8

    .line 156
    .line 157
    invoke-interface {v8}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 158
    .line 159
    .line 160
    move-result-object v9

    .line 161
    check-cast v9, Lwhi;

    .line 162
    .line 163
    iget-object v9, v9, Lwhi;->b:Ljava/lang/String;

    .line 164
    .line 165
    invoke-static {v9}, Lwia;->d(Ljava/lang/String;)Z

    .line 166
    .line 167
    .line 168
    move-result v10

    .line 169
    if-nez v10, :cond_7

    .line 170
    .line 171
    invoke-interface {v6, v9}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 172
    .line 173
    .line 174
    :cond_7
    goto :goto_4

    .line 175
    :cond_8
    invoke-interface {v5}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 176
    .line 177
    .line 178
    move-result-object v5

    .line 179
    :goto_5
    invoke-interface {v5}, Ljava/util/Iterator;->hasNext()Z

    .line 180
    .line 181
    .line 182
    move-result v8

    .line 183
    if-eqz v8, :cond_a

    .line 184
    .line 185
    invoke-interface {v5}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 186
    .line 187
    .line 188
    move-result-object v8

    .line 189
    check-cast v8, Ljava/lang/String;

    .line 190
    .line 191
    invoke-static {v8}, Lwia;->d(Ljava/lang/String;)Z

    .line 192
    .line 193
    .line 194
    move-result v9

    .line 195
    if-nez v9, :cond_9

    .line 196
    .line 197
    invoke-interface {v6, v8}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 198
    .line 199
    .line 200
    :cond_9
    goto :goto_5

    .line 201
    :cond_a
    new-instance v5, Ljava/util/HashSet;

    .line 202
    .line 203
    invoke-interface {v7}, Ljava/util/Set;->size()I

    .line 204
    .line 205
    .line 206
    move-result v8

    .line 207
    invoke-direct {v5, v8}, Ljava/util/HashSet;-><init>(I)V

    .line 208
    .line 209
    .line 210
    invoke-interface {v7}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 211
    .line 212
    .line 213
    move-result-object v7

    .line 214
    :goto_6
    invoke-interface {v7}, Ljava/util/Iterator;->hasNext()Z

    .line 215
    .line 216
    .line 217
    move-result v8

    .line 218
    if-eqz v8, :cond_d

    .line 219
    .line 220
    invoke-interface {v7}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 221
    .line 222
    .line 223
    move-result-object v8

    .line 224
    check-cast v8, Lwhi;

    .line 225
    .line 226
    iget-object v9, v8, Lwhi;->b:Ljava/lang/String;

    .line 227
    .line 228
    sget v10, Lwia;->a:I

    .line 229
    .line 230
    const-string v10, "config."

    .line 231
    .line 232
    invoke-virtual {v9, v10}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 233
    .line 234
    .line 235
    move-result v10

    .line 236
    if-nez v10, :cond_b

    .line 237
    .line 238
    invoke-static {v9}, Lwia;->a(Ljava/lang/String;)Ljava/lang/String;

    .line 239
    .line 240
    .line 241
    move-result-object v9

    .line 242
    invoke-interface {v6, v9}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 243
    .line 244
    .line 245
    move-result v9

    .line 246
    if-eqz v9, :cond_c

    .line 247
    .line 248
    :cond_b
    invoke-interface {v5, v8}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 249
    .line 250
    .line 251
    :cond_c
    goto :goto_6

    .line 252
    :cond_d
    new-instance v6, Lwhg;

    .line 253
    .line 254
    invoke-direct {v6, v2}, Lwhg;-><init>(Lwgz;)V

    .line 255
    .line 256
    .line 257
    sget v7, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 258
    .line 259
    const/16 v8, 0x1a

    .line 260
    .line 261
    const/4 v9, 0x2

    .line 262
    const/4 v10, 0x3

    .line 263
    if-eq v7, v8, :cond_f

    .line 264
    .line 265
    const/16 v8, 0x1b

    .line 266
    .line 267
    if-ne v7, v8, :cond_e

    .line 268
    .line 269
    sget v7, Landroid/os/Build$VERSION;->PREVIEW_SDK_INT:I

    .line 270
    .line 271
    if-nez v7, :cond_e

    .line 272
    .line 273
    new-instance v7, Lwhn;

    .line 274
    .line 275
    invoke-direct {v7, v9}, Lwhn;-><init>(I)V

    .line 276
    .line 277
    .line 278
    goto :goto_7

    .line 279
    :cond_e
    new-instance v7, Lwhn;

    .line 280
    .line 281
    invoke-direct {v7, v10}, Lwhn;-><init>(I)V

    .line 282
    .line 283
    .line 284
    goto :goto_7

    .line 285
    :cond_f
    new-instance v7, Lwhn;

    .line 286
    .line 287
    invoke-direct {v7, v4}, Lwhn;-><init>(I)V

    .line 288
    .line 289
    .line 290
    :goto_7
    invoke-virtual/range {p1 .. p1}, Landroid/content/Context;->getClassLoader()Ljava/lang/ClassLoader;

    .line 291
    .line 292
    .line 293
    move-result-object v8

    .line 294
    if-eqz v0, :cond_1b

    .line 295
    .line 296
    iget-object v12, v6, Lwhg;->a:Lwgz;

    .line 297
    .line 298
    invoke-virtual {v12}, Lwgz;->i()Ljava/util/Set;

    .line 299
    .line 300
    .line 301
    move-result-object v13

    .line 302
    new-instance v14, Ljava/util/ArrayList;

    .line 303
    .line 304
    invoke-direct {v14}, Ljava/util/ArrayList;-><init>()V

    .line 305
    .line 306
    .line 307
    invoke-virtual {v12}, Lwgz;->b()Ljava/io/File;

    .line 308
    .line 309
    .line 310
    move-result-object v15

    .line 311
    invoke-virtual {v15}, Ljava/io/File;->listFiles()[Ljava/io/File;

    .line 312
    .line 313
    .line 314
    move-result-object v15

    .line 315
    move/from16 v16, v4

    .line 316
    .line 317
    move/from16 v17, v9

    .line 318
    .line 319
    if-eqz v15, :cond_11

    .line 320
    .line 321
    :goto_8
    array-length v9, v15

    .line 322
    if-ge v4, v9, :cond_11

    .line 323
    .line 324
    aget-object v9, v15, v4

    .line 325
    .line 326
    invoke-virtual {v9}, Ljava/io/File;->isDirectory()Z

    .line 327
    .line 328
    .line 329
    move-result v18

    .line 330
    if-eqz v18, :cond_10

    .line 331
    .line 332
    invoke-virtual {v9}, Ljava/io/File;->getName()Ljava/lang/String;

    .line 333
    .line 334
    .line 335
    move-result-object v9

    .line 336
    invoke-interface {v14, v9}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 337
    .line 338
    .line 339
    :cond_10
    add-int/lit8 v4, v4, 0x1

    .line 340
    .line 341
    goto :goto_8

    .line 342
    :cond_11
    invoke-interface {v14}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 343
    .line 344
    .line 345
    move-result-object v4

    .line 346
    :goto_9
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 347
    .line 348
    .line 349
    move-result v9

    .line 350
    if-eqz v9, :cond_14

    .line 351
    .line 352
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 353
    .line 354
    .line 355
    move-result-object v9

    .line 356
    check-cast v9, Ljava/lang/String;

    .line 357
    .line 358
    invoke-interface {v13}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 359
    .line 360
    .line 361
    move-result-object v14

    .line 362
    :goto_a
    invoke-interface {v14}, Ljava/util/Iterator;->hasNext()Z

    .line 363
    .line 364
    .line 365
    move-result v15

    .line 366
    if-eqz v15, :cond_12

    .line 367
    .line 368
    invoke-interface {v14}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 369
    .line 370
    .line 371
    move-result-object v15

    .line 372
    check-cast v15, Lwhi;

    .line 373
    .line 374
    iget-object v15, v15, Lwhi;->b:Ljava/lang/String;

    .line 375
    .line 376
    invoke-virtual {v15, v9}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 377
    .line 378
    .line 379
    move-result v15

    .line 380
    if-nez v15, :cond_13

    .line 381
    .line 382
    goto :goto_a

    .line 383
    :cond_12
    new-array v14, v3, [Ljava/lang/Object;

    .line 384
    .line 385
    aput-object v9, v14, v16

    .line 386
    .line 387
    const-string v15, "NativeLibraryExtractor: extracted split \'%s\' has no corresponding split; deleting"

    .line 388
    .line 389
    invoke-static {v15, v14}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 390
    .line 391
    .line 392
    move-result-object v14

    .line 393
    const-string v15, "SplitCompat"

    .line 394
    .line 395
    invoke-static {v15, v14}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 396
    .line 397
    .line 398
    invoke-virtual {v12, v9}, Lwgz;->c(Ljava/lang/String;)Ljava/io/File;

    .line 399
    .line 400
    .line 401
    move-result-object v9

    .line 402
    invoke-static {v9}, Lwgz;->k(Ljava/io/File;)V

    .line 403
    .line 404
    .line 405
    :cond_13
    goto :goto_9

    .line 406
    :cond_14
    new-instance v4, Ljava/util/HashSet;

    .line 407
    .line 408
    invoke-direct {v4}, Ljava/util/HashSet;-><init>()V

    .line 409
    .line 410
    .line 411
    invoke-interface {v13}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 412
    .line 413
    .line 414
    move-result-object v9

    .line 415
    :goto_b
    invoke-interface {v9}, Ljava/util/Iterator;->hasNext()Z

    .line 416
    .line 417
    .line 418
    move-result v13

    .line 419
    if-eqz v13, :cond_1a

    .line 420
    .line 421
    invoke-interface {v9}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 422
    .line 423
    .line 424
    move-result-object v13

    .line 425
    check-cast v13, Lwhi;

    .line 426
    .line 427
    new-instance v14, Ljava/util/HashSet;

    .line 428
    .line 429
    invoke-direct {v14}, Ljava/util/HashSet;-><init>()V

    .line 430
    .line 431
    .line 432
    new-instance v15, Lwhc;

    .line 433
    .line 434
    invoke-direct {v15, v6, v14, v13}, Lwhc;-><init>(Lwhg;Ljava/util/Set;Lwhi;)V

    .line 435
    .line 436
    .line 437
    invoke-static {v13, v15}, Lwhg;->a(Lwhi;Lwhe;)V

    .line 438
    .line 439
    .line 440
    iget-object v15, v13, Lwhi;->b:Ljava/lang/String;

    .line 441
    .line 442
    new-instance v11, Ljava/util/HashSet;

    .line 443
    .line 444
    invoke-direct {v11}, Ljava/util/HashSet;-><init>()V

    .line 445
    .line 446
    .line 447
    invoke-virtual {v12, v15}, Lwgz;->c(Ljava/lang/String;)Ljava/io/File;

    .line 448
    .line 449
    .line 450
    move-result-object v19

    .line 451
    move/from16 v20, v3

    .line 452
    .line 453
    invoke-virtual/range {v19 .. v19}, Ljava/io/File;->listFiles()[Ljava/io/File;

    .line 454
    .line 455
    .line 456
    move-result-object v3

    .line 457
    move-object/from16 v21, v2

    .line 458
    .line 459
    if-eqz v3, :cond_16

    .line 460
    .line 461
    move/from16 v10, v16

    .line 462
    .line 463
    :goto_c
    array-length v2, v3

    .line 464
    if-ge v10, v2, :cond_16

    .line 465
    .line 466
    aget-object v2, v3, v10

    .line 467
    .line 468
    invoke-virtual {v2}, Ljava/io/File;->isFile()Z

    .line 469
    .line 470
    .line 471
    move-result v22

    .line 472
    if-eqz v22, :cond_15

    .line 473
    .line 474
    invoke-interface {v11, v2}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 475
    .line 476
    .line 477
    :cond_15
    add-int/lit8 v10, v10, 0x1

    .line 478
    .line 479
    goto :goto_c

    .line 480
    :cond_16
    invoke-interface {v11}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 481
    .line 482
    .line 483
    move-result-object v2

    .line 484
    :goto_d
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 485
    .line 486
    .line 487
    move-result v3

    .line 488
    if-eqz v3, :cond_19

    .line 489
    .line 490
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 491
    .line 492
    .line 493
    move-result-object v3

    .line 494
    check-cast v3, Ljava/io/File;

    .line 495
    .line 496
    invoke-interface {v14, v3}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 497
    .line 498
    .line 499
    move-result v10

    .line 500
    if-nez v10, :cond_18

    .line 501
    .line 502
    invoke-virtual {v3}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 503
    .line 504
    .line 505
    move-result-object v10

    .line 506
    iget-object v11, v13, Lwhi;->a:Ljava/io/File;

    .line 507
    .line 508
    invoke-virtual {v11}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 509
    .line 510
    .line 511
    move-result-object v11

    .line 512
    move-object/from16 v22, v2

    .line 513
    .line 514
    move-object/from16 v19, v3

    .line 515
    .line 516
    const/4 v2, 0x3

    .line 517
    new-array v3, v2, [Ljava/lang/Object;

    .line 518
    .line 519
    aput-object v10, v3, v16

    .line 520
    .line 521
    aput-object v15, v3, v20

    .line 522
    .line 523
    aput-object v11, v3, v17

    .line 524
    .line 525
    const-string v10, "NativeLibraryExtractor: file \'%s\' found in split \'%s\' that is not in the split file \'%s\'; removing"

    .line 526
    .line 527
    invoke-static {v10, v3}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 528
    .line 529
    .line 530
    move-result-object v3

    .line 531
    const-string v10, "SplitCompat"

    .line 532
    .line 533
    invoke-static {v10, v3}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 534
    .line 535
    .line 536
    invoke-virtual/range {v19 .. v19}, Ljava/io/File;->getParentFile()Ljava/io/File;

    .line 537
    .line 538
    .line 539
    move-result-object v3

    .line 540
    invoke-virtual {v3}, Ljava/io/File;->getParentFile()Ljava/io/File;

    .line 541
    .line 542
    .line 543
    move-result-object v3

    .line 544
    invoke-virtual {v12}, Lwgz;->b()Ljava/io/File;

    .line 545
    .line 546
    .line 547
    move-result-object v10

    .line 548
    invoke-virtual {v3, v10}, Ljava/io/File;->equals(Ljava/lang/Object;)Z

    .line 549
    .line 550
    .line 551
    move-result v3

    .line 552
    if-eqz v3, :cond_17

    .line 553
    .line 554
    invoke-static/range {v19 .. v19}, Lwgz;->k(Ljava/io/File;)V

    .line 555
    .line 556
    .line 557
    goto :goto_e

    .line 558
    :cond_17
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 559
    .line 560
    const-string v2, "File to remove is not a native library"

    .line 561
    .line 562
    invoke-direct {v0, v2}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 563
    .line 564
    .line 565
    throw v0

    .line 566
    :cond_18
    move-object/from16 v22, v2

    .line 567
    .line 568
    :goto_e
    move-object/from16 v2, v22

    .line 569
    .line 570
    goto :goto_d

    .line 571
    :cond_19
    invoke-interface {v4, v14}, Ljava/util/Set;->addAll(Ljava/util/Collection;)Z

    .line 572
    .line 573
    .line 574
    move/from16 v3, v20

    .line 575
    .line 576
    move-object/from16 v2, v21

    .line 577
    .line 578
    goto/16 :goto_b

    .line 579
    .line 580
    :cond_1a
    move-object/from16 v21, v2

    .line 581
    .line 582
    invoke-interface {v7, v8, v4}, Lwhl;->a(Ljava/lang/ClassLoader;Ljava/util/Set;)V

    .line 583
    .line 584
    .line 585
    goto :goto_11

    .line 586
    :cond_1b
    move-object/from16 v21, v2

    .line 587
    .line 588
    move/from16 v20, v3

    .line 589
    .line 590
    invoke-interface {v5}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 591
    .line 592
    .line 593
    move-result-object v2

    .line 594
    :goto_f
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 595
    .line 596
    .line 597
    move-result v3

    .line 598
    if-eqz v3, :cond_1e

    .line 599
    .line 600
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 601
    .line 602
    .line 603
    move-result-object v3

    .line 604
    check-cast v3, Lwhi;

    .line 605
    .line 606
    new-instance v4, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 607
    .line 608
    move/from16 v9, v20

    .line 609
    .line 610
    invoke-direct {v4, v9}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>(Z)V

    .line 611
    .line 612
    .line 613
    new-instance v9, Ljava/util/HashSet;

    .line 614
    .line 615
    invoke-direct {v9}, Ljava/util/HashSet;-><init>()V

    .line 616
    .line 617
    .line 618
    new-instance v10, Lwhb;

    .line 619
    .line 620
    invoke-direct {v10, v6, v3, v9, v4}, Lwhb;-><init>(Lwhg;Lwhi;Ljava/util/Set;Ljava/util/concurrent/atomic/AtomicBoolean;)V

    .line 621
    .line 622
    .line 623
    invoke-static {v3, v10}, Lwhg;->a(Lwhi;Lwhe;)V

    .line 624
    .line 625
    .line 626
    invoke-virtual {v4}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 627
    .line 628
    .line 629
    move-result v3

    .line 630
    const/4 v4, 0x1

    .line 631
    if-eq v4, v3, :cond_1c

    .line 632
    .line 633
    const/4 v9, 0x0

    .line 634
    :cond_1c
    if-nez v9, :cond_1d

    .line 635
    .line 636
    invoke-interface {v2}, Ljava/util/Iterator;->remove()V

    .line 637
    .line 638
    .line 639
    goto :goto_10

    .line 640
    :cond_1d
    invoke-interface {v7, v8, v9}, Lwhl;->a(Ljava/lang/ClassLoader;Ljava/util/Set;)V

    .line 641
    .line 642
    .line 643
    :goto_10
    const/16 v20, 0x1

    .line 644
    .line 645
    goto :goto_f

    .line 646
    :cond_1e
    :goto_11
    new-instance v2, Ljava/util/HashSet;

    .line 647
    .line 648
    invoke-direct {v2}, Ljava/util/HashSet;-><init>()V

    .line 649
    .line 650
    .line 651
    invoke-interface {v5}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 652
    .line 653
    .line 654
    move-result-object v3

    .line 655
    :goto_12
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 656
    .line 657
    .line 658
    move-result v4

    .line 659
    if-eqz v4, :cond_21

    .line 660
    .line 661
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 662
    .line 663
    .line 664
    move-result-object v4

    .line 665
    check-cast v4, Lwhi;
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 666
    .line 667
    :try_start_3
    new-instance v6, Ljava/util/zip/ZipFile;

    .line 668
    .line 669
    iget-object v9, v4, Lwhi;->a:Ljava/io/File;

    .line 670
    .line 671
    invoke-direct {v6, v9}, Ljava/util/zip/ZipFile;-><init>(Ljava/io/File;)V
    :try_end_3
    .catch Ljava/io/IOException; {:try_start_3 .. :try_end_3} :catch_1
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 672
    .line 673
    .line 674
    :try_start_4
    const-string v10, "classes.dex"

    .line 675
    .line 676
    invoke-virtual {v6, v10}, Ljava/util/zip/ZipFile;->getEntry(Ljava/lang/String;)Ljava/util/zip/ZipEntry;

    .line 677
    .line 678
    .line 679
    move-result-object v10

    .line 680
    invoke-virtual {v6}, Ljava/util/zip/ZipFile;->close()V
    :try_end_4
    .catch Ljava/io/IOException; {:try_start_4 .. :try_end_4} :catch_0
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 681
    .line 682
    .line 683
    if-eqz v10, :cond_1f

    .line 684
    .line 685
    :try_start_5
    iget-object v4, v4, Lwhi;->b:Ljava/lang/String;

    .line 686
    .line 687
    new-instance v6, Ljava/io/File;

    .line 688
    .line 689
    invoke-virtual/range {v21 .. v21}, Lwgz;->g()Ljava/io/File;

    .line 690
    .line 691
    .line 692
    move-result-object v10

    .line 693
    const-string v11, "dex"

    .line 694
    .line 695
    invoke-direct {v6, v10, v11}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 696
    .line 697
    .line 698
    invoke-static {v6}, Lwgz;->n(Ljava/io/File;)V

    .line 699
    .line 700
    .line 701
    invoke-static {v6, v4}, Lwgz;->a(Ljava/io/File;Ljava/lang/String;)Ljava/io/File;

    .line 702
    .line 703
    .line 704
    move-result-object v4

    .line 705
    invoke-static {v4}, Lwgz;->n(Ljava/io/File;)V

    .line 706
    .line 707
    .line 708
    invoke-interface {v7, v8, v4, v9, v0}, Lwhl;->b(Ljava/lang/ClassLoader;Ljava/io/File;Ljava/io/File;Z)Z

    .line 709
    .line 710
    .line 711
    move-result v4

    .line 712
    if-nez v4, :cond_1f

    .line 713
    .line 714
    invoke-virtual {v9}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 715
    .line 716
    .line 717
    move-result-object v4

    .line 718
    const-string v6, "split was not installed "

    .line 719
    .line 720
    invoke-virtual {v6, v4}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 721
    .line 722
    .line 723
    move-result-object v4

    .line 724
    const-string v6, "SplitCompat"

    .line 725
    .line 726
    invoke-static {v6, v4}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 727
    .line 728
    .line 729
    goto :goto_13

    .line 730
    :cond_1f
    invoke-interface {v2, v9}, Ljava/util/Set;->add(Ljava/lang/Object;)Z
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_1

    .line 731
    .line 732
    .line 733
    :goto_13
    goto :goto_12

    .line 734
    :catch_0
    move-exception v0

    .line 735
    move-object v11, v6

    .line 736
    goto :goto_14

    .line 737
    :catch_1
    move-exception v0

    .line 738
    const/4 v11, 0x0

    .line 739
    :goto_14
    move-object v2, v0

    .line 740
    if-eqz v11, :cond_20

    .line 741
    .line 742
    :try_start_6
    invoke-virtual {v11}, Ljava/util/zip/ZipFile;->close()V
    :try_end_6
    .catch Ljava/io/IOException; {:try_start_6 .. :try_end_6} :catch_2
    .catchall {:try_start_6 .. :try_end_6} :catchall_1

    .line 743
    .line 744
    .line 745
    goto :goto_15

    .line 746
    :catch_2
    move-exception v0

    .line 747
    :try_start_7
    invoke-virtual {v2, v0}, Ljava/io/IOException;->addSuppressed(Ljava/lang/Throwable;)V

    .line 748
    .line 749
    .line 750
    :cond_20
    :goto_15
    throw v2

    .line 751
    :cond_21
    iget-object v0, v1, Lwhh;->e:Lvxw;

    .line 752
    .line 753
    move-object/from16 v3, p1

    .line 754
    .line 755
    invoke-virtual {v0, v3, v2}, Lvxw;->k(Landroid/content/Context;Ljava/util/Set;)V

    .line 756
    .line 757
    .line 758
    new-instance v0, Ljava/util/HashSet;

    .line 759
    .line 760
    invoke-direct {v0}, Ljava/util/HashSet;-><init>()V

    .line 761
    .line 762
    .line 763
    invoke-interface {v5}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 764
    .line 765
    .line 766
    move-result-object v3

    .line 767
    :goto_16
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 768
    .line 769
    .line 770
    move-result v4

    .line 771
    if-eqz v4, :cond_23

    .line 772
    .line 773
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 774
    .line 775
    .line 776
    move-result-object v4

    .line 777
    check-cast v4, Lwhi;

    .line 778
    .line 779
    iget-object v5, v4, Lwhi;->a:Ljava/io/File;

    .line 780
    .line 781
    invoke-interface {v2, v5}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 782
    .line 783
    .line 784
    move-result v5

    .line 785
    if-eqz v5, :cond_22

    .line 786
    .line 787
    iget-object v4, v4, Lwhi;->b:Ljava/lang/String;

    .line 788
    .line 789
    invoke-interface {v0, v4}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 790
    .line 791
    .line 792
    goto :goto_17

    .line 793
    :cond_22
    iget-object v4, v4, Lwhi;->b:Ljava/lang/String;

    .line 794
    .line 795
    :goto_17
    goto :goto_16

    .line 796
    :cond_23
    iget-object v2, v1, Lwhh;->c:Ljava/util/Set;

    .line 797
    .line 798
    monitor-enter v2
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_1

    .line 799
    :try_start_8
    invoke-interface {v2, v0}, Ljava/util/Set;->addAll(Ljava/util/Collection;)Z

    .line 800
    .line 801
    .line 802
    monitor-exit v2
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_0

    .line 803
    monitor-exit p0

    .line 804
    return-void

    .line 805
    :goto_18
    :try_start_9
    monitor-exit v2
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_0

    .line 806
    :try_start_a
    throw v0

    .line 807
    :catchall_0
    move-exception v0

    .line 808
    goto :goto_18

    .line 809
    :catch_3
    move-exception v0

    .line 810
    move/from16 v16, v4

    .line 811
    .line 812
    new-instance v3, Ljava/io/IOException;

    .line 813
    .line 814
    const/4 v4, 0x1

    .line 815
    new-array v4, v4, [Ljava/lang/Object;

    .line 816
    .line 817
    aput-object v2, v4, v16

    .line 818
    .line 819
    const-string v2, "Cannot load data for application \'%s\'"

    .line 820
    .line 821
    invoke-static {v2, v4}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 822
    .line 823
    .line 824
    move-result-object v2

    .line 825
    invoke-direct {v3, v2, v0}, Ljava/io/IOException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 826
    .line 827
    .line 828
    throw v3

    .line 829
    :goto_19
    monitor-exit p0
    :try_end_a
    .catchall {:try_start_a .. :try_end_a} :catchall_1

    .line 830
    throw v0

    .line 831
    :catchall_1
    move-exception v0

    .line 832
    goto :goto_19
.end method


# virtual methods
.method public final a(Ljava/util/Set;)V
    .locals 2

    .line 1
    invoke-interface {p1}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    check-cast v0, Ljava/lang/String;

    .line 16
    .line 17
    iget-object v1, p0, Lwhh;->b:Lwgz;

    .line 18
    .line 19
    invoke-virtual {v1, v0}, Lwgz;->f(Ljava/lang/String;)Ljava/io/File;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    invoke-static {v0}, Lwgz;->k(Ljava/io/File;)V

    .line 24
    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_0
    iget-object p0, p0, Lwhh;->d:Lwin;

    .line 28
    .line 29
    const-class p1, Lwin;

    .line 30
    .line 31
    monitor-enter p1

    .line 32
    :try_start_0
    invoke-virtual {p0}, Lwin;->a()Landroid/content/SharedPreferences;

    .line 33
    .line 34
    .line 35
    move-result-object p0

    .line 36
    invoke-interface {p0}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    const-string v0, "modules_to_uninstall_if_emulated"

    .line 41
    .line 42
    new-instance v1, Ljava/util/HashSet;

    .line 43
    .line 44
    invoke-direct {v1}, Ljava/util/HashSet;-><init>()V

    .line 45
    .line 46
    .line 47
    invoke-interface {p0, v0, v1}, Landroid/content/SharedPreferences$Editor;->putStringSet(Ljava/lang/String;Ljava/util/Set;)Landroid/content/SharedPreferences$Editor;

    .line 48
    .line 49
    .line 50
    move-result-object p0

    .line 51
    invoke-interface {p0}, Landroid/content/SharedPreferences$Editor;->apply()V

    .line 52
    .line 53
    .line 54
    monitor-exit p1

    .line 55
    return-void

    .line 56
    :goto_1
    monitor-exit p1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 57
    throw p0

    .line 58
    :catchall_0
    move-exception p0

    .line 59
    goto :goto_1
.end method
