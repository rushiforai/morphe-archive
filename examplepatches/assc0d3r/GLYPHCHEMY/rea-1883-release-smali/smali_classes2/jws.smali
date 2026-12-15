.class public final Ljws;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/AutoCloseable;


# static fields
.field private static final b:Lxhg;


# instance fields
.field public final a:Ljwr;

.field private final c:Lqbu;

.field private final d:Lqhw;

.field private e:Ltwi;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/search/utils/GenericIndexDownloader"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Ljws;->b:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Lqbu;Lqhw;Ljwr;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ljws;->c:Lqbu;

    .line 5
    .line 6
    iput-object p2, p0, Ljws;->d:Lqhw;

    .line 7
    .line 8
    iput-object p3, p0, Ljws;->a:Ljwr;

    .line 9
    .line 10
    return-void
.end method

.method public static a(Lqbu;Ltwh;)Ljava/lang/String;
    .locals 4

    .line 1
    invoke-virtual {p0, p1}, Lqbu;->b(Ltwh;)Ljava/io/File;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    if-nez p0, :cond_0

    .line 6
    .line 7
    sget-object p0, Ljws;->b:Lxhg;

    .line 8
    .line 9
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    check-cast p0, Lxhd;

    .line 14
    .line 15
    const/16 v0, 0x78

    .line 16
    .line 17
    const-string v1, "GenericIndexDownloader.java"

    .line 18
    .line 19
    const-string v2, "com/google/android/apps/inputmethod/libs/search/utils/GenericIndexDownloader"

    .line 20
    .line 21
    const-string v3, "getFilePath"

    .line 22
    .line 23
    invoke-interface {p0, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    check-cast p0, Lxhd;

    .line 28
    .line 29
    iget-object p1, p1, Ltwh;->c:Ljava/lang/String;

    .line 30
    .line 31
    const-string v0, "Failed to open file: %s"

    .line 32
    .line 33
    invoke-interface {p0, v0, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 34
    .line 35
    .line 36
    const/4 p0, 0x0

    .line 37
    goto :goto_0

    .line 38
    :cond_0
    invoke-virtual {p0}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 39
    .line 40
    .line 41
    move-result-object p0

    .line 42
    :goto_0
    return-object p0
.end method

.method public static d(Ltwu;Ljava/util/function/Predicate;)Z
    .locals 2

    .line 1
    iget v0, p0, Ltwu;->b:I

    .line 2
    .line 3
    and-int/lit8 v1, v0, 0x4

    .line 4
    .line 5
    if-eqz v1, :cond_0

    .line 6
    .line 7
    const/4 v1, 0x1

    .line 8
    and-int/2addr v0, v1

    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    invoke-static {p1, p0}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Predicate;Ljava/lang/Object;)Z

    .line 12
    .line 13
    .line 14
    move-result p0

    .line 15
    if-nez p0, :cond_1

    .line 16
    .line 17
    :cond_0
    const/4 v1, 0x0

    .line 18
    :cond_1
    return v1
.end method


# virtual methods
.method public final b(Ljwt;)V
    .locals 10

    .line 1
    invoke-static {}, Lqbp;->r()Lqbd;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const/4 v1, 0x0

    .line 6
    invoke-virtual {v0, v1}, Lqbd;->b(Z)V

    .line 7
    .line 8
    .line 9
    invoke-virtual {v0, v1}, Lqbd;->f(Z)V

    .line 10
    .line 11
    .line 12
    invoke-virtual {v0, v1}, Lqbd;->c(Z)V

    .line 13
    .line 14
    .line 15
    const/16 v2, 0x12c

    .line 16
    .line 17
    invoke-virtual {v0, v2}, Lqbd;->e(I)V

    .line 18
    .line 19
    .line 20
    invoke-virtual {v0}, Lqbd;->a()Lqbp;

    .line 21
    .line 22
    .line 23
    move-result-object v6

    .line 24
    iget-object v0, p0, Ljws;->a:Ljwr;

    .line 25
    .line 26
    invoke-interface {v0}, Ljwr;->b()Lqic;

    .line 27
    .line 28
    .line 29
    move-result-object v2

    .line 30
    const/4 v3, 0x1

    .line 31
    new-array v3, v3, [Ljava/lang/Object;

    .line 32
    .line 33
    sget-object v4, Lgye;->a:Lgye;

    .line 34
    .line 35
    aput-object v4, v3, v1

    .line 36
    .line 37
    iget-object v1, p0, Ljws;->d:Lqhw;

    .line 38
    .line 39
    invoke-interface {v1, v2, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 40
    .line 41
    .line 42
    invoke-interface {v0}, Ljwr;->a()Lona;

    .line 43
    .line 44
    .line 45
    move-result-object v3

    .line 46
    invoke-interface {v0}, Ljwr;->d()Ljava/lang/String;

    .line 47
    .line 48
    .line 49
    move-result-object v5

    .line 50
    new-instance v8, Ljwq;

    .line 51
    .line 52
    invoke-direct {v8, p0}, Ljwq;-><init>(Ljws;)V

    .line 53
    .line 54
    .line 55
    new-instance v9, Ljle;

    .line 56
    .line 57
    const/16 v0, 0xb

    .line 58
    .line 59
    invoke-direct {v9, p0, p1, v0}, Ljle;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 60
    .line 61
    .line 62
    iget-object v2, p0, Ljws;->c:Lqbu;

    .line 63
    .line 64
    const/4 v4, 0x0

    .line 65
    move-object v7, v6

    .line 66
    invoke-virtual/range {v2 .. v9}, Lqbu;->d(Lona;Lwqz;Ljava/lang/String;Lqbp;Lqbp;Lqbt;Ljava/util/function/Consumer;)V

    .line 67
    .line 68
    .line 69
    return-void
.end method

.method public final declared-synchronized c(Ltwi;Ljwt;)V
    .locals 5

    .line 1
    monitor-enter p0

    .line 2
    if-nez p1, :cond_0

    .line 3
    .line 4
    :try_start_0
    sget-object p1, Ljws;->b:Lxhg;

    .line 5
    .line 6
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 7
    .line 8
    .line 9
    move-result-object p1

    .line 10
    check-cast p1, Lxhd;

    .line 11
    .line 12
    const-string p2, "com/google/android/apps/inputmethod/libs/search/utils/GenericIndexDownloader"

    .line 13
    .line 14
    const-string v0, "onDataDownloaded"

    .line 15
    .line 16
    const-string v1, "GenericIndexDownloader.java"

    .line 17
    .line 18
    const/16 v2, 0x5e

    .line 19
    .line 20
    invoke-interface {p1, p2, v0, v2, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 21
    .line 22
    .line 23
    move-result-object p1

    .line 24
    check-cast p1, Lxhd;

    .line 25
    .line 26
    const-string p2, "Client file group is null."

    .line 27
    .line 28
    invoke-interface {p1, p2}, Lxhd;->t(Ljava/lang/String;)V

    .line 29
    .line 30
    .line 31
    goto :goto_0

    .line 32
    :cond_0
    iget-object v0, p0, Ljws;->e:Ltwi;

    .line 33
    .line 34
    if-eqz v0, :cond_1

    .line 35
    .line 36
    iget v0, v0, Ltwi;->f:I

    .line 37
    .line 38
    iget v1, p1, Ltwi;->f:I
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 39
    .line 40
    if-ne v0, v1, :cond_1

    .line 41
    .line 42
    :goto_0
    monitor-exit p0

    .line 43
    goto :goto_1

    .line 44
    :cond_1
    :try_start_1
    iput-object p1, p0, Ljws;->e:Ltwi;

    .line 45
    .line 46
    iget-object v0, p0, Ljws;->a:Ljwr;

    .line 47
    .line 48
    iget-object v1, p0, Ljws;->c:Lqbu;

    .line 49
    .line 50
    invoke-interface {v0, p1, v1}, Ljwr;->c(Ltwi;Lqbu;)Ljava/lang/Object;

    .line 51
    .line 52
    .line 53
    move-result-object p1

    .line 54
    iget-object v1, p0, Ljws;->d:Lqhw;

    .line 55
    .line 56
    const/4 v2, 0x0

    .line 57
    const/4 v3, 0x1

    .line 58
    if-nez p1, :cond_2

    .line 59
    .line 60
    invoke-interface {v0}, Ljwr;->b()Lqic;

    .line 61
    .line 62
    .line 63
    move-result-object p1

    .line 64
    new-array p2, v3, [Ljava/lang/Object;

    .line 65
    .line 66
    sget-object v0, Lgye;->c:Lgye;

    .line 67
    .line 68
    aput-object v0, p2, v2

    .line 69
    .line 70
    invoke-interface {v1, p1, p2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 71
    .line 72
    .line 73
    monitor-exit p0

    .line 74
    goto :goto_1

    .line 75
    :cond_2
    :try_start_2
    invoke-interface {v0}, Ljwr;->b()Lqic;

    .line 76
    .line 77
    .line 78
    move-result-object v0

    .line 79
    new-array v3, v3, [Ljava/lang/Object;

    .line 80
    .line 81
    sget-object v4, Lgye;->b:Lgye;

    .line 82
    .line 83
    aput-object v4, v3, v2

    .line 84
    .line 85
    invoke-interface {v1, v0, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 86
    .line 87
    .line 88
    invoke-interface {p2, p1}, Ljwt;->d(Ljava/lang/Object;)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 89
    .line 90
    .line 91
    monitor-exit p0

    .line 92
    :goto_1
    return-void

    .line 93
    :goto_2
    :try_start_3
    monitor-exit p0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 94
    throw p1

    .line 95
    :catchall_0
    move-exception p1

    .line 96
    goto :goto_2
.end method

.method public final close()V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-object v0, p0, Ljws;->e:Ltwi;

    .line 3
    .line 4
    iget-object v0, p0, Ljws;->a:Ljwr;

    .line 5
    .line 6
    iget-object p0, p0, Ljws;->c:Lqbu;

    .line 7
    .line 8
    invoke-interface {v0}, Ljwr;->d()Ljava/lang/String;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    invoke-virtual {p0, v0}, Lqbu;->h(Ljava/lang/String;)V

    .line 13
    .line 14
    .line 15
    return-void
.end method
