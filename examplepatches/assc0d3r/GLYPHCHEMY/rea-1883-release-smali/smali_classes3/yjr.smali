.class public final Lyjr;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public a:Ljava/lang/String;

.field public b:Ljava/lang/Object;

.field public c:Ljava/lang/Object;

.field public d:Ljava/lang/Object;

.field public e:Ljava/lang/Object;

.field public f:Ljava/lang/Object;

.field public g:Ljava/lang/Object;

.field public h:Ljava/lang/Object;


# direct methods
.method public constructor <init>()V
    .locals 1

    .line 37
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    const/4 v0, 0x0

    iput-object v0, p0, Lyjr;->b:Ljava/lang/Object;

    iput-object v0, p0, Lyjr;->a:Ljava/lang/String;

    iput-object v0, p0, Lyjr;->c:Ljava/lang/Object;

    iput-object v0, p0, Lyjr;->d:Ljava/lang/Object;

    iput-object v0, p0, Lyjr;->e:Ljava/lang/Object;

    iput-object v0, p0, Lyjr;->h:Ljava/lang/Object;

    iput-object v0, p0, Lyjr;->f:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Ltjn;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p1, Ltjn;->a:Ljava/util/Locale;

    .line 5
    .line 6
    iput-object v0, p0, Lyjr;->d:Ljava/lang/Object;

    .line 7
    .line 8
    iget-object v0, p1, Ltjn;->b:Ljava/util/Locale;

    .line 9
    .line 10
    iput-object v0, p0, Lyjr;->c:Ljava/lang/Object;

    .line 11
    .line 12
    iget-object v0, p1, Ltjn;->c:Ljava/lang/String;

    .line 13
    .line 14
    iput-object v0, p0, Lyjr;->a:Ljava/lang/String;

    .line 15
    .line 16
    iget-object v0, p1, Ltjn;->d:Lkxd;

    .line 17
    .line 18
    iput-object v0, p0, Lyjr;->e:Ljava/lang/Object;

    .line 19
    .line 20
    iget-object v0, p1, Ltjn;->e:Lj$/time/Duration;

    .line 21
    .line 22
    iput-object v0, p0, Lyjr;->g:Ljava/lang/Object;

    .line 23
    .line 24
    iget-object v0, p1, Ltjn;->f:Lkxc;

    .line 25
    .line 26
    iput-object v0, p0, Lyjr;->b:Ljava/lang/Object;

    .line 27
    .line 28
    iget-object v0, p1, Ltjn;->g:Ljava/lang/String;

    .line 29
    .line 30
    iput-object v0, p0, Lyjr;->h:Ljava/lang/Object;

    .line 31
    .line 32
    iget-object p1, p1, Ltjn;->h:Lkyd;

    .line 33
    .line 34
    iput-object p1, p0, Lyjr;->f:Ljava/lang/Object;

    .line 35
    .line 36
    return-void
.end method

