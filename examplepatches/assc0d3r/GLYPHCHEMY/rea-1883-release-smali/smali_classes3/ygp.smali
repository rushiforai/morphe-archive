.class public final Lygp;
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
    const/4 v1, 0x5

    .line 4
    invoke-direct {v0, v1}, Lyfu;-><init>(I)V

    .line 5
    .line 6
    .line 7
    new-instance v2, Lykv;

    .line 8
    .line 9
    const-class v3, Lyfe;

    .line 10
    .line 11
    invoke-direct {v2, v3, v0}, Lykv;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 12
    .line 13
    .line 14
    sput-object v2, Lygp;->a:Lykv;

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
    const-string v3, "type.googleapis.com/google.crypto.tink.AesGcmSivKey"

    .line 24
    .line 25
    invoke-direct {v2, v3, v0}, Lykv;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 26
    .line 27
    .line 28
    sput-object v2, Lygp;->b:Lykv;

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
    const-class v4, Lyfb;

    .line 38
    .line 39
    invoke-direct {v2, v4, v0}, Lykv;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 40
    .line 41
    .line 42
    sput-object v2, Lygp;->c:Lykv;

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
    sput-object v1, Lygp;->d:Lykv;

    .line 55
    .line 56
    return-void
.end method

.method public static a(Lyfe;)Lzzx;
    .locals 3

    .line 1
    iget-object v0, p0, Lyfe;->b:Lyfd;

    .line 2
    .line 3
    invoke-static {v0}, Lygp;->e(Lyfd;)Lydv;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sget-object v1, Lynj;->a:Lynj;

    .line 8
    .line 9
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 10
    .line 11
    .line 12
    move-result-object v1

    .line 13
    invoke-virtual {v1}, Laawz;->O()V

    .line 14
    .line 15
    .line 16
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 17
    .line 18
    check-cast v2, Lynj;

    .line 19
    .line 20
    iget p0, p0, Lyfe;->a:I

    .line 21
    .line 22
    iput p0, v2, Lynj;->b:I

    .line 23
    .line 24
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    check-cast p0, Lynj;

    .line 29
    .line 30
    invoke-virtual {p0}, Laavp;->h()Laawg;

    .line 31
    .line 32
    .line 33
    move-result-object p0

    .line 34
    const-string v1, "type.googleapis.com/google.crypto.tink.AesGcmSivKey"

    .line 35
    .line 36
    invoke-static {v1, v0, p0}, Lzzx;->j(Ljava/lang/String;Lydv;Laawg;)Lzzx;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    return-object p0
.end method

