.class public final Lenj;
.super Leml;
.source "PG"

# interfaces
.implements Landroid/os/IInterface;


# instance fields
.field private final synthetic $cid:I

.field final synthetic a:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Ladby;I)V
    .locals 0

    .line 20
    iput p2, p0, Lenj;->$cid:I

    iput-object p1, p0, Lenj;->a:Ljava/lang/Object;

    const-string p1, "com.google.android.apps.pixel.merlin.tiktok.mythweaver.aidl.IMythweaverFetchContentCallback"

    invoke-direct {p0, p1}, Leml;-><init>(Ljava/lang/String;)V

    return-void
.end method

.method public constructor <init>(Lepz;I)V
    .locals 0

    .line 1
    iput p2, p0, Lenj;->$cid:I

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lenj;->a:Ljava/lang/Object;

    .line 7
    .line 8
    const-string p1, "com.google.android.apps.aicore.aidl.IAiCoreServiceProviderCallback"

    .line 9
    .line 10
    invoke-direct {p0, p1}, Leml;-><init>(Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    return-void
.end method

.method public constructor <init>(Leqv;Leqh;I)V
    .locals 0

    .line 14
    iput p3, p0, Lenj;->$cid:I

    iput-object p2, p0, Lenj;->a:Ljava/lang/Object;

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    const-string p1, "com.google.android.apps.aicore.aidl.ILLMResultWithInfoCallback"

    .line 15
    invoke-direct {p0, p1}, Leml;-><init>(Ljava/lang/String;)V

    return-void
.end method

.method public constructor <init>(Lerq;Leqh;I)V
    .locals 0

    .line 16
    iput p3, p0, Lenj;->$cid:I

    iput-object p2, p0, Lenj;->a:Ljava/lang/Object;

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    const-string p1, "com.google.android.apps.aicore.aidl.IMagicRewriteResultCallback"

    .line 17
    invoke-direct {p0, p1}, Leml;-><init>(Ljava/lang/String;)V

    return-void
.end method

.method public constructor <init>(Lesd;Leqh;I)V
    .locals 0

    .line 18
    iput p3, p0, Lenj;->$cid:I

    iput-object p2, p0, Lenj;->a:Ljava/lang/Object;

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    const-string p1, "com.google.android.apps.aicore.aidl.ITextEmbeddingResultCallback"

    .line 19
    invoke-direct {p0, p1}, Leml;-><init>(Ljava/lang/String;)V

    return-void
.end method

.method public constructor <init>(Lkxb;I)V
    .locals 0

    .line 21
    iput p2, p0, Lenj;->$cid:I

    iput-object p1, p0, Lenj;->a:Ljava/lang/Object;

    const-string p1, "com.google.android.apps.pixel.merlin.tiktok.mythweaver.aidl.IMythweaverServiceProviderCallback"

    invoke-direct {p0, p1}, Leml;-><init>(Ljava/lang/String;)V

    return-void
.end method

.method public constructor <init>(Lmfb;Llhc;I)V
    .locals 0

    .line 22
    iput p3, p0, Lenj;->$cid:I

    iput-object p2, p0, Lenj;->a:Ljava/lang/Object;

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    const-string p1, "com.google.android.gms.phenotype.internal.IGetStorageInfoCallbacks"

    .line 23
    invoke-direct {p0, p1}, Leml;-><init>(Ljava/lang/String;)V

    return-void
.end method

.method public constructor <init>(Lmhs;Llhc;I)V
    .locals 0

    .line 26
    iput p3, p0, Lenj;->$cid:I

    iput-object p2, p0, Lenj;->a:Ljava/lang/Object;

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    const-string p1, "com.google.android.gms.time.trustedtime.internal.IOnLatestTimeSignalCallback"

    .line 27
    invoke-direct {p0, p1}, Leml;-><init>(Ljava/lang/String;)V

    return-void
.end method

.method public constructor <init>(Lmhs;Llhc;I[B)V
    .locals 0

    .line 24
    iput p3, p0, Lenj;->$cid:I

    iput-object p2, p0, Lenj;->a:Ljava/lang/Object;

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    const-string p1, "com.google.android.gms.time.trustedtime.internal.IOnRetrieveGlobalStateCallback"

    .line 25
    invoke-direct {p0, p1}, Leml;-><init>(Ljava/lang/String;)V

    return-void
.end method

.method public constructor <init>(Lnyc;I)V
    .locals 0

    .line 28
    iput p2, p0, Lenj;->$cid:I

    iput-object p1, p0, Lenj;->a:Ljava/lang/Object;

    const-string p1, "com.google.android.apps.miphone.astrea.conversationid.service.aidl.IConversationIdListener"

    invoke-direct {p0, p1}, Leml;-><init>(Ljava/lang/String;)V

    return-void
.end method


# virtual methods
.method protected final B(ILandroid/os/Parcel;Landroid/os/Parcel;)Z
    .locals 18

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    move/from16 v0, p1

    .line 4
    .line 5
    move-object/from16 v2, p2

    .line 6
    .line 7
    iget v3, v1, Lenj;->$cid:I

    .line 8
    .line 9
    const/4 v4, 0x4

    .line 10
    const/4 v5, 0x3

    .line 11
    const/4 v6, 0x0

    .line 12
    const/4 v7, 0x2

    .line 13
    const/4 v8, 0x0

    .line 14
    const/4 v9, 0x1

    .line 15
    packed-switch v3, :pswitch_data_0

    .line 16
    .line 17
    .line 18
    if-ne v0, v9, :cond_1f

    .line 19
    .line 20
    sget-object v0, Lcom/google/android/gms/common/api/Status;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 21
    .line 22
    invoke-static {v2, v0}, Lemm;->a(Landroid/os/Parcel;Landroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 23
    .line 24
    .line 25
    move-result-object v0

    .line 26
    check-cast v0, Lcom/google/android/gms/common/api/Status;

    .line 27
    .line 28
    sget-object v3, Lmhj;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 29
    .line 30
    invoke-static {v2, v3}, Lemm;->a(Landroid/os/Parcel;Landroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 31
    .line 32
    .line 33
    move-result-object v3

    .line 34
    check-cast v3, Lmhj;

    .line 35
    .line 36
    sget-object v4, Lljg;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 37
    .line 38
    invoke-static {v2, v4}, Lemm;->a(Landroid/os/Parcel;Landroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 39
    .line 40
    .line 41
    move-result-object v4

    .line 42
    check-cast v4, Lljg;

    .line 43
    .line 44
    invoke-static {v2}, Lemm;->b(Landroid/os/Parcel;)V

    .line 45
    .line 46
    .line 47
    iget-object v1, v1, Lenj;->a:Ljava/lang/Object;

    .line 48
    .line 49
    check-cast v1, Llhc;

    .line 50
    .line 51
    invoke-static {v0, v3, v1, v4}, Llqe;->aC(Lcom/google/android/gms/common/api/Status;Ljava/lang/Object;Llhc;Lljg;)V

    .line 52
    .line 53
    .line 54
    goto/16 :goto_e

    .line 55
    .line 56
    :pswitch_0
    if-ne v0, v9, :cond_20

    .line 57
    .line 58
    sget-object v0, Lcom/google/android/gms/common/api/Status;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 59
    .line 60
    invoke-static {v2, v0}, Lemm;->a(Landroid/os/Parcel;Landroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 61
    .line 62
    .line 63
    move-result-object v0

    .line 64
    check-cast v0, Lcom/google/android/gms/common/api/Status;

    .line 65
    .line 66
    sget-object v3, Lmhm;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 67
    .line 68
    invoke-static {v2, v3}, Lemm;->a(Landroid/os/Parcel;Landroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 69
    .line 70
    .line 71
    move-result-object v3

    .line 72
    check-cast v3, Lmhm;

    .line 73
    .line 74
    sget-object v4, Lljg;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 75
    .line 76
    invoke-static {v2, v4}, Lemm;->a(Landroid/os/Parcel;Landroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 77
    .line 78
    .line 79
    move-result-object v4

    .line 80
    check-cast v4, Lljg;

    .line 81
    .line 82
    invoke-static {v2}, Lemm;->b(Landroid/os/Parcel;)V

    .line 83
    .line 84
    .line 85
    iget-object v1, v1, Lenj;->a:Ljava/lang/Object;

    .line 86
    .line 87
    check-cast v1, Llhc;

    .line 88
    .line 89
    invoke-static {v0, v3, v1, v4}, Llqe;->aC(Lcom/google/android/gms/common/api/Status;Ljava/lang/Object;Llhc;Lljg;)V

    .line 90
    .line 91
    .line 92
    goto/16 :goto_e

    .line 93
    .line 94
    :pswitch_1
    if-ne v0, v7, :cond_20

    .line 95
    .line 96
    sget-object v0, Lcom/google/android/gms/common/api/Status;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 97
    .line 98
    invoke-static {v2, v0}, Lemm;->a(Landroid/os/Parcel;Landroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 99
    .line 100
    .line 101
    move-result-object v0

    .line 102
    check-cast v0, Lcom/google/android/gms/common/api/Status;

    .line 103
    .line 104
    invoke-virtual {v2}, Landroid/os/Parcel;->createByteArray()[B

    .line 105
    .line 106
    .line 107
    move-result-object v3

    .line 108
    invoke-static {v2}, Lemm;->b(Landroid/os/Parcel;)V

    .line 109
    .line 110
    .line 111
    invoke-virtual {v0}, Lcom/google/android/gms/common/api/Status;->b()Z

    .line 112
    .line 113
    .line 114
    move-result v2

    .line 115
    if-eqz v2, :cond_0

    .line 116
    .line 117
    :try_start_0
    sget-object v2, Laawt;->a:Laawt;

    .line 118
    .line 119
    sget-object v4, Lvea;->a:Lvea;

    .line 120
    .line 121
    array-length v5, v3

    .line 122
    invoke-static {v4, v3, v8, v5, v2}, Laaxe;->A(Laaxe;[BIILaawt;)Laaxe;

    .line 123
    .line 124
    .line 125
    move-result-object v2

    .line 126
    invoke-static {v2}, Laaxe;->S(Laaxe;)V

    .line 127
    .line 128
    .line 129
    check-cast v2, Lvea;
    :try_end_0
    .catch Laaya; {:try_start_0 .. :try_end_0} :catch_0

    .line 130
    .line 131
    iget-object v1, v1, Lenj;->a:Ljava/lang/Object;

    .line 132
    .line 133
    check-cast v1, Llhc;

    .line 134
    .line 135
    invoke-static {v0, v2, v1}, Llqe;->aD(Lcom/google/android/gms/common/api/Status;Ljava/lang/Object;Llhc;)V

    .line 136
    .line 137
    .line 138
    goto/16 :goto_e

    .line 139
    .line 140
    :catch_0
    move-exception v0

    .line 141
    iget-object v1, v1, Lenj;->a:Ljava/lang/Object;

    .line 142
    .line 143
    check-cast v1, Llhc;

    .line 144
    .line 145
    invoke-virtual {v1, v0}, Llhc;->k(Ljava/lang/Exception;)V

    .line 146
    .line 147
    .line 148
    goto/16 :goto_e

    .line 149
    .line 150
    :cond_0
    iget-object v1, v1, Lenj;->a:Ljava/lang/Object;

    .line 151
    .line 152
    check-cast v1, Llhc;

    .line 153
    .line 154
    invoke-static {v0, v6, v1}, Llqe;->aD(Lcom/google/android/gms/common/api/Status;Ljava/lang/Object;Llhc;)V

    .line 155
    .line 156
    .line 157
    goto/16 :goto_e

    .line 158
    .line 159
    :pswitch_2
    if-eq v0, v7, :cond_1

    .line 160
    .line 161
    if-ne v0, v5, :cond_20

    .line 162
    .line 163
    invoke-virtual {v2}, Landroid/os/Parcel;->readInt()I

    .line 164
    .line 165
    .line 166
    move-result v0

    .line 167
    invoke-static {v2}, Lemm;->b(Landroid/os/Parcel;)V

    .line 168
    .line 169
    .line 170
    iget-object v1, v1, Lenj;->a:Ljava/lang/Object;

    .line 171
    .line 172
    new-instance v2, Luei;

    .line 173
    .line 174
    check-cast v1, Lkxb;

    .line 175
    .line 176
    invoke-direct {v2, v0, v1, v6, v9}, Luei;-><init>(ILkxb;Lacvx;I)V

    .line 177
    .line 178
    .line 179
    iget-object v0, v1, Lkxb;->k:Lwin;

    .line 180
    .line 181
    iget-object v1, v1, Lkxb;->c:Ladci;

    .line 182
    .line 183
    invoke-static {v1, v0, v2}, Lwov;->g(Ladci;Lwin;Lacxw;)Ladco;

    .line 184
    .line 185
    .line 186
    goto :goto_1

    .line 187
    :cond_1
    invoke-virtual {v2}, Landroid/os/Parcel;->readStrongBinder()Landroid/os/IBinder;

    .line 188
    .line 189
    .line 190
    move-result-object v0

    .line 191
    if-nez v0, :cond_2

    .line 192
    .line 193
    move-object v3, v6

    .line 194
    goto :goto_0

    .line 195
    :cond_2
    const-string v3, "com.google.android.apps.pixel.merlin.tiktok.mythweaver.aidl.IMythweaverService"

    .line 196
    .line 197
    invoke-interface {v0, v3}, Landroid/os/IBinder;->queryLocalInterface(Ljava/lang/String;)Landroid/os/IInterface;

    .line 198
    .line 199
    .line 200
    move-result-object v3

    .line 201
    instance-of v4, v3, Lkwm;

    .line 202
    .line 203
    if-eqz v4, :cond_3

    .line 204
    .line 205
    check-cast v3, Lkwm;

    .line 206
    .line 207
    goto :goto_0

    .line 208
    :cond_3
    new-instance v3, Lkwm;

    .line 209
    .line 210
    invoke-direct {v3, v0}, Lkwm;-><init>(Landroid/os/IBinder;)V

    .line 211
    .line 212
    .line 213
    :goto_0
    invoke-static {v2}, Lemm;->b(Landroid/os/Parcel;)V

    .line 214
    .line 215
    .line 216
    const-string v0, "service"

    .line 217
    .line 218
    invoke-static {v3, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 219
    .line 220
    .line 221
    iget-object v0, v1, Lenj;->a:Ljava/lang/Object;

    .line 222
    .line 223
    new-instance v1, Lwi;

    .line 224
    .line 225
    check-cast v0, Lkxb;

    .line 226
    .line 227
    const/16 v2, 0x11

    .line 228
    .line 229
    invoke-direct {v1, v0, v3, v6, v2}, Lwi;-><init>(Lkxb;Lkwm;Lacvx;I)V

    .line 230
    .line 231
    .line 232
    iget-object v2, v0, Lkxb;->k:Lwin;

    .line 233
    .line 234
    iget-object v0, v0, Lkxb;->c:Ladci;

    .line 235
    .line 236
    invoke-static {v0, v2, v1}, Lwov;->g(Ladci;Lwin;Lacxw;)Ladco;

    .line 237
    .line 238
    .line 239
    :goto_1
    invoke-virtual/range {p3 .. p3}, Landroid/os/Parcel;->writeNoException()V

    .line 240
    .line 241
    .line 242
    goto/16 :goto_e

    .line 243
    .line 244
    :pswitch_3
    if-eq v0, v7, :cond_4

    .line 245
    .line 246
    if-ne v0, v5, :cond_20

    .line 247
    .line 248
    invoke-virtual {v2}, Landroid/os/Parcel;->readInt()I

    .line 249
    .line 250
    .line 251
    move-result v0

    .line 252
    invoke-static {v2}, Lemm;->b(Landroid/os/Parcel;)V

    .line 253
    .line 254
    .line 255
    iget-object v1, v1, Lenj;->a:Ljava/lang/Object;

    .line 256
    .line 257
    new-instance v2, Lkwq;

    .line 258
    .line 259
    invoke-direct {v2, v0}, Lkwq;-><init>(I)V

    .line 260
    .line 261
    .line 262
    check-cast v1, Ladef;

    .line 263
    .line 264
    invoke-virtual {v1, v2}, Ladef;->S(Ljava/lang/Object;)Z

    .line 265
    .line 266
    .line 267
    goto :goto_2

    .line 268
    :cond_4
    sget-object v0, Lkwp;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 269
    .line 270
    invoke-static {v2, v0}, Lemm;->a(Landroid/os/Parcel;Landroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 271
    .line 272
    .line 273
    move-result-object v0

    .line 274
    check-cast v0, Lkwp;

    .line 275
    .line 276
    invoke-static {v2}, Lemm;->b(Landroid/os/Parcel;)V

    .line 277
    .line 278
    .line 279
    const-string v2, "result"

    .line 280
    .line 281
    invoke-static {v0, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 282
    .line 283
    .line 284
    const-string v2, "parcelableResult"

    .line 285
    .line 286
    invoke-static {v0, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 287
    .line 288
    .line 289
    iget-object v0, v0, Lkwp;->a:Ljava/util/List;

    .line 290
    .line 291
    new-instance v2, Lkwr;

    .line 292
    .line 293
    invoke-direct {v2, v0}, Lkwr;-><init>(Ljava/util/List;)V

    .line 294
    .line 295
    .line 296
    iget-object v0, v1, Lenj;->a:Ljava/lang/Object;

    .line 297
    .line 298
    check-cast v0, Ladef;

    .line 299
    .line 300
    invoke-virtual {v0, v2}, Ladef;->S(Ljava/lang/Object;)Z

    .line 301
    .line 302
    .line 303
    :goto_2
    invoke-virtual/range {p3 .. p3}, Landroid/os/Parcel;->writeNoException()V

    .line 304
    .line 305
    .line 306
    goto/16 :goto_e

    .line 307
    .line 308
    :pswitch_4
    const-string v3, "AstreaConnection.kt"

    .line 309
    .line 310
    const-string v4, "com/google/android/libraries/inputmethod/conversationid/impl/AstreaConnection$listener$<anonymous>"

    .line 311
    .line 312
    if-eq v0, v9, :cond_5

    .line 313
    .line 314
    if-ne v0, v7, :cond_20

    .line 315
    .line 316
    invoke-static {}, Lnya;->r()V

    .line 317
    .line 318
    .line 319
    iget-object v0, v1, Lenj;->a:Ljava/lang/Object;

    .line 320
    .line 321
    sget-object v1, Lnyg;->b:Lnyg;

    .line 322
    .line 323
    new-array v2, v8, [Ljava/lang/Object;

    .line 324
    .line 325
    check-cast v0, Lnyc;

    .line 326
    .line 327
    iget-object v0, v0, Lnyc;->c:Lqhw;

    .line 328
    .line 329
    invoke-interface {v0, v1, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 330
    .line 331
    .line 332
    sget-object v1, Lnyb;->a:Lnyb;

    .line 333
    .line 334
    invoke-interface {v0, v1}, Lqhw;->j(Lqid;)V

    .line 335
    .line 336
    .line 337
    sget-object v0, Lnyc;->b:Lxhg;

    .line 338
    .line 339
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 340
    .line 341
    .line 342
    move-result-object v0

    .line 343
    const-string v1, "onExitConversation"

    .line 344
    .line 345
    const/16 v2, 0x4f

    .line 346
    .line 347
    invoke-interface {v0, v4, v1, v2, v3}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 348
    .line 349
    .line 350
    move-result-object v0

    .line 351
    check-cast v0, Lxhd;

    .line 352
    .line 353
    const-string v1, "exit"

    .line 354
    .line 355
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 356
    .line 357
    .line 358
    goto :goto_3

    .line 359
    :cond_5
    invoke-virtual {v2}, Landroid/os/Parcel;->readString()Ljava/lang/String;

    .line 360
    .line 361
    .line 362
    move-result-object v0

    .line 363
    invoke-static {v2}, Lemm;->b(Landroid/os/Parcel;)V

    .line 364
    .line 365
    .line 366
    const-string v2, "conversationId"

    .line 367
    .line 368
    invoke-static {v0, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 369
    .line 370
    .line 371
    invoke-static {v0}, Lnya;->s(Ljava/lang/String;)V

    .line 372
    .line 373
    .line 374
    iget-object v1, v1, Lenj;->a:Ljava/lang/Object;

    .line 375
    .line 376
    sget-object v2, Lnyg;->a:Lnyg;

    .line 377
    .line 378
    new-array v5, v8, [Ljava/lang/Object;

    .line 379
    .line 380
    check-cast v1, Lnyc;

    .line 381
    .line 382
    iget-object v1, v1, Lnyc;->c:Lqhw;

    .line 383
    .line 384
    invoke-interface {v1, v2, v5}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 385
    .line 386
    .line 387
    sget-object v2, Lnyg;->i:Lnyg;

    .line 388
    .line 389
    new-array v5, v9, [Ljava/lang/Object;

    .line 390
    .line 391
    aput-object v0, v5, v8

    .line 392
    .line 393
    invoke-interface {v1, v2, v5}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 394
    .line 395
    .line 396
    sget-object v2, Lnyb;->a:Lnyb;

    .line 397
    .line 398
    invoke-static {v0}, Lqih;->r(Ljava/lang/String;)Lqih;

    .line 399
    .line 400
    .line 401
    move-result-object v0

    .line 402
    invoke-interface {v1, v2, v0}, Lqhw;->i(Lqid;Lqih;)V

    .line 403
    .line 404
    .line 405
    sget-object v0, Lnyc;->b:Lxhg;

    .line 406
    .line 407
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 408
    .line 409
    .line 410
    move-result-object v0

    .line 411
    const-string v1, "onEnterConversation"

    .line 412
    .line 413
    const/16 v2, 0x48

    .line 414
    .line 415
    invoke-interface {v0, v4, v1, v2, v3}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 416
    .line 417
    .line 418
    move-result-object v0

    .line 419
    check-cast v0, Lxhd;

    .line 420
    .line 421
    const-string v1, "enter"

    .line 422
    .line 423
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 424
    .line 425
    .line 426
    :goto_3
    invoke-virtual/range {p3 .. p3}, Landroid/os/Parcel;->writeNoException()V

    .line 427
    .line 428
    .line 429
    goto/16 :goto_e

    .line 430
    .line 431
    :pswitch_5
    if-eq v0, v7, :cond_6

    .line 432
    .line 433
    if-ne v0, v5, :cond_20

    .line 434
    .line 435
    invoke-virtual {v2}, Landroid/os/Parcel;->readInt()I

    .line 436
    .line 437
    .line 438
    move-result v0

    .line 439
    invoke-static {v2}, Lemm;->b(Landroid/os/Parcel;)V

    .line 440
    .line 441
    .line 442
    iget-object v1, v1, Lenj;->a:Ljava/lang/Object;

    .line 443
    .line 444
    invoke-interface {v1, v0}, Leqh;->a(I)V

    .line 445
    .line 446
    .line 447
    goto/16 :goto_e

    .line 448
    .line 449
    :cond_6
    sget-object v0, Leot;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 450
    .line 451
    invoke-static {v2, v0}, Lemm;->a(Landroid/os/Parcel;Landroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 452
    .line 453
    .line 454
    move-result-object v0

    .line 455
    check-cast v0, Leot;

    .line 456
    .line 457
    invoke-static {v2}, Lemm;->b(Landroid/os/Parcel;)V

    .line 458
    .line 459
    .line 460
    if-eqz v0, :cond_a

    .line 461
    .line 462
    iget-object v0, v0, Leot;->a:Lwyx;

    .line 463
    .line 464
    if-eqz v0, :cond_a

    .line 465
    .line 466
    new-instance v2, Lwys;

    .line 467
    .line 468
    invoke-direct {v2, v4}, Lwym;-><init>(I)V

    .line 469
    .line 470
    .line 471
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 472
    .line 473
    .line 474
    move-result v3

    .line 475
    :goto_4
    if-ge v8, v3, :cond_9

    .line 476
    .line 477
    invoke-interface {v0, v8}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 478
    .line 479
    .line 480
    move-result-object v4

    .line 481
    check-cast v4, Leoq;

    .line 482
    .line 483
    if-nez v4, :cond_7

    .line 484
    .line 485
    move-object v4, v6

    .line 486
    goto :goto_5

    .line 487
    :cond_7
    iget-object v4, v4, Leoq;->a:[F

    .line 488
    .line 489
    :goto_5
    if-nez v4, :cond_8

    .line 490
    .line 491
    iget-object v0, v1, Lenj;->a:Ljava/lang/Object;

    .line 492
    .line 493
    invoke-interface {v0, v7}, Leqh;->a(I)V

    .line 494
    .line 495
    .line 496
    goto/16 :goto_e

    .line 497
    .line 498
    :cond_8
    new-instance v5, Leru;

    .line 499
    .line 500
    invoke-direct {v5, v4}, Leru;-><init>([F)V

    .line 501
    .line 502
    .line 503
    invoke-virtual {v2, v5}, Lwys;->h(Ljava/lang/Object;)V

    .line 504
    .line 505
    .line 506
    add-int/lit8 v8, v8, 0x1

    .line 507
    .line 508
    goto :goto_4

    .line 509
    :cond_9
    invoke-virtual {v2}, Lwys;->g()Lwyx;

    .line 510
    .line 511
    .line 512
    move-result-object v0

    .line 513
    new-instance v2, Lerx;

    .line 514
    .line 515
    invoke-static {v0}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 516
    .line 517
    .line 518
    move-result-object v0

    .line 519
    invoke-direct {v2, v0}, Lerx;-><init>(Lwyx;)V

    .line 520
    .line 521
    .line 522
    iget-object v0, v1, Lenj;->a:Ljava/lang/Object;

    .line 523
    .line 524
    invoke-interface {v0, v2}, Leqh;->c(Ljava/lang/Object;)V

    .line 525
    .line 526
    .line 527
    goto/16 :goto_e

    .line 528
    .line 529
    :cond_a
    iget-object v0, v1, Lenj;->a:Ljava/lang/Object;

    .line 530
    .line 531
    invoke-interface {v0, v7}, Leqh;->a(I)V

    .line 532
    .line 533
    .line 534
    goto/16 :goto_e

    .line 535
    .line 536
    :pswitch_6
    if-eq v0, v7, :cond_b

    .line 537
    .line 538
    if-ne v0, v5, :cond_20

    .line 539
    .line 540
    invoke-virtual {v2}, Landroid/os/Parcel;->readInt()I

    .line 541
    .line 542
    .line 543
    move-result v0

    .line 544
    invoke-static {v2}, Lemm;->b(Landroid/os/Parcel;)V

    .line 545
    .line 546
    .line 547
    iget-object v1, v1, Lenj;->a:Ljava/lang/Object;

    .line 548
    .line 549
    invoke-interface {v1, v0}, Leqh;->a(I)V

    .line 550
    .line 551
    .line 552
    goto/16 :goto_e

    .line 553
    .line 554
    :cond_b
    sget-object v0, Leoi;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 555
    .line 556
    invoke-static {v2, v0}, Lemm;->a(Landroid/os/Parcel;Landroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 557
    .line 558
    .line 559
    move-result-object v0

    .line 560
    check-cast v0, Leoi;

    .line 561
    .line 562
    invoke-static {v2}, Lemm;->b(Landroid/os/Parcel;)V

    .line 563
    .line 564
    .line 565
    new-instance v2, Lwys;

    .line 566
    .line 567
    invoke-direct {v2, v4}, Lwym;-><init>(I)V

    .line 568
    .line 569
    .line 570
    iget-object v3, v0, Leoi;->a:Lwyx;

    .line 571
    .line 572
    invoke-interface {v3}, Ljava/util/List;->size()I

    .line 573
    .line 574
    .line 575
    move-result v4

    .line 576
    :goto_6
    if-ge v8, v4, :cond_c

    .line 577
    .line 578
    invoke-interface {v3, v8}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 579
    .line 580
    .line 581
    move-result-object v5

    .line 582
    check-cast v5, Leoo;

    .line 583
    .line 584
    iget-object v6, v5, Leoo;->a:Ljava/lang/String;

    .line 585
    .line 586
    iget v7, v5, Leoo;->b:I

    .line 587
    .line 588
    sget v10, Lerq;->h:I

    .line 589
    .line 590
    iget v5, v5, Leoo;->d:F

    .line 591
    .line 592
    new-instance v10, Lert;

    .line 593
    .line 594
    invoke-direct {v10, v6, v7, v5}, Lert;-><init>(Ljava/lang/String;IF)V

    .line 595
    .line 596
    .line 597
    invoke-virtual {v2, v10}, Lwys;->h(Ljava/lang/Object;)V

    .line 598
    .line 599
    .line 600
    add-int/lit8 v8, v8, 0x1

    .line 601
    .line 602
    goto :goto_6

    .line 603
    :cond_c
    invoke-virtual {v2}, Lwys;->g()Lwyx;

    .line 604
    .line 605
    .line 606
    move-result-object v2

    .line 607
    iget-object v0, v0, Leoi;->b:Lenw;

    .line 608
    .line 609
    new-instance v3, Lerp;

    .line 610
    .line 611
    invoke-static {v2}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 612
    .line 613
    .line 614
    move-result-object v2

    .line 615
    invoke-direct {v3, v2, v0}, Lerp;-><init>(Lwyx;Lenw;)V

    .line 616
    .line 617
    .line 618
    iget-object v0, v1, Lenj;->a:Ljava/lang/Object;

    .line 619
    .line 620
    invoke-interface {v0, v3}, Leqh;->c(Ljava/lang/Object;)V

    .line 621
    .line 622
    .line 623
    goto/16 :goto_e

    .line 624
    .line 625
    :pswitch_7
    if-eq v0, v7, :cond_10

    .line 626
    .line 627
    if-ne v0, v5, :cond_20

    .line 628
    .line 629
    invoke-virtual {v2}, Landroid/os/Parcel;->readInt()I

    .line 630
    .line 631
    .line 632
    move-result v0

    .line 633
    invoke-virtual {v2}, Landroid/os/Parcel;->readString()Ljava/lang/String;

    .line 634
    .line 635
    .line 636
    move-result-object v3

    .line 637
    invoke-static {v2}, Lemm;->b(Landroid/os/Parcel;)V

    .line 638
    .line 639
    .line 640
    if-eq v0, v9, :cond_e

    .line 641
    .line 642
    if-eq v0, v7, :cond_d

    .line 643
    .line 644
    if-ne v0, v5, :cond_f

    .line 645
    .line 646
    const/16 v8, 0x25f

    .line 647
    .line 648
    goto :goto_7

    .line 649
    :cond_d
    const/16 v8, 0x25c

    .line 650
    .line 651
    goto :goto_7

    .line 652
    :cond_e
    const/16 v8, 0x259

    .line 653
    .line 654
    :cond_f
    :goto_7
    move v12, v8

    .line 655
    iget-object v0, v1, Lenj;->a:Ljava/lang/Object;

    .line 656
    .line 657
    invoke-static {v3}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 658
    .line 659
    .line 660
    move-result-object v1

    .line 661
    new-instance v10, Lepg;

    .line 662
    .line 663
    const-string v2, "AiCore service is not connected. Service provider failure: "

    .line 664
    .line 665
    invoke-virtual {v2, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 666
    .line 667
    .line 668
    move-result-object v13

    .line 669
    const/4 v14, 0x0

    .line 670
    const/4 v15, 0x0

    .line 671
    const/4 v11, 0x4

    .line 672
    invoke-direct/range {v10 .. v15}, Lepg;-><init>(IILjava/lang/String;Ljava/lang/Throwable;Lenu;)V

    .line 673
    .line 674
    .line 675
    check-cast v0, Lepy;

    .line 676
    .line 677
    invoke-virtual {v0, v10}, Lepy;->c(Lepg;)V

    .line 678
    .line 679
    .line 680
    goto/16 :goto_e

    .line 681
    .line 682
    :cond_10
    invoke-virtual {v2}, Landroid/os/Parcel;->readStrongBinder()Landroid/os/IBinder;

    .line 683
    .line 684
    .line 685
    move-result-object v0

    .line 686
    if-eqz v0, :cond_12

    .line 687
    .line 688
    const-string v3, "com.google.android.apps.aicore.aidl.IAICoreService"

    .line 689
    .line 690
    invoke-interface {v0, v3}, Landroid/os/IBinder;->queryLocalInterface(Ljava/lang/String;)Landroid/os/IInterface;

    .line 691
    .line 692
    .line 693
    move-result-object v3

    .line 694
    instance-of v4, v3, Lena;

    .line 695
    .line 696
    if-eqz v4, :cond_11

    .line 697
    .line 698
    move-object v6, v3

    .line 699
    check-cast v6, Lena;

    .line 700
    .line 701
    goto :goto_8

    .line 702
    :cond_11
    new-instance v6, Lena;

    .line 703
    .line 704
    invoke-direct {v6, v0}, Lena;-><init>(Landroid/os/IBinder;)V

    .line 705
    .line 706
    .line 707
    :cond_12
    :goto_8
    invoke-static {v2}, Lemm;->b(Landroid/os/Parcel;)V

    .line 708
    .line 709
    .line 710
    iget-object v0, v1, Lenj;->a:Ljava/lang/Object;

    .line 711
    .line 712
    check-cast v0, Lepy;

    .line 713
    .line 714
    invoke-virtual {v0, v6}, Lepy;->g(Lena;)V

    .line 715
    .line 716
    .line 717
    goto/16 :goto_e

    .line 718
    .line 719
    :pswitch_8
    if-eq v0, v7, :cond_13

    .line 720
    .line 721
    if-ne v0, v5, :cond_20

    .line 722
    .line 723
    sget-object v0, Lems;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 724
    .line 725
    invoke-static {v2, v0}, Lemm;->a(Landroid/os/Parcel;Landroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 726
    .line 727
    .line 728
    move-result-object v0

    .line 729
    check-cast v0, Lems;

    .line 730
    .line 731
    invoke-static {v2}, Lemm;->b(Landroid/os/Parcel;)V

    .line 732
    .line 733
    .line 734
    iget-object v2, v0, Lems;->c:Lemo;

    .line 735
    .line 736
    iget v0, v0, Lems;->a:I

    .line 737
    .line 738
    iget-object v1, v1, Lenj;->a:Ljava/lang/Object;

    .line 739
    .line 740
    invoke-interface {v1, v0, v2}, Leqh;->b(ILemo;)V

    .line 741
    .line 742
    .line 743
    goto/16 :goto_e

    .line 744
    .line 745
    :cond_13
    sget-object v0, Leoe;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 746
    .line 747
    invoke-static {v2, v0}, Lemm;->a(Landroid/os/Parcel;Landroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 748
    .line 749
    .line 750
    move-result-object v0

    .line 751
    check-cast v0, Leoe;

    .line 752
    .line 753
    invoke-static {v2}, Lemm;->b(Landroid/os/Parcel;)V

    .line 754
    .line 755
    .line 756
    new-instance v2, Lwys;

    .line 757
    .line 758
    invoke-direct {v2, v4}, Lwym;-><init>(I)V

    .line 759
    .line 760
    .line 761
    iget-object v3, v0, Leoe;->a:Lwyx;

    .line 762
    .line 763
    invoke-interface {v3}, Ljava/util/List;->size()I

    .line 764
    .line 765
    .line 766
    move-result v5

    .line 767
    move v7, v8

    .line 768
    :goto_9
    if-ge v7, v5, :cond_1b

    .line 769
    .line 770
    invoke-interface {v3, v7}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 771
    .line 772
    .line 773
    move-result-object v10

    .line 774
    check-cast v10, Leob;

    .line 775
    .line 776
    new-instance v11, Ljava/util/ArrayList;

    .line 777
    .line 778
    invoke-direct {v11}, Ljava/util/ArrayList;-><init>()V

    .line 779
    .line 780
    .line 781
    iget-object v12, v10, Leob;->g:Ljava/util/List;

    .line 782
    .line 783
    if-eqz v12, :cond_1a

    .line 784
    .line 785
    invoke-interface {v12}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 786
    .line 787
    .line 788
    move-result-object v12

    .line 789
    :goto_a
    invoke-interface {v12}, Ljava/util/Iterator;->hasNext()Z

    .line 790
    .line 791
    .line 792
    move-result v13

    .line 793
    if-eqz v13, :cond_1a

    .line 794
    .line 795
    invoke-interface {v12}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 796
    .line 797
    .line 798
    move-result-object v13

    .line 799
    check-cast v13, Lemu;

    .line 800
    .line 801
    new-instance v14, Lwza;

    .line 802
    .line 803
    invoke-direct {v14, v4}, Lwza;-><init>(I)V

    .line 804
    .line 805
    .line 806
    invoke-virtual {v13}, Lemu;->a()Lwze;

    .line 807
    .line 808
    .line 809
    move-result-object v15

    .line 810
    if-eqz v15, :cond_14

    .line 811
    .line 812
    invoke-virtual {v15}, Lwze;->js()Lxaf;

    .line 813
    .line 814
    .line 815
    move-result-object v15

    .line 816
    invoke-virtual {v15}, Lxaf;->k()Lxfo;

    .line 817
    .line 818
    .line 819
    move-result-object v15

    .line 820
    :goto_b
    invoke-interface {v15}, Ljava/util/Iterator;->hasNext()Z

    .line 821
    .line 822
    .line 823
    move-result v16

    .line 824
    if-eqz v16, :cond_14

    .line 825
    .line 826
    invoke-interface {v15}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 827
    .line 828
    .line 829
    move-result-object v16

    .line 830
    check-cast v16, Ljava/util/Map$Entry;

    .line 831
    .line 832
    invoke-interface/range {v16 .. v16}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 833
    .line 834
    .line 835
    move-result-object v17

    .line 836
    move-object/from16 v8, v17

    .line 837
    .line 838
    check-cast v8, Ljava/lang/String;

    .line 839
    .line 840
    invoke-interface/range {v16 .. v16}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 841
    .line 842
    .line 843
    move-result-object v16

    .line 844
    check-cast v16, Lemt;

    .line 845
    .line 846
    invoke-static/range {v16 .. v16}, Lerj;->i(Lemt;)Lerj;

    .line 847
    .line 848
    .line 849
    move-result-object v4

    .line 850
    invoke-virtual {v14, v8, v4}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 851
    .line 852
    .line 853
    goto :goto_b

    .line 854
    :cond_14
    new-instance v4, Lgne;

    .line 855
    .line 856
    invoke-direct {v4, v6, v6}, Lgne;-><init>([C[B)V

    .line 857
    .line 858
    .line 859
    sget-object v8, Lxei;->b:Lwze;

    .line 860
    .line 861
    invoke-virtual {v4, v8}, Lgne;->f(Ljava/util/Map;)V

    .line 862
    .line 863
    .line 864
    iget-object v8, v13, Lemu;->a:Ljava/lang/String;

    .line 865
    .line 866
    if-eqz v8, :cond_19

    .line 867
    .line 868
    iput-object v8, v4, Lgne;->a:Ljava/lang/Object;

    .line 869
    .line 870
    iget-object v8, v13, Lemu;->c:Ljava/lang/String;

    .line 871
    .line 872
    iput-object v8, v4, Lgne;->b:Ljava/lang/Object;

    .line 873
    .line 874
    invoke-virtual {v14, v9}, Lwza;->f(Z)Lwze;

    .line 875
    .line 876
    .line 877
    move-result-object v8

    .line 878
    invoke-virtual {v4, v8}, Lgne;->f(Ljava/util/Map;)V

    .line 879
    .line 880
    .line 881
    invoke-virtual {v13}, Lemu;->b()[B

    .line 882
    .line 883
    .line 884
    move-result-object v8

    .line 885
    if-nez v8, :cond_15

    .line 886
    .line 887
    move-object v8, v6

    .line 888
    goto :goto_c

    .line 889
    :cond_15
    invoke-static {v8}, Laawg;->s([B)Laawg;

    .line 890
    .line 891
    .line 892
    move-result-object v8

    .line 893
    :goto_c
    iput-object v8, v4, Lgne;->d:Ljava/lang/Object;

    .line 894
    .line 895
    iget-object v8, v4, Lgne;->a:Ljava/lang/Object;

    .line 896
    .line 897
    if-eqz v8, :cond_16

    .line 898
    .line 899
    iget-object v13, v4, Lgne;->c:Ljava/lang/Object;

    .line 900
    .line 901
    if-eqz v13, :cond_16

    .line 902
    .line 903
    new-instance v14, Lerk;

    .line 904
    .line 905
    iget-object v15, v4, Lgne;->b:Ljava/lang/Object;

    .line 906
    .line 907
    iget-object v4, v4, Lgne;->d:Ljava/lang/Object;

    .line 908
    .line 909
    check-cast v4, Laawg;

    .line 910
    .line 911
    check-cast v15, Ljava/lang/String;

    .line 912
    .line 913
    check-cast v13, Lwze;

    .line 914
    .line 915
    check-cast v8, Ljava/lang/String;

    .line 916
    .line 917
    invoke-direct {v14, v8, v15, v13, v4}, Lerk;-><init>(Ljava/lang/String;Ljava/lang/String;Lwze;Laawg;)V

    .line 918
    .line 919
    .line 920
    invoke-interface {v11, v14}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 921
    .line 922
    .line 923
    const/4 v4, 0x4

    .line 924
    goto/16 :goto_a

    .line 925
    .line 926
    :cond_16
    new-instance v0, Ljava/lang/StringBuilder;

    .line 927
    .line 928
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 929
    .line 930
    .line 931
    iget-object v1, v4, Lgne;->a:Ljava/lang/Object;

    .line 932
    .line 933
    if-nez v1, :cond_17

    .line 934
    .line 935
    const-string v1, " name"

    .line 936
    .line 937
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 938
    .line 939
    .line 940
    :cond_17
    iget-object v1, v4, Lgne;->c:Ljava/lang/Object;

    .line 941
    .line 942
    if-nez v1, :cond_18

    .line 943
    .line 944
    const-string v1, " args"

    .line 945
    .line 946
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 947
    .line 948
    .line 949
    :cond_18
    new-instance v1, Ljava/lang/IllegalStateException;

    .line 950
    .line 951
    invoke-virtual {v0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 952
    .line 953
    .line 954
    move-result-object v0

    .line 955
    const-string v2, "Missing required properties:"

    .line 956
    .line 957
    invoke-virtual {v2, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 958
    .line 959
    .line 960
    move-result-object v0

    .line 961
    invoke-direct {v1, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 962
    .line 963
    .line 964
    throw v1

    .line 965
    :cond_19
    new-instance v0, Ljava/lang/NullPointerException;

    .line 966
    .line 967
    const-string v1, "Null name"

    .line 968
    .line 969
    invoke-direct {v0, v1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 970
    .line 971
    .line 972
    throw v0

    .line 973
    :cond_1a
    iget-object v4, v10, Leob;->a:Ljava/lang/String;

    .line 974
    .line 975
    iget v8, v10, Leob;->d:F

    .line 976
    .line 977
    iget v12, v10, Leob;->c:I

    .line 978
    .line 979
    iget-object v10, v10, Leob;->f:Lemq;

    .line 980
    .line 981
    invoke-static {v10}, Leqv;->h(Lemq;)Leqm;

    .line 982
    .line 983
    .line 984
    move-result-object v10

    .line 985
    invoke-static {v4, v8, v12, v10, v11}, Leqp;->a(Ljava/lang/String;FILeqm;Ljava/util/List;)Leqp;

    .line 986
    .line 987
    .line 988
    move-result-object v4

    .line 989
    invoke-virtual {v2, v4}, Lwys;->h(Ljava/lang/Object;)V

    .line 990
    .line 991
    .line 992
    add-int/lit8 v7, v7, 0x1

    .line 993
    .line 994
    const/4 v4, 0x4

    .line 995
    goto/16 :goto_9

    .line 996
    .line 997
    :cond_1b
    new-instance v3, Lwys;

    .line 998
    .line 999
    const/4 v4, 0x4

    .line 1000
    invoke-direct {v3, v4}, Lwym;-><init>(I)V

    .line 1001
    .line 1002
    .line 1003
    iget-object v4, v0, Leoe;->d:Lwyx;

    .line 1004
    .line 1005
    if-eqz v4, :cond_1c

    .line 1006
    .line 1007
    invoke-interface {v4}, Ljava/util/List;->size()I

    .line 1008
    .line 1009
    .line 1010
    move-result v5

    .line 1011
    const/4 v8, 0x0

    .line 1012
    :goto_d
    if-ge v8, v5, :cond_1c

    .line 1013
    .line 1014
    invoke-interface {v4, v8}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 1015
    .line 1016
    .line 1017
    move-result-object v7

    .line 1018
    check-cast v7, Leob;

    .line 1019
    .line 1020
    iget-object v10, v7, Leob;->a:Ljava/lang/String;

    .line 1021
    .line 1022
    iget v11, v7, Leob;->d:F

    .line 1023
    .line 1024
    iget v12, v7, Leob;->c:I

    .line 1025
    .line 1026
    iget-object v7, v7, Leob;->f:Lemq;

    .line 1027
    .line 1028
    invoke-static {v7}, Leqv;->h(Lemq;)Leqm;

    .line 1029
    .line 1030
    .line 1031
    move-result-object v7

    .line 1032
    sget-object v13, Lxed;->a:Lwyx;

    .line 1033
    .line 1034
    invoke-static {v10, v11, v12, v7, v13}, Leqp;->a(Ljava/lang/String;FILeqm;Ljava/util/List;)Leqp;

    .line 1035
    .line 1036
    .line 1037
    move-result-object v7

    .line 1038
    invoke-virtual {v3, v7}, Lwys;->h(Ljava/lang/Object;)V

    .line 1039
    .line 1040
    .line 1041
    add-int/lit8 v8, v8, 0x1

    .line 1042
    .line 1043
    goto :goto_d

    .line 1044
    :cond_1c
    invoke-virtual {v2}, Lwys;->g()Lwyx;

    .line 1045
    .line 1046
    .line 1047
    move-result-object v2

    .line 1048
    iget-object v4, v0, Leoe;->b:Lenw;

    .line 1049
    .line 1050
    iget-object v0, v0, Leoe;->c:Leof;

    .line 1051
    .line 1052
    sget v5, Leqv;->h:I

    .line 1053
    .line 1054
    if-eqz v0, :cond_1d

    .line 1055
    .line 1056
    iget-object v0, v0, Leof;->a:Ljava/lang/String;

    .line 1057
    .line 1058
    if-eqz v0, :cond_1e

    .line 1059
    .line 1060
    new-instance v6, Leqj;

    .line 1061
    .line 1062
    invoke-direct {v6, v0}, Leqj;-><init>(Ljava/lang/String;)V

    .line 1063
    .line 1064
    .line 1065
    :cond_1d
    invoke-virtual {v3}, Lwys;->g()Lwyx;

    .line 1066
    .line 1067
    .line 1068
    move-result-object v0

    .line 1069
    new-instance v3, Leqs;

    .line 1070
    .line 1071
    invoke-static {v2}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 1072
    .line 1073
    .line 1074
    move-result-object v2

    .line 1075
    invoke-static {v0}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 1076
    .line 1077
    .line 1078
    move-result-object v0

    .line 1079
    invoke-direct {v3, v2, v4, v6, v0}, Leqs;-><init>(Lwyx;Lenw;Leqj;Lwyx;)V

    .line 1080
    .line 1081
    .line 1082
    iget-object v0, v1, Lenj;->a:Ljava/lang/Object;

    .line 1083
    .line 1084
    invoke-interface {v0, v3}, Leqh;->c(Ljava/lang/Object;)V

    .line 1085
    .line 1086
    .line 1087
    :goto_e
    move v8, v9

    .line 1088
    goto :goto_f

    .line 1089
    :cond_1e
    new-instance v0, Ljava/lang/NullPointerException;

    .line 1090
    .line 1091
    const-string v1, "Null modelVersion"

    .line 1092
    .line 1093
    invoke-direct {v0, v1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 1094
    .line 1095
    .line 1096
    throw v0

    .line 1097
    :cond_1f
    const/4 v8, 0x0

    .line 1098
    :cond_20
    :goto_f
    return v8

    .line 1099
    :pswitch_data_0
    .packed-switch 0x0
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
