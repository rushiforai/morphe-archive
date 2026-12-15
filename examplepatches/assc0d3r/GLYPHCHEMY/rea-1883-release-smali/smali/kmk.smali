.class public final Lkmk;
.super Lqhj;
.source "PG"


# static fields
.field private static final a:[Lqic;

.field private static final f:Lxhg;


# instance fields
.field private final g:Lkmj;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    const/4 v0, 0x6

    .line 2
    new-array v0, v0, [Lqic;

    .line 3
    .line 4
    const/4 v1, 0x0

    .line 5
    sget-object v2, Lsez;->e:Lsez;

    .line 6
    .line 7
    aput-object v2, v0, v1

    .line 8
    .line 9
    const/4 v1, 0x1

    .line 10
    sget-object v2, Lsez;->b:Lsez;

    .line 11
    .line 12
    aput-object v2, v0, v1

    .line 13
    .line 14
    const/4 v1, 0x2

    .line 15
    sget-object v2, Lsez;->a:Lsez;

    .line 16
    .line 17
    aput-object v2, v0, v1

    .line 18
    .line 19
    const/4 v1, 0x3

    .line 20
    sget-object v2, Lsez;->f:Lsez;

    .line 21
    .line 22
    aput-object v2, v0, v1

    .line 23
    .line 24
    const/4 v1, 0x4

    .line 25
    sget-object v2, Lsez;->d:Lsez;

    .line 26
    .line 27
    aput-object v2, v0, v1

    .line 28
    .line 29
    const/4 v1, 0x5

    .line 30
    sget-object v2, Lsez;->c:Lsez;

    .line 31
    .line 32
    aput-object v2, v0, v1

    .line 33
    .line 34
    sput-object v0, Lkmk;->a:[Lqic;

    .line 35
    .line 36
    const-string v0, "com/google/android/apps/inputmethod/libs/undo/metricprocessor/UndoMetricsProcessorHelper"

    .line 37
    .line 38
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 39
    .line 40
    .line 41
    move-result-object v0

    .line 42
    sput-object v0, Lkmk;->f:Lxhg;

    .line 43
    .line 44
    return-void
.end method

.method public constructor <init>(Lkmj;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Lqhj;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lkmk;->g:Lkmj;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a()[Lqic;
    .locals 0

    .line 1
    sget-object p0, Lkmk;->a:[Lqic;

    .line 2
    .line 3
    return-object p0
.end method

.method protected final b(Lqic;[Ljava/lang/Object;)Z
    .locals 7

    .line 1
    sget-object v0, Lsez;->e:Lsez;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    const/4 v2, 0x0

    .line 5
    if-ne v0, p1, :cond_1

    .line 6
    .line 7
    iget-object p0, p0, Lkmk;->g:Lkmj;

    .line 8
    .line 9
    aget-object p1, p2, v2

    .line 10
    .line 11
    check-cast p1, Lxwh;

    .line 12
    .line 13
    if-nez p1, :cond_0

    .line 14
    .line 15
    const-string p2, "operation"

    .line 16
    .line 17
    invoke-static {p2}, Lacyo;->i(Ljava/lang/String;)V

    .line 18
    .line 19
    .line 20
    :cond_0
    iget-object p0, p0, Lkmj;->a:Lqhs;

    .line 21
    .line 22
    iget p1, p1, Lxwh;->e:I

    .line 23
    .line 24
    const-string p2, "Undo.Edit"

    .line 25
    .line 26
    invoke-interface {p0, p2, p1}, Lqhs;->d(Ljava/lang/String;I)V

    .line 27
    .line 28
    .line 29
    return v1

    .line 30
    :cond_1
    sget-object v0, Lsez;->b:Lsez;

    .line 31
    .line 32
    if-ne v0, p1, :cond_2

    .line 33
    .line 34
    iget-object p0, p0, Lkmk;->g:Lkmj;

    .line 35
    .line 36
    sget-object p1, Lxwj;->a:Lxwj;

    .line 37
    .line 38
    iput-object p1, p0, Lkmj;->b:Lxwj;

    .line 39
    .line 40
    iput-boolean v2, p0, Lkmj;->c:Z

    .line 41
    .line 42
    iput-boolean v2, p0, Lkmj;->d:Z

    .line 43
    .line 44
    return v1

    .line 45
    :cond_2
    sget-object v0, Lsez;->a:Lsez;

    .line 46
    .line 47
    if-ne v0, p1, :cond_4

    .line 48
    .line 49
    iget-object p0, p0, Lkmk;->g:Lkmj;

    .line 50
    .line 51
    aget-object p1, p2, v2

    .line 52
    .line 53
    check-cast p1, Lxwj;

    .line 54
    .line 55
    if-nez p1, :cond_3

    .line 56
    .line 57
    const-string p2, "source"

    .line 58
    .line 59
    invoke-static {p2}, Lacyo;->i(Ljava/lang/String;)V

    .line 60
    .line 61
    .line 62
    :cond_3
    iput-object p1, p0, Lkmj;->b:Lxwj;

    .line 63
    .line 64
    iput-boolean v2, p0, Lkmj;->c:Z

    .line 65
    .line 66
    iput-boolean v2, p0, Lkmj;->d:Z

    .line 67
    .line 68
    iget-object p1, p0, Lkmj;->a:Lqhs;

    .line 69
    .line 70
    iget-object p0, p0, Lkmj;->b:Lxwj;

    .line 71
    .line 72
    iget p0, p0, Lxwj;->k:I

    .line 73
    .line 74
    const-string p2, "Undo.Chip.Shown"

    .line 75
    .line 76
    invoke-interface {p1, p2, p0}, Lqhs;->d(Ljava/lang/String;I)V

    .line 77
    .line 78
    .line 79
    return v1

    .line 80
    :cond_4
    sget-object v0, Lsez;->f:Lsez;

    .line 81
    .line 82
    const-string v3, "reasons"

    .line 83
    .line 84
    if-ne v0, p1, :cond_6

    .line 85
    .line 86
    iget-object p0, p0, Lkmk;->g:Lkmj;

    .line 87
    .line 88
    aget-object p1, p2, v2

    .line 89
    .line 90
    check-cast p1, Ljava/util/Collection;

    .line 91
    .line 92
    if-nez p1, :cond_5

    .line 93
    .line 94
    invoke-static {v3}, Lacyo;->i(Ljava/lang/String;)V

    .line 95
    .line 96
    .line 97
    :cond_5
    invoke-interface {p1}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 98
    .line 99
    .line 100
    move-result-object p1

    .line 101
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 102
    .line 103
    .line 104
    move-result p2

    .line 105
    if-eqz p2, :cond_11

    .line 106
    .line 107
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 108
    .line 109
    .line 110
    move-result-object p2

    .line 111
    check-cast p2, Lxwi;

    .line 112
    .line 113
    iget-object v0, p0, Lkmj;->a:Lqhs;

    .line 114
    .line 115
    iget p2, p2, Lxwi;->d:I

    .line 116
    .line 117
    const-string v2, "Undo.Edit.Fallback"

    .line 118
    .line 119
    invoke-interface {v0, v2, p2}, Lqhs;->d(Ljava/lang/String;I)V

    .line 120
    .line 121
    .line 122
    goto :goto_0

    .line 123
    :cond_6
    sget-object v0, Lsez;->d:Lsez;

    .line 124
    .line 125
    if-ne v0, p1, :cond_8

    .line 126
    .line 127
    iget-object p0, p0, Lkmk;->g:Lkmj;

    .line 128
    .line 129
    aget-object p1, p2, v2

    .line 130
    .line 131
    check-cast p1, Lpgc;

    .line 132
    .line 133
    if-nez p1, :cond_7

    .line 134
    .line 135
    const-string p2, "reason"

    .line 136
    .line 137
    invoke-static {p2}, Lacyo;->i(Ljava/lang/String;)V

    .line 138
    .line 139
    .line 140
    :cond_7
    invoke-static {p1}, Lkmj;->c(Lpgc;)Ljava/util/List;

    .line 141
    .line 142
    .line 143
    move-result-object p1

    .line 144
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 145
    .line 146
    .line 147
    move-result-object p1

    .line 148
    :goto_1
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 149
    .line 150
    .line 151
    move-result p2

    .line 152
    if-eqz p2, :cond_11

    .line 153
    .line 154
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 155
    .line 156
    .line 157
    move-result-object p2

    .line 158
    check-cast p2, Lxwk;

    .line 159
    .line 160
    iget-object v0, p0, Lkmj;->a:Lqhs;

    .line 161
    .line 162
    iget p2, p2, Lxwk;->t:I

    .line 163
    .line 164
    const-string v2, "Undo.Offered.Reason"

    .line 165
    .line 166
    invoke-interface {v0, v2, p2}, Lqhs;->d(Ljava/lang/String;I)V

    .line 167
    .line 168
    .line 169
    goto :goto_1

    .line 170
    :cond_8
    sget-object v0, Lsez;->c:Lsez;

    .line 171
    .line 172
    const-string v4, "doProcessMetrics"

    .line 173
    .line 174
    const-string v5, "com/google/android/apps/inputmethod/libs/undo/metricprocessor/UndoMetricsProcessorHelper"

    .line 175
    .line 176
    const-string v6, "UndoMetricsProcessorHelper.java"

    .line 177
    .line 178
    if-ne v0, p1, :cond_10

    .line 179
    .line 180
    aget-object p1, p2, v2

    .line 181
    .line 182
    if-nez p1, :cond_9

    .line 183
    .line 184
    sget-object p0, Lkmk;->f:Lxhg;

    .line 185
    .line 186
    sget-object p1, Lood;->a:Lood;

    .line 187
    .line 188
    invoke-virtual {p0, p1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 189
    .line 190
    .line 191
    move-result-object p0

    .line 192
    const/16 p1, 0x2e

    .line 193
    .line 194
    invoke-interface {p0, v5, v4, p1, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 195
    .line 196
    .line 197
    move-result-object p0

    .line 198
    check-cast p0, Lxhd;

    .line 199
    .line 200
    const-string p1, "the 0th argument is null!"

    .line 201
    .line 202
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 203
    .line 204
    .line 205
    goto/16 :goto_6

    .line 206
    .line 207
    :cond_9
    iget-object p0, p0, Lkmk;->g:Lkmj;

    .line 208
    .line 209
    check-cast p1, Ljava/lang/Number;

    .line 210
    .line 211
    invoke-virtual {p1}, Ljava/lang/Number;->intValue()I

    .line 212
    .line 213
    .line 214
    move-result p1

    .line 215
    aget-object p2, p2, v1

    .line 216
    .line 217
    check-cast p2, Ljava/util/Collection;

    .line 218
    .line 219
    if-nez p2, :cond_a

    .line 220
    .line 221
    invoke-static {v3}, Lacyo;->i(Ljava/lang/String;)V

    .line 222
    .line 223
    .line 224
    :cond_a
    if-gez p1, :cond_d

    .line 225
    .line 226
    iget-boolean p1, p0, Lkmj;->c:Z

    .line 227
    .line 228
    if-nez p1, :cond_b

    .line 229
    .line 230
    iget-object p1, p0, Lkmj;->a:Lqhs;

    .line 231
    .line 232
    iget-object v0, p0, Lkmj;->b:Lxwj;

    .line 233
    .line 234
    iget v0, v0, Lxwj;->k:I

    .line 235
    .line 236
    const-string v2, "Undo.Undo.Trigger.FirstAction"

    .line 237
    .line 238
    invoke-interface {p1, v2, v0}, Lqhs;->d(Ljava/lang/String;I)V

    .line 239
    .line 240
    .line 241
    iput-boolean v1, p0, Lkmj;->c:Z

    .line 242
    .line 243
    :cond_b
    iget-object p1, p0, Lkmj;->a:Lqhs;

    .line 244
    .line 245
    iget-object p0, p0, Lkmj;->b:Lxwj;

    .line 246
    .line 247
    invoke-virtual {p0}, Lxwj;->ordinal()I

    .line 248
    .line 249
    .line 250
    move-result p0

    .line 251
    const-string v0, "Undo.Undo.Trigger.Total"

    .line 252
    .line 253
    invoke-interface {p1, v0, p0}, Lqhs;->d(Ljava/lang/String;I)V

    .line 254
    .line 255
    .line 256
    new-instance p0, Ljava/util/ArrayList;

    .line 257
    .line 258
    invoke-direct {p0}, Ljava/util/ArrayList;-><init>()V

    .line 259
    .line 260
    .line 261
    invoke-interface {p2}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 262
    .line 263
    .line 264
    move-result-object p2

    .line 265
    :goto_2
    invoke-interface {p2}, Ljava/util/Iterator;->hasNext()Z

    .line 266
    .line 267
    .line 268
    move-result v0

    .line 269
    if-eqz v0, :cond_c

    .line 270
    .line 271
    invoke-interface {p2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 272
    .line 273
    .line 274
    move-result-object v0

    .line 275
    check-cast v0, Lpgc;

    .line 276
    .line 277
    invoke-static {v0}, Lkmj;->c(Lpgc;)Ljava/util/List;

    .line 278
    .line 279
    .line 280
    move-result-object v0

    .line 281
    invoke-static {p0, v0}, Lzws;->aC(Ljava/util/Collection;Ljava/lang/Iterable;)V

    .line 282
    .line 283
    .line 284
    goto :goto_2

    .line 285
    :cond_c
    invoke-interface {p0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 286
    .line 287
    .line 288
    move-result-object p0

    .line 289
    :goto_3
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 290
    .line 291
    .line 292
    move-result p2

    .line 293
    if-eqz p2, :cond_11

    .line 294
    .line 295
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 296
    .line 297
    .line 298
    move-result-object p2

    .line 299
    check-cast p2, Lxwk;

    .line 300
    .line 301
    iget p2, p2, Lxwk;->t:I

    .line 302
    .line 303
    const-string v0, "Undo.Undo.Reason"

    .line 304
    .line 305
    invoke-interface {p1, v0, p2}, Lqhs;->d(Ljava/lang/String;I)V

    .line 306
    .line 307
    .line 308
    goto :goto_3

    .line 309
    :cond_d
    if-lez p1, :cond_11

    .line 310
    .line 311
    iget-boolean p1, p0, Lkmj;->d:Z

    .line 312
    .line 313
    if-nez p1, :cond_e

    .line 314
    .line 315
    iget-object p1, p0, Lkmj;->a:Lqhs;

    .line 316
    .line 317
    iget-object v0, p0, Lkmj;->b:Lxwj;

    .line 318
    .line 319
    iget v0, v0, Lxwj;->k:I

    .line 320
    .line 321
    const-string v2, "Undo.Redo.Trigger.FirstAction"

    .line 322
    .line 323
    invoke-interface {p1, v2, v0}, Lqhs;->d(Ljava/lang/String;I)V

    .line 324
    .line 325
    .line 326
    iput-boolean v1, p0, Lkmj;->d:Z

    .line 327
    .line 328
    :cond_e
    iget-object p1, p0, Lkmj;->a:Lqhs;

    .line 329
    .line 330
    iget-object p0, p0, Lkmj;->b:Lxwj;

    .line 331
    .line 332
    invoke-virtual {p0}, Lxwj;->ordinal()I

    .line 333
    .line 334
    .line 335
    move-result p0

    .line 336
    const-string v0, "Undo.Redo.Trigger.Total"

    .line 337
    .line 338
    invoke-interface {p1, v0, p0}, Lqhs;->d(Ljava/lang/String;I)V

    .line 339
    .line 340
    .line 341
    new-instance p0, Ljava/util/ArrayList;

    .line 342
    .line 343
    invoke-direct {p0}, Ljava/util/ArrayList;-><init>()V

    .line 344
    .line 345
    .line 346
    invoke-interface {p2}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 347
    .line 348
    .line 349
    move-result-object p2

    .line 350
    :goto_4
    invoke-interface {p2}, Ljava/util/Iterator;->hasNext()Z

    .line 351
    .line 352
    .line 353
    move-result v0

    .line 354
    if-eqz v0, :cond_f

    .line 355
    .line 356
    invoke-interface {p2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 357
    .line 358
    .line 359
    move-result-object v0

    .line 360
    check-cast v0, Lpgc;

    .line 361
    .line 362
    invoke-static {v0}, Lkmj;->c(Lpgc;)Ljava/util/List;

    .line 363
    .line 364
    .line 365
    move-result-object v0

    .line 366
    invoke-static {p0, v0}, Lzws;->aC(Ljava/util/Collection;Ljava/lang/Iterable;)V

    .line 367
    .line 368
    .line 369
    goto :goto_4

    .line 370
    :cond_f
    invoke-interface {p0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 371
    .line 372
    .line 373
    move-result-object p0

    .line 374
    :goto_5
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 375
    .line 376
    .line 377
    move-result p2

    .line 378
    if-eqz p2, :cond_11

    .line 379
    .line 380
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 381
    .line 382
    .line 383
    move-result-object p2

    .line 384
    check-cast p2, Lxwk;

    .line 385
    .line 386
    iget p2, p2, Lxwk;->t:I

    .line 387
    .line 388
    const-string v0, "Undo.Redo.Reason"

    .line 389
    .line 390
    invoke-interface {p1, v0, p2}, Lqhs;->d(Ljava/lang/String;I)V

    .line 391
    .line 392
    .line 393
    goto :goto_5

    .line 394
    :cond_10
    sget-object p0, Lkmk;->f:Lxhg;

    .line 395
    .line 396
    sget-object p2, Lood;->a:Lood;

    .line 397
    .line 398
    invoke-virtual {p0, p2}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 399
    .line 400
    .line 401
    move-result-object p0

    .line 402
    const/16 p2, 0x34

    .line 403
    .line 404
    invoke-interface {p0, v5, v4, p2, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 405
    .line 406
    .line 407
    move-result-object p0

    .line 408
    check-cast p0, Lxhd;

    .line 409
    .line 410
    const-string p2, "unhandled metricsType: %s"

    .line 411
    .line 412
    invoke-interface {p0, p2, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 413
    .line 414
    .line 415
    :goto_6
    move v1, v2

    .line 416
    :cond_11
    return v1
.end method
