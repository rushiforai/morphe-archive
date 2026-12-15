.class public final synthetic Luac;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwqz;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/util/List;

.field public final synthetic b:Ljava/lang/Object;

.field public final synthetic c:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/util/List;Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p4, p0, Luac;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Luac;->b:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Luac;->a:Ljava/util/List;

    .line 9
    .line 10
    iput-object p3, p0, Luac;->c:Ljava/lang/Object;

    .line 11
    .line 12
    return-void
.end method


# virtual methods
.method public final apply(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 14

    .line 1
    iget v0, p0, Luac;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x4

    .line 4
    const/4 v2, 0x1

    .line 5
    if-eqz v0, :cond_3

    .line 6
    .line 7
    check-cast p1, Ltio;

    .line 8
    .line 9
    new-instance v0, Lwza;

    .line 10
    .line 11
    invoke-direct {v0, v1}, Lwza;-><init>(I)V

    .line 12
    .line 13
    .line 14
    iget-object v1, p0, Luac;->a:Ljava/util/List;

    .line 15
    .line 16
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 17
    .line 18
    .line 19
    move-result v3

    .line 20
    const/4 v4, 0x0

    .line 21
    move v5, v4

    .line 22
    move v6, v5

    .line 23
    :goto_0
    iget-object v7, p0, Luac;->b:Ljava/lang/Object;

    .line 24
    .line 25
    if-ge v5, v3, :cond_1

    .line 26
    .line 27
    invoke-interface {v1, v5}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 28
    .line 29
    .line 30
    move-result-object v7

    .line 31
    check-cast v7, Ljava/util/Locale;

    .line 32
    .line 33
    invoke-virtual {v7}, Ljava/util/Locale;->toLanguageTag()Ljava/lang/String;

    .line 34
    .line 35
    .line 36
    move-result-object v8

    .line 37
    invoke-static {p1, v8}, Ltip;->n(Ltio;Ljava/lang/String;)Lkzh;

    .line 38
    .line 39
    .line 40
    move-result-object v8

    .line 41
    sget-object v9, Lkzh;->b:Lkzh;

    .line 42
    .line 43
    if-ne v8, v9, :cond_0

    .line 44
    .line 45
    move v9, v4

    .line 46
    goto :goto_1

    .line 47
    :cond_0
    move v9, v2

    .line 48
    :goto_1
    xor-int/2addr v9, v2

    .line 49
    or-int/2addr v6, v9

    .line 50
    invoke-virtual {v0, v7, v8}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 51
    .line 52
    .line 53
    add-int/lit8 v5, v5, 0x1

    .line 54
    .line 55
    goto :goto_0

    .line 56
    :cond_1
    if-eqz v6, :cond_2

    .line 57
    .line 58
    iget-object p0, p0, Luac;->c:Ljava/lang/Object;

    .line 59
    .line 60
    move-object v1, p0

    .line 61
    check-cast v1, Lwyx;

    .line 62
    .line 63
    invoke-virtual {v1}, Lwyx;->isEmpty()Z

    .line 64
    .line 65
    .line 66
    move-result v1

    .line 67
    if-nez v1, :cond_2

    .line 68
    .line 69
    check-cast v7, Ltip;

    .line 70
    .line 71
    invoke-virtual {v7, p1, p0}, Ltip;->l(Ltio;Ljava/util/Collection;)V

    .line 72
    .line 73
    .line 74
    :cond_2
    invoke-virtual {v0, v4}, Lwza;->f(Z)Lwze;

    .line 75
    .line 76
    .line 77
    move-result-object p0

    .line 78
    return-object p0

    .line 79
    :cond_3
    iget-object v0, p0, Luac;->a:Ljava/util/List;

    .line 80
    .line 81
    check-cast p1, Ljava/util/List;

    .line 82
    .line 83
    invoke-interface {v0, p1}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 84
    .line 85
    .line 86
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 87
    .line 88
    .line 89
    move-result-object p1

    .line 90
    :goto_2
    iget-object v0, p0, Luac;->c:Ljava/lang/Object;

    .line 91
    .line 92
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 93
    .line 94
    .line 95
    move-result v3

    .line 96
    if-eqz v3, :cond_a

    .line 97
    .line 98
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 99
    .line 100
    .line 101
    move-result-object v3

    .line 102
    check-cast v3, Ltxq;

    .line 103
    .line 104
    iget-object v4, v3, Ltxq;->o:Laaxu;

    .line 105
    .line 106
    invoke-interface {v4}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 107
    .line 108
    .line 109
    move-result-object v4

    .line 110
    :goto_3
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 111
    .line 112
    .line 113
    move-result v5

    .line 114
    if-eqz v5, :cond_9

    .line 115
    .line 116
    iget-object v5, p0, Luac;->b:Ljava/lang/Object;

    .line 117
    .line 118
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 119
    .line 120
    .line 121
    move-result-object v6

    .line 122
    check-cast v6, Ltxn;

    .line 123
    .line 124
    iget v7, v3, Ltxq;->j:I

    .line 125
    .line 126
    invoke-static {v7}, La;->at(I)I

    .line 127
    .line 128
    .line 129
    move-result v7

    .line 130
    if-nez v7, :cond_4

    .line 131
    .line 132
    move v7, v2

    .line 133
    :cond_4
    check-cast v5, Lucv;

    .line 134
    .line 135
    iget-object v5, v5, Lucv;->g:Ljava/lang/Object;

    .line 136
    .line 137
    sget-object v8, Ltya;->a:Ltya;

    .line 138
    .line 139
    invoke-virtual {v8}, Laaxe;->n()Laawz;

    .line 140
    .line 141
    .line 142
    move-result-object v8

    .line 143
    invoke-static {v6}, Lvki;->Y(Ltxn;)Ljava/lang/String;

    .line 144
    .line 145
    .line 146
    move-result-object v9

    .line 147
    check-cast v5, Landroid/content/Context;

    .line 148
    .line 149
    invoke-static {v5}, Lvki;->as(Landroid/content/Context;)Lubd;

    .line 150
    .line 151
    .line 152
    move-result-object v5

    .line 153
    invoke-virtual {v5}, Lubd;->ordinal()I

    .line 154
    .line 155
    .line 156
    move-result v5

    .line 157
    const/4 v10, 0x2

    .line 158
    if-eqz v5, :cond_7

    .line 159
    .line 160
    if-eq v5, v2, :cond_5

    .line 161
    .line 162
    if-ne v5, v10, :cond_8

    .line 163
    .line 164
    add-int/lit8 v7, v7, -0x1

    .line 165
    .line 166
    invoke-virtual {v8}, Laawz;->O()V

    .line 167
    .line 168
    .line 169
    iget-object v5, v8, Laawz;->b:Laaxe;

    .line 170
    .line 171
    check-cast v5, Ltya;

    .line 172
    .line 173
    invoke-static {v9}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 174
    .line 175
    .line 176
    iget v6, v5, Ltya;->b:I

    .line 177
    .line 178
    or-int/2addr v6, v1

    .line 179
    iput v6, v5, Ltya;->b:I

    .line 180
    .line 181
    iput-object v9, v5, Ltya;->e:Ljava/lang/String;

    .line 182
    .line 183
    invoke-virtual {v8}, Laawz;->O()V

    .line 184
    .line 185
    .line 186
    iget-object v5, v8, Laawz;->b:Laaxe;

    .line 187
    .line 188
    check-cast v5, Ltya;

    .line 189
    .line 190
    iput v7, v5, Ltya;->f:I

    .line 191
    .line 192
    iget v6, v5, Ltya;->b:I

    .line 193
    .line 194
    or-int/lit8 v6, v6, 0x8

    .line 195
    .line 196
    iput v6, v5, Ltya;->b:I

    .line 197
    .line 198
    goto/16 :goto_4

    .line 199
    .line 200
    :cond_5
    add-int/lit8 v7, v7, -0x1

    .line 201
    .line 202
    iget-object v5, v6, Ltxn;->d:Ljava/lang/String;

    .line 203
    .line 204
    invoke-virtual {v8}, Laawz;->O()V

    .line 205
    .line 206
    .line 207
    iget-object v11, v8, Laawz;->b:Laaxe;

    .line 208
    .line 209
    check-cast v11, Ltya;

    .line 210
    .line 211
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 212
    .line 213
    .line 214
    iget v12, v11, Ltya;->b:I

    .line 215
    .line 216
    or-int/2addr v12, v2

    .line 217
    iput v12, v11, Ltya;->b:I

    .line 218
    .line 219
    iput-object v5, v11, Ltya;->c:Ljava/lang/String;

    .line 220
    .line 221
    iget-wide v11, v6, Ltxn;->e:J

    .line 222
    .line 223
    invoke-virtual {v8}, Laawz;->O()V

    .line 224
    .line 225
    .line 226
    iget-object v5, v8, Laawz;->b:Laaxe;

    .line 227
    .line 228
    check-cast v5, Ltya;

    .line 229
    .line 230
    iget v13, v5, Ltya;->b:I

    .line 231
    .line 232
    or-int/2addr v13, v10

    .line 233
    iput v13, v5, Ltya;->b:I

    .line 234
    .line 235
    iput-wide v11, v5, Ltya;->d:J

    .line 236
    .line 237
    invoke-virtual {v8}, Laawz;->O()V

    .line 238
    .line 239
    .line 240
    iget-object v5, v8, Laawz;->b:Laaxe;

    .line 241
    .line 242
    check-cast v5, Ltya;

    .line 243
    .line 244
    invoke-static {v9}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 245
    .line 246
    .line 247
    iget v10, v5, Ltya;->b:I

    .line 248
    .line 249
    or-int/2addr v10, v1

    .line 250
    iput v10, v5, Ltya;->b:I

    .line 251
    .line 252
    iput-object v9, v5, Ltya;->e:Ljava/lang/String;

    .line 253
    .line 254
    invoke-virtual {v8}, Laawz;->O()V

    .line 255
    .line 256
    .line 257
    iget-object v5, v8, Laawz;->b:Laaxe;

    .line 258
    .line 259
    check-cast v5, Ltya;

    .line 260
    .line 261
    iput v7, v5, Ltya;->f:I

    .line 262
    .line 263
    iget v7, v5, Ltya;->b:I

    .line 264
    .line 265
    or-int/lit8 v7, v7, 0x8

    .line 266
    .line 267
    iput v7, v5, Ltya;->b:I

    .line 268
    .line 269
    iget v5, v6, Ltxn;->b:I

    .line 270
    .line 271
    and-int/lit8 v5, v5, 0x20

    .line 272
    .line 273
    if-eqz v5, :cond_8

    .line 274
    .line 275
    iget-object v5, v6, Ltxn;->h:Labnr;

    .line 276
    .line 277
    if-nez v5, :cond_6

    .line 278
    .line 279
    sget-object v5, Labnr;->a:Labnr;

    .line 280
    .line 281
    :cond_6
    invoke-virtual {v8}, Laawz;->O()V

    .line 282
    .line 283
    .line 284
    iget-object v6, v8, Laawz;->b:Laaxe;

    .line 285
    .line 286
    check-cast v6, Ltya;

    .line 287
    .line 288
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 289
    .line 290
    .line 291
    iput-object v5, v6, Ltya;->g:Labnr;

    .line 292
    .line 293
    iget v5, v6, Ltya;->b:I

    .line 294
    .line 295
    or-int/lit8 v5, v5, 0x10

    .line 296
    .line 297
    iput v5, v6, Ltya;->b:I

    .line 298
    .line 299
    goto :goto_4

    .line 300
    :cond_7
    add-int/lit8 v7, v7, -0x1

    .line 301
    .line 302
    iget-object v5, v6, Ltxn;->d:Ljava/lang/String;

    .line 303
    .line 304
    invoke-virtual {v8}, Laawz;->O()V

    .line 305
    .line 306
    .line 307
    iget-object v11, v8, Laawz;->b:Laaxe;

    .line 308
    .line 309
    check-cast v11, Ltya;

    .line 310
    .line 311
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 312
    .line 313
    .line 314
    iget v12, v11, Ltya;->b:I

    .line 315
    .line 316
    or-int/2addr v12, v2

    .line 317
    iput v12, v11, Ltya;->b:I

    .line 318
    .line 319
    iput-object v5, v11, Ltya;->c:Ljava/lang/String;

    .line 320
    .line 321
    iget-wide v5, v6, Ltxn;->e:J

    .line 322
    .line 323
    invoke-virtual {v8}, Laawz;->O()V

    .line 324
    .line 325
    .line 326
    iget-object v11, v8, Laawz;->b:Laaxe;

    .line 327
    .line 328
    check-cast v11, Ltya;

    .line 329
    .line 330
    iget v12, v11, Ltya;->b:I

    .line 331
    .line 332
    or-int/2addr v12, v10

    .line 333
    iput v12, v11, Ltya;->b:I

    .line 334
    .line 335
    iput-wide v5, v11, Ltya;->d:J

    .line 336
    .line 337
    invoke-virtual {v8}, Laawz;->O()V

    .line 338
    .line 339
    .line 340
    iget-object v5, v8, Laawz;->b:Laaxe;

    .line 341
    .line 342
    check-cast v5, Ltya;

    .line 343
    .line 344
    invoke-static {v9}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 345
    .line 346
    .line 347
    iget v6, v5, Ltya;->b:I

    .line 348
    .line 349
    or-int/2addr v6, v1

    .line 350
    iput v6, v5, Ltya;->b:I

    .line 351
    .line 352
    iput-object v9, v5, Ltya;->e:Ljava/lang/String;

    .line 353
    .line 354
    invoke-virtual {v8}, Laawz;->O()V

    .line 355
    .line 356
    .line 357
    iget-object v5, v8, Laawz;->b:Laaxe;

    .line 358
    .line 359
    check-cast v5, Ltya;

    .line 360
    .line 361
    iput v7, v5, Ltya;->f:I

    .line 362
    .line 363
    iget v6, v5, Ltya;->b:I

    .line 364
    .line 365
    or-int/lit8 v6, v6, 0x8

    .line 366
    .line 367
    iput v6, v5, Ltya;->b:I

    .line 368
    .line 369
    :cond_8
    :goto_4
    invoke-virtual {v8}, Laawz;->J()Laaxe;

    .line 370
    .line 371
    .line 372
    move-result-object v5

    .line 373
    check-cast v5, Ltya;

    .line 374
    .line 375
    invoke-interface {v0, v5}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 376
    .line 377
    .line 378
    goto/16 :goto_3

    .line 379
    .line 380
    :cond_9
    goto/16 :goto_2

    .line 381
    .line 382
    :cond_a
    move-object p0, v0

    .line 383
    return-object p0
.end method
