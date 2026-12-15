.class public Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;
.super Llyy;
.source "PG"


# static fields
.field public static final a:Luey;


# instance fields
.field public final b:Ljava/lang/Object;

.field public c:Landroid/content/Context;

.field d:Llwu;

.field e:Landroid/content/ServiceConnection;

.field public f:Llzb;

.field public final g:Ljava/util/concurrent/atomic/AtomicBoolean;

.field public final h:Ljava/util/concurrent/atomic/AtomicBoolean;

.field public final i:Ljava/util/concurrent/atomic/AtomicBoolean;

.field private final j:Ljava/util/Map;

.field private final k:J

.field private final l:Ljava/util/concurrent/atomic/AtomicBoolean;


# direct methods
.method public static synthetic $r8$lambda$BKFS4OqCQlF-CpRkuFf3f-5J5TI(Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;Llty;Llug;Lltx;Llyf;)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2, p3, p4}, Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;->c(Llty;Llug;Lltx;Llyf;)V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "brella"

    .line 2
    .line 3
    const-string v1, "InvocationImpl"

    .line 4
    .line 5
    invoke-static {v0, v1}, Lues;->b(Ljava/lang/String;Ljava/lang/String;)Luey;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    sput-object v0, Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;->a:Luey;

    .line 10
    .line 11
    return-void
.end method

.method public constructor <init>()V
    .locals 2

    .line 1
    invoke-direct {p0}, Llyy;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/lang/Object;

    .line 5
    .line 6
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;->b:Ljava/lang/Object;

    .line 10
    .line 11
    new-instance v0, Ljava/util/HashMap;

    .line 12
    .line 13
    invoke-direct {v0}, Ljava/util/HashMap;-><init>()V

    .line 14
    .line 15
    .line 16
    invoke-static {v0}, Lj$/util/DesugarCollections;->synchronizedMap(Ljava/util/Map;)Ljava/util/Map;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    iput-object v0, p0, Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;->j:Ljava/util/Map;

    .line 21
    .line 22
    new-instance v0, Ljava/security/SecureRandom;

    .line 23
    .line 24
    invoke-direct {v0}, Ljava/security/SecureRandom;-><init>()V

    .line 25
    .line 26
    .line 27
    invoke-virtual {v0}, Ljava/security/SecureRandom;->nextLong()J

    .line 28
    .line 29
    .line 30
    move-result-wide v0

    .line 31
    iput-wide v0, p0, Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;->k:J

    .line 32
    .line 33
    new-instance v0, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 34
    .line 35
    const/4 v1, 0x0

    .line 36
    invoke-direct {v0, v1}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>(Z)V

    .line 37
    .line 38
    .line 39
    iput-object v0, p0, Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;->l:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 40
    .line 41
    new-instance v0, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 42
    .line 43
    invoke-direct {v0, v1}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>(Z)V

    .line 44
    .line 45
    .line 46
    iput-object v0, p0, Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;->g:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 47
    .line 48
    new-instance v0, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 49
    .line 50
    invoke-direct {v0, v1}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>(Z)V

    .line 51
    .line 52
    .line 53
    iput-object v0, p0, Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;->h:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 54
    .line 55
    new-instance v0, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 56
    .line 57
    invoke-direct {v0, v1}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>(Z)V

    .line 58
    .line 59
    .line 60
    iput-object v0, p0, Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;->i:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 61
    .line 62
    return-void
.end method

