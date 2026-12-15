.class public final synthetic Lckv;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lacxs;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Lckv;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    const-string p1, "SELECT DISTINCT work_spec_id FROM SystemIdInfo"

    .line 7
    .line 8
    iput-object p1, p0, Lckv;->a:Ljava/lang/Object;

    .line 9
    .line 10
    return-void
.end method

.method public synthetic constructor <init>(I[B)V
    .locals 0

    .line 11
    iput p1, p0, Lckv;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    const-string p1, "DELETE FROM WorkProgress"

    iput-object p1, p0, Lckv;->a:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(I[C)V
    .locals 0

    .line 12
    iput p1, p0, Lckv;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    const-string p1, "SELECT * FROM workspec WHERE state IN (0, 1) AND schedule_requested_at<>-1"

    iput-object p1, p0, Lckv;->a:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(I[F)V
    .locals 0

    .line 13
    iput p1, p0, Lckv;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    const-string p1, "SELECT * FROM workspec WHERE state=0 AND schedule_requested_at=-1 AND LENGTH(content_uri_triggers)<>0 ORDER BY last_enqueue_time"

    iput-object p1, p0, Lckv;->a:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(I[I)V
    .locals 0

    .line 14
    iput p1, p0, Lckv;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    const-string p1, "SELECT COUNT(*) > 0 FROM workspec WHERE state NOT IN (2, 3, 5) LIMIT 1"

    iput-object p1, p0, Lckv;->a:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(I[S)V
    .locals 0

    .line 15
    iput p1, p0, Lckv;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    const-string p1, "Select COUNT(*) FROM workspec WHERE LENGTH(content_uri_triggers)<>0 AND state NOT IN (2, 3, 5)"

    iput-object p1, p0, Lckv;->a:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(I[Z)V
    .locals 0

    .line 16
    iput p1, p0, Lckv;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    const-string p1, "UPDATE workspec SET schedule_requested_at=-1 WHERE state NOT IN (2, 3, 5)"

    iput-object p1, p0, Lckv;->a:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 17
    iput p2, p0, Lckv;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lckv;->a:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 7

    .line 1
    iget v0, p0, Lckv;->$cid:I

    .line 2
    .line 3
    const v1, 0x7f170194

    .line 4
    .line 5
    .line 6
    const-string v2, "_connection"

    .line 7
    .line 8
    const/4 v3, 0x0

    .line 9
    const/4 v4, 0x1

    .line 10
    const v5, 0x7f170196

    .line 11
    .line 12
    .line 13
    const-string v6, "$this$item"

    .line 14
    .line 15
    packed-switch v0, :pswitch_data_0

    .line 16
    .line 17
    .line 18
    check-cast p1, Lexx;

    .line 19
    .line 20
    if-nez p1, :cond_16

    .line 21
    .line 22
    invoke-static {v6}, Lacyo;->i(Ljava/lang/String;)V

    .line 23
    .line 24
    .line 25
    goto/16 :goto_2

    .line 26
    .line 27
    :pswitch_0
    check-cast p1, Lexx;

    .line 28
    .line 29
    if-nez p1, :cond_0

    .line 30
    .line 31
    invoke-static {v6}, Lacyo;->i(Ljava/lang/String;)V

    .line 32
    .line 33
    .line 34
    :cond_0
    iput-boolean v4, p1, Lexx;->c:Z

    .line 35
    .line 36
    invoke-virtual {p1, v5}, Lexx;->a(I)V

    .line 37
    .line 38
    .line 39
    const p0, 0x7f17015a

    .line 40
    .line 41
    .line 42
    invoke-virtual {p1, p0}, Lexx;->a(I)V

    .line 43
    .line 44
    .line 45
    sget-object p0, Lactx;->a:Lactx;

    .line 46
    .line 47
    return-object p0

    .line 48
    :pswitch_1
    check-cast p1, Lexx;

    .line 49
    .line 50
    if-nez p1, :cond_1

    .line 51
    .line 52
    invoke-static {v6}, Lacyo;->i(Ljava/lang/String;)V

    .line 53
    .line 54
    .line 55
    :cond_1
    iput-boolean v4, p1, Lexx;->c:Z

    .line 56
    .line 57
    invoke-virtual {p1, v5}, Lexx;->a(I)V

    .line 58
    .line 59
    .line 60
    const p0, 0x7f170159

    .line 61
    .line 62
    .line 63
    invoke-virtual {p1, p0}, Lexx;->a(I)V

    .line 64
    .line 65
    .line 66
    sget-object p0, Lactx;->a:Lactx;

    .line 67
    .line 68
    return-object p0

    .line 69
    :pswitch_2
    check-cast p1, Lexx;

    .line 70
    .line 71
    if-nez p1, :cond_2

    .line 72
    .line 73
    invoke-static {v6}, Lacyo;->i(Ljava/lang/String;)V

    .line 74
    .line 75
    .line 76
    :cond_2
    iput-boolean v4, p1, Lexx;->c:Z

    .line 77
    .line 78
    const-string p0, "GB"

    .line 79
    .line 80
    iput-object p0, p1, Lexx;->d:Ljava/lang/String;

    .line 81
    .line 82
    invoke-virtual {p1, v5}, Lexx;->a(I)V

    .line 83
    .line 84
    .line 85
    const p0, 0x7f170158

    .line 86
    .line 87
    .line 88
    invoke-virtual {p1, p0}, Lexx;->a(I)V

    .line 89
    .line 90
    .line 91
    sget-object p0, Lactx;->a:Lactx;

    .line 92
    .line 93
    return-object p0

    .line 94
    :pswitch_3
    check-cast p1, Lexx;

    .line 95
    .line 96
    if-nez p1, :cond_3

    .line 97
    .line 98
    invoke-static {v6}, Lacyo;->i(Ljava/lang/String;)V

    .line 99
    .line 100
    .line 101
    :cond_3
    iput-boolean v4, p1, Lexx;->c:Z

    .line 102
    .line 103
    invoke-virtual {p1, v5}, Lexx;->a(I)V

    .line 104
    .line 105
    .line 106
    const p0, 0x7f170157

    .line 107
    .line 108
    .line 109
    invoke-virtual {p1, p0}, Lexx;->a(I)V

    .line 110
    .line 111
    .line 112
    sget-object p0, Lactx;->a:Lactx;

    .line 113
    .line 114
    return-object p0

    .line 115
    :pswitch_4
    check-cast p1, Lexx;

    .line 116
    .line 117
    if-nez p1, :cond_4

    .line 118
    .line 119
    invoke-static {v6}, Lacyo;->i(Ljava/lang/String;)V

    .line 120
    .line 121
    .line 122
    :cond_4
    iput-boolean v4, p1, Lexx;->c:Z

    .line 123
    .line 124
    const-string p0, "\u03bb"

    .line 125
    .line 126
    iput-object p0, p1, Lexx;->d:Ljava/lang/String;

    .line 127
    .line 128
    const p0, 0x7f170155

    .line 129
    .line 130
    .line 131
    invoke-virtual {p1, p0}, Lexx;->a(I)V

    .line 132
    .line 133
    .line 134
    invoke-virtual {p1, v1}, Lexx;->a(I)V

    .line 135
    .line 136
    .line 137
    const p0, 0x7f170153

    .line 138
    .line 139
    .line 140
    invoke-virtual {p1, p0}, Lexx;->a(I)V

    .line 141
    .line 142
    .line 143
    sget-object p0, Lactx;->a:Lactx;

    .line 144
    .line 145
    return-object p0

    .line 146
    :pswitch_5
    check-cast p1, Lexx;

    .line 147
    .line 148
    if-nez p1, :cond_5

    .line 149
    .line 150
    invoke-static {v6}, Lacyo;->i(Ljava/lang/String;)V

    .line 151
    .line 152
    .line 153
    :cond_5
    invoke-virtual {p1, v5}, Lexx;->a(I)V

    .line 154
    .line 155
    .line 156
    const p0, 0x7f170063

    .line 157
    .line 158
    .line 159
    invoke-virtual {p1, p0}, Lexx;->a(I)V

    .line 160
    .line 161
    .line 162
    sget-object p0, Lactx;->a:Lactx;

    .line 163
    .line 164
    return-object p0

    .line 165
    :pswitch_6
    check-cast p1, Lexx;

    .line 166
    .line 167
    if-nez p1, :cond_6

    .line 168
    .line 169
    invoke-static {v6}, Lacyo;->i(Ljava/lang/String;)V

    .line 170
    .line 171
    .line 172
    :cond_6
    invoke-virtual {p1, v5}, Lexx;->a(I)V

    .line 173
    .line 174
    .line 175
    const p0, 0x7f1700e4

    .line 176
    .line 177
    .line 178
    invoke-virtual {p1, p0}, Lexx;->a(I)V

    .line 179
    .line 180
    .line 181
    sget-object p0, Lactx;->a:Lactx;

    .line 182
    .line 183
    return-object p0

    .line 184
    :pswitch_7
    check-cast p1, Lexx;

    .line 185
    .line 186
    if-nez p1, :cond_7

    .line 187
    .line 188
    invoke-static {v6}, Lacyo;->i(Ljava/lang/String;)V

    .line 189
    .line 190
    .line 191
    :cond_7
    invoke-virtual {p1, v5}, Lexx;->a(I)V

    .line 192
    .line 193
    .line 194
    const p0, 0x7f170146

    .line 195
    .line 196
    .line 197
    invoke-virtual {p1, p0}, Lexx;->a(I)V

    .line 198
    .line 199
    .line 200
    sget-object p0, Lactx;->a:Lactx;

    .line 201
    .line 202
    return-object p0

    .line 203
    :pswitch_8
    check-cast p1, Lexx;

    .line 204
    .line 205
    if-nez p1, :cond_8

    .line 206
    .line 207
    invoke-static {v6}, Lacyo;->i(Ljava/lang/String;)V

    .line 208
    .line 209
    .line 210
    :cond_8
    invoke-virtual {p1, v5}, Lexx;->a(I)V

    .line 211
    .line 212
    .line 213
    const p0, 0x7f170141

    .line 214
    .line 215
    .line 216
    invoke-virtual {p1, p0}, Lexx;->a(I)V

    .line 217
    .line 218
    .line 219
    sget-object p0, Lactx;->a:Lactx;

    .line 220
    .line 221
    return-object p0

    .line 222
    :pswitch_9
    check-cast p1, Lexx;

    .line 223
    .line 224
    if-nez p1, :cond_9

    .line 225
    .line 226
    invoke-static {v6}, Lacyo;->i(Ljava/lang/String;)V

    .line 227
    .line 228
    .line 229
    :cond_9
    const p0, 0x7f170140

    .line 230
    .line 231
    .line 232
    const v0, 0x7f170143

    .line 233
    .line 234
    .line 235
    filled-new-array {p0, v0}, [I

    .line 236
    .line 237
    .line 238
    move-result-object p0

    .line 239
    invoke-virtual {p1, p0}, Lexx;->b([I)V

    .line 240
    .line 241
    .line 242
    invoke-virtual {p1, v1}, Lexx;->a(I)V

    .line 243
    .line 244
    .line 245
    sget-object p0, Lactx;->a:Lactx;

    .line 246
    .line 247
    return-object p0

    .line 248
    :pswitch_a
    check-cast p1, Lexx;

    .line 249
    .line 250
    if-nez p1, :cond_a

    .line 251
    .line 252
    invoke-static {v6}, Lacyo;->i(Ljava/lang/String;)V

    .line 253
    .line 254
    .line 255
    :cond_a
    invoke-virtual {p1, v5}, Lexx;->a(I)V

    .line 256
    .line 257
    .line 258
    const p0, 0x7f17013e

    .line 259
    .line 260
    .line 261
    invoke-virtual {p1, p0}, Lexx;->a(I)V

    .line 262
    .line 263
    .line 264
    sget-object p0, Lactx;->a:Lactx;

    .line 265
    .line 266
    return-object p0

    .line 267
    :pswitch_b
    check-cast p1, Lclq;

    .line 268
    .line 269
    iget-object p0, p0, Lckv;->a:Ljava/lang/Object;

    .line 270
    .line 271
    check-cast p0, Ljava/lang/String;

    .line 272
    .line 273
    invoke-static {p0, p1}, Lgna;->I(Ljava/lang/String;Lclq;)Ljava/util/List;

    .line 274
    .line 275
    .line 276
    move-result-object p0

    .line 277
    return-object p0

    .line 278
    :pswitch_c
    check-cast p1, Lclq;

    .line 279
    .line 280
    if-nez p1, :cond_b

    .line 281
    .line 282
    invoke-static {v2}, Lacyo;->i(Ljava/lang/String;)V

    .line 283
    .line 284
    .line 285
    :cond_b
    iget-object p0, p0, Lckv;->a:Ljava/lang/Object;

    .line 286
    .line 287
    check-cast p0, Ljava/lang/String;

    .line 288
    .line 289
    invoke-virtual {p1, p0}, Lclq;->a(Ljava/lang/String;)Lckx;

    .line 290
    .line 291
    .line 292
    move-result-object p0

    .line 293
    :try_start_0
    invoke-interface {p0}, Lckx;->m()Z

    .line 294
    .line 295
    .line 296
    invoke-static {p1}, Lccz;->r(Lclq;)I

    .line 297
    .line 298
    .line 299
    move-result p1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 300
    invoke-interface {p0}, Lckx;->close()V

    .line 301
    .line 302
    .line 303
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 304
    .line 305
    .line 306
    move-result-object p0

    .line 307
    return-object p0

    .line 308
    :catchall_0
    move-exception p1

    .line 309
    invoke-interface {p0}, Lckx;->close()V

    .line 310
    .line 311
    .line 312
    throw p1

    .line 313
    :pswitch_d
    check-cast p1, Lclq;

    .line 314
    .line 315
    if-nez p1, :cond_c

    .line 316
    .line 317
    invoke-static {v2}, Lacyo;->i(Ljava/lang/String;)V

    .line 318
    .line 319
    .line 320
    :cond_c
    iget-object p0, p0, Lckv;->a:Ljava/lang/Object;

    .line 321
    .line 322
    check-cast p0, Ljava/lang/String;

    .line 323
    .line 324
    invoke-virtual {p1, p0}, Lclq;->a(Ljava/lang/String;)Lckx;

    .line 325
    .line 326
    .line 327
    move-result-object p0

    .line 328
    :try_start_1
    invoke-interface {p0}, Lckx;->m()Z

    .line 329
    .line 330
    .line 331
    move-result p1

    .line 332
    if-eqz p1, :cond_d

    .line 333
    .line 334
    invoke-interface {p0, v3}, Lckx;->c(I)J

    .line 335
    .line 336
    .line 337
    move-result-wide v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 338
    long-to-int p1, v0

    .line 339
    if-eqz p1, :cond_d

    .line 340
    .line 341
    move v3, v4

    .line 342
    :cond_d
    invoke-interface {p0}, Lckx;->close()V

    .line 343
    .line 344
    .line 345
    invoke-static {v3}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 346
    .line 347
    .line 348
    move-result-object p0

    .line 349
    return-object p0

    .line 350
    :catchall_1
    move-exception p1

    .line 351
    invoke-interface {p0}, Lckx;->close()V

    .line 352
    .line 353
    .line 354
    throw p1

    .line 355
    :pswitch_e
    check-cast p1, Lclq;

    .line 356
    .line 357
    if-nez p1, :cond_e

    .line 358
    .line 359
    invoke-static {v2}, Lacyo;->i(Ljava/lang/String;)V

    .line 360
    .line 361
    .line 362
    :cond_e
    iget-object p0, p0, Lckv;->a:Ljava/lang/Object;

    .line 363
    .line 364
    check-cast p0, Ljava/lang/String;

    .line 365
    .line 366
    invoke-virtual {p1, p0}, Lclq;->a(Ljava/lang/String;)Lckx;

    .line 367
    .line 368
    .line 369
    move-result-object p0

    .line 370
    :try_start_2
    invoke-interface {p0}, Lckx;->m()Z

    .line 371
    .line 372
    .line 373
    move-result p1

    .line 374
    if-eqz p1, :cond_f

    .line 375
    .line 376
    invoke-interface {p0, v3}, Lckx;->c(I)J

    .line 377
    .line 378
    .line 379
    move-result-wide v0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_2

    .line 380
    long-to-int v3, v0

    .line 381
    :cond_f
    invoke-interface {p0}, Lckx;->close()V

    .line 382
    .line 383
    .line 384
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 385
    .line 386
    .line 387
    move-result-object p0

    .line 388
    return-object p0

    .line 389
    :catchall_2
    move-exception p1

    .line 390
    invoke-interface {p0}, Lckx;->close()V

    .line 391
    .line 392
    .line 393
    throw p1

    .line 394
    :pswitch_f
    check-cast p1, Lclq;

    .line 395
    .line 396
    iget-object p0, p0, Lckv;->a:Ljava/lang/Object;

    .line 397
    .line 398
    check-cast p0, Ljava/lang/String;

    .line 399
    .line 400
    invoke-static {p0, p1}, Lgna;->I(Ljava/lang/String;Lclq;)Ljava/util/List;

    .line 401
    .line 402
    .line 403
    move-result-object p0

    .line 404
    return-object p0

    .line 405
    :pswitch_10
    check-cast p1, Lclq;

    .line 406
    .line 407
    if-nez p1, :cond_10

    .line 408
    .line 409
    invoke-static {v2}, Lacyo;->i(Ljava/lang/String;)V

    .line 410
    .line 411
    .line 412
    :cond_10
    iget-object p0, p0, Lckv;->a:Ljava/lang/Object;

    .line 413
    .line 414
    check-cast p0, Ljava/lang/String;

    .line 415
    .line 416
    invoke-virtual {p1, p0}, Lclq;->a(Ljava/lang/String;)Lckx;

    .line 417
    .line 418
    .line 419
    move-result-object p0

    .line 420
    :try_start_3
    invoke-interface {p0}, Lckx;->m()Z
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_3

    .line 421
    .line 422
    .line 423
    invoke-interface {p0}, Lckx;->close()V

    .line 424
    .line 425
    .line 426
    goto/16 :goto_1

    .line 427
    .line 428
    :catchall_3
    move-exception p1

    .line 429
    invoke-interface {p0}, Lckx;->close()V

    .line 430
    .line 431
    .line 432
    throw p1

    .line 433
    :pswitch_11
    check-cast p1, Lclq;

    .line 434
    .line 435
    if-nez p1, :cond_11

    .line 436
    .line 437
    invoke-static {v2}, Lacyo;->i(Ljava/lang/String;)V

    .line 438
    .line 439
    .line 440
    :cond_11
    iget-object p0, p0, Lckv;->a:Ljava/lang/Object;

    .line 441
    .line 442
    check-cast p0, Ljava/lang/String;

    .line 443
    .line 444
    invoke-virtual {p1, p0}, Lclq;->a(Ljava/lang/String;)Lckx;

    .line 445
    .line 446
    .line 447
    move-result-object p0

    .line 448
    :try_start_4
    new-instance p1, Ljava/util/ArrayList;

    .line 449
    .line 450
    invoke-direct {p1}, Ljava/util/ArrayList;-><init>()V

    .line 451
    .line 452
    .line 453
    :goto_0
    invoke-interface {p0}, Lckx;->m()Z

    .line 454
    .line 455
    .line 456
    move-result v0

    .line 457
    if-eqz v0, :cond_12

    .line 458
    .line 459
    invoke-interface {p0, v3}, Lckx;->e(I)Ljava/lang/String;

    .line 460
    .line 461
    .line 462
    move-result-object v0

    .line 463
    invoke-interface {p1, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_4

    .line 464
    .line 465
    .line 466
    goto :goto_0

    .line 467
    :cond_12
    invoke-interface {p0}, Lckx;->close()V

    .line 468
    .line 469
    .line 470
    move-object p0, p1

    .line 471
    goto :goto_3

    .line 472
    :catchall_4
    move-exception p1

    .line 473
    invoke-interface {p0}, Lckx;->close()V

    .line 474
    .line 475
    .line 476
    throw p1

    .line 477
    :pswitch_12
    check-cast p1, Ljava/lang/Throwable;

    .line 478
    .line 479
    iget-object p0, p0, Lckv;->a:Ljava/lang/Object;

    .line 480
    .line 481
    if-eqz p1, :cond_13

    .line 482
    .line 483
    move-object v0, p0

    .line 484
    check-cast v0, Lbua;

    .line 485
    .line 486
    iget-object v0, v0, Lbua;->i:Llhc;

    .line 487
    .line 488
    new-instance v1, Lbul;

    .line 489
    .line 490
    invoke-direct {v1, p1}, Lbul;-><init>(Ljava/lang/Throwable;)V

    .line 491
    .line 492
    .line 493
    invoke-virtual {v0, v1}, Llhc;->w(Lbut;)Lbut;

    .line 494
    .line 495
    .line 496
    :cond_13
    check-cast p0, Lbua;

    .line 497
    .line 498
    iget-object p1, p0, Lbua;->e:Lacth;

    .line 499
    .line 500
    invoke-interface {p1}, Lacth;->b()Z

    .line 501
    .line 502
    .line 503
    move-result p1

    .line 504
    if-eqz p1, :cond_14

    .line 505
    .line 506
    invoke-virtual {p0}, Lbua;->i()Lbui;

    .line 507
    .line 508
    .line 509
    move-result-object p0

    .line 510
    iget-object p1, p0, Lbui;->b:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 511
    .line 512
    invoke-virtual {p1, v4}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 513
    .line 514
    .line 515
    iget-object p0, p0, Lbui;->a:Lacxh;

    .line 516
    .line 517
    invoke-interface {p0}, Lacxh;->a()Ljava/lang/Object;

    .line 518
    .line 519
    .line 520
    :cond_14
    sget-object p0, Lactx;->a:Lactx;

    .line 521
    .line 522
    goto :goto_3

    .line 523
    :pswitch_13
    check-cast p1, Ljava/lang/String;

    .line 524
    .line 525
    const-string v0, "it"

    .line 526
    .line 527
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 528
    .line 529
    .line 530
    iget-object p0, p0, Lckv;->a:Ljava/lang/Object;

    .line 531
    .line 532
    check-cast p0, Lniv;

    .line 533
    .line 534
    iget-object p0, p0, Lniv;->d:Ljava/lang/Object;

    .line 535
    .line 536
    check-cast p0, Lckw;

    .line 537
    .line 538
    iget-boolean p0, p0, Lckw;->b:Z

    .line 539
    .line 540
    if-eqz p0, :cond_15

    .line 541
    .line 542
    :goto_1
    sget-object p0, Lactx;->a:Lactx;

    .line 543
    .line 544
    goto :goto_3

    .line 545
    :cond_15
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 546
    .line 547
    const-string p1, "You can \'consumeRestoredStateForKey\' only after the corresponding component has moved to the \'CREATED\' state"

    .line 548
    .line 549
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 550
    .line 551
    .line 552
    throw p0

    .line 553
    :cond_16
    :goto_2
    const p0, 0x7f170079

    .line 554
    .line 555
    .line 556
    invoke-virtual {p1, p0}, Lexx;->a(I)V

    .line 557
    .line 558
    .line 559
    sget-object p0, Lactx;->a:Lactx;

    .line 560
    .line 561
    :goto_3
    return-object p0

    .line 562
    nop

    .line 563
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
