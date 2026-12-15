.class final Ldlx;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxw;


# instance fields
.field a:I

.field final synthetic b:Ldmf;

.field final synthetic c:Ldlr;

.field final synthetic d:Ldlr;


# direct methods
.method public constructor <init>(Ldmf;Ldlr;Ldlr;Lacvx;)V
    .locals 0

    .line 1
    iput-object p1, p0, Ldlx;->b:Ldmf;

    .line 2
    .line 3
    iput-object p2, p0, Ldlx;->c:Ldlr;

    .line 4
    .line 5
    iput-object p3, p0, Ldlx;->d:Ldlr;

    .line 6
    .line 7
    const/4 p1, 0x2

    .line 8
    invoke-direct {p0, p1, p4}, Lacws;-><init>(ILacvx;)V

    .line 9
    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method public final bridge synthetic a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 0

    .line 1
    check-cast p1, Ladci;

    .line 2
    .line 3
    check-cast p2, Lacvx;

    .line 4
    .line 5
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    sget-object p1, Lactx;->a:Lactx;

    .line 10
    .line 11
    check-cast p0, Ldlx;

    .line 12
    .line 13
    invoke-virtual {p0, p1}, Ldlx;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 14

    .line 1
    sget-object v0, Lacwf;->a:Lacwf;

    .line 2
    .line 3
    iget v1, p0, Ldlx;->a:I

    .line 4
    .line 5
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 6
    .line 7
    .line 8
    if-nez v1, :cond_17

    .line 9
    .line 10
    iget-object p1, p0, Ldlx;->b:Ldmf;

    .line 11
    .line 12
    iget-object v1, p0, Ldlx;->c:Ldlr;

    .line 13
    .line 14
    iget-object v2, p0, Ldlx;->d:Ldlr;

    .line 15
    .line 16
    const/4 v3, 0x1

    .line 17
    iput v3, p0, Ldlx;->a:I

    .line 18
    .line 19
    const-string v4, "Client-lib updateParams() [AceEmbeddedLifecycle]"

    .line 20
    .line 21
    const-string v5, "AceEmbeddedSessionImpl"

    .line 22
    .line 23
    invoke-static {v5, v4}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 24
    .line 25
    .line 26
    new-instance v4, Landroid/service/personalcontext/embedded/InsightSurfaceClientUpdate$Builder;

    .line 27
    .line 28
    invoke-direct {v4}, Landroid/service/personalcontext/embedded/InsightSurfaceClientUpdate$Builder;-><init>()V

    .line 29
    .line 30
    .line 31
    iget-object v6, v1, Ldlr;->d:Landroid/graphics/Color;

    .line 32
    .line 33
    const/4 v7, 0x0

    .line 34
    if-eqz v2, :cond_0

    .line 35
    .line 36
    iget-object v8, v2, Ldlr;->d:Landroid/graphics/Color;

    .line 37
    .line 38
    goto :goto_0

    .line 39
    :cond_0
    move-object v8, v7

    .line 40
    :goto_0
    invoke-static {v6, v8}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 41
    .line 42
    .line 43
    move-result v8

    .line 44
    if-nez v8, :cond_1

    .line 45
    .line 46
    invoke-virtual {v4, v6}, Landroid/service/personalcontext/embedded/InsightSurfaceClientUpdate$Builder;->setBackgroundColor(Landroid/graphics/Color;)Landroid/service/personalcontext/embedded/InsightSurfaceClientUpdate$Builder;

    .line 47
    .line 48
    .line 49
    :cond_1
    iget v6, v1, Ldlr;->b:I

    .line 50
    .line 51
    if-eqz v2, :cond_2

    .line 52
    .line 53
    new-instance v8, Ldls;

    .line 54
    .line 55
    iget v9, v2, Ldlr;->b:I

    .line 56
    .line 57
    invoke-direct {v8, v9}, Ldls;-><init>(I)V

    .line 58
    .line 59
    .line 60
    goto :goto_1

    .line 61
    :cond_2
    move-object v8, v7

    .line 62
    :goto_1
    invoke-static {v6, v8}, Ldls;->b(ILjava/lang/Object;)Z

    .line 63
    .line 64
    .line 65
    move-result v8

    .line 66
    if-nez v8, :cond_3

    .line 67
    .line 68
    invoke-virtual {v4, v6}, Landroid/service/personalcontext/embedded/InsightSurfaceClientUpdate$Builder;->setMeasureSpecWidth(I)Landroid/service/personalcontext/embedded/InsightSurfaceClientUpdate$Builder;

    .line 69
    .line 70
    .line 71
    :cond_3
    iget v6, v1, Ldlr;->c:I

    .line 72
    .line 73
    if-eqz v2, :cond_4

    .line 74
    .line 75
    new-instance v8, Ldls;

    .line 76
    .line 77
    iget v9, v2, Ldlr;->c:I

    .line 78
    .line 79
    invoke-direct {v8, v9}, Ldls;-><init>(I)V

    .line 80
    .line 81
    .line 82
    goto :goto_2

    .line 83
    :cond_4
    move-object v8, v7

    .line 84
    :goto_2
    invoke-static {v6, v8}, Ldls;->b(ILjava/lang/Object;)Z

    .line 85
    .line 86
    .line 87
    move-result v8

    .line 88
    if-nez v8, :cond_5

    .line 89
    .line 90
    invoke-virtual {v4, v6}, Landroid/service/personalcontext/embedded/InsightSurfaceClientUpdate$Builder;->setMeasureSpecHeight(I)Landroid/service/personalcontext/embedded/InsightSurfaceClientUpdate$Builder;

    .line 91
    .line 92
    .line 93
    :cond_5
    if-eqz v2, :cond_6

    .line 94
    .line 95
    iget v6, v1, Ldlr;->e:I

    .line 96
    .line 97
    iget v8, v2, Ldlr;->e:I

    .line 98
    .line 99
    if-eq v6, v8, :cond_7

    .line 100
    .line 101
    :cond_6
    iget v6, v1, Ldlr;->e:I

    .line 102
    .line 103
    invoke-virtual {v4, v6}, Landroid/service/personalcontext/embedded/InsightSurfaceClientUpdate$Builder;->setNestedScrollAxes(I)Landroid/service/personalcontext/embedded/InsightSurfaceClientUpdate$Builder;

    .line 104
    .line 105
    .line 106
    :cond_7
    if-eqz v2, :cond_8

    .line 107
    .line 108
    iget-boolean v6, v1, Ldlr;->f:Z

    .line 109
    .line 110
    iget-boolean v8, v2, Ldlr;->f:Z

    .line 111
    .line 112
    if-eq v6, v8, :cond_9

    .line 113
    .line 114
    :cond_8
    iget-boolean v6, v1, Ldlr;->f:Z

    .line 115
    .line 116
    invoke-virtual {v4, v6}, Landroid/service/personalcontext/embedded/InsightSurfaceClientUpdate$Builder;->setNestedScrollAxisLocked(Z)Landroid/service/personalcontext/embedded/InsightSurfaceClientUpdate$Builder;

    .line 117
    .line 118
    .line 119
    :cond_9
    if-eqz v2, :cond_a

    .line 120
    .line 121
    iget-boolean v6, v1, Ldlr;->g:Z

    .line 122
    .line 123
    iget-boolean v8, v2, Ldlr;->g:Z

    .line 124
    .line 125
    if-eq v6, v8, :cond_b

    .line 126
    .line 127
    :cond_a
    iget-boolean v6, v1, Ldlr;->g:Z

    .line 128
    .line 129
    invoke-virtual {v4, v6}, Landroid/service/personalcontext/embedded/InsightSurfaceClientUpdate$Builder;->setShouldBlur(Z)Landroid/service/personalcontext/embedded/InsightSurfaceClientUpdate$Builder;

    .line 130
    .line 131
    .line 132
    :cond_b
    if-eqz v2, :cond_c

    .line 133
    .line 134
    iget v6, v1, Ldlr;->h:I

    .line 135
    .line 136
    iget v8, v2, Ldlr;->h:I

    .line 137
    .line 138
    if-eq v6, v8, :cond_d

    .line 139
    .line 140
    :cond_c
    iget v6, v1, Ldlr;->h:I

    .line 141
    .line 142
    invoke-virtual {v4, v6}, Landroid/service/personalcontext/embedded/InsightSurfaceClientUpdate$Builder;->setThemeResourceId(I)Landroid/service/personalcontext/embedded/InsightSurfaceClientUpdate$Builder;

    .line 143
    .line 144
    .line 145
    :cond_d
    invoke-static {}, La;->ae()I

    .line 146
    .line 147
    .line 148
    move-result v6

    .line 149
    const v8, 0x387522

    .line 150
    .line 151
    .line 152
    if-lt v6, v8, :cond_10

    .line 153
    .line 154
    iget-object v6, v1, Ldlr;->i:Landroid/os/Bundle;

    .line 155
    .line 156
    if-eqz v2, :cond_e

    .line 157
    .line 158
    iget-object v9, v2, Ldlr;->i:Landroid/os/Bundle;

    .line 159
    .line 160
    goto :goto_3

    .line 161
    :cond_e
    move-object v9, v7

    .line 162
    :goto_3
    invoke-static {v6, v9}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 163
    .line 164
    .line 165
    move-result v9

    .line 166
    if-nez v9, :cond_10

    .line 167
    .line 168
    iget-object v9, p1, Ldmf;->d:Landroid/content/Context;

    .line 169
    .line 170
    if-nez v9, :cond_f

    .line 171
    .line 172
    const-string v9, "_context"

    .line 173
    .line 174
    invoke-static {v9}, Lacyo;->j(Ljava/lang/String;)V

    .line 175
    .line 176
    .line 177
    move-object v9, v7

    .line 178
    :cond_f
    invoke-virtual {v9}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 179
    .line 180
    .line 181
    move-result-object v9

    .line 182
    const-string v10, "getPackageName(...)"

    .line 183
    .line 184
    invoke-static {v9, v10}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 185
    .line 186
    .line 187
    invoke-static {v6, v9}, Lfhf;->X(Landroid/os/Bundle;Ljava/lang/String;)Landroid/os/Bundle;

    .line 188
    .line 189
    .line 190
    move-result-object v6

    .line 191
    invoke-virtual {v4, v6}, Landroid/service/personalcontext/embedded/InsightSurfaceClientUpdate$Builder;->setExtras(Landroid/os/Bundle;)Landroid/service/personalcontext/embedded/InsightSurfaceClientUpdate$Builder;

    .line 192
    .line 193
    .line 194
    :cond_10
    iget-object v1, v1, Ldlr;->j:Landroid/content/res/Configuration;

    .line 195
    .line 196
    if-eqz v2, :cond_11

    .line 197
    .line 198
    iget-object v2, v2, Ldlr;->j:Landroid/content/res/Configuration;

    .line 199
    .line 200
    goto :goto_4

    .line 201
    :cond_11
    move-object v2, v7

    .line 202
    :goto_4
    invoke-static {v1, v2}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 203
    .line 204
    .line 205
    move-result v2

    .line 206
    if-nez v2, :cond_12

    .line 207
    .line 208
    if-eqz v1, :cond_12

    .line 209
    .line 210
    invoke-virtual {v4, v1}, Landroid/service/personalcontext/embedded/InsightSurfaceClientUpdate$Builder;->setConfiguration(Landroid/content/res/Configuration;)Landroid/service/personalcontext/embedded/InsightSurfaceClientUpdate$Builder;

    .line 211
    .line 212
    .line 213
    :cond_12
    invoke-virtual {v4}, Landroid/service/personalcontext/embedded/InsightSurfaceClientUpdate$Builder;->build()Landroid/service/personalcontext/embedded/InsightSurfaceClientUpdate;

    .line 214
    .line 215
    .line 216
    move-result-object v1

    .line 217
    const-string v2, "build(...)"

    .line 218
    .line 219
    invoke-static {v1, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 220
    .line 221
    .line 222
    new-instance v2, Ladbs;

    .line 223
    .line 224
    invoke-static {p0}, Lzws;->D(Lacvx;)Lacvx;

    .line 225
    .line 226
    .line 227
    move-result-object p0

    .line 228
    invoke-direct {v2, p0, v3}, Ladbs;-><init>(Lacvx;I)V

    .line 229
    .line 230
    .line 231
    invoke-virtual {v2}, Ladbs;->A()V

    .line 232
    .line 233
    .line 234
    new-instance p0, Lacvd;

    .line 235
    .line 236
    const/16 v4, 0xa

    .line 237
    .line 238
    invoke-direct {p0, v4}, Lacvd;-><init>(I)V

    .line 239
    .line 240
    .line 241
    new-instance v4, Lcth;

    .line 242
    .line 243
    const/16 v6, 0x12

    .line 244
    .line 245
    invoke-direct {v4, v1, v6}, Lcth;-><init>(Ljava/lang/Object;I)V

    .line 246
    .line 247
    .line 248
    const-string v6, "key_measure_spec_width"

    .line 249
    .line 250
    invoke-static {v1, p0, v6, v4}, Ldmf;->e(Landroid/service/personalcontext/embedded/InsightSurfaceClientUpdate;Ljava/util/List;Ljava/lang/String;Lacxh;)V

    .line 251
    .line 252
    .line 253
    new-instance v4, Lcth;

    .line 254
    .line 255
    const/16 v6, 0x13

    .line 256
    .line 257
    invoke-direct {v4, v1, v6}, Lcth;-><init>(Ljava/lang/Object;I)V

    .line 258
    .line 259
    .line 260
    const-string v6, "key_measure_spec_height"

    .line 261
    .line 262
    invoke-static {v1, p0, v6, v4}, Ldmf;->e(Landroid/service/personalcontext/embedded/InsightSurfaceClientUpdate;Ljava/util/List;Ljava/lang/String;Lacxh;)V

    .line 263
    .line 264
    .line 265
    new-instance v4, Lcth;

    .line 266
    .line 267
    const/16 v6, 0x14

    .line 268
    .line 269
    invoke-direct {v4, v1, v6}, Lcth;-><init>(Ljava/lang/Object;I)V

    .line 270
    .line 271
    .line 272
    const-string v6, "key_background_color"

    .line 273
    .line 274
    invoke-static {v1, p0, v6, v4}, Ldmf;->e(Landroid/service/personalcontext/embedded/InsightSurfaceClientUpdate;Ljava/util/List;Ljava/lang/String;Lacxh;)V

    .line 275
    .line 276
    .line 277
    new-instance v4, Ldlu;

    .line 278
    .line 279
    invoke-direct {v4, v1, v3}, Ldlu;-><init>(Ljava/lang/Object;I)V

    .line 280
    .line 281
    .line 282
    const-string v3, "key_nested_scroll_axes"

    .line 283
    .line 284
    invoke-static {v1, p0, v3, v4}, Ldmf;->e(Landroid/service/personalcontext/embedded/InsightSurfaceClientUpdate;Ljava/util/List;Ljava/lang/String;Lacxh;)V

    .line 285
    .line 286
    .line 287
    new-instance v3, Ldlu;

    .line 288
    .line 289
    const/4 v4, 0x0

    .line 290
    invoke-direct {v3, v1, v4}, Ldlu;-><init>(Ljava/lang/Object;I)V

    .line 291
    .line 292
    .line 293
    const-string v4, "key_nested_scroll_axis_locked"

    .line 294
    .line 295
    invoke-static {v1, p0, v4, v3}, Ldmf;->e(Landroid/service/personalcontext/embedded/InsightSurfaceClientUpdate;Ljava/util/List;Ljava/lang/String;Lacxh;)V

    .line 296
    .line 297
    .line 298
    new-instance v3, Ldlu;

    .line 299
    .line 300
    const/4 v4, 0x2

    .line 301
    invoke-direct {v3, v1, v4}, Ldlu;-><init>(Ljava/lang/Object;I)V

    .line 302
    .line 303
    .line 304
    const-string v4, "key_should_blur"

    .line 305
    .line 306
    invoke-static {v1, p0, v4, v3}, Ldmf;->e(Landroid/service/personalcontext/embedded/InsightSurfaceClientUpdate;Ljava/util/List;Ljava/lang/String;Lacxh;)V

    .line 307
    .line 308
    .line 309
    new-instance v3, Ldlu;

    .line 310
    .line 311
    const/4 v4, 0x3

    .line 312
    invoke-direct {v3, v1, v4}, Ldlu;-><init>(Ljava/lang/Object;I)V

    .line 313
    .line 314
    .line 315
    const-string v4, "key_theme_resource_name"

    .line 316
    .line 317
    invoke-static {v1, p0, v4, v3}, Ldmf;->e(Landroid/service/personalcontext/embedded/InsightSurfaceClientUpdate;Ljava/util/List;Ljava/lang/String;Lacxh;)V

    .line 318
    .line 319
    .line 320
    invoke-static {}, La;->ae()I

    .line 321
    .line 322
    .line 323
    move-result v3

    .line 324
    if-lt v3, v8, :cond_13

    .line 325
    .line 326
    new-instance v3, Ldlu;

    .line 327
    .line 328
    const/4 v4, 0x4

    .line 329
    invoke-direct {v3, v1, v4}, Ldlu;-><init>(Ljava/lang/Object;I)V

    .line 330
    .line 331
    .line 332
    const-string v4, "key_bundle"

    .line 333
    .line 334
    invoke-static {v1, p0, v4, v3}, Ldmf;->e(Landroid/service/personalcontext/embedded/InsightSurfaceClientUpdate;Ljava/util/List;Ljava/lang/String;Lacxh;)V

    .line 335
    .line 336
    .line 337
    :cond_13
    new-instance v3, Ldlu;

    .line 338
    .line 339
    const/4 v4, 0x5

    .line 340
    invoke-direct {v3, v1, v4}, Ldlu;-><init>(Ljava/lang/Object;I)V

    .line 341
    .line 342
    .line 343
    const-string v4, "key_configuration"

    .line 344
    .line 345
    invoke-static {v1, p0, v4, v3}, Ldmf;->e(Landroid/service/personalcontext/embedded/InsightSurfaceClientUpdate;Ljava/util/List;Ljava/lang/String;Lacxh;)V

    .line 346
    .line 347
    .line 348
    invoke-virtual {p0}, Lacvd;->f()Ljava/util/List;

    .line 349
    .line 350
    .line 351
    move-result-object v8

    .line 352
    const/4 v12, 0x0

    .line 353
    const/16 v13, 0x38

    .line 354
    .line 355
    const-string v9, ", "

    .line 356
    .line 357
    const-string v10, "{"

    .line 358
    .line 359
    const-string v11, "}"

    .line 360
    .line 361
    invoke-static/range {v8 .. v13}, Lzws;->br(Ljava/lang/Iterable;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Lacxs;I)Ljava/lang/String;

    .line 362
    .line 363
    .line 364
    move-result-object p0

    .line 365
    invoke-interface {p0}, Ljava/lang/CharSequence;->length()I

    .line 366
    .line 367
    .line 368
    move-result v3

    .line 369
    if-nez v3, :cond_14

    .line 370
    .line 371
    const-string p0, "no changes"

    .line 372
    .line 373
    :cond_14
    new-instance v3, Ljava/lang/StringBuilder;

    .line 374
    .line 375
    const-string v4, "Client-lib session.update(): "

    .line 376
    .line 377
    invoke-direct {v3, v4}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 378
    .line 379
    .line 380
    invoke-virtual {v3, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 381
    .line 382
    .line 383
    const-string p0, " [AceEmbeddedLifecycle]"

    .line 384
    .line 385
    invoke-virtual {v3, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 386
    .line 387
    .line 388
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 389
    .line 390
    .line 391
    move-result-object p0

    .line 392
    invoke-static {v5, p0}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 393
    .line 394
    .line 395
    iget-object p0, p1, Ldmf;->f:Landroid/service/personalcontext/embedded/InsightSurfaceSession;

    .line 396
    .line 397
    if-nez p0, :cond_15

    .line 398
    .line 399
    const-string p0, "_session"

    .line 400
    .line 401
    invoke-static {p0}, Lacyo;->j(Ljava/lang/String;)V

    .line 402
    .line 403
    .line 404
    goto :goto_5

    .line 405
    :cond_15
    move-object v7, p0

    .line 406
    :goto_5
    new-instance p0, Ldma;

    .line 407
    .line 408
    invoke-direct {p0, v2}, Ldma;-><init>(Ladbr;)V

    .line 409
    .line 410
    .line 411
    invoke-virtual {v7, v1, p0}, Landroid/service/personalcontext/embedded/InsightSurfaceSession;->update(Landroid/service/personalcontext/embedded/InsightSurfaceClientUpdate;Landroid/os/OutcomeReceiver;)V

    .line 412
    .line 413
    .line 414
    invoke-virtual {v2}, Ladbs;->n()Ljava/lang/Object;

    .line 415
    .line 416
    .line 417
    move-result-object p0

    .line 418
    if-eq p0, v0, :cond_16

    .line 419
    .line 420
    sget-object p0, Lactx;->a:Lactx;

    .line 421
    .line 422
    :cond_16
    if-eq p0, v0, :cond_18

    .line 423
    .line 424
    :cond_17
    sget-object v0, Lactx;->a:Lactx;

    .line 425
    .line 426
    :cond_18
    return-object v0
.end method

.method public final c(Ljava/lang/Object;Lacvx;)Lacvx;
    .locals 2

    .line 1
    new-instance p1, Ldlx;

    .line 2
    .line 3
    iget-object v0, p0, Ldlx;->b:Ldmf;

    .line 4
    .line 5
    iget-object v1, p0, Ldlx;->c:Ldlr;

    .line 6
    .line 7
    iget-object p0, p0, Ldlx;->d:Ldlr;

    .line 8
    .line 9
    invoke-direct {p1, v0, v1, p0, p2}, Ldlx;-><init>(Ldmf;Ldlr;Ldlr;Lacvx;)V

    .line 10
    .line 11
    .line 12
    return-object p1
.end method
