.class public final Lfub;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lfte;
.implements Lqkk;


# static fields
.field public static final a:Lomh;

.field public static final b:Lxhg;

.field public static final c:Lomh;

.field static final d:Lomh;

.field static final e:Lomh;


# instance fields
.field public f:Landroid/view/inputmethod/EditorInfo;

.field public final g:Lpgl;

.field public h:Lvlw;

.field private final i:Lqhw;

.field private j:Lycb;

.field private k:Landroid/content/Context;

.field private l:Lfuf;

.field private final m:Lpmi;

.field private n:Lmfl;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    const-string v0, "enable_call_to_perform_pix_operation"

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    sput-object v0, Lfub;->a:Lomh;

    .line 9
    .line 10
    const-string v0, "com/google/android/apps/inputmethod/libs/clipboard/pix/PixClipItemConsumer"

    .line 11
    .line 12
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    sput-object v0, Lfub;->b:Lxhg;

    .line 17
    .line 18
    const-string v0, "enable_pix_clip_item_consumer"

    .line 19
    .line 20
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    sput-object v0, Lfub;->c:Lomh;

    .line 25
    .line 26
    const-string v0, "support_static_pix_codes"

    .line 27
    .line 28
    const/4 v1, 0x1

    .line 29
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 30
    .line 31
    .line 32
    move-result-object v0

    .line 33
    sput-object v0, Lfub;->d:Lomh;

    .line 34
    .line 35
    const-string v0, "pix_paste_listener_expiration_s"

    .line 36
    .line 37
    const-wide/16 v1, 0x3c

    .line 38
    .line 39
    invoke-static {v0, v1, v2}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 40
    .line 41
    .line 42
    move-result-object v0

    .line 43
    sput-object v0, Lfub;->e:Lomh;

    .line 44
    .line 45
    return-void
.end method

