.class public final Lyhd;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lycz;


# static fields
.field private static final a:Ljava/security/Provider;

.field private static final b:Ljava/lang/ThreadLocal;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    invoke-static {}, Lyjw;->b()Ljava/security/Provider;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    sput-object v0, Lyhd;->a:Ljava/security/Provider;

    .line 6
    .line 7
    new-instance v0, Lyhc;

    .line 8
    .line 9
    invoke-direct {v0}, Ljava/lang/ThreadLocal;-><init>()V

    .line 10
    .line 11
    .line 12
    sput-object v0, Lyhd;->b:Ljava/lang/ThreadLocal;

    .line 13
    .line 14
    return-void
.end method

.method public static c(Lyfb;)Lycz;
    .locals 2

    .line 1
    sget v0, Lygo;->a:I

    .line 2
    .line 3
    sget-object v0, Lyhd;->b:Ljava/lang/ThreadLocal;

    .line 4
    .line 5
    invoke-virtual {v0}, Ljava/lang/ThreadLocal;->get()Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    check-cast v0, Ljavax/crypto/Cipher;

    .line 10
    .line 11
    if-eqz v0, :cond_1

    .line 12
    .line 13
    invoke-static {v0}, Lygo;->c(Ljavax/crypto/Cipher;)Z

    .line 14
    .line 15
    .line 16
    move-result v0

    .line 17
    if-eqz v0, :cond_0

    .line 18
    .line 19
    iget-object v0, p0, Lyfb;->d:Lwin;

    .line 20
    .line 21
    iget-object p0, p0, Lyfb;->b:Lypt;

    .line 22
    .line 23
    new-instance v1, Lygo;

    .line 24
    .line 25
    invoke-virtual {v0}, Lwin;->j()[B

    .line 26
    .line 27
    .line 28
    move-result-object v0

    .line 29
    invoke-virtual {p0}, Lypt;->c()[B

    .line 30
    .line 31
    .line 32
    invoke-direct {v1, v0}, Lygo;-><init>([B)V

    .line 33
    .line 34
    .line 35
    return-object v1

    .line 36
    :cond_0
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 37
    .line 38
    const-string v0, "Cipher does not implement AES GCM SIV."

    .line 39
    .line 40
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 41
    .line 42
    .line 43
    throw p0

    .line 44
    :cond_1
    new-instance p0, Ljava/security/GeneralSecurityException;

    .line 45
    .line 46
    const-string v0, "AES GCM SIV cipher is not available or is invalid."

    .line 47
    .line 48
    invoke-direct {p0, v0}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 49
    .line 50
    .line 51
    throw p0
.end method

.method public static d()Ljavax/crypto/Cipher;
    .locals 3

    .line 1
    const-string v0, "AES/GCM-SIV/NoPadding"

    .line 2
    .line 3
    :try_start_0
    sget-object v1, Lypj;->a:Lypj;

    .line 4
    .line 5
    invoke-virtual {v1, v0}, Lypj;->a(Ljava/lang/String;)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    check-cast v1, Ljavax/crypto/Cipher;

    .line 10
    .line 11
    invoke-static {v1}, Lygo;->c(Ljavax/crypto/Cipher;)Z

    .line 12
    .line 13
    .line 14
    move-result v2
    :try_end_0
    .catch Ljava/security/GeneralSecurityException; {:try_start_0 .. :try_end_0} :catch_0

    .line 15
    if-nez v2, :cond_1

    .line 16
    .line 17
    :catch_0
    sget-object v1, Lyhd;->a:Ljava/security/Provider;

    .line 18
    .line 19
    if-eqz v1, :cond_0

    .line 20
    .line 21
    :try_start_1
    invoke-static {v0, v1}, Ljavax/crypto/Cipher;->getInstance(Ljava/lang/String;Ljava/security/Provider;)Ljavax/crypto/Cipher;

    .line 22
    .line 23
    .line 24
    move-result-object v1

    .line 25
    invoke-static {v1}, Lygo;->c(Ljavax/crypto/Cipher;)Z

    .line 26
    .line 27
    .line 28
    move-result v0
    :try_end_1
    .catch Ljava/security/GeneralSecurityException; {:try_start_1 .. :try_end_1} :catch_1

    .line 29
    if-nez v0, :cond_1

    .line 30
    .line 31
    :catch_1
    :cond_0
    const/4 v1, 0x0

    .line 32
    :cond_1
    return-object v1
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
