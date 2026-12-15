.class public final synthetic Ljxq;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/view/View$OnClickListener;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 15
    iput p3, p0, Ljxq;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Ljxq;->a:Ljava/lang/Object;

    iput-object p2, p0, Ljxq;->b:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V
    .locals 0

    .line 14
    iput p3, p0, Ljxq;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Ljxq;->b:Ljava/lang/Object;

    iput-object p2, p0, Ljxq;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Logs;Landroid/content/Context;I)V
    .locals 0

    .line 1
    iput p3, p0, Ljxq;->$cid:I

    .line 2
    .line 3
    iput-object p2, p0, Ljxq;->b:Ljava/lang/Object;

    .line 4
    .line 5
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    iput-object p1, p0, Ljxq;->a:Ljava/lang/Object;

    .line 9
    .line 10
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 11
    .line 12
    .line 13
    return-void
.end method


# virtual methods
.method public final onClick(Landroid/view/View;)V
    .locals 6

    .line 1
    iget v0, p0, Ljxq;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/4 v2, 0x0

    .line 5
    const/4 v3, 0x1

    .line 6
    packed-switch v0, :pswitch_data_0

    .line 7
    .line 8
    .line 9
    iget-object p1, p0, Ljxq;->a:Ljava/lang/Object;

    .line 10
    .line 11
    check-cast p1, Logs;

    .line 12
    .line 13
    iget-boolean v0, p1, Logs;->h:Z

    .line 14
    .line 15
    xor-int/2addr v0, v3

    .line 16
    iput-boolean v0, p1, Logs;->h:Z

    .line 17
    .line 18
    iget-object v0, p1, Logs;->b:Landroid/widget/LinearLayout;

    .line 19
    .line 20
    iget v1, p1, Logs;->e:I

    .line 21
    .line 22
    invoke-virtual {v0, v3, v1}, Landroid/widget/LinearLayout;->removeViews(II)V

    .line 23
    .line 24
    .line 25
    move v0, v2

    .line 26
    goto/16 :goto_1

    .line 27
    .line 28
    :pswitch_0
    invoke-static {p1}, Lnws;->c(Landroid/view/View;)V

    .line 29
    .line 30
    .line 31
    iget-object p1, p0, Ljxq;->b:Ljava/lang/Object;

    .line 32
    .line 33
    move-object v0, p1

    .line 34
    check-cast v0, Lqxi;

    .line 35
    .line 36
    invoke-virtual {v0}, Lqxi;->l()V

    .line 37
    .line 38
    .line 39
    iget-object p0, p0, Ljxq;->a:Ljava/lang/Object;

    .line 40
    .line 41
    check-cast p0, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;

    .line 42
    .line 43
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;->c:Loip;

    .line 44
    .line 45
    iget-object p0, p0, Loip;->b:Ljava/lang/String;

    .line 46
    .line 47
    check-cast p1, Lnws;

    .line 48
    .line 49
    iget-object p1, p1, Lnws;->g:Ljhu;

    .line 50
    .line 51
    invoke-virtual {p1, p0}, Ljhu;->a(Ljava/lang/String;)V

    .line 52
    .line 53
    .line 54
    return-void

    .line 55
    :pswitch_1
    invoke-static {p1}, Lnws;->c(Landroid/view/View;)V

    .line 56
    .line 57
    .line 58
    iget-object p1, p0, Ljxq;->b:Ljava/lang/Object;

    .line 59
    .line 60
    move-object v0, p1

    .line 61
    check-cast v0, Lqxi;

    .line 62
    .line 63
    invoke-virtual {v0}, Lqxi;->l()V

    .line 64
    .line 65
    .line 66
    iget-object p0, p0, Ljxq;->a:Ljava/lang/Object;

    .line 67
    .line 68
    check-cast p0, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;

    .line 69
    .line 70
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/emoji/view/EmojiView;->c:Loip;

    .line 71
    .line 72
    iget-object p0, p0, Loip;->b:Ljava/lang/String;

    .line 73
    .line 74
    check-cast p1, Lnws;

    .line 75
    .line 76
    iget-object p1, p1, Lnws;->g:Ljhu;

    .line 77
    .line 78
    invoke-virtual {p1, p0}, Ljhu;->a(Ljava/lang/String;)V

    .line 79
    .line 80
    .line 81
    return-void

    .line 82
    :pswitch_2
    iget-object p1, p0, Ljxq;->a:Ljava/lang/Object;

    .line 83
    .line 84
    sget-object v0, Lnsa;->c:Lnsa;

    .line 85
    .line 86
    check-cast p1, Lnsb;

    .line 87
    .line 88
    iget-object p1, p1, Lnsb;->b:Lnsa;

    .line 89
    .line 90
    iget-object p0, p0, Ljxq;->b:Ljava/lang/Object;

    .line 91
    .line 92
    check-cast p0, Lnrf;

    .line 93
    .line 94
    iget-object p0, p0, Lnrf;->s:Lacjv;

    .line 95
    .line 96
    iget-object p0, p0, Lacjv;->a:Ljava/lang/Object;

    .line 97
    .line 98
    if-eq p1, v0, :cond_0

    .line 99
    .line 100
    sget-object v0, Lnsa;->d:Lnsa;

    .line 101
    .line 102
    if-ne p1, v0, :cond_3

    .line 103
    .line 104
    :cond_0
    invoke-virtual {p1}, Lnsa;->ordinal()I

    .line 105
    .line 106
    .line 107
    move-result v0

    .line 108
    const/4 v3, 0x2

    .line 109
    if-eq v0, v3, :cond_1

    .line 110
    .line 111
    const/4 v3, 0x3

    .line 112
    if-ne v0, v3, :cond_2

    .line 113
    .line 114
    move-object v0, p0

    .line 115
    check-cast v0, Lnrc;

    .line 116
    .line 117
    iget-object v0, v0, Lnrc;->a:Lnsh;

    .line 118
    .line 119
    invoke-virtual {v0}, Lnsh;->b()Lorm;

    .line 120
    .line 121
    .line 122
    move-result-object v1

    .line 123
    goto :goto_0

    .line 124
    :cond_1
    move-object v0, p0

    .line 125
    check-cast v0, Lnrc;

    .line 126
    .line 127
    iget-object v0, v0, Lnrc;->a:Lnsh;

    .line 128
    .line 129
    iget-object v0, v0, Lnsh;->e:Ljhr;

    .line 130
    .line 131
    invoke-virtual {v0}, Ljhr;->b()Lorm;

    .line 132
    .line 133
    .line 134
    move-result-object v1

    .line 135
    :cond_2
    :goto_0
    move-object v0, p0

    .line 136
    check-cast v0, Lnrc;

    .line 137
    .line 138
    iget-object v0, v0, Lnrc;->d:Lnrt;

    .line 139
    .line 140
    if-eqz v0, :cond_3

    .line 141
    .line 142
    if-eqz v1, :cond_3

    .line 143
    .line 144
    invoke-virtual {v0, v1, p1, v2}, Lnrt;->h(Lorm;Lnsa;Z)V

    .line 145
    .line 146
    .line 147
    :cond_3
    check-cast p0, Lnrc;

    .line 148
    .line 149
    invoke-virtual {p0, p1}, Lnrc;->i(Lnsa;)V

    .line 150
    .line 151
    .line 152
    return-void

    .line 153
    :pswitch_3
    iget-object p1, p0, Ljxq;->b:Ljava/lang/Object;

    .line 154
    .line 155
    check-cast p1, Lnrc;

    .line 156
    .line 157
    iget-object v0, p1, Lnrc;->e:Loge;

    .line 158
    .line 159
    invoke-virtual {v0}, Loge;->o()V

    .line 160
    .line 161
    .line 162
    iget-object p0, p0, Ljxq;->a:Ljava/lang/Object;

    .line 163
    .line 164
    check-cast p0, Lnrl;

    .line 165
    .line 166
    iget-object v0, p0, Lnrl;->g:Landroid/view/View;

    .line 167
    .line 168
    iget-object v1, p1, Lnrc;->g:Lnrx;

    .line 169
    .line 170
    invoke-virtual {v1, v0}, Lqxi;->f(Landroid/view/View;)V

    .line 171
    .line 172
    .line 173
    iget-object p0, p0, Lnrl;->h:Lnrk;

    .line 174
    .line 175
    invoke-interface {p0}, Lnrk;->b()V

    .line 176
    .line 177
    .line 178
    iget-object p0, p1, Lnrc;->f:Lcom/google/android/libraries/inputmethod/contentsuggestion/browse/resource/EmojiFabView;

    .line 179
    .line 180
    const/16 p1, 0x8

    .line 181
    .line 182
    invoke-virtual {p0, p1}, Lcom/google/android/libraries/inputmethod/contentsuggestion/browse/resource/EmojiFabView;->setVisibility(I)V

    .line 183
    .line 184
    .line 185
    return-void

    .line 186
    :pswitch_4
    iget-object p1, p0, Ljxq;->b:Ljava/lang/Object;

    .line 187
    .line 188
    check-cast p1, Lmwa;

    .line 189
    .line 190
    iput-boolean v3, p1, Lmwa;->c:Z

    .line 191
    .line 192
    iget-object p0, p0, Ljxq;->a:Ljava/lang/Object;

    .line 193
    .line 194
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 195
    .line 196
    .line 197
    return-void

    .line 198
    :pswitch_5
    iget-object p1, p0, Ljxq;->b:Ljava/lang/Object;

    .line 199
    .line 200
    const v0, -0x927c0

    .line 201
    .line 202
    .line 203
    invoke-static {v0, v1}, Lojj;->e(ILjava/lang/Object;)Lojj;

    .line 204
    .line 205
    .line 206
    move-result-object v0

    .line 207
    check-cast p1, Loki;

    .line 208
    .line 209
    invoke-virtual {p1, v0}, Loki;->O(Lojj;)V

    .line 210
    .line 211
    .line 212
    const-string p1, "small_screen_panel_toast"

    .line 213
    .line 214
    invoke-static {p1, v3, v3}, Loyh;->a(Ljava/lang/String;ZZ)V

    .line 215
    .line 216
    .line 217
    sget-object p1, Lnqi;->b:Lnqi;

    .line 218
    .line 219
    new-instance v0, Lmvn;

    .line 220
    .line 221
    iget-object p0, p0, Ljxq;->a:Ljava/lang/Object;

    .line 222
    .line 223
    invoke-direct {v0, p0, v2}, Lmvn;-><init>(Ljava/lang/Object;I)V

    .line 224
    .line 225
    .line 226
    invoke-interface {p1, v0}, Lycf;->execute(Ljava/lang/Runnable;)V

    .line 227
    .line 228
    .line 229
    return-void

    .line 230
    :pswitch_6
    iget-object p1, p0, Ljxq;->a:Ljava/lang/Object;

    .line 231
    .line 232
    check-cast p1, Lkrd;

    .line 233
    .line 234
    invoke-virtual {p1}, Lkrd;->e()V

    .line 235
    .line 236
    .line 237
    iget-object p0, p0, Ljxq;->b:Ljava/lang/Object;

    .line 238
    .line 239
    check-cast p0, Landroid/view/View;

    .line 240
    .line 241
    invoke-virtual {p0}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 242
    .line 243
    .line 244
    move-result-object p0

    .line 245
    invoke-static {p0}, Lkrd;->g(Landroid/content/Context;)V

    .line 246
    .line 247
    .line 248
    return-void

    .line 249
    :pswitch_7
    iget-object p1, p0, Ljxq;->a:Ljava/lang/Object;

    .line 250
    .line 251
    check-cast p1, Lkrd;

    .line 252
    .line 253
    invoke-virtual {p1}, Lkrd;->e()V

    .line 254
    .line 255
    .line 256
    iget-object p0, p0, Ljxq;->b:Ljava/lang/Object;

    .line 257
    .line 258
    check-cast p0, Landroid/content/Context;

    .line 259
    .line 260
    invoke-static {p0, v3}, Lkvl;->p(Landroid/content/Context;Z)V

    .line 261
    .line 262
    .line 263
    return-void

    .line 264
    :pswitch_8
    iget-object p1, p0, Ljxq;->a:Ljava/lang/Object;

    .line 265
    .line 266
    check-cast p1, Lkrd;

    .line 267
    .line 268
    invoke-virtual {p1}, Lkrd;->e()V

    .line 269
    .line 270
    .line 271
    iget-object p0, p0, Ljxq;->b:Ljava/lang/Object;

    .line 272
    .line 273
    check-cast p0, Landroid/content/Context;

    .line 274
    .line 275
    invoke-static {p0, v3}, Lkvl;->p(Landroid/content/Context;Z)V

    .line 276
    .line 277
    .line 278
    iget-object p1, p1, Lkrd;->j:Lsmi;

    .line 279
    .line 280
    invoke-static {p0, p1, v3}, Lkrd;->k(Landroid/content/Context;Lsmi;Z)V

    .line 281
    .line 282
    .line 283
    return-void

    .line 284
    :pswitch_9
    iget-object p1, p0, Ljxq;->a:Ljava/lang/Object;

    .line 285
    .line 286
    iget-object p0, p0, Ljxq;->b:Ljava/lang/Object;

    .line 287
    .line 288
    check-cast p0, Landroid/content/Context;

    .line 289
    .line 290
    invoke-static {p0, p1, v3}, Lkrd;->k(Landroid/content/Context;Lsmi;Z)V

    .line 291
    .line 292
    .line 293
    const-string p0, "voice_donation_error_toast"

    .line 294
    .line 295
    invoke-static {p0, v2, v3}, Loyh;->a(Ljava/lang/String;ZZ)V

    .line 296
    .line 297
    .line 298
    return-void

    .line 299
    :pswitch_a
    new-instance p1, Landroid/text/SpannableString;

    .line 300
    .line 301
    iget-object v0, p0, Ljxq;->a:Ljava/lang/Object;

    .line 302
    .line 303
    invoke-direct {p1, v0}, Landroid/text/SpannableString;-><init>(Ljava/lang/CharSequence;)V

    .line 304
    .line 305
    .line 306
    invoke-virtual {p1}, Landroid/text/SpannableString;->length()I

    .line 307
    .line 308
    .line 309
    move-result v0

    .line 310
    const-class v1, Landroid/text/style/URLSpan;

    .line 311
    .line 312
    invoke-virtual {p1, v2, v0, v1}, Landroid/text/SpannableString;->getSpans(IILjava/lang/Class;)[Ljava/lang/Object;

    .line 313
    .line 314
    .line 315
    move-result-object p1

    .line 316
    check-cast p1, [Landroid/text/style/URLSpan;

    .line 317
    .line 318
    array-length v0, p1

    .line 319
    if-lez v0, :cond_7

    .line 320
    .line 321
    iget-object p0, p0, Ljxq;->b:Ljava/lang/Object;

    .line 322
    .line 323
    new-instance v0, Landroid/content/Intent;

    .line 324
    .line 325
    aget-object p1, p1, v2

    .line 326
    .line 327
    invoke-virtual {p1}, Landroid/text/style/URLSpan;->getURL()Ljava/lang/String;

    .line 328
    .line 329
    .line 330
    move-result-object p1

    .line 331
    invoke-static {p1}, Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;

    .line 332
    .line 333
    .line 334
    move-result-object p1

    .line 335
    const-string v1, "android.intent.action.VIEW"

    .line 336
    .line 337
    invoke-direct {v0, v1, p1}, Landroid/content/Intent;-><init>(Ljava/lang/String;Landroid/net/Uri;)V

    .line 338
    .line 339
    .line 340
    const/high16 p1, 0x10000000

    .line 341
    .line 342
    invoke-virtual {v0, p1}, Landroid/content/Intent;->setFlags(I)Landroid/content/Intent;

    .line 343
    .line 344
    .line 345
    check-cast p0, Landroid/content/Context;

    .line 346
    .line 347
    invoke-virtual {p0, v0}, Landroid/content/Context;->startActivity(Landroid/content/Intent;)V

    .line 348
    .line 349
    .line 350
    return-void

    .line 351
    :pswitch_b
    iget-object p1, p0, Ljxq;->b:Ljava/lang/Object;

    .line 352
    .line 353
    check-cast p1, Lknu;

    .line 354
    .line 355
    iget-object p1, p1, Lknu;->a:Ljava/lang/Runnable;

    .line 356
    .line 357
    invoke-interface {p1}, Ljava/lang/Runnable;->run()V

    .line 358
    .line 359
    .line 360
    iget-object p0, p0, Ljxq;->a:Ljava/lang/Object;

    .line 361
    .line 362
    invoke-interface {p0}, Lkpl;->h()V

    .line 363
    .line 364
    .line 365
    return-void

    .line 366
    :pswitch_c
    iget-object p1, p0, Ljxq;->b:Ljava/lang/Object;

    .line 367
    .line 368
    check-cast p1, Landroid/content/Context;

    .line 369
    .line 370
    invoke-static {p1}, Lkpr;->a(Landroid/content/Context;)V

    .line 371
    .line 372
    .line 373
    iget-object p0, p0, Ljxq;->a:Ljava/lang/Object;

    .line 374
    .line 375
    invoke-interface {p0}, Lkpl;->h()V

    .line 376
    .line 377
    .line 378
    return-void

    .line 379
    :pswitch_d
    iget-object p1, p0, Ljxq;->a:Ljava/lang/Object;

    .line 380
    .line 381
    iget-object p0, p0, Ljxq;->b:Ljava/lang/Object;

    .line 382
    .line 383
    move-object v0, p0

    .line 384
    check-cast v0, Lkks;

    .line 385
    .line 386
    check-cast p1, Ljava/lang/String;

    .line 387
    .line 388
    iput-object p1, v0, Lkks;->d:Ljava/lang/String;

    .line 389
    .line 390
    check-cast p0, Ljx;

    .line 391
    .line 392
    invoke-virtual {p0}, Ljx;->gO()V

    .line 393
    .line 394
    .line 395
    iget-object p0, v0, Lkks;->e:Ljava/lang/Runnable;

    .line 396
    .line 397
    if-eqz p0, :cond_7

    .line 398
    .line 399
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 400
    .line 401
    .line 402
    return-void

    .line 403
    :pswitch_e
    iget-object p1, p0, Ljxq;->b:Ljava/lang/Object;

    .line 404
    .line 405
    if-eqz p1, :cond_7

    .line 406
    .line 407
    iget-object p0, p0, Ljxq;->a:Ljava/lang/Object;

    .line 408
    .line 409
    check-cast p1, Landroid/widget/EditText;

    .line 410
    .line 411
    invoke-virtual {p1}, Landroid/widget/EditText;->getText()Landroid/text/Editable;

    .line 412
    .line 413
    .line 414
    move-result-object p1

    .line 415
    invoke-virtual {p1}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 416
    .line 417
    .line 418
    move-result-object p1

    .line 419
    invoke-virtual {p1}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 420
    .line 421
    .line 422
    move-result-object p1

    .line 423
    invoke-static {p1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 424
    .line 425
    .line 426
    move-result p1

    .line 427
    if-eqz p1, :cond_4

    .line 428
    .line 429
    new-array p1, v2, [Ljava/lang/Object;

    .line 430
    .line 431
    check-cast p0, Landroid/content/Context;

    .line 432
    .line 433
    const v0, 0x7f1403cf

    .line 434
    .line 435
    .line 436
    invoke-static {p0, v2, v0, p1}, Lnrp;->aj(Landroid/content/Context;II[Ljava/lang/Object;)V

    .line 437
    .line 438
    .line 439
    return-void

    .line 440
    :cond_4
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/swissarmyknife/QualityBugReportActivity;

    .line 441
    .line 442
    const-string p1, "input_method"

    .line 443
    .line 444
    invoke-virtual {p0, p1}, Lcom/google/android/apps/inputmethod/libs/swissarmyknife/QualityBugReportActivity;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    .line 445
    .line 446
    .line 447
    move-result-object p1

    .line 448
    check-cast p1, Landroid/view/inputmethod/InputMethodManager;

    .line 449
    .line 450
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/libs/swissarmyknife/QualityBugReportActivity;->getCurrentFocus()Landroid/view/View;

    .line 451
    .line 452
    .line 453
    move-result-object v0

    .line 454
    if-eqz p1, :cond_5

    .line 455
    .line 456
    if-eqz v0, :cond_5

    .line 457
    .line 458
    invoke-virtual {v0}, Landroid/view/View;->getWindowToken()Landroid/os/IBinder;

    .line 459
    .line 460
    .line 461
    move-result-object v0

    .line 462
    invoke-virtual {p1, v0, v2}, Landroid/view/inputmethod/InputMethodManager;->hideSoftInputFromWindow(Landroid/os/IBinder;I)Z

    .line 463
    .line 464
    .line 465
    :cond_5
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/libs/swissarmyknife/QualityBugReportActivity;->getIntent()Landroid/content/Intent;

    .line 466
    .line 467
    .line 468
    move-result-object p1

    .line 469
    const-string v0, "extra_target_session_id"

    .line 470
    .line 471
    const-wide/16 v1, -0x1

    .line 472
    .line 473
    invoke-virtual {p1, v0, v1, v2}, Landroid/content/Intent;->getLongExtra(Ljava/lang/String;J)J

    .line 474
    .line 475
    .line 476
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/libs/swissarmyknife/QualityBugReportActivity;->getIntent()Landroid/content/Intent;

    .line 477
    .line 478
    .line 479
    move-result-object p1

    .line 480
    const-string v0, "extra_last_session_id"

    .line 481
    .line 482
    invoke-virtual {p1, v0, v1, v2}, Landroid/content/Intent;->getLongExtra(Ljava/lang/String;J)J

    .line 483
    .line 484
    .line 485
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/libs/swissarmyknife/QualityBugReportActivity;->finish()V

    .line 486
    .line 487
    .line 488
    return-void

    .line 489
    :pswitch_f
    iget-object p1, p0, Ljxq;->b:Ljava/lang/Object;

    .line 490
    .line 491
    iget-object p0, p0, Ljxq;->a:Ljava/lang/Object;

    .line 492
    .line 493
    check-cast p0, Lkcy;

    .line 494
    .line 495
    invoke-virtual {p0, p1}, Lkcy;->f(Lkbl;)V

    .line 496
    .line 497
    .line 498
    return-void

    .line 499
    :pswitch_10
    iget-object p1, p0, Ljxq;->a:Ljava/lang/Object;

    .line 500
    .line 501
    new-instance v0, Lqey;

    .line 502
    .line 503
    new-instance v2, Lmty;

    .line 504
    .line 505
    sget-object v4, Lmvg;->k:Lmvg;

    .line 506
    .line 507
    sget-object v5, Lqdz;->a:Lqdz;

    .line 508
    .line 509
    check-cast p1, Lmvd;

    .line 510
    .line 511
    invoke-direct {v2, v4, v5, p1}, Lmty;-><init>(Lmvg;Lqdz;Lmvd;)V

    .line 512
    .line 513
    .line 514
    const p1, 0x7fffffff

    .line 515
    .line 516
    .line 517
    const v4, -0x9c42

    .line 518
    .line 519
    .line 520
    invoke-direct {v0, v4, v1, v2, p1}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 521
    .line 522
    .line 523
    invoke-static {v0}, Lojj;->f(Lqey;)Lojj;

    .line 524
    .line 525
    .line 526
    move-result-object p1

    .line 527
    sget-object v0, Lmvo;->a:Ljava/lang/Object;

    .line 528
    .line 529
    iput-object v0, p1, Lojj;->l:Ljava/lang/Object;

    .line 530
    .line 531
    iget-object p0, p0, Ljxq;->b:Ljava/lang/Object;

    .line 532
    .line 533
    invoke-interface {p0, p1}, Lkbf;->e(Lojj;)V

    .line 534
    .line 535
    .line 536
    invoke-interface {p0, v3}, Lkbf;->g(Z)V

    .line 537
    .line 538
    .line 539
    goto :goto_3

    .line 540
    :pswitch_11
    iget-object p1, p0, Ljxq;->a:Ljava/lang/Object;

    .line 541
    .line 542
    iget-object p0, p0, Ljxq;->b:Ljava/lang/Object;

    .line 543
    .line 544
    sget-object v0, Lqdz;->a:Lqdz;

    .line 545
    .line 546
    check-cast p0, Lkbv;

    .line 547
    .line 548
    check-cast p1, Lmvd;

    .line 549
    .line 550
    invoke-virtual {p0, p1, v0}, Lkbv;->o(Lmvd;Lqdz;)V

    .line 551
    .line 552
    .line 553
    goto :goto_3

    .line 554
    :pswitch_12
    iget-object p1, p0, Ljxq;->b:Ljava/lang/Object;

    .line 555
    .line 556
    check-cast p1, Landroid/app/Dialog;

    .line 557
    .line 558
    invoke-virtual {p1}, Landroid/app/Dialog;->dismiss()V

    .line 559
    .line 560
    .line 561
    iget-object p0, p0, Ljxq;->a:Ljava/lang/Object;

    .line 562
    .line 563
    sget-object p1, Lxvf;->e:Lxvf;

    .line 564
    .line 565
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/sharing/SharingLinkReceiveActivity;

    .line 566
    .line 567
    invoke-virtual {p0, p1}, Lcom/google/android/apps/inputmethod/libs/sharing/SharingLinkReceiveActivity;->t(Lxvf;)V

    .line 568
    .line 569
    .line 570
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/libs/sharing/SharingLinkReceiveActivity;->finish()V

    .line 571
    .line 572
    .line 573
    goto :goto_3

    .line 574
    :pswitch_13
    iget-object p1, p0, Ljxq;->b:Ljava/lang/Object;

    .line 575
    .line 576
    iget-object p0, p0, Ljxq;->a:Ljava/lang/Object;

    .line 577
    .line 578
    sget-object v0, Lxvc;->d:Lxvc;

    .line 579
    .line 580
    move-object v1, p0

    .line 581
    check-cast v1, Ljxu;

    .line 582
    .line 583
    iget-object v1, v1, Ljxu;->a:Ljxi;

    .line 584
    .line 585
    check-cast p1, Ljxm;

    .line 586
    .line 587
    invoke-virtual {v1, p1, v0}, Ljxi;->c(Ljxm;Lxvc;)V

    .line 588
    .line 589
    .line 590
    check-cast p0, Ldc;

    .line 591
    .line 592
    invoke-virtual {p0}, Ldc;->dismiss()V

    .line 593
    .line 594
    .line 595
    goto :goto_3

    .line 596
    :goto_1
    iget v1, p1, Logs;->e:I

    .line 597
    .line 598
    if-ge v0, v1, :cond_7

    .line 599
    .line 600
    iget-object v1, p0, Ljxq;->b:Ljava/lang/Object;

    .line 601
    .line 602
    new-instance v3, Landroid/widget/LinearLayout;

    .line 603
    .line 604
    check-cast v1, Landroid/content/Context;

    .line 605
    .line 606
    invoke-direct {v3, v1}, Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;)V

    .line 607
    .line 608
    .line 609
    invoke-virtual {v3, v2}, Landroid/widget/LinearLayout;->setOrientation(I)V

    .line 610
    .line 611
    .line 612
    new-instance v1, Landroid/widget/LinearLayout$LayoutParams;

    .line 613
    .line 614
    const/4 v4, -0x2

    .line 615
    invoke-direct {v1, v4, v4}, Landroid/widget/LinearLayout$LayoutParams;-><init>(II)V

    .line 616
    .line 617
    .line 618
    invoke-virtual {v3, v1}, Landroid/widget/LinearLayout;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 619
    .line 620
    .line 621
    move v1, v2

    .line 622
    :goto_2
    iget v4, p1, Logs;->d:I

    .line 623
    .line 624
    if-ge v1, v4, :cond_6

    .line 625
    .line 626
    iget-boolean v4, p1, Logs;->h:Z

    .line 627
    .line 628
    invoke-virtual {p1, v0, v1, v4, v3}, Logs;->c(IIZLandroid/widget/LinearLayout;)V

    .line 629
    .line 630
    .line 631
    add-int/lit8 v1, v1, 0x1

    .line 632
    .line 633
    goto :goto_2

    .line 634
    :cond_6
    iget-object v1, p1, Logs;->b:Landroid/widget/LinearLayout;

    .line 635
    .line 636
    invoke-virtual {v1, v3}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 637
    .line 638
    .line 639
    add-int/lit8 v0, v0, 0x1

    .line 640
    .line 641
    goto :goto_1

    .line 642
    :cond_7
    :goto_3
    return-void

    .line 643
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
