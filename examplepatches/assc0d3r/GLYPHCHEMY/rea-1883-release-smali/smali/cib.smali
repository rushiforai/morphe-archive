.class public final Lcib;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public a:Lcid;

.field public final b:Ljava/util/List;

.field public c:Ljava/util/concurrent/Executor;

.field public d:Ljava/util/concurrent/Executor;

.field public e:Lclc;

.field public f:Z

.field public g:Lcic;

.field public h:Ljava/io/File;

.field public i:Ljava/util/concurrent/Callable;

.field public j:Lacwc;

.field private final k:Laczr;

.field private final l:Landroid/content/Context;

.field private final m:Ljava/lang/String;

.field private final n:Ljava/util/List;

.field private final o:Ljava/util/Set;

.field private final p:Ljava/util/Set;

.field private final q:Ljava/util/List;

.field private r:Z

.field private s:Z

.field private t:Z

.field private final u:Llut;


# direct methods
.method public constructor <init>(Landroid/content/Context;Ljava/lang/Class;Ljava/lang/String;)V
    .locals 2

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    const-string v0, "context"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    new-instance v0, Ljava/util/ArrayList;

    .line 12
    .line 13
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 14
    .line 15
    .line 16
    iput-object v0, p0, Lcib;->n:Ljava/util/List;

    .line 17
    .line 18
    new-instance v0, Ljava/util/ArrayList;

    .line 19
    .line 20
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 21
    .line 22
    .line 23
    iput-object v0, p0, Lcib;->b:Ljava/util/List;

    .line 24
    .line 25
    sget-object v0, Lcic;->a:Lcic;

    .line 26
    .line 27
    iput-object v0, p0, Lcib;->g:Lcic;

    .line 28
    .line 29
    new-instance v0, Llut;

    .line 30
    .line 31
    const/4 v1, 0x0

    .line 32
    invoke-direct {v0, v1, v1}, Llut;-><init>([B[B)V

    .line 33
    .line 34
    .line 35
    iput-object v0, p0, Lcib;->u:Llut;

    .line 36
    .line 37
    new-instance v0, Ljava/util/LinkedHashSet;

    .line 38
    .line 39
    invoke-direct {v0}, Ljava/util/LinkedHashSet;-><init>()V

    .line 40
    .line 41
    .line 42
    iput-object v0, p0, Lcib;->o:Ljava/util/Set;

    .line 43
    .line 44
    new-instance v0, Ljava/util/LinkedHashSet;

    .line 45
    .line 46
    invoke-direct {v0}, Ljava/util/LinkedHashSet;-><init>()V

    .line 47
    .line 48
    .line 49
    iput-object v0, p0, Lcib;->p:Ljava/util/Set;

    .line 50
    .line 51
    new-instance v0, Ljava/util/ArrayList;

    .line 52
    .line 53
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 54
    .line 55
    .line 56
    iput-object v0, p0, Lcib;->q:Ljava/util/List;

    .line 57
    .line 58
    const/4 v0, 0x1

    .line 59
    iput-boolean v0, p0, Lcib;->r:Z

    .line 60
    .line 61
    sget v0, Lacyy;->a:I

    .line 62
    .line 63
    new-instance v0, Lacyj;

    .line 64
    .line 65
    invoke-direct {v0, p2}, Lacyj;-><init>(Ljava/lang/Class;)V

    .line 66
    .line 67
    .line 68
    iput-object v0, p0, Lcib;->k:Laczr;

    .line 69
    .line 70
    iput-object p1, p0, Lcib;->l:Landroid/content/Context;

    .line 71
    .line 72
    iput-object p3, p0, Lcib;->m:Ljava/lang/String;

    .line 73
    .line 74
    return-void
.end method


# virtual methods
.method public final a()Lcig;
    .locals 24

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget-object v1, v0, Lcib;->c:Ljava/util/concurrent/Executor;

    .line 4
    .line 5
    iget-object v2, v0, Lcib;->d:Ljava/util/concurrent/Executor;

    .line 6
    .line 7
    if-nez v1, :cond_1

    .line 8
    .line 9
    if-nez v2, :cond_0

    .line 10
    .line 11
    sget-object v1, Log;->a:Ljava/util/concurrent/Executor;

    .line 12
    .line 13
    iput-object v1, v0, Lcib;->d:Ljava/util/concurrent/Executor;

    .line 14
    .line 15
    iput-object v1, v0, Lcib;->c:Ljava/util/concurrent/Executor;

    .line 16
    .line 17
    goto :goto_0

    .line 18
    :cond_0
    iput-object v2, v0, Lcib;->c:Ljava/util/concurrent/Executor;

    .line 19
    .line 20
    goto :goto_0

    .line 21
    :cond_1
    if-nez v2, :cond_2

    .line 22
    .line 23
    iput-object v1, v0, Lcib;->d:Ljava/util/concurrent/Executor;

    .line 24
    .line 25
    :cond_2
    :goto_0
    iget-object v1, v0, Lcib;->p:Ljava/util/Set;

    .line 26
    .line 27
    iget-object v14, v0, Lcib;->o:Ljava/util/Set;

    .line 28
    .line 29
    invoke-interface {v1}, Ljava/util/Collection;->isEmpty()Z

    .line 30
    .line 31
    .line 32
    move-result v2

    .line 33
    if-nez v2, :cond_4

    .line 34
    .line 35
    invoke-interface {v1}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 36
    .line 37
    .line 38
    move-result-object v1

    .line 39
    :goto_1
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 40
    .line 41
    .line 42
    move-result v2

    .line 43
    if-eqz v2, :cond_4

    .line 44
    .line 45
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 46
    .line 47
    .line 48
    move-result-object v2

    .line 49
    check-cast v2, Ljava/lang/Number;

    .line 50
    .line 51
    invoke-virtual {v2}, Ljava/lang/Number;->intValue()I

    .line 52
    .line 53
    .line 54
    move-result v2

    .line 55
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 56
    .line 57
    .line 58
    move-result-object v3

    .line 59
    invoke-interface {v14, v3}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 60
    .line 61
    .line 62
    move-result v3

    .line 63
    if-nez v3, :cond_3

    .line 64
    .line 65
    goto :goto_1

    .line 66
    :cond_3
    const-string v0, "Inconsistency detected. A Migration was supplied to addMigration() that has a start or end version equal to a start version supplied to fallbackToDestructiveMigrationFrom(). Start version is: "

    .line 67
    .line 68
    invoke-static {v2, v0}, La;->cd(ILjava/lang/String;)Ljava/lang/String;

    .line 69
    .line 70
    .line 71
    move-result-object v0

    .line 72
    new-instance v1, Ljava/lang/IllegalArgumentException;

    .line 73
    .line 74
    invoke-direct {v1, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 75
    .line 76
    .line 77
    throw v1

    .line 78
    :cond_4
    iget-object v1, v0, Lcib;->e:Lclc;

    .line 79
    .line 80
    if-nez v1, :cond_5

    .line 81
    .line 82
    new-instance v1, Lcln;

    .line 83
    .line 84
    invoke-direct {v1}, Ljava/lang/Object;-><init>()V

    .line 85
    .line 86
    .line 87
    :cond_5
    iget-object v2, v0, Lcib;->h:Ljava/io/File;

    .line 88
    .line 89
    const/16 v22, 0x0

    .line 90
    .line 91
    const/4 v3, 0x1

    .line 92
    if-nez v2, :cond_6

    .line 93
    .line 94
    move/from16 v4, v22

    .line 95
    .line 96
    goto :goto_2

    .line 97
    :cond_6
    move v4, v3

    .line 98
    :goto_2
    if-nez v2, :cond_7

    .line 99
    .line 100
    iget-object v5, v0, Lcib;->i:Ljava/util/concurrent/Callable;

    .line 101
    .line 102
    if-nez v5, :cond_7

    .line 103
    .line 104
    move-object v5, v1

    .line 105
    goto :goto_4

    .line 106
    :cond_7
    iget-object v5, v0, Lcib;->m:Ljava/lang/String;

    .line 107
    .line 108
    if-eqz v5, :cond_38

    .line 109
    .line 110
    iget-object v5, v0, Lcib;->i:Ljava/util/concurrent/Callable;

    .line 111
    .line 112
    if-nez v5, :cond_8

    .line 113
    .line 114
    move/from16 v6, v22

    .line 115
    .line 116
    goto :goto_3

    .line 117
    :cond_8
    move v6, v3

    .line 118
    :goto_3
    add-int/2addr v4, v6

    .line 119
    if-ne v4, v3, :cond_37

    .line 120
    .line 121
    new-instance v4, Lcjw;

    .line 122
    .line 123
    invoke-direct {v4, v2, v5, v1}, Lcjw;-><init>(Ljava/io/File;Ljava/util/concurrent/Callable;Lclc;)V

    .line 124
    .line 125
    .line 126
    move-object v5, v4

    .line 127
    :goto_4
    iget-object v3, v0, Lcib;->l:Landroid/content/Context;

    .line 128
    .line 129
    iget-object v4, v0, Lcib;->m:Ljava/lang/String;

    .line 130
    .line 131
    iget-object v6, v0, Lcib;->u:Llut;

    .line 132
    .line 133
    iget-object v7, v0, Lcib;->n:Ljava/util/List;

    .line 134
    .line 135
    new-instance v2, Lchi;

    .line 136
    .line 137
    iget-boolean v8, v0, Lcib;->f:Z

    .line 138
    .line 139
    iget-object v9, v0, Lcib;->g:Lcic;

    .line 140
    .line 141
    if-nez v3, :cond_9

    .line 142
    .line 143
    const-string v10, "context"

    .line 144
    .line 145
    invoke-static {v10}, Lacyo;->i(Ljava/lang/String;)V

    .line 146
    .line 147
    .line 148
    :cond_9
    sget-object v10, Lcic;->a:Lcic;

    .line 149
    .line 150
    const/4 v11, 0x0

    .line 151
    if-ne v9, v10, :cond_c

    .line 152
    .line 153
    const-string v9, "activity"

    .line 154
    .line 155
    invoke-virtual {v3, v9}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    .line 156
    .line 157
    .line 158
    move-result-object v9

    .line 159
    instance-of v10, v9, Landroid/app/ActivityManager;

    .line 160
    .line 161
    if-eqz v10, :cond_a

    .line 162
    .line 163
    check-cast v9, Landroid/app/ActivityManager;

    .line 164
    .line 165
    goto :goto_5

    .line 166
    :cond_a
    move-object v9, v11

    .line 167
    :goto_5
    if-eqz v9, :cond_b

    .line 168
    .line 169
    invoke-virtual {v9}, Landroid/app/ActivityManager;->isLowRamDevice()Z

    .line 170
    .line 171
    .line 172
    move-result v9

    .line 173
    if-nez v9, :cond_b

    .line 174
    .line 175
    sget-object v9, Lcic;->c:Lcic;

    .line 176
    .line 177
    goto :goto_6

    .line 178
    :cond_b
    sget-object v9, Lcic;->b:Lcic;

    .line 179
    .line 180
    :cond_c
    :goto_6
    iget-object v10, v0, Lcib;->c:Ljava/util/concurrent/Executor;

    .line 181
    .line 182
    const-string v12, "Required value was null."

    .line 183
    .line 184
    if-eqz v10, :cond_36

    .line 185
    .line 186
    iget-object v11, v0, Lcib;->d:Ljava/util/concurrent/Executor;

    .line 187
    .line 188
    if-eqz v11, :cond_35

    .line 189
    .line 190
    iget-boolean v12, v0, Lcib;->r:Z

    .line 191
    .line 192
    iget-boolean v13, v0, Lcib;->s:Z

    .line 193
    .line 194
    iget-object v15, v0, Lcib;->h:Ljava/io/File;

    .line 195
    .line 196
    iget-object v1, v0, Lcib;->i:Ljava/util/concurrent/Callable;

    .line 197
    .line 198
    move-object/from16 v18, v1

    .line 199
    .line 200
    iget-object v1, v0, Lcib;->a:Lcid;

    .line 201
    .line 202
    move-object/from16 v19, v1

    .line 203
    .line 204
    iget-object v1, v0, Lcib;->b:Ljava/util/List;

    .line 205
    .line 206
    move-object/from16 v20, v1

    .line 207
    .line 208
    iget-object v1, v0, Lcib;->q:Ljava/util/List;

    .line 209
    .line 210
    move-object/from16 v21, v1

    .line 211
    .line 212
    iget-boolean v1, v0, Lcib;->t:Z

    .line 213
    .line 214
    move/from16 v23, v1

    .line 215
    .line 216
    iget-object v1, v0, Lcib;->j:Lacwc;

    .line 217
    .line 218
    move-object/from16 v16, v18

    .line 219
    .line 220
    move-object/from16 v17, v19

    .line 221
    .line 222
    move-object/from16 v18, v20

    .line 223
    .line 224
    move-object/from16 v19, v21

    .line 225
    .line 226
    move/from16 v20, v23

    .line 227
    .line 228
    move-object/from16 v21, v1

    .line 229
    .line 230
    const/4 v1, 0x1

    .line 231
    invoke-direct/range {v2 .. v21}, Lchi;-><init>(Landroid/content/Context;Ljava/lang/String;Lclc;Llut;Ljava/util/List;ZLcic;Ljava/util/concurrent/Executor;Ljava/util/concurrent/Executor;ZZLjava/util/Set;Ljava/io/File;Ljava/util/concurrent/Callable;Lcid;Ljava/util/List;Ljava/util/List;ZLacwc;)V

    .line 232
    .line 233
    .line 234
    iput-boolean v1, v2, Lchi;->t:Z

    .line 235
    .line 236
    iget-object v0, v0, Lcib;->k:Laczr;

    .line 237
    .line 238
    check-cast v0, Lacyj;

    .line 239
    .line 240
    iget-object v0, v0, Lacyj;->b:Ljava/lang/Class;

    .line 241
    .line 242
    if-nez v0, :cond_d

    .line 243
    .line 244
    const-string v3, "null cannot be cast to non-null type java.lang.Class<T of kotlin.jvm.JvmClassMappingKt.<get-java>>"

    .line 245
    .line 246
    invoke-static {v3}, Lacyo;->h(Ljava/lang/String;)V

    .line 247
    .line 248
    .line 249
    :cond_d
    invoke-static {v0}, Lccz;->u(Ljava/lang/Class;)Ljava/lang/Object;

    .line 250
    .line 251
    .line 252
    move-result-object v0

    .line 253
    check-cast v0, Lcig;

    .line 254
    .line 255
    iget-boolean v3, v2, Lchi;->t:Z

    .line 256
    .line 257
    iput-boolean v3, v0, Lcig;->i:Z

    .line 258
    .line 259
    :try_start_0
    invoke-virtual {v0}, Lcig;->c()Lcik;

    .line 260
    .line 261
    .line 262
    move-result-object v11
    :try_end_0
    .catch Lactj; {:try_start_0 .. :try_end_0} :catch_0

    .line 263
    goto :goto_7

    .line 264
    :catch_0
    const/4 v11, 0x0

    .line 265
    :goto_7
    if-nez v11, :cond_e

    .line 266
    .line 267
    new-instance v3, Lchg;

    .line 268
    .line 269
    new-instance v4, Lpl;

    .line 270
    .line 271
    const/16 v5, 0x14

    .line 272
    .line 273
    invoke-direct {v4, v5}, Lpl;-><init>(I)V

    .line 274
    .line 275
    .line 276
    new-instance v5, Lrmt;

    .line 277
    .line 278
    const/4 v15, 0x0

    .line 279
    invoke-direct {v5, v0, v1, v15}, Lrmt;-><init>(Ljava/lang/Object;I[B)V

    .line 280
    .line 281
    .line 282
    invoke-direct {v3, v2, v4, v5}, Lchg;-><init>(Lchi;Lacxs;Lacxw;)V

    .line 283
    .line 284
    .line 285
    goto :goto_8

    .line 286
    :cond_e
    new-instance v3, Lchg;

    .line 287
    .line 288
    new-instance v4, Lcif;

    .line 289
    .line 290
    invoke-direct {v4, v0}, Lcif;-><init>(Ljava/lang/Object;)V

    .line 291
    .line 292
    .line 293
    check-cast v11, Lcij;

    .line 294
    .line 295
    invoke-direct {v3, v2, v11, v4}, Lchg;-><init>(Lchi;Lcij;Lacxw;)V

    .line 296
    .line 297
    .line 298
    :goto_8
    iput-object v3, v0, Lcig;->j:Lchg;

    .line 299
    .line 300
    invoke-virtual {v0}, Lcig;->a()Lchs;

    .line 301
    .line 302
    .line 303
    move-result-object v3

    .line 304
    iput-object v3, v0, Lcig;->e:Lchs;

    .line 305
    .line 306
    const-string v3, "<this>"

    .line 307
    .line 308
    if-nez v0, :cond_f

    .line 309
    .line 310
    invoke-static {v3}, Lacyo;->i(Ljava/lang/String;)V

    .line 311
    .line 312
    .line 313
    :cond_f
    new-instance v4, Ljava/util/LinkedHashMap;

    .line 314
    .line 315
    invoke-direct {v4}, Ljava/util/LinkedHashMap;-><init>()V

    .line 316
    .line 317
    .line 318
    iget-object v5, v2, Lchi;->p:Ljava/util/List;

    .line 319
    .line 320
    invoke-virtual {v0}, Lcig;->j()Ljava/util/Set;

    .line 321
    .line 322
    .line 323
    move-result-object v6

    .line 324
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 325
    .line 326
    .line 327
    move-result v7

    .line 328
    new-array v8, v7, [Z

    .line 329
    .line 330
    invoke-interface {v6}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 331
    .line 332
    .line 333
    move-result-object v6

    .line 334
    :goto_9
    invoke-interface {v6}, Ljava/util/Iterator;->hasNext()Z

    .line 335
    .line 336
    .line 337
    move-result v9

    .line 338
    const/4 v10, -0x1

    .line 339
    if-eqz v9, :cond_13

    .line 340
    .line 341
    invoke-interface {v6}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 342
    .line 343
    .line 344
    move-result-object v9

    .line 345
    check-cast v9, Laczr;

    .line 346
    .line 347
    invoke-interface {v5}, Ljava/util/Collection;->size()I

    .line 348
    .line 349
    .line 350
    move-result v11

    .line 351
    add-int/2addr v11, v10

    .line 352
    if-ltz v11, :cond_11

    .line 353
    .line 354
    :goto_a
    add-int/lit8 v12, v11, -0x1

    .line 355
    .line 356
    invoke-interface {v5, v11}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 357
    .line 358
    .line 359
    move-result-object v13

    .line 360
    invoke-interface {v9, v13}, Laczr;->d(Ljava/lang/Object;)Z

    .line 361
    .line 362
    .line 363
    move-result v13

    .line 364
    if-eqz v13, :cond_10

    .line 365
    .line 366
    aput-boolean v1, v8, v11

    .line 367
    .line 368
    move v10, v11

    .line 369
    goto :goto_b

    .line 370
    :cond_10
    if-ltz v12, :cond_11

    .line 371
    .line 372
    move v11, v12

    .line 373
    goto :goto_a

    .line 374
    :cond_11
    :goto_b
    if-ltz v10, :cond_12

    .line 375
    .line 376
    invoke-interface {v5, v10}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 377
    .line 378
    .line 379
    move-result-object v10

    .line 380
    invoke-interface {v4, v9, v10}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 381
    .line 382
    .line 383
    goto :goto_9

    .line 384
    :cond_12
    new-instance v0, Ljava/lang/StringBuilder;

    .line 385
    .line 386
    const-string v1, "A required auto migration spec ("

    .line 387
    .line 388
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 389
    .line 390
    .line 391
    invoke-interface {v9}, Laczr;->b()Ljava/lang/String;

    .line 392
    .line 393
    .line 394
    move-result-object v1

    .line 395
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 396
    .line 397
    .line 398
    const-string v1, ") is missing in the database configuration."

    .line 399
    .line 400
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 401
    .line 402
    .line 403
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 404
    .line 405
    .line 406
    move-result-object v0

    .line 407
    new-instance v1, Ljava/lang/IllegalArgumentException;

    .line 408
    .line 409
    invoke-direct {v1, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 410
    .line 411
    .line 412
    throw v1

    .line 413
    :cond_13
    invoke-interface {v5}, Ljava/util/Collection;->size()I

    .line 414
    .line 415
    .line 416
    move-result v5

    .line 417
    add-int/2addr v5, v10

    .line 418
    if-ltz v5, :cond_15

    .line 419
    .line 420
    :goto_c
    add-int/lit8 v6, v5, -0x1

    .line 421
    .line 422
    if-ge v5, v7, :cond_14

    .line 423
    .line 424
    aget-boolean v5, v8, v5

    .line 425
    .line 426
    if-eqz v5, :cond_14

    .line 427
    .line 428
    if-ltz v6, :cond_15

    .line 429
    .line 430
    move v5, v6

    .line 431
    goto :goto_c

    .line 432
    :cond_14
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 433
    .line 434
    const-string v1, "Unexpected auto migration specs found. Annotate AutoMigrationSpec implementation with @ProvidedAutoMigrationSpec annotation or remove this spec from the builder."

    .line 435
    .line 436
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 437
    .line 438
    .line 439
    throw v0

    .line 440
    :cond_15
    invoke-virtual {v0, v4}, Lcig;->g(Ljava/util/Map;)Ljava/util/List;

    .line 441
    .line 442
    .line 443
    move-result-object v4

    .line 444
    invoke-interface {v4}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 445
    .line 446
    .line 447
    move-result-object v4

    .line 448
    :goto_d
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 449
    .line 450
    .line 451
    move-result v5

    .line 452
    if-eqz v5, :cond_19

    .line 453
    .line 454
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 455
    .line 456
    .line 457
    move-result-object v5

    .line 458
    check-cast v5, Lcjs;

    .line 459
    .line 460
    iget-object v6, v2, Lchi;->v:Llut;

    .line 461
    .line 462
    iget v7, v5, Lcjs;->a:I

    .line 463
    .line 464
    iget v8, v5, Lcjs;->b:I

    .line 465
    .line 466
    invoke-static {v7}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 467
    .line 468
    .line 469
    move-result-object v7

    .line 470
    iget-object v9, v6, Llut;->a:Ljava/lang/Object;

    .line 471
    .line 472
    invoke-interface {v9, v7}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z

    .line 473
    .line 474
    .line 475
    move-result v11

    .line 476
    if-eqz v11, :cond_17

    .line 477
    .line 478
    invoke-interface {v9, v7}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 479
    .line 480
    .line 481
    move-result-object v7

    .line 482
    check-cast v7, Ljava/util/Map;

    .line 483
    .line 484
    if-nez v7, :cond_16

    .line 485
    .line 486
    sget-object v7, Lacup;->a:Lacup;

    .line 487
    .line 488
    :cond_16
    invoke-static {v8}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 489
    .line 490
    .line 491
    move-result-object v8

    .line 492
    invoke-interface {v7, v8}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z

    .line 493
    .line 494
    .line 495
    move-result v7

    .line 496
    goto :goto_e

    .line 497
    :cond_17
    move/from16 v7, v22

    .line 498
    .line 499
    :goto_e
    if-nez v7, :cond_18

    .line 500
    .line 501
    invoke-virtual {v6, v5}, Llut;->R(Lcjs;)V

    .line 502
    .line 503
    .line 504
    :cond_18
    goto :goto_d

    .line 505
    :cond_19
    if-nez v0, :cond_1a

    .line 506
    .line 507
    invoke-static {v3}, Lacyo;->i(Ljava/lang/String;)V

    .line 508
    .line 509
    .line 510
    :cond_1a
    invoke-virtual {v0}, Lcig;->h()Ljava/util/Map;

    .line 511
    .line 512
    .line 513
    move-result-object v3

    .line 514
    iget-object v4, v2, Lchi;->o:Ljava/util/List;

    .line 515
    .line 516
    invoke-interface {v4}, Ljava/util/List;->size()I

    .line 517
    .line 518
    .line 519
    move-result v5

    .line 520
    new-array v5, v5, [Z

    .line 521
    .line 522
    invoke-interface {v3}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 523
    .line 524
    .line 525
    move-result-object v3

    .line 526
    invoke-interface {v3}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 527
    .line 528
    .line 529
    move-result-object v3

    .line 530
    :goto_f
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 531
    .line 532
    .line 533
    move-result v6

    .line 534
    if-eqz v6, :cond_21

    .line 535
    .line 536
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 537
    .line 538
    .line 539
    move-result-object v6

    .line 540
    check-cast v6, Ljava/util/Map$Entry;

    .line 541
    .line 542
    invoke-interface {v6}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 543
    .line 544
    .line 545
    move-result-object v7

    .line 546
    check-cast v7, Laczr;

    .line 547
    .line 548
    invoke-interface {v6}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 549
    .line 550
    .line 551
    move-result-object v6

    .line 552
    check-cast v6, Ljava/util/List;

    .line 553
    .line 554
    invoke-interface {v6}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 555
    .line 556
    .line 557
    move-result-object v6

    .line 558
    :goto_10
    invoke-interface {v6}, Ljava/util/Iterator;->hasNext()Z

    .line 559
    .line 560
    .line 561
    move-result v8

    .line 562
    if-eqz v8, :cond_20

    .line 563
    .line 564
    invoke-interface {v6}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 565
    .line 566
    .line 567
    move-result-object v8

    .line 568
    check-cast v8, Laczr;

    .line 569
    .line 570
    invoke-interface {v4}, Ljava/util/Collection;->size()I

    .line 571
    .line 572
    .line 573
    move-result v9

    .line 574
    add-int/2addr v9, v10

    .line 575
    if-ltz v9, :cond_1c

    .line 576
    .line 577
    :goto_11
    add-int/lit8 v11, v9, -0x1

    .line 578
    .line 579
    invoke-interface {v4, v9}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 580
    .line 581
    .line 582
    move-result-object v12

    .line 583
    invoke-interface {v8, v12}, Laczr;->d(Ljava/lang/Object;)Z

    .line 584
    .line 585
    .line 586
    move-result v12

    .line 587
    if-eqz v12, :cond_1b

    .line 588
    .line 589
    aput-boolean v1, v5, v9

    .line 590
    .line 591
    goto :goto_12

    .line 592
    :cond_1b
    if-ltz v11, :cond_1c

    .line 593
    .line 594
    move v9, v11

    .line 595
    goto :goto_11

    .line 596
    :cond_1c
    move v9, v10

    .line 597
    :goto_12
    if-ltz v9, :cond_1f

    .line 598
    .line 599
    invoke-interface {v4, v9}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 600
    .line 601
    .line 602
    move-result-object v9

    .line 603
    if-nez v8, :cond_1d

    .line 604
    .line 605
    const-string v11, "kclass"

    .line 606
    .line 607
    invoke-static {v11}, Lacyo;->i(Ljava/lang/String;)V

    .line 608
    .line 609
    .line 610
    :cond_1d
    if-nez v9, :cond_1e

    .line 611
    .line 612
    const-string v11, "converter"

    .line 613
    .line 614
    invoke-static {v11}, Lacyo;->i(Ljava/lang/String;)V

    .line 615
    .line 616
    .line 617
    :cond_1e
    iget-object v11, v0, Lcig;->h:Ljava/util/Map;

    .line 618
    .line 619
    invoke-interface {v11, v8, v9}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 620
    .line 621
    .line 622
    goto :goto_10

    .line 623
    :cond_1f
    new-instance v0, Ljava/lang/StringBuilder;

    .line 624
    .line 625
    const-string v1, "A required type converter ("

    .line 626
    .line 627
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 628
    .line 629
    .line 630
    invoke-interface {v8}, Laczr;->b()Ljava/lang/String;

    .line 631
    .line 632
    .line 633
    move-result-object v1

    .line 634
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 635
    .line 636
    .line 637
    const-string v1, ") for "

    .line 638
    .line 639
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 640
    .line 641
    .line 642
    invoke-interface {v7}, Laczr;->b()Ljava/lang/String;

    .line 643
    .line 644
    .line 645
    move-result-object v1

    .line 646
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 647
    .line 648
    .line 649
    const-string v1, " is missing in the database configuration."

    .line 650
    .line 651
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 652
    .line 653
    .line 654
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 655
    .line 656
    .line 657
    move-result-object v0

    .line 658
    new-instance v1, Ljava/lang/IllegalArgumentException;

    .line 659
    .line 660
    invoke-direct {v1, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 661
    .line 662
    .line 663
    throw v1

    .line 664
    :cond_20
    goto/16 :goto_f

    .line 665
    .line 666
    :cond_21
    invoke-interface {v4}, Ljava/util/Collection;->size()I

    .line 667
    .line 668
    .line 669
    move-result v3

    .line 670
    add-int/2addr v3, v10

    .line 671
    if-ltz v3, :cond_23

    .line 672
    .line 673
    :goto_13
    add-int/lit8 v6, v3, -0x1

    .line 674
    .line 675
    aget-boolean v7, v5, v3

    .line 676
    .line 677
    if-eqz v7, :cond_22

    .line 678
    .line 679
    if-ltz v6, :cond_23

    .line 680
    .line 681
    move v3, v6

    .line 682
    goto :goto_13

    .line 683
    :cond_22
    invoke-interface {v4, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 684
    .line 685
    .line 686
    move-result-object v0

    .line 687
    new-instance v1, Ljava/lang/IllegalArgumentException;

    .line 688
    .line 689
    new-instance v2, Ljava/lang/StringBuilder;

    .line 690
    .line 691
    const-string v3, "Unexpected type converter "

    .line 692
    .line 693
    invoke-direct {v2, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 694
    .line 695
    .line 696
    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 697
    .line 698
    .line 699
    const-string v0, ". Annotate TypeConverter class with @ProvidedTypeConverter annotation or remove this converter from the builder."

    .line 700
    .line 701
    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 702
    .line 703
    .line 704
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 705
    .line 706
    .line 707
    move-result-object v0

    .line 708
    invoke-direct {v1, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 709
    .line 710
    .line 711
    throw v1

    .line 712
    :cond_23
    iget-object v3, v2, Lchi;->r:Lacwc;

    .line 713
    .line 714
    const-string v4, "internalQueryExecutor"

    .line 715
    .line 716
    const-string v5, "coroutineScope"

    .line 717
    .line 718
    if-eqz v3, :cond_29

    .line 719
    .line 720
    sget-object v6, Lacvy;->b:Lcin;

    .line 721
    .line 722
    invoke-interface {v3, v6}, Lacwc;->get(Lacwb;)Lacwa;

    .line 723
    .line 724
    .line 725
    move-result-object v6

    .line 726
    if-nez v6, :cond_24

    .line 727
    .line 728
    const-string v7, "null cannot be cast to non-null type kotlinx.coroutines.CoroutineDispatcher"

    .line 729
    .line 730
    invoke-static {v7}, Lacyo;->h(Ljava/lang/String;)V

    .line 731
    .line 732
    .line 733
    :cond_24
    check-cast v6, Ladcf;

    .line 734
    .line 735
    invoke-static {v6}, Lacyo;->aM(Ladcf;)Ljava/util/concurrent/Executor;

    .line 736
    .line 737
    .line 738
    move-result-object v7

    .line 739
    iput-object v7, v0, Lcig;->c:Ljava/util/concurrent/Executor;

    .line 740
    .line 741
    new-instance v7, Lcip;

    .line 742
    .line 743
    iget-object v11, v0, Lcig;->c:Ljava/util/concurrent/Executor;

    .line 744
    .line 745
    if-nez v11, :cond_25

    .line 746
    .line 747
    invoke-static {v4}, Lacyo;->j(Ljava/lang/String;)V

    .line 748
    .line 749
    .line 750
    const/4 v11, 0x0

    .line 751
    :cond_25
    invoke-direct {v7, v11}, Lcip;-><init>(Ljava/util/concurrent/Executor;)V

    .line 752
    .line 753
    .line 754
    iput-object v7, v0, Lcig;->d:Ljava/util/concurrent/Executor;

    .line 755
    .line 756
    sget-object v4, Ladds;->d:Lcin;

    .line 757
    .line 758
    invoke-interface {v3, v4}, Lacwc;->get(Lacwb;)Lacwa;

    .line 759
    .line 760
    .line 761
    move-result-object v4

    .line 762
    check-cast v4, Ladds;

    .line 763
    .line 764
    new-instance v7, Ladfb;

    .line 765
    .line 766
    invoke-direct {v7, v4}, Laddu;-><init>(Ladds;)V

    .line 767
    .line 768
    .line 769
    invoke-interface {v3, v7}, Lacwc;->plus(Lacwc;)Lacwc;

    .line 770
    .line 771
    .line 772
    move-result-object v3

    .line 773
    invoke-static {v3}, Ladcl;->g(Lacwc;)Ladci;

    .line 774
    .line 775
    .line 776
    move-result-object v3

    .line 777
    iput-object v3, v0, Lcig;->a:Ladci;

    .line 778
    .line 779
    invoke-virtual {v0}, Lcig;->t()Z

    .line 780
    .line 781
    .line 782
    move-result v3

    .line 783
    if-eqz v3, :cond_27

    .line 784
    .line 785
    iget-object v11, v0, Lcig;->a:Ladci;

    .line 786
    .line 787
    if-nez v11, :cond_26

    .line 788
    .line 789
    invoke-static {v5}, Lacyo;->j(Ljava/lang/String;)V

    .line 790
    .line 791
    .line 792
    const/4 v11, 0x0

    .line 793
    :cond_26
    invoke-virtual {v6, v1}, Ladcf;->e(I)Ladcf;

    .line 794
    .line 795
    .line 796
    move-result-object v1

    .line 797
    check-cast v11, Ladlb;

    .line 798
    .line 799
    iget-object v3, v11, Ladlb;->a:Lacwc;

    .line 800
    .line 801
    invoke-interface {v3, v1}, Lacwc;->plus(Lacwc;)Lacwc;

    .line 802
    .line 803
    .line 804
    move-result-object v1

    .line 805
    goto :goto_14

    .line 806
    :cond_27
    iget-object v11, v0, Lcig;->a:Ladci;

    .line 807
    .line 808
    if-nez v11, :cond_28

    .line 809
    .line 810
    invoke-static {v5}, Lacyo;->j(Ljava/lang/String;)V

    .line 811
    .line 812
    .line 813
    const/4 v11, 0x0

    .line 814
    :cond_28
    check-cast v11, Ladlb;

    .line 815
    .line 816
    iget-object v1, v11, Ladlb;->a:Lacwc;

    .line 817
    .line 818
    :goto_14
    iput-object v1, v0, Lcig;->b:Lacwc;

    .line 819
    .line 820
    goto :goto_15

    .line 821
    :cond_29
    iget-object v1, v2, Lchi;->g:Ljava/util/concurrent/Executor;

    .line 822
    .line 823
    iput-object v1, v0, Lcig;->c:Ljava/util/concurrent/Executor;

    .line 824
    .line 825
    iget-object v1, v2, Lchi;->h:Ljava/util/concurrent/Executor;

    .line 826
    .line 827
    new-instance v3, Lcip;

    .line 828
    .line 829
    invoke-direct {v3, v1}, Lcip;-><init>(Ljava/util/concurrent/Executor;)V

    .line 830
    .line 831
    .line 832
    iput-object v3, v0, Lcig;->d:Ljava/util/concurrent/Executor;

    .line 833
    .line 834
    iget-object v11, v0, Lcig;->c:Ljava/util/concurrent/Executor;

    .line 835
    .line 836
    if-nez v11, :cond_2a

    .line 837
    .line 838
    invoke-static {v4}, Lacyo;->j(Ljava/lang/String;)V

    .line 839
    .line 840
    .line 841
    const/4 v11, 0x0

    .line 842
    :cond_2a
    invoke-static {v11}, Lacyo;->aN(Ljava/util/concurrent/Executor;)Ladcf;

    .line 843
    .line 844
    .line 845
    move-result-object v1

    .line 846
    new-instance v3, Ladfb;

    .line 847
    .line 848
    const/4 v15, 0x0

    .line 849
    invoke-direct {v3, v15}, Laddu;-><init>(Ladds;)V

    .line 850
    .line 851
    .line 852
    invoke-virtual {v1, v3}, Lacvs;->plus(Lacwc;)Lacwc;

    .line 853
    .line 854
    .line 855
    move-result-object v1

    .line 856
    invoke-static {v1}, Ladcl;->g(Lacwc;)Ladci;

    .line 857
    .line 858
    .line 859
    move-result-object v1

    .line 860
    iput-object v1, v0, Lcig;->a:Ladci;

    .line 861
    .line 862
    iget-object v11, v0, Lcig;->a:Ladci;

    .line 863
    .line 864
    if-nez v11, :cond_2b

    .line 865
    .line 866
    invoke-static {v5}, Lacyo;->j(Ljava/lang/String;)V

    .line 867
    .line 868
    .line 869
    const/4 v11, 0x0

    .line 870
    :cond_2b
    iget-object v1, v0, Lcig;->d:Ljava/util/concurrent/Executor;

    .line 871
    .line 872
    if-nez v1, :cond_2c

    .line 873
    .line 874
    const-string v1, "internalTransactionExecutor"

    .line 875
    .line 876
    invoke-static {v1}, Lacyo;->j(Ljava/lang/String;)V

    .line 877
    .line 878
    .line 879
    const/4 v1, 0x0

    .line 880
    :cond_2c
    check-cast v11, Ladlb;

    .line 881
    .line 882
    iget-object v3, v11, Ladlb;->a:Lacwc;

    .line 883
    .line 884
    invoke-static {v1}, Lacyo;->aN(Ljava/util/concurrent/Executor;)Ladcf;

    .line 885
    .line 886
    .line 887
    move-result-object v1

    .line 888
    invoke-interface {v3, v1}, Lacwc;->plus(Lacwc;)Lacwc;

    .line 889
    .line 890
    .line 891
    move-result-object v1

    .line 892
    iput-object v1, v0, Lcig;->b:Lacwc;

    .line 893
    .line 894
    :goto_15
    iget-boolean v1, v2, Lchi;->e:Z

    .line 895
    .line 896
    iput-boolean v1, v0, Lcig;->f:Z

    .line 897
    .line 898
    iget-object v11, v0, Lcig;->j:Lchg;

    .line 899
    .line 900
    const-string v1, "connectionManager"

    .line 901
    .line 902
    if-nez v11, :cond_2d

    .line 903
    .line 904
    invoke-static {v1}, Lacyo;->j(Ljava/lang/String;)V

    .line 905
    .line 906
    .line 907
    const/4 v11, 0x0

    .line 908
    :cond_2d
    iget-object v3, v11, Lchg;->d:Lcld;

    .line 909
    .line 910
    if-eqz v3, :cond_2e

    .line 911
    .line 912
    move-object v11, v3

    .line 913
    :goto_16
    nop

    .line 914
    instance-of v3, v11, Lcjv;

    .line 915
    .line 916
    if-nez v3, :cond_2f

    .line 917
    .line 918
    instance-of v3, v11, Lchj;

    .line 919
    .line 920
    if-eqz v3, :cond_2e

    .line 921
    .line 922
    check-cast v11, Lchj;

    .line 923
    .line 924
    invoke-interface {v11}, Lchj;->a()Lcld;

    .line 925
    .line 926
    .line 927
    move-result-object v11

    .line 928
    goto :goto_16

    .line 929
    :cond_2e
    const/4 v11, 0x0

    .line 930
    :cond_2f
    check-cast v11, Lcjv;

    .line 931
    .line 932
    if-eqz v11, :cond_30

    .line 933
    .line 934
    iput-object v2, v11, Lcjv;->a:Lchi;

    .line 935
    .line 936
    :cond_30
    iget-object v11, v0, Lcig;->j:Lchg;

    .line 937
    .line 938
    if-nez v11, :cond_31

    .line 939
    .line 940
    invoke-static {v1}, Lacyo;->j(Ljava/lang/String;)V

    .line 941
    .line 942
    .line 943
    const/4 v11, 0x0

    .line 944
    :cond_31
    iget-object v1, v11, Lchg;->d:Lcld;

    .line 945
    .line 946
    if-eqz v1, :cond_32

    .line 947
    .line 948
    move-object v11, v1

    .line 949
    :goto_17
    nop

    .line 950
    instance-of v1, v11, Lcjt;

    .line 951
    .line 952
    if-nez v1, :cond_33

    .line 953
    .line 954
    instance-of v1, v11, Lchj;

    .line 955
    .line 956
    if-eqz v1, :cond_32

    .line 957
    .line 958
    check-cast v11, Lchj;

    .line 959
    .line 960
    invoke-interface {v11}, Lchj;->a()Lcld;

    .line 961
    .line 962
    .line 963
    move-result-object v11

    .line 964
    goto :goto_17

    .line 965
    :cond_32
    const/4 v11, 0x0

    .line 966
    :cond_33
    check-cast v11, Lcjt;

    .line 967
    .line 968
    if-nez v11, :cond_34

    .line 969
    .line 970
    return-object v0

    .line 971
    :cond_34
    const/4 v15, 0x0

    .line 972
    throw v15

    .line 973
    :cond_35
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 974
    .line 975
    invoke-direct {v0, v12}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 976
    .line 977
    .line 978
    throw v0

    .line 979
    :cond_36
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 980
    .line 981
    invoke-direct {v0, v12}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 982
    .line 983
    .line 984
    throw v0

    .line 985
    :cond_37
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 986
    .line 987
    const-string v1, "More than one of createFromAsset(), createFromInputStream(), and createFromFile() were called on this Builder, but the database can only be created using one of the three configurations."

    .line 988
    .line 989
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 990
    .line 991
    .line 992
    throw v0

    .line 993
    :cond_38
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 994
    .line 995
    const-string v1, "Cannot create from asset or file for an in-memory database."

    .line 996
    .line 997
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 998
    .line 999
    .line 1000
    throw v0
.end method

.method public final varargs b([Lcjs;)V
    .locals 4

    .line 1
    const/4 v0, 0x0

    .line 2
    aget-object v1, p1, v0

    .line 3
    .line 4
    iget v2, v1, Lcjs;->a:I

    .line 5
    .line 6
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 7
    .line 8
    .line 9
    move-result-object v2

    .line 10
    iget-object v3, p0, Lcib;->p:Ljava/util/Set;

    .line 11
    .line 12
    invoke-interface {v3, v2}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 13
    .line 14
    .line 15
    iget v1, v1, Lcjs;->b:I

    .line 16
    .line 17
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    invoke-interface {v3, v1}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 22
    .line 23
    .line 24
    const/4 v1, 0x1

    .line 25
    invoke-static {p1, v1}, Ljava/util/Arrays;->copyOf([Ljava/lang/Object;I)[Ljava/lang/Object;

    .line 26
    .line 27
    .line 28
    move-result-object p1

    .line 29
    check-cast p1, [Lcjs;

    .line 30
    .line 31
    if-nez p1, :cond_0

    .line 32
    .line 33
    const-string v1, "migrations"

    .line 34
    .line 35
    invoke-static {v1}, Lacyo;->i(Ljava/lang/String;)V

    .line 36
    .line 37
    .line 38
    :cond_0
    array-length v1, p1

    .line 39
    :goto_0
    if-ge v0, v1, :cond_1

    .line 40
    .line 41
    iget-object v2, p0, Lcib;->u:Llut;

    .line 42
    .line 43
    aget-object v3, p1, v0

    .line 44
    .line 45
    invoke-virtual {v2, v3}, Llut;->R(Lcjs;)V

    .line 46
    .line 47
    .line 48
    add-int/lit8 v0, v0, 0x1

    .line 49
    .line 50
    goto :goto_0

    .line 51
    :cond_1
    return-void
.end method

.method public final c()V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-boolean v0, p0, Lcib;->r:Z

    .line 3
    .line 4
    const/4 v0, 0x1

    .line 5
    iput-boolean v0, p0, Lcib;->s:Z

    .line 6
    .line 7
    iput-boolean v0, p0, Lcib;->t:Z

    .line 8
    .line 9
    return-void
.end method

.method public final d(Lcii;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lcib;->n:Ljava/util/List;

    .line 2
    .line 3
    invoke-interface {p0, p1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 4
    .line 5
    .line 6
    return-void
.end method