.method public constructor <init>([B)V
    .locals 0

    .line 38
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method private final e()Lycz;
    .locals 8

    .line 1
    sget-object v0, Lyjs;->a:Ljava/lang/Object;

    .line 2
    .line 3
    new-instance v0, Lyjv;

    .line 4
    .line 5
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 6
    .line 7
    .line 8
    const/4 v1, 0x0

    .line 9
    :try_start_0
    iget-object v2, p0, Lyjr;->d:Ljava/lang/Object;

    .line 10
    .line 11
    sget-object v3, Lyjv;->a:Ljava/lang/Object;

    .line 12
    .line 13
    monitor-enter v3
    :try_end_0
    .catch Ljava/security/GeneralSecurityException; {:try_start_0 .. :try_end_0} :catch_3
    .catch Ljava/security/ProviderException; {:try_start_0 .. :try_end_0} :catch_2

    .line 14
    :try_start_1
    check-cast v2, Ljava/lang/String;

    .line 15
    .line 16
    invoke-static {v2}, Lyps;->b(Ljava/lang/String;)Ljava/lang/String;

    .line 17
    .line 18
    .line 19
    move-result-object v2

    .line 20
    invoke-static {}, Lsxc;->c()Ljava/security/KeyStore;

    .line 21
    .line 22
    .line 23
    move-result-object v4

    .line 24
    invoke-virtual {v4, v2}, Ljava/security/KeyStore;->containsAlias(Ljava/lang/String;)Z

    .line 25
    .line 26
    .line 27
    move-result v4

    .line 28
    const/4 v5, 0x1

    .line 29
    const/4 v6, 0x0

    .line 30
    if-nez v4, :cond_0

    .line 31
    .line 32
    new-instance v4, Landroid/security/keystore/KeyGenParameterSpec$Builder;

    .line 33
    .line 34
    const/4 v7, 0x3

    .line 35
    invoke-direct {v4, v2, v7}, Landroid/security/keystore/KeyGenParameterSpec$Builder;-><init>(Ljava/lang/String;I)V

    .line 36
    .line 37
    .line 38
    const/16 v2, 0x100

    .line 39
    .line 40
    invoke-virtual {v4, v2}, Landroid/security/keystore/KeyGenParameterSpec$Builder;->setKeySize(I)Landroid/security/keystore/KeyGenParameterSpec$Builder;

    .line 41
    .line 42
    .line 43
    move-result-object v2

    .line 44
    const-string v4, "GCM"

    .line 45
    .line 46
    filled-new-array {v4}, [Ljava/lang/String;

    .line 47
    .line 48
    .line 49
    move-result-object v4

    .line 50
    invoke-virtual {v2, v4}, Landroid/security/keystore/KeyGenParameterSpec$Builder;->setBlockModes([Ljava/lang/String;)Landroid/security/keystore/KeyGenParameterSpec$Builder;

    .line 51
    .line 52
    .line 53
    move-result-object v2

    .line 54
    const-string v4, "NoPadding"

    .line 55
    .line 56
    filled-new-array {v4}, [Ljava/lang/String;

    .line 57
    .line 58
    .line 59
    move-result-object v4

    .line 60
    invoke-virtual {v2, v4}, Landroid/security/keystore/KeyGenParameterSpec$Builder;->setEncryptionPaddings([Ljava/lang/String;)Landroid/security/keystore/KeyGenParameterSpec$Builder;

    .line 61
    .line 62
    .line 63
    move-result-object v2

    .line 64
    invoke-virtual {v2}, Landroid/security/keystore/KeyGenParameterSpec$Builder;->build()Landroid/security/keystore/KeyGenParameterSpec;

    .line 65
    .line 66
    .line 67
    move-result-object v2

    .line 68
    const-string v4, "AES"

    .line 69
    .line 70
    const-string v7, "AndroidKeyStore"

    .line 71
    .line 72
    invoke-static {v4, v7}, Ljavax/crypto/KeyGenerator;->getInstance(Ljava/lang/String;Ljava/lang/String;)Ljavax/crypto/KeyGenerator;

    .line 73
    .line 74
    .line 75
    move-result-object v4

    .line 76
    invoke-virtual {v4, v2}, Ljavax/crypto/KeyGenerator;->init(Ljava/security/spec/AlgorithmParameterSpec;)V

    .line 77
    .line 78
    .line 79
    invoke-virtual {v4}, Ljavax/crypto/KeyGenerator;->generateKey()Ljavax/crypto/SecretKey;

    .line 80
    .line 81
    .line 82
    monitor-exit v3

    .line 83
    move v2, v5

    .line 84
    goto :goto_0

    .line 85
    :cond_0
    monitor-exit v3
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 86
    move v2, v6

    .line 87
    :goto_0
    :try_start_2
    iget-object v3, p0, Lyjr;->d:Ljava/lang/Object;

    .line 88
    .line 89
    check-cast v3, Ljava/lang/String;

    .line 90
    .line 91
    invoke-virtual {v0, v3}, Lyjv;->a(Ljava/lang/String;)Lycz;

    .line 92
    .line 93
    .line 94
    move-result-object v1
    :try_end_2
    .catch Ljava/security/GeneralSecurityException; {:try_start_2 .. :try_end_2} :catch_1
    .catch Ljava/security/ProviderException; {:try_start_2 .. :try_end_2} :catch_0

    .line 95
    goto :goto_4

    .line 96
    :catch_0
    move-exception v0

    .line 97
    goto :goto_1

    .line 98
    :catch_1
    move-exception v0

    .line 99
    :goto_1
    if-eqz v2, :cond_1

    .line 100
    .line 101
    sget-object p0, Lyjs;->b:Ljava/lang/String;

    .line 102
    .line 103
    const-string v2, "cannot use Android Keystore, it\'ll be disabled"

    .line 104
    .line 105
    invoke-static {p0, v2, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 106
    .line 107
    .line 108
    goto :goto_4

    .line 109
    :cond_1
    new-instance v1, Ljava/security/KeyStoreException;

    .line 110
    .line 111
    iget-object p0, p0, Lyjr;->d:Ljava/lang/Object;

    .line 112
    .line 113
    new-array v2, v5, [Ljava/lang/Object;

    .line 114
    .line 115
    aput-object p0, v2, v6

    .line 116
    .line 117
    const-string p0, "the master key %s exists but is unusable"

    .line 118
    .line 119
    invoke-static {p0, v2}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 120
    .line 121
    .line 122
    move-result-object p0

    .line 123
    invoke-direct {v1, p0, v0}, Ljava/security/KeyStoreException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 124
    .line 125
    .line 126
    throw v1

    .line 127
    :goto_2
    :try_start_3
    monitor-exit v3
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 128
    :try_start_4
    throw p0
    :try_end_4
    .catch Ljava/security/GeneralSecurityException; {:try_start_4 .. :try_end_4} :catch_3
    .catch Ljava/security/ProviderException; {:try_start_4 .. :try_end_4} :catch_2

    .line 129
    :catchall_0
    move-exception p0

    .line 130
    goto :goto_2

    .line 131
    :catch_2
    move-exception p0

    .line 132
    goto :goto_3

    .line 133
    :catch_3
    move-exception p0

    .line 134
    :goto_3
    sget-object v0, Lyjs;->b:Ljava/lang/String;

    .line 135
    .line 136
    const-string v2, "cannot use Android Keystore, it\'ll be disabled"

    .line 137
    .line 138
    invoke-static {v0, v2, p0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 139
    .line 140
    .line 141
    :goto_4
    return-object v1
.end method

.method private final f([B)Lylb;
    .locals 4

    .line 1
    invoke-static {p1}, Lwin;->x([B)Lwin;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    iget-object v0, p0, Lyjr;->f:Ljava/lang/Object;

    .line 6
    .line 7
    :try_start_0
    iget-object v1, p1, Lwin;->a:Ljava/lang/Object;

    .line 8
    .line 9
    sget-object v2, Laawt;->a:Laawt;

    .line 10
    .line 11
    sget-object v3, Lyol;->a:Lyol;

    .line 12
    .line 13
    check-cast v1, Ljava/io/InputStream;

    .line 14
    .line 15
    invoke-static {v3, v1, v2}, Laaxe;->w(Laaxe;Ljava/io/InputStream;Laawt;)Laaxe;

    .line 16
    .line 17
    .line 18
    move-result-object v1

    .line 19
    check-cast v1, Lyol;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 20
    .line 21
    iget-object p1, p1, Lwin;->a:Ljava/lang/Object;

    .line 22
    .line 23
    check-cast p1, Ljava/io/InputStream;

    .line 24
    .line 25
    invoke-virtual {p1}, Ljava/io/InputStream;->close()V

    .line 26
    .line 27
    .line 28
    invoke-static {v1, v0}, Lydo;->f(Lyol;Lydb;)Lydo;

    .line 29
    .line 30
    .line 31
    move-result-object p1

    .line 32
    iget-object p0, p0, Lyjr;->f:Ljava/lang/Object;

    .line 33
    .line 34
    invoke-static {p1, p0}, Lylb;->e(Lydo;Lydb;)Lylb;

    .line 35
    .line 36
    .line 37
    move-result-object p0

    .line 38
    return-object p0

    .line 39
    :catchall_0
    move-exception p0

    .line 40
    iget-object p1, p1, Lwin;->a:Ljava/lang/Object;

    .line 41
    .line 42
    check-cast p1, Ljava/io/InputStream;

    .line 43
    .line 44
    invoke-virtual {p1}, Ljava/io/InputStream;->close()V

    .line 45
    .line 46
    .line 47
    throw p0
.end method

.method private final g([B)Lylb;
    .locals 7

    .line 1
    :try_start_0
    new-instance v0, Lyjv;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iget-object v1, p0, Lyjr;->d:Ljava/lang/Object;

    .line 7
    .line 8
    check-cast v1, Ljava/lang/String;

    .line 9
    .line 10
    invoke-virtual {v0, v1}, Lyjv;->a(Ljava/lang/String;)Lycz;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    iput-object v0, p0, Lyjr;->e:Ljava/lang/Object;
    :try_end_0
    .catch Ljava/security/GeneralSecurityException; {:try_start_0 .. :try_end_0} :catch_5
    .catch Ljava/security/ProviderException; {:try_start_0 .. :try_end_0} :catch_4

    .line 15
    .line 16
    const/4 v0, 0x0

    .line 17
    :try_start_1
    new-array v0, v0, [B

    .line 18
    .line 19
    invoke-static {p1}, Lwin;->x([B)Lwin;

    .line 20
    .line 21
    .line 22
    move-result-object v1

    .line 23
    iget-object v2, p0, Lyjr;->e:Ljava/lang/Object;

    .line 24
    .line 25
    iget-object v3, p0, Lyjr;->f:Ljava/lang/Object;
    :try_end_1
    .catch Ljava/io/IOException; {:try_start_1 .. :try_end_1} :catch_2
    .catch Ljava/security/GeneralSecurityException; {:try_start_1 .. :try_end_1} :catch_1

    .line 26
    .line 27
    :try_start_2
    iget-object v4, v1, Lwin;->a:Ljava/lang/Object;

    .line 28
    .line 29
    sget-object v5, Laawt;->a:Laawt;

    .line 30
    .line 31
    sget-object v6, Lynw;->a:Lynw;

    .line 32
    .line 33
    check-cast v4, Ljava/io/InputStream;

    .line 34
    .line 35
    invoke-static {v6, v4, v5}, Laaxe;->w(Laaxe;Ljava/io/InputStream;Laawt;)Laaxe;

    .line 36
    .line 37
    .line 38
    move-result-object v4

    .line 39
    check-cast v4, Lynw;
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 40
    .line 41
    :try_start_3
    iget-object v1, v1, Lwin;->a:Ljava/lang/Object;

    .line 42
    .line 43
    check-cast v1, Ljava/io/InputStream;

    .line 44
    .line 45
    invoke-virtual {v1}, Ljava/io/InputStream;->close()V

    .line 46
    .line 47
    .line 48
    if-eqz v4, :cond_0

    .line 49
    .line 50
    iget-object v1, v4, Lynw;->c:Laawg;

    .line 51
    .line 52
    invoke-virtual {v1}, Laawg;->c()I

    .line 53
    .line 54
    .line 55
    move-result v1
    :try_end_3
    .catch Ljava/io/IOException; {:try_start_3 .. :try_end_3} :catch_2
    .catch Ljava/security/GeneralSecurityException; {:try_start_3 .. :try_end_3} :catch_1

    .line 56
    if-eqz v1, :cond_0

    .line 57
    .line 58
    :try_start_4
    iget-object v1, v4, Lynw;->c:Laawg;

    .line 59
    .line 60
    invoke-virtual {v1}, Laawg;->A()[B

    .line 61
    .line 62
    .line 63
    move-result-object v1

    .line 64
    invoke-interface {v2, v1, v0}, Lycz;->a([B[B)[B

    .line 65
    .line 66
    .line 67
    move-result-object v0

    .line 68
    sget-object v1, Laawt;->a:Laawt;

    .line 69
    .line 70
    sget-object v2, Lyol;->a:Lyol;

    .line 71
    .line 72
    invoke-static {v2, v0, v1}, Laaxe;->x(Laaxe;[BLaawt;)Laaxe;

    .line 73
    .line 74
    .line 75
    move-result-object v0

    .line 76
    check-cast v0, Lyol;

    .line 77
    .line 78
    invoke-static {v0}, Lydo;->j(Lyol;)V
    :try_end_4
    .catch Laaya; {:try_start_4 .. :try_end_4} :catch_0
    .catch Ljava/io/IOException; {:try_start_4 .. :try_end_4} :catch_2
    .catch Ljava/security/GeneralSecurityException; {:try_start_4 .. :try_end_4} :catch_1

    .line 79
    .line 80
    .line 81
    :try_start_5
    invoke-static {v0, v3}, Lydo;->f(Lyol;Lydb;)Lydo;

    .line 82
    .line 83
    .line 84
    move-result-object v0

    .line 85
    iget-object v1, p0, Lyjr;->f:Ljava/lang/Object;

    .line 86
    .line 87
    invoke-static {v0, v1}, Lylb;->e(Lydo;Lydb;)Lylb;

    .line 88
    .line 89
    .line 90
    move-result-object p0

    .line 91
    goto :goto_2

    .line 92
    :catch_0
    new-instance v0, Ljava/security/GeneralSecurityException;

    .line 93
    .line 94
    const-string v1, "invalid keyset, corrupted key material"

    .line 95
    .line 96
    invoke-direct {v0, v1}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 97
    .line 98
    .line 99
    throw v0

    .line 100
    :cond_0
    new-instance v0, Ljava/security/GeneralSecurityException;

    .line 101
    .line 102
    const-string v1, "empty keyset"

    .line 103
    .line 104
    invoke-direct {v0, v1}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 105
    .line 106
    .line 107
    throw v0

    .line 108
    :catchall_0
    move-exception v0

    .line 109
    iget-object v1, v1, Lwin;->a:Ljava/lang/Object;

    .line 110
    .line 111
    check-cast v1, Ljava/io/InputStream;

    .line 112
    .line 113
    invoke-virtual {v1}, Ljava/io/InputStream;->close()V

    .line 114
    .line 115
    .line 116
    throw v0
    :try_end_5
    .catch Ljava/io/IOException; {:try_start_5 .. :try_end_5} :catch_2
    .catch Ljava/security/GeneralSecurityException; {:try_start_5 .. :try_end_5} :catch_1

    .line 117
    :catch_1
    move-exception v0

    .line 118
    goto :goto_0

    .line 119
    :catch_2
    move-exception v0

    .line 120
    :goto_0
    :try_start_6
    invoke-direct {p0, p1}, Lyjr;->f([B)Lylb;

    .line 121
    .line 122
    .line 123
    move-result-object p0
    :try_end_6
    .catch Ljava/io/IOException; {:try_start_6 .. :try_end_6} :catch_3

    .line 124
    goto :goto_2

    .line 125
    :catch_3
    throw v0

    .line 126
    :catch_4
    move-exception v0

    .line 127
    goto :goto_1

    .line 128
    :catch_5
    move-exception v0

    .line 129
    :goto_1
    :try_start_7
    invoke-direct {p0, p1}, Lyjr;->f([B)Lylb;

    .line 130
    .line 131
    .line 132
    move-result-object p0

    .line 133
    sget-object p1, Lyjs;->b:Ljava/lang/String;

    .line 134
    .line 135
    const-string v1, "cannot use Android Keystore, it\'ll be disabled"

    .line 136
    .line 137
    invoke-static {p1, v1, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I
    :try_end_7
    .catch Ljava/io/IOException; {:try_start_7 .. :try_end_7} :catch_6

    .line 138
    .line 139
    .line 140
    :goto_2
    return-object p0

    .line 141
    :catch_6
    throw v0
.end method


# virtual methods
.method public final declared-synchronized a()Lyjs;
    .locals 12

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lyjr;->a:Ljava/lang/String;

    .line 3
    .line 4
    if-eqz v0, :cond_12

    .line 5
    .line 6
    iget-object v0, p0, Lyjr;->f:Ljava/lang/Object;

    .line 7
    .line 8
    if-nez v0, :cond_0

    .line 9
    .line 10
    sget-object v0, Lyea;->b:Lydb;

    .line 11
    .line 12
    iput-object v0, p0, Lyjr;->f:Ljava/lang/Object;

    .line 13
    .line 14
    :cond_0
    sget-object v0, Lyjs;->a:Ljava/lang/Object;

    .line 15
    .line 16
    monitor-enter v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 17
    :try_start_1
    iget-object v1, p0, Lyjr;->b:Ljava/lang/Object;

    .line 18
    .line 19
    iget-object v2, p0, Lyjr;->a:Ljava/lang/String;

    .line 20
    .line 21
    iget-object v3, p0, Lyjr;->c:Ljava/lang/Object;

    .line 22
    .line 23
    if-eqz v2, :cond_11

    .line 24
    .line 25
    check-cast v1, Landroid/content/Context;

    .line 26
    .line 27
    invoke-virtual {v1}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 28
    .line 29
    .line 30
    move-result-object v1

    .line 31
    const/4 v4, 0x0

    .line 32
    if-nez v3, :cond_1

    .line 33
    .line 34
    invoke-static {v1}, Landroid/preference/PreferenceManager;->getDefaultSharedPreferences(Landroid/content/Context;)Landroid/content/SharedPreferences;

    .line 35
    .line 36
    .line 37
    move-result-object v1

    .line 38
    goto :goto_0

    .line 39
    :cond_1
    check-cast v3, Ljava/lang/String;

    .line 40
    .line 41
    invoke-virtual {v1, v3, v4}, Landroid/content/Context;->getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;

    .line 42
    .line 43
    .line 44
    move-result-object v1
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 45
    :goto_0
    const/4 v3, 0x0

    .line 46
    const/4 v5, 0x1

    .line 47
    :try_start_2
    invoke-interface {v1, v2, v3}, Landroid/content/SharedPreferences;->getString(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 48
    .line 49
    .line 50
    move-result-object v1

    .line 51
    if-eqz v1, :cond_2

    .line 52
    .line 53
    invoke-static {v1}, Ltri;->k(Ljava/lang/String;)[B

    .line 54
    .line 55
    .line 56
    move-result-object v3
    :try_end_2
    .catch Ljava/lang/ClassCastException; {:try_start_2 .. :try_end_2} :catch_1
    .catch Ljava/lang/IllegalArgumentException; {:try_start_2 .. :try_end_2} :catch_1
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 57
    :cond_2
    :try_start_3
    iget-object v1, p0, Lyjr;->d:Ljava/lang/Object;

    .line 58
    .line 59
    if-nez v3, :cond_f

    .line 60
    .line 61
    if-eqz v1, :cond_3

    .line 62
    .line 63
    invoke-direct {p0}, Lyjr;->e()Lycz;

    .line 64
    .line 65
    .line 66
    move-result-object v1

    .line 67
    iput-object v1, p0, Lyjr;->e:Ljava/lang/Object;

    .line 68
    .line 69
    :cond_3
    iget-object v1, p0, Lyjr;->h:Ljava/lang/Object;

    .line 70
    .line 71
    if-eqz v1, :cond_e

    .line 72
    .line 73
    check-cast v1, Lwin;

    .line 74
    .line 75
    invoke-virtual {v1}, Lwin;->q()Lyds;

    .line 76
    .line 77
    .line 78
    move-result-object v1

    .line 79
    iget-object v2, p0, Lyjr;->f:Ljava/lang/Object;

    .line 80
    .line 81
    invoke-static {v1, v2}, Lydo;->g(Lyds;Lydb;)Lydo;

    .line 82
    .line 83
    .line 84
    move-result-object v1

    .line 85
    iget-object v2, p0, Lyjr;->b:Ljava/lang/Object;

    .line 86
    .line 87
    iget-object v3, p0, Lyjr;->a:Ljava/lang/String;

    .line 88
    .line 89
    iget-object v6, p0, Lyjr;->c:Ljava/lang/Object;

    .line 90
    .line 91
    if-eqz v3, :cond_d

    .line 92
    .line 93
    check-cast v2, Landroid/content/Context;

    .line 94
    .line 95
    invoke-virtual {v2}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 96
    .line 97
    .line 98
    move-result-object v2

    .line 99
    if-nez v6, :cond_4

    .line 100
    .line 101
    invoke-static {v2}, Landroid/preference/PreferenceManager;->getDefaultSharedPreferences(Landroid/content/Context;)Landroid/content/SharedPreferences;

    .line 102
    .line 103
    .line 104
    move-result-object v2

    .line 105
    invoke-interface {v2}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;

    .line 106
    .line 107
    .line 108
    move-result-object v2

    .line 109
    goto :goto_1

    .line 110
    :cond_4
    check-cast v6, Ljava/lang/String;

    .line 111
    .line 112
    invoke-virtual {v2, v6, v4}, Landroid/content/Context;->getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;

    .line 113
    .line 114
    .line 115
    move-result-object v2

    .line 116
    invoke-interface {v2}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;

    .line 117
    .line 118
    .line 119
    move-result-object v2

    .line 120
    :goto_1
    iget-object v6, p0, Lyjr;->e:Ljava/lang/Object;

    .line 121
    .line 122
    iget-object v7, p0, Lyjr;->f:Ljava/lang/Object;
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 123
    .line 124
    if-eqz v6, :cond_a

    .line 125
    .line 126
    :try_start_4
    new-array v4, v4, [B

    .line 127
    .line 128
    invoke-virtual {v1, v7}, Lydo;->i(Lydb;)Lyol;

    .line 129
    .line 130
    .line 131
    move-result-object v7

    .line 132
    invoke-virtual {v7}, Laavp;->j()[B

    .line 133
    .line 134
    .line 135
    move-result-object v8

    .line 136
    invoke-interface {v6, v8, v4}, Lycz;->b([B[B)[B

    .line 137
    .line 138
    .line 139
    move-result-object v4

    .line 140
    sget-object v6, Lynw;->a:Lynw;

    .line 141
    .line 142
    invoke-virtual {v6}, Laaxe;->n()Laawz;

    .line 143
    .line 144
    .line 145
    move-result-object v6

    .line 146
    invoke-static {v4}, Laawg;->s([B)Laawg;

    .line 147
    .line 148
    .line 149
    move-result-object v4

    .line 150
    invoke-virtual {v6}, Laawz;->O()V

    .line 151
    .line 152
    .line 153
    iget-object v8, v6, Laawz;->b:Laaxe;

    .line 154
    .line 155
    check-cast v8, Lynw;

    .line 156
    .line 157
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 158
    .line 159
    .line 160
    iput-object v4, v8, Lynw;->c:Laawg;

    .line 161
    .line 162
    sget v4, Lyec;->a:I

    .line 163
    .line 164
    sget-object v4, Lyon;->a:Lyon;

    .line 165
    .line 166
    invoke-virtual {v4}, Laaxe;->n()Laawz;

    .line 167
    .line 168
    .line 169
    move-result-object v4

    .line 170
    iget v8, v7, Lyol;->b:I

    .line 171
    .line 172
    invoke-virtual {v4}, Laawz;->O()V

    .line 173
    .line 174
    .line 175
    iget-object v9, v4, Laawz;->b:Laaxe;

    .line 176
    .line 177
    check-cast v9, Lyon;

    .line 178
    .line 179
    iput v8, v9, Lyon;->b:I

    .line 180
    .line 181
    iget-object v7, v7, Lyol;->c:Laaxu;

    .line 182
    .line 183
    invoke-interface {v7}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 184
    .line 185
    .line 186
    move-result-object v7

    .line 187
    :goto_2
    invoke-interface {v7}, Ljava/util/Iterator;->hasNext()Z

    .line 188
    .line 189
    .line 190
    move-result v8

    .line 191
    if-eqz v8, :cond_9

    .line 192
    .line 193
    invoke-interface {v7}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 194
    .line 195
    .line 196
    move-result-object v8

    .line 197
    check-cast v8, Lyok;

    .line 198
    .line 199
    sget-object v9, Lyom;->a:Lyom;

    .line 200
    .line 201
    invoke-virtual {v9}, Laaxe;->n()Laawz;

    .line 202
    .line 203
    .line 204
    move-result-object v9

    .line 205
    iget-object v10, v8, Lyok;->c:Lyoi;

    .line 206
    .line 207
    if-nez v10, :cond_5

    .line 208
    .line 209
    sget-object v10, Lyoi;->a:Lyoi;

    .line 210
    .line 211
    :cond_5
    iget-object v10, v10, Lyoi;->b:Ljava/lang/String;

    .line 212
    .line 213
    invoke-virtual {v9}, Laawz;->O()V

    .line 214
    .line 215
    .line 216
    iget-object v11, v9, Laawz;->b:Laaxe;

    .line 217
    .line 218
    check-cast v11, Lyom;

    .line 219
    .line 220
    invoke-static {v10}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 221
    .line 222
    .line 223
    iput-object v10, v11, Lyom;->b:Ljava/lang/String;

    .line 224
    .line 225
    iget v10, v8, Lyok;->d:I

    .line 226
    .line 227
    invoke-static {v10}, La;->aw(I)I

    .line 228
    .line 229
    .line 230
    move-result v10

    .line 231
    if-nez v10, :cond_6

    .line 232
    .line 233
    move v10, v5

    .line 234
    :cond_6
    invoke-virtual {v9}, Laawz;->O()V

    .line 235
    .line 236
    .line 237
    iget-object v11, v9, Laawz;->b:Laaxe;

    .line 238
    .line 239
    check-cast v11, Lyom;

    .line 240
    .line 241
    invoke-static {v10}, Ltri;->x(I)I

    .line 242
    .line 243
    .line 244
    move-result v10

    .line 245
    iput v10, v11, Lyom;->c:I

    .line 246
    .line 247
    iget v10, v8, Lyok;->f:I

    .line 248
    .line 249
    invoke-static {v10}, La;->aA(I)I

    .line 250
    .line 251
    .line 252
    move-result v10

    .line 253
    if-nez v10, :cond_7

    .line 254
    .line 255
    move v10, v5

    .line 256
    :cond_7
    invoke-virtual {v9}, Laawz;->O()V

    .line 257
    .line 258
    .line 259
    iget-object v11, v9, Laawz;->b:Laaxe;

    .line 260
    .line 261
    check-cast v11, Lyom;

    .line 262
    .line 263
    invoke-static {v10}, Ltri;->w(I)I

    .line 264
    .line 265
    .line 266
    move-result v10

    .line 267
    iput v10, v11, Lyom;->e:I

    .line 268
    .line 269
    iget v8, v8, Lyok;->e:I

    .line 270
    .line 271
    invoke-virtual {v9}, Laawz;->O()V

    .line 272
    .line 273
    .line 274
    iget-object v10, v9, Laawz;->b:Laaxe;

    .line 275
    .line 276
    check-cast v10, Lyom;

    .line 277
    .line 278
    iput v8, v10, Lyom;->d:I

    .line 279
    .line 280
    invoke-virtual {v9}, Laawz;->J()Laaxe;

    .line 281
    .line 282
    .line 283
    move-result-object v8

    .line 284
    check-cast v8, Lyom;

    .line 285
    .line 286
    invoke-virtual {v4}, Laawz;->O()V

    .line 287
    .line 288
    .line 289
    iget-object v9, v4, Laawz;->b:Laaxe;

    .line 290
    .line 291
    check-cast v9, Lyon;

    .line 292
    .line 293
    invoke-static {v8}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 294
    .line 295
    .line 296
    iget-object v10, v9, Lyon;->c:Laaxu;

    .line 297
    .line 298
    invoke-interface {v10}, Laaxu;->c()Z

    .line 299
    .line 300
    .line 301
    move-result v11

    .line 302
    if-nez v11, :cond_8

    .line 303
    .line 304
    invoke-static {v10}, Laaxe;->E(Laaxu;)Laaxu;

    .line 305
    .line 306
    .line 307
    move-result-object v10

    .line 308
    iput-object v10, v9, Lyon;->c:Laaxu;

    .line 309
    .line 310
    :cond_8
    iget-object v9, v9, Lyon;->c:Laaxu;

    .line 311
    .line 312
    invoke-interface {v9, v8}, Laaxu;->add(Ljava/lang/Object;)Z

    .line 313
    .line 314
    .line 315
    goto :goto_2

    .line 316
    :cond_9
    invoke-virtual {v4}, Laawz;->J()Laaxe;

    .line 317
    .line 318
    .line 319
    move-result-object v4

    .line 320
    check-cast v4, Lyon;

    .line 321
    .line 322
    invoke-virtual {v6}, Laawz;->O()V

    .line 323
    .line 324
    .line 325
    iget-object v7, v6, Laawz;->b:Laaxe;

    .line 326
    .line 327
    check-cast v7, Lynw;

    .line 328
    .line 329
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 330
    .line 331
    .line 332
    iput-object v4, v7, Lynw;->d:Lyon;

    .line 333
    .line 334
    iget v4, v7, Lynw;->b:I

    .line 335
    .line 336
    or-int/2addr v4, v5

    .line 337
    iput v4, v7, Lynw;->b:I

    .line 338
    .line 339
    invoke-virtual {v6}, Laawz;->J()Laaxe;

    .line 340
    .line 341
    .line 342
    move-result-object v4

    .line 343
    check-cast v4, Lynw;

    .line 344
    .line 345
    invoke-virtual {v4}, Laavp;->j()[B

    .line 346
    .line 347
    .line 348
    move-result-object v4

    .line 349
    invoke-static {v4}, Ltri;->j([B)Ljava/lang/String;

    .line 350
    .line 351
    .line 352
    move-result-object v4

    .line 353
    invoke-interface {v2, v3, v4}, Landroid/content/SharedPreferences$Editor;->putString(Ljava/lang/String;Ljava/lang/String;)Landroid/content/SharedPreferences$Editor;

    .line 354
    .line 355
    .line 356
    move-result-object v2

    .line 357
    invoke-interface {v2}, Landroid/content/SharedPreferences$Editor;->commit()Z

    .line 358
    .line 359
    .line 360
    move-result v2

    .line 361
    if-nez v2, :cond_b

    .line 362
    .line 363
    new-instance v1, Ljava/io/IOException;

    .line 364
    .line 365
    const-string v2, "Failed to write to SharedPreferences"

    .line 366
    .line 367
    invoke-direct {v1, v2}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 368
    .line 369
    .line 370
    throw v1

    .line 371
    :cond_a
    invoke-virtual {v1, v7}, Lydo;->i(Lydb;)Lyol;

    .line 372
    .line 373
    .line 374
    move-result-object v4

    .line 375
    invoke-virtual {v4}, Laavp;->j()[B

    .line 376
    .line 377
    .line 378
    move-result-object v4

    .line 379
    invoke-static {v4}, Ltri;->j([B)Ljava/lang/String;

    .line 380
    .line 381
    .line 382
    move-result-object v4

    .line 383
    invoke-interface {v2, v3, v4}, Landroid/content/SharedPreferences$Editor;->putString(Ljava/lang/String;Ljava/lang/String;)Landroid/content/SharedPreferences$Editor;

    .line 384
    .line 385
    .line 386
    move-result-object v2

    .line 387
    invoke-interface {v2}, Landroid/content/SharedPreferences$Editor;->commit()Z

    .line 388
    .line 389
    .line 390
    move-result v2
    :try_end_4
    .catch Ljava/io/IOException; {:try_start_4 .. :try_end_4} :catch_0
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    .line 391
    if-eqz v2, :cond_c

    .line 392
    .line 393
    :cond_b
    :try_start_5
    iget-object v2, p0, Lyjr;->f:Ljava/lang/Object;

    .line 394
    .line 395
    invoke-static {v1, v2}, Lylb;->e(Lydo;Lydb;)Lylb;

    .line 396
    .line 397
    .line 398
    move-result-object v1

    .line 399
    iput-object v1, p0, Lyjr;->g:Ljava/lang/Object;
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_0

    .line 400
    .line 401
    goto :goto_3

    .line 402
    :cond_c
    :try_start_6
    new-instance v1, Ljava/io/IOException;

    .line 403
    .line 404
    const-string v2, "Failed to write to SharedPreferences"

    .line 405
    .line 406
    invoke-direct {v1, v2}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 407
    .line 408
    .line 409
    throw v1
    :try_end_6
    .catch Ljava/io/IOException; {:try_start_6 .. :try_end_6} :catch_0
    .catchall {:try_start_6 .. :try_end_6} :catchall_0

    .line 410
    :catch_0
    move-exception v1

    .line 411
    :try_start_7
    new-instance v2, Ljava/security/GeneralSecurityException;

    .line 412
    .line 413
    invoke-direct {v2, v1}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/Throwable;)V

    .line 414
    .line 415
    .line 416
    throw v2

    .line 417
    :cond_d
    new-instance v1, Ljava/lang/IllegalArgumentException;

    .line 418
    .line 419
    const-string v2, "keysetName cannot be null"

    .line 420
    .line 421
    invoke-direct {v1, v2}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 422
    .line 423
    .line 424
    throw v1

    .line 425
    :cond_e
    new-instance v1, Ljava/security/GeneralSecurityException;

    .line 426
    .line 427
    const-string v2, "cannot read or generate keyset"

    .line 428
    .line 429
    invoke-direct {v1, v2}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 430
    .line 431
    .line 432
    throw v1

    .line 433
    :cond_f
    if-eqz v1, :cond_10

    .line 434
    .line 435
    invoke-direct {p0, v3}, Lyjr;->g([B)Lylb;

    .line 436
    .line 437
    .line 438
    move-result-object v1

    .line 439
    iput-object v1, p0, Lyjr;->g:Ljava/lang/Object;

    .line 440
    .line 441
    goto :goto_3

    .line 442
    :cond_10
    invoke-direct {p0, v3}, Lyjr;->f([B)Lylb;

    .line 443
    .line 444
    .line 445
    move-result-object v1

    .line 446
    iput-object v1, p0, Lyjr;->g:Ljava/lang/Object;

    .line 447
    .line 448
    :goto_3
    new-instance v1, Lyjs;

    .line 449
    .line 450
    invoke-direct {v1, p0}, Lyjs;-><init>(Lyjr;)V

    .line 451
    .line 452
    .line 453
    monitor-exit v0
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_0

    .line 454
    monitor-exit p0

    .line 455
    return-object v1

    .line 456
    :catch_1
    :try_start_8
    new-instance v1, Ljava/io/CharConversionException;

    .line 457
    .line 458
    const-string v3, "can\'t read keyset; the pref value %s is not a valid hex string"

    .line 459
    .line 460
    new-array v5, v5, [Ljava/lang/Object;

    .line 461
    .line 462
    aput-object v2, v5, v4

    .line 463
    .line 464
    invoke-static {v3, v5}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 465
    .line 466
    .line 467
    move-result-object v2

    .line 468
    invoke-direct {v1, v2}, Ljava/io/CharConversionException;-><init>(Ljava/lang/String;)V

    .line 469
    .line 470
    .line 471
    throw v1

    .line 472
    :cond_11
    new-instance v1, Ljava/lang/IllegalArgumentException;

    .line 473
    .line 474
    const-string v2, "keysetName cannot be null"

    .line 475
    .line 476
    invoke-direct {v1, v2}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 477
    .line 478
    .line 479
    throw v1

    .line 480
    :goto_4
    monitor-exit v0
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_0

    .line 481
    :try_start_9
    throw v1

    .line 482
    :catchall_0
    move-exception v1

    .line 483
    goto :goto_4

    .line 484
    :cond_12
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 485
    .line 486
    const-string v1, "keysetName cannot be null"

    .line 487
    .line 488
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 489
    .line 490
    .line 491
    throw v0

    .line 492
    :goto_5
    monitor-exit p0
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_1

    .line 493
    throw v0

    .line 494
    :catchall_1
    move-exception v0

    .line 495
    goto :goto_5
.end method

.method public final b()Ltjn;
    .locals 11

    .line 1
    iget-object v0, p0, Lyjr;->d:Ljava/lang/Object;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v1, p0, Lyjr;->c:Ljava/lang/Object;

    .line 6
    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    iget-object v5, p0, Lyjr;->a:Ljava/lang/String;

    .line 10
    .line 11
    if-eqz v5, :cond_0

    .line 12
    .line 13
    iget-object v2, p0, Lyjr;->e:Ljava/lang/Object;

    .line 14
    .line 15
    if-eqz v2, :cond_0

    .line 16
    .line 17
    iget-object v3, p0, Lyjr;->g:Ljava/lang/Object;

    .line 18
    .line 19
    if-eqz v3, :cond_0

    .line 20
    .line 21
    iget-object v4, p0, Lyjr;->b:Ljava/lang/Object;

    .line 22
    .line 23
    if-eqz v4, :cond_0

    .line 24
    .line 25
    iget-object v6, p0, Lyjr;->h:Ljava/lang/Object;

    .line 26
    .line 27
    if-eqz v6, :cond_0

    .line 28
    .line 29
    iget-object v7, p0, Lyjr;->f:Ljava/lang/Object;

    .line 30
    .line 31
    if-eqz v7, :cond_0

    .line 32
    .line 33
    move-object v8, v2

    .line 34
    new-instance v2, Ltjn;

    .line 35
    .line 36
    move-object v10, v7

    .line 37
    check-cast v10, Lkyd;

    .line 38
    .line 39
    move-object v9, v6

    .line 40
    check-cast v9, Ljava/lang/String;

    .line 41
    .line 42
    check-cast v4, Lkxc;

    .line 43
    .line 44
    move-object v7, v3

    .line 45
    check-cast v7, Lj$/time/Duration;

    .line 46
    .line 47
    move-object v6, v8

    .line 48
    check-cast v6, Lkxd;

    .line 49
    .line 50
    check-cast v1, Ljava/util/Locale;

    .line 51
    .line 52
    move-object v3, v0

    .line 53
    check-cast v3, Ljava/util/Locale;

    .line 54
    .line 55
    move-object v8, v4

    .line 56
    move-object v4, v1

    .line 57
    invoke-direct/range {v2 .. v10}, Ltjn;-><init>(Ljava/util/Locale;Ljava/util/Locale;Ljava/lang/String;Lkxd;Lj$/time/Duration;Lkxc;Ljava/lang/String;Lkyd;)V

    .line 58
    .line 59
    .line 60
    return-object v2

    .line 61
    :cond_0
    new-instance v0, Ljava/lang/StringBuilder;

    .line 62
    .line 63
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 64
    .line 65
    .line 66
    iget-object v1, p0, Lyjr;->d:Ljava/lang/Object;

    .line 67
    .line 68
    if-nez v1, :cond_1

    .line 69
    .line 70
    const-string v1, " initialSpokenLocale"

    .line 71
    .line 72
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 73
    .line 74
    .line 75
    :cond_1
    iget-object v1, p0, Lyjr;->c:Ljava/lang/Object;

    .line 76
    .line 77
    if-nez v1, :cond_2

    .line 78
    .line 79
    const-string v1, " spokenLocale"

    .line 80
    .line 81
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 82
    .line 83
    .line 84
    :cond_2
    iget-object v1, p0, Lyjr;->a:Ljava/lang/String;

    .line 85
    .line 86
    if-nez v1, :cond_3

    .line 87
    .line 88
    const-string v1, " initialText"

    .line 89
    .line 90
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 91
    .line 92
    .line 93
    :cond_3
    iget-object v1, p0, Lyjr;->e:Ljava/lang/Object;

    .line 94
    .line 95
    if-nez v1, :cond_4

    .line 96
    .line 97
    const-string v1, " initialStickiness"

    .line 98
    .line 99
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 100
    .line 101
    .line 102
    :cond_4
    iget-object v1, p0, Lyjr;->g:Ljava/lang/Object;

    .line 103
    .line 104
    if-nez v1, :cond_5

    .line 105
    .line 106
    const-string v1, " idleTimeout"

    .line 107
    .line 108
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 109
    .line 110
    .line 111
    :cond_5
    iget-object v1, p0, Lyjr;->b:Ljava/lang/Object;

    .line 112
    .line 113
    if-nez v1, :cond_6

    .line 114
    .line 115
    const-string v1, " requester"

    .line 116
    .line 117
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 118
    .line 119
    .line 120
    :cond_6
    iget-object v1, p0, Lyjr;->h:Ljava/lang/Object;

    .line 121
    .line 122
    if-nez v1, :cond_7

    .line 123
    .line 124
    const-string v1, " dictationId"

    .line 125
    .line 126
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 127
    .line 128
    .line 129
    :cond_7
    iget-object p0, p0, Lyjr;->f:Ljava/lang/Object;

    .line 130
    .line 131
    if-nez p0, :cond_8

    .line 132
    .line 133
    const-string p0, " clientType"

    .line 134
    .line 135
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 136
    .line 137
    .line 138
    :cond_8
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 139
    .line 140
    invoke-virtual {v0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 141
    .line 142
    .line 143
    move-result-object v0

    .line 144
    const-string v1, "Missing required properties:"

    .line 145
    .line 146
    invoke-virtual {v1, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 147
    .line 148
    .line 149
    move-result-object v0

    .line 150
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 151
    .line 152
    .line 153
    throw p0
.end method

.method public final c(Ljava/lang/String;)V
    .locals 0

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    iput-object p1, p0, Lyjr;->h:Ljava/lang/Object;

    .line 4
    .line 5
    return-void

    .line 6
    :cond_0
    new-instance p0, Ljava/lang/NullPointerException;

    .line 7
    .line 8
    const-string p1, "Null dictationId"

    .line 9
    .line 10
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    throw p0
.end method

.method public final d(Ljava/util/Locale;)V
    .locals 0

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    iput-object p1, p0, Lyjr;->c:Ljava/lang/Object;

    .line 4
    .line 5
    return-void

    .line 6
    :cond_0
    new-instance p0, Ljava/lang/NullPointerException;

    .line 7
    .line 8
    const-string p1, "Null spokenLocale"

    .line 9
    .line 10
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    throw p0
.end method