.method public constructor <init>(Lqhw;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lftz;

    .line 5
    .line 6
    invoke-direct {v0, p0}, Lftz;-><init>(Lfub;)V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lfub;->m:Lpmi;

    .line 10
    .line 11
    new-instance v0, Lfua;

    .line 12
    .line 13
    invoke-direct {v0, p0}, Lfua;-><init>(Lfub;)V

    .line 14
    .line 15
    .line 16
    iput-object v0, p0, Lfub;->g:Lpgl;

    .line 17
    .line 18
    iput-object p1, p0, Lfub;->i:Lqhw;

    .line 19
    .line 20
    return-void
.end method


# virtual methods
.method public final synthetic a(Ljava/lang/String;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic b()V
    .locals 0

    .line 1
    return-void
.end method

.method public final c(Lfqz;)V
    .locals 13

    .line 1
    const-string v0, "PixClipItemConsumer.java"

    .line 2
    .line 3
    const-string v1, "com/google/android/apps/inputmethod/libs/clipboard/pix/PixClipItemConsumer"

    .line 4
    .line 5
    invoke-virtual {p1}, Lfqz;->i()Ljava/lang/String;

    .line 6
    .line 7
    .line 8
    move-result-object p1

    .line 9
    invoke-static {p1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 10
    .line 11
    .line 12
    move-result v2

    .line 13
    if-nez v2, :cond_d

    .line 14
    .line 15
    sget v2, Lfud;->a:I

    .line 16
    .line 17
    sget-object v2, Ljava/util/Locale;->ROOT:Ljava/util/Locale;

    .line 18
    .line 19
    invoke-virtual {p1, v2}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 20
    .line 21
    .line 22
    move-result-object v2

    .line 23
    const-string v3, "0014br.gov.bcb.pix"

    .line 24
    .line 25
    invoke-virtual {v2, v3}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    .line 26
    .line 27
    .line 28
    move-result v2

    .line 29
    if-eqz v2, :cond_d

    .line 30
    .line 31
    invoke-virtual {p0}, Lfub;->d()Ljava/lang/String;

    .line 32
    .line 33
    .line 34
    move-result-object v2

    .line 35
    invoke-virtual {p1}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 36
    .line 37
    .line 38
    move-result-object p1

    .line 39
    invoke-static {v2}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 40
    .line 41
    .line 42
    move-result v4

    .line 43
    const-string v5, ""

    .line 44
    .line 45
    const/4 v6, 0x0

    .line 46
    if-eqz v4, :cond_0

    .line 47
    .line 48
    sget-object p1, Lfuh;->c:Lfuh;

    .line 49
    .line 50
    invoke-virtual {p0, v6, v5, v5, p1}, Lfub;->e(ZLjava/lang/String;Ljava/lang/String;Lfuh;)V

    .line 51
    .line 52
    .line 53
    return-void

    .line 54
    :cond_0
    iget-object v4, p0, Lfub;->l:Lfuf;

    .line 55
    .line 56
    if-eqz v4, :cond_2

    .line 57
    .line 58
    iget-object v7, v4, Lfuf;->b:Lwsj;

    .line 59
    .line 60
    invoke-interface {v7}, Lwsj;->get()Ljava/lang/Object;

    .line 61
    .line 62
    .line 63
    move-result-object v7

    .line 64
    check-cast v7, Lxaf;

    .line 65
    .line 66
    invoke-virtual {v7, v2}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 67
    .line 68
    .line 69
    move-result v7

    .line 70
    if-nez v7, :cond_1

    .line 71
    .line 72
    iget-object v4, v4, Lfuf;->c:Lrfe;

    .line 73
    .line 74
    invoke-virtual {v4, v2}, Lrfh;->k(Ljava/lang/Object;)Z

    .line 75
    .line 76
    .line 77
    move-result v4

    .line 78
    if-nez v4, :cond_2

    .line 79
    .line 80
    :cond_1
    sget-object p1, Lfuh;->e:Lfuh;

    .line 81
    .line 82
    invoke-virtual {p0, v6, v2, v5, p1}, Lfub;->e(ZLjava/lang/String;Ljava/lang/String;Lfuh;)V

    .line 83
    .line 84
    .line 85
    return-void

    .line 86
    :cond_2
    iget-object v4, p0, Lfub;->k:Landroid/content/Context;

    .line 87
    .line 88
    if-eqz v4, :cond_c

    .line 89
    .line 90
    :try_start_0
    invoke-virtual {v4}, Landroid/content/Context;->getPackageManager()Landroid/content/pm/PackageManager;

    .line 91
    .line 92
    .line 93
    move-result-object v4

    .line 94
    invoke-static {v4, v2}, La$$ExternalSyntheticApiModelOutline0;->m(Landroid/content/pm/PackageManager;Ljava/lang/String;)Landroid/content/pm/InstallSourceInfo;

    .line 95
    .line 96
    .line 97
    move-result-object v4

    .line 98
    invoke-static {v4}, La$$ExternalSyntheticApiModelOutline0;->m(Landroid/content/pm/InstallSourceInfo;)Ljava/lang/String;

    .line 99
    .line 100
    .line 101
    move-result-object v4

    .line 102
    if-eqz v4, :cond_c

    .line 103
    .line 104
    const-string v7, "com.android.vending"

    .line 105
    .line 106
    invoke-virtual {v4, v7}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 107
    .line 108
    .line 109
    move-result v4
    :try_end_0
    .catch Landroid/content/pm/PackageManager$NameNotFoundException; {:try_start_0 .. :try_end_0} :catch_0

    .line 110
    if-eqz v4, :cond_c

    .line 111
    .line 112
    sget-object v4, Lfub;->d:Lomh;

    .line 113
    .line 114
    invoke-interface {v4}, Lomh;->g()Ljava/lang/Object;

    .line 115
    .line 116
    .line 117
    move-result-object v4

    .line 118
    check-cast v4, Ljava/lang/Boolean;

    .line 119
    .line 120
    invoke-virtual {v4}, Ljava/lang/Boolean;->booleanValue()Z

    .line 121
    .line 122
    .line 123
    move-result v4

    .line 124
    invoke-static {p1}, Lwcs;->bG(Ljava/lang/String;)Z

    .line 125
    .line 126
    .line 127
    move-result v7

    .line 128
    if-nez v7, :cond_b

    .line 129
    .line 130
    new-instance v7, Ljava/lang/StringBuilder;

    .line 131
    .line 132
    invoke-direct {v7, p1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 133
    .line 134
    .line 135
    invoke-static {v7}, Lfud;->a(Ljava/lang/StringBuilder;)Lfuc;

    .line 136
    .line 137
    .line 138
    move-result-object v8

    .line 139
    if-eqz v8, :cond_b

    .line 140
    .line 141
    iget-object v8, v8, Lfuc;->a:Ljava/lang/Object;

    .line 142
    .line 143
    check-cast v8, Ljava/lang/String;

    .line 144
    .line 145
    const-string v9, "00"

    .line 146
    .line 147
    invoke-virtual {v8, v9}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 148
    .line 149
    .line 150
    move-result v8

    .line 151
    if-eqz v8, :cond_b

    .line 152
    .line 153
    move v8, v6

    .line 154
    :goto_0
    invoke-virtual {v7}, Ljava/lang/StringBuilder;->length()I

    .line 155
    .line 156
    .line 157
    move-result v9

    .line 158
    const/4 v10, 0x1

    .line 159
    if-lez v9, :cond_7

    .line 160
    .line 161
    invoke-static {v7}, Lfud;->a(Ljava/lang/StringBuilder;)Lfuc;

    .line 162
    .line 163
    .line 164
    move-result-object v9

    .line 165
    if-eqz v9, :cond_b

    .line 166
    .line 167
    iget-object v11, v9, Lfuc;->a:Ljava/lang/Object;

    .line 168
    .line 169
    check-cast v11, Ljava/lang/String;

    .line 170
    .line 171
    const-string v12, "26"

    .line 172
    .line 173
    invoke-virtual {v11, v12}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 174
    .line 175
    .line 176
    move-result v11

    .line 177
    if-eqz v11, :cond_4

    .line 178
    .line 179
    iget-object v8, v9, Lfuc;->b:Ljava/lang/Object;

    .line 180
    .line 181
    check-cast v8, Ljava/lang/String;

    .line 182
    .line 183
    sget-object v11, Ljava/util/Locale;->ROOT:Ljava/util/Locale;

    .line 184
    .line 185
    invoke-virtual {v8, v11}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 186
    .line 187
    .line 188
    move-result-object v8

    .line 189
    invoke-virtual {v8, v3}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 190
    .line 191
    .line 192
    move-result v8

    .line 193
    if-eqz v8, :cond_b

    .line 194
    .line 195
    iget-object v8, v9, Lfuc;->b:Ljava/lang/Object;

    .line 196
    .line 197
    check-cast v8, Ljava/lang/String;

    .line 198
    .line 199
    invoke-static {v8}, Lfud;->b(Ljava/lang/String;)Z

    .line 200
    .line 201
    .line 202
    move-result v8

    .line 203
    if-eqz v8, :cond_b

    .line 204
    .line 205
    if-nez v4, :cond_3

    .line 206
    .line 207
    new-instance v8, Ljava/lang/StringBuilder;

    .line 208
    .line 209
    iget-object v11, v9, Lfuc;->b:Ljava/lang/Object;

    .line 210
    .line 211
    check-cast v11, Ljava/lang/String;

    .line 212
    .line 213
    const/16 v12, 0x12

    .line 214
    .line 215
    invoke-virtual {v11, v12}, Ljava/lang/String;->substring(I)Ljava/lang/String;

    .line 216
    .line 217
    .line 218
    move-result-object v11

    .line 219
    invoke-direct {v8, v11}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 220
    .line 221
    .line 222
    invoke-static {v8}, Lfud;->a(Ljava/lang/StringBuilder;)Lfuc;

    .line 223
    .line 224
    .line 225
    move-result-object v8

    .line 226
    if-eqz v8, :cond_b

    .line 227
    .line 228
    iget-object v8, v8, Lfuc;->a:Ljava/lang/Object;

    .line 229
    .line 230
    check-cast v8, Ljava/lang/String;

    .line 231
    .line 232
    const-string v11, "25"

    .line 233
    .line 234
    invoke-virtual {v8, v11}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 235
    .line 236
    .line 237
    move-result v8

    .line 238
    if-eqz v8, :cond_b

    .line 239
    .line 240
    :cond_3
    move v8, v10

    .line 241
    :cond_4
    iget-object v10, v9, Lfuc;->a:Ljava/lang/Object;

    .line 242
    .line 243
    check-cast v10, Ljava/lang/String;

    .line 244
    .line 245
    const-string v11, "62"

    .line 246
    .line 247
    invoke-virtual {v10, v11}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 248
    .line 249
    .line 250
    move-result v10

    .line 251
    if-eqz v10, :cond_5

    .line 252
    .line 253
    iget-object v10, v9, Lfuc;->b:Ljava/lang/Object;

    .line 254
    .line 255
    check-cast v10, Ljava/lang/String;

    .line 256
    .line 257
    invoke-static {v10}, Lfud;->b(Ljava/lang/String;)Z

    .line 258
    .line 259
    .line 260
    move-result v10

    .line 261
    if-eqz v10, :cond_b

    .line 262
    .line 263
    :cond_5
    invoke-virtual {v7}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 264
    .line 265
    .line 266
    move-result-object v10

    .line 267
    invoke-virtual {v10}, Ljava/lang/String;->isEmpty()Z

    .line 268
    .line 269
    .line 270
    move-result v10

    .line 271
    if-eqz v10, :cond_6

    .line 272
    .line 273
    iget-object v9, v9, Lfuc;->a:Ljava/lang/Object;

    .line 274
    .line 275
    check-cast v9, Ljava/lang/String;

    .line 276
    .line 277
    const-string v10, "63"

    .line 278
    .line 279
    invoke-virtual {v9, v10}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 280
    .line 281
    .line 282
    move-result v9

    .line 283
    if-eqz v9, :cond_b

    .line 284
    .line 285
    :cond_6
    goto/16 :goto_0

    .line 286
    .line 287
    :cond_7
    if-eqz v8, :cond_b

    .line 288
    .line 289
    iget-object v3, p0, Lfub;->h:Lvlw;

    .line 290
    .line 291
    new-instance v4, Lvlw;

    .line 292
    .line 293
    invoke-direct {v4, p1, v2}, Lvlw;-><init>(Ljava/lang/String;Ljava/lang/String;)V

    .line 294
    .line 295
    .line 296
    iput-object v4, p0, Lfub;->h:Lvlw;

    .line 297
    .line 298
    iget-object v2, p0, Lfub;->j:Lycb;

    .line 299
    .line 300
    if-eqz v2, :cond_9

    .line 301
    .line 302
    invoke-interface {v2}, Lycb;->isDone()Z

    .line 303
    .line 304
    .line 305
    move-result v2

    .line 306
    if-nez v2, :cond_9

    .line 307
    .line 308
    iget-object v2, p0, Lfub;->j:Lycb;

    .line 309
    .line 310
    invoke-interface {v2, v6}, Lycb;->cancel(Z)Z

    .line 311
    .line 312
    .line 313
    if-eqz v3, :cond_8

    .line 314
    .line 315
    iget-object v2, v3, Lvlw;->a:Ljava/lang/Object;

    .line 316
    .line 317
    iget-object v3, v3, Lvlw;->c:Ljava/lang/Object;

    .line 318
    .line 319
    goto :goto_1

    .line 320
    :cond_8
    sget-object v3, Lfuh;->a:Lfuh;

    .line 321
    .line 322
    move-object v2, v5

    .line 323
    :goto_1
    check-cast v3, Lfuh;

    .line 324
    .line 325
    check-cast v2, Ljava/lang/String;

    .line 326
    .line 327
    invoke-virtual {p0, v6, v2, v5, v3}, Lfub;->e(ZLjava/lang/String;Ljava/lang/String;Lfuh;)V

    .line 328
    .line 329
    .line 330
    sget-object v2, Lfub;->b:Lxhg;

    .line 331
    .line 332
    invoke-virtual {v2}, Lxgw;->b()Lxhu;

    .line 333
    .line 334
    .line 335
    move-result-object v2

    .line 336
    check-cast v2, Lxhd;

    .line 337
    .line 338
    const-string v3, "registerTimedListenerForPixPaste"

    .line 339
    .line 340
    const/16 v4, 0x163

    .line 341
    .line 342
    invoke-interface {v2, v1, v3, v4, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 343
    .line 344
    .line 345
    move-result-object v0

    .line 346
    check-cast v0, Lxhd;

    .line 347
    .line 348
    const-string v1, "Pix code not pasted because new code copied."

    .line 349
    .line 350
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 351
    .line 352
    .line 353
    goto :goto_2

    .line 354
    :cond_9
    iget-object v0, p0, Lfub;->g:Lpgl;

    .line 355
    .line 356
    sget-object v1, Lnqi;->b:Lnqi;

    .line 357
    .line 358
    invoke-virtual {v0, v1}, Lpgl;->i(Ljava/util/concurrent/Executor;)V

    .line 359
    .line 360
    .line 361
    :goto_2
    sget-object v0, Lnqi;->b:Lnqi;

    .line 362
    .line 363
    new-instance v1, Lfss;

    .line 364
    .line 365
    const/4 v2, 0x6

    .line 366
    invoke-direct {v1, p0, v2}, Lfss;-><init>(Ljava/lang/Object;I)V

    .line 367
    .line 368
    .line 369
    sget-object v2, Lfub;->e:Lomh;

    .line 370
    .line 371
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    .line 372
    .line 373
    .line 374
    move-result-object v2

    .line 375
    check-cast v2, Ljava/lang/Long;

    .line 376
    .line 377
    invoke-virtual {v2}, Ljava/lang/Long;->longValue()J

    .line 378
    .line 379
    .line 380
    move-result-wide v2

    .line 381
    sget-object v4, Ljava/util/concurrent/TimeUnit;->SECONDS:Ljava/util/concurrent/TimeUnit;

    .line 382
    .line 383
    invoke-interface {v0, v1, v2, v3, v4}, Lycf;->a(Ljava/lang/Runnable;JLjava/util/concurrent/TimeUnit;)Lycd;

    .line 384
    .line 385
    .line 386
    move-result-object v0

    .line 387
    iput-object v0, p0, Lfub;->j:Lycb;

    .line 388
    .line 389
    sget-object v0, Lfub;->a:Lomh;

    .line 390
    .line 391
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 392
    .line 393
    .line 394
    move-result-object v0

    .line 395
    check-cast v0, Ljava/lang/Boolean;

    .line 396
    .line 397
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 398
    .line 399
    .line 400
    move-result v0

    .line 401
    if-eqz v0, :cond_d

    .line 402
    .line 403
    iget-object v0, p0, Lfub;->k:Landroid/content/Context;

    .line 404
    .line 405
    if-eqz v0, :cond_d

    .line 406
    .line 407
    iget-object v1, p0, Lfub;->n:Lmfl;

    .line 408
    .line 409
    if-nez v1, :cond_a

    .line 410
    .line 411
    sget-object v1, Lmdg;->e:Lrig;

    .line 412
    .line 413
    new-instance v1, Lmfl;

    .line 414
    .line 415
    const/4 v2, 0x0

    .line 416
    invoke-direct {v1, v0, v2}, Lmfl;-><init>(Landroid/content/Context;[B)V

    .line 417
    .line 418
    .line 419
    iput-object v1, p0, Lfub;->n:Lmfl;

    .line 420
    .line 421
    :cond_a
    iget-object v0, p0, Lfub;->h:Lvlw;

    .line 422
    .line 423
    sget-object v2, Lvtx;->a:Lvtx;

    .line 424
    .line 425
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 426
    .line 427
    .line 428
    move-result-object v2

    .line 429
    sget-object v3, Lvtv;->a:Lvtv;

    .line 430
    .line 431
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    .line 432
    .line 433
    .line 434
    move-result-object v3

    .line 435
    sget-object v4, Lvty;->a:Lvty;

    .line 436
    .line 437
    invoke-virtual {v4}, Laaxe;->n()Laawz;

    .line 438
    .line 439
    .line 440
    move-result-object v4

    .line 441
    invoke-virtual {v4}, Laawz;->O()V

    .line 442
    .line 443
    .line 444
    iget-object v5, v4, Laawz;->b:Laaxe;

    .line 445
    .line 446
    check-cast v5, Lvty;

    .line 447
    .line 448
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 449
    .line 450
    .line 451
    const/4 v6, 0x2

    .line 452
    iput v6, v5, Lvty;->b:I

    .line 453
    .line 454
    iput-object p1, v5, Lvty;->c:Ljava/lang/Object;

    .line 455
    .line 456
    invoke-virtual {v4}, Laawz;->O()V

    .line 457
    .line 458
    .line 459
    iget-object p1, v4, Laawz;->b:Laaxe;

    .line 460
    .line 461
    check-cast p1, Lvty;

    .line 462
    .line 463
    const/4 v5, 0x7

    .line 464
    iput v5, p1, Lvty;->d:I

    .line 465
    .line 466
    invoke-virtual {v4}, Laawz;->O()V

    .line 467
    .line 468
    .line 469
    iget-object p1, v4, Laawz;->b:Laaxe;

    .line 470
    .line 471
    check-cast p1, Lvty;

    .line 472
    .line 473
    const/4 v5, 0x4

    .line 474
    invoke-static {v5}, La;->aq(I)I

    .line 475
    .line 476
    .line 477
    move-result v6

    .line 478
    iput v6, p1, Lvty;->f:I

    .line 479
    .line 480
    invoke-virtual {p0}, Lfub;->d()Ljava/lang/String;

    .line 481
    .line 482
    .line 483
    move-result-object p1

    .line 484
    invoke-virtual {v4}, Laawz;->O()V

    .line 485
    .line 486
    .line 487
    iget-object v6, v4, Laawz;->b:Laaxe;

    .line 488
    .line 489
    check-cast v6, Lvty;

    .line 490
    .line 491
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 492
    .line 493
    .line 494
    iput-object p1, v6, Lvty;->e:Ljava/lang/String;

    .line 495
    .line 496
    invoke-virtual {v4}, Laawz;->J()Laaxe;

    .line 497
    .line 498
    .line 499
    move-result-object p1

    .line 500
    check-cast p1, Lvty;

    .line 501
    .line 502
    invoke-virtual {v3}, Laawz;->O()V

    .line 503
    .line 504
    .line 505
    iget-object v4, v3, Laawz;->b:Laaxe;

    .line 506
    .line 507
    check-cast v4, Lvtv;

    .line 508
    .line 509
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 510
    .line 511
    .line 512
    iput-object p1, v4, Lvtv;->c:Lvty;

    .line 513
    .line 514
    iget p1, v4, Lvtv;->b:I

    .line 515
    .line 516
    or-int/2addr p1, v10

    .line 517
    iput p1, v4, Lvtv;->b:I

    .line 518
    .line 519
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 520
    .line 521
    .line 522
    move-result-object p1

    .line 523
    check-cast p1, Lvtv;

    .line 524
    .line 525
    invoke-virtual {v2}, Laawz;->O()V

    .line 526
    .line 527
    .line 528
    iget-object v3, v2, Laawz;->b:Laaxe;

    .line 529
    .line 530
    check-cast v3, Lvtx;

    .line 531
    .line 532
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 533
    .line 534
    .line 535
    iput-object p1, v3, Lvtx;->c:Ljava/lang/Object;

    .line 536
    .line 537
    iput v5, v3, Lvtx;->b:I

    .line 538
    .line 539
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 540
    .line 541
    .line 542
    move-result-object p1

    .line 543
    check-cast p1, Lvtx;

    .line 544
    .line 545
    invoke-virtual {p1}, Laavp;->j()[B

    .line 546
    .line 547
    .line 548
    move-result-object p1

    .line 549
    invoke-virtual {v1, p1}, Lmfl;->b([B)Lmgt;

    .line 550
    .line 551
    .line 552
    move-result-object p1

    .line 553
    new-instance v1, Ljnu;

    .line 554
    .line 555
    invoke-direct {v1, v0, v10}, Ljnu;-><init>(Ljava/lang/Object;I)V

    .line 556
    .line 557
    .line 558
    invoke-virtual {p1, v1}, Lmgt;->n(Lmgp;)V

    .line 559
    .line 560
    .line 561
    new-instance v1, Llre;

    .line 562
    .line 563
    invoke-direct {v1, p0, v0, v10}, Llre;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 564
    .line 565
    .line 566
    invoke-virtual {p1, v1}, Lmgt;->m(Lmgo;)V

    .line 567
    .line 568
    .line 569
    goto :goto_3

    .line 570
    :cond_b
    sget-object p1, Lfuh;->g:Lfuh;

    .line 571
    .line 572
    invoke-virtual {p0, v6, v2, v5, p1}, Lfub;->e(ZLjava/lang/String;Ljava/lang/String;Lfuh;)V

    .line 573
    .line 574
    .line 575
    goto :goto_3

    .line 576
    :catch_0
    sget-object p1, Lfub;->b:Lxhg;

    .line 577
    .line 578
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 579
    .line 580
    .line 581
    move-result-object p1

    .line 582
    check-cast p1, Lxhd;

    .line 583
    .line 584
    const-string v3, "isPackageInstalledFromPlayStore"

    .line 585
    .line 586
    const/16 v4, 0x1c5

    .line 587
    .line 588
    invoke-interface {p1, v1, v3, v4, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 589
    .line 590
    .line 591
    move-result-object p1

    .line 592
    check-cast p1, Lxhd;

    .line 593
    .line 594
    const-string v0, "Failed to query the installer source for the package name %s"

    .line 595
    .line 596
    invoke-interface {p1, v0, v2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 597
    .line 598
    .line 599
    :cond_c
    sget-object p1, Lfuh;->d:Lfuh;

    .line 600
    .line 601
    invoke-virtual {p0, v6, v2, v5, p1}, Lfub;->e(ZLjava/lang/String;Ljava/lang/String;Lfuh;)V

    .line 602
    .line 603
    .line 604
    :cond_d
    :goto_3
    return-void
.end method

.method public final d()Ljava/lang/String;
    .locals 5

    .line 1
    iget-object v0, p0, Lfub;->f:Landroid/view/inputmethod/EditorInfo;

    .line 2
    .line 3
    const-string v1, ""

    .line 4
    .line 5
    const-string v2, "getPackageName"

    .line 6
    .line 7
    const-string v3, "com/google/android/apps/inputmethod/libs/clipboard/pix/PixClipItemConsumer"

    .line 8
    .line 9
    const-string v4, "PixClipItemConsumer.java"

    .line 10
    .line 11
    if-nez v0, :cond_0

    .line 12
    .line 13
    sget-object p0, Lfub;->b:Lxhg;

    .line 14
    .line 15
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    check-cast p0, Lxhd;

    .line 20
    .line 21
    const/16 v0, 0x19e

    .line 22
    .line 23
    invoke-interface {p0, v3, v2, v0, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    check-cast p0, Lxhd;

    .line 28
    .line 29
    const-string v0, "foregroundAppEditorInfo is null"

    .line 30
    .line 31
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 32
    .line 33
    .line 34
    goto :goto_0

    .line 35
    :cond_0
    iget-object p0, p0, Lfub;->k:Landroid/content/Context;

    .line 36
    .line 37
    if-nez p0, :cond_1

    .line 38
    .line 39
    sget-object p0, Lfub;->b:Lxhg;

    .line 40
    .line 41
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 42
    .line 43
    .line 44
    move-result-object p0

    .line 45
    check-cast p0, Lxhd;

    .line 46
    .line 47
    const/16 v0, 0x1a2

    .line 48
    .line 49
    invoke-interface {p0, v3, v2, v0, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 50
    .line 51
    .line 52
    move-result-object p0

    .line 53
    check-cast p0, Lxhd;

    .line 54
    .line 55
    const-string v0, "applicationContext is null"

    .line 56
    .line 57
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 58
    .line 59
    .line 60
    goto :goto_0

    .line 61
    :cond_1
    iget-object v1, v0, Landroid/view/inputmethod/EditorInfo;->packageName:Ljava/lang/String;

    .line 62
    .line 63
    :goto_0
    return-object v1
.end method

.method public final synthetic dump(Landroid/util/Printer;Z)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic dump(Loby;Landroid/util/Printer;Z)V
    .locals 0

    .line 2
    return-void
.end method

.method public final e(ZLjava/lang/String;Ljava/lang/String;Lfuh;)V
    .locals 7

    .line 1
    iget-object v0, p0, Lfub;->k:Landroid/content/Context;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-static {v0}, Lqjq;->a(Landroid/content/Context;)Lqjq;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    invoke-virtual {v1, p2}, Lqjq;->b(Ljava/lang/String;)Ljava/lang/String;

    .line 10
    .line 11
    .line 12
    move-result-object v4

    .line 13
    invoke-static {v0}, Lqjq;->a(Landroid/content/Context;)Lqjq;

    .line 14
    .line 15
    .line 16
    move-result-object p2

    .line 17
    invoke-virtual {p2, p3}, Lqjq;->b(Ljava/lang/String;)Ljava/lang/String;

    .line 18
    .line 19
    .line 20
    move-result-object v5

    .line 21
    iget-object p0, p0, Lfub;->i:Lqhw;

    .line 22
    .line 23
    sget-object p2, Lfug;->a:Lfug;

    .line 24
    .line 25
    invoke-static {p1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 26
    .line 27
    .line 28
    move-result-object v3

    .line 29
    const/4 p1, 0x4

    .line 30
    new-array p1, p1, [Ljava/lang/Object;

    .line 31
    .line 32
    const/4 p3, 0x0

    .line 33
    aput-object v3, p1, p3

    .line 34
    .line 35
    const/4 p3, 0x1

    .line 36
    aput-object v4, p1, p3

    .line 37
    .line 38
    const/4 p3, 0x2

    .line 39
    aput-object v5, p1, p3

    .line 40
    .line 41
    const/4 p3, 0x3

    .line 42
    aput-object p4, p1, p3

    .line 43
    .line 44
    invoke-interface {p0, p2, p1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 45
    .line 46
    .line 47
    sget-object p0, Lfub;->b:Lxhg;

    .line 48
    .line 49
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 50
    .line 51
    .line 52
    move-result-object p0

    .line 53
    check-cast p0, Lxhd;

    .line 54
    .line 55
    const/16 p1, 0x18b

    .line 56
    .line 57
    const-string p2, "PixClipItemConsumer.java"

    .line 58
    .line 59
    const-string p3, "com/google/android/apps/inputmethod/libs/clipboard/pix/PixClipItemConsumer"

    .line 60
    .line 61
    const-string v0, "logCopyPixCodeEvent"

    .line 62
    .line 63
    invoke-interface {p0, p3, v0, p1, p2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 64
    .line 65
    .line 66
    move-result-object p0

    .line 67
    move-object v1, p0

    .line 68
    check-cast v1, Lxhd;

    .line 69
    .line 70
    invoke-virtual {p4}, Lfuh;->name()Ljava/lang/String;

    .line 71
    .line 72
    .line 73
    move-result-object v6

    .line 74
    const-string v2, "PixClipItemConsumer: logCopyPixCodeEvent: codePasted: %s, sourcePackage: %s, destinationPackage: %s, pixOperationStatus: %s"

    .line 75
    .line 76
    invoke-interface/range {v1 .. v6}, Lxhd;->P(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 77
    .line 78
    .line 79
    :cond_0
    return-void
.end method

.method public final g()V
    .locals 2

    .line 1
    iget-object v0, p0, Lfub;->g:Lpgl;

    .line 2
    .line 3
    invoke-virtual {v0}, Lpgl;->j()V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Lfub;->j:Lycb;

    .line 7
    .line 8
    if-eqz v0, :cond_0

    .line 9
    .line 10
    const/4 v1, 0x0

    .line 11
    invoke-interface {v0, v1}, Lycb;->cancel(Z)Z

    .line 12
    .line 13
    .line 14
    :cond_0
    const/4 v0, 0x0

    .line 15
    iput-object v0, p0, Lfub;->j:Lycb;

    .line 16
    .line 17
    iput-object v0, p0, Lfub;->h:Lvlw;

    .line 18
    .line 19
    return-void
.end method

.method public final gb(Landroid/content/Context;Lqkv;)V
    .locals 1

    .line 1
    const-string p2, "PixClipItemConsumer.onCreate"

    .line 2
    .line 3
    invoke-static {p2}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    iget-object p2, p0, Lfub;->m:Lpmi;

    .line 7
    .line 8
    sget-object v0, Lnqi;->b:Lnqi;

    .line 9
    .line 10
    invoke-virtual {p2, v0}, Lpmi;->f(Ljava/util/concurrent/Executor;)V

    .line 11
    .line 12
    .line 13
    iput-object p1, p0, Lfub;->k:Landroid/content/Context;

    .line 14
    .line 15
    iget-object p2, p0, Lfub;->l:Lfuf;

    .line 16
    .line 17
    if-nez p2, :cond_0

    .line 18
    .line 19
    new-instance p2, Lfuf;

    .line 20
    .line 21
    invoke-direct {p2, p1}, Lfuf;-><init>(Landroid/content/Context;)V

    .line 22
    .line 23
    .line 24
    iput-object p2, p0, Lfub;->l:Lfuf;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 25
    .line 26
    :cond_0
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 27
    .line 28
    .line 29
    return-void

    .line 30
    :catchall_0
    move-exception p0

    .line 31
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 32
    .line 33
    .line 34
    throw p0
.end method

.method public final gc()V
    .locals 6

    .line 1
    const-string v0, "PixClipItemConsumer.onDestroy"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "PixClipItemConsumer.java"

    .line 7
    .line 8
    :try_start_0
    iget-object v1, p0, Lfub;->m:Lpmi;

    .line 9
    .line 10
    invoke-virtual {v1}, Lpmi;->g()V

    .line 11
    .line 12
    .line 13
    const/4 v1, 0x0

    .line 14
    iput-object v1, p0, Lfub;->f:Landroid/view/inputmethod/EditorInfo;

    .line 15
    .line 16
    iget-object v2, p0, Lfub;->h:Lvlw;

    .line 17
    .line 18
    if-eqz v2, :cond_0

    .line 19
    .line 20
    iget-object v3, v2, Lvlw;->a:Ljava/lang/Object;

    .line 21
    .line 22
    check-cast v3, Ljava/lang/String;

    .line 23
    .line 24
    invoke-static {v3}, Lwcs;->bF(Ljava/lang/String;)Ljava/lang/String;

    .line 25
    .line 26
    .line 27
    move-result-object v3

    .line 28
    const-string v4, ""

    .line 29
    .line 30
    iget-object v2, v2, Lvlw;->c:Ljava/lang/Object;

    .line 31
    .line 32
    check-cast v2, Lfuh;

    .line 33
    .line 34
    const/4 v5, 0x0

    .line 35
    invoke-virtual {p0, v5, v3, v4, v2}, Lfub;->e(ZLjava/lang/String;Ljava/lang/String;Lfuh;)V

    .line 36
    .line 37
    .line 38
    sget-object v2, Lfub;->b:Lxhg;

    .line 39
    .line 40
    invoke-virtual {v2}, Lxgw;->b()Lxhu;

    .line 41
    .line 42
    .line 43
    move-result-object v2

    .line 44
    check-cast v2, Lxhd;

    .line 45
    .line 46
    const-string v3, "com/google/android/apps/inputmethod/libs/clipboard/pix/PixClipItemConsumer"

    .line 47
    .line 48
    const-string v4, "onDestroy"

    .line 49
    .line 50
    const/16 v5, 0xb0

    .line 51
    .line 52
    invoke-interface {v2, v3, v4, v5, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 53
    .line 54
    .line 55
    move-result-object v0

    .line 56
    check-cast v0, Lxhd;

    .line 57
    .line 58
    const-string v2, "Pix code not pasted because consumer destroyed."

    .line 59
    .line 60
    invoke-interface {v0, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 61
    .line 62
    .line 63
    :cond_0
    invoke-virtual {p0}, Lfub;->g()V

    .line 64
    .line 65
    .line 66
    iput-object v1, p0, Lfub;->n:Lmfl;

    .line 67
    .line 68
    iput-object v1, p0, Lfub;->l:Lfuf;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 69
    .line 70
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 71
    .line 72
    .line 73
    return-void

    .line 74
    :catchall_0
    move-exception p0

    .line 75
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 76
    .line 77
    .line 78
    throw p0
.end method

.method public final synthetic getDumpableTag()Ljava/lang/String;
    .locals 0

    .line 1
    invoke-static {p0}, Lrfl;->B(Lobz;)Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final synthetic h(Lvlw;Ljava/lang/Exception;)V
    .locals 18

    .line 1
    move-object/from16 v1, p1

    .line 2
    .line 3
    move-object/from16 v6, p2

    .line 4
    .line 5
    instance-of v0, v6, Lljv;

    .line 6
    .line 7
    const-string v5, "PixClipItemConsumer.java"

    .line 8
    .line 9
    if-eqz v0, :cond_3

    .line 10
    .line 11
    move-object v0, v6

    .line 12
    check-cast v0, Lljv;

    .line 13
    .line 14
    sget-object v9, Lfub;->b:Lxhg;

    .line 15
    .line 16
    invoke-virtual {v9}, Lxgw;->b()Lxhu;

    .line 17
    .line 18
    .line 19
    move-result-object v2

    .line 20
    move-object v7, v5

    .line 21
    const-string v5, "consumeClipItem"

    .line 22
    .line 23
    const/16 v6, 0xe0

    .line 24
    .line 25
    const-string v3, "PerformPixOperation failed with ResolvableApiException."

    .line 26
    .line 27
    const-string v4, "com/google/android/apps/inputmethod/libs/clipboard/pix/PixClipItemConsumer"

    .line 28
    .line 29
    move-object/from16 v8, p2

    .line 30
    .line 31
    invoke-static/range {v2 .. v8}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 32
    .line 33
    .line 34
    invoke-virtual {v0}, Lljv;->c()Landroid/app/PendingIntent;

    .line 35
    .line 36
    .line 37
    move-result-object v10

    .line 38
    const-string v0, "consumeClipItem"

    .line 39
    .line 40
    const-string v2, "com/google/android/apps/inputmethod/libs/clipboard/pix/PixClipItemConsumer"

    .line 41
    .line 42
    if-eqz v10, :cond_2

    .line 43
    .line 44
    :try_start_0
    invoke-static {}, Landroid/app/ActivityOptions;->makeBasic()Landroid/app/ActivityOptions;

    .line 45
    .line 46
    .line 47
    move-result-object v3

    .line 48
    sget v4, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 49
    .line 50
    const/16 v5, 0x24

    .line 51
    .line 52
    if-lt v4, v5, :cond_0

    .line 53
    .line 54
    const/4 v4, 0x3

    .line 55
    invoke-static {v3, v4}, Laov$$ExternalSyntheticApiModelOutline0;->m(Landroid/app/ActivityOptions;I)Landroid/app/ActivityOptions;

    .line 56
    .line 57
    .line 58
    goto :goto_0

    .line 59
    :cond_0
    sget v4, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 60
    .line 61
    const/16 v5, 0x22

    .line 62
    .line 63
    if-lt v4, v5, :cond_1

    .line 64
    .line 65
    const/4 v4, 0x1

    .line 66
    invoke-static {v3, v4}, Laov$$ExternalSyntheticApiModelOutline0;->m(Landroid/app/ActivityOptions;I)Landroid/app/ActivityOptions;

    .line 67
    .line 68
    .line 69
    :cond_1
    :goto_0
    sget-object v4, Lfuh;->b:Lfuh;

    .line 70
    .line 71
    iput-object v4, v1, Lvlw;->c:Ljava/lang/Object;

    .line 72
    .line 73
    move-object/from16 v4, p0

    .line 74
    .line 75
    iget-object v11, v4, Lfub;->k:Landroid/content/Context;

    .line 76
    .line 77
    invoke-virtual {v3}, Landroid/app/ActivityOptions;->toBundle()Landroid/os/Bundle;

    .line 78
    .line 79
    .line 80
    move-result-object v17

    .line 81
    const/4 v12, 0x0

    .line 82
    const/4 v13, 0x0

    .line 83
    const/4 v14, 0x0

    .line 84
    const/4 v15, 0x0

    .line 85
    const/16 v16, 0x0

    .line 86
    .line 87
    invoke-virtual/range {v10 .. v17}, Landroid/app/PendingIntent;->send(Landroid/content/Context;ILandroid/content/Intent;Landroid/app/PendingIntent$OnFinished;Landroid/os/Handler;Ljava/lang/String;Landroid/os/Bundle;)V

    .line 88
    .line 89
    .line 90
    invoke-virtual {v9}, Lxgw;->b()Lxhu;

    .line 91
    .line 92
    .line 93
    move-result-object v3

    .line 94
    check-cast v3, Lxhd;

    .line 95
    .line 96
    const/16 v4, 0xf9

    .line 97
    .line 98
    invoke-interface {v3, v2, v0, v4, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 99
    .line 100
    .line 101
    move-result-object v0

    .line 102
    check-cast v0, Lxhd;

    .line 103
    .line 104
    const-string v2, "Successfully sent resolution PendingIntent."

    .line 105
    .line 106
    invoke-interface {v0, v2}, Lxhd;->t(Ljava/lang/String;)V
    :try_end_0
    .catch Landroid/app/PendingIntent$CanceledException; {:try_start_0 .. :try_end_0} :catch_0

    .line 107
    .line 108
    .line 109
    goto :goto_1

    .line 110
    :catch_0
    move-exception v0

    .line 111
    sget-object v2, Lfuh;->i:Lfuh;

    .line 112
    .line 113
    iput-object v2, v1, Lvlw;->c:Ljava/lang/Object;

    .line 114
    .line 115
    sget-object v1, Lfub;->b:Lxhg;

    .line 116
    .line 117
    invoke-virtual {v1}, Lxgw;->d()Lxhu;

    .line 118
    .line 119
    .line 120
    move-result-object v1

    .line 121
    const-string v4, "consumeClipItem"

    .line 122
    .line 123
    const/16 v5, 0xfd

    .line 124
    .line 125
    const-string v2, "Failed to send resolution PendingIntent."

    .line 126
    .line 127
    const-string v3, "com/google/android/apps/inputmethod/libs/clipboard/pix/PixClipItemConsumer"

    .line 128
    .line 129
    move-object v6, v7

    .line 130
    move-object v7, v0

    .line 131
    invoke-static/range {v1 .. v7}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 132
    .line 133
    .line 134
    goto :goto_1

    .line 135
    :cond_2
    sget-object v3, Lfuh;->h:Lfuh;

    .line 136
    .line 137
    iput-object v3, v1, Lvlw;->c:Ljava/lang/Object;

    .line 138
    .line 139
    invoke-virtual {v9}, Lxgw;->d()Lxhu;

    .line 140
    .line 141
    .line 142
    move-result-object v1

    .line 143
    check-cast v1, Lxhd;

    .line 144
    .line 145
    const/16 v3, 0x103

    .line 146
    .line 147
    invoke-interface {v1, v2, v0, v3, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 148
    .line 149
    .line 150
    move-result-object v0

    .line 151
    check-cast v0, Lxhd;

    .line 152
    .line 153
    const-string v1, "ResolvableApiException has no resolution."

    .line 154
    .line 155
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 156
    .line 157
    .line 158
    goto :goto_1

    .line 159
    :cond_3
    sget-object v0, Lfuh;->j:Lfuh;

    .line 160
    .line 161
    iput-object v0, v1, Lvlw;->c:Ljava/lang/Object;

    .line 162
    .line 163
    sget-object v0, Lfub;->b:Lxhg;

    .line 164
    .line 165
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 166
    .line 167
    .line 168
    move-result-object v0

    .line 169
    const-string v3, "consumeClipItem"

    .line 170
    .line 171
    const/16 v4, 0x108

    .line 172
    .line 173
    const-string v1, "PerformPixOperation task failed without a ResolvableApiException."

    .line 174
    .line 175
    const-string v2, "com/google/android/apps/inputmethod/libs/clipboard/pix/PixClipItemConsumer"

    .line 176
    .line 177
    move-object/from16 v6, p2

    .line 178
    .line 179
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 180
    .line 181
    .line 182
    :goto_1
    return-void
.end method

.method public final synthetic supportDumpOnWorkerThread()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method
