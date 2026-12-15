.class public final Ldci;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field private final a:Lcxc;

.field private final b:Z

.field private final c:I

.field private final d:Llut;


# direct methods
.method public constructor <init>(Lcxc;Llut;ZI)V
    .locals 1

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    const-string v0, "processor"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    if-nez p2, :cond_1

    .line 9
    .line 10
    const-string v0, "token"

    .line 11
    .line 12
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 13
    .line 14
    .line 15
    :cond_1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 16
    .line 17
    .line 18
    iput-object p1, p0, Ldci;->a:Lcxc;

    .line 19
    .line 20
    iput-object p2, p0, Ldci;->d:Llut;

    .line 21
    .line 22
    iput-boolean p3, p0, Ldci;->b:Z

    .line 23
    .line 24
    iput p4, p0, Ldci;->c:I

    .line 25
    .line 26
    return-void
.end method


# virtual methods
.method public final run()V
    .locals 6

    .line 1
    iget-boolean v0, p0, Ldci;->b:Z

    .line 2
    .line 3
    iget-object v1, p0, Ldci;->a:Lcxc;

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    iget-object v0, p0, Ldci;->d:Llut;

    .line 8
    .line 9
    iget v2, p0, Ldci;->c:I

    .line 10
    .line 11
    iget-object v0, v0, Llut;->a:Ljava/lang/Object;

    .line 12
    .line 13
    check-cast v0, Ldaz;

    .line 14
    .line 15
    iget-object v0, v0, Ldaz;->a:Ljava/lang/String;

    .line 16
    .line 17
    iget-object v3, v1, Lcxc;->l:Ljava/lang/Object;

    .line 18
    .line 19
    monitor-enter v3

    .line 20
    :try_start_0
    invoke-virtual {v1, v0}, Lcxc;->a(Ljava/lang/String;)Lcyp;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    monitor-exit v3
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 25
    invoke-static {v0, v2}, Lcxc;->g(Lcyp;I)V

    .line 26
    .line 27
    .line 28
    goto :goto_1

    .line 29
    :goto_0
    :try_start_1
    monitor-exit v3
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 30
    throw p0

    .line 31
    :catchall_0
    move-exception p0

    .line 32
    goto :goto_0

    .line 33
    :cond_0
    iget-object v0, p0, Ldci;->d:Llut;

    .line 34
    .line 35
    iget v2, p0, Ldci;->c:I

    .line 36
    .line 37
    iget-object v3, v0, Llut;->a:Ljava/lang/Object;

    .line 38
    .line 39
    check-cast v3, Ldaz;

    .line 40
    .line 41
    iget-object v3, v3, Ldaz;->a:Ljava/lang/String;

    .line 42
    .line 43
    iget-object v4, v1, Lcxc;->l:Ljava/lang/Object;

    .line 44
    .line 45
    monitor-enter v4

    .line 46
    :try_start_2
    iget-object v5, v1, Lcxc;->f:Ljava/util/Map;

    .line 47
    .line 48
    invoke-interface {v5, v3}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 49
    .line 50
    .line 51
    move-result-object v5

    .line 52
    if-eqz v5, :cond_1

    .line 53
    .line 54
    invoke-static {}, Lcvy;->b()V

    .line 55
    .line 56
    .line 57
    monitor-exit v4

    .line 58
    goto :goto_1

    .line 59
    :cond_1
    iget-object v5, v1, Lcxc;->h:Ljava/util/Map;

    .line 60
    .line 61
    invoke-interface {v5, v3}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 62
    .line 63
    .line 64
    move-result-object v5

    .line 65
    check-cast v5, Ljava/util/Set;

    .line 66
    .line 67
    if-eqz v5, :cond_2

    .line 68
    .line 69
    invoke-interface {v5, v0}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 70
    .line 71
    .line 72
    move-result v0

    .line 73
    if-eqz v0, :cond_2

    .line 74
    .line 75
    invoke-virtual {v1, v3}, Lcxc;->a(Ljava/lang/String;)Lcyp;

    .line 76
    .line 77
    .line 78
    move-result-object v0

    .line 79
    monitor-exit v4
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 80
    invoke-static {v0, v2}, Lcxc;->g(Lcyp;I)V

    .line 81
    .line 82
    .line 83
    goto :goto_1

    .line 84
    :cond_2
    :try_start_3
    monitor-exit v4
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 85
    :goto_1
    invoke-static {}, Lcvy;->b()V

    .line 86
    .line 87
    .line 88
    const-string v0, "StopWorkRunnable"

    .line 89
    .line 90
    invoke-static {v0}, Lcvy;->a(Ljava/lang/String;)Ljava/lang/String;

    .line 91
    .line 92
    .line 93
    iget-object p0, p0, Ldci;->d:Llut;

    .line 94
    .line 95
    iget-object p0, p0, Llut;->a:Ljava/lang/Object;

    .line 96
    .line 97
    check-cast p0, Ldaz;

    .line 98
    .line 99
    iget-object p0, p0, Ldaz;->a:Ljava/lang/String;

    .line 100
    .line 101
    return-void

    .line 102
    :goto_2
    :try_start_4
    monitor-exit v4
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 103
    throw p0

    .line 104
    :catchall_1
    move-exception p0

    .line 105
    goto :goto_2
.end method
