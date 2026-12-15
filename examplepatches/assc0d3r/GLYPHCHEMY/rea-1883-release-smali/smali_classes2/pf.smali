.class public final synthetic Lpf;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;

.field public final synthetic c:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Ladbr;Lcig;Lacxw;I)V
    .locals 0

    .line 21
    iput p4, p0, Lpf;->$cid:I

    iput-object p1, p0, Lpf;->c:Ljava/lang/Object;

    iput-object p2, p0, Lpf;->a:Ljava/lang/Object;

    iput-object p3, p0, Lpf;->b:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public synthetic constructor <init>(Lbzv;Lcdy;Lbzn;I)V
    .locals 0

    .line 16
    iput p4, p0, Lpf;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lpf;->b:Ljava/lang/Object;

    iput-object p2, p0, Lpf;->c:Ljava/lang/Object;

    iput-object p3, p0, Lpf;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Leeu;Landroid/view/View;Landroid/view/ViewTreeObserver$OnDrawListener;I)V
    .locals 0

    .line 1
    iput p4, p0, Lpf;->$cid:I

    .line 2
    .line 3
    iput-object p2, p0, Lpf;->a:Ljava/lang/Object;

    .line 4
    .line 5
    iput-object p3, p0, Lpf;->b:Ljava/lang/Object;

    .line 6
    .line 7
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    iput-object p1, p0, Lpf;->c:Ljava/lang/Object;

    .line 11
    .line 12
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 13
    .line 14
    .line 15
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 17
    iput p4, p0, Lpf;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lpf;->a:Ljava/lang/Object;

    iput-object p2, p0, Lpf;->b:Ljava/lang/Object;

    iput-object p3, p0, Lpf;->c:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[B)V
    .locals 0

    .line 18
    iput p4, p0, Lpf;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lpf;->c:Ljava/lang/Object;

    iput-object p2, p0, Lpf;->b:Ljava/lang/Object;

    iput-object p3, p0, Lpf;->a:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[C)V
    .locals 0

    .line 19
    iput p4, p0, Lpf;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lpf;->b:Ljava/lang/Object;

    iput-object p2, p0, Lpf;->a:Ljava/lang/Object;

    iput-object p3, p0, Lpf;->c:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[S)V
    .locals 0

    .line 20
    iput p4, p0, Lpf;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lpf;->c:Ljava/lang/Object;

    iput-object p2, p0, Lpf;->a:Ljava/lang/Object;

    iput-object p3, p0, Lpf;->b:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final run()V
    .locals 7

    .line 1
    iget v0, p0, Lpf;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/4 v2, 0x0

    .line 5
    const/4 v3, 0x1

    .line 6
    const-string v4, "CameraPresencePrvdr"

    .line 7
    .line 8
    packed-switch v0, :pswitch_data_0

    .line 9
    .line 10
    .line 11
    iget-object v0, p0, Lpf;->c:Ljava/lang/Object;

    .line 12
    .line 13
    check-cast v0, Leps;

    .line 14
    .line 15
    iget-object v0, v0, Leps;->c:Lepi;

    .line 16
    .line 17
    iget-object v1, p0, Lpf;->a:Ljava/lang/Object;

    .line 18
    .line 19
    iget-object p0, p0, Lpf;->b:Ljava/lang/Object;

    .line 20
    .line 21
    check-cast v1, Lepg;

    .line 22
    .line 23
    invoke-interface {p0, v0, v1}, Lepj;->b(Lepi;Lepg;)V

    .line 24
    .line 25
    .line 26
    return-void

    .line 27
    :pswitch_0
    invoke-static {}, Lecx;->a()Lecx;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    invoke-static {}, Lehk;->f()V

    .line 32
    .line 33
    .line 34
    iget-object v0, v0, Lecx;->c:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 35
    .line 36
    invoke-virtual {v0, v3}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 37
    .line 38
    .line 39
    iget-object v0, p0, Lpf;->c:Ljava/lang/Object;

    .line 40
    .line 41
    check-cast v0, Leeu;

    .line 42
    .line 43
    iget-object v0, v0, Leeu;->b:Leev;

    .line 44
    .line 45
    iput-boolean v3, v0, Leev;->b:Z

    .line 46
    .line 47
    iget-object v1, p0, Lpf;->b:Ljava/lang/Object;

    .line 48
    .line 49
    iget-object p0, p0, Lpf;->a:Ljava/lang/Object;

    .line 50
    .line 51
    check-cast p0, Landroid/view/View;

    .line 52
    .line 53
    invoke-virtual {p0}, Landroid/view/View;->getViewTreeObserver()Landroid/view/ViewTreeObserver;

    .line 54
    .line 55
    .line 56
    move-result-object p0

    .line 57
    invoke-virtual {p0, v1}, Landroid/view/ViewTreeObserver;->removeOnDrawListener(Landroid/view/ViewTreeObserver$OnDrawListener;)V

    .line 58
    .line 59
    .line 60
    iget-object p0, v0, Leev;->a:Ljava/util/Set;

    .line 61
    .line 62
    invoke-interface {p0}, Ljava/util/Set;->clear()V

    .line 63
    .line 64
    .line 65
    return-void

    .line 66
    :pswitch_1
    iget-object v0, p0, Lpf;->c:Ljava/lang/Object;

    .line 67
    .line 68
    iget-object v1, p0, Lpf;->a:Ljava/lang/Object;

    .line 69
    .line 70
    iget-object p0, p0, Lpf;->b:Ljava/lang/Object;

    .line 71
    .line 72
    check-cast p0, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 73
    .line 74
    check-cast v1, Lbdi;

    .line 75
    .line 76
    invoke-static {p0, v1, v0}, Lcve;->a(Ljava/util/concurrent/atomic/AtomicBoolean;Lbdi;Lacxh;)V

    .line 77
    .line 78
    .line 79
    return-void

    .line 80
    :pswitch_2
    iget-object v0, p0, Lpf;->c:Ljava/lang/Object;

    .line 81
    .line 82
    iget-object v1, p0, Lpf;->a:Ljava/lang/Object;

    .line 83
    .line 84
    iget-object p0, p0, Lpf;->b:Ljava/lang/Object;

    .line 85
    .line 86
    check-cast p0, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 87
    .line 88
    check-cast v1, Lbdi;

    .line 89
    .line 90
    invoke-static {p0, v1, v0}, Lcve;->a(Ljava/util/concurrent/atomic/AtomicBoolean;Lbdi;Lacxh;)V

    .line 91
    .line 92
    .line 93
    return-void

    .line 94
    :pswitch_3
    :try_start_0
    iget-object v2, p0, Lpf;->c:Ljava/lang/Object;

    .line 95
    .line 96
    move-object v0, v2

    .line 97
    check-cast v0, Ladbs;

    .line 98
    .line 99
    iget-object v0, v0, Ladbs;->b:Lacwc;

    .line 100
    .line 101
    sget-object v1, Lacvy;->b:Lcin;

    .line 102
    .line 103
    invoke-interface {v0, v1}, Lacwc;->minusKey(Lacwb;)Lacwc;

    .line 104
    .line 105
    .line 106
    move-result-object v6

    .line 107
    new-instance v0, Lacoy;

    .line 108
    .line 109
    iget-object v1, p0, Lpf;->a:Ljava/lang/Object;

    .line 110
    .line 111
    iget-object v3, p0, Lpf;->b:Ljava/lang/Object;

    .line 112
    .line 113
    check-cast v1, Lcig;

    .line 114
    .line 115
    const/4 v4, 0x0

    .line 116
    const/4 v5, 0x1

    .line 117
    invoke-direct/range {v0 .. v5}, Lacoy;-><init>(Lcig;Ladbr;Lacxw;Lacvx;I)V

    .line 118
    .line 119
    .line 120
    invoke-static {v6, v0}, Lacyz;->h(Lacwc;Lacxw;)Ljava/lang/Object;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 121
    .line 122
    .line 123
    return-void

    .line 124
    :catchall_0
    move-exception v0

    .line 125
    iget-object p0, p0, Lpf;->c:Ljava/lang/Object;

    .line 126
    .line 127
    invoke-interface {p0, v0}, Ladbr;->m(Ljava/lang/Throwable;)V

    .line 128
    .line 129
    .line 130
    return-void

    .line 131
    :pswitch_4
    iget-object v0, p0, Lpf;->b:Ljava/lang/Object;

    .line 132
    .line 133
    check-cast v0, Lbzv;

    .line 134
    .line 135
    iget-object v0, v0, Lbzv;->h:Lbzm;

    .line 136
    .line 137
    iget-object v2, p0, Lpf;->a:Ljava/lang/Object;

    .line 138
    .line 139
    if-eqz v0, :cond_0

    .line 140
    .line 141
    if-eqz v2, :cond_0

    .line 142
    .line 143
    move-object v3, v2

    .line 144
    check-cast v3, Lbzn;

    .line 145
    .line 146
    invoke-virtual {v3, v0, v1}, Lbzn;->b(Lbzm;Lcbw;)V

    .line 147
    .line 148
    .line 149
    :cond_0
    iget-object p0, p0, Lpf;->c:Ljava/lang/Object;

    .line 150
    .line 151
    if-eqz p0, :cond_1

    .line 152
    .line 153
    new-instance v0, Lcbg;

    .line 154
    .line 155
    invoke-direct {v0}, Lcbg;-><init>()V

    .line 156
    .line 157
    .line 158
    check-cast p0, Lcdy;

    .line 159
    .line 160
    invoke-virtual {v0, p0}, Lcbg;->b(Lcdy;)V

    .line 161
    .line 162
    .line 163
    invoke-virtual {v0}, Lcbg;->a()V

    .line 164
    .line 165
    .line 166
    invoke-virtual {v0}, Lcbg;->close()V

    .line 167
    .line 168
    .line 169
    invoke-virtual {p0}, Lcdy;->c()V

    .line 170
    .line 171
    .line 172
    :cond_1
    if-eqz v2, :cond_b

    .line 173
    .line 174
    check-cast v2, Lbzn;

    .line 175
    .line 176
    invoke-virtual {v2}, Lbzn;->a()V

    .line 177
    .line 178
    .line 179
    return-void

    .line 180
    :pswitch_5
    iget-object v0, p0, Lpf;->c:Ljava/lang/Object;

    .line 181
    .line 182
    invoke-interface {v0}, Ljava/lang/Runnable;->run()V

    .line 183
    .line 184
    .line 185
    iget-object v0, p0, Lpf;->b:Ljava/lang/Object;

    .line 186
    .line 187
    check-cast v0, Lbzl;

    .line 188
    .line 189
    iget-object v0, v0, Lbzl;->l:Lbzy;

    .line 190
    .line 191
    iget-object p0, p0, Lpf;->a:Ljava/lang/Object;

    .line 192
    .line 193
    invoke-virtual {v0, p0}, Lbzy;->c(Lbzw;)V

    .line 194
    .line 195
    .line 196
    return-void

    .line 197
    :pswitch_6
    iget-object v0, p0, Lpf;->a:Ljava/lang/Object;

    .line 198
    .line 199
    check-cast v0, Lbzl;

    .line 200
    .line 201
    invoke-virtual {v0}, Lbzl;->a()V

    .line 202
    .line 203
    .line 204
    iget-object v2, p0, Lpf;->b:Ljava/lang/Object;

    .line 205
    .line 206
    if-eqz v2, :cond_2

    .line 207
    .line 208
    check-cast v2, Lcdy;

    .line 209
    .line 210
    invoke-virtual {v2}, Lcdy;->d()Z

    .line 211
    .line 212
    .line 213
    move-result v3

    .line 214
    if-eqz v3, :cond_2

    .line 215
    .line 216
    iget-object p0, p0, Lpf;->c:Ljava/lang/Object;

    .line 217
    .line 218
    if-eqz p0, :cond_2

    .line 219
    .line 220
    check-cast p0, Lcdy;

    .line 221
    .line 222
    invoke-virtual {p0}, Lcdy;->d()Z

    .line 223
    .line 224
    .line 225
    move-result v3

    .line 226
    if-eqz v3, :cond_2

    .line 227
    .line 228
    new-instance v3, Lcbg;

    .line 229
    .line 230
    invoke-direct {v3}, Lcbg;-><init>()V

    .line 231
    .line 232
    .line 233
    invoke-virtual {v3, v2}, Lcbg;->b(Lcdy;)V

    .line 234
    .line 235
    .line 236
    invoke-virtual {v3, p0}, Lcbg;->b(Lcdy;)V

    .line 237
    .line 238
    .line 239
    invoke-virtual {v3}, Lcbg;->a()V

    .line 240
    .line 241
    .line 242
    invoke-virtual {v2}, Lcdy;->c()V

    .line 243
    .line 244
    .line 245
    invoke-virtual {p0}, Lcdy;->c()V

    .line 246
    .line 247
    .line 248
    :cond_2
    iget-object p0, v0, Lbzl;->b:Lcbw;

    .line 249
    .line 250
    if-eqz p0, :cond_3

    .line 251
    .line 252
    invoke-virtual {p0}, Lcbw;->a()V

    .line 253
    .line 254
    .line 255
    invoke-virtual {p0}, Lcbw;->close()V

    .line 256
    .line 257
    .line 258
    iput-object v1, v0, Lbzl;->b:Lcbw;

    .line 259
    .line 260
    :cond_3
    iget-object p0, v0, Lbzl;->j:Lbzm;

    .line 261
    .line 262
    if-eqz p0, :cond_b

    .line 263
    .line 264
    invoke-virtual {p0}, Lbzm;->close()V

    .line 265
    .line 266
    .line 267
    return-void

    .line 268
    :pswitch_7
    iget-object v0, p0, Lpf;->c:Ljava/lang/Object;

    .line 269
    .line 270
    check-cast v0, Laza;

    .line 271
    .line 272
    iget-object v0, v0, Laza;->e:Layz;

    .line 273
    .line 274
    invoke-virtual {v0}, Layz;->a()V

    .line 275
    .line 276
    .line 277
    iget-object v1, p0, Lpf;->a:Ljava/lang/Object;

    .line 278
    .line 279
    iget-boolean v3, v0, Layz;->d:Z

    .line 280
    .line 281
    if-eqz v3, :cond_4

    .line 282
    .line 283
    iput-boolean v2, v0, Layz;->d:Z

    .line 284
    .line 285
    check-cast v1, Lanq;

    .line 286
    .line 287
    invoke-virtual {v1}, Lanq;->f()V

    .line 288
    .line 289
    .line 290
    return-void

    .line 291
    :cond_4
    iget-object p0, p0, Lpf;->b:Ljava/lang/Object;

    .line 292
    .line 293
    check-cast v1, Lanq;

    .line 294
    .line 295
    iput-object v1, v0, Layz;->b:Lanq;

    .line 296
    .line 297
    check-cast p0, Lvqp;

    .line 298
    .line 299
    iput-object p0, v0, Layz;->g:Lvqp;

    .line 300
    .line 301
    iget-object p0, v1, Lanq;->b:Landroid/util/Size;

    .line 302
    .line 303
    iput-object p0, v0, Layz;->a:Landroid/util/Size;

    .line 304
    .line 305
    iput-boolean v2, v0, Layz;->c:Z

    .line 306
    .line 307
    invoke-virtual {v0}, Layz;->c()Z

    .line 308
    .line 309
    .line 310
    move-result v1

    .line 311
    if-nez v1, :cond_b

    .line 312
    .line 313
    const-string v1, "SurfaceViewImpl"

    .line 314
    .line 315
    const/4 v2, 0x3

    .line 316
    invoke-static {v1, v2}, Lamq;->f(Ljava/lang/String;I)Z

    .line 317
    .line 318
    .line 319
    iget-object v0, v0, Layz;->f:Laza;

    .line 320
    .line 321
    iget-object v0, v0, Laza;->d:Landroid/view/SurfaceView;

    .line 322
    .line 323
    invoke-virtual {v0}, Landroid/view/SurfaceView;->getHolder()Landroid/view/SurfaceHolder;

    .line 324
    .line 325
    .line 326
    move-result-object v0

    .line 327
    invoke-virtual {p0}, Landroid/util/Size;->getWidth()I

    .line 328
    .line 329
    .line 330
    move-result v1

    .line 331
    invoke-virtual {p0}, Landroid/util/Size;->getHeight()I

    .line 332
    .line 333
    .line 334
    move-result p0

    .line 335
    invoke-interface {v0, v1, p0}, Landroid/view/SurfaceHolder;->setFixedSize(II)V

    .line 336
    .line 337
    .line 338
    return-void

    .line 339
    :pswitch_8
    iget-object v0, p0, Lpf;->c:Ljava/lang/Object;

    .line 340
    .line 341
    check-cast v0, Laxx;

    .line 342
    .line 343
    iget-object v1, v0, Laxx;->d:Ljava/util/Map;

    .line 344
    .line 345
    iget-object v2, p0, Lpf;->a:Ljava/lang/Object;

    .line 346
    .line 347
    sget-object v3, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 348
    .line 349
    invoke-interface {v1, v2}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 350
    .line 351
    .line 352
    move-result-object v1

    .line 353
    invoke-virtual {v3, v1}, Ljava/lang/Boolean;->equals(Ljava/lang/Object;)Z

    .line 354
    .line 355
    .line 356
    move-result v1

    .line 357
    if-eqz v1, :cond_b

    .line 358
    .line 359
    move-object v1, v2

    .line 360
    check-cast v1, Lans;

    .line 361
    .line 362
    invoke-virtual {v1}, Lans;->C()Laqf;

    .line 363
    .line 364
    .line 365
    move-result-object v3

    .line 366
    iget-object v0, v0, Laxx;->c:Ljava/util/Map;

    .line 367
    .line 368
    invoke-interface {v0, v2}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 369
    .line 370
    .line 371
    move-result-object v0

    .line 372
    if-ne v3, v0, :cond_b

    .line 373
    .line 374
    iget-object p0, p0, Lpf;->b:Ljava/lang/Object;

    .line 375
    .line 376
    invoke-static {v1}, Laxx;->a(Lans;)Lard;

    .line 377
    .line 378
    .line 379
    move-result-object v0

    .line 380
    if-ne v0, p0, :cond_b

    .line 381
    .line 382
    iget-object p0, v1, Lans;->q:Lasu;

    .line 383
    .line 384
    iget-object v0, p0, Lasu;->f:Lasp;

    .line 385
    .line 386
    if-eqz v0, :cond_b

    .line 387
    .line 388
    invoke-interface {v0, p0}, Lasp;->a(Lasu;)V

    .line 389
    .line 390
    .line 391
    return-void

    .line 392
    :pswitch_9
    iget-object v0, p0, Lpf;->a:Ljava/lang/Object;

    .line 393
    .line 394
    check-cast v0, Lawz;

    .line 395
    .line 396
    iget-boolean v0, v0, Lawz;->f:Z

    .line 397
    .line 398
    if-eqz v0, :cond_5

    .line 399
    .line 400
    iget-object p0, p0, Lpf;->b:Ljava/lang/Object;

    .line 401
    .line 402
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 403
    .line 404
    .line 405
    return-void

    .line 406
    :cond_5
    iget-object p0, p0, Lpf;->c:Ljava/lang/Object;

    .line 407
    .line 408
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 409
    .line 410
    .line 411
    return-void

    .line 412
    :pswitch_a
    iget-object v0, p0, Lpf;->c:Ljava/lang/Object;

    .line 413
    .line 414
    iget-object v1, p0, Lpf;->a:Ljava/lang/Object;

    .line 415
    .line 416
    iget-object p0, p0, Lpf;->b:Ljava/lang/Object;

    .line 417
    .line 418
    check-cast p0, Lawt;

    .line 419
    .line 420
    check-cast v1, Lawp;

    .line 421
    .line 422
    invoke-virtual {p0, v1, v0}, Lawt;->a(Lawp;Ljava/util/Map$Entry;)V

    .line 423
    .line 424
    .line 425
    return-void

    .line 426
    :pswitch_b
    iget-object v0, p0, Lpf;->a:Ljava/lang/Object;

    .line 427
    .line 428
    check-cast v0, Lawg;

    .line 429
    .line 430
    iget-boolean v0, v0, Lawg;->h:Z

    .line 431
    .line 432
    if-eqz v0, :cond_6

    .line 433
    .line 434
    iget-object p0, p0, Lpf;->b:Ljava/lang/Object;

    .line 435
    .line 436
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 437
    .line 438
    .line 439
    return-void

    .line 440
    :cond_6
    iget-object p0, p0, Lpf;->c:Ljava/lang/Object;

    .line 441
    .line 442
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 443
    .line 444
    .line 445
    return-void

    .line 446
    :pswitch_c
    iget-object v0, p0, Lpf;->a:Ljava/lang/Object;

    .line 447
    .line 448
    iget-object v1, p0, Lpf;->b:Ljava/lang/Object;

    .line 449
    .line 450
    if-eqz v1, :cond_7

    .line 451
    .line 452
    move-object v3, v0

    .line 453
    check-cast v3, Lcdq;

    .line 454
    .line 455
    iget-object v3, v3, Lcdq;->k:Lon;

    .line 456
    .line 457
    invoke-virtual {v3, v1}, Lon;->c(Ljava/lang/Object;)Ljava/lang/Object;

    .line 458
    .line 459
    .line 460
    move-result-object v1

    .line 461
    check-cast v1, Lcdp;

    .line 462
    .line 463
    if-eqz v1, :cond_7

    .line 464
    .line 465
    invoke-virtual {v1}, Lcdp;->c()V

    .line 466
    .line 467
    .line 468
    :cond_7
    iget-object p0, p0, Lpf;->c:Ljava/lang/Object;

    .line 469
    .line 470
    new-instance v1, Ladp;

    .line 471
    .line 472
    const/4 v3, 0x6

    .line 473
    invoke-direct {v1, v0, v3}, Ladp;-><init>(Ljava/lang/Object;I)V

    .line 474
    .line 475
    .line 476
    new-instance v3, Laui;

    .line 477
    .line 478
    invoke-direct {v3, v1, v2}, Laui;-><init>(Ljava/lang/Object;I)V

    .line 479
    .line 480
    .line 481
    if-eqz p0, :cond_9

    .line 482
    .line 483
    new-instance v1, Lcdp;

    .line 484
    .line 485
    move-object v2, p0

    .line 486
    check-cast v2, Lcdo;

    .line 487
    .line 488
    invoke-direct {v1, v2, v3}, Lcdp;-><init>(Lcdo;Lcds;)V

    .line 489
    .line 490
    .line 491
    move-object v2, v0

    .line 492
    check-cast v2, Lcdq;

    .line 493
    .line 494
    iget-object v2, v2, Lcdq;->k:Lon;

    .line 495
    .line 496
    invoke-virtual {v2, p0, v1}, Lon;->b(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 497
    .line 498
    .line 499
    move-result-object p0

    .line 500
    check-cast p0, Lcdp;

    .line 501
    .line 502
    if-eqz p0, :cond_8

    .line 503
    .line 504
    iget-object p0, p0, Lcdp;->b:Lcds;

    .line 505
    .line 506
    invoke-virtual {p0, v3}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 507
    .line 508
    .line 509
    move-result p0

    .line 510
    if-nez p0, :cond_b

    .line 511
    .line 512
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 513
    .line 514
    const-string v0, "This source was already added with the different observer"

    .line 515
    .line 516
    invoke-direct {p0, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 517
    .line 518
    .line 519
    throw p0

    .line 520
    :cond_8
    check-cast v0, Lcdo;

    .line 521
    .line 522
    invoke-virtual {v0}, Lcdo;->j()Z

    .line 523
    .line 524
    .line 525
    move-result p0

    .line 526
    if-eqz p0, :cond_b

    .line 527
    .line 528
    invoke-virtual {v1}, Lcdp;->b()V

    .line 529
    .line 530
    .line 531
    return-void

    .line 532
    :cond_9
    new-instance p0, Ljava/lang/NullPointerException;

    .line 533
    .line 534
    const-string v0, "source cannot be null"

    .line 535
    .line 536
    invoke-direct {p0, v0}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 537
    .line 538
    .line 539
    throw p0

    .line 540
    :pswitch_d
    iget-object v0, p0, Lpf;->b:Ljava/lang/Object;

    .line 541
    .line 542
    iget-object v1, p0, Lpf;->a:Ljava/lang/Object;

    .line 543
    .line 544
    :try_start_1
    invoke-interface {v1}, Laqd;->h()Lcdo;

    .line 545
    .line 546
    .line 547
    move-result-object v1

    .line 548
    invoke-virtual {v1, v0}, Lcdo;->g(Lcds;)V
    :try_end_1
    .catch Ljava/lang/RuntimeException; {:try_start_1 .. :try_end_1} :catch_0

    .line 549
    .line 550
    .line 551
    return-void

    .line 552
    :catch_0
    move-exception v0

    .line 553
    iget-object p0, p0, Lpf;->c:Ljava/lang/Object;

    .line 554
    .line 555
    const-string v1, "Failed to observe camera state for camera: "

    .line 556
    .line 557
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 558
    .line 559
    .line 560
    move-result-object p0

    .line 561
    invoke-virtual {v1, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 562
    .line 563
    .line 564
    move-result-object p0

    .line 565
    invoke-static {v4, p0, v0}, Lamq;->b(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 566
    .line 567
    .line 568
    return-void

    .line 569
    :pswitch_e
    iget-object v0, p0, Lpf;->b:Ljava/lang/Object;

    .line 570
    .line 571
    iget-object v1, p0, Lpf;->a:Ljava/lang/Object;

    .line 572
    .line 573
    :try_start_2
    invoke-interface {v1}, Laqf;->d()Laqd;

    .line 574
    .line 575
    .line 576
    move-result-object v1

    .line 577
    invoke-interface {v1}, Laqd;->h()Lcdo;

    .line 578
    .line 579
    .line 580
    move-result-object v1

    .line 581
    invoke-virtual {v1, v0}, Lcdo;->h(Lcds;)V
    :try_end_2
    .catch Ljava/lang/RuntimeException; {:try_start_2 .. :try_end_2} :catch_1

    .line 582
    .line 583
    .line 584
    return-void

    .line 585
    :catch_1
    move-exception v0

    .line 586
    iget-object p0, p0, Lpf;->c:Ljava/lang/Object;

    .line 587
    .line 588
    const-string v1, "Failed to remove state observer for camera: "

    .line 589
    .line 590
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 591
    .line 592
    .line 593
    move-result-object p0

    .line 594
    invoke-virtual {v1, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 595
    .line 596
    .line 597
    move-result-object p0

    .line 598
    invoke-static {v4, p0, v0}, Lamq;->b(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 599
    .line 600
    .line 601
    return-void

    .line 602
    :pswitch_f
    iget-object v0, p0, Lpf;->b:Ljava/lang/Object;

    .line 603
    .line 604
    iget-object v1, p0, Lpf;->a:Ljava/lang/Object;

    .line 605
    .line 606
    :try_start_3
    invoke-interface {v1}, Laqf;->d()Laqd;

    .line 607
    .line 608
    .line 609
    move-result-object v1

    .line 610
    invoke-interface {v1}, Laqd;->h()Lcdo;

    .line 611
    .line 612
    .line 613
    move-result-object v1

    .line 614
    invoke-virtual {v1, v0}, Lcdo;->h(Lcds;)V
    :try_end_3
    .catch Ljava/lang/RuntimeException; {:try_start_3 .. :try_end_3} :catch_2

    .line 615
    .line 616
    .line 617
    return-void

    .line 618
    :catch_2
    move-exception v0

    .line 619
    iget-object p0, p0, Lpf;->c:Ljava/lang/Object;

    .line 620
    .line 621
    const-string v1, "Failed to remove state observer for camera "

    .line 622
    .line 623
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 624
    .line 625
    .line 626
    move-result-object p0

    .line 627
    invoke-virtual {v1, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 628
    .line 629
    .line 630
    move-result-object p0

    .line 631
    invoke-static {v4, p0, v0}, Lamq;->b(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 632
    .line 633
    .line 634
    goto :goto_0

    .line 635
    :pswitch_10
    iget-object v0, p0, Lpf;->a:Ljava/lang/Object;

    .line 636
    .line 637
    iget-object v1, p0, Lpf;->b:Ljava/lang/Object;

    .line 638
    .line 639
    if-eqz v1, :cond_a

    .line 640
    .line 641
    check-cast v0, Lapc;

    .line 642
    .line 643
    iget-object p0, v0, Lapc;->b:Ljava/lang/Object;

    .line 644
    .line 645
    check-cast p0, Laqj;

    .line 646
    .line 647
    iget-object p0, p0, Laqj;->a:Laqk;

    .line 648
    .line 649
    iget-object v0, p0, Laqk;->h:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 650
    .line 651
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 652
    .line 653
    .line 654
    move-result v0

    .line 655
    if-eqz v0, :cond_b

    .line 656
    .line 657
    const-string v0, "Error from source camera presence observable. Triggering refresh."

    .line 658
    .line 659
    check-cast v1, Ljava/lang/Throwable;

    .line 660
    .line 661
    invoke-static {v4, v0, v1}, Lamq;->b(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 662
    .line 663
    .line 664
    iget-object p0, p0, Laqk;->e:Lasb;

    .line 665
    .line 666
    if-eqz p0, :cond_b

    .line 667
    .line 668
    invoke-interface {p0}, Lasb;->c()Lycb;

    .line 669
    .line 670
    .line 671
    goto :goto_0

    .line 672
    :cond_a
    iget-object p0, p0, Lpf;->c:Ljava/lang/Object;

    .line 673
    .line 674
    check-cast v0, Lapc;

    .line 675
    .line 676
    iget-object v0, v0, Lapc;->b:Ljava/lang/Object;

    .line 677
    .line 678
    invoke-interface {v0, p0}, Lasa;->a(Ljava/lang/Object;)V

    .line 679
    .line 680
    .line 681
    goto :goto_0

    .line 682
    :pswitch_11
    iget-object v0, p0, Lpf;->a:Ljava/lang/Object;

    .line 683
    .line 684
    iget-object v1, p0, Lpf;->c:Ljava/lang/Object;

    .line 685
    .line 686
    iget-object p0, p0, Lpf;->b:Ljava/lang/Object;

    .line 687
    .line 688
    invoke-static {v0}, Lta;->o(Labf;)I

    .line 689
    .line 690
    .line 691
    move-result v0

    .line 692
    check-cast p0, Laki;

    .line 693
    .line 694
    check-cast v1, Lauh;

    .line 695
    .line 696
    invoke-virtual {p0, v0, v1}, Laki;->r(ILauh;)V

    .line 697
    .line 698
    .line 699
    goto :goto_0

    .line 700
    :pswitch_12
    sget v0, Lg;->e:I

    .line 701
    .line 702
    iget-object v0, p0, Lpf;->b:Ljava/lang/Object;

    .line 703
    .line 704
    iget-object v1, p0, Lpf;->c:Ljava/lang/Object;

    .line 705
    .line 706
    check-cast v1, Landroid/view/ViewGroup;

    .line 707
    .line 708
    check-cast v0, Landroid/view/View;

    .line 709
    .line 710
    invoke-virtual {v1, v0}, Landroid/view/ViewGroup;->endViewTransition(Landroid/view/View;)V

    .line 711
    .line 712
    .line 713
    iget-object p0, p0, Lpf;->a:Ljava/lang/Object;

    .line 714
    .line 715
    move-object v0, p0

    .line 716
    check-cast v0, Lh;

    .line 717
    .line 718
    iget-object v0, v0, Lh;->a:Li;

    .line 719
    .line 720
    iget-object v0, v0, Ll;->a:Lbq;

    .line 721
    .line 722
    check-cast p0, Lbo;

    .line 723
    .line 724
    invoke-virtual {v0, p0}, Lbq;->f(Lbo;)V

    .line 725
    .line 726
    .line 727
    goto :goto_0

    .line 728
    :pswitch_13
    invoke-static {}, Ljava/lang/Thread;->currentThread()Ljava/lang/Thread;

    .line 729
    .line 730
    .line 731
    move-result-object v0

    .line 732
    iget-object v1, p0, Lpf;->a:Ljava/lang/Object;

    .line 733
    .line 734
    if-ne v0, v1, :cond_b

    .line 735
    .line 736
    iget-object v0, p0, Lpf;->b:Ljava/lang/Object;

    .line 737
    .line 738
    check-cast v0, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 739
    .line 740
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 741
    .line 742
    .line 743
    move-result v0

    .line 744
    if-eqz v0, :cond_b

    .line 745
    .line 746
    iget-object p0, p0, Lpf;->c:Ljava/lang/Object;

    .line 747
    .line 748
    check-cast p0, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 749
    .line 750
    invoke-virtual {p0, v3}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 751
    .line 752
    .line 753
    :cond_b
    :goto_0
    return-void

    .line 754
    nop

    .line 755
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
