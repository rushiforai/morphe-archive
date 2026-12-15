.class public final Lype;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lydd;


# instance fields
.field private final a:Ljava/security/interfaces/ECPrivateKey;

.field private final b:Ljava/lang/String;

.field private final c:[B

.field private final d:Lyph;

.field private final e:Lyiv;

.field private final f:[B

.field private final g:Lwin;


# direct methods
.method private constructor <init>(Ljava/security/interfaces/ECPrivateKey;[BLjava/lang/String;Lyph;Lyiv;[B)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lype;->a:Ljava/security/interfaces/ECPrivateKey;

    .line 5
    .line 6
    new-instance v0, Lwin;

    .line 7
    .line 8
    invoke-direct {v0, p1}, Lwin;-><init>(Ljava/lang/Object;)V

    .line 9
    .line 10
    .line 11
    iput-object v0, p0, Lype;->g:Lwin;

    .line 12
    .line 13
    iput-object p2, p0, Lype;->c:[B

    .line 14
    .line 15
    iput-object p3, p0, Lype;->b:Ljava/lang/String;

    .line 16
    .line 17
    iput-object p4, p0, Lype;->d:Lyph;

    .line 18
    .line 19
    iput-object p5, p0, Lype;->e:Lyiv;

    .line 20
    .line 21
    iput-object p6, p0, Lype;->f:[B

    .line 22
    .line 23
    return-void
.end method

.method public static b(Lyhx;)Lydd;
    .locals 7

    .line 1
    const/4 v0, 0x1

    .line 2
    invoke-static {v0}, Lsxc;->i(I)Z

    .line 3
    .line 4
    .line 5
    move-result v0

    .line 6
    if-eqz v0, :cond_1

    .line 7
    .line 8
    sget-object v0, Lypf;->a:Lylb;

    .line 9
    .line 10
    invoke-virtual {p0}, Lyhx;->d()Lyhw;

    .line 11
    .line 12
    .line 13
    move-result-object v1

    .line 14
    iget-object v1, v1, Lyhw;->b:Lyhs;

    .line 15
    .line 16
    invoke-virtual {v0, v1}, Lylb;->a(Ljava/lang/Object;)Ljava/lang/Enum;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    check-cast v0, Lypg;

    .line 21
    .line 22
    iget-object v1, p0, Lyhx;->c:Lwin;

    .line 23
    .line 24
    iget-object v1, v1, Lwin;->a:Ljava/lang/Object;

    .line 25
    .line 26
    check-cast v1, Ljava/math/BigInteger;

    .line 27
    .line 28
    invoke-static {v1}, Ltre;->E(Ljava/math/BigInteger;)[B

    .line 29
    .line 30
    .line 31
    move-result-object v1

    .line 32
    invoke-static {v0, v1}, Ltri;->n(Lypg;[B)Ljava/security/interfaces/ECPrivateKey;

    .line 33
    .line 34
    .line 35
    move-result-object v1

    .line 36
    const/4 v0, 0x0

    .line 37
    new-array v0, v0, [B

    .line 38
    .line 39
    invoke-virtual {p0}, Lyhx;->d()Lyhw;

    .line 40
    .line 41
    .line 42
    move-result-object v2

    .line 43
    iget-object v2, v2, Lyhw;->g:Lypt;

    .line 44
    .line 45
    if-eqz v2, :cond_0

    .line 46
    .line 47
    invoke-virtual {p0}, Lyhx;->d()Lyhw;

    .line 48
    .line 49
    .line 50
    move-result-object v0

    .line 51
    iget-object v0, v0, Lyhw;->g:Lypt;

    .line 52
    .line 53
    invoke-virtual {v0}, Lypt;->c()[B

    .line 54
    .line 55
    .line 56
    move-result-object v0

    .line 57
    :cond_0
    move-object v2, v0

    .line 58
    new-instance v0, Lype;

    .line 59
    .line 60
    invoke-virtual {p0}, Lyhx;->d()Lyhw;

    .line 61
    .line 62
    .line 63
    move-result-object v3

    .line 64
    iget-object v3, v3, Lyhw;->c:Lyht;

    .line 65
    .line 66
    invoke-static {v3}, Lypf;->b(Lyht;)Ljava/lang/String;

    .line 67
    .line 68
    .line 69
    move-result-object v3

    .line 70
    sget-object v4, Lypf;->b:Lylb;

    .line 71
    .line 72
    invoke-virtual {p0}, Lyhx;->d()Lyhw;

    .line 73
    .line 74
    .line 75
    move-result-object v5

    .line 76
    iget-object v5, v5, Lyhw;->d:Lyhu;

    .line 77
    .line 78
    invoke-virtual {v4, v5}, Lylb;->a(Ljava/lang/Object;)Ljava/lang/Enum;

    .line 79
    .line 80
    .line 81
    move-result-object v4

    .line 82
    check-cast v4, Lyph;

    .line 83
    .line 84
    invoke-virtual {p0}, Lyhx;->d()Lyhw;

    .line 85
    .line 86
    .line 87
    move-result-object v5

    .line 88
    invoke-static {v5}, Lyiw;->a(Lyhw;)Lyiv;

    .line 89
    .line 90
    .line 91
    move-result-object v5

    .line 92
    invoke-virtual {p0}, Lyip;->g()Lypt;

    .line 93
    .line 94
    .line 95
    move-result-object p0

    .line 96
    invoke-virtual {p0}, Lypt;->c()[B

    .line 97
    .line 98
    .line 99
    move-result-object v6

    .line 100
    invoke-direct/range {v0 .. v6}, Lype;-><init>(Ljava/security/interfaces/ECPrivateKey;[BLjava/lang/String;Lyph;Lyiv;[B)V

    .line 101
    .line 102
    .line 103
    return-object v0

    .line 104
    :cond_1
    new-instance p0, Ljava/security/GeneralSecurityException;

    .line 105
    .line 106
    const-string v0, "Cannot use ECIES in FIPS-mode."

    .line 107
    .line 108
    invoke-direct {p0, v0}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 109
    .line 110
    .line 111
    throw p0
.end method


# virtual methods
.method public final a([B[B)[B
    .locals 10

    .line 1
    iget-object v0, p0, Lype;->f:[B

    .line 2
    .line 3
    invoke-static {v0, p1}, Lyls;->a([B[B)Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    if-eqz v1, :cond_7

    .line 8
    .line 9
    iget-object v1, p0, Lype;->a:Ljava/security/interfaces/ECPrivateKey;

    .line 10
    .line 11
    invoke-interface {v1}, Ljava/security/interfaces/ECPrivateKey;->getParams()Ljava/security/spec/ECParameterSpec;

    .line 12
    .line 13
    .line 14
    move-result-object v1

    .line 15
    invoke-virtual {v1}, Ljava/security/spec/ECParameterSpec;->getCurve()Ljava/security/spec/EllipticCurve;

    .line 16
    .line 17
    .line 18
    move-result-object v1

    .line 19
    iget-object v2, p0, Lype;->d:Lyph;

    .line 20
    .line 21
    invoke-static {v1}, Ltri;->l(Ljava/security/spec/EllipticCurve;)I

    .line 22
    .line 23
    .line 24
    move-result v1

    .line 25
    add-int/lit8 v1, v1, 0x7

    .line 26
    .line 27
    div-int/lit8 v1, v1, 0x8

    .line 28
    .line 29
    invoke-virtual {v2}, Lyph;->ordinal()I

    .line 30
    .line 31
    .line 32
    move-result v3

    .line 33
    const/4 v4, 0x2

    .line 34
    const/4 v5, 0x1

    .line 35
    if-eqz v3, :cond_1

    .line 36
    .line 37
    if-eq v3, v5, :cond_2

    .line 38
    .line 39
    if-ne v3, v4, :cond_0

    .line 40
    .line 41
    shl-int/2addr v1, v5

    .line 42
    goto :goto_0

    .line 43
    :cond_0
    new-instance p0, Ljava/security/GeneralSecurityException;

    .line 44
    .line 45
    const-string p1, "unknown EC point format"

    .line 46
    .line 47
    invoke-direct {p0, p1}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 48
    .line 49
    .line 50
    throw p0

    .line 51
    :cond_1
    shl-int/2addr v1, v5

    .line 52
    :cond_2
    add-int/2addr v1, v5

    .line 53
    :goto_0
    array-length v0, v0

    .line 54
    array-length v3, p1

    .line 55
    add-int/2addr v1, v0

    .line 56
    if-lt v3, v1, :cond_6

    .line 57
    .line 58
    invoke-static {p1, v0, v1}, Ljava/util/Arrays;->copyOfRange([BII)[B

    .line 59
    .line 60
    .line 61
    move-result-object v0

    .line 62
    iget-object v3, p0, Lype;->g:Lwin;

    .line 63
    .line 64
    iget-object v6, p0, Lype;->b:Ljava/lang/String;

    .line 65
    .line 66
    iget-object v7, p0, Lype;->c:[B

    .line 67
    .line 68
    iget-object p0, p0, Lype;->e:Lyiv;

    .line 69
    .line 70
    invoke-interface {p0}, Lyiv;->a()I

    .line 71
    .line 72
    .line 73
    move-result v8

    .line 74
    iget-object v3, v3, Lwin;->a:Ljava/lang/Object;

    .line 75
    .line 76
    invoke-interface {v3}, Ljava/security/interfaces/ECPrivateKey;->getParams()Ljava/security/spec/ECParameterSpec;

    .line 77
    .line 78
    .line 79
    move-result-object v9

    .line 80
    invoke-static {v9, v2, v0}, Ltri;->o(Ljava/security/spec/ECParameterSpec;Lyph;[B)Ljava/security/interfaces/ECPublicKey;

    .line 81
    .line 82
    .line 83
    move-result-object v2

    .line 84
    new-array v4, v4, [[B

    .line 85
    .line 86
    const/4 v9, 0x0

    .line 87
    aput-object v0, v4, v9

    .line 88
    .line 89
    invoke-static {v3, v2}, Ltri;->r(Ljava/security/interfaces/ECPrivateKey;Ljava/security/interfaces/ECPublicKey;)[B

    .line 90
    .line 91
    .line 92
    move-result-object v0

    .line 93
    aput-object v0, v4, v5

    .line 94
    .line 95
    invoke-static {v4}, Ltri;->t([[B)[B

    .line 96
    .line 97
    .line 98
    move-result-object v0

    .line 99
    sget-object v2, Lypj;->b:Lypj;

    .line 100
    .line 101
    invoke-virtual {v2, v6}, Lypj;->a(Ljava/lang/String;)Ljava/lang/Object;

    .line 102
    .line 103
    .line 104
    move-result-object v2

    .line 105
    check-cast v2, Ljavax/crypto/Mac;

    .line 106
    .line 107
    invoke-virtual {v2}, Ljavax/crypto/Mac;->getMacLength()I

    .line 108
    .line 109
    .line 110
    move-result v3

    .line 111
    mul-int/lit16 v3, v3, 0xff

    .line 112
    .line 113
    if-gt v8, v3, :cond_5

    .line 114
    .line 115
    array-length v3, v7

    .line 116
    if-nez v3, :cond_3

    .line 117
    .line 118
    new-instance v3, Ljavax/crypto/spec/SecretKeySpec;

    .line 119
    .line 120
    invoke-virtual {v2}, Ljavax/crypto/Mac;->getMacLength()I

    .line 121
    .line 122
    .line 123
    move-result v4

    .line 124
    new-array v4, v4, [B

    .line 125
    .line 126
    invoke-direct {v3, v4, v6}, Ljavax/crypto/spec/SecretKeySpec;-><init>([BLjava/lang/String;)V

    .line 127
    .line 128
    .line 129
    invoke-virtual {v2, v3}, Ljavax/crypto/Mac;->init(Ljava/security/Key;)V

    .line 130
    .line 131
    .line 132
    goto :goto_1

    .line 133
    :cond_3
    new-instance v3, Ljavax/crypto/spec/SecretKeySpec;

    .line 134
    .line 135
    invoke-direct {v3, v7, v6}, Ljavax/crypto/spec/SecretKeySpec;-><init>([BLjava/lang/String;)V

    .line 136
    .line 137
    .line 138
    invoke-virtual {v2, v3}, Ljavax/crypto/Mac;->init(Ljava/security/Key;)V

    .line 139
    .line 140
    .line 141
    :goto_1
    invoke-virtual {v2, v0}, Ljavax/crypto/Mac;->doFinal([B)[B

    .line 142
    .line 143
    .line 144
    move-result-object v0

    .line 145
    new-array v3, v8, [B

    .line 146
    .line 147
    new-instance v4, Ljavax/crypto/spec/SecretKeySpec;

    .line 148
    .line 149
    invoke-direct {v4, v0, v6}, Ljavax/crypto/spec/SecretKeySpec;-><init>([BLjava/lang/String;)V

    .line 150
    .line 151
    .line 152
    invoke-virtual {v2, v4}, Ljavax/crypto/Mac;->init(Ljava/security/Key;)V

    .line 153
    .line 154
    .line 155
    new-array v0, v9, [B

    .line 156
    .line 157
    move v4, v9

    .line 158
    :goto_2
    invoke-virtual {v2, v0}, Ljavax/crypto/Mac;->update([B)V

    .line 159
    .line 160
    .line 161
    invoke-virtual {v2, p2}, Ljavax/crypto/Mac;->update([B)V

    .line 162
    .line 163
    .line 164
    int-to-byte v0, v5

    .line 165
    invoke-virtual {v2, v0}, Ljavax/crypto/Mac;->update(B)V

    .line 166
    .line 167
    .line 168
    invoke-virtual {v2}, Ljavax/crypto/Mac;->doFinal()[B

    .line 169
    .line 170
    .line 171
    move-result-object v0

    .line 172
    array-length v6, v0

    .line 173
    add-int v7, v4, v6

    .line 174
    .line 175
    if-ge v7, v8, :cond_4

    .line 176
    .line 177
    invoke-static {v0, v9, v3, v4, v6}, Ljava/lang/System;->arraycopy(Ljava/lang/Object;ILjava/lang/Object;II)V

    .line 178
    .line 179
    .line 180
    add-int/lit8 v5, v5, 0x1

    .line 181
    .line 182
    move v4, v7

    .line 183
    goto :goto_2

    .line 184
    :cond_4
    sub-int/2addr v8, v4

    .line 185
    invoke-static {v0, v9, v3, v4, v8}, Ljava/lang/System;->arraycopy(Ljava/lang/Object;ILjava/lang/Object;II)V

    .line 186
    .line 187
    .line 188
    invoke-interface {p0, v3, p1, v1}, Lyiv;->b([B[BI)[B

    .line 189
    .line 190
    .line 191
    move-result-object p0

    .line 192
    return-object p0

    .line 193
    :cond_5
    new-instance p0, Ljava/security/GeneralSecurityException;

    .line 194
    .line 195
    const-string p1, "size too large"

    .line 196
    .line 197
    invoke-direct {p0, p1}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 198
    .line 199
    .line 200
    throw p0

    .line 201
    :cond_6
    new-instance p0, Ljava/security/GeneralSecurityException;

    .line 202
    .line 203
    const-string p1, "ciphertext too short"

    .line 204
    .line 205
    invoke-direct {p0, p1}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 206
    .line 207
    .line 208
    throw p0

    .line 209
    :cond_7
    new-instance p0, Ljava/security/GeneralSecurityException;

    .line 210
    .line 211
    const-string p1, "Invalid ciphertext (output prefix mismatch)"

    .line 212
    .line 213
    invoke-direct {p0, p1}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 214
    .line 215
    .line 216
    throw p0
.end method
