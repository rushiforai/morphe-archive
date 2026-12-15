.class public final Ltay;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static final a:Lxhg;


# instance fields
.field private final b:Landroid/content/Context;

.field private final c:Ltbm;

.field private final d:Ltjz;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/voice/smartdictation/service/keyboardui/LearningCenterContentProviderImpl"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Ltay;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Ltjz;Ltbm;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ltay;->b:Landroid/content/Context;

    .line 5
    .line 6
    iput-object p2, p0, Ltay;->d:Ltjz;

    .line 7
    .line 8
    iput-object p3, p0, Ltay;->c:Ltbm;

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final a(II)Lkyu;
    .locals 4

    .line 1
    sget-object v0, Lkyu;->a:Lkyu;

    .line 2
    .line 3
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    iget-object p0, p0, Ltay;->b:Landroid/content/Context;

    .line 8
    .line 9
    invoke-virtual {p0, p1}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 10
    .line 11
    .line 12
    move-result-object v1

    .line 13
    sget-object v2, Ltbn;->f:Lxaf;

    .line 14
    .line 15
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 16
    .line 17
    .line 18
    move-result-object p1

    .line 19
    invoke-virtual {v2, p1}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 20
    .line 21
    .line 22
    move-result p1

    .line 23
    const/4 v2, 0x1

    .line 24
    if-nez p1, :cond_0

    .line 25
    .line 26
    new-array p1, v2, [Ljava/lang/Object;

    .line 27
    .line 28
    const/4 v3, 0x0

    .line 29
    aput-object v1, p1, v3

    .line 30
    .line 31
    const v1, 0x7f14010d

    .line 32
    .line 33
    .line 34
    invoke-virtual {p0, v1, p1}, Landroid/content/Context;->getString(I[Ljava/lang/Object;)Ljava/lang/String;

    .line 35
    .line 36
    .line 37
    move-result-object v1

    .line 38
    :cond_0
    invoke-virtual {p0, p2}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 39
    .line 40
    .line 41
    move-result-object p0

    .line 42
    sget-object p1, Lest;->a:Lest;

    .line 43
    .line 44
    invoke-virtual {p1}, Laaxe;->n()Laawz;

    .line 45
    .line 46
    .line 47
    move-result-object p1

    .line 48
    invoke-virtual {p1}, Laawz;->O()V

    .line 49
    .line 50
    .line 51
    iget-object p2, p1, Laawz;->b:Laaxe;

    .line 52
    .line 53
    check-cast p2, Lest;

    .line 54
    .line 55
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 56
    .line 57
    .line 58
    iput-object v1, p2, Lest;->c:Ljava/lang/String;

    .line 59
    .line 60
    invoke-virtual {p1}, Laawz;->O()V

    .line 61
    .line 62
    .line 63
    iget-object p2, p1, Laawz;->b:Laaxe;

    .line 64
    .line 65
    check-cast p2, Lest;

    .line 66
    .line 67
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 68
    .line 69
    .line 70
    iput-object p0, p2, Lest;->d:Ljava/lang/String;

    .line 71
    .line 72
    invoke-virtual {v0}, Laawz;->O()V

    .line 73
    .line 74
    .line 75
    iget-object p0, v0, Laawz;->b:Laaxe;

    .line 76
    .line 77
    check-cast p0, Lkyu;

    .line 78
    .line 79
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 80
    .line 81
    .line 82
    move-result-object p1

    .line 83
    check-cast p1, Lest;

    .line 84
    .line 85
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 86
    .line 87
    .line 88
    iput-object p1, p0, Lkyu;->c:Lest;

    .line 89
    .line 90
    iget p1, p0, Lkyu;->b:I

    .line 91
    .line 92
    or-int/2addr p1, v2

    .line 93
    iput p1, p0, Lkyu;->b:I

    .line 94
    .line 95
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 96
    .line 97
    .line 98
    move-result-object p0

    .line 99
    check-cast p0, Lkyu;

    .line 100
    .line 101
    return-object p0
.end method

.method public final b()Lkyt;
    .locals 8

    .line 1
    sget-object v0, Lszb;->b:Lszb;

    .line 2
    .line 3
    sget-object v1, Ltay;->a:Lxhg;

    .line 4
    .line 5
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    check-cast v1, Lxhd;

    .line 10
    .line 11
    const/16 v2, 0x36

    .line 12
    .line 13
    const-string v3, "LearningCenterContentProviderImpl.java"

    .line 14
    .line 15
    const-string v4, "com/google/android/libraries/inputmethod/voice/smartdictation/service/keyboardui/LearningCenterContentProviderImpl"

    .line 16
    .line 17
    const-string v5, "getLearningCenterContent"

    .line 18
    .line 19
    invoke-interface {v1, v4, v5, v2, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 20
    .line 21
    .line 22
    move-result-object v1

    .line 23
    check-cast v1, Lxhd;

    .line 24
    .line 25
    new-instance v2, Luuk;

    .line 26
    .line 27
    invoke-direct {v2, v0}, Luuk;-><init>(Ljava/lang/Enum;)V

    .line 28
    .line 29
    .line 30
    const-string v3, "#getLearningCenterContent with ClearCpabilities=%s [SD]"

    .line 31
    .line 32
    invoke-interface {v1, v3, v2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 33
    .line 34
    .line 35
    invoke-virtual {v0}, Lszb;->ordinal()I

    .line 36
    .line 37
    .line 38
    move-result v0

    .line 39
    if-eqz v0, :cond_1

    .line 40
    .line 41
    const/4 v1, 0x1

    .line 42
    if-ne v0, v1, :cond_0

    .line 43
    .line 44
    sget-object v0, Ltbn;->d:Lwyx;

    .line 45
    .line 46
    goto :goto_0

    .line 47
    :cond_0
    new-instance p0, Ljava/lang/RuntimeException;

    .line 48
    .line 49
    const/4 v0, 0x0

    .line 50
    invoke-direct {p0, v0, v0}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 51
    .line 52
    .line 53
    throw p0

    .line 54
    :cond_1
    sget-object v0, Ltbn;->e:Lwyx;

    .line 55
    .line 56
    :goto_0
    sget-object v1, Lkys;->a:Lkys;

    .line 57
    .line 58
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 59
    .line 60
    .line 61
    move-result-object v2

    .line 62
    iget-object v3, p0, Ltay;->b:Landroid/content/Context;

    .line 63
    .line 64
    const v4, 0x7f1400a4

    .line 65
    .line 66
    .line 67
    invoke-virtual {v3, v4}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 68
    .line 69
    .line 70
    move-result-object v4

    .line 71
    invoke-virtual {v2}, Laawz;->O()V

    .line 72
    .line 73
    .line 74
    iget-object v5, v2, Laawz;->b:Laaxe;

    .line 75
    .line 76
    check-cast v5, Lkys;

    .line 77
    .line 78
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 79
    .line 80
    .line 81
    iput-object v4, v5, Lkys;->b:Ljava/lang/String;

    .line 82
    .line 83
    const-string v4, "clearSupportEntries"

    .line 84
    .line 85
    invoke-static {v0, v4}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 86
    .line 87
    .line 88
    new-instance v4, Lacvd;

    .line 89
    .line 90
    const/16 v5, 0xa

    .line 91
    .line 92
    invoke-direct {v4, v5}, Lacvd;-><init>(I)V

    .line 93
    .line 94
    .line 95
    new-instance v5, Ltbl;

    .line 96
    .line 97
    const v6, 0x7f1400c8

    .line 98
    .line 99
    .line 100
    const v7, 0x7f1400c7

    .line 101
    .line 102
    .line 103
    invoke-direct {v5, v6, v7}, Ltbl;-><init>(II)V

    .line 104
    .line 105
    .line 106
    invoke-interface {v4, v5}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 107
    .line 108
    .line 109
    new-instance v5, Ltbl;

    .line 110
    .line 111
    const v6, 0x7f1400cc

    .line 112
    .line 113
    .line 114
    const v7, 0x7f1400cb

    .line 115
    .line 116
    .line 117
    invoke-direct {v5, v6, v7}, Ltbl;-><init>(II)V

    .line 118
    .line 119
    .line 120
    invoke-interface {v4, v5}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 121
    .line 122
    .line 123
    new-instance v5, Ltbl;

    .line 124
    .line 125
    const v6, 0x7f1400be

    .line 126
    .line 127
    .line 128
    const v7, 0x7f1400bd

    .line 129
    .line 130
    .line 131
    invoke-direct {v5, v6, v7}, Ltbl;-><init>(II)V

    .line 132
    .line 133
    .line 134
    invoke-interface {v4, v5}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 135
    .line 136
    .line 137
    invoke-interface {v4, v0}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 138
    .line 139
    .line 140
    new-instance v0, Ltbl;

    .line 141
    .line 142
    const v5, 0x7f1400c2

    .line 143
    .line 144
    .line 145
    const v6, 0x7f1400c1

    .line 146
    .line 147
    .line 148
    invoke-direct {v0, v5, v6}, Ltbl;-><init>(II)V

    .line 149
    .line 150
    .line 151
    invoke-interface {v4, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 152
    .line 153
    .line 154
    new-instance v0, Ltbl;

    .line 155
    .line 156
    const v5, 0x7f1400b0

    .line 157
    .line 158
    .line 159
    const v6, 0x7f1400af

    .line 160
    .line 161
    .line 162
    invoke-direct {v0, v5, v6}, Ltbl;-><init>(II)V

    .line 163
    .line 164
    .line 165
    invoke-interface {v4, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 166
    .line 167
    .line 168
    invoke-virtual {v4}, Lacvd;->f()Ljava/util/List;

    .line 169
    .line 170
    .line 171
    move-result-object v0

    .line 172
    invoke-static {v0}, Lwcs;->aL(Ljava/util/Collection;)Lwyx;

    .line 173
    .line 174
    .line 175
    move-result-object v0

    .line 176
    invoke-static {v0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 177
    .line 178
    .line 179
    move-result-object v0

    .line 180
    new-instance v4, Lsog;

    .line 181
    .line 182
    const/4 v5, 0x7

    .line 183
    invoke-direct {v4, p0, v5}, Lsog;-><init>(Ljava/lang/Object;I)V

    .line 184
    .line 185
    .line 186
    invoke-interface {v0, v4}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 187
    .line 188
    .line 189
    move-result-object v0

    .line 190
    sget-object v4, Lwwd;->a:Lj$/util/stream/Collector;

    .line 191
    .line 192
    invoke-interface {v0, v4}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 193
    .line 194
    .line 195
    move-result-object v0

    .line 196
    check-cast v0, Ljava/lang/Iterable;

    .line 197
    .line 198
    invoke-virtual {v2, v0}, Laawz;->al(Ljava/lang/Iterable;)V

    .line 199
    .line 200
    .line 201
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 202
    .line 203
    .line 204
    move-result-object v0

    .line 205
    check-cast v0, Lkys;

    .line 206
    .line 207
    sget-object v2, Ltbn;->b:Lwyx;

    .line 208
    .line 209
    invoke-static {v2}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 210
    .line 211
    .line 212
    move-result-object v2

    .line 213
    new-instance v5, Lsog;

    .line 214
    .line 215
    const/16 v6, 0x8

    .line 216
    .line 217
    invoke-direct {v5, p0, v6}, Lsog;-><init>(Ljava/lang/Object;I)V

    .line 218
    .line 219
    .line 220
    invoke-interface {v2, v5}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 221
    .line 222
    .line 223
    move-result-object v2

    .line 224
    invoke-interface {v2, v4}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 225
    .line 226
    .line 227
    move-result-object v2

    .line 228
    check-cast v2, Lwyx;

    .line 229
    .line 230
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 231
    .line 232
    .line 233
    move-result-object v4

    .line 234
    const v5, 0x7f1400a5

    .line 235
    .line 236
    .line 237
    invoke-virtual {v3, v5}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 238
    .line 239
    .line 240
    move-result-object v5

    .line 241
    invoke-virtual {v4}, Laawz;->O()V

    .line 242
    .line 243
    .line 244
    iget-object v6, v4, Laawz;->b:Laaxe;

    .line 245
    .line 246
    check-cast v6, Lkys;

    .line 247
    .line 248
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 249
    .line 250
    .line 251
    iput-object v5, v6, Lkys;->b:Ljava/lang/String;

    .line 252
    .line 253
    invoke-virtual {v4, v2}, Laawz;->al(Ljava/lang/Iterable;)V

    .line 254
    .line 255
    .line 256
    invoke-virtual {v4}, Laawz;->J()Laaxe;

    .line 257
    .line 258
    .line 259
    move-result-object v2

    .line 260
    check-cast v2, Lkys;

    .line 261
    .line 262
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 263
    .line 264
    .line 265
    move-result-object v1

    .line 266
    const v4, 0x7f1400a6

    .line 267
    .line 268
    .line 269
    invoke-virtual {v3, v4}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 270
    .line 271
    .line 272
    move-result-object v4

    .line 273
    invoke-virtual {v1}, Laawz;->O()V

    .line 274
    .line 275
    .line 276
    iget-object v5, v1, Laawz;->b:Laaxe;

    .line 277
    .line 278
    check-cast v5, Lkys;

    .line 279
    .line 280
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 281
    .line 282
    .line 283
    iput-object v4, v5, Lkys;->b:Ljava/lang/String;

    .line 284
    .line 285
    sget-object v4, Ltbn;->c:Lwyx;

    .line 286
    .line 287
    const/4 v5, 0x0

    .line 288
    invoke-virtual {v4, v5}, Lwyx;->E(I)Lxfp;

    .line 289
    .line 290
    .line 291
    move-result-object v4

    .line 292
    :goto_1
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 293
    .line 294
    .line 295
    move-result v5

    .line 296
    if-eqz v5, :cond_2

    .line 297
    .line 298
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 299
    .line 300
    .line 301
    move-result-object v5

    .line 302
    check-cast v5, Ltbl;

    .line 303
    .line 304
    iget v6, v5, Ltbl;->a:I

    .line 305
    .line 306
    iget v5, v5, Ltbl;->b:I

    .line 307
    .line 308
    invoke-virtual {p0, v6, v5}, Ltay;->a(II)Lkyu;

    .line 309
    .line 310
    .line 311
    move-result-object v5

    .line 312
    invoke-virtual {v1}, Laawz;->O()V

    .line 313
    .line 314
    .line 315
    iget-object v6, v1, Laawz;->b:Laaxe;

    .line 316
    .line 317
    check-cast v6, Lkys;

    .line 318
    .line 319
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 320
    .line 321
    .line 322
    invoke-virtual {v6}, Lkys;->b()V

    .line 323
    .line 324
    .line 325
    iget-object v6, v6, Lkys;->c:Laaxu;

    .line 326
    .line 327
    invoke-interface {v6, v5}, Laaxu;->add(Ljava/lang/Object;)Z

    .line 328
    .line 329
    .line 330
    goto :goto_1

    .line 331
    :cond_2
    sget-object p0, Lkyt;->a:Lkyt;

    .line 332
    .line 333
    invoke-virtual {p0}, Laaxe;->n()Laawz;

    .line 334
    .line 335
    .line 336
    move-result-object p0

    .line 337
    const v4, 0x7f1400d3

    .line 338
    .line 339
    .line 340
    invoke-virtual {v3, v4}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 341
    .line 342
    .line 343
    move-result-object v3

    .line 344
    invoke-virtual {p0}, Laawz;->O()V

    .line 345
    .line 346
    .line 347
    iget-object v4, p0, Laawz;->b:Laaxe;

    .line 348
    .line 349
    check-cast v4, Lkyt;

    .line 350
    .line 351
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 352
    .line 353
    .line 354
    iput-object v3, v4, Lkyt;->b:Ljava/lang/String;

    .line 355
    .line 356
    invoke-virtual {p0, v0}, Laawz;->an(Lkys;)V

    .line 357
    .line 358
    .line 359
    invoke-virtual {p0, v2}, Laawz;->an(Lkys;)V

    .line 360
    .line 361
    .line 362
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 363
    .line 364
    .line 365
    move-result-object v0

    .line 366
    check-cast v0, Lkys;

    .line 367
    .line 368
    invoke-virtual {p0, v0}, Laawz;->an(Lkys;)V

    .line 369
    .line 370
    .line 371
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 372
    .line 373
    .line 374
    move-result-object p0

    .line 375
    check-cast p0, Lkyt;

    .line 376
    .line 377
    return-object p0
.end method
