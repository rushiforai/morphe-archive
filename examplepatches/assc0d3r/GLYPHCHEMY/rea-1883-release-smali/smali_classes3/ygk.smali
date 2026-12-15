.class public final Lygk;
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
    const/4 v1, 0x3

    .line 4
    invoke-direct {v0, v1}, Lyfu;-><init>(I)V

    .line 5
    .line 6
    .line 7
    new-instance v2, Lykv;

    .line 8
    .line 9
    const-class v3, Lyev;

    .line 10
    .line 11
    invoke-direct {v2, v3, v0}, Lykv;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 12
    .line 13
    .line 14
    sput-object v2, Lygk;->a:Lykv;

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
    const-string v3, "type.googleapis.com/google.crypto.tink.AesEaxKey"

    .line 24
    .line 25
    invoke-direct {v2, v3, v0}, Lykv;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 26
    .line 27
    .line 28
    sput-object v2, Lygk;->b:Lykv;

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
    const-class v4, Lyes;

    .line 38
    .line 39
    invoke-direct {v2, v4, v0}, Lykv;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 40
    .line 41
    .line 42
    sput-object v2, Lygk;->c:Lykv;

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
    sput-object v1, Lygk;->d:Lykv;

    .line 55
    .line 56
    return-void
.end method

.method public static a(Lyev;)Lzzx;
    .locals 4

    .line 1
    iget-object v0, p0, Lyev;->d:Lyeu;

    .line 2
    .line 3
    invoke-static {v0}, Lygk;->e(Lyeu;)Lydv;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sget-object v1, Lyne;->a:Lyne;

    .line 8
    .line 9
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 10
    .line 11
    .line 12
    move-result-object v1

    .line 13
    invoke-static {p0}, Lygk;->g(Lyev;)Lynf;

    .line 14
    .line 15
    .line 16
    move-result-object v2

    .line 17
    invoke-virtual {v1}, Laawz;->O()V

    .line 18
    .line 19
    .line 20
    iget-object v3, v1, Laawz;->b:Laaxe;

    .line 21
    .line 22
    check-cast v3, Lyne;

    .line 23
    .line 24
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 25
    .line 26
    .line 27
    iput-object v2, v3, Lyne;->c:Lynf;

    .line 28
    .line 29
    iget v2, v3, Lyne;->b:I

    .line 30
    .line 31
    or-int/lit8 v2, v2, 0x1

    .line 32
    .line 33
    iput v2, v3, Lyne;->b:I

    .line 34
    .line 35
    invoke-virtual {v1}, Laawz;->O()V

    .line 36
    .line 37
    .line 38
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 39
    .line 40
    check-cast v2, Lyne;

    .line 41
    .line 42
    iget p0, p0, Lyev;->a:I

    .line 43
    .line 44
    iput p0, v2, Lyne;->d:I

    .line 45
    .line 46
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 47
    .line 48
    .line 49
    move-result-object p0

    .line 50
    check-cast p0, Lyne;

    .line 51
    .line 52
    invoke-virtual {p0}, Laavp;->h()Laawg;

    .line 53
    .line 54
    .line 55
    move-result-object p0

    .line 56
    const-string v1, "type.googleapis.com/google.crypto.tink.AesEaxKey"

    .line 57
    .line 58
    invoke-static {v1, v0, p0}, Lzzx;->j(Ljava/lang/String;Lydv;Laawg;)Lzzx;

    .line 59
    .line 60
    .line 61
    move-result-object p0

    .line 62
    return-object p0
.end method

