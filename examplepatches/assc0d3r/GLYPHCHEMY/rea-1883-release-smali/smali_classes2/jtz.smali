.class public final synthetic Ljtz;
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
    iput p1, p0, Ljtz;->$cid:I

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
    .locals 13

    .line 1
    iget p0, p0, Ljtz;->$cid:I

    .line 2
    .line 3
    const/4 v0, 0x5

    .line 4
    const/4 v1, 0x4

    .line 5
    const/4 v2, 0x3

    .line 6
    const/4 v3, 0x2

    .line 7
    const/4 v4, 0x1

    .line 8
    const/4 v5, 0x0

    .line 9
    move-object v7, p1

    .line 10
    packed-switch p0, :pswitch_data_0

    .line 11
    .line 12
    .line 13
    sget-object p0, Lket;->b:Lxhg;

    .line 14
    .line 15
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 16
    .line 17
    .line 18
    move-result-object v6

    .line 19
    const/16 v11, 0x139

    .line 20
    .line 21
    const-string v12, "DecoderStateReportFiller.java"

    .line 22
    .line 23
    const-string v8, "Failed to request session snapshot; falling back to SQLite training cache query."

    .line 24
    .line 25
    const-string v9, "com/google/android/apps/inputmethod/libs/swissarmyknife/reportfiller/DecoderStateReportFiller"

    .line 26
    .line 27
    const-string v10, "buildStateReportFromTrainingCache"

    .line 28
    .line 29
    invoke-static/range {v6 .. v12}, Ldkc;->h(Lxhu;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;)V

    .line 30
    .line 31
    .line 32
    return-object v5

    .line 33
    :pswitch_0
    sget-object p0, Lket;->b:Lxhg;

    .line 34
    .line 35
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 36
    .line 37
    .line 38
    move-result-object v6

    .line 39
    const/16 v11, 0x108

    .line 40
    .line 41
    const-string v12, "DecoderStateReportFiller.java"

    .line 42
    .line 43
    const-string v8, "Failed to materialize session snapshot."

    .line 44
    .line 45
    const-string v9, "com/google/android/apps/inputmethod/libs/swissarmyknife/reportfiller/DecoderStateReportFiller"

    .line 46
    .line 47
    const-string v10, "materializeSessionSnapshot"

    .line 48
    .line 49
    move-object v7, p1

    .line 50
    invoke-static/range {v6 .. v12}, Ldkc;->h(Lxhu;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;)V

    .line 51
    .line 52
    .line 53
    return-object v5

    .line 54
    :pswitch_1
    move-object p1, v7

    .line 55
    check-cast p1, Lwyx;

    .line 56
    .line 57
    sget-object p0, Lket;->b:Lxhg;

    .line 58
    .line 59
    invoke-static {p1}, Lkex;->a(Ljava/util/List;)Ljava/util/List;

    .line 60
    .line 61
    .line 62
    move-result-object p0

    .line 63
    invoke-static {p0, v5}, Lwcs;->ay(Ljava/lang/Iterable;Ljava/lang/Object;)Ljava/lang/Object;

    .line 64
    .line 65
    .line 66
    move-result-object p0

    .line 67
    move-object v5, p0

    .line 68
    check-cast v5, Lkew;

    .line 69
    .line 70
    return-object v5

    .line 71
    :pswitch_2
    sget-object p0, Lket;->b:Lxhg;

    .line 72
    .line 73
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 74
    .line 75
    .line 76
    move-result-object v6

    .line 77
    const/16 v11, 0x123

    .line 78
    .line 79
    const-string v12, "DecoderStateReportFiller.java"

    .line 80
    .line 81
    const-string v8, "Failed to query training cache from database."

    .line 82
    .line 83
    const-string v9, "com/google/android/apps/inputmethod/libs/swissarmyknife/reportfiller/DecoderStateReportFiller"

    .line 84
    .line 85
    const-string v10, "queryDatabaseSessions"

    .line 86
    .line 87
    invoke-static/range {v6 .. v12}, Ldkc;->h(Lxhu;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;)V

    .line 88
    .line 89
    .line 90
    new-instance v5, Ljava/util/ArrayList;

    .line 91
    .line 92
    invoke-direct {v5}, Ljava/util/ArrayList;-><init>()V

    .line 93
    .line 94
    .line 95
    return-object v5

    .line 96
    :pswitch_3
    move-object p1, v7

    .line 97
    check-cast p1, Lwyx;

    .line 98
    .line 99
    invoke-static {p1}, Lkex;->a(Ljava/util/List;)Ljava/util/List;

    .line 100
    .line 101
    .line 102
    move-result-object v5

    .line 103
    return-object v5

    .line 104
    :pswitch_4
    move-object v12, v7

    .line 105
    check-cast v12, Ljava/lang/Throwable;

    .line 106
    .line 107
    instance-of p0, v12, Ljava/lang/InterruptedException;

    .line 108
    .line 109
    const-string v11, "SpellCheckerDataManager.java"

    .line 110
    .line 111
    if-eqz p0, :cond_0

    .line 112
    .line 113
    sget-object p0, Ljzn;->a:Lxhg;

    .line 114
    .line 115
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 116
    .line 117
    .line 118
    move-result-object v6

    .line 119
    const-string v9, "getModelAbsolutePathAsync"

    .line 120
    .line 121
    const/16 v10, 0xe5

    .line 122
    .line 123
    const-string v7, "Open pack is interrupted."

    .line 124
    .line 125
    const-string v8, "com/google/android/apps/inputmethod/libs/spellchecker/superpacks/SpellCheckerDataManager$DataModel"

    .line 126
    .line 127
    invoke-static/range {v6 .. v12}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 128
    .line 129
    .line 130
    return-object v5

    .line 131
    :cond_0
    sget-object p0, Ljzn;->a:Lxhg;

    .line 132
    .line 133
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 134
    .line 135
    .line 136
    move-result-object v6

    .line 137
    const-string v9, "getModelAbsolutePathAsync"

    .line 138
    .line 139
    const/16 v10, 0xe7

    .line 140
    .line 141
    const-string v7, "Failed to open pack."

    .line 142
    .line 143
    const-string v8, "com/google/android/apps/inputmethod/libs/spellchecker/superpacks/SpellCheckerDataManager$DataModel"

    .line 144
    .line 145
    invoke-static/range {v6 .. v12}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 146
    .line 147
    .line 148
    return-object v5

    .line 149
    :pswitch_5
    move-object p1, v7

    .line 150
    check-cast p1, Ljava/lang/Throwable;

    .line 151
    .line 152
    sget-object v5, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 153
    .line 154
    return-object v5

    .line 155
    :pswitch_6
    move-object p1, v7

    .line 156
    check-cast p1, Lrpa;

    .line 157
    .line 158
    iget-object p0, p1, Lrpa;->a:Lwyx;

    .line 159
    .line 160
    invoke-static {p0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 161
    .line 162
    .line 163
    move-result-object p0

    .line 164
    new-instance p1, Ljqh;

    .line 165
    .line 166
    const/16 v0, 0x12

    .line 167
    .line 168
    invoke-direct {p1, v0}, Ljqh;-><init>(I)V

    .line 169
    .line 170
    .line 171
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 172
    .line 173
    .line 174
    move-result-object p0

    .line 175
    new-instance p1, Ljqh;

    .line 176
    .line 177
    const/16 v0, 0x13

    .line 178
    .line 179
    invoke-direct {p1, v0}, Ljqh;-><init>(I)V

    .line 180
    .line 181
    .line 182
    invoke-static {p1}, Lswa;->n(Ljava/util/function/Function;)Ljava/util/function/Predicate;

    .line 183
    .line 184
    .line 185
    move-result-object p1

    .line 186
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 187
    .line 188
    .line 189
    move-result-object p0

    .line 190
    const-wide/16 v0, 0x4

    .line 191
    .line 192
    invoke-interface {p0, v0, v1}, Lj$/util/stream/Stream;->limit(J)Lj$/util/stream/Stream;

    .line 193
    .line 194
    .line 195
    move-result-object p0

    .line 196
    sget-object p1, Lwwd;->a:Lj$/util/stream/Collector;

    .line 197
    .line 198
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 199
    .line 200
    .line 201
    move-result-object p0

    .line 202
    move-object v5, p0

    .line 203
    check-cast v5, Lwyx;

    .line 204
    .line 205
    return-object v5

    .line 206
    :pswitch_7
    move-object p1, v7

    .line 207
    check-cast p1, Ljwe;

    .line 208
    .line 209
    sget-object v5, Lduk;->c:Lduk;

    .line 210
    .line 211
    return-object v5

    .line 212
    :pswitch_8
    move-object p1, v7

    .line 213
    check-cast p1, Ljwe;

    .line 214
    .line 215
    iget-object p0, p1, Ljwe;->a:Lgtr;

    .line 216
    .line 217
    iget-object v5, p0, Lgtr;->a:Lozf;

    .line 218
    .line 219
    return-object v5

    .line 220
    :pswitch_9
    move-object p1, v7

    .line 221
    check-cast p1, Ljvs;

    .line 222
    .line 223
    invoke-virtual {p1}, Ljvs;->b()Ljvr;

    .line 224
    .line 225
    .line 226
    move-result-object v5

    .line 227
    return-object v5

    .line 228
    :pswitch_a
    move-object p1, v7

    .line 229
    check-cast p1, Ljvs;

    .line 230
    .line 231
    invoke-virtual {p1}, Ljvs;->b()Ljvr;

    .line 232
    .line 233
    .line 234
    move-result-object p0

    .line 235
    invoke-virtual {p0}, Ljvr;->ordinal()I

    .line 236
    .line 237
    .line 238
    move-result p0

    .line 239
    if-eqz p0, :cond_2

    .line 240
    .line 241
    if-ne p0, v4, :cond_1

    .line 242
    .line 243
    const/4 v4, -0x1

    .line 244
    goto :goto_0

    .line 245
    :cond_1
    new-instance p0, Ljava/lang/RuntimeException;

    .line 246
    .line 247
    invoke-direct {p0, v5, v5}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 248
    .line 249
    .line 250
    throw p0

    .line 251
    :cond_2
    :goto_0
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 252
    .line 253
    .line 254
    move-result-object v5

    .line 255
    return-object v5

    .line 256
    :pswitch_b
    move-object p1, v7

    .line 257
    check-cast p1, Lhbe;

    .line 258
    .line 259
    sget p0, Ljvg;->w:I

    .line 260
    .line 261
    sget-object v5, Lduk;->c:Lduk;

    .line 262
    .line 263
    return-object v5

    .line 264
    :pswitch_c
    move-object p1, v7

    .line 265
    check-cast p1, Lhbe;

    .line 266
    .line 267
    invoke-virtual {p1}, Lhbe;->t()Lozf;

    .line 268
    .line 269
    .line 270
    move-result-object v5

    .line 271
    goto :goto_1

    .line 272
    :pswitch_d
    move-object p1, v7

    .line 273
    check-cast p1, Ljsw;

    .line 274
    .line 275
    invoke-virtual {p1}, Ljsw;->b()Ljsv;

    .line 276
    .line 277
    .line 278
    move-result-object v5

    .line 279
    goto :goto_1

    .line 280
    :pswitch_e
    move-object p1, v7

    .line 281
    check-cast p1, Ljrz;

    .line 282
    .line 283
    invoke-virtual {p1}, Ljrz;->a()Ljry;

    .line 284
    .line 285
    .line 286
    move-result-object p0

    .line 287
    invoke-virtual {p0}, Ljry;->ordinal()I

    .line 288
    .line 289
    .line 290
    move-result p0

    .line 291
    if-eqz p0, :cond_6

    .line 292
    .line 293
    if-eq p0, v4, :cond_5

    .line 294
    .line 295
    if-eq p0, v3, :cond_5

    .line 296
    .line 297
    if-eq p0, v2, :cond_5

    .line 298
    .line 299
    if-eq p0, v1, :cond_4

    .line 300
    .line 301
    if-ne p0, v0, :cond_3

    .line 302
    .line 303
    sget-object v5, Ljvc;->d:Ljvc;

    .line 304
    .line 305
    goto :goto_1

    .line 306
    :cond_3
    new-instance p0, Ljava/lang/RuntimeException;

    .line 307
    .line 308
    invoke-direct {p0, v5, v5}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 309
    .line 310
    .line 311
    throw p0

    .line 312
    :cond_4
    sget-object v5, Ljvc;->c:Ljvc;

    .line 313
    .line 314
    goto :goto_1

    .line 315
    :cond_5
    sget-object v5, Ljvc;->b:Ljvc;

    .line 316
    .line 317
    goto :goto_1

    .line 318
    :cond_6
    sget-object v5, Ljvc;->a:Ljvc;

    .line 319
    .line 320
    goto :goto_1

    .line 321
    :pswitch_f
    move-object p1, v7

    .line 322
    check-cast p1, Landroid/view/View;

    .line 323
    .line 324
    new-instance v5, Ljuw;

    .line 325
    .line 326
    invoke-direct {v5, p1, p1}, Ljuw;-><init>(Landroid/view/View;Landroid/view/View;)V

    .line 327
    .line 328
    .line 329
    goto :goto_1

    .line 330
    :pswitch_10
    move-object p1, v7

    .line 331
    check-cast p1, Ljrz;

    .line 332
    .line 333
    invoke-virtual {p1}, Ljrz;->a()Ljry;

    .line 334
    .line 335
    .line 336
    move-result-object p0

    .line 337
    invoke-virtual {p0}, Ljry;->ordinal()I

    .line 338
    .line 339
    .line 340
    move-result p0

    .line 341
    if-eqz p0, :cond_9

    .line 342
    .line 343
    if-eq p0, v4, :cond_8

    .line 344
    .line 345
    if-eq p0, v3, :cond_8

    .line 346
    .line 347
    if-eq p0, v2, :cond_8

    .line 348
    .line 349
    if-eq p0, v1, :cond_8

    .line 350
    .line 351
    if-ne p0, v0, :cond_7

    .line 352
    .line 353
    sget-object v5, Ljuj;->c:Ljuj;

    .line 354
    .line 355
    goto :goto_1

    .line 356
    :cond_7
    new-instance p0, Ljava/lang/RuntimeException;

    .line 357
    .line 358
    invoke-direct {p0, v5, v5}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 359
    .line 360
    .line 361
    throw p0

    .line 362
    :cond_8
    sget-object v5, Ljuj;->b:Ljuj;

    .line 363
    .line 364
    goto :goto_1

    .line 365
    :cond_9
    sget-object v5, Ljuj;->a:Ljuj;

    .line 366
    .line 367
    goto :goto_1

    .line 368
    :pswitch_11
    move-object p1, v7

    .line 369
    check-cast p1, Lhbe;

    .line 370
    .line 371
    invoke-virtual {p1}, Lhbe;->t()Lozf;

    .line 372
    .line 373
    .line 374
    move-result-object v5

    .line 375
    goto :goto_1

    .line 376
    :pswitch_12
    move-object p1, v7

    .line 377
    check-cast p1, Lhbk;

    .line 378
    .line 379
    invoke-static {p1}, Lkvl;->aa(Lhbk;)Ljro;

    .line 380
    .line 381
    .line 382
    move-result-object v5

    .line 383
    goto :goto_1

    .line 384
    :pswitch_13
    move-object p1, v7

    .line 385
    check-cast p1, Lhbk;

    .line 386
    .line 387
    invoke-static {p1}, Lkvl;->ab(Lhbk;)Ljro;

    .line 388
    .line 389
    .line 390
    move-result-object v5

    .line 391
    :goto_1
    return-object v5

    .line 392
    nop

    .line 393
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
