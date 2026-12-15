.class public final Lqcy;
.super Lqhj;
.source "PG"


# static fields
.field private static final a:[Lqic;

.field private static final f:Lxhg;


# instance fields
.field private final g:Lqcx;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    const/4 v0, 0x2

    .line 2
    new-array v0, v0, [Lqic;

    .line 3
    .line 4
    const/4 v1, 0x0

    .line 5
    sget-object v2, Lqcz;->a:Lqcz;

    .line 6
    .line 7
    aput-object v2, v0, v1

    .line 8
    .line 9
    const/4 v1, 0x1

    .line 10
    sget-object v2, Lqcz;->b:Lqcz;

    .line 11
    .line 12
    aput-object v2, v0, v1

    .line 13
    .line 14
    sput-object v0, Lqcy;->a:[Lqic;

    .line 15
    .line 16
    const-string v0, "com/google/android/libraries/inputmethod/memory/budget/MemoryBudgetMetricsProcessorHelper"

    .line 17
    .line 18
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    sput-object v0, Lqcy;->f:Lxhg;

    .line 23
    .line 24
    return-void
.end method

.method public constructor <init>(Lqcx;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Lqhj;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lqcy;->g:Lqcx;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a()[Lqic;
    .locals 0

    .line 1
    sget-object p0, Lqcy;->a:[Lqic;

    .line 2
    .line 3
    return-object p0
.end method

.method protected final b(Lqic;[Ljava/lang/Object;)Z
    .locals 11

    .line 1
    sget-object v0, Lqcz;->a:Lqcz;

    .line 2
    .line 3
    const-string v1, "the 1th argument is null!"

    .line 4
    .line 5
    const-string v2, "feature"

    .line 6
    .line 7
    const/4 v3, 0x1

    .line 8
    const-string v4, "doProcessMetrics"

    .line 9
    .line 10
    const-string v5, "com/google/android/libraries/inputmethod/memory/budget/MemoryBudgetMetricsProcessorHelper"

    .line 11
    .line 12
    const/4 v6, 0x0

    .line 13
    const-string v7, "MemoryBudgetMetricsProcessorHelper.java"

    .line 14
    .line 15
    if-ne v0, p1, :cond_1

    .line 16
    .line 17
    aget-object p1, p2, v3

    .line 18
    .line 19
    if-nez p1, :cond_0

    .line 20
    .line 21
    sget-object p0, Lqcy;->f:Lxhg;

    .line 22
    .line 23
    sget-object p1, Lood;->a:Lood;

    .line 24
    .line 25
    invoke-virtual {p0, p1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    const/16 p1, 0x1c

    .line 30
    .line 31
    invoke-interface {p0, v5, v4, p1, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    check-cast p0, Lxhd;

    .line 36
    .line 37
    invoke-interface {p0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 38
    .line 39
    .line 40
    goto/16 :goto_0

    .line 41
    .line 42
    :cond_0
    iget-object p0, p0, Lqcy;->g:Lqcx;

    .line 43
    .line 44
    aget-object p2, p2, v6

    .line 45
    .line 46
    check-cast p2, Lqcr;

    .line 47
    .line 48
    check-cast p1, Ljava/lang/Number;

    .line 49
    .line 50
    invoke-virtual {p1}, Ljava/lang/Number;->intValue()I

    .line 51
    .line 52
    .line 53
    move-result p1

    .line 54
    invoke-static {p2, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 55
    .line 56
    .line 57
    sget-object v0, Lxsy;->a:Lxsy;

    .line 58
    .line 59
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 60
    .line 61
    .line 62
    move-result-object v0

    .line 63
    invoke-static {v0}, Lswv;->n(Laawz;)Lwin;

    .line 64
    .line 65
    .line 66
    move-result-object v0

    .line 67
    invoke-static {p2}, Lnrp;->t(Lqcr;)I

    .line 68
    .line 69
    .line 70
    move-result p2

    .line 71
    invoke-virtual {v0, p2}, Lwin;->u(I)V

    .line 72
    .line 73
    .line 74
    invoke-virtual {v0, p1}, Lwin;->t(I)V

    .line 75
    .line 76
    .line 77
    invoke-virtual {v0}, Lwin;->s()Lxsy;

    .line 78
    .line 79
    .line 80
    move-result-object p1

    .line 81
    const/16 p2, 0x1e9

    .line 82
    .line 83
    invoke-virtual {p0, p1, p2}, Lqcx;->c(Lxsy;I)V

    .line 84
    .line 85
    .line 86
    return v3

    .line 87
    :cond_1
    sget-object v0, Lqcz;->b:Lqcz;

    .line 88
    .line 89
    if-ne v0, p1, :cond_7

    .line 90
    .line 91
    aget-object p1, p2, v3

    .line 92
    .line 93
    if-nez p1, :cond_2

    .line 94
    .line 95
    sget-object p0, Lqcy;->f:Lxhg;

    .line 96
    .line 97
    sget-object p1, Lood;->a:Lood;

    .line 98
    .line 99
    invoke-virtual {p0, p1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 100
    .line 101
    .line 102
    move-result-object p0

    .line 103
    const/16 p1, 0x23

    .line 104
    .line 105
    invoke-interface {p0, v5, v4, p1, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 106
    .line 107
    .line 108
    move-result-object p0

    .line 109
    check-cast p0, Lxhd;

    .line 110
    .line 111
    invoke-interface {p0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 112
    .line 113
    .line 114
    goto/16 :goto_0

    .line 115
    .line 116
    :cond_2
    const/4 v0, 0x2

    .line 117
    aget-object v1, p2, v0

    .line 118
    .line 119
    if-nez v1, :cond_3

    .line 120
    .line 121
    sget-object p0, Lqcy;->f:Lxhg;

    .line 122
    .line 123
    sget-object p1, Lood;->a:Lood;

    .line 124
    .line 125
    invoke-virtual {p0, p1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 126
    .line 127
    .line 128
    move-result-object p0

    .line 129
    const/16 p1, 0x27

    .line 130
    .line 131
    invoke-interface {p0, v5, v4, p1, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 132
    .line 133
    .line 134
    move-result-object p0

    .line 135
    check-cast p0, Lxhd;

    .line 136
    .line 137
    const-string p1, "the 2th argument is null!"

    .line 138
    .line 139
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 140
    .line 141
    .line 142
    goto/16 :goto_0

    .line 143
    .line 144
    :cond_3
    const/4 v1, 0x3

    .line 145
    aget-object v8, p2, v1

    .line 146
    .line 147
    if-nez v8, :cond_4

    .line 148
    .line 149
    sget-object p0, Lqcy;->f:Lxhg;

    .line 150
    .line 151
    sget-object p1, Lood;->a:Lood;

    .line 152
    .line 153
    invoke-virtual {p0, p1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 154
    .line 155
    .line 156
    move-result-object p0

    .line 157
    const/16 p1, 0x2b

    .line 158
    .line 159
    invoke-interface {p0, v5, v4, p1, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 160
    .line 161
    .line 162
    move-result-object p0

    .line 163
    check-cast p0, Lxhd;

    .line 164
    .line 165
    const-string p1, "the 3th argument is null!"

    .line 166
    .line 167
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 168
    .line 169
    .line 170
    goto/16 :goto_0

    .line 171
    .line 172
    :cond_4
    const/4 v8, 0x4

    .line 173
    aget-object v9, p2, v8

    .line 174
    .line 175
    if-nez v9, :cond_5

    .line 176
    .line 177
    sget-object p0, Lqcy;->f:Lxhg;

    .line 178
    .line 179
    sget-object p1, Lood;->a:Lood;

    .line 180
    .line 181
    invoke-virtual {p0, p1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 182
    .line 183
    .line 184
    move-result-object p0

    .line 185
    const/16 p1, 0x2f

    .line 186
    .line 187
    invoke-interface {p0, v5, v4, p1, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 188
    .line 189
    .line 190
    move-result-object p0

    .line 191
    check-cast p0, Lxhd;

    .line 192
    .line 193
    const-string p1, "the 4th argument is null!"

    .line 194
    .line 195
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 196
    .line 197
    .line 198
    goto/16 :goto_0

    .line 199
    .line 200
    :cond_5
    const/4 v9, 0x5

    .line 201
    aget-object v10, p2, v9

    .line 202
    .line 203
    if-nez v10, :cond_6

    .line 204
    .line 205
    sget-object p0, Lqcy;->f:Lxhg;

    .line 206
    .line 207
    sget-object p1, Lood;->a:Lood;

    .line 208
    .line 209
    invoke-virtual {p0, p1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 210
    .line 211
    .line 212
    move-result-object p0

    .line 213
    const/16 p1, 0x33

    .line 214
    .line 215
    invoke-interface {p0, v5, v4, p1, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 216
    .line 217
    .line 218
    move-result-object p0

    .line 219
    check-cast p0, Lxhd;

    .line 220
    .line 221
    const-string p1, "the 5th argument is null!"

    .line 222
    .line 223
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 224
    .line 225
    .line 226
    goto/16 :goto_0

    .line 227
    .line 228
    :cond_6
    iget-object p0, p0, Lqcy;->g:Lqcx;

    .line 229
    .line 230
    aget-object v4, p2, v6

    .line 231
    .line 232
    check-cast v4, Lqcr;

    .line 233
    .line 234
    check-cast p1, Ljava/lang/Number;

    .line 235
    .line 236
    invoke-virtual {p1}, Ljava/lang/Number;->intValue()I

    .line 237
    .line 238
    .line 239
    move-result p1

    .line 240
    aget-object v0, p2, v0

    .line 241
    .line 242
    check-cast v0, Ljava/lang/Number;

    .line 243
    .line 244
    invoke-virtual {v0}, Ljava/lang/Number;->intValue()I

    .line 245
    .line 246
    .line 247
    move-result v0

    .line 248
    aget-object v1, p2, v1

    .line 249
    .line 250
    check-cast v1, Ljava/lang/Number;

    .line 251
    .line 252
    invoke-virtual {v1}, Ljava/lang/Number;->longValue()J

    .line 253
    .line 254
    .line 255
    move-result-wide v5

    .line 256
    aget-object v1, p2, v8

    .line 257
    .line 258
    check-cast v1, Ljava/lang/Number;

    .line 259
    .line 260
    invoke-virtual {v1}, Ljava/lang/Number;->intValue()I

    .line 261
    .line 262
    .line 263
    move-result v1

    .line 264
    aget-object p2, p2, v9

    .line 265
    .line 266
    check-cast p2, Ljava/lang/Boolean;

    .line 267
    .line 268
    invoke-virtual {p2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 269
    .line 270
    .line 271
    move-result p2

    .line 272
    invoke-static {v4, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 273
    .line 274
    .line 275
    sget-object v2, Lxsy;->a:Lxsy;

    .line 276
    .line 277
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 278
    .line 279
    .line 280
    move-result-object v2

    .line 281
    invoke-static {v2}, Lswv;->n(Laawz;)Lwin;

    .line 282
    .line 283
    .line 284
    move-result-object v2

    .line 285
    invoke-static {v4}, Lnrp;->t(Lqcr;)I

    .line 286
    .line 287
    .line 288
    move-result v4

    .line 289
    invoke-virtual {v2, v4}, Lwin;->u(I)V

    .line 290
    .line 291
    .line 292
    invoke-virtual {v2, p1}, Lwin;->t(I)V

    .line 293
    .line 294
    .line 295
    iget-object p1, v2, Lwin;->a:Ljava/lang/Object;

    .line 296
    .line 297
    check-cast p1, Laawz;

    .line 298
    .line 299
    invoke-virtual {p1}, Laawz;->O()V

    .line 300
    .line 301
    .line 302
    iget-object v4, p1, Laawz;->b:Laaxe;

    .line 303
    .line 304
    check-cast v4, Lxsy;

    .line 305
    .line 306
    iget v7, v4, Lxsy;->b:I

    .line 307
    .line 308
    or-int/2addr v7, v8

    .line 309
    iput v7, v4, Lxsy;->b:I

    .line 310
    .line 311
    iput v0, v4, Lxsy;->e:I

    .line 312
    .line 313
    invoke-virtual {p1}, Laawz;->O()V

    .line 314
    .line 315
    .line 316
    iget-object v0, p1, Laawz;->b:Laaxe;

    .line 317
    .line 318
    check-cast v0, Lxsy;

    .line 319
    .line 320
    iget v4, v0, Lxsy;->b:I

    .line 321
    .line 322
    or-int/lit8 v4, v4, 0x8

    .line 323
    .line 324
    iput v4, v0, Lxsy;->b:I

    .line 325
    .line 326
    iput-wide v5, v0, Lxsy;->f:J

    .line 327
    .line 328
    invoke-virtual {p1}, Laawz;->O()V

    .line 329
    .line 330
    .line 331
    iget-object v0, p1, Laawz;->b:Laaxe;

    .line 332
    .line 333
    check-cast v0, Lxsy;

    .line 334
    .line 335
    iget v4, v0, Lxsy;->b:I

    .line 336
    .line 337
    or-int/lit8 v4, v4, 0x10

    .line 338
    .line 339
    iput v4, v0, Lxsy;->b:I

    .line 340
    .line 341
    iput v1, v0, Lxsy;->g:I

    .line 342
    .line 343
    invoke-virtual {p1}, Laawz;->O()V

    .line 344
    .line 345
    .line 346
    iget-object p1, p1, Laawz;->b:Laaxe;

    .line 347
    .line 348
    check-cast p1, Lxsy;

    .line 349
    .line 350
    iget v0, p1, Lxsy;->b:I

    .line 351
    .line 352
    or-int/lit8 v0, v0, 0x20

    .line 353
    .line 354
    iput v0, p1, Lxsy;->b:I

    .line 355
    .line 356
    iput-boolean p2, p1, Lxsy;->h:Z

    .line 357
    .line 358
    invoke-virtual {v2}, Lwin;->s()Lxsy;

    .line 359
    .line 360
    .line 361
    move-result-object p1

    .line 362
    const/16 p2, 0x1e8

    .line 363
    .line 364
    invoke-virtual {p0, p1, p2}, Lqcx;->c(Lxsy;I)V

    .line 365
    .line 366
    .line 367
    goto :goto_1

    .line 368
    :cond_7
    sget-object p0, Lqcy;->f:Lxhg;

    .line 369
    .line 370
    sget-object p2, Lood;->a:Lood;

    .line 371
    .line 372
    invoke-virtual {p0, p2}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 373
    .line 374
    .line 375
    move-result-object p0

    .line 376
    const/16 p2, 0x39

    .line 377
    .line 378
    invoke-interface {p0, v5, v4, p2, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 379
    .line 380
    .line 381
    move-result-object p0

    .line 382
    check-cast p0, Lxhd;

    .line 383
    .line 384
    const-string p2, "unhandled metricsType: %s"

    .line 385
    .line 386
    invoke-interface {p0, p2, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 387
    .line 388
    .line 389
    :goto_0
    move v3, v6

    .line 390
    :goto_1
    return v3
.end method
