.class public final Layo;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lasa;


# instance fields
.field public final a:Layu;

.field b:Lycb;

.field private final c:Laqd;

.field private final d:Lcdr;

.field private e:Layt;

.field private f:Z


# direct methods
.method public constructor <init>(Laqd;Lcdr;Layu;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput-boolean v0, p0, Layo;->f:Z

    .line 6
    .line 7
    iput-object p1, p0, Layo;->c:Laqd;

    .line 8
    .line 9
    iput-object p2, p0, Layo;->d:Lcdr;

    .line 10
    .line 11
    iput-object p3, p0, Layo;->a:Layu;

    .line 12
    .line 13
    monitor-enter p0

    .line 14
    :try_start_0
    invoke-virtual {p2}, Lcdo;->c()Ljava/lang/Object;

    .line 15
    .line 16
    .line 17
    move-result-object p1

    .line 18
    check-cast p1, Layt;

    .line 19
    .line 20
    iput-object p1, p0, Layo;->e:Layt;

    .line 21
    .line 22
    monitor-exit p0

    .line 23
    return-void

    .line 24
    :goto_0
    monitor-exit p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 25
    throw p1

    .line 26
    :catchall_0
    move-exception p1

    .line 27
    goto :goto_0
.end method


# virtual methods
.method public final synthetic a(Ljava/lang/Object;)V
    .locals 6

    .line 1
    sget-object v0, Laqe;->e:Laqe;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eq p1, v0, :cond_1

    .line 5
    .line 6
    sget-object v0, Laqe;->c:Laqe;

    .line 7
    .line 8
    if-eq p1, v0, :cond_1

    .line 9
    .line 10
    sget-object v0, Laqe;->b:Laqe;

    .line 11
    .line 12
    if-eq p1, v0, :cond_1

    .line 13
    .line 14
    sget-object v0, Laqe;->a:Laqe;

    .line 15
    .line 16
    if-eq p1, v0, :cond_1

    .line 17
    .line 18
    sget-object v0, Laqe;->f:Laqe;

    .line 19
    .line 20
    if-eq p1, v0, :cond_0

    .line 21
    .line 22
    sget-object v0, Laqe;->g:Laqe;

    .line 23
    .line 24
    if-eq p1, v0, :cond_0

    .line 25
    .line 26
    sget-object v0, Laqe;->d:Laqe;

    .line 27
    .line 28
    if-ne p1, v0, :cond_2

    .line 29
    .line 30
    :cond_0
    iget-boolean p1, p0, Layo;->f:Z

    .line 31
    .line 32
    if-nez p1, :cond_2

    .line 33
    .line 34
    iget-object p1, p0, Layo;->c:Laqd;

    .line 35
    .line 36
    sget-object v0, Layt;->a:Layt;

    .line 37
    .line 38
    invoke-virtual {p0, v0}, Layo;->c(Layt;)V

    .line 39
    .line 40
    .line 41
    new-instance v0, Ljava/util/ArrayList;

    .line 42
    .line 43
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 44
    .line 45
    .line 46
    new-instance v2, Lpx;

    .line 47
    .line 48
    const/4 v3, 0x7

    .line 49
    const/4 v4, 0x0

    .line 50
    invoke-direct {v2, p1, v0, v3, v4}, Lpx;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 51
    .line 52
    .line 53
    invoke-static {v2}, Lbou;->C(Lbdk;)Lycb;

    .line 54
    .line 55
    .line 56
    move-result-object v2

    .line 57
    invoke-static {v2}, Laux;->a(Lycb;)Laux;

    .line 58
    .line 59
    .line 60
    move-result-object v2

    .line 61
    new-instance v3, Laxz;

    .line 62
    .line 63
    const/4 v4, 0x4

    .line 64
    invoke-direct {v3, p0, v4}, Laxz;-><init>(Ljava/lang/Object;I)V

    .line 65
    .line 66
    .line 67
    invoke-static {}, Laul;->a()Ljava/util/concurrent/Executor;

    .line 68
    .line 69
    .line 70
    move-result-object v5

    .line 71
    invoke-static {v2, v3, v5}, Laus;->r(Lycb;Lauu;Ljava/util/concurrent/Executor;)Lycb;

    .line 72
    .line 73
    .line 74
    move-result-object v2

    .line 75
    new-instance v3, Lapf;

    .line 76
    .line 77
    invoke-direct {v3, p0, v4}, Lapf;-><init>(Ljava/lang/Object;I)V

    .line 78
    .line 79
    .line 80
    invoke-static {}, Laul;->a()Ljava/util/concurrent/Executor;

    .line 81
    .line 82
    .line 83
    move-result-object v4

    .line 84
    invoke-static {v2, v3, v4}, Laus;->q(Lycb;Loo;Ljava/util/concurrent/Executor;)Lycb;

    .line 85
    .line 86
    .line 87
    move-result-object v2

    .line 88
    iput-object v2, p0, Layo;->b:Lycb;

    .line 89
    .line 90
    new-instance v3, Laym;

    .line 91
    .line 92
    invoke-direct {v3, p0, v0, p1, v1}, Laym;-><init>(Layo;Ljava/util/List;Laks;I)V

    .line 93
    .line 94
    .line 95
    invoke-static {}, Laul;->a()Ljava/util/concurrent/Executor;

    .line 96
    .line 97
    .line 98
    move-result-object p1

    .line 99
    invoke-static {v2, v3, p1}, Laus;->t(Lycb;Lauw;Ljava/util/concurrent/Executor;)V

    .line 100
    .line 101
    .line 102
    const/4 p1, 0x1

    .line 103
    iput-boolean p1, p0, Layo;->f:Z

    .line 104
    .line 105
    goto :goto_0

    .line 106
    :cond_1
    sget-object p1, Layt;->a:Layt;

    .line 107
    .line 108
    invoke-virtual {p0, p1}, Layo;->c(Layt;)V

    .line 109
    .line 110
    .line 111
    iget-boolean p1, p0, Layo;->f:Z

    .line 112
    .line 113
    if-eqz p1, :cond_2

    .line 114
    .line 115
    iput-boolean v1, p0, Layo;->f:Z

    .line 116
    .line 117
    invoke-virtual {p0}, Layo;->b()V

    .line 118
    .line 119
    .line 120
    :cond_2
    :goto_0
    return-void
.end method

.method public final b()V
    .locals 2

    .line 1
    iget-object v0, p0, Layo;->b:Lycb;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    invoke-interface {v0, v1}, Lycb;->cancel(Z)Z

    .line 7
    .line 8
    .line 9
    const/4 v0, 0x0

    .line 10
    iput-object v0, p0, Layo;->b:Lycb;

    .line 11
    .line 12
    :cond_0
    return-void
.end method

.method public final c(Layt;)V
    .locals 2

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Layo;->e:Layt;

    .line 3
    .line 4
    invoke-virtual {v0, p1}, Layt;->equals(Ljava/lang/Object;)Z

    .line 5
    .line 6
    .line 7
    move-result v0

    .line 8
    if-eqz v0, :cond_0

    .line 9
    .line 10
    monitor-exit p0

    .line 11
    goto :goto_0

    .line 12
    :cond_0
    iput-object p1, p0, Layo;->e:Layt;

    .line 13
    .line 14
    monitor-exit p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 15
    invoke-static {p1}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 16
    .line 17
    .line 18
    invoke-virtual {p1}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 19
    .line 20
    .line 21
    const-string v0, "StreamStateObserver"

    .line 22
    .line 23
    const/4 v1, 0x3

    .line 24
    invoke-static {v0, v1}, Lamq;->f(Ljava/lang/String;I)Z

    .line 25
    .line 26
    .line 27
    iget-object p0, p0, Layo;->d:Lcdr;

    .line 28
    .line 29
    invoke-virtual {p0, p1}, Lcdr;->k(Ljava/lang/Object;)V

    .line 30
    .line 31
    .line 32
    :goto_0
    return-void

    .line 33
    :goto_1
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 34
    throw p1

    .line 35
    :catchall_0
    move-exception p1

    .line 36
    goto :goto_1
.end method
