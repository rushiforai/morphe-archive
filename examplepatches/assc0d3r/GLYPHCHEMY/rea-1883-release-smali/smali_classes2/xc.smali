.class final Lxc;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxs;


# instance fields
.field a:I

.field b:I

.field final synthetic c:I

.field final synthetic d:Lxg;

.field final synthetic e:Lahe;


# direct methods
.method public constructor <init>(Lahe;ILxg;Lacvx;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lxc;->e:Lahe;

    .line 2
    .line 3
    iput p2, p0, Lxc;->c:I

    .line 4
    .line 5
    iput-object p3, p0, Lxc;->d:Lxg;

    .line 6
    .line 7
    const/4 p1, 0x1

    .line 8
    invoke-direct {p0, p1, p4}, Lacws;-><init>(ILacvx;)V

    .line 9
    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method public final bridge synthetic a(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 0

    .line 1
    check-cast p1, Lacvx;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lacwm;->d(Lacvx;)Lacvx;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    sget-object p1, Lactx;->a:Lactx;

    .line 8
    .line 9
    check-cast p0, Lxc;

    .line 10
    .line 11
    invoke-virtual {p0, p1}, Lxc;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 5

    .line 1
    sget-object v0, Lacwf;->a:Lacwf;

    .line 2
    .line 3
    iget v1, p0, Lxc;->b:I

    .line 4
    .line 5
    const/4 v2, 0x3

    .line 6
    const-string v3, "CXCP"

    .line 7
    .line 8
    if-eqz v1, :cond_0

    .line 9
    .line 10
    iget p0, p0, Lxc;->a:I

    .line 11
    .line 12
    :try_start_0
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_0
    .catch Ljava/util/concurrent/CancellationException; {:try_start_0 .. :try_end_0} :catch_0

    .line 13
    .line 14
    .line 15
    goto :goto_0

    .line 16
    :cond_0
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 17
    .line 18
    .line 19
    invoke-static {v3, v2}, Lamq;->f(Ljava/lang/String;I)Z

    .line 20
    .line 21
    .line 22
    iget-object p1, p0, Lxc;->e:Lahe;

    .line 23
    .line 24
    if-eqz p1, :cond_1

    .line 25
    .line 26
    iget p0, p0, Lxc;->c:I

    .line 27
    .line 28
    new-instance v0, Lyg;

    .line 29
    .line 30
    invoke-direct {v0, p0}, Lyg;-><init>(I)V

    .line 31
    .line 32
    .line 33
    invoke-virtual {p1, v0}, Lahe;->b(Lyg;)Ladco;

    .line 34
    .line 35
    .line 36
    move-result-object v0

    .line 37
    goto :goto_1

    .line 38
    :cond_1
    iget-object p1, p0, Lxc;->d:Lxg;

    .line 39
    .line 40
    iget v1, p0, Lxc;->c:I

    .line 41
    .line 42
    :try_start_1
    iget-object p1, p1, Lxg;->d:Lsw;

    .line 43
    .line 44
    iput v1, p0, Lxc;->a:I

    .line 45
    .line 46
    const/4 v4, 0x1

    .line 47
    iput v4, p0, Lxc;->b:I

    .line 48
    .line 49
    invoke-virtual {p1, p0}, Lsw;->a(Lacvx;)Ljava/lang/Object;

    .line 50
    .line 51
    .line 52
    move-result-object p1

    .line 53
    if-eq p1, v0, :cond_2

    .line 54
    .line 55
    move p0, v1

    .line 56
    :goto_0
    check-cast p1, Ljava/lang/AutoCloseable;
    :try_end_1
    .catch Ljava/util/concurrent/CancellationException; {:try_start_1 .. :try_end_1} :catch_0

    .line 57
    .line 58
    :try_start_2
    move-object v0, p1

    .line 59
    check-cast v0, Lahe;

    .line 60
    .line 61
    new-instance v1, Lyg;

    .line 62
    .line 63
    invoke-direct {v1, p0}, Lyg;-><init>(I)V

    .line 64
    .line 65
    .line 66
    invoke-virtual {v0, v1}, Lahe;->b(Lyg;)Ladco;

    .line 67
    .line 68
    .line 69
    move-result-object v0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 70
    const/4 p0, 0x0

    .line 71
    :try_start_3
    invoke-static {p1, p0}, Lzws;->w(Ljava/lang/AutoCloseable;Ljava/lang/Throwable;)V
    :try_end_3
    .catch Ljava/util/concurrent/CancellationException; {:try_start_3 .. :try_end_3} :catch_0

    .line 72
    .line 73
    .line 74
    goto :goto_1

    .line 75
    :catchall_0
    move-exception p0

    .line 76
    :try_start_4
    throw p0
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 77
    :catchall_1
    move-exception v0

    .line 78
    :try_start_5
    invoke-static {p1, p0}, Lzws;->w(Ljava/lang/AutoCloseable;Ljava/lang/Throwable;)V

    .line 79
    .line 80
    .line 81
    throw v0
    :try_end_5
    .catch Ljava/util/concurrent/CancellationException; {:try_start_5 .. :try_end_5} :catch_0

    .line 82
    :catch_0
    invoke-static {v3, v2}, Lamq;->f(Ljava/lang/String;I)Z

    .line 83
    .line 84
    .line 85
    sget-object v0, Lxg;->j:Ladby;

    .line 86
    .line 87
    :cond_2
    :goto_1
    return-object v0
.end method

.method public final d(Lacvx;)Lacvx;
    .locals 3

    .line 1
    new-instance v0, Lxc;

    .line 2
    .line 3
    iget-object v1, p0, Lxc;->e:Lahe;

    .line 4
    .line 5
    iget v2, p0, Lxc;->c:I

    .line 6
    .line 7
    iget-object p0, p0, Lxc;->d:Lxg;

    .line 8
    .line 9
    invoke-direct {v0, v1, v2, p0, p1}, Lxc;-><init>(Lahe;ILxg;Lacvx;)V

    .line 10
    .line 11
    .line 12
    return-object v0
.end method
