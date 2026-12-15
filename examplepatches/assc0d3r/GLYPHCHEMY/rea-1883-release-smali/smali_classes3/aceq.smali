.class public abstract Laceq;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lacoe;


# instance fields
.field private a:Ljava/io/InputStream;

.field protected final b:Lacej;

.field protected final c:Labyv;

.field final d:I

.field protected e:Lacfe;

.field protected f:Lacoc;

.field protected g:Lacof;

.field public h:Laceo;

.field private i:I

.field private j:I

.field private k:Ljava/util/ArrayList;

.field private l:Z

.field private m:I

.field private n:I

.field private o:I

.field private p:I

.field private q:Z

.field private r:Z


# direct methods
.method public constructor <init>(Lacej;Labyv;I)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    sget-object v0, Laceo;->a:Laceo;

    .line 5
    .line 6
    iput-object v0, p0, Laceq;->h:Laceo;

    .line 7
    .line 8
    iput-object p1, p0, Laceq;->b:Lacej;

    .line 9
    .line 10
    iput-object p2, p0, Laceq;->c:Labyv;

    .line 11
    .line 12
    iput p3, p0, Laceq;->d:I

    .line 13
    .line 14
    return-void
.end method

.method private final a()V
    .locals 2

    .line 1
    iget v0, p0, Laceq;->j:I

    .line 2
    .line 3
    if-nez v0, :cond_1

    .line 4
    .line 5
    const/4 v0, 0x0

    .line 6
    :goto_0
    iget-object v1, p0, Laceq;->k:Ljava/util/ArrayList;

    .line 7
    .line 8
    invoke-virtual {v1}, Ljava/util/ArrayList;->size()I

    .line 9
    .line 10
    .line 11
    move-result v1

    .line 12
    if-ge v0, v1, :cond_1

    .line 13
    .line 14
    iget-object v1, p0, Laceq;->k:Ljava/util/ArrayList;

    .line 15
    .line 16
    invoke-virtual {v1, v0}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 17
    .line 18
    .line 19
    move-result-object v1

    .line 20
    check-cast v1, Lacep;

    .line 21
    .line 22
    if-eqz v1, :cond_1

    .line 23
    .line 24
    add-int/lit8 v0, v0, 0x1

    .line 25
    .line 26
    iget-boolean v1, v1, Lacep;->d:Z

    .line 27
    .line 28
    if-eqz v1, :cond_0

    .line 29
    .line 30
    iput v0, p0, Laceq;->j:I

    .line 31
    .line 32
    invoke-direct {p0}, Laceq;->r()V

    .line 33
    .line 34
    .line 35
    goto :goto_1

    .line 36
    :cond_0
    goto :goto_0

    .line 37
    :cond_1
    :goto_1
    return-void
.end method

.method private final p()Z
    .locals 1

    .line 1
    iget-object v0, p0, Laceq;->a:Ljava/io/InputStream;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    iget p0, p0, Laceq;->j:I

    .line 6
    .line 7
    if-gtz p0, :cond_0

    .line 8
    .line 9
    const/4 p0, 0x0

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    const/4 p0, 0x1

    .line 12
    :goto_0
    return p0
.end method

.method private final q()Z
    .locals 1

    .line 1
    iget-boolean v0, p0, Laceq;->l:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget v0, p0, Laceq;->i:I

    .line 6
    .line 7
    iget p0, p0, Laceq;->m:I

    .line 8
    .line 9
    if-lt v0, p0, :cond_0

    .line 10
    .line 11
    const/4 p0, 0x1

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    const/4 p0, 0x0

    .line 14
    :goto_0
    return p0
.end method

.method private final r()V
    .locals 1

    .line 1
    iget-object v0, p0, Laceq;->f:Lacoc;

    .line 2
    .line 3
    invoke-static {v0}, Lwcs;->bA(Ljava/lang/Object;)V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Laceq;->f:Lacoc;

    .line 7
    .line 8
    invoke-static {v0}, Lacoc;->g(Lacoc;)V

    .line 9
    .line 10
    .line 11
    iget-object v0, p0, Laceq;->f:Lacoc;

    .line 12
    .line 13
    invoke-static {v0}, Lacoc;->g(Lacoc;)V

    .line 14
    .line 15
    .line 16
    iget v0, p0, Laceq;->o:I

    .line 17
    .line 18
    add-int/lit8 v0, v0, 0x1

    .line 19
    .line 20
    iput v0, p0, Laceq;->o:I

    .line 21
    .line 22
    return-void
.end method


# virtual methods
.method protected abstract b(Lacdg;)V
.end method

.method protected abstract c()V
.end method

.method public abstract d(ILandroid/os/Parcel;)V
.end method

.method public e()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public abstract f(Landroid/os/Parcel;)V
.end method

