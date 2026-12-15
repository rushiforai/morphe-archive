.class public final synthetic Likm;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/function/Function;


# instance fields
.field public final synthetic a:Likn;


# direct methods
.method public synthetic constructor <init>(Likn;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Likm;->a:Likn;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final synthetic andThen(Ljava/util/function/Function;)Ljava/util/function/Function;
    .locals 0

    .line 1
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$andThen(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final apply(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 6

    .line 1
    check-cast p1, Lmkn;

    .line 2
    .line 3
    invoke-static {p1}, Lwcs;->bA(Ljava/lang/Object;)V

    .line 4
    .line 5
    .line 6
    iget-object v0, p1, Lmkn;->h:Lmki;

    .line 7
    .line 8
    if-nez v0, :cond_0

    .line 9
    .line 10
    sget-object v0, Lmki;->a:Lmki;

    .line 11
    .line 12
    :cond_0
    iget v0, v0, Lmki;->b:I

    .line 13
    .line 14
    and-int/lit8 v0, v0, 0x20

    .line 15
    .line 16
    if-eqz v0, :cond_2

    .line 17
    .line 18
    iget-object v0, p1, Lmkn;->h:Lmki;

    .line 19
    .line 20
    if-nez v0, :cond_1

    .line 21
    .line 22
    sget-object v0, Lmki;->a:Lmki;

    .line 23
    .line 24
    :cond_1
    iget-object v0, v0, Lmki;->d:Ljava/lang/String;

    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_2
    iget-object v0, p1, Lmkn;->g:Ljava/lang/String;

    .line 28
    .line 29
    :goto_0
    iget-object v1, p1, Lmkn;->h:Lmki;

    .line 30
    .line 31
    if-nez v1, :cond_3

    .line 32
    .line 33
    sget-object v2, Lmki;->a:Lmki;

    .line 34
    .line 35
    goto :goto_1

    .line 36
    :cond_3
    move-object v2, v1

    .line 37
    :goto_1
    iget v2, v2, Lmki;->b:I

    .line 38
    .line 39
    and-int/lit8 v2, v2, 0x4

    .line 40
    .line 41
    if-eqz v2, :cond_5

    .line 42
    .line 43
    if-nez v1, :cond_4

    .line 44
    .line 45
    sget-object v1, Lmki;->a:Lmki;

    .line 46
    .line 47
    :cond_4
    iget-object v1, v1, Lmki;->c:Ljava/lang/String;

    .line 48
    .line 49
    new-instance v2, Ljava/lang/StringBuilder;

    .line 50
    .line 51
    invoke-direct {v2}, Ljava/lang/StringBuilder;-><init>()V

    .line 52
    .line 53
    .line 54
    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 55
    .line 56
    .line 57
    const/16 v0, 0x3002

    .line 58
    .line 59
    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 60
    .line 61
    .line 62
    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 63
    .line 64
    .line 65
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 66
    .line 67
    .line 68
    move-result-object v0

    .line 69
    :cond_5
    iget-object p0, p0, Likm;->a:Likn;

    .line 70
    .line 71
    new-instance v1, Liks;

    .line 72
    .line 73
    invoke-direct {v1}, Ljava/lang/Object;-><init>()V

    .line 74
    .line 75
    .line 76
    sget-object v2, Lmkn;->b:Lmkn;

    .line 77
    .line 78
    invoke-virtual {v1, v2}, Liks;->a(Lmkn;)V

    .line 79
    .line 80
    .line 81
    const/4 v2, 0x0

    .line 82
    invoke-virtual {v1, v2}, Liks;->c(I)V

    .line 83
    .line 84
    .line 85
    const/4 v2, 0x0

    .line 86
    iput-object v2, v1, Liks;->c:Lmkp;

    .line 87
    .line 88
    sget-object v2, Lj$/time/Duration;->ZERO:Lj$/time/Duration;

    .line 89
    .line 90
    invoke-virtual {v1, v2}, Liks;->b(Lj$/time/Duration;)V

    .line 91
    .line 92
    .line 93
    invoke-virtual {v1, p1}, Liks;->a(Lmkn;)V

    .line 94
    .line 95
    .line 96
    sget-object v2, Likn;->a:Lozj;

    .line 97
    .line 98
    invoke-virtual {v2}, Lozj;->c()V

    .line 99
    .line 100
    .line 101
    iget-object v3, p1, Lmkn;->g:Ljava/lang/String;

    .line 102
    .line 103
    iput-object v3, v2, Lozj;->a:Ljava/lang/CharSequence;

    .line 104
    .line 105
    iput-object v0, v2, Lozj;->c:Ljava/lang/String;

    .line 106
    .line 107
    iget-boolean v0, p0, Likn;->h:Z

    .line 108
    .line 109
    if-eqz v0, :cond_6

    .line 110
    .line 111
    sget-object v0, Lozl;->c:Lozl;

    .line 112
    .line 113
    goto :goto_2

    .line 114
    :cond_6
    sget-object v0, Lozl;->a:Lozl;

    .line 115
    .line 116
    :goto_2
    iput-object v0, v2, Lozj;->e:Lozl;

    .line 117
    .line 118
    iget v0, p1, Lmkn;->c:I

    .line 119
    .line 120
    and-int/lit8 v0, v0, 0x10

    .line 121
    .line 122
    if-eqz v0, :cond_9

    .line 123
    .line 124
    iget-object v0, p1, Lmkn;->h:Lmki;

    .line 125
    .line 126
    if-nez v0, :cond_7

    .line 127
    .line 128
    sget-object v3, Lmki;->a:Lmki;

    .line 129
    .line 130
    goto :goto_3

    .line 131
    :cond_7
    move-object v3, v0

    .line 132
    :goto_3
    iget v3, v3, Lmki;->b:I

    .line 133
    .line 134
    and-int/lit8 v3, v3, 0x40

    .line 135
    .line 136
    if-eqz v3, :cond_9

    .line 137
    .line 138
    if-nez v0, :cond_8

    .line 139
    .line 140
    sget-object v0, Lmki;->a:Lmki;

    .line 141
    .line 142
    :cond_8
    iget-object v0, v0, Lmki;->e:Ljava/lang/String;

    .line 143
    .line 144
    iput-object v0, v2, Lozj;->n:Ljava/lang/Object;

    .line 145
    .line 146
    :cond_9
    iget v0, p0, Likn;->g:I

    .line 147
    .line 148
    invoke-virtual {v1, v0}, Liks;->c(I)V

    .line 149
    .line 150
    .line 151
    iget-object v0, p0, Likn;->f:Ljava/util/Map;

    .line 152
    .line 153
    iget v3, p1, Lmkn;->d:I

    .line 154
    .line 155
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 156
    .line 157
    .line 158
    move-result-object v3

    .line 159
    invoke-interface {v0, v3}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 160
    .line 161
    .line 162
    move-result-object v0

    .line 163
    check-cast v0, Lmkp;

    .line 164
    .line 165
    if-eqz v0, :cond_a

    .line 166
    .line 167
    iput-object v0, v1, Liks;->c:Lmkp;

    .line 168
    .line 169
    iget-object v0, p0, Likn;->i:Lj$/time/Duration;

    .line 170
    .line 171
    invoke-virtual {v1, v0}, Liks;->b(Lj$/time/Duration;)V

    .line 172
    .line 173
    .line 174
    :cond_a
    iget-object v0, p0, Likn;->d:Lmrd;

    .line 175
    .line 176
    invoke-interface {v0}, Lmrd;->v()Z

    .line 177
    .line 178
    .line 179
    move-result v0

    .line 180
    const/4 v3, 0x1

    .line 181
    if-nez v0, :cond_c

    .line 182
    .line 183
    new-instance v0, Laaxn;

    .line 184
    .line 185
    iget-object v4, p1, Lmkn;->i:Laaxl;

    .line 186
    .line 187
    sget-object v5, Lmkn;->a:Laaxm;

    .line 188
    .line 189
    invoke-direct {v0, v4, v5}, Laaxn;-><init>(Laaxl;Laaxm;)V

    .line 190
    .line 191
    .line 192
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 193
    .line 194
    .line 195
    move-result-object v0

    .line 196
    :goto_4
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 197
    .line 198
    .line 199
    move-result v4

    .line 200
    if-eqz v4, :cond_c

    .line 201
    .line 202
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 203
    .line 204
    .line 205
    move-result-object v4

    .line 206
    check-cast v4, Lmkj;

    .line 207
    .line 208
    sget-object v5, Lmkj;->f:Lmkj;

    .line 209
    .line 210
    if-ne v4, v5, :cond_b

    .line 211
    .line 212
    iput-boolean v3, v2, Lozj;->f:Z

    .line 213
    .line 214
    goto :goto_5

    .line 215
    :cond_b
    goto :goto_4

    .line 216
    :cond_c
    :goto_5
    iget-boolean p0, p0, Likn;->c:Z

    .line 217
    .line 218
    if-eqz p0, :cond_11

    .line 219
    .line 220
    iget p0, p1, Lmkn;->c:I

    .line 221
    .line 222
    and-int/lit8 p0, p0, 0x10

    .line 223
    .line 224
    if-eqz p0, :cond_e

    .line 225
    .line 226
    iget-object p0, p1, Lmkn;->h:Lmki;

    .line 227
    .line 228
    if-nez p0, :cond_d

    .line 229
    .line 230
    sget-object p0, Lmki;->a:Lmki;

    .line 231
    .line 232
    :cond_d
    iget-object p0, p0, Lmki;->c:Ljava/lang/String;

    .line 233
    .line 234
    goto :goto_6

    .line 235
    :cond_e
    const-string p0, ""

    .line 236
    .line 237
    :goto_6
    const/16 p1, 0xa

    .line 238
    .line 239
    invoke-static {p1}, Lwrg;->d(C)Lwrg;

    .line 240
    .line 241
    .line 242
    move-result-object p1

    .line 243
    sget-object v0, Likl;->a:Lxaf;

    .line 244
    .line 245
    invoke-virtual {p0}, Ljava/lang/String;->isEmpty()Z

    .line 246
    .line 247
    .line 248
    move-result v0

    .line 249
    if-eqz v0, :cond_f

    .line 250
    .line 251
    sget-object p0, Lxed;->a:Lwyx;

    .line 252
    .line 253
    goto :goto_7

    .line 254
    :cond_f
    sget-object v0, Likl;->e:Lwsg;

    .line 255
    .line 256
    invoke-virtual {v0, p0}, Lwsg;->j(Ljava/lang/CharSequence;)Ljava/lang/Iterable;

    .line 257
    .line 258
    .line 259
    move-result-object p0

    .line 260
    sget-object v0, Likl;->a:Lxaf;

    .line 261
    .line 262
    invoke-interface {p0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 263
    .line 264
    .line 265
    move-result-object v4

    .line 266
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 267
    .line 268
    .line 269
    move-result-object v4

    .line 270
    invoke-virtual {v0, v4}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 271
    .line 272
    .line 273
    move-result v0

    .line 274
    if-eqz v0, :cond_10

    .line 275
    .line 276
    sget-object p0, Lxed;->a:Lwyx;

    .line 277
    .line 278
    goto :goto_7

    .line 279
    :cond_10
    new-instance v0, Lgko;

    .line 280
    .line 281
    const/16 v4, 0xc

    .line 282
    .line 283
    invoke-direct {v0, v4}, Lgko;-><init>(I)V

    .line 284
    .line 285
    .line 286
    invoke-static {p0, v0}, Lwcs;->at(Ljava/lang/Iterable;Lwrm;)Ljava/lang/Iterable;

    .line 287
    .line 288
    .line 289
    move-result-object p0

    .line 290
    new-instance v0, Lhyt;

    .line 291
    .line 292
    const/16 v4, 0x13

    .line 293
    .line 294
    invoke-direct {v0, v4}, Lhyt;-><init>(I)V

    .line 295
    .line 296
    .line 297
    invoke-static {p0, v0}, Lwcs;->aw(Ljava/lang/Iterable;Lwqz;)Ljava/lang/Iterable;

    .line 298
    .line 299
    .line 300
    move-result-object p0

    .line 301
    const/4 v0, 0x2

    .line 302
    invoke-static {p0, v0}, Lwcs;->au(Ljava/lang/Iterable;I)Ljava/lang/Iterable;

    .line 303
    .line 304
    .line 305
    move-result-object p0

    .line 306
    invoke-static {p0}, Lwyx;->j(Ljava/lang/Iterable;)Lwyx;

    .line 307
    .line 308
    .line 309
    move-result-object p0

    .line 310
    :goto_7
    invoke-virtual {p1, p0}, Lwrg;->b(Ljava/lang/Iterable;)Ljava/lang/String;

    .line 311
    .line 312
    .line 313
    move-result-object p0

    .line 314
    iput-object p0, v2, Lozj;->d:Ljava/lang/CharSequence;

    .line 315
    .line 316
    :cond_11
    iget-byte p0, v1, Liks;->e:B

    .line 317
    .line 318
    if-ne p0, v3, :cond_12

    .line 319
    .line 320
    iget-object p0, v1, Liks;->a:Lmkn;

    .line 321
    .line 322
    if-eqz p0, :cond_12

    .line 323
    .line 324
    iget-object p1, v1, Liks;->d:Lj$/time/Duration;

    .line 325
    .line 326
    if-eqz p1, :cond_12

    .line 327
    .line 328
    new-instance v0, Likt;

    .line 329
    .line 330
    iget v3, v1, Liks;->b:I

    .line 331
    .line 332
    iget-object v1, v1, Liks;->c:Lmkp;

    .line 333
    .line 334
    invoke-direct {v0, p0, v3, v1, p1}, Likt;-><init>(Lmkn;ILmkp;Lj$/time/Duration;)V

    .line 335
    .line 336
    .line 337
    iput-object v0, v2, Lozj;->m:Ljava/lang/Object;

    .line 338
    .line 339
    invoke-virtual {v2}, Lozj;->a()Lozm;

    .line 340
    .line 341
    .line 342
    move-result-object p0

    .line 343
    return-object p0

    .line 344
    :cond_12
    new-instance p0, Ljava/lang/StringBuilder;

    .line 345
    .line 346
    invoke-direct {p0}, Ljava/lang/StringBuilder;-><init>()V

    .line 347
    .line 348
    .line 349
    iget-object p1, v1, Liks;->a:Lmkn;

    .line 350
    .line 351
    if-nez p1, :cond_13

    .line 352
    .line 353
    const-string p1, " candidateWord"

    .line 354
    .line 355
    invoke-virtual {p0, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 356
    .line 357
    .line 358
    :cond_13
    iget-byte p1, v1, Liks;->e:B

    .line 359
    .line 360
    if-nez p1, :cond_14

    .line 361
    .line 362
    const-string p1, " position"

    .line 363
    .line 364
    invoke-virtual {p0, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 365
    .line 366
    .line 367
    :cond_14
    iget-object p1, v1, Liks;->d:Lj$/time/Duration;

    .line 368
    .line 369
    if-nez p1, :cond_15

    .line 370
    .line 371
    const-string p1, " floatingUsageDictionaryWindowDelay"

    .line 372
    .line 373
    invoke-virtual {p0, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 374
    .line 375
    .line 376
    :cond_15
    new-instance p1, Ljava/lang/IllegalStateException;

    .line 377
    .line 378
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 379
    .line 380
    .line 381
    move-result-object p0

    .line 382
    const-string v0, "Missing required properties:"

    .line 383
    .line 384
    invoke-virtual {v0, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 385
    .line 386
    .line 387
    move-result-object p0

    .line 388
    invoke-direct {p1, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 389
    .line 390
    .line 391
    throw p1
.end method

.method public final synthetic compose(Ljava/util/function/Function;)Ljava/util/function/Function;
    .locals 0

    .line 1
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$compose(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method
