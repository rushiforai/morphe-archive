.class public Lwir;
.super Leml;
.source "PG"

# interfaces
.implements Landroid/os/IInterface;


# instance fields
.field final synthetic a:Lwil;

.field public final b:Llhc;


# direct methods
.method public constructor <init>(Lwil;Llhc;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lwir;->a:Lwil;

    .line 5
    .line 6
    const-string p1, "com.google.android.play.core.splitinstall.protocol.ISplitInstallServiceCallback"

    .line 7
    .line 8
    invoke-direct {p0, p1}, Leml;-><init>(Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    iput-object p2, p0, Lwir;->b:Llhc;

    .line 12
    .line 13
    return-void
.end method


# virtual methods
.method protected final B(ILandroid/os/Parcel;Landroid/os/Parcel;)Z
    .locals 3

    .line 1
    const/4 p3, 0x1

    .line 2
    const/4 v0, 0x0

    .line 3
    packed-switch p1, :pswitch_data_0

    .line 4
    .line 5
    .line 6
    move p3, v0

    .line 7
    return p3

    .line 8
    :pswitch_0
    sget-object p1, Landroid/os/Bundle;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 9
    .line 10
    invoke-static {p2, p1}, Lemm;->a(Landroid/os/Parcel;Landroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 11
    .line 12
    .line 13
    move-result-object p1

    .line 14
    check-cast p1, Landroid/os/Bundle;

    .line 15
    .line 16
    invoke-static {p2}, Lemm;->b(Landroid/os/Parcel;)V

    .line 17
    .line 18
    .line 19
    iget-object p1, p0, Lwir;->a:Lwil;

    .line 20
    .line 21
    iget-object p0, p0, Lwir;->b:Llhc;

    .line 22
    .line 23
    iget-object p1, p1, Lwil;->b:Lwgx;

    .line 24
    .line 25
    invoke-virtual {p1, p0}, Lwgx;->f(Llhc;)V

    .line 26
    .line 27
    .line 28
    sget-object p0, Lwil;->c:Lcdy;

    .line 29
    .line 30
    new-array p1, v0, [Ljava/lang/Object;

    .line 31
    .line 32
    const-string p2, "onDeferredLanguageUninstall"

    .line 33
    .line 34
    invoke-virtual {p0, p2, p1}, Lcdy;->y(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 35
    .line 36
    .line 37
    return p3

    .line 38
    :pswitch_1
    sget-object p1, Landroid/os/Bundle;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 39
    .line 40
    invoke-static {p2, p1}, Lemm;->a(Landroid/os/Parcel;Landroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 41
    .line 42
    .line 43
    move-result-object p1

    .line 44
    check-cast p1, Landroid/os/Bundle;

    .line 45
    .line 46
    invoke-static {p2}, Lemm;->b(Landroid/os/Parcel;)V

    .line 47
    .line 48
    .line 49
    iget-object p1, p0, Lwir;->a:Lwil;

    .line 50
    .line 51
    iget-object p0, p0, Lwir;->b:Llhc;

    .line 52
    .line 53
    iget-object p1, p1, Lwil;->b:Lwgx;

    .line 54
    .line 55
    invoke-virtual {p1, p0}, Lwgx;->f(Llhc;)V

    .line 56
    .line 57
    .line 58
    sget-object p0, Lwil;->c:Lcdy;

    .line 59
    .line 60
    new-array p1, v0, [Ljava/lang/Object;

    .line 61
    .line 62
    const-string p2, "onDeferredLanguageInstall"

    .line 63
    .line 64
    invoke-virtual {p0, p2, p1}, Lcdy;->y(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 65
    .line 66
    .line 67
    return p3

    .line 68
    :pswitch_2
    sget-object p0, Landroid/os/Bundle;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 69
    .line 70
    invoke-static {p2, p0}, Lemm;->a(Landroid/os/Parcel;Landroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 71
    .line 72
    .line 73
    move-result-object p0

    .line 74
    check-cast p0, Landroid/os/Bundle;

    .line 75
    .line 76
    invoke-static {p2}, Lemm;->b(Landroid/os/Parcel;)V

    .line 77
    .line 78
    .line 79
    return p3

    .line 80
    :pswitch_3
    sget-object p0, Landroid/os/Bundle;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 81
    .line 82
    invoke-static {p2, p0}, Lemm;->a(Landroid/os/Parcel;Landroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 83
    .line 84
    .line 85
    move-result-object p0

    .line 86
    check-cast p0, Landroid/os/Bundle;

    .line 87
    .line 88
    invoke-static {p2}, Lemm;->b(Landroid/os/Parcel;)V

    .line 89
    .line 90
    .line 91
    return p3

    .line 92
    :pswitch_4
    sget-object p1, Landroid/os/Bundle;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 93
    .line 94
    invoke-static {p2, p1}, Lemm;->a(Landroid/os/Parcel;Landroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 95
    .line 96
    .line 97
    move-result-object p1

    .line 98
    check-cast p1, Landroid/os/Bundle;

    .line 99
    .line 100
    invoke-static {p2}, Lemm;->b(Landroid/os/Parcel;)V

    .line 101
    .line 102
    .line 103
    invoke-virtual {p0, p1}, Lwir;->b(Landroid/os/Bundle;)V

    .line 104
    .line 105
    .line 106
    return p3

    .line 107
    :pswitch_5
    sget-object p1, Landroid/os/Bundle;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 108
    .line 109
    invoke-static {p2, p1}, Lemm;->a(Landroid/os/Parcel;Landroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 110
    .line 111
    .line 112
    move-result-object p1

    .line 113
    check-cast p1, Landroid/os/Bundle;

    .line 114
    .line 115
    invoke-static {p2}, Lemm;->b(Landroid/os/Parcel;)V

    .line 116
    .line 117
    .line 118
    iget-object p1, p0, Lwir;->a:Lwil;

    .line 119
    .line 120
    iget-object p0, p0, Lwir;->b:Llhc;

    .line 121
    .line 122
    iget-object p1, p1, Lwil;->b:Lwgx;

    .line 123
    .line 124
    invoke-virtual {p1, p0}, Lwgx;->f(Llhc;)V

    .line 125
    .line 126
    .line 127
    sget-object p0, Lwil;->c:Lcdy;

    .line 128
    .line 129
    new-array p1, v0, [Ljava/lang/Object;

    .line 130
    .line 131
    const-string p2, "onDeferredUninstall"

    .line 132
    .line 133
    invoke-virtual {p0, p2, p1}, Lcdy;->y(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 134
    .line 135
    .line 136
    return p3

    .line 137
    :pswitch_6
    sget-object p1, Landroid/os/Bundle;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 138
    .line 139
    invoke-virtual {p2, p1}, Landroid/os/Parcel;->createTypedArrayList(Landroid/os/Parcelable$Creator;)Ljava/util/ArrayList;

    .line 140
    .line 141
    .line 142
    invoke-static {p2}, Lemm;->b(Landroid/os/Parcel;)V

    .line 143
    .line 144
    .line 145
    iget-object p1, p0, Lwir;->a:Lwil;

    .line 146
    .line 147
    iget-object p0, p0, Lwir;->b:Llhc;

    .line 148
    .line 149
    iget-object p1, p1, Lwil;->b:Lwgx;

    .line 150
    .line 151
    invoke-virtual {p1, p0}, Lwgx;->f(Llhc;)V

    .line 152
    .line 153
    .line 154
    sget-object p0, Lwil;->c:Lcdy;

    .line 155
    .line 156
    new-array p1, v0, [Ljava/lang/Object;

    .line 157
    .line 158
    const-string p2, "onGetSessionStates"

    .line 159
    .line 160
    invoke-virtual {p0, p2, p1}, Lcdy;->y(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 161
    .line 162
    .line 163
    return p3

    .line 164
    :pswitch_7
    sget-object p1, Landroid/os/Bundle;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 165
    .line 166
    invoke-static {p2, p1}, Lemm;->a(Landroid/os/Parcel;Landroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 167
    .line 168
    .line 169
    move-result-object p1

    .line 170
    check-cast p1, Landroid/os/Bundle;

    .line 171
    .line 172
    invoke-static {p2}, Lemm;->b(Landroid/os/Parcel;)V

    .line 173
    .line 174
    .line 175
    iget-object p2, p0, Lwir;->a:Lwil;

    .line 176
    .line 177
    iget-object p0, p0, Lwir;->b:Llhc;

    .line 178
    .line 179
    iget-object p2, p2, Lwil;->b:Lwgx;

    .line 180
    .line 181
    invoke-virtual {p2, p0}, Lwgx;->f(Llhc;)V

    .line 182
    .line 183
    .line 184
    const-string p2, "error_code"

    .line 185
    .line 186
    invoke-virtual {p1, p2}, Landroid/os/Bundle;->getInt(Ljava/lang/String;)I

    .line 187
    .line 188
    .line 189
    move-result p1

    .line 190
    sget-object p2, Lwil;->c:Lcdy;

    .line 191
    .line 192
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 193
    .line 194
    .line 195
    move-result-object v1

    .line 196
    new-array v2, p3, [Ljava/lang/Object;

    .line 197
    .line 198
    aput-object v1, v2, v0

    .line 199
    .line 200
    const-string v0, "onError(%d)"

    .line 201
    .line 202
    invoke-virtual {p2, v0, v2}, Lcdy;->w(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 203
    .line 204
    .line 205
    new-instance p2, Lwhz;

    .line 206
    .line 207
    invoke-direct {p2, p1}, Lwhz;-><init>(I)V

    .line 208
    .line 209
    .line 210
    invoke-virtual {p0, p2}, Llhc;->k(Ljava/lang/Exception;)V

    .line 211
    .line 212
    .line 213
    return p3

    .line 214
    :pswitch_8
    invoke-virtual {p2}, Landroid/os/Parcel;->readInt()I

    .line 215
    .line 216
    .line 217
    move-result p1

    .line 218
    sget-object v1, Landroid/os/Bundle;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 219
    .line 220
    invoke-static {p2, v1}, Lemm;->a(Landroid/os/Parcel;Landroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 221
    .line 222
    .line 223
    move-result-object v1

    .line 224
    check-cast v1, Landroid/os/Bundle;

    .line 225
    .line 226
    invoke-static {p2}, Lemm;->b(Landroid/os/Parcel;)V

    .line 227
    .line 228
    .line 229
    iget-object p2, p0, Lwir;->a:Lwil;

    .line 230
    .line 231
    iget-object p0, p0, Lwir;->b:Llhc;

    .line 232
    .line 233
    iget-object p2, p2, Lwil;->b:Lwgx;

    .line 234
    .line 235
    invoke-virtual {p2, p0}, Lwgx;->f(Llhc;)V

    .line 236
    .line 237
    .line 238
    sget-object p0, Lwil;->c:Lcdy;

    .line 239
    .line 240
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 241
    .line 242
    .line 243
    move-result-object p1

    .line 244
    new-array p2, p3, [Ljava/lang/Object;

    .line 245
    .line 246
    aput-object p1, p2, v0

    .line 247
    .line 248
    const-string p1, "onGetSession(%d)"

    .line 249
    .line 250
    invoke-virtual {p0, p1, p2}, Lcdy;->y(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 251
    .line 252
    .line 253
    goto :goto_0

    .line 254
    :pswitch_9
    invoke-virtual {p2}, Landroid/os/Parcel;->readInt()I

    .line 255
    .line 256
    .line 257
    move-result p1

    .line 258
    sget-object v1, Landroid/os/Bundle;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 259
    .line 260
    invoke-static {p2, v1}, Lemm;->a(Landroid/os/Parcel;Landroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 261
    .line 262
    .line 263
    move-result-object v1

    .line 264
    check-cast v1, Landroid/os/Bundle;

    .line 265
    .line 266
    invoke-static {p2}, Lemm;->b(Landroid/os/Parcel;)V

    .line 267
    .line 268
    .line 269
    iget-object p2, p0, Lwir;->a:Lwil;

    .line 270
    .line 271
    iget-object p0, p0, Lwir;->b:Llhc;

    .line 272
    .line 273
    iget-object p2, p2, Lwil;->b:Lwgx;

    .line 274
    .line 275
    invoke-virtual {p2, p0}, Lwgx;->f(Llhc;)V

    .line 276
    .line 277
    .line 278
    sget-object p0, Lwil;->c:Lcdy;

    .line 279
    .line 280
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 281
    .line 282
    .line 283
    move-result-object p1

    .line 284
    new-array p2, p3, [Ljava/lang/Object;

    .line 285
    .line 286
    aput-object p1, p2, v0

    .line 287
    .line 288
    const-string p1, "onCancelInstall(%d)"

    .line 289
    .line 290
    invoke-virtual {p0, p1, p2}, Lcdy;->y(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 291
    .line 292
    .line 293
    goto :goto_0

    .line 294
    :pswitch_a
    invoke-virtual {p2}, Landroid/os/Parcel;->readInt()I

    .line 295
    .line 296
    .line 297
    move-result p1

    .line 298
    sget-object v1, Landroid/os/Bundle;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 299
    .line 300
    invoke-static {p2, v1}, Lemm;->a(Landroid/os/Parcel;Landroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 301
    .line 302
    .line 303
    move-result-object v1

    .line 304
    check-cast v1, Landroid/os/Bundle;

    .line 305
    .line 306
    invoke-static {p2}, Lemm;->b(Landroid/os/Parcel;)V

    .line 307
    .line 308
    .line 309
    iget-object p2, p0, Lwir;->a:Lwil;

    .line 310
    .line 311
    iget-object p0, p0, Lwir;->b:Llhc;

    .line 312
    .line 313
    iget-object p2, p2, Lwil;->b:Lwgx;

    .line 314
    .line 315
    invoke-virtual {p2, p0}, Lwgx;->f(Llhc;)V

    .line 316
    .line 317
    .line 318
    sget-object p0, Lwil;->c:Lcdy;

    .line 319
    .line 320
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 321
    .line 322
    .line 323
    move-result-object p1

    .line 324
    new-array p2, p3, [Ljava/lang/Object;

    .line 325
    .line 326
    aput-object p1, p2, v0

    .line 327
    .line 328
    const-string p1, "onCompleteInstall(%d)"

    .line 329
    .line 330
    invoke-virtual {p0, p1, p2}, Lcdy;->y(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 331
    .line 332
    .line 333
    goto :goto_0

    .line 334
    :pswitch_b
    invoke-virtual {p2}, Landroid/os/Parcel;->readInt()I

    .line 335
    .line 336
    .line 337
    move-result p1

    .line 338
    sget-object v0, Landroid/os/Bundle;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 339
    .line 340
    invoke-static {p2, v0}, Lemm;->a(Landroid/os/Parcel;Landroid/os/Parcelable$Creator;)Landroid/os/Parcelable;

    .line 341
    .line 342
    .line 343
    move-result-object v0

    .line 344
    check-cast v0, Landroid/os/Bundle;

    .line 345
    .line 346
    invoke-static {p2}, Lemm;->b(Landroid/os/Parcel;)V

    .line 347
    .line 348
    .line 349
    invoke-virtual {p0, p1, v0}, Lwir;->c(ILandroid/os/Bundle;)V

    .line 350
    .line 351
    .line 352
    :goto_0
    return p3

    .line 353
    :pswitch_data_0
    .packed-switch 0x2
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

.method public b(Landroid/os/Bundle;)V
    .locals 1

    .line 1
    iget-object p1, p0, Lwir;->a:Lwil;

    .line 2
    .line 3
    iget-object p1, p1, Lwil;->b:Lwgx;

    .line 4
    .line 5
    iget-object p0, p0, Lwir;->b:Llhc;

    .line 6
    .line 7
    invoke-virtual {p1, p0}, Lwgx;->f(Llhc;)V

    .line 8
    .line 9
    .line 10
    sget-object p0, Lwil;->c:Lcdy;

    .line 11
    .line 12
    const/4 p1, 0x0

    .line 13
    new-array p1, p1, [Ljava/lang/Object;

    .line 14
    .line 15
    const-string v0, "onDeferredInstall"

    .line 16
    .line 17
    invoke-virtual {p0, v0, p1}, Lcdy;->y(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 18
    .line 19
    .line 20
    return-void
.end method

.method public c(ILandroid/os/Bundle;)V
    .locals 1

    .line 1
    iget-object p2, p0, Lwir;->a:Lwil;

    .line 2
    .line 3
    iget-object p2, p2, Lwil;->b:Lwgx;

    .line 4
    .line 5
    iget-object p0, p0, Lwir;->b:Llhc;

    .line 6
    .line 7
    invoke-virtual {p2, p0}, Lwgx;->f(Llhc;)V

    .line 8
    .line 9
    .line 10
    sget-object p0, Lwil;->c:Lcdy;

    .line 11
    .line 12
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 13
    .line 14
    .line 15
    move-result-object p1

    .line 16
    const/4 p2, 0x1

    .line 17
    new-array p2, p2, [Ljava/lang/Object;

    .line 18
    .line 19
    const/4 v0, 0x0

    .line 20
    aput-object p1, p2, v0

    .line 21
    .line 22
    const-string p1, "onStartInstall(%d)"

    .line 23
    .line 24
    invoke-virtual {p0, p1, p2}, Lcdy;->y(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 25
    .line 26
    .line 27
    return-void
.end method