.method public static b(Lzzx;)Lyfe;
    .locals 3

    .line 1
    iget-object v0, p0, Lzzx;->c:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast v0, Ljava/lang/String;

    .line 4
    .line 5
    const-string v1, "type.googleapis.com/google.crypto.tink.AesGcmSivKey"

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
    sget-object v2, Lynj;->a:Lynj;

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
    check-cast v0, Lynj;
    :try_end_0
    .catch Laaya; {:try_start_0 .. :try_end_0} :catch_0

    .line 26
    .line 27
    iget v1, v0, Lynj;->c:I

    .line 28
    .line 29
    if-nez v1, :cond_0

    .line 30
    .line 31
    new-instance v1, Laaqm;

    .line 32
    .line 33
    const/4 v2, 0x0

    .line 34
    invoke-direct {v1, v2, v2, v2}, Laaqm;-><init>([B[B[B)V

    .line 35
    .line 36
    .line 37
    iget v0, v0, Lynj;->b:I

    .line 38
    .line 39
    invoke-virtual {v1, v0}, Laaqm;->f(I)V

    .line 40
    .line 41
    .line 42
    iget-object p0, p0, Lzzx;->b:Ljava/lang/Object;

    .line 43
    .line 44
    check-cast p0, Lydv;

    .line 45
    .line 46
    invoke-static {p0}, Lygp;->f(Lydv;)Lyfd;

    .line 47
    .line 48
    .line 49
    move-result-object p0

    .line 50
    iput-object p0, v1, Laaqm;->a:Ljava/lang/Object;

    .line 51
    .line 52
    invoke-virtual {v1}, Laaqm;->e()Lyfe;

    .line 53
    .line 54
    .line 55
    move-result-object p0

    .line 56
    return-object p0

    .line 57
    :cond_0
    new-instance p0, Ljava/security/GeneralSecurityException;

    .line 58
    .line 59
    const-string v0, "Only version 0 parameters are accepted"

    .line 60
    .line 61
    invoke-direct {p0, v0}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 62
    .line 63
    .line 64
    throw p0

    .line 65
    :catch_0
    move-exception p0

    .line 66
    new-instance v0, Ljava/security/GeneralSecurityException;

    .line 67
    .line 68
    const-string v1, "Parsing AesGcmSivParameters failed: "

    .line 69
    .line 70
    invoke-direct {v0, v1, p0}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 71
    .line 72
    .line 73
    throw v0

    .line 74
    :cond_1
    iget-object p0, p0, Lzzx;->c:Ljava/lang/Object;

    .line 75
    .line 76
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 77
    .line 78
    .line 79
    move-result-object p0

    .line 80
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 81
    .line 82
    const-string v1, "Wrong type URL in call to AesGcmSivProtoSerialization.parseParameters: "

    .line 83
    .line 84
    invoke-virtual {v1, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 85
    .line 86
    .line 87
    move-result-object p0

    .line 88
    invoke-direct {v0, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 89
    .line 90
    .line 91
    throw v0
.end method

.method public static c(Laalr;)Lyfb;
    .locals 3

    .line 1
    iget-object v0, p0, Laalr;->c:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast v0, Ljava/lang/String;

    .line 4
    .line 5
    const-string v1, "type.googleapis.com/google.crypto.tink.AesGcmSivKey"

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
    sget-object v2, Lyni;->a:Lyni;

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
    check-cast v0, Lyni;

    .line 26
    .line 27
    iget v1, v0, Lyni;->b:I

    .line 28
    .line 29
    if-nez v1, :cond_0

    .line 30
    .line 31
    new-instance v1, Laaqm;

    .line 32
    .line 33
    const/4 v2, 0x0

    .line 34
    invoke-direct {v1, v2, v2, v2}, Laaqm;-><init>([B[B[B)V

    .line 35
    .line 36
    .line 37
    iget-object v2, v0, Lyni;->c:Laawg;

    .line 38
    .line 39
    invoke-virtual {v2}, Laawg;->c()I

    .line 40
    .line 41
    .line 42
    move-result v2

    .line 43
    invoke-virtual {v1, v2}, Laaqm;->f(I)V

    .line 44
    .line 45
    .line 46
    iget-object v2, p0, Laalr;->a:Ljava/lang/Object;

    .line 47
    .line 48
    check-cast v2, Lydv;

    .line 49
    .line 50
    invoke-static {v2}, Lygp;->f(Lydv;)Lyfd;

    .line 51
    .line 52
    .line 53
    move-result-object v2

    .line 54
    iput-object v2, v1, Laaqm;->a:Ljava/lang/Object;

    .line 55
    .line 56
    invoke-virtual {v1}, Laaqm;->e()Lyfe;

    .line 57
    .line 58
    .line 59
    move-result-object v1

    .line 60
    iget-object v0, v0, Lyni;->c:Laawg;

    .line 61
    .line 62
    invoke-virtual {v0}, Laawg;->A()[B

    .line 63
    .line 64
    .line 65
    move-result-object v0

    .line 66
    invoke-static {v0}, Lwin;->w([B)Lwin;

    .line 67
    .line 68
    .line 69
    move-result-object v0

    .line 70
    iget-object p0, p0, Laalr;->b:Ljava/lang/Object;

    .line 71
    .line 72
    check-cast p0, Ljava/lang/Integer;

    .line 73
    .line 74
    invoke-static {v1, v0, p0}, Lswy;->m(Lyfe;Lwin;Ljava/lang/Integer;)Lyfb;

    .line 75
    .line 76
    .line 77
    move-result-object p0

    .line 78
    return-object p0

    .line 79
    :cond_0
    new-instance p0, Ljava/security/GeneralSecurityException;

    .line 80
    .line 81
    const-string v0, "Only version 0 keys are accepted"

    .line 82
    .line 83
    invoke-direct {p0, v0}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 84
    .line 85
    .line 86
    throw p0
    :try_end_0
    .catch Laaya; {:try_start_0 .. :try_end_0} :catch_0

    .line 87
    :catch_0
    new-instance p0, Ljava/security/GeneralSecurityException;

    .line 88
    .line 89
    const-string v0, "Parsing AesGcmSivKey failed"

    .line 90
    .line 91
    invoke-direct {p0, v0}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 92
    .line 93
    .line 94
    throw p0

    .line 95
    :cond_1
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 96
    .line 97
    const-string v0, "Wrong type URL in call to AesGcmSivProtoSerialization.parseKey"

    .line 98
    .line 99
    invoke-direct {p0, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 100
    .line 101
    .line 102
    throw p0
.end method

.method public static d(Lyfb;)Laalr;
    .locals 4

    .line 1
    sget-object v0, Lyni;->a:Lyni;

    .line 2
    .line 3
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    iget-object v1, p0, Lyfb;->d:Lwin;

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
    check-cast v2, Lyni;

    .line 23
    .line 24
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 25
    .line 26
    .line 27
    iput-object v1, v2, Lyni;->c:Laawg;

    .line 28
    .line 29
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 30
    .line 31
    .line 32
    move-result-object v0

    .line 33
    check-cast v0, Lyni;

    .line 34
    .line 35
    invoke-virtual {v0}, Laavp;->h()Laawg;

    .line 36
    .line 37
    .line 38
    move-result-object v0

    .line 39
    iget-object v1, p0, Lyfb;->a:Lyfe;

    .line 40
    .line 41
    iget-object v1, v1, Lyfe;->b:Lyfd;

    .line 42
    .line 43
    sget-object v2, Lydu;->b:Lydu;

    .line 44
    .line 45
    invoke-static {v1}, Lygp;->e(Lyfd;)Lydv;

    .line 46
    .line 47
    .line 48
    move-result-object v1

    .line 49
    iget-object p0, p0, Lyfb;->c:Ljava/lang/Integer;

    .line 50
    .line 51
    const-string v3, "type.googleapis.com/google.crypto.tink.AesGcmSivKey"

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

.method private static e(Lyfd;)Lydv;
    .locals 2

    .line 1
    sget-object v0, Lyfd;->a:Lyfd;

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
    sget-object v0, Lyfd;->b:Lyfd;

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
    sget-object v0, Lyfd;->c:Lyfd;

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

.method private static f(Lydv;)Lyfd;
    .locals 2

    .line 1
    sget-object v0, Lydv;->b:Lydv;

    .line 2
    .line 3
    if-ne p0, v0, :cond_0

    .line 4
    .line 5
    sget-object p0, Lyfd;->a:Lyfd;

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
    sget-object p0, Lyfd;->c:Lyfd;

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
    sget-object p0, Lyfd;->b:Lyfd;

    .line 44
    .line 45
    :goto_0
    return-object p0
.end method
