.class public final Lhgi;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lybn;


# instance fields
.field final synthetic a:Lhgc;

.field final synthetic b:I

.field final synthetic c:Lacjv;


# direct methods
.method public constructor <init>(Lacjv;Lhgc;I)V
    .locals 0

    .line 1
    iput-object p2, p0, Lhgi;->a:Lhgc;

    .line 2
    .line 3
    iput p3, p0, Lhgi;->b:I

    .line 4
    .line 5
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    iput-object p1, p0, Lhgi;->c:Lacjv;

    .line 9
    .line 10
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 11
    .line 12
    .line 13
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Throwable;)V
    .locals 7

    .line 1
    sget-object p0, Lhgj;->a:Lxhg;

    .line 2
    .line 3
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    const/16 v4, 0x89

    .line 8
    .line 9
    const-string v5, "PromotionManager.java"

    .line 10
    .line 11
    const-string v1, "Failed to get promo UI display info"

    .line 12
    .line 13
    const-string v2, "com/google/android/apps/inputmethod/libs/genaivoice/smartedit/PromotionManager$PromoCandidateListener$1"

    .line 14
    .line 15
    const-string v3, "onFailure"

    .line 16
    .line 17
    move-object v6, p1

    .line 18
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 19
    .line 20
    .line 21
    return-void
.end method

