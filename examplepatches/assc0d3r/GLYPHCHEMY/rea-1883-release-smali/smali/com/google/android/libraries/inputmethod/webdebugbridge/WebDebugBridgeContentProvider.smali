.class public Lcom/google/android/libraries/inputmethod/webdebugbridge/WebDebugBridgeContentProvider;
.super Landroid/content/ContentProvider;
.source "PG"


# static fields
.field private static final a:Lxhg;

.field private static final b:Lxaf;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/webdebugbridge/WebDebugBridgeContentProvider"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lcom/google/android/libraries/inputmethod/webdebugbridge/WebDebugBridgeContentProvider;->a:Lxhg;

    .line 8
    .line 9
    const-string v0, "com.google.android.inputmethod.oemconfig"

    .line 10
    .line 11
    const-string v1, "com.google.android.inputmethod.keyboarddevutils"

    .line 12
    .line 13
    invoke-static {v0, v1}, Lxaf;->q(Ljava/lang/Object;Ljava/lang/Object;)Lxaf;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    sput-object v0, Lcom/google/android/libraries/inputmethod/webdebugbridge/WebDebugBridgeContentProvider;->b:Lxaf;

    .line 18
    .line 19
    return-void
.end method

.method public constructor <init>()V
    .locals 0

    .line 1
    invoke-direct {p0}, Landroid/content/ContentProvider;-><init>()V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method private static a(Ltmd;Landroid/os/IBinder;)Landroid/os/Bundle;
    .locals 2

    .line 1
    new-instance v0, Landroid/os/Bundle;

    .line 2
    .line 3
    invoke-direct {v0}, Landroid/os/Bundle;-><init>()V

    .line 4
    .line 5
    .line 6
    sget-object v1, Lxnn;->d:Lxnn;

    .line 7
    .line 8
    invoke-virtual {p0}, Laavp;->j()[B

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    invoke-virtual {v1, p0}, Lxnn;->j([B)Ljava/lang/String;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    const-string v1, "result"

    .line 17
    .line 18
    invoke-virtual {v0, v1, p0}, Landroid/os/Bundle;->putString(Ljava/lang/String;Ljava/lang/String;)V

    .line 19
    .line 20
    .line 21
    if-eqz p1, :cond_0

    .line 22
    .line 23
    const-string p0, "binder"

    .line 24
    .line 25
    invoke-virtual {v0, p0, p1}, Landroid/os/Bundle;->putBinder(Ljava/lang/String;Landroid/os/IBinder;)V

    .line 26
    .line 27
    .line 28
    :cond_0
    return-object v0
.end method


# virtual methods
.method public final call(Ljava/lang/String;Ljava/lang/String;Landroid/os/Bundle;)Landroid/os/Bundle;
    .locals 25

    .line 1
    move-object/from16 v1, p1

    .line 2
    .line 3
    move-object/from16 v0, p2

    .line 4
    .line 5
    move-object/from16 v2, p3

    .line 6
    .line 7
    invoke-static {}, Landroid/os/Binder;->getCallingUid()I

    .line 8
    .line 9
    .line 10
    move-result v3

    .line 11
    invoke-static {}, Landroid/os/Binder;->getCallingPid()I

    .line 12
    .line 13
    .line 14
    move-result v4

    .line 15
    sget-object v5, Lcom/google/android/libraries/inputmethod/webdebugbridge/WebDebugBridgeContentProvider;->a:Lxhg;

    .line 16
    .line 17
    invoke-virtual {v5}, Lxgw;->b()Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v6

    .line 21
    check-cast v6, Lxhd;

    .line 22
    .line 23
    const/16 v7, 0xa0

    .line 24
    .line 25
    const-string v8, "com/google/android/libraries/inputmethod/webdebugbridge/WebDebugBridgeContentProvider"

    .line 26
    .line 27
    const-string v9, "checkIfCallerAllowed"

    .line 28
    .line 29
    const-string v10, "WebDebugBridgeContentProvider.java"

    .line 30
    .line 31
    invoke-interface {v6, v8, v9, v7, v10}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 32
    .line 33
    .line 34
    move-result-object v6

    .line 35
    check-cast v6, Lxhd;

    .line 36
    .line 37
    const-string v7, "Caller uid=%d, pid=%d"

    .line 38
    .line 39
    invoke-interface {v6, v7, v3, v4}, Lxhd;->z(Ljava/lang/String;II)V

    .line 40
    .line 41
    .line 42
    invoke-static {}, Landroid/os/Process;->myUid()I

    .line 43
    .line 44
    .line 45
    move-result v6

    .line 46
    const-string v7, "call"

    .line 47
    .line 48
    const/4 v13, 0x1

    .line 49
    if-ne v3, v6, :cond_1

    .line 50
    .line 51
    sget-boolean v3, Lskm;->b:Z

    .line 52
    .line 53
    if-nez v3, :cond_2

    .line 54
    .line 55
    invoke-static {}, Landroid/os/Process;->myPid()I

    .line 56
    .line 57
    .line 58
    move-result v3

    .line 59
    if-eq v4, v3, :cond_0

    .line 60
    .line 61
    invoke-virtual {v5}, Lxgw;->b()Lxhu;

    .line 62
    .line 63
    .line 64
    move-result-object v3

    .line 65
    check-cast v3, Lxhd;

    .line 66
    .line 67
    const/16 v4, 0xa7

    .line 68
    .line 69
    invoke-interface {v3, v8, v9, v4, v10}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 70
    .line 71
    .line 72
    move-result-object v3

    .line 73
    check-cast v3, Lxhd;

    .line 74
    .line 75
    const-string v4, "Caller is another process of ours."

    .line 76
    .line 77
    invoke-interface {v3, v4}, Lxhd;->t(Ljava/lang/String;)V

    .line 78
    .line 79
    .line 80
    goto :goto_0

    .line 81
    :cond_0
    invoke-virtual {v5}, Lxgw;->c()Lxhu;

    .line 82
    .line 83
    .line 84
    move-result-object v0

    .line 85
    check-cast v0, Lxhd;

    .line 86
    .line 87
    const/16 v1, 0xaa

    .line 88
    .line 89
    invoke-interface {v0, v8, v9, v1, v10}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 90
    .line 91
    .line 92
    move-result-object v0

    .line 93
    check-cast v0, Lxhd;

    .line 94
    .line 95
    const-string v1, "No remote process found."

    .line 96
    .line 97
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 98
    .line 99
    .line 100
    goto/16 :goto_10

    .line 101
    .line 102
    :cond_1
    if-nez v3, :cond_3

    .line 103
    .line 104
    invoke-virtual {v5}, Lxgw;->b()Lxhu;

    .line 105
    .line 106
    .line 107
    move-result-object v3

    .line 108
    check-cast v3, Lxhd;

    .line 109
    .line 110
    const/16 v4, 0xb0

    .line 111
    .line 112
    invoke-interface {v3, v8, v9, v4, v10}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 113
    .line 114
    .line 115
    move-result-object v3

    .line 116
    check-cast v3, Lxhd;

    .line 117
    .line 118
    const-string v4, "Caller is a root user."

    .line 119
    .line 120
    invoke-interface {v3, v4}, Lxhd;->t(Ljava/lang/String;)V

    .line 121
    .line 122
    .line 123
    :cond_2
    :goto_0
    const/16 v16, 0x0

    .line 124
    .line 125
    goto/16 :goto_5

    .line 126
    .line 127
    :cond_3
    invoke-virtual/range {p0 .. p0}, Lcom/google/android/libraries/inputmethod/webdebugbridge/WebDebugBridgeContentProvider;->getContext()Landroid/content/Context;

    .line 128
    .line 129
    .line 130
    move-result-object v4

    .line 131
    if-nez v4, :cond_4

    .line 132
    .line 133
    invoke-virtual {v5}, Lxgw;->c()Lxhu;

    .line 134
    .line 135
    .line 136
    move-result-object v0

    .line 137
    check-cast v0, Lxhd;

    .line 138
    .line 139
    const/16 v1, 0xb6

    .line 140
    .line 141
    invoke-interface {v0, v8, v9, v1, v10}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 142
    .line 143
    .line 144
    move-result-object v0

    .line 145
    check-cast v0, Lxhd;

    .line 146
    .line 147
    const-string v1, "Context is null."

    .line 148
    .line 149
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 150
    .line 151
    .line 152
    goto/16 :goto_10

    .line 153
    .line 154
    :cond_4
    invoke-virtual {v4}, Landroid/content/Context;->getPackageManager()Landroid/content/pm/PackageManager;

    .line 155
    .line 156
    .line 157
    move-result-object v6

    .line 158
    invoke-virtual {v6, v3}, Landroid/content/pm/PackageManager;->getPackagesForUid(I)[Ljava/lang/String;

    .line 159
    .line 160
    .line 161
    move-result-object v15

    .line 162
    if-eqz v15, :cond_1c

    .line 163
    .line 164
    const/16 v16, 0x0

    .line 165
    .line 166
    array-length v12, v15

    .line 167
    if-gt v12, v13, :cond_1c

    .line 168
    .line 169
    aget-object v5, v15, v16

    .line 170
    .line 171
    invoke-static {v5}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 172
    .line 173
    .line 174
    move-result v12

    .line 175
    if-nez v12, :cond_1b

    .line 176
    .line 177
    sget-object v12, Lcom/google/android/libraries/inputmethod/webdebugbridge/WebDebugBridgeContentProvider;->b:Lxaf;

    .line 178
    .line 179
    invoke-virtual {v12, v5}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 180
    .line 181
    .line 182
    move-result v12

    .line 183
    if-eqz v12, :cond_1b

    .line 184
    .line 185
    invoke-static {v4, v5}, Lslk;->a(Landroid/content/Context;Ljava/lang/String;)Z

    .line 186
    .line 187
    .line 188
    move-result v4

    .line 189
    if-nez v4, :cond_e

    .line 190
    .line 191
    invoke-static {}, Landroid/os/Process;->myUid()I

    .line 192
    .line 193
    .line 194
    move-result v4

    .line 195
    invoke-virtual {v6, v3, v4}, Landroid/content/pm/PackageManager;->checkSignatures(II)I

    .line 196
    .line 197
    .line 198
    move-result v12

    .line 199
    const/4 v15, -0x3

    .line 200
    if-ne v12, v15, :cond_d

    .line 201
    .line 202
    sget v12, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 203
    .line 204
    const/16 v15, 0x1c

    .line 205
    .line 206
    if-lt v12, v15, :cond_1b

    .line 207
    .line 208
    sget v12, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 209
    .line 210
    const/16 v15, 0x1d

    .line 211
    .line 212
    if-gt v12, v15, :cond_1b

    .line 213
    .line 214
    invoke-virtual {v6, v3}, Landroid/content/pm/PackageManager;->getPackagesForUid(I)[Ljava/lang/String;

    .line 215
    .line 216
    .line 217
    move-result-object v12

    .line 218
    if-eqz v12, :cond_1b

    .line 219
    .line 220
    array-length v15, v12

    .line 221
    if-eqz v15, :cond_1b

    .line 222
    .line 223
    invoke-virtual {v6, v4}, Landroid/content/pm/PackageManager;->getPackagesForUid(I)[Ljava/lang/String;

    .line 224
    .line 225
    .line 226
    move-result-object v4

    .line 227
    if-eqz v4, :cond_1b

    .line 228
    .line 229
    array-length v11, v4

    .line 230
    if-eqz v11, :cond_1b

    .line 231
    .line 232
    new-instance v14, Landroid/util/ArraySet;

    .line 233
    .line 234
    invoke-direct {v14}, Landroid/util/ArraySet;-><init>()V

    .line 235
    .line 236
    .line 237
    move-object/from16 v18, v4

    .line 238
    .line 239
    move/from16 v13, v16

    .line 240
    .line 241
    :goto_1
    const/high16 v4, 0x8000000

    .line 242
    .line 243
    const/16 v19, -0x4

    .line 244
    .line 245
    if-ge v13, v15, :cond_6

    .line 246
    .line 247
    move-object/from16 v20, v12

    .line 248
    .line 249
    aget-object v12, v20, v13

    .line 250
    .line 251
    :try_start_0
    invoke-virtual {v6, v12, v4}, Landroid/content/pm/PackageManager;->getPackageInfo(Ljava/lang/String;I)Landroid/content/pm/PackageInfo;

    .line 252
    .line 253
    .line 254
    move-result-object v4
    :try_end_0
    .catch Landroid/content/pm/PackageManager$NameNotFoundException; {:try_start_0 .. :try_end_0} :catch_0

    .line 255
    if-eqz v4, :cond_b

    .line 256
    .line 257
    invoke-static {v4}, Lfe$$ExternalSyntheticApiModelOutline0;->m(Landroid/content/pm/PackageInfo;)Landroid/content/pm/SigningInfo;

    .line 258
    .line 259
    .line 260
    move-result-object v12

    .line 261
    const/16 v19, -0x1

    .line 262
    .line 263
    if-eqz v12, :cond_b

    .line 264
    .line 265
    invoke-static {v4}, Lfe$$ExternalSyntheticApiModelOutline0;->m(Landroid/content/pm/PackageInfo;)Landroid/content/pm/SigningInfo;

    .line 266
    .line 267
    .line 268
    move-result-object v12

    .line 269
    invoke-static {v12}, Lfe$$ExternalSyntheticApiModelOutline0;->m$1(Landroid/content/pm/SigningInfo;)[Landroid/content/pm/Signature;

    .line 270
    .line 271
    .line 272
    move-result-object v12

    .line 273
    if-eqz v12, :cond_b

    .line 274
    .line 275
    invoke-static {v4}, Lfe$$ExternalSyntheticApiModelOutline0;->m(Landroid/content/pm/PackageInfo;)Landroid/content/pm/SigningInfo;

    .line 276
    .line 277
    .line 278
    move-result-object v12

    .line 279
    invoke-static {v12}, Lfe$$ExternalSyntheticApiModelOutline0;->m$1(Landroid/content/pm/SigningInfo;)[Landroid/content/pm/Signature;

    .line 280
    .line 281
    .line 282
    move-result-object v12

    .line 283
    array-length v12, v12

    .line 284
    if-eqz v12, :cond_b

    .line 285
    .line 286
    invoke-static {v4}, Lfe$$ExternalSyntheticApiModelOutline0;->m(Landroid/content/pm/PackageInfo;)Landroid/content/pm/SigningInfo;

    .line 287
    .line 288
    .line 289
    move-result-object v12

    .line 290
    invoke-static {v12}, Lfe$$ExternalSyntheticApiModelOutline0;->m$1(Landroid/content/pm/SigningInfo;)[Landroid/content/pm/Signature;

    .line 291
    .line 292
    .line 293
    move-result-object v12

    .line 294
    array-length v12, v12

    .line 295
    move-object/from16 v21, v4

    .line 296
    .line 297
    const/4 v4, 0x1

    .line 298
    if-ne v12, v4, :cond_5

    .line 299
    .line 300
    invoke-static/range {v21 .. v21}, Lfe$$ExternalSyntheticApiModelOutline0;->m(Landroid/content/pm/PackageInfo;)Landroid/content/pm/SigningInfo;

    .line 301
    .line 302
    .line 303
    move-result-object v4

    .line 304
    invoke-static {v4}, Lfe$$ExternalSyntheticApiModelOutline0;->m$1(Landroid/content/pm/SigningInfo;)[Landroid/content/pm/Signature;

    .line 305
    .line 306
    .line 307
    move-result-object v4

    .line 308
    aget-object v4, v4, v16

    .line 309
    .line 310
    invoke-interface {v14, v4}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 311
    .line 312
    .line 313
    invoke-static/range {v21 .. v21}, Lfe$$ExternalSyntheticApiModelOutline0;->m(Landroid/content/pm/PackageInfo;)Landroid/content/pm/SigningInfo;

    .line 314
    .line 315
    .line 316
    move-result-object v4

    .line 317
    invoke-static {v4}, Lfe$$ExternalSyntheticApiModelOutline0;->m(Landroid/content/pm/SigningInfo;)[Landroid/content/pm/Signature;

    .line 318
    .line 319
    .line 320
    move-result-object v4

    .line 321
    if-eqz v4, :cond_5

    .line 322
    .line 323
    invoke-static/range {v21 .. v21}, Lfe$$ExternalSyntheticApiModelOutline0;->m(Landroid/content/pm/PackageInfo;)Landroid/content/pm/SigningInfo;

    .line 324
    .line 325
    .line 326
    move-result-object v4

    .line 327
    invoke-static {v4}, Lfe$$ExternalSyntheticApiModelOutline0;->m(Landroid/content/pm/SigningInfo;)[Landroid/content/pm/Signature;

    .line 328
    .line 329
    .line 330
    move-result-object v4

    .line 331
    array-length v4, v4

    .line 332
    if-lez v4, :cond_5

    .line 333
    .line 334
    invoke-static/range {v21 .. v21}, Lfe$$ExternalSyntheticApiModelOutline0;->m(Landroid/content/pm/PackageInfo;)Landroid/content/pm/SigningInfo;

    .line 335
    .line 336
    .line 337
    move-result-object v4

    .line 338
    invoke-static {v4}, Lfe$$ExternalSyntheticApiModelOutline0;->m(Landroid/content/pm/SigningInfo;)[Landroid/content/pm/Signature;

    .line 339
    .line 340
    .line 341
    move-result-object v4

    .line 342
    invoke-static {v14, v4}, Ljava/util/Collections;->addAll(Ljava/util/Collection;[Ljava/lang/Object;)Z

    .line 343
    .line 344
    .line 345
    :cond_5
    add-int/lit8 v13, v13, 0x1

    .line 346
    .line 347
    move-object/from16 v12, v20

    .line 348
    .line 349
    goto :goto_1

    .line 350
    :cond_6
    move/from16 v12, v16

    .line 351
    .line 352
    :goto_2
    if-ge v12, v11, :cond_c

    .line 353
    .line 354
    aget-object v13, v18, v12

    .line 355
    .line 356
    :try_start_1
    invoke-virtual {v6, v13, v4}, Landroid/content/pm/PackageManager;->getPackageInfo(Ljava/lang/String;I)Landroid/content/pm/PackageInfo;

    .line 357
    .line 358
    .line 359
    move-result-object v13
    :try_end_1
    .catch Landroid/content/pm/PackageManager$NameNotFoundException; {:try_start_1 .. :try_end_1} :catch_0

    .line 360
    if-eqz v13, :cond_b

    .line 361
    .line 362
    invoke-static {v13}, Lfe$$ExternalSyntheticApiModelOutline0;->m(Landroid/content/pm/PackageInfo;)Landroid/content/pm/SigningInfo;

    .line 363
    .line 364
    .line 365
    move-result-object v15

    .line 366
    const/16 v20, -0x2

    .line 367
    .line 368
    if-eqz v15, :cond_a

    .line 369
    .line 370
    invoke-static {v13}, Lfe$$ExternalSyntheticApiModelOutline0;->m(Landroid/content/pm/PackageInfo;)Landroid/content/pm/SigningInfo;

    .line 371
    .line 372
    .line 373
    move-result-object v15

    .line 374
    invoke-static {v15}, Lfe$$ExternalSyntheticApiModelOutline0;->m$1(Landroid/content/pm/SigningInfo;)[Landroid/content/pm/Signature;

    .line 375
    .line 376
    .line 377
    move-result-object v15

    .line 378
    if-eqz v15, :cond_a

    .line 379
    .line 380
    invoke-static {v13}, Lfe$$ExternalSyntheticApiModelOutline0;->m(Landroid/content/pm/PackageInfo;)Landroid/content/pm/SigningInfo;

    .line 381
    .line 382
    .line 383
    move-result-object v15

    .line 384
    invoke-static {v15}, Lfe$$ExternalSyntheticApiModelOutline0;->m$1(Landroid/content/pm/SigningInfo;)[Landroid/content/pm/Signature;

    .line 385
    .line 386
    .line 387
    move-result-object v15

    .line 388
    array-length v15, v15

    .line 389
    if-eqz v15, :cond_a

    .line 390
    .line 391
    invoke-static {v13}, Lfe$$ExternalSyntheticApiModelOutline0;->m(Landroid/content/pm/PackageInfo;)Landroid/content/pm/SigningInfo;

    .line 392
    .line 393
    .line 394
    move-result-object v15

    .line 395
    invoke-static {v15}, Lfe$$ExternalSyntheticApiModelOutline0;->m$1(Landroid/content/pm/SigningInfo;)[Landroid/content/pm/Signature;

    .line 396
    .line 397
    .line 398
    move-result-object v15

    .line 399
    if-eqz v15, :cond_9

    .line 400
    .line 401
    invoke-static {v13}, Lfe$$ExternalSyntheticApiModelOutline0;->m(Landroid/content/pm/PackageInfo;)Landroid/content/pm/SigningInfo;

    .line 402
    .line 403
    .line 404
    move-result-object v15

    .line 405
    invoke-static {v15}, Lfe$$ExternalSyntheticApiModelOutline0;->m$1(Landroid/content/pm/SigningInfo;)[Landroid/content/pm/Signature;

    .line 406
    .line 407
    .line 408
    move-result-object v15

    .line 409
    array-length v15, v15

    .line 410
    const/4 v4, 0x1

    .line 411
    if-ne v15, v4, :cond_9

    .line 412
    .line 413
    invoke-static {v13}, Lfe$$ExternalSyntheticApiModelOutline0;->m(Landroid/content/pm/PackageInfo;)Landroid/content/pm/SigningInfo;

    .line 414
    .line 415
    .line 416
    move-result-object v4

    .line 417
    invoke-static {v4}, Lfe$$ExternalSyntheticApiModelOutline0;->m$1(Landroid/content/pm/SigningInfo;)[Landroid/content/pm/Signature;

    .line 418
    .line 419
    .line 420
    move-result-object v4

    .line 421
    aget-object v4, v4, v16

    .line 422
    .line 423
    invoke-interface {v14, v4}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 424
    .line 425
    .line 426
    move-result v4

    .line 427
    if-nez v4, :cond_7

    .line 428
    .line 429
    invoke-static {v13}, Lfe$$ExternalSyntheticApiModelOutline0;->m(Landroid/content/pm/PackageInfo;)Landroid/content/pm/SigningInfo;

    .line 430
    .line 431
    .line 432
    move-result-object v4

    .line 433
    invoke-static {v4}, Lfe$$ExternalSyntheticApiModelOutline0;->m(Landroid/content/pm/SigningInfo;)[Landroid/content/pm/Signature;

    .line 434
    .line 435
    .line 436
    move-result-object v4

    .line 437
    if-eqz v4, :cond_9

    .line 438
    .line 439
    invoke-static {v13}, Lfe$$ExternalSyntheticApiModelOutline0;->m(Landroid/content/pm/PackageInfo;)Landroid/content/pm/SigningInfo;

    .line 440
    .line 441
    .line 442
    move-result-object v4

    .line 443
    invoke-static {v4}, Lfe$$ExternalSyntheticApiModelOutline0;->m(Landroid/content/pm/SigningInfo;)[Landroid/content/pm/Signature;

    .line 444
    .line 445
    .line 446
    move-result-object v4

    .line 447
    array-length v13, v4

    .line 448
    move/from16 v15, v16

    .line 449
    .line 450
    :goto_3
    if-ge v15, v13, :cond_9

    .line 451
    .line 452
    move-object/from16 v20, v4

    .line 453
    .line 454
    aget-object v4, v20, v15

    .line 455
    .line 456
    invoke-interface {v14, v4}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 457
    .line 458
    .line 459
    move-result v4

    .line 460
    if-eqz v4, :cond_8

    .line 461
    .line 462
    :cond_7
    move/from16 v12, v16

    .line 463
    .line 464
    goto :goto_4

    .line 465
    :cond_8
    add-int/lit8 v15, v15, 0x1

    .line 466
    .line 467
    move-object/from16 v4, v20

    .line 468
    .line 469
    goto :goto_3

    .line 470
    :cond_9
    add-int/lit8 v12, v12, 0x1

    .line 471
    .line 472
    const/high16 v4, 0x8000000

    .line 473
    .line 474
    goto :goto_2

    .line 475
    :cond_a
    move/from16 v12, v20

    .line 476
    .line 477
    goto :goto_4

    .line 478
    :catch_0
    :cond_b
    move/from16 v12, v19

    .line 479
    .line 480
    goto :goto_4

    .line 481
    :cond_c
    const/4 v12, -0x3

    .line 482
    :cond_d
    :goto_4
    if-nez v12, :cond_1b

    .line 483
    .line 484
    :cond_e
    sget-object v4, Lcom/google/android/libraries/inputmethod/webdebugbridge/WebDebugBridgeContentProvider;->a:Lxhg;

    .line 485
    .line 486
    invoke-virtual {v4}, Lxgw;->b()Lxhu;

    .line 487
    .line 488
    .line 489
    move-result-object v4

    .line 490
    check-cast v4, Lxhd;

    .line 491
    .line 492
    const/16 v6, 0xc7

    .line 493
    .line 494
    invoke-interface {v4, v8, v9, v6, v10}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 495
    .line 496
    .line 497
    move-result-object v4

    .line 498
    check-cast v4, Lxhd;

    .line 499
    .line 500
    const-string v6, "The caller (uid=%d, packageName=%s) is an allowed app."

    .line 501
    .line 502
    invoke-interface {v4, v6, v3, v5}, Lxhd;->B(Ljava/lang/String;ILjava/lang/Object;)V

    .line 503
    .line 504
    .line 505
    :goto_5
    if-eqz v0, :cond_f

    .line 506
    .line 507
    :try_start_2
    sget-object v2, Lxnn;->d:Lxnn;

    .line 508
    .line 509
    invoke-virtual {v2, v0}, Lxnn;->k(Ljava/lang/CharSequence;)[B

    .line 510
    .line 511
    .line 512
    move-result-object v0

    .line 513
    invoke-static {}, Laawt;->a()Laawt;

    .line 514
    .line 515
    .line 516
    move-result-object v2

    .line 517
    sget-object v3, Ltmb;->a:Ltmb;

    .line 518
    .line 519
    invoke-static {v3, v0, v2}, Laaxe;->x(Laaxe;[BLaawt;)Laaxe;

    .line 520
    .line 521
    .line 522
    move-result-object v0

    .line 523
    check-cast v0, Ltmb;

    .line 524
    .line 525
    goto :goto_6

    .line 526
    :cond_f
    if-eqz v2, :cond_10

    .line 527
    .line 528
    const-string v0, "file"

    .line 529
    .line 530
    invoke-virtual {v2, v0}, Landroid/os/Bundle;->getString(Ljava/lang/String;)Ljava/lang/String;

    .line 531
    .line 532
    .line 533
    move-result-object v0

    .line 534
    if-eqz v0, :cond_10

    .line 535
    .line 536
    new-instance v2, Ljava/io/FileInputStream;

    .line 537
    .line 538
    invoke-direct {v2, v0}, Ljava/io/FileInputStream;-><init>(Ljava/lang/String;)V
    :try_end_2
    .catch Ljava/lang/IllegalArgumentException; {:try_start_2 .. :try_end_2} :catch_4
    .catch Ljava/io/IOException; {:try_start_2 .. :try_end_2} :catch_3

    .line 539
    .line 540
    .line 541
    :try_start_3
    invoke-static {}, Laawt;->a()Laawt;

    .line 542
    .line 543
    .line 544
    move-result-object v0

    .line 545
    sget-object v3, Ltmb;->a:Ltmb;

    .line 546
    .line 547
    invoke-static {v3, v2, v0}, Laaxe;->w(Laaxe;Ljava/io/InputStream;Laawt;)Laaxe;

    .line 548
    .line 549
    .line 550
    move-result-object v0

    .line 551
    check-cast v0, Ltmb;
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 552
    .line 553
    :try_start_4
    invoke-virtual {v2}, Ljava/io/FileInputStream;->close()V
    :try_end_4
    .catch Ljava/lang/IllegalArgumentException; {:try_start_4 .. :try_end_4} :catch_4
    .catch Ljava/io/IOException; {:try_start_4 .. :try_end_4} :catch_3

    .line 554
    .line 555
    .line 556
    :goto_6
    move-object v2, v0

    .line 557
    goto :goto_8

    .line 558
    :catchall_0
    move-exception v0

    .line 559
    move-object v1, v0

    .line 560
    :try_start_5
    invoke-virtual {v2}, Ljava/io/FileInputStream;->close()V
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_1

    .line 561
    .line 562
    .line 563
    goto :goto_7

    .line 564
    :catchall_1
    move-exception v0

    .line 565
    :try_start_6
    invoke-virtual {v1, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 566
    .line 567
    .line 568
    :goto_7
    throw v1
    :try_end_6
    .catch Ljava/lang/IllegalArgumentException; {:try_start_6 .. :try_end_6} :catch_4
    .catch Ljava/io/IOException; {:try_start_6 .. :try_end_6} :catch_3

    .line 569
    :cond_10
    const/4 v2, 0x0

    .line 570
    :goto_8
    if-eqz v2, :cond_1a

    .line 571
    .line 572
    invoke-virtual/range {p0 .. p0}, Lcom/google/android/libraries/inputmethod/webdebugbridge/WebDebugBridgeContentProvider;->getContext()Landroid/content/Context;

    .line 573
    .line 574
    .line 575
    move-result-object v0

    .line 576
    if-eqz v0, :cond_11

    .line 577
    .line 578
    invoke-virtual {v0}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 579
    .line 580
    .line 581
    move-result-object v0

    .line 582
    move-object v3, v0

    .line 583
    goto :goto_9

    .line 584
    :cond_11
    const/4 v3, 0x0

    .line 585
    :goto_9
    if-nez v3, :cond_12

    .line 586
    .line 587
    sget-object v0, Ltmd;->a:Ltmd;

    .line 588
    .line 589
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 590
    .line 591
    .line 592
    move-result-object v0

    .line 593
    check-cast v0, Laaxb;

    .line 594
    .line 595
    invoke-virtual {v0}, Laawz;->O()V

    .line 596
    .line 597
    .line 598
    iget-object v1, v0, Laaxb;->b:Laaxe;

    .line 599
    .line 600
    check-cast v1, Ltmd;

    .line 601
    .line 602
    const/16 v2, 0x1f4

    .line 603
    .line 604
    iput v2, v1, Ltmd;->d:I

    .line 605
    .line 606
    iget v2, v1, Ltmd;->b:I

    .line 607
    .line 608
    or-int/lit8 v2, v2, 0x2

    .line 609
    .line 610
    iput v2, v1, Ltmd;->b:I

    .line 611
    .line 612
    invoke-virtual {v0}, Laawz;->O()V

    .line 613
    .line 614
    .line 615
    iget-object v1, v0, Laaxb;->b:Laaxe;

    .line 616
    .line 617
    check-cast v1, Ltmd;

    .line 618
    .line 619
    const-string v2, "application context is null."

    .line 620
    .line 621
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 622
    .line 623
    .line 624
    iget v3, v1, Ltmd;->b:I

    .line 625
    .line 626
    or-int/lit8 v3, v3, 0x4

    .line 627
    .line 628
    iput v3, v1, Ltmd;->b:I

    .line 629
    .line 630
    iput-object v2, v1, Ltmd;->e:Ljava/lang/String;

    .line 631
    .line 632
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 633
    .line 634
    .line 635
    move-result-object v0

    .line 636
    check-cast v0, Ltmd;

    .line 637
    .line 638
    const/4 v1, 0x0

    .line 639
    invoke-static {v0, v1}, Lcom/google/android/libraries/inputmethod/webdebugbridge/WebDebugBridgeContentProvider;->a(Ltmd;Landroid/os/IBinder;)Landroid/os/Bundle;

    .line 640
    .line 641
    .line 642
    move-result-object v0

    .line 643
    return-object v0

    .line 644
    :cond_12
    :try_start_7
    invoke-static {v1}, Ljava/lang/Integer;->parseInt(Ljava/lang/String;)I

    .line 645
    .line 646
    .line 647
    move-result v0
    :try_end_7
    .catch Ljava/lang/IllegalArgumentException; {:try_start_7 .. :try_end_7} :catch_2

    .line 648
    if-eqz v0, :cond_14

    .line 649
    .line 650
    const/16 v4, 0x22b8

    .line 651
    .line 652
    if-eq v0, v4, :cond_13

    .line 653
    .line 654
    packed-switch v0, :pswitch_data_0

    .line 655
    .line 656
    .line 657
    move/from16 v12, v16

    .line 658
    .line 659
    goto :goto_a

    .line 660
    :pswitch_0
    const/16 v12, 0x2331

    .line 661
    .line 662
    goto :goto_a

    .line 663
    :pswitch_1
    const/16 v12, 0x2330

    .line 664
    .line 665
    goto :goto_a

    .line 666
    :pswitch_2
    const/16 v12, 0x232f

    .line 667
    .line 668
    goto :goto_a

    .line 669
    :pswitch_3
    const/16 v12, 0x232e

    .line 670
    .line 671
    goto :goto_a

    .line 672
    :pswitch_4
    const/16 v12, 0x232d

    .line 673
    .line 674
    goto :goto_a

    .line 675
    :pswitch_5
    const/16 v12, 0x232c

    .line 676
    .line 677
    goto :goto_a

    .line 678
    :pswitch_6
    const/16 v12, 0x232b

    .line 679
    .line 680
    goto :goto_a

    .line 681
    :pswitch_7
    const/16 v12, 0x232a

    .line 682
    .line 683
    goto :goto_a

    .line 684
    :pswitch_8
    const/16 v12, 0x2329

    .line 685
    .line 686
    goto :goto_a

    .line 687
    :cond_13
    const/16 v12, 0x22b9

    .line 688
    .line 689
    goto :goto_a

    .line 690
    :cond_14
    const/4 v12, 0x1

    .line 691
    :goto_a
    if-eqz v12, :cond_19

    .line 692
    .line 693
    :try_start_8
    invoke-static {v3}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->getInstance(Landroid/content/Context;)Lcom/google/android/libraries/inputmethod/module/ModuleManager;

    .line 694
    .line 695
    .line 696
    move-result-object v0

    .line 697
    const-wide/16 v4, 0x5

    .line 698
    .line 699
    invoke-virtual {v0, v4, v5}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->waitForInitialization(J)Z
    :try_end_8
    .catch Ljava/lang/InterruptedException; {:try_start_8 .. :try_end_8} :catch_1

    .line 700
    .line 701
    .line 702
    goto :goto_b

    .line 703
    :catch_1
    move-exception v0

    .line 704
    move-object/from16 v24, v0

    .line 705
    .line 706
    sget-object v0, Lcom/google/android/libraries/inputmethod/webdebugbridge/WebDebugBridgeContentProvider;->a:Lxhg;

    .line 707
    .line 708
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 709
    .line 710
    .line 711
    move-result-object v18

    .line 712
    const/16 v22, 0xf3

    .line 713
    .line 714
    const-string v23, "WebDebugBridgeContentProvider.java"

    .line 715
    .line 716
    const-string v19, "Failed to wait for module manager initialization."

    .line 717
    .line 718
    const-string v20, "com/google/android/libraries/inputmethod/webdebugbridge/WebDebugBridgeContentProvider"

    .line 719
    .line 720
    const-string v21, "getHandler"

    .line 721
    .line 722
    invoke-static/range {v18 .. v24}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 723
    .line 724
    .line 725
    :goto_b
    invoke-static {v3}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->getInstance(Landroid/content/Context;)Lcom/google/android/libraries/inputmethod/module/ModuleManager;

    .line 726
    .line 727
    .line 728
    move-result-object v0

    .line 729
    const-class v4, Ltmn;

    .line 730
    .line 731
    const/4 v5, 0x0

    .line 732
    invoke-virtual {v0, v4, v5}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->e(Ljava/lang/Class;Ljava/util/function/BiConsumer;)Lxaf;

    .line 733
    .line 734
    .line 735
    move-result-object v4

    .line 736
    invoke-virtual {v4}, Lxaf;->k()Lxfo;

    .line 737
    .line 738
    .line 739
    move-result-object v4

    .line 740
    :goto_c
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 741
    .line 742
    .line 743
    move-result v5

    .line 744
    if-eqz v5, :cond_17

    .line 745
    .line 746
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 747
    .line 748
    .line 749
    move-result-object v5

    .line 750
    check-cast v5, Ljava/lang/Class;

    .line 751
    .line 752
    invoke-virtual {v0, v5}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->b(Ljava/lang/Class;)Lqkk;

    .line 753
    .line 754
    .line 755
    move-result-object v5

    .line 756
    instance-of v6, v5, Ltmn;

    .line 757
    .line 758
    if-eqz v6, :cond_15

    .line 759
    .line 760
    check-cast v5, Ltmn;

    .line 761
    .line 762
    goto :goto_d

    .line 763
    :cond_15
    const/4 v5, 0x0

    .line 764
    :goto_d
    if-eqz v5, :cond_16

    .line 765
    .line 766
    invoke-interface {v5}, Ltmn;->b()I

    .line 767
    .line 768
    .line 769
    move-result v6

    .line 770
    if-ne v6, v12, :cond_16

    .line 771
    .line 772
    invoke-interface {v5, v3}, Ltmn;->a(Landroid/content/Context;)Ltmm;

    .line 773
    .line 774
    .line 775
    move-result-object v0

    .line 776
    move-object v3, v0

    .line 777
    goto :goto_e

    .line 778
    :cond_16
    goto :goto_c

    .line 779
    :cond_17
    const/4 v3, 0x0

    .line 780
    :goto_e
    if-nez v3, :cond_18

    .line 781
    .line 782
    sget-object v0, Lcom/google/android/libraries/inputmethod/webdebugbridge/WebDebugBridgeContentProvider;->a:Lxhg;

    .line 783
    .line 784
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 785
    .line 786
    .line 787
    move-result-object v0

    .line 788
    check-cast v0, Lxhd;

    .line 789
    .line 790
    const/16 v3, 0x89

    .line 791
    .line 792
    invoke-interface {v0, v8, v7, v3, v10}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 793
    .line 794
    .line 795
    move-result-object v0

    .line 796
    check-cast v0, Lxhd;

    .line 797
    .line 798
    const-string v3, "Handler with id %s is not found."

    .line 799
    .line 800
    invoke-interface {v0, v3, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 801
    .line 802
    .line 803
    sget-object v0, Ltmd;->a:Ltmd;

    .line 804
    .line 805
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 806
    .line 807
    .line 808
    move-result-object v0

    .line 809
    check-cast v0, Laaxb;

    .line 810
    .line 811
    iget-wide v1, v2, Ltmb;->c:J

    .line 812
    .line 813
    invoke-virtual {v0}, Laawz;->O()V

    .line 814
    .line 815
    .line 816
    iget-object v3, v0, Laaxb;->b:Laaxe;

    .line 817
    .line 818
    check-cast v3, Ltmd;

    .line 819
    .line 820
    iget v4, v3, Ltmd;->b:I

    .line 821
    .line 822
    const/16 v17, 0x1

    .line 823
    .line 824
    or-int/lit8 v4, v4, 0x1

    .line 825
    .line 826
    iput v4, v3, Ltmd;->b:I

    .line 827
    .line 828
    iput-wide v1, v3, Ltmd;->c:J

    .line 829
    .line 830
    invoke-virtual {v0}, Laawz;->O()V

    .line 831
    .line 832
    .line 833
    iget-object v1, v0, Laaxb;->b:Laaxe;

    .line 834
    .line 835
    check-cast v1, Ltmd;

    .line 836
    .line 837
    const/16 v2, 0x194

    .line 838
    .line 839
    iput v2, v1, Ltmd;->d:I

    .line 840
    .line 841
    iget v2, v1, Ltmd;->b:I

    .line 842
    .line 843
    or-int/lit8 v2, v2, 0x2

    .line 844
    .line 845
    iput v2, v1, Ltmd;->b:I

    .line 846
    .line 847
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 848
    .line 849
    .line 850
    move-result-object v0

    .line 851
    check-cast v0, Ltmd;

    .line 852
    .line 853
    const/4 v1, 0x0

    .line 854
    invoke-static {v0, v1}, Lcom/google/android/libraries/inputmethod/webdebugbridge/WebDebugBridgeContentProvider;->a(Ltmd;Landroid/os/IBinder;)Landroid/os/Bundle;

    .line 855
    .line 856
    .line 857
    move-result-object v0

    .line 858
    return-object v0

    .line 859
    :cond_18
    :try_start_9
    invoke-interface {v3, v2}, Ltmm;->e(Ltmb;)Ltmd;

    .line 860
    .line 861
    .line 862
    move-result-object v0

    .line 863
    invoke-interface {v3}, Ltmm;->d()Landroid/os/IBinder;

    .line 864
    .line 865
    .line 866
    move-result-object v1

    .line 867
    invoke-static {v0, v1}, Lcom/google/android/libraries/inputmethod/webdebugbridge/WebDebugBridgeContentProvider;->a(Ltmd;Landroid/os/IBinder;)Landroid/os/Bundle;

    .line 868
    .line 869
    .line 870
    move-result-object v0
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_2

    .line 871
    invoke-static {v3}, Lnia;->a(Ljava/lang/AutoCloseable;)V

    .line 872
    .line 873
    .line 874
    return-object v0

    .line 875
    :catchall_2
    move-exception v0

    .line 876
    invoke-static {v3}, Lnia;->a(Ljava/lang/AutoCloseable;)V

    .line 877
    .line 878
    .line 879
    throw v0

    .line 880
    :cond_19
    :try_start_a
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 881
    .line 882
    const-string v3, "Parsed handler id is null."

    .line 883
    .line 884
    invoke-direct {v0, v3}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 885
    .line 886
    .line 887
    throw v0
    :try_end_a
    .catch Ljava/lang/IllegalArgumentException; {:try_start_a .. :try_end_a} :catch_2

    .line 888
    :catch_2
    move-exception v0

    .line 889
    sget-object v3, Lcom/google/android/libraries/inputmethod/webdebugbridge/WebDebugBridgeContentProvider;->a:Lxhg;

    .line 890
    .line 891
    invoke-virtual {v3}, Lxgw;->c()Lxhu;

    .line 892
    .line 893
    .line 894
    move-result-object v3

    .line 895
    check-cast v3, Lxhd;

    .line 896
    .line 897
    const/16 v4, 0x7e

    .line 898
    .line 899
    invoke-interface {v3, v8, v7, v4, v10}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 900
    .line 901
    .line 902
    move-result-object v3

    .line 903
    check-cast v3, Lxhd;

    .line 904
    .line 905
    const-string v4, "Failed to parse handler id from %s."

    .line 906
    .line 907
    invoke-interface {v3, v4, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 908
    .line 909
    .line 910
    sget-object v1, Ltmd;->a:Ltmd;

    .line 911
    .line 912
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 913
    .line 914
    .line 915
    move-result-object v1

    .line 916
    check-cast v1, Laaxb;

    .line 917
    .line 918
    iget-wide v2, v2, Ltmb;->c:J

    .line 919
    .line 920
    invoke-virtual {v1}, Laawz;->O()V

    .line 921
    .line 922
    .line 923
    iget-object v4, v1, Laaxb;->b:Laaxe;

    .line 924
    .line 925
    check-cast v4, Ltmd;

    .line 926
    .line 927
    iget v5, v4, Ltmd;->b:I

    .line 928
    .line 929
    const/16 v17, 0x1

    .line 930
    .line 931
    or-int/lit8 v5, v5, 0x1

    .line 932
    .line 933
    iput v5, v4, Ltmd;->b:I

    .line 934
    .line 935
    iput-wide v2, v4, Ltmd;->c:J

    .line 936
    .line 937
    invoke-virtual {v1}, Laawz;->O()V

    .line 938
    .line 939
    .line 940
    iget-object v2, v1, Laaxb;->b:Laaxe;

    .line 941
    .line 942
    check-cast v2, Ltmd;

    .line 943
    .line 944
    const/16 v3, 0x190

    .line 945
    .line 946
    iput v3, v2, Ltmd;->d:I

    .line 947
    .line 948
    iget v3, v2, Ltmd;->b:I

    .line 949
    .line 950
    or-int/lit8 v3, v3, 0x2

    .line 951
    .line 952
    iput v3, v2, Ltmd;->b:I

    .line 953
    .line 954
    invoke-virtual {v0}, Ljava/lang/IllegalArgumentException;->toString()Ljava/lang/String;

    .line 955
    .line 956
    .line 957
    move-result-object v0

    .line 958
    invoke-virtual {v1}, Laawz;->O()V

    .line 959
    .line 960
    .line 961
    iget-object v2, v1, Laaxb;->b:Laaxe;

    .line 962
    .line 963
    check-cast v2, Ltmd;

    .line 964
    .line 965
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 966
    .line 967
    .line 968
    iget v3, v2, Ltmd;->b:I

    .line 969
    .line 970
    or-int/lit8 v3, v3, 0x4

    .line 971
    .line 972
    iput v3, v2, Ltmd;->b:I

    .line 973
    .line 974
    iput-object v0, v2, Ltmd;->e:Ljava/lang/String;

    .line 975
    .line 976
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 977
    .line 978
    .line 979
    move-result-object v0

    .line 980
    check-cast v0, Ltmd;

    .line 981
    .line 982
    const/4 v1, 0x0

    .line 983
    invoke-static {v0, v1}, Lcom/google/android/libraries/inputmethod/webdebugbridge/WebDebugBridgeContentProvider;->a(Ltmd;Landroid/os/IBinder;)Landroid/os/Bundle;

    .line 984
    .line 985
    .line 986
    move-result-object v0

    .line 987
    return-object v0

    .line 988
    :cond_1a
    :try_start_b
    sget-object v0, Ltmd;->a:Ltmd;

    .line 989
    .line 990
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 991
    .line 992
    .line 993
    move-result-object v0

    .line 994
    check-cast v0, Laaxb;

    .line 995
    .line 996
    invoke-virtual {v0}, Laawz;->O()V

    .line 997
    .line 998
    .line 999
    iget-object v1, v0, Laaxb;->b:Laaxe;

    .line 1000
    .line 1001
    check-cast v1, Ltmd;

    .line 1002
    .line 1003
    const/16 v3, 0x190

    .line 1004
    .line 1005
    iput v3, v1, Ltmd;->d:I

    .line 1006
    .line 1007
    iget v2, v1, Ltmd;->b:I

    .line 1008
    .line 1009
    or-int/lit8 v2, v2, 0x2

    .line 1010
    .line 1011
    iput v2, v1, Ltmd;->b:I

    .line 1012
    .line 1013
    const-string v1, "Neither arg nor extras contains enough information."

    .line 1014
    .line 1015
    invoke-virtual {v0}, Laawz;->O()V

    .line 1016
    .line 1017
    .line 1018
    iget-object v2, v0, Laaxb;->b:Laaxe;

    .line 1019
    .line 1020
    check-cast v2, Ltmd;

    .line 1021
    .line 1022
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1023
    .line 1024
    .line 1025
    iget v3, v2, Ltmd;->b:I

    .line 1026
    .line 1027
    or-int/lit8 v3, v3, 0x4

    .line 1028
    .line 1029
    iput v3, v2, Ltmd;->b:I

    .line 1030
    .line 1031
    iput-object v1, v2, Ltmd;->e:Ljava/lang/String;

    .line 1032
    .line 1033
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 1034
    .line 1035
    .line 1036
    move-result-object v0

    .line 1037
    check-cast v0, Ltmd;

    .line 1038
    .line 1039
    const/4 v1, 0x0

    .line 1040
    invoke-static {v0, v1}, Lcom/google/android/libraries/inputmethod/webdebugbridge/WebDebugBridgeContentProvider;->a(Ltmd;Landroid/os/IBinder;)Landroid/os/Bundle;

    .line 1041
    .line 1042
    .line 1043
    move-result-object v0
    :try_end_b
    .catch Ljava/lang/IllegalArgumentException; {:try_start_b .. :try_end_b} :catch_4
    .catch Ljava/io/IOException; {:try_start_b .. :try_end_b} :catch_3

    .line 1044
    return-object v0

    .line 1045
    :catch_3
    move-exception v0

    .line 1046
    goto :goto_f

    .line 1047
    :catch_4
    move-exception v0

    .line 1048
    :goto_f
    sget-object v1, Ltmd;->a:Ltmd;

    .line 1049
    .line 1050
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 1051
    .line 1052
    .line 1053
    move-result-object v1

    .line 1054
    check-cast v1, Laaxb;

    .line 1055
    .line 1056
    invoke-virtual {v1}, Laawz;->O()V

    .line 1057
    .line 1058
    .line 1059
    iget-object v2, v1, Laaxb;->b:Laaxe;

    .line 1060
    .line 1061
    check-cast v2, Ltmd;

    .line 1062
    .line 1063
    const/16 v3, 0x190

    .line 1064
    .line 1065
    iput v3, v2, Ltmd;->d:I

    .line 1066
    .line 1067
    iget v3, v2, Ltmd;->b:I

    .line 1068
    .line 1069
    or-int/lit8 v3, v3, 0x2

    .line 1070
    .line 1071
    iput v3, v2, Ltmd;->b:I

    .line 1072
    .line 1073
    invoke-virtual {v0}, Ljava/lang/Exception;->toString()Ljava/lang/String;

    .line 1074
    .line 1075
    .line 1076
    move-result-object v0

    .line 1077
    invoke-virtual {v1}, Laawz;->O()V

    .line 1078
    .line 1079
    .line 1080
    iget-object v2, v1, Laaxb;->b:Laaxe;

    .line 1081
    .line 1082
    check-cast v2, Ltmd;

    .line 1083
    .line 1084
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1085
    .line 1086
    .line 1087
    iget v3, v2, Ltmd;->b:I

    .line 1088
    .line 1089
    or-int/lit8 v3, v3, 0x4

    .line 1090
    .line 1091
    iput v3, v2, Ltmd;->b:I

    .line 1092
    .line 1093
    iput-object v0, v2, Ltmd;->e:Ljava/lang/String;

    .line 1094
    .line 1095
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 1096
    .line 1097
    .line 1098
    move-result-object v0

    .line 1099
    check-cast v0, Ltmd;

    .line 1100
    .line 1101
    const/4 v1, 0x0

    .line 1102
    invoke-static {v0, v1}, Lcom/google/android/libraries/inputmethod/webdebugbridge/WebDebugBridgeContentProvider;->a(Ltmd;Landroid/os/IBinder;)Landroid/os/Bundle;

    .line 1103
    .line 1104
    .line 1105
    move-result-object v0

    .line 1106
    goto :goto_11

    .line 1107
    :cond_1b
    sget-object v0, Lcom/google/android/libraries/inputmethod/webdebugbridge/WebDebugBridgeContentProvider;->a:Lxhg;

    .line 1108
    .line 1109
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 1110
    .line 1111
    .line 1112
    move-result-object v1

    .line 1113
    check-cast v1, Lxhd;

    .line 1114
    .line 1115
    const/16 v2, 0xdc

    .line 1116
    .line 1117
    invoke-interface {v1, v8, v9, v2, v10}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1118
    .line 1119
    .line 1120
    move-result-object v1

    .line 1121
    check-cast v1, Lxhd;

    .line 1122
    .line 1123
    const-string v2, "Signature check for package %s with uid %d is not trusted."

    .line 1124
    .line 1125
    invoke-interface {v1, v2, v5, v3}, Lxhd;->G(Ljava/lang/String;Ljava/lang/Object;I)V

    .line 1126
    .line 1127
    .line 1128
    move-object v5, v0

    .line 1129
    goto :goto_10

    .line 1130
    :cond_1c
    invoke-virtual {v5}, Lxgw;->c()Lxhu;

    .line 1131
    .line 1132
    .line 1133
    move-result-object v0

    .line 1134
    check-cast v0, Lxhd;

    .line 1135
    .line 1136
    const/16 v1, 0xbc

    .line 1137
    .line 1138
    invoke-interface {v0, v8, v9, v1, v10}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1139
    .line 1140
    .line 1141
    move-result-object v0

    .line 1142
    check-cast v0, Lxhd;

    .line 1143
    .line 1144
    const-string v1, "Invalid caller packages."

    .line 1145
    .line 1146
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 1147
    .line 1148
    .line 1149
    :goto_10
    invoke-virtual {v5}, Lxgw;->d()Lxhu;

    .line 1150
    .line 1151
    .line 1152
    move-result-object v0

    .line 1153
    check-cast v0, Lxhd;

    .line 1154
    .line 1155
    const/16 v1, 0x42

    .line 1156
    .line 1157
    invoke-interface {v0, v8, v7, v1, v10}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1158
    .line 1159
    .line 1160
    move-result-object v0

    .line 1161
    check-cast v0, Lxhd;

    .line 1162
    .line 1163
    const-string v1, "Caller is not allowed."

    .line 1164
    .line 1165
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 1166
    .line 1167
    .line 1168
    sget-object v0, Ltmd;->a:Ltmd;

    .line 1169
    .line 1170
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 1171
    .line 1172
    .line 1173
    move-result-object v0

    .line 1174
    check-cast v0, Laaxb;

    .line 1175
    .line 1176
    invoke-virtual {v0}, Laawz;->O()V

    .line 1177
    .line 1178
    .line 1179
    iget-object v1, v0, Laaxb;->b:Laaxe;

    .line 1180
    .line 1181
    check-cast v1, Ltmd;

    .line 1182
    .line 1183
    const/16 v3, 0x190

    .line 1184
    .line 1185
    iput v3, v1, Ltmd;->d:I

    .line 1186
    .line 1187
    iget v2, v1, Ltmd;->b:I

    .line 1188
    .line 1189
    or-int/lit8 v2, v2, 0x2

    .line 1190
    .line 1191
    iput v2, v1, Ltmd;->b:I

    .line 1192
    .line 1193
    invoke-virtual {v0}, Laawz;->O()V

    .line 1194
    .line 1195
    .line 1196
    iget-object v1, v0, Laaxb;->b:Laaxe;

    .line 1197
    .line 1198
    check-cast v1, Ltmd;

    .line 1199
    .line 1200
    const-string v2, "Permission denied. The caller process is not allowed or the device needs to be rooted."

    .line 1201
    .line 1202
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1203
    .line 1204
    .line 1205
    iget v3, v1, Ltmd;->b:I

    .line 1206
    .line 1207
    or-int/lit8 v3, v3, 0x4

    .line 1208
    .line 1209
    iput v3, v1, Ltmd;->b:I

    .line 1210
    .line 1211
    iput-object v2, v1, Ltmd;->e:Ljava/lang/String;

    .line 1212
    .line 1213
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 1214
    .line 1215
    .line 1216
    move-result-object v0

    .line 1217
    check-cast v0, Ltmd;

    .line 1218
    .line 1219
    const/4 v1, 0x0

    .line 1220
    invoke-static {v0, v1}, Lcom/google/android/libraries/inputmethod/webdebugbridge/WebDebugBridgeContentProvider;->a(Ltmd;Landroid/os/IBinder;)Landroid/os/Bundle;

    .line 1221
    .line 1222
    .line 1223
    move-result-object v0

    .line 1224
    :goto_11
    return-object v0

    .line 1225
    :pswitch_data_0
    .packed-switch 0x2328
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

.method public final delete(Landroid/net/Uri;Ljava/lang/String;[Ljava/lang/String;)I
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final getType(Landroid/net/Uri;)Ljava/lang/String;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return-object p0
.end method

.method public final insert(Landroid/net/Uri;Landroid/content/ContentValues;)Landroid/net/Uri;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return-object p0
.end method

.method public final onCreate()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final query(Landroid/net/Uri;[Ljava/lang/String;Ljava/lang/String;[Ljava/lang/String;Ljava/lang/String;)Landroid/database/Cursor;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return-object p0
.end method

.method public final update(Landroid/net/Uri;Landroid/content/ContentValues;Ljava/lang/String;[Ljava/lang/String;)I
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method
