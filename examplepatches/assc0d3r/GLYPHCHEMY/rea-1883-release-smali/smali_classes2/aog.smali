.class public final synthetic Laog;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Larr;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Laog;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Laog;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final h(Lars;)V
    .locals 7

    .line 1
    const-string v0, "onImageCaptured: request ID = "

    .line 2
    .line 3
    const-string v1, "Discarding ImageProxy which was acquired for another request, mCurrentRequest id = "

    .line 4
    .line 5
    iget v2, p0, Laog;->$cid:I

    .line 6
    .line 7
    if-eqz v2, :cond_9

    .line 8
    .line 9
    iget-object p0, p0, Laog;->a:Ljava/lang/Object;

    .line 10
    .line 11
    const/4 v3, 0x1

    .line 12
    if-eq v2, v3, :cond_8

    .line 13
    .line 14
    const/4 v2, 0x2

    .line 15
    :try_start_0
    invoke-interface {p1}, Lars;->f()Lamm;

    .line 16
    .line 17
    .line 18
    move-result-object p1

    .line 19
    const-string v4, "CaptureNode"

    .line 20
    .line 21
    move-object v5, p0

    .line 22
    check-cast v5, Laaqb;

    .line 23
    .line 24
    iget-object v5, v5, Laaqb;->g:Ljava/lang/Object;

    .line 25
    .line 26
    if-eqz v5, :cond_0

    .line 27
    .line 28
    check-cast v5, Laow;

    .line 29
    .line 30
    iget v5, v5, Laow;->a:I

    .line 31
    .line 32
    :cond_0
    const/4 v5, 0x3

    .line 33
    invoke-static {v4, v5}, Lamq;->f(Ljava/lang/String;I)Z

    .line 34
    .line 35
    .line 36
    const/4 v4, 0x0

    .line 37
    if-eqz p1, :cond_7

    .line 38
    .line 39
    invoke-static {}, Laus;->h()V

    .line 40
    .line 41
    .line 42
    move-object v5, p0

    .line 43
    check-cast v5, Laaqb;

    .line 44
    .line 45
    iget-object v5, v5, Laaqb;->g:Ljava/lang/Object;

    .line 46
    .line 47
    if-nez v5, :cond_1

    .line 48
    .line 49
    const-string v0, "CaptureNode"

    .line 50
    .line 51
    const-string v1, "Discarding ImageProxy which was inadvertently acquired: "

    .line 52
    .line 53
    invoke-static {p1}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 54
    .line 55
    .line 56
    invoke-virtual {p1}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 57
    .line 58
    .line 59
    move-result-object v3

    .line 60
    invoke-virtual {v1, v3}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 61
    .line 62
    .line 63
    move-result-object v1

    .line 64
    invoke-static {v0, v1}, Lamq;->d(Ljava/lang/String;Ljava/lang/String;)V

    .line 65
    .line 66
    .line 67
    invoke-interface {p1}, Lamm;->close()V

    .line 68
    .line 69
    .line 70
    return-void

    .line 71
    :cond_1
    invoke-interface {p1}, Lamm;->e()Lamg;

    .line 72
    .line 73
    .line 74
    move-result-object v5

    .line 75
    invoke-interface {v5}, Lamg;->d()Latg;

    .line 76
    .line 77
    .line 78
    move-result-object v5

    .line 79
    move-object v6, p0

    .line 80
    check-cast v6, Laaqb;

    .line 81
    .line 82
    iget-object v6, v6, Laaqb;->g:Ljava/lang/Object;

    .line 83
    .line 84
    check-cast v6, Laow;

    .line 85
    .line 86
    iget-object v6, v6, Laow;->h:Ljava/lang/String;

    .line 87
    .line 88
    invoke-virtual {v5, v6}, Latg;->a(Ljava/lang/String;)Ljava/lang/Object;

    .line 89
    .line 90
    .line 91
    move-result-object v6

    .line 92
    check-cast v6, Ljava/lang/Integer;

    .line 93
    .line 94
    if-eqz v6, :cond_6

    .line 95
    .line 96
    invoke-static {}, Laus;->h()V

    .line 97
    .line 98
    .line 99
    move-object v1, p0

    .line 100
    check-cast v1, Laaqb;

    .line 101
    .line 102
    iget-object v1, v1, Laaqb;->a:Ljava/lang/Object;

    .line 103
    .line 104
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 105
    .line 106
    .line 107
    move-result-object v1

    .line 108
    check-cast v1, Laot;

    .line 109
    .line 110
    iget-object v1, v1, Laot;->a:Lawh;

    .line 111
    .line 112
    move-object v5, p0

    .line 113
    check-cast v5, Laaqb;

    .line 114
    .line 115
    iget-object v5, v5, Laaqb;->g:Ljava/lang/Object;

    .line 116
    .line 117
    new-instance v6, Laou;

    .line 118
    .line 119
    check-cast v5, Laow;

    .line 120
    .line 121
    invoke-direct {v6, v5, p1}, Laou;-><init>(Laow;Lamm;)V

    .line 122
    .line 123
    .line 124
    invoke-virtual {v1, v6}, Lawh;->accept(Ljava/lang/Object;)V

    .line 125
    .line 126
    .line 127
    move-object p1, p0

    .line 128
    check-cast p1, Laaqb;

    .line 129
    .line 130
    iget-object p1, p1, Laaqb;->g:Ljava/lang/Object;

    .line 131
    .line 132
    move-object v1, p0

    .line 133
    check-cast v1, Laaqb;

    .line 134
    .line 135
    iget-object v1, v1, Laaqb;->f:Ljava/lang/Object;

    .line 136
    .line 137
    if-eqz v1, :cond_2

    .line 138
    .line 139
    check-cast v1, Laoi;

    .line 140
    .line 141
    iget-object v1, v1, Laoi;->f:Ljava/util/List;

    .line 142
    .line 143
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 144
    .line 145
    .line 146
    move-result v1

    .line 147
    if-le v1, v3, :cond_2

    .line 148
    .line 149
    move-object v1, p0

    .line 150
    check-cast v1, Laaqb;

    .line 151
    .line 152
    iget-object v1, v1, Laaqb;->g:Ljava/lang/Object;

    .line 153
    .line 154
    if-eqz v1, :cond_3

    .line 155
    .line 156
    throw v4

    .line 157
    :cond_2
    move-object v1, p0

    .line 158
    check-cast v1, Laaqb;

    .line 159
    .line 160
    iput-object v4, v1, Laaqb;->g:Ljava/lang/Object;

    .line 161
    .line 162
    :cond_3
    const-string v1, "ProcessingRequest"

    .line 163
    .line 164
    new-instance v3, Ljava/lang/StringBuilder;

    .line 165
    .line 166
    invoke-direct {v3, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 167
    .line 168
    .line 169
    move-object v0, p1

    .line 170
    check-cast v0, Laow;

    .line 171
    .line 172
    iget v0, v0, Laow;->a:I

    .line 173
    .line 174
    invoke-virtual {v3, v0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 175
    .line 176
    .line 177
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 178
    .line 179
    .line 180
    move-result-object v0

    .line 181
    invoke-static {v1, v0}, Lamq;->c(Ljava/lang/String;Ljava/lang/String;)V

    .line 182
    .line 183
    .line 184
    move-object v0, p1

    .line 185
    check-cast v0, Laow;

    .line 186
    .line 187
    iget v0, v0, Laow;->k:I

    .line 188
    .line 189
    const/4 v1, -0x1

    .line 190
    if-eq v0, v1, :cond_4

    .line 191
    .line 192
    move-object v0, p1

    .line 193
    check-cast v0, Laow;

    .line 194
    .line 195
    const/16 v1, 0x64

    .line 196
    .line 197
    invoke-virtual {v0, v1}, Laow;->a(I)V

    .line 198
    .line 199
    .line 200
    :cond_4
    check-cast p1, Laow;

    .line 201
    .line 202
    iget-object p1, p1, Laow;->l:Laox;

    .line 203
    .line 204
    invoke-static {}, Laus;->h()V

    .line 205
    .line 206
    .line 207
    iget-boolean v0, p1, Laox;->e:Z

    .line 208
    .line 209
    if-nez v0, :cond_b

    .line 210
    .line 211
    iget-boolean v0, p1, Laox;->f:Z

    .line 212
    .line 213
    if-nez v0, :cond_5

    .line 214
    .line 215
    invoke-virtual {p1}, Laox;->e()V

    .line 216
    .line 217
    .line 218
    :cond_5
    iget-object p1, p1, Laox;->c:Lbdi;

    .line 219
    .line 220
    invoke-virtual {p1, v4}, Lbdi;->b(Ljava/lang/Object;)Z

    .line 221
    .line 222
    .line 223
    return-void

    .line 224
    :cond_6
    const-string v0, "CaptureNode"

    .line 225
    .line 226
    new-instance v3, Ljava/lang/StringBuilder;

    .line 227
    .line 228
    invoke-direct {v3, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 229
    .line 230
    .line 231
    move-object v1, p0

    .line 232
    check-cast v1, Laaqb;

    .line 233
    .line 234
    iget-object v1, v1, Laaqb;->g:Ljava/lang/Object;

    .line 235
    .line 236
    check-cast v1, Laow;

    .line 237
    .line 238
    iget v1, v1, Laow;->a:I

    .line 239
    .line 240
    invoke-virtual {v3, v1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 241
    .line 242
    .line 243
    const-string v1, ", ImageProxy tagBundle keys = "

    .line 244
    .line 245
    invoke-virtual {v3, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 246
    .line 247
    .line 248
    invoke-virtual {v5}, Latg;->b()Ljava/util/Set;

    .line 249
    .line 250
    .line 251
    move-result-object v1

    .line 252
    invoke-virtual {v3, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 253
    .line 254
    .line 255
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 256
    .line 257
    .line 258
    move-result-object v1

    .line 259
    invoke-static {v0, v1}, Lamq;->d(Ljava/lang/String;Ljava/lang/String;)V

    .line 260
    .line 261
    .line 262
    invoke-interface {p1}, Lamm;->close()V

    .line 263
    .line 264
    .line 265
    return-void

    .line 266
    :cond_7
    move-object p1, p0

    .line 267
    check-cast p1, Laaqb;

    .line 268
    .line 269
    iget-object p1, p1, Laaqb;->g:Ljava/lang/Object;

    .line 270
    .line 271
    if-eqz p1, :cond_b

    .line 272
    .line 273
    check-cast p1, Laow;

    .line 274
    .line 275
    iget p1, p1, Laow;->a:I

    .line 276
    .line 277
    new-instance v0, Lamf;

    .line 278
    .line 279
    const-string v1, "Failed to acquire latest image"

    .line 280
    .line 281
    invoke-direct {v0, v2, v1, v4}, Lamf;-><init>(ILjava/lang/String;Ljava/lang/Throwable;)V

    .line 282
    .line 283
    .line 284
    new-instance v1, Laoy;

    .line 285
    .line 286
    invoke-direct {v1, p1, v0}, Laoy;-><init>(ILamf;)V

    .line 287
    .line 288
    .line 289
    move-object p1, p0

    .line 290
    check-cast p1, Laaqb;

    .line 291
    .line 292
    invoke-virtual {p1, v1}, Laaqb;->k(Laoy;)V
    :try_end_0
    .catch Ljava/lang/IllegalStateException; {:try_start_0 .. :try_end_0} :catch_0

    .line 293
    .line 294
    .line 295
    goto :goto_1

    .line 296
    :catch_0
    move-exception p1

    .line 297
    check-cast p0, Laaqb;

    .line 298
    .line 299
    iget-object v0, p0, Laaqb;->g:Ljava/lang/Object;

    .line 300
    .line 301
    if-eqz v0, :cond_b

    .line 302
    .line 303
    const-string v1, "Failed to acquire latest image"

    .line 304
    .line 305
    new-instance v3, Lamf;

    .line 306
    .line 307
    invoke-direct {v3, v2, v1, p1}, Lamf;-><init>(ILjava/lang/String;Ljava/lang/Throwable;)V

    .line 308
    .line 309
    .line 310
    check-cast v0, Laow;

    .line 311
    .line 312
    iget p1, v0, Laow;->a:I

    .line 313
    .line 314
    new-instance v0, Laoy;

    .line 315
    .line 316
    invoke-direct {v0, p1, v3}, Laoy;-><init>(ILamf;)V

    .line 317
    .line 318
    .line 319
    invoke-virtual {p0, v0}, Laaqb;->k(Laoy;)V

    .line 320
    .line 321
    .line 322
    goto :goto_1

    .line 323
    :cond_8
    move-object v0, p0

    .line 324
    check-cast v0, Lams;

    .line 325
    .line 326
    iget-object v1, v0, Lams;->a:Ljava/lang/Object;

    .line 327
    .line 328
    monitor-enter v1

    .line 329
    :try_start_1
    move-object v2, p0

    .line 330
    check-cast v2, Lams;

    .line 331
    .line 332
    iget v2, v2, Lams;->b:I

    .line 333
    .line 334
    add-int/2addr v2, v3

    .line 335
    check-cast p0, Lams;

    .line 336
    .line 337
    iput v2, p0, Lams;->b:I

    .line 338
    .line 339
    monitor-exit v1
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 340
    invoke-virtual {v0, p1}, Lams;->l(Lars;)V

    .line 341
    .line 342
    .line 343
    goto :goto_1

    .line 344
    :goto_0
    :try_start_2
    monitor-exit v1
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 345
    throw p0

    .line 346
    :catchall_0
    move-exception p0

    .line 347
    goto :goto_0

    .line 348
    :cond_9
    iget-object p0, p0, Laog;->a:Ljava/lang/Object;

    .line 349
    .line 350
    :try_start_3
    invoke-interface {p1}, Lars;->f()Lamm;

    .line 351
    .line 352
    .line 353
    move-result-object p1

    .line 354
    if-eqz p1, :cond_b

    .line 355
    .line 356
    move-object v0, p0

    .line 357
    check-cast v0, Laaqb;

    .line 358
    .line 359
    iget-object v0, v0, Laaqb;->g:Ljava/lang/Object;

    .line 360
    .line 361
    if-nez v0, :cond_a

    .line 362
    .line 363
    const-string p0, "CaptureNode"

    .line 364
    .line 365
    const-string v0, "Postview image is closed due to request completed or aborted"

    .line 366
    .line 367
    invoke-static {p0, v0}, Lamq;->d(Ljava/lang/String;Ljava/lang/String;)V

    .line 368
    .line 369
    .line 370
    invoke-interface {p1}, Lamm;->close()V

    .line 371
    .line 372
    .line 373
    goto :goto_1

    .line 374
    :cond_a
    move-object v0, p0

    .line 375
    check-cast v0, Laaqb;

    .line 376
    .line 377
    iget-object v0, v0, Laaqb;->a:Ljava/lang/Object;

    .line 378
    .line 379
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 380
    .line 381
    .line 382
    move-result-object v0

    .line 383
    check-cast v0, Laot;

    .line 384
    .line 385
    iget-object v0, v0, Laot;->b:Lawh;

    .line 386
    .line 387
    check-cast p0, Laaqb;

    .line 388
    .line 389
    iget-object p0, p0, Laaqb;->g:Ljava/lang/Object;

    .line 390
    .line 391
    new-instance v1, Laou;

    .line 392
    .line 393
    check-cast p0, Laow;

    .line 394
    .line 395
    invoke-direct {v1, p0, p1}, Laou;-><init>(Laow;Lamm;)V

    .line 396
    .line 397
    .line 398
    invoke-virtual {v0, v1}, Lawh;->accept(Ljava/lang/Object;)V
    :try_end_3
    .catch Ljava/lang/IllegalStateException; {:try_start_3 .. :try_end_3} :catch_1

    .line 399
    .line 400
    .line 401
    goto :goto_1

    .line 402
    :catch_1
    move-exception p0

    .line 403
    const-string p1, "CaptureNode"

    .line 404
    .line 405
    const-string v0, "Failed to acquire latest image of postview"

    .line 406
    .line 407
    invoke-static {p1, v0, p0}, Lamq;->b(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 408
    .line 409
    .line 410
    :cond_b
    :goto_1
    return-void
.end method