.method public final bridge synthetic b(Ljava/lang/Object;)V
    .locals 13

    .line 1
    check-cast p1, Ljava/lang/Boolean;

    .line 2
    .line 3
    sget-object v0, Lhgj;->a:Lxhg;

    .line 4
    .line 5
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    check-cast v0, Lxhd;

    .line 10
    .line 11
    const/16 v1, 0x80

    .line 12
    .line 13
    const-string v2, "PromotionManager.java"

    .line 14
    .line 15
    const-string v3, "com/google/android/apps/inputmethod/libs/genaivoice/smartedit/PromotionManager$PromoCandidateListener$1"

    .line 16
    .line 17
    const-string v4, "onSuccess"

    .line 18
    .line 19
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    check-cast v0, Lxhd;

    .line 24
    .line 25
    const-string v1, "shouldShowPromoUi: %b"

    .line 26
    .line 27
    invoke-interface {v0, v1, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 28
    .line 29
    .line 30
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 31
    .line 32
    .line 33
    move-result p1

    .line 34
    if-eqz p1, :cond_7

    .line 35
    .line 36
    iget-object p1, p0, Lhgi;->c:Lacjv;

    .line 37
    .line 38
    iget-object p1, p1, Lacjv;->a:Ljava/lang/Object;

    .line 39
    .line 40
    check-cast p1, Lhgj;

    .line 41
    .line 42
    iget-object v0, p1, Lhgj;->f:Lhfm;

    .line 43
    .line 44
    if-eqz v0, :cond_7

    .line 45
    .line 46
    iget-object v1, p1, Lhgj;->e:Lhgh;

    .line 47
    .line 48
    iget-object v0, p1, Lhgj;->d:Lhgf;

    .line 49
    .line 50
    iget-object v2, p0, Lhgi;->a:Lhgc;

    .line 51
    .line 52
    iget p0, p0, Lhgi;->b:I

    .line 53
    .line 54
    iget-object v4, p1, Lhgj;->f:Lhfm;

    .line 55
    .line 56
    sget-object p1, Lovx;->B:Lomh;

    .line 57
    .line 58
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 59
    .line 60
    .line 61
    move-result-object v3

    .line 62
    check-cast v3, Ljava/lang/Long;

    .line 63
    .line 64
    invoke-virtual {v3}, Ljava/lang/Long;->longValue()J

    .line 65
    .line 66
    .line 67
    move-result-wide v5

    .line 68
    const-wide/16 v7, 0x1

    .line 69
    .line 70
    cmp-long v3, v5, v7

    .line 71
    .line 72
    const-string v5, "PromoUiManager.java"

    .line 73
    .line 74
    const-string v6, "com/google/android/apps/inputmethod/libs/genaivoice/smartedit/PromoUiManager"

    .line 75
    .line 76
    if-eqz v3, :cond_5

    .line 77
    .line 78
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 79
    .line 80
    .line 81
    move-result-object v3

    .line 82
    check-cast v3, Ljava/lang/Long;

    .line 83
    .line 84
    invoke-virtual {v3}, Ljava/lang/Long;->longValue()J

    .line 85
    .line 86
    .line 87
    move-result-wide v7

    .line 88
    const-wide/16 v9, 0x3

    .line 89
    .line 90
    cmp-long v3, v7, v9

    .line 91
    .line 92
    const/4 v7, 0x4

    .line 93
    if-nez v3, :cond_0

    .line 94
    .line 95
    if-eq p0, v7, :cond_5

    .line 96
    .line 97
    const/4 p0, 0x3

    .line 98
    :cond_0
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 99
    .line 100
    .line 101
    move-result-object v3

    .line 102
    check-cast v3, Ljava/lang/Long;

    .line 103
    .line 104
    invoke-virtual {v3}, Ljava/lang/Long;->longValue()J

    .line 105
    .line 106
    .line 107
    move-result-wide v3

    .line 108
    const-wide/16 v11, 0x2

    .line 109
    .line 110
    cmp-long v3, v3, v11

    .line 111
    .line 112
    const-string v4, "showPromoUi"

    .line 113
    .line 114
    if-eqz v3, :cond_2

    .line 115
    .line 116
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 117
    .line 118
    .line 119
    move-result-object p1

    .line 120
    check-cast p1, Ljava/lang/Long;

    .line 121
    .line 122
    invoke-virtual {p1}, Ljava/lang/Long;->longValue()J

    .line 123
    .line 124
    .line 125
    move-result-wide v11

    .line 126
    cmp-long p1, v11, v9

    .line 127
    .line 128
    if-nez p1, :cond_1

    .line 129
    .line 130
    if-ne p0, v7, :cond_2

    .line 131
    .line 132
    :cond_1
    sget-object p0, Lhgh;->a:Lxhg;

    .line 133
    .line 134
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 135
    .line 136
    .line 137
    move-result-object p0

    .line 138
    check-cast p0, Lxhd;

    .line 139
    .line 140
    const/16 p1, 0x8b

    .line 141
    .line 142
    invoke-interface {p0, v6, v4, p1, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 143
    .line 144
    .line 145
    move-result-object p0

    .line 146
    check-cast p0, Lxhd;

    .line 147
    .line 148
    const-string p1, "Undefined promo UI mode"

    .line 149
    .line 150
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 151
    .line 152
    .line 153
    return-void

    .line 154
    :cond_2
    invoke-static {v2}, Lgqi;->E(Lhgc;)I

    .line 155
    .line 156
    .line 157
    move-result p0

    .line 158
    const/4 p1, 0x2

    .line 159
    if-ne p0, p1, :cond_3

    .line 160
    .line 161
    invoke-static {v2}, Lgqi;->D(Lhgc;)I

    .line 162
    .line 163
    .line 164
    move-result p0

    .line 165
    if-ne p0, p1, :cond_3

    .line 166
    .line 167
    sget-object p0, Lhgh;->a:Lxhg;

    .line 168
    .line 169
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 170
    .line 171
    .line 172
    move-result-object p0

    .line 173
    check-cast p0, Lxhd;

    .line 174
    .line 175
    const/16 p1, 0x87

    .line 176
    .line 177
    invoke-interface {p0, v6, v4, p1, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 178
    .line 179
    .line 180
    move-result-object p0

    .line 181
    check-cast p0, Lxhd;

    .line 182
    .line 183
    invoke-virtual {v2}, Lhgc;->a()I

    .line 184
    .line 185
    .line 186
    move-result p1

    .line 187
    const-string v0, "Unsupported command in suggestion bar: %d"

    .line 188
    .line 189
    invoke-interface {p0, v0, p1}, Lxhd;->u(Ljava/lang/String;I)V

    .line 190
    .line 191
    .line 192
    return-void

    .line 193
    :cond_3
    new-instance p0, Labs;

    .line 194
    .line 195
    const/16 p1, 0xc

    .line 196
    .line 197
    invoke-direct {p0, v2, p1}, Labs;-><init>(Ljava/lang/Object;I)V

    .line 198
    .line 199
    .line 200
    invoke-static {p0}, Lipw;->c(Ljava/util/function/Function;)V

    .line 201
    .line 202
    .line 203
    invoke-static {v2}, Lgqi;->C(Lhgc;)Lhfz;

    .line 204
    .line 205
    .line 206
    move-result-object p0

    .line 207
    invoke-virtual {v0, p0}, Lhgf;->b(Lhfz;)V

    .line 208
    .line 209
    .line 210
    invoke-static {p0}, Lhgh;->a(Lhfz;)Z

    .line 211
    .line 212
    .line 213
    move-result p1

    .line 214
    const/4 v0, 0x0

    .line 215
    const/4 v2, 0x1

    .line 216
    if-eqz p1, :cond_4

    .line 217
    .line 218
    iget-object p1, v1, Lhgh;->g:Lqhw;

    .line 219
    .line 220
    sget-object v1, Lisb;->f:Lisb;

    .line 221
    .line 222
    new-array v2, v2, [Ljava/lang/Object;

    .line 223
    .line 224
    aput-object p0, v2, v0

    .line 225
    .line 226
    invoke-interface {p1, v1, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 227
    .line 228
    .line 229
    return-void

    .line 230
    :cond_4
    iget-object p1, v1, Lhgh;->g:Lqhw;

    .line 231
    .line 232
    sget-object v1, Lisg;->m:Lisg;

    .line 233
    .line 234
    new-array v2, v2, [Ljava/lang/Object;

    .line 235
    .line 236
    aput-object p0, v2, v0

    .line 237
    .line 238
    invoke-interface {p1, v1, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 239
    .line 240
    .line 241
    return-void

    .line 242
    :cond_5
    iget-object p0, v1, Lhgh;->e:Landroid/content/Context;

    .line 243
    .line 244
    invoke-virtual {v2}, Lhgc;->ordinal()I

    .line 245
    .line 246
    .line 247
    move-result p1

    .line 248
    packed-switch p1, :pswitch_data_0

    .line 249
    .line 250
    .line 251
    const-string p0, ""

    .line 252
    .line 253
    goto/16 :goto_0

    .line 254
    .line 255
    :pswitch_0
    const p1, 0x7f1416dc

    .line 256
    .line 257
    .line 258
    invoke-virtual {p0, p1}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 259
    .line 260
    .line 261
    move-result-object p0

    .line 262
    goto :goto_0

    .line 263
    :pswitch_1
    const p1, 0x7f1416d7

    .line 264
    .line 265
    .line 266
    invoke-virtual {p0, p1}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 267
    .line 268
    .line 269
    move-result-object p0

    .line 270
    goto :goto_0

    .line 271
    :pswitch_2
    const p1, 0x7f1416d8

    .line 272
    .line 273
    .line 274
    invoke-virtual {p0, p1}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 275
    .line 276
    .line 277
    move-result-object p0

    .line 278
    goto :goto_0

    .line 279
    :pswitch_3
    const p1, 0x7f1416d6

    .line 280
    .line 281
    .line 282
    invoke-virtual {p0, p1}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 283
    .line 284
    .line 285
    move-result-object p0

    .line 286
    goto :goto_0

    .line 287
    :pswitch_4
    const p1, 0x7f1416d9

    .line 288
    .line 289
    .line 290
    invoke-virtual {p0, p1}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 291
    .line 292
    .line 293
    move-result-object p0

    .line 294
    goto :goto_0

    .line 295
    :pswitch_5
    const p1, 0x7f1416db

    .line 296
    .line 297
    .line 298
    invoke-virtual {p0, p1}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 299
    .line 300
    .line 301
    move-result-object p0

    .line 302
    goto :goto_0

    .line 303
    :pswitch_6
    const p1, 0x7f1416da

    .line 304
    .line 305
    .line 306
    invoke-virtual {p0, p1}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 307
    .line 308
    .line 309
    move-result-object p0

    .line 310
    goto :goto_0

    .line 311
    :pswitch_7
    const p1, 0x7f140d5d

    .line 312
    .line 313
    .line 314
    invoke-virtual {p0, p1}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 315
    .line 316
    .line 317
    move-result-object p0

    .line 318
    goto :goto_0

    .line 319
    :pswitch_8
    const p1, 0x7f140d59

    .line 320
    .line 321
    .line 322
    invoke-virtual {p0, p1}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 323
    .line 324
    .line 325
    move-result-object p0

    .line 326
    goto :goto_0

    .line 327
    :pswitch_9
    const p1, 0x7f140d5c

    .line 328
    .line 329
    .line 330
    invoke-virtual {p0, p1}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 331
    .line 332
    .line 333
    move-result-object p0

    .line 334
    goto :goto_0

    .line 335
    :pswitch_a
    const p1, 0x7f140d5b

    .line 336
    .line 337
    .line 338
    invoke-virtual {p0, p1}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 339
    .line 340
    .line 341
    move-result-object p0

    .line 342
    goto :goto_0

    .line 343
    :pswitch_b
    const p1, 0x7f140d5e

    .line 344
    .line 345
    .line 346
    invoke-virtual {p0, p1}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 347
    .line 348
    .line 349
    move-result-object p0

    .line 350
    goto :goto_0

    .line 351
    :pswitch_c
    const p1, 0x7f140d5a

    .line 352
    .line 353
    .line 354
    invoke-virtual {p0, p1}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 355
    .line 356
    .line 357
    move-result-object p0

    .line 358
    :goto_0
    invoke-static {v2}, Lgqi;->C(Lhgc;)Lhfz;

    .line 359
    .line 360
    .line 361
    move-result-object v3

    .line 362
    invoke-virtual {p0}, Ljava/lang/String;->isEmpty()Z

    .line 363
    .line 364
    .line 365
    move-result p1

    .line 366
    if-eqz p1, :cond_6

    .line 367
    .line 368
    sget-object p0, Lhgh;->a:Lxhg;

    .line 369
    .line 370
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 371
    .line 372
    .line 373
    move-result-object p0

    .line 374
    check-cast p0, Lxhd;

    .line 375
    .line 376
    const-string p1, "showPromoBanner"

    .line 377
    .line 378
    const/16 v0, 0xad

    .line 379
    .line 380
    invoke-interface {p0, v6, p1, v0, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 381
    .line 382
    .line 383
    move-result-object p0

    .line 384
    check-cast p0, Lxhd;

    .line 385
    .line 386
    const-string p1, "The voice command is empty."

    .line 387
    .line 388
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 389
    .line 390
    .line 391
    goto :goto_1

    .line 392
    :cond_6
    invoke-virtual {v0, v3}, Lhgf;->b(Lhfz;)V

    .line 393
    .line 394
    .line 395
    new-instance v0, Lhpa;

    .line 396
    .line 397
    const/4 v5, 0x1

    .line 398
    move-object v2, p0

    .line 399
    invoke-direct/range {v0 .. v5}, Lhpa;-><init>(Lhgh;Ljava/lang/String;Lhfz;Lhfm;I)V

    .line 400
    .line 401
    .line 402
    invoke-interface {v0}, Ljava/lang/Runnable;->run()V

    .line 403
    .line 404
    .line 405
    :cond_7
    :goto_1
    return-void

    .line 406
    nop

    .line 407
    :pswitch_data_0
    .packed-switch 0x1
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
