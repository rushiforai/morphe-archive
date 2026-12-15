.class public final Lyha;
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
    const/4 v1, 0x7

    .line 4
    invoke-direct {v0, v1}, Lyfu;-><init>(I)V

    .line 5
    .line 6
    .line 7
    new-instance v2, Lykv;

    .line 8
    .line 9
    const-class v3, Lyge;

    .line 10
    .line 11
    invoke-direct {v2, v3, v0}, Lykv;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 12
    .line 13
    .line 14
    sput-object v2, Lyha;->a:Lykv;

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
    const-string v3, "type.googleapis.com/google.crypto.tink.XAesGcmKey"

    .line 24
    .line 25
    invoke-direct {v2, v3, v0}, Lykv;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 26
    .line 27
    .line 28
    sput-object v2, Lyha;->b:Lykv;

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
    const-class v4, Lygb;

    .line 38
    .line 39
    invoke-direct {v2, v4, v0}, Lykv;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 40
    .line 41
    .line 42
    sput-object v2, Lyha;->c:Lykv;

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
    sput-object v1, Lyha;->d:Lykv;

    .line 55
    .line 56
    return-void
.end method

.method public static a(Lyge;)Lzzx;
    .locals 4

    .line 1
    iget-object v0, p0, Lyge;->a:Lygd;

    .line 2
    .line 3
    invoke-static {v0}, Lyha;->e(Lygd;)Lydv;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sget-object v1, Lyou;->a:Lyou;

    .line 8
    .line 9
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 10
    .line 11
    .line 12
    move-result-object v1

    .line 13
    sget-object v2, Lyov;->a:Lyov;

    .line 14
    .line 15
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 16
    .line 17
    .line 18
    move-result-object v2

    .line 19
    invoke-virtual {v2}, Laawz;->O()V

    .line 20
    .line 21
    .line 22
    iget-object v3, v2, Laawz;->b:Laaxe;

    .line 23
    .line 24
    check-cast v3, Lyov;

    .line 25
    .line 26
    iget p0, p0, Lyge;->b:I

    .line 27
    .line 28
    iput p0, v3, Lyov;->b:I

    .line 29
    .line 30
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 31
    .line 32
    .line 33
    move-result-object p0

    .line 34
    check-cast p0, Lyov;

    .line 35
    .line 36
    invoke-virtual {v1}, Laawz;->O()V

    .line 37
    .line 38
    .line 39
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 40
    .line 41
    check-cast v2, Lyou;

    .line 42
    .line 43
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 44
    .line 45
    .line 46
    iput-object p0, v2, Lyou;->d:Lyov;

    .line 47
    .line 48
    iget p0, v2, Lyou;->b:I

    .line 49
    .line 50
    or-int/lit8 p0, p0, 0x1

    .line 51
    .line 52
    iput p0, v2, Lyou;->b:I

    .line 53
    .line 54
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 55
    .line 56
    .line 57
    move-result-object p0

    .line 58
    check-cast p0, Lyou;

    .line 59
    .line 60
    invoke-virtual {p0}, Laavp;->h()Laawg;

    .line 61
    .line 62
    .line 63
    move-result-object p0

    .line 64
    const-string v1, "type.googleapis.com/google.crypto.tink.XAesGcmKey"

    .line 65
    .line 66
    invoke-static {v1, v0, p0}, Lzzx;->j(Ljava/lang/String;Lydv;Laawg;)Lzzx;

    .line 67
    .line 68
    .line 69
    move-result-object p0

    .line 70
    return-object p0
.end method

