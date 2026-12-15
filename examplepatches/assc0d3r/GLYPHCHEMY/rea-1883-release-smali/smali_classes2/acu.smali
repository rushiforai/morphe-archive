.class public final Lacu;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ladhe;


# instance fields
.field private final synthetic $cid:I

.field final synthetic a:Ljava/lang/Object;

.field final synthetic b:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p3, p0, Lacu;->$cid:I

    .line 2
    .line 3
    iput-object p1, p0, Lacu;->a:Ljava/lang/Object;

    .line 4
    .line 5
    iput-object p2, p0, Lacu;->b:Ljava/lang/Object;

    .line 6
    .line 7
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 8
    .line 9
    .line 10
    return-void
.end method

.method public constructor <init>(Ljbw;Ljdj;I)V
    .locals 0

    .line 11
    iput p3, p0, Lacu;->$cid:I

    iput-object p1, p0, Lacu;->b:Ljava/lang/Object;

    iput-object p2, p0, Lacu;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public final synthetic a(Ljava/lang/Object;Lacvx;)Ljava/lang/Object;
    .locals 6

    .line 1
    iget p2, p0, Lacu;->$cid:I

    .line 2
    .line 3
    const/4 v0, 0x3

    .line 4
    const/4 v1, 0x2

    .line 5
    const/4 v2, 0x1

    .line 6
    const/4 v3, 0x0

    .line 7
    if-eqz p2, :cond_7

    .line 8
    .line 9
    if-eq p2, v2, :cond_5

    .line 10
    .line 11
    check-cast p1, Ljdg;

    .line 12
    .line 13
    sget p2, Ljdj;->x:I

    .line 14
    .line 15
    invoke-virtual {p1}, Ljdg;->ordinal()I

    .line 16
    .line 17
    .line 18
    move-result p2

    .line 19
    const/16 v4, 0x8

    .line 20
    .line 21
    const/high16 v5, 0x3f800000    # 1.0f

    .line 22
    .line 23
    if-eqz p2, :cond_3

    .line 24
    .line 25
    if-eq p2, v2, :cond_3

    .line 26
    .line 27
    if-eq p2, v1, :cond_2

    .line 28
    .line 29
    if-eq p2, v0, :cond_1

    .line 30
    .line 31
    const/4 p1, 0x4

    .line 32
    if-ne p2, p1, :cond_0

    .line 33
    .line 34
    iget-object p0, p0, Lacu;->a:Ljava/lang/Object;

    .line 35
    .line 36
    check-cast p0, Ljdj;

    .line 37
    .line 38
    iget-object p1, p0, Ljdj;->a:Landroid/view/View;

    .line 39
    .line 40
    const p2, 0x3e4ccccd    # 0.2f

    .line 41
    .line 42
    .line 43
    invoke-virtual {p1, p2}, Landroid/view/View;->setAlpha(F)V

    .line 44
    .line 45
    .line 46
    invoke-virtual {p0, v3, v3}, Ljdj;->H(ZZ)V

    .line 47
    .line 48
    .line 49
    invoke-virtual {p1, v3}, Landroid/view/View;->setSelected(Z)V

    .line 50
    .line 51
    .line 52
    iget-object p1, p0, Ljdj;->v:Landroid/widget/ImageView;

    .line 53
    .line 54
    invoke-virtual {p1, v3}, Landroid/widget/ImageView;->setSelected(Z)V

    .line 55
    .line 56
    .line 57
    iget-object p0, p0, Ljdj;->w:Lcom/google/android/material/loadingindicator/LoadingIndicator;

    .line 58
    .line 59
    invoke-virtual {p0, v4}, Lcom/google/android/material/loadingindicator/LoadingIndicator;->setVisibility(I)V

    .line 60
    .line 61
    .line 62
    goto :goto_1

    .line 63
    :cond_0
    new-instance p0, Lacti;

    .line 64
    .line 65
    invoke-direct {p0}, Lacti;-><init>()V

    .line 66
    .line 67
    .line 68
    throw p0

    .line 69
    :cond_1
    iget-object p0, p0, Lacu;->a:Ljava/lang/Object;

    .line 70
    .line 71
    check-cast p0, Ljdj;

    .line 72
    .line 73
    iget-object p1, p0, Ljdj;->a:Landroid/view/View;

    .line 74
    .line 75
    invoke-virtual {p1, v5}, Landroid/view/View;->setAlpha(F)V

    .line 76
    .line 77
    .line 78
    invoke-virtual {p0, v3, v3}, Ljdj;->H(ZZ)V

    .line 79
    .line 80
    .line 81
    invoke-virtual {p1, v3}, Landroid/view/View;->setSelected(Z)V

    .line 82
    .line 83
    .line 84
    iget-object p1, p0, Ljdj;->v:Landroid/widget/ImageView;

    .line 85
    .line 86
    invoke-virtual {p1, v2}, Landroid/widget/ImageView;->setSelected(Z)V

    .line 87
    .line 88
    .line 89
    iget-object p0, p0, Ljdj;->w:Lcom/google/android/material/loadingindicator/LoadingIndicator;

    .line 90
    .line 91
    invoke-virtual {p0, v3}, Lcom/google/android/material/loadingindicator/LoadingIndicator;->setVisibility(I)V

    .line 92
    .line 93
    .line 94
    goto :goto_1

    .line 95
    :cond_2
    iget-object p0, p0, Lacu;->a:Ljava/lang/Object;

    .line 96
    .line 97
    check-cast p0, Ljdj;

    .line 98
    .line 99
    iget-object p1, p0, Ljdj;->a:Landroid/view/View;

    .line 100
    .line 101
    invoke-virtual {p1, v5}, Landroid/view/View;->setAlpha(F)V

    .line 102
    .line 103
    .line 104
    invoke-virtual {p0, v2, v3}, Ljdj;->H(ZZ)V

    .line 105
    .line 106
    .line 107
    invoke-virtual {p1, v2}, Landroid/view/View;->setSelected(Z)V

    .line 108
    .line 109
    .line 110
    iget-object p1, p0, Ljdj;->v:Landroid/widget/ImageView;

    .line 111
    .line 112
    invoke-virtual {p1, v2}, Landroid/widget/ImageView;->setSelected(Z)V

    .line 113
    .line 114
    .line 115
    iget-object p0, p0, Ljdj;->w:Lcom/google/android/material/loadingindicator/LoadingIndicator;

    .line 116
    .line 117
    invoke-virtual {p0, v4}, Lcom/google/android/material/loadingindicator/LoadingIndicator;->setVisibility(I)V

    .line 118
    .line 119
    .line 120
    goto :goto_1

    .line 121
    :cond_3
    iget-object p0, p0, Lacu;->a:Ljava/lang/Object;

    .line 122
    .line 123
    check-cast p0, Ljdj;

    .line 124
    .line 125
    iget-object p2, p0, Ljdj;->a:Landroid/view/View;

    .line 126
    .line 127
    invoke-virtual {p2, v5}, Landroid/view/View;->setAlpha(F)V

    .line 128
    .line 129
    .line 130
    sget-object v0, Ljdg;->a:Ljdg;

    .line 131
    .line 132
    if-ne p1, v0, :cond_4

    .line 133
    .line 134
    move p1, v2

    .line 135
    goto :goto_0

    .line 136
    :cond_4
    move p1, v3

    .line 137
    :goto_0
    invoke-virtual {p0, v2, p1}, Ljdj;->H(ZZ)V

    .line 138
    .line 139
    .line 140
    invoke-virtual {p2, v3}, Landroid/view/View;->setSelected(Z)V

    .line 141
    .line 142
    .line 143
    iget-object p1, p0, Ljdj;->v:Landroid/widget/ImageView;

    .line 144
    .line 145
    invoke-virtual {p1, v3}, Landroid/widget/ImageView;->setSelected(Z)V

    .line 146
    .line 147
    .line 148
    iget-object p0, p0, Ljdj;->w:Lcom/google/android/material/loadingindicator/LoadingIndicator;

    .line 149
    .line 150
    invoke-virtual {p0, v4}, Lcom/google/android/material/loadingindicator/LoadingIndicator;->setVisibility(I)V

    .line 151
    .line 152
    .line 153
    :goto_1
    sget-object p0, Lactx;->a:Lactx;

    .line 154
    .line 155
    return-object p0

    .line 156
    :cond_5
    check-cast p1, Laju;

    .line 157
    .line 158
    iget-object p1, p1, Laju;->a:Ljava/lang/String;

    .line 159
    .line 160
    iget-object p2, p0, Lacu;->a:Ljava/lang/Object;

    .line 161
    .line 162
    invoke-static {p1, p2}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 163
    .line 164
    .line 165
    move-result p1

    .line 166
    if-eqz p1, :cond_6

    .line 167
    .line 168
    iget-object p0, p0, Lacu;->b:Ljava/lang/Object;

    .line 169
    .line 170
    check-cast p0, Lacr;

    .line 171
    .line 172
    iget-object p0, p0, Lacr;->a:Ljava/util/concurrent/CopyOnWriteArrayList;

    .line 173
    .line 174
    invoke-virtual {p0}, Ljava/util/concurrent/CopyOnWriteArrayList;->iterator()Ljava/util/Iterator;

    .line 175
    .line 176
    .line 177
    move-result-object p0

    .line 178
    const-string p1, "iterator(...)"

    .line 179
    .line 180
    invoke-static {p0, p1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 181
    .line 182
    .line 183
    :goto_2
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 184
    .line 185
    .line 186
    move-result p1

    .line 187
    if-eqz p1, :cond_6

    .line 188
    .line 189
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 190
    .line 191
    .line 192
    move-result-object p1

    .line 193
    check-cast p1, Ladby;

    .line 194
    .line 195
    sget-object p2, Lactx;->a:Lactx;

    .line 196
    .line 197
    invoke-virtual {p1, p2}, Ladef;->S(Ljava/lang/Object;)Z

    .line 198
    .line 199
    .line 200
    goto :goto_2

    .line 201
    :cond_6
    sget-object p0, Lactx;->a:Lactx;

    .line 202
    .line 203
    return-object p0

    .line 204
    :cond_7
    check-cast p1, Lagq;

    .line 205
    .line 206
    instance-of p2, p1, Laeo;

    .line 207
    .line 208
    const/4 v4, 0x6

    .line 209
    if-eqz p2, :cond_9

    .line 210
    .line 211
    iget-object p0, p0, Lacu;->a:Ljava/lang/Object;

    .line 212
    .line 213
    check-cast p0, Lacyx;

    .line 214
    .line 215
    iget-object p0, p0, Lacyx;->a:Ljava/lang/Object;

    .line 216
    .line 217
    check-cast p0, Laff;

    .line 218
    .line 219
    check-cast p1, Laeo;

    .line 220
    .line 221
    iget-object p1, p1, Laeo;->a:Laek;

    .line 222
    .line 223
    iget-object p2, p0, Laff;->b:Ljava/lang/Object;

    .line 224
    .line 225
    monitor-enter p2

    .line 226
    :try_start_0
    iget v1, p0, Laff;->e:I

    .line 227
    .line 228
    const/4 v2, 0x5

    .line 229
    if-eq v1, v2, :cond_8

    .line 230
    .line 231
    if-eq v1, v4, :cond_8

    .line 232
    .line 233
    iput-object p1, p0, Laff;->c:Laek;

    .line 234
    .line 235
    iget-object p1, p0, Laff;->a:Ladci;

    .line 236
    .line 237
    new-instance v1, Lpi;

    .line 238
    .line 239
    const/16 v2, 0x10

    .line 240
    .line 241
    const/4 v4, 0x0

    .line 242
    invoke-direct {v1, p0, v4, v2}, Lpi;-><init>(Laff;Lacvx;I)V

    .line 243
    .line 244
    .line 245
    invoke-static {p1, v4, v3, v1, v0}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 246
    .line 247
    .line 248
    :cond_8
    monitor-exit p2

    .line 249
    goto/16 :goto_5

    .line 250
    .line 251
    :catchall_0
    move-exception p0

    .line 252
    monitor-exit p2

    .line 253
    throw p0

    .line 254
    :cond_9
    instance-of p2, p1, Laen;

    .line 255
    .line 256
    if-eqz p2, :cond_a

    .line 257
    .line 258
    iget-object p0, p0, Lacu;->a:Ljava/lang/Object;

    .line 259
    .line 260
    check-cast p0, Lacyx;

    .line 261
    .line 262
    iget-object p0, p0, Lacyx;->a:Ljava/lang/Object;

    .line 263
    .line 264
    check-cast p0, Laff;

    .line 265
    .line 266
    invoke-virtual {p0}, Laff;->n()V

    .line 267
    .line 268
    .line 269
    goto/16 :goto_5

    .line 270
    .line 271
    :cond_a
    instance-of p2, p1, Laem;

    .line 272
    .line 273
    if-eqz p2, :cond_f

    .line 274
    .line 275
    iget-object p2, p0, Lacu;->a:Ljava/lang/Object;

    .line 276
    .line 277
    check-cast p2, Lacyx;

    .line 278
    .line 279
    iget-object p2, p2, Lacyx;->a:Ljava/lang/Object;

    .line 280
    .line 281
    check-cast p2, Laff;

    .line 282
    .line 283
    invoke-virtual {p2}, Laff;->n()V

    .line 284
    .line 285
    .line 286
    iget-object p0, p0, Lacu;->b:Ljava/lang/Object;

    .line 287
    .line 288
    check-cast p1, Laem;

    .line 289
    .line 290
    move-object p2, p0

    .line 291
    check-cast p2, Lacv;

    .line 292
    .line 293
    iget-object p2, p2, Lacv;->c:Ljava/lang/Object;

    .line 294
    .line 295
    monitor-enter p2

    .line 296
    :try_start_1
    move-object v0, p0

    .line 297
    check-cast v0, Lacv;

    .line 298
    .line 299
    invoke-virtual {v0}, Lacv;->i()Z

    .line 300
    .line 301
    .line 302
    move-result v0

    .line 303
    if-nez v0, :cond_e

    .line 304
    .line 305
    iget-object p1, p1, Laem;->a:Lza;

    .line 306
    .line 307
    if-eqz p1, :cond_c

    .line 308
    .line 309
    move-object v0, p0

    .line 310
    check-cast v0, Lacv;

    .line 311
    .line 312
    iput-object p1, v0, Lacv;->e:Lza;

    .line 313
    .line 314
    iget p1, p1, Lza;->a:I

    .line 315
    .line 316
    invoke-static {p1, v4}, Lrfl;->T(II)Z

    .line 317
    .line 318
    .line 319
    move-result v0

    .line 320
    if-nez v0, :cond_b

    .line 321
    .line 322
    invoke-static {p1, v2}, Lrfl;->T(II)Z

    .line 323
    .line 324
    .line 325
    move-result v0

    .line 326
    if-nez v0, :cond_b

    .line 327
    .line 328
    invoke-static {p1, v1}, Lrfl;->T(II)Z

    .line 329
    .line 330
    .line 331
    move-result v0

    .line 332
    if-nez v0, :cond_b

    .line 333
    .line 334
    sget-object v0, Lys;->a:Lys;

    .line 335
    .line 336
    move-object v1, p0

    .line 337
    check-cast v1, Lacv;

    .line 338
    .line 339
    iput-object v0, v1, Lacv;->l:Ljz;

    .line 340
    .line 341
    invoke-static {p1}, Lza;->a(I)Ljava/lang/String;

    .line 342
    .line 343
    .line 344
    invoke-static {p0}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 345
    .line 346
    .line 347
    goto :goto_3

    .line 348
    :cond_b
    sget-object p1, Lyr;->a:Lyr;

    .line 349
    .line 350
    move-object v0, p0

    .line 351
    check-cast v0, Lacv;

    .line 352
    .line 353
    iput-object p1, v0, Lacv;->l:Ljz;

    .line 354
    .line 355
    invoke-static {p0}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 356
    .line 357
    .line 358
    goto :goto_3

    .line 359
    :cond_c
    sget-object p1, Lyu;->a:Lyu;

    .line 360
    .line 361
    move-object v0, p0

    .line 362
    check-cast v0, Lacv;

    .line 363
    .line 364
    iput-object p1, v0, Lacv;->l:Ljz;

    .line 365
    .line 366
    :goto_3
    move-object p1, p0

    .line 367
    check-cast p1, Lacv;

    .line 368
    .line 369
    iget-object p1, p1, Lacv;->h:Laii;

    .line 370
    .line 371
    iget-object v0, p1, Laii;->c:Ljava/lang/Object;

    .line 372
    .line 373
    monitor-enter v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_2

    .line 374
    :try_start_2
    iput-boolean v3, p1, Laii;->f:Z

    .line 375
    .line 376
    iget-object p1, p1, Laii;->e:Ljava/util/Map;

    .line 377
    .line 378
    invoke-interface {p1}, Ljava/util/Map;->values()Ljava/util/Collection;

    .line 379
    .line 380
    .line 381
    move-result-object v1

    .line 382
    invoke-static {v1}, Lzws;->bd(Ljava/lang/Iterable;)Ljava/util/List;

    .line 383
    .line 384
    .line 385
    move-result-object v1

    .line 386
    invoke-interface {p1}, Ljava/util/Map;->clear()V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 387
    .line 388
    .line 389
    :try_start_3
    monitor-exit v0

    .line 390
    invoke-interface {v1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 391
    .line 392
    .line 393
    move-result-object p1

    .line 394
    :goto_4
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 395
    .line 396
    .line 397
    move-result v0

    .line 398
    if-eqz v0, :cond_d

    .line 399
    .line 400
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 401
    .line 402
    .line 403
    move-result-object v0

    .line 404
    check-cast v0, Ljava/lang/AutoCloseable;

    .line 405
    .line 406
    invoke-static {v0}, Laakf;->s(Ljava/lang/Object;)V

    .line 407
    .line 408
    .line 409
    goto :goto_4

    .line 410
    :cond_d
    check-cast p0, Lacv;

    .line 411
    .line 412
    invoke-virtual {p0}, Lacv;->h()V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_2

    .line 413
    .line 414
    .line 415
    :cond_e
    monitor-exit p2

    .line 416
    goto :goto_5

    .line 417
    :catchall_1
    move-exception p0

    .line 418
    :try_start_4
    monitor-exit v0

    .line 419
    throw p0
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_2

    .line 420
    :catchall_2
    move-exception p0

    .line 421
    monitor-exit p2

    .line 422
    throw p0

    .line 423
    :cond_f
    :goto_5
    sget-object p0, Lactx;->a:Lactx;

    .line 424
    .line 425
    return-object p0
.end method
