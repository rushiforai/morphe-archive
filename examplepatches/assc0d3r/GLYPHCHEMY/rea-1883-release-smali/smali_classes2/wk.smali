.class public final Lwk;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwo;


# instance fields
.field public a:J

.field public volatile b:Z

.field public c:Lwu;

.field public final d:Ljava/util/LinkedList;

.field public final e:Ladno;

.field public final f:Laalt;

.field private final g:Lvk;


# direct methods
.method public constructor <init>(Lvk;Laalt;Lapc;)V
    .locals 1

    .line 1
    const-string v0, "flashControl"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "threads"

    .line 7
    .line 8
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    const-string v0, "cameraSessionLifecycleAdapter"

    .line 12
    .line 13
    invoke-static {p3, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 17
    .line 18
    .line 19
    iput-object p1, p0, Lwk;->g:Lvk;

    .line 20
    .line 21
    iput-object p2, p0, Lwk;->f:Laalt;

    .line 22
    .line 23
    new-instance p1, Ladno;

    .line 24
    .line 25
    invoke-direct {p1}, Ladno;-><init>()V

    .line 26
    .line 27
    .line 28
    iput-object p1, p0, Lwk;->e:Ladno;

    .line 29
    .line 30
    iget-object p1, p2, Laalt;->e:Ljava/lang/Object;

    .line 31
    .line 32
    new-instance p2, Lwd;

    .line 33
    .line 34
    invoke-direct {p2, p0}, Lwd;-><init>(Lwk;)V

    .line 35
    .line 36
    .line 37
    const-string v0, "executor"

    .line 38
    .line 39
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 40
    .line 41
    .line 42
    iget-object v0, p3, Lapc;->a:Ljava/lang/Object;

    .line 43
    .line 44
    monitor-enter v0

    .line 45
    :try_start_0
    iget-object p3, p3, Lapc;->b:Ljava/lang/Object;

    .line 46
    .line 47
    invoke-interface {p3, p2, p1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 48
    .line 49
    .line 50
    move-result-object p1

    .line 51
    check-cast p1, Ljava/util/concurrent/Executor;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 52
    .line 53
    monitor-exit v0

    .line 54
    new-instance p1, Ljava/util/LinkedList;

    .line 55
    .line 56
    invoke-direct {p1}, Ljava/util/LinkedList;-><init>()V

    .line 57
    .line 58
    .line 59
    iput-object p1, p0, Lwk;->d:Ljava/util/LinkedList;

    .line 60
    .line 61
    return-void

    .line 62
    :catchall_0
    move-exception p0

    .line 63
    monitor-exit v0

    .line 64
    throw p0
.end method


# virtual methods
.method public final c(Lwe;Lwu;Lacvx;)Ljava/lang/Object;
    .locals 6

    .line 1
    instance-of v0, p3, Lwh;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p3

    .line 6
    check-cast v0, Lwh;

    .line 7
    .line 8
    iget v1, v0, Lwh;->d:I

    .line 9
    .line 10
    const/high16 v2, -0x80000000

    .line 11
    .line 12
    and-int v3, v1, v2

    .line 13
    .line 14
    if-eqz v3, :cond_0

    .line 15
    .line 16
    sub-int/2addr v1, v2

    .line 17
    iput v1, v0, Lwh;->d:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Lwh;

    .line 21
    .line 22
    invoke-direct {v0, p0, p3}, Lwh;-><init>(Lwk;Lacvx;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    iget-object p3, v0, Lwh;->b:Ljava/lang/Object;

    .line 26
    .line 27
    sget-object v1, Lacwf;->a:Lacwf;

    .line 28
    .line 29
    iget v2, v0, Lwh;->d:I

    .line 30
    .line 31
    const/4 v3, 0x3

    .line 32
    const-string v4, "CXCP"

    .line 33
    .line 34
    const/4 v5, 0x1

    .line 35
    if-eqz v2, :cond_2

    .line 36
    .line 37
    if-ne v2, v5, :cond_1

    .line 38
    .line 39
    iget-object p2, v0, Lwh;->a:Ljava/lang/Object;

    .line 40
    .line 41
    iget-object p1, v0, Lwh;->e:Lwe;

    .line 42
    .line 43
    invoke-static {p3}, Lacsp;->P(Ljava/lang/Object;)V

    .line 44
    .line 45
    .line 46
    goto :goto_1

    .line 47
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 48
    .line 49
    const-string p1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 50
    .line 51
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 52
    .line 53
    .line 54
    throw p0

    .line 55
    :cond_2
    invoke-static {p3}, Lacsp;->P(Ljava/lang/Object;)V

    .line 56
    .line 57
    .line 58
    invoke-static {v4, v3}, Lamq;->f(Ljava/lang/String;I)Z

    .line 59
    .line 60
    .line 61
    move-result p3

    .line 62
    if-eqz p3, :cond_3

    .line 63
    .line 64
    invoke-static {p1}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 65
    .line 66
    .line 67
    invoke-static {p2}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 68
    .line 69
    .line 70
    :cond_3
    iget-object p3, p0, Lwk;->g:Lvk;

    .line 71
    .line 72
    iput-object p1, v0, Lwh;->e:Lwe;

    .line 73
    .line 74
    iput-object p2, v0, Lwh;->a:Ljava/lang/Object;

    .line 75
    .line 76
    iput v5, v0, Lwh;->d:I

    .line 77
    .line 78
    invoke-virtual {p3, v0}, Lvk;->d(Lacvx;)Ljava/lang/Object;

    .line 79
    .line 80
    .line 81
    move-result-object p3

    .line 82
    if-eq p3, v1, :cond_4

    .line 83
    .line 84
    :goto_1
    check-cast p3, Ljava/lang/Number;

    .line 85
    .line 86
    invoke-virtual {p3}, Ljava/lang/Number;->intValue()I

    .line 87
    .line 88
    .line 89
    move-result p3

    .line 90
    invoke-static {v4, v3}, Lamq;->f(Ljava/lang/String;I)Z

    .line 91
    .line 92
    .line 93
    iget-object v0, p1, Lwe;->a:Ljava/util/List;

    .line 94
    .line 95
    iget v1, p1, Lwe;->b:I

    .line 96
    .line 97
    iget v2, p1, Lwe;->c:I

    .line 98
    .line 99
    invoke-interface {p2, v0, v1, v2, p3}, Lwu;->c(Ljava/util/List;III)Ljava/util/List;

    .line 100
    .line 101
    .line 102
    move-result-object p2

    .line 103
    iget-object p0, p0, Lwk;->f:Laalt;

    .line 104
    .line 105
    iget-object p0, p0, Laalt;->b:Ljava/lang/Object;

    .line 106
    .line 107
    new-instance p3, Lwi;

    .line 108
    .line 109
    const/4 v0, 0x0

    .line 110
    const/4 v1, 0x0

    .line 111
    invoke-direct {p3, p2, p1, v1, v0}, Lwi;-><init>(Ljava/util/List;Lwe;Lacvx;I)V

    .line 112
    .line 113
    .line 114
    const/4 p1, 0x4

    .line 115
    invoke-static {p0, v1, p1, p3, v5}, Lacyz;->m(Ladci;Lacwc;ILacxw;I)Ladco;

    .line 116
    .line 117
    .line 118
    move-result-object v1

    .line 119
    :cond_4
    return-object v1
.end method

.method public final d(Ladco;Lwe;Lwu;J)V
    .locals 7

    .line 1
    new-instance v0, Lwc;

    .line 2
    .line 3
    move-object v1, p0

    .line 4
    move-object v2, p1

    .line 5
    move-object v3, p2

    .line 6
    move-object v4, p3

    .line 7
    move-wide v5, p4

    .line 8
    invoke-direct/range {v0 .. v6}, Lwc;-><init>(Lwk;Ladco;Lwe;Lwu;J)V

    .line 9
    .line 10
    .line 11
    invoke-interface {v2, v0}, Ladco;->z(Lacxs;)V

    .line 12
    .line 13
    .line 14
    return-void
.end method

.method public final dq()V
    .locals 4

    .line 1
    iget-object v0, p0, Lwk;->f:Laalt;

    .line 2
    .line 3
    iget-object v0, v0, Laalt;->b:Ljava/lang/Object;

    .line 4
    .line 5
    new-instance v1, Lacm;

    .line 6
    .line 7
    const/4 v2, 0x1

    .line 8
    const/4 v3, 0x0

    .line 9
    invoke-direct {v1, p0, v3, v2}, Lacm;-><init>(Lwk;Lacvx;I)V

    .line 10
    .line 11
    .line 12
    const/4 p0, 0x3

    .line 13
    const/4 v2, 0x0

    .line 14
    invoke-static {v0, v3, v2, v1, p0}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    .line 15
    .line 16
    .line 17
    return-void
.end method

.method public final dr(Lwu;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lwk;->c:Lwu;

    .line 2
    .line 3
    const/4 p1, 0x0

    .line 4
    iput-boolean p1, p0, Lwk;->b:Z

    .line 5
    .line 6
    invoke-virtual {p0}, Lwk;->e()V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public final e()V
    .locals 4

    .line 1
    iget-object v0, p0, Lwk;->f:Laalt;

    .line 2
    .line 3
    iget-object v0, v0, Laalt;->b:Ljava/lang/Object;

    .line 4
    .line 5
    new-instance v1, Lwj;

    .line 6
    .line 7
    const/4 v2, 0x0

    .line 8
    invoke-direct {v1, p0, v2}, Lwj;-><init>(Lwk;Lacvx;)V

    .line 9
    .line 10
    .line 11
    const/4 p0, 0x3

    .line 12
    const/4 v3, 0x0

    .line 13
    invoke-static {v0, v2, v3, v1, p0}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    .line 14
    .line 15
    .line 16
    return-void
.end method
