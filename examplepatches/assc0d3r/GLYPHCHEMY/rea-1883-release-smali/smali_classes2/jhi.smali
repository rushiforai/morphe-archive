.class public final synthetic Ljhi;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwqz;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method public synthetic constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Ljhi;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final apply(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 2

    .line 1
    iget p0, p0, Ljhi;->$cid:I

    .line 2
    .line 3
    const/16 v0, 0x8

    .line 4
    .line 5
    const/16 v1, 0xd

    .line 6
    .line 7
    packed-switch p0, :pswitch_data_0

    .line 8
    .line 9
    .line 10
    new-instance p0, Lrfb;

    .line 11
    .line 12
    check-cast p1, Landroid/view/View;

    .line 13
    .line 14
    invoke-direct {p0, p1}, Lku;-><init>(Landroid/view/View;)V

    .line 15
    .line 16
    .line 17
    return-object p0

    .line 18
    :pswitch_0
    new-instance p0, Ljms;

    .line 19
    .line 20
    check-cast p1, Landroid/view/View;

    .line 21
    .line 22
    invoke-direct {p0, p1}, Ljms;-><init>(Landroid/view/View;)V

    .line 23
    .line 24
    .line 25
    return-object p0

    .line 26
    :pswitch_1
    new-instance p0, Ljmv;

    .line 27
    .line 28
    check-cast p1, Landroid/view/View;

    .line 29
    .line 30
    invoke-direct {p0, p1}, Ljmv;-><init>(Landroid/view/View;)V

    .line 31
    .line 32
    .line 33
    return-object p0

    .line 34
    :pswitch_2
    check-cast p1, Lwyx;

    .line 35
    .line 36
    sget-object p0, Ljln;->p:Lomh;

    .line 37
    .line 38
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 39
    .line 40
    .line 41
    move-result-object p0

    .line 42
    check-cast p0, Ljava/lang/Long;

    .line 43
    .line 44
    invoke-virtual {p0}, Ljava/lang/Long;->intValue()I

    .line 45
    .line 46
    .line 47
    move-result p0

    .line 48
    invoke-static {p1, p0}, Lwcs;->au(Ljava/lang/Iterable;I)Ljava/lang/Iterable;

    .line 49
    .line 50
    .line 51
    move-result-object p0

    .line 52
    invoke-static {p0}, Lwyx;->j(Ljava/lang/Iterable;)Lwyx;

    .line 53
    .line 54
    .line 55
    move-result-object p0

    .line 56
    return-object p0

    .line 57
    :pswitch_3
    new-instance p0, Lrfb;

    .line 58
    .line 59
    check-cast p1, Landroid/view/View;

    .line 60
    .line 61
    invoke-direct {p0, p1}, Lku;-><init>(Landroid/view/View;)V

    .line 62
    .line 63
    .line 64
    return-object p0

    .line 65
    :pswitch_4
    check-cast p1, Ljld;

    .line 66
    .line 67
    invoke-virtual {p1}, Ljld;->a()Ljlc;

    .line 68
    .line 69
    .line 70
    move-result-object p0

    .line 71
    return-object p0

    .line 72
    :pswitch_5
    check-cast p1, Ljava/lang/String;

    .line 73
    .line 74
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 75
    .line 76
    .line 77
    new-instance p0, Ljkk;

    .line 78
    .line 79
    invoke-direct {p0, p1}, Ljkk;-><init>(Ljava/lang/String;)V

    .line 80
    .line 81
    .line 82
    return-object p0

    .line 83
    :pswitch_6
    check-cast p1, Ljkj;

    .line 84
    .line 85
    iget-object p0, p1, Ljkj;->a:Ljava/lang/String;

    .line 86
    .line 87
    return-object p0

    .line 88
    :pswitch_7
    check-cast p1, Ljin;

    .line 89
    .line 90
    invoke-virtual {p1}, Ljin;->a()Ljim;

    .line 91
    .line 92
    .line 93
    move-result-object p0

    .line 94
    return-object p0

    .line 95
    :pswitch_8
    new-instance p0, Ljjg;

    .line 96
    .line 97
    check-cast p1, Landroid/view/View;

    .line 98
    .line 99
    invoke-direct {p0, p1}, Ljjg;-><init>(Landroid/view/View;)V

    .line 100
    .line 101
    .line 102
    return-object p0

    .line 103
    :pswitch_9
    check-cast p1, Ljiz;

    .line 104
    .line 105
    invoke-interface {p1}, Ljiz;->a()Ljiy;

    .line 106
    .line 107
    .line 108
    move-result-object p0

    .line 109
    sget-object p1, Ljiy;->c:Ljiy;

    .line 110
    .line 111
    if-ne p0, p1, :cond_0

    .line 112
    .line 113
    const/4 p0, 0x1

    .line 114
    goto :goto_0

    .line 115
    :cond_0
    const/4 p0, -0x1

    .line 116
    :goto_0
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 117
    .line 118
    .line 119
    move-result-object p0

    .line 120
    return-object p0

    .line 121
    :pswitch_a
    check-cast p1, Ljiz;

    .line 122
    .line 123
    invoke-interface {p1}, Ljiz;->a()Ljiy;

    .line 124
    .line 125
    .line 126
    move-result-object p0

    .line 127
    return-object p0

    .line 128
    :pswitch_b
    check-cast p1, Lwze;

    .line 129
    .line 130
    sget-object p0, Ljis;->a:Lwyx;

    .line 131
    .line 132
    invoke-virtual {p1}, Lwze;->f()Lxaf;

    .line 133
    .line 134
    .line 135
    move-result-object p0

    .line 136
    invoke-virtual {p0}, Lwyn;->g()Lwyx;

    .line 137
    .line 138
    .line 139
    move-result-object p0

    .line 140
    return-object p0

    .line 141
    :pswitch_c
    check-cast p1, Lwyx;

    .line 142
    .line 143
    invoke-static {p1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 144
    .line 145
    .line 146
    move-result-object p0

    .line 147
    new-instance p1, Ljhb;

    .line 148
    .line 149
    const/16 v0, 0x12

    .line 150
    .line 151
    invoke-direct {p1, v0}, Ljhb;-><init>(I)V

    .line 152
    .line 153
    .line 154
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 155
    .line 156
    .line 157
    move-result-object p0

    .line 158
    new-instance p1, Ljhb;

    .line 159
    .line 160
    const/16 v0, 0x13

    .line 161
    .line 162
    invoke-direct {p1, v0}, Ljhb;-><init>(I)V

    .line 163
    .line 164
    .line 165
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 166
    .line 167
    .line 168
    move-result-object p0

    .line 169
    new-instance p1, Ljhb;

    .line 170
    .line 171
    const/16 v0, 0x14

    .line 172
    .line 173
    invoke-direct {p1, v0}, Ljhb;-><init>(I)V

    .line 174
    .line 175
    .line 176
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 177
    .line 178
    .line 179
    move-result-object p0

    .line 180
    sget-object p1, Lwwd;->a:Lj$/util/stream/Collector;

    .line 181
    .line 182
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 183
    .line 184
    .line 185
    move-result-object p0

    .line 186
    check-cast p0, Lwyx;

    .line 187
    .line 188
    return-object p0

    .line 189
    :pswitch_d
    check-cast p1, Lwyx;

    .line 190
    .line 191
    sget-object p0, Ljhl;->a:Lxhg;

    .line 192
    .line 193
    invoke-static {p1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 194
    .line 195
    .line 196
    move-result-object p0

    .line 197
    new-instance p1, Ljhb;

    .line 198
    .line 199
    const/16 v0, 0x9

    .line 200
    .line 201
    invoke-direct {p1, v0}, Ljhb;-><init>(I)V

    .line 202
    .line 203
    .line 204
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 205
    .line 206
    .line 207
    move-result-object p0

    .line 208
    new-instance p1, Ljhb;

    .line 209
    .line 210
    invoke-direct {p1, v1}, Ljhb;-><init>(I)V

    .line 211
    .line 212
    .line 213
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 214
    .line 215
    .line 216
    move-result-object p0

    .line 217
    sget-object p1, Lwwd;->a:Lj$/util/stream/Collector;

    .line 218
    .line 219
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 220
    .line 221
    .line 222
    move-result-object p0

    .line 223
    check-cast p0, Lwyx;

    .line 224
    .line 225
    return-object p0

    .line 226
    :pswitch_e
    check-cast p1, Lwyx;

    .line 227
    .line 228
    sget-object p0, Ljhl;->a:Lxhg;

    .line 229
    .line 230
    invoke-static {p1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 231
    .line 232
    .line 233
    move-result-object p0

    .line 234
    new-instance p1, Ljhb;

    .line 235
    .line 236
    const/16 v0, 0xb

    .line 237
    .line 238
    invoke-direct {p1, v0}, Ljhb;-><init>(I)V

    .line 239
    .line 240
    .line 241
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 242
    .line 243
    .line 244
    move-result-object p0

    .line 245
    new-instance p1, Ljhb;

    .line 246
    .line 247
    invoke-direct {p1, v1}, Ljhb;-><init>(I)V

    .line 248
    .line 249
    .line 250
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 251
    .line 252
    .line 253
    move-result-object p0

    .line 254
    sget-object p1, Lwwd;->a:Lj$/util/stream/Collector;

    .line 255
    .line 256
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 257
    .line 258
    .line 259
    move-result-object p0

    .line 260
    check-cast p0, Lwyx;

    .line 261
    .line 262
    return-object p0

    .line 263
    :pswitch_f
    check-cast p1, Lwyx;

    .line 264
    .line 265
    sget-object p0, Ljhl;->a:Lxhg;

    .line 266
    .line 267
    invoke-static {p1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 268
    .line 269
    .line 270
    move-result-object p0

    .line 271
    new-instance p1, Ljhb;

    .line 272
    .line 273
    const/16 v0, 0xe

    .line 274
    .line 275
    invoke-direct {p1, v0}, Ljhb;-><init>(I)V

    .line 276
    .line 277
    .line 278
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 279
    .line 280
    .line 281
    move-result-object p0

    .line 282
    new-instance p1, Ljhb;

    .line 283
    .line 284
    invoke-direct {p1, v1}, Ljhb;-><init>(I)V

    .line 285
    .line 286
    .line 287
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 288
    .line 289
    .line 290
    move-result-object p0

    .line 291
    sget-object p1, Lwwd;->a:Lj$/util/stream/Collector;

    .line 292
    .line 293
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 294
    .line 295
    .line 296
    move-result-object p0

    .line 297
    check-cast p0, Lwyx;

    .line 298
    .line 299
    goto :goto_1

    .line 300
    :pswitch_10
    check-cast p1, Lwyx;

    .line 301
    .line 302
    sget-object p0, Ljhl;->a:Lxhg;

    .line 303
    .line 304
    invoke-static {p1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 305
    .line 306
    .line 307
    move-result-object p0

    .line 308
    new-instance p1, Ljhb;

    .line 309
    .line 310
    const/16 v0, 0xc

    .line 311
    .line 312
    invoke-direct {p1, v0}, Ljhb;-><init>(I)V

    .line 313
    .line 314
    .line 315
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 316
    .line 317
    .line 318
    move-result-object p0

    .line 319
    new-instance p1, Ljhb;

    .line 320
    .line 321
    invoke-direct {p1, v1}, Ljhb;-><init>(I)V

    .line 322
    .line 323
    .line 324
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 325
    .line 326
    .line 327
    move-result-object p0

    .line 328
    sget-object p1, Lwwd;->a:Lj$/util/stream/Collector;

    .line 329
    .line 330
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 331
    .line 332
    .line 333
    move-result-object p0

    .line 334
    check-cast p0, Lwyx;

    .line 335
    .line 336
    goto :goto_1

    .line 337
    :pswitch_11
    check-cast p1, Lwyx;

    .line 338
    .line 339
    sget-object p0, Ljhl;->a:Lxhg;

    .line 340
    .line 341
    invoke-static {p1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 342
    .line 343
    .line 344
    move-result-object p0

    .line 345
    new-instance p1, Ljhb;

    .line 346
    .line 347
    invoke-direct {p1, v0}, Ljhb;-><init>(I)V

    .line 348
    .line 349
    .line 350
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 351
    .line 352
    .line 353
    move-result-object p0

    .line 354
    new-instance p1, Ljhb;

    .line 355
    .line 356
    invoke-direct {p1, v1}, Ljhb;-><init>(I)V

    .line 357
    .line 358
    .line 359
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 360
    .line 361
    .line 362
    move-result-object p0

    .line 363
    sget-object p1, Lwwd;->a:Lj$/util/stream/Collector;

    .line 364
    .line 365
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 366
    .line 367
    .line 368
    move-result-object p0

    .line 369
    check-cast p0, Lwyx;

    .line 370
    .line 371
    goto :goto_1

    .line 372
    :pswitch_12
    check-cast p1, Lwyx;

    .line 373
    .line 374
    sget-object p0, Ljhl;->a:Lxhg;

    .line 375
    .line 376
    invoke-static {p1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 377
    .line 378
    .line 379
    move-result-object p0

    .line 380
    invoke-static {}, Lnrp;->f()Lj$/util/stream/Collector;

    .line 381
    .line 382
    .line 383
    move-result-object p1

    .line 384
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 385
    .line 386
    .line 387
    move-result-object p0

    .line 388
    check-cast p0, Lwyx;

    .line 389
    .line 390
    goto :goto_1

    .line 391
    :pswitch_13
    check-cast p1, Lwyx;

    .line 392
    .line 393
    sget-object p0, Ljhl;->a:Lxhg;

    .line 394
    .line 395
    invoke-static {p1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 396
    .line 397
    .line 398
    move-result-object p0

    .line 399
    new-instance p1, Ljhb;

    .line 400
    .line 401
    invoke-direct {p1, v0}, Ljhb;-><init>(I)V

    .line 402
    .line 403
    .line 404
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 405
    .line 406
    .line 407
    move-result-object p0

    .line 408
    new-instance p1, Ljhb;

    .line 409
    .line 410
    invoke-direct {p1, v1}, Ljhb;-><init>(I)V

    .line 411
    .line 412
    .line 413
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 414
    .line 415
    .line 416
    move-result-object p0

    .line 417
    sget-object p1, Lwwd;->a:Lj$/util/stream/Collector;

    .line 418
    .line 419
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 420
    .line 421
    .line 422
    move-result-object p0

    .line 423
    check-cast p0, Lwyx;

    .line 424
    .line 425
    :goto_1
    return-object p0

    .line 426
    nop

    .line 427
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_13
        :pswitch_12
        :pswitch_11
        :pswitch_10
        :pswitch_f
        :pswitch_e
        :pswitch_d
        :pswitch_c
        :pswitch_b
        :pswitch_a
        :pswitch_9
        :pswitch_8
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
