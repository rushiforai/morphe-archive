.class public final Lqnc;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/AutoCloseable;


# static fields
.field public static final a:Lacbv;


# instance fields
.field public final b:Lwqz;

.field private final c:Lwsj;

.field private final d:Lwsj;

.field private final e:Ljava/lang/Object;

.field private f:Lylb;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    sget-object v0, Lacca;->c:Lacbr;

    .line 2
    .line 3
    sget v1, Lacbv;->d:I

    .line 4
    .line 5
    new-instance v1, Lacbq;

    .line 6
    .line 7
    const-string v2, "X-Goog-Api-Key"

    .line 8
    .line 9
    invoke-direct {v1, v2, v0}, Lacbq;-><init>(Ljava/lang/String;Lacbr;)V

    .line 10
    .line 11
    .line 12
    sput-object v1, Lqnc;->a:Lacbv;

    .line 13
    .line 14
    return-void
.end method

.method public constructor <init>(Lwsj;Lwsj;Lwqz;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/lang/Object;

    .line 5
    .line 6
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lqnc;->e:Ljava/lang/Object;

    .line 10
    .line 11
    iput-object p1, p0, Lqnc;->d:Lwsj;

    .line 12
    .line 13
    iput-object p2, p0, Lqnc;->c:Lwsj;

    .line 14
    .line 15
    iput-object p3, p0, Lqnc;->b:Lwqz;

    .line 16
    .line 17
    return-void
.end method


# virtual methods
.method public final a()Lycb;
    .locals 7

    .line 1
    iget-object v0, p0, Lqnc;->e:Ljava/lang/Object;

    .line 2
    .line 3
    iget-object v1, p0, Lqnc;->d:Lwsj;

    .line 4
    .line 5
    invoke-interface {v1}, Lwsj;->get()Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    monitor-enter v0

    .line 10
    :try_start_0
    iget-object v2, p0, Lqnc;->f:Lylb;

    .line 11
    .line 12
    const/4 v3, 0x0

    .line 13
    if-eqz v2, :cond_0

    .line 14
    .line 15
    iget-object v2, v2, Lylb;->a:Ljava/lang/Object;

    .line 16
    .line 17
    invoke-static {v1, v2}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 18
    .line 19
    .line 20
    move-result v2

    .line 21
    if-nez v2, :cond_2

    .line 22
    .line 23
    :cond_0
    iget-object v2, p0, Lqnc;->f:Lylb;

    .line 24
    .line 25
    if-eqz v2, :cond_1

    .line 26
    .line 27
    iget-object v2, v2, Lylb;->b:Ljava/lang/Object;

    .line 28
    .line 29
    check-cast v2, Lacbh;

    .line 30
    .line 31
    invoke-virtual {v2}, Lacbh;->f()V

    .line 32
    .line 33
    .line 34
    :cond_1
    new-instance v2, Lylb;

    .line 35
    .line 36
    move-object v4, v1

    .line 37
    check-cast v4, Ljava/lang/String;

    .line 38
    .line 39
    invoke-static {v4}, Lacbj;->m(Ljava/lang/String;)Lacbj;

    .line 40
    .line 41
    .line 42
    move-result-object v4

    .line 43
    invoke-virtual {v4}, Lacbj;->a()Lacbh;

    .line 44
    .line 45
    .line 46
    move-result-object v4

    .line 47
    invoke-direct {v2, v4, v1, v3}, Lylb;-><init>(Ljava/lang/Object;Ljava/lang/Object;[B)V

    .line 48
    .line 49
    .line 50
    iput-object v2, p0, Lqnc;->f:Lylb;

    .line 51
    .line 52
    :cond_2
    iget-object v1, p0, Lqnc;->f:Lylb;

    .line 53
    .line 54
    iget-object v1, v1, Lylb;->b:Ljava/lang/Object;

    .line 55
    .line 56
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 57
    new-instance v0, Lwys;

    .line 58
    .line 59
    const/4 v2, 0x4

    .line 60
    invoke-direct {v0, v2}, Lwym;-><init>(I)V

    .line 61
    .line 62
    .line 63
    new-instance v2, Lacca;

    .line 64
    .line 65
    invoke-direct {v2}, Ljava/lang/Object;-><init>()V

    .line 66
    .line 67
    .line 68
    iget-object v4, p0, Lqnc;->c:Lwsj;

    .line 69
    .line 70
    invoke-interface {v4}, Lwsj;->get()Ljava/lang/Object;

    .line 71
    .line 72
    .line 73
    move-result-object v4

    .line 74
    new-instance v5, Liqz;

    .line 75
    .line 76
    const/16 v6, 0xa

    .line 77
    .line 78
    invoke-direct {v5, v2, v6}, Liqz;-><init>(Ljava/lang/Object;I)V

    .line 79
    .line 80
    .line 81
    check-cast v4, Lj$/util/Optional;

    .line 82
    .line 83
    invoke-virtual {v4}, Lj$/util/Optional;->isPresent()Z

    .line 84
    .line 85
    .line 86
    invoke-virtual {v4}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 87
    .line 88
    .line 89
    move-result-object v4

    .line 90
    iget-object v5, v5, Liqz;->a:Ljava/lang/Object;

    .line 91
    .line 92
    check-cast v4, Ljava/lang/String;

    .line 93
    .line 94
    sget-object v6, Lqnc;->a:Lacbv;

    .line 95
    .line 96
    check-cast v5, Lacca;

    .line 97
    .line 98
    invoke-virtual {v5, v6, v4}, Lacca;->f(Lacbv;Ljava/lang/Object;)V

    .line 99
    .line 100
    .line 101
    new-instance v4, Lacsb;

    .line 102
    .line 103
    const/4 v5, 0x0

    .line 104
    invoke-direct {v4, v2, v5}, Lacsb;-><init>(Ljava/lang/Object;I)V

    .line 105
    .line 106
    .line 107
    invoke-virtual {v0, v4}, Lwys;->h(Ljava/lang/Object;)V

    .line 108
    .line 109
    .line 110
    invoke-virtual {v0}, Lwys;->g()Lwyx;

    .line 111
    .line 112
    .line 113
    move-result-object v0

    .line 114
    invoke-static {v0}, Lorm;->l(Ljava/lang/Object;)Lorm;

    .line 115
    .line 116
    .line 117
    move-result-object v0

    .line 118
    new-instance v2, Lnvh;

    .line 119
    .line 120
    const/16 v4, 0x8

    .line 121
    .line 122
    invoke-direct {v2, p0, v1, v4, v3}, Lnvh;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 123
    .line 124
    .line 125
    sget-object p0, Lyav;->a:Lyav;

    .line 126
    .line 127
    invoke-static {v0, v2, p0}, Lyab;->f(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 128
    .line 129
    .line 130
    move-result-object p0

    .line 131
    return-object p0

    .line 132
    :goto_0
    :try_start_1
    monitor-exit v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 133
    throw p0

    .line 134
    :catchall_0
    move-exception p0

    .line 135
    goto :goto_0
.end method

.method public final close()V
    .locals 2

    .line 1
    iget-object v0, p0, Lqnc;->e:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iget-object v1, p0, Lqnc;->f:Lylb;

    .line 5
    .line 6
    if-eqz v1, :cond_0

    .line 7
    .line 8
    iget-object v1, v1, Lylb;->b:Ljava/lang/Object;

    .line 9
    .line 10
    check-cast v1, Lacbh;

    .line 11
    .line 12
    invoke-virtual {v1}, Lacbh;->g()V

    .line 13
    .line 14
    .line 15
    const/4 v1, 0x0

    .line 16
    iput-object v1, p0, Lqnc;->f:Lylb;

    .line 17
    .line 18
    :cond_0
    monitor-exit v0

    .line 19
    return-void

    .line 20
    :goto_0
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 21
    throw p0

    .line 22
    :catchall_0
    move-exception p0

    .line 23
    goto :goto_0
.end method
