.class public final Lyja;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lydd;


# static fields
.field private static final a:[B


# instance fields
.field private final b:Lyjb;

.field private final c:Lyiy;

.field private final d:I

.field private final e:[B

.field private final f:Lylb;

.field private final g:Lwin;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    new-array v0, v0, [B

    .line 3
    .line 4
    sput-object v0, Lyja;->a:[B

    .line 5
    .line 6
    return-void
.end method

.method private constructor <init>(Lylb;Lyjb;Lwin;Lyiy;ILypt;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lyja;->f:Lylb;

    .line 5
    .line 6
    iput-object p2, p0, Lyja;->b:Lyjb;

    .line 7
    .line 8
    iput-object p3, p0, Lyja;->g:Lwin;

    .line 9
    .line 10
    iput-object p4, p0, Lyja;->c:Lyiy;

    .line 11
    .line 12
    iput p5, p0, Lyja;->d:I

    .line 13
    .line 14
    invoke-virtual {p6}, Lypt;->c()[B

    .line 15
    .line 16
    .line 17
    move-result-object p1

    .line 18
    iput-object p1, p0, Lyja;->e:[B

    .line 19
    .line 20
    return-void
.end method

.method public static b(Lyif;)Lydd;
    .locals 10

    .line 1
    const/4 v0, 0x1

    .line 2
    invoke-static {v0}, Lsxc;->i(I)Z

    .line 3
    .line 4
    .line 5
    move-result v1

    .line 6
    if-eqz v1, :cond_a

    .line 7
    .line 8
    invoke-virtual {p0}, Lyif;->d()Lyie;

    .line 9
    .line 10
    .line 11
    move-result-object v1

    .line 12
    iget-object v2, v1, Lyie;->a:Lyic;

    .line 13
    .line 14
    sget-object v3, Lyic;->g:Lyic;

    .line 15
    .line 16
    if-ne v2, v3, :cond_3

    .line 17
    .line 18
    sget-object v1, Lyjn;->a:[B

    .line 19
    .line 20
    invoke-static {}, Lyjp;->b()Z

    .line 21
    .line 22
    .line 23
    move-result v1

    .line 24
    if-eqz v1, :cond_2

    .line 25
    .line 26
    invoke-static {}, Lyjw;->a()Ljava/security/Provider;

    .line 27
    .line 28
    .line 29
    move-result-object v1

    .line 30
    if-eqz v1, :cond_1

    .line 31
    .line 32
    invoke-virtual {p0}, Lyif;->d()Lyie;

    .line 33
    .line 34
    .line 35
    move-result-object v2

    .line 36
    invoke-static {v2}, Lyiw;->b(Lyie;)Ljava/lang/String;

    .line 37
    .line 38
    .line 39
    move-result-object v3

    .line 40
    iget-object v4, p0, Lyif;->b:Lwin;

    .line 41
    .line 42
    const-string v5, "XWING"

    .line 43
    .line 44
    invoke-static {v5, v1}, Ljava/security/KeyFactory;->getInstance(Ljava/lang/String;Ljava/security/Provider;)Ljava/security/KeyFactory;

    .line 45
    .line 46
    .line 47
    move-result-object v1

    .line 48
    new-instance v5, Lyjm;

    .line 49
    .line 50
    invoke-virtual {v4}, Lwin;->j()[B

    .line 51
    .line 52
    .line 53
    move-result-object v4

    .line 54
    invoke-direct {v5, v4}, Ljava/security/spec/EncodedKeySpec;-><init>([B)V

    .line 55
    .line 56
    .line 57
    invoke-virtual {v1, v5}, Ljava/security/KeyFactory;->generatePrivate(Ljava/security/spec/KeySpec;)Ljava/security/PrivateKey;

    .line 58
    .line 59
    .line 60
    move-result-object v1

    .line 61
    iget-object v2, v2, Lyie;->a:Lyic;

    .line 62
    .line 63
    new-instance v4, Lyjn;

    .line 64
    .line 65
    invoke-static {v2}, Lyje;->a(Lyic;)I

    .line 66
    .line 67
    .line 68
    move-result v2

    .line 69
    invoke-virtual {p0}, Lyip;->g()Lypt;

    .line 70
    .line 71
    .line 72
    move-result-object v5

    .line 73
    invoke-virtual {v5}, Lypt;->c()[B

    .line 74
    .line 75
    .line 76
    move-result-object v5

    .line 77
    invoke-direct {v4, v1, v3, v2, v5}, Lyjn;-><init>(Ljava/security/PrivateKey;Ljava/lang/String;I[B)V

    .line 78
    .line 79
    .line 80
    iget-object p0, p0, Lyif;->a:Lyih;

    .line 81
    .line 82
    invoke-static {p0}, Lyjp;->a(Lyih;)Lyde;

    .line 83
    .line 84
    .line 85
    move-result-object p0

    .line 86
    sget-object v1, Lyjn;->b:[B

    .line 87
    .line 88
    sget-object v2, Lyjn;->c:[B

    .line 89
    .line 90
    check-cast p0, Lyjp;

    .line 91
    .line 92
    iget-object v3, p0, Lyjp;->c:Ljava/lang/String;

    .line 93
    .line 94
    iget-object v5, p0, Lyjp;->b:Ljava/security/PublicKey;

    .line 95
    .line 96
    invoke-static {v3}, Lvj$$ExternalSyntheticApiModelOutline0;->m(Ljava/lang/String;)Landroid/crypto/hpke/Hpke;

    .line 97
    .line 98
    .line 99
    move-result-object v3

    .line 100
    sget-object v6, Lyjp;->a:[B

    .line 101
    .line 102
    invoke-static {v3, v5, v2, v1, v6}, Lvj$$ExternalSyntheticApiModelOutline0;->m(Landroid/crypto/hpke/Hpke;Ljava/security/PublicKey;[B[B[B)Landroid/crypto/hpke/Message;

    .line 103
    .line 104
    .line 105
    move-result-object v3

    .line 106
    invoke-static {v3}, Lvj$$ExternalSyntheticApiModelOutline0;->m(Landroid/crypto/hpke/Message;)[B

    .line 107
    .line 108
    .line 109
    move-result-object v5

    .line 110
    array-length v6, v5

    .line 111
    iget v7, p0, Lyjp;->d:I

    .line 112
    .line 113
    if-ne v6, v7, :cond_0

    .line 114
    .line 115
    iget-object p0, p0, Lyjp;->e:[B

    .line 116
    .line 117
    invoke-static {v3}, Lvj$$ExternalSyntheticApiModelOutline0;->m$1(Landroid/crypto/hpke/Message;)[B

    .line 118
    .line 119
    .line 120
    move-result-object v3

    .line 121
    const/4 v6, 0x3

    .line 122
    new-array v6, v6, [[B

    .line 123
    .line 124
    const/4 v7, 0x0

    .line 125
    aput-object p0, v6, v7

    .line 126
    .line 127
    aput-object v5, v6, v0

    .line 128
    .line 129
    const/4 p0, 0x2

    .line 130
    aput-object v3, v6, p0

    .line 131
    .line 132
    invoke-static {v6}, Ltri;->t([[B)[B

    .line 133
    .line 134
    .line 135
    move-result-object p0

    .line 136
    invoke-virtual {v4, p0, v2}, Lyjn;->a([B[B)[B

    .line 137
    .line 138
    .line 139
    move-result-object p0

    .line 140
    invoke-static {p0, v1}, Ljava/util/Arrays;->equals([B[B)Z

    .line 141
    .line 142
    .line 143
    move-result p0

    .line 144
    if-nez p0, :cond_8

    .line 145
    .line 146
    new-instance p0, Ljava/security/GeneralSecurityException;

    .line 147
    .line 148
    const-string v0, "Public key and private key do not match, cannot create HybridDecrypt instance"

    .line 149
    .line 150
    invoke-direct {p0, v0}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 151
    .line 152
    .line 153
    throw p0

    .line 154
    :cond_0
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 155
    .line 156
    const-string v0, "Encapsulated key has wrong length"

    .line 157
    .line 158
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 159
    .line 160
    .line 161
    throw p0

    .line 162
    :cond_1
    new-instance p0, Ljava/security/GeneralSecurityException;

    .line 163
    .line 164
    const-string v0, "Can\'t use X-Wing as Conscrypt is not available"

    .line 165
    .line 166
    invoke-direct {p0, v0}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 167
    .line 168
    .line 169
    throw p0

    .line 170
    :cond_2
    new-instance p0, Ljava/security/GeneralSecurityException;

    .line 171
    .line 172
    const-string v0, "Can\'t use X-Wing, as we might be in FIPS mode, Conscrypt is not available, or platform does not support X-Wing."

    .line 173
    .line 174
    invoke-direct {p0, v0}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 175
    .line 176
    .line 177
    throw p0

    .line 178
    :cond_3
    invoke-static {v2}, Lsxc;->e(Lyic;)Lyjb;

    .line 179
    .line 180
    .line 181
    move-result-object v5

    .line 182
    iget-object v0, v1, Lyie;->b:Lyib;

    .line 183
    .line 184
    iget-object v1, v1, Lyie;->c:Lyhz;

    .line 185
    .line 186
    invoke-static {v0}, Lsxc;->j(Lyib;)Lwin;

    .line 187
    .line 188
    .line 189
    move-result-object v6

    .line 190
    invoke-static {v1}, Lsxc;->d(Lyhz;)Lyiy;

    .line 191
    .line 192
    .line 193
    move-result-object v7

    .line 194
    sget-object v0, Lyic;->f:Lyic;

    .line 195
    .line 196
    invoke-virtual {v2, v0}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 197
    .line 198
    .line 199
    move-result v1

    .line 200
    const-string v3, "Unrecognized or not NIST HPKE KEM identifier"

    .line 201
    .line 202
    if-eqz v1, :cond_4

    .line 203
    .line 204
    const/16 v1, 0x20

    .line 205
    .line 206
    goto :goto_0

    .line 207
    :cond_4
    sget-object v1, Lyic;->a:Lyic;

    .line 208
    .line 209
    invoke-virtual {v2, v1}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 210
    .line 211
    .line 212
    move-result v1

    .line 213
    if-eqz v1, :cond_5

    .line 214
    .line 215
    const/16 v1, 0x41

    .line 216
    .line 217
    goto :goto_0

    .line 218
    :cond_5
    sget-object v1, Lyic;->b:Lyic;

    .line 219
    .line 220
    invoke-virtual {v2, v1}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 221
    .line 222
    .line 223
    move-result v1

    .line 224
    if-eqz v1, :cond_6

    .line 225
    .line 226
    const/16 v1, 0x61

    .line 227
    .line 228
    goto :goto_0

    .line 229
    :cond_6
    sget-object v1, Lyic;->c:Lyic;

    .line 230
    .line 231
    invoke-virtual {v2, v1}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 232
    .line 233
    .line 234
    move-result v1

    .line 235
    if-eqz v1, :cond_9

    .line 236
    .line 237
    const/16 v1, 0x85

    .line 238
    .line 239
    :goto_0
    move v8, v1

    .line 240
    invoke-virtual {p0}, Lyif;->d()Lyie;

    .line 241
    .line 242
    .line 243
    move-result-object v1

    .line 244
    iget-object v1, v1, Lyie;->a:Lyic;

    .line 245
    .line 246
    invoke-virtual {v1, v0}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 247
    .line 248
    .line 249
    move-result v0

    .line 250
    if-nez v0, :cond_7

    .line 251
    .line 252
    sget-object v0, Lyic;->a:Lyic;

    .line 253
    .line 254
    invoke-virtual {v1, v0}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 255
    .line 256
    .line 257
    move-result v0

    .line 258
    if-nez v0, :cond_7

    .line 259
    .line 260
    sget-object v0, Lyic;->b:Lyic;

    .line 261
    .line 262
    invoke-virtual {v1, v0}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 263
    .line 264
    .line 265
    move-result v0

    .line 266
    if-nez v0, :cond_7

    .line 267
    .line 268
    sget-object v0, Lyic;->c:Lyic;

    .line 269
    .line 270
    invoke-virtual {v1, v0}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 271
    .line 272
    .line 273
    move-result v0

    .line 274
    if-nez v0, :cond_7

    .line 275
    .line 276
    new-instance p0, Ljava/security/GeneralSecurityException;

    .line 277
    .line 278
    invoke-direct {p0, v3}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 279
    .line 280
    .line 281
    throw p0

    .line 282
    :cond_7
    iget-object v0, p0, Lyif;->b:Lwin;

    .line 283
    .line 284
    invoke-virtual {v0}, Lwin;->j()[B

    .line 285
    .line 286
    .line 287
    move-result-object v0

    .line 288
    invoke-static {v0}, Lypt;->b([B)Lypt;

    .line 289
    .line 290
    .line 291
    move-result-object v0

    .line 292
    iget-object v1, p0, Lyif;->a:Lyih;

    .line 293
    .line 294
    iget-object v1, v1, Lyih;->b:Lypt;

    .line 295
    .line 296
    new-instance v4, Lylb;

    .line 297
    .line 298
    invoke-direct {v4, v0, v1}, Lylb;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 299
    .line 300
    .line 301
    new-instance v3, Lyja;

    .line 302
    .line 303
    invoke-virtual {p0}, Lyip;->g()Lypt;

    .line 304
    .line 305
    .line 306
    move-result-object v9

    .line 307
    invoke-direct/range {v3 .. v9}, Lyja;-><init>(Lylb;Lyjb;Lwin;Lyiy;ILypt;)V

    .line 308
    .line 309
    .line 310
    move-object v4, v3

    .line 311
    :cond_8
    return-object v4

    .line 312
    :cond_9
    new-instance p0, Ljava/security/GeneralSecurityException;

    .line 313
    .line 314
    invoke-direct {p0, v3}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 315
    .line 316
    .line 317
    throw p0

    .line 318
    :cond_a
    new-instance p0, Ljava/security/GeneralSecurityException;

    .line 319
    .line 320
    const-string v0, "Cannot use HPKE in FIPS-mode."

    .line 321
    .line 322
    invoke-direct {p0, v0}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 323
    .line 324
    .line 325
    throw p0
.end method


# virtual methods
.method public final a([B[B)[B
    .locals 13

    .line 1
    array-length v1, p1

    .line 2
    iget-object v2, p0, Lyja;->e:[B

    .line 3
    .line 4
    array-length v4, v2

    .line 5
    iget v5, p0, Lyja;->d:I

    .line 6
    .line 7
    add-int/2addr v5, v4

    .line 8
    if-lt v1, v5, :cond_1

    .line 9
    .line 10
    invoke-static {v2, p1}, Lyls;->a([B[B)Z

    .line 11
    .line 12
    .line 13
    move-result v1

    .line 14
    if-eqz v1, :cond_0

    .line 15
    .line 16
    invoke-static {p1, v4, v5}, Ljava/util/Arrays;->copyOfRange([BII)[B

    .line 17
    .line 18
    .line 19
    move-result-object v1

    .line 20
    iget-object v2, p0, Lyja;->f:Lylb;

    .line 21
    .line 22
    iget-object v4, p0, Lyja;->b:Lyjb;

    .line 23
    .line 24
    iget-object v6, p0, Lyja;->g:Lwin;

    .line 25
    .line 26
    iget-object v0, p0, Lyja;->c:Lyiy;

    .line 27
    .line 28
    invoke-interface {v4, v1, v2}, Lyjb;->b([BLylb;)[B

    .line 29
    .line 30
    .line 31
    move-result-object v1

    .line 32
    invoke-interface {v4}, Lyjb;->a()[B

    .line 33
    .line 34
    .line 35
    move-result-object v2

    .line 36
    const/4 v4, 0x4

    .line 37
    new-array v4, v4, [[B

    .line 38
    .line 39
    const/4 v7, 0x1

    .line 40
    aput-object v2, v4, v7

    .line 41
    .line 42
    invoke-virtual {v6}, Lwin;->l()[B

    .line 43
    .line 44
    .line 45
    move-result-object v2

    .line 46
    const/4 v8, 0x2

    .line 47
    aput-object v2, v4, v8

    .line 48
    .line 49
    invoke-interface {v0}, Lyiy;->b()[B

    .line 50
    .line 51
    .line 52
    move-result-object v2

    .line 53
    const/4 v9, 0x3

    .line 54
    aput-object v2, v4, v9

    .line 55
    .line 56
    sget-object v2, Lyje;->m:[B

    .line 57
    .line 58
    const/4 v10, 0x0

    .line 59
    aput-object v2, v4, v10

    .line 60
    .line 61
    invoke-static {v4}, Ltri;->t([[B)[B

    .line 62
    .line 63
    .line 64
    move-result-object v2

    .line 65
    sget-object v4, Lyje;->l:[B

    .line 66
    .line 67
    sget-object v11, Lyiz;->a:[B

    .line 68
    .line 69
    const-string v12, "psk_id_hash"

    .line 70
    .line 71
    invoke-virtual {v6, v4, v11, v12, v2}, Lwin;->n([B[BLjava/lang/String;[B)[B

    .line 72
    .line 73
    .line 74
    move-result-object v12

    .line 75
    new-array v9, v9, [[B

    .line 76
    .line 77
    aput-object v12, v9, v7

    .line 78
    .line 79
    const-string v7, "info_hash"

    .line 80
    .line 81
    invoke-virtual {v6, v4, p2, v7, v2}, Lwin;->n([B[BLjava/lang/String;[B)[B

    .line 82
    .line 83
    .line 84
    move-result-object v4

    .line 85
    sget-object v7, Lyje;->a:[B

    .line 86
    .line 87
    aput-object v7, v9, v10

    .line 88
    .line 89
    aput-object v4, v9, v8

    .line 90
    .line 91
    invoke-static {v9}, Ltri;->t([[B)[B

    .line 92
    .line 93
    .line 94
    move-result-object v8

    .line 95
    const-string v4, "secret"

    .line 96
    .line 97
    invoke-virtual {v6, v1, v11, v4, v2}, Lwin;->n([B[BLjava/lang/String;[B)[B

    .line 98
    .line 99
    .line 100
    move-result-object v7

    .line 101
    invoke-interface {v0}, Lyiy;->a()I

    .line 102
    .line 103
    .line 104
    move-result v11

    .line 105
    const-string v9, "key"

    .line 106
    .line 107
    move-object v10, v2

    .line 108
    invoke-virtual/range {v6 .. v11}, Lwin;->m([B[BLjava/lang/String;[BI)[B

    .line 109
    .line 110
    .line 111
    move-result-object v1

    .line 112
    const-string v9, "base_nonce"

    .line 113
    .line 114
    const/16 v11, 0xc

    .line 115
    .line 116
    invoke-virtual/range {v6 .. v11}, Lwin;->m([B[BLjava/lang/String;[BI)[B

    .line 117
    .line 118
    .line 119
    move-result-object v2

    .line 120
    sget-object v4, Ljava/math/BigInteger;->ONE:Ljava/math/BigInteger;

    .line 121
    .line 122
    const/16 v6, 0x60

    .line 123
    .line 124
    invoke-virtual {v4, v6}, Ljava/math/BigInteger;->shiftLeft(I)Ljava/math/BigInteger;

    .line 125
    .line 126
    .line 127
    move-result-object v4

    .line 128
    sget-object v6, Ljava/math/BigInteger;->ONE:Ljava/math/BigInteger;

    .line 129
    .line 130
    invoke-virtual {v4, v6}, Ljava/math/BigInteger;->subtract(Ljava/math/BigInteger;)Ljava/math/BigInteger;

    .line 131
    .line 132
    .line 133
    move-result-object v4

    .line 134
    new-instance v6, Lyiz;

    .line 135
    .line 136
    invoke-direct {v6, v1, v2, v4, v0}, Lyiz;-><init>([B[BLjava/math/BigInteger;Lyiy;)V

    .line 137
    .line 138
    .line 139
    move v4, v5

    .line 140
    sget-object v5, Lyja;->a:[B

    .line 141
    .line 142
    invoke-virtual {v6}, Lyiz;->a()[B

    .line 143
    .line 144
    .line 145
    move-result-object v2

    .line 146
    iget-object v0, v6, Lyiz;->b:Lyiy;

    .line 147
    .line 148
    iget-object v1, v6, Lyiz;->c:[B

    .line 149
    .line 150
    move-object v3, p1

    .line 151
    invoke-interface/range {v0 .. v5}, Lyiy;->c([B[B[BI[B)[B

    .line 152
    .line 153
    .line 154
    move-result-object v0

    .line 155
    return-object v0

    .line 156
    :cond_0
    new-instance v0, Ljava/security/GeneralSecurityException;

    .line 157
    .line 158
    const-string v1, "Invalid ciphertext (output prefix mismatch)"

    .line 159
    .line 160
    invoke-direct {v0, v1}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 161
    .line 162
    .line 163
    throw v0

    .line 164
    :cond_1
    new-instance v0, Ljava/security/GeneralSecurityException;

    .line 165
    .line 166
    const-string v1, "Ciphertext is too short."

    .line 167
    .line 168
    invoke-direct {v0, v1}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 169
    .line 170
    .line 171
    throw v0
.end method
