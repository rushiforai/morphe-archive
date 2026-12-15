.class public final Laalt;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Ljava/lang/Object;

.field public final b:Ljava/lang/Object;

.field public final c:Ljava/lang/Object;

.field public final d:Ljava/lang/Object;

.field public final e:Ljava/lang/Object;

.field public final f:Ljava/lang/Object;

.field public final g:Ljava/lang/Object;


# direct methods
.method public constructor <init>()V
    .locals 1

    .line 127
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    sget-object v0, Lwpq;->a:Lwsp;

    iput-object v0, p0, Laalt;->a:Ljava/lang/Object;

    new-instance v0, Ljava/util/concurrent/atomic/AtomicInteger;

    .line 128
    invoke-direct {v0}, Ljava/util/concurrent/atomic/AtomicInteger;-><init>()V

    iput-object v0, p0, Laalt;->b:Ljava/lang/Object;

    new-instance v0, Ljava/util/concurrent/atomic/AtomicInteger;

    .line 129
    invoke-direct {v0}, Ljava/util/concurrent/atomic/AtomicInteger;-><init>()V

    iput-object v0, p0, Laalt;->d:Ljava/lang/Object;

    .line 130
    new-instance v0, Ljava/util/concurrent/atomic/AtomicLong;

    invoke-direct {v0}, Ljava/util/concurrent/atomic/AtomicLong;-><init>()V

    iput-object v0, p0, Laalt;->e:Ljava/lang/Object;

    new-instance v0, Ljava/util/concurrent/atomic/AtomicLong;

    .line 131
    invoke-direct {v0}, Ljava/util/concurrent/atomic/AtomicLong;-><init>()V

    iput-object v0, p0, Laalt;->f:Ljava/lang/Object;

    new-instance v0, Ljava/util/concurrent/atomic/AtomicLong;

    .line 132
    invoke-direct {v0}, Ljava/util/concurrent/atomic/AtomicLong;-><init>()V

    iput-object v0, p0, Laalt;->g:Ljava/lang/Object;

    new-instance v0, Ljava/util/concurrent/atomic/AtomicLong;

    .line 133
    invoke-direct {v0}, Ljava/util/concurrent/atomic/AtomicLong;-><init>()V

    iput-object v0, p0, Laalt;->c:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Laaqb;)V
    .locals 1

    .line 126
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iget-object v0, p1, Laaqb;->e:Ljava/lang/Object;

    iput-object v0, p0, Laalt;->a:Ljava/lang/Object;

    iget-object v0, p1, Laaqb;->a:Ljava/lang/Object;

    iput-object v0, p0, Laalt;->b:Ljava/lang/Object;

    iget-object v0, p1, Laaqb;->f:Ljava/lang/Object;

    iput-object v0, p0, Laalt;->c:Ljava/lang/Object;

    iget-object v0, p1, Laaqb;->b:Ljava/lang/Object;

    iput-object v0, p0, Laalt;->d:Ljava/lang/Object;

    iget-object v0, p1, Laaqb;->d:Ljava/lang/Object;

    iput-object v0, p0, Laalt;->e:Ljava/lang/Object;

    iget-object v0, p1, Laaqb;->c:Ljava/lang/Object;

    iput-object v0, p0, Laalt;->f:Ljava/lang/Object;

    iget-object p1, p1, Laaqb;->g:Ljava/lang/Object;

    iput-object p1, p0, Laalt;->g:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Ladci;Ljava/util/concurrent/Executor;)V
    .locals 2

    .line 119
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Laalt;->c:Ljava/lang/Object;

    iput-object p2, p0, Laalt;->f:Ljava/lang/Object;

    new-instance v0, Landroid/os/Handler;

    invoke-static {}, Landroid/os/Looper;->getMainLooper()Landroid/os/Looper;

    move-result-object v1

    invoke-direct {v0, v1}, Landroid/os/Handler;-><init>(Landroid/os/Looper;)V

    new-instance v0, Laut;

    .line 120
    invoke-direct {v0, p2}, Laut;-><init>(Ljava/util/concurrent/Executor;)V

    iput-object v0, p0, Laalt;->g:Ljava/lang/Object;

    new-instance p2, Ljava/lang/ThreadLocal;

    .line 121
    invoke-direct {p2}, Ljava/lang/ThreadLocal;-><init>()V

    iput-object p2, p0, Laalt;->d:Ljava/lang/Object;

    new-instance p2, Lbxd;

    const/4 v0, 0x1

    invoke-direct {p2, p0, v0}, Lbxd;-><init>(Ljava/lang/Object;I)V

    iput-object p2, p0, Laalt;->e:Ljava/lang/Object;

    .line 122
    invoke-static {p2}, Lacyo;->aN(Ljava/util/concurrent/Executor;)Ladcf;

    move-result-object p2

    iput-object p2, p0, Laalt;->a:Ljava/lang/Object;

    check-cast p1, Ladlb;

    iget-object p1, p1, Ladlb;->a:Lacwc;

    new-instance v0, Ladfb;

    const/4 v1, 0x0

    .line 123
    invoke-direct {v0, v1}, Laddu;-><init>(Ladds;)V

    .line 124
    invoke-interface {p1, v0}, Lacwc;->plus(Lacwc;)Lacwc;

    move-result-object p1

    invoke-interface {p1, p2}, Lacwc;->plus(Lacwc;)Lacwc;

    move-result-object p1

    invoke-static {p1}, Ladcl;->g(Lacwc;)Ladci;

    move-result-object p1

    iput-object p1, p0, Laalt;->b:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Lya;Lzpm;Laik;Ladds;)V
    .locals 2

    .line 1
    const-string v0, "memoryEstimator"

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
    const-string v0, "cameraPipeLifetime"

    .line 12
    .line 13
    invoke-static {p3, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    const-string v0, "cameraPipeJob"

    .line 17
    .line 18
    invoke-static {p4, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 19
    .line 20
    .line 21
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 22
    .line 23
    .line 24
    iput-object p1, p0, Laalt;->a:Ljava/lang/Object;

    .line 25
    .line 26
    new-instance p1, Ladfb;

    .line 27
    .line 28
    invoke-direct {p1, p4}, Laddu;-><init>(Ladds;)V

    .line 29
    .line 30
    .line 31
    iget-object p2, p2, Lzpm;->f:Ljava/lang/Object;

    .line 32
    .line 33
    new-instance p4, Ladch;

    .line 34
    .line 35
    const-string v0, "CXCP-ResourceTrimmer"

    .line 36
    .line 37
    invoke-direct {p4, v0}, Ladch;-><init>(Ljava/lang/String;)V

    .line 38
    .line 39
    .line 40
    check-cast p2, Lacvs;

    .line 41
    .line 42
    invoke-virtual {p2, p4}, Lacvs;->plus(Lacwc;)Lacwc;

    .line 43
    .line 44
    .line 45
    move-result-object p2

    .line 46
    invoke-static {p1, p2}, Lzws;->G(Lacwa;Lacwc;)Lacwc;

    .line 47
    .line 48
    .line 49
    move-result-object p1

    .line 50
    invoke-static {p1}, Ladcl;->g(Lacwc;)Ladci;

    .line 51
    .line 52
    .line 53
    move-result-object p1

    .line 54
    iput-object p1, p0, Laalt;->f:Ljava/lang/Object;

    .line 55
    .line 56
    new-instance p2, Ljava/util/concurrent/CopyOnWriteArrayList;

    .line 57
    .line 58
    invoke-direct {p2}, Ljava/util/concurrent/CopyOnWriteArrayList;-><init>()V

    .line 59
    .line 60
    .line 61
    iput-object p2, p0, Laalt;->b:Ljava/lang/Object;

    .line 62
    .line 63
    const/4 p2, 0x6

    .line 64
    const/4 p4, -0x1

    .line 65
    const/4 v0, 0x0

    .line 66
    const/4 v1, 0x0

    .line 67
    invoke-static {p4, v0, v1, p2}, Lacyz;->x(IILacxs;I)Ladgf;

    .line 68
    .line 69
    .line 70
    move-result-object p2

    .line 71
    iput-object p2, p0, Laalt;->g:Ljava/lang/Object;

    .line 72
    .line 73
    sget-object p2, Ladbh;->a:Ladbh;

    .line 74
    .line 75
    new-instance p4, Ladbe;

    .line 76
    .line 77
    invoke-direct {p4, v0, p2}, Ladbe;-><init>(ILacyz;)V

    .line 78
    .line 79
    .line 80
    iput-object p4, p0, Laalt;->d:Ljava/lang/Object;

    .line 81
    .line 82
    new-instance p4, Ladbg;

    .line 83
    .line 84
    invoke-direct {p4, v1, p2}, Ladbg;-><init>(Ljava/lang/Object;Lacyz;)V

    .line 85
    .line 86
    .line 87
    iput-object p4, p0, Laalt;->c:Ljava/lang/Object;

    .line 88
    .line 89
    new-instance p2, Ladch;

    .line 90
    .line 91
    const-string p4, "CXCP-ResourceTrimmer-TrimJob"

    .line 92
    .line 93
    invoke-direct {p2, p4}, Ladch;-><init>(Ljava/lang/String;)V

    .line 94
    .line 95
    .line 96
    new-instance p4, Lail;

    .line 97
    .line 98
    invoke-direct {p4, p0, v1}, Lail;-><init>(Laalt;Lacvx;)V

    .line 99
    .line 100
    .line 101
    const/4 v1, 0x2

    .line 102
    invoke-static {p1, p2, v0, p4, v1}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    .line 103
    .line 104
    .line 105
    move-result-object p1

    .line 106
    iput-object p1, p0, Laalt;->e:Ljava/lang/Object;

    .line 107
    .line 108
    new-instance p1, Lms;

    .line 109
    .line 110
    const/16 p2, 0xd

    .line 111
    .line 112
    invoke-direct {p1, p0, p2}, Lms;-><init>(Ljava/lang/Object;I)V

    .line 113
    .line 114
    .line 115
    invoke-virtual {p3, v1, p1}, Laik;->a(ILjava/lang/Runnable;)V

    .line 116
    .line 117
    .line 118
    return-void
.end method

.method public constructor <init>(Lzpm;Ladl;Lzpm;Laee;Lactd;)V
    .locals 1

    const-string v0, "threads"

    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v0, "camera2DeviceCache"

    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v0, "camera2MetadataCache"

    invoke-static {p3, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v0, "camera2DeviceManager"

    invoke-static {p4, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 125
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Laalt;->g:Ljava/lang/Object;

    iput-object p2, p0, Laalt;->d:Ljava/lang/Object;

    iput-object p3, p0, Laalt;->e:Ljava/lang/Object;

    iput-object p4, p0, Laalt;->f:Ljava/lang/Object;

    iput-object p5, p0, Laalt;->b:Ljava/lang/Object;

    new-instance p1, Ljava/lang/Object;

    invoke-direct {p1}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Laalt;->a:Ljava/lang/Object;

    new-instance p1, Ljava/util/LinkedHashSet;

    invoke-direct {p1}, Ljava/util/LinkedHashSet;-><init>()V

    iput-object p1, p0, Laalt;->c:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final a()J
    .locals 2

    .line 1
    iget-object p0, p0, Laalt;->c:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Ljava/util/concurrent/atomic/AtomicLong;

    .line 4
    .line 5
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicLong;->get()J

    .line 6
    .line 7
    .line 8
    move-result-wide v0

    .line 9
    return-wide v0
.end method

.method public final b()J
    .locals 2

    .line 1
    iget-object p0, p0, Laalt;->b:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Ljava/util/concurrent/atomic/AtomicInteger;

    .line 4
    .line 5
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicInteger;->get()I

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    int-to-long v0, p0

    .line 10
    return-wide v0
.end method

.method public final c()J
    .locals 2

    .line 1
    iget-object p0, p0, Laalt;->d:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Ljava/util/concurrent/atomic/AtomicInteger;

    .line 4
    .line 5
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicInteger;->get()I

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    int-to-long v0, p0

    .line 10
    return-wide v0
.end method

.method public final d()J
    .locals 2

    .line 1
    iget-object p0, p0, Laalt;->f:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Ljava/util/concurrent/atomic/AtomicLong;

    .line 4
    .line 5
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicLong;->get()J

    .line 6
    .line 7
    .line 8
    move-result-wide v0

    .line 9
    return-wide v0
.end method

.method public final e()J
    .locals 2

    .line 1
    iget-object p0, p0, Laalt;->e:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Ljava/util/concurrent/atomic/AtomicLong;

    .line 4
    .line 5
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicLong;->get()J

    .line 6
    .line 7
    .line 8
    move-result-wide v0

    .line 9
    return-wide v0
.end method

.method public final f()J
    .locals 2

    .line 1
    iget-object p0, p0, Laalt;->g:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Ljava/util/concurrent/atomic/AtomicLong;

    .line 4
    .line 5
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicLong;->get()J

    .line 6
    .line 7
    .line 8
    move-result-wide v0

    .line 9
    return-wide v0
.end method

.method public final g(Ljava/lang/String;)Lzk;
    .locals 1

    .line 1
    const-string v0, "cameraId"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Laalt;->e:Ljava/lang/Object;

    .line 7
    .line 8
    check-cast p0, Lzpm;

    .line 9
    .line 10
    invoke-virtual {p0, p1}, Lzpm;->f(Ljava/lang/String;)Lzk;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    return-object p0
.end method

.method public final h(Lzb;Lacvx;)Ljava/lang/Object;
    .locals 28

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    move-object/from16 v2, p2

    .line 6
    .line 7
    instance-of v3, v2, Lacl;

    .line 8
    .line 9
    if-eqz v3, :cond_0

    .line 10
    .line 11
    move-object v3, v2

    .line 12
    check-cast v3, Lacl;

    .line 13
    .line 14
    iget v4, v3, Lacl;->c:I

    .line 15
    .line 16
    const/high16 v5, -0x80000000

    .line 17
    .line 18
    and-int v6, v4, v5

    .line 19
    .line 20
    if-eqz v6, :cond_0

    .line 21
    .line 22
    sub-int/2addr v4, v5

    .line 23
    iput v4, v3, Lacl;->c:I

    .line 24
    .line 25
    goto :goto_0

    .line 26
    :cond_0
    new-instance v3, Lacl;

    .line 27
    .line 28
    invoke-direct {v3, v0, v2}, Lacl;-><init>(Laalt;Lacvx;)V

    .line 29
    .line 30
    .line 31
    :goto_0
    iget-object v2, v3, Lacl;->b:Ljava/lang/Object;

    .line 32
    .line 33
    sget-object v4, Lacwf;->a:Lacwf;

    .line 34
    .line 35
    iget v5, v3, Lacl;->c:I

    .line 36
    .line 37
    const-string v6, "CXCP"

    .line 38
    .line 39
    const/4 v7, 0x2

    .line 40
    const/4 v8, 0x0

    .line 41
    const/4 v9, 0x1

    .line 42
    if-eqz v5, :cond_3

    .line 43
    .line 44
    if-eq v5, v9, :cond_2

    .line 45
    .line 46
    if-ne v5, v7, :cond_1

    .line 47
    .line 48
    iget-object v0, v3, Lacl;->e:Landroid/hardware/camera2/params/SessionConfiguration;

    .line 49
    .line 50
    iget-object v1, v3, Lacl;->a:Ljava/lang/Object;

    .line 51
    .line 52
    iget-object v3, v3, Lacl;->d:Lzb;

    .line 53
    .line 54
    invoke-static {v2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 55
    .line 56
    .line 57
    move-object v8, v0

    .line 58
    goto/16 :goto_6

    .line 59
    .line 60
    :cond_1
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 61
    .line 62
    const-string v1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 63
    .line 64
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 65
    .line 66
    .line 67
    throw v0

    .line 68
    :cond_2
    iget-object v1, v3, Lacl;->d:Lzb;

    .line 69
    .line 70
    invoke-static {v2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 71
    .line 72
    .line 73
    goto :goto_1

    .line 74
    :cond_3
    invoke-static {v2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 75
    .line 76
    .line 77
    sget v2, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 78
    .line 79
    const/16 v5, 0x23

    .line 80
    .line 81
    if-lt v2, v5, :cond_14

    .line 82
    .line 83
    iget-object v2, v0, Laalt;->d:Ljava/lang/Object;

    .line 84
    .line 85
    iget-object v5, v1, Lzb;->a:Ljava/lang/String;

    .line 86
    .line 87
    iput-object v1, v3, Lacl;->d:Lzb;

    .line 88
    .line 89
    iput v9, v3, Lacl;->c:I

    .line 90
    .line 91
    check-cast v2, Ladl;

    .line 92
    .line 93
    invoke-virtual {v2, v5, v3}, Ladl;->a(Ljava/lang/String;Lacvx;)Ljava/lang/Object;

    .line 94
    .line 95
    .line 96
    move-result-object v2

    .line 97
    if-eq v2, v4, :cond_15

    .line 98
    .line 99
    :goto_1
    iget v5, v1, Lzb;->h:I

    .line 100
    .line 101
    invoke-static {v5, v8}, Lrfl;->T(II)Z

    .line 102
    .line 103
    .line 104
    move-result v11

    .line 105
    check-cast v2, Laye;

    .line 106
    .line 107
    if-eqz v11, :cond_4

    .line 108
    .line 109
    move v5, v8

    .line 110
    goto :goto_2

    .line 111
    :cond_4
    invoke-static {v5, v9}, Lrfl;->T(II)Z

    .line 112
    .line 113
    .line 114
    move-result v11

    .line 115
    if-eqz v11, :cond_5

    .line 116
    .line 117
    move v5, v9

    .line 118
    goto :goto_2

    .line 119
    :cond_5
    invoke-static {v5, v7}, Lrfl;->T(II)Z

    .line 120
    .line 121
    .line 122
    move-result v11

    .line 123
    if-nez v11, :cond_13

    .line 124
    .line 125
    :goto_2
    new-instance v11, Ljava/util/LinkedHashSet;

    .line 126
    .line 127
    invoke-direct {v11}, Ljava/util/LinkedHashSet;-><init>()V

    .line 128
    .line 129
    .line 130
    iget-object v12, v1, Lzb;->b:Ljava/util/List;

    .line 131
    .line 132
    invoke-interface {v12}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 133
    .line 134
    .line 135
    move-result-object v12

    .line 136
    :goto_3
    invoke-interface {v12}, Ljava/util/Iterator;->hasNext()Z

    .line 137
    .line 138
    .line 139
    move-result v13

    .line 140
    if-eqz v13, :cond_9

    .line 141
    .line 142
    invoke-interface {v12}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 143
    .line 144
    .line 145
    move-result-object v13

    .line 146
    check-cast v13, Lzs;

    .line 147
    .line 148
    iget-object v13, v13, Lzs;->a:Ljava/util/List;

    .line 149
    .line 150
    invoke-interface {v13}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 151
    .line 152
    .line 153
    move-result-object v13

    .line 154
    :goto_4
    invoke-interface {v13}, Ljava/util/Iterator;->hasNext()Z

    .line 155
    .line 156
    .line 157
    move-result v14

    .line 158
    if-eqz v14, :cond_8

    .line 159
    .line 160
    invoke-interface {v13}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 161
    .line 162
    .line 163
    move-result-object v14

    .line 164
    check-cast v14, Laat;

    .line 165
    .line 166
    iget v15, v14, Laat;->c:I

    .line 167
    .line 168
    invoke-static {v15}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 169
    .line 170
    .line 171
    move-result-object v16

    .line 172
    iget-object v15, v14, Laat;->e:Laav;

    .line 173
    .line 174
    iget-object v10, v14, Laat;->f:Laba;

    .line 175
    .line 176
    iget-object v8, v14, Laat;->g:Laau;

    .line 177
    .line 178
    iget-object v9, v14, Laat;->h:Laay;

    .line 179
    .line 180
    iget-object v7, v14, Laat;->j:Ljava/util/List;

    .line 181
    .line 182
    move-object/from16 v22, v7

    .line 183
    .line 184
    iget-object v7, v14, Laat;->b:Landroid/util/Size;

    .line 185
    .line 186
    iget-object v14, v14, Laat;->d:Ljava/lang/String;

    .line 187
    .line 188
    move-object/from16 v23, v7

    .line 189
    .line 190
    iget-object v7, v1, Lzb;->a:Ljava/lang/String;

    .line 191
    .line 192
    sget-object v17, Laaw;->d:Laaw;

    .line 193
    .line 194
    if-eqz v14, :cond_6

    .line 195
    .line 196
    invoke-static {v14, v7}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 197
    .line 198
    .line 199
    move-result v7

    .line 200
    if-eqz v7, :cond_6

    .line 201
    .line 202
    const/16 v26, 0x0

    .line 203
    .line 204
    goto :goto_5

    .line 205
    :cond_6
    move-object/from16 v26, v14

    .line 206
    .line 207
    :goto_5
    const/16 v25, 0x0

    .line 208
    .line 209
    const/16 v27, 0x600

    .line 210
    .line 211
    move-object/from16 v18, v15

    .line 212
    .line 213
    const/4 v15, 0x0

    .line 214
    const/16 v24, 0x0

    .line 215
    .line 216
    move-object/from16 v20, v8

    .line 217
    .line 218
    move-object/from16 v21, v9

    .line 219
    .line 220
    move-object/from16 v19, v10

    .line 221
    .line 222
    invoke-static/range {v15 .. v27}, Ljz;->K(Landroid/view/Surface;Ljava/lang/Integer;Laaw;Laav;Laba;Laau;Laay;Ljava/util/List;Landroid/util/Size;ZILjava/lang/String;I)Lach;

    .line 223
    .line 224
    .line 225
    move-result-object v7

    .line 226
    if-eqz v7, :cond_7

    .line 227
    .line 228
    invoke-static {}, La$$ExternalSyntheticApiModelOutline1;->m()Ljava/lang/Class;

    .line 229
    .line 230
    .line 231
    move-result-object v8

    .line 232
    invoke-interface {v7, v8}, Lakd;->k(Ljava/lang/Class;)Ljava/lang/Object;

    .line 233
    .line 234
    .line 235
    move-result-object v7

    .line 236
    if-eqz v7, :cond_7

    .line 237
    .line 238
    invoke-interface {v11, v7}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 239
    .line 240
    .line 241
    :cond_7
    goto :goto_4

    .line 242
    :cond_8
    goto :goto_3

    .line 243
    :cond_9
    invoke-static {v11}, Lzws;->bd(Ljava/lang/Iterable;)Ljava/util/List;

    .line 244
    .line 245
    .line 246
    move-result-object v7

    .line 247
    const-string v8, "outputs"

    .line 248
    .line 249
    invoke-static {v7, v8}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 250
    .line 251
    .line 252
    new-instance v8, Landroid/hardware/camera2/params/SessionConfiguration;

    .line 253
    .line 254
    invoke-direct {v8, v5, v7}, Landroid/hardware/camera2/params/SessionConfiguration;-><init>(ILjava/util/List;)V

    .line 255
    .line 256
    .line 257
    iget-object v0, v0, Laalt;->d:Ljava/lang/Object;

    .line 258
    .line 259
    iget-object v5, v1, Lzb;->a:Ljava/lang/String;

    .line 260
    .line 261
    iput-object v1, v3, Lacl;->d:Lzb;

    .line 262
    .line 263
    iput-object v2, v3, Lacl;->a:Ljava/lang/Object;

    .line 264
    .line 265
    iput-object v8, v3, Lacl;->e:Landroid/hardware/camera2/params/SessionConfiguration;

    .line 266
    .line 267
    const/4 v7, 0x2

    .line 268
    iput v7, v3, Lacl;->c:I

    .line 269
    .line 270
    check-cast v0, Ladl;

    .line 271
    .line 272
    invoke-virtual {v0, v5, v3}, Ladl;->b(Ljava/lang/String;Lacvx;)Ljava/lang/Object;

    .line 273
    .line 274
    .line 275
    move-result-object v0

    .line 276
    if-eq v0, v4, :cond_15

    .line 277
    .line 278
    move-object v3, v1

    .line 279
    move-object v1, v2

    .line 280
    move-object v2, v0

    .line 281
    :goto_6
    check-cast v2, Laxn;

    .line 282
    .line 283
    if-eqz v2, :cond_c

    .line 284
    .line 285
    iget v0, v3, Lzb;->f:I

    .line 286
    .line 287
    :try_start_0
    iget-object v4, v2, Laxn;->a:Ljava/lang/Object;

    .line 288
    .line 289
    invoke-static {v4}, Lmr$$ExternalSyntheticApiModelOutline1;->m(Ljava/lang/Object;)Landroid/hardware/camera2/CameraDevice$CameraDeviceSetup;

    .line 290
    .line 291
    .line 292
    move-result-object v4

    .line 293
    invoke-static {v4, v0}, Lmr$$ExternalSyntheticApiModelOutline1;->m(Landroid/hardware/camera2/CameraDevice$CameraDeviceSetup;I)Landroid/hardware/camera2/CaptureRequest$Builder;

    .line 294
    .line 295
    .line 296
    move-result-object v0
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 297
    goto :goto_8

    .line 298
    :catch_0
    move-exception v0

    .line 299
    iget-object v4, v2, Laxn;->c:Ljava/lang/Object;

    .line 300
    .line 301
    iget-object v2, v2, Laxn;->b:Ljava/lang/Object;

    .line 302
    .line 303
    instance-of v5, v0, Landroid/hardware/camera2/CameraAccessException;

    .line 304
    .line 305
    if-eqz v5, :cond_a

    .line 306
    .line 307
    invoke-virtual {v0}, Ljava/lang/Exception;->getMessage()Ljava/lang/String;

    .line 308
    .line 309
    .line 310
    move-result-object v5

    .line 311
    invoke-static {v5}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 312
    .line 313
    .line 314
    move-result-object v5

    .line 315
    const-string v7, "Failed to execute call: Camera encountered an error: "

    .line 316
    .line 317
    invoke-virtual {v7, v5}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 318
    .line 319
    .line 320
    move-result-object v5

    .line 321
    invoke-static {v6, v5}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 322
    .line 323
    .line 324
    check-cast v0, Landroid/hardware/camera2/CameraAccessException;

    .line 325
    .line 326
    invoke-static {v0}, Ljz;->R(Landroid/hardware/camera2/CameraAccessException;)I

    .line 327
    .line 328
    .line 329
    move-result v0

    .line 330
    check-cast v2, Ljava/lang/String;

    .line 331
    .line 332
    check-cast v4, Laxn;

    .line 333
    .line 334
    const/4 v5, 0x1

    .line 335
    invoke-virtual {v4, v2, v0, v5}, Laxn;->n(Ljava/lang/String;IZ)V

    .line 336
    .line 337
    .line 338
    goto :goto_7

    .line 339
    :cond_a
    instance-of v5, v0, Ljava/lang/IllegalArgumentException;

    .line 340
    .line 341
    if-nez v5, :cond_b

    .line 342
    .line 343
    instance-of v5, v0, Ljava/lang/SecurityException;

    .line 344
    .line 345
    if-nez v5, :cond_b

    .line 346
    .line 347
    instance-of v5, v0, Ljava/lang/UnsupportedOperationException;

    .line 348
    .line 349
    if-nez v5, :cond_b

    .line 350
    .line 351
    instance-of v5, v0, Ljava/lang/NullPointerException;

    .line 352
    .line 353
    if-nez v5, :cond_b

    .line 354
    .line 355
    instance-of v2, v0, Ljava/lang/IllegalStateException;

    .line 356
    .line 357
    if-nez v2, :cond_c

    .line 358
    .line 359
    throw v0

    .line 360
    :cond_b
    invoke-virtual {v0}, Ljava/lang/Exception;->getMessage()Ljava/lang/String;

    .line 361
    .line 362
    .line 363
    move-result-object v0

    .line 364
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 365
    .line 366
    .line 367
    move-result-object v0

    .line 368
    const-string v5, "Failed to execute call: Unexpected exception: "

    .line 369
    .line 370
    invoke-virtual {v5, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 371
    .line 372
    .line 373
    move-result-object v0

    .line 374
    invoke-static {v6, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 375
    .line 376
    .line 377
    check-cast v2, Ljava/lang/String;

    .line 378
    .line 379
    check-cast v4, Laxn;

    .line 380
    .line 381
    const/16 v0, 0x9

    .line 382
    .line 383
    const/4 v5, 0x0

    .line 384
    invoke-virtual {v4, v2, v0, v5}, Laxn;->n(Ljava/lang/String;IZ)V

    .line 385
    .line 386
    .line 387
    :cond_c
    :goto_7
    const/4 v0, 0x0

    .line 388
    :goto_8
    if-eqz v0, :cond_10

    .line 389
    .line 390
    iget-object v2, v3, Lzb;->g:Ljava/util/Map;

    .line 391
    .line 392
    invoke-interface {v2}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 393
    .line 394
    .line 395
    move-result-object v2

    .line 396
    invoke-interface {v2}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 397
    .line 398
    .line 399
    move-result-object v2

    .line 400
    :goto_9
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 401
    .line 402
    .line 403
    move-result v3

    .line 404
    if-eqz v3, :cond_f

    .line 405
    .line 406
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 407
    .line 408
    .line 409
    move-result-object v3

    .line 410
    check-cast v3, Ljava/util/Map$Entry;

    .line 411
    .line 412
    invoke-interface {v3}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 413
    .line 414
    .line 415
    move-result-object v4

    .line 416
    invoke-interface {v3}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 417
    .line 418
    .line 419
    move-result-object v3

    .line 420
    instance-of v5, v4, Landroid/hardware/camera2/CaptureRequest$Key;

    .line 421
    .line 422
    if-eqz v5, :cond_d

    .line 423
    .line 424
    check-cast v4, Landroid/hardware/camera2/CaptureRequest$Key;

    .line 425
    .line 426
    goto :goto_a

    .line 427
    :cond_d
    const/4 v4, 0x0

    .line 428
    :goto_a
    if-eqz v4, :cond_e

    .line 429
    .line 430
    invoke-virtual {v0, v4, v3}, Landroid/hardware/camera2/CaptureRequest$Builder;->set(Landroid/hardware/camera2/CaptureRequest$Key;Ljava/lang/Object;)V

    .line 431
    .line 432
    .line 433
    :cond_e
    goto :goto_9

    .line 434
    :cond_f
    invoke-virtual {v0}, Landroid/hardware/camera2/CaptureRequest$Builder;->build()Landroid/hardware/camera2/CaptureRequest;

    .line 435
    .line 436
    .line 437
    move-result-object v0

    .line 438
    const-string v2, "build(...)"

    .line 439
    .line 440
    invoke-static {v0, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 441
    .line 442
    .line 443
    invoke-static {v8, v0}, Lagq;->p(Landroid/hardware/camera2/params/SessionConfiguration;Landroid/hardware/camera2/CaptureRequest;)V

    .line 444
    .line 445
    .line 446
    :cond_10
    if-eqz v1, :cond_11

    .line 447
    .line 448
    invoke-interface {v1, v8}, Laye;->a(Landroid/hardware/camera2/params/SessionConfiguration;)Lhej;

    .line 449
    .line 450
    .line 451
    move-result-object v0

    .line 452
    iget v0, v0, Lhej;->a:I

    .line 453
    .line 454
    new-instance v10, Ljava/lang/Integer;

    .line 455
    .line 456
    invoke-direct {v10, v0}, Ljava/lang/Integer;-><init>(I)V

    .line 457
    .line 458
    .line 459
    goto :goto_b

    .line 460
    :cond_11
    const/4 v10, 0x0

    .line 461
    :goto_b
    if-eqz v10, :cond_12

    .line 462
    .line 463
    invoke-virtual {v10}, Ljava/lang/Integer;->intValue()I

    .line 464
    .line 465
    .line 466
    move-result v0

    .line 467
    new-instance v4, Lzz;

    .line 468
    .line 469
    invoke-direct {v4, v0}, Lzz;-><init>(I)V

    .line 470
    .line 471
    .line 472
    goto :goto_d

    .line 473
    :cond_12
    const/4 v5, 0x0

    .line 474
    goto :goto_c

    .line 475
    :cond_13
    invoke-static {v5}, Lze;->a(I)Ljava/lang/String;

    .line 476
    .line 477
    .line 478
    move-result-object v0

    .line 479
    const-string v1, "Unsupported session mode: "

    .line 480
    .line 481
    invoke-virtual {v1, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 482
    .line 483
    .line 484
    move-result-object v0

    .line 485
    invoke-static {v6, v0}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 486
    .line 487
    .line 488
    new-instance v4, Lzz;

    .line 489
    .line 490
    const/4 v5, 0x0

    .line 491
    invoke-direct {v4, v5}, Lzz;-><init>(I)V

    .line 492
    .line 493
    .line 494
    goto :goto_d

    .line 495
    :cond_14
    move v5, v8

    .line 496
    :goto_c
    new-instance v4, Lzz;

    .line 497
    .line 498
    invoke-direct {v4, v5}, Lzz;-><init>(I)V

    .line 499
    .line 500
    .line 501
    :cond_15
    :goto_d
    return-object v4
.end method

.method public final i()Z
    .locals 1

    .line 1
    iget-object p0, p0, Laalt;->d:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Ljava/lang/ThreadLocal;

    .line 4
    .line 5
    invoke-virtual {p0}, Ljava/lang/ThreadLocal;->get()Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 10
    .line 11
    invoke-static {p0, v0}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 12
    .line 13
    .line 14
    move-result p0

    .line 15
    return p0
.end method
