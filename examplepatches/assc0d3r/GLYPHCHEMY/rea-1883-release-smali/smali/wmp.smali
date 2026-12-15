.class public final Lwmp;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Ljava/util/concurrent/atomic/AtomicLong;

.field public final b:Ljava/util/concurrent/atomic/AtomicReference;

.field public final c:Lyco;

.field public final d:Lybq;

.field private final e:Ljava/util/concurrent/atomic/AtomicReference;

.field private final f:Ljava/util/concurrent/Executor;


# direct methods
.method public constructor <init>(Lyag;Ljava/util/concurrent/Executor;)V
    .locals 4

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/util/concurrent/atomic/AtomicLong;

    .line 5
    .line 6
    const-wide v1, -0x7fffffff80000000L    # -1.0609978955E-314

    .line 7
    .line 8
    .line 9
    .line 10
    .line 11
    invoke-direct {v0, v1, v2}, Ljava/util/concurrent/atomic/AtomicLong;-><init>(J)V

    .line 12
    .line 13
    .line 14
    iput-object v0, p0, Lwmp;->a:Ljava/util/concurrent/atomic/AtomicLong;

    .line 15
    .line 16
    new-instance v0, Ljava/util/concurrent/atomic/AtomicReference;

    .line 17
    .line 18
    const/4 v1, 0x0

    .line 19
    invoke-direct {v0, v1}, Ljava/util/concurrent/atomic/AtomicReference;-><init>(Ljava/lang/Object;)V

    .line 20
    .line 21
    .line 22
    iput-object v0, p0, Lwmp;->b:Ljava/util/concurrent/atomic/AtomicReference;

    .line 23
    .line 24
    new-instance v0, Ljava/util/concurrent/atomic/AtomicReference;

    .line 25
    .line 26
    invoke-direct {v0, v1}, Ljava/util/concurrent/atomic/AtomicReference;-><init>(Ljava/lang/Object;)V

    .line 27
    .line 28
    .line 29
    iput-object v0, p0, Lwmp;->e:Ljava/util/concurrent/atomic/AtomicReference;

    .line 30
    .line 31
    sget-object v0, Lyav;->a:Lyav;

    .line 32
    .line 33
    new-instance v1, Lycn;

    .line 34
    .line 35
    invoke-direct {v1, v0}, Lycn;-><init>(Ljava/util/concurrent/Executor;)V

    .line 36
    .line 37
    .line 38
    iput-object v1, p0, Lwmp;->f:Ljava/util/concurrent/Executor;

    .line 39
    .line 40
    new-instance v1, Lyco;

    .line 41
    .line 42
    invoke-direct {v1}, Lyco;-><init>()V

    .line 43
    .line 44
    .line 45
    iput-object v1, p0, Lwmp;->c:Lyco;

    .line 46
    .line 47
    new-instance v2, Lybq;

    .line 48
    .line 49
    const/4 v3, 0x1

    .line 50
    invoke-direct {v2, p1, p2, v3}, Lybq;-><init>(Lyag;Ljava/util/concurrent/Executor;I)V

    .line 51
    .line 52
    .line 53
    iput-object v2, p0, Lwmp;->d:Lybq;

    .line 54
    .line 55
    invoke-virtual {v1, v2, v0}, Lyco;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 56
    .line 57
    .line 58
    return-void
.end method


