.class public final Llvv;
.super Leml;
.source "PG"

# interfaces
.implements Llvw;


# instance fields
.field final synthetic a:Lcom/google/android/gms/learning/dynamite/proxy/InAppExampleStoreProxyImpl;


# direct methods
.method public constructor <init>(Lcom/google/android/gms/learning/dynamite/proxy/InAppExampleStoreProxyImpl;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Llvv;->a:Lcom/google/android/gms/learning/dynamite/proxy/InAppExampleStoreProxyImpl;

    .line 5
    .line 6
    const-string p1, "com.google.android.gms.learning.dynamite.proxy.IExampleStoreProxy"

    .line 7
    .line 8
    invoke-direct {p0, p1}, Leml;-><init>(Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method protected final B(ILandroid/os/Parcel;Landroid/os/Parcel;)Z
    .locals 8

    .line 1
    const/4 v0, 0x3

    .line 2
    const/4 v1, 0x1

    .line 3
    if-eq p1, v0, :cond_1

    .line 4
    .line 5
    const/4 p0, 0x4

    .line 6
    if-eq p1, p0, :cond_0

    .line 7
    .line 8
    const/4 v1, 0x0

    .line 9
    goto :goto_2

    .line 10
    :cond_0
    invoke-virtual {p3}, Landroid/os/Parcel;->writeNoException()V

    .line 11
    .line 12
    .line 13
    sget p0, Lemm;->a:I

    .line 14
    .line 15
    invoke-virtual {p3, v1}, Landroid/os/Parcel;->writeInt(I)V

    .line 16
    .line 17
    .line 18
    goto :goto_2

    .line 19
    :cond_1
    invoke-virtual {p2}, Landroid/os/Parcel;->readString()Ljava/lang/String;

    .line 20
    .line 21
    .line 22
    move-result-object v3

    .line 23
    invoke-virtual {p2}, Landroid/os/Parcel;->createByteArray()[B

    .line 24
    .line 25
    .line 26
    move-result-object v4

    .line 27
    invoke-virtual {p2}, Landroid/os/Parcel;->createByteArray()[B

    .line 28
    .line 29
    .line 30
    move-result-object v5

    .line 31
    invoke-virtual {p2}, Landroid/os/Parcel;->readStrongBinder()Landroid/os/IBinder;

    .line 32
    .line 33
    .line 34
    move-result-object p1

    .line 35
    if-nez p1, :cond_2

    .line 36
    .line 37
    const/4 p1, 0x0

    .line 38
    goto :goto_0

    .line 39
    :cond_2
    const-string p3, "com.google.android.gms.learning.dynamite.proxy.IExampleStoreChunkingQueryCallback"

    .line 40
    .line 41
    invoke-interface {p1, p3}, Landroid/os/IBinder;->queryLocalInterface(Ljava/lang/String;)Landroid/os/IInterface;

    .line 42
    .line 43
    .line 44
    move-result-object p3

    .line 45
    instance-of v0, p3, Llvt;

    .line 46
    .line 47
    if-eqz v0, :cond_3

    .line 48
    .line 49
    move-object p1, p3

    .line 50
    check-cast p1, Llvt;

    .line 51
    .line 52
    :goto_0
    move-object v6, p1

    .line 53
    goto :goto_1

    .line 54
    :cond_3
    new-instance p3, Llvr;

    .line 55
    .line 56
    invoke-direct {p3, p1}, Llvr;-><init>(Landroid/os/IBinder;)V

    .line 57
    .line 58
    .line 59
    move-object v6, p3

    .line 60
    :goto_1
    invoke-virtual {p2}, Landroid/os/Parcel;->createByteArray()[B

    .line 61
    .line 62
    .line 63
    move-result-object v7

    .line 64
    invoke-static {p2}, Lemm;->b(Landroid/os/Parcel;)V

    .line 65
    .line 66
    .line 67
    move-object v2, p0

    .line 68
    invoke-virtual/range {v2 .. v7}, Llvv;->e(Ljava/lang/String;[B[BLlvt;[B)V

    .line 69
    .line 70
    .line 71
    :goto_2
    return v1
.end method

.method public final e(Ljava/lang/String;[B[BLlvt;[B)V
    .locals 18

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    move-object/from16 v0, p2

    .line 4
    .line 5
    move-object/from16 v2, p3

    .line 6
    .line 7
    move-object/from16 v12, p5

    .line 8
    .line 9
    iget-object v3, v1, Llvv;->a:Lcom/google/android/gms/learning/dynamite/proxy/InAppExampleStoreProxyImpl;

    .line 10
    .line 11
    iget-object v3, v3, Lcom/google/android/gms/learning/dynamite/proxy/InAppExampleStoreProxyImpl;->a:Landroid/content/Context;

    .line 12
    .line 13
    invoke-static {}, Landroid/os/Binder;->getCallingUid()I

    .line 14
    .line 15
    .line 16
    move-result v4

    .line 17
    invoke-virtual {v3}, Landroid/content/Context;->getApplicationInfo()Landroid/content/pm/ApplicationInfo;

    .line 18
    .line 19
    .line 20
    move-result-object v5

    .line 21
    iget v5, v5, Landroid/content/pm/ApplicationInfo;->uid:I

    .line 22
    .line 23
    if-eq v4, v5, :cond_2

    .line 24
    .line 25
    invoke-static {v3}, Llqh;->b(Landroid/content/Context;)Llut;

    .line 26
    .line 27
    .line 28
    move-result-object v5

    .line 29
    const-string v6, "com.google.android.gms"

    .line 30
    .line 31
    :try_start_0
    iget-object v5, v5, Llut;->a:Ljava/lang/Object;

    .line 32
    .line 33
    const-string v7, "appops"

    .line 34
    .line 35
    check-cast v5, Landroid/content/Context;

    .line 36
    .line 37
    invoke-virtual {v5, v7}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    .line 38
    .line 39
    .line 40
    move-result-object v5

    .line 41
    check-cast v5, Landroid/app/AppOpsManager;

    .line 42
    .line 43
    if-eqz v5, :cond_0

    .line 44
    .line 45
    invoke-virtual {v5, v4, v6}, Landroid/app/AppOpsManager;->checkPackage(ILjava/lang/String;)V
    :try_end_0
    .catch Ljava/lang/SecurityException; {:try_start_0 .. :try_end_0} :catch_0

    .line 46
    .line 47
    .line 48
    invoke-virtual {v3}, Landroid/content/Context;->getPackageManager()Landroid/content/pm/PackageManager;

    .line 49
    .line 50
    .line 51
    move-result-object v5

    .line 52
    :try_start_1
    const-string v6, "com.google.android.gms"

    .line 53
    .line 54
    const/16 v7, 0x40

    .line 55
    .line 56
    invoke-virtual {v5, v6, v7}, Landroid/content/pm/PackageManager;->getPackageInfo(Ljava/lang/String;I)Landroid/content/pm/PackageInfo;

    .line 57
    .line 58
    .line 59
    move-result-object v5
    :try_end_1
    .catch Landroid/content/pm/PackageManager$NameNotFoundException; {:try_start_1 .. :try_end_1} :catch_0

    .line 60
    invoke-static {v3}, Lliv;->a(Landroid/content/Context;)Lliv;

    .line 61
    .line 62
    .line 63
    move-result-object v3

    .line 64
    if-eqz v5, :cond_1

    .line 65
    .line 66
    const/4 v6, 0x0

    .line 67
    invoke-static {v5, v6}, Lliv;->c(Landroid/content/pm/PackageInfo;Z)Z

    .line 68
    .line 69
    .line 70
    move-result v6

    .line 71
    if-nez v6, :cond_2

    .line 72
    .line 73
    const/4 v6, 0x1

    .line 74
    invoke-static {v5, v6}, Lliv;->c(Landroid/content/pm/PackageInfo;Z)Z

    .line 75
    .line 76
    .line 77
    move-result v5

    .line 78
    if-eqz v5, :cond_1

    .line 79
    .line 80
    iget-object v3, v3, Lliv;->c:Ljava/lang/Object;

    .line 81
    .line 82
    check-cast v3, Landroid/content/Context;

    .line 83
    .line 84
    invoke-static {v3}, Lliu;->d(Landroid/content/Context;)Z

    .line 85
    .line 86
    .line 87
    move-result v3

    .line 88
    if-nez v3, :cond_2

    .line 89
    .line 90
    const-string v0, "GoogleSignatureVerifier"

    .line 91
    .line 92
    const-string v1, "Test-keys aren\'t accepted on this build."

    .line 93
    .line 94
    invoke-static {v0, v1}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 95
    .line 96
    .line 97
    goto :goto_0

    .line 98
    :cond_0
    :try_start_2
    new-instance v0, Ljava/lang/NullPointerException;

    .line 99
    .line 100
    const-string v1, "context.getSystemService(Context.APP_OPS_SERVICE) is null"

    .line 101
    .line 102
    invoke-direct {v0, v1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 103
    .line 104
    .line 105
    throw v0
    :try_end_2
    .catch Ljava/lang/SecurityException; {:try_start_2 .. :try_end_2} :catch_0

    .line 106
    :catch_0
    :cond_1
    :goto_0
    const-string v0, "Disallowed caller! uid="

    .line 107
    .line 108
    invoke-static {v4, v0}, La;->cd(ILjava/lang/String;)Ljava/lang/String;

    .line 109
    .line 110
    .line 111
    move-result-object v0

    .line 112
    const-string v1, "brella.InAppExStPrxImpl"

    .line 113
    .line 114
    invoke-static {v1, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 115
    .line 116
    .line 117
    new-instance v1, Ljava/lang/SecurityException;

    .line 118
    .line 119
    invoke-direct {v1, v0}, Ljava/lang/SecurityException;-><init>(Ljava/lang/String;)V

    .line 120
    .line 121
    .line 122
    throw v1

    .line 123
    :cond_2
    iget-object v3, v1, Llvv;->a:Lcom/google/android/gms/learning/dynamite/proxy/InAppExampleStoreProxyImpl;

    .line 124
    .line 125
    iget-boolean v4, v3, Lcom/google/android/gms/learning/dynamite/proxy/InAppExampleStoreProxyImpl;->g:Z

    .line 126
    .line 127
    const/4 v13, 0x0

    .line 128
    if-eqz v4, :cond_3

    .line 129
    .line 130
    move-object v7, v13

    .line 131
    goto :goto_1

    .line 132
    :cond_3
    invoke-static {v0}, Lzqh;->a([B)Lzrr;

    .line 133
    .line 134
    .line 135
    move-result-object v4

    .line 136
    move-object v7, v4

    .line 137
    :goto_1
    iget-object v4, v3, Lcom/google/android/gms/learning/dynamite/proxy/InAppExampleStoreProxyImpl;->f:Lwsp;

    .line 138
    .line 139
    invoke-virtual {v4}, Lwsp;->a()J

    .line 140
    .line 141
    .line 142
    move-result-wide v14

    .line 143
    iget-object v11, v3, Lcom/google/android/gms/learning/dynamite/proxy/InAppExampleStoreProxyImpl;->c:Ljava/lang/Object;

    .line 144
    .line 145
    monitor-enter v11

    .line 146
    if-eqz v7, :cond_7

    .line 147
    .line 148
    :try_start_3
    invoke-static {}, Laawt;->a()Laawt;

    .line 149
    .line 150
    .line 151
    move-result-object v0

    .line 152
    sget-object v4, Lzrj;->a:Lzrj;

    .line 153
    .line 154
    invoke-static {v4, v12, v0}, Laaxe;->x(Laaxe;[BLaawt;)Laaxe;

    .line 155
    .line 156
    .line 157
    move-result-object v0

    .line 158
    move-object v8, v0

    .line 159
    check-cast v8, Lzrj;

    .line 160
    .line 161
    iget-object v0, v8, Lzrj;->d:Laavs;
    :try_end_3
    .catch Laaya; {:try_start_3 .. :try_end_3} :catch_6
    .catch Landroid/os/RemoteException; {:try_start_3 .. :try_end_3} :catch_5
    .catch Ljava/lang/RuntimeException; {:try_start_3 .. :try_end_3} :catch_4
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 162
    .line 163
    if-nez v0, :cond_4

    .line 164
    .line 165
    :try_start_4
    sget-object v0, Laavs;->a:Laavs;
    :try_end_4
    .catch Laaya; {:try_start_4 .. :try_end_4} :catch_3
    .catch Landroid/os/RemoteException; {:try_start_4 .. :try_end_4} :catch_2
    .catch Ljava/lang/RuntimeException; {:try_start_4 .. :try_end_4} :catch_1
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    .line 166
    .line 167
    :cond_4
    :try_start_5
    iget-object v0, v0, Laavs;->c:Laawg;

    .line 168
    .line 169
    invoke-static {}, Laawt;->a()Laawt;

    .line 170
    .line 171
    .line 172
    move-result-object v4

    .line 173
    sget-object v5, Lmae;->a:Lmae;

    .line 174
    .line 175
    invoke-static {v5, v0, v4}, Laaxe;->v(Laaxe;Laawg;Laawt;)Laaxe;

    .line 176
    .line 177
    .line 178
    move-result-object v0

    .line 179
    check-cast v0, Lmae;

    .line 180
    .line 181
    iget-object v0, v0, Lmae;->b:Lmah;
    :try_end_5
    .catch Laaya; {:try_start_5 .. :try_end_5} :catch_6
    .catch Landroid/os/RemoteException; {:try_start_5 .. :try_end_5} :catch_5
    .catch Ljava/lang/RuntimeException; {:try_start_5 .. :try_end_5} :catch_4
    .catchall {:try_start_5 .. :try_end_5} :catchall_1

    .line 182
    .line 183
    if-nez v0, :cond_5

    .line 184
    .line 185
    :try_start_6
    sget-object v0, Lmah;->a:Lmah;
    :try_end_6
    .catch Laaya; {:try_start_6 .. :try_end_6} :catch_3
    .catch Landroid/os/RemoteException; {:try_start_6 .. :try_end_6} :catch_2
    .catch Ljava/lang/RuntimeException; {:try_start_6 .. :try_end_6} :catch_1
    .catchall {:try_start_6 .. :try_end_6} :catchall_0

    .line 186
    .line 187
    :cond_5
    :try_start_7
    new-instance v4, Llvi;

    .line 188
    .line 189
    iget-object v0, v3, Lcom/google/android/gms/learning/dynamite/proxy/InAppExampleStoreProxyImpl;->a:Landroid/content/Context;

    .line 190
    .line 191
    invoke-virtual {v0}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 192
    .line 193
    .line 194
    move-result-object v5

    .line 195
    sget-object v6, Llvx;->a:Ljava/util/concurrent/Executor;

    .line 196
    .line 197
    iget-object v9, v3, Lcom/google/android/gms/learning/dynamite/proxy/InAppExampleStoreProxyImpl;->e:Llug;

    .line 198
    .line 199
    iget-object v10, v3, Lcom/google/android/gms/learning/dynamite/proxy/InAppExampleStoreProxyImpl;->f:Lwsp;

    .line 200
    .line 201
    invoke-direct/range {v4 .. v10}, Llvi;-><init>(Landroid/content/Context;Ljava/util/concurrent/Executor;Lzrr;Lzrj;Llug;Lwsp;)V

    .line 202
    .line 203
    .line 204
    iget-object v0, v7, Lzrr;->d:Laavs;
    :try_end_7
    .catch Laaya; {:try_start_7 .. :try_end_7} :catch_6
    .catch Landroid/os/RemoteException; {:try_start_7 .. :try_end_7} :catch_5
    .catch Ljava/lang/RuntimeException; {:try_start_7 .. :try_end_7} :catch_4
    .catchall {:try_start_7 .. :try_end_7} :catchall_1

    .line 205
    .line 206
    if-nez v0, :cond_6

    .line 207
    .line 208
    :try_start_8
    sget-object v0, Laavs;->a:Laavs;
    :try_end_8
    .catch Laaya; {:try_start_8 .. :try_end_8} :catch_3
    .catch Landroid/os/RemoteException; {:try_start_8 .. :try_end_8} :catch_2
    .catch Ljava/lang/RuntimeException; {:try_start_8 .. :try_end_8} :catch_1
    .catchall {:try_start_8 .. :try_end_8} :catchall_0

    .line 209
    .line 210
    goto :goto_3

    .line 211
    :catchall_0
    move-exception v0

    .line 212
    move-object v8, v11

    .line 213
    goto/16 :goto_e

    .line 214
    .line 215
    :catch_1
    move-exception v0

    .line 216
    goto :goto_2

    .line 217
    :catch_2
    move-exception v0

    .line 218
    goto :goto_2

    .line 219
    :catch_3
    move-exception v0

    .line 220
    :goto_2
    move-object/from16 v3, p1

    .line 221
    .line 222
    move-object v8, v11

    .line 223
    move-wide v5, v14

    .line 224
    goto/16 :goto_c

    .line 225
    .line 226
    :cond_6
    :goto_3
    :try_start_9
    invoke-virtual {v0}, Laavp;->j()[B

    .line 227
    .line 228
    .line 229
    move-result-object v0

    .line 230
    iget-object v5, v3, Lcom/google/android/gms/learning/dynamite/proxy/InAppExampleStoreProxyImpl;->b:Llyf;

    .line 231
    .line 232
    new-instance v6, Llro;

    .line 233
    .line 234
    invoke-direct {v6, v0}, Llro;-><init>(Ljava/lang/Object;)V

    .line 235
    .line 236
    .line 237
    new-instance v0, Llro;

    .line 238
    .line 239
    invoke-direct {v0, v2}, Llro;-><init>(Ljava/lang/Object;)V

    .line 240
    .line 241
    .line 242
    new-instance v2, Llyb;

    .line 243
    .line 244
    iget-object v7, v3, Lcom/google/android/gms/learning/dynamite/proxy/InAppExampleStoreProxyImpl;->f:Lwsp;

    .line 245
    .line 246
    iget-object v9, v3, Lcom/google/android/gms/learning/dynamite/proxy/InAppExampleStoreProxyImpl;->d:Ljava/util/List;

    .line 247
    .line 248
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 249
    .line 250
    .line 251
    new-instance v10, Lacjv;

    .line 252
    .line 253
    invoke-direct {v10, v3}, Lacjv;-><init>(Ljava/lang/Object;)V
    :try_end_9
    .catch Laaya; {:try_start_9 .. :try_end_9} :catch_6
    .catch Landroid/os/RemoteException; {:try_start_9 .. :try_end_9} :catch_5
    .catch Ljava/lang/RuntimeException; {:try_start_9 .. :try_end_9} :catch_4
    .catchall {:try_start_9 .. :try_end_9} :catchall_1

    .line 254
    .line 255
    .line 256
    move-object/from16 v3, p1

    .line 257
    .line 258
    move-object v8, v11

    .line 259
    move-object v11, v4

    .line 260
    move-object/from16 v4, p4

    .line 261
    .line 262
    move-wide/from16 v16, v14

    .line 263
    .line 264
    move-object v14, v5

    .line 265
    move-object v15, v6

    .line 266
    move-wide/from16 v5, v16

    .line 267
    .line 268
    :try_start_a
    invoke-direct/range {v2 .. v11}, Llyb;-><init>(Ljava/lang/String;Llvt;JLwsp;Ljava/lang/Object;Ljava/util/List;Lacjv;Llvf;)V
    :try_end_a
    .catch Laaya; {:try_start_a .. :try_end_a} :catch_9
    .catch Landroid/os/RemoteException; {:try_start_a .. :try_end_a} :catch_8
    .catch Ljava/lang/RuntimeException; {:try_start_a .. :try_end_a} :catch_7
    .catchall {:try_start_a .. :try_end_a} :catchall_3

    .line 269
    .line 270
    .line 271
    move-object v10, v8

    .line 272
    move-wide v8, v5

    .line 273
    :try_start_b
    new-instance v7, Llro;

    .line 274
    .line 275
    invoke-direct {v7, v12}, Llro;-><init>(Ljava/lang/Object;)V

    .line 276
    .line 277
    .line 278
    move-object/from16 v3, p1

    .line 279
    .line 280
    move-object v5, v0

    .line 281
    move-object v6, v2

    .line 282
    move-object v2, v14

    .line 283
    move-object v4, v15

    .line 284
    invoke-interface/range {v2 .. v7}, Llyf;->f(Ljava/lang/String;Llrp;Llrp;Llyc;Llrp;)V

    .line 285
    .line 286
    .line 287
    goto :goto_5

    .line 288
    :catchall_1
    move-exception v0

    .line 289
    move-object v10, v11

    .line 290
    goto/16 :goto_9

    .line 291
    .line 292
    :catch_4
    move-exception v0

    .line 293
    goto :goto_4

    .line 294
    :catch_5
    move-exception v0

    .line 295
    goto :goto_4

    .line 296
    :catch_6
    move-exception v0

    .line 297
    :goto_4
    move-object v10, v11

    .line 298
    move-wide v8, v14

    .line 299
    goto/16 :goto_a

    .line 300
    .line 301
    :cond_7
    move-object v10, v11

    .line 302
    move-wide v8, v14

    .line 303
    array-length v4, v12

    .line 304
    if-eqz v4, :cond_8

    .line 305
    .line 306
    iget-object v4, v3, Lcom/google/android/gms/learning/dynamite/proxy/InAppExampleStoreProxyImpl;->b:Llyf;

    .line 307
    .line 308
    invoke-interface {v4}, Llyf;->g()Z

    .line 309
    .line 310
    .line 311
    move-result v4

    .line 312
    if-eqz v4, :cond_8

    .line 313
    .line 314
    iget-object v14, v3, Lcom/google/android/gms/learning/dynamite/proxy/InAppExampleStoreProxyImpl;->b:Llyf;

    .line 315
    .line 316
    new-instance v15, Llro;

    .line 317
    .line 318
    invoke-direct {v15, v0}, Llro;-><init>(Ljava/lang/Object;)V

    .line 319
    .line 320
    .line 321
    new-instance v0, Llro;

    .line 322
    .line 323
    invoke-direct {v0, v2}, Llro;-><init>(Ljava/lang/Object;)V

    .line 324
    .line 325
    .line 326
    new-instance v2, Llyb;

    .line 327
    .line 328
    iget-object v7, v3, Lcom/google/android/gms/learning/dynamite/proxy/InAppExampleStoreProxyImpl;->f:Lwsp;
    :try_end_b
    .catch Laaya; {:try_start_b .. :try_end_b} :catch_15
    .catch Landroid/os/RemoteException; {:try_start_b .. :try_end_b} :catch_14
    .catch Ljava/lang/RuntimeException; {:try_start_b .. :try_end_b} :catch_13
    .catchall {:try_start_b .. :try_end_b} :catchall_2

    .line 329
    .line 330
    move-wide v5, v8

    .line 331
    :try_start_c
    iget-object v9, v3, Lcom/google/android/gms/learning/dynamite/proxy/InAppExampleStoreProxyImpl;->d:Ljava/util/List;

    .line 332
    .line 333
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;
    :try_end_c
    .catch Laaya; {:try_start_c .. :try_end_c} :catch_12
    .catch Landroid/os/RemoteException; {:try_start_c .. :try_end_c} :catch_11
    .catch Ljava/lang/RuntimeException; {:try_start_c .. :try_end_c} :catch_10
    .catchall {:try_start_c .. :try_end_c} :catchall_2

    .line 334
    .line 335
    .line 336
    move-object v8, v10

    .line 337
    :try_start_d
    new-instance v10, Lacjv;

    .line 338
    .line 339
    invoke-direct {v10, v3}, Lacjv;-><init>(Ljava/lang/Object;)V

    .line 340
    .line 341
    .line 342
    new-instance v11, Llvz;

    .line 343
    .line 344
    invoke-direct {v11}, Ljava/lang/Object;-><init>()V

    .line 345
    .line 346
    .line 347
    move-object/from16 v3, p1

    .line 348
    .line 349
    move-object/from16 v4, p4

    .line 350
    .line 351
    invoke-direct/range {v2 .. v11}, Llyb;-><init>(Ljava/lang/String;Llvt;JLwsp;Ljava/lang/Object;Ljava/util/List;Lacjv;Llvf;)V
    :try_end_d
    .catch Laaya; {:try_start_d .. :try_end_d} :catch_9
    .catch Landroid/os/RemoteException; {:try_start_d .. :try_end_d} :catch_8
    .catch Ljava/lang/RuntimeException; {:try_start_d .. :try_end_d} :catch_7
    .catchall {:try_start_d .. :try_end_d} :catchall_3

    .line 352
    .line 353
    .line 354
    move-object v10, v8

    .line 355
    move-wide v8, v5

    .line 356
    :try_start_e
    new-instance v7, Llro;

    .line 357
    .line 358
    invoke-direct {v7, v12}, Llro;-><init>(Ljava/lang/Object;)V

    .line 359
    .line 360
    .line 361
    move-object/from16 v3, p1

    .line 362
    .line 363
    move-object v5, v0

    .line 364
    move-object v6, v2

    .line 365
    move-object v2, v14

    .line 366
    move-object v4, v15

    .line 367
    invoke-interface/range {v2 .. v7}, Llyf;->f(Ljava/lang/String;Llrp;Llrp;Llyc;Llrp;)V

    .line 368
    .line 369
    .line 370
    :goto_5
    move-object v8, v10

    .line 371
    goto/16 :goto_d

    .line 372
    .line 373
    :catch_7
    move-exception v0

    .line 374
    goto :goto_6

    .line 375
    :catch_8
    move-exception v0

    .line 376
    goto :goto_6

    .line 377
    :catch_9
    move-exception v0

    .line 378
    :goto_6
    move-object v10, v8

    .line 379
    goto :goto_8

    .line 380
    :cond_8
    iget-object v12, v3, Lcom/google/android/gms/learning/dynamite/proxy/InAppExampleStoreProxyImpl;->b:Llyf;

    .line 381
    .line 382
    new-instance v14, Llro;

    .line 383
    .line 384
    invoke-direct {v14, v0}, Llro;-><init>(Ljava/lang/Object;)V

    .line 385
    .line 386
    .line 387
    new-instance v0, Llro;

    .line 388
    .line 389
    invoke-direct {v0, v2}, Llro;-><init>(Ljava/lang/Object;)V

    .line 390
    .line 391
    .line 392
    new-instance v2, Llyb;

    .line 393
    .line 394
    iget-object v7, v3, Lcom/google/android/gms/learning/dynamite/proxy/InAppExampleStoreProxyImpl;->f:Lwsp;
    :try_end_e
    .catch Laaya; {:try_start_e .. :try_end_e} :catch_15
    .catch Landroid/os/RemoteException; {:try_start_e .. :try_end_e} :catch_14
    .catch Ljava/lang/RuntimeException; {:try_start_e .. :try_end_e} :catch_13
    .catchall {:try_start_e .. :try_end_e} :catchall_2

    .line 395
    .line 396
    move-wide v5, v8

    .line 397
    :try_start_f
    iget-object v9, v3, Lcom/google/android/gms/learning/dynamite/proxy/InAppExampleStoreProxyImpl;->d:Ljava/util/List;

    .line 398
    .line 399
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;
    :try_end_f
    .catch Laaya; {:try_start_f .. :try_end_f} :catch_12
    .catch Landroid/os/RemoteException; {:try_start_f .. :try_end_f} :catch_11
    .catch Ljava/lang/RuntimeException; {:try_start_f .. :try_end_f} :catch_10
    .catchall {:try_start_f .. :try_end_f} :catchall_2

    .line 400
    .line 401
    .line 402
    move-object v8, v10

    .line 403
    :try_start_10
    new-instance v10, Lacjv;

    .line 404
    .line 405
    invoke-direct {v10, v3}, Lacjv;-><init>(Ljava/lang/Object;)V

    .line 406
    .line 407
    .line 408
    new-instance v11, Llvz;

    .line 409
    .line 410
    invoke-direct {v11}, Ljava/lang/Object;-><init>()V
    :try_end_10
    .catch Laaya; {:try_start_10 .. :try_end_10} :catch_f
    .catch Landroid/os/RemoteException; {:try_start_10 .. :try_end_10} :catch_e
    .catch Ljava/lang/RuntimeException; {:try_start_10 .. :try_end_10} :catch_d
    .catchall {:try_start_10 .. :try_end_10} :catchall_3

    .line 411
    .line 412
    .line 413
    move-object/from16 v3, p1

    .line 414
    .line 415
    move-object/from16 v4, p4

    .line 416
    .line 417
    :try_start_11
    invoke-direct/range {v2 .. v11}, Llyb;-><init>(Ljava/lang/String;Llvt;JLwsp;Ljava/lang/Object;Ljava/util/List;Lacjv;Llvf;)V

    .line 418
    .line 419
    .line 420
    invoke-interface {v12, v3, v14, v0, v2}, Llyf;->e(Ljava/lang/String;Llrp;Llrp;Llyc;)V
    :try_end_11
    .catch Laaya; {:try_start_11 .. :try_end_11} :catch_c
    .catch Landroid/os/RemoteException; {:try_start_11 .. :try_end_11} :catch_b
    .catch Ljava/lang/RuntimeException; {:try_start_11 .. :try_end_11} :catch_a
    .catchall {:try_start_11 .. :try_end_11} :catchall_3

    .line 421
    .line 422
    .line 423
    goto/16 :goto_d

    .line 424
    .line 425
    :catch_a
    move-exception v0

    .line 426
    goto :goto_c

    .line 427
    :catch_b
    move-exception v0

    .line 428
    goto :goto_c

    .line 429
    :catch_c
    move-exception v0

    .line 430
    goto :goto_c

    .line 431
    :catch_d
    move-exception v0

    .line 432
    goto :goto_7

    .line 433
    :catch_e
    move-exception v0

    .line 434
    goto :goto_7

    .line 435
    :catch_f
    move-exception v0

    .line 436
    :goto_7
    move-object/from16 v3, p1

    .line 437
    .line 438
    goto :goto_c

    .line 439
    :catch_10
    move-exception v0

    .line 440
    goto :goto_8

    .line 441
    :catch_11
    move-exception v0

    .line 442
    goto :goto_8

    .line 443
    :catch_12
    move-exception v0

    .line 444
    :goto_8
    move-object/from16 v3, p1

    .line 445
    .line 446
    goto :goto_b

    .line 447
    :catchall_2
    move-exception v0

    .line 448
    :goto_9
    move-object v8, v10

    .line 449
    goto :goto_e

    .line 450
    :catch_13
    move-exception v0

    .line 451
    goto :goto_a

    .line 452
    :catch_14
    move-exception v0

    .line 453
    goto :goto_a

    .line 454
    :catch_15
    move-exception v0

    .line 455
    :goto_a
    move-object/from16 v3, p1

    .line 456
    .line 457
    move-wide v5, v8

    .line 458
    :goto_b
    move-object v8, v10

    .line 459
    :goto_c
    :try_start_12
    instance-of v2, v0, Ljava/lang/RuntimeException;

    .line 460
    .line 461
    if-eqz v2, :cond_9

    .line 462
    .line 463
    iget-object v2, v1, Llvv;->a:Lcom/google/android/gms/learning/dynamite/proxy/InAppExampleStoreProxyImpl;

    .line 464
    .line 465
    sget-object v4, Lufj;->bt:Lufj;

    .line 466
    .line 467
    invoke-virtual {v2, v4, v3}, Lcom/google/android/gms/learning/dynamite/proxy/InAppExampleStoreProxyImpl;->b(Lufj;Ljava/lang/String;)V
    :try_end_12
    .catchall {:try_start_12 .. :try_end_12} :catchall_3

    .line 468
    .line 469
    .line 470
    :cond_9
    :try_start_13
    new-instance v2, Lcom/google/android/gms/common/api/Status;

    .line 471
    .line 472
    instance-of v3, v0, Landroid/os/RemoteException;

    .line 473
    .line 474
    const/16 v4, 0x8

    .line 475
    .line 476
    if-nez v3, :cond_a

    .line 477
    .line 478
    instance-of v3, v0, Laaya;

    .line 479
    .line 480
    if-nez v3, :cond_a

    .line 481
    .line 482
    const/16 v4, 0xa

    .line 483
    .line 484
    :cond_a
    invoke-static {v0}, Lwsn;->a(Ljava/lang/Throwable;)Ljava/lang/String;

    .line 485
    .line 486
    .line 487
    move-result-object v0

    .line 488
    invoke-direct {v2, v4, v0, v13, v13}, Lcom/google/android/gms/common/api/Status;-><init>(ILjava/lang/String;Landroid/app/PendingIntent;Llhx;)V

    .line 489
    .line 490
    .line 491
    iget-object v0, v1, Llvv;->a:Lcom/google/android/gms/learning/dynamite/proxy/InAppExampleStoreProxyImpl;

    .line 492
    .line 493
    iget-object v0, v0, Lcom/google/android/gms/learning/dynamite/proxy/InAppExampleStoreProxyImpl;->f:Lwsp;

    .line 494
    .line 495
    invoke-virtual {v0}, Lwsp;->a()J

    .line 496
    .line 497
    .line 498
    move-result-wide v0

    .line 499
    sub-long v5, v0, v5

    .line 500
    .line 501
    const-wide/16 v3, 0x0

    .line 502
    .line 503
    move-object/from16 v1, p4

    .line 504
    .line 505
    invoke-interface/range {v1 .. v6}, Llvt;->e(Lcom/google/android/gms/common/api/Status;JJ)V
    :try_end_13
    .catch Landroid/os/RemoteException; {:try_start_13 .. :try_end_13} :catch_16
    .catchall {:try_start_13 .. :try_end_13} :catchall_3

    .line 506
    .line 507
    .line 508
    goto :goto_d

    .line 509
    :catch_16
    move-exception v0

    .line 510
    :try_start_14
    const-string v1, "brella.InAppExStPrxImpl"

    .line 511
    .line 512
    const-string v2, "Failed to call onStartQueryFailure on AIDL callback"

    .line 513
    .line 514
    invoke-static {v1, v2, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 515
    .line 516
    .line 517
    :goto_d
    monitor-exit v8

    .line 518
    return-void

    .line 519
    :goto_e
    monitor-exit v8
    :try_end_14
    .catchall {:try_start_14 .. :try_end_14} :catchall_3

    .line 520
    throw v0

    .line 521
    :catchall_3
    move-exception v0

    .line 522
    goto :goto_e
.end method

.method public final f()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method