.method public static b(Llzb;Lmag;)V
    .locals 0

    .line 1
    :try_start_0
    invoke-virtual {p1}, Laavp;->j()[B

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    invoke-interface {p0, p1}, Llzb;->e([B)V
    :try_end_0
    .catch Landroid/os/RemoteException; {:try_start_0 .. :try_end_0} :catch_0

    .line 6
    .line 7
    .line 8
    :catch_0
    return-void
.end method

.method private final c(Llty;Llug;Lltx;Llyf;)V
    .locals 27

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    move-object/from16 v0, p1

    .line 4
    .line 5
    move-object/from16 v2, p2

    .line 6
    .line 7
    move-object/from16 v3, p3

    .line 8
    .line 9
    move-object/from16 v4, p4

    .line 10
    .line 11
    iget-object v6, v1, Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;->c:Landroid/content/Context;

    .line 12
    .line 13
    invoke-static {v6}, Lwcs;->bA(Ljava/lang/Object;)V

    .line 14
    .line 15
    .line 16
    iget v5, v3, Lltx;->d:I

    .line 17
    .line 18
    invoke-static {v5}, Luff;->b(I)Luff;

    .line 19
    .line 20
    .line 21
    move-result-object v12

    .line 22
    invoke-static {v12}, Lwcs;->bA(Ljava/lang/Object;)V

    .line 23
    .line 24
    .line 25
    iget-object v14, v3, Lltx;->b:Ljava/lang/String;

    .line 26
    .line 27
    iget-object v15, v3, Lltx;->c:Ljava/lang/String;

    .line 28
    .line 29
    iget-object v5, v3, Lltx;->e:Lluf;

    .line 30
    .line 31
    if-nez v5, :cond_0

    .line 32
    .line 33
    sget-object v5, Lufk;->a:Lufk;

    .line 34
    .line 35
    goto :goto_0

    .line 36
    :cond_0
    sget-object v7, Lufk;->a:Lufk;

    .line 37
    .line 38
    invoke-virtual {v7}, Laaxe;->n()Laawz;

    .line 39
    .line 40
    .line 41
    move-result-object v7

    .line 42
    invoke-virtual {v7}, Laawz;->O()V

    .line 43
    .line 44
    .line 45
    iget-object v8, v7, Laawz;->b:Laaxe;

    .line 46
    .line 47
    check-cast v8, Lufk;

    .line 48
    .line 49
    iget-boolean v9, v5, Lluf;->b:Z

    .line 50
    .line 51
    iput-boolean v9, v8, Lufk;->e:Z

    .line 52
    .line 53
    invoke-virtual {v7}, Laawz;->O()V

    .line 54
    .line 55
    .line 56
    iget-object v8, v7, Laawz;->b:Laaxe;

    .line 57
    .line 58
    check-cast v8, Lufk;

    .line 59
    .line 60
    iget-boolean v9, v5, Lluf;->c:Z

    .line 61
    .line 62
    iput-boolean v9, v8, Lufk;->f:Z

    .line 63
    .line 64
    iget-boolean v5, v5, Lluf;->a:Z

    .line 65
    .line 66
    invoke-static {v5}, Laavw;->b(Z)Laavw;

    .line 67
    .line 68
    .line 69
    move-result-object v5

    .line 70
    invoke-virtual {v7}, Laawz;->O()V

    .line 71
    .line 72
    .line 73
    iget-object v8, v7, Laawz;->b:Laaxe;

    .line 74
    .line 75
    check-cast v8, Lufk;

    .line 76
    .line 77
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 78
    .line 79
    .line 80
    iput-object v5, v8, Lufk;->g:Laavw;

    .line 81
    .line 82
    iget v5, v8, Lufk;->b:I

    .line 83
    .line 84
    or-int/lit8 v5, v5, 0x2

    .line 85
    .line 86
    iput v5, v8, Lufk;->b:I

    .line 87
    .line 88
    invoke-virtual {v7}, Laawz;->J()Laaxe;

    .line 89
    .line 90
    .line 91
    move-result-object v5

    .line 92
    check-cast v5, Lufk;

    .line 93
    .line 94
    :goto_0
    move-object v13, v5

    .line 95
    const/4 v5, 0x0

    .line 96
    new-array v7, v5, [B

    .line 97
    .line 98
    invoke-virtual {v3}, Lltx;->a()[B

    .line 99
    .line 100
    .line 101
    move-result-object v21

    .line 102
    const/4 v8, 0x1

    .line 103
    :try_start_0
    iget-object v10, v1, Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;->b:Ljava/lang/Object;

    .line 104
    .line 105
    monitor-enter v10
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_c
    .catchall {:try_start_0 .. :try_end_0} :catchall_12

    .line 106
    :try_start_1
    invoke-virtual {v6}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 107
    .line 108
    .line 109
    move-result-object v11

    .line 110
    const-string v5, "com.google.android.gms"

    .line 111
    .line 112
    invoke-virtual {v11, v5}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 113
    .line 114
    .line 115
    move-result v5

    .line 116
    if-eqz v5, :cond_1

    .line 117
    .line 118
    new-instance v5, Landroid/content/Intent;

    .line 119
    .line 120
    const-string v11, "com.google.android.gms.learning.training.background.START"

    .line 121
    .line 122
    invoke-direct {v5, v11}, Landroid/content/Intent;-><init>(Ljava/lang/String;)V

    .line 123
    .line 124
    .line 125
    invoke-virtual {v6}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 126
    .line 127
    .line 128
    move-result-object v11

    .line 129
    invoke-virtual {v5, v11}, Landroid/content/Intent;->setPackage(Ljava/lang/String;)Landroid/content/Intent;

    .line 130
    .line 131
    .line 132
    move-result-object v5

    .line 133
    goto :goto_1

    .line 134
    :cond_1
    new-instance v5, Landroid/content/Intent;

    .line 135
    .line 136
    const-string v11, "com.google.android.gms.learning.training.START"

    .line 137
    .line 138
    invoke-direct {v5, v11}, Landroid/content/Intent;-><init>(Ljava/lang/String;)V

    .line 139
    .line 140
    .line 141
    invoke-virtual {v6}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 142
    .line 143
    .line 144
    move-result-object v11

    .line 145
    invoke-virtual {v5, v11}, Landroid/content/Intent;->setPackage(Ljava/lang/String;)Landroid/content/Intent;

    .line 146
    .line 147
    .line 148
    move-result-object v5

    .line 149
    :goto_1
    new-instance v11, Lyco;

    .line 150
    .line 151
    invoke-direct {v11}, Lyco;-><init>()V

    .line 152
    .line 153
    .line 154
    new-instance v9, Llwf;

    .line 155
    .line 156
    invoke-direct {v9, v1, v11}, Llwf;-><init>(Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;Lyco;)V

    .line 157
    .line 158
    .line 159
    iput-object v9, v1, Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;->e:Landroid/content/ServiceConnection;

    .line 160
    .line 161
    invoke-static {v15}, Lwcs;->bF(Ljava/lang/String;)Ljava/lang/String;

    .line 162
    .line 163
    .line 164
    move-result-object v9

    .line 165
    invoke-static {v14, v9}, Lvki;->G(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 166
    .line 167
    .line 168
    move-result-object v9

    .line 169
    move-object/from16 v18, v5

    .line 170
    .line 171
    invoke-interface {v0, v9}, Llty;->aX(Ljava/lang/String;)Z

    .line 172
    .line 173
    .line 174
    move-result v5

    .line 175
    if-eq v8, v5, :cond_2

    .line 176
    .line 177
    move v5, v8

    .line 178
    goto :goto_2

    .line 179
    :cond_2
    const/16 v5, 0x21

    .line 180
    .line 181
    :goto_2
    invoke-interface {v0, v9}, Llty;->aV(Ljava/lang/String;)Z

    .line 182
    .line 183
    .line 184
    move-result v19

    .line 185
    if-eqz v19, :cond_3

    .line 186
    .line 187
    or-int/lit8 v5, v5, 0x10

    .line 188
    .line 189
    :cond_3
    sget v8, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 190
    .line 191
    or-int/lit8 v20, v5, 0x4

    .line 192
    .line 193
    move-object/from16 v22, v6

    .line 194
    .line 195
    const/16 v6, 0x1d

    .line 196
    .line 197
    if-lt v8, v6, :cond_4

    .line 198
    .line 199
    invoke-interface {v0, v9}, Llty;->aW(Ljava/lang/String;)Z

    .line 200
    .line 201
    .line 202
    move-result v6

    .line 203
    if-eqz v6, :cond_4

    .line 204
    .line 205
    or-int/lit16 v5, v5, 0x104

    .line 206
    .line 207
    move/from16 v20, v5

    .line 208
    .line 209
    :cond_4
    invoke-static {}, Llpw;->a()Llpw;

    .line 210
    .line 211
    .line 212
    move-result-object v5

    .line 213
    iget-object v9, v1, Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;->e:Landroid/content/ServiceConnection;

    .line 214
    .line 215
    invoke-static {v9}, Lwcs;->bA(Ljava/lang/Object;)V

    .line 216
    .line 217
    .line 218
    invoke-virtual/range {v22 .. v22}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 219
    .line 220
    .line 221
    move-result-object v6

    .line 222
    invoke-virtual {v6}, Ljava/lang/Class;->getName()Ljava/lang/String;

    .line 223
    .line 224
    .line 225
    move-result-object v6
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_f

    .line 226
    move-object v8, v11

    .line 227
    const/4 v11, 0x0

    .line 228
    move-object/from16 v26, v8

    .line 229
    .line 230
    move-object/from16 v17, v10

    .line 231
    .line 232
    move-object/from16 v23, v12

    .line 233
    .line 234
    move-object/from16 v8, v18

    .line 235
    .line 236
    move/from16 v10, v20

    .line 237
    .line 238
    move-object/from16 v25, v21

    .line 239
    .line 240
    const/4 v3, 0x1

    .line 241
    const/4 v12, 0x0

    .line 242
    move-object/from16 v21, v7

    .line 243
    .line 244
    move-object v7, v6

    .line 245
    move-object/from16 v6, v22

    .line 246
    .line 247
    :try_start_2
    invoke-virtual/range {v5 .. v11}, Llpw;->c(Landroid/content/Context;Ljava/lang/String;Landroid/content/Intent;Landroid/content/ServiceConnection;ILjava/util/concurrent/Executor;)Z

    .line 248
    .line 249
    .line 250
    move-result v5

    .line 251
    if-nez v5, :cond_5

    .line 252
    .line 253
    sget-object v0, Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;->a:Luey;

    .line 254
    .line 255
    const-string v4, "bindService returned false"

    .line 256
    .line 257
    invoke-virtual {v0, v4}, Luey;->h(Ljava/lang/String;)V

    .line 258
    .line 259
    .line 260
    sget-object v0, Lufj;->fK:Lufj;

    .line 261
    .line 262
    invoke-interface {v2, v0}, Llug;->e(Lufj;)V

    .line 263
    .line 264
    .line 265
    monitor-exit v17
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_11

    .line 266
    sget-object v0, Lufj;->fS:Lufj;

    .line 267
    .line 268
    invoke-interface {v2, v0}, Llug;->e(Lufj;)V

    .line 269
    .line 270
    .line 271
    monitor-enter v17

    .line 272
    :try_start_3
    invoke-direct {v1, v3, v12}, Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;->e(ILmai;)V

    .line 273
    .line 274
    .line 275
    monitor-exit v17

    .line 276
    return-void

    .line 277
    :goto_3
    monitor-exit v17
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 278
    throw v0

    .line 279
    :catchall_0
    move-exception v0

    .line 280
    goto :goto_3

    .line 281
    :cond_5
    :try_start_4
    monitor-exit v17
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_11

    .line 282
    :try_start_5
    invoke-interface {v0}, Llty;->F()J

    .line 283
    .line 284
    .line 285
    move-result-wide v7

    .line 286
    sget-object v5, Ljava/util/concurrent/TimeUnit;->SECONDS:Ljava/util/concurrent/TimeUnit;

    .line 287
    .line 288
    move-object/from16 v9, v26

    .line 289
    .line 290
    invoke-virtual {v9, v7, v8, v5}, Lxzq;->s(JLjava/util/concurrent/TimeUnit;)Ljava/lang/Object;

    .line 291
    .line 292
    .line 293
    move-result-object v5

    .line 294
    check-cast v5, Landroid/os/IBinder;
    :try_end_5
    .catch Ljava/lang/InterruptedException; {:try_start_5 .. :try_end_5} :catch_a
    .catch Ljava/util/concurrent/TimeoutException; {:try_start_5 .. :try_end_5} :catch_9
    .catch Ljava/util/concurrent/ExecutionException; {:try_start_5 .. :try_end_5} :catch_8
    .catch Ljava/lang/RuntimeException; {:try_start_5 .. :try_end_5} :catch_b
    .catchall {:try_start_5 .. :try_end_5} :catchall_10

    .line 295
    .line 296
    :try_start_6
    new-instance v7, Lyco;

    .line 297
    .line 298
    invoke-direct {v7}, Lyco;-><init>()V

    .line 299
    .line 300
    .line 301
    iget-object v8, v1, Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;->b:Ljava/lang/Object;

    .line 302
    .line 303
    monitor-enter v8
    :try_end_6
    .catch Ljava/lang/RuntimeException; {:try_start_6 .. :try_end_6} :catch_b
    .catchall {:try_start_6 .. :try_end_6} :catchall_10

    .line 304
    :try_start_7
    new-instance v9, Llwe;

    .line 305
    .line 306
    invoke-direct {v9, v2, v7}, Llwe;-><init>(Llug;Lyco;)V

    .line 307
    .line 308
    .line 309
    const/4 v10, 0x0

    .line 310
    invoke-interface {v5, v9, v10}, Landroid/os/IBinder;->linkToDeath(Landroid/os/IBinder$DeathRecipient;I)V

    .line 311
    .line 312
    .line 313
    new-instance v10, Lkru;

    .line 314
    .line 315
    const/16 v11, 0x12

    .line 316
    .line 317
    invoke-direct {v10, v5, v9, v11, v12}, Lkru;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V
    :try_end_7
    .catch Landroid/os/RemoteException; {:try_start_7 .. :try_end_7} :catch_6
    .catchall {:try_start_7 .. :try_end_7} :catchall_b

    .line 318
    .line 319
    .line 320
    if-nez v5, :cond_6

    .line 321
    .line 322
    move-object v9, v12

    .line 323
    goto :goto_4

    .line 324
    :cond_6
    :try_start_8
    const-string v9, "com.google.android.gms.learning.dynamite.training.IInAppTrainingController"

    .line 325
    .line 326
    invoke-interface {v5, v9}, Landroid/os/IBinder;->queryLocalInterface(Ljava/lang/String;)Landroid/os/IInterface;

    .line 327
    .line 328
    .line 329
    move-result-object v9

    .line 330
    instance-of v11, v9, Llwu;

    .line 331
    .line 332
    if-eqz v11, :cond_7

    .line 333
    .line 334
    check-cast v9, Llwu;

    .line 335
    .line 336
    goto :goto_4

    .line 337
    :cond_7
    new-instance v9, Llws;

    .line 338
    .line 339
    invoke-direct {v9, v5}, Llws;-><init>(Landroid/os/IBinder;)V

    .line 340
    .line 341
    .line 342
    :goto_4
    iput-object v9, v1, Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;->d:Llwu;

    .line 343
    .line 344
    new-instance v5, Llwg;

    .line 345
    .line 346
    invoke-direct {v5, v1, v7, v2}, Llwg;-><init>(Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;Lyco;Llug;)V

    .line 347
    .line 348
    .line 349
    iget v9, v13, Lufk;->b:I

    .line 350
    .line 351
    and-int/lit8 v9, v9, 0x2

    .line 352
    .line 353
    if-eqz v9, :cond_9

    .line 354
    .line 355
    iget-object v9, v13, Lufk;->g:Laavw;

    .line 356
    .line 357
    if-nez v9, :cond_8

    .line 358
    .line 359
    sget-object v9, Laavw;->a:Laavw;

    .line 360
    .line 361
    :cond_8
    iget-boolean v9, v9, Laavw;->b:Z

    .line 362
    .line 363
    if-eqz v9, :cond_9

    .line 364
    .line 365
    move/from16 v18, v3

    .line 366
    .line 367
    goto :goto_5

    .line 368
    :cond_9
    const/16 v18, 0x0

    .line 369
    .line 370
    :goto_5
    iget-object v9, v1, Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;->l:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 371
    .line 372
    invoke-virtual {v9}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 373
    .line 374
    .line 375
    move-result v9

    .line 376
    if-eqz v9, :cond_a

    .line 377
    .line 378
    const/4 v9, 0x0

    .line 379
    new-array v4, v9, [B

    .line 380
    .line 381
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 382
    .line 383
    .line 384
    move-result-object v5

    .line 385
    new-instance v6, Lwrl;

    .line 386
    .line 387
    invoke-direct {v6, v4, v5}, Lwrl;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 388
    .line 389
    .line 390
    invoke-virtual {v7, v6}, Lyco;->n(Ljava/lang/Object;)Z
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_9

    .line 391
    .line 392
    .line 393
    goto :goto_6

    .line 394
    :cond_a
    const-string v16, ""

    .line 395
    .line 396
    if-nez v4, :cond_b

    .line 397
    .line 398
    :try_start_9
    iget-object v4, v1, Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;->d:Llwu;

    .line 399
    .line 400
    invoke-static {v4}, Lwcs;->bA(Ljava/lang/Object;)V

    .line 401
    .line 402
    .line 403
    invoke-virtual/range {v23 .. v23}, Luff;->a()I

    .line 404
    .line 405
    .line 406
    move-result v17

    .line 407
    iget-boolean v6, v13, Lufk;->e:Z

    .line 408
    .line 409
    iget-boolean v9, v13, Lufk;->f:Z

    .line 410
    .line 411
    move-object v13, v4

    .line 412
    iget-wide v3, v1, Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;->k:J

    .line 413
    .line 414
    move-wide/from16 v23, v3

    .line 415
    .line 416
    move-object/from16 v22, v5

    .line 417
    .line 418
    move/from16 v19, v6

    .line 419
    .line 420
    move/from16 v20, v9

    .line 421
    .line 422
    invoke-interface/range {v13 .. v25}, Llwu;->f(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;IZZZ[BLlwx;J[B)V

    .line 423
    .line 424
    .line 425
    goto :goto_6

    .line 426
    :cond_b
    move-object/from16 v18, v5

    .line 427
    .line 428
    new-instance v3, Lcom/google/android/gms/learning/dynamite/proxy/InAppExampleStoreProxyImpl;

    .line 429
    .line 430
    invoke-direct {v3}, Lcom/google/android/gms/learning/dynamite/proxy/InAppExampleStoreProxyImpl;-><init>()V

    .line 431
    .line 432
    .line 433
    new-instance v5, Llro;

    .line 434
    .line 435
    invoke-direct {v5, v6}, Llro;-><init>(Ljava/lang/Object;)V

    .line 436
    .line 437
    .line 438
    invoke-virtual {v3, v5, v4}, Lcom/google/android/gms/learning/dynamite/proxy/InAppExampleStoreProxyImpl;->init(Llrp;Llyf;)V

    .line 439
    .line 440
    .line 441
    invoke-virtual {v3}, Lcom/google/android/gms/learning/dynamite/proxy/InAppExampleStoreProxyImpl;->disableInternalBrellaSql()V

    .line 442
    .line 443
    .line 444
    iget-object v13, v1, Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;->d:Llwu;

    .line 445
    .line 446
    invoke-static {v13}, Lwcs;->bA(Ljava/lang/Object;)V

    .line 447
    .line 448
    .line 449
    invoke-virtual/range {v23 .. v23}, Luff;->a()I

    .line 450
    .line 451
    .line 452
    move-result v17

    .line 453
    iget-wide v4, v1, Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;->k:J

    .line 454
    .line 455
    invoke-virtual {v3}, Lcom/google/android/gms/learning/dynamite/proxy/InAppExampleStoreProxyImpl;->getBinder()Llvw;

    .line 456
    .line 457
    .line 458
    move-result-object v22

    .line 459
    move-wide/from16 v19, v4

    .line 460
    .line 461
    move-object/from16 v21, v25

    .line 462
    .line 463
    invoke-interface/range {v13 .. v22}, Llwu;->h(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;ILlwx;J[BLlvw;)V
    :try_end_9
    .catch Landroid/os/RemoteException; {:try_start_9 .. :try_end_9} :catch_5
    .catchall {:try_start_9 .. :try_end_9} :catchall_9

    .line 464
    .line 465
    .line 466
    :goto_6
    :try_start_a
    monitor-exit v8
    :try_end_a
    .catchall {:try_start_a .. :try_end_a} :catchall_9

    .line 467
    :try_start_b
    const-string v3, ""

    .line 468
    .line 469
    iget-object v4, v1, Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;->c:Landroid/content/Context;

    .line 470
    .line 471
    if-eqz v4, :cond_c

    .line 472
    .line 473
    invoke-virtual {v4}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 474
    .line 475
    .line 476
    move-result-object v3

    .line 477
    move-object/from16 v4, p3

    .line 478
    .line 479
    iget-object v5, v4, Lltx;->b:Ljava/lang/String;

    .line 480
    .line 481
    new-instance v6, Ljava/lang/StringBuilder;

    .line 482
    .line 483
    invoke-direct {v6}, Ljava/lang/StringBuilder;-><init>()V

    .line 484
    .line 485
    .line 486
    invoke-virtual {v6, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 487
    .line 488
    .line 489
    const/16 v3, 0x2f

    .line 490
    .line 491
    invoke-virtual {v6, v3}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 492
    .line 493
    .line 494
    invoke-virtual {v6, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 495
    .line 496
    .line 497
    invoke-virtual {v6}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 498
    .line 499
    .line 500
    move-result-object v3

    .line 501
    iget-object v4, v4, Lltx;->c:Ljava/lang/String;

    .line 502
    .line 503
    invoke-static {v3, v4}, Lvki;->G(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 504
    .line 505
    .line 506
    move-result-object v3

    .line 507
    :cond_c
    invoke-interface {v0, v3}, Llty;->G(Ljava/lang/String;)J

    .line 508
    .line 509
    .line 510
    move-result-wide v3

    .line 511
    sget-object v0, Ljava/util/concurrent/TimeUnit;->SECONDS:Ljava/util/concurrent/TimeUnit;

    .line 512
    .line 513
    invoke-virtual {v7, v3, v4, v0}, Lxzq;->s(JLjava/util/concurrent/TimeUnit;)Ljava/lang/Object;

    .line 514
    .line 515
    .line 516
    move-result-object v0

    .line 517
    check-cast v0, Lwrl;

    .line 518
    .line 519
    iget-object v3, v0, Lwrl;->a:Ljava/lang/Object;

    .line 520
    .line 521
    check-cast v3, [B

    .line 522
    .line 523
    iget-object v0, v0, Lwrl;->b:Ljava/lang/Object;

    .line 524
    .line 525
    check-cast v0, Ljava/lang/Integer;

    .line 526
    .line 527
    invoke-virtual {v0}, Ljava/lang/Integer;->intValue()I

    .line 528
    .line 529
    .line 530
    move-result v0
    :try_end_b
    .catch Ljava/lang/InterruptedException; {:try_start_b .. :try_end_b} :catch_3
    .catch Ljava/util/concurrent/TimeoutException; {:try_start_b .. :try_end_b} :catch_2
    .catch Ljava/util/concurrent/ExecutionException; {:try_start_b .. :try_end_b} :catch_1
    .catch Ljava/lang/RuntimeException; {:try_start_b .. :try_end_b} :catch_4
    .catchall {:try_start_b .. :try_end_b} :catchall_7

    .line 531
    :try_start_c
    iget-object v4, v1, Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;->b:Ljava/lang/Object;

    .line 532
    .line 533
    monitor-enter v4
    :try_end_c
    .catch Ljava/lang/RuntimeException; {:try_start_c .. :try_end_c} :catch_4
    .catchall {:try_start_c .. :try_end_c} :catchall_7

    .line 534
    :try_start_d
    iput-object v12, v1, Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;->d:Llwu;

    .line 535
    .line 536
    if-nez v3, :cond_d

    .line 537
    .line 538
    sget-object v0, Lufj;->fT:Lufj;

    .line 539
    .line 540
    invoke-interface {v2, v0}, Llug;->e(Lufj;)V

    .line 541
    .line 542
    .line 543
    monitor-exit v4
    :try_end_d
    .catchall {:try_start_d .. :try_end_d} :catchall_4

    .line 544
    sget-object v0, Lufj;->fS:Lufj;

    .line 545
    .line 546
    invoke-interface {v2, v0}, Llug;->e(Lufj;)V

    .line 547
    .line 548
    .line 549
    invoke-interface {v10}, Ljava/lang/Runnable;->run()V

    .line 550
    .line 551
    .line 552
    monitor-enter v4

    .line 553
    const/4 v11, 0x1

    .line 554
    :try_start_e
    invoke-direct {v1, v11, v12}, Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;->e(ILmai;)V

    .line 555
    .line 556
    .line 557
    monitor-exit v4

    .line 558
    return-void

    .line 559
    :goto_7
    monitor-exit v4
    :try_end_e
    .catchall {:try_start_e .. :try_end_e} :catchall_1

    .line 560
    throw v0

    .line 561
    :catchall_1
    move-exception v0

    .line 562
    goto :goto_7

    .line 563
    :cond_d
    :try_start_f
    invoke-static {}, Laawt;->a()Laawt;

    .line 564
    .line 565
    .line 566
    move-result-object v5

    .line 567
    sget-object v6, Lzrn;->a:Lzrn;

    .line 568
    .line 569
    invoke-static {v6, v3, v5}, Laaxe;->x(Laaxe;[BLaawt;)Laaxe;

    .line 570
    .line 571
    .line 572
    move-result-object v3

    .line 573
    check-cast v3, Lzrn;
    :try_end_f
    .catch Laaya; {:try_start_f .. :try_end_f} :catch_0
    .catchall {:try_start_f .. :try_end_f} :catchall_4

    .line 574
    .line 575
    :try_start_10
    sget-object v5, Lmai;->a:Lmai;

    .line 576
    .line 577
    invoke-virtual {v5}, Laaxe;->n()Laawz;

    .line 578
    .line 579
    .line 580
    move-result-object v5

    .line 581
    iget-wide v6, v3, Lzrn;->c:J

    .line 582
    .line 583
    invoke-static {v6, v7}, Labai;->b(J)Laawq;

    .line 584
    .line 585
    .line 586
    move-result-object v3

    .line 587
    invoke-virtual {v5}, Laawz;->O()V

    .line 588
    .line 589
    .line 590
    iget-object v6, v5, Laawz;->b:Laaxe;

    .line 591
    .line 592
    check-cast v6, Lmai;

    .line 593
    .line 594
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 595
    .line 596
    .line 597
    iput-object v3, v6, Lmai;->c:Laawq;

    .line 598
    .line 599
    iget v3, v6, Lmai;->b:I

    .line 600
    .line 601
    const/4 v11, 0x1

    .line 602
    or-int/2addr v3, v11

    .line 603
    iput v3, v6, Lmai;->b:I

    .line 604
    .line 605
    invoke-virtual {v5}, Laawz;->J()Laaxe;

    .line 606
    .line 607
    .line 608
    move-result-object v3

    .line 609
    check-cast v3, Lmai;

    .line 610
    .line 611
    invoke-direct {v1, v0, v3}, Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;->e(ILmai;)V

    .line 612
    .line 613
    .line 614
    sget-object v0, Lufj;->fQ:Lufj;

    .line 615
    .line 616
    invoke-interface {v2, v0}, Llug;->e(Lufj;)V

    .line 617
    .line 618
    .line 619
    monitor-exit v4
    :try_end_10
    .catchall {:try_start_10 .. :try_end_10} :catchall_4

    .line 620
    sget-object v0, Lufj;->fS:Lufj;

    .line 621
    .line 622
    invoke-interface {v2, v0}, Llug;->e(Lufj;)V

    .line 623
    .line 624
    .line 625
    invoke-interface {v10}, Ljava/lang/Runnable;->run()V

    .line 626
    .line 627
    .line 628
    iget-object v3, v1, Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;->b:Ljava/lang/Object;

    .line 629
    .line 630
    monitor-enter v3

    .line 631
    const/4 v11, 0x1

    .line 632
    :try_start_11
    invoke-direct {v1, v11, v12}, Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;->e(ILmai;)V

    .line 633
    .line 634
    .line 635
    monitor-exit v3

    .line 636
    return-void

    .line 637
    :goto_8
    monitor-exit v3
    :try_end_11
    .catchall {:try_start_11 .. :try_end_11} :catchall_2

    .line 638
    throw v0

    .line 639
    :catchall_2
    move-exception v0

    .line 640
    goto :goto_8

    .line 641
    :catch_0
    move-exception v0

    .line 642
    :try_start_12
    sget-object v3, Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;->a:Luey;

    .line 643
    .line 644
    const-string v5, "Could not parse TaskRetry result proto"

    .line 645
    .line 646
    invoke-virtual {v3, v0, v5}, Luey;->f(Ljava/lang/Throwable;Ljava/lang/String;)V

    .line 647
    .line 648
    .line 649
    sget-object v0, Lufj;->fU:Lufj;

    .line 650
    .line 651
    invoke-interface {v2, v0}, Llug;->e(Lufj;)V

    .line 652
    .line 653
    .line 654
    monitor-exit v4
    :try_end_12
    .catchall {:try_start_12 .. :try_end_12} :catchall_4

    .line 655
    sget-object v0, Lufj;->fS:Lufj;

    .line 656
    .line 657
    invoke-interface {v2, v0}, Llug;->e(Lufj;)V

    .line 658
    .line 659
    .line 660
    invoke-interface {v10}, Ljava/lang/Runnable;->run()V

    .line 661
    .line 662
    .line 663
    iget-object v3, v1, Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;->b:Ljava/lang/Object;

    .line 664
    .line 665
    monitor-enter v3

    .line 666
    const/4 v11, 0x1

    .line 667
    :try_start_13
    invoke-direct {v1, v11, v12}, Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;->e(ILmai;)V

    .line 668
    .line 669
    .line 670
    monitor-exit v3

    .line 671
    return-void

    .line 672
    :goto_9
    monitor-exit v3
    :try_end_13
    .catchall {:try_start_13 .. :try_end_13} :catchall_3

    .line 673
    throw v0

    .line 674
    :catchall_3
    move-exception v0

    .line 675
    goto :goto_9

    .line 676
    :goto_a
    :try_start_14
    monitor-exit v4
    :try_end_14
    .catchall {:try_start_14 .. :try_end_14} :catchall_4

    .line 677
    :try_start_15
    throw v0

    .line 678
    :catchall_4
    move-exception v0

    .line 679
    goto :goto_a

    .line 680
    :catch_1
    move-exception v0

    .line 681
    new-instance v3, Lycx;

    .line 682
    .line 683
    invoke-direct {v3, v0}, Lycx;-><init>(Ljava/lang/Throwable;)V

    .line 684
    .line 685
    .line 686
    throw v3

    .line 687
    :catch_2
    move-exception v0

    .line 688
    sget-object v3, Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;->a:Luey;

    .line 689
    .line 690
    const-string v4, "Timed out while waiting for result callback"

    .line 691
    .line 692
    invoke-virtual {v3, v0, v4}, Luey;->j(Ljava/lang/Throwable;Ljava/lang/String;)V

    .line 693
    .line 694
    .line 695
    sget-object v0, Lufj;->fP:Lufj;

    .line 696
    .line 697
    invoke-interface {v2, v0}, Llug;->e(Lufj;)V
    :try_end_15
    .catch Ljava/lang/RuntimeException; {:try_start_15 .. :try_end_15} :catch_4
    .catchall {:try_start_15 .. :try_end_15} :catchall_7

    .line 698
    .line 699
    .line 700
    sget-object v0, Lufj;->fS:Lufj;

    .line 701
    .line 702
    invoke-interface {v2, v0}, Llug;->e(Lufj;)V

    .line 703
    .line 704
    .line 705
    invoke-interface {v10}, Ljava/lang/Runnable;->run()V

    .line 706
    .line 707
    .line 708
    iget-object v3, v1, Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;->b:Ljava/lang/Object;

    .line 709
    .line 710
    monitor-enter v3

    .line 711
    const/4 v11, 0x1

    .line 712
    :try_start_16
    invoke-direct {v1, v11, v12}, Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;->e(ILmai;)V

    .line 713
    .line 714
    .line 715
    monitor-exit v3

    .line 716
    return-void

    .line 717
    :goto_b
    monitor-exit v3
    :try_end_16
    .catchall {:try_start_16 .. :try_end_16} :catchall_5

    .line 718
    throw v0

    .line 719
    :catchall_5
    move-exception v0

    .line 720
    goto :goto_b

    .line 721
    :catch_3
    move-exception v0

    .line 722
    :try_start_17
    sget-object v3, Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;->a:Luey;

    .line 723
    .line 724
    const-string v4, "Interrupted while waiting for result callback"

    .line 725
    .line 726
    invoke-virtual {v3, v0, v4}, Luey;->j(Ljava/lang/Throwable;Ljava/lang/String;)V

    .line 727
    .line 728
    .line 729
    sget-object v0, Lufj;->fO:Lufj;

    .line 730
    .line 731
    invoke-interface {v2, v0}, Llug;->e(Lufj;)V
    :try_end_17
    .catch Ljava/lang/RuntimeException; {:try_start_17 .. :try_end_17} :catch_4
    .catchall {:try_start_17 .. :try_end_17} :catchall_7

    .line 732
    .line 733
    .line 734
    sget-object v0, Lufj;->fS:Lufj;

    .line 735
    .line 736
    invoke-interface {v2, v0}, Llug;->e(Lufj;)V

    .line 737
    .line 738
    .line 739
    invoke-interface {v10}, Ljava/lang/Runnable;->run()V

    .line 740
    .line 741
    .line 742
    iget-object v3, v1, Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;->b:Ljava/lang/Object;

    .line 743
    .line 744
    monitor-enter v3

    .line 745
    const/4 v11, 0x1

    .line 746
    :try_start_18
    invoke-direct {v1, v11, v12}, Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;->e(ILmai;)V

    .line 747
    .line 748
    .line 749
    monitor-exit v3

    .line 750
    return-void

    .line 751
    :goto_c
    monitor-exit v3
    :try_end_18
    .catchall {:try_start_18 .. :try_end_18} :catchall_6

    .line 752
    throw v0

    .line 753
    :catchall_6
    move-exception v0

    .line 754
    goto :goto_c

    .line 755
    :catchall_7
    move-exception v0

    .line 756
    move-object v9, v10

    .line 757
    goto/16 :goto_17

    .line 758
    .line 759
    :catch_4
    move-exception v0

    .line 760
    move-object v9, v10

    .line 761
    goto/16 :goto_16

    .line 762
    .line 763
    :catch_5
    move-exception v0

    .line 764
    :try_start_19
    sget-object v3, Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;->a:Luey;

    .line 765
    .line 766
    const-string v4, "Failed to call runTraining, process probably already died"

    .line 767
    .line 768
    invoke-virtual {v3, v0, v4}, Luey;->j(Ljava/lang/Throwable;Ljava/lang/String;)V

    .line 769
    .line 770
    .line 771
    sget-object v0, Lufj;->fN:Lufj;

    .line 772
    .line 773
    invoke-interface {v2, v0}, Llug;->e(Lufj;)V

    .line 774
    .line 775
    .line 776
    monitor-exit v8
    :try_end_19
    .catchall {:try_start_19 .. :try_end_19} :catchall_9

    .line 777
    sget-object v0, Lufj;->fS:Lufj;

    .line 778
    .line 779
    invoke-interface {v2, v0}, Llug;->e(Lufj;)V

    .line 780
    .line 781
    .line 782
    invoke-interface {v10}, Ljava/lang/Runnable;->run()V

    .line 783
    .line 784
    .line 785
    iget-object v3, v1, Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;->b:Ljava/lang/Object;

    .line 786
    .line 787
    monitor-enter v3

    .line 788
    const/4 v11, 0x1

    .line 789
    :try_start_1a
    invoke-direct {v1, v11, v12}, Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;->e(ILmai;)V

    .line 790
    .line 791
    .line 792
    monitor-exit v3

    .line 793
    goto :goto_11

    .line 794
    :goto_d
    monitor-exit v3
    :try_end_1a
    .catchall {:try_start_1a .. :try_end_1a} :catchall_8

    .line 795
    throw v0

    .line 796
    :catchall_8
    move-exception v0

    .line 797
    goto :goto_d

    .line 798
    :catchall_9
    move-exception v0

    .line 799
    move-object v9, v10

    .line 800
    goto :goto_f

    .line 801
    :catch_6
    move-exception v0

    .line 802
    :try_start_1b
    sget-object v3, Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;->a:Luey;

    .line 803
    .line 804
    const-string v4, "Could not link to death, process probably already died"

    .line 805
    .line 806
    invoke-virtual {v3, v0, v4}, Luey;->j(Ljava/lang/Throwable;Ljava/lang/String;)V

    .line 807
    .line 808
    .line 809
    sget-object v0, Lufj;->fN:Lufj;

    .line 810
    .line 811
    invoke-interface {v2, v0}, Llug;->e(Lufj;)V

    .line 812
    .line 813
    .line 814
    monitor-exit v8
    :try_end_1b
    .catchall {:try_start_1b .. :try_end_1b} :catchall_b

    .line 815
    sget-object v0, Lufj;->fS:Lufj;

    .line 816
    .line 817
    invoke-interface {v2, v0}, Llug;->e(Lufj;)V

    .line 818
    .line 819
    .line 820
    iget-object v3, v1, Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;->b:Ljava/lang/Object;

    .line 821
    .line 822
    monitor-enter v3

    .line 823
    const/4 v11, 0x1

    .line 824
    :try_start_1c
    invoke-direct {v1, v11, v12}, Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;->e(ILmai;)V

    .line 825
    .line 826
    .line 827
    monitor-exit v3

    .line 828
    goto :goto_11

    .line 829
    :goto_e
    monitor-exit v3
    :try_end_1c
    .catchall {:try_start_1c .. :try_end_1c} :catchall_a

    .line 830
    throw v0

    .line 831
    :catchall_a
    move-exception v0

    .line 832
    goto :goto_e

    .line 833
    :catchall_b
    move-exception v0

    .line 834
    move-object v9, v12

    .line 835
    :goto_f
    :try_start_1d
    monitor-exit v8
    :try_end_1d
    .catchall {:try_start_1d .. :try_end_1d} :catchall_c

    .line 836
    :try_start_1e
    throw v0
    :try_end_1e
    .catch Ljava/lang/RuntimeException; {:try_start_1e .. :try_end_1e} :catch_7
    .catchall {:try_start_1e .. :try_end_1e} :catchall_13

    .line 837
    :catch_7
    move-exception v0

    .line 838
    goto :goto_16

    .line 839
    :catchall_c
    move-exception v0

    .line 840
    goto :goto_f

    .line 841
    :catch_8
    move-exception v0

    .line 842
    :try_start_1f
    new-instance v3, Lycx;

    .line 843
    .line 844
    invoke-direct {v3, v0}, Lycx;-><init>(Ljava/lang/Throwable;)V

    .line 845
    .line 846
    .line 847
    throw v3

    .line 848
    :catch_9
    move-exception v0

    .line 849
    sget-object v3, Lufj;->fM:Lufj;

    .line 850
    .line 851
    invoke-interface {v2, v3}, Llug;->e(Lufj;)V

    .line 852
    .line 853
    .line 854
    sget-object v3, Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;->a:Luey;

    .line 855
    .line 856
    const-string v4, "Timed out while waiting for service connection"

    .line 857
    .line 858
    invoke-virtual {v3, v0, v4}, Luey;->j(Ljava/lang/Throwable;Ljava/lang/String;)V
    :try_end_1f
    .catch Ljava/lang/RuntimeException; {:try_start_1f .. :try_end_1f} :catch_b
    .catchall {:try_start_1f .. :try_end_1f} :catchall_10

    .line 859
    .line 860
    .line 861
    sget-object v0, Lufj;->fS:Lufj;

    .line 862
    .line 863
    invoke-interface {v2, v0}, Llug;->e(Lufj;)V

    .line 864
    .line 865
    .line 866
    iget-object v3, v1, Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;->b:Ljava/lang/Object;

    .line 867
    .line 868
    monitor-enter v3

    .line 869
    const/4 v11, 0x1

    .line 870
    :try_start_20
    invoke-direct {v1, v11, v12}, Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;->e(ILmai;)V

    .line 871
    .line 872
    .line 873
    monitor-exit v3

    .line 874
    goto :goto_11

    .line 875
    :goto_10
    monitor-exit v3
    :try_end_20
    .catchall {:try_start_20 .. :try_end_20} :catchall_d

    .line 876
    throw v0

    .line 877
    :catchall_d
    move-exception v0

    .line 878
    goto :goto_10

    .line 879
    :catch_a
    move-exception v0

    .line 880
    :try_start_21
    sget-object v3, Lufj;->fL:Lufj;

    .line 881
    .line 882
    invoke-interface {v2, v3}, Llug;->e(Lufj;)V

    .line 883
    .line 884
    .line 885
    sget-object v3, Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;->a:Luey;

    .line 886
    .line 887
    const-string v4, "Interrupted while waiting for service connection"

    .line 888
    .line 889
    invoke-virtual {v3, v0, v4}, Luey;->j(Ljava/lang/Throwable;Ljava/lang/String;)V
    :try_end_21
    .catch Ljava/lang/RuntimeException; {:try_start_21 .. :try_end_21} :catch_b
    .catchall {:try_start_21 .. :try_end_21} :catchall_10

    .line 890
    .line 891
    .line 892
    sget-object v0, Lufj;->fS:Lufj;

    .line 893
    .line 894
    invoke-interface {v2, v0}, Llug;->e(Lufj;)V

    .line 895
    .line 896
    .line 897
    iget-object v3, v1, Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;->b:Ljava/lang/Object;

    .line 898
    .line 899
    monitor-enter v3

    .line 900
    const/4 v11, 0x1

    .line 901
    :try_start_22
    invoke-direct {v1, v11, v12}, Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;->e(ILmai;)V

    .line 902
    .line 903
    .line 904
    monitor-exit v3

    .line 905
    :goto_11
    return-void

    .line 906
    :goto_12
    monitor-exit v3
    :try_end_22
    .catchall {:try_start_22 .. :try_end_22} :catchall_e

    .line 907
    throw v0

    .line 908
    :catchall_e
    move-exception v0

    .line 909
    goto :goto_12

    .line 910
    :catchall_f
    move-exception v0

    .line 911
    move-object/from16 v17, v10

    .line 912
    .line 913
    const/4 v12, 0x0

    .line 914
    :goto_13
    :try_start_23
    monitor-exit v17
    :try_end_23
    .catchall {:try_start_23 .. :try_end_23} :catchall_11

    .line 915
    :try_start_24
    throw v0
    :try_end_24
    .catch Ljava/lang/RuntimeException; {:try_start_24 .. :try_end_24} :catch_b
    .catchall {:try_start_24 .. :try_end_24} :catchall_10

    .line 916
    :catchall_10
    move-exception v0

    .line 917
    goto :goto_14

    .line 918
    :catch_b
    move-exception v0

    .line 919
    goto :goto_15

    .line 920
    :catchall_11
    move-exception v0

    .line 921
    goto :goto_13

    .line 922
    :catchall_12
    move-exception v0

    .line 923
    const/4 v12, 0x0

    .line 924
    :goto_14
    move-object v9, v12

    .line 925
    goto :goto_17

    .line 926
    :catch_c
    move-exception v0

    .line 927
    const/4 v12, 0x0

    .line 928
    :goto_15
    move-object v9, v12

    .line 929
    :goto_16
    :try_start_25
    sget-object v3, Lufj;->fR:Lufj;

    .line 930
    .line 931
    invoke-interface {v2, v3}, Llug;->e(Lufj;)V

    .line 932
    .line 933
    .line 934
    throw v0
    :try_end_25
    .catchall {:try_start_25 .. :try_end_25} :catchall_13

    .line 935
    :catchall_13
    move-exception v0

    .line 936
    :goto_17
    sget-object v3, Lufj;->fS:Lufj;

    .line 937
    .line 938
    invoke-interface {v2, v3}, Llug;->e(Lufj;)V

    .line 939
    .line 940
    .line 941
    if-eqz v9, :cond_e

    .line 942
    .line 943
    invoke-interface {v9}, Ljava/lang/Runnable;->run()V

    .line 944
    .line 945
    .line 946
    :cond_e
    iget-object v2, v1, Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;->b:Ljava/lang/Object;

    .line 947
    .line 948
    monitor-enter v2

    .line 949
    const/4 v11, 0x1

    .line 950
    :try_start_26
    invoke-direct {v1, v11, v12}, Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;->e(ILmai;)V

    .line 951
    .line 952
    .line 953
    monitor-exit v2
    :try_end_26
    .catchall {:try_start_26 .. :try_end_26} :catchall_14

    .line 954
    throw v0

    .line 955
    :goto_18
    :try_start_27
    monitor-exit v2
    :try_end_27
    .catchall {:try_start_27 .. :try_end_27} :catchall_14

    .line 956
    throw v0

    .line 957
    :catchall_14
    move-exception v0

    .line 958
    goto :goto_18
.end method

.method private final d(Llrp;Llrp;Lltx;Llli;Llzb;Llyf;)V
    .locals 7

    .line 1
    invoke-static {p1}, Llro;->b(Llrp;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    check-cast p1, Landroid/content/Context;

    .line 6
    .line 7
    iput-object p1, p0, Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;->c:Landroid/content/Context;

    .line 8
    .line 9
    iget-object p1, p0, Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;->b:Ljava/lang/Object;

    .line 10
    .line 11
    monitor-enter p1

    .line 12
    :try_start_0
    iput-object p5, p0, Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;->f:Llzb;

    .line 13
    .line 14
    monitor-exit p1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_2

    .line 15
    invoke-static {p2}, Llro;->b(Llrp;)Ljava/lang/Object;

    .line 16
    .line 17
    .line 18
    move-result-object p1

    .line 19
    check-cast p1, Ljava/util/concurrent/ExecutorService;

    .line 20
    .line 21
    invoke-static {p1}, Lxku;->Z(Ljava/util/concurrent/ExecutorService;)Lyce;

    .line 22
    .line 23
    .line 24
    move-result-object p1

    .line 25
    invoke-static {}, Lluz;->a()V

    .line 26
    .line 27
    .line 28
    iget-object p2, p0, Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;->c:Landroid/content/Context;

    .line 29
    .line 30
    invoke-static {p2}, Lwcs;->bA(Ljava/lang/Object;)V

    .line 31
    .line 32
    .line 33
    invoke-static {p2}, Luer;->b(Landroid/content/Context;)Luer;

    .line 34
    .line 35
    .line 36
    move-result-object p2

    .line 37
    :try_start_1
    const-class p5, Llty;

    .line 38
    .line 39
    invoke-virtual {p2, p5}, Luer;->c(Ljava/lang/Class;)Ljava/lang/Object;

    .line 40
    .line 41
    .line 42
    move-result-object p5

    .line 43
    move-object v2, p5

    .line 44
    check-cast v2, Llty;

    .line 45
    .line 46
    new-instance v3, Llul;

    .line 47
    .line 48
    const-class p5, Llug;

    .line 49
    .line 50
    invoke-virtual {p2, p5}, Luer;->c(Ljava/lang/Class;)Ljava/lang/Object;

    .line 51
    .line 52
    .line 53
    move-result-object p5

    .line 54
    check-cast p5, Llug;

    .line 55
    .line 56
    iget-wide v0, p0, Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;->k:J

    .line 57
    .line 58
    invoke-direct {v3, v2, p5, v0, v1}, Llul;-><init>(Llty;Llug;J)V

    .line 59
    .line 60
    .line 61
    sget-object p5, Lufj;->fH:Lufj;

    .line 62
    .line 63
    const/4 v0, 0x0

    .line 64
    invoke-virtual {v3, p5, v0}, Llul;->g(Lufj;Ljava/lang/String;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 65
    .line 66
    .line 67
    const/4 p5, 0x1

    .line 68
    const/4 v1, 0x0

    .line 69
    if-eqz p6, :cond_0

    .line 70
    .line 71
    :try_start_2
    invoke-interface {v2}, Llty;->ap()Z

    .line 72
    .line 73
    .line 74
    move-result v4

    .line 75
    if-nez v4, :cond_0

    .line 76
    .line 77
    move v1, p5

    .line 78
    :cond_0
    invoke-interface {v2}, Llty;->ah()Z

    .line 79
    .line 80
    .line 81
    move-result v4

    .line 82
    if-eqz v4, :cond_4

    .line 83
    .line 84
    if-nez v1, :cond_4

    .line 85
    .line 86
    iget-object v1, p3, Lltx;->b:Ljava/lang/String;

    .line 87
    .line 88
    invoke-static {v1}, Lwcs;->bG(Ljava/lang/String;)Z

    .line 89
    .line 90
    .line 91
    move-result v4

    .line 92
    if-nez v4, :cond_3

    .line 93
    .line 94
    iget-object v4, p3, Lltx;->c:Ljava/lang/String;

    .line 95
    .line 96
    invoke-static {v4}, Lwcs;->bG(Ljava/lang/String;)Z

    .line 97
    .line 98
    .line 99
    move-result v5

    .line 100
    if-nez v5, :cond_3

    .line 101
    .line 102
    sget-object v5, Lcom/google/android/gms/common/api/Status;->a:Lcom/google/android/gms/common/api/Status;

    .line 103
    .line 104
    invoke-interface {p4, v5}, Llli;->b(Lcom/google/android/gms/common/api/Status;)V
    :try_end_2
    .catch Landroid/os/RemoteException; {:try_start_2 .. :try_end_2} :catch_0
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 105
    .line 106
    .line 107
    :try_start_3
    iget-object p4, p0, Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;->c:Landroid/content/Context;

    .line 108
    .line 109
    if-eqz p4, :cond_1

    .line 110
    .line 111
    invoke-virtual {p4}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 112
    .line 113
    .line 114
    move-result-object p4

    .line 115
    new-instance v5, Ljava/lang/StringBuilder;

    .line 116
    .line 117
    invoke-direct {v5}, Ljava/lang/StringBuilder;-><init>()V

    .line 118
    .line 119
    .line 120
    invoke-virtual {v5, p4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 121
    .line 122
    .line 123
    const/16 p4, 0x2f

    .line 124
    .line 125
    invoke-virtual {v5, p4}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 126
    .line 127
    .line 128
    invoke-virtual {v5, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 129
    .line 130
    .line 131
    invoke-virtual {v5}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 132
    .line 133
    .line 134
    move-result-object p4

    .line 135
    invoke-static {p4, v4}, Lvki;->G(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 136
    .line 137
    .line 138
    move-result-object p4

    .line 139
    iget-object v1, p0, Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;->g:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 140
    .line 141
    invoke-interface {v2, p4}, Llty;->aR(Ljava/lang/String;)Z

    .line 142
    .line 143
    .line 144
    move-result p4

    .line 145
    invoke-virtual {v1, p4}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 146
    .line 147
    .line 148
    :cond_1
    iget-object p4, p0, Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;->h:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 149
    .line 150
    invoke-interface {v2}, Llty;->aY()Z

    .line 151
    .line 152
    .line 153
    move-result v1

    .line 154
    invoke-virtual {p4, v1}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 155
    .line 156
    .line 157
    invoke-interface {v2}, Llty;->ap()Z

    .line 158
    .line 159
    .line 160
    move-result p4

    .line 161
    if-eqz p4, :cond_2

    .line 162
    .line 163
    if-eqz p6, :cond_2

    .line 164
    .line 165
    sget-object p4, Lufj;->fV:Lufj;

    .line 166
    .line 167
    invoke-virtual {v3, p4, v0}, Llul;->g(Lufj;Ljava/lang/String;)V

    .line 168
    .line 169
    .line 170
    iget-object p4, p0, Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;->i:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 171
    .line 172
    invoke-virtual {p4, p5}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 173
    .line 174
    .line 175
    :cond_2
    new-instance v0, Llwd;

    .line 176
    .line 177
    const/4 v6, 0x0

    .line 178
    move-object v1, p0

    .line 179
    move-object v4, p3

    .line 180
    move-object v5, p6

    .line 181
    invoke-direct/range {v0 .. v6}, Llwd;-><init>(Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;Llty;Llug;Lltx;Llyf;I)V

    .line 182
    .line 183
    .line 184
    invoke-interface {p1, v0}, Lyce;->execute(Ljava/lang/Runnable;)V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 185
    .line 186
    .line 187
    goto :goto_0

    .line 188
    :cond_3
    :try_start_4
    new-instance p0, Lcom/google/android/gms/common/api/Status;

    .line 189
    .line 190
    const-string p1, "Invalid BrellaInvocationOptions"

    .line 191
    .line 192
    const/16 p3, 0xa

    .line 193
    .line 194
    invoke-direct {p0, p3, p1, v0, v0}, Lcom/google/android/gms/common/api/Status;-><init>(ILjava/lang/String;Landroid/app/PendingIntent;Llhx;)V

    .line 195
    .line 196
    .line 197
    invoke-interface {p4, p0}, Llli;->b(Lcom/google/android/gms/common/api/Status;)V

    .line 198
    .line 199
    .line 200
    goto :goto_0

    .line 201
    :cond_4
    sget-object p0, Lcom/google/android/gms/common/api/Status;->e:Lcom/google/android/gms/common/api/Status;

    .line 202
    .line 203
    invoke-interface {p4, p0}, Llli;->b(Lcom/google/android/gms/common/api/Status;)V
    :try_end_4
    .catch Landroid/os/RemoteException; {:try_start_4 .. :try_end_4} :catch_0
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    .line 204
    .line 205
    .line 206
    :goto_0
    if-eqz p2, :cond_5

    .line 207
    .line 208
    invoke-virtual {p2}, Luer;->close()V

    .line 209
    .line 210
    .line 211
    :cond_5
    return-void

    .line 212
    :catch_0
    move-exception v0

    .line 213
    move-object p0, v0

    .line 214
    :try_start_5
    new-instance p1, Lycx;

    .line 215
    .line 216
    invoke-direct {p1, p0}, Lycx;-><init>(Ljava/lang/Throwable;)V

    .line 217
    .line 218
    .line 219
    throw p1
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_0

    .line 220
    :catchall_0
    move-exception v0

    .line 221
    move-object p0, v0

    .line 222
    if-eqz p2, :cond_6

    .line 223
    .line 224
    :try_start_6
    invoke-virtual {p2}, Luer;->close()V
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_1

    .line 225
    .line 226
    .line 227
    goto :goto_1

    .line 228
    :catchall_1
    move-exception v0

    .line 229
    move-object p1, v0

    .line 230
    invoke-virtual {p0, p1}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 231
    .line 232
    .line 233
    :cond_6
    :goto_1
    throw p0

    .line 234
    :goto_2
    :try_start_7
    monitor-exit p1
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_2

    .line 235
    throw p0

    .line 236
    :catchall_2
    move-exception v0

    .line 237
    move-object p0, v0

    .line 238
    goto :goto_2
.end method

.method private final e(ILmai;)V
    .locals 4

    .line 1
    iget-object v0, p0, Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;->d:Llwu;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    :try_start_0
    iget-wide v1, p0, Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;->k:J

    .line 6
    .line 7
    invoke-interface {v0, v1, v2}, Llwu;->e(J)V
    :try_end_0
    .catch Landroid/os/RemoteException; {:try_start_0 .. :try_end_0} :catch_0

    .line 8
    .line 9
    .line 10
    :catch_0
    :cond_0
    iget-object v0, p0, Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;->e:Landroid/content/ServiceConnection;

    .line 11
    .line 12
    const/4 v1, 0x0

    .line 13
    if-eqz v0, :cond_1

    .line 14
    .line 15
    invoke-static {}, Llpw;->a()Llpw;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    iget-object v2, p0, Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;->c:Landroid/content/Context;

    .line 20
    .line 21
    invoke-static {v2}, Lwcs;->bA(Ljava/lang/Object;)V

    .line 22
    .line 23
    .line 24
    iget-object v3, p0, Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;->e:Landroid/content/ServiceConnection;

    .line 25
    .line 26
    invoke-static {v3}, Lwcs;->bA(Ljava/lang/Object;)V

    .line 27
    .line 28
    .line 29
    invoke-virtual {v0, v2, v3}, Llpw;->b(Landroid/content/Context;Landroid/content/ServiceConnection;)V

    .line 30
    .line 31
    .line 32
    iput-object v1, p0, Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;->e:Landroid/content/ServiceConnection;

    .line 33
    .line 34
    :cond_1
    iget-object v0, p0, Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;->f:Llzb;

    .line 35
    .line 36
    if-eqz v0, :cond_5

    .line 37
    .line 38
    iget-object v0, p0, Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;->g:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 39
    .line 40
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 41
    .line 42
    .line 43
    move-result v0

    .line 44
    if-nez v0, :cond_3

    .line 45
    .line 46
    iget-object v0, p0, Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;->i:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 47
    .line 48
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 49
    .line 50
    .line 51
    move-result v0

    .line 52
    if-nez v0, :cond_3

    .line 53
    .line 54
    sget-object v0, Lmag;->a:Lmag;

    .line 55
    .line 56
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 57
    .line 58
    .line 59
    move-result-object v0

    .line 60
    if-nez p1, :cond_2

    .line 61
    .line 62
    const/4 p1, 0x3

    .line 63
    goto :goto_0

    .line 64
    :cond_2
    const/4 p1, 0x4

    .line 65
    :goto_0
    invoke-virtual {v0}, Laawz;->O()V

    .line 66
    .line 67
    .line 68
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 69
    .line 70
    check-cast v2, Lmag;

    .line 71
    .line 72
    invoke-static {p1}, La;->ap(I)I

    .line 73
    .line 74
    .line 75
    move-result p1

    .line 76
    iput p1, v2, Lmag;->c:I

    .line 77
    .line 78
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 79
    .line 80
    .line 81
    move-result-object p1

    .line 82
    check-cast p1, Lmag;

    .line 83
    .line 84
    iget-object v0, p0, Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;->f:Llzb;

    .line 85
    .line 86
    invoke-static {v0}, Lwcs;->bA(Ljava/lang/Object;)V

    .line 87
    .line 88
    .line 89
    invoke-static {v0, p1}, Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;->b(Llzb;Lmag;)V

    .line 90
    .line 91
    .line 92
    :cond_3
    if-nez p2, :cond_4

    .line 93
    .line 94
    sget-object p2, Lmai;->a:Lmai;

    .line 95
    .line 96
    :cond_4
    iget-object p1, p0, Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;->f:Llzb;

    .line 97
    .line 98
    invoke-static {p1}, Lwcs;->bA(Ljava/lang/Object;)V

    .line 99
    .line 100
    .line 101
    :try_start_1
    invoke-virtual {p2}, Laavp;->j()[B

    .line 102
    .line 103
    .line 104
    move-result-object p2

    .line 105
    invoke-interface {p1, p2}, Llzb;->f([B)V
    :try_end_1
    .catch Landroid/os/RemoteException; {:try_start_1 .. :try_end_1} :catch_1

    .line 106
    .line 107
    .line 108
    :catch_1
    iput-object v1, p0, Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;->f:Llzb;

    .line 109
    .line 110
    :cond_5
    return-void
.end method


# virtual methods
.method public addHttpUrlConnectionFactory(Ljava/lang/String;Llze;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;->j:Ljava/util/Map;

    .line 2
    .line 3
    invoke-interface {p0, p1, p2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public cancel(Llli;)V
    .locals 3

    .line 1
    iget-object v0, p0, Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;->l:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    invoke-virtual {v0, v1}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 5
    .line 6
    .line 7
    iget-object v0, p0, Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;->b:Ljava/lang/Object;

    .line 8
    .line 9
    monitor-enter v0

    .line 10
    const/4 v2, 0x0

    .line 11
    :try_start_0
    invoke-direct {p0, v1, v2}, Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;->e(ILmai;)V

    .line 12
    .line 13
    .line 14
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 15
    :try_start_1
    new-instance p0, Lcom/google/android/gms/common/api/Status;

    .line 16
    .line 17
    const-string v0, "Successfully cancelled."

    .line 18
    .line 19
    const/4 v1, 0x0

    .line 20
    invoke-direct {p0, v1, v0, v2, v2}, Lcom/google/android/gms/common/api/Status;-><init>(ILjava/lang/String;Landroid/app/PendingIntent;Llhx;)V

    .line 21
    .line 22
    .line 23
    invoke-interface {p1, p0}, Llli;->b(Lcom/google/android/gms/common/api/Status;)V
    :try_end_1
    .catch Landroid/os/RemoteException; {:try_start_1 .. :try_end_1} :catch_0

    .line 24
    .line 25
    .line 26
    return-void

    .line 27
    :catch_0
    move-exception p0

    .line 28
    new-instance p1, Lycx;

    .line 29
    .line 30
    invoke-direct {p1, p0}, Lycx;-><init>(Ljava/lang/Throwable;)V

    .line 31
    .line 32
    .line 33
    throw p1

    .line 34
    :goto_0
    :try_start_2
    monitor-exit v0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 35
    throw p0

    .line 36
    :catchall_0
    move-exception p0

    .line 37
    goto :goto_0
.end method

.method public runInBackgroundProcess(Llrp;Llrp;Lltx;Llli;Llzb;)V
    .locals 7

    .line 1
    const/4 v6, 0x0

    .line 2
    move-object v0, p0

    .line 3
    move-object v1, p1

    .line 4
    move-object v2, p2

    .line 5
    move-object v3, p3

    .line 6
    move-object v4, p4

    .line 7
    move-object v5, p5

    .line 8
    invoke-direct/range {v0 .. v6}, Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;->d(Llrp;Llrp;Lltx;Llli;Llzb;Llyf;)V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public upload(Llrp;Llrp;Lltx;Llli;Llzb;Llyf;)V
    .locals 0

    .line 1
    invoke-direct/range {p0 .. p6}, Lcom/google/android/gms/learning/dynamite/training/BrellaInvocationImpl;->d(Llrp;Llrp;Lltx;Llli;Llzb;Llyf;)V

    .line 2
    .line 3
    .line 4
    return-void
.end method
