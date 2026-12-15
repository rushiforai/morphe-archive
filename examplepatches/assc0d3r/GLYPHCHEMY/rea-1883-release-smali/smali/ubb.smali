.class public final Lubb;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lubx;


# instance fields
.field public final a:Lucb;

.field public final b:Lubo;

.field public final c:Ljava/util/concurrent/Executor;

.field public final d:Ltxg;

.field private final e:Lubo;

.field private final f:Landroid/net/Uri;

.field private final g:Landroid/net/Uri;

.field private final h:Lucg;

.field private final i:Lysr;


# direct methods
.method public constructor <init>(Lucb;Lubo;Lubo;Landroid/net/Uri;Landroid/net/Uri;Lucg;Lysr;Ljava/util/concurrent/Executor;Ltxg;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lubb;->a:Lucb;

    .line 5
    .line 6
    iput-object p2, p0, Lubb;->b:Lubo;

    .line 7
    .line 8
    iput-object p3, p0, Lubb;->e:Lubo;

    .line 9
    .line 10
    iput-object p4, p0, Lubb;->f:Landroid/net/Uri;

    .line 11
    .line 12
    iput-object p5, p0, Lubb;->g:Landroid/net/Uri;

    .line 13
    .line 14
    iput-object p6, p0, Lubb;->h:Lucg;

    .line 15
    .line 16
    iput-object p7, p0, Lubb;->i:Lysr;

    .line 17
    .line 18
    iput-object p8, p0, Lubb;->c:Ljava/util/concurrent/Executor;

    .line 19
    .line 20
    iput-object p9, p0, Lubb;->d:Ltxg;

    .line 21
    .line 22
    return-void
.end method

.method private static j()Lycb;
    .locals 2

    .line 1
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 2
    .line 3
    const-string v1, "Migration flag had unexpected state"

    .line 4
    .line 5
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    invoke-static {v0}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    return-object v0
.end method

.method private final k(Landroid/net/Uri;)V
    .locals 1

    .line 1
    iget-object p0, p0, Lubb;->i:Lysr;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lysr;->n(Landroid/net/Uri;)Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    invoke-virtual {p0, p1}, Lysr;->l(Landroid/net/Uri;)V

    .line 10
    .line 11
    .line 12
    :cond_0
    return-void
.end method


# virtual methods
.method public final a()Lycb;
    .locals 5

    .line 1
    iget-object v0, p0, Lubb;->h:Lucg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lucg;->c()Ltxl;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-virtual {v0}, Ltxl;->ordinal()I

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    const/4 v1, 0x1

    .line 12
    if-eq v0, v1, :cond_2

    .line 13
    .line 14
    const/4 v2, 0x2

    .line 15
    if-eq v0, v2, :cond_1

    .line 16
    .line 17
    const/4 v1, 0x3

    .line 18
    if-eq v0, v1, :cond_0

    .line 19
    .line 20
    invoke-static {}, Lubb;->j()Lycb;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    goto :goto_0

    .line 25
    :cond_0
    iget-object p0, p0, Lubb;->e:Lubo;

    .line 26
    .line 27
    invoke-virtual {p0}, Lubo;->a()Lycb;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    goto :goto_0

    .line 32
    :cond_1
    iget-object v0, p0, Lubb;->a:Lucb;

    .line 33
    .line 34
    invoke-virtual {v0}, Lucb;->a()Lycb;

    .line 35
    .line 36
    .line 37
    move-result-object v0

    .line 38
    invoke-virtual {p0, v0}, Lubb;->b(Lycb;)Lycb;

    .line 39
    .line 40
    .line 41
    move-result-object v0

    .line 42
    new-instance v2, Luaq;

    .line 43
    .line 44
    const/4 v3, 0x6

    .line 45
    invoke-direct {v2, p0, v3}, Luaq;-><init>(Ljava/lang/Object;I)V

    .line 46
    .line 47
    .line 48
    iget-object p0, p0, Lubb;->c:Ljava/util/concurrent/Executor;

    .line 49
    .line 50
    sget v3, Lwnx;->a:I

    .line 51
    .line 52
    invoke-static {}, Lwmz;->b()Lwnp;

    .line 53
    .line 54
    .line 55
    move-result-object v3

    .line 56
    new-instance v4, Lyaj;

    .line 57
    .line 58
    invoke-direct {v4, v3, v2, v1}, Lyaj;-><init>(Lwnp;Lyah;I)V

    .line 59
    .line 60
    .line 61
    sget v1, Lyab;->c:I

    .line 62
    .line 63
    new-instance v1, Lxzz;

    .line 64
    .line 65
    invoke-direct {v1, v0, v4}, Lxzz;-><init>(Lycb;Lyah;)V

    .line 66
    .line 67
    .line 68
    invoke-static {p0, v1}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 69
    .line 70
    .line 71
    move-result-object p0

    .line 72
    invoke-interface {v0, v1, p0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 73
    .line 74
    .line 75
    move-object p0, v1

    .line 76
    goto :goto_0

    .line 77
    :cond_2
    iget-object p0, p0, Lubb;->a:Lucb;

    .line 78
    .line 79
    invoke-virtual {p0}, Lucb;->a()Lycb;

    .line 80
    .line 81
    .line 82
    move-result-object p0

    .line 83
    :goto_0
    return-object p0
.end method

.method public final b(Lycb;)Lycb;
    .locals 2

    .line 1
    new-instance v0, Ltyp;

    .line 2
    .line 3
    const/16 v1, 0x8

    .line 4
    .line 5
    invoke-direct {v0, v1}, Ltyp;-><init>(I)V

    .line 6
    .line 7
    .line 8
    iget-object p0, p0, Lubb;->c:Ljava/util/concurrent/Executor;

    .line 9
    .line 10
    invoke-static {p1, v0, p0}, Lwcs;->H(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 11
    .line 12
    .line 13
    move-result-object p1

    .line 14
    new-instance v0, Ltyp;

    .line 15
    .line 16
    const/16 v1, 0x9

    .line 17
    .line 18
    invoke-direct {v0, v1}, Ltyp;-><init>(I)V

    .line 19
    .line 20
    .line 21
    const-class v1, Ljava/lang/Exception;

    .line 22
    .line 23
    invoke-static {p1, v1, v0, p0}, Lwcs;->E(Lycb;Ljava/lang/Class;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    return-object p0
.end method

.method public final c()Lycb;
    .locals 4

    .line 1
    new-instance v0, Luax;

    .line 2
    .line 3
    const/4 v1, 0x2

    .line 4
    invoke-direct {v0, v1}, Luax;-><init>(I)V

    .line 5
    .line 6
    .line 7
    iget-object v2, p0, Lubb;->h:Lucg;

    .line 8
    .line 9
    invoke-virtual {v2}, Lucg;->c()Ltxl;

    .line 10
    .line 11
    .line 12
    move-result-object v2

    .line 13
    invoke-virtual {v2}, Ltxl;->ordinal()I

    .line 14
    .line 15
    .line 16
    move-result v2

    .line 17
    const/4 v3, 0x1

    .line 18
    if-eq v2, v3, :cond_2

    .line 19
    .line 20
    if-eq v2, v1, :cond_1

    .line 21
    .line 22
    const/4 v0, 0x3

    .line 23
    if-eq v2, v0, :cond_0

    .line 24
    .line 25
    invoke-static {}, Lubb;->j()Lycb;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    goto :goto_0

    .line 30
    :cond_0
    iget-object p0, p0, Lubb;->e:Lubo;

    .line 31
    .line 32
    invoke-virtual {p0}, Lubo;->c()Lycb;

    .line 33
    .line 34
    .line 35
    move-result-object p0

    .line 36
    goto :goto_0

    .line 37
    :cond_1
    iget-object v1, p0, Lubb;->a:Lucb;

    .line 38
    .line 39
    invoke-virtual {v1}, Lucb;->c()Lycb;

    .line 40
    .line 41
    .line 42
    move-result-object v1

    .line 43
    invoke-virtual {p0, v1}, Lubb;->b(Lycb;)Lycb;

    .line 44
    .line 45
    .line 46
    move-result-object v1

    .line 47
    new-instance v2, Luba;

    .line 48
    .line 49
    const/4 v3, 0x6

    .line 50
    invoke-direct {v2, p0, v0, v3}, Luba;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 51
    .line 52
    .line 53
    iget-object p0, p0, Lubb;->c:Ljava/util/concurrent/Executor;

    .line 54
    .line 55
    invoke-static {v1, v2, p0}, Lwcs;->I(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 56
    .line 57
    .line 58
    move-result-object p0

    .line 59
    goto :goto_0

    .line 60
    :cond_2
    iget-object p0, p0, Lubb;->a:Lucb;

    .line 61
    .line 62
    invoke-virtual {p0}, Lucb;->c()Lycb;

    .line 63
    .line 64
    .line 65
    move-result-object p0

    .line 66
    :goto_0
    return-object p0
.end method

.method public final d()Lycb;
    .locals 5

    .line 1
    iget-object v0, p0, Lubb;->h:Lucg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lucg;->c()Ltxl;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-virtual {v0}, Ltxl;->ordinal()I

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    const/4 v1, 0x1

    .line 12
    if-eq v0, v1, :cond_2

    .line 13
    .line 14
    const/4 v2, 0x2

    .line 15
    if-eq v0, v2, :cond_1

    .line 16
    .line 17
    const/4 v1, 0x3

    .line 18
    if-eq v0, v1, :cond_0

    .line 19
    .line 20
    invoke-static {}, Lubb;->j()Lycb;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    goto :goto_1

    .line 25
    :cond_0
    :try_start_0
    iget-object v0, p0, Lubb;->f:Landroid/net/Uri;

    .line 26
    .line 27
    invoke-direct {p0, v0}, Lubb;->k(Landroid/net/Uri;)V
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 28
    .line 29
    .line 30
    iget-object p0, p0, Lubb;->e:Lubo;

    .line 31
    .line 32
    invoke-virtual {p0}, Lubo;->d()Lycb;

    .line 33
    .line 34
    .line 35
    move-result-object p0

    .line 36
    goto :goto_1

    .line 37
    :catch_0
    move-exception p0

    .line 38
    new-instance v0, Lyco;

    .line 39
    .line 40
    invoke-direct {v0, p0}, Lyco;-><init>(Ljava/lang/Throwable;)V

    .line 41
    .line 42
    .line 43
    goto :goto_0

    .line 44
    :cond_1
    :try_start_1
    iget-object v0, p0, Lubb;->g:Landroid/net/Uri;

    .line 45
    .line 46
    invoke-direct {p0, v0}, Lubb;->k(Landroid/net/Uri;)V
    :try_end_1
    .catch Ljava/io/IOException; {:try_start_1 .. :try_end_1} :catch_1

    .line 47
    .line 48
    .line 49
    iget-object v0, p0, Lubb;->a:Lucb;

    .line 50
    .line 51
    invoke-virtual {v0}, Lucb;->d()Lycb;

    .line 52
    .line 53
    .line 54
    move-result-object v0

    .line 55
    new-instance v2, Luaq;

    .line 56
    .line 57
    const/4 v3, 0x5

    .line 58
    invoke-direct {v2, p0, v3}, Luaq;-><init>(Ljava/lang/Object;I)V

    .line 59
    .line 60
    .line 61
    iget-object p0, p0, Lubb;->c:Ljava/util/concurrent/Executor;

    .line 62
    .line 63
    sget v3, Lwnx;->a:I

    .line 64
    .line 65
    invoke-static {}, Lwmz;->b()Lwnp;

    .line 66
    .line 67
    .line 68
    move-result-object v3

    .line 69
    new-instance v4, Lyaj;

    .line 70
    .line 71
    invoke-direct {v4, v3, v2, v1}, Lyaj;-><init>(Lwnp;Lyah;I)V

    .line 72
    .line 73
    .line 74
    sget v1, Lyab;->c:I

    .line 75
    .line 76
    new-instance v1, Lxzz;

    .line 77
    .line 78
    invoke-direct {v1, v0, v4}, Lxzz;-><init>(Lycb;Lyah;)V

    .line 79
    .line 80
    .line 81
    invoke-static {p0, v1}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 82
    .line 83
    .line 84
    move-result-object p0

    .line 85
    invoke-interface {v0, v1, p0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 86
    .line 87
    .line 88
    move-object p0, v1

    .line 89
    goto :goto_1

    .line 90
    :catch_1
    move-exception p0

    .line 91
    new-instance v0, Lyco;

    .line 92
    .line 93
    invoke-direct {v0, p0}, Lyco;-><init>(Ljava/lang/Throwable;)V

    .line 94
    .line 95
    .line 96
    goto :goto_0

    .line 97
    :cond_2
    :try_start_2
    iget-object v0, p0, Lubb;->f:Landroid/net/Uri;

    .line 98
    .line 99
    invoke-direct {p0, v0}, Lubb;->k(Landroid/net/Uri;)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 100
    .line 101
    .line 102
    :try_start_3
    iget-object v0, p0, Lubb;->g:Landroid/net/Uri;

    .line 103
    .line 104
    invoke-direct {p0, v0}, Lubb;->k(Landroid/net/Uri;)V
    :try_end_3
    .catch Ljava/io/IOException; {:try_start_3 .. :try_end_3} :catch_2

    .line 105
    .line 106
    .line 107
    iget-object p0, p0, Lubb;->a:Lucb;

    .line 108
    .line 109
    invoke-virtual {p0}, Lucb;->d()Lycb;

    .line 110
    .line 111
    .line 112
    move-result-object p0

    .line 113
    goto :goto_1

    .line 114
    :catchall_0
    move-exception v0

    .line 115
    :try_start_4
    iget-object v1, p0, Lubb;->g:Landroid/net/Uri;

    .line 116
    .line 117
    invoke-direct {p0, v1}, Lubb;->k(Landroid/net/Uri;)V

    .line 118
    .line 119
    .line 120
    throw v0
    :try_end_4
    .catch Ljava/io/IOException; {:try_start_4 .. :try_end_4} :catch_2

    .line 121
    :catch_2
    move-exception p0

    .line 122
    new-instance v0, Lyco;

    .line 123
    .line 124
    invoke-direct {v0, p0}, Lyco;-><init>(Ljava/lang/Throwable;)V

    .line 125
    .line 126
    .line 127
    :goto_0
    move-object p0, v0

    .line 128
    :goto_1
    return-object p0
.end method

.method public final e(Ltya;)Lycb;
    .locals 4

    .line 1
    iget-object v0, p0, Lubb;->h:Lucg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lucg;->c()Ltxl;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-virtual {v0}, Ltxl;->ordinal()I

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    const/4 v1, 0x1

    .line 12
    if-eq v0, v1, :cond_2

    .line 13
    .line 14
    const/4 v2, 0x2

    .line 15
    if-eq v0, v2, :cond_1

    .line 16
    .line 17
    const/4 v1, 0x3

    .line 18
    if-eq v0, v1, :cond_0

    .line 19
    .line 20
    invoke-static {}, Lubb;->j()Lycb;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    goto :goto_0

    .line 25
    :cond_0
    iget-object p0, p0, Lubb;->e:Lubo;

    .line 26
    .line 27
    invoke-virtual {p0, p1}, Lubo;->e(Ltya;)Lycb;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    goto :goto_0

    .line 32
    :cond_1
    iget-object v0, p0, Lubb;->a:Lucb;

    .line 33
    .line 34
    invoke-virtual {v0, p1}, Lucb;->e(Ltya;)Lycb;

    .line 35
    .line 36
    .line 37
    move-result-object v0

    .line 38
    invoke-virtual {p0, v0}, Lubb;->b(Lycb;)Lycb;

    .line 39
    .line 40
    .line 41
    move-result-object v0

    .line 42
    new-instance v2, Luba;

    .line 43
    .line 44
    const/4 v3, 0x0

    .line 45
    invoke-direct {v2, p0, p1, v1, v3}, Luba;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 46
    .line 47
    .line 48
    iget-object p0, p0, Lubb;->c:Ljava/util/concurrent/Executor;

    .line 49
    .line 50
    sget p1, Lwnx;->a:I

    .line 51
    .line 52
    invoke-static {}, Lwmz;->b()Lwnp;

    .line 53
    .line 54
    .line 55
    move-result-object p1

    .line 56
    new-instance v3, Lyaj;

    .line 57
    .line 58
    invoke-direct {v3, p1, v2, v1}, Lyaj;-><init>(Lwnp;Lyah;I)V

    .line 59
    .line 60
    .line 61
    new-instance p1, Lxzz;

    .line 62
    .line 63
    invoke-direct {p1, v0, v3}, Lxzz;-><init>(Lycb;Lyah;)V

    .line 64
    .line 65
    .line 66
    invoke-static {p0, p1}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 67
    .line 68
    .line 69
    move-result-object p0

    .line 70
    invoke-interface {v0, p1, p0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 71
    .line 72
    .line 73
    move-object p0, p1

    .line 74
    goto :goto_0

    .line 75
    :cond_2
    iget-object p0, p0, Lubb;->a:Lucb;

    .line 76
    .line 77
    invoke-virtual {p0, p1}, Lucb;->e(Ltya;)Lycb;

    .line 78
    .line 79
    .line 80
    move-result-object p0

    .line 81
    :goto_0
    return-object p0
.end method

.method public final f(Lxaf;)Lycb;
    .locals 4

    .line 1
    iget-object v0, p0, Lubb;->h:Lucg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lucg;->c()Ltxl;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-virtual {v0}, Ltxl;->ordinal()I

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    const/4 v1, 0x1

    .line 12
    if-eq v0, v1, :cond_2

    .line 13
    .line 14
    const/4 v2, 0x2

    .line 15
    if-eq v0, v2, :cond_1

    .line 16
    .line 17
    const/4 v1, 0x3

    .line 18
    if-eq v0, v1, :cond_0

    .line 19
    .line 20
    invoke-static {}, Lubb;->j()Lycb;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    goto :goto_0

    .line 25
    :cond_0
    iget-object p0, p0, Lubb;->e:Lubo;

    .line 26
    .line 27
    invoke-virtual {p0, p1}, Lubo;->f(Lxaf;)Lycb;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    goto :goto_0

    .line 32
    :cond_1
    iget-object v0, p0, Lubb;->a:Lucb;

    .line 33
    .line 34
    invoke-virtual {v0, p1}, Lucb;->f(Lxaf;)Lycb;

    .line 35
    .line 36
    .line 37
    move-result-object v0

    .line 38
    invoke-virtual {p0, v0}, Lubb;->b(Lycb;)Lycb;

    .line 39
    .line 40
    .line 41
    move-result-object v0

    .line 42
    new-instance v3, Luba;

    .line 43
    .line 44
    invoke-direct {v3, p0, p1, v2}, Luba;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 45
    .line 46
    .line 47
    iget-object p0, p0, Lubb;->c:Ljava/util/concurrent/Executor;

    .line 48
    .line 49
    sget p1, Lwnx;->a:I

    .line 50
    .line 51
    invoke-static {}, Lwmz;->b()Lwnp;

    .line 52
    .line 53
    .line 54
    move-result-object p1

    .line 55
    new-instance v2, Lyaj;

    .line 56
    .line 57
    invoke-direct {v2, p1, v3, v1}, Lyaj;-><init>(Lwnp;Lyah;I)V

    .line 58
    .line 59
    .line 60
    sget p1, Lyab;->c:I

    .line 61
    .line 62
    new-instance p1, Lxzz;

    .line 63
    .line 64
    invoke-direct {p1, v0, v2}, Lxzz;-><init>(Lycb;Lyah;)V

    .line 65
    .line 66
    .line 67
    invoke-static {p0, p1}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 68
    .line 69
    .line 70
    move-result-object p0

    .line 71
    invoke-interface {v0, p1, p0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 72
    .line 73
    .line 74
    move-object p0, p1

    .line 75
    goto :goto_0

    .line 76
    :cond_2
    iget-object p0, p0, Lubb;->a:Lucb;

    .line 77
    .line 78
    invoke-virtual {p0, p1}, Lucb;->f(Lxaf;)Lycb;

    .line 79
    .line 80
    .line 81
    move-result-object p0

    .line 82
    :goto_0
    return-object p0
.end method

.method public final g(Ltya;)Lycb;
    .locals 4

    .line 1
    iget-object v0, p0, Lubb;->h:Lucg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lucg;->c()Ltxl;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-virtual {v0}, Ltxl;->ordinal()I

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    const/4 v1, 0x1

    .line 12
    if-eq v0, v1, :cond_2

    .line 13
    .line 14
    const/4 v1, 0x2

    .line 15
    if-eq v0, v1, :cond_1

    .line 16
    .line 17
    const/4 v1, 0x3

    .line 18
    if-eq v0, v1, :cond_0

    .line 19
    .line 20
    invoke-static {}, Lubb;->j()Lycb;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    goto :goto_0

    .line 25
    :cond_0
    iget-object p0, p0, Lubb;->e:Lubo;

    .line 26
    .line 27
    invoke-virtual {p0, p1}, Lubo;->g(Ltya;)Lycb;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    goto :goto_0

    .line 32
    :cond_1
    iget-object v0, p0, Lubb;->a:Lucb;

    .line 33
    .line 34
    invoke-virtual {v0, p1}, Lucb;->g(Ltya;)Lycb;

    .line 35
    .line 36
    .line 37
    move-result-object v0

    .line 38
    invoke-virtual {p0, v0}, Lubb;->b(Lycb;)Lycb;

    .line 39
    .line 40
    .line 41
    move-result-object v0

    .line 42
    new-instance v1, Luba;

    .line 43
    .line 44
    const/4 v2, 0x4

    .line 45
    const/4 v3, 0x0

    .line 46
    invoke-direct {v1, p0, p1, v2, v3}, Luba;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 47
    .line 48
    .line 49
    iget-object p0, p0, Lubb;->c:Ljava/util/concurrent/Executor;

    .line 50
    .line 51
    invoke-static {v0, v1, p0}, Lwcs;->I(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 52
    .line 53
    .line 54
    move-result-object p0

    .line 55
    goto :goto_0

    .line 56
    :cond_2
    iget-object p0, p0, Lubb;->a:Lucb;

    .line 57
    .line 58
    invoke-virtual {p0, p1}, Lucb;->g(Ltya;)Lycb;

    .line 59
    .line 60
    .line 61
    move-result-object p0

    .line 62
    :goto_0
    return-object p0
.end method

.method public final h(Ltya;Ltyb;)Lycb;
    .locals 4

    .line 1
    iget-object v0, p0, Lubb;->h:Lucg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lucg;->c()Ltxl;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-virtual {v0}, Ltxl;->ordinal()I

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    const/4 v1, 0x1

    .line 12
    if-eq v0, v1, :cond_2

    .line 13
    .line 14
    const/4 v2, 0x2

    .line 15
    if-eq v0, v2, :cond_1

    .line 16
    .line 17
    const/4 v1, 0x3

    .line 18
    if-eq v0, v1, :cond_0

    .line 19
    .line 20
    invoke-static {}, Lubb;->j()Lycb;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    goto :goto_0

    .line 25
    :cond_0
    iget-object p0, p0, Lubb;->e:Lubo;

    .line 26
    .line 27
    invoke-virtual {p0, p1, p2}, Lubo;->h(Ltya;Ltyb;)Lycb;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    goto :goto_0

    .line 32
    :cond_1
    iget-object v0, p0, Lubb;->a:Lucb;

    .line 33
    .line 34
    invoke-virtual {v0, p1, p2}, Lucb;->h(Ltya;Ltyb;)Lycb;

    .line 35
    .line 36
    .line 37
    move-result-object v0

    .line 38
    invoke-virtual {p0, v0}, Lubb;->b(Lycb;)Lycb;

    .line 39
    .line 40
    .line 41
    move-result-object v0

    .line 42
    new-instance v2, Luaw;

    .line 43
    .line 44
    const/4 v3, 0x5

    .line 45
    invoke-direct {v2, p0, p1, p2, v3}, Luaw;-><init>(Lubb;Ltya;Ltyb;I)V

    .line 46
    .line 47
    .line 48
    iget-object p0, p0, Lubb;->c:Ljava/util/concurrent/Executor;

    .line 49
    .line 50
    sget p1, Lwnx;->a:I

    .line 51
    .line 52
    invoke-static {}, Lwmz;->b()Lwnp;

    .line 53
    .line 54
    .line 55
    move-result-object p1

    .line 56
    new-instance p2, Lyaj;

    .line 57
    .line 58
    invoke-direct {p2, p1, v2, v1}, Lyaj;-><init>(Lwnp;Lyah;I)V

    .line 59
    .line 60
    .line 61
    sget p1, Lyab;->c:I

    .line 62
    .line 63
    new-instance p1, Lxzz;

    .line 64
    .line 65
    invoke-direct {p1, v0, p2}, Lxzz;-><init>(Lycb;Lyah;)V

    .line 66
    .line 67
    .line 68
    invoke-static {p0, p1}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 69
    .line 70
    .line 71
    move-result-object p0

    .line 72
    invoke-interface {v0, p1, p0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 73
    .line 74
    .line 75
    move-object p0, p1

    .line 76
    goto :goto_0

    .line 77
    :cond_2
    iget-object p0, p0, Lubb;->a:Lucb;

    .line 78
    .line 79
    invoke-virtual {p0, p1, p2}, Lucb;->h(Ltya;Ltyb;)Lycb;

    .line 80
    .line 81
    .line 82
    move-result-object p0

    .line 83
    :goto_0
    return-object p0
.end method

.method public final i(Ludg;Ludg;)Lycb;
    .locals 0

    .line 1
    iget-object p0, p0, Lubb;->d:Ltxg;

    .line 2
    .line 3
    invoke-interface {p0}, Ltxg;->r()V

    .line 4
    .line 5
    .line 6
    invoke-static {}, Lucy;->i()Z

    .line 7
    .line 8
    .line 9
    move-result p0

    .line 10
    if-eqz p0, :cond_0

    .line 11
    .line 12
    invoke-virtual {p1, p2}, Ludg;->equals(Ljava/lang/Object;)Z

    .line 13
    .line 14
    .line 15
    :cond_0
    iget-boolean p0, p1, Ludg;->a:Z

    .line 16
    .line 17
    if-eqz p0, :cond_1

    .line 18
    .line 19
    invoke-virtual {p1}, Ludg;->a()Ljava/lang/Object;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    goto :goto_0

    .line 28
    :cond_1
    invoke-virtual {p1}, Ludg;->b()Ljava/lang/Object;

    .line 29
    .line 30
    .line 31
    move-result-object p0

    .line 32
    check-cast p0, Ljava/lang/Throwable;

    .line 33
    .line 34
    invoke-static {p0}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 35
    .line 36
    .line 37
    move-result-object p0

    .line 38
    :goto_0
    return-object p0
.end method
