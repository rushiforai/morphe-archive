.class public final Lga;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/view/View$OnClickListener;


# instance fields
.field private final synthetic $cid:I

.field final synthetic a:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Lga;->$cid:I

    .line 2
    .line 3
    iput-object p1, p0, Lga;->a:Ljava/lang/Object;

    .line 4
    .line 5
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;I[B)V
    .locals 0

    .line 9
    iput p2, p0, Lga;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lga;->a:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final onClick(Landroid/view/View;)V
    .locals 9

    .line 1
    iget v0, p0, Lga;->$cid:I

    .line 2
    .line 3
    const-string v1, "signboard_move_ap_prompt"

    .line 4
    .line 5
    const-string v2, "signboard_prompted"

    .line 6
    .line 7
    const-string v3, "signboard_auto_show_prompt"

    .line 8
    .line 9
    const/4 v4, -0x1

    .line 10
    const/4 v5, 0x0

    .line 11
    const-string v6, "auto_show_signboard"

    .line 12
    .line 13
    const/4 v7, 0x0

    .line 14
    const/4 v8, 0x1

    .line 15
    packed-switch v0, :pswitch_data_0

    .line 16
    .line 17
    .line 18
    iget-object p0, p0, Lga;->a:Ljava/lang/Object;

    .line 19
    .line 20
    check-cast p0, Lffv;

    .line 21
    .line 22
    invoke-virtual {p0, v7}, Lffv;->b(Z)V

    .line 23
    .line 24
    .line 25
    return-void

    .line 26
    :pswitch_0
    iget-object p0, p0, Lga;->a:Ljava/lang/Object;

    .line 27
    .line 28
    check-cast p0, Lfdy;

    .line 29
    .line 30
    iget-object p0, p0, Lfdy;->a:Ljava/lang/Object;

    .line 31
    .line 32
    move-object p1, p0

    .line 33
    check-cast p1, Lffr;

    .line 34
    .line 35
    iget-object p1, p1, Lffr;->M:Lsgf;

    .line 36
    .line 37
    invoke-virtual {p1, v6}, Lsgf;->c(Ljava/lang/String;)Lycb;

    .line 38
    .line 39
    .line 40
    check-cast p0, Lojv;

    .line 41
    .line 42
    invoke-virtual {p0}, Lojv;->af()Landroid/content/Context;

    .line 43
    .line 44
    .line 45
    move-result-object p0

    .line 46
    invoke-static {p0}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 47
    .line 48
    .line 49
    move-result-object p0

    .line 50
    invoke-virtual {p0, v6, v7}, Lcgm;->f(Ljava/lang/String;Z)V

    .line 51
    .line 52
    .line 53
    invoke-static {v3, v7, v8}, Loyh;->a(Ljava/lang/String;ZZ)V

    .line 54
    .line 55
    .line 56
    return-void

    .line 57
    :pswitch_1
    iget-object p0, p0, Lga;->a:Ljava/lang/Object;

    .line 58
    .line 59
    check-cast p0, Lfdy;

    .line 60
    .line 61
    iget-object p0, p0, Lfdy;->a:Ljava/lang/Object;

    .line 62
    .line 63
    move-object p1, p0

    .line 64
    check-cast p1, Lffr;

    .line 65
    .line 66
    iget-object p1, p1, Lffr;->M:Lsgf;

    .line 67
    .line 68
    invoke-virtual {p1, v6}, Lsgf;->c(Ljava/lang/String;)Lycb;

    .line 69
    .line 70
    .line 71
    check-cast p0, Lojv;

    .line 72
    .line 73
    invoke-virtual {p0}, Lojv;->af()Landroid/content/Context;

    .line 74
    .line 75
    .line 76
    move-result-object p0

    .line 77
    invoke-static {p0}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 78
    .line 79
    .line 80
    move-result-object p0

    .line 81
    invoke-virtual {p0, v6, v8}, Lcgm;->f(Ljava/lang/String;Z)V

    .line 82
    .line 83
    .line 84
    invoke-static {v3, v7, v8}, Loyh;->a(Ljava/lang/String;ZZ)V

    .line 85
    .line 86
    .line 87
    return-void

    .line 88
    :pswitch_2
    iget-object p0, p0, Lga;->a:Ljava/lang/Object;

    .line 89
    .line 90
    check-cast p0, Lffr;

    .line 91
    .line 92
    iget-object p1, p0, Lffr;->N:Lnrb;

    .line 93
    .line 94
    if-eqz p1, :cond_0

    .line 95
    .line 96
    invoke-virtual {p1}, Lnrb;->b()V

    .line 97
    .line 98
    .line 99
    iput-object v5, p0, Lffr;->N:Lnrb;

    .line 100
    .line 101
    :cond_0
    iget-object p0, p0, Lffr;->M:Lsgf;

    .line 102
    .line 103
    invoke-virtual {p0, v2}, Lsgf;->c(Ljava/lang/String;)Lycb;

    .line 104
    .line 105
    .line 106
    invoke-static {v1, v7, v8}, Loyh;->a(Ljava/lang/String;ZZ)V

    .line 107
    .line 108
    .line 109
    return-void

    .line 110
    :pswitch_3
    iget-object p0, p0, Lga;->a:Ljava/lang/Object;

    .line 111
    .line 112
    check-cast p0, Lffr;

    .line 113
    .line 114
    iget-object p1, p0, Lffr;->N:Lnrb;

    .line 115
    .line 116
    if-eqz p1, :cond_1

    .line 117
    .line 118
    invoke-virtual {p1}, Lnrb;->c()V

    .line 119
    .line 120
    .line 121
    iput-object v5, p0, Lffr;->N:Lnrb;

    .line 122
    .line 123
    :cond_1
    iget-object p0, p0, Lffr;->M:Lsgf;

    .line 124
    .line 125
    invoke-virtual {p0, v2}, Lsgf;->c(Ljava/lang/String;)Lycb;

    .line 126
    .line 127
    .line 128
    invoke-static {v1, v7, v8}, Loyh;->a(Ljava/lang/String;ZZ)V

    .line 129
    .line 130
    .line 131
    return-void

    .line 132
    :pswitch_4
    iget-object p0, p0, Lga;->a:Ljava/lang/Object;

    .line 133
    .line 134
    check-cast p0, Lfeo;

    .line 135
    .line 136
    iget-object p0, p0, Lfeo;->f:Ljava/lang/Runnable;

    .line 137
    .line 138
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 139
    .line 140
    .line 141
    return-void

    .line 142
    :pswitch_5
    iget-object p0, p0, Lga;->a:Ljava/lang/Object;

    .line 143
    .line 144
    check-cast p0, Lfeo;

    .line 145
    .line 146
    iget-object p0, p0, Lfeo;->f:Ljava/lang/Runnable;

    .line 147
    .line 148
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 149
    .line 150
    .line 151
    return-void

    .line 152
    :pswitch_6
    iget-object p0, p0, Lga;->a:Ljava/lang/Object;

    .line 153
    .line 154
    check-cast p0, Lfei;

    .line 155
    .line 156
    invoke-virtual {p0}, Lfei;->a()V

    .line 157
    .line 158
    .line 159
    return-void

    .line 160
    :pswitch_7
    iget-object p0, p0, Lga;->a:Ljava/lang/Object;

    .line 161
    .line 162
    check-cast p0, Lfei;

    .line 163
    .line 164
    invoke-virtual {p0}, Lfei;->a()V

    .line 165
    .line 166
    .line 167
    return-void

    .line 168
    :pswitch_8
    iget-object p0, p0, Lga;->a:Ljava/lang/Object;

    .line 169
    .line 170
    invoke-static {}, Lnrp;->O()I

    .line 171
    .line 172
    .line 173
    move-result p1

    .line 174
    move-object v0, p0

    .line 175
    check-cast v0, Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;

    .line 176
    .line 177
    iget-object v1, v0, Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;->aq:Ljava/util/Set;

    .line 178
    .line 179
    invoke-interface {v1}, Ljava/util/Set;->size()I

    .line 180
    .line 181
    .line 182
    move-result v2

    .line 183
    if-lt v2, p1, :cond_2

    .line 184
    .line 185
    invoke-virtual {v0, p1}, Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;->aM(I)V

    .line 186
    .line 187
    .line 188
    return-void

    .line 189
    :cond_2
    check-cast p0, Lac;

    .line 190
    .line 191
    invoke-virtual {p0}, Lac;->F()Laz;

    .line 192
    .line 193
    .line 194
    move-result-object p1

    .line 195
    const-string v0, "AddVoiceCorrectionWord"

    .line 196
    .line 197
    invoke-virtual {p1, v0}, Laz;->e(Ljava/lang/String;)Lac;

    .line 198
    .line 199
    .line 200
    move-result-object p1

    .line 201
    if-nez p1, :cond_8

    .line 202
    .line 203
    sget p1, Lfbs;->am:I

    .line 204
    .line 205
    new-instance p1, Landroid/os/Bundle;

    .line 206
    .line 207
    invoke-direct {p1}, Landroid/os/Bundle;-><init>()V

    .line 208
    .line 209
    .line 210
    new-instance v2, Ljava/util/ArrayList;

    .line 211
    .line 212
    invoke-direct {v2, v1}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 213
    .line 214
    .line 215
    const-string v1, "existing_words"

    .line 216
    .line 217
    invoke-virtual {p1, v1, v2}, Landroid/os/Bundle;->putStringArrayList(Ljava/lang/String;Ljava/util/ArrayList;)V

    .line 218
    .line 219
    .line 220
    new-instance v1, Lfbs;

    .line 221
    .line 222
    invoke-direct {v1}, Lfbs;-><init>()V

    .line 223
    .line 224
    .line 225
    invoke-virtual {v1, p1}, Lac;->ag(Landroid/os/Bundle;)V

    .line 226
    .line 227
    .line 228
    invoke-virtual {p0}, Lac;->F()Laz;

    .line 229
    .line 230
    .line 231
    move-result-object p0

    .line 232
    invoke-virtual {v1, p0, v0}, Lq;->o(Laz;Ljava/lang/String;)V

    .line 233
    .line 234
    .line 235
    return-void

    .line 236
    :pswitch_9
    iget-object p0, p0, Lga;->a:Ljava/lang/Object;

    .line 237
    .line 238
    check-cast p0, Lq;

    .line 239
    .line 240
    invoke-virtual {p0, v7, v7}, Lq;->p(ZZ)V

    .line 241
    .line 242
    .line 243
    return-void

    .line 244
    :pswitch_a
    iget-object p0, p0, Lga;->a:Ljava/lang/Object;

    .line 245
    .line 246
    check-cast p0, Lfbs;

    .line 247
    .line 248
    invoke-virtual {p0, v4}, Lfbs;->aD(I)V

    .line 249
    .line 250
    .line 251
    return-void

    .line 252
    :pswitch_b
    iget-object p0, p0, Lga;->a:Ljava/lang/Object;

    .line 253
    .line 254
    check-cast p0, Lfbs;

    .line 255
    .line 256
    invoke-virtual {p0, v4}, Lfbs;->aD(I)V

    .line 257
    .line 258
    .line 259
    return-void

    .line 260
    :pswitch_c
    iget-object p0, p0, Lga;->a:Ljava/lang/Object;

    .line 261
    .line 262
    move-object p1, p0

    .line 263
    check-cast p1, Lcom/android/settingslib/widget/TwoTargetSwitchPreference;

    .line 264
    .line 265
    iget-object v0, p1, Lcom/android/settingslib/widget/TwoTargetSwitchPreference;->a:Landroid/widget/CompoundButton;

    .line 266
    .line 267
    if-eqz v0, :cond_3

    .line 268
    .line 269
    invoke-virtual {v0}, Landroid/widget/CompoundButton;->isEnabled()Z

    .line 270
    .line 271
    .line 272
    move-result v0

    .line 273
    if-eqz v0, :cond_8

    .line 274
    .line 275
    :cond_3
    iget-boolean v0, p1, Lcom/android/settingslib/widget/TwoTargetSwitchPreference;->b:Z

    .line 276
    .line 277
    xor-int/2addr v0, v8

    .line 278
    invoke-static {v0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 279
    .line 280
    .line 281
    move-result-object v1

    .line 282
    check-cast p0, Landroidx/preference/Preference;

    .line 283
    .line 284
    invoke-virtual {p0, v1}, Landroidx/preference/Preference;->Z(Ljava/lang/Object;)Z

    .line 285
    .line 286
    .line 287
    move-result v1

    .line 288
    if-eqz v1, :cond_8

    .line 289
    .line 290
    invoke-virtual {p1, v0}, Lcom/android/settingslib/widget/TwoTargetSwitchPreference;->o(Z)V

    .line 291
    .line 292
    .line 293
    invoke-virtual {p0, v0}, Landroidx/preference/Preference;->ad(Z)Z

    .line 294
    .line 295
    .line 296
    return-void

    .line 297
    :pswitch_d
    iget-object p0, p0, Lga;->a:Ljava/lang/Object;

    .line 298
    .line 299
    move-object p1, p0

    .line 300
    check-cast p1, Lcom/android/settingslib/widget/SliderPreference;

    .line 301
    .line 302
    iget v0, p1, Lcom/android/settingslib/widget/SliderPreference;->b:I

    .line 303
    .line 304
    iget v1, p1, Lcom/android/settingslib/widget/SliderPreference;->d:I

    .line 305
    .line 306
    if-ge v0, v1, :cond_8

    .line 307
    .line 308
    iget v1, p1, Lcom/android/settingslib/widget/SliderPreference;->e:I

    .line 309
    .line 310
    add-int/2addr v0, v1

    .line 311
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 312
    .line 313
    .line 314
    move-result-object v1

    .line 315
    check-cast p0, Landroidx/preference/Preference;

    .line 316
    .line 317
    invoke-virtual {p0, v1}, Landroidx/preference/Preference;->Z(Ljava/lang/Object;)Z

    .line 318
    .line 319
    .line 320
    move-result p0

    .line 321
    if-eqz p0, :cond_8

    .line 322
    .line 323
    invoke-virtual {p1, v0}, Lcom/android/settingslib/widget/SliderPreference;->ao(I)V

    .line 324
    .line 325
    .line 326
    goto :goto_1

    .line 327
    :pswitch_e
    iget-object p0, p0, Lga;->a:Ljava/lang/Object;

    .line 328
    .line 329
    move-object p1, p0

    .line 330
    check-cast p1, Lcom/android/settingslib/widget/SliderPreference;

    .line 331
    .line 332
    iget v0, p1, Lcom/android/settingslib/widget/SliderPreference;->b:I

    .line 333
    .line 334
    iget v1, p1, Lcom/android/settingslib/widget/SliderPreference;->c:I

    .line 335
    .line 336
    if-le v0, v1, :cond_8

    .line 337
    .line 338
    iget v1, p1, Lcom/android/settingslib/widget/SliderPreference;->e:I

    .line 339
    .line 340
    sub-int/2addr v0, v1

    .line 341
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 342
    .line 343
    .line 344
    move-result-object v1

    .line 345
    check-cast p0, Landroidx/preference/Preference;

    .line 346
    .line 347
    invoke-virtual {p0, v1}, Landroidx/preference/Preference;->Z(Ljava/lang/Object;)Z

    .line 348
    .line 349
    .line 350
    move-result p0

    .line 351
    if-eqz p0, :cond_8

    .line 352
    .line 353
    invoke-virtual {p1, v0}, Lcom/android/settingslib/widget/SliderPreference;->ao(I)V

    .line 354
    .line 355
    .line 356
    goto :goto_1

    .line 357
    :pswitch_f
    iget-object p0, p0, Lga;->a:Ljava/lang/Object;

    .line 358
    .line 359
    check-cast p0, Lcom/android/settingslib/widget/CollapsableTextView;

    .line 360
    .line 361
    iget-boolean p1, p0, Lcom/android/settingslib/widget/CollapsableTextView;->b:Z

    .line 362
    .line 363
    xor-int/2addr p1, v8

    .line 364
    iput-boolean p1, p0, Lcom/android/settingslib/widget/CollapsableTextView;->b:Z

    .line 365
    .line 366
    invoke-virtual {p0}, Lcom/android/settingslib/widget/CollapsableTextView;->b()V

    .line 367
    .line 368
    .line 369
    goto :goto_1

    .line 370
    :pswitch_10
    iget-object p0, p0, Lga;->a:Ljava/lang/Object;

    .line 371
    .line 372
    check-cast p0, Landroidx/preference/Preference;

    .line 373
    .line 374
    invoke-virtual {p0, p1}, Landroidx/preference/Preference;->b(Landroid/view/View;)V

    .line 375
    .line 376
    .line 377
    goto :goto_1

    .line 378
    :pswitch_11
    iget-object p0, p0, Lga;->a:Ljava/lang/Object;

    .line 379
    .line 380
    check-cast p0, Landroid/support/v7/widget/Toolbar;

    .line 381
    .line 382
    invoke-virtual {p0}, Landroid/support/v7/widget/Toolbar;->j()V

    .line 383
    .line 384
    .line 385
    goto :goto_1

    .line 386
    :pswitch_12
    iget-object p0, p0, Lga;->a:Ljava/lang/Object;

    .line 387
    .line 388
    check-cast p0, Lcf;

    .line 389
    .line 390
    iget-object v0, p0, Lcf;->j:Landroid/widget/Button;

    .line 391
    .line 392
    if-ne p1, v0, :cond_4

    .line 393
    .line 394
    iget-object v0, p0, Lcf;->l:Landroid/os/Message;

    .line 395
    .line 396
    if-eqz v0, :cond_4

    .line 397
    .line 398
    invoke-static {v0}, Landroid/os/Message;->obtain(Landroid/os/Message;)Landroid/os/Message;

    .line 399
    .line 400
    .line 401
    move-result-object v5

    .line 402
    goto :goto_0

    .line 403
    :cond_4
    iget-object v0, p0, Lcf;->m:Landroid/widget/Button;

    .line 404
    .line 405
    if-ne p1, v0, :cond_5

    .line 406
    .line 407
    iget-object v0, p0, Lcf;->o:Landroid/os/Message;

    .line 408
    .line 409
    if-eqz v0, :cond_5

    .line 410
    .line 411
    invoke-static {v0}, Landroid/os/Message;->obtain(Landroid/os/Message;)Landroid/os/Message;

    .line 412
    .line 413
    .line 414
    move-result-object v5

    .line 415
    goto :goto_0

    .line 416
    :cond_5
    iget-object v0, p0, Lcf;->p:Landroid/widget/Button;

    .line 417
    .line 418
    if-ne p1, v0, :cond_6

    .line 419
    .line 420
    iget-object p1, p0, Lcf;->r:Landroid/os/Message;

    .line 421
    .line 422
    if-eqz p1, :cond_6

    .line 423
    .line 424
    invoke-static {p1}, Landroid/os/Message;->obtain(Landroid/os/Message;)Landroid/os/Message;

    .line 425
    .line 426
    .line 427
    move-result-object v5

    .line 428
    :cond_6
    :goto_0
    if-eqz v5, :cond_7

    .line 429
    .line 430
    invoke-virtual {v5}, Landroid/os/Message;->sendToTarget()V

    .line 431
    .line 432
    .line 433
    :cond_7
    iget-object p1, p0, Lcf;->b:Ldc;

    .line 434
    .line 435
    iget-object p0, p0, Lcf;->I:Landroid/os/Handler;

    .line 436
    .line 437
    invoke-virtual {p0, v8, p1}, Landroid/os/Handler;->obtainMessage(ILjava/lang/Object;)Landroid/os/Message;

    .line 438
    .line 439
    .line 440
    move-result-object p0

    .line 441
    invoke-virtual {p0}, Landroid/os/Message;->sendToTarget()V

    .line 442
    .line 443
    .line 444
    goto :goto_1

    .line 445
    :pswitch_13
    iget-object p0, p0, Lga;->a:Ljava/lang/Object;

    .line 446
    .line 447
    check-cast p0, Leh;

    .line 448
    .line 449
    invoke-virtual {p0}, Leh;->f()V

    .line 450
    .line 451
    .line 452
    :cond_8
    :goto_1
    return-void

    .line 453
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