.method public static b(Lzzx;)Lyge;
    .locals 3

    .line 1
    iget-object v0, p0, Lzzx;->c:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast v0, Ljava/lang/String;

    .line 4
    .line 5
    const-string v1, "type.googleapis.com/google.crypto.tink.XAesGcmKey"

    .line 6
    .line 7
    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-eqz v0, :cond_2

    .line 12
    .line 13
    :try_start_0
    iget-object v0, p0, Lzzx;->a:Ljava/lang/Object;

    .line 14
    .line 15
    sget-object v1, Laawt;->a:Laawt;

    .line 16
    .line 17
    sget-object v2, Lyou;->a:Lyou;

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
    check-cast v0, Lyou;
    :try_end_0
    .catch Laaya; {:try_start_0 .. :try_end_0} :catch_0

    .line 26
    .line 27
    iget v1, v0, Lyou;->c:I

    .line 28
    .line 29
    if-nez v1, :cond_1

    .line 30
    .line 31
    iget-object p0, p0, Lzzx;->b:Ljava/lang/Object;

    .line 32
    .line 33
    check-cast p0, Lydv;

    .line 34
    .line 35
    invoke-static {p0}, Lyha;->f(Lydv;)Lygd;

    .line 36
    .line 37
    .line 38
    move-result-object p0

    .line 39
    iget-object v0, v0, Lyou;->d:Lyov;

    .line 40
    .line 41
    if-nez v0, :cond_0

    .line 42
    .line 43
    sget-object v0, Lyov;->a:Lyov;

    .line 44
    .line 45
    :cond_0
    iget v0, v0, Lyov;->b:I

    .line 46
    .line 47
    invoke-static {p0, v0}, Lyge;->b(Lygd;I)Lyge;

    .line 48
    .line 49
    .line 50
    move-result-object p0

    .line 51
    return-object p0

    .line 52
    :cond_1
    new-instance p0, Ljava/security/GeneralSecurityException;

    .line 53
    .line 54
    const-string v0, "Only version 0 parameters are accepted"

    .line 55
    .line 56
    invoke-direct {p0, v0}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 57
    .line 58
    .line 59
    throw p0

    .line 60
    :catch_0
    move-exception p0

    .line 61
    new-instance v0, Ljava/security/GeneralSecurityException;

    .line 62
    .line 63
    const-string v1, "Parsing XAesGcmParameters failed: "

    .line 64
    .line 65
    invoke-direct {v0, v1, p0}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 66
    .line 67
    .line 68
    throw v0

    .line 69
    :cond_2
    iget-object p0, p0, Lzzx;->c:Ljava/lang/Object;

    .line 70
    .line 71
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 72
    .line 73
    .line 74
    move-result-object p0

    .line 75
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 76
    .line 77
    const-string v1, "Wrong type URL in call to XAesGcmProtoSerialization.parseParameters: "

    .line 78
    .line 79
    invoke-virtual {v1, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 80
    .line 81
    .line 82
    move-result-object p0

    .line 83
    invoke-direct {v0, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 84
    .line 85
    .line 86
    throw v0
.end method

.method public static c(Laalr;)Lygb;
    .locals 3

    .line 1
    iget-object v0, p0, Laalr;->c:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast v0, Ljava/lang/String;

    .line 4
    .line 5
    const-string v1, "type.googleapis.com/google.crypto.tink.XAesGcmKey"

    .line 6
    .line 7
    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-eqz v0, :cond_3

    .line 12
    .line 13
    :try_start_0
    iget-object v0, p0, Laalr;->e:Ljava/lang/Object;

    .line 14
    .line 15
    sget-object v1, Laawt;->a:Laawt;

    .line 16
    .line 17
    sget-object v2, Lyot;->a:Lyot;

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
    check-cast v0, Lyot;

    .line 26
    .line 27
    iget v1, v0, Lyot;->c:I

    .line 28
    .line 29
    if-nez v1, :cond_2

    .line 30
    .line 31
    iget-object v1, v0, Lyot;->e:Laawg;

    .line 32
    .line 33
    invoke-virtual {v1}, Laawg;->c()I

    .line 34
    .line 35
    .line 36
    move-result v1

    .line 37
    const/16 v2, 0x20

    .line 38
    .line 39
    if-ne v1, v2, :cond_1

    .line 40
    .line 41
    iget-object v1, p0, Laalr;->a:Ljava/lang/Object;

    .line 42
    .line 43
    check-cast v1, Lydv;

    .line 44
    .line 45
    invoke-static {v1}, Lyha;->f(Lydv;)Lygd;

    .line 46
    .line 47
    .line 48
    move-result-object v1

    .line 49
    iget-object v2, v0, Lyot;->d:Lyov;

    .line 50
    .line 51
    if-nez v2, :cond_0

    .line 52
    .line 53
    sget-object v2, Lyov;->a:Lyov;

    .line 54
    .line 55
    :cond_0
    iget v2, v2, Lyov;->b:I

    .line 56
    .line 57
    invoke-static {v1, v2}, Lyge;->b(Lygd;I)Lyge;

    .line 58
    .line 59
    .line 60
    move-result-object v1

    .line 61
    iget-object v0, v0, Lyot;->e:Laawg;

    .line 62
    .line 63
    invoke-virtual {v0}, Laawg;->A()[B

    .line 64
    .line 65
    .line 66
    move-result-object v0

    .line 67
    invoke-static {v0}, Lwin;->w([B)Lwin;

    .line 68
    .line 69
    .line 70
    move-result-object v0

    .line 71
    iget-object p0, p0, Laalr;->b:Ljava/lang/Object;

    .line 72
    .line 73
    check-cast p0, Ljava/lang/Integer;

    .line 74
    .line 75
    invoke-static {v1, v0, p0}, Lygb;->d(Lyge;Lwin;Ljava/lang/Integer;)Lygb;

    .line 76
    .line 77
    .line 78
    move-result-object p0

    .line 79
    return-object p0

    .line 80
    :cond_1
    new-instance p0, Ljava/security/GeneralSecurityException;

    .line 81
    .line 82
    const-string v0, "Only 32 byte key size is accepted"

    .line 83
    .line 84
    invoke-direct {p0, v0}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 85
    .line 86
    .line 87
    throw p0

    .line 88
    :cond_2
    new-instance p0, Ljava/security/GeneralSecurityException;

    .line 89
    .line 90
    const-string v0, "Only version 0 keys are accepted"

    .line 91
    .line 92
    invoke-direct {p0, v0}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 93
    .line 94
    .line 95
    throw p0
    :try_end_0
    .catch Laaya; {:try_start_0 .. :try_end_0} :catch_0

    .line 96
    :catch_0
    new-instance p0, Ljava/security/GeneralSecurityException;

    .line 97
    .line 98
    const-string v0, "Parsing XAesGcmKey failed"

    .line 99
    .line 100
    invoke-direct {p0, v0}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 101
    .line 102
    .line 103
    throw p0

    .line 104
    :cond_3
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 105
    .line 106
    const-string v0, "Wrong type URL in call to XAesGcmProtoSerialization.parseKey"

    .line 107
    .line 108
    invoke-direct {p0, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 109
    .line 110
    .line 111
    throw p0
.end method

.method public static d(Lygb;)Laalr;
    .locals 5

    .line 1
    sget-object v0, Lyot;->a:Lyot;

    .line 2
    .line 3
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    iget-object v1, p0, Lygb;->d:Lwin;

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
    check-cast v2, Lyot;

    .line 23
    .line 24
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 25
    .line 26
    .line 27
    iput-object v1, v2, Lyot;->e:Laawg;

    .line 28
    .line 29
    sget-object v1, Lyov;->a:Lyov;

    .line 30
    .line 31
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 32
    .line 33
    .line 34
    move-result-object v1

    .line 35
    invoke-virtual {v1}, Laawz;->O()V

    .line 36
    .line 37
    .line 38
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 39
    .line 40
    check-cast v2, Lyov;

    .line 41
    .line 42
    iget-object v3, p0, Lygb;->a:Lyge;

    .line 43
    .line 44
    iget v4, v3, Lyge;->b:I

    .line 45
    .line 46
    iput v4, v2, Lyov;->b:I

    .line 47
    .line 48
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 49
    .line 50
    .line 51
    move-result-object v1

    .line 52
    check-cast v1, Lyov;

    .line 53
    .line 54
    invoke-virtual {v0}, Laawz;->O()V

    .line 55
    .line 56
    .line 57
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 58
    .line 59
    check-cast v2, Lyot;

    .line 60
    .line 61
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 62
    .line 63
    .line 64
    iput-object v1, v2, Lyot;->d:Lyov;

    .line 65
    .line 66
    iget v1, v2, Lyot;->b:I

    .line 67
    .line 68
    or-int/lit8 v1, v1, 0x1

    .line 69
    .line 70
    iput v1, v2, Lyot;->b:I

    .line 71
    .line 72
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 73
    .line 74
    .line 75
    move-result-object v0

    .line 76
    check-cast v0, Lyot;

    .line 77
    .line 78
    invoke-virtual {v0}, Laavp;->h()Laawg;

    .line 79
    .line 80
    .line 81
    move-result-object v0

    .line 82
    iget-object v1, v3, Lyge;->a:Lygd;

    .line 83
    .line 84
    sget-object v2, Lydu;->b:Lydu;

    .line 85
    .line 86
    invoke-static {v1}, Lyha;->e(Lygd;)Lydv;

    .line 87
    .line 88
    .line 89
    move-result-object v1

    .line 90
    iget-object p0, p0, Lygb;->c:Ljava/lang/Integer;

    .line 91
    .line 92
    const-string v3, "type.googleapis.com/google.crypto.tink.XAesGcmKey"

    .line 93
    .line 94
    invoke-static {v3, v0, v2, v1, p0}, Laalr;->k(Ljava/lang/String;Laawg;Lydu;Lydv;Ljava/lang/Integer;)Laalr;

    .line 95
    .line 96
    .line 97
    move-result-object p0

    .line 98
    return-object p0
.end method

.method private static e(Lygd;)Lydv;
    .locals 2

    .line 1
    sget-object v0, Lygd;->a:Lygd;

    .line 2
    .line 3
    invoke-static {p0, v0}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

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
    sget-object v0, Lygd;->b:Lygd;

    .line 13
    .line 14
    invoke-static {p0, v0}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 15
    .line 16
    .line 17
    move-result v0

    .line 18
    if-eqz v0, :cond_1

    .line 19
    .line 20
    sget-object p0, Lydv;->d:Lydv;

    .line 21
    .line 22
    :goto_0
    return-object p0

    .line 23
    :cond_1
    iget-object p0, p0, Lygd;->c:Ljava/lang/String;

    .line 24
    .line 25
    new-instance v0, Ljava/security/GeneralSecurityException;

    .line 26
    .line 27
    const-string v1, "Unable to serialize variant: "

    .line 28
    .line 29
    invoke-virtual {v1, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 30
    .line 31
    .line 32
    move-result-object p0

    .line 33
    invoke-direct {v0, p0}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 34
    .line 35
    .line 36
    throw v0
.end method

.method private static f(Lydv;)Lygd;
    .locals 2

    .line 1
    sget-object v0, Lydv;->b:Lydv;

    .line 2
    .line 3
    if-ne p0, v0, :cond_0

    .line 4
    .line 5
    sget-object p0, Lygd;->a:Lygd;

    .line 6
    .line 7
    goto :goto_0

    .line 8
    :cond_0
    sget-object v0, Lydv;->d:Lydv;

    .line 9
    .line 10
    if-ne p0, v0, :cond_1

    .line 11
    .line 12
    sget-object p0, Lygd;->b:Lygd;

    .line 13
    .line 14
    :goto_0
    return-object p0

    .line 15
    :cond_1
    new-instance v0, Ljava/security/GeneralSecurityException;

    .line 16
    .line 17
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    const-string v1, "Unable to parse OutputPrefixType: "

    .line 26
    .line 27
    invoke-virtual {v1, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    invoke-direct {v0, p0}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 32
    .line 33
    .line 34
    throw v0
.end method
