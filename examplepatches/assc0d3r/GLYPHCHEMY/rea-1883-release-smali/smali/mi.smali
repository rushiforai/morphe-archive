.class public final synthetic Lmi;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Ldxg;I)V
    .locals 0

    .line 14
    iput p2, p0, Lmi;->$cid:I

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lmi;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Ldzs;Ljava/lang/Runnable;I)V
    .locals 0

    .line 1
    iput p3, p0, Lmi;->$cid:I

    .line 2
    .line 3
    iput-object p2, p0, Lmi;->a:Ljava/lang/Object;

    .line 4
    .line 5
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 13
    iput p2, p0, Lmi;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lmi;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Ljava/lang/Object;I[B)V
    .locals 0

    .line 12
    iput p2, p0, Lmi;->$cid:I

    iput-object p1, p0, Lmi;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public final run()V
    .locals 14

    .line 1
    iget v0, p0, Lmi;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/4 v2, 0x1

    .line 5
    const/4 v3, 0x0

    .line 6
    packed-switch v0, :pswitch_data_0

    .line 7
    .line 8
    .line 9
    iget-object p0, p0, Lmi;->a:Ljava/lang/Object;

    .line 10
    .line 11
    check-cast p0, Landroid/content/Context;

    .line 12
    .line 13
    invoke-static {p0}, Lshf;->a(Landroid/content/Context;)Lshf;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    invoke-virtual {p0}, Lshf;->e()V

    .line 18
    .line 19
    .line 20
    return-void

    .line 21
    :pswitch_0
    sget-object v0, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;->a:Lxhg;

    .line 22
    .line 23
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 24
    .line 25
    .line 26
    move-result-object v1

    .line 27
    check-cast v1, Lxhd;

    .line 28
    .line 29
    const-string v2, "com/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator"

    .line 30
    .line 31
    const-string v3, "maybeReloadModelsOnDeviceLockStateChanged"

    .line 32
    .line 33
    const-string v4, "Delight5Facilitator.java"

    .line 34
    .line 35
    const/16 v5, 0x2d5

    .line 36
    .line 37
    invoke-interface {v1, v2, v3, v5, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 38
    .line 39
    .line 40
    move-result-object v1

    .line 41
    check-cast v1, Lxhd;

    .line 42
    .line 43
    const-string v2, "Reload or unload user history for lock state change."

    .line 44
    .line 45
    invoke-interface {v1, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 46
    .line 47
    .line 48
    new-instance v1, Ljava/util/ArrayList;

    .line 49
    .line 50
    const/4 v2, 0x5

    .line 51
    invoke-direct {v1, v2}, Ljava/util/ArrayList;-><init>(I)V

    .line 52
    .line 53
    .line 54
    iget-object p0, p0, Lmi;->a:Ljava/lang/Object;

    .line 55
    .line 56
    move-object v9, p0

    .line 57
    check-cast v9, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;

    .line 58
    .line 59
    iget-object v7, v9, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;->s:Lwyx;

    .line 60
    .line 61
    new-instance v5, Lgdj;

    .line 62
    .line 63
    iget-object v10, v9, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;->n:Lqhw;

    .line 64
    .line 65
    iget-object v8, v9, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;->m:Lqzm;

    .line 66
    .line 67
    iget-object v6, v9, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;->f:Landroid/app/Application;

    .line 68
    .line 69
    invoke-direct/range {v5 .. v10}, Lgdj;-><init>(Landroid/content/Context;Ljava/util/List;Lqzm;Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;Lqhw;)V

    .line 70
    .line 71
    .line 72
    iget-object p0, v9, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;->c:Lycf;

    .line 73
    .line 74
    invoke-static {v5, p0}, Lxku;->an(Lyag;Ljava/util/concurrent/Executor;)Lycb;

    .line 75
    .line 76
    .line 77
    move-result-object v2

    .line 78
    invoke-interface {v1, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 79
    .line 80
    .line 81
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 82
    .line 83
    .line 84
    move-result-object v0

    .line 85
    check-cast v0, Lxhd;

    .line 86
    .line 87
    const-string v2, "com/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator"

    .line 88
    .line 89
    const-string v3, "maybeReloadModelsOnDeviceLockStateChanged"

    .line 90
    .line 91
    const/16 v5, 0x2dc

    .line 92
    .line 93
    invoke-interface {v0, v2, v3, v5, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 94
    .line 95
    .line 96
    move-result-object v0

    .line 97
    check-cast v0, Lxhd;

    .line 98
    .line 99
    const-string v2, "Reload or unload contacts and personal LM for lock state change."

    .line 100
    .line 101
    invoke-interface {v0, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 102
    .line 103
    .line 104
    iget-object v0, v9, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;->i:Lgdr;

    .line 105
    .line 106
    new-instance v2, Lgas;

    .line 107
    .line 108
    invoke-direct {v2, v0, v8, v9}, Lgas;-><init>(Lgdr;Lqzm;Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;)V

    .line 109
    .line 110
    .line 111
    invoke-static {v2, p0}, Lxku;->an(Lyag;Ljava/util/concurrent/Executor;)Lycb;

    .line 112
    .line 113
    .line 114
    move-result-object v0

    .line 115
    invoke-interface {v1, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 116
    .line 117
    .line 118
    iget-object v0, v9, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;->h:Lgef;

    .line 119
    .line 120
    new-instance v2, Lgcw;

    .line 121
    .line 122
    invoke-direct {v2, v6, v0, v8, v9}, Lgcw;-><init>(Landroid/content/Context;Lgef;Lqzm;Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;)V

    .line 123
    .line 124
    .line 125
    invoke-static {v2, p0}, Lxku;->an(Lyag;Ljava/util/concurrent/Executor;)Lycb;

    .line 126
    .line 127
    .line 128
    move-result-object v0

    .line 129
    invoke-interface {v1, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 130
    .line 131
    .line 132
    iget-object v0, v9, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;->j:Lgdv;

    .line 133
    .line 134
    new-instance v2, Lgbx;

    .line 135
    .line 136
    invoke-direct {v2, v0, v9}, Lgbx;-><init>(Lgdv;Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;)V

    .line 137
    .line 138
    .line 139
    invoke-static {v2, p0}, Lxku;->an(Lyag;Ljava/util/concurrent/Executor;)Lycb;

    .line 140
    .line 141
    .line 142
    move-result-object p0

    .line 143
    invoke-interface {v1, p0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 144
    .line 145
    .line 146
    invoke-static {v1}, Lorm;->K(Ljava/lang/Iterable;)Llut;

    .line 147
    .line 148
    .line 149
    move-result-object p0

    .line 150
    invoke-virtual {p0}, Llut;->n()Lorm;

    .line 151
    .line 152
    .line 153
    move-result-object p0

    .line 154
    invoke-virtual {v9, p0}, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;->i(Lorm;)Lorm;

    .line 155
    .line 156
    .line 157
    move-result-object p0

    .line 158
    const-string v0, "Delight5MaybeReloadModelsOnDeviceLockStateChanged-initializeDecoderWhenDone"

    .line 159
    .line 160
    invoke-static {p0, v0}, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;->s(Lycb;Ljava/lang/String;)V

    .line 161
    .line 162
    .line 163
    iget-object p0, v9, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;->k:Lgba;

    .line 164
    .line 165
    invoke-virtual {p0}, Lgba;->q()V

    .line 166
    .line 167
    .line 168
    return-void

    .line 169
    :pswitch_1
    iget-object p0, p0, Lmi;->a:Ljava/lang/Object;

    .line 170
    .line 171
    check-cast p0, Lqzm;

    .line 172
    .line 173
    invoke-static {p0}, Lfzz;->c(Lqzm;)V

    .line 174
    .line 175
    .line 176
    return-void

    .line 177
    :pswitch_2
    iget-object p0, p0, Lmi;->a:Ljava/lang/Object;

    .line 178
    .line 179
    check-cast p0, Lfxi;

    .line 180
    .line 181
    invoke-virtual {p0, v1}, Lfxi;->b(Z)V

    .line 182
    .line 183
    .line 184
    return-void

    .line 185
    :pswitch_3
    iget-object p0, p0, Lmi;->a:Ljava/lang/Object;

    .line 186
    .line 187
    check-cast p0, Lfxi;

    .line 188
    .line 189
    invoke-virtual {p0, v2}, Lfxi;->b(Z)V

    .line 190
    .line 191
    .line 192
    return-void

    .line 193
    :pswitch_4
    iget-object p0, p0, Lmi;->a:Ljava/lang/Object;

    .line 194
    .line 195
    move-object v0, p0

    .line 196
    check-cast v0, Lfsl;

    .line 197
    .line 198
    iget-object v1, v0, Lfsl;->c:Landroid/content/ClipboardManager;

    .line 199
    .line 200
    if-nez v1, :cond_0

    .line 201
    .line 202
    iget-object v1, v0, Lfsl;->b:Landroid/content/Context;

    .line 203
    .line 204
    const-string v2, "clipboard"

    .line 205
    .line 206
    invoke-virtual {v1, v2}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    .line 207
    .line 208
    .line 209
    move-result-object v1

    .line 210
    check-cast v1, Landroid/content/ClipboardManager;

    .line 211
    .line 212
    iput-object v1, v0, Lfsl;->c:Landroid/content/ClipboardManager;

    .line 213
    .line 214
    :cond_0
    iget-object v0, v0, Lfsl;->c:Landroid/content/ClipboardManager;

    .line 215
    .line 216
    if-eqz v0, :cond_11

    .line 217
    .line 218
    invoke-virtual {v0, p0}, Landroid/content/ClipboardManager;->addPrimaryClipChangedListener(Landroid/content/ClipboardManager$OnPrimaryClipChangedListener;)V

    .line 219
    .line 220
    .line 221
    return-void

    .line 222
    :pswitch_5
    iget-object p0, p0, Lmi;->a:Ljava/lang/Object;

    .line 223
    .line 224
    check-cast p0, Lfhq;

    .line 225
    .line 226
    invoke-virtual {p0, v1}, Lfhq;->e(Z)V

    .line 227
    .line 228
    .line 229
    return-void

    .line 230
    :pswitch_6
    iget-object p0, p0, Lmi;->a:Ljava/lang/Object;

    .line 231
    .line 232
    check-cast p0, Lfhq;

    .line 233
    .line 234
    invoke-virtual {p0, v2}, Lfhq;->e(Z)V

    .line 235
    .line 236
    .line 237
    return-void

    .line 238
    :pswitch_7
    sget-object v0, Lfhk;->a:Lxhg;

    .line 239
    .line 240
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 241
    .line 242
    .line 243
    move-result-object v0

    .line 244
    check-cast v0, Lxhd;

    .line 245
    .line 246
    const-string v2, "com/google/android/apps/inputmethod/latin/utils/PreferenceMigrator"

    .line 247
    .line 248
    const-string v4, "doMigration"

    .line 249
    .line 250
    const/16 v5, 0x41

    .line 251
    .line 252
    const-string v6, "PreferenceMigrator.java"

    .line 253
    .line 254
    invoke-interface {v0, v2, v4, v5, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 255
    .line 256
    .line 257
    move-result-object v0

    .line 258
    check-cast v0, Lxhd;

    .line 259
    .line 260
    const-string v2, "doMigration()"

    .line 261
    .line 262
    invoke-interface {v0, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 263
    .line 264
    .line 265
    iget-object p0, p0, Lmi;->a:Ljava/lang/Object;

    .line 266
    .line 267
    check-cast p0, Lfhk;

    .line 268
    .line 269
    iget-object v0, p0, Lfhk;->b:Lqzm;

    .line 270
    .line 271
    const v2, 0x7f14091c

    .line 272
    .line 273
    .line 274
    invoke-virtual {v0, v2}, Lqzm;->ak(I)Z

    .line 275
    .line 276
    .line 277
    move-result v4

    .line 278
    if-eqz v4, :cond_1

    .line 279
    .line 280
    const-string v4, ""

    .line 281
    .line 282
    invoke-virtual {v0, v2, v4}, Lcgm;->o(ILjava/lang/String;)Ljava/lang/String;

    .line 283
    .line 284
    .line 285
    move-result-object v4

    .line 286
    const v5, 0x7f140a93

    .line 287
    .line 288
    .line 289
    invoke-virtual {v0, v5, v4}, Lcgm;->t(ILjava/lang/String;)V

    .line 290
    .line 291
    .line 292
    invoke-virtual {v0, v2}, Lcgm;->v(I)V

    .line 293
    .line 294
    .line 295
    :cond_1
    const v2, 0x7f140a1d

    .line 296
    .line 297
    .line 298
    invoke-virtual {v0, v2}, Lqzm;->ak(I)Z

    .line 299
    .line 300
    .line 301
    move-result v4

    .line 302
    if-eqz v4, :cond_2

    .line 303
    .line 304
    invoke-virtual {v0, v2, v1}, Lqzm;->B(II)I

    .line 305
    .line 306
    .line 307
    move-result v1

    .line 308
    if-nez v1, :cond_2

    .line 309
    .line 310
    invoke-virtual {v0, v2}, Lcgm;->v(I)V

    .line 311
    .line 312
    .line 313
    :cond_2
    const-string v1, "custom_input_styles"

    .line 314
    .line 315
    invoke-static {v0, v1}, Lfhk;->a(Lqzm;Ljava/lang/String;)V

    .line 316
    .line 317
    .line 318
    const-string v1, "mozc_dictionary_version"

    .line 319
    .line 320
    invoke-static {v0, v1}, Lfhk;->a(Lqzm;Ljava/lang/String;)V

    .line 321
    .line 322
    .line 323
    const-string v1, "auth_token"

    .line 324
    .line 325
    invoke-static {v0, v1}, Lfhk;->a(Lqzm;Ljava/lang/String;)V

    .line 326
    .line 327
    .line 328
    iget-object v1, p0, Lfhk;->c:Lqzm;

    .line 329
    .line 330
    const-string v2, "auth_token"

    .line 331
    .line 332
    invoke-static {v1, v2}, Lfhk;->a(Lqzm;Ljava/lang/String;)V

    .line 333
    .line 334
    .line 335
    const-string v1, "user_guid"

    .line 336
    .line 337
    invoke-static {v0, v1}, Lfhk;->a(Lqzm;Ljava/lang/String;)V

    .line 338
    .line 339
    .line 340
    const-string v1, "pref_key_contacts_suggestion_notice_wait_start_time"

    .line 341
    .line 342
    invoke-static {v0, v1}, Lfhk;->a(Lqzm;Ljava/lang/String;)V

    .line 343
    .line 344
    .line 345
    iget-object p0, p0, Lfhk;->d:Landroid/content/Context;

    .line 346
    .line 347
    sget-object v0, Lrwf;->a:Lxhg;

    .line 348
    .line 349
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 350
    .line 351
    .line 352
    move-result-object v0

    .line 353
    check-cast v0, Lxhd;

    .line 354
    .line 355
    const-string v1, "com/google/android/libraries/inputmethod/theme/preferencemigration/ThemePreferenceMigrationUtil"

    .line 356
    .line 357
    const-string v2, "doMigration"

    .line 358
    .line 359
    const-string v4, "ThemePreferenceMigrationUtil.java"

    .line 360
    .line 361
    const/16 v5, 0x13

    .line 362
    .line 363
    invoke-interface {v0, v1, v2, v5, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 364
    .line 365
    .line 366
    move-result-object v0

    .line 367
    check-cast v0, Lxhd;

    .line 368
    .line 369
    const-string v1, "doMigration."

    .line 370
    .line 371
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 372
    .line 373
    .line 374
    invoke-static {p0}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 375
    .line 376
    .line 377
    move-result-object v1

    .line 378
    const-string v0, ""

    .line 379
    .line 380
    const v2, 0x7f1409ff

    .line 381
    .line 382
    .line 383
    invoke-virtual {v1, v2, v0}, Lcgm;->o(ILjava/lang/String;)Ljava/lang/String;

    .line 384
    .line 385
    .line 386
    move-result-object v5

    .line 387
    invoke-static {p0, v5}, Lrsp;->i(Landroid/content/Context;Ljava/lang/String;)Z

    .line 388
    .line 389
    .line 390
    move-result v0

    .line 391
    if-nez v0, :cond_11

    .line 392
    .line 393
    const-string v0, "system_auto:"

    .line 394
    .line 395
    invoke-virtual {v5, v0}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 396
    .line 397
    .line 398
    move-result v0

    .line 399
    if-nez v0, :cond_11

    .line 400
    .line 401
    invoke-static {p0, v3}, Lqzm;->H(Landroid/content/Context;Ljava/lang/String;)Lqzm;

    .line 402
    .line 403
    .line 404
    move-result-object v0

    .line 405
    const-string v6, "recent_restore_timestamp"

    .line 406
    .line 407
    const-wide/16 v7, 0x0

    .line 408
    .line 409
    invoke-virtual {v0, v6, v7, v8}, Lcgm;->c(Ljava/lang/String;J)J

    .line 410
    .line 411
    .line 412
    move-result-wide v9

    .line 413
    cmp-long v0, v9, v7

    .line 414
    .line 415
    if-lez v0, :cond_3

    .line 416
    .line 417
    invoke-static {v9, v10}, Lj$/time/Instant;->ofEpochMilli(J)Lj$/time/Instant;

    .line 418
    .line 419
    .line 420
    move-result-object v0

    .line 421
    goto :goto_0

    .line 422
    :cond_3
    move-object v0, v3

    .line 423
    :goto_0
    if-nez v0, :cond_6

    .line 424
    .line 425
    invoke-static {p0}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 426
    .line 427
    .line 428
    move-result-object v0

    .line 429
    const-string v6, "recent_restore"

    .line 430
    .line 431
    const-string v7, ""

    .line 432
    .line 433
    invoke-virtual {v0, v6, v7}, Lcgm;->d(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 434
    .line 435
    .line 436
    move-result-object v8

    .line 437
    invoke-static {v8}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 438
    .line 439
    .line 440
    move-result v0

    .line 441
    if-nez v0, :cond_4

    .line 442
    .line 443
    const-string v0, "timestamp:"

    .line 444
    .line 445
    invoke-virtual {v8, v0}, Ljava/lang/String;->indexOf(Ljava/lang/String;)I

    .line 446
    .line 447
    .line 448
    move-result v0

    .line 449
    if-ltz v0, :cond_4

    .line 450
    .line 451
    :try_start_0
    invoke-virtual {v8, v0}, Ljava/lang/String;->substring(I)Ljava/lang/String;

    .line 452
    .line 453
    .line 454
    move-result-object v0

    .line 455
    new-instance v6, Ljava/text/SimpleDateFormat;

    .line 456
    .line 457
    const-string v7, "\'timestamp\': yyyy-MM-dd kk:mm:ss"

    .line 458
    .line 459
    sget-object v9, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 460
    .line 461
    invoke-direct {v6, v7, v9}, Ljava/text/SimpleDateFormat;-><init>(Ljava/lang/String;Ljava/util/Locale;)V

    .line 462
    .line 463
    .line 464
    invoke-virtual {v6, v0}, Ljava/text/SimpleDateFormat;->parse(Ljava/lang/String;)Ljava/util/Date;

    .line 465
    .line 466
    .line 467
    move-result-object v0

    .line 468
    if-eqz v0, :cond_4

    .line 469
    .line 470
    invoke-static {v0}, Lj$/util/DateRetargetClass;->toInstant(Ljava/util/Date;)Lj$/time/Instant;

    .line 471
    .line 472
    .line 473
    move-result-object v3
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 474
    goto :goto_1

    .line 475
    :catch_0
    move-exception v0

    .line 476
    move-object v13, v0

    .line 477
    sget-object v0, Lnhh;->a:Lxhg;

    .line 478
    .line 479
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 480
    .line 481
    .line 482
    move-result-object v6

    .line 483
    const-string v9, "com/google/android/libraries/inputmethod/backup/BackupUtil"

    .line 484
    .line 485
    const-string v10, "parseRestoreTimeFromRestoreHistoryInfo"

    .line 486
    .line 487
    const-string v7, "Failed to parse timestamp from: %s"

    .line 488
    .line 489
    const/16 v11, 0x4b

    .line 490
    .line 491
    const-string v12, "BackupUtil.java"

    .line 492
    .line 493
    invoke-static/range {v6 .. v13}, La;->cl(Lxhu;Ljava/lang/String;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 494
    .line 495
    .line 496
    :cond_4
    :goto_1
    if-eqz v3, :cond_5

    .line 497
    .line 498
    invoke-static {p0, v3}, Lnhh;->b(Landroid/content/Context;Lj$/time/Instant;)V

    .line 499
    .line 500
    .line 501
    :cond_5
    move-object v0, v3

    .line 502
    :cond_6
    invoke-static {v5}, Lrsp;->h(Ljava/lang/String;)Z

    .line 503
    .line 504
    .line 505
    move-result p0

    .line 506
    if-eqz p0, :cond_7

    .line 507
    .line 508
    if-eqz v0, :cond_7

    .line 509
    .line 510
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 511
    .line 512
    .line 513
    move-result-object p0

    .line 514
    invoke-static {v0, p0}, Lj$/time/Duration;->between(Lj$/time/temporal/Temporal;Lj$/time/temporal/Temporal;)Lj$/time/Duration;

    .line 515
    .line 516
    .line 517
    move-result-object p0

    .line 518
    const-wide/16 v6, 0x1

    .line 519
    .line 520
    invoke-static {v6, v7}, Lj$/time/Duration;->ofDays(J)Lj$/time/Duration;

    .line 521
    .line 522
    .line 523
    move-result-object v0

    .line 524
    invoke-virtual {p0, v0}, Lj$/time/Duration;->compareTo(Lj$/time/Duration;)I

    .line 525
    .line 526
    .line 527
    move-result p0

    .line 528
    if-ltz p0, :cond_11

    .line 529
    .line 530
    :cond_7
    sget-object p0, Lrwf;->a:Lxhg;

    .line 531
    .line 532
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 533
    .line 534
    .line 535
    move-result-object v0

    .line 536
    check-cast v0, Lxhd;

    .line 537
    .line 538
    const-string v3, "com/google/android/libraries/inputmethod/theme/preferencemigration/ThemePreferenceMigrationUtil"

    .line 539
    .line 540
    const-string v6, "removeInvalidThemePreferences"

    .line 541
    .line 542
    const/16 v7, 0x2e

    .line 543
    .line 544
    const-string v8, "ThemePreferenceMigrationUtil.java"

    .line 545
    .line 546
    invoke-interface {v0, v3, v6, v7, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 547
    .line 548
    .line 549
    move-result-object v0

    .line 550
    check-cast v0, Lxhd;

    .line 551
    .line 552
    const-string v3, "Removing a theme preference: %s"

    .line 553
    .line 554
    invoke-interface {v0, v3, v5}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 555
    .line 556
    .line 557
    invoke-virtual {v1, v2}, Lcgm;->v(I)V

    .line 558
    .line 559
    .line 560
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 561
    .line 562
    .line 563
    move-result-object p0

    .line 564
    check-cast p0, Lxhd;

    .line 565
    .line 566
    const-string v0, "com/google/android/libraries/inputmethod/theme/preferencemigration/ThemePreferenceMigrationUtil"

    .line 567
    .line 568
    const-string v1, "doMigration"

    .line 569
    .line 570
    const/16 v2, 0x16

    .line 571
    .line 572
    invoke-interface {p0, v0, v1, v2, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 573
    .line 574
    .line 575
    move-result-object p0

    .line 576
    check-cast p0, Lxhd;

    .line 577
    .line 578
    const-string v0, "Migrated."

    .line 579
    .line 580
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 581
    .line 582
    .line 583
    return-void

    .line 584
    :pswitch_8
    iget-object p0, p0, Lmi;->a:Ljava/lang/Object;

    .line 585
    .line 586
    check-cast p0, Levi;

    .line 587
    .line 588
    invoke-virtual {p0}, Levi;->b()V

    .line 589
    .line 590
    .line 591
    return-void

    .line 592
    :pswitch_9
    iget-object p0, p0, Lmi;->a:Ljava/lang/Object;

    .line 593
    .line 594
    check-cast p0, Levc;

    .line 595
    .line 596
    iget-object p0, p0, Levc;->a:Levd;

    .line 597
    .line 598
    invoke-virtual {p0}, Levd;->g()V

    .line 599
    .line 600
    .line 601
    iput-object v3, p0, Levd;->a:Lqpd;

    .line 602
    .line 603
    return-void

    .line 604
    :pswitch_a
    iget-object p0, p0, Lmi;->a:Ljava/lang/Object;

    .line 605
    .line 606
    check-cast p0, Lttv;

    .line 607
    .line 608
    invoke-virtual {p0}, Lttv;->i()Z

    .line 609
    .line 610
    .line 611
    return-void

    .line 612
    :pswitch_b
    iget-object p0, p0, Lmi;->a:Ljava/lang/Object;

    .line 613
    .line 614
    sget-object v0, Leuw;->a:Lxhg;

    .line 615
    .line 616
    sget-object v0, Lslk;->a:[B

    .line 617
    .line 618
    check-cast p0, Landroid/content/Context;

    .line 619
    .line 620
    invoke-virtual {p0}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 621
    .line 622
    .line 623
    move-result-object v0

    .line 624
    invoke-static {p0, v0}, Lslk;->a(Landroid/content/Context;Ljava/lang/String;)Z

    .line 625
    .line 626
    .line 627
    move-result v0

    .line 628
    if-nez v0, :cond_11

    .line 629
    .line 630
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 631
    .line 632
    invoke-static {p0}, Lslk;->b(Landroid/content/Context;)[B

    .line 633
    .line 634
    .line 635
    move-result-object p0

    .line 636
    if-nez p0, :cond_8

    .line 637
    .line 638
    const-string p0, ""

    .line 639
    .line 640
    goto :goto_2

    .line 641
    :cond_8
    sget-object v1, Lxnn;->f:Lxnn;

    .line 642
    .line 643
    invoke-virtual {v1, p0}, Lxnn;->j([B)Ljava/lang/String;

    .line 644
    .line 645
    .line 646
    move-result-object p0

    .line 647
    :goto_2
    const-string v1, "APK is signed by unrecognized certificates: "

    .line 648
    .line 649
    invoke-virtual {v1, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 650
    .line 651
    .line 652
    move-result-object p0

    .line 653
    invoke-direct {v0, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 654
    .line 655
    .line 656
    throw v0

    .line 657
    :pswitch_c
    sget-object v0, Leuw;->a:Lxhg;

    .line 658
    .line 659
    iget-object p0, p0, Lmi;->a:Ljava/lang/Object;

    .line 660
    .line 661
    sget-object v1, Lyqz;->a:Ljava/lang/Object;

    .line 662
    .line 663
    monitor-enter v1

    .line 664
    :try_start_1
    sget-object v0, Lyqz;->b:Ljava/util/Map;

    .line 665
    .line 666
    const-string v2, "[DEFAULT]"

    .line 667
    .line 668
    invoke-interface {v0, v2}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z

    .line 669
    .line 670
    .line 671
    move-result v2

    .line 672
    if-eqz v2, :cond_9

    .line 673
    .line 674
    invoke-static {}, Lyqz;->a()Lyqz;

    .line 675
    .line 676
    .line 677
    monitor-exit v1

    .line 678
    goto/16 :goto_3

    .line 679
    .line 680
    :cond_9
    if-eqz p0, :cond_10

    .line 681
    .line 682
    move-object v2, p0

    .line 683
    check-cast v2, Landroid/content/Context;

    .line 684
    .line 685
    invoke-virtual {v2}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 686
    .line 687
    .line 688
    move-result-object v2

    .line 689
    const v4, 0x7f1401c6

    .line 690
    .line 691
    .line 692
    invoke-virtual {v2, v4}, Landroid/content/res/Resources;->getResourcePackageName(I)Ljava/lang/String;

    .line 693
    .line 694
    .line 695
    move-result-object v4

    .line 696
    const-string v5, "google_app_id"

    .line 697
    .line 698
    invoke-static {v5, v2, v4}, Llqe;->am(Ljava/lang/String;Landroid/content/res/Resources;Ljava/lang/String;)Ljava/lang/String;

    .line 699
    .line 700
    .line 701
    move-result-object v6

    .line 702
    invoke-static {v6}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 703
    .line 704
    .line 705
    move-result v5

    .line 706
    if-nez v5, :cond_a

    .line 707
    .line 708
    new-instance v5, Lyrc;

    .line 709
    .line 710
    const-string v3, "google_api_key"

    .line 711
    .line 712
    invoke-static {v3, v2, v4}, Llqe;->am(Ljava/lang/String;Landroid/content/res/Resources;Ljava/lang/String;)Ljava/lang/String;

    .line 713
    .line 714
    .line 715
    move-result-object v7

    .line 716
    const-string v3, "firebase_database_url"

    .line 717
    .line 718
    invoke-static {v3, v2, v4}, Llqe;->am(Ljava/lang/String;Landroid/content/res/Resources;Ljava/lang/String;)Ljava/lang/String;

    .line 719
    .line 720
    .line 721
    move-result-object v8

    .line 722
    const-string v3, "ga_trackingId"

    .line 723
    .line 724
    invoke-static {v3, v2, v4}, Llqe;->am(Ljava/lang/String;Landroid/content/res/Resources;Ljava/lang/String;)Ljava/lang/String;

    .line 725
    .line 726
    .line 727
    move-result-object v9

    .line 728
    const-string v3, "gcm_defaultSenderId"

    .line 729
    .line 730
    invoke-static {v3, v2, v4}, Llqe;->am(Ljava/lang/String;Landroid/content/res/Resources;Ljava/lang/String;)Ljava/lang/String;

    .line 731
    .line 732
    .line 733
    move-result-object v10

    .line 734
    const-string v3, "google_storage_bucket"

    .line 735
    .line 736
    invoke-static {v3, v2, v4}, Llqe;->am(Ljava/lang/String;Landroid/content/res/Resources;Ljava/lang/String;)Ljava/lang/String;

    .line 737
    .line 738
    .line 739
    move-result-object v11

    .line 740
    const-string v3, "recaptcha_site_key"

    .line 741
    .line 742
    invoke-static {v3, v2, v4}, Llqe;->am(Ljava/lang/String;Landroid/content/res/Resources;Ljava/lang/String;)Ljava/lang/String;

    .line 743
    .line 744
    .line 745
    move-result-object v12

    .line 746
    const-string v3, "project_id"

    .line 747
    .line 748
    invoke-static {v3, v2, v4}, Llqe;->am(Ljava/lang/String;Landroid/content/res/Resources;Ljava/lang/String;)Ljava/lang/String;

    .line 749
    .line 750
    .line 751
    move-result-object v13

    .line 752
    invoke-direct/range {v5 .. v13}, Lyrc;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V

    .line 753
    .line 754
    .line 755
    move-object v3, v5

    .line 756
    :cond_a
    if-nez v3, :cond_b

    .line 757
    .line 758
    const-string p0, "FirebaseApp"

    .line 759
    .line 760
    const-string v0, "Default FirebaseApp failed to initialize because no default options were found. This usually means that com.google.gms:google-services was not applied to your gradle project."

    .line 761
    .line 762
    invoke-static {p0, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 763
    .line 764
    .line 765
    monitor-exit v1

    .line 766
    goto :goto_3

    .line 767
    :cond_b
    sget-object v2, Lyqx;->a:Ljava/util/concurrent/atomic/AtomicReference;

    .line 768
    .line 769
    move-object v2, p0

    .line 770
    check-cast v2, Landroid/content/Context;

    .line 771
    .line 772
    invoke-virtual {v2}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 773
    .line 774
    .line 775
    move-result-object v2

    .line 776
    instance-of v2, v2, Landroid/app/Application;

    .line 777
    .line 778
    if-eqz v2, :cond_c

    .line 779
    .line 780
    move-object v2, p0

    .line 781
    check-cast v2, Landroid/content/Context;

    .line 782
    .line 783
    invoke-virtual {v2}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 784
    .line 785
    .line 786
    move-result-object v2

    .line 787
    check-cast v2, Landroid/app/Application;

    .line 788
    .line 789
    sget-object v4, Lyqx;->a:Ljava/util/concurrent/atomic/AtomicReference;

    .line 790
    .line 791
    invoke-virtual {v4}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 792
    .line 793
    .line 794
    move-result-object v5

    .line 795
    if-nez v5, :cond_c

    .line 796
    .line 797
    new-instance v5, Lyqx;

    .line 798
    .line 799
    invoke-direct {v5}, Ljava/lang/Object;-><init>()V

    .line 800
    .line 801
    .line 802
    invoke-static {v4, v5}, La;->x(Ljava/util/concurrent/atomic/AtomicReference;Ljava/lang/Object;)Z

    .line 803
    .line 804
    .line 805
    move-result v4

    .line 806
    if-eqz v4, :cond_c

    .line 807
    .line 808
    invoke-static {v2}, Llkk;->b(Landroid/app/Application;)V

    .line 809
    .line 810
    .line 811
    sget-object v2, Llkk;->a:Llkk;

    .line 812
    .line 813
    invoke-virtual {v2, v5}, Llkk;->a(Llkj;)V

    .line 814
    .line 815
    .line 816
    :cond_c
    const-string v2, "[DEFAULT]"

    .line 817
    .line 818
    move-object v4, p0

    .line 819
    check-cast v4, Landroid/content/Context;

    .line 820
    .line 821
    invoke-virtual {v4}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 822
    .line 823
    .line 824
    move-result-object v4

    .line 825
    if-eqz v4, :cond_d

    .line 826
    .line 827
    check-cast p0, Landroid/content/Context;

    .line 828
    .line 829
    invoke-virtual {p0}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 830
    .line 831
    .line 832
    move-result-object p0

    .line 833
    :cond_d
    monitor-enter v1
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 834
    :try_start_2
    invoke-interface {v0, v2}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z

    .line 835
    .line 836
    .line 837
    move-result v4

    .line 838
    const-string v5, "FirebaseApp name [DEFAULT] already exists!"

    .line 839
    .line 840
    if-nez v4, :cond_f

    .line 841
    .line 842
    const-string v4, "Application context cannot be null."

    .line 843
    .line 844
    if-eqz p0, :cond_e

    .line 845
    .line 846
    new-instance v4, Lyqz;

    .line 847
    .line 848
    check-cast p0, Landroid/content/Context;

    .line 849
    .line 850
    invoke-direct {v4, p0, v2, v3}, Lyqz;-><init>(Landroid/content/Context;Ljava/lang/String;Lyrc;)V

    .line 851
    .line 852
    .line 853
    invoke-interface {v0, v2, v4}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 854
    .line 855
    .line 856
    monitor-exit v1
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 857
    :try_start_3
    invoke-virtual {v4}, Lyqz;->e()V

    .line 858
    .line 859
    .line 860
    monitor-exit v1
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 861
    :goto_3
    sget-object p0, Loal;->a:Lqpc;

    .line 862
    .line 863
    invoke-static {p0}, Lqpg;->g(Lqpc;)Z

    .line 864
    .line 865
    .line 866
    return-void

    .line 867
    :cond_e
    :try_start_4
    new-instance p0, Ljava/lang/NullPointerException;

    .line 868
    .line 869
    invoke-direct {p0, v4}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 870
    .line 871
    .line 872
    throw p0

    .line 873
    :cond_f
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 874
    .line 875
    invoke-direct {p0, v5}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 876
    .line 877
    .line 878
    throw p0

    .line 879
    :goto_4
    monitor-exit v1
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    .line 880
    :try_start_5
    throw p0

    .line 881
    :catchall_0
    move-exception v0

    .line 882
    move-object p0, v0

    .line 883
    goto :goto_4

    .line 884
    :cond_10
    const-string p0, "null reference"

    .line 885
    .line 886
    new-instance v0, Ljava/lang/NullPointerException;

    .line 887
    .line 888
    invoke-direct {v0, p0}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 889
    .line 890
    .line 891
    throw v0

    .line 892
    :goto_5
    monitor-exit v1
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_1

    .line 893
    throw p0

    .line 894
    :catchall_1
    move-exception v0

    .line 895
    move-object p0, v0

    .line 896
    goto :goto_5

    .line 897
    :goto_6
    :pswitch_d
    iget-object v0, p0, Lmi;->a:Ljava/lang/Object;

    .line 898
    .line 899
    move-object v1, v0

    .line 900
    check-cast v1, Ldxg;

    .line 901
    .line 902
    iget-boolean v1, v1, Ldxg;->c:Z

    .line 903
    .line 904
    :try_start_6
    move-object v1, v0

    .line 905
    check-cast v1, Ldxg;

    .line 906
    .line 907
    iget-object v1, v1, Ldxg;->b:Ljava/lang/ref/ReferenceQueue;

    .line 908
    .line 909
    invoke-virtual {v1}, Ljava/lang/ref/ReferenceQueue;->remove()Ljava/lang/ref/Reference;

    .line 910
    .line 911
    .line 912
    move-result-object v1

    .line 913
    check-cast v1, Ldxf;

    .line 914
    .line 915
    move-object v2, v0

    .line 916
    check-cast v2, Ldxg;

    .line 917
    .line 918
    invoke-virtual {v2, v1}, Ldxg;->c(Ldxf;)V

    .line 919
    .line 920
    .line 921
    check-cast v0, Ldxg;

    .line 922
    .line 923
    iget-object v0, v0, Ldxg;->d:Ldxe;
    :try_end_6
    .catch Ljava/lang/InterruptedException; {:try_start_6 .. :try_end_6} :catch_1

    .line 924
    .line 925
    goto :goto_7

    .line 926
    :catch_1
    invoke-static {}, Ljava/lang/Thread;->currentThread()Ljava/lang/Thread;

    .line 927
    .line 928
    .line 929
    move-result-object v0

    .line 930
    invoke-virtual {v0}, Ljava/lang/Thread;->interrupt()V

    .line 931
    .line 932
    .line 933
    :goto_7
    goto :goto_6

    .line 934
    :pswitch_e
    const/16 v0, 0xa

    .line 935
    .line 936
    invoke-static {v0}, Landroid/os/Process;->setThreadPriority(I)V

    .line 937
    .line 938
    .line 939
    iget-object p0, p0, Lmi;->a:Ljava/lang/Object;

    .line 940
    .line 941
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 942
    .line 943
    .line 944
    goto :goto_9

    .line 945
    :pswitch_f
    iget-object p0, p0, Lmi;->a:Ljava/lang/Object;

    .line 946
    .line 947
    if-eqz p0, :cond_11

    .line 948
    .line 949
    invoke-interface {p0, v3}, Ladds;->t(Ljava/util/concurrent/CancellationException;)V

    .line 950
    .line 951
    .line 952
    goto :goto_9

    .line 953
    :pswitch_10
    iget-object v0, p0, Lmi;->a:Ljava/lang/Object;

    .line 954
    .line 955
    move-object v1, v0

    .line 956
    check-cast v1, Lcdo;

    .line 957
    .line 958
    iget-object v1, v1, Lcdo;->d:Ljava/lang/Object;

    .line 959
    .line 960
    monitor-enter v1

    .line 961
    :try_start_7
    move-object v2, v0

    .line 962
    check-cast v2, Lcdo;

    .line 963
    .line 964
    iget-object v2, v2, Lcdo;->h:Ljava/lang/Object;

    .line 965
    .line 966
    sget-object v3, Lcdo;->c:Ljava/lang/Object;

    .line 967
    .line 968
    check-cast v0, Lcdo;

    .line 969
    .line 970
    iput-object v3, v0, Lcdo;->h:Ljava/lang/Object;

    .line 971
    .line 972
    monitor-exit v1
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_2

    .line 973
    iget-object p0, p0, Lmi;->a:Ljava/lang/Object;

    .line 974
    .line 975
    check-cast p0, Lcdo;

    .line 976
    .line 977
    invoke-virtual {p0, v2}, Lcdo;->i(Ljava/lang/Object;)V

    .line 978
    .line 979
    .line 980
    goto :goto_9

    .line 981
    :goto_8
    :try_start_8
    monitor-exit v1
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_2

    .line 982
    throw p0

    .line 983
    :catchall_2
    move-exception v0

    .line 984
    move-object p0, v0

    .line 985
    goto :goto_8

    .line 986
    :pswitch_11
    iget-object p0, p0, Lmi;->a:Ljava/lang/Object;

    .line 987
    .line 988
    check-cast p0, Lmr;

    .line 989
    .line 990
    invoke-static {p0}, Lmr;->jk(Lmr;)V

    .line 991
    .line 992
    .line 993
    goto :goto_9

    .line 994
    :pswitch_12
    iget-object p0, p0, Lmi;->a:Ljava/lang/Object;

    .line 995
    .line 996
    check-cast p0, Laz;

    .line 997
    .line 998
    invoke-virtual {p0, v2}, Laz;->aj(Z)V

    .line 999
    .line 1000
    .line 1001
    goto :goto_9

    .line 1002
    :pswitch_13
    iget-object p0, p0, Lmi;->a:Ljava/lang/Object;

    .line 1003
    .line 1004
    check-cast p0, Lmr;

    .line 1005
    .line 1006
    invoke-virtual {p0}, Lmr;->invalidateOptionsMenu()V

    .line 1007
    .line 1008
    .line 1009
    :cond_11
    :goto_9
    return-void

    .line 1010
    nop

    .line 1011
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
