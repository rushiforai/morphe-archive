.class public final Lthl;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxw;


# instance fields
.field a:Ljava/lang/Object;

.field b:Ljava/lang/Object;

.field c:Ljava/lang/Object;

.field d:Ljava/lang/Object;

.field e:I

.field final synthetic f:Lthm;

.field final synthetic g:Ladhd;

.field private synthetic h:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lthm;Ladhd;Lacvx;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lthl;->f:Lthm;

    .line 2
    .line 3
    iput-object p2, p0, Lthl;->g:Ladhd;

    .line 4
    .line 5
    const/4 p1, 0x2

    .line 6
    invoke-direct {p0, p1, p3}, Lacws;-><init>(ILacvx;)V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final bridge synthetic a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 0

    .line 1
    check-cast p1, Ladgp;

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
    check-cast p0, Lthl;

    .line 12
    .line 13
    invoke-virtual {p0, p1}, Lthl;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 18

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    sget-object v2, Lacwf;->a:Lacwf;

    .line 4
    .line 5
    iget v0, v1, Lthl;->e:I

    .line 6
    .line 7
    const-string v3, "LibOggOpusEncoder.kt"

    .line 8
    .line 9
    const/16 v4, 0x54

    .line 10
    .line 11
    const/4 v5, 0x3

    .line 12
    const/4 v6, 0x2

    .line 13
    const/4 v7, 0x4

    .line 14
    const/4 v8, 0x0

    .line 15
    const/4 v9, 0x1

    .line 16
    const/4 v10, 0x0

    .line 17
    if-eqz v0, :cond_3

    .line 18
    .line 19
    if-eq v0, v9, :cond_2

    .line 20
    .line 21
    if-eq v0, v6, :cond_1

    .line 22
    .line 23
    if-ne v0, v5, :cond_0

    .line 24
    .line 25
    invoke-static/range {p1 .. p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 26
    .line 27
    .line 28
    goto/16 :goto_3

    .line 29
    .line 30
    :cond_0
    iget-object v0, v1, Lthl;->h:Ljava/lang/Object;

    .line 31
    .line 32
    check-cast v0, Ljava/lang/Throwable;

    .line 33
    .line 34
    invoke-static/range {p1 .. p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 35
    .line 36
    .line 37
    goto/16 :goto_7

    .line 38
    .line 39
    :cond_1
    iget-object v6, v1, Lthl;->d:Ljava/lang/Object;

    .line 40
    .line 41
    iget-object v11, v1, Lthl;->c:Ljava/lang/Object;

    .line 42
    .line 43
    iget-object v12, v1, Lthl;->b:Ljava/lang/Object;

    .line 44
    .line 45
    iget-object v13, v1, Lthl;->a:Ljava/lang/Object;

    .line 46
    .line 47
    iget-object v0, v1, Lthl;->h:Ljava/lang/Object;

    .line 48
    .line 49
    move-object v14, v0

    .line 50
    check-cast v14, Lacxw;

    .line 51
    .line 52
    :try_start_0
    invoke-static/range {p1 .. p1}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 53
    .line 54
    .line 55
    goto/16 :goto_1

    .line 56
    .line 57
    :catchall_0
    move-exception v0

    .line 58
    goto/16 :goto_5

    .line 59
    .line 60
    :cond_2
    iget-object v0, v1, Lthl;->h:Ljava/lang/Object;

    .line 61
    .line 62
    check-cast v0, Lacxw;

    .line 63
    .line 64
    invoke-static/range {p1 .. p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 65
    .line 66
    .line 67
    move-object v13, v0

    .line 68
    move-object/from16 v0, p1

    .line 69
    .line 70
    goto :goto_0

    .line 71
    :cond_3
    invoke-static/range {p1 .. p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 72
    .line 73
    .line 74
    iget-object v0, v1, Lthl;->h:Ljava/lang/Object;

    .line 75
    .line 76
    check-cast v0, Ladgp;

    .line 77
    .line 78
    new-instance v11, Lcka;

    .line 79
    .line 80
    invoke-direct {v11, v0, v10, v7}, Lcka;-><init>(Ladgp;Lacvx;I)V

    .line 81
    .line 82
    .line 83
    iget-object v0, v1, Lthl;->f:Lthm;

    .line 84
    .line 85
    iput-object v11, v1, Lthl;->h:Ljava/lang/Object;

    .line 86
    .line 87
    iput v9, v1, Lthl;->e:I

    .line 88
    .line 89
    new-instance v12, Ljdo;

    .line 90
    .line 91
    invoke-direct {v12, v10, v7, v10}, Ljdo;-><init>(Lacvx;I[I)V

    .line 92
    .line 93
    .line 94
    iget-object v0, v0, Lthm;->c:Lacwc;

    .line 95
    .line 96
    invoke-static {v0, v12, v1}, Lacyz;->j(Lacwc;Lacxw;Lacvx;)Ljava/lang/Object;

    .line 97
    .line 98
    .line 99
    move-result-object v0

    .line 100
    if-eq v0, v2, :cond_6

    .line 101
    .line 102
    move-object v13, v11

    .line 103
    :goto_0
    move-object v11, v0

    .line 104
    check-cast v11, Lcom/google/audio/hearing/common/OggOpusEncoder;

    .line 105
    .line 106
    new-instance v12, Ljava/lang/Object;

    .line 107
    .line 108
    invoke-direct {v12}, Ljava/lang/Object;-><init>()V

    .line 109
    .line 110
    .line 111
    new-instance v14, Lacyu;

    .line 112
    .line 113
    invoke-direct {v14}, Ljava/lang/Object;-><init>()V

    .line 114
    .line 115
    .line 116
    new-instance v15, Lacyu;

    .line 117
    .line 118
    invoke-direct {v15}, Ljava/lang/Object;-><init>()V

    .line 119
    .line 120
    .line 121
    :try_start_1
    monitor-enter v12
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_4

    .line 122
    :try_start_2
    invoke-virtual {v11, v9}, Lcom/google/audio/hearing/common/OggOpusEncoder;->c(I)V

    .line 123
    .line 124
    .line 125
    iput-boolean v9, v14, Lacyu;->a:Z
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_2

    .line 126
    .line 127
    :try_start_3
    monitor-exit v12

    .line 128
    iget-object v0, v1, Lthl;->g:Ladhd;

    .line 129
    .line 130
    iget-object v7, v1, Lthl;->f:Lthm;

    .line 131
    .line 132
    iget-object v7, v7, Lthm;->b:Lthi;

    .line 133
    .line 134
    iget v7, v7, Lthi;->a:I

    .line 135
    .line 136
    invoke-static {v0, v7}, Lswy;->a(Ladhd;I)Ladhd;

    .line 137
    .line 138
    .line 139
    move-result-object v0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_4

    .line 140
    move-object/from16 v16, v11

    .line 141
    .line 142
    :try_start_4
    new-instance v11, Lthj;

    .line 143
    .line 144
    invoke-direct/range {v11 .. v16}, Lthj;-><init>(Ljava/lang/Object;Lacxw;Lacyu;Lacyu;Lcom/google/audio/hearing/common/OggOpusEncoder;)V
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 145
    .line 146
    .line 147
    move-object v7, v11

    .line 148
    move-object v11, v13

    .line 149
    move-object/from16 v13, v16

    .line 150
    .line 151
    :try_start_5
    iput-object v11, v1, Lthl;->h:Ljava/lang/Object;

    .line 152
    .line 153
    iput-object v13, v1, Lthl;->a:Ljava/lang/Object;

    .line 154
    .line 155
    iput-object v12, v1, Lthl;->b:Ljava/lang/Object;

    .line 156
    .line 157
    iput-object v14, v1, Lthl;->c:Ljava/lang/Object;

    .line 158
    .line 159
    iput-object v15, v1, Lthl;->d:Ljava/lang/Object;

    .line 160
    .line 161
    iput v6, v1, Lthl;->e:I

    .line 162
    .line 163
    invoke-interface {v0, v7, v1}, Ladhd;->jS(Ladhe;Lacvx;)Ljava/lang/Object;

    .line 164
    .line 165
    .line 166
    move-result-object v0
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_3

    .line 167
    if-eq v0, v2, :cond_6

    .line 168
    .line 169
    move-object v6, v14

    .line 170
    move-object v14, v11

    .line 171
    move-object v11, v6

    .line 172
    move-object v6, v15

    .line 173
    :goto_1
    monitor-enter v12

    .line 174
    :try_start_6
    check-cast v11, Lacyu;

    .line 175
    .line 176
    iget-boolean v0, v11, Lacyu;->a:Z

    .line 177
    .line 178
    if-eqz v0, :cond_4

    .line 179
    .line 180
    move-object v0, v6

    .line 181
    check-cast v0, Lacyu;

    .line 182
    .line 183
    iget-boolean v0, v0, Lacyu;->a:Z

    .line 184
    .line 185
    if-nez v0, :cond_4

    .line 186
    .line 187
    check-cast v6, Lacyu;

    .line 188
    .line 189
    iput-boolean v9, v6, Lacyu;->a:Z
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_5

    .line 190
    .line 191
    :try_start_7
    check-cast v13, Lcom/google/audio/hearing/common/OggOpusEncoder;

    .line 192
    .line 193
    invoke-virtual {v13}, Lcom/google/audio/hearing/common/OggOpusEncoder;->a()[B

    .line 194
    .line 195
    .line 196
    move-result-object v0
    :try_end_7
    .catch Ljava/lang/Exception; {:try_start_7 .. :try_end_7} :catch_0
    .catchall {:try_start_7 .. :try_end_7} :catchall_5

    .line 197
    goto :goto_2

    .line 198
    :catch_0
    move-exception v0

    .line 199
    :try_start_8
    sget-object v6, Lthm;->a:Lxhg;

    .line 200
    .line 201
    invoke-virtual {v6}, Lxgw;->d()Lxhu;

    .line 202
    .line 203
    .line 204
    move-result-object v6

    .line 205
    check-cast v6, Lxhd;

    .line 206
    .line 207
    invoke-interface {v6, v0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 208
    .line 209
    .line 210
    move-result-object v0

    .line 211
    const-string v6, "com/google/android/libraries/inputmethod/voice/smartdictation/service/s3/audio/LibOggOpusEncoder"

    .line 212
    .line 213
    const-string v7, "encode$<anonymous>$<anonymous>"

    .line 214
    .line 215
    invoke-interface {v0, v6, v7, v4, v3}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 216
    .line 217
    .line 218
    move-result-object v0

    .line 219
    check-cast v0, Lxhd;

    .line 220
    .line 221
    const-string v3, "Error flushing OggOpus encoder. [SD]"

    .line 222
    .line 223
    invoke-interface {v0, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 224
    .line 225
    .line 226
    new-array v0, v8, [B

    .line 227
    .line 228
    goto :goto_2

    .line 229
    :cond_4
    check-cast v6, Lacyu;

    .line 230
    .line 231
    iput-boolean v9, v6, Lacyu;->a:Z

    .line 232
    .line 233
    new-array v0, v8, [B
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_5

    .line 234
    .line 235
    :goto_2
    monitor-exit v12

    .line 236
    sget-object v3, Ladel;->a:Ladel;

    .line 237
    .line 238
    new-instance v4, Lthk;

    .line 239
    .line 240
    invoke-direct {v4, v14, v0, v10, v8}, Lthk;-><init>(Lacxw;[BLacvx;I)V

    .line 241
    .line 242
    .line 243
    iput-object v10, v1, Lthl;->h:Ljava/lang/Object;

    .line 244
    .line 245
    iput-object v10, v1, Lthl;->a:Ljava/lang/Object;

    .line 246
    .line 247
    iput-object v10, v1, Lthl;->b:Ljava/lang/Object;

    .line 248
    .line 249
    iput-object v10, v1, Lthl;->c:Ljava/lang/Object;

    .line 250
    .line 251
    iput-object v10, v1, Lthl;->d:Ljava/lang/Object;

    .line 252
    .line 253
    iput v5, v1, Lthl;->e:I

    .line 254
    .line 255
    invoke-static {v3, v4, v1}, Lacyz;->j(Lacwc;Lacxw;Lacvx;)Ljava/lang/Object;

    .line 256
    .line 257
    .line 258
    move-result-object v0

    .line 259
    if-eq v0, v2, :cond_6

    .line 260
    .line 261
    :goto_3
    sget-object v2, Lactx;->a:Lactx;

    .line 262
    .line 263
    goto :goto_8

    .line 264
    :catchall_1
    move-exception v0

    .line 265
    move-object v11, v13

    .line 266
    move-object/from16 v13, v16

    .line 267
    .line 268
    goto :goto_4

    .line 269
    :catchall_2
    move-exception v0

    .line 270
    move-object/from16 v17, v13

    .line 271
    .line 272
    move-object v13, v11

    .line 273
    move-object/from16 v11, v17

    .line 274
    .line 275
    :try_start_9
    monitor-exit v12

    .line 276
    throw v0
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_3

    .line 277
    :catchall_3
    move-exception v0

    .line 278
    goto :goto_4

    .line 279
    :catchall_4
    move-exception v0

    .line 280
    move-object/from16 v17, v13

    .line 281
    .line 282
    move-object v13, v11

    .line 283
    move-object/from16 v11, v17

    .line 284
    .line 285
    :goto_4
    move-object v5, v14

    .line 286
    move-object v14, v11

    .line 287
    move-object v11, v5

    .line 288
    move-object v6, v15

    .line 289
    :goto_5
    move-object v5, v0

    .line 290
    monitor-enter v12

    .line 291
    :try_start_a
    check-cast v11, Lacyu;

    .line 292
    .line 293
    iget-boolean v0, v11, Lacyu;->a:Z

    .line 294
    .line 295
    if-eqz v0, :cond_5

    .line 296
    .line 297
    move-object v0, v6

    .line 298
    check-cast v0, Lacyu;

    .line 299
    .line 300
    iget-boolean v0, v0, Lacyu;->a:Z

    .line 301
    .line 302
    if-nez v0, :cond_5

    .line 303
    .line 304
    check-cast v6, Lacyu;

    .line 305
    .line 306
    iput-boolean v9, v6, Lacyu;->a:Z
    :try_end_a
    .catchall {:try_start_a .. :try_end_a} :catchall_5

    .line 307
    .line 308
    :try_start_b
    check-cast v13, Lcom/google/audio/hearing/common/OggOpusEncoder;

    .line 309
    .line 310
    invoke-virtual {v13}, Lcom/google/audio/hearing/common/OggOpusEncoder;->a()[B

    .line 311
    .line 312
    .line 313
    move-result-object v0
    :try_end_b
    .catch Ljava/lang/Exception; {:try_start_b .. :try_end_b} :catch_1
    .catchall {:try_start_b .. :try_end_b} :catchall_5

    .line 314
    goto :goto_6

    .line 315
    :catch_1
    move-exception v0

    .line 316
    :try_start_c
    sget-object v6, Lthm;->a:Lxhg;

    .line 317
    .line 318
    invoke-virtual {v6}, Lxgw;->d()Lxhu;

    .line 319
    .line 320
    .line 321
    move-result-object v6

    .line 322
    check-cast v6, Lxhd;

    .line 323
    .line 324
    invoke-interface {v6, v0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 325
    .line 326
    .line 327
    move-result-object v0

    .line 328
    const-string v6, "com/google/android/libraries/inputmethod/voice/smartdictation/service/s3/audio/LibOggOpusEncoder"

    .line 329
    .line 330
    const-string v7, "encode$<anonymous>$<anonymous>"

    .line 331
    .line 332
    invoke-interface {v0, v6, v7, v4, v3}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 333
    .line 334
    .line 335
    move-result-object v0

    .line 336
    check-cast v0, Lxhd;

    .line 337
    .line 338
    const-string v3, "Error flushing OggOpus encoder. [SD]"

    .line 339
    .line 340
    invoke-interface {v0, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 341
    .line 342
    .line 343
    new-array v0, v8, [B

    .line 344
    .line 345
    goto :goto_6

    .line 346
    :cond_5
    check-cast v6, Lacyu;

    .line 347
    .line 348
    iput-boolean v9, v6, Lacyu;->a:Z

    .line 349
    .line 350
    new-array v0, v8, [B
    :try_end_c
    .catchall {:try_start_c .. :try_end_c} :catchall_5

    .line 351
    .line 352
    :goto_6
    monitor-exit v12

    .line 353
    sget-object v3, Ladel;->a:Ladel;

    .line 354
    .line 355
    new-instance v4, Lthk;

    .line 356
    .line 357
    invoke-direct {v4, v14, v0, v10, v8}, Lthk;-><init>(Lacxw;[BLacvx;I)V

    .line 358
    .line 359
    .line 360
    iput-object v5, v1, Lthl;->h:Ljava/lang/Object;

    .line 361
    .line 362
    iput-object v10, v1, Lthl;->a:Ljava/lang/Object;

    .line 363
    .line 364
    iput-object v10, v1, Lthl;->b:Ljava/lang/Object;

    .line 365
    .line 366
    iput-object v10, v1, Lthl;->c:Ljava/lang/Object;

    .line 367
    .line 368
    iput-object v10, v1, Lthl;->d:Ljava/lang/Object;

    .line 369
    .line 370
    const/4 v6, 0x4

    .line 371
    iput v6, v1, Lthl;->e:I

    .line 372
    .line 373
    invoke-static {v3, v4, v1}, Lacyz;->j(Lacwc;Lacxw;Lacvx;)Ljava/lang/Object;

    .line 374
    .line 375
    .line 376
    move-result-object v0

    .line 377
    if-eq v0, v2, :cond_6

    .line 378
    .line 379
    move-object v0, v5

    .line 380
    :goto_7
    throw v0

    .line 381
    :catchall_5
    move-exception v0

    .line 382
    monitor-exit v12

    .line 383
    throw v0

    .line 384
    :cond_6
    :goto_8
    return-object v2
.end method

.method public final c(Ljava/lang/Object;Lacvx;)Lacvx;
    .locals 2

    .line 1
    new-instance v0, Lthl;

    .line 2
    .line 3
    iget-object v1, p0, Lthl;->f:Lthm;

    .line 4
    .line 5
    iget-object p0, p0, Lthl;->g:Ladhd;

    .line 6
    .line 7
    invoke-direct {v0, v1, p0, p2}, Lthl;-><init>(Lthm;Ladhd;Lacvx;)V

    .line 8
    .line 9
    .line 10
    iput-object p1, v0, Lthl;->h:Ljava/lang/Object;

    .line 11
    .line 12
    return-object v0
.end method
