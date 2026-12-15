.class public final Lyhb;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lykv;

.field public static final b:Lykv;

.field public static final c:Lykv;

.field public static final d:Lykv;


# direct methods
.method static constructor <clinit>()V
    .locals 5

    .line 1
    new-instance v0, Lyfu;

    .line 2
    .line 3
    const/16 v1, 0x8

    .line 4
    .line 5
    invoke-direct {v0, v1}, Lyfu;-><init>(I)V

    .line 6
    .line 7
    .line 8
    new-instance v2, Lykv;

    .line 9
    .line 10
    const-class v3, Lygi;

    .line 11
    .line 12
    invoke-direct {v2, v3, v0}, Lykv;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 13
    .line 14
    .line 15
    sput-object v2, Lyhb;->a:Lykv;

    .line 16
    .line 17
    new-instance v0, Lyfv;

    .line 18
    .line 19
    invoke-direct {v0, v1}, Lyfv;-><init>(I)V

    .line 20
    .line 21
    .line 22
    new-instance v2, Lykv;

    .line 23
    .line 24
    const-string v3, "type.googleapis.com/google.crypto.tink.XChaCha20Poly1305Key"

    .line 25
    .line 26
    invoke-direct {v2, v3, v0}, Lykv;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 27
    .line 28
    .line 29
    sput-object v2, Lyhb;->b:Lykv;

    .line 30
    .line 31
    new-instance v0, Lyfw;

    .line 32
    .line 33
    invoke-direct {v0, v1}, Lyfw;-><init>(I)V

    .line 34
    .line 35
    .line 36
    new-instance v2, Lykv;

    .line 37
    .line 38
    const-class v4, Lygf;

    .line 39
    .line 40
    invoke-direct {v2, v4, v0}, Lykv;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 41
    .line 42
    .line 43
    sput-object v2, Lyhb;->c:Lykv;

    .line 44
    .line 45
    new-instance v0, Lyfx;

    .line 46
    .line 47
    invoke-direct {v0, v1}, Lyfx;-><init>(I)V

    .line 48
    .line 49
    .line 50
    new-instance v1, Lykv;

    .line 51
    .line 52
    invoke-direct {v1, v3, v0}, Lykv;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 53
    .line 54
    .line 55
    sput-object v1, Lyhb;->d:Lykv;

    .line 56
    .line 57
    return-void
.end method

.method public static a(Lygi;)Lzzx;
    .locals 2

    .line 1
    iget-object p0, p0, Lygi;->a:Lygh;

    .line 2
    .line 3
    invoke-static {p0}, Lyhb;->e(Lygh;)Lydv;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    sget-object v0, Lyox;->a:Lyox;

    .line 8
    .line 9
    invoke-virtual {v0}, Laavp;->h()Laawg;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    const-string v1, "type.googleapis.com/google.crypto.tink.XChaCha20Poly1305Key"

    .line 14
    .line 15
    invoke-static {v1, p0, v0}, Lzzx;->j(Ljava/lang/String;Lydv;Laawg;)Lzzx;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    return-object p0
.end method

