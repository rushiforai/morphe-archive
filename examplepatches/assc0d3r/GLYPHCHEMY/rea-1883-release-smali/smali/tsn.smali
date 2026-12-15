.class public final synthetic Ltsn;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lbdk;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lqbn;I)V
    .locals 0

    .line 1
    iput p2, p0, Ltsn;->$cid:I

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Ltsn;->a:Ljava/lang/Object;

    .line 7
    .line 8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public synthetic constructor <init>(Ltsp;I)V
    .locals 0

    .line 12
    iput p2, p0, Ltsn;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Ltsn;->a:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final a(Lbdi;)Ljava/lang/Object;
    .locals 4

    .line 1
    iget v0, p0, Ltsn;->$cid:I

    .line 2
    .line 3
    iget-object p0, p0, Ltsn;->a:Ljava/lang/Object;

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    check-cast p0, Lqbn;

    .line 8
    .line 9
    iput-object p1, p0, Lqbn;->g:Lbdi;

    .line 10
    .line 11
    goto :goto_0

    .line 12
    :cond_0
    const-string v0, "WorkManagerHelper.java"

    .line 13
    .line 14
    monitor-enter p0

    .line 15
    :try_start_0
    move-object v1, p0

    .line 16
    check-cast v1, Ltsp;

    .line 17
    .line 18
    iget-object v1, v1, Ltsp;->d:Ljava/util/List;

    .line 19
    .line 20
    invoke-interface {v1, p1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 21
    .line 22
    .line 23
    move-object p1, p0

    .line 24
    check-cast p1, Ltsp;

    .line 25
    .line 26
    iget-object p1, p1, Ltsp;->f:Lqpd;

    .line 27
    .line 28
    if-nez p1, :cond_1

    .line 29
    .line 30
    sget-object p1, Ltsp;->a:Lxhg;

    .line 31
    .line 32
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 33
    .line 34
    .line 35
    move-result-object p1

    .line 36
    check-cast p1, Lxhd;

    .line 37
    .line 38
    const-string v1, "com/google/android/libraries/inputmethod/work/WorkManagerHelper"

    .line 39
    .line 40
    const-string v2, "getWorkManager"

    .line 41
    .line 42
    const/16 v3, 0x72

    .line 43
    .line 44
    invoke-interface {p1, v1, v2, v3, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 45
    .line 46
    .line 47
    move-result-object p1

    .line 48
    check-cast p1, Lxhd;

    .line 49
    .line 50
    const-string v0, "WorkManager is requested before user unlocked."

    .line 51
    .line 52
    invoke-interface {p1, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 53
    .line 54
    .line 55
    new-instance p1, Lqvl;

    .line 56
    .line 57
    const/16 v0, 0xc

    .line 58
    .line 59
    invoke-direct {p1, p0, v0}, Lqvl;-><init>(Ljava/lang/Object;I)V

    .line 60
    .line 61
    .line 62
    sget-object v0, Lnfk;->b:Lnfj;

    .line 63
    .line 64
    sget-object v1, Lqpg;->a:Ljava/util/Map;

    .line 65
    .line 66
    new-instance v1, Lqpf;

    .line 67
    .line 68
    invoke-virtual {v0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 69
    .line 70
    .line 71
    move-result-object v0

    .line 72
    const/4 v2, 0x0

    .line 73
    const/4 v3, 0x0

    .line 74
    invoke-direct {v1, v2, p1, v3, v0}, Lqpf;-><init>(ZLjava/lang/Runnable;Ljava/lang/Runnable;Ljava/lang/Class;)V

    .line 75
    .line 76
    .line 77
    move-object p1, p0

    .line 78
    check-cast p1, Ltsp;

    .line 79
    .line 80
    iput-object v1, p1, Ltsp;->f:Lqpd;

    .line 81
    .line 82
    move-object p1, p0

    .line 83
    check-cast p1, Ltsp;

    .line 84
    .line 85
    iget-object p1, p1, Ltsp;->f:Lqpd;

    .line 86
    .line 87
    move-object v0, p0

    .line 88
    check-cast v0, Ltsp;

    .line 89
    .line 90
    iget-object v0, v0, Ltsp;->e:Lyce;

    .line 91
    .line 92
    invoke-virtual {p1, v0}, Lqpd;->e(Ljava/util/concurrent/Executor;)V

    .line 93
    .line 94
    .line 95
    :cond_1
    monitor-exit p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 96
    const-string p1, "WorkManagerHelper#getWorkManager"

    .line 97
    .line 98
    :goto_0
    return-object p1

    .line 99
    :goto_1
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 100
    throw p1

    .line 101
    :catchall_0
    move-exception p1

    .line 102
    goto :goto_1
.end method
