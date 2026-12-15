.class public final Lygn;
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
    const/4 v1, 0x4

    .line 4
    invoke-direct {v0, v1}, Lyfu;-><init>(I)V

    .line 5
    .line 6
    .line 7
    new-instance v2, Lykv;

    .line 8
    .line 9
    const-class v3, Lyfa;

    .line 10
    .line 11
    invoke-direct {v2, v3, v0}, Lykv;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 12
    .line 13
    .line 14
    sput-object v2, Lygn;->a:Lykv;

    .line 15
    .line 16
    new-instance v0, Lyfv;

    .line 17
    .line 18
    invoke-direct {v0, v1}, Lyfv;-><init>(I)V

    .line 19
    .line 20
    .line 21
    new-instance v2, Lykv;

    .line 22
    .line 23
    const-string v3, "type.googleapis.com/google.crypto.tink.AesGcmKey"

    .line 24
    .line 25
    invoke-direct {v2, v3, v0}, Lykv;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 26
    .line 27
    .line 28
    sput-object v2, Lygn;->b:Lykv;

    .line 29
    .line 30
    new-instance v0, Lyfw;

    .line 31
    .line 32
    invoke-direct {v0, v1}, Lyfw;-><init>(I)V

    .line 33
    .line 34
    .line 35
    new-instance v2, Lykv;

    .line 36
    .line 37
    const-class v4, Lyew;

    .line 38
    .line 39
    invoke-direct {v2, v4, v0}, Lykv;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 40
    .line 41
    .line 42
    sput-object v2, Lygn;->c:Lykv;

    .line 43
    .line 44
    new-instance v0, Lyfx;

    .line 45
    .line 46
    invoke-direct {v0, v1}, Lyfx;-><init>(I)V

    .line 47
    .line 48
    .line 49
    new-instance v1, Lykv;

    .line 50
    .line 51
    invoke-direct {v1, v3, v0}, Lykv;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 52
    .line 53
    .line 54
    sput-object v1, Lygn;->d:Lykv;

    .line 55
    .line 56
    return-void
.end method

.method public static a(Lyfa;)Lzzx;
    .locals 3

    .line 1
    invoke-static {p0}, Lygn;->g(Lyfa;)V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lyfa;->d:Lyez;

    .line 5
    .line 6
    invoke-static {v0}, Lygn;->e(Lyez;)Lydv;

    .line 7
    .line 8
    .line 9
    move-result-object v0

    .line 10
    sget-object v1, Lynh;->a:Lynh;

    .line 11
    .line 12
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 13
    .line 14
    .line 15
    move-result-object v1

    .line 16
    invoke-virtual {v1}, Laawz;->O()V

    .line 17
    .line 18
    .line 19
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 20
    .line 21
    check-cast v2, Lynh;

    .line 22
    .line 23
    iget p0, p0, Lyfa;->a:I

    .line 24
    .line 25
    iput p0, v2, Lynh;->b:I

    .line 26
    .line 27
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    check-cast p0, Lynh;

    .line 32
    .line 33
    invoke-virtual {p0}, Laavp;->h()Laawg;

    .line 34
    .line 35
    .line 36
    move-result-object p0

    .line 37
    const-string v1, "type.googleapis.com/google.crypto.tink.AesGcmKey"

    .line 38
    .line 39
    invoke-static {v1, v0, p0}, Lzzx;->j(Ljava/lang/String;Lydv;Laawg;)Lzzx;

    .line 40
    .line 41
    .line 42
    move-result-object p0

    .line 43
    return-object p0
.end method

