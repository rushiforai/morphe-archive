.class public final Lnsk;
.super Lqhj;
.source "PG"


# static fields
.field public static final a:[Lqic;

.field private static final f:Lxhg;


# instance fields
.field private final g:Lnsj;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    const/16 v0, 0xd

    .line 2
    .line 3
    new-array v0, v0, [Lqic;

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    sget-object v2, Lnsl;->e:Lnsl;

    .line 7
    .line 8
    aput-object v2, v0, v1

    .line 9
    .line 10
    const/4 v1, 0x1

    .line 11
    sget-object v2, Lnsl;->c:Lnsl;

    .line 12
    .line 13
    aput-object v2, v0, v1

    .line 14
    .line 15
    const/4 v1, 0x2

    .line 16
    sget-object v2, Lnsl;->i:Lnsl;

    .line 17
    .line 18
    aput-object v2, v0, v1

    .line 19
    .line 20
    const/4 v1, 0x3

    .line 21
    sget-object v2, Lnsl;->a:Lnsl;

    .line 22
    .line 23
    aput-object v2, v0, v1

    .line 24
    .line 25
    const/4 v1, 0x4

    .line 26
    sget-object v2, Lnsl;->b:Lnsl;

    .line 27
    .line 28
    aput-object v2, v0, v1

    .line 29
    .line 30
    const/4 v1, 0x5

    .line 31
    sget-object v2, Lnsl;->g:Lnsl;

    .line 32
    .line 33
    aput-object v2, v0, v1

    .line 34
    .line 35
    const/4 v1, 0x6

    .line 36
    sget-object v2, Lnsl;->j:Lnsl;

    .line 37
    .line 38
    aput-object v2, v0, v1

    .line 39
    .line 40
    const/4 v1, 0x7

    .line 41
    sget-object v2, Lnsl;->h:Lnsl;

    .line 42
    .line 43
    aput-object v2, v0, v1

    .line 44
    .line 45
    const/16 v1, 0x8

    .line 46
    .line 47
    sget-object v2, Lnsl;->d:Lnsl;

    .line 48
    .line 49
    aput-object v2, v0, v1

    .line 50
    .line 51
    const/16 v1, 0x9

    .line 52
    .line 53
    sget-object v2, Lnsl;->l:Lnsl;

    .line 54
    .line 55
    aput-object v2, v0, v1

    .line 56
    .line 57
    const/16 v1, 0xa

    .line 58
    .line 59
    sget-object v2, Lnsl;->m:Lnsl;

    .line 60
    .line 61
    aput-object v2, v0, v1

    .line 62
    .line 63
    const/16 v1, 0xb

    .line 64
    .line 65
    sget-object v2, Lnsl;->k:Lnsl;

    .line 66
    .line 67
    aput-object v2, v0, v1

    .line 68
    .line 69
    const/16 v1, 0xc

    .line 70
    .line 71
    sget-object v2, Lnsl;->f:Lnsl;

    .line 72
    .line 73
    aput-object v2, v0, v1

    .line 74
    .line 75
    sput-object v0, Lnsk;->a:[Lqic;

    .line 76
    .line 77
    const-string v0, "com/google/android/libraries/inputmethod/contentsuggestion/browse/metrics/EmojiKitchenBrowseMetricsProcessorHelper"

    .line 78
    .line 79
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 80
    .line 81
    .line 82
    move-result-object v0

    .line 83
    sput-object v0, Lnsk;->f:Lxhg;

    .line 84
    .line 85
    return-void
.end method

.method public constructor <init>(Lnsj;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Lqhj;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lnsk;->g:Lnsj;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a()[Lqic;
    .locals 0

    .line 1
    sget-object p0, Lnsk;->a:[Lqic;

    .line 2
    .line 3
    return-object p0
.end method

.method protected final b(Lqic;[Ljava/lang/Object;)Z
    .locals 8

    .line 1
    sget-object v0, Lnsl;->e:Lnsl;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    const-string v2, "the 0th argument is null!"

    .line 5
    .line 6
    const-string v3, "doProcessMetrics"

    .line 7
    .line 8
    const-string v4, "com/google/android/libraries/inputmethod/contentsuggestion/browse/metrics/EmojiKitchenBrowseMetricsProcessorHelper"

    .line 9
    .line 10
    const/high16 v5, 0x400000

    .line 11
    .line 12
    const/4 v6, 0x0

    .line 13
    const-string v7, "EmojiKitchenBrowseMetricsProcessorHelper.java"

    .line 14
    .line 15
    if-ne v0, p1, :cond_1

    .line 16
    .line 17
    aget-object p1, p2, v6

    .line 18
    .line 19
    if-nez p1, :cond_0

    .line 20
    .line 21
    sget-object p0, Lnsk;->f:Lxhg;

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
    const/16 p1, 0x1e

    .line 30
    .line 31
    invoke-interface {p0, v4, v3, p1, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    check-cast p0, Lxhd;

    .line 36
    .line 37
    invoke-interface {p0, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 38
    .line 39
    .line 40
    goto/16 :goto_0

    .line 41
    .line 42
    :cond_0
    iget-object p0, p0, Lnsk;->g:Lnsj;

    .line 43
    .line 44
    check-cast p1, Ljava/lang/Number;

    .line 45
    .line 46
    invoke-virtual {p1}, Ljava/lang/Number;->intValue()I

    .line 47
    .line 48
    .line 49
    move-result p1

    .line 50
    sget-object p2, Lxqe;->a:Lxqe;

    .line 51
    .line 52
    invoke-virtual {p2}, Laaxe;->n()Laawz;

    .line 53
    .line 54
    .line 55
    move-result-object p2

    .line 56
    invoke-virtual {p2}, Laawz;->O()V

    .line 57
    .line 58
    .line 59
    iget-object v0, p2, Laawz;->b:Laaxe;

    .line 60
    .line 61
    check-cast v0, Lxqe;

    .line 62
    .line 63
    iget v2, v0, Lxqe;->b:I

    .line 64
    .line 65
    or-int/lit8 v2, v2, 0x4

    .line 66
    .line 67
    iput v2, v0, Lxqe;->b:I

    .line 68
    .line 69
    iput p1, v0, Lxqe;->e:I

    .line 70
    .line 71
    invoke-virtual {p2}, Laawz;->J()Laaxe;

    .line 72
    .line 73
    .line 74
    move-result-object p1

    .line 75
    check-cast p1, Lxqe;

    .line 76
    .line 77
    iget-object p2, p0, Lnsj;->a:Laawz;

    .line 78
    .line 79
    invoke-virtual {p2}, Laawz;->O()V

    .line 80
    .line 81
    .line 82
    iget-object v0, p2, Laawz;->b:Laaxe;

    .line 83
    .line 84
    check-cast v0, Lxqz;

    .line 85
    .line 86
    sget-object v2, Lxqz;->a:Lxqz;

    .line 87
    .line 88
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 89
    .line 90
    .line 91
    iput-object p1, v0, Lxqz;->be:Lxqe;

    .line 92
    .line 93
    iget p1, v0, Lxqz;->f:I

    .line 94
    .line 95
    or-int/2addr p1, v5

    .line 96
    iput p1, v0, Lxqz;->f:I

    .line 97
    .line 98
    const/16 p1, 0x16d

    .line 99
    .line 100
    invoke-virtual {p0, p2, p1}, Lnsj;->c(Laawz;I)V

    .line 101
    .line 102
    .line 103
    return v1

    .line 104
    :cond_1
    sget-object v0, Lnsl;->c:Lnsl;

    .line 105
    .line 106
    if-ne v0, p1, :cond_2

    .line 107
    .line 108
    iget-object p0, p0, Lnsk;->g:Lnsj;

    .line 109
    .line 110
    aget-object p1, p2, v6

    .line 111
    .line 112
    check-cast p1, Lxqc;

    .line 113
    .line 114
    sget-object p2, Lxqe;->a:Lxqe;

    .line 115
    .line 116
    invoke-virtual {p2}, Laaxe;->n()Laawz;

    .line 117
    .line 118
    .line 119
    move-result-object p2

    .line 120
    invoke-virtual {p2}, Laawz;->O()V

    .line 121
    .line 122
    .line 123
    iget-object v0, p2, Laawz;->b:Laaxe;

    .line 124
    .line 125
    check-cast v0, Lxqe;

    .line 126
    .line 127
    iget p1, p1, Lxqc;->d:I

    .line 128
    .line 129
    iput p1, v0, Lxqe;->d:I

    .line 130
    .line 131
    iget p1, v0, Lxqe;->b:I

    .line 132
    .line 133
    or-int/lit8 p1, p1, 0x2

    .line 134
    .line 135
    iput p1, v0, Lxqe;->b:I

    .line 136
    .line 137
    invoke-virtual {p2}, Laawz;->J()Laaxe;

    .line 138
    .line 139
    .line 140
    move-result-object p1

    .line 141
    check-cast p1, Lxqe;

    .line 142
    .line 143
    iget-object p2, p0, Lnsj;->a:Laawz;

    .line 144
    .line 145
    invoke-virtual {p2}, Laawz;->O()V

    .line 146
    .line 147
    .line 148
    iget-object v0, p2, Laawz;->b:Laaxe;

    .line 149
    .line 150
    check-cast v0, Lxqz;

    .line 151
    .line 152
    sget-object v2, Lxqz;->a:Lxqz;

    .line 153
    .line 154
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 155
    .line 156
    .line 157
    iput-object p1, v0, Lxqz;->be:Lxqe;

    .line 158
    .line 159
    iget p1, v0, Lxqz;->f:I

    .line 160
    .line 161
    or-int/2addr p1, v5

    .line 162
    iput p1, v0, Lxqz;->f:I

    .line 163
    .line 164
    const/16 p1, 0x140

    .line 165
    .line 166
    invoke-virtual {p0, p2, p1}, Lnsj;->c(Laawz;I)V

    .line 167
    .line 168
    .line 169
    return v1

    .line 170
    :cond_2
    sget-object v0, Lnsl;->i:Lnsl;

    .line 171
    .line 172
    if-ne v0, p1, :cond_3

    .line 173
    .line 174
    iget-object p0, p0, Lnsk;->g:Lnsj;

    .line 175
    .line 176
    iget-object p1, p0, Lnsj;->a:Laawz;

    .line 177
    .line 178
    const/16 p2, 0x183

    .line 179
    .line 180
    invoke-virtual {p0, p1, p2}, Lnsj;->c(Laawz;I)V

    .line 181
    .line 182
    .line 183
    return v1

    .line 184
    :cond_3
    sget-object v0, Lnsl;->a:Lnsl;

    .line 185
    .line 186
    if-ne v0, p1, :cond_5

    .line 187
    .line 188
    aget-object p1, p2, v6

    .line 189
    .line 190
    if-nez p1, :cond_4

    .line 191
    .line 192
    sget-object p0, Lnsk;->f:Lxhg;

    .line 193
    .line 194
    sget-object p1, Lood;->a:Lood;

    .line 195
    .line 196
    invoke-virtual {p0, p1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 197
    .line 198
    .line 199
    move-result-object p0

    .line 200
    const/16 p1, 0x2b

    .line 201
    .line 202
    invoke-interface {p0, v4, v3, p1, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 203
    .line 204
    .line 205
    move-result-object p0

    .line 206
    check-cast p0, Lxhd;

    .line 207
    .line 208
    invoke-interface {p0, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 209
    .line 210
    .line 211
    goto/16 :goto_0

    .line 212
    .line 213
    :cond_4
    iget-object p0, p0, Lnsk;->g:Lnsj;

    .line 214
    .line 215
    check-cast p1, Ljava/lang/Number;

    .line 216
    .line 217
    invoke-virtual {p1}, Ljava/lang/Number;->intValue()I

    .line 218
    .line 219
    .line 220
    move-result p1

    .line 221
    sget-object p2, Lxqe;->a:Lxqe;

    .line 222
    .line 223
    invoke-virtual {p2}, Laaxe;->n()Laawz;

    .line 224
    .line 225
    .line 226
    move-result-object p2

    .line 227
    invoke-virtual {p2}, Laawz;->O()V

    .line 228
    .line 229
    .line 230
    iget-object v0, p2, Laawz;->b:Laaxe;

    .line 231
    .line 232
    check-cast v0, Lxqe;

    .line 233
    .line 234
    iget v2, v0, Lxqe;->b:I

    .line 235
    .line 236
    or-int/2addr v2, v1

    .line 237
    iput v2, v0, Lxqe;->b:I

    .line 238
    .line 239
    iput p1, v0, Lxqe;->c:I

    .line 240
    .line 241
    invoke-virtual {p2}, Laawz;->J()Laaxe;

    .line 242
    .line 243
    .line 244
    move-result-object p1

    .line 245
    check-cast p1, Lxqe;

    .line 246
    .line 247
    iget-object p2, p0, Lnsj;->a:Laawz;

    .line 248
    .line 249
    invoke-virtual {p2}, Laawz;->O()V

    .line 250
    .line 251
    .line 252
    iget-object v0, p2, Laawz;->b:Laaxe;

    .line 253
    .line 254
    check-cast v0, Lxqz;

    .line 255
    .line 256
    sget-object v2, Lxqz;->a:Lxqz;

    .line 257
    .line 258
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 259
    .line 260
    .line 261
    iput-object p1, v0, Lxqz;->be:Lxqe;

    .line 262
    .line 263
    iget p1, v0, Lxqz;->f:I

    .line 264
    .line 265
    or-int/2addr p1, v5

    .line 266
    iput p1, v0, Lxqz;->f:I

    .line 267
    .line 268
    const/16 p1, 0x13e

    .line 269
    .line 270
    invoke-virtual {p0, p2, p1}, Lnsj;->c(Laawz;I)V

    .line 271
    .line 272
    .line 273
    return v1

    .line 274
    :cond_5
    sget-object v0, Lnsl;->b:Lnsl;

    .line 275
    .line 276
    if-ne v0, p1, :cond_7

    .line 277
    .line 278
    aget-object p1, p2, v6

    .line 279
    .line 280
    if-nez p1, :cond_6

    .line 281
    .line 282
    sget-object p0, Lnsk;->f:Lxhg;

    .line 283
    .line 284
    sget-object p1, Lood;->a:Lood;

    .line 285
    .line 286
    invoke-virtual {p0, p1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 287
    .line 288
    .line 289
    move-result-object p0

    .line 290
    const/16 p1, 0x32

    .line 291
    .line 292
    invoke-interface {p0, v4, v3, p1, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 293
    .line 294
    .line 295
    move-result-object p0

    .line 296
    check-cast p0, Lxhd;

    .line 297
    .line 298
    invoke-interface {p0, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 299
    .line 300
    .line 301
    goto/16 :goto_0

    .line 302
    .line 303
    :cond_6
    iget-object p0, p0, Lnsk;->g:Lnsj;

    .line 304
    .line 305
    check-cast p1, Ljava/lang/Number;

    .line 306
    .line 307
    invoke-virtual {p1}, Ljava/lang/Number;->intValue()I

    .line 308
    .line 309
    .line 310
    move-result p1

    .line 311
    sget-object p2, Lxqp;->a:Lxqp;

    .line 312
    .line 313
    invoke-virtual {p2}, Laaxe;->n()Laawz;

    .line 314
    .line 315
    .line 316
    move-result-object p2

    .line 317
    invoke-virtual {p2}, Laawz;->O()V

    .line 318
    .line 319
    .line 320
    iget-object v0, p2, Laawz;->b:Laaxe;

    .line 321
    .line 322
    check-cast v0, Lxqp;

    .line 323
    .line 324
    const/16 v2, 0x9

    .line 325
    .line 326
    iput v2, v0, Lxqp;->c:I

    .line 327
    .line 328
    iget v2, v0, Lxqp;->b:I

    .line 329
    .line 330
    or-int/2addr v2, v1

    .line 331
    iput v2, v0, Lxqp;->b:I

    .line 332
    .line 333
    invoke-virtual {p2}, Laawz;->O()V

    .line 334
    .line 335
    .line 336
    iget-object v0, p2, Laawz;->b:Laaxe;

    .line 337
    .line 338
    check-cast v0, Lxqp;

    .line 339
    .line 340
    iget v2, v0, Lxqp;->b:I

    .line 341
    .line 342
    or-int/lit16 v2, v2, 0x100

    .line 343
    .line 344
    iput v2, v0, Lxqp;->b:I

    .line 345
    .line 346
    iput p1, v0, Lxqp;->j:I

    .line 347
    .line 348
    invoke-virtual {p2}, Laawz;->J()Laaxe;

    .line 349
    .line 350
    .line 351
    move-result-object p1

    .line 352
    check-cast p1, Lxqp;

    .line 353
    .line 354
    iget-object p2, p0, Lnsj;->a:Laawz;

    .line 355
    .line 356
    invoke-virtual {p2}, Laawz;->O()V

    .line 357
    .line 358
    .line 359
    iget-object v0, p2, Laawz;->b:Laaxe;

    .line 360
    .line 361
    check-cast v0, Lxqz;

    .line 362
    .line 363
    sget-object v2, Lxqz;->a:Lxqz;

    .line 364
    .line 365
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 366
    .line 367
    .line 368
    iput-object p1, v0, Lxqz;->au:Lxqp;

    .line 369
    .line 370
    iget p1, v0, Lxqz;->e:I

    .line 371
    .line 372
    or-int/lit8 p1, p1, 0x40

    .line 373
    .line 374
    iput p1, v0, Lxqz;->e:I

    .line 375
    .line 376
    const/16 p1, 0x13f

    .line 377
    .line 378
    invoke-virtual {p0, p2, p1}, Lnsj;->c(Laawz;I)V

    .line 379
    .line 380
    .line 381
    return v1

    .line 382
    :cond_7
    sget-object v0, Lnsl;->g:Lnsl;

    .line 383
    .line 384
    if-ne v0, p1, :cond_8

    .line 385
    .line 386
    iget-object p0, p0, Lnsk;->g:Lnsj;

    .line 387
    .line 388
    aget-object p1, p2, v6

    .line 389
    .line 390
    check-cast p1, Lxqd;

    .line 391
    .line 392
    sget-object p2, Lxqe;->a:Lxqe;

    .line 393
    .line 394
    invoke-virtual {p2}, Laaxe;->n()Laawz;

    .line 395
    .line 396
    .line 397
    move-result-object p2

    .line 398
    invoke-virtual {p2}, Laawz;->O()V

    .line 399
    .line 400
    .line 401
    iget-object v0, p2, Laawz;->b:Laaxe;

    .line 402
    .line 403
    check-cast v0, Lxqe;

    .line 404
    .line 405
    iget p1, p1, Lxqd;->f:I

    .line 406
    .line 407
    iput p1, v0, Lxqe;->f:I

    .line 408
    .line 409
    iget p1, v0, Lxqe;->b:I

    .line 410
    .line 411
    or-int/lit8 p1, p1, 0x8

    .line 412
    .line 413
    iput p1, v0, Lxqe;->b:I

    .line 414
    .line 415
    invoke-virtual {p2}, Laawz;->J()Laaxe;

    .line 416
    .line 417
    .line 418
    move-result-object p1

    .line 419
    check-cast p1, Lxqe;

    .line 420
    .line 421
    iget-object p2, p0, Lnsj;->a:Laawz;

    .line 422
    .line 423
    invoke-virtual {p2}, Laawz;->O()V

    .line 424
    .line 425
    .line 426
    iget-object v0, p2, Laawz;->b:Laaxe;

    .line 427
    .line 428
    check-cast v0, Lxqz;

    .line 429
    .line 430
    sget-object v2, Lxqz;->a:Lxqz;

    .line 431
    .line 432
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 433
    .line 434
    .line 435
    iput-object p1, v0, Lxqz;->be:Lxqe;

    .line 436
    .line 437
    iget p1, v0, Lxqz;->f:I

    .line 438
    .line 439
    or-int/2addr p1, v5

    .line 440
    iput p1, v0, Lxqz;->f:I

    .line 441
    .line 442
    const/16 p1, 0x16e

    .line 443
    .line 444
    invoke-virtual {p0, p2, p1}, Lnsj;->c(Laawz;I)V

    .line 445
    .line 446
    .line 447
    return v1

    .line 448
    :cond_8
    sget-object v0, Lnsl;->j:Lnsl;

    .line 449
    .line 450
    if-ne v0, p1, :cond_a

    .line 451
    .line 452
    iget-object p0, p0, Lnsk;->g:Lnsj;

    .line 453
    .line 454
    aget-object p1, p2, v6

    .line 455
    .line 456
    check-cast p1, Ljava/util/List;

    .line 457
    .line 458
    sget-object p2, Lxqe;->a:Lxqe;

    .line 459
    .line 460
    invoke-virtual {p2}, Laaxe;->n()Laawz;

    .line 461
    .line 462
    .line 463
    move-result-object p2

    .line 464
    invoke-virtual {p2}, Laawz;->O()V

    .line 465
    .line 466
    .line 467
    iget-object v0, p2, Laawz;->b:Laaxe;

    .line 468
    .line 469
    check-cast v0, Lxqe;

    .line 470
    .line 471
    iget-object v2, v0, Lxqe;->g:Laaxu;

    .line 472
    .line 473
    invoke-interface {v2}, Laaxu;->c()Z

    .line 474
    .line 475
    .line 476
    move-result v3

    .line 477
    if-nez v3, :cond_9

    .line 478
    .line 479
    invoke-static {v2}, Laaxe;->E(Laaxu;)Laaxu;

    .line 480
    .line 481
    .line 482
    move-result-object v2

    .line 483
    iput-object v2, v0, Lxqe;->g:Laaxu;

    .line 484
    .line 485
    :cond_9
    iget-object v2, p0, Lnsj;->a:Laawz;

    .line 486
    .line 487
    iget-object v0, v0, Lxqe;->g:Laaxu;

    .line 488
    .line 489
    invoke-static {p1, v0}, Laavo;->C(Ljava/lang/Iterable;Ljava/util/List;)V

    .line 490
    .line 491
    .line 492
    invoke-virtual {v2}, Laawz;->O()V

    .line 493
    .line 494
    .line 495
    iget-object p1, v2, Laawz;->b:Laaxe;

    .line 496
    .line 497
    check-cast p1, Lxqz;

    .line 498
    .line 499
    invoke-virtual {p2}, Laawz;->J()Laaxe;

    .line 500
    .line 501
    .line 502
    move-result-object p2

    .line 503
    check-cast p2, Lxqe;

    .line 504
    .line 505
    sget-object v0, Lxqz;->a:Lxqz;

    .line 506
    .line 507
    invoke-static {p2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 508
    .line 509
    .line 510
    iput-object p2, p1, Lxqz;->be:Lxqe;

    .line 511
    .line 512
    iget p2, p1, Lxqz;->f:I

    .line 513
    .line 514
    or-int/2addr p2, v5

    .line 515
    iput p2, p1, Lxqz;->f:I

    .line 516
    .line 517
    const/16 p1, 0x184

    .line 518
    .line 519
    invoke-virtual {p0, v2, p1}, Lnsj;->c(Laawz;I)V

    .line 520
    .line 521
    .line 522
    return v1

    .line 523
    :cond_a
    sget-object v0, Lnsl;->h:Lnsl;

    .line 524
    .line 525
    if-ne v0, p1, :cond_b

    .line 526
    .line 527
    iget-object p0, p0, Lnsk;->g:Lnsj;

    .line 528
    .line 529
    aget-object p1, p2, v6

    .line 530
    .line 531
    check-cast p1, Lxqd;

    .line 532
    .line 533
    sget-object p2, Lxqe;->a:Lxqe;

    .line 534
    .line 535
    invoke-virtual {p2}, Laaxe;->n()Laawz;

    .line 536
    .line 537
    .line 538
    move-result-object p2

    .line 539
    invoke-virtual {p2}, Laawz;->O()V

    .line 540
    .line 541
    .line 542
    iget-object v0, p2, Laawz;->b:Laaxe;

    .line 543
    .line 544
    check-cast v0, Lxqe;

    .line 545
    .line 546
    iget p1, p1, Lxqd;->f:I

    .line 547
    .line 548
    iput p1, v0, Lxqe;->f:I

    .line 549
    .line 550
    iget p1, v0, Lxqe;->b:I

    .line 551
    .line 552
    or-int/lit8 p1, p1, 0x8

    .line 553
    .line 554
    iput p1, v0, Lxqe;->b:I

    .line 555
    .line 556
    invoke-virtual {p2}, Laawz;->J()Laaxe;

    .line 557
    .line 558
    .line 559
    move-result-object p1

    .line 560
    check-cast p1, Lxqe;

    .line 561
    .line 562
    iget-object p2, p0, Lnsj;->a:Laawz;

    .line 563
    .line 564
    invoke-virtual {p2}, Laawz;->O()V

    .line 565
    .line 566
    .line 567
    iget-object v0, p2, Laawz;->b:Laaxe;

    .line 568
    .line 569
    check-cast v0, Lxqz;

    .line 570
    .line 571
    sget-object v2, Lxqz;->a:Lxqz;

    .line 572
    .line 573
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 574
    .line 575
    .line 576
    iput-object p1, v0, Lxqz;->be:Lxqe;

    .line 577
    .line 578
    iget p1, v0, Lxqz;->f:I

    .line 579
    .line 580
    or-int/2addr p1, v5

    .line 581
    iput p1, v0, Lxqz;->f:I

    .line 582
    .line 583
    const/16 p1, 0x16f

    .line 584
    .line 585
    invoke-virtual {p0, p2, p1}, Lnsj;->c(Laawz;I)V

    .line 586
    .line 587
    .line 588
    return v1

    .line 589
    :cond_b
    sget-object v0, Lnsl;->d:Lnsl;

    .line 590
    .line 591
    if-ne v0, p1, :cond_c

    .line 592
    .line 593
    iget-object p0, p0, Lnsk;->g:Lnsj;

    .line 594
    .line 595
    iget-object p1, p0, Lnsj;->a:Laawz;

    .line 596
    .line 597
    const/16 p2, 0x141

    .line 598
    .line 599
    invoke-virtual {p0, p1, p2}, Lnsj;->c(Laawz;I)V

    .line 600
    .line 601
    .line 602
    return v1

    .line 603
    :cond_c
    sget-object v0, Lnsl;->l:Lnsl;

    .line 604
    .line 605
    if-ne v0, p1, :cond_d

    .line 606
    .line 607
    iget-object p0, p0, Lnsk;->g:Lnsj;

    .line 608
    .line 609
    iget-object p1, p0, Lnsj;->a:Laawz;

    .line 610
    .line 611
    const/16 p2, 0x1d0

    .line 612
    .line 613
    invoke-virtual {p0, p1, p2}, Lnsj;->c(Laawz;I)V

    .line 614
    .line 615
    .line 616
    return v1

    .line 617
    :cond_d
    sget-object v0, Lnsl;->m:Lnsl;

    .line 618
    .line 619
    if-ne v0, p1, :cond_e

    .line 620
    .line 621
    iget-object p0, p0, Lnsk;->g:Lnsj;

    .line 622
    .line 623
    aget-object p1, p2, v6

    .line 624
    .line 625
    check-cast p1, Lxqp;

    .line 626
    .line 627
    invoke-virtual {p1}, Laaxe;->q()Laawz;

    .line 628
    .line 629
    .line 630
    move-result-object p1

    .line 631
    invoke-virtual {p1}, Laawz;->O()V

    .line 632
    .line 633
    .line 634
    iget-object p2, p1, Laawz;->b:Laaxe;

    .line 635
    .line 636
    check-cast p2, Lxqp;

    .line 637
    .line 638
    iget v0, p2, Lxqp;->b:I

    .line 639
    .line 640
    const v2, -0x20001

    .line 641
    .line 642
    .line 643
    and-int/2addr v0, v2

    .line 644
    iput v0, p2, Lxqp;->b:I

    .line 645
    .line 646
    sget-object v0, Lxqp;->a:Lxqp;

    .line 647
    .line 648
    iget-object v0, v0, Lxqp;->r:Ljava/lang/String;

    .line 649
    .line 650
    iput-object v0, p2, Lxqp;->r:Ljava/lang/String;

    .line 651
    .line 652
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 653
    .line 654
    .line 655
    move-result-object p1

    .line 656
    check-cast p1, Lxqp;

    .line 657
    .line 658
    iget-object p2, p0, Lnsj;->a:Laawz;

    .line 659
    .line 660
    invoke-virtual {p2}, Laawz;->O()V

    .line 661
    .line 662
    .line 663
    iget-object v0, p2, Laawz;->b:Laaxe;

    .line 664
    .line 665
    check-cast v0, Lxqz;

    .line 666
    .line 667
    sget-object v2, Lxqz;->a:Lxqz;

    .line 668
    .line 669
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 670
    .line 671
    .line 672
    iput-object p1, v0, Lxqz;->au:Lxqp;

    .line 673
    .line 674
    iget p1, v0, Lxqz;->e:I

    .line 675
    .line 676
    or-int/lit8 p1, p1, 0x40

    .line 677
    .line 678
    iput p1, v0, Lxqz;->e:I

    .line 679
    .line 680
    const/16 p1, 0x1d3

    .line 681
    .line 682
    invoke-virtual {p0, p2, p1}, Lnsj;->c(Laawz;I)V

    .line 683
    .line 684
    .line 685
    goto :goto_1

    .line 686
    :cond_e
    sget-object v0, Lnsl;->k:Lnsl;

    .line 687
    .line 688
    if-ne v0, p1, :cond_f

    .line 689
    .line 690
    iget-object p0, p0, Lnsk;->g:Lnsj;

    .line 691
    .line 692
    iget-object p1, p0, Lnsj;->a:Laawz;

    .line 693
    .line 694
    const/16 p2, 0x1cf

    .line 695
    .line 696
    invoke-virtual {p0, p1, p2}, Lnsj;->c(Laawz;I)V

    .line 697
    .line 698
    .line 699
    goto :goto_1

    .line 700
    :cond_f
    sget-object v0, Lnsl;->f:Lnsl;

    .line 701
    .line 702
    if-ne v0, p1, :cond_10

    .line 703
    .line 704
    iget-object p0, p0, Lnsk;->g:Lnsj;

    .line 705
    .line 706
    aget-object p1, p2, v6

    .line 707
    .line 708
    check-cast p1, Lxqp;

    .line 709
    .line 710
    iget-object p2, p0, Lnsj;->a:Laawz;

    .line 711
    .line 712
    invoke-virtual {p2}, Laawz;->O()V

    .line 713
    .line 714
    .line 715
    iget-object v0, p2, Laawz;->b:Laaxe;

    .line 716
    .line 717
    check-cast v0, Lxqz;

    .line 718
    .line 719
    sget-object v2, Lxqz;->a:Lxqz;

    .line 720
    .line 721
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 722
    .line 723
    .line 724
    iput-object p1, v0, Lxqz;->au:Lxqp;

    .line 725
    .line 726
    iget p1, v0, Lxqz;->e:I

    .line 727
    .line 728
    or-int/lit8 p1, p1, 0x40

    .line 729
    .line 730
    iput p1, v0, Lxqz;->e:I

    .line 731
    .line 732
    const/16 p1, 0x16c

    .line 733
    .line 734
    invoke-virtual {p0, p2, p1}, Lnsj;->c(Laawz;I)V

    .line 735
    .line 736
    .line 737
    goto :goto_1

    .line 738
    :cond_10
    sget-object p0, Lnsk;->f:Lxhg;

    .line 739
    .line 740
    sget-object p2, Lood;->a:Lood;

    .line 741
    .line 742
    invoke-virtual {p0, p2}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 743
    .line 744
    .line 745
    move-result-object p0

    .line 746
    const/16 p2, 0x50

    .line 747
    .line 748
    invoke-interface {p0, v4, v3, p2, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 749
    .line 750
    .line 751
    move-result-object p0

    .line 752
    check-cast p0, Lxhd;

    .line 753
    .line 754
    const-string p2, "unhandled metricsType: %s"

    .line 755
    .line 756
    invoke-interface {p0, p2, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 757
    .line 758
    .line 759
    :goto_0
    move v1, v6

    .line 760
    :goto_1
    return v1
.end method
