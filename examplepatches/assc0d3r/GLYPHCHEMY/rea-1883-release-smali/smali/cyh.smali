.class public final synthetic Lcyh;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lacxh;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;

.field public final synthetic c:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p4, p0, Lcyh;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lcyh;->a:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Lcyh;->b:Ljava/lang/Object;

    .line 9
    .line 10
    iput-object p3, p0, Lcyh;->c:Ljava/lang/Object;

    .line 11
    .line 12
    return-void
.end method

.method public synthetic constructor <init>(Lluk;Lcyd;Ljava/lang/String;I)V
    .locals 0

    .line 13
    iput p4, p0, Lcyh;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lcyh;->c:Ljava/lang/Object;

    iput-object p2, p0, Lcyh;->a:Ljava/lang/Object;

    iput-object p3, p0, Lcyh;->b:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final a()Ljava/lang/Object;
    .locals 20

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget v1, v0, Lcyh;->$cid:I

    .line 4
    .line 5
    const/4 v2, 0x1

    .line 6
    if-eqz v1, :cond_1

    .line 7
    .line 8
    if-eq v1, v2, :cond_0

    .line 9
    .line 10
    iget-object v1, v0, Lcyh;->a:Ljava/lang/Object;

    .line 11
    .line 12
    check-cast v1, Ladsc;

    .line 13
    .line 14
    iget-object v1, v1, Ladsc;->b:Ladyj;

    .line 15
    .line 16
    invoke-static {v1}, Lacyo;->c(Ljava/lang/Object;)V

    .line 17
    .line 18
    .line 19
    iget-object v2, v0, Lcyh;->c:Ljava/lang/Object;

    .line 20
    .line 21
    check-cast v2, Ladrp;

    .line 22
    .line 23
    iget-object v2, v2, Ladrp;->i:Ladss;

    .line 24
    .line 25
    iget-object v0, v0, Lcyh;->b:Ljava/lang/Object;

    .line 26
    .line 27
    check-cast v0, Ladsp;

    .line 28
    .line 29
    invoke-virtual {v0}, Ladsp;->a()Ljava/util/List;

    .line 30
    .line 31
    .line 32
    move-result-object v0

    .line 33
    iget-object v2, v2, Ladss;->b:Ljava/lang/String;

    .line 34
    .line 35
    invoke-virtual {v1, v0, v2}, Ladyj;->a(Ljava/util/List;Ljava/lang/String;)Ljava/util/List;

    .line 36
    .line 37
    .line 38
    move-result-object v0

    .line 39
    return-object v0

    .line 40
    :cond_0
    iget-object v1, v0, Lcyh;->c:Ljava/lang/Object;

    .line 41
    .line 42
    invoke-static {v1}, Ljava/util/Collections;->singletonList(Ljava/lang/Object;)Ljava/util/List;

    .line 43
    .line 44
    .line 45
    move-result-object v1

    .line 46
    const-string v2, "singletonList(...)"

    .line 47
    .line 48
    invoke-static {v1, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 49
    .line 50
    .line 51
    iget-object v2, v0, Lcyh;->b:Ljava/lang/Object;

    .line 52
    .line 53
    iget-object v0, v0, Lcyh;->a:Ljava/lang/Object;

    .line 54
    .line 55
    new-instance v3, Lcxo;

    .line 56
    .line 57
    check-cast v0, Lcyd;

    .line 58
    .line 59
    check-cast v2, Ljava/lang/String;

    .line 60
    .line 61
    const/4 v4, 0x2

    .line 62
    invoke-direct {v3, v0, v2, v4, v1}, Lcxo;-><init>(Lcyd;Ljava/lang/String;ILjava/util/List;)V

    .line 63
    .line 64
    .line 65
    invoke-static {v3}, Ldby;->a(Lcxo;)V

    .line 66
    .line 67
    .line 68
    sget-object v0, Lactx;->a:Lactx;

    .line 69
    .line 70
    return-object v0

    .line 71
    :cond_1
    iget-object v1, v0, Lcyh;->a:Ljava/lang/Object;

    .line 72
    .line 73
    iget-object v3, v0, Lcyh;->b:Ljava/lang/Object;

    .line 74
    .line 75
    iget-object v0, v0, Lcyh;->c:Ljava/lang/Object;

    .line 76
    .line 77
    new-instance v4, Lcyh;

    .line 78
    .line 79
    check-cast v0, Lluk;

    .line 80
    .line 81
    check-cast v3, Ljava/lang/String;

    .line 82
    .line 83
    check-cast v1, Lcyd;

    .line 84
    .line 85
    invoke-direct {v4, v0, v1, v3, v2}, Lcyh;-><init>(Lluk;Lcyd;Ljava/lang/String;I)V

    .line 86
    .line 87
    .line 88
    iget-object v5, v1, Lcyd;->d:Landroidx/work/impl/WorkDatabase;

    .line 89
    .line 90
    invoke-virtual {v5}, Landroidx/work/impl/WorkDatabase;->E()Ldbh;

    .line 91
    .line 92
    .line 93
    move-result-object v5

    .line 94
    invoke-interface {v5, v3}, Ldbh;->j(Ljava/lang/String;)Ljava/util/List;

    .line 95
    .line 96
    .line 97
    move-result-object v6

    .line 98
    invoke-interface {v6}, Ljava/util/List;->size()I

    .line 99
    .line 100
    .line 101
    move-result v7

    .line 102
    if-gt v7, v2, :cond_a

    .line 103
    .line 104
    invoke-static {v6}, Lzws;->aO(Ljava/util/List;)Ljava/lang/Object;

    .line 105
    .line 106
    .line 107
    move-result-object v2

    .line 108
    check-cast v2, Ldbf;

    .line 109
    .line 110
    if-nez v2, :cond_2

    .line 111
    .line 112
    invoke-interface {v4}, Lacxh;->a()Ljava/lang/Object;

    .line 113
    .line 114
    .line 115
    sget-object v0, Lactx;->a:Lactx;

    .line 116
    .line 117
    return-object v0

    .line 118
    :cond_2
    iget-object v7, v2, Ldbf;->a:Ljava/lang/String;

    .line 119
    .line 120
    invoke-interface {v5, v7}, Ldbh;->c(Ljava/lang/String;)Ldbg;

    .line 121
    .line 122
    .line 123
    move-result-object v6

    .line 124
    if-eqz v6, :cond_9

    .line 125
    .line 126
    invoke-virtual {v6}, Ldbg;->e()Z

    .line 127
    .line 128
    .line 129
    move-result v3

    .line 130
    if-eqz v3, :cond_8

    .line 131
    .line 132
    iget-object v2, v2, Ldbf;->b:Lcwi;

    .line 133
    .line 134
    sget-object v3, Lcwi;->f:Lcwi;

    .line 135
    .line 136
    if-ne v2, v3, :cond_3

    .line 137
    .line 138
    invoke-interface {v5, v7}, Ldbh;->l(Ljava/lang/String;)V

    .line 139
    .line 140
    .line 141
    invoke-interface {v4}, Lacxh;->a()Ljava/lang/Object;

    .line 142
    .line 143
    .line 144
    sget-object v0, Lactx;->a:Lactx;

    .line 145
    .line 146
    return-object v0

    .line 147
    :cond_3
    iget-object v2, v0, Lluk;->a:Ljava/lang/Object;

    .line 148
    .line 149
    move-object v6, v2

    .line 150
    check-cast v6, Ldbg;

    .line 151
    .line 152
    const/16 v18, 0x0

    .line 153
    .line 154
    const v19, 0x1fffffe

    .line 155
    .line 156
    .line 157
    const/4 v8, 0x0

    .line 158
    const/4 v9, 0x0

    .line 159
    const/4 v10, 0x0

    .line 160
    const/4 v11, 0x0

    .line 161
    const-wide/16 v12, 0x0

    .line 162
    .line 163
    const/4 v14, 0x0

    .line 164
    const/4 v15, 0x0

    .line 165
    const-wide/16 v16, 0x0

    .line 166
    .line 167
    invoke-static/range {v6 .. v19}, Ldbg;->f(Ldbg;Ljava/lang/String;Lcwi;Ljava/lang/String;Lcvl;IJIIJII)Ldbg;

    .line 168
    .line 169
    .line 170
    move-result-object v6

    .line 171
    iget-object v2, v1, Lcyd;->f:Lcxc;

    .line 172
    .line 173
    const-string v3, "getProcessor(...)"

    .line 174
    .line 175
    invoke-static {v2, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 176
    .line 177
    .line 178
    iget-object v3, v1, Lcyd;->d:Landroidx/work/impl/WorkDatabase;

    .line 179
    .line 180
    const-string v4, "getWorkDatabase(...)"

    .line 181
    .line 182
    invoke-static {v3, v4}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 183
    .line 184
    .line 185
    iget-object v10, v1, Lcyd;->c:Lcvf;

    .line 186
    .line 187
    const-string v4, "<get-configuration>(...)"

    .line 188
    .line 189
    invoke-static {v10, v4}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 190
    .line 191
    .line 192
    iget-object v7, v1, Lcyd;->e:Ljava/util/List;

    .line 193
    .line 194
    const-string v1, "getSchedulers(...)"

    .line 195
    .line 196
    invoke-static {v7, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 197
    .line 198
    .line 199
    iget-object v8, v0, Lluk;->c:Ljava/lang/Object;

    .line 200
    .line 201
    iget-object v4, v6, Ldbg;->b:Ljava/lang/String;

    .line 202
    .line 203
    invoke-virtual {v3}, Landroidx/work/impl/WorkDatabase;->E()Ldbh;

    .line 204
    .line 205
    .line 206
    move-result-object v0

    .line 207
    invoke-interface {v0, v4}, Ldbh;->c(Ljava/lang/String;)Ldbg;

    .line 208
    .line 209
    .line 210
    move-result-object v5

    .line 211
    if-eqz v5, :cond_7

    .line 212
    .line 213
    iget-object v0, v5, Ldbg;->c:Lcwi;

    .line 214
    .line 215
    invoke-virtual {v0}, Lcwi;->a()Z

    .line 216
    .line 217
    .line 218
    move-result v0

    .line 219
    if-nez v0, :cond_5

    .line 220
    .line 221
    invoke-virtual {v5}, Ldbg;->e()Z

    .line 222
    .line 223
    .line 224
    move-result v0

    .line 225
    invoke-virtual {v6}, Ldbg;->e()Z

    .line 226
    .line 227
    .line 228
    move-result v1

    .line 229
    xor-int/2addr v0, v1

    .line 230
    if-nez v0, :cond_6

    .line 231
    .line 232
    invoke-virtual {v2, v4}, Lcxc;->e(Ljava/lang/String;)Z

    .line 233
    .line 234
    .line 235
    move-result v9

    .line 236
    if-nez v9, :cond_4

    .line 237
    .line 238
    move-object v0, v7

    .line 239
    check-cast v0, Lacvd;

    .line 240
    .line 241
    const/4 v1, 0x0

    .line 242
    invoke-virtual {v0, v1}, Lacvd;->listIterator(I)Ljava/util/ListIterator;

    .line 243
    .line 244
    .line 245
    move-result-object v0

    .line 246
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 247
    .line 248
    .line 249
    move-result v1

    .line 250
    if-eqz v1, :cond_4

    .line 251
    .line 252
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 253
    .line 254
    .line 255
    move-result-object v1

    .line 256
    check-cast v1, Lcxe;

    .line 257
    .line 258
    invoke-interface {v1, v4}, Lcxe;->b(Ljava/lang/String;)V

    .line 259
    .line 260
    .line 261
    goto :goto_0

    .line 262
    :cond_4
    iget-object v0, v10, Lcvf;->n:Lcwh;

    .line 263
    .line 264
    new-instance v2, Lcyg;

    .line 265
    .line 266
    invoke-direct/range {v2 .. v9}, Lcyg;-><init>(Landroidx/work/impl/WorkDatabase;Ljava/lang/String;Ldbg;Ldbg;Ljava/util/List;Ljava/util/Set;Z)V

    .line 267
    .line 268
    .line 269
    invoke-virtual {v3, v2}, Lcig;->r(Ljava/lang/Runnable;)V

    .line 270
    .line 271
    .line 272
    if-nez v9, :cond_5

    .line 273
    .line 274
    invoke-static {v10, v3, v7}, Lcxh;->a(Lcvf;Landroidx/work/impl/WorkDatabase;Ljava/util/List;)V

    .line 275
    .line 276
    .line 277
    :cond_5
    sget-object v0, Lactx;->a:Lactx;

    .line 278
    .line 279
    return-object v0

    .line 280
    :cond_6
    new-instance v0, Lcsk;

    .line 281
    .line 282
    const/4 v1, 0x7

    .line 283
    invoke-direct {v0, v1}, Lcsk;-><init>(I)V

    .line 284
    .line 285
    .line 286
    new-instance v1, Ljava/lang/UnsupportedOperationException;

    .line 287
    .line 288
    invoke-interface {v0, v5}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 289
    .line 290
    .line 291
    move-result-object v2

    .line 292
    invoke-interface {v0, v6}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 293
    .line 294
    .line 295
    move-result-object v0

    .line 296
    new-instance v3, Ljava/lang/StringBuilder;

    .line 297
    .line 298
    const-string v4, "Can\'t update "

    .line 299
    .line 300
    invoke-direct {v3, v4}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 301
    .line 302
    .line 303
    invoke-virtual {v3, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 304
    .line 305
    .line 306
    const-string v2, " Worker to "

    .line 307
    .line 308
    invoke-virtual {v3, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 309
    .line 310
    .line 311
    invoke-virtual {v3, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 312
    .line 313
    .line 314
    const-string v0, " Worker. Update operation must preserve worker\'s type."

    .line 315
    .line 316
    invoke-virtual {v3, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 317
    .line 318
    .line 319
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 320
    .line 321
    .line 322
    move-result-object v0

    .line 323
    invoke-direct {v1, v0}, Ljava/lang/UnsupportedOperationException;-><init>(Ljava/lang/String;)V

    .line 324
    .line 325
    .line 326
    throw v1

    .line 327
    :cond_7
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 328
    .line 329
    const-string v1, "Worker with "

    .line 330
    .line 331
    const-string v2, " doesn\'t exist"

    .line 332
    .line 333
    invoke-static {v4, v1, v2}, La;->cf(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 334
    .line 335
    .line 336
    move-result-object v1

    .line 337
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 338
    .line 339
    .line 340
    throw v0

    .line 341
    :cond_8
    new-instance v0, Ljava/lang/UnsupportedOperationException;

    .line 342
    .line 343
    const-string v1, "Can\'t update OneTimeWorker to Periodic Worker. Update operation must preserve worker\'s type."

    .line 344
    .line 345
    invoke-direct {v0, v1}, Ljava/lang/UnsupportedOperationException;-><init>(Ljava/lang/String;)V

    .line 346
    .line 347
    .line 348
    throw v0

    .line 349
    :cond_9
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 350
    .line 351
    new-instance v1, Ljava/lang/StringBuilder;

    .line 352
    .line 353
    const-string v2, "WorkSpec with "

    .line 354
    .line 355
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 356
    .line 357
    .line 358
    invoke-virtual {v1, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 359
    .line 360
    .line 361
    const-string v2, ", that matches a name \""

    .line 362
    .line 363
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 364
    .line 365
    .line 366
    invoke-virtual {v1, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 367
    .line 368
    .line 369
    const-string v2, "\", wasn\'t found"

    .line 370
    .line 371
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 372
    .line 373
    .line 374
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 375
    .line 376
    .line 377
    move-result-object v1

    .line 378
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 379
    .line 380
    .line 381
    throw v0

    .line 382
    :cond_a
    new-instance v0, Ljava/lang/UnsupportedOperationException;

    .line 383
    .line 384
    const-string v1, "Can\'t apply UPDATE policy to the chains of work."

    .line 385
    .line 386
    invoke-direct {v0, v1}, Ljava/lang/UnsupportedOperationException;-><init>(Ljava/lang/String;)V

    .line 387
    .line 388
    .line 389
    throw v0
.end method
