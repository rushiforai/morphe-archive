.class public final synthetic Ljxh;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p3, p0, Ljxh;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Ljxh;->a:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Ljxh;->b:Ljava/lang/Object;

    .line 9
    .line 10
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V
    .locals 0

    .line 11
    iput p3, p0, Ljxh;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Ljxh;->b:Ljava/lang/Object;

    iput-object p2, p0, Ljxh;->a:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final run()V
    .locals 20

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget v1, v0, Ljxh;->$cid:I

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    const/4 v3, 0x0

    .line 7
    const/4 v4, 0x1

    .line 8
    packed-switch v1, :pswitch_data_0

    .line 9
    .line 10
    .line 11
    iget-object v1, v0, Ljxh;->a:Ljava/lang/Object;

    .line 12
    .line 13
    check-cast v1, Lkrr;

    .line 14
    .line 15
    iget-object v1, v1, Lkrr;->c:Lsmk;

    .line 16
    .line 17
    if-eqz v1, :cond_14

    .line 18
    .line 19
    iget-object v0, v0, Ljxh;->b:Ljava/lang/Object;

    .line 20
    .line 21
    check-cast v0, Lsmj;

    .line 22
    .line 23
    invoke-interface {v1, v0}, Lsmk;->f(Lsmj;)V

    .line 24
    .line 25
    .line 26
    return-void

    .line 27
    :pswitch_0
    iget-object v1, v0, Ljxh;->a:Ljava/lang/Object;

    .line 28
    .line 29
    check-cast v1, Lkrr;

    .line 30
    .line 31
    iget-object v3, v1, Lkrr;->d:Landroid/view/inputmethod/EditorInfo;

    .line 32
    .line 33
    if-eqz v3, :cond_0

    .line 34
    .line 35
    iget-object v0, v0, Ljxh;->b:Ljava/lang/Object;

    .line 36
    .line 37
    sget-object v3, Lsna;->r:Lsna;

    .line 38
    .line 39
    invoke-interface {v0, v3}, Lsmk;->c(Lsna;)V

    .line 40
    .line 41
    .line 42
    :cond_0
    invoke-virtual {v1}, Lkrr;->n()V

    .line 43
    .line 44
    .line 45
    iget-object v0, v1, Lkrr;->g:Lqpd;

    .line 46
    .line 47
    if-eqz v0, :cond_14

    .line 48
    .line 49
    invoke-virtual {v0}, Lqpd;->g()V

    .line 50
    .line 51
    .line 52
    iput-object v2, v1, Lkrr;->g:Lqpd;

    .line 53
    .line 54
    return-void

    .line 55
    :pswitch_1
    iget-object v1, v0, Ljxh;->a:Ljava/lang/Object;

    .line 56
    .line 57
    check-cast v1, Lkrg;

    .line 58
    .line 59
    iput-object v2, v1, Lkrg;->c:Lycb;

    .line 60
    .line 61
    iget-object v1, v1, Lkrg;->b:Landroid/content/Context;

    .line 62
    .line 63
    invoke-static {v1}, Lpjw;->d(Landroid/content/Context;)Z

    .line 64
    .line 65
    .line 66
    move-result v1

    .line 67
    if-nez v1, :cond_14

    .line 68
    .line 69
    iget-object v0, v0, Ljxh;->b:Ljava/lang/Object;

    .line 70
    .line 71
    sget-object v1, Lkrg;->a:Lxhg;

    .line 72
    .line 73
    invoke-virtual {v1}, Lxgw;->c()Lxhu;

    .line 74
    .line 75
    .line 76
    move-result-object v1

    .line 77
    check-cast v1, Lxhd;

    .line 78
    .line 79
    const/16 v2, 0x39

    .line 80
    .line 81
    const-string v3, "VoiceImeRecognizer.java"

    .line 82
    .line 83
    const-string v4, "com/google/android/apps/inputmethod/libs/voiceime/VoiceImeRecognizer"

    .line 84
    .line 85
    const-string v5, "startRecognition"

    .line 86
    .line 87
    invoke-interface {v1, v4, v5, v2, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 88
    .line 89
    .line 90
    move-result-object v1

    .line 91
    check-cast v1, Lxhd;

    .line 92
    .line 93
    const-string v2, "Failed to launch Voice IME."

    .line 94
    .line 95
    invoke-interface {v1, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 96
    .line 97
    .line 98
    invoke-interface {v0}, Lktf;->f()V

    .line 99
    .line 100
    .line 101
    return-void

    .line 102
    :pswitch_2
    iget-object v1, v0, Ljxh;->a:Ljava/lang/Object;

    .line 103
    .line 104
    check-cast v1, Lkqt;

    .line 105
    .line 106
    iget-object v1, v1, Lkqt;->g:Lkth;

    .line 107
    .line 108
    if-eqz v1, :cond_14

    .line 109
    .line 110
    iget-object v0, v0, Ljxh;->b:Ljava/lang/Object;

    .line 111
    .line 112
    check-cast v0, Lsna;

    .line 113
    .line 114
    invoke-interface {v1, v0}, Lkth;->i(Lsna;)V

    .line 115
    .line 116
    .line 117
    return-void

    .line 118
    :pswitch_3
    iget-object v1, v0, Ljxh;->b:Ljava/lang/Object;

    .line 119
    .line 120
    check-cast v1, Lkqa;

    .line 121
    .line 122
    iput v4, v1, Lkqa;->f:I

    .line 123
    .line 124
    sget-object v2, Lkqb;->a:Lkqb;

    .line 125
    .line 126
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 127
    .line 128
    .line 129
    move-result-object v5

    .line 130
    new-array v4, v4, [Ljava/lang/Object;

    .line 131
    .line 132
    aput-object v5, v4, v3

    .line 133
    .line 134
    iget-object v3, v1, Lkqa;->b:Lqhw;

    .line 135
    .line 136
    invoke-interface {v3, v2, v4}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 137
    .line 138
    .line 139
    sget v2, Lblo;->a:I

    .line 140
    .line 141
    sget v2, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 142
    .line 143
    const/16 v3, 0x24

    .line 144
    .line 145
    const-string v4, "android.settings.HARD_KEYBOARD_SETTINGS"

    .line 146
    .line 147
    if-ge v2, v3, :cond_2

    .line 148
    .line 149
    sget v2, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 150
    .line 151
    const/16 v3, 0x23

    .line 152
    .line 153
    if-lt v2, v3, :cond_1

    .line 154
    .line 155
    sget-object v2, Landroid/os/Build$VERSION;->CODENAME:Ljava/lang/String;

    .line 156
    .line 157
    const-string v3, "CODENAME"

    .line 158
    .line 159
    invoke-static {v2, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 160
    .line 161
    .line 162
    const-string v3, "Baklava"

    .line 163
    .line 164
    invoke-static {v3, v2}, Lblo;->a(Ljava/lang/String;Ljava/lang/String;)Z

    .line 165
    .line 166
    .line 167
    move-result v2

    .line 168
    if-nez v2, :cond_2

    .line 169
    .line 170
    :cond_1
    new-instance v0, Landroid/content/Intent;

    .line 171
    .line 172
    invoke-direct {v0, v4}, Landroid/content/Intent;-><init>(Ljava/lang/String;)V

    .line 173
    .line 174
    .line 175
    goto :goto_0

    .line 176
    :cond_2
    iget-object v0, v0, Ljxh;->a:Ljava/lang/Object;

    .line 177
    .line 178
    new-instance v2, Landroid/content/Intent;

    .line 179
    .line 180
    const-string v3, "android.settings.HARD_KEYBOARD_LAYOUT_PICKER_SETTINGS"

    .line 181
    .line 182
    invoke-direct {v2, v3}, Landroid/content/Intent;-><init>(Ljava/lang/String;)V

    .line 183
    .line 184
    .line 185
    const/high16 v3, 0x40000000    # 2.0f

    .line 186
    .line 187
    invoke-virtual {v2, v3}, Landroid/content/Intent;->addFlags(I)Landroid/content/Intent;

    .line 188
    .line 189
    .line 190
    const-string v3, "input_device"

    .line 191
    .line 192
    invoke-virtual {v2, v3, v0}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Landroid/os/Parcelable;)Landroid/content/Intent;

    .line 193
    .line 194
    .line 195
    iget-object v0, v1, Lkqa;->a:Landroid/content/Context;

    .line 196
    .line 197
    invoke-static {v0, v2}, Lpna;->c(Landroid/content/Context;Landroid/content/Intent;)Z

    .line 198
    .line 199
    .line 200
    move-result v0

    .line 201
    if-nez v0, :cond_3

    .line 202
    .line 203
    new-instance v0, Landroid/content/Intent;

    .line 204
    .line 205
    invoke-direct {v0, v4}, Landroid/content/Intent;-><init>(Ljava/lang/String;)V

    .line 206
    .line 207
    .line 208
    goto :goto_0

    .line 209
    :cond_3
    move-object v0, v2

    .line 210
    :goto_0
    const/high16 v2, 0x10000000

    .line 211
    .line 212
    invoke-virtual {v0, v2}, Landroid/content/Intent;->addFlags(I)Landroid/content/Intent;

    .line 213
    .line 214
    .line 215
    iget-object v1, v1, Lkqa;->a:Landroid/content/Context;

    .line 216
    .line 217
    invoke-virtual {v1, v0}, Landroid/content/Context;->startActivity(Landroid/content/Intent;)V

    .line 218
    .line 219
    .line 220
    return-void

    .line 221
    :pswitch_4
    iget-object v1, v0, Ljxh;->b:Ljava/lang/Object;

    .line 222
    .line 223
    check-cast v1, Lkpz;

    .line 224
    .line 225
    iget-object v2, v1, Lkpz;->h:Lskw;

    .line 226
    .line 227
    if-nez v2, :cond_4

    .line 228
    .line 229
    sget-object v0, Lkpz;->a:Lxhg;

    .line 230
    .line 231
    sget-object v1, Lood;->a:Lood;

    .line 232
    .line 233
    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 234
    .line 235
    .line 236
    move-result-object v0

    .line 237
    const/16 v1, 0x19b

    .line 238
    .line 239
    const-string v2, "VkPkMismatchExtension.java"

    .line 240
    .line 241
    const-string v3, "com/google/android/apps/inputmethod/libs/vkpkmismatch/VkPkMismatchExtension"

    .line 242
    .line 243
    const-string v4, "updateMismatchShownPreferences"

    .line 244
    .line 245
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 246
    .line 247
    .line 248
    move-result-object v0

    .line 249
    check-cast v0, Lxhd;

    .line 250
    .line 251
    const-string v1, "updateMismatchShownPreferences() called before vkLanguageTagForPreference is initialized"

    .line 252
    .line 253
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 254
    .line 255
    .line 256
    return-void

    .line 257
    :cond_4
    iget-object v2, v1, Lkpz;->c:Lqzm;

    .line 258
    .line 259
    const-string v3, "vk_pk_mismatch_tooltip_shown"

    .line 260
    .line 261
    invoke-virtual {v2, v3}, Lqzm;->P(Ljava/lang/String;)Ljava/util/Set;

    .line 262
    .line 263
    .line 264
    move-result-object v4

    .line 265
    if-nez v4, :cond_5

    .line 266
    .line 267
    sget-object v4, Lxej;->a:Lxej;

    .line 268
    .line 269
    :cond_5
    iget-object v0, v0, Ljxh;->a:Ljava/lang/Object;

    .line 270
    .line 271
    new-instance v5, Lxad;

    .line 272
    .line 273
    invoke-direct {v5}, Lxad;-><init>()V

    .line 274
    .line 275
    .line 276
    invoke-virtual {v5, v4}, Lxad;->j(Ljava/lang/Iterable;)V

    .line 277
    .line 278
    .line 279
    iget-object v4, v1, Lkpz;->h:Lskw;

    .line 280
    .line 281
    iget-object v1, v1, Lkpz;->i:Ljava/lang/String;

    .line 282
    .line 283
    check-cast v0, Landroid/view/InputDevice;

    .line 284
    .line 285
    invoke-static {v0, v4, v1}, Lkpz;->e(Landroid/view/InputDevice;Lskw;Ljava/lang/String;)Ljava/lang/String;

    .line 286
    .line 287
    .line 288
    move-result-object v0

    .line 289
    invoke-virtual {v5, v0}, Lxad;->h(Ljava/lang/Object;)V

    .line 290
    .line 291
    .line 292
    invoke-virtual {v5}, Lxad;->g()Lxaf;

    .line 293
    .line 294
    .line 295
    move-result-object v0

    .line 296
    invoke-virtual {v2, v3, v0}, Lcgm;->j(Ljava/lang/String;Ljava/util/Set;)V

    .line 297
    .line 298
    .line 299
    return-void

    .line 300
    :pswitch_5
    iget-object v1, v0, Ljxh;->a:Ljava/lang/Object;

    .line 301
    .line 302
    check-cast v1, Landroid/content/Context;

    .line 303
    .line 304
    invoke-static {v1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 305
    .line 306
    .line 307
    move-result-object v1

    .line 308
    const-string v2, "pref_voice_minimize_click_count"

    .line 309
    .line 310
    invoke-virtual {v1, v2, v3}, Lcgm;->b(Ljava/lang/String;I)I

    .line 311
    .line 312
    .line 313
    move-result v3

    .line 314
    add-int/2addr v3, v4

    .line 315
    invoke-virtual {v1, v2, v3}, Lcgm;->g(Ljava/lang/String;I)V

    .line 316
    .line 317
    .line 318
    iget-object v0, v0, Ljxh;->b:Ljava/lang/Object;

    .line 319
    .line 320
    check-cast v0, Lrrg;

    .line 321
    .line 322
    const-wide/16 v1, 0x2710

    .line 323
    .line 324
    invoke-virtual {v0, v1, v2}, Lrrg;->t(J)V

    .line 325
    .line 326
    .line 327
    sget-object v1, Lnqi;->b:Lnqi;

    .line 328
    .line 329
    iget-object v0, v0, Lrrg;->b:Ljava/lang/Object;

    .line 330
    .line 331
    check-cast v0, Lpgl;

    .line 332
    .line 333
    invoke-virtual {v0, v1}, Lpgl;->h(Ljava/util/concurrent/Executor;)V

    .line 334
    .line 335
    .line 336
    return-void

    .line 337
    :pswitch_6
    sget-object v1, Lkmb;->l:Lxhg;

    .line 338
    .line 339
    iget-object v1, v0, Ljxh;->b:Ljava/lang/Object;

    .line 340
    .line 341
    iget-object v0, v0, Ljxh;->a:Ljava/lang/Object;

    .line 342
    .line 343
    check-cast v1, Ljava/lang/String;

    .line 344
    .line 345
    invoke-interface {v0, v1}, Lkkt;->a(Ljava/lang/String;)V

    .line 346
    .line 347
    .line 348
    return-void

    .line 349
    :pswitch_7
    sget-object v1, Lcom/google/android/apps/inputmethod/libs/translate/SystemTranslateProvider;->a:Lxhg;

    .line 350
    .line 351
    iget-object v1, v0, Ljxh;->b:Ljava/lang/Object;

    .line 352
    .line 353
    iget-object v0, v0, Ljxh;->a:Ljava/lang/Object;

    .line 354
    .line 355
    check-cast v1, Lacnx;

    .line 356
    .line 357
    invoke-interface {v0, v1}, Lkkp;->a(Lacnx;)V

    .line 358
    .line 359
    .line 360
    return-void

    .line 361
    :pswitch_8
    iget-object v1, v0, Ljxh;->b:Ljava/lang/Object;

    .line 362
    .line 363
    check-cast v1, Lkku;

    .line 364
    .line 365
    invoke-virtual {v1}, Lkku;->d()V

    .line 366
    .line 367
    .line 368
    iget-object v0, v0, Ljxh;->a:Ljava/lang/Object;

    .line 369
    .line 370
    check-cast v0, Lkks;

    .line 371
    .line 372
    iget-object v0, v0, Lkks;->d:Ljava/lang/String;

    .line 373
    .line 374
    invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 375
    .line 376
    .line 377
    move-result v2

    .line 378
    if-nez v2, :cond_14

    .line 379
    .line 380
    iget-object v1, v1, Lkku;->a:Lkkt;

    .line 381
    .line 382
    invoke-interface {v1, v0}, Lkkt;->a(Ljava/lang/String;)V

    .line 383
    .line 384
    .line 385
    return-void

    .line 386
    :pswitch_9
    sget-object v1, Lkkj;->a:Lxhg;

    .line 387
    .line 388
    iget-object v1, v0, Ljxh;->a:Ljava/lang/Object;

    .line 389
    .line 390
    :try_start_0
    check-cast v1, Livl;

    .line 391
    .line 392
    invoke-virtual {v1}, Livl;->close()V
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0

    .line 393
    .line 394
    .line 395
    :catch_0
    iget-object v0, v0, Ljxh;->b:Ljava/lang/Object;

    .line 396
    .line 397
    invoke-interface {v0}, Lycf;->shutdown()V

    .line 398
    .line 399
    .line 400
    return-void

    .line 401
    :pswitch_a
    iget-object v1, v0, Ljxh;->b:Ljava/lang/Object;

    .line 402
    .line 403
    iget-object v0, v0, Ljxh;->a:Ljava/lang/Object;

    .line 404
    .line 405
    check-cast v0, Lkhw;

    .line 406
    .line 407
    check-cast v1, Lrwy;

    .line 408
    .line 409
    invoke-virtual {v0, v1}, Lkhw;->d(Lrwy;)V

    .line 410
    .line 411
    .line 412
    return-void

    .line 413
    :pswitch_b
    iget-object v1, v0, Ljxh;->a:Ljava/lang/Object;

    .line 414
    .line 415
    check-cast v1, Lkgo;

    .line 416
    .line 417
    iget-object v1, v1, Lkgo;->j:Ljava/util/Set;

    .line 418
    .line 419
    invoke-static {v1}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 420
    .line 421
    .line 422
    move-result-object v1

    .line 423
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 424
    .line 425
    .line 426
    move-result v2

    .line 427
    :goto_1
    if-ge v3, v2, :cond_14

    .line 428
    .line 429
    iget-object v4, v0, Ljxh;->b:Ljava/lang/Object;

    .line 430
    .line 431
    invoke-interface {v1, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 432
    .line 433
    .line 434
    move-result-object v5

    .line 435
    check-cast v5, Lkgh;

    .line 436
    .line 437
    check-cast v4, Lrwy;

    .line 438
    .line 439
    invoke-interface {v5, v4}, Lkgh;->a(Lrwy;)V

    .line 440
    .line 441
    .line 442
    add-int/lit8 v3, v3, 0x1

    .line 443
    .line 444
    goto :goto_1

    .line 445
    :pswitch_c
    iget-object v1, v0, Ljxh;->a:Ljava/lang/Object;

    .line 446
    .line 447
    check-cast v1, Ljap;

    .line 448
    .line 449
    iget-object v1, v1, Ljap;->a:Ljava/lang/Object;

    .line 450
    .line 451
    check-cast v1, Lkfw;

    .line 452
    .line 453
    iget-object v1, v1, Lkfw;->a:Lcom/google/android/apps/inputmethod/libs/theme/builder/ThemeBuilderActivity;

    .line 454
    .line 455
    iget-object v0, v0, Ljxh;->b:Ljava/lang/Object;

    .line 456
    .line 457
    check-cast v0, Ljava/io/File;

    .line 458
    .line 459
    invoke-virtual {v1, v0}, Lcom/google/android/apps/inputmethod/libs/theme/builder/ThemeBuilderActivity;->G(Ljava/io/File;)V

    .line 460
    .line 461
    .line 462
    return-void

    .line 463
    :pswitch_d
    iget-object v1, v0, Ljxh;->a:Ljava/lang/Object;

    .line 464
    .line 465
    check-cast v1, Lkfr;

    .line 466
    .line 467
    iget-object v2, v1, Lkfr;->a:Ljava/lang/CharSequence;

    .line 468
    .line 469
    iget-object v0, v0, Ljxh;->b:Ljava/lang/Object;

    .line 470
    .line 471
    invoke-interface {v2}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 472
    .line 473
    .line 474
    move-result-object v2

    .line 475
    check-cast v0, Lkfs;

    .line 476
    .line 477
    iget-object v5, v0, Lkfs;->c:Landroid/widget/TextView;

    .line 478
    .line 479
    if-eqz v5, :cond_14

    .line 480
    .line 481
    invoke-static {v2}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 482
    .line 483
    .line 484
    move-result v5

    .line 485
    const-string v6, ""

    .line 486
    .line 487
    if-eqz v5, :cond_6

    .line 488
    .line 489
    iget-object v1, v0, Lkfs;->c:Landroid/widget/TextView;

    .line 490
    .line 491
    iget-boolean v0, v0, Lkfs;->d:Z

    .line 492
    .line 493
    invoke-static {v1, v6, v0}, Lkfs;->t(Landroid/widget/TextView;Ljava/lang/CharSequence;Z)V

    .line 494
    .line 495
    .line 496
    return-void

    .line 497
    :cond_6
    iget v1, v1, Lkfr;->b:I

    .line 498
    .line 499
    iget-object v5, v0, Lkfs;->c:Landroid/widget/TextView;

    .line 500
    .line 501
    invoke-virtual {v5}, Landroid/widget/TextView;->getWidth()I

    .line 502
    .line 503
    .line 504
    move-result v5

    .line 505
    iget-object v7, v0, Lkfs;->c:Landroid/widget/TextView;

    .line 506
    .line 507
    invoke-virtual {v7}, Landroid/widget/TextView;->getPaint()Landroid/text/TextPaint;

    .line 508
    .line 509
    .line 510
    move-result-object v7

    .line 511
    const-string v8, "..."

    .line 512
    .line 513
    invoke-virtual {v7, v8}, Landroid/text/TextPaint;->measureText(Ljava/lang/String;)F

    .line 514
    .line 515
    .line 516
    move-result v9

    .line 517
    invoke-virtual {v2}, Ljava/lang/String;->length()I

    .line 518
    .line 519
    .line 520
    move-result v10

    .line 521
    add-int/lit8 v10, v10, -0x1

    .line 522
    .line 523
    invoke-static {v3, v10}, Ljava/lang/Math;->max(II)I

    .line 524
    .line 525
    .line 526
    move-result v10

    .line 527
    add-int/lit8 v1, v1, -0x1

    .line 528
    .line 529
    invoke-static {v1, v3, v10}, Lbou;->r(III)I

    .line 530
    .line 531
    .line 532
    move-result v1

    .line 533
    invoke-static {v7, v2, v1}, Lkfs;->b(Landroid/text/TextPaint;Ljava/lang/String;I)F

    .line 534
    .line 535
    .line 536
    move-result v10

    .line 537
    int-to-float v5, v5

    .line 538
    add-float/2addr v9, v9

    .line 539
    move v11, v10

    .line 540
    move v10, v1

    .line 541
    :goto_2
    sub-float v12, v5, v9

    .line 542
    .line 543
    cmpg-float v13, v11, v12

    .line 544
    .line 545
    if-gez v13, :cond_e

    .line 546
    .line 547
    if-lez v1, :cond_7

    .line 548
    .line 549
    move v13, v4

    .line 550
    goto :goto_3

    .line 551
    :cond_7
    move v13, v3

    .line 552
    :goto_3
    invoke-virtual {v2}, Ljava/lang/String;->length()I

    .line 553
    .line 554
    .line 555
    move-result v14

    .line 556
    add-int/lit8 v14, v14, -0x1

    .line 557
    .line 558
    if-ge v10, v14, :cond_8

    .line 559
    .line 560
    move v14, v4

    .line 561
    goto :goto_4

    .line 562
    :cond_8
    move v14, v3

    .line 563
    :goto_4
    if-nez v13, :cond_9

    .line 564
    .line 565
    if-eqz v14, :cond_e

    .line 566
    .line 567
    move v14, v4

    .line 568
    :cond_9
    if-eqz v13, :cond_d

    .line 569
    .line 570
    if-eqz v14, :cond_c

    .line 571
    .line 572
    add-int/lit8 v13, v10, 0x1

    .line 573
    .line 574
    add-int/lit8 v14, v1, -0x1

    .line 575
    .line 576
    invoke-static {v7, v2, v14}, Lkfs;->b(Landroid/text/TextPaint;Ljava/lang/String;I)F

    .line 577
    .line 578
    .line 579
    move-result v15

    .line 580
    invoke-static {v7, v2, v13}, Lkfs;->b(Landroid/text/TextPaint;Ljava/lang/String;I)F

    .line 581
    .line 582
    .line 583
    move-result v16

    .line 584
    add-float v17, v11, v15

    .line 585
    .line 586
    add-float v18, v17, v16

    .line 587
    .line 588
    cmpg-float v18, v18, v12

    .line 589
    .line 590
    if-gez v18, :cond_a

    .line 591
    .line 592
    add-float v15, v15, v16

    .line 593
    .line 594
    add-float/2addr v11, v15

    .line 595
    move v10, v13

    .line 596
    move v1, v14

    .line 597
    goto :goto_6

    .line 598
    :cond_a
    cmpg-float v15, v17, v12

    .line 599
    .line 600
    if-gez v15, :cond_b

    .line 601
    .line 602
    move v1, v14

    .line 603
    move/from16 v11, v17

    .line 604
    .line 605
    goto :goto_6

    .line 606
    :cond_b
    add-float v11, v11, v16

    .line 607
    .line 608
    cmpg-float v12, v11, v12

    .line 609
    .line 610
    if-gez v12, :cond_e

    .line 611
    .line 612
    goto :goto_5

    .line 613
    :cond_c
    add-int/lit8 v13, v1, -0x1

    .line 614
    .line 615
    invoke-static {v7, v2, v13}, Lkfs;->b(Landroid/text/TextPaint;Ljava/lang/String;I)F

    .line 616
    .line 617
    .line 618
    move-result v14

    .line 619
    add-float/2addr v14, v11

    .line 620
    cmpg-float v12, v14, v12

    .line 621
    .line 622
    if-gez v12, :cond_e

    .line 623
    .line 624
    invoke-static {v7, v2, v13}, Lkfs;->b(Landroid/text/TextPaint;Ljava/lang/String;I)F

    .line 625
    .line 626
    .line 627
    move-result v1

    .line 628
    add-float/2addr v11, v1

    .line 629
    move v1, v13

    .line 630
    goto :goto_6

    .line 631
    :cond_d
    add-int/lit8 v13, v10, 0x1

    .line 632
    .line 633
    invoke-static {v7, v2, v13}, Lkfs;->b(Landroid/text/TextPaint;Ljava/lang/String;I)F

    .line 634
    .line 635
    .line 636
    move-result v14

    .line 637
    add-float/2addr v14, v11

    .line 638
    cmpg-float v12, v14, v12

    .line 639
    .line 640
    if-gez v12, :cond_e

    .line 641
    .line 642
    invoke-static {v7, v2, v13}, Lkfs;->b(Landroid/text/TextPaint;Ljava/lang/String;I)F

    .line 643
    .line 644
    .line 645
    move-result v10

    .line 646
    add-float/2addr v11, v10

    .line 647
    :goto_5
    move v10, v13

    .line 648
    :goto_6
    goto :goto_2

    .line 649
    :cond_e
    add-int/lit8 v4, v10, 0x1

    .line 650
    .line 651
    invoke-virtual {v2}, Ljava/lang/String;->length()I

    .line 652
    .line 653
    .line 654
    move-result v5

    .line 655
    add-int/lit8 v5, v5, -0x1

    .line 656
    .line 657
    invoke-virtual {v2}, Ljava/lang/String;->length()I

    .line 658
    .line 659
    .line 660
    move-result v7

    .line 661
    invoke-static {v1, v3, v7}, Lbou;->r(III)I

    .line 662
    .line 663
    .line 664
    move-result v3

    .line 665
    invoke-virtual {v2}, Ljava/lang/String;->length()I

    .line 666
    .line 667
    .line 668
    move-result v7

    .line 669
    invoke-static {v4, v3, v7}, Lbou;->r(III)I

    .line 670
    .line 671
    .line 672
    move-result v4

    .line 673
    invoke-virtual {v2, v3, v4}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 674
    .line 675
    .line 676
    move-result-object v2

    .line 677
    new-instance v3, Ljava/lang/StringBuilder;

    .line 678
    .line 679
    if-lez v1, :cond_f

    .line 680
    .line 681
    move-object v1, v8

    .line 682
    goto :goto_7

    .line 683
    :cond_f
    move-object v1, v6

    .line 684
    :goto_7
    invoke-direct {v3, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 685
    .line 686
    .line 687
    invoke-virtual {v3, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 688
    .line 689
    .line 690
    if-ge v10, v5, :cond_10

    .line 691
    .line 692
    move-object v6, v8

    .line 693
    :cond_10
    invoke-virtual {v3, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 694
    .line 695
    .line 696
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 697
    .line 698
    .line 699
    move-result-object v1

    .line 700
    iget-object v2, v0, Lkfs;->c:Landroid/widget/TextView;

    .line 701
    .line 702
    iget-boolean v0, v0, Lkfs;->d:Z

    .line 703
    .line 704
    invoke-static {v2, v1, v0}, Lkfs;->t(Landroid/widget/TextView;Ljava/lang/CharSequence;Z)V

    .line 705
    .line 706
    .line 707
    return-void

    .line 708
    :pswitch_e
    iget-object v1, v0, Ljxh;->a:Ljava/lang/Object;

    .line 709
    .line 710
    check-cast v1, Lkcx;

    .line 711
    .line 712
    iget-boolean v2, v1, Lkcx;->h:Z

    .line 713
    .line 714
    if-nez v2, :cond_14

    .line 715
    .line 716
    iget-object v0, v0, Ljxh;->b:Ljava/lang/Object;

    .line 717
    .line 718
    iget-object v2, v1, Lkcx;->c:Lkbl;

    .line 719
    .line 720
    check-cast v0, Lwyx;

    .line 721
    .line 722
    invoke-virtual {v1, v2, v0}, Lkcx;->a(Lkbl;Lwyx;)V

    .line 723
    .line 724
    .line 725
    return-void

    .line 726
    :pswitch_f
    iget-object v1, v0, Ljxh;->b:Ljava/lang/Object;

    .line 727
    .line 728
    check-cast v1, Lkcw;

    .line 729
    .line 730
    iget-boolean v2, v1, Lkcw;->f:Z

    .line 731
    .line 732
    if-nez v2, :cond_14

    .line 733
    .line 734
    iget-object v0, v0, Ljxh;->a:Ljava/lang/Object;

    .line 735
    .line 736
    sget-object v2, Lxed;->a:Lwyx;

    .line 737
    .line 738
    invoke-virtual {v1, v0, v2}, Lkcw;->a(Lkbl;Lwyx;)V

    .line 739
    .line 740
    .line 741
    return-void

    .line 742
    :pswitch_10
    iget-object v1, v0, Ljxh;->b:Ljava/lang/Object;

    .line 743
    .line 744
    check-cast v1, Lkcv;

    .line 745
    .line 746
    iget-boolean v2, v1, Lkcv;->g:Z

    .line 747
    .line 748
    if-nez v2, :cond_14

    .line 749
    .line 750
    iget-object v0, v0, Ljxh;->a:Ljava/lang/Object;

    .line 751
    .line 752
    sget-object v2, Lxed;->a:Lwyx;

    .line 753
    .line 754
    invoke-virtual {v1, v0, v2}, Lkcv;->a(Lkbl;Lwyx;)V

    .line 755
    .line 756
    .line 757
    return-void

    .line 758
    :pswitch_11
    iget-object v1, v0, Ljxh;->b:Ljava/lang/Object;

    .line 759
    .line 760
    check-cast v1, Lkaa;

    .line 761
    .line 762
    iget-object v2, v1, Lkaa;->c:Ljzr;

    .line 763
    .line 764
    iget-object v2, v2, Ljzr;->a:Ljava/util/List;

    .line 765
    .line 766
    invoke-static {v2}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 767
    .line 768
    .line 769
    move-result-object v2

    .line 770
    invoke-interface {v2}, Ljava/util/List;->size()I

    .line 771
    .line 772
    .line 773
    move-result v4

    .line 774
    move v5, v3

    .line 775
    :goto_8
    if-ge v5, v4, :cond_13

    .line 776
    .line 777
    iget-object v6, v0, Ljxh;->a:Ljava/lang/Object;

    .line 778
    .line 779
    invoke-interface {v2, v5}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 780
    .line 781
    .line 782
    move-result-object v7

    .line 783
    move-object v9, v7

    .line 784
    check-cast v9, Landroid/view/View;

    .line 785
    .line 786
    check-cast v6, Lnyp;

    .line 787
    .line 788
    iget-object v7, v6, Lnyp;->b:Ljava/lang/Object;

    .line 789
    .line 790
    const v8, 0x7f0e00a9

    .line 791
    .line 792
    .line 793
    invoke-interface {v7, v8}, Lqxf;->c(I)Landroid/view/View;

    .line 794
    .line 795
    .line 796
    move-result-object v8

    .line 797
    invoke-virtual {v8}, Landroid/view/View;->getBackground()Landroid/graphics/drawable/Drawable;

    .line 798
    .line 799
    .line 800
    move-result-object v11

    .line 801
    invoke-virtual {v9}, Landroid/view/View;->getBackground()Landroid/graphics/drawable/Drawable;

    .line 802
    .line 803
    .line 804
    move-result-object v10

    .line 805
    const-class v12, Landroid/graphics/drawable/GradientDrawable;

    .line 806
    .line 807
    invoke-static {v10, v12}, Lnrp;->g(Landroid/graphics/drawable/Drawable;Ljava/lang/Class;)Landroid/graphics/drawable/Drawable;

    .line 808
    .line 809
    .line 810
    move-result-object v13

    .line 811
    check-cast v13, Landroid/graphics/drawable/GradientDrawable;

    .line 812
    .line 813
    const/4 v14, 0x0

    .line 814
    if-eqz v13, :cond_11

    .line 815
    .line 816
    invoke-static {v13}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/graphics/drawable/GradientDrawable;)F

    .line 817
    .line 818
    .line 819
    move-result v13

    .line 820
    goto :goto_9

    .line 821
    :cond_11
    move v13, v14

    .line 822
    :goto_9
    cmpl-float v14, v13, v14

    .line 823
    .line 824
    if-lez v14, :cond_12

    .line 825
    .line 826
    invoke-static {v11, v12}, Lnrp;->g(Landroid/graphics/drawable/Drawable;Ljava/lang/Class;)Landroid/graphics/drawable/Drawable;

    .line 827
    .line 828
    .line 829
    move-result-object v12

    .line 830
    check-cast v12, Landroid/graphics/drawable/GradientDrawable;

    .line 831
    .line 832
    if-eqz v12, :cond_12

    .line 833
    .line 834
    invoke-virtual {v12, v13}, Landroid/graphics/drawable/GradientDrawable;->setCornerRadius(F)V

    .line 835
    .line 836
    .line 837
    :cond_12
    new-instance v12, Landroid/graphics/Rect;

    .line 838
    .line 839
    invoke-direct {v12}, Landroid/graphics/Rect;-><init>()V

    .line 840
    .line 841
    .line 842
    invoke-virtual {v10, v12}, Landroid/graphics/drawable/Drawable;->getPadding(Landroid/graphics/Rect;)Z

    .line 843
    .line 844
    .line 845
    new-instance v10, Landroid/graphics/drawable/InsetDrawable;

    .line 846
    .line 847
    iget v13, v12, Landroid/graphics/Rect;->left:I

    .line 848
    .line 849
    move v14, v13

    .line 850
    iget v13, v12, Landroid/graphics/Rect;->top:I

    .line 851
    .line 852
    move v15, v14

    .line 853
    iget v14, v12, Landroid/graphics/Rect;->right:I

    .line 854
    .line 855
    iget v12, v12, Landroid/graphics/Rect;->bottom:I

    .line 856
    .line 857
    move/from16 v19, v15

    .line 858
    .line 859
    move v15, v12

    .line 860
    move/from16 v12, v19

    .line 861
    .line 862
    invoke-direct/range {v10 .. v15}, Landroid/graphics/drawable/InsetDrawable;-><init>(Landroid/graphics/drawable/Drawable;IIII)V

    .line 863
    .line 864
    .line 865
    invoke-virtual {v8, v10}, Landroid/view/View;->setBackground(Landroid/graphics/drawable/Drawable;)V

    .line 866
    .line 867
    .line 868
    iget-object v6, v6, Lnyp;->a:Ljava/lang/Object;

    .line 869
    .line 870
    invoke-interface {v6, v8}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 871
    .line 872
    .line 873
    const/4 v12, 0x0

    .line 874
    const/4 v13, 0x0

    .line 875
    const/16 v10, 0x266

    .line 876
    .line 877
    const/4 v11, 0x0

    .line 878
    invoke-static/range {v7 .. v13}, Lrfl;->i(Lqxf;Landroid/view/View;Landroid/view/View;IIILandroid/animation/Animator;)V

    .line 879
    .line 880
    .line 881
    add-int/lit8 v5, v5, 0x1

    .line 882
    .line 883
    goto :goto_8

    .line 884
    :cond_13
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 885
    .line 886
    .line 887
    move-result-object v0

    .line 888
    invoke-virtual {v0}, Lj$/time/Instant;->toEpochMilli()J

    .line 889
    .line 890
    .line 891
    move-result-wide v4

    .line 892
    iput-wide v4, v1, Lkaa;->e:J

    .line 893
    .line 894
    iget-object v0, v1, Lkaa;->d:Lqhw;

    .line 895
    .line 896
    sget-object v1, Ljzw;->a:Ljzw;

    .line 897
    .line 898
    new-array v2, v3, [Ljava/lang/Object;

    .line 899
    .line 900
    invoke-interface {v0, v1, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 901
    .line 902
    .line 903
    goto :goto_a

    .line 904
    :pswitch_12
    iget-object v1, v0, Ljxh;->b:Ljava/lang/Object;

    .line 905
    .line 906
    iget-object v0, v0, Ljxh;->a:Ljava/lang/Object;

    .line 907
    .line 908
    invoke-interface {v0, v1}, Lybn;->b(Ljava/lang/Object;)V

    .line 909
    .line 910
    .line 911
    goto :goto_a

    .line 912
    :pswitch_13
    iget-object v1, v0, Ljxh;->b:Ljava/lang/Object;

    .line 913
    .line 914
    iget-object v0, v0, Ljxh;->a:Ljava/lang/Object;

    .line 915
    .line 916
    check-cast v1, Ljava/lang/Throwable;

    .line 917
    .line 918
    invoke-interface {v0, v1}, Lybn;->a(Ljava/lang/Throwable;)V

    .line 919
    .line 920
    .line 921
    :cond_14
    :goto_a
    return-void

    .line 922
    nop

    .line 923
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