# virtual methods
.method public final a()Lycb;
    .locals 12

    .line 1
    iget-object v0, p0, Lwmp;->c:Lyco;

    .line 2
    .line 3
    invoke-virtual {v0}, Lyco;->isDone()Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    if-nez v1, :cond_2

    .line 8
    .line 9
    :goto_0
    iget-object v0, p0, Lwmp;->a:Ljava/util/concurrent/atomic/AtomicLong;

    .line 10
    .line 11
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicLong;->get()J

    .line 12
    .line 13
    .line 14
    move-result-wide v1

    .line 15
    const/16 v3, 0x20

    .line 16
    .line 17
    ushr-long v4, v1, v3

    .line 18
    .line 19
    long-to-int v6, v1

    .line 20
    const/4 v7, 0x1

    .line 21
    add-int/2addr v6, v7

    .line 22
    int-to-long v8, v6

    .line 23
    long-to-int v4, v4

    .line 24
    int-to-long v5, v4

    .line 25
    shl-long/2addr v5, v3

    .line 26
    const-wide v10, 0xffffffffL

    .line 27
    .line 28
    .line 29
    .line 30
    .line 31
    and-long/2addr v8, v10

    .line 32
    or-long/2addr v5, v8

    .line 33
    invoke-virtual {v0, v1, v2, v5, v6}, Ljava/util/concurrent/atomic/AtomicLong;->compareAndSet(JJ)Z

    .line 34
    .line 35
    .line 36
    move-result v0

    .line 37
    if-eqz v0, :cond_1

    .line 38
    .line 39
    new-instance v0, Lyco;

    .line 40
    .line 41
    invoke-direct {v0}, Lyco;-><init>()V

    .line 42
    .line 43
    .line 44
    iget-object v1, p0, Lwmp;->e:Ljava/util/concurrent/atomic/AtomicReference;

    .line 45
    .line 46
    invoke-virtual {v1, v0}, Ljava/util/concurrent/atomic/AtomicReference;->getAndSet(Ljava/lang/Object;)Ljava/lang/Object;

    .line 47
    .line 48
    .line 49
    move-result-object v1

    .line 50
    check-cast v1, Lycb;

    .line 51
    .line 52
    if-nez v1, :cond_0

    .line 53
    .line 54
    new-instance v1, Lwmk;

    .line 55
    .line 56
    invoke-direct {v1, p0, v4}, Lwmk;-><init>(Lwmp;I)V

    .line 57
    .line 58
    .line 59
    sget v2, Lwnx;->a:I

    .line 60
    .line 61
    invoke-static {}, Lwmz;->b()Lwnp;

    .line 62
    .line 63
    .line 64
    move-result-object v2

    .line 65
    new-instance v3, Lybc;

    .line 66
    .line 67
    invoke-direct {v3, v2, v1, v7}, Lybc;-><init>(Lwnp;Lyag;I)V

    .line 68
    .line 69
    .line 70
    new-instance v1, Lycw;

    .line 71
    .line 72
    invoke-direct {v1, v3}, Lycw;-><init>(Lyag;)V

    .line 73
    .line 74
    .line 75
    invoke-interface {v1}, Ljava/lang/Runnable;->run()V

    .line 76
    .line 77
    .line 78
    goto :goto_1

    .line 79
    :cond_0
    new-instance v2, Lwml;

    .line 80
    .line 81
    const/4 v3, 0x0

    .line 82
    invoke-direct {v2, p0, v4, v3}, Lwml;-><init>(Ljava/lang/Object;II)V

    .line 83
    .line 84
    .line 85
    sget v3, Lwnx;->a:I

    .line 86
    .line 87
    invoke-static {}, Lwmz;->b()Lwnp;

    .line 88
    .line 89
    .line 90
    move-result-object v3

    .line 91
    new-instance v5, Lyaj;

    .line 92
    .line 93
    invoke-direct {v5, v3, v2, v7}, Lyaj;-><init>(Lwnp;Lyah;I)V

    .line 94
    .line 95
    .line 96
    iget-object v2, p0, Lwmp;->f:Ljava/util/concurrent/Executor;

    .line 97
    .line 98
    sget v3, Lxzi;->d:I

    .line 99
    .line 100
    new-instance v3, Lxzg;

    .line 101
    .line 102
    const-class v6, Ljava/lang/Throwable;

    .line 103
    .line 104
    invoke-direct {v3, v1, v6, v5}, Lxzg;-><init>(Lycb;Ljava/lang/Class;Lyah;)V

    .line 105
    .line 106
    .line 107
    invoke-static {v2, v3}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 108
    .line 109
    .line 110
    move-result-object v2

    .line 111
    invoke-interface {v1, v3, v2}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 112
    .line 113
    .line 114
    move-object v1, v3

    .line 115
    :goto_1
    invoke-virtual {v0, v1}, Lyco;->q(Lycb;)V

    .line 116
    .line 117
    .line 118
    new-instance v1, Lwmn;

    .line 119
    .line 120
    invoke-direct {v1, p0, v4}, Lwmn;-><init>(Lwmp;I)V

    .line 121
    .line 122
    .line 123
    new-instance v2, Lwmm;

    .line 124
    .line 125
    invoke-direct {v2, p0, v0, v1}, Lwmm;-><init>(Lwmp;Lyco;Lwmn;)V

    .line 126
    .line 127
    .line 128
    sget-object p0, Lyav;->a:Lyav;

    .line 129
    .line 130
    invoke-virtual {v0, v2, p0}, Lyco;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 131
    .line 132
    .line 133
    move-object v0, v1

    .line 134
    goto :goto_2

    .line 135
    :cond_1
    goto :goto_0

    .line 136
    :cond_2
    :goto_2
    return-object v0
.end method

