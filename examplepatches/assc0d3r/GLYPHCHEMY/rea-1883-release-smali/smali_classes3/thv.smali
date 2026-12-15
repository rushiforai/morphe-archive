.class public final Lthv;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxw;


# instance fields
.field a:Ljava/lang/Object;

.field b:I

.field final synthetic c:Lthw;

.field private synthetic d:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lthw;Lacvx;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lthv;->c:Lthw;

    .line 2
    .line 3
    const/4 p1, 0x2

    .line 4
    invoke-direct {p0, p1, p2}, Lacws;-><init>(ILacvx;)V

    .line 5
    .line 6
    .line 7
    return-void
.end method


# virtual methods
.method public final bridge synthetic a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 0

    .line 1
    check-cast p1, Ladhe;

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
    check-cast p0, Lthv;

    .line 12
    .line 13
    invoke-virtual {p0, p1}, Lthv;->b(Ljava/lang/Object;)Ljava/lang/Object;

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
    move-object/from16 v0, p0

    .line 2
    .line 3
    sget-object v1, Lacwf;->a:Lacwf;

    .line 4
    .line 5
    iget v2, v0, Lthv;->b:I

    .line 6
    .line 7
    const/4 v3, 0x3

    .line 8
    const/4 v4, 0x2

    .line 9
    const-string v5, "s3RequestFlow$<anonymous>"

    .line 10
    .line 11
    const-string v6, "com/google/android/libraries/inputmethod/voice/smartdictation/service/s3/connection/S3AsrConnectionImpl"

    .line 12
    .line 13
    const/4 v7, 0x1

    .line 14
    const/4 v8, 0x0

    .line 15
    const-string v9, "S3AsrConnectionImpl.kt"

    .line 16
    .line 17
    if-eqz v2, :cond_3

    .line 18
    .line 19
    if-eq v2, v7, :cond_2

    .line 20
    .line 21
    if-eq v2, v4, :cond_1

    .line 22
    .line 23
    if-eq v2, v3, :cond_0

    .line 24
    .line 25
    invoke-static/range {p1 .. p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 26
    .line 27
    .line 28
    goto/16 :goto_6

    .line 29
    .line 30
    :cond_0
    iget-object v2, v0, Lthv;->d:Ljava/lang/Object;

    .line 31
    .line 32
    check-cast v2, Ladhe;

    .line 33
    .line 34
    invoke-static/range {p1 .. p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 35
    .line 36
    .line 37
    goto/16 :goto_5

    .line 38
    .line 39
    :cond_1
    iget-object v2, v0, Lthv;->a:Ljava/lang/Object;

    .line 40
    .line 41
    iget-object v4, v0, Lthv;->d:Ljava/lang/Object;

    .line 42
    .line 43
    check-cast v4, Ladhe;

    .line 44
    .line 45
    invoke-static/range {p1 .. p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 46
    .line 47
    .line 48
    move-object v13, v2

    .line 49
    move-object v2, v4

    .line 50
    goto :goto_2

    .line 51
    :cond_2
    iget-object v2, v0, Lthv;->a:Ljava/lang/Object;

    .line 52
    .line 53
    iget-object v10, v0, Lthv;->d:Ljava/lang/Object;

    .line 54
    .line 55
    check-cast v10, Ladhe;

    .line 56
    .line 57
    invoke-static/range {p1 .. p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 58
    .line 59
    .line 60
    move-object v13, v2

    .line 61
    move-object/from16 v2, p1

    .line 62
    .line 63
    goto :goto_1

    .line 64
    :cond_3
    invoke-static/range {p1 .. p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 65
    .line 66
    .line 67
    iget-object v2, v0, Lthv;->d:Ljava/lang/Object;

    .line 68
    .line 69
    move-object v10, v2

    .line 70
    check-cast v10, Ladhe;

    .line 71
    .line 72
    sget-object v2, Lthw;->a:Lxhg;

    .line 73
    .line 74
    invoke-virtual {v2}, Lxgw;->b()Lxhu;

    .line 75
    .line 76
    .line 77
    move-result-object v2

    .line 78
    const/16 v11, 0x5d

    .line 79
    .line 80
    invoke-interface {v2, v6, v5, v11, v9}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 81
    .line 82
    .line 83
    move-result-object v2

    .line 84
    check-cast v2, Lxhd;

    .line 85
    .line 86
    const-string v11, "#s3RequestFlow [SD]"

    .line 87
    .line 88
    invoke-interface {v2, v11}, Lxhd;->t(Ljava/lang/String;)V

    .line 89
    .line 90
    .line 91
    iget-object v2, v0, Lthv;->c:Lthw;

    .line 92
    .line 93
    iget-object v11, v2, Lthw;->d:Lesx;

    .line 94
    .line 95
    iget-boolean v11, v11, Lesx;->K:Z

    .line 96
    .line 97
    if-eqz v11, :cond_4

    .line 98
    .line 99
    iget-object v11, v2, Lthw;->g:Lmph;

    .line 100
    .line 101
    invoke-interface {v11}, Lmph;->a()J

    .line 102
    .line 103
    .line 104
    move-result-wide v11

    .line 105
    new-instance v13, Ljava/lang/Long;

    .line 106
    .line 107
    invoke-direct {v13, v11, v12}, Ljava/lang/Long;-><init>(J)V

    .line 108
    .line 109
    .line 110
    goto :goto_0

    .line 111
    :cond_4
    move-object v13, v8

    .line 112
    :goto_0
    iput-object v10, v0, Lthv;->d:Ljava/lang/Object;

    .line 113
    .line 114
    iput-object v13, v0, Lthv;->a:Ljava/lang/Object;

    .line 115
    .line 116
    iput v7, v0, Lthv;->b:I

    .line 117
    .line 118
    invoke-virtual {v2, v13, v0}, Lthw;->b(Ljava/lang/Long;Lacvx;)Ljava/lang/Object;

    .line 119
    .line 120
    .line 121
    move-result-object v2

    .line 122
    if-eq v2, v1, :cond_8

    .line 123
    .line 124
    :goto_1
    check-cast v2, Labjf;

    .line 125
    .line 126
    iput-object v10, v0, Lthv;->d:Ljava/lang/Object;

    .line 127
    .line 128
    iput-object v13, v0, Lthv;->a:Ljava/lang/Object;

    .line 129
    .line 130
    iput v4, v0, Lthv;->b:I

    .line 131
    .line 132
    invoke-interface {v10, v2, v0}, Ladhe;->a(Ljava/lang/Object;Lacvx;)Ljava/lang/Object;

    .line 133
    .line 134
    .line 135
    move-result-object v2

    .line 136
    if-eq v2, v1, :cond_8

    .line 137
    .line 138
    move-object v2, v10

    .line 139
    :goto_2
    sget-object v4, Lthw;->a:Lxhg;

    .line 140
    .line 141
    invoke-virtual {v4}, Lxgw;->b()Lxhu;

    .line 142
    .line 143
    .line 144
    move-result-object v4

    .line 145
    const/16 v10, 0x61

    .line 146
    .line 147
    invoke-interface {v4, v6, v5, v10, v9}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 148
    .line 149
    .line 150
    move-result-object v4

    .line 151
    check-cast v4, Lxhd;

    .line 152
    .line 153
    const-string v10, "#s3RequestFlow Sent initial request [SD]"

    .line 154
    .line 155
    invoke-interface {v4, v10}, Lxhd;->t(Ljava/lang/String;)V

    .line 156
    .line 157
    .line 158
    new-instance v4, Lacyu;

    .line 159
    .line 160
    invoke-direct {v4}, Ljava/lang/Object;-><init>()V

    .line 161
    .line 162
    .line 163
    iget-object v10, v0, Lthv;->c:Lthw;

    .line 164
    .line 165
    sget-object v11, Lthp;->a:Lxhg;

    .line 166
    .line 167
    invoke-virtual {v11}, Lxgw;->b()Lxhu;

    .line 168
    .line 169
    .line 170
    move-result-object v11

    .line 171
    const/16 v12, 0x2f

    .line 172
    .line 173
    const-string v14, "S3AudioProvider.kt"

    .line 174
    .line 175
    const-string v15, "com/google/android/libraries/inputmethod/voice/smartdictation/service/s3/audio/S3AudioProviderImpl"

    .line 176
    .line 177
    const-string v3, "start"

    .line 178
    .line 179
    invoke-interface {v11, v15, v3, v12, v14}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 180
    .line 181
    .line 182
    move-result-object v3

    .line 183
    check-cast v3, Lxhd;

    .line 184
    .line 185
    const-string v11, "#start [SD]"

    .line 186
    .line 187
    invoke-interface {v3, v11}, Lxhd;->t(Ljava/lang/String;)V

    .line 188
    .line 189
    .line 190
    iget-object v3, v10, Lthw;->h:Ltho;

    .line 191
    .line 192
    new-instance v11, Ladgy;

    .line 193
    .line 194
    check-cast v3, Lthp;

    .line 195
    .line 196
    iget-object v12, v3, Lthp;->d:Ladgf;

    .line 197
    .line 198
    const/4 v14, 0x0

    .line 199
    invoke-direct {v11, v12, v14}, Ladgy;-><init>(Ladgr;Z)V

    .line 200
    .line 201
    .line 202
    new-instance v12, Labx;

    .line 203
    .line 204
    const/16 v15, 0x9

    .line 205
    .line 206
    invoke-direct {v12, v8, v15, v8}, Labx;-><init>(Lacvx;I[[S)V

    .line 207
    .line 208
    .line 209
    new-instance v14, Ljds;

    .line 210
    .line 211
    const/4 v8, 0x5

    .line 212
    invoke-direct {v14, v11, v12, v8}, Ljds;-><init>(Ladhd;Ljava/lang/Object;I)V

    .line 213
    .line 214
    .line 215
    sget-object v8, Lsnk;->al:Lomh;

    .line 216
    .line 217
    invoke-interface {v8}, Lomh;->g()Ljava/lang/Object;

    .line 218
    .line 219
    .line 220
    move-result-object v8

    .line 221
    const-string v11, "getValue(...)"

    .line 222
    .line 223
    invoke-static {v8, v11}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 224
    .line 225
    .line 226
    check-cast v8, Ljava/lang/Boolean;

    .line 227
    .line 228
    invoke-virtual {v8}, Ljava/lang/Boolean;->booleanValue()Z

    .line 229
    .line 230
    .line 231
    move-result v8

    .line 232
    if-eq v7, v8, :cond_5

    .line 233
    .line 234
    const/16 v11, 0x800

    .line 235
    .line 236
    goto :goto_3

    .line 237
    :cond_5
    const/16 v11, 0x780

    .line 238
    .line 239
    :goto_3
    if-eq v7, v8, :cond_6

    .line 240
    .line 241
    const/16 v8, 0x400

    .line 242
    .line 243
    goto :goto_4

    .line 244
    :cond_6
    const/4 v8, 0x0

    .line 245
    :goto_4
    new-instance v12, Lthi;

    .line 246
    .line 247
    invoke-direct {v12, v11, v8}, Lthi;-><init>(II)V

    .line 248
    .line 249
    .line 250
    iget-object v3, v3, Lthp;->f:Lacjv;

    .line 251
    .line 252
    iget-object v3, v3, Lacjv;->a:Ljava/lang/Object;

    .line 253
    .line 254
    check-cast v3, Lucg;

    .line 255
    .line 256
    iget-object v3, v3, Lucg;->a:Ljava/lang/Object;

    .line 257
    .line 258
    check-cast v3, Lucg;

    .line 259
    .line 260
    iget-object v3, v3, Lucg;->a:Ljava/lang/Object;

    .line 261
    .line 262
    invoke-interface {v3}, Labug;->get()Ljava/lang/Object;

    .line 263
    .line 264
    .line 265
    move-result-object v3

    .line 266
    check-cast v3, Lacwc;

    .line 267
    .line 268
    new-instance v8, Lthm;

    .line 269
    .line 270
    invoke-direct {v8, v12, v3}, Lthm;-><init>(Lthi;Lacwc;)V

    .line 271
    .line 272
    .line 273
    new-instance v3, Lbsx;

    .line 274
    .line 275
    invoke-direct {v3, v14, v15}, Lbsx;-><init>(Ljava/lang/Object;I)V

    .line 276
    .line 277
    .line 278
    new-instance v11, Lthl;

    .line 279
    .line 280
    const/4 v12, 0x0

    .line 281
    invoke-direct {v11, v8, v3, v12}, Lthl;-><init>(Lthm;Ladhd;Lacvx;)V

    .line 282
    .line 283
    .line 284
    new-instance v3, Ladgz;

    .line 285
    .line 286
    invoke-direct {v3, v11}, Ladgz;-><init>(Lacxw;)V

    .line 287
    .line 288
    .line 289
    iget-object v8, v8, Lthm;->b:Lthi;

    .line 290
    .line 291
    iget v8, v8, Lthi;->b:I

    .line 292
    .line 293
    if-lez v8, :cond_7

    .line 294
    .line 295
    invoke-static {v3, v8}, Lswy;->a(Ladhd;I)Ladhd;

    .line 296
    .line 297
    .line 298
    move-result-object v3

    .line 299
    :cond_7
    new-instance v8, Lbsx;

    .line 300
    .line 301
    const/16 v11, 0xa

    .line 302
    .line 303
    invoke-direct {v8, v3, v11}, Lbsx;-><init>(Ljava/lang/Object;I)V

    .line 304
    .line 305
    .line 306
    new-instance v3, Lthu;

    .line 307
    .line 308
    check-cast v13, Ljava/lang/Long;

    .line 309
    .line 310
    invoke-direct {v3, v13, v2, v4, v10}, Lthu;-><init>(Ljava/lang/Long;Ladhe;Lacyu;Lthw;)V

    .line 311
    .line 312
    .line 313
    iput-object v2, v0, Lthv;->d:Ljava/lang/Object;

    .line 314
    .line 315
    const/4 v12, 0x0

    .line 316
    iput-object v12, v0, Lthv;->a:Ljava/lang/Object;

    .line 317
    .line 318
    const/4 v4, 0x3

    .line 319
    iput v4, v0, Lthv;->b:I

    .line 320
    .line 321
    invoke-interface {v8, v3, v0}, Ladhd;->jS(Ladhe;Lacvx;)Ljava/lang/Object;

    .line 322
    .line 323
    .line 324
    move-result-object v3

    .line 325
    if-eq v3, v1, :cond_8

    .line 326
    .line 327
    :goto_5
    sget-object v3, Lthw;->a:Lxhg;

    .line 328
    .line 329
    invoke-virtual {v3}, Lxgw;->b()Lxhu;

    .line 330
    .line 331
    .line 332
    move-result-object v3

    .line 333
    const/16 v4, 0x74

    .line 334
    .line 335
    invoke-interface {v3, v6, v5, v4, v9}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 336
    .line 337
    .line 338
    move-result-object v3

    .line 339
    check-cast v3, Lxhd;

    .line 340
    .line 341
    const-string v4, "#s3RequestFlow Sending last request [SD]"

    .line 342
    .line 343
    invoke-interface {v3, v4}, Lxhd;->t(Ljava/lang/String;)V

    .line 344
    .line 345
    .line 346
    sget-object v3, Labjf;->a:Labjf;

    .line 347
    .line 348
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    .line 349
    .line 350
    .line 351
    move-result-object v3

    .line 352
    check-cast v3, Laaxb;

    .line 353
    .line 354
    invoke-static {v3}, Lzzp;->a(Laaxb;)Laaql;

    .line 355
    .line 356
    .line 357
    move-result-object v3

    .line 358
    iget-object v4, v3, Laaql;->a:Ljava/lang/Object;

    .line 359
    .line 360
    move-object v5, v4

    .line 361
    check-cast v5, Laawz;

    .line 362
    .line 363
    invoke-virtual {v5}, Laawz;->O()V

    .line 364
    .line 365
    .line 366
    check-cast v4, Laaxb;

    .line 367
    .line 368
    iget-object v4, v4, Laaxb;->b:Laaxe;

    .line 369
    .line 370
    check-cast v4, Labjf;

    .line 371
    .line 372
    iget v5, v4, Labjf;->b:I

    .line 373
    .line 374
    or-int/lit8 v5, v5, 0x8

    .line 375
    .line 376
    iput v5, v4, Labjf;->b:I

    .line 377
    .line 378
    iput-boolean v7, v4, Labjf;->e:Z

    .line 379
    .line 380
    invoke-virtual {v3}, Laaql;->a()Labjf;

    .line 381
    .line 382
    .line 383
    move-result-object v3

    .line 384
    const/4 v12, 0x0

    .line 385
    iput-object v12, v0, Lthv;->d:Ljava/lang/Object;

    .line 386
    .line 387
    const/4 v4, 0x4

    .line 388
    iput v4, v0, Lthv;->b:I

    .line 389
    .line 390
    invoke-interface {v2, v3, v0}, Ladhe;->a(Ljava/lang/Object;Lacvx;)Ljava/lang/Object;

    .line 391
    .line 392
    .line 393
    move-result-object v0

    .line 394
    if-eq v0, v1, :cond_8

    .line 395
    .line 396
    :goto_6
    sget-object v1, Lactx;->a:Lactx;

    .line 397
    .line 398
    :cond_8
    return-object v1
.end method

.method public final c(Ljava/lang/Object;Lacvx;)Lacvx;
    .locals 1

    .line 1
    new-instance v0, Lthv;

    .line 2
    .line 3
    iget-object p0, p0, Lthv;->c:Lthw;

    .line 4
    .line 5
    invoke-direct {v0, p0, p2}, Lthv;-><init>(Lthw;Lacvx;)V

    .line 6
    .line 7
    .line 8
    iput-object p1, v0, Lthv;->d:Ljava/lang/Object;

    .line 9
    .line 10
    return-object v0
.end method
