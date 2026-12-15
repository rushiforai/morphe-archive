.class public final synthetic Ljam;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/function/Function;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p3, p0, Ljam;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Ljam;->a:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Ljam;->b:Ljava/lang/Object;

    .line 9
    .line 10
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V
    .locals 0

    .line 11
    iput p3, p0, Ljam;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Ljam;->b:Ljava/lang/Object;

    iput-object p2, p0, Ljam;->a:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final synthetic andThen(Ljava/util/function/Function;)Ljava/util/function/Function;
    .locals 1

    .line 1
    iget v0, p0, Ljam;->$cid:I

    .line 2
    .line 3
    packed-switch v0, :pswitch_data_0

    .line 4
    .line 5
    .line 6
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$andThen(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    goto :goto_0

    .line 11
    :pswitch_0
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$andThen(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    goto :goto_0

    .line 16
    :pswitch_1
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$andThen(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    goto :goto_0

    .line 21
    :pswitch_2
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$andThen(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    goto :goto_0

    .line 26
    :pswitch_3
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$andThen(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    goto :goto_0

    .line 31
    :pswitch_4
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$andThen(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    goto :goto_0

    .line 36
    :pswitch_5
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$andThen(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    goto :goto_0

    .line 41
    :pswitch_6
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$andThen(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 42
    .line 43
    .line 44
    move-result-object p0

    .line 45
    goto :goto_0

    .line 46
    :pswitch_7
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$andThen(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 47
    .line 48
    .line 49
    move-result-object p0

    .line 50
    :goto_0
    return-object p0

    .line 51
    :pswitch_data_0
    .packed-switch 0x0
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

.method public final apply(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 9

    .line 1
    iget v0, p0, Ljam;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/4 v2, 0x1

    .line 5
    packed-switch v0, :pswitch_data_0

    .line 6
    .line 7
    .line 8
    check-cast p1, Ljava/lang/String;

    .line 9
    .line 10
    iget-object p1, p0, Ljam;->b:Ljava/lang/Object;

    .line 11
    .line 12
    new-instance v0, Lkfv;

    .line 13
    .line 14
    iget-object p0, p0, Ljam;->a:Ljava/lang/Object;

    .line 15
    .line 16
    const/16 v2, 0x12

    .line 17
    .line 18
    invoke-direct {v0, p0, p1, v2, v1}, Lkfv;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 19
    .line 20
    .line 21
    check-cast p0, Ltfz;

    .line 22
    .line 23
    iget-object p0, p0, Ltfz;->i:Lycf;

    .line 24
    .line 25
    invoke-interface {p0, v0}, Lycf;->hW(Ljava/util/concurrent/Callable;)Lycb;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    return-object p0

    .line 30
    :pswitch_0
    check-cast p1, Ljava/lang/String;

    .line 31
    .line 32
    sget-object v0, Lkzg;->a:Lkzg;

    .line 33
    .line 34
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 35
    .line 36
    .line 37
    move-result-object v0

    .line 38
    invoke-virtual {v0}, Laawz;->O()V

    .line 39
    .line 40
    .line 41
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 42
    .line 43
    check-cast v1, Lkzg;

    .line 44
    .line 45
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 46
    .line 47
    .line 48
    iput-object p1, v1, Lkzg;->c:Ljava/lang/String;

    .line 49
    .line 50
    sget-object p1, Lkzf;->a:Lkzf;

    .line 51
    .line 52
    invoke-virtual {p1}, Laaxe;->n()Laawz;

    .line 53
    .line 54
    .line 55
    move-result-object p1

    .line 56
    invoke-virtual {p1}, Laawz;->O()V

    .line 57
    .line 58
    .line 59
    iget-object v1, p1, Laawz;->b:Laaxe;

    .line 60
    .line 61
    check-cast v1, Lkzf;

    .line 62
    .line 63
    iget-object v3, p0, Ljam;->a:Ljava/lang/Object;

    .line 64
    .line 65
    check-cast v3, Ltar;

    .line 66
    .line 67
    iget-object v3, v3, Ltar;->b:Ljava/lang/String;

    .line 68
    .line 69
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 70
    .line 71
    .line 72
    iput-object v3, v1, Lkzf;->b:Ljava/lang/String;

    .line 73
    .line 74
    invoke-virtual {v0}, Laawz;->O()V

    .line 75
    .line 76
    .line 77
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 78
    .line 79
    check-cast v1, Lkzg;

    .line 80
    .line 81
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 82
    .line 83
    .line 84
    move-result-object p1

    .line 85
    check-cast p1, Lkzf;

    .line 86
    .line 87
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 88
    .line 89
    .line 90
    iput-object p1, v1, Lkzg;->f:Lkzf;

    .line 91
    .line 92
    iget p1, v1, Lkzg;->b:I

    .line 93
    .line 94
    or-int/2addr p1, v2

    .line 95
    iput p1, v1, Lkzg;->b:I

    .line 96
    .line 97
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 98
    .line 99
    .line 100
    move-result-object p1

    .line 101
    check-cast p1, Lkzg;

    .line 102
    .line 103
    iget-object p0, p0, Ljam;->b:Ljava/lang/Object;

    .line 104
    .line 105
    check-cast p0, Laalr;

    .line 106
    .line 107
    iget-object p0, p0, Laalr;->d:Ljava/lang/Object;

    .line 108
    .line 109
    check-cast p0, Limy;

    .line 110
    .line 111
    invoke-virtual {p0, p1}, Limy;->n(Lkzg;)Ltbu;

    .line 112
    .line 113
    .line 114
    move-result-object p0

    .line 115
    return-object p0

    .line 116
    :pswitch_1
    check-cast p1, Ljava/lang/String;

    .line 117
    .line 118
    sget v0, Lsoi;->a:I

    .line 119
    .line 120
    iget-object v0, p0, Ljam;->b:Ljava/lang/Object;

    .line 121
    .line 122
    check-cast v0, Lwze;

    .line 123
    .line 124
    invoke-virtual {v0, p1}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 125
    .line 126
    .line 127
    move-result-object v0

    .line 128
    check-cast v0, Labnc;

    .line 129
    .line 130
    invoke-static {v0}, Lj$/util/Optional;->ofNullable(Ljava/lang/Object;)Lj$/util/Optional;

    .line 131
    .line 132
    .line 133
    move-result-object v0

    .line 134
    iget-object p0, p0, Ljam;->a:Ljava/lang/Object;

    .line 135
    .line 136
    new-instance v1, Ltdv;

    .line 137
    .line 138
    check-cast p0, Ltdw;

    .line 139
    .line 140
    invoke-direct {v1, p0, p1, v0}, Ltdv;-><init>(Ltdw;Ljava/lang/String;Lj$/util/Optional;)V

    .line 141
    .line 142
    .line 143
    move-object p0, v1

    .line 144
    return-object p0

    .line 145
    :pswitch_2
    check-cast p1, Ljava/lang/String;

    .line 146
    .line 147
    iget-object v0, p0, Ljam;->a:Ljava/lang/Object;

    .line 148
    .line 149
    sget-object v1, Losz;->a:Lxhg;

    .line 150
    .line 151
    invoke-static {}, Lovv;->a()Lovt;

    .line 152
    .line 153
    .line 154
    move-result-object v1

    .line 155
    invoke-virtual {v1, p1}, Lovt;->i(Ljava/lang/String;)V

    .line 156
    .line 157
    .line 158
    invoke-static {v0}, Lj$/util/Optional;->of(Ljava/lang/Object;)Lj$/util/Optional;

    .line 159
    .line 160
    .line 161
    move-result-object p1

    .line 162
    invoke-virtual {v1, p1}, Lovt;->k(Lj$/util/Optional;)V

    .line 163
    .line 164
    .line 165
    iget-object p0, p0, Ljam;->b:Ljava/lang/Object;

    .line 166
    .line 167
    check-cast p0, Ljava/util/concurrent/atomic/AtomicInteger;

    .line 168
    .line 169
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicInteger;->getAndIncrement()I

    .line 170
    .line 171
    .line 172
    move-result p0

    .line 173
    invoke-virtual {v1, p0}, Lovt;->d(I)V

    .line 174
    .line 175
    .line 176
    const-wide/16 p0, 0x0

    .line 177
    .line 178
    invoke-virtual {v1, p0, p1}, Lovt;->g(D)V

    .line 179
    .line 180
    .line 181
    const-string p0, "unknown"

    .line 182
    .line 183
    invoke-virtual {v1, p0}, Lovt;->h(Ljava/lang/String;)V

    .line 184
    .line 185
    .line 186
    sget-object p0, Lovr;->d:Lovr;

    .line 187
    .line 188
    invoke-virtual {v1, p0}, Lovt;->b(Lovr;)V

    .line 189
    .line 190
    .line 191
    invoke-virtual {v1}, Lovt;->a()Lovv;

    .line 192
    .line 193
    .line 194
    move-result-object p0

    .line 195
    return-object p0

    .line 196
    :pswitch_3
    check-cast p1, Ljava/lang/String;

    .line 197
    .line 198
    iget-object v0, p0, Ljam;->a:Ljava/lang/Object;

    .line 199
    .line 200
    iget-object p0, p0, Ljam;->b:Ljava/lang/Object;

    .line 201
    .line 202
    check-cast p0, Lcdy;

    .line 203
    .line 204
    check-cast v0, Landroid/net/Uri;

    .line 205
    .line 206
    invoke-virtual {p0, v0, v1, p1}, Lcdy;->N(Landroid/net/Uri;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 207
    .line 208
    .line 209
    move-result-object p0

    .line 210
    return-object p0

    .line 211
    :pswitch_4
    check-cast p1, Lozf;

    .line 212
    .line 213
    invoke-static {}, Lnst;->A()Lymc;

    .line 214
    .line 215
    .line 216
    move-result-object v0

    .line 217
    invoke-virtual {v0, p1}, Lymc;->n(Lozf;)V

    .line 218
    .line 219
    .line 220
    sget-object v1, Lnss;->b:Lnss;

    .line 221
    .line 222
    iput-object v1, v0, Lymc;->b:Ljava/lang/Object;

    .line 223
    .line 224
    sget-object v1, Lntn;->a:Lntn;

    .line 225
    .line 226
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 227
    .line 228
    .line 229
    move-result-object v1

    .line 230
    iget-object v2, p0, Ljam;->b:Ljava/lang/Object;

    .line 231
    .line 232
    invoke-static {v2}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 233
    .line 234
    .line 235
    move-result v3

    .line 236
    if-eqz v3, :cond_0

    .line 237
    .line 238
    iget-object v2, p1, Lozf;->h:Ljava/lang/String;

    .line 239
    .line 240
    :cond_0
    iget-object p0, p0, Ljam;->a:Ljava/lang/Object;

    .line 241
    .line 242
    invoke-virtual {v1}, Laawz;->O()V

    .line 243
    .line 244
    .line 245
    iget-object p1, v1, Laawz;->b:Laaxe;

    .line 246
    .line 247
    check-cast p1, Lntn;

    .line 248
    .line 249
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 250
    .line 251
    .line 252
    check-cast v2, Ljava/lang/String;

    .line 253
    .line 254
    iput-object v2, p1, Lntn;->b:Ljava/lang/String;

    .line 255
    .line 256
    sget-object p1, Lntm;->e:Lntm;

    .line 257
    .line 258
    invoke-virtual {v1}, Laawz;->O()V

    .line 259
    .line 260
    .line 261
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 262
    .line 263
    check-cast v2, Lntn;

    .line 264
    .line 265
    invoke-virtual {p1}, Lntm;->a()I

    .line 266
    .line 267
    .line 268
    move-result p1

    .line 269
    iput p1, v2, Lntn;->c:I

    .line 270
    .line 271
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 272
    .line 273
    .line 274
    move-result-object p1

    .line 275
    check-cast p1, Lntn;

    .line 276
    .line 277
    invoke-static {p1}, Lwrk;->i(Ljava/lang/Object;)Lwrk;

    .line 278
    .line 279
    .line 280
    move-result-object p1

    .line 281
    iput-object p1, v0, Lymc;->a:Ljava/lang/Object;

    .line 282
    .line 283
    check-cast p0, Lnsh;

    .line 284
    .line 285
    iget-boolean p0, p0, Lnsh;->c:Z

    .line 286
    .line 287
    if-eqz p0, :cond_1

    .line 288
    .line 289
    sget-object p0, Lnsr;->b:Lnsr;

    .line 290
    .line 291
    goto :goto_0

    .line 292
    :cond_1
    sget-object p0, Lnsr;->a:Lnsr;

    .line 293
    .line 294
    :goto_0
    iput-object p0, v0, Lymc;->c:Ljava/lang/Object;

    .line 295
    .line 296
    invoke-virtual {v0}, Lymc;->m()Lnst;

    .line 297
    .line 298
    .line 299
    move-result-object p0

    .line 300
    return-object p0

    .line 301
    :pswitch_5
    check-cast p1, Ljava/lang/Integer;

    .line 302
    .line 303
    sget-object v0, Ljhl;->a:Lxhg;

    .line 304
    .line 305
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 306
    .line 307
    .line 308
    move-result p1

    .line 309
    iget-object v0, p0, Ljam;->a:Ljava/lang/Object;

    .line 310
    .line 311
    check-cast v0, Lwyx;

    .line 312
    .line 313
    invoke-virtual {v0, p1}, Lwyx;->get(I)Ljava/lang/Object;

    .line 314
    .line 315
    .line 316
    move-result-object p1

    .line 317
    check-cast p1, Ljava/lang/String;

    .line 318
    .line 319
    new-instance v0, Ljava/lang/StringBuilder;

    .line 320
    .line 321
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 322
    .line 323
    .line 324
    iget-object p0, p0, Ljam;->b:Ljava/lang/Object;

    .line 325
    .line 326
    check-cast p0, Ljava/lang/String;

    .line 327
    .line 328
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 329
    .line 330
    .line 331
    const/16 p0, 0x5f

    .line 332
    .line 333
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 334
    .line 335
    .line 336
    invoke-virtual {v0, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 337
    .line 338
    .line 339
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 340
    .line 341
    .line 342
    move-result-object p0

    .line 343
    return-object p0

    .line 344
    :pswitch_6
    check-cast p1, Lozf;

    .line 345
    .line 346
    iget-object v0, p1, Lozf;->j:Landroid/net/Uri;

    .line 347
    .line 348
    sget v1, Lizp;->b:I

    .line 349
    .line 350
    invoke-static {v0}, Lnsx;->g(Landroid/net/Uri;)Lwyx;

    .line 351
    .line 352
    .line 353
    move-result-object v0

    .line 354
    new-instance v1, Lwys;

    .line 355
    .line 356
    const/4 v3, 0x4

    .line 357
    invoke-direct {v1, v3}, Lwym;-><init>(I)V

    .line 358
    .line 359
    .line 360
    iget-object v3, p0, Ljam;->a:Ljava/lang/Object;

    .line 361
    .line 362
    invoke-virtual {v1, v3}, Lwys;->h(Ljava/lang/Object;)V

    .line 363
    .line 364
    .line 365
    move-object v4, v0

    .line 366
    check-cast v4, Lxed;

    .line 367
    .line 368
    iget v4, v4, Lxed;->d:I

    .line 369
    .line 370
    const/4 v5, 0x0

    .line 371
    move v6, v5

    .line 372
    :goto_1
    if-ge v6, v4, :cond_4

    .line 373
    .line 374
    iget-object v7, p0, Ljam;->b:Ljava/lang/Object;

    .line 375
    .line 376
    invoke-interface {v0, v6}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 377
    .line 378
    .line 379
    move-result-object v8

    .line 380
    check-cast v8, Ljava/lang/String;

    .line 381
    .line 382
    invoke-virtual {v8, v7}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 383
    .line 384
    .line 385
    move-result v7

    .line 386
    if-nez v7, :cond_2

    .line 387
    .line 388
    invoke-virtual {v1, v8}, Lwys;->h(Ljava/lang/Object;)V

    .line 389
    .line 390
    .line 391
    goto :goto_2

    .line 392
    :cond_2
    if-nez v2, :cond_3

    .line 393
    .line 394
    invoke-virtual {v1, v3}, Lwys;->h(Ljava/lang/Object;)V

    .line 395
    .line 396
    .line 397
    :cond_3
    move v2, v5

    .line 398
    :goto_2
    add-int/lit8 v6, v6, 0x1

    .line 399
    .line 400
    goto :goto_1

    .line 401
    :cond_4
    new-instance p0, Loze;

    .line 402
    .line 403
    invoke-direct {p0, p1}, Loze;-><init>(Lozf;)V

    .line 404
    .line 405
    .line 406
    invoke-virtual {v1}, Lwys;->g()Lwyx;

    .line 407
    .line 408
    .line 409
    move-result-object p1

    .line 410
    invoke-virtual {p0, p1}, Loze;->t(Lwyx;)V

    .line 411
    .line 412
    .line 413
    invoke-virtual {p0}, Loze;->a()Lozf;

    .line 414
    .line 415
    .line 416
    move-result-object p0

    .line 417
    goto :goto_3

    .line 418
    :pswitch_7
    check-cast p1, Lgnc;

    .line 419
    .line 420
    sget-object v0, Lgnc;->a:Lgnc;

    .line 421
    .line 422
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 423
    .line 424
    .line 425
    move-result-object v0

    .line 426
    iget v1, p1, Lgnc;->c:I

    .line 427
    .line 428
    invoke-virtual {v0}, Laawz;->O()V

    .line 429
    .line 430
    .line 431
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 432
    .line 433
    check-cast v2, Lgnc;

    .line 434
    .line 435
    iput v1, v2, Lgnc;->c:I

    .line 436
    .line 437
    iget-object p1, p1, Lgnc;->b:Laaxu;

    .line 438
    .line 439
    invoke-static {p1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 440
    .line 441
    .line 442
    move-result-object p1

    .line 443
    iget-object v1, p0, Ljam;->a:Ljava/lang/Object;

    .line 444
    .line 445
    check-cast v1, Ljao;

    .line 446
    .line 447
    iget-object v1, v1, Ljao;->b:Loee;

    .line 448
    .line 449
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 450
    .line 451
    .line 452
    new-instance v2, Livj;

    .line 453
    .line 454
    const/4 v3, 0x7

    .line 455
    invoke-direct {v2, v1, v3}, Livj;-><init>(Ljava/lang/Object;I)V

    .line 456
    .line 457
    .line 458
    invoke-interface {p1, v2}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 459
    .line 460
    .line 461
    move-result-object p1

    .line 462
    iget-object p0, p0, Ljam;->b:Ljava/lang/Object;

    .line 463
    .line 464
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 465
    .line 466
    .line 467
    new-instance v1, Lima;

    .line 468
    .line 469
    const/16 v2, 0xb

    .line 470
    .line 471
    invoke-direct {v1, p0, v2}, Lima;-><init>(Ljava/lang/Object;I)V

    .line 472
    .line 473
    .line 474
    invoke-interface {p1, v1}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 475
    .line 476
    .line 477
    move-result-object p0

    .line 478
    invoke-interface {p0}, Lj$/util/stream/Stream;->distinct()Lj$/util/stream/Stream;

    .line 479
    .line 480
    .line 481
    move-result-object p0

    .line 482
    sget-object p1, Lwwd;->a:Lj$/util/stream/Collector;

    .line 483
    .line 484
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 485
    .line 486
    .line 487
    move-result-object p0

    .line 488
    check-cast p0, Ljava/lang/Iterable;

    .line 489
    .line 490
    invoke-virtual {v0, p0}, Laawz;->W(Ljava/lang/Iterable;)V

    .line 491
    .line 492
    .line 493
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 494
    .line 495
    .line 496
    move-result-object p0

    .line 497
    check-cast p0, Lgnc;

    .line 498
    .line 499
    :goto_3
    return-object p0

    .line 500
    nop

    .line 501
    :pswitch_data_0
    .packed-switch 0x0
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

.method public final synthetic compose(Ljava/util/function/Function;)Ljava/util/function/Function;
    .locals 1

    .line 1
    iget v0, p0, Ljam;->$cid:I

    .line 2
    .line 3
    packed-switch v0, :pswitch_data_0

    .line 4
    .line 5
    .line 6
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$compose(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    goto :goto_0

    .line 11
    :pswitch_0
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$compose(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    goto :goto_0

    .line 16
    :pswitch_1
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$compose(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    goto :goto_0

    .line 21
    :pswitch_2
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$compose(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    goto :goto_0

    .line 26
    :pswitch_3
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$compose(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    goto :goto_0

    .line 31
    :pswitch_4
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$compose(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    goto :goto_0

    .line 36
    :pswitch_5
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$compose(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    goto :goto_0

    .line 41
    :pswitch_6
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$compose(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 42
    .line 43
    .line 44
    move-result-object p0

    .line 45
    goto :goto_0

    .line 46
    :pswitch_7
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$compose(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 47
    .line 48
    .line 49
    move-result-object p0

    .line 50
    :goto_0
    return-object p0

    .line 51
    :pswitch_data_0
    .packed-switch 0x0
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
