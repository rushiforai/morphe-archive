.class public final synthetic Lgnr;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/function/Consumer;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;

.field public final synthetic c:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Lhaj;Lduk;Ldwj;I)V
    .locals 0

    .line 1
    iput p4, p0, Lgnr;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lgnr;->b:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Lgnr;->a:Ljava/lang/Object;

    .line 9
    .line 10
    iput-object p3, p0, Lgnr;->c:Ljava/lang/Object;

    .line 11
    .line 12
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 13
    iput p4, p0, Lgnr;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lgnr;->b:Ljava/lang/Object;

    iput-object p2, p0, Lgnr;->c:Ljava/lang/Object;

    iput-object p3, p0, Lgnr;->a:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[B)V
    .locals 0

    .line 14
    iput p4, p0, Lgnr;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lgnr;->a:Ljava/lang/Object;

    iput-object p2, p0, Lgnr;->c:Ljava/lang/Object;

    iput-object p3, p0, Lgnr;->b:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[C)V
    .locals 0

    .line 15
    iput p4, p0, Lgnr;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lgnr;->c:Ljava/lang/Object;

    iput-object p2, p0, Lgnr;->b:Ljava/lang/Object;

    iput-object p3, p0, Lgnr;->a:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[S)V
    .locals 0

    .line 16
    iput p4, p0, Lgnr;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lgnr;->c:Ljava/lang/Object;

    iput-object p2, p0, Lgnr;->a:Ljava/lang/Object;

    iput-object p3, p0, Lgnr;->b:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/Object;I)V
    .locals 0

    .line 17
    iput p4, p0, Lgnr;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lgnr;->a:Ljava/lang/Object;

    iput-object p2, p0, Lgnr;->b:Ljava/lang/Object;

    iput-object p3, p0, Lgnr;->c:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final accept(Ljava/lang/Object;)V
    .locals 21

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget v1, v0, Lgnr;->$cid:I

    .line 4
    .line 5
    const/4 v2, 0x6

    .line 6
    const/16 v3, 0xa

    .line 7
    .line 8
    const/4 v4, -0x1

    .line 9
    const/4 v5, 0x4

    .line 10
    const/4 v6, 0x2

    .line 11
    const/4 v7, 0x0

    .line 12
    const/4 v8, 0x1

    .line 13
    const/4 v9, 0x0

    .line 14
    packed-switch v1, :pswitch_data_0

    .line 15
    .line 16
    .line 17
    move-object/from16 v1, p1

    .line 18
    .line 19
    check-cast v1, Ltlz;

    .line 20
    .line 21
    iget-object v2, v0, Lgnr;->b:Ljava/lang/Object;

    .line 22
    .line 23
    iget-object v3, v0, Lgnr;->a:Ljava/lang/Object;

    .line 24
    .line 25
    iget-object v4, v0, Lgnr;->c:Ljava/lang/Object;

    .line 26
    .line 27
    const-string v0, "AudioFocusHandler.java"

    .line 28
    .line 29
    monitor-enter v4

    .line 30
    goto/16 :goto_d

    .line 31
    .line 32
    :pswitch_0
    move-object/from16 v1, p1

    .line 33
    .line 34
    check-cast v1, Ljava/lang/Void;

    .line 35
    .line 36
    iget-object v1, v0, Lgnr;->b:Ljava/lang/Object;

    .line 37
    .line 38
    iget-object v2, v0, Lgnr;->a:Ljava/lang/Object;

    .line 39
    .line 40
    iget-object v0, v0, Lgnr;->c:Ljava/lang/Object;

    .line 41
    .line 42
    check-cast v0, Lsqf;

    .line 43
    .line 44
    check-cast v2, Lbdi;

    .line 45
    .line 46
    check-cast v1, Labat;

    .line 47
    .line 48
    invoke-virtual {v0, v2, v1}, Lsqf;->d(Lbdi;Labat;)V

    .line 49
    .line 50
    .line 51
    return-void

    .line 52
    :pswitch_1
    move-object/from16 v1, p1

    .line 53
    .line 54
    check-cast v1, Loyr;

    .line 55
    .line 56
    iget-object v1, v0, Lgnr;->b:Ljava/lang/Object;

    .line 57
    .line 58
    iget-object v2, v0, Lgnr;->c:Ljava/lang/Object;

    .line 59
    .line 60
    check-cast v2, Lprd;

    .line 61
    .line 62
    iget-object v3, v2, Lprd;->e:Landroid/view/View;

    .line 63
    .line 64
    invoke-interface {v1, v3}, Lqxf;->A(Landroid/view/View;)Z

    .line 65
    .line 66
    .line 67
    move-result v3

    .line 68
    if-eqz v3, :cond_25

    .line 69
    .line 70
    iput-boolean v9, v2, Lprd;->i:Z

    .line 71
    .line 72
    iget-object v3, v2, Lprd;->d:Lqzm;

    .line 73
    .line 74
    const-string v4, "exit_floating_keyboard_start_showing_timestamp"

    .line 75
    .line 76
    const-string v5, "exit_floating_keyboard_hint_shown_times"

    .line 77
    .line 78
    invoke-virtual {v3, v5, v9}, Lcgm;->b(Ljava/lang/String;I)I

    .line 79
    .line 80
    .line 81
    move-result v5

    .line 82
    const-wide/16 v6, 0x0

    .line 83
    .line 84
    invoke-virtual {v3, v4, v6, v7}, Lcgm;->c(Ljava/lang/String;J)J

    .line 85
    .line 86
    .line 87
    move-result-wide v6

    .line 88
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 89
    .line 90
    .line 91
    move-result-object v4

    .line 92
    invoke-virtual {v4}, Lj$/time/Instant;->toEpochMilli()J

    .line 93
    .line 94
    .line 95
    move-result-wide v9

    .line 96
    sub-long/2addr v9, v6

    .line 97
    sget-object v4, Lprd;->a:Lj$/time/Duration;

    .line 98
    .line 99
    invoke-virtual {v4}, Lj$/time/Duration;->toMillis()J

    .line 100
    .line 101
    .line 102
    move-result-wide v6

    .line 103
    cmp-long v4, v9, v6

    .line 104
    .line 105
    if-lez v4, :cond_0

    .line 106
    .line 107
    add-int/2addr v5, v8

    .line 108
    const-string v4, "exit_floating_keyboard_hint_shown_times"

    .line 109
    .line 110
    invoke-virtual {v3, v4, v5}, Lcgm;->g(Ljava/lang/String;I)V

    .line 111
    .line 112
    .line 113
    :cond_0
    iget-object v0, v0, Lgnr;->a:Ljava/lang/Object;

    .line 114
    .line 115
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 116
    .line 117
    .line 118
    move-result-object v4

    .line 119
    invoke-virtual {v4}, Lj$/time/Instant;->toEpochMilli()J

    .line 120
    .line 121
    .line 122
    move-result-wide v4

    .line 123
    const-string v6, "exit_floating_keyboard_last_shown_timestamp"

    .line 124
    .line 125
    invoke-virtual {v3, v6, v4, v5}, Lcgm;->h(Ljava/lang/String;J)V

    .line 126
    .line 127
    .line 128
    invoke-virtual {v2, v1}, Lprd;->d(Lqxf;)V

    .line 129
    .line 130
    .line 131
    iget-object v1, v2, Lprd;->j:Ljava/lang/Runnable;

    .line 132
    .line 133
    sget-object v2, Lprd;->c:Lj$/time/Duration;

    .line 134
    .line 135
    invoke-virtual {v2}, Lj$/time/Duration;->toMillis()J

    .line 136
    .line 137
    .line 138
    move-result-wide v2

    .line 139
    check-cast v0, Landroid/view/View;

    .line 140
    .line 141
    invoke-virtual {v0, v1, v2, v3}, Landroid/view/View;->postDelayed(Ljava/lang/Runnable;J)Z

    .line 142
    .line 143
    .line 144
    return-void

    .line 145
    :pswitch_2
    sget-object v1, Lnwi;->a:Lxhg;

    .line 146
    .line 147
    invoke-virtual {v1}, Lxgw;->c()Lxhu;

    .line 148
    .line 149
    .line 150
    move-result-object v1

    .line 151
    const-string v3, "Cancelled to check if emojiKitchenBrowseEntryPointEligible"

    .line 152
    .line 153
    const-string v4, "com/google/android/libraries/inputmethod/contentsuggestion/ui/ContentSuggestionConsumer"

    .line 154
    .line 155
    const-string v5, "updateDataResult"

    .line 156
    .line 157
    const/16 v6, 0xd5

    .line 158
    .line 159
    const-string v7, "ContentSuggestionConsumer.java"

    .line 160
    .line 161
    move-object/from16 v2, p1

    .line 162
    .line 163
    invoke-static/range {v1 .. v7}, Ldkc;->h(Lxhu;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;)V

    .line 164
    .line 165
    .line 166
    iget-object v1, v0, Lgnr;->a:Ljava/lang/Object;

    .line 167
    .line 168
    iget-object v2, v0, Lgnr;->c:Ljava/lang/Object;

    .line 169
    .line 170
    iget-object v0, v0, Lgnr;->b:Ljava/lang/Object;

    .line 171
    .line 172
    check-cast v0, Lnwi;

    .line 173
    .line 174
    check-cast v2, Lnsv;

    .line 175
    .line 176
    invoke-virtual {v0, v2, v1, v9}, Lnwi;->i(Lnsv;Lcdh;Z)V

    .line 177
    .line 178
    .line 179
    return-void

    .line 180
    :pswitch_3
    sget-object v1, Lnwi;->a:Lxhg;

    .line 181
    .line 182
    invoke-virtual {v1}, Lxgw;->c()Lxhu;

    .line 183
    .line 184
    .line 185
    move-result-object v1

    .line 186
    const-string v3, "Failed to check if emojiKitchenBrowseEntryPointEligible"

    .line 187
    .line 188
    const-string v4, "com/google/android/libraries/inputmethod/contentsuggestion/ui/ContentSuggestionConsumer"

    .line 189
    .line 190
    const-string v5, "updateDataResult"

    .line 191
    .line 192
    const/16 v6, 0xcc

    .line 193
    .line 194
    const-string v7, "ContentSuggestionConsumer.java"

    .line 195
    .line 196
    move-object/from16 v2, p1

    .line 197
    .line 198
    invoke-static/range {v1 .. v7}, Ldkc;->h(Lxhu;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;)V

    .line 199
    .line 200
    .line 201
    iget-object v1, v0, Lgnr;->a:Ljava/lang/Object;

    .line 202
    .line 203
    iget-object v2, v0, Lgnr;->c:Ljava/lang/Object;

    .line 204
    .line 205
    iget-object v0, v0, Lgnr;->b:Ljava/lang/Object;

    .line 206
    .line 207
    check-cast v0, Lnwi;

    .line 208
    .line 209
    check-cast v2, Lnsv;

    .line 210
    .line 211
    invoke-virtual {v0, v2, v1, v9}, Lnwi;->i(Lnsv;Lcdh;Z)V

    .line 212
    .line 213
    .line 214
    return-void

    .line 215
    :pswitch_4
    move-object/from16 v1, p1

    .line 216
    .line 217
    check-cast v1, Ljava/lang/Boolean;

    .line 218
    .line 219
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 220
    .line 221
    .line 222
    move-result v1

    .line 223
    iget-object v2, v0, Lgnr;->a:Ljava/lang/Object;

    .line 224
    .line 225
    iget-object v3, v0, Lgnr;->c:Ljava/lang/Object;

    .line 226
    .line 227
    iget-object v0, v0, Lgnr;->b:Ljava/lang/Object;

    .line 228
    .line 229
    check-cast v0, Lnwi;

    .line 230
    .line 231
    check-cast v3, Lnsv;

    .line 232
    .line 233
    invoke-virtual {v0, v3, v2, v1}, Lnwi;->i(Lnsv;Lcdh;Z)V

    .line 234
    .line 235
    .line 236
    return-void

    .line 237
    :pswitch_5
    move-object/from16 v1, p1

    .line 238
    .line 239
    check-cast v1, Ljava/lang/Throwable;

    .line 240
    .line 241
    iget-object v2, v0, Lgnr;->c:Ljava/lang/Object;

    .line 242
    .line 243
    sget-object v3, Lwpr;->a:Lwpr;

    .line 244
    .line 245
    check-cast v2, Lnsv;

    .line 246
    .line 247
    iget-object v2, v2, Lnsv;->b:Lwyx;

    .line 248
    .line 249
    iget-object v4, v0, Lgnr;->b:Ljava/lang/Object;

    .line 250
    .line 251
    check-cast v4, Lnwi;

    .line 252
    .line 253
    invoke-virtual {v4, v3, v2}, Lnwi;->c(Lwrk;Lwyx;)V

    .line 254
    .line 255
    .line 256
    iget-object v0, v0, Lgnr;->a:Ljava/lang/Object;

    .line 257
    .line 258
    check-cast v0, Landroid/util/Pair;

    .line 259
    .line 260
    iget-object v0, v0, Landroid/util/Pair;->second:Ljava/lang/Object;

    .line 261
    .line 262
    check-cast v0, Lnss;

    .line 263
    .line 264
    invoke-virtual {v4, v1, v0}, Lnwi;->e(Ljava/lang/Throwable;Lnss;)V

    .line 265
    .line 266
    .line 267
    return-void

    .line 268
    :pswitch_6
    move-object/from16 v1, p1

    .line 269
    .line 270
    check-cast v1, Lnst;

    .line 271
    .line 272
    invoke-static {v1}, Lwrk;->i(Ljava/lang/Object;)Lwrk;

    .line 273
    .line 274
    .line 275
    move-result-object v1

    .line 276
    iget-object v2, v0, Lgnr;->c:Ljava/lang/Object;

    .line 277
    .line 278
    check-cast v2, Lnsv;

    .line 279
    .line 280
    iget-object v2, v2, Lnsv;->b:Lwyx;

    .line 281
    .line 282
    iget-object v3, v0, Lgnr;->b:Ljava/lang/Object;

    .line 283
    .line 284
    check-cast v3, Lnwi;

    .line 285
    .line 286
    invoke-virtual {v3, v1, v2}, Lnwi;->c(Lwrk;Lwyx;)V

    .line 287
    .line 288
    .line 289
    iget-object v0, v0, Lgnr;->a:Ljava/lang/Object;

    .line 290
    .line 291
    check-cast v0, Landroid/util/Pair;

    .line 292
    .line 293
    iget-object v0, v0, Landroid/util/Pair;->second:Ljava/lang/Object;

    .line 294
    .line 295
    check-cast v0, Lnss;

    .line 296
    .line 297
    iget-object v1, v3, Lnwi;->p:Ljat;

    .line 298
    .line 299
    invoke-virtual {v1, v0}, Ljat;->e(Lnss;)V

    .line 300
    .line 301
    .line 302
    return-void

    .line 303
    :pswitch_7
    move-object/from16 v1, p1

    .line 304
    .line 305
    check-cast v1, Lcom/google/android/gms/common/api/Status;

    .line 306
    .line 307
    iget-object v2, v0, Lgnr;->c:Ljava/lang/Object;

    .line 308
    .line 309
    check-cast v2, Lmbk;

    .line 310
    .line 311
    iget-object v3, v2, Lmbk;->c:Ljava/lang/Object;

    .line 312
    .line 313
    check-cast v3, Landroid/os/Handler;

    .line 314
    .line 315
    invoke-static {v3}, Llqe;->ao(Landroid/os/Handler;)V

    .line 316
    .line 317
    .line 318
    invoke-virtual {v1}, Lcom/google/android/gms/common/api/Status;->b()Z

    .line 319
    .line 320
    .line 321
    move-result v3

    .line 322
    iget-object v4, v0, Lgnr;->b:Ljava/lang/Object;

    .line 323
    .line 324
    if-eqz v3, :cond_1

    .line 325
    .line 326
    iget-object v0, v0, Lgnr;->a:Ljava/lang/Object;

    .line 327
    .line 328
    iget-object v1, v2, Lmbk;->a:Ljava/lang/Object;

    .line 329
    .line 330
    check-cast v1, Llna;

    .line 331
    .line 332
    check-cast v4, Llhc;

    .line 333
    .line 334
    invoke-static {v0, v1, v4}, Lmbk;->q(Llrb;Llna;Llhc;)V

    .line 335
    .line 336
    .line 337
    return-void

    .line 338
    :cond_1
    invoke-static {v1}, Llqe;->az(Lcom/google/android/gms/common/api/Status;)Lljf;

    .line 339
    .line 340
    .line 341
    move-result-object v0

    .line 342
    check-cast v4, Llhc;

    .line 343
    .line 344
    invoke-virtual {v4, v0}, Llhc;->k(Ljava/lang/Exception;)V

    .line 345
    .line 346
    .line 347
    return-void

    .line 348
    :pswitch_8
    move-object/from16 v1, p1

    .line 349
    .line 350
    check-cast v1, Lwyx;

    .line 351
    .line 352
    new-instance v4, Ljnk;

    .line 353
    .line 354
    iget-object v6, v0, Lgnr;->a:Ljava/lang/Object;

    .line 355
    .line 356
    invoke-direct {v4, v6, v3}, Ljnk;-><init>(Ljava/lang/Object;I)V

    .line 357
    .line 358
    .line 359
    check-cast v6, Ljtx;

    .line 360
    .line 361
    iget-object v3, v6, Ljtx;->c:Ljto;

    .line 362
    .line 363
    iget-object v6, v0, Lgnr;->b:Ljava/lang/Object;

    .line 364
    .line 365
    check-cast v6, Ljava/lang/String;

    .line 366
    .line 367
    invoke-virtual {v3, v6, v4, v8}, Ljto;->l(Ljava/lang/String;Ljava/lang/Runnable;Z)V

    .line 368
    .line 369
    .line 370
    new-instance v4, Ljnc;

    .line 371
    .line 372
    const/16 v6, 0xc

    .line 373
    .line 374
    invoke-direct {v4, v6}, Ljnc;-><init>(I)V

    .line 375
    .line 376
    .line 377
    new-instance v6, Lcss;

    .line 378
    .line 379
    invoke-direct {v6, v2}, Lcss;-><init>(I)V

    .line 380
    .line 381
    .line 382
    iget-object v0, v0, Lgnr;->c:Ljava/lang/Object;

    .line 383
    .line 384
    invoke-static {v0, v4, v6}, Lpjh;->C(Lorn;Lwqz;Ljava/util/concurrent/Executor;)Lorn;

    .line 385
    .line 386
    .line 387
    move-result-object v0

    .line 388
    sget-object v2, Lhbm;->a:Lhbm;

    .line 389
    .line 390
    iput-object v2, v3, Ljto;->o:Lhbm;

    .line 391
    .line 392
    iput-object v7, v3, Ljto;->v:Lgzz;

    .line 393
    .line 394
    sget-object v2, Lxed;->a:Lwyx;

    .line 395
    .line 396
    iput-object v2, v3, Ljto;->t:Lwyx;

    .line 397
    .line 398
    sget-object v2, Ljtn;->e:Ljtn;

    .line 399
    .line 400
    invoke-virtual {v3, v2}, Ljto;->i(Ljtn;)V

    .line 401
    .line 402
    .line 403
    iget-object v2, v3, Ljto;->g:Lreh;

    .line 404
    .line 405
    invoke-virtual {v2}, Lreh;->J()V

    .line 406
    .line 407
    .line 408
    if-eqz v1, :cond_2

    .line 409
    .line 410
    invoke-static {v1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 411
    .line 412
    .line 413
    move-result-object v1

    .line 414
    new-instance v4, Ljqh;

    .line 415
    .line 416
    invoke-direct {v4, v5}, Ljqh;-><init>(I)V

    .line 417
    .line 418
    .line 419
    invoke-interface {v1, v4}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 420
    .line 421
    .line 422
    move-result-object v1

    .line 423
    sget-object v4, Lwwd;->a:Lj$/util/stream/Collector;

    .line 424
    .line 425
    invoke-interface {v1, v4}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 426
    .line 427
    .line 428
    move-result-object v1

    .line 429
    check-cast v1, Ljava/util/Collection;

    .line 430
    .line 431
    const-class v4, Ljtv;

    .line 432
    .line 433
    invoke-virtual {v2, v4, v1}, Lreh;->H(Ljava/lang/Class;Ljava/util/Collection;)V

    .line 434
    .line 435
    .line 436
    :cond_2
    iget-object v1, v3, Ljto;->l:Lres;

    .line 437
    .line 438
    iget-object v2, v3, Ljto;->f:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 439
    .line 440
    new-instance v4, Ljth;

    .line 441
    .line 442
    invoke-direct {v4, v3}, Ljth;-><init>(Ljto;)V

    .line 443
    .line 444
    .line 445
    invoke-virtual {v1, v2, v0, v4}, Lres;->d(Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;Lorn;Lrer;)V

    .line 446
    .line 447
    .line 448
    return-void

    .line 449
    :pswitch_9
    move-object/from16 v1, p1

    .line 450
    .line 451
    check-cast v1, Lwyx;

    .line 452
    .line 453
    iget-object v2, v0, Lgnr;->a:Ljava/lang/Object;

    .line 454
    .line 455
    sget-object v3, Lxqk;->b:Lxqk;

    .line 456
    .line 457
    move-object v7, v2

    .line 458
    check-cast v7, Lgqs;

    .line 459
    .line 460
    iget-object v10, v7, Lgqs;->b:Lxqk;

    .line 461
    .line 462
    iget-object v11, v0, Lgnr;->c:Ljava/lang/Object;

    .line 463
    .line 464
    if-eq v10, v3, :cond_3

    .line 465
    .line 466
    invoke-virtual {v1}, Lwyx;->isEmpty()Z

    .line 467
    .line 468
    .line 469
    move-result v12

    .line 470
    if-eqz v12, :cond_3

    .line 471
    .line 472
    new-instance v0, Ljava/util/NoSuchElementException;

    .line 473
    .line 474
    invoke-direct {v0}, Ljava/util/NoSuchElementException;-><init>()V

    .line 475
    .line 476
    .line 477
    check-cast v11, Ljmo;

    .line 478
    .line 479
    invoke-virtual {v11, v7, v0}, Ljmo;->p(Lgqs;Ljava/lang/Throwable;)V

    .line 480
    .line 481
    .line 482
    return-void

    .line 483
    :cond_3
    iget-object v0, v0, Lgnr;->b:Ljava/lang/Object;

    .line 484
    .line 485
    check-cast v11, Ljmo;

    .line 486
    .line 487
    iget-object v12, v11, Ljmo;->m:Ljava/util/Map;

    .line 488
    .line 489
    invoke-virtual {v7}, Lgqs;->a()Ljava/lang/String;

    .line 490
    .line 491
    .line 492
    move-result-object v13

    .line 493
    new-instance v14, Ljmn;

    .line 494
    .line 495
    invoke-direct {v14, v0, v1}, Ljmn;-><init>(Lorn;Ljava/util/List;)V

    .line 496
    .line 497
    .line 498
    invoke-interface {v12, v13, v14}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 499
    .line 500
    .line 501
    iget-object v0, v11, Ljmo;->o:Lwyx;

    .line 502
    .line 503
    invoke-virtual {v0, v2}, Lwyx;->indexOf(Ljava/lang/Object;)I

    .line 504
    .line 505
    .line 506
    move-result v0

    .line 507
    if-eq v0, v4, :cond_25

    .line 508
    .line 509
    if-ne v10, v3, :cond_5

    .line 510
    .line 511
    invoke-interface {v1}, Ljava/util/List;->isEmpty()Z

    .line 512
    .line 513
    .line 514
    move-result v2

    .line 515
    if-eqz v2, :cond_4

    .line 516
    .line 517
    iget-object v1, v11, Ljmo;->b:Landroid/content/Context;

    .line 518
    .line 519
    new-instance v2, Ljmr;

    .line 520
    .line 521
    const v3, 0x7f14044a

    .line 522
    .line 523
    .line 524
    invoke-virtual {v1, v3}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 525
    .line 526
    .line 527
    move-result-object v1

    .line 528
    invoke-direct {v2, v1}, Ljmr;-><init>(Ljava/lang/String;)V

    .line 529
    .line 530
    .line 531
    invoke-static {v2}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 532
    .line 533
    .line 534
    move-result-object v1

    .line 535
    goto :goto_0

    .line 536
    :cond_4
    invoke-static {v1}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 537
    .line 538
    .line 539
    move-result-object v1

    .line 540
    :goto_0
    iget-object v2, v11, Ljmo;->l:Lwyx;

    .line 541
    .line 542
    invoke-static {v1, v2}, Lwcs;->ae(Ljava/util/List;Ljava/lang/Object;)Z

    .line 543
    .line 544
    .line 545
    move-result v2

    .line 546
    if-nez v2, :cond_25

    .line 547
    .line 548
    iput-object v1, v11, Ljmo;->l:Lwyx;

    .line 549
    .line 550
    invoke-virtual {v11, v0, v1}, Ljmo;->r(ILjava/util/List;)V

    .line 551
    .line 552
    .line 553
    return-void

    .line 554
    :cond_5
    sget-object v2, Lojp;->i:Lomh;

    .line 555
    .line 556
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    .line 557
    .line 558
    .line 559
    move-result-object v2

    .line 560
    check-cast v2, Ljava/lang/Long;

    .line 561
    .line 562
    invoke-virtual {v2}, Ljava/lang/Long;->intValue()I

    .line 563
    .line 564
    .line 565
    move-result v2

    .line 566
    iget-object v3, v11, Ljmo;->j:Lcom/google/android/libraries/inputmethod/recyclerview/StableStaggeredGridLayoutManager;

    .line 567
    .line 568
    iget v3, v3, Landroid/support/v7/widget/StaggeredGridLayoutManager;->a:I

    .line 569
    .line 570
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 571
    .line 572
    .line 573
    move-result v4

    .line 574
    if-ge v4, v2, :cond_6

    .line 575
    .line 576
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 577
    .line 578
    .line 579
    move-result v2

    .line 580
    goto/16 :goto_9

    .line 581
    .line 582
    :cond_6
    if-lt v3, v6, :cond_13

    .line 583
    .line 584
    add-int/lit8 v4, v2, -0x1

    .line 585
    .line 586
    invoke-static {v8, v4}, Ljava/lang/Math;->max(II)I

    .line 587
    .line 588
    .line 589
    move-result v4

    .line 590
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 591
    .line 592
    .line 593
    move-result v6

    .line 594
    add-int/lit8 v10, v2, 0x2

    .line 595
    .line 596
    invoke-static {v6, v10}, Ljava/lang/Math;->min(II)I

    .line 597
    .line 598
    .line 599
    move-result v6

    .line 600
    const v10, 0x7f7fffff    # Float.MAX_VALUE

    .line 601
    .line 602
    .line 603
    move v12, v2

    .line 604
    :goto_1
    if-gt v4, v6, :cond_12

    .line 605
    .line 606
    if-gtz v4, :cond_7

    .line 607
    .line 608
    move/from16 v16, v8

    .line 609
    .line 610
    const/4 v13, 0x0

    .line 611
    goto/16 :goto_7

    .line 612
    .line 613
    :cond_7
    new-array v14, v3, [F

    .line 614
    .line 615
    move v15, v9

    .line 616
    :goto_2
    if-ge v15, v4, :cond_b

    .line 617
    .line 618
    invoke-interface {v1, v15}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 619
    .line 620
    .line 621
    move-result-object v16

    .line 622
    move-object/from16 v13, v16

    .line 623
    .line 624
    check-cast v13, Lozf;

    .line 625
    .line 626
    move/from16 v16, v8

    .line 627
    .line 628
    iget v8, v13, Lozf;->f:I

    .line 629
    .line 630
    const/high16 v17, 0x3f800000    # 1.0f

    .line 631
    .line 632
    if-lez v8, :cond_8

    .line 633
    .line 634
    iget v13, v13, Lozf;->g:I

    .line 635
    .line 636
    if-lez v13, :cond_8

    .line 637
    .line 638
    int-to-float v13, v13

    .line 639
    int-to-float v8, v8

    .line 640
    div-float v17, v13, v8

    .line 641
    .line 642
    :cond_8
    move v13, v9

    .line 643
    move/from16 v8, v16

    .line 644
    .line 645
    :goto_3
    if-ge v8, v3, :cond_a

    .line 646
    .line 647
    aget v18, v14, v8

    .line 648
    .line 649
    aget v19, v14, v13

    .line 650
    .line 651
    cmpg-float v18, v18, v19

    .line 652
    .line 653
    if-gez v18, :cond_9

    .line 654
    .line 655
    move v13, v8

    .line 656
    :cond_9
    add-int/lit8 v8, v8, 0x1

    .line 657
    .line 658
    goto :goto_3

    .line 659
    :cond_a
    aget v8, v14, v13

    .line 660
    .line 661
    add-float v8, v8, v17

    .line 662
    .line 663
    aput v8, v14, v13

    .line 664
    .line 665
    add-int/lit8 v15, v15, 0x1

    .line 666
    .line 667
    move/from16 v8, v16

    .line 668
    .line 669
    goto :goto_2

    .line 670
    :cond_b
    move/from16 v16, v8

    .line 671
    .line 672
    const/16 p0, 0x0

    .line 673
    .line 674
    move/from16 v13, p0

    .line 675
    .line 676
    move v8, v9

    .line 677
    :goto_4
    if-ge v8, v3, :cond_f

    .line 678
    .line 679
    add-int/lit8 v15, v8, 0x1

    .line 680
    .line 681
    move v5, v15

    .line 682
    :goto_5
    if-ge v5, v3, :cond_e

    .line 683
    .line 684
    aget v18, v14, v5

    .line 685
    .line 686
    aget v19, v14, v8

    .line 687
    .line 688
    sub-float v9, v18, v19

    .line 689
    .line 690
    cmpl-float v18, v9, p0

    .line 691
    .line 692
    if-lez v18, :cond_c

    .line 693
    .line 694
    add-float/2addr v9, v9

    .line 695
    goto :goto_6

    .line 696
    :cond_c
    neg-float v9, v9

    .line 697
    :goto_6
    cmpl-float v18, v9, v13

    .line 698
    .line 699
    if-lez v18, :cond_d

    .line 700
    .line 701
    move v13, v9

    .line 702
    :cond_d
    add-int/lit8 v5, v5, 0x1

    .line 703
    .line 704
    goto :goto_5

    .line 705
    :cond_e
    move v8, v15

    .line 706
    goto :goto_4

    .line 707
    :cond_f
    :goto_7
    cmpg-float v5, v13, v10

    .line 708
    .line 709
    if-ne v4, v2, :cond_10

    .line 710
    .line 711
    if-gtz v5, :cond_11

    .line 712
    .line 713
    goto :goto_8

    .line 714
    :cond_10
    if-gez v5, :cond_11

    .line 715
    .line 716
    :goto_8
    move v12, v4

    .line 717
    move v10, v13

    .line 718
    :cond_11
    add-int/lit8 v4, v4, 0x1

    .line 719
    .line 720
    move/from16 v8, v16

    .line 721
    .line 722
    const/4 v9, 0x0

    .line 723
    goto :goto_1

    .line 724
    :cond_12
    move v2, v12

    .line 725
    :cond_13
    :goto_9
    invoke-virtual {v1}, Lwyx;->size()I

    .line 726
    .line 727
    .line 728
    move-result v3

    .line 729
    const/4 v4, 0x0

    .line 730
    invoke-virtual {v1, v4, v2}, Lwyx;->c(II)Lwyx;

    .line 731
    .line 732
    .line 733
    move-result-object v1

    .line 734
    new-instance v4, Lwys;

    .line 735
    .line 736
    const/4 v5, 0x4

    .line 737
    invoke-direct {v4, v5}, Lwym;-><init>(I)V

    .line 738
    .line 739
    .line 740
    invoke-virtual {v4, v1}, Lwys;->j(Ljava/lang/Iterable;)V

    .line 741
    .line 742
    .line 743
    if-le v3, v2, :cond_14

    .line 744
    .line 745
    new-instance v1, Ljmw;

    .line 746
    .line 747
    invoke-direct {v1, v7}, Ljmw;-><init>(Lgqs;)V

    .line 748
    .line 749
    .line 750
    invoke-virtual {v4, v1}, Lwys;->h(Ljava/lang/Object;)V

    .line 751
    .line 752
    .line 753
    :cond_14
    invoke-virtual {v4}, Lwys;->g()Lwyx;

    .line 754
    .line 755
    .line 756
    move-result-object v1

    .line 757
    invoke-virtual {v11, v0, v1}, Ljmo;->r(ILjava/util/List;)V

    .line 758
    .line 759
    .line 760
    return-void

    .line 761
    :pswitch_a
    move-object/from16 v1, p1

    .line 762
    .line 763
    check-cast v1, Lwyx;

    .line 764
    .line 765
    iget-object v2, v0, Lgnr;->b:Ljava/lang/Object;

    .line 766
    .line 767
    iget-object v3, v0, Lgnr;->c:Ljava/lang/Object;

    .line 768
    .line 769
    iget-object v0, v0, Lgnr;->a:Ljava/lang/Object;

    .line 770
    .line 771
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonKeyboardM2;

    .line 772
    .line 773
    check-cast v3, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonRecyclerView;

    .line 774
    .line 775
    check-cast v2, Ljava/lang/String;

    .line 776
    .line 777
    invoke-virtual {v0, v3, v1, v2}, Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonKeyboardM2;->o(Lcom/google/android/apps/inputmethod/libs/search/emoticon/EmoticonRecyclerView;Lwyx;Ljava/lang/String;)V

    .line 778
    .line 779
    .line 780
    return-void

    .line 781
    :pswitch_b
    sget-object v1, Ljhq;->a:Lxhg;

    .line 782
    .line 783
    invoke-virtual {v1}, Lxgw;->d()Lxhu;

    .line 784
    .line 785
    .line 786
    move-result-object v10

    .line 787
    const-string v12, "Failed to fetch results."

    .line 788
    .line 789
    const-string v13, "com/google/android/apps/inputmethod/libs/search/emojikitchenbrowse/shared/EmojiKitchenBrowseKeyboardTabletController"

    .line 790
    .line 791
    const-string v14, "start"

    .line 792
    .line 793
    const/16 v15, 0x128

    .line 794
    .line 795
    const-string v16, "EmojiKitchenBrowseKeyboardTabletController.java"

    .line 796
    .line 797
    move-object/from16 v11, p1

    .line 798
    .line 799
    invoke-static/range {v10 .. v16}, Ldkc;->h(Lxhu;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;)V

    .line 800
    .line 801
    .line 802
    iget-object v1, v0, Lgnr;->b:Ljava/lang/Object;

    .line 803
    .line 804
    iget-object v2, v0, Lgnr;->a:Ljava/lang/Object;

    .line 805
    .line 806
    iget-object v0, v0, Lgnr;->c:Ljava/lang/Object;

    .line 807
    .line 808
    sget-object v3, Lxej;->a:Lxej;

    .line 809
    .line 810
    check-cast v0, Ljhq;

    .line 811
    .line 812
    check-cast v2, Landroid/view/inputmethod/EditorInfo;

    .line 813
    .line 814
    check-cast v1, Lojw;

    .line 815
    .line 816
    invoke-virtual {v0, v2, v3, v7, v1}, Ljhq;->c(Landroid/view/inputmethod/EditorInfo;Lxaf;Ljava/lang/String;Lojw;)V

    .line 817
    .line 818
    .line 819
    return-void

    .line 820
    :pswitch_c
    move-object/from16 v1, p1

    .line 821
    .line 822
    check-cast v1, Lxaf;

    .line 823
    .line 824
    iget-object v2, v0, Lgnr;->a:Ljava/lang/Object;

    .line 825
    .line 826
    move-object v3, v2

    .line 827
    check-cast v3, Lcom/google/android/apps/inputmethod/libs/search/emojikitchenbrowse/EmojiKitchenBrowseKeyboard;

    .line 828
    .line 829
    iget-object v4, v3, Lcom/google/android/apps/inputmethod/libs/search/emojikitchenbrowse/EmojiKitchenBrowseKeyboard;->d:Ljava/util/concurrent/atomic/AtomicReference;

    .line 830
    .line 831
    invoke-virtual {v4, v1}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 832
    .line 833
    .line 834
    check-cast v2, Lcom/google/android/apps/inputmethod/libs/search/keyboard/AbstractSearchResultKeyboard;

    .line 835
    .line 836
    invoke-virtual {v2}, Lcom/google/android/apps/inputmethod/libs/search/keyboard/AbstractSearchResultKeyboard;->R()Ljava/lang/String;

    .line 837
    .line 838
    .line 839
    move-result-object v2

    .line 840
    invoke-static {v2}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 841
    .line 842
    .line 843
    move-result v4

    .line 844
    iget-object v5, v0, Lgnr;->c:Ljava/lang/Object;

    .line 845
    .line 846
    if-nez v4, :cond_15

    .line 847
    .line 848
    iget-object v4, v3, Lcom/google/android/apps/inputmethod/libs/search/emojikitchenbrowse/EmojiKitchenBrowseKeyboard;->b:Loee;

    .line 849
    .line 850
    invoke-virtual {v4, v2}, Loee;->j(Ljava/lang/String;)Ljava/lang/String;

    .line 851
    .line 852
    .line 853
    move-result-object v4

    .line 854
    invoke-virtual {v1, v4}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 855
    .line 856
    .line 857
    move-result v4

    .line 858
    if-eqz v4, :cond_15

    .line 859
    .line 860
    move-object v7, v2

    .line 861
    goto :goto_a

    .line 862
    :cond_15
    if-eqz v5, :cond_16

    .line 863
    .line 864
    iget-object v2, v3, Lcom/google/android/apps/inputmethod/libs/search/emojikitchenbrowse/EmojiKitchenBrowseKeyboard;->b:Loee;

    .line 865
    .line 866
    move-object v4, v5

    .line 867
    check-cast v4, Lnsu;

    .line 868
    .line 869
    iget-object v4, v4, Lnsu;->b:Ljava/lang/String;

    .line 870
    .line 871
    invoke-virtual {v2, v4}, Loee;->j(Ljava/lang/String;)Ljava/lang/String;

    .line 872
    .line 873
    .line 874
    move-result-object v2

    .line 875
    invoke-virtual {v1, v2}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 876
    .line 877
    .line 878
    move-result v2

    .line 879
    if-eqz v2, :cond_16

    .line 880
    .line 881
    move-object v7, v4

    .line 882
    :cond_16
    :goto_a
    if-eqz v7, :cond_17

    .line 883
    .line 884
    invoke-static {v5}, Lwrk;->h(Ljava/lang/Object;)Lwrk;

    .line 885
    .line 886
    .line 887
    move-result-object v2

    .line 888
    iput-object v2, v3, Lcom/google/android/apps/inputmethod/libs/search/emojikitchenbrowse/EmojiKitchenBrowseKeyboard;->i:Lwrk;

    .line 889
    .line 890
    iput-object v7, v3, Lcom/google/android/apps/inputmethod/libs/search/emojikitchenbrowse/EmojiKitchenBrowseKeyboard;->h:Ljava/lang/String;

    .line 891
    .line 892
    :cond_17
    iget-object v0, v0, Lgnr;->b:Ljava/lang/Object;

    .line 893
    .line 894
    check-cast v0, Lojw;

    .line 895
    .line 896
    invoke-virtual {v3, v1, v7, v0}, Lcom/google/android/apps/inputmethod/libs/search/emojikitchenbrowse/EmojiKitchenBrowseKeyboard;->E(Lxaf;Ljava/lang/String;Lojw;)V

    .line 897
    .line 898
    .line 899
    return-void

    .line 900
    :pswitch_d
    move-object/from16 v7, p1

    .line 901
    .line 902
    check-cast v7, Ljava/lang/Throwable;

    .line 903
    .line 904
    sget-object v8, Ljhc;->p:Lxhg;

    .line 905
    .line 906
    invoke-virtual {v8}, Lxgw;->d()Lxhu;

    .line 907
    .line 908
    .line 909
    move-result-object v1

    .line 910
    const-string v2, "Failed to search emojis"

    .line 911
    .line 912
    const-string v3, "com/google/android/apps/inputmethod/libs/search/emoji/standard/EmojiSearchExtension"

    .line 913
    .line 914
    const-string v4, "requestEmojiSearchSuggestions"

    .line 915
    .line 916
    const-string v6, "EmojiSearchExtension.java"

    .line 917
    .line 918
    const/16 v5, 0x16a

    .line 919
    .line 920
    invoke-static/range {v1 .. v7}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 921
    .line 922
    .line 923
    iget-object v1, v0, Lgnr;->c:Ljava/lang/Object;

    .line 924
    .line 925
    check-cast v1, Ljhc;

    .line 926
    .line 927
    iget-object v1, v1, Ljhc;->s:Lwyx;

    .line 928
    .line 929
    iget-object v2, v0, Lgnr;->b:Ljava/lang/Object;

    .line 930
    .line 931
    invoke-static {v2, v1}, Lwcs;->ae(Ljava/util/List;Ljava/lang/Object;)Z

    .line 932
    .line 933
    .line 934
    move-result v1

    .line 935
    if-nez v1, :cond_18

    .line 936
    .line 937
    invoke-virtual {v8}, Lxgw;->d()Lxhu;

    .line 938
    .line 939
    .line 940
    move-result-object v0

    .line 941
    check-cast v0, Lxhd;

    .line 942
    .line 943
    const-string v1, "com/google/android/apps/inputmethod/libs/search/emoji/standard/EmojiSearchExtension"

    .line 944
    .line 945
    const-string v2, "requestEmojiSearchSuggestions"

    .line 946
    .line 947
    const/16 v3, 0x16c

    .line 948
    .line 949
    invoke-interface {v0, v1, v2, v3, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 950
    .line 951
    .line 952
    move-result-object v0

    .line 953
    check-cast v0, Lxhd;

    .line 954
    .line 955
    const-string v1, "Search terms have changed during search. Ignoring search failure."

    .line 956
    .line 957
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 958
    .line 959
    .line 960
    return-void

    .line 961
    :cond_18
    iget-object v0, v0, Lgnr;->a:Ljava/lang/Object;

    .line 962
    .line 963
    instance-of v1, v7, Ljey;

    .line 964
    .line 965
    if-eqz v1, :cond_19

    .line 966
    .line 967
    check-cast v7, Ljey;

    .line 968
    .line 969
    invoke-static {v7}, Lkvl;->as(Ljey;)Z

    .line 970
    .line 971
    .line 972
    move-result v1

    .line 973
    if-eqz v1, :cond_19

    .line 974
    .line 975
    invoke-interface {v0, v7}, Ljfu;->l(Ljey;)V

    .line 976
    .line 977
    .line 978
    return-void

    .line 979
    :cond_19
    sget-object v1, Lxed;->a:Lwyx;

    .line 980
    .line 981
    invoke-interface {v0, v1}, Ljfu;->k(Lwyx;)V

    .line 982
    .line 983
    .line 984
    return-void

    .line 985
    :pswitch_e
    move-object/from16 v1, p1

    .line 986
    .line 987
    check-cast v1, Lwyx;

    .line 988
    .line 989
    iget-object v2, v0, Lgnr;->c:Ljava/lang/Object;

    .line 990
    .line 991
    check-cast v2, Ljhc;

    .line 992
    .line 993
    iget-object v2, v2, Ljhc;->s:Lwyx;

    .line 994
    .line 995
    iget-object v3, v0, Lgnr;->b:Ljava/lang/Object;

    .line 996
    .line 997
    invoke-static {v3, v2}, Lwcs;->ae(Ljava/util/List;Ljava/lang/Object;)Z

    .line 998
    .line 999
    .line 1000
    move-result v2

    .line 1001
    if-eqz v2, :cond_1a

    .line 1002
    .line 1003
    iget-object v0, v0, Lgnr;->a:Ljava/lang/Object;

    .line 1004
    .line 1005
    invoke-interface {v0, v1}, Ljfu;->k(Lwyx;)V

    .line 1006
    .line 1007
    .line 1008
    return-void

    .line 1009
    :cond_1a
    sget-object v0, Ljhc;->p:Lxhg;

    .line 1010
    .line 1011
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 1012
    .line 1013
    .line 1014
    move-result-object v0

    .line 1015
    check-cast v0, Lxhd;

    .line 1016
    .line 1017
    const-string v1, "com/google/android/apps/inputmethod/libs/search/emoji/standard/EmojiSearchExtension"

    .line 1018
    .line 1019
    const-string v2, "requestEmojiSearchSuggestions"

    .line 1020
    .line 1021
    const/16 v3, 0x163

    .line 1022
    .line 1023
    const-string v4, "EmojiSearchExtension.java"

    .line 1024
    .line 1025
    invoke-interface {v0, v1, v2, v3, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1026
    .line 1027
    .line 1028
    move-result-object v0

    .line 1029
    check-cast v0, Lxhd;

    .line 1030
    .line 1031
    const-string v1, "Search terms have changed during search. Ignoring search results."

    .line 1032
    .line 1033
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 1034
    .line 1035
    .line 1036
    return-void

    .line 1037
    :pswitch_f
    move/from16 v16, v8

    .line 1038
    .line 1039
    move-object/from16 v1, p1

    .line 1040
    .line 1041
    check-cast v1, Lrco;

    .line 1042
    .line 1043
    invoke-static {v1}, Lhqm;->f(Lrco;)Z

    .line 1044
    .line 1045
    .line 1046
    move-result v12

    .line 1047
    iget-object v4, v0, Lgnr;->c:Ljava/lang/Object;

    .line 1048
    .line 1049
    sget-object v5, Louz;->d:Louz;

    .line 1050
    .line 1051
    move-object v7, v4

    .line 1052
    check-cast v7, Liaq;

    .line 1053
    .line 1054
    invoke-virtual {v7}, Liaq;->d()Lj$/time/Duration;

    .line 1055
    .line 1056
    .line 1057
    move-result-object v4

    .line 1058
    new-array v3, v3, [Ljava/lang/Object;

    .line 1059
    .line 1060
    const/16 v20, 0x0

    .line 1061
    .line 1062
    aput-object v4, v3, v20

    .line 1063
    .line 1064
    iget-object v4, v0, Lgnr;->b:Ljava/lang/Object;

    .line 1065
    .line 1066
    invoke-virtual {v7}, Liaq;->f()Ljava/lang/String;

    .line 1067
    .line 1068
    .line 1069
    move-result-object v8

    .line 1070
    aput-object v8, v3, v6

    .line 1071
    .line 1072
    iget-object v0, v0, Lgnr;->a:Ljava/lang/Object;

    .line 1073
    .line 1074
    check-cast v0, Liam;

    .line 1075
    .line 1076
    iget-object v0, v0, Liam;->b:Lyxd;

    .line 1077
    .line 1078
    invoke-static {v12}, Liaq;->i(Z)Ljava/lang/String;

    .line 1079
    .line 1080
    .line 1081
    move-result-object v6

    .line 1082
    const/16 v17, 0x4

    .line 1083
    .line 1084
    aput-object v6, v3, v17

    .line 1085
    .line 1086
    iget-object v6, v7, Liaq;->ac:Lhzh;

    .line 1087
    .line 1088
    invoke-virtual {v6}, Lhzh;->a()Louu;

    .line 1089
    .line 1090
    .line 1091
    move-result-object v8

    .line 1092
    const/4 v9, 0x5

    .line 1093
    aput-object v8, v3, v9

    .line 1094
    .line 1095
    invoke-virtual {v7}, Liaq;->b()Lrmc;

    .line 1096
    .line 1097
    .line 1098
    move-result-object v8

    .line 1099
    aput-object v8, v3, v2

    .line 1100
    .line 1101
    invoke-virtual {v7}, Liaq;->L()Z

    .line 1102
    .line 1103
    .line 1104
    move-result v2

    .line 1105
    invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 1106
    .line 1107
    .line 1108
    move-result-object v2

    .line 1109
    const/4 v8, 0x7

    .line 1110
    aput-object v2, v3, v8

    .line 1111
    .line 1112
    invoke-virtual {v7}, Liaq;->K()Z

    .line 1113
    .line 1114
    .line 1115
    move-result v2

    .line 1116
    invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 1117
    .line 1118
    .line 1119
    move-result-object v2

    .line 1120
    const/16 v8, 0x8

    .line 1121
    .line 1122
    aput-object v2, v3, v8

    .line 1123
    .line 1124
    iget-object v2, v1, Lrco;->i:Lj$/util/Optional;

    .line 1125
    .line 1126
    const-string v8, ""

    .line 1127
    .line 1128
    invoke-virtual {v2, v8}, Lj$/util/Optional;->orElse(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1129
    .line 1130
    .line 1131
    move-result-object v2

    .line 1132
    aput-object v4, v3, v16

    .line 1133
    .line 1134
    const/4 v8, 0x3

    .line 1135
    aput-object v0, v3, v8

    .line 1136
    .line 1137
    const/16 v0, 0x9

    .line 1138
    .line 1139
    aput-object v2, v3, v0

    .line 1140
    .line 1141
    iget-object v0, v7, Liaq;->f:Lqhw;

    .line 1142
    .line 1143
    invoke-interface {v0, v5, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 1144
    .line 1145
    .line 1146
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 1147
    .line 1148
    .line 1149
    move-result-object v9

    .line 1150
    invoke-virtual {v9}, Lj$/time/Instant;->hashCode()I

    .line 1151
    .line 1152
    .line 1153
    move-result v0

    .line 1154
    const-string v2, "GetGenAiResponseForPrompt"

    .line 1155
    .line 1156
    invoke-static {v2, v0}, Lrxk;->b(Ljava/lang/String;I)V

    .line 1157
    .line 1158
    .line 1159
    invoke-virtual {v6, v1}, Lhzh;->h(Lrco;)Lycb;

    .line 1160
    .line 1161
    .line 1162
    move-result-object v8

    .line 1163
    move-object v10, v4

    .line 1164
    check-cast v10, Ljava/lang/String;

    .line 1165
    .line 1166
    const/4 v11, 0x0

    .line 1167
    invoke-virtual/range {v7 .. v12}, Liaq;->p(Lycb;Lj$/time/Instant;Ljava/lang/String;ZZ)V

    .line 1168
    .line 1169
    .line 1170
    return-void

    .line 1171
    :pswitch_10
    move-object/from16 v1, p1

    .line 1172
    .line 1173
    check-cast v1, Lhmg;

    .line 1174
    .line 1175
    iget-object v2, v0, Lgnr;->b:Ljava/lang/Object;

    .line 1176
    .line 1177
    iget-object v3, v0, Lgnr;->c:Ljava/lang/Object;

    .line 1178
    .line 1179
    iget-object v0, v0, Lgnr;->a:Ljava/lang/Object;

    .line 1180
    .line 1181
    check-cast v0, Lhkw;

    .line 1182
    .line 1183
    check-cast v3, Ljava/lang/String;

    .line 1184
    .line 1185
    check-cast v2, Ljava/lang/String;

    .line 1186
    .line 1187
    invoke-virtual {v0, v3, v2, v1}, Lhkw;->g(Ljava/lang/String;Ljava/lang/String;Lhmg;)V

    .line 1188
    .line 1189
    .line 1190
    return-void

    .line 1191
    :pswitch_11
    move-object/from16 v1, p1

    .line 1192
    .line 1193
    check-cast v1, Lwyx;

    .line 1194
    .line 1195
    invoke-virtual {v1}, Lwyx;->isEmpty()Z

    .line 1196
    .line 1197
    .line 1198
    move-result v2

    .line 1199
    iget-object v3, v0, Lgnr;->c:Ljava/lang/Object;

    .line 1200
    .line 1201
    iget-object v4, v0, Lgnr;->b:Ljava/lang/Object;

    .line 1202
    .line 1203
    if-eqz v2, :cond_1b

    .line 1204
    .line 1205
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 1206
    .line 1207
    const-string v1, "Get empty ek sticker data"

    .line 1208
    .line 1209
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 1210
    .line 1211
    .line 1212
    invoke-interface {v3, v0}, Ldwj;->e(Ljava/lang/Exception;)V

    .line 1213
    .line 1214
    .line 1215
    return-void

    .line 1216
    :cond_1b
    const/4 v2, 0x0

    .line 1217
    :try_start_0
    invoke-virtual {v1, v2}, Lwyx;->get(I)Ljava/lang/Object;

    .line 1218
    .line 1219
    .line 1220
    move-result-object v1

    .line 1221
    check-cast v1, Lnst;

    .line 1222
    .line 1223
    iget-object v1, v1, Lnst;->a:Lozf;

    .line 1224
    .line 1225
    iget-object v2, v1, Lozf;->t:Ljava/lang/Object;

    .line 1226
    .line 1227
    move-object v5, v4

    .line 1228
    check-cast v5, Lhaj;

    .line 1229
    .line 1230
    iget-object v5, v5, Lhaj;->a:Landroid/content/Context;

    .line 1231
    .line 1232
    invoke-static {v5}, Lowi;->a(Landroid/content/Context;)Ldtn;

    .line 1233
    .line 1234
    .line 1235
    move-result-object v5

    .line 1236
    invoke-virtual {v5}, Ldtn;->c()Lduq;

    .line 1237
    .line 1238
    .line 1239
    move-result-object v5

    .line 1240
    invoke-virtual {v5, v2}, Lduq;->c(Ljava/lang/Object;)Ljava/util/List;

    .line 1241
    .line 1242
    .line 1243
    move-result-object v5

    .line 1244
    invoke-interface {v5}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 1245
    .line 1246
    .line 1247
    move-result-object v5

    .line 1248
    :goto_b
    invoke-interface {v5}, Ljava/util/Iterator;->hasNext()Z

    .line 1249
    .line 1250
    .line 1251
    move-result v6

    .line 1252
    if-eqz v6, :cond_1f

    .line 1253
    .line 1254
    invoke-interface {v5}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 1255
    .line 1256
    .line 1257
    move-result-object v6

    .line 1258
    check-cast v6, Leaw;

    .line 1259
    .line 1260
    iget v8, v1, Lozf;->f:I

    .line 1261
    .line 1262
    iget v9, v1, Lozf;->g:I

    .line 1263
    .line 1264
    new-instance v10, Ldwb;

    .line 1265
    .line 1266
    invoke-direct {v10}, Ldwb;-><init>()V

    .line 1267
    .line 1268
    .line 1269
    invoke-interface {v6, v2, v8, v9, v10}, Leaw;->b(Ljava/lang/Object;IILdwb;)Limy;

    .line 1270
    .line 1271
    .line 1272
    move-result-object v6

    .line 1273
    if-eqz v6, :cond_1e

    .line 1274
    .line 1275
    const-class v8, Ljava/nio/ByteBuffer;

    .line 1276
    .line 1277
    iget-object v6, v6, Limy;->b:Ljava/lang/Object;

    .line 1278
    .line 1279
    invoke-interface {v6}, Ldwk;->a()Ljava/lang/Class;

    .line 1280
    .line 1281
    .line 1282
    move-result-object v9

    .line 1283
    invoke-virtual {v8, v9}, Ljava/lang/Class;->isAssignableFrom(Ljava/lang/Class;)Z

    .line 1284
    .line 1285
    .line 1286
    move-result v8
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0

    .line 1287
    if-eqz v8, :cond_1e

    .line 1288
    .line 1289
    monitor-enter v4

    .line 1290
    :try_start_1
    move-object v1, v4

    .line 1291
    check-cast v1, Lhaj;

    .line 1292
    .line 1293
    iput-object v7, v1, Lhaj;->b:Lorm;

    .line 1294
    .line 1295
    move-object v1, v4

    .line 1296
    check-cast v1, Lhaj;

    .line 1297
    .line 1298
    iget-boolean v1, v1, Lhaj;->d:Z

    .line 1299
    .line 1300
    if-nez v1, :cond_1c

    .line 1301
    .line 1302
    move-object v2, v4

    .line 1303
    check-cast v2, Lhaj;

    .line 1304
    .line 1305
    iput-object v6, v2, Lhaj;->c:Ldwk;

    .line 1306
    .line 1307
    :cond_1c
    monitor-exit v4
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 1308
    if-eqz v1, :cond_1d

    .line 1309
    .line 1310
    new-instance v0, Ljava/util/concurrent/CancellationException;

    .line 1311
    .line 1312
    const-string v1, "Glide request cancelled before starting delegate fetcher"

    .line 1313
    .line 1314
    invoke-direct {v0, v1}, Ljava/util/concurrent/CancellationException;-><init>(Ljava/lang/String;)V

    .line 1315
    .line 1316
    .line 1317
    invoke-interface {v3, v0}, Ldwj;->e(Ljava/lang/Exception;)V

    .line 1318
    .line 1319
    .line 1320
    return-void

    .line 1321
    :cond_1d
    iget-object v0, v0, Lgnr;->a:Ljava/lang/Object;

    .line 1322
    .line 1323
    check-cast v0, Lduk;

    .line 1324
    .line 1325
    invoke-interface {v6, v0, v3}, Ldwk;->f(Lduk;Ldwj;)V

    .line 1326
    .line 1327
    .line 1328
    return-void

    .line 1329
    :goto_c
    :try_start_2
    monitor-exit v4
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 1330
    throw v0

    .line 1331
    :catchall_0
    move-exception v0

    .line 1332
    goto :goto_c

    .line 1333
    :cond_1e
    goto :goto_b

    .line 1334
    :cond_1f
    :try_start_3
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 1335
    .line 1336
    const-string v1, "Failed to fallback to glide fetcher"

    .line 1337
    .line 1338
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 1339
    .line 1340
    .line 1341
    throw v0
    :try_end_3
    .catch Ljava/lang/RuntimeException; {:try_start_3 .. :try_end_3} :catch_0

    .line 1342
    :catch_0
    move-exception v0

    .line 1343
    invoke-interface {v3, v0}, Ldwj;->e(Ljava/lang/Exception;)V

    .line 1344
    .line 1345
    .line 1346
    return-void

    .line 1347
    :pswitch_12
    move-object/from16 v1, p1

    .line 1348
    .line 1349
    check-cast v1, Lfqz;

    .line 1350
    .line 1351
    iget-object v2, v0, Lgnr;->a:Ljava/lang/Object;

    .line 1352
    .line 1353
    iget-object v3, v0, Lgnr;->c:Ljava/lang/Object;

    .line 1354
    .line 1355
    check-cast v2, Landroid/view/ViewGroup;

    .line 1356
    .line 1357
    invoke-static {v1, v3, v2, v7}, Lfuo;->e(Lfqz;Lkbf;Landroid/view/ViewGroup;Ljava/lang/String;)Lkbi;

    .line 1358
    .line 1359
    .line 1360
    move-result-object v1

    .line 1361
    iget-object v0, v0, Lgnr;->b:Ljava/lang/Object;

    .line 1362
    .line 1363
    check-cast v0, Lwys;

    .line 1364
    .line 1365
    invoke-virtual {v0, v1}, Lwys;->h(Ljava/lang/Object;)V

    .line 1366
    .line 1367
    .line 1368
    return-void

    .line 1369
    :pswitch_13
    move/from16 v16, v8

    .line 1370
    .line 1371
    iget-object v1, v0, Lgnr;->a:Ljava/lang/Object;

    .line 1372
    .line 1373
    move-object/from16 v2, p1

    .line 1374
    .line 1375
    check-cast v2, Lwyx;

    .line 1376
    .line 1377
    move-object v5, v1

    .line 1378
    check-cast v5, Lgnv;

    .line 1379
    .line 1380
    iget v1, v5, Lgnv;->l:I

    .line 1381
    .line 1382
    add-int/lit8 v1, v1, 0x1

    .line 1383
    .line 1384
    iput v1, v5, Lgnv;->l:I

    .line 1385
    .line 1386
    sget-object v1, Lxqj;->a:Lxqj;

    .line 1387
    .line 1388
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 1389
    .line 1390
    .line 1391
    move-result-object v1

    .line 1392
    invoke-virtual {v2}, Lwyx;->size()I

    .line 1393
    .line 1394
    .line 1395
    move-result v3

    .line 1396
    int-to-long v6, v3

    .line 1397
    invoke-virtual {v1}, Laawz;->O()V

    .line 1398
    .line 1399
    .line 1400
    iget-object v3, v1, Laawz;->b:Laaxe;

    .line 1401
    .line 1402
    check-cast v3, Lxqj;

    .line 1403
    .line 1404
    iget v8, v3, Lxqj;->b:I

    .line 1405
    .line 1406
    or-int/lit8 v8, v8, 0x1

    .line 1407
    .line 1408
    iput v8, v3, Lxqj;->b:I

    .line 1409
    .line 1410
    iput-wide v6, v3, Lxqj;->c:J

    .line 1411
    .line 1412
    iget v3, v5, Lgnv;->l:I

    .line 1413
    .line 1414
    int-to-long v6, v3

    .line 1415
    invoke-virtual {v1}, Laawz;->O()V

    .line 1416
    .line 1417
    .line 1418
    iget-object v3, v1, Laawz;->b:Laaxe;

    .line 1419
    .line 1420
    check-cast v3, Lxqj;

    .line 1421
    .line 1422
    iget v8, v3, Lxqj;->b:I

    .line 1423
    .line 1424
    or-int/lit8 v8, v8, 0x10

    .line 1425
    .line 1426
    iput v8, v3, Lxqj;->b:I

    .line 1427
    .line 1428
    iput-wide v6, v3, Lxqj;->g:J

    .line 1429
    .line 1430
    invoke-virtual {v2}, Lwyx;->isEmpty()Z

    .line 1431
    .line 1432
    .line 1433
    move-result v3

    .line 1434
    if-nez v3, :cond_21

    .line 1435
    .line 1436
    const/4 v3, 0x0

    .line 1437
    invoke-virtual {v2, v3}, Lwyx;->get(I)Ljava/lang/Object;

    .line 1438
    .line 1439
    .line 1440
    move-result-object v6

    .line 1441
    check-cast v6, Lgnj;

    .line 1442
    .line 1443
    iget-object v3, v6, Lgnj;->e:Ljava/lang/String;

    .line 1444
    .line 1445
    invoke-virtual {v1}, Laawz;->O()V

    .line 1446
    .line 1447
    .line 1448
    iget-object v6, v1, Laawz;->b:Laaxe;

    .line 1449
    .line 1450
    check-cast v6, Lxqj;

    .line 1451
    .line 1452
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1453
    .line 1454
    .line 1455
    iget v7, v6, Lxqj;->b:I

    .line 1456
    .line 1457
    or-int/lit16 v7, v7, 0x80

    .line 1458
    .line 1459
    iput v7, v6, Lxqj;->b:I

    .line 1460
    .line 1461
    iput-object v3, v6, Lxqj;->j:Ljava/lang/String;

    .line 1462
    .line 1463
    const/4 v3, 0x0

    .line 1464
    invoke-virtual {v2, v3}, Lwyx;->get(I)Ljava/lang/Object;

    .line 1465
    .line 1466
    .line 1467
    move-result-object v6

    .line 1468
    check-cast v6, Lgnj;

    .line 1469
    .line 1470
    iget v3, v6, Lgnj;->f:I

    .line 1471
    .line 1472
    invoke-static {v3}, La;->au(I)I

    .line 1473
    .line 1474
    .line 1475
    move-result v3

    .line 1476
    if-nez v3, :cond_20

    .line 1477
    .line 1478
    move/from16 v3, v16

    .line 1479
    .line 1480
    :cond_20
    invoke-static {v3}, Lgqi;->h(I)I

    .line 1481
    .line 1482
    .line 1483
    move-result v3

    .line 1484
    invoke-virtual {v1}, Laawz;->O()V

    .line 1485
    .line 1486
    .line 1487
    iget-object v6, v1, Laawz;->b:Laaxe;

    .line 1488
    .line 1489
    check-cast v6, Lxqj;

    .line 1490
    .line 1491
    add-int/2addr v3, v4

    .line 1492
    iput v3, v6, Lxqj;->l:I

    .line 1493
    .line 1494
    iget v3, v6, Lxqj;->b:I

    .line 1495
    .line 1496
    or-int/lit16 v3, v3, 0x200

    .line 1497
    .line 1498
    iput v3, v6, Lxqj;->b:I

    .line 1499
    .line 1500
    :cond_21
    iget-object v3, v5, Lgnv;->b:Lqhw;

    .line 1501
    .line 1502
    sget-object v4, Lgyk;->c:Lgyk;

    .line 1503
    .line 1504
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 1505
    .line 1506
    .line 1507
    move-result-object v1

    .line 1508
    move/from16 v6, v16

    .line 1509
    .line 1510
    new-array v7, v6, [Ljava/lang/Object;

    .line 1511
    .line 1512
    const/4 v6, 0x0

    .line 1513
    aput-object v1, v7, v6

    .line 1514
    .line 1515
    invoke-interface {v3, v4, v7}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 1516
    .line 1517
    .line 1518
    iput-object v2, v5, Lgnv;->j:Lwyx;

    .line 1519
    .line 1520
    iget-object v1, v5, Lgnv;->j:Lwyx;

    .line 1521
    .line 1522
    invoke-virtual {v1}, Lwyx;->isEmpty()Z

    .line 1523
    .line 1524
    .line 1525
    move-result v1

    .line 1526
    if-eqz v1, :cond_22

    .line 1527
    .line 1528
    iput v6, v5, Lgnv;->k:I

    .line 1529
    .line 1530
    iput v6, v5, Lgnv;->l:I

    .line 1531
    .line 1532
    sget-boolean v0, Lmqs;->a:Z

    .line 1533
    .line 1534
    if-nez v0, :cond_25

    .line 1535
    .line 1536
    invoke-virtual {v5}, Lgnv;->b()Lmrd;

    .line 1537
    .line 1538
    .line 1539
    move-result-object v0

    .line 1540
    const v1, 0x7f140328

    .line 1541
    .line 1542
    .line 1543
    new-array v2, v6, [Ljava/lang/Object;

    .line 1544
    .line 1545
    invoke-interface {v0, v1, v2}, Lmrd;->e(I[Ljava/lang/Object;)V

    .line 1546
    .line 1547
    .line 1548
    return-void

    .line 1549
    :cond_22
    invoke-virtual {v2}, Lwyx;->size()I

    .line 1550
    .line 1551
    .line 1552
    move-result v1

    .line 1553
    const/16 v16, 0x1

    .line 1554
    .line 1555
    add-int/lit8 v1, v1, 0x1

    .line 1556
    .line 1557
    iput v1, v5, Lgnv;->k:I

    .line 1558
    .line 1559
    iget v1, v5, Lgnv;->h:I

    .line 1560
    .line 1561
    iget-object v2, v5, Lgnv;->j:Lwyx;

    .line 1562
    .line 1563
    invoke-virtual {v2}, Lwyx;->size()I

    .line 1564
    .line 1565
    .line 1566
    move-result v2

    .line 1567
    if-lt v1, v2, :cond_23

    .line 1568
    .line 1569
    sget-object v0, Lgnv;->a:Lxhg;

    .line 1570
    .line 1571
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 1572
    .line 1573
    .line 1574
    move-result-object v0

    .line 1575
    check-cast v0, Lxhd;

    .line 1576
    .line 1577
    const-string v1, "com/google/android/apps/inputmethod/libs/expression/emojify/impl/EmojifyExtensionImpl"

    .line 1578
    .line 1579
    const-string v2, "emojifyInputText"

    .line 1580
    .line 1581
    const/16 v3, 0x2df

    .line 1582
    .line 1583
    const-string v4, "EmojifyExtensionImpl.java"

    .line 1584
    .line 1585
    invoke-interface {v0, v1, v2, v3, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1586
    .line 1587
    .line 1588
    move-result-object v0

    .line 1589
    check-cast v0, Lxhd;

    .line 1590
    .line 1591
    iget v1, v5, Lgnv;->h:I

    .line 1592
    .line 1593
    const-string v2, "Wrong nextEmojifiedIndex: %d"

    .line 1594
    .line 1595
    invoke-interface {v0, v2, v1}, Lxhd;->u(Ljava/lang/String;I)V

    .line 1596
    .line 1597
    .line 1598
    const/4 v9, 0x1

    .line 1599
    const/4 v10, 0x0

    .line 1600
    const/4 v6, 0x1

    .line 1601
    const/4 v7, 0x0

    .line 1602
    const/4 v8, 0x1

    .line 1603
    invoke-virtual/range {v5 .. v10}, Lgnv;->v(ZZZZLxqi;)V

    .line 1604
    .line 1605
    .line 1606
    goto :goto_e

    .line 1607
    :cond_23
    iget-object v1, v0, Lgnr;->c:Ljava/lang/Object;

    .line 1608
    .line 1609
    iget-object v0, v0, Lgnr;->b:Ljava/lang/Object;

    .line 1610
    .line 1611
    check-cast v0, Ljava/lang/String;

    .line 1612
    .line 1613
    iput-object v0, v5, Lgnv;->f:Ljava/lang/String;

    .line 1614
    .line 1615
    iget-object v0, v5, Lgnv;->j:Lwyx;

    .line 1616
    .line 1617
    check-cast v1, Lgoa;

    .line 1618
    .line 1619
    invoke-virtual {v5, v0, v1}, Lgnv;->w(Ljava/util/List;Lgoa;)V

    .line 1620
    .line 1621
    .line 1622
    goto :goto_e

    .line 1623
    :goto_d
    :try_start_4
    move-object v5, v4

    .line 1624
    check-cast v5, Ltla;

    .line 1625
    .line 1626
    iget-object v5, v5, Ltla;->d:Lswj;

    .line 1627
    .line 1628
    if-eq v5, v3, :cond_24

    .line 1629
    .line 1630
    sget-object v2, Ltla;->a:Lxhg;

    .line 1631
    .line 1632
    invoke-virtual {v2}, Lxgw;->b()Lxhu;

    .line 1633
    .line 1634
    .line 1635
    move-result-object v2

    .line 1636
    check-cast v2, Lxhd;

    .line 1637
    .line 1638
    const-string v3, "com/google/android/libraries/inputmethod/voice/utils/AudioFocusHandler"

    .line 1639
    .line 1640
    const-string v5, "setDeviceWithTimeout"

    .line 1641
    .line 1642
    const/16 v6, 0x8a

    .line 1643
    .line 1644
    invoke-interface {v2, v3, v5, v6, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1645
    .line 1646
    .line 1647
    move-result-object v0

    .line 1648
    check-cast v0, Lxhd;

    .line 1649
    .line 1650
    const-string v2, "Dropping a stale focus callback: %s"

    .line 1651
    .line 1652
    invoke-interface {v0, v2, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 1653
    .line 1654
    .line 1655
    monitor-exit v4

    .line 1656
    goto :goto_e

    .line 1657
    :cond_24
    move-object v0, v4

    .line 1658
    check-cast v0, Ltla;

    .line 1659
    .line 1660
    iput-object v7, v0, Ltla;->d:Lswj;

    .line 1661
    .line 1662
    move-object v0, v4

    .line 1663
    check-cast v0, Ltla;

    .line 1664
    .line 1665
    invoke-virtual {v0}, Ltla;->b()V

    .line 1666
    .line 1667
    .line 1668
    move-object v0, v4

    .line 1669
    check-cast v0, Ltla;

    .line 1670
    .line 1671
    iget-object v0, v0, Ltla;->c:Lqhw;

    .line 1672
    .line 1673
    sget-object v3, Lsmt;->l:Lsmt;

    .line 1674
    .line 1675
    iget v1, v1, Ltlz;->e:I

    .line 1676
    .line 1677
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 1678
    .line 1679
    .line 1680
    move-result-object v1

    .line 1681
    const/4 v6, 0x1

    .line 1682
    new-array v5, v6, [Ljava/lang/Object;

    .line 1683
    .line 1684
    const/16 v20, 0x0

    .line 1685
    .line 1686
    aput-object v1, v5, v20

    .line 1687
    .line 1688
    invoke-interface {v0, v3, v5}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 1689
    .line 1690
    .line 1691
    invoke-interface {v2}, Ljava/lang/Runnable;->run()V

    .line 1692
    .line 1693
    .line 1694
    monitor-exit v4

    .line 1695
    :cond_25
    :goto_e
    return-void

    .line 1696
    :goto_f
    monitor-exit v4
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 1697
    throw v0

    .line 1698
    :catchall_1
    move-exception v0

    .line 1699
    goto :goto_f

    .line 1700
    nop

    .line 1701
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

.method public final synthetic andThen(Ljava/util/function/Consumer;)Ljava/util/function/Consumer;
    .locals 1

    .line 1
    iget v0, p0, Lgnr;->$cid:I

    .line 2
    .line 3
    packed-switch v0, :pswitch_data_0

    .line 4
    .line 5
    .line 6
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    goto :goto_0

    .line 11
    :pswitch_0
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    goto :goto_0

    .line 16
    :pswitch_1
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    goto :goto_0

    .line 21
    :pswitch_2
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    goto :goto_0

    .line 26
    :pswitch_3
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    goto :goto_0

    .line 31
    :pswitch_4
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    goto :goto_0

    .line 36
    :pswitch_5
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    goto :goto_0

    .line 41
    :pswitch_6
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 42
    .line 43
    .line 44
    move-result-object p0

    .line 45
    goto :goto_0

    .line 46
    :pswitch_7
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 47
    .line 48
    .line 49
    move-result-object p0

    .line 50
    goto :goto_0

    .line 51
    :pswitch_8
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 52
    .line 53
    .line 54
    move-result-object p0

    .line 55
    goto :goto_0

    .line 56
    :pswitch_9
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 57
    .line 58
    .line 59
    move-result-object p0

    .line 60
    goto :goto_0

    .line 61
    :pswitch_a
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 62
    .line 63
    .line 64
    move-result-object p0

    .line 65
    goto :goto_0

    .line 66
    :pswitch_b
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 67
    .line 68
    .line 69
    move-result-object p0

    .line 70
    goto :goto_0

    .line 71
    :pswitch_c
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 72
    .line 73
    .line 74
    move-result-object p0

    .line 75
    goto :goto_0

    .line 76
    :pswitch_d
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 77
    .line 78
    .line 79
    move-result-object p0

    .line 80
    goto :goto_0

    .line 81
    :pswitch_e
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 82
    .line 83
    .line 84
    move-result-object p0

    .line 85
    goto :goto_0

    .line 86
    :pswitch_f
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 87
    .line 88
    .line 89
    move-result-object p0

    .line 90
    goto :goto_0

    .line 91
    :pswitch_10
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 92
    .line 93
    .line 94
    move-result-object p0

    .line 95
    goto :goto_0

    .line 96
    :pswitch_11
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 97
    .line 98
    .line 99
    move-result-object p0

    .line 100
    goto :goto_0

    .line 101
    :pswitch_12
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 102
    .line 103
    .line 104
    move-result-object p0

    .line 105
    goto :goto_0

    .line 106
    :pswitch_13
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 107
    .line 108
    .line 109
    move-result-object p0

    .line 110
    :goto_0
    return-object p0

    .line 111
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