.method public static b(Lzzx;)Lyev;
    .locals 3

    .line 1
    iget-object v0, p0, Lzzx;->c:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast v0, Ljava/lang/String;

    .line 4
    .line 5
    const-string v1, "type.googleapis.com/google.crypto.tink.AesEaxKey"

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
    sget-object v2, Lyne;->a:Lyne;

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
    check-cast v0, Lyne;
    :try_end_0
    .catch Laaya; {:try_start_0 .. :try_end_0} :catch_0

    .line 26
    .line 27
    new-instance v1, Lymc;

    .line 28
    .line 29
    const/4 v2, 0x0

    .line 30
    invoke-direct {v1, v2, v2}, Lymc;-><init>([B[B)V

    .line 31
    .line 32
    .line 33
    iget v2, v0, Lyne;->d:I

    .line 34
    .line 35
    invoke-virtual {v1, v2}, Lymc;->j(I)V

    .line 36
    .line 37
    .line 38
    iget-object v0, v0, Lyne;->c:Lynf;

    .line 39
    .line 40
    if-nez v0, :cond_0

    .line 41
    .line 42
    sget-object v0, Lynf;->a:Lynf;

    .line 43
    .line 44
    :cond_0
    iget v0, v0, Lynf;->b:I

    .line 45
    .line 46
    invoke-virtual {v1, v0}, Lymc;->i(I)V

    .line 47
    .line 48
    .line 49
    invoke-virtual {v1}, Lymc;->k()V

    .line 50
    .line 51
    .line 52
    iget-object p0, p0, Lzzx;->b:Ljava/lang/Object;

    .line 53
    .line 54
    check-cast p0, Lydv;

    .line 55
    .line 56
    invoke-static {p0}, Lygk;->f(Lydv;)Lyeu;

    .line 57
    .line 58
    .line 59
    move-result-object p0

    .line 60
    iput-object p0, v1, Lymc;->a:Ljava/lang/Object;

    .line 61
    .line 62
    invoke-virtual {v1}, Lymc;->h()Lyev;

    .line 63
    .line 64
    .line 65
    move-result-object p0

    .line 66
    return-object p0

    .line 67
    :catch_0
    move-exception p0

    .line 68
    new-instance v0, Ljava/security/GeneralSecurityException;

    .line 69
    .line 70
    const-string v1, "Parsing AesEaxParameters failed: "

    .line 71
    .line 72
    invoke-direct {v0, v1, p0}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 73
    .line 74
    .line 75
    throw v0

    .line 76
    :cond_1
    iget-object p0, p0, Lzzx;->c:Ljava/lang/Object;

    .line 77
    .line 78
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 79
    .line 80
    .line 81
    move-result-object p0

    .line 82
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 83
    .line 84
    const-string v1, "Wrong type URL in call to AesEaxProtoSerialization.parseParameters: "

    .line 85
    .line 86
    invoke-virtual {v1, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 87
    .line 88
    .line 89
    move-result-object p0

    .line 90
    invoke-direct {v0, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 91
    .line 92
    .line 93
    throw v0
.end method

.method public static c(Laalr;)Lyes;
    .locals 3

    .line 1
    iget-object v0, p0, Laalr;->c:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast v0, Ljava/lang/String;

    .line 4
    .line 5
    const-string v1, "type.googleapis.com/google.crypto.tink.AesEaxKey"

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
    iget-object v0, p0, Laalr;->e:Ljava/lang/Object;

    .line 14
    .line 15
    sget-object v1, Laawt;->a:Laawt;

    .line 16
    .line 17
    sget-object v2, Lynd;->a:Lynd;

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
    check-cast v0, Lynd;

    .line 26
    .line 27
    iget v1, v0, Lynd;->c:I

    .line 28
    .line 29
    if-nez v1, :cond_1

    .line 30
    .line 31
    new-instance v1, Lymc;

    .line 32
    .line 33
    const/4 v2, 0x0

    .line 34
    invoke-direct {v1, v2, v2}, Lymc;-><init>([B[B)V

    .line 35
    .line 36
    .line 37
    iget-object v2, v0, Lynd;->e:Laawg;

    .line 38
    .line 39
    invoke-virtual {v2}, Laawg;->c()I

    .line 40
    .line 41
    .line 42
    move-result v2

    .line 43
    invoke-virtual {v1, v2}, Lymc;->j(I)V

    .line 44
    .line 45
    .line 46
    iget-object v2, v0, Lynd;->d:Lynf;

    .line 47
    .line 48
    if-nez v2, :cond_0

    .line 49
    .line 50
    sget-object v2, Lynf;->a:Lynf;

    .line 51
    .line 52
    :cond_0
    iget v2, v2, Lynf;->b:I

    .line 53
    .line 54
    invoke-virtual {v1, v2}, Lymc;->i(I)V

    .line 55
    .line 56
    .line 57
    invoke-virtual {v1}, Lymc;->k()V

    .line 58
    .line 59
    .line 60
    iget-object v2, p0, Laalr;->a:Ljava/lang/Object;

    .line 61
    .line 62
    check-cast v2, Lydv;

    .line 63
    .line 64
    invoke-static {v2}, Lygk;->f(Lydv;)Lyeu;

    .line 65
    .line 66
    .line 67
    move-result-object v2

    .line 68
    iput-object v2, v1, Lymc;->a:Ljava/lang/Object;

    .line 69
    .line 70
    invoke-virtual {v1}, Lymc;->h()Lyev;

    .line 71
    .line 72
    .line 73
    move-result-object v1

    .line 74
    iget-object v0, v0, Lynd;->e:Laawg;

    .line 75
    .line 76
    invoke-virtual {v0}, Laawg;->A()[B

    .line 77
    .line 78
    .line 79
    move-result-object v0

    .line 80
    invoke-static {v0}, Lwin;->w([B)Lwin;

    .line 81
    .line 82
    .line 83
    move-result-object v0

    .line 84
    iget-object p0, p0, Laalr;->b:Ljava/lang/Object;

    .line 85
    .line 86
    check-cast p0, Ljava/lang/Integer;

    .line 87
    .line 88
    invoke-static {v1, v0, p0}, Lswy;->o(Lyev;Lwin;Ljava/lang/Integer;)Lyes;

    .line 89
    .line 90
    .line 91
    move-result-object p0

    .line 92
    return-object p0

    .line 93
    :cond_1
    new-instance p0, Ljava/security/GeneralSecurityException;

    .line 94
    .line 95
    const-string v0, "Only version 0 keys are accepted"

    .line 96
    .line 97
    invoke-direct {p0, v0}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 98
    .line 99
    .line 100
    throw p0
    :try_end_0
    .catch Laaya; {:try_start_0 .. :try_end_0} :catch_0

    .line 101
    :catch_0
    new-instance p0, Ljava/security/GeneralSecurityException;

    .line 102
    .line 103
    const-string v0, "Parsing AesEaxKey failed"

    .line 104
    .line 105
    invoke-direct {p0, v0}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 106
    .line 107
    .line 108
    throw p0

    .line 109
    :cond_2
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 110
    .line 111
    const-string v0, "Wrong type URL in call to AesEaxProtoSerialization.parseKey"

    .line 112
    .line 113
    invoke-direct {p0, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 114
    .line 115
    .line 116
    throw p0
.end method

.method public static d(Lyes;)Laalr;
    .locals 4

    .line 1
    sget-object v0, Lynd;->a:Lynd;

    .line 2
    .line 3
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    iget-object v1, p0, Lyes;->a:Lyev;

    .line 8
    .line 9
    invoke-static {v1}, Lygk;->g(Lyev;)Lynf;

    .line 10
    .line 11
    .line 12
    move-result-object v2

    .line 13
    invoke-virtual {v0}, Laawz;->O()V

    .line 14
    .line 15
    .line 16
    iget-object v3, v0, Laawz;->b:Laaxe;

    .line 17
    .line 18
    check-cast v3, Lynd;

    .line 19
    .line 20
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    iput-object v2, v3, Lynd;->d:Lynf;

    .line 24
    .line 25
    iget v2, v3, Lynd;->b:I

    .line 26
    .line 27
    or-int/lit8 v2, v2, 0x1

    .line 28
    .line 29
    iput v2, v3, Lynd;->b:I

    .line 30
    .line 31
    iget-object v2, p0, Lyes;->d:Lwin;

    .line 32
    .line 33
    invoke-virtual {v2}, Lwin;->j()[B

    .line 34
    .line 35
    .line 36
    move-result-object v2

    .line 37
    invoke-static {v2}, Laawg;->s([B)Laawg;

    .line 38
    .line 39
    .line 40
    move-result-object v2

    .line 41
    invoke-virtual {v0}, Laawz;->O()V

    .line 42
    .line 43
    .line 44
    iget-object v3, v0, Laawz;->b:Laaxe;

    .line 45
    .line 46
    check-cast v3, Lynd;

    .line 47
    .line 48
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 49
    .line 50
    .line 51
    iput-object v2, v3, Lynd;->e:Laawg;

    .line 52
    .line 53
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 54
    .line 55
    .line 56
    move-result-object v0

    .line 57
    check-cast v0, Lynd;

    .line 58
    .line 59
    invoke-virtual {v0}, Laavp;->h()Laawg;

    .line 60
    .line 61
    .line 62
    move-result-object v0

    .line 63
    iget-object v1, v1, Lyev;->d:Lyeu;

    .line 64
    .line 65
    sget-object v2, Lydu;->b:Lydu;

    .line 66
    .line 67
    invoke-static {v1}, Lygk;->e(Lyeu;)Lydv;

    .line 68
    .line 69
    .line 70
    move-result-object v1

    .line 71
    iget-object p0, p0, Lyes;->c:Ljava/lang/Integer;

    .line 72
    .line 73
    const-string v3, "type.googleapis.com/google.crypto.tink.AesEaxKey"

    .line 74
    .line 75
    invoke-static {v3, v0, v2, v1, p0}, Laalr;->k(Ljava/lang/String;Laawg;Lydu;Lydv;Ljava/lang/Integer;)Laalr;

    .line 76
    .line 77
    .line 78
    move-result-object p0

    .line 79
    return-object p0
.end method

.method private static e(Lyeu;)Lydv;
    .locals 2

    .line 1
    sget-object v0, Lyeu;->a:Lyeu;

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
    sget-object v0, Lyeu;->b:Lyeu;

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
    sget-object v0, Lyeu;->c:Lyeu;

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

.method private static f(Lydv;)Lyeu;
    .locals 2

    .line 1
    sget-object v0, Lydv;->b:Lydv;

    .line 2
    .line 3
    if-ne p0, v0, :cond_0

    .line 4
    .line 5
    sget-object p0, Lyeu;->a:Lyeu;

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
    sget-object p0, Lyeu;->c:Lyeu;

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
    sget-object p0, Lyeu;->b:Lyeu;

    .line 44
    .line 45
    :goto_0
    return-object p0
.end method

.method private static g(Lyev;)Lynf;
    .locals 2

    .line 1
    iget v0, p0, Lyev;->c:I

    .line 2
    .line 3
    sget-object v0, Lynf;->a:Lynf;

    .line 4
    .line 5
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    invoke-virtual {v0}, Laawz;->O()V

    .line 10
    .line 11
    .line 12
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 13
    .line 14
    check-cast v1, Lynf;

    .line 15
    .line 16
    iget p0, p0, Lyev;->b:I

    .line 17
    .line 18
    iput p0, v1, Lynf;->b:I

    .line 19
    .line 20
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    check-cast p0, Lynf;

    .line 25
    .line 26
    return-object p0
.end method
