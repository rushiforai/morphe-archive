.class public final Lwin;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Ljava/lang/Object;


# direct methods
.method public constructor <init>()V
    .locals 1

    .line 16
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    new-instance v0, Ljava/util/ArrayList;

    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    iput-object v0, p0, Lwin;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Landroid/content/Context;)V
    .locals 0

    .line 17
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lwin;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Ljava/lang/Object;)V
    .locals 0

    .line 13
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lwin;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Lwjn;)V
    .locals 1

    .line 14
    const-string v0, "initialShaderConfig"

    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lwin;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>([B)V
    .locals 0

    .line 15
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    new-instance p1, Ladno;

    invoke-direct {p1}, Ladno;-><init>()V

    iput-object p1, p0, Lwin;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>([C)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance p1, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 5
    .line 6
    const/4 v0, 0x0

    .line 7
    invoke-direct {p1, v0}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>(Z)V

    .line 8
    .line 9
    .line 10
    iput-object p1, p0, Lwin;->a:Ljava/lang/Object;

    .line 11
    .line 12
    return-void
.end method

.method public static v(I)Lwin;
    .locals 1

    .line 1
    new-instance v0, Lwin;

    .line 2
    .line 3
    invoke-static {p0}, Lyln;->b(I)[B

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    invoke-static {p0}, Lypt;->b([B)Lypt;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    invoke-direct {v0, p0}, Lwin;-><init>(Ljava/lang/Object;)V

    .line 12
    .line 13
    .line 14
    return-object v0
.end method

.method public static w([B)Lwin;
    .locals 1

    .line 1
    new-instance v0, Lwin;

    .line 2
    .line 3
    invoke-static {p0}, Lypt;->b([B)Lypt;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    invoke-direct {v0, p0}, Lwin;-><init>(Ljava/lang/Object;)V

    .line 8
    .line 9
    .line 10
    return-object v0
.end method

.method public static x([B)Lwin;
    .locals 2

    .line 1
    new-instance v0, Lwin;

    .line 2
    .line 3
    new-instance v1, Ljava/io/ByteArrayInputStream;

    .line 4
    .line 5
    invoke-direct {v1, p0}, Ljava/io/ByteArrayInputStream;-><init>([B)V

    .line 6
    .line 7
    .line 8
    invoke-direct {v0, v1}, Lwin;-><init>(Ljava/lang/Object;)V

    .line 9
    .line 10
    .line 11
    return-object v0
.end method

.method private final y([B[BI)[B
    .locals 6

    .line 1
    iget-object p0, p0, Lwin;->a:Ljava/lang/Object;

    .line 2
    .line 3
    sget-object v0, Lypj;->b:Lypj;

    .line 4
    .line 5
    check-cast p0, Ljava/lang/String;

    .line 6
    .line 7
    invoke-virtual {v0, p0}, Lypj;->a(Ljava/lang/String;)Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    check-cast v0, Ljavax/crypto/Mac;

    .line 12
    .line 13
    invoke-virtual {v0}, Ljavax/crypto/Mac;->getMacLength()I

    .line 14
    .line 15
    .line 16
    move-result v1

    .line 17
    mul-int/lit16 v1, v1, 0xff

    .line 18
    .line 19
    if-gt p3, v1, :cond_1

    .line 20
    .line 21
    new-array v1, p3, [B

    .line 22
    .line 23
    new-instance v2, Ljavax/crypto/spec/SecretKeySpec;

    .line 24
    .line 25
    invoke-direct {v2, p1, p0}, Ljavax/crypto/spec/SecretKeySpec;-><init>([BLjava/lang/String;)V

    .line 26
    .line 27
    .line 28
    invoke-virtual {v0, v2}, Ljavax/crypto/Mac;->init(Ljava/security/Key;)V

    .line 29
    .line 30
    .line 31
    const/4 p0, 0x0

    .line 32
    new-array p1, p0, [B

    .line 33
    .line 34
    const/4 v2, 0x1

    .line 35
    move v3, p0

    .line 36
    :goto_0
    invoke-virtual {v0, p1}, Ljavax/crypto/Mac;->update([B)V

    .line 37
    .line 38
    .line 39
    invoke-virtual {v0, p2}, Ljavax/crypto/Mac;->update([B)V

    .line 40
    .line 41
    .line 42
    int-to-byte p1, v2

    .line 43
    invoke-virtual {v0, p1}, Ljavax/crypto/Mac;->update(B)V

    .line 44
    .line 45
    .line 46
    invoke-virtual {v0}, Ljavax/crypto/Mac;->doFinal()[B

    .line 47
    .line 48
    .line 49
    move-result-object p1

    .line 50
    array-length v4, p1

    .line 51
    add-int v5, v3, v4

    .line 52
    .line 53
    if-ge v5, p3, :cond_0

    .line 54
    .line 55
    invoke-static {p1, p0, v1, v3, v4}, Ljava/lang/System;->arraycopy(Ljava/lang/Object;ILjava/lang/Object;II)V

    .line 56
    .line 57
    .line 58
    add-int/lit8 v2, v2, 0x1

    .line 59
    .line 60
    move v3, v5

    .line 61
    goto :goto_0

    .line 62
    :cond_0
    sub-int/2addr p3, v3

    .line 63
    invoke-static {p1, p0, v1, v3, p3}, Ljava/lang/System;->arraycopy(Ljava/lang/Object;ILjava/lang/Object;II)V

    .line 64
    .line 65
    .line 66
    return-object v1

    .line 67
    :cond_1
    new-instance p0, Ljava/security/GeneralSecurityException;

    .line 68
    .line 69
    const-string p1, "size too large"

    .line 70
    .line 71
    invoke-direct {p0, p1}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 72
    .line 73
    .line 74
    throw p0
.end method

.method private final z([B[B)[B
    .locals 2

    .line 1
    iget-object p0, p0, Lwin;->a:Ljava/lang/Object;

    .line 2
    .line 3
    sget-object v0, Lypj;->b:Lypj;

    .line 4
    .line 5
    check-cast p0, Ljava/lang/String;

    .line 6
    .line 7
    invoke-virtual {v0, p0}, Lypj;->a(Ljava/lang/String;)Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    check-cast v0, Ljavax/crypto/Mac;

    .line 12
    .line 13
    if-eqz p2, :cond_0

    .line 14
    .line 15
    array-length v1, p2

    .line 16
    if-eqz v1, :cond_0

    .line 17
    .line 18
    new-instance v1, Ljavax/crypto/spec/SecretKeySpec;

    .line 19
    .line 20
    invoke-direct {v1, p2, p0}, Ljavax/crypto/spec/SecretKeySpec;-><init>([BLjava/lang/String;)V

    .line 21
    .line 22
    .line 23
    invoke-virtual {v0, v1}, Ljavax/crypto/Mac;->init(Ljava/security/Key;)V

    .line 24
    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_0
    new-instance p2, Ljavax/crypto/spec/SecretKeySpec;

    .line 28
    .line 29
    invoke-virtual {v0}, Ljavax/crypto/Mac;->getMacLength()I

    .line 30
    .line 31
    .line 32
    move-result v1

    .line 33
    new-array v1, v1, [B

    .line 34
    .line 35
    invoke-direct {p2, v1, p0}, Ljavax/crypto/spec/SecretKeySpec;-><init>([BLjava/lang/String;)V

    .line 36
    .line 37
    .line 38
    invoke-virtual {v0, p2}, Ljavax/crypto/Mac;->init(Ljava/security/Key;)V

    .line 39
    .line 40
    .line 41
    :goto_0
    invoke-virtual {v0, p1}, Ljavax/crypto/Mac;->doFinal([B)[B

    .line 42
    .line 43
    .line 44
    move-result-object p0

    .line 45
    return-object p0
.end method


# virtual methods
.method public final a()Landroid/content/SharedPreferences;
    .locals 2

    .line 1
    iget-object p0, p0, Lwin;->a:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Landroid/content/Context;

    .line 4
    .line 5
    const-string v0, "playcore_split_install_internal"

    .line 6
    .line 7
    const/4 v1, 0x0

    .line 8
    invoke-virtual {p0, v0, v1}, Landroid/content/Context;->getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    return-object p0
.end method

.method public final b()Ljava/util/Set;
    .locals 3

    .line 1
    const-class v0, Lwin;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    invoke-virtual {p0}, Lwin;->a()Landroid/content/SharedPreferences;

    .line 5
    .line 6
    .line 7
    move-result-object p0

    .line 8
    const-string v1, "modules_to_uninstall_if_emulated"

    .line 9
    .line 10
    new-instance v2, Ljava/util/HashSet;

    .line 11
    .line 12
    invoke-direct {v2}, Ljava/util/HashSet;-><init>()V

    .line 13
    .line 14
    .line 15
    invoke-interface {p0, v1, v2}, Landroid/content/SharedPreferences;->getStringSet(Ljava/lang/String;Ljava/util/Set;)Ljava/util/Set;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    if-nez p0, :cond_0

    .line 20
    .line 21
    new-instance p0, Ljava/util/HashSet;

    .line 22
    .line 23
    invoke-direct {p0}, Ljava/util/HashSet;-><init>()V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 24
    .line 25
    .line 26
    goto :goto_0

    .line 27
    :catch_0
    :try_start_1
    new-instance p0, Ljava/util/HashSet;

    .line 28
    .line 29
    invoke-direct {p0}, Ljava/util/HashSet;-><init>()V

    .line 30
    .line 31
    .line 32
    :cond_0
    :goto_0
    monitor-exit v0

    .line 33
    return-object p0

    .line 34
    :goto_1
    monitor-exit v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 35
    throw p0

    .line 36
    :catchall_0
    move-exception p0

    .line 37
    goto :goto_1
.end method

.method public final synthetic c()Lxqp;
    .locals 1

    .line 1
    iget-object p0, p0, Lwin;->a:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Laawz;

    .line 4
    .line 5
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    const-string v0, "build(...)"

    .line 10
    .line 11
    invoke-static {p0, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 12
    .line 13
    .line 14
    check-cast p0, Lxqp;

    .line 15
    .line 16
    return-object p0
.end method

.method public final d(Lxqm;)V
    .locals 1

    .line 1
    iget-object p0, p0, Lwin;->a:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Laawz;

    .line 4
    .line 5
    invoke-virtual {p0}, Laawz;->O()V

    .line 6
    .line 7
    .line 8
    iget-object p0, p0, Laawz;->b:Laaxe;

    .line 9
    .line 10
    check-cast p0, Lxqp;

    .line 11
    .line 12
    sget-object v0, Lxqp;->a:Lxqp;

    .line 13
    .line 14
    iget p1, p1, Lxqm;->T:I

    .line 15
    .line 16
    iput p1, p0, Lxqp;->g:I

    .line 17
    .line 18
    iget p1, p0, Lxqp;->b:I

    .line 19
    .line 20
    or-int/lit8 p1, p1, 0x20

    .line 21
    .line 22
    iput p1, p0, Lxqp;->b:I

    .line 23
    .line 24
    return-void
.end method

.method public final e(Lxqo;)V
    .locals 1

    .line 1
    iget-object p0, p0, Lwin;->a:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Laawz;

    .line 4
    .line 5
    invoke-virtual {p0}, Laawz;->O()V

    .line 6
    .line 7
    .line 8
    iget-object p0, p0, Laawz;->b:Laaxe;

    .line 9
    .line 10
    check-cast p0, Lxqp;

    .line 11
    .line 12
    sget-object v0, Lxqp;->a:Lxqp;

    .line 13
    .line 14
    iget p1, p1, Lxqo;->w:I

    .line 15
    .line 16
    iput p1, p0, Lxqp;->d:I

    .line 17
    .line 18
    iget p1, p0, Lxqp;->b:I

    .line 19
    .line 20
    or-int/lit8 p1, p1, 0x2

    .line 21
    .line 22
    iput p1, p0, Lxqp;->b:I

    .line 23
    .line 24
    return-void
.end method

.method public final f(I)V
    .locals 1

    .line 1
    iget-object p0, p0, Lwin;->a:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Laawz;

    .line 4
    .line 5
    invoke-virtual {p0}, Laawz;->O()V

    .line 6
    .line 7
    .line 8
    iget-object p0, p0, Laawz;->b:Laaxe;

    .line 9
    .line 10
    check-cast p0, Lxqp;

    .line 11
    .line 12
    sget-object v0, Lxqp;->a:Lxqp;

    .line 13
    .line 14
    add-int/lit8 p1, p1, -0x1

    .line 15
    .line 16
    iput p1, p0, Lxqp;->e:I

    .line 17
    .line 18
    iget p1, p0, Lxqp;->b:I

    .line 19
    .line 20
    or-int/lit8 p1, p1, 0x4

    .line 21
    .line 22
    iput p1, p0, Lxqp;->b:I

    .line 23
    .line 24
    return-void
.end method

.method public final g()V
    .locals 1

    .line 1
    iget-object p0, p0, Lwin;->a:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Laawz;

    .line 4
    .line 5
    invoke-virtual {p0}, Laawz;->O()V

    .line 6
    .line 7
    .line 8
    iget-object p0, p0, Laawz;->b:Laaxe;

    .line 9
    .line 10
    check-cast p0, Lxqp;

    .line 11
    .line 12
    sget-object v0, Lxqp;->a:Lxqp;

    .line 13
    .line 14
    const/16 v0, 0xc

    .line 15
    .line 16
    iput v0, p0, Lxqp;->c:I

    .line 17
    .line 18
    iget v0, p0, Lxqp;->b:I

    .line 19
    .line 20
    or-int/lit8 v0, v0, 0x1

    .line 21
    .line 22
    iput v0, p0, Lxqp;->b:I

    .line 23
    .line 24
    return-void
.end method

.method public final h(Lxdz;)V
    .locals 2

    .line 1
    invoke-virtual {p1}, Lxdz;->m()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    xor-int/lit8 v0, v0, 0x1

    .line 6
    .line 7
    const-string v1, "range must not be empty, but was %s"

    .line 8
    .line 9
    invoke-static {v0, v1, p1}, Lwcs;->bm(ZLjava/lang/String;Ljava/lang/Object;)V

    .line 10
    .line 11
    .line 12
    iget-object p0, p0, Lwin;->a:Ljava/lang/Object;

    .line 13
    .line 14
    invoke-interface {p0, p1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 15
    .line 16
    .line 17
    return-void
.end method

.method public final i()I
    .locals 0

    .line 1
    iget-object p0, p0, Lwin;->a:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Lypt;

    .line 4
    .line 5
    invoke-virtual {p0}, Lypt;->a()I

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    return p0
.end method

.method public final j()[B
    .locals 0

    .line 1
    iget-object p0, p0, Lwin;->a:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Lypt;

    .line 4
    .line 5
    invoke-virtual {p0}, Lypt;->c()[B

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    return-object p0
.end method

.method public final k()I
    .locals 0

    .line 1
    iget-object p0, p0, Lwin;->a:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Ljava/lang/String;

    .line 4
    .line 5
    invoke-static {p0}, Ljavax/crypto/Mac;->getInstance(Ljava/lang/String;)Ljavax/crypto/Mac;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    invoke-virtual {p0}, Ljavax/crypto/Mac;->getMacLength()I

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
    return p0
.end method

.method public final l()[B
    .locals 2

    .line 1
    iget-object p0, p0, Lwin;->a:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Ljava/lang/String;

    .line 4
    .line 5
    invoke-virtual {p0}, Ljava/lang/String;->hashCode()I

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    const v1, 0x3aaea10e

    .line 10
    .line 11
    .line 12
    if-eq v0, v1, :cond_1

    .line 13
    .line 14
    const v1, 0x3aaea52a

    .line 15
    .line 16
    .line 17
    if-eq v0, v1, :cond_0

    .line 18
    .line 19
    const v1, 0x3aaeabd1

    .line 20
    .line 21
    .line 22
    if-ne v0, v1, :cond_2

    .line 23
    .line 24
    const-string v0, "HmacSha512"

    .line 25
    .line 26
    invoke-virtual {p0, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 27
    .line 28
    .line 29
    move-result p0

    .line 30
    if-eqz p0, :cond_2

    .line 31
    .line 32
    sget-object p0, Lyje;->h:[B

    .line 33
    .line 34
    return-object p0

    .line 35
    :cond_0
    const-string v0, "HmacSha384"

    .line 36
    .line 37
    invoke-virtual {p0, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 38
    .line 39
    .line 40
    move-result p0

    .line 41
    if-eqz p0, :cond_2

    .line 42
    .line 43
    sget-object p0, Lyje;->g:[B

    .line 44
    .line 45
    return-object p0

    .line 46
    :cond_1
    const-string v0, "HmacSha256"

    .line 47
    .line 48
    invoke-virtual {p0, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 49
    .line 50
    .line 51
    move-result p0

    .line 52
    if-eqz p0, :cond_2

    .line 53
    .line 54
    sget-object p0, Lyje;->f:[B

    .line 55
    .line 56
    return-object p0

    .line 57
    :cond_2
    new-instance p0, Ljava/security/GeneralSecurityException;

    .line 58
    .line 59
    const-string v0, "Could not determine HPKE KDF ID"

    .line 60
    .line 61
    invoke-direct {p0, v0}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 62
    .line 63
    .line 64
    throw p0
.end method

.method public final m([B[BLjava/lang/String;[BI)[B
    .locals 0

    .line 1
    invoke-static {p3, p2, p4, p5}, Lyje;->f(Ljava/lang/String;[B[BI)[B

    .line 2
    .line 3
    .line 4
    move-result-object p2

    .line 5
    invoke-direct {p0, p1, p2, p5}, Lwin;->y([B[BI)[B

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    return-object p0
.end method

.method public final n([B[BLjava/lang/String;[B)[B
    .locals 0

    .line 1
    invoke-static {p3, p2, p4}, Lyje;->e(Ljava/lang/String;[B[B)[B

    .line 2
    .line 3
    .line 4
    move-result-object p2

    .line 5
    invoke-direct {p0, p2, p1}, Lwin;->z([B[B)[B

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    return-object p0
.end method

.method public final o([B[B[BI)[B
    .locals 1

    .line 1
    const-string v0, "eae_prk"

    .line 2
    .line 3
    invoke-static {v0, p1, p3}, Lyje;->e(Ljava/lang/String;[B[B)[B

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    const/4 v0, 0x0

    .line 8
    invoke-direct {p0, p1, v0}, Lwin;->z([B[B)[B

    .line 9
    .line 10
    .line 11
    move-result-object p1

    .line 12
    const-string v0, "shared_secret"

    .line 13
    .line 14
    invoke-static {v0, p2, p3, p4}, Lyje;->f(Ljava/lang/String;[B[BI)[B

    .line 15
    .line 16
    .line 17
    move-result-object p2

    .line 18
    invoke-direct {p0, p1, p2, p4}, Lwin;->y([B[BI)[B

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    return-object p0
.end method

.method public final p()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lwin;->a:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 4
    .line 5
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    return p0
.end method

.method public final q()Lyds;
    .locals 1

    .line 1
    iget-object v0, p0, Lwin;->a:Ljava/lang/Object;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    check-cast v0, Lyds;

    .line 6
    .line 7
    goto :goto_0

    .line 8
    :cond_0
    invoke-virtual {p0}, Lwin;->r()Lyoj;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    invoke-virtual {p0}, Laavp;->j()[B

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    sget-object v0, Lyea;->b:Lydb;

    .line 17
    .line 18
    invoke-static {p0, v0}, Lswy;->i([BLydb;)Lyds;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    :goto_0
    return-object v0
.end method

.method final r()Lyoj;
    .locals 4

    .line 1
    :try_start_0
    iget-object v0, p0, Lwin;->a:Ljava/lang/Object;

    .line 2
    .line 3
    instance-of v1, v0, Lykj;

    .line 4
    .line 5
    if-eqz v1, :cond_0

    .line 6
    .line 7
    check-cast v0, Lykj;

    .line 8
    .line 9
    iget-object v0, v0, Lykj;->a:Lzzx;

    .line 10
    .line 11
    goto :goto_0

    .line 12
    :cond_0
    sget-object v1, Lykr;->a:Lykr;

    .line 13
    .line 14
    check-cast v0, Lyds;

    .line 15
    .line 16
    invoke-virtual {v1, v0}, Lykr;->f(Lyds;)Lzzx;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    :goto_0
    sget-object v1, Lyoj;->a:Lyoj;

    .line 21
    .line 22
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 23
    .line 24
    .line 25
    move-result-object v1

    .line 26
    iget-object v2, v0, Lzzx;->c:Ljava/lang/Object;

    .line 27
    .line 28
    invoke-virtual {v1}, Laawz;->O()V

    .line 29
    .line 30
    .line 31
    iget-object v3, v1, Laawz;->b:Laaxe;

    .line 32
    .line 33
    check-cast v3, Lyoj;

    .line 34
    .line 35
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 36
    .line 37
    .line 38
    check-cast v2, Ljava/lang/String;

    .line 39
    .line 40
    iput-object v2, v3, Lyoj;->b:Ljava/lang/String;

    .line 41
    .line 42
    iget-object v2, v0, Lzzx;->a:Ljava/lang/Object;

    .line 43
    .line 44
    invoke-virtual {v1}, Laawz;->O()V

    .line 45
    .line 46
    .line 47
    iget-object v3, v1, Laawz;->b:Laaxe;

    .line 48
    .line 49
    check-cast v3, Lyoj;

    .line 50
    .line 51
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 52
    .line 53
    .line 54
    check-cast v2, Laawg;

    .line 55
    .line 56
    iput-object v2, v3, Lyoj;->c:Laawg;

    .line 57
    .line 58
    iget-object v0, v0, Lzzx;->b:Ljava/lang/Object;

    .line 59
    .line 60
    check-cast v0, Lydv;

    .line 61
    .line 62
    invoke-static {v0}, Ltre;->s(Lydv;)I

    .line 63
    .line 64
    .line 65
    move-result v0

    .line 66
    invoke-virtual {v1}, Laawz;->O()V

    .line 67
    .line 68
    .line 69
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 70
    .line 71
    check-cast v2, Lyoj;

    .line 72
    .line 73
    invoke-static {v0}, La;->an(I)I

    .line 74
    .line 75
    .line 76
    move-result v0

    .line 77
    iput v0, v2, Lyoj;->d:I

    .line 78
    .line 79
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 80
    .line 81
    .line 82
    move-result-object v0

    .line 83
    check-cast v0, Lyoj;
    :try_end_0
    .catch Ljava/security/GeneralSecurityException; {:try_start_0 .. :try_end_0} :catch_0

    .line 84
    .line 85
    return-object v0

    .line 86
    :catch_0
    move-exception v0

    .line 87
    iget-object p0, p0, Lwin;->a:Ljava/lang/Object;

    .line 88
    .line 89
    new-instance v1, Lylr;

    .line 90
    .line 91
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 92
    .line 93
    .line 94
    move-result-object p0

    .line 95
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 96
    .line 97
    .line 98
    move-result-object p0

    .line 99
    const-string v2, "Parsing parameters failed in getProto(). You probably want to call some Tink register function for "

    .line 100
    .line 101
    invoke-virtual {v2, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 102
    .line 103
    .line 104
    move-result-object p0

    .line 105
    invoke-direct {v1, p0, v0}, Lylr;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 106
    .line 107
    .line 108
    throw v1
.end method

.method public final synthetic s()Lxsy;
    .locals 1

    .line 1
    iget-object p0, p0, Lwin;->a:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Laawz;

    .line 4
    .line 5
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    const-string v0, "build(...)"

    .line 10
    .line 11
    invoke-static {p0, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 12
    .line 13
    .line 14
    check-cast p0, Lxsy;

    .line 15
    .line 16
    return-object p0
.end method

.method public final t(I)V
    .locals 1

    .line 1
    iget-object p0, p0, Lwin;->a:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Laawz;

    .line 4
    .line 5
    invoke-virtual {p0}, Laawz;->O()V

    .line 6
    .line 7
    .line 8
    iget-object p0, p0, Laawz;->b:Laaxe;

    .line 9
    .line 10
    check-cast p0, Lxsy;

    .line 11
    .line 12
    sget-object v0, Lxsy;->a:Lxsy;

    .line 13
    .line 14
    iget v0, p0, Lxsy;->b:I

    .line 15
    .line 16
    or-int/lit8 v0, v0, 0x2

    .line 17
    .line 18
    iput v0, p0, Lxsy;->b:I

    .line 19
    .line 20
    iput p1, p0, Lxsy;->d:I

    .line 21
    .line 22
    return-void
.end method

.method public final u(I)V
    .locals 1

    .line 1
    iget-object p0, p0, Lwin;->a:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Laawz;

    .line 4
    .line 5
    invoke-virtual {p0}, Laawz;->O()V

    .line 6
    .line 7
    .line 8
    iget-object p0, p0, Laawz;->b:Laaxe;

    .line 9
    .line 10
    check-cast p0, Lxsy;

    .line 11
    .line 12
    sget-object v0, Lxsy;->a:Lxsy;

    .line 13
    .line 14
    add-int/lit8 p1, p1, -0x1

    .line 15
    .line 16
    iput p1, p0, Lxsy;->c:I

    .line 17
    .line 18
    iget p1, p0, Lxsy;->b:I

    .line 19
    .line 20
    or-int/lit8 p1, p1, 0x1

    .line 21
    .line 22
    iput p1, p0, Lxsy;->b:I

    .line 23
    .line 24
    return-void
.end method
