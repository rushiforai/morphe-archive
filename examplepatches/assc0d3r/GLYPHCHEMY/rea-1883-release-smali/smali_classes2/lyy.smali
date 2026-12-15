.class public abstract Llyy;
.super Leml;
.source "PG"

# interfaces
.implements Llyz;


# direct methods
.method public constructor <init>()V
    .locals 1

    .line 1
    const-string v0, "com.google.android.gms.learning.internal.training.IBrellaInvocation"

    .line 2
    .line 3
    invoke-direct {p0, v0}, Leml;-><init>(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public static asInterface(Landroid/os/IBinder;)Llyz;
    .locals 2

    .line 1
    if-nez p0, :cond_0

    .line 2
    .line 3
    const/4 p0, 0x0

    .line 4
    goto :goto_0

    .line 5
    :cond_0
    const-string v0, "com.google.android.gms.learning.internal.training.IBrellaInvocation"

    .line 6
    .line 7
    invoke-interface {p0, v0}, Landroid/os/IBinder;->queryLocalInterface(Ljava/lang/String;)Landroid/os/IInterface;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    instance-of v1, v0, Llyz;

    .line 12
    .line 13
    if-eqz v1, :cond_1

    .line 14
    .line 15
    move-object p0, v0

    .line 16
    check-cast p0, Llyz;

    .line 17
    .line 18
    goto :goto_0

    .line 19
    :cond_1
    new-instance v0, Llyx;

    .line 20
    .line 21
    invoke-direct {v0, p0}, Llyx;-><init>(Landroid/os/IBinder;)V

    .line 22
    .line 23
    .line 24
    move-object p0, v0

    .line 25
    :goto_0
    return-object p0
.end method


# virtual methods
.method protected final B(ILandroid/os/Parcel;Landroid/os/Parcel;)Z
    .locals 12

    .line 1
    const/4 v0, 0x2

    .line 2
    const-string v1, "com.google.android.gms.learning.internal.training.IBrellaInvocationCallback"

    .line 3
    .line 4
    const-string v2, "com.google.android.gms.common.api.internal.IStatusCallback"

    .line 5
    .line 6
    const-string v3, "com.google.android.gms.dynamic.IObjectWrapper"

    .line 7
    .line 8
    const/4 v4, 0x0

    .line 9
    if-eq p1, v0, :cond_11

    .line 10
    .line 11
    const/4 v0, 0x3

    .line 12
    if-eq p1, v0, :cond_e

    .line 13
    .line 14
    const/4 v0, 0x4

    .line 15
    if-eq p1, v0, :cond_b

    .line 16
    .line 17
    const/4 v0, 0x5

    .line 18
    if-eq p1, v0, :cond_0

    .line 19
    .line 20
    const/4 p0, 0x0

    .line 21
    return p0

    .line 22
    :cond_0
    invoke-virtual {p2}, Landroid/os/Parcel;->readStrongBinder()Landroid/os/IBinder;

    .line 23
    .line 24
    .line 25
    move-result-object p1

    .line 26
    if-nez p1, :cond_1

    .line 27
    .line 28
    move-object v6, v4

    .line 29
    goto :goto_1

    .line 30
    :cond_1
    invoke-interface {p1, v3}, Landroid/os/IBinder;->queryLocalInterface(Ljava/lang/String;)Landroid/os/IInterface;

    .line 31
    .line 32
    .line 33
    move-result-object v0

    .line 34
    instance-of v5, v0, Llrp;

    .line 35
    .line 36
    if-eqz v5, :cond_2

    .line 37
    .line 38
    check-cast v0, Llrp;

    .line 39
    .line 40
    goto :goto_0

    .line 41
    :cond_2
    new-instance v0, Llrn;

    .line 42
    .line 43
    invoke-direct {v0, p1}, Llrn;-><init>(Landroid/os/IBinder;)V

    .line 44
    .line 45
    .line 46
    :goto_0
    move-object v6, v0

    .line 47
    :goto_1
    invoke-virtual {p2}, Landroid/os/Parcel;->readStrongBinder()Landroid/os/IBinder;

    .line 48
    .line 49
    .line 50
    move-result-object p1

    .line 51
    if-nez p1, :cond_3

    .line 52
    .line 53
    move-object v7, v4

    .line 54
    goto :goto_3

    .line 55
    :cond_3
    invoke-interface {p1, v3}, Landroid/os/IBinder;->queryLocalInterface(Ljava/lang/String;)Landroid/os/IInterface;

    .line 56
    .line 57
    .line 58
    move-result-object v0

    .line 59
    instance-of v3, v0, Llrp;

    .line 60
    .line 61
    if-eqz v3, :cond_4

    .line 62
    .line 63
    check-cast v0, Llrp;

    .line 64
    .line 65
    goto :goto_2

    .line 66
    :cond_4
    new-instance v0, Llrn;

    .line 67
    .line 68
    invoke-direct {v0, p1}, Llrn;-><init>(Landroid/os/IBinder;)V

    .line 69
    .line 70
    .line 71
    :goto_2
    move-object v7, v0

    .line 72
    :goto_3
    sget-object p1, Lltx;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 73
    .line 74
    invoke-static {p2, p1}, Lemm;->a(Landroid/os/Parcel;Landroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 75
    .line 76
    .line 77
    move-result-object p1

    .line 78
    move-object v8, p1

    .line 79
    check-cast v8, Lltx;

    .line 80
    .line 81
    invoke-virtual {p2}, Landroid/os/Parcel;->readStrongBinder()Landroid/os/IBinder;

    .line 82
    .line 83
    .line 84
    move-result-object p1

    .line 85
    if-nez p1, :cond_5

    .line 86
    .line 87
    move-object v9, v4

    .line 88
    goto :goto_5

    .line 89
    :cond_5
    invoke-interface {p1, v2}, Landroid/os/IBinder;->queryLocalInterface(Ljava/lang/String;)Landroid/os/IInterface;

    .line 90
    .line 91
    .line 92
    move-result-object v0

    .line 93
    instance-of v2, v0, Llli;

    .line 94
    .line 95
    if-eqz v2, :cond_6

    .line 96
    .line 97
    check-cast v0, Llli;

    .line 98
    .line 99
    goto :goto_4

    .line 100
    :cond_6
    new-instance v0, Lllg;

    .line 101
    .line 102
    invoke-direct {v0, p1}, Lllg;-><init>(Landroid/os/IBinder;)V

    .line 103
    .line 104
    .line 105
    :goto_4
    move-object v9, v0

    .line 106
    :goto_5
    invoke-virtual {p2}, Landroid/os/Parcel;->readStrongBinder()Landroid/os/IBinder;

    .line 107
    .line 108
    .line 109
    move-result-object p1

    .line 110
    if-nez p1, :cond_7

    .line 111
    .line 112
    move-object v10, v4

    .line 113
    goto :goto_7

    .line 114
    :cond_7
    invoke-interface {p1, v1}, Landroid/os/IBinder;->queryLocalInterface(Ljava/lang/String;)Landroid/os/IInterface;

    .line 115
    .line 116
    .line 117
    move-result-object v0

    .line 118
    instance-of v1, v0, Llzb;

    .line 119
    .line 120
    if-eqz v1, :cond_8

    .line 121
    .line 122
    check-cast v0, Llzb;

    .line 123
    .line 124
    goto :goto_6

    .line 125
    :cond_8
    new-instance v0, Llza;

    .line 126
    .line 127
    invoke-direct {v0, p1}, Llza;-><init>(Landroid/os/IBinder;)V

    .line 128
    .line 129
    .line 130
    :goto_6
    move-object v10, v0

    .line 131
    :goto_7
    invoke-virtual {p2}, Landroid/os/Parcel;->readStrongBinder()Landroid/os/IBinder;

    .line 132
    .line 133
    .line 134
    move-result-object p1

    .line 135
    if-eqz p1, :cond_a

    .line 136
    .line 137
    const-string v0, "com.google.android.gms.learning.internal.IExampleStoreV2"

    .line 138
    .line 139
    invoke-interface {p1, v0}, Landroid/os/IBinder;->queryLocalInterface(Ljava/lang/String;)Landroid/os/IInterface;

    .line 140
    .line 141
    .line 142
    move-result-object v0

    .line 143
    instance-of v1, v0, Llyf;

    .line 144
    .line 145
    if-eqz v1, :cond_9

    .line 146
    .line 147
    move-object v4, v0

    .line 148
    check-cast v4, Llyf;

    .line 149
    .line 150
    goto :goto_8

    .line 151
    :cond_9
    new-instance v4, Llyd;

    .line 152
    .line 153
    invoke-direct {v4, p1}, Llyd;-><init>(Landroid/os/IBinder;)V

    .line 154
    .line 155
    .line 156
    :cond_a
    :goto_8
    move-object v11, v4

    .line 157
    invoke-static {p2}, Lemm;->b(Landroid/os/Parcel;)V

    .line 158
    .line 159
    .line 160
    move-object v5, p0

    .line 161
    invoke-virtual/range {v5 .. v11}, Llyy;->upload(Llrp;Llrp;Lltx;Llli;Llzb;Llyf;)V

    .line 162
    .line 163
    .line 164
    goto/16 :goto_12

    .line 165
    .line 166
    :cond_b
    move-object v5, p0

    .line 167
    invoke-virtual {p2}, Landroid/os/Parcel;->readString()Ljava/lang/String;

    .line 168
    .line 169
    .line 170
    move-result-object p0

    .line 171
    invoke-virtual {p2}, Landroid/os/Parcel;->readStrongBinder()Landroid/os/IBinder;

    .line 172
    .line 173
    .line 174
    move-result-object p1

    .line 175
    if-eqz p1, :cond_d

    .line 176
    .line 177
    const-string v0, "com.google.android.gms.learning.internal.training.IHttpUrlConnectionFactory"

    .line 178
    .line 179
    invoke-interface {p1, v0}, Landroid/os/IBinder;->queryLocalInterface(Ljava/lang/String;)Landroid/os/IInterface;

    .line 180
    .line 181
    .line 182
    move-result-object v0

    .line 183
    instance-of v1, v0, Llze;

    .line 184
    .line 185
    if-eqz v1, :cond_c

    .line 186
    .line 187
    move-object v4, v0

    .line 188
    check-cast v4, Llze;

    .line 189
    .line 190
    goto :goto_9

    .line 191
    :cond_c
    new-instance v4, Llzc;

    .line 192
    .line 193
    invoke-direct {v4, p1}, Llzc;-><init>(Landroid/os/IBinder;)V

    .line 194
    .line 195
    .line 196
    :cond_d
    :goto_9
    invoke-static {p2}, Lemm;->b(Landroid/os/Parcel;)V

    .line 197
    .line 198
    .line 199
    invoke-virtual {v5, p0, v4}, Llyy;->addHttpUrlConnectionFactory(Ljava/lang/String;Llze;)V

    .line 200
    .line 201
    .line 202
    goto/16 :goto_12

    .line 203
    .line 204
    :cond_e
    move-object v5, p0

    .line 205
    invoke-virtual {p2}, Landroid/os/Parcel;->readStrongBinder()Landroid/os/IBinder;

    .line 206
    .line 207
    .line 208
    move-result-object p0

    .line 209
    if-eqz p0, :cond_10

    .line 210
    .line 211
    invoke-interface {p0, v2}, Landroid/os/IBinder;->queryLocalInterface(Ljava/lang/String;)Landroid/os/IInterface;

    .line 212
    .line 213
    .line 214
    move-result-object p1

    .line 215
    instance-of v0, p1, Llli;

    .line 216
    .line 217
    if-eqz v0, :cond_f

    .line 218
    .line 219
    move-object v4, p1

    .line 220
    check-cast v4, Llli;

    .line 221
    .line 222
    goto :goto_a

    .line 223
    :cond_f
    new-instance v4, Lllg;

    .line 224
    .line 225
    invoke-direct {v4, p0}, Lllg;-><init>(Landroid/os/IBinder;)V

    .line 226
    .line 227
    .line 228
    :cond_10
    :goto_a
    invoke-static {p2}, Lemm;->b(Landroid/os/Parcel;)V

    .line 229
    .line 230
    .line 231
    invoke-virtual {v5, v4}, Llyy;->cancel(Llli;)V

    .line 232
    .line 233
    .line 234
    goto/16 :goto_12

    .line 235
    .line 236
    :cond_11
    move-object v5, p0

    .line 237
    invoke-virtual {p2}, Landroid/os/Parcel;->readStrongBinder()Landroid/os/IBinder;

    .line 238
    .line 239
    .line 240
    move-result-object p0

    .line 241
    if-nez p0, :cond_12

    .line 242
    .line 243
    move-object v6, v4

    .line 244
    goto :goto_c

    .line 245
    :cond_12
    invoke-interface {p0, v3}, Landroid/os/IBinder;->queryLocalInterface(Ljava/lang/String;)Landroid/os/IInterface;

    .line 246
    .line 247
    .line 248
    move-result-object p1

    .line 249
    instance-of v0, p1, Llrp;

    .line 250
    .line 251
    if-eqz v0, :cond_13

    .line 252
    .line 253
    check-cast p1, Llrp;

    .line 254
    .line 255
    goto :goto_b

    .line 256
    :cond_13
    new-instance p1, Llrn;

    .line 257
    .line 258
    invoke-direct {p1, p0}, Llrn;-><init>(Landroid/os/IBinder;)V

    .line 259
    .line 260
    .line 261
    :goto_b
    move-object v6, p1

    .line 262
    :goto_c
    invoke-virtual {p2}, Landroid/os/Parcel;->readStrongBinder()Landroid/os/IBinder;

    .line 263
    .line 264
    .line 265
    move-result-object p0

    .line 266
    if-nez p0, :cond_14

    .line 267
    .line 268
    move-object v7, v4

    .line 269
    goto :goto_e

    .line 270
    :cond_14
    invoke-interface {p0, v3}, Landroid/os/IBinder;->queryLocalInterface(Ljava/lang/String;)Landroid/os/IInterface;

    .line 271
    .line 272
    .line 273
    move-result-object p1

    .line 274
    instance-of v0, p1, Llrp;

    .line 275
    .line 276
    if-eqz v0, :cond_15

    .line 277
    .line 278
    check-cast p1, Llrp;

    .line 279
    .line 280
    goto :goto_d

    .line 281
    :cond_15
    new-instance p1, Llrn;

    .line 282
    .line 283
    invoke-direct {p1, p0}, Llrn;-><init>(Landroid/os/IBinder;)V

    .line 284
    .line 285
    .line 286
    :goto_d
    move-object v7, p1

    .line 287
    :goto_e
    sget-object p0, Lltx;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 288
    .line 289
    invoke-static {p2, p0}, Lemm;->a(Landroid/os/Parcel;Landroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 290
    .line 291
    .line 292
    move-result-object p0

    .line 293
    move-object v8, p0

    .line 294
    check-cast v8, Lltx;

    .line 295
    .line 296
    invoke-virtual {p2}, Landroid/os/Parcel;->readStrongBinder()Landroid/os/IBinder;

    .line 297
    .line 298
    .line 299
    move-result-object p0

    .line 300
    if-nez p0, :cond_16

    .line 301
    .line 302
    move-object v9, v4

    .line 303
    goto :goto_10

    .line 304
    :cond_16
    invoke-interface {p0, v2}, Landroid/os/IBinder;->queryLocalInterface(Ljava/lang/String;)Landroid/os/IInterface;

    .line 305
    .line 306
    .line 307
    move-result-object p1

    .line 308
    instance-of v0, p1, Llli;

    .line 309
    .line 310
    if-eqz v0, :cond_17

    .line 311
    .line 312
    check-cast p1, Llli;

    .line 313
    .line 314
    goto :goto_f

    .line 315
    :cond_17
    new-instance p1, Lllg;

    .line 316
    .line 317
    invoke-direct {p1, p0}, Lllg;-><init>(Landroid/os/IBinder;)V

    .line 318
    .line 319
    .line 320
    :goto_f
    move-object v9, p1

    .line 321
    :goto_10
    invoke-virtual {p2}, Landroid/os/Parcel;->readStrongBinder()Landroid/os/IBinder;

    .line 322
    .line 323
    .line 324
    move-result-object p0

    .line 325
    if-eqz p0, :cond_19

    .line 326
    .line 327
    invoke-interface {p0, v1}, Landroid/os/IBinder;->queryLocalInterface(Ljava/lang/String;)Landroid/os/IInterface;

    .line 328
    .line 329
    .line 330
    move-result-object p1

    .line 331
    instance-of v0, p1, Llzb;

    .line 332
    .line 333
    if-eqz v0, :cond_18

    .line 334
    .line 335
    move-object v4, p1

    .line 336
    check-cast v4, Llzb;

    .line 337
    .line 338
    goto :goto_11

    .line 339
    :cond_18
    new-instance v4, Llza;

    .line 340
    .line 341
    invoke-direct {v4, p0}, Llza;-><init>(Landroid/os/IBinder;)V

    .line 342
    .line 343
    .line 344
    :cond_19
    :goto_11
    move-object v10, v4

    .line 345
    invoke-static {p2}, Lemm;->b(Landroid/os/Parcel;)V

    .line 346
    .line 347
    .line 348
    invoke-virtual/range {v5 .. v10}, Llyy;->runInBackgroundProcess(Llrp;Llrp;Lltx;Llli;Llzb;)V

    .line 349
    .line 350
    .line 351
    :goto_12
    invoke-virtual {p3}, Landroid/os/Parcel;->writeNoException()V

    .line 352
    .line 353
    .line 354
    const/4 p0, 0x1

    .line 355
    return p0
.end method
