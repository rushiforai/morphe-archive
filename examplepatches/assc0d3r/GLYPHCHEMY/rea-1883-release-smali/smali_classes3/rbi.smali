.class public final synthetic Lrbi;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lacxh;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method public synthetic constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Lrbi;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a()Ljava/lang/Object;
    .locals 11

    .line 1
    iget p0, p0, Lrbi;->$cid:I

    .line 2
    .line 3
    const/4 v0, 0x1

    .line 4
    const/4 v1, 0x0

    .line 5
    const/4 v2, 0x2

    .line 6
    packed-switch p0, :pswitch_data_0

    .line 7
    .line 8
    .line 9
    sget-object p0, Lswb;->a:Lswa;

    .line 10
    .line 11
    const/4 p0, 0x3

    .line 12
    new-array p0, p0, [Laday;

    .line 13
    .line 14
    new-instance v3, Laday;

    .line 15
    .line 16
    sget-object v4, Lswb;->o:Ljava/util/Map;

    .line 17
    .line 18
    invoke-interface {v4}, Ljava/util/Map;->keySet()Ljava/util/Set;

    .line 19
    .line 20
    .line 21
    move-result-object v5

    .line 22
    const/4 v9, 0x0

    .line 23
    const/16 v10, 0x3e

    .line 24
    .line 25
    const-string v6, "|"

    .line 26
    .line 27
    const/4 v7, 0x0

    .line 28
    const/4 v8, 0x0

    .line 29
    invoke-static/range {v5 .. v10}, Lzws;->br(Ljava/lang/Iterable;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Lacxs;I)Ljava/lang/String;

    .line 30
    .line 31
    .line 32
    move-result-object v5

    .line 33
    new-instance v6, Ljava/lang/StringBuilder;

    .line 34
    .line 35
    const-string v7, "\n            (?:\u5728|\u5f9e)\n            ("

    .line 36
    .line 37
    invoke-direct {v6, v7}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 38
    .line 39
    .line 40
    invoke-virtual {v6, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 41
    .line 42
    .line 43
    const-string v5, ")\n            (?:\u4e2d\u522a\u6389|\u4e2d\u522a\u9664|\u4e2d\u79fb\u9664)\n            (.*)\n          "

    .line 44
    .line 45
    invoke-virtual {v6, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 46
    .line 47
    .line 48
    invoke-virtual {v6}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 49
    .line 50
    .line 51
    move-result-object v5

    .line 52
    invoke-static {v5}, Lswa;->b(Ljava/lang/String;)Ljava/lang/String;

    .line 53
    .line 54
    .line 55
    move-result-object v5

    .line 56
    invoke-direct {v3, v5}, Laday;-><init>(Ljava/lang/String;)V

    .line 57
    .line 58
    .line 59
    aput-object v3, p0, v1

    .line 60
    .line 61
    new-instance v1, Laday;

    .line 62
    .line 63
    invoke-interface {v4}, Ljava/util/Map;->keySet()Ljava/util/Set;

    .line 64
    .line 65
    .line 66
    move-result-object v5

    .line 67
    const-string v6, "|"

    .line 68
    .line 69
    const/4 v7, 0x0

    .line 70
    invoke-static/range {v5 .. v10}, Lzws;->br(Ljava/lang/Iterable;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Lacxs;I)Ljava/lang/String;

    .line 71
    .line 72
    .line 73
    move-result-object v3

    .line 74
    new-instance v5, Ljava/lang/StringBuilder;

    .line 75
    .line 76
    const-string v6, "\n            (?:\u522a\u6389|\u522a\u9664|\u79fb\u9664)\n            ("

    .line 77
    .line 78
    invoke-direct {v5, v6}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 79
    .line 80
    .line 81
    invoke-virtual {v5, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 82
    .line 83
    .line 84
    const-string v3, ")\n            (.*)\n        "

    .line 85
    .line 86
    invoke-virtual {v5, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 87
    .line 88
    .line 89
    invoke-virtual {v5}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 90
    .line 91
    .line 92
    move-result-object v3

    .line 93
    invoke-static {v3}, Lswa;->b(Ljava/lang/String;)Ljava/lang/String;

    .line 94
    .line 95
    .line 96
    move-result-object v3

    .line 97
    invoke-direct {v1, v3}, Laday;-><init>(Ljava/lang/String;)V

    .line 98
    .line 99
    .line 100
    aput-object v1, p0, v0

    .line 101
    .line 102
    new-instance v0, Laday;

    .line 103
    .line 104
    invoke-interface {v4}, Ljava/util/Map;->keySet()Ljava/util/Set;

    .line 105
    .line 106
    .line 107
    move-result-object v3

    .line 108
    const/16 v8, 0x3e

    .line 109
    .line 110
    const-string v4, "|"

    .line 111
    .line 112
    const/4 v5, 0x0

    .line 113
    const/4 v6, 0x0

    .line 114
    invoke-static/range {v3 .. v8}, Lzws;->br(Ljava/lang/Iterable;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Lacxs;I)Ljava/lang/String;

    .line 115
    .line 116
    .line 117
    move-result-object v1

    .line 118
    new-instance v3, Ljava/lang/StringBuilder;

    .line 119
    .line 120
    const-string v4, "\n            (?:\u5c07)\n            ("

    .line 121
    .line 122
    invoke-direct {v3, v4}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 123
    .line 124
    .line 125
    invoke-virtual {v3, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 126
    .line 127
    .line 128
    const-string v1, ")\n            (.*)\n            (?:\u522a\u6389|\u79fb\u9664)\n          "

    .line 129
    .line 130
    invoke-virtual {v3, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 131
    .line 132
    .line 133
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 134
    .line 135
    .line 136
    move-result-object v1

    .line 137
    invoke-static {v1}, Lswa;->b(Ljava/lang/String;)Ljava/lang/String;

    .line 138
    .line 139
    .line 140
    move-result-object v1

    .line 141
    invoke-direct {v0, v1}, Laday;-><init>(Ljava/lang/String;)V

    .line 142
    .line 143
    .line 144
    aput-object v0, p0, v2

    .line 145
    .line 146
    invoke-static {p0}, Lzws;->al([Ljava/lang/Object;)Ljava/util/List;

    .line 147
    .line 148
    .line 149
    move-result-object p0

    .line 150
    return-object p0

    .line 151
    :pswitch_0
    sget-object p0, Lswb;->a:Lswa;

    .line 152
    .line 153
    new-instance p0, Laday;

    .line 154
    .line 155
    sget-object v0, Lswb;->o:Ljava/util/Map;

    .line 156
    .line 157
    invoke-interface {v0}, Ljava/util/Map;->keySet()Ljava/util/Set;

    .line 158
    .line 159
    .line 160
    move-result-object v0

    .line 161
    const/4 v4, 0x0

    .line 162
    const/16 v5, 0x3e

    .line 163
    .line 164
    const-string v1, "|"

    .line 165
    .line 166
    const/4 v2, 0x0

    .line 167
    const/4 v3, 0x0

    .line 168
    invoke-static/range {v0 .. v5}, Lzws;->br(Ljava/lang/Iterable;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Lacxs;I)Ljava/lang/String;

    .line 169
    .line 170
    .line 171
    move-result-object v0

    .line 172
    new-instance v1, Ljava/lang/StringBuilder;

    .line 173
    .line 174
    const-string v2, "\n          (?:\u5728)\n          ("

    .line 175
    .line 176
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 177
    .line 178
    .line 179
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 180
    .line 181
    .line 182
    const-string v0, ")\n          (?:\u4e2d)?\n          (?:\u52a0\u5165)\n          (.*)\n        "

    .line 183
    .line 184
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 185
    .line 186
    .line 187
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 188
    .line 189
    .line 190
    move-result-object v0

    .line 191
    invoke-static {v0}, Lswa;->b(Ljava/lang/String;)Ljava/lang/String;

    .line 192
    .line 193
    .line 194
    move-result-object v0

    .line 195
    invoke-direct {p0, v0}, Laday;-><init>(Ljava/lang/String;)V

    .line 196
    .line 197
    .line 198
    return-object p0

    .line 199
    :pswitch_1
    sget-object p0, Lswb;->a:Lswa;

    .line 200
    .line 201
    new-instance p0, Laday;

    .line 202
    .line 203
    sget-object v0, Lswb;->o:Ljava/util/Map;

    .line 204
    .line 205
    invoke-interface {v0}, Ljava/util/Map;->keySet()Ljava/util/Set;

    .line 206
    .line 207
    .line 208
    move-result-object v0

    .line 209
    const/4 v4, 0x0

    .line 210
    const/16 v5, 0x3e

    .line 211
    .line 212
    const-string v1, "|"

    .line 213
    .line 214
    const/4 v2, 0x0

    .line 215
    const/4 v3, 0x0

    .line 216
    invoke-static/range {v0 .. v5}, Lzws;->br(Ljava/lang/Iterable;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Lacxs;I)Ljava/lang/String;

    .line 217
    .line 218
    .line 219
    move-result-object v0

    .line 220
    new-instance v1, Ljava/lang/StringBuilder;

    .line 221
    .line 222
    const-string v2, "\n          (?:\u65b0\u589e|\u52a0|\u5c07)\n          (.+?)\n          (?:\u65b0\u589e\u81f3|\u52a0\u5165|\u5230|\u81f3)\n          ("

    .line 223
    .line 224
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 225
    .line 226
    .line 227
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 228
    .line 229
    .line 230
    const-string v0, ")\n          (?:\u4e2d)?\n        "

    .line 231
    .line 232
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 233
    .line 234
    .line 235
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 236
    .line 237
    .line 238
    move-result-object v0

    .line 239
    invoke-static {v0}, Lswa;->b(Ljava/lang/String;)Ljava/lang/String;

    .line 240
    .line 241
    .line 242
    move-result-object v0

    .line 243
    invoke-direct {p0, v0}, Laday;-><init>(Ljava/lang/String;)V

    .line 244
    .line 245
    .line 246
    return-object p0

    .line 247
    :pswitch_2
    sget-object p0, Lswb;->a:Lswa;

    .line 248
    .line 249
    new-array p0, v2, [Laday;

    .line 250
    .line 251
    new-instance v2, Laday;

    .line 252
    .line 253
    sget-object v3, Lswb;->o:Ljava/util/Map;

    .line 254
    .line 255
    invoke-interface {v3}, Ljava/util/Map;->keySet()Ljava/util/Set;

    .line 256
    .line 257
    .line 258
    move-result-object v4

    .line 259
    const/4 v8, 0x0

    .line 260
    const/16 v9, 0x3e

    .line 261
    .line 262
    const-string v5, "|"

    .line 263
    .line 264
    const/4 v6, 0x0

    .line 265
    const/4 v7, 0x0

    .line 266
    invoke-static/range {v4 .. v9}, Lzws;->br(Ljava/lang/Iterable;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Lacxs;I)Ljava/lang/String;

    .line 267
    .line 268
    .line 269
    move-result-object v4

    .line 270
    new-instance v5, Ljava/lang/StringBuilder;

    .line 271
    .line 272
    const-string v6, "\n          (?:\u8a2d\u5b9a|\u66f4\u65b0|\u66f4\u6539|\u8a2d|\u5c07)\n          ("

    .line 273
    .line 274
    invoke-direct {v5, v6}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 275
    .line 276
    .line 277
    invoke-virtual {v5, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 278
    .line 279
    .line 280
    const-string v4, ")\n          (?:\u8a2d\u5b9a\u70ba|\u66f4\u65b0\u70ba|\u70ba)\n          (.*)\n        "

    .line 281
    .line 282
    invoke-virtual {v5, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 283
    .line 284
    .line 285
    invoke-virtual {v5}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 286
    .line 287
    .line 288
    move-result-object v4

    .line 289
    invoke-static {v4}, Lswa;->b(Ljava/lang/String;)Ljava/lang/String;

    .line 290
    .line 291
    .line 292
    move-result-object v4

    .line 293
    invoke-direct {v2, v4}, Laday;-><init>(Ljava/lang/String;)V

    .line 294
    .line 295
    .line 296
    aput-object v2, p0, v1

    .line 297
    .line 298
    new-instance v1, Laday;

    .line 299
    .line 300
    invoke-interface {v3}, Ljava/util/Map;->keySet()Ljava/util/Set;

    .line 301
    .line 302
    .line 303
    move-result-object v2

    .line 304
    const/4 v6, 0x0

    .line 305
    const/16 v7, 0x3e

    .line 306
    .line 307
    const-string v3, "|"

    .line 308
    .line 309
    const/4 v4, 0x0

    .line 310
    const/4 v5, 0x0

    .line 311
    invoke-static/range {v2 .. v7}, Lzws;->br(Ljava/lang/Iterable;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Lacxs;I)Ljava/lang/String;

    .line 312
    .line 313
    .line 314
    move-result-object v2

    .line 315
    new-instance v3, Ljava/lang/StringBuilder;

    .line 316
    .line 317
    const-string v4, "\n            ("

    .line 318
    .line 319
    invoke-direct {v3, v4}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 320
    .line 321
    .line 322
    invoke-virtual {v3, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 323
    .line 324
    .line 325
    const-string v2, ")\n            (?:\u70ba|\u662f)\n            (.*)\n          "

    .line 326
    .line 327
    invoke-virtual {v3, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 328
    .line 329
    .line 330
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 331
    .line 332
    .line 333
    move-result-object v2

    .line 334
    invoke-static {v2}, Lswa;->b(Ljava/lang/String;)Ljava/lang/String;

    .line 335
    .line 336
    .line 337
    move-result-object v2

    .line 338
    invoke-direct {v1, v2}, Laday;-><init>(Ljava/lang/String;)V

    .line 339
    .line 340
    .line 341
    aput-object v1, p0, v0

    .line 342
    .line 343
    invoke-static {p0}, Lzws;->al([Ljava/lang/Object;)Ljava/util/List;

    .line 344
    .line 345
    .line 346
    move-result-object p0

    .line 347
    return-object p0

    .line 348
    :pswitch_3
    sget-object p0, Lswb;->a:Lswa;

    .line 349
    .line 350
    new-instance p0, Laday;

    .line 351
    .line 352
    sget-object v0, Lswb;->o:Ljava/util/Map;

    .line 353
    .line 354
    invoke-interface {v0}, Ljava/util/Map;->keySet()Ljava/util/Set;

    .line 355
    .line 356
    .line 357
    move-result-object v0

    .line 358
    const/4 v4, 0x0

    .line 359
    const/16 v5, 0x3e

    .line 360
    .line 361
    const-string v1, "|"

    .line 362
    .line 363
    const/4 v2, 0x0

    .line 364
    const/4 v3, 0x0

    .line 365
    invoke-static/range {v0 .. v5}, Lzws;->br(Ljava/lang/Iterable;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Lacxs;I)Ljava/lang/String;

    .line 366
    .line 367
    .line 368
    move-result-object v0

    .line 369
    new-instance v1, Ljava/lang/StringBuilder;

    .line 370
    .line 371
    const-string v2, "\n            (?:\u522a|\u522a\u6389|\u522a\u7a7a|\u522a\u9664|\u6368\u68c4|\u6e05|\u6e05\u6389|\u6e05\u7a7a|\u6e05\u9664|\u79fb\u9664|\u9664\u6389)\n            ("

    .line 372
    .line 373
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 374
    .line 375
    .line 376
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 377
    .line 378
    .line 379
    const-string v0, ")\n          "

    .line 380
    .line 381
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 382
    .line 383
    .line 384
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 385
    .line 386
    .line 387
    move-result-object v0

    .line 388
    invoke-static {v0}, Lswa;->b(Ljava/lang/String;)Ljava/lang/String;

    .line 389
    .line 390
    .line 391
    move-result-object v0

    .line 392
    invoke-direct {p0, v0}, Laday;-><init>(Ljava/lang/String;)V

    .line 393
    .line 394
    .line 395
    invoke-static {p0}, Lzws;->aj(Ljava/lang/Object;)Ljava/util/List;

    .line 396
    .line 397
    .line 398
    move-result-object p0

    .line 399
    return-object p0

    .line 400
    :pswitch_4
    sget-object p0, Lswb;->a:Lswa;

    .line 401
    .line 402
    new-instance p0, Laday;

    .line 403
    .line 404
    sget-object v0, Lswb;->o:Ljava/util/Map;

    .line 405
    .line 406
    invoke-interface {v0}, Ljava/util/Map;->keySet()Ljava/util/Set;

    .line 407
    .line 408
    .line 409
    move-result-object v0

    .line 410
    const/4 v4, 0x0

    .line 411
    const/16 v5, 0x3e

    .line 412
    .line 413
    const-string v1, "|"

    .line 414
    .line 415
    const/4 v2, 0x0

    .line 416
    const/4 v3, 0x0

    .line 417
    invoke-static/range {v0 .. v5}, Lzws;->br(Ljava/lang/Iterable;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Lacxs;I)Ljava/lang/String;

    .line 418
    .line 419
    .line 420
    move-result-object v0

    .line 421
    new-instance v1, Ljava/lang/StringBuilder;

    .line 422
    .line 423
    const-string v2, "\n            (?:\u5230|\u79fb\u5230|\u79fb\u52d5\u6e38\u6a19|\u79fb\u52d5\u6e38\u6a19\u81f3|\u79fb\u52d5\u81f3|\u79fb\u81f3|\u65b0\u589e|\u81f3)\n            ("

    .line 424
    .line 425
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 426
    .line 427
    .line 428
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 429
    .line 430
    .line 431
    const-string v0, ")\n            (?:\u6b04\u4f4d)?\n          "

    .line 432
    .line 433
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 434
    .line 435
    .line 436
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 437
    .line 438
    .line 439
    move-result-object v0

    .line 440
    invoke-static {v0}, Lswa;->b(Ljava/lang/String;)Ljava/lang/String;

    .line 441
    .line 442
    .line 443
    move-result-object v0

    .line 444
    invoke-direct {p0, v0}, Laday;-><init>(Ljava/lang/String;)V

    .line 445
    .line 446
    .line 447
    invoke-static {p0}, Lzws;->aj(Ljava/lang/Object;)Ljava/util/List;

    .line 448
    .line 449
    .line 450
    move-result-object p0

    .line 451
    return-object p0

    .line 452
    :pswitch_5
    sget-object p0, Lswb;->a:Lswa;

    .line 453
    .line 454
    new-array p0, v2, [Laday;

    .line 455
    .line 456
    new-instance v2, Laday;

    .line 457
    .line 458
    const-string v3, "\n            (?:\u5728\u6e05\u55ae\u4e2d\u5c07|\u6e05\u55ae\u4e2d)\n            (.+?)\n            (?:\u5217\u70ba\u5df2\u5b8c\u6210|\u5df2\u5b8c\u6210|\u52fe\u8d77\u4f86|\u5283\u6389|\u52fe\u6389|\u6253\u52fe)\n          "

    .line 459
    .line 460
    invoke-static {v3}, Lswa;->b(Ljava/lang/String;)Ljava/lang/String;

    .line 461
    .line 462
    .line 463
    move-result-object v3

    .line 464
    invoke-direct {v2, v3}, Laday;-><init>(Ljava/lang/String;)V

    .line 465
    .line 466
    .line 467
    aput-object v2, p0, v1

    .line 468
    .line 469
    new-instance v1, Laday;

    .line 470
    .line 471
    const-string v2, "\n            (?:\u5728\u6e05\u55ae\u4e2d\u5283\u6389|\u5728\u6e05\u55ae\u4e2d\u52fe\u6389|\u5f9e\u6e05\u55ae\u4e2d\u5283\u6389|\u5f9e\u6e05\u55ae\u4e2d\u52fe\u6389|\u6253\u52fe|\u52fe)\n            (.+?)\n          "

    .line 472
    .line 473
    invoke-static {v2}, Lswa;->b(Ljava/lang/String;)Ljava/lang/String;

    .line 474
    .line 475
    .line 476
    move-result-object v2

    .line 477
    invoke-direct {v1, v2}, Laday;-><init>(Ljava/lang/String;)V

    .line 478
    .line 479
    .line 480
    aput-object v1, p0, v0

    .line 481
    .line 482
    invoke-static {p0}, Lzws;->al([Ljava/lang/Object;)Ljava/util/List;

    .line 483
    .line 484
    .line 485
    move-result-object p0

    .line 486
    return-object p0

    .line 487
    :pswitch_6
    sget-object p0, Lswb;->a:Lswa;

    .line 488
    .line 489
    new-array p0, v2, [Laday;

    .line 490
    .line 491
    new-instance v2, Laday;

    .line 492
    .line 493
    const-string v3, "\n           (?:\u5c07)\n           (.+?)\n           (?:\u5f9e\u6e05\u55ae\u4e2d\u522a\u9664|\u5f9e\u6e05\u55ae\u4e2d\u79fb\u9664|\u5f9e\u6e05\u55ae\u4e2d\u522a\u6389|\u5f9e\u76ee\u524d\u6e05\u55ae\u4e2d\u522a\u9664|\u5f9e\u76ee\u524d\u6e05\u55ae\u4e2d\u79fb\u9664|\u5f9e\u76ee\u524d\u6e05\u55ae\u4e2d\u522a\u6389)\n          "

    .line 494
    .line 495
    invoke-static {v3}, Lswa;->b(Ljava/lang/String;)Ljava/lang/String;

    .line 496
    .line 497
    .line 498
    move-result-object v3

    .line 499
    invoke-direct {v2, v3}, Laday;-><init>(Ljava/lang/String;)V

    .line 500
    .line 501
    .line 502
    aput-object v2, p0, v1

    .line 503
    .line 504
    new-instance v1, Laday;

    .line 505
    .line 506
    const-string v2, "\n            (?:\u522a\u6389|\u522a\u9664|\u5728\u6e05\u55ae\u4e2d\u522a\u6389|\u5728\u6e05\u55ae\u4e2d\u522a\u9664|\u5728\u6e05\u55ae\u4e2d\u79fb\u9664|\u5728\u76ee\u524d\u6e05\u55ae\u4e2d\u522a\u6389|\u5728\u76ee\u524d\u6e05\u55ae\u4e2d\u522a\u9664|\u5728\u76ee\u524d\u6e05\u55ae\u4e2d\u79fb\u9664|\u79fb\u9664)\n            (.+?)\n          "

    .line 507
    .line 508
    invoke-static {v2}, Lswa;->b(Ljava/lang/String;)Ljava/lang/String;

    .line 509
    .line 510
    .line 511
    move-result-object v2

    .line 512
    invoke-direct {v1, v2}, Laday;-><init>(Ljava/lang/String;)V

    .line 513
    .line 514
    .line 515
    aput-object v1, p0, v0

    .line 516
    .line 517
    invoke-static {p0}, Lzws;->al([Ljava/lang/Object;)Ljava/util/List;

    .line 518
    .line 519
    .line 520
    move-result-object p0

    .line 521
    return-object p0

    .line 522
    :pswitch_7
    sget-object p0, Lswb;->a:Lswa;

    .line 523
    .line 524
    new-instance p0, Laday;

    .line 525
    .line 526
    const-string v0, "\n          (?:\u52a0\u5165|\u65b0\u589e|\u52a0)\n          (.+?)\n          (?:\u81f3\u6e05\u55ae)?\n        "

    .line 527
    .line 528
    invoke-static {v0}, Lswa;->b(Ljava/lang/String;)Ljava/lang/String;

    .line 529
    .line 530
    .line 531
    move-result-object v0

    .line 532
    invoke-direct {p0, v0}, Laday;-><init>(Ljava/lang/String;)V

    .line 533
    .line 534
    .line 535
    goto :goto_0

    .line 536
    :pswitch_8
    sget-object p0, Lswb;->a:Lswa;

    .line 537
    .line 538
    new-instance p0, Laday;

    .line 539
    .line 540
    sget-object v0, Lswb;->p:Ljava/util/Map;

    .line 541
    .line 542
    invoke-interface {v0}, Ljava/util/Map;->keySet()Ljava/util/Set;

    .line 543
    .line 544
    .line 545
    move-result-object v0

    .line 546
    const/4 v4, 0x0

    .line 547
    const/16 v5, 0x3e

    .line 548
    .line 549
    const-string v1, "|"

    .line 550
    .line 551
    const/4 v2, 0x0

    .line 552
    const/4 v3, 0x0

    .line 553
    invoke-static/range {v0 .. v5}, Lzws;->br(Ljava/lang/Iterable;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Lacxs;I)Ljava/lang/String;

    .line 554
    .line 555
    .line 556
    move-result-object v0

    .line 557
    new-instance v1, Ljava/lang/StringBuilder;

    .line 558
    .line 559
    const-string v2, "\n          (?:\u5275\u7acb|\u5275\u7acb\u65b0|\u5efa\u7acb|\u5efa\u7acb\u65b0|\u65b0\u5275|\u65b0\u52a0|\u65b0\u589e)\n          ("

    .line 560
    .line 561
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 562
    .line 563
    .line 564
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 565
    .line 566
    .line 567
    const-string v0, ")\n          (?:\u6e05\u55ae)\n        "

    .line 568
    .line 569
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 570
    .line 571
    .line 572
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 573
    .line 574
    .line 575
    move-result-object v0

    .line 576
    invoke-static {v0}, Lswa;->b(Ljava/lang/String;)Ljava/lang/String;

    .line 577
    .line 578
    .line 579
    move-result-object v0

    .line 580
    invoke-direct {p0, v0}, Laday;-><init>(Ljava/lang/String;)V

    .line 581
    .line 582
    .line 583
    goto :goto_0

    .line 584
    :pswitch_9
    sget-object p0, Lswb;->a:Lswa;

    .line 585
    .line 586
    new-instance p0, Laday;

    .line 587
    .line 588
    sget-object v0, Lswb;->n:Ljava/util/Map;

    .line 589
    .line 590
    invoke-interface {v0}, Ljava/util/Map;->keySet()Ljava/util/Set;

    .line 591
    .line 592
    .line 593
    move-result-object v0

    .line 594
    const/4 v4, 0x0

    .line 595
    const/16 v5, 0x3e

    .line 596
    .line 597
    const-string v1, "|"

    .line 598
    .line 599
    const/4 v2, 0x0

    .line 600
    const/4 v3, 0x0

    .line 601
    invoke-static/range {v0 .. v5}, Lzws;->br(Ljava/lang/Iterable;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Lacxs;I)Ljava/lang/String;

    .line 602
    .line 603
    .line 604
    move-result-object v0

    .line 605
    new-instance v1, Ljava/lang/StringBuilder;

    .line 606
    .line 607
    const-string v2, "\n          (?:\u9078\u64c7\u7b2c|\u9078\u7b2c|\u524d\u5f80\u7b2c|\u9078\u53d6\u7b2c|\u8df3\u81f3\u7b2c|\u81f3\u7b2c|\u9ede\u7b2c|\u7b2c)\n          ("

    .line 608
    .line 609
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 610
    .line 611
    .line 612
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 613
    .line 614
    .line 615
    const-string v0, ")\n          (?:\u500b)?\n        "

    .line 616
    .line 617
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 618
    .line 619
    .line 620
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 621
    .line 622
    .line 623
    move-result-object v0

    .line 624
    invoke-static {v0}, Lswa;->b(Ljava/lang/String;)Ljava/lang/String;

    .line 625
    .line 626
    .line 627
    move-result-object v0

    .line 628
    invoke-direct {p0, v0}, Laday;-><init>(Ljava/lang/String;)V

    .line 629
    .line 630
    .line 631
    goto :goto_0

    .line 632
    :pswitch_a
    new-instance p0, Laday;

    .line 633
    .line 634
    const-string v0, "(?:\u200b[^\r\n]*(?: \u279e|\u2190 ))?\n?$"

    .line 635
    .line 636
    invoke-direct {p0, v0}, Laday;-><init>(Ljava/lang/String;)V

    .line 637
    .line 638
    .line 639
    goto :goto_0

    .line 640
    :pswitch_b
    sget-object p0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 641
    .line 642
    goto :goto_0

    .line 643
    :pswitch_c
    sget-object p0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 644
    .line 645
    goto :goto_0

    .line 646
    :pswitch_d
    sget-object p0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 647
    .line 648
    goto :goto_0

    .line 649
    :pswitch_e
    sget-object p0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 650
    .line 651
    goto :goto_0

    .line 652
    :pswitch_f
    sget-object p0, Lactx;->a:Lactx;

    .line 653
    .line 654
    goto :goto_0

    .line 655
    :pswitch_10
    sget-object p0, Lrbk;->a:Ljava/util/Set;

    .line 656
    .line 657
    sget-object p0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 658
    .line 659
    goto :goto_0

    .line 660
    :pswitch_11
    sget-object p0, Lactx;->a:Lactx;

    .line 661
    .line 662
    :goto_0
    return-object p0

    .line 663
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_11
        :pswitch_10
        :pswitch_f
        :pswitch_f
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
