.class public final Lymu;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lymq;


# static fields
.field private static final a:Ljava/lang/ThreadLocal;


# instance fields
.field private final b:Ljavax/crypto/SecretKey;

.field private final c:[B

.field private final d:[B


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Lymt;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/ThreadLocal;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lymu;->a:Ljava/lang/ThreadLocal;

    .line 7
    .line 8
    return-void
.end method

.method public constructor <init>([B)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    array-length v0, p1

    .line 5
    invoke-static {v0}, Lyps;->a(I)V

    .line 6
    .line 7
    .line 8
    new-instance v0, Ljavax/crypto/spec/SecretKeySpec;

    .line 9
    .line 10
    const-string v1, "AES"

    .line 11
    .line 12
    invoke-direct {v0, p1, v1}, Ljavax/crypto/spec/SecretKeySpec;-><init>([BLjava/lang/String;)V

    .line 13
    .line 14
    .line 15
    iput-object v0, p0, Lymu;->b:Ljavax/crypto/SecretKey;

    .line 16
    .line 17
    invoke-static {}, Lymu;->b()Ljavax/crypto/Cipher;

    .line 18
    .line 19
    .line 20
    move-result-object p1

    .line 21
    const/4 v1, 0x1

    .line 22
    invoke-virtual {p1, v1, v0}, Ljavax/crypto/Cipher;->init(ILjava/security/Key;)V

    .line 23
    .line 24
    .line 25
    const/16 v0, 0x10

    .line 26
    .line 27
    new-array v0, v0, [B

    .line 28
    .line 29
    invoke-virtual {p1, v0}, Ljavax/crypto/Cipher;->doFinal([B)[B

    .line 30
    .line 31
    .line 32
    move-result-object p1

    .line 33
    invoke-static {p1}, Ltri;->z([B)[B

    .line 34
    .line 35
    .line 36
    move-result-object p1

    .line 37
    iput-object p1, p0, Lymu;->c:[B

    .line 38
    .line 39
    invoke-static {p1}, Ltri;->z([B)[B

    .line 40
    .line 41
    .line 42
    move-result-object p1

    .line 43
    iput-object p1, p0, Lymu;->d:[B

    .line 44
    .line 45
    return-void
.end method

.method private static b()Ljavax/crypto/Cipher;
    .locals 2

    .line 1
    const/4 v0, 0x1

    .line 2
    invoke-static {v0}, Lsxc;->i(I)Z

    .line 3
    .line 4
    .line 5
    move-result v0

    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    sget-object v0, Lymu;->a:Ljava/lang/ThreadLocal;

    .line 9
    .line 10
    invoke-virtual {v0}, Ljava/lang/ThreadLocal;->get()Ljava/lang/Object;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    check-cast v0, Ljavax/crypto/Cipher;

    .line 15
    .line 16
    return-object v0

    .line 17
    :cond_0
    new-instance v0, Ljava/security/GeneralSecurityException;

    .line 18
    .line 19
    const-string v1, "Can not use AES-CMAC in FIPS-mode."

    .line 20
    .line 21
    invoke-direct {v0, v1}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 22
    .line 23
    .line 24
    throw v0
.end method

.method private static c([B[BI[B)V
    .locals 3

    .line 1
    const/4 v0, 0x0

    .line 2
    :goto_0
    const/16 v1, 0x10

    .line 3
    .line 4
    if-ge v0, v1, :cond_0

    .line 5
    .line 6
    aget-byte v1, p0, v0

    .line 7
    .line 8
    add-int v2, v0, p2

    .line 9
    .line 10
    aget-byte v2, p1, v2

    .line 11
    .line 12
    xor-int/2addr v1, v2

    .line 13
    int-to-byte v1, v1

    .line 14
    aput-byte v1, p3, v0

    .line 15
    .line 16
    add-int/lit8 v0, v0, 0x1

    .line 17
    .line 18
    goto :goto_0

    .line 19
    :cond_0
    return-void
.end method


# virtual methods
.method public final a([BI)[B
    .locals 9

    .line 1
    const/16 v0, 0x10

    .line 2
    .line 3
    if-gt p2, v0, :cond_6

    .line 4
    .line 5
    iget-object v1, p0, Lymu;->b:Ljavax/crypto/SecretKey;

    .line 6
    .line 7
    invoke-static {}, Lymu;->b()Ljavax/crypto/Cipher;

    .line 8
    .line 9
    .line 10
    move-result-object v2

    .line 11
    const/4 v3, 0x1

    .line 12
    invoke-virtual {v2, v3, v1}, Ljavax/crypto/Cipher;->init(ILjava/security/Key;)V

    .line 13
    .line 14
    .line 15
    array-length v1, p1

    .line 16
    if-eqz v1, :cond_0

    .line 17
    .line 18
    add-int/lit8 v4, v1, -0x1

    .line 19
    .line 20
    shr-int/lit8 v4, v4, 0x4

    .line 21
    .line 22
    add-int/2addr v3, v4

    .line 23
    :cond_0
    add-int/lit8 v4, v3, -0x1

    .line 24
    .line 25
    shl-int/lit8 v5, v4, 0x4

    .line 26
    .line 27
    shl-int/lit8 v3, v3, 0x4

    .line 28
    .line 29
    if-ne v3, v1, :cond_1

    .line 30
    .line 31
    iget-object p0, p0, Lymu;->c:[B

    .line 32
    .line 33
    invoke-static {p1, v5, p0, v0}, Ltri;->v([BI[BI)[B

    .line 34
    .line 35
    .line 36
    move-result-object p0

    .line 37
    goto :goto_0

    .line 38
    :cond_1
    invoke-static {p1, v5, v1}, Ljava/util/Arrays;->copyOfRange([BII)[B

    .line 39
    .line 40
    .line 41
    move-result-object v1

    .line 42
    invoke-static {v1}, Ltri;->y([B)[B

    .line 43
    .line 44
    .line 45
    move-result-object v1

    .line 46
    iget-object p0, p0, Lymu;->d:[B

    .line 47
    .line 48
    invoke-static {v1, p0}, Ltri;->u([B[B)[B

    .line 49
    .line 50
    .line 51
    move-result-object p0

    .line 52
    :goto_0
    new-array v1, v0, [B

    .line 53
    .line 54
    new-array v3, v0, [B

    .line 55
    .line 56
    const/4 v5, 0x0

    .line 57
    move v6, v5

    .line 58
    :goto_1
    const-string v7, "Cipher didn\'t write full block"

    .line 59
    .line 60
    if-ge v6, v4, :cond_3

    .line 61
    .line 62
    shl-int/lit8 v8, v6, 0x4

    .line 63
    .line 64
    invoke-static {v1, p1, v8, v3}, Lymu;->c([B[BI[B)V

    .line 65
    .line 66
    .line 67
    invoke-virtual {v2, v3, v5, v0, v1}, Ljavax/crypto/Cipher;->doFinal([BII[B)I

    .line 68
    .line 69
    .line 70
    move-result v8

    .line 71
    if-ne v8, v0, :cond_2

    .line 72
    .line 73
    add-int/lit8 v6, v6, 0x1

    .line 74
    .line 75
    goto :goto_1

    .line 76
    :cond_2
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 77
    .line 78
    invoke-direct {p0, v7}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 79
    .line 80
    .line 81
    throw p0

    .line 82
    :cond_3
    invoke-static {v1, p0, v5, v3}, Lymu;->c([B[BI[B)V

    .line 83
    .line 84
    .line 85
    invoke-virtual {v2, v3, v5, v0, v1}, Ljavax/crypto/Cipher;->doFinal([BII[B)I

    .line 86
    .line 87
    .line 88
    move-result p0

    .line 89
    if-ne p0, v0, :cond_5

    .line 90
    .line 91
    if-ne p2, v0, :cond_4

    .line 92
    .line 93
    return-object v1

    .line 94
    :cond_4
    invoke-static {v1, p2}, Ljava/util/Arrays;->copyOf([BI)[B

    .line 95
    .line 96
    .line 97
    move-result-object p0

    .line 98
    return-object p0

    .line 99
    :cond_5
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 100
    .line 101
    invoke-direct {p0, v7}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 102
    .line 103
    .line 104
    throw p0

    .line 105
    :cond_6
    new-instance p0, Ljava/security/InvalidAlgorithmParameterException;

    .line 106
    .line 107
    const-string p1, "outputLength too large, max is 16 bytes"

    .line 108
    .line 109
    invoke-direct {p0, p1}, Ljava/security/InvalidAlgorithmParameterException;-><init>(Ljava/lang/String;)V

    .line 110
    .line 111
    .line 112
    throw p0
.end method
