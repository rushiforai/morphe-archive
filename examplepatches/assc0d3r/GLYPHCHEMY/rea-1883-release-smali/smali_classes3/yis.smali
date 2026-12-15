.class public final Lyis;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyiy;


# virtual methods
.method public final a()I
    .locals 0

    .line 1
    const/16 p0, 0x20

    .line 2
    .line 3
    return p0
.end method

.method public final b()[B
    .locals 0

    .line 1
    sget-object p0, Lyje;->k:[B

    .line 2
    .line 3
    return-object p0
.end method

.method public final c([B[B[BI[B)[B
    .locals 2

    .line 1
    array-length p0, p1

    .line 2
    const/16 v0, 0x20

    .line 3
    .line 4
    if-ne p0, v0, :cond_6

    .line 5
    .line 6
    invoke-static {}, Lygq;->e()Z

    .line 7
    .line 8
    .line 9
    move-result v1

    .line 10
    if-eqz v1, :cond_5

    .line 11
    .line 12
    invoke-static {}, Lygq;->d()Ljavax/crypto/Cipher;

    .line 13
    .line 14
    .line 15
    move-result-object p5

    .line 16
    invoke-virtual {p5}, Ljavax/crypto/Cipher;->getProvider()Ljava/security/Provider;

    .line 17
    .line 18
    .line 19
    move-result-object p5

    .line 20
    const/4 v1, 0x1

    .line 21
    invoke-static {v1}, Lsxc;->i(I)Z

    .line 22
    .line 23
    .line 24
    move-result v1

    .line 25
    if-eqz v1, :cond_4

    .line 26
    .line 27
    if-ne p0, v0, :cond_3

    .line 28
    .line 29
    new-instance p0, Ljavax/crypto/spec/SecretKeySpec;

    .line 30
    .line 31
    const-string v0, "ChaCha20"

    .line 32
    .line 33
    invoke-direct {p0, p1, v0}, Ljavax/crypto/spec/SecretKeySpec;-><init>([BLjava/lang/String;)V

    .line 34
    .line 35
    .line 36
    if-eqz p3, :cond_2

    .line 37
    .line 38
    array-length p1, p2

    .line 39
    const/16 v0, 0xc

    .line 40
    .line 41
    if-ne p1, v0, :cond_1

    .line 42
    .line 43
    array-length p1, p3

    .line 44
    add-int/lit8 v0, p4, 0x10

    .line 45
    .line 46
    if-lt p1, v0, :cond_0

    .line 47
    .line 48
    new-instance v0, Ljavax/crypto/spec/IvParameterSpec;

    .line 49
    .line 50
    invoke-direct {v0, p2}, Ljavax/crypto/spec/IvParameterSpec;-><init>([B)V

    .line 51
    .line 52
    .line 53
    const-string p2, "ChaCha20-Poly1305"

    .line 54
    .line 55
    invoke-static {p2, p5}, Ljavax/crypto/Cipher;->getInstance(Ljava/lang/String;Ljava/security/Provider;)Ljavax/crypto/Cipher;

    .line 56
    .line 57
    .line 58
    move-result-object p2

    .line 59
    const/4 p5, 0x2

    .line 60
    invoke-virtual {p2, p5, p0, v0}, Ljavax/crypto/Cipher;->init(ILjava/security/Key;Ljava/security/spec/AlgorithmParameterSpec;)V

    .line 61
    .line 62
    .line 63
    sub-int/2addr p1, p4

    .line 64
    invoke-virtual {p2, p3, p4, p1}, Ljavax/crypto/Cipher;->doFinal([BII)[B

    .line 65
    .line 66
    .line 67
    move-result-object p0

    .line 68
    return-object p0

    .line 69
    :cond_0
    new-instance p0, Ljava/security/GeneralSecurityException;

    .line 70
    .line 71
    const-string p1, "ciphertext too short"

    .line 72
    .line 73
    invoke-direct {p0, p1}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 74
    .line 75
    .line 76
    throw p0

    .line 77
    :cond_1
    new-instance p0, Ljava/security/GeneralSecurityException;

    .line 78
    .line 79
    const-string p1, "nonce length must be 12 bytes."

    .line 80
    .line 81
    invoke-direct {p0, p1}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 82
    .line 83
    .line 84
    throw p0

    .line 85
    :cond_2
    new-instance p0, Ljava/lang/NullPointerException;

    .line 86
    .line 87
    const-string p1, "ciphertext is null"

    .line 88
    .line 89
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 90
    .line 91
    .line 92
    throw p0

    .line 93
    :cond_3
    new-instance p0, Ljava/security/InvalidKeyException;

    .line 94
    .line 95
    const-string p1, "The key length in bytes must be 32."

    .line 96
    .line 97
    invoke-direct {p0, p1}, Ljava/security/InvalidKeyException;-><init>(Ljava/lang/String;)V

    .line 98
    .line 99
    .line 100
    throw p0

    .line 101
    :cond_4
    new-instance p0, Ljava/security/GeneralSecurityException;

    .line 102
    .line 103
    const-string p1, "Can not use ChaCha20Poly1305 in FIPS-mode."

    .line 104
    .line 105
    invoke-direct {p0, p1}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 106
    .line 107
    .line 108
    throw p0

    .line 109
    :cond_5
    array-length p0, p3

    .line 110
    invoke-static {p3, p4, p0}, Ljava/util/Arrays;->copyOfRange([BII)[B

    .line 111
    .line 112
    .line 113
    move-result-object p0

    .line 114
    new-instance p3, Lygv;

    .line 115
    .line 116
    invoke-direct {p3, p1}, Lygw;-><init>([B)V

    .line 117
    .line 118
    .line 119
    invoke-static {p0}, Ljava/nio/ByteBuffer;->wrap([B)Ljava/nio/ByteBuffer;

    .line 120
    .line 121
    .line 122
    move-result-object p0

    .line 123
    invoke-virtual {p3, p0, p2, p5}, Lygw;->b(Ljava/nio/ByteBuffer;[B[B)[B

    .line 124
    .line 125
    .line 126
    move-result-object p0

    .line 127
    return-object p0

    .line 128
    :cond_6
    new-instance p0, Ljava/security/InvalidAlgorithmParameterException;

    .line 129
    .line 130
    const-string p1, "Unexpected key length: 32"

    .line 131
    .line 132
    invoke-direct {p0, p1}, Ljava/security/InvalidAlgorithmParameterException;-><init>(Ljava/lang/String;)V

    .line 133
    .line 134
    .line 135
    throw p0
.end method