.method public final declared-synchronized g()Ljava/io/InputStream;
    .locals 7

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Laceq;->a:Ljava/io/InputStream;

    .line 3
    .line 4
    const/4 v1, 0x0

    .line 5
    const/4 v2, 0x0

    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    iput-object v1, p0, Laceq;->a:Ljava/io/InputStream;

    .line 9
    .line 10
    goto :goto_2

    .line 11
    :cond_0
    iget v0, p0, Laceq;->p:I

    .line 12
    .line 13
    if-lez v0, :cond_3

    .line 14
    .line 15
    invoke-direct {p0}, Laceq;->p()Z

    .line 16
    .line 17
    .line 18
    move-result v0

    .line 19
    if-eqz v0, :cond_3

    .line 20
    .line 21
    iget v0, p0, Laceq;->j:I

    .line 22
    .line 23
    iput v2, p0, Laceq;->j:I

    .line 24
    .line 25
    const/4 v3, 0x1

    .line 26
    if-ne v0, v3, :cond_1

    .line 27
    .line 28
    iget-object v3, p0, Laceq;->k:Ljava/util/ArrayList;

    .line 29
    .line 30
    invoke-virtual {v3, v2}, Ljava/util/ArrayList;->remove(I)Ljava/lang/Object;

    .line 31
    .line 32
    .line 33
    move-result-object v3

    .line 34
    check-cast v3, Lacep;

    .line 35
    .line 36
    iget v4, v3, Lacep;->c:I

    .line 37
    .line 38
    iget-object v4, v3, Lacep;->a:Ljava/io/InputStream;

    .line 39
    .line 40
    new-instance v4, Lacek;

    .line 41
    .line 42
    iget-object v3, v3, Lacep;->b:[B

    .line 43
    .line 44
    invoke-direct {v4, v3}, Lacek;-><init>([B)V

    .line 45
    .line 46
    .line 47
    goto :goto_1

    .line 48
    :cond_1
    new-array v3, v0, [[B

    .line 49
    .line 50
    move v4, v2

    .line 51
    move v5, v4

    .line 52
    :goto_0
    if-ge v4, v0, :cond_2

    .line 53
    .line 54
    iget-object v6, p0, Laceq;->k:Ljava/util/ArrayList;

    .line 55
    .line 56
    invoke-virtual {v6, v2}, Ljava/util/ArrayList;->remove(I)Ljava/lang/Object;

    .line 57
    .line 58
    .line 59
    move-result-object v6

    .line 60
    check-cast v6, Lacep;

    .line 61
    .line 62
    iget-object v6, v6, Lacep;->b:[B

    .line 63
    .line 64
    aput-object v6, v3, v4

    .line 65
    .line 66
    array-length v6, v6

    .line 67
    add-int/2addr v5, v6

    .line 68
    add-int/lit8 v4, v4, 0x1

    .line 69
    .line 70
    goto :goto_0

    .line 71
    :cond_2
    new-instance v4, Lacek;

    .line 72
    .line 73
    invoke-direct {v4, v3, v5}, Lacek;-><init>([[BI)V

    .line 74
    .line 75
    .line 76
    :goto_1
    iget v3, p0, Laceq;->i:I

    .line 77
    .line 78
    add-int/2addr v3, v0

    .line 79
    iput v3, p0, Laceq;->i:I

    .line 80
    .line 81
    invoke-direct {p0}, Laceq;->a()V

    .line 82
    .line 83
    .line 84
    move-object v0, v4

    .line 85
    goto :goto_2

    .line 86
    :cond_3
    move-object v0, v1

    .line 87
    :goto_2
    if-eqz v0, :cond_4

    .line 88
    .line 89
    iget v1, p0, Laceq;->p:I

    .line 90
    .line 91
    add-int/lit8 v1, v1, -0x1

    .line 92
    .line 93
    iput v1, p0, Laceq;->p:I

    .line 94
    .line 95
    goto :goto_3

    .line 96
    :cond_4
    iput-boolean v2, p0, Laceq;->r:Z

    .line 97
    .line 98
    invoke-direct {p0}, Laceq;->q()Z

    .line 99
    .line 100
    .line 101
    move-result v2

    .line 102
    if-eqz v2, :cond_5

    .line 103
    .line 104
    invoke-virtual {p0}, Laceq;->n()Z

    .line 105
    .line 106
    .line 107
    move-result v2

    .line 108
    if-nez v2, :cond_5

    .line 109
    .line 110
    sget-object v0, Laceo;->d:Laceo;

    .line 111
    .line 112
    invoke-virtual {p0, v0}, Laceq;->k(Laceo;)V

    .line 113
    .line 114
    .line 115
    invoke-virtual {p0}, Laceq;->i()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 116
    .line 117
    .line 118
    monitor-exit p0

    .line 119
    goto :goto_4

    .line 120
    :cond_5
    :goto_3
    monitor-exit p0

    .line 121
    move-object v1, v0

    .line 122
    :goto_4
    return-object v1

    .line 123
    :goto_5
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 124
    throw v0

    .line 125
    :catchall_0
    move-exception v0

    .line 126
    goto :goto_5
.end method

.method public final h(Lacdg;Lacdg;Z)V
    .locals 8

    .line 1
    invoke-virtual {p0}, Laceq;->n()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_5

    .line 6
    .line 7
    invoke-virtual {p0}, Laceq;->o()Z

    .line 8
    .line 9
    .line 10
    move-result v1

    .line 11
    sget-object v0, Laceo;->f:Laceo;

    .line 12
    .line 13
    invoke-virtual {p0, v0}, Laceq;->k(Laceo;)V

    .line 14
    .line 15
    .line 16
    if-nez v1, :cond_0

    .line 17
    .line 18
    iget-object v0, p0, Laceq;->f:Lacoc;

    .line 19
    .line 20
    invoke-virtual {v0, p2}, Lacoc;->d(Lacdg;)V

    .line 21
    .line 22
    .line 23
    :cond_0
    if-nez p3, :cond_3

    .line 24
    .line 25
    iget-object p3, p0, Laceq;->b:Lacej;

    .line 26
    .line 27
    iget v0, p0, Laceq;->d:I

    .line 28
    .line 29
    :try_start_0
    invoke-static {}, Lacff;->c()Lacff;

    .line 30
    .line 31
    .line 32
    move-result-object v2
    :try_end_0
    .catch Lacdh; {:try_start_0 .. :try_end_0} :catch_0

    .line 33
    :try_start_1
    invoke-virtual {v2}, Lacff;->a()Landroid/os/Parcel;

    .line 34
    .line 35
    .line 36
    move-result-object v3

    .line 37
    const/4 v4, 0x0

    .line 38
    invoke-virtual {v3, v4}, Landroid/os/Parcel;->writeInt(I)V

    .line 39
    .line 40
    .line 41
    invoke-virtual {v2}, Lacff;->a()Landroid/os/Parcel;

    .line 42
    .line 43
    .line 44
    move-result-object v3

    .line 45
    iget-object v5, p1, Lacdg;->o:Lacdd;

    .line 46
    .line 47
    iget v5, v5, Lacdd;->r:I

    .line 48
    .line 49
    shl-int/lit8 v5, v5, 0x10

    .line 50
    .line 51
    iget-object p1, p1, Lacdg;->p:Ljava/lang/String;

    .line 52
    .line 53
    if-eqz p1, :cond_1

    .line 54
    .line 55
    invoke-virtual {p1}, Ljava/lang/String;->length()I

    .line 56
    .line 57
    .line 58
    move-result v6

    .line 59
    const/16 v7, 0x3e8

    .line 60
    .line 61
    if-le v6, v7, :cond_1

    .line 62
    .line 63
    invoke-virtual {p1, v4, v7}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 64
    .line 65
    .line 66
    move-result-object p1

    .line 67
    :cond_1
    if-eqz p1, :cond_2

    .line 68
    .line 69
    or-int/lit8 v5, v5, 0x20

    .line 70
    .line 71
    invoke-virtual {v3, p1}, Landroid/os/Parcel;->writeString(Ljava/lang/String;)V

    .line 72
    .line 73
    .line 74
    :cond_2
    invoke-virtual {v2}, Lacff;->a()Landroid/os/Parcel;

    .line 75
    .line 76
    .line 77
    move-result-object p1

    .line 78
    or-int/lit8 v5, v5, 0x8

    .line 79
    .line 80
    invoke-static {p1, v5}, Lacfm;->b(Landroid/os/Parcel;I)V

    .line 81
    .line 82
    .line 83
    invoke-virtual {p3, v0, v2}, Lacej;->v(ILacff;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 84
    .line 85
    .line 86
    :try_start_2
    invoke-virtual {v2}, Lacff;->close()V
    :try_end_2
    .catch Lacdh; {:try_start_2 .. :try_end_2} :catch_0

    .line 87
    .line 88
    .line 89
    goto :goto_1

    .line 90
    :catchall_0
    move-exception v0

    .line 91
    move-object p1, v0

    .line 92
    :try_start_3
    invoke-virtual {v2}, Lacff;->close()V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 93
    .line 94
    .line 95
    goto :goto_0

    .line 96
    :catchall_1
    move-exception v0

    .line 97
    move-object p3, v0

    .line 98
    :try_start_4
    invoke-virtual {p1, p3}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 99
    .line 100
    .line 101
    :goto_0
    throw p1
    :try_end_4
    .catch Lacdh; {:try_start_4 .. :try_end_4} :catch_0

    .line 102
    :catch_0
    move-exception v0

    .line 103
    move-object p1, v0

    .line 104
    move-object v7, p1

    .line 105
    sget-object v2, Lacej;->g:Ljava/util/logging/Logger;

    .line 106
    .line 107
    sget-object v3, Ljava/util/logging/Level;->FINER:Ljava/util/logging/Level;

    .line 108
    .line 109
    const-string v5, "sendOutOfBandClose"

    .line 110
    .line 111
    const-string v6, "Failed sending oob close transaction"

    .line 112
    .line 113
    const-string v4, "io.grpc.binder.internal.BinderTransport"

    .line 114
    .line 115
    invoke-virtual/range {v2 .. v7}, Ljava/util/logging/Logger;->logp(Ljava/util/logging/Level;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 116
    .line 117
    .line 118
    :cond_3
    :goto_1
    if-nez v1, :cond_4

    .line 119
    .line 120
    invoke-virtual {p0, p2}, Laceq;->b(Lacdg;)V

    .line 121
    .line 122
    .line 123
    :cond_4
    invoke-virtual {p0}, Laceq;->m()V

    .line 124
    .line 125
    .line 126
    :cond_5
    return-void
.end method

.method final i()V
    .locals 4

    .line 1
    iget-boolean v0, p0, Laceq;->q:Z

    .line 2
    .line 3
    if-nez v0, :cond_7

    .line 4
    .line 5
    const/4 v0, 0x1

    .line 6
    iput-boolean v0, p0, Laceq;->q:Z

    .line 7
    .line 8
    :goto_0
    iget-object v1, p0, Laceq;->h:Laceo;

    .line 9
    .line 10
    invoke-virtual {v1}, Laceo;->ordinal()I

    .line 11
    .line 12
    .line 13
    move-result v1

    .line 14
    const/4 v2, 0x3

    .line 15
    const/4 v3, 0x2

    .line 16
    if-eq v1, v3, :cond_0

    .line 17
    .line 18
    if-ne v1, v2, :cond_6

    .line 19
    .line 20
    iget-object v1, p0, Laceq;->g:Lacof;

    .line 21
    .line 22
    if-eqz v1, :cond_6

    .line 23
    .line 24
    iget-boolean v1, p0, Laceq;->l:Z

    .line 25
    .line 26
    if-eqz v1, :cond_6

    .line 27
    .line 28
    goto :goto_1

    .line 29
    :cond_0
    iget-object v1, p0, Laceq;->g:Lacof;

    .line 30
    .line 31
    if-eqz v1, :cond_6

    .line 32
    .line 33
    iget-boolean v1, p0, Laceq;->r:Z

    .line 34
    .line 35
    if-nez v1, :cond_6

    .line 36
    .line 37
    invoke-direct {p0}, Laceq;->p()Z

    .line 38
    .line 39
    .line 40
    move-result v1

    .line 41
    if-eqz v1, :cond_1

    .line 42
    .line 43
    iget v1, p0, Laceq;->p:I

    .line 44
    .line 45
    if-eqz v1, :cond_6

    .line 46
    .line 47
    goto :goto_1

    .line 48
    :cond_1
    invoke-direct {p0}, Laceq;->q()Z

    .line 49
    .line 50
    .line 51
    move-result v1

    .line 52
    if-eqz v1, :cond_6

    .line 53
    .line 54
    :goto_1
    iget-object v1, p0, Laceq;->h:Laceo;

    .line 55
    .line 56
    invoke-virtual {v1}, Laceo;->ordinal()I

    .line 57
    .line 58
    .line 59
    move-result v1

    .line 60
    if-eq v1, v3, :cond_2

    .line 61
    .line 62
    if-eq v1, v2, :cond_4

    .line 63
    .line 64
    new-instance p0, Ljava/lang/AssertionError;

    .line 65
    .line 66
    invoke-direct {p0}, Ljava/lang/AssertionError;-><init>()V

    .line 67
    .line 68
    .line 69
    throw p0

    .line 70
    :cond_2
    iget-boolean v1, p0, Laceq;->r:Z

    .line 71
    .line 72
    if-nez v1, :cond_5

    .line 73
    .line 74
    invoke-direct {p0}, Laceq;->p()Z

    .line 75
    .line 76
    .line 77
    move-result v1

    .line 78
    if-eqz v1, :cond_3

    .line 79
    .line 80
    iput-boolean v0, p0, Laceq;->r:Z

    .line 81
    .line 82
    iget-object v1, p0, Laceq;->g:Lacof;

    .line 83
    .line 84
    invoke-interface {v1, p0}, Lacof;->d(Lacoe;)V

    .line 85
    .line 86
    .line 87
    goto :goto_2

    .line 88
    :cond_3
    iget-boolean v1, p0, Laceq;->l:Z

    .line 89
    .line 90
    if-eqz v1, :cond_5

    .line 91
    .line 92
    sget-object v1, Laceo;->d:Laceo;

    .line 93
    .line 94
    invoke-virtual {p0, v1}, Laceq;->k(Laceo;)V

    .line 95
    .line 96
    .line 97
    :cond_4
    iget-boolean v1, p0, Laceq;->l:Z

    .line 98
    .line 99
    if-eqz v1, :cond_5

    .line 100
    .line 101
    sget-object v1, Laceo;->e:Laceo;

    .line 102
    .line 103
    invoke-virtual {p0, v1}, Laceq;->k(Laceo;)V

    .line 104
    .line 105
    .line 106
    invoke-virtual {p0}, Laceq;->c()V

    .line 107
    .line 108
    .line 109
    :cond_5
    :goto_2
    goto :goto_0

    .line 110
    :cond_6
    const/4 v0, 0x0

    .line 111
    iput-boolean v0, p0, Laceq;->q:Z

    .line 112
    .line 113
    :cond_7
    return-void
.end method

.method final declared-synchronized j(Landroid/os/Parcel;)V
    .locals 12

    .line 1
    const-string v0, "Message size is larger than remaining parcel size: "

    .line 2
    .line 3
    monitor-enter p0

    .line 4
    :try_start_0
    invoke-virtual {p0}, Laceq;->n()Z

    .line 5
    .line 6
    .line 7
    move-result v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 8
    if-eqz v1, :cond_0

    .line 9
    .line 10
    monitor-exit p0

    .line 11
    return-void

    .line 12
    :cond_0
    const/4 v1, 0x0

    .line 13
    :try_start_1
    invoke-virtual {p1}, Landroid/os/Parcel;->readInt()I

    .line 14
    .line 15
    .line 16
    move-result v2

    .line 17
    const/16 v3, 0x8

    .line 18
    .line 19
    invoke-static {v2, v3}, Lacfm;->c(II)Z

    .line 20
    .line 21
    .line 22
    move-result v3

    .line 23
    const/4 v4, 0x1

    .line 24
    if-eqz v3, :cond_1

    .line 25
    .line 26
    invoke-static {v2, p1}, Lacfm;->a(ILandroid/os/Parcel;)Lacdg;

    .line 27
    .line 28
    .line 29
    move-result-object p1

    .line 30
    invoke-virtual {p0, p1, p1, v4}, Laceq;->h(Lacdg;Lacdg;Z)V
    :try_end_1
    .catch Lacdh; {:try_start_1 .. :try_end_1} :catch_0
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 31
    .line 32
    .line 33
    monitor-exit p0

    .line 34
    return-void

    .line 35
    :cond_1
    :try_start_2
    invoke-virtual {p1}, Landroid/os/Parcel;->readInt()I

    .line 36
    .line 37
    .line 38
    move-result v3

    .line 39
    invoke-static {v2, v4}, Lacfm;->c(II)Z

    .line 40
    .line 41
    .line 42
    move-result v5

    .line 43
    const/4 v6, 0x2

    .line 44
    invoke-static {v2, v6}, Lacfm;->c(II)Z

    .line 45
    .line 46
    .line 47
    move-result v6

    .line 48
    const/4 v7, 0x4

    .line 49
    invoke-static {v2, v7}, Lacfm;->c(II)Z

    .line 50
    .line 51
    .line 52
    move-result v7

    .line 53
    if-eqz v5, :cond_2

    .line 54
    .line 55
    invoke-virtual {p0, p1}, Laceq;->f(Landroid/os/Parcel;)V

    .line 56
    .line 57
    .line 58
    sget-object v5, Laceo;->c:Laceo;

    .line 59
    .line 60
    invoke-virtual {p0, v5}, Laceq;->k(Laceo;)V

    .line 61
    .line 62
    .line 63
    :cond_2
    if-eqz v6, :cond_d

    .line 64
    .line 65
    and-int/lit8 v5, v2, 0x40

    .line 66
    .line 67
    const/4 v8, 0x0

    .line 68
    if-nez v5, :cond_c

    .line 69
    .line 70
    invoke-virtual {p1}, Landroid/os/Parcel;->readInt()I

    .line 71
    .line 72
    .line 73
    move-result v5

    .line 74
    invoke-virtual {p1}, Landroid/os/Parcel;->dataAvail()I

    .line 75
    .line 76
    .line 77
    move-result v9

    .line 78
    if-gt v5, v9, :cond_b

    .line 79
    .line 80
    invoke-static {v5}, Lacel;->c(I)[B

    .line 81
    .line 82
    .line 83
    move-result-object v0

    .line 84
    if-lez v5, :cond_3

    .line 85
    .line 86
    invoke-virtual {p1, v0}, Landroid/os/Parcel;->readByteArray([B)V

    .line 87
    .line 88
    .line 89
    :cond_3
    and-int/lit16 v9, v2, 0x80

    .line 90
    .line 91
    if-eqz v9, :cond_4

    .line 92
    .line 93
    move v10, v1

    .line 94
    goto :goto_0

    .line 95
    :cond_4
    move v10, v4

    .line 96
    :goto_0
    iget-object v11, p0, Laceq;->k:Ljava/util/ArrayList;

    .line 97
    .line 98
    if-nez v11, :cond_7

    .line 99
    .line 100
    iget v11, p0, Laceq;->o:I

    .line 101
    .line 102
    if-nez v11, :cond_6

    .line 103
    .line 104
    if-nez v9, :cond_6

    .line 105
    .line 106
    iget v9, p0, Laceq;->i:I

    .line 107
    .line 108
    if-ne v3, v9, :cond_6

    .line 109
    .line 110
    iget-object v5, p0, Laceq;->a:Ljava/io/InputStream;

    .line 111
    .line 112
    if-nez v5, :cond_5

    .line 113
    .line 114
    move v5, v4

    .line 115
    goto :goto_1

    .line 116
    :cond_5
    move v5, v1

    .line 117
    :goto_1
    invoke-static {v5}, Lwcs;->bt(Z)V

    .line 118
    .line 119
    .line 120
    new-instance v5, Lacek;

    .line 121
    .line 122
    invoke-direct {v5, v0}, Lacek;-><init>([B)V

    .line 123
    .line 124
    .line 125
    iput-object v5, p0, Laceq;->a:Ljava/io/InputStream;

    .line 126
    .line 127
    invoke-direct {p0}, Laceq;->r()V

    .line 128
    .line 129
    .line 130
    goto/16 :goto_3

    .line 131
    .line 132
    :cond_6
    new-instance v9, Ljava/util/ArrayList;

    .line 133
    .line 134
    const/16 v11, 0x10

    .line 135
    .line 136
    invoke-direct {v9, v11}, Ljava/util/ArrayList;-><init>(I)V

    .line 137
    .line 138
    .line 139
    iput-object v9, p0, Laceq;->k:Ljava/util/ArrayList;

    .line 140
    .line 141
    :cond_7
    new-instance v9, Lacep;

    .line 142
    .line 143
    invoke-direct {v9, v0, v5, v10}, Lacep;-><init>([BIZ)V

    .line 144
    .line 145
    .line 146
    iget v0, p0, Laceq;->i:I

    .line 147
    .line 148
    sub-int v0, v3, v0

    .line 149
    .line 150
    iget-object v5, p0, Laceq;->k:Ljava/util/ArrayList;

    .line 151
    .line 152
    invoke-virtual {v5}, Ljava/util/ArrayList;->size()I

    .line 153
    .line 154
    .line 155
    move-result v5

    .line 156
    iget-object v10, p0, Laceq;->k:Ljava/util/ArrayList;

    .line 157
    .line 158
    if-ge v0, v5, :cond_8

    .line 159
    .line 160
    invoke-virtual {v10, v0, v9}, Ljava/util/ArrayList;->set(ILjava/lang/Object;)Ljava/lang/Object;

    .line 161
    .line 162
    .line 163
    invoke-direct {p0}, Laceq;->a()V

    .line 164
    .line 165
    .line 166
    goto :goto_3

    .line 167
    :cond_8
    invoke-virtual {v10}, Ljava/util/ArrayList;->size()I

    .line 168
    .line 169
    .line 170
    move-result v5

    .line 171
    if-le v0, v5, :cond_a

    .line 172
    .line 173
    :goto_2
    iget-object v5, p0, Laceq;->k:Ljava/util/ArrayList;

    .line 174
    .line 175
    invoke-virtual {v5, v8}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 176
    .line 177
    .line 178
    iget-object v5, p0, Laceq;->k:Ljava/util/ArrayList;

    .line 179
    .line 180
    invoke-virtual {v5}, Ljava/util/ArrayList;->size()I

    .line 181
    .line 182
    .line 183
    move-result v5

    .line 184
    if-gt v0, v5, :cond_9

    .line 185
    .line 186
    iget-object v0, p0, Laceq;->k:Ljava/util/ArrayList;

    .line 187
    .line 188
    invoke-virtual {v0, v9}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 189
    .line 190
    .line 191
    goto :goto_3

    .line 192
    :cond_9
    goto :goto_2

    .line 193
    :cond_a
    iget-object v0, p0, Laceq;->k:Ljava/util/ArrayList;

    .line 194
    .line 195
    invoke-virtual {v0, v9}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 196
    .line 197
    .line 198
    invoke-direct {p0}, Laceq;->a()V

    .line 199
    .line 200
    .line 201
    goto :goto_3

    .line 202
    :cond_b
    sget-object v2, Lacdg;->k:Lacdg;

    .line 203
    .line 204
    invoke-virtual {p1}, Landroid/os/Parcel;->dataAvail()I

    .line 205
    .line 206
    .line 207
    move-result p1

    .line 208
    new-instance v3, Ljava/lang/StringBuilder;

    .line 209
    .line 210
    invoke-direct {v3, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 211
    .line 212
    .line 213
    invoke-virtual {v3, v5}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 214
    .line 215
    .line 216
    const-string v0, " > "

    .line 217
    .line 218
    invoke-virtual {v3, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 219
    .line 220
    .line 221
    invoke-virtual {v3, p1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 222
    .line 223
    .line 224
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 225
    .line 226
    .line 227
    move-result-object p1

    .line 228
    invoke-virtual {v2, p1}, Lacdg;->e(Ljava/lang/String;)Lacdg;

    .line 229
    .line 230
    .line 231
    move-result-object p1

    .line 232
    new-instance v0, Lacdh;

    .line 233
    .line 234
    invoke-direct {v0, p1, v8}, Lacdh;-><init>(Lacdg;Lacca;)V

    .line 235
    .line 236
    .line 237
    throw v0

    .line 238
    :cond_c
    iget-object p1, p0, Laceq;->c:Labyv;

    .line 239
    .line 240
    sget-object v0, Lacej;->i:Labyu;

    .line 241
    .line 242
    invoke-virtual {p1, v0}, Labyv;->a(Labyu;)Ljava/lang/Object;

    .line 243
    .line 244
    .line 245
    move-result-object p1

    .line 246
    check-cast p1, Lacdz;

    .line 247
    .line 248
    sget-object p1, Lacdg;->f:Lacdg;

    .line 249
    .line 250
    const-string v0, "Parcelable messages not allowed"

    .line 251
    .line 252
    invoke-virtual {p1, v0}, Lacdg;->e(Ljava/lang/String;)Lacdg;

    .line 253
    .line 254
    .line 255
    move-result-object p1

    .line 256
    new-instance v0, Lacdh;

    .line 257
    .line 258
    invoke-direct {v0, p1, v8}, Lacdh;-><init>(Lacdg;Lacca;)V

    .line 259
    .line 260
    .line 261
    throw v0

    .line 262
    :cond_d
    :goto_3
    if-eqz v7, :cond_e

    .line 263
    .line 264
    invoke-virtual {p0, v2, p1}, Laceq;->d(ILandroid/os/Parcel;)V

    .line 265
    .line 266
    .line 267
    iput v3, p0, Laceq;->m:I

    .line 268
    .line 269
    iput-boolean v4, p0, Laceq;->l:Z

    .line 270
    .line 271
    :cond_e
    iget v0, p0, Laceq;->i:I

    .line 272
    .line 273
    if-ne v3, v0, :cond_10

    .line 274
    .line 275
    iget-object v2, p0, Laceq;->k:Ljava/util/ArrayList;

    .line 276
    .line 277
    if-nez v2, :cond_f

    .line 278
    .line 279
    add-int/2addr v0, v4

    .line 280
    iput v0, p0, Laceq;->i:I

    .line 281
    .line 282
    goto :goto_4

    .line 283
    :cond_f
    if-nez v6, :cond_10

    .line 284
    .line 285
    if-nez v7, :cond_10

    .line 286
    .line 287
    invoke-virtual {v2, v1}, Ljava/util/ArrayList;->remove(I)Ljava/lang/Object;

    .line 288
    .line 289
    .line 290
    iget v0, p0, Laceq;->i:I

    .line 291
    .line 292
    add-int/2addr v0, v4

    .line 293
    iput v0, p0, Laceq;->i:I

    .line 294
    .line 295
    invoke-direct {p0}, Laceq;->a()V

    .line 296
    .line 297
    .line 298
    :cond_10
    :goto_4
    invoke-virtual {p1}, Landroid/os/Parcel;->dataSize()I

    .line 299
    .line 300
    .line 301
    move-result p1

    .line 302
    iget v0, p0, Laceq;->n:I

    .line 303
    .line 304
    add-int/2addr v0, p1

    .line 305
    iput v0, p0, Laceq;->n:I

    .line 306
    .line 307
    iget-object p1, p0, Laceq;->f:Lacoc;

    .line 308
    .line 309
    if-eqz p1, :cond_11

    .line 310
    .line 311
    if-eqz v0, :cond_11

    .line 312
    .line 313
    int-to-long v2, v0

    .line 314
    invoke-virtual {p1, v2, v3}, Lacoc;->b(J)V

    .line 315
    .line 316
    .line 317
    iget-object p1, p0, Laceq;->f:Lacoc;

    .line 318
    .line 319
    invoke-static {p1}, Lacoc;->g(Lacoc;)V

    .line 320
    .line 321
    .line 322
    iput v1, p0, Laceq;->n:I

    .line 323
    .line 324
    :cond_11
    invoke-virtual {p0}, Laceq;->i()V
    :try_end_2
    .catch Lacdh; {:try_start_2 .. :try_end_2} :catch_0
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 325
    .line 326
    .line 327
    monitor-exit p0

    .line 328
    goto :goto_5

    .line 329
    :catch_0
    move-exception p1

    .line 330
    :try_start_3
    iget-object p1, p1, Lacdh;->a:Lacdg;

    .line 331
    .line 332
    invoke-virtual {p0, p1, p1, v1}, Laceq;->h(Lacdg;Lacdg;Z)V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 333
    .line 334
    .line 335
    monitor-exit p0

    .line 336
    :goto_5
    return-void

    .line 337
    :goto_6
    :try_start_4
    monitor-exit p0
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    .line 338
    throw p1

    .line 339
    :catchall_0
    move-exception p1

    .line 340
    goto :goto_6
.end method

.method protected final k(Laceo;)V
    .locals 6

    .line 1
    iget-object v0, p0, Laceq;->h:Laceo;

    .line 2
    .line 3
    invoke-virtual {p1}, Laceo;->ordinal()I

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    const-string v2, "%s -> %s"

    .line 8
    .line 9
    const/4 v3, 0x0

    .line 10
    const/4 v4, 0x1

    .line 11
    if-eq v1, v4, :cond_7

    .line 12
    .line 13
    const/4 v5, 0x2

    .line 14
    if-eq v1, v5, :cond_4

    .line 15
    .line 16
    const/4 v5, 0x3

    .line 17
    if-eq v1, v5, :cond_2

    .line 18
    .line 19
    const/4 v5, 0x4

    .line 20
    if-eq v1, v5, :cond_0

    .line 21
    .line 22
    const/4 v0, 0x5

    .line 23
    if-eq v1, v0, :cond_9

    .line 24
    .line 25
    new-instance p0, Ljava/lang/AssertionError;

    .line 26
    .line 27
    invoke-direct {p0}, Ljava/lang/AssertionError;-><init>()V

    .line 28
    .line 29
    .line 30
    throw p0

    .line 31
    :cond_0
    sget-object v1, Laceo;->d:Laceo;

    .line 32
    .line 33
    if-ne v0, v1, :cond_1

    .line 34
    .line 35
    move v3, v4

    .line 36
    :cond_1
    invoke-static {v3, v2, v0, p1}, Lwcs;->by(ZLjava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 37
    .line 38
    .line 39
    goto :goto_0

    .line 40
    :cond_2
    sget-object v1, Laceo;->c:Laceo;

    .line 41
    .line 42
    if-ne v0, v1, :cond_3

    .line 43
    .line 44
    move v3, v4

    .line 45
    :cond_3
    invoke-static {v3, v2, v0, p1}, Lwcs;->by(ZLjava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 46
    .line 47
    .line 48
    goto :goto_0

    .line 49
    :cond_4
    sget-object v1, Laceo;->b:Laceo;

    .line 50
    .line 51
    if-eq v0, v1, :cond_5

    .line 52
    .line 53
    sget-object v1, Laceo;->a:Laceo;

    .line 54
    .line 55
    if-ne v0, v1, :cond_6

    .line 56
    .line 57
    :cond_5
    move v3, v4

    .line 58
    :cond_6
    invoke-static {v3, v2, v0, p1}, Lwcs;->by(ZLjava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 59
    .line 60
    .line 61
    goto :goto_0

    .line 62
    :cond_7
    sget-object v1, Laceo;->a:Laceo;

    .line 63
    .line 64
    if-ne v0, v1, :cond_8

    .line 65
    .line 66
    move v3, v4

    .line 67
    :cond_8
    invoke-static {v3, v2, v0, p1}, Lwcs;->by(ZLjava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 68
    .line 69
    .line 70
    :cond_9
    :goto_0
    iput-object p1, p0, Laceq;->h:Laceo;

    .line 71
    .line 72
    return-void
.end method

.method public final l(I)V
    .locals 1

    .line 1
    iget v0, p0, Laceq;->p:I

    .line 2
    .line 3
    add-int/2addr v0, p1

    .line 4
    iput v0, p0, Laceq;->p:I

    .line 5
    .line 6
    invoke-virtual {p0}, Laceq;->i()V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method final m()V
    .locals 4

    .line 1
    iget v0, p0, Laceq;->d:I

    .line 2
    .line 3
    iget-object v1, p0, Laceq;->b:Lacej;

    .line 4
    .line 5
    iget-object v2, v1, Lacej;->m:Lj$/util/concurrent/ConcurrentHashMap;

    .line 6
    .line 7
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    invoke-virtual {v2, v0}, Lj$/util/concurrent/ConcurrentHashMap;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    if-eqz v0, :cond_1

    .line 16
    .line 17
    invoke-virtual {v2}, Lj$/util/concurrent/ConcurrentHashMap;->isEmpty()Z

    .line 18
    .line 19
    .line 20
    move-result v0

    .line 21
    if-eqz v0, :cond_0

    .line 22
    .line 23
    iget-object v0, v1, Lacej;->k:Ljava/util/concurrent/ScheduledExecutorService;

    .line 24
    .line 25
    new-instance v2, Lzxh;

    .line 26
    .line 27
    const/4 v3, 0x2

    .line 28
    invoke-direct {v2, v1, v3}, Lzxh;-><init>(Ljava/lang/Object;I)V

    .line 29
    .line 30
    .line 31
    invoke-interface {v0, v2}, Ljava/util/concurrent/ScheduledExecutorService;->execute(Ljava/lang/Runnable;)V

    .line 32
    .line 33
    .line 34
    :cond_0
    invoke-virtual {p0}, Laceq;->e()Z

    .line 35
    .line 36
    .line 37
    move-result p0

    .line 38
    if-eqz p0, :cond_1

    .line 39
    .line 40
    check-cast v1, Lacef;

    .line 41
    .line 42
    iget-object p0, v1, Lacef;->d:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 43
    .line 44
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicInteger;->decrementAndGet()I

    .line 45
    .line 46
    .line 47
    move-result p0

    .line 48
    if-nez p0, :cond_1

    .line 49
    .line 50
    iget-object p0, v1, Lacef;->e:Laclf;

    .line 51
    .line 52
    const/4 v0, 0x0

    .line 53
    invoke-interface {p0, v0}, Laclf;->a(Z)V

    .line 54
    .line 55
    .line 56
    :cond_1
    return-void
.end method

.method protected final n()Z
    .locals 1

    .line 1
    iget-object p0, p0, Laceq;->h:Laceo;

    .line 2
    .line 3
    sget-object v0, Laceo;->f:Laceo;

    .line 4
    .line 5
    if-ne p0, v0, :cond_0

    .line 6
    .line 7
    const/4 p0, 0x1

    .line 8
    goto :goto_0

    .line 9
    :cond_0
    const/4 p0, 0x0

    .line 10
    :goto_0
    return p0
.end method

.method final o()Z
    .locals 1

    .line 1
    iget-object p0, p0, Laceq;->h:Laceo;

    .line 2
    .line 3
    sget-object v0, Laceo;->a:Laceo;

    .line 4
    .line 5
    if-ne p0, v0, :cond_0

    .line 6
    .line 7
    const/4 p0, 0x1

    .line 8
    goto :goto_0

    .line 9
    :cond_0
    const/4 p0, 0x0

    .line 10
    :goto_0
    return p0
.end method

.method public final declared-synchronized toString()Ljava/lang/String;
    .locals 6

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    invoke-virtual {p0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 3
    .line 4
    .line 5
    move-result-object v0

    .line 6
    invoke-virtual {v0}, Ljava/lang/Class;->getSimpleName()Ljava/lang/String;

    .line 7
    .line 8
    .line 9
    move-result-object v0

    .line 10
    iget-boolean v1, p0, Laceq;->l:Z

    .line 11
    .line 12
    iget-object v2, p0, Laceq;->h:Laceo;

    .line 13
    .line 14
    invoke-static {v2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 15
    .line 16
    .line 17
    move-result-object v2

    .line 18
    invoke-direct {p0}, Laceq;->p()Z

    .line 19
    .line 20
    .line 21
    move-result v3

    .line 22
    iget-object v4, p0, Laceq;->g:Lacof;

    .line 23
    .line 24
    new-instance v5, Ljava/lang/StringBuilder;

    .line 25
    .line 26
    invoke-direct {v5}, Ljava/lang/StringBuilder;-><init>()V

    .line 27
    .line 28
    .line 29
    invoke-virtual {v5, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 30
    .line 31
    .line 32
    const-string v0, "[SfxA="

    .line 33
    .line 34
    invoke-virtual {v5, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 35
    .line 36
    .line 37
    invoke-virtual {v5, v1}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 38
    .line 39
    .line 40
    const-string v0, "/De="

    .line 41
    .line 42
    invoke-virtual {v5, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 43
    .line 44
    .line 45
    invoke-virtual {v5, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 46
    .line 47
    .line 48
    const-string v0, "/Msg="

    .line 49
    .line 50
    invoke-virtual {v5, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 51
    .line 52
    .line 53
    invoke-virtual {v5, v3}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 54
    .line 55
    .line 56
    const-string v0, "/Lis="

    .line 57
    .line 58
    invoke-virtual {v5, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 59
    .line 60
    .line 61
    if-eqz v4, :cond_0

    .line 62
    .line 63
    const/4 v0, 0x1

    .line 64
    goto :goto_0

    .line 65
    :cond_0
    const/4 v0, 0x0

    .line 66
    :goto_0
    invoke-virtual {v5, v0}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 67
    .line 68
    .line 69
    const/16 v0, 0x5d

    .line 70
    .line 71
    invoke-virtual {v5, v0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 72
    .line 73
    .line 74
    invoke-virtual {v5}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 75
    .line 76
    .line 77
    move-result-object v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 78
    monitor-exit p0

    .line 79
    return-object v0

    .line 80
    :goto_1
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 81
    throw v0

    .line 82
    :catchall_0
    move-exception v0

    .line 83
    goto :goto_1
.end method
