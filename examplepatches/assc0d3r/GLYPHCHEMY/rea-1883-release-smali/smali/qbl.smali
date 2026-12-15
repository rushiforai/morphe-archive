.class public final synthetic Lqbl;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyah;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;

.field public final synthetic c:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p4, p0, Lqbl;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lqbl;->a:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Lqbl;->b:Ljava/lang/Object;

    .line 9
    .line 10
    iput-object p3, p0, Lqbl;->c:Ljava/lang/Object;

    .line 11
    .line 12
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[B)V
    .locals 0

    .line 13
    iput p4, p0, Lqbl;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lqbl;->a:Ljava/lang/Object;

    iput-object p2, p0, Lqbl;->c:Ljava/lang/Object;

    iput-object p3, p0, Lqbl;->b:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[C)V
    .locals 0

    .line 14
    iput p4, p0, Lqbl;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lqbl;->c:Ljava/lang/Object;

    iput-object p2, p0, Lqbl;->b:Ljava/lang/Object;

    iput-object p3, p0, Lqbl;->a:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;Ltxx;I)V
    .locals 0

    .line 15
    iput p4, p0, Lqbl;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lqbl;->b:Ljava/lang/Object;

    iput-object p2, p0, Lqbl;->a:Ljava/lang/Object;

    iput-object p3, p0, Lqbl;->c:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ltxx;Ljava/lang/Object;I)V
    .locals 0

    .line 16
    iput p4, p0, Lqbl;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lqbl;->c:Ljava/lang/Object;

    iput-object p2, p0, Lqbl;->a:Ljava/lang/Object;

    iput-object p3, p0, Lqbl;->b:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Lubv;Laaxe;Laaxe;I)V
    .locals 0

    .line 17
    iput p4, p0, Lqbl;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lqbl;->b:Ljava/lang/Object;

    iput-object p2, p0, Lqbl;->c:Ljava/lang/Object;

    iput-object p3, p0, Lqbl;->a:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Lycb;
    .locals 17

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget v1, v0, Lqbl;->$cid:I

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    const-string v3, "SharedFileManager"

    .line 7
    .line 8
    const/16 v4, 0xd

    .line 9
    .line 10
    const/4 v5, 0x4

    .line 11
    const/16 v6, 0x8

    .line 12
    .line 13
    const/4 v7, 0x2

    .line 14
    const/4 v8, 0x1

    .line 15
    const/4 v9, 0x0

    .line 16
    packed-switch v1, :pswitch_data_0

    .line 17
    .line 18
    .line 19
    move-object/from16 v1, p1

    .line 20
    .line 21
    check-cast v1, Ltyb;

    .line 22
    .line 23
    invoke-virtual {v1}, Laaxe;->q()Laawz;

    .line 24
    .line 25
    .line 26
    move-result-object v2

    .line 27
    invoke-virtual {v2}, Laawz;->O()V

    .line 28
    .line 29
    .line 30
    iget-object v3, v2, Laawz;->b:Laaxe;

    .line 31
    .line 32
    check-cast v3, Ltyb;

    .line 33
    .line 34
    iget-object v4, v0, Lqbl;->a:Ljava/lang/Object;

    .line 35
    .line 36
    check-cast v4, Ltxw;

    .line 37
    .line 38
    iget v5, v4, Ltxw;->h:I

    .line 39
    .line 40
    iput v5, v3, Ltyb;->d:I

    .line 41
    .line 42
    iget v5, v3, Ltyb;->b:I

    .line 43
    .line 44
    or-int/2addr v5, v7

    .line 45
    iput v5, v3, Ltyb;->b:I

    .line 46
    .line 47
    sget-object v3, Ltxw;->f:Ltxw;

    .line 48
    .line 49
    invoke-virtual {v4, v3}, Ltxw;->equals(Ljava/lang/Object;)Z

    .line 50
    .line 51
    .line 52
    move-result v3

    .line 53
    if-eqz v3, :cond_11

    .line 54
    .line 55
    iget v1, v1, Ltyb;->h:I

    .line 56
    .line 57
    add-int/2addr v1, v8

    .line 58
    invoke-virtual {v2}, Laawz;->O()V

    .line 59
    .line 60
    .line 61
    iget-object v3, v2, Laawz;->b:Laaxe;

    .line 62
    .line 63
    check-cast v3, Ltyb;

    .line 64
    .line 65
    iget v4, v3, Ltyb;->b:I

    .line 66
    .line 67
    or-int/lit8 v4, v4, 0x20

    .line 68
    .line 69
    iput v4, v3, Ltyb;->b:I

    .line 70
    .line 71
    iput v1, v3, Ltyb;->h:I

    .line 72
    .line 73
    goto/16 :goto_8

    .line 74
    .line 75
    :pswitch_0
    move-object/from16 v1, p1

    .line 76
    .line 77
    check-cast v1, Landroid/net/Uri;

    .line 78
    .line 79
    iget-object v1, v0, Lqbl;->b:Ljava/lang/Object;

    .line 80
    .line 81
    sget-object v2, Ltxw;->c:Ltxw;

    .line 82
    .line 83
    check-cast v1, Laawz;

    .line 84
    .line 85
    invoke-virtual {v1}, Laawz;->O()V

    .line 86
    .line 87
    .line 88
    iget-object v3, v1, Laawz;->b:Laaxe;

    .line 89
    .line 90
    check-cast v3, Ltyb;

    .line 91
    .line 92
    sget-object v4, Ltyb;->a:Ltyb;

    .line 93
    .line 94
    iget v2, v2, Ltxw;->h:I

    .line 95
    .line 96
    iput v2, v3, Ltyb;->d:I

    .line 97
    .line 98
    iget v2, v3, Ltyb;->b:I

    .line 99
    .line 100
    or-int/2addr v2, v7

    .line 101
    iput v2, v3, Ltyb;->b:I

    .line 102
    .line 103
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 104
    .line 105
    .line 106
    move-result-object v1

    .line 107
    check-cast v1, Ltyb;

    .line 108
    .line 109
    iget-object v2, v0, Lqbl;->c:Ljava/lang/Object;

    .line 110
    .line 111
    check-cast v2, Lubv;

    .line 112
    .line 113
    iget-object v2, v2, Lubv;->b:Ljava/lang/Object;

    .line 114
    .line 115
    iget-object v0, v0, Lqbl;->a:Ljava/lang/Object;

    .line 116
    .line 117
    check-cast v0, Ltya;

    .line 118
    .line 119
    invoke-interface {v2, v0, v1}, Lubx;->h(Ltya;Ltyb;)Lycb;

    .line 120
    .line 121
    .line 122
    move-result-object v0

    .line 123
    return-object v0

    .line 124
    :pswitch_1
    move-object/from16 v1, p1

    .line 125
    .line 126
    check-cast v1, Ltxe;

    .line 127
    .line 128
    iget-object v1, v1, Ltxe;->a:Ltxd;

    .line 129
    .line 130
    const-string v2, "%s: reVerifyFile lost or corrupted code %s"

    .line 131
    .line 132
    invoke-static {v2, v3, v1}, Lucy;->c(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 133
    .line 134
    .line 135
    iget-object v1, v0, Lqbl;->c:Ljava/lang/Object;

    .line 136
    .line 137
    check-cast v1, Laaxe;

    .line 138
    .line 139
    invoke-virtual {v1}, Laaxe;->q()Laawz;

    .line 140
    .line 141
    .line 142
    move-result-object v1

    .line 143
    sget-object v2, Ltxw;->f:Ltxw;

    .line 144
    .line 145
    invoke-virtual {v1}, Laawz;->O()V

    .line 146
    .line 147
    .line 148
    iget-object v3, v1, Laawz;->b:Laaxe;

    .line 149
    .line 150
    check-cast v3, Ltyb;

    .line 151
    .line 152
    iget v2, v2, Ltxw;->h:I

    .line 153
    .line 154
    iput v2, v3, Ltyb;->d:I

    .line 155
    .line 156
    iget v2, v3, Ltyb;->b:I

    .line 157
    .line 158
    or-int/2addr v2, v7

    .line 159
    iput v2, v3, Ltyb;->b:I

    .line 160
    .line 161
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 162
    .line 163
    .line 164
    move-result-object v1

    .line 165
    check-cast v1, Ltyb;

    .line 166
    .line 167
    iget-object v2, v0, Lqbl;->b:Ljava/lang/Object;

    .line 168
    .line 169
    check-cast v2, Lubv;

    .line 170
    .line 171
    iget-object v3, v2, Lubv;->b:Ljava/lang/Object;

    .line 172
    .line 173
    iget-object v0, v0, Lqbl;->a:Ljava/lang/Object;

    .line 174
    .line 175
    check-cast v0, Ltya;

    .line 176
    .line 177
    invoke-interface {v3, v0, v1}, Lubx;->h(Ltya;Ltyb;)Lycb;

    .line 178
    .line 179
    .line 180
    move-result-object v0

    .line 181
    invoke-static {v0}, Luds;->d(Lycb;)Luds;

    .line 182
    .line 183
    .line 184
    move-result-object v0

    .line 185
    new-instance v1, Ltir;

    .line 186
    .line 187
    invoke-direct {v1, v6}, Ltir;-><init>(I)V

    .line 188
    .line 189
    .line 190
    iget-object v2, v2, Lubv;->i:Ljava/lang/Object;

    .line 191
    .line 192
    invoke-virtual {v0, v1, v2}, Luds;->g(Lyah;Ljava/util/concurrent/Executor;)Luds;

    .line 193
    .line 194
    .line 195
    move-result-object v0

    .line 196
    return-object v0

    .line 197
    :pswitch_2
    move-object/from16 v1, p1

    .line 198
    .line 199
    check-cast v1, Ltyb;

    .line 200
    .line 201
    if-nez v1, :cond_0

    .line 202
    .line 203
    const-string v0, "%s: Unable to read sharedFile from shared preferences."

    .line 204
    .line 205
    invoke-static {v0, v3}, Lucy;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 206
    .line 207
    .line 208
    sget-object v0, Lybx;->a:Lycb;

    .line 209
    .line 210
    return-object v0

    .line 211
    :cond_0
    iget-object v2, v0, Lqbl;->a:Ljava/lang/Object;

    .line 212
    .line 213
    iget-object v3, v0, Lqbl;->b:Ljava/lang/Object;

    .line 214
    .line 215
    iget-object v4, v1, Ltyb;->c:Ljava/lang/String;

    .line 216
    .line 217
    invoke-virtual {v1}, Laaxe;->toString()Ljava/lang/String;

    .line 218
    .line 219
    .line 220
    move-result-object v5

    .line 221
    const/4 v6, 0x3

    .line 222
    new-array v6, v6, [Ljava/lang/Object;

    .line 223
    .line 224
    aput-object v2, v6, v9

    .line 225
    .line 226
    aput-object v4, v6, v8

    .line 227
    .line 228
    aput-object v5, v6, v7

    .line 229
    .line 230
    check-cast v3, Ljava/io/PrintWriter;

    .line 231
    .line 232
    const-string v4, "FileKey: %s\nFileName: %s\nSharedFile: %s\n"

    .line 233
    .line 234
    invoke-virtual {v3, v4, v6}, Ljava/io/PrintWriter;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/io/PrintWriter;

    .line 235
    .line 236
    .line 237
    iget-boolean v4, v1, Ltyb;->e:Z

    .line 238
    .line 239
    if-eqz v4, :cond_1

    .line 240
    .line 241
    iget-object v0, v1, Ltyb;->g:Ljava/lang/String;

    .line 242
    .line 243
    new-array v1, v8, [Ljava/lang/Object;

    .line 244
    .line 245
    aput-object v0, v1, v9

    .line 246
    .line 247
    const-string v0, "Checksum Android-shared file: %s\n"

    .line 248
    .line 249
    invoke-virtual {v3, v0, v1}, Ljava/io/PrintWriter;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/io/PrintWriter;

    .line 250
    .line 251
    .line 252
    goto :goto_1

    .line 253
    :cond_1
    iget-object v0, v0, Lqbl;->c:Ljava/lang/Object;

    .line 254
    .line 255
    check-cast v2, Ltya;

    .line 256
    .line 257
    iget v4, v2, Ltya;->f:I

    .line 258
    .line 259
    invoke-static {v4}, La;->at(I)I

    .line 260
    .line 261
    .line 262
    move-result v4

    .line 263
    if-nez v4, :cond_2

    .line 264
    .line 265
    move v11, v8

    .line 266
    goto :goto_0

    .line 267
    :cond_2
    move v11, v4

    .line 268
    :goto_0
    check-cast v0, Lubv;

    .line 269
    .line 270
    iget-object v4, v0, Lubv;->a:Ljava/lang/Object;

    .line 271
    .line 272
    iget-object v12, v1, Ltyb;->c:Ljava/lang/String;

    .line 273
    .line 274
    iget-object v13, v2, Ltya;->e:Ljava/lang/String;

    .line 275
    .line 276
    iget-object v0, v0, Lubv;->h:Ljava/lang/Object;

    .line 277
    .line 278
    move-object v14, v0

    .line 279
    check-cast v14, Lwrk;

    .line 280
    .line 281
    move-object v10, v4

    .line 282
    check-cast v10, Landroid/content/Context;

    .line 283
    .line 284
    const/4 v15, 0x0

    .line 285
    invoke-static/range {v10 .. v15}, Lvki;->ai(Landroid/content/Context;ILjava/lang/String;Ljava/lang/String;Lwrk;Z)Landroid/net/Uri;

    .line 286
    .line 287
    .line 288
    move-result-object v0

    .line 289
    if-eqz v0, :cond_3

    .line 290
    .line 291
    iget-object v0, v2, Ltya;->e:Ljava/lang/String;

    .line 292
    .line 293
    new-array v1, v8, [Ljava/lang/Object;

    .line 294
    .line 295
    aput-object v0, v1, v9

    .line 296
    .line 297
    const-string v0, "Checksum downloaded file: %s\n"

    .line 298
    .line 299
    invoke-virtual {v3, v0, v1}, Ljava/io/PrintWriter;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/io/PrintWriter;

    .line 300
    .line 301
    .line 302
    :cond_3
    :goto_1
    sget-object v0, Lybx;->a:Lycb;

    .line 303
    .line 304
    return-object v0

    .line 305
    :pswitch_3
    move-object/from16 v1, p1

    .line 306
    .line 307
    check-cast v1, Ljava/lang/Boolean;

    .line 308
    .line 309
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 310
    .line 311
    .line 312
    move-result v1

    .line 313
    if-eqz v1, :cond_4

    .line 314
    .line 315
    iget-object v1, v0, Lqbl;->b:Ljava/lang/Object;

    .line 316
    .line 317
    iget-object v2, v0, Lqbl;->a:Ljava/lang/Object;

    .line 318
    .line 319
    iget-object v0, v0, Lqbl;->c:Ljava/lang/Object;

    .line 320
    .line 321
    move-object v3, v0

    .line 322
    check-cast v3, Lubk;

    .line 323
    .line 324
    iget-object v4, v3, Lubk;->m:Lubv;

    .line 325
    .line 326
    move-object v5, v2

    .line 327
    check-cast v5, Ltxx;

    .line 328
    .line 329
    invoke-virtual {v4, v5, v9}, Lubv;->q(Ltxx;Z)Lycb;

    .line 330
    .line 331
    .line 332
    move-result-object v4

    .line 333
    invoke-static {v4}, Luds;->d(Lycb;)Luds;

    .line 334
    .line 335
    .line 336
    move-result-object v5

    .line 337
    new-instance v6, Luaw;

    .line 338
    .line 339
    check-cast v2, Laaxe;

    .line 340
    .line 341
    const/4 v7, 0x6

    .line 342
    invoke-direct {v6, v0, v2, v1, v7}, Luaw;-><init>(Ljava/lang/Object;Laaxe;Ljava/lang/Object;I)V

    .line 343
    .line 344
    .line 345
    iget-object v0, v3, Lubk;->g:Ljava/util/concurrent/Executor;

    .line 346
    .line 347
    invoke-virtual {v5, v6, v0}, Luds;->g(Lyah;Ljava/util/concurrent/Executor;)Luds;

    .line 348
    .line 349
    .line 350
    move-result-object v1

    .line 351
    new-instance v2, Luaq;

    .line 352
    .line 353
    const/16 v3, 0xb

    .line 354
    .line 355
    invoke-direct {v2, v4, v3}, Luaq;-><init>(Ljava/lang/Object;I)V

    .line 356
    .line 357
    .line 358
    invoke-virtual {v1, v2, v0}, Luds;->g(Lyah;Ljava/util/concurrent/Executor;)Luds;

    .line 359
    .line 360
    .line 361
    move-result-object v0

    .line 362
    return-object v0

    .line 363
    :cond_4
    sget-object v0, Lybx;->a:Lycb;

    .line 364
    .line 365
    return-object v0

    .line 366
    :pswitch_4
    move-object/from16 v1, p1

    .line 367
    .line 368
    check-cast v1, Ludg;

    .line 369
    .line 370
    iget-object v2, v0, Lqbl;->b:Ljava/lang/Object;

    .line 371
    .line 372
    iget-object v3, v0, Lqbl;->c:Ljava/lang/Object;

    .line 373
    .line 374
    iget-object v0, v0, Lqbl;->a:Ljava/lang/Object;

    .line 375
    .line 376
    check-cast v0, Luay;

    .line 377
    .line 378
    check-cast v3, Ludg;

    .line 379
    .line 380
    invoke-virtual {v0, v3, v1, v2}, Luay;->p(Ludg;Ludg;Ljava/util/Comparator;)Lycb;

    .line 381
    .line 382
    .line 383
    move-result-object v0

    .line 384
    return-object v0

    .line 385
    :pswitch_5
    move-object/from16 v1, p1

    .line 386
    .line 387
    check-cast v1, Luat;

    .line 388
    .line 389
    iget-object v2, v0, Lqbl;->c:Ljava/lang/Object;

    .line 390
    .line 391
    sget-object v3, Luat;->b:Luat;

    .line 392
    .line 393
    if-eq v1, v3, :cond_5

    .line 394
    .line 395
    iget-object v1, v0, Lqbl;->b:Ljava/lang/Object;

    .line 396
    .line 397
    move-object v3, v2

    .line 398
    check-cast v3, Ltxx;

    .line 399
    .line 400
    invoke-static {v1, v3}, Lubv;->D(Ljava/util/List;Ltxx;)V

    .line 401
    .line 402
    .line 403
    :cond_5
    iget-object v0, v0, Lqbl;->a:Ljava/lang/Object;

    .line 404
    .line 405
    sget-object v1, Lxyj;->a:Lxyj;

    .line 406
    .line 407
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 408
    .line 409
    .line 410
    move-result-object v1

    .line 411
    check-cast v2, Ltxx;

    .line 412
    .line 413
    iget-object v3, v2, Ltxx;->c:Ljava/lang/String;

    .line 414
    .line 415
    invoke-virtual {v1}, Laawz;->O()V

    .line 416
    .line 417
    .line 418
    iget-object v4, v1, Laawz;->b:Laaxe;

    .line 419
    .line 420
    check-cast v4, Lxyj;

    .line 421
    .line 422
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 423
    .line 424
    .line 425
    iget v6, v4, Lxyj;->b:I

    .line 426
    .line 427
    or-int/2addr v6, v8

    .line 428
    iput v6, v4, Lxyj;->b:I

    .line 429
    .line 430
    iput-object v3, v4, Lxyj;->c:Ljava/lang/String;

    .line 431
    .line 432
    iget-object v2, v2, Ltxx;->d:Ljava/lang/String;

    .line 433
    .line 434
    invoke-virtual {v1}, Laawz;->O()V

    .line 435
    .line 436
    .line 437
    iget-object v3, v1, Laawz;->b:Laaxe;

    .line 438
    .line 439
    check-cast v3, Lxyj;

    .line 440
    .line 441
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 442
    .line 443
    .line 444
    iget v4, v3, Lxyj;->b:I

    .line 445
    .line 446
    or-int/2addr v4, v5

    .line 447
    iput v4, v3, Lxyj;->b:I

    .line 448
    .line 449
    iput-object v2, v3, Lxyj;->e:Ljava/lang/String;

    .line 450
    .line 451
    move-object v2, v0

    .line 452
    check-cast v2, Ltxq;

    .line 453
    .line 454
    iget v3, v2, Ltxq;->f:I

    .line 455
    .line 456
    invoke-virtual {v1}, Laawz;->O()V

    .line 457
    .line 458
    .line 459
    iget-object v4, v1, Laawz;->b:Laaxe;

    .line 460
    .line 461
    check-cast v4, Lxyj;

    .line 462
    .line 463
    iget v5, v4, Lxyj;->b:I

    .line 464
    .line 465
    or-int/2addr v5, v7

    .line 466
    iput v5, v4, Lxyj;->b:I

    .line 467
    .line 468
    iput v3, v4, Lxyj;->d:I

    .line 469
    .line 470
    iget-wide v3, v2, Ltxq;->s:J

    .line 471
    .line 472
    invoke-virtual {v1}, Laawz;->O()V

    .line 473
    .line 474
    .line 475
    iget-object v5, v1, Laawz;->b:Laaxe;

    .line 476
    .line 477
    check-cast v5, Lxyj;

    .line 478
    .line 479
    iget v6, v5, Lxyj;->b:I

    .line 480
    .line 481
    or-int/lit8 v6, v6, 0x40

    .line 482
    .line 483
    iput v6, v5, Lxyj;->b:I

    .line 484
    .line 485
    iput-wide v3, v5, Lxyj;->h:J

    .line 486
    .line 487
    iget-object v2, v2, Ltxq;->t:Ljava/lang/String;

    .line 488
    .line 489
    invoke-virtual {v1}, Laawz;->O()V

    .line 490
    .line 491
    .line 492
    iget-object v3, v1, Laawz;->b:Laaxe;

    .line 493
    .line 494
    check-cast v3, Lxyj;

    .line 495
    .line 496
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 497
    .line 498
    .line 499
    iget v4, v3, Lxyj;->b:I

    .line 500
    .line 501
    or-int/lit16 v4, v4, 0x80

    .line 502
    .line 503
    iput v4, v3, Lxyj;->b:I

    .line 504
    .line 505
    iput-object v2, v3, Lxyj;->i:Ljava/lang/String;

    .line 506
    .line 507
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 508
    .line 509
    .line 510
    move-result-object v1

    .line 511
    check-cast v1, Lxyj;

    .line 512
    .line 513
    new-instance v1, Lybx;

    .line 514
    .line 515
    invoke-direct {v1, v0}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 516
    .line 517
    .line 518
    goto/16 :goto_4

    .line 519
    .line 520
    :pswitch_6
    move-object/from16 v13, p1

    .line 521
    .line 522
    check-cast v13, Ltxq;

    .line 523
    .line 524
    iget-object v12, v0, Lqbl;->a:Ljava/lang/Object;

    .line 525
    .line 526
    move-object v1, v12

    .line 527
    check-cast v1, Ltxx;

    .line 528
    .line 529
    iget-object v1, v1, Ltxx;->c:Ljava/lang/String;

    .line 530
    .line 531
    sget v1, Lucy;->a:I

    .line 532
    .line 533
    sget-object v1, Lxyj;->a:Lxyj;

    .line 534
    .line 535
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 536
    .line 537
    .line 538
    move-result-object v1

    .line 539
    iget-object v2, v13, Ltxq;->d:Ljava/lang/String;

    .line 540
    .line 541
    invoke-virtual {v1}, Laawz;->O()V

    .line 542
    .line 543
    .line 544
    iget-object v3, v1, Laawz;->b:Laaxe;

    .line 545
    .line 546
    check-cast v3, Lxyj;

    .line 547
    .line 548
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 549
    .line 550
    .line 551
    iget v4, v3, Lxyj;->b:I

    .line 552
    .line 553
    or-int/2addr v4, v8

    .line 554
    iput v4, v3, Lxyj;->b:I

    .line 555
    .line 556
    iput-object v2, v3, Lxyj;->c:Ljava/lang/String;

    .line 557
    .line 558
    iget-object v2, v13, Ltxq;->e:Ljava/lang/String;

    .line 559
    .line 560
    invoke-virtual {v1}, Laawz;->O()V

    .line 561
    .line 562
    .line 563
    iget-object v3, v1, Laawz;->b:Laaxe;

    .line 564
    .line 565
    check-cast v3, Lxyj;

    .line 566
    .line 567
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 568
    .line 569
    .line 570
    iget v4, v3, Lxyj;->b:I

    .line 571
    .line 572
    or-int/2addr v4, v5

    .line 573
    iput v4, v3, Lxyj;->b:I

    .line 574
    .line 575
    iput-object v2, v3, Lxyj;->e:Ljava/lang/String;

    .line 576
    .line 577
    iget v2, v13, Ltxq;->f:I

    .line 578
    .line 579
    invoke-virtual {v1}, Laawz;->O()V

    .line 580
    .line 581
    .line 582
    iget-object v3, v1, Laawz;->b:Laaxe;

    .line 583
    .line 584
    check-cast v3, Lxyj;

    .line 585
    .line 586
    iget v4, v3, Lxyj;->b:I

    .line 587
    .line 588
    or-int/2addr v4, v7

    .line 589
    iput v4, v3, Lxyj;->b:I

    .line 590
    .line 591
    iput v2, v3, Lxyj;->d:I

    .line 592
    .line 593
    iget-wide v2, v13, Ltxq;->s:J

    .line 594
    .line 595
    invoke-virtual {v1}, Laawz;->O()V

    .line 596
    .line 597
    .line 598
    iget-object v4, v1, Laawz;->b:Laaxe;

    .line 599
    .line 600
    check-cast v4, Lxyj;

    .line 601
    .line 602
    iget v5, v4, Lxyj;->b:I

    .line 603
    .line 604
    or-int/lit8 v5, v5, 0x40

    .line 605
    .line 606
    iput v5, v4, Lxyj;->b:I

    .line 607
    .line 608
    iput-wide v2, v4, Lxyj;->h:J

    .line 609
    .line 610
    iget-object v2, v13, Ltxq;->t:Ljava/lang/String;

    .line 611
    .line 612
    invoke-virtual {v1}, Laawz;->O()V

    .line 613
    .line 614
    .line 615
    iget-object v3, v1, Laawz;->b:Laaxe;

    .line 616
    .line 617
    check-cast v3, Lxyj;

    .line 618
    .line 619
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 620
    .line 621
    .line 622
    iget v4, v3, Lxyj;->b:I

    .line 623
    .line 624
    or-int/lit16 v4, v4, 0x80

    .line 625
    .line 626
    iput v4, v3, Lxyj;->b:I

    .line 627
    .line 628
    iput-object v2, v3, Lxyj;->i:Ljava/lang/String;

    .line 629
    .line 630
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 631
    .line 632
    .line 633
    move-result-object v1

    .line 634
    check-cast v1, Lxyj;

    .line 635
    .line 636
    sget-object v1, Lxyn;->a:Lxyn;

    .line 637
    .line 638
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 639
    .line 640
    .line 641
    move-result-object v1

    .line 642
    iget-object v2, v0, Lqbl;->b:Ljava/lang/Object;

    .line 643
    .line 644
    check-cast v2, Lwrk;

    .line 645
    .line 646
    invoke-virtual {v2}, Lwrk;->b()Ljava/lang/Object;

    .line 647
    .line 648
    .line 649
    move-result-object v2

    .line 650
    check-cast v2, Lxyo;

    .line 651
    .line 652
    invoke-virtual {v1}, Laawz;->O()V

    .line 653
    .line 654
    .line 655
    iget-object v3, v1, Laawz;->b:Laaxe;

    .line 656
    .line 657
    check-cast v3, Lxyn;

    .line 658
    .line 659
    invoke-virtual {v2}, Lxyo;->a()I

    .line 660
    .line 661
    .line 662
    move-result v2

    .line 663
    iput v2, v3, Lxyn;->c:I

    .line 664
    .line 665
    iget v2, v3, Lxyn;->b:I

    .line 666
    .line 667
    or-int/2addr v2, v8

    .line 668
    iput v2, v3, Lxyn;->b:I

    .line 669
    .line 670
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 671
    .line 672
    .line 673
    move-result-object v1

    .line 674
    check-cast v1, Lxyn;

    .line 675
    .line 676
    iget-object v1, v13, Ltxq;->o:Laaxu;

    .line 677
    .line 678
    invoke-interface {v1}, Laaxu;->size()I

    .line 679
    .line 680
    .line 681
    move-result v1

    .line 682
    iget-object v11, v0, Lqbl;->c:Ljava/lang/Object;

    .line 683
    .line 684
    move-object v0, v11

    .line 685
    check-cast v0, Lubv;

    .line 686
    .line 687
    invoke-virtual {v0, v13, v9, v1}, Lubv;->x(Ltxq;II)Lycb;

    .line 688
    .line 689
    .line 690
    move-result-object v1

    .line 691
    new-instance v10, Llay;

    .line 692
    .line 693
    const/16 v14, 0x14

    .line 694
    .line 695
    const/4 v15, 0x0

    .line 696
    invoke-direct/range {v10 .. v15}, Llay;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[I)V

    .line 697
    .line 698
    .line 699
    invoke-virtual {v0, v1, v10}, Lubv;->z(Lycb;Lyah;)Lycb;

    .line 700
    .line 701
    .line 702
    move-result-object v0

    .line 703
    return-object v0

    .line 704
    :pswitch_7
    move-object/from16 v1, p1

    .line 705
    .line 706
    check-cast v1, Lwrk;

    .line 707
    .line 708
    invoke-virtual {v1}, Lwrk;->f()Z

    .line 709
    .line 710
    .line 711
    move-result v3

    .line 712
    iget-object v5, v0, Lqbl;->c:Ljava/lang/Object;

    .line 713
    .line 714
    if-nez v3, :cond_6

    .line 715
    .line 716
    check-cast v5, Ltxx;

    .line 717
    .line 718
    iget-object v0, v5, Ltxx;->c:Ljava/lang/String;

    .line 719
    .line 720
    sget v0, Lucy;->a:I

    .line 721
    .line 722
    sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 723
    .line 724
    new-instance v1, Lybx;

    .line 725
    .line 726
    invoke-direct {v1, v0}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 727
    .line 728
    .line 729
    goto/16 :goto_4

    .line 730
    .line 731
    :cond_6
    iget-object v3, v0, Lqbl;->a:Ljava/lang/Object;

    .line 732
    .line 733
    move-object v10, v3

    .line 734
    check-cast v10, Ltxq;

    .line 735
    .line 736
    invoke-static {v10}, Lvki;->ab(Ltxq;)Z

    .line 737
    .line 738
    .line 739
    move-result v11

    .line 740
    if-eqz v11, :cond_7

    .line 741
    .line 742
    sget v11, Lxmf;->a:I

    .line 743
    .line 744
    sget-object v11, Lxme;->a:Lxmc;

    .line 745
    .line 746
    invoke-interface {v11}, Lxmc;->f()Lxmd;

    .line 747
    .line 748
    .line 749
    move-result-object v11

    .line 750
    iget-object v12, v10, Ltxq;->t:Ljava/lang/String;

    .line 751
    .line 752
    invoke-interface {v11, v12}, Lxmd;->m(Ljava/lang/CharSequence;)V

    .line 753
    .line 754
    .line 755
    const-string v12, "|"

    .line 756
    .line 757
    invoke-interface {v11, v12}, Lxmd;->m(Ljava/lang/CharSequence;)V

    .line 758
    .line 759
    .line 760
    move-object v13, v5

    .line 761
    check-cast v13, Ltxx;

    .line 762
    .line 763
    iget-object v13, v13, Ltxx;->e:Ljava/lang/String;

    .line 764
    .line 765
    invoke-interface {v11, v13}, Lxmd;->m(Ljava/lang/CharSequence;)V

    .line 766
    .line 767
    .line 768
    invoke-interface {v11, v12}, Lxmd;->m(Ljava/lang/CharSequence;)V

    .line 769
    .line 770
    .line 771
    iget-wide v12, v10, Ltxq;->s:J

    .line 772
    .line 773
    move-object v14, v11

    .line 774
    check-cast v14, Lxls;

    .line 775
    .line 776
    invoke-virtual {v14}, Lxls;->a()Ljava/nio/ByteBuffer;

    .line 777
    .line 778
    .line 779
    move-result-object v15

    .line 780
    invoke-virtual {v15, v12, v13}, Ljava/nio/ByteBuffer;->putLong(J)Ljava/nio/ByteBuffer;

    .line 781
    .line 782
    .line 783
    invoke-virtual {v14, v15, v6}, Lxls;->f(Ljava/nio/ByteBuffer;I)V

    .line 784
    .line 785
    .line 786
    invoke-interface {v11}, Lxmd;->p()Lxmb;

    .line 787
    .line 788
    .line 789
    move-result-object v11

    .line 790
    invoke-virtual {v11}, Lxmb;->toString()Ljava/lang/String;

    .line 791
    .line 792
    .line 793
    move-result-object v11

    .line 794
    new-array v7, v7, [Ljava/lang/Object;

    .line 795
    .line 796
    aput-object v11, v7, v8

    .line 797
    .line 798
    iget-object v8, v10, Ltxq;->d:Ljava/lang/String;

    .line 799
    .line 800
    aput-object v8, v7, v9

    .line 801
    .line 802
    const-string v8, "%s_%s"

    .line 803
    .line 804
    invoke-static {v8, v7}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 805
    .line 806
    .line 807
    move-result-object v7

    .line 808
    check-cast v3, Laaxe;

    .line 809
    .line 810
    invoke-virtual {v3}, Laaxe;->q()Laawz;

    .line 811
    .line 812
    .line 813
    move-result-object v3

    .line 814
    invoke-virtual {v3}, Laawz;->O()V

    .line 815
    .line 816
    .line 817
    iget-object v8, v3, Laawz;->b:Laaxe;

    .line 818
    .line 819
    check-cast v8, Ltxq;

    .line 820
    .line 821
    invoke-static {v7}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 822
    .line 823
    .line 824
    iget v10, v8, Ltxq;->b:I

    .line 825
    .line 826
    const/high16 v11, 0x80000

    .line 827
    .line 828
    or-int/2addr v10, v11

    .line 829
    iput v10, v8, Ltxq;->b:I

    .line 830
    .line 831
    iput-object v7, v8, Ltxq;->w:Ljava/lang/String;

    .line 832
    .line 833
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 834
    .line 835
    .line 836
    move-result-object v3

    .line 837
    check-cast v3, Ltxq;

    .line 838
    .line 839
    :cond_7
    iget-object v0, v0, Lqbl;->b:Ljava/lang/Object;

    .line 840
    .line 841
    move-object v7, v5

    .line 842
    check-cast v7, Laaxe;

    .line 843
    .line 844
    invoke-virtual {v7}, Laaxe;->q()Laawz;

    .line 845
    .line 846
    .line 847
    move-result-object v7

    .line 848
    invoke-virtual {v7}, Laawz;->O()V

    .line 849
    .line 850
    .line 851
    iget-object v8, v7, Laawz;->b:Laaxe;

    .line 852
    .line 853
    check-cast v8, Ltxx;

    .line 854
    .line 855
    iget v10, v8, Ltxx;->b:I

    .line 856
    .line 857
    or-int/2addr v10, v6

    .line 858
    iput v10, v8, Ltxx;->b:I

    .line 859
    .line 860
    iput-boolean v9, v8, Ltxx;->f:Z

    .line 861
    .line 862
    invoke-virtual {v7}, Laawz;->J()Laaxe;

    .line 863
    .line 864
    .line 865
    move-result-object v6

    .line 866
    check-cast v6, Ltxx;

    .line 867
    .line 868
    move-object v7, v0

    .line 869
    check-cast v7, Lubv;

    .line 870
    .line 871
    iget-object v8, v7, Lubv;->j:Ljava/lang/Object;

    .line 872
    .line 873
    invoke-interface {v8, v6}, Luau;->g(Ltxx;)Lycb;

    .line 874
    .line 875
    .line 876
    move-result-object v6

    .line 877
    new-instance v8, Ltcc;

    .line 878
    .line 879
    const/16 v9, 0xf

    .line 880
    .line 881
    invoke-direct {v8, v0, v3, v9, v2}, Ltcc;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 882
    .line 883
    .line 884
    invoke-virtual {v7, v6, v8}, Lubv;->z(Lycb;Lyah;)Lycb;

    .line 885
    .line 886
    .line 887
    move-result-object v2

    .line 888
    new-instance v3, Lqbl;

    .line 889
    .line 890
    check-cast v5, Ltxx;

    .line 891
    .line 892
    invoke-direct {v3, v0, v5, v1, v4}, Lqbl;-><init>(Ljava/lang/Object;Ltxx;Ljava/lang/Object;I)V

    .line 893
    .line 894
    .line 895
    invoke-virtual {v7, v2, v3}, Lubv;->z(Lycb;Lyah;)Lycb;

    .line 896
    .line 897
    .line 898
    move-result-object v0

    .line 899
    return-object v0

    .line 900
    :pswitch_8
    move-object/from16 v1, p1

    .line 901
    .line 902
    check-cast v1, Ljava/lang/Boolean;

    .line 903
    .line 904
    iget-object v1, v0, Lqbl;->c:Ljava/lang/Object;

    .line 905
    .line 906
    check-cast v1, Laaxe;

    .line 907
    .line 908
    invoke-virtual {v1}, Laaxe;->q()Laawz;

    .line 909
    .line 910
    .line 911
    move-result-object v2

    .line 912
    invoke-virtual {v2}, Laawz;->O()V

    .line 913
    .line 914
    .line 915
    iget-object v3, v2, Laawz;->b:Laaxe;

    .line 916
    .line 917
    check-cast v3, Ltxx;

    .line 918
    .line 919
    iget v4, v3, Ltxx;->b:I

    .line 920
    .line 921
    or-int/2addr v4, v6

    .line 922
    iput v4, v3, Ltxx;->b:I

    .line 923
    .line 924
    iput-boolean v9, v3, Ltxx;->f:Z

    .line 925
    .line 926
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 927
    .line 928
    .line 929
    move-result-object v2

    .line 930
    check-cast v2, Ltxx;

    .line 931
    .line 932
    iget-object v3, v0, Lqbl;->b:Ljava/lang/Object;

    .line 933
    .line 934
    check-cast v3, Lubv;

    .line 935
    .line 936
    iget-object v4, v3, Lubv;->j:Ljava/lang/Object;

    .line 937
    .line 938
    invoke-interface {v4, v2}, Luau;->g(Ltxx;)Lycb;

    .line 939
    .line 940
    .line 941
    move-result-object v2

    .line 942
    iget-object v0, v0, Lqbl;->a:Ljava/lang/Object;

    .line 943
    .line 944
    new-instance v4, Llay;

    .line 945
    .line 946
    check-cast v0, Laaxe;

    .line 947
    .line 948
    const/16 v5, 0x12

    .line 949
    .line 950
    invoke-direct {v4, v3, v0, v1, v5}, Llay;-><init>(Lubv;Laaxe;Laaxe;I)V

    .line 951
    .line 952
    .line 953
    invoke-virtual {v3, v2, v4}, Lubv;->z(Lycb;Lyah;)Lycb;

    .line 954
    .line 955
    .line 956
    move-result-object v0

    .line 957
    return-object v0

    .line 958
    :pswitch_9
    move-object/from16 v1, p1

    .line 959
    .line 960
    check-cast v1, Ltxy;

    .line 961
    .line 962
    if-nez v1, :cond_8

    .line 963
    .line 964
    sget-object v1, Ltxy;->a:Ltxy;

    .line 965
    .line 966
    :cond_8
    iget-boolean v1, v1, Ltxy;->b:Z

    .line 967
    .line 968
    if-eqz v1, :cond_9

    .line 969
    .line 970
    sget-object v0, Lybx;->a:Lycb;

    .line 971
    .line 972
    return-object v0

    .line 973
    :cond_9
    iget-object v1, v0, Lqbl;->a:Ljava/lang/Object;

    .line 974
    .line 975
    iget-object v0, v0, Lqbl;->c:Ljava/lang/Object;

    .line 976
    .line 977
    check-cast v0, Ltxx;

    .line 978
    .line 979
    iget-object v2, v0, Ltxx;->c:Ljava/lang/String;

    .line 980
    .line 981
    iget-object v0, v0, Ltxx;->d:Ljava/lang/String;

    .line 982
    .line 983
    sget v0, Lucy;->a:I

    .line 984
    .line 985
    check-cast v1, Ltxq;

    .line 986
    .line 987
    invoke-static {v1}, Lubv;->I(Ltxq;)V

    .line 988
    .line 989
    .line 990
    new-instance v0, Ltzw;

    .line 991
    .line 992
    invoke-direct {v0}, Ltzw;-><init>()V

    .line 993
    .line 994
    .line 995
    throw v0

    .line 996
    :pswitch_a
    move-object/from16 v1, p1

    .line 997
    .line 998
    check-cast v1, Ljava/lang/Void;

    .line 999
    .line 1000
    iget-object v6, v0, Lqbl;->b:Ljava/lang/Object;

    .line 1001
    .line 1002
    move-object v1, v6

    .line 1003
    check-cast v1, Lubv;

    .line 1004
    .line 1005
    iget-object v2, v1, Lubv;->j:Ljava/lang/Object;

    .line 1006
    .line 1007
    iget-object v7, v0, Lqbl;->c:Ljava/lang/Object;

    .line 1008
    .line 1009
    move-object v3, v7

    .line 1010
    check-cast v3, Ltxx;

    .line 1011
    .line 1012
    invoke-interface {v2, v3}, Luau;->g(Ltxx;)Lycb;

    .line 1013
    .line 1014
    .line 1015
    move-result-object v2

    .line 1016
    invoke-static {v2}, Luds;->d(Lycb;)Luds;

    .line 1017
    .line 1018
    .line 1019
    move-result-object v2

    .line 1020
    new-instance v3, Ltyp;

    .line 1021
    .line 1022
    const/4 v5, 0x5

    .line 1023
    invoke-direct {v3, v5}, Ltyp;-><init>(I)V

    .line 1024
    .line 1025
    .line 1026
    iget-object v1, v1, Lubv;->e:Ljava/lang/Object;

    .line 1027
    .line 1028
    invoke-virtual {v2, v3, v1}, Luds;->e(Lwqz;Ljava/util/concurrent/Executor;)Luds;

    .line 1029
    .line 1030
    .line 1031
    move-result-object v2

    .line 1032
    iget-object v8, v0, Lqbl;->a:Ljava/lang/Object;

    .line 1033
    .line 1034
    new-instance v5, Llay;

    .line 1035
    .line 1036
    const/16 v9, 0xc

    .line 1037
    .line 1038
    const/4 v10, 0x0

    .line 1039
    invoke-direct/range {v5 .. v10}, Llay;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[I)V

    .line 1040
    .line 1041
    .line 1042
    invoke-virtual {v2, v5, v1}, Luds;->g(Lyah;Ljava/util/concurrent/Executor;)Luds;

    .line 1043
    .line 1044
    .line 1045
    move-result-object v0

    .line 1046
    new-instance v3, Lfyd;

    .line 1047
    .line 1048
    invoke-direct {v3, v7, v2, v4}, Lfyd;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 1049
    .line 1050
    .line 1051
    invoke-virtual {v0, v3, v1}, Luds;->g(Lyah;Ljava/util/concurrent/Executor;)Luds;

    .line 1052
    .line 1053
    .line 1054
    move-result-object v0

    .line 1055
    return-object v0

    .line 1056
    :pswitch_b
    move-object/from16 v1, p1

    .line 1057
    .line 1058
    check-cast v1, Ltxq;

    .line 1059
    .line 1060
    iget-object v1, v0, Lqbl;->b:Ljava/lang/Object;

    .line 1061
    .line 1062
    check-cast v1, Lubv;

    .line 1063
    .line 1064
    iget-object v1, v1, Lubv;->j:Ljava/lang/Object;

    .line 1065
    .line 1066
    iget-object v2, v0, Lqbl;->a:Ljava/lang/Object;

    .line 1067
    .line 1068
    iget-object v0, v0, Lqbl;->c:Ljava/lang/Object;

    .line 1069
    .line 1070
    check-cast v0, Ltxx;

    .line 1071
    .line 1072
    check-cast v2, Ltxq;

    .line 1073
    .line 1074
    invoke-interface {v1, v0, v2}, Luau;->l(Ltxx;Ltxq;)Lycb;

    .line 1075
    .line 1076
    .line 1077
    move-result-object v0

    .line 1078
    return-object v0

    .line 1079
    :pswitch_c
    move-object/from16 v1, p1

    .line 1080
    .line 1081
    check-cast v1, Lwze;

    .line 1082
    .line 1083
    iget-object v2, v0, Lqbl;->b:Ljava/lang/Object;

    .line 1084
    .line 1085
    iget-object v3, v0, Lqbl;->c:Ljava/lang/Object;

    .line 1086
    .line 1087
    iget-object v0, v0, Lqbl;->a:Ljava/lang/Object;

    .line 1088
    .line 1089
    invoke-interface {v2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 1090
    .line 1091
    .line 1092
    move-result-object v2

    .line 1093
    :goto_2
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 1094
    .line 1095
    .line 1096
    move-result v4

    .line 1097
    if-eqz v4, :cond_b

    .line 1098
    .line 1099
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 1100
    .line 1101
    .line 1102
    move-result-object v4

    .line 1103
    check-cast v4, Ltxn;

    .line 1104
    .line 1105
    :try_start_0
    move-object v5, v3

    .line 1106
    check-cast v5, Lwze;

    .line 1107
    .line 1108
    invoke-virtual {v5, v4}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1109
    .line 1110
    .line 1111
    move-result-object v5

    .line 1112
    check-cast v5, Landroid/net/Uri;

    .line 1113
    .line 1114
    invoke-static {v5}, Lwcs;->bA(Ljava/lang/Object;)V

    .line 1115
    .line 1116
    .line 1117
    invoke-virtual {v1, v4}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1118
    .line 1119
    .line 1120
    move-result-object v4

    .line 1121
    check-cast v4, Landroid/net/Uri;

    .line 1122
    .line 1123
    invoke-static {v4}, Lwcs;->bA(Ljava/lang/Object;)V

    .line 1124
    .line 1125
    .line 1126
    invoke-virtual {v5}, Landroid/net/Uri;->toString()Ljava/lang/String;

    .line 1127
    .line 1128
    .line 1129
    move-result-object v6

    .line 1130
    invoke-virtual {v5}, Landroid/net/Uri;->toString()Ljava/lang/String;

    .line 1131
    .line 1132
    .line 1133
    move-result-object v7

    .line 1134
    const-string v8, "/"

    .line 1135
    .line 1136
    invoke-virtual {v7, v8}, Ljava/lang/String;->lastIndexOf(Ljava/lang/String;)I

    .line 1137
    .line 1138
    .line 1139
    move-result v7

    .line 1140
    invoke-virtual {v6, v9, v7}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 1141
    .line 1142
    .line 1143
    move-result-object v6

    .line 1144
    invoke-static {v6}, Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;

    .line 1145
    .line 1146
    .line 1147
    move-result-object v6

    .line 1148
    move-object v7, v0

    .line 1149
    check-cast v7, Lubv;

    .line 1150
    .line 1151
    iget-object v7, v7, Lubv;->c:Ljava/lang/Object;

    .line 1152
    .line 1153
    move-object v8, v7

    .line 1154
    check-cast v8, Lysr;

    .line 1155
    .line 1156
    invoke-virtual {v8, v6}, Lysr;->n(Landroid/net/Uri;)Z

    .line 1157
    .line 1158
    .line 1159
    move-result v8

    .line 1160
    if-nez v8, :cond_a

    .line 1161
    .line 1162
    check-cast v7, Lysr;

    .line 1163
    .line 1164
    invoke-virtual {v7, v6}, Lysr;->j(Landroid/net/Uri;)V

    .line 1165
    .line 1166
    .line 1167
    :cond_a
    move-object v6, v0

    .line 1168
    check-cast v6, Lubv;

    .line 1169
    .line 1170
    iget-object v6, v6, Lubv;->g:Ljava/lang/Object;

    .line 1171
    .line 1172
    check-cast v6, Landroid/content/Context;

    .line 1173
    .line 1174
    invoke-static {v6, v5, v4}, Lswv;->d(Landroid/content/Context;Landroid/net/Uri;Landroid/net/Uri;)V
    :try_end_0
    .catch Ljava/lang/NullPointerException; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 1175
    .line 1176
    .line 1177
    goto :goto_2

    .line 1178
    :catch_0
    move-exception v0

    .line 1179
    goto :goto_3

    .line 1180
    :catch_1
    move-exception v0

    .line 1181
    :goto_3
    invoke-static {}, Ltxe;->a()Ltxc;

    .line 1182
    .line 1183
    .line 1184
    move-result-object v1

    .line 1185
    sget-object v2, Ltxd;->O:Ltxd;

    .line 1186
    .line 1187
    iput-object v2, v1, Ltxc;->a:Ltxd;

    .line 1188
    .line 1189
    const-string v2, "Unable to create symlink"

    .line 1190
    .line 1191
    iput-object v2, v1, Ltxc;->b:Ljava/lang/String;

    .line 1192
    .line 1193
    iput-object v0, v1, Ltxc;->c:Ljava/lang/Throwable;

    .line 1194
    .line 1195
    invoke-virtual {v1}, Ltxc;->a()Ltxe;

    .line 1196
    .line 1197
    .line 1198
    move-result-object v0

    .line 1199
    invoke-static {v0}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 1200
    .line 1201
    .line 1202
    move-result-object v0

    .line 1203
    return-object v0

    .line 1204
    :cond_b
    sget-object v0, Lybx;->a:Lycb;

    .line 1205
    .line 1206
    return-object v0

    .line 1207
    :pswitch_d
    move-object/from16 v1, p1

    .line 1208
    .line 1209
    check-cast v1, Ljava/lang/Void;

    .line 1210
    .line 1211
    iget-object v1, v0, Lqbl;->b:Ljava/lang/Object;

    .line 1212
    .line 1213
    check-cast v1, Lubv;

    .line 1214
    .line 1215
    iget-object v1, v1, Lubv;->h:Ljava/lang/Object;

    .line 1216
    .line 1217
    check-cast v1, Lwrk;

    .line 1218
    .line 1219
    invoke-virtual {v1}, Lwrk;->f()Z

    .line 1220
    .line 1221
    .line 1222
    move-result v2

    .line 1223
    if-eqz v2, :cond_c

    .line 1224
    .line 1225
    iget-object v2, v0, Lqbl;->a:Ljava/lang/Object;

    .line 1226
    .line 1227
    check-cast v2, Ltxq;

    .line 1228
    .line 1229
    iget v3, v2, Ltxq;->r:I

    .line 1230
    .line 1231
    invoke-static {v3}, Lvki;->I(I)I

    .line 1232
    .line 1233
    .line 1234
    move-result v3

    .line 1235
    if-eqz v3, :cond_c

    .line 1236
    .line 1237
    if-eq v3, v8, :cond_c

    .line 1238
    .line 1239
    iget-object v0, v0, Lqbl;->c:Ljava/lang/Object;

    .line 1240
    .line 1241
    invoke-virtual {v1}, Lwrk;->b()Ljava/lang/Object;

    .line 1242
    .line 1243
    .line 1244
    move-result-object v1

    .line 1245
    check-cast v1, Lwsj;

    .line 1246
    .line 1247
    invoke-interface {v1}, Lwsj;->get()Ljava/lang/Object;

    .line 1248
    .line 1249
    .line 1250
    move-result-object v1

    .line 1251
    check-cast v1, Luem;

    .line 1252
    .line 1253
    iget v2, v2, Ltxq;->r:I

    .line 1254
    .line 1255
    check-cast v0, Ltxx;

    .line 1256
    .line 1257
    iget-object v0, v0, Ltxx;->c:Ljava/lang/String;

    .line 1258
    .line 1259
    invoke-interface {v1}, Luem;->b()Lycb;

    .line 1260
    .line 1261
    .line 1262
    move-result-object v0

    .line 1263
    return-object v0

    .line 1264
    :cond_c
    sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 1265
    .line 1266
    new-instance v1, Lybx;

    .line 1267
    .line 1268
    invoke-direct {v1, v0}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 1269
    .line 1270
    .line 1271
    :goto_4
    move-object v0, v1

    .line 1272
    return-object v0

    .line 1273
    :pswitch_e
    move-object/from16 v2, p1

    .line 1274
    .line 1275
    check-cast v2, Ltxq;

    .line 1276
    .line 1277
    if-nez v2, :cond_d

    .line 1278
    .line 1279
    sget v1, Lucy;->a:I

    .line 1280
    .line 1281
    goto :goto_5

    .line 1282
    :cond_d
    sget v1, Lucy;->a:I

    .line 1283
    .line 1284
    :goto_5
    iget-object v1, v0, Lqbl;->c:Ljava/lang/Object;

    .line 1285
    .line 1286
    iget-object v3, v0, Lqbl;->a:Ljava/lang/Object;

    .line 1287
    .line 1288
    iget-object v0, v0, Lqbl;->b:Ljava/lang/Object;

    .line 1289
    .line 1290
    check-cast v3, Ltxi;

    .line 1291
    .line 1292
    iget-boolean v5, v3, Ltxi;->e:Z

    .line 1293
    .line 1294
    iget-boolean v4, v3, Ltxi;->d:Z

    .line 1295
    .line 1296
    check-cast v0, Ltyt;

    .line 1297
    .line 1298
    check-cast v1, Ltxx;

    .line 1299
    .line 1300
    const/4 v3, 0x1

    .line 1301
    invoke-virtual/range {v0 .. v5}, Ltyt;->d(Ltxx;Ltxq;ZZZ)Lycb;

    .line 1302
    .line 1303
    .line 1304
    move-result-object v0

    .line 1305
    return-object v0

    .line 1306
    :pswitch_f
    move-object/from16 v1, p1

    .line 1307
    .line 1308
    check-cast v1, Lrwu;

    .line 1309
    .line 1310
    sget-object v2, Lrsf;->a:Lnik;

    .line 1311
    .line 1312
    new-instance v3, Lrsd;

    .line 1313
    .line 1314
    iget-object v4, v0, Lqbl;->a:Ljava/lang/Object;

    .line 1315
    .line 1316
    invoke-direct {v3, v4, v9}, Lrsd;-><init>(Ljava/lang/Object;I)V

    .line 1317
    .line 1318
    .line 1319
    invoke-virtual {v2, v3}, Lnik;->a(Lwsj;)Ljava/lang/Object;

    .line 1320
    .line 1321
    .line 1322
    move-result-object v2

    .line 1323
    check-cast v2, Lnja;

    .line 1324
    .line 1325
    iget-object v3, v0, Lqbl;->c:Ljava/lang/Object;

    .line 1326
    .line 1327
    iget-object v0, v0, Lqbl;->b:Ljava/lang/Object;

    .line 1328
    .line 1329
    check-cast v0, Ljava/lang/String;

    .line 1330
    .line 1331
    invoke-virtual {v2, v0, v1, v3}, Lnja;->c(Ljava/lang/String;Ljava/lang/Object;Lyce;)Lycb;

    .line 1332
    .line 1333
    .line 1334
    move-result-object v0

    .line 1335
    return-object v0

    .line 1336
    :pswitch_10
    move-object/from16 v2, p1

    .line 1337
    .line 1338
    check-cast v2, Lmgt;

    .line 1339
    .line 1340
    iget-object v1, v0, Lqbl;->a:Ljava/lang/Object;

    .line 1341
    .line 1342
    iget-object v3, v0, Lqbl;->b:Ljava/lang/Object;

    .line 1343
    .line 1344
    iget-object v0, v0, Lqbl;->c:Ljava/lang/Object;

    .line 1345
    .line 1346
    move-object v4, v0

    .line 1347
    new-instance v0, Lquw;

    .line 1348
    .line 1349
    check-cast v4, Lqva;

    .line 1350
    .line 1351
    check-cast v1, Lqur;

    .line 1352
    .line 1353
    const/4 v5, 0x0

    .line 1354
    move-object/from16 v16, v4

    .line 1355
    .line 1356
    move-object v4, v1

    .line 1357
    move-object/from16 v1, v16

    .line 1358
    .line 1359
    invoke-direct/range {v0 .. v5}, Lquw;-><init>(Lqva;Lmgt;Lyce;Lqur;I)V

    .line 1360
    .line 1361
    .line 1362
    invoke-static {v0}, Lbou;->C(Lbdk;)Lycb;

    .line 1363
    .line 1364
    .line 1365
    move-result-object v0

    .line 1366
    return-object v0

    .line 1367
    :pswitch_11
    move-object/from16 v1, p1

    .line 1368
    .line 1369
    check-cast v1, Ltwi;

    .line 1370
    .line 1371
    iget-object v2, v0, Lqbl;->b:Ljava/lang/Object;

    .line 1372
    .line 1373
    if-eqz v1, :cond_e

    .line 1374
    .line 1375
    iget v3, v1, Ltwi;->f:I

    .line 1376
    .line 1377
    move-object v4, v2

    .line 1378
    check-cast v4, Ltwu;

    .line 1379
    .line 1380
    iget v5, v4, Ltwu;->e:I

    .line 1381
    .line 1382
    if-ne v3, v5, :cond_e

    .line 1383
    .line 1384
    sget-object v0, Lqbz;->a:Lxhg;

    .line 1385
    .line 1386
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 1387
    .line 1388
    .line 1389
    move-result-object v0

    .line 1390
    check-cast v0, Lxhd;

    .line 1391
    .line 1392
    const/16 v2, 0x62

    .line 1393
    .line 1394
    const-string v3, "ManifestedDataDownloader.java"

    .line 1395
    .line 1396
    const-string v5, "com/google/android/libraries/inputmethod/mdd/ManifestedDataDownloader"

    .line 1397
    .line 1398
    const-string v6, "checkVersionAndDownload"

    .line 1399
    .line 1400
    invoke-interface {v0, v5, v6, v2, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1401
    .line 1402
    .line 1403
    move-result-object v0

    .line 1404
    check-cast v0, Lxhd;

    .line 1405
    .line 1406
    iget-object v2, v4, Ltwu;->c:Ljava/lang/String;

    .line 1407
    .line 1408
    iget v3, v4, Ltwu;->e:I

    .line 1409
    .line 1410
    const-string v4, "filegroup %s with version %d is already downloaded"

    .line 1411
    .line 1412
    invoke-interface {v0, v4, v2, v3}, Lxhd;->G(Ljava/lang/String;Ljava/lang/Object;I)V

    .line 1413
    .line 1414
    .line 1415
    new-instance v0, Lybx;

    .line 1416
    .line 1417
    invoke-direct {v0, v1}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 1418
    .line 1419
    .line 1420
    return-object v0

    .line 1421
    :cond_e
    iget-object v1, v0, Lqbl;->a:Ljava/lang/Object;

    .line 1422
    .line 1423
    iget-object v0, v0, Lqbl;->c:Ljava/lang/Object;

    .line 1424
    .line 1425
    check-cast v0, Lqbz;

    .line 1426
    .line 1427
    iget-object v0, v0, Lqbz;->d:Lqbo;

    .line 1428
    .line 1429
    check-cast v1, Lqbp;

    .line 1430
    .line 1431
    check-cast v2, Ltwu;

    .line 1432
    .line 1433
    invoke-virtual {v0, v2, v1}, Lqbo;->c(Ltwu;Lqbp;)Lycb;

    .line 1434
    .line 1435
    .line 1436
    move-result-object v0

    .line 1437
    return-object v0

    .line 1438
    :pswitch_12
    move-object/from16 v13, p1

    .line 1439
    .line 1440
    check-cast v13, Lxaf;

    .line 1441
    .line 1442
    iget-object v1, v0, Lqbl;->a:Ljava/lang/Object;

    .line 1443
    .line 1444
    move-object v3, v1

    .line 1445
    check-cast v3, Lcvx;

    .line 1446
    .line 1447
    iget-object v3, v3, Lcvx;->a:Landroid/content/Context;

    .line 1448
    .line 1449
    new-instance v4, Ljava/io/File;

    .line 1450
    .line 1451
    new-instance v6, Ljava/io/File;

    .line 1452
    .line 1453
    invoke-virtual {v3}, Landroid/content/Context;->getFilesDir()Ljava/io/File;

    .line 1454
    .line 1455
    .line 1456
    move-result-object v3

    .line 1457
    const-string v7, "contentsuggestion"

    .line 1458
    .line 1459
    invoke-direct {v6, v3, v7}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 1460
    .line 1461
    .line 1462
    const-string v3, "keywords_requiring_update"

    .line 1463
    .line 1464
    invoke-direct {v4, v6, v3}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 1465
    .line 1466
    .line 1467
    move-object v11, v1

    .line 1468
    check-cast v11, Lcom/google/android/apps/inputmethod/libs/expression/contentcache/ContentDownloadWorker;

    .line 1469
    .line 1470
    iget-object v1, v11, Lcom/google/android/apps/inputmethod/libs/expression/contentcache/ContentDownloadWorker;->u:Lqhw;

    .line 1471
    .line 1472
    invoke-static {v4, v1}, Lgmc;->a(Ljava/io/File;Lqhw;)Lxaf;

    .line 1473
    .line 1474
    .line 1475
    move-result-object v1

    .line 1476
    iput-object v1, v11, Lcom/google/android/apps/inputmethod/libs/expression/contentcache/ContentDownloadWorker;->q:Lxaf;

    .line 1477
    .line 1478
    new-instance v1, Lwza;

    .line 1479
    .line 1480
    invoke-direct {v1, v5}, Lwza;-><init>(I)V

    .line 1481
    .line 1482
    .line 1483
    iget-object v3, v11, Lcom/google/android/apps/inputmethod/libs/expression/contentcache/ContentDownloadWorker;->q:Lxaf;

    .line 1484
    .line 1485
    invoke-virtual {v3}, Lxaf;->k()Lxfo;

    .line 1486
    .line 1487
    .line 1488
    move-result-object v3

    .line 1489
    :goto_6
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 1490
    .line 1491
    .line 1492
    move-result v4

    .line 1493
    if-eqz v4, :cond_10

    .line 1494
    .line 1495
    iget-object v4, v0, Lqbl;->b:Ljava/lang/Object;

    .line 1496
    .line 1497
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 1498
    .line 1499
    .line 1500
    move-result-object v5

    .line 1501
    check-cast v5, Ljava/lang/String;

    .line 1502
    .line 1503
    check-cast v4, Lxaf;

    .line 1504
    .line 1505
    invoke-virtual {v4, v5}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 1506
    .line 1507
    .line 1508
    move-result v4

    .line 1509
    if-eqz v4, :cond_f

    .line 1510
    .line 1511
    iget-object v4, v11, Lcom/google/android/apps/inputmethod/libs/expression/contentcache/ContentDownloadWorker;->l:Lntb;

    .line 1512
    .line 1513
    invoke-interface {v4, v5}, Lntb;->d(Ljava/lang/String;)Lorm;

    .line 1514
    .line 1515
    .line 1516
    move-result-object v4

    .line 1517
    invoke-virtual {v1, v5, v4}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 1518
    .line 1519
    .line 1520
    goto :goto_7

    .line 1521
    :cond_f
    iget-object v4, v11, Lcom/google/android/apps/inputmethod/libs/expression/contentcache/ContentDownloadWorker;->m:Lntb;

    .line 1522
    .line 1523
    invoke-interface {v4, v5}, Lntb;->d(Ljava/lang/String;)Lorm;

    .line 1524
    .line 1525
    .line 1526
    move-result-object v4

    .line 1527
    invoke-virtual {v1, v5, v4}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 1528
    .line 1529
    .line 1530
    :goto_7
    goto :goto_6

    .line 1531
    :cond_10
    iget-object v0, v0, Lqbl;->c:Ljava/lang/Object;

    .line 1532
    .line 1533
    invoke-virtual {v1, v8}, Lwza;->f(Z)Lwze;

    .line 1534
    .line 1535
    .line 1536
    move-result-object v15

    .line 1537
    invoke-virtual {v15}, Lwze;->d()Lwyn;

    .line 1538
    .line 1539
    .line 1540
    move-result-object v14

    .line 1541
    sget-object v1, Lorm;->a:Lxhg;

    .line 1542
    .line 1543
    new-instance v1, Llut;

    .line 1544
    .line 1545
    new-instance v3, Laccp;

    .line 1546
    .line 1547
    invoke-static {v14}, Lwyx;->j(Ljava/lang/Iterable;)Lwyx;

    .line 1548
    .line 1549
    .line 1550
    move-result-object v4

    .line 1551
    invoke-direct {v3, v9, v4}, Laccp;-><init>(ZLwyx;)V

    .line 1552
    .line 1553
    .line 1554
    invoke-direct {v1, v3, v2}, Llut;-><init>(Ljava/lang/Object;[B)V

    .line 1555
    .line 1556
    .line 1557
    new-instance v10, Lgls;

    .line 1558
    .line 1559
    move-object v12, v0

    .line 1560
    check-cast v12, Lwyz;

    .line 1561
    .line 1562
    invoke-direct/range {v10 .. v15}, Lgls;-><init>(Lcom/google/android/apps/inputmethod/libs/expression/contentcache/ContentDownloadWorker;Lwyz;Lxaf;Lwyn;Lwze;)V

    .line 1563
    .line 1564
    .line 1565
    iget-object v0, v11, Lcom/google/android/apps/inputmethod/libs/expression/contentcache/ContentDownloadWorker;->k:Lycf;

    .line 1566
    .line 1567
    invoke-virtual {v1, v10, v0}, Llut;->l(Ljava/util/concurrent/Callable;Ljava/util/concurrent/Executor;)Lorm;

    .line 1568
    .line 1569
    .line 1570
    move-result-object v0

    .line 1571
    goto :goto_9

    .line 1572
    :pswitch_13
    move-object/from16 v1, p1

    .line 1573
    .line 1574
    check-cast v1, Ljava/lang/Boolean;

    .line 1575
    .line 1576
    iget-object v1, v0, Lqbl;->c:Ljava/lang/Object;

    .line 1577
    .line 1578
    iget-object v2, v0, Lqbl;->b:Ljava/lang/Object;

    .line 1579
    .line 1580
    iget-object v0, v0, Lqbl;->a:Ljava/lang/Object;

    .line 1581
    .line 1582
    check-cast v0, Lqbo;

    .line 1583
    .line 1584
    check-cast v2, Ltwu;

    .line 1585
    .line 1586
    check-cast v1, Lqbp;

    .line 1587
    .line 1588
    invoke-virtual {v0, v2, v1}, Lqbo;->b(Ltwu;Lqbp;)Lycb;

    .line 1589
    .line 1590
    .line 1591
    move-result-object v0

    .line 1592
    goto :goto_9

    .line 1593
    :cond_11
    :goto_8
    iget-object v1, v0, Lqbl;->c:Ljava/lang/Object;

    .line 1594
    .line 1595
    iget-object v0, v0, Lqbl;->b:Ljava/lang/Object;

    .line 1596
    .line 1597
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 1598
    .line 1599
    .line 1600
    move-result-object v2

    .line 1601
    check-cast v2, Ltyb;

    .line 1602
    .line 1603
    check-cast v1, Ltya;

    .line 1604
    .line 1605
    invoke-interface {v0, v1, v2}, Lubx;->h(Ltya;Ltyb;)Lycb;

    .line 1606
    .line 1607
    .line 1608
    move-result-object v0

    .line 1609
    :goto_9
    return-object v0

    .line 1610
    nop

    .line 1611
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_13
        :pswitch_12
        :pswitch_11
        :pswitch_10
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
