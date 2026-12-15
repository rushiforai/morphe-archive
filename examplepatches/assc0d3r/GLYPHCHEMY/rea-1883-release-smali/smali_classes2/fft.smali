.class public final synthetic Lfft;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/view/View$OnClickListener;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Lfft;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lfft;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final onClick(Landroid/view/View;)V
    .locals 8

    .line 1
    iget p1, p0, Lfft;->$cid:I

    .line 2
    .line 3
    const/4 v0, 0x3

    .line 4
    const/4 v1, 0x0

    .line 5
    const/4 v2, 0x1

    .line 6
    packed-switch p1, :pswitch_data_0

    .line 7
    .line 8
    .line 9
    iget-object p0, p0, Lfft;->a:Ljava/lang/Object;

    .line 10
    .line 11
    check-cast p0, Lfmv;

    .line 12
    .line 13
    invoke-virtual {p0}, Lfmv;->d()V

    .line 14
    .line 15
    .line 16
    return-void

    .line 17
    :pswitch_0
    iget-object p0, p0, Lfft;->a:Ljava/lang/Object;

    .line 18
    .line 19
    check-cast p0, Lfmv;

    .line 20
    .line 21
    invoke-virtual {p0}, Lfmv;->d()V

    .line 22
    .line 23
    .line 24
    return-void

    .line 25
    :pswitch_1
    iget-object p0, p0, Lfft;->a:Ljava/lang/Object;

    .line 26
    .line 27
    check-cast p0, Lfmv;

    .line 28
    .line 29
    iget-boolean p1, p0, Lfmv;->d:Z

    .line 30
    .line 31
    if-eqz p1, :cond_0

    .line 32
    .line 33
    sget-object p1, Lfmv;->a:Lxhg;

    .line 34
    .line 35
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 36
    .line 37
    .line 38
    move-result-object p1

    .line 39
    check-cast p1, Lxhd;

    .line 40
    .line 41
    const/16 v0, 0x318

    .line 42
    .line 43
    const-string v2, "DefaultAgenticDictationPromoManager.java"

    .line 44
    .line 45
    const-string v3, "com/google/android/apps/inputmethod/libs/agenticdictation/ui/impl/DefaultAgenticDictationPromoManager"

    .line 46
    .line 47
    const-string v4, "onCloseButtonClicked"

    .line 48
    .line 49
    invoke-interface {p1, v3, v4, v0, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 50
    .line 51
    .line 52
    move-result-object p1

    .line 53
    check-cast p1, Lxhd;

    .line 54
    .line 55
    const-string v0, "Close button clicked on promo banner."

    .line 56
    .line 57
    invoke-interface {p1, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 58
    .line 59
    .line 60
    iget-object p1, p0, Lfmv;->c:Lqhw;

    .line 61
    .line 62
    sget-object v0, Lfkv;->y:Lfkv;

    .line 63
    .line 64
    new-array v1, v1, [Ljava/lang/Object;

    .line 65
    .line 66
    invoke-interface {p1, v0, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 67
    .line 68
    .line 69
    invoke-virtual {p0}, Lfmv;->c()V

    .line 70
    .line 71
    .line 72
    return-void

    .line 73
    :pswitch_2
    iget-object p0, p0, Lfft;->a:Ljava/lang/Object;

    .line 74
    .line 75
    check-cast p0, Lflk;

    .line 76
    .line 77
    invoke-virtual {p0, v1}, Lflk;->b(Z)V

    .line 78
    .line 79
    .line 80
    return-void

    .line 81
    :pswitch_3
    iget-object p0, p0, Lfft;->a:Ljava/lang/Object;

    .line 82
    .line 83
    check-cast p0, Lflk;

    .line 84
    .line 85
    invoke-virtual {p0}, Lflk;->a()V

    .line 86
    .line 87
    .line 88
    iget-object p0, p0, Lflk;->d:Lfls;

    .line 89
    .line 90
    check-cast p0, Lflp;

    .line 91
    .line 92
    iget-object p0, p0, Lflp;->a:Lflt;

    .line 93
    .line 94
    iget-object p0, p0, Lflt;->f:Lfls;

    .line 95
    .line 96
    if-eqz p0, :cond_0

    .line 97
    .line 98
    check-cast p0, Lfiz;

    .line 99
    .line 100
    iget-object p1, p0, Lfiz;->c:Lfja;

    .line 101
    .line 102
    iget-object p1, p1, Lfja;->c:Ljava/lang/Object;

    .line 103
    .line 104
    check-cast p1, Lfjc;

    .line 105
    .line 106
    iget v3, p1, Lfjc;->h:I

    .line 107
    .line 108
    iget v4, p0, Lfiz;->a:I

    .line 109
    .line 110
    if-ne v4, v3, :cond_0

    .line 111
    .line 112
    iget-object v3, p1, Lfjc;->i:Lfhx;

    .line 113
    .line 114
    sget-object v5, Lndf;->h:Lomh;

    .line 115
    .line 116
    invoke-interface {v5}, Lomh;->g()Ljava/lang/Object;

    .line 117
    .line 118
    .line 119
    move-result-object v5

    .line 120
    check-cast v5, Ljava/lang/Long;

    .line 121
    .line 122
    invoke-virtual {v5}, Ljava/lang/Long;->intValue()I

    .line 123
    .line 124
    .line 125
    move-result v5

    .line 126
    new-instance v6, Lfhu;

    .line 127
    .line 128
    invoke-direct {v6, v5, v0}, Lfhu;-><init>(II)V

    .line 129
    .line 130
    .line 131
    iget-object v0, v3, Lfhx;->c:Lluk;

    .line 132
    .line 133
    invoke-virtual {v0, v6}, Lluk;->i(Lbms;)Lycb;

    .line 134
    .line 135
    .line 136
    move-result-object v5

    .line 137
    new-instance v6, Lfch;

    .line 138
    .line 139
    const/16 v7, 0x8

    .line 140
    .line 141
    invoke-direct {v6, v7}, Lfch;-><init>(I)V

    .line 142
    .line 143
    .line 144
    iget-object v3, v3, Lfhx;->b:Ljava/util/concurrent/Executor;

    .line 145
    .line 146
    invoke-static {v5, v6, v3}, Lyab;->f(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 147
    .line 148
    .line 149
    invoke-virtual {p1}, Lfjc;->c()V

    .line 150
    .line 151
    .line 152
    iget-object v5, p1, Lfjc;->c:Lqhw;

    .line 153
    .line 154
    sget-object v6, Lfkv;->A:Lfkv;

    .line 155
    .line 156
    new-array v1, v1, [Ljava/lang/Object;

    .line 157
    .line 158
    invoke-interface {v5, v6, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 159
    .line 160
    .line 161
    sget-object v1, Lndf;->k:Lomh;

    .line 162
    .line 163
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 164
    .line 165
    .line 166
    move-result-object v1

    .line 167
    check-cast v1, Ljava/lang/Long;

    .line 168
    .line 169
    invoke-virtual {v1}, Ljava/lang/Long;->intValue()I

    .line 170
    .line 171
    .line 172
    move-result v1

    .line 173
    invoke-virtual {v0}, Lluk;->h()Lycb;

    .line 174
    .line 175
    .line 176
    move-result-object v0

    .line 177
    new-instance v5, Lfhw;

    .line 178
    .line 179
    invoke-direct {v5, v1, v2}, Lfhw;-><init>(II)V

    .line 180
    .line 181
    .line 182
    invoke-static {v0, v5, v3}, Lyab;->f(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 183
    .line 184
    .line 185
    move-result-object v0

    .line 186
    new-instance v1, Lfdy;

    .line 187
    .line 188
    const/4 v3, 0x5

    .line 189
    const/4 v5, 0x0

    .line 190
    invoke-direct {v1, p1, v3, v5}, Lfdy;-><init>(Lfjc;I[B)V

    .line 191
    .line 192
    .line 193
    sget-object v3, Lyav;->a:Lyav;

    .line 194
    .line 195
    invoke-static {v0, v1, v3}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 196
    .line 197
    .line 198
    iget-object v0, p1, Lfjc;->b:Landroid/content/Context;

    .line 199
    .line 200
    invoke-static {v0}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 201
    .line 202
    .line 203
    move-result-object v0

    .line 204
    const v1, 0x7f140956

    .line 205
    .line 206
    .line 207
    invoke-virtual {v0, v1, v2}, Lcgm;->q(IZ)V

    .line 208
    .line 209
    .line 210
    iget-object p0, p0, Lfiz;->b:Ljava/lang/Runnable;

    .line 211
    .line 212
    invoke-virtual {p1, v4, p0}, Lfjc;->b(ILjava/lang/Runnable;)V

    .line 213
    .line 214
    .line 215
    return-void

    .line 216
    :pswitch_4
    iget-object p0, p0, Lfft;->a:Ljava/lang/Object;

    .line 217
    .line 218
    check-cast p0, Lflk;

    .line 219
    .line 220
    invoke-virtual {p0, v1}, Lflk;->b(Z)V

    .line 221
    .line 222
    .line 223
    return-void

    .line 224
    :pswitch_5
    iget-object p0, p0, Lfft;->a:Ljava/lang/Object;

    .line 225
    .line 226
    check-cast p0, Lflk;

    .line 227
    .line 228
    invoke-virtual {p0, v2}, Lflk;->b(Z)V

    .line 229
    .line 230
    .line 231
    return-void

    .line 232
    :pswitch_6
    iget-object p0, p0, Lfft;->a:Ljava/lang/Object;

    .line 233
    .line 234
    check-cast p0, Lfmo;

    .line 235
    .line 236
    invoke-virtual {p0}, Lfmo;->ad()V

    .line 237
    .line 238
    .line 239
    return-void

    .line 240
    :pswitch_7
    iget-object p0, p0, Lfft;->a:Ljava/lang/Object;

    .line 241
    .line 242
    check-cast p0, Lfgp;

    .line 243
    .line 244
    invoke-virtual {p0, v2}, Lfgp;->i(Z)V

    .line 245
    .line 246
    .line 247
    return-void

    .line 248
    :pswitch_8
    iget-object p0, p0, Lfft;->a:Ljava/lang/Object;

    .line 249
    .line 250
    check-cast p0, Lfgp;

    .line 251
    .line 252
    invoke-virtual {p0}, Lfgp;->s()V

    .line 253
    .line 254
    .line 255
    return-void

    .line 256
    :pswitch_9
    iget-object p0, p0, Lfft;->a:Ljava/lang/Object;

    .line 257
    .line 258
    check-cast p0, Lgvf;

    .line 259
    .line 260
    invoke-virtual {p0, v2}, Lgvf;->e(Z)V

    .line 261
    .line 262
    .line 263
    sget-object p1, Lffx;->b:Lffx;

    .line 264
    .line 265
    iget-object p0, p0, Lgvf;->b:Ljava/lang/Object;

    .line 266
    .line 267
    check-cast p0, Lacjv;

    .line 268
    .line 269
    invoke-virtual {p0, p1}, Lacjv;->ao(Lffx;)V

    .line 270
    .line 271
    .line 272
    return-void

    .line 273
    :pswitch_a
    iget-object p0, p0, Lfft;->a:Ljava/lang/Object;

    .line 274
    .line 275
    check-cast p0, Lgvf;

    .line 276
    .line 277
    invoke-virtual {p0, v2}, Lgvf;->e(Z)V

    .line 278
    .line 279
    .line 280
    sget-object p1, Lffx;->a:Lffx;

    .line 281
    .line 282
    iget-object p0, p0, Lgvf;->b:Ljava/lang/Object;

    .line 283
    .line 284
    check-cast p0, Lacjv;

    .line 285
    .line 286
    invoke-virtual {p0, p1}, Lacjv;->ao(Lffx;)V

    .line 287
    .line 288
    .line 289
    return-void

    .line 290
    :pswitch_b
    iget-object p0, p0, Lfft;->a:Ljava/lang/Object;

    .line 291
    .line 292
    check-cast p0, Lgvf;

    .line 293
    .line 294
    invoke-virtual {p0, v2}, Lgvf;->e(Z)V

    .line 295
    .line 296
    .line 297
    iget-object p0, p0, Lgvf;->b:Ljava/lang/Object;

    .line 298
    .line 299
    check-cast p0, Lacjv;

    .line 300
    .line 301
    const/4 p1, 0x4

    .line 302
    invoke-virtual {p0, p1}, Lacjv;->ap(I)V

    .line 303
    .line 304
    .line 305
    goto :goto_0

    .line 306
    :pswitch_c
    iget-object p0, p0, Lfft;->a:Ljava/lang/Object;

    .line 307
    .line 308
    check-cast p0, Lgvf;

    .line 309
    .line 310
    invoke-virtual {p0, v2}, Lgvf;->e(Z)V

    .line 311
    .line 312
    .line 313
    iget-object p0, p0, Lgvf;->b:Ljava/lang/Object;

    .line 314
    .line 315
    check-cast p0, Lacjv;

    .line 316
    .line 317
    invoke-virtual {p0, v0}, Lacjv;->ap(I)V

    .line 318
    .line 319
    .line 320
    goto :goto_0

    .line 321
    :pswitch_d
    iget-object p0, p0, Lfft;->a:Ljava/lang/Object;

    .line 322
    .line 323
    check-cast p0, Lgvf;

    .line 324
    .line 325
    invoke-virtual {p0, v2}, Lgvf;->e(Z)V

    .line 326
    .line 327
    .line 328
    iget-object p0, p0, Lgvf;->b:Ljava/lang/Object;

    .line 329
    .line 330
    check-cast p0, Lacjv;

    .line 331
    .line 332
    const/4 p1, 0x2

    .line 333
    invoke-virtual {p0, p1}, Lacjv;->ap(I)V

    .line 334
    .line 335
    .line 336
    goto :goto_0

    .line 337
    :pswitch_e
    iget-object p0, p0, Lfft;->a:Ljava/lang/Object;

    .line 338
    .line 339
    check-cast p0, Lgvf;

    .line 340
    .line 341
    invoke-virtual {p0, v2}, Lgvf;->e(Z)V

    .line 342
    .line 343
    .line 344
    iget-object p0, p0, Lgvf;->b:Ljava/lang/Object;

    .line 345
    .line 346
    check-cast p0, Lacjv;

    .line 347
    .line 348
    invoke-virtual {p0, v2}, Lacjv;->ap(I)V

    .line 349
    .line 350
    .line 351
    goto :goto_0

    .line 352
    :pswitch_f
    iget-object p0, p0, Lfft;->a:Ljava/lang/Object;

    .line 353
    .line 354
    check-cast p0, Lgvf;

    .line 355
    .line 356
    invoke-virtual {p0, v1}, Lgvf;->e(Z)V

    .line 357
    .line 358
    .line 359
    iget-object p0, p0, Lgvf;->b:Ljava/lang/Object;

    .line 360
    .line 361
    check-cast p0, Lacjv;

    .line 362
    .line 363
    iget-object p0, p0, Lacjv;->a:Ljava/lang/Object;

    .line 364
    .line 365
    check-cast p0, Lfgp;

    .line 366
    .line 367
    invoke-virtual {p0, v2}, Lfgp;->i(Z)V

    .line 368
    .line 369
    .line 370
    goto :goto_0

    .line 371
    :pswitch_10
    iget-object p0, p0, Lfft;->a:Ljava/lang/Object;

    .line 372
    .line 373
    check-cast p0, Lgvf;

    .line 374
    .line 375
    invoke-virtual {p0, v2}, Lgvf;->e(Z)V

    .line 376
    .line 377
    .line 378
    sget-object p1, Lffx;->d:Lffx;

    .line 379
    .line 380
    iget-object p0, p0, Lgvf;->b:Ljava/lang/Object;

    .line 381
    .line 382
    check-cast p0, Lacjv;

    .line 383
    .line 384
    invoke-virtual {p0, p1}, Lacjv;->ao(Lffx;)V

    .line 385
    .line 386
    .line 387
    goto :goto_0

    .line 388
    :pswitch_11
    iget-object p0, p0, Lfft;->a:Ljava/lang/Object;

    .line 389
    .line 390
    check-cast p0, Lgvf;

    .line 391
    .line 392
    invoke-virtual {p0, v2}, Lgvf;->e(Z)V

    .line 393
    .line 394
    .line 395
    sget-object p1, Lffx;->c:Lffx;

    .line 396
    .line 397
    iget-object p0, p0, Lgvf;->b:Ljava/lang/Object;

    .line 398
    .line 399
    check-cast p0, Lacjv;

    .line 400
    .line 401
    invoke-virtual {p0, p1}, Lacjv;->ao(Lffx;)V

    .line 402
    .line 403
    .line 404
    goto :goto_0

    .line 405
    :pswitch_12
    iget-object p0, p0, Lfft;->a:Ljava/lang/Object;

    .line 406
    .line 407
    check-cast p0, Lffv;

    .line 408
    .line 409
    invoke-virtual {p0, v2}, Lffv;->b(Z)V

    .line 410
    .line 411
    .line 412
    goto :goto_0

    .line 413
    :pswitch_13
    iget-object p0, p0, Lfft;->a:Ljava/lang/Object;

    .line 414
    .line 415
    check-cast p0, Lffv;

    .line 416
    .line 417
    invoke-virtual {p0}, Lffv;->a()V

    .line 418
    .line 419
    .line 420
    :cond_0
    :goto_0
    return-void

    .line 421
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