.method public static b(Lzzx;)Lygi;
    .locals 3

    .line 1
    iget-object v0, p0, Lzzx;->c:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast v0, Ljava/lang/String;

    .line 4
    .line 5
    const-string v1, "type.googleapis.com/google.crypto.tink.XChaCha20Poly1305Key"

    .line 6
    .line 7
    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-eqz v0, :cond_1

    .line 12
    .line 13
    :try_start_0
    iget-object v0, p0, Lzzx;->a:Ljava/lang/Object;

    .line 14
    .line 15
    sget-object v1, Laawt;->a:Laawt;

    .line 16
    .line 17
    sget-object v2, Lyox;->a:Lyox;

    .line 18
    .line 19
    check-cast v0, Laawg;

    .line 20
    .line 21
    invoke-static {v2, v0, v1}, Laaxe;->v(Laaxe;Laawg;Laawt;)Laaxe;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    check-cast v0, Lyox;
    :try_end_0
    .catch Laaya; {:try_start_0 .. :try_end_0} :catch_0

    .line 26
    .line 27
    iget v0, v0, Lyox;->b:I

    .line 28
    .line 29
    if-nez v0, :cond_0

    .line 30
    .line 31
    iget-object p0, p0, Lzzx;->b:Ljava/lang/Object;

    .line 32
    .line 33
    check-cast p0, Lydv;

    .line 34
    .line 35
    invoke-static {p0}, Lyhb;->f(Lydv;)Lygh;

    .line 36
    .line 37
    .line 38
    move-result-object p0

    .line 39
    new-instance v0, Lygi;

    .line 40
    .line 41
    invoke-direct {v0, p0}, Lygi;-><init>(Lygh;)V

    .line 42
    .line 43
    .line 44
    return-object v0

    .line 45
    :cond_0
    new-instance p0, Ljava/security/GeneralSecurityException;

    .line 46
    .line 47
    const-string v0, "Only version 0 parameters are accepted"

    .line 48
    .line 49
    invoke-direct {p0, v0}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 50
    .line 51
    .line 52
    throw p0

    .line 53
    :catch_0
    move-exception p0

    .line 54
    new-instance v0, Ljava/security/GeneralSecurityException;

    .line 55
    .line 56
    const-string v1, "Parsing XChaCha20Poly1305Parameters failed: "

    .line 57
    .line 58
    invoke-direct {v0, v1, p0}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 59
    .line 60
    .line 61
    throw v0

    .line 62
    :cond_1
    iget-object p0, p0, Lzzx;->c:Ljava/lang/Object;

    .line 63
    .line 64
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 65
    .line 66
    .line 67
    move-result-object p0

    .line 68
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 69
    .line 70
    const-string v1, "Wrong type URL in call to XChaCha20Poly1305ProtoSerialization.parseParameters: "

    .line 71
    .line 72
    invoke-virtual {v1, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 73
    .line 74
    .line 75
    move-result-object p0

    .line 76
    invoke-direct {v0, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 77
    .line 78
    .line 79
    throw v0
.end method

.method public static c(Laalr;)Lygf;
    .locals 3

    .line 1
    iget-object v0, p0, Laalr;->c:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast v0, Ljava/lang/String;

    .line 4
    .line 5
    const-string v1, "type.googleapis.com/google.crypto.tink.XChaCha20Poly1305Key"

    .line 6
    .line 7
    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-eqz v0, :cond_1

    .line 12
    .line 13
    :try_start_0
    iget-object v0, p0, Laalr;->e:Ljava/lang/Object;

    .line 14
    .line 15
    sget-object v1, Laawt;->a:Laawt;

    .line 16
    .line 17
    sget-object v2, Lyow;->a:Lyow;

    .line 18
    .line 19
    check-cast v0, Laawg;

    .line 20
    .line 21
    invoke-static {v2, v0, v1}, Laaxe;->v(Laaxe;Laawg;Laawt;)Laaxe;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    check-cast v0, Lyow;

    .line 26
    .line 27
    iget v1, v0, Lyow;->b:I

    .line 28
    .line 29
    if-nez v1, :cond_0

    .line 30
    .line 31
    iget-object v1, p0, Laalr;->a:Ljava/lang/Object;

    .line 32
    .line 33
    check-cast v1, Lydv;

    .line 34
    .line 35
    invoke-static {v1}, Lyhb;->f(Lydv;)Lygh;

    .line 36
    .line 37
    .line 38
    move-result-object v1

    .line 39
    iget-object v0, v0, Lyow;->c:Laawg;

    .line 40
    .line 41
    invoke-virtual {v0}, Laawg;->A()[B

    .line 42
    .line 43
    .line 44
    move-result-object v0

    .line 45
    invoke-static {v0}, Lwin;->w([B)Lwin;

    .line 46
    .line 47
    .line 48
    move-result-object v0

    .line 49
    iget-object p0, p0, Laalr;->b:Ljava/lang/Object;

    .line 50
    .line 51
    check-cast p0, Ljava/lang/Integer;

    .line 52
    .line 53
    invoke-static {v1, v0, p0}, Lygf;->d(Lygh;Lwin;Ljava/lang/Integer;)Lygf;

    .line 54
    .line 55
    .line 56
    move-result-object p0

    .line 57
    return-object p0

    .line 58
    :cond_0
    new-instance p0, Ljava/security/GeneralSecurityException;

    .line 59
    .line 60
    const-string v0, "Only version 0 keys are accepted"

    .line 61
    .line 62
    invoke-direct {p0, v0}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 63
    .line 64
    .line 65
    throw p0
    :try_end_0
    .catch Laaya; {:try_start_0 .. :try_end_0} :catch_0

    .line 66
    :catch_0
    new-instance p0, Ljava/security/GeneralSecurityException;

    .line 67
    .line 68
    const-string v0, "Parsing XChaCha20Poly1305Key failed"

    .line 69
    .line 70
    invoke-direct {p0, v0}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 71
    .line 72
    .line 73
    throw p0

    .line 74
    :cond_1
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 75
    .line 76
    const-string v0, "Wrong type URL in call to XChaCha20Poly1305ProtoSerialization.parseKey"

    .line 77
    .line 78
    invoke-direct {p0, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 79
    .line 80
    .line 81
    throw p0
.end method

.method public static d(Lygf;)Laalr;
    .locals 4

    .line 1
    sget-object v0, Lyow;->a:Lyow;

    .line 2
    .line 3
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    iget-object v1, p0, Lygf;->d:Lwin;

    .line 8
    .line 9
    invoke-virtual {v1}, Lwin;->j()[B

    .line 10
    .line 11
    .line 12
    move-result-object v1

    .line 13
    invoke-static {v1}, Laawg;->s([B)Laawg;

    .line 14
    .line 15
    .line 16
    move-result-object v1

    .line 17
    invoke-virtual {v0}, Laawz;->O()V

    .line 18
    .line 19
    .line 20
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 21
    .line 22
    check-cast v2, Lyow;

    .line 23
    .line 24
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 25
    .line 26
    .line 27
    iput-object v1, v2, Lyow;->c:Laawg;

    .line 28
    .line 29
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 30
    .line 31
    .line 32
    move-result-object v0

    .line 33
    check-cast v0, Lyow;

    .line 34
    .line 35
    invoke-virtual {v0}, Laavp;->h()Laawg;

    .line 36
    .line 37
    .line 38
    move-result-object v0

    .line 39
    iget-object v1, p0, Lygf;->a:Lygi;

    .line 40
    .line 41
    iget-object v1, v1, Lygi;->a:Lygh;

    .line 42
    .line 43
    sget-object v2, Lydu;->b:Lydu;

    .line 44
    .line 45
    invoke-static {v1}, Lyhb;->e(Lygh;)Lydv;

    .line 46
    .line 47
    .line 48
    move-result-object v1

    .line 49
    iget-object p0, p0, Lygf;->c:Ljava/lang/Integer;

    .line 50
    .line 51
    const-string v3, "type.googleapis.com/google.crypto.tink.XChaCha20Poly1305Key"

    .line 52
    .line 53
    invoke-static {v3, v0, v2, v1, p0}, Laalr;->k(Ljava/lang/String;Laawg;Lydu;Lydv;Ljava/lang/Integer;)Laalr;

    .line 54
    .line 55
    .line 56
    move-result-object p0

    .line 57
    return-object p0
.end method

.method private static e(Lygh;)Lydv;
    .locals 2

    .line 1
    sget-object v0, Lygh;->a:Lygh;

    .line 2
    .line 3
    invoke-virtual {p0, v0}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    sget-object p0, Lydv;->b:Lydv;

    .line 10
    .line 11
    goto :goto_0

    .line 12
    :cond_0
    sget-object v0, Lygh;->b:Lygh;

    .line 13
    .line 14
    invoke-virtual {p0, v0}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 15
    .line 16
    .line 17
    move-result v0

    .line 18
    if-eqz v0, :cond_1

    .line 19
    .line 20
    sget-object p0, Lydv;->e:Lydv;

    .line 21
    .line 22
    goto :goto_0

    .line 23
    :cond_1
    sget-object v0, Lygh;->c:Lygh;

    .line 24
    .line 25
    invoke-virtual {p0, v0}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 26
    .line 27
    .line 28
    move-result v0

    .line 29
    if-eqz v0, :cond_2

    .line 30
    .line 31
    sget-object p0, Lydv;->d:Lydv;

    .line 32
    .line 33
    :goto_0
    return-object p0

    .line 34
    :cond_2
    iget-object p0, p0, Lygh;->d:Ljava/lang/String;

    .line 35
    .line 36
    new-instance v0, Ljava/security/GeneralSecurityException;

    .line 37
    .line 38
    const-string v1, "Unable to serialize variant: "

    .line 39
    .line 40
    invoke-virtual {v1, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 41
    .line 42
    .line 43
    move-result-object p0

    .line 44
    invoke-direct {v0, p0}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 45
    .line 46
    .line 47
    throw v0
.end method

.method private static f(Lydv;)Lygh;
    .locals 2

    .line 1
    sget-object v0, Lydv;->b:Lydv;

    .line 2
    .line 3
    if-ne p0, v0, :cond_0

    .line 4
    .line 5
    sget-object p0, Lygh;->a:Lygh;

    .line 6
    .line 7
    goto :goto_0

    .line 8
    :cond_0
    sget-object v0, Lydv;->e:Lydv;

    .line 9
    .line 10
    if-eq p0, v0, :cond_2

    .line 11
    .line 12
    sget-object v0, Lydv;->c:Lydv;

    .line 13
    .line 14
    if-eq p0, v0, :cond_2

    .line 15
    .line 16
    sget-object v0, Lydv;->d:Lydv;

    .line 17
    .line 18
    if-ne p0, v0, :cond_1

    .line 19
    .line 20
    sget-object p0, Lygh;->c:Lygh;

    .line 21
    .line 22
    goto :goto_0

    .line 23
    :cond_1
    new-instance v0, Ljava/security/GeneralSecurityException;

    .line 24
    .line 25
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 30
    .line 31
    .line 32
    move-result-object p0

    .line 33
    const-string v1, "Unable to parse OutputPrefixType: "

    .line 34
    .line 35
    invoke-virtual {v1, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 36
    .line 37
    .line 38
    move-result-object p0

    .line 39
    invoke-direct {v0, p0}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 40
    .line 41
    .line 42
    throw v0

    .line 43
    :cond_2
    sget-object p0, Lygh;->b:Lygh;

    .line 44
    .line 45
    :goto_0
    return-object p0
.end method
