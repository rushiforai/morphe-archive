.class public final synthetic Ljdi;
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

    .line 1
    iput p3, p0, Ljdi;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Ljdi;->a:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Ljdi;->b:Ljava/lang/Object;

    .line 9
    .line 10
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V
    .locals 0

    .line 11
    iput p3, p0, Ljdi;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Ljdi;->b:Ljava/lang/Object;

    iput-object p2, p0, Ljdi;->a:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final onClick(Landroid/view/View;)V
    .locals 10

    .line 1
    iget v0, p0, Ljdi;->$cid:I

    .line 2
    .line 3
    const/16 v1, 0x8

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    const/4 v3, 0x1

    .line 7
    packed-switch v0, :pswitch_data_0

    .line 8
    .line 9
    .line 10
    iget-object p1, p0, Ljdi;->a:Ljava/lang/Object;

    .line 11
    .line 12
    check-cast p1, Lcom/google/android/apps/inputmethod/libs/sharing/SharingLinkReceiveActivity;

    .line 13
    .line 14
    iget-object v0, p1, Lcom/google/android/apps/inputmethod/libs/sharing/SharingLinkReceiveActivity;->o:Ljxi;

    .line 15
    .line 16
    iget-object p0, p0, Ljdi;->b:Ljava/lang/Object;

    .line 17
    .line 18
    sget-object v1, Lxvc;->b:Lxvc;

    .line 19
    .line 20
    check-cast p0, Ljxm;

    .line 21
    .line 22
    invoke-virtual {v0, p0, v1}, Ljxi;->c(Ljxm;Lxvc;)V

    .line 23
    .line 24
    .line 25
    invoke-virtual {p1}, Lcom/google/android/apps/inputmethod/libs/sharing/SharingLinkReceiveActivity;->finish()V

    .line 26
    .line 27
    .line 28
    return-void

    .line 29
    :pswitch_0
    iget-object p1, p0, Ljdi;->b:Ljava/lang/Object;

    .line 30
    .line 31
    check-cast p1, Lcom/google/android/apps/inputmethod/libs/sharing/GboardSharingSetupDonePage;

    .line 32
    .line 33
    iget-object v0, p1, Lcom/google/android/apps/inputmethod/libs/sharing/GboardSharingSetupDonePage;->d:Ljxm;

    .line 34
    .line 35
    if-eqz v0, :cond_0

    .line 36
    .line 37
    iget-object p0, p0, Ljdi;->a:Ljava/lang/Object;

    .line 38
    .line 39
    sget-object v1, Lxvc;->c:Lxvc;

    .line 40
    .line 41
    check-cast p0, Ljxi;

    .line 42
    .line 43
    invoke-virtual {p0, v0, v1}, Ljxi;->c(Ljxm;Lxvc;)V

    .line 44
    .line 45
    .line 46
    iget-object p0, p1, Lcom/google/android/apps/inputmethod/libs/sharing/GboardSharingSetupDonePage;->b:Landroid/content/Context;

    .line 47
    .line 48
    invoke-static {p0}, Lrhc;->d(Landroid/content/Context;)V

    .line 49
    .line 50
    .line 51
    :cond_0
    iget-object p0, p1, Lcom/google/android/apps/inputmethod/libs/sharing/GboardSharingSetupDonePage;->c:Lqhw;

    .line 52
    .line 53
    sget-object v0, Lqit;->u:Lqit;

    .line 54
    .line 55
    new-array v1, v2, [Ljava/lang/Object;

    .line 56
    .line 57
    invoke-interface {p0, v0, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 58
    .line 59
    .line 60
    iget-object p0, p1, Lcom/google/android/apps/inputmethod/libs/sharing/GboardSharingSetupDonePage;->b:Landroid/content/Context;

    .line 61
    .line 62
    check-cast p0, Lpzc;

    .line 63
    .line 64
    invoke-virtual {p0}, Lpzc;->finish()V

    .line 65
    .line 66
    .line 67
    return-void

    .line 68
    :pswitch_1
    iget-object p1, p0, Ljdi;->a:Ljava/lang/Object;

    .line 69
    .line 70
    sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 71
    .line 72
    check-cast p1, Ljvd;

    .line 73
    .line 74
    iget-object p1, p1, Ljvd;->s:Ljava/util/function/BiConsumer;

    .line 75
    .line 76
    iget-object p0, p0, Ljdi;->b:Ljava/lang/Object;

    .line 77
    .line 78
    invoke-static {p1, p0, v0}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/BiConsumer;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 79
    .line 80
    .line 81
    return-void

    .line 82
    :pswitch_2
    iget-object p1, p0, Ljdi;->a:Ljava/lang/Object;

    .line 83
    .line 84
    move-object v0, p1

    .line 85
    check-cast v0, Lku;

    .line 86
    .line 87
    invoke-virtual {v0}, Lku;->b()I

    .line 88
    .line 89
    .line 90
    move-result v0

    .line 91
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 92
    .line 93
    .line 94
    move-result-object v0

    .line 95
    check-cast p1, Ljvb;

    .line 96
    .line 97
    iget-object p1, p1, Ljvb;->s:Ljava/util/function/BiConsumer;

    .line 98
    .line 99
    iget-object p0, p0, Ljdi;->b:Ljava/lang/Object;

    .line 100
    .line 101
    invoke-static {p1, p0, v0}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/BiConsumer;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 102
    .line 103
    .line 104
    return-void

    .line 105
    :pswitch_3
    iget-object p1, p0, Ljdi;->a:Ljava/lang/Object;

    .line 106
    .line 107
    sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 108
    .line 109
    check-cast p1, Ljva;

    .line 110
    .line 111
    iget-object p1, p1, Ljva;->s:Ljava/util/function/BiConsumer;

    .line 112
    .line 113
    iget-object p0, p0, Ljdi;->b:Ljava/lang/Object;

    .line 114
    .line 115
    invoke-static {p1, p0, v0}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/BiConsumer;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 116
    .line 117
    .line 118
    return-void

    .line 119
    :pswitch_4
    iget-object p1, p0, Ljdi;->a:Ljava/lang/Object;

    .line 120
    .line 121
    sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 122
    .line 123
    check-cast p1, Ljva;

    .line 124
    .line 125
    iget-object p1, p1, Ljva;->s:Ljava/util/function/BiConsumer;

    .line 126
    .line 127
    iget-object p0, p0, Ljdi;->b:Ljava/lang/Object;

    .line 128
    .line 129
    invoke-static {p1, p0, v0}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/BiConsumer;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 130
    .line 131
    .line 132
    return-void

    .line 133
    :pswitch_5
    iget-object p1, p0, Ljdi;->a:Ljava/lang/Object;

    .line 134
    .line 135
    move-object v0, p1

    .line 136
    check-cast v0, Lku;

    .line 137
    .line 138
    invoke-virtual {v0}, Lku;->b()I

    .line 139
    .line 140
    .line 141
    move-result v0

    .line 142
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 143
    .line 144
    .line 145
    move-result-object v0

    .line 146
    check-cast p1, Ljux;

    .line 147
    .line 148
    iget-object p1, p1, Ljux;->s:Ljava/util/function/BiConsumer;

    .line 149
    .line 150
    iget-object p0, p0, Ljdi;->b:Ljava/lang/Object;

    .line 151
    .line 152
    invoke-static {p1, p0, v0}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/BiConsumer;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 153
    .line 154
    .line 155
    return-void

    .line 156
    :pswitch_6
    iget-object p1, p0, Ljdi;->a:Ljava/lang/Object;

    .line 157
    .line 158
    sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 159
    .line 160
    check-cast p1, Ljux;

    .line 161
    .line 162
    iget-object v1, p1, Ljux;->t:Ljava/util/function/BiConsumer;

    .line 163
    .line 164
    iget-object p0, p0, Ljdi;->b:Ljava/lang/Object;

    .line 165
    .line 166
    invoke-static {v1, p0, v0}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/BiConsumer;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 167
    .line 168
    .line 169
    check-cast p0, Ljro;

    .line 170
    .line 171
    invoke-virtual {p1, p0}, Ljux;->J(Ljro;)V

    .line 172
    .line 173
    .line 174
    return-void

    .line 175
    :pswitch_7
    iget-object p1, p0, Ljdi;->a:Ljava/lang/Object;

    .line 176
    .line 177
    sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 178
    .line 179
    check-cast p1, Ljux;

    .line 180
    .line 181
    iget-object v1, p1, Ljux;->t:Ljava/util/function/BiConsumer;

    .line 182
    .line 183
    iget-object p0, p0, Ljdi;->b:Ljava/lang/Object;

    .line 184
    .line 185
    invoke-static {v1, p0, v0}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/BiConsumer;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 186
    .line 187
    .line 188
    check-cast p0, Ljro;

    .line 189
    .line 190
    invoke-virtual {p1, p0}, Ljux;->J(Ljro;)V

    .line 191
    .line 192
    .line 193
    return-void

    .line 194
    :pswitch_8
    iget-object p1, p0, Ljdi;->a:Ljava/lang/Object;

    .line 195
    .line 196
    move-object v0, p1

    .line 197
    check-cast v0, Lku;

    .line 198
    .line 199
    invoke-virtual {v0}, Lku;->b()I

    .line 200
    .line 201
    .line 202
    move-result v0

    .line 203
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 204
    .line 205
    .line 206
    move-result-object v0

    .line 207
    check-cast p1, Ljuk;

    .line 208
    .line 209
    iget-object p1, p1, Ljuk;->s:Ljava/util/function/BiConsumer;

    .line 210
    .line 211
    iget-object p0, p0, Ljdi;->b:Ljava/lang/Object;

    .line 212
    .line 213
    invoke-static {p1, p0, v0}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/BiConsumer;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 214
    .line 215
    .line 216
    return-void

    .line 217
    :pswitch_9
    iget-object p1, p0, Ljdi;->a:Ljava/lang/Object;

    .line 218
    .line 219
    move-object v0, p1

    .line 220
    check-cast v0, Lku;

    .line 221
    .line 222
    invoke-virtual {v0}, Lku;->b()I

    .line 223
    .line 224
    .line 225
    move-result v0

    .line 226
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 227
    .line 228
    .line 229
    move-result-object v0

    .line 230
    check-cast p1, Ljqm;

    .line 231
    .line 232
    iget-object p1, p1, Ljqm;->s:Ljava/util/function/BiConsumer;

    .line 233
    .line 234
    iget-object p0, p0, Ljdi;->b:Ljava/lang/Object;

    .line 235
    .line 236
    invoke-static {p1, p0, v0}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/BiConsumer;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 237
    .line 238
    .line 239
    return-void

    .line 240
    :pswitch_a
    iget-object p1, p0, Ljdi;->b:Ljava/lang/Object;

    .line 241
    .line 242
    check-cast p1, Ljoz;

    .line 243
    .line 244
    iget-object p1, p1, Ljoz;->t:Ljpa;

    .line 245
    .line 246
    iget-object p0, p0, Ljdi;->a:Ljava/lang/Object;

    .line 247
    .line 248
    iget-object p1, p1, Ljpa;->d:Lcom/google/android/apps/inputmethod/libs/search/richsymbol/AccessorySymbolKeyboard;

    .line 249
    .line 250
    iget-object v0, p1, Lcom/google/android/apps/inputmethod/libs/search/richsymbol/AccessorySymbolKeyboard;->c:Ljpa;

    .line 251
    .line 252
    iget-object v1, p1, Lcom/google/android/apps/inputmethod/libs/search/richsymbol/AccessorySymbolKeyboard;->b:Landroid/support/v7/widget/RecyclerView;

    .line 253
    .line 254
    check-cast p0, Lnpb;

    .line 255
    .line 256
    invoke-virtual {v0, p0, v1, v2}, Ljpa;->y(Lnpb;Landroid/support/v7/widget/RecyclerView;Z)V

    .line 257
    .line 258
    .line 259
    invoke-virtual {p1, p0}, Lcom/google/android/apps/inputmethod/libs/search/richsymbol/AccessorySymbolKeyboard;->o(Lnpb;)I

    .line 260
    .line 261
    .line 262
    move-result p0

    .line 263
    invoke-virtual {p1, p0, v3}, Lcom/google/android/apps/inputmethod/libs/search/richsymbol/AccessorySymbolKeyboard;->k(IZ)V

    .line 264
    .line 265
    .line 266
    return-void

    .line 267
    :pswitch_b
    invoke-static {}, Lpxk;->a()Lpxm;

    .line 268
    .line 269
    .line 270
    move-result-object v0

    .line 271
    invoke-interface {v0, p1, v2}, Lpxm;->d(Landroid/view/View;I)V

    .line 272
    .line 273
    .line 274
    iget-object p1, p0, Ljdi;->a:Ljava/lang/Object;

    .line 275
    .line 276
    iget-object p0, p0, Ljdi;->b:Ljava/lang/Object;

    .line 277
    .line 278
    check-cast p0, Ljok;

    .line 279
    .line 280
    check-cast p1, Ljava/lang/String;

    .line 281
    .line 282
    invoke-virtual {p0, p1}, Ljok;->b(Ljava/lang/String;)V

    .line 283
    .line 284
    .line 285
    iget-object p1, p0, Ljok;->u:Landroid/view/inputmethod/EditorInfo;

    .line 286
    .line 287
    invoke-static {p1}, Lodi;->Q(Landroid/view/inputmethod/EditorInfo;)Z

    .line 288
    .line 289
    .line 290
    move-result p1

    .line 291
    if-eqz p1, :cond_8

    .line 292
    .line 293
    invoke-virtual {p0}, Ljok;->i()V

    .line 294
    .line 295
    .line 296
    return-void

    .line 297
    :pswitch_c
    iget-object p1, p0, Ljdi;->a:Ljava/lang/Object;

    .line 298
    .line 299
    move-object v0, p1

    .line 300
    check-cast v0, Lku;

    .line 301
    .line 302
    invoke-virtual {v0}, Lku;->b()I

    .line 303
    .line 304
    .line 305
    move-result v0

    .line 306
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 307
    .line 308
    .line 309
    move-result-object v0

    .line 310
    check-cast p1, Ljne;

    .line 311
    .line 312
    iget-object p1, p1, Ljne;->s:Ljava/util/function/BiConsumer;

    .line 313
    .line 314
    iget-object p0, p0, Ljdi;->b:Ljava/lang/Object;

    .line 315
    .line 316
    invoke-static {p1, p0, v0}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/BiConsumer;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 317
    .line 318
    .line 319
    return-void

    .line 320
    :pswitch_d
    iget-object p1, p0, Ljdi;->b:Ljava/lang/Object;

    .line 321
    .line 322
    move-object v0, p1

    .line 323
    check-cast v0, Ljnd;

    .line 324
    .line 325
    iget-object v3, v0, Ljnd;->x:Lnem;

    .line 326
    .line 327
    move-object v4, p1

    .line 328
    check-cast v4, Lku;

    .line 329
    .line 330
    invoke-virtual {v4}, Lku;->b()I

    .line 331
    .line 332
    .line 333
    move-result v4

    .line 334
    iget-object p0, p0, Ljdi;->a:Ljava/lang/Object;

    .line 335
    .line 336
    invoke-interface {v3}, Lnem;->a()Lnev;

    .line 337
    .line 338
    .line 339
    move-result-object v3

    .line 340
    sget-object v5, Lnev;->b:Lnev;

    .line 341
    .line 342
    if-eq v3, v5, :cond_3

    .line 343
    .line 344
    iget-object v1, v0, Ljnd;->s:Landroid/view/View;

    .line 345
    .line 346
    invoke-virtual {v1, v2}, Landroid/view/View;->setVisibility(I)V

    .line 347
    .line 348
    .line 349
    iget-object v1, v0, Ljnd;->t:Ljava/util/function/BiConsumer;

    .line 350
    .line 351
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 352
    .line 353
    .line 354
    move-result-object v2

    .line 355
    invoke-static {v1, p0, v2}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/BiConsumer;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 356
    .line 357
    .line 358
    move-object p0, p1

    .line 359
    check-cast p0, Lrek;

    .line 360
    .line 361
    iget-object p0, p0, Lrek;->a:Landroid/view/View;

    .line 362
    .line 363
    invoke-virtual {p0}, Landroid/view/View;->getParent()Landroid/view/ViewParent;

    .line 364
    .line 365
    .line 366
    move-result-object p0

    .line 367
    instance-of v1, p0, Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 368
    .line 369
    if-eqz v1, :cond_1

    .line 370
    .line 371
    check-cast p0, Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 372
    .line 373
    goto :goto_0

    .line 374
    :cond_1
    const/4 p0, 0x0

    .line 375
    :goto_0
    if-eqz p0, :cond_8

    .line 376
    .line 377
    iget-object v1, v0, Ljnd;->w:Lnil;

    .line 378
    .line 379
    if-eqz v1, :cond_2

    .line 380
    .line 381
    invoke-interface {v1}, Lnil;->e()V

    .line 382
    .line 383
    .line 384
    :cond_2
    new-instance v1, Ljhh;

    .line 385
    .line 386
    const/16 v2, 0x13

    .line 387
    .line 388
    invoke-direct {v1, p1, v2}, Ljhh;-><init>(Ljava/lang/Object;I)V

    .line 389
    .line 390
    .line 391
    new-instance p1, Lreu;

    .line 392
    .line 393
    invoke-direct {p1, v1}, Lreu;-><init>(Ljava/lang/Runnable;)V

    .line 394
    .line 395
    .line 396
    invoke-virtual {p0, p1}, Landroid/support/v7/widget/RecyclerView;->aC(Ljz;)V

    .line 397
    .line 398
    .line 399
    new-instance v1, Lret;

    .line 400
    .line 401
    invoke-direct {v1, p0, p1}, Lret;-><init>(Landroid/support/v7/widget/RecyclerView;Lreu;)V

    .line 402
    .line 403
    .line 404
    iput-object v1, v0, Ljnd;->w:Lnil;

    .line 405
    .line 406
    return-void

    .line 407
    :cond_3
    iget-object p1, v0, Ljnd;->s:Landroid/view/View;

    .line 408
    .line 409
    invoke-virtual {p1, v1}, Landroid/view/View;->setVisibility(I)V

    .line 410
    .line 411
    .line 412
    iget-object p1, v0, Ljnd;->v:Ljava/util/function/BiConsumer;

    .line 413
    .line 414
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 415
    .line 416
    .line 417
    move-result-object v0

    .line 418
    invoke-static {p1, p0, v0}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/BiConsumer;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 419
    .line 420
    .line 421
    return-void

    .line 422
    :pswitch_e
    iget-object p1, p0, Ljdi;->a:Ljava/lang/Object;

    .line 423
    .line 424
    check-cast p1, Ljmx;

    .line 425
    .line 426
    iget-object p1, p1, Ljmx;->s:Lacjv;

    .line 427
    .line 428
    iget-object p1, p1, Lacjv;->a:Ljava/lang/Object;

    .line 429
    .line 430
    check-cast p1, Ljmo;

    .line 431
    .line 432
    iput-boolean v3, p1, Ljmo;->p:Z

    .line 433
    .line 434
    sget-object v0, Lgyn;->D:Lgyn;

    .line 435
    .line 436
    sget-object v4, Lxqp;->a:Lxqp;

    .line 437
    .line 438
    invoke-virtual {v4}, Laaxe;->n()Laawz;

    .line 439
    .line 440
    .line 441
    move-result-object v4

    .line 442
    invoke-virtual {v4}, Laawz;->O()V

    .line 443
    .line 444
    .line 445
    iget-object v5, v4, Laawz;->b:Laaxe;

    .line 446
    .line 447
    check-cast v5, Lxqp;

    .line 448
    .line 449
    const/4 v6, 0x2

    .line 450
    iput v6, v5, Lxqp;->c:I

    .line 451
    .line 452
    iget v7, v5, Lxqp;->b:I

    .line 453
    .line 454
    or-int/2addr v7, v3

    .line 455
    iput v7, v5, Lxqp;->b:I

    .line 456
    .line 457
    sget-object v5, Lxqo;->b:Lxqo;

    .line 458
    .line 459
    invoke-virtual {v4}, Laawz;->O()V

    .line 460
    .line 461
    .line 462
    iget-object v7, v4, Laawz;->b:Laaxe;

    .line 463
    .line 464
    check-cast v7, Lxqp;

    .line 465
    .line 466
    iget v5, v5, Lxqo;->w:I

    .line 467
    .line 468
    iput v5, v7, Lxqp;->d:I

    .line 469
    .line 470
    iget v5, v7, Lxqp;->b:I

    .line 471
    .line 472
    or-int/2addr v5, v6

    .line 473
    iput v5, v7, Lxqp;->b:I

    .line 474
    .line 475
    sget-object v5, Lxqm;->R:Lxqm;

    .line 476
    .line 477
    invoke-virtual {v4}, Laawz;->O()V

    .line 478
    .line 479
    .line 480
    iget-object v7, v4, Laawz;->b:Laaxe;

    .line 481
    .line 482
    check-cast v7, Lxqp;

    .line 483
    .line 484
    iget v5, v5, Lxqm;->T:I

    .line 485
    .line 486
    iput v5, v7, Lxqp;->g:I

    .line 487
    .line 488
    iget v5, v7, Lxqp;->b:I

    .line 489
    .line 490
    or-int/lit8 v5, v5, 0x20

    .line 491
    .line 492
    iput v5, v7, Lxqp;->b:I

    .line 493
    .line 494
    sget-object v5, Lxql;->a:Lxql;

    .line 495
    .line 496
    invoke-virtual {v5}, Laaxe;->n()Laawz;

    .line 497
    .line 498
    .line 499
    move-result-object v5

    .line 500
    invoke-virtual {v5}, Laawz;->O()V

    .line 501
    .line 502
    .line 503
    iget-object v7, v5, Laawz;->b:Laaxe;

    .line 504
    .line 505
    check-cast v7, Lxql;

    .line 506
    .line 507
    iget-object p0, p0, Ljdi;->b:Ljava/lang/Object;

    .line 508
    .line 509
    check-cast p0, Ljmw;

    .line 510
    .line 511
    iget-object p0, p0, Ljmw;->a:Lgqs;

    .line 512
    .line 513
    iget-object v8, p0, Lgqs;->b:Lxqk;

    .line 514
    .line 515
    iget v8, v8, Lxqk;->t:I

    .line 516
    .line 517
    iput v8, v7, Lxql;->f:I

    .line 518
    .line 519
    iget v8, v7, Lxql;->b:I

    .line 520
    .line 521
    or-int/2addr v8, v1

    .line 522
    iput v8, v7, Lxql;->b:I

    .line 523
    .line 524
    invoke-virtual {v5}, Laawz;->O()V

    .line 525
    .line 526
    .line 527
    iget-object v7, v5, Laawz;->b:Laaxe;

    .line 528
    .line 529
    check-cast v7, Lxql;

    .line 530
    .line 531
    iget-object v8, p0, Lgqs;->a:Ljava/lang/String;

    .line 532
    .line 533
    invoke-static {v8}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 534
    .line 535
    .line 536
    iget v9, v7, Lxql;->b:I

    .line 537
    .line 538
    or-int/2addr v9, v3

    .line 539
    iput v9, v7, Lxql;->b:I

    .line 540
    .line 541
    iput-object v8, v7, Lxql;->c:Ljava/lang/String;

    .line 542
    .line 543
    invoke-virtual {v5}, Laawz;->O()V

    .line 544
    .line 545
    .line 546
    iget-object v7, v5, Laawz;->b:Laaxe;

    .line 547
    .line 548
    check-cast v7, Lxql;

    .line 549
    .line 550
    iput v6, v7, Lxql;->d:I

    .line 551
    .line 552
    iget v8, v7, Lxql;->b:I

    .line 553
    .line 554
    or-int/2addr v8, v6

    .line 555
    iput v8, v7, Lxql;->b:I

    .line 556
    .line 557
    iget-object v6, p1, Ljmo;->o:Lwyx;

    .line 558
    .line 559
    invoke-virtual {v6, p0}, Lwyx;->indexOf(Ljava/lang/Object;)I

    .line 560
    .line 561
    .line 562
    move-result v6

    .line 563
    invoke-virtual {v5}, Laawz;->O()V

    .line 564
    .line 565
    .line 566
    iget-object v7, v5, Laawz;->b:Laaxe;

    .line 567
    .line 568
    check-cast v7, Lxql;

    .line 569
    .line 570
    iget v8, v7, Lxql;->b:I

    .line 571
    .line 572
    or-int/lit8 v8, v8, 0x4

    .line 573
    .line 574
    iput v8, v7, Lxql;->b:I

    .line 575
    .line 576
    iput v6, v7, Lxql;->e:I

    .line 577
    .line 578
    invoke-virtual {v5}, Laawz;->J()Laaxe;

    .line 579
    .line 580
    .line 581
    move-result-object v5

    .line 582
    check-cast v5, Lxql;

    .line 583
    .line 584
    invoke-virtual {v4}, Laawz;->O()V

    .line 585
    .line 586
    .line 587
    iget-object v6, v4, Laawz;->b:Laaxe;

    .line 588
    .line 589
    check-cast v6, Lxqp;

    .line 590
    .line 591
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 592
    .line 593
    .line 594
    iput-object v5, v6, Lxqp;->f:Lxql;

    .line 595
    .line 596
    iget v5, v6, Lxqp;->b:I

    .line 597
    .line 598
    or-int/2addr v5, v1

    .line 599
    iput v5, v6, Lxqp;->b:I

    .line 600
    .line 601
    invoke-virtual {v4}, Laawz;->J()Laaxe;

    .line 602
    .line 603
    .line 604
    move-result-object v1

    .line 605
    new-array v4, v3, [Ljava/lang/Object;

    .line 606
    .line 607
    aput-object v1, v4, v2

    .line 608
    .line 609
    iget-object v1, p1, Ljmo;->g:Lqhw;

    .line 610
    .line 611
    invoke-interface {v1, v0, v4}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 612
    .line 613
    .line 614
    invoke-virtual {p0}, Lgqs;->a()Ljava/lang/String;

    .line 615
    .line 616
    .line 617
    move-result-object v0

    .line 618
    invoke-virtual {p1, v0, p0, v3}, Ljmo;->y(Ljava/lang/String;Lgqs;Z)V

    .line 619
    .line 620
    .line 621
    return-void

    .line 622
    :pswitch_f
    iget-object p1, p0, Ljdi;->b:Ljava/lang/Object;

    .line 623
    .line 624
    move-object v0, p1

    .line 625
    check-cast v0, Lku;

    .line 626
    .line 627
    invoke-virtual {v0}, Lku;->b()I

    .line 628
    .line 629
    .line 630
    move-result v0

    .line 631
    const/4 v1, -0x1

    .line 632
    if-eq v0, v1, :cond_8

    .line 633
    .line 634
    iget-object p0, p0, Ljdi;->a:Ljava/lang/Object;

    .line 635
    .line 636
    check-cast p1, Ljjh;

    .line 637
    .line 638
    iget-object p1, p1, Ljjh;->s:Ljava/util/function/BiConsumer;

    .line 639
    .line 640
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 641
    .line 642
    .line 643
    move-result-object v0

    .line 644
    invoke-static {p1, v0, p0}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/BiConsumer;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 645
    .line 646
    .line 647
    return-void

    .line 648
    :pswitch_10
    iget-object p1, p0, Ljdi;->a:Ljava/lang/Object;

    .line 649
    .line 650
    move-object v0, p1

    .line 651
    check-cast v0, Lku;

    .line 652
    .line 653
    invoke-virtual {v0}, Lku;->b()I

    .line 654
    .line 655
    .line 656
    move-result v0

    .line 657
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 658
    .line 659
    .line 660
    move-result-object v0

    .line 661
    check-cast p1, Ljjf;

    .line 662
    .line 663
    iget-object p1, p1, Ljjf;->s:Ljava/util/function/BiConsumer;

    .line 664
    .line 665
    iget-object p0, p0, Ljdi;->b:Ljava/lang/Object;

    .line 666
    .line 667
    invoke-static {p1, p0, v0}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/BiConsumer;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 668
    .line 669
    .line 670
    return-void

    .line 671
    :pswitch_11
    iget-object p1, p0, Ljdi;->a:Ljava/lang/Object;

    .line 672
    .line 673
    iget-object p0, p0, Ljdi;->b:Ljava/lang/Object;

    .line 674
    .line 675
    check-cast p0, Ljiu;

    .line 676
    .line 677
    iget-object p0, p0, Ljiu;->e:Ljava/util/function/Consumer;

    .line 678
    .line 679
    invoke-static {p0, p1}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Consumer;Ljava/lang/Object;)V

    .line 680
    .line 681
    .line 682
    return-void

    .line 683
    :pswitch_12
    iget-object p1, p0, Ljdi;->b:Ljava/lang/Object;

    .line 684
    .line 685
    check-cast p1, Ljcu;

    .line 686
    .line 687
    iget-object v0, p1, Ljcu;->d:Ljdn;

    .line 688
    .line 689
    iget-object p0, p0, Ljdi;->a:Ljava/lang/Object;

    .line 690
    .line 691
    check-cast p0, Ljda;

    .line 692
    .line 693
    iget-object v1, p0, Ljda;->a:Ljbw;

    .line 694
    .line 695
    iget-object v2, p1, Ljcu;->l:Landroid/view/inputmethod/EditorInfo;

    .line 696
    .line 697
    iget-object p1, p1, Ljcu;->c:Lpnq;

    .line 698
    .line 699
    new-instance v3, Lirf;

    .line 700
    .line 701
    const/16 v4, 0x12

    .line 702
    .line 703
    invoke-direct {v3, p1, v4}, Lirf;-><init>(Ljava/lang/Object;I)V

    .line 704
    .line 705
    .line 706
    iget-object p0, p0, Ljda;->b:Lxqo;

    .line 707
    .line 708
    invoke-interface {v0, v1, v2, v3, p0}, Ljdn;->a(Ljbw;Landroid/view/inputmethod/EditorInfo;Ljava/util/function/Consumer;Lxqo;)V

    .line 709
    .line 710
    .line 711
    goto :goto_3

    .line 712
    :pswitch_13
    iget-object p1, p0, Ljdi;->a:Ljava/lang/Object;

    .line 713
    .line 714
    check-cast p1, Ljdj;

    .line 715
    .line 716
    iget-object v0, p1, Ljdj;->u:Ljava/util/function/Supplier;

    .line 717
    .line 718
    invoke-static {v0}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Supplier;)Ljava/lang/Object;

    .line 719
    .line 720
    .line 721
    move-result-object v0

    .line 722
    const-string v1, "get(...)"

    .line 723
    .line 724
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 725
    .line 726
    .line 727
    check-cast v0, Landroid/view/inputmethod/EditorInfo;

    .line 728
    .line 729
    iget-object v1, p0, Ljdi;->b:Ljava/lang/Object;

    .line 730
    .line 731
    const-string p0, "sticker"

    .line 732
    .line 733
    invoke-static {v1, p0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 734
    .line 735
    .line 736
    const-string p0, "editorInfo"

    .line 737
    .line 738
    invoke-static {v0, p0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 739
    .line 740
    .line 741
    :goto_1
    iget-object p0, p1, Ljdj;->s:Ljdn;

    .line 742
    .line 743
    check-cast p0, Ljdt;

    .line 744
    .line 745
    iget-object v2, p0, Ljdt;->i:Ladjd;

    .line 746
    .line 747
    invoke-virtual {v2}, Ladjd;->c()Ljava/lang/Object;

    .line 748
    .line 749
    .line 750
    move-result-object v4

    .line 751
    move-object v5, v4

    .line 752
    check-cast v5, Ljdf;

    .line 753
    .line 754
    iget-object v6, v5, Ljdf;->b:Ljde;

    .line 755
    .line 756
    invoke-virtual {v6}, Ljde;->ordinal()I

    .line 757
    .line 758
    .line 759
    move-result v6

    .line 760
    if-eqz v6, :cond_6

    .line 761
    .line 762
    if-ne v6, v3, :cond_5

    .line 763
    .line 764
    instance-of v6, v1, Ljbu;

    .line 765
    .line 766
    if-eqz v6, :cond_4

    .line 767
    .line 768
    move-object v6, v1

    .line 769
    check-cast v6, Ljbu;

    .line 770
    .line 771
    invoke-static {v5, v6}, Ljdt;->b(Ljdf;Ljbu;)Ljdf;

    .line 772
    .line 773
    .line 774
    move-result-object v5

    .line 775
    goto :goto_2

    .line 776
    :cond_4
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 777
    .line 778
    const-string p1, "Check failed."

    .line 779
    .line 780
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 781
    .line 782
    .line 783
    throw p0

    .line 784
    :cond_5
    new-instance p0, Lacti;

    .line 785
    .line 786
    invoke-direct {p0}, Lacti;-><init>()V

    .line 787
    .line 788
    .line 789
    throw p0

    .line 790
    :cond_6
    :goto_2
    invoke-virtual {v2, v4, v5}, Ladjd;->f(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 791
    .line 792
    .line 793
    move-result v2

    .line 794
    if-eqz v2, :cond_7

    .line 795
    .line 796
    iget-object v2, v5, Ljdf;->b:Ljde;

    .line 797
    .line 798
    sget-object v3, Ljde;->a:Ljde;

    .line 799
    .line 800
    if-ne v2, v3, :cond_8

    .line 801
    .line 802
    iget-object p1, p1, Ljdj;->t:Ljava/util/function/Consumer;

    .line 803
    .line 804
    sget-object v2, Lxqo;->b:Lxqo;

    .line 805
    .line 806
    invoke-virtual {p0, v1, v0, p1, v2}, Ljdt;->a(Ljbw;Landroid/view/inputmethod/EditorInfo;Ljava/util/function/Consumer;Lxqo;)V

    .line 807
    .line 808
    .line 809
    goto :goto_3

    .line 810
    :cond_7
    goto :goto_1

    .line 811
    :cond_8
    :goto_3
    return-void

    .line 812
    nop

    .line 813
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
