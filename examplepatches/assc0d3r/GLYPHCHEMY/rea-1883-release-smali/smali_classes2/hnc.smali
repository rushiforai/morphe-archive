.class public final synthetic Lhnc;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyah;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Z

.field public final synthetic b:Ljava/lang/Object;

.field public final synthetic c:Ljava/lang/Object;

.field public final synthetic d:Ljava/lang/Object;

.field public final synthetic e:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Lcom/google/android/libraries/inputmethod/genai/conversational/ConversationalRewritePrompterImpl;Lzzx;Loux;Lj$/util/Optional;ZI)V
    .locals 0

    .line 1
    iput p6, p0, Lhnc;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lhnc;->b:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Lhnc;->d:Ljava/lang/Object;

    .line 9
    .line 10
    iput-object p3, p0, Lhnc;->e:Ljava/lang/Object;

    .line 11
    .line 12
    iput-object p4, p0, Lhnc;->c:Ljava/lang/Object;

    .line 13
    .line 14
    iput-boolean p5, p0, Lhnc;->a:Z

    .line 15
    .line 16
    return-void
.end method

.method public synthetic constructor <init>(Lhnh;ZLjava/lang/String;Lhnf;Lote;I)V
    .locals 0

    .line 17
    iput p6, p0, Lhnc;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lhnc;->b:Ljava/lang/Object;

    iput-boolean p2, p0, Lhnc;->a:Z

    iput-object p3, p0, Lhnc;->c:Ljava/lang/Object;

    iput-object p4, p0, Lhnc;->d:Ljava/lang/Object;

    iput-object p5, p0, Lhnc;->e:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ltyt;Ltxx;ZLtxf;Ljava/lang/String;I)V
    .locals 0

    .line 18
    iput p6, p0, Lhnc;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lhnc;->e:Ljava/lang/Object;

    iput-object p2, p0, Lhnc;->b:Ljava/lang/Object;

    iput-boolean p3, p0, Lhnc;->a:Z

    iput-object p4, p0, Lhnc;->d:Ljava/lang/Object;

    iput-object p5, p0, Lhnc;->c:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Lycb;
    .locals 13

    .line 1
    iget v0, p0, Lhnc;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_9

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    const/4 v2, 0x0

    .line 7
    if-eq v0, v1, :cond_6

    .line 8
    .line 9
    const/4 v3, 0x2

    .line 10
    if-eq v0, v3, :cond_4

    .line 11
    .line 12
    check-cast p1, Lucf;

    .line 13
    .line 14
    iget-object v0, p1, Lucf;->a:Ltxq;

    .line 15
    .line 16
    if-eqz v0, :cond_0

    .line 17
    .line 18
    new-instance p0, Ltzz;

    .line 19
    .line 20
    invoke-direct {p0, v0}, Ltzz;-><init>(Ltxq;)V

    .line 21
    .line 22
    .line 23
    new-instance p1, Lybx;

    .line 24
    .line 25
    invoke-direct {p1, p0}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 26
    .line 27
    .line 28
    return-object p1

    .line 29
    :cond_0
    iget-object v0, p0, Lhnc;->d:Ljava/lang/Object;

    .line 30
    .line 31
    iget-boolean v3, p0, Lhnc;->a:Z

    .line 32
    .line 33
    iget-object v4, p1, Lucf;->b:Ltxq;

    .line 34
    .line 35
    if-nez v4, :cond_2

    .line 36
    .line 37
    iget-object p0, p0, Lhnc;->b:Ljava/lang/Object;

    .line 38
    .line 39
    invoke-static {}, Ltxe;->a()Ltxc;

    .line 40
    .line 41
    .line 42
    move-result-object p1

    .line 43
    sget-object v1, Ltxd;->q:Ltxd;

    .line 44
    .line 45
    iput-object v1, p1, Ltxc;->a:Ltxd;

    .line 46
    .line 47
    check-cast p0, Ltxx;

    .line 48
    .line 49
    iget-object p0, p0, Ltxx;->c:Ljava/lang/String;

    .line 50
    .line 51
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 52
    .line 53
    .line 54
    move-result-object p0

    .line 55
    const-string v1, "Nothing to download for file group: "

    .line 56
    .line 57
    invoke-virtual {v1, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 58
    .line 59
    .line 60
    move-result-object p0

    .line 61
    iput-object p0, p1, Ltxc;->b:Ljava/lang/String;

    .line 62
    .line 63
    invoke-virtual {p1}, Ltxc;->a()Ltxe;

    .line 64
    .line 65
    .line 66
    move-result-object p0

    .line 67
    if-eqz v3, :cond_1

    .line 68
    .line 69
    check-cast v0, Ltxf;

    .line 70
    .line 71
    iget-object p1, v0, Ltxf;->e:Lwrk;

    .line 72
    .line 73
    invoke-virtual {p1}, Lwrk;->b()Ljava/lang/Object;

    .line 74
    .line 75
    .line 76
    invoke-static {p0}, Lsqe;->b(Ljava/lang/Throwable;)V

    .line 77
    .line 78
    .line 79
    :cond_1
    new-instance p1, Lyco;

    .line 80
    .line 81
    invoke-direct {p1, p0}, Lyco;-><init>(Ljava/lang/Throwable;)V

    .line 82
    .line 83
    .line 84
    return-object p1

    .line 85
    :cond_2
    iget-object p1, p0, Lhnc;->e:Ljava/lang/Object;

    .line 86
    .line 87
    if-eqz v3, :cond_3

    .line 88
    .line 89
    move-object v3, p1

    .line 90
    check-cast v3, Ltyt;

    .line 91
    .line 92
    iget-object v3, v3, Ltyt;->f:Lwrk;

    .line 93
    .line 94
    move-object v5, v0

    .line 95
    check-cast v5, Ltxf;

    .line 96
    .line 97
    iget-object v6, v5, Ltxf;->a:Ljava/lang/String;

    .line 98
    .line 99
    iget-object v5, v5, Ltxf;->e:Lwrk;

    .line 100
    .line 101
    invoke-virtual {v3}, Lwrk;->b()Ljava/lang/Object;

    .line 102
    .line 103
    .line 104
    move-result-object v3

    .line 105
    invoke-virtual {v5}, Lwrk;->b()Ljava/lang/Object;

    .line 106
    .line 107
    .line 108
    move-result-object v5

    .line 109
    check-cast v5, Lsqe;

    .line 110
    .line 111
    check-cast v3, Ludo;

    .line 112
    .line 113
    invoke-virtual {v3, v6, v5}, Ludo;->i(Ljava/lang/String;Lsqe;)V

    .line 114
    .line 115
    .line 116
    goto :goto_0

    .line 117
    :cond_3
    move v1, v2

    .line 118
    :goto_0
    iget-object p0, p0, Lhnc;->c:Ljava/lang/Object;

    .line 119
    .line 120
    invoke-static {v4}, Ltyt;->l(Ltxq;)Lwrk;

    .line 121
    .line 122
    .line 123
    move-result-object v5

    .line 124
    check-cast v0, Ltxf;

    .line 125
    .line 126
    iget-boolean v9, v0, Ltxf;->f:Z

    .line 127
    .line 128
    check-cast p1, Ltyt;

    .line 129
    .line 130
    iget-object v10, p1, Ltyt;->c:Lubk;

    .line 131
    .line 132
    iget-object v11, p1, Ltyt;->e:Ljava/util/concurrent/Executor;

    .line 133
    .line 134
    iget-object v12, p1, Ltyt;->j:Lysr;

    .line 135
    .line 136
    const/4 v6, 0x0

    .line 137
    const/4 v7, 0x2

    .line 138
    const/4 v8, 0x0

    .line 139
    invoke-static/range {v4 .. v12}, Ltyt;->n(Ltxq;Lwrk;Ljava/lang/String;IZZLubk;Ljava/util/concurrent/Executor;Lysr;)Lycb;

    .line 140
    .line 141
    .line 142
    move-result-object v3

    .line 143
    invoke-static {v3}, Luds;->d(Lycb;)Luds;

    .line 144
    .line 145
    .line 146
    move-result-object v3

    .line 147
    new-instance v4, Ltyp;

    .line 148
    .line 149
    invoke-direct {v4, v2}, Ltyp;-><init>(I)V

    .line 150
    .line 151
    .line 152
    invoke-virtual {v3, v4, v11}, Luds;->e(Lwqz;Ljava/util/concurrent/Executor;)Luds;

    .line 153
    .line 154
    .line 155
    move-result-object v3

    .line 156
    new-instance v5, Ltyl;

    .line 157
    .line 158
    move-object v9, p0

    .line 159
    check-cast v9, Ljava/lang/String;

    .line 160
    .line 161
    const/4 v10, 0x0

    .line 162
    move-object v6, p1

    .line 163
    move-object v8, v0

    .line 164
    move v7, v1

    .line 165
    invoke-direct/range {v5 .. v10}, Ltyl;-><init>(Ltyt;ZLtxf;Ljava/lang/String;I)V

    .line 166
    .line 167
    .line 168
    invoke-virtual {v3, v5, v11}, Luds;->e(Lwqz;Ljava/util/concurrent/Executor;)Luds;

    .line 169
    .line 170
    .line 171
    move-result-object p0

    .line 172
    new-instance p1, Ltyq;

    .line 173
    .line 174
    invoke-direct {p1, v6, v7, v9}, Ltyq;-><init>(Ltyt;ZLjava/lang/String;)V

    .line 175
    .line 176
    .line 177
    iget-object v0, p0, Lybl;->c:Lycb;

    .line 178
    .line 179
    sget v1, Lwnx;->a:I

    .line 180
    .line 181
    invoke-static {}, Lwmz;->b()Lwnp;

    .line 182
    .line 183
    .line 184
    move-result-object v1

    .line 185
    new-instance v3, Lwnw;

    .line 186
    .line 187
    invoke-direct {v3, v1, p1, v2}, Lwnw;-><init>(Lwnp;Lybn;I)V

    .line 188
    .line 189
    .line 190
    new-instance p1, Lybp;

    .line 191
    .line 192
    invoke-direct {p1, v0, v3}, Lybp;-><init>(Lycb;Lybn;)V

    .line 193
    .line 194
    .line 195
    invoke-interface {v0, p1, v11}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 196
    .line 197
    .line 198
    new-instance p1, Lspc;

    .line 199
    .line 200
    const/16 v0, 0x11

    .line 201
    .line 202
    invoke-direct {p1, v0}, Lspc;-><init>(I)V

    .line 203
    .line 204
    .line 205
    sget-object v0, Lyav;->a:Lyav;

    .line 206
    .line 207
    invoke-virtual {p0, p1, v0}, Luds;->e(Lwqz;Ljava/util/concurrent/Executor;)Luds;

    .line 208
    .line 209
    .line 210
    move-result-object p1

    .line 211
    return-object p1

    .line 212
    :cond_4
    check-cast p1, Ljava/lang/Boolean;

    .line 213
    .line 214
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 215
    .line 216
    .line 217
    move-result p1

    .line 218
    if-eqz p1, :cond_5

    .line 219
    .line 220
    const/4 p0, 0x0

    .line 221
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 222
    .line 223
    .line 224
    move-result-object p1

    .line 225
    return-object p1

    .line 226
    :cond_5
    iget-boolean p1, p0, Lhnc;->a:Z

    .line 227
    .line 228
    iget-object v0, p0, Lhnc;->c:Ljava/lang/Object;

    .line 229
    .line 230
    iget-object v1, p0, Lhnc;->e:Ljava/lang/Object;

    .line 231
    .line 232
    iget-object v2, p0, Lhnc;->d:Ljava/lang/Object;

    .line 233
    .line 234
    iget-object p0, p0, Lhnc;->b:Ljava/lang/Object;

    .line 235
    .line 236
    check-cast v1, Loux;

    .line 237
    .line 238
    iget-object v1, v1, Loux;->g:Ljava/lang/String;

    .line 239
    .line 240
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 241
    .line 242
    .line 243
    move-result-object v3

    .line 244
    check-cast v2, Lzzx;

    .line 245
    .line 246
    check-cast v0, Lj$/util/Optional;

    .line 247
    .line 248
    invoke-virtual {v2, v1, v0, v3, p1}, Lzzx;->l(Ljava/lang/String;Lj$/util/Optional;Lj$/util/Optional;Z)V

    .line 249
    .line 250
    .line 251
    check-cast p0, Lcom/google/android/libraries/inputmethod/genai/conversational/ConversationalRewritePrompterImpl;

    .line 252
    .line 253
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/genai/conversational/ConversationalRewritePrompterImpl;->l:Lout;

    .line 254
    .line 255
    invoke-virtual {p0}, Lout;->a()Lycb;

    .line 256
    .line 257
    .line 258
    move-result-object p1

    .line 259
    return-object p1

    .line 260
    :cond_6
    iget-boolean v0, p0, Lhnc;->a:Z

    .line 261
    .line 262
    check-cast p1, Lwyx;

    .line 263
    .line 264
    if-eqz v0, :cond_7

    .line 265
    .line 266
    iget-object v0, p0, Lhnc;->b:Ljava/lang/Object;

    .line 267
    .line 268
    check-cast v0, Lhnh;

    .line 269
    .line 270
    iget-object v0, v0, Lhnh;->i:Losd;

    .line 271
    .line 272
    invoke-virtual {v0}, Losd;->b()Z

    .line 273
    .line 274
    .line 275
    move-result v0

    .line 276
    if-eqz v0, :cond_7

    .line 277
    .line 278
    invoke-virtual {p1}, Lwyx;->isEmpty()Z

    .line 279
    .line 280
    .line 281
    move-result v0

    .line 282
    if-nez v0, :cond_7

    .line 283
    .line 284
    sget-object v0, Lhnh;->b:Lxaf;

    .line 285
    .line 286
    invoke-virtual {p1, v2}, Lwyx;->get(I)Ljava/lang/Object;

    .line 287
    .line 288
    .line 289
    move-result-object v1

    .line 290
    check-cast v1, Lovv;

    .line 291
    .line 292
    iget-object v1, v1, Lovv;->h:Lovw;

    .line 293
    .line 294
    invoke-virtual {v0, v1}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 295
    .line 296
    .line 297
    move-result v0

    .line 298
    if-nez v0, :cond_7

    .line 299
    .line 300
    iget-object p1, p0, Lhnc;->e:Ljava/lang/Object;

    .line 301
    .line 302
    iget-object v0, p0, Lhnc;->d:Ljava/lang/Object;

    .line 303
    .line 304
    iget-object p0, p0, Lhnc;->c:Ljava/lang/Object;

    .line 305
    .line 306
    check-cast p0, Ljava/lang/String;

    .line 307
    .line 308
    invoke-static {p0, v0, p1}, Lhnh;->i(Ljava/lang/String;Lhnf;Lote;)Lycb;

    .line 309
    .line 310
    .line 311
    move-result-object p0

    .line 312
    invoke-static {p0}, Lybv;->v(Lycb;)Lybv;

    .line 313
    .line 314
    .line 315
    move-result-object p0

    .line 316
    new-instance p1, Lfyx;

    .line 317
    .line 318
    const/4 v0, 0x6

    .line 319
    invoke-direct {p1, v0}, Lfyx;-><init>(I)V

    .line 320
    .line 321
    .line 322
    sget-object v0, Lyav;->a:Lyav;

    .line 323
    .line 324
    const-class v1, Ljava/lang/Throwable;

    .line 325
    .line 326
    invoke-virtual {p0, v1, p1, v0}, Lybv;->u(Ljava/lang/Class;Lyah;Ljava/util/concurrent/Executor;)Lybv;

    .line 327
    .line 328
    .line 329
    move-result-object p1

    .line 330
    goto :goto_1

    .line 331
    :cond_7
    invoke-static {}, Lrji;->a()Lrjh;

    .line 332
    .line 333
    .line 334
    move-result-object p0

    .line 335
    sget-object v0, Lrjh;->b:Lrjh;

    .line 336
    .line 337
    if-ne p0, v0, :cond_8

    .line 338
    .line 339
    sget-object p0, Lovw;->y:Lovw;

    .line 340
    .line 341
    invoke-static {p0}, Lotb;->a(Lovw;)Lwyx;

    .line 342
    .line 343
    .line 344
    move-result-object p0

    .line 345
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 346
    .line 347
    .line 348
    move-result-object p1

    .line 349
    goto :goto_1

    .line 350
    :cond_8
    invoke-static {p1}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 351
    .line 352
    .line 353
    move-result-object p1

    .line 354
    goto :goto_1

    .line 355
    :cond_9
    check-cast p1, Ljava/lang/Throwable;

    .line 356
    .line 357
    instance-of v0, p1, Lhng;

    .line 358
    .line 359
    if-eqz v0, :cond_a

    .line 360
    .line 361
    invoke-virtual {p1}, Ljava/lang/Throwable;->getCause()Ljava/lang/Throwable;

    .line 362
    .line 363
    .line 364
    move-result-object p0

    .line 365
    invoke-static {p0}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 366
    .line 367
    .line 368
    move-result-object p1

    .line 369
    goto :goto_1

    .line 370
    :cond_a
    iget-boolean v0, p0, Lhnc;->a:Z

    .line 371
    .line 372
    if-eqz v0, :cond_b

    .line 373
    .line 374
    iget-object v0, p0, Lhnc;->b:Ljava/lang/Object;

    .line 375
    .line 376
    check-cast v0, Lhnh;

    .line 377
    .line 378
    invoke-virtual {v0, p1}, Lhnh;->u(Ljava/lang/Throwable;)Z

    .line 379
    .line 380
    .line 381
    move-result v0

    .line 382
    if-eqz v0, :cond_b

    .line 383
    .line 384
    iget-object p1, p0, Lhnc;->e:Ljava/lang/Object;

    .line 385
    .line 386
    iget-object v0, p0, Lhnc;->d:Ljava/lang/Object;

    .line 387
    .line 388
    iget-object p0, p0, Lhnc;->c:Ljava/lang/Object;

    .line 389
    .line 390
    check-cast p0, Ljava/lang/String;

    .line 391
    .line 392
    invoke-static {p0, v0, p1}, Lhnh;->i(Ljava/lang/String;Lhnf;Lote;)Lycb;

    .line 393
    .line 394
    .line 395
    move-result-object p1

    .line 396
    goto :goto_1

    .line 397
    :cond_b
    invoke-static {}, Lrji;->a()Lrjh;

    .line 398
    .line 399
    .line 400
    move-result-object p0

    .line 401
    sget-object v0, Lrjh;->b:Lrjh;

    .line 402
    .line 403
    if-ne p0, v0, :cond_c

    .line 404
    .line 405
    sget-object p0, Lovw;->y:Lovw;

    .line 406
    .line 407
    invoke-static {p0}, Lotb;->a(Lovw;)Lwyx;

    .line 408
    .line 409
    .line 410
    move-result-object p0

    .line 411
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 412
    .line 413
    .line 414
    move-result-object p1

    .line 415
    goto :goto_1

    .line 416
    :cond_c
    invoke-static {p1}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 417
    .line 418
    .line 419
    move-result-object p1

    .line 420
    :goto_1
    return-object p1
.end method
