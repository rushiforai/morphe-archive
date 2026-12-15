.class public final Lmmz;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lxhg;


# instance fields
.field public final b:Landroid/content/Context;

.field public final c:Lj$/util/Optional;

.field private final d:Lmmh;

.field private final e:Lj$/util/Optional;

.field private final f:Lyce;

.field private final g:Lj$/util/Optional;

.field private final h:Lj$/util/Optional;

.field private final i:Lmmu;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/abuse/hades/download/fetcher/PersephoneGrpcManifestConfigFetcher"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lmmz;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lmmu;Lmmh;Lj$/util/Optional;Lj$/util/Optional;Lyce;Lj$/util/Optional;Lj$/util/Optional;)V
    .locals 1

    .line 1
    const-string v0, "encHelper"

    .line 2
    .line 3
    invoke-static {p3, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "integrityCheck"

    .line 7
    .line 8
    invoke-static {p4, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    const-string v0, "compression"

    .line 12
    .line 13
    invoke-static {p5, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    const-string v0, "bypassTokenProvider"

    .line 17
    .line 18
    invoke-static {p7, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 19
    .line 20
    .line 21
    const-string v0, "deduplicatorFactory"

    .line 22
    .line 23
    invoke-static {p8, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 24
    .line 25
    .line 26
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 27
    .line 28
    .line 29
    iput-object p1, p0, Lmmz;->b:Landroid/content/Context;

    .line 30
    .line 31
    iput-object p2, p0, Lmmz;->i:Lmmu;

    .line 32
    .line 33
    iput-object p3, p0, Lmmz;->d:Lmmh;

    .line 34
    .line 35
    iput-object p4, p0, Lmmz;->c:Lj$/util/Optional;

    .line 36
    .line 37
    iput-object p5, p0, Lmmz;->e:Lj$/util/Optional;

    .line 38
    .line 39
    iput-object p6, p0, Lmmz;->f:Lyce;

    .line 40
    .line 41
    iput-object p7, p0, Lmmz;->g:Lj$/util/Optional;

    .line 42
    .line 43
    iput-object p8, p0, Lmmz;->h:Lj$/util/Optional;

    .line 44
    .line 45
    return-void
.end method

.method public static final c(Ljava/lang/Exception;Ljava/util/Map;)V
    .locals 6

    .line 1
    invoke-static {p0}, Lacdg;->c(Ljava/lang/Throwable;)Lacdg;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    sget-object v1, Lmmz;->a:Lxhg;

    .line 6
    .line 7
    invoke-virtual {v1}, Lxgw;->d()Lxhu;

    .line 8
    .line 9
    .line 10
    move-result-object v1

    .line 11
    const/16 v2, 0x79

    .line 12
    .line 13
    const-string v3, "PersephoneGrpcManifestConfigFetcher.kt"

    .line 14
    .line 15
    const-string v4, "com/google/android/libraries/abuse/hades/download/fetcher/PersephoneGrpcManifestConfigFetcher"

    .line 16
    .line 17
    const-string v5, "handleGrpcException"

    .line 18
    .line 19
    invoke-interface {v1, v4, v5, v2, v3}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 20
    .line 21
    .line 22
    move-result-object v1

    .line 23
    check-cast v1, Lxhd;

    .line 24
    .line 25
    const-string v2, "Request to download Manifest config failed: %s for request with labels: %s"

    .line 26
    .line 27
    invoke-interface {v1, v2, p0, p1}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 28
    .line 29
    .line 30
    iget-object p1, v0, Lacdg;->o:Lacdd;

    .line 31
    .line 32
    invoke-virtual {p1}, Lacdd;->ordinal()I

    .line 33
    .line 34
    .line 35
    move-result p1

    .line 36
    const/4 v0, 0x1

    .line 37
    if-eq p1, v0, :cond_3

    .line 38
    .line 39
    const/4 v0, 0x5

    .line 40
    if-eq p1, v0, :cond_2

    .line 41
    .line 42
    const/4 v0, 0x7

    .line 43
    if-eq p1, v0, :cond_1

    .line 44
    .line 45
    const/16 v0, 0xe

    .line 46
    .line 47
    if-eq p1, v0, :cond_0

    .line 48
    .line 49
    sget-object p1, Ltxd;->aj:Ltxd;

    .line 50
    .line 51
    goto :goto_0

    .line 52
    :cond_0
    sget-object p1, Ltxd;->an:Ltxd;

    .line 53
    .line 54
    goto :goto_0

    .line 55
    :cond_1
    sget-object p1, Ltxd;->am:Ltxd;

    .line 56
    .line 57
    goto :goto_0

    .line 58
    :cond_2
    sget-object p1, Ltxd;->al:Ltxd;

    .line 59
    .line 60
    goto :goto_0

    .line 61
    :cond_3
    sget-object p1, Ltxd;->ak:Ltxd;

    .line 62
    .line 63
    :goto_0
    invoke-static {}, Ltxe;->a()Ltxc;

    .line 64
    .line 65
    .line 66
    move-result-object v0

    .line 67
    iput-object p1, v0, Ltxc;->a:Ltxd;

    .line 68
    .line 69
    invoke-virtual {p0}, Ljava/lang/Exception;->getMessage()Ljava/lang/String;

    .line 70
    .line 71
    .line 72
    move-result-object p1

    .line 73
    invoke-static {p1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 74
    .line 75
    .line 76
    move-result-object p1

    .line 77
    const-string v1, "Request to download Manifest config failed: "

    .line 78
    .line 79
    invoke-virtual {v1, p1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 80
    .line 81
    .line 82
    move-result-object p1

    .line 83
    iput-object p1, v0, Ltxc;->b:Ljava/lang/String;

    .line 84
    .line 85
    iput-object p0, v0, Ltxc;->c:Ljava/lang/Throwable;

    .line 86
    .line 87
    invoke-virtual {v0}, Ltxc;->a()Ltxe;

    .line 88
    .line 89
    .line 90
    move-result-object p0

    .line 91
    throw p0
.end method


# virtual methods
.method public final a(Lmme;Ljava/util/Map;Lacvx;)Ljava/lang/Object;
    .locals 24

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    move-object/from16 v2, p2

    .line 6
    .line 7
    move-object/from16 v3, p3

    .line 8
    .line 9
    instance-of v4, v3, Lmmw;

    .line 10
    .line 11
    if-eqz v4, :cond_0

    .line 12
    .line 13
    move-object v4, v3

    .line 14
    check-cast v4, Lmmw;

    .line 15
    .line 16
    iget v5, v4, Lmmw;->f:I

    .line 17
    .line 18
    const/high16 v6, -0x80000000

    .line 19
    .line 20
    and-int v7, v5, v6

    .line 21
    .line 22
    if-eqz v7, :cond_0

    .line 23
    .line 24
    sub-int/2addr v5, v6

    .line 25
    iput v5, v4, Lmmw;->f:I

    .line 26
    .line 27
    goto :goto_0

    .line 28
    :cond_0
    new-instance v4, Lmmw;

    .line 29
    .line 30
    invoke-direct {v4, v0, v3}, Lmmw;-><init>(Lmmz;Lacvx;)V

    .line 31
    .line 32
    .line 33
    :goto_0
    iget-object v3, v4, Lmmw;->d:Ljava/lang/Object;

    .line 34
    .line 35
    sget-object v5, Lacwf;->a:Lacwf;

    .line 36
    .line 37
    iget v6, v4, Lmmw;->f:I

    .line 38
    .line 39
    const-string v7, "fetch"

    .line 40
    .line 41
    const-string v8, "com/google/android/libraries/abuse/hades/download/fetcher/PersephoneGrpcManifestConfigFetcher"

    .line 42
    .line 43
    const/4 v9, 0x3

    .line 44
    const-string v10, "build(...)"

    .line 45
    .line 46
    const-string v11, "builder"

    .line 47
    .line 48
    const/4 v13, 0x2

    .line 49
    const-string v15, "value"

    .line 50
    .line 51
    const/4 v14, 0x1

    .line 52
    const-string v12, "PersephoneGrpcManifestConfigFetcher.kt"

    .line 53
    .line 54
    if-eqz v6, :cond_5

    .line 55
    .line 56
    if-eq v6, v14, :cond_4

    .line 57
    .line 58
    if-eq v6, v13, :cond_3

    .line 59
    .line 60
    if-eq v6, v9, :cond_2

    .line 61
    .line 62
    const/4 v1, 0x4

    .line 63
    if-ne v6, v1, :cond_1

    .line 64
    .line 65
    iget-object v0, v4, Lmmw;->a:Ljava/lang/Object;

    .line 66
    .line 67
    check-cast v0, Ltwz;

    .line 68
    .line 69
    invoke-static {v3}, Lacsp;->P(Ljava/lang/Object;)V

    .line 70
    .line 71
    .line 72
    goto/16 :goto_e

    .line 73
    .line 74
    :cond_1
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 75
    .line 76
    const-string v1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 77
    .line 78
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 79
    .line 80
    .line 81
    throw v0

    .line 82
    :cond_2
    iget-object v1, v4, Lmmw;->b:Ljava/lang/Object;

    .line 83
    .line 84
    check-cast v1, Lmmm;

    .line 85
    .line 86
    iget-object v2, v4, Lmmw;->a:Ljava/lang/Object;

    .line 87
    .line 88
    check-cast v2, Lmme;

    .line 89
    .line 90
    invoke-static {v3}, Lacsp;->P(Ljava/lang/Object;)V

    .line 91
    .line 92
    .line 93
    move-object v9, v5

    .line 94
    goto/16 :goto_c

    .line 95
    .line 96
    :cond_3
    iget-object v1, v4, Lmmw;->c:Ljava/lang/Object;

    .line 97
    .line 98
    iget-object v2, v4, Lmmw;->g:Lzuw;

    .line 99
    .line 100
    iget-object v6, v4, Lmmw;->h:Laawe;

    .line 101
    .line 102
    iget-object v7, v4, Lmmw;->b:Ljava/lang/Object;

    .line 103
    .line 104
    check-cast v7, Ljava/util/Map;

    .line 105
    .line 106
    iget-object v8, v4, Lmmw;->a:Ljava/lang/Object;

    .line 107
    .line 108
    check-cast v8, Lmme;

    .line 109
    .line 110
    invoke-static {v3}, Lacsp;->P(Ljava/lang/Object;)V

    .line 111
    .line 112
    .line 113
    move-object v9, v5

    .line 114
    goto/16 :goto_b

    .line 115
    .line 116
    :cond_4
    iget-object v1, v4, Lmmw;->c:Ljava/lang/Object;

    .line 117
    .line 118
    iget-object v2, v4, Lmmw;->g:Lzuw;

    .line 119
    .line 120
    iget-object v6, v4, Lmmw;->h:Laawe;

    .line 121
    .line 122
    iget-object v14, v4, Lmmw;->b:Ljava/lang/Object;

    .line 123
    .line 124
    check-cast v14, Ljava/util/Map;

    .line 125
    .line 126
    iget-object v9, v4, Lmmw;->a:Ljava/lang/Object;

    .line 127
    .line 128
    check-cast v9, Lmme;

    .line 129
    .line 130
    invoke-static {v3}, Lacsp;->P(Ljava/lang/Object;)V

    .line 131
    .line 132
    .line 133
    move-object/from16 v23, v5

    .line 134
    .line 135
    move-object v5, v1

    .line 136
    move-object v1, v9

    .line 137
    move-object/from16 v9, v23

    .line 138
    .line 139
    goto/16 :goto_9

    .line 140
    .line 141
    :cond_5
    move/from16 v17, v14

    .line 142
    .line 143
    invoke-static {v3}, Lacsp;->P(Ljava/lang/Object;)V

    .line 144
    .line 145
    .line 146
    iget-object v3, v0, Lmmz;->d:Lmmh;

    .line 147
    .line 148
    invoke-interface {v3}, Lmmh;->c()Lydo;

    .line 149
    .line 150
    .line 151
    move-result-object v3

    .line 152
    sget-object v6, Lyea;->b:Lydb;

    .line 153
    .line 154
    :try_start_0
    new-instance v9, Ljava/io/ByteArrayOutputStream;

    .line 155
    .line 156
    invoke-direct {v9}, Ljava/io/ByteArrayOutputStream;-><init>()V

    .line 157
    .line 158
    .line 159
    invoke-virtual {v3, v6}, Lydo;->i(Lydb;)Lyol;

    .line 160
    .line 161
    .line 162
    move-result-object v3

    .line 163
    iget-object v6, v3, Lyol;->c:Laaxu;

    .line 164
    .line 165
    invoke-interface {v6}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 166
    .line 167
    .line 168
    move-result-object v6

    .line 169
    :goto_1
    invoke-interface {v6}, Ljava/util/Iterator;->hasNext()Z

    .line 170
    .line 171
    .line 172
    move-result v14

    .line 173
    const/16 v18, 0x0

    .line 174
    .line 175
    if-eqz v14, :cond_15

    .line 176
    .line 177
    invoke-interface {v6}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 178
    .line 179
    .line 180
    move-result-object v14

    .line 181
    check-cast v14, Lyok;

    .line 182
    .line 183
    iget-object v13, v14, Lyok;->c:Lyoi;

    .line 184
    .line 185
    if-nez v13, :cond_6

    .line 186
    .line 187
    sget-object v13, Lyoi;->a:Lyoi;

    .line 188
    .line 189
    :cond_6
    iget v13, v13, Lyoi;->d:I

    .line 190
    .line 191
    invoke-static {v13}, La;->aD(I)I

    .line 192
    .line 193
    .line 194
    move-result v13

    .line 195
    move-object/from16 v20, v6

    .line 196
    .line 197
    if-eqz v13, :cond_7

    .line 198
    .line 199
    const/4 v6, 0x2

    .line 200
    if-eq v13, v6, :cond_c

    .line 201
    .line 202
    :cond_7
    iget-object v6, v14, Lyok;->c:Lyoi;

    .line 203
    .line 204
    if-nez v6, :cond_8

    .line 205
    .line 206
    sget-object v13, Lyoi;->a:Lyoi;

    .line 207
    .line 208
    goto :goto_2

    .line 209
    :cond_8
    move-object v13, v6

    .line 210
    :goto_2
    iget v13, v13, Lyoi;->d:I

    .line 211
    .line 212
    invoke-static {v13}, La;->aD(I)I

    .line 213
    .line 214
    .line 215
    move-result v13

    .line 216
    move-object/from16 v21, v6

    .line 217
    .line 218
    if-eqz v13, :cond_9

    .line 219
    .line 220
    const/4 v6, 0x3

    .line 221
    if-eq v13, v6, :cond_c

    .line 222
    .line 223
    :cond_9
    if-nez v21, :cond_a

    .line 224
    .line 225
    sget-object v6, Lyoi;->a:Lyoi;

    .line 226
    .line 227
    goto :goto_3

    .line 228
    :cond_a
    move-object/from16 v6, v21

    .line 229
    .line 230
    :goto_3
    iget v6, v6, Lyoi;->d:I

    .line 231
    .line 232
    invoke-static {v6}, La;->aD(I)I

    .line 233
    .line 234
    .line 235
    move-result v6

    .line 236
    if-nez v6, :cond_b

    .line 237
    .line 238
    move/from16 v6, v17

    .line 239
    .line 240
    :cond_b
    const/4 v13, 0x4

    .line 241
    if-eq v6, v13, :cond_c

    .line 242
    .line 243
    move-object/from16 v6, v20

    .line 244
    .line 245
    goto :goto_1

    .line 246
    :cond_c
    new-instance v0, Ljava/security/GeneralSecurityException;

    .line 247
    .line 248
    const-string v1, "keyset contains key material of type %s for type url %s"

    .line 249
    .line 250
    iget-object v2, v14, Lyok;->c:Lyoi;

    .line 251
    .line 252
    if-nez v2, :cond_d

    .line 253
    .line 254
    sget-object v3, Lyoi;->a:Lyoi;

    .line 255
    .line 256
    goto :goto_4

    .line 257
    :cond_d
    move-object v3, v2

    .line 258
    :goto_4
    iget v3, v3, Lyoi;->d:I

    .line 259
    .line 260
    invoke-static {v3}, La;->aD(I)I

    .line 261
    .line 262
    .line 263
    move-result v3

    .line 264
    if-eqz v3, :cond_e

    .line 265
    .line 266
    const/4 v6, 0x2

    .line 267
    if-eq v3, v6, :cond_13

    .line 268
    .line 269
    const/4 v6, 0x3

    .line 270
    if-eq v3, v6, :cond_12

    .line 271
    .line 272
    const/4 v13, 0x4

    .line 273
    if-eq v3, v13, :cond_11

    .line 274
    .line 275
    const/4 v4, 0x5

    .line 276
    if-eq v3, v4, :cond_10

    .line 277
    .line 278
    const/4 v4, 0x6

    .line 279
    if-eq v3, v4, :cond_f

    .line 280
    .line 281
    :cond_e
    const-string v3, "UNRECOGNIZED"

    .line 282
    .line 283
    goto :goto_5

    .line 284
    :cond_f
    const-string v3, "REMOTE"

    .line 285
    .line 286
    goto :goto_5

    .line 287
    :cond_10
    const-string v3, "ASYMMETRIC_PUBLIC"

    .line 288
    .line 289
    goto :goto_5

    .line 290
    :cond_11
    const-string v3, "ASYMMETRIC_PRIVATE"

    .line 291
    .line 292
    goto :goto_5

    .line 293
    :cond_12
    const-string v3, "SYMMETRIC"

    .line 294
    .line 295
    goto :goto_5

    .line 296
    :cond_13
    const-string v3, "UNKNOWN_KEYMATERIAL"

    .line 297
    .line 298
    :goto_5
    if-nez v2, :cond_14

    .line 299
    .line 300
    sget-object v2, Lyoi;->a:Lyoi;

    .line 301
    .line 302
    :cond_14
    iget-object v2, v2, Lyoi;->b:Ljava/lang/String;

    .line 303
    .line 304
    const/4 v6, 0x2

    .line 305
    new-array v4, v6, [Ljava/lang/Object;

    .line 306
    .line 307
    aput-object v3, v4, v18

    .line 308
    .line 309
    aput-object v2, v4, v17

    .line 310
    .line 311
    invoke-static {v1, v4}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 312
    .line 313
    .line 314
    move-result-object v1

    .line 315
    invoke-direct {v0, v1}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 316
    .line 317
    .line 318
    throw v0
    :try_end_0
    .catch Ljava/lang/IllegalArgumentException; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 319
    :cond_15
    :try_start_1
    invoke-virtual {v3, v9}, Laavp;->i(Ljava/io/OutputStream;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_2

    .line 320
    .line 321
    .line 322
    :try_start_2
    invoke-virtual {v9}, Ljava/io/OutputStream;->close()V

    .line 323
    .line 324
    .line 325
    invoke-virtual {v9}, Ljava/io/ByteArrayOutputStream;->toByteArray()[B

    .line 326
    .line 327
    .line 328
    move-result-object v3
    :try_end_2
    .catch Ljava/lang/IllegalArgumentException; {:try_start_2 .. :try_end_2} :catch_1
    .catch Ljava/io/IOException; {:try_start_2 .. :try_end_2} :catch_0

    .line 329
    invoke-static {v3}, Laawg;->s([B)Laawg;

    .line 330
    .line 331
    .line 332
    move-result-object v6

    .line 333
    const-string v3, "copyFrom(...)"

    .line 334
    .line 335
    invoke-static {v6, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 336
    .line 337
    .line 338
    sget-object v3, Lzuw;->a:Lzuw;

    .line 339
    .line 340
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    .line 341
    .line 342
    .line 343
    move-result-object v3

    .line 344
    invoke-static {v3, v11}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 345
    .line 346
    .line 347
    invoke-virtual {v1}, Lmme;->a()Ljava/lang/String;

    .line 348
    .line 349
    .line 350
    move-result-object v9

    .line 351
    invoke-virtual {v3}, Laawz;->O()V

    .line 352
    .line 353
    .line 354
    iget-object v13, v3, Laawz;->b:Laaxe;

    .line 355
    .line 356
    check-cast v13, Lzuw;

    .line 357
    .line 358
    invoke-static {v9}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 359
    .line 360
    .line 361
    iput-object v9, v13, Lzuw;->c:Ljava/lang/String;

    .line 362
    .line 363
    new-instance v9, Laazx;

    .line 364
    .line 365
    iget-object v13, v3, Laawz;->b:Laaxe;

    .line 366
    .line 367
    check-cast v13, Lzuw;

    .line 368
    .line 369
    iget-object v13, v13, Lzuw;->e:Laaxu;

    .line 370
    .line 371
    invoke-static {v13}, Lj$/util/DesugarCollections;->unmodifiableList(Ljava/util/List;)Ljava/util/List;

    .line 372
    .line 373
    .line 374
    move-result-object v13

    .line 375
    const-string v14, "getLabelList(...)"

    .line 376
    .line 377
    invoke-static {v13, v14}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 378
    .line 379
    .line 380
    invoke-direct {v9, v13}, Laazx;-><init>(Ljava/util/List;)V

    .line 381
    .line 382
    .line 383
    new-instance v9, Ljava/util/ArrayList;

    .line 384
    .line 385
    invoke-interface {v2}, Ljava/util/Map;->size()I

    .line 386
    .line 387
    .line 388
    move-result v13

    .line 389
    invoke-direct {v9, v13}, Ljava/util/ArrayList;-><init>(I)V

    .line 390
    .line 391
    .line 392
    invoke-interface {v2}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 393
    .line 394
    .line 395
    move-result-object v13

    .line 396
    invoke-interface {v13}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 397
    .line 398
    .line 399
    move-result-object v13

    .line 400
    :goto_6
    invoke-interface {v13}, Ljava/util/Iterator;->hasNext()Z

    .line 401
    .line 402
    .line 403
    move-result v14

    .line 404
    if-eqz v14, :cond_16

    .line 405
    .line 406
    invoke-interface {v13}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 407
    .line 408
    .line 409
    move-result-object v14

    .line 410
    check-cast v14, Ljava/util/Map$Entry;

    .line 411
    .line 412
    invoke-interface {v14}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 413
    .line 414
    .line 415
    move-result-object v20

    .line 416
    move-object/from16 v21, v6

    .line 417
    .line 418
    move-object/from16 v6, v20

    .line 419
    .line 420
    check-cast v6, Ljava/lang/String;

    .line 421
    .line 422
    invoke-interface {v14}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 423
    .line 424
    .line 425
    move-result-object v14

    .line 426
    check-cast v14, Ljava/lang/String;

    .line 427
    .line 428
    sget-object v20, Lzuv;->a:Lzuv;

    .line 429
    .line 430
    move-object/from16 v22, v13

    .line 431
    .line 432
    invoke-virtual/range {v20 .. v20}, Laaxe;->n()Laawz;

    .line 433
    .line 434
    .line 435
    move-result-object v13

    .line 436
    invoke-static {v13, v11}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 437
    .line 438
    .line 439
    invoke-static {v6, v15}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 440
    .line 441
    .line 442
    invoke-virtual {v13}, Laawz;->O()V

    .line 443
    .line 444
    .line 445
    move-object/from16 v20, v5

    .line 446
    .line 447
    iget-object v5, v13, Laawz;->b:Laaxe;

    .line 448
    .line 449
    check-cast v5, Lzuv;

    .line 450
    .line 451
    invoke-static {v6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 452
    .line 453
    .line 454
    iput-object v6, v5, Lzuv;->b:Ljava/lang/String;

    .line 455
    .line 456
    invoke-static {v14, v15}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 457
    .line 458
    .line 459
    invoke-virtual {v13}, Laawz;->O()V

    .line 460
    .line 461
    .line 462
    iget-object v5, v13, Laawz;->b:Laaxe;

    .line 463
    .line 464
    check-cast v5, Lzuv;

    .line 465
    .line 466
    invoke-static {v14}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 467
    .line 468
    .line 469
    iput-object v14, v5, Lzuv;->c:Ljava/lang/String;

    .line 470
    .line 471
    invoke-virtual {v13}, Laawz;->J()Laaxe;

    .line 472
    .line 473
    .line 474
    move-result-object v5

    .line 475
    invoke-static {v5, v10}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 476
    .line 477
    .line 478
    check-cast v5, Lzuv;

    .line 479
    .line 480
    invoke-interface {v9, v5}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 481
    .line 482
    .line 483
    move-object/from16 v5, v20

    .line 484
    .line 485
    move-object/from16 v6, v21

    .line 486
    .line 487
    move-object/from16 v13, v22

    .line 488
    .line 489
    goto :goto_6

    .line 490
    :cond_16
    move-object/from16 v20, v5

    .line 491
    .line 492
    move-object/from16 v21, v6

    .line 493
    .line 494
    invoke-virtual {v3}, Laawz;->O()V

    .line 495
    .line 496
    .line 497
    iget-object v5, v3, Laawz;->b:Laaxe;

    .line 498
    .line 499
    check-cast v5, Lzuw;

    .line 500
    .line 501
    iget-object v6, v5, Lzuw;->e:Laaxu;

    .line 502
    .line 503
    invoke-interface {v6}, Laaxu;->c()Z

    .line 504
    .line 505
    .line 506
    move-result v13

    .line 507
    if-nez v13, :cond_17

    .line 508
    .line 509
    invoke-static {v6}, Laaxe;->E(Laaxu;)Laaxu;

    .line 510
    .line 511
    .line 512
    move-result-object v6

    .line 513
    iput-object v6, v5, Lzuw;->e:Laaxu;

    .line 514
    .line 515
    :cond_17
    iget-object v5, v5, Lzuw;->e:Laaxu;

    .line 516
    .line 517
    invoke-static {v9, v5}, Laavo;->C(Ljava/lang/Iterable;Ljava/util/List;)V

    .line 518
    .line 519
    .line 520
    sget-object v5, Lzuq;->a:Lzuq;

    .line 521
    .line 522
    invoke-virtual {v5}, Laaxe;->n()Laawz;

    .line 523
    .line 524
    .line 525
    move-result-object v6

    .line 526
    invoke-static {v6, v11}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 527
    .line 528
    .line 529
    invoke-virtual {v6}, Laawz;->O()V

    .line 530
    .line 531
    .line 532
    iget-object v9, v6, Laawz;->b:Laaxe;

    .line 533
    .line 534
    check-cast v9, Lzuq;

    .line 535
    .line 536
    const-wide/32 v13, 0x3cf558b0

    .line 537
    .line 538
    .line 539
    iput-wide v13, v9, Lzuq;->b:J

    .line 540
    .line 541
    invoke-virtual {v6}, Laawz;->J()Laaxe;

    .line 542
    .line 543
    .line 544
    move-result-object v6

    .line 545
    invoke-static {v6, v10}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 546
    .line 547
    .line 548
    check-cast v6, Lzuq;

    .line 549
    .line 550
    invoke-static {v6, v15}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 551
    .line 552
    .line 553
    invoke-virtual {v3}, Laawz;->O()V

    .line 554
    .line 555
    .line 556
    iget-object v9, v3, Laawz;->b:Laaxe;

    .line 557
    .line 558
    check-cast v9, Lzuw;

    .line 559
    .line 560
    invoke-static {v6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 561
    .line 562
    .line 563
    iput-object v6, v9, Lzuw;->f:Lzuq;

    .line 564
    .line 565
    iget v6, v9, Lzuw;->b:I

    .line 566
    .line 567
    or-int/lit8 v6, v6, 0x1

    .line 568
    .line 569
    iput v6, v9, Lzuw;->b:I

    .line 570
    .line 571
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 572
    .line 573
    .line 574
    move-result-object v3

    .line 575
    invoke-static {v3, v10}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 576
    .line 577
    .line 578
    check-cast v3, Lzuw;

    .line 579
    .line 580
    sget-object v6, Lxnn;->f:Lxnn;

    .line 581
    .line 582
    invoke-virtual {v6}, Lxnn;->f()Lxnn;

    .line 583
    .line 584
    .line 585
    move-result-object v6

    .line 586
    iget-object v9, v0, Lmmz;->d:Lmmh;

    .line 587
    .line 588
    invoke-interface {v9}, Lmmh;->c()Lydo;

    .line 589
    .line 590
    .line 591
    move-result-object v9

    .line 592
    const/16 v13, 0x80

    .line 593
    .line 594
    invoke-static {v13}, Ljava/nio/ByteBuffer;->allocate(I)Ljava/nio/ByteBuffer;

    .line 595
    .line 596
    .line 597
    move-result-object v13

    .line 598
    invoke-virtual {v9}, Lydo;->a()I

    .line 599
    .line 600
    .line 601
    move-result v14

    .line 602
    move-object/from16 v22, v5

    .line 603
    .line 604
    move/from16 v5, v17

    .line 605
    .line 606
    if-ne v14, v5, :cond_24

    .line 607
    .line 608
    const/4 v5, 0x4

    .line 609
    invoke-virtual {v13, v5}, Ljava/nio/ByteBuffer;->put(B)Ljava/nio/ByteBuffer;

    .line 610
    .line 611
    .line 612
    invoke-virtual {v9}, Lydo;->d()Lydn;

    .line 613
    .line 614
    .line 615
    move-result-object v5

    .line 616
    invoke-virtual {v5}, Lydn;->a()Lydf;

    .line 617
    .line 618
    .line 619
    move-result-object v5

    .line 620
    instance-of v9, v5, Lyih;

    .line 621
    .line 622
    if-eqz v9, :cond_18

    .line 623
    .line 624
    check-cast v5, Lyih;

    .line 625
    .line 626
    iget-object v5, v5, Lyih;->b:Lypt;

    .line 627
    .line 628
    invoke-virtual {v5}, Lypt;->c()[B

    .line 629
    .line 630
    .line 631
    move-result-object v5

    .line 632
    invoke-virtual {v13, v5}, Ljava/nio/ByteBuffer;->put([B)Ljava/nio/ByteBuffer;

    .line 633
    .line 634
    .line 635
    goto :goto_7

    .line 636
    :cond_18
    instance-of v9, v5, Lyhy;

    .line 637
    .line 638
    if-eqz v9, :cond_23

    .line 639
    .line 640
    check-cast v5, Lyhy;

    .line 641
    .line 642
    iget-object v5, v5, Lyhy;->b:Ljava/security/spec/ECPoint;

    .line 643
    .line 644
    if-eqz v5, :cond_22

    .line 645
    .line 646
    invoke-virtual {v5}, Ljava/security/spec/ECPoint;->getAffineX()Ljava/math/BigInteger;

    .line 647
    .line 648
    .line 649
    move-result-object v9

    .line 650
    invoke-static {v13, v9}, Lkvl;->a(Ljava/nio/ByteBuffer;Ljava/math/BigInteger;)V

    .line 651
    .line 652
    .line 653
    invoke-virtual {v5}, Ljava/security/spec/ECPoint;->getAffineY()Ljava/math/BigInteger;

    .line 654
    .line 655
    .line 656
    move-result-object v5

    .line 657
    invoke-static {v13, v5}, Lkvl;->a(Ljava/nio/ByteBuffer;Ljava/math/BigInteger;)V

    .line 658
    .line 659
    .line 660
    :goto_7
    invoke-virtual {v13}, Ljava/nio/ByteBuffer;->flip()Ljava/nio/Buffer;

    .line 661
    .line 662
    .line 663
    sget v5, Lxmf;->a:I

    .line 664
    .line 665
    sget-object v5, Lxme;->a:Lxmc;

    .line 666
    .line 667
    invoke-virtual {v13}, Ljava/nio/ByteBuffer;->remaining()I

    .line 668
    .line 669
    .line 670
    move-result v9

    .line 671
    check-cast v5, Lxlt;

    .line 672
    .line 673
    invoke-virtual {v5, v9}, Lxlt;->c(I)Lxmd;

    .line 674
    .line 675
    .line 676
    move-result-object v5

    .line 677
    invoke-interface {v5, v13}, Lxmd;->h(Ljava/nio/ByteBuffer;)V

    .line 678
    .line 679
    .line 680
    invoke-interface {v5}, Lxmd;->p()Lxmb;

    .line 681
    .line 682
    .line 683
    move-result-object v5

    .line 684
    invoke-virtual {v5}, Lxmb;->e()[B

    .line 685
    .line 686
    .line 687
    move-result-object v5

    .line 688
    invoke-virtual {v6, v5}, Lxnn;->j([B)Ljava/lang/String;

    .line 689
    .line 690
    .line 691
    move-result-object v5

    .line 692
    sget-object v6, Lmmz;->a:Lxhg;

    .line 693
    .line 694
    invoke-virtual {v6}, Lxgw;->b()Lxhu;

    .line 695
    .line 696
    .line 697
    move-result-object v6

    .line 698
    const/16 v9, 0x54

    .line 699
    .line 700
    invoke-interface {v6, v8, v7, v9, v12}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 701
    .line 702
    .line 703
    move-result-object v6

    .line 704
    check-cast v6, Lxhd;

    .line 705
    .line 706
    const-string v9, "PersephoneGrpcManifestConfigFetcher downloading with public key hash %s"

    .line 707
    .line 708
    invoke-interface {v6, v9, v5}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 709
    .line 710
    .line 711
    new-instance v5, Lmmk;

    .line 712
    .line 713
    iget-object v6, v3, Lzuw;->f:Lzuq;

    .line 714
    .line 715
    if-nez v6, :cond_19

    .line 716
    .line 717
    move-object/from16 v6, v22

    .line 718
    .line 719
    :cond_19
    iget-wide v13, v6, Lzuq;->b:J

    .line 720
    .line 721
    invoke-direct {v5, v1, v2, v13, v14}, Lmmk;-><init>(Lmme;Ljava/util/Map;J)V

    .line 722
    .line 723
    .line 724
    iget-object v5, v0, Lmmz;->h:Lj$/util/Optional;

    .line 725
    .line 726
    invoke-static {v5}, Lacyo;->E(Lj$/util/Optional;)Ljava/lang/Object;

    .line 727
    .line 728
    .line 729
    move-result-object v5

    .line 730
    check-cast v5, Lmml;

    .line 731
    .line 732
    if-eqz v5, :cond_1a

    .line 733
    .line 734
    invoke-interface {v5}, Lmml;->a()Lmmm;

    .line 735
    .line 736
    .line 737
    move-result-object v5

    .line 738
    goto :goto_8

    .line 739
    :cond_1a
    const/4 v5, 0x0

    .line 740
    :goto_8
    if-eqz v5, :cond_1b

    .line 741
    .line 742
    iput-object v1, v4, Lmmw;->a:Ljava/lang/Object;

    .line 743
    .line 744
    iput-object v2, v4, Lmmw;->b:Ljava/lang/Object;

    .line 745
    .line 746
    move-object/from16 v6, v21

    .line 747
    .line 748
    check-cast v6, Laawe;

    .line 749
    .line 750
    iput-object v6, v4, Lmmw;->h:Laawe;

    .line 751
    .line 752
    iput-object v3, v4, Lmmw;->g:Lzuw;

    .line 753
    .line 754
    iput-object v5, v4, Lmmw;->c:Ljava/lang/Object;

    .line 755
    .line 756
    const/4 v6, 0x1

    .line 757
    iput v6, v4, Lmmw;->f:I

    .line 758
    .line 759
    invoke-interface {v5}, Lmmm;->b()Ljava/lang/Object;

    .line 760
    .line 761
    .line 762
    move-result-object v6

    .line 763
    move-object/from16 v9, v20

    .line 764
    .line 765
    if-eq v6, v9, :cond_21

    .line 766
    .line 767
    move-object v14, v2

    .line 768
    move-object v2, v3

    .line 769
    move-object v3, v6

    .line 770
    move-object/from16 v6, v21

    .line 771
    .line 772
    :goto_9
    check-cast v3, Ljava/lang/Boolean;

    .line 773
    .line 774
    invoke-virtual {v3}, Ljava/lang/Boolean;->booleanValue()Z

    .line 775
    .line 776
    .line 777
    move-result v18

    .line 778
    goto :goto_a

    .line 779
    :cond_1b
    move-object/from16 v9, v20

    .line 780
    .line 781
    move-object v14, v2

    .line 782
    move-object v2, v3

    .line 783
    move-object/from16 v6, v21

    .line 784
    .line 785
    :goto_a
    if-eqz v18, :cond_1c

    .line 786
    .line 787
    sget-object v0, Lmmz;->a:Lxhg;

    .line 788
    .line 789
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 790
    .line 791
    .line 792
    move-result-object v0

    .line 793
    const/16 v2, 0x59

    .line 794
    .line 795
    invoke-interface {v0, v8, v7, v2, v12}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 796
    .line 797
    .line 798
    move-result-object v0

    .line 799
    check-cast v0, Lxhd;

    .line 800
    .line 801
    const-string v2, "Skipping manifest config download for client %s"

    .line 802
    .line 803
    invoke-interface {v0, v2, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 804
    .line 805
    .line 806
    sget-object v5, Lmmv;->c:Lmmv;

    .line 807
    .line 808
    return-object v5

    .line 809
    :cond_1c
    iput-object v1, v4, Lmmw;->a:Ljava/lang/Object;

    .line 810
    .line 811
    iput-object v14, v4, Lmmw;->b:Ljava/lang/Object;

    .line 812
    .line 813
    move-object v3, v6

    .line 814
    check-cast v3, Laawe;

    .line 815
    .line 816
    iput-object v3, v4, Lmmw;->h:Laawe;

    .line 817
    .line 818
    iput-object v2, v4, Lmmw;->g:Lzuw;

    .line 819
    .line 820
    iput-object v5, v4, Lmmw;->c:Ljava/lang/Object;

    .line 821
    .line 822
    const/4 v3, 0x2

    .line 823
    iput v3, v4, Lmmw;->f:I

    .line 824
    .line 825
    invoke-virtual {v0, v2, v6, v1, v4}, Lmmz;->b(Lzuw;Laawg;Lmme;Lacvx;)Ljava/lang/Object;

    .line 826
    .line 827
    .line 828
    move-result-object v3

    .line 829
    if-eq v3, v9, :cond_21

    .line 830
    .line 831
    move-object v8, v1

    .line 832
    move-object v1, v5

    .line 833
    move-object v7, v14

    .line 834
    :goto_b
    check-cast v3, Lzuu;

    .line 835
    .line 836
    sget-object v5, Lzus;->a:Lzus;

    .line 837
    .line 838
    invoke-virtual {v5}, Laaxe;->n()Laawz;

    .line 839
    .line 840
    .line 841
    move-result-object v5

    .line 842
    invoke-static {v5, v11}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 843
    .line 844
    .line 845
    new-instance v12, Lyum;

    .line 846
    .line 847
    invoke-direct {v12, v5}, Lyum;-><init>(Ljava/lang/Object;)V

    .line 848
    .line 849
    .line 850
    invoke-static {v2, v15}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 851
    .line 852
    .line 853
    iget-object v5, v12, Lyum;->b:Ljava/lang/Object;

    .line 854
    .line 855
    check-cast v5, Laawz;

    .line 856
    .line 857
    invoke-virtual {v5}, Laawz;->O()V

    .line 858
    .line 859
    .line 860
    iget-object v13, v5, Laawz;->b:Laaxe;

    .line 861
    .line 862
    check-cast v13, Lzus;

    .line 863
    .line 864
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 865
    .line 866
    .line 867
    iput-object v2, v13, Lzus;->c:Lzuw;

    .line 868
    .line 869
    iget v2, v13, Lzus;->b:I

    .line 870
    .line 871
    const/16 v17, 0x1

    .line 872
    .line 873
    or-int/lit8 v2, v2, 0x1

    .line 874
    .line 875
    iput v2, v13, Lzus;->b:I

    .line 876
    .line 877
    sget-object v2, Lzur;->a:Lzur;

    .line 878
    .line 879
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 880
    .line 881
    .line 882
    move-result-object v2

    .line 883
    invoke-static {v2, v11}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 884
    .line 885
    .line 886
    invoke-static {v6, v15}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 887
    .line 888
    .line 889
    invoke-virtual {v2}, Laawz;->O()V

    .line 890
    .line 891
    .line 892
    iget-object v11, v2, Laawz;->b:Laaxe;

    .line 893
    .line 894
    check-cast v11, Lzur;

    .line 895
    .line 896
    invoke-static {v6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 897
    .line 898
    .line 899
    iput-object v6, v11, Lzur;->b:Laawg;

    .line 900
    .line 901
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 902
    .line 903
    .line 904
    move-result-object v2

    .line 905
    invoke-static {v2, v10}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 906
    .line 907
    .line 908
    check-cast v2, Lzur;

    .line 909
    .line 910
    invoke-static {v2, v15}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 911
    .line 912
    .line 913
    invoke-virtual {v5}, Laawz;->O()V

    .line 914
    .line 915
    .line 916
    iget-object v6, v5, Laawz;->b:Laaxe;

    .line 917
    .line 918
    check-cast v6, Lzus;

    .line 919
    .line 920
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 921
    .line 922
    .line 923
    iput-object v2, v6, Lzus;->d:Lzur;

    .line 924
    .line 925
    iget v2, v6, Lzus;->b:I

    .line 926
    .line 927
    const/16 v19, 0x2

    .line 928
    .line 929
    or-int/lit8 v2, v2, 0x2

    .line 930
    .line 931
    iput v2, v6, Lzus;->b:I

    .line 932
    .line 933
    invoke-static {v3, v15}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 934
    .line 935
    .line 936
    invoke-virtual {v5}, Laawz;->O()V

    .line 937
    .line 938
    .line 939
    iget-object v2, v5, Laawz;->b:Laaxe;

    .line 940
    .line 941
    check-cast v2, Lzus;

    .line 942
    .line 943
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 944
    .line 945
    .line 946
    iput-object v3, v2, Lzus;->e:Lzuu;

    .line 947
    .line 948
    iget v3, v2, Lzus;->b:I

    .line 949
    .line 950
    const/16 v16, 0x4

    .line 951
    .line 952
    or-int/lit8 v3, v3, 0x4

    .line 953
    .line 954
    iput v3, v2, Lzus;->b:I

    .line 955
    .line 956
    iget-object v2, v0, Lmmz;->e:Lj$/util/Optional;

    .line 957
    .line 958
    new-instance v3, Lhqt;

    .line 959
    .line 960
    const/16 v6, 0xe

    .line 961
    .line 962
    invoke-direct {v3, v12, v6}, Lhqt;-><init>(Ljava/lang/Object;I)V

    .line 963
    .line 964
    .line 965
    new-instance v6, Liqz;

    .line 966
    .line 967
    const/4 v11, 0x7

    .line 968
    invoke-direct {v6, v3, v11}, Liqz;-><init>(Ljava/lang/Object;I)V

    .line 969
    .line 970
    .line 971
    invoke-virtual {v2}, Lj$/util/Optional;->isPresent()Z

    .line 972
    .line 973
    .line 974
    move-result v3

    .line 975
    const/4 v11, 0x1

    .line 976
    if-ne v11, v3, :cond_1d

    .line 977
    .line 978
    invoke-virtual {v2}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 979
    .line 980
    .line 981
    move-result-object v2

    .line 982
    iget-object v3, v6, Liqz;->a:Ljava/lang/Object;

    .line 983
    .line 984
    invoke-interface {v3, v2}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 985
    .line 986
    .line 987
    :cond_1d
    invoke-virtual {v5}, Laawz;->J()Laaxe;

    .line 988
    .line 989
    .line 990
    move-result-object v2

    .line 991
    invoke-static {v2, v10}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 992
    .line 993
    .line 994
    check-cast v2, Lzus;

    .line 995
    .line 996
    iget-object v3, v0, Lmmz;->i:Lmmu;

    .line 997
    .line 998
    new-instance v5, Lmmx;

    .line 999
    .line 1000
    const/4 v6, 0x0

    .line 1001
    invoke-direct {v5, v2, v0, v7, v6}, Lmmx;-><init>(Lzus;Lmmz;Ljava/util/Map;Lacvx;)V

    .line 1002
    .line 1003
    .line 1004
    iput-object v8, v4, Lmmw;->a:Ljava/lang/Object;

    .line 1005
    .line 1006
    iput-object v1, v4, Lmmw;->b:Ljava/lang/Object;

    .line 1007
    .line 1008
    iput-object v6, v4, Lmmw;->h:Laawe;

    .line 1009
    .line 1010
    iput-object v6, v4, Lmmw;->g:Lzuw;

    .line 1011
    .line 1012
    iput-object v6, v4, Lmmw;->c:Ljava/lang/Object;

    .line 1013
    .line 1014
    const/4 v6, 0x3

    .line 1015
    iput v6, v4, Lmmw;->f:I

    .line 1016
    .line 1017
    invoke-virtual {v3, v5, v4}, Lmmu;->a(Lacxw;Lacvx;)Ljava/lang/Object;

    .line 1018
    .line 1019
    .line 1020
    move-result-object v3

    .line 1021
    if-eq v3, v9, :cond_21

    .line 1022
    .line 1023
    move-object v2, v8

    .line 1024
    :goto_c
    iget-object v0, v0, Lmmz;->d:Lmmh;

    .line 1025
    .line 1026
    check-cast v3, Lzut;

    .line 1027
    .line 1028
    iget-object v5, v3, Lzut;->b:Laawg;

    .line 1029
    .line 1030
    const-string v6, "getEncryptedManifestConfig(...)"

    .line 1031
    .line 1032
    invoke-static {v5, v6}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1033
    .line 1034
    .line 1035
    invoke-virtual {v2}, Lmme;->a()Ljava/lang/String;

    .line 1036
    .line 1037
    .line 1038
    move-result-object v2

    .line 1039
    invoke-static {v2}, Lzzd;->a(Ljava/lang/String;)Laawg;

    .line 1040
    .line 1041
    .line 1042
    move-result-object v2

    .line 1043
    invoke-interface {v0, v5, v2}, Lmmh;->d(Laawg;Laawg;)[B

    .line 1044
    .line 1045
    .line 1046
    move-result-object v0

    .line 1047
    iget-object v2, v3, Lzut;->c:Lzuy;

    .line 1048
    .line 1049
    if-nez v2, :cond_1e

    .line 1050
    .line 1051
    sget-object v2, Lzuy;->a:Lzuy;

    .line 1052
    .line 1053
    :cond_1e
    iget-boolean v2, v2, Lzuy;->b:Z

    .line 1054
    .line 1055
    if-eqz v2, :cond_1f

    .line 1056
    .line 1057
    sget-object v2, Ltwz;->a:Ltwz;

    .line 1058
    .line 1059
    const-class v2, Ltwz;

    .line 1060
    .line 1061
    invoke-static {v2}, Laaxe;->H(Ljava/lang/Class;)Laayo;

    .line 1062
    .line 1063
    .line 1064
    move-result-object v2

    .line 1065
    const-string v3, "parser(...)"

    .line 1066
    .line 1067
    invoke-static {v2, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1068
    .line 1069
    .line 1070
    const-string v3, "compressedData"

    .line 1071
    .line 1072
    invoke-static {v0, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1073
    .line 1074
    .line 1075
    const-string v3, "parser"

    .line 1076
    .line 1077
    invoke-static {v2, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1078
    .line 1079
    .line 1080
    new-instance v3, Ljava/util/zip/InflaterInputStream;

    .line 1081
    .line 1082
    new-instance v5, Ljava/io/ByteArrayInputStream;

    .line 1083
    .line 1084
    invoke-direct {v5, v0}, Ljava/io/ByteArrayInputStream;-><init>([B)V

    .line 1085
    .line 1086
    .line 1087
    invoke-direct {v3, v5}, Ljava/util/zip/InflaterInputStream;-><init>(Ljava/io/InputStream;)V

    .line 1088
    .line 1089
    .line 1090
    :try_start_3
    invoke-static {}, Laawt;->a()Laawt;

    .line 1091
    .line 1092
    .line 1093
    move-result-object v0

    .line 1094
    invoke-interface {v2, v3, v0}, Laayo;->i(Ljava/io/InputStream;Laawt;)Ljava/lang/Object;

    .line 1095
    .line 1096
    .line 1097
    move-result-object v0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 1098
    const/4 v6, 0x0

    .line 1099
    invoke-static {v3, v6}, Lzws;->x(Ljava/io/Closeable;Ljava/lang/Throwable;)V

    .line 1100
    .line 1101
    .line 1102
    const-string v2, "use(...)"

    .line 1103
    .line 1104
    invoke-static {v0, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1105
    .line 1106
    .line 1107
    invoke-static {v0}, Lacyo;->c(Ljava/lang/Object;)V

    .line 1108
    .line 1109
    .line 1110
    check-cast v0, Ltwz;

    .line 1111
    .line 1112
    goto :goto_d

    .line 1113
    :catchall_0
    move-exception v0

    .line 1114
    move-object v1, v0

    .line 1115
    :try_start_4
    throw v1
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 1116
    :catchall_1
    move-exception v0

    .line 1117
    invoke-static {v3, v1}, Lzws;->x(Ljava/io/Closeable;Ljava/lang/Throwable;)V

    .line 1118
    .line 1119
    .line 1120
    throw v0

    .line 1121
    :cond_1f
    invoke-static {}, Laawt;->a()Laawt;

    .line 1122
    .line 1123
    .line 1124
    move-result-object v2

    .line 1125
    sget-object v3, Ltwz;->a:Ltwz;

    .line 1126
    .line 1127
    invoke-static {v3, v0, v2}, Laaxe;->x(Laaxe;[BLaawt;)Laaxe;

    .line 1128
    .line 1129
    .line 1130
    move-result-object v0

    .line 1131
    check-cast v0, Ltwz;

    .line 1132
    .line 1133
    invoke-static {v0}, Lacyo;->c(Ljava/lang/Object;)V

    .line 1134
    .line 1135
    .line 1136
    :goto_d
    if-eqz v1, :cond_20

    .line 1137
    .line 1138
    iput-object v0, v4, Lmmw;->a:Ljava/lang/Object;

    .line 1139
    .line 1140
    const/4 v6, 0x0

    .line 1141
    iput-object v6, v4, Lmmw;->b:Ljava/lang/Object;

    .line 1142
    .line 1143
    const/4 v13, 0x4

    .line 1144
    iput v13, v4, Lmmw;->f:I

    .line 1145
    .line 1146
    invoke-interface {v1}, Lmmm;->a()Ljava/lang/Object;

    .line 1147
    .line 1148
    .line 1149
    move-result-object v1

    .line 1150
    if-eq v1, v9, :cond_21

    .line 1151
    .line 1152
    :cond_20
    :goto_e
    new-instance v5, Lmmv;

    .line 1153
    .line 1154
    const/4 v6, 0x1

    .line 1155
    invoke-direct {v5, v0, v6}, Lmmv;-><init>(Ltwz;I)V

    .line 1156
    .line 1157
    .line 1158
    goto :goto_f

    .line 1159
    :cond_21
    move-object v5, v9

    .line 1160
    :goto_f
    return-object v5

    .line 1161
    :cond_22
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 1162
    .line 1163
    const-string v1, "Invalid eciesPublicKey. ECPoint is null."

    .line 1164
    .line 1165
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 1166
    .line 1167
    .line 1168
    throw v0

    .line 1169
    :cond_23
    invoke-virtual {v5}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 1170
    .line 1171
    .line 1172
    move-result-object v0

    .line 1173
    new-instance v1, Ljava/lang/IllegalArgumentException;

    .line 1174
    .line 1175
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 1176
    .line 1177
    .line 1178
    move-result-object v0

    .line 1179
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 1180
    .line 1181
    .line 1182
    move-result-object v0

    .line 1183
    const-string v2, "Unexpected key type: "

    .line 1184
    .line 1185
    invoke-virtual {v2, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 1186
    .line 1187
    .line 1188
    move-result-object v0

    .line 1189
    invoke-direct {v1, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 1190
    .line 1191
    .line 1192
    throw v1

    .line 1193
    :cond_24
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 1194
    .line 1195
    const-string v1, "Expected exactly 1 key."

    .line 1196
    .line 1197
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 1198
    .line 1199
    .line 1200
    throw v0

    .line 1201
    :catchall_2
    move-exception v0

    .line 1202
    :try_start_5
    invoke-virtual {v9}, Ljava/io/OutputStream;->close()V

    .line 1203
    .line 1204
    .line 1205
    throw v0
    :try_end_5
    .catch Ljava/lang/IllegalArgumentException; {:try_start_5 .. :try_end_5} :catch_1
    .catch Ljava/io/IOException; {:try_start_5 .. :try_end_5} :catch_0

    .line 1206
    :catch_0
    move-exception v0

    .line 1207
    goto :goto_10

    .line 1208
    :catch_1
    move-exception v0

    .line 1209
    :goto_10
    new-instance v1, Ljava/security/GeneralSecurityException;

    .line 1210
    .line 1211
    const-string v2, "Serialize keyset failed"

    .line 1212
    .line 1213
    invoke-direct {v1, v2, v0}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 1214
    .line 1215
    .line 1216
    throw v1
.end method

.method public final b(Lzuw;Laawg;Lmme;Lacvx;)Ljava/lang/Object;
    .locals 10

    .line 1
    instance-of v0, p4, Lmmy;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p4

    .line 6
    check-cast v0, Lmmy;

    .line 7
    .line 8
    iget v1, v0, Lmmy;->c:I

    .line 9
    .line 10
    const/high16 v2, -0x80000000

    .line 11
    .line 12
    and-int v3, v1, v2

    .line 13
    .line 14
    if-eqz v3, :cond_0

    .line 15
    .line 16
    sub-int/2addr v1, v2

    .line 17
    iput v1, v0, Lmmy;->c:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Lmmy;

    .line 21
    .line 22
    invoke-direct {v0, p0, p4}, Lmmy;-><init>(Lmmz;Lacvx;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    iget-object p4, v0, Lmmy;->a:Ljava/lang/Object;

    .line 26
    .line 27
    sget-object v1, Lacwf;->a:Lacwf;

    .line 28
    .line 29
    iget v2, v0, Lmmy;->c:I

    .line 30
    .line 31
    const/4 v3, 0x1

    .line 32
    if-eqz v2, :cond_2

    .line 33
    .line 34
    if-ne v2, v3, :cond_1

    .line 35
    .line 36
    iget-object p1, v0, Lmmy;->d:Laawe;

    .line 37
    .line 38
    :try_start_0
    invoke-static {p4}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 39
    .line 40
    .line 41
    move-object v5, p0

    .line 42
    goto :goto_1

    .line 43
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 44
    .line 45
    const-string p1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 46
    .line 47
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 48
    .line 49
    .line 50
    throw p0

    .line 51
    :cond_2
    invoke-static {p4}, Lacsp;->P(Ljava/lang/Object;)V

    .line 52
    .line 53
    .line 54
    iget-object p4, p0, Lmmz;->g:Lj$/util/Optional;

    .line 55
    .line 56
    invoke-static {p4}, Lacyo;->E(Lj$/util/Optional;)Ljava/lang/Object;

    .line 57
    .line 58
    .line 59
    move-result-object p4

    .line 60
    check-cast p4, Lppj;

    .line 61
    .line 62
    const/4 v2, 0x0

    .line 63
    if-eqz p4, :cond_4

    .line 64
    .line 65
    iget-object p3, p3, Lmme;->a:Ljava/lang/String;

    .line 66
    .line 67
    sget-object p3, Loum;->ac:Lomh;

    .line 68
    .line 69
    invoke-interface {p3}, Lomh;->g()Ljava/lang/Object;

    .line 70
    .line 71
    .line 72
    move-result-object p3

    .line 73
    check-cast p3, Ljava/lang/String;

    .line 74
    .line 75
    invoke-virtual {p3}, Ljava/lang/String;->isEmpty()Z

    .line 76
    .line 77
    .line 78
    move-result p4

    .line 79
    if-ne v3, p4, :cond_3

    .line 80
    .line 81
    move-object p3, v2

    .line 82
    :cond_3
    if-eqz p3, :cond_4

    .line 83
    .line 84
    invoke-static {p3}, Lzzd;->a(Ljava/lang/String;)Laawg;

    .line 85
    .line 86
    .line 87
    move-result-object p3

    .line 88
    move-object v2, p3

    .line 89
    :cond_4
    iget-object p3, p0, Lmmz;->c:Lj$/util/Optional;

    .line 90
    .line 91
    invoke-virtual {p3}, Lj$/util/Optional;->isPresent()Z

    .line 92
    .line 93
    .line 94
    :try_start_1
    iget-object p3, p0, Lmmz;->f:Lyce;

    .line 95
    .line 96
    new-instance p4, Laddl;

    .line 97
    .line 98
    invoke-direct {p4, p3}, Laddl;-><init>(Ljava/util/concurrent/Executor;)V

    .line 99
    .line 100
    .line 101
    new-instance v4, Lagu;

    .line 102
    .line 103
    const/4 v8, 0x0

    .line 104
    const/4 v9, 0x3

    .line 105
    move-object v5, p0

    .line 106
    move-object v6, p1

    .line 107
    move-object v7, p2

    .line 108
    invoke-direct/range {v4 .. v9}, Lagu;-><init>(Lmmz;Lzuw;Laawg;Lacvx;I)V

    .line 109
    .line 110
    .line 111
    move-object p0, v2

    .line 112
    check-cast p0, Laawe;

    .line 113
    .line 114
    iput-object p0, v0, Lmmy;->d:Laawe;

    .line 115
    .line 116
    iput v3, v0, Lmmy;->c:I

    .line 117
    .line 118
    invoke-static {p4, v4, v0}, Lacyz;->j(Lacwc;Lacxw;Lacvx;)Ljava/lang/Object;

    .line 119
    .line 120
    .line 121
    move-result-object p4
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_1

    .line 122
    if-eq p4, v1, :cond_8

    .line 123
    .line 124
    move-object p1, v2

    .line 125
    :goto_1
    :try_start_2
    check-cast p4, Laawg;
    :try_end_2
    .catch Ljava/lang/Exception; {:try_start_2 .. :try_end_2} :catch_0

    .line 126
    .line 127
    iget-object p0, v5, Lmmz;->c:Lj$/util/Optional;

    .line 128
    .line 129
    invoke-virtual {p0}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 130
    .line 131
    .line 132
    move-result-object p0

    .line 133
    check-cast p0, Lmmi;

    .line 134
    .line 135
    sget-object p0, Lzuu;->a:Lzuu;

    .line 136
    .line 137
    invoke-virtual {p0}, Laaxe;->n()Laawz;

    .line 138
    .line 139
    .line 140
    move-result-object p0

    .line 141
    invoke-static {p0}, Lzuz;->b(Laawz;)Lyum;

    .line 142
    .line 143
    .line 144
    move-result-object p0

    .line 145
    const-string p2, "value"

    .line 146
    .line 147
    invoke-static {p4, p2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 148
    .line 149
    .line 150
    iget-object p3, p0, Lyum;->b:Ljava/lang/Object;

    .line 151
    .line 152
    check-cast p3, Laawz;

    .line 153
    .line 154
    invoke-virtual {p3}, Laawz;->O()V

    .line 155
    .line 156
    .line 157
    iget-object v0, p3, Laawz;->b:Laaxe;

    .line 158
    .line 159
    check-cast v0, Lzuu;

    .line 160
    .line 161
    invoke-static {p4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 162
    .line 163
    .line 164
    iput-object p4, v0, Lzuu;->b:Laawg;

    .line 165
    .line 166
    sget-object v0, Laawg;->d:Laawg;

    .line 167
    .line 168
    const-string v1, "EMPTY"

    .line 169
    .line 170
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 171
    .line 172
    .line 173
    invoke-static {v0, p2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 174
    .line 175
    .line 176
    invoke-virtual {p3}, Laawz;->O()V

    .line 177
    .line 178
    .line 179
    iget-object p2, p3, Laawz;->b:Laaxe;

    .line 180
    .line 181
    check-cast p2, Lzuu;

    .line 182
    .line 183
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 184
    .line 185
    .line 186
    iput-object v0, p2, Lzuu;->c:Laawg;

    .line 187
    .line 188
    invoke-virtual {p4}, Laawg;->y()Z

    .line 189
    .line 190
    .line 191
    move-result p2

    .line 192
    if-eq v3, p2, :cond_5

    .line 193
    .line 194
    const/4 p2, 0x3

    .line 195
    goto :goto_2

    .line 196
    :cond_5
    const/4 p2, 0x5

    .line 197
    :goto_2
    invoke-virtual {p0, p2}, Lyum;->h(I)V

    .line 198
    .line 199
    .line 200
    if-eqz p1, :cond_6

    .line 201
    .line 202
    invoke-virtual {p0, p1}, Lyum;->g(Laawg;)V

    .line 203
    .line 204
    .line 205
    :cond_6
    invoke-virtual {p0}, Lyum;->f()Lzuu;

    .line 206
    .line 207
    .line 208
    move-result-object v1

    .line 209
    goto :goto_4

    .line 210
    :catch_0
    move-exception v0

    .line 211
    move-object p0, v0

    .line 212
    goto :goto_3

    .line 213
    :catch_1
    move-exception v0

    .line 214
    move-object p0, v0

    .line 215
    move-object p1, v2

    .line 216
    :goto_3
    sget-object p2, Lmmz;->a:Lxhg;

    .line 217
    .line 218
    invoke-virtual {p2}, Lxgw;->b()Lxhu;

    .line 219
    .line 220
    .line 221
    move-result-object p2

    .line 222
    check-cast p2, Lxhd;

    .line 223
    .line 224
    invoke-interface {p2, p0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 225
    .line 226
    .line 227
    move-result-object p0

    .line 228
    const-string p2, "getIntegrityCheck"

    .line 229
    .line 230
    const/16 p3, 0xbb

    .line 231
    .line 232
    const-string p4, "com/google/android/libraries/abuse/hades/download/fetcher/PersephoneGrpcManifestConfigFetcher"

    .line 233
    .line 234
    const-string v0, "PersephoneGrpcManifestConfigFetcher.kt"

    .line 235
    .line 236
    invoke-interface {p0, p4, p2, p3, v0}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 237
    .line 238
    .line 239
    move-result-object p0

    .line 240
    check-cast p0, Lxhd;

    .line 241
    .line 242
    const-string p2, "Failed to get integrity check"

    .line 243
    .line 244
    invoke-interface {p0, p2}, Lxhd;->t(Ljava/lang/String;)V

    .line 245
    .line 246
    .line 247
    sget-object p0, Lzuu;->a:Lzuu;

    .line 248
    .line 249
    invoke-virtual {p0}, Laaxe;->n()Laawz;

    .line 250
    .line 251
    .line 252
    move-result-object p0

    .line 253
    invoke-static {p0}, Lzuz;->b(Laawz;)Lyum;

    .line 254
    .line 255
    .line 256
    move-result-object p0

    .line 257
    const/4 p2, 0x6

    .line 258
    invoke-virtual {p0, p2}, Lyum;->h(I)V

    .line 259
    .line 260
    .line 261
    if-eqz p1, :cond_7

    .line 262
    .line 263
    invoke-virtual {p0, p1}, Lyum;->g(Laawg;)V

    .line 264
    .line 265
    .line 266
    :cond_7
    invoke-virtual {p0}, Lyum;->f()Lzuu;

    .line 267
    .line 268
    .line 269
    move-result-object v1

    .line 270
    :cond_8
    :goto_4
    return-object v1
.end method