.method public static b(Lzzx;)Lyfa;
    .locals 3

    .line 1
    iget-object v0, p0, Lzzx;->c:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast v0, Ljava/lang/String;

    .line 4
    .line 5
    const-string v1, "type.googleapis.com/google.crypto.tink.AesGcmKey"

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
    sget-object v2, Lynh;->a:Lynh;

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
    check-cast v0, Lynh;
    :try_end_0
    .catch Laaya; {:try_start_0 .. :try_end_0} :catch_0

    .line 26
    .line 27
    iget v1, v0, Lynh;->c:I

    .line 28
    .line 29
    if-nez v1, :cond_0

    .line 30
    .line 31
    new-instance v1, Lymc;

    .line 32
    .line 33
    const/4 v2, 0x0

    .line 34
    invoke-direct {v1, v2}, Lymc;-><init>([B)V

    .line 35
    .line 36
    .line 37
    iget v0, v0, Lynh;->b:I

    .line 38
    .line 39
    invoke-virtual {v1, v0}, Lymc;->f(I)V

    .line 40
    .line 41
    .line 42
    invoke-virtual {v1}, Lymc;->e()V

    .line 43
    .line 44
    .line 45
    invoke-virtual {v1}, Lymc;->g()V

    .line 46
    .line 47
    .line 48
    iget-object p0, p0, Lzzx;->b:Ljava/lang/Object;

    .line 49
    .line 50
    check-cast p0, Lydv;

    .line 51
    .line 52
    invoke-static {p0}, Lygn;->f(Lydv;)Lyez;

    .line 53
    .line 54
    .line 55
    move-result-object p0

    .line 56
    iput-object p0, v1, Lymc;->a:Ljava/lang/Object;

    .line 57
    .line 58
    invoke-virtual {v1}, Lymc;->d()Lyfa;

    .line 59
    .line 60
    .line 61
    move-result-object p0

    .line 62
    return-object p0

    .line 63
    :cond_0
    new-instance p0, Ljava/security/GeneralSecurityException;

    .line 64
    .line 65
    const-string v0, "Only version 0 parameters are accepted"

    .line 66
    .line 67
    invoke-direct {p0, v0}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 68
    .line 69
    .line 70
    throw p0

    .line 71
    :catch_0
    move-exception p0

    .line 72
    new-instance v0, Ljava/security/GeneralSecurityException;

    .line 73
    .line 74
    const-string v1, "Parsing AesGcmParameters failed: "

    .line 75
    .line 76
    invoke-direct {v0, v1, p0}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 77
    .line 78
    .line 79
    throw v0

    .line 80
    :cond_1
    iget-object p0, p0, Lzzx;->c:Ljava/lang/Object;

    .line 81
    .line 82
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 83
    .line 84
    .line 85
    move-result-object p0

    .line 86
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 87
    .line 88
    const-string v1, "Wrong type URL in call to AesGcmProtoSerialization.parseParameters: "

    .line 89
    .line 90
    invoke-virtual {v1, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 91
    .line 92
    .line 93
    move-result-object p0

    .line 94
    invoke-direct {v0, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 95
    .line 96
    .line 97
    throw v0
.end method

.method public static c(Laalr;)Lyew;
    .locals 3

    .line 1
    iget-object v0, p0, Laalr;->c:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast v0, Ljava/lang/String;

    .line 4
    .line 5
    const-string v1, "type.googleapis.com/google.crypto.tink.AesGcmKey"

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
    sget-object v2, Lyng;->a:Lyng;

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
    check-cast v0, Lyng;

    .line 26
    .line 27
    iget v1, v0, Lyng;->b:I

    .line 28
    .line 29
    if-nez v1, :cond_0

    .line 30
    .line 31
    new-instance v1, Lymc;

    .line 32
    .line 33
    const/4 v2, 0x0

    .line 34
    invoke-direct {v1, v2}, Lymc;-><init>([B)V

    .line 35
    .line 36
    .line 37
    iget-object v2, v0, Lyng;->c:Laawg;

    .line 38
    .line 39
    invoke-virtual {v2}, Laawg;->c()I

    .line 40
    .line 41
    .line 42
    move-result v2

    .line 43
    invoke-virtual {v1, v2}, Lymc;->f(I)V

    .line 44
    .line 45
    .line 46
    invoke-virtual {v1}, Lymc;->e()V

    .line 47
    .line 48
    .line 49
    invoke-virtual {v1}, Lymc;->g()V

    .line 50
    .line 51
    .line 52
    iget-object v2, p0, Laalr;->a:Ljava/lang/Object;

    .line 53
    .line 54
    check-cast v2, Lydv;

    .line 55
    .line 56
    invoke-static {v2}, Lygn;->f(Lydv;)Lyez;

    .line 57
    .line 58
    .line 59
    move-result-object v2

    .line 60
    iput-object v2, v1, Lymc;->a:Ljava/lang/Object;

    .line 61
    .line 62
    invoke-virtual {v1}, Lymc;->d()Lyfa;

    .line 63
    .line 64
    .line 65
    move-result-object v1

    .line 66
    iget-object v0, v0, Lyng;->c:Laawg;

    .line 67
    .line 68
    invoke-virtual {v0}, Laawg;->A()[B

    .line 69
    .line 70
    .line 71
    move-result-object v0

    .line 72
    invoke-static {v0}, Lwin;->w([B)Lwin;

    .line 73
    .line 74
    .line 75
    move-result-object v0

    .line 76
    iget-object p0, p0, Laalr;->b:Ljava/lang/Object;

    .line 77
    .line 78
    check-cast p0, Ljava/lang/Integer;

    .line 79
    .line 80
    invoke-static {v1, v0, p0}, Lswy;->n(Lyfa;Lwin;Ljava/lang/Integer;)Lyew;

    .line 81
    .line 82
    .line 83
    move-result-object p0

    .line 84
    return-object p0

    .line 85
    :cond_0
    new-instance p0, Ljava/security/GeneralSecurityException;

    .line 86
    .line 87
    const-string v0, "Only version 0 keys are accepted"

    .line 88
    .line 89
    invoke-direct {p0, v0}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 90
    .line 91
    .line 92
    throw p0
    :try_end_0
    .catch Laaya; {:try_start_0 .. :try_end_0} :catch_0

    .line 93
    :catch_0
    new-instance p0, Ljava/security/GeneralSecurityException;

    .line 94
    .line 95
    const-string v0, "Parsing AesGcmKey failed"

    .line 96
    .line 97
    invoke-direct {p0, v0}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 98
    .line 99
    .line 100
    throw p0

    .line 101
    :cond_1
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 102
    .line 103
    const-string v0, "Wrong type URL in call to AesGcmProtoSerialization.parseKey"

    .line 104
    .line 105
    invoke-direct {p0, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 106
    .line 107
    .line 108
    throw p0
.end method

.method public static d(Lyew;)Laalr;
    .locals 4

    .line 1
    iget-object v0, p0, Lyew;->a:Lyfa;

    .line 2
    .line 3
    invoke-static {v0}, Lygn;->g(Lyfa;)V

    .line 4
    .line 5
    .line 6
    sget-object v1, Lyng;->a:Lyng;

    .line 7
    .line 8
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 9
    .line 10
    .line 11
    move-result-object v1

    .line 12
    iget-object v2, p0, Lyew;->d:Lwin;

    .line 13
    .line 14
    invoke-virtual {v2}, Lwin;->j()[B

    .line 15
    .line 16
    .line 17
    move-result-object v2

    .line 18
    invoke-static {v2}, Laawg;->s([B)Laawg;

    .line 19
    .line 20
    .line 21
    move-result-object v2

    .line 22
    invoke-virtual {v1}, Laawz;->O()V

    .line 23
    .line 24
    .line 25
    iget-object v3, v1, Laawz;->b:Laaxe;

    .line 26
    .line 27
    check-cast v3, Lyng;

    .line 28
    .line 29
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 30
    .line 31
    .line 32
    iput-object v2, v3, Lyng;->c:Laawg;

    .line 33
    .line 34
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 35
    .line 36
    .line 37
    move-result-object v1

    .line 38
    check-cast v1, Lyng;

    .line 39
    .line 40
    invoke-virtual {v1}, Laavp;->h()Laawg;

    .line 41
    .line 42
    .line 43
    move-result-object v1

    .line 44
    iget-object v0, v0, Lyfa;->d:Lyez;

    .line 45
    .line 46
    sget-object v2, Lydu;->b:Lydu;

    .line 47
    .line 48
    invoke-static {v0}, Lygn;->e(Lyez;)Lydv;

    .line 49
    .line 50
    .line 51
    move-result-object v0

    .line 52
    iget-object p0, p0, Lyew;->c:Ljava/lang/Integer;

    .line 53
    .line 54
    const-string v3, "type.googleapis.com/google.crypto.tink.AesGcmKey"

    .line 55
    .line 56
    invoke-static {v3, v1, v2, v0, p0}, Laalr;->k(Ljava/lang/String;Laawg;Lydu;Lydv;Ljava/lang/Integer;)Laalr;

    .line 57
    .line 58
    .line 59
    move-result-object p0

    .line 60
    return-object p0
.end method

.method private static e(Lyez;)Lydv;
    .locals 2

    .line 1
    sget-object v0, Lyez;->a:Lyez;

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
    sget-object v0, Lyez;->b:Lyez;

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
    sget-object v0, Lyez;->c:Lyez;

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
    new-instance v0, Ljava/security/GeneralSecurityException;

    .line 35
    .line 36
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 41
    .line 42
    .line 43
    move-result-object p0

    .line 44
    const-string v1, "Unable to serialize variant: "

    .line 45
    .line 46
    invoke-virtual {v1, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 47
    .line 48
    .line 49
    move-result-object p0

    .line 50
    invoke-direct {v0, p0}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 51
    .line 52
    .line 53
    throw v0
.end method

.method private static f(Lydv;)Lyez;
    .locals 2

    .line 1
    sget-object v0, Lydv;->b:Lydv;

    .line 2
    .line 3
    if-ne p0, v0, :cond_0

    .line 4
    .line 5
    sget-object p0, Lyez;->a:Lyez;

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
    sget-object p0, Lyez;->c:Lyez;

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
    sget-object p0, Lyez;->b:Lyez;

    .line 44
    .line 45
    :goto_0
    return-object p0
.end method

.method private static g(Lyfa;)V
    .locals 1

    .line 1
    iget v0, p0, Lyfa;->c:I

    .line 2
    .line 3
    iget p0, p0, Lyfa;->b:I

    .line 4
    .line 5
    return-void
.end method
