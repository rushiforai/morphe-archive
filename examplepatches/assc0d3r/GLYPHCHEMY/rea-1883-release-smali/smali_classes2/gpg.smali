.class public final synthetic Lgpg;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/view/View$OnClickListener;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:I

.field public final synthetic b:Ljava/lang/Object;

.field public final synthetic c:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;ILjava/lang/Object;I)V
    .locals 0

    .line 1
    iput p4, p0, Lgpg;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lgpg;->b:Ljava/lang/Object;

    .line 7
    .line 8
    iput p2, p0, Lgpg;->a:I

    .line 9
    .line 10
    iput-object p3, p0, Lgpg;->c:Ljava/lang/Object;

    .line 11
    .line 12
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;II)V
    .locals 0

    .line 13
    iput p4, p0, Lgpg;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lgpg;->b:Ljava/lang/Object;

    iput-object p2, p0, Lgpg;->c:Ljava/lang/Object;

    iput p3, p0, Lgpg;->a:I

    return-void
.end method

.method public synthetic constructor <init>(Ljnd;Lozf;II)V
    .locals 0

    .line 14
    iput p4, p0, Lgpg;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lgpg;->c:Ljava/lang/Object;

    iput-object p2, p0, Lgpg;->b:Ljava/lang/Object;

    iput p3, p0, Lgpg;->a:I

    return-void
.end method

