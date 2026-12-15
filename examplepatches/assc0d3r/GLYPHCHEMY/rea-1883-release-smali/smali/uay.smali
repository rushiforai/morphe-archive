.class public final Luay;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Luau;


# instance fields
.field public final a:Lubm;

.field public final b:Ljava/util/concurrent/Executor;

.field private final c:Lubz;

.field private final d:Lubm;

.field private final e:Landroid/net/Uri;

.field private final f:Landroid/net/Uri;

.field private final g:Ltxg;

.field private final h:Lucg;

.field private final i:Lysr;


# direct methods
.method public constructor <init>(Lubz;Lubm;Lubm;Landroid/net/Uri;Landroid/net/Uri;Lucg;Lysr;Ljava/util/concurrent/Executor;Ltxg;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Luay;->c:Lubz;

    .line 5
    .line 6
    iput-object p3, p0, Luay;->d:Lubm;

    .line 7
    .line 8
    iput-object p2, p0, Luay;->a:Lubm;

    .line 9
    .line 10
    iput-object p4, p0, Luay;->e:Landroid/net/Uri;

    .line 11
    .line 12
    iput-object p5, p0, Luay;->f:Landroid/net/Uri;

    .line 13
    .line 14
    iput-object p6, p0, Luay;->h:Lucg;

    .line 15
    .line 16
    iput-object p7, p0, Luay;->i:Lysr;

    .line 17
    .line 18
    iput-object p8, p0, Luay;->b:Ljava/util/concurrent/Executor;

    .line 19
    .line 20
    iput-object p9, p0, Luay;->g:Ltxg;

    .line 21
    .line 22
    return-void
.end method

.method private static q()Lycb;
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

.method private final r(Landroid/net/Uri;)V
    .locals 1

    .line 1
    iget-object p0, p0, Luay;->i:Lysr;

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
.method public final a(Ltxq;)Lycb;
    .locals 3

    .line 1
    iget-object v0, p0, Luay;->h:Lucg;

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
    invoke-static {}, Luay;->q()Lycb;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    goto :goto_0

    .line 25
    :cond_0
    iget-object p0, p0, Luay;->d:Lubm;

    .line 26
    .line 27
    invoke-virtual {p0, p1}, Lubm;->a(Ltxq;)Lycb;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    goto :goto_0

    .line 32
    :cond_1
    iget-object v0, p0, Luay;->c:Lubz;

    .line 33
    .line 34
    invoke-virtual {v0, p1}, Lubz;->a(Ltxq;)Lycb;

    .line 35
    .line 36
    .line 37
    move-result-object v0

    .line 38
    invoke-virtual {p0, v0}, Luay;->n(Lycb;)Lycb;

    .line 39
    .line 40
    .line 41
    move-result-object v0

    .line 42
    new-instance v1, Luav;

    .line 43
    .line 44
    const/16 v2, 0x11

    .line 45
    .line 46
    invoke-direct {v1, p0, p1, v2}, Luav;-><init>(Luay;Laaxe;I)V

    .line 47
    .line 48
    .line 49
    iget-object p0, p0, Luay;->b:Ljava/util/concurrent/Executor;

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
    iget-object p0, p0, Luay;->c:Lubz;

    .line 57
    .line 58
    invoke-virtual {p0, p1}, Lubz;->a(Ltxq;)Lycb;

    .line 59
    .line 60
    .line 61
    move-result-object p0

    .line 62
    :goto_0
    return-object p0
.end method

.method public final b()Lycb;
    .locals 5

    .line 1
    iget-object v0, p0, Luay;->h:Lucg;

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
    invoke-static {}, Luay;->q()Lycb;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    goto :goto_0

    .line 25
    :cond_0
    iget-object p0, p0, Luay;->d:Lubm;

    .line 26
    .line 27
    invoke-virtual {p0}, Lubm;->b()Lycb;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    goto :goto_0

    .line 32
    :cond_1
    iget-object v0, p0, Luay;->c:Lubz;

    .line 33
    .line 34
    invoke-virtual {v0}, Lubz;->b()Lycb;

    .line 35
    .line 36
    .line 37
    move-result-object v0

    .line 38
    invoke-virtual {p0, v0}, Luay;->n(Lycb;)Lycb;

    .line 39
    .line 40
    .line 41
    move-result-object v0

    .line 42
    new-instance v3, Luaq;

    .line 43
    .line 44
    invoke-direct {v3, p0, v2}, Luaq;-><init>(Ljava/lang/Object;I)V

    .line 45
    .line 46
    .line 47
    iget-object p0, p0, Luay;->b:Ljava/util/concurrent/Executor;

    .line 48
    .line 49
    sget v2, Lwnx;->a:I

    .line 50
    .line 51
    invoke-static {}, Lwmz;->b()Lwnp;

    .line 52
    .line 53
    .line 54
    move-result-object v2

    .line 55
    new-instance v4, Lyaj;

    .line 56
    .line 57
    invoke-direct {v4, v2, v3, v1}, Lyaj;-><init>(Lwnp;Lyah;I)V

    .line 58
    .line 59
    .line 60
    sget v1, Lyab;->c:I

    .line 61
    .line 62
    new-instance v1, Lxzz;

    .line 63
    .line 64
    invoke-direct {v1, v0, v4}, Lxzz;-><init>(Lycb;Lyah;)V

    .line 65
    .line 66
    .line 67
    invoke-static {p0, v1}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 68
    .line 69
    .line 70
    move-result-object p0

    .line 71
    invoke-interface {v0, v1, p0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 72
    .line 73
    .line 74
    move-object p0, v1

    .line 75
    goto :goto_0

    .line 76
    :cond_2
    iget-object p0, p0, Luay;->c:Lubz;

    .line 77
    .line 78
    invoke-virtual {p0}, Lubz;->b()Lycb;

    .line 79
    .line 80
    .line 81
    move-result-object p0

    .line 82
    :goto_0
    return-object p0
.end method

.method public final c()Lycb;
    .locals 5

    .line 1
    new-instance v0, Luax;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-direct {v0, v1}, Luax;-><init>(I)V

    .line 5
    .line 6
    .line 7
    iget-object v1, p0, Luay;->h:Lucg;

    .line 8
    .line 9
    invoke-virtual {v1}, Lucg;->c()Ltxl;

    .line 10
    .line 11
    .line 12
    move-result-object v1

    .line 13
    invoke-virtual {v1}, Ltxl;->ordinal()I

    .line 14
    .line 15
    .line 16
    move-result v1

    .line 17
    const/4 v2, 0x1

    .line 18
    if-eq v1, v2, :cond_2

    .line 19
    .line 20
    const/4 v3, 0x2

    .line 21
    if-eq v1, v3, :cond_1

    .line 22
    .line 23
    const/4 v0, 0x3

    .line 24
    if-eq v1, v0, :cond_0

    .line 25
    .line 26
    invoke-static {}, Luay;->q()Lycb;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    goto :goto_0

    .line 31
    :cond_0
    iget-object p0, p0, Luay;->d:Lubm;

    .line 32
    .line 33
    invoke-virtual {p0}, Lubm;->c()Lycb;

    .line 34
    .line 35
    .line 36
    move-result-object p0

    .line 37
    goto :goto_0

    .line 38
    :cond_1
    iget-object v1, p0, Luay;->c:Lubz;

    .line 39
    .line 40
    invoke-virtual {v1}, Lubz;->c()Lycb;

    .line 41
    .line 42
    .line 43
    move-result-object v1

    .line 44
    invoke-virtual {p0, v1}, Luay;->n(Lycb;)Lycb;

    .line 45
    .line 46
    .line 47
    move-result-object v1

    .line 48
    new-instance v4, Luav;

    .line 49
    .line 50
    invoke-direct {v4, p0, v0, v3}, Luav;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 51
    .line 52
    .line 53
    iget-object p0, p0, Luay;->b:Ljava/util/concurrent/Executor;

    .line 54
    .line 55
    sget v0, Lwnx;->a:I

    .line 56
    .line 57
    invoke-static {}, Lwmz;->b()Lwnp;

    .line 58
    .line 59
    .line 60
    move-result-object v0

    .line 61
    new-instance v3, Lyaj;

    .line 62
    .line 63
    invoke-direct {v3, v0, v4, v2}, Lyaj;-><init>(Lwnp;Lyah;I)V

    .line 64
    .line 65
    .line 66
    new-instance v0, Lxzz;

    .line 67
    .line 68
    invoke-direct {v0, v1, v3}, Lxzz;-><init>(Lycb;Lyah;)V

    .line 69
    .line 70
    .line 71
    invoke-static {p0, v0}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 72
    .line 73
    .line 74
    move-result-object p0

    .line 75
    invoke-interface {v1, v0, p0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 76
    .line 77
    .line 78
    move-object p0, v0

    .line 79
    goto :goto_0

    .line 80
    :cond_2
    iget-object p0, p0, Luay;->c:Lubz;

    .line 81
    .line 82
    invoke-virtual {p0}, Lubz;->c()Lycb;

    .line 83
    .line 84
    .line 85
    move-result-object p0

    .line 86
    :goto_0
    return-object p0
.end method

.method public final d()Lycb;
    .locals 4

    .line 1
    new-instance v0, Luax;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    invoke-direct {v0, v1}, Luax;-><init>(I)V

    .line 5
    .line 6
    .line 7
    iget-object v2, p0, Luay;->h:Lucg;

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
    if-eq v2, v1, :cond_2

    .line 18
    .line 19
    const/4 v1, 0x2

    .line 20
    if-eq v2, v1, :cond_1

    .line 21
    .line 22
    const/4 v0, 0x3

    .line 23
    if-eq v2, v0, :cond_0

    .line 24
    .line 25
    invoke-static {}, Luay;->q()Lycb;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    goto :goto_0

    .line 30
    :cond_0
    iget-object p0, p0, Luay;->d:Lubm;

    .line 31
    .line 32
    invoke-virtual {p0}, Lubm;->d()Lycb;

    .line 33
    .line 34
    .line 35
    move-result-object p0

    .line 36
    goto :goto_0

    .line 37
    :cond_1
    iget-object v1, p0, Luay;->c:Lubz;

    .line 38
    .line 39
    invoke-virtual {v1}, Lubz;->d()Lycb;

    .line 40
    .line 41
    .line 42
    move-result-object v1

    .line 43
    invoke-virtual {p0, v1}, Luay;->n(Lycb;)Lycb;

    .line 44
    .line 45
    .line 46
    move-result-object v1

    .line 47
    new-instance v2, Luav;

    .line 48
    .line 49
    const/16 v3, 0xd

    .line 50
    .line 51
    invoke-direct {v2, p0, v0, v3}, Luav;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 52
    .line 53
    .line 54
    iget-object p0, p0, Luay;->b:Ljava/util/concurrent/Executor;

    .line 55
    .line 56
    invoke-static {v1, v2, p0}, Lwcs;->I(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 57
    .line 58
    .line 59
    move-result-object p0

    .line 60
    goto :goto_0

    .line 61
    :cond_2
    iget-object p0, p0, Luay;->c:Lubz;

    .line 62
    .line 63
    invoke-virtual {p0}, Lubz;->d()Lycb;

    .line 64
    .line 65
    .line 66
    move-result-object p0

    .line 67
    :goto_0
    return-object p0
.end method

.method public final e()Lycb;
    .locals 3

    .line 1
    iget-object v0, p0, Luay;->h:Lucg;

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
    invoke-static {}, Luay;->q()Lycb;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    goto :goto_0

    .line 25
    :cond_0
    iget-object p0, p0, Luay;->d:Lubm;

    .line 26
    .line 27
    invoke-virtual {p0}, Lubm;->e()Lycb;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    goto :goto_0

    .line 32
    :cond_1
    iget-object v0, p0, Luay;->c:Lubz;

    .line 33
    .line 34
    invoke-virtual {v0}, Lubz;->e()Lycb;

    .line 35
    .line 36
    .line 37
    move-result-object v0

    .line 38
    invoke-virtual {p0, v0}, Luay;->n(Lycb;)Lycb;

    .line 39
    .line 40
    .line 41
    move-result-object v0

    .line 42
    new-instance v1, Luaq;

    .line 43
    .line 44
    const/4 v2, 0x4

    .line 45
    invoke-direct {v1, p0, v2}, Luaq;-><init>(Ljava/lang/Object;I)V

    .line 46
    .line 47
    .line 48
    iget-object p0, p0, Luay;->b:Ljava/util/concurrent/Executor;

    .line 49
    .line 50
    invoke-static {v0, v1, p0}, Lwcs;->I(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 51
    .line 52
    .line 53
    move-result-object p0

    .line 54
    goto :goto_0

    .line 55
    :cond_2
    iget-object p0, p0, Luay;->c:Lubz;

    .line 56
    .line 57
    invoke-virtual {p0}, Lubz;->e()Lycb;

    .line 58
    .line 59
    .line 60
    move-result-object p0

    .line 61
    :goto_0
    return-object p0
.end method

.method public final f()Lycb;
    .locals 2

    .line 1
    iget-object v0, p0, Luay;->h:Lucg;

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
    invoke-static {}, Luay;->q()Lycb;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    goto :goto_1

    .line 25
    :cond_0
    :try_start_0
    iget-object v0, p0, Luay;->e:Landroid/net/Uri;

    .line 26
    .line 27
    invoke-direct {p0, v0}, Luay;->r(Landroid/net/Uri;)V

    .line 28
    .line 29
    .line 30
    sget-object p0, Lybx;->a:Lycb;
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 31
    .line 32
    goto :goto_1

    .line 33
    :catch_0
    move-exception p0

    .line 34
    new-instance v0, Lyco;

    .line 35
    .line 36
    invoke-direct {v0, p0}, Lyco;-><init>(Ljava/lang/Throwable;)V

    .line 37
    .line 38
    .line 39
    goto :goto_0

    .line 40
    :cond_1
    :try_start_1
    iget-object v0, p0, Luay;->f:Landroid/net/Uri;

    .line 41
    .line 42
    invoke-direct {p0, v0}, Luay;->r(Landroid/net/Uri;)V

    .line 43
    .line 44
    .line 45
    sget-object p0, Lybx;->a:Lycb;
    :try_end_1
    .catch Ljava/io/IOException; {:try_start_1 .. :try_end_1} :catch_1

    .line 46
    .line 47
    goto :goto_1

    .line 48
    :catch_1
    move-exception p0

    .line 49
    new-instance v0, Lyco;

    .line 50
    .line 51
    invoke-direct {v0, p0}, Lyco;-><init>(Ljava/lang/Throwable;)V

    .line 52
    .line 53
    .line 54
    goto :goto_0

    .line 55
    :cond_2
    :try_start_2
    iget-object v0, p0, Luay;->e:Landroid/net/Uri;

    .line 56
    .line 57
    invoke-direct {p0, v0}, Luay;->r(Landroid/net/Uri;)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 58
    .line 59
    .line 60
    :try_start_3
    iget-object v0, p0, Luay;->f:Landroid/net/Uri;

    .line 61
    .line 62
    invoke-direct {p0, v0}, Luay;->r(Landroid/net/Uri;)V

    .line 63
    .line 64
    .line 65
    sget-object p0, Lybx;->a:Lycb;

    .line 66
    .line 67
    goto :goto_1

    .line 68
    :catchall_0
    move-exception v0

    .line 69
    iget-object v1, p0, Luay;->f:Landroid/net/Uri;

    .line 70
    .line 71
    invoke-direct {p0, v1}, Luay;->r(Landroid/net/Uri;)V

    .line 72
    .line 73
    .line 74
    throw v0
    :try_end_3
    .catch Ljava/io/IOException; {:try_start_3 .. :try_end_3} :catch_2

    .line 75
    :catch_2
    move-exception p0

    .line 76
    new-instance v0, Lyco;

    .line 77
    .line 78
    invoke-direct {v0, p0}, Lyco;-><init>(Ljava/lang/Throwable;)V

    .line 79
    .line 80
    .line 81
    :goto_0
    move-object p0, v0

    .line 82
    :goto_1
    return-object p0
.end method

.method public final g(Ltxx;)Lycb;
    .locals 4

    .line 1
    iget-object v0, p0, Luay;->h:Lucg;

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
    invoke-static {}, Luay;->q()Lycb;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    goto :goto_0

    .line 25
    :cond_0
    iget-object p0, p0, Luay;->d:Lubm;

    .line 26
    .line 27
    invoke-virtual {p0, p1}, Lubm;->g(Ltxx;)Lycb;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    goto :goto_0

    .line 32
    :cond_1
    iget-object v0, p0, Luay;->c:Lubz;

    .line 33
    .line 34
    invoke-virtual {v0, p1}, Lubz;->g(Ltxx;)Lycb;

    .line 35
    .line 36
    .line 37
    move-result-object v0

    .line 38
    invoke-virtual {p0, v0}, Luay;->n(Lycb;)Lycb;

    .line 39
    .line 40
    .line 41
    move-result-object v0

    .line 42
    new-instance v2, Luav;

    .line 43
    .line 44
    const/16 v3, 0x10

    .line 45
    .line 46
    invoke-direct {v2, p0, p1, v3}, Luav;-><init>(Luay;Laaxe;I)V

    .line 47
    .line 48
    .line 49
    iget-object p0, p0, Luay;->b:Ljava/util/concurrent/Executor;

    .line 50
    .line 51
    sget p1, Lwnx;->a:I

    .line 52
    .line 53
    invoke-static {}, Lwmz;->b()Lwnp;

    .line 54
    .line 55
    .line 56
    move-result-object p1

    .line 57
    new-instance v3, Lyaj;

    .line 58
    .line 59
    invoke-direct {v3, p1, v2, v1}, Lyaj;-><init>(Lwnp;Lyah;I)V

    .line 60
    .line 61
    .line 62
    sget p1, Lyab;->c:I

    .line 63
    .line 64
    new-instance p1, Lxzz;

    .line 65
    .line 66
    invoke-direct {p1, v0, v3}, Lxzz;-><init>(Lycb;Lyah;)V

    .line 67
    .line 68
    .line 69
    invoke-static {p0, p1}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 70
    .line 71
    .line 72
    move-result-object p0

    .line 73
    invoke-interface {v0, p1, p0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 74
    .line 75
    .line 76
    move-object p0, p1

    .line 77
    goto :goto_0

    .line 78
    :cond_2
    iget-object p0, p0, Luay;->c:Lubz;

    .line 79
    .line 80
    invoke-virtual {p0, p1}, Lubz;->g(Ltxx;)Lycb;

    .line 81
    .line 82
    .line 83
    move-result-object p0

    .line 84
    :goto_0
    return-object p0
.end method

.method public final h(Ltxx;)Lycb;
    .locals 3

    .line 1
    iget-object v0, p0, Luay;->h:Lucg;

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
    invoke-static {}, Luay;->q()Lycb;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    goto :goto_0

    .line 25
    :cond_0
    iget-object p0, p0, Luay;->d:Lubm;

    .line 26
    .line 27
    invoke-virtual {p0, p1}, Lubm;->h(Ltxx;)Lycb;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    goto :goto_0

    .line 32
    :cond_1
    iget-object v0, p0, Luay;->c:Lubz;

    .line 33
    .line 34
    invoke-virtual {v0, p1}, Lubz;->h(Ltxx;)Lycb;

    .line 35
    .line 36
    .line 37
    move-result-object v0

    .line 38
    invoke-virtual {p0, v0}, Luay;->n(Lycb;)Lycb;

    .line 39
    .line 40
    .line 41
    move-result-object v0

    .line 42
    new-instance v1, Luav;

    .line 43
    .line 44
    const/16 v2, 0xb

    .line 45
    .line 46
    invoke-direct {v1, p0, p1, v2}, Luav;-><init>(Luay;Laaxe;I)V

    .line 47
    .line 48
    .line 49
    iget-object p0, p0, Luay;->b:Ljava/util/concurrent/Executor;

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
    iget-object p0, p0, Luay;->c:Lubz;

    .line 57
    .line 58
    invoke-virtual {p0, p1}, Lubz;->h(Ltxx;)Lycb;

    .line 59
    .line 60
    .line 61
    move-result-object p0

    .line 62
    :goto_0
    return-object p0
.end method

.method public final i(Ltxx;)Lycb;
    .locals 4

    .line 1
    iget-object v0, p0, Luay;->h:Lucg;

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
    invoke-static {}, Luay;->q()Lycb;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    goto :goto_0

    .line 25
    :cond_0
    iget-object p0, p0, Luay;->d:Lubm;

    .line 26
    .line 27
    invoke-virtual {p0, p1}, Lubm;->i(Ltxx;)Lycb;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    goto :goto_0

    .line 32
    :cond_1
    iget-object v0, p0, Luay;->c:Lubz;

    .line 33
    .line 34
    invoke-virtual {v0, p1}, Lubz;->i(Ltxx;)Lycb;

    .line 35
    .line 36
    .line 37
    move-result-object v0

    .line 38
    invoke-virtual {p0, v0}, Luay;->n(Lycb;)Lycb;

    .line 39
    .line 40
    .line 41
    move-result-object v0

    .line 42
    new-instance v2, Luav;

    .line 43
    .line 44
    const/16 v3, 0xa

    .line 45
    .line 46
    invoke-direct {v2, p0, p1, v3}, Luav;-><init>(Luay;Laaxe;I)V

    .line 47
    .line 48
    .line 49
    iget-object p0, p0, Luay;->b:Ljava/util/concurrent/Executor;

    .line 50
    .line 51
    sget p1, Lwnx;->a:I

    .line 52
    .line 53
    invoke-static {}, Lwmz;->b()Lwnp;

    .line 54
    .line 55
    .line 56
    move-result-object p1

    .line 57
    new-instance v3, Lyaj;

    .line 58
    .line 59
    invoke-direct {v3, p1, v2, v1}, Lyaj;-><init>(Lwnp;Lyah;I)V

    .line 60
    .line 61
    .line 62
    sget p1, Lyab;->c:I

    .line 63
    .line 64
    new-instance p1, Lxzz;

    .line 65
    .line 66
    invoke-direct {p1, v0, v3}, Lxzz;-><init>(Lycb;Lyah;)V

    .line 67
    .line 68
    .line 69
    invoke-static {p0, p1}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 70
    .line 71
    .line 72
    move-result-object p0

    .line 73
    invoke-interface {v0, p1, p0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 74
    .line 75
    .line 76
    move-object p0, p1

    .line 77
    goto :goto_0

    .line 78
    :cond_2
    iget-object p0, p0, Luay;->c:Lubz;

    .line 79
    .line 80
    invoke-virtual {p0, p1}, Lubz;->i(Ltxx;)Lycb;

    .line 81
    .line 82
    .line 83
    move-result-object p0

    .line 84
    :goto_0
    return-object p0
.end method

.method public final j(Ljava/util/List;)Lycb;
    .locals 3

    .line 1
    iget-object v0, p0, Luay;->h:Lucg;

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
    invoke-static {}, Luay;->q()Lycb;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    goto :goto_0

    .line 25
    :cond_0
    iget-object p0, p0, Luay;->d:Lubm;

    .line 26
    .line 27
    invoke-virtual {p0, p1}, Lubm;->j(Ljava/util/List;)Lycb;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    goto :goto_0

    .line 32
    :cond_1
    iget-object v0, p0, Luay;->c:Lubz;

    .line 33
    .line 34
    invoke-virtual {v0, p1}, Lubz;->j(Ljava/util/List;)Lycb;

    .line 35
    .line 36
    .line 37
    move-result-object v0

    .line 38
    invoke-virtual {p0, v0}, Luay;->n(Lycb;)Lycb;

    .line 39
    .line 40
    .line 41
    move-result-object v0

    .line 42
    new-instance v1, Luav;

    .line 43
    .line 44
    const/16 v2, 0xe

    .line 45
    .line 46
    invoke-direct {v1, p0, p1, v2}, Luav;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 47
    .line 48
    .line 49
    iget-object p0, p0, Luay;->b:Ljava/util/concurrent/Executor;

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
    iget-object p0, p0, Luay;->c:Lubz;

    .line 57
    .line 58
    invoke-virtual {p0, p1}, Lubz;->j(Ljava/util/List;)Lycb;

    .line 59
    .line 60
    .line 61
    move-result-object p0

    .line 62
    :goto_0
    return-object p0
.end method

.method public final k()Lycb;
    .locals 3

    .line 1
    iget-object v0, p0, Luay;->h:Lucg;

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
    const/4 v2, 0x3

    .line 16
    if-eq v0, v1, :cond_1

    .line 17
    .line 18
    if-eq v0, v2, :cond_0

    .line 19
    .line 20
    invoke-static {}, Luay;->q()Lycb;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    goto :goto_0

    .line 25
    :cond_0
    iget-object p0, p0, Luay;->d:Lubm;

    .line 26
    .line 27
    invoke-virtual {p0}, Lubm;->k()Lycb;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    goto :goto_0

    .line 32
    :cond_1
    iget-object v0, p0, Luay;->c:Lubz;

    .line 33
    .line 34
    invoke-virtual {v0}, Lubz;->k()Lycb;

    .line 35
    .line 36
    .line 37
    move-result-object v0

    .line 38
    invoke-virtual {p0, v0}, Luay;->n(Lycb;)Lycb;

    .line 39
    .line 40
    .line 41
    move-result-object v0

    .line 42
    new-instance v1, Luaq;

    .line 43
    .line 44
    invoke-direct {v1, p0, v2}, Luaq;-><init>(Ljava/lang/Object;I)V

    .line 45
    .line 46
    .line 47
    iget-object p0, p0, Luay;->b:Ljava/util/concurrent/Executor;

    .line 48
    .line 49
    invoke-static {v0, v1, p0}, Lwcs;->I(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 50
    .line 51
    .line 52
    move-result-object p0

    .line 53
    goto :goto_0

    .line 54
    :cond_2
    iget-object p0, p0, Luay;->c:Lubz;

    .line 55
    .line 56
    invoke-virtual {p0}, Lubz;->k()Lycb;

    .line 57
    .line 58
    .line 59
    move-result-object p0

    .line 60
    :goto_0
    return-object p0
.end method

.method public final l(Ltxx;Ltxq;)Lycb;
    .locals 4

    .line 1
    iget-object v0, p0, Luay;->h:Lucg;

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
    invoke-static {}, Luay;->q()Lycb;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    goto :goto_0

    .line 25
    :cond_0
    iget-object p0, p0, Luay;->d:Lubm;

    .line 26
    .line 27
    invoke-virtual {p0, p1, p2}, Lubm;->l(Ltxx;Ltxq;)Lycb;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    goto :goto_0

    .line 32
    :cond_1
    iget-object v0, p0, Luay;->c:Lubz;

    .line 33
    .line 34
    invoke-virtual {v0, p1, p2}, Lubz;->l(Ltxx;Ltxq;)Lycb;

    .line 35
    .line 36
    .line 37
    move-result-object v0

    .line 38
    invoke-virtual {p0, v0}, Luay;->n(Lycb;)Lycb;

    .line 39
    .line 40
    .line 41
    move-result-object v0

    .line 42
    new-instance v3, Luaw;

    .line 43
    .line 44
    invoke-direct {v3, p0, p1, p2, v2}, Luaw;-><init>(Ljava/lang/Object;Laaxe;Laaxe;I)V

    .line 45
    .line 46
    .line 47
    iget-object p0, p0, Luay;->b:Ljava/util/concurrent/Executor;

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
    new-instance p2, Lyaj;

    .line 56
    .line 57
    invoke-direct {p2, p1, v3, v1}, Lyaj;-><init>(Lwnp;Lyah;I)V

    .line 58
    .line 59
    .line 60
    sget p1, Lyab;->c:I

    .line 61
    .line 62
    new-instance p1, Lxzz;

    .line 63
    .line 64
    invoke-direct {p1, v0, p2}, Lxzz;-><init>(Lycb;Lyah;)V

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
    iget-object p0, p0, Luay;->c:Lubz;

    .line 77
    .line 78
    invoke-virtual {p0, p1, p2}, Lubz;->l(Ltxx;Ltxq;)Lycb;

    .line 79
    .line 80
    .line 81
    move-result-object p0

    .line 82
    :goto_0
    return-object p0
.end method

.method public final m(Ljava/util/List;)Lycb;
    .locals 3

    .line 1
    iget-object v0, p0, Luay;->h:Lucg;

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
    invoke-static {}, Luay;->q()Lycb;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    goto :goto_0

    .line 25
    :cond_0
    iget-object p0, p0, Luay;->d:Lubm;

    .line 26
    .line 27
    invoke-virtual {p0, p1}, Lubm;->m(Ljava/util/List;)Lycb;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    goto :goto_0

    .line 32
    :cond_1
    iget-object v0, p0, Luay;->c:Lubz;

    .line 33
    .line 34
    invoke-virtual {v0, p1}, Lubz;->m(Ljava/util/List;)Lycb;

    .line 35
    .line 36
    .line 37
    move-result-object v0

    .line 38
    invoke-virtual {p0, v0}, Luay;->n(Lycb;)Lycb;

    .line 39
    .line 40
    .line 41
    move-result-object v0

    .line 42
    new-instance v1, Luav;

    .line 43
    .line 44
    const/4 v2, 0x6

    .line 45
    invoke-direct {v1, p0, p1, v2}, Luav;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 46
    .line 47
    .line 48
    iget-object p0, p0, Luay;->b:Ljava/util/concurrent/Executor;

    .line 49
    .line 50
    invoke-static {v0, v1, p0}, Lwcs;->I(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 51
    .line 52
    .line 53
    move-result-object p0

    .line 54
    goto :goto_0

    .line 55
    :cond_2
    iget-object p0, p0, Luay;->c:Lubz;

    .line 56
    .line 57
    invoke-virtual {p0, p1}, Lubz;->m(Ljava/util/List;)Lycb;

    .line 58
    .line 59
    .line 60
    move-result-object p0

    .line 61
    :goto_0
    return-object p0
.end method

.method public final n(Lycb;)Lycb;
    .locals 2

    .line 1
    new-instance v0, Ltyp;

    .line 2
    .line 3
    const/4 v1, 0x6

    .line 4
    invoke-direct {v0, v1}, Ltyp;-><init>(I)V

    .line 5
    .line 6
    .line 7
    iget-object p0, p0, Luay;->b:Ljava/util/concurrent/Executor;

    .line 8
    .line 9
    invoke-static {p1, v0, p0}, Lwcs;->H(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 10
    .line 11
    .line 12
    move-result-object p1

    .line 13
    new-instance v0, Ltyp;

    .line 14
    .line 15
    const/4 v1, 0x7

    .line 16
    invoke-direct {v0, v1}, Ltyp;-><init>(I)V

    .line 17
    .line 18
    .line 19
    const-class v1, Ljava/lang/Exception;

    .line 20
    .line 21
    invoke-static {p1, v1, v0, p0}, Lwcs;->E(Lycb;Ljava/lang/Class;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    return-object p0
.end method

.method public final o(Ludg;Ludg;)Lycb;
    .locals 0

    .line 1
    iget-object p0, p0, Luay;->g:Ltxg;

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

.method public final p(Ludg;Ludg;Ljava/util/Comparator;)Lycb;
    .locals 0

    .line 1
    iget-object p0, p0, Luay;->g:Ltxg;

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
    invoke-static {p1, p2, p3}, Ludg;->d(Ludg;Ludg;Ljava/util/Comparator;)V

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
    check-cast p0, Ljava/util/List;

    .line 24
    .line 25
    invoke-static {p0}, Lwcs;->bA(Ljava/lang/Object;)V

    .line 26
    .line 27
    .line 28
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 29
    .line 30
    .line 31
    move-result-object p0

    .line 32
    goto :goto_0

    .line 33
    :cond_1
    invoke-virtual {p1}, Ludg;->b()Ljava/lang/Object;

    .line 34
    .line 35
    .line 36
    move-result-object p0

    .line 37
    invoke-static {p0}, Lwcs;->bA(Ljava/lang/Object;)V

    .line 38
    .line 39
    .line 40
    check-cast p0, Ljava/lang/Throwable;

    .line 41
    .line 42
    invoke-static {p0}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 43
    .line 44
    .line 45
    move-result-object p0

    .line 46
    :goto_0
    return-object p0
.end method
