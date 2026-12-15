.class public final synthetic Lloq;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lllv;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Lloq;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lloq;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;Ljava/lang/Object;)V
    .locals 4

    .line 1
    iget v0, p0, Lloq;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/4 v2, 0x1

    .line 5
    packed-switch v0, :pswitch_data_0

    .line 6
    .line 7
    .line 8
    check-cast p1, Lmjp;

    .line 9
    .line 10
    iget-object p0, p0, Lloq;->a:Ljava/lang/Object;

    .line 11
    .line 12
    new-instance v0, Lmix;

    .line 13
    .line 14
    check-cast p0, Lmja;

    .line 15
    .line 16
    check-cast p2, Llhc;

    .line 17
    .line 18
    invoke-direct {v0, p0, p2}, Lmix;-><init>(Lmja;Llhc;)V

    .line 19
    .line 20
    .line 21
    invoke-virtual {p1}, Llmj;->u()Landroid/os/IInterface;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    check-cast p0, Lmjk;

    .line 26
    .line 27
    invoke-virtual {p0}, Lemk;->a()Landroid/os/Parcel;

    .line 28
    .line 29
    .line 30
    move-result-object p1

    .line 31
    sget p2, Lemm;->a:I

    .line 32
    .line 33
    invoke-virtual {p1, v0}, Landroid/os/Parcel;->writeStrongBinder(Landroid/os/IBinder;)V

    .line 34
    .line 35
    .line 36
    const/4 p2, 0x2

    .line 37
    invoke-virtual {p0, p2, p1}, Lemk;->C(ILandroid/os/Parcel;)V

    .line 38
    .line 39
    .line 40
    return-void

    .line 41
    :pswitch_0
    check-cast p1, Lmjp;

    .line 42
    .line 43
    iget-object p0, p0, Lloq;->a:Ljava/lang/Object;

    .line 44
    .line 45
    new-instance v0, Lmiz;

    .line 46
    .line 47
    move-object v2, p0

    .line 48
    check-cast v2, Lmja;

    .line 49
    .line 50
    check-cast p2, Llhc;

    .line 51
    .line 52
    invoke-direct {v0, v2, p2}, Lmiz;-><init>(Lmja;Llhc;)V

    .line 53
    .line 54
    .line 55
    check-cast p0, Lljl;

    .line 56
    .line 57
    iget-object p0, p0, Lljl;->e:Lljd;

    .line 58
    .line 59
    check-cast p0, Lmje;

    .line 60
    .line 61
    iget-object p0, p0, Lmje;->b:Lmjj;

    .line 62
    .line 63
    invoke-virtual {p1, p0, v1, v0}, Lmjp;->J(Lmjj;Lmjj;Llkm;)V

    .line 64
    .line 65
    .line 66
    return-void

    .line 67
    :pswitch_1
    check-cast p1, Lmip;

    .line 68
    .line 69
    iget-object p0, p0, Lloq;->a:Ljava/lang/Object;

    .line 70
    .line 71
    new-instance v0, Lenj;

    .line 72
    .line 73
    check-cast p0, Lmhs;

    .line 74
    .line 75
    check-cast p2, Llhc;

    .line 76
    .line 77
    const/16 v1, 0x8

    .line 78
    .line 79
    invoke-direct {v0, p0, p2, v1}, Lenj;-><init>(Lmhs;Llhc;I)V

    .line 80
    .line 81
    .line 82
    invoke-virtual {p1}, Llmj;->u()Landroid/os/IInterface;

    .line 83
    .line 84
    .line 85
    move-result-object p0

    .line 86
    check-cast p0, Lmhw;

    .line 87
    .line 88
    iget-object p1, p1, Llmj;->a:Landroid/content/Context;

    .line 89
    .line 90
    invoke-static {p1}, Lqua;->r(Landroid/content/Context;)Lljg;

    .line 91
    .line 92
    .line 93
    move-result-object p1

    .line 94
    invoke-virtual {p0}, Lemk;->a()Landroid/os/Parcel;

    .line 95
    .line 96
    .line 97
    move-result-object p2

    .line 98
    invoke-static {p2, v0}, Lemm;->d(Landroid/os/Parcel;Landroid/os/IInterface;)V

    .line 99
    .line 100
    .line 101
    invoke-static {p2, p1}, Lemm;->c(Landroid/os/Parcel;Landroid/os/Parcelable;)V

    .line 102
    .line 103
    .line 104
    const/4 p1, 0x4

    .line 105
    invoke-virtual {p0, p1, p2}, Lemk;->C(ILandroid/os/Parcel;)V

    .line 106
    .line 107
    .line 108
    return-void

    .line 109
    :pswitch_2
    check-cast p1, Lmip;

    .line 110
    .line 111
    iget-object p0, p0, Lloq;->a:Ljava/lang/Object;

    .line 112
    .line 113
    new-instance v0, Lenj;

    .line 114
    .line 115
    check-cast p0, Lmhs;

    .line 116
    .line 117
    check-cast p2, Llhc;

    .line 118
    .line 119
    const/16 v3, 0x9

    .line 120
    .line 121
    invoke-direct {v0, p0, p2, v3, v1}, Lenj;-><init>(Lmhs;Llhc;I[B)V

    .line 122
    .line 123
    .line 124
    invoke-virtual {p1}, Llmj;->u()Landroid/os/IInterface;

    .line 125
    .line 126
    .line 127
    move-result-object p0

    .line 128
    check-cast p0, Lmhw;

    .line 129
    .line 130
    iget-object p1, p1, Llmj;->a:Landroid/content/Context;

    .line 131
    .line 132
    invoke-static {p1}, Lqua;->r(Landroid/content/Context;)Lljg;

    .line 133
    .line 134
    .line 135
    move-result-object p1

    .line 136
    invoke-virtual {p0}, Lemk;->a()Landroid/os/Parcel;

    .line 137
    .line 138
    .line 139
    move-result-object p2

    .line 140
    invoke-static {p2, v0}, Lemm;->d(Landroid/os/Parcel;Landroid/os/IInterface;)V

    .line 141
    .line 142
    .line 143
    invoke-static {p2, p1}, Lemm;->c(Landroid/os/Parcel;Landroid/os/Parcelable;)V

    .line 144
    .line 145
    .line 146
    invoke-virtual {p0, v2, p2}, Lemk;->C(ILandroid/os/Parcel;)V

    .line 147
    .line 148
    .line 149
    return-void

    .line 150
    :pswitch_3
    check-cast p1, Lmfq;

    .line 151
    .line 152
    invoke-virtual {p1}, Llmj;->u()Landroid/os/IInterface;

    .line 153
    .line 154
    .line 155
    move-result-object v0

    .line 156
    check-cast v0, Lmfp;

    .line 157
    .line 158
    iget-object p0, p0, Lloq;->a:Ljava/lang/Object;

    .line 159
    .line 160
    new-instance v1, Lmfk;

    .line 161
    .line 162
    check-cast p0, Lmfl;

    .line 163
    .line 164
    check-cast p2, Llhc;

    .line 165
    .line 166
    invoke-direct {v1, p0, p2}, Lmfk;-><init>(Lmfl;Llhc;)V

    .line 167
    .line 168
    .line 169
    iget-object p0, p1, Llmj;->a:Landroid/content/Context;

    .line 170
    .line 171
    invoke-static {p0}, Lqua;->q(Landroid/content/Context;)Lljg;

    .line 172
    .line 173
    .line 174
    move-result-object p0

    .line 175
    invoke-virtual {v0}, Lemk;->a()Landroid/os/Parcel;

    .line 176
    .line 177
    .line 178
    move-result-object p1

    .line 179
    invoke-static {p1, v1}, Lemm;->d(Landroid/os/Parcel;Landroid/os/IInterface;)V

    .line 180
    .line 181
    .line 182
    invoke-static {p1, p0}, Lemm;->c(Landroid/os/Parcel;Landroid/os/Parcelable;)V

    .line 183
    .line 184
    .line 185
    invoke-virtual {v0, v2, p1}, Lemk;->D(ILandroid/os/Parcel;)V

    .line 186
    .line 187
    .line 188
    return-void

    .line 189
    :pswitch_4
    check-cast p1, Lmff;

    .line 190
    .line 191
    sget v0, Lmfb;->a:I

    .line 192
    .line 193
    new-instance v0, Lmfd;

    .line 194
    .line 195
    check-cast p2, Llhc;

    .line 196
    .line 197
    invoke-direct {v0, p2}, Lmfd;-><init>(Llhc;)V

    .line 198
    .line 199
    .line 200
    invoke-virtual {p1}, Llmj;->u()Landroid/os/IInterface;

    .line 201
    .line 202
    .line 203
    move-result-object p1

    .line 204
    check-cast p1, Lmfe;

    .line 205
    .line 206
    iget-object p0, p0, Lloq;->a:Ljava/lang/Object;

    .line 207
    .line 208
    check-cast p0, Laavp;

    .line 209
    .line 210
    invoke-virtual {p0}, Laavp;->j()[B

    .line 211
    .line 212
    .line 213
    move-result-object p0

    .line 214
    invoke-virtual {p1}, Lemk;->a()Landroid/os/Parcel;

    .line 215
    .line 216
    .line 217
    move-result-object p2

    .line 218
    sget v1, Lemm;->a:I

    .line 219
    .line 220
    invoke-virtual {p2, v0}, Landroid/os/Parcel;->writeStrongBinder(Landroid/os/IBinder;)V

    .line 221
    .line 222
    .line 223
    invoke-virtual {p2, p0}, Landroid/os/Parcel;->writeByteArray([B)V

    .line 224
    .line 225
    .line 226
    const/16 p0, 0x1f

    .line 227
    .line 228
    invoke-virtual {p1, p0, p2}, Lemk;->C(ILandroid/os/Parcel;)V

    .line 229
    .line 230
    .line 231
    return-void

    .line 232
    :pswitch_5
    check-cast p1, Lmff;

    .line 233
    .line 234
    sget v0, Lmfb;->a:I

    .line 235
    .line 236
    new-instance v0, Lmfd;

    .line 237
    .line 238
    check-cast p2, Llhc;

    .line 239
    .line 240
    invoke-direct {v0, p2}, Lmfd;-><init>(Llhc;)V

    .line 241
    .line 242
    .line 243
    invoke-virtual {p1}, Llmj;->u()Landroid/os/IInterface;

    .line 244
    .line 245
    .line 246
    move-result-object p1

    .line 247
    check-cast p1, Lmfe;

    .line 248
    .line 249
    invoke-virtual {p1}, Lemk;->a()Landroid/os/Parcel;

    .line 250
    .line 251
    .line 252
    move-result-object p2

    .line 253
    sget v1, Lemm;->a:I

    .line 254
    .line 255
    invoke-virtual {p2, v0}, Landroid/os/Parcel;->writeStrongBinder(Landroid/os/IBinder;)V

    .line 256
    .line 257
    .line 258
    iget-object p0, p0, Lloq;->a:Ljava/lang/Object;

    .line 259
    .line 260
    check-cast p0, Ljava/lang/String;

    .line 261
    .line 262
    invoke-virtual {p2, p0}, Landroid/os/Parcel;->writeString(Ljava/lang/String;)V

    .line 263
    .line 264
    .line 265
    const/4 p0, 0x5

    .line 266
    invoke-virtual {p1, p0, p2}, Lemk;->C(ILandroid/os/Parcel;)V

    .line 267
    .line 268
    .line 269
    return-void

    .line 270
    :pswitch_6
    check-cast p1, Lmff;

    .line 271
    .line 272
    invoke-virtual {p1}, Llmj;->u()Landroid/os/IInterface;

    .line 273
    .line 274
    .line 275
    move-result-object p1

    .line 276
    check-cast p1, Lmfe;

    .line 277
    .line 278
    iget-object p0, p0, Lloq;->a:Ljava/lang/Object;

    .line 279
    .line 280
    new-instance v0, Lenj;

    .line 281
    .line 282
    check-cast p0, Lmfb;

    .line 283
    .line 284
    check-cast p2, Llhc;

    .line 285
    .line 286
    const/4 v1, 0x7

    .line 287
    invoke-direct {v0, p0, p2, v1}, Lenj;-><init>(Lmfb;Llhc;I)V

    .line 288
    .line 289
    .line 290
    invoke-virtual {p1}, Lemk;->a()Landroid/os/Parcel;

    .line 291
    .line 292
    .line 293
    move-result-object p0

    .line 294
    sget p2, Lemm;->a:I

    .line 295
    .line 296
    invoke-virtual {p0, v0}, Landroid/os/Parcel;->writeStrongBinder(Landroid/os/IBinder;)V

    .line 297
    .line 298
    .line 299
    const/16 p2, 0x1b

    .line 300
    .line 301
    invoke-virtual {p1, p2, p0}, Lemk;->C(ILandroid/os/Parcel;)V

    .line 302
    .line 303
    .line 304
    goto :goto_0

    .line 305
    :pswitch_7
    check-cast p1, Lmee;

    .line 306
    .line 307
    invoke-virtual {p1}, Llmj;->u()Landroid/os/IInterface;

    .line 308
    .line 309
    .line 310
    move-result-object v0

    .line 311
    check-cast v0, Lmea;

    .line 312
    .line 313
    new-instance v1, Lmed;

    .line 314
    .line 315
    check-cast p2, Llhc;

    .line 316
    .line 317
    invoke-direct {v1, p2}, Lmed;-><init>(Llhc;)V

    .line 318
    .line 319
    .line 320
    iget-object p1, p1, Llmj;->a:Landroid/content/Context;

    .line 321
    .line 322
    invoke-static {p1}, Lqua;->q(Landroid/content/Context;)Lljg;

    .line 323
    .line 324
    .line 325
    move-result-object p1

    .line 326
    invoke-virtual {v0}, Lemk;->a()Landroid/os/Parcel;

    .line 327
    .line 328
    .line 329
    move-result-object p2

    .line 330
    iget-object p0, p0, Lloq;->a:Ljava/lang/Object;

    .line 331
    .line 332
    check-cast p0, [B

    .line 333
    .line 334
    invoke-virtual {p2, p0}, Landroid/os/Parcel;->writeByteArray([B)V

    .line 335
    .line 336
    .line 337
    invoke-static {p2, v1}, Lemm;->d(Landroid/os/Parcel;Landroid/os/IInterface;)V

    .line 338
    .line 339
    .line 340
    invoke-static {p2, p1}, Lemm;->c(Landroid/os/Parcel;Landroid/os/Parcelable;)V

    .line 341
    .line 342
    .line 343
    const/16 p0, 0x8a

    .line 344
    .line 345
    invoke-virtual {v0, p0, p2}, Lemk;->C(ILandroid/os/Parcel;)V

    .line 346
    .line 347
    .line 348
    goto :goto_0

    .line 349
    :pswitch_8
    check-cast p1, Lloj;

    .line 350
    .line 351
    sget v0, Llop;->a:I

    .line 352
    .line 353
    invoke-virtual {p1}, Llmj;->u()Landroid/os/IInterface;

    .line 354
    .line 355
    .line 356
    move-result-object p1

    .line 357
    check-cast p1, Llol;

    .line 358
    .line 359
    invoke-virtual {p1}, Lemk;->a()Landroid/os/Parcel;

    .line 360
    .line 361
    .line 362
    move-result-object v0

    .line 363
    iget-object p0, p0, Lloq;->a:Ljava/lang/Object;

    .line 364
    .line 365
    invoke-static {v0, p0}, Lemm;->c(Landroid/os/Parcel;Landroid/os/Parcelable;)V

    .line 366
    .line 367
    .line 368
    invoke-virtual {p1, v2, v0}, Lemk;->D(ILandroid/os/Parcel;)V

    .line 369
    .line 370
    .line 371
    check-cast p2, Llhc;

    .line 372
    .line 373
    invoke-virtual {p2, v1}, Llhc;->l(Ljava/lang/Object;)V

    .line 374
    .line 375
    .line 376
    goto :goto_0

    .line 377
    :pswitch_9
    check-cast p1, Llok;

    .line 378
    .line 379
    sget v0, Llos;->a:I

    .line 380
    .line 381
    invoke-virtual {p1}, Llmj;->u()Landroid/os/IInterface;

    .line 382
    .line 383
    .line 384
    move-result-object p1

    .line 385
    check-cast p1, Llon;

    .line 386
    .line 387
    invoke-virtual {p1}, Lemk;->a()Landroid/os/Parcel;

    .line 388
    .line 389
    .line 390
    move-result-object v0

    .line 391
    iget-object p0, p0, Lloq;->a:Ljava/lang/Object;

    .line 392
    .line 393
    invoke-static {v0, p0}, Lemm;->c(Landroid/os/Parcel;Landroid/os/Parcelable;)V

    .line 394
    .line 395
    .line 396
    invoke-virtual {p1, v2, v0}, Lemk;->D(ILandroid/os/Parcel;)V

    .line 397
    .line 398
    .line 399
    check-cast p2, Llhc;

    .line 400
    .line 401
    invoke-virtual {p2, v1}, Llhc;->l(Ljava/lang/Object;)V

    .line 402
    .line 403
    .line 404
    :goto_0
    return-void

    .line 405
    :pswitch_data_0
    .packed-switch 0x0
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
