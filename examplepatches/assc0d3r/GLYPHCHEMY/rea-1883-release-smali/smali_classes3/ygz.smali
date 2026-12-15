.class public final Lygz;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lycz;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method public constructor <init>(I)V
    .locals 0

    .line 41
    iput p1, p0, Lygz;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>([BI)V
    .locals 0

    .line 35
    iput p2, p0, Lygz;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    array-length p0, p1

    if-eqz p0, :cond_0

    const/4 p1, 0x5

    if-eq p0, p1, :cond_0

    new-instance p0, Ljava/lang/IllegalArgumentException;

    const-string p1, "identifier has an invalid length"

    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    throw p0

    :cond_0
    return-void
.end method

.method private constructor <init>([BI[B)V
    .locals 0

    .line 1
    iput p2, p0, Lygz;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    const/4 p0, 0x1

    .line 7
    invoke-static {p0}, Lsxc;->i(I)Z

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    if-eqz p0, :cond_1

    .line 12
    .line 13
    array-length p0, p1

    .line 14
    const/16 p1, 0x20

    .line 15
    .line 16
    if-ne p0, p1, :cond_0

    .line 17
    .line 18
    return-void

    .line 19
    :cond_0
    new-instance p0, Ljava/security/InvalidKeyException;

    .line 20
    .line 21
    const-string p1, "The key length in bytes must be 32."

    .line 22
    .line 23
    invoke-direct {p0, p1}, Ljava/security/InvalidKeyException;-><init>(Ljava/lang/String;)V

    .line 24
    .line 25
    .line 26
    throw p0

    .line 27
    :cond_1
    new-instance p0, Ljava/security/GeneralSecurityException;

    .line 28
    .line 29
    const-string p1, "Can not use ChaCha20Poly1305 in FIPS-mode."

    .line 30
    .line 31
    invoke-direct {p0, p1}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 32
    .line 33
    .line 34
    throw p0
.end method

.method private constructor <init>([BI[C)V
    .locals 0

    .line 46
    iput p2, p0, Lygz;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    new-instance p0, Lygv;

    invoke-direct {p0, p1}, Lygw;-><init>([B)V

    return-void
.end method

.method private constructor <init>([BI[S)V
    .locals 0

    .line 47
    iput p2, p0, Lygz;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    new-instance p0, Lygy;

    invoke-direct {p0, p1}, Lygw;-><init>([B)V

    return-void
.end method

.method private constructor <init>([BLypt;I)V
    .locals 0

    .line 36
    iput p3, p0, Lygz;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    array-length p0, p1

    invoke-static {p0}, Lymp;->b(I)Lymp;

    move-result-object p0

    .line 37
    invoke-static {p1}, Lwin;->w([B)Lwin;

    move-result-object p1

    .line 38
    invoke-static {p0, p1}, Lymo;->c(Lymp;Lwin;)Lymo;

    move-result-object p0

    .line 39
    invoke-static {p0}, Lypo;->b(Lymo;)Lymq;

    .line 40
    invoke-virtual {p2}, Lypt;->c()[B

    return-void
.end method

.method private constructor <init>([BLypt;I[B)V
    .locals 0

    .line 42
    iput p3, p0, Lygz;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    const/4 p0, 0x2

    invoke-static {p0}, Lsxc;->i(I)Z

    move-result p0

    if-eqz p0, :cond_0

    .line 43
    invoke-static {p1}, Lygm;->b([B)Ljavax/crypto/SecretKey;

    .line 44
    invoke-virtual {p2}, Lypt;->c()[B

    return-void

    .line 45
    :cond_0
    new-instance p0, Ljava/security/GeneralSecurityException;

    const-string p1, "Can not use AES-GCM in FIPS-mode, as BoringCrypto module is not available."

    invoke-direct {p0, p1}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    throw p0
.end method

.method public static c(Lypt;)Lycz;
    .locals 2

    .line 1
    new-instance v0, Lygz;

    .line 2
    .line 3
    invoke-virtual {p0}, Lypt;->c()[B

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    const/4 v1, 0x1

    .line 8
    invoke-direct {v0, p0, v1}, Lygz;-><init>([BI)V

    .line 9
    .line 10
    .line 11
    return-object v0
.end method

.method public static d(Lygb;)Lycz;
    .locals 3

    .line 1
    new-instance v0, Lygz;

    .line 2
    .line 3
    iget-object v1, p0, Lygb;->d:Lwin;

    .line 4
    .line 5
    invoke-virtual {v1}, Lwin;->j()[B

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    iget-object p0, p0, Lygb;->b:Lypt;

    .line 10
    .line 11
    const/4 v2, 0x2

    .line 12
    invoke-direct {v0, v1, p0, v2}, Lygz;-><init>([BLypt;I)V

    .line 13
    .line 14
    .line 15
    return-object v0
.end method

.method public static e(Lygf;)Lycz;
    .locals 3

    .line 1
    invoke-static {}, Lygq;->d()Ljavax/crypto/Cipher;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    new-instance v1, Lygz;

    .line 6
    .line 7
    iget-object v2, p0, Lygf;->d:Lwin;

    .line 8
    .line 9
    invoke-virtual {v2}, Lwin;->j()[B

    .line 10
    .line 11
    .line 12
    move-result-object v2

    .line 13
    iget-object p0, p0, Lygf;->b:Lypt;

    .line 14
    .line 15
    invoke-virtual {p0}, Lypt;->c()[B

    .line 16
    .line 17
    .line 18
    invoke-virtual {v0}, Ljavax/crypto/Cipher;->getProvider()Ljava/security/Provider;

    .line 19
    .line 20
    .line 21
    const/4 p0, 0x3

    .line 22
    const/4 v0, 0x0

    .line 23
    invoke-direct {v1, v2, p0, v0}, Lygz;-><init>([BI[B)V

    .line 24
    .line 25
    .line 26
    return-object v1
.end method

.method public static f(Lyew;)Lycz;
    .locals 4

    .line 1
    iget-object v0, p0, Lyew;->d:Lwin;

    .line 2
    .line 3
    new-instance v1, Lygz;

    .line 4
    .line 5
    invoke-virtual {v0}, Lwin;->j()[B

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    iget-object p0, p0, Lyew;->b:Lypt;

    .line 10
    .line 11
    const/4 v2, 0x4

    .line 12
    const/4 v3, 0x0

    .line 13
    invoke-direct {v1, v0, p0, v2, v3}, Lygz;-><init>([BLypt;I[B)V

    .line 14
    .line 15
    .line 16
    return-object v1
.end method

.method public static g(Lyff;)Lycz;
    .locals 3

    .line 1
    new-instance v0, Lygz;

    .line 2
    .line 3
    iget-object v1, p0, Lyff;->d:Lwin;

    .line 4
    .line 5
    invoke-virtual {v1}, Lwin;->j()[B

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    iget-object p0, p0, Lyff;->b:Lypt;

    .line 10
    .line 11
    invoke-virtual {p0}, Lypt;->c()[B

    .line 12
    .line 13
    .line 14
    const/4 p0, 0x5

    .line 15
    const/4 v2, 0x0

    .line 16
    invoke-direct {v0, v1, p0, v2}, Lygz;-><init>([BI[C)V

    .line 17
    .line 18
    .line 19
    return-object v0
.end method

.method public static h(Lygf;)Lycz;
    .locals 3

    .line 1
    new-instance v0, Lygz;

    .line 2
    .line 3
    iget-object v1, p0, Lygf;->d:Lwin;

    .line 4
    .line 5
    invoke-virtual {v1}, Lwin;->j()[B

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    iget-object p0, p0, Lygf;->b:Lypt;

    .line 10
    .line 11
    invoke-virtual {p0}, Lypt;->c()[B

    .line 12
    .line 13
    .line 14
    const/4 p0, 0x6

    .line 15
    const/4 v2, 0x0

    .line 16
    invoke-direct {v0, v1, p0, v2}, Lygz;-><init>([BI[S)V

    .line 17
    .line 18
    .line 19
    return-object v0
.end method


# virtual methods
.method public final a([B[B)[B
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final b([B[B)[B
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method
