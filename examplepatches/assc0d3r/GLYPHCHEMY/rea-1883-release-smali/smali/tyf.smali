.class public final synthetic Ltyf;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyah;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;

.field public final synthetic c:Ljava/lang/Object;

.field public final synthetic d:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Lcom/google/android/apps/inputmethod/libs/expression/contentcache/ContentDownloadWorker;Lwrk;Lorm;Lgma;I)V
    .locals 0

    .line 1
    iput p5, p0, Ltyf;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Ltyf;->c:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Ltyf;->d:Ljava/lang/Object;

    .line 9
    .line 10
    iput-object p3, p0, Ltyf;->b:Ljava/lang/Object;

    .line 11
    .line 12
    iput-object p4, p0, Ltyf;->a:Ljava/lang/Object;

    .line 13
    .line 14
    return-void
.end method

.method public synthetic constructor <init>(Ltyt;Luds;Ltxf;Ljava/lang/String;I)V
    .locals 0

    .line 15
    iput p5, p0, Ltyf;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Ltyf;->a:Ljava/lang/Object;

    iput-object p2, p0, Ltyf;->b:Ljava/lang/Object;

    iput-object p3, p0, Ltyf;->c:Ljava/lang/Object;

    iput-object p4, p0, Ltyf;->d:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Lubv;Ltxs;Ltxx;Lyah;I)V
    .locals 0

    .line 16
    iput p5, p0, Ltyf;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Ltyf;->b:Ljava/lang/Object;

    iput-object p2, p0, Ltyf;->c:Ljava/lang/Object;

    iput-object p3, p0, Ltyf;->a:Ljava/lang/Object;

    iput-object p4, p0, Ltyf;->d:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Lubv;Ltxx;Ltxe;Ltxq;I)V
    .locals 0

    .line 17
    iput p5, p0, Ltyf;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Ltyf;->d:Ljava/lang/Object;

    iput-object p2, p0, Ltyf;->b:Ljava/lang/Object;

    iput-object p3, p0, Ltyf;->c:Ljava/lang/Object;

    iput-object p4, p0, Ltyf;->a:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Lubv;Ltxx;Ltxx;Ltxq;I)V
    .locals 0

    .line 18
    iput p5, p0, Ltyf;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Ltyf;->d:Ljava/lang/Object;

    iput-object p2, p0, Ltyf;->a:Ljava/lang/Object;

    iput-object p3, p0, Ltyf;->b:Ljava/lang/Object;

    iput-object p4, p0, Ltyf;->c:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Lubv;Ltxx;Lyah;Ljava/util/List;I)V
    .locals 0

    .line 19
    iput p5, p0, Ltyf;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Ltyf;->a:Ljava/lang/Object;

    iput-object p2, p0, Ltyf;->c:Ljava/lang/Object;

    iput-object p3, p0, Ltyf;->b:Ljava/lang/Object;

    iput-object p4, p0, Ltyf;->d:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Lucv;Luds;Lycc;Landroid/net/Uri;I)V
    .locals 0

    .line 20
    iput p5, p0, Ltyf;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Ltyf;->a:Ljava/lang/Object;

    iput-object p2, p0, Ltyf;->b:Ljava/lang/Object;

    iput-object p3, p0, Ltyf;->d:Ljava/lang/Object;

    iput-object p4, p0, Ltyf;->c:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Luom;Lukd;Lukd;Lulo;I)V
    .locals 0

    .line 21
    iput p5, p0, Ltyf;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Ltyf;->d:Ljava/lang/Object;

    iput-object p2, p0, Ltyf;->c:Ljava/lang/Object;

    iput-object p3, p0, Ltyf;->a:Ljava/lang/Object;

    iput-object p4, p0, Ltyf;->b:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Lycb;
    .locals 30

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    iget v0, v1, Ltyf;->$cid:I

    .line 4
    .line 5
    const/4 v5, 0x0

    .line 6
    const-string v6, "Future was expected to be done: %s"

    .line 7
    .line 8
    packed-switch v0, :pswitch_data_0

    .line 9
    .line 10
    .line 11
    iget-object v2, v1, Ltyf;->c:Ljava/lang/Object;

    .line 12
    .line 13
    iget-object v0, v1, Ltyf;->d:Ljava/lang/Object;

    .line 14
    .line 15
    move-object v4, v0

    .line 16
    check-cast v4, Luom;

    .line 17
    .line 18
    iget-object v0, v4, Luom;->c:Lunb;

    .line 19
    .line 20
    iget-object v3, v0, Lunb;->e:Lumc;

    .line 21
    .line 22
    move-object/from16 v8, p1

    .line 23
    .line 24
    check-cast v8, Ljava/lang/Throwable;

    .line 25
    .line 26
    goto/16 :goto_3

    .line 27
    .line 28
    :pswitch_0
    move-object/from16 v0, p1

    .line 29
    .line 30
    check-cast v0, Lycb;

    .line 31
    .line 32
    iget-object v2, v1, Ltyf;->b:Ljava/lang/Object;

    .line 33
    .line 34
    if-ne v0, v2, :cond_a

    .line 35
    .line 36
    iget-object v2, v1, Ltyf;->c:Ljava/lang/Object;

    .line 37
    .line 38
    iget-object v3, v1, Ltyf;->d:Ljava/lang/Object;

    .line 39
    .line 40
    iget-object v1, v1, Ltyf;->a:Ljava/lang/Object;

    .line 41
    .line 42
    check-cast v3, Lycc;

    .line 43
    .line 44
    invoke-virtual {v3}, Lycc;->run()V

    .line 45
    .line 46
    .line 47
    new-instance v3, Lqiz;

    .line 48
    .line 49
    const/16 v4, 0xa

    .line 50
    .line 51
    invoke-direct {v3, v1, v2, v4, v5}, Lqiz;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 52
    .line 53
    .line 54
    check-cast v1, Lucv;

    .line 55
    .line 56
    iget-object v1, v1, Lucv;->h:Ljava/lang/Object;

    .line 57
    .line 58
    invoke-interface {v0, v3, v1}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 59
    .line 60
    .line 61
    return-object v0

    .line 62
    :pswitch_1
    move-object/from16 v0, p1

    .line 63
    .line 64
    check-cast v0, Lucf;

    .line 65
    .line 66
    iget-object v2, v0, Lucf;->a:Ltxq;

    .line 67
    .line 68
    if-nez v2, :cond_0

    .line 69
    .line 70
    iget-object v2, v0, Lucf;->b:Ltxq;

    .line 71
    .line 72
    :cond_0
    iget-object v0, v1, Ltyf;->d:Ljava/lang/Object;

    .line 73
    .line 74
    iget-object v3, v1, Ltyf;->c:Ljava/lang/Object;

    .line 75
    .line 76
    if-eqz v2, :cond_1

    .line 77
    .line 78
    iget-object v4, v1, Ltyf;->b:Ljava/lang/Object;

    .line 79
    .line 80
    iget-object v1, v1, Ltyf;->a:Ljava/lang/Object;

    .line 81
    .line 82
    new-instance v5, Lvki;

    .line 83
    .line 84
    invoke-direct {v5}, Ljava/lang/Object;-><init>()V

    .line 85
    .line 86
    .line 87
    check-cast v1, Lubv;

    .line 88
    .line 89
    check-cast v3, Ltxx;

    .line 90
    .line 91
    invoke-virtual {v1, v3, v2, v4, v5}, Lubv;->K(Ltxx;Ltxq;Lyah;Lvki;)Lycb;

    .line 92
    .line 93
    .line 94
    move-result-object v4

    .line 95
    new-instance v5, Lqbl;

    .line 96
    .line 97
    const/16 v6, 0xe

    .line 98
    .line 99
    invoke-direct {v5, v0, v2, v3, v6}, Lqbl;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ltxx;I)V

    .line 100
    .line 101
    .line 102
    invoke-virtual {v1, v4, v5}, Lubv;->z(Lycb;Lyah;)Lycb;

    .line 103
    .line 104
    .line 105
    move-result-object v0

    .line 106
    return-object v0

    .line 107
    :cond_1
    check-cast v3, Ltxx;

    .line 108
    .line 109
    invoke-static {v0, v3}, Lubv;->D(Ljava/util/List;Ltxx;)V

    .line 110
    .line 111
    .line 112
    new-instance v0, Ljava/lang/AssertionError;

    .line 113
    .line 114
    const-string v1, "impossible error"

    .line 115
    .line 116
    invoke-direct {v0, v1}, Ljava/lang/AssertionError;-><init>(Ljava/lang/Object;)V

    .line 117
    .line 118
    .line 119
    new-instance v1, Lyco;

    .line 120
    .line 121
    invoke-direct {v1, v0}, Lyco;-><init>(Ljava/lang/Throwable;)V

    .line 122
    .line 123
    .line 124
    move-object v0, v1

    .line 125
    return-object v0

    .line 126
    :pswitch_2
    move-object/from16 v0, p1

    .line 127
    .line 128
    check-cast v0, Ljava/lang/Void;

    .line 129
    .line 130
    iget-object v0, v1, Ltyf;->d:Ljava/lang/Object;

    .line 131
    .line 132
    check-cast v0, Lubv;

    .line 133
    .line 134
    iget-object v2, v0, Lubv;->j:Ljava/lang/Object;

    .line 135
    .line 136
    iget-object v3, v1, Ltyf;->a:Ljava/lang/Object;

    .line 137
    .line 138
    check-cast v3, Ltxx;

    .line 139
    .line 140
    invoke-interface {v2, v3}, Luau;->i(Ltxx;)Lycb;

    .line 141
    .line 142
    .line 143
    move-result-object v2

    .line 144
    iget-object v3, v1, Ltyf;->c:Ljava/lang/Object;

    .line 145
    .line 146
    new-instance v4, Lfyd;

    .line 147
    .line 148
    iget-object v1, v1, Ltyf;->b:Ljava/lang/Object;

    .line 149
    .line 150
    const/16 v6, 0x14

    .line 151
    .line 152
    invoke-direct {v4, v1, v3, v6, v5}, Lfyd;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 153
    .line 154
    .line 155
    invoke-virtual {v0, v2, v4}, Lubv;->z(Lycb;Lyah;)Lycb;

    .line 156
    .line 157
    .line 158
    move-result-object v0

    .line 159
    return-object v0

    .line 160
    :pswitch_3
    iget-object v0, v1, Ltyf;->c:Ljava/lang/Object;

    .line 161
    .line 162
    move-object/from16 v8, p1

    .line 163
    .line 164
    check-cast v8, Ltxq;

    .line 165
    .line 166
    if-nez v0, :cond_2

    .line 167
    .line 168
    iget-object v0, v8, Ltxq;->m:Ltxs;

    .line 169
    .line 170
    if-nez v0, :cond_2

    .line 171
    .line 172
    sget-object v0, Ltxs;->a:Ltxs;

    .line 173
    .line 174
    :cond_2
    move-object v13, v0

    .line 175
    new-instance v14, Ljava/util/ArrayList;

    .line 176
    .line 177
    invoke-direct {v14}, Ljava/util/ArrayList;-><init>()V

    .line 178
    .line 179
    .line 180
    iget-object v0, v8, Ltxq;->o:Laaxu;

    .line 181
    .line 182
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 183
    .line 184
    .line 185
    move-result-object v15

    .line 186
    :goto_0
    iget-object v0, v1, Ltyf;->a:Ljava/lang/Object;

    .line 187
    .line 188
    iget-object v5, v1, Ltyf;->b:Ljava/lang/Object;

    .line 189
    .line 190
    invoke-interface {v15}, Ljava/util/Iterator;->hasNext()Z

    .line 191
    .line 192
    .line 193
    move-result v6

    .line 194
    if-eqz v6, :cond_7

    .line 195
    .line 196
    invoke-interface {v15}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 197
    .line 198
    .line 199
    move-result-object v6

    .line 200
    move-object v7, v6

    .line 201
    check-cast v7, Ltxn;

    .line 202
    .line 203
    iget-object v6, v7, Ltxn;->d:Ljava/lang/String;

    .line 204
    .line 205
    const-string v9, "file"

    .line 206
    .line 207
    const-string v10, "asset"

    .line 208
    .line 209
    invoke-static {v9, v10}, Lxaf;->q(Ljava/lang/Object;Ljava/lang/Object;)Lxaf;

    .line 210
    .line 211
    .line 212
    move-result-object v9

    .line 213
    invoke-static {v6, v9}, Lvki;->aa(Ljava/lang/String;Lxaf;)Z

    .line 214
    .line 215
    .line 216
    move-result v6

    .line 217
    if-nez v6, :cond_6

    .line 218
    .line 219
    iget v6, v8, Ltxq;->j:I

    .line 220
    .line 221
    invoke-static {v6}, La;->at(I)I

    .line 222
    .line 223
    .line 224
    move-result v6

    .line 225
    if-nez v6, :cond_3

    .line 226
    .line 227
    const/4 v6, 0x1

    .line 228
    :cond_3
    invoke-static {v7, v6}, Lvki;->an(Ltxn;I)Ltya;

    .line 229
    .line 230
    .line 231
    move-result-object v10

    .line 232
    sget v6, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 233
    .line 234
    const/16 v9, 0x1e

    .line 235
    .line 236
    if-lt v6, v9, :cond_4

    .line 237
    .line 238
    move-object v6, v5

    .line 239
    check-cast v6, Lubv;

    .line 240
    .line 241
    invoke-virtual {v6, v8, v7, v10}, Lubv;->u(Ltxq;Ltxn;Ltya;)Lycb;

    .line 242
    .line 243
    .line 244
    move-result-object v9

    .line 245
    invoke-static {v9}, Luds;->d(Lycb;)Luds;

    .line 246
    .line 247
    .line 248
    move-result-object v5

    .line 249
    new-instance v11, Llay;

    .line 250
    .line 251
    const/16 v12, 0x10

    .line 252
    .line 253
    invoke-direct {v11, v6, v7, v8, v12}, Llay;-><init>(Lubv;Laaxe;Laaxe;I)V

    .line 254
    .line 255
    .line 256
    iget-object v12, v6, Lubv;->e:Ljava/lang/Object;

    .line 257
    .line 258
    invoke-virtual {v5, v11, v12}, Luds;->g(Lyah;Ljava/util/concurrent/Executor;)Luds;

    .line 259
    .line 260
    .line 261
    move-result-object v5

    .line 262
    move-object v11, v5

    .line 263
    new-instance v5, Lhzd;

    .line 264
    .line 265
    move-object/from16 v16, v11

    .line 266
    .line 267
    const/16 v11, 0xd

    .line 268
    .line 269
    move-object/from16 v2, v16

    .line 270
    .line 271
    invoke-direct/range {v5 .. v11}, Lhzd;-><init>(Lubv;Ltxn;Ltxq;Lycb;Ltya;I)V

    .line 272
    .line 273
    .line 274
    invoke-virtual {v2, v5, v12}, Luds;->g(Lyah;Ljava/util/concurrent/Executor;)Luds;

    .line 275
    .line 276
    .line 277
    move-result-object v2

    .line 278
    new-instance v5, Llay;

    .line 279
    .line 280
    const/16 v9, 0x11

    .line 281
    .line 282
    invoke-direct {v5, v6, v7, v8, v9}, Llay;-><init>(Lubv;Laaxe;Laaxe;I)V

    .line 283
    .line 284
    .line 285
    const-class v9, Ludf;

    .line 286
    .line 287
    invoke-virtual {v2, v9, v5, v12}, Luds;->c(Ljava/lang/Class;Lyah;Ljava/util/concurrent/Executor;)Luds;

    .line 288
    .line 289
    .line 290
    move-result-object v2

    .line 291
    new-instance v5, Ljab;

    .line 292
    .line 293
    check-cast v0, Ltxx;

    .line 294
    .line 295
    move-object v11, v13

    .line 296
    check-cast v11, Ltxs;

    .line 297
    .line 298
    const/4 v12, 0x4

    .line 299
    move-object v9, v7

    .line 300
    move-object v7, v0

    .line 301
    invoke-direct/range {v5 .. v12}, Ljab;-><init>(Lubv;Ltxx;Ltxq;Ltxn;Ltya;Ltxs;I)V

    .line 302
    .line 303
    .line 304
    invoke-virtual {v6, v2, v5}, Lubv;->z(Lycb;Lyah;)Lycb;

    .line 305
    .line 306
    .line 307
    move-result-object v0

    .line 308
    goto :goto_1

    .line 309
    :cond_4
    :try_start_0
    check-cast v5, Lubv;

    .line 310
    .line 311
    iget-object v2, v5, Lubv;->f:Ljava/lang/Object;

    .line 312
    .line 313
    iget v5, v8, Ltxq;->f:I

    .line 314
    .line 315
    iget-wide v11, v8, Ltxq;->s:J

    .line 316
    .line 317
    iget-object v6, v8, Ltxq;->t:Ljava/lang/String;

    .line 318
    .line 319
    iget v9, v8, Ltxq;->p:I

    .line 320
    .line 321
    iget-object v3, v8, Ltxq;->q:Laaxu;

    .line 322
    .line 323
    iget-object v4, v8, Ltxq;->i:Laavs;

    .line 324
    .line 325
    if-nez v4, :cond_5

    .line 326
    .line 327
    sget-object v4, Laavs;->a:Laavs;

    .line 328
    .line 329
    :cond_5
    move-object/from16 v27, v4

    .line 330
    .line 331
    move-object/from16 v16, v2

    .line 332
    .line 333
    check-cast v16, Lubv;

    .line 334
    .line 335
    move-object/from16 v17, v0

    .line 336
    .line 337
    check-cast v17, Ltxx;

    .line 338
    .line 339
    move-object/from16 v24, v13

    .line 340
    .line 341
    check-cast v24, Ltxs;

    .line 342
    .line 343
    move-object/from16 v26, v3

    .line 344
    .line 345
    move/from16 v18, v5

    .line 346
    .line 347
    move-object/from16 v21, v6

    .line 348
    .line 349
    move-object/from16 v22, v7

    .line 350
    .line 351
    move/from16 v25, v9

    .line 352
    .line 353
    move-object/from16 v23, v10

    .line 354
    .line 355
    move-wide/from16 v19, v11

    .line 356
    .line 357
    invoke-virtual/range {v16 .. v27}, Lubv;->g(Ltxx;IJLjava/lang/String;Ltxn;Ltya;Ltxs;ILjava/util/List;Laavs;)Lycb;

    .line 358
    .line 359
    .line 360
    move-result-object v0
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0

    .line 361
    goto :goto_1

    .line 362
    :catch_0
    move-exception v0

    .line 363
    new-instance v2, Ltxc;

    .line 364
    .line 365
    invoke-direct {v2}, Ljava/lang/Object;-><init>()V

    .line 366
    .line 367
    .line 368
    const/4 v3, 0x2

    .line 369
    iput v3, v2, Ltxc;->d:I

    .line 370
    .line 371
    sget-object v3, Ltxd;->c:Ltxd;

    .line 372
    .line 373
    iput-object v3, v2, Ltxc;->a:Ltxd;

    .line 374
    .line 375
    iput-object v0, v2, Ltxc;->c:Ljava/lang/Throwable;

    .line 376
    .line 377
    invoke-virtual {v2}, Ltxc;->a()Ltxe;

    .line 378
    .line 379
    .line 380
    move-result-object v0

    .line 381
    new-instance v2, Lyco;

    .line 382
    .line 383
    invoke-direct {v2, v0}, Lyco;-><init>(Ljava/lang/Throwable;)V

    .line 384
    .line 385
    .line 386
    move-object v0, v2

    .line 387
    :goto_1
    invoke-interface {v14, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 388
    .line 389
    .line 390
    :cond_6
    goto/16 :goto_0

    .line 391
    .line 392
    :cond_7
    iget-object v1, v1, Ltyf;->d:Ljava/lang/Object;

    .line 393
    .line 394
    new-instance v2, Lucg;

    .line 395
    .line 396
    new-instance v3, Laccp;

    .line 397
    .line 398
    invoke-static {v14}, Lwyx;->j(Ljava/lang/Iterable;)Lwyx;

    .line 399
    .line 400
    .line 401
    move-result-object v4

    .line 402
    const/4 v6, 0x0

    .line 403
    invoke-direct {v3, v6, v4}, Laccp;-><init>(ZLwyx;)V

    .line 404
    .line 405
    .line 406
    invoke-direct {v2, v3}, Lucg;-><init>(Ljava/lang/Object;)V

    .line 407
    .line 408
    .line 409
    move-object/from16 v18, v14

    .line 410
    .line 411
    new-instance v14, Lrpr;

    .line 412
    .line 413
    move-object v15, v5

    .line 414
    check-cast v15, Lubv;

    .line 415
    .line 416
    move-object/from16 v16, v0

    .line 417
    .line 418
    check-cast v16, Ltxx;

    .line 419
    .line 420
    const/16 v19, 0x2

    .line 421
    .line 422
    move-object/from16 v17, v1

    .line 423
    .line 424
    invoke-direct/range {v14 .. v19}, Lrpr;-><init>(Lubv;Ltxx;Lyah;Ljava/util/List;I)V

    .line 425
    .line 426
    .line 427
    iget-object v0, v15, Lubv;->e:Ljava/lang/Object;

    .line 428
    .line 429
    invoke-virtual {v2, v14, v0}, Lucg;->y(Lyag;Ljava/util/concurrent/Executor;)Lycb;

    .line 430
    .line 431
    .line 432
    move-result-object v0

    .line 433
    return-object v0

    .line 434
    :pswitch_4
    move-object/from16 v0, p1

    .line 435
    .line 436
    check-cast v0, Ljava/lang/Void;

    .line 437
    .line 438
    iget-object v0, v1, Ltyf;->a:Ljava/lang/Object;

    .line 439
    .line 440
    check-cast v0, Ltxq;

    .line 441
    .line 442
    iget-wide v4, v0, Ltxq;->s:J

    .line 443
    .line 444
    iget-object v6, v0, Ltxq;->t:Ljava/lang/String;

    .line 445
    .line 446
    iget-object v0, v1, Ltyf;->c:Ljava/lang/Object;

    .line 447
    .line 448
    iget-object v2, v1, Ltyf;->b:Ljava/lang/Object;

    .line 449
    .line 450
    iget-object v1, v1, Ltyf;->d:Ljava/lang/Object;

    .line 451
    .line 452
    check-cast v1, Lubv;

    .line 453
    .line 454
    check-cast v2, Ltxx;

    .line 455
    .line 456
    move-object v3, v0

    .line 457
    check-cast v3, Ltxe;

    .line 458
    .line 459
    invoke-virtual/range {v1 .. v6}, Lubv;->w(Ltxx;Ltxe;JLjava/lang/String;)Lycb;

    .line 460
    .line 461
    .line 462
    move-result-object v0

    .line 463
    return-object v0

    .line 464
    :pswitch_5
    iget-object v0, v1, Ltyf;->d:Ljava/lang/Object;

    .line 465
    .line 466
    move-object/from16 v8, p1

    .line 467
    .line 468
    check-cast v8, Lwyz;

    .line 469
    .line 470
    check-cast v0, Lwrk;

    .line 471
    .line 472
    invoke-virtual {v0}, Lwrk;->b()Ljava/lang/Object;

    .line 473
    .line 474
    .line 475
    move-result-object v0

    .line 476
    check-cast v0, Lglq;

    .line 477
    .line 478
    iget v10, v0, Lglq;->b:I

    .line 479
    .line 480
    iget-object v0, v1, Ltyf;->b:Ljava/lang/Object;

    .line 481
    .line 482
    invoke-interface {v0}, Ljava/util/concurrent/Future;->isDone()Z

    .line 483
    .line 484
    .line 485
    move-result v2

    .line 486
    invoke-static {v2, v6, v0}, Lwcs;->bx(ZLjava/lang/String;Ljava/lang/Object;)V

    .line 487
    .line 488
    .line 489
    invoke-static {v0}, La;->F(Ljava/util/concurrent/Future;)Ljava/lang/Object;

    .line 490
    .line 491
    .line 492
    move-result-object v0

    .line 493
    move-object v11, v0

    .line 494
    check-cast v11, Lwyz;

    .line 495
    .line 496
    iget-object v0, v1, Ltyf;->c:Ljava/lang/Object;

    .line 497
    .line 498
    move-object v7, v0

    .line 499
    check-cast v7, Lcom/google/android/apps/inputmethod/libs/expression/contentcache/ContentDownloadWorker;

    .line 500
    .line 501
    iget-object v9, v7, Lcom/google/android/apps/inputmethod/libs/expression/contentcache/ContentDownloadWorker;->o:Ljava/util/HashMap;

    .line 502
    .line 503
    iget-object v0, v1, Ltyf;->a:Ljava/lang/Object;

    .line 504
    .line 505
    check-cast v0, Lgma;

    .line 506
    .line 507
    iget-object v12, v0, Lgma;->b:Lwze;

    .line 508
    .line 509
    const/4 v13, 0x1

    .line 510
    invoke-virtual/range {v7 .. v13}, Lcom/google/android/apps/inputmethod/libs/expression/contentcache/ContentDownloadWorker;->l(Lwyz;Ljava/util/Map;ILwyz;Lwze;Z)Lycb;

    .line 511
    .line 512
    .line 513
    move-result-object v0

    .line 514
    new-instance v1, Lqbx;

    .line 515
    .line 516
    const/4 v14, 0x1

    .line 517
    move-object v13, v12

    .line 518
    move-object v12, v11

    .line 519
    move v11, v10

    .line 520
    move-object v10, v9

    .line 521
    move-object v9, v8

    .line 522
    move-object v8, v7

    .line 523
    move-object v7, v1

    .line 524
    invoke-direct/range {v7 .. v14}, Lqbx;-><init>(Lcom/google/android/apps/inputmethod/libs/expression/contentcache/ContentDownloadWorker;Lwyz;Ljava/util/Map;ILwyz;Lwze;I)V

    .line 525
    .line 526
    .line 527
    sget-object v1, Lyav;->a:Lyav;

    .line 528
    .line 529
    sget v2, Lxzi;->d:I

    .line 530
    .line 531
    new-instance v2, Lxzg;

    .line 532
    .line 533
    const-class v3, Ljava/util/concurrent/CancellationException;

    .line 534
    .line 535
    invoke-direct {v2, v0, v3, v7}, Lxzg;-><init>(Lycb;Ljava/lang/Class;Lyah;)V

    .line 536
    .line 537
    .line 538
    invoke-static {v1, v2}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 539
    .line 540
    .line 541
    move-result-object v1

    .line 542
    invoke-interface {v0, v2, v1}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 543
    .line 544
    .line 545
    return-object v0

    .line 546
    :pswitch_6
    const/16 v28, 0x1

    .line 547
    .line 548
    move-object/from16 v0, p1

    .line 549
    .line 550
    check-cast v0, Ljava/lang/Void;

    .line 551
    .line 552
    iget-object v0, v1, Ltyf;->b:Ljava/lang/Object;

    .line 553
    .line 554
    invoke-interface {v0}, Ljava/util/concurrent/Future;->isDone()Z

    .line 555
    .line 556
    .line 557
    move-result v2

    .line 558
    invoke-static {v2, v6, v0}, Lwcs;->bx(ZLjava/lang/String;Ljava/lang/Object;)V

    .line 559
    .line 560
    .line 561
    invoke-static {v0}, La;->F(Ljava/util/concurrent/Future;)Ljava/lang/Object;

    .line 562
    .line 563
    .line 564
    move-result-object v0

    .line 565
    move-object v2, v0

    .line 566
    check-cast v2, Ltwi;

    .line 567
    .line 568
    iget-object v0, v1, Ltyf;->c:Ljava/lang/Object;

    .line 569
    .line 570
    check-cast v0, Ltxf;

    .line 571
    .line 572
    iget-object v0, v0, Ltxf;->e:Lwrk;

    .line 573
    .line 574
    invoke-virtual {v0}, Lwrk;->f()Z

    .line 575
    .line 576
    .line 577
    :try_start_1
    invoke-virtual {v0}, Lwrk;->b()Ljava/lang/Object;
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_1

    .line 578
    .line 579
    .line 580
    goto :goto_2

    .line 581
    :catch_1
    move-exception v0

    .line 582
    iget-object v3, v2, Ltwi;->c:Ljava/lang/String;

    .line 583
    .line 584
    const/4 v4, 0x2

    .line 585
    new-array v4, v4, [Ljava/lang/Object;

    .line 586
    .line 587
    const-string v5, "MobileDataDownload"

    .line 588
    .line 589
    const/16 v29, 0x0

    .line 590
    .line 591
    aput-object v5, v4, v29

    .line 592
    .line 593
    aput-object v3, v4, v28

    .line 594
    .line 595
    const-string v3, "%s: Listener onComplete failed for group %s"

    .line 596
    .line 597
    invoke-static {v0, v3, v4}, Lucy;->h(Ljava/lang/Throwable;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 598
    .line 599
    .line 600
    :goto_2
    iget-object v0, v1, Ltyf;->a:Ljava/lang/Object;

    .line 601
    .line 602
    check-cast v0, Ltyt;

    .line 603
    .line 604
    iget-object v0, v0, Ltyt;->f:Lwrk;

    .line 605
    .line 606
    invoke-virtual {v0}, Lwrk;->f()Z

    .line 607
    .line 608
    .line 609
    move-result v3

    .line 610
    if-eqz v3, :cond_8

    .line 611
    .line 612
    iget-object v1, v1, Ltyf;->d:Ljava/lang/Object;

    .line 613
    .line 614
    invoke-virtual {v0}, Lwrk;->b()Ljava/lang/Object;

    .line 615
    .line 616
    .line 617
    move-result-object v0

    .line 618
    check-cast v0, Ludo;

    .line 619
    .line 620
    check-cast v1, Ljava/lang/String;

    .line 621
    .line 622
    invoke-virtual {v0, v1}, Ludo;->h(Ljava/lang/String;)V

    .line 623
    .line 624
    .line 625
    :cond_8
    if-nez v2, :cond_9

    .line 626
    .line 627
    sget-object v0, Lybx;->a:Lycb;

    .line 628
    .line 629
    goto :goto_4

    .line 630
    :cond_9
    new-instance v0, Lybx;

    .line 631
    .line 632
    invoke-direct {v0, v2}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 633
    .line 634
    .line 635
    goto :goto_4

    .line 636
    :goto_3
    :try_start_2
    move-object v0, v3

    .line 637
    check-cast v0, Lumr;

    .line 638
    .line 639
    iget-object v0, v0, Lumr;->b:Luly;

    .line 640
    .line 641
    invoke-interface {v0}, Luly;->getWritableDatabase()Landroid/database/sqlite/SQLiteDatabase;

    .line 642
    .line 643
    .line 644
    move-result-object v0

    .line 645
    const-string v5, "UPDATE file_metadata SET validation_count=validation_count+1 WHERE namespace=? AND name=?"

    .line 646
    .line 647
    move-object v6, v2

    .line 648
    check-cast v6, Luix;

    .line 649
    .line 650
    iget-object v6, v6, Luix;->a:Ljava/lang/String;

    .line 651
    .line 652
    move-object v7, v2

    .line 653
    check-cast v7, Luix;

    .line 654
    .line 655
    iget-object v7, v7, Luix;->b:Ljava/lang/String;

    .line 656
    .line 657
    filled-new-array {v6, v7}, [Ljava/lang/String;

    .line 658
    .line 659
    .line 660
    move-result-object v6

    .line 661
    invoke-virtual {v0, v5, v6}, Landroid/database/sqlite/SQLiteDatabase;->execSQL(Ljava/lang/String;[Ljava/lang/Object;)V
    :try_end_2
    .catch Landroid/database/sqlite/SQLiteException; {:try_start_2 .. :try_end_2} :catch_2

    .line 662
    .line 663
    .line 664
    iget-object v0, v1, Ltyf;->b:Ljava/lang/Object;

    .line 665
    .line 666
    iget-object v1, v1, Ltyf;->a:Ljava/lang/Object;

    .line 667
    .line 668
    iget-object v10, v4, Luom;->e:Lucg;

    .line 669
    .line 670
    new-instance v3, Luol;

    .line 671
    .line 672
    move-object v5, v1

    .line 673
    check-cast v5, Lukd;

    .line 674
    .line 675
    move-object v6, v0

    .line 676
    check-cast v6, Lulo;

    .line 677
    .line 678
    move-object v7, v2

    .line 679
    check-cast v7, Lukd;

    .line 680
    .line 681
    const/4 v9, 0x1

    .line 682
    invoke-direct/range {v3 .. v9}, Luol;-><init>(Luom;Lukd;Lulo;Lukd;Ljava/lang/Throwable;I)V

    .line 683
    .line 684
    .line 685
    invoke-virtual {v10, v3}, Lucg;->r(Luen;)V

    .line 686
    .line 687
    .line 688
    invoke-virtual {v8}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 689
    .line 690
    .line 691
    new-instance v0, Lyco;

    .line 692
    .line 693
    invoke-direct {v0, v8}, Lyco;-><init>(Ljava/lang/Throwable;)V

    .line 694
    .line 695
    .line 696
    :cond_a
    :goto_4
    return-object v0

    .line 697
    :catch_2
    move-exception v0

    .line 698
    check-cast v3, Lumr;

    .line 699
    .line 700
    iget-object v1, v3, Lumr;->b:Luly;

    .line 701
    .line 702
    new-instance v3, Ljava/io/IOException;

    .line 703
    .line 704
    invoke-virtual {v2}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 705
    .line 706
    .line 707
    move-result-object v2

    .line 708
    const-string v4, "SqliteFileMetadataTable#incrementValidationFailureCount, SQL update failed, name: "

    .line 709
    .line 710
    invoke-virtual {v4, v2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 711
    .line 712
    .line 713
    move-result-object v2

    .line 714
    invoke-direct {v3, v2, v0}, Ljava/io/IOException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 715
    .line 716
    .line 717
    invoke-interface {v1, v3}, Luly;->a(Ljava/io/IOException;)V

    .line 718
    .line 719
    .line 720
    throw v3

    .line 721
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method