.method public synthetic constructor <init>(Lkot;ILjava/util/Map$Entry;I)V
    .locals 0

    .line 15
    iput p4, p0, Lgpg;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lgpg;->c:Ljava/lang/Object;

    iput p2, p0, Lgpg;->a:I

    iput-object p3, p0, Lgpg;->b:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final onClick(Landroid/view/View;)V
    .locals 7

    .line 1
    iget p1, p0, Lgpg;->$cid:I

    .line 2
    .line 3
    const/16 v0, 0x8

    .line 4
    .line 5
    const-wide/16 v1, 0xfa

    .line 6
    .line 7
    const/4 v3, 0x1

    .line 8
    packed-switch p1, :pswitch_data_0

    .line 9
    .line 10
    .line 11
    iget-object p1, p0, Lgpg;->c:Ljava/lang/Object;

    .line 12
    .line 13
    check-cast p1, Landroid/view/ViewGroup;

    .line 14
    .line 15
    invoke-static {p1}, Lvsq;->c(Landroid/view/ViewGroup;)V

    .line 16
    .line 17
    .line 18
    new-instance p1, Landroid/os/Handler;

    .line 19
    .line 20
    invoke-direct {p1}, Landroid/os/Handler;-><init>()V

    .line 21
    .line 22
    .line 23
    iget v0, p0, Lgpg;->a:I

    .line 24
    .line 25
    new-instance v3, Lncs;

    .line 26
    .line 27
    iget-object p0, p0, Lgpg;->b:Ljava/lang/Object;

    .line 28
    .line 29
    const/16 v4, 0xe

    .line 30
    .line 31
    invoke-direct {v3, p0, v0, v4}, Lncs;-><init>(Ljava/lang/Object;II)V

    .line 32
    .line 33
    .line 34
    invoke-virtual {p1, v3, v1, v2}, Landroid/os/Handler;->postDelayed(Ljava/lang/Runnable;J)Z

    .line 35
    .line 36
    .line 37
    return-void

    .line 38
    :pswitch_0
    iget-object p1, p0, Lgpg;->c:Ljava/lang/Object;

    .line 39
    .line 40
    check-cast p1, Landroid/view/ViewGroup;

    .line 41
    .line 42
    invoke-static {p1}, Lvsq;->c(Landroid/view/ViewGroup;)V

    .line 43
    .line 44
    .line 45
    new-instance p1, Landroid/os/Handler;

    .line 46
    .line 47
    invoke-direct {p1}, Landroid/os/Handler;-><init>()V

    .line 48
    .line 49
    .line 50
    iget v0, p0, Lgpg;->a:I

    .line 51
    .line 52
    new-instance v3, Lncs;

    .line 53
    .line 54
    iget-object p0, p0, Lgpg;->b:Ljava/lang/Object;

    .line 55
    .line 56
    const/16 v4, 0x10

    .line 57
    .line 58
    invoke-direct {v3, p0, v0, v4}, Lncs;-><init>(Ljava/lang/Object;II)V

    .line 59
    .line 60
    .line 61
    invoke-virtual {p1, v3, v1, v2}, Landroid/os/Handler;->postDelayed(Ljava/lang/Runnable;J)Z

    .line 62
    .line 63
    .line 64
    return-void

    .line 65
    :pswitch_1
    iget-object p1, p0, Lgpg;->c:Ljava/lang/Object;

    .line 66
    .line 67
    check-cast p1, Landroid/view/ViewGroup;

    .line 68
    .line 69
    invoke-static {p1}, Lvsq;->c(Landroid/view/ViewGroup;)V

    .line 70
    .line 71
    .line 72
    new-instance p1, Landroid/os/Handler;

    .line 73
    .line 74
    invoke-direct {p1}, Landroid/os/Handler;-><init>()V

    .line 75
    .line 76
    .line 77
    iget v0, p0, Lgpg;->a:I

    .line 78
    .line 79
    new-instance v3, Lncs;

    .line 80
    .line 81
    iget-object p0, p0, Lgpg;->b:Ljava/lang/Object;

    .line 82
    .line 83
    const/16 v4, 0xf

    .line 84
    .line 85
    invoke-direct {v3, p0, v0, v4}, Lncs;-><init>(Ljava/lang/Object;II)V

    .line 86
    .line 87
    .line 88
    invoke-virtual {p1, v3, v1, v2}, Landroid/os/Handler;->postDelayed(Ljava/lang/Runnable;J)Z

    .line 89
    .line 90
    .line 91
    return-void

    .line 92
    :pswitch_2
    iget p1, p0, Lgpg;->a:I

    .line 93
    .line 94
    iget-object v0, p0, Lgpg;->b:Ljava/lang/Object;

    .line 95
    .line 96
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 97
    .line 98
    .line 99
    move-result-object p1

    .line 100
    check-cast v0, Lnxh;

    .line 101
    .line 102
    iget-object v0, v0, Lnxh;->d:Lnxk;

    .line 103
    .line 104
    iget-object v0, v0, Lnxk;->z:Ljava/util/function/BiConsumer;

    .line 105
    .line 106
    iget-object p0, p0, Lgpg;->c:Ljava/lang/Object;

    .line 107
    .line 108
    invoke-static {v0, p0, p1}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/BiConsumer;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 109
    .line 110
    .line 111
    return-void

    .line 112
    :pswitch_3
    iget p1, p0, Lgpg;->a:I

    .line 113
    .line 114
    iget-object v0, p0, Lgpg;->b:Ljava/lang/Object;

    .line 115
    .line 116
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 117
    .line 118
    .line 119
    move-result-object p1

    .line 120
    check-cast v0, Lnxe;

    .line 121
    .line 122
    iget-object v0, v0, Lnxe;->s:Ljava/util/function/BiConsumer;

    .line 123
    .line 124
    iget-object p0, p0, Lgpg;->c:Ljava/lang/Object;

    .line 125
    .line 126
    invoke-static {v0, p0, p1}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/BiConsumer;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 127
    .line 128
    .line 129
    return-void

    .line 130
    :pswitch_4
    iget-object p1, p0, Lgpg;->b:Ljava/lang/Object;

    .line 131
    .line 132
    invoke-interface {p1}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 133
    .line 134
    .line 135
    move-result-object p1

    .line 136
    check-cast p1, Lwyx;

    .line 137
    .line 138
    iget v0, p0, Lgpg;->a:I

    .line 139
    .line 140
    iget-object p0, p0, Lgpg;->c:Ljava/lang/Object;

    .line 141
    .line 142
    check-cast p0, Lkot;

    .line 143
    .line 144
    invoke-virtual {p0, v0, p1}, Lkot;->j(ILwyx;)V

    .line 145
    .line 146
    .line 147
    return-void

    .line 148
    :pswitch_5
    iget p1, p0, Lgpg;->a:I

    .line 149
    .line 150
    iget-object v0, p0, Lgpg;->c:Ljava/lang/Object;

    .line 151
    .line 152
    iget-object p0, p0, Lgpg;->b:Ljava/lang/Object;

    .line 153
    .line 154
    check-cast p0, Lkot;

    .line 155
    .line 156
    check-cast v0, Landroid/view/View;

    .line 157
    .line 158
    invoke-virtual {p0, v0, p1}, Lkot;->i(Landroid/view/View;I)V

    .line 159
    .line 160
    .line 161
    return-void

    .line 162
    :pswitch_6
    iget-object p1, p0, Lgpg;->b:Ljava/lang/Object;

    .line 163
    .line 164
    move-object v1, p1

    .line 165
    check-cast v1, Ljvg;

    .line 166
    .line 167
    iget-boolean v2, v1, Ljvg;->v:Z

    .line 168
    .line 169
    xor-int/lit8 v4, v2, 0x1

    .line 170
    .line 171
    iput-boolean v4, v1, Ljvg;->v:Z

    .line 172
    .line 173
    const/4 v4, 0x0

    .line 174
    if-eq v3, v2, :cond_0

    .line 175
    .line 176
    move v0, v4

    .line 177
    :cond_0
    iget-object v2, v1, Ljvg;->u:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 178
    .line 179
    invoke-virtual {v2, v0}, Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;->setVisibility(I)V

    .line 180
    .line 181
    .line 182
    check-cast p1, Lrek;

    .line 183
    .line 184
    invoke-virtual {p1}, Lrek;->O()Z

    .line 185
    .line 186
    .line 187
    move-result v0

    .line 188
    if-eqz v0, :cond_1

    .line 189
    .line 190
    iget v0, p0, Lgpg;->a:I

    .line 191
    .line 192
    invoke-virtual {p1}, Lrek;->N()Lreh;

    .line 193
    .line 194
    .line 195
    move-result-object p1

    .line 196
    iget-boolean v2, v1, Ljvg;->v:Z

    .line 197
    .line 198
    invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 199
    .line 200
    .line 201
    move-result-object v2

    .line 202
    invoke-virtual {p1, v0, v2}, Lreh;->V(ILjava/lang/Object;)V

    .line 203
    .line 204
    .line 205
    :cond_1
    iget-object p0, p0, Lgpg;->c:Ljava/lang/Object;

    .line 206
    .line 207
    check-cast p0, Ljro;

    .line 208
    .line 209
    invoke-virtual {p0}, Ljro;->d()Lhbk;

    .line 210
    .line 211
    .line 212
    move-result-object p0

    .line 213
    iget-boolean p1, v1, Ljvg;->v:Z

    .line 214
    .line 215
    iget-object v0, v1, Ljvg;->s:Lqhw;

    .line 216
    .line 217
    sget-object v1, Lgyn;->i:Lgyn;

    .line 218
    .line 219
    sget-object v2, Lxqp;->a:Lxqp;

    .line 220
    .line 221
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 222
    .line 223
    .line 224
    move-result-object v2

    .line 225
    invoke-virtual {v2}, Laawz;->O()V

    .line 226
    .line 227
    .line 228
    iget-object v5, v2, Laawz;->b:Laaxe;

    .line 229
    .line 230
    check-cast v5, Lxqp;

    .line 231
    .line 232
    const/4 v6, 0x3

    .line 233
    iput v6, v5, Lxqp;->c:I

    .line 234
    .line 235
    iget v6, v5, Lxqp;->b:I

    .line 236
    .line 237
    or-int/2addr v6, v3

    .line 238
    iput v6, v5, Lxqp;->b:I

    .line 239
    .line 240
    sget-object v5, Lxqo;->v:Lxqo;

    .line 241
    .line 242
    invoke-virtual {v2}, Laawz;->O()V

    .line 243
    .line 244
    .line 245
    iget-object v6, v2, Laawz;->b:Laaxe;

    .line 246
    .line 247
    check-cast v6, Lxqp;

    .line 248
    .line 249
    iget v5, v5, Lxqo;->w:I

    .line 250
    .line 251
    iput v5, v6, Lxqp;->d:I

    .line 252
    .line 253
    iget v5, v6, Lxqp;->b:I

    .line 254
    .line 255
    or-int/lit8 v5, v5, 0x2

    .line 256
    .line 257
    iput v5, v6, Lxqp;->b:I

    .line 258
    .line 259
    sget-object v5, Lxqt;->a:Lxqt;

    .line 260
    .line 261
    invoke-virtual {v5}, Laaxe;->n()Laawz;

    .line 262
    .line 263
    .line 264
    move-result-object v5

    .line 265
    if-eq v3, p1, :cond_2

    .line 266
    .line 267
    const/4 p1, 0x7

    .line 268
    goto :goto_0

    .line 269
    :cond_2
    const/4 p1, 0x6

    .line 270
    :goto_0
    invoke-virtual {v5}, Laawz;->O()V

    .line 271
    .line 272
    .line 273
    iget-object v6, v5, Laawz;->b:Laaxe;

    .line 274
    .line 275
    check-cast v6, Lxqt;

    .line 276
    .line 277
    add-int/lit8 p1, p1, -0x1

    .line 278
    .line 279
    iput p1, v6, Lxqt;->d:I

    .line 280
    .line 281
    iget p1, v6, Lxqt;->b:I

    .line 282
    .line 283
    or-int/lit8 p1, p1, 0x2

    .line 284
    .line 285
    iput p1, v6, Lxqt;->b:I

    .line 286
    .line 287
    iget-object p0, p0, Lhbk;->b:Ljava/lang/String;

    .line 288
    .line 289
    invoke-virtual {v5}, Laawz;->O()V

    .line 290
    .line 291
    .line 292
    iget-object p1, v5, Laawz;->b:Laaxe;

    .line 293
    .line 294
    check-cast p1, Lxqt;

    .line 295
    .line 296
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 297
    .line 298
    .line 299
    iget v6, p1, Lxqt;->b:I

    .line 300
    .line 301
    or-int/2addr v6, v3

    .line 302
    iput v6, p1, Lxqt;->b:I

    .line 303
    .line 304
    iput-object p0, p1, Lxqt;->c:Ljava/lang/String;

    .line 305
    .line 306
    invoke-virtual {v5}, Laawz;->J()Laaxe;

    .line 307
    .line 308
    .line 309
    move-result-object p0

    .line 310
    check-cast p0, Lxqt;

    .line 311
    .line 312
    invoke-virtual {v2}, Laawz;->O()V

    .line 313
    .line 314
    .line 315
    iget-object p1, v2, Laawz;->b:Laaxe;

    .line 316
    .line 317
    check-cast p1, Lxqp;

    .line 318
    .line 319
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 320
    .line 321
    .line 322
    iput-object p0, p1, Lxqp;->k:Lxqt;

    .line 323
    .line 324
    iget p0, p1, Lxqp;->b:I

    .line 325
    .line 326
    or-int/lit16 p0, p0, 0x200

    .line 327
    .line 328
    iput p0, p1, Lxqp;->b:I

    .line 329
    .line 330
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 331
    .line 332
    .line 333
    move-result-object p0

    .line 334
    new-array p1, v3, [Ljava/lang/Object;

    .line 335
    .line 336
    aput-object p0, p1, v4

    .line 337
    .line 338
    invoke-interface {v0, v1, p1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 339
    .line 340
    .line 341
    goto :goto_1

    .line 342
    :pswitch_7
    iget-object p1, p0, Lgpg;->c:Ljava/lang/Object;

    .line 343
    .line 344
    check-cast p1, Ljro;

    .line 345
    .line 346
    invoke-virtual {p1}, Ljro;->d()Lhbk;

    .line 347
    .line 348
    .line 349
    move-result-object p1

    .line 350
    iget v0, p0, Lgpg;->a:I

    .line 351
    .line 352
    iget-object p0, p0, Lgpg;->b:Ljava/lang/Object;

    .line 353
    .line 354
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 355
    .line 356
    .line 357
    move-result-object v0

    .line 358
    check-cast p0, Ljvg;

    .line 359
    .line 360
    iget-object p0, p0, Ljvg;->t:Ljava/util/function/BiConsumer;

    .line 361
    .line 362
    invoke-static {p0, p1, v0}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/BiConsumer;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 363
    .line 364
    .line 365
    goto :goto_1

    .line 366
    :pswitch_8
    iget p1, p0, Lgpg;->a:I

    .line 367
    .line 368
    iget-object v0, p0, Lgpg;->b:Ljava/lang/Object;

    .line 369
    .line 370
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 371
    .line 372
    .line 373
    move-result-object p1

    .line 374
    check-cast v0, Ljuz;

    .line 375
    .line 376
    iget-object v0, v0, Ljuz;->B:Ljava/util/function/BiConsumer;

    .line 377
    .line 378
    iget-object p0, p0, Lgpg;->c:Ljava/lang/Object;

    .line 379
    .line 380
    invoke-static {v0, p0, p1}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/BiConsumer;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 381
    .line 382
    .line 383
    goto :goto_1

    .line 384
    :pswitch_9
    iget-object p1, p0, Lgpg;->c:Ljava/lang/Object;

    .line 385
    .line 386
    check-cast p1, Ljnd;

    .line 387
    .line 388
    iget-object v1, p1, Ljnd;->s:Landroid/view/View;

    .line 389
    .line 390
    invoke-virtual {v1, v0}, Landroid/view/View;->setVisibility(I)V

    .line 391
    .line 392
    .line 393
    iget v0, p0, Lgpg;->a:I

    .line 394
    .line 395
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 396
    .line 397
    .line 398
    move-result-object v0

    .line 399
    iget-object p1, p1, Ljnd;->u:Ljava/util/function/BiConsumer;

    .line 400
    .line 401
    iget-object p0, p0, Lgpg;->b:Ljava/lang/Object;

    .line 402
    .line 403
    invoke-static {p1, p0, v0}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/BiConsumer;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 404
    .line 405
    .line 406
    goto :goto_1

    .line 407
    :pswitch_a
    iget-object p1, p0, Lgpg;->b:Ljava/lang/Object;

    .line 408
    .line 409
    check-cast p1, Lhtt;

    .line 410
    .line 411
    iget-boolean v0, p1, Lhtt;->j:Z

    .line 412
    .line 413
    if-eqz v0, :cond_3

    .line 414
    .line 415
    iget-object v0, p0, Lgpg;->c:Ljava/lang/Object;

    .line 416
    .line 417
    iget p0, p0, Lgpg;->a:I

    .line 418
    .line 419
    check-cast v0, Lhts;

    .line 420
    .line 421
    invoke-virtual {p1, p0, v0, v3, v3}, Lhtt;->M(ILhts;ZZ)V

    .line 422
    .line 423
    .line 424
    goto :goto_1

    .line 425
    :pswitch_b
    iget p1, p0, Lgpg;->a:I

    .line 426
    .line 427
    iget-object v0, p0, Lgpg;->b:Ljava/lang/Object;

    .line 428
    .line 429
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 430
    .line 431
    .line 432
    move-result-object p1

    .line 433
    check-cast v0, Lgpf;

    .line 434
    .line 435
    iget-object v0, v0, Lgpf;->s:Ljava/util/function/BiConsumer;

    .line 436
    .line 437
    iget-object p0, p0, Lgpg;->c:Ljava/lang/Object;

    .line 438
    .line 439
    invoke-static {v0, p0, p1}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/BiConsumer;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 440
    .line 441
    .line 442
    goto :goto_1

    .line 443
    :pswitch_c
    iget p1, p0, Lgpg;->a:I

    .line 444
    .line 445
    iget-object v0, p0, Lgpg;->b:Ljava/lang/Object;

    .line 446
    .line 447
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 448
    .line 449
    .line 450
    move-result-object p1

    .line 451
    check-cast v0, Lgph;

    .line 452
    .line 453
    iget-object v0, v0, Lgph;->s:Ljava/util/function/BiConsumer;

    .line 454
    .line 455
    iget-object p0, p0, Lgpg;->c:Ljava/lang/Object;

    .line 456
    .line 457
    invoke-static {v0, p0, p1}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/BiConsumer;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 458
    .line 459
    .line 460
    :cond_3
    :goto_1
    return-void

    .line 461
    :pswitch_data_0
    .packed-switch 0x0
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