.method public final b(I)Lycb;
    .locals 6

    .line 1
    iget-object v0, p0, Lwmp;->a:Ljava/util/concurrent/atomic/AtomicLong;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicLong;->get()J

    .line 4
    .line 5
    .line 6
    move-result-wide v1

    .line 7
    const/16 v3, 0x20

    .line 8
    .line 9
    ushr-long/2addr v1, v3

    .line 10
    long-to-int v1, v1

    .line 11
    if-le v1, p1, :cond_0

    .line 12
    .line 13
    sget-object p0, Lybw;->a:Lybw;

    .line 14
    .line 15
    if-nez p0, :cond_4

    .line 16
    .line 17
    new-instance p0, Lybw;

    .line 18
    .line 19
    invoke-direct {p0}, Lybw;-><init>()V

    .line 20
    .line 21
    .line 22
    goto :goto_2

    .line 23
    :cond_0
    new-instance v1, Lwmo;

    .line 24
    .line 25
    invoke-direct {v1, p1}, Lwmo;-><init>(I)V

    .line 26
    .line 27
    .line 28
    :goto_0
    iget-object v2, p0, Lwmp;->b:Ljava/util/concurrent/atomic/AtomicReference;

    .line 29
    .line 30
    invoke-virtual {v2}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 31
    .line 32
    .line 33
    move-result-object v4

    .line 34
    check-cast v4, Lwmo;

    .line 35
    .line 36
    if-eqz v4, :cond_1

    .line 37
    .line 38
    iget v5, v4, Lwmo;->a:I

    .line 39
    .line 40
    if-le v5, p1, :cond_1

    .line 41
    .line 42
    sget-object p0, Lybw;->a:Lybw;

    .line 43
    .line 44
    if-nez p0, :cond_4

    .line 45
    .line 46
    new-instance p0, Lybw;

    .line 47
    .line 48
    invoke-direct {p0}, Lybw;-><init>()V

    .line 49
    .line 50
    .line 51
    goto :goto_2

    .line 52
    :cond_1
    invoke-static {v2, v4, v1}, La;->m(Ljava/util/concurrent/atomic/AtomicReference;Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 53
    .line 54
    .line 55
    move-result v4

    .line 56
    if-eqz v4, :cond_5

    .line 57
    .line 58
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicLong;->get()J

    .line 59
    .line 60
    .line 61
    move-result-wide v4

    .line 62
    ushr-long/2addr v4, v3

    .line 63
    long-to-int v0, v4

    .line 64
    const/4 v3, 0x1

    .line 65
    if-le v0, p1, :cond_2

    .line 66
    .line 67
    invoke-virtual {v1, v3}, Lxzq;->cancel(Z)Z

    .line 68
    .line 69
    .line 70
    const/4 p0, 0x0

    .line 71
    invoke-static {v2, v1, p0}, La;->m(Ljava/util/concurrent/atomic/AtomicReference;Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 72
    .line 73
    .line 74
    goto :goto_1

    .line 75
    :cond_2
    iget-object p1, p0, Lwmp;->d:Lybq;

    .line 76
    .line 77
    iget-object v0, p1, Lybq;->a:Ljava/lang/Object;

    .line 78
    .line 79
    iget-object p1, p1, Lybq;->b:Ljava/lang/Object;

    .line 80
    .line 81
    if-eqz v0, :cond_3

    .line 82
    .line 83
    if-eqz p1, :cond_3

    .line 84
    .line 85
    sget p0, Lwnx;->a:I

    .line 86
    .line 87
    invoke-static {}, Lwmz;->b()Lwnp;

    .line 88
    .line 89
    .line 90
    move-result-object p0

    .line 91
    new-instance v2, Lybc;

    .line 92
    .line 93
    invoke-direct {v2, p0, v0, v3}, Lybc;-><init>(Lwnp;Lyag;I)V

    .line 94
    .line 95
    .line 96
    new-instance p0, Lycw;

    .line 97
    .line 98
    invoke-direct {p0, v2}, Lycw;-><init>(Lyag;)V

    .line 99
    .line 100
    .line 101
    invoke-interface {p1, p0}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 102
    .line 103
    .line 104
    invoke-virtual {v1, p0}, Lxzq;->q(Lycb;)V

    .line 105
    .line 106
    .line 107
    goto :goto_1

    .line 108
    :cond_3
    iget-object p0, p0, Lwmp;->c:Lyco;

    .line 109
    .line 110
    invoke-virtual {v1, p0}, Lxzq;->q(Lycb;)V

    .line 111
    .line 112
    .line 113
    :goto_1
    move-object p0, v1

    .line 114
    :cond_4
    :goto_2
    return-object p0

    .line 115
    :cond_5
    goto :goto_0
.end method

.method public final c()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lwmp;->c:Lyco;

    .line 2
    .line 3
    invoke-virtual {p0}, Lyco;->isDone()Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method
